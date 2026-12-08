// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr097Runner.Done;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The real runs of RDR-097 Phase 0 (ART-paqy.3 to .7, .26, .27), one test per step, for a lab host. Select one:
 * <pre>
 *   ./mvnw -q test -Dtest='Rdr097Phase0Runs#step0' -Dsurefire.excludedGroups=none      6 runs
 *   ./mvnw -q test -Dtest='Rdr097Phase0Runs#step1' -Dsurefire.excludedGroups=none      2 runs
 *   ./mvnw -q test -Dtest='Rdr097Phase0Runs#step2' -Dsurefire.excludedGroups=none      1 run
 *   ./mvnw -q test -Dtest='Rdr097Phase0Runs#step3' -Dsurefire.excludedGroups=none      1 run
 *   ./mvnw -q test -Dtest='Rdr097Phase0Runs#step4' -Dsurefire.excludedGroups=none      2 runs
 *   ./mvnw -q test -Dtest='Rdr097Phase0Runs#step5' -Dsurefire.excludedGroups=none      1 run
 *   ./mvnw -q test -Dtest='Rdr097Phase0Runs#step6' -Dsurefire.excludedGroups=none      19 runs (16 lever runs, 3 peak runs)
 * </pre>
 * Each run writes its record and state under docs/laminart/rdr-097/runs/&lt;dir&gt;/ as it finishes, and a run whose record is
 * there is skipped, so a step run again continues where it stopped. System properties: {@code rdr097.threads} (default: the
 * processors the host grants; the runs of a step are independent) and {@code rdr097.out} (default the ledger's runs
 * directory). Check the "Tests run" count in the output: a skipped slow test shows as 0 run. {@link Rdr097Phase0Score}
 * scores what is on disk.
 */
@Tag("slow")
class Rdr097Phase0Runs {

    private static void report(String name, List<Done> done, String text) {
        long made = done.stream().filter(d -> !d.skipped()).count();
        System.out.println(name + ": " + done.size() + " runs, " + made + " made, " + (done.size() - made) + " already on disk");
        System.out.println(text);
    }

    @Test
    void step0() {
        var done = Rdr097Phase0.step0(Rdr097Phase0.out(), Spec.RDR096, Rdr097Phase0.threads());
        report("step 0", done, Rdr097Phase0Report.step0(Rdr097Phase0.out()));
        assertEquals(6, done.size());
        var imported = Rdr097Baseline.imported();
        for (Done d : done) {
            var r = d.record();
            var c = Rdr097Baseline.check(imported.get(r.stim(), r.start(), r.peak()), r);
            assertTrue(c.same(), "determinism check, " + r.stim() + " " + r.start().id() + ": " + c + "; stop and report before the baseline is used");
        }
    }

    @Test
    void step1() {
        var done = Rdr097Phase0.step1(Rdr097Phase0.out(), Spec.RDR096, Rdr097Phase0.threads());
        report("step 1", done, Rdr097Phase0Report.step1(Rdr097Phase0.out()));
        assertEquals(2, done.size());
    }

    @Test
    void step2() {
        var done = Rdr097Phase0.step2(Rdr097Phase0.out(), Spec.RDR096, 1);
        report("step 2", done, Rdr097Phase0Report.step2(Rdr097Phase0.out()));
        assertEquals(1, done.size());
    }

    @Test
    void step3() {
        var done = Rdr097Phase0.step3(Rdr097Phase0.out(), Rdr097Phase0.STEP3_SPEC);
        report("step 3", done, Rdr097Phase0Report.step3(Rdr097Phase0.out()));
        assertEquals(1, done.size());
        assertTrue(Files.exists(Rdr097Phase0.timecourse(Rdr097Phase0.out())), "the time series is beside the record");
    }

    @Test
    void step4() {
        var done = Rdr097Phase0.step4(Rdr097Phase0.out(), Spec.RDR096, Rdr097Phase0.STEP4_READ_T, Math.min(2, Rdr097Phase0.threads()));
        report("step 4", done, Rdr097Phase0Report.step4(Rdr097Phase0.out()));
        assertEquals(2, done.size());
    }

    @Test
    void step5() {
        var done = Rdr097Phase0.step5(Rdr097Phase0.out(), Spec.RDR096, 1);
        report("step 5", done, Rdr097Phase0Report.step5(Rdr097Phase0.out()));
        assertEquals(1, done.size());
    }

    /** Step 6 runs only if step 5's verdict says it does; this test stops if step 5 found the tail seeded by the grid's edges. */
    @Test
    void step6() {
        var five = Rdr097Record.find(Rdr097Phase0.out(), Rdr097Phase0.STEP5, "FIG4", Rdr097Phase0.PEAK, Rdr097Starts.Start.REST);
        assertTrue(five != null, "step 5 is not on disk: run it first, step 6 runs on its verdict");
        var verdict = Rdr097Phase0Verdicts.step5(five.outcome(), Rdr097Measures.spread(five.cells().v1()));
        assertTrue(Rdr097Phase0Verdicts.step6Runs(verdict), "step 5's verdict is " + verdict + ": step 6 and Phase 2 steps 7 and 8 do not run");
        var done = Rdr097Phase0.step6(Rdr097Phase0.out(), Spec.RDR096, Rdr097Phase0.threads());
        report("step 6", done, Rdr097Phase0Report.step6(Rdr097Phase0.out()));
        assertEquals(19, done.size());
    }
}
