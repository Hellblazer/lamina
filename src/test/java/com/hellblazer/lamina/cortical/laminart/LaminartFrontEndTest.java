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

    // ---- RDR-101 Step 2: the elongated filter at K = 12 ----

    static final LaminartLattice LAT12 = new LaminartLattice(31, 31, 12);

    /**
     * Moments of eq 10's elongated form at K = 12 (SDs .5 across, 1.5 along, offset .25 across), taken from the production
     * {@link LaminartFrontEnd#doogElongated} at real displacements, because a unit lattice cannot resolve an SD of 0.5 across
     * (the integer taps at plane 0 sit at x = -2 .. 2). D = g(x + d) - g(x - d) across (the positive lobe at -d, as eq 10), times
     * the along Gaussian. Along: the SD of the weight sum_x x D(a, x), which is the along Gaussian. Across: sum x^3 D / sum x D
     * = d^2 + 3 sigma^2 for the two offset Gaussians, so sigma^2 = (that - d^2) / 3.
     */
    @Test
    void theElongatedFilterHasSdsOneAndAHalfAlongAndAHalfAcross() {
        double d = .25, h = .02;
        for (int k : new int[] {0, 1, 3, 5, 6, 9, 11}) {
            double th = Math.PI * k / 12, cs = Math.cos(th), sn = Math.sin(th);
            double m1 = 0, m3 = 0, wa = 0, wa2 = 0;
            for (double a = -10; a <= 10; a += h) {
                double row = 0;
                for (double x = -4; x <= 4; x += h) {
                    // displacement (dc, dr) = x (cos th, sin th) + a (-sin th, cos th)
                    double dd = LaminartFrontEnd.doogElongated(th, x * sn + a * cs, x * cs - a * sn);
                    m1 += x * dd;
                    m3 += x * x * x * dd;
                    row += x * dd * h;
                }
                wa += row;
                wa2 += a * a * row;
            }
            double along = wa2 / wa, across = (m3 / m1 - d * d) / 3;
            assertEquals(2.25, along, .02 * 2.25, "along variance (SD 1.5), plane " + k);
            assertEquals(.25, across, .02 * .25, "across variance (SD 0.5), plane " + k);
            assertEquals(9.0, along / across, .02 * 9, "ratio of second moments, plane " + k);
        }
    }

    /**
     * The mass of each elongated lobe, [D]+ (eq 8) and [-D]+ (eq 9), summed over an interior target's taps, at every plane. The
     * continuum's is the across-edge profile's: D(x) = g(x + d) - g(x - d), SD 0.5, d 0.25, is positive for x < 0, so its positive lobe
     * has the mass Phi(d / SD) - Phi(-d / SD) = 0.3829, taken here by quadrature apart from the production code; the along-edge Gaussian has unit
     * mass. The taps integrate the rectified kernel, so every plane has it, to the cut at radius 5 (within 0.3%) and the planes agree
     * to 0.5%. The round K = 2 filter of eq 10 is the print's point-sampled one, 0.229, because an SD of 0.5 is below the lattice's
     * spacing; the K = 12 filter is not rescaled to it (RDR-101 Step 2 revision: the point-sampled lobe sum was 0.23 on the axis
     * planes and 0.37 at 15 degrees, and was rescaled per plane to 0.229).
     */
    @Test
    void theElongatedLobesCarryTheContinuumsMassOnEveryPlane() {
        double sd = .5, d = .25, h = 1e-4, want = 0;
        for (double x = -10 + h / 2; x < 0; x += h) {
            double up = Math.exp(-(x + d) * (x + d) / (2 * sd * sd)) / (sd * Math.sqrt(2 * Math.PI)), down = Math.exp(-(x - d) * (x - d) / (2 * sd * sd)) / (sd * Math.sqrt(2 * Math.PI));
            want += (up - down) * h;
        }
        assertEquals(.3829, want, 1e-4, "the continuum lobe mass");
        var elongated = new LaminartFrontEnd(LAT12, 1);
        StringBuilder sb = new StringBuilder("positive-lobe sum by plane, continuum " + String.format("%.4f", want) + ":");
        double lo = 1e9, hi = 0;
        for (int k = 0; k < 24; k++) {
            double got = lobeSum(elongated.lobe(k, true), 31, 31);
            sb.append(String.format(" %.4f", got));
            lo = Math.min(lo, got);
            hi = Math.max(hi, got);
            assertEquals(want, got, .003 * want, "positive lobe, filter " + k);
            assertEquals(want, lobeSum(elongated.lobe(k, false), 31, 31), .003 * want, "negative lobe, filter " + k);
        }
        System.out.println(sb);
        assertTrue(hi - lo < .005 * want, "the planes' lobe sums agree: " + lo + " to " + hi);
        var round = new LaminartFrontEnd(new LaminartLattice(31, 31, 2), 1);
        assertEquals(.2289, lobeSum(round.lobe(0, true), 31, 31), 1e-4, "the print's point-sampled K = 2 lobe, untouched");
    }

    private static double lobeSum(com.hellblazer.lamina.cortical.pathway.SparseRows rows, int r, int c) {
        int j = (r / 2) * c + c / 2;
        double sum = 0;
        for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) sum += rows.value()[p];
        return sum;
    }

    /** A unit-contrast straight step edge through the lattice centre, its normal at {@code th} (eq 10's offset axis), 8 x 8 coverage per cell. */
    static float[] stepEdge(LaminartLattice lat, double th) {
        float[] im = new float[lat.planeCells()];
        double cr = (lat.rows() - 1) / 2., cc = (lat.cols() - 1) / 2., nx = Math.cos(th), ny = Math.sin(th);
        for (int r = 0; r < lat.rows(); r++) {
            for (int c = 0; c < lat.cols(); c++) {
                int on = 0;
                for (int i = 0; i < 8; i++) {
                    for (int j = 0; j < 8; j++) {
                        double y = r - .5 + (i + .5) / 8 - cr, x = c - .5 + (j + .5) / 8 - cc;
                        if (nx * x + ny * y >= 0) on++;
                    }
                }
                im[r * lat.cols() + c] = on / 64f;
            }
        }
        return im;
    }

    /** Eq 1-3 retina, eq 4 at equilibrium with no feedback (v = u / (1 + u)), eqs 8-12: the peak of C_k over the central 13 x 13 cells, k = 0 .. K - 1. */
    static double[] peakComplexResponse(LaminartLattice lat, float[] image) {
        var front = new LaminartFrontEnd(lat, 1);
        int n = lat.planeCells();
        float[] up = new float[n], um = new float[n], v = new float[2 * n], c = new float[lat.cells()];
        front.retina(image, 0, up, um, 0);
        for (int i = 0; i < n; i++) {
            v[i] = up[i] / (1 + up[i]);
            v[n + i] = um[i] / (1 + um[i]);
        }
        front.simpleCells(v, 0, n, c, 0);
        double[] peak = new double[lat.orientations()];
        for (int k = 0; k < peak.length; k++) {
            for (int r = lat.rows() / 2 - 6; r <= lat.rows() / 2 + 6; r++) {
                for (int q = lat.cols() / 2 - 6; q <= lat.cols() / 2 + 6; q++) peak[k] = Math.max(peak[k], c[lat.index(r, q, k)]);
            }
        }
        return peak;
    }

    /**
     * R7 (RDR-101): a plane 30 degrees off the edge gets at most 0.6 of the aligned plane's complex-cell response (R7's continuous
     * value for ratio 3 is 0.50; the round filter's is 0.87). At K = 12 the planes are 15 degrees apart, so 15, 30, 45 and 60 degrees
     * are planes 1 to 4 over from the aligned one, both ways; the measured ratios are printed.
     */
    @Test
    void aPlaneThirtyDegreesOffTheEdgeRespondsAtMostSixTenthsOfTheAlignedPlane() {
        StringBuilder report = new StringBuilder("complex-cell response to a unit step edge, K = 12, ratio to the aligned plane (central 13 x 13 peak):");
        for (int aligned : new int[] {0, 3, 6}) {
            double[] peak = peakComplexResponse(LAT12, stepEdge(LAT12, Math.PI * aligned / 12));
            for (int k = 0; k < 12; k++) if (k != aligned) assertTrue(peak[aligned] > peak[k], "plane " + aligned + " is the aligned one, not " + k);
            report.append("\n  aligned plane ").append(aligned).append(", degrees off (+ / -):");
            for (int off = 1; off <= 4; off++) {
                double up = peak[(aligned + off) % 12] / peak[aligned], down = peak[(aligned - off + 12) % 12] / peak[aligned];
                report.append(String.format(" %d: %.3f / %.3f;", 15 * off, up, down));
                if (off == 2) {
                    assertTrue(up <= .6, "30 degrees off, +: " + up);
                    assertTrue(down <= .6, "30 degrees off, -: " + down);
                }
            }
        }
        System.out.println(report);
    }

    /** A unit-contrast step edge, its normal at {@code th}, through the point {@code off} cells along the normal from the lattice centre, 8 x 8 coverage per cell. */
    static float[] stepEdgeAt(LaminartLattice lat, double th, double off) {
        float[] im = new float[lat.planeCells()];
        double cr = (lat.rows() - 1) / 2., cc = (lat.cols() - 1) / 2., nx = Math.cos(th), ny = Math.sin(th);
        for (int r = 0; r < lat.rows(); r++) {
            for (int c = 0; c < lat.cols(); c++) {
                int on = 0;
                for (int i = 0; i < 8; i++) {
                    for (int j = 0; j < 8; j++) {
                        double y = r - .5 + (i + .5) / 8 - cr, x = c - .5 + (j + .5) / 8 - cc;
                        if (nx * x + ny * y - off > 0) on++;
                    }
                }
                im[r * lat.cols() + c] = on / 64f;
            }
        }
        return im;
    }

    /**
     * The complex-cell response of every plane k to an aligned edge at plane p = 0 .. 5, [p][k], each summed over the cells within 8 of
     * the edge's centre along it and 3.5 across it, averaged over 16 offsets across a cell: the retina, eq 4 at equilibrium with no
     * feedback, and eqs 8-12 as the production class runs them, on a 41 x 41 lattice (wider than the strip by the retina's and the
     * filter's reach, so the lattice border is out of it). A sum along the edge is the quantity that does not depend on where the edge
     * falls on the lattice; the response at one cell does.
     */
    static double[][] stripResponse(LaminartLattice lat) {
        var front = new LaminartFrontEnd(lat, 1);
        int n = lat.planeCells(), mid = lat.rows() / 2;
        double[][] resp = new double[6][13]; // [p][k] for k < 12; [p][12] the edge's own plane's lobe response R before eq 11's minimum, both polarities
        for (int p = 0; p < 6; p++) {
            double th = Math.PI * p / 12, cs = Math.cos(th), sn = Math.sin(th);
            for (int o = 0; o < 16; o++) {
                double off = (o + .5) / 16 - .5;
                float[] up = new float[n], um = new float[n], v = new float[2 * n], c = new float[lat.cells()];
                front.retina(stepEdgeAt(lat, th, off), 0, up, um, 0);
                for (int i = 0; i < n; i++) {
                    v[i] = up[i] / (1 + up[i]);
                    v[n + i] = um[i] / (1 + um[i]);
                }
                front.simpleCells(v, 0, n, c, 0);
                for (int r = 0; r < lat.rows(); r++) {
                    for (int q = 0; q < lat.cols(); q++) {
                        double dx = q - mid, dy = r - mid, across = dx * cs + dy * sn - off, along = -dx * sn + dy * cs;
                        if (Math.abs(across) > 3.5 || Math.abs(along) > 8) continue;
                        for (int k = 0; k < 12; k++) resp[p][k] += c[k * n + lat.planeIndex(r, q)] / 16;
                        for (int pol = 0; pol < 2; pol++) { // eq 8: R_k = sum [D_k]+ ([v+]+ - [v-]+), k = p and its opposite polarity p + 12
                            var rows = front.lobe(p + 12 * pol, true);
                            int j = lat.planeIndex(r, q);
                            double rk = 0;
                            for (int t = rows.start()[j]; t < rows.start()[j + 1]; t++) rk += rows.value()[t] * (Math.max(v[rows.column()[t]], 0) - Math.max(v[n + rows.column()[t]], 0));
                            resp[p][12] += Math.max(rk, 0) / 16;
                        }
                    }
                }
            }
        }
        return resp;
    }

    static final double[][] STRIP = stripResponse(new LaminartLattice(41, 41, 12));

    /**
     * Per edge plane p = 0 .. 5, S = (the complex-cell response of all 12 planes) / (the response of plane p), from {@link #STRIP}.
     */
    static double[] stripS() {
        double[] s = new double[6];
        for (int p = 0; p < 6; p++) {
            double all = 0;
            for (int k = 0; k < 12; k++) all += STRIP[p][k];
            s[p] = all / STRIP[p][p];
        }
        return s;
    }

    /**
     * The aligned edge's response summed along it, per plane (RDR-101 Step 2 revision), by the same measure as the point-sampled,
     * mass-rescaled filter it replaces (own-plane response per unit edge length, planes 0, 15, 30, 45 degrees): 0.7005, 0.6207, 0.6290,
     * 0.8060, a 30% spread, against 0.6464, 0.6462, 0.6437, 0.7375 now. The three planes below 45 degrees agree to 0.4%; the 45 degree plane is
     * 14% above, and that excess is in eq 11's minimum, not the filter: the lobe response R before the minimum, summed along the
     * edge, is the same on every plane to 5% (2.378, 2.337, 2.302, 2.404 over the 16 cells), but min(R, L) on a lattice whose spacing across a
     * diagonal is 0.71 samples the position tuning (about a cell wide) more finely than at the axis, and a sharp edge gives it more
     * (on an edge ramped over an SD of 1 cell the 45 degree plane is within 0.3% of the axis plane). A gain on the filter would
     * scale min(R, L) with it and so equalize this edge only. The tuning about the preferred plane is symmetric where the old
     * filter's was not (plane 1: its neighbour toward the axis 0.720 against 1.173 away).
     */
    @Test
    void anAlignedEdgeDrivesEveryPlaneAboutEquallyAndTheTuningIsSymmetric() {
        double lo = 1e9, hi = 0, linLo = 1e9, linHi = 0;
        StringBuilder sb = new StringBuilder("aligned-edge response summed along the edge (16 cells), own plane, lobe response R (tuning +-1 / +-2):");
        for (int p = 0; p < 6; p++) {
            double own = STRIP[p][p], lin = STRIP[p][12];
            lo = Math.min(lo, own);
            hi = Math.max(hi, own);
            linLo = Math.min(linLo, lin);
            linHi = Math.max(linHi, lin);
            double up1 = STRIP[p][(p + 1) % 12] / own, dn1 = STRIP[p][(p + 11) % 12] / own, up2 = STRIP[p][(p + 2) % 12] / own, dn2 = STRIP[p][(p + 10) % 12] / own;
            sb.append(String.format("%n  plane %d: %.4f, R %.4f (%.3f %.3f / %.3f %.3f)", p, own, lin, up1, dn1, up2, dn2));
            for (int k = 0; k < 12; k++) if (k != p) assertTrue(STRIP[p][k] < own, "plane " + p + " answers its own edge best, not " + k);
            assertEquals(up1, dn1, .05 * Math.max(up1, dn1), "the neighbours 15 degrees either side, plane " + p);
            assertEquals(up2, dn2, .15 * Math.max(up2, dn2), "the planes 30 degrees either side, plane " + p);
        }
        System.out.println(sb);
        assertTrue(linHi - linLo < .05 * linLo, "the lobe response along the edge, before eq 11's minimum: " + linLo + " to " + linHi);
        assertTrue(hi - lo < .17 * lo, "own-plane drive over the planes: " + lo + " to " + hi);
        for (int p : new int[] {1, 2}) assertEquals(STRIP[0][0], STRIP[p][p], .01 * STRIP[0][0], "plane " + p + " against the axis plane");
    }

    /**
     * RDR-101 Step 3: S_12 is computed by the production front end at K = 12 and exceeds 1; it is 1 at K = 2. It is the mean over the
     * edge planes of S, the response summed over the planes to an edge over the edge's own plane's, each summed along the edge; the
     * test takes S per edge plane on a larger lattice with more offsets and finds every plane within 5% of the mean and the production value
     * is their mean to 2%. (S at the one cell an edge passes through, at its centre, is 4.80 for plane 0 and 3.82 for plane 1: where
     * the edge falls on the lattice, which a sum along the edge averages out, decides it.)
     */
    @Test
    void s12IsComputedAtConstructionAndIsTheMeanOfSOverTheEdgePlanes() {
        var front = new LaminartFrontEnd(new LaminartLattice(9, 9, 12), 1);
        System.out.println("S_12 = " + front.s12());
        assertTrue(front.s12() > 1, "S_12 " + front.s12());
        assertEquals(front.s12(), new LaminartFrontEnd(new LaminartLattice(5, 7, 12), 2).s12(), 0, "one value for every K = 12 front end");
        assertEquals(1.0, new LaminartFrontEnd(new LaminartLattice(9, 9, 2), 1).s12(), 0);
        double[] s = stripS();
        double mean = 0, lo = 1e9, hi = 0;
        for (double v : s) {
            mean += v / s.length;
            lo = Math.min(lo, v);
            hi = Math.max(hi, v);
        }
        System.out.printf("S per edge plane 0..5: %.3f %.3f %.3f %.3f %.3f %.3f, mean %.3f; S_12 %.3f%n", s[0], s[1], s[2], s[3], s[4], s[5], mean, front.s12());
        assertTrue(mean - lo < .05 * mean && hi - mean < .05 * mean, "S is within 5% of its mean on every edge plane: " + lo + " to " + hi);
        assertEquals(mean, front.s12(), .02 * mean, "S_12 against the test's own mean over the planes");
    }

    /** Eqs 6 and 7 at K = 12 are the printed C1 sum_k x and C2 sum_pqk G x times 1 / S_12, through the production WeightedSum; at K = 2 they are the printed sums. */
    @Test
    void eqs6And7AtTwelvePlanesAreThePrintedSumsOverS12() {
        for (int planes : new int[] {2, 12}) {
            var lat = new LaminartLattice(7, 8, planes);
            var front = new LaminartFrontEnd(lat, 1);
            int n = lat.planeCells(), nk = lat.cells();
            var rnd = new Random(7);
            float[] x = new float[nk];
            for (int i = 0; i < nk; i++) x[i] = rnd.nextFloat();
            float[][] t = new float[Source.TABLE_SIZE][];
            t[Source.CUR] = x;
            t[Source.SCRATCH] = new float[2 * n];
            for (WeightedSum w : front.feedback(Source.cur(0), 0, n)) {
                var pass = new SumPass(w, 1);
                pass.run(t, new float[pass.tmpSize()]);
            }
            double inv = 1 / front.s12();
            for (int r = 0; r < lat.rows(); r++) {
                for (int c = 0; c < lat.cols(); c++) {
                    double a = 0, b = 0;
                    for (int k = 0; k < planes; k++) {
                        a += x[lat.index(r, c, k)]; // eq 6: A = C1 sum_k x
                        for (int p = Math.max(0, r - 4); p <= Math.min(lat.rows() - 1, r + 4); p++) {
                            for (int q = Math.max(0, c - 4); q <= Math.min(lat.cols() - 1, c + 4); q++) {
                                b += LaminartFrontEnd.gauss(p - r, q - c) * x[lat.index(p, q, k)]; // eq 7: B = C2 sum_pqk G x_pqk
                            }
                        }
                    }
                    int j = lat.planeIndex(r, c);
                    assertEquals(LaminartFrontEnd.C1 * a * inv, t[Source.SCRATCH][j], 1e-5 * Math.abs(LaminartFrontEnd.C1 * a * inv) + 1e-6, "A, K " + planes);
                    assertEquals(LaminartFrontEnd.C2 * b * inv, t[Source.SCRATCH][n + j], 1e-5 * Math.abs(LaminartFrontEnd.C2 * b * inv) + 1e-6, "B, K " + planes);
                }
            }
        }
    }
}
