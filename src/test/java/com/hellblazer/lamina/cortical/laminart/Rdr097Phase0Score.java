// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Scores what is on disk of RDR-097 Phase 0 and writes docs/laminart/rdr-097/scores/&lt;dir&gt;.txt for each step's
 * directory ({@link Rdr097Phase0Report}). It runs nothing and is not slow; it writes into docs/, so it does nothing
 * unless asked:
 * <pre>
 *   ./mvnw -q test -Dtest=Rdr097Phase0Score -Drdr097.score=true
 * </pre>
 * System properties: {@code rdr097.out} (the runs directory to read, default the ledger's) and {@code rdr097.scores} (where
 * to write, default docs/laminart/rdr-097/scores). A step with no records yet is written as "not run yet".
 */
class Rdr097Phase0Score {

    @Test
    @EnabledIfSystemProperty(named = "rdr097.score", matches = "true")
    void writeTheScores() {
        Path scores = Path.of(System.getProperty("rdr097.scores", Rdr097Phase0Report.SCORES.toString()));
        var files = Rdr097Phase0Report.write(Rdr097Phase0.out(), scores);
        for (Path f : files) System.out.println("wrote " + f);
        assertEquals(6, files.size());
    }
}
