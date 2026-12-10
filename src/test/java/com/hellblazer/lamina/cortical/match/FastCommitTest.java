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
 * lamina-63u, fourth round: the fast-commit gain A of {@link Commitment#learn} (eq 12's rate {@code alpha (1 + A (1 - k_J))}) against its
 * closed form, the one-trial movement of an uncommitted chunk toward {@code x / sum x}, the allocation of the step, and the equivalence of
 * A = 0 to the commitment search of 6dea6d7.
 */
class FastCommitTest {

    static final float DT = 1f / 256;

    static double f(double c) { return c * c / (c * c + 0.75 * 0.75); }

    static final float[] X = {.01f, .02f, .03f};
    static final double TOTAL = .06;

    static SparseRows rows(float... w) {
        return new SparseRows(1, 3, new int[] {0, 3}, new int[] {0, 1, 2}, w);
    }

    /** Distance of the template from x / X, as a fraction of the start's: 1 less the fraction of the way moved. */
    static double left(SparseRows w, float[] w0) {
        double d0 = 0, d1 = 0;
        for (int i = 0; i < 3; i++) {
            double t = X[i] / TOTAL;
            d0 += (w0[i] - t) * (w0[i] - t);
            d1 += (w.value()[i] - t) * (w.value()[i] - t);
        }
        return Math.sqrt(d1 / d0);
    }

    /**
     * Constant x and c, k held at 0, 1 and .5: the template relaxes to x / X as {@code exp(-alpha A (1 - k) f(c) X t)}, the fast term
     * alone (the slow law is eq 12's, in the kit). An uncommitted chunk moves 90 percent or more in well under a time unit at A = 1000.
     */
    @Test
    void uncommittedChunkRelaxesAtTheClosedFormRate() {
        float[] w0 = {.6f, .1f, .3f};
        double fc = f(1);
        for (float kv : new float[] {0f, .5f, 1f}) {
            SparseRows w = rows(w0.clone());
            var commit = new Commitment(1, new CommitParams(1f, 0f, 1000f));
            commit.set(0, kv);
            int steps = 256; // one time unit
            for (int s = 0; s < steps; s++) {
                commit.learn(w, X, 0, new float[] {1f}, 0, DT, 1f);
            }
            double expect = Math.exp(-1.0 * 1000 * (1 - kv) * fc * TOTAL * 1.0);
            assertEquals(expect, left(w, w0), 1e-5 + 1e-3 * expect, "k " + kv);
        }
        SparseRows w = rows(w0.clone());
        var commit = new Commitment(1, new CommitParams(1f, 0f, 1000f));
        for (int s = 0; s < 64; s++) { // a quarter of a time unit
            commit.learn(w, X, 0, new float[] {1f}, 0, DT, 1f);
        }
        assertTrue(left(w, w0) < .1, "an uncommitted chunk moves 90 percent in a quarter of a time unit: " + left(w, w0));
    }

    /**
     * k charges while the chunk learns, so the fast window closes: with {@code dk/dt = gamma f (1 - k)} the exponent is
     * {@code alpha X A (1 - exp(-gamma f t)) / gamma}. At a trial's own numbers (X = .0058, the total item activity of a 2-item list's end; f(1);
     * five time units; gamma 1) and A = 1000 the closed form moves a template 99.6 percent of the way; at A = 100, 43 percent, the failed first pass.
     */
    @Test
    void windowClosesAtTheClosedFormExponent() {
        float[] w0 = {.6f, .1f, .3f};
        double fc = f(1), gamma = 1, a = 20;
        SparseRows w = rows(w0.clone());
        var commit = new Commitment(1, new CommitParams((float) gamma, 0f, (float) a));
        float[] c = {1f};
        int steps = 256 * 5;
        for (int s = 0; s < steps; s++) {
            commit.learn(w, X, 0, c, 0, DT, 1f);
            commit.charge(c, 0, DT);
        }
        double exponent = TOTAL * a * (1 - Math.exp(-gamma * fc * 5)) / gamma;
        assertEquals(Math.exp(-exponent), left(w, w0), 5e-3 * Math.exp(-exponent));
        assertTrue(commit.k(0) > .95f);

        double fc5 = f(1);
        double xTwoItems = .0058;
        for (double[] row : new double[][] {{1000, .995}, {100, .43}}) {
            double moved = 1 - Math.exp(-xTwoItems * row[0] * (1 - Math.exp(-gamma * fc5 * 5)) / gamma);
            assertEquals(row[1], moved, .01, "A " + row[0]);
        }
    }

    /** At A = 0 nothing is written; at k = 1 the fast term writes nothing at any A. */
    @Test
    void offAndCommittedWriteNothing() {
        float[] w0 = {.6f, .1f, .3f};
        SparseRows w = rows(w0.clone());
        var off = new Commitment(1, new CommitParams(1f, 1f, 0f));
        for (int s = 0; s < 100; s++) {
            off.learn(w, X, 0, new float[] {1f}, 0, DT, 1f);
        }
        assertTrue(Arrays.equals(w0, w.value()));
        var full = new Commitment(1, new CommitParams(1f, 1f, 1000f));
        full.set(0, 1f);
        for (int s = 0; s < 100; s++) {
            full.learn(w, X, 0, new float[] {1f}, 0, DT, 1f);
        }
        assertTrue(Arrays.equals(w0, w.value()));
        var shut = new Commitment(1, new CommitParams(1f, 1f, 1000f)); // no chunk activity: no learning
        shut.learn(w, X, 0, new float[] {0f}, 0, DT, 1f);
        assertTrue(Arrays.equals(w0, w.value()));
    }

    @Test
    void learnAllocatesNothing() {
        SparseRows w = rows(.6f, .1f, .3f);
        var commit = new Commitment(1, new CommitParams(1f, 0f, 1000f));
        float[] c = {1f};
        for (int k = 0; k < 20000; k++) {
            commit.learn(w, X, 0, c, 0, DT, 1f);
            commit.set(0, 0f);
        }
        var bean = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        long id = Thread.currentThread().threadId();
        long before = bean.getThreadAllocatedBytes(id);
        for (int k = 0; k < 20000; k++) {
            commit.learn(w, X, 0, c, 0, DT, 1f);
            commit.set(0, 0f);
        }
        assertTrue(bean.getThreadAllocatedBytes(id) - before < 4096, "allocated " + (bean.getThreadAllocatedBytes(id) - before));
    }

    @Test
    void gainIsChecked() {
        assertThrows(IllegalArgumentException.class, () -> new CommitParams(1f, 0f, -1f));
        assertThrows(IllegalArgumentException.class, () -> new CommitParams(1f, 0f, Float.POSITIVE_INFINITY));
        assertEquals(0f, new CommitParams(1f, 1f).fast());
    }

    // ------------------------------------------------------------------------------------------ the search itself

    /** A trial's winner and how far its template moved toward x / sum x (x at the trial's end), as in {@code Kg14CapabilitySearch}'s check. */
    static double[] oneTrial(float fast) {
        Kg14Description d = CommitmentTest.randomStart(Kg14Description.seeded(4, 5, Kg14Params.CHOSEN));
        var s = new SearchLearner(d, Precision.COMPENSATED, 1.0 / 256, 1f, Kg14Selection.PRINTED, MatchParams.kg14(0f, MatchKind.SHAPE), 40,
                                  new CommitParams(1f, 0f, fast));
        SparseRows rows = s.circuit().law().weights();
        float[] before = rows.value().clone();
        var tr = s.present(1);
        assertTrue(tr.winner() >= 0);
        float[] x = s.circuit().lower().state();
        double total = 0;
        for (int i = 0; i < rows.cols(); i++) {
            total += x[i];
        }
        double d0 = 0, d1 = 0;
        int j = tr.winner();
        for (int q = rows.start()[j]; q < rows.start()[j + 1]; q++) {
            double t = x[rows.column()[q]] / total;
            d0 += (before[q] - t) * (before[q] - t);
            d1 += (rows.value()[q] - t) * (rows.value()[q] - t);
        }
        return new double[] {1 - Math.sqrt(d1 / d0), s.match().commitment().k(j)};
    }

    /** The first winning trial of an uncommitted chunk writes the list into its template, and commits it; with A = 0 it moves a few percent. */
    @Test
    void firstWinningTrialWritesTheTemplate() {
        double[] slow = oneTrial(0f), fast = oneTrial(1000f);
        assertTrue(slow[0] < .2, "A = 0: " + slow[0]);
        assertTrue(fast[0] > .9, "A = 1000: " + fast[0]);
        assertTrue(fast[1] > .5, "the chunk is committed by the trial: k " + fast[1]);
    }

    /** The commitment search of 6dea6d7 with A = 0: the digest below was taken on that code, by the same method, on a clean checkout. */
    static long digest(MatchKind kind, CommitParams commit) {
        Kg14Description d = CommitmentTest.randomStart(Kg14Description.seeded(4, 5, Kg14Params.CHOSEN));
        var s = new SearchLearner(d, Precision.COMPENSATED, 1.0 / 256, 1f, Kg14Selection.PRINTED, MatchParams.kg14(.9f, kind), 40, commit);
        long h = 17;
        for (int t = 1; t <= 70; t++) {
            var tr = s.present(t);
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
        h = 31 * h + Arrays.hashCode(exact);
        for (int j = 0; j < d.chunkCount(); j++) {
            h = 31 * h + Float.floatToIntBits(s.match().commitment().k(j));
        }
        return h;
    }

    static final long DIGEST_COMMIT_SHAPE = -1338077979572886136L; // 6dea6d7
    static final long DIGEST_COMMIT_OVERLAP = -8615990706307354515L; // 6dea6d7

    @Test
    void fastGainOffIsTheCommitmentSearchBitForBit() {
        assertEquals(DIGEST_COMMIT_SHAPE, digest(MatchKind.SHAPE, new CommitParams(1f, 1f)));
        assertEquals(DIGEST_COMMIT_OVERLAP, digest(MatchKind.OVERLAP, new CommitParams(1f, 1f)));
        assertEquals(DIGEST_COMMIT_SHAPE, digest(MatchKind.SHAPE, new CommitParams(1f, 1f, 0f)));
    }

    /** Not vacuous: with a fast gain the same trials come out differently. */
    @Test
    void fastGainChangesTheTrials() {
        assertTrue(digest(MatchKind.SHAPE, new CommitParams(1f, 1f, 1000f)) != digest(MatchKind.SHAPE, new CommitParams(1f, 1f)));
    }
}
