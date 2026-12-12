// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import com.hellblazer.lamina.cortical.cartword.CartwordCircuit;
import com.hellblazer.lamina.cortical.cartword.CartwordProtocol;
import com.hellblazer.lamina.trace.EventTimes;
import com.hellblazer.lamina.cortical.cartword.GateParams;
import com.hellblazer.lamina.cortical.cartword.LowerParams;
import com.hellblazer.lamina.cortical.cartword.UpperParams;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-093 Phase 2: FP32 production against the committed double-precision probe
 * (docs/cartword/probe/out), per figure, closed loop and with top-down cut. The cut run is Phase 2's
 * isolation: with the Y -> F gain at 0 the lower area runs alone (G has no effect on it) and the upper area
 * is driven by exactly the lower area's C^I. Bounds against the probe: event times within 0.5 ms (20 steps at dt 0.0025),
 * peaks within 1e-3, and every state value within 1e-3 at every ms, events included. The oracle comparison
 * holds the two FP32 implementations together: events within {@link #SUMMATION_ORDER_EVENT_MS}, and every value more than
 * {@link #EVENT_WINDOW_MS} ms from an event within {@link #SUMMATION_ORDER_TOL} plus the reference's local slope times
 * 0.025 ms (two summation orders round a threshold crossing differently and the steep f1 gain carries the
 * difference for a while; the chunk field's winner rise amplifies a rounding difference from 1e-10 at 100 ms to
 * 2e-4 at 145 ms, and raw differences reach 3.6e-4 near events). At reading A the worst value outside the event
 * windows is 4.4e-5 (Fig 7, F_5 at 334 ms, carried from the chunk 7 rise); the printed readings stayed under 1e-5.
 * Non-finite production values fail. Events are
 * extracted by the same code from both traces, on the probe's 1 ms grid: the state after the step with
 * 0-based index 40 t (that is, after 40 t + 1 steps) is the sample at t ms, as the probe records it.
 *
 * <p>The traces in {@code out/} are the probe at reading A (input amplitude 0.05, OR-8 self term
 * {@code |J| f2([C]+) Z^L}, OR-18 Z^L depleted by {@code [C - gamma_L]+}); {@code out/printed/} holds the
 * printed readings (amplitude 0.1, {@code |J| f2([C Z]+)}, Z^L depleted by C^L), which production selects
 * with {@link UpperParams#printed()} and {@link CartwordProtocol#PRINTED_AMPLITUDE}. Reading A is not the default
 * since 2026-12-12 (lamina-50b): {@link #circuit} and {@link #protocol} build it explicitly, with {@link UpperParams#readingA()}
 * and {@link CartwordProtocol#READING_A_AMPLITUDE}.
 */
class CartwordProbeTest {

    static final Path OUT = Path.of("docs/cartword/probe/out");
    static final Path PRINTED_OUT = OUT.resolve("printed");
    static final int COLS = 32; // F, E, C^I, Y, X (5 each), C^L (7)
    static final double EVENT_TOL_MS = 0.5, PEAK_TOL = 1e-3, POINT_TOL = 1e-3;
    static final int EVENT_WINDOW_MS = 5;
    /** Two FP32 runs that differ only in summation order (production against the oracle, relabeled Fig 7 against Fig 6), outside event windows. */
    static final double SUMMATION_ORDER_TOL = 1e-4;
    /**
     * Event times between two FP32 runs that differ in summation order: 0.05 ms, the step the bound was set at (0.005
     * units), not scaled down with the step. A rounding difference moves the slow last-percept offset (C^I - 0.5 near
     * 507 ms) by 0.027 ms at step 0.0025, more than one step (0.025 ms).
     */
    static final double SUMMATION_ORDER_EVENT_MS = 0.05;

    static CartwordProtocol protocol(String fig) {
        return switch (fig) {
            case "3" -> CartwordRuns.readingA(CartwordProtocol.fig3());
            case "5" -> CartwordRuns.readingA(CartwordProtocol.fig5());
            case "6" -> CartwordRuns.readingA(CartwordProtocol.fig6());
            default -> CartwordRuns.readingA(CartwordProtocol.fig7());
        };
    }

    static CartwordCircuit circuit(boolean cut) {
        LowerParams p = LowerParams.published();
        if (cut) {
            p = new LowerParams(p.decay(), p.ceiling(), p.b(), p.e(), p.gammaI(), p.gammaY(), p.gammaF(), 0f,
                                p.surroundF(), p.driveCI(), p.psi(), p.f1Half2(), p.f2Half2(), p.hillExponent());
        }
        return new CartwordCircuit(1, p, UpperParams.readingA(), GateParams.published());
    }

    /** The printed readings of OR-8 and OR-18 on the printed amplitude of OR-2. */
    static CartwordCircuit printedCircuit() {
        return new CartwordCircuit(1, LowerParams.published(), UpperParams.printed(), GateParams.published());
    }

    static CartwordProtocol printedProtocol(String fig) {
        return protocol(fig).withAmplitude(CartwordProtocol.PRINTED_AMPLITUDE);
    }

    interface Stepper {
        float[] input();
        void step(float dt);
        void read(float[] out);
    }

    static Stepper of(CartwordCircuit c) {
        return new Stepper() {
            public float[] input() { return c.input(); }
            public void step(float dt) { c.step(dt); }
            public void read(float[] out) { c.read(0, out); }
        };
    }

    static Stepper of(CartwordOracle o) {
        return new Stepper() {
            public float[] input() { return o.input(); }
            public void step(float dt) { o.step(dt); }
            public void read(float[] out) { o.read(0, out); }
        };
    }

    static double[][] record(String fig, boolean cut) {
        return record(of(circuit(cut)), protocol(fig));
    }

    static double[][] record(Stepper c, CartwordProtocol p) {
        int per = p.stepsPerMs();
        double[][] tr = new double[601][COLS];
        float[] s = new float[CartwordCircuit.MEMBER_STATE];
        for (long step = 0; step <= 600L * per; step++) {
            p.write(p.ms(step), c.input(), 0, 1);
            c.step(p.dt());
            if (step % per == 0) {
                c.read(s);
                int t = (int) (step / per);
                for (int k = 0; k < 15; k++) tr[t][k] = s[k];
                for (int k = 0; k < 10; k++) tr[t][15 + k] = s[CartwordCircuit.LOWER_STATE + k]; // Y, X
                for (int j = 0; j < 7; j++) tr[t][25 + j] = s[CartwordCircuit.LOWER_STATE + CartwordCircuit.CL + j];
            }
        }
        return tr;
    }

    static double[][] probe(String fig, boolean cut) throws IOException {
        return probe(OUT, fig, cut);
    }

    static double[][] probe(Path dir, String fig, boolean cut) throws IOException {
        List<String> lines = Files.readAllLines(dir.resolve("fig" + fig + (cut ? "_cut" : "") + "_trace.tsv"));
        double[][] tr = new double[601][COLS];
        for (int r = 1; r < lines.size(); r++) {
            String[] f = lines.get(r).split("\t");
            int t = Integer.parseInt(f[0]);
            for (int k = 0; k < COLS; k++) tr[t][k] = Double.parseDouble(f[1 + k]);
        }
        return tr;
    }

    /** Linear-interpolated first t >= from where d goes from <= 0 to > 0; null if it never does. */
    static Double up(double[] d, int from) {
        double t = EventTimes.rise(i -> d[i], from, d.length, 0, 1, 0);
        return Double.isNaN(t) ? null : t;
    }

    /** Linear-interpolated first t >= from where d goes from > 0 to <= 0; null if it never does. */
    static Double down(double[] d, int from) {
        double t = EventTimes.fall(i -> d[i], from, d.length, 0, 1, 0);
        return Double.isNaN(t) ? null : t;
    }

    static double[] col(double[][] tr, int k, double minus) {
        double[] v = new double[tr.length];
        for (int t = 0; t < tr.length; t++) v[t] = tr[t][k] - minus;
        return v;
    }

    /** Percept onsets and offsets ([C^I - 0.5]+), F crossing 0.6, G opening, list chunk overtaking s1. */
    static Map<String, Double> events(double[][] tr, String fig) {
        Map<String, Double> ev = new LinkedHashMap<>();
        for (int i = 0; i < 5; i++) {
            double[] p = col(tr, 10 + i, 0.5);
            Double on = up(p, 1);
            ev.put("percept_on_" + (i + 1), on);
            ev.put("percept_off_" + (i + 1), on == null ? null : down(p, (int) Math.ceil(on)));
            ev.put("F_cross_0.6_" + (i + 1), up(col(tr, i, 0.6), 1));
        }
        double[] g = new double[tr.length];
        for (int t = 0; t < tr.length; t++) for (int j = 0; j < 7; j++) g[t] += Math.max(tr[t][25 + j] - 0.2, 0);
        Double gOpen = null;
        for (int t = 0; t < g.length && gOpen == null; t++) if (g[t] > 0) gOpen = (double) t;
        ev.put("G_open", gOpen);
        int win = "7".equals(fig) ? 6 : 5;
        double[] d = new double[tr.length];
        for (int t = 0; t < tr.length; t++) d[t] = tr[t][25 + win] - tr[t][25];
        ev.put("overtake_c" + (win + 1), up(d, 21));
        return ev;
    }

    static Map<String, Double> peaks(double[][] tr) {
        Map<String, Double> pk = new LinkedHashMap<>();
        for (int i = 0; i < 5; i++) {
            double m = 0;
            for (double[] row : tr) m = Math.max(m, row[10 + i] - 0.5);
            pk.put("percept_peak_" + (i + 1), m);
        }
        for (int j = 0; j < 7; j++) {
            double m = -9;
            for (double[] row : tr) m = Math.max(m, row[25 + j]);
            pk.put("CL_peak_" + (j + 1), m);
        }
        return pk;
    }

    static final String[] NAMES = new String[COLS];

    static {
        String[] v = {"F", "E", "CI", "Y", "X"};
        for (int k = 0; k < 25; k++) NAMES[k] = v[k / 5] + (k % 5 + 1);
        for (int j = 0; j < 7; j++) NAMES[25 + j] = "CL" + (j + 1);
    }

    @ParameterizedTest(name = "Fig {0}, cut={1}")
    @CsvSource({"3,true", "5,true", "6,true", "7,true", "3,false", "5,false", "6,false", "7,false"})
    void productionMatchesTheProbe(String fig, boolean cut) throws IOException {
        compare(fig, cut ? " (top-down cut)" : "", record(fig, cut), probe(fig, cut), EVENT_TOL_MS, PEAK_TOL, POINT_TOL,
                0, -1);
    }

    /** The printed readings, still selectable, reproduce the printed probe (the traces this port first matched). */
    @ParameterizedTest(name = "Fig {0}, printed readings")
    @CsvSource({"3", "5", "6", "7"})
    void printedReadingsReproduceThePrintedProbe(String fig) throws IOException {
        compare(fig, " (printed readings)", record(of(printedCircuit()), printedProtocol(fig)), probe(PRINTED_OUT, fig, false),
                EVENT_TOL_MS, PEAK_TOL, POINT_TOL, 0, -1);
    }

    /** The oracle's printed form against production's, as the default form is checked below. */
    @ParameterizedTest(name = "Fig {0}, printed readings")
    @CsvSource({"3", "6"})
    void oracleMatchesProductionAtThePrintedReadings(String fig) {
        CartwordProtocol p = printedProtocol(fig);
        compare(fig, " (printed readings, oracle)", record(of(printedCircuit()), p),
                record(of(new CartwordOracle(1, true)), p), SUMMATION_ORDER_EVENT_MS, 1e-5, 1e-5, 1.0 / p.stepsPerMs(),
                EVENT_WINDOW_MS);
    }

    /** Phase 2 step 2: the hand-fused oracle against production within {@link #SUMMATION_ORDER_EVENT_MS}, 1e-5 on peaks and {@link #SUMMATION_ORDER_TOL} on values (class doc). */
    @ParameterizedTest(name = "Fig {0}")
    @CsvSource({"3", "5", "6", "7"})
    void oracleMatchesProduction(String fig) {
        CartwordProtocol p = protocol(fig);
        compare(fig, " (oracle)", record(of(circuit(false)), p), record(of(new CartwordOracle(1)), p),
                SUMMATION_ORDER_EVENT_MS, 1e-5, SUMMATION_ORDER_TOL, 1.0 / p.stepsPerMs(), EVENT_WINDOW_MS);
    }

    /**
     * Events within {@code eventTol} ms, peaks within {@code peakTol}, and every value within {@code pointTol}
     * plus |local slope of the reference| x {@code timeTol} ms, skipping samples within {@code windowMs} of an
     * event (a negative window skips none).
     */
    static void compare(String fig, String label, double[][] java, double[][] py, double eventTol, double peakTol,
                        double pointTol, double timeTol, int windowMs) {
        List<String> fails = new ArrayList<>();
        for (int t = 0; t <= 600; t++) {
            for (int k = 0; k < COLS; k++) {
                if (!Double.isFinite(java[t][k])) {
                    fails.add(String.format("non-finite %s at %d ms", NAMES[k], t));
                }
            }
        }
        Map<String, Double> ej = events(java, fig), ep = events(py, fig);
        List<Double> eventTimes = new ArrayList<>();
        for (String k : ep.keySet()) {
            Double a = ej.get(k), b = ep.get(k);
            if (a == null && b == null) continue;
            if (a == null || b == null) {
                fails.add(k + ": production " + a + " probe " + b);
                continue;
            }
            eventTimes.add(a);
            eventTimes.add(b);
            if (!(Math.abs(a - b) <= eventTol)) fails.add(String.format("%s: production %.3f probe %.3f ms", k, a, b));
        }
        Map<String, Double> pj = peaks(java), pp = peaks(py);
        for (String k : pp.keySet()) {
            if (!(Math.abs(pj.get(k) - pp.get(k)) <= peakTol)) {
                fails.add(String.format("%s: production %.5f probe %.5f", k, pj.get(k), pp.get(k)));
            }
        }
        double worst = 0;
        String where = "";
        for (int t = 0; t <= 600; t++) {
            final int tt = t;
            if (eventTimes.stream().anyMatch(e -> Math.abs(e - tt) <= windowMs)) continue;
            for (int k = 0; k < COLS; k++) {
                // within pointTol in value plus the reference's change over timeTol: |diff| - |slope| timeTol
                double slope = Math.abs(py[Math.min(t + 1, 600)][k] - py[Math.max(t - 1, 0)][k])
                               / (Math.min(t + 1, 600) - Math.max(t - 1, 0));
                double d = Math.abs(java[t][k] - py[t][k]) - slope * timeTol;
                if (Double.isNaN(d) || d > worst) { // a NaN sticks: no later d compares above it
                    worst = d;
                    where = NAMES[k] + " at " + t + " ms";
                }
            }
        }
        if (!(worst <= pointTol)) fails.add(String.format("pointwise: %.3g at %s", worst, where));
        assertTrue(fails.isEmpty(), "Fig " + fig + label + ", worst pointwise "
                                    + String.format("%.3g at %s", worst, where) + ":\n  " + String.join("\n  ", fails));
    }
}
