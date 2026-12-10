// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Ci;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Report;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Scene;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Setting;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Snap;
import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import static com.hellblazer.lamina.cortical.laminart.LaminartCapability.*;

/**
 * lamina-79q, 2026-12-10: the redrawn C2b (equal-energy elements, contour gain = collinear minus staggered). Replaces the old C2b measure
 * ({@link LaminartCapabilityKit#c2b}, which stays selectable). The declaration is in docs/laminart/capability/README.md.
 *
 * <p>Geometry is in continuous coordinates: pixel (r, c) covers [r, r+1) x [c, c+1). A bar is a rectangle of half length 4 and half
 * thickness 2 turned by an angle (positive turns the right end toward larger rows). It is drawn at 8x8 subsamples per pixel, the
 * coverage is box-filtered to the pixel, and each element is scaled so that its summed luminance is strength x 32 at every angle.
 */
final class LaminartC2bRedraw {

    private LaminartC2bRedraw() {}

    static final int ROWS = 40, COLS = 96, PATH_N = 5, SPACING = 16, DIST_N = 36, SS = 8;
    static final double HALF_LEN = 4, HALF_THICK = 2, MIN_DIST = 10, SHIFT = 6;
    static final double AREA = 4 * HALF_LEN * HALF_THICK;
    static final double[] BETAS = {0, 30, 60};
    static final double[] ISO_ANGLES = {0, 15, 30, 45, 60, 75, 90};
    static final int FIRST = LaminartCapabilityKit.FIRST, MAX = LaminartCapabilityKit.MAX;

    /** Element centre (row, col) in continuous coordinates, angle in degrees. */
    record El(double row, double col, double deg) {}

    /** Strength, path elements at angle 0 with their jitter signs, collinear and staggered centres, distractors. */
    record Recipe(double strength, El[] path, int[] sign, El[] staggered, El[] distractors) {}

    /** The pixels of one element and its luminance at each (box-filtered, scaled; weights sum to strength x 32). */
    record Patch(int[] px, double[] lum) {
        double sum() { return Arrays.stream(lum).sum(); }
    }

    record Stim(Scene.Raster raster, Patch[] path, Patch[] distractors) {}

    static Recipe recipe(Random rng) {
        double strength = .10 + .20 * rng.nextDouble();
        double r0 = 12 + 2 * rng.nextInt(9), c0 = 12 + 2 * rng.nextInt(6);
        El[] path = new El[PATH_N], stag = new El[PATH_N];
        int[] sign = new int[PATH_N];
        for (int i = 0; i < PATH_N; i++) {
            path[i] = new El(r0, c0 + i * SPACING, 0);
            stag[i] = new El(r0 + (i % 2 == 0 ? SHIFT : -SHIFT), c0 + i * SPACING, 0);
            sign[i] = rng.nextBoolean() ? 1 : -1;
        }
        List<El> all = new ArrayList<>(List.of(path));
        all.addAll(List.of(stag));
        List<El> dist = new ArrayList<>();
        int tries = 0;
        while (dist.size() < DIST_N && tries++ < 50000) {
            double r = 5 + rng.nextInt(31), c = 5 + rng.nextInt(87);
            boolean ok = true;
            for (El e : all) if (Math.hypot(e.row() - r, e.col() - c) < MIN_DIST) ok = false;
            double deg = 180 * rng.nextDouble();
            if (!ok) continue;
            El d = new El(r, c, deg);
            dist.add(d);
            all.add(d);
        }
        return new Recipe(strength, path, sign, stag, dist.toArray(El[]::new));
    }

    /** The element at 8x8 subsamples per pixel, box-filtered, scaled to a summed luminance of strength x AREA. */
    static Patch patch(El e, double strength) {
        double th = Math.toRadians(e.deg()), ct = Math.cos(th), st = Math.sin(th);
        double ext = Math.hypot(HALF_LEN, HALF_THICK);
        int r0 = (int) Math.floor(e.row() - ext), r1 = (int) Math.ceil(e.row() + ext), c0 = (int) Math.floor(e.col() - ext), c1 = (int) Math.ceil(e.col() + ext);
        if (r0 < 0 || c0 < 0 || r1 > ROWS || c1 > COLS) throw new IllegalArgumentException("element leaves the image: " + e);
        var px = new ArrayList<Integer>();
        var cov = new ArrayList<Double>();
        double total = 0;
        for (int r = r0; r < r1; r++) for (int c = c0; c < c1; c++) {
            int in = 0;
            for (int a = 0; a < SS; a++) for (int b = 0; b < SS; b++) {
                double dy = r + (a + .5) / SS - e.row(), dx = c + (b + .5) / SS - e.col();
                double along = dx * ct + dy * st, perp = -dx * st + dy * ct;
                if (Math.abs(along) <= HALF_LEN && Math.abs(perp) <= HALF_THICK) in++;
            }
            if (in == 0) continue;
            px.add(r * COLS + c);
            double f = in / (double) (SS * SS);
            cov.add(f);
            total += f;
        }
        double scale = AREA / total;
        double[] lum = new double[px.size()];
        for (int i = 0; i < lum.length; i++) lum[i] = strength * cov.get(i) * scale;
        return new Patch(px.stream().mapToInt(Integer::intValue).toArray(), lum);
    }

    /** The scene: path elements at +-beta (signs from the recipe), collinear or staggered; the distractors identical either way. */
    static Stim render(Recipe rc, double beta, boolean staggered) {
        double[] im = new double[ROWS * COLS];
        boolean[] used = new boolean[ROWS * COLS];
        Patch[] path = new Patch[PATH_N], dist = new Patch[rc.distractors().length];
        for (int i = 0; i < PATH_N; i++) {
            El c = (staggered ? rc.staggered() : rc.path())[i];
            path[i] = patch(new El(c.row(), c.col(), rc.sign()[i] * beta), rc.strength());
        }
        for (int i = 0; i < dist.length; i++) dist[i] = patch(rc.distractors()[i], rc.strength());
        for (var group : new Patch[][] {path, dist}) for (var p : group) for (int i = 0; i < p.px().length; i++) {
            if (used[p.px()[i]]) throw new IllegalStateException("two elements share a pixel");
            used[p.px()[i]] = true;
            im[p.px()[i]] = p.lum()[i];
        }
        return new Stim(new Scene.Raster(ROWS, COLS, im), path, dist);
    }

    /** Luminance-weighted mean over the element's pixels of the larger [z]+ of the two planes. */
    static double response(Snap s, boolean area2, Patch p) {
        double sum = 0, w = 0;
        for (int i = 0; i < p.px().length; i++) {
            int r = p.px()[i] / s.cols(), c = p.px()[i] % s.cols();
            sum += p.lum()[i] * Math.max(0, Math.max(s.z(area2, 0, r, c), s.z(area2, 1, r, c)));
            w += p.lum()[i];
        }
        return sum / w;
    }

    static double mean(Snap s, boolean area2, Patch[] ps) {
        double t = 0;
        for (var p : ps) t += response(s, area2, p);
        return t / ps.length;
    }

    // ------------------------------------------------------------------ the render check (no circuit)

    static String renderCheck(long seed, int stimuli) {
        var sb = new StringBuilder("C2b redraw render check\n");
        var f = (java.util.function.BiConsumer<String, Object[]>) (fmt, a) -> sb.append(String.format(Locale.ROOT, fmt, a)).append('\n');
        int kn = LaminartData.kernel("w-plus-r1-k1", Bin.CENTRE).n();
        f.accept("W+ kernel %dx%d (reach %d cells); end-to-end gap of collinear path bars %.0f cells", new Object[] {kn, kn, kn / 2, SPACING - 2 * HALF_LEN});
        f.accept("One element, strength 0.2, centre (20, 48): summed luminance (target %.4f), pixels with luminance, peak luminance", new Object[] {.2 * AREA});
        Patch[] iso = new Patch[ISO_ANGLES.length];
        for (int j = 0; j < iso.length; j++) {
            iso[j] = patch(new El(20, 48, ISO_ANGLES[j]), .2);
            f.accept("  %2.0f deg  sum %.6f  pixels %2d  peak %.4f", new Object[] {ISO_ANGLES[j], iso[j].sum(), iso[j].px().length, Arrays.stream(iso[j].lum()).max().orElse(0)});
        }
        f.accept("Largest absolute difference between the rasters of two angles (0 means identical pixel patterns):", new Object[0]);
        double minOff = Double.POSITIVE_INFINITY;
        for (int a = 0; a < iso.length; a++) {
            var row = new StringBuilder(String.format(Locale.ROOT, "  %2.0f:", ISO_ANGLES[a]));
            for (int b = 0; b < iso.length; b++) {
                double d = maxDiff(iso[a], iso[b]);
                row.append(String.format(Locale.ROOT, " %.4f", d));
                if (a != b && ISO_ANGLES[a] <= 60 && ISO_ANGLES[b] <= 60) minOff = Math.min(minOff, d);
            }
            sb.append(row).append('\n');
        }
        f.accept("  smallest off-diagonal difference among 0/15/30/45/60: %.4f (%.1f%% of the 0.2 strength)", new Object[] {minOff, 100 * minOff / .2});
        double worstSum = 0, worstStag = 0, worstDist = 0, minGap = Double.POSITIVE_INFINITY;
        int nElems = 0, dMin = Integer.MAX_VALUE, dMax = 0;
        double dSum = 0;
        for (int i = 0; i < stimuli; i++) {
            var rc = recipe(rng(seed, i));
            dMin = Math.min(dMin, rc.distractors().length);
            dMax = Math.max(dMax, rc.distractors().length);
            dSum += rc.distractors().length;
            for (double beta : BETAS) {
                var coll = render(rc, beta, false);
                var stag = render(rc, beta, true);
                for (var st : new Stim[] {coll, stag}) for (var grp : new Patch[][] {st.path(), st.distractors()}) for (var p : grp) {
                    worstSum = Math.max(worstSum, Math.abs(p.sum() - rc.strength() * AREA));
                    nElems++;
                }
                for (int e = 0; e < PATH_N; e++) {
                    int shift = (int) Math.round(rc.staggered()[e].row() - rc.path()[e].row()) * COLS;
                    var a = coll.path()[e];
                    var b = stag.path()[e];
                    if (a.px().length != b.px().length) worstStag = Double.POSITIVE_INFINITY;
                    else for (int k = 0; k < a.px().length; k++) {
                        if (a.px()[k] + shift != b.px()[k]) worstStag = Double.POSITIVE_INFINITY;
                        worstStag = Math.max(worstStag, Math.abs(a.lum()[k] - b.lum()[k]));
                    }
                }
                for (int e = 0; e < rc.distractors().length; e++) {
                    if (!Arrays.equals(coll.distractors()[e].px(), stag.distractors()[e].px()) || !Arrays.equals(coll.distractors()[e].lum(), stag.distractors()[e].lum())) worstDist = Double.POSITIVE_INFINITY;
                }
            }
            for (var arm : new El[][] {rc.path(), rc.staggered()}) {
                var all = new ArrayList<El>(List.of(arm));
                all.addAll(List.of(rc.distractors()));
                for (int a = 0; a < all.size(); a++) for (int b = a + 1; b < all.size(); b++) {
                    minGap = Math.min(minGap, Math.hypot(all.get(a).row() - all.get(b).row(), all.get(a).col() - all.get(b).col()));
                }
            }
        }
        f.accept("Over %d stimuli (seed %d), each at beta 0, 30, 60, both arms (%d elements rendered):", new Object[] {stimuli, seed, nElems});
        f.accept("  largest |summed luminance - strength x %.0f| over every element: %.2e", new Object[] {AREA, worstSum});
        f.accept("  staggered path elements against their collinear twin (pixel indices shifted by %.0f rows, luminance): largest difference %s", new Object[] {SHIFT, worstStag});
        f.accept("  distractor rasters collinear arm against staggered arm: largest difference %s", new Object[] {worstDist});
        f.accept("  distractors per stimulus (attempted %d, placed while at least %.0f from every path and staggered centre and each other): min %d, mean %.1f, max %d", new Object[] {DIST_N, MIN_DIST, dMin, dSum / stimuli, dMax});
        f.accept("  smallest centre distance between two elements drawn together (either arm) %.2f (minimum asked %.0f; an element's half-extent is %.2f)", new Object[] {minGap, MIN_DIST, Math.hypot(HALF_LEN, HALF_THICK)});
        return sb.toString();
    }

    private static double maxDiff(Patch a, Patch b) {
        double[] x = new double[ROWS * COLS], y = new double[ROWS * COLS];
        for (int i = 0; i < a.px().length; i++) x[a.px()[i]] = a.lum()[i];
        for (int i = 0; i < b.px().length; i++) y[b.px()[i]] = b.lum()[i];
        double m = 0;
        for (int i = 0; i < x.length; i++) m = Math.max(m, Math.abs(x[i] - y[i]));
        return m;
    }

    // ------------------------------------------------------------------ the measure

    /** [0..2] gain V2 at beta 0, 30, 60 (collinear minus staggered path-element mean); [3..5] the old Delta (path minus distractors, collinear arm); [6..8] V1 gain. */
    static List<double[]> assemble(List<double[]> jobs, int count) {
        var out = new ArrayList<double[]>();
        for (int i = 0; i < count; i++) {
            double[] r = new double[9];
            for (int j = 0; j < BETAS.length; j++) {
                double[] coll = jobs.get((i * BETAS.length + j) * 2), stag = jobs.get((i * BETAS.length + j) * 2 + 1);
                r[j] = coll[0] - stag[0];
                r[3 + j] = coll[0] - coll[2];
                r[6 + j] = coll[1] - stag[1];
            }
            out.add(r);
        }
        return out;
    }

    /** {path V2, path V1, distractor V2, distractor V1} of one (stimulus, beta, arm). */
    static double[] one(Setting st, long seed, int stim, int j, boolean staggered) {
        var rc = recipe(rng(seed, stim));
        var sc = render(rc, BETAS[j], staggered);
        var s = LaminartCapabilityKit.settle(st, sc.raster(), 0, 0, 0).kit().snap();
        return new double[] {mean(s, true, sc.path()), mean(s, false, sc.path()), mean(s, true, sc.distractors()), mean(s, false, sc.distractors())};
    }

    static void grow(List<double[]> res, int n, Setting st, long seed, int threads) {
        var jobs = new ArrayList<int[]>();
        for (int i = res.size(); i < n; i++) for (int j = 0; j < BETAS.length; j++) for (int a = 0; a < 2; a++) jobs.add(new int[] {i, j, a});
        var done = pmap(jobs, jb -> one(st, seed, jb[0], jb[1], jb[2] == 1), threads);
        res.addAll(assemble(done, n - res.size()));
    }

    /** gain(0); gain(0) - gain(30); gain(30) - gain(60), from columns {a, b, c} of the per-stimulus results. */
    static Ci[] intervals(List<double[]> res, int c0) {
        int n = res.size();
        double[] a = new double[n], p01 = new double[n], p12 = new double[n];
        for (int i = 0; i < n; i++) {
            a[i] = res.get(i)[c0];
            p01[i] = res.get(i)[c0] - res.get(i)[c0 + 1];
            p12[i] = res.get(i)[c0 + 1] - res.get(i)[c0 + 2];
        }
        return new Ci[] {tCi(a), tCi(p01), tCi(p12)};
    }

    /** All three above zero: 1; any whose upper end is below zero: -1; otherwise 0. */
    static int verdict(Ci[] c) {
        int worst = 1;
        for (var ci : c) {
            int v = LaminartCapabilityKit.intervalVerdict(ci, 0);
            if (v == -1) return -1;
            if (v == 0) worst = 0;
        }
        return worst;
    }

    static Report c2b(Setting st, long seed, int threads) {
        var rep = new Report();
        rep.line("C2b redraw (equal-energy elements, contour gain = collinear minus staggered), kit, setting %s, seed %d", st, seed);
        var res = new ArrayList<double[]>();
        int n = FIRST;
        grow(res, n, st, seed, threads);
        while (verdict(intervals(res, 0)) == 0 && n < MAX) grow(res, n += 12, st, seed, threads);
        for (int i = 0; i < res.size(); i++) {
            var r = res.get(i);
            rep.line("SAMPLE c2b2 %d gainV2 %.4f %.4f %.4f deltaV2 %.4f %.4f %.4f gainV1 %.4f %.4f %.4f", i, r[0], r[1], r[2], r[3], r[4], r[5], r[6], r[7], r[8]);
        }
        for (int j = 0; j < BETAS.length; j++) rep.line("  beta %2.0f  contour gain V2 %s", BETAS[j], tCi(col(res, j)));
        var c = intervals(res, 0);
        rep.line("  gain(0) %s; gain(0)-gain(30) %s; gain(30)-gain(60) %s", c[0], c[1], c[2]);
        rep.met = c[0].lo() > 0 && c[1].lo() > 0 && c[2].lo() > 0;
        rep.line("C2b redraw %s", rep.met ? "MET" : "NOT MET");
        var d = intervals(res, 3);
        for (int j = 0; j < BETAS.length; j++) rep.line("  diagnostic, old Delta on the new rendering, beta %2.0f: %s", BETAS[j], tCi(col(res, 3 + j)));
        rep.line("  diagnostic, old Delta intervals: Delta(0) %s; paired 0-30 %s; paired 30-60 %s (would be %s)", d[0], d[1], d[2],
                 d[0].lo() > 0 && d[1].lo() > 0 && d[2].lo() > 0 ? "met" : "not met");
        var g1 = intervals(res, 6);
        rep.line("  diagnostic, V1 contour gain: gain(0) %s; gain(0)-gain(30) %s; gain(30)-gain(60) %s", g1[0], g1[1], g1[2]);
        return rep;
    }

    private static double[] col(List<double[]> res, int k) {
        double[] x = new double[res.size()];
        for (int i = 0; i < x.length; i++) x[i] = res.get(i)[k];
        return x;
    }

    // ------------------------------------------------------------------ the isolated element, by angle

    /** One element of strength 0.2 at (20, 48) on the doubled canvas, at 0 to 90 degrees: its own response, by plane and by area. */
    static String isolated(Setting st, int threads) {
        var sb = new StringBuilder("C2b redraw diagnostic: isolated element (strength 0.2, centre (20, 48)), luminance-weighted mean z over its pixels\n");
        sb.append("angle  pixels  V1 p0   V1 p1   V1 max  V2 p0   V2 p1   V2 max\n");
        var rows = pmap(Arrays.stream(ISO_ANGLES).boxed().toList(), deg -> {
            var p = patch(new El(20, 48, deg), .2);
            double[] im = new double[ROWS * COLS];
            for (int i = 0; i < p.px().length; i++) im[p.px()[i]] = p.lum()[i];
            var s = LaminartCapabilityKit.settle(st, new Scene.Raster(ROWS, COLS, im), 0, 0, 0).kit().snap();
            return String.format(Locale.ROOT, "%4.0f   %4d    %.4f  %.4f  %.4f  %.4f  %.4f  %.4f", deg, p.px().length, plane(s, false, 0, p), plane(s, false, 1, p),
                                 response(s, false, p), plane(s, true, 0, p), plane(s, true, 1, p), response(s, true, p));
        }, threads);
        for (var r : rows) sb.append(r).append('\n');
        return sb.toString();
    }

    private static double plane(Snap s, boolean area2, int plane, Patch p) {
        double sum = 0, w = 0;
        for (int i = 0; i < p.px().length; i++) {
            sum += p.lum()[i] * Math.max(0, s.z(area2, plane, p.px()[i] / s.cols(), p.px()[i] % s.cols()));
            w += p.lum()[i];
        }
        return sum / w;
    }
}
