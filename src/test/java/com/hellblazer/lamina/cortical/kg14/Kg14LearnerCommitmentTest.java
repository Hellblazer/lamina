// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.match.SearchLearner;
import com.hellblazer.lamina.cortical.pathway.SparseRows;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-nao, lamina-ym2: the learner at the production parameters of {@link Kg14ScaleLearned#learner} (printed alpha, fast commit at alpha A =
 * 1000, gamma 1, identity reset, eligibility read from working memory) on the 64-list field of seed 3 at n = 4, two passes.
 *
 * <p>The commitment and the tag are one state: a chunk newly tagged has {@code k >= .99} (before lamina-nao the winner's {@code k} was about
 * .92 and the chunk kept about 80 alpha of fast commit); a chunk without a tag holds {@code k = 0} after every trial (before, a chunk reset in
 * two sibling trials reached k near 1 untagged and kept the template a sibling wrote). A tagged chunk is not rewritten by a trial of another
 * order of its item set beyond what alpha moves it, and every multi-item tagged chunk's template is ordered like its tag's list.
 *
 * <p>Each assertion fails on its own mutation: without {@code Commitment.complete} (k at tag time .92), without {@code Commitment.withdraw}
 * (k of untagged chunks above 0), with a gate charged at the winner's signal (the exponent control, below, fails or the tagged chunks of a
 * family are shut), and a gamma of .3 changes the k a trial's winner reaches before the tag (see {@code CommitmentTest}).
 */
class Kg14LearnerCommitmentTest {

    static final int N = 4;
    /** Seed 3: at n = 4 seeds 1, 2, 5, 6 and 7 leave one to four weak chunks that never cross the selection level (a start property, not a learning one); 3 and 4 give every list a chunk. */
    static final int SEED = 3;
    /** The largest change of a tagged chunk's weight row, in L1, that one trial of another order of its set may make: alpha .001 moves it by about 1e-4. */
    static final double EPS = 1e-3;

    /** The sum of absolute weights differences of row j. */
    static double rowChange(SparseRows w, float[] before, float[] after, int j) {
        double d = 0;
        for (int q = w.start()[j]; q < w.start()[j + 1]; q++) {
            d += Math.abs(after[q] - before[q]);
        }
        return d;
    }

    static float weight(SparseRows w, float[] v, int j, int item) {
        for (int q = w.start()[j]; q < w.start()[j + 1]; q++) {
            if (w.column()[q] == item) {
                return v[q];
            }
        }
        return Float.NaN;
    }

    static boolean orderedLike(SparseRows w, float[] v, int j, int[] list) {
        for (int p = 0; p < list.length; p++) {
            for (int q = p + 1; q < list.length; q++) {
                if (!(weight(w, v, j, list[p]) > weight(w, v, j, list[q]))) {
                    return false;
                }
            }
        }
        return true;
    }

    static String set(int[] list) {
        int[] s = list.clone();
        Arrays.sort(s);
        return Arrays.toString(s);
    }

    @Test
    void theTagIsTheCommitmentAndASiblingTrialDoesNotRewriteATaggedChunk() {
        Kg14Description st = Kg14Fixture.field(SEED, N);
        Kg14Description start = Kg14CapabilityLearned.calibratedField(st, SEED);
        SearchLearner l = Kg14ScaleLearned.learner(start, Kg14ScaleLearned.PRINTED);
        SparseRows w = l.circuit().law().weights();
        int nc = start.chunkCount();
        int[][] orders = start.orders();
        assertEquals(1f, l.match().commitment().params().rate(), 0f, "gamma 1, the harness's recorded value; at .3 a winner's k before its tag is .5, not .9");
        int newlyTagged = 0, siblingTrials = 0, withdrawn = 0;
        double largest = 0;
        for (int pass = 1; pass <= 2; pass++) {
            for (int t = 0; t < nc; t++) {
                float[] before = w.value().clone();
                int[] tagBefore = new int[nc];
                for (int j = 0; j < nc; j++) {
                    tagBefore[j] = l.tags().tag(j);
                }
                l.present((pass - 1) * nc + t + 1);
                var commit = l.match().commitment();
                for (int j = 0; j < nc; j++) {
                    int tag = l.tags().tag(j);
                    if (tag < 0) {
                        assertEquals(0f, commit.k(j), 0f, "pass " + pass + " trial " + t + ": chunk " + j + " holds no tag, so no commitment");
                        withdrawn++;
                    } else if (tagBefore[j] < 0) {
                        newlyTagged++;
                        assertTrue(commit.k(j) >= .99f, "pass " + pass + " trial " + t + ": chunk " + j + " took a tag with k " + commit.k(j));
                    } else if (tag != t && set(orders[tag]).equals(set(orders[t]))) {
                        siblingTrials++;
                        double d = rowChange(w, before, w.value(), j);
                        largest = Math.max(largest, d);
                        assertTrue(d < EPS, "chunk " + j + " tagged " + Arrays.toString(orders[tag]) + " moved by " + d + " in the trial of "
                                            + Arrays.toString(orders[t]));
                    }
                }
            }
            for (int j = 0; j < nc; j++) {
                int tag = l.tags().tag(j);
                if (tag >= 0 && orders[tag].length > 1) {
                    assertTrue(orderedLike(w, w.value(), j, orders[tag]), "pass " + pass + ": chunk " + j + " is tagged " + Arrays.toString(orders[tag])
                                                                          + " and its template is in another order");
                }
            }
        }
        assertEquals(nc, newlyTagged, "every list took a chunk in pass 1, and no tag is given twice");
        assertTrue(siblingTrials > 0, "the run has trials of another order of a tagged chunk's set: " + siblingTrials);
        assertTrue(withdrawn > 0);
        assertTrue(largest < EPS, "largest " + largest);
    }

    /**
     * Each gate is charged by its own chunk's mismatch and signal, so the exponent of the selection signal does not change what is learned
     * (lamina-ym2: with the gates charged through one arousal at the winner's signal, exponent 2 left lists without a chunk of their own).
     * Exponent 2, 4 and 8: every list is picked by the chunk that holds its tag after three passes.
     */
    @Test
    void theLearningOutcomeDoesNotDependOnTheSelectionExponent() {
        Kg14Description st = Kg14Fixture.field(SEED, N);
        Kg14Description start = Kg14CapabilityLearned.calibratedField(st, SEED);
        int nc = start.chunkCount();
        for (int e : new int[] {2, 4, 8}) {
            SearchLearner l = Kg14ScaleLearned.learner(start, Kg14ScaleLearned.PRINTED);
            l.match().selectionExponent(e);
            for (int pass = 1; pass <= 3; pass++) {
                for (int t = 0; t < nc; t++) {
                    l.present((pass - 1) * nc + t + 1);
                }
            }
            int[] asg = Kg14ScaleLearned.assignment(l.frozenDescription(), Kg14ScaleLearned.PRINTED);
            int exact = 0;
            for (int li = 0; li < nc; li++) {
                if (asg[li] >= 0 && l.tags().tag(asg[li]) == li) {
                    exact++;
                }
            }
            assertEquals(nc, exact, "exponent " + e + ": lists picked by the chunk tagged with them");
            assertEquals(nc, l.tags().committed(), "exponent " + e + ": every chunk holds a tag");
        }
    }
}
