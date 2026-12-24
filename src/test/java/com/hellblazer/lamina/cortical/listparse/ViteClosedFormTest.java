// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import org.junit.jupiter.api.Test;

import java.util.function.DoubleUnaryOperator;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The trajectory area of {@link ListParseMotorCircuit} against the VITE model (Bullock and Grossberg 1988, Psychol.
 * Rev. 95:49). The production area integrates eqs 16 and 17 of Grossberg and Pearson 2008,
 * {@code dD_i/dt = -D_i + [T_i]+ - P_i} and {@code dP_i/dt = G [D_i]+}. That is VITE's eqs 2 and 3 (p. 22) with
 * V = D and alpha = 1. VITE's other alpha is reached by time rescaling, which is exact: with s = alpha t the pair
 * {@code dV/dt = alpha(-V + T - P)}, {@code dP/dt = G [V]+} becomes {@code dV/ds = -V + T - P},
 * {@code dP/ds = (G / alpha) [V]+}. So circuit time is s = alpha t and the circuit's GO value is G(t) / alpha; errors
 * and distances are unchanged.
 *
 * <p>The test writes two things into the state slabs, and nothing else: the target T in the plan slab before every
 * step (eq 15 would decay it), and the GO value G in the trajectory slab (eq 18 is a lag of V_m and is not used to
 * form G). A constant G is written once with V_m = G, so eq 18 keeps it exactly; a growing G is written before every
 * step.
 *
 * <p>Table 1 (p. 33) holds G0, not G, fixed and uses the parameters of Fig 18 (pp. 24, 31): alpha = 30 and
 * {@code G(t) = G0 t^1.4} (n = 1.4, beta = 1, gamma = 0, eqs 5 and 6). G0 is not printed. It is <b>derived</b> here:
 * bisected on the circuit until the movement time is .56. Reading Table 1 with a constant G instead gives
 * {@code E / D = exp(-alpha MT / 2) = exp(-8.4) = 2.2e-4} by A18, against the table's .0084 to .0088.
 *
 * <p>Tolerances, each fixed before the first run. Step: dt is halved until the movement time moves by less than .5
 * percent and the overshoot by less than 1 percent. Movement time 1 percent and overshoot 2 percent: twice the last
 * halving step, which bounds the remaining error of a first-order method. Table 1 errors 5 percent: the printed
 * values are not proportional to distance (E / D runs from .00840 to .00875, 4.2 percent) although the equations are
 * linear in distance, and the paper's integrator is not printed. Homogeneity 1e-4 of the peak: FP32 rounding over the
 * run; the equations are exactly homogeneous.
 */
class ViteClosedFormTest {

    private static final System.Logger LOG = System.getLogger(ViteClosedFormTest.class.getName());

    private static final float ALPHA = 30f;            // Fig 18 caption p. 24
    private static final double GO_EXPONENT = 1.4;     // n of eq 6, Fig 18 caption p. 24
    private static final double TABLE_MT = 0.56;       // Table 1 p. 33
    private static final double[] TABLE_DISTANCE = {10, 20, 40, 80};
    private static final double[] TABLE_ERROR = {.084, .170, .349, .700};

    private static final double FIRST_DT = 0.02;       // circuit time; T = 80 keeps eq 15's Euler increment legal
    private static final double LAST_DT = 1e-5;
    private static final double HORIZON = 100;         // circuit time

    private static final double DT_MT = .005, DT_ERROR = .01;
    private static final double MT_TOL = .01, ERROR_TOL = .02, TABLE_TOL = .05, HOMOGENEITY_TOL = 1e-4;

    /** A run to the last movement's end: movement time (circuit time) and final position per item. */
    private record Run(double dt, double[] mt, double[] position) {
    }

    /**
     * Drive the production circuit, one item per distance, sharing G. {@code go} is the circuit's GO value as a
     * function of circuit time, or null for the constant {@code constantGo}. An item's movement ends when D returns to
     * 0; a movement that has not ended by the horizon has time infinity.
     */
    private static Run run(double[] distance, float constantGo, DoubleUnaryOperator go, double dt) {
        int items = distance.length;
        var circuit = new ListParseMotorCircuit(items, 1, MotorParams.printed());
        circuit.setVolition(0, go == null ? constantGo : 0f);
        int goAt = 2 * items; // trajectory slab [D][P][G][A][B][R], batch 1
        int targetAt = 3 * items; // plan slab [F][Q][S][T], batch 1
        circuit.trajectory().state()[goAt] = constantGo;
        double[] mt = new double[items];
        double[] last = new double[items];
        java.util.Arrays.fill(mt, Double.POSITIVE_INFINITY);
        int moving = items;
        for (int n = 1; moving > 0 && n * dt <= HORIZON; n++) {
            for (int i = 0; i < items; i++) {
                circuit.plan().state()[targetAt + i] = (float) distance[i];
            }
            if (go != null) {
                circuit.trajectory().state()[goAt] = (float) go.applyAsDouble((n - 1) * dt);
            }
            circuit.step((float) dt);
            for (int i = 0; i < items; i++) {
                double d = circuit.d(i, 0);
                if (Double.isInfinite(mt[i]) && n > 1 && d <= 0) {
                    mt[i] = (n - 1) * dt + dt * last[i] / (last[i] - d);
                    moving--;
                }
                last[i] = d;
            }
        }
        if (go == null) {
            assertEquals(constantGo, circuit.g(0), 0f, "the constant GO value moved");
        }
        double[] position = new double[items];
        for (int i = 0; i < items; i++) {
            position[i] = circuit.p(i, 0);
        }
        return new Run(dt, mt, position);
    }

    /** Halve dt until every item's movement time and overshoot have converged; the finer run is returned. */
    private static Run converged(double[] distance, float constantGo, DoubleUnaryOperator go) {
        Run coarse = run(distance, constantGo, go, FIRST_DT);
        for (double dt = FIRST_DT / 2; dt >= LAST_DT; dt /= 2) {
            Run fine = run(distance, constantGo, go, dt);
            boolean done = true;
            for (int i = 0; i < distance.length; i++) {
                double error = fine.position()[i] - distance[i];
                done &= Math.abs(coarse.mt()[i] - fine.mt()[i]) < DT_MT * fine.mt()[i];
                done &= Math.abs(coarse.position()[i] - distance[i] - error) < DT_ERROR * error;
            }
            if (done) {
                return fine;
            }
            coarse = fine;
        }
        throw new AssertionError("no converged dt down to " + LAST_DT);
    }

    /** A15, A17 and A18 (pp. 39 to 40): a step GO signal with 4 alpha G > alpha^2, in circuit units 4 g > 1. */
    @Test
    void stepGoSignalMatchesTheClosedForms() {
        double[] distance = {20};
        for (float g : new float[] {1f, 4f}) { // VITE G = 30 and 120 at alpha = 30
            Run run = converged(distance, g, null);
            double root = Math.sqrt(4 * g - 1);
            double mt = 2 * Math.PI / root;                         // eq A15 p. 39
            double error = distance[0] * Math.exp(-Math.PI / root); // eq A17 p. 40
            double measured = run.position()[0] - distance[0];
            double fromMeasuredMt = distance[0] * Math.exp(-run.mt()[0] / 2); // eq A18 p. 40, alpha = 1
            LOG.log(System.Logger.Level.INFO, "g {0}: dt {1}, MT {2} (A15 {3}), E {4} (A17 {5}, A18 {6})", g,
                    String.valueOf(run.dt()), String.valueOf(run.mt()[0]), String.valueOf(mt), String.valueOf(measured),
                    String.valueOf(error), String.valueOf(fromMeasuredMt));
            assertAll(() -> assertEquals(mt, run.mt()[0], MT_TOL * mt, "A15, g " + g),
                      () -> assertEquals(error, measured, ERROR_TOL * error, "A17, g " + g),
                      () -> assertEquals(fromMeasuredMt, measured, ERROR_TOL * fromMeasuredMt, "A18, g " + g));
        }
    }

    /** The circuit's GO value for {@code G(t) = G0 t^n}: eqs 5 and 6 with beta = 1, gamma = 0, rescaled by alpha. */
    private static DoubleUnaryOperator ramp(double g0) {
        return s -> g0 * Math.pow(s / ALPHA, GO_EXPONENT) / ALPHA;
    }

    /** Derived G0: the value that gives a movement time of {@link #TABLE_MT}, bisected on the circuit. */
    private static double derivedG0(double dt) {
        double low = 10, high = 1000;
        for (int k = 0; k < 40; k++) {
            double mid = Math.sqrt(low * high);
            if (run(new double[] {20}, 0f, ramp(mid), dt).mt()[0] > ALPHA * TABLE_MT) {
                low = mid;
            } else {
                high = mid;
            }
        }
        return Math.sqrt(low * high);
    }

    /** G0 and the converged step, G0 re-derived at that step. */
    private static double[] calibrate() {
        double g0 = derivedG0(FIRST_DT / 4);
        double dt = converged(TABLE_DISTANCE, 0f, ramp(g0)).dt();
        return new double[] {derivedG0(dt), dt};
    }

    @Test
    void tableOneOvershootAtFixedGoAmplitude() {
        double[] calibrated = calibrate();
        double g0 = calibrated[0], dt = calibrated[1];
        Run run = run(TABLE_DISTANCE, 0f, ramp(g0), dt);
        LOG.log(System.Logger.Level.INFO, "Table 1: derived G0 {0}, dt {1}", String.valueOf(g0), String.valueOf(dt));
        for (int i = 0; i < TABLE_DISTANCE.length; i++) {
            LOG.log(System.Logger.Level.INFO, "distance {0}: MT {1}, E {2} (table {3})", String.valueOf(TABLE_DISTANCE[i]),
                    String.valueOf(run.mt()[i] / ALPHA), String.valueOf(run.position()[i] - TABLE_DISTANCE[i]),
                    String.valueOf(TABLE_ERROR[i]));
        }
        assertAll(java.util.stream.IntStream.range(0, TABLE_DISTANCE.length).mapToObj(i -> () -> {
            assertEquals(TABLE_MT, run.mt()[i] / ALPHA, MT_TOL * TABLE_MT, "movement time, item " + i);
            assertEquals(TABLE_ERROR[i], run.position()[i] - TABLE_DISTANCE[i], TABLE_TOL * TABLE_ERROR[i],
                         "Table 1 error at distance " + TABLE_DISTANCE[i]);
        }));
    }

    /** Fig 19 (p. 25): with one GO signal the 60 unit profile is 3 times the 20 unit profile at every step. */
    @Test
    void profileScalesWithDistanceUnderOneGoSignal() {
        double[] calibrated = calibrate();
        DoubleUnaryOperator go = ramp(calibrated[0]);
        double dt = calibrated[1];
        var circuit = new ListParseMotorCircuit(2, 1, MotorParams.printed());
        double[] distance = {20, 60};
        double[] peak = new double[2];
        double[] peakVelocity = new double[2];
        double worstP = 0, worstD = 0;
        int steps = (int) Math.ceil(1.25 * ALPHA * TABLE_MT / dt);
        for (int n = 1; n <= steps; n++) {
            circuit.plan().state()[6] = (float) distance[0];
            circuit.plan().state()[7] = (float) distance[1];
            circuit.trajectory().state()[4] = (float) go.applyAsDouble((n - 1) * dt);
            circuit.step((float) dt);
            worstP = Math.max(worstP, Math.abs(circuit.p(1, 0) - 3.0 * circuit.p(0, 0)));
            worstD = Math.max(worstD, Math.abs(circuit.d(1, 0) - 3.0 * circuit.d(0, 0)));
            for (int i = 0; i < 2; i++) {
                peak[i] = Math.max(peak[i], circuit.d(i, 0));
                double velocity = ALPHA * go.applyAsDouble(n * dt) * Math.max(circuit.d(i, 0), 0f); // VITE time
                peakVelocity[i] = Math.max(peakVelocity[i], velocity);
            }
        }
        LOG.log(System.Logger.Level.INFO,
                "Fig 19: worst |p60 - 3 p20| {0}, worst |d60 - 3 d20| {1}, peak dP/dt {2} and {3} (figure about 69, 208)",
                String.valueOf(worstP), String.valueOf(worstD), String.valueOf(peakVelocity[0]),
                String.valueOf(peakVelocity[1]));
        assertTrue(peak[0] > 1 && circuit.p(0, 0) > 19, "the 20 unit movement did not happen");
        assertEquals(0, worstP, HOMOGENEITY_TOL * distance[1], "position is not homogeneous in distance");
        assertEquals(0, worstD, HOMOGENEITY_TOL * peak[1], "difference vector is not homogeneous in distance");
    }
}
