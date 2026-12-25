// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** lamina-6up: both filling-in harnesses numbered their square displays from 5000 at 5997dfe, each with its own literal. */
class FillingInHarnessSeedTest {

    @Test
    void lightnessContrastHarness() {
        assertEquals(5000L, FillingInCapability.FIRST_SQUARE_SEED);
        assertArrayEquals(new long[] {5000L, 5001L, 5002L}, FillingInCapability.squareSeeds(FillingInCapability.FIRST_SQUARE_SEED, 3));
    }

    @Test
    void laminartHarness() {
        assertArrayEquals(new long[] {5000L, 5001L, 5002L}, FillingInLaminartCapability.squareSeeds(3));
    }
}
