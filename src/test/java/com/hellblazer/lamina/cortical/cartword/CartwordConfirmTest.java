// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The scorer of registration r093-05-w2a-det (lamina-4z4) is the capability study's W2a rule on the same trials, and its test is the registered one. */
class CartwordConfirmTest {

    @Test
    void theTrialsAreTheOnesTheCapabilityStudyDrawsAtThosePositions() {
        var positions = List.of(0, 1, 7, 49);
        var mine = CartwordConfirm.trials(positions);
        var theirs = CartwordCapability.draw("W2" + CartwordCapability.Noise.DET, 0, 50, (r, i) -> CartwordCapability.word(r, i % 2, CartwordCapability.Noise.DET, false, 0));
        for (int k = 0; k < positions.size(); k++) {
            var t = theirs[positions.get(k)];
            var m = mine[k];
            String at = "trial at position " + positions.get(k);
            assertEquals(t.segments, m.segments, at);
            assertEquals(t.noise, m.noise, at);
            assertEquals(t.gain, m.gain, at);
            assertEquals(t.noiseSeed, m.noiseSeed, at);
            assertEquals(t.word, m.word, at);
            assertEquals(t.finalOnset, m.finalOnset, at);
        }
    }

    /** On explored positions 0 to 49 the scorer's count equals the capability study's W2a DET round at reading D. */
    @Test
    void theScorerCountsWhatTheCapabilityStudyCountsOnExploredPositions() {
        var positions = IntStream.range(0, CartwordCapability.ROUND).boxed().toList();
        boolean[] pass = CartwordConfirm.passes(positions);
        int k = 0;
        for (boolean b : pass) {
            k += b ? 1 : 0;
        }
        int[] theirs = CartwordCapability.w2(CartwordCapability.Noise.DET).round(CartwordCapability.production(), 0, new StringBuilder());
        assertArrayEquals(new int[] {theirs[0], theirs[1]}, new int[] {k, pass.length});
    }

    @Test
    void aRoundOfOneHundredPassesAtNinetySixAndNotAtNinetyFive() {
        assertTrue(CartwordConfirm.upperTail(96, 100, 0.9) <= CartwordConfirm.ALPHA_ROUND);
        assertTrue(CartwordConfirm.upperTail(95, 100, 0.9) > CartwordConfirm.ALPHA_ROUND);
        assertEquals(1.0, CartwordConfirm.upperTail(0, 100, 0.9), 1e-12);
        assertEquals(Math.pow(0.9, 100), CartwordConfirm.upperTail(100, 100, 0.9), 1e-15);
    }
}
