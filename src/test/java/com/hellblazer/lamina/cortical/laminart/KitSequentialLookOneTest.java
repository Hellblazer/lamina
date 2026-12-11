// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.KitSequential.LookOne;
import com.hellblazer.lamina.cortical.laminart.KitSequential.Outcome;
import com.hellblazer.lamina.cortical.laminart.KitSequential.State;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-101 Step 10 (lamina-82r.15): C2b's look 1 and the go/no-go, {@link KitSequential#lookOne}, on scripted per-stimulus contour gains for
 * stimuli 0 to 7. No circuit: the 0-degree arms and the 30- and 60-degree arms are suppliers, and a settle counter says which were run
 * (each stimulus's gain at one beta is two settles, collinear and staggered).
 *
 * <p>Series are built with exact statistics: {@link #series} returns eight values of a given mean whose paired t statistic (divisor 7) is a
 * given value, so a test states the t it wants and does not search for data that gives it.
 */
class KitSequentialLookOneTest {

    private static final int N = 8;
    private static final double T0 = KitSequential.T_BOUND[0]; // 9.399
    /** The r of the seed-of-record diagnostic at K = 12 (V2 0.2454, commit afeac72): an example value only. */
    private static final double R_EXAMPLE = 0.2454;
    private static final double[] PATTERN = {-7, -5, -3, -1, 1, 3, 5, 7}; // mean 0, sum of squares 168, so SD (divisor 7) sqrt(24)

    /** Eight values with the given mean and the given paired t statistic (the sign of t is the sign of the mean; a zero t gives the constant series). */
    private static double[] series(double mean, double t) {
        double sd = t == 0 ? 0 : Math.abs(mean) * Math.sqrt(N) / Math.abs(t);
        double[] x = new double[N];
        for (int i = 0; i < N; i++) x[i] = mean + sd * PATTERN[i] / Math.sqrt(24);
        return x;
    }

    /** Scripted gains: gain(0) is {@code g0}; the 0-30 and 30-60 differences are {@code dA} and {@code dB} per stimulus. */
    private record Gains(double[] g0, double[] g30, double[] g60) {
        static Gains of(double[] g0, double[] dA, double[] dB) {
            double[] g30 = new double[N], g60 = new double[N];
            for (int i = 0; i < N; i++) {
                g30[i] = g0[i] - dA[i];
                g60[i] = g30[i] - dB[i];
            }
            return new Gains(g0, g30, g60);
        }
    }

    /** A run of lookOne over scripted gains: the settles each supplier cost and the First passed to the hook. */
    private static final class Run {
        final AtomicInteger settles = new AtomicInteger();
        final AtomicInteger hooks = new AtomicInteger();
        KitSequential.First first;
        LookOne result;

        Run(Gains g, double r) {
            result = KitSequential.lookOne(() -> {
                settles.addAndGet(2 * N); // two settles (collinear, staggered) for each of eight stimuli
                return g.g0();
            }, f -> {
                hooks.incrementAndGet();
                first = f;
            }, () -> {
                settles.addAndGet(4 * N); // the 30- and 60-degree arms
                return new double[][] {g.g30(), g.g60()};
            }, r);
        }
    }

    /** gain(0) 0.0183 at t0 = 6; both differences with mean 0.004 and t 5, so no boundary and no futility. */
    private static Gains quiet(double[] dB) {
        return Gains.of(series(0.0183, 6), series(0.0145, 5), dB);
    }

    /** The sample SD, divisor 7, of 0.001 x (1..8): sqrt(42 / 7) x 0.001, worked by hand. */
    private static final double[] RAMP = {0.001, 0.002, 0.003, 0.004, 0.005, 0.006, 0.007, 0.008};
    private static final double RAMP_SD = Math.sqrt(6.0) * 0.001;

    // ------------------------------------------------------------------ the pre-check

    @Test
    void thePreCheckConstantIsZeroPointFourEightEightTimesZeroPointZeroOneZeroFiveUnrounded() {
        assertEquals(0.005124, KitSequential.PRECHECK_MDE, 1e-9);
        assertNotEquals(0.0051, KitSequential.PRECHECK_MDE, 1e-6, "the rounded 0.0051 is gone");
        assertEquals(0.488 * 0.0105, KitSequential.PRECHECK_MDE, 1e-18);
    }

    @Test
    void theExpectedSeparationIsRTimesZeroPointZeroOneEightThreeAndComparesWithTheConstantToOneEMinusNine() {
        for (double r : new double[] {0.21, R_EXAMPLE, 0.28, 0.42}) {
            var p = KitSequential.precheck(r);
            assertEquals(r * 0.0183, p.e0(), 1e-9);
            assertEquals(0.005124, p.mde(), 1e-9);
            assertEquals(r * 0.0183 >= 0.005124, p.passes(), "r " + r);
        }
        // the break-even r is 0.005124 / 0.0183 = 0.28 (to two places): the two sides of it
        assertFalse(KitSequential.precheck(0.2799).passes());
        assertTrue(KitSequential.precheck(0.2801).passes());
        assertEquals(0.005124 / 0.0183, KitSequential.precheck(1).mde() / KitSequential.precheck(1).e0(), 1e-9);
        // r = 0.2454: E0 = 0.00449082 against 0.005124, so the README says C2b is expected to stop at its go/no-go
        assertEquals(0.00449082, KitSequential.precheck(R_EXAMPLE).e0(), 1e-9);
        assertFalse(KitSequential.precheck(R_EXAMPLE).passes());
    }

    // ------------------------------------------------------------------ gain(0) first

    @Test
    void aZeroDegreeMeanAtOrBelowZeroWithNoLowerCrossingIsNotAboveZeroAndOnlyTheZeroDegreeArmsRun() {
        // includes a mean of exactly zero, and negative means whose t is inside the boundary, with a CP0 well above 0.10 (t0 = -2)
        for (double[] g0 : new double[][] {new double[N], series(-0.002, -2), series(-0.002, -1.5), series(-0.01, -9.0), series(-1e-9, -1)}) {
            var run = new Run(Gains.of(g0, series(0.004, 5), series(0.004, 5)), 1.0);
            var res = run.result;
            assertEquals(2 * N, run.settles.get(), "two settles per stimulus, not six");
            assertEquals(1, run.hooks.get(), "the PARTIAL line is written at look 1 whether or not C2b goes on");
            assertEquals(State.NOT_ABOVE_ZERO, res.states()[0]);
            assertEquals("gain(0) not above zero at look 1 (n = 8)", res.reading());
            assertFalse(res.reading().contains("reversal"));
            assertEquals(State.NOT_RUN, res.states()[1], "its arms never ran");
            assertEquals(State.NOT_RUN, res.states()[2]);
            assertEquals(Outcome.GAIN0_NOT_MET, res.outcome());
            assertTrue(res.stop());
            assertFalse(res.met());
            assertTrue(Double.isNaN(res.sHat()) && Double.isNaN(res.e()), "no go/no-go was evaluated");
        }
    }

    @Test
    void aLowerCrossingOfGainZeroIsAReversalAndOnlyTheZeroDegreeArmsRun() {
        for (double t : new double[] {-T0 - 1e-6, -12, -40}) {
            var run = new Run(Gains.of(series(-0.01, t), series(0.004, 5), series(0.004, 5)), 1.0);
            assertEquals(2 * N, run.settles.get());
            assertEquals(State.REV, run.result.states()[0], "t0 " + t);
            assertEquals(State.NOT_RUN, run.result.states()[1]);
            assertEquals(State.NOT_RUN, run.result.states()[2]);
            assertEquals(Outcome.GAIN0_NOT_MET, run.result.outcome());
            assertTrue(run.result.reading().contains("reversal"), run.result.reading());
            assertFalse(run.result.reading().contains("not above zero"));
            assertTrue(run.result.stop());
        }
        // just inside the boundary it is the g0 <= 0 reading, not a reversal
        assertEquals(State.NOT_ABOVE_ZERO, new Run(Gains.of(series(-0.01, -9.39), series(0.004, 5), series(0.004, 5)), 1.0).result.states()[0]);
    }

    @Test
    void aPositiveMeanUnderTheUpperBoundaryRunsTheOtherArmsAndAMeanOverItIsMetAndRunsThemToo() {
        var go = new Run(quiet(series(0.004, 5)), 1.0);
        assertEquals(6 * N, go.settles.get(), "six settles per stimulus");
        assertEquals(State.UND, go.first.state());
        var met = new Run(Gains.of(series(0.0183, T0 + 0.5), series(0.0145, 5), series(0.004, 5)), 1.0);
        assertEquals(6 * N, met.settles.get());
        assertEquals(State.MET, met.first.state());
        assertEquals(State.MET, met.result.states()[0]);
        assertEquals(T0 + 0.5, met.first.t0(), 1e-9);
    }

    @Test
    void theHandValuesOfLookOneG0T0AndCp0() {
        var run = new Run(quiet(series(0.004, 5)), 1.0);
        assertEquals(0.0183, run.first.g0(), 1e-12);
        assertEquals(6.0, run.first.t0(), 1e-9);
        assertEquals(KitSequential.conditionalPower(6.0, 8), run.first.cp0(), 1e-12);
        // CP0 at t0 = 6, f = 8/36: 1 - Phi((2.017 - 6 x 0.47140452 - 2.928 x 0.77777778) / 0.88191710), worked from the formula
        double f = 8.0 / 36;
        double arg = (2.017 - 6 * Math.sqrt(f) - 2.928 * (1 - f)) / Math.sqrt(1 - f);
        assertEquals(KitSequential.normalSf(arg), run.first.cp0(), 1e-12);
        assertTrue(run.first.cp0() > 0.99, "a t of 6 at n = 8 is well above the design alternative's path");
    }

    // ------------------------------------------------------------------ CP0 cannot fall below 0.10 for a positive mean

    @Test
    void cp0IsAboveOneHalfForEveryPositiveT0AtNEightSoTheCp0ClauseCannotFireAndTheArmsAlwaysRun() {
        // analytic: at t0 = 0 the argument of Phi is (2.017 - 2.277) / 0.8819 = -0.2948, so CP0 = 0.616 there, and the argument only falls as t0 rises
        double f = 8.0 / 36;
        assertTrue(KitSequential.Z_FINAL - KitSequential.THETA * (1 - f) < -0.25, "2.017 - 2.277 = -0.26");
        // the infimum over t0 > 0 is the value at 0+, 1 - Phi(-0.2948) = 0.616, and CP0 only rises with t0
        assertEquals(0.616, KitSequential.conditionalPower(1e-12, 8), 1e-3);
        double prev = 0;
        for (double t = 1e-6; t <= 60; t = t < 1 ? t * 10 : t + 0.37) {
            double cp = KitSequential.conditionalPower(t, 8);
            assertTrue(cp > 0.5, "t0 " + t + " cp0 " + cp);
            assertTrue(cp >= prev, "monotone in t0");
            prev = cp;
        }
        // and on scripted positive-mean data of many shapes: CP0 > 0.5, gain(0) is never stopped as futile, and the arms run
        var rng = new Random(101001);
        int ran = 0;
        for (int trial = 0; trial < 400; trial++) {
            double mean = 0.0005 + 0.04 * rng.nextDouble();
            double[] g0 = new double[N];
            for (int i = 0; i < N; i++) g0[i] = mean * (0.2 + 1.6 * rng.nextDouble()) + 0.01 * (rng.nextDouble() - 0.5) * (trial % 7);
            double sum = 0;
            for (double v : g0) sum += v;
            if (sum <= 0) continue;
            var run = new Run(Gains.of(g0, series(0.004, 5), series(0.004, 5)), 1.0);
            assertTrue(run.first.cp0() > 0.5, "trial " + trial + " cp0 " + run.first.cp0());
            assertNotEquals(State.FUT, run.first.state(), "trial " + trial);
            assertEquals(6 * N, run.settles.get(), "trial " + trial + ": the arms ran");
            ran++;
        }
        assertTrue(ran > 300, "the property was exercised: " + ran);
    }

    @Test
    void theCp0ClauseStaysInTheCodeAndIsOneOfTheStopsOfGainZeroAtLookOne() {
        // a negative mean with t0 = -4: CP0 = 1 - Phi((2.017 - 0.4714 (-4) - 2.277) / 0.8819) = 1 - Phi(1.7137) = 0.043 < 0.10, so FUT at the 0-degree arms
        // when the mean is positive this cannot occur; here the g0 <= 0 reading takes precedence, so the clause is exercised through the state function
        assertTrue(KitSequential.conditionalPower(-4, 8) < KitSequential.CP_FLOOR);
        assertEquals(State.FUT, KitSequential.single(-4, 0), "the boundary logic's futility is the clause");
        var run = new Run(Gains.of(series(-0.01, -4), series(0.004, 5), series(0.004, 5)), 1.0);
        assertEquals(State.NOT_ABOVE_ZERO, run.result.states()[0], "g0 <= 0 is read first");
        assertEquals(Outcome.GAIN0_NOT_MET, run.result.outcome());
    }

    // ------------------------------------------------------------------ the go/no-go

    @Test
    void sHatIsTheSdOfTheEightThirtySixtyDifferencesWithDivisorSevenToOneEMinusNine() {
        var run = new Run(quiet(RAMP), 1.0);
        assertEquals(RAMP_SD, run.result.sHat(), 1e-9);
        assertEquals(0.488 * RAMP_SD, run.result.mde1(), 1e-9);
        assertEquals(1.0 * 0.0183, run.result.e(), 1e-9);
        // a second hand value: eight values at mean 0.005 with t = 4 have SD 0.005 sqrt(8) / 4
        var run2 = new Run(quiet(series(0.005, 4)), 1.0);
        assertEquals(0.005 * Math.sqrt(8) / 4, run2.result.sHat(), 1e-9);
        assertEquals(0.488 * 0.005 * Math.sqrt(8) / 4, run2.result.mde1(), 1e-9);
    }

    @Test
    void gainZeroPassingWithEBelowMdeIsNotRunAtAdequatePowerWithItsNumbersAndNotAVerdict() {
        // differences of 0.01 x (1..8): s_hat 0.0245, MDE_1 0.01195; E = 0.2454 x 0.0183 = 0.00449 is below it
        double[] dB = new double[N];
        for (int i = 0; i < N; i++) dB[i] = 10 * RAMP[i];
        var run = new Run(quiet(dB), R_EXAMPLE);
        var res = run.result;
        assertEquals(6 * N, run.settles.get(), "look 1's arms had all run when the screen is applied");
        assertEquals(Outcome.NOT_RUN_AT_ADEQUATE_POWER, res.outcome());
        assertTrue(res.stop());
        assertFalse(res.met());
        assertEquals(10 * RAMP_SD, res.sHat(), 1e-9);
        assertEquals(0.488 * 10 * RAMP_SD, res.mde1(), 1e-9);
        assertEquals(R_EXAMPLE * 0.0183, res.e(), 1e-9);
        assertTrue(res.e() < res.mde1());
        assertEquals("not run at adequate power", res.reading());
        // not a "not met": no contrast is in a not-met state, and the contrasts' arms did run
        for (State s : res.states()) assertTrue(s == State.UND || s == State.MET, s.toString());
        for (State s : res.states()) assertNotEquals(State.NOT_RUN, s);
    }

    @Test
    void eAtOrAboveMdeContinuesToLookTwoWithTheLookOneDecisionsApplied() {
        var run = new Run(quiet(RAMP), R_EXAMPLE); // E = 0.00449 against MDE_1 = 0.488 x 0.00245 = 0.001195
        var res = run.result;
        assertTrue(res.e() >= res.mde1());
        assertEquals(Outcome.CONTINUE, res.outcome());
        assertFalse(res.stop());
        assertFalse(res.met());
        assertArrayEquals(new State[] {State.UND, State.UND, State.UND}, res.states());
        // the look-1 futility was evaluated for every undecided contrast, and the t's are the paired t's of the differences
        assertEquals(6.0, res.t()[0], 1e-9);
        assertEquals(5.0, res.t()[1], 1e-9);
        assertEquals(0.0045 / (RAMP_SD / Math.sqrt(8)), res.t()[2], 1e-9);
        for (double cp : res.cp()) assertFalse(Double.isNaN(cp));
        assertEquals(KitSequential.conditionalPower(res.t()[2], 8), res.cp()[2], 1e-12);
        // the decisions applied: a contrast over the boundary is met, and one with CP below 0.10 stops C2b not met
        var met = new Run(Gains.of(series(0.0183, 6), series(0.0145, T0 + 1), RAMP_SERIES()), R_EXAMPLE).result;
        assertEquals(Outcome.CONTINUE, met.outcome());
        assertEquals(State.MET, met.states()[1]);
        assertEquals(State.UND, met.states()[0]);
        assertFalse(met.stop());
        var fut = new Run(Gains.of(series(0.0183, 6), series(0.0145, 5), series(-0.004, -3.5)), 1.0).result;
        assertEquals(Outcome.CONTINUE, fut.outcome(), "the screen passed; futility is a look-1 decision");
        assertEquals(State.FUT, fut.states()[2]);
        assertTrue(fut.cp()[2] < KitSequential.CP_FLOOR);
        assertTrue(fut.stop());
        assertFalse(fut.met());
        var all = new Run(Gains.of(series(0.0183, T0 + 1), series(0.0145, T0 + 1), series(0.004, T0 + 1)), 1.0).result;
        assertArrayEquals(new State[] {State.MET, State.MET, State.MET}, all.states());
        assertTrue(all.stop() && all.met());
    }

    private static double[] RAMP_SERIES() { return RAMP.clone(); }

    @Test
    void rIsAnArgumentAndTheSameDataFlipsAcrossTheScreenWithIt() {
        var g = quiet(RAMP);
        double edge = 0.488 * RAMP_SD / 0.0183; // E = MDE_1 at this r
        var below = new Run(g, edge * 0.999).result;
        var at = new Run(g, edge * 1.000001).result;
        assertEquals(Outcome.NOT_RUN_AT_ADEQUATE_POWER, below.outcome());
        assertEquals(Outcome.CONTINUE, at.outcome());
        assertEquals(edge * 0.999 * 0.0183, below.e(), 1e-12);
        assertThrows(IllegalArgumentException.class, () -> new Run(g, Double.NaN));
    }

    /** Eight dyadic values: mean plus u times {3, -3, 2, -2, 1, -1, 0, 0}, whose sum of squares is 28, so the SD (divisor 7) is exactly 2u. */
    private static double[] exact(double mean, double u) {
        double[] dev = {3, -3, 2, -2, 1, -1, 0, 0};
        double[] x = new double[N];
        for (int i = 0; i < N; i++) x[i] = mean + u * dev[i];
        return x;
    }

    @Test
    void eExactlyEqualToMdeOneContinuesAndOneUlpBelowItDoesNot() {
        // g0 = 2^-6 exactly, so E = r g0 is an exact power-of-two scaling of r; the 30-60 differences have SD exactly 2 x 2^-10 = 2^-9
        var g = Gains.of(exact(0x1p-6, 0x1p-8), exact(0x1p-8, 0x1p-10), exact(0x1p-8, 0x1p-10));
        double mde = 0.488 * 0x1p-9;
        double r = mde * 64; // E = r x 2^-6 = mde exactly
        var at = new Run(g, r).result;
        assertEquals(0x1p-6, at.first().g0(), 0.0);
        assertEquals(0x1p-9, at.sHat(), 0.0, "s_hat is exact");
        assertEquals(mde, at.mde1(), 0.0);
        assertEquals(at.mde1(), at.e(), 0.0, "E and MDE_1 are equal to the bit");
        assertEquals(Outcome.CONTINUE, at.outcome(), "E = MDE_1 passes the screen");
        assertArrayEquals(new State[] {State.UND, State.UND, State.UND}, at.states());
        assertFalse(at.stop());
        var below = new Run(g, Math.nextDown(r)).result;
        assertTrue(below.e() < below.mde1());
        assertEquals(Outcome.NOT_RUN_AT_ADEQUATE_POWER, below.outcome());
        assertEquals(Outcome.CONTINUE, new Run(g, Math.nextUp(r)).result.outcome());
    }

    // ------------------------------------------------------------------ a NaN sample is refused, never a pass

    @Test
    void aNaNOrInfiniteGainInAnyArmIsRefusedAndNeverGoesThroughTheGoNoGo() {
        var good = Gains.of(series(0.0183, 6), series(0.0145, 5), series(0.004, 5));
        for (double bad : new double[] {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            for (int arm = 0; arm < 3; arm++) {
                double[] g0 = good.g0().clone(), g30 = good.g30().clone(), g60 = good.g60().clone();
                (arm == 0 ? g0 : arm == 1 ? g30 : g60)[3] = bad;
                var hooks = new AtomicInteger();
                var err = assertThrows(IllegalArgumentException.class, () -> KitSequential.lookOne(() -> g0, f -> hooks.incrementAndGet(), () -> new double[][] {g30, g60}, R_EXAMPLE),
                                       "value " + bad + " in arm " + arm);
                assertTrue(err.getMessage().contains("stimulus 3"), err.getMessage());
                if (arm == 0) assertEquals(0, hooks.get(), "no PARTIAL line for a refused arm");
            }
        }
        // a NaN mean that would otherwise read as a pass at r = 0 (E = NaN < MDE is false): refused, not GO
        double[] nanAll = new double[N];
        java.util.Arrays.fill(nanAll, Double.NaN);
        assertThrows(IllegalArgumentException.class, () -> KitSequential.lookOne(() -> nanAll, f -> {}, () -> new double[][] {good.g30(), good.g60()}, 0.0));
        assertThrows(IllegalArgumentException.class, () -> KitSequential.lookOneFirst(nanAll));
        // a contrast with no t statistic at any look is refused by look(), where NaN would have continued at looks 1 to 3 and ended not met at 4
        for (int look = 0; look < 4; look++) {
            int l = look;
            assertThrows(IllegalArgumentException.class, () -> KitSequential.look(new State[] {State.UND, State.UND, State.UND}, new double[] {1, Double.NaN, 1}, l));
        }
        // a decided contrast's NaN (not evaluated) is not read
        assertEquals(State.MET, KitSequential.look(new State[] {State.MET, State.UND, State.UND}, new double[] {Double.NaN, 1, 1}, 0).states()[0]);
    }

    // ------------------------------------------------------------------ reversals, ahead of the go/no-go

    @Test
    void aThirtySixtyLowerCrossingIsAReversalAheadOfTheGoNoGoEvenWhenTheScreenWouldFail() {
        // r so small that E < MDE_1: the screen alone would stop C2b as not run at adequate power
        double r = 0.01;
        var screen = new Run(quiet(series(-0.005, -4)), r).result; // t = -4, inside the boundary
        assertEquals(Outcome.NOT_RUN_AT_ADEQUATE_POWER, screen.outcome());
        for (double t : new double[] {-T0 - 1e-6, -10, -25}) {
            var run = new Run(quiet(series(-0.005, t)), r);
            assertEquals(6 * N, run.settles.get());
            assertEquals(Outcome.REVERSAL, run.result.outcome(), "t " + t);
            assertEquals(State.REV, run.result.states()[2]);
            assertTrue(run.result.stop());
            assertFalse(run.result.met());
            assertTrue(run.result.reading().contains("reversal"), run.result.reading());
            assertTrue(Double.isNaN(run.result.e()) && Double.isNaN(run.result.sHat()), "the screen was not consulted");
        }
    }

    @Test
    void aZeroThirtyLowerCrossingIsAReversalAheadOfTheGoNoGo() {
        double r = 0.01;
        var run = new Run(Gains.of(series(0.0183, 6), series(-0.01, -T0 - 1), series(0.004, 5)), r);
        assertEquals(Outcome.REVERSAL, run.result.outcome());
        assertEquals(State.REV, run.result.states()[1]);
        assertTrue(run.result.stop());
        assertFalse(run.result.met());
    }

    // ------------------------------------------------------------------ the not-run state sits beside the others

    @Test
    void notRunIsADecidedStateBesideMetNotMetAndUndecidedAndDropsItsArms() {
        assertTrue(State.NOT_RUN.decided());
        assertTrue(State.NOT_ABOVE_ZERO.decided());
        // a contrast that is not run needs no arm: armsNeeded treats it as decided
        var arms = KitSequential.armsNeeded(new State[] {State.NOT_ABOVE_ZERO, State.NOT_RUN, State.NOT_RUN});
        assertArrayEquals(new boolean[] {false, false, false}, arms);
        assertNotEquals(State.NOT_RUN, State.UND);
        assertNotEquals(State.NOT_RUN, State.NOT_MET);
        var names = java.util.Arrays.stream(State.values()).map(Enum::name).toList();
        assertTrue(names.containsAll(java.util.List.of("UND", "MET", "NOT_MET", "NOT_RUN")), names.toString());
    }

    @Test
    void theZeroDegreeArmsAreNotRunTwiceAndTheRestSupplierIsNotCalledWhenGainZeroStops() {
        var rest = new AtomicInteger();
        var zero = new AtomicInteger();
        var res = KitSequential.lookOne(() -> {
            zero.incrementAndGet();
            return series(-0.002, -1);
        }, f -> {}, () -> {
            rest.incrementAndGet();
            return new double[][] {new double[N], new double[N]};
        }, 1.0);
        assertEquals(1, zero.get());
        assertEquals(0, rest.get());
        assertEquals(State.NOT_ABOVE_ZERO, res.states()[0]);
        assertThrows(IllegalArgumentException.class, () -> KitSequential.lookOne(() -> new double[7], f -> {}, () -> null, 1.0));
    }
}
