// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Cells;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Phase 0 score texts on hand-built records: each verdict branch of each bead, and a partial run set read as not run. */
class Rdr097Phase0ReportTest {

    static final double PEAK = Rdr097Phase0.PEAK;

    static double[] flat(double v) { return Rdr097MeasuresTest.flat(v); }

    /** Cells with V1's readout {@code s1} and V2's {@code s2} everywhere, and V1 rows equal and V2 rows {@code r2} apart on the line. */
    static Cells cells(double s1, double s2, double r2) {
        double[] row6 = flat(.3), row5 = flat(.3 + r2);
        return new Cells(flat(s1), flat(s2), flat(.3), flat(.3), row5, row6);
    }

    static Rdr097Record rec(String setting, String stim, Outcome o, Cells c, double maxRate) {
        return new Rdr097Record(setting, stim, Start.REST, PEAK, o, o == Outcome.READ_AT_T ? 40000 : 3900, .1, o == Outcome.READ_AT_T ? 40000 : 3900,
                                false, 0, new double[4], maxRate, c, .1, .1, 0, null, "test");
    }

    static void put(Path root, String setting, String stim, Outcome o, double s1, double s2) {
        rec(setting, stim, o, cells(s1, s2, 0), 1e-8).write(root);
    }

    // ---------------------------------------------------------------- step 1

    @Test
    void step1WithNothingOnDiskSaysSoAndDecidesNothing(@TempDir Path root) {
        var s = Rdr097Phase0Report.step1(root);
        assertTrue(s.contains("not run yet: no record at"), s);
        assertTrue(s.contains("not decided until both runs are on disk"), s);
        assertFalse(s.contains("P0 HOLDS"), s);
    }

    @Test
    void step1ReadsP0PerFigureAndProceedsWhenNoFigureSpreadsInV1(@TempDir Path root) {
        put(root, "p0-step1-v21-0", "FIG4", Outcome.CONVERGED, .0, .3);
        put(root, "p0-step1-v21-0", "FIG5", Outcome.CONVERGED, .01, .0);
        var s = Rdr097Phase0Report.step1(root);
        assertTrue(s.contains("FIG4: CONVERGED"), s);
        assertTrue(s.contains("S1 = 0.000000, S2 = 0.300000 -> P0 HOLDS"), s);
        assertTrue(s.contains("S1 = 0.010000, S2 = 0.000000 -> NEITHER SPREADS"), s);
        assertTrue(s.contains("No figure has a V1 spread: proceed"), s);
        assertFalse(s.contains("Alternative 3 (revised"), s);
    }

    @Test
    void step1TakesTheAlternative3BranchWhenS1IsAtOrAboveTheBarOnEitherFigure(@TempDir Path root) {
        put(root, "p0-step1-v21-0", "FIG4", Outcome.CONVERGED, .0, .3);
        put(root, "p0-step1-v21-0", "FIG5", Outcome.CONVERGED, .02, .3);
        var s = Rdr097Phase0Report.step1(root);
        assertTrue(s.contains("-> V1 SPREADS"), s);
        assertTrue(s.contains("BRANCH: S1 >= 0.02 on at least one figure: the RDR takes Alternative 3"), s);
        assertTrue(s.contains("no outcome is recorded"), s);
        assertTrue(s.contains("ART-paqy.8 stays open"), s);
    }

    @Test
    void step1FlagsARunThatDidNotConverge(@TempDir Path root) {
        put(root, "p0-step1-v21-0", "FIG4", Outcome.NOT_CONVERGED, .0, .0);
        put(root, "p0-step1-v21-0", "FIG5", Outcome.CONVERGED, .0, .3);
        var s = Rdr097Phase0Report.step1(root);
        assertTrue(s.contains("not converged (outcome NOT_CONVERGED)"), s);
        assertTrue(s.contains("NOTE: a figure's run did not converge"), s);
        assertTrue(s.contains("BOARD ASK for Sam"), s);
        assertTrue(s.contains("before the verdict is used"), s);
        assertFalse(s.contains("BRANCH: S1 >= 0.02"), "the Alternative 3 branch is not printed as decided on a run that did not converge:\n" + s);
        assertFalse(s.contains("the RDR takes Alternative 3"), s);
    }

    @Test
    void step1NamesTheOutcomeOfARunThatDivergedOrWasStiffnessUnmetAndNotAT40000Timeout(@TempDir Path root) {
        put(root, "p0-step1-v21-0", "FIG4", Outcome.DIVERGED, .0, .0);
        put(root, "p0-step1-v21-0", "FIG5", Outcome.STIFFNESS_UNMET, .0, .3);
        var s = Rdr097Phase0Report.step1(root);
        assertTrue(s.contains("not converged (outcome DIVERGED)"), s);
        assertTrue(s.contains("not converged (outcome STIFFNESS_UNMET)"), s);
        assertFalse(s.contains("NOT CONVERGED by t = 40000"), s);
        assertFalse(s.contains("S1 >= 0.02: V1 has its own spread"), "no V1-spread claim for a run with no S1 reading:\n" + s);
        assertTrue(s.contains("BOARD ASK for Sam"), s);
    }

    @Test
    void step1StillTakesTheAlternative3BranchWhenOneFigureSpreadsAndTheOtherDidNotConverge(@TempDir Path root) {
        put(root, "p0-step1-v21-0", "FIG4", Outcome.NOT_CONVERGED, .0, .0);
        put(root, "p0-step1-v21-0", "FIG5", Outcome.CONVERGED, .05, .3);
        var s = Rdr097Phase0Report.step1(root);
        assertTrue(s.contains("-> V1 SPREADS"), s);
        assertTrue(s.contains("BRANCH: S1 >= 0.02 on at least one figure"), "a converged figure with S1 >= 0.02 decides it on its own:\n" + s);
        assertTrue(s.contains("BOARD ASK for Sam"), s);
    }

    // ---------------------------------------------------------------- step 2

    @Test
    void step2ReadsP3AndSaysThePadAddsColumnsOnly(@TempDir Path root) {
        assertTrue(Rdr097Phase0Report.step2(root).contains("not run yet"));
        put(root, "p0-step2-pad12", "FIG4", Outcome.CONVERGED, .01, .019);
        var holds = Rdr097Phase0Report.step2(root);
        assertTrue(holds.contains("-> P3 HOLDS"), holds);
        assertTrue(holds.contains("The pad adds columns only"), holds);
        put(root, "p0-step2-pad12", "FIG4", Outcome.CONVERGED, .01, .02); // not written again: the record on disk wins at the run, here it is overwritten by hand
        var no = Rdr097Phase0Report.step2(root);
        assertTrue(no.contains("-> P3 DOES NOT HOLD"), no);
    }

    // ---------------------------------------------------------------- step 3

    /** The declared window: 1000 samples, t = 10, 20, ... 10000. */
    static final int SAMPLES = 1000;

    /**
     * A run record and a time series of the declared window (t = 10 to 10000 every 10) whose first samples are the given S1 and
     * rates and whose remaining ones repeat the last of each.
     */
    static void series(Path root, double[] s1, double[] rate56, double[] rateAll) {
        var times = new java.util.ArrayList<Double>();
        var samples = new java.util.ArrayList<double[]>();
        for (int i = 0; i < SAMPLES; i++) {
            int j = Math.min(i, s1.length - 1);
            times.add(10.0 * (i + 1));
            samples.add(new double[] {s1[j], rate56[j], rateAll[j]});
        }
        writeSeries(root, times, samples);
    }

    /** A run record and a time series at exactly the given sample times, with S1 0 and rates 1e-9. */
    static void seriesAt(Path root, double... t) {
        var times = new java.util.ArrayList<Double>();
        var samples = new java.util.ArrayList<double[]>();
        for (double x : t) {
            times.add(x);
            samples.add(new double[] {0, 1e-9, 1e-9});
        }
        writeSeries(root, times, samples);
    }

    private static void writeSeries(Path root, java.util.List<Double> times, java.util.List<double[]> samples) {
        rec("p0-step3-timecourse", "FIG4", Outcome.CONVERGED, cells(.2, .2, 0), 1e-8).write(root);
        var r = new LaminartRun.Result(Outcome.CONVERGED, null, 0, .1, 39, false, 0, 0, 100, times, samples, null);
        Rdr096Step0.writeAtomic(Rdr097Phase0.timecourse(root), Rdr097Phase0.timecourseText(r).getBytes(StandardCharsets.UTF_8));
    }

    static double[] seq(double... v) { return v; }

    @Test
    void step3HoldsWhenTheSpreadComesAfterTheLineHasSettledOnBothReadings(@TempDir Path root) {
        series(root, seq(0, 0, 0, 0, .05), seq(1, 1e-3, 1e-8, 1e-9, 1e-9), seq(1, 1, 1e-3, 1e-8, 1e-9));
        var s = Rdr097Phase0Report.step3(root);
        assertTrue(s.contains("t_L (a) rows 5 and 6: 30.0"), s);
        assertTrue(s.contains("t_L (b) every row:    40.0"), s);
        assertTrue(s.contains("t_S:                  50.0"), s);
        assertTrue(s.contains("P4: HOLDS"), s);
        assertFalse(s.contains("BOARD ASK"), s);
    }

    @Test
    void step3IsPendingWithABoardAskWhenTheTwoReadingsDisagree(@TempDir Path root) {
        // t_S = 40: after t_L (a) = 30 but not after t_L (b) = 50
        series(root, seq(0, 0, 0, .05, .05), seq(1, 1e-3, 1e-8, 1e-9, 1e-9), seq(1, 1, 1, 1, 1e-9));
        var s = Rdr097Phase0Report.step3(root);
        assertTrue(s.contains("P4 on reading (a): HOLDS"), s);
        assertTrue(s.contains("P4 on reading (b): DOES_NOT_HOLD"), s);
        assertTrue(s.contains("P4: PENDING"), s);
        assertTrue(s.contains("BOARD ASK for Sam: which grid rows"), s);
    }

    @Test
    void step3SaysWhenNoTLOrNoTSOccursInTheWindow(@TempDir Path root) {
        series(root, seq(0, 0, 0), seq(1, 1, 1), seq(1, 1, 1));
        var s = Rdr097Phase0Report.step3(root);
        assertTrue(s.contains("t_L (a) rows 5 and 6: none in the window"), s);
        assertTrue(s.contains("P4: NOT_EVALUABLE"), s);
        assertTrue(s.contains("Board ask for Sam"), s);
    }

    @Test
    void step3IsNotEvaluableWhenTheSeriesIsNotTheDeclaredWindow(@TempDir Path root) {
        // a series that stops at t = 100 (a diverged or stale record): t_L and t_S would be read from a window that is not the declared one
        seriesAt(root, 10, 20, 30, 40, 50, 60, 70, 80, 90, 100);
        var shortRun = Rdr097Phase0Report.step3(root);
        assertTrue(shortRun.contains("P4: NOT_EVALUABLE"), shortRun);
        assertTrue(shortRun.contains("ends at t = 100.0, not 10000"), shortRun);
        assertTrue(shortRun.contains("Board ask for Sam"), shortRun);
        assertFalse(shortRun.contains("P4: HOLDS") || shortRun.contains("P4: DOES_NOT_HOLD"), shortRun);
    }

    @Test
    void step3IsNotEvaluableWhenTheSeriesStartsLateOrIsUnevenOrEmpty(@TempDir Path root) {
        var late = new double[SAMPLES];
        for (int i = 0; i < SAMPLES; i++) late[i] = 10.0 * (i + 2);
        seriesAt(root, late);
        var s = Rdr097Phase0Report.step3(root);
        assertTrue(s.contains("P4: NOT_EVALUABLE") && s.contains("starts at t = 20.0, not 10"), s);

        var gap = new double[SAMPLES];
        for (int i = 0; i < SAMPLES; i++) gap[i] = 10.0 * (i + 1) + (i >= 500 ? 10 : 0);
        gap[SAMPLES - 1] = 10_000;
        seriesAt(root, gap);
        s = Rdr097Phase0Report.step3(root);
        assertTrue(s.contains("P4: NOT_EVALUABLE") && s.contains("spacing"), s);

        seriesAt(root);
        s = Rdr097Phase0Report.step3(root);
        assertTrue(s.contains("P4: NOT_EVALUABLE") && s.contains("no samples"), s);
    }

    @Test
    void step3AcceptsTheRoundingOfStepsTimesTheFloatDt(@TempDir Path root) {
        var t = new double[SAMPLES];
        for (int i = 0; i < SAMPLES; i++) t[i] = (i + 1) * 100L * (double) .1f;
        seriesAt(root, t);
        var s = Rdr097Phase0Report.step3(root);
        assertFalse(s.contains("not the declared window"), s);
    }

    @Test
    void step3PendingNamesTheReadingThatIsNotEvaluableAndDoesNotCallItARowSetQuestion(@TempDir Path root) {
        // reading (a) never settles in the window, reading (b) does, after which S1 spreads
        series(root, seq(0, 0, 0, .05), seq(1, 1, 1, 1), seq(1, 1, 1e-9, 1e-9));
        var s = Rdr097Phase0Report.step3(root);
        assertTrue(s.contains("P4: PENDING"), s);
        assertTrue(s.contains("reading (a) is not evaluable"), s);
        assertFalse(s.contains("which grid rows"), s);
    }

    @Test
    void step3WithNoSeriesIsNotRun(@TempDir Path root) {
        assertTrue(Rdr097Phase0Report.step3(root).contains("not run yet"));
        rec("p0-step3-timecourse", "FIG4", Outcome.CONVERGED, cells(.2, .2, 0), 1e-8).write(root);
        assertTrue(Rdr097Phase0Report.step3(root).contains("no time course at"));
    }

    // ---------------------------------------------------------------- step 4

    static void pair(Path root, double controlR2, double perturbedR2, double perturbedRate) {
        rec("p0-step4-unperturbed", "FIG4", Outcome.READ_AT_T, cells(.1, .1, controlR2), 1e-12).write(root);
        rec("p0-step4-perturbed", "FIG4", Outcome.READ_AT_T, cells(.1, .1, perturbedR2), perturbedRate).write(root);
    }

    @Test
    void step4ReadsTheControlFirstAndDecidesP5ByTheBeadsRule(@TempDir Path root) {
        pair(root, 0, .05, 1e-3);
        var holds = Rdr097Phase0Report.step4(root);
        assertTrue(holds.contains("control (unperturbed): READ_AT_T"), holds);
        assertTrue(holds.contains("R1 = 0.000000, R2 = 0.050000, largest rate at the read time = 1.000e-03"), holds);
        assertTrue(holds.contains("P5: HOLDS"), holds);
    }

    @Test
    void step4IsUndecidedWhateverThePerturbedRunShowsWhenTheControlSplits(@TempDir Path root) {
        pair(root, .02, .5, 1e-12);
        var s = Rdr097Phase0Report.step4(root);
        assertTrue(s.contains("P5: UNDECIDED_CONTROL_SPLITS"), s);
        assertTrue(s.contains("Open limit: no step separates rounding"), s);
    }

    @Test
    void step4SaysStableOrMovingWhenThePerturbedRunStaysSymmetric(@TempDir Path root) {
        pair(root, 0, 0, 1e-9);
        assertTrue(Rdr097Phase0Report.step4(root).contains("P5: STABLE"));
        pair(root, 0, 0, 1e-5);
        assertTrue(Rdr097Phase0Report.step4(root).contains("P5: UNDECIDED_MOVING"));
    }

    @Test
    void step4IsUndecidedOnAControlThatSplitsEvenWhenThePerturbedRunDiverged(@TempDir Path root) {
        rec("p0-step4-unperturbed", "FIG4", Outcome.READ_AT_T, cells(.1, .1, .03), 1e-12).write(root);
        rec("p0-step4-perturbed", "FIG4", Outcome.DIVERGED, cells(.1, .1, 0), Double.NaN).write(root);
        var s = Rdr097Phase0Report.step4(root);
        assertTrue(s.contains("P5: UNDECIDED_CONTROL_SPLITS"), s);
    }

    @Test
    void step4IsNotEvaluableOnARecordThatEndedShortOfTheReadTimeAndNamesIt(@TempDir Path root) {
        rec("p0-step4-unperturbed", "FIG4", Outcome.READ_AT_T, cells(.1, .1, 0), 1e-12).write(root);
        new Rdr097Record("p0-step4-perturbed", "FIG4", Start.REST, PEAK, Outcome.READ_AT_T, 2, .1, 2, false, 0, new double[4], 1e-12, cells(.1, .1, 0), .1, .1, 0,
                         null, "test").write(root);
        var s = Rdr097Phase0Report.step4(root);
        assertTrue(s.contains("P5: NOT_EVALUABLE"), s);
        assertTrue(s.contains("perturbed run") && s.contains("not read at t = 40000"), s);
        assertFalse(s.contains("P5: STABLE"), s);
    }

    @Test
    void step4NeedsBothRuns(@TempDir Path root) {
        rec("p0-step4-unperturbed", "FIG4", Outcome.READ_AT_T, cells(.1, .1, 0), 1e-12).write(root);
        var s = Rdr097Phase0Report.step4(root);
        assertTrue(s.contains("perturbed: not run yet"), s);
        assertTrue(s.contains("P5: not decided until both runs are on disk"), s);
    }

    // ---------------------------------------------------------------- step 0

    @Test
    void step0OnTheCommittedRecordsAloneShowsTheTierTableTheStartsAndWhatWaitsOnTheRuns(@TempDir Path root) {
        var s = Rdr097Phase0Report.step0(root);
        assertTrue(s.contains("Re-runs on disk: 0 of 6."), s);
        assertTrue(s.contains("setting printed baseline, attention peak 0.02"), s);
        for (String m : new String[] {"S1 ", "S2 ", "R1 ", "R2 ", "G4A", "G5A", "G5B", "G1 ", "G2 ", "G3 "}) assertTrue(s.contains("\n" + m), m);
        assertTrue(s.contains("FIG5                 start1  NOT_CONVERGED"), "Fig 5 start 1 does not converge for the printed model:\n" + s);
        assertTrue(s.contains("record"), s);
        // every one of the 44 starts is listed
        assertEquals(44, s.lines().filter(l -> l.matches("^\\S+\\s+(rest|start[123])\\s+[A-Z_]+ .*")).count(), s);
        // G3 holds from rest and from start 1 only: rest tier yes, robust tier no
        var g3 = s.lines().filter(l -> l.startsWith("G3 ")).findFirst().get();
        assertTrue(g3.contains("YES") && g3.contains("NO"), g3);
    }

    /** The six re-runs of step 0 as records that repeat the committed starts, with V2's readout {@code s2} and the rows {@code .3}. */
    static void sixReruns(Path root, double s2) {
        var imported = Rdr097Baseline.imported();
        for (var stim : Rdr097Phase0.fig45()) {
            for (Start k : Rdr097Phase0.PROBE_STARTS) {
                var c = imported.get(stim.name(), k, PEAK);
                var full = new Cells(c.cells().v1(), flat(s2), flat(.3), flat(.3), flat(.3), flat(.3));
                new Rdr097Record(Rdr097Phase0.STEP0, stim.name(), k, PEAK, c.outcome(), c.t(), c.dt(), c.endT(), c.rerun(), c.halvings(), c.lambdaDt(),
                                 1e-8, full, .1, .1, c.seed(), c.sources(), "test").write(root);
            }
        }
    }

    @Test
    void step0ReadsTheSixRerunsInPlaceOfTheImportAndChecksThemAgainstTheStartRecords(@TempDir Path root) {
        sixReruns(root, .01);
        var s = Rdr097Phase0Report.step0(root);
        assertTrue(s.contains("Re-runs on disk: 6 of 6."), s);
        assertEquals(6, s.lines().filter(l -> l.endsWith("-> SAME")).count(), s);
        assertFalse(s.contains("stop and report"), s);
        assertFalse(s.contains("Until all six are on disk"), s);
        // S2 at Fig 4's starts is now read
        var s2 = s.lines().filter(l -> l.trim().startsWith("S2@FIG4")).findFirst().get();
        assertFalse(s2.contains("UNKNOWN"), s2);
    }

    @Test
    void theBaselineHasNoGapsOnceAllSixRerunsAreOnDiskAndNamesEveryOneWhenItHas(@TempDir Path root) {
        assertEquals(List.of(), Rdr097Phase0Report.baselineGaps(root), "fewer than six on disk is a partial baseline, not a gap");
        sixReruns(root, .01);
        assertEquals(List.of(), Rdr097Phase0Report.baselineGaps(root));
        // the same six with V2's readout NaN at every cell: a converged run whose reading is NaN is UNKNOWN, and the gap is named
        var bad = root.resolve("nan");
        sixReruns(bad, Double.NaN);
        var gaps = Rdr097Phase0Report.baselineGaps(bad);
        assertFalse(gaps.isEmpty());
        assertTrue(gaps.stream().anyMatch(g -> g.startsWith("S2@FIG4 start1") && g.contains("UNKNOWN")), gaps.toString());
    }

    @Test
    void step0FlagsAReRunThatIsNotTheCommittedStart(@TempDir Path root) {
        var c = Rdr097Baseline.imported().get("FIG4", Start.START1, PEAK);
        double[] moved = c.cells().v1().clone();
        moved[3] += .01;
        var cells = new Cells(moved, flat(.01), flat(.3), flat(.3), flat(.3), flat(.3));
        new Rdr097Record(Rdr097Phase0.STEP0, "FIG4", Start.START1, PEAK, c.outcome(), c.t(), c.dt(), c.endT(), c.rerun(), c.halvings(), c.lambdaDt(),
                         1e-8, cells, .1, .1, c.seed(), c.sources(), "test").write(root);
        var s = Rdr097Phase0Report.step0(root);
        assertTrue(s.contains("DIFFERENT: stop and report"), s);
    }

    // ---------------------------------------------------------------- the files

    @Test
    void oneScoreFilePerLedgerDirectory(@TempDir Path root, @TempDir Path scores) throws java.io.IOException {
        put(root, "p0-step1-v21-0", "FIG4", Outcome.CONVERGED, 0, .3);
        var files = Rdr097Phase0Report.write(root, scores.resolve("scores"));
        assertEquals(List.of("p0-step0-printed.txt", "p0-step1-v21-0.txt", "p0-step2-pad12.txt", "p0-step3-timecourse.txt", "p0-step4-unperturbed.txt",
                             "p0-step4-perturbed.txt"), files.stream().map(p -> p.getFileName().toString()).toList());
        for (Path f : files) assertTrue(Files.size(f) > 0, f.toString());
        assertEquals(Files.readString(files.get(4)), Files.readString(files.get(5)), "step 4's verdict reads both runs, so both files carry it");
        assertTrue(Files.readString(files.get(1)).contains("FIG4: CONVERGED"));
    }

    @Test
    void theDefaultScoresDirectoryIsTheLedgers() {
        assertEquals(Path.of("docs", "laminart", "rdr-097", "scores"), Rdr097Phase0Report.SCORES);
    }
}
