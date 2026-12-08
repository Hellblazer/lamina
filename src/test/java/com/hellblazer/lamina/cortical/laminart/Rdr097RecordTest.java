// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Cells;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The run record: every field the RDR names, its text and its files, and the saved end state. */
class Rdr097RecordTest {

    static double[] ramp(double from, int n) {
        double[] a = new double[n];
        for (int i = 0; i < n; i++) a[i] = from + i * 1e-3 / 3;
        return a;
    }

    static final String CIRCUIT = "params=Params[tPlusV2Scale=1.0, v21=0.5] options=Options[hV2Scale=1.0, reflect=true, symmetrisedW=false] colPad=12 lattice=12x75";

    static Rdr097Record sample(Start start) {
        var cells = new Cells(ramp(0, 51), ramp(.5, 51), ramp(-.1, 51), ramp(-.2, 51), ramp(.3, 51), ramp(-.4, 51));
        return new Rdr097Record("pad12+reflect", "FIG4", start, .02, Outcome.CONVERGED, 2258.0, .025, 2258.0, true, 2,
                                new double[] {.1, .2, .3, .4}, 1.2345678901234567e-7, cells, .19999999999999998, -.5,
                                start.probe() ? -123456789012L : 0,
                                start.probe() ? "printed:FIG5_ATT_OFF@0.2815,printed:FIG5@0.2549,variant:FIG4@0.4636" : null,
                                CIRCUIT);
    }

    @Test
    void aRecordReadsBackExactlyWithEveryFieldTheRdrNames() {
        var r = sample(Start.START2);
        var back = Rdr097Record.parse(r.text());
        assertEquals("pad12+reflect", back.setting());
        assertEquals("FIG4", back.stim());
        assertEquals(Start.START2, back.start());
        assertEquals(.02, back.peak(), 0);
        assertEquals(Outcome.CONVERGED, back.outcome());
        assertEquals(2258.0, back.t(), 0);
        assertEquals(.025, back.dt(), 0);
        assertEquals(2258.0, back.endT(), 0);
        assertTrue(back.rerun());
        assertEquals(2, back.halvings(), "the stiffness-restart count");
        assertArrayEquals(r.lambdaDt(), back.lambdaDt(), 0);
        assertArrayEquals(r.cells().v1(), back.cells().v1(), 0);
        assertArrayEquals(r.cells().v2(), back.cells().v2(), 0);
        assertArrayEquals(r.cells().v1Row5(), back.cells().v1Row5(), 0);
        assertArrayEquals(r.cells().v1Row6(), back.cells().v1Row6(), 0);
        assertArrayEquals(r.cells().v2Row5(), back.cells().v2Row5(), 0);
        assertArrayEquals(r.cells().v2Row6(), back.cells().v2Row6(), 0);
        assertEquals(r.maxDxDt(), back.maxDxDt(), 0, "the run's largest rate");
        assertEquals(CIRCUIT, back.circuit(), "the circuit fingerprint");
        assertEquals(r.zMaxV1(), back.zMaxV1(), 0);
        assertEquals(r.zMaxV2(), back.zMaxV2(), 0);
        assertEquals(r.seed(), back.seed());
        assertEquals(r.sources(), back.sources());
        assertEquals(.4636, back.variantWeight(), 1e-12, "the T+ 1.0 weight of the start is kept");
    }

    @Test
    void aRestRecordHasNoProbeLineAndNoVariantWeight() {
        var r = sample(Start.REST);
        assertFalse(r.text().contains("# probe"));
        var back = Rdr097Record.parse(r.text());
        assertNull(back.sources());
        assertEquals(0, back.variantWeight(), 0);
        assertEquals(Start.REST, back.start());
    }

    @Test
    void notANumberAndEmptyRowsSurviveTheText() {
        var cells = new Cells(new double[] {Double.NaN, 1}, new double[] {2, Double.POSITIVE_INFINITY}, new double[0], new double[0], new double[0], new double[0]);
        var r = new Rdr097Record("s", "FIG1_LOW_ALONE", Start.REST, 0, Outcome.DIVERGED, 5, .1, 5, false, 0, new double[4], Double.NaN, cells, Double.NaN, 0, 0, null, "c");
        var back = Rdr097Record.parse(r.text());
        assertEquals(Outcome.DIVERGED, back.outcome());
        assertTrue(Double.isNaN(back.cells().v1()[0]));
        assertEquals(Double.POSITIVE_INFINITY, back.cells().v2()[1], 0);
        assertEquals(0, back.cells().v1Row5().length);
        assertTrue(Double.isNaN(back.zMaxV1()));
        assertTrue(Double.isNaN(back.maxDxDt()), "a blown-up run's rate is NaN and reads back as NaN");
        assertEquals("c", back.circuit());
        assertFalse(back.converged());
    }

    @Test
    void theFingerprintIsAHeaderLineAndARecordWithoutOneIsRefused() {
        var r = sample(Start.REST);
        assertTrue(r.text().contains("# rdr097 circuit " + CIRCUIT + "\n"), r.text());
        assertTrue(r.text().contains("\nmax-dxdt " + Double.toString(r.maxDxDt()) + "\n"), r.text());
        var without = r.text().replace("# rdr097 circuit " + CIRCUIT + "\n", "");
        var e = assertThrows(IllegalArgumentException.class, () -> Rdr097Record.parse(without));
        assertTrue(e.getMessage().contains("circuit fingerprint"), e.getMessage());
        var noRate = r.text().replaceAll("max-dxdt [^\n]*\n", "");
        assertThrows(IllegalArgumentException.class, () -> Rdr097Record.parse(noRate));
    }

    @Test
    void aFileThatIsNotAnRdr097RecordIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> Rdr097Record.parse("outcome CONVERGED\nt 5\n"));
        assertThrows(IllegalArgumentException.class, () -> Rdr097Record.parse("# probe kind=deliberate\n"));
    }

    @Test
    void theFilesAreOneRecordAndOneStatePerSettingStimulusPeakAndStart(@TempDir Path root) {
        assertEquals(root.resolve("pad12").resolve("FIG4.p0.02.start1.fp64-run.txt"), Rdr097Record.record(root, "pad12", "FIG4", .02, Start.START1));
        assertEquals(root.resolve("pad12").resolve("FIG4.p0.02.start1.fp64-state.gz"), Rdr097Record.state(root, "pad12", "FIG4", .02, Start.START1));
        assertEquals(root.resolve("pad12").resolve("FIG4_ATT_OFF.p0.0.rest.fp64-run.txt"), Rdr097Record.record(root, "pad12", "FIG4_ATT_OFF", 0, Start.REST));
        assertThrows(IllegalArgumentException.class, () -> Rdr097Record.record(root, "../x", "FIG4", .02, Start.REST));
        assertThrows(IllegalArgumentException.class, () -> Rdr097Record.record(root, "", "FIG4", .02, Start.REST));
        assertNull(Rdr097Record.find(root, "pad12", "FIG4", .02, Start.START1));
        var r = sample(Start.START1);
        r.write(root);
        var found = Rdr097Record.find(root, "pad12+reflect", "FIG4", .02, Start.START1);
        assertEquals(r.text(), found.text());
        assertTrue(Files.exists(Rdr097Record.record(root, "pad12+reflect", "FIG4", .02, Start.START1)));
    }

    // ---------------------------------------------------------------- the end state

    @Test
    void theEndStateIsSavedExactlyAndReadBackIntoAFreshCopy(@TempDir Path root) {
        var eq = LaminartRunOutcomeTest.fixture();
        for (int i = 0; i < 60; i++) eq.step(LaminartGateRuns.DT);
        Path file = Rdr097Record.state(root, "s", "FIG4", .02, Start.REST);
        String key = Rdr097Record.key("s", "FIG4", .02, Start.REST);
        Rdr097Record.writeState(file, key, eq);
        var fresh = LaminartRunOutcomeTest.fixture();
        Rdr097Record.readState(file, key, fresh);
        double[][] want = Rdr096Step0.stateArrays(eq), got = Rdr096Step0.stateArrays(fresh);
        for (int i = 0; i < want.length; i++) assertArrayEquals(want[i], got[i], "array " + i);
    }

    @Test
    void aStateFileOfAnotherRunOrLatticeIsRefused(@TempDir Path root) {
        var eq = LaminartRunOutcomeTest.fixture();
        Path file = root.resolve("x.gz");
        Rdr097Record.writeState(file, Rdr097Record.key("s", "FIG4", .02, Start.REST), eq);
        var e = assertThrows(IllegalStateException.class, () -> Rdr097Record.readState(file, Rdr097Record.key("t", "FIG4", .02, Start.REST), LaminartRunOutcomeTest.fixture()));
        assertTrue(e.getMessage().contains("not of"), e.getMessage());
        assertThrows(IllegalStateException.class, () -> Rdr097Record.readState(file, Rdr097Record.key("s", "FIG4", .05, Start.REST), LaminartRunOutcomeTest.fixture()), "another peak");
        assertThrows(IllegalStateException.class, () -> Rdr097Record.readState(file, Rdr097Record.key("s", "FIG4", .02, Start.START1), LaminartRunOutcomeTest.fixture()), "another start");
        var wide = new LaminartEquations(5, 9, new double[45], 0, 2, 3, com.hellblazer.lamina.cortical.laminart.LaminartData.Bin.CENTRE, false, true);
        assertThrows(IllegalStateException.class, () -> Rdr097Record.readState(file, Rdr097Record.key("s", "FIG4", .02, Start.REST), wide), "another lattice");
    }
}
