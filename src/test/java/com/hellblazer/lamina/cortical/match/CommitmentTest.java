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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-63u, ART's uncommitted nodes ({@link Commitment}) against hand computations and closed forms, and the equivalence of the
 * search with no commitment to the search before the commitment existed.
 */
class CommitmentTest {

    static final float DT = 1f / 256;

    static double f(double c) { return c * c / (c * c + 0.75 * 0.75); }

    /** One Euler step of {@code dk/dt = gamma f(c) (1 - k)}: k = .25 at c = .5, gamma 2: .25 + 2 dt f(.5) .75. */
    @Test
    void chargeIsTheHandComputation() {
        Commitment m = new Commitment(2, new CommitParams(2f, 1f));
        m.set(0, .25f);
        m.charge(new float[] {.5f, 0f}, 0, DT);
        double fh = .25 / (.25 + .5625);
        assertEquals(fh, f(.5), 1e-12, "the hand value of f");
        assertEquals(.25 + 2 * DT * fh * .75, m.k(0), 1e-7);
        assertEquals(0f, m.k(1), "no activity, no commitment");
    }

    /**
     * The law at the signal a trial's winner has, not at c = 1. The winner's f(c) is about .5 (c = F0 = .75), so the five time units of a trial
     * leave k near .92 at gamma 1, not near 1 as the law at c = 1 (f .64 to .96) suggests (lamina-nao: gamma 1 was chosen for f near .9). The
     * tag is what completes the commitment, not the trial's length.
     */
    @Test
    void aTrialsWinnerLeavesKNearNinetyTwo() {
        Commitment m = new Commitment(1, new CommitParams(1f, 0f));
        float[] c = {.75f};
        assertEquals(.5, f(.75), 1e-12, "the winner's signal");
        for (int i = 0; i < 5 * 256; i++) {
            m.charge(c, 0, DT);
        }
        assertEquals(1 - Math.exp(-2.5), m.k(0), .005, "five time units at f .5");
        assertTrue(m.k(0) < .93f && m.k(0) > .91f, "k " + m.k(0));
    }

    /** The two ends of the commitment state: a completed chunk is 1 and a withdrawn one 0, and neither touches the other chunks. */
    @Test
    void completeAndWithdrawSetTheEnds() {
        Commitment m = new Commitment(3, new CommitParams(1f, 1f));
        m.set(0, .4f);
        m.set(1, .92f);
        m.set(2, .7f);
        m.complete(1);
        m.withdraw(0);
        assertEquals(0f, m.k(0));
        assertEquals(1f, m.k(1));
        assertEquals(.7f, m.k(2));
    }

    /** At a constant signal the law is linear: k(t) = 1 - exp(-gamma f t). One time unit of Euler steps is within .2 percent. */
    @Test
    void chargeFollowsTheClosedForm() {
        Commitment m = new Commitment(1, new CommitParams(1f, 0f));
        float[] c = {1f};
        int steps = 256 * 5;
        for (int s = 0; s < steps; s++) {
            m.charge(c, 0, DT);
        }
        double expected = 1 - Math.exp(-f(1) * 5);
        assertEquals(expected, m.k(0), 2e-3 * expected);
        assertTrue(m.k(0) > .95, "a chunk that learns for five time units is committed: " + m.k(0));
    }

    /** m_eff = (1 - k) + k m: 1 uncommitted, m committed, between in between. */
    @Test
    void blendIsTheHandComputation() {
        Commitment m = new Commitment(3, new CommitParams(1f, 1f));
        m.set(1, .5f);
        m.set(2, 1f);
        assertEquals(1f, m.blend(0, .2f), 0f);
        assertEquals(.6f, m.blend(1, .2f), 1e-7f);
        assertEquals(.2f, m.blend(2, .2f), 1e-7f);
    }

    /** dc += dt/4 (1 - c) R B beta k S: c = .3, k = .5, S = .8, beta 2: .3 + dt/4 .7 3 2 .5 .8 = .3 + dt .42. */
    @Test
    void biasIsTheHandComputation() {
        Commitment m = new Commitment(2, new CommitParams(1f, 2f));
        m.set(0, .5f);
        float[] c = {.3f, .3f};
        m.bias(c, 0, new float[] {.8f, .8f}, DT);
        assertEquals(.3 + DT * .7 * 3 * 2 * .5 * .8 / 4, c[0], 1e-7);
        assertEquals(.3f, c[1], 0f, "an uncommitted chunk gets no bias");
    }

    /** An uncommitted winner is never searched on, whatever its template; a committed one is, as before. */
    @Test
    void uncommittedChunkPassesEveryMatch() {
        SparseRows w = new SparseRows(1, 3, new int[] {0, 3}, new int[] {0, 1, 2}, new float[] {.8f, .1f, .1f});
        float[] x = {.05f, .05f, .9f}, c = {1f};
        var none = new Commitment(1, new CommitParams(1f, 0f));
        float raw = new MatchReset(w, MatchParams.kg14(.9f)).matchOf(x, 0, 1f, c, 0);
        assertTrue(raw < .5f, "the list is not the template: " + raw);
        assertEquals(1f, new MatchReset(w, MatchParams.kg14(.9f), none).matchOf(x, 0, 1f, c, 0), 0f);
        var full = new Commitment(1, new CommitParams(1f, 0f));
        full.set(0, 1f);
        assertEquals(raw, new MatchReset(w, MatchParams.kg14(.9f), full).matchOf(x, 0, 1f, c, 0), 1e-7f);
        var half = new Commitment(1, new CommitParams(1f, 0f));
        half.set(0, .5f);
        assertEquals(.5f + .5f * raw, new MatchReset(w, MatchParams.kg14(.9f), half).matchOf(x, 0, 1f, c, 0), 1e-6f);
    }

    @Test
    void stepAllocatesNothing() {
        SparseRows w = new SparseRows(2, 3, new int[] {0, 3, 5}, new int[] {0, 1, 2, 0, 1}, new float[] {.5f, .3f, .2f, .2f, .8f});
        var commit = new Commitment(2, new CommitParams(1f, 1f));
        MatchReset r = new MatchReset(w, MatchParams.kg14(.95f), commit);
        float[] x = {.1f, .1f, .6f}, c = {1f, .1f}, bu = {.4f, .2f};
        for (int k = 0; k < 20000; k++) { // warm up
            r.step(x, 0, c, 0, DT, bu);
            c[0] = 1f;
        }
        var bean = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        long id = Thread.currentThread().threadId();
        long before = bean.getThreadAllocatedBytes(id);
        for (int k = 0; k < 20000; k++) {
            r.step(x, 0, c, 0, DT, bu);
            c[0] = 1f;
        }
        assertTrue(bean.getThreadAllocatedBytes(id) - before < 4096, "allocated " + (bean.getThreadAllocatedBytes(id) - before));
        assertTrue(commit.k(0) > 0f);
    }

    @Test
    void parametersAreChecked() {
        assertThrows(IllegalArgumentException.class, () -> new CommitParams(0f, 1f));
        assertThrows(IllegalArgumentException.class, () -> new CommitParams(1f, -1f));
        assertThrows(IllegalArgumentException.class, () -> new Commitment(0, new CommitParams(1f, 1f)));
    }

    // ---------------------------------------------------------------------------------------------------- equivalence

    /**
     * With no commitment the search is the one of 3c3580f. The digest below was taken from that code (this file's {@link #digest} run on a
     * checkout without the commitment); it covers every trial's winner, crossing, end, shut count and match, and the exact weights, on the
     * 4-item field under the shape match and the overlap match.
     */

    static Kg14Description randomStart(Kg14Description st) {
        int chunks = st.chunkCount(), items = st.items();
        float[] w0 = st.w(), w = new float[w0.length];
        for (int j = 0; j < chunks; j++) {
            double sum = 0;
            int[] set = st.sets()[j];
            for (int i : set) {
                sum += w0[i * chunks + j];
            }
            var rng = new java.util.SplittableRandom(5 * 7_919L + j);
            for (int i : set) {
                w[i * chunks + j] = (float) (2 * sum / set.length * rng.nextDouble());
            }
        }
        return new Kg14Description(items, st.sets(), st.orders(), w, st.params());
    }

    static long digest(MatchKind kind, boolean viaCommitConstructor) {
        Kg14Description d = randomStart(Kg14Description.seeded(4, 5, Kg14Params.CHOSEN));
        MatchParams params = MatchParams.kg14(.99f, kind);
        var s = viaCommitConstructor
                ? new SearchLearner(d, Precision.COMPENSATED, 1.0 / 256, 1f, Kg14Selection.PRINTED, params, 40, null)
                : new SearchLearner(d, Precision.COMPENSATED, 1.0 / 256, 1f, Kg14Selection.PRINTED, params, 40);
        long h = 17;
        searched = 0;
        for (int t = 1; t <= 70; t++) {
            var tr = s.present(t);
            searched += tr.shut();
            h = 31 * h + tr.winner();
            h = 31 * h + tr.cross();
            h = 31 * h + tr.end();
            h = 31 * h + tr.shut();
            h = 31 * h + Float.floatToIntBits(tr.match());
        }
        var law = s.circuit().law();
        double[] exact = new double[law.weights().value().length];
        for (int p = 0; p < exact.length; p++) {
            exact[p] = law.exact(p);
        }
        return 31 * h + Arrays.hashCode(exact);
    }

    static final long DIGEST_SHAPE = 7543997558111314365L;
    static final long DIGEST_OVERLAP = 6952612553713686803L;
    static int searched;

    @Test
    void noCommitmentIsTheSearchBitForBit() {
        assertEquals(DIGEST_SHAPE, digest(MatchKind.SHAPE, true));
        assertEquals(DIGEST_OVERLAP, digest(MatchKind.OVERLAP, true));
        assertEquals(DIGEST_SHAPE, digest(MatchKind.SHAPE, false));
        assertTrue(searched > 0, "the digest covers trials that searched: " + searched);
    }

    /** Not vacuous: with a commitment the same trials come out differently. */
    @Test
    void commitmentChangesTheTrials() {
        Kg14Description d = Kg14Description.seeded(4, 5, Kg14Params.CHOSEN);
        var plain = new SearchLearner(d, Precision.COMPENSATED, 1.0 / 256, 1f, Kg14Selection.PRINTED, MatchParams.kg14(.9f, MatchKind.SHAPE), 40);
        var commit = new SearchLearner(d, Precision.COMPENSATED, 1.0 / 256, 1f, Kg14Selection.PRINTED, MatchParams.kg14(.9f, MatchKind.SHAPE), 40,
                                       new CommitParams(1f, 1f));
        for (int t = 1; t <= 10; t++) {
            plain.present(t);
            commit.present(t);
        }
        assertTrue(commit.match().commitment().committed(.5f) >= 1, "a chunk that won and learned is committed");
        assertTrue(plain.match().commitment() == null);
    }
}
