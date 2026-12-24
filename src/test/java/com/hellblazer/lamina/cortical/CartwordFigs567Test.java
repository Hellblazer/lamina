// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import com.hellblazer.lamina.cortical.cartword.CartwordCapability;
import com.hellblazer.lamina.cortical.cartword.CartwordCircuit;
import com.hellblazer.lamina.cortical.cartword.CartwordProtocol;
import com.hellblazer.lamina.cortical.cartword.ChunkCode;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;

import static com.hellblazer.lamina.cortical.CartwordFig3Test.*;
import static com.hellblazer.lamina.cortical.CartwordProbeTest.COLS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-093 Phase 4: Figs 5 ("1-_-3"), 6 ("1-*-3") and 7 ("1-*-5"), time unit frozen at 10 ms, deterministic
 * one-fifth noise (OR-5), production FP32 at the default readings A (input amplitude 0.05, eq 17's self term
 * {@code |J| f2([C]+) Z^L}, Z^L depleted by {@code [C - gamma_L]+}), sampled on the probe's 1 ms grid.
 *
 * <p>Structural gates G5.1, G5.2, G5.3, G6.1 and G7.1 are plain tests; G67 checks that Fig 7 is Fig 6
 * relabeled (items 2 and 4, 3 and 5, chunks 6 and 7 swapped), a consistency check of the port and not an
 * independent test of the paper. The quantitative gates, characterization against the probe and the
 * dt-halving tests follow {@link CartwordFig3Test}: one test per Fig 5-7 row of expected.tsv, each asserted
 * (every row's {@code verdict_eye} is pass), the digitized quantities expected.tsv does not list gated the same
 * way, and one test per Fig 5-7 row of probe_events.tsv within the Phase 2 bounds. The robustness experiment
 * with random per-step noise is not a gate: its counts are pinned so a change shows.
 */
class CartwordFigs567Test {

    static final String[] FIGS = {"5", "6", "7"};
    static final Map<String, double[][]> TRACES = new HashMap<>();

    @BeforeAll
    static void run() {
        for (String f : FIGS) TRACES.put(f, CartwordProbeTest.record(f, false));
    }

    static double[][] tr(String fig) {
        return TRACES.get(fig);
    }

    static boolean inFigs(String fig) {
        return fig.equals("5") || fig.equals("6") || fig.equals("7");
    }

    static int ups(double[][] t, int item) {
        double[] p = series(t, col("CI", item));
        int n = 0;
        for (int s = 1; s < p.length; s++) if (p[s - 1] <= 0.5 && p[s] > 0.5) n++;
        return n;
    }

    /** Chunk overtake at the digitized target ± 10 ms, the list chunk the largest from then to 600 ms. */
    static void assertOvertakesAndStays(String fig, String gate, String item) throws IOException {
        double[][] t = tr(fig);
        String chunk = item.substring(0, 2), back = "s1>" + chunk;
        Double oc = quantity(t, fig, "chunk_overtake_ms", item);
        assertNotNull(oc, "Fig " + fig + ": " + chunk + " overtakes singleton 1");
        assertEquals(target(gate, "chunk_overtake_ms", item), oc, GATE_MS, "Fig " + fig + " overtake time");
        assertNull(quantity(t, fig, "s1_reovertakes_ms", back), "Fig " + fig + ": singleton 1 never leads again");
        assertEquals(0.0, quantity(t, fig, "chunk_not_largest_after_overtake", chunk),
                     "Fig " + fig + ": no other chunk leads after the overtake");
    }

    // ------------------------------------------------------------------ structural gates

    /** G5.1: item 2 is never perceived, and Y_2 and X_2 are exactly 0.0f at every step (not only every sample). */
    @Test
    void g51SilentItemStaysExactlyZero() {
        assertEquals(0, ups(tr("5"), 2), "item 2 never perceived");
        CartwordProtocol p = CartwordProbeTest.protocol("5");
        CartwordCircuit c = CartwordRuns.readingA(1);
        float[] s = new float[CartwordCircuit.MEMBER_STATE];
        int y1 = CartwordCircuit.LOWER_STATE + CartwordCircuit.Y, y2 = y1 + 1, x2 = CartwordCircuit.LOWER_STATE + CartwordCircuit.X + 1;
        float y1Max = 0f;
        for (long step = 0; step <= 600L * p.stepsPerMs(); step++) {
            p.write(p.ms(step), c.input(), 0, 1);
            c.step(p.dt());
            c.read(0, s);
            if (s[y2] != 0.0f || s[x2] != 0.0f) {
                throw new AssertionError("step " + step + ": Y_2 = " + s[y2] + ", X_2 = " + s[x2]);
            }
            y1Max = Math.max(y1Max, s[y1]);
        }
        assertTrue(y1Max > 0.5f, "control: the same offsets read a driven item, Y_1 peaks at " + y1Max);
    }

    /** G5.2: a gap between the item 1 percept's offset and the item 3 percept's onset. */
    @Test
    void g52GapBetweenItemOneAndItemThree() {
        Double off1 = quantity(tr("5"), "5", "percept_offset_ms", "1");
        Double on3 = quantity(tr("5"), "5", "percept_onset_ms", "3");
        assertNotNull(off1, "item 1 percept ends");
        assertNotNull(on3, "item 3 perceived");
        assertTrue(on3 > off1, "gap: item 1 ends at " + off1 + ", item 3 starts at " + on3);
    }

    /** G5.3: chunk 6 overtakes singleton 1 at the digitized 136.5 ms ± 10 and stays the largest to 600 ms. */
    @Test
    void g53ChunkSixOvertakesAndStaysLargest() throws IOException {
        assertOvertakesAndStays("5", "G5.3", "c6>s1");
    }

    /**
     * G6.1 and G7.1: the word's three items perceived once each in order, the restored middle item after 100 ms,
     * the noise-only items never; the list chunk overtakes singleton 1 at the digitized target ± 10 and stays the
     * largest to 600 ms.
     */
    @ParameterizedTest(name = "Fig {0}")
    @ValueSource(strings = {"6", "7"})
    void g61g71RestoredWordInOrder(String fig) throws IOException {
        double[][] t = tr(fig);
        int[] word = fig.equals("6") ? new int[] {1, 2, 3} : new int[] {1, 4, 5};
        int[] never = fig.equals("6") ? new int[] {4, 5} : new int[] {2, 3};
        double prev = -1;
        for (int i : word) {
            assertEquals(1, ups(t, i), "Fig " + fig + ": item " + i + " perceived once");
            double on = quantity(t, fig, "percept_onset_ms", "" + i);
            assertTrue(on > prev, "Fig " + fig + ": item " + i + " after the previous item");
            prev = on;
        }
        assertTrue(quantity(t, fig, "percept_onset_ms", "" + word[1]) > 100, "Fig " + fig + ": restored item after 100 ms");
        for (int i : never) assertEquals(0, ups(t, i), "Fig " + fig + ": item " + i + " never perceived");
        assertOvertakesAndStays(fig, fig.equals("6") ? "G6.1" : "G7.1", fig.equals("6") ? "c6>s1" : "c7>s1");
    }

    /** Items 2 and 4, 3 and 5, chunks 6 and 7 swapped: the trace column a Fig 7 column maps to in Fig 6. */
    static double[][] relabel(double[][] t) {
        int[] item = {0, 3, 4, 1, 2};
        double[][] out = new double[t.length][COLS];
        for (int s = 0; s < t.length; s++) {
            for (int v = 0; v < 5; v++) for (int i = 0; i < 5; i++) out[s][v * 5 + item[i]] = t[s][v * 5 + i];
            for (int j = 0; j < 5; j++) out[s][25 + item[j]] = t[s][25 + j]; // singleton chunks follow their items
            out[s][30] = t[s][31];
            out[s][31] = t[s][30];
        }
        return out;
    }

    /**
     * G67: relabeled Fig 7 equals Fig 6 by the three measures: event times within one step, peaks within 1e-5,
     * values within 1e-5 at samples at least 2 ms from any event plus the local slope times the largest event
     * shift between the two runs, the rule decided for dt/2, with {@link CartwordProbeTest#SUMMATION_ORDER_TOL}
     * (1e-4) for values: the relabeling changes FP32 summation order, and the chunk rise amplifies that rounding
     * difference. At reading A the worst value difference is 4.9e-5 (F_2 at 495 ms, from a 0.011 ms event shift);
     * at the printed readings it was 2.3e-5 on F1's rise at 154 ms.
     */
    @Test
    void g67FigSevenMirrorsFigSix() {
        CartwordProtocol p = CartwordProbeTest.protocol("6");
        double[][] mirrored = relabel(tr("7"));
        double shift = largestEventShift("6", mirrored, tr("6"));
        assertTrue(shift < 1.0 / p.stepsPerMs(), "largest event shift " + shift + " ms is under one step");
        CartwordProbeTest.compare("6", " (relabeled Fig 7)", mirrored, tr("6"), 1.0 / p.stepsPerMs(), 1e-5,
                                  CartwordProbeTest.SUMMATION_ORDER_TOL, shift, 2);
    }

    // ------------------------------------------------------------------ quantitative gates and characterization

    static List<String[]> gateRows() throws IOException {
        List<String[]> out = new ArrayList<>();
        for (String[] r : rows("expected.tsv")) if (inFigs(r[1])) out.add(r);
        return out;
    }

    /** One test per Fig 5-7 row of expected.tsv, every row asserted: its predicted verdict must be pass. */
    @TestFactory
    List<DynamicTest> quantitativeGates() throws IOException {
        List<DynamicTest> tests = new ArrayList<>();
        for (String[] r : gateRows()) {
            String gate = r[0], fig = r[1], q = r[2], item = r[3], verdict = r[10];
            double target = Double.parseDouble(r[4]), tol = Double.parseDouble(r[6]);
            String name = gate + " Fig " + fig + " " + q + " " + item;
            tests.add(DynamicTest.dynamicTest(name, () -> {
                assertEquals("pass", verdict, name + ": expected.tsv predicts " + verdict);
                Double v = quantity(tr(fig), fig, q, item);
                assertNotNull(v, name + " occurs");
                assertEquals(target, v, tol, String.format("%s: production %s, target %.4f, tolerance %.4f", name, v, target, tol));
            }));
        }
        assertEquals(EXPECTED_ROWS, tests.size(), "Fig 5-7 rows of expected.tsv");
        return tests;
    }

    static final int EXPECTED_ROWS = 35;

    /** Every Fig 5-7 quantity the probe reports, pinned to the probe within the Phase 2 bounds. */
    @TestFactory
    List<DynamicTest> characterization() throws IOException {
        List<DynamicTest> tests = new ArrayList<>();
        for (String[] r : rows("out/probe_events.tsv")) {
            if (!inFigs(r[0])) continue;
            String fig = r[0], q = r[1], item = r[2];
            Double probe = r[3].isEmpty() ? null : Double.parseDouble(r[3]);
            tests.add(DynamicTest.dynamicTest("Fig " + fig + " " + q + " " + item, () -> {
                Double v = quantity(tr(fig), fig, q, item);
                if (probe == null) {
                    assertNull(v, q + " " + item + " does not occur in the probe");
                    return;
                }
                assertNotNull(v, q + " " + item + " occurs in the probe");
                double bound = isTime(q) ? EVENT_BOUND_MS : q.startsWith("chunk_not") || q.startsWith("G_closes")
                                                               ? 0 : VALUE_BOUND;
                assertEquals(probe, v, bound + 5e-5, "Fig " + fig + " " + q + " " + item);
            }));
        }
        assertEquals(154, tests.size(), "Fig 5-7 rows of probe_events.tsv");
        return tests;
    }

    /**
     * Fig 6 working memory at 300 ms for the noise-only items 4 and 5, which the paper plots as one magenta curve
     * (data/fig6_X.tsv, fig6_Y.tsv, column 45): each item's X and Y against the digitized value within the replication
     * tolerance ±0.02, and against the probe trace within 1e-3. {@link #ungatedDigitizedQuantities} gates the pair's
     * whole time course.
     */
    @Test
    void figSixNoiseItemsAt300() throws IOException {
        double[][] t = tr("6"), probe = CartwordProbeTest.probe("6", false);
        double dx = digitized("6", "X_at_300", "45"), dy = digitized("6", "Y_at_300", "45");
        for (int i : new int[] {4, 5}) {
            double x = t[300][col("X", i)], y = t[300][col("Y", i)];
            assertEquals(dx, x, GATE_VALUE, "Fig 6 X_" + i + " at 300 ms against the digitized " + dx);
            assertEquals(dy, y, GATE_VALUE, "Fig 6 Y_" + i + " at 300 ms against the digitized " + dy);
            assertEquals(probe[300][col("X", i)], x, VALUE_BOUND, "Fig 6 X_" + i + " at 300 ms against the probe");
            assertEquals(probe[300][col("Y", i)], y, VALUE_BOUND, "Fig 6 Y_" + i + " at 300 ms against the probe");
        }
    }

    /** The digitized value of one row of out/ungated.tsv. */
    static double digitized(String fig, String q, String item) throws IOException {
        for (String[] r : rows("out/ungated.tsv")) {
            if (r[0].equals(fig) && r[1].equals(q) && r[2].equals(item)) return Double.parseDouble(r[3]);
        }
        throw new IllegalArgumentException("no ungated.tsv row " + fig + " " + q + " " + item);
    }

    /**
     * The digitized Fig 5-7 quantities expected.tsv does not list (out/ungated.tsv, make_ungated.py), with the list
     * chunk's peak and the noise-only items' X and Y every 50 ms from 150 to 600 ms (Fig 6 items 4 and 5, Fig 7 items
     * 2 and 3, each pair one curve in the paper): each gated at the replication tolerance and pinned to the probe.
     */
    @TestFactory
    List<DynamicTest> ungatedDigitizedQuantities() throws IOException {
        return ungatedGates(CartwordFigs567Test::tr, 94, "5", "6", "7");
    }

    // ------------------------------------------------------------------ stability

    static double[][] half(String fig) {
        CartwordProtocol p = CartwordProbeTest.protocol(fig);
        return recordHalfStep(new CartwordProtocol(p.segments(), p.amplitude(), p.msPerUnit(), p.dt() / 2));
    }

    /** The largest move of any event (measure 1) between two runs of figure {@code fig}, in ms. */
    static double largestEventShift(String fig, double[][] a, double[][] b) {
        Map<String, Double> ea = CartwordProbeTest.events(a, fig), eb = CartwordProbeTest.events(b, fig);
        double shift = 0;
        for (String k : ea.keySet()) {
            Double x = ea.get(k), y = eb.get(k);
            if (x == null || y == null) {
                assertEquals(x, y, "Fig " + fig + " " + k + " occurs in both runs");
                continue;
            }
            shift = Math.max(shift, Math.abs(x - y));
        }
        return shift;
    }

    /** dt against dt/2 must agree within this fraction of each gate tolerance. */
    static final double HALF_STEP_FRACTION = 0.1;

    /**
     * dt against dt/2 (0.0025 against 0.00125 model units) by the three measures, within a tenth of each gate
     * tolerance: event times within 1 ms; peaks within 0.002; values within 0.002 at samples at least 2 ms from any
     * event, plus the local slope times the run's largest event shift (the rule decided 2026-12-05 for dt/2). At the
     * earlier step 0.005 the late items of Figs 6 and 7 did not meet this: the last item's percept offset moved
     * 1.26 ms, and halving again moved it 0.54 ms (first-order Euler), so the step was halved. The shift is asserted
     * below 1 ms so a growing shift shows.
     */
    @ParameterizedTest(name = "Fig {0}")
    @ValueSource(strings = {"5", "6", "7"})
    void halfStepAgreesWithinATenthOfTheGates(String fig) {
        double[][] h = half(fig);
        double shift = largestEventShift(fig, tr(fig), h);
        assertTrue(shift < GATE_MS * HALF_STEP_FRACTION, "Fig " + fig + ": largest dt/2 event shift " + shift + " ms");
        CartwordProbeTest.compare(fig, " (dt/2)", h, tr(fig), GATE_MS * HALF_STEP_FRACTION,
                                  GATE_VALUE * HALF_STEP_FRACTION, GATE_VALUE * HALF_STEP_FRACTION, shift, 2);
    }

    /** The dt-halving test on every Fig 5-7 gate quantity: within {@link #HALF_STEP_FRACTION} of each tolerance. */
    @ParameterizedTest(name = "Fig {0}")
    @ValueSource(strings = {"5", "6", "7"})
    void everyGateQuantityAgreesAtHalfStep(String fig) throws IOException {
        double[][] h = half(fig);
        int n = 0;
        for (String[] r : gateRows()) {
            if (!r[1].equals(fig)) continue;
            String name = r[0] + " " + r[2] + " " + r[3];
            Double a = quantity(tr(fig), fig, r[2], r[3]), b = quantity(h, fig, r[2], r[3]);
            assertNotNull(a, name);
            assertNotNull(b, name + " at dt/2");
            assertEquals(a, b, Double.parseDouble(r[6]) * HALF_STEP_FRACTION, name + " at dt/2");
            n++;
        }
        assertEquals(Map.of("5", 9, "6", 16, "7", 10).get(fig), n, "Fig " + fig + " gate rows");
    }

    // ------------------------------------------------------------------ robustness experiment (counts pinned, not a gate)

    static final int SEEDS = 20;

    /**
     * Fig 6 or 7 with random noise: during the noise segment one feature, drawn uniformly, gets the full amplitude
     * (p. 449), instead of every feature getting a fifth. The draw is held for {@code CartwordCapability.NOISE_HOLD}
     * (OR-19), which is one step at OR-4's dt, so the intensity does not depend on the step. Seeded per run.
     */
    static double[][] recordRandomNoise(CartwordProtocol p, long seed) {
        return recordRandomNoise(p, seed, CartwordRuns.readingA(1));
    }

    static double[][] recordRandomNoise(CartwordProtocol p, long seed, CartwordCircuit c) {
        SplittableRandom rng = new SplittableRandom(seed);
        int per = p.stepsPerMs();
        double[][] out = new double[601][COLS];
        float[] s = new float[CartwordCircuit.MEMBER_STATE];
        float[] in = c.input();
        double holdMs = (double) CartwordCapability.NOISE_HOLD * p.msPerUnit();
        long[] slotOf = new long[p.segments().size()];
        int[] feature = new int[slotOf.length];
        java.util.Arrays.fill(slotOf, Long.MIN_VALUE);
        for (long step = 0; step <= 600L * per; step++) {
            float ms = p.ms(step);
            for (int i = 0; i < ChunkCode.ITEMS; i++) in[i] = 0f;
            for (int k = 0; k < slotOf.length; k++) {
                CartwordProtocol.Segment g = p.segments().get(k);
                if (g.fromMs() <= ms && ms < g.toMs()) {
                    if (g.item() == CartwordProtocol.NOISE) {
                        long slot = (long) Math.floor(ms / holdMs + CartwordCapability.SLOT_GUARD);
                        if (slot != slotOf[k]) {
                            slotOf[k] = slot;
                            feature[k] = rng.nextInt(ChunkCode.ITEMS);
                        }
                        in[feature[k]] += p.amplitude();
                    } else {
                        in[g.item()] += p.amplitude();
                    }
                }
            }
            c.step(p.dt());
            if (step % per == 0) {
                c.read(0, s);
                int t = (int) (step / per);
                for (int k = 0; k < 15; k++) out[t][k] = s[k];
                for (int k = 0; k < 10; k++) out[t][15 + k] = s[CartwordCircuit.LOWER_STATE + k];
                for (int j = 0; j < 7; j++) out[t][25 + j] = s[CartwordCircuit.LOWER_STATE + CartwordCircuit.CL + j];
            }
        }
        return out;
    }

    /**
     * The word is restored when its list chunk is the largest chunk at 600 ms and its middle item (2 in Fig 6,
     * 4 in Fig 7) is perceived while the other noise item is not.
     */
    static boolean restored(double[][] t, String fig) {
        int chunk = fig.equals("6") ? 5 : 6, middle = fig.equals("6") ? 2 : 4, other = fig.equals("6") ? 4 : 2;
        return argmax(t[600]) == chunk && ups(t, middle) >= 1 && ups(t, other) == 0;
    }

    /** Items perceived (crossing gamma_I once) as a 0/1 pattern over items 1-5, e.g. "11100". */
    static String perceived(double[][] t) {
        StringBuilder b = new StringBuilder();
        for (int i = 1; i <= 5; i++) b.append(ups(t, i));
        return b.toString();
    }

    /**
     * Seeds 1..20, each drawn for both figures. Pinned: every run perceives one whole word once each, 1-2-3 or
     * 1-4-5; a seed gives the same word in Fig 6 and Fig 7, so the noise draw decides and the final item does
     * not; the same chunk is largest at 600 ms in both figures for 19 seeds (seed 13 ends Fig 6 with the singleton
     * chunk 4 largest, though item 4 is not perceived); the restored counts. Not a gate.
     */
    @Test
    void randomNoiseRobustness() {
        int ok6 = 0, ok7 = 0, item3InFig7 = 0, sameChunk = 0;
        StringBuilder detail = new StringBuilder();
        for (long seed = 1; seed <= SEEDS; seed++) {
            double[][] t6 = recordRandomNoise(CartwordProbeTest.protocol("6"), seed);
            double[][] t7 = recordRandomNoise(CartwordProbeTest.protocol("7"), seed);
            String w6 = perceived(t6), w7 = perceived(t7);
            detail.append(String.format("seed %d: Fig 6 %s c%d, Fig 7 %s c%d%n", seed, w6, argmax(t6[600]) + 1, w7,
                                        argmax(t7[600]) + 1));
            assertTrue(w6.equals("11100") || w6.equals("10011"), "seed " + seed + " Fig 6 perceives a whole word: " + w6);
            assertEquals(w6, w7, "seed " + seed + ": the same word in Figs 6 and 7");
            if (argmax(t6[600]) == argmax(t7[600])) sameChunk++;
            if (restored(t6, "6")) ok6++;
            if (restored(t7, "7")) ok7++;
            if (ups(t7, 3) == 1) item3InFig7++;
        }
        assertEquals(19, sameChunk, "seeds with the same winning chunk in both figures\n" + detail);
        assertEquals(RESTORED_6, ok6, "Fig 6 restored count\n" + detail);
        assertEquals(RESTORED_7, ok7, "Fig 7 restored count\n" + detail);
        assertEquals(12, item3InFig7, "Fig 7: item 3, driven only by noise, perceived\n" + detail);
    }

    /** The random-noise harness reproduces {@link CartwordProbeTest#record} on a protocol without noise. */
    @Test
    void randomNoiseHarnessMatchesRecordWithoutNoise() {
        double[][] a = recordRandomNoise(CartwordProbeTest.protocol("5"), 1), b = tr("5");
        for (int t = 0; t <= 600; t++) for (int k = 0; k < COLS; k++) assertEquals(b[t][k], a[t][k], 0.0, t + " ms col " + k);
    }

    static final int RESTORED_6 = 11, RESTORED_7 = 8;

    /**
     * Build order item 9: the same 20 seeds on the printed readings (OR-8, OR-18) at the printed amplitude (OR-2),
     * on the exact Fig 6 and Fig 7 timing. Writes each seed's outcome and the counts; nothing is pinned or compared
     * with the paper. Not a gate.
     */
    @Test
    void randomNoiseAtThePrintedReadings() throws IOException {
        int ok6 = 0, ok7 = 0;
        StringBuilder detail = new StringBuilder();
        for (long seed = 1; seed <= SEEDS; seed++) {
            double[][] t6 = recordRandomNoise(CartwordProbeTest.printedProtocol("6"), seed, CartwordProbeTest.printedCircuit());
            double[][] t7 = recordRandomNoise(CartwordProbeTest.printedProtocol("7"), seed, CartwordProbeTest.printedCircuit());
            boolean r6 = restored(t6, "6"), r7 = restored(t7, "7");
            if (r6) ok6++;
            if (r7) ok7++;
            detail.append(String.format("seed %d: Fig 6 %s c%d %s, Fig 7 %s c%d %s%n", seed, perceived(t6),
                                        argmax(t6[600]) + 1, r6 ? "restored" : "not", perceived(t7),
                                        argmax(t7[600]) + 1, r7 ? "restored" : "not"));
        }
        detail.append(String.format("restored: Fig 6 %d of %d, Fig 7 %d of %d%n", ok6, SEEDS, ok7, SEEDS));
        java.nio.file.Path out = java.nio.file.Path.of("target/cartword-random-noise-printed.txt");
        java.nio.file.Files.createDirectories(out.getParent());
        java.nio.file.Files.writeString(out, detail.toString());
    }
}
