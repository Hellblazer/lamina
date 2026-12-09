// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.P1Setting;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The real runs of RDR-098 Phase 2 (ART-3kvd.3.1), for a lab host. Not run in the default suite and not run by the bead that
 * wrote it. One parameterized entry per setting on the admission list, which is read from the Phase 1 records on disk
 * ({@link Rdr098Phase2#admittedFromDisk}):
 * <pre>
 *   ./mvnw -q test -Dtest='Rdr098Phase2Runs#confirm' -Dsurefire.excludedGroups=none
 * </pre>
 * Each entry makes the 28 calibration runs Phase 1 did not make and the setting's own blank run at 0.02 (29 runs), a
 * 3000-unit stability check beside each (29 checks), and the 10000-unit check of the attention-on Fig 4 and Fig 5 rest end states (the attention-off ones get none)
 * (2 checks), reading those end states from the Phase 1 records ({@link Rdr098Phase2#confirm}). A run or check whose record is
 * on disk is skipped, so a call made again continues where it stopped. With no setting admitted the single entry is skipped:
 * check the "Tests run" count, a skipped entry shows as 0 run.
 *
 * <p>Records go under {@code docs/laminart/rdr-098/phase2/runs/<setting>/}; Phase 1's stay under
 * {@code docs/laminart/rdr-098/phase1/runs/} and are only read. Local smoke runs only: {@code -Drdr098.phase2.dir=} (where the
 * files go), {@code -Drdr098.phase2.phase1dir=} (where Phase 1's records are read from), {@code -Drdr098.phase2.time=} and
 * {@code -Drdr098.phase2.longtime=} (check lengths), {@code -Drdr098.phase2.cap=} (caps every run at that many time units),
 * {@code -Drdr098.phase2.threads=}. A cap, another check length or another Phase 1 directory is refused unless {@code -Drdr098.phase2.dir} names another
 * directory ({@link Rdr098Phase2#requireOwnDirectory}).
 */
@Tag("slow")
class Rdr098Phase2Runs {

    static final String DIR = System.getProperty("rdr098.phase2.dir");
    static final String PHASE1_DIR = System.getProperty("rdr098.phase2.phase1dir");
    static final Path ROOT = Path.of(DIR == null ? Rdr098Phase2.ROOT.toString() : DIR);
    static final Path PHASE1 = Path.of(PHASE1_DIR == null ? Rdr098Phase2.PHASE1_ROOT.toString() : PHASE1_DIR);
    static final double TIME = Double.parseDouble(System.getProperty("rdr098.phase2.time", Double.toString(Rdr098Stability.DEFAULT_TIME)));
    static final double LONG_TIME = Double.parseDouble(System.getProperty("rdr098.phase2.longtime", Double.toString(Rdr098Phase2.LONG_TIME)));
    static final String CAP = System.getProperty("rdr098.phase2.cap");
    static final Spec SPEC = CAP == null ? Spec.RDR096 : Spec.RDR096.withCaps(Double.parseDouble(CAP), Double.parseDouble(CAP));
    static final int THREADS = Integer.getInteger("rdr098.phase2.threads", Runtime.getRuntime().availableProcessors());

    /** A capped run or another check length never lands in the decision records: it needs its own directory. */
    @BeforeAll
    static void ownDirectoryForOffDecisionRuns() { Rdr098Phase2.requireOwnDirectory(CAP, TIME, LONG_TIME, DIR, PHASE1_DIR); }

    /** The admitted settings, one entry each; with none, one entry with no setting, which the test skips. */
    static Stream<Arguments> admitted() {
        List<P1Setting> list = Rdr098Phase2.admittedFromDisk(PHASE1);
        System.out.println("Phase 2 admission list from " + PHASE1 + ": " + list.stream().map(P1Setting::label).toList() + ", " + Rdr098Phase2.describe(Rdr098Phase2.counts(list.size())));
        if (list.isEmpty()) return Stream.of(Arguments.of("(none admitted)", null));
        return list.stream().map(s -> Arguments.of(s.label(), s));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("admitted")
    void confirm(String label, P1Setting s) {
        assumeTrue(s != null, "no setting is admitted: Phase 2 does not run");
        Rdr098Phase2.requireAdmitted(s, PHASE1);
        var made = Rdr098Phase2.confirm(s, ROOT, PHASE1, SPEC, THREADS, TIME, LONG_TIME);
        var on = Rdr098Phase2.onDisk(s, ROOT, LONG_TIME);
        System.out.println(label + ": made " + made + "; on disk " + Rdr098Phase2.describe(on));
        assertEquals(Rdr098Phase2.counts(1), on, label);
    }
}
