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
        var want = new java.util.ArrayList<>(List.of("p0-step0-printed.txt", "p0-step1-v21-0.txt", "p0-step2-pad12.txt", "p0-step3-timecourse.txt",
                                                     "p0-step4-unperturbed.txt", "p0-step4-perturbed.txt", "p0-step5-v21-0-reflect.txt"));
        for (var st : Rdr097Phase0.step6Settings()) want.add(st.label() + ".txt");
        want.add("p0-step6-peak.txt");
        assertEquals(want, files.stream().map(p -> p.getFileName().toString()).toList());
        assertEquals(16, files.size());
        for (Path f : files) assertTrue(Files.size(f) > 0, f.toString());
        assertEquals(Files.readString(files.get(4)), Files.readString(files.get(5)), "step 4's verdict reads both runs, so both files carry it");
        for (int i = 8; i < files.size(); i++) assertEquals(Files.readString(files.get(7)), Files.readString(files.get(i)), "step 6's verdict reads all nineteen runs, so every file carries it");
        assertTrue(Files.readString(files.get(1)).contains("FIG4: CONVERGED"));
    }

    @Test
    void theDefaultScoresDirectoryIsTheLedgers() {
        assertEquals(Path.of("docs", "laminart", "rdr-097", "scores"), Rdr097Phase0Report.SCORES);
    }

    // ---------------------------------------------------------------- step 5

    /** The verdict lines of a score text: the ones that start "VERDICT" (the rule is restated above them, so the rest says nothing of what was decided). */
    static String verdict(String text) { return text.lines().filter(l -> l.startsWith("VERDICT")).collect(java.util.stream.Collectors.joining("\n")); }

    @Test
    void step5WithNothingOnDiskSaysSoAndDecidesNothing(@TempDir Path root) {
        var s = Rdr097Phase0Report.step5(root);
        assertTrue(s.contains("not run yet: no record at"), s);
        assertEquals("", verdict(s), s);
    }

    @Test
    void step5AtStep1sValueReportsNoChangeAndStep6Runs(@TempDir Path root) {
        put(root, "p0-step5-v21-0-reflect", "FIG4", Outcome.CONVERGED, .0382, .3);
        var s = Rdr097Phase0Report.step5(root);
        assertTrue(s.contains("FIG4: CONVERGED"), s);
        assertTrue(s.contains("S1 = 0.038200"), s);
        assertTrue(s.contains("S1 minus 0.0382 = +0.000000"), s);
        assertTrue(s.contains("within 0.001"), s);
        assertTrue(s.contains("-> V1'S OWN"), s);
        assertTrue(verdict(s).contains("step 6 runs"), s);
        assertFalse(verdict(s).contains("do not run"), s);
    }

    @Test
    void step5BelowTheBarSaysTheEdgesSeedTheTailAndStopsStep6AndPhase2Steps7And8(@TempDir Path root) {
        put(root, "p0-step5-v21-0-reflect", "FIG4", Outcome.CONVERGED, .0199999, .3);
        var s = Rdr097Phase0Report.step5(root);
        assertTrue(s.contains("-> SEEDED BY THE GRID'S EDGES"), s);
        assertTrue(verdict(s).contains("step 6 and Phase 2 steps 7 and 8 do not run"), s);
        assertTrue(verdict(s).contains("Phase 2 runs steps 1 to 6 as accepted"), s);
        assertTrue(s.contains("S1 minus 0.0382 = -0.018200"), s);
        assertTrue(s.contains("more than 0.001") && s.contains("reported"), "the change is reported: " + s);
        assertFalse(s.contains("BOARD ASK"), "no hold, no board ask: " + s);
    }

    @Test
    void step5AtTheBarIsV1sOwnAndStep6Runs(@TempDir Path root) {
        put(root, "p0-step5-v21-0-reflect", "FIG4", Outcome.CONVERGED, .02, .3);
        var s = Rdr097Phase0Report.step5(root);
        assertTrue(s.contains("-> V1'S OWN") && verdict(s).contains("step 6 runs"), s);
    }

    @Test
    void step5ALargeChangeIsReportedAndTheRuleStillDecidesAsWritten(@TempDir Path root) {
        put(root, "p0-step5-v21-0-reflect", "FIG4", Outcome.CONVERGED, .1, .3);
        var s = Rdr097Phase0Report.step5(root);
        assertTrue(s.contains("S1 minus 0.0382 = +0.061800") && s.contains("more than 0.001"), s);
        assertTrue(verdict(s).contains("step 6 runs"), s);
        assertFalse(s.contains("BOARD ASK") || s.toLowerCase(java.util.Locale.ROOT).contains("paus"), s);
    }

    @Test
    void step5ARunThatDidNotConvergeIsV1sOwnAndStep6RunsWithNoBoardAsk(@TempDir Path root) {
        put(root, "p0-step5-v21-0-reflect", "FIG4", Outcome.NOT_CONVERGED, .0, .3);
        var s = Rdr097Phase0Report.step5(root);
        assertTrue(s.contains("NOT_CONVERGED") && s.contains("did not converge"), s);
        assertTrue(verdict(s).contains("the tail is V1's own") && verdict(s).contains("step 6 runs"), s);
        assertFalse(s.contains("BOARD ASK"), s);
        assertFalse(s.contains("SEEDED BY THE GRID'S EDGES"), "an S1 of 0 on a run that did not converge is not a reading: " + s);
        assertTrue(s.contains("S1 = not read (the bar does not apply to a run that did not converge)"), s);
        assertFalse(s.contains("S1 = 0.000000"), "no S1 value is printed for a run that did not converge: " + s);
        assertFalse(s.contains("S1 minus 0.0382"), "no change against step 1: " + s);
        assertFalse(s.contains("as the edge argument expects") || s.contains("does not hold as stated"), "no sentence on the edge argument: " + s);
    }

    // ---------------------------------------------------------------- step 6

    static final String PEAK_DIR = "p0-step6-peak";

    /** A run record at {@code peak} with V1's readout {@code v1}, V2's flat {@code s2}, and V1 rows 5 and 6 as given. */
    static Rdr097Record at(String setting, String stim, double peak, Outcome o, double[] v1, double s2, double[] v1r5, double[] v1r6) {
        var c = new Cells(v1, flat(s2), v1r5, v1r6, flat(.3), flat(.3));
        return new Rdr097Record(setting, stim, Start.REST, peak, o, 3900, .1, 3900, false, 0, new double[4], 1e-8, c, .1, .1, 0, null, "test");
    }

    /** One setting's two runs with flat V1 readouts {@code s1f4} and {@code s1f5}. */
    static void put6(Path root, Rdr097Phase0.Step6Setting st, Outcome o4, double s1f4, Outcome o5, double s1f5) {
        put(root, st.label(), "FIG4", o4, s1f4, .3);
        put(root, st.label(), "FIG5", o5, s1f5, .3);
    }

    static void putPeaks(Path root, double s1, double lineEnd) {
        double[] v1 = flat(s1);
        for (int cell = 38; cell <= 43; cell++) v1[cell - 1] = lineEnd;
        for (double peak : Rdr097Phase0.STEP6_PEAKS) at(PEAK_DIR, "FIG4", peak, Outcome.CONVERGED, v1, .3, flat(.3), flat(.3)).write(root);
    }

    /** All sixteen lever runs: {@code stops[i]} says whether setting i has S1 under the bar on both figures. */
    static void putAll16(Path root, boolean... stops) {
        var all = Rdr097Phase0.step6Settings();
        for (int i = 0; i < 8; i++) put6(root, all.get(i), Outcome.CONVERGED, stops[i] ? .0 : .0382, Outcome.CONVERGED, stops[i] ? .0 : .0128);
    }

    @Test
    void step6WithNothingOnDiskSaysSoAndDecidesNothing(@TempDir Path root) {
        var s = Rdr097Phase0Report.step6(root);
        assertTrue(s.contains("not run yet: no record at"), s);
        assertTrue(s.contains("not decided until all sixteen lever runs are on disk"), s);
        assertEquals("", verdict(s).replaceAll("VERDICT: not decided until all sixteen lever runs are on disk.*", ""), s);
        assertFalse(s.contains("goes to Phase 2 step 7"), s);
    }

    @Test
    void step6ReportsS1S2R1R2ForEveryRunAndTheFig4OnlyQuantitiesOnFig4(@TempDir Path root) {
        var st = Rdr097Phase0.step6Settings().get(0);
        double[] v1 = flat(.05);
        v1[43] = .141; v1[44] = .122; v1[45] = .103;           // cells 44, 45, 46
        for (int cell = 38; cell <= 43; cell++) v1[cell - 1] = .30 + (cell - 38) * .01; // mean .325
        // row 5 and row 6 differ by .05 at cell 12: on Fig 4's line, not in Fig 5's dashes
        double[] r5 = flat(.3), r6 = flat(.3);
        r5[11] = .35;
        at(st.label(), "FIG4", .02, Outcome.CONVERGED, v1, .31, r5, r6).write(root);
        at(st.label(), "FIG5", .02, Outcome.CONVERGED, v1, .29, r5, r6).write(root);
        var s = Rdr097Phase0Report.step6(root);
        var fig4 = s.lines().filter(l -> l.contains(st.label()) && l.contains("FIG4")).findFirst().orElseThrow();
        var fig5 = s.lines().filter(l -> l.contains(st.label()) && l.contains("FIG5")).findFirst().orElseThrow();
        assertTrue(s.contains(st.label()), s);
        assertTrue(fig4.contains("S1 = 0.050000") && fig4.contains("S2 = 0.310000"), fig4);
        assertTrue(fig4.contains("R1 = 0.050000") && fig4.contains("R2 = 0.000000"), "Fig 4 reads R1 on the line, cells 6 to 43: " + fig4);
        assertTrue(fig5.contains("S1 = 0.050000") && fig5.contains("S2 = 0.290000"), fig5);
        assertTrue(fig5.contains("R1 = 0.000000"), "cell 12 is not in Fig 5's dashes: " + fig5);
        String g4a = String.format(java.util.Locale.ROOT, "%.6f", Rdr097Measures.g4a(v1));
        assertTrue(fig4.contains("G4(a) = " + g4a), fig4);
        assertTrue(fig4.contains("cells 44, 45, 46 = 0.141000, 0.122000, 0.103000"), fig4);
        assertTrue(fig4.contains("line-end level = 0.325000"), fig4);
        assertFalse(fig5.contains("G4(a)") || fig5.contains("cells 44") || fig5.contains("line-end"), "Fig 4 only: " + fig5);
    }

    @Test
    void step6IsNotDecidedWhileAnyLeverRunIsMissingAndNamesIt(@TempDir Path root) {
        var all = Rdr097Phase0.step6Settings();
        for (int i = 0; i < 8; i++) {
            if (i == 3) {
                put(root, all.get(i).label(), "FIG4", Outcome.CONVERGED, 0, .3);   // Fig 5 missing
            } else {
                put6(root, all.get(i), Outcome.CONVERGED, 0, Outcome.CONVERGED, 0);
            }
        }
        var s = Rdr097Phase0Report.step6(root);
        assertTrue(s.contains("not decided until all sixteen lever runs are on disk"), s);
        assertTrue(s.contains("missing: " + all.get(3).label() + " FIG5"), s);
        assertFalse(s.contains("goes to Phase 2 step 7"), "a first passing setting cannot be named while an earlier one is unread: " + s);
    }

    @Test
    void step6SendsTheFirstStoppingSettingOfEachLeverToPhase2Step7(@TempDir Path root) {
        // T+ 1.25 no, 1.5 yes, 2.0 yes; H_V1 .9 .8 no, .7 .6 .5 yes
        putAll16(root, false, true, true, false, false, true, true, true);
        var all = Rdr097Phase0.step6Settings();
        var s = Rdr097Phase0Report.step6(root);
        assertTrue(s.contains(all.get(1).label() + ": STOPS V1'S SPREAD"), s);
        assertTrue(s.contains(all.get(0).label() + ": does not stop"), s);
        assertTrue(s.contains("goes to Phase 2 step 7: V1 T+ scale 1.5, H_V1 scale 0.7"), s);
        assertTrue(s.contains("2 settings"), s);
        assertFalse(verdict(s).contains("do not run"), s);
        assertFalse(s.contains("uninformative about H_V1"), s);
    }

    @Test
    void step6WhenNoSettingStopsTheSpreadPhase2Steps7And8DoNotRunAndHV1IsUninformative(@TempDir Path root) {
        putAll16(root, false, false, false, false, false, false, false, false);
        var s = Rdr097Phase0Report.step6(root);
        assertTrue(s.contains("no setting stops V1's spread: Phase 2 steps 7 and 8 do not run"), s);
        assertTrue(s.contains("uninformative about H_V1"), s);
        assertFalse(s.contains("goes to Phase 2 step 7"), s);
        assertTrue(s.contains("No outcome is recorded from this step alone"), s);
    }

    @Test
    void step6NoHV1SettingPassingSaysUninformativeEvenWhenATPlusSettingGoesOn(@TempDir Path root) {
        putAll16(root, true, false, false, false, false, false, false, false);
        var s = Rdr097Phase0Report.step6(root);
        assertTrue(s.contains("goes to Phase 2 step 7: V1 T+ scale 1.25"), s);
        assertTrue(s.contains("1 setting"), s);
        assertTrue(s.contains("uninformative about H_V1"), s);
    }

    @Test
    void step6ARunThatDidNotConvergeCountsAsNotMeetingAndIsNamed(@TempDir Path root) {
        putAll16(root, true, true, true, true, true, true, true, true);
        var all = Rdr097Phase0.step6Settings();
        put6(root, all.get(0), Outcome.CONVERGED, 0, Outcome.NOT_CONVERGED, 0);   // overwrites: Fig 5 did not converge
        var s = Rdr097Phase0Report.step6(root);
        assertTrue(s.contains(all.get(0).label() + ": does not stop") && s.contains("did not converge"), s);
        assertTrue(s.contains("goes to Phase 2 step 7: V1 T+ scale 1.5, H_V1 scale 0.9"), "1.25 does not count, so 1.5 is the first: " + s);
    }

    @Test
    void step6ThePeakRunsReportTheSameQuantitiesAreExemptFromTheModulationCheckAndDecideNothing(@TempDir Path root) {
        putAll16(root, false, false, false, false, false, false, false, false);
        // step 1's Fig 4 record at peak 0.02 (the reference line-end level) and three peak runs that bring S1 under the bar by a lower line-end level
        double[] ref = flat(.2);
        for (int cell = 38; cell <= 43; cell++) ref[cell - 1] = .30;
        at("p0-step1-v21-0", "FIG4", .02, Outcome.CONVERGED, ref, .3, flat(.3), flat(.3)).write(root);
        putPeaks(root, .01, .25);
        var s = Rdr097Phase0Report.step6(root);
        for (double peak : Rdr097Phase0.STEP6_PEAKS) assertTrue(s.contains("peak " + peak + ": CONVERGED"), "peak " + peak + "\n" + s);
        assertTrue(s.contains("exempt from the modulation check"), s);
        assertTrue(s.contains("decide nothing"), s);
        assertTrue(s.contains("S1 below 0.02 and line-end level lower than step 1's at peak 0.02 (0.250000 against 0.300000); observation only, decides nothing"), s);
        assertFalse(s.contains("the tail follows the line's level") || s.contains("V1's balance"), "the RDR's conclusion is not generated: " + s);
        assertTrue(s.contains("line-end level = 0.250000") && s.contains("cells 44, 45, 46 ="), s);
        // they decide nothing: S1 under the bar on all three peak runs leaves the lever verdict as it was
        assertTrue(s.contains("no setting stops V1's spread: Phase 2 steps 7 and 8 do not run"), s);
        assertFalse(s.contains("goes to Phase 2 step 7"), s);
    }

    @Test
    void step6ThePeakRunsDoNotSayTheTailFollowsTheLevelWhenS1StaysAboveTheBar(@TempDir Path root) {
        double[] ref = flat(.2);
        for (int cell = 38; cell <= 43; cell++) ref[cell - 1] = .30;
        at("p0-step1-v21-0", "FIG4", .02, Outcome.CONVERGED, ref, .3, flat(.3), flat(.3)).write(root);
        putPeaks(root, .0382, .25);
        var s = Rdr097Phase0Report.step6(root);
        assertFalse(s.contains("line-end level lower than step 1's"), s);
        assertTrue(s.contains("peak 0.05: CONVERGED"), s);
    }

    @Test
    void step6SaysStep6DoesNotRunWhenStep5FoundTheEdgesSeedTheTail(@TempDir Path root) {
        put(root, "p0-step5-v21-0-reflect", "FIG4", Outcome.CONVERGED, .01, .3);
        var s = Rdr097Phase0Report.step6(root);
        assertTrue(verdict(s).contains("step 5 found the tail seeded by the grid's edges: step 6 and Phase 2 steps 7 and 8 do not run"), s);
        put(root, "p0-step5-v21-0-reflect", "FIG4", Outcome.CONVERGED, .0382, .3);
        assertFalse(Rdr097Phase0Report.step6(root).contains("step 5 found the tail seeded"), "step 5 at 0.0382: step 6 runs");
    }

    @Test
    void step6AfterAnEdgeSeededStep5HasOnlyTheOneSentenceVerdictEvenWithAll16LeverRecordsOnDisk(@TempDir Path root) {
        putAll16(root, true, true, true, true, true, true, true, true);
        put(root, "p0-step5-v21-0-reflect", "FIG4", Outcome.CONVERGED, .01, .3);
        var s = Rdr097Phase0Report.step6(root);
        assertEquals("VERDICT: step 5 found the tail seeded by the grid's edges: step 6 and Phase 2 steps 7 and 8 do not run.", verdict(s), s);
        assertFalse(s.contains("goes to Phase 2 step 7"), s);
        assertFalse(s.contains("uninformative about H_V1") || s.contains("no setting stops") || s.contains("not decided until"), s);
        assertFalse(s.contains("No outcome is recorded from this step alone"), s);
        // step 5 at the bar (V1's own): the verdict block is back
        put(root, "p0-step5-v21-0-reflect", "FIG4", Outcome.CONVERGED, .02, .3);
        assertTrue(Rdr097Phase0Report.step6(root).contains("goes to Phase 2 step 7: V1 T+ scale 1.25, H_V1 scale 0.9"));
    }
}
