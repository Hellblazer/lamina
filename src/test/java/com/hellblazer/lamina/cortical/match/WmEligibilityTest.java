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
