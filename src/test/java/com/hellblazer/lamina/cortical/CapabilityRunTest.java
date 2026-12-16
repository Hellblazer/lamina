// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The contract of {@link CapabilityRun}: what it refuses and what it will not call met. */
class CapabilityRunTest {

    private static final long[] TUNING = {0, 1, 2, 3, 4}, SCORING = LongStream.range(100, 140).toArray();

    @Test
    void aBarTheNullArmMeetsIsNotDiscriminatingWhateverTheArmScores(@TempDir Path dir) throws Exception {
        Path criteria = Files.writeString(dir.resolve("criteria.txt"), "every list recognized");
        var r = CapabilityRun.score(criteria, TUNING, SCORING, .9, s -> true, s -> true, dir.resolve("record.txt"));
        assertEquals(CapabilityRun.Verdict.NOT_DISCRIMINATING, r.verdict());
        assertEquals(40, r.nullPassed());
    }

    @Test
    void theArmIsMetOnlyWhenItMeetsTheBarAndTheNullArmDoesNot(@TempDir Path dir) throws Exception {
        Path criteria = Files.writeString(dir.resolve("criteria.txt"), "every list recognized");
        assertEquals(CapabilityRun.Verdict.MET, CapabilityRun.score(criteria, TUNING, SCORING, .9, s -> false, s -> true, dir.resolve("a.txt")).verdict());
        assertEquals(CapabilityRun.Verdict.NOT_MET, CapabilityRun.score(criteria, TUNING, SCORING, .9, s -> false, s -> s % 2 == 0, dir.resolve("b.txt")).verdict());
        // 36 of 40 is .90 as a proportion and .769 as a lower bound: the bar is on the bound
        assertEquals(CapabilityRun.Verdict.NOT_MET, CapabilityRun.score(criteria, TUNING, SCORING, .9, s -> false, s -> s >= 104, dir.resolve("c.txt")).verdict());
    }

    @Test
    void aSeedThatTunedTheCircuitCannotScoreItAndARepeatedSeedIsRefused(@TempDir Path dir) throws Exception {
        Path criteria = Files.writeString(dir.resolve("criteria.txt"), "bar");
        assertThrows(IllegalArgumentException.class, () -> CapabilityRun.score(criteria, TUNING, new long[] {100, 4}, .9, s -> false, s -> true, dir.resolve("a.txt")));
        assertThrows(IllegalArgumentException.class, () -> CapabilityRun.score(criteria, TUNING, new long[] {100, 100}, .9, s -> false, s -> true, dir.resolve("b.txt")));
        assertThrows(IllegalArgumentException.class, () -> CapabilityRun.score(criteria, TUNING, new long[0], .9, s -> false, s -> true, dir.resolve("c.txt")));
        assertFalse(Files.exists(dir.resolve("a.txt")), "a refused run writes no record");
    }

    @Test
    void aCriterionChangedAfterTheRunIsVisibleFromTheRecord(@TempDir Path dir) throws Exception {
        Path criteria = Files.writeString(dir.resolve("criteria.txt"), "cap 2500"), record = dir.resolve("record.txt");
        CapabilityRun.score(criteria, TUNING, SCORING, .9, s -> false, s -> true, record);
        assertTrue(CapabilityRun.criteriaStillAsRecorded(record));
        Files.writeString(criteria, "cap 10000");
        assertFalse(CapabilityRun.criteriaStillAsRecorded(record));
    }

    @Test
    void theLowerBoundIsWilsons() {
        assertEquals(.9124, CapabilityRun.wilsonLower(40, 40), 1e-4);
        assertEquals(.7695, CapabilityRun.wilsonLower(36, 40), 1e-4);
    }
}
