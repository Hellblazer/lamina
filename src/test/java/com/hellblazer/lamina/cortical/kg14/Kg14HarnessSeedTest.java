// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.spike.TransferSpike;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

/**
 * lamina-6up: saved vectors from the KG14 harnesses as they stood at 5997dfe, before the seed expressions moved to
 * {@code SeedStreams}. Each goes through the harness method that draws, so a swapped argument or a changed offset there
 * fails. Change a vector only for a declared change of schedule.
 */
class Kg14HarnessSeedTest {

    static final Kg14Description FIELD = Kg14Fixture.field(5, 4);

    /** Seed 0x5a17 * 1000003 + seed * 101 + items; the two rows swap seed and items. */
    @ParameterizedTest
    @CsvSource({"7, 5, 781 1033 1370 1469 1620 1675", "5, 7, 658 876 1352 1585 1592 1633"})
    void atScaleSample(int seed, int items, String chosen) {
        assertArrayEquals(Arrays.stream(chosen.split(" ")).mapToInt(Integer::parseInt).toArray(), Kg14AtScale.sampleOf(1956, 6, seed, items));
    }

    /** Chunk 40 (items 0 to 3) at seed 3: seed * 7919 + chunk for naive, seed * 104729 + chunk + 2^40 for calibrated. */
    @Test
    void randomWeightFields() {
        assertArrayEquals(new float[] {0.18640296f, 0.4504068f, 0.0069522136f, 0.089856096f}, chunk40(Kg14CapabilityLearned.randomField(FIELD, 3)));
        assertArrayEquals(new float[] {0.21380547f, 0.22723535f, 0.2745116f, 0.28444758f}, chunk40(Kg14CapabilityLearned.calibratedField(FIELD, 3)));
    }

    private static float[] chunk40(Kg14Description d) {
        float[] w = new float[4];
        for (int i = 0; i < w.length; i++) w[i] = d.w()[i * d.chunkCount() + 40];
        return w;
    }

    /** Seed 11: seed * 1000003 + level * 10007 + batch, the first four picks and the first member's amplitudes. */
    @ParameterizedTest
    @CsvSource({"1, 2, 4 43 58 33, 1.1347959 0.9029276", "2, 1, 35 24 63 10, 0.9117027 1.2759318 1.0284518"})
    void noiseBatches(int level, int batch, String picks, String amplitudes) {
        int[] pick = Arrays.stream(picks.split(" ")).mapToInt(Integer::parseInt).toArray();
        String[] a = amplitudes.split(" ");
        float[] amp = new float[a.length];
        for (int i = 0; i < a.length; i++) amp[i] = Float.parseFloat(a[i]);
        for (var draw : new Kg14CapabilityStates.NoiseBatch[] {Kg14CapabilityStates.noiseBatch(11, level, batch, FIELD.chunkCount(), FIELD.orders()),
                                                               Kg14CapabilityLearned.noiseBatch(11, level, batch, FIELD.chunkCount(), FIELD.orders())}) {
            assertArrayEquals(pick, Arrays.copyOf(draw.pick(), pick.length));
            assertArrayEquals(amp, draw.amp()[0]);
        }
    }

    /** The transfer spike's prefix pairs, P1 L1 P2 L2 ..., from seed * 1000003 + 12345. */
    @Test
    void transferSpikePairs() {
        int[][] expected = {{1, 5, 0}, {1, 5, 0, 3}, {0, 5, 2}, {0, 5, 2, 1}, {5, 4, 3, 0}, {5, 4, 3, 0, 2}, {0, 4, 3}, {0, 4, 3, 2}, {3, 2, 1}, {3, 2, 1, 5}};
        assertArrayEquals(expected, TransferSpike.pairs(6, 11));
    }
}
