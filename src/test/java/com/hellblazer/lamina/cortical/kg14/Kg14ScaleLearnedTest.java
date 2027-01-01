// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.Kg14ScaleLearned.Member;
import com.hellblazer.lamina.cortical.kg14.Kg14ScaleLearned.Miss;
import com.hellblazer.lamina.cortical.kg14.Kg14ScaleLearned.Trial;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
     * Every chunk commits and every list reads exact on the five draws that left one or two lists without a chunk at a trial horizon of 300 (lamina-e73).
     */
    @ParameterizedTest
    @ValueSource(ints = {1, 2, 5, 6, 7})
    void smallFieldTrainsAndScoresExactByTag(int seed) {
        int n = 4;
        Kg14Description st = Kg14Fixture.field(seed, n);
        var t = Kg14ScaleLearned.train(st, seed, Kg14ScaleLearned.PRINTED, Kg14ScaleLearned.MAX_PASSES, p -> {});
        assertTrue(t.settled(), "plateau reached in " + t.passes() + " passes");
        List<Member> ms = Kg14ScaleLearned.members(st, n, seed, false);
        List<Trial> tr = Kg14ScaleLearned.score("learn", t.frozen(), Kg14ScaleLearned.PRINTED, t.tag(), st, n, seed, ms);
        assertEquals(64, Arrays.stream(t.tag()).filter(x -> x >= 0).count(), "chunks committed");
        assertEquals(64, tr.stream().filter(Trial::exact).count(), "exact by tag");
        for (Trial x : tr) {
            assertEquals(x.exact(), x.winner() >= 0 && t.tag()[x.winner()] == x.chunk(), "exact means the winner carries this list's identity");
            if (!x.exact() && x.winner() >= 0 && t.tag()[x.winner()] >= 0) {
                assertEquals(Kg14ScaleLearned.classify(x.list(), st.orders()[t.tag()[x.winner()]]), x.miss());
            }
        }
    }

    // ------------------------------------------------------------------------------------------ resume after a stop

    private static final int N = 4, SEED = 5;

    private static void assertSameCheckpoint(Kg14ScaleLearned.Checkpoint a, Kg14ScaleLearned.Checkpoint b) {
        assertEquals(a.pass(), b.pass());
        assertEquals(a.still(), b.still());
        assertArrayEquals(a.hi(), b.hi(), "weights hi");
        assertArrayEquals(a.lo(), b.lo(), "weights lo (the compensation)");
        assertArrayEquals(a.commit(), b.commit(), "commitments");
        assertArrayEquals(a.tag(), b.tag(), "committed identities");
    }

    /**
     * A run continued from the checkpoint of pass 1 or 2 is the run that was not stopped: every later pass line, the final weights (hi and the
     * compensation lo), commitments and tags are bit for bit the same, through a write and read of the checkpoint file.
     */
    @Test
    void resumeFromACheckpointIsTheRunThatWasNotStopped(@TempDir Path dir) throws IOException {
        Kg14Description st = Kg14Fixture.field(SEED, N);
        List<Kg14ScaleLearned.Checkpoint> cks = new ArrayList<>();
        List<Kg14ScaleLearned.Pass> rows = new ArrayList<>();
        int cap = 4;
        var whole = Kg14ScaleLearned.train(st, SEED, Kg14ScaleLearned.PRINTED, cap, new Kg14ScaleLearned.PassSink() {
            @Override
            public void pass(Kg14ScaleLearned.Pass p) { rows.add(p); }

            @Override
            public void checkpoint(Kg14ScaleLearned.Checkpoint c) { cks.add(c); }
        });
        assertTrue(cks.size() >= 3, "the run must go past pass 2 for the test to say anything: " + cks.size() + " passes");
        for (int from = 1; from <= 2; from++) {
            Path f = dir.resolve("ck" + from + ".bin");
            Kg14ScaleLearned.saveCheckpoint(f, N, SEED, cks.get(from - 1));
            var loaded = Kg14ScaleLearned.loadCheckpoint(f, N, SEED);
            assertSameCheckpoint(cks.get(from - 1), loaded);
            List<Kg14ScaleLearned.Checkpoint> later = new ArrayList<>();
            List<Kg14ScaleLearned.Pass> laterRows = new ArrayList<>();
            var resumed = Kg14ScaleLearned.train(st, SEED, Kg14ScaleLearned.PRINTED, cap, new Kg14ScaleLearned.PassSink() {
                @Override
                public void pass(Kg14ScaleLearned.Pass p) { laterRows.add(p); }

                @Override
                public void checkpoint(Kg14ScaleLearned.Checkpoint c) { later.add(c); }
            }, () -> false, loaded);
            assertEquals(whole.passes(), resumed.passes());
            assertEquals(whole.settled(), resumed.settled());
            assertArrayEquals(whole.tag(), resumed.tag());
            assertArrayEquals(whole.frozen().w(), resumed.frozen().w());
            assertEquals(cks.size() - from, later.size(), "only the passes after the checkpoint are run");
            for (int q = 0; q < later.size(); q++) {
                assertSameCheckpoint(cks.get(from + q), later.get(q));
                var a = rows.get(from + q);
                var b = laterRows.get(q);
                assertEquals(a.pass(), b.pass());
                assertEquals(a.resets(), b.resets());
                assertEquals(a.noWinner(), b.noWinner());
                assertEquals(a.committed(), b.committed());
                assertEquals(a.steps(), b.steps());
                assertEquals(a.churn(), b.churn());
                assertArrayEquals(a.field(), b.field());
            }
        }
    }

    @Test
    void aCheckpointOfAnotherDrawOrSizeOrAShortFileIsRefused(@TempDir Path dir) throws IOException {
        Kg14Description st = Kg14Fixture.field(SEED, N);
        List<Kg14ScaleLearned.Checkpoint> cks = new ArrayList<>();
        Kg14ScaleLearned.train(st, SEED, Kg14ScaleLearned.PRINTED, 1, new Kg14ScaleLearned.PassSink() {
            @Override
            public void pass(Kg14ScaleLearned.Pass p) {}

            @Override
            public void checkpoint(Kg14ScaleLearned.Checkpoint c) { cks.add(c); }
        });
        Path f = dir.resolve("ck.bin");
        Kg14ScaleLearned.saveCheckpoint(f, N, SEED, cks.get(0));
        assertThrows(IOException.class, () -> Kg14ScaleLearned.loadCheckpoint(f, N, SEED + 1));
        assertThrows(IOException.class, () -> Kg14ScaleLearned.loadCheckpoint(f, N + 1, SEED));
        byte[] bytes = Files.readAllBytes(f);
        Files.write(f, Arrays.copyOf(bytes, bytes.length - 8));
        assertThrows(IOException.class, () -> Kg14ScaleLearned.loadCheckpoint(f, N, SEED), "a file cut short is not read as a checkpoint");
        Kg14Description other = Kg14Fixture.field(SEED, N + 1);
        var small = new Kg14ScaleLearned.Checkpoint(1, 0, new float[3], new float[3], new float[2], new int[2]);
        var learner = Kg14ScaleLearned.learner(Kg14CapabilityLearned.calibratedField(other, SEED), Kg14ScaleLearned.PRINTED);
        assertThrows(IllegalStateException.class, () -> Kg14ScaleLearned.restore(learner, small), "a checkpoint of another size does not fit");
    }

    private static String stripTimes(Path log) throws IOException {
        return String.join("\n", Files.readAllLines(log)).replaceAll("churn (\\d+), [0-9.]+ s;", "churn $1;").replaceAll("(?m), [0-9]+ s$", "");
    }

    /**
     * The driver: a run cut after pass 2 (the cap is the cut) and run again with the real cap gives the files of a run that was not cut: trial
     * rows, frozen weights, checkpoint, pass log. A draw that died while it was being scored is scored again without doubling its rows.
     */
    @Test
    void learnResumesAfterAKillAndScoresOnce(@TempDir Path dir) throws Exception {
        int cap = 4;
        Path clean = dir.resolve("clean"), cut = dir.resolve("cut");
        Kg14ScaleLearned.learn(clean, N, new int[] {SEED}, cap);
        assertTrue(Files.exists(clean.resolve("done-n4-seed5")));
        Kg14ScaleLearned.learn(cut, N, new int[] {SEED}, 2);
        // the kill after pass 2: nothing after the checkpoint of pass 2 exists
        Files.delete(cut.resolve("done-n4-seed5"));
        Files.delete(cut.resolve("trials-learn-n4.tsv"));
        Files.delete(cut.resolve("trials-learn-sn-n4.tsv"));
        Kg14ScaleLearned.learn(cut, N, new int[] {SEED}, cap);
        for (String f : List.of("trials-learn-n4.tsv", "trials-learn-sn-n4.tsv", "learned-n4-seed5.bin", "ckpt-n4-seed5.bin")) {
            assertArrayEquals(Files.readAllBytes(clean.resolve(f)), Files.readAllBytes(cut.resolve(f)), f);
        }
        assertEquals(stripTimes(clean.resolve("train-n4-seed5.log")), stripTimes(cut.resolve("train-n4-seed5.log")));
        // a draw that died while it was scored: its rows are there and its marker is not
        Files.delete(cut.resolve("done-n4-seed5"));
        Kg14ScaleLearned.learn(cut, N, new int[] {SEED}, cap);
        assertArrayEquals(Files.readAllBytes(clean.resolve("trials-learn-n4.tsv")), Files.readAllBytes(cut.resolve("trials-learn-n4.tsv")), "scored once");
        assertArrayEquals(Files.readAllBytes(clean.resolve("trials-learn-sn-n4.tsv")), Files.readAllBytes(cut.resolve("trials-learn-sn-n4.tsv")));
        // a finished draw is left alone
        byte[] before = Files.readAllBytes(cut.resolve("trials-learn-n4.tsv"));
        Kg14ScaleLearned.learn(cut, N, new int[] {SEED}, cap);
        assertArrayEquals(before, Files.readAllBytes(cut.resolve("trials-learn-n4.tsv")));
    }

    @Test
    void trimLogKeepsThePassesTheCheckpointCovers(@TempDir Path dir) throws IOException {
        Path log = dir.resolve("t.log");
        Files.write(log, List.of("n 4 seed 5 pass 1: x", "n 4 seed 5 pass 2: x", "n 4 seed 5 pass 3: x", "n 4 seed 5: 3 passes, settled, 9 s"));
        Kg14ScaleLearned.trimLog(log, 2);
        assertEquals(List.of("n 4 seed 5 pass 1: x", "n 4 seed 5 pass 2: x"), Files.readAllLines(log));
        Kg14ScaleLearned.trimLog(log, 0);
        assertEquals(List.of(), Files.readAllLines(log));
        Kg14ScaleLearned.trimLog(dir.resolve("none.log"), 0);
    }
}
