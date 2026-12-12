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
 *
 * <p>Readout (lamina-c24): an element's response is the unweighted mean of [z]+ over its footprint, its pixels and their 8-neighbour ring
 * ({@link ElementFootprint}), because a bar two cells thick has its boundary response on the rows beside it.
 */
final class LaminartC2bRedraw {

    private LaminartC2bRedraw() {}

    /**
     * One picture scale. {@link #DOUBLED} is the 40 x 96 redraw of 2026-12-10 (measure {@code c2b2}); {@link #ORIGINAL} is the
     * 20 x 48 redraw at the old C2b's own scale (measure {@code c2b3}). The path's first row and column are
     * base + step x U[0, n) (continuous coordinates, on pixel edges); distractor centres are integers base + U[0, n).
     * With {@code pixelApart} a distractor is also rejected when its rendered pixels share a pixel with any path element as rendered at any
     * beta in either arrangement, or with a distractor already placed (needed at the original scale, where a centre distance of 5 leaves a
     * gap of 0.53 between two bars; added 2026-12-10 before any circuit run on {@link #ORIGINAL}, after the render check showed the sharing).
     */
    record Geo(String name, int rows, int cols, int spacing, int distN, double halfLen, double halfThick, double minDist, double shift,
               int r0Base, int r0Step, int r0N, int c0Base, int c0Step, int c0N, int dRowBase, int dRowN, int dColBase, int dColN, boolean pixelApart, boolean phased) {
        /** The c2b2 and c2b3 pictures: centres on pixel edges and integers, luminance-matched elements ({@link LaminartC2b4} is the other kind). */
        Geo(String name, int rows, int cols, int spacing, int distN, double halfLen, double halfThick, double minDist, double shift,
            int r0Base, int r0Step, int r0N, int c0Base, int c0Step, int c0N, int dRowBase, int dRowN, int dColBase, int dColN, boolean pixelApart) {
            this(name, rows, cols, spacing, distN, halfLen, halfThick, minDist, shift, r0Base, r0Step, r0N, c0Base, c0Step, c0N, dRowBase, dRowN, dColBase, dColN, pixelApart, false);
        }

        double area() { return 4 * halfLen * halfThick; }

        /** The measure's name in records: c2b2, c2b3 or (phased, drive-equalized, {@link LaminartC2b4}) c2b4. */
        String measure() { return phased ? "c2b4" : this == DOUBLED ? "c2b2" : "c2b3"; }
    }

    static final Geo DOUBLED = new Geo("doubled 40x96", 40, 96, 16, 36, 4, 2, 10, 6, 12, 2, 9, 12, 2, 6, 5, 31, 5, 87, false);
    static final Geo ORIGINAL = new Geo("original 20x48", 20, 48, 8, 18, 2, 1, 5, 3, 6, 1, 9, 6, 1, 6, 3, 15, 3, 43, true);

    static final int ROWS = DOUBLED.rows(), COLS = DOUBLED.cols(), PATH_N = 5, SS = 8;
    static final double SHIFT = DOUBLED.shift();
    static final double AREA = DOUBLED.area();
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

    record Stim(Scene.Raster raster, Patch[] path, Patch[] distractors) {
        /** The readout cells of the path elements then the distractors ({@link ElementFootprint#exclusive}: a cell two footprints share belongs to neither). */
        int[][] footprints() {
            int[][] px = new int[path.length + distractors.length][];
            for (int i = 0; i < path.length; i++) px[i] = path[i].px();
            for (int i = 0; i < distractors.length; i++) px[path.length + i] = distractors[i].px();
            return ElementFootprint.exclusive(raster.rows(), raster.cols(), px);
        }
    }

    static Recipe recipe(Random rng) { return recipe(DOUBLED, rng); }

    static Recipe recipe(Geo g, Random rng) {
        if (g.phased()) return LaminartC2b4.recipe(g, rng);
        double strength = .10 + .20 * rng.nextDouble();
        double r0 = g.r0Base() + g.r0Step() * rng.nextInt(g.r0N()), c0 = g.c0Base() + g.c0Step() * rng.nextInt(g.c0N());
        El[] path = new El[PATH_N], stag = new El[PATH_N];
        int[] sign = new int[PATH_N];
        for (int i = 0; i < PATH_N; i++) {
            path[i] = new El(r0, c0 + i * g.spacing(), 0);
            stag[i] = new El(r0 + (i % 2 == 0 ? g.shift() : -g.shift()), c0 + i * g.spacing(), 0);
            sign[i] = rng.nextBoolean() ? 1 : -1;
        }
        List<El> all = new ArrayList<>(List.of(path));
        all.addAll(List.of(stag));
        boolean[] used = new boolean[g.rows() * g.cols()];
        if (g.pixelApart()) for (El[] arm : new El[][] {path, stag}) for (int i = 0; i < PATH_N; i++) for (double beta : BETAS) {
            for (int q : patch(g, new El(arm[i].row(), arm[i].col(), sign[i] * beta), 1).px()) used[q] = true;
        }
        List<El> dist = new ArrayList<>();
        int tries = 0;
        while (dist.size() < g.distN() && tries++ < 50000) {
            double r = g.dRowBase() + rng.nextInt(g.dRowN()), c = g.dColBase() + rng.nextInt(g.dColN());
            boolean ok = true;
            for (El e : all) if (Math.hypot(e.row() - r, e.col() - c) < g.minDist()) ok = false;
            double deg = 180 * rng.nextDouble();
            if (!ok) continue;
            El d = new El(r, c, deg);
            if (g.pixelApart()) {
                int[] px = patch(g, d, 1).px();
                boolean clash = false;
                for (int q : px) if (used[q]) clash = true;
                if (clash) continue;
                for (int q : px) used[q] = true;
            }
            dist.add(d);
            all.add(d);
        }
        return new Recipe(strength, path, sign, stag, dist.toArray(El[]::new));
    }

    /** The element at 8x8 subsamples per pixel, box-filtered, scaled to a summed luminance of strength x AREA. */
    static Patch patch(El e, double strength) { return patch(DOUBLED, e, strength); }

    static Patch patch(Geo g, El e, double strength) {
        if (g.phased()) return LaminartC2b4.patch(g, e, strength);
        double th = Math.toRadians(e.deg()), ct = Math.cos(th), st = Math.sin(th);
        double ext = Math.hypot(g.halfLen(), g.halfThick());
        int r0 = (int) Math.floor(e.row() - ext), r1 = (int) Math.ceil(e.row() + ext), c0 = (int) Math.floor(e.col() - ext), c1 = (int) Math.ceil(e.col() + ext);
        if (r0 < 0 || c0 < 0 || r1 > g.rows() || c1 > g.cols()) throw new IllegalArgumentException("element leaves the image: " + e);
        var px = new ArrayList<Integer>();
        var cov = new ArrayList<Double>();
        double total = 0;
        for (int r = r0; r < r1; r++) for (int c = c0; c < c1; c++) {
            int in = 0;
            for (int a = 0; a < SS; a++) for (int b = 0; b < SS; b++) {
                double dy = r + (a + .5) / SS - e.row(), dx = c + (b + .5) / SS - e.col();
                double along = dx * ct + dy * st, perp = -dx * st + dy * ct;
                if (Math.abs(along) <= g.halfLen() && Math.abs(perp) <= g.halfThick()) in++;
            }
            if (in == 0) continue;
            px.add(r * g.cols() + c);
            double f = in / (double) (SS * SS);
            cov.add(f);
            total += f;
        }
        double scale = g.area() / total;
        double[] lum = new double[px.size()];
        for (int i = 0; i < lum.length; i++) lum[i] = strength * cov.get(i) * scale;
        return new Patch(px.stream().mapToInt(Integer::intValue).toArray(), lum);
    }

    /** The scene: path elements at +-beta (signs from the recipe), collinear or staggered; the distractors identical either way. */
    static Stim render(Recipe rc, double beta, boolean staggered) { return render(DOUBLED, rc, beta, staggered); }

    static Stim render(Geo g, Recipe rc, double beta, boolean staggered) {
        double[] im = new double[g.rows() * g.cols()];
        boolean[] used = new boolean[g.rows() * g.cols()];
        Patch[] path = new Patch[PATH_N], dist = new Patch[rc.distractors().length];
        for (int i = 0; i < PATH_N; i++) {
            El c = (staggered ? rc.staggered() : rc.path())[i];
            path[i] = patch(g, new El(c.row(), c.col(), rc.sign()[i] * beta), rc.strength());
        }
        for (int i = 0; i < dist.length; i++) dist[i] = patch(g, rc.distractors()[i], rc.strength());
        for (var group : new Patch[][] {path, dist}) for (var p : group) for (int i = 0; i < p.px().length; i++) {
            if (used[p.px()[i]]) throw new IllegalStateException("two elements share a pixel");
            used[p.px()[i]] = true;
            im[p.px()[i]] = p.lum()[i];
        }
        return new Stim(new Scene.Raster(g.rows(), g.cols(), im), path, dist);
    }

    /**
     * Mean over the element's footprint (its pixels and their 8-neighbour ring, {@link ElementFootprint}) of the largest [z]+ over the planes
     * (two, or K with lamina-jho's planes). Alone in its picture: for an element among others use {@link Stim#footprints}.
     */
    static double response(Snap s, boolean area2, Patch p) {
        return ElementFootprint.mean(s, area2, -1, ElementFootprint.of(s.rows(), s.cols(), p.px()));
    }

    /** The same over each element's own readout cells, averaged over the elements. */
    static double mean(Snap s, boolean area2, int[][] cells) {
        double t = 0;
        for (int[] c : cells) t += ElementFootprint.mean(s, area2, -1, c);
        return t / cells.length;
    }

    // ------------------------------------------------------------------ the render check (no circuit)

    static String renderCheck(long seed, int stimuli) { return renderCheck(DOUBLED, seed, stimuli); }

    static String renderCheck(Geo g, long seed, int stimuli) {
        var sb = new StringBuilder("C2b redraw render check, " + g.name() + "\n");
        final double AREA = g.area(), SHIFT = g.shift(), MIN_DIST = g.minDist();
        final int ROWS = g.rows(), COLS = g.cols(), DIST_N = g.distN(), SPACING = g.spacing();
        final double HALF_LEN = g.halfLen(), HALF_THICK = g.halfThick();
        final double cy = ROWS / 2, cx = COLS / 2;
        var f = (java.util.function.BiConsumer<String, Object[]>) (fmt, a) -> sb.append(String.format(Locale.ROOT, fmt, a)).append('\n');
        int kn = LaminartData.kernel("w-plus-r1-k1", Bin.CENTRE).n();
        f.accept("W+ kernel %dx%d (reach %d cells); end-to-end gap of collinear path bars %.0f cells", new Object[] {kn, kn, kn / 2, SPACING - 2 * HALF_LEN});
        f.accept("One element, strength 0.2, centre (%.0f, %.0f): summed luminance (target %.4f), pixels with luminance, peak luminance", new Object[] {cy, cx, .2 * AREA});
        Patch[] iso = new Patch[ISO_ANGLES.length];
        for (int j = 0; j < iso.length; j++) {
            iso[j] = patch(g, new El(cy, cx, ISO_ANGLES[j]), .2);
            f.accept("  %2.0f deg  sum %.6f  pixels %2d  peak %.4f", new Object[] {ISO_ANGLES[j], iso[j].sum(), iso[j].px().length, Arrays.stream(iso[j].lum()).max().orElse(0)});
        }
        f.accept("Largest absolute difference between the rasters of two angles (0 means identical pixel patterns):", new Object[0]);
        double minOff = Double.POSITIVE_INFINITY;
        for (int a = 0; a < iso.length; a++) {
            var row = new StringBuilder(String.format(Locale.ROOT, "  %2.0f:", ISO_ANGLES[a]));
            for (int b = 0; b < iso.length; b++) {
                double d = maxDiff(g, iso[a], iso[b]);
                row.append(String.format(Locale.ROOT, " %.4f", d));
                if (a != b && ISO_ANGLES[a] <= 60 && ISO_ANGLES[b] <= 60) minOff = Math.min(minOff, d);
            }
            sb.append(row).append('\n');
        }
        f.accept("  smallest off-diagonal difference among 0/15/30/45/60: %.4f (%.1f%% of the 0.2 strength)", new Object[] {minOff, 100 * minOff / .2});
        double worstSum = 0, worstStag = 0, worstDist = 0, minGap = Double.POSITIVE_INFINITY;
        int nElems = 0, dMin = Integer.MAX_VALUE, dMax = 0, shared = 0;
        double dSum = 0;
        for (int i = 0; i < stimuli; i++) {
            var rc = recipe(g, rng(seed, i));
            dMin = Math.min(dMin, rc.distractors().length);
            dMax = Math.max(dMax, rc.distractors().length);
            dSum += rc.distractors().length;
            for (double beta : BETAS) {
                Stim coll, stag;
                try {
                    coll = render(g, rc, beta, false);
                    stag = render(g, rc, beta, true);
                } catch (IllegalStateException | IllegalArgumentException ex) {
                    shared++;
                    continue;
                }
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
        f.accept("  (stimulus, beta) pairs where render threw (two elements share a pixel, or one leaves the image): %d of %d", new Object[] {shared, stimuli * BETAS.length});
        f.accept("  smallest centre distance between two elements drawn together (either arm) %.2f (minimum asked %.0f; an element's half-extent is %.2f)", new Object[] {minGap, MIN_DIST, Math.hypot(HALF_LEN, HALF_THICK)});
        return sb.toString();
    }

    private static double maxDiff(Geo g, Patch a, Patch b) {
        double[] x = new double[g.rows() * g.cols()], y = new double[g.rows() * g.cols()];
        for (int i = 0; i < a.px().length; i++) x[a.px()[i]] = a.lum()[i];
        for (int i = 0; i < b.px().length; i++) y[b.px()[i]] = b.lum()[i];
        double m = 0;
        for (int i = 0; i < x.length; i++) m = Math.max(m, Math.abs(x[i] - y[i]));
        return m;
    }

    // ------------------------------------------------------------------ the measure

    /**
     * [0..2] gain V2 at beta 0, 30, 60 (collinear minus staggered path-element mean); [3..5] the old Delta (path minus distractors, collinear arm); [6..8] V1 gain.
     * When a job carries the path elements' V2 response by plane (lamina-jho, entries 4 on), columns 9 on are those, per (beta, arm: collinear then staggered, plane).
     */
    static List<double[]> assemble(List<double[]> jobs, int count) {
        var out = new ArrayList<double[]>();
        for (int i = 0; i < count; i++) {
            int planes = jobs.get(i * BETAS.length * 2).length - 4;
            double[] r = new double[9 + BETAS.length * 2 * planes];
            for (int j = 0; j < BETAS.length; j++) fillBeta(r, j, jobs.get((i * BETAS.length + j) * 2), jobs.get((i * BETAS.length + j) * 2 + 1), planes);
            out.add(r);
        }
        return out;
    }

    /** Beta {@code j}'s columns of one stimulus's row (see {@link #assemble}) from its collinear and staggered job results. */
    static void fillBeta(double[] r, int j, double[] coll, double[] stag, int planes) {
        r[j] = coll[0] - stag[0];
        r[3 + j] = coll[0] - coll[2];
        r[6 + j] = coll[1] - stag[1];
        for (int k = 0; k < planes; k++) {
            r[9 + (j * 2) * planes + k] = coll[4 + k];
            r[9 + (j * 2 + 1) * planes + k] = stag[4 + k];
        }
    }

    /** The columns of a row that beta {@code j} fills, in order: gain V2, old Delta, gain V1, then its collinear and staggered plane responses. */
    static int[] betaColumns(int j, int planes) {
        int[] c = new int[3 + 2 * planes];
        c[0] = j;
        c[1] = 3 + j;
        c[2] = 6 + j;
        for (int k = 0; k < 2 * planes; k++) c[3 + k] = 9 + (j * 2) * planes + k;
        return c;
    }

    /** {path V2, path V1, distractor V2, distractor V1, then the path elements' V2 response in each plane} of one (stimulus, beta, arm). */
    static double[] one(Geo g, Setting st, long seed, int stim, int j, boolean staggered) {
        var rc = recipe(g, rng(seed, stim));
        var sc = render(g, rc, BETAS[j], staggered);
        var s = LaminartCapabilityKit.settle(st, sc.raster(), 0, 0, 0).kit().snap();
        int[][] fp = sc.footprints(), onPath = Arrays.copyOfRange(fp, 0, sc.path().length), onDist = Arrays.copyOfRange(fp, sc.path().length, fp.length);
        double[] out = new double[4 + s.planes()];
        out[0] = mean(s, true, onPath);
        out[1] = mean(s, false, onPath);
        out[2] = mean(s, true, onDist);
        out[3] = mean(s, false, onDist);
        for (int k = 0; k < s.planes(); k++) {
            double t = 0;
            for (int[] cells : onPath) t += ElementFootprint.mean(s, true, k, cells);
            out[4 + k] = t / onPath.length;
        }
        return out;
    }

    static void grow(Geo g, List<double[]> res, int n, Setting st, long seed, int threads) {
        var jobs = new ArrayList<int[]>();
        for (int i = res.size(); i < n; i++) for (int j = 0; j < BETAS.length; j++) for (int a = 0; a < 2; a++) jobs.add(new int[] {i, j, a});
        var done = pmap(jobs, jb -> one(g, st, seed, jb[0], jb[1], jb[2] == 1), threads);
        res.addAll(assemble(done, n - res.size()));
    }

    /** gain(0); gain(0) - gain(30); gain(30) - gain(60), from columns {a, b, c} of the per-stimulus results. */
    static Ci[] intervals(List<double[]> res, int c0) { return intervals(res, c0, Double.NaN); }

    /** The same at the multiplier of the look with {@code res.size()} samples ({@link LaminartCapabilityKit#tBound}), the rule that spends alpha. */
    static Ci[] spentIntervals(List<double[]> res, int c0) { return intervals(res, c0, LaminartCapabilityKit.tBound(res.size())); }

    private static Ci[] intervals(List<double[]> res, int c0, double mult) {
        int n = res.size();
        double[] a = new double[n], p01 = new double[n], p12 = new double[n];
        for (int i = 0; i < n; i++) {
            a[i] = res.get(i)[c0];
            p01[i] = res.get(i)[c0] - res.get(i)[c0 + 1];
            p12[i] = res.get(i)[c0 + 1] - res.get(i)[c0 + 2];
        }
        return new Ci[] {tCi(a, mult), tCi(p01, mult), tCi(p12, mult)};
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

    static Report c2b(Setting st, long seed, int threads) { return c2b(DOUBLED, st, seed, threads); }

    static Report c2b(Geo g, Setting st, long seed, int threads) {
        var rep = new Report();
        rep.line("C2b redraw, %s (equal-energy elements, contour gain = collinear minus staggered), kit, setting %s, seed %d", g.name(), st, seed);
        var res = new ArrayList<double[]>();
        int n = FIRST;
        grow(g, res, n, st, seed, threads);
        while (verdict(spentIntervals(res, 0)) == 0 && n < MAX) grow(g, res, n += 12, st, seed, threads);
        for (int i = 0; i < res.size(); i++) {
            var r = res.get(i);
            rep.line("SAMPLE %s %d gainV2 %.4f %.4f %.4f deltaV2 %.4f %.4f %.4f gainV1 %.4f %.4f %.4f", g.measure(), i, r[0], r[1], r[2], r[3], r[4], r[5], r[6], r[7], r[8]);
        }
        for (int j = 0; j < BETAS.length; j++) rep.line("  beta %2.0f  contour gain V2 %s", BETAS[j], tCi(col(res, j)));
        var c = spentIntervals(res, 0);
        rep.line("  intervals at look %d (n = %d), t multiplier %.3f:", res.size() / FIRST, res.size(), LaminartCapabilityKit.tBound(res.size()));
        rep.line("  gain(0) %s; gain(0)-gain(30) %s; gain(30)-gain(60) %s", c[0], c[1], c[2]);
        rep.met = c[0].lo() > 0 && c[1].lo() > 0 && c[2].lo() > 0;
        rep.line("C2b redraw (%s) %s", g.name(), rep.met ? "MET" : "NOT MET");
        var d = spentIntervals(res, 3);
        for (int j = 0; j < BETAS.length; j++) rep.line("  diagnostic, old Delta on the new rendering, beta %2.0f: %s", BETAS[j], tCi(col(res, 3 + j)));
        rep.line("  diagnostic, old Delta intervals: Delta(0) %s; paired 0-30 %s; paired 30-60 %s (would be %s)", d[0], d[1], d[2],
                 d[0].lo() > 0 && d[1].lo() > 0 && d[2].lo() > 0 ? "met" : "not met");
        var g1 = spentIntervals(res, 6);
        rep.line("  diagnostic, V1 contour gain: gain(0) %s; gain(0)-gain(30) %s; gain(30)-gain(60) %s", g1[0], g1[1], g1[2]);
        int planes = (res.get(0).length - 9) / (2 * BETAS.length);
        if (planes > 0) {
            rep.line("  diagnostic, the path elements' V2 response by plane (mean over %d stimuli): collinear / staggered / difference", res.size());
            for (int j = 0; j < BETAS.length; j++) {
                var sb = new StringBuilder(String.format(Locale.ROOT, "    beta %2.0f", BETAS[j]));
                for (int k = 0; k < planes; k++) {
                    double coll = 0, stag = 0;
                    for (var r : res) {
                        coll += r[9 + (j * 2) * planes + k];
                        stag += r[9 + (j * 2 + 1) * planes + k];
                    }
                    sb.append(String.format(Locale.ROOT, "  p%d %.4f/%.4f/%+.4f", k, coll / res.size(), stag / res.size(), (coll - stag) / res.size()));
                }
                rep.line("%s", sb);
            }
        }
        return rep;
    }

    private static double[] col(List<double[]> res, int k) {
        double[] x = new double[res.size()];
        for (int i = 0; i < x.length; i++) x[i] = res.get(i)[k];
        return x;
    }

    // ------------------------------------------------------------------ the isolated element, by angle

    /** One element of strength 0.2 at (20, 48) on the doubled canvas, at 0 to 90 degrees: its own response, by plane and by area. */
    static String isolated(Setting st, int threads) { return isolated(DOUBLED, st, threads); }

    static String isolated(Geo g, Setting st, int threads) {
        final double cy = g.rows() / 2 + (g.phased() ? .31 : 0), cx = g.cols() / 2 + (g.phased() ? .57 : 0); // a phased element is drawn off the pixel grid, at the same fixed sub-pixel offset at every angle
        var sb = new StringBuilder(String.format(Locale.ROOT, "C2b redraw diagnostic, %s: isolated element (strength 0.2, centre (%.0f, %.0f)), mean z over its footprint (pixels and 8-neighbour ring)%n", g.name(), cy, cx));
        int planes = st.orientations();
        var hdr = new StringBuilder("angle  pixels");
        for (var area : new String[] {"V1", "V2"}) {
            for (int k = 0; k < planes; k++) hdr.append(String.format(Locale.ROOT, "  %s p%-3d", area, k));
            hdr.append(String.format(Locale.ROOT, "  %s max ", area));
        }
        sb.append(hdr).append('\n');
        var rows = pmap(Arrays.stream(ISO_ANGLES).boxed().toList(), deg -> {
            var p = patch(g, new El(cy, cx, deg), .2);
            double[] im = new double[g.rows() * g.cols()];
            for (int i = 0; i < p.px().length; i++) im[p.px()[i]] = p.lum()[i];
            var s = LaminartCapabilityKit.settle(st, new Scene.Raster(g.rows(), g.cols(), im), 0, 0, 0).kit().snap();
            var row = new StringBuilder(String.format(Locale.ROOT, "%4.0f   %4d  ", deg, p.px().length));
            for (boolean area2 : new boolean[] {false, true}) {
                for (int k = 0; k < planes; k++) row.append(String.format(Locale.ROOT, "  %.4f", plane(s, area2, k, p)));
                row.append(String.format(Locale.ROOT, "  %.4f", response(s, area2, p)));
            }
            return row.toString();
        }, threads);
        for (var r : rows) sb.append(r).append('\n');
        return sb.toString();
    }

    /** Mean [z]+ in one plane over the element's footprint. */
    static double plane(Snap s, boolean area2, int plane, Patch p) {
        return ElementFootprint.mean(s, area2, plane, ElementFootprint.of(s.rows(), s.cols(), p.px()));
    }
}
