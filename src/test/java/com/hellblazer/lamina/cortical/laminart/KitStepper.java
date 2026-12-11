// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import java.util.function.Supplier;

/**
 * The kit as an {@link Rdr098Stability.Stepper}, for RDR-101's power iteration ({@link Rdr101Spectrum}): the FP32
 * {@link LaminartCircuit}, one batch member. The perturbable variables are m, z and s of V1, then of V2 (eqs 19, 20 and
 * 21), each of length nK, laid out as {@link Rdr098Stability.Copy}'s are; v+, v-, the LGN, and x, y and C are never
 * written by a perturbation. x, y and C are equilibrium populations of the staged step, algebraic in m and z, so
 * {@link #set} solves them again at once ({@link LaminartCircuit#solve}) and a read after it sees them rebuilt.
 *
 * <p>Bounds are {@link Rdr098Stability.Copy}'s: m and s at 0 and above, z in [-psi, 1] (the printed psi of
 * {@link LaminartCircuit#PSI}; a circuit built with another psi is not covered).
 *
 * <p>{@code blank} builds a fresh circuit of the same lattice, kernels, options and stimulus; a {@link #copy()} is that
 * circuit with this member's whole state loaded. The stepper holds the circuit it is given and steps it.
 *
 * <p>{@link #v2Only} is the RDR-101 diagnostic "V2 alone, V1 clamped": only m, z and s of V2 are perturbable, and after every
 * step V1's whole state (LGN, m, z, s, x, y, C) is put back to the settled values it was built with and the equilibria are
 * solved again, so V2 reads a V1 that never moves. Both areas step from the same state (phase A of both reads the slab before
 * either writes), so V2 never sees V1's step within the step it is clamped in.
 */
final class KitStepper implements Rdr098Stability.Stepper {

    private final LaminartCircuit circ;
    private final Supplier<LaminartCircuit> blank;
    private final int member, nk, slabs;
    private final int[] offsets; // the slab offset of each of the up to six variable groups, in cells
    private final boolean v2Only;
    private final float[] clamp; // V1's whole state for this member when v2Only, else null

    /** @param loaded the circuit holding the settled state; @param blank a fresh circuit, same build; @param member the batch member */
    KitStepper(LaminartCircuit loaded, Supplier<LaminartCircuit> blank, int member) {
        this(loaded, blank, member, false);
    }

    /** V2 alone with V1 held at the state {@code loaded} has now. */
    static KitStepper v2Only(LaminartCircuit loaded, Supplier<LaminartCircuit> blank, int member) {
        return new KitStepper(loaded, blank, member, true);
    }

    private KitStepper(LaminartCircuit loaded, Supplier<LaminartCircuit> blank, int member, boolean v2Only) {
        if (member < 0 || member >= loaded.batch()) throw new IllegalArgumentException("member " + member + " of batch " + loaded.batch());
        this.circ = loaded;
        this.blank = blank;
        this.member = member;
        this.v2Only = v2Only;
        int[] o1 = loaded.stateOffsets(), o2 = loaded.v2StateOffsets();
        this.nk = o1[3] - o1[2]; // m and z are one plane-set apart
        boolean withV2 = loaded.v2().stateSize() > 0;
        if (v2Only && !withV2) throw new IllegalArgumentException("V2 alone needs a V2");
        this.slabs = v2Only ? 3 : withV2 ? 6 : 3;
        this.offsets = v2Only ? new int[] {o2[0], o2[1], o2[2]}
                              : withV2 ? new int[] {o1[2], o1[3], o1[4], o2[0], o2[1], o2[2]} : new int[] {o1[2], o1[3], o1[4]};
        if (v2Only) {
            clamp = new float[loaded.v1().stateSize()];
            loaded.v1().read(member, clamp, 0);
        } else {
            clamp = null;
        }
    }

    /** The circuit this stepper steps; a test reads the variables a perturbation must not touch. */
    LaminartCircuit circuit() { return circ; }

    private float[] slab(int group) { return v2Only || group >= 3 ? circ.v2().state() : circ.v1().state(); }

    @Override public int size() { return slabs * nk; }

    @Override public double[] get() {
        double[] out = new double[size()];
        for (int g = 0; g < slabs; g++) {
            float[] st = slab(g);
            for (int i = 0; i < nk; i++) out[g * nk + i] = st[(offsets[g] + i) * circ.batch() + member];
        }
        return out;
    }

    @Override public void set(double[] values) {
        if (values.length != size()) throw new IllegalArgumentException("expected " + size() + " values, got " + values.length);
        for (int g = 0; g < slabs; g++) {
            float[] st = slab(g);
            for (int i = 0; i < nk; i++) st[(offsets[g] + i) * circ.batch() + member] = (float) values[g * nk + i];
        }
        circ.solve(); // x, y and C from the new m and z
    }

    @Override public double lower(int i) { return i / nk % 3 == 1 ? -LaminartCircuit.PSI : 0; }

    @Override public double upper(int i) { return i / nk % 3 == 1 ? 1 : Double.POSITIVE_INFINITY; }

    @Override public boolean mirrored() { return false; }

    @Override public int mirror(int i) { throw new UnsupportedOperationException("the kit has no mirror pairing here"); }

    /**
     * One Euler step of {@code dt}, whatever the caller passes (the power iteration's 0.1). The stepper perturbs a settled state by
     * 1e-4 or so, so it takes no warm-up ({@link KitSchedule}): the first-step overshoot the warm-up removes belongs to a run from a
     * set start, not to a small perturbation around a rest state.
     */
    @Override public double step(double dt) {
        double[] before = get();
        circ.step((float) dt);
        if (v2Only) {
            circ.v1().load(member, clamp, 0);
            circ.solve(); // V1's x, y, C and the reductions that read them, from the restored V1
        }
        double[] after = get(); // the slabs swapped: read the current ones again
        double rate = 0;
        for (int i = 0; i < before.length; i++) rate = Math.max(rate, Math.abs(after[i] - before[i]) / dt);
        return rate;
    }

    @Override public Rdr098Stability.Stepper copy() {
        var c = blank.get();
        for (var pair : new com.hellblazer.lamina.cortical.module.CorticalModule[][] {{circ.v1(), c.v1()}, {circ.v2(), c.v2()}}) {
            float[] buf = new float[pair[0].stateSize()];
            pair[0].read(member, buf, 0);
            pair[1].load(member, buf, 0);
        }
        System.arraycopy(circ.input(), 0, c.input(), 0, circ.input().length);
        c.solve();
        return new KitStepper(c, blank, member, v2Only); // a clamped copy clamps the V1 it was loaded with: this member's, which has not moved
    }
}
