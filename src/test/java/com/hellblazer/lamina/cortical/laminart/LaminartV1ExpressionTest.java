// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartData.Kernel;
import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.SparseRows;
import com.hellblazer.lamina.cortical.pathway.SumPass;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-095 Phase 2, the minimum viable validation: V1 on the kit ({@link LaminartCircuit}) reproduces the FP64 copy
 * of eqs 1-21 ({@link LaminartEquations}, V1 alone). Eq 13 is the rectifier F, read inside eqs 14 and 20 and the
 * sum H F(z); eqs 15 and 18 are the closed forms of eqs 14 and 17; eq 14's V21 x_V2 term is zero, as no area 2
 * exists. Kernels are the digitized Figs 7 and 8 at the reading in force (bin centre, bin 0 = 0).
 *
 * <p>Tolerances. One step from a seeded state: 1e-5 relative plus 1e-6 absolute, the house bound for one-step
 * FP32-against-FP64 comparisons (the front end measured its worst at 6.9e-6 relative); a dropped term moves a value by
 * far more (the eq 18 sensitivity check below; production mutants of every term were run by hand and each fails
 * the one-step or the trajectory test, recorded in T2 ART/critique-73dd330-ART-q1c2.2.10-2026-12-07). The lattice,
 * 19 x 20, is wider than every kernel (W 13 x 13, H 17 x 17), so some cells see an unclipped window. Trajectories: the Phase 0 FP32 bound 7.52e-4 (T2 dyad_rdr/095-phase0),
 * absolute, the pre-registered tolerance for kit-against-FP64 runs. Kernel rows are checked bit for bit against an
 * FP32 dense loop, because their smallest taps sit below 7.52e-4 (ART-q1c2.2.5 critique).
 *
 * <p>Batch: member 1 runs the copy's stimulus and state; member 0 a different one, so a batch-stride slip shows.
 */
class LaminartV1ExpressionTest {

    static final int SMALL_ROWS = 6, SMALL_COLS = 7;
    static final int ROWS = 19, COLS = 20, K = 2, N = ROWS * COLS, NK = N * K, B = 2, MEMBER = 1;
    static final double REL = 1e-5, ABS = 1e-6, PHASE0 = 7.52e-4;
    static final float ATT_PEAK = .8f, ATT_ROW = 1.5f, ATT_COL = 2.5f;

    static Kernel[][] wSet(String base) {
        Kernel r1k1 = LaminartData.kernel(base + "-r1-k1", Bin.CENTRE), r2k1 = LaminartData.kernel(base + "-r2-k1", Bin.CENTRE);
        Kernel[][] out = new Kernel[K][K];
        out[0][0] = r1k1;
        out[1][0] = r2k1;
        out[1][1] = r1k1.rot90();
        out[0][1] = r2k1.rot90();
        return out;
    }

    /** A kernel weight at source minus target offset (dr, dc): element (dr + c, dc + c), 0 outside. */
    static double at(Kernel k, int dr, int dc) {
        int c = k.n() / 2, a = dr + c, b = dc + c;
        return a < 0 || b < 0 || a >= k.n() || b >= k.n() ? 0 : k.at(a, b);
    }

    static LaminartKernels kernels() {
        Kernel[][] wp = wSet("w-plus"), wm = wSet("w-minus");
        Kernel[] h = {LaminartData.kernel("h-v1-r1-k1", Bin.CENTRE), LaminartData.kernel("h-v1-r2-k2", Bin.CENTRE)};
        return new LaminartKernels(wp[0][0].n() / 2, (r, k, dr, dc) -> at(wp[r][k], dr, dc),
                                   (r, k, dr, dc) -> at(wm[r][k], dr, dc), h[0].n() / 2,
                                   (r, k, dr, dc) -> at(h[k], dr, dc));
    }

    static double[] image(long seed) { return image(seed, N); }

    static double[] image(long seed, int n) {
        var r = new Random(seed);
        double[] im = new double[n];
        for (int i = 0; i < n; i++) im[i] = r.nextDouble() < .35 ? .3 : 0;
        return im;
    }

    static float[] f(double[] d) {
        float[] o = new float[d.length];
        for (int i = 0; i < d.length; i++) o[i] = (float) d[i];
        return o;
    }

    static LaminartEquations copy() { return copy(ROWS, COLS); }

    static LaminartEquations copy(int rows, int cols) {
        return new LaminartEquations(rows, cols, image(7, rows * cols), ATT_PEAK, ATT_ROW, ATT_COL, Bin.CENTRE, false,
                                     false);
    }

    static LaminartCircuit circuit() { return circuit(ROWS, COLS); }

    static LaminartCircuit circuit(int rows, int cols) {
        var circ = new LaminartCircuit(new LaminartLattice(rows, cols, K), B, kernels());
        circ.stimulus(f(image(7, rows * cols)), MEMBER, ATT_PEAK, ATT_ROW, ATT_COL);
        circ.stimulus(f(image(8, rows * cols)), 0, 0f, 0f, 0f);
        return circ;
    }

    /** The copy's V1 arrays in the circuit's state order v+, v-, m, z, s, x, y, C. */
    static double[][] copyState(LaminartEquations eq) {
        var a = eq.v1;
        return new double[][] {eq.vPlus, eq.vMinus, a.m, a.z, a.s, a.x, a.y, a.c};
    }

    static final String[] NAMES = {"v+", "v-", "m", "z", "s", "x", "y", "C"};

    static float get(LaminartCircuit circ, int var, int cell, int b) {
        return circ.v1().state()[(circ.stateOffsets()[var] + cell) * B + b];
    }

    /** Seed both with the same state (across zero where a rectifier reads it), member 0 with other values. */
    static void seed(LaminartEquations eq, LaminartCircuit circ) {
        circ.solve(); // marks t = 0 solved; the seeded values below replace it
        var r = new Random(95);
        double[][] st = copyState(eq);
        double[] lo = {-.2, -.2, 0, -.1, 0, 0, -.4, 0}, span = {.7, .7, .6, .9, .6, .8, 1.1, 1.5};
        for (int v = 0; v < st.length; v++) {
            for (int i = 0; i < st[v].length; i++) {
                st[v][i] = lo[v] + span[v] * r.nextDouble();
                float[] slab = circ.v1().state();
                slab[(circ.stateOffsets()[v] + i) * B + MEMBER] = (float) st[v][i];
                slab[(circ.stateOffsets()[v] + i) * B] = (float) (lo[v] + span[v] * r.nextDouble());
            }
        }
    }

    static void close(double want, float got, double rel, double abs, String what) {
        assertTrue(Math.abs(got - want) <= abs + rel * Math.abs(want), what + ": want " + want + " got " + got);
    }

    static void assertSameState(LaminartEquations eq, LaminartCircuit circ, double rel, double abs, String when) {
        double[][] st = copyState(eq);
        for (int v = 0; v < st.length; v++) {
            for (int i = 0; i < st[v].length; i++) close(st[v][i], get(circ, v, i, MEMBER), rel, abs, when + " " + NAMES[v] + " " + i);
        }
    }

    static final String[] SCRATCH_NAMES = {"sum W- m", "sum W+ m", "sum H F(z)", "sum T+ s", "sum T- s"};

    /**
     * The reductions before their signal functions (the review of 73dd330 found f(sum W- m) saturated, so W- errors
     * did not reach the state): sum W- m, H F(z), T+ s, T- s at t and sum W+ m at t+dt (phase A'), against the copy,
     * which computes them at the same time points.
     */
    static void assertSameScratch(LaminartEquations eq, LaminartCircuit circ, String when) {
        var a = eq.v1;
        double[][] want = {a.wMinusM, a.wPlusM, a.hF, a.tpS, a.tmS};
        float[] scratch = circ.v1().scratch();
        for (int v = 0; v < want.length; v++) {
            int from = circ.scratchOffsets()[v + 2];
            for (int i = 0; i < want[v].length; i++) {
                close(want[v][i], scratch[(from + i) * B + MEMBER], REL, ABS, when + " " + SCRATCH_NAMES[v] + " " + i);
            }
        }
    }

    /** One K57 step from a seeded state: every V1 value of eqs 1-21 at t+dt matches the copy. */
    @Test
    void oneStepFromASeededStateIsEqs1To21() {
        var eq = copy();
        var circ = circuit();
        seed(eq, circ);
        eq.step(.1);
        circ.step(.1f);
        assertSameState(eq, circ, REL, ABS, "one step");
        assertSameScratch(eq, circ, "one step");
        double differ = 0;
        for (int i = 0; i < NK; i++) differ = Math.max(differ, Math.abs(get(circ, 5, i, 0) - get(circ, 5, i, MEMBER)));
        assertTrue(differ > 1e-3, "member 0 is its own run: " + differ);
    }

    /** From rest, through t = 0's solve and 2000 steps, within the Phase 0 bound at every 100th step. */
    @Test
    void aRunFromRestStaysWithinThePhase0Bound() {
        var eq = copy();
        var circ = circuit();
        circ.solve();
        assertSameState(eq, circ, 0, PHASE0, "t = 0");
        double worst = 0;
        for (int s = 1; s <= 2000; s++) {
            eq.step(.1);
            circ.step(.1f);
            if (s % 100 == 0) {
                assertSameState(eq, circ, 0, PHASE0, "step " + s);
                double[][] st = copyState(eq);
                for (int v = 0; v < st.length; v++) {
                    for (int i = 0; i < st[v].length; i++) worst = Math.max(worst, Math.abs(st[v][i] - get(circ, v, i, MEMBER)));
                }
            }
        }
        assertTrue(worst < PHASE0, "worst " + worst);
        double zMax = 0;
        for (int i = 0; i < NK; i++) zMax = Math.max(zMax, get(circ, 3, i, MEMBER));
        assertTrue(zMax > .05, "z carries signal: " + zMax);
    }

    /**
     * Run until the FP64 copy converges (max |dx/dt| <= 1e-7), within the Phase 0 bound there. The stop is checked to
     * be convergence after a real run, not a vacuous first-step exit. On a 6 x 7 lattice, about a second (at 19 x 20 it
     * takes nearly a minute); the kernel geometry is covered at 19 x 20 by the other tests.
     */
    @Test
    void aRunToTheCopysConvergenceStaysWithinThePhase0Bound() {
        var eq = copy(SMALL_ROWS, SMALL_COLS);
        var circ = circuit(SMALL_ROWS, SMALL_COLS);
        circ.solve();
        int s = 0;
        while (s < 100_000) {
            s++;
            eq.step(.1);
            circ.step(.1f);
            if (s == 1) assertTrue(eq.maxDxDt > 1e-7, "the copy's rate readout is live: " + eq.maxDxDt);
            if (eq.maxDxDt <= 1e-7) break;
        }
        assertTrue(s > 1000 && eq.maxDxDt <= 1e-7, "converged after a real run: step " + s + " rate " + eq.maxDxDt);
        assertSameState(eq, circ, 0, PHASE0, "converged at step " + s);
    }

    /** Rule 3 of Phase 0 for FP32 kit runs: to the t = 10000 cap (the FP32 residual never reaches 1e-7). */
    @Test
    @Tag("slow")
    void aRunToTheCapStaysWithinThePhase0Bound() {
        var eq = copy();
        var circ = circuit();
        circ.solve();
        for (int s = 1; s <= 100_000; s++) {
            eq.step(.1);
            circ.step(.1f);
        }
        assertSameState(eq, circ, 0, PHASE0, "at the cap");
    }

    /**
     * Sensitivity of eq 18, from the copy's own values after a step: eq 17's drive with its sign flipped, and the
     * (1 - y) factor dropped (y = (P - Q) / (1 + Q), the shunt with e = 0; lamina-9jj's reading), each move y by more
     * than 1000 times the one-step tolerance, so the one-step test sees either. It checks the tolerance's resolution,
     * not production; production mutants are recorded in the class doc.
     */
    @Test
    void theMutationsOfEq18AreVisible() {
        var eq = copy();
        var circ = circuit();
        seed(eq, circ);
        eq.step(.1);
        double flipped = 0, noFactor = 0;
        for (int i = 0; i < NK; i++) {
            double p = eq.v1.c[i] + 2.1 * eq.v1.x[i], q = eq.f(eq.v1.wPlusM[i]);
            flipped = Math.max(flipped, Math.abs((-p - q) / (1 - p + q) - eq.v1.y[i]));
            noFactor = Math.max(noFactor, Math.abs((p - q) / (1 + q) - eq.v1.y[i]));
        }
        assertTrue(flipped > 1e3 * REL && noFactor > 1e3 * REL, flipped + " " + noFactor);
    }

    /** The staged step allocates nothing, front end (simple and complex cells) included. */
    @Test
    void theStepAllocatesNothing() {
        var circ = circuit();
        for (int i = 0; i < 200; i++) circ.step(.1f);
        var bean = (com.sun.management.ThreadMXBean) java.lang.management.ManagementFactory.getThreadMXBean();
        long id = Thread.currentThread().threadId();
        long before = bean.getThreadAllocatedBytes(id);
        for (int i = 0; i < 200; i++) circ.step(.1f);
        long used = bean.getThreadAllocatedBytes(id) - before;
        assertTrue(used < 1000, "allocated " + used);
    }

    /**
     * Each kernel's rows as the circuit built them, bit for bit against an FP32 dense loop in source order over the
     * kernel's full radius; a dropped small tap or a short radius shows.
     */
    @Test
    void kernelRowsAreTheDenseLoopBitForBit() {
        var lattice = new LaminartLattice(ROWS, COLS, K);
        var kn = kernels();
        var r = new Random(17);
        float[] src = new float[NK];
        for (int i = 0; i < NK; i++) src[i] = r.nextFloat();
        LaminartLattice.OrientedWeight h = (a, k, dr, dc) -> a == k ? kn.h().at(a, k, dr, dc) : 0;
        // the circuit's own rows, V1's sums in construction order: A, B, W- m, W+ m, H F(z), T+ s, T- s
        WeightedSum[] sums = circuit().v1().sums();
        record Case(String name, int radius, LaminartLattice.OrientedWeight w, SparseRows rows) {}
        for (var c : new Case[] {new Case("W+", kn.wRadius(), kn.wPlus(), sums[3].byTarget()),
                                 new Case("W-", kn.wRadius(), kn.wMinus(), sums[2].byTarget()),
                                 new Case("H", kn.hRadius(), h, sums[4].byTarget())}) {
            SparseRows rows = c.rows();
            float[] got = run(rows, src);
            for (int j = 0; j < NK; j++) {
                int k = j / N, row = (j % N) / COLS, col = j % COLS;
                float acc = 0f;
                for (int a = 0; a < K; a++) {
                    for (int p = 0; p < ROWS; p++) {
                        for (int q = 0; q < COLS; q++) {
                            float w = (float) c.w().at(a, k, p - row, q - col);
                            if (Math.abs(p - row) <= c.radius() && Math.abs(q - col) <= c.radius() && w != 0f) {
                                acc += src[a * N + p * COLS + q] * w;
                            }
                        }
                    }
                }
                assertEquals(acc, got[j], 0f, c.name() + " row " + j);
            }
        }
    }

    static float[] run(SparseRows rows, float[] src) {
        float[][] t = new float[Source.TABLE_SIZE][];
        t[Source.INPUT] = src;
        t[Source.SCRATCH] = new float[rows.rows()];
        var pass = new SumPass(new WeightedSum(new Linear(1f, Source.input(0)), rows, 0), 1);
        pass.run(t, new float[pass.tmpSize()]);
        return t[Source.SCRATCH];
    }

    /** K5 (view 095): no LAMINART population carries a habituative gate or a rate gate other than none. */
    @Test
    void noPopulationCarriesAGate() throws IllegalAccessException {
        for (Layer l : circuit().v1().layers()) {
            assertEquals(0, l.gates().length, l + " has a habituative gate");
            for (var fld : l.getClass().getDeclaredFields()) {
                if (fld.getType() != RateGate.class) continue;
                fld.setAccessible(true);
                RateGate g = (RateGate) fld.get(l);
                assertEquals(1f, g.bias(), 0f, "rate gate bias");
                assertEquals(0f, g.slope(), 0f, "rate gate slope");
            }
        }
    }

    /** The A' set (lamina-9jj): only the sum of W+ m, which y reads; R, L and the rest stay phase A. */
    @Test
    void phaseAPrimeIsTheSumOfWPlusM() {
        var circ = circuit();
        var prime = circ.v1().primeReductions();
        assertEquals(1, prime.size());
        assertEquals(circ.scratchOffsets()[3] * B, ((WeightedSum) prime.get(0)).out());
    }
}
