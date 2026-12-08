// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase2.Modulation;
import com.hellblazer.lamina.cortical.laminart.Rdr097Runner.Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-097 Phase 2 step 6a (attention peaks 0.05, 0.1 and 0.2 on the printed circuit): the modulation-check rule on synthetic end
 * states, the check read from the saved end state on disk, the setting, the run plan (eight runs per passing peak, none for a
 * failing one, attention on only), the report on synthetic records, the score file, and the whole step with the caps cut to
 * t = 2 into a temp root. No real run.
 */
class Rdr097Phase2Step6Test {

    static final Spec SHORT = Spec.RDR096.withCaps(2, 2);
    static final double[] PEAKS = {.05, .1, .2};
    static final String LABEL = "p2-printed";

    // a lattice small enough to place a value at every cell: 2 rows x 3 columns x 2 orientation planes
    static final int ROWS = 2, COLS = 3, N = ROWS * COLS, LEN = 2 * N;

    static double[] zeros() { return new double[LEN]; }

    static double[] at(int index, double v) {
        var z = zeros();
        z[index] = v;
        return z;
    }

    static Modulation check(Outcome o, double[] v1, double[] v2) { return Rdr097Phase2.modulation(.1, o, v1, v2, ROWS, COLS); }

    // ---------------------------------------------------------------- the rule

    @Test
    void theModulationCheckPassesAtExactlyOneFifthAndFailsAboveInEitherAreaAlone() {
        var at = check(Outcome.CONVERGED, at(11, .2), at(4, .2));
        assertTrue(at.passes(), "z = 0.2 is at the bar");
        // the cell of the largest z, as plane, row, column: index 11 is plane 1, row 1, column 2
        assertEquals(.2, at.v1().z(), 0);
        assertEquals(1, at.v1().plane());
        assertEquals(1, at.v1().row());
        assertEquals(2, at.v1().col());
        assertEquals(.2, at.v2().z(), 0);
        // index 4 is plane 0, row 1, column 1
        assertEquals(List.of(0, 1, 1), List.of(at.v2().plane(), at.v2().row(), at.v2().col()));
        double above = Math.nextUp(.2);
        assertFalse(check(Outcome.CONVERGED, at(3, above), at(0, 0)).passes(), "V1 just above, V2 fine");
        assertFalse(check(Outcome.CONVERGED, at(0, 0), at(3, above)).passes(), "V2 just above, V1 fine");
        assertTrue(check(Outcome.CONVERGED, at(3, Math.nextDown(.2)), at(3, Math.nextDown(.2))).passes());
        assertTrue(check(Outcome.CONVERGED, at(0, -5), at(0, -7)).passes(), "a negative z is below the bar");
    }

    @Test
    void aRunThatDidNotConvergeFailsTheCheckWhateverItsZ() {
        for (Outcome o : Outcome.values()) {
            assertEquals(o == Outcome.CONVERGED, check(o, zeros(), zeros()).passes(), o.name());
        }
        assertFalse(check(Outcome.CONVERGED, at(2, Double.NaN), zeros()).passes(), "NaN in V1");
        assertFalse(check(Outcome.CONVERGED, zeros(), at(2, Double.NaN)).passes(), "NaN in V2");
    }

    @Test
    void theCheckReadsEveryRowColumnAndOrientationPlaneOfBothAreas() {
        for (int i = 0; i < LEN; i++) {
            int plane = i / N, row = (i % N) / COLS, col = i % COLS;
            var v1 = check(Outcome.CONVERGED, at(i, .21), zeros());
            assertFalse(v1.passes(), "V1 cell " + i);
            assertEquals(List.of(plane, row, col), List.of(v1.v1().plane(), v1.v1().row(), v1.v1().col()), "V1 cell " + i);
            var v2 = check(Outcome.CONVERGED, zeros(), at(i, .21));
            assertFalse(v2.passes(), "V2 cell " + i);
            assertEquals(List.of(plane, row, col), List.of(v2.v2().plane(), v2.v2().row(), v2.v2().col()), "V2 cell " + i);
        }
    }

    @Test
    void theCheckNamesTheLayoutItReads() {
        assertThrows(IllegalArgumentException.class, () -> Rdr097Phase2.modulation(.1, Outcome.CONVERGED, new double[LEN - 1], zeros(), ROWS, COLS));
        assertThrows(IllegalArgumentException.class, () -> Rdr097Phase2.modulation(.1, Outcome.CONVERGED, zeros(), new double[1], ROWS, COLS));
    }

    // ---------------------------------------------------------------- the setting

    @Test
    void theSettingIsThePrintedCircuitOnTheBlankStimulus() {
        var s = Rdr097Phase2.printedSetting();
        assertEquals(LABEL, s.label());
        assertEquals(6, s.step());
        assertEquals(Setting.of("x", Params.PRINTED, Options.OFF, 0).fingerprint(), s.setting().fingerprint(), "the printed fingerprint");
        assertEquals(Rdr097Phase2Test.PRINTED_FP, s.setting().fingerprint());
        assertTrue(Rdr097Record.LABEL.matcher(s.label()).matches());
        for (double peak : PEAKS) {
            var eq = s.setting().circuit().build(Rdr097Runner.BLANK, peak);
            assertEquals(Params.PRINTED, eq.params);
            assertEquals(Options.OFF, eq.options);
            assertEquals(0, eq.params.kernelSeed());
            assertTrue(eq.withV2);
            assertEquals(12, eq.rows);
            assertEquals(51, eq.cols, "the unpadded grid");
            // attention on at the peak, no input at any cell: the blank stimulus as LaminartStimuli builds it
            var direct = LaminartStimuli.buildBlank(Bin.CENTRE, false, Params.PRINTED, peak, 0, Options.OFF);
            assertArrayEquals(direct.att, eq.att, 0);
            assertArrayEquals(direct.vPlus, eq.vPlus, 0);
            double top = 0;
            for (double a : eq.att) top = Math.max(top, a);
            assertTrue(top > .8 * peak && top <= peak, "the attention bump peaks near " + peak + ": " + top);
            for (double v : eq.v1.z) assertEquals(0, v, 0, "built at rest");
        }
        // two peaks are two different circuits' attention, not the same one
        var lo = s.setting().circuit().build(Rdr097Runner.BLANK, .05);
        var hi = s.setting().circuit().build(Rdr097Runner.BLANK, .2);
        assertFalse(java.util.Arrays.equals(lo.att, hi.att));
    }

    // ---------------------------------------------------------------- the run plan

    @Test
    void thePeaksAreTheThreeOfTheRdr() {
        assertArrayEquals(PEAKS, Rdr097Phase2.STEP6_PEAKS, 0);
    }

    @Test
    void aPassingPeakIsEightRunsFigs4And5AttentionOnFromRestAndStarts1To3() {
        for (double peak : PEAKS) {
            var runs = Rdr097Phase2.step6Runs(peak);
            assertEquals(8, runs.size());
            assertEquals(8, new HashSet<>(runs).size());
            assertEquals(List.of("FIG4", "FIG5"), runs.stream().map(r -> r.stim().name()).distinct().toList());
            assertEquals(List.of(Start.REST, Start.START1, Start.START2, Start.START3), runs.stream().map(Rdr097Phase2.Run::start).distinct().toList());
            for (var r : runs) assertEquals(peak, r.peak(), 0, r.stim().name() + " " + r.start().id() + " runs at the peak under test");
            for (var r : runs) assertFalse(r.stim().name().contains("OFF") || r.stim().name().equals("BLANK"), "attention on only, no blank here: " + r.stim().name());
            for (var stim : List.of("FIG4", "FIG5")) assertEquals(4, runs.stream().filter(r -> r.stim().name().equals(stim)).count());
        }
    }

    static Modulation modulation(double peak, boolean passes) {
        var z = passes ? zeros() : at(0, .5);
        return Rdr097Phase2.modulation(peak, Outcome.CONVERGED, z, zeros(), ROWS, COLS);
    }

    @Test
    void theRunPlanHoldsEightRunsPerPassingPeakAndNoneForAFailingOne() {
        var all = List.of(modulation(.05, true), modulation(.1, true), modulation(.2, true));
        var plan = Rdr097Phase2.step6Plan(all);
        assertEquals(24, plan.size());
        for (double p : PEAKS) assertEquals(8, plan.stream().filter(x -> x.peak() == p).count(), "peak " + p);
        // the middle peak fails: it is reported and has no run
        var mid = Rdr097Phase2.step6Plan(List.of(modulation(.05, true), modulation(.1, false), modulation(.2, true)));
        assertEquals(16, mid.size());
        assertTrue(mid.stream().noneMatch(x -> x.peak() == .1), "a failing peak schedules no run");
        assertEquals(.05, mid.get(0).peak(), 0);
        assertEquals(.2, mid.get(8).peak(), 0);
        for (var x : mid) assertEquals(x.peak(), x.run().peak(), 0);
        // none passes: nothing is run, and a plan from no check is empty too
        assertEquals(List.of(), Rdr097Phase2.step6Plan(List.of(modulation(.05, false), modulation(.1, false), modulation(.2, false))));
        assertEquals(List.of(), Rdr097Phase2.step6Plan(List.of()));
        assertEquals(List.of(.05, .2), Rdr097Phase2.passingPeaks(List.of(modulation(.05, true), modulation(.1, false), modulation(.2, true))));
    }

    // ---------------------------------------------------------------- the check read from the saved end state

    /** Writes a blank-stimulus run of the printed circuit: its end state with the given z, and its record (zMax from that state). */
    static Rdr097Record putBlank(Path root, double peak, Outcome o, double t, int halvings, Consumer<LaminartEquations> shape) {
        var setting = Rdr097Phase2.printedSetting().setting();
        var eq = setting.circuit().build(Rdr097Runner.BLANK, peak);
        shape.accept(eq);
        Rdr097Record.writeState(Rdr097Record.state(root, LABEL, "BLANK", peak, Start.REST), Rdr097Record.key(LABEL, "BLANK", peak, Start.REST), eq);
        var rec = new Rdr097Record(LABEL, "BLANK", Start.REST, peak, o, t, .1, t, false, halvings, new double[4], 1e-9,
                                   Rdr097Measures.cells(eq, LaminartStimuli.FIG4), Rdr097Measures.zMax(eq.v1.z), Rdr097Measures.zMax(eq.v2.z), 0, null,
                                   Rdr097Runner.fingerprint(setting, eq));
        rec.write(root);
        return rec;
    }

    static Consumer<LaminartEquations> z(int plane, int row, int col, double v1, double v2) {
        return eq -> {
            eq.v1.z[plane * eq.n + row * eq.cols + col] = v1;
            eq.v2.z[plane * eq.n + row * eq.cols + col] = v2;
        };
    }

    @Test
    void theCheckReadsTheEndStateOnDiskAndPassesAtExactlyOneFifth(@TempDir Path root) {
        assertNull(Rdr097Phase2.modulation(root, .05), "no run on disk: no verdict");
        putBlank(root, .05, Outcome.CONVERGED, 1500.5, 1, z(1, 11, 50, .2, .2));
        var m = Rdr097Phase2.modulation(root, .05);
        assertTrue(m.passes());
        assertEquals(.05, m.peak(), 0);
        assertEquals(Outcome.CONVERGED, m.outcome());
        assertEquals(List.of(1, 11, 50), List.of(m.v1().plane(), m.v1().row(), m.v1().col()), "the last cell of the 12 x 51 lattice's second plane");
        assertEquals(.2, m.v1().z(), 0);
        assertEquals(.2, m.v2().z(), 0);
    }

    @Test
    void theCheckFailsOnEitherAreaAboveOneFifthAndOnARunThatDidNotConverge(@TempDir Path root) {
        putBlank(root, .05, Outcome.CONVERGED, 10, 0, z(0, 0, 0, Math.nextUp(.2), 0));
        putBlank(root, .1, Outcome.CONVERGED, 10, 0, z(0, 5, 20, 0, Math.nextUp(.2)));
        putBlank(root, .2, Outcome.NOT_CONVERGED, 40000, 0, z(0, 0, 0, 0, 0));
        var v1 = Rdr097Phase2.modulation(root, .05);
        assertFalse(v1.passes());
        assertEquals(List.of(0, 0, 0), List.of(v1.v1().plane(), v1.v1().row(), v1.v1().col()));
        var v2 = Rdr097Phase2.modulation(root, .1);
        assertFalse(v2.passes());
        assertEquals(List.of(0, 5, 20), List.of(v2.v2().plane(), v2.v2().row(), v2.v2().col()));
        var nc = Rdr097Phase2.modulation(root, .2);
        assertFalse(nc.passes());
        assertEquals(Outcome.NOT_CONVERGED, nc.outcome());
    }

    @Test
    void aRecordThatDisagreesWithItsEndStateIsAnErrorNotAVerdict(@TempDir Path root) {
        var rec = putBlank(root, .05, Outcome.CONVERGED, 10, 0, z(0, 3, 3, .1, .1));
        // the record claims a smaller largest z than the state holds
        new Rdr097Record(rec.setting(), rec.stim(), rec.start(), rec.peak(), rec.outcome(), rec.t(), rec.dt(), rec.endT(), false, 0, rec.lambdaDt(),
                         rec.maxDxDt(), rec.cells(), .05, rec.zMaxV2(), 0, null, rec.circuit()).write(root);
        var e = assertThrows(IllegalStateException.class, () -> Rdr097Phase2.modulation(root, .05));
        assertTrue(e.getMessage().contains("end state") && e.getMessage().contains("record"), e.getMessage());
    }

    // ---------------------------------------------------------------- the report

    static void putRuns(Path root, double peak) {
        for (var run : Rdr097Phase2.step6Runs(peak)) Rdr097Phase2ReportTest.rec(LABEL, run, Rdr097Phase2ReportTest.cellsOf(run.stim().name())).write(root);
    }

    /** .05 passes, .1 fails on V1, .2 does not converge. */
    static void putSomePeaks(Path root) {
        putBlank(root, .05, Outcome.CONVERGED, 1234.5, 2, z(1, 5, 7, .13, .02));
        putBlank(root, .1, Outcome.CONVERGED, 800, 0, z(1, 4, 9, .25, .02));
        putBlank(root, .2, Outcome.NOT_CONVERGED, 40000, 3, z(0, 0, 0, 0, 0));
    }

    static String line(String text, String start) {
        return text.lines().filter(l -> l.trim().startsWith(start)).findFirst().orElseThrow(() -> new AssertionError("no line starting " + start + " in:\n" + text));
    }

    @Test
    void thePassingPeakIsReportedWithItsCheckItsRunsAndEveryMeasureAtBothTiers(@TempDir Path root) {
        putSomePeaks(root);
        putRuns(root, .05);
        var s = Rdr097Phase2Report.step6Peak(root, .05);
        assertTrue(s.startsWith("RDR-097 Phase 2 step 6: attention peak 0.05 on the printed circuit"), s);
        assertTrue(s.contains("setting p2-printed: " + Rdr097Phase2Test.PRINTED_FP), s);
        assertTrue(s.contains("modulation check: PASS"), s);
        assertTrue(line(s, "V1").contains("max z 0.130000") && line(s, "V1").contains("plane 1 row 5 col 7"), line(s, "V1"));
        assertTrue(line(s, "V2").contains("max z 0.020000"), line(s, "V2"));
        assertTrue(s.contains("CONVERGED") && s.contains("1234.5") && line(s, "blank").contains("restarts 2"), s);
        // eight runs, attention on, no attention-off run, each with outcome, t and restarts
        assertTrue(s.contains("8 of 8 runs on disk"), s);
        assertEquals(8, s.lines().filter(l -> l.matches("  (FIG4|FIG5) +(rest|start[123]) +CONVERGED +[0-9.]+ +[0-9]+")).count(), s);
        assertFalse(s.contains("ATT_OFF"), s);
        for (String m : List.of("S1", "S2", "R1", "R2", "G4A", "G5A", "G5B")) assertEquals(m + " YES YES", Rdr097Phase2ReportTest.measureLine(s, m), m);
        assertEquals("  S1@FIG5: rest 0.000000 YES; start1 0.000000 YES; start2* 0.000000 YES; start3* 0.000000 YES; rest tier YES, robust tier YES",
                     Rdr097Phase2ReportTest.criterionLine(s, "S1@FIG5"));
        double g4a = Rdr097Measures.g4a(Rdr097ScorerTest.good4().v1());
        assertTrue(Rdr097Phase2ReportTest.criterionLine(s, "G4A@FIG4").contains(String.format(Locale.ROOT, "rest %.6f YES", g4a)));
        assertTrue(s.contains("A is not defined here"), s);
        assertTrue(s.contains("guard (G1 to G3): Phase 3"), s);
    }

    @Test
    void aFailingPeakIsReportedWithItsMaximumAndRunsNothing(@TempDir Path root) {
        putSomePeaks(root);
        putRuns(root, .1); // stray records at a failing peak are not scored
        var v1 = Rdr097Phase2Report.step6Peak(root, .1);
        assertTrue(v1.contains("modulation check: FAIL"), v1);
        assertTrue(line(v1, "V1").contains("max z 0.250000") && line(v1, "V1").contains("plane 1 row 4 col 9"), line(v1, "V1"));
        assertTrue(v1.contains("not run on the printed circuit") && v1.contains("supports no outcome"), v1);
        assertFalse(v1.contains("S1") || v1.contains("YES"), "no measure is read at a failing peak:\n" + v1);
        var nc = Rdr097Phase2Report.step6Peak(root, .2);
        assertTrue(nc.contains("modulation check: FAIL") && nc.contains("did not converge"), nc);
        assertTrue(nc.contains("NOT_CONVERGED") && line(nc, "blank").contains("restarts 3"), nc);
    }

    @Test
    void aPeakWithNothingOnDiskSaysNotRunYetAndLeavesEveryVerdictUndecided(@TempDir Path root) {
        var s = Rdr097Phase2Report.step6Peak(root, .05);
        assertTrue(s.contains("modulation check: not run yet"), s);
        assertFalse(s.contains("PASS") || s.contains("FAIL") || s.contains("YES"), s);
        var all = Rdr097Phase2Report.step6(root);
        assertTrue(all.contains("not yet decided (modulation check not run): 0.05, 0.1, 0.2"), all);
        assertTrue(all.contains("meet S1, S2, R1 and R2 at the rest tier: none"), all);
        // a passing check with some of its eight runs missing leaves the peak undecided
        putBlank(root, .05, Outcome.CONVERGED, 10, 0, z(0, 0, 0, 0, 0));
        var part = Rdr097Phase2Report.step6Peak(root, .05);
        assertTrue(part.contains("modulation check: PASS") && part.contains("0 of 8 runs on disk") && part.contains("not run yet"), part);
        assertEquals("S1 UNKNOWN UNKNOWN", Rdr097Phase2ReportTest.measureLine(part, "S1"));
        assertTrue(Rdr097Phase2Report.step6(root).contains("not yet decided (records missing): 0.05"), Rdr097Phase2Report.step6(root));
    }

    @Test
    void theObservationNamesThePeaksThatMeetTheFourAtTheRestTier(@TempDir Path root) {
        putSomePeaks(root);
        putRuns(root, .05);
        var all = Rdr097Phase2Report.step6(root);
        assertTrue(all.contains("meet S1, S2, R1 and R2 at the rest tier: 0.05\n"), all);
        assertTrue(all.contains("failed the modulation check (not run, support no outcome): 0.1, 0.2"), all);
        assertTrue(all.contains("(Phase 3 admission input; observations, they decide nothing)"), all);
        // a peak that passes the check and does not meet S2 is not an input
        putBlank(root, .2, Outcome.CONVERGED, 900, 0, z(0, 0, 0, .1, .1));
        for (var run : Rdr097Phase2.step6Runs(.2)) {
            var cells = Rdr097Phase2ReportTest.cellsOf(run.stim().name());
            var spread = Rdr097ScorerTest.spread4().v1();
            var c = run.stim().name().equals("FIG4") ? new Rdr097Measures.Cells(cells.v1(), spread, cells.v1Row5(), cells.v1Row6(), cells.v2Row5(), cells.v2Row6()) : cells;
            Rdr097Phase2ReportTest.rec(LABEL, run, c).write(root);
        }
        var s2 = Rdr097Phase2Report.step6(root);
        assertTrue(s2.contains("meet S1, S2, R1 and R2 at the rest tier: 0.05\n"), s2);
        assertEquals("S2 NO NO", Rdr097Phase2ReportTest.measureLine(Rdr097Phase2Report.step6Peak(root, .2), "S2"));
        // S1 is written at each peak that has it (P6: does a larger peak remove V1's tail)
        assertTrue(s2.contains("S1 at each peak, Fig 4 / Fig 5, rest: 0.05 0.000000 / 0.000000"), s2);
    }

    @Test
    void s1IsWrittenPerFigureInTheOrderFig4ThenFig5(@TempDir Path root) {
        putSomePeaks(root);
        for (var run : Rdr097Phase2.step6Runs(.05)) {
            var c = Rdr097Phase2ReportTest.cellsOf(run.stim().name());
            var v1 = c.v1().clone();
            for (int cell = Rdr097Measures.SPREAD_FIRST; cell <= Rdr097Measures.SPREAD_LAST; cell++) v1[cell - 1] = run.stim().name().equals("FIG4") ? .015 : .005;
            Rdr097Phase2ReportTest.rec(LABEL, run, new Rdr097Measures.Cells(v1, c.v2(), c.v1Row5(), c.v1Row6(), c.v2Row5(), c.v2Row6())).write(root);
        }
        var text = Rdr097Phase2Report.step6Observations(root);
        assertTrue(text.contains("S1 at each peak, Fig 4 / Fig 5, rest: 0.05 0.015000 / 0.005000;"), text);
        assertTrue(text.contains("meet S1, S2, R1 and R2 at the rest tier: 0.05\n"), text);
    }

    @Test
    void aPeakThatHasNotBeenCheckedHasNotPassed() {
        var checks = java.util.Arrays.asList(modulation(.05, true), null, modulation(.2, true));
        assertEquals(List.of(.05, .2), Rdr097Phase2.passingPeaks(checks));
        assertEquals(16, Rdr097Phase2.step6Plan(checks).size());
        assertEquals(List.of(), Rdr097Phase2.passingPeaks(java.util.Arrays.asList(null, null, null)));
    }

    @Test
    void aNegativeZeroLargestZAgreesWithTheRecordsPositiveZero(@TempDir Path root) {
        // the end state's first largest z is -0.0 and the record's (Math.max) is 0.0: the same number, not a disagreement
        putBlank(root, .05, Outcome.CONVERGED, 10, 0, z(0, 0, 0, -0.0, -0.0));
        var m = Rdr097Phase2.modulation(root, .05);
        assertTrue(m.passes());
        assertEquals(0, m.v1().z(), 0);
    }

    // ---------------------------------------------------------------- the score file

    @Test
    void theScoreFileHoldsAllPeaksAndExistsOnlyWithRecords(@TempDir Path root, @TempDir Path scores) throws java.io.IOException {
        assertEquals(List.of(), Rdr097Phase2Report.write(root, scores));
        assertFalse(Rdr097Phase2Report.all(root).containsKey(LABEL));
        putSomePeaks(root);
        putRuns(root, .05);
        var files = Rdr097Phase2Report.write(root, scores);
        assertEquals(List.of("p2-printed.txt"), files.stream().map(p -> p.getFileName().toString()).toList());
        var text = Files.readString(scores.resolve("p2-printed.txt"));
        for (double p : PEAKS) assertTrue(text.contains("attention peak " + p + " on the printed circuit"), "peak " + p + " is in the one file:\n" + text);
        assertEquals(Rdr097Phase2Report.step6(root), text);
        assertEquals(3 + 8, Rdr097Phase2.step6OnDisk(root));
    }

    // ---------------------------------------------------------------- the whole step, caps cut to t = 2

    static List<String> files(Path root) throws java.io.IOException {
        try (var s = Files.list(root.resolve(LABEL))) {
            return s.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(".fp64-run.txt")).sorted().toList();
        }
    }

    @Test
    void theChecksThatDoNotConvergeRunNothingFurther(@TempDir Path root) throws java.io.IOException {
        var r = Rdr097Phase2.step6(root, SHORT, 3);
        assertEquals(3, r.checks().size(), "three modulation-check runs");
        assertEquals(List.of(.05, .1, .2), r.checks().stream().map(d -> d.record().peak()).toList());
        for (var d : r.checks()) {
            assertEquals("BLANK", d.record().stim());
            assertEquals(Start.REST, d.record().start());
            assertEquals(Outcome.NOT_CONVERGED, d.record().outcome());
            assertFalse(d.skipped());
        }
        assertTrue(r.modulation().stream().noneMatch(Modulation::passes), "a run that does not converge fails");
        assertTrue(r.runs().isEmpty());
        assertEquals(3, r.runCount());
        assertEquals(List.of("BLANK.p0.05.rest.fp64-run.txt", "BLANK.p0.1.rest.fp64-run.txt", "BLANK.p0.2.rest.fp64-run.txt"), files(root));
        // the state is beside each record
        for (double p : PEAKS) assertTrue(Files.exists(Rdr097Record.state(root, LABEL, "BLANK", p, Start.REST)));
        assertTrue(Rdr097Phase2.step6(root, SHORT, 3).checks().stream().allMatch(Rdr097Runner.Done::skipped), "a finished check is not made again");
        try (var dirs = Files.list(root)) {
            assertEquals(List.of(LABEL), dirs.map(p -> p.getFileName().toString()).toList());
        }
    }

    @Test
    void eachPassingPeakRunsEightAndAFailingPeakNone(@TempDir Path root) throws java.io.IOException {
        // checks already on disk (so the runner skips them): .05 and .2 pass, .1 fails on V2
        putBlank(root, .05, Outcome.CONVERGED, 100, 0, z(0, 0, 0, .1, .1));
        putBlank(root, .1, Outcome.CONVERGED, 100, 0, z(0, 0, 0, .1, .3));
        putBlank(root, .2, Outcome.CONVERGED, 100, 0, z(0, 0, 0, .2, .2));
        var r = Rdr097Phase2.step6(root, SHORT, 4);
        assertEquals(List.of(true, false, true), r.modulation().stream().map(Modulation::passes).toList());
        assertTrue(r.checks().stream().allMatch(Rdr097Runner.Done::skipped));
        assertEquals(List.of(.05, .2), new ArrayList<>(r.runs().keySet()));
        for (var e : r.runs().entrySet()) {
            assertEquals(8, e.getValue().size(), "peak " + e.getKey());
            var plan = Rdr097Phase2.step6Runs(e.getKey());
            for (int i = 0; i < 8; i++) {
                var rec = e.getValue().get(i).record();
                assertEquals(plan.get(i).stim().name(), rec.stim());
                assertEquals(plan.get(i).start(), rec.start());
                assertEquals(e.getKey(), rec.peak(), 0);
                assertEquals(LABEL, rec.setting());
                assertEquals(Rdr097Phase2Test.PRINTED_FP + " lattice=12x51", rec.circuit());
                assertEquals(rec.start().probe(), rec.sources() != null);
                assertFalse(e.getValue().get(i).skipped());
            }
        }
        assertEquals(3 + 8 * 2, r.runCount());
        var names = files(root);
        assertEquals(3 + 16, names.size());
        assertTrue(names.stream().noneMatch(n -> n.contains(".p0.1.") && !n.startsWith("BLANK")), "no run at the failing peak: " + names);
        assertTrue(names.stream().noneMatch(n -> n.contains("ATT_OFF")), names.toString());
        assertEquals(8, names.stream().filter(n -> n.contains(".p0.05.") && !n.startsWith("BLANK")).count());
        assertEquals(8, names.stream().filter(n -> n.contains(".p0.2.") && !n.startsWith("BLANK")).count());
        // run again: everything is on disk
        var again = Rdr097Phase2.step6(root, SHORT, 4);
        assertTrue(again.runs().values().stream().flatMap(List::stream).allMatch(Rdr097Runner.Done::skipped));
        // and the report reads what the step made
        var text = Rdr097Phase2Report.step6(root);
        assertTrue(text.contains("8 of 8 runs on disk"), text);
        assertTrue(text.contains("failed the modulation check (not run, support no outcome): 0.1"), text);
    }

    @Test
    void aCheckOnAnotherCircuitUnderTheSameLabelIsRefused(@TempDir Path root) {
        // a record of the printed label made on another circuit is an error, not a skip (the runner's fingerprint rule)
        var other = Setting.of(LABEL, Params.PRINTED.withTPlusV2Scale(.7), Options.OFF, 0);
        Rdr097Runner.runOne(other, Rdr097Runner.BLANK, Start.REST, .05, root, SHORT);
        assertThrows(IllegalStateException.class, () -> Rdr097Phase2.step6(root, SHORT, 3));
    }
}
