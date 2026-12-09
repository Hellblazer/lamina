// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.P1Setting;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The real runs of RDR-098 Phase 1 (ART-3kvd.2.1, .2.10, .2.11), for a lab host. Not run in the default suite and not run by
 * the bead that wrote it. One parameterized entry per setting of {@link Rdr098Phase1#all()}, in the table's order (parents
 * before the settings they gate; run the whole class, or run a gated setting after its parent):
 * <pre>
 *   ./mvnw -q test -Dtest='Rdr098Phase1Runs#setting' -Dsurefire.excludedGroups=none        the 12 settings
 *   ./mvnw -q test -Dtest='Rdr098Phase1Runs#layer6OnlyDiagnostic' -Dsurefire.excludedGroups=none   the 3 diagnostic runs
 * </pre>
 * Each entry makes Stage A (FIG4 and FIG5 from rest, 2 runs, a check each), then Stage B (14 runs and checks) when the setting
 * meets S1, S2, R1 and R2 at the rest tier with stable end states, or Stage R (4 runs and checks, report only) when it meets
 * S1 and S2 and so does not reach Stage B ({@link Rdr098Phase1#screen}). Step 2's (c) and (d) and step 3's settings make
 * nothing unless their parent's records on disk say so (the entry prints that it was gated). A run or check whose record is on
 * disk is skipped. Check the "Tests run" count: a gated entry passes without a run.
 *
 * <p>The layer-6-only diagnostic ({@link #layer6OnlyDiagnostic}) is 3 runs of FIG4_ATT_OFF from rest at W- scale 1, 0.25 and 0.2
 * with V1's bottom-up term removed from eq 18, V21 = {@code -Drdr098.diag.v21} (default {@link Rdr098Phase1#DIAG_V21}, 0), each
 * with its own label and so its own records; no stability check.
 *
 * <p>Records go under {@code docs/laminart/rdr-098/phase1/runs/<setting>/}. Local smoke runs only: {@code -Drdr098.phase1.dir=}
 * (where the files go), {@code -Drdr098.phase1.time=} (check length), {@code -Drdr098.phase1.cap=} (caps every run at that many
 * time units), {@code -Drdr098.phase1.threads=}. A cap, or a {@code -Drdr098.diag.v21} other than the default, is refused unless
 * {@code -Drdr098.phase1.dir} names another directory ({@link Rdr098Phase1#requireOwnDirectory}).
 */
@Tag("slow")
class Rdr098Phase1Runs {

    static final String DIR = System.getProperty("rdr098.phase1.dir");
    static final Path ROOT = Path.of(DIR == null ? Rdr098Phase1.ROOT.toString() : DIR);
    static final double TIME = Double.parseDouble(System.getProperty("rdr098.phase1.time", Double.toString(Rdr098Stability.DEFAULT_TIME)));
    static final String CAP = System.getProperty("rdr098.phase1.cap");
    static final Spec SPEC = CAP == null ? Spec.RDR096 : Spec.RDR096.withCaps(Double.parseDouble(CAP), Double.parseDouble(CAP));
    static final int THREADS = Integer.getInteger("rdr098.phase1.threads", Runtime.getRuntime().availableProcessors());

    static final double V21 = Double.parseDouble(System.getProperty("rdr098.diag.v21", Double.toString(Rdr098Phase1.DIAG_V21)));

    /** A capped run or another V21 never lands in the decision records: it needs its own directory. */
    @BeforeAll
    static void ownDirectoryForOffDecisionRuns() { Rdr098Phase1.requireOwnDirectory(CAP, V21, DIR); }

    /** Optional selection: comma-separated setting labels, and {@code diag} for the step 4 diagnostic; unset runs everything. */
    static final java.util.Set<String> ONLY = System.getProperty("rdr098.phase1.only") == null ? null
            : java.util.Set.of(System.getProperty("rdr098.phase1.only").split(","));

    static Stream<Arguments> settings() {
        return Rdr098Phase1.all().stream().filter(s -> ONLY == null || ONLY.contains(s.label())).map(s -> Arguments.of(s.label(), s));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("settings")
    void setting(String label, P1Setting s) {
        var screened = Rdr098Phase1.screen(s, new Rdr098Phase1.Disk(ROOT, SPEC, THREADS, TIME));
        System.out.println(label + ": " + (screened.gated() ? "gated out (nothing made): " + screened.reason() : "stages " + screened.stages() + ", routed to " + screened.next()));
        assertNotNull(screened.next(), label);
        if (!screened.gated()) assertTrue(screened.stages().contains("A"), label);
    }

    static DoubleStream diagnosticScales() { return Arrays.stream(Rdr098Phase1.DIAG_SCALES); }

    @ParameterizedTest(name = "W- {0}")
    @MethodSource("diagnosticScales")
    void layer6OnlyDiagnostic(double wMinusScale) {
        org.junit.jupiter.api.Assumptions.assumeTrue(ONLY == null || ONLY.contains("diag"), "diagnostic not selected");
        var d = Rdr098Phase1.diagnose(wMinusScale, V21, ROOT, SPEC);
        assertNotNull(d.report());
    }
}
