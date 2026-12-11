// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.Kg14ScaleLearned.Member;
import com.hellblazer.lamina.cortical.kg14.Kg14ScaleLearned.Miss;
import com.hellblazer.lamina.cortical.kg14.Kg14ScaleLearned.Trial;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** lamina-8t0 Phase A harness: the test set's size and sampling, the miss classes, the verdict rule, and a small trained field. */
class Kg14ScaleLearnedTest {

    /** Lists of length 1 to 3 at n items: 156, 259, 400, 585 for n = 6 to 9; 500 of length 4 (all 360 at n = 6); the prefixes are inside the set. */
    @Test
    void testSetHasTheDeclaredSize() {
        int[] short3 = {156, 259, 400, 585};
        for (int q = 0; q < Kg14ScaleLearned.SIZES.length; q++) {
            int n = Kg14ScaleLearned.SIZES[q];
            Kg14Description st = Kg14Fixture.field(5, n);
            List<Member> ms = Kg14ScaleLearned.members(st, n, 5, false);
            long len3 = ms.stream().filter(m -> m.inSet() && m.length() <= 3).count();
            long len4 = ms.stream().filter(m -> m.inSet() && m.length() == 4).count();
            assertEquals(short3[q], len3, "lists of 1 to 3 at " + n);
            assertEquals(Math.min(500, n * (n - 1) * (n - 2) * (n - 3)), len4, "length 4 at " + n);
            assertEquals(ms.size(), new HashSet<>(ms.stream().map(Member::chunk).toList()).size(), "no list twice");
            assertEquals(4, ms.stream().filter(Member::prefix).count());
            for (Member m : ms) {
                assertEquals(st.chunkSize(m.chunk()), m.length());
            }
        }
    }

    /** The sample is the same for the same (n, draw), differs between draws, and is uniform over the size-4 block (every list drawn once at n = 6). */
    @Test
    void sampleIsSeededAndWithoutReplacement() {
        Kg14Description st = Kg14Fixture.field(5, 7);
        var a = Kg14ScaleLearned.members(st, 7, 5, false);
        var b = Kg14ScaleLearned.members(st, 7, 5, false);
        assertEquals(a, b);
        var c = Kg14ScaleLearned.members(Kg14Fixture.field(6, 7), 7, 6, false);
        assertFalse(a.equals(c));
        Set<Integer> chunks = new HashSet<>();
        a.stream().filter(m -> m.length() == 4).forEach(m -> chunks.add(m.chunk()));
        assertEquals(500, chunks.size());
        Kg14Description st6 = Kg14Fixture.field(5, 6);
        assertEquals(360, Kg14ScaleLearned.members(st6, 6, 5, false).stream().filter(m -> m.length() == 4).count());
    }

    /** The continuity draws score only the four prefixes, and the prefix chunks code 0 / 0 1 / 0 1 2 / 0 1 2 3. */
    @Test
    void prefixOnlyMembersAreTheFourPrefixes() {
        Kg14Description st = Kg14Fixture.field(0, 8);
        var ms = Kg14ScaleLearned.members(st, 8, 0, true);
        assertEquals(4, ms.size());
        for (int q = 0; q < 4; q++) {
            assertArrayEquals(Kg14ScaleLearned.PREFIXES[q], st.orders()[ms.get(q).chunk()]);
            assertTrue(ms.get(q).prefix() && !ms.get(q).inSet());
        }
    }

    @Test
    void missClasses() {
        int[] l = {0, 1};
        assertEquals(Miss.EXACT, Kg14ScaleLearned.classify(l, new int[] {0, 1}));
        assertEquals(Miss.SUPER1, Kg14ScaleLearned.classify(l, new int[] {0, 1, 5}));
        assertEquals(Miss.SUPER1, Kg14ScaleLearned.classify(l, new int[] {5, 1, 0}), "order of the extra item does not matter");
        assertEquals(Miss.SUPER2PLUS, Kg14ScaleLearned.classify(l, new int[] {0, 1, 5, 6}));
        assertEquals(Miss.SAME_SET, Kg14ScaleLearned.classify(l, new int[] {1, 0}));
        assertEquals(Miss.SUBSET, Kg14ScaleLearned.classify(l, new int[] {1}));
        assertEquals(Miss.OTHER, Kg14ScaleLearned.classify(l, new int[] {0, 2}));
        assertEquals(Miss.OTHER, Kg14ScaleLearned.classify(l, new int[] {0, 2, 3}));
        assertEquals(Miss.NO_PICK, Kg14ScaleLearned.classify(l, null));
    }

    /** The bar is a Wilson lower bound of .95: 30 perfect lists cannot reach it, 150 can, one miss in 585 still passes. */
    @Test
    void verdictFollowsTheDeclaredBar() {
        assertTrue(Kg14ScaleLearned.verdict(30, 30).startsWith("no miss, underpowered"));
        assertEquals("PASS", Kg14ScaleLearned.verdict(150, 150));
        assertEquals("PASS", Kg14ScaleLearned.verdict(584, 585));
        assertEquals("FAIL", Kg14ScaleLearned.verdict(100, 150));
        assertEquals("FAIL", Kg14ScaleLearned.verdict(29, 30));
    }

    /** At 205 chunks the harness's baseline is lamina-8jf's out-of-sample result: every list exact on seed 5, as the pool held at n = 5 is the printed one. */
    @Test
    void baselineAtDesignSizeIsExact() {
        Kg14Description st = Kg14Fixture.field(5, 5);
        List<Member> ms = Kg14ScaleLearned.members(st, 5, 5, false);
        assertEquals(205, ms.size(), "the whole field is the test set at 5 items");
        List<Trial> printed = Kg14ScaleLearned.score("base", st, Kg14ScaleLearned.PRINTED, null, st, 5, 5, ms);
        List<Trial> held = Kg14ScaleLearned.score("base-sn", st, Kg14ScaleLearned.SN, null, st, 5, 5, ms);
        assertEquals(ms.size(), printed.stream().filter(Trial::exact).count());
        for (int i = 0; i < printed.size(); i++) {
            assertEquals(printed.get(i).winner(), held.get(i).winner(), "the two pools are the same rule at n = 5");
            assertEquals(printed.get(i).step(), held.get(i).step());
        }
    }

    /**
     * A trained 4-item field (64 chunks, the printed rule): training reaches the plateau and the scorer reads the lists by committed identity.
     * At this size one list stays without a chunk (the learner's trial ends with no winner), so the count is a floor and not 64: 63 of 64 chunks
     * commit and 63 lists read exact on seed 5; the test pins the harness, not the learner's coverage.
     */
    @Test
    void smallFieldTrainsAndScoresExactByTag() {
        int n = 4, seed = 5;
        Kg14Description st = Kg14Fixture.field(seed, n);
        var t = Kg14ScaleLearned.train(st, seed, Kg14ScaleLearned.PRINTED, Kg14ScaleLearned.MAX_PASSES, p -> {});
        assertTrue(t.settled(), "plateau reached in " + t.passes() + " passes");
        List<Member> ms = Kg14ScaleLearned.members(st, n, seed, false);
        List<Trial> tr = Kg14ScaleLearned.score("learn", t.frozen(), Kg14ScaleLearned.PRINTED, t.tag(), st, n, seed, ms);
        assertTrue(tr.stream().filter(Trial::exact).count() >= 60, "exact by tag " + tr.stream().filter(Trial::exact).count());
        for (Trial x : tr) {
            assertEquals(x.exact(), x.winner() >= 0 && t.tag()[x.winner()] == x.chunk(), "exact means the winner carries this list's identity");
            if (!x.exact() && x.winner() >= 0 && t.tag()[x.winner()] >= 0) {
                assertEquals(Kg14ScaleLearned.classify(x.list(), st.orders()[t.tag()[x.winner()]]), x.miss());
            }
        }
    }
}
