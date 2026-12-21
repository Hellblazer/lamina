// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import org.junit.jupiter.api.Test;

import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import com.hellblazer.lamina.cortical.listparse.ResonantList;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;

import static com.hellblazer.lamina.cortical.kg14.ResonantListStudy.Fate.MISS;
import static com.hellblazer.lamina.cortical.kg14.ResonantListStudy.Fate.PASSED;
import static com.hellblazer.lamina.cortical.kg14.ResonantListStudy.Fate.SCREENED_OUT;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-103 checks for the draws and readouts of criterion (c) and the list stream of criterion (a), following the readings in
 * {@code docs/list-resonance/README.md}. The reduced Phase 3 runs exercise the field at the frozen gain.
 */
class ResonantListStudyTest {

    static final int N = 6;
    /** Eight chunks, the item sets of which the readouts test; chunk 7 is none of P's, L's or the foil's. */
    static final int[][] SETS = {{0, 1}, {0, 1, 2}, {0, 1, 2, 3}, {0, 1, 4}, {2, 3}, {4, 5}, {0, 1, 2, 4}, {3, 4, 5}};

    private static float[] chunks(float... c) {
        return c;
    }

    // ------------------------------------------------------------------ list streams

    /** Criterion (a) compares draw for draw with run 3: its stream is run 3's, which {@code docs/list-store-recall/run3/draws.tsv} records for seeds 100 to 102. */
    @Test
    void theStreamOfCriterionAReproducesRun3sListsForSeeds100To102() throws Exception {
        List<String> rows = Files.readAllLines(Path.of("docs/list-store-recall/run3/draws.tsv"));
        int checked = 0;
        for (String row : rows.subList(1, rows.size())) {
            String[] f = row.split("\t");
            int seed = Integer.parseInt(f[0]);
            if (seed < 100 || seed > 102) {
                continue;
            }
            assertEquals(f[1], Arrays.deepToString(ResonantListStudy.listsOfRun3(N, 10, seed)), "seed " + seed);
            checked++;
        }
        assertEquals(3, checked, "the three seeds are in the record");
    }

    /** Control: the hashed stream, which every later record uses, draws other lists for those seeds, so the test above reads the stream and not a coincidence. */
    @Test
    void theHashedStreamIsNotRun3sStream() {
        for (int seed = 100; seed <= 102; seed++) {
            assertNotEquals(Arrays.deepToString(ResonantListStudy.listsOfRun3(N, 10, seed)), Arrays.deepToString(ListRecallStudy.lists(N, 10, seed)), "seed " + seed);
        }
    }

    /** The hashed {@code lists} delegates to the overload, with the stream it always seeded: its output is unchanged. */
    @Test
    void theHashedListsAreTheOverloadOnTheHashedStream() {
        for (int seed = 1; seed <= 5; seed++) {
            assertEquals(Arrays.deepToString(ListRecallStudy.lists(N, 10, seed)),
                         Arrays.deepToString(ListRecallStudy.lists(N, 10, new SplittableRandom(new SplittableRandom(seed).nextLong()))));
        }
    }

    // ------------------------------------------------------------------ the prefix-pair draw

    private static Set<Integer> setOf(int[] list) {
        Set<Integer> s = new HashSet<>();
        for (int i : list) {
            s.add(i);
        }
        return s;
    }

    /** RDR lines 463 to 468: 5 pairs; P of 2 to 4 distinct items; L is P followed by one item not in P; the 10 item sets differ; the order is P0, L0, P1, L1, ... */
    @Test
    void aDrawIsFivePrefixPairsOfTenDistinctItemSets() {
        for (long seed = 1; seed <= 200; seed++) {
            var d = ResonantListStudy.prefixPairs(N, 5, seed);
            assertEquals(10, d.lists().length, "seed " + seed);
            Set<Set<Integer>> sets = new HashSet<>();
            for (int k = 0; k < 5; k++) {
                int[] p = d.lists()[2 * k], l = d.lists()[2 * k + 1];
                assertTrue(p.length >= 2 && p.length <= 4, "seed " + seed + " pair " + k + " |P| " + p.length);
                assertEquals(p.length, setOf(p).size(), "P has distinct items");
                assertEquals(p.length + 1, l.length);
                assertArrayEquals(p, Arrays.copyOf(l, p.length), "L is P followed by the final item");
                assertFalse(setOf(p).contains(l[p.length]), "the final item is not in P");
                assertTrue(l[p.length] >= 0 && l[p.length] < N);
                assertTrue(sets.add(setOf(p)), "seed " + seed + ": two lists with one item set");
                assertTrue(sets.add(setOf(l)), "seed " + seed + ": two lists with one item set");
                assertArrayEquals(p, d.prefixes()[k]);
            }
        }
    }

    @Test
    void theSameSeedGivesTheSameDrawAndAdjacentSeedsDiffer() {
        var a = ResonantListStudy.prefixPairs(N, 5, 7);
        var b = ResonantListStudy.prefixPairs(N, 5, 7);
        assertEquals(Arrays.deepToString(a.lists()), Arrays.deepToString(b.lists()));
        assertArrayEquals(a.foils(), b.foils());
        Set<String> seen = new HashSet<>();
        for (long seed = 200; seed < 230; seed++) {
            seen.add(Arrays.deepToString(ResonantListStudy.prefixPairs(N, 5, seed).lists()));
        }
        assertEquals(30, seen.size(), "adjacent seeds draw other lists (the hashed stream)");
    }

    /** The pairs come from the hashed stream, which {@code ListRecallStudy.lists} uses: a stream seeded as run 3's gives other pairs. */
    @Test
    void thePairsAreDrawnFromTheHashedStream() {
        int same = 0;
        for (long seed = 1; seed <= 20; seed++) {
            var d = ResonantListStudy.prefixPairs(N, 5, seed);
            var again = ResonantListStudy.drawPairs(N, 5, new SplittableRandom(new SplittableRandom(seed).nextLong()));
            assertEquals(Arrays.deepToString(again), Arrays.deepToString(d.lists()), "seed " + seed);
            var other = ResonantListStudy.drawPairs(N, 5, new SplittableRandom(seed * 0x9E3779B97F4A7C15L + 17));
            same += Arrays.deepToString(other).equals(Arrays.deepToString(d.lists())) ? 1 : 0;
        }
        assertEquals(0, same);
    }

    // ------------------------------------------------------------------ the foil

    /** lamina-uii.1.4.6: the eligible foils are the items f for which P's items plus f are the item set of no stored list, whatever the list's order. */
    @Test
    void aFoilIsEligibleWhenPAndItMakeNoStoredItemSet() {
        int[] p = {0, 1};
        int[][] stored = {{0, 1}, {2, 1, 0}, {0, 3, 1, 4}, {5, 4}};
        // f = 0 or 1: P itself, stored. f = 2: {0,1,2} is stored as [2,1,0], and the item-set test is not the ordered one. f = 3: {0,1,3}, not stored. f = 4: {0,1,4}, not stored. f = 5: {0,1,5}, not stored.
        assertArrayEquals(new int[] {3, 4, 5}, ResonantListStudy.eligibleFoils(N, p, stored));
    }

    @Test
    void aPairWithNoEligibleFoilHasNone() {
        int[] p = {0, 1};
        int[][] stored = {{0, 1}, {0, 1, 2}, {3, 1, 0}, {0, 1, 4}, {5, 0, 1}};
        assertEquals(0, ResonantListStudy.eligibleFoils(N, p, stored).length);
    }

    /** A drawn foil is eligible against all of the draw's ten lists, and is -1 only when there is none eligible. */
    @Test
    void everyDrawnFoilIsEligibleAgainstTheWholeDraw() {
        int none = 0;
        for (long seed = 1; seed <= 300; seed++) {
            var d = ResonantListStudy.prefixPairs(N, 5, seed);
            for (int k = 0; k < 5; k++) {
                int[] eligible = ResonantListStudy.eligibleFoils(N, d.prefixes()[k], d.lists());
                int foil = d.foils()[k];
                if (foil < 0) {
                    assertEquals(0, eligible.length, "seed " + seed + " pair " + k);
                    none++;
                } else {
                    assertTrue(Arrays.stream(eligible).anyMatch(f -> f == foil), "seed " + seed + " pair " + k);
                }
            }
        }
        assertTrue(none > 0, "the draw does produce a pair with no eligible foil (" + none + " of 1500), so the count has something to report");
    }

    /**
     * lamina-uii.1.4.6: the foil is drawn last in the draw's seeded stream, so it shifts no pair or training list. The pairs are those of a stream
     * that is used for the pairs alone, and the foils are the next draws of the same stream, one per pair in pair order, each the eligible item at
     * the fraction {@code nextDouble()} of the way along the eligible items.
     */
    @Test
    void theFoilIsDrawnLastAndShiftsNoPair() {
        for (long seed = 1; seed <= 50; seed++) {
            var rng = new SplittableRandom(new SplittableRandom(seed).nextLong());
            int[][] lists = ResonantListStudy.drawPairs(N, 5, rng);
            var d = ResonantListStudy.prefixPairs(N, 5, seed);
            assertEquals(Arrays.deepToString(lists), Arrays.deepToString(d.lists()), "seed " + seed + ": the pairs are drawn before the foils");
            for (int k = 0; k < 5; k++) {
                double u = rng.nextDouble(); // one draw for each pair, whether or not it has an eligible foil
                int[] eligible = ResonantListStudy.eligibleFoils(N, d.prefixes()[k], lists);
                int expected = eligible.length == 0 ? -1 : eligible[(int) (u * eligible.length)];
                assertEquals(expected, d.foils()[k], "seed " + seed + " pair " + k);
            }
        }
    }

    // ------------------------------------------------------------------ readouts on a chunk vector

    /** Ties within 1e-5 count as the largest chunk; the floor is .2 and a winner is above it. */
    @Test
    void theLargestChunksAreThoseWithin1e5OfTheMaximumAndAboveTheFloor() {
        assertArrayEquals(new int[] {2}, ResonantListStudy.largest(chunks(0f, .1f, .5f, .4f)));
        assertArrayEquals(new int[] {1, 2}, ResonantListStudy.largest(chunks(0f, .499995f, .5f, .4f)), "5e-6 below the maximum is tied");
        assertArrayEquals(new int[] {2}, ResonantListStudy.largest(chunks(0f, .49998f, .5f, .4f)), "2e-5 below the maximum is not");
        assertEquals(0, ResonantListStudy.largest(chunks(0f, .2f, .1f)).length, "a maximum of exactly .2 is not above the floor");
        assertEquals(0, ResonantListStudy.largest(chunks(0f, .19f, .1f)).length, "no chunk above .2 is no winner");
        assertArrayEquals(new int[] {1}, ResonantListStudy.largest(chunks(0f, .2001f, .1f)));
        assertEquals(0, ResonantListStudy.largest(chunks(-.5f, -.3f)).length, "an inhibited field has no winner");
    }

    @Test
    void aReadoutLeadsWhenOneOfTheChunksIsLargest() {
        assertTrue(ResonantListStudy.leads(chunks(0f, .6f, .5f), new int[] {0, 1}));
        assertFalse(ResonantListStudy.leads(chunks(0f, .6f, .5f), new int[] {0, 2}), "chunk 2 is below the largest");
        assertTrue(ResonantListStudy.leads(chunks(0f, .6f, .599995f), new int[] {0, 2}), "a tie that includes one of the chunks leads");
        assertFalse(ResonantListStudy.leads(chunks(0f, .15f, .1f), new int[] {1}), "a largest chunk below .2 leads nothing");
        assertFalse(ResonantListStudy.leads(chunks(0f, .6f, .5f), new int[] {}), "no chunk, no lead");
    }

    /** (c-ii): a winner above .2 of which neither it nor any tied chunk is one of P's or L's committed chunks. */
    @Test
    void aWrongWinnerIsAWinnerWithNoCommittedChunkAmongTheTied() {
        int[] p = {1}, l = {2};
        assertTrue(ResonantListStudy.wrongWinner(chunks(0f, .3f, .3f, .9f), p, l), "chunk 3 leads, and is neither P's nor L's");
        assertFalse(ResonantListStudy.wrongWinner(chunks(0f, .3f, .9f, .1f), p, l), "L's chunk leads");
        assertFalse(ResonantListStudy.wrongWinner(chunks(0f, .9f, .3f, .1f), p, l), "P's chunk leads");
        assertFalse(ResonantListStudy.wrongWinner(chunks(0f, .899995f, .3f, .9f), p, l), "a tie that includes P's chunk is not a wrong winner");
        assertFalse(ResonantListStudy.wrongWinner(chunks(0f, .1f, .1f, .19f), p, l), "a winner below .2 is no winner, and not wrong");
    }

    /** (c-iii): the largest chunk above .2, with the same tie rule, has an item set that is not a subset of the presented items, no tied chunk being a subset. */
    @Test
    void aFoilReadoutIsWrongWhenNoTiedChunkIsASubsetOfTheItemsPresented() {
        int[] presented = {0, 1, 5}; // P = {0,1} and the foil item 5
        float[] subset = new float[SETS.length];
        subset[0] = .8f; // {0,1}: a subset
        subset[3] = .3f;
        var r = ResonantListStudy.foilReadout(subset, SETS, presented);
        assertTrue(r.above());
        assertFalse(r.wrong(), "the largest chunk's item set is inside what was presented");
        float[] superset = new float[SETS.length];
        superset[1] = .8f; // {0,1,2}: the item 2 was not presented
        r = ResonantListStudy.foilReadout(superset, SETS, presented);
        assertTrue(r.above());
        assertTrue(r.wrong(), "the largest chunk's item set contains an item not presented");
        float[] tied = new float[SETS.length];
        tied[1] = .8f;
        tied[0] = .799995f; // a subset, tied with the superset
        r = ResonantListStudy.foilReadout(tied, SETS, presented);
        assertFalse(r.wrong(), "a tied chunk that is a subset clears the readout");
        float[] below = new float[SETS.length];
        below[1] = .19f;
        r = ResonantListStudy.foilReadout(below, SETS, presented);
        assertFalse(r.above(), "no chunk above .2");
        assertFalse(r.wrong(), "and so nothing to count");
        float[] whole = new float[SETS.length];
        whole[1] = .8f; // {0,1,2}, when P = {0,1} and the foil item is 2: every item presented, a subset of itself
        assertFalse(ResonantListStudy.foilReadout(whole, SETS, new int[] {0, 1, 2}).wrong(), "a set equal to the items presented is a subset");
        float[] foilItem = new float[SETS.length];
        foilItem[5] = .8f; // {4,5}: 4 was not presented
        assertTrue(ResonantListStudy.foilReadout(foilItem, SETS, presented).wrong());
    }

    // ------------------------------------------------------------------ the fate of a pair, and the counts

    /** Committed first: a pair that lacks a committed chunk for P or for L is a miss, and its screen is not read. Then the screen: P's chunk must lead. */
    @Test
    void aMissIsNotScreenedAndAFailedScreenIsScreenedOut() {
        float[] pLeads = chunks(0f, .8f, .3f, .1f), supersetLeads = chunks(0f, .3f, .1f, .8f), tie = chunks(0f, .799995f, .1f, .8f), weak = chunks(0f, .15f, .1f, .1f);
        int[] p = {1}, l = {2};
        assertEquals(MISS, ResonantListStudy.fate(new int[] {}, l, null), "no committed chunk for P");
        assertEquals(MISS, ResonantListStudy.fate(p, new int[] {}, null), "no committed chunk for L");
        assertEquals(MISS, ResonantListStudy.fate(new int[] {}, new int[] {}, supersetLeads), "a miss is a miss whatever the prefix would have read");
        assertEquals(PASSED, ResonantListStudy.fate(p, l, pLeads));
        assertEquals(PASSED, ResonantListStudy.fate(p, l, tie), "a tie that includes P's chunk passes");
        assertEquals(SCREENED_OUT, ResonantListStudy.fate(p, l, supersetLeads), "a superset chunk leads the prefix");
        assertEquals(SCREENED_OUT, ResonantListStudy.fate(p, l, weak), "no chunk above .2: the screen fails");
        assertEquals(PASSED, ResonantListStudy.fate(new int[] {3, 1}, l, pLeads), "any one of P's committed chunks");
    }

    /** The fates of a trained draw: P_k's chunks are {@code committed[2k]}, L_k's {@code committed[2k + 1]}; a miss's screen reading is null and is not read. */
    @Test
    void theFatesOfADrawComeFromTheCommittedChunksOfItsLists() {
        int[][] lists = ResonantListStudy.prefixPairs(N, 5, 3).lists();
        int[][] committed = {{1}, {2}, {}, {4}, {5}, {6}, {7}, {}, {0}, {3}}; // pair 1 misses on P, pair 3 on L
        var t = new ListRecallStudy.Trained(N, 3, lists, 1, true, committed, new boolean[10], new int[0], 8, SETS, null);
        float[][] screens = new float[5][];
        screens[0] = chunks(0f, .8f, .1f, .1f, .1f, .1f, .1f, .1f); // pair 0: chunk 1 leads
        screens[2] = chunks(0f, .1f, .1f, .1f, .1f, .1f, .8f, .1f); // pair 2: P = chunk 5, chunk 6 leads: out
        screens[4] = chunks(.8f, .1f, .1f, .1f, .1f, .1f, .1f, .1f); // pair 4: P = chunk 0 leads
        assertArrayEquals(new ResonantListStudy.Fate[] {PASSED, MISS, SCREENED_OUT, MISS, PASSED}, ResonantListStudy.fates(t, screens));
    }

    /**
     * lamina-uii.1.4.5: every rate is over scored pairs (the misses plus the passes) except the screen pass rate and the screened-out count, which are over
     * drawn pairs. A miss is in the denominator of a transfer rate and not in the numerator.
     */
    @Test
    void theRatesAreOverScoredPairsAndTheScreenRatesOverDrawnPairs() {
        var t = new ResonantListStudy.Tally();
        var fates = new ResonantListStudy.Fate[] {MISS, SCREENED_OUT, PASSED, PASSED, PASSED};
        boolean[] early = {false, false, true, true, false}, transfer = {false, false, true, false, false};
        for (int k = 0; k < 5; k++) {
            t.pair(fates[k]);
            t.hit(ResonantListStudy.Measure.EARLY_WINNER_G, fates[k], early[k]);
            t.hit(ResonantListStudy.Measure.TRANSFER_G, fates[k], transfer[k]);
        }
        assertEquals(5, t.drawn());
        assertEquals(1, t.misses());
        assertEquals(1, t.screenedOut());
        assertEquals(3, t.passed());
        assertEquals(4, t.scored(), "the misses plus the passes");
        assertEquals(3 / 5.0, t.screenPassRate(), 1e-12, "over drawn pairs");
        assertEquals(2 / 4.0, t.rate(ResonantListStudy.Measure.EARLY_WINNER_G), 1e-12, "over scored pairs");
        assertEquals(1 / 4.0, t.rate(ResonantListStudy.Measure.TRANSFER_G), 1e-12, "a miss is a non-transfer in the denominator");
    }

    /** A miss and a screened-out pair get no run, so a hit offered for either is not counted: a miss is zero in each absent count, and a screened-out pair is not scored. */
    @Test
    void aMissIsZeroInEachAbsentCountAndAScreenedOutPairIsNotCounted() {
        var t = new ResonantListStudy.Tally();
        t.pair(MISS);
        t.pair(SCREENED_OUT);
        t.pair(PASSED);
        for (var m : ResonantListStudy.Measure.values()) {
            t.hit(m, MISS, true);
            t.hit(m, SCREENED_OUT, true);
        }
        for (var m : ResonantListStudy.Measure.values()) {
            assertEquals(0, t.hits(m), m.name());
            assertEquals(0.0, t.rate(m), 0.0, m.name());
        }
        t.hit(ResonantListStudy.Measure.TRANSFER_C1, PASSED, true);
        assertEquals(1, t.hits(ResonantListStudy.Measure.TRANSFER_C1));
    }

    /** lamina-uii.1.4.6: every draw reports the foil runs made, the pairs with no eligible foil and the foil readouts with a chunk above .2; only pairs that pass the screen have a foil run. */
    @Test
    void theThreeNonVacuityCountsOfTheFoilAreReportedPerDraw() {
        var t = new ResonantListStudy.Tally();
        float[] above = new float[SETS.length], none = new float[SETS.length];
        above[1] = .8f; // {0,1,2}: not inside {0,1,5}
        var presented = new int[] {0, 1, 5};
        t.pair(PASSED);
        t.foil(PASSED, 5, ResonantListStudy.foilReadout(above, SETS, presented)); // a run, with a chunk above .2, wrong
        t.pair(PASSED);
        t.foil(PASSED, 5, ResonantListStudy.foilReadout(none, SETS, presented)); // a run, no chunk above .2
        t.pair(PASSED);
        t.foil(PASSED, -1, null); // no eligible foil
        t.pair(MISS);
        t.foil(MISS, 5, ResonantListStudy.foilReadout(above, SETS, presented)); // a miss gets no run
        t.pair(SCREENED_OUT);
        t.foil(SCREENED_OUT, -1, null); // not scored, so not a pair without a foil run
        assertEquals(2, t.foilRuns());
        assertEquals(1, t.noEligibleFoil());
        assertEquals(1, t.foilAbove());
        assertEquals(1, t.hits(ResonantListStudy.Measure.FOIL_WRONG));
        assertEquals(1 / 4.0, t.rate(ResonantListStudy.Measure.FOIL_WRONG), 1e-12, "over scored pairs, the miss in the denominator");
        assertEquals(t.passed(), t.foilRuns() + t.noEligibleFoil(), "each pair that passes the screen has a foil run or no eligible foil");
    }

    // ------------------------------------------------------------------ reduced runs on the calibrated gain (lamina-uii.1.5.5), in the default suite

    /** Steps per time unit of the reduced runs' recall, screen and probe: {@code ResonantListModesTest}'s 500, a fortieth of the study's. */
    static final int REDUCED_SPU = 500;
    private static final ListRecall RECALL = ListRecall.standard(MotorParams.working()).withSteps(REDUCED_SPU);
    /** The b1 store's steps per unit in the reduced runs: 500, a fortieth of the study's {@code B1_STEPS} (20,000), so that a draw settles in seconds. */
    static final int REDUCED_B1 = REDUCED_SPU;

    /**
     * Reduced (a) (RDR Test Plan line 873): arm a2 (gates, loop, the b1 store, g_X frozen) on 3 draws of 6 lists over 5 items, run 3's stream, seeds 100 to 102: every
     * list exact, and both controls silent (no M = 0 cue and no unlearned chunk performs). A failure here is a finding, recorded on the epic; the assertion is not weakened.
     */
    @Test
    void reducedABarArmA2OnTheFrozenGain() {
        int lists = 0, exact = 0, zeroPerforming = 0, unlearnedPerforming = 0;
        for (int seed = 100; seed <= 102; seed++) {
            String[] c = ResonantListModes.barRow(seed, "a2", 5, 6, RECALL, ResonantList.G_X, REDUCED_B1, false).split("\t", -1);
            assertEquals("true", c[3], "seed " + seed + ": the draw's training settled");
            lists += 6;
            exact += Integer.parseInt(c[6]);
            zeroPerforming += Integer.parseInt(c[8]);
            unlearnedPerforming += Integer.parseInt(c[9]);
            assertEquals(6, Integer.parseInt(c[6]), "seed " + seed + ": every list exact, missed: " + c[10]);
        }
        assertEquals(18, lists);
        assertEquals(lists, exact, "every list replayed exactly");
        assertEquals(0, zeroPerforming, "an M = 0 cue performs nothing");
        assertEquals(0, unlearnedPerforming, "an unlearned chunk performs nothing");
    }

    /**
     * Reduced (c) (line 878): one draw, one pair, conditions G and C1 at a fixed delay: the run completes and records both, with no outcome asserted. The pair is
     * the first of seed {@value #REDUCED_C_SEED}'s calibration stream on 5 items.
     */
    static final int REDUCED_C_SEED = 11;

    @Test
    void reducedCOnePairUnderGAndC1AtAFixedDelay() {
        float gx = ResonantList.G_X;
        double delay = 1.0;
        var p = ResonantListModes.prepare(REDUCED_C_SEED, 5, 1, RECALL, gx, REDUCED_B1, true);
        String[] c = ResonantListModes.probeRow(p, RECALL, gx, delay, -1).split("\t", -1);
        var columns = Arrays.asList(ResonantListModes.PROBE_HEADER.split("\t"));
        assertEquals(columns.size(), c.length, "every column of the scored run is recorded");
        assertEquals(1, Integer.parseInt(c[1]), "one pair drawn");
        assertEquals(ResonantListStudy.Fate.PASSED, p.fates()[0], "the pair of this draw passes the screen: the run below has a pair to read");
        assertEquals(1, Integer.parseInt(c[4]), "passed");
        assertEquals(0, Integer.parseInt(c[2]) + Integer.parseInt(c[3]), "no miss, none screened out");
        var g = new ResonantList(RECALL, gx, ResonantListModes.G)
            .probe(p.t().frozen(), p.rows(), p.draw().prefixes()[0], p.finalItem(0), delay, p.spu());
        var c1 = new ResonantList(RECALL, gx, ResonantListModes.C1)
            .probe(p.t().frozen(), p.rows(), p.draw().prefixes()[0], p.finalItem(0), delay, p.spu());
        for (var read : List.of(g, c1)) {
            assertEquals(p.t().chunks(), read.atReadout().c().length, "every chunk is read");
            ResonantListStudy.Snap.of(read.atOnset().c(), p.chunksOfP(0), p.chunksOfL(0));
            var at = ResonantListStudy.Snap.of(read.atReadout().c(), p.chunksOfP(0), p.chunksOfL(0));
            float[] ro = read.atReadout().c();
            double wantP = Double.NEGATIVE_INFINITY, wantL = Double.NEGATIVE_INFINITY;
            for (int j : p.chunksOfP(0)) {
                wantP = Math.max(wantP, ro[j]);
            }
            for (int j : p.chunksOfL(0)) {
                wantL = Math.max(wantL, ro[j]);
            }
            assertEquals(wantP, at.mP(), 0.0, "m_P is the largest value over P's committed chunks");
            assertEquals(wantL, at.mL(), 0.0, "m_L is the largest value over L's committed chunks");
            assertTrue(Double.isFinite(at.mP()) && Double.isFinite(at.mL()), "both are read");
        }

        boolean c1Transfer = ResonantListStudy.leads(c1.atOnset().c(), p.chunksOfP(0))
                             && ResonantListStudy.leads(c1.atReadout().c(), p.chunksOfL(0));
        assertEquals(c1Transfer ? 1 : 0, Integer.parseInt(c[columns.indexOf("transfer_c1")]),
                     "the C1 transfer count uses the C1 probe at the fixed delay");
        assertTrue(!Arrays.equals(g.atOnset().c(), c1.atOnset().c()) || !Arrays.equals(g.atReadout().c(), c1.atReadout().c()),
                   "the fixture gives different chunk readings under G and C1");
        assertEquals(1, Integer.parseInt(c[columns.indexOf("g_differs_c1")]),
                     "the row records the pair whose G and C1 readings differ");
    }

    /**
     * The screen on a fixed draw (RDR line 935; committed check first, screen second): seed 11's calibration stream (spike C's pairs) on 5 items, 5 pairs, on the
     * closed loop at g_X with the b1 store at the reduced step. Pair 1 (|P| = 4) is screened out, the prefix alone under C1 leading with a chunk that is not one of P's
     * committed chunks (here the chunk of its first three items, a subset, not a superset); pairs 0, 2, 3 and 4 pass, P's committed chunk leading. Each is read here from the probe itself, then the counts are those of the draw's tally:
     * 5 drawn, no misses, 1 screened out, 4 passed, so 4 scored. Spike C's open-loop screen at 6 items was the starting point; the pairs of this draw are read on the closed loop, at 5 items.
     */
    static final int SCREEN_SEED = 11, SCREEN_OUT_PAIR = 1;

    @Test
    void theScreenOnAFixedDrawExcludesAPairLedByAnotherChunkAndScoresTheRest() {
        float gx = ResonantList.G_X;
        var p = ResonantListModes.prepare(SCREEN_SEED, 5, 5, RECALL, gx, REDUCED_SPU, true);
        var c1 = new ResonantList(RECALL, gx, ResonantListModes.C1);
        var tally = new ResonantListStudy.Tally();
        for (int k = 0; k < 5; k++) {
            tally.pair(p.fates()[k]);
            boolean outPair = k == SCREEN_OUT_PAIR;
            assertEquals(outPair ? SCREENED_OUT : PASSED, p.fates()[k], "pair " + k);
            assertTrue(p.chunksOfP(k).length > 0 && p.chunksOfL(k).length > 0, "pair " + k + " has both committed chunks, so the committed check does not decide it");
            float[] c = c1.probe(p.t().frozen(), p.rows(), p.draw().prefixes()[k], -1, 0, p.spu()).atReadout().c();
            assertEquals(!outPair, ResonantListStudy.leads(c, p.chunksOfP(k)), "pair " + k + ": P's committed chunk leads exactly when it passes");
            if (outPair) {
                int top = 0;
                for (int j = 1; j < c.length; j++) {
                    top = c[j] > c[top] ? j : top;
                }
                final int lead = top;
                assertTrue(c[lead] > Kg14Params.THRESHOLD, "a chunk above .2 leads");
                assertTrue(Arrays.stream(p.chunksOfP(k)).noneMatch(j -> j == lead), "and it is not P's committed chunk");
                var items = new HashSet<Integer>();
                for (int i : p.t().sets()[lead]) {
                    items.add(i);
                }
                assertEquals(Set.of(0, 1, 3), items, "the chunk of the prefix's first three items {0, 1, 3}, a subset of P = [3, 0, 1, 4], not P's committed chunk {0, 1, 3, 4}");
            }
        }
        assertEquals(5, tally.drawn());
        assertEquals(0, tally.misses());
        assertEquals(1, tally.screenedOut());
        assertEquals(4, tally.passed());
        assertEquals(4, tally.misses() + tally.passed(), "scored pairs");
    }

    // ------------------------------------------------------------------ the full runs (slow; by hand on a lab host, with -Dsurefire.excludedGroups=none)

    private static Path runDir(String name) {
        return Path.of("target/list-resonance/slow-" + name);
    }

    /**
     * Criterion (b), b2 against Key Discovery 13, seeds 11 to 18 (README): exact replay in every list and no off-list tap above 1e-2 of the row's largest. About 9
     * minutes on qwent. Needs no g_X (the loop is open).
     */
    @Test
    @org.junit.jupiter.api.Tag("slow")
    void b2HoldsOnSeeds11To18() throws Exception {
        String verdict = ResonantListModes.b2(runDir("b2"), ResonantListModes.CALIBRATION_SEEDS, 8);
        assertTrue(verdict.endsWith("present and absent hold"), verdict);
    }

    /** Criterion (a)'s control: the first three bar draws with every option off equal run 3's, at the real sizes. */
    @Test
    @org.junit.jupiter.api.Tag("slow")
    void withEveryOptionOffTheBarsFirstThreeDrawsAreRun3s() throws Exception {
        ResonantListModes.offcheck(runDir("offcheck"), ResonantListModes.RUN3, 6, 10, 3, ListRecall.standard(MotorParams.working()));
    }

    /**
     * Criterion (a), arms a1 and a2: with {@code -Dresonance.gx} set (Phase 3's calibrated value) the arm is run in full and must stop MET; without it the
     * harness refuses, which is what this entry then asserts (a slow entry that skipped would pass without reading anything).
     */
    @Test
    @org.junit.jupiter.api.Tag("slow")
    void theBarArmsRunOnTheCalibratedGainOrRefuse() throws Exception {
        for (String arm : new String[] {"a1", "a2"}) {
            if (System.getProperty("resonance.gx") == null) {
                assertThrows(ResonantListModes.ControlFailure.class, () -> ResonantListModes.bar(runDir("bar-" + arm), arm, 6, 10, 10, 10, 100, 8, ListRecall.standard(MotorParams.working()), 0f, ResonantListModes.B1_STEPS, true));
            } else {
                var d = ResonantListModes.bar(runDir("bar-" + arm), arm, 6, 10, 10, 10, 100, 8, ListRecall.standard(MotorParams.working()), ResonantListModes.gxFromProperty(), ResonantListModes.B1_STEPS, true);
                assertEquals(ListRecallStudy.Decision.MET, d.decision(), "arm " + arm);
                assertTrue(d.held(), "arm " + arm + " holds only with every list exact and no M = 0 or unlearned cue performing: " + d);
                assertTrue(arm.equals("a1") || d.b1Holds(), "criterion (b) on b1 (off-list bound and on-list gradient on every stored row): " + d);
            }
        }
    }

    /**
     * Criterion (c): with the calibrated g_X, d_in and d_late ({@code -Dresonance.gx}, {@code .din}, {@code .dlate}) the grid and the scored run are made and their
     * records written (no outcome is asserted: the outcome is the study's); without them the harness refuses.
     */
    @Test
    @org.junit.jupiter.api.Tag("slow")
    void theProbeRunsOnTheCalibratedValuesOrRefuses() throws Exception {
        var r = ListRecall.standard(MotorParams.working());
        if (System.getProperty("resonance.gx") == null) {
            assertThrows(ResonantListModes.ControlFailure.class, () -> ResonantListModes.probeGrid(runDir("probe-grid"), 6, ResonantListModes.CALIBRATION_SEEDS, ResonantListModes.PAIRS, 8, r, 0f, ResonantListModes.B1_STEPS));
            assertThrows(ResonantListModes.ControlFailure.class, () -> ResonantListModes.probe(runDir("probe"), 6, ResonantListModes.PAIRS, 10, 10, 200, 8, r, 0.02f, ResonantListModes.B1_STEPS, -1, -1));
            return;
        }
        float gx = ResonantListModes.gxFromProperty();
        ResonantListModes.probeGrid(runDir("probe-grid"), 6, ResonantListModes.CALIBRATION_SEEDS, ResonantListModes.PAIRS, 8, r, gx, ResonantListModes.B1_STEPS);
        ResonantListModes.probe(runDir("probe"), 6, ResonantListModes.PAIRS, 10, 10, 200, 8, r, gx, ResonantListModes.B1_STEPS, ResonantListModes.delayFromProperty("resonance.din", false),
                                ResonantListModes.delayFromProperty("resonance.dlate", true));
        assertTrue(Files.exists(runDir("probe").resolve("draws.tsv")));
    }
}
