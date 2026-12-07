// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Scores the Step 0 runs on disk ({@link Rdr096Step0Runs}) with {@link Rdr096Step0Scorer} and writes
 * docs/laminart/rdr-096/step0/score.txt. Seconds, not hours: {@code ./mvnw -q test -Dtest=Rdr096Step0Score
 * -Dsurefire.excludedGroups=none}. Tagged slow because it fails when the outputs are not there, which the default suite
 * must not do. The report is written first; the checks come after it, so a violation is still on file.
 *
 * <p>Final scoring (the default) needs all three groups on disk and a decision: it fails when any run is missing or the
 * power group left no decision. {@code -Dlaminart.step0.partial=true} allows the early scoring of the printed group
 * alone (the positive and power sections then say "not scored" and the null control is provisional); a partial report is
 * not a result. {@code -Dlaminart.step0.out} reads and writes another directory.
 */
@Tag("slow")
class Rdr096Step0Score {

    static boolean partial() { return Boolean.getBoolean("laminart.step0.partial"); }

    @Test
    void scoreTheStepZeroRuns() throws Exception {
        Path root = Rdr096Step0Runs.out();
        var report = Rdr096Step0Scorer.score(new Rdr096Step0Scorer.FileSource(root), Rdr096Step0Scorer.RDR095_RESULTS);
        Files.writeString(root.resolve("score.txt"), report.text());
        System.out.println(report.text());
        assertTrue(report.nullControl().ok(), "null control: violations " + report.nullControl().violations() + ", undefined "
                                              + report.nullControl().undefined());
        if (report.positive() != null) assertTrue(report.positiveOk(), "positive control");
        if (!partial()) {
            assertTrue(report.missing().isEmpty(), "final scoring needs every run on disk (-Dlaminart.step0.partial=true scores the printed group alone): " + report.missing());
            assertNotNull(report.decision(), "final scoring needs the power group's decision");
        }
    }
}
