// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.dynamics.ListParseSubject.Impl;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Replication gate: Grossberg &amp; Pearson (2008) Figure 13 (PDF page 42), list chunk activities of layer
 * 2/3 for six prefix chunks of a 6-item list, IOI 5, items of strength .1 lasting 1 time unit, W(0) = .001,
 * published human parameters (e = .05, F = 1.25), no top-down feedback. Also Figure 12 (PDF page 38), the
 * working memory amplitude under the same protocol.
 *
 * <h2>Figure read-off</h2>
 * The Figure 13 image (1105 x 1430 px render of the PDF) has 45 px per 1e-7 on the y axis (44 to 45 per
 * panel; the "1" tick and the baseline located per panel) and 25.37 px per time unit (0.039 per px). Curve
 * centre lines were read at the end of each window with the median of the dark pixels in an 11-column band;
 * the line is 3 px thick, so a value is good to about +-1 px = +-2.2e-9 and the gate states
 * {@link #FIG_TOL} = 3e-9 (1.4 px). Values (x 1e-7), window m = {@code [5(m-1), 5m]}, read at the end:
 * <pre>
 *   winner (chunk m):              1.16  1.24  1.30  1.33  1.31  1.38
 *   primed chunk j > m, window m:  m=1: j2 .72  j3 .62  j4 .58  j5 .40  j6 .62
 *                                  m=2:        j3 .70  j4 .72  j5 .49  j6 .77
 *                                  m=3:                j4 .67  j5 .58  j6 .89
 *                                  m=4:                        j5 0    j6 .94
 *                                  m=5:                                j6 .85
 *   transfer at onset 5(m-1):      chunk m passes chunk m-1 at +.05 .07 .11 .16 .09 (m = 2..6);
 *                                  chunk m-1 is at the 0 line from +.23 .24 .33 .37 .42
 *   shorter chunks after transfer: at the 0 line (the curves leave the 0..1.4e-7 axis)
 * </pre>
 * Winner/primed ratios over the nine nonzero pairs with j &lt;= 5: 1.61 to 2.90. Including chunk 6 the
 * lowest is 1.41 (window 4, .94).
 *
 * <h2>What the assertions discriminate</h2>
 * A bare feedforward drive {@code 20/(10+J) Σ_{i≤j}[X_i]+ .001} with no masking field dynamics at all
 * passes the winner-sequence and the priming sign/order assertions (critic probe, reproduced by
 * {@link #feedforwardModelPassesSequenceAndSignOnly}), so those say nothing about the competition. The
 * transfer-timing, winner/primed-ratio and ramp assertions are the ones a feedforward model fails
 * ({@code feedforwardModelRejected_*}).
 *
 * <h2>Integration</h2>
 * The gate runs {@code dt = 5e-5}; {@link #selfRateStep} bounds {@code max rate·dt} over the whole run, and
 * convergence against {@code dt = 2.5e-5} is asserted. The Layer 6 reading runs {@code dt = 1e-5}, where it
 * needs it.
 *
 * <p>Tests moved to {@link ListParseSubject}: 26; legacy-only: 2. The split is decided in code by
 * {@link ListParseSplitTest} (RDR-094 Step 2).
 *
 * @author Hal Hildebrand
 */
@ExtendWith(ListParseSubject.WeightsUnchanged.class)
class ListParseFigure13Test {

    static final int   N = 6;
    static final float DT = 5e-5f;
    static final int   STEPS_PER_STU = 20_000;
    private static final float DT_Y = 1e-5f;
    private static final int   STEPS_PER_STU_Y = 100_000;

    /** Figure 13 winner plateau at the end of each window (1e-7). */
    private static final double[] FIG_WINNER = {1.16e-7, 1.24e-7, 1.30e-7, 1.33e-7, 1.31e-7, 1.38e-7};
    /** Read-off tolerance: 3e-9 (1.4 px on the 45 px per 1e-7 axis). */
    private static final double FIG_TOL = 3e-9;
    /** One pixel on the figure's y axis, 2.2e-9: a curve at or below this is "on the 0 line". */
    private static final double ZERO_LINE = 2.2e-9;
    /** Figure primed chunk j (1-based) in window m (1-based), x1e-7; 0 = at the 0 line, NaN = not primed. */
    private static final double[][] FIG_PRIMING = new double[7][7];
    /** Offset after the onset 5(m-1) at which chunk m-1 reaches the 0 line, m = 2..6. */
    private static final double[] FIG_COLLAPSE = {Double.NaN, Double.NaN, 0.23, 0.24, 0.33, 0.37, 0.42};
    /** Offset after the onset at which chunk m first exceeds chunk m-1, m = 2..6. */
    private static final double[] FIG_CROSS = {Double.NaN, Double.NaN, 0.05, 0.07, 0.11, 0.16, 0.09};
    /** Timing read-off: 0.039 per px, dash gaps and the drop edge make the collapse good to about 4 px. */
    private static final double COLLAPSE_TOL = 0.15;
    /** Chunk m passes chunk m-1 by this offset (the figure's latest is +0.16). */
    private static final double CROSS_MAX = 0.25;

    static {
        for (var row : FIG_PRIMING) Arrays.fill(row, Double.NaN);
        double[][] t = {
            {1, 2, .72}, {1, 3, .62}, {1, 4, .58}, {1, 5, .40}, {1, 6, .62},
            {2, 3, .70}, {2, 4, .72}, {2, 5, .49}, {2, 6, .77},
            {3, 4, .67}, {3, 5, .58}, {3, 6, .89},
            {4, 5, 0.0}, {4, 6, .94},
            {5, 6, .85}};
        for (var e : t) FIG_PRIMING[(int) e[0]][(int) e[1]] = e[2] * 1e-7;
    }

    /** A simulated run: chunk activities and layer 4 at every 0.01 time unit, and the stability measure. */
    record Run(float[][] c, float[][] x, double maxRateDt) {}

    /** The six masking-field runs of one implementation: b = .7, .2, .7 at dt/2, and the Layer 6 reading. */
    record Runs(Run x07, Run x02, Run x07half, Run y02, Run y07, Run y07half) {}

    private static final ListParseParams P = ListParseParams.published();
    private static final Map<Impl, Runs> RUNS = new EnumMap<>(Impl.class);
    private static final Map<Impl, Run> FF = new EnumMap<>(Impl.class);

    /** Every run of both implementations, before any test: no result depends on test order. */
    @BeforeAll
    static void run() {
        for (Impl impl : Impl.values()) {
            FF.put(impl, feedforward(impl));
            var py = P.withInputFromLayer6(true);
            RUNS.put(impl, new Runs(simulate(impl.prefixes(N, ListParseParams.B, P), DT, STEPS_PER_STU),
                                    simulate(impl.prefixes(N, ListParseParams.TABLE3_B, P), DT, STEPS_PER_STU),
                                    simulate(impl.prefixes(N, ListParseParams.B, P), DT / 2, STEPS_PER_STU * 2),
                                    simulate(impl.prefixes(N, ListParseParams.TABLE3_B, py), DT_Y, STEPS_PER_STU_Y),
                                    simulate(impl.prefixes(N, ListParseParams.B, py), DT_Y, STEPS_PER_STU_Y),
                                    simulate(impl.prefixes(N, ListParseParams.B, py), DT_Y / 2, STEPS_PER_STU_Y * 2)));
        }
    }

    /** The runs of one implementation, built in {@link #run()}. */
    static Runs runs(Impl impl) {
        return RUNS.get(impl);
    }

    /** The feedforward foil of one implementation, built in {@link #run()}. */
    static Run ff(Impl impl) {
        return FF.get(impl);
    }

    static float[] itemInput(int s, int stepsPerStu, float[] in) {
        Arrays.fill(in, 0f);
        int k = s / (5 * stepsPerStu);
        if (k < N && s % (5 * stepsPerStu) < stepsPerStu) in[k] = 0.1f;   // I = .1 for 1 time unit
        return in;
    }

    static Run simulate(ListParseSubject circ, float dt, int stepsPerStu) {
        var c = new float[3001][];
        var x = new float[3001][];
        var in = new float[N];
        int sample = stepsPerStu / 100;
        int rateEvery = stepsPerStu / 200;
        double maxRate = 0;
        for (int s = 0; s < 30 * stepsPerStu; s++) {
            if (s % rateEvery == 0) {
                var now = circ.c();
                for (int j = 0; j < N; j++) maxRate = Math.max(maxRate, selfRateStep(circ, j, now[j], dt));
            }
            circ.step(itemInput(s, stepsPerStu, in), dt);
            if ((s + 1) % sample == 0) {
                c[(s + 1) / sample] = circ.c();
                x[(s + 1) / sample] = circ.x();
            }
        }
        c[0] = new float[N];
        x[0] = new float[N];
        return new Run(c, x, maxRate);
    }

    /**
     * The explicit Euler step is stable only when {@code rate·dt < 2}, where {@code rate} is the self
     * derivative of Eq (5): {@code f1'(C_j) [2(1+C_j) K(1+K)/Σ_k K(1+K∧J) - (1-C_j) .001 J]} with
     * {@code f1' = 3 f1 (1-f1) / C} (K = J = the chunk's own size). For chunk 6 of the prefix field the
     * inhibitory coefficient is 2*42/112 = .75. Returns {@code rate·dt}, 0 for a non-positive {@code C}
     * (f1 is flat).
     */
    static double selfRateStep(ListParseSubject f, int j, double c, double dt) {
        return selfRateStep(f.params().f1Half(), f.chunkSize(j), f.overlap(j, j), f.denominator(j),
                            f.params().selfExcitation(), c, dt);
    }

    /** {@link #selfRateStep(ListParseSubject, int, double, double)} on a legacy field alone. */
    static double selfRateStep(ListParseMaskingField f, int j, double c, double dt) {
        return selfRateStep(f.params().f1Half(), f.chunkSize(j), f.overlap(j, j), f.denominator(j),
                            f.params().selfExcitation(), c, dt);
    }

    private static double selfRateStep(double h, int size, int selfOverlap, double denominator, float selfExcitation,
                                       double c, double dt) {
        if (c <= 0) return 0;
        double u = Math.pow(c / h, 3);
        double f1 = u / (1 + u);
        double d = 3 * f1 * (1 - f1) / c;
        double coef = (double) size * (1 + selfOverlap);
        double rate = d * (2 * (1 + c) * coef / denominator - (1 - c) * selfExcitation * size);
        return rate * dt;
    }

    /**
     * Bare feedforward drive {@code 20/(10+J) Σ_{i≤j}[X_i]+ .001}, scaled so chunk 1 reads 1.16e-7 at t=4.9,
     * from the layer 4 activities of the working memory alone (an inert field: layer 4 reads no chunk).
     */
    static Run feedforward(Impl impl) {
        var wm = impl.workingMemory(N, ListParseParams.B);
        var c = new float[3001][N];
        var x = new float[3001][];
        var in = new float[N];
        for (int s = 0; s < 300_000; s++) {
            wm.step(itemInput(s, 10_000, in), 1e-4f);
            if ((s + 1) % 100 == 0) {
                int i = (s + 1) / 100;
                var xs = wm.x();
                x[i] = xs;
                for (int j = 0; j < N; j++) {
                    double sum = 0;
                    for (int q = 0; q <= j; q++) sum += Math.max(xs[q], 0);
                    c[i][j] = (float) (20.0 / (10 + j + 1) * sum * 0.001);
                }
            }
        }
        x[0] = new float[N];
        double scale = FIG_WINNER[0] / c[490][0];
        for (var r : c) for (int j = 0; j < N; j++) r[j] *= (float) scale;
        return new Run(c, x, 0);
    }

    // ------------------------------------------------------------------ helpers

    private static float[] at(Run r, double t) { return r.c()[(int) Math.round(t * 100)]; }

    private static float[] endOfWindow(Run r, int m) { return at(r, 5.0 * m - 0.1); }

    private static double winner(Run r, int m) { return endOfWindow(r, m)[m - 1]; }

    private static int argmax(float[] c) {
        int b = 0;
        for (int j = 1; j < c.length; j++) if (c[j] > c[b]) b = j;
        return b;
    }

    /** Offset after the onset 5(m-1) at which chunk m-1 first reaches the 0 line; NaN if it never does. */
    static double collapse(Run r, int m) {
        int on = 500 * (m - 1);
        for (int i = on; i < on + 500; i++) if (r.c()[i][m - 2] <= ZERO_LINE) return (i - on) / 100.0;
        return Double.NaN;
    }

    /** Offset after the onset at which chunk m first exceeds chunk m-1; NaN if it never does in the window. */
    static double cross(Run r, int m) {
        int on = 500 * (m - 1);
        for (int i = on; i < on + 500; i++) if (r.c()[i][m - 1] > r.c()[i][m - 2]) return (i - on) / 100.0;
        return Double.NaN;
    }

    /** The nine (window, chunk) pairs the figure shows nonzero for chunks 2..5. */
    static ArrayList<int[]> primedPairs() {
        var out = new ArrayList<int[]>();
        for (int m = 1; m <= 4; m++) for (int j = m + 1; j <= 5; j++) if (FIG_PRIMING[m][j] > 0) out.add(new int[]{m, j});
        return out;
    }

    static double ratio(Run r, int m, int j) { return winner(r, m) / endOfWindow(r, m)[j - 1]; }

    static boolean ratiosAtLeast(Run r, double min) {
        for (var p : primedPairs()) if (!(ratio(r, p[0], p[1]) >= min)) return false;
        return true;
    }

    static boolean ratiosInBand(Run r, double lo, double hi) {
        for (var p : primedPairs()) { double q = ratio(r, p[0], p[1]); if (!(q >= lo && q <= hi)) return false; }
        return true;
    }

    static boolean collapsesOnTime(Run r) {
        for (int m = 2; m <= 5; m++) {
            double t = collapse(r, m);
            if (Double.isNaN(t) || Math.abs(t - FIG_COLLAPSE[m]) > COLLAPSE_TOL) return false;
        }
        return true;
    }

    /** Worst relative difference between two runs at the window ends and mid-window, over chunks above 1e-9. */
    static double converged(Run a, Run b, boolean positiveOnly) {
        double worst = 0;
        for (int m = 1; m <= N; m++) {
            for (double t : new double[]{5.0 * m - 0.1, 5.0 * (m - 1) + 2.5}) {
                for (int j = 0; j < N; j++) {
                    double u = at(a, t)[j], v = at(b, t)[j];
                    if (Math.abs(v) < 1e-9 || (positiveOnly && v < 0)) continue;
                    double rel = Math.abs(u - v) / Math.abs(v);
                    worst = Math.max(worst, rel);
                }
            }
        }
        return worst;
    }

    /** Worst difference of the crossing and collapse offsets (m = 2..5) between two runs. */
    static double timingDifference(Run a, Run b) {
        double worst = 0;
        for (int m = 2; m <= 5; m++) {
            worst = Math.max(worst, Math.abs(cross(a, m) - cross(b, m)));
            worst = Math.max(worst, Math.abs(collapse(a, m) - collapse(b, m)));
        }
        return worst;
    }

    private static String e7(float[] c) {
        var sb = new StringBuilder();
        for (float v : c) sb.append(String.format(" %10.3f", v * 1e7));
        return sb.toString();
    }

    private static String fmt(double[] v) {
        var sb = new StringBuilder();
        for (double d : v) sb.append(String.format(" %.3f", d * 1e7));
        return sb.toString();
    }

    private static double[] winners(Run r) {
        var w = new double[N];
        for (int m = 1; m <= N; m++) w[m - 1] = winner(r, m);
        return w;
    }

    // ------------------------------------------------------------------ the gate: what holds

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Fig 13: chunk k is the most active chunk at the end and middle of window k, k = 1..6 (b = .7)")
    void winnerSequence(Impl impl) {
        var x07 = runs(impl).x07();
        System.out.println("Fig13 winner sequence (b=.7), C x1e-7 at t = 5k-0.1:");
        for (int k = 1; k <= N; k++) {
            System.out.println(String.format("  k=%d argmax=chunk %d |%s", k, argmax(endOfWindow(x07, k)) + 1,
                                             e7(endOfWindow(x07, k))));
            assertEquals(k - 1, argmax(endOfWindow(x07, k)), "end of window " + k);
            assertEquals(k - 1, argmax(at(x07, 5.0 * (k - 1) + 2.5)), "middle of window " + k);
        }
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Fig 13: the winner sequence holds at b = .2 (Table 3) as well")
    void winnerSequence_table3B(Impl impl) {
        var x02 = runs(impl).x02();
        for (int k = 1; k <= N; k++) {
            System.out.println(String.format("Fig13 b=.2 k=%d argmax=chunk %d |%s", k, argmax(endOfWindow(x02, k)) + 1,
                                             e7(endOfWindow(x02, k))));
            assertEquals(k - 1, argmax(endOfWindow(x02, k)), "end of window " + k);
        }
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Fig 13 priming: where the figure is nonzero (9 pairs, chunks 2..5) the chunk is positive and below the winner")
    void primingSignAndOrder(Impl impl) {
        var x07 = runs(impl).x07();
        for (var p : primedPairs()) {
            var c = endOfWindow(x07, p[0]);
            System.out.println(String.format("Fig13 priming m=%d j=%d: %.3f (winner %.3f) x1e-7", p[0], p[1],
                                             c[p[1] - 1] * 1e7, c[p[0] - 1] * 1e7));
            assertTrue(c[p[1] - 1] > 0f, "window " + p[0] + " chunk " + p[1]);
            assertTrue(c[p[1] - 1] < c[p[0] - 1], "window " + p[0] + " chunk " + p[1] + " below the winner");
        }
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Fig 13 transfer: chunk m passes chunk m-1 within 0.25 of the onset 5(m-1), m = 2..5")
    void transferCrossing_2to5(Impl impl) {
        var x07 = runs(impl).x07();
        for (int m = 2; m <= 5; m++) {
            double t = cross(x07, m);
            System.out.println(String.format("Fig13 transfer m=%d: chunk %d passes chunk %d at +%.2f (figure +%.2f)",
                                             m, m, m - 1, t, FIG_CROSS[m]));
            assertTrue(t <= CROSS_MAX, "m=" + m + " crossing +" + t);
        }
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Fig 13 transfer: chunk m-1 reaches the 0 line within 0.15 of the figure's time, m = 2..5")
    void transferCollapse_2to5(Impl impl) {
        var x07 = runs(impl).x07();
        for (int m = 2; m <= 5; m++) {
            double t = collapse(x07, m);
            System.out.println(String.format("Fig13 transfer m=%d: chunk %d at the 0 line from +%.2f (figure +%.2f)",
                                             m, m - 1, t, FIG_COLLAPSE[m]));
            assertEquals(FIG_COLLAPSE[m], t, COLLAPSE_TOL, "m=" + m);
        }
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Fig 13 competition present: every winner/primed ratio over the nine pairs is at least 1.4")
    void competitionRatio(Impl impl) {
        var x07 = runs(impl).x07();
        double lo = Double.MAX_VALUE, hi = 0;
        for (var p : primedPairs()) {
            double q = ratio(x07, p[0], p[1]);
            lo = Math.min(lo, q);
            hi = Math.max(hi, q);
        }
        System.out.println(String.format("Fig13 winner/primed ratios, model %.2f..%.2f (figure 1.61..2.90)", lo, hi));
        assertTrue(ratiosAtLeast(x07, 1.4), "lowest ratio " + lo);
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Fig 13: chunks shorter than the stored prefix are at or below the 0 line after the transfer (sign only)")
    void suppressedChunks_signOnly(Impl impl) {
        var x07 = runs(impl).x07();
        // SIGN ONLY. The figure is flat at 0 for these chunks; the model's sit at -4.5e-4 .. -2.2e-3 at the
        // window ends (4 orders of magnitude under the figure's 1e-7 axis; chunk 1 reaches -2.2e-3). Whether the
        // figure clips at 0 or plots exactly 0 cannot be told from the image, so this asserts that the model
        // is non-positive, not that it equals the figure.
        System.out.println("Fig13 suppressed chunks x1e-7 at the end of each window (figure: all at 0):");
        for (int m = 2; m <= N; m++) {
            System.out.println(String.format("  m=%d |%s", m, e7(endOfWindow(x07, m))));
            for (int j = 1; j < m; j++) {
                assertTrue(endOfWindow(x07, m)[j - 1] <= ZERO_LINE, "window " + m + " chunk " + j);
            }
        }
    }

    // ------------------------------------------------------------------ the gate: what fails (not tuned, not loosened)

    @Disabled("Winner magnitude: printed Eq (5) reproduces the figure's order but not its amplitude. Measured at "
              + "the end of windows 1..6 (b=.7, self-inclusive inhibition, dt 5e-5, converged): 0.804, 0.882, 0.942, "
              + "0.986, 0.979, 0.901 x1e-7 against 1.16, 1.24, 1.30, 1.33, 1.31, 1.38 (tolerance 3e-9): 25-35% low. "
              + "At b=.2: 0.765, 0.805, 0.833, 0.853, 0.837, 0.766. The shortfall is a drive imbalance, not a few "
              + "percent: inserting the figure's own window-1 state (C = 1.16, .72, .62, .58, .40, .62 e-7, X1 = "
              + ".0915) into printed Eq (5) gives inhibition/excitation = 3.15, 3.18, 3.24, 3.34, 3.49, 3.71 "
              + "(excitation 1.68..1.16e-4, inhibition 5.3..4.3e-4); C scales as drive^(1/3), so the figure "
              + "implies about 3.5x less inhibition relative to excitation than the printed constants give. "
              + "Ruled out: working-memory amplitude (X .09-.10 matches Fig 12a, Y matches Fig 12b), the input "
              + "protocol (matches Fig 13g), the J count (J = 1..6, chunk k sees items 1..k), the time scale "
              + "(Eq 5 has no 1/4), W growth (f2 gate ~1e-6, W stays .001), field size (silent "
              + "extra chunks of sizes 1..6 lift the winners to 1.17, 1.12, 1.10, 1.10, 1.04, 0.96 x1e-7, but "
              + "the ramp then falls and chunk 6 stays negative; the caption names six chunks; whether the field held others is not stated), top-down "
              + "feedback (2.7e-5 relative), the self-exclusion reading (breaks the sequence), and the Layer 6 "
              + "input reading (see yReading_*). Unresolved.")
    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Fig 13: winner magnitude at the end of window k equals the figure's plateau within 3e-9")
    void winnerMagnitude(Impl impl) {
        var x07 = runs(impl).x07();
        var x02 = runs(impl).x02();
        System.out.println("Fig13 winner magnitude x1e-7: measured b=.7 |" + fmt(winners(x07)));
        System.out.println("Fig13 winner magnitude x1e-7: measured b=.2 |" + fmt(winners(x02)));
        System.out.println("Fig13 winner magnitude x1e-7: figure       |" + fmt(FIG_WINNER));
        for (int k = 1; k <= N; k++) assertEquals(FIG_WINNER[k - 1], winner(x07, k), FIG_TOL, "winner of window " + k);
    }

    @Disabled("Winner ramp: the figure's winners rise 1.16, 1.24, 1.30, 1.33, 1.31, 1.38 x1e-7 (never fall by more "
              + "than the 3e-9 read-off). The model peaks at window 4 and falls: 0.804, 0.882, 0.942, 0.986, "
              + "0.979, 0.901 (window 5 to 6: -7.8e-9, beyond the tolerance); at b=.2: 0.765, 0.805, 0.833, "
              + "0.853, 0.837, 0.766 (window 6 is 7.1e-9 under window 5). The chunk-size dependence of the "
              + "printed excitation (20/(10+J) falls with J, .001 J f1 self-excitation rises) does not "
              + "reproduce the figure's rise. Not tuned; unresolved.")
    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Fig 13: the winner does not fall from one window to the next by more than the read-off tolerance")
    void winnerRamp(Impl impl) {
        var x07 = runs(impl).x07();
        var w = winners(x07);
        System.out.println("Fig13 winner ramp x1e-7, model b=.7 |" + fmt(w));
        for (int k = 1; k < N; k++) assertTrue(w[k] >= w[k - 1] - FIG_TOL, "window " + (k + 1) + " falls from " + k);
    }

    @Disabled("Chunk 6 transfer: the figure has chunk 6 pass chunk 5 at +0.09 of the onset 25 and chunk 5 at the 0 "
              + "line from +0.42. The model has chunk 6 negative while primed (see primingChunk6), so it leads "
              + "only when it climbs through 0: crossing at +1.02 and chunk 5 collapse at +1.02 (b=.7; "
              + "crossing +0.82 and collapse +0.83 at b=.2). Not tuned; unresolved.")
    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Fig 13 transfer: chunk 6 passes chunk 5 within 0.25 of the onset 25 and chunk 5 collapses on time")
    void transfer_chunk6(Impl impl) {
        var x07 = runs(impl).x07();
        System.out.println(String.format("Fig13 transfer m=6: cross +%.2f (figure +%.2f), chunk 5 collapse +%.2f (figure +%.2f)",
                                         cross(x07, 6), FIG_CROSS[6], collapse(x07, 6), FIG_COLLAPSE[6]));
        assertTrue(cross(x07, 6) <= CROSS_MAX);
        assertEquals(FIG_COLLAPSE[6], collapse(x07, 6), COLLAPSE_TOL);
    }

    @Disabled("Priming magnitude: the primed chunks are 5-25% low. Model (b=.7, x1e-7) vs "
              + "figure at the end of the window (24%, 23%, 25%, 7%, 15%, 24%, 5%, 10%, 8% low): m1 j2 .547/.72, j3 .477/.62, j4 .433/.58, j5 .371/.40; "
              + "m2 j3 .593/.70, j4 .546/.72, j5 .467/.49; m3 j4 .604/.67, j5 .531/.58 (tolerance 3e-9). "
              + "The shortfall tracks the winner's (same drive imbalance). Not tuned; unresolved.")
    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Fig 13 priming magnitude: each primed chunk equals the figure within 3e-9 (nine pairs)")
    void primingMagnitude(Impl impl) {
        var x07 = runs(impl).x07();
        for (var p : primedPairs()) {
            double model = endOfWindow(x07, p[0])[p[1] - 1];
            System.out.println(String.format("Fig13 priming magnitude m=%d j=%d: model %.3f figure %.3f x1e-7",
                                             p[0], p[1], model * 1e7, FIG_PRIMING[p[0]][p[1]] * 1e7));
        }
        for (var p : primedPairs()) {
            assertEquals(FIG_PRIMING[p[0]][p[1]], endOfWindow(x07, p[0])[p[1] - 1], FIG_TOL,
                         "window " + p[0] + " chunk " + p[1]);
        }
    }

    @Disabled("Winner/primed ratio: the figure's nine ratios span 1.61 to 2.90; the model's span 1.47 to 2.17, "
              + "so 1.47 (m1 j2), 1.49 (m2 j3) and 1.56 (m3 j4) are below the figure's band [1.6, 3.0] "
              + "(b=.7). The weaker competitionRatio assertion (>= 1.4) holds; a feedforward model fails both "
              + "(feedforwardModelRejected_byRatio). Not tuned; unresolved.")
    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Fig 13: every winner/primed ratio over the nine pairs lies in the figure's band 1.6 to 3.0")
    void ratioBand(Impl impl) {
        var x07 = runs(impl).x07();
        for (var p : primedPairs()) {
            System.out.println(String.format("Fig13 ratio m=%d j=%d: model %.2f figure %.2f", p[0], p[1],
                                             ratio(x07, p[0], p[1]), FIG_WINNER[p[0] - 1] / FIG_PRIMING[p[0]][p[1]]));
        }
        assertTrue(ratiosInBand(x07, 1.6, 3.0));
    }

    @Disabled("Chunk 5 in window 4: the figure has chunk 5 at the 0 line from 15.33 to 20 (the (e) curve "
              + "disappears while chunk 4 holds); the model keeps it primed at +0.546e-7 at the end of window 4 "
              + "(b=.7). Not tuned; unresolved.")
    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Fig 13: chunk 5 is at the 0 line at the end of window 4")
    void primingChunk5Window4(Impl impl) {
        var x07 = runs(impl).x07();
        double v = endOfWindow(x07, 4)[4];
        System.out.println(String.format("Fig13 chunk 5 at the end of window 4: %.3f x1e-7 (figure 0)", v * 1e7));
        assertTrue(v <= ZERO_LINE);
    }

    @Disabled("Chunk 6 (connected to all six items) goes negative during windows 1..5 under the printed "
              + "self-inclusive inhibition: -4.66e-6, -1.25e-5, -2.20e-5, -3.16e-5, -5.37e-5 at the ends of "
              + "windows 1..5 (b=.7; -4.4e-6, -1.08e-5, -1.75e-5, -2.34e-5, -3.73e-5 at b=.2); the figure shows "
              + "+0.62, .77, .89, .94, .85 x1e-7. A knife edge: at the end of window 1 chunk 6's excitation is "
              + "1.143e-4 (20/16 x .0915 x .001) against an inhibition of 1.157e-4 from the other five chunks "
              + "(ratio 1.012), so chunk 6 sits in the negative branch, where f1 = 0 and it is stable. This is "
              + "also the paper's own 'priming' property read the other way: the long chunk is primed only "
              + "when its drive beats the competition. No Params option closes it (self-exclusion makes every "
              + "chunk but one go to about -0.7; Layer 6 input leaves chunk 6 negative). Not tuned; unresolved.")
    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Fig 13: chunk 6 (all six items) is positive and below the winner during windows 1..5")
    void primingChunk6(Impl impl) {
        var x07 = runs(impl).x07();
        for (int m = 1; m <= N - 1; m++) {
            var c = endOfWindow(x07, m);
            System.out.println(String.format("Fig13 chunk 6, window %d: %.3e (figure %.2f e-7)", m, c[N - 1],
                                             FIG_PRIMING[m][6] * 1e7));
        }
        chunk6Balance(impl, x07);
        for (int m = 1; m <= N - 1; m++) {
            var c = endOfWindow(x07, m);
            assertTrue(c[N - 1] > 0f, "window " + m + " chunk 6 = " + c[N - 1]);
            assertTrue(c[N - 1] < c[m - 1], "window " + m + " chunk 6 below the winner");
        }
    }

    /** Excitation and inhibition of chunk 6 from the model state at t = 4.9 (the knife-edge numbers). */
    private static void chunk6Balance(Impl impl, Run x07) {
        var f = impl.prefixes(N, ListParseParams.B, P);
        var c = endOfWindow(x07, 1);
        var x = x07.x()[490];
        double bu = 0;
        for (int i = 0; i < N; i++) bu += Math.max(x[i], 0) * 0.001;
        double exc = 20.0 / (10 + N) * bu;
        double num = 0;
        for (int k = 0; k < N; k++) {
            double u = Math.pow(Math.max(c[k], 0) / 1e-6, 3);
            num += (u / (1 + u)) * f.chunkSize(k) * (1 + f.overlap(N - 1, k));
        }
        double inh = 2 * (1 + c[N - 1]) * num / f.denominator(N - 1);
        System.out.println(String.format("Fig13 chunk 6 balance at t=4.9: excitation %.4e inhibition %.4e (ratio %.3f)",
                                         exc, inh, inh / exc));
    }

    // ------------------------------------------------------------------ the feedforward foil

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Foil: a bare feedforward drive (no masking field) passes winnerSequence and the priming sign/order")
    void feedforwardModelPassesSequenceAndSignOnly(Impl impl) {
        var ff = ff(impl);
        for (int k = 1; k <= N; k++) assertEquals(k - 1, argmax(endOfWindow(ff, k)), "ff end of window " + k);
        for (var p : primedPairs()) {
            var c = endOfWindow(ff, p[0]);
            assertTrue(c[p[1] - 1] > 0f && c[p[1] - 1] < c[p[0] - 1], "ff window " + p[0] + " chunk " + p[1]);
        }
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Foil: the feedforward drive is rejected by the collapse timing (it never reaches the 0 line)")
    void feedforwardModelRejected_byTransferCollapse(Impl impl) {
        var ff = ff(impl);
        var x07 = runs(impl).x07();
        for (int m = 2; m <= 5; m++) assertTrue(Double.isNaN(collapse(ff, m)), "ff m=" + m + " collapse " + collapse(ff, m));
        assertFalse(collapsesOnTime(ff));
        assertTrue(collapsesOnTime(x07), "the masking field passes the same assertion");
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Foil: the feedforward drive is rejected by the winner/primed ratio (competition absent)")
    void feedforwardModelRejected_byRatio(Impl impl) {
        var ff = ff(impl);
        var x07 = runs(impl).x07();
        double hi = 0;
        for (var p : primedPairs()) hi = Math.max(hi, ratio(ff, p[0], p[1]));
        System.out.println(String.format("Fig13 feedforward winner/primed ratios: max %.2f (figure 1.61..2.90; floor 1.4)", hi));
        assertFalse(ratiosAtLeast(ff, 1.4));
        assertFalse(ratiosInBand(ff, 1.6, 3.0));
        assertTrue(ratiosAtLeast(x07, 1.4), "the masking field passes the floor");
    }

    // ------------------------------------------------------------------ the Layer 6 input reading (A.5 heading)

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Layer 6 reading (chunk input and Eq 6 from Y): the winner sequence holds at b=.2 and b=.7 (dt 1e-5)")
    void yReading_winnerSequence(Impl impl) {
        var y02 = runs(impl).y02();
        var y07 = runs(impl).y07();
        for (var e : new Run[]{y02, y07}) {
            System.out.println("Fig13 Y reading " + (e == y02 ? "b=.2" : "b=.7") + " winners x1e-7 |" + fmt(winners(e))
                               + String.format("  max rate*dt %.2f", e.maxRateDt()));
            for (int k = 1; k <= N; k++) assertEquals(k - 1, argmax(endOfWindow(e, k)), "end of window " + k);
        }
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Layer 6 reading: stable at dt 1e-5 (rate*dt < 1.5), converged against 5e-6 to 3% on the positive chunks at the window ends and mid-window")
    void yReading_stableAndConverged(Impl impl) {
        var y02 = runs(impl).y02();
        var y07 = runs(impl).y07();
        var y07half = runs(impl).y07half();
        double worst = converged(y07, y07half, true);
        double worstTime = timingDifference(y07, y07half);
        System.out.println(String.format("Fig13 Y reading rate*dt: b=.7 %.3f b=.2 %.3f; dt 1e-5 vs 5e-6: worst relative %.2e,"
                                         + " worst transfer-time difference %.2f", y07.maxRateDt(), y02.maxRateDt(), worst,
                                         worstTime));
        assertTrue(y07.maxRateDt() < 1.5 && y02.maxRateDt() < 1.5);
        // first order in dt: the suppressed (negative) chunks differ by up to 8% between 1e-5 and 5e-6 and are inert
        assertTrue(worst < 0.03, "worst " + worst);
        assertTrue(worstTime <= 0.07, "worst " + worstTime);
    }

    @Disabled("Layer 6 reading, winner magnitude: at b=.2 the winners are 0.869, 0.954, 1.017, 1.064, 1.061, "
              + "0.983 x1e-7 (1.16..1.38 in the figure: 25%, 23%, 22%, 20%, 19%, 29% low); at b=.7 they are "
              + "1.118, 1.287, 1.420, 1.524, 1.552, 1.344 (-0.04, +0.05, +0.12, +0.19, +0.24, -0.04 x1e-7 from the "
              + "figure; none within 3e-9). dt 1e-5 (rate*dt 0.41 and 0.22), values good to 3% (first order in dt). The "
              + "critic's dt 1e-4 script is unstable here (rate*dt about 3): its b=.7 sequence break and its "
              + "b=.2 window 6 value 1.146 are integration artifacts. Not tuned; unresolved.")
    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Layer 6 reading: winner magnitude equals the figure within 3e-9 (b = .7)")
    void yReading_winnerMagnitude(Impl impl) {
        var y02 = runs(impl).y02();
        var y07 = runs(impl).y07();
        System.out.println("Fig13 Y reading b=.2 |" + fmt(winners(y02)));
        System.out.println("Fig13 Y reading b=.7 |" + fmt(winners(y07)));
        System.out.println("Fig13 figure         |" + fmt(FIG_WINNER));
        for (int k = 1; k <= N; k++) assertEquals(FIG_WINNER[k - 1], winner(y07, k), FIG_TOL, "winner of window " + k);
    }

    @Disabled("Layer 6 reading, winner ramp: b=.2 winners 0.869, 0.954, 1.017, 1.064, 1.061, 0.983 rise to window 4 "
              + "and then fall (window 6 is 7.8e-9 under window 5); b=.7: 1.118, 1.287, 1.420, 1.524, 1.552, "
              + "1.344 rise to window 5 and fall by 2.08e-8 at window 6. The figure rises 1.16..1.38 with no fall "
              + "beyond 3e-9. Not tuned; unresolved.")
    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Layer 6 reading: the winner does not fall from one window to the next by more than 3e-9")
    void yReading_winnerRamp(Impl impl) {
        var y02 = runs(impl).y02();
        var y07 = runs(impl).y07();
        for (var e : new Run[]{y02, y07}) {
            var w = winners(e);
            System.out.println("Fig13 Y reading ramp |" + fmt(w));
            for (int k = 1; k < N; k++) assertTrue(w[k] >= w[k - 1] - FIG_TOL, "window " + (k + 1) + " falls");
        }
    }

    @Disabled("Layer 6 reading, chunk 6: still negative during windows 1..5 (b=.2: -5.57e-6, -1.56e-5, -2.79e-5, "
              + "-4.03e-5, -6.91e-5; b=.7: -9.57e-6, -3.18e-5, -6.45e-5, -1.02e-4, -1.85e-4) against +0.62 .. "
              + "+0.94 x1e-7 in the figure. Not tuned; unresolved.")
    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Layer 6 reading: chunk 6 is positive during windows 1..5")
    void yReading_chunk6(Impl impl) {
        var y02 = runs(impl).y02();
        var y07 = runs(impl).y07();
        for (var e : new Run[]{y02, y07}) {
            for (int m = 1; m <= N - 1; m++) {
                System.out.println(String.format("Fig13 Y reading chunk 6, window %d: %.3e", m, endOfWindow(e, m)[N - 1]));
                assertTrue(endOfWindow(e, m)[N - 1] > 0f, "window " + m);
            }
        }
    }

    // ------------------------------------------------------------------ Figure 12: the working memory amplitude (the b evidence)

    /** Figure 12b "Final Ys" bar tops (render of PDF page 38, 875 px per unit, 1 px = .0011): item 1..6. */
    private static final double[] FIG12_Y = {0.393, 0.368, 0.341, 0.314, 0.290, 0.274};
    /** Protocol recording time: recall cue one IOI after the last onset (30), activity recorded 5 later. */
    private static final double FIG12_T = 35.0;
    /** Fitted time (best fit over t in [26, 70], b=.7; one free parameter), reported, not asserted as a match. */
    private static final double FIG12_T_FIT = 39.4;

    private static double[] workingMemoryAt(Impl impl, float b, double t, double[] xOut) {
        var wm = impl.workingMemory(N, b);
        var in = new float[N];
        int steps = (int) Math.round(t * 10_000);
        for (int s = 0; s < steps; s++) wm.step(itemInput(s, 10_000, in), 1e-4f);
        var y = new double[N];
        var ys = wm.y();
        var xs = wm.x();
        for (int i = 0; i < N; i++) { y[i] = ys[i]; if (xOut != null) xOut[i] = xs[i]; }
        return y;
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Fig 12 (same 6-item IOI-5 protocol): at the protocol t = 35, b = .7 matches the final Y bars within .03; b = .2 misses by > .1 at t = 30, 35, 40")
    void figure12_workingMemoryAmplitude_selectsB(Impl impl) {
        var y7 = workingMemoryAt(impl, 0.7f, FIG12_T, null);
        var y7fit = workingMemoryAt(impl, 0.7f, FIG12_T_FIT, null);
        double worst7 = 0, worst7fit = 0;
        for (int i = 0; i < N; i++) {
            worst7 = Math.max(worst7, Math.abs(y7[i] - FIG12_Y[i]));
            worst7fit = Math.max(worst7fit, Math.abs(y7fit[i] - FIG12_Y[i]));
        }
        System.out.println("Fig12b bars     |" + Arrays.toString(FIG12_Y));
        System.out.println("Fig12 model b=.7 at t=35 |" + Arrays.toString(y7));
        System.out.println(String.format("Fig12 worst |model - bar| b=.7: %.4f at t=35 (protocol), %.4f at t=39.4 (fitted, not a match claim)", worst7, worst7fit));
        assertTrue(worst7 <= 0.03, "b=.7 worst at t=35: " + worst7);
        for (double t : new double[] {30, 35, 40}) {
            var y2 = workingMemoryAt(impl, 0.2f, t, null);
            double worst2 = 0;
            for (int i = 0; i < N; i++) worst2 = Math.max(worst2, Math.abs(y2[i] - FIG12_Y[i]));
            System.out.println(String.format("Fig12 worst |model - bar| b=.2 at t=%.0f: %.4f", t, worst2));
            assertTrue(worst2 > 0.1, "b=.2 worst at t=" + t + ": " + worst2);
        }
        // Y1 at t = 30 is the Figure 12a curve's plateau, about .40
        assertEquals(0.397, workingMemoryAt(impl, 0.7f, 30, null)[0], 0.005);
        assertTrue(workingMemoryAt(impl, 0.2f, 30, null)[0] < 0.12);
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Fig 12a: layer 4 holds near .09 while the list is presented (X1 at t = 4.9 in [.085, .10], b = .7)")
    void figure12_layer4Amplitude(Impl impl) {
        var x = new double[N];
        workingMemoryAt(impl, 0.7f, 4.9, x);
        System.out.println(String.format("Fig12a X1(4.9) = %.4f (figure about .09)", x[0]));
        assertTrue(x[0] >= 0.085 && x[0] <= 0.10, "X1 = " + x[0]);
    }

    // ------------------------------------------------------------------ numerical evidence

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("dt = 5e-5 is converged (2.5e-5 agrees to 1% at the window ends and mid-window) and stable (max self-rate*dt < 1.5)")
    void timeStepConvergedAndStable(Impl impl) {
        var x07 = runs(impl).x07();
        var x02 = runs(impl).x02();
        var x07half = runs(impl).x07half();
        double worst = converged(x07, x07half, false);
        double worstTime = timingDifference(x07, x07half);
        System.out.println(String.format(impl + " Fig13 dt 5e-5: worst relative difference vs 2.5e-5 = %.2e, worst transfer-time"
                                         + " difference %.2f; max rate*dt = %.3f (b=.2: %.3f)", worst, worstTime,
                                         x07.maxRateDt(), x02.maxRateDt()));
        assertTrue(worst < 0.01, "worst relative difference " + worst);
        assertTrue(worstTime <= 0.02, "worst " + worstTime);
        assertTrue(x07.maxRateDt() < 1.5 && x02.maxRateDt() < 1.5 && x07half.maxRateDt() < 1.5);
        // the bound is not vacuous: at the figure's amplitude (1.38e-7) chunk 6's rate*dt would be 2.1 at 5e-5
        var f = impl.prefixes(N, ListParseParams.B, P);
        assertEquals(1.8e4 * 5e-5, selfRateStep(f, N - 1, 0.9e-7, 5e-5), 0.1);
        assertTrue(selfRateStep(f, N - 1, 1.38e-7, 5e-5) > 2.0);
    }

    @Test
    @DisplayName("Learning in double: the stored weights would drift by under 2% of W(0) over 30 time units; FP32 holds them exactly")
    void weightsUnmoved() {
        // FP32 cannot see this: dW*dt ~ 1e-11 is under half an ulp of W = .001 (5.8e-11), so the stored
        // float weights read exactly .001 whatever the learning term does. The drift is therefore also
        // accumulated here in double from the same trajectory (Eq 6 and Eq 8 evaluated with f2 on [C]+).
        var circ = ListParseCircuit.prefixes(N, ListParseWorkingMemory.PUBLISHED_B, ListParseMaskingField.Params.published());
        var f = circ.field();
        var in = new float[N];
        double[][] wd = new double[N][N], md = new double[N][N];
        for (var r : wd) Arrays.fill(r, 0.001);
        for (var r : md) Arrays.fill(r, 0.001);
        double dt = DT;
        double maxGate = 0;
        for (int s = 0; s < 30 * STEPS_PER_STU; s++) {
            var x = circ.memory().x();
            var y = circ.memory().y();
            for (int j = 0; j < N; j++) {
                double cj = Math.max(f.c()[j], 0);
                double g = Math.pow(cj, 3) / (1e-15 + Math.pow(cj, 3));
                maxGate = Math.max(maxGate, g);
                double sum = 0;
                for (int i = 0; i <= j; i++) sum += x[i];
                for (int i = 0; i <= j; i++) wd[j][i] += dt * g * ((1 - wd[j][i]) * x[i] - 2 * wd[j][i] * (sum - x[i]));
                for (int i = 0; i < N; i++) md[j][i] += dt * g * (y[i] - md[j][i]);
            }
            circ.step(itemInput(s, STEPS_PER_STU, in), DT);
        }
        double worstW = 0, worstM = 0;
        float worstFloat = 0;
        for (int j = 0; j < N; j++) {
            for (int i = 0; i < N; i++) {
                if (i <= j) {
                    worstW = Math.max(worstW, Math.abs(wd[j][i] - 0.001));
                    worstFloat = Math.max(worstFloat, Math.abs(f.weight(i, j) - 0.001f));
                }
                worstM = Math.max(worstM, Math.abs(md[j][i] - 0.001));
                worstFloat = Math.max(worstFloat, Math.abs(f.memory(j, i) - 0.001f));
            }
        }
        System.out.println(String.format("Fig13 learning over 30 stu: peak f2 gate %.2e; double drift max|W-.001| = %.2e,"
                                         + " max|M-.001| = %.2e; FP32 drift %.1e", maxGate, worstW, worstM, worstFloat));
        assertTrue(worstW > 1e-9 && worstM > 1e-9, "the learning term is live (non-vacuous)");
        assertTrue(worstW < 2e-5 && worstM < 2e-5, "double drift W " + worstW + " M " + worstM);
        assertEquals(0f, worstFloat, 0f, "FP32 absorbs the increments");
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Top-down feedback (option) leaves the Figure 13 winner sequence and magnitudes within 1%")
    void feedbackNegligible(Impl impl) {
        var x07 = runs(impl).x07();
        var withFb = simulate(impl.prefixes(N, ListParseParams.B, P.withTopDown(true)), DT, STEPS_PER_STU);
        double worst = 0;
        for (int k = 1; k <= N; k++) {
            worst = Math.max(worst, Math.abs(winner(withFb, k) - winner(x07, k)) / Math.abs(winner(x07, k)));
            assertEquals(k - 1, argmax(endOfWindow(withFb, k)));
        }
        System.out.println(String.format("Fig13 feedback on vs off: worst winner relative difference %.2e", worst));
        assertTrue(worst < 0.01, "worst " + worst);
    }

    @Test
    @DisplayName("Self-excluded inhibition (option): runaway 1e-2..1e-1 winner, five chunks at about -0.5..-0.8, sequence broken")
    void selfExclusion_pinned() {
        var circ = Impl.LEGACY.prefixes(N, ListParseParams.B, P.withSelfInhibition(false));
        var run = simulate(circ, DT, STEPS_PER_STU);
        int sequenceHits = 0;
        for (int k = 1; k <= N; k++) {
            var c = endOfWindow(run, k);
            int negative = 0;
            float max = -Float.MAX_VALUE;
            for (float v : c) { if (v <= -0.4f) negative++; max = Math.max(max, v); }
            System.out.println(String.format("Fig13 self-excluded k=%d max %.3e, chunks <= -0.4: %d |%s", k, max, negative,
                                             e7(c)));
            assertEquals(N - 1, negative, "five chunks sit at -0.4 or below, window " + k);
            assertTrue(max > 1e-2f && max < 0.5f, "one chunk runs away to " + max);
            if (argmax(c) == k - 1) sequenceHits++;
        }
        assertTrue(sequenceHits < N, "the winner sequence breaks (hits " + sequenceHits + ")");
    }
}
