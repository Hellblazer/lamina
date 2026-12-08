// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr097Runner.Done;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The real runs of RDR-097 Phase 2 steps 1 to 5 and 7 (the lever screen), one test per step, for a lab host. Select one:
 * <pre>
 *   ./mvnw -q test -Dtest='Rdr097Phase2Runs#step1' -Dsurefire.excludedGroups=none      64 runs (4 settings x 16)
 *   ./mvnw -q test -Dtest='Rdr097Phase2Runs#step2' -Dsurefire.excludedGroups=none      48 runs (3 x 16)
 *   ./mvnw -q test -Dtest='Rdr097Phase2Runs#step3' -Dsurefire.excludedGroups=none      16 runs
 *   ./mvnw -q test -Dtest='Rdr097Phase2Runs#step4' -Dsurefire.excludedGroups=none      16 runs
 *   ./mvnw -q test -Dtest='Rdr097Phase2Runs#step5' -Dsurefire.excludedGroups=none      16 runs (only if Phase 0 step 4 did not find P5)
 *   ./mvnw -q test -Dtest='Rdr097Phase2Runs#step7' -Dsurefire.excludedGroups=none      32 runs (2 x 16, the settings Phase 0 step 6 sent on)
 * </pre>
 * 192 runs in all. A setting is sixteen runs: Figs 4 and 5 with attention on (peak 0.02) and off, each from rest and probe starts
 * 1 to 3 ({@link Rdr097Phase2}); the sixteen of a setting run side by side on up to {@code rdr097.threads} threads (default: the
 * processors the host grants), the settings of a step one after the other. Each run writes its record and state under
 * docs/laminart/rdr-097/runs/&lt;label&gt;/ as it finishes, and a run whose record is there is skipped, so a step run again
 * continues where it stopped; {@code rdr097.out} moves the runs directory. Steps 6 and 8 are not here: they read these results.
 * Check the "Tests run" count in the output: a skipped slow test shows as 0 run. {@code Rdr097Phase0Score} (with
 * {@code -Drdr097.score=true}) writes scores/p2-*.txt for every setting with records on disk.
 */
@Tag("slow")
class Rdr097Phase2Runs {

    private static void report(String name, List<Done> done, String text) {
        long made = done.stream().filter(d -> !d.skipped()).count();
        System.out.println(name + ": " + done.size() + " runs, " + made + " made, " + (done.size() - made) + " already on disk");
        System.out.println(text);
    }

    private static int threads() { return Rdr097Phase0.threads(); }

    @Test
    void step1() {
        var done = Rdr097Phase2.step1(Rdr097Phase0.out(), Spec.RDR096, threads());
        report("step 1", done, Rdr097Phase2Report.step1(Rdr097Phase0.out()));
        assertEquals(64, done.size());
    }

    @Test
    void step2() {
        var done = Rdr097Phase2.step2(Rdr097Phase0.out(), Spec.RDR096, threads());
        report("step 2", done, Rdr097Phase2Report.step2(Rdr097Phase0.out()));
        assertEquals(48, done.size());
    }

    @Test
    void step3() {
        var done = Rdr097Phase2.step3(Rdr097Phase0.out(), Spec.RDR096, threads());
        report("step 3", done, Rdr097Phase2Report.step3(Rdr097Phase0.out()));
        assertEquals(16, done.size());
    }

    @Test
    void step4() {
        var done = Rdr097Phase2.step4(Rdr097Phase0.out(), Spec.RDR096, threads());
        report("step 4", done, Rdr097Phase2Report.step4(Rdr097Phase0.out()));
        assertEquals(16, done.size());
    }

    /** Step 5 runs unless Phase 0 step 4 found P5 (RDR-097, Phase 2 step 5); this test stops if it did, or if step 4 is not on disk. */
    @Test
    void step5() {
        var why = Rdr097Phase2.step5Refusal(Rdr097Phase0.out());
        assertTrue(why == null, why);
        var done = Rdr097Phase2.step5(Rdr097Phase0.out(), Spec.RDR096, threads());
        report("step 5", done, Rdr097Phase2Report.step5(Rdr097Phase0.out()));
        assertEquals(16, done.size());
    }

    /** Step 7 runs the settings Phase 0 step 6 sent on; this test stops if the records on disk send other ones. */
    @Test
    void step7() {
        var selected = Rdr097Phase2.step7FromDisk(Rdr097Phase0.out());
        assertEquals(Rdr097Phase2.STEP7, selected, "Phase 0 step 6's records send " + selected + " to step 7, not the configured " + Rdr097Phase2.STEP7);
        var done = Rdr097Phase2.step7(Rdr097Phase0.out(), Spec.RDR096, threads());
        report("step 7", done, Rdr097Phase2Report.step7(Rdr097Phase0.out()));
        assertEquals(32, done.size());
    }
}
