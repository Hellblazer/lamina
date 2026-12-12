// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import java.util.function.Supplier;

/**
 * The kit as a {@link RateField} (lamina-82r.22): the FP32 {@link LaminartCircuit}, one batch member, over its integrated variables: V1's
 * v+, v-, m, z and s (the LGN populations and eqs 19 to 21) and V2's m, z and s, or V2's alone when {@code v2Only} (V1 is then held at
 * the base, which is "V2 alone, V1 clamped": V1's variables are not in the field, so they never move). x, y and C of both areas are
 * equilibrium populations of the staged step; {@link LaminartCircuit#solve} rebuilds them from the state written.
 *
 * <p>The rate of a state x is one Euler step of a probe dt D from it, on a work circuit loaded with the base: {@code (after - before) / D},
 * with {@code before} the floats written. The step is the run's own step map, so f is the run's own rate, and the difference is taken
 * over one large step instead of many small ones: its resolution is ulp / D per unit time, and a rate far below the state's rounding
 * step shows. D is the largest of 1, 1/2, 1/4 ... at which the circuit's Euler guard ({@code RateCheck}, on in every RDR-101 run) accepts a
 * step from the base and from a state one {@link #PROBE} away; with the guard off it is 1. A state the guard refuses at that D halves it for the
 * rest of the run and the rate is taken again: the rate does not depend on D except through rounding, so rates at two D agree and the
 * iteration's differences stay differences of the same field. The guard forces D to 0.5 or 0.25 on the K = 2 line scene (s's decay rate
 * bound delta_s (1 + 2 sum T- s) at D 1 is above 2), and the rounding of the difference is then ulp / D, which is why the eigenvalue's main
 * perturbation is 2e-2 and the check 1e-2 (Calibration).
 *
 * <p>The base is never stepped or written: it is read once, at construction, and every rate loads that copy into the work circuit.
 */
final class KitRateField implements RateField {

    /** The offset the probe state is taken at when D is chosen. */
    static final double PROBE = 1e-2;
    static final double D_MAX = 1, D_MIN = 1.0 / 64; // engineering: a probe dt above the run's 0.1 for resolution, and no smaller than a 64th of a time unit

    private final LaminartCircuit work;
    private final int member, batch;
    private final int[][] groups; // area (0 V1, 1 V2), offset in cells, length in cells
    private final int size;
    private final float[] v1Base, v2Base;
    private final double[] base;
    private float dt;
    private double[] applied;

    /**
     * @param settled the circuit holding the settled state; only read
     * @param blank   a fresh circuit, same build and stimulus, the work circuit (built once)
     */
    KitRateField(LaminartCircuit settled, Supplier<LaminartCircuit> blank, int member, boolean v2Only) {
        this(settled, blank, member, v2Only, 0);
    }

    /** As above with the probe dt given ({@code probeDt > 0}), for two fields that must share it; 0 chooses it. */
    KitRateField(LaminartCircuit settled, Supplier<LaminartCircuit> blank, int member, boolean v2Only, double probeDt) {
        if (member < 0 || member >= settled.batch()) throw new IllegalArgumentException("member " + member + " of batch " + settled.batch());
        boolean withV2 = settled.v2().stateSize() > 0;
        if (v2Only && !withV2) throw new IllegalArgumentException("V2 alone needs a V2");
        this.member = member;
        this.batch = settled.batch();
        int[] o1 = settled.stateOffsets(), o2 = settled.v2StateOffsets();
        var g = new java.util.ArrayList<int[]>();
        if (!v2Only) {
            for (int i = 0; i < 5; i++) g.add(new int[] {0, o1[i], o1[i + 1] - o1[i]}); // v+, v-, m, z, s: each runs to the next offset
        }
        if (withV2) {
            for (int i = 0; i < 3; i++) g.add(new int[] {1, o2[i], o2[i + 1] - o2[i]}); // m, z, s
        }
        this.groups = g.toArray(new int[0][]);
        int n = 0;
        for (int[] x : groups) n += x[2];
        this.size = n;
        this.v1Base = new float[settled.v1().stateSize()];
        this.v2Base = new float[settled.v2().stateSize()];
        settled.v1().read(member, v1Base, 0);
        settled.v2().read(member, v2Base, 0);
        this.work = blank.get();
        System.arraycopy(settled.input(), 0, work.input(), 0, settled.input().length);
        this.base = read(settled);
        this.dt = (float) (probeDt > 0 ? probeDt : chooseDt());
    }

    @Override public int size() { return size; }

    @Override public double[] base() { return base.clone(); }

    @Override public double[] applied() { return applied.clone(); }

    /** The probe dt of every {@link #rate}. */
    double probeDt() { return dt; }

    private double[] read(LaminartCircuit c) {
        double[] out = new double[size];
        int p = 0;
        for (int[] g : groups) {
            float[] st = g[0] == 0 ? c.v1().state() : c.v2().state();
            for (int i = 0; i < g[2]; i++) out[p++] = st[(g[1] + i) * batch + member];
        }
        return out;
    }

    private void load(double[] x) {
        work.v1().load(member, v1Base, 0);
        work.v2().load(member, v2Base, 0);
        int p = 0;
        for (int[] g : groups) {
            float[] st = g[0] == 0 ? work.v1().state() : work.v2().state();
            for (int i = 0; i < g[2]; i++) st[(g[1] + i) * batch + member] = (float) x[p++];
        }
        work.solve(); // x, y and C from the state written
    }

    /** The largest D the guard lets a step be taken at, from the base and from one probe away. */
    private double chooseDt() {
        double[] probe = base.clone();
        var rnd = new java.util.Random(PROBE_SEED);
        for (int i = 0; i < probe.length; i++) probe[i] += PROBE * (2 * rnd.nextDouble() - 1);
        for (double d = D_MAX; d >= D_MIN; d /= 2) {
            try {
                for (double[] x : new double[][] {base, probe}) {
                    load(x);
                    work.step((float) d);
                }
                return d;
            } catch (IllegalStateException refused) {
                // the Euler guard: try half
            }
        }
        throw new IllegalStateException("the Euler guard refuses even a step of " + D_MIN + " from the settled state");
    }

    private static final long PROBE_SEED = 82_22;

    @Override public double[] rate(double[] x) {
        if (x.length != size) throw new IllegalArgumentException("expected " + size + " values, got " + x.length);
        double[] before, after;
        while (true) {
            load(x);
            before = read(work);
            try {
                work.step(dt);
                after = read(work);
                break;
            } catch (IllegalStateException refused) {
                if (dt <= D_MIN) throw refused;
                dt /= 2; // the guard refused this state at the D chosen from the base; halve it for the rest of the run
            }
        }
        double[] r = new double[size];
        for (int i = 0; i < size; i++) r[i] = (after[i] - before[i]) / dt;
        applied = before;
        return r;
    }
}
