// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.artphone;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * RDR-108 Step 2: one Euler step of the production ARTPHONE circuit is the printed right-hand side of eqs 1, 3, 4,
 * 5 and 9 (Grossberg, Boardman and Cohen 1997, pp. 490-491).
 *
 * <p>The constants are written here as printed for Fig. 7 (p. 488) and are not read from the production record, so
 * a wrong factory value fails too. The state vector is laid out {@code [w][u][z_jw][z_ju][r]}, the input buffer
 * holds the two item inputs and then the window w(t).
 */
class ArtphoneCircuitBuildTest {

    private static final int N = 2;
    private static final int MEMBER = 4 * N + 1;
    private static final int STATES = 200;
    /** At 0.05 the largest of these states would pass the limit of RateCheck. */
    private static final float DT = 0.04f;
    private static final double RELATIVE = 1e-6;

    private static final float ALPHA = 0.5f, BETA = 1f, GAMMA = 0.097f, DELTA = 0.28f, KAPPA = 100f;
    private static final float CHI = 1f, PHI = 5e-4f, NU = 0.005f, ZETA = 0.11f, LAMBDA = 0.1f, MU = 2.2f;
    private static final float INPUT = 0.1f;

    private static final boolean[][] PATTERNS = {{true, true}, {false, false}, {true, false}, {false, true}};

    /** A gain of 0 here stands for the rate-driven gain of eq 2; anything else is a fixed gain. */
    @ParameterizedTest(name = "fixed gain {0} (0: g(r) of eq 2)")
    @ValueSource(floats = {0f, 1.1f})
    void oneStepIsThePrintedRightHandSide(float fixed) {
        ArtphoneParams p = fixed == 0f ? ArtphoneParams.fig7() : ArtphoneParams.fig7().withGain(fixed);
        ArtphoneCircuit c = new ArtphoneCircuit(p, N, 1);
        assertEquals(MEMBER, c.memberState());
        Random rng = new Random(20261224L);
        for (int trial = 0; trial < STATES; trial++) {
            float[] s = randomState(rng);
            boolean[] on = PATTERNS[trial % PATTERNS.length];
            float window = trial / PATTERNS.length % 2 == 0 ? 1f : 0f;
            float[] in = {on[0] ? INPUT : 0f, on[1] ? INPUT : 0f};
            c.load(0, s);
            c.input()[0] = in[0];
            c.input()[1] = in[1];
            c.input()[N] = window;
            c.step(DT);

            float r = s[4 * N];
            float r2 = r * r, r4 = r2 * r2, r6 = r4 * r2;
            float g = fixed == 0f ? CHI + PHI * r6 : fixed; // eq 2
            float total = in[0] + in[1];
            for (int j = 0; j < N; j++) {
                float w = s[j], u = s[N + j], zjw = s[2 * N + j], zju = s[3 * N + j];
                float others = 0f;
                for (int k = 0; k < N; k++) {
                    if (k != j) {
                        others += in[k];
                    }
                }
                // eq 1
                float excite = g * ((BETA - w) * (in[j] + u * zju));
                float decay = g * (w * ALPHA);
                float inhibit = g * (w * (KAPPA * others));
                assertStep("w" + j, trial, w, excite - decay - inhibit, abs(excite, decay, inhibit), c.w(j, 0));
                // eq 3
                float wPlus = Math.max(w - GAMMA, 0f);
                float drive = g * ((BETA - u) * (wPlus * zjw));
                float leak = g * (DELTA * u);
                assertStep("u" + j, trial, u, drive - leak, abs(drive, leak), c.u(j, 0));
                // eqs 4 and 6: no gain
                gate("z_jw" + j, trial, zjw, wPlus, c.zjw(j, 0));
                // eqs 5 and 6: no gain
                gate("z_ju" + j, trial, zju, u, c.zju(j, 0));
            }
            // eq 9
            float fall = window * (NU * r), rise = window * total;
            assertStep("r", trial, r, rise - fall, abs(rise, fall), c.r(0));
        }
    }

    private static void gate(String what, int trial, float z, float s, float got) {
        float recover = ZETA * (1f - z), linear = LAMBDA * s * z, square = MU * s * s * z;
        assertStep(what, trial, z, recover - linear - square, abs(recover, linear, square), got);
    }

    private static float abs(float... terms) {
        float sum = 0f;
        for (float t : terms) {
            sum += Math.abs(t);
        }
        return sum;
    }

    private static void assertStep(String what, int trial, float x, float f, float terms, float got) {
        float want = x + DT * f;
        double bound = RELATIVE * (Math.abs(x) + (double) DT * terms);
        assertTrue(Math.abs((double) got - want) <= bound,
                   () -> what + " of state " + trial + ": got " + got + ", printed equation " + want + ", bound " + bound);
    }

    private static float[] randomState(Random rng) {
        float[] s = new float[MEMBER];
        for (int k = 0; k < 4 * N; k++) {
            s[k] = rng.nextFloat();
        }
        s[4 * N] = 1.5f + 2f * rng.nextFloat();
        return s;
    }

    @Test
    void batchMembersAreSeparateNetworks() {
        ArtphoneCircuit one = new ArtphoneCircuit(ArtphoneParams.fig7(), N, 1);
        ArtphoneCircuit three = new ArtphoneCircuit(ArtphoneParams.fig7(), N, 3);
        Random rng = new Random(7L);
        float[][] s = new float[3][];
        // a different input and window in each member
        float[][] in = {{INPUT, 0f, 1f}, {0f, INPUT, 0f}, {0f, 0f, 1f}};
        for (int b = 0; b < 3; b++) {
            s[b] = randomState(rng);
            three.load(b, s[b]);
            for (int channel = 0; channel <= N; channel++) {
                three.input()[channel * 3 + b] = in[b][channel];
            }
        }
        for (int k = 0; k < 10; k++) {
            three.step(DT);
        }
        float[] got = new float[MEMBER], want = new float[MEMBER];
        for (int b = 0; b < 3; b++) {
            one.load(0, s[b]);
            System.arraycopy(in[b], 0, one.input(), 0, N + 1);
            for (int k = 0; k < 10; k++) {
                one.step(DT);
            }
            one.read(0, want);
            three.read(b, got);
            assertArrayEquals(want, got, 0f, "member " + b + " matches the run made singly, exactly");
            for (int i = 0; i < N; i++) {
                assertEquals(got[i], three.w(i, b), 0f, "w" + i + " of member " + b);
                assertEquals(got[N + i], three.u(i, b), 0f, "u" + i + " of member " + b);
                assertEquals(got[2 * N + i], three.zjw(i, b), 0f, "z_jw" + i + " of member " + b);
                assertEquals(got[3 * N + i], three.zju(i, b), 0f, "z_ju" + i + " of member " + b);
            }
            assertEquals(got[4 * N], three.r(b), 0f, "r of member " + b);
        }
    }

    @Test
    void startsAtRestWithBothGatesFull() {
        ArtphoneCircuit c = new ArtphoneCircuit(ArtphoneParams.fig10(), N, 2);
        float[] got = new float[MEMBER];
        for (int b = 0; b < 2; b++) {
            c.read(b, got);
            assertArrayEquals(new float[] {0f, 0f, 0f, 0f, 1f, 1f, 1f, 1f, 0f}, got, 0f, "member " + b);
        }
    }

    @Test
    void aTrialResetKeepsTheRateAndASeriesResetClearsIt() {
        ArtphoneCircuit c = new ArtphoneCircuit(ArtphoneParams.fig7(), N, 3);
        Random rng = new Random(11L);
        float[][] s = new float[3][];
        for (int b = 0; b < 3; b++) {
            s[b] = randomState(rng);
            c.load(b, s[b]);
        }
        float[] got = new float[MEMBER];

        c.resetTrial(1);
        c.read(1, got);
        assertArrayEquals(new float[] {0f, 0f, 0f, 0f, 1f, 1f, 1f, 1f, s[1][4 * N]}, got, 0f, "trial reset");
        for (int b : new int[] {0, 2}) {
            c.read(b, got);
            assertArrayEquals(s[b], got, 0f, "member " + b + " is another network");
        }

        c.resetSeries(1);
        c.read(1, got);
        assertArrayEquals(new float[] {0f, 0f, 0f, 0f, 1f, 1f, 1f, 1f, 0f}, got, 0f, "series reset");
        c.read(2, got);
        assertArrayEquals(s[2], got, 0f, "member 2 is another network");
    }

    @Test
    void factoriesHoldThePrintedSets() {
        ArtphoneParams f10 = ArtphoneParams.fig10();
        assertArrayEquals(new float[] {0.5f, 1f, 0.1f, 0.28f, 0.1f, 0.1f, 2f, 100f, 1.1f, 0f, 0.2f, 0.1f, 0.005f},
                          new float[] {f10.alpha(), f10.beta(), f10.gamma(), f10.delta(), f10.zeta(), f10.lambda(),
                                       f10.mu(), f10.kappa(), f10.chi(), f10.phi(), f10.theta(), f10.amplitude(),
                                       f10.dt()}, 0f, "Fig. 10");
        ArtphoneParams f15 = ArtphoneParams.fig15(1.15f);
        assertArrayEquals(new float[] {0.5f, 1f, 0.097f, 0.28f, 0.1f, 0.1f, 2f, 100f, 1.15f, 0f, 0.22f},
                          new float[] {f15.alpha(), f15.beta(), f15.gamma(), f15.delta(), f15.zeta(), f15.lambda(),
                                       f15.mu(), f15.kappa(), f15.chi(), f15.phi(), f15.theta()}, 0f, "Fig. 15");
        ArtphoneParams f7 = ArtphoneParams.fig7();
        assertArrayEquals(new float[] {ALPHA, BETA, GAMMA, DELTA, ZETA, LAMBDA, MU, KAPPA, CHI, PHI, NU, 0.06f, 0.22f,
                                       350f},
                          new float[] {f7.alpha(), f7.beta(), f7.gamma(), f7.delta(), f7.zeta(), f7.lambda(), f7.mu(),
                                       f7.kappa(), f7.chi(), f7.phi(), f7.nu(), f7.sigma(), f7.theta(), f7.tauMs()},
                          0f, "Fig. 7");
        assertEquals(0.1f, f7.amplitude(), 0f, "OR-3: the input amplitude of the Fig. 7 set");
        assertEquals(6, f7.eta());
        assertEquals(0.0025f, f7.withDt(0.0025f).dt(), 0f);
    }

    @Test
    void parametersAreChecked() {
        ArtphoneParams p = ArtphoneParams.fig7();
        for (int eta : new int[] {4, 5, 7}) {
            assertThrows(IllegalArgumentException.class, () -> withEtaAndEpsilon(p, eta, p.epsilon()), "eta " + eta);
        }
        assertThrows(IllegalArgumentException.class, () -> withEtaAndEpsilon(p, 6, 0f), "epsilon 0");
        assertThrows(IllegalArgumentException.class, () -> withEtaAndEpsilon(p, 6, 0.2f), "epsilon above the input");
        assertThrows(IllegalArgumentException.class, () -> p.withGain(0f));
        assertThrows(IllegalArgumentException.class, () -> p.withDt(0f));
        assertThrows(IllegalArgumentException.class, () -> new ArtphoneCircuit(p, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new ArtphoneCircuit(p, N, 0));
    }

    private static ArtphoneParams withEtaAndEpsilon(ArtphoneParams p, int eta, float epsilon) {
        return new ArtphoneParams(p.alpha(), p.beta(), p.gamma(), p.delta(), p.zeta(), p.lambda(), p.mu(), p.kappa(),
                                  p.chi(), p.phi(), eta, p.tauMs(), p.nu(), p.sigma(), p.theta(), p.amplitude(),
                                  epsilon, p.dt());
    }
}
