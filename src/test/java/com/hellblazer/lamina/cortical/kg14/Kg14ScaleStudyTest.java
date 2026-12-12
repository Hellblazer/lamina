// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * The lamina-8jf main study (docs/masking-field/kg14-scale-study/PROTOCOL.md, declared before any run): superset
 * steals in the KG14-shaped field at 516 to 3,609 chunks. One test per run, in the protocol's order; each writes its
 * own files and its gate result, and the next run assumes the previous gate passed (D0 gates R0, R0 gates R1, R1 gates
 * R2, R2 gates R3). A failed gate is outcome O0 or O1 and the later runs do not start; the summary is written whatever
 * ran. R4, the LSODA cross-check, is {@code docs/masking-field/kg14-probe/scale_probe_check.py}.
 *
 * <p>Run: {@code ./mvnw -q test -Dtest=Kg14ScaleStudyTest -Dsurefire.excludedGroups=none
 * -Dkg14.scale.dir=docs/masking-field/kg14-scale-study}. Output goes to {@code docs/masking-field/kg14-scale-study/} or to
 * {@code -Dkg14.scale.dir}: static-checks.txt, reproduction.txt, trials.tsv, trace/, trace-cfn/, gap.tsv, scaling.tsv,
 * cf-n.tsv, summary.txt.
 */
@Tag("slow")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class Kg14ScaleStudyTest {

    static final Path OUT = Path.of(System.getProperty("kg14.scale.dir", "docs/masking-field/kg14-scale-study"));
    static final double DT = Kg14ScaleStudy.DT;
    static final List<Kg14ScaleStudy.Trial> TRIALS = Kg14ScaleStudy.trials();

    private static void report(Kg14ScaleStudy.Gate gate) {
        System.out.println("== kg14 scale study " + gate.tag + ": " + (gate.passed() ? "PASS" : "FAIL") + ", " + gate.steps + " steps, "
                           + String.format("%.1f", gate.seconds) + " s");
        gate.lines().forEach(l -> System.out.println("   " + l));
    }

    /** Gates evaluated in this JVM: a gate behind a failed {@code assumeTrue} is skipped and does not count. */
    private static final java.util.concurrent.atomic.AtomicInteger GATES_RUN = new java.util.concurrent.atomic.AtomicInteger();
    static final int GATES = 5; // D0, R0, R1, R2, R3

    private static void passes(Kg14ScaleStudy.Gate gate) {
        GATES_RUN.incrementAndGet();
        report(gate);
        assertTrue(gate.passed(), gate.tag + " gate failed, see " + Kg14ScaleStudy.gateFile(OUT, gate.tag) + ":\n" + String.join("\n", gate.lines()));
    }

    @Test
    @Order(0)
    void d0StaticChecks() {
        assertTrue(TRIALS.size() == 100, "the trial set is 100 trials");
        passes(Kg14ScaleStudy.d0(TRIALS, OUT));
    }

    @Test
    @Order(1)
    void r0ReproductionOnTheKit() {
        assumeTrue(Kg14ScaleStudy.gatePassed(OUT, "D0"), "D0 did not pass");
        passes(Kg14ScaleStudy.r0(TRIALS, OUT, new Kg14ScaleStudy.Reference(), DT));
    }

    @Test
    @Order(2)
    void r1InstrumentedBaseline() {
        assumeTrue(Kg14ScaleStudy.gatePassed(OUT, "R0"), "R0 did not pass");
        var gate = Kg14ScaleStudy.r1(TRIALS, OUT, DT);
        Kg14ScaleStudy.scaling(TRIALS, OUT, DT); // descriptive; written whatever the gate says, so a failed bound can be read against the data
        passes(gate);
    }

    @Test
    @Order(3)
    void r2OracleBaseline() {
        assumeTrue(Kg14ScaleStudy.gatePassed(OUT, "R1"), "R1 did not pass");
        passes(Kg14ScaleStudy.r2(TRIALS, OUT, DT));
    }

    @Test
    @Order(4)
    void r3CfNLesion() {
        assumeTrue(Kg14ScaleStudy.gatePassed(OUT, "R2"), "R2 did not pass");
        var result = Kg14ScaleStudy.r3(TRIALS, OUT, DT, false);
        if (result.breach() && result.gate().passed()) {
            report(result.gate());
            result = Kg14ScaleStudy.r3(TRIALS, OUT, DT / 2, true); // the protocol's one rerun at 2^-9
        }
        Kg14ScaleStudy.cfn(TRIALS, OUT);
        passes(result.gate());
    }

    @Test
    @Order(5)
    void summary() {
        var lines = Kg14ScaleStudy.summary(TRIALS, OUT, DT);
        lines.forEach(l -> System.out.println("   " + l));
    }

    /**
     * Non-vacuity of the assume chain: each run after D0 starts only if the gate before it passed in the output directory, and a run
     * that does not start is reported as skipped, so a build whose D0 file is missing, or whose filter selected one late run, is
     * green with the study unrun. This test fails unless all {@link #GATES} gates were evaluated in this JVM; a deliberate partial run
     * (one run by name) sets {@code -Dkg14.scale.partial=true}.
     */
    @Test
    @Order(6)
    void noGateWasSkipped() {
        assumeTrue(!Boolean.getBoolean("kg14.scale.partial"), "a partial run was declared");
        org.junit.jupiter.api.Assertions.assertEquals(GATES, GATES_RUN.get(),
                                                      "gates evaluated in this run: the assume chain skipped the rest");
    }
}
