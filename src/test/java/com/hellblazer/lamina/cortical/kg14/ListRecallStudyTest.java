// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-qio: the circuit learns lists and replays each from its chunk. The default suite runs a reduced bar (3 draws of 6 lists over 5 items,
 * 325 chunks); the full bar (docs/list-store-recall/README.md) is {@link #theBar} under {@code -Dsurefire.excludedGroups=none}.
 */
class ListRecallStudyTest {

    @Test
    void theListsAreOverlappingDistinctSetsWithoutRepeats() {
        for (int seed = 1; seed <= 20; seed++) {
            int[][] lists = ListRecallStudy.lists(6, 10, seed);
            assertEquals(10, lists.length);
            java.util.Set<Integer> sets = new java.util.HashSet<>();
            for (int[] l : lists) {
                assertTrue(l.length >= 2 && l.length <= 5);
                int mask = 0;
                for (int i : l) {
                    assertEquals(0, mask & (1 << i), "a repeated item");
                    mask |= 1 << i;
                }
                assertTrue(sets.add(mask), "two lists with one item set");
            }
        }
    }

    /**
     * lamina-lja: the lists of the bar's 30 draws (seeds 100 to 129) were 76 distinct ordered lists with the stream seeded by {@code seed * gamma + 17},
     * because adjacent seeds gave shifted copies of one stream. Hashed, they are 221 (counted when the hash was written). Independent uniform draws
     * of 75 lists per length from the 30, 120, 360 and 720 ordered lists of length 2 to 5 would give 222.6 distinct on average, so 221 is the
     * expected count and not a shortfall: the 30 ordered lists of length 2 cannot be more than 30. The bound here sits between the two.
     */
    @Test
    void theBarsListsAreNotShiftedCopiesOfOneStream() {
        java.util.Set<String> ordered = new java.util.HashSet<>(), sets = new java.util.HashSet<>();
        int total = 0;
        for (int seed = 100; seed < 130; seed++) {
            for (int[] l : ListRecallStudy.lists(6, 10, seed)) {
                total++;
                ordered.add(Arrays.toString(l));
                int[] sorted = l.clone();
                Arrays.sort(sorted);
                sets.add(Arrays.toString(sorted));
            }
        }
        assertEquals(300, total);
        assertTrue(ordered.size() >= 200, ordered.size() + " distinct ordered lists in 300 (221 hashed, 76 before)");
        assertTrue(sets.size() >= 50, sets.size() + " distinct item sets of the 56 possible (55 hashed, 38 before)");
    }

    /** Learn, then cue each committed chunk with working memory empty: exact order, and both controls perform nothing. */
    @Test
    void reducedBar() {
        var r = ListRecall.standard(MotorParams.working());
        int exact = 0, lists = 0, zeroCues = 0, zeroPerforming = 0;
        for (int seed = 1; seed <= 3; seed++) {
            int[][] ls = ListRecallStudy.lists(5, 6, seed);
            var t = ListRecallStudy.train(5, seed, ls);
            assertTrue(t.settled(), "seed " + seed + " settled in " + t.passes() + " passes");
            var s = ListRecallStudy.score(t, r, ListRecallStudy::window, ListParseParams.published());
            for (int i = 0; i < ls.length; i++) {
                lists++;
                exact += s.exact()[i] ? 1 : 0;
                assertTrue(t.committed()[i].length >= 1, "list " + Arrays.toString(ls[i]) + " has a committed chunk");
                for (int[] z : s.zeroM()[i]) {
                    zeroCues++;
                    zeroPerforming += z.length > 0 ? 1 : 0;
                }
            }
            assertEquals(0, s.unlearned()[0].length, "an unlearned chunk performs nothing (seed " + seed + ")");
        }
        assertEquals(lists, exact, "every list replayed exactly");
        assertTrue(zeroCues >= lists);
        assertEquals(0, zeroPerforming, "M = 0 performs nothing");
    }

    @Test
    void theStoppingRuleStopsWhereThePrintedBoundsSay() {
        int per = 100, blocks = 10;
        ListRecallStudy.Decision d = ListRecallStudy.Decision.CONTINUE;
        int block = 0;
        while (d == ListRecallStudy.Decision.CONTINUE) { // every list exact: stops at the first look whose interval's lower bound reaches .95
            block++;
            d = ListRecallStudy.decide((long) per * block, per, blocks, block);
        }
        assertEquals(ListRecallStudy.Decision.MET, d);
        assertTrue(block >= 2 && block <= 5, "stopped at block " + block);
        assertEquals(ListRecallStudy.Decision.NOT_MET, ListRecallStudy.decide(50, per, blocks, 1));
        assertEquals(ListRecallStudy.Decision.CONTINUE, ListRecallStudy.decide(96, per, blocks, 1));
        assertEquals(ListRecallStudy.Decision.UNDECIDED_AT_CAP, ListRecallStudy.decide(960, per, blocks, blocks)); // .96 sits inside the final interval
    }

    /** The declared bar: n = 6 items (1,236 chunks), 10 lists per draw, blocks of 10 draws, at most 10 blocks. */
    @Tag("slow")
    @Test
    void theBar() throws Exception {
        Path out = Path.of(System.getProperty("qio.out", "target/list-store-recall"));
        var verdict = ListRecallStudy.bar(out, 6, 10, 10, 10, 100, Integer.getInteger("qio.threads", 4), ListRecall.standard(MotorParams.working()));
        System.out.println(Files.readString(out.resolve("study.log")));
        assertEquals(ListRecallStudy.Decision.MET, verdict);
    }
}
