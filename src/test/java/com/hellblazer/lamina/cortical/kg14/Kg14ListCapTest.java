// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** lamina-qio: the field accepts lists of 5 ({@link Kg14Params#LIST_CAP}); the field of 1 to 4 is what it was. */
class Kg14ListCapTest {

    @Test
    void theFieldOfOneToFourIsUnchanged() {
        var a = Kg14Description.seeded(6, 3, Kg14Params.CHOSEN);
        var b = Kg14Description.seeded(6, 3, Kg14Params.CHOSEN, Kg14Params.MAX_LIST);
        assertEquals(516, a.chunkCount());
        assertArrayEquals(a.w(), b.w());
        assertArrayEquals(a.sets(), b.sets());
        assertArrayEquals(a.orders(), b.orders());
    }

    @Test
    void theFieldOfFiveHasTheChunksOfFiveAndTheSameSmallerWeights() {
        var four = Kg14Description.seeded(5, 3, Kg14Params.CHOSEN);
        var five = Kg14Description.seeded(5, 3, Kg14Params.CHOSEN, 5);
        assertEquals(205, four.chunkCount());
        assertEquals(205 + 120, five.chunkCount()); // C(5,5) 5! = 120 chunks of 5 items
        int nc = five.chunkCount();
        for (int j = 0; j < nc; j++) {
            double sum = 0;
            for (int i : five.sets()[j]) {
                sum += five.w()[i * nc + j];
            }
            assertEquals(1.0, sum, 1e-5, "the weights of chunk " + j + " sum to 1");
            assertTrue(five.chunkSize(j) <= 5);
        }
        // the first 205 chunks are the field of 1 to 4 over the same draw: same r for sizes up to 4
        for (int j = 0; j < 205; j++) {
            assertArrayEquals(four.sets()[j], five.sets()[j]);
            for (int i : four.sets()[j]) {
                assertEquals(four.w()[i * 205 + j], five.w()[i * nc + j], 0f, "chunk " + j);
            }
        }
    }

    @Test
    void sixItemsInAChunkAreRefused() {
        int[][] sets = {{0, 1, 2, 3, 4, 5}};
        assertThrows(IllegalArgumentException.class,
                     () -> new Kg14Description(6, sets, sets, new float[] {.1f, .2f, .3f, .1f, .2f, .1f}, Kg14Params.CHOSEN));
    }
}
