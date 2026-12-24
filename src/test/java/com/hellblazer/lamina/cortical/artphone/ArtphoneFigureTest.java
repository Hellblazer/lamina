// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.artphone;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * RDR-108 Phase 2 (Steps 3 to 6): the figures of Grossberg, Boardman and Cohen (1997, Journal of Experimental
 * Psychology: Human Perception and Performance 23, 481-503) on the production {@link ArtphoneCircuit} at dt = 0.005
 * units and a fixed gain. One model time unit is 10 ms (OR-1). Every target and tolerance was declared in RDR-108; a
 * miss is reported as a miss and none is widened here.
 *
 * <p>These rows are confirmations of the production circuit and not blind tests: the integration's numbers (findings 4
 * and 5) were known before this class was written. The printed curves of Fig. 15 are not a target.
 *
 * <p>State k of a trace is the state after k steps, at time k dt. One set of landmark readers serves the production
 * run, the halved-step run and the Runge-Kutta reference.
 */
class ArtphoneFigureTest {

    /** Every run is this long; the latest landmark is the second peak of Fig. 12, near 270 ms. */
    private static final double HORIZON_MS = 600;
    private static final double END_OF_INPUT_MS = 30;
    /** The level of the two crossings of Fig. 10. */
    private static final double FIG10_LEVEL = 0.2;

    private static final double FIGURE_VALUE = 0.008, FIGURE_MS = 5;
    /** Step 3: the reference and the halved step. */
    private static final double STEP_VALUE = 0.005, STEP_MS = 2;
    /** The reference's step in model units, as in the RDR's spikes. */
    private static final double RK_DT = 0.01;

    // ---- traces

    /** The activities and gates of one run, each {@code [item][state]}. */
    private record Trace(double msPerStep, double[][] w, double[][] u, double[][] zjw, double[][] zju) {

        static Trace empty(int items, int steps, double msPerStep) {
            return new Trace(msPerStep, new double[items][steps + 1], new double[items][steps + 1],
                             new double[items][steps + 1], new double[items][steps + 1]);
        }

        double ms(double state) { return state * msPerStep; }

        int stateAt(double ms) { return Math.toIntExact(Math.round(ms / msPerStep)); }
    }

    private record Key(ArtphoneParams params, ArtphoneProtocol.Trial trial, int items) {
    }

    private static final Map<Key, Trace> RUNS = new ConcurrentHashMap<>();

    private static Trace production(ArtphoneParams p, ArtphoneProtocol.Trial trial, int items) {
        return RUNS.computeIfAbsent(new Key(p, trial, items), ArtphoneFigureTest::simulate);
    }

    private static Trace simulate(Key key) {
        ArtphoneParams p = key.params();
        int items = key.items(), steps = p.steps(HORIZON_MS);
        ArtphoneCircuit c = new ArtphoneCircuit(p, items, 1);
        ArtphoneProtocol protocol = new ArtphoneProtocol(p);
        ArtphoneProtocol.Window window = protocol.window();
        Trace t = Trace.empty(items, steps, ArtphoneParams.MS_PER_UNIT * (double) p.dt());
        record(c, t, 0);
        for (int k = 0; k < steps; k++) {
            protocol.drive(key.trial(), k, window, c.input(), items, 1, 0);
            c.step();
            record(c, t, k + 1);
        }
        return t;
    }

    private static void record(ArtphoneCircuit c, Trace t, int state) {
        for (int i = 0; i < c.items(); i++) {
            t.w()[i][state] = c.w(i, 0);
            t.u()[i][state] = c.u(i, 0);
            t.zjw()[i][state] = c.zjw(i, 0);
            t.zju()[i][state] = c.zju(i, 0);
        }
    }

    // ---- the reference: eqs 1 and 3 to 6, pp. 490-491, in float64 with a fourth-order Runge-Kutta step

    /** An input of the reference's own schedule: item {@code item} is on from {@code onMs} to {@code offMs}. */
    private record Input(int item, double onMs, double offMs) {
    }

    private static final List<Input> FIG10_INPUTS = List.of(new Input(0, 0, 30));
    private static final List<Input> FIG12_INPUTS = List.of(new Input(0, 0, 30), new Input(0, 230, 260));
    private static final List<Input> FIG13_INPUTS = List.of(new Input(0, 0, 30), new Input(1, 90, 120));

    /**
     * The Fig. 10 constants (p. 492) with kappa 100 (OR-4) at the fixed gain {@code g}, written here and not read from
     * the production record. The state is {@code [w][u][z_jw][z_ju]}, one of each per item.
     */
    private static Trace reference(double g, List<Input> inputs, int items) {
        double msPerStep = 10.0 * RK_DT; // OR-1, the reference's own copy of the time unit
        int steps = Math.toIntExact(Math.round(HORIZON_MS / msPerStep));
        Trace t = Trace.empty(items, steps, msPerStep);
        double[] x = new double[4 * items];
        for (int k = 2 * items; k < x.length; k++) {
            x[k] = 1;
        }
        record(x, t, 0);
        for (int k = 0; k < steps; k++) {
            double[] in = new double[items];
            for (Input input : inputs) {
                if (k >= Math.round(input.onMs() / msPerStep) && k < Math.round(input.offMs() / msPerStep)) {
                    in[input.item()] = 0.1;
                }
            }
            double[] k1 = rates(g, x, in);
            double[] k2 = rates(g, along(x, k1, RK_DT / 2), in);
            double[] k3 = rates(g, along(x, k2, RK_DT / 2), in);
            double[] k4 = rates(g, along(x, k3, RK_DT), in);
            for (int m = 0; m < x.length; m++) {
                x[m] += RK_DT / 6 * (k1[m] + 2 * k2[m] + 2 * k3[m] + k4[m]);
            }
            record(x, t, k + 1);
        }
        return t;
    }

    private static double[] rates(double g, double[] x, double[] in) {
        double alpha = 0.5, beta = 1, gamma = 0.1, delta = 0.28, zeta = 0.1, lambda = 0.1, mu = 2, kappa = 100;
        int n = in.length;
        double total = 0;
        for (double value : in) {
            total += value;
        }
        double[] f = new double[x.length];
        for (int j = 0; j < n; j++) {
            double w = x[j], u = x[n + j], zjw = x[2 * n + j], zju = x[3 * n + j];
            double wPlus = Math.max(w - gamma, 0);
            f[j] = g * ((beta - w) * (in[j] + u * zju) - w * (alpha + kappa * (total - in[j]))); // eq 1
            f[n + j] = g * ((beta - u) * wPlus * zjw - delta * u); // eq 3
            f[2 * n + j] = zeta * (1 - zjw) - (lambda * wPlus + mu * wPlus * wPlus) * zjw; // eqs 4 and 6
            f[3 * n + j] = zeta * (1 - zju) - (lambda * u + mu * u * u) * zju; // eqs 5 and 6
        }
        return f;
    }

    private static double[] along(double[] x, double[] f, double h) {
        double[] out = new double[x.length];
        for (int m = 0; m < x.length; m++) {
            out[m] = x[m] + h * f[m];
        }
        return out;
    }

    private static void record(double[] x, Trace t, int state) {
        int n = t.w().length;
        for (int i = 0; i < n; i++) {
            t.w()[i][state] = x[i];
            t.u()[i][state] = x[n + i];
            t.zjw()[i][state] = x[2 * n + i];
            t.zju()[i][state] = x[3 * n + i];
        }
    }

    // ---- landmarks

    /** A value and the time it is taken at; both NaN when the trace has no such landmark. */
    private record Mark(double value, double ms) {
        static final Mark NONE = new Mark(Double.NaN, Double.NaN);

        boolean found() { return !Double.isNaN(value) && !Double.isNaN(ms); }
    }

    /** The largest sample from state {@code from} on; NONE when it is the first or last sample looked at. */
    private static Mark maximum(Trace t, double[] x, int from) {
        int best = from;
        for (int k = from + 1; k < x.length; k++) {
            if (x[k] > x[best]) {
                best = k;
            }
        }
        return best == from || best == x.length - 1 ? Mark.NONE : new Mark(x[best], t.ms(best));
    }

    /** The smallest sample of the trace; NONE when it is the first or last sample. */
    private static Mark minimum(Trace t, double[] x) {
        int best = 0;
        for (int k = 1; k < x.length; k++) {
            if (x[k] < x[best]) {
                best = k;
            }
        }
        return best == 0 || best == x.length - 1 ? Mark.NONE : new Mark(x[best], t.ms(best));
    }

    /**
     * The local extrema after state {@code from}, maxima for {@code sign} 1 and minima for -1, by a change of sign of
     * the last non-zero difference, so a flat top counts once.
     */
    private static List<Mark> extrema(Trace t, double[] x, int from, int sign) {
        List<Mark> out = new ArrayList<>();
        int direction = 0, reached = from;
        for (int k = from + 1; k < x.length; k++) {
            double change = sign * (x[k] - x[k - 1]);
            if (change > 0) {
                direction = 1;
                reached = k;
            } else if (change < 0) {
                if (direction > 0) {
                    out.add(new Mark(x[reached], t.ms(reached)));
                }
                direction = -1;
            }
        }
        return out;
    }

    /** The first crossing of {@code level} after {@code fromMs}, upward or downward, interpolated between samples. */
    private static Mark crossing(Trace t, double[] x, double level, double fromMs, boolean upward) {
        if (Double.isNaN(fromMs)) {
            return Mark.NONE;
        }
        for (int k = Math.max(1, (int) Math.ceil(fromMs / t.msPerStep())); k < x.length; k++) {
            boolean crossed = upward ? x[k - 1] <= level && x[k] > level : x[k - 1] > level && x[k] <= level;
            if (crossed) {
                double share = (level - x[k - 1]) / (x[k] - x[k - 1]);
                return new Mark(level, t.ms(k - 1 + share));
            }
        }
        return Mark.NONE;
    }

    /** The rows of finding 4: what Fig. 10 p. 492 shows, and which of value and time each row scores. */
    private enum Row {
        W_END("w when the input ends", 0.162, END_OF_INPUT_MS, true, false),
        W_DIP("w dip", 0.137, 44, true, true),
        W_PEAK("w peak", 0.242, 133, true, true),
        U_PEAK("u peak", 0.276, 147, true, true),
        U_RISE("u rises through 0.2", FIG10_LEVEL, 104, false, true),
        U_FALL("u falls through 0.2", FIG10_LEVEL, 208, false, true),
        ZJW_MIN("z_jw minimum", 0.766, 177, true, true),
        ZJU_MIN("z_ju minimum", 0.434, 189, true, true);

        final String label;
        final Mark figure;
        final boolean value, time;

        Row(String label, double figureValue, double figureMs, boolean value, boolean time) {
            this.label = label;
            this.figure = new Mark(figureValue, figureMs);
            this.value = value;
            this.time = time;
        }
    }

    private static Map<Row, Mark> fig10Landmarks(Trace t) {
        Map<Row, Mark> marks = new EnumMap<>(Row.class);
        double[] w = t.w()[0], u = t.u()[0];
        int off = t.stateAt(END_OF_INPUT_MS);
        marks.put(Row.W_END, new Mark(w[off], t.ms(off)));
        List<Mark> dips = extrema(t, w, off, -1);
        Mark dip = dips.isEmpty() ? Mark.NONE : dips.get(0);
        marks.put(Row.W_DIP, dip);
        marks.put(Row.W_PEAK, dip.found() ? maximum(t, w, t.stateAt(dip.ms())) : Mark.NONE);
        marks.put(Row.U_PEAK, maximum(t, u, 0));
        Mark rise = crossing(t, u, FIG10_LEVEL, 0, true);
        marks.put(Row.U_RISE, rise);
        marks.put(Row.U_FALL, crossing(t, u, FIG10_LEVEL, rise.ms(), false));
        marks.put(Row.ZJW_MIN, minimum(t, t.zjw()[0]));
        marks.put(Row.ZJU_MIN, minimum(t, t.zju()[0]));
        return marks;
    }

    private static void assertNear(String what, Row row, Mark got, Mark want, double value, double ms) {
        assertTrue(got.found(), what + ": " + row.label + " not found in the run");
        assertTrue(want.found(), what + ": " + row.label + " not found in the target");
        String text = what + ": " + row.label + " is " + got.value() + " at " + got.ms() + " ms, target "
                      + want.value() + " at " + want.ms() + " ms";
        if (row.value) {
            assertTrue(Math.abs(got.value() - want.value()) <= value, text + " (value within " + value + ")");
        }
        if (row.time) {
            assertTrue(Math.abs(got.ms() - want.ms()) <= ms, text + " (time within " + ms + " ms)");
        }
    }

    // ---- the Fig. 10 run

    /** One 30 ms input to one item. */
    private static Trace fig10Run(ArtphoneParams p) {
        ArtphoneProtocol.Trial trial = new ArtphoneProtocol(p).single();
        assertEquals(List.of(new ArtphoneProtocol.Pulse(0, 0, p.steps(END_OF_INPUT_MS))), trial.pulses());
        return production(p, trial, 1);
    }

    // ---- Step 4 ----

    /** Fig. 10 p. 492 (eqs 1 and 3 to 6): every row of finding 4 against the figure. */
    @Test
    void figureTenLandmarks() {
        Map<Row, Mark> got = fig10Landmarks(fig10Run(ArtphoneParams.fig10()));
        List<Executable> checks = new ArrayList<>();
        for (Row row : Row.values()) {
            Mark mark = got.get(row);
            System.out.printf("ArtphoneFigureTest Fig. 10 %-22s simulated %.5f at %7.2f ms, figure %.3f at %3.0f ms%n",
                              row.label, mark.value(), mark.ms(), row.figure.value(), row.figure.ms());
            checks.add(() -> assertNear("Fig. 10", row, mark, row.figure, FIGURE_VALUE, FIGURE_MS));
        }
        assertAll(checks);
    }

    // ---- Step 3 ----

    /**
     * Eqs 1 and 3 to 6, the Fig. 10 run (OR-2): each landmark of finding 4 on the production circuit agrees with the
     * Runge-Kutta reference and with the production circuit at half the step.
     */
    @Test
    void figureTenAgreesWithTheReferenceAndTheHalvedStep() {
        ArtphoneParams p = ArtphoneParams.fig10();
        Map<Row, Mark> got = fig10Landmarks(fig10Run(p));
        Map<Row, Mark> half = fig10Landmarks(fig10Run(p.withDt(ArtphoneParams.DT / 2)));
        Map<Row, Mark> rk = fig10Landmarks(reference(1.1, FIG10_INPUTS, 1));
        List<Executable> checks = new ArrayList<>();
        for (Row row : Row.values()) {
            Mark mark = got.get(row), fine = half.get(row), exact = rk.get(row);
            System.out.printf("ArtphoneFigureTest step 3 %-22s dt 0.005 %.5f at %7.2f ms, dt 0.0025 %.5f at %7.2f ms, "
                              + "Runge-Kutta %.5f at %7.2f ms%n", row.label, mark.value(), mark.ms(), fine.value(),
                              fine.ms(), exact.value(), exact.ms());
            checks.add(() -> assertNear("against Runge-Kutta", row, mark, exact, STEP_VALUE, STEP_MS));
            checks.add(() -> assertNear("against dt 0.0025", row, mark, fine, STEP_VALUE, STEP_MS));
        }
        assertAll(checks);
    }

    // ---- Step 5 ----

    private static String describe(List<Mark> marks) {
        StringBuilder out = new StringBuilder();
        for (Mark mark : marks) {
            out.append(String.format(" %.5f at %.2f ms;", mark.value(), mark.ms()));
        }
        return out.toString();
    }

    /** Fig. 12 p. 494: the second input to the same item, 230 to 260 ms (OR-4), gives a second response. */
    @Test
    void figureTwelveHasTwoResponsesWithAGapBelowThreshold() {
        ArtphoneParams p = ArtphoneParams.fig10();
        ArtphoneProtocol.Trial trial = new ArtphoneProtocol(p).geminate(200);
        assertEquals(List.of(new ArtphoneProtocol.Pulse(0, 0, p.steps(30)),
                             new ArtphoneProtocol.Pulse(0, p.steps(230), p.steps(260))), trial.pulses());
        Trace t = production(p, trial, 1), rk = reference(1.1, FIG12_INPUTS, 1);
        double theta = 0.2;
        double[] u = t.u()[0];
        List<Mark> peaks = extrema(t, u, 0, 1);
        List<Mark> high = peaks.stream().filter(m -> m.value() > theta).toList();
        Mark trough = Mark.NONE;
        if (high.size() >= 2) {
            int from = t.stateAt(high.get(0).ms()), to = t.stateAt(high.get(1).ms()), least = from;
            for (int k = from + 1; k <= to; k++) {
                if (u[k] < u[least]) {
                    least = k;
                }
            }
            trough = new Mark(u[least], t.ms(least));
        }
        System.out.printf("ArtphoneFigureTest Fig. 12 u maxima:%s trough %.5f at %.2f ms; Runge-Kutta maxima:%s%n",
                          describe(peaks), trough.value(), trough.ms(), describe(extrema(rk, rk.u()[0], 0, 1)));
        assertEquals(2, high.size(), "Fig. 12: local maxima of u above " + theta + " are" + describe(high));
        assertTrue(u[u.length - 1] < theta, "Fig. 12: u is still above threshold when the run ends");
        Mark between = trough;
        assertTrue(between.found(), "Fig. 12: no minimum between the two maxima");
        assertTrue(between.value() < theta, "Fig. 12: the minimum between the maxima is " + between.value() + " at "
                                            + between.ms() + " ms, target below " + theta);
    }

    /** Fig. 13 p. 495: the input to item 2, 90 to 120 ms (OR-4), keeps the first chunk below threshold. */
    @Test
    void figureThirteenResetsTheFirstChunk() {
        ArtphoneParams p = ArtphoneParams.fig10();
        ArtphoneProtocol.Trial trial = new ArtphoneProtocol(p).cluster(60);
        assertEquals(List.of(new ArtphoneProtocol.Pulse(0, 0, p.steps(30)),
                             new ArtphoneProtocol.Pulse(1, p.steps(90), p.steps(120))), trial.pulses());
        Trace t = production(p, trial, 2), rk = reference(1.1, FIG13_INPUTS, 2);
        Mark first = maximum(t, t.u()[0], 0), second = maximum(t, t.u()[1], 0);
        Mark firstRk = maximum(rk, rk.u()[0], 0), secondRk = maximum(rk, rk.u()[1], 0);
        System.out.printf("ArtphoneFigureTest Fig. 13 u_1 maximum %.5f at %.2f ms (figure 0.157), Runge-Kutta %.5f at "
                          + "%.2f ms%n", first.value(), first.ms(), firstRk.value(), firstRk.ms());
        System.out.printf("ArtphoneFigureTest Fig. 13 u_2 maximum %.5f at %.2f ms (figure 0.277 at 240 ms), "
                          + "Runge-Kutta %.5f at %.2f ms%n", second.value(), second.ms(), secondRk.value(),
                          secondRk.ms());
        assertAll(() -> assertTrue(first.found(), "Fig. 13: u_1 has no maximum"),
                  () -> assertTrue(first.value() < 0.2, "Fig. 13: u_1 reaches " + first.value() + " at " + first.ms()
                                                        + " ms, target below 0.2"),
                  () -> assertEquals(0.157, first.value(), FIGURE_VALUE, "Fig. 13: maximum of u_1"),
                  () -> assertTrue(second.found(), "Fig. 13: u_2 has no maximum"),
                  () -> assertEquals(0.277, second.value(), FIGURE_VALUE, "Fig. 13: maximum of u_2"),
                  () -> assertEquals(240, second.ms(), FIGURE_MS, "Fig. 13: time of the maximum of u_2, ms"));
    }

    // ---- Step 6 ----

    /** When u crosses the threshold of Fig. 15 and falls back, with its maximum. */
    private record Response(Mark peak, Mark onset, Mark offset) {
    }

    private static Response response(float gain) {
        Trace t = fig10Run(ArtphoneParams.fig15(gain));
        double theta = 0.22;
        double[] u = t.u()[0];
        Mark onset = crossing(t, u, theta, 0, true);
        Response r = new Response(maximum(t, u, 0), onset, crossing(t, u, theta, onset.ms(), false));
        System.out.printf("ArtphoneFigureTest gain %.2f: u maximum %.5f at %.2f ms, above 0.22 from %.2f to %.2f ms%n",
                          gain, r.peak().value(), r.peak().ms(), r.onset().ms(), r.offset().ms());
        return r;
    }

    /**
     * Fig. 15 p. 496, its set (gamma 0.097, theta 0.22) at fixed gains: onset and offset both fall as the gain rises.
     * The printed curves are not a target.
     */
    @Test
    void responseIsEarlierAsTheGainRises() {
        float[] gains = {1.05f, 1.1f, 1.15f, 1.2f};
        List<Response> responses = new ArrayList<>();
        for (float gain : gains) {
            responses.add(response(gain));
        }
        List<Executable> checks = new ArrayList<>();
        for (int k = 0; k < gains.length; k++) {
            float gain = gains[k];
            Response r = responses.get(k);
            checks.add(() -> assertTrue(r.onset().found() && r.offset().found(),
                                        "gain " + gain + ": no response above 0.22 that ends, peak " + r.peak().value()));
            if (k > 0) {
                Response slower = responses.get(k - 1);
                checks.add(() -> assertTrue(r.onset().ms() < slower.onset().ms(),
                                            "gain " + gain + ": onset " + r.onset().ms() + " ms, not before "
                                            + slower.onset().ms() + " ms"));
                checks.add(() -> assertTrue(r.offset().ms() < slower.offset().ms(),
                                            "gain " + gain + ": offset " + r.offset().ms() + " ms, not before "
                                            + slower.offset().ms() + " ms"));
            }
        }
        assertAll(checks);
    }

    /** The same set at gain 1: u stays below the threshold of 0.22. */
    @Test
    void noResponseAtGainOne() {
        Response r = response(1f);
        assertTrue(r.peak().found(), "gain 1: u has no maximum, so the run is dead");
        assertTrue(r.peak().value() < 0.22, "gain 1: u reaches " + r.peak().value() + " at " + r.peak().ms()
                                            + " ms, target below 0.22");
    }
}
