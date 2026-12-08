// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Scores what is on disk of RDR-097 Phase 0 and writes docs/laminart/rdr-097/scores/&lt;dir&gt;.txt for each step's
 * directory ({@link Rdr097Phase0Report}), and of Phase 2 and writes scores/&lt;label&gt;.txt (p2-*) for each setting that has
 * records on disk, skipping the ones with none ({@link Rdr097Phase2Report}); step 6a's p2-printed.txt holds all its peaks. It runs nothing and is not slow; it writes into docs/, so it does nothing
 * unless asked:
 * <pre>
 *   ./mvnw -q test -Dtest=Rdr097Phase0Score -Drdr097.score=true
 * </pre>
 * System properties: {@code rdr097.out} (the runs directory to read, default the ledger's) and {@code rdr097.scores} (where
 * to write, default docs/laminart/rdr-097/scores). A Phase 0 step with no records yet is written as "not run yet"; a Phase 2 setting with none is skipped, no file. With all six step-0 re-runs on disk it fails, after writing the files,
 * if any baseline measure at either tier still reads UNKNOWN ({@link Rdr097Phase0Report#baselineGaps}).
 */
class Rdr097Phase0Score {

    @Test
    @EnabledIfSystemProperty(named = "rdr097.score", matches = "true")
    void writeTheScores() {
        Path scores = Path.of(System.getProperty("rdr097.scores", Rdr097Phase0Report.SCORES.toString()));
        var files = Rdr097Phase0Report.write(Rdr097Phase0.out(), scores);
        for (Path f : files) System.out.println("wrote " + f);
        assertEquals(16, files.size());
        // with all six step-0 re-runs on disk the printed baseline is decided at both tiers: an UNKNOWN left is a defect, not a partial run
        var gaps = Rdr097Phase0Report.baselineGaps(Rdr097Phase0.out());
        assertTrue(gaps.isEmpty(), "the printed baseline has gaps with all six step-0 re-runs on disk:\n" + String.join("\n", gaps));
    }

    /** Phase 2's settings with records on disk: one file each, none for a setting with no record. */
    @Test
    @EnabledIfSystemProperty(named = "rdr097.score", matches = "true")
    void writeThePhase2Scores() {
        Path scores = Path.of(System.getProperty("rdr097.scores", Rdr097Phase2Report.SCORES.toString()));
        var files = Rdr097Phase2Report.write(Rdr097Phase0.out(), scores);
        for (Path f : files) System.out.println("wrote " + f);
        long withRecords = Rdr097Phase2.all().stream().filter(s -> Rdr097Phase2.onDisk(Rdr097Phase0.out(), s) > 0).count();
        System.out.println("Phase 2: " + withRecords + " of " + Rdr097Phase2.all().size() + " settings have records on disk; the other "
                           + (Rdr097Phase2.all().size() - withRecords) + " are skipped");
        // step 6a's printed circuit is one more file (all its peaks), when any of its records is on disk
        boolean printed = Rdr097Phase2.step6OnDisk(Rdr097Phase0.out()) > 0;
        System.out.println("Phase 2 step 6: p2-printed " + (printed ? "has records on disk" : "has no record, skipped"));
        if (printed) withRecords++;
        assertEquals(withRecords, files.size());
    }
}
