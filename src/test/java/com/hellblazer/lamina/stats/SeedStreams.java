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

    /** The indexed scene stream shared by the FP64 and kit LAMINART capability harnesses. */
    public static Random laminartSceneRng(long seed, int index) {
        return new Random(seed * 1_000_003L + index * 7919L + 17);
    }

    /** The setting stream of the LAMINART calibration search. */
    public static Random laminartSettingRng(long seed, int index) {
        return new Random((seed * 7919 + index) * 0x9E3779B97F4A7C15L);
    }

    /** Numeric seed mixer used by LIST PARSE to derive cell seeds and independent batch seeds within a cell. */
    public static long splitMixSeed(long a, long b, long c) {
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
