// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Tap;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-098 Phase 0 step 1: the {@code wMinusScale} switch of the reference copy, one factor on every tap of the W-
 * kernels (eq 19) of V1 and V2. Each fast test checks the switch on a small hand-built case, against an expectation
 * computed here from the printed taps and not from the code under test. That the switch at 1 reproduces the committed
 * records is the slow {@link #figs4And5FromRestWithTheSwitchSetToOneEqualTheCommittedRecords}, which repeats
 * {@link LaminartRdr097InertnessTest}'s comparison through the new options path.
 */
class LaminartRdr098InertnessTest {

    static final int R = 20, C = 20, N = R * C;

    static LaminartEquations lattice(Options opts) {
        return new LaminartEquations(R, C, new double[N], 0, 0, 0, Bin.CENTRE, false, true, Params.PRINTED, opts);
    }

    // ---------------------------------------------------------------- the record

    @Test
    void theSwitchIsOneInTheDefaultOptionsAndEveryConstructorAndWitherCarriesIt() {
        var off = Options.OFF;
        assertEquals(1.0, off.wMinusScale());
        assertEquals(off, new Options(1, false, false));
        assertEquals(off, new Options(1, false, false, 1, 1));
        assertEquals(off, new Options(1, false, false, 1, 1, 1));
        assertEquals(1.0, new Options(.8, true, true, .7, .6).wMinusScale(), "the five-switch constructor leaves it at 1");
        assertEquals(1.0, new Options(.8, true, true).wMinusScale(), "the three-switch constructor leaves it at 1");
        assertEquals(.2, off.withWMinusScale(.2).wMinusScale());
        assertEquals(off, off.withWMinusScale(.2).withWMinusScale(1));
        var all = new Options(.8, true, true, .7, .6, .2);
        assertEquals(all, off.withHV2Scale(.8).withReflect(true).withSymmetrisedW(true).withTPlusV1Scale(.7).withHV1Scale(.6)
                              .withWMinusScale(.2));
        // each older wither keeps the W- scale, and the new one changes nothing else
        var s = off.withWMinusScale(.2);
        assertEquals(.2, s.withHV2Scale(.8).wMinusScale());
        assertEquals(.2, s.withReflect(true).wMinusScale());
        assertEquals(.2, s.withSymmetrisedW(true).wMinusScale());
        assertEquals(.2, s.withTPlusV1Scale(.7).wMinusScale());
        assertEquals(.2, s.withHV1Scale(.6).wMinusScale());
        assertEquals(new Options(1, false, false, 1, 1, .2), s);
        assertEquals(1.0, s.hV2Scale());
        assertFalse(s.reflect());
        assertFalse(s.symmetrisedW());
        assertEquals(1.0, s.tPlusV1Scale());
        assertEquals(1.0, s.hV1Scale());
    }

    @Test
    void aWMinusScaleThatIsNotFiniteOrIsNegativeIsRejectedAndZeroIsAllowed() {
        for (double bad : new double[] {-.1, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> new Options(1, false, false, 1, 1, bad), "constructor " + bad);
            assertThrows(IllegalArgumentException.class, () -> Options.OFF.withWMinusScale(bad), "withWMinusScale " + bad);
        }
        assertEquals(0.0, Options.OFF.withWMinusScale(0).wMinusScale(), "zero is allowed");
    }

    @Test
    void optionsTextIsUnchangedAtOneAndNamesTheScaleOtherwiseSoRunFingerprintsStillMatch() {
        assertEquals("Options[hV2Scale=1.0, reflect=false, symmetrisedW=false]", Options.OFF.toString());
        assertEquals("Options[hV2Scale=1.0, reflect=false, symmetrisedW=false]", Options.OFF.withWMinusScale(1).toString(),
                     "the literal of the committed run records");
        assertEquals("Options[hV2Scale=1.0, reflect=true, symmetrisedW=false]",
                     new Options(1, true, false).withWMinusScale(1).toString());
        assertEquals("Options[hV2Scale=1.0, reflect=false, symmetrisedW=false, tPlusV1Scale=0.8, hV1Scale=1.0]",
                     Options.OFF.withTPlusV1Scale(.8).withWMinusScale(1).toString(), "the five-switch text of the RDR-097 records");
        var w = Options.OFF.withWMinusScale(.2).toString();
        assertEquals("Options[hV2Scale=1.0, reflect=false, symmetrisedW=false, wMinusScale=0.2]", w);
        assertEquals("Options[hV2Scale=1.0, reflect=false, symmetrisedW=false, tPlusV1Scale=0.8, hV1Scale=1.0, wMinusScale=0.2]",
                     Options.OFF.withTPlusV1Scale(.8).withWMinusScale(.2).toString());
        assertFalse(w.equals(Options.OFF.toString()), "a switch that is on changes the fingerprint");
        assertFalse(Options.OFF.withWMinusScale(.2).toString().equals(Options.OFF.withWMinusScale(.3).toString()));
    }

    // ---------------------------------------------------------------- the kernels

    /** Every tap of {@code a} times {@code scale}: what the switch must give, from the printed taps. */
    static Tap[] times(Tap[] a, double scale) {
        var out = new Tap[a.length];
        for (int i = 0; i < a.length; i++) out[i] = new Tap(a[i].da(), a[i].db(), a[i].w() * scale);
        return out;
    }

    static void assertWMinusIsScaledAndEverythingElseIsNot(Options printedOpts, double scale) {
        var printed = lattice(printedOpts);
        var scaled = lattice(printedOpts.withWMinusScale(scale));
        int kernels = 0;
        for (int area = 0; area < 2; area++) {
            var p = area == 0 ? printed.v1 : printed.v2;
            var q = area == 0 ? scaled.v1 : scaled.v2;
            String name = area == 0 ? "V1" : "V2";
            for (int r = 0; r < 2; r++) for (int k = 0; k < 2; k++) {
                assertTrue(p.wMinus[r][k].length > 20, name + " W-[" + r + "][" + k + "] taps " + p.wMinus[r][k].length);
                assertArrayEquals(times(p.wMinus[r][k], scale), q.wMinus[r][k], name + " W-[" + r + "][" + k + "] at " + scale);
                assertArrayEquals(p.wPlus[r][k], q.wPlus[r][k], name + " W+[" + r + "][" + k + "] is bit for bit as it was");
                kernels++;
            }
            for (int k = 0; k < 2; k++) assertArrayEquals(p.h[k], q.h[k], name + " H is bit for bit as it was");
            for (int r = 0; r < 2; r++) assertArrayEquals(p.tPlus[r], q.tPlus[r], 0, name + " T+ is bit for bit as it was");
        }
        assertEquals(8, kernels, "four r-k pairs in each of two areas");
    }

    /** The nonzero entries of a raw kernel as taps, row-major, the way the data gives them (centre of the square at tap 0, 0). */
    static Tap[] rawTaps(double[] w, int n) {
        var out = new java.util.ArrayList<Tap>();
        int c = n / 2;
        for (int a = 0; a < n; a++) for (int b = 0; b < n; b++) if (w[a * n + b] != 0) out.add(new Tap(a - c, b - c, w[a * n + b]));
        return out.toArray(Tap[]::new);
    }

    /** A quarter turn written here, not taken from the build path: element (a, b) goes to (n - 1 - b, a). */
    static double[] quarterTurn(double[] w, int n) {
        var out = new double[n * n];
        for (int a = 0; a < n; a++) for (int b = 0; b < n; b++) out[(n - 1 - b) * n + a] = w[a * n + b];
        return out;
    }

    /**
     * Independent of the scaled build path: at a scale of 1 every W- tap of V1 and V2 is the raw value of the data file
     * ({@link LaminartData#kernel}, the reading in force), bit for bit, for all four r-k pairs (the k = 2 kernels are the
     * k = 1 files turned a quarter).
     */
    @Test
    void atAScaleOfOneEveryWMinusTapOfV1AndV2IsTheRawKernelValueFromTheData() {
        var r1 = LaminartData.kernel("w-minus-r1-k1", Bin.CENTRE);
        var r2 = LaminartData.kernel("w-minus-r2-k1", Bin.CENTRE);
        var expect = new Tap[2][2][];
        expect[0][0] = rawTaps(r1.w(), r1.n());
        expect[1][0] = rawTaps(r2.w(), r2.n());
        expect[1][1] = rawTaps(quarterTurn(r1.w(), r1.n()), r1.n());
        expect[0][1] = rawTaps(quarterTurn(r2.w(), r2.n()), r2.n());
        assertTrue(expect[0][0].length > 20 && expect[1][0].length > 20, "the raw kernels have taps");
        for (var opts : new Options[] {Options.OFF, Options.OFF.withWMinusScale(1)}) {
            var eq = lattice(opts);
            for (var area : new LaminartEquations.Area[] {eq.v1, eq.v2}) {
                for (int r = 0; r < 2; r++) for (int k = 0; k < 2; k++) {
                    assertArrayEquals(expect[r][k], area.wMinus[r][k], "W-[" + r + "][" + k + "] at scale 1 is the raw kernel");
                }
            }
        }
    }

    @Test
    void wMinusScaleMultipliesEveryTapOfEveryWMinusKernelInV1AndV2AndLeavesWPlusHAndTPlusBitForBit() {
        assertWMinusIsScaledAndEverythingElseIsNot(Options.OFF, .2);
    }

    @Test
    void withTheSymmetrisedWSwitchOnTheFactorMultipliesTheSymmetrisedKernel() {
        assertWMinusIsScaledAndEverythingElseIsNot(Options.OFF.withSymmetrisedW(true), .2);
        // and the scaled kernel is still its own mirror image
        var eq = lattice(Options.OFF.withSymmetrisedW(true).withWMinusScale(.2));
        for (var area : new LaminartEquations.Area[] {eq.v1, eq.v2}) for (int r = 0; r < 2; r++) for (int k = 0; k < 2; k++) {
            var m = LaminartRdr097SwitchesTest.byCell(area.wMinus[r][k]);
            for (var t : area.wMinus[r][k]) assertEquals(t.w(), LaminartRdr097SwitchesTest.at(m, -t.da(), -t.db()), 0);
        }
    }

    @Test
    void theOtherSwitchesDoNotChangeWhatTheFactorDoesToTheTaps() {
        assertWMinusIsScaledAndEverythingElseIsNot(Options.OFF.withReflect(true).withHV1Scale(.7).withHV2Scale(.9).withTPlusV1Scale(.8), 1.7);
    }

    @Test
    void aFactorOfZeroRemovesTheWMinusTapsAndNothingElse() {
        var printed = lattice(Options.OFF);
        var zero = lattice(Options.OFF.withWMinusScale(0));
        for (int r = 0; r < 2; r++) for (int k = 0; k < 2; k++) {
            assertEquals(0, LaminartRdr097SwitchesTest.mass(zero.v1.wMinus[r][k]), 0);
            assertEquals(0, LaminartRdr097SwitchesTest.mass(zero.v2.wMinus[r][k]), 0);
            assertArrayEquals(printed.v1.wPlus[r][k], zero.v1.wPlus[r][k]);
            assertArrayEquals(printed.v2.wPlus[r][k], zero.v2.wPlus[r][k]);
        }
    }

    @Test
    void theFactorScalesTheInterneuronInhibitionTheCopyComputesFromTheSameState() {
        // eq 19 is linear in the kernel, so W- m from the same m at 0.2 is 0.2 times the printed one (W+ m is built from
        // the m of the end of the step, which the factor moves, so it is not compared here: the kernel test pins W+)
        double[][] wMinus = new double[2][];
        double[] scales = {1, .2};
        for (int j = 0; j < 2; j++) {
            var eq = lattice(Options.OFF.withWMinusScale(scales[j]));
            for (var area : new LaminartEquations.Area[] {eq.v1, eq.v2}) {
                LaminartRdr097SwitchesTest.pokeEdges(area.m, 0, .3);
                LaminartRdr097SwitchesTest.pokeEdges(area.m, N, .2);
            }
            eq.step(.1);
            wMinus[j] = eq.v1.wMinusM.clone();
            assertTrue(LaminartRdr097SwitchesTest.maxDiff(eq.v2.wMinusM, new double[eq.v2.wMinusM.length]) > 0, "V2 is driven too");
        }
        double moved = 0;
        for (int c = 0; c < wMinus[0].length; c++) {
            moved += Math.abs(wMinus[0][c]);
            assertEquals(.2 * wMinus[0][c], wMinus[1][c], 1e-15, "W- m at " + c);
        }
        assertTrue(moved > 0, "the case is not vacuous");
    }

    // ---------------------------------------------------------------- off

    @Test
    void theSwitchSetToOneBuildsTheSameCopyAsTheOptionsThatNameNone() {
        assertEquals(Options.OFF, Options.OFF.withWMinusScale(.2).withWMinusScale(1));
        for (double peak : new double[] {0, .05}) {
            var in = new double[5 * 7];
            for (int i = 0; i < 5; i++) in[i * 7 + 3] = .6;
            var a = new LaminartEquations(5, 7, in, peak, 2, 3, Bin.CENTRE, false, true, Params.PRINTED, Options.OFF);
            var b = new LaminartEquations(5, 7, in, peak, 2, 3, Bin.CENTRE, false, true, Params.PRINTED,
                                          Options.OFF.withWMinusScale(1));
            var c = new LaminartEquations(5, 7, in, peak, 2, 3, Bin.CENTRE, false, true, Params.PRINTED,
                                          new Options(1, false, false, 1, 1, 1));
            var d = new LaminartEquations(5, 7, in, peak, 2, 3, Bin.CENTRE, false);
            for (int s = 0; s < 300; s++) {
                a.step(.1);
                b.step(.1);
                c.step(.1);
                d.step(.1);
            }
            assertArrayEquals(a.state(), b.state(), "peak " + peak);
            assertArrayEquals(a.state(), c.state(), "peak " + peak);
            assertArrayEquals(a.state(), d.state(), "peak " + peak);
            assertEquals(a.maxDxDt, b.maxDxDt, 0);
            assertTrue(a.maxDxDt > 0, "the run moved");
        }
    }

    @Test
    void aFactorThatIsNotOneMovesTheState() {
        var in = new double[5 * 7];
        for (int i = 0; i < 5; i++) in[i * 7 + 3] = .6;
        var a = new LaminartEquations(5, 7, in, .05, 2, 3, Bin.CENTRE, false, true, Params.PRINTED, Options.OFF);
        var b = new LaminartEquations(5, 7, in, .05, 2, 3, Bin.CENTRE, false, true, Params.PRINTED, Options.OFF.withWMinusScale(.2));
        for (int s = 0; s < 300; s++) {
            a.step(.1);
            b.step(.1);
        }
        assertTrue(LaminartRdr097SwitchesTest.maxDiff(a.state(), b.state()) > 1e-6, "the switch has an effect");
    }

    /**
     * Figs 4 and 5, attention on and off, from rest under {@code Spec.RDR096}, built with the switch set to 1, against
     * the committed RDR-096 records: the same comparison as {@link LaminartRdr097InertnessTest}, through the new options
     * path. Readout file and run record as text at nine digits; the saved end state to a relative
     * {@link LaminartRdr097InertnessTest#STATE_REL}. About 30000 to 40000 steps a case.
     */
    @Test
    @Tag("slow")
    void figs4And5FromRestWithTheSwitchSetToOneEqualTheCommittedRecords() {
        var opts = Options.OFF.withWMinusScale(1);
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
            assertEquals(LaminartRdr097InertnessTest.read(centre.resolve(c.name() + ".rest.fp64-run.txt")), record,
                         c.name() + " run record");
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
        System.out.println(String.format(Locale.ROOT, "RDR-098 inertness: %d runs converged; %d state values compared, %d bit-identical",
                                         cases.size(), examined, identical));
    }
}
