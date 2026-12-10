// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Ci;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Snap;
import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.El;
import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.Geo;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** lamina-79q: the redrawn C2b stimulus and measure (no circuit). */
class LaminartC2bRedrawTest {

    private static final Geo[] GEOS = {LaminartC2bRedraw.DOUBLED, LaminartC2bRedraw.ORIGINAL};

    @Test
    void everyElementHasTheSameSummedLuminanceAtEveryAngle() {
        for (Geo g : GEOS) for (double deg = 0; deg <= 180; deg += 7.5) {
            var p = LaminartC2bRedraw.patch(g, new El(g.rows() / 2, g.cols() / 2 + .3, deg), .2);
            assertEquals(.2 * g.area(), p.sum(), 1e-12, g.name() + " angle " + deg);
        }
    }

    @Test
    void anglesZeroFifteenThirtyFortyFiveSixtyGiveDistinctPixelPatterns() {
        double[] angles = {0, 15, 30, 45, 60};
        for (Geo g : GEOS) {
            double[][] im = new double[angles.length][];
            for (int a = 0; a < angles.length; a++) {
                im[a] = new double[g.rows() * g.cols()];
                var p = LaminartC2bRedraw.patch(g, new El(g.rows() / 2, g.cols() / 2, angles[a]), .2);
                for (int i = 0; i < p.px().length; i++) im[a][p.px()[i]] = p.lum()[i];
            }
            for (int a = 0; a < angles.length; a++) for (int b = a + 1; b < angles.length; b++) {
                double m = 0;
                for (int i = 0; i < im[a].length; i++) m = Math.max(m, Math.abs(im[a][i] - im[b][i]));
                assertTrue(m > .01, g.name() + ": " + angles[a] + " and " + angles[b] + " differ by " + m);
            }
        }
    }

    @Test
    void aHorizontalBarOnPixelEdgesCoversExactlyItsRectangle() {
        for (Geo g : GEOS) {
            var p = LaminartC2bRedraw.patch(g, new El(g.rows() / 2, g.cols() / 2, 0), .2);
            assertEquals((int) g.area(), p.px().length, g.name());
            for (double v : p.lum()) assertEquals(.2, v, 1e-12);
        }
    }

    @Test
    void theOriginalScaleIsTheOldC2bGeometry() {
        var g = LaminartC2bRedraw.ORIGINAL;
        assertEquals(LaminartCapability.PATH_ROWS, g.rows());
        assertEquals(LaminartCapability.PATH_COLS, g.cols());
        assertEquals(LaminartCapability.PATH_SPACING, g.spacing());
        assertEquals(LaminartCapability.DIST_N, g.distN());
        assertEquals(LaminartCapability.ELEM_HALF_LEN, g.halfLen());
        assertEquals(LaminartCapability.ELEM_HALF_THICK, g.halfThick());
        assertEquals(5.0, g.minDist());
        assertEquals(LaminartCapability.PATH_N, LaminartC2bRedraw.PATH_N);
        // the redraw is half the 40 x 96 picture in every length
        var d = LaminartC2bRedraw.DOUBLED;
        assertEquals(d.rows(), 2 * g.rows());
        assertEquals(d.spacing(), 2 * g.spacing());
        assertEquals(d.shift(), 2 * g.shift());
        assertEquals(d.minDist(), 2 * g.minDist());
        assertEquals(4, g.spacing() - 2 * g.halfLen()); // end-to-end gap 4, inside the W+ reach (6)
        assertTrue(g.spacing() - 2 * g.halfLen() <= LaminartData.kernel("w-plus-r1-k1", LaminartData.Bin.CENTRE).n() / 2);
    }

    @Test
    void theStaggeredArmMovesPathElementsByWholeRowsAndChangesNothingElse() {
        for (Geo g : GEOS) for (int seed = 0; seed < 10; seed++) {
            var rc = LaminartC2bRedraw.recipe(g, new Random(seed));
            assertTrue(rc.distractors().length >= 1);
            for (double beta : LaminartC2bRedraw.BETAS) {
                var a = LaminartC2bRedraw.render(g, rc, beta, false);
                var b = LaminartC2bRedraw.render(g, rc, beta, true);
                for (int e = 0; e < LaminartC2bRedraw.PATH_N; e++) {
                    int shift = (int) (rc.staggered()[e].row() - rc.path()[e].row()) * g.cols();
                    assertEquals(0, rc.staggered()[e].col() - rc.path()[e].col());
                    assertEquals(a.path()[e].px().length, b.path()[e].px().length);
                    for (int k = 0; k < a.path()[e].px().length; k++) assertEquals(a.path()[e].px()[k] + shift, b.path()[e].px()[k]);
                    assertArrayEquals(a.path()[e].lum(), b.path()[e].lum());
                }
                for (int d = 0; d < a.distractors().length; d++) {
                    assertArrayEquals(a.distractors()[d].px(), b.distractors()[d].px());
                    assertArrayEquals(a.distractors()[d].lum(), b.distractors()[d].lum());
                }
            }
        }
    }

    @Test
    void elementsNeverLeaveTheImageOrShareAPixel() {
        for (Geo g : GEOS) for (int seed = 0; seed < 200; seed++) {
            var rc = LaminartC2bRedraw.recipe(g, new Random(seed));
            for (double beta : LaminartC2bRedraw.BETAS) for (boolean stag : new boolean[] {false, true}) LaminartC2bRedraw.render(g, rc, beta, stag);
        }
        assertThrows(IllegalArgumentException.class, () -> LaminartC2bRedraw.patch(new El(2, 48, 90), .2));
        assertThrows(IllegalArgumentException.class, () -> LaminartC2bRedraw.patch(LaminartC2bRedraw.ORIGINAL, new El(1, 24, 90), .2));
    }

    @Test
    void theResponseWeightsPixelsByLuminance() {
        var p = LaminartC2bRedraw.patch(new El(20, 48, 30), .2);
        int n = LaminartC2bRedraw.ROWS * LaminartC2bRedraw.COLS;
        var v2 = new double[2 * n];
        var s = new Snap(LaminartC2bRedraw.ROWS, LaminartC2bRedraw.COLS, new double[2 * n], v2);
        for (int px : p.px()) v2[px] = .3;
        assertEquals(.3, LaminartC2bRedraw.response(s, true, p), 1e-12);
        assertEquals(0, LaminartC2bRedraw.response(s, false, p), 1e-12);
        for (int px : p.px()) v2[n + px] = .5; // plane 1 larger
        assertEquals(.5, LaminartC2bRedraw.response(s, true, p), 1e-12);
    }

    @Test
    void theVerdictNeedsAllThreeIntervalsAboveZero() {
        var up = new Ci(1, .5, 1.5, 12);
        var straddle = new Ci(0, -.5, .5, 12);
        var down = new Ci(-1, -1.5, -.5, 12);
        assertEquals(1, LaminartC2bRedraw.verdict(new Ci[] {up, up, up}));
        assertEquals(0, LaminartC2bRedraw.verdict(new Ci[] {up, up, straddle}));
        assertEquals(-1, LaminartC2bRedraw.verdict(new Ci[] {up, down, straddle}));
        // intervals: gain(0), gain(0)-gain(30), gain(30)-gain(60) from columns 0..2
        var res = List.of(new double[] {3, 2, 1}, new double[] {5, 3, 1}, new double[] {4, 2, 0});
        var c = LaminartC2bRedraw.intervals(res, 0);
        assertEquals(4, c[0].mean(), 1e-12);
        assertEquals(5. / 3, c[1].mean(), 1e-12);
        assertEquals(5. / 3, c[2].mean(), 1e-12);
        assertFalse(Arrays.stream(c).anyMatch(x -> Double.isNaN(x.mean())));
    }
}
