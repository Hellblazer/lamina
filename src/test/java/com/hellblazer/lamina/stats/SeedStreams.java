// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.stats;

import java.util.Random;
import java.util.SplittableRandom;

/**
 * Named trial seed streams and the numeric seed schedules used by existing capability records.
 * In the named streams, adding a condition or trial leaves every other condition's seeds as they were.
 *
 * <p>{@link #seed(String, long)} is the scheme of {@code CartwordCapability.seedFor}: FNV-1a over the name, then over
 * the index, mixed through one {@link SplittableRandom} draw. A harness that passes its name with the salt appended
 * gets the same seeds it had. {@link #seed(String, String, Stream, long)} builds the name from its parts with
 * separators, so "ab" + "c" and "a" + "bc" cannot collide.
 */
public final class SeedStreams {

    /** Which use a seed is for. Streams never overlap. */
    public enum Stream {
        /** Choosing constants: never scored against a gate. */
        CALIBRATION,
        /** The declared gate runs. */
        TEST,
        /** Kept back until the gate and its constants are frozen. */
        HELDOUT
    }

    private static final long FNV_OFFSET = 0xcbf29ce484222325L;
    private static final long FNV_PRIME = 0x100000001b3L;

    private SeedStreams() {}

    /** The seed for trial {@code index} under {@code name}. Same function as cARTWORD's {@code seedFor(test + salt, i)}. */
    public static long seed(String name, long index) {
        long h = FNV_OFFSET;
        for (int k = 0; k < name.length(); k++) h = (h ^ name.charAt(k)) * FNV_PRIME;
        h = (h ^ index) * FNV_PRIME;
        return firstDraw(h);
    }

    /** One seed ID from a declared consecutive schedule. */
    public static long consecutiveSeed(long first, int index) {
        return first + index;
    }

    /** Consecutive seed IDs from a declared start, as in the paired filling-in arm records. */
    public static long[] consecutive(long first, int count) {
        long[] seeds = new long[count];
        for (int i = 0; i < count; i++) seeds[i] = consecutiveSeed(first, i);
        return seeds;
    }

    /** Consecutive int seed IDs within a zero-based study block. */
    public static int studyBlockSeed(int first, int block, int draws, int index) {
        return first + block * draws + index;
    }

    /** The feature-noise stream of one cARTWORD hold draw. */
    public static SplittableRandom cartwordHoldNoiseRng(int index) {
        return new SplittableRandom(consecutiveSeed(20261212L, index));
    }

    /** Generator seeded by the first draw from {@code seed}, as in the LIST RECALL list and prefix-pair draws. */
    public static SplittableRandom rngFromFirstDraw(long seed) {
        return new SplittableRandom(firstDraw(seed));
    }

    private static long firstDraw(long seed) {
        return new SplittableRandom(seed).nextLong();
    }

    /** Maps a KG14 field seed to its declared pulse-noise seed. */
    public static long kg14NoiseSeed(int fieldSeed) {
        return 0x6b6731340000L + fieldSeed;
    }

    /** The KG14 pulse-noise stream for one level and draw or batch. */
    public static SplittableRandom kg14NoiseRng(long noiseSeed, int level, int draw) {
        return new SplittableRandom(noiseSeed * 1_000_003L + level * 10_007L + draw);
    }

    /** The KG14 at-scale sample of chunks for a field seed and item count. */
    public static SplittableRandom kg14AtScaleSampleRng(int seed, int items) {
        return new SplittableRandom(0x5a17L * 1_000_003L + seed * 101L + items);
    }

    /** The learned KG14 scale sample seed, shared across arms of the same draw. */
    public static long kg14ScaleSampleSeed(int items, int seed) {
        return 800_000L + 1_000_003L * items + seed;
    }

    /** The per-chunk draw of the KG14 naive random-weight field. */
    public static SplittableRandom kg14NaiveChunkRng(long seed, int chunk) {
        return new SplittableRandom(seed * 7_919L + chunk);
    }

    /** The per-chunk draw of the KG14 calibrated random-weight field. */
    public static SplittableRandom kg14CalibratedChunkRng(long seed, int chunk) {
        return new SplittableRandom(seed * 104_729L + chunk + (1L << 40));
    }

    /** The legacy list stream shared by RDR-102 run 3 and its comparison with resonant recall. */
    public static SplittableRandom recallRun3ListRng(long seed) {
        return new SplittableRandom(seed * 0x9E3779B97F4A7C15L + 17);
    }

    /** The seeded start for the LIST RECALL unlearned-chunk control. */
    public static SplittableRandom recallControlChunkRng(long seed) {
        return new SplittableRandom(seed * 31L + 5);
    }

    /** The prefix-pair stream shared by transfer spike C and the resonant-list calibration. */
    public static SplittableRandom transferSpikePairRng(int seed) {
        return new SplittableRandom(seed * 1_000_003L + 12_345L);
    }

    /** The LIST RECALL trial seed shared by the shipped and spike drivers. */
    public static long listRecallTrialSeed(long drawSeed) {
        return 1000L * drawSeed;
    }

    /** The indexed scene stream shared by the FP64 and kit LAMINART capability harnesses. */
    public static Random laminartSceneRng(long seed, int index) {
        return new Random(seed * 1_000_003L + index * 7919L + 17);
    }

    /** The shared C1 blank-start perturbations, indexed by family and draw. */
    public static Random laminartC1StartRng(long seed, int type, int index) {
        return laminartSceneRng(seed, 100 * type + index);
    }

    /** The shared C1 stimulus for the offset check. */
    public static Random laminartC1OffsetRng(long seed, int index) {
        return laminartSceneRng(seed, 500 + index);
    }

    /** The shared C1 stimulus for the decay check. */
    public static Random laminartC1DecaySceneRng(long seed, int index) {
        return laminartSceneRng(seed, 900 + index);
    }

    /** The shared C1 perturbations for the decay check. */
    public static Random laminartC1DecayPerturbationRng(long seed, int index) {
        return laminartSceneRng(seed, 950 + index);
    }

    /** The shared C3 locations for attention alone. */
    public static Random laminartAttentionAloneRng(long seed, int index) {
        return laminartSceneRng(seed, 700 + index);
    }

    /** The phase draws of the C2b4 render check at one angle. */
    public static Random laminartC2b4PhaseRng(long seed, double degrees) {
        return new Random(seed * 31 + (long) degrees);
    }

    /** The setting stream of the LAMINART calibration search. */
    public static Random laminartSettingRng(long seed, int index) {
        return new Random((seed * 7919 + index) * 0x9E3779B97F4A7C15L);
    }

    /** The LIST PARSE performance cell seed, shared by motor variants in the same condition. */
    public static long listParseCellSeed(long baseSeed, int length, float noiseSd, int repeats) {
        return splitMixSeed(baseSeed, length * 1_000_003L + Float.floatToIntBits(noiseSd), repeats + 1L);
    }

    /** The LIST PARSE performance batch seed within a cell. */
    public static long listParseBatchSeed(long cellSeed, int batch) {
        return splitMixSeed(cellSeed, batch, 0L);
    }

    /** The LIST PARSE performance noise stream within a batch. */
    public static SplittableRandom listParseNoiseRng(long batchSeed) {
        return new SplittableRandom(batchSeed ^ 0x5DEECE66DL);
    }

    private static long splitMixSeed(long a, long b, long c) {
        long z = a * 0x9E3779B97F4A7C15L + b * 0xBF58476D1CE4E5B9L + c * 0x94D049BB133111EBL;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    /** The seed for trial {@code index} of {@code condition} in {@code experiment}, in one stream. */
    public static long seed(String experiment, String condition, Stream stream, long index) {
        return seed(experiment + '/' + condition + '#' + stream.name(), index);
    }

    /** A generator for trial {@code index}; one per trial, never shared between trials. */
    public static SplittableRandom rng(String experiment, String condition, Stream stream, long index) {
        return new SplittableRandom(seed(experiment, condition, stream, index));
    }
}
