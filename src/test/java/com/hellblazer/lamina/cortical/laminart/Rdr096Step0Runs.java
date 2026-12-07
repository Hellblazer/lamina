// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Group;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * RDR-096 Phase 1 Step 0 runs (ART-7l1h.3), one test per run group of {@link Rdr096Step0}: {@link #printed} (44 runs
 * from rest, plus 16 at FIG1_PAD), {@link #positive} (88, needs the printed group's outputs on disk) and {@link #power}
 * (88 kernel-draw runs). 236 FP64 runs under {@link Spec#RDR096}; each run is deterministic, so the threads change the
 * wall time only. One JVM per group:
 * <pre>
 *   ./mvnw -q test -Dtest='Rdr096Step0Runs#printed' -Dsurefire.excludedGroups=none
 *   ./mvnw -q test -Dtest=Rdr096Step0Runs -Dsurefire.excludedGroups=none -Dlaminart.step0.group=power
 * </pre>
 * System properties: {@code laminart.step0.group} (comma list of printed, positive, power; unset runs all three, in that
 * order), {@code laminart.step0.threads} (default: the processors the host grants), {@code laminart.step0.out} (default
 * docs/laminart/rdr-096/step0), {@code laminart.step0.resume} (true: skip a run whose record is on disk),
 * {@code laminart.step0.cells} (true: keep layer 6 x and layer 4 y per cell in the positive and power records; default false, the
 * printed group always keeps them). The scorer is {@link Rdr096Step0Score}.
 */
@Tag("slow")
@TestMethodOrder(OrderAnnotation.class)
class Rdr096Step0Runs {

    static Set<Group> selected() {
        String p = System.getProperty("laminart.step0.group", "");
        if (p.isBlank()) return Set.of(Group.values());
        return Arrays.stream(p.split(",")).map(Group::of).collect(Collectors.toSet());
    }

    static Path out() { return Path.of(System.getProperty("laminart.step0.out", Rdr096Step0.ROOT.toString())); }

    static int threads() { return Integer.getInteger("laminart.step0.threads", Runtime.getRuntime().availableProcessors()); }

    static boolean resume() { return Boolean.getBoolean("laminart.step0.resume"); }

    private static void run(Group g) {
        assumeTrue(selected().contains(g), g.id() + " is not selected by laminart.step0.group");
        List<Rdr096Step0.Run> runs = Rdr096Step0.runs(g);
        long t0 = System.nanoTime();
        var summaries = Rdr096Step0.runAll(runs, out(), Rdr096Step0.SPEC, Rdr096Step0.Model.REAL, threads(), resume());
        System.out.println("Step 0 " + g.id() + ": " + Rdr096Step0.tally(summaries) + "; " + summaries.stream().filter(s -> s.refused() != null).count()
                           + " second starts refused; wall " + (System.nanoTime() - t0) / 1_000_000_000L + " s on " + threads() + " threads");
        assertEquals(runs.size(), summaries.size(), g.id() + ": every run has a summary");
    }

    @Test
    @Order(1)
    void printed() { run(Group.PRINTED); }

    @Test
    @Order(2)
    void positive() { run(Group.POSITIVE); }

    @Test
    @Order(3)
    void power() { run(Group.POWER); }
}
