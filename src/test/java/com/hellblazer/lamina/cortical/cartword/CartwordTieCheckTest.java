// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class CartwordTieCheckTest {
    // A small slice for wiring checks. The 150-position experiment is run separately.
    private static final List<Integer> POSITIONS = IntStream.range(0, 8).boxed().toList();

    @Test
    void zeroBiasMatchesTheConfirmationPassVector() {
        var expected = CartwordConfirm.passes(POSITIONS);
        var actual = CartwordTieCheck.score(POSITIONS, 0f);
        var pass = new boolean[actual.length];
        for (int i = 0; i < actual.length; i++) {
            assertEquals(POSITIONS.get(i).intValue(), actual[i].position());
            pass[i] = actual[i].pass();
        }
        assertArrayEquals(expected, pass);
    }

    @Test
    void positiveBiasFavorsTheRivalAndNegativeBiasKeepsTheWord() {
        var baseline = CartwordTieCheck.score(POSITIONS, 0f);
        var towardRival = CartwordTieCheck.score(POSITIONS, 1e-3f);
        var towardWord = CartwordTieCheck.score(POSITIONS, -1e-3f);
        for (int i = 0; i < baseline.length; i++) {
            int word = baseline[i].word();
            if (baseline[i].pass() && towardRival[i].endWinner() == CartwordCapability.chunkOf(1 - word)
                    && towardWord[i].endWinner() == CartwordCapability.chunkOf(word)) {
                // A rival can win at 600 ms while the target final item never qualifies for LEAD.
                assertFalse(towardRival[i].pass());
                assertTrue(towardWord[i].margin() > 0f);
                assertTrue(towardWord[i].pass());
                return;
            }
        }
        fail("No paired end-of-trial winner change in test slice: rival bias " + java.util.Arrays.toString(towardRival)
             + "; word bias " + java.util.Arrays.toString(towardWord));
    }
}
