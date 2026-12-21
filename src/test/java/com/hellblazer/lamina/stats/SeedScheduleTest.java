// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.stats;

import com.hellblazer.lamina.cortical.kg14.ResonantListStudy;
import com.hellblazer.lamina.cortical.kg14.spike.TransferSpike;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.SplittableRandom;
import java.util.random.RandomGenerator;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SeedScheduleTest {

    @Test
    void kg14ChunkAndSampleStreamsMatchHistoricalExpressions() {
        for (int seed : new int[] {1, 100, Integer.MIN_VALUE, Integer.MAX_VALUE}) {
            for (int items : new int[] {6, 1032}) {
                assertStream(new SplittableRandom(0x5a17L * 1_000_003L + seed * 101L + items),
                             SeedStreams.kg14AtScaleSampleRng(seed, items), "at-scale sample");
                assertEquals(800_000L + 1_000_003L * items + seed, SeedStreams.kg14ScaleSampleSeed(items, seed));
            }
        }
        for (long seed : new long[] {4, Long.MIN_VALUE, Long.MAX_VALUE}) {
            for (int chunk : new int[] {0, 73, Integer.MAX_VALUE}) {
                assertStream(new SplittableRandom(seed * 7_919L + chunk),
                             SeedStreams.kg14NaiveChunkRng(seed, chunk), "naive chunk");
                assertStream(new SplittableRandom(seed * 104_729L + chunk + (1L << 40)),
                             SeedStreams.kg14CalibratedChunkRng(seed, chunk), "calibrated chunk");
            }
        }
    }

    @Test
    void recallListAndControlStreamsMatchHistoricalExpressions() {
        for (long seed : new long[] {1, 100, Long.MIN_VALUE, Long.MAX_VALUE}) {
            assertStream(new SplittableRandom(new SplittableRandom(seed).nextLong()),
                         SeedStreams.rngFromFirstDraw(seed), "LIST RECALL list");
            assertStream(new SplittableRandom(seed * 0x9E3779B97F4A7C15L + 17),
                         SeedStreams.recallRun3ListRng(seed), "run 3 list");
            assertStream(new SplittableRandom(seed * 31L + 5),
                         SeedStreams.recallControlChunkRng(seed), "control chunk");
        }
    }

    @Test
    void transferAndCalibrationUseTheSameHistoricalPrefixPairs() {
        for (int seed : new int[] {11, 18, Integer.MIN_VALUE, Integer.MAX_VALUE}) {
            var historical = new SplittableRandom(seed * 1_000_003L + 12_345L);
            var scheduled = SeedStreams.transferSpikePairRng(seed);
            int[][] expected = TransferSpike.pairs(6, 5, historical);
            assertArrayEquals(expected, TransferSpike.pairs(6, 5, scheduled));
            assertStream(historical, scheduled, "continuation after pairs");
            assertArrayEquals(expected, TransferSpike.pairs(6, seed));
            assertArrayEquals(expected, ResonantListStudy.spikeCPairs(6, 5, seed).lists());
        }
    }

    @Test
    void performanceListsAndNoiseRetainThePairedCellSchedule() {
        for (float noise : new float[] {0f, -0f, .025f, Float.intBitsToFloat(0x7fc01234)}) {
            int length = 6, repeats = 2, batch = 3;
            long base = Long.MAX_VALUE;
            long oldCell = historicalMix(base, length * 1_000_003L + Float.floatToIntBits(noise), repeats + 1L);
            long oldBatch = historicalMix(oldCell, batch, 0L);

            long cell = SeedStreams.listParseCellSeed(base, length, noise, repeats);
            long batchSeed = SeedStreams.listParseBatchSeed(cell, batch);
            assertEquals(oldCell, cell);
            assertEquals(oldBatch, batchSeed);
            assertStream(new SplittableRandom(oldBatch), new SplittableRandom(batchSeed), "performance lists");
            assertStream(new SplittableRandom(oldBatch ^ 0x5DEECE66DL),
                         SeedStreams.listParseNoiseRng(batchSeed), "performance noise");
        }
    }

    @Test
    void pairedRecallAndConsecutiveSchedulesWrapAsBefore() {
        for (long seed : new long[] {1, 100, Long.MIN_VALUE, Long.MAX_VALUE}) {
            long oldBase = 1000L * seed;
            long base = SeedStreams.listRecallTrialSeed(seed);
            assertEquals(oldBase, base);
            for (int batch : new int[] {0, 1, Integer.MAX_VALUE}) {
                assertStream(new SplittableRandom(oldBase + batch),
                             new SplittableRandom(SeedStreams.consecutiveSeed(base, batch)), "paired recall batches");
            }
        }
        assertStream(new SplittableRandom(Long.MAX_VALUE + 2),
                     new SplittableRandom(SeedStreams.consecutiveSeed(Long.MAX_VALUE, 2)), "consecutive wraparound");
        assertStream(new SplittableRandom(20261212L + 31),
                     SeedStreams.cartwordHoldNoiseRng(31), "cARTWORD hold");

        int first = Integer.MAX_VALUE, count = 30;
        for (int block : new int[] {0, 2, Integer.MAX_VALUE}) {
            assertEquals(first + block * count + 7, SeedStreams.studyBlockSeed(first, block, count, 7));
        }
    }

    @Test
    void laminartPairedSceneStreamsKeepIntOffsetsAndRandomOutputs() {
        for (long seed : new long[] {17, Long.MIN_VALUE, Long.MAX_VALUE}) {
            for (int index : new int[] {0, 17, Integer.MAX_VALUE}) {
                for (int type : new int[] {0, 1, Integer.MAX_VALUE}) {
                    assertStream(historicalScene(seed, 100 * type + index),
                                 SeedStreams.laminartC1StartRng(seed, type, index), "C1 start");
                }
                assertStream(historicalScene(seed, 500 + index), SeedStreams.laminartC1OffsetRng(seed, index), "C1 offset");
                assertStream(historicalScene(seed, 900 + index), SeedStreams.laminartC1DecaySceneRng(seed, index), "C1 decay scene");
                assertStream(historicalScene(seed, 950 + index), SeedStreams.laminartC1DecayPerturbationRng(seed, index), "C1 decay perturbation");
                assertStream(historicalScene(seed, 700 + index), SeedStreams.laminartAttentionAloneRng(seed, index), "C3 attention alone");
            }
            for (double degrees : new double[] {0, 22.5, -67.5}) {
                assertStream(new Random(seed * 31 + (long) degrees),
                             SeedStreams.laminartC2b4PhaseRng(seed, degrees), "C2b4 render phase");
            }
        }
    }

    private static long historicalMix(long a, long b, long c) {
        long z = a * 0x9E3779B97F4A7C15L + b * 0xBF58476D1CE4E5B9L + c * 0x94D049BB133111EBL;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    private static Random historicalScene(long seed, int index) {
        return new Random(seed * 1_000_003L + index * 7919L + 17);
    }

    private static void assertStream(RandomGenerator expected, RandomGenerator actual, String label) {
        assertArrayEquals(expected.longs(8).toArray(), actual.longs(8).toArray(), label);
    }
}
