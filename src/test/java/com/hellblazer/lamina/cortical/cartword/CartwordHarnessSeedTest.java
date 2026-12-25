// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import org.junit.jupiter.api.Test;

import java.util.SplittableRandom;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** lamina-6up: the hold-noise seeds of {@link CartwordNoiseAsymmetry} as they stood at 5997dfe, 20261212 + draw. */
class CartwordHarnessSeedTest {

    @Test
    void holdNoiseStreams() {
        long[] seeds = {20261212L, 20261213L, 20261214L};
        SplittableRandom[] actual = CartwordNoiseAsymmetry.holdNoiseRngs(seeds.length);
        assertEquals(seeds.length, actual.length);
        for (int b = 0; b < seeds.length; b++) {
            assertArrayEquals(new SplittableRandom(seeds[b]).longs(8).toArray(), actual[b].longs(8).toArray(), "draw " + b);
        }
    }
}
