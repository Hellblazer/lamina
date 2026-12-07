// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Group;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Model;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Run;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Start;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The Step 0 run configuration and runner (ART-7l1h.3): the 236 runs, their output paths, the second start's state, and
 * a smoke run on the real stimuli at a tiny cap whose record the scorer's file source reads back. The converged
 * second-start chain runs on the 5 x 7 fixture ({@link LaminartRunOutcomeTest#fixture}, converges at t 918.8) through
 * the {@link Model} hook, because a real stimulus takes thousands of steps to converge.
 */
class Rdr096Step0Test {

    /** The 5 x 7 fixture as a model: its readout is V1 z, whatever the stimulus. */
    static final Model FIXTURE = new Model() {
        @Override
        public LaminartEquations build(Run run) { return LaminartRunOutcomeTest.fixture(run.params()); }

        @Override
        public double[] readout(Run run, LaminartEquations eq) { return eq.v1.z.clone(); }
    };

    static final Path ROOT = Rdr096Step0.ROOT;

    // ---------------------------------------------------------------- the configuration

    @Test
    void theStepZeroConfigurationIs236Runs() {
        var printed = Rdr096Step0.runs(Group.PRINTED);
        var positive = Rdr096Step0.runs(Group.POSITIVE);
        var power = Rdr096Step0.runs(Group.POWER);
        assertEquals(44 + 16, printed.size());
        assertEquals(88, positive.size());
        assertEquals(88, power.size());
        assertEquals(236, printed.size() + positive.size() + power.size());
        // printed: 4 readings x 11 stimuli from rest at pad 4, and 4 readings x the 4 Fig 1 stimuli at pad 8
        var pad4 = printed.stream().filter(r -> r.pad() == 4).toList();
        var pad8 = printed.stream().filter(r -> r.pad() == 8).toList();
        assertEquals(44, pad4.size());
        assertEquals(16, pad8.size());
        assertTrue(pad8.stream().allMatch(r -> r.stim().fig1()), "FIG1_PAD is the Fig 1 stimuli only");
        assertEquals(Set.of(Bin.values()), pad8.stream().map(Run::bin).collect(Collectors.toSet()));
        assertTrue(printed.stream().allMatch(r -> r.start() == Start.REST && r.seed() == 0
                                                   && r.params().equals(Params.PRINTED)));
        // positive: T+ 1.0, 4 readings x 11 stimuli x 2 starts at the default pad (FIG1_PAD is not in the RDR's 88)
        assertTrue(positive.stream().allMatch(r -> r.tPlus() == 1.0 && r.pad() == 4 && r.seed() == 0));
        assertEquals(44, positive.stream().filter(r -> r.start() == Start.REST).count());
        assertEquals(44, positive.stream().filter(r -> r.start() == Start.PRINTED).count());
        assertTrue(positive.stream().allMatch(r -> r.params().equals(Params.PRINTED.withTPlusV2Scale(1.0))));
        // power: seeds 1 to 8 x 11 stimuli from rest, a draw has no reading
        assertEquals(Set.of(1, 2, 3, 4, 5, 6, 7, 8), power.stream().map(Run::seed).collect(Collectors.toSet()));
        assertTrue(power.stream().allMatch(r -> r.start() == Start.REST && r.bin() == Bin.CENTRE && r.pad() == 4
                                                 && r.tPlus() == Params.PRINTED.tPlusV2Scale()));
        for (int seed = 1; seed <= 8; seed++) {
            final int s = seed;
            assertEquals(11, power.stream().filter(r -> r.seed() == s).count());
        }
    }

    @Test
    void everyStepZeroRunUsesTheVariantsRunRule() {
        assertEquals(Spec.RDR096, Rdr096Step0.SPEC);
        assertEquals(10_000, Rdr096Step0.SPEC.capT());
        assertEquals(40_000, Rdr096Step0.SPEC.rerunCapT());
        assertTrue(Rdr096Step0.SPEC.stiffnessCheck());
    }

    @Test
    void theElevenStimuliAreTheNinePlusFigs4And5WithAttentionOff() {
        var names = Rdr096Step0.CALIBRATION.stream().map(Rdr096Step0.Stim::name).toList();
        assertEquals(11, names.size());
        assertEquals(11, new HashSet<>(names).size());
        for (var st : LaminartStimuli.values()) {
            assertTrue(names.contains(st.name()), st.name());
            assertEquals(st.attPeak, Rdr096Step0.stim(st.name()).attPeak(), st.name());
        }
        assertEquals(0, Rdr096Step0.stim("FIG4_ATT_OFF").attPeak());
        assertEquals(0, Rdr096Step0.stim("FIG5_ATT_OFF").attPeak());
        assertEquals(LaminartStimuli.FIG4, Rdr096Step0.stim("FIG4_ATT_OFF").st());
        assertEquals(LaminartStimuli.FIG5, Rdr096Step0.stim("FIG5_ATT_OFF").st());
        assertTrue(Rdr096Step0.stim("FIG4").attPeak() > 0 && Rdr096Step0.stim("FIG5").attPeak() > 0);
        assertThrows(IllegalArgumentException.class, () -> Rdr096Step0.stim("FIG6"));
    }

    @Test
    void everyRunHasItsOwnOutputFilesUnderStep0InTheLedgersLayout() {
        var all = Stream.of(Group.values()).flatMap(g -> Rdr096Step0.runs(g).stream()).toList();
        assertEquals(236, all.size());
        assertEquals(236, new HashSet<>(all).size(), "no run twice");
        var records = all.stream().map(r -> r.record(ROOT)).collect(Collectors.toSet());
        var fp64 = all.stream().map(r -> r.fp64(ROOT)).collect(Collectors.toSet());
        assertEquals(236, records.size(), "one record per run");
        assertEquals(236, fp64.size(), "one fp64 file per run");
        for (var r : all) assertTrue(r.record(ROOT).startsWith(Path.of("docs", "laminart", "rdr-096", "step0")), r.record(ROOT).toString());
        // the layout of ledger.md: <case>/[<READING>/]<STIM>.<start>.fp64.txt, a draw without a reading directory
        var p = Rdr096Step0.printedRun(Bin.CENTRE, Rdr096Step0.stim("FIG1_LOW_FLANKERS"), 4);
        assertEquals(Path.of("docs/laminart/rdr-096/step0/printed/CENTRE/FIG1_LOW_FLANKERS.rest.fp64.txt"), p.fp64(ROOT));
        assertEquals(Path.of("docs/laminart/rdr-096/step0/printed/CENTRE/FIG1_LOW_FLANKERS.rest.fp64-run.txt"), p.record(ROOT));
        assertEquals(Path.of("docs/laminart/rdr-096/step0/printed/CENTRE/FIG1_LOW_FLANKERS.rest.fp64-state.gz"), p.state(ROOT));
        var p8 = Rdr096Step0.printedRun(Bin.FLOOR, Rdr096Step0.stim("FIG1_HIGH_ALONE"), 8);
        assertEquals(Path.of("docs/laminart/rdr-096/step0/printed-pad8/FLOOR/FIG1_HIGH_ALONE.rest.fp64.txt"), p8.fp64(ROOT));
        var pos = Rdr096Step0.positiveRun(Bin.CEILING, Rdr096Step0.stim("FIG4_ATT_OFF"), Start.PRINTED);
        assertEquals(Path.of("docs/laminart/rdr-096/step0/positive-tplus-1.0/CEILING/FIG4_ATT_OFF.printed.fp64.txt"), pos.fp64(ROOT));
        assertEquals(Path.of("docs/laminart/rdr-096/step0/positive-tplus-1.0/CEILING/FIG4_ATT_OFF.printed.fp64-refused.txt"), pos.refusal(ROOT));
        var d = Rdr096Step0.drawRun(3, Rdr096Step0.stim("FIG5"));
        assertEquals(Path.of("docs/laminart/rdr-096/step0/draw-3/FIG5.rest.fp64-run.txt"), d.record(ROOT));
    }

    @Test
    void theCopyEachRunBuildsCarriesTheRunsParametersLatticeAndAttention() {
        var pos = Rdr096Step0.positiveRun(Bin.FLOOR, Rdr096Step0.stim("FIG3B"), Start.REST);
        var eq = Model.REAL.build(pos);
        assertEquals(1.0, eq.params.tPlusV2Scale());
        assertEquals(Bin.FLOOR, eq.bin);
        assertEquals(0, eq.params.kernelSeed());
        var draw = Model.REAL.build(Rdr096Step0.drawRun(5, Rdr096Step0.stim("FIG3B")));
        assertEquals(5, draw.params.kernelSeed());
        assertEquals(Bin.CENTRE, draw.bin);
        assertEquals(Params.PRINTED.tPlusV2Scale(), draw.params.tPlusV2Scale());
        var printed = Model.REAL.build(Rdr096Step0.printedRun(Bin.CENTRE, Rdr096Step0.stim("FIG1_LOW_ALONE"), 4));
        var padded = Model.REAL.build(Rdr096Step0.printedRun(Bin.CENTRE, Rdr096Step0.stim("FIG1_LOW_ALONE"), 8));
        assertEquals(Params.PRINTED, printed.params);
        assertEquals(printed.rows + 8, padded.rows, "pad 8 adds 4 cells at each end to pad 4's lattice");
        assertEquals(printed.cols + 8, padded.cols);
        assertEquals(42, padded.rows);
        assertEquals(34, LaminartRun.readout(LaminartStimuli.FIG1_LOW_ALONE, printed).length);
        assertEquals(42, LaminartRun.readout(LaminartStimuli.FIG1_LOW_ALONE, padded).length);
        // attention: on for FIG4, off (peak 0, an all-zero field) for FIG4_ATT_OFF
        var on = Model.REAL.build(Rdr096Step0.printedRun(Bin.CENTRE, Rdr096Step0.stim("FIG4"), 4));
        var off = Model.REAL.build(Rdr096Step0.printedRun(Bin.CENTRE, Rdr096Step0.stim("FIG4_ATT_OFF"), 4));
        assertTrue(java.util.Arrays.stream(on.att).max().getAsDouble() > 0, "attention is on for Fig 4");
        assertEquals(0, java.util.Arrays.stream(off.att).max().getAsDouble(), "attention is off");
        assertArrayEquals(on.uPlus, off.uPlus, "the same stimulus input");
    }

    // ---------------------------------------------------------------- the second start

    @Test
    void theStateOfAPrintedRunRoundTripsExactlyAndIsTaggedWithTheRun(@TempDir Path tmp) {
        var run = Rdr096Step0.printedRun(Bin.CENTRE, Rdr096Step0.stim("FIG1_LOW_FLANKERS"), 4);
        var eq = LaminartRunOutcomeTest.fixture();
        for (int i = 0; i < 200; i++) eq.step(LaminartGateRuns.DT);
        Path file = run.state(tmp);
        Rdr096Step0.writeState(file, run, eq);
        var target = LaminartRunOutcomeTest.fixture();
        Rdr096Step0.readState(file, run, target);
        double[][] a = Rdr096Step0.stateArrays(eq), b = Rdr096Step0.stateArrays(target);
        for (int i = 0; i < a.length; i++) assertArrayEquals(a[i], b[i], "array " + i + " bit for bit");
        // another run's identity is refused, so a second start cannot read the wrong reading's state
        var other = Rdr096Step0.printedRun(Bin.FLOOR, Rdr096Step0.stim("FIG1_LOW_FLANKERS"), 4);
        assertThrows(IllegalStateException.class, () -> Rdr096Step0.readState(file, other, LaminartRunOutcomeTest.fixture()));
        var otherStim = Rdr096Step0.printedRun(Bin.CENTRE, Rdr096Step0.stim("FIG1_LOW_ALONE"), 4);
        assertThrows(IllegalStateException.class, () -> Rdr096Step0.readState(file, otherStim, LaminartRunOutcomeTest.fixture()));
        // and a lattice of another size
        var bigger = new LaminartEquations(6, 7, new double[42], 0, 2, 3, Bin.CENTRE, false, true, Params.PRINTED);
        assertThrows(IllegalStateException.class, () -> Rdr096Step0.readState(file, run, bigger));
    }

    @Test
    void theSecondStartIsTheVariantCopyLoadedWithTheMatchingPrintedState(@TempDir Path tmp) {
        var stim = Rdr096Step0.stim("FIG1_LOW_FLANKERS");
        var printed = Rdr096Step0.printedRun(Bin.CENTRE, stim, 4);
        var s = Rdr096Step0.execute(printed, tmp, Spec.RDR096, FIXTURE, false);
        assertEquals(Outcome.CONVERGED, s.result().outcome());
        assertTrue(Files.exists(printed.state(tmp)), "a converged printed run writes its state");
        assertTrue(Files.exists(printed.record(tmp)) && Files.exists(printed.fp64(tmp)));
        var second = Rdr096Step0.positiveRun(Bin.CENTRE, stim, Start.PRINTED);
        var loaded = Rdr096Step0.secondStart(second, tmp, FIXTURE);
        var end = LaminartRunOutcomeTest.printed().eq(); // the same deterministic run
        double[][] want = Rdr096Step0.stateArrays(end), got = Rdr096Step0.stateArrays(loaded);
        for (int i = 0; i < want.length; i++) assertArrayEquals(want[i], got[i], "state array " + i + " is the printed run's end state");
        // in process: the variant loaded straight from the printed run's end state. A field loadState copies that stateArrays
        // does not carry would be at rest in the file's copy and evolved here, and the two states would differ.
        var direct = FIXTURE.build(second);
        direct.loadState(end);
        assertArrayEquals(direct.state(), loaded.state(), "the whole state of the second start equals loadState from the in-process printed state");
        assertEquals(1.0, loaded.params.tPlusV2Scale(), "the copy is the variant's: T+ 1.0, not the printed model's");
        // the variant started from rest differs from it: the second start is not the rest state
        assertFalse(java.util.Arrays.equals(FIXTURE.build(second).state(), loaded.state()));
        // the second start's run: from the converged printed state, under the same harness
        var r = Rdr096Step0.execute(second, tmp, Spec.RDR096, FIXTURE, false);
        assertNotNull(r.result());
        assertTrue(Files.exists(second.record(tmp)));
        assertFalse(Files.exists(second.state(tmp)), "only the printed group writes a state");
    }

    @Test
    void aSecondStartWithAnotherReadingsStateOrNoPrintedRunIsNotRun(@TempDir Path tmp) throws IOException {
        var stim = Rdr096Step0.stim("FIG1_LOW_FLANKERS");
        var second = Rdr096Step0.positiveRun(Bin.CENTRE, stim, Start.PRINTED);
        var e = assertThrows(IllegalStateException.class, () -> Rdr096Step0.execute(second, tmp, Spec.RDR096, FIXTURE, false));
        assertTrue(e.getMessage().contains("printed group first"), e.getMessage());
        // the FLOOR reading's printed state copied over the CENTRE one is refused by its identity tag
        var floor = Rdr096Step0.printedRun(Bin.FLOOR, stim, 4);
        var centre = Rdr096Step0.printedRun(Bin.CENTRE, stim, 4);
        Rdr096Step0.execute(floor, tmp, Spec.RDR096, FIXTURE, false);
        Rdr096Step0.execute(centre, tmp, Spec.RDR096, FIXTURE, false);
        Files.copy(floor.state(tmp), centre.state(tmp), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        assertThrows(IllegalStateException.class, () -> Rdr096Step0.secondStart(second, tmp, FIXTURE));
    }

    @Test
    void aSecondStartIsRefusedWhenThePrintedRunDidNotConverge(@TempDir Path tmp) {
        var stim = Rdr096Step0.stim("FIG1_LOW_FLANKERS");
        var printed = Rdr096Step0.printedRun(Bin.CENTRE, stim, 4);
        // t cap 100 of a run that takes 918.8, no rerun: not converged
        var p = Rdr096Step0.execute(printed, tmp, Spec.RDR096.withCaps(100, 100), FIXTURE, false);
        assertEquals(Outcome.NOT_CONVERGED, p.result().outcome());
        assertFalse(Files.exists(printed.state(tmp)), "a run that did not converge writes no state");
        var second = Rdr096Step0.positiveRun(Bin.CENTRE, stim, Start.PRINTED);
        var r = Rdr096Step0.execute(second, tmp, Spec.RDR096, FIXTURE, false);
        assertNull(r.result());
        assertTrue(r.refused().contains("NOT_CONVERGED"), r.refused());
        assertTrue(Files.exists(second.refusal(tmp)));
        assertFalse(Files.exists(second.record(tmp)));
        var scored = new Rdr096Step0Scorer.FileSource(tmp).get(second);
        assertTrue(scored.refusedStart(), "the scorer reads the refusal");
        // and resume skips it
        assertTrue(Rdr096Step0.execute(second, tmp, Spec.RDR096, FIXTURE, true).skipped());
    }

    @Test
    void aRunWritesARecordOrARefusalAndDeletesTheOtherSoNoStaleFileContradictsIt(@TempDir Path tmp) {
        var stim = Rdr096Step0.stim("FIG1_LOW_FLANKERS");
        var printed = Rdr096Step0.printedRun(Bin.CENTRE, stim, 4);
        var second = Rdr096Step0.positiveRun(Bin.CENTRE, stim, Start.PRINTED);
        var capped = Spec.RDR096.withCaps(100, 100);
        // the printed run does not converge: the second start is refused
        Rdr096Step0.execute(printed, tmp, capped, FIXTURE, false);
        Rdr096Step0.execute(second, tmp, Spec.RDR096, FIXTURE, false);
        assertTrue(Files.exists(second.refusal(tmp)));
        assertFalse(Files.exists(second.record(tmp)));
        // the printed run is run again and converges: the second start now runs, and the refusal is gone
        Rdr096Step0.execute(printed, tmp, Spec.RDR096, FIXTURE, false);
        assertTrue(Files.exists(printed.state(tmp)));
        Rdr096Step0.execute(second, tmp, Spec.RDR096, FIXTURE, false);
        assertTrue(Files.exists(second.record(tmp)) && Files.exists(second.fp64(tmp)));
        assertFalse(Files.exists(second.refusal(tmp)), "the stale refusal is deleted");
        assertEquals(Outcome.CONVERGED, new Rdr096Step0Scorer.FileSource(tmp).get(second).outcome());
        // and back: the printed run no longer converges, its state goes, and the second start is refused over its old record
        Rdr096Step0.execute(printed, tmp, capped, FIXTURE, false);
        assertFalse(Files.exists(printed.state(tmp)), "a stale state is not left beside a run that did not converge");
        Rdr096Step0.execute(second, tmp, Spec.RDR096, FIXTURE, false);
        assertTrue(Files.exists(second.refusal(tmp)));
        assertFalse(Files.exists(second.record(tmp)) || Files.exists(second.fp64(tmp)), "the stale record and readout are deleted");
        assertTrue(new Rdr096Step0Scorer.FileSource(tmp).get(second).refusedStart());
    }

    // ---------------------------------------------------------------- a smoke run on the real stimuli

    @Test
    void aTinyRunOnARealStimulusWritesARecordTheScorersSourceReadsBack(@TempDir Path tmp) throws IOException {
        var spec = Spec.RDR096.withCaps(10, 20); // 100 steps, rerun to 200: not converged, the rerun is reported
        var run = Rdr096Step0.printedRun(Bin.CENTRE, Rdr096Step0.stim("FIG1_LOW_FLANKERS"), 4);
        var s = Rdr096Step0.execute(run, tmp, spec, Model.REAL, false);
        assertEquals(Outcome.NOT_CONVERGED, s.result().outcome());
        assertTrue(s.result().rerun());
        assertNull(s.result().eq(), "the summary keeps no copy");
        assertFalse(Files.exists(run.state(tmp)));
        assertTrue(Files.exists(tmp.resolve("printed/CENTRE/FIG1_LOW_FLANKERS.rest.fp64.txt")));
        assertTrue(Files.exists(tmp.resolve("printed/CENTRE/FIG1_LOW_FLANKERS.rest.fp64-run.txt")));
        assertFalse(Files.list(tmp.resolve("printed/CENTRE")).anyMatch(p -> p.toString().endsWith(".tmp")), "no temporary file is left");
        // the fp64 file is RDR-095's format: 34 readout values then t, converged, four lambda dt
        double[] line = LaminartGateRuns.values(run.fp64(tmp));
        assertEquals(34 + 6, line.length);
        assertEquals(0, line[34 + 1], "converged flag");
        var rec = LaminartGateRuns.parseRunRecord(Files.readString(run.record(tmp)));
        assertEquals(34 * 16 * 2, rec.get("x1").length, "layer 6 x per cell, V1, 34 x 16 lattice, 2 orientations");
        assertEquals(rec.get("x1").length, rec.get("y2").length);
        assertArrayEquals(java.util.Arrays.copyOf(line, 34), rec.get("readout"), 1e-12);
        assertEquals(0.0, rec.get("params")[4], "kernel seed 0");
        var read = new Rdr096Step0Scorer.FileSource(tmp).get(run);
        assertEquals(Outcome.NOT_CONVERGED, read.outcome());
        assertTrue(read.rerun());
        assertEquals(34, read.readout().length);
        assertArrayEquals(rec.get("readout"), read.readout(), 0);
        assertNull(new Rdr096Step0Scorer.FileSource(tmp).get(Rdr096Step0.printedRun(Bin.FLOOR, run.stim(), 4)), "an absent run reads as null");
    }

    @Test
    void theOtherGroupsRecordTheirOwnParametersAndTheirOwnLattice(@TempDir Path tmp) throws IOException {
        var spec = Spec.RDR096.withCaps(5, 5);
        var draw = Rdr096Step0.execute(Rdr096Step0.drawRun(3, Rdr096Step0.stim("FIG4_ATT_OFF")), tmp, spec, Model.REAL, false);
        assertEquals(Outcome.NOT_CONVERGED, draw.result().outcome());
        var drawRec = LaminartGateRuns.parseRunRecord(Files.readString(tmp.resolve("draw-3/FIG4_ATT_OFF.rest.fp64-run.txt")));
        assertEquals(3.0, drawRec.get("params")[4], "the record says seed 3: a draw is not mistaken for CENTRE");
        assertEquals(Bin.CENTRE.ordinal(), drawRec.get("bin")[0]);
        var pos = Rdr096Step0.execute(Rdr096Step0.positiveRun(Bin.CEILING, Rdr096Step0.stim("FIG3A"), Start.REST), tmp, spec, Model.REAL, false);
        assertEquals(Outcome.NOT_CONVERGED, pos.result().outcome());
        var posRec = LaminartGateRuns.parseRunRecord(Files.readString(tmp.resolve("positive-tplus-1.0/CEILING/FIG3A.rest.fp64-run.txt")));
        assertEquals(1.0, posRec.get("params")[0], "T+ scale 1.0");
        assertEquals(Bin.CEILING.ordinal(), posRec.get("bin")[0]);
        assertEquals(1, posRec.get("readout").length, "Fig 3 reads one value");
        var pad8 = Rdr096Step0.execute(Rdr096Step0.printedRun(Bin.ZERO_AT_HALF, Rdr096Step0.stim("FIG1_HIGH_ALONE"), 8), tmp, spec, Model.REAL, false);
        assertNotNull(pad8.result());
        var padRec = LaminartGateRuns.parseRunRecord(Files.readString(tmp.resolve("printed-pad8/ZERO_AT_HALF/FIG1_HIGH_ALONE.rest.fp64-run.txt")));
        assertEquals(42, padRec.get("readout").length, "pad 8: a 42-cell curve");
    }

    @Test
    void runAllReturnsTheSummariesInTheOrderGivenAndResumeSkipsWhatIsOnDisk(@TempDir Path tmp) {
        var runs = List.of(Rdr096Step0.drawRun(1, Rdr096Step0.stim("FIG4")), Rdr096Step0.drawRun(1, Rdr096Step0.stim("FIG1_LOW_ALONE")),
                           Rdr096Step0.drawRun(2, Rdr096Step0.stim("FIG5")));
        var spec = Spec.RDR096.withCaps(2, 2);
        var s = Rdr096Step0.runAll(runs, tmp, spec, Model.REAL, 3, false);
        assertEquals(runs, s.stream().map(Rdr096Step0.Summary::run).toList());
        assertTrue(s.stream().noneMatch(Rdr096Step0.Summary::skipped));
        var tally = Rdr096Step0.tally(s);
        assertEquals(3, tally.runs());
        assertEquals(3, tally.notConverged());
        var again = Rdr096Step0.runAll(runs, tmp, spec, Model.REAL, 2, true);
        assertTrue(again.stream().allMatch(Rdr096Step0.Summary::skipped));
        assertEquals(Outcome.NOT_CONVERGED, again.get(0).result().outcome());
        // the threads change the wall time only: the same run from another batch is the same readout
        var tmp2 = tmp.resolveSibling(tmp.getFileName() + "-b");
        Rdr096Step0.runAll(runs, tmp2, spec, Model.REAL, 1, false);
        var a = new Rdr096Step0Scorer.FileSource(tmp).get(runs.get(0)).readout();
        var b = new Rdr096Step0Scorer.FileSource(tmp2).get(runs.get(0)).readout();
        assertArrayEquals(a, b, 0);
    }

    @Test
    void aFailingRunStopsTheBatchAndIsReported(@TempDir Path tmp) {
        Model bad = new Model() {
            @Override
            public LaminartEquations build(Run run) {
                if (run.seed() == 2) throw new IllegalStateException("boom");
                return Model.REAL.build(run);
            }

            @Override
            public double[] readout(Run run, LaminartEquations eq) { return Model.REAL.readout(run, eq); }
        };
        var runs = List.of(Rdr096Step0.drawRun(1, Rdr096Step0.stim("FIG4")), Rdr096Step0.drawRun(2, Rdr096Step0.stim("FIG5")));
        var e = assertThrows(IllegalStateException.class, () -> Rdr096Step0.runAll(runs, tmp, Spec.RDR096.withCaps(2, 2), bad, 2, false));
        assertTrue(e.getMessage().contains("boom"), e.getMessage());
    }

    @Test
    void aControlsRecordOmitsTheCellsByDefaultAndThePrintedRecordNeverDoes(@TempDir Path tmp) throws IOException {
        var r = LaminartRun.run(LaminartRunOutcomeTest::fixture, Spec.RDR096.withCaps(5, 5));
        var readout = new double[] {1, 2};
        var draw = Rdr096Step0.drawRun(1, Rdr096Step0.stim("FIG4"));
        var printed = Rdr096Step0.printedRun(Bin.CENTRE, Rdr096Step0.stim("FIG4"), 4);
        assertTrue(Rdr096Step0.recordText(draw, readout, r, true).contains("\nx1 "));
        var lean = Rdr096Step0.recordText(draw, readout, r, false);
        assertFalse(lean.contains("\nx1 ") || lean.contains("\ny2 "), "x and y are left out");
        assertTrue(lean.startsWith("# x and y per cell omitted"));
        var parsed = LaminartGateRuns.parseRunRecord(lean);
        assertArrayEquals(readout, parsed.get("readout"), 1e-12);
        assertEquals(Outcome.NOT_CONVERGED.ordinal(), parsed.get("outcome")[0]);
        assertTrue(Rdr096Step0.recordText(printed, readout, r, false).contains("\nx1 "), "the printed group keeps them for A1a");
        // the default is to omit; the property keeps them for the controls, and execute follows it
        String old = System.getProperty("laminart.step0.cells");
        try {
            System.clearProperty("laminart.step0.cells");
            assertFalse(Rdr096Step0.keepCells(), "default: the controls' records omit the cells");
            var d1 = Rdr096Step0.drawRun(1, Rdr096Step0.stim("FIG1_LOW_FLANKERS"));
            var p1 = Rdr096Step0.printedRun(Bin.CENTRE, Rdr096Step0.stim("FIG1_LOW_FLANKERS"), 4);
            Rdr096Step0.execute(d1, tmp, Spec.RDR096, FIXTURE, false);
            Rdr096Step0.execute(p1, tmp, Spec.RDR096, FIXTURE, false);
            assertFalse(Files.readString(d1.record(tmp)).contains("\nx1 "), "a draw's record omits the cells by default");
            assertTrue(Files.readString(p1.record(tmp)).contains("\nx1 "), "the printed record keeps them by default");
            System.setProperty("laminart.step0.cells", "true");
            assertTrue(Rdr096Step0.keepCells());
            var d2 = Rdr096Step0.drawRun(2, Rdr096Step0.stim("FIG1_LOW_FLANKERS"));
            Rdr096Step0.execute(d2, tmp, Spec.RDR096, FIXTURE, false);
            assertTrue(Files.readString(d2.record(tmp)).contains("\nx1 "), "-Dlaminart.step0.cells=true keeps them");
        } finally {
            restore("laminart.step0.cells", old);
        }
    }

    @Test
    void theRunnersGroupAndOutputSelectionComeFromSystemProperties() {
        String old = System.getProperty("laminart.step0.group"), oldOut = System.getProperty("laminart.step0.out");
        try {
            System.clearProperty("laminart.step0.group");
            assertEquals(Set.of(Group.values()), Rdr096Step0Runs.selected(), "unset: all three, in test order printed, positive, power");
            System.setProperty("laminart.step0.group", "power");
            assertEquals(Set.of(Group.POWER), Rdr096Step0Runs.selected());
            System.setProperty("laminart.step0.group", "printed, positive");
            assertEquals(Set.of(Group.PRINTED, Group.POSITIVE), Rdr096Step0Runs.selected());
            System.setProperty("laminart.step0.group", "bogus");
            assertThrows(IllegalArgumentException.class, Rdr096Step0Runs::selected);
            System.clearProperty("laminart.step0.out");
            assertEquals(Rdr096Step0.ROOT, Rdr096Step0Runs.out());
            System.setProperty("laminart.step0.out", "x/y");
            assertEquals(Path.of("x/y"), Rdr096Step0Runs.out());
        } finally {
            restore("laminart.step0.group", old);
            restore("laminart.step0.out", oldOut);
        }
    }

    private static void restore(String key, String value) {
        if (value == null) System.clearProperty(key);
        else System.setProperty(key, value);
    }
}
