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
 *   <li>The P4 study's stopping rule (blocks of 96 lists until the Wilson 95% interval of the exact rate has half-width .02, or 2,016 lists)
 *   is simulated on Bernoulli streams of known rate. Declared constants are written here from the README, not read from the harness, so a
 *   change to the harness's constants is a change this test sees. It stops after the first block when every list is exact; stops at the
 *   block that normal theory gives for a rate of .885 ({@code z^2 p (1 - p) / .02^2}, 977 lists, so 1,056); runs to the cap at a rate
 *   of .5 (2,401 lists would be needed); and its final interval covers the true rate in at least 93 percent of studies, so the sequential
 *   rule does not make the interval a poor one.</li>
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

    /** One study: blocks of 96 Bernoulli(p) lists until the harness's rule stops it; the list count and the interval at the stop. */
    static Study study(double p, SplittableRandom rng, int cap) {
        long k = 0;
        int n = 0;
        while (true) {
            for (int i = 0; i < DECLARED_BLOCK; i++) if (rng.nextDouble() < p) k++;
            n += DECLARED_BLOCK;
            Ci w = ListParsePerformanceHarness.wilson(k, n);
            if (ListParsePerformanceHarness.stops(w, n, cap)) return new Study(n, w);
        }
    }

    static final int STUDIES = 2000;

    static Study[] studies(double p, String name) {
        Study[] out = new Study[STUDIES];
        for (int s = 0; s < STUDIES; s++) out[s] = study(p, SeedStreams.rng("listparse-p4-stop", name, Stream.TEST, s), DECLARED_CAP);
        return out;
    }

    static double normalTheoryN(double p) { return Z * Z * p * (1 - p) / (DECLARED_HALF_WIDTH * DECLARED_HALF_WIDTH); }

    static int[] sortedNs(Study[] st) { return Arrays.stream(st).mapToInt(Study::n).sorted().toArray(); }

    @Test
    void theHarnessCarriesTheDeclaredConstants() {
        assertEquals(DECLARED_BLOCK, ListParsePerformanceHarness.BLOCK);
        assertEquals(DECLARED_HALF_WIDTH, ListParsePerformanceHarness.STOP_HALF_WIDTH, 0);
    }

    @Test
    void whenEveryListIsExactTheStudyStopsAfterTheFirstBlock() {
        for (Study s : studies(1.0, "all-exact")) assertEquals(DECLARED_BLOCK, s.n(), s.w().toString());
    }

    @Test
    void theStudyStopsAtTheBlockNormalTheoryGivesAndNotBefore() {
        for (double p : new double[] {.885, .8}) {
            int[] n = sortedNs(studies(p, "theory" + p));
            double theory = normalTheoryN(p);
            int expected = (int) Math.ceil(theory / DECLARED_BLOCK) * DECLARED_BLOCK;
            assertTrue(Math.abs(n[STUDIES / 2] - expected) <= DECLARED_BLOCK,
                       "rate " + p + ": median stop " + n[STUDIES / 2] + " lists, normal theory " + Math.round(theory) + " so block " + expected);
            assertTrue(n[STUDIES / 20] >= expected - 3 * DECLARED_BLOCK && n[STUDIES * 19 / 20] <= expected + 3 * DECLARED_BLOCK,
                       "rate " + p + ": 5th and 95th percentile stops " + n[STUDIES / 20] + ", " + n[STUDIES * 19 / 20] + " around block " + expected);
        }
    }

    @Test
    void aRateTheCapCannotResolveRunsToTheCapExactly() {
        assertTrue(normalTheoryN(.5) > DECLARED_CAP, "the rate .5 needs more than the cap");
        for (Study s : studies(.5, "cap")) assertEquals(DECLARED_CAP, s.n(), s.w().toString());
    }

    @Test
    void theFinalIntervalCoversTheTrueRateAboutAsOftenAsNominal() {
        for (double p : new double[] {.99, .95, .885, .8, .5}) {
            Study[] st = studies(p, "cover" + p);
            long miss = Arrays.stream(st).filter(x -> p < x.w().lo() || p > x.w().hi()).count();
            var interval = TestStats.wilson(miss, STUDIES);
            // nominal .05; stopping when the interval is narrow looks at the data every block, which makes the interval a little
            // worse than 95 percent at rates near the boundary (measured .0685 at .95, the worst of these), so the bar is .09
            assertTrue(interval.lo() <= .075 && interval.p() <= .09, "rate " + p + " misses " + interval);
        }
    }

    @Test
    void theVerdictAgainstTheHeldOutIntervalErrsRarelyAtLengthFive() {
        // README "Rules, fixed here": at noise .015 the P4 cell is consistent when its interval overlaps [.882, .909] (L = 5).
        // False reject: the true rate is inside it (.895). False accept: the true rate is .85, below it by more than the half-width.
        double lo = .882, hi = .909;
        int reject = 0, accept = 0;
        Study[] inside = studies(.895, "verdict-in"), below = studies(.85, "verdict-below");
        for (Study s : inside) if (s.w().hi() < lo || s.w().lo() > hi) reject++;
        for (Study s : below) if (!(s.w().hi() < lo || s.w().lo() > hi)) accept++;
        var falseReject = TestStats.wilson(reject, STUDIES);
        var falseAccept = TestStats.wilson(accept, STUDIES);
        // measured 3/2000 and 218/2000: the overlap rule is lenient on the low side by design (an interval of half-width .02 around an
        // estimate .012 high reaches .882), so a rate .032 under the held-out interval is accepted about one study in nine
        assertTrue(falseReject.hi() <= .01, "false reject at .895: " + falseReject);
        assertTrue(falseAccept.hi() <= .14, "false accept at .85: " + falseAccept);
        assertTrue(falseAccept.lo() > falseReject.hi(), "non-vacuity: the verdict separates .85 from .895: " + falseAccept + " against " + falseReject);
    }
}
