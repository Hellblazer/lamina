// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.El;
import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.Geo;
import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.Recipe;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-ucl: the c2b4 stimulus ({@link LaminartC2b4}), no circuit loop. Each property the redesign promises is pinned: the element's
 * orientation tuning at K = 2 and K = 12 on the production front end (and, at K = 12, against eqs 1 to 4 and 8 to 12 evaluated in the
 * continuum, {@link ContinuumFrontEnd}), equal retinal drive at every angle and sub-pixel phase, random phases, and no shared footprint cell.
 */
class LaminartC2b4Test {

    /** A canvas big enough for one bar and its footprint at any angle, for the tuning tests (the K = 12 front end's matrices grow with the lattice). */
    private static final Geo SMALL = new Geo("c2b4 24x24 test", 24, 24, 0, 0, 6, .5, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, true, true);

    private static final double[] TUNED_ANGLES = {0, 15, 30, 45, 60, 75, 90, -15, -30, -45, -60, -75};

    // ------------------------------------------------------------------ the element

    @Test
    void theElementIsTwelveLongAndOneThick() {
        var g = LaminartC2b4.GEO;
        assertEquals(6, g.halfLen());
        assertEquals(.5, g.halfThick());
        var c = LaminartC2b4.coverage(g, new El(20.5, 48, 0)); // pixel-aligned
        assertEquals(12, c.px().length);
        for (double v : c.cov()) assertEquals(1, v, 0);
        assertTrue(g.phased());
        assertEquals("c2b4", g.measure());
    }

    // ------------------------------------------------------------------ orientation tuning

    /** C of eq 12 at K planes summed over the element's footprint, by plane, on the production front end. */
    private static double[] byPlane(int k, El e) {
        var lat = new LaminartLattice(SMALL.rows(), SMALL.cols(), k);
        return byPlane(lat, new LaminartFrontEnd(lat, 1), e);
    }

    private static double[] byPlane(LaminartLattice lat, LaminartFrontEnd f, El e) {
        int n = lat.planeCells(), k = lat.orientations();
        var cv = LaminartC2b4.coverage(SMALL, e);
        float[] im = new float[n], up = new float[n], um = new float[n], v = new float[2 * n], c = new float[lat.cells()];
        for (int i = 0; i < cv.px().length; i++) im[cv.px()[i]] = (float) (.2 * cv.cov()[i]);
        f.retina(im, 0, up, um, 0);
        for (int i = 0; i < n; i++) {
            v[i] = up[i] / (1 + up[i]);
            v[n + i] = um[i] / (1 + um[i]);
        }
        f.simpleCells(v, 0, n, c, 0);
        int[] fp = ElementFootprint.of(SMALL.rows(), SMALL.cols(), cv.px());
        double[] by = new double[k];
        for (int p = 0; p < k; p++) for (int cell : fp) by[p] += c[p * n + cell];
        return by;
    }

    /** The plane whose offset axis is the element's normal: the element's own plane at K planes (the nearest one when none is exact). */
    static int ownPlane(int k, double deg) { return Math.floorMod((int) Math.round((deg + 90) / (180. / k)), k); }

    private static double margin(double[] by, int own) {
        double other = 0;
        for (int p = 0; p < by.length; p++) if (p != own) other = Math.max(other, by[p]);
        return by[own] / other;
    }

    /** K = 2: the element is tuned at every angle and every sub-pixel phase: its own (nearest) plane leads the other by at least 1.2 (0.3 or more above it at 30 and 60 degrees). */
    @Test
    void atTwoPlanesTheElementPeaksOnItsOwnPlaneAtEveryAngleAndPhase() {
        var lat = new LaminartLattice(SMALL.rows(), SMALL.cols(), 2);
        var f = new LaminartFrontEnd(lat, 1);
        var rng = new Random(5);
        for (double deg : TUNED_ANGLES) {
            if (Math.abs(deg) == 45) continue; // equidistant from both planes
            double worst = Double.POSITIVE_INFINITY;
            for (int p = 0; p < 12; p++) {
                double[] by = byPlane(lat, f, new El(12 + rng.nextDouble(), 12 + rng.nextDouble(), deg));
                worst = Math.min(worst, margin(by, ownPlane(2, deg)));
            }
            assertTrue(worst >= 1.2, "K = 2, " + deg + " degrees: own plane over the other " + worst);
        }
    }

    /**
     * K = 12: the production front end's footprint-summed response is largest on the element's own plane at every angle (15 degree steps, both
     * signs) and every phase tried, by at least 5% over the best other plane. The old 4 x 2 element was not: its own plane led in 11 of 24 phases at 0 degrees
     * (the probe in RDR-101 Step 4).
     */
    @Test
    void atTwelvePlanesTheElementPeaksOnItsOwnPlaneAtEveryAngleAndPhase() {
        var lat = new LaminartLattice(SMALL.rows(), SMALL.cols(), 12);
        var f = new LaminartFrontEnd(lat, 1);
        var rng = new Random(6);
        var sb = new StringBuilder();
        for (double deg : TUNED_ANGLES) {
            double worst = Double.POSITIVE_INFINITY;
            for (int p = 0; p < 12; p++) {
                double[] by = byPlane(lat, f, new El(12 + rng.nextDouble(), 12 + rng.nextDouble(), deg));
                worst = Math.min(worst, margin(by, ownPlane(12, deg)));
            }
            sb.append(String.format(Locale.ROOT, " %+.0f:%.3f", deg, worst));
            assertTrue(worst >= 1.05, "K = 12, " + deg + " degrees: own plane over the best other " + worst);
        }
        System.out.println("K = 12 production front end, worst own-plane margin over 12 phases by angle:" + sb);
    }

    /** The 4 x 2 element of c2b3 has no such tuning: at 0 degrees its own plane leads in under 3/4 of the phases (here: fewer than 20 of 24). */
    @Test
    void theOldFourByTwoElementDoesNotPeakOnItsOwnPlane() {
        var old = new Geo("c2b3-bar 24x24", 24, 24, 0, 0, 2, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, false, true);
        var lat = new LaminartLattice(24, 24, 12);
        var f = new LaminartFrontEnd(lat, 1);
        var rng = new Random(6);
        int hit = 0;
        for (int p = 0; p < 24; p++) {
            var cv = LaminartC2b4.coverage(old, new El(12 + rng.nextDouble(), 12 + rng.nextDouble(), 0));
            int n = lat.planeCells();
            float[] im = new float[n], up = new float[n], um = new float[n], v = new float[2 * n], c = new float[lat.cells()];
            for (int i = 0; i < cv.px().length; i++) im[cv.px()[i]] = (float) (.2 * cv.cov()[i]);
            f.retina(im, 0, up, um, 0);
            for (int i = 0; i < n; i++) {
                v[i] = up[i] / (1 + up[i]);
                v[n + i] = um[i] / (1 + um[i]);
            }
            f.simpleCells(v, 0, n, c, 0);
            int[] fp = ElementFootprint.of(24, 24, cv.px());
            double[] by = new double[12];
            for (int k = 0; k < 12; k++) for (int cell : fp) by[k] += c[k * n + cell];
            if (margin(by, 6) > 1) hit++;
        }
        assertTrue(hit < 20, "the 4 x 2 bar's own plane led in " + hit + " of 24 phases");
    }

    /**
     * K = 12 against the continuum (eqs 1 to 4 and 8 to 12 in double at h = 1/16, no lattice): at 15 to 75 degrees the continuum's footprint-summed
     * response peaks on the own plane at every phase tried with a margin of at least 1.25, and the lattice front end's peak is the same plane, at a lower
     * absolute level (the lattice's known sub-cell shortfall: 0.52 to 0.76 of the continuum's footprint total over these draws). At 0 and 90 degrees the continuum's peak
     * is the own plane on average (mean margin about 1.28) and not at every phase (18 of 24 phases at 0 degrees in the RDR's probe), which this test does
     * not assert; it prints the numbers.
     */
    @Test
    void atTwelvePlanesTheContinuumPutsTheObliquePeaksOnTheSamePlanes() {
        var lat = new LaminartLattice(SMALL.rows(), SMALL.cols(), 12);
        var f = new LaminartFrontEnd(lat, 1);
        var cont = new ContinuumFrontEnd();
        int[] all = new int[12];
        for (int p = 0; p < 12; p++) all[p] = p;
        var rng = new Random(7);
        for (double deg : new double[] {0, 15, 30, 60, 75, 90}) {
            double worstC = Double.POSITIVE_INFINITY, meanC = 0, ratioMin = Double.POSITIVE_INFINITY, ratioMax = 0;
            int phases = deg % 90 == 0 ? 6 : 3, hitLat = 0;
            for (int p = 0; p < phases; p++) {
                double cy = 12 + rng.nextDouble(), cx = 12 + rng.nextDouble();
                var e = new El(cy, cx, deg);
                double[] byL = byPlane(lat, f, e);
                int[] fp = ElementFootprint.of(SMALL.rows(), SMALL.cols(), LaminartC2b4.coverage(SMALL, e).px());
                double[][] cc = cont.c(cy, cx, deg, SMALL.halfLen(), SMALL.halfThick(), .2, SMALL.cols(), fp, all);
                double[] byC = new double[12];
                double totL = 0, totC = 0;
                for (int k = 0; k < 12; k++) {
                    for (double x : cc[k]) byC[k] += x;
                    totL += byL[k];
                    totC += byC[k];
                }
                int own = ownPlane(12, deg);
                worstC = Math.min(worstC, margin(byC, own));
                meanC += margin(byC, own) / phases;
                if (margin(byL, own) > 1) hitLat++;
                ratioMin = Math.min(ratioMin, totL / totC);
                ratioMax = Math.max(ratioMax, totL / totC);
            }
            System.out.printf(Locale.ROOT, "continuum, %2.0f degrees: own-plane margin worst %.3f mean %.3f; lattice own plane leads in %d of %d; lattice / continuum total %.3f to %.3f%n", deg, worstC, meanC, hitLat, phases, ratioMin, ratioMax);
            assertEquals(phases, hitLat, "the lattice front end's peak is the own plane at " + deg);
            assertTrue(ratioMin > .45 && ratioMax < .85, "lattice / continuum total at " + deg + ": " + ratioMin + " to " + ratioMax);
            if (deg % 90 != 0) assertTrue(worstC >= 1.25, "continuum, " + deg + " degrees: own plane over the best other " + worstC);
            else assertTrue(meanC > 1.15, "continuum, " + deg + " degrees: mean margin " + meanC);
        }
    }

    // ------------------------------------------------------------------ equal retinal drive

    private static final double DRIVE_TOLERANCE = 1e-5; // relative; the retina is float, the measured error is under 2e-7

    @Test
    void everyElementAtEveryAngleAndPhaseHasTheSameRetinalDrive() {
        var g = LaminartC2b4.GEO;
        double unit = LaminartC2b4.unit(g);
        var rng = new Random(11);
        double worst = 0, lumLo = Double.POSITIVE_INFINITY, lumHi = 0;
        for (int i = 0; i < 300; i++) {
            double deg = 180 * rng.nextDouble();
            var e = new El(8 + 20 * rng.nextDouble(), 12 + 60 * rng.nextDouble(), deg);
            for (double strength : new double[] {.1, .3}) {
                var p = LaminartC2b4.patch(g, e, strength);
                worst = Math.max(worst, Math.abs(LaminartC2b4.drive(g, p.px(), p.lum()) / (strength * unit) - 1));
                if (strength == .3) {
                    lumLo = Math.min(lumLo, p.sum());
                    lumHi = Math.max(lumHi, p.sum());
                }
            }
        }
        assertTrue(worst < DRIVE_TOLERANCE, "largest relative drive error " + worst);
        assertTrue(lumHi > 1.2 * lumLo, "equal drive is not equal luminance: the summed luminance spans " + lumLo + " to " + lumHi);
    }

    @Test
    void theUnitIsThePixelAlignedBarsDriveAndStrengthScalesItLinearly() {
        var g = LaminartC2b4.GEO;
        var c = LaminartC2b4.coverage(g, new El(20.5, 48, 0));
        double[] lum = new double[12];
        Arrays.fill(lum, 1);
        assertEquals(LaminartC2b4.unit(g), LaminartC2b4.drive(g, c.px(), lum), 1e-4);
        assertEquals(2 * LaminartC2b4.drive(g, c.px(), lum), LaminartC2b4.drive(g, c.px(), new double[] {2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2}), 1e-4, "the retina is linear in the image");
        // a pixel-aligned bar at luminance s is the element of strength s: the scale is 1
        var p = LaminartC2b4.patch(g, new El(20.5, 48, 0), .2);
        for (double v : p.lum()) assertEquals(.2, v, 1e-6);
    }

    /** The retina does not depend on K, so the K = 2 front end that scales the elements scales them for K = 12. */
    @Test
    void theRetinaIsTheSameAtTwoAndTwelvePlanes() {
        var l2 = new LaminartLattice(24, 24, 2);
        var l12 = new LaminartLattice(24, 24, 12);
        var f2 = new LaminartFrontEnd(l2, 1);
        var f12 = new LaminartFrontEnd(l12, 1);
        var cv = LaminartC2b4.coverage(SMALL, new El(12.3, 11.7, 33));
        int n = 24 * 24;
        float[] im = new float[n], a1 = new float[n], a2 = new float[n], b1 = new float[n], b2 = new float[n];
        for (int i = 0; i < cv.px().length; i++) im[cv.px()[i]] = (float) cv.cov()[i];
        f2.retina(im, 0, a1, a2, 0);
        f12.retina(im, 0, b1, b2, 0);
        assertArrayEquals(a1, b1);
        assertArrayEquals(a2, b2);
    }

    // ------------------------------------------------------------------ sub-pixel phase

    @Test
    void elementCentresAreAtRandomSubPixelPhases() {
        var g = LaminartC2b4.GEO;
        int[] pathRow = new int[10], pathCol = new int[10], dRow = new int[10], dCol = new int[10];
        int paths = 0, dists = 0;
        for (int seed = 0; seed < 300; seed++) {
            var rc = LaminartC2bRedraw.recipe(g, LaminartCapability.rng(2001, seed));
            for (var e : rc.path()) {
                pathRow[(int) (10 * (e.row() - Math.floor(e.row())))]++;
                pathCol[(int) (10 * (e.col() - Math.floor(e.col())))]++;
                paths++;
            }
            for (var e : rc.distractors()) {
                dRow[(int) (10 * (e.row() - Math.floor(e.row())))]++;
                dCol[(int) (10 * (e.col() - Math.floor(e.col())))]++;
                dists++;
            }
        }
        for (int d = 0; d < 10; d++) {
            for (int[] h : new int[][] {pathRow, pathCol}) assertTrue(h[d] > .6 * paths / 10 && h[d] < 1.4 * paths / 10, "path phase decile " + d + ": " + h[d] + " of " + paths);
            for (int[] h : new int[][] {dRow, dCol}) assertTrue(h[d] > .6 * dists / 10 && h[d] < 1.4 * dists / 10, "distractor phase decile " + d + ": " + h[d] + " of " + dists);
        }
    }

    @Test
    void theSameBarAtTwoPhasesIsTwoDifferentRasters() {
        var g = LaminartC2b4.GEO;
        var a = LaminartC2b4.patch(g, new El(20.5, 48, 0), .2);
        var b = LaminartC2b4.patch(g, new El(20.0, 48, 0), .2); // straddling two rows: 24 pixels at half coverage
        assertEquals(12, a.px().length);
        assertEquals(24, b.px().length);
    }

    // ------------------------------------------------------------------ footprints

    @Test
    void noTwoElementsOfOnePictureShareAFootprintCell() {
        var g = LaminartC2b4.GEO;
        int pictures = 0, fewest = Integer.MAX_VALUE;
        for (int seed = 0; seed < 120; seed++) {
            Recipe rc = LaminartC2bRedraw.recipe(g, LaminartCapability.rng(2001, seed));
            fewest = Math.min(fewest, rc.distractors().length);
            for (double beta : LaminartC2bRedraw.BETAS) for (boolean stag : new boolean[] {false, true}) {
                var st = LaminartC2bRedraw.render(g, rc, beta, stag);
                int np = st.path().length;
                int[][] px = new int[np + st.distractors().length][];
                for (int e = 0; e < px.length; e++) px[e] = e < np ? st.path()[e].px() : st.distractors()[e - np].px();
                assertEquals(0, ElementFootprint.shared(g.rows(), g.cols(), px), "seed " + seed + " beta " + beta + (stag ? " staggered" : " collinear"));
                int[][] kept = ElementFootprint.exclusive(g.rows(), g.cols(), px);
                for (int e = 0; e < px.length; e++) assertEquals(ElementFootprint.of(g.rows(), g.cols(), px[e]).length, kept[e].length, "each element keeps its whole footprint");
                pictures++;
            }
        }
        assertEquals(120 * 6, pictures);
        assertTrue(fewest >= 8, "distractors placed per stimulus, at least " + fewest);
    }

    @Test
    void everyElementsWholeFootprintIsInsideTheCanvas() {
        var g = LaminartC2b4.GEO;
        for (int seed = 0; seed < 60; seed++) {
            var rc = LaminartC2bRedraw.recipe(g, LaminartCapability.rng(2001, seed));
            for (boolean stag : new boolean[] {false, true}) for (double beta : LaminartC2bRedraw.BETAS) {
                var st = LaminartC2bRedraw.render(g, rc, beta, stag);
                for (var grp : new LaminartC2bRedraw.Patch[][] {st.path(), st.distractors()}) for (var p : grp) {
                    assertTrue(LaminartC2b4.inside(g, p.px()));
                    assertEquals(footprintSize(g, p.px()), ElementFootprint.of(g.rows(), g.cols(), p.px()).length, "no footprint cell is clipped by the border");
                }
            }
        }
    }

    /** The unclipped footprint size: the pixels dilated by one cell on an unbounded grid. */
    private static int footprintSize(Geo g, int[] px) {
        var cells = new java.util.HashSet<Long>();
        for (int p : px) for (int dr = -1; dr <= 1; dr++) for (int dc = -1; dc <= 1; dc++) cells.add((long) (p / g.cols() + dr) * 100000 + (p % g.cols() + dc));
        return cells.size();
    }

    @Test
    void theStaggeredArmIsTheCollinearArmMovedByWholeRowsAndTheDistractorsAreUnchanged() {
        var g = LaminartC2b4.GEO;
        for (int seed = 0; seed < 40; seed++) {
            var rc = LaminartC2bRedraw.recipe(g, LaminartCapability.rng(2001, seed));
            for (double beta : LaminartC2bRedraw.BETAS) {
                var coll = LaminartC2bRedraw.render(g, rc, beta, false);
                var stag = LaminartC2bRedraw.render(g, rc, beta, true);
                for (int e = 0; e < rc.path().length; e++) {
                    int shift = (int) Math.round(rc.staggered()[e].row() - rc.path()[e].row()) * g.cols();
                    assertEquals(e % 2 == 0 ? 3 * g.cols() : -3 * g.cols(), shift);
                    int[] moved = Arrays.stream(coll.path()[e].px()).map(q -> q + shift).toArray();
                    assertArrayEquals(moved, stag.path()[e].px());
                    assertArrayEquals(coll.path()[e].lum(), stag.path()[e].lum(), 0);
                }
                for (int e = 0; e < rc.distractors().length; e++) {
                    assertArrayEquals(coll.distractors()[e].px(), stag.distractors()[e].px());
                    assertArrayEquals(coll.distractors()[e].lum(), stag.distractors()[e].lum(), 0);
                }
            }
        }
    }

    @Test
    void theCollinearGapIsInsideTheKernelReachAndTheStimulusIsReproducible() {
        var g = LaminartC2b4.GEO;
        var rc = LaminartC2bRedraw.recipe(g, LaminartCapability.rng(2001, 3));
        var again = LaminartC2bRedraw.recipe(g, LaminartCapability.rng(2001, 3));
        assertEquals(rc.strength(), again.strength());
        assertArrayEquals(rc.distractors(), again.distractors());
        for (int i = 0; i + 1 < rc.path().length; i++) {
            double gap = rc.path()[i + 1].col() - rc.path()[i].col() - 2 * g.halfLen();
            assertTrue(gap > g.spacing() - 2 * g.halfLen() - 1 && gap < g.spacing() - 2 * g.halfLen() + 1, "end-to-end gap " + gap + " is the spacing less the length, within one cell of phase");
            assertTrue(gap < 6, "inside W+'s reach of 6");
        }
        assertFalse(Arrays.equals(rc.distractors(), LaminartC2bRedraw.recipe(g, LaminartCapability.rng(2001, 4)).distractors()));
    }
}
