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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.abort;

/**
 * RDR-093 Phase 3: the closed loop on Fig 3's protocol ("1-2-3"), and Fig 4, which replots the same run with
 * its feedback signals. Production FP32 at the selected readings (10 ms per unit, rectified chunk signals,
 * masking over K != J), sampled on the probe's 1 ms grid ({@link CartwordProbeTest#record}).
 *
 * <p>Structural gates G3.1, G3.2 and G4 are plain tests. Each quantitative gate is one row of
 * docs/cartword/probe/expected.tsv (digitized target, replication tolerance ±10 ms or ±0.02): a row whose
 * predicted verdict is pass is asserted; a row predicted to fail is aborted (reported skipped) with its measured
 * value (OR-17: recorded, not tuned). Every quantity also has a characterization test, always enabled, that
 * pins production to the committed probe (docs/cartword/probe/out/probe_events.tsv) within the Phase 2
 * bounds: 0.5 ms for event times, 1e-3 for values. Reading tests flip one excluded reading at a time and
 * reproduce its recorded failure. The stability test compares dt with dt/2.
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
            case "X_at_300": return t[300][col("X", Integer.parseInt(item))];
            case "X_at_600": return t[600][col("X", Integer.parseInt(item))];
            case "Y_at_300": return t[300][col("Y", Integer.parseInt(item))];
            case "Y_at_600": return t[600][col("Y", Integer.parseInt(item))];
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

    /** G4 (Fig 4, the same run): G opens before 50 ms and stays open to 600 ms. */
    @Test
    void g4GateOpensEarlyAndStaysOpen() {
        Double open = quantity(tr, "G_open_ms", "G");
        assertNotNull(open, "G opens");
        assertTrue(open < 50, "G opens before 50 ms: " + open);
        assertEquals(0.0, quantity(tr, "G_closes_after_open", "G"), "G stays open to 600 ms");
    }

    // ------------------------------------------------------------------ quantitative gates and characterization

    /** One test per Fig 3 / Fig 4 row of expected.tsv; predicted misses are aborted (reported skipped) with the measured value. */
    @TestFactory
    List<DynamicTest> quantitativeGates() throws IOException {
        List<DynamicTest> tests = new ArrayList<>();
        for (String[] r : rows("expected.tsv")) {
            if (!r[1].equals("3") && !r[0].startsWith("G4")) continue;
            String gate = r[0], q = r[2], item = r[3], verdict = r[10];
            double target = Double.parseDouble(r[4]), tol = Double.parseDouble(r[6]);
            String name = gate + " " + q + " " + item;
            tests.add(DynamicTest.dynamicTest(name, () -> {
                Double v = quantity(tr, q, item);
                String measured = String.format("%s: production %s, target %.4f, tolerance %.4f", name, v, target, tol);
                if (verdict.equals("fail")) {
                    // a predicted miss that comes within tolerance is a changed verdict: fail, so expected.tsv is revisited
                    assertTrue(v == null || Math.abs(v - target) > tol, "predicted miss now passes, " + measured);
                    abort("predicted miss, recorded not tuned (OR-17): " + measured);
                }
                assertNotNull(v, gate + " " + q + " " + item + " occurs");
                assertEquals(target, v, tol, gate + " " + q + " " + item + ": " + measured);
            }));
        }
        assertEquals(25, tests.size(), "Fig 3 and Fig 4 rows of expected.tsv");
        assertEquals(10, rows("expected.tsv").stream()
                                             .filter(r -> (r[1].equals("3") || r[0].startsWith("G4")) && r[10].equals("fail"))
                                             .count(), "predicted misses");
        return tests;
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
     * the ±10 ms tolerance: production peaks at 66 ms, error -9, a pass at the boundary the RDR's table marks
     * B. Characterization: the probe's 66 ms within one sample.
     */
    @Test
    void singletonOnePeakTime() {
        int k = 0;
        for (int i = 1; i < 150; i++) if (tr[i][25] > tr[k][25]) k = i;
        assertEquals(75, k, GATE_MS, "G3.2p singleton 1 peak time against 75 ms read by eye");
        assertEquals(66, k, 1, "singleton 1 peak time against the probe");
    }

    // ------------------------------------------------------------------ readings

    static double[][] recordWith(UpperParams up, CartwordProtocol p) {
        CartwordCircuit c = new CartwordCircuit(1, LowerParams.published(), up, GateParams.published());
        return CartwordProbeTest.record(CartwordProbeTest.of(c), p);
    }

    static UpperParams flip(boolean rectify, boolean includeSelf) {
        UpperParams u = UpperParams.published();
        return new UpperParams(u.decay(), u.ceiling(), u.e(), u.driveIY(), u.d(), u.eta(), u.surroundX(), u.gammaL(),
                               u.buGain(), u.chunkFloor(), u.chunkTimeScale(), u.f2Half2(), u.gHalf2(),
                               u.diagonalWeight(), u.hillExponent(), rectify, includeSelf);
    }

    /** The recorded failure of OR-6 and OR-7 alike: item 1 over 118-383 ms, item 2 only 188-206 ms, item 3 never, no F over 0.6. */
    static void assertRecordedFailure(double[][] t, String reading) {
        assertEquals(118, quantity(t, "percept_onset_ms", "1"), 1, reading + ": item 1 onset");
        assertEquals(383, quantity(t, "percept_offset_ms", "1"), 1, reading + ": item 1 offset");
        assertEquals(188, quantity(t, "percept_onset_ms", "2"), 1, reading + ": item 2 onset");
        assertEquals(206, quantity(t, "percept_offset_ms", "2"), 1, reading + ": item 2 offset");
        assertTrue(quantity(t, "percept_peak", "2") < 0.01, reading + ": item 2 peak about 0.002");
        assertNull(quantity(t, "percept_onset_ms", "3"), reading + ": item 3 never perceived");
        for (int i = 1; i <= 5; i++) assertNull(quantity(t, "F_cross_0.6_ms", "" + i), reading + ": no F crosses 0.6");
    }

    /** OR-7 flipped alone: the masking sum includes K = J. */
    @Test
    void selfIncludedMaskingReproducesItsFailure() {
        assertRecordedFailure(recordWith(flip(true, true), CartwordProtocol.fig3()), "self-included masking");
    }

    /** OR-6 flipped alone: g and f2 act on unrectified chunk activity (even functions). */
    @Test
    void evenChunkSignalsReproduceTheirFailure() {
        double[][] t = recordWith(flip(false, false), CartwordProtocol.fig3());
        assertRecordedFailure(t, "even chunk signals");
        assertEquals(44, quantity(t, "G_open_ms", "G"), 1, "even chunk signals: G still opens");
    }

    /** OR-1 flipped alone: 1 ms per unit, every percept over by 128 ms. */
    @Test
    void oneMsPerUnitEndsEveryPerceptEarly() {
        CartwordProtocol p = CartwordProtocol.fig3();
        double[][] t = recordWith(UpperParams.published(),
                                  new CartwordProtocol(p.segments(), p.amplitude(), 1f, p.dt()));
        double last = 0;
        for (int i = 1; i <= 3; i++) {
            assertNotNull(quantity(t, "percept_onset_ms", "" + i), "1 ms per unit: item " + i + " perceived");
            Double off = quantity(t, "percept_offset_ms", "" + i);
            assertNotNull(off, "1 ms per unit: item " + i + " percept ends");
            last = Math.max(last, off);
        }
        assertEquals(128, last, 1, "1 ms per unit: every percept over by 128 ms");
    }

    // ------------------------------------------------------------------ stability

    /**
     * dt against dt/2 by the three measures (Stepping scheme and stability), within a tenth of each gate
     * tolerance: event times within 1 ms; peaks within 0.002; values within 0.002 at samples at least 2 ms from
     * any event, plus the local slope times one step (0.05 ms). The slope allowance was added after the strict
     * measure missed and accepted 2026-12-05 (RDR Phase 3 as built): strict, the worst value difference is 0.0053
     * on F3's rise at 242 ms (0.08 to 0.24 in 2 ms, 4.4 ms from its crossing), which a 0.05 ms shift accounts
     * for. Events move by at most 0.065 ms.
     */
    @Test
    void halfStepAgreesWithinATenthOfTheGates() {
        CartwordProtocol p = CartwordProtocol.fig3();
        double[][] half = recordHalfStep(new CartwordProtocol(p.segments(), p.amplitude(), p.msPerUnit(), p.dt() / 2));
        CartwordProbeTest.compare("3", " (dt/2)", half, tr, GATE_MS / 10, GATE_VALUE / 10, GATE_VALUE / 10,
                                  1.0 / p.stepsPerMs(), 2);
    }

    /** The dt-halving test on every gate quantity (Stepping scheme and stability): within a tenth of each tolerance. */
    @Test
    void everyGateQuantityAgreesAtHalfStep() throws IOException {
        CartwordProtocol p = CartwordProtocol.fig3();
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
     * the full-step sample at t ms follows 20 t + 1 steps (t + 0.05 ms), so this one follows 40 t + 2.
     */
    static double[][] recordHalfStep(CartwordProtocol p) {
        CartwordCircuit c = new CartwordCircuit(1);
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
