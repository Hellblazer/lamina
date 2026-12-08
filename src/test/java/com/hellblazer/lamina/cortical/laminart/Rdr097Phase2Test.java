// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0.Lever;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0.Step6Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.P5;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase2.P2Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr097Runner.Done;
import com.hellblazer.lamina.cortical.laminart.Rdr097Runner.Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 2's run configuration (steps 1 to 5 and 7): the twelve settings with their labels, each the printed circuit plus the one
 * lever it names (its fingerprint and the circuit it builds say so), the sixteen runs of a setting with their peaks, the two gates
 * (step 5 unless step 4 found P5, step 7 as step 6's records send it), and whole settings run end to end with the caps cut to
 * t = 2 into a temp root. No real run. Each check that guards a lever is also run on a deliberately broken subject, so that it is
 * seen to fail.
 */
class Rdr097Phase2Test {

    static final Spec SHORT = Spec.RDR096.withCaps(2, 2);

    static final String PRINTED_FP = Setting.of("x", Params.PRINTED, Options.OFF, 0).fingerprint();

    static final List<String> LABELS = List.of("p2-tplus-0.7", "p2-tplus-0.8", "p2-tplus-0.9", "p2-tplus-1.0",
                                               "p2-hv2-0.9", "p2-hv2-0.8", "p2-hv2-0.7", "p2-reflect", "p2-v12y-2",
                                               "p2-symw", "p2-v1tplus-1.25", "p2-hv1-0.7");

    /** The printed fingerprint's text of the lever's field, and what it reads in the setting: the only place the fingerprints differ. */
    record Lever1(String from, String to) {}

    static final Map<String, Lever1> LEVERS = Map.ofEntries(
        Map.entry("p2-tplus-0.7", new Lever1("tPlusV2Scale=0.625", "tPlusV2Scale=0.7")),
        Map.entry("p2-tplus-0.8", new Lever1("tPlusV2Scale=0.625", "tPlusV2Scale=0.8")),
        Map.entry("p2-tplus-0.9", new Lever1("tPlusV2Scale=0.625", "tPlusV2Scale=0.9")),
        Map.entry("p2-tplus-1.0", new Lever1("tPlusV2Scale=0.625", "tPlusV2Scale=1.0")),
        Map.entry("p2-hv2-0.9", new Lever1("Options[hV2Scale=1.0,", "Options[hV2Scale=0.9,")),
        Map.entry("p2-hv2-0.8", new Lever1("Options[hV2Scale=1.0,", "Options[hV2Scale=0.8,")),
        Map.entry("p2-hv2-0.7", new Lever1("Options[hV2Scale=1.0,", "Options[hV2Scale=0.7,")),
        Map.entry("p2-reflect", new Lever1("reflect=false", "reflect=true")),
        Map.entry("p2-v12y-2", new Lever1("v12Y=5.0", "v12Y=2.0")),
        Map.entry("p2-symw", new Lever1("symmetrisedW=false]", "symmetrisedW=true]")),
        Map.entry("p2-v1tplus-1.25", new Lever1("symmetrisedW=false]", "symmetrisedW=false, tPlusV1Scale=1.25, hV1Scale=1.0]")),
        Map.entry("p2-hv1-0.7", new Lever1("symmetrisedW=false]", "symmetrisedW=false, tPlusV1Scale=1.0, hV1Scale=0.7]")));

    /** The circuit each setting must build: written out field by field, V21 = 1, every other parameter printed. */
    static final Map<String, Object[]> CIRCUITS = Map.ofEntries(
        Map.entry("p2-tplus-0.7", new Object[] {new Params(.7, 1, 5, Params.PRINTED.lambda(), 0), new Options(1, false, false)}),
        Map.entry("p2-tplus-0.8", new Object[] {new Params(.8, 1, 5, Params.PRINTED.lambda(), 0), new Options(1, false, false)}),
        Map.entry("p2-tplus-0.9", new Object[] {new Params(.9, 1, 5, Params.PRINTED.lambda(), 0), new Options(1, false, false)}),
        Map.entry("p2-tplus-1.0", new Object[] {new Params(1.0, 1, 5, Params.PRINTED.lambda(), 0), new Options(1, false, false)}),
        Map.entry("p2-hv2-0.9", new Object[] {Params.PRINTED, new Options(.9, false, false)}),
        Map.entry("p2-hv2-0.8", new Object[] {Params.PRINTED, new Options(.8, false, false)}),
        Map.entry("p2-hv2-0.7", new Object[] {Params.PRINTED, new Options(.7, false, false)}),
        Map.entry("p2-reflect", new Object[] {Params.PRINTED, new Options(1, true, false)}),
        Map.entry("p2-v12y-2", new Object[] {new Params(.625, 1, 2, Params.PRINTED.lambda(), 0), new Options(1, false, false)}),
        Map.entry("p2-symw", new Object[] {Params.PRINTED, new Options(1, false, true)}),
        Map.entry("p2-v1tplus-1.25", new Object[] {Params.PRINTED, new Options(1, false, false, 1.25, 1)}),
        Map.entry("p2-hv1-0.7", new Object[] {Params.PRINTED, new Options(1, false, false, 1, .7)}));

    static P2Setting byLabel(String label) {
        return Rdr097Phase2.all().stream().filter(s -> s.label().equals(label)).findFirst().orElseThrow();
    }

    /** What is wrong with a setting's fingerprint: it must be the printed one with the setting's one lever written in. Empty when nothing is. */
    static List<String> fingerprintDefects(Setting s, Lever1 lever) {
        var d = new ArrayList<String>();
        String fp = s.fingerprint();
        if (!PRINTED_FP.contains(lever.from()) || lever.from().equals(lever.to())) d.add("the lever does not change the printed text");
        String want = PRINTED_FP.replace(lever.from(), lever.to());
        if (!fp.equals(want)) d.add("fingerprint " + fp + " is not the printed one with " + lever.from() + " read " + lever.to() + ": " + want);
        if (!fp.contains(lever.to())) d.add("the fingerprint does not name its lever " + lever.to());
        return d;
    }

    // ---------------------------------------------------------------- the declared configuration

    @Test
    void thereAreTwelveSettingsWithTheLabelsOfTheBrief() {
        assertEquals(LABELS, Rdr097Phase2.all().stream().map(P2Setting::label).toList());
        assertEquals(12, new HashSet<>(LABELS).size(), "labels are unique");
        for (var l : LABELS) assertTrue(Rdr097Record.LABEL.matcher(l).matches(), l);
        assertEquals(List.of(1, 2, 3, 4, 5, 7), Rdr097Phase2.STEPS);
        assertEquals(List.of(4, 3, 1, 1, 1, 2), Rdr097Phase2.STEPS.stream().map(n -> Rdr097Phase2.settings(n).size()).toList());
        for (int step : Rdr097Phase2.STEPS) for (var s : Rdr097Phase2.settings(step)) assertEquals(step, s.step(), s.label());
        // no label is one of Phase 0's directories, so no Phase 2 record can be read as a Phase 0 one
        var phase0 = new ArrayList<>(List.of(Rdr097Phase0.STEP0, Rdr097Phase0.STEP1, Rdr097Phase0.STEP2, Rdr097Phase0.STEP3, Rdr097Phase0.STEP4_CONTROL,
                                             Rdr097Phase0.STEP4_PERTURBED, Rdr097Phase0.STEP5, Rdr097Phase0.STEP6_PEAK));
        for (var st : Rdr097Phase0.step6Settings()) phase0.add(st.label());
        for (var l : LABELS) assertFalse(phase0.contains(l), l);
        // steps 6 and 8 are not configured here: asking for them is an error, not an empty step
        for (int bad : new int[] {0, 6, 8}) {
            try {
                Rdr097Phase2.settings(bad);
                throw new AssertionError("step " + bad + " has settings");
            } catch (IllegalArgumentException expected) {
                assertTrue(expected.getMessage().contains("step " + bad));
            }
        }
    }

    @Test
    void everyFingerprintNamesItsLeverAndDiffersFromThePrintedOneOnlyThere() {
        assertEquals("params=" + Params.PRINTED + " options=" + Options.OFF + " colPad=0", PRINTED_FP);
        assertEquals(LABELS.size(), LEVERS.size());
        for (var s : Rdr097Phase2.all()) {
            var lever = LEVERS.get(s.label());
            assertEquals(List.of(), fingerprintDefects(s.setting(), lever), s.label());
            assertNotEquals(PRINTED_FP, s.setting().fingerprint(), s.label() + " differs from the printed fingerprint");
            assertTrue(s.setting().fingerprint().contains("v21=1.0") && s.setting().fingerprint().endsWith("colPad=0"), s.label());
        }
        // the twelve fingerprints are pairwise different
        assertEquals(12, new HashSet<>(Rdr097Phase2.all().stream().map(s -> s.setting().fingerprint()).toList()).size());
    }

    @Test
    void theFingerprintCheckFailsOnABrokenSetting() {
        var lever = LEVERS.get("p2-tplus-0.7");
        assertEquals(List.of(), fingerprintDefects(byLabel("p2-tplus-0.7").setting(), lever));
        // the wrong scale, the wrong lever, a second lever changed, the printed circuit under a lever's label: each is reported
        assertFalse(fingerprintDefects(Setting.of("a", Params.PRINTED.withTPlusV2Scale(.75), Options.OFF, 0), lever).isEmpty());
        assertFalse(fingerprintDefects(Setting.of("a", Params.PRINTED.withV21(.7), Options.OFF, 0), lever).isEmpty());
        assertFalse(fingerprintDefects(Setting.of("a", Params.PRINTED.withTPlusV2Scale(.7).withV21(0), Options.OFF, 0), lever).isEmpty());
        assertFalse(fingerprintDefects(Setting.of("a", Params.PRINTED.withTPlusV2Scale(.7), Options.OFF.withReflect(true), 0), lever).isEmpty());
        assertFalse(fingerprintDefects(Setting.of("a", Params.PRINTED.withTPlusV2Scale(.7), Options.OFF, 12), lever).isEmpty());
        assertFalse(fingerprintDefects(Setting.of("a", Params.PRINTED, Options.OFF, 0), lever).isEmpty());
        // the step 7 lever on the wrong V1 factor, and a step 3 lever that is off
        assertFalse(fingerprintDefects(Setting.of("a", Params.PRINTED, Options.OFF.withHV1Scale(.7), 0), LEVERS.get("p2-v1tplus-1.25")).isEmpty());
        assertFalse(fingerprintDefects(Setting.of("a", Params.PRINTED, Options.OFF.withReflect(false), 0), LEVERS.get("p2-reflect")).isEmpty());
        // a lever that is not a change from the printed one is itself a defect
        assertFalse(fingerprintDefects(Setting.of("a", Params.PRINTED, Options.OFF, 0), new Lever1("reflect=false", "reflect=false")).isEmpty());
    }

    @Test
    void everySettingBuildsThePrintedCircuitWithItsOneLeverOnTheUnpaddedGrid() {
        for (var s : Rdr097Phase2.all()) {
            var want = CIRCUITS.get(s.label());
            for (var stim : Rdr097Phase2.STIMS) {
                var eq = s.setting().circuit().build(stim, Rdr097Runner.effectivePeak(stim, Rdr097Phase2.PEAK));
                String what = s.label() + " " + stim.name();
                assertEquals(want[0], eq.params, what);
                assertEquals(want[1], eq.options, what);
                assertEquals(1, eq.params.v21(), 0, what + ": V21 = 1");
                assertTrue(eq.withV2, what);
                assertEquals(12, eq.rows, what);
                assertEquals(51, eq.cols, what + ": the unpadded grid");
                assertEquals(0, eq.params.kernelSeed(), what);
            }
        }
    }

    @Test
    void theStep7ScalesAreTheOnesPhase0Step6Named() {
        assertEquals(List.of(new Step6Setting(Lever.V1_TPLUS, 1.25), new Step6Setting(Lever.H_V1, .7)), Rdr097Phase2.STEP7);
        assertEquals("p2-v1tplus-1.25", Rdr097Phase2.step7Label(Rdr097Phase2.STEP7.get(0)));
        assertEquals("p2-hv1-0.7", Rdr097Phase2.step7Label(Rdr097Phase2.STEP7.get(1)));
        for (var s : Rdr097Phase2.step7Settings()) assertTrue(s.text().contains("V21 = 1"), s.text());
    }

    // ---------------------------------------------------------------- the sixteen runs

    @Test
    void aSettingIsSixteenRunsFigs4And5AttentionOnAndOffFromRestAndStarts1To3() {
        var runs = Rdr097Phase2.runs();
        assertEquals(16, runs.size());
        assertEquals(16, new HashSet<>(runs).size());
        assertEquals(List.of("FIG4", "FIG5", "FIG4_ATT_OFF", "FIG5_ATT_OFF"), Rdr097Phase2.STIMS.stream().map(Rdr096Step0.Stim::name).toList());
        assertEquals(List.of(Start.REST, Start.START1, Start.START2, Start.START3), Rdr097Phase2.STARTS);
        for (var r : runs) {
            boolean on = r.stim().name().equals("FIG4") || r.stim().name().equals("FIG5");
            assertEquals(on ? .02 : 0, r.peak(), 0, r.stim().name() + " " + r.start().id());
            assertEquals(Rdr097Runner.effectivePeak(r.stim(), Rdr097Phase2.PEAK), r.peak(), 0);
        }
        for (var stim : Rdr097Phase2.STIMS) assertEquals(4, runs.stream().filter(r -> r.stim() == stim).count(), stim.name());
        for (var st : Rdr097Phase2.STARTS) assertEquals(4, runs.stream().filter(r -> r.start() == st).count(), st.id());
        // the printed peak is Figs 4 and 5's own, and the attention-off stimuli are peak 0 by definition
        assertEquals(.02, Rdr097Phase2.PEAK, 0);
        assertEquals(0, Rdr097Phase2.FIG4_OFF.attPeak(), 0);
        assertEquals(0, Rdr097Phase2.FIG5_OFF.attPeak(), 0);
        // a different attention peak moves the attention-on stimuli and not the attention-off ones (step 6 will use it)
        for (var r : Rdr097Phase2.runs(.1)) assertEquals(r.stim().attPeak() == 0 ? 0 : .1, r.peak(), 0);
    }

    @Test
    void theRecordPathsAreOnePerRunAndTheCountsOfEachStepAreTheDeclaredOnes(@TempDir Path root) {
        for (var s : Rdr097Phase2.all()) {
            var paths = new HashSet<Path>();
            for (var r : Rdr097Phase2.runs()) paths.add(Rdr097Phase2.record(root, s, r));
            assertEquals(16, paths.size(), s.label());
            assertEquals(0, Rdr097Phase2.onDisk(root, s), "nothing on disk yet");
        }
        assertEquals(List.of(64, 48, 16, 16, 16, 32), Rdr097Phase2.STEPS.stream().map(n -> 16 * Rdr097Phase2.settings(n).size()).toList());
        assertEquals(192, 16 * Rdr097Phase2.all().size());
        // the committed paths are the ones the scorer reads: peak 0.02 for Figs 4 and 5 with attention on, 0.0 for attention off
        var s = byLabel("p2-reflect");
        var on = Rdr097Phase2.runs().get(0);
        var off = Rdr097Phase2.runs().get(8);
        assertEquals("FIG4.p0.02.rest.fp64-run.txt", Rdr097Phase2.record(root, s, on).getFileName().toString());
        assertEquals("FIG4_ATT_OFF.p0.0.rest.fp64-run.txt", Rdr097Phase2.record(root, s, off).getFileName().toString());
    }

    // ---------------------------------------------------------------- the gates

    private static void putStep4(Path root, double controlR2, double perturbedR2, double perturbedRate) {
        Rdr097Phase0ReportTest.rec(Rdr097Phase0.STEP4_CONTROL, "FIG4", Outcome.READ_AT_T, Rdr097Phase0ReportTest.cells(0, 0, controlR2), 1e-9).write(root);
        Rdr097Phase0ReportTest.rec(Rdr097Phase0.STEP4_PERTURBED, "FIG4", Outcome.READ_AT_T, Rdr097Phase0ReportTest.cells(0, 0, perturbedR2), perturbedRate).write(root);
    }

    @Test
    void step5RunsUnlessPhase0Step4FoundP5(@TempDir Path root) {
        assertNull(Rdr097Phase2.step4Verdict(root));
        assertFalse(Rdr097Phase2.step5Runs(root), "step 4 not on disk: nothing says step 5 may run");
        putStep4(root, 0, .5, 1e-9); // the perturbed run splits the rows: P5 holds
        assertEquals(P5.HOLDS, Rdr097Phase2.step4Verdict(root));
        assertFalse(Rdr097Phase2.step5Runs(root), "P5 holds: step 5 does not run");
        putStep4(root, 0, 0, 1e-9); // symmetric and settled: stable
        assertEquals(P5.STABLE, Rdr097Phase2.step4Verdict(root));
        assertTrue(Rdr097Phase2.step5Runs(root));
        putStep4(root, 0, 0, 1e-3); // symmetric but still moving: undecided
        assertEquals(P5.UNDECIDED_MOVING, Rdr097Phase2.step4Verdict(root));
        assertTrue(Rdr097Phase2.step5Runs(root));
        putStep4(root, .5, .5, 1e-9); // the control splits: undecided
        assertEquals(P5.UNDECIDED_CONTROL_SPLITS, Rdr097Phase2.step4Verdict(root));
        assertTrue(Rdr097Phase2.step5Runs(root));
    }

    @Test
    void step5DoesNotRunOnAStep4VerdictTheRdrDoesNotSettle(@TempDir Path root) {
        // the control was not read at t = 40000: P5 is NOT_EVALUABLE, and the RDR gives no rule for it
        Rdr097Phase0ReportTest.rec(Rdr097Phase0.STEP4_CONTROL, "FIG4", Outcome.DIVERGED, Rdr097Phase0ReportTest.cells(0, 0, 0), 1e-9).write(root);
        Rdr097Phase0ReportTest.rec(Rdr097Phase0.STEP4_PERTURBED, "FIG4", Outcome.READ_AT_T, Rdr097Phase0ReportTest.cells(0, 0, 0), 1e-9).write(root);
        assertEquals(P5.NOT_EVALUABLE, Rdr097Phase2.step4Verdict(root));
        assertFalse(Rdr097Phase2.step5Runs(root));
        var why = Rdr097Phase2.step5Refusal(root);
        assertTrue(why.contains("not evaluable") && why.contains("does not settle"), why);
        // the other refusals and the pass have their own text
        assertTrue(Rdr097Phase2.step5Refusal(root.resolve("nothing")).contains("not on disk"));
        putStep4(root, 0, .5, 1e-9);
        assertTrue(Rdr097Phase2.step5Refusal(root).contains("found P5"));
        putStep4(root, 0, 0, 1e-3);
        assertNull(Rdr097Phase2.step5Refusal(root), "undecided: step 5 runs");
        assertTrue(Rdr097Phase2.step5Runs(root));
    }

    @Test
    void step5RunsOnTheCommittedPhase0Step4Records() {
        // the ledger: step 4 left P5 undecided, so step 5 runs
        assertTrue(Rdr097Phase2.step5Runs(Rdr097Runner.ROOT), "Phase 0 step 4 is on disk and did not find P5: " + Rdr097Phase2.step4Verdict(Rdr097Runner.ROOT));
        assertEquals(P5.UNDECIDED_CONTROL_SPLITS, Rdr097Phase2.step4Verdict(Rdr097Runner.ROOT), "the committed verdict is undecided");
    }

    /** Phase 0 step 5 and step 6 records, S1 as given for each lever run (Fig 4, Fig 5); V1's readout flat at S1, all converged. */
    private static void putStep6(Path root, double step5S1, Map<String, double[]> s1ByLabel) {
        Rdr097Phase0ReportTest.put(root, Rdr097Phase0.STEP5, "FIG4", Outcome.CONVERGED, step5S1, 0);
        for (var st : Rdr097Phase0.step6Settings()) {
            var s1 = s1ByLabel.get(st.label());
            Rdr097Phase0ReportTest.put(root, st.label(), "FIG4", Outcome.CONVERGED, s1[0], 0);
            Rdr097Phase0ReportTest.put(root, st.label(), "FIG5", Outcome.CONVERGED, s1[1], 0);
        }
    }

    static Map<String, double[]> ledgerS1() {
        // docs/laminart/rdr-097/ledger.md, Step 6: S1 (Fig 4 / Fig 5)
        return Map.of("p0-step6-v1tplus-1.25", new double[] {.0138, .0087}, "p0-step6-v1tplus-1.5", new double[] {.0012, .0057},
                      "p0-step6-v1tplus-2.0", new double[] {.0006, .0018}, "p0-step6-hv1-0.9", new double[] {.0346, .0116},
                      "p0-step6-hv1-0.8", new double[] {.0311, .0105}, "p0-step6-hv1-0.7", new double[] {.0164, .0093},
                      "p0-step6-hv1-0.6", new double[] {.0142, .0082}, "p0-step6-hv1-0.5", new double[] {.0121, .0069});
    }

    @Test
    void step7IsTheFirstPassingSettingOfEachLeverFromStep6sRecords(@TempDir Path root) {
        putStep6(root, .038, ledgerS1());
        assertEquals(Rdr097Phase2.STEP7, Rdr097Phase2.step7FromDisk(root), "the ledger's S1 values send V1 T+ 1.25 and H_V1 0.7");
        // one run's S1 moved over the bar changes what goes on: H_V1 0.7 fails on Fig 4, so 0.6 is the first to pass
        var moved = new java.util.HashMap<>(ledgerS1());
        moved.put("p0-step6-hv1-0.7", new double[] {.0200, .0093});
        putStep6(root, .038, moved);
        assertEquals(List.of(new Step6Setting(Lever.V1_TPLUS, 1.25), new Step6Setting(Lever.H_V1, .6)), Rdr097Phase2.step7FromDisk(root));
        assertNotEquals(Rdr097Phase2.STEP7, Rdr097Phase2.step7FromDisk(root));
        // step 5 edge-seeded: step 6 does not run, nothing goes to step 7
        putStep6(root, .01, ledgerS1());
        assertEquals(List.of(), Rdr097Phase2.step7FromDisk(root));
    }

    @Test
    void step7FromDiskNeedsStep5AndEveryLeverRun(@TempDir Path root) throws java.io.IOException {
        try {
            Rdr097Phase2.step7FromDisk(root);
            throw new AssertionError("no step 5 record");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("step 5"), expected.getMessage());
        }
        putStep6(root, .038, ledgerS1());
        Files.delete(Rdr097Record.record(root, "p0-step6-hv1-0.5", "FIG5", .02, Start.REST));
        try {
            Rdr097Phase2.step7FromDisk(root);
            throw new AssertionError("a lever run is missing");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("p0-step6-hv1-0.5"), expected.getMessage());
        }
    }

    @Test
    void theStep7ConstantsAreWhatTheCommittedStep6RecordsSend() {
        assertEquals(Rdr097Phase2.STEP7, Rdr097Phase2.step7FromDisk(Rdr097Runner.ROOT),
                     "the committed Phase 0 step 6 records send these two settings (ledger, Step 6 result)");
    }

    // ---------------------------------------------------------------- whole settings, caps cut to t = 2

    @Test
    void aStepRunsSixteenRecordsPerSettingAndAnAttentionOffRunIsPeakZero(@TempDir Path root) throws java.io.IOException {
        var d = Rdr097Phase2.step3(root, SHORT, 4);
        assertEquals(16, d.size());
        try (var files = Files.list(root.resolve("p2-reflect"))) {
            assertEquals(16, files.filter(p -> p.getFileName().toString().endsWith(".fp64-run.txt")).count());
        }
        assertEquals(16, Rdr097Phase2.onDisk(root, byLabel("p2-reflect")));
        // stimulus-major, then start, as runs() lists them
        for (int i = 0; i < 16; i++) {
            var run = Rdr097Phase2.runs().get(i);
            var r = d.get(i).record();
            assertEquals(run.stim().name(), r.stim(), "run " + i);
            assertEquals(run.start(), r.start(), "run " + i);
            assertEquals(run.peak(), r.peak(), 0, "run " + i);
            assertEquals(run.start().probe(), r.sources() != null, "only a probe start has sources: run " + i);
            assertTrue(r.circuit().contains("reflect=true") && r.circuit().endsWith("lattice=12x51"), r.circuit());
            assertEquals(51, r.cells().v1().length);
            assertFalse(d.get(i).skipped());
        }
        assertTrue(Rdr097Phase2.step3(root, SHORT, 4).stream().allMatch(Done::skipped), "a finished step is not made again");
        assertEquals(16, Rdr097Phase2.step3(root, SHORT, 4).size());
        // nothing but the one directory, and no other setting's records
        try (var dirs = Files.list(root)) {
            assertEquals(List.of("p2-reflect"), dirs.map(p -> p.getFileName().toString()).toList());
        }
        // the report reads them: every one of the sixteen is on disk
        assertTrue(Rdr097Phase2Report.setting(root, byLabel("p2-reflect")).contains("16 of 16 runs on disk"));
    }

    @Test
    void eachStepWrapperRunsItsOwnStepsSettings(@TempDir Path root) {
        var wrappers = Map.<Integer, java.util.function.Supplier<List<Done>>>of(
            1, () -> Rdr097Phase2.step1(root, SHORT, 4), 2, () -> Rdr097Phase2.step2(root, SHORT, 4), 3, () -> Rdr097Phase2.step3(root, SHORT, 4),
            4, () -> Rdr097Phase2.step4(root, SHORT, 4), 5, () -> Rdr097Phase2.step5(root, SHORT, 4), 7, () -> Rdr097Phase2.step7(root, SHORT, 4));
        for (int n : Rdr097Phase2.STEPS) {
            var done = wrappers.get(n).get();
            var want = new ArrayList<String>();
            for (var s : Rdr097Phase2.settings(n)) for (int i = 0; i < 16; i++) want.add(s.label());
            assertEquals(want, done.stream().map(d -> d.record().setting()).toList(), "step" + n + "() runs step " + n + "'s settings");
        }
    }

    @Test
    void step7RunsTheTwoV1SettingsEachAloneAsTheirOwnDirectories(@TempDir Path root) {
        var d = Rdr097Phase2.step7(root, SHORT, 4);
        assertEquals(32, d.size());
        for (int i = 0; i < 32; i++) {
            var r = d.get(i).record();
            boolean first = i < 16;
            assertEquals(first ? "p2-v1tplus-1.25" : "p2-hv1-0.7", r.setting());
            String want = first ? "tPlusV1Scale=1.25, hV1Scale=1.0" : "tPlusV1Scale=1.0, hV1Scale=0.7";
            assertTrue(r.circuit().contains(want) && r.circuit().contains("v21=1.0") && r.circuit().contains("hV2Scale=1.0"), r.circuit());
        }
    }
}
