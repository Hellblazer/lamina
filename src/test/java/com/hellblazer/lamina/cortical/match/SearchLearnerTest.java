// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14LearningProtocol;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import com.hellblazer.lamina.cortical.kg14.Kg14Selection;
import com.hellblazer.lamina.cortical.pathway.Precision;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-63u, the search trial on the 4-item field (64 chunks, every ordered list of 1 to 4 items, seed 5): at vigilance 0 it is
 * {@link Kg14LearningProtocol.Learner}'s trial bit for bit, and above it a template that fails the list is passed over.
 */
class SearchLearnerTest {

    static final double DT = 1.0 / 256;
    static final float ALPHA = 1f;

    static Kg14Description field() {
        return Kg14Description.seeded(4, 5, Kg14Params.CHOSEN);
    }

    @Test
    void zeroVigilanceIsTheLearnersTrialBitForBit() {
        Kg14Description d = field();
        var learner = new Kg14LearningProtocol.Learner(d, Precision.COMPENSATED, DT, ALPHA);
        var search = new SearchLearner(d, Precision.COMPENSATED, DT, ALPHA, Kg14Selection.PRINTED, MatchParams.kg14(0f));
        for (int t = 1; t <= 24; t++) { // singletons, pairs and the start of the triples
            var a = learner.present(t);
            var b = search.present(t);
            assertEquals(a.winner(), b.winner(), "winner of trial " + t);
            assertEquals(a.cross(), b.cross(), "crossing of trial " + t);
            assertEquals(a.end(), b.end(), "end of trial " + t);
            assertEquals(0, b.shut());
        }
        assertArrayEquals(learner.exactWeights(), exact(search), "the exact weights after 24 trials");
    }

    static double[] exact(SearchLearner s) {
        var law = s.circuit().law();
        double[] out = new double[law.weights().value().length];
        for (int p = 0; p < out.length; p++) {
            out[p] = law.exact(p);
        }
        return out;
    }

    /** On the structured field a chunk's own list is recognized by its own template: no chunk is passed over. */
    @Test
    void ownTemplateResonates() {
        Kg14Description d = field();
        var search = new SearchLearner(d, Precision.COMPENSATED, DT, 0.001f, Kg14Selection.PRINTED, MatchParams.kg14(.3f));
        int resonated = 0;
        for (int j : new int[] {4, 10, 40, 63}) { // pair, triple and quadruple chunks
            var t = search.present(j + 1);
            if (t.shut() == 0 && t.winner() == j) {
                resonated++;
            }
        }
        assertTrue(resonated >= 3, "own list, own template, vigilance .3: " + resonated + " of 4");
    }

    /**
     * A chunk whose template is peaked on the list's last item has the largest bottom-up input for the list and wins it with no search. Its
     * template fails the list (the pattern falls from the first item to the last): at vigilance .8 the chunk is shut, the search goes on to
     * another chunk, and at .3 it is not shut.
     */
    @Test
    void failingTemplateIsSearchedOn() {
        Kg14Description base = field();
        int nc = base.chunkCount(), j = 30;
        int[] list = base.orders()[j];
        float[] w = base.w();
        for (int i : base.sets()[j]) {
            w[i * nc + j] = i == list[list.length - 1] ? 2.0f : 0.2f;
        }
        Kg14Description d = new Kg14Description(base.items(), base.sets(), base.orders(), w, base.params());
        var free = new SearchLearner(d, Precision.COMPENSATED, DT, 1e-6f, Kg14Selection.PRINTED, MatchParams.kg14(0f)).presentList(1, list);
        var easy = new SearchLearner(d, Precision.COMPENSATED, DT, 1e-6f, Kg14Selection.PRINTED, MatchParams.kg14(.3f)).presentList(1, list);
        var strict = new SearchLearner(d, Precision.COMPENSATED, DT, 1e-6f, Kg14Selection.PRINTED, MatchParams.kg14(.8f)).presentList(1, list);
        assertEquals(j, free.winner(), "the peaked chunk wins on bottom-up input");
        assertEquals(0, easy.shut());
        assertEquals(j, easy.winner());
        assertTrue(strict.shut() >= 1, "the failing template was shut: " + strict);
        assertNotEquals(j, strict.winner());
        assertTrue(strict.end() > free.end(), "the search took longer: " + strict.end() + " against " + free.end());
    }
}
