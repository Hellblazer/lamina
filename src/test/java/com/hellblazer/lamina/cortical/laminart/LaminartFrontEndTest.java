// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.layer.EquilibriumLayer;
import com.hellblazer.lamina.cortical.layer.Layer23;
import com.hellblazer.lamina.cortical.layer.Shunt;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.Product;
import com.hellblazer.lamina.cortical.pathway.Rectified;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.SumPass;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Reference;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Sample;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Subject;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static com.hellblazer.lamina.cortical.pathway.Source.input;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-095 Phase 1 Step 5 (K56): the front end in the loop. Retina, LGN, simple and complex cells and the LGN feedback
 * against the FP64 copy {@link LaminartEquations} (guarded by {@link LaminartEquationsStepTest}), and the LGN step
 * against the printed eq 4 through the {@link OdeFidelityChecker}.
 *
 * <p>A 6 by 7 lattice (non-square), batch 2: member 1 carries the copy's values, member 0 different ones, so a
 * batch-stride error shows. Algebraic comparisons to the copy hold to {@value #REL} relative, {@value #ABS} absolute:
 * the FP32 error of one evaluation, tighter than the A0 bar. The closed-loop step runs in the K56(c) order: v from x
 * at t, the chain from v(t + dt), x at equilibrium; Step 6 (K57) makes that the production order (lamina-9jj).
 */
class LaminartFrontEndTest {

    static final int ROWS = 6, COLS = 7, K = 2, B = 2, MEMBER = 1;
    static final int N = ROWS * COLS, NK = N * K;
    static final double REL = 1e-5, ABS = 1e-6;
    static final float DT = .1f;

    final LaminartLattice lattice = new LaminartLattice(ROWS, COLS, K);
    final LaminartFrontEnd fe = new LaminartFrontEnd(lattice, B);

    static double[] image() {
        var in = new double[N];
        for (int i = 0; i < ROWS; i++) in[i * COLS + 3] = .6; // a vertical bar
        in[2 * COLS + 5] = .4;
        return in;
    }

    static void close(double want, float got, String what) {
        assertTrue(Math.abs(got - want) <= ABS + REL * Math.abs(want), what + ": want " + want + " got " + got);
    }

    /** The copy, its v and layer 6 x seeded, so A, B, the LGN and the chain all carry signal. */
    static LaminartEquations seeded() {
        var eq = new LaminartEquations(ROWS, COLS, image(), .8, 2, 3, Bin.CENTRE, false);
        var r = new Random(56);
        for (int i = 0; i < N; i++) {
            eq.vPlus[i] = .7 * r.nextDouble() - .2; // across 0, so eq 8's rectifiers act
            eq.vMinus[i] = .7 * r.nextDouble() - .2;
        }
        for (int c = 0; c < NK; c++) eq.v1.x[c] = .8 * r.nextDouble();
        return eq;
    }

    /** Member 1 from the copy's plane array, member 0 from noise. */
    static float[] batched(double[] plane, int cells, long seed) {
        var r = new Random(seed);
        float[] out = new float[cells * B];
        for (int i = 0; i < cells; i++) {
            out[i * B] = r.nextFloat();
            out[i * B + MEMBER] = (float) plane[i];
        }
        return out;
    }

    @Test
    void retinaIsEqs1To3() {
        var eq = new LaminartEquations(ROWS, COLS, image(), 0, 0, 0, Bin.CENTRE, false);
        float[] img = new float[N];
        double[] d = image();
        for (int i = 0; i < N; i++) img[i] = (float) d[i];
        float[] up = new float[N * B], um = new float[N * B];
        fe.retina(img, MEMBER, up, um, 0);
        fe.retina(new float[N], 0, up, um, 0); // member 0 sees no image
        for (int i = 0; i < N; i++) {
            close(Math.max(eq.uPlus[i], 0), up[i * B + MEMBER], "[u+]+ at " + i);
            close(Math.max(eq.uMinus[i], 0), um[i * B + MEMBER], "[u-]+ at " + i);
            assertEquals(0f, up[i * B], "member 0");
        }
    }

    /**
     * Eqs 6 and 7 against the copy. Eq 7 prints B_ij = C2 sum_pqk G_pq(i, j, sigma1) x_ijk, with x indexed by the
     * output cell; it is read as x_pqk, the Gaussian spread of layer 6 off-surround onto nearby LGN cells the text
     * describes (class I, lamina-jc5, T2 dyad_rdr/095-phase0 Step 1). The copy and the kit both read x_pqk.
     */
    @Test
    void feedbackSumsAreEqs6And7() {
        var eq = seeded();
        double[] x = eq.v1.x.clone();
        eq.step(DT); // stage 1 writes A and B from x at t
        float[][] t = new float[Source.TABLE_SIZE][];
        t[Source.CUR] = batched(x, NK, 6);
        t[Source.SCRATCH] = new float[2 * N * B];
        for (WeightedSum w : fe.feedback(Source.cur(0), 0, N * B)) {
            var pass = new SumPass(w, B);
            pass.run(t, new float[pass.tmpSize()]);
        }
        for (int i = 0; i < N; i++) {
            close(eq.cellA[i], t[Source.SCRATCH][i * B + MEMBER], "A at " + i);
            close(eq.cellB[i], t[Source.SCRATCH][N * B + i * B + MEMBER], "B at " + i);
        }
    }

    @Test
    void simpleAndComplexCellsAreEqs8To12() {
        var eq = seeded();
        eq.step(DT); // C from v(t + dt)
        float[] v = new float[2 * N * B];
        System.arraycopy(batched(eq.vPlus, N, 8), 0, v, 0, N * B);
        System.arraycopy(batched(eq.vMinus, N, 9), 0, v, N * B, N * B);
        float[] c = new float[NK * B];
        fe.simpleCells(v, 0, N * B, c, 0);
        double peak = 0;
        for (int k = 0; k < NK; k++) {
            close(eq.v1.c[k], c[k * B + MEMBER], "C at " + k);
            peak = Math.max(peak, eq.v1.c[k]);
        }
        assertTrue(peak > .1, "the bar must reach C: " + peak);
    }

    // ---------------------------------------------------------------- eq 4 through the checker

    /** INPUT: [u]+ at 0, A at N*B, B at 2N*B, zeros at 3N*B (the control's A). */
    static Subject lgnSubject(Layer23 lgn) {
        int n = N * B;
        float[][] t = new float[Source.TABLE_SIZE][];
        t[Source.CUR] = new float[n];
        t[Source.SCRATCH] = new float[1];
        t[Source.INPUT] = new float[4 * n];
        float[] next = new float[n];
        return new Subject() {
            @Override public int stateSize() { return n; }

            @Override public void load(float[] state) { System.arraycopy(state, 0, t[Source.CUR], 0, n); }

            @Override public void step(float[] in, float dt) {
                System.arraycopy(in, 0, t[Source.INPUT], 0, 3 * n);
                lgn.step(t, next, B, dt);
                System.arraycopy(next, 0, t[Source.CUR], 0, n);
            }

            @Override public void read(float[] out) { System.arraycopy(t[Source.CUR], 0, out, 0, n); }
        };
    }

    /** Eq 4 in FP64: dv/dt = delta_v (-v + (1 - v)[u]+(1 + A) - (1 + v) B). */
    static final Reference EQ4 = (state, in, out) -> {
        int n = N * B;
        for (int k = 0; k < n; k++) {
            double v = state[k], u = in[k], a = in[n + k], b = in[2 * n + k];
            out[k] = LaminartFrontEnd.DELTA_V * (-v + (1 - v) * u * (1 + a) - (1 + v) * b);
        }
    };

    static List<Sample> lgnSamples() {
        var r = new Random(4);
        int n = N * B;
        int[] slots = new int[n];
        for (int k = 0; k < n; k++) slots[k] = k;
        var out = new ArrayList<Sample>();
        for (int s = 0; s < 30; s++) {
            float[] state = new float[n];
            for (int k = 0; k < n; k++) state[k] = .05f + .9f * r.nextFloat();
            float[] in = new float[3 * n];
            for (int k = 0; k < n; k++) {
                in[k] = r.nextFloat(); // [u]+
                in[n + k] = .2f + 1.8f * r.nextFloat(); // A, nonzero
                in[2 * n + k] = .5f * r.nextFloat(); // B
            }
            out.add(new Sample("s" + s, state, in, slots));
        }
        return out;
    }

    @Test
    void lgnIntegratesEq4TermByTermWithANonzero() {
        int n = N * B;
        var lgn = fe.lgn(0, input(0), input(n), input(2 * n));
        var report = OdeFidelityChecker.check(lgnSubject(lgn), EQ4, lgnSamples(), OdeFidelityChecker.DEFAULT_DT);
        assertTrue(report.passed(), report.summary());
    }

    @Test
    void lgnWithoutTheProductTermIsRefused() {
        int n = N * B;
        var lgn = fe.lgn(0, input(0), input(3 * n), input(2 * n)); // A read from zeros: [u]+ A dropped
        var report = OdeFidelityChecker.check(lgnSubject(lgn), EQ4, lgnSamples(), OdeFidelityChecker.DEFAULT_DT);
        assertTrue(report.violations().size() > report.components() / 2, report.summary());
    }

    // ---------------------------------------------------------------- the loop

    /**
     * One closed-loop step in the K56(c) order against the copy's step: A and B from x at t, both LGN populations
     * stepped, C from v(t + dt), then layer 6 x at equilibrium (eq 15) from C(t + dt) and the copy's z(t + dt),
     * x_V2(t + dt) and att, through {@link EquilibriumLayer}.
     */
    @Test
    void closedLoopStepMatchesTheCopy() {
        var eq = seeded();
        int n = N * B, nk = NK * B;
        // slab: v+ at 0, v- at n, x at 2n; input: [u+]+ at 0, [u-]+ at n, z at 2n, x_V2 at 2n+nk, att at 2n+2nk,
        // C at 2n+3nk; scratch: A at 0, B at n
        float[] img = new float[N];
        for (int i = 0; i < N; i++) img[i] = (float) image()[i];
        float[][] t = new float[Source.TABLE_SIZE][];
        t[Source.CUR] = new float[2 * n + nk];
        t[Source.SCRATCH] = new float[2 * n];
        t[Source.INPUT] = new float[2 * n + 4 * nk];
        float[] uP = new float[n], uM = new float[n];
        fe.retina(img, MEMBER, uP, uM, 0);
        fe.retina(img, 0, uP, uM, 0);
        System.arraycopy(uP, 0, t[Source.INPUT], 0, n);
        System.arraycopy(uM, 0, t[Source.INPUT], n, n);
        System.arraycopy(batched(eq.vPlus, N, 1), 0, t[Source.CUR], 0, n);
        System.arraycopy(batched(eq.vMinus, N, 2), 0, t[Source.CUR], n, n);
        System.arraycopy(batched(eq.v1.x, NK, 3), 0, t[Source.CUR], 2 * n, nk);

        var vp = fe.lgn(0, input(0), Source.scratch(0), Source.scratch(n));
        var vm = fe.lgn(n, input(n), Source.scratch(0), Source.scratch(n));
        var sums = fe.feedback(Source.cur(2 * n), 0, n);
        var xLayer = new EquilibriumLayer(2 * n, NK, new Shunt(1f, 1f, 0f, 1f),
                                          new Term[] {new Linear((float) LaminartEquations.ALPHA, input(2 * n + 3 * nk)),
                                                      new Rectified((float) LaminartEquations.PHI, input(2 * n),
                                                                    (float) LaminartEquations.THETA_F),
                                                      new Linear((float) LaminartEquations.V21, input(2 * n + nk)),
                                                      new Linear(1f, input(2 * n + 2 * nk))}, new Term[0]);

        eq.step(DT);
        // the copy's z(t + dt), x_V2(t + dt) and att, oriented, into the input
        double[] att = new double[NK];
        for (int c = 0; c < NK; c++) att[c] = eq.att[c % N];
        System.arraycopy(batched(eq.v1.z, NK, 4), 0, t[Source.INPUT], 2 * n, nk);
        System.arraycopy(batched(eq.v2.x, NK, 5), 0, t[Source.INPUT], 2 * n + nk, nk);
        System.arraycopy(batched(att, NK, 7), 0, t[Source.INPUT], 2 * n + 2 * nk, nk);

        // K56(c): reductions from t, v from x at t
        for (WeightedSum w : sums) {
            var pass = new SumPass(w, B);
            pass.run(t, new float[pass.tmpSize()]);
        }
        float[] next = t[Source.CUR].clone();
        vp.step(t, next, B, DT);
        vm.step(t, next, B, DT);
        System.arraycopy(next, 0, t[Source.CUR], 0, 2 * n);
        // the chain from v(t + dt)
        fe.simpleCells(t[Source.CUR], 0, n, t[Source.INPUT], 2 * n + 3 * nk);
        // x at equilibrium from C(t + dt)
        xLayer.step(t, next, B, DT);

        for (int i = 0; i < N; i++) {
            close(eq.vPlus[i], next[i * B + MEMBER], "v+ at " + i);
            close(eq.vMinus[i], next[n + i * B + MEMBER], "v- at " + i);
        }
        for (int c = 0; c < NK; c++) {
            close(eq.v1.c[c], t[Source.INPUT][2 * n + 3 * nk + c * B + MEMBER], "C at " + c);
            close(eq.v1.x[c], next[2 * n + c * B + MEMBER], "x at " + c);
        }
    }

    /** 094 view: with x frozen, recomputing A and B each step equals the open-loop front end (A and B computed once). */
    @Test
    void loopWithXFrozenEqualsTheOpenLoop() {
        var eq = seeded();
        int n = N * B, nk = NK * B;
        float[] img = new float[N];
        for (int i = 0; i < N; i++) img[i] = (float) image()[i];
        float[][] loop = new float[Source.TABLE_SIZE][], open = new float[Source.TABLE_SIZE][];
        for (float[][] t : new float[][][] {loop, open}) {
            t[Source.CUR] = new float[n + nk];
            t[Source.SCRATCH] = new float[2 * n];
            t[Source.INPUT] = new float[n];
            float[] um = new float[n];
            fe.retina(img, MEMBER, t[Source.INPUT], um, 0);
            fe.retina(img, 0, t[Source.INPUT], um, 0);
            System.arraycopy(batched(eq.vPlus, N, 1), 0, t[Source.CUR], 0, n);
            System.arraycopy(batched(eq.v1.x, NK, 3), 0, t[Source.CUR], n, nk);
        }
        var sums = fe.feedback(Source.cur(n), 0, n);
        var lgn = fe.lgn(0, input(0), Source.scratch(0), Source.scratch(n));
        for (WeightedSum w : sums) { // open loop: once
            var pass = new SumPass(w, B);
            pass.run(open, new float[pass.tmpSize()]);
        }
        for (int s = 0; s < 20; s++) {
            for (WeightedSum w : sums) {
                var pass = new SumPass(w, B);
                pass.run(loop, new float[pass.tmpSize()]);
            }
            for (float[][] t : new float[][][] {loop, open}) {
                float[] next = t[Source.CUR].clone();
                lgn.step(t, next, B, DT);
                t[Source.CUR] = next;
            }
        }
        for (int k = 0; k < n; k++) {
            assertEquals(Float.floatToRawIntBits(open[Source.CUR][k]), Float.floatToRawIntBits(loop[Source.CUR][k]),
                         "v at " + k);
        }
    }

    /** Product is its own term: a * b * coef at the cell, read from two sources. */
    @Test
    void productTermIsTheCellwiseProduct() {
        float[][] t = new float[Source.TABLE_SIZE][];
        t[Source.INPUT] = new float[] {.5f, 2f};
        t[Source.CUR] = new float[] {3f, .25f, .7f, .9f};
        // source and factor in different buffers, so a fill or eval that reads the factor from the source's buffer fails
        var product = new Product(3f, input(0), Source.cur(0));
        var set = new com.hellblazer.lamina.cortical.pathway.TermSet(2, product);
        assertEquals(.5f * 3f * 3f, set.eval(t, 0, 0, 0), 0f);
        assertEquals(2f * .25f * 3f, set.eval(t, 1, 1, 0), 0f);
        float[] out = new float[2];
        set.fill(t, out, 1);
        assertEquals(.5f * 3f * 3f, out[0], 0f);
        assertEquals(2f * .25f * 3f, out[1], 0f);

        // mixed with other kinds: distinct value slots, each holding its own term's value after eval
        var linear = new Linear(2f, input(0));
        var gated = new com.hellblazer.lamina.cortical.pathway.Gated(1.5f, input(0), 2);
        var mixed = new com.hellblazer.lamina.cortical.pathway.TermSet(2, linear, product, gated);
        int sl = mixed.slotOf(linear), sp = mixed.slotOf(product), sg = mixed.slotOf(gated);
        assertTrue(sl >= 0 && sp >= 0 && sg >= 0 && sl != sp && sp != sg && sl != sg, sl + " " + sp + " " + sg);
        float sum = mixed.eval(t, 1, 1, 0);
        float[] v = mixed.values();
        assertEquals(2f * 2f, v[sl], 0f);
        assertEquals(2f * .25f * 3f, v[sp], 0f);
        assertEquals(1.5f * 2f * .9f, v[sg], 1e-7f);
        assertEquals(v[sl] + v[sp] + v[sg], sum, 1e-6f);
        float[] mixedOut = new float[2];
        mixed.fill(t, mixedOut, 1);
        assertEquals(2f * .5f + .5f * 3f * 3f + 1.5f * .5f * .7f, mixedOut[0], 1e-6f);
        assertEquals(sum, mixedOut[1], 1e-6f);
    }

    /** Eq 10 (R&G 2001 p. 22), written out again here: D at offset (dr rows, dc columns), sigma2 0.5, offset sigma2/2 along (cos th, sin th). */
    static double eq10(double th, int dr, int dc) {
        double s2 = .25, dl = .25;
        double ax = dc + dl * Math.cos(th), ay = dr + dl * Math.sin(th), bx = dc - dl * Math.cos(th), by = dr - dl * Math.sin(th);
        return (Math.exp(-(ax * ax + ay * ay) / (2 * s2)) - Math.exp(-(bx * bx + by * by) / (2 * s2))) / (2 * Math.PI * s2);
    }

    /**
     * RDR-101 Step 1: at K = 2 the production front end's [D]+ (eq 8) and [-D]+ (eq 9) rows are, tap for tap, eq 10 at
     * theta = pi k / K, k = 0 .. 2K - 1, radius 3, rounded to float, zero taps skipped; no tap is missing and none is extra.
     */
    @Test
    void theTwoPlaneFiltersAreEq10ValueForValue() {
        var lat = new LaminartLattice(9, 8, 2);
        var front = new LaminartFrontEnd(lat, 1);
        for (int k = 0; k < 4; k++) {
            double th = Math.PI * k / 2;
            for (boolean positive : new boolean[] {true, false}) {
                var rows = front.lobe(k, positive);
                int taps = 0;
                for (int j = 0; j < lat.planeCells(); j++) {
                    int r = j / lat.cols(), c = j % lat.cols(), at = rows.start()[j];
                    for (int p = Math.max(0, r - 3); p <= Math.min(lat.rows() - 1, r + 3); p++) {
                        for (int q = Math.max(0, c - 3); q <= Math.min(lat.cols() - 1, c + 3); q++) {
                            double d = eq10(th, p - r, q - c);
                            float want = (float) Math.max(positive ? d : -d, 0);
                            if (want == 0f) continue;
                            assertEquals(p * lat.cols() + q, rows.column()[at], "plane " + k + " target " + j + " tap " + at);
                            assertEquals(want, rows.value()[at], 1e-7f * Math.abs(want), "eq 10, plane " + k + " target " + j + " tap " + at);
                            at++;
                            taps++;
                        }
                    }
                    assertEquals(at, rows.start()[j + 1], "an extra tap at plane " + k + " target " + j);
                }
                assertTrue(taps > 0, "plane " + k + " has taps");
            }
        }
    }
}
