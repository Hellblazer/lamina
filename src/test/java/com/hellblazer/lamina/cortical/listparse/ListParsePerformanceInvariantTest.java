// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.listparse.ListParsePerformanceHarness.Ci;
import com.hellblazer.lamina.cortical.listparse.ListParsePerformanceHarness.Condition;
import com.hellblazer.lamina.cortical.listparse.ListParsePerformanceHarness.Trial;
import com.hellblazer.lamina.stats.SeedStreams;
import com.hellblazer.lamina.stats.SeedStreams.Stream;
import com.hellblazer.lamina.stats.TestStats;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.SplittableRandom;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Invariants of the LIST PARSE performance circuit and of the P4 study's stopping rule (lamina-778 readings). Each says what the
 * concept requires, so a defect that the pinned-value tests would absorb into a new pin still breaks it.
 *
 * <ol>
 *   <li>A performance has as many selections as the list has items, under both noise readings ({@code aftercue}, the print's timing, and
 *   {@code held}). Under {@code held} at L = 7 about half the lists are in the wrong order, so the count is a property of the circuit's
 *   inhibition of return and its stopping, not a consequence of exact recall. A defect that lets an item be performed twice, or
 *   not at all, moves the count.</li>
 *   <li>The same lists with the Euler step halved are performed in the same order, with every selection time within .1 time units, under
 *   both readings, including the held lists of seven that are performed wrongly. The errors of the held reading are then the model's, not the
 *   step's. A step-size defect (a layer stepped by a fixed dt, a rate that does not scale with dt) moves the times by the size of the
 *   defect, by units and not by hundredths. A defect that scales dt by the same factor at both step sizes (every layer 10 percent fast) is
 *   not a step-size defect and this test does not see it.</li>
 *   <li>A member's performance does not depend on the other members of its batch, with the noise set in the middle of the run
 *   ({@code aftercue}) as well as at the start ({@code held}): the trial of each list in a batch is bit for bit the trial of the same
 *   list and noise run alone. A noise or volition write that ignores the member index, or a log shared between members, breaks it.</li>
 *   <li>The P4 study's stopping rule (blocks of 96 lists until the half-width of the Wilson interval of the exact rate is .02, or 2,016 lists;
 *   the interval at block j is taken at the critical value that spends alpha across the 21 blocks by {@code KitSequential.zAtLooks}, 8.98 at
 *   the first block to 2.17 at the cap, lamina-026) is simulated on Bernoulli streams of known rate. Declared constants are written here from
 *   the README, not read from the harness, so a change to the harness's constants is a change this test sees. All lists exact stops at block 5
 *   (480 lists; the fixed 1.96 stopped at the first block); a rate of .885 stops at the block normal theory gives with each block's own
 *   critical value; a rate of .5 runs to the cap; and the final interval misses the true rate in at most .05 of studies at every rate tried
 *   (measured .002 to .035; the fixed-z rule before lamina-026 missed .069 at .95, kept here as the control). The verdict against the held-out
 *   interval is simulated at L = 5.</li>
 * </ol>
 */
class ListParsePerformanceInvariantTest {

    // declared in docs/list-parse/performance/README.md, "Rules, fixed here"
    static final int DECLARED_BLOCK = 96, DECLARED_CAP = 2016;
    static final double DECLARED_HALF_WIDTH = .02, Z = 1.959964;

    // ---- 1. the count ----

    @Test
    void aPerformanceHasAsManySelectionsAsTheListHasItemsUnderBothNoiseReadings() {
        int wrongOrderUnderHeld = 0;
        for (String reading : new String[] {"aftercue", "held"}) {
            for (int length : new int[] {3, 5, 7}) {
                var c = new Condition("count-" + reading + "-L" + length, MotorParams.working(), length, ListParsePerformanceHarness.NOISE_SD, 24);
                Trial[] trials = ListParsePerformanceHarness.runBatch(c, 24, SeedStreams.seed("listparse-count", reading + length, Stream.TEST, 0), reading);
                for (int i = 0; i < trials.length; i++) {
                    assertEquals(length, trials[i].performed().length,
                                 reading + " L = " + length + " list " + i + " " + Arrays.toString(trials[i].list()) + " performed " + Arrays.toString(trials[i].performed()));
                    if (reading.equals("held") && !ListParsePerformanceHarness.exact(trials[i])) wrongOrderUnderHeld++;
                }
            }
        }
        assertTrue(wrongOrderUnderHeld >= 5, "non-vacuity: held noise performs some lists in the wrong order, and the count is still L: " + wrongOrderUnderHeld);
    }

    @Test
    void theCountMovesWhenInhibitionOfReturnIsRemoved() {
        // the control for the test above: the same measure on the printed circuit, which perseverates, and on the working circuit with
        // no trace inhibition, read at the same lists
        var printed = new Condition("count-printed", MotorParams.printed(), 3, 0f, 8);
        long over = Arrays.stream(ListParsePerformanceHarness.runBatch(printed, 8, 5L)).filter(t -> t.performed().length != 3).count();
        assertTrue(over >= 6, "the printed circuit performs more than three items on most lists: " + over + "/8");
        var noTrace = new Condition("count-notrace", MotorParams.working().withIorTraceGain(0f), 3, 0f, 8);
        long off = Arrays.stream(ListParsePerformanceHarness.runBatch(noTrace, 8, 5L)).filter(t -> t.performed().length != 3).count();
        assertTrue(off >= 6, "with no trace inhibition the count is not L on most lists: " + off + "/8");
    }

    // ---- 2. the step ----

    @Test
    void halvingTheStepLeavesThePerformanceTheSameUnderBothReadings() {
        int wrongOrder = 0;
        double worst = 0;
        for (String reading : new String[] {"aftercue", "held"}) {
            for (int length : new int[] {5, 7}) {
                var c = new Condition("dt-" + reading + "-L" + length, MotorParams.working(), length, ListParsePerformanceHarness.NOISE_SD, 12);
                long seed = SeedStreams.seed("listparse-dt", reading + length, Stream.TEST, 0);
                var rng = new SplittableRandom(seed);
                var noiseRng = new SplittableRandom(seed ^ 1L);
                int[][] lists = new int[12][];
                float[][] noise = new float[12][c.pool()];
                for (int b = 0; b < 12; b++) {
                    lists[b] = ListParsePerformanceHarness.sampleList(rng, length, c.pool(), 0);
                    for (int i = 0; i < c.pool(); i++) noise[b][i] = c.noiseSd() * (float) noiseRng.nextDouble(-1, 1) * 1.7f; // uniform, SD about .015
                }
                int spu = ListParsePerformanceHarness.STEPS_PER_UNIT;
                Trial[] coarse = ListParsePerformanceHarness.runLists(c, lists, noise, reading, spu, null);
                Trial[] fine = ListParsePerformanceHarness.runLists(c, lists, noise, reading, 2 * spu, null);
                for (int b = 0; b < lists.length; b++) {
                    assertArrayEquals(coarse[b].performed(), fine[b].performed(), reading + " L = " + length + " list " + b + " at dt and dt/2");
                    for (int k = 0; k < coarse[b].times().length; k++) {
                        double gap = Math.abs(coarse[b].times()[k] - fine[b].times()[k]);
                        worst = Math.max(worst, gap);
                        assertTrue(gap <= .1, reading + " L = " + length + " list " + b + " selection " + k + ": " + coarse[b].times()[k] + " against " + fine[b].times()[k]);
                    }
                    if (!ListParsePerformanceHarness.exact(coarse[b])) wrongOrder++;
                }
            }
        }
        assertTrue(wrongOrder >= 2, "non-vacuity: some lists are performed in the wrong order, and the same wrong order at dt/2: " + wrongOrder);
        System.out.printf("== LIST PARSE dt/2: worst selection-time gap %.3f time units%n", worst);
    }

    // ---- 3. the batch ----

    @Test
    void aMembersPerformanceDoesNotDependOnTheOtherMembersOfItsBatch() {
        for (String reading : new String[] {"aftercue", "held"}) {
            var c = new Condition("batch-" + reading, MotorParams.working(), 6, ListParsePerformanceHarness.NOISE_SD, 5);
            long seed = SeedStreams.seed("listparse-batch", reading, Stream.TEST, 0);
            var rng = new SplittableRandom(seed);
            int n = 5;
            int[][] lists = new int[n][];
            float[][] noise = new float[n][c.pool()];
            for (int b = 0; b < n; b++) {
                lists[b] = ListParsePerformanceHarness.sampleList(rng, 6, c.pool(), 0);
                for (int i = 0; i < c.pool(); i++) noise[b][i] = (b == 2 ? 0f : .03f) * (float) rng.nextDouble(-1, 1); // member 2 has none
            }
            Trial[] batch = ListParsePerformanceHarness.runLists(c, lists, noise, reading, ListParsePerformanceHarness.STEPS_PER_UNIT, null);
            int distinct = 0;
            for (int b = 0; b < n; b++) {
                Trial alone = ListParsePerformanceHarness.runLists(c, new int[][] {lists[b]}, new float[][] {noise[b]}, reading,
                                                                   ListParsePerformanceHarness.STEPS_PER_UNIT, null)[0];
                assertArrayEquals(alone.performed(), batch[b].performed(), reading + " member " + b + " performed");
                assertArrayEquals(alone.times(), batch[b].times(), 0f, reading + " member " + b + " times, bit for bit");
                assertEquals(6, alone.performed().length, reading + " member " + b + " performs its six items");
                if (b > 0 && !Arrays.equals(batch[b].performed(), batch[b - 1].performed())) distinct++;
            }
            assertTrue(distinct >= 3, "non-vacuity: members perform different sequences: " + distinct);
        }
    }

    // ---- 4. the stopping rule ----

    record Study(int n, Ci w) {}

    /** The rule before lamina-026: the fixed-z 95% Wilson interval at every block, kept here as the control the corrected rule is measured against. */
    static boolean fixedZStops(Ci w, int n, int cap) { return (w.hi() - w.lo()) / 2 <= DECLARED_HALF_WIDTH || n >= cap; }

    /**
     * One study: blocks of 96 Bernoulli(p) lists until the rule stops it; the list count and the interval at the stop. {@code spending}
     * is the harness's rule (the critical value of each look from the spending function); false is the fixed-z rule of before lamina-026.
     */
    static Study study(double p, SplittableRandom rng, int cap, boolean spending) {
        long k = 0;
        int n = 0;
        while (true) {
            for (int i = 0; i < DECLARED_BLOCK; i++) if (rng.nextDouble() < p) k++;
            n += DECLARED_BLOCK;
            if (spending) {
                if (ListParsePerformanceHarness.stops(k, n, cap)) return new Study(n, ListParsePerformanceHarness.sequentialInterval(k, n, cap));
            } else {
                Ci w = ListParsePerformanceHarness.wilson(k, n);
                if (fixedZStops(w, n, cap)) return new Study(n, w);
            }
        }
    }

    static final int STUDIES = 4000;

    static Study[] studies(double p, String name, boolean spending) {
        Study[] out = new Study[STUDIES];
        for (int s = 0; s < STUDIES; s++) {
            out[s] = study(p, SeedStreams.rng("listparse-p4-stop", name, Stream.TEST, s), DECLARED_CAP, spending);
        }
        return out;
    }

    static Study[] studies(double p, String name) { return studies(p, name, true); }

    /** The first block at which {@code z_look^2 p (1 - p) / half-width^2} lists have been drawn: normal theory with the look's own critical value. */
    static int normalTheoryBlock(double p) {
        double[] z = ListParsePerformanceHarness.lookZ(DECLARED_CAP);
        for (int j = 1; j <= z.length; j++) {
            if (z[j - 1] * z[j - 1] * p * (1 - p) / (DECLARED_HALF_WIDTH * DECLARED_HALF_WIDTH) <= DECLARED_BLOCK * j) return DECLARED_BLOCK * j;
        }
        return DECLARED_CAP;
    }

    static double normalTheoryN(double p) { return Z * Z * p * (1 - p) / (DECLARED_HALF_WIDTH * DECLARED_HALF_WIDTH); }

    static int[] sortedNs(Study[] st) { return Arrays.stream(st).mapToInt(Study::n).sorted().toArray(); }

    static boolean misses(Study s, double p) { return p < s.w().lo() || p > s.w().hi(); }

    @Test
    void theHarnessCarriesTheDeclaredConstants() {
        assertEquals(DECLARED_BLOCK, ListParsePerformanceHarness.BLOCK);
        assertEquals(DECLARED_HALF_WIDTH, ListParsePerformanceHarness.STOP_HALF_WIDTH, 0);
    }

    @Test
    void theCriticalValuesFallFromTheFirstBlockToJustAboveTheFixedOneAtTheCap() {
        double[] z = ListParsePerformanceHarness.lookZ(DECLARED_CAP);
        assertEquals(DECLARED_CAP / DECLARED_BLOCK, z.length);
        for (int j = 1; j < z.length; j++) assertTrue(z[j] < z[j - 1], "look " + (j + 1) + " " + z[j] + " against " + z[j - 1]);
        assertTrue(z[0] > 3.5, "the first block spends almost nothing: " + z[0]);
        assertTrue(z[z.length - 1] > Z && z[z.length - 1] < 2.25, "the cap's z is the fixed one plus what the earlier looks spent: " + z[z.length - 1]);
    }

    @Test
    void whenEveryListIsExactTheStudyStopsWhereTheSpendingIntervalIsNarrowEnough() {
        // p-hat 1: the Wilson half-width is z^2 / (2 (n + z^2)); the smallest block at or under .02 with that block's z
        double[] z = ListParsePerformanceHarness.lookZ(DECLARED_CAP);
        int expected = 0;
        for (int j = 1; j <= z.length && expected == 0; j++) {
            if (z[j - 1] * z[j - 1] / (2 * (DECLARED_BLOCK * j + z[j - 1] * z[j - 1])) <= DECLARED_HALF_WIDTH) expected = DECLARED_BLOCK * j;
        }
        assertTrue(expected > DECLARED_BLOCK, "non-vacuity: the corrected rule does not stop at the first block, " + expected);
        for (Study s : studies(1.0, "all-exact")) assertEquals(expected, s.n(), s.w().toString());
        for (Study s : studies(1.0, "all-exact-fixed", false)) assertEquals(DECLARED_BLOCK, s.n(), "the fixed-z rule stops at the first block: " + s.w());
    }

    @Test
    void theStudyStopsAtTheBlockNormalTheoryGivesAndNotBefore() {
        for (double p : new double[] {.885, .8}) {
            int[] n = sortedNs(studies(p, "theory" + p));
            int expected = normalTheoryBlock(p);
            assertTrue(Math.abs(n[STUDIES / 2] - expected) <= DECLARED_BLOCK,
                       "rate " + p + ": median stop " + n[STUDIES / 2] + " lists, normal theory with the look's z gives block " + expected);
            assertTrue(n[STUDIES / 20] >= expected - 3 * DECLARED_BLOCK && n[STUDIES * 19 / 20] <= expected + 3 * DECLARED_BLOCK,
                       "rate " + p + ": 5th and 95th percentile stops " + n[STUDIES / 20] + ", " + n[STUDIES * 19 / 20] + " around block " + expected);
        }
    }

    @Test
    void aRateTheCapCannotResolveRunsToTheCapExactly() {
        assertTrue(normalTheoryN(.5) > DECLARED_CAP, "the rate .5 needs more than the cap");
        for (Study s : studies(.5, "cap")) assertEquals(DECLARED_CAP, s.n(), s.w().toString());
    }

    /**
     * The final interval misses the true rate in at most .05 of studies at every rate tried. Measured with 4,000 studies each: .004, .005, .019, .027
     * and .030 at .99, .95, .885, .8 and .5 with alpha spent (the printed table has the intervals), against .023, .062, .050, .047 and .051 with the fixed 1.96.
     * The bar is the Wilson lower bound of the miss count at or under the nominal .05; the spending function is conservative, so the rates sit well
     * under it.
     */
    @Test
    void theFinalIntervalMissesTheTrueRateInNoMoreThanTheNominalFiveInHundred() {
        for (double p : new double[] {.99, .95, .885, .8, .5}) {
            var spent = TestStats.wilson(Arrays.stream(studies(p, "cover" + p)).filter(x -> misses(x, p)).count(), STUDIES);
            var fixed = TestStats.wilson(Arrays.stream(studies(p, "cover" + p, false)).filter(x -> misses(x, p)).count(), STUDIES);
            System.out.printf("== P4 stopping rule, rate %.3f: final interval misses %s with alpha spent, %s with the fixed 1.96%n", p, spent, fixed);
            assertTrue(spent.lo() <= .05, "rate " + p + " misses " + spent);
        }
    }

    @Test
    void theFixedCriticalValueRuleOvershotAtTheRateWhereItWasWorst() {
        // non-vacuity of the check above: at .95 the rule before lamina-026 misses in .069 of studies, which the bar of .05 on the lower bound refuses
        var fixed = TestStats.wilson(Arrays.stream(studies(.95, "cover.95", false)).filter(x -> misses(x, .95)).count(), STUDIES);
        assertTrue(fixed.lo() > .05, "the fixed-z rule at .95 misses " + fixed);
    }

    @Test
    void theVerdictAgainstTheHeldOutIntervalErrsRarelyAtLengthFive() {
        // README "Rules, fixed here": at noise .015 the P4 cell is consistent when its interval overlaps [.882, .909] (L = 5).
        // False reject: the true rate is inside it (.895). False accept: the true rate is .85, below it by more than the half-width.
        double lo = .882, hi = .909;
        Study[] inside = studies(.895, "verdict-in"), below = studies(.85, "verdict-below");
        long reject = Arrays.stream(inside).filter(s -> s.w().hi() < lo || s.w().lo() > hi).count();
        long accept = Arrays.stream(below).filter(s -> !(s.w().hi() < lo || s.w().lo() > hi)).count();
        var falseReject = TestStats.wilson(reject, STUDIES);
        var falseAccept = TestStats.wilson(accept, STUDIES);
        long oldAccept = Arrays.stream(studies(.85, "verdict-below", false)).filter(s -> !(s.w().hi() < lo || s.w().lo() > hi)).count();
        System.out.printf("== P4 verdict at L = 5: false reject at .895 %s, false accept at .85 %s (fixed 1.96: %s)%n", falseReject, falseAccept,
                          TestStats.wilson(oldAccept, STUDIES));
        // The overlap rule is lenient on the low side by design (an interval of half-width .02 around an estimate .012 high reaches .882), so a
        // rate .032 under the held-out interval is accepted about one study in nine; alpha spending widens the interval and does not change that.
        assertTrue(falseReject.hi() <= .01, "false reject at .895: " + falseReject);
        assertTrue(falseAccept.hi() <= .10, "false accept at .85: " + falseAccept); // measured 309 of 4000 [.069, .086]; fixed 1.96: [.098, .117]
        assertTrue(falseAccept.lo() > falseReject.hi(), "non-vacuity: the verdict separates .85 from .895: " + falseAccept + " against " + falseReject);
    }
}
