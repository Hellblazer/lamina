// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.function.IntFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Input fixtures for RDR-103. Expected digests were computed with these same record functions against
 * fca77918511e569b8275d4ae44806f09d8b6b80c. Compare list order, pair order and foil choices without
 * training a field or scoring a draw. The 100-seed ranges cover the configured maximum of ten blocks.
 */
class ResonantListStreamTest {
    private static String digest(int first, int count, IntFunction<String> record) throws Exception {
        var hash = MessageDigest.getInstance("SHA-256");
        for (int seed = first; seed < first + count; seed++) {
            hash.update((seed + "\t" + record.apply(seed) + "\n").getBytes(StandardCharsets.US_ASCII));
        }
        return HexFormat.of().formatHex(hash.digest());
    }

    private static String pairs(boolean calibration, int seed) {
        var draw = ResonantListModes.pairsOf(calibration, 6, 5, seed);
        return Arrays.deepToString(draw.prefixes()) + "\t" + Arrays.deepToString(draw.lists()) + "\t" + Arrays.toString(draw.foils());
    }

    @Test
    void calibrationLists() throws Exception {
        assertEquals("a64fa2f685c98dc559b5e204a724c3b43c95889da6dc5694ff08fbd3e0af66c8",
                     digest(11, 8, seed -> Arrays.deepToString(ResonantListModes.calibrationLists(6, 10, seed))));
    }

    @Test
    void heldOutLists() throws Exception {
        assertEquals("cf16df153ac4286d360ecd17d6a192b526592881a4307fe96ea4bf9173452307",
                     digest(100, 3, seed -> Arrays.deepToString(ResonantListModes.calibrationLists(6, 10, seed))));
    }

    @Test
    void criterionABarUsesRun3() throws Exception {
        assertEquals("1d59d024f1f3995b6fdc01618ff0e6bd6a30955bd9a1a4f9cb4a63c4f87dfcf4",
                     digest(100, 100, seed -> Arrays.deepToString(ResonantListStudy.listsOfRun3(6, 10, seed))));
    }

    @Test
    void hashedRecallLists() throws Exception {
        assertEquals("9097388b70573b47eff0ab80afc3da8cf7c0d00dec7adf847308c7d6e6626df3",
                     digest(100, 100, seed -> Arrays.deepToString(ListRecallStudy.lists(6, 10, seed))));
    }

    @Test
    void calibrationPrefixPairs() throws Exception {
        assertEquals("6cf1964e93484adf550b7218efd57fb30e8e017d35105e9377bdf609e5eb9dd5",
                     digest(11, 8, seed -> pairs(true, seed)));
    }

    @Test
    void criterionCUsesHashedPairs() throws Exception {
        assertEquals("d0444781babcf751c4448c88ef7c0874a83333d8c92986475e0609f8e5728c1d",
                     digest(200, 100, seed -> pairs(false, seed)));
    }
}
