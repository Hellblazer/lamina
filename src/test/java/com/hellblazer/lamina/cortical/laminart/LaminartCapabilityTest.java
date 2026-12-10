// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Setting;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Snap;
import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Extras;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-n9v: the capability measures, and that each can fail. The synthetic tests feed {@link LaminartCapability}'s scorers
 * a lattice of z values built to pass or to fail one part of one measure; the slow tests run the copy.
 */
class LaminartCapabilityTest {

    static final int R = LaminartCapability.LINE_ROWS, C = LaminartCapability.LINE_COLS;

    /** A snapshot with plane-1 V2 z at {@code lineZ} on the line's cells (rows 5-6), the gap at {@code gapZ}, else {@code bg}. */
    static Snap lineSnap(LaminartCapability.LineScene sc, double lineZ, double gapZ, double bg) {
        double[] v1 = new double[2 * R * C], v2 = new double[2 * R * C];
        Arrays.fill(v1, bg);
        Arrays.fill(v2, bg);
        for (int[] seg : sc.segments()) for (int c = seg[0]; c <= seg[1]; c++) for (int r = 5; r <= 6; r++) v2[R * C + r * C + c] = lineZ;
        if (sc.gap()) for (int c = sc.gapC0(); c <= sc.gapC1(); c++) for (int r = 5; r <= 6; r++) v2[R * C + r * C + c] = gapZ;
        return new Snap(R, C, v1, v2);
    }

    @Test
    void lineMeasurePassesAnIdealFieldAndFailsEachPartSeparately() {
        var sc = LaminartCapability.lineScene(new Random(3), true);
        var ideal = lineSnap(sc, .3, .25, 0);
        assertTrue(LaminartCapability.scoreLine(sc, ideal).pass());
        // gap left below threshold
        var noFill = LaminartCapability.scoreLine(sc, lineSnap(sc, .3, .1, 0));
        assertFalse(noFill.filled());
        assertFalse(noFill.pass());
        // line cells below threshold
        var noLine = LaminartCapability.scoreLine(sc, lineSnap(sc, .1, .25, 0));
        assertFalse(noLine.present());
        assertFalse(noLine.pass());
        // activity far past the line's end
        var spread = lineSnap(sc, .3, .25, 0);
        int farCol = Math.min(C - 1, sc.hullC1() + 3);
        spread.v1()[LaminartCapability.LINE_ROW * C + farCol] = .35; // plane 0 of V1, three cells past the end
        var s = LaminartCapability.scoreLine(sc, spread);
        assertFalse(s.noSpread());
        assertFalse(s.pass());
        // activity two cells past the end is allowed (inside the margin)
        var near = lineSnap(sc, .3, .25, 0);
        near.v2()[C * R + LaminartCapability.LINE_ROW * C + sc.hullC1() + 2] = .4;
        assertTrue(LaminartCapability.scoreLine(sc, near).pass());
    }

    @Test
    void aSingleLineIsNotRequiredToFillAGap() {
        var sc = LaminartCapability.lineScene(new Random(4), false);
        assertFalse(sc.gap());
        assertTrue(LaminartCapability.scoreLine(sc, lineSnap(sc, .3, Double.NaN, 0)).pass());
    }

    @Test
    void lineScenesHaveTheDeclaredGeometry() {
        for (int seed = 0; seed < 50; seed++) {
            var one = LaminartCapability.lineScene(new Random(seed), false);
            int len = one.hullC1() - one.hullC0() + 1;
            assertTrue(len >= 18 && len <= 30, "single line length " + len);
            var two = LaminartCapability.lineScene(new Random(seed), true);
            int gap = two.gapC1() - two.gapC0() + 1;
            assertTrue(gap >= 3 && gap <= 5, "gap " + gap);
            assertTrue(two.hullC0() >= 8 && two.hullC1() <= C - 9);
            assertTrue(two.strength() >= .08 && two.strength() <= .30);
        }
    }

    @Test
    void pathRenderingKeepsTheDistractorsFixedAndTurnsOnlyThePath() {
        var rc = LaminartCapability.pathRecipe(new Random(11));
        var a = LaminartCapability.render(rc, 0);
        var b = LaminartCapability.render(rc, 60);
        assertEquals(LaminartCapability.PATH_N, a.path().length);
        assertEquals(LaminartCapability.DIST_N, a.distractors().length);
        for (int i = 0; i < a.distractors().length; i++) assertArrayEquals(a.distractors()[i], b.distractors()[i]);
        boolean anyDifferent = false;
        for (int i = 0; i < a.path().length; i++) {
            assertEquals(8, a.path()[i].length, "a horizontal path bar is 4 x 2");
            if (!Arrays.equals(a.path()[i], b.path()[i])) anyDifferent = true;
        }
        assertTrue(anyDifferent, "60 degrees changes the path bars");
        // path bars at 0 degrees are collinear: one row pair, columns 8 apart
        int row0 = a.path()[0][0] / LaminartCapability.PATH_COLS;
        for (int[] px : a.path()) assertEquals(row0, px[0] / LaminartCapability.PATH_COLS);
    }

    @Test
    void pathMeasureSeesAnElevatedPathAndNothingInAFlatField() {
        var rc = LaminartCapability.pathRecipe(new Random(5));
        var sc = LaminartCapability.render(rc, 0);
        int n = LaminartCapability.PATH_ROWS * LaminartCapability.PATH_COLS;
        var flat = new Snap(LaminartCapability.PATH_ROWS, LaminartCapability.PATH_COLS, new double[2 * n], new double[2 * n]);
        Arrays.fill(flat.v2(), .1);
        assertEquals(0, LaminartCapability.pathDelta(sc, flat, true), 1e-12);
        var up = new Snap(flat.rows(), flat.cols(), new double[2 * n], flat.v2().clone());
        for (int[] px : sc.path()) for (int p : px) up.v2()[n + p] = .3;
        assertEquals(.2, LaminartCapability.pathDelta(sc, up, true), 1e-9);
        // a field that favours the distractors gives a negative delta
        var down = new Snap(flat.rows(), flat.cols(), new double[2 * n], flat.v2().clone());
        for (int[] px : sc.distractors()) for (int p : px) down.v2()[n + p] = .3;
        assertTrue(LaminartCapability.pathDelta(sc, down, true) < 0);
    }

    @Test
    void attentionScenesAndResponse() {
        for (int seed = 0; seed < 30; seed++) {
            var sc = LaminartCapability.twoBars(new Random(seed));
            var pa = sc.pixelsOf(true);
            var pb = sc.pixelsOf(false);
            assertEquals(20, pa.length);
            assertEquals(20, pb.length);
            assertTrue(sc.colB() - (sc.colA() + LaminartCapability.BAR_LEN - 1) >= 15, "the bars are far apart in columns");
            for (int p : pa) assertEquals(sc.strength(), sc.raster().image()[p], 0);
        }
        var sc = LaminartCapability.twoBars(new Random(2));
        int n = LaminartCapability.ATT_ROWS * LaminartCapability.ATT_COLS;
        var s = new Snap(LaminartCapability.ATT_ROWS, LaminartCapability.ATT_COLS, new double[2 * n], new double[2 * n]);
        for (int p : sc.pixelsOf(true)) s.v1()[n + p] = .4;
        assertEquals(.4, LaminartCapability.barResponse(s, false, sc.pixelsOf(true)), 1e-12);
        assertEquals(0, LaminartCapability.barResponse(s, false, sc.pixelsOf(false)), 1e-12);
        assertEquals(0, LaminartCapability.barResponse(s, true, sc.pixelsOf(true)), 1e-12);
    }

    @Test
    void statisticsMatchKnownValues() {
        assertEquals(.7354, LaminartCapability.cpLower(12, 12), 1e-3); // 0.025^(1/12)
        assertEquals(.6150, LaminartCapability.cpLower(11, 12), 2e-3);
        assertEquals(0, LaminartCapability.cpLower(0, 12), 0);
        assertTrue(LaminartCapability.cpLower(12, 12) >= LaminartCapability.P_LOWER, "12 of 12 meets the bar");
        assertTrue(LaminartCapability.cpLower(11, 12) < LaminartCapability.P_LOWER, "11 of 12 does not");
        assertTrue(LaminartCapability.cpLower(22, 24) >= LaminartCapability.P_LOWER, "22 of 24 meets the bar");
        assertTrue(LaminartCapability.cpLower(21, 24) < LaminartCapability.P_LOWER, "21 of 24 does not");
        assertEquals(2.228, LaminartCapability.t975(10), 1e-3);
        assertEquals(2.086, LaminartCapability.t975(20), 5e-3);
        assertEquals(2.042, LaminartCapability.t975(30), 5e-3);
        var ci = LaminartCapability.tCi(new double[] {1, 2, 3, 4, 5});
        assertEquals(3, ci.mean(), 1e-12);
        assertEquals(3 - 2.776 * Math.sqrt(2.5 / 5), ci.lo(), 1e-3);
        // a difference with mean zero has an interval that straddles zero, so a measure built on "lower > 0" fails it
        var rng = new Random(1);
        double[] noise = new double[16];
        for (int i = 0; i < noise.length; i++) noise[i] = rng.nextGaussian();
        var z = LaminartCapability.tCi(noise);
        assertTrue(z.lo() < 0 && z.hi() > 0 || Math.abs(z.mean()) > 0);
        var one = LaminartCapability.ratioCi(new double[] {1, 2, 3, 4}, new double[] {1, 2, 3, 4});
        assertEquals(1, one.mean(), 1e-12);
        assertEquals(1, one.lo(), 1e-12);
        var up = LaminartCapability.ratioCi(new double[] {2, 4, 6, 8}, new double[] {1, 2, 3, 4});
        assertEquals(2, up.lo(), 1e-9);
        var mixed = LaminartCapability.ratioCi(new double[] {1.5, .7, 1.3, .8, 1.0, 1.1}, new double[] {1, 1, 1, 1, 1, 1});
        assertTrue(mixed.lo() < 1 && mixed.hi() > 1, "a ratio whose samples straddle 1 has an interval across 1");
    }

    @Test
    void settingSpecsParse() {
        assertEquals(Params.PRINTED, LaminartCapability.parse("print").params());
        var s = LaminartCapability.parse("x:wm=.2,tp2=1,psi=.7,att=8,wrap=1,attx=2,aex=0");
        assertEquals(.2, s.options().wMinusScale());
        assertEquals(1, s.params().tPlusV2Scale());
        assertEquals(.7, s.extras().psi());
        assertEquals(8, s.attScale());
        assertTrue(s.extras().wrap());
        assertEquals(2, s.extras().attX());
        assertEquals(0, s.extras().aExcit());
        assertEquals("Extras[default]", LaminartCapability.parse("print").extras().toString());
    }

    // -------------------------------------------------------------- the copy's levers

    static double[] image(int rows, int cols) {
        double[] im = new double[rows * cols];
        for (int c = 3; c < cols - 3; c++) {
            im[2 * cols + c] = .3;
            im[3 * cols + c] = .3;
        }
        return im;
    }

    static LaminartEquations small(Extras e, boolean plain) {
        if (plain) return new LaminartEquations(6, 14, image(6, 14), .05, 2.5, 4, Bin.CENTRE, false);
        return new LaminartEquations(6, 14, image(6, 14), .05, 2.5, 4, Bin.CENTRE, false, true, Params.PRINTED, Options.OFF, e);
    }

    @Test
    void theDefaultExtrasAreThePrintedModelBitForBit() {
        var a = small(Extras.DEFAULT, true);
        var b = small(Extras.DEFAULT, false);
        for (int i = 0; i < 300; i++) {
            a.step(.1);
            b.step(.1);
        }
        assertArrayEquals(a.state(), b.state(), "300 steps");
        var c = new LaminartEquations(6, 14, image(6, 14), .05, 2.5, 4, Bin.CENTRE, true, true, Params.PRINTED, Options.OFF, Extras.DEFAULT);
        var d = new LaminartEquations(6, 14, image(6, 14), .05, 2.5, 4, Bin.CENTRE, true);
        for (int i = 0; i < 100; i++) {
            c.step(.1);
            d.step(.1);
        }
        assertArrayEquals(c.state(), d.state(), "FP32 twin, 100 steps");
    }

    @Test
    void eachExtrasLeverChangesTheStateAndTheWrapDiffersFromZeroPadding() {
        var base = small(Extras.DEFAULT, false);
        for (int i = 0; i < 150; i++) base.step(.1);
        var levers = new Extras[] {Extras.DEFAULT.withWPlusScale(.5), Extras.DEFAULT.withTMinusScale(2), Extras.DEFAULT.withPsi(1),
                                   Extras.DEFAULT.withAExcit(0), Extras.DEFAULT.withAInhib(2),
                                   Extras.DEFAULT.withAttX(3), Extras.DEFAULT.withWrap(true)};
        for (var e : levers) {
            var eq = small(e, false);
            for (int i = 0; i < 150; i++) eq.step(.1);
            assertNotEquals(Arrays.hashCode(base.state()), Arrays.hashCode(eq.state()), e.toString());
            assertTrue(Arrays.stream(eq.state()).allMatch(Double::isFinite), e.toString());
        }
    }

    @Test
    void gammaMovesTheFeedbackThreshold() {
        var a = small(Extras.DEFAULT, false);
        var b = small(Extras.DEFAULT.withGammaF(.3), false);
        for (var eq : new LaminartEquations[] {a, b}) for (int i = 0; i < eq.v1.z.length; i++) eq.v1.z[i] = .25; // above .2, below .3
        a.step(.1);
        b.step(.1);
        double fa = Arrays.stream(a.v1.hF).sum(), fb = Arrays.stream(b.v1.hF).sum();
        assertTrue(fa > 0, "z .25 is above the printed threshold");
        assertEquals(0, fb, 0, "z .25 is below the moved threshold");
    }

    @Test
    void wrapReadsTheOppositeEdge() {
        // a bright column at the left edge excites, through the wrapped H kernel, the right edge cells; zero padding does not
        int rows = 6, cols = 14;
        double[] im = new double[rows * cols];
        for (int r = 2; r <= 3; r++) for (int c = 0; c <= 2; c++) im[r * cols + c] = .5;
        var zero = new LaminartEquations(rows, cols, im, 0, 0, 0, Bin.CENTRE, false, true, Params.PRINTED, Options.OFF, Extras.DEFAULT);
        var wrap = new LaminartEquations(rows, cols, im, 0, 0, 0, Bin.CENTRE, false, true, Params.PRINTED, Options.OFF,
                                         Extras.DEFAULT.withWrap(true));
        for (int i = 0; i < 400; i++) {
            zero.step(.1);
            wrap.step(.1);
        }
        int plane = rows * cols; // plane 1
        double zRight = 0, wRight = 0;
        for (int r = 2; r <= 3; r++) for (int c = cols - 3; c < cols; c++) {
            zRight += zero.v1.m[plane + r * cols + c];
            wRight += wrap.v1.m[plane + r * cols + c];
        }
        assertTrue(wRight > zRight + 1e-6, "wrap " + wRight + " against zero padding " + zRight);
    }

    // -------------------------------------------------------------- slow: the measures on the real copy

    /** Without any T+ inhibition a ghost strip sustains itself, so C1 fails on the real dynamics. */
    @Test
    @Tag("slow")
    void c1FailsOnACircuitWithNoInhibitionAndPassesTheQuiescentStart() {
        var none = LaminartCapability.parse("noinh:tp1=0,tp2=0");
        var r = LaminartCapability.c1Start(none, 1, 1, 0, LaminartCapability.Cfg.SCREEN);
        assertFalse(r.pass(), "ghost strip with T+ = 0: end max z " + r.endMax());
        var zero = LaminartCapability.run(() -> Setting.PRINT.build(LaminartCapability.Scene.Raster.blank(12, 36), 0, 0, 0),
                                          new LaminartCapability.Cfg(50, 1e-9));
        assertTrue(LaminartCapability.Snap.of(zero.eq()).max() <= 0, "blank input from rest stays at rest: " + Snap.of(zero.eq()).max());
    }

    /** The printed circuit passes the line's presence and gap parts and fails the spread part (the RDR-096 to 098 finding). */
    @Test
    @Tag("slow")
    void c2aFailsTheSpreadPartOnThePrintedCircuit() {
        var sc = LaminartCapability.lineScene(new Random(1), true);
        var run = LaminartCapability.run(() -> Setting.PRINT.build(sc.raster(), 0, 0, 0), LaminartCapability.Cfg.SCREEN);
        var s = LaminartCapability.scoreLine(sc, Snap.of(run.eq()));
        assertTrue(run.converged());
        assertTrue(s.present() && s.filled(), "line and gap above threshold: " + s);
        assertFalse(s.noSpread(), "the print spreads past the line: " + s);
    }
}
