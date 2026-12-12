// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import com.hellblazer.lamina.cortical.kg14.Kg14Selection;
import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.cortical.pathway.SparseRows;
import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-63u, fifth round: KG14's supervised reset. The tag, the identity-mismatch drive and the search it starts, against hand
 * computations; and the zero allocation of the step with a teacher. With no teacher the search is the earlier rounds' bit for bit
 * (CommitmentTest and FastCommitTest hold the digests of 3c3580f and 6dea6d7; they run unchanged on this code).
 */
class IdentityTagsTest {

    static final float DT = 1f / 256;
    static final double DTD = 1.0 / 256;

    static SparseRows rows() {
        return new SparseRows(2, 3, new int[] {0, 3, 5}, new int[] {0, 1, 2, 0, 1}, new float[] {.5f, .3f, .2f, .2f, .8f});
    }

    /** The selection signal of the identity match: c^8 / (c^8 + .2^8). */
    static float h(double c) { return (float) (Math.pow(c, 8) / (Math.pow(c, 8) + Math.pow(.2, 8))); }

    // ------------------------------------------------------------------------------------------------ the tag

    @Test
    void tagIsSetOnceByTheUntaggedWinner() {
        var t = new IdentityTags(4);
        t.present(7);
        t.commit(2);
        assertEquals(7, t.tag(2));
        assertEquals(1, t.committed());
        t.present(8);
        t.commit(2); // a tagged chunk keeps its identity
        assertEquals(7, t.tag(2));
        t.commit(3);
        assertEquals(8, t.tag(3));
        assertEquals(2, t.committed());
    }

    @Test
    void teacherOffTagsNothingAndMismatchesNothing() {
        var t = new IdentityTags(3);
        t.set(1, 4);
        t.present(IdentityTags.NONE);
        t.commit(0);
        assertEquals(IdentityTags.NONE, t.tag(0));
        for (int j = 0; j < 3; j++) {
            assertEquals(0f, t.mismatch(j), 0f);
        }
    }

    /** mu_J = 1 only for a chunk committed to a list other than the one presented. */
    @Test
    void mismatchIsTheTeachersComparison() {
        var t = new IdentityTags(3);
        t.set(0, 5);
        t.set(1, 6);
        t.present(5);
        assertEquals(0f, t.mismatch(0), 0f, "committed to this list");
        assertEquals(1f, t.mismatch(1), 0f, "committed to another");
        assertEquals(0f, t.mismatch(2), 0f, "uncommitted");
        t.present(9);
        assertEquals(1f, t.mismatch(0), 0f);
        assertEquals(1f, t.mismatch(1), 0f);
        assertEquals(0f, t.mismatch(2), 0f);
    }

    // ------------------------------------------------------------------------------------------------ the drive

    /** m = 1 - h(c_J*) mu_J*: hand value at c = 1 and 1 where there is no mismatch. */
    @Test
    void identityMatchIsTheHandComputation() {
        var tags = new IdentityTags(2);
        tags.set(0, 5);
        var r = new MatchReset(rows(), MatchParams.kg14(1f, MatchKind.IDENTITY), null, tags);
        float[] x = {.1f, .1f, .6f};
        tags.present(3);
        assertEquals(1f - h(1), r.matchOf(x, 0, .8f, new float[] {1f, 0f}, 0), 1e-6f);
        assertEquals(1f, r.matchOf(x, 0, .8f, new float[] {0f, 1f}, 0), 0f, "an uncommitted winner passes");
        tags.present(5);
        assertEquals(1f, r.matchOf(x, 0, .8f, new float[] {1f, 0f}, 0), 0f, "the list it is committed to");
        tags.release();
        assertEquals(1f, r.matchOf(x, 0, .8f, new float[] {1f, 0f}, 0), 0f, "no teacher");
        tags.present(3);
        assertEquals(1f, r.matchOf(x, 0, 0f, new float[] {1f, 0f}, 0), 0f, "no item on, no mismatch");
    }

    /** The drive psi s H mu charges the committed chunk's reset gate and shuts it; with the list it holds, nothing moves. */
    @Test
    void mismatchShutsTheChunkAndMatchLeavesItOpen() {
        for (int presented : new int[] {3, 5}) {
            var tags = new IdentityTags(2);
            tags.set(0, 5);
            tags.present(presented);
            var r = new MatchReset(rows(), MatchParams.kg14(1f, MatchKind.IDENTITY), null, tags);
            float[] x = {.1f, .1f, .6f}, c = {1f, 0f};
            for (int k = 0; k < 256; k++) {
                r.step(x, 0, c, 0, DT);
                if (presented == 5) {
                    c[0] = 1f; // the chunk is held up, as the circuit would
                }
            }
            if (presented == 3) {
                assertTrue(r.gate(0) > .5f, "gate " + r.gate(0));
                assertTrue(c[0] < .01f, "the shut chunk's activity is driven to 0: " + c[0]);
            } else {
                assertEquals(0f, r.gate(0), 0f);
                assertEquals(0f, r.arousal(), 0f);
                assertEquals(0f, r.drive(), 0f);
            }
            assertEquals(0f, r.gate(1), 0f, "the other chunk had no activity to charge");
        }
    }

    /**
     * lamina-ym2: a gate is charged by its own chunk's mismatch, {@code dt kappa psi s mu_j h(c_j)}, whoever the winner is; a chunk that holds
     * the presented list, or no list, is never charged, even beside a winner that is committed to another list. The earlier form charged every
     * chunk through one arousal driven by the winner's mismatch: the collateral gate of the second case, and no gate for the committed chunk in
     * the first (its winner held the list, so the node stayed at rest).
     */
    @Test
    void eachGateIsChargedByItsOwnMismatch() {
        var params = MatchParams.kg14(1f, MatchKind.IDENTITY);
        float[] x = {.1f, .1f, .6f};
        float s = .8f / (.8f + params.inputHalf());
        var tags = new IdentityTags(2);
        tags.set(0, 5); // committed to another list: mu 1
        tags.set(1, 3); // holds the list presented: mu 0
        tags.present(3);
        var a = new MatchReset(rows(), params, null, tags);
        a.step(x, 0, new float[] {.5f, 1f}, 0, DT); // the winner holds the list; the committed chunk beside it is charged by its own mismatch
        assertEquals(DT * params.kappa() * params.psi() * s * h(.5), a.gate(0), 1e-6f);
        assertEquals(0f, a.gate(1), 0f);
        assertEquals(0f, a.arousal(), 0f, "no orienting node");

        var b = new MatchReset(rows(), params, null, tags);
        b.step(x, 0, new float[] {1f, .9f}, 0, DT); // the winner is committed to another list; the chunk beside it holds this one and is not charged
        assertEquals(DT * params.kappa() * params.psi() * s * h(1), b.gate(0), 1e-6f);
        assertEquals(0f, b.gate(1), 0f, "no collateral gate");

        var u = new IdentityTags(2);
        u.set(0, 5); // chunk 1 is uncommitted
        u.present(3);
        var c = new MatchReset(rows(), params, null, u);
        c.step(x, 0, new float[] {1f, .9f}, 0, DT);
        assertEquals(0f, c.gate(1), 0f, "an uncommitted chunk is not charged");
    }

    @Test
    void stepAllocatesNothingWithATeacher() {
        var tags = new IdentityTags(2);
        tags.set(0, 5);
        tags.present(3);
        MatchReset r = new MatchReset(rows(), MatchParams.kg14(1f, MatchKind.IDENTITY), null, tags);
        float[] x = {.1f, .1f, .6f}, c = {1f, .1f};
        for (int k = 0; k < 20000; k++) { // warm up
            r.step(x, 0, c, 0, DT);
            c[0] = 1f;
        }
        var bean = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        long id = Thread.currentThread().threadId();
        long before = bean.getThreadAllocatedBytes(id);
        for (int k = 0; k < 20000; k++) {
            r.step(x, 0, c, 0, DT);
            c[0] = 1f;
            tags.present(3); // the trial-start fill allocates nothing either
        }
        assertTrue(bean.getThreadAllocatedBytes(id) - before < 4096, "allocated " + (bean.getThreadAllocatedBytes(id) - before));
    }

    @Test
    void identityMatchAndTagsGoTogether() {
        assertThrows(IllegalArgumentException.class, () -> new MatchReset(rows(), MatchParams.kg14(1f, MatchKind.IDENTITY)));
        assertThrows(IllegalArgumentException.class, () -> new MatchReset(rows(), MatchParams.kg14(.5f), null, new IdentityTags(2)));
        Kg14Description d = Kg14Description.seeded(4, 5, Kg14Params.CHOSEN);
        assertThrows(IllegalArgumentException.class, () -> new SearchLearner(d, Precision.COMPENSATED, DTD, 1f, Kg14Selection.PRINTED,
                                                                              MatchParams.kg14(.5f), 40, null, true));
        assertThrows(IllegalArgumentException.class, () -> new IdentityTags(0));
    }

    // ------------------------------------------------------------------------------------------------ eligibility

    @Test
    void keyForbidsTheChunksOutsideTheListsFamily() {
        var t = new IdentityTags(4, new int[] {0, 1, 0, 1});
        t.present(IdentityTags.NONE);
        for (int j = 0; j < 4; j++) {
            assertEquals(false, t.forbidden(j), "teacher off: nothing forbidden");
        }
        t.present(2); // list 2 is in family 0
        assertEquals(false, t.forbidden(0));
        assertEquals(true, t.forbidden(1));
        assertEquals(false, t.forbidden(2));
        assertEquals(true, t.forbidden(3));
        t.present(3);
        assertEquals(true, t.forbidden(0));
        assertEquals(false, t.forbidden(3));
        var none = new IdentityTags(4);
        none.present(2);
        for (int j = 0; j < 4; j++) {
            assertEquals(false, none.forbidden(j), "no key: nothing forbidden");
        }
        assertThrows(IllegalArgumentException.class, () -> new IdentityTags(4, new int[] {0, 1}));
        assertThrows(IllegalArgumentException.class, () -> new SearchLearner(START, Precision.COMPENSATED, DTD, 1f, Kg14Selection.PRINTED,
                                                                              MatchParams.kg14(.5f), 40, null, false, new int[START.chunkCount()]));
    }

    /**
     * With the item-set key a trial's winner is a chunk of the list's own item set whatever the random start would have chosen, the forbidden
     * chunks are not counted as resets, and with a key that puts every chunk in one family the trial is the unkeyed one, bit for bit.
     */
    @Test
    void winnerIsInTheListsFamilyAndOneFamilyIsTheUnkeyedTrial() {
        int n = START.chunkCount();
        int[] key = new int[n];
        java.util.Map<String, Integer> ids = new java.util.HashMap<>();
        for (int j = 0; j < n; j++) {
            key[j] = ids.computeIfAbsent(Arrays.toString(START.sets()[j]), k -> ids.size());
        }
        var keyed = new SearchLearner(START, Precision.COMPENSATED, DTD, 1f, Kg14Selection.PRINTED, MatchParams.kg14(1f, MatchKind.IDENTITY), 60, null, true, key);
        var free = learner();
        int outside = 0, won = 0;
        for (int t = 1; t <= 24; t++) {
            var f = free.present(t);
            var k = keyed.present(t);
            outside += f.winner() >= 0 && key[f.winner()] != key[t - 1] ? 1 : 0;
            if (k.winner() >= 0) {
                won++;
                assertEquals(key[t - 1], key[k.winner()], "trial " + t + ": the winner is of the list's own item set");
            }
            for (int j = 0; j < n; j++) {
                boolean shutOut = key[j] != key[t - 1];
                assertEquals(shutOut, keyed.tags().forbidden(j), "trial " + t + " chunk " + j + ": forbidden is the key's");
                if (shutOut) {
                    assertTrue(keyed.match().gate(j) >= 1f, "trial " + t + " chunk " + j + ": a forbidden chunk's gate stays at 1: " + keyed.match().gate(j));
                } else {
                    assertTrue(keyed.match().gate(j) < 1f, "trial " + t + " chunk " + j + ": an eligible chunk is not shut at 1: " + keyed.match().gate(j));
                }
            }
            assertTrue(k.shut() <= n - 1);
        }
        assertTrue(outside > 0, "the unkeyed search let a chunk of another item set win some of these lists: " + outside);
        assertTrue(won > 0, "the keyed search finds winners: " + won);

        var one = new SearchLearner(START, Precision.COMPENSATED, DTD, 1f, Kg14Selection.PRINTED, MatchParams.kg14(1f, MatchKind.IDENTITY), 60, null, true, new int[n]);
        var plain = learner();
        for (int t = 1; t <= 6; t++) {
            var a = plain.present(t);
            var b = one.present(t);
            assertEquals(a, b, "one family: trial " + t + " as the unkeyed trial");
        }
        assertTrue(Arrays.equals(plain.frozenDescription().w(), one.frozenDescription().w()));
    }

    /** The item-set key of {@link #START}: an id per item set. */
    static int[] setKey() {
        int n = START.chunkCount();
        int[] key = new int[n];
        java.util.Map<String, Integer> ids = new java.util.HashMap<>();
        for (int j = 0; j < n; j++) {
            key[j] = ids.computeIfAbsent(Arrays.toString(START.sets()[j]), k -> ids.size());
        }
        return key;
    }

    /** Fast commit at the passing configuration's A = 1000 (gamma 1, beta 0, as the harness). */
    static final CommitParams FAST = new CommitParams(1f, 0f, 1000f);

    /** The largest change of a tap of a chunk outside list {@code l}'s set, and of one inside it, over one trial. */
    static double[] moved(float[] before, SparseRows w, int[] key, int l) {
        double outside = 0, inside = 0;
        for (int j = 0; j < key.length; j++) {
            for (int q = w.start()[j]; q < w.start()[j + 1]; q++) {
                double d = Math.abs(w.value()[q] - before[q]);
                if (key[j] != key[l]) {
                    outside = Math.max(outside, d);
                } else {
                    inside = Math.max(inside, d);
                }
            }
        }
        return new double[] {outside, inside};
    }

    /**
     * The passing configuration on a small field: IDENTITY, fast commit A = 1000, the item-set key. Measured over these 24 trials (64 chunks, 4 items):
     * the largest change of a forbidden chunk's weight in a trial is 6e-8, one float step, against .94 for the chunks that learn. The forbidden
     * chunks are shut from the first step, not exactly inactive: eq 12 and the fast-commit write are scaled by f(c), which is 0 only at c = 0. The
     * winner of every trial that has one is a chunk of the list's own item set and takes the list's identity.
     */
    @Test
    void passingConfigurationLeavesForbiddenChunksNearlyUnchangedAndTheWinnerHoldsTheListsSet() {
        int[] key = setKey();
        var s = new SearchLearner(START, Precision.COMPENSATED, DTD, 1f, Kg14Selection.PRINTED, MatchParams.kg14(1f, MatchKind.IDENTITY), 60, FAST, true, key);
        SparseRows w = s.circuit().law().weights();
        double outside = 0, inside = 0;
        int won = 0;
        for (int t = 1; t <= 24; t++) {
            float[] before = w.value().clone();
            var tr = s.present(t);
            double[] m = moved(before, w, key, t - 1);
            outside = Math.max(outside, m[0]);
            inside = Math.max(inside, m[1]);
            if (tr.winner() >= 0) {
                won++;
                assertTrue(Arrays.equals(START.sets()[tr.winner()], START.sets()[t - 1]), "trial " + t + ": the winner holds the list's item set");
                assertEquals(t - 1, s.tags().tag(tr.winner()), "trial " + t + ": and takes the list's identity");
            }
        }
        assertTrue(won > 0, "winners: " + won);
        assertTrue(outside < 1e-6, "a forbidden chunk's weight moved by " + outside);
        assertTrue(inside > .5, "the chunks that learn are written: " + inside);
    }

    /** A hash of the first 40 trials on the random start (winner, crossing, end, resets, match) and of the frozen weights and tags: identity reset, no key, no working-memory rule. */
    static long digest(CommitParams commit) {
        var s = new SearchLearner(START, Precision.COMPENSATED, DTD, 1f, Kg14Selection.PRINTED, MatchParams.kg14(1f, MatchKind.IDENTITY), 60, commit);
        long h = 17;
        for (int t = 1; t <= 40; t++) {
            var tr = s.present(t);
            h = 31 * h + tr.winner();
            h = 31 * h + tr.cross();
            h = 31 * h + tr.end();
            h = 31 * h + tr.shut();
            h = 31 * h + Float.floatToIntBits(tr.match());
        }
        h = 31 * h + Arrays.hashCode(s.frozenDescription().w());
        for (int j = 0; j < START.chunkCount(); j++) {
            h = 31 * h + s.tags().tag(j);
        }
        return h;
    }

    // lamina-ym2 and lamina-nao changed the identity trial (a gate is charged by its own chunk's mismatch; a tag completes the commitment and a chunk without one holds none), so the
    // digests of a39d644 below no longer hold. Taken on this code, by the same method; the a39d644 values are kept to show the change is not nil.
    static final long DIGEST_IDENTITY = -8801674558516685502L;
    static final long DIGEST_IDENTITY_FAST = 8857324262848245847L;
    static final long DIGEST_IDENTITY_A39D644 = -7542947145978011079L;
    static final long DIGEST_IDENTITY_FAST_A39D644 = 5442686694048349401L;

    /** IDENTITY with no key and no working-memory rule, without and with fast commit, is the trial of lamina-ym2 and lamina-nao, bit for bit; and it is not a39d644's. */
    @Test
    void identityWithNoKeyIsPinned() {
        assertEquals(DIGEST_IDENTITY, digest(null));
        assertEquals(DIGEST_IDENTITY_FAST, digest(FAST));
        assertNotEquals(DIGEST_IDENTITY_A39D644, DIGEST_IDENTITY);
        assertNotEquals(DIGEST_IDENTITY_FAST_A39D644, DIGEST_IDENTITY_FAST);
    }

    // ------------------------------------------------------------------------------------------------ the search

    static final Kg14Description START = CommitmentTest.randomStart(Kg14Description.seeded(4, 5, Kg14Params.CHOSEN));

    static SearchLearner learner() {
        return new SearchLearner(START, Precision.COMPENSATED, DTD, 1f, Kg14Selection.PRINTED, MatchParams.kg14(1f, MatchKind.IDENTITY), 60);
    }

    /**
     * On the random start, list j is won by some chunk w. Committed to that list it is not reset; committed to another, it is shut for the
     * trial and the search goes on to a chunk that holds nothing, which takes the list's identity; committed to another and with every
     * chunk that wins before it committed too, one reset more per chunk.
     */
    @Test
    void committedToAnotherListIsResetAndTheSearchGoesOn() {
        int j = 40;
        var free = learner().present(j + 1);
        int w = free.winner();
        assertTrue(w >= 0 && w != j, "a chunk other than the list's own wins it from the random start: " + w);
        assertEquals(0, free.shut());

        var own = learner();
        own.tags().set(w, j);
        var t = own.present(j + 1);
        assertEquals(w, t.winner(), "committed to this list: the chunk still wins it");
        assertEquals(0, t.shut(), "and is not reset");
        assertEquals(free.cross(), t.cross(), "the trial is the free trial");

        var other = learner();
        other.tags().set(w, j + 1);
        var u = other.present(j + 1);
        assertEquals(1, u.shut(), "committed to another list: one reset");
        assertTrue(other.match().gate(w) > .01f, "the committed chunk's gate is charged: " + other.match().gate(w));
        assertNotEquals(w, u.winner(), "the search went on to another chunk");
        assertTrue(u.winner() >= 0, "and found one");
        assertEquals(j, other.tags().tag(u.winner()), "the chunk that took the list holds its identity");
        assertEquals(j + 1, other.tags().tag(w), "the shut chunk keeps its tag");
        assertTrue(u.cross() > free.cross(), "the search takes time");

        var two = learner();
        two.tags().set(w, j + 1);
        two.tags().set(u.winner(), j + 2);
        var v = two.present(j + 1);
        assertEquals(2, v.shut(), "two committed chunks in the way: two resets");
        assertTrue(v.winner() >= 0 && v.winner() != w && v.winner() != u.winner());
    }

    /**
     * A first pass over a block of lists: a trial that finds a winner tags it with that trial's list, and a trial that finds none tags
     * nothing, so the tags are as many as the trials that won, one list each. (On this random start 11 of the first 24 trials find no
     * winner, the chunks left being too weakly driven to cross; the count is not asserted, it is the harness's to report.)
     */
    @Test
    void firstPassTagsEachWinnerWithItsList() {
        var s = learner();
        int n = 24, won = 0;
        for (int t = 1; t <= n; t++) {
            var tr = s.present(t);
            if (tr.winner() >= 0) {
                won++;
                assertEquals(t - 1, s.tags().tag(tr.winner()), "trial " + t + " tagged its winner with its own list");
            }
            assertEquals(won, s.tags().committed(), "a trial with no winner tags nothing, one with a winner tags one chunk: trial " + t);
        }
        assertTrue(won >= 1, "some list found a chunk: " + won);
        int[] seen = new int[n];
        for (int j = 0; j < s.tags().chunks(); j++) {
            if (s.tags().tag(j) >= 0) {
                seen[s.tags().tag(j)]++;
            }
        }
        assertEquals(0, Arrays.stream(seen).filter(c -> c > 1).count(), "no list is held by two chunks after one pass");
    }

    static SearchLearner fastLearner() {
        return new SearchLearner(START, Precision.COMPENSATED, DTD, 1f, Kg14Selection.PRINTED, MatchParams.kg14(1f, MatchKind.IDENTITY), 60, FAST, true);
    }

    /**
     * lamina-nao: the tag and the commitment are one state. A trial that tags its winner completes the winner's commitment (k = 1, where the
     * winner's f(c) near .5 had left it near .9 at the trial's end), and no other chunk's commitment is set by the tag. Without a teacher no
     * chunk is tagged and none is completed. That k = 1 writes nothing at any A is {@code FastCommitTest.offAndCommittedWriteNothing}.
     */
    @Test
    void aTagIsTheCommitmentAndNothingElseIs() {
        var s = fastLearner();
        int tagged = 0;
        for (int t = 1; t <= 12; t++) {
            var tr = s.present(t);
            if (tr.winner() >= 0) {
                tagged++;
                assertEquals(1f, s.match().commitment().k(tr.winner()), 0f, "trial " + t + ": the chunk that took the identity is committed");
            }
        }
        assertTrue(tagged > 0, "winners: " + tagged);
        var k = s.match().commitment();
        for (int j = 0; j < START.chunkCount(); j++) {
            if (s.tags().tag(j) < 0) {
                assertEquals(0f, k.k(j), 0f, "chunk " + j + " holds no tag, so it holds no commitment: what a lost trial charged is withdrawn");
            } else {
                assertEquals(1f, k.k(j), 0f, "chunk " + j + " holds a tag");
            }
        }
        var free = new SearchLearner(START, Precision.COMPENSATED, DTD, 1f, Kg14Selection.PRINTED, MatchParams.kg14(1f, MatchKind.IDENTITY), 60, FAST, true);
        for (int t = 1; t <= 6; t++) {
            free.presentList(t, START.orders()[t - 1]); // no identity named: the teacher is off, nothing is tagged
        }
        assertEquals(0, free.tags().committed());
        for (int j = 0; j < START.chunkCount(); j++) {
            assertTrue(free.match().commitment().k(j) < 1f, "chunk " + j + ": no tag, no completed commitment");
        }
    }

    @Test
    void presentListWithoutATeacherIsRefused() {
        var plain = new SearchLearner(Kg14Description.seeded(4, 5, Kg14Params.CHOSEN), Precision.COMPENSATED, DTD, 1f, Kg14Selection.PRINTED,
                                      MatchParams.kg14(.5f), 40);
        assertThrows(IllegalStateException.class, () -> plain.presentList(1, new int[] {0, 1}, 3));
        assertEquals(null, plain.tags());
    }
}
