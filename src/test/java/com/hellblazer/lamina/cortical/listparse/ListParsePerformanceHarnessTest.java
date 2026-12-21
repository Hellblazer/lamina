// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.listparse.ListParsePerformanceHarness.Ci;
import com.hellblazer.lamina.cortical.listparse.ListParsePerformanceHarness.Condition;
import com.hellblazer.lamina.cortical.listparse.ListParsePerformanceHarness.Trial;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Each capability measure of lamina-eka (P1 to P4) must be able to fail: the pure scorers on sequences built to fail
 * them, and the circuit under a control that should break it. The sampled study itself is in the harness's main and
 * its record in docs/list-parse/performance/.
 */
class ListParsePerformanceHarnessTest {

    static Trial trial(int[] list, int[] performed) {
        float[] times = new float[performed.length];
        for (int i = 0; i < times.length; i++) times[i] = 3f + 8f * i;
        return new Trial(list, performed, times);
    }

    @Test
    void cellAndBatchSeedsMatchTheLegacyStream() {
        var quiet = new Condition("quiet", MotorParams.working(), 4, 0f, 2_016).withRepeats(1);
        var noisy = new Condition("noisy", MotorParams.working(), 5, .015f, 2_016).withRepeats(1);
        long quietSeed = ListParsePerformanceHarness.cellSeed(20261212L, quiet);
        long noisySeed = ListParsePerformanceHarness.cellSeed(20261212L, noisy);
        assertEquals(-1_179_709_663_656_001_968L, quietSeed);
        assertEquals(-8_697_477_461_130_176_059L, noisySeed);
        assertEquals(-8_126_638_225_385_670_056L, ListParsePerformanceHarness.batchSeed(quietSeed, 0));
        assertEquals(8_101_698_714_334_706_598L, ListParsePerformanceHarness.batchSeed(quietSeed, 1));
        assertEquals(-3_922_433_563_969_295_936L, ListParsePerformanceHarness.batchSeed(noisySeed, 0));
        assertEquals(28_741_467_860_518_323L, ListParsePerformanceHarness.batchSeed(noisySeed, 15));
    }

    @Test
    void wilsonMatchesLegacyBitsAtFixedAndSequentialLooks() {
        for (long n : new long[] {1, 96, 480, 2_016, 3_000_000_000L}) {
            for (long k : new long[] {0, n / 2, n - 1, n}) {
                assertWilsonBits(k, n, 1.959964, ListParsePerformanceHarness.wilson(k, n));
                for (double z : ListParsePerformanceHarness.lookZ(2_016)) {
                    assertWilsonBits(k, n, z, ListParsePerformanceHarness.wilson(k, n, z));
                }
            }
        }
        Ci empty = ListParsePerformanceHarness.wilson(0, 0);
        assertTrue(Double.isNaN(empty.estimate()));
        assertTrue(Double.isNaN(empty.lo()));
        assertTrue(Double.isNaN(empty.hi()));
    }

    private static void assertWilsonBits(long k, long n, double z, Ci actual) {
        double p = (double) k / n, z2 = z * z;
        double centre = (p + z2 / (2 * n)) / (1 + z2 / n);
        double half = z * Math.sqrt(p * (1 - p) / n + z2 / (4.0 * n * n)) / (1 + z2 / n);
        assertArrayEquals(new long[] {Double.doubleToRawLongBits(p), Double.doubleToRawLongBits(Math.max(0, centre - half)),
                                      Double.doubleToRawLongBits(Math.min(1, centre + half))},
                          new long[] {Double.doubleToRawLongBits(actual.estimate()), Double.doubleToRawLongBits(actual.lo()),
                                      Double.doubleToRawLongBits(actual.hi())},
                          "Wilson interval for " + k + "/" + n + ", z=" + z);
    }

    @Test
    void p1ExactOrderScorerFailsOnAnyDeviation() {
        int[] list = {3, 1, 4, 5};
        assertTrue(ListParsePerformanceHarness.exact(trial(list, new int[] {3, 1, 4, 5})));
        assertFalse(ListParsePerformanceHarness.exact(trial(list, new int[] {1, 3, 4, 5})));
        assertFalse(ListParsePerformanceHarness.exact(trial(list, new int[] {3, 1, 4})));
        assertFalse(ListParsePerformanceHarness.exact(trial(list, new int[] {3, 1, 4, 5, 3})));
    }

    @Test
    void firstPassScorerSeparatesAnOrderedListThatRepeatsFromADisorderedOne() {
        int[] list = {3, 1, 4};
        assertTrue(ListParsePerformanceHarness.firstPassExact(trial(list, new int[] {3, 1, 4, 3, 1, 4})), "in order, then again");
        assertFalse(ListParsePerformanceHarness.exact(trial(list, new int[] {3, 1, 4, 3, 1, 4})), "but not the list");
        assertFalse(ListParsePerformanceHarness.firstPassExact(trial(list, new int[] {1, 3, 4, 3, 1, 4})));
        assertFalse(ListParsePerformanceHarness.firstPassExact(trial(list, new int[] {3, 1})), "too short");
    }

    @Test
    void p3PerseverationScorerCatchesARepeatAndOnlyARepeat() {
        int[] list = {3, 1, 4, 5};
        assertTrue(ListParsePerformanceHarness.perseverated(trial(list, new int[] {3, 1, 1, 4, 5})));
        assertTrue(ListParsePerformanceHarness.perseverated(trial(list, new int[] {3, 1, 4, 5, 3, 1})));
        assertFalse(ListParsePerformanceHarness.perseverated(trial(list, new int[] {3, 1, 4})), "an omission is not a repeat");
        assertFalse(ListParsePerformanceHarness.perseverated(trial(list, new int[] {5, 4, 1, 3})), "a reversal is not a repeat");
        assertFalse(ListParsePerformanceHarness.perseverated(trial(new int[] {3, 1, 3}, new int[] {3, 1, 3})),
                    "an item presented twice may be performed twice");
        assertTrue(ListParsePerformanceHarness.perseverated(trial(new int[] {3, 1, 3}, new int[] {3, 1, 3, 3})));
    }

    @Test
    void p3StopScorerCatchesAPerformanceThatRunsOn() {
        var c = new Condition("stop", MotorParams.engineered(), 4, 0f, 1);
        float quietStart = (float) (c.endSteps() - c.cueSteps()) / ListParsePerformanceHarness.STEPS_PER_UNIT
                           - ListParsePerformanceHarness.QUIET_UNITS;
        assertFalse(ListParsePerformanceHarness.didNotStop(new Trial(new int[] {1}, new int[] {1}, new float[] {3f}), c));
        assertTrue(ListParsePerformanceHarness.didNotStop(
                new Trial(new int[] {1}, new int[] {1, 1}, new float[] {3f, quietStart + 1f}), c));
    }

    @Test
    void p2ErrorTypeCountsAndTheBowScorerAreNotVacuous() {
        var items = ListParsePerformanceHarness.itemErrors(trial(new int[] {0, 1, 2, 3, 4, 5}, new int[] {0, 2, 1, 3, 5, 4}));
        assertEquals(4, items.displaced());
        assertEquals(4, items.near());
        assertEquals(2, items.correct());
        var far = ListParsePerformanceHarness.itemErrors(trial(new int[] {0, 1, 2, 3, 4, 5}, new int[] {5, 1, 2, 3, 4, 0}));
        assertEquals(2, far.displaced());
        assertEquals(0, far.near(), "swapping the first and last is not a near transposition");
        // bowed: build accuracy curves directly from trials
        Trial[] bowedSet = new Trial[200], flatSet = new Trial[200], primacyOnly = new Trial[200];
        int[] list = {0, 1, 2, 3, 4, 5};
        for (int i = 0; i < 200; i++) {
            bowedSet[i] = trial(list, i < 190 ? new int[] {0, 9, 9, 9, 9, 5} : new int[] {9, 9, 9, 9, 9, 9});
            flatSet[i] = trial(list, new int[] {0, 1, 2, 3, 4, 5});
            primacyOnly[i] = trial(list, new int[] {0, 9, 9, 9, 9, 9});
        }
        assertTrue(ListParsePerformanceHarness.bowed(ListParsePerformanceHarness.positionAccuracy(bowedSet, 6)));
        assertFalse(ListParsePerformanceHarness.bowed(ListParsePerformanceHarness.positionAccuracy(flatSet, 6)), "flat is not bowed");
        assertFalse(ListParsePerformanceHarness.bowed(ListParsePerformanceHarness.positionAccuracy(primacyOnly, 6)), "primacy alone is not bowed");
    }

    @Test
    void p4RepeatedItemSequenceIsScoredAsExactOnlyInOrder() {
        int[] list = {0, 1, 0, 2};
        assertTrue(ListParsePerformanceHarness.exact(trial(list, new int[] {0, 1, 0, 2})));
        assertFalse(ListParsePerformanceHarness.exact(trial(list, new int[] {0, 1, 2})), "the second A is lost");
        assertFalse(ListParsePerformanceHarness.exact(trial(list, new int[] {0, 0, 1, 2})));
    }

    @Test
    void wilsonIntervalIsTheTextbookOne() {
        Ci c = ListParsePerformanceHarness.wilson(95, 100);
        assertEquals(0.95, c.estimate(), 1e-12);
        assertEquals(0.8882, c.lo(), 2e-4);
        assertEquals(0.9785, c.hi(), 2e-4);
        assertEquals(0.0, ListParsePerformanceHarness.wilson(0, 50).lo(), 1e-12);
    }

    @Test
    void nearNullMatchesAHandCountForThreeItems() {
        // permutations of 3 items: 5 non-identity; displaced positions and their displacement, summed over all six:
        // 021: pos1 d1, pos2 d1 ; 102: pos0 d1, pos1 d1 ; 120: pos0 d1, pos1 d1, pos2 d2 ; 201: pos0 d2, pos1 d1, pos2 d1 ;
        // 210: pos0 d2, pos2 d2. Displaced 2+2+3+3+2 = 12, all within 2: share 1.
        assertEquals(1.0, ListParsePerformanceHarness.nearNull(3, 1L), 1e-12);
        // 4 items: a displacement of 3 exists only as 0<->3; the share is below 1 and equals the exact count
        double s4 = ListParsePerformanceHarness.nearNull(4, 1L);
        // exact: sum over permutations of displaced positions with |d|<=2, over displaced; by counting 24 permutations
        long near = 0, displaced = 0;
        int[] perm = {0, 1, 2, 3};
        for (int a = 0; a < 4; a++) for (int b = 0; b < 4; b++) for (int c = 0; c < 4; c++) for (int d = 0; d < 4; d++) {
            int[] q = {a, b, c, d};
            if (Arrays.stream(q).distinct().count() != 4) continue;
            for (int p = 0; p < 4; p++) if (q[p] != p) { displaced++; if (Math.abs(q[p] - p) <= 2) near++; }
        }
        assertEquals((double) near / displaced, s4, 5e-3);
        assertTrue(s4 < 1.0);
    }

    @Test
    void sameSeedSameTrials() {
        var c = new Condition("det", MotorParams.engineered(), 3, ListParsePerformanceHarness.NOISE_SD, 4);
        Trial[] a = ListParsePerformanceHarness.runBatch(c, 4, 99L), b = ListParsePerformanceHarness.runBatch(c, 4, 99L);
        for (int i = 0; i < 4; i++) {
            assertArrayEquals(a[i].list(), b[i].list());
            assertArrayEquals(a[i].performed(), b[i].performed());
            assertArrayEquals(a[i].times(), b[i].times());
        }
    }

    @Test
    void intrusionAndOverLengthScorersFailOnTheirOwnCases() {
        int[] list = {3, 1, 4};
        assertTrue(ListParsePerformanceHarness.intruded(trial(list, new int[] {3, 7, 4})), "an item never presented");
        assertFalse(ListParsePerformanceHarness.intruded(trial(list, new int[] {4, 1, 3})), "a reversal intrudes nothing");
        assertFalse(ListParsePerformanceHarness.intruded(trial(list, new int[] {3})));
        assertTrue(ListParsePerformanceHarness.overLength(trial(list, new int[] {3, 1, 4, 3})));
        assertFalse(ListParsePerformanceHarness.overLength(trial(list, new int[] {3, 1, 4})));
        assertFalse(ListParsePerformanceHarness.overLength(trial(list, new int[] {3, 1})), "an omission is shorter, not longer");
        assertFalse(ListParsePerformanceHarness.perseverated(trial(list, new int[] {3, 7, 4})), "an intrusion is not a repeat");
        assertTrue(ListParsePerformanceHarness.perseverated(trial(list, new int[] {3, 7, 7, 4})), "an intrusion performed twice is");
    }

    @Test
    void ratioAndTheNearVersusNullComparisonCanFail() {
        int[] list = {0, 1, 2, 3, 4, 5};
        Trial[] adjacent = new Trial[100], far = new Trial[100];
        for (int i = 0; i < 100; i++) {
            adjacent[i] = trial(list, new int[] {1, 0, 2, 3, 4, 5}); // two displaced items, both one place
            far[i] = trial(list, new int[] {5, 1, 2, 3, 4, 0});      // two displaced items, five places
        }
        double nullShare = ListParsePerformanceHarness.nearNull(6, 1L);
        Ci near = ListParsePerformanceHarness.ratio(adjacent, i -> i.near(), i -> i.displaced(), 1L);
        Ci farNear = ListParsePerformanceHarness.ratio(far, i -> i.near(), i -> i.displaced(), 1L);
        assertEquals(1.0, near.estimate(), 1e-12);
        assertTrue(near.lo() > nullShare, "adjacent swaps beat the random-permutation null: " + near + " vs " + nullShare);
        assertEquals(0.0, farNear.estimate(), 1e-12);
        assertTrue(farNear.hi() < nullShare, "far swaps do not: " + farNear + " vs " + nullShare);
        assertTrue(near.lo() < near.hi(), "the interval of a degenerate share is not a point: " + near);
        Ci adj = ListParsePerformanceHarness.ratio(adjacent, i -> i.adjacent(), i -> i.displaced(), 1L);
        assertEquals(1.0, adj.estimate(), 1e-12);
        assertEquals(0.0, ListParsePerformanceHarness.ratio(far, i -> i.adjacent(), i -> i.displaced(), 1L).estimate(), 1e-12);
        // a mixed set: half the trials adjacent, half far: the share is one half, and the interval brackets it
        Trial[] mixed = new Trial[100];
        for (int i = 0; i < 100; i++) mixed[i] = i % 2 == 0 ? adjacent[i] : far[i];
        Ci half = ListParsePerformanceHarness.ratio(mixed, i -> i.adjacent(), i -> i.displaced(), 1L);
        assertEquals(0.5, half.estimate(), 1e-12);
        assertTrue(half.lo() < 0.5 && half.hi() > 0.5 && half.hi() - half.lo() > .02, "bootstrap interval " + half);
    }

    @Test
    void theAdjacentSwapNullIsBowedByConstruction() {
        // errors that are only adjacent swaps, at the exact-order rate of a real run, already give primacy and recency
        for (int length = 5; length <= 7; length++) {
            double q = ListParsePerformanceHarness.swapRateFor(0.65, length);
            Trial[] t = ListParsePerformanceHarness.adjacentSwapNull(length, q, 2000, 3L);
            long exact = Arrays.stream(t).filter(ListParsePerformanceHarness::exact).count();
            assertEquals(0.65, (double) exact / t.length, 0.03, "the null hits the requested exact-order rate at L=" + length);
            assertTrue(ListParsePerformanceHarness.bowed(ListParsePerformanceHarness.positionAccuracy(t, length)),
                       "adjacent swaps alone bow the position curve at L=" + length);
            for (Trial x : t) assertTrue(ListParsePerformanceHarness.itemErrors(x).displaced() == ListParsePerformanceHarness.itemErrors(x).adjacent());
        }
        // and a null with no errors, or with errors concentrated at the ends, is not bowed
        Trial[] clean = ListParsePerformanceHarness.adjacentSwapNull(6, 0.0, 200, 1L);
        assertFalse(ListParsePerformanceHarness.bowed(ListParsePerformanceHarness.positionAccuracy(clean, 6)));
    }

    @Test
    void storedGradientIsPrimacyShapedNotBowed() {
        for (int length = 5; length <= 7; length++) {
            float[] y = ListParsePerformanceHarness.storedGradient(length);
            for (int i = 1; i < y.length; i++) assertTrue(y[i] < y[i - 1], "Y decreases with position at L=" + length + ": " + Arrays.toString(y));
        }
    }

    @Test
    void zeroCountsCarryTheRuleOfThreeBoundAndNonzeroCountsDoNot() {
        var c = new Condition("fmt", MotorParams.engineered(), 3, 0f, 4);
        Trial[] ok = {trial(new int[] {1, 2, 3}, new int[] {1, 2, 3}), trial(new int[] {1, 2, 3}, new int[] {1, 2, 3})};
        Trial[] bad = {trial(new int[] {1, 2, 3}, new int[] {1, 1, 2, 3}), trial(new int[] {1, 2, 3}, new int[] {1, 2, 3})};
        assertTrue(ListParsePerformanceHarness.describe(c, ok).contains("perseverated 0 (95% upper bound 1.5000)"));
        String line = ListParsePerformanceHarness.describe(c, bad);
        assertTrue(line.contains("perseverated 1 |"), line);
        assertFalse(line.contains("upper bound"), line);
    }

    // ---- controls: the circuit under conditions that must break each measure ----

    @Test
    void controlNoVolitionFailsP1() {
        var c = new Condition("ctl-v0", MotorParams.engineered(), 3, 0f, 8).withVolition(false);
        for (Trial t : ListParsePerformanceHarness.runBatch(c, 8, 1L)) assertFalse(ListParsePerformanceHarness.exact(t));
    }

    @Test
    void controlHugeNoiseFailsP1() {
        var c = new Condition("ctl-noise", MotorParams.engineered(), 4, 0.25f, 16);
        long exact = Arrays.stream(ListParsePerformanceHarness.runBatch(c, 16, 2L, "held")).filter(ListParsePerformanceHarness::exact).count();
        assertTrue(exact <= 4, "with held noise 17 times the interface noise, recall in exact order is rare: " + exact + "/16");
    }

    @Test
    void theDefaultNoiseIsThePrintsTimingAndItLeavesNoErrorsAtSevenItems() {
        assertEquals("aftercue", ListParsePerformanceHarness.NOISE_READING, "the default reading (lamina-778)");
        var c = new Condition("print-noise", MotorParams.working(), 7, 0.015f, 16);
        long exact = Arrays.stream(ListParsePerformanceHarness.runBatch(c, 16, 2L)).filter(ListParsePerformanceHarness::exact).count();
        assertEquals(16, exact, "noise applied five units after the cue reaches nothing the performance reads: 16 of 16 lists of seven in order");
    }

    @Test
    void heldNoiseGivesErrorsAtSevenItemsWhereTheDefaultGivesNone() {
        // non-vacuity of the test above, and the reason held stays a named option: the same lists and draws, noise held from t = 0
        var c = new Condition("held-noise", MotorParams.working(), 7, 0.015f, 16);
        long exact = Arrays.stream(ListParsePerformanceHarness.runBatch(c, 16, 2L, "held")).filter(ListParsePerformanceHarness::exact).count();
        assertTrue(exact < 16, "held noise makes errors at L = 7: " + exact + "/16 in order");
    }

    @Test
    void controlPrintedGateAndNoTraceFailsP3() {
        // the printed circuit (gate exponent 2, no trace inhibition) perseverates: the finding that motivates the departures
        var c = new Condition("ctl-printed", MotorParams.printed(), 3, 0f, 8);
        long pers = Arrays.stream(ListParsePerformanceHarness.runBatch(c, 8, 3L)).filter(ListParsePerformanceHarness::perseverated).count();
        assertTrue(pers >= 6, "printed circuit perseverates: " + pers + "/8");
    }

    @Test
    void engineeredCircuitDoesNotPerseverateOnShortListsWithoutNoise() {
        var c = new Condition("eng", MotorParams.engineered(), 4, 0f, 8);
        for (Trial t : ListParsePerformanceHarness.runBatch(c, 8, 4L)) {
            assertFalse(ListParsePerformanceHarness.perseverated(t));
            assertFalse(ListParsePerformanceHarness.didNotStop(t, c));
        }
    }

    // ---- the sequential P4 study (lamina-gq5) ----

    @Test
    void theFirstListsOfAConditionDoNotDependOnHowManyAreRun() throws Exception {
        var c = new Condition("prefix", MotorParams.working(), 2, 0f, 12).withRepeats(0);
        Trial[] eight = ListParsePerformanceHarness.runBatches(c, 8, 7L, 2, 4, 0, 2);
        Trial[] twelve = ListParsePerformanceHarness.runBatches(c, 12, 7L, 2, 4, 0, 3);
        assertEquals(12, twelve.length);
        for (int i = 0; i < 8; i++) {
            assertArrayEquals(eight[i].list(), twelve[i].list(), "list " + i);
            assertArrayEquals(eight[i].performed(), twelve[i].performed(), "performed " + i);
        }
        Trial[] added = ListParsePerformanceHarness.runBatches(c, 12, 7L, 2, 4, 2, 1); // the third batch alone is the last four
        for (int i = 0; i < 4; i++) assertArrayEquals(twelve[8 + i].list(), added[i].list());
    }

    @Test
    void theStoppingRuleStopsAtTheBlockWhereTheSpendingIntervalIsNarrowEnough() {
        // lamina-026: the interval of block j is Wilson at that block's critical value, not 1.96. 96 of 96 at the first block has half-width
        // .05 or more, so a study of all-exact lists no longer stops there; a rate of .5 never stops before the cap
        double[] z = ListParsePerformanceHarness.lookZ(2016);
        assertTrue(z[0] > 3.5 && z[z.length - 1] < 2.25, z[0] + " ... " + z[z.length - 1]);
        var first = ListParsePerformanceHarness.sequentialInterval(96, 96, 2016);
        assertTrue((first.hi() - first.lo()) / 2 > ListParsePerformanceHarness.STOP_HALF_WIDTH, "96 of 96 is not narrow enough at the first look: " + first);
        assertFalse(ListParsePerformanceHarness.stops(96, 96, 2016));
        int stop = 0;
        for (int n = 96; n <= 2016 && stop == 0; n += 96) if (ListParsePerformanceHarness.stops(n, n, 2016)) stop = n;
        assertTrue(stop > 96 && stop < 600, "all-exact stops at block " + stop);
        assertFalse(ListParsePerformanceHarness.stops(48, 96, 2016));
        assertFalse(ListParsePerformanceHarness.stops(1008, 2016 - 96, 2016), "a rate of .5 stops only at the cap");
        assertTrue(ListParsePerformanceHarness.stops(1008, 2016, 2016));
        assertThrows(IllegalArgumentException.class, () -> ListParsePerformanceHarness.sequentialInterval(50, 100, 2016));
        assertThrows(IllegalArgumentException.class, () -> ListParsePerformanceHarness.lookZ(2000));
    }
}
