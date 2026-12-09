// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * The lamina-mh4 gain re-fit (docs/masking-field/kg14-gain-refit/PROTOCOL.md, declared before any run): one test per
 * stage, in the protocol's order. Each writes its files and its gate lines to {@code -Dkg14.refit.dir} (default
 * docs/masking-field/kg14-gain-refit); the next stage reads them, so it starts only after the previous one has exited
 * and its gate has been read. A stage fails the test only for the O0 conditions (a harness or control failure, or no
 * Stage A passer); every other end, including O4a, is a result and is written to summary.txt.
 *
 * <p>Run one stage: {@code ./mvnw -q test -Dtest='Kg14GainRefitTest#controls' -Dsurefire.excludedGroups=none
 * -Dkg14.refit.dir=docs/masking-field/kg14-gain-refit}, through lab-remote (protocol section 11). {@code summary} rewrites
 * summary.txt from the files, after the probe check has written probe-check.txt.
 */
@Tag("slow")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class Kg14GainRefitTest {

    static final Path OUT = Path.of(System.getProperty("kg14.refit.dir", "docs/masking-field/kg14-gain-refit"));

    private static void report(Kg14GainRefit.Gate gate) {
        System.out.println("== kg14 gain re-fit " + gate.tag + ": " + (gate.passed() ? "PASS" : "FAIL") + ", " + gate.steps + " steps, " + String.format("%.1f", gate.seconds) + " s");
        gate.lines().forEach(l -> System.out.println("   " + l));
        Kg14GainRefit.summary(OUT).forEach(l -> System.out.println("   " + l));
    }

    @Test
    @Order(0)
    void controls() {
        var gate = Kg14GainRefit.controls(OUT);
        report(gate);
        assertTrue(gate.passed(), "controls failed (O0), see " + OUT.resolve(Kg14GainRefit.CONTROLS) + ":\n" + String.join("\n", gate.lines()));
    }

    @Test
    @Order(1)
    void stageA() {
        assumeTrue(Kg14GainRefit.readResults(OUT).c1() && Kg14GainRefit.readResults(OUT).c2(), "the controls did not pass");
        var gate = Kg14GainRefit.stageA(OUT, Kg14GainRefit.grid());
        report(gate);
        assertTrue(gate.passed(), "Stage A has no passer (O0), see " + OUT.resolve(Kg14GainRefit.STAGE_A));
    }

    @Test
    @Order(2)
    void stageB1() {
        assumeTrue(Kg14GainRefit.readResults(OUT).stageAPassers() > 0, "Stage A has no passer");
        report(Kg14GainRefit.stageB1(OUT));
    }

    @Test
    @Order(3)
    void stageB2() {
        assumeTrue(Kg14GainRefit.readResults(OUT).b1Passers() > 0, "no point passes B1");
        report(Kg14GainRefit.stageB2(OUT));
    }

    @Test
    @Order(4)
    void stageC() {
        assumeTrue(Kg14GainRefit.readResults(OUT).b2Passers() > 0, "no point passes B2");
        report(Kg14GainRefit.stageC(OUT));
    }

    @Test
    @Order(5)
    void summary() {
        Kg14GainRefit.summary(OUT).forEach(l -> System.out.println("   " + l));
    }
}
