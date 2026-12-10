// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import com.hellblazer.lamina.cortical.kg14.Kg14Selection;
import com.hellblazer.lamina.cortical.pathway.Precision;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** lamina-63u, the WM-eligibility round: the item-set rule read from working memory ({@link WmEligibility}) instead of a teacher's key. */
class WmEligibilityTest {

    static final double DTD = 1.0 / 256;
    static final Kg14Description START = IdentityTagsTest.START;
    static final MatchParams IDENTITY = MatchParams.kg14(1f, MatchKind.IDENTITY);

    static SearchLearner learner(WmEligibility wm) {
        return new SearchLearner(START, Precision.COMPENSATED, DTD, 1f, Kg14Selection.PRINTED, IDENTITY, 60, null, true, null, wm);
    }

    /** Chunk j is eligible exactly when its item set is the set of items above the level, and a bigger or smaller set never is. */
    @Test
    void eligibleIsTheChunksWhoseSetIsTheActiveSet() {
        var wm = new WmEligibility(START);
        float[] signal = new float[START.items()];
        signal[0] = .006f;
        signal[2] = .009f;
        signal[3] = WmEligibility.ACTIVE; // not above the level
        assertEquals(2, wm.evaluate(signal));
        int eligible = 0;
        for (int j = 0; j < START.chunkCount(); j++) {
            assertEquals(Arrays.equals(START.sets()[j], new int[] {0, 2}), wm.eligible(j), "chunk " + j + " " + Arrays.toString(START.sets()[j]));
            eligible += wm.eligible(j) ? 1 : 0;
        }
        assertEquals(2, eligible, "the two orders of {0, 2}");
        assertEquals(0, wm.evaluate(new float[START.items()]));
        for (int j = 0; j < START.chunkCount(); j++) {
            assertFalse(wm.eligible(j), "nothing active: nothing eligible");
        }
    }

    /**
     * The census in a trial: at the end of each presentation the chunks read from working memory are the chunks of the list's item set,
     * for every list; no chunk is above the selection level before the read; the winner is of the list's set.
     */
    @Test
    void trialReadsTheListsItemSetFromWorkingMemory() {
        var wm = new WmEligibility(START);
        var l = learner(wm);
        int n = START.chunkCount(), won = 0;
        for (int t = 1; t <= n; t++) {
            var tr = l.present(t);
            for (int j = 0; j < n; j++) {
                assertEquals(Arrays.equals(START.sets()[j], START.sets()[t - 1]), wm.eligible(j), "list " + (t - 1) + " chunk " + j);
                assertEquals(wm.eligible(j), !l.tags().forbidden(j), "list " + (t - 1) + " chunk " + j + ": forbidden is the complement");
            }
            if (tr.winner() >= 0) {
                won++;
                assertTrue(Arrays.equals(START.sets()[tr.winner()], START.sets()[t - 1]), "trial " + t + ": the winner is of the list's own item set");
            }
        }
        assertEquals(0, l.wmEarlyTrials(), "no chunk crossed the selection level before the read");
        assertTrue(won > n / 2, "the search finds winners: " + won);
    }

    /**
     * The passing configuration with the item set read from working memory: IDENTITY, fast commit A = 1000, the WM rule, on the small field. The
     * chunks outside the set are shut only from the end of the presentation, so before the read every chunk may write: measured over these
     * trials the largest change of a chunk outside the list's set is 4.9e-4 (the chunks that learn move by .94), where the keyed rule's is 6e-8
     * ({@code IdentityTagsTest}). The winner is a chunk of the list's item set and takes the list's identity.
     */
    @Test
    void passingConfigurationWritesOutsideTheSetOnlyBeforeTheRead() {
        int[] key = IdentityTagsTest.setKey();
        var s = new SearchLearner(START, Precision.COMPENSATED, DTD, 1f, Kg14Selection.PRINTED, IDENTITY, 60, IdentityTagsTest.FAST, true, null, new WmEligibility(START));
        var w = s.circuit().law().weights();
        double outside = 0, inside = 0;
        int won = 0;
        for (int t = 1; t <= 24; t++) {
            float[] before = w.value().clone();
            var tr = s.present(t);
            double[] m = IdentityTagsTest.moved(before, w, key, t - 1);
            outside = Math.max(outside, m[0]);
            inside = Math.max(inside, m[1]);
            if (tr.winner() >= 0) {
                won++;
                assertTrue(Arrays.equals(START.sets()[tr.winner()], START.sets()[t - 1]), "trial " + t + ": the winner holds the list's item set");
                assertEquals(t - 1, s.tags().tag(tr.winner()), "trial " + t + ": and takes the list's identity");
            }
        }
        assertTrue(won > 0, "winners: " + won);
        assertTrue(outside < 2e-3, "a chunk outside the set moved by " + outside);
        assertTrue(inside > .5, "the chunks that learn are written: " + inside);
    }

    @Test
    void refusesAKeyAndNoTeacherAndAnotherField() {
        int[] key = new int[START.chunkCount()];
        var wm = new WmEligibility(START);
        assertThrows(IllegalArgumentException.class,
                     () -> new SearchLearner(START, Precision.COMPENSATED, DTD, 1f, Kg14Selection.PRINTED, IDENTITY, 60, null, true, key, wm));
        var other = new WmEligibility(Kg14Description.seeded(5, 5, Kg14Params.CHOSEN));
        assertThrows(IllegalArgumentException.class, () -> learner(other));
        assertThrows(IllegalStateException.class, () -> {
            var tags = new IdentityTags(START.chunkCount(), key);
            tags.restrict(new boolean[START.chunkCount()]);
        });
    }
}
