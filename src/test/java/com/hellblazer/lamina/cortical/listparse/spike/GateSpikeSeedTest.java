// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse.spike;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * lamina-6up: the gate and store spikes' seeds as at 5997dfe: trial seed 1000 * draw seed, member b's held noise from
 * seed + b. The noise values are the Box-Muller draws of seeds 11000, 11001 and 11002 at sd 0.5.
 */
class GateSpikeSeedTest {

    @Test
    void trialSeeds() {
        assertEquals(11000L, GateRecallSpike.trialSeed(11));
        assertEquals(11000L, GateLoadHoldSpike.trialSeed(11));
        assertEquals(11000L, ModulatoryStoreSpike.trialSeed(11));
    }

    @Test
    void memberNoise() {
        float[][] expected = {{0.5556556f, 0.16212296f, 0.31826645f, -0.71901023f},
                              {0.5568777f, 0.09485328f, -0.39249262f, -0.52551544f},
                              {0.7537952f, 0.3864902f, -0.4754904f, 0.90678436f}};
        for (float[][] actual : new float[][][] {GateRecallSpike.noise(11000L, 3, 4, 0.5f), GateLoadHoldSpike.noise(11000L, 3, 4, 0.5f)}) {
            for (int b = 0; b < expected.length; b++) assertArrayEquals(expected[b], actual[b], 1e-6f, "member " + b);
        }
    }
}
