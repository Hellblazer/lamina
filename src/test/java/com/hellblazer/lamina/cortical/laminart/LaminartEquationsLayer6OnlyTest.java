// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-098 Phase 1 step 4's switch of the reference copy, {@code Options.layer4NoBottomUp}: V1's bottom-up term c is removed
 * from eq 18 (the layer 4 pyramids' drive {@code p = c + eta+ x}) and kept in eq 15 (layer 6). Off, it is the printed model bit
 * for bit. The fast tests compare against eq 18 and eq 15 written here from the state, not from the code under test; the
 * slow test repeats {@link LaminartRdr097InertnessTest}'s comparison with the switch set false by hand.
 */
class LaminartEquationsLayer6OnlyTest {

    static final int R = 5, C = 7, N = R * C;

    static double[] input() {
        var in = new double[N];
        for (int i = 0; i < R; i++) in[i * C + 3] = .6;
        return in;
    }

    static LaminartEquations copy(Options opts, Params params, boolean withV2) {
        return new LaminartEquations(R, C, input(), .05, 2, 3, Bin.CENTRE, false, withV2, params, opts);
    }

    static LaminartEquations run(Options opts, Params params, boolean withV2, int steps) {
        var eq = copy(opts, params, withV2);
        for (int s = 0; s < steps; s++) eq.step(.1);
        return eq;
    }

    // ---------------------------------------------------------------- the record

    @Test
    void theSwitchIsOffInTheDefaultOptionsAndInEveryOlderConstructor() {
        assertFalse(Options.OFF.layer4NoBottomUp());
        assertEquals(Options.OFF, new Options(1, false, false));
        assertEquals(Options.OFF, new Options(1, false, false, 1, 1));
        assertEquals(Options.OFF, new Options(1, false, false, 1, 1, 1));
        assertEquals(Options.OFF, new Options(1, false, false, 1, 1, 1, false));
        assertFalse(new Options(.8, true, true, .7, .6, .2).layer4NoBottomUp());
        assertTrue(Options.OFF.withLayer4NoBottomUp(true).layer4NoBottomUp());
        assertEquals(Options.OFF, Options.OFF.withLayer4NoBottomUp(true).withLayer4NoBottomUp(false));
        assertNotEquals(Options.OFF, Options.OFF.withLayer4NoBottomUp(true));
    }

    @Test
    void everyOlderWitherKeepsTheSwitchAndTheSwitchChangesNothingElse() {
        var on = Options.OFF.withLayer4NoBottomUp(true);
        assertTrue(on.withHV2Scale(.8).layer4NoBottomUp());
        assertTrue(on.withReflect(true).layer4NoBottomUp());
        assertTrue(on.withSymmetrisedW(true).layer4NoBottomUp());
        assertTrue(on.withTPlusV1Scale(.7).layer4NoBottomUp());
        assertTrue(on.withHV1Scale(.6).layer4NoBottomUp());
        assertTrue(on.withWMinusScale(.2).layer4NoBottomUp());
        var all = new Options(.8, true, true, .7, .6, .2, true);
        assertEquals(all, Options.OFF.withHV2Scale(.8).withReflect(true).withSymmetrisedW(true).withTPlusV1Scale(.7).withHV1Scale(.6)
                                     .withWMinusScale(.2).withLayer4NoBottomUp(true));
        assertEquals(new Options(1, false, false, 1, 1, 1, true), on);
        assertEquals(1.0, on.wMinusScale());
        assertEquals(1.0, on.hV2Scale());
    }

    @Test
    void optionsTextIsUnchangedWhileTheSwitchIsOffSoRunFingerprintsStillMatchAndNamesItWhenOn() {
        assertEquals("Options[hV2Scale=1.0, reflect=false, symmetrisedW=false]", Options.OFF.toString());
        assertEquals("Options[hV2Scale=1.0, reflect=false, symmetrisedW=false]", Options.OFF.withLayer4NoBottomUp(true).withLayer4NoBottomUp(false).toString());
        assertEquals("Options[hV2Scale=1.0, reflect=false, symmetrisedW=false, wMinusScale=0.2]",
                     Options.OFF.withWMinusScale(.2).withLayer4NoBottomUp(false).toString());
        assertEquals("Options[hV2Scale=1.0, reflect=false, symmetrisedW=false, layer4NoBottomUp=true]", Options.OFF.withLayer4NoBottomUp(true).toString());
        assertEquals("Options[hV2Scale=1.0, reflect=false, symmetrisedW=false, wMinusScale=0.2, layer4NoBottomUp=true]",
                     Options.OFF.withWMinusScale(.2).withLayer4NoBottomUp(true).toString());
    }

    // ---------------------------------------------------------------- off: the printed eq 18, bit for bit

    /** Eq 18 as printed, from the state: y = (p - q) / (1 + p + q), p = c + eta+ x, q = f(W+ m). */
    static double printedY(LaminartEquations eq, int c) {
        double p = eq.v1.c[c] + LaminartEquations.ETA_PLUS * eq.v1.x[c];
        double q = eq.f(eq.v1.wPlusM[c]);
        return (p - q) / ((1 + p) + q);
    }

    @Test
    void withTheSwitchOffTheCopyIsTheOneThatNamesNoOptionsAndEq18IsThePrintedOne() {
        for (boolean withV2 : new boolean[] {true, false}) {
            var a = run(Options.OFF, Params.PRINTED, withV2, 300);
            var b = run(Options.OFF.withLayer4NoBottomUp(true).withLayer4NoBottomUp(false), Params.PRINTED, withV2, 300);
            var c = run(new Options(1, false, false, 1, 1, 1, false), Params.PRINTED, withV2, 300);
            assertArrayEquals(a.state(), b.state(), "withV2 " + withV2);
            assertArrayEquals(a.state(), c.state(), "withV2 " + withV2);
            assertEquals(a.maxDxDt, b.maxDxDt, 0);
            assertTrue(a.maxDxDt > 0, "the run moved");
            double cMax = 0;
            for (int i = 0; i < a.v1.c.length; i++) {
                cMax = Math.max(cMax, a.v1.c[i]);
                assertEquals(printedY(a, i), a.v1.y[i], 0, "V1 y at " + i + ": bit for bit eq 18 as printed");
            }
            assertTrue(cMax > 0, "c is not zero, so the case is not vacuous: " + cMax);
        }
    }

    // ---------------------------------------------------------------- on: eq 18 without c, eq 15 with it

    @Test
    void withTheSwitchOnV1sLayer4DriveHasNoCTermAndLayer6StillHasIt() {
        var params = Params.PRINTED;
        for (boolean withV2 : new boolean[] {true, false}) {
            var on = run(Options.OFF.withLayer4NoBottomUp(true), params, withV2, 200);
            double cMax = 0;
            for (int i = 0; i < on.v1.c.length; i++) {
                cMax = Math.max(cMax, on.v1.c[i]);
                // eq 18 without c: p is eta+ x alone
                double p = LaminartEquations.ETA_PLUS * on.v1.x[i];
                double q = on.f(on.v1.wPlusM[i]);
                assertEquals((p - q) / ((1 + p) + q), on.v1.y[i], 0, "V1 y at " + i + " (withV2 " + withV2 + ")");
                // eq 15 as printed, with c: x = P / (1 + P), P = alpha c + phi F(z) + V21 x_V2 + attention
                double att = on.att[i % on.n];
                double v2x = withV2 ? on.v2.x[i] : 0;
                double big = alphaTerm(on, i, v2x, att, params);
                assertEquals(big / (1 + big), on.v1.x[i], 1e-15, "V1 x at " + i + " keeps c");
            }
            assertTrue(cMax > 0, "c is not zero, so the case is not vacuous: " + cMax);
        }
    }

    private static double alphaTerm(LaminartEquations eq, int i, double v2x, double att, Params params) {
        return LaminartEquations.ALPHA * eq.v1.c[i] + LaminartEquations.PHI * LaminartEquations.bigF(eq.v1.z[i]) + params.v21() * v2x + att;
    }

    @Test
    void onTheSameStateTheSwitchChangesOnlyV1Layer4SoLayer6IsEqualAndLayer4IsLowerWhereCIsPositive() {
        var on = run(Options.OFF.withLayer4NoBottomUp(true), Params.PRINTED, true, 200);
        var off = copy(Options.OFF, Params.PRINTED, true);
        off.loadState(on); // the same LGN, m, z, s and hF; x, y and C rebuilt under the printed eq 18
        assertArrayEquals(on.v1.c, off.v1.c, 0, "C is built from the LGN, which the switch does not touch");
        assertArrayEquals(on.v1.x, off.v1.x, 0, "layer 6 (eq 15) keeps c");
        assertArrayEquals(on.v2.x, off.v2.x, 0);
        assertArrayEquals(on.v2.y, off.v2.y, 0, "V2's eq 23 has no c term");
        int lower = 0;
        for (int i = 0; i < on.v1.y.length; i++) {
            if (on.v1.c[i] > 0) {
                assertTrue(on.v1.y[i] < off.v1.y[i], "y is lower without c at " + i + ": " + on.v1.y[i] + " against " + off.v1.y[i]);
                lower++;
            } else {
                assertEquals(off.v1.y[i], on.v1.y[i], 0, "where c is 0 the term is 0 either way, at " + i);
            }
        }
        assertTrue(lower > 0, "some cell has c > 0");
    }

    @Test
    void theSwitchOnMovesTheRunBecauseLayer4DrivesLayer23() {
        var on = run(Options.OFF.withLayer4NoBottomUp(true), Params.PRINTED, true, 300);
        var off = run(Options.OFF, Params.PRINTED, true, 300);
        assertTrue(LaminartRdr097SwitchesTest.maxDiff(on.state(), off.state()) > 1e-6, "the switch has an effect");
    }

    @Test
    void withNothingDrivingLayer6NorLayer4TheSwitchChangesNothing() {
        // a blank input at attention 0: c, x and y stay 0, so there is no c term to remove
        var blank = new double[N];
        var a = new LaminartEquations(R, C, blank, 0, 2, 3, Bin.CENTRE, false, true, Params.PRINTED, Options.OFF);
        var b = new LaminartEquations(R, C, blank, 0, 2, 3, Bin.CENTRE, false, true, Params.PRINTED, Options.OFF.withLayer4NoBottomUp(true));
        for (int s = 0; s < 50; s++) {
            a.step(.1);
            b.step(.1);
        }
        assertArrayEquals(a.state(), b.state());
        for (double v : b.v1.y) assertEquals(0, v, 0);
    }

    // ---------------------------------------------------------------- off equals the committed records

    /**
     * Figs 4 and 5, attention on and off, from rest under {@code Spec.RDR096}, built with the switch set to false by hand,
     * against the committed RDR-096 records: {@link LaminartRdr098InertnessTest}'s comparison, through the new options
     * constructor. Readout file and run record as text at nine digits; the saved end state to a relative
     * {@link LaminartRdr097InertnessTest#STATE_REL}. About 30000 to 40000 steps a case.
     */
    @Test
    @Tag("slow")
    void figs4And5FromRestWithTheSwitchOffEqualTheCommittedRecords() {
        var opts = Options.OFF.withLayer4NoBottomUp(true).withLayer4NoBottomUp(false);
        var cases = LaminartRdr097InertnessTest.CASES;
        var centre = LaminartRdr097InertnessTest.CENTRE;
        var results = cases.parallelStream().map(c -> LaminartRun.run(
                () -> c.st().build(Bin.CENTRE, false, Params.PRINTED, LaminartStimuli.FIG1_PAD, c.peak(), 0, opts),
                LaminartRun.Spec.RDR096)).toList();
        int examined = 0, identical = 0;
        for (int i = 0; i < cases.size(); i++) {
            var c = cases.get(i);
            var run = results.get(i);
            assertEquals(LaminartRun.Outcome.CONVERGED, run.outcome(), c.name());
            double[] line = LaminartGateRuns.copyLine(c.st(), run);
            assertEquals("# readout..., t, converged, max lambda dt v m z s\n" + LaminartGateRuns.line("fp64", line),
                         LaminartRdr097InertnessTest.read(centre.resolve(c.name() + ".rest.fp64.txt")), c.name() + " readout file");
            String record = LaminartGateRuns.runRecord(LaminartRun.readout(c.st(), run.eq()), run);
            assertEquals(LaminartRdr097InertnessTest.read(centre.resolve(c.name() + ".rest.fp64-run.txt")), record, c.name() + " run record");
            double[][] saved = LaminartRdr097InertnessTest.readState(centre.resolve(c.name() + ".rest.fp64-state.gz"));
            double[][] mine = Rdr096Step0.stateArrays(run.eq());
            assertEquals(saved.length, mine.length, c.name());
            for (int a = 0; a < saved.length; a++) {
                assertEquals(saved[a].length, mine[a].length, c.name() + " state array " + a);
                for (int k = 0; k < saved[a].length; k++) {
                    double x = saved[a][k], y = mine[a][k];
                    if (Double.doubleToLongBits(x) == Double.doubleToLongBits(y)) identical++;
                    assertTrue(x == y || Math.abs(x - y) <= LaminartRdr097InertnessTest.STATE_REL * Math.max(Math.abs(x), Math.abs(y)),
                               c.name() + " state array " + a + " index " + k + ": " + x + " against " + y);
                }
                examined += saved[a].length;
            }
        }
        assertTrue(examined > 4 * 10 * 1000, "state values compared: " + examined);
        System.out.println(String.format(Locale.ROOT, "layer4NoBottomUp off: %d runs converged; %d state values compared, %d bit-identical", cases.size(), examined, identical));
    }
}
