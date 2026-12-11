// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.KitSequential.Decision;
import com.hellblazer.lamina.cortical.laminart.KitSequential.State;
import com.hellblazer.lamina.cortical.laminart.KitSequentialRun.Layout;
import com.hellblazer.lamina.cortical.laminart.KitSequentialRun.Refused;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Setting;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import static com.hellblazer.lamina.cortical.laminart.KitSequential.LOOKS;
import static com.hellblazer.lamina.cortical.laminart.KitSequential.T_BOUND;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-101 Step 9 (lamina-82r.14): the sequential stopping rule and its per-look append and resume. The statistics tests need no circuit;
 * the durability tests drive the production run classes with scripted circuit results (the run classes take the settle as a parameter);
 * the slow tests run the kit's circuit.
 */
class KitSequentialTest {

    @TempDir
    Path dir;

    // ------------------------------------------------------------------ curtailment

    /** The final verdict of a proportion of 36, from the kit's exact two-sided lower bound against 0.70. */
    private static boolean metAt36(int pass) { return LaminartCapability.cpLower(pass, 36) >= LaminartCapability.P_LOWER; }

    @Test
    void curtailmentEqualsBruteForceEnumerationOfTheRemainingOutcomes() {
        for (int n : LOOKS) {
            int rem = KitSequential.FINAL_N - n;
            for (int pass = 0; pass <= n; pass++) {
                boolean anyMet = false, anyNot = false;
                for (int more = 0; more <= rem; more++) {
                    if (metAt36(pass + more)) anyMet = true;
                    else anyNot = true;
                }
                Decision want = anyMet && anyNot ? Decision.CONTINUE : anyMet ? Decision.MET : Decision.NOT_MET;
                assertEquals(want, KitSequential.proportion(pass, n), "pass " + pass + " of " + n);
            }
        }
    }

    @Test
    void curtailmentThresholdsAreR12s() {
        assertEquals(0.705, LaminartCapability.cpLower(31, 36), 5e-4);
        assertEquals(0.672, LaminartCapability.cpLower(30, 36), 5e-4);
        assertEquals(31, KitSequential.MIN_PASS);
        for (int n : new int[] {8, 16, 24}) for (int pass = 0; pass <= n; pass++) assertNotEquals(Decision.MET, KitSequential.proportion(pass, n), "met is decided only at 36");
        assertEquals(Decision.MET, KitSequential.proportion(31, 36));
        assertEquals(Decision.NOT_MET, KitSequential.proportion(30, 36));
        int[] lastNotMet = {2, 10, 18};
        for (int k = 0; k < 3; k++) {
            assertEquals(Decision.NOT_MET, KitSequential.proportion(lastNotMet[k], LOOKS[k]), "n = " + LOOKS[k]);
            assertEquals(Decision.CONTINUE, KitSequential.proportion(lastNotMet[k] + 1, LOOKS[k]), "n = " + LOOKS[k]);
        }
    }

    // ------------------------------------------------------------------ boundaries

    private static final double[] INFO = {8 / 36., 16 / 36., 24 / 36., 1};
    private static final double[] Z_FIXTURE = {4.1577, 2.9412, 2.4288, 2.0170};

    @Test
    void zBoundariesFromTheSpendingFunctionEqualTheFixtureAndAreStableInThePanelCount() {
        double[] z = KitSequential.zBoundaries(INFO, 500);
        assertArrayEquals(Z_FIXTURE, z, 1e-4);
        assertArrayEquals(z, KitSequential.zBoundaries(INFO, 1500), 1e-6);
        // the nominal two-sided p of each z (R12): 3.2145e-5, 3.2693e-3, 1.5149e-2, 4.3692e-2
        double[] p = {3.2145e-5, 3.2693e-3, 1.5149e-2, 4.3692e-2};
        for (int k = 0; k < 4; k++) assertEquals(p[k], 2 * KitSequential.normalSf(z[k]), p[k] * 2e-4);
    }

    @Test
    void theDistributionFunctionsMatchTheirReferenceValues() {
        // scipy.special.erfc and scipy.stats.t.isf, stored
        double[][] erfc = {{0, 1.0}, {0.5, 0.4795001221869535}, {1, 0.15729920705028516}, {2, 0.004677734981047266}, {2.999, 2.223016859983405e-05},
                           {3, 2.2090496998585445e-05}, {3.5, 7.430983723414127e-07}, {5, 1.5374597944280353e-12}, {8, 1.1224297172982928e-29}};
        for (double[] e : erfc) assertEquals(e[1], KitSequential.erfc(e[0]), e[1] * 1e-11, "erfc(" + e[0] + ")");
        assertEquals(2.3646242515927844, KitSequential.tQuantile(.975, 7), 1e-9);
        assertEquals(2.068657610419049, KitSequential.tQuantile(.975, 23), 1e-9);
        assertEquals(2.3419692993010384, KitSequential.tQuantile(.9875, 35), 1e-9);
        assertEquals(4.302652729749464, KitSequential.tQuantile(.975, 2), 1e-9);
    }

    @Test
    void tMultipliersAtTheLooksEqualTheTQuantilesOfTheNominalPAndTheStoredBoundaries() {
        double[] z = KitSequential.zBoundaries(INFO, 1000);
        int[] df = {7, 15, 23, 35};
        double[] t = new double[4];
        for (int k = 0; k < 4; k++) t[k] = KitSequential.tMultiplier(z[k], df[k]);
        assertEquals(9.3989, t[0], 1e-3);
        assertEquals(3.4931, t[1], 1e-3);
        assertEquals(2.6246, t[2], 1e-3);
        assertEquals(2.0927, t[3], 1e-3); // 2.093 is the t(.975) quantile at 35 df; the stored final multiplier is raised to 2.107 below
        for (int k = 0; k < 3; k++) assertEquals(t[k], T_BOUND[k], 1e-3, "stored multiplier " + k);
        assertEquals(2.107, T_BOUND[3]);
    }

    /** Null runs of 36 paired standard normal differences, seed 101001; the share that cross a boundary of {@code bounds} at any look. */
    private static double[] typeI(int runs, double[]... boundSets) {
        var rng = new Random(101001);
        int[] hits = new int[boundSets.length];
        double[] x = new double[36];
        for (int run = 0; run < runs; run++) {
            for (int i = 0; i < 36; i++) x[i] = rng.nextGaussian();
            for (int s = 0; s < boundSets.length; s++) {
                for (int k = 0; k < 4; k++) {
                    if (Math.abs(KitSequential.pairedT(x, LOOKS[k])) >= boundSets[s][k]) {
                        hits[s]++;
                        break;
                    }
                }
            }
        }
        double[] out = new double[hits.length];
        for (int s = 0; s < out.length; s++) out[s] = (double) hits[s] / runs;
        return out;
    }

    @Test
    void theStoredMultipliersGiveTypeIAtMostPointOhFiveOhSevenOverAMillionNullRuns() {
        // 3 Monte Carlo standard errors at 0.05 are 3 x 0.000218; R12's run gives 0.0498
        var rates = typeI(1_000_000, T_BOUND, new double[] {4.158, 2.941, 2.429, 2.017});
        assertTrue(rates[0] <= 0.05 + 3 * 0.000218, "type I with the stored multipliers: " + rates[0]);
        assertTrue(rates[0] > 0.0485, "the simulation does cross: " + rates[0]);
        // the test can fail: normal-scale boundaries used on t statistics give 0.069 (R12)
        assertTrue(rates[1] > 0.06, "normal-scale boundaries on t statistics: " + rates[1]);
        assertEquals(T_BOUND[3], 2.107);
    }

    @Test
    void theCrossingLookIsTheFirstLookAtOrBeyondTheBoundaryInEitherDirection() {
        double[] x = new double[36];
        // 8 values with mean 1 and sd 0.1: t = 28 at look 1
        for (int i = 0; i < 8; i++) x[i] = 1 + (i % 2 == 0 ? .1 : -.1);
        assertEquals(1, KitSequential.firstCrossing(x));
        for (int i = 0; i < 8; i++) x[i] = -x[i];
        assertEquals(1, KitSequential.firstCrossing(x));
        assertEquals(0, KitSequential.firstCrossing(new double[36]));
    }

    // ------------------------------------------------------------------ futility

    @Test
    void conditionalPowerEqualsTheClosedFormHandValue() {
        // t = 1, n = 16: f = 4/9, sqrt f = 2/3, 1 - f = 5/9. Numerator 2.017 - 2/3 - 2.928 x 5/9 = -0.276333...; over sqrt(5/9) = 0.745356 is -0.370740;
        // CP = 1 - Phi(-0.370740) = Phi(0.370740) = 0.644584 (scipy.stats.norm.sf, stored below)
        assertEquals(0.6445844291143481, KitSequential.conditionalPower(1.0, 16), 1e-6);
        assertEquals(0.5111406151863572, KitSequential.conditionalPower(-0.5, 8), 1e-6);
        assertEquals(0.847403849544166, KitSequential.conditionalPower(2.0, 24), 1e-6);
        assertEquals(0.6160757264569505, KitSequential.conditionalPower(0, 8), 1e-6);
        // the arithmetic itself, written out
        double f = 16 / 36., num = 2.017 - 1.0 * Math.sqrt(f) - 2.928 * (1 - f);
        assertEquals(-0.276333, num, 1e-6);
        assertEquals(-0.370740, num / Math.sqrt(1 - f), 1e-6);
    }

    // ------------------------------------------------------------------ per-contrast stopping

    private static State[] und() { return new State[] {State.UND, State.UND, State.UND}; }

    @Test
    void contrastsStopAtTheirOwnBoundariesAndFutilityTouchesOnlyUndecidedOnesOnAScriptedSequence() {
        // look 1 (n = 8, boundary 9.399): gain(0) crosses; gain(0)-gain(30) at 1.0 and gain(30)-gain(60) at -0.3 stay in play (CP 0.64 and 0.55 at n = 8)
        var l1 = KitSequential.look(und(), new double[] {9.5, 1.0, -0.3}, 0);
        assertArrayEquals(new State[] {State.MET, State.UND, State.UND}, l1.states());
        assertFalse(l1.stop());
        assertTrue(Double.isNaN(l1.cp()[0]), "a contrast that just crossed is not tested for futility");
        assertEquals(KitSequential.conditionalPower(1.0, 8), l1.cp()[1], 1e-12);
        assertEquals(KitSequential.conditionalPower(-0.3, 8), l1.cp()[2], 1e-12);
        // look 2 (n = 16, boundary 3.493): gain(0)'s t is scripted far below the lower boundary and must be ignored; the second contrast crosses; the third's CP is below 0.10
        var l2 = KitSequential.look(l1.states(), new double[] {-50, 3.6, -2.0}, 1);
        assertArrayEquals(new State[] {State.MET, State.MET, State.FUT}, l2.states());
        assertTrue(l2.stop());
        assertFalse(l2.met());
        assertTrue(Double.isNaN(l2.cp()[0]) && Double.isNaN(l2.cp()[1]), "decided contrasts have no futility reading");
        assertEquals(0.0104, l2.cp()[2], 5e-4);
        assertTrue(l2.cp()[2] < KitSequential.CP_FLOOR);
    }

    @Test
    void reversalEndsC2bAndOnlyTheLastLookMakesAnUndecidedContrastNotMet() {
        var rev = KitSequential.look(und(), new double[] {0, -9.5, 0}, 0);
        assertArrayEquals(new State[] {State.UND, State.REV, State.UND}, rev.states());
        assertTrue(rev.stop());
        assertFalse(rev.met());
        // at n = 24 (boundary 2.625) t = 2.0 is undecided; at n = 36 (2.107) the same t is not met
        var l3 = KitSequential.look(und(), new double[] {2.0, 2.0, 2.0}, 2);
        assertArrayEquals(und(), l3.states());
        assertFalse(l3.stop());
        var l4 = KitSequential.look(l3.states(), new double[] {2.0, 2.2, -2.2}, 3);
        assertArrayEquals(new State[] {State.NOT_MET, State.MET, State.REV}, l4.states());
        assertTrue(l4.stop());
        assertTrue(Double.isNaN(l4.cp()[0]), "no futility at the last look");
        var all = KitSequential.look(und(), new double[] {2.2, 2.3, 9}, 3);
        assertTrue(all.met() && all.stop());
        // a t exactly on the boundary is a crossing
        assertEquals(State.MET, KitSequential.look(und(), new double[] {T_BOUND[1], 0, 0}, 1).states()[0]);
        assertEquals(State.REV, KitSequential.look(und(), new double[] {-T_BOUND[1], 0, 0}, 1).states()[0]);
    }

    @Test
    void futilityBelowZeroPointOneStopsAndAtOrAboveItDoesNot() {
        // n = 24: find t where CP crosses 0.10 by bisection on the production function, then probe both sides through look()
        double lo = -3, hi = 3;
        for (int i = 0; i < 100; i++) {
            double mid = (lo + hi) / 2;
            if (KitSequential.conditionalPower(mid, 24) < KitSequential.CP_FLOOR) lo = mid;
            else hi = mid;
        }
        assertEquals(State.FUT, KitSequential.look(und(), new double[] {lo - 1e-6, 0, 0}, 2).states()[0]);
        assertEquals(State.UND, KitSequential.look(und(), new double[] {hi + 1e-6, 2, 2}, 2).states()[0]);
    }

    @Test
    void armsAreDroppedWhenNoUndecidedContrastNeedsThem() {
        assertArrayEquals(new boolean[] {true, true, true}, KitSequential.armsNeeded(und()));
        assertArrayEquals(new boolean[] {true, true, true}, KitSequential.armsNeeded(new State[] {State.MET, State.UND, State.UND}));
        assertArrayEquals(new boolean[] {false, true, true}, KitSequential.armsNeeded(new State[] {State.MET, State.MET, State.UND}));
        assertArrayEquals(new boolean[] {true, true, false}, KitSequential.armsNeeded(new State[] {State.UND, State.UND, State.MET}));
        assertArrayEquals(new boolean[] {true, false, false}, KitSequential.armsNeeded(new State[] {State.UND, State.MET, State.MET}));
        assertArrayEquals(new boolean[] {false, false, false}, KitSequential.armsNeeded(new State[] {State.MET, State.MET, State.MET}));
    }

    // ------------------------------------------------------------------ ANCOVA diagnostic

    @Test
    void theAdjustedMeanAndItsIntervalEqualAnIndependentLeastSquaresSolveToSixDigits() {
        // numpy.linalg.lstsq on [1, s - 0.20, c - 3.4] and scipy.stats.t.ppf(.975, 9); the data are numpy's default_rng(20261211), rounded to 6 places
        double[] y = {0.008625, 0.017924, 0.008473, 0.016788, 0.010523, 0.014677, 0.003598, 0.011553, 0.020927, 0.020841, 0.002949, 0.010121};
        double[] s = {0.161067, 0.155584, 0.271439, 0.27496, 0.110628, 0.201255, 0.124735, 0.11874, 0.279406, 0.284978, 0.103005, 0.228889};
        double[] c = {1, 2, 3, 5, 1, 2, 5, 4, 2, 4, 5, 3};
        var a = KitSequential.ancova(y, s, c, 0.20, 3.4);
        assertEquals(0.012292243645033698, a.adjusted(), 1e-9);
        assertEquals(0.009046423480999082, a.lo(), 1e-9);
        assertEquals(0.015538063809068314, a.hi(), 1e-9);
        assertEquals(9, a.df());
        assertEquals(0.0542075, a.coefficients()[1], 1e-7);
        assertEquals(-0.00108335, a.coefficients()[2], 1e-8);
    }

    @Test
    void theCovariatesPopulationMeanIsTheStoredOneAndTheRecipeGeneratorRunsNoCircuit() {
        // strength is U[0.10, 0.30]
        assertEquals(0.20, KitSequential.STRENGTH_MEAN);
        var rc = LaminartC2bRedraw.recipe(LaminartC2bRedraw.ORIGINAL, LaminartCapability.rng(2001, 0));
        double[] cov = KitSequentialRun.covariates(LaminartC2bRedraw.ORIGINAL, 2001, 0);
        assertEquals(rc.strength(), cov[0]);
        assertTrue(cov[1] >= 0 && cov[1] <= rc.distractors().length);
        assertTrue(KitSequential.DISTRACTOR_COUNT_MEAN_ORIGINAL > 0 && KitSequential.DISTRACTOR_COUNT_MEAN_ORIGINAL < LaminartC2bRedraw.ORIGINAL.distN());
    }

    /** Recomputes the stored mean: 10^5 draws of the c2b3 recipe generator (seed 101001), distractor centres within 12 cells of a path centre. */
    @Tag("slow")
    @Test
    void theStoredDistractorCountMeanIsTenToTheFifthDrawsOfTheRecipeGenerator() {
        double mean = IntStream.range(0, 100_000).parallel().mapToDouble(i -> KitSequentialRun.covariates(LaminartC2bRedraw.ORIGINAL, 101001, i)[1]).average().orElse(Double.NaN);
        System.out.println("distractor count mean over 1e5 draws: " + mean);
        assertEquals(KitSequential.DISTRACTOR_COUNT_MEAN_ORIGINAL, mean, 1e-9); // a sum of integers over 10^5: exact at five places
    }

    // ------------------------------------------------------------------ file format

    @Test
    void aValueIsWrittenWithNineSignificantDigitsAndRoundTripsAFloat() {
        var rng = new Random(5);
        for (int i = 0; i < 2000; i++) {
            float f = (float) ((rng.nextDouble() - .5) * Math.pow(10, rng.nextInt(12) - 6));
            assertEquals(f, (float) KitSequentialRun.parse(KitSequentialRun.fmt(f)));
        }
        assertEquals("1.23456789", KitSequentialRun.fmt(1.23456789));
        assertEquals("NR", KitSequentialRun.fmt(KitSequentialRun.NOT_RUN));
        assertTrue(KitSequentialRun.notRun(KitSequentialRun.parse("NR")));
        assertFalse(KitSequentialRun.notRun(Double.NaN), "a computed NaN is not a dropped arm");
        assertFalse(KitSequentialRun.notRun(KitSequentialRun.parse("NaN")));
        assertEquals("NaN", KitSequentialRun.fmt(Double.NaN));
    }

    @Test
    void aRowRoundTripsWithItsDroppedArms() {
        var lay = KitSequentialRun.c2bLayout(2);
        double[] row = new double[lay.width()];
        for (int i = 0; i < row.length; i++) row[i] = (i % 5 == 0) ? KitSequentialRun.NOT_RUN : Math.PI * (i + 1) * 1e-3;
        double[] back = lay.decode(lay.encode(row));
        for (int i = 0; i < row.length; i++) assertEquals(KitSequentialRun.notRun(row[i]), KitSequentialRun.notRun(back[i]), "value " + i);
        assertEquals(lay.encode(back), lay.encode(lay.decode(lay.encode(back))), "the text is a fixed point");
        assertTrue(lay.encode(row).contains(" NR "));
        assertThrows(Refused.class, () -> lay.decode("gainV2 1 2"));
        assertThrows(Refused.class, () -> lay.decode(lay.encode(row) + " 7"));
        assertThrows(Refused.class, () -> lay.decode(lay.encode(row).replace("deltaV2", "delta")));
    }

    // ------------------------------------------------------------------ C2b durability, on scripted settles

    static final Setting K2 = LaminartCapability.parse("scripted");

    /** A deterministic stand-in for LaminartC2bRedraw.one: gains of about 0.05, 0.02 and 0 at beta 0, 30, 60 with noise, so contrasts settle at different looks. */
    static final class Script implements KitSequentialRun.JobSource {
        final AtomicInteger calls = new AtomicInteger();
        final List<int[]> seen = java.util.Collections.synchronizedList(new ArrayList<>());
        volatile java.util.function.Predicate<int[]> failOn = j -> false;
        final double[] gain;
        final double noise;

        Script(double[] gain, double noise) {
            this.gain = gain;
            this.noise = noise;
        }

        @Override
        public double[] job(int stim, int beta, boolean staggered) {
            if (failOn.test(new int[] {stim, beta, staggered ? 1 : 0})) throw new IllegalStateException("stopped at stimulus " + stim + " beta " + beta);
            calls.incrementAndGet();
            seen.add(new int[] {stim, beta, staggered ? 1 : 0});
            var rng = new Random(stim * 31L + beta * 7L + 1000);
            double common = .1 + .01 * rng.nextGaussian();
            double eff = staggered ? 0 : gain[beta] + noise * new Random(stim * 131L + beta * 17L).nextGaussian();
            double v2 = common + eff;
            return new double[] {v2, 0.5 * v2, 0.3 + 0.001 * stim, 0.2 + 0.0001 * stim, 0.01 * (beta + 1) + eff, 0.02 * (beta + 1) - eff};
        }
    }

    static KitSequentialRun.Covariates cov() { return i -> new double[] {.1 + .2 * ((i * 37 % 100) / 100.), (i * 7) % 6}; }

    static com.hellblazer.lamina.cortical.laminart.LaminartCapability.Report c2b(Path file, KitSequentialRun.JobSource src, double r) {
        return KitSequentialRun.c2b(file, "c2b3", "scripted", K2, 2001, r, 4, src, cov(), 3.4);
    }

    /**
     * The V2 ratio r the scripted runs are given. The go/no-go (Step 10) compares E = r g0 with 0.488 s_hat, and the scripts' noise (0.03) makes
     * s_hat about 0.04, so r = 2 lets look 1 continue and these tests reach the later looks; the go/no-go itself is in KitSequentialLookOneTest.
     */
    private static final double R_GO = 2.0;

    private static final double[] GAINS = {0.05, 0.02, 0.0};
    private static final double NOISE = .03;

    private static String read(Path p) throws IOException { return Files.readString(p); }

    @Test
    void theScriptReachesLaterLooksAndDropsArmsSoTheDurabilityTestsAreNotVacuous() throws IOException {
        var f = dir.resolve("a.txt");
        var script = new Script(GAINS, NOISE);
        var rep = c2b(f, script, R_GO);
        String text = read(f);
        assertTrue(text.startsWith("HEADER measure=c2b3 setting="));
        assertTrue(text.lines().findFirst().orElseThrow().endsWith(" seed=2001 r=2.00000000 rule=sequential"), text.lines().findFirst().orElseThrow());
        long decisions = text.lines().filter(l -> l.startsWith("DECISION ")).count();
        assertTrue(decisions >= 3, "looks reached: " + decisions);
        assertTrue(text.lines().anyMatch(l -> l.startsWith("PARTIAL c2b3 look=1 n=8 ")));
        assertTrue(text.lines().anyMatch(l -> l.startsWith("SAMPLE c2b3 ") && l.contains(" NR ")), "an arm was dropped");
        assertTrue(text.lines().anyMatch(l -> l.startsWith("  gain0 ") && l.contains("ANCOVA")));
        assertTrue(text.lines().anyMatch(l -> l.startsWith("DONE c2b3")));
        assertEquals(text, rep.sb.toString(), "the report is the file");
        // the dropped arms were not run
        int fullCost = 6 * LOOKS[(int) decisions - 1];
        assertTrue(script.calls.get() < fullCost, "settles " + script.calls.get() + " against " + fullCost + " without dropping");
    }

    @Test
    void aRunStoppedAfterLookOneResumesToTheFileOfAnUninterruptedRun() throws IOException {
        var whole = dir.resolve("whole.txt");
        var s0 = new Script(GAINS, NOISE);
        c2b(whole, s0, R_GO);
        var f = dir.resolve("stopped.txt");
        var s1 = new Script(GAINS, NOISE);
        s1.failOn = j -> j[0] >= LOOKS[0]; // look 2's first stimulus
        assertThrows(RuntimeException.class, () -> c2b(f, s1, R_GO));
        var partial = read(f);
        assertTrue(partial.lines().anyMatch(l -> l.startsWith("DECISION c2b3 look=1 ")), "look 1 was appended before the stop");
        assertFalse(partial.lines().anyMatch(l -> l.startsWith("DECISION c2b3 look=2 ")));
        assertEquals(8, partial.lines().filter(l -> l.startsWith("SAMPLE ")).count());
        var s2 = new Script(GAINS, NOISE);
        var rep = c2b(f, s2, R_GO);
        assertEquals(read(whole), read(f));
        assertEquals(read(whole), rep.sb.toString());
        assertTrue(s2.seen.stream().noneMatch(j -> j[0] < LOOKS[0]), "look 1's stimuli were not run again");
        assertTrue(s2.calls.get() < s0.calls.get());
        assertEquals(s0.calls.get(), s1.calls.get() + s2.calls.get(), "settles split between the two runs add to the uninterrupted run's");
    }

    @Test
    void aRunStoppedAfterLookOnesZeroDegreeArmsResumesAtTheThirtyAndSixtyArms() throws IOException {
        var whole = dir.resolve("whole.txt");
        c2b(whole, new Script(GAINS, NOISE), R_GO);
        var f = dir.resolve("partial.txt");
        var s1 = new Script(GAINS, NOISE);
        s1.failOn = j -> j[1] != 0;
        assertThrows(RuntimeException.class, () -> c2b(f, s1, R_GO));
        var lines = read(f).lines().toList();
        assertTrue(lines.get(lines.size() - 1).startsWith("PARTIAL c2b3 look=1 n=8 g0="), lines.get(lines.size() - 1));
        assertEquals(8, lines.stream().filter(l -> l.startsWith("PART0 ")).count());
        assertEquals(0, lines.stream().filter(l -> l.startsWith("SAMPLE ")).count());
        var s2 = new Script(GAINS, NOISE);
        c2b(f, s2, R_GO);
        assertEquals(read(whole), read(f));
        assertTrue(s2.seen.stream().noneMatch(j -> j[0] < LOOKS[0] && j[1] == 0), "the 0-degree arms of look 1 were not run again");
        assertTrue(s2.seen.stream().anyMatch(j -> j[0] < LOOKS[0] && j[1] == 1));
    }

    @Test
    void theFileCutAtAnyLineOrMidLineResumesToTheUninterruptedFile() throws IOException {
        // one run that ends met, one that ends not met after an arm was dropped
        for (var sc : new double[][] {{0.05, 0.02, 0.0}, {0.04, 0.02, 0.01}}) {
            var whole = dir.resolve("whole" + sc[0] + ".txt");
            c2b(whole, new Script(sc, NOISE), R_GO);
            String text = read(whole);
            var lines = text.lines().toList();
            assertTrue(lines.size() > 50, "lines " + lines.size());
            for (int cut = 1; cut < lines.size(); cut++) {
                var f = dir.resolve("cut" + sc[0] + "-" + cut + ".txt");
                String prefix = String.join("\n", lines.subList(0, cut)) + "\n";
                Files.writeString(f, prefix);
                c2b(f, new Script(sc, NOISE), R_GO);
                assertEquals(text, read(f), "cut after line " + cut);
                // the same with the next line cut short (a kill during the write)
                var g = dir.resolve("torn" + sc[0] + "-" + cut + ".txt");
                Files.writeString(g, prefix + lines.get(cut).substring(0, lines.get(cut).length() / 2));
                c2b(g, new Script(sc, NOISE), R_GO);
                assertEquals(text, read(g), "torn after line " + cut);
            }
        }
    }

    @Test
    void aFinishedFileResumesWithNoSettlesAndNoChange() throws IOException {
        var f = dir.resolve("done.txt");
        c2b(f, new Script(GAINS, NOISE), R_GO);
        String before = read(f);
        var s = new Script(GAINS, NOISE);
        s.failOn = j -> true;
        var rep = c2b(f, s, R_GO);
        assertEquals(before, read(f));
        assertEquals(before, rep.sb.toString());
    }

    @Test
    void aFileFromAnotherSettingSeedOrRIsRefusedAndLeftAlone() throws IOException {
        var f = dir.resolve("h.txt");
        c2b(f, new Script(GAINS, NOISE), R_GO);
        String before = read(f);
        var s = new Script(GAINS, NOISE);
        assertThrows(Refused.class, () -> KitSequentialRun.c2b(f, "c2b3", "scripted", K2, 2002, R_GO, 4, s, cov(), 3.4), "seed");
        assertThrows(Refused.class, () -> c2b(f, s, R_GO + 0.01), "r");
        assertThrows(Refused.class, () -> c2b(f, s, Double.NaN), "r absent");
        var other = LaminartCapability.parse("scripted:wp=0.5254,cg=4,lam=0.9897,tp1=0.7801,gam=0.2582");
        assertThrows(Refused.class, () -> KitSequentialRun.c2b(f, "c2b3", "scripted", other, 2001, R_GO, 4, s, cov(), 3.4), "setting");
        assertEquals(before, read(f), "a refused file is not changed");
        assertEquals(0, s.calls.get());
    }

    @Test
    void aFileWhoseDecisionLinesDisagreeWithTheStoredValuesIsRefused() throws IOException {
        var whole = dir.resolve("whole.txt");
        c2b(whole, new Script(GAINS, NOISE), R_GO);
        String text = read(whole);
        // a stored state changed
        String edited = text.replaceFirst("(DECISION c2b3 look=1 [^\n]*state=)UND", "$1MET");
        assertNotEquals(text, edited);
        var f = dir.resolve("e1.txt");
        Files.writeString(f, edited);
        var err = assertThrows(Refused.class, () -> c2b(f, new Script(GAINS, NOISE), R_GO));
        assertTrue(err.getMessage().contains("differs from the one re-derived"), err.getMessage());
        // a stored SAMPLE value changed
        var lines = new ArrayList<>(text.lines().toList());
        int i = 0;
        while (!lines.get(i).startsWith("SAMPLE c2b3 3 ")) i++;
        lines.set(i, lines.get(i).replaceFirst("gainV2 [^ ]+", "gainV2 0.250000000"));
        var g = dir.resolve("e2.txt");
        Files.writeString(g, String.join("\n", lines) + "\n");
        assertThrows(Refused.class, () -> c2b(g, new Script(GAINS, NOISE), R_GO));
        // a stored arm dropped where the run needs it
        lines = new ArrayList<>(text.lines().toList());
        i = 0;
        while (!lines.get(i).startsWith("SAMPLE c2b3 2 ")) i++;
        lines.set(i, lines.get(i).replaceFirst("gainV2 [^ ]+", "gainV2 NR"));
        var h = dir.resolve("e3.txt");
        Files.writeString(h, String.join("\n", lines) + "\n");
        assertThrows(Refused.class, () -> c2b(h, new Script(GAINS, NOISE), R_GO));
        // a line the run would not write
        var k = dir.resolve("e4.txt");
        Files.writeString(k, text + "SAMPLE c2b3 99 gainV2 1 2 3\n");
        assertThrows(Refused.class, () -> c2b(k, new Script(GAINS, NOISE), R_GO));
    }

    @Test
    void aReversalAtLookOneStopsC2bAndEveryArmWasRun() throws IOException {
        var f = dir.resolve("rev.txt");
        var s = new Script(new double[] {0.05, 0.2, 0.0}, .005); // gain(0) - gain(30) strongly negative
        var rep = c2b(f, s, R_GO);
        String text = read(f);
        assertEquals(1, text.lines().filter(l -> l.startsWith("DECISION ")).count());
        assertTrue(text.contains("state=REV"));
        assertTrue(text.contains("C2b scripted NOT MET"));
        assertFalse(rep.met);
        assertEquals(6 * 8, s.calls.get());
    }

    /** Every cut of the file after a line, and every torn line, resumes to the uninterrupted file; returns the uninterrupted file's text. */
    private String resumesFromEveryCut(String name, double[] sc, double noise, double r) throws IOException {
        var whole = dir.resolve(name + "-whole.txt");
        c2b(whole, new Script(sc, noise), r);
        String text = read(whole);
        var lines = text.lines().toList();
        for (int cut = 1; cut < lines.size(); cut++) {
            var f = dir.resolve(name + "-cut" + cut + ".txt");
            String prefix = String.join("\n", lines.subList(0, cut)) + "\n";
            Files.writeString(f, prefix);
            c2b(f, new Script(sc, noise), r);
            assertEquals(text, read(f), name + ": cut after line " + cut);
            var g = dir.resolve(name + "-torn" + cut + ".txt");
            Files.writeString(g, prefix + lines.get(cut).substring(0, lines.get(cut).length() / 2));
            c2b(g, new Script(sc, noise), r);
            assertEquals(text, read(g), name + ": torn after line " + cut);
        }
        return text;
    }

    @Test
    void aRunThatStopsAtGainZeroNotAboveZeroRunsTwoSettlesPerStimulusAndResumesFromEveryCut() throws IOException {
        var sc = new double[] {-0.01, 0.02, 0.0};
        var script = new Script(sc, 0.005);
        var f = dir.resolve("g0.txt");
        var rep = c2b(f, script, R_GO);
        assertEquals(2 * 8, script.calls.get(), "two settles per stimulus, not six");
        assertTrue(script.seen.stream().allMatch(j -> j[1] == 0), "only the 0-degree arms ran");
        String text = read(f);
        assertEquals(8, text.lines().filter(l -> l.startsWith("PART0 ")).count());
        assertEquals(0, text.lines().filter(l -> l.startsWith("SAMPLE ")).count());
        assertTrue(text.lines().anyMatch(l -> l.startsWith("PARTIAL c2b3 look=1 n=8 ") && l.endsWith("gain0=NOT_ABOVE_ZERO")));
        assertTrue(text.lines().anyMatch(l -> l.startsWith("DECISION c2b3 look=1 n=8 | gain0 t=") && l.contains("state=NOT_ABOVE_ZERO") && l.contains("| gain0-30 state=NOT_RUN | gain30-60 state=NOT_RUN")), text);
        assertTrue(text.contains("gain(0) not above zero at look 1 (n = 8)"));
        assertFalse(text.contains("state=REV"));
        assertTrue(text.lines().anyMatch(l -> l.startsWith("  gain0-30  not run")) && text.lines().anyMatch(l -> l.startsWith("  gain30-60 not run")), text);
        assertTrue(text.contains("C2b scripted NOT MET"));
        assertFalse(rep.met);
        assertEquals(text, resumesFromEveryCut("g0stop", sc, 0.005, R_GO));
    }

    @Test
    void aRunThatStopsAtAGainZeroLowerCrossingIsAReversalWithTheOtherArmsNotRunAndResumesFromEveryCut() throws IOException {
        var sc = new double[] {-0.2, 0.02, 0.0};
        var script = new Script(sc, 0.005);
        var rep = c2b(dir.resolve("g0rev.txt"), script, R_GO);
        assertEquals(2 * 8, script.calls.get());
        String text = read(dir.resolve("g0rev.txt"));
        assertTrue(text.lines().anyMatch(l -> l.startsWith("PARTIAL ") && l.endsWith("gain0=REV")));
        assertTrue(text.contains("reversal: gain(0) at look 1 (n = 8)"));
        assertFalse(text.contains("not above zero"));
        assertFalse(rep.met);
        assertEquals(text, resumesFromEveryCut("g0rev", sc, 0.005, R_GO));
    }

    @Test
    void aRunThatFailsTheGoNoGoIsNotRunAtAdequatePowerWithItsNumbersAndResumesFromEveryCut() throws IOException {
        double r = 0.01; // E = 0.0005 against MDE_1 of about 0.02
        var script = new Script(GAINS, NOISE);
        var f = dir.resolve("nogo.txt");
        var rep = c2b(f, script, r);
        assertEquals(6 * 8, script.calls.get(), "every arm of look 1 had run when the screen was applied");
        String text = read(f);
        var gonogo = text.lines().filter(l -> l.startsWith("GONOGO c2b3 look=1 n=8 ")).toList();
        assertEquals(1, gonogo.size());
        assertTrue(gonogo.get(0).endsWith("result=NO_GO"), gonogo.get(0));
        assertTrue(text.contains("not run at adequate power"));
        assertTrue(text.lines().anyMatch(l -> l.startsWith("  C2b not run at adequate power: g0 ") && l.contains(", r 0.0100000000, E ") && l.contains(", s_hat ") && l.contains(", MDE_1 ")), text);
        assertEquals(1, text.lines().filter(l -> l.startsWith("DECISION ")).count());
        assertTrue(text.contains("C2b scripted NOT RUN AT ADEQUATE POWER (no verdict)"));
        assertFalse(text.contains("C2b scripted NOT MET"), "the go/no-go is not a not-met verdict");
        assertFalse(rep.met);
        assertFalse(text.contains("state=NOT_RUN"), "the contrasts' arms ran");
        assertEquals(text, resumesFromEveryCut("nogo", GAINS, NOISE, r));
        // the same data with a larger r passes the screen and goes on
        var go = c2b(dir.resolve("go.txt"), new Script(GAINS, NOISE), R_GO);
        assertTrue(read(dir.resolve("go.txt")).lines().anyMatch(l -> l.startsWith("GONOGO c2b3 ") && l.endsWith("result=GO")));
        assertTrue(read(dir.resolve("go.txt")).lines().filter(l -> l.startsWith("DECISION ")).count() > 1);
    }

    @Test
    void aFileWhoseGoNoGoLineWasEditedIsRefusedAndAnAbsentRIsRefusedBeforeAnythingIsWritten() throws IOException {
        var whole = dir.resolve("nogo-whole.txt");
        c2b(whole, new Script(GAINS, NOISE), 0.01);
        var edited = dir.resolve("nogo-edited.txt");
        Files.writeString(edited, read(whole).replace("result=NO_GO", "result=GO"));
        assertThrows(Refused.class, () -> c2b(edited, new Script(GAINS, NOISE), 0.01));
        var fresh = dir.resolve("never.txt");
        assertThrows(Refused.class, () -> c2b(fresh, new Script(GAINS, NOISE), Double.NaN));
        assertFalse(Files.exists(fresh), "no header was written for a run that cannot be decided");
    }

    // ------------------------------------------------------------------ pass proportions, on scripted samplers

    private static List<KitSequentialRun.Family> families(AtomicInteger calls, int[] failAt, double[] passRate) {
        var out = new ArrayList<KitSequentialRun.Family>();
        String[] names = {"speckle", "strip", "offset", "decay"};
        var lay = new Layout(new String[] {"pass", "endMax", "t", "conv"}, new int[] {1, 1, 1, 1});
        for (int f = 0; f < 4; f++) {
            final int fam = f;
            out.add(new KitSequentialRun.Family(names[f], lay, r -> (int) r[0], idx -> {
                var rows = new ArrayList<double[]>();
                for (int i : idx) {
                    if (fam == failAt[0] && i >= failAt[1]) throw new IllegalStateException("stopped in " + names[fam] + " at " + i);
                    calls.incrementAndGet();
                    var rng = new Random(fam * 1000L + i);
                    rows.add(new double[] {rng.nextDouble() < passRate[fam] ? 1 : 0, rng.nextDouble(), 100 + i, 1});
                }
                return rows;
            }));
        }
        return out;
    }

    @Test
    void passProportionsCurtailAFailureEarlyAndAPassNeedsThirtySixAndResumeAfterLookOneMatches() throws IOException {
        double[] rate = {1.0, 0.95, 0.2, 1.0};
        var whole = dir.resolve("c1whole.txt");
        var c0 = new AtomicInteger();
        var rep = KitSequentialRun.c1(whole, K2, 1, families(c0, new int[] {-1, 0}, rate));
        String text = read(whole);
        assertTrue(text.contains("DECISION c1 speckle look=4 n=36 pass=36 state=MET"));
        assertTrue(text.lines().anyMatch(l -> l.startsWith("DECISION c1 offset ") && l.endsWith("state=NOT_MET")));
        // the failing family stopped before 36 stimuli, the others did not
        long offsetSamples = text.lines().filter(l -> l.startsWith("SAMPLE c1 offset ")).count();
        assertTrue(offsetSamples < 36 && offsetSamples >= 8, "offset samples " + offsetSamples);
        assertEquals(36, text.lines().filter(l -> l.startsWith("SAMPLE c1 speckle ")).count());
        assertTrue(text.contains("C1 NOT MET"));
        assertFalse(rep.met);
        // stopped inside the strip family's look 1 (after speckle's four looks), resumed
        var f = dir.resolve("c1stopped.txt");
        var c1 = new AtomicInteger();
        assertThrows(RuntimeException.class, () -> KitSequentialRun.c1(f, K2, 1, families(c1, new int[] {1, 0}, rate)));
        assertTrue(read(f).contains("DECISION c1 speckle look=4 "));
        var c2 = new AtomicInteger();
        KitSequentialRun.c1(f, K2, 1, families(c2, new int[] {-1, 0}, rate));
        assertEquals(text, read(f));
        assertEquals(c0.get(), c1.get() + c2.get());
        // stopped after look 1 of the strip family (8 stimuli appended) and resumed
        var g = dir.resolve("c1look1.txt");
        var c3 = new AtomicInteger();
        assertThrows(RuntimeException.class, () -> KitSequentialRun.c1(g, K2, 1, families(c3, new int[] {1, 8}, rate)));
        assertTrue(read(g).contains("DECISION c1 strip look=1 n=8 "));
        KitSequentialRun.c1(g, K2, 1, families(new AtomicInteger(), new int[] {-1, 0}, rate));
        assertEquals(text, read(g));
    }

    @Test
    void anotherMeasureBlockSharesTheFileButAnotherSeedOnTheSameMeasureIsRefused() throws IOException {
        var f = dir.resolve("two.txt");
        double[] rate = {1, 1, 1, 1};
        KitSequentialRun.c1(f, K2, 1, families(new AtomicInteger(), new int[] {-1, 0}, rate));
        c2b(f, new Script(GAINS, NOISE), R_GO);
        String both = read(f);
        assertEquals(2, both.lines().filter(l -> l.startsWith("HEADER ")).count());
        // both resume with nothing to do
        var c = new AtomicInteger();
        KitSequentialRun.c1(f, K2, 1, families(c, new int[] {-1, 0}, rate));
        var s = new Script(GAINS, NOISE);
        s.failOn = j -> true;
        c2b(f, s, R_GO);
        assertEquals(0, c.get());
        assertEquals(both, read(f));
        assertThrows(Refused.class, () -> KitSequentialRun.c1(f, K2, 2, families(new AtomicInteger(), new int[] {-1, 0}, rate)));
        // an incomplete last block blocks starting another measure
        var g = dir.resolve("blocked.txt");
        var s2 = new Script(GAINS, NOISE);
        s2.failOn = j -> j[0] >= 8;
        assertThrows(RuntimeException.class, () -> c2b(g, s2, R_GO));
        assertThrows(Refused.class, () -> KitSequentialRun.c1(g, K2, 1, families(new AtomicInteger(), new int[] {-1, 0}, rate)));
    }

    // ------------------------------------------------------------------ the default rule

    @Test
    void theDefaultRuleIsTheKitsAndTheSequentialRuleIsSelectable() {
        assertFalse(LaminartCapabilityKit.sequential("c2b3", "kit"));
        assertFalse(LaminartCapabilityKit.sequential("c2b3", null));
        for (String m : new String[] {"c1", "c2a", "c2b2", "c2b3"}) assertTrue(LaminartCapabilityKit.sequential(m, "sequential"), m);
        for (String m : new String[] {"c3", "c4", "c2b"}) assertFalse(LaminartCapabilityKit.sequential(m, "sequential"), m + " keeps the kit's rule");
        assertThrows(IllegalArgumentException.class, () -> LaminartCapabilityKit.measure("c3", K2, 1, 1, "bogus", Double.NaN, null));
    }

    /** The c2b3 K = 2 record's setting, as the record's header prints it. */
    static final String RECORD_SPEC = "core5-cg4:wp=0.5254,cg=4,lam=0.9897,tp1=0.7801,gam=0.2582";

    @Test
    void theRecordsSettingIsTheOneTheSpecParsesTo() throws IOException {
        var record = Path.of("docs/laminart/capability/out/c2b3-core5-cg4.txt");
        String header = Files.readAllLines(record).stream().filter(l -> l.startsWith("C2b redraw, original")).findFirst().orElseThrow();
        assertTrue(header.contains("setting " + LaminartCapability.parse(RECORD_SPEC) + ", seed 2001"), header);
    }

    /**
     * The default rule reproduces the K = 2 record docs/laminart/capability/out/c2b3-core5-cg4.txt (seed 2001, n = 12): the 12 SAMPLE rows and the
     * three intervals, exactly. Runs the kit's circuit (about ten minutes on lab-m): {@code lab-remote -c lab-m -- ./mvnw test -Dtest=KitSequentialTest -Dsurefire.excludedGroups=none}.
     */
    @Tag("slow")
    @Test
    void theDefaultRuleReproducesTheC2b3KTwoRecordExactly() throws IOException {
        var record = Files.readAllLines(Path.of("docs/laminart/capability/out/c2b3-core5-cg4.txt"));
        var rep = LaminartCapabilityKit.measure("c2b3", LaminartCapability.parse(RECORD_SPEC), 2001, Math.max(2, Runtime.getRuntime().availableProcessors()),
                                                LaminartCapabilityKit.RULE_KIT, Double.NaN, null);
        var got = rep.sb.toString().lines().toList();
        var wantSamples = record.stream().filter(l -> l.startsWith("SAMPLE c2b3 ")).toList();
        var gotSamples = got.stream().filter(l -> l.startsWith("SAMPLE c2b3 ")).toList();
        assertEquals(12, wantSamples.size());
        assertEquals(wantSamples, gotSamples);
        var wantIntervals = record.stream().filter(l -> l.startsWith("  gain(0) ") || l.startsWith("  beta ")).toList();
        assertEquals(4, wantIntervals.size());
        assertEquals(wantIntervals, got.stream().filter(l -> l.startsWith("  gain(0) ") || l.startsWith("  beta ")).toList());
        assertEquals(record.stream().filter(l -> l.startsWith("C2b redraw (original")).toList(), got.stream().filter(l -> l.startsWith("C2b redraw (original")).toList());
    }

    /**
     * The production wiring on the kit's circuit: the sequential rule at K = 2 on the record's setting and seed, stopped after look 1's 0-degree arms
     * (the file cut at its PARTIAL line) and resumed to the uninterrupted file. Slow: look 1 alone is 48 settles.
     */
    @Tag("slow")
    @Test
    void theSequentialRuleOnTheKitCircuitResumesAfterTheZeroDegreeArms() throws IOException {
        var st = LaminartCapability.parse(RECORD_SPEC);
        int threads = Math.max(2, Runtime.getRuntime().availableProcessors());
        var whole = dir.resolve("kit-whole.txt");
        LaminartCapabilityKit.measure("c2b3", st, 2001, threads, LaminartCapabilityKit.RULE_SEQUENTIAL, R_GO, whole);
        String text = read(whole);
        var lines = text.lines().toList();
        int partial = 0;
        while (!lines.get(partial).startsWith("PARTIAL ")) partial++;
        var f = dir.resolve("kit-cut.txt");
        Files.writeString(f, String.join("\n", lines.subList(0, partial + 1)) + "\n");
        var calls = new AtomicInteger();
        var counting = (KitSequentialRun.JobSource) (i, b, s) -> {
            calls.incrementAndGet();
            assertNotEquals(0, i < 8 ? b : 1, "a 0-degree arm of look 1 was run again");
            return LaminartC2bRedraw.one(LaminartC2bRedraw.ORIGINAL, st, 2001, i, b, s);
        };
        KitSequentialRun.c2b(f, "c2b3", LaminartC2bRedraw.ORIGINAL.name(), st, 2001, R_GO, threads, counting, i -> KitSequentialRun.covariates(LaminartC2bRedraw.ORIGINAL, 2001, i),
                             KitSequential.DISTRACTOR_COUNT_MEAN_ORIGINAL);
        assertEquals(text, read(f));
        assertTrue(calls.get() >= 32);
    }
}
