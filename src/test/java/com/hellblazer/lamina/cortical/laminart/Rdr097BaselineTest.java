// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Model;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Measure;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Tri;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Tier;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The importer on the committed RDR-096 records (docs/laminart/rdr-096): what it reads, and what the scorer then says. */
class Rdr097BaselineTest {

    static final double PEAK = LaminartStimuli.FIG4.attPeak;

    @Test
    void aRestRecordHoldsTheOutcomeV1sReadoutAndV2AndTheRowsFromTheSavedState() {
        var r = Rdr097Baseline.rest(Rdr096Step0.ROOT, Rdr096Step0.stim("FIG4"));
        assertEquals(Outcome.CONVERGED, r.outcome());
        assertEquals(3942.70006, r.t(), 1e-6);
        assertEquals(0, r.halvings());
        assertFalse(r.rerun());
        assertEquals(Start.REST, r.start());
        assertEquals(PEAK, r.peak(), 0);
        assertEquals(51, r.cells().v1().length);
        assertEquals(0.369334705, r.cells().v1()[0], 0, "V1's readout is the committed record's own line");
        for (double[] a : new double[][] {r.cells().v2(), r.cells().v1Row5(), r.cells().v1Row6(), r.cells().v2Row5(), r.cells().v2Row6()}) {
            assertEquals(51, a.length);
            for (double v : a) assertTrue(Double.isFinite(v));
        }
        assertTrue(Double.isFinite(r.zMaxV1()) && Double.isFinite(r.zMaxV2()));
    }

    @Test
    void aRestRecordWithoutItsSavedStateIsAnErrorNotAnUnknownBaseline(@TempDir Path step0) throws java.io.IOException {
        var stim = Rdr096Step0.stim("FIG4");
        var run = Rdr096Step0.printedRun(Bin.CENTRE, stim, Rdr096Step0.DEFAULT_PAD);
        Path record = run.record(step0);
        java.nio.file.Files.createDirectories(record.getParent());
        java.nio.file.Files.copy(run.record(Rdr096Step0.ROOT), record);
        var e = assertThrows(IllegalStateException.class, () -> Rdr097Baseline.rest(step0, stim));
        assertTrue(e.getMessage().contains("FIG4") && e.getMessage().contains("saved state"), e.getMessage());
        assertNull(Rdr097Baseline.rest(step0.resolve("nowhere"), stim), "no record at all is still null: the importer reports what is not on disk");
    }

    @Test
    void theV1ReadoutOfTheRecordIsTheSavedStatesForEveryStimulus() {
        for (var stim : Rdr096Step0.CALIBRATION) {
            var r = Rdr097Baseline.rest(Rdr096Step0.ROOT, stim);
            var run = Rdr096Step0.printedRun(Bin.CENTRE, stim, Rdr096Step0.DEFAULT_PAD);
            var eq = Model.REAL.build(run);
            Rdr096Step0.readState(run.state(Rdr096Step0.ROOT), run, eq);
            var fromState = Rdr097Measures.cells(eq, stim.st());
            assertEquals(fromState.v1().length, r.cells().v1().length, stim.name());
            for (int i = 0; i < fromState.v1().length; i++) {
                assertEquals(fromState.v1()[i], r.cells().v1()[i], 1e-6, stim.name() + " cell " + (i + 1));
            }
            assertEquals(Rdr097Measures.isLine(stim.st()) ? 51 : 0, r.cells().v2Row5().length, stim.name());
        }
    }

    @Test
    void aProbeStartRecordHoldsV1sReadoutAndNaNWhereTheRecordHoldsNothing() {
        var r = Rdr097Baseline.start(Rdr096BistabilityProbe.ROOT, Rdr096Step0.stim("FIG5"), 1);
        assertEquals(Outcome.NOT_CONVERGED, r.outcome());
        assertEquals(40000.0006, r.t(), 1e-6);
        assertTrue(r.rerun());
        assertEquals(0, r.halvings());
        assertEquals(Start.START1, r.start());
        assertEquals(2157783473332L, r.seed());
        assertEquals("printed:FIG5_ATT_OFF@0.5297,printed:FIG4@0.2128,printed:FIG4_ATT_OFF@0.2575", r.sources());
        assertEquals(0, r.variantWeight(), 0);
        assertEquals(51, r.cells().v1().length);
        assertEquals(0.373151856, r.cells().v1()[0], 0);
        for (double[] a : new double[][] {r.cells().v2(), r.cells().v1Row5(), r.cells().v1Row6(), r.cells().v2Row5(), r.cells().v2Row6()}) {
            assertEquals(51, a.length);
            for (double v : a) assertTrue(Double.isNaN(v));
        }
        assertTrue(Double.isNaN(r.maxDxDt()) && Double.isNaN(r.zMaxV1()) && Double.isNaN(r.zMaxV2()));
        assertNull(Rdr097Baseline.start(Rdr096BistabilityProbe.ROOT.resolve("nowhere"), Rdr096Step0.stim("FIG5"), 1));
    }

    private static final Pattern SUMMARY = Pattern.compile("\\s+start (\\d) \\w+ seed (-?\\d+) \\[(.*)] start-distance [0-9.]+ -> (\\w+) t ([0-9.]+),.*");

    @Test
    void everyImportedStartAgreesWithTheSummaryOfTheProbe() throws java.io.IOException {
        String stim = null;
        int seen = 0;
        for (String l : java.nio.file.Files.readAllLines(Rdr096BistabilityProbe.summary(Rdr096BistabilityProbe.ROOT))) {
            if (l.startsWith("## ")) {
                if (!l.equals("## CENTRE")) stim = null;
                else stim = "";
                continue;
            }
            if (stim == null) continue;
            var h = Pattern.compile("CENTRE (\\S+): printed-rest .*").matcher(l);
            if (h.matches()) {
                stim = h.group(1);
                continue;
            }
            var m = SUMMARY.matcher(l);
            if (!m.matches() || m.group(1).equals("0")) continue;
            int k = Integer.parseInt(m.group(1));
            var r = Rdr097Baseline.start(Rdr096BistabilityProbe.ROOT, Rdr096Step0.stim(stim), k);
            assertEquals(Long.parseLong(m.group(2)), r.seed(), stim + " start " + k);
            assertEquals(m.group(3), r.sources(), stim + " start " + k);
            assertEquals(m.group(4), r.outcome().name(), stim + " start " + k);
            assertEquals(Double.parseDouble(m.group(5)), r.t(), .05, stim + " start " + k);
            seen++;
        }
        assertEquals(33, seen, "11 stimuli, starts 1 to 3");
    }

    @Test
    void theRecordsOfTheBlankStimulusAndOfAnotherPeakAreNotThere() {
        var imported = Rdr097Baseline.imported();
        assertNull(imported.get("BLANK", Start.REST, PEAK));
        assertNull(imported.get("FIG4", Start.REST, .1), "another peak is another run");
        assertNotNull(imported.get("FIG4", Start.REST, PEAK));
        assertNotNull(imported.get("FIG4_ATT_OFF", Start.START2, 0));
    }

    // ---------------------------------------------------------------- what the scorer says of the imported records

    @Test
    void theImportedRecordsAloneShowFig5Start1NotConvergingAndG3HoldingFromRestAndStart1Only() {
        var score = Rdr097Scorer.score(Rdr097Baseline.imported(), "printed", PEAK);
        var g3 = score.measures().get(Measure.G3).parts().get(0);
        assertEquals(Tri.YES, g3.starts().get(Start.REST).met());
        assertEquals(Tri.YES, g3.starts().get(Start.START1).met());
        assertEquals(Tri.NO, g3.starts().get(Start.START2).met());
        assertEquals(Tri.NO, g3.starts().get(Start.START3).met());
        assertEquals(Tri.YES, score.tier(Measure.G3, Tier.REST));
        assertEquals(Tri.NO, score.tier(Measure.G3, Tier.ROBUST), "rest and start 1 only: two counting starts are needed");
        var fig5 = Rdr097Baseline.imported().get("FIG5", Start.START1, PEAK);
        assertEquals(Outcome.NOT_CONVERGED, fig5.outcome());
        for (Measure m : new Measure[] {Measure.S1, Measure.S2, Measure.R1, Measure.R2, Measure.G5A, Measure.G5B}) {
            var fig5Part = score.measures().get(m).parts().stream().filter(p -> p.criterion().group().equals("FIG5")).findFirst().get();
            assertEquals(Tri.NO, fig5Part.starts().get(Start.START1).met(), m + " from Fig 5 start 1");
            assertEquals(Tri.NO, fig5Part.robust(), m + " at the robust tier on Fig 5");
        }
    }

    @Test
    void whatTheStartRecordsDoNotHoldIsUndecidedAndNotAFailure() {
        var score = Rdr097Scorer.score(Rdr097Baseline.imported(), "printed", PEAK);
        for (Measure m : new Measure[] {Measure.S2, Measure.R1, Measure.R2}) {
            var fig4 = score.measures().get(m).parts().stream().filter(p -> p.criterion().group().equals("FIG4")).findFirst().get();
            assertTrue(fig4.starts().get(Start.REST).met() != Tri.UNKNOWN, m + " from rest is read from the saved state");
            for (int k = 1; k <= 3; k++) {
                var s = fig4.starts().get(Start.ofIndex(k));
                if (s.met() == Tri.NO) continue; // a start that did not converge is decided, NO
                assertEquals(Tri.UNKNOWN, s.met(), m + " Fig 4 start " + k + " needs the run");
            }
        }
        var s1 = score.measures().get(Measure.S1).parts().stream().filter(p -> p.criterion().group().equals("FIG4")).findFirst().get();
        for (int k = 1; k <= 3; k++) assertTrue(s1.starts().get(Start.ofIndex(k)).met() != Tri.UNKNOWN, "S1 is V1's: Fig 4 start " + k + " is decided");
    }

    // ---------------------------------------------------------------- the records with the runs

    @Test
    void aRerunStartOfFig4OrFig5IsReadInPlaceOfTheImportAndNothingElseIs(@TempDir Path root) {
        var imported = Rdr097Baseline.imported();
        var comb = Rdr097Baseline.combined(imported, root, "p0-step0-printed");
        assertEquals(imported.get("FIG4", Start.START1, PEAK).text(), comb.get("FIG4", Start.START1, PEAK).text(), "no run on disk");
        var committed = imported.get("FIG4", Start.START1, PEAK);
        var run = new Rdr097Record("p0-step0-printed", "FIG4", Start.START1, PEAK, committed.outcome(), committed.t(), committed.dt(), committed.endT(),
                                   committed.rerun(), committed.halvings(), committed.lambdaDt(), 1e-8, committed.cells(), .1, .1, committed.seed(),
                                   committed.sources(), "x");
        run.write(root);
        assertEquals("p0-step0-printed", comb.get("FIG4", Start.START1, PEAK).setting());
        assertEquals(RDR096, comb.get("FIG4", Start.START2, PEAK).setting(), "start 2 has no run");
        assertEquals(RDR096, comb.get("FIG3A", Start.START1, 0).setting(), "Fig 3 is not re-run");
        assertEquals(RDR096, comb.get("FIG4", Start.REST, PEAK).setting(), "rest is read from the saved state");
    }

    static final String RDR096 = Rdr097Baseline.SETTING;

    @Test
    void theDeterminismCheckComparesOutcomeRestartsAndV1sReadout() {
        var a = Rdr097Baseline.start(Rdr096BistabilityProbe.ROOT, Rdr096Step0.stim("FIG4"), 1);
        assertTrue(Rdr097Baseline.check(a, a).same());
        double[] moved = a.cells().v1().clone();
        moved[20] += 1e-5;
        var cells = new Rdr097Measures.Cells(moved, a.cells().v2(), a.cells().v1Row5(), a.cells().v1Row6(), a.cells().v2Row5(), a.cells().v2Row6());
        var b = new Rdr097Record(a.setting(), a.stim(), a.start(), a.peak(), a.outcome(), a.t(), a.dt(), a.endT(), a.rerun(), a.halvings(),
                                 a.lambdaDt(), a.maxDxDt(), cells, a.zMaxV1(), a.zMaxV2(), a.seed(), a.sources(), a.circuit());
        var c = Rdr097Baseline.check(a, b);
        assertFalse(c.same());
        assertEquals(1e-5, c.maxDiff(), 1e-9);
        var d = new Rdr097Record(a.setting(), a.stim(), a.start(), a.peak(), Outcome.NOT_CONVERGED, a.t(), a.dt(), a.endT(), a.rerun(), a.halvings(),
                                 a.lambdaDt(), a.maxDxDt(), a.cells(), a.zMaxV1(), a.zMaxV2(), a.seed(), a.sources(), a.circuit());
        assertFalse(Rdr097Baseline.check(a, d).sameOutcome());
        assertFalse(Rdr097Baseline.check(a, d).same());
    }
}
