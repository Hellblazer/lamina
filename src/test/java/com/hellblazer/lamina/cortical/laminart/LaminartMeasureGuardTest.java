// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Pop;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.hellblazer.lamina.cortical.laminart.LaminartEquations.*;
import static com.hellblazer.lamina.cortical.laminart.LaminartEquationsStepTest.*;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The stiffness and rate measures RDR-096 repeats per variant (ART-q1c2.2.10: maxRateDt, maxDxDt and worst() were not
 * guarded, 6 of 6 mutants survived): one step from the step test's seeded state, with the largest |dx/dt| per
 * population and overall, and the population and signed value of the largest, computed here from the printed equations
 * and the step test's reference pieces (its kernel readers and convolution, not the copy's tap code). Also pins state()'s
 * order, which {@link LaminartRun#twoStart} and the run record rely on, and runs the checks on the FP32 twin.
 */
class LaminartMeasureGuardTest {

    static double att(int i, int j) {
        double d2 = (i - 1.5) * (i - 1.5) + (j - 2.5) * (j - 2.5);
        return .8 * Math.exp(-d2 / (2 * 1.5 * 1.5));
    }

    /** The reference |dx/dt| maxima per population from the seeded state at t; also the signed value of the largest. */
    record Rates(double[] maxAbs, Pop worstPop, double worstVal) {}

    static Rates reference(LaminartEquations eq) {
        double[] mx = new double[4];
        Pop wp = null;
        double wv = 0, wabs = -1;
        // V: both LGN signs
        for (int i = 0; i < ROWS; i++) for (int j = 0; j < COLS; j++) {
            int c = i * COLS + j;
            double a = C1 * (eq.v1.x[c] + eq.v1.x[N + c]), bb = 0;
            for (int p = 0; p < ROWS; p++) for (int q = 0; q < COLS; q++) {
                if (Math.abs(p - i) <= 4 && Math.abs(q - j) <= 4) {
                    bb += gauss(SIGMA1, p - i, q - j) * (eq.v1.x[p * COLS + q] + eq.v1.x[N + p * COLS + q]);
                }
            }
            bb *= C2;
            for (int sign = 0; sign < 2; sign++) {
                double v = sign == 0 ? eq.vPlus[c] : eq.vMinus[c], u = sign == 0 ? eq.uPlus[c] : eq.uMinus[c];
                double dxdt = DELTA_V * (-v + (1 - v) * Math.max(u, 0) * (1 + a) - (1 + v) * bb);
                if (Math.abs(dxdt) > mx[0]) mx[0] = Math.abs(dxdt);
                if (Math.abs(dxdt) > wabs) { wabs = Math.abs(dxdt); wp = Pop.V; wv = dxdt; }
            }
        }
        for (int area = 0; area < 2; area++) {
            boolean v1 = area == 0;
            var a = v1 ? eq.v1 : eq.v2;
            double tScale = v1 ? 1 : eq.params.tPlusV2Scale();
            var fz = fz(a.z);
            for (int k = 0; k < K; k++) for (int i = 0; i < ROWS; i++) for (int j = 0; j < COLS; j++) {
                int c = k * N + i * COLS + j;
                double hf = conv(h(v1, k), fz, k, i, j), tp = 0, tm = 0;
                for (int r = 0; r < K; r++) {
                    tp += tScale * T_PLUS[r][k] * a.s[r * N + i * COLS + j];
                    tm += T_MINUS[r][k] * a.s[r * N + i * COLS + j];
                }
                double[] d = new double[4];
                d[1] = DELTA_M * (-a.m[c] + ETA_MINUS * a.x[c] - a.m[c] * f(sumW("w-minus", a.m, k, i, j)));
                double p = eq.params.lambda() * Math.max(a.y[c], 0) + hf + A_EXCIT * att(i, j);
                d[2] = DELTA_Z * (-a.z[c] + (1 - a.z[c]) * p - (a.z[c] + PSI) * tp);
                d[3] = DELTA_S * (-a.s[c] + hf + A_INHIB * att(i, j) - a.s[c] * tm);
                for (int pop = 1; pop < 4; pop++) {
                    if (Math.abs(d[pop]) > mx[pop]) mx[pop] = Math.abs(d[pop]);
                    if (Math.abs(d[pop]) > wabs) { wabs = Math.abs(d[pop]); wp = Pop.values()[pop]; wv = d[pop]; }
                }
            }
        }
        return new Rates(mx, wp, wv);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void maxRateDtMaxDxDtAndWorstAreTheLargestRateOfTheStep(boolean fp32) {
        double tol = fp32 ? 1e-5 : 1e-12; // the FP32 twin rounds every operation to float
        var eq = LaminartParamsTest.seeded(Params.PRINTED, fp32);
        var ref = reference(eq); // from the state at t, before the step
        eq.step(DT);
        double overall = 0;
        for (var pop : Pop.values()) {
            assertEquals(ref.maxAbs()[pop.ordinal()] * DT, eq.maxRateDt[pop.ordinal()], tol, "maxRateDt " + pop);
            overall = Math.max(overall, ref.maxAbs()[pop.ordinal()]);
            assertTrue(eq.maxRateDt[pop.ordinal()] > 0, "non-vacuous " + pop);
        }
        assertEquals(overall, eq.maxDxDt, tol, "maxDxDt");
        var parts = eq.worst().split(" ");
        assertEquals(ref.worstPop().name(), parts[0], "worst population");
        assertEquals(ref.worstVal(), Double.parseDouble(parts[1]), tol, "worst value, signed");
    }

    @Test
    void theMeasuresAreTheLargestOverAllStepsAndMaxDxDtIsOfTheLastStep() {
        var eq = LaminartParamsTest.seeded(Params.PRINTED, false);
        double[] seen = new double[4];
        double last = 0;
        for (int s = 0; s < 5; s++) {
            var ref = reference(eq);
            eq.step(DT);
            for (int p = 0; p < 4; p++) seen[p] = Math.max(seen[p], ref.maxAbs()[p] * DT);
            last = Math.max(Math.max(ref.maxAbs()[0], ref.maxAbs()[1]), Math.max(ref.maxAbs()[2], ref.maxAbs()[3]));
            assertEquals(last, eq.maxDxDt, 1e-12, "step " + s + ": maxDxDt is this step's");
        }
        for (var pop : Pop.values()) assertEquals(seen[pop.ordinal()], eq.maxRateDt[pop.ordinal()], 1e-12, "running max " + pop);
    }

    @Test
    void worstIsNullBeforeAnyStepAndANaNRateIsTheWorst() {
        var eq = LaminartParamsTest.seeded(Params.PRINTED, false);
        assertEquals("null 0.0", eq.worst(), "nothing recorded yet");
        eq.v1.m[3] = Double.NaN;
        eq.step(DT);
        assertTrue(Double.isNaN(eq.maxDxDt));
        assertEquals("M NaN", eq.worst(), "the NaN rate is reported, not passed over by >=");
        assertTrue(Double.isNaN(eq.maxRateDt[Pop.M.ordinal()]));
    }

    @Test
    void stateIsVThenMZSXYCHfOfV1ThenOfV2() {
        var eq = LaminartParamsTest.seeded(Params.PRINTED, false);
        eq.step(DT);
        double[] st = eq.state();
        int nk = NK;
        assertEquals(2 * N + 2 * 7 * nk, st.length);
        assertArrayEquals(eq.vPlus, java.util.Arrays.copyOfRange(st, 0, N));
        assertArrayEquals(eq.vMinus, java.util.Arrays.copyOfRange(st, N, 2 * N));
        int o = 2 * N;
        for (var a : new LaminartEquations.Area[] {eq.v1, eq.v2}) {
            for (double[] arr : new double[][] {a.m, a.z, a.s, a.x, a.y, a.c, a.hF}) {
                assertArrayEquals(arr, java.util.Arrays.copyOfRange(st, o, o + nk), "at " + o);
                o += nk;
            }
        }
        assertEquals(st.length, o);
    }

    static final double DT = .1;
}
