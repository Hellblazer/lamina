// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr097Runner.Done;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 0's run configuration: each step's settings, stimuli, starts, specs and run counts as the beads declare them, the
 * step-4 perturbation's footprint, the step-3 samples and series, and every step run end to end with its caps cut to
 * t = 2 into a temp root (no real run, nothing under docs/laminart/rdr-097).
 */
class Rdr097Phase0Test {

    static final Spec SHORT = Spec.RDR096.withCaps(2, 2);

    private static LaminartEquations build(Rdr097Runner.Setting s, String stim) {
        var st = Rdr096Step0.stim(stim);
        return s.circuit().build(st, Rdr097Phase0.PEAK);
    }

    // ---------------------------------------------------------------- the declared configuration

    @Test
    void theDirectoriesAreTheLedgers() throws java.io.IOException {
        assertEquals("p0-step0-printed", Rdr097Phase0.step0Setting().label());
        assertEquals("p0-step1-v21-0", Rdr097Phase0.step1Setting().label());
        assertEquals("p0-step2-pad12", Rdr097Phase0.step2Setting().label());
        assertEquals("p0-step3-timecourse", Rdr097Phase0.step3Setting().label());
        assertEquals("p0-step4-unperturbed", Rdr097Phase0.step4ControlSetting().label());
        assertEquals("p0-step4-perturbed", Rdr097Phase0.step4PerturbedSetting().label());
        assertEquals(.02, Rdr097Phase0.PEAK, 0, "the printed peak of Figs 4 and 5");
        assertEquals("p0-step5-v21-0-reflect", Rdr097Phase0.step5Setting().label());
        assertEquals(List.of("p0-step6-v1tplus-1.25", "p0-step6-v1tplus-1.5", "p0-step6-v1tplus-2.0", "p0-step6-hv1-0.9", "p0-step6-hv1-0.8",
                             "p0-step6-hv1-0.7", "p0-step6-hv1-0.6", "p0-step6-hv1-0.5"),
                     Rdr097Phase0.step6Settings().stream().map(Rdr097Phase0.Step6Setting::label).toList());
        assertEquals("p0-step6-peak", Rdr097Phase0.step6PeakSetting().label());
        assertEquals(List.of(.05, .1, .2), Rdr097Phase0.STEP6_PEAKS);

        // the ledger's Phase 0 directory table has exactly these directories, in this order, each with its circuit in words and its runs
        var want = new java.util.ArrayList<>(List.of(Rdr097Phase0.step0Setting().label(), Rdr097Phase0.step1Setting().label(), Rdr097Phase0.step2Setting().label(),
                                                     Rdr097Phase0.step3Setting().label(), Rdr097Phase0.step4ControlSetting().label(),
                                                     Rdr097Phase0.step4PerturbedSetting().label(), Rdr097Phase0.step5Setting().label()));
        for (var st : Rdr097Phase0.step6Settings()) want.add(st.label());
        want.add(Rdr097Phase0.step6PeakSetting().label());
        var rows = ledgerPhase0Rows();
        assertEquals(want, rows.stream().map(r -> r[1]).toList(), "the ledger's Phase 0 directories");
        for (var r : rows) {
            assertTrue(r[0].length() > 3 && r[2].length() > 3, "a row names its circuit and its runs: " + String.join(" | ", r));
            assertTrue(r[0].matches("[0-6], .*"), "a row starts with its step number: " + r[0]);
        }
        var byDir = new java.util.HashMap<String, String[]>();
        for (var r : rows) byDir.put(r[1], r);
        assertTrue(byDir.get("p0-step5-v21-0-reflect")[0].contains("V21 = 0") && byDir.get("p0-step5-v21-0-reflect")[0].contains("reflecting"));
        assertTrue(byDir.get("p0-step5-v21-0-reflect")[2].startsWith("1:"));
        for (var st : Rdr097Phase0.step6Settings()) {
            var r = byDir.get(st.label());
            assertTrue(r[0].contains("V21 = 0") && r[0].contains(st.lever() == Rdr097Phase0.Lever.V1_TPLUS ? "V1 T+ scale " + st.scale() : "H_V1 scale " + st.scale()), r[0]);
            assertTrue(r[2].startsWith("2: Figs 4 and 5, rest"), r[2]);
        }
        var peakRow = byDir.get("p0-step6-peak");
        assertTrue(peakRow[0].contains("peak 0.05, 0.1 and 0.2") && peakRow[0].contains("printed V1"), peakRow[0]);
        assertTrue(peakRow[2].startsWith("3: Fig 4, rest"), peakRow[2]);
    }

    /** The rows of the ledger's Phase 0 directory table: {step text, directory, runs}, from the first table after "Phase 0, one directory per step". */
    private static List<String[]> ledgerPhase0Rows() throws java.io.IOException {
        var lines = Files.readAllLines(Path.of("docs", "laminart", "rdr-097", "ledger.md"));
        int i = 0;
        while (i < lines.size() && !lines.get(i).startsWith("Phase 0, one directory per step")) i++;
        assertTrue(i < lines.size(), "the ledger has its Phase 0 directory table");
        while (i < lines.size() && !lines.get(i).startsWith("|")) i++;
        var rows = new java.util.ArrayList<String[]>();
        for (; i < lines.size() && lines.get(i).startsWith("|"); i++) {
            var cells = lines.get(i).substring(1, lines.get(i).length() - 1).split("\\|");
            if (cells.length != 3) throw new AssertionError("not a three-column row: " + lines.get(i));
            for (int k = 0; k < 3; k++) cells[k] = cells[k].trim();
            if (cells[0].equals("Step") || cells[0].startsWith("---")) continue;
            if (!cells[1].startsWith("`") || !cells[1].endsWith("`")) throw new AssertionError("the directory is in backticks: " + lines.get(i));
            cells[1] = cells[1].substring(1, cells[1].length() - 1);
            rows.add(cells);
        }
        return rows;
    }

    @Test
    void everyStepIsTheDeclaredCircuit() {
        for (String stim : List.of("FIG4", "FIG5")) {
            var s0 = build(Rdr097Phase0.step0Setting(), stim);
            assertEquals(LaminartEquations.Params.PRINTED, s0.params, "step 0 is the printed model");
            assertEquals(LaminartEquations.Options.OFF, s0.options);
            assertEquals(51, s0.cols);
            var s1 = build(Rdr097Phase0.step1Setting(), stim);
            assertEquals(0, s1.params.v21(), 0, "V21 = 0");
            assertEquals(LaminartEquations.Params.PRINTED.withV21(0), s1.params, "nothing else changed");
            assertTrue(s1.withV2, "V2 stays coupled: S2 is read under V21 = 0");
            assertEquals(LaminartEquations.Options.OFF, s1.options);
        }
        var s2 = build(Rdr097Phase0.step2Setting(), "FIG4");
        assertEquals(51 + 24, s2.cols, "12 empty columns beyond each edge");
        assertEquals(12, s2.rows, "rows are not padded");
        assertEquals(LaminartEquations.Params.PRINTED, s2.params);
        var s3 = build(Rdr097Phase0.step3Setting(), "FIG4");
        assertEquals(LaminartEquations.Params.PRINTED, s3.params);
        assertEquals(51, s3.cols);
        for (var s : List.of(Rdr097Phase0.step4ControlSetting(), Rdr097Phase0.step4PerturbedSetting())) {
            var eq = build(s, "FIG4");
            assertEquals(LaminartEquations.Params.PRINTED, eq.params, s.label());
            assertEquals(LaminartEquations.Options.OFF.withSymmetrisedW(true), eq.options, s.label());
            assertEquals(51, eq.cols);
        }
    }

    @Test
    void step5IsFig4WithV21ZeroAndTheReflectingBoundaryOnTheUnpaddedGridAndNothingElse() {
        var eq = build(Rdr097Phase0.step5Setting(), "FIG4");
        assertEquals(LaminartEquations.Params.PRINTED.withV21(0), eq.params, "V21 = 0 and nothing else changed");
        assertEquals(LaminartEquations.Options.OFF.withReflect(true), eq.options, "the reflecting boundary alone");
        assertTrue(eq.options.reflect());
        assertEquals(1, eq.options.tPlusV1Scale(), 0);
        assertEquals(1, eq.options.hV1Scale(), 0);
        assertEquals(51, eq.cols, "the unpadded grid");
        assertEquals(12, eq.rows);
        assertTrue(eq.withV2, "V2 stays coupled, as in step 1");
        assertTrue(Rdr097Phase0.step5Setting().fingerprint().contains("reflect=true"));
        assertFalse(Rdr097Phase0.step5Setting().fingerprint().contains("tPlusV1Scale"), "the V1 switches are named only when set");
    }

    @Test
    void everyStep6SettingIsV21ZeroPlusTheOneLeverAndNothingElse() {
        var all = Rdr097Phase0.step6Settings();
        assertEquals(8, all.size());
        for (var s : all) {
            for (String stim : List.of("FIG4", "FIG5")) {
                var eq = build(Rdr097Phase0.step6Setting(s), stim);
                String what = s.label() + " " + stim;
                assertEquals(LaminartEquations.Params.PRINTED.withV21(0), eq.params, what);
                assertEquals(51, eq.cols, what);
                assertEquals(12, eq.rows, what);
                assertTrue(eq.withV2, what);
                assertFalse(eq.options.reflect(), what + ": the boundary is the printed one");
                assertFalse(eq.options.symmetrisedW(), what);
                assertEquals(1, eq.options.hV2Scale(), 0, what);
                switch (s.lever()) {
                    case V1_TPLUS -> {
                        assertEquals(s.scale(), eq.options.tPlusV1Scale(), 0, what);
                        assertEquals(1, eq.options.hV1Scale(), 0, what + ": each lever alone");
                    }
                    case H_V1 -> {
                        assertEquals(s.scale(), eq.options.hV1Scale(), 0, what);
                        assertEquals(1, eq.options.tPlusV1Scale(), 0, what + ": each lever alone");
                    }
                }
            }
        }
        // the three peak runs are printed V1: both V1 switches at 1 (the three-switch fingerprint)
        var peak = build(Rdr097Phase0.step6PeakSetting(), "FIG4");
        assertEquals(LaminartEquations.Params.PRINTED.withV21(0), peak.params);
        assertEquals(LaminartEquations.Options.OFF, peak.options);
        assertEquals(51, peak.cols);
        assertEquals("params=" + LaminartEquations.Params.PRINTED.withV21(0) + " options=Options[hV2Scale=1.0, reflect=false, symmetrisedW=false] colPad=0",
                     Rdr097Phase0.step6PeakSetting().fingerprint(), "the default Options text is unchanged");
    }

    @Test
    void theSpecsAreTheDeclaredOnes() {
        var s3 = Rdr097Phase0.STEP3_SPEC;
        assertEquals(Spec.RDR096.dt(), s3.dt(), 0);
        assertEquals(10, s3.sampleEveryT(), 0);
        assertEquals(10_000, s3.sampleMaxT(), 0);
        assertEquals(10_000, s3.capT(), 0);
        assertEquals(40_000, s3.rerunCapT(), 0);
        assertTrue(s3.stiffnessCheck());
        assertEquals(40_000, Rdr097Phase0.STEP4_READ_T, 0);
        assertEquals(List.of(Start.START1, Start.START2, Start.START3), Rdr097Phase0.PROBE_STARTS);
    }

    @Test
    void theControlHasNoPerturbationAndThePerturbedRunHasExactlyTheRow5Footprint() {
        var control = build(Rdr097Phase0.step4ControlSetting(), "FIG4");
        var pert = build(Rdr097Phase0.step4PerturbedSetting(), "FIG4");
        for (double v : control.v2.z) assertEquals(0, v, 0, "the control's V2 z is 0 at rest");
        int n = pert.rows * pert.cols, touched = 0;
        for (int i = 0; i < pert.v2.z.length; i++) {
            if (pert.v2.z[i] == 0) continue;
            touched++;
            int k = i / n, r = (i % n) / pert.cols, c = i % pert.cols;
            assertEquals(1, k, "horizontal plane");
            assertEquals(5, r, "grid row 5");
            assertTrue(c >= 5 && c <= 42, "cells 6 to 43 are columns 5 to 42: " + c);
            assertEquals(1e-6, pert.v2.z[i], 0);
        }
        assertEquals(38, touched);
        assertArrayEquals(control.v1.z, pert.v1.z, "V1 is not touched");
        // the two circuits differ only by the perturbation: the fingerprints say so and differ
        assertTrue(Rdr097Phase0.step4PerturbedSetting().fingerprint().startsWith(Rdr097Phase0.step4ControlSetting().fingerprint()));
        assertFalse(Rdr097Phase0.step4PerturbedSetting().fingerprint().equals(Rdr097Phase0.step4ControlSetting().fingerprint()));
    }

    @Test
    void theFootprintCheckRefusesAnythingButRow5Cells6To43OfPlane1() {
        int rows = 12, cols = 51, n = rows * cols;
        double[] before = new double[2 * n];
        double[] ok = before.clone();
        for (int c = 5; c <= 42; c++) ok[n + 5 * cols + c] = 1e-6;
        Rdr097Phase0.checkFootprint(before, ok, rows, cols, 0);
        var row6 = ok.clone();
        row6[n + 6 * cols + 10] = 1e-6;
        assertThrows(IllegalStateException.class, () -> Rdr097Phase0.checkFootprint(before, row6, rows, cols, 0));
        var plane0 = ok.clone();
        plane0[5 * cols + 10] = 1e-6;
        assertThrows(IllegalStateException.class, () -> Rdr097Phase0.checkFootprint(before, plane0, rows, cols, 0));
        var outside = ok.clone();
        outside[n + 5 * cols + 4] = 1e-6;
        assertThrows(IllegalStateException.class, () -> Rdr097Phase0.checkFootprint(before, outside, rows, cols, 0), "cell 5 is not perturbed");
        var short37 = ok.clone();
        short37[n + 5 * cols + 20] = 0;
        assertThrows(IllegalStateException.class, () -> Rdr097Phase0.checkFootprint(before, short37, rows, cols, 0), "37 entries");
        var wrong = ok.clone();
        wrong[n + 5 * cols + 20] = 2e-6;
        assertThrows(IllegalStateException.class, () -> Rdr097Phase0.checkFootprint(before, wrong, rows, cols, 0), "not by 1e-6");
        assertThrows(IllegalStateException.class, () -> Rdr097Phase0.checkFootprint(before, before, rows, cols, 0), "nothing touched");
    }

    // ---------------------------------------------------------------- the committed starts

    @Test
    void theRegeneratedStartsOfFigs4And5AreTheCommittedOnes() {
        Rdr097Phase0.preflight(Rdr096BistabilityProbe.ROOT);
    }

    @Test
    void thePreflightRefusesAStartThatIsNotTheCommittedOne(@TempDir Path probes) throws java.io.IOException {
        // a copy of the committed records with FIG5 start 1's seed changed
        var src = Rdr096BistabilityProbe.ROOT.resolve("CENTRE");
        var dst = Files.createDirectories(probes.resolve("CENTRE"));
        try (var files = Files.list(src)) {
            for (Path f : files.filter(p -> p.getFileName().toString().endsWith("-run.txt")).toList()) Files.copy(f, dst.resolve(f.getFileName()));
        }
        var bad = dst.resolve("FIG5.start1.fp64-run.txt");
        Files.writeString(bad, Files.readString(bad).replace("seed=2157783473332", "seed=2157783473333"));
        var e = assertThrows(IllegalStateException.class, () -> Rdr097Phase0.preflight(probes));
        assertTrue(e.getMessage().contains("FIG5 start 1") && e.getMessage().contains("seed"), e.getMessage());
    }

    // ---------------------------------------------------------------- step 3's samples

    @Test
    void aSampleIsS1AndTheLargestRatesOverTheLineWithRows5And6SeparateFromEveryRow() {
        var eq = build(Rdr097Phase0.step3Setting(), "FIG4");
        for (int i = 0; i < 30; i++) eq.step(.1);
        double[] s = Rdr097Phase0.sample(eq);
        assertEquals(Rdr097Measures.spread(Rdr097Measures.readout(eq.v1.z, eq.rows, eq.cols, LaminartStimuli.FIG4)), s[0], 0);
        double[] rate = eq.cellDxDt();
        double r56 = 0, all = 0;
        for (int r = 0; r < eq.rows; r++) {
            for (int c = 0; c < eq.cols; c++) {
                double v = rate[r * eq.cols + c];
                if (c >= 5 && c <= 42) {
                    all = Math.max(all, v);
                    if (r == 5 || r == 6) r56 = Math.max(r56, v);
                }
            }
        }
        assertEquals(r56, s[1], 0);
        assertEquals(all, s[2], 0);
        assertTrue(s[1] <= s[2]);
        assertTrue(s[2] > 0, "the copy is moving 3 time units after rest");
    }

    @Test
    void aTimeSeriesIsWrittenAndReadBackExactly() {
        var r = new LaminartRun.Result(Outcome.CONVERGED, null, 10, .1, 1, false, 0, 20, 2, List.of(1.0, 2.0), List.of(new double[] {.1, 1e-3, .5}, new double[] {.2, 1e-9, .25}), null);
        var t = Rdr097Phase0.parseTimecourse(Rdr097Phase0.timecourseText(r));
        assertArrayEquals(new double[] {1, 2}, t.t(), 0);
        assertArrayEquals(new double[] {.1, .2}, t.s1(), 0);
        assertArrayEquals(new double[] {1e-3, 1e-9}, t.rows56(), 0);
        assertArrayEquals(new double[] {.5, .25}, t.allRows(), 0);
        assertThrows(IllegalArgumentException.class, () -> Rdr097Phase0.parseTimecourse("1 2 3\n"));
    }

    // ---------------------------------------------------------------- the steps end to end, caps cut to t = 2

    private static void assertRecords(Path root, String dir, int n) throws java.io.IOException {
        try (var files = Files.list(root.resolve(dir))) {
            assertEquals(n, files.filter(p -> p.getFileName().toString().endsWith(".fp64-run.txt")).count(), dir);
        }
    }

    @Test
    void step0IsSixRunsFigs4And5FromProbeStarts1To3(@TempDir Path root) throws java.io.IOException {
        List<Done> d = Rdr097Phase0.step0(root, SHORT, 2);
        assertEquals(6, d.size());
        assertRecords(root, "p0-step0-printed", 6);
        for (Done x : d) {
            assertTrue(x.record().start().probe());
            assertTrue(List.of("FIG4", "FIG5").contains(x.record().stim()));
            assertEquals(.02, x.record().peak(), 0);
            assertNotNullSeed(x);
        }
        assertEquals(3, d.stream().filter(x -> x.record().stim().equals("FIG4")).count());
        // a second call has nothing to run
        assertTrue(Rdr097Phase0.step0(root, SHORT, 2).stream().allMatch(Done::skipped));
        // the records are the ones the baseline combines with the import
        var comb = Rdr097Baseline.combined(Rdr097Baseline.imported(), root, "p0-step0-printed");
        assertEquals("p0-step0-printed", comb.get("FIG5", Start.START3, .02).setting());
    }

    private static void assertNotNullSeed(Done x) {
        assertTrue(x.record().seed() != 0 && x.record().sources() != null, "a probe start records its seed and sources");
    }

    @Test
    void step1IsTwoRunsFigs4And5FromRest(@TempDir Path root) throws java.io.IOException {
        var d = Rdr097Phase0.step1(root, SHORT, 2);
        assertEquals(2, d.size());
        assertRecords(root, "p0-step1-v21-0", 2);
        assertEquals(List.of("FIG4", "FIG5"), d.stream().map(x -> x.record().stim()).toList());
        assertTrue(d.stream().allMatch(x -> x.record().start() == Start.REST));
        assertTrue(d.get(0).record().circuit().contains("v21=0.0"), d.get(0).record().circuit());
    }

    @Test
    void step2IsOneRunFig4PaddedBy12ColumnsFromRestReadAtCells1To51(@TempDir Path root) throws java.io.IOException {
        var d = Rdr097Phase0.step2(root, SHORT, 1);
        assertEquals(1, d.size());
        assertRecords(root, "p0-step2-pad12", 1);
        var r = d.get(0).record();
        assertEquals("FIG4", r.stim());
        assertEquals(51, r.cells().v1().length, "the readout is cells 1 to 51 whatever the pad");
        assertEquals(51, r.cells().v2Row5().length);
        assertTrue(r.circuit().endsWith("lattice=12x75"), r.circuit());
    }

    @Test
    void step3IsOneRunWithItsSampledSeriesBesideTheRecord(@TempDir Path root) throws java.io.IOException {
        var spec = SHORT.withSampling(.5, 2);
        var d = Rdr097Phase0.step3(root, spec);
        assertEquals(1, d.size());
        assertRecords(root, "p0-step3-timecourse", 1);
        var t = Rdr097Phase0.readTimecourse(root);
        assertArrayEquals(new double[] {.5, 1, 1.5, 2}, t.t(), 1e-6, "samples every .5 up to 2 (dt is the float 0.1)");
        assertEquals(4, t.s1().length);
        for (int i = 0; i < 4; i++) assertTrue(t.rows56()[i] <= t.allRows()[i] && t.allRows()[i] > 0);
        assertTrue(Files.exists(Rdr097Record.record(root, "p0-step3-timecourse", "FIG4", .02, Start.REST)));
        assertTrue(Rdr097Phase0.timecourse(root).getFileName().toString().equals("FIG4.p0.02.rest.timecourse.txt"));
        assertTrue(Rdr097Phase0.step3(root, spec).get(0).skipped(), "a finished run is not made again");
    }

    @Test
    void step4IsTwoFixedTimeRunsOneDirectoryEach(@TempDir Path root) throws java.io.IOException {
        var d = Rdr097Phase0.step4(root, Spec.RDR096, 2, 2);
        assertEquals(2, d.size());
        assertRecords(root, "p0-step4-unperturbed", 1);
        assertRecords(root, "p0-step4-perturbed", 1);
        assertEquals("p0-step4-unperturbed", d.get(0).record().setting(), "the control first");
        assertEquals("p0-step4-perturbed", d.get(1).record().setting());
        for (Done x : d) {
            assertTrue(Rdr097Phase0.endedAtReadTime(x, 2));
            assertFalse(Rdr097Phase0.endedAtReadTime(x, Rdr097Phase0.STEP4_READ_T), "a record that ended at t = 2 is not a read at t = 40000");
            assertEquals(Outcome.READ_AT_T, x.record().outcome());
            assertEquals(2, x.record().t(), 1e-6);
            assertEquals("FIG4", x.record().stim());
            assertTrue(x.record().circuit().contains("symmetrisedW=true"), x.record().circuit());
        }
        // the perturbation is in the run: V2 row 5 differs from the control's, the control's rows are equal at t = 2
        var c = d.get(0).record().cells();
        var p = d.get(1).record().cells();
        assertEquals(0, Rdr097Measures.asymmetry(c.v2Row5(), c.v2Row6(), Rdr097Measures.FIG4_LINE), 1e-3);
        assertFalse(java.util.Arrays.equals(c.v2Row5(), p.v2Row5()), "the perturbed run's row 5 is not the control's");
        assertTrue(Rdr097Phase0.step4(root, Spec.RDR096, 2, 2).stream().allMatch(Done::skipped));
    }

    @Test
    void step5IsOneRunFig4FromRestUnderTheReflectingBoundary(@TempDir Path root) throws java.io.IOException {
        var d = Rdr097Phase0.step5(root, SHORT, 1);
        assertEquals(1, d.size());
        assertRecords(root, "p0-step5-v21-0-reflect", 1);
        var r = d.get(0).record();
        assertEquals("FIG4", r.stim());
        assertEquals(Start.REST, r.start());
        assertEquals(.02, r.peak(), 0);
        assertEquals(51, r.cells().v1().length);
        assertTrue(r.circuit().contains("v21=0.0") && r.circuit().contains("reflect=true") && r.circuit().endsWith("lattice=12x51"), r.circuit());
        assertTrue(Rdr097Phase0.step5(root, SHORT, 1).get(0).skipped(), "a finished run is not made again");
    }

    @Test
    void step6IsSixteenLeverRunsOnBothFiguresAndThreeFig4PeakRunsAllFromRest(@TempDir Path root) throws java.io.IOException {
        var d = Rdr097Phase0.step6(root, SHORT, 4);
        assertEquals(19, d.size());
        for (var s : Rdr097Phase0.step6Settings()) {
            assertRecords(root, s.label(), 2);
            for (String stim : List.of("FIG4", "FIG5")) {
                var r = Rdr097Record.find(root, s.label(), stim, .02, Start.REST);
                assertTrue(r != null, s.label() + " " + stim);
                String lever = s.lever() == Rdr097Phase0.Lever.V1_TPLUS ? "tPlusV1Scale=" + s.scale() + ", hV1Scale=1.0" : "tPlusV1Scale=1.0, hV1Scale=" + s.scale();
                assertTrue(r.circuit().contains("v21=0.0") && r.circuit().contains(lever), r.circuit());
            }
        }
        assertRecords(root, "p0-step6-peak", 3);
        for (double peak : List.of(.05, .1, .2)) {
            var r = Rdr097Record.find(root, "p0-step6-peak", "FIG4", peak, Start.REST);
            assertTrue(r != null, "peak " + peak);
            assertEquals(peak, r.peak(), 0);
            assertTrue(r.circuit().contains("v21=0.0") && !r.circuit().contains("tPlusV1Scale"), r.circuit());
            assertTrue(Rdr097Record.find(root, "p0-step6-peak", "FIG5", peak, Start.REST) == null, "the peak runs are Fig 4 only");
        }
        assertEquals(16, d.stream().filter(x -> x.record().peak() == .02).count());
        assertEquals(3, d.stream().filter(x -> x.record().peak() != .02).count());
        assertTrue(d.stream().allMatch(x -> x.record().start() == Start.REST && !x.skipped()));
        // the three peak runs are exempt from the modulation check: no blank-stimulus run is made anywhere, and nothing else is under the root
        try (var dirs = Files.list(root)) {
            assertEquals(9, dirs.count(), "eight lever directories and the peak directory");
        }
        try (var all = Files.walk(root)) {
            assertEquals(0, all.filter(p -> p.getFileName().toString().startsWith("BLANK")).count());
        }
        assertTrue(Rdr097Phase0.step6(root, SHORT, 4).stream().allMatch(Done::skipped), "a finished step is not made again");
    }
}
