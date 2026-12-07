// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-096 A1a reads layer 6 x and layer 4 y per cell, V1 and V2, from the run record that
 * {@link LaminartGateRuns#runRecord} writes beside the fp64 file. The record's x and y equal the copy's state at the end
 * of the run, which an independent loop of the same steps reproduces; the fp64 line format is unchanged.
 */
class LaminartRunRecordTest {

    static final double REL = 1e-8; // %.9g keeps nine significant digits

    static void assertClose(double[] want, double[] got, String what) {
        assertEquals(want.length, got.length, what + " length");
        for (int i = 0; i < want.length; i++) {
            assertEquals(want[i], got[i], REL * Math.abs(want[i]) + 1e-300, what + " cell " + i);
        }
    }

    @Test
    void theRecordsXAndYAreTheCopysStateAtTheEndOfTheRun() {
        var r = LaminartRunOutcomeTest.printed();
        var readout = LaminartTwoStartTest.readout(r.eq());
        Map<String, double[]> rec = LaminartGateRuns.parseRunRecord(LaminartGateRuns.runRecord(readout, r));
        // the state at the end of the run, from an independent loop of the same number of steps
        var eq = LaminartRunOutcomeTest.manual(r.steps(), LaminartGateRuns.DT);
        int nk = LaminartRunOutcomeTest.R * LaminartRunOutcomeTest.C * LaminartEquations.K;
        assertClose(eq.v1.x, rec.get("x1"), "x1");
        assertClose(eq.v1.y, rec.get("y1"), "y1");
        assertClose(eq.v2.x, rec.get("x2"), "x2");
        assertClose(eq.v2.y, rec.get("y2"), "y2");
        assertEquals(nk, rec.get("x1").length);
        // the cell order is the state() order: the record is the same arrays state() holds
        double[] st = eq.state();
        int n = LaminartRunOutcomeTest.R * LaminartRunOutcomeTest.C;
        int v1 = 2 * n, v2 = 2 * n + 7 * nk;
        double[] x1 = java.util.Arrays.copyOfRange(st, v1 + 3 * nk, v1 + 4 * nk), y1 = java.util.Arrays.copyOfRange(st, v1 + 4 * nk, v1 + 5 * nk);
        double[] x2 = java.util.Arrays.copyOfRange(st, v2 + 3 * nk, v2 + 4 * nk), y2 = java.util.Arrays.copyOfRange(st, v2 + 4 * nk, v2 + 5 * nk);
        assertClose(x1, rec.get("x1"), "x1 from state()");
        assertClose(y1, rec.get("y1"), "y1 from state()");
        assertClose(x2, rec.get("x2"), "x2 from state()");
        assertClose(y2, rec.get("y2"), "y2 from state()");
        // non-vacuous: x is positive somewhere and y takes both signs
        assertTrue(max(rec.get("x1")) > .1 && max(rec.get("x2")) > .1, "x is nonzero");
        assertTrue(max(rec.get("y1")) > 0 && min(rec.get("y1")) < 0, "y takes both signs");
    }

    @Test
    void theRecordCarriesTheOutcomeTheTimeTheStiffnessAndTheReadout() {
        var r = LaminartRunOutcomeTest.printed();
        var readout = LaminartTwoStartTest.readout(r.eq());
        var rec = LaminartGateRuns.parseRunRecord(LaminartGateRuns.runRecord(readout, r));
        assertEquals(Outcome.CONVERGED.ordinal(), rec.get("outcome")[0]);
        assertEquals(r.t(), rec.get("t")[0], 1e-8 * r.t());
        assertEquals(r.dt(), rec.get("dt")[0], 1e-8 * r.dt());
        assertEquals(0, rec.get("rerun")[0]);
        assertEquals(0, rec.get("halvings")[0]);
        assertClose(r.eq().maxLambdaDt, rec.get("lambda-dt"), "lambda dt");
        assertClose(readout, rec.get("readout"), "readout");
    }

    @Test
    void aReranRunSaysSoAndANotConvergedRunSaysThat() {
        var r = LaminartRun.run(LaminartRunOutcomeTest::fixture, Spec.RDR096.withCaps(100, 300));
        var rec = LaminartGateRuns.parseRunRecord(LaminartGateRuns.runRecord(new double[] {0}, r));
        assertEquals(Outcome.NOT_CONVERGED.ordinal(), rec.get("outcome")[0]);
        assertEquals(1, rec.get("rerun")[0]);
    }

    @Test
    void theFp64LineFormatIsUnchanged() {
        // readout..., t, converged, max lambda dt v m z s, by position, as LaminartGateScore reads it
        var st = LaminartStimuli.FIG3A; // reads one value
        var run = LaminartRun.run(() -> st.build(LaminartData.Bin.CENTRE, false), Spec.rdr095(3));
        var line = LaminartGateRuns.copyLine(st, run);
        assertEquals(1 + 6, line.length);
        assertEquals(3 * (double) LaminartGateRuns.DT, line[1], 0, "t");
        assertEquals(0, line[2], 0, "converged");
        for (int i = 0; i < 4; i++) {
            assertEquals(run.eq().maxLambdaDt[i], line[3 + i], 0, "lambda dt " + i);
            assertTrue(line[3 + i] > 0);
        }
    }

    @Test
    void theRecordCarriesTheParametersAndTheKernelReadingSoASeedRunIsNotMistakenForCentre() {
        var spec = Spec.RDR096.withCaps(20, 20);
        var seeded = LaminartRun.run(() -> LaminartKernelDrawTest.circuit(LaminartEquations.Params.PRINTED.withKernelSeed(3)), spec);
        var rec = LaminartGateRuns.parseRunRecord(LaminartGateRuns.runRecord(new double[] {0}, seeded));
        assertArrayEquals(new double[] {.625, 1, 5, 1.5, 3}, rec.get("params"));
        assertEquals(LaminartData.Bin.CENTRE.ordinal(), rec.get("bin")[0], "a draw is recorded at CENTRE, as the constructor requires");
        var floor = LaminartRun.run(() -> new LaminartEquations(5, 7, LaminartRunOutcomeTest.image(), 0, 2, 3, LaminartData.Bin.FLOOR, false, true,
                                                               LaminartEquations.Params.PRINTED.withV21(2).withLambda(1)), spec);
        rec = LaminartGateRuns.parseRunRecord(LaminartGateRuns.runRecord(new double[] {0}, floor));
        assertArrayEquals(new double[] {.625, 2, 5, 1, 0}, rec.get("params"));
        assertEquals(LaminartData.Bin.FLOOR.ordinal(), rec.get("bin")[0]);
        var printed = LaminartGateRuns.parseRunRecord(LaminartGateRuns.runRecord(new double[] {0}, LaminartRunOutcomeTest.printed()));
        assertArrayEquals(new double[] {.625, 1, 5, 1.5, 0}, printed.get("params"));
    }

    @Test
    void aSamplingRunWritesItsSamplesAndTheEndTime() {
        var r = LaminartRun.run(LaminartRunOutcomeTest::fixture, Spec.RDR096.withCaps(300, 300).withSampling(100, 300), e -> e.v1.z.clone());
        var rec = LaminartGateRuns.parseRunRecord(LaminartGateRuns.runRecord(new double[] {0}, r));
        for (int i = 0; i < 3; i++) {
            double[] row = rec.get("sample-" + (i + 1));
            assertEquals(r.sampleT().get(i), row[0], 1e-8 * row[0], "t of sample " + (i + 1));
            assertClose(r.samples().get(i), java.util.Arrays.copyOfRange(row, 1, row.length), "sample " + (i + 1));
        }
        assertEquals(false, rec.containsKey("sample-4"));
        assertEquals(r.endT(), rec.get("end-t")[0], 1e-8 * r.endT());
    }

    @Test
    void aStiffnessUnmetRunSaysSo() {
        var r = LaminartRun.run(LaminartRunOutcomeTest::fixture, new Spec(200, 10_000, 10_000, true, 0, 0));
        var rec = LaminartGateRuns.parseRunRecord(LaminartGateRuns.runRecord(new double[] {0}, r));
        assertEquals(Outcome.STIFFNESS_UNMET.ordinal(), rec.get("outcome")[0]);
        assertEquals(LaminartRun.MAX_HALVINGS, rec.get("halvings")[0]);
    }

    static double max(double[] a) {
        double m = Double.NEGATIVE_INFINITY;
        for (double v : a) m = Math.max(m, v);
        return m;
    }

    static double min(double[] a) {
        double m = Double.POSITIVE_INFINITY;
        for (double v : a) m = Math.min(m, v);
        return m;
    }
}
