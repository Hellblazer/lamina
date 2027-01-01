// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.match.IdentityTags;
import com.hellblazer.lamina.cortical.match.Recognizer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** lamina-kz3: a trained field read with no teacher by {@link Recognizer}. */
class RecognizerTest {

    @Test
    void learnedListsAreNamedAndAnExchangedPairIsNot() {
        int[][] lists = {{0, 1, 2}, {3, 1}, {2, 3, 0}, {1, 2, 3, 0}, {4, 1, 3, 0, 2}}; // five items: the exchanged pair that the first level took
        var t = ListRecallStudy.train(5, 1, lists);
        var r = new Recognizer(t.frozen(), t.tagOf(), ListRecallStudy.DT, Recognizer.Params.CHOSEN);
        for (int i = 0; i < lists.length; i++) {
            assertEquals(i, r.recognize(lists[i]).identity(), "list " + i);
            assertEquals(IdentityTags.NONE, r.recognize(RecognizerStudy.nearMiss(lists[i], lists)).identity(), "near miss of list " + i);
        }
        assertArrayEquals(t.frozen().w(), r.field().w(), "nothing is learned");
    }

    @Test
    void aTagPerChunkIsNeeded() {
        var d = ListRecallStudy.field(5, 1);
        assertThrows(IllegalArgumentException.class, () -> new Recognizer(d, new int[1], ListRecallStudy.DT, Recognizer.Params.CHOSEN));
        assertThrows(IllegalArgumentException.class, () -> new Recognizer.Params(-1f, .5f));
    }
}
