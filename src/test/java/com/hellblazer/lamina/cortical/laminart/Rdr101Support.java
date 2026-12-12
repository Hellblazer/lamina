// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.El;
import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.Geo;
import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.Recipe;

import java.util.ArrayList;
import java.util.List;

import static com.hellblazer.lamina.cortical.laminart.LaminartCapability.rng;

/**
 * RDR-101 Step 4, the support diagnostic (R11), no circuit loop. For an interior path element of a {@code c2b3} picture, its H
 * support is, from each of its two path neighbours, the sum over the cells of the target's bar and the neighbour's bar of
 * target coverage times source coverage times the kernel weight at their displacement, divided by the target's total coverage;
 * the neighbour's activity is spread over planes by {@code planeSpread[its plane][plane]}, and the target is in its own plane.
 * {@code C_beta} is the collinear arm's support minus the staggered arm's, in the units of the collinear arm's support at 0
 * degrees. With {@code distractors} the picture's distractors are further sources of every target, spread over planes by {@code planeSpread} like the path neighbours.
 *
 * <p>Readout (lamina-c24). {@link Readout#COVERAGE} weights cells by the element's pixel coverage, as R11 did, and is kept for R11's
 * reproduction test. {@link Readout#FOOTPRINT} is the diagnostic of record: an element's boundary response is on the cells its edges
 * occupy, so the target's support is the mean over its footprint ({@link ElementFootprint}: pixels and their 8-neighbour ring, a cell two
 * footprints of the picture share assigned to neither), and a source's activity, one unit per element, is spread evenly over its footprint.
 */
final class Rdr101Support {

    private Rdr101Support() {}

    /** Mean support per arm and angle, relative to the collinear arm at 0 degrees. */
    record Contrast(double col0, double stag0, double col30, double stag30, double col60, double stag60) {
        double c0() { return col0 - stag0; }

        double c30() { return col30 - stag30; }

        double c60() { return col60 - stag60; }

        /** r = (C30 - C60) / C0, the ratio R11 reports. */
        double r() { return (c30() - c60()) / c0(); }
    }

    /** Which cells an element's activity and a target's support are read on. */
    enum Readout { COVERAGE, FOOTPRINT }

    /** The plane (of 12) of an element at {@code deg} degrees: its offset axis is a quarter turn from its edge. */
    static int plane(double deg) { return Math.floorMod((int) Math.round(deg / 15) - 6, 12); }

    /** The first {@code stimuli} c2b3 stimuli of {@code seed}, distractors included or not, read over the elements' footprints. */
    static Contrast contrast(Geo g, long seed, int stimuli, LaminartLattice.OrientedWeight h, float[][] planeSpread, boolean distractors) {
        List<Recipe> recipes = new ArrayList<>();
        for (int i = 0; i < stimuli; i++) recipes.add(LaminartC2bRedraw.recipe(g, rng(seed, i)));
        return contrast(g, recipes, h, planeSpread, distractors, Readout.FOOTPRINT);
    }

    /** The same over the given pictures; every interior element (1 to 3) of every picture counts once. */
    static Contrast contrast(Geo g, List<Recipe> recipes, LaminartLattice.OrientedWeight h, float[][] planeSpread, boolean distractors, Readout readout) {
        double[][] sum = new double[3][2]; // [beta][collinear, staggered]
        int count = 0;
        for (Recipe rc : recipes) {
            for (int i = 1; i <= 3; i++) {
                for (int b = 0; b < 3; b++) {
                    for (int arm = 0; arm < 2; arm++) sum[b][arm] += support(g, rc, i, LaminartC2bRedraw.BETAS[b], arm == 1, h, planeSpread, distractors, readout);
                }
                count++;
            }
        }
        double c0 = sum[0][0] / count;
        return new Contrast(1, sum[0][1] / count / c0, sum[1][0] / count / c0, sum[1][1] / count / c0, sum[2][0] / count / c0,
                            sum[2][1] / count / c0);
    }

    /** The H support of path element {@code i} from its neighbours (and the distractors) in one arm at one angle. */
    static double support(Geo g, Recipe rc, int i, double beta, boolean staggered, LaminartLattice.OrientedWeight h, float[][] spread,
                          boolean distractors, Readout readout) {
        El[] arm = staggered ? rc.staggered() : rc.path();
        List<El> picture = new ArrayList<>();
        for (int j = 0; j < arm.length; j++) picture.add(new El(arm[j].row(), arm[j].col(), rc.sign()[j] * beta));
        if (distractors) picture.addAll(List.of(rc.distractors()));
        double[][] cover = new double[picture.size()][];
        for (int e = 0; e < cover.length; e++) cover[e] = coverage(g, picture.get(e));
        double[][] weight = readout == Readout.COVERAGE ? cover : footprintWeights(g, cover);
        El target = picture.get(i);
        int pt = plane(target.deg());
        double[] tc = weight[i];
        double tcTotal = 0;
        for (double f : tc) tcTotal += f;
        List<Integer> sources = new ArrayList<>(List.of(i - 1, i + 1));
        for (int e = arm.length; e < picture.size(); e++) sources.add(e);
        double total = 0;
        for (int e : sources) {
            int ps = plane(picture.get(e).deg());
            double[] sc = weight[e];
            for (int a = 0; a < tc.length; a++) {
                if (tc[a] == 0) continue;
                int ta = a / g.cols(), tb = a % g.cols();
                for (int c = 0; c < sc.length; c++) {
                    if (sc[c] == 0) continue;
                    int dr = c / g.cols() - ta, dc = c % g.cols() - tb;
                    double w = 0;
                    for (int r = 0; r < 12; r++) w += spread[ps][r] * h.at(r, pt, dr, dc);
                    total += tc[a] * sc[c] * w;
                }
            }
        }
        return total / tcTotal;
    }

    /**
     * Each element's weight on the cells of its footprint ({@link ElementFootprint#exclusive}): one unit of mass spread evenly, so a
     * target's total weight is 1 and its support is the mean over its footprint.
     */
    private static double[][] footprintWeights(Geo g, double[][] cover) {
        int[][] px = new int[cover.length][];
        for (int e = 0; e < px.length; e++) {
            int n = 0;
            for (double f : cover[e]) if (f > 0) n++;
            px[e] = new int[n];
            n = 0;
            for (int a = 0; a < cover[e].length; a++) if (cover[e][a] > 0) px[e][n++] = a;
        }
        int[][] fp = ElementFootprint.exclusive(g.rows(), g.cols(), px);
        double[][] w = new double[cover.length][g.rows() * g.cols()];
        for (int e = 0; e < w.length; e++) for (int cell : fp[e]) w[e][cell] = 1. / fp[e].length;
        return w;
    }

    /** Pixel coverage of an element, 8 x 8 subsamples per pixel as {@link LaminartC2bRedraw#patch}, indexed by row * cols + col. */
    static double[] coverage(Geo g, El e) {
        double[] out = new double[g.rows() * g.cols()];
        double th = Math.toRadians(e.deg()), ct = Math.cos(th), st = Math.sin(th), ext = Math.hypot(g.halfLen(), g.halfThick());
        int r0 = (int) Math.floor(e.row() - ext), r1 = (int) Math.ceil(e.row() + ext), c0 = (int) Math.floor(e.col() - ext), c1 = (int) Math.ceil(e.col() + ext);
        for (int r = Math.max(r0, 0); r < Math.min(r1, g.rows()); r++) {
            for (int c = Math.max(c0, 0); c < Math.min(c1, g.cols()); c++) {
                int in = 0;
                for (int a = 0; a < LaminartC2bRedraw.SS; a++) {
                    for (int b = 0; b < LaminartC2bRedraw.SS; b++) {
                        double dy = r + (a + .5) / LaminartC2bRedraw.SS - e.row(), dx = c + (b + .5) / LaminartC2bRedraw.SS - e.col();
                        double along = dx * ct + dy * st, perp = -dx * st + dy * ct;
                        if (Math.abs(along) <= g.halfLen() && Math.abs(perp) <= g.halfThick()) in++;
                    }
                }
                out[r * g.cols() + c] = in / (double) (LaminartC2bRedraw.SS * LaminartC2bRedraw.SS);
            }
        }
        return out;
    }

    /** One plane only: an element's activity is in its own plane and nowhere else. */
    static float[][] onePlane() {
        float[][] s = new float[12][12];
        for (int p = 0; p < 12; p++) s[p][p] = 1f;
        return s;
    }

    /**
     * The measured spread of an element over the planes: the production K = 12 front end's complex-cell response (eqs 8-12, v from
     * eq 4 at equilibrium with no feedback), summed over the lattice, to an isolated element at each plane, each row divided by its
     * own plane's response.
     */
    static float[][] measuredSpread(Geo g) {
        var lat = new LaminartLattice(g.rows(), g.cols(), 12);
        var front = new LaminartFrontEnd(lat, 1);
        int n = lat.planeCells();
        float[][] out = new float[12][12];
        for (int p = 0; p < 12; p++) {
            double deg = 15 * ((p + 6) % 12);
            double[] cov = coverage(g, new El(g.rows() / 2.0, g.cols() / 2.0, deg));
            float[] im = new float[n], up = new float[n], um = new float[n], v = new float[2 * n], c = new float[lat.cells()];
            for (int i = 0; i < n; i++) im[i] = (float) cov[i];
            front.retina(im, 0, up, um, 0);
            for (int i = 0; i < n; i++) {
                v[i] = up[i] / (1 + up[i]);
                v[n + i] = um[i] / (1 + um[i]);
            }
            front.simpleCells(v, 0, n, c, 0);
            double[] resp = new double[12];
            for (int k = 0; k < 12; k++) for (int i = 0; i < n; i++) resp[k] += c[k * n + i];
            for (int k = 0; k < 12; k++) out[p][k] = (float) (resp[k] / resp[p]);
        }
        return out;
    }
}
