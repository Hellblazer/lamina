// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Stim;
import com.hellblazer.lamina.cortical.laminart.Rdr097Runner.Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The runner on the real Fig 4 and Fig 5 lattices with the caps cut to t = 2 (20 steps), so a run is a few milliseconds:
 * the plumbing is under test, the records' contents are checked against the same run made directly.
 */
class Rdr097RunnerTest {

    static final Spec SHORT = Spec.RDR096.withCaps(2, 2);
    static final Stim FIG4 = Rdr096Step0.stim("FIG4"), FIG5 = Rdr096Step0.stim("FIG5"), FIG4_OFF = Rdr096Step0.stim("FIG4_ATT_OFF"),
        FIG1 = Rdr096Step0.stim("FIG1_LOW_FLANKERS");

    static Setting counting(AtomicInteger builds) {
        var printed = Setting.params("printed", Params.PRINTED);
        return new Setting("printed", (stim, peak) -> {
            builds.incrementAndGet();
            return printed.circuit().build(stim, peak);
        }, printed.fingerprint());
    }

    @Test
    void aRunFromRestWritesItsRecordAndStateAndASecondCallSkipsIt(@TempDir Path root) throws java.io.IOException {
        var builds = new AtomicInteger();
        var setting = counting(builds);
        var d = Rdr097Runner.runOne(setting, FIG4, Start.REST, Double.NaN, root, SHORT);
        assertFalse(d.skipped());
        var r = d.record();
        assertEquals("printed", r.setting());
        assertEquals("FIG4", r.stim());
        assertEquals(Start.REST, r.start());
        assertEquals(LaminartStimuli.FIG4.attPeak, r.peak(), 0, "the stimulus' own peak when none is asked");
        assertEquals(Outcome.NOT_CONVERGED, r.outcome());
        assertEquals(2.0, r.t(), 1e-6, "20 steps of the float dt 0.1");
        assertEquals(0, r.halvings());
        assertEquals(51, r.cells().v1().length);
        assertEquals(51, r.cells().v2Row6().length);
        int built = builds.get();
        assertTrue(Files.exists(Rdr097Record.record(root, "printed", "FIG4", r.peak(), Start.REST)));
        assertTrue(Files.exists(Rdr097Record.state(root, "printed", "FIG4", r.peak(), Start.REST)));
        // the record is the run made directly
        var direct = LaminartRun.run(() -> setting.circuit().build(FIG4, r.peak()), SHORT);
        assertArrayEquals(Rdr097Measures.cells(direct.eq(), LaminartStimuli.FIG4).v1(), r.cells().v1(), 0);
        assertArrayEquals(Rdr097Measures.cells(direct.eq(), LaminartStimuli.FIG4).v2Row5(), r.cells().v2Row5(), 0);
        assertEquals(Rdr097Measures.zMax(direct.eq().v1.z), r.zMaxV1(), 0);
        assertEquals(Rdr097Measures.zMax(direct.eq().v2.z), r.zMaxV2(), 0);
        // the saved state is the run's end state
        var fresh = setting.circuit().build(FIG4, r.peak());
        Rdr097Record.readState(Rdr097Record.state(root, "printed", "FIG4", r.peak(), Start.REST), Rdr097Record.key("printed", "FIG4", r.peak(), Start.REST), fresh);
        double[][] want = Rdr096Step0.stateArrays(direct.eq()), got = Rdr096Step0.stateArrays(fresh);
        for (int i = 0; i < want.length; i++) assertArrayEquals(want[i], got[i], "state array " + i);
        assertEquals(direct.eq().maxDxDt, r.maxDxDt(), 0, "the run's largest rate is the end state's");
        assertTrue(r.circuit().endsWith(" lattice=12x51"), r.circuit());
        // the second call reads the record: it builds the copy to read its lattice and takes no step
        byte[] stateBytes = Files.readAllBytes(Rdr097Record.state(root, "printed", "FIG4", r.peak(), Start.REST));
        int before = builds.get();
        var again = Rdr097Runner.runOne(setting, FIG4, Start.REST, Double.NaN, root, SHORT);
        assertTrue(again.skipped());
        assertEquals(before + 1, builds.get(), "one build for the lattice, no run");
        assertEquals(r.text(), again.record().text());
        assertArrayEquals(stateBytes, Files.readAllBytes(Rdr097Record.state(root, "printed", "FIG4", r.peak(), Start.REST)), "the state is not rewritten");
        assertTrue(built > 0);
    }

    @Test
    void aProbeStartIsRegeneratedAndLoadedAndItsSeedSourcesAndWeightAreRecorded(@TempDir Path root) {
        var setting = Setting.params("printed", Params.PRINTED);
        var summary = Rdr097Starts.summary(Rdr096BistabilityProbe.summary(Rdr096BistabilityProbe.ROOT));
        var rest = Rdr097Runner.runOne(setting, FIG4, Start.REST, Double.NaN, root, SHORT).record();
        for (int k = 1; k <= 3; k++) {
            var r = Rdr097Runner.runOne(setting, FIG4, Start.ofIndex(k), Double.NaN, root, SHORT).record();
            var line = summary.get("FIG4").get(k);
            assertEquals(line.seed(), r.seed(), "start " + k);
            assertEquals(line.sources(), r.sources(), "start " + k);
            assertEquals(line.variantWeight(), r.variantWeight(), 1e-12, "start " + k);
            double far = 0;
            for (int c = 0; c < 51; c++) far = Math.max(far, Math.abs(r.cells().v1()[c] - rest.cells().v1()[c]));
            assertTrue(far > .01, "start " + k + " does not begin where rest does: " + far);
            assertTrue(Rdr097Record.read(Rdr097Record.record(root, "printed", "FIG4", r.peak(), Start.ofIndex(k))).text().contains("# probe seed=" + line.seed()));
        }
    }

    @Test
    void anAttentionOffStimulusAndAFig1StimulusRunAtPeakZeroWhateverPeakIsAsked() {
        assertEquals(0, Rdr097Runner.effectivePeak(FIG4_OFF, .5), 0);
        assertEquals(0, Rdr097Runner.effectivePeak(FIG1, .5), 0);
        assertEquals(0, Rdr097Runner.effectivePeak(Rdr096Step0.stim("FIG3A"), .5), 0);
        assertEquals(.5, Rdr097Runner.effectivePeak(FIG4, .5), 0);
        assertEquals(.5, Rdr097Runner.effectivePeak(Rdr097Runner.BLANK, .5), 0);
        assertEquals(LaminartStimuli.FIG4.attPeak, Rdr097Runner.effectivePeak(FIG4, Double.NaN), 0);
        assertEquals(LaminartStimuli.FIG5.attPeak, Rdr097Runner.effectivePeak(FIG5, Double.NaN), 0);
    }

    @Test
    void oneCallRunsEveryStimulusAtEveryStartAndSkipsWhatIsOnDisk(@TempDir Path root) {
        var builds = new AtomicInteger();
        var setting = counting(builds);
        var stims = List.of(FIG4, FIG5, FIG4_OFF);
        var starts = List.of(Start.REST, Start.START1);
        var first = Rdr097Runner.run(setting, stims, starts, .05, root, SHORT, 2);
        assertEquals(6, first.size());
        assertTrue(first.stream().noneMatch(Rdr097Runner.Done::skipped));
        assertEquals("FIG4", first.get(0).record().stim());
        assertEquals(Start.REST, first.get(0).record().start());
        assertEquals("FIG4", first.get(1).record().stim());
        assertEquals(Start.START1, first.get(1).record().start());
        assertEquals("FIG5", first.get(2).record().stim());
        assertEquals(.05, first.get(0).record().peak(), 0, "attention on at the asked peak");
        assertEquals(0, first.get(4).record().peak(), 0, "FIG4_ATT_OFF at 0");
        assertTrue(Files.exists(root.resolve("printed").resolve("FIG4.p0.05.rest.fp64-run.txt")));
        assertTrue(Files.exists(root.resolve("printed").resolve("FIG4_ATT_OFF.p0.0.start1.fp64-run.txt")));
        var second = Rdr097Runner.run(setting, stims, starts, .05, root, SHORT, 2);
        assertTrue(second.stream().allMatch(Rdr097Runner.Done::skipped));
        for (int i = 0; i < first.size(); i++) assertEquals(first.get(i).record().text(), second.get(i).record().text(), "record " + i);
        // another peak is another run
        var other = Rdr097Runner.run(setting, List.of(FIG4), List.of(Start.REST), .1, root, SHORT, 1);
        assertFalse(other.get(0).skipped());
        assertNotEquals(first.get(0).record().cells().v1()[10], other.get(0).record().cells().v1()[10], "a stronger attention peak changes the run");
    }

    @Test
    void theBlankStimulusRunsFromRestOnlyAndReadsLikeFig4(@TempDir Path root) {
        var setting = Setting.params("blank", Params.PRINTED);
        var d = Rdr097Runner.runOne(setting, Rdr097Runner.BLANK, Start.REST, .02, root, SHORT);
        assertEquals("BLANK", d.record().stim());
        assertEquals(51, d.record().cells().v1().length);
        assertEquals(.02, d.record().peak(), 0);
        assertTrue(d.record().circuit().endsWith(" lattice=12x51"), d.record().circuit());
        // Setting.params builds the blank itself: the Fig 4 grid with no input, attention on, as built by hand
        var in = LaminartStimuli.FIG4.input();
        var byHand = LaminartRun.run(() -> new LaminartEquations(in.rows(), in.cols(), new double[in.rows() * in.cols()], .02, 5.5, 5.5, Bin.CENTRE, false, true, Params.PRINTED), SHORT);
        assertArrayEquals(Rdr097Measures.cells(byHand.eq(), LaminartStimuli.FIG4).v1(), d.record().cells().v1(), 0);
        assertEquals(Rdr097Measures.zMax(byHand.eq().v2.z), d.record().zMaxV2(), 0);
        var e = assertThrows(IllegalArgumentException.class, () -> Rdr097Runner.runOne(setting, Rdr097Runner.BLANK, Start.START1, .02, root, SHORT));
        assertTrue(e.getMessage().contains("no committed probe starts"), e.getMessage());
    }

    @Test
    void aPaddedReflectingBlankRunsEndToEndAndItsRecordCarriesTheLatticeAndTheLargestZ(@TempDir Path root) {
        var options = new Options(1, true, false);
        var setting = Setting.of("pad12-reflect", Params.PRINTED, options, 12);
        var d = Rdr097Runner.runOne(setting, Rdr097Runner.BLANK, Start.REST, .5, root, SHORT);
        assertFalse(d.skipped());
        var r = d.record();
        assertEquals("BLANK", r.stim());
        assertEquals(.5, r.peak(), 0);
        assertEquals(51, r.cells().v1().length, "readout cells 1 to 51 whatever the padding");
        assertEquals(51, r.cells().v2Row5().length);
        assertTrue(r.circuit().contains("colPad=12"), r.circuit());
        assertTrue(r.circuit().contains("reflect=true"), r.circuit());
        assertTrue(r.circuit().endsWith(" lattice=12x75"), r.circuit());
        // the record is the run of the blank built directly on the padded grid with the switch on
        var direct = LaminartRun.run(() -> LaminartStimuli.buildBlank(Bin.CENTRE, false, Params.PRINTED, .5, 12, options), SHORT);
        assertEquals(12, direct.eq().rows);
        assertEquals(75, direct.eq().cols);
        assertEquals(Rdr097Measures.zMax(direct.eq().v1.z), r.zMaxV1(), 0);
        assertEquals(Rdr097Measures.zMax(direct.eq().v2.z), r.zMaxV2(), 0);
        assertTrue(r.zMaxV1() > 0 || r.zMaxV2() > 0, "attention at peak .5 moves something: " + r.zMaxV1() + " " + r.zMaxV2());
        assertEquals(direct.eq().maxDxDt, r.maxDxDt(), 0);
        assertArrayEquals(Rdr097Measures.cells(direct.eq(), LaminartStimuli.FIG4).v1(), r.cells().v1(), 0);
        // the file is written and reads back as the same record
        var back = Rdr097Record.find(root, "pad12-reflect", "BLANK", .5, Start.REST);
        assertEquals(r.text(), back.text());
        // the saved state is the padded lattice's
        var fresh = LaminartStimuli.buildBlank(Bin.CENTRE, false, Params.PRINTED, .5, 12, options);
        Rdr097Record.readState(Rdr097Record.state(root, "pad12-reflect", "BLANK", .5, Start.REST), Rdr097Record.key("pad12-reflect", "BLANK", .5, Start.REST), fresh);
        // a second call is a skip
        assertTrue(Rdr097Runner.runOne(setting, Rdr097Runner.BLANK, Start.REST, .5, root, SHORT).skipped());
        // a probe start cannot go onto the padded lattice, and Fig 5 takes no column pad
        var e = assertThrows(IllegalArgumentException.class, () -> Rdr097Runner.runOne(setting, FIG4, Start.START1, .02, root, SHORT));
        assertTrue(e.getMessage().contains("cannot take the committed start 1 of FIG4") && e.getMessage().contains("12 x 75"), e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> Rdr097Runner.runOne(setting, FIG5, Start.REST, .02, root, SHORT));
    }

    @Test
    void aSwitchBuiltSettingIsNotThePrintedOne(@TempDir Path root) {
        var printed = Rdr097Runner.runOne(Setting.params("a", Params.PRINTED), FIG4, Start.REST, .02, root, SHORT).record();
        var reflecting = Rdr097Runner.runOne(Setting.of("b", Params.PRINTED, new Options(1, true, false), 0), FIG4, Start.REST, .02, root, SHORT).record();
        assertNotEquals(printed.circuit(), reflecting.circuit());
        assertFalse(printed.circuit().contains("reflect=true"));
        var scaled = Setting.of("c", Params.PRINTED, new Options(.5, false, false), 0);
        assertNotEquals(Setting.params("c", Params.PRINTED).fingerprint(), scaled.fingerprint());
    }

    @Test
    void aRecordOnDiskFromAnotherCircuitUnderTheSameLabelIsAnErrorNotASkip(@TempDir Path root) {
        var printed = Setting.params("s", Params.PRINTED);
        Rdr097Runner.runOne(printed, FIG4, Start.REST, .02, root, SHORT);
        // another Params under the label
        var other = Setting.params("s", Params.PRINTED.withV21(.1));
        var e = assertThrows(IllegalStateException.class, () -> Rdr097Runner.runOne(other, FIG4, Start.REST, .02, root, SHORT));
        assertTrue(e.getMessage().contains("another circuit") && e.getMessage().contains("setting s"), e.getMessage());
        // another switch
        assertThrows(IllegalStateException.class, () -> Rdr097Runner.runOne(Setting.of("s", Params.PRINTED, new Options(1, true, false), 0), FIG4, Start.REST, .02, root, SHORT));
        // another column pad (and so another lattice)
        assertThrows(IllegalStateException.class, () -> Rdr097Runner.runOne(Setting.of("s", Params.PRINTED, Options.OFF, 12), FIG4, Start.REST, .02, root, SHORT));
        // a hand-built circuit with the same fingerprint text but another lattice
        var small = new Setting("s", (stim, peak) -> LaminartRunOutcomeTest.fixture(), printed.fingerprint());
        assertThrows(IllegalStateException.class, () -> Rdr097Runner.runOne(small, FIG4, Start.REST, .02, root, SHORT));
        // the same circuit is still a skip, and no other was run: the record is unchanged
        assertTrue(Rdr097Runner.runOne(printed, FIG4, Start.REST, .02, root, SHORT).skipped());
        // the run call rethrows the failure
        assertThrows(IllegalStateException.class, () -> Rdr097Runner.run(other, List.of(FIG4), List.of(Start.REST), .02, root, SHORT, 1));
    }

    @Test
    void aSettingWhoseLatticeCannotTakeTheCommittedStartSaysSo(@TempDir Path root) {
        Setting small = new Setting("small", (stim, peak) -> LaminartRunOutcomeTest.fixture());
        var e = assertThrows(IllegalArgumentException.class, () -> Rdr097Runner.runOne(small, FIG4, Start.START1, .02, root, SHORT));
        assertTrue(e.getMessage().contains("cannot take the committed start 1 of FIG4"), e.getMessage());
    }

    @Test
    void theStiffnessRestartCountIsInTheRecord(@TempDir Path root) {
        // dt 0.8 fails the stiffness check, so the run restarts at half dt until it passes
        Spec stiff = new Spec(.8, 4, 4, true, 0, 0);
        var setting = Setting.params("printed", Params.PRINTED);
        var direct = LaminartRun.run(() -> setting.circuit().build(FIG4, LaminartStimuli.FIG4.attPeak), stiff);
        assertTrue(direct.halvings() > 0, "the fixture of this test must restart: " + direct.halvings());
        var r = Rdr097Runner.runOne(setting, FIG4, Start.REST, Double.NaN, root, stiff).record();
        assertEquals(direct.halvings(), r.halvings());
        assertEquals(direct.dt(), r.dt(), 0);
        assertEquals(direct.outcome(), r.outcome());
        assertEquals(direct.halvings(), Rdr097Record.read(Rdr097Record.record(root, "printed", "FIG4", r.peak(), Start.REST)).halvings());
    }

    @Test
    void aSamplingProbeCanReadThePerCellRateTraceDuringARun() {
        // the .1 bead's t_L and t_S are read from eq.cellDxDt() at the sample times of a Spec.withSampling run
        var maxes = new java.util.ArrayList<Double>();
        var r = LaminartRun.run(LaminartRunOutcomeTest::fixture, Spec.RDR096.withCaps(300, 300).withSampling(100, 300), e -> {
            maxes.add(e.maxDxDt);
            return e.cellDxDt();
        });
        assertEquals(3, r.samples().size(), "samples at t = 100, 200, 300");
        assertEquals(3, maxes.size());
        int cells = r.eq().rows * r.eq().cols;
        for (int i = 0; i < 3; i++) {
            double[] trace = r.samples().get(i);
            assertEquals(cells, trace.length, "one rate per grid cell, sample " + i);
            double mx = 0;
            for (double v : trace) mx = Math.max(mx, v);
            assertEquals(maxes.get(i), mx, 0, "the trace's largest value is the step's maxDxDt, sample " + i);
            assertTrue(mx > 0, "the fixture is moving at sample " + i);
        }
    }

    @Test
    void aRunCanBeDrivenAtAFixedTimeAndWriteAnExtraFileBeforeItsRecord(@TempDir Path root) {
        var setting = Setting.params("fixed", Params.PRINTED);
        var seen = new java.util.ArrayList<String>();
        Rdr097Runner.Extra extra = (result, dir, base) -> {
            seen.add(dir.getFileName() + "/" + base + " " + result.outcome() + " recordOnDisk=" + Files.exists(Rdr097Record.record(root, "fixed", "FIG4", .02, Start.REST)));
            try {
                Files.writeString(dir.resolve(base + ".extra.txt"), "x");
            } catch (java.io.IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
        };
        var d = Rdr097Runner.runOne(setting, FIG4, Start.REST, Double.NaN, root, Spec.RDR096, (from, spec) -> LaminartRun.runAtT(from, spec, 2), extra);
        assertEquals(Outcome.READ_AT_T, d.record().outcome());
        assertEquals(2.0, d.record().t(), 1e-6);
        assertEquals(List.of("fixed/FIG4.p0.02.rest READ_AT_T recordOnDisk=false"), seen, "the extra file comes before the record, which marks the run complete");
        assertTrue(Files.exists(root.resolve("fixed").resolve("FIG4.p0.02.rest.extra.txt")));
        assertTrue(Files.exists(Rdr097Record.record(root, "fixed", "FIG4", .02, Start.REST)));
        assertEquals(Outcome.READ_AT_T, Rdr097Record.read(Rdr097Record.record(root, "fixed", "FIG4", .02, Start.REST)).outcome(), "the outcome reads back");
        var again = Rdr097Runner.runOne(setting, FIG4, Start.REST, Double.NaN, root, Spec.RDR096, (from, spec) -> { throw new AssertionError("run again"); }, extra);
        assertTrue(again.skipped());
        assertEquals(1, seen.size(), "a skipped run writes nothing");
    }

    @Test
    void aSettingNeedsALabelThatIsAFileName() {
        assertThrows(IllegalArgumentException.class, () -> new Setting("a/b", (s, p) -> null));
        assertThrows(IllegalArgumentException.class, () -> new Setting("", (s, p) -> null));
        assertEquals("v2-t+0.5", new Setting("v2-t+0.5", (s, p) -> null).label());
    }

    @Test
    void theDefaultRootIsUnderDocsLaminartRdr097() {
        assertEquals(Path.of("docs", "laminart", "rdr-097", "runs"), Rdr097Runner.ROOT);
    }
}
