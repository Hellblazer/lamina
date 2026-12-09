// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr098Saved.Case;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * RDR-098 Phase 0 steps 2 to 4 (ART-3kvd.1.9, .1.10, .1.11; design of record RDR-098, Implementation Plan). All report-only:
 * no test here asserts a verdict, a modulation result or a table value; a failure is a case that could not be made.
 *
 * <ul>
 *   <li>Step 2 ({@link #step2RecheckSavedEndState}): the stability check on the 19 saved rest end states of
 *       {@link Rdr098Saved#cases}, one parameterized case each, 3000 units at the dt each record vouches for; N on the printed
 *       Figs 4 and 5. Results in {@code docs/laminart/rdr-098/phase0/recheck/}. After all 19, {@link #theStopRule} writes whether
 *       more than half the verdicts are undecided (it never fails the run).</li>
 *   <li>Step 3 ({@link #step3AttentionControl}): the blank stimulus at peak 0.02 on the printed circuit from rest, the
 *       modulation check and one stability check. Results in {@code phase0/attention/}.</li>
 *   <li>Step 4 ({@link #step4AttentionDiagnosis}): Fig 4 with V21 = 0 and H_V1 scale 0, attention 0.02 and 0, from rest;
 *       the line table (cells 6 to 43), mid-line z and the difference. Results in {@code phase0/attention/}.</li>
 * </ul>
 *
 * Every case writes its own file, and appends one tsv line, as it finishes, so a later failure loses nothing earlier. Run
 * records and end states of steps 3 and 4 are in {@code phase0/attention/runs/} in RDR-097's record format
 * ({@link Rdr097Record}), and a record already there is read back, not run again.
 *
 * <p>Slow: tagged {@code slow}; run through lab-remote with {@code -Dsurefire.excludedGroups=none}. Cases run one after
 * another by default. The class is marked concurrent, which JUnit ignores unless it is switched on, so adding
 * {@code -Djunit.jupiter.execution.parallel.enabled=true -Djunit.jupiter.execution.parallel.config.strategy=fixed
 * -Djunit.jupiter.execution.parallel.config.fixed.parallelism=<n>} runs the cases (and the three steps) on n threads;
 * each case owns its copies and its files, and the tsv appends are synchronized.
 *
 * <p>Local runs for compilation or a smoke test only: {@code -Drdr098.phase0.dir=} (where the files go),
 * {@code -Drdr098.phase0.time=} (continuation length) and {@code -Drdr098.phase0.cap=} (caps the steps 3 and 4 runs at that
 * many time units). The defaults are the RDR's. Every tsv line carries the continuation length, and the stop rule counts only
 * lines at 3000.
 */
@Tag("slow")
@Execution(ExecutionMode.CONCURRENT)
class Rdr098Phase0Checks {

    static final Path OUT = Path.of(System.getProperty("rdr098.phase0.dir", "docs/laminart/rdr-098/phase0"));
    static final Path RECHECK = OUT.resolve("recheck"), ATTENTION = OUT.resolve("attention");
    static final double TIME = Double.parseDouble(System.getProperty("rdr098.phase0.time", Double.toString(Rdr098Stability.DEFAULT_TIME)));
    static final String CAP = System.getProperty("rdr098.phase0.cap");
    static final Spec SPEC = CAP == null ? Spec.RDR096 : Spec.RDR096.withCaps(Double.parseDouble(CAP), Double.parseDouble(CAP));
    static final int STEP4_THREADS = 2;

    static Stream<Arguments> savedStates() { return Rdr098Saved.cases().stream().map(c -> Arguments.of(c.id(), c)); }

    @ParameterizedTest(name = "{0}")
    @MethodSource("savedStates")
    void step2RecheckSavedEndState(String id, Case c) {
        var r = Rdr098Phase0Steps.recheck(c, RECHECK, TIME);
        assertNotNull(r.verdict(), id);
    }

    @Test
    void step3AttentionControl() {
        var s = Rdr098Phase0Steps.step3(ATTENTION, SPEC, TIME);
        assertNotNull(s.record());
    }

    @Test
    void step4AttentionDiagnosis() {
        var s = Rdr098Phase0Steps.step4(ATTENTION, SPEC, STEP4_THREADS);
        assertNotNull(s.table());
    }

    /** The stop rule over every recheck line on disk (this JVM's and any earlier one's); written, never asserted. */
    @AfterAll
    static void theStopRule() throws IOException {
        Path tsv = RECHECK.resolve("recheck.tsv");
        if (!Files.exists(tsv)) return;
        String text = Rdr098Phase0Report.stopRule(Files.readAllLines(tsv), Rdr098Saved.cases().size());
        Rdr098Phase0Report.write(RECHECK, "stop-rule.txt", text);
        System.out.print(text);
    }
}
