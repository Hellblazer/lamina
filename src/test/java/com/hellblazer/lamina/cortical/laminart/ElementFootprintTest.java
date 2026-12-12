// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.El;
import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.Geo;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Snap;
import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** lamina-c24: {@link ElementFootprint}, the cells an element's contour response is read over. */
class ElementFootprintTest {

    // ------------------------------------------------------------------ the footprint

    @Test
    void aBarOfFourByTwoHasAFootprintOfSixByFourCells() {
        int rows = 10, cols = 16;
        int[] px = new int[8];
        int i = 0;
        for (int r = 4; r < 6; r++) for (int c = 6; c < 10; c++) px[i++] = r * cols + c;
        int[] fp = ElementFootprint.of(rows, cols, px);
        assertEquals(24, fp.length);
        int[] want = new int[24];
        i = 0;
        for (int r = 3; r < 7; r++) for (int c = 5; c < 11; c++) want[i++] = r * cols + c;
        assertArrayEquals(want, fp);
    }

    @Test
    void theRingIsClippedAtTheBorder() {
        assertArrayEquals(new int[] {0, 1, 5, 6}, ElementFootprint.of(3, 5, new int[] {0}));
    }

    @Test
    void aCellTwoFootprintsShareBelongsToNeither() {
        // two single pixels two columns apart on a 3 x 7 image: their rings share column 3
        int[][] px = {{1 * 7 + 2}, {1 * 7 + 4}};
        int[][] fp = ElementFootprint.exclusive(3, 7, px);
        assertEquals(6, fp[0].length);
        assertEquals(6, fp[1].length);
        assertEquals(3, ElementFootprint.shared(3, 7, px));
        for (int[] f : fp) for (int cell : f) assertTrue(cell % 7 != 3, "column 3 is shared");
        // far apart: nothing shared, each keeps its full 3 x 3
        int[][] far = ElementFootprint.exclusive(3, 9, new int[][] {{1 * 9 + 1}, {1 * 9 + 7}});
        assertEquals(9, far[0].length);
        assertEquals(9, far[1].length);
    }

    @Test
    void theMeanIsUnweightedAndRectified() {
        int rows = 3, cols = 3, n = rows * cols;
        double[] v2 = new double[2 * n];
        v2[4] = .9; // plane 0, centre
        v2[0] = -.5; // plane 0, corner: rectified to 0
        v2[n + 1] = .3; // plane 1, top middle
        var s = new Snap(rows, cols, new double[2 * n], v2);
        int[] all = ElementFootprint.of(rows, cols, new int[] {4});
        assertEquals(9, all.length);
        assertEquals(.9 / 9, ElementFootprint.mean(s, true, 0, all), 1e-12);
        assertEquals(.3 / 9, ElementFootprint.mean(s, true, 1, all), 1e-12);
        assertEquals(1.2 / 9, ElementFootprint.mean(s, true, -1, all), 1e-12, "larger plane at each cell: .9 at the centre, .3 at the top middle");
        assertEquals(0, ElementFootprint.mean(s, false, -1, all), 1e-12);
        assertEquals(0, ElementFootprint.mean(s, true, 0, new int[0]));
    }

    @Test
    void theRedrawReadoutIsTheFootprintMeanNotTheLuminanceWeightedPixelMean() {
        var p = LaminartC2bRedraw.patch(new El(20, 48, 30), .2);
        int n = LaminartC2bRedraw.ROWS * LaminartC2bRedraw.COLS;
        var v2 = new double[2 * n];
        var s = new Snap(LaminartC2bRedraw.ROWS, LaminartC2bRedraw.COLS, new double[2 * n], v2);
        int[] fp = ElementFootprint.of(s.rows(), s.cols(), p.px());
        assertTrue(fp.length > p.px().length);
        for (int cell : fp) v2[cell] = .3;
        assertEquals(.3, LaminartC2bRedraw.response(s, true, p), 1e-12);
        assertEquals(.3, LaminartC2bRedraw.plane(s, true, 0, p), 1e-12);
        assertEquals(0, LaminartC2bRedraw.response(s, false, p), 1e-12);
        for (int cell : fp) v2[n + cell] = .5; // plane 1 larger
        assertEquals(.5, LaminartC2bRedraw.response(s, true, p), 1e-12);
        // activity on the ring only, none on the pixels: the old pixel-only mean read 0 here
        var ring = new double[2 * n];
        var s2 = new Snap(s.rows(), s.cols(), new double[2 * n], ring);
        var own = java.util.Arrays.stream(p.px()).boxed().collect(java.util.stream.Collectors.toSet());
        int onRing = 0;
        for (int cell : fp) if (!own.contains(cell)) {
            ring[cell] = .2;
            onRing++;
        }
        assertEquals(.2 * onRing / fp.length, LaminartC2bRedraw.response(s2, true, p), 1e-12);
    }

    // ------------------------------------------------------------------ the concept, against the continuum

    /**
     * The continuum evaluation of eqs 1-4 and 8-12 for one 4 x 2 bar of strength 0.2 (columns 6 to 10, rows 4 to 6 in continuous
     * coordinates, so the bar covers pixels (4..5, 6..9) of a 10 x 16 image), in double at h = 1/16 with no lattice: retina u = I - G*I
     * (eq 3's Gaussian, sigma 1, radius 6), v = [u]+/(1 + [u]+) - [-u]+/(1 + [-u]+), lobes R = sum on [D]+ h^2 and L = sum (-on) [-D]+ h^2 with eq 10's offset
     * Gaussians (across SD 0.5, along SD 1.5 as the K = 12 filter), S = 10 [R + L - |R - L|]+ (eq 11), C_k = S_k + S_(k+12) (eq 12). It is
     * sampled at each pixel's centre (the mean of the four fine points around it). Written here from the equations, not from the
     * production front end; the lattice's value is the production front end's.
     */
    static double[][] continuumPlane(int plane) {
        final double h = 1. / 16, sig = .5, along = 1.5, dl = sig / 2, gamma = 10;
        final int rad = (int) Math.round(6 / h);
        final int rows = 10, cols = 16;
        // on-minus-off signal on the fine grid covering the cells' neighbourhood plus the filter's reach
        final double x0 = -7, y0 = -8; // grid origin; points at x0 + h/2 + i h
        final int nx = (int) Math.round((cols + 14) / h), ny = (int) Math.round((rows + 14) / h);
        double[] gx = new double[2 * rad + 1];
        for (int i = 0; i < gx.length; i++) {
            double d = (i - rad) * h;
            gx[i] = Math.exp(-d * d / 2) / Math.sqrt(2 * Math.PI) * h;
        }
        double[] on = new double[nx * ny];
        for (int iy = 0; iy < ny; iy++) {
            double y = y0 + h / 2 + iy * h;
            for (int ix = 0; ix < nx; ix++) {
                double x = x0 + h / 2 + ix * h;
                double blur = 0, bx = 0, by = 0;
                for (int j = -rad; j <= rad; j++) {
                    double xx = x + j * h, yy = y + j * h;
                    if (xx >= 6 && xx <= 10) bx += gx[j + rad];
                    if (yy >= 4 && yy <= 6) by += gx[j + rad];
                }
                blur = .2 * bx * by;
                double u = (inBar(x, y) ? .2 : 0) - blur;
                double up = Math.max(u, 0), um = Math.max(-u, 0);
                on[iy * nx + ix] = up / (1 + up) - um / (1 + um);
            }
        }
        double[][] out = new double[rows][cols];
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
            double sum = 0;
            for (double sy : new double[] {-h / 2, h / 2}) for (double sx : new double[] {-h / 2, h / 2}) {
                double x = c + .5 + sx, y = r + .5 + sy;
                int ix = (int) Math.round((x - x0 - h / 2) / h), iy = (int) Math.round((y - y0 - h / 2) / h);
                double cplx = 0;
                for (int k : new int[] {plane, plane + 12}) {
                    double th = Math.PI * k / 12, cs = Math.cos(th), sn = Math.sin(th), rr = 0, ll = 0;
                    for (int dy = -rad; dy <= rad; dy++) for (int dx = -rad; dx <= rad; dx++) {
                        double xr = dx * h, yr = dy * h; // kernel offset, x = column, y = row
                        double xa = xr * cs + yr * sn, a = -xr * sn + yr * cs;
                        double al = Math.exp(-a * a / (2 * along * along)), ac = 2 * sig * sig;
                        double d = al * (Math.exp(-(xa + dl) * (xa + dl) / ac) - Math.exp(-(xa - dl) * (xa - dl) / ac)) / (2 * Math.PI * sig * along);
                        double o = on[(iy + dy) * nx + ix + dx];
                        rr += o * Math.max(d, 0) * h * h;
                        ll += -o * Math.max(-d, 0) * h * h;
                    }
                    cplx += gamma * Math.max(rr + ll - Math.abs(rr - ll), 0);
                }
                sum += cplx;
            }
            out[r][c] = sum / 4;
        }
        return out;
    }

    private static boolean inBar(double x, double y) { return x >= 6 && x <= 10 && y >= 4 && y <= 6; }

    /** The production K = 12 front end's complex-cell response (eqs 8-12, v from eq 4 at equilibrium with no feedback) to the same bar on the 10 x 16 lattice. */
    static double[][] latticePlane(int plane) {
        int rows = 10, cols = 16;
        var lat = new LaminartLattice(rows, cols, 12);
        var front = new LaminartFrontEnd(lat, 1);
        int n = lat.planeCells();
        float[] im = new float[n], up = new float[n], um = new float[n], v = new float[2 * n], c = new float[lat.cells()];
        for (int r = 4; r < 6; r++) for (int cc = 6; cc < 10; cc++) im[r * cols + cc] = .2f;
        front.retina(im, 0, up, um, 0);
        for (int i = 0; i < n; i++) {
            v[i] = up[i] / (1 + up[i]);
            v[n + i] = um[i] / (1 + um[i]);
        }
        front.simpleCells(v, 0, n, c, 0);
        double[][] out = new double[rows][cols];
        for (int r = 0; r < rows; r++) for (int cc = 0; cc < cols; cc++) out[r][cc] = c[plane * n + r * cols + cc];
        return out;
    }

    private static Snap asPlane(double[][] map, int plane) {
        int rows = map.length, cols = map[0].length, n = rows * cols;
        double[] v2 = new double[12 * n];
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) v2[plane * n + r * cols + c] = map[r][c];
        return new Snap(rows, cols, new double[12 * n], v2);
    }

    private static double total(double[][] m) {
        double t = 0;
        for (double[] row : m) for (double v : row) t += v;
        return t;
    }

    /**
     * The concept: a 4 x 2 bar's aligned-plane boundary response lies on the cells its edges occupy, the rows either side of the bar, and
     * the footprint (pixels plus ring) holds nearly all of it while the bar's own pixels hold a small part. The expectation is the
     * continuum's (double, h = 1/16, sampled at pixel centres: about 93% in the footprint, 15% in the pixels, the flanking rows' peak
     * about 0.145); the lattice K = 12 front end is within the tolerances below, which are sized by the lattice's known sub-cell
     * shortfall of about 40% in absolute response, not in where the response lies.
     */
    @Test
    void theAlignedPlanesResponseToABarLiesOnTheFlankingRowsAsTheContinuumPutsIt() {
        int plane = 6; // horizontal element
        double[][] cont = continuumPlane(plane), lat = latticePlane(plane);
        int[] px = new int[8];
        int i = 0;
        for (int r = 4; r < 6; r++) for (int c = 6; c < 10; c++) px[i++] = r * 16 + c;
        int[] fp = ElementFootprint.of(10, 16, px);
        double[] frac = new double[2], mean = new double[2], pixMean = new double[2], flank = new double[2], inside = new double[2];
        double[][][] maps = {cont, lat};
        for (int m = 0; m < 2; m++) {
            var s = asPlane(maps[m], plane);
            mean[m] = ElementFootprint.mean(s, true, plane, fp);
            pixMean[m] = ElementFootprint.mean(s, true, plane, px);
            frac[m] = mean[m] * fp.length / total(maps[m]);
            flank[m] = maps[m][3][7];
            inside[m] = maps[m][4][7];
        }
        System.out.printf(Locale.ROOT, "continuum: footprint fraction %.3f mean %.4f pixel mean %.4f flank row %.4f inside row %.4f; lattice: %.3f %.4f %.4f %.4f %.4f%n",
                          frac[0], mean[0], pixMean[0], flank[0], inside[0], frac[1], mean[1], pixMean[1], flank[1], inside[1]);
        // the continuum itself (the expectation): response on the flanking rows, a small part inside
        assertEquals(.93, frac[0], .03, "continuum: share of the plane's response in the footprint");
        assertEquals(.1447, flank[0], .01, "continuum: response on the flanking row at the bar's centre column");
        assertTrue(flank[0] > 3 * inside[0], "continuum: flanking rows over the bar's own rows");
        assertTrue(mean[0] > 1.9 * pixMean[0], "continuum: a pixel-only mean reads less than half the footprint's");
        // the lattice front end against it
        assertEquals(frac[0], frac[1], .05, "lattice: share in the footprint");
        assertEquals(flank[0], flank[1], .15 * flank[0], "lattice: flanking row");
        assertEquals(mean[0], mean[1], .25 * mean[0], "lattice: footprint mean");
        assertTrue(flank[1] > 3 * inside[1], "lattice: flanking rows over the bar's own rows");
        assertTrue(mean[1] > 1.9 * pixMean[1], "lattice: a pixel-only mean reads less than half the footprint's");
    }

    // ------------------------------------------------------------------ the layouts

    /** How often the footprints of the elements of one picture share a cell, counted here and printed. */
    @Test
    void theFootprintsOfElementsOfTheRedrawPicturesShareCellsAtTheRatePrinted() {
        for (Geo g : new Geo[] {LaminartC2bRedraw.ORIGINAL, LaminartC2bRedraw.DOUBLED}) {
            int pictures = 0, withShared = 0, cells = 0, pathPairs = 0, distPairs = 0, mixedPairs = 0;
            double pathLost = 0, distLost = 0;
            long pathN = 0, distN = 0;
            for (int seed = 0; seed < 200; seed++) {
                var rc = LaminartC2bRedraw.recipe(g, new Random(seed));
                for (double beta : LaminartC2bRedraw.BETAS) for (boolean stag : new boolean[] {false, true}) {
                    var st = LaminartC2bRedraw.render(g, rc, beta, stag);
                    int np = st.path().length, n = np + st.distractors().length;
                    int[][] px = new int[n][];
                    for (int e = 0; e < n; e++) px[e] = e < np ? st.path()[e].px() : st.distractors()[e - np].px();
                    pictures++;
                    int sh = ElementFootprint.shared(g.rows(), g.cols(), px);
                    if (sh > 0) withShared++;
                    cells += sh;
                    int[][] fps = new int[n][];
                    for (int e = 0; e < n; e++) fps[e] = ElementFootprint.of(g.rows(), g.cols(), px[e]);
                    int[][] kept = ElementFootprint.exclusive(g.rows(), g.cols(), px);
                    for (int e = 0; e < n; e++) {
                        double lost = 1 - kept[e].length / (double) fps[e].length;
                        if (e < np) {
                            pathLost += lost;
                            pathN++;
                        } else {
                            distLost += lost;
                            distN++;
                        }
                    }
                    for (int a = 0; a < n; a++) for (int b = a + 1; b < n; b++) {
                        boolean hit = false;
                        for (int x : fps[a]) if (java.util.Arrays.binarySearch(fps[b], x) >= 0) hit = true;
                        if (!hit) continue;
                        if (a < np && b < np) pathPairs++;
                        else if (a >= np && b >= np) distPairs++;
                        else mixedPairs++;
                    }
                }
            }
            System.out.printf(Locale.ROOT, "%s: %d pictures (200 seeds x 3 angles x 2 arms), %d with a shared footprint cell, %d shared cells in all; element pairs sharing: path-path %d, distractor-distractor %d, path-distractor %d; mean share of an element's footprint assigned to neither: path %.3f, distractor %.3f%n",
                              g.name(), pictures, withShared, cells, pathPairs, distPairs, mixedPairs, pathLost / pathN, distLost / distN);
            assertEquals(0, pathPairs, g.name() + ": path elements never share a footprint cell");
        }
    }
}
