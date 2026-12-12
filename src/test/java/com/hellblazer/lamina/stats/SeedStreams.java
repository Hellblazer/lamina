// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.stats;

import java.util.SplittableRandom;

/**
 * Trial seeds derived by hashing names, so adding a condition or a trial shifts no other condition's numbers, and
 * calibration, test and held-out runs never share a seed.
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
        return new SplittableRandom(h).nextLong();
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
