// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import com.hellblazer.lamina.cortical.cartword.CartwordCircuit;
import com.hellblazer.lamina.cortical.cartword.CartwordProtocol;
import com.hellblazer.lamina.cortical.cartword.GateParams;
import com.hellblazer.lamina.cortical.cartword.LowerParams;
import com.hellblazer.lamina.cortical.cartword.UpperParams;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.hellblazer.lamina.cortical.CartwordProbeTest.COLS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-093 Phase 3: the closed loop on Fig 3's protocol ("1-2-3"), and Fig 4, which replots the same run with
 * its feedback signals. Production FP32 at reading A (10 ms per unit, input amplitude 0.05, rectified
 * chunk signals, masking over K != J, eq 17's self term {@code |J| f2([C]+) Z^L}, Z^L depleted by
 * {@code [C - gamma_L]+}), sampled on the probe's 1 ms grid ({@link CartwordProbeTest#record}).
 *
 * <p>Structural gates G3.1, G3.2 and G4 are plain tests. Each quantitative gate is one row of
 * docs/cartword/probe/expected.tsv (digitized target, replication tolerance ±10 ms or ±0.02) and is asserted:
 * every row must predict pass. The digitized Fig 3 quantities expected.tsv does not list (docs/cartword/probe/out/
 * ungated.tsv) are gated the same way ({@link #ungatedGates}). Every quantity also has a characterization test
 * that pins production to the committed probe (docs/cartword/probe/out/probe_events.tsv) within the Phase 2
 * bounds: 0.5 ms for event times, 1e-3 for values. Reading tests flip one excluded reading at a time and check
 * that it fails; the printed readings are selected explicitly ({@link UpperParams#printed()}). The stability
 * test compares dt with dt/2.
 */
class CartwordFig3Test {

    static final Path PROBE = Path.of("docs/cartword/probe");
    static final double EVENT_BOUND_MS = 0.5, VALUE_BOUND = 1e-3; // Phase 2 bounds against the probe
    static final double GATE_MS = 10, GATE_VALUE = 0.02; // Phase 3 replication tolerance

    static double[][] tr;

    @BeforeAll
    static void run() {
        tr = CartwordProbeTest.record("3", false);
    }

    // ------------------------------------------------------------------ quantities, as export.py defines them

    static int col(String var, int item) {
        return switch (var) {
            case "F" -> item - 1;
            case "E" -> 5 + item - 1;
            case "CI" -> 10 + item - 1;
            case "Y" -> 15 + item - 1;
            case "X" -> 20 + item - 1;
            default -> 25 + item - 1; // CL, item = chunk
        };
    }

    static double[] series(double[][] t, int k) {
        double[] v = new double[t.length];
        for (int i = 0; i < t.length; i++) v[i] = t[i][k];
        return v;
    }

    /**
     * G = Σ_J [C^L_J - γ_L]+ (eq 6) from the sampled chunk values. The probe records G from the state before
     * the sample's step; the two agree on every Fig 3 sample, and could differ by one sample if a chunk
     * crossed 0.2 inside that step.
     */
    static double g(double[] row) {
        double s = 0;
        for (int j = 0; j < 7; j++) s += Math.max(row[25 + j] - 0.2, 0);
        return s;
    }

    /** First interpolated crossing of d from <= 0 to > 0 at or after sample {@code from}. */
    static Double cross(double[] d, int from) {
        for (int t = Math.max(1, from); t < d.length; t++) {
            if (d[t - 1] <= 0 && d[t] > 0) return t - 1 + (-d[t - 1]) / (d[t] - d[t - 1]);
        }
        return null;
    }

    static int argmax(double[] row) {
        int b = 25;
        for (int j = 26; j < 32; j++) if (row[j] > row[b]) b = j;
        return b - 25;
    }

    /** The quantity named in expected.tsv / probe_events.tsv, computed on a Fig 3 trace; null when it does not occur. */
    static Double quantity(double[][] t, String q, String item) {
        return quantity(t, "3", q, item);
    }

    /**
     * The quantity on a trace of figure {@code fig}. The list chunk that should win is chunk 6 (index 5), and
     * chunk 7 (index 6) in Fig 7.
     */
    static Double quantity(double[][] t, String fig, String q, String item) {
        Map<String, Double> ev = CartwordProbeTest.events(t, fig);
        int win = "7".equals(fig) ? 6 : 5;
        double[] d = new double[t.length];
        for (int i = 0; i < t.length; i++) d[i] = i >= 20 ? t[i][25 + win] - t[i][25] : -1;
        Double oc = cross(d, 1);
        if (q.matches("[XY]_at_\\d+")) { // item "45" (Fig 6) or "23" (Fig 7): the coincident noise-only pair, read as its first item
            return t[Integer.parseInt(q.substring(5))][col(q.substring(0, 1), Integer.parseInt(item.substring(0, 1)))];
        }
        switch (q) {
            case "percept_onset_ms": return ev.get("percept_on_" + item);
            case "percept_offset_ms": return ev.get("percept_off_" + item);
            case "percept_peak": {
                double m = CartwordProbeTest.peaks(t).get("percept_peak_" + item);
                return m > 0 ? m : null;
            }
            case "F_cross_0.6_ms": return ev.get("F_cross_0.6_" + item);
            case "chunk_overtake_ms": return oc;
            case "s1_reovertakes_ms": {
                int from = (int) Math.floor((oc == null ? 0 : oc) + 5) + 1;
                double[] r = new double[t.length];
                for (int i = 0; i < t.length; i++) r[i] = i >= from ? t[i][25] - t[i][25 + win] : -1;
                return cross(r, from + 1);
            }
            case "chunk_not_largest_after_overtake": {
                int n = 0;
                for (int i = 0; i < t.length; i++) if (i > (oc == null ? 0 : oc) + 1 && argmax(t[i]) != win) n++;
                return (double) n;
            }
            case "s1_peak": {
                double m = -9;
                for (int i = 0; i < 150; i++) m = Math.max(m, t[i][25]);
                return m;
            }
            case "chunk_peak": {
                double m = -9;
                for (double[] row : t) m = Math.max(m, row[25 + win]);
                return m;
            }
            case "chunk_peak_ms": {
                int k = 0;
                for (int i = 1; i < t.length; i++) if (t[i][25 + win] > t[k][25 + win]) k = i;
                return (double) k;
            }
            case "chunk_at_105": return t[105][25 + win];
            case "chunk_at_300": return t[300][25 + win];
            case "chunk_at_600": return t[600][25 + win];
            case "F_at_50": return t[50][col("F", Integer.parseInt(item))];
            case "E_at_50": return t[50][col("E", Integer.parseInt(item))];
            case "G_open_ms": {
                for (int i = 0; i < t.length; i++) if (g(t[i]) > 0) return (double) i;
                return null;
            }
            case "G_closes_after_open": {
                Double open = quantity(t, fig, "G_open_ms", "G");
                if (open == null) return -1.0;
                int n = 0;
                for (int i = open.intValue(); i < t.length; i++) if (g(t[i]) == 0) n++;
                return (double) n;
            }
            case "never_driven_max_abs": {
                int i = Integer.parseInt(item);
                double m = 0;
                for (double[] row : t) {
                    m = Math.max(m, Math.max(Math.abs(row[col("F", i)]), Math.max(Math.abs(row[col("Y", i)]),
                                                                                  Math.abs(row[col("X", i)]))));
                }
                return m;
            }
            default: throw new IllegalArgumentException("unknown quantity " + q);
        }
    }

    static boolean isTime(String q) {
        return q.endsWith("_ms");
    }

    /** The digitized target of one expected.tsv row. */
    static double target(String gate, String q, String item) throws IOException {
        for (String[] r : rows("expected.tsv")) {
            if (r[0].equals(gate) && r[2].equals(q) && r[3].equals(item)) return Double.parseDouble(r[4]);
        }
        throw new IllegalArgumentException("no expected.tsv row " + gate + " " + q + " " + item);
    }

    static List<String[]> rows(String file) throws IOException {
        List<String> lines = Files.readAllLines(PROBE.resolve(file));
        List<String[]> out = new ArrayList<>();
        for (int r = 1; r < lines.size(); r++) out.add(lines.get(r).split("\t", -1));
        return out;
    }

    // ------------------------------------------------------------------ structural gates

    /** G3.1: items 1, 2, 3 cross gamma_I in that order, once each; items 4 and 5 never. */
    @Test
    void g31PerceptsInOrderOnceEach() {
        double prev = -1;
        for (int i = 1; i <= 5; i++) {
            double[] p = series(tr, col("CI", i));
            int ups = 0;
            for (int t = 1; t < p.length; t++) if (p[t - 1] <= 0.5 && p[t] > 0.5) ups++;
            if (i <= 3) {
                assertEquals(1, ups, "item " + i + " crosses gamma_I once");
                double on = quantity(tr, "percept_onset_ms", "" + i);
                assertTrue(on > prev, "item " + i + " after item " + (i - 1));
                prev = on;
            } else {
                assertEquals(0, ups, "item " + i + " never perceived");
            }
        }
    }

    /**
     * G3.2: chunk 6 overtakes singleton 1 at the digitized 94 ms ± 10 (90 ± 10 read by eye), is the largest
     * chunk from then to 600 ms, and is positive at 300 and 600 ms.
     */
    @Test
    void g32ChunkSixOvertakesAndStaysLargest() throws IOException {
        Double oc = quantity(tr, "chunk_overtake_ms", "c6>s1");
        assertNotNull(oc, "chunk 6 overtakes singleton 1");
        assertEquals(target("G3.2", "chunk_overtake_ms", "c6>s1"), oc, GATE_MS, "overtake time");
        assertNull(quantity(tr, "s1_reovertakes_ms", "s1>c6"), "singleton 1 never leads again");
        assertEquals(0.0, quantity(tr, "chunk_not_largest_after_overtake", "c6"), "no other chunk leads after");
        assertTrue(tr[300][30] > 0 && tr[600][30] > 0, "chunk 6 positive at 300 and 600 ms");
    }

    /**
     * The time G first opens, to better than the 1 ms grid: the first sample at which some chunk is above gamma_L
     * (eq 6), moved back to where that chunk's line between the two samples crosses 0.2.
     */
    static double gOpenInterpolated(double[][] t) {
        int open = quantity(t, "G_open_ms", "G").intValue();
        double best = open;
        for (int j = 0; j < 7; j++) {
            double a = t[open - 1][25 + j], b = t[open][25 + j];
            if (b > 0.2 && a <= 0.2) best = Math.min(best, open - 1 + (0.2 - a) / (b - a));
        }
        return best;
    }

    /**
     * G4 (Fig 4, the same run): G opens before 50 ms and stays open to 600 ms. The sampled first-open time is
     * 50 ms (the first 1 ms sample with a chunk above gamma_L), so "before 50" is read on the interpolated
     * crossing: chunk 1 crosses 0.2 between the 49 and 50 ms samples, against the digitized step at 49.6 ms.
     */
    @Test
    void g4GateOpensEarlyAndStaysOpen() {
        Double open = quantity(tr, "G_open_ms", "G");
        assertNotNull(open, "G opens");
        assertTrue(gOpenInterpolated(tr) < 50, "G opens before 50 ms: " + gOpenInterpolated(tr));
        assertEquals(0.0, quantity(tr, "G_closes_after_open", "G"), "G stays open to 600 ms");
    }

    // ------------------------------------------------------------------ quantitative gates and characterization

    /** One test per Fig 3 / Fig 4 row of expected.tsv, every row asserted: its predicted verdict must be pass. */
    @TestFactory
    List<DynamicTest> quantitativeGates() throws IOException {
        List<DynamicTest> tests = new ArrayList<>();
        for (String[] r : rows("expected.tsv")) {
            if (!r[1].equals("3") && !r[0].startsWith("G4")) continue;
            String gate = r[0], q = r[2], item = r[3], verdict = r[10];
            double target = Double.parseDouble(r[4]), tol = Double.parseDouble(r[6]);
            String name = gate + " " + q + " " + item;
            tests.add(DynamicTest.dynamicTest(name, () -> {
                assertEquals("pass", verdict, name + ": expected.tsv predicts " + verdict);
                Double v = quantity(tr, q, item);
                assertNotNull(v, name + " occurs");
                assertEquals(target, v, tol, String.format("%s: production %s, target %.4f, tolerance %.4f", name, v, target, tol));
            }));
        }
        assertEquals(25, tests.size(), "Fig 3 and Fig 4 rows of expected.tsv");
        return tests;
    }

    /**
     * The digitized quantities of the given figures that expected.tsv does not list (out/ungated.tsv, written by
     * make_ungated.py), each gated at the replication tolerance (±10 ms, ±0.02) and pinned to the probe's value
     * within the Phase 2 bounds. {@code count} rows are expected, so a dropped row shows.
     */
    static List<DynamicTest> ungatedGates(java.util.function.Function<String, double[][]> trace, int count,
                                          String... figs) throws IOException {
        List<DynamicTest> tests = new ArrayList<>();
        List<String> wanted = List.of(figs);
        for (String[] r : rows("out/ungated.tsv")) {
            if (!wanted.contains(r[0])) continue;
            String fig = r[0], q = r[1], item = r[2];
            double digitized = Double.parseDouble(r[3]), probe = Double.parseDouble(r[5]);
            tests.add(DynamicTest.dynamicTest("Fig " + fig + " " + q + " " + item, () -> {
                Double v = quantity(trace.apply(fig), fig, q, item);
                assertNotNull(v, q + " " + item);
                assertEquals("pass", r[7], "Fig " + fig + " " + q + " " + item + ": ungated.tsv predicts " + r[7]);
                double bound = q.equals("chunk_peak_ms") ? 1 : isTime(q) ? EVENT_BOUND_MS : VALUE_BOUND;
                assertEquals(probe, v, bound + 5e-5, "Fig " + fig + " " + q + " " + item + " against the probe");
                assertEquals(digitized, v, isTime(q) ? GATE_MS : GATE_VALUE,
                             "Fig " + fig + " " + q + " " + item + " against the digitized value");
            }));
        }
        assertEquals(count, tests.size(), "rows of ungated.tsv for Fig " + String.join(", ", figs));
        return tests;
    }

    /** Fig 3's digitized quantities outside expected.tsv: chunk 6 at 300 ms and its peak, X and Y at 600 ms. */
    @TestFactory
    List<DynamicTest> ungatedDigitizedQuantities() throws IOException {
        return ungatedGates(f -> tr, 9, "3");
    }

    /** Every Fig 3 quantity the probe reports, pinned to the probe within the Phase 2 bounds. */
    @TestFactory
    List<DynamicTest> characterization() throws IOException {
        List<DynamicTest> tests = new ArrayList<>();
        for (String[] r : rows("out/probe_events.tsv")) {
            if (!r[0].equals("3")) continue;
            String q = r[1], item = r[2];
            Double probe = r[3].isEmpty() ? null : Double.parseDouble(r[3]);
            tests.add(DynamicTest.dynamicTest(q + " " + item, () -> {
                Double v = quantity(tr, q, item);
                if (probe == null) {
                    assertNull(v, q + " " + item + " does not occur in the probe");
                    return;
                }
                assertNotNull(v, q + " " + item + " occurs in the probe");
                double bound = isTime(q) ? EVENT_BOUND_MS : q.startsWith("chunk_not") || q.startsWith("G_closes")
                                                               ? 0 : VALUE_BOUND;
                assertEquals(probe, v, bound + 5e-5, q + " " + item); // + half the probe's 4-decimal rounding
            }));
        }
        return tests;
    }

    /**
     * G3.2p's time half. expected.tsv has no digitized peak time, so the gate is against the by-eye 75 ms with
     * the ±10 ms tolerance: production peaks at 77 ms, error +2. Characterization: the probe's 77 ms within one
     * sample.
     */
    @Test
    void singletonOnePeakTime() {
        int k = 0;
        for (int i = 1; i < 150; i++) if (tr[i][25] > tr[k][25]) k = i;
        assertEquals(75, k, GATE_MS, "G3.2p singleton 1 peak time against 75 ms read by eye");
        assertEquals(77, k, 1, "singleton 1 peak time against the probe");
    }

    // ------------------------------------------------------------------ readings

    static double[][] recordWith(UpperParams up, CartwordProtocol p) {
        CartwordCircuit c = new CartwordCircuit(1, LowerParams.published(), up, GateParams.published());
        return CartwordProbeTest.record(CartwordProbeTest.of(c), p);
    }

    /** {@code u} with OR-6 (rectified chunk signals) and OR-7 (masking sum includes K = J) set as given. */
    static UpperParams flip(UpperParams u, boolean rectify, boolean includeSelf) {
        return new UpperParams(u.decay(), u.ceiling(), u.e(), u.driveIY(), u.d(), u.eta(), u.surroundX(), u.gammaL(),
                               u.buGain(), u.chunkFloor(), u.chunkTimeScale(), u.f2Half2(), u.gHalf2(),
                               u.diagonalWeight(), u.hillExponent(), rectify, includeSelf, u.chunkSelfGateOutside(),
                               u.chunkGateThresholded());
    }

    static CartwordProtocol printedFig3() {
        return CartwordProtocol.fig3().withAmplitude(CartwordProtocol.PRINTED_AMPLITUDE);
    }

    /**
     * The printed readings stay selectable: {@link UpperParams#printed()} with {@link CartwordProtocol#PRINTED_AMPLITUDE}
     * runs Fig 3 as the printed probe does (out/printed), and differs from reading A: chunk 6 overtakes singleton 1 at
     * 94.4 ms at A and at 86.0 ms printed, item 1's percept starts at 137.1 ms at A and at 113.1 ms printed.
     */
    @Test
    void printedReadingsAreSelectable() throws IOException {
        double[][] printed = recordWith(UpperParams.printed(), printedFig3());
        double[][] probe = CartwordProbeTest.probe(CartwordProbeTest.PRINTED_OUT, "3", false);
        for (String[] r : rows("out/printed/probe_events.tsv")) {
            if (!r[0].equals("3") || r[3].isEmpty() || r[1].equals("never_driven_max_abs")) continue;
            Double v = quantity(printed, r[1], r[2]);
            assertNotNull(v, r[1] + " " + r[2]);
            double bound = isTime(r[1]) ? EVENT_BOUND_MS : r[1].startsWith("chunk_not") || r[1].startsWith("G_closes")
                                                              ? 0 : VALUE_BOUND;
            assertEquals(Double.parseDouble(r[3]), v, bound + 5e-5, "printed " + r[1] + " " + r[2]);
        }
        assertEquals(probe[300][25], printed[300][25], VALUE_BOUND, "printed C^L_1 at 300 ms");
        assertNotEquals((double) quantity(tr, "chunk_overtake_ms", "c6>s1"),
                        (double) quantity(printed, "chunk_overtake_ms", "c6>s1"), 1.0,
                        "the printed readings are not reading A");
        assertNotEquals((double) quantity(tr, "percept_onset_ms", "1"),
                        (double) quantity(printed, "percept_onset_ms", "1"), 10.0,
                        "the printed readings are not reading A");
    }

    /** The recorded failure of OR-6 and OR-7 alike at the printed readings: item 1 over 118-383 ms, item 2 only 188-206 ms, item 3 never, no F over 0.6. */
    static void assertPrintedFailure(double[][] t, String reading) {
        assertEquals(118, quantity(t, "percept_onset_ms", "1"), 1, reading + ": item 1 onset");
        assertEquals(383, quantity(t, "percept_offset_ms", "1"), 1, reading + ": item 1 offset");
        assertEquals(188, quantity(t, "percept_onset_ms", "2"), 1, reading + ": item 2 onset");
        assertEquals(206, quantity(t, "percept_offset_ms", "2"), 1, reading + ": item 2 offset");
        assertTrue(quantity(t, "percept_peak", "2") < 0.01, reading + ": item 2 peak about 0.002");
        assertNull(quantity(t, "percept_onset_ms", "3"), reading + ": item 3 never perceived");
        for (int i = 1; i <= 5; i++) assertNull(quantity(t, "F_cross_0.6_ms", "" + i), reading + ": no F crosses 0.6");
    }

    /** OR-7 flipped alone, from the printed readings: the masking sum includes K = J. */
    @Test
    void selfIncludedMaskingReproducesItsFailureAtThePrintedReadings() {
        assertPrintedFailure(recordWith(flip(UpperParams.printed(), true, true), printedFig3()), "self-included masking");
    }

    /** OR-6 flipped alone, from the printed readings: g and f2 act on unrectified chunk activity (even functions). */
    @Test
    void evenChunkSignalsReproduceTheirFailureAtThePrintedReadings() {
        double[][] t = recordWith(flip(UpperParams.printed(), false, false), printedFig3());
        assertPrintedFailure(t, "even chunk signals");
        assertEquals(44, quantity(t, "G_open_ms", "G"), 1, "even chunk signals: G still opens");
    }

    /** OR-6 or OR-7 flipped alone from reading A: no item is perceived and no F reaches 0.6. */
    @Test
    void flippedChunkReadingsPerceiveNothing() {
        for (boolean[] f : new boolean[][] {{true, true}, {false, false}}) {
            double[][] t = recordWith(flip(UpperParams.readingA(), f[0], f[1]), CartwordProbeTest.protocol("3"));
            String reading = f[0] ? "self-included masking" : "even chunk signals";
            for (int i = 1; i <= 5; i++) {
                assertNull(quantity(t, "percept_onset_ms", "" + i), reading + ": item " + i + " never perceived");
                assertNull(quantity(t, "F_cross_0.6_ms", "" + i), reading + ": no F crosses 0.6");
            }
        }
    }

    /** OR-1 flipped alone, from the printed readings: 1 ms per unit, every percept over by 128 ms. */
    @Test
    void oneMsPerUnitEndsEveryPerceptEarlyAtThePrintedReadings() {
        CartwordProtocol p = printedFig3();
        double[][] t = recordWith(UpperParams.printed(), new CartwordProtocol(p.segments(), p.amplitude(), 1f, p.dt()));
        assertEquals(128, lastPerceptOffset(t), 1, "1 ms per unit: every percept over by 128 ms");
    }

    /** OR-1 flipped alone from reading A: every percept over by 129 ms (against 381.8 ms at 10 ms per unit). */
    @Test
    void oneMsPerUnitEndsEveryPerceptEarly() {
        CartwordProtocol p = CartwordProbeTest.protocol("3");
        double[][] t = recordWith(UpperParams.readingA(), new CartwordProtocol(p.segments(), p.amplitude(), 1f, p.dt()));
        assertEquals(129, lastPerceptOffset(t), 1, "1 ms per unit: every percept over by 129 ms");
    }

    static double lastPerceptOffset(double[][] t) {
        double last = 0;
        for (int i = 1; i <= 3; i++) {
            assertNotNull(quantity(t, "percept_onset_ms", "" + i), "1 ms per unit: item " + i + " perceived");
            Double off = quantity(t, "percept_offset_ms", "" + i);
            assertNotNull(off, "1 ms per unit: item " + i + " percept ends");
            last = Math.max(last, off);
        }
        return last;
    }

    // ------------------------------------------------------------------ stability

    /**
     * dt against dt/2 by the three measures (Stepping scheme and stability), within a tenth of each gate
     * tolerance: event times within 1 ms; peaks within 0.002; values within 0.002 at samples at least 2 ms from
     * any event, plus the local slope times one step (0.025 ms). At 0.0025 units the largest event shift is 0.037
     * ms, so the measured-shift slope allowance used at the earlier step 0.005 (and still on Figs 5-7) is not
     * needed here.
     */
    @Test
    void halfStepAgreesWithinATenthOfTheGates() {
        CartwordProtocol p = CartwordProbeTest.protocol("3");
        double[][] half = recordHalfStep(new CartwordProtocol(p.segments(), p.amplitude(), p.msPerUnit(), p.dt() / 2));
        double shift = CartwordFigs567Test.largestEventShift("3", tr, half);
        assertTrue(shift < GATE_MS / 10, "Fig 3: largest dt/2 event shift " + shift + " ms");
        CartwordProbeTest.compare("3", " (dt/2)", half, tr, GATE_MS / 10, GATE_VALUE / 10, GATE_VALUE / 10,
                                  1.0 / p.stepsPerMs(), 2);
    }

    /** The dt-halving test on every gate quantity (Stepping scheme and stability): within a tenth of each tolerance. */
    @Test
    void everyGateQuantityAgreesAtHalfStep() throws IOException {
        CartwordProtocol p = CartwordProbeTest.protocol("3");
        double[][] half = recordHalfStep(new CartwordProtocol(p.segments(), p.amplitude(), p.msPerUnit(), p.dt() / 2));
        int n = 0;
        for (String[] r : rows("expected.tsv")) {
            if (!r[1].equals("3") && !r[0].startsWith("G4")) continue;
            Double a = quantity(tr, r[2], r[3]), b = quantity(half, r[2], r[3]);
            assertNotNull(a, r[0] + " " + r[2] + " " + r[3]);
            assertNotNull(b, r[0] + " " + r[2] + " " + r[3] + " at dt/2");
            assertEquals(a, b, Double.parseDouble(r[6]) / 10, r[0] + " " + r[2] + " " + r[3] + " at dt/2");
            n++;
        }
        assertEquals(25, n);
    }

    /** The self-rate guard behind every run here is the surefire property; a lost property would remove it silently. */
    @Test
    void rateCheckIsOn() {
        assertTrue(Boolean.getBoolean("lamina.cortical.rateCheck"), "-Dlamina.cortical.rateCheck=true (pom surefire)");
    }

    /**
     * {@link CartwordProbeTest#record} at a halved step, sampled at the same model time as the full-step trace:
     * the full-step sample at t ms follows 40 t + 1 steps (t + 0.025 ms), so this one follows 80 t + 2.
     */
    static double[][] recordHalfStep(CartwordProtocol p) {
        CartwordCircuit c = CartwordRuns.readingA(1);
        int per = p.stepsPerMs();
        double[][] out = new double[601][COLS];
        float[] s = new float[CartwordCircuit.MEMBER_STATE];
        for (long step = 0; step <= 600L * per + 1; step++) {
            p.write(p.ms(step), c.input(), 0, 1);
            c.step(p.dt());
            if (step % per == 1) {
                c.read(0, s);
                int t = (int) (step / per);
                for (int k = 0; k < 15; k++) out[t][k] = s[k];
                for (int k = 0; k < 10; k++) out[t][15 + k] = s[CartwordCircuit.LOWER_STATE + k];
                for (int j = 0; j < 7; j++) out[t][25 + j] = s[CartwordCircuit.LOWER_STATE + CartwordCircuit.CL + j];
            }
        }
        return out;
    }
}
