// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import com.hellblazer.lamina.cortical.kernel.Signal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * K60 (RDR-099 Phase 1 Step 1): the instar law, KG14 eq 12 (Kazerounian &amp; Grossberg 2014, p. 11) and G08 eq 6
 * (Grossberg &amp; Pearson 2008, p. 098), driven through the production {@link InstarLaw}.
 *
 * <pre>
 *   eq 12  dW_ij/dt = alpha f(c_j) [(1 - W_ij) x_i - W_ij sum_{k != i} x_k],  alpha = .001,
 *          f(c) = c^2 / (c^2 + .75^2)  (eq 9; rectified); the sum is over every active item k != i (eq 13: W_ij ->
 *          x_i / sum_k x_k), not only the chunk's own items (RDR-099 OR-3, revised 2026-12-09)
 *   eq 6   dW_ij/dt = a1 f2(C_j) [(1 - W_ij) d1 X_i - h1 W_ij sum_{k != i} X_k],  a1 = d1 = 1, h1 = 2,
 *          f2(C) = C^3 / (1e-5^3 + C^3)  (eq 7; rectified); the sum is over every item k != i, as printed
 * </pre>
 *
 * Both are linear in W with the gate and the items held: {@code dW = g (d X_i - W (d X_i + h others_i))}, so
 * one explicit Euler step is a contraction {@code W' - W* = (W - W*)(1 - dt g lambda_i)}, {@code lambda_i =
 * d X_i + h others_i}, and n steps leave {@code (W0 - W*) (1 - dt g lambda_i)^n}. The convergence tests assert that
 * distance, per tap, and the fixed point {@code W* = d X_i / lambda_i} (eq 12: {@code x_i / sum x} over all items).
 * Weights are read as the exact value {@code hi - lo} of the compensated pair, never hi alone. The tests keep an
 * active item outside the chunk, so the own-items sum and the printed sum give different answers.
 */
class InstarLawTest {

    /** KG14 eq 9, p. 11: f(c) = c^2 / (c^2 + .75^2), rectified. */
    static final Signal F_KG14 = Signal.hill(0f, 2, .75f * .75f, true);
    /** G08 eq 7, p. 098: f2(C) = C^3 / (1e-5^3 + C^3), rectified. */
    static final Signal F2_G08 = Signal.hill(0f, 3, 1e-15f, true);
    /** c with f(c) = .5 exactly (c = the half-maximum .75). */
    static final float C_HALF = .75f;

    /** One chunk per row over the listed items, weights as given; items numbered from 0. */
    static SparseRows rows(int nItems, int[][] items, float[][] w) {
        int n = 0;
        for (int[] r : items) n += r.length;
        int[] start = new int[items.length + 1];
        int[] column = new int[n];
        float[] value = new float[n];
        int p = 0;
        for (int j = 0; j < items.length; j++) {
            for (int q = 0; q < items[j].length; q++) {
                column[p] = items[j][q];
                value[p++] = w[j][q];
            }
            start[j + 1] = p;
        }
        return new SparseRows(items.length, nItems, start, column, value);
    }

    static InstarLaw law(float a, float d, float h, Signal gate, SparseRows w, float[] lo, Precision mode) {
        return new InstarLaw(a, d, h, gate, 0, 0, w, lo, mode);
    }

    // ---------------------------------------------------------------- convergence, gate and items pinned

    /**
     * KG14 eq 12, p. 12, f and x pinned: W converges to x_i / sum_k x_k, the sum over all items, at the exponential
     * rate alpha f sum x (eq 13). One chunk over items 0 to 2, and an active item 3 outside it: x = (.1, .15, .25,
     * .5), sum 1, c at the half-maximum so f = .5; alpha = .001, dt = 4, so one step multiplies the distance by
     * 1 - 4 * .001 * .5 * 1 = .998. The remaining distance of every tap is asserted at three n against
     * (W0 - x_i/sum x) .998^n, and the fixed point within 1e-6. The own-items sum would converge to (.2, .3, .5)
     * at rate .001 per time unit, a different target and rate.
     */
    @Test
    void kg14Eq12ConvergesToTheItemShareOfAllItemsAtTheGateIntegralRate() {
        float[] x = {.1f, .15f, .25f, .5f};
        float[] c = {C_HALF};
        float[] w0 = {.6f, .05f, .3f};
        double[] target = {.1, .15, .25}; // x_i / sum_k x_k, sum = 1 over all four items
        float dt = 4f;
        double q = 1 - dt * .001 * .5 * 1.0; // eq 12: 1 - dt alpha f sum x
        var w = rows(4, new int[][] {{0, 1, 2}}, new float[][] {w0});
        var law = law(.001f, 1f, 1f, F_KG14, w, new float[3], Precision.COMPENSATED);
        int n = 0;
        for (int stop : new int[] {250, 1000, 3000}) {
            for (; n < stop; n++) law.update(x, c, dt);
            for (int i = 0; i < 3; i++) {
                double expected = (w0[i] - target[i]) * Math.pow(q, n);
                double got = law.exact(i) - target[i];
                assertEquals(expected, got, Math.abs(expected) * 1e-3, "tap " + i + " after " + n + " steps");
            }
        }
        for (; n < 8000; n++) law.update(x, c, dt);
        for (int i = 0; i < 3; i++) {
            assertEquals(target[i], law.exact(i), 1e-6, "fixed point of tap " + i + ": x_i / sum over all items");
        }
    }

    /**
     * G08 eq 6, p. 098, gate and X pinned, a1 = d1 = 1, h1 = 2: W converges to d1 X_i / (d1 X_i + h1 sum_{k != i}
     * X_k), the sum over every item. X = (.3, .1, .2, .4) with item 3 outside the chunk (items 0 to 2): the others
     * are (.7, .9, .8), lambda = (1.7, 1.9, 1.8), W* = (.3/1.7, .1/1.9, .2/1.8). The gate C = .5 gives f2 = 1.
     */
    @Test
    void g08Eq6ConvergesToTheCompetitiveShareAgainstAllItems() {
        float[] x = {.3f, .1f, .2f, .4f};
        float[] cc = {.5f};
        float[] w0 = {.5f, .4f, .25f};
        double[] lambda = {1.7, 1.9, 1.8}; // d1 X_i + h1 sum_{k != i} X_k, k over all four items
        double[] target = {.3 / 1.7, .1 / 1.9, .2 / 1.8};
        float dt = .01f;
        var w = rows(4, new int[][] {{0, 1, 2}}, new float[][] {w0});
        var law = law(1f, 1f, 2f, F2_G08, w, new float[3], Precision.COMPENSATED);
        for (int n = 1; n <= 3000; n++) {
            law.update(x, cc, dt);
            if (n == 100) {
                for (int i = 0; i < 3; i++) {
                    double expected = (w0[i] - target[i]) * Math.pow(1 - dt * lambda[i], n);
                    assertEquals(expected, law.exact(i) - target[i], Math.abs(expected) * 1e-3, "tap " + i);
                }
            }
        }
        for (int i = 0; i < 3; i++) {
            assertEquals(target[i], law.exact(i), 1e-6, "fixed point of tap " + i);
        }
    }

    // ---------------------------------------------------------------- one step from a known state, every term

    /**
     * KG14 eq 12, p. 12, one step, three chunks over four items, x = (.2, .1, .3, .4), alpha = .5 and dt = .1 (so
     * every increment is visible), c = (.75, .3, 0) giving f = (.5, .1379310, 0). The sum runs over every active item
     * k != i, the chunk's own items and the others (RDR-099 OR-3, eq 13: x_i / sum x), sum x = 1.0; a
     * chunk with the gate shut does not move.
     *
     * <pre>
     *   chunk 0, items 0 1 2, W (.5 .4 .25): alpha dt f = .025
     *     tap 0: (1-.5)(.2) - .5(1.0-.2) = .1 - .4  = -.3     W' = .5  - .0075  = .4925
     *     tap 1: (1-.4)(.1) - .4(.9)     = .06 - .36 = -.3     W' = .4  - .0075  = .3925
     *     tap 2: (1-.25)(.3) - .25(.7)   = .225 - .175 = .05   W' = .25 + .00125 = .25125
     *   chunk 1, items 1 3, W (.6 .3): alpha dt f = .0068965517
     *     tap 1: (1-.6)(.1) - .6(.9)     = .04 - .54 = -.5     W' = .6 - .0034482759 = .5965517241
     *     tap 3: (1-.3)(.4) - .3(.6)     = .28 - .18 = .1      W' = .3 + .00068965517 = .3006896552
     *   chunk 2, items 0 3: gate 0, W (.7 .2) unchanged
     * </pre>
     *
     * The own-items sum gave (.4975, .3965, .25375, .5986206897, .3017241379): item 3 is active but outside chunk 0,
     * and items 0 and 2 are active but outside chunk 1, so every tap differs from it.
     */
    @Test
    void kg14Eq12OneStepEqualsTheHandComputationOfEveryTerm() {
        float[] x = {.2f, .1f, .3f, .4f};
        float[] c = {.75f, .3f, 0f};
        var w = rows(4, new int[][] {{0, 1, 2}, {1, 3}, {0, 3}}, new float[][] {{.5f, .4f, .25f}, {.6f, .3f}, {.7f, .2f}});
        float[] w0 = w.value().clone();
        var law = law(.5f, 1f, 1f, F_KG14, w, new float[w0.length], Precision.COMPENSATED);
        law.update(x, c, .1f);
        double[] literal = {.4925, .3925, .25125, .5965517241, .3006896552, .7, .2};
        double[] dw = {-.0075, -.0075, .00125, -.0034482759, .00068965517, 0, 0};
        for (int p = 0; p < literal.length; p++) {
            // the increment is exact to float rounding of the terms (1e-6 of itself); w0 is the float of the decimal
            assertEquals(w0[p] + dw[p], law.exact(p), Math.abs(dw[p]) * 1e-5 + 1e-12, "tap " + p);
            assertEquals(literal[p], law.exact(p), 5e-8, "tap " + p + " against the decimal hand value (the float of the decimal start is up to 3e-8 off)");
        }
        assertEquals(Float.floatToRawIntBits(w0[5]), Float.floatToRawIntBits(w.value()[5]), "a shut gate moves nothing");
        assertEquals(Float.floatToRawIntBits(w0[6]), Float.floatToRawIntBits(w.value()[6]), "a shut gate moves nothing");
    }

    /**
     * G08 eq 6, p. 098, one step with constants other than the printed ones, so a swapped d and h or a dropped a shows:
     * a = .7, d = 1.5, h = 2.5, X = (.2, .1, .3), one chunk over all three, W = (.5, .4, .25), gate C = .5 (f2 = 1),
     * dt = .1, sum .6.
     *
     * <pre>
     *   tap 0: (1-.5)(1.5)(.2) - 2.5(.5)(.4)  = .15 - .5   = -.35     W' = .5  + .07(-.35)  = .4755
     *   tap 1: (1-.4)(1.5)(.1) - 2.5(.4)(.5)  = .09 - .5   = -.41     W' = .4  + .07(-.41)  = .3713
     *   tap 2: (1-.25)(1.5)(.3) - 2.5(.25)(.3) = .3375 - .1875 = .15   W' = .25 + .07(.15)   = .2605
     * </pre>
     */
    @Test
    void g08Eq6OneStepEqualsTheHandComputationOfEveryTerm() {
        float[] x = {.2f, .1f, .3f};
        float[] cc = {.5f};
        var w = rows(3, new int[][] {{0, 1, 2}}, new float[][] {{.5f, .4f, .25f}});
        float[] w0 = w.value().clone();
        var law = law(.7f, 1.5f, 2.5f, F2_G08, w, new float[3], Precision.COMPENSATED);
        law.update(x, cc, .1f);
        double[] dw = {-.0245, -.0287, .0105};
        double[] literal = {.4755, .3713, .2605};
        for (int p = 0; p < 3; p++) {
            assertEquals(w0[p] + dw[p], law.exact(p), Math.abs(dw[p]) * 1e-6 + 1e-12, "tap " + p);
            assertEquals(literal[p], law.exact(p), 5e-8, "tap " + p + " against the decimal hand value (the float of the decimal start is up to 3e-8 off)");
        }
    }

    /**
     * G08 eq 6, p. 098, one step with an item outside the chunk and a silent member: a = .7, d = 1.5, h = 2.5,
     * X = (.2, 0, .3, .25) over four items, one chunk over items 0 to 2, W = (.5, .4, .25), gate C = .5 (f2 = 1),
     * dt = .1, so a dt g = .07 scales the bracket; sum over all items .75. The silent member (item 1, X = 0) decays,
     * since the others are active.
     *
     * <pre>
     *   tap 0: (1-.5)(1.5)(.2) - 2.5(.5)(.75-.2)  = .15 - .6875  = -.5375     W' = .5  + .07(-.5375)  = .462375
     *   tap 1: (1-.4)(1.5)(0)  - 2.5(.4)(.75-0)   = 0 - .75      = -.75       W' = .4  + .07(-.75)    = .3475
     *   tap 2: (1-.25)(1.5)(.3) - 2.5(.25)(.75-.3) = .3375 - .28125 = .05625   W' = .25 + .07(.05625) = .2539375
     * </pre>
     *
     * The own-items sum (.5) would give tap 1 others .5 and a bracket of -.5, W' = .365, not -.75 and .3475.
     */
    @Test
    void g08Eq6SumsOverEveryItemAndASilentMemberDecays() {
        float[] x = {.2f, 0f, .3f, .25f};
        float[] cc = {.5f};
        var w = rows(4, new int[][] {{0, 1, 2}}, new float[][] {{.5f, .4f, .25f}});
        float[] w0 = w.value().clone();
        var law = law(.7f, 1.5f, 2.5f, F2_G08, w, new float[3], Precision.COMPENSATED);
        law.update(x, cc, .1f);
        double[] dw = {-.037625, -.0525, .00393750};
        double[] literal = {.462375, .3475, .2539375};
        for (int p = 0; p < 3; p++) {
            assertEquals(w0[p] + dw[p], law.exact(p), Math.abs(dw[p]) * 1e-5 + 1e-12, "tap " + p);
            assertEquals(literal[p], law.exact(p), 5e-8, "tap " + p);
        }
    }

    /** A negative chunk activity opens no gate: f and f2 are rectified (RDR-099 OR-7 reading, eq 9 and eq 7). */
    @Test
    void aNegativeActivityLeavesTheWeightsBitEqual() {
        var w = rows(2, new int[][] {{0, 1}}, new float[][] {{.4f, .3f}});
        float[] w0 = w.value().clone();
        var law = law(1f, 1f, 1f, F_KG14, w, new float[2], Precision.COMPENSATED);
        law.update(new float[] {.2f, .3f}, new float[] {-.5f}, 1f);
        for (int p = 0; p < 2; p++) {
            assertEquals(Float.floatToRawIntBits(w0[p]), Float.floatToRawIntBits(w.value()[p]));
            assertEquals(w0[p], law.exact(p), 0.0);
        }
    }

    // ---------------------------------------------------------------- precision (carry items 1 and 3)

    static final float DT = 1f / 256; // KG14's step, 2^-8
    static final float ALPHA = .001f; // eq 12 p. 12 (alpha in section 7.2, p. 15)
    static final float X_ITEM = 7e-4f; // pinned item activity: puts the increment near 1e-9, the spike's 7e-10 to 1.5e-9
    static final float W_START = .3f;
    static final int STEPS = 10_000;

    /** One-tap chunk; f = .5, so the increment is dt alpha .5 (1 - W) x each step: about 9.6e-10 at W = .3. */
    static final class SubUlp {
        final SparseRows w = rows(1, new int[][] {{0}}, new float[][] {{W_START}});
        final float[] lo = new float[1];
        final InstarLaw law;
        final float[] x = {X_ITEM};
        final float[] c = {C_HALF};

        SubUlp(Precision mode) {
            law = law(ALPHA, 1f, 1f, F_KG14, w, lo, mode);
        }

        void run() {
            for (int n = 0; n < STEPS; n++) law.update(x, c, DT);
        }

        /** The double reference: with one tap, others = 0, so W' = W + k (1 - W), k = dt alpha f x; W_n = 1 - (1 - W0)(1 - k)^n. */
        static double reference() {
            double k = (double) DT * ALPHA * .5 * X_ITEM;
            return 1 - (1 - (double) W_START) * Math.pow(1 - k, STEPS);
        }
    }

    /**
     * Carry item 1. One increment is below half an FP32 ulp of the weight (the precondition, asserted), added 1e4
     * times by the production law in COMPENSATED mode. The exact value hi - lo matches the double reference to 1e-9
     * (the RDR's figure for the spike's hi + lo against double) while the movement is about 1e-5, 320 ulps. The test
     * reads hi - lo; hi alone is only good to half an ulp, 1.5e-8.
     */
    @Test
    void aSubHalfUlpIncrementAccumulatesInTheExactValueOfTheCompensatedPair() {
        var t = new SubUlp(Precision.COMPENSATED);
        double kx = (double) DT * ALPHA * .5 * X_ITEM * (1 - W_START);
        double halfUlp = Math.ulp(W_START) / 2;
        assertTrue(kx < halfUlp / 10, "precondition: increment " + kx + " is far below half an ulp " + halfUlp);
        t.run();
        double movement = SubUlp.reference() - W_START;
        assertTrue(movement > 9e-6, "the run moves the weight by about 1e-5: " + movement);
        assertEquals(SubUlp.reference(), t.law.exact(0), 1e-9, "hi - lo against the double sum");
        assertTrue(Math.abs(t.law.exact(0) - W_START - movement) < 1e-3 * movement, "movement kept to 1e-3");
        assertTrue(Math.abs(t.lo[0]) <= halfUlp, "lo is a rounding error of hi, at most half an ulp");
        assertEquals(t.lo[0], t.law.lo(0), 0f, "the accessor reads the compensation array");
    }

    /**
     * Carry item 3. The same law, the same increments, PLAIN_FP32: every increment is dropped and hi stays bit-equal
     * to its start. The compensated run beside it moves, so the plain assertion is not vacuous: it fails if the plain
     * mode compensates, and the compensated assertion fails if the setup does not move the weight.
     */
    @Test
    void plainFp32DropsEverySubHalfUlpIncrementAndCompensatedDoesNot() {
        var plain = new SubUlp(Precision.PLAIN_FP32);
        var comp = new SubUlp(Precision.COMPENSATED);
        plain.run();
        comp.run();
        assertEquals(Float.floatToRawIntBits(W_START), Float.floatToRawIntBits(plain.w.value()[0]),
                     "plain FP32 leaves hi bit-equal to its start");
        assertEquals(0f, plain.lo[0], 0f, "plain FP32 does not touch lo");
        assertEquals((double) W_START, plain.law.exact(0), 0.0);
        assertTrue(comp.law.exact(0) - W_START > 9e-6, "the compensated run in the same setup moves: " + comp.law.exact(0));
        assertNotEquals(Float.floatToRawIntBits(W_START), Float.floatToRawIntBits(comp.w.value()[0]));
    }

    // ---------------------------------------------------------------- the frozen copy (plan-audit residual 2)

    /**
     * A frozen copy for a checkpoint takes the float nearest the exact value, {@code float(hi - lo)}. Away from a
     * binade edge that is hi itself (the kernel's float); at a binade edge it can be hi's neighbour, and then it is the
     * nearer float. At hi = .5 (2^-1), a lo of 2.5e-8 puts the exact value 2.5e-8 below .5; the float below .5 is
     * .5 - 2^-25, 2.98e-8 below, so it is nearer than .5.
     */
    @Test
    void theFrozenCopyIsTheFloatNearestTheExactValue() {
        var w = rows(1, new int[][] {{0}}, new float[][] {{.5f}});
        float[] lo = {2.5e-8f};
        var law = law(1f, 1f, 1f, F_KG14, w, lo, Precision.COMPENSATED);
        assertEquals(.5 - (double) 2.5e-8f, law.exact(0), 1e-15, "exact is hi - lo");
        float[] out = new float[1];
        law.frozen(out);
        assertEquals(Math.nextDown(.5f), out[0], 0f, "the nearest float to .5 - 2.5e-8");
        assertNotEquals(w.value()[0], out[0]);
    }

    /** After a run the frozen copy equals hi at every tap but binade edges, here all of them. */
    @Test
    void awayFromBinadeEdgesTheFrozenCopyEqualsHi() {
        var t = new SubUlp(Precision.COMPENSATED);
        t.run();
        float[] out = new float[1];
        t.law.frozen(out);
        assertEquals(Float.floatToRawIntBits(t.w.value()[0]), Float.floatToRawIntBits(out[0]));
    }

    // ---------------------------------------------------------------- construction

    @Test
    void aLoArrayOfTheWrongLengthIsRefused() {
        var w = rows(2, new int[][] {{0, 1}}, new float[][] {{.4f, .3f}});
        assertThrows(IllegalArgumentException.class,
                     () -> law(1f, 1f, 1f, F_KG14, w, new float[1], Precision.COMPENSATED));
    }

    // ---------------------------------------------------------------- K61: the linear gate (RDR-104)

    /**
     * K61, the eq 12 form with a threshold-linear gate {@code g = [c - gamma]+} (Signal n = 0, gamma = .1), gate and
     * items held. With {@code s = dt a g} and {@code r_i = d x_i + h (T - x_i)}, one explicit Euler step is
     * {@code W' - W* = (W - W*)(1 - s r_i)} with {@code W* = d x_i / r_i}, so {@code W_n - W* = (W_0 - W*)(1 - s r_i)^n}
     * exactly. x = (.1, .15, .25, .5); chunk 0 over items 0 to 2 at c = .6 or .35 (g = .5 or .25); alpha = .001, d = 1
     * and h = 2 (G08 eq 6's gains, so r_i differs per tap), dt = 4. Asserted at three n to within n float epsilons: the
     * rate is proportional to g, with no Hill saturation. The Hill value {@code u / (h2 + u)} (h2 = .25) misses by more
     * than ten tolerances. Chunk 1, over the same items at c = .05, is below threshold and stays bit-unchanged, hi and lo.
     */
    @Test
    void k61LinearGateMatchesTheEq12EulerClosedForm() {
        float[] x = {.1f, .15f, .25f, .5f};
        float a = .001f, d = 1f, h = 2f, dt = 4f, h2 = .25f, gamma = .1f;
        float total = 0f;
        for (float v : x) total += v; // in the law's order
        float[] w0 = {.4f, .3f, .9f}; // far enough from W* for the wrong-value control to show
        for (float cOpen : new float[] {.6f, .35f}) {
            var w = rows(4, new int[][] {{0, 1, 2}, {0, 1, 2}}, new float[][] {w0.clone(), w0.clone()});
            float[] lo = new float[6];
            var law = law(a, d, h, Signal.thresholdLinear(gamma), w, lo, Precision.COMPENSATED);
            float[] c = {cOpen, .05f};
            float u = cOpen - gamma; // the gate the law computes, in float
            double s = (double) (dt * a * u);
            double sWrong = (double) dt * a * (u / (h2 + u));
            for (int n = 1; n <= 1000; n++) {
                law.update(x, c, dt);
                if (n == 100 || n == 500 || n == 1000) {
                    double tol = n * Math.ulp(1f);
                    for (int i = 0; i < 3; i++) {
                        double r = (double) d * x[i] + (double) h * (total - x[i]);
                        double star = d * x[i] / r;
                        double expected = star + (w0[i] - star) * Math.pow(1 - s * r, n);
                        double wrong = star + (w0[i] - star) * Math.pow(1 - sWrong * r, n);
                        assertEquals(expected, law.exact(i), tol, "g " + u + " n " + n + " tap " + i);
                        assertTrue(Math.abs(wrong - law.exact(i)) > 10 * tol,
                                   "the Hill value u/(h2+u) must miss: g " + u + " n " + n + " tap " + i);
                    }
                }
            }
            for (int i = 3; i < 6; i++) {
                assertEquals(Float.floatToRawIntBits(w0[i - 3]), Float.floatToRawIntBits(w.value()[i]), "shut hi " + i);
                assertEquals(0, Float.floatToRawIntBits(lo[i]), "shut lo " + i);
            }
        }
    }

    /**
     * K61: an n = 0 gate is the rectified value whatever {@code h2}: the gate {@code Signal(0, 0, .25, true)} gives
     * the threshold-linear gate's weights bit for bit over 200 steps at c = .5, and one step equals the hand value
     * {@code W + (dt a u)(d x (1 - W) - h W (T - x))}; a Hill gate {@code u / (h2 + u)} gives different weights.
     */
    @Test
    void k61AnNZeroGateIsTheRectifiedValueWhateverH2() {
        float[] x = {.1f, .15f, .25f, .5f};
        float a = .001f, d = 1f, h = 1f, dt = 4f;
        float[] c = {.5f};
        float[] w0 = {.4f, .3f, .9f}; // far enough from W* = (.1, .15, .25) for the wrong-value control to show
        var wA = rows(4, new int[][] {{0, 1, 2}}, new float[][] {w0.clone()});
        var wB = rows(4, new int[][] {{0, 1, 2}}, new float[][] {w0.clone()});
        var wH = rows(4, new int[][] {{0, 1, 2}}, new float[][] {w0.clone()});
        var lA = law(a, d, h, new Signal(0f, 0, .25f, true), wA, new float[3], Precision.COMPENSATED);
        var lB = law(a, d, h, Signal.thresholdLinear(0f), wB, new float[3], Precision.COMPENSATED);
        var lH = law(a, d, h, Signal.hill(0f, 1, .25f, true), wH, new float[3], Precision.COMPENSATED);
        lA.update(x, c, dt);
        float total = 0f;
        for (float v : x) total += v;
        float scale = dt * a * c[0];
        for (int i = 0; i < 3; i++) {
            float hand = w0[i] + scale * (d * x[i] * (1f - w0[i]) - h * w0[i] * (total - x[i]));
            assertEquals(Float.floatToRawIntBits(hand), Float.floatToRawIntBits(wA.value()[i]), "one step, tap " + i);
        }
        lB.update(x, c, dt);
        lH.update(x, c, dt);
        for (int n = 1; n < 200; n++) {
            lA.update(x, c, dt);
            lB.update(x, c, dt);
            lH.update(x, c, dt);
        }
        for (int i = 0; i < 3; i++) {
            assertEquals(Float.floatToRawIntBits(wB.value()[i]), Float.floatToRawIntBits(wA.value()[i]), "hi " + i);
            assertEquals(Float.floatToRawIntBits(lB.lo(i)), Float.floatToRawIntBits(lA.lo(i)), "lo " + i);
            assertTrue(wH.value()[i] != wA.value()[i], "the Hill gate must differ: tap " + i);
        }
    }

    /**
     * K61: the linear gate does not saturate. One chunk over one item, x = 1, d = h = a = 1, W = .5 (a tap may not
     * hold 0), at u = 1.5 (c = 1.75, gamma = .25) and dt = .25: one step adds .375 * .5, giving exactly .6875; a gate
     * capped at 1 would give .625. The other
     * K61 tests sample u at most .5, where a cap at 1 is invisible (lamina/astra-reply-k61-rdr104-close-20261215).
     */
    @Test
    void k61TheLinearGateDoesNotSaturateAboveOne() {
        var w = rows(1, new int[][] {{0}}, new float[][] {{.5f}});
        var law = law(1f, 1f, 1f, Signal.thresholdLinear(.25f), w, new float[1], Precision.COMPENSATED);
        law.update(new float[] {1f}, new float[] {1.75f}, .25f);
        assertEquals(Float.floatToRawIntBits(.6875f), Float.floatToRawIntBits(w.value()[0]), "W " + w.value()[0]);
    }

    @Test
    void rateCheckRejectsBoundaryAtLaterTapWithoutChangingWeights() {
        var w = rows(3, new int[][] {{0, 1}}, new float[][] {{.5f, .25f}});
        float[] lo = {Math.ulp(.5f) / 4, Math.ulp(.25f) / 4};
        float[] originalLo = lo.clone();
        var law = law(1f, 1f, 2f, Signal.thresholdLinear(0f), w, lo, Precision.COMPENSATED);

        // The untapped item contributes -.5. At dt=.5 the two taps have dt*lambda 1.5 and 2.
        var error = assertThrows(IllegalStateException.class,
                                 () -> law.update(new float[] {2f, 1f, -.5f}, new float[] {1f}, .5f));
        assertTrue(error.getMessage().contains("decay rate 4.0"));
        assertTrue(error.getMessage().contains("member 1"));
        assertArrayEquals(new float[] {.5f, .25f}, w.value());
        assertArrayEquals(originalLo, lo);
    }

    @Test
    void rateCheckAllowsSignedInputsAndNegativeGate() {
        var w = rows(2, new int[][] {{0}}, new float[][] {{.5f}});
        var law = law(1f, 1f, 2f, Signal.IDENTITY, w, new float[1], Precision.COMPENSATED);

        law.update(new float[] {-4f, 4f}, new float[] {-1f}, 1f);
        assertEquals(6.5f, law.exact(0));
    }

    @Test
    void rateCheckRejectsIncrementOverflowFromActualScale() {
        var w = rows(1, new int[][] {{0}}, new float[][] {{.25f}});
        float[] lo = {Math.ulp(.25f) / 4};
        var law = law(0x1.0p127f, 1f, 1f, Signal.IDENTITY, w, lo, Precision.COMPENSATED);

        // a*g=.5 and dt*lambda=1, but dt*a overflows before multiplication by g.
        var error = assertThrows(IllegalStateException.class,
                                 () -> law.update(new float[] {1f}, new float[] {0x1.0p-128f}, 2f));
        assertTrue(error.getMessage().contains("increment Infinity"));
        assertEquals(.25f, w.value()[0]);
        assertEquals(Math.ulp(.25f) / 4, lo[0]);
    }

    @Test
    void rateCheckRejectsWeightOverflowFromFiniteIncrement() {
        var w = rows(1, new int[][] {{0}}, new float[][] {{Float.MAX_VALUE}});
        var law = law(1f, 1f, 1f, Signal.IDENTITY, w, new float[1], Precision.PLAIN_FP32);

        var error = assertThrows(IllegalStateException.class,
                                 () -> law.update(new float[] {-1f}, new float[] {1f}, 1f));
        assertTrue(error.getMessage().contains("hi Infinity"));
        assertEquals(Float.MAX_VALUE, w.value()[0]);
    }
}
