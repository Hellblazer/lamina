// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.El;
import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.Geo;
import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.Patch;
import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.Recipe;
import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.Stim;
import com.hellblazer.lamina.stats.SeedStreams;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import static com.hellblazer.lamina.cortical.laminart.LaminartCapability.rng;

/**
 * lamina-ucl: the C2b stimulus of RDR-101 Step 4's c2b4 revision. The gain, staggering, sequential rule and readout are c2b3's
 * ({@link LaminartC2bRedraw}); what changes is what is drawn, because c2b3 did not measure what C2b claims:
 *
 * <ul>
 * <li>The element is a bar 12 long and 1 thick (half length 6, half thickness 0.5). At K = 2 it is tuned at every angle and at K = 12 the
 * production front end puts its footprint-summed response on the element's own plane at every angle and phase tried (RDR-101 Step 4); a
 * 4 x 2 bar does neither.
 * <li>Every element, path or distractor, at every angle, is drawn at a random sub-pixel phase: its centre is an integer plus U[0, 1) in
 * each coordinate (the staggered twin is the same element moved by whole rows, so it keeps its phase). c2b3 put path centres on pixel
 * edges and distractor centres on integers, so its 0-degree element was a binary block and the oblique ones anti-aliased.
 * <li>Every element is scaled to the same retinal drive, sum |u| of eqs 1 to 3 (u+ plus u-, {@link LaminartFrontEnd#retina}), not the same
 * summed luminance: strength s means the drive of a pixel-aligned 12 x 1 bar of luminance s. The retina is linear, so the scale is exact.
 * <li>No two elements of one picture share a footprint cell (their pixels and the 8-neighbour ring, {@link ElementFootprint}): a
 * distractor is placed only where its footprint misses the footprints of every path element at beta 0, 30 and 60 in both arrangements
 * and of the distractors already placed, and the path elements of one picture are checked the same way.
 * </ul>
 *
 * <p>Geometry in absolute cells, as the kernels are: a path of five at spacing 16 (collinear end-to-end gap 4, inside W+'s reach of 6, as
 * c2b3's), the staggered arm 3 rows up or down (neighbours 6 rows apart, as c2b3's), the canvas 36 x 88.
 */
final class LaminartC2b4 {

    private LaminartC2b4() {}

    /** Sub-samples per pixel side of the coverage (c2b2 and c2b3 use 8). */
    static final int SS = 16;

    /** Rows and columns a path element's pixels stay away from the border (so its whole footprint is inside the canvas). */
    static final int MARGIN = 1;

    /**
     * The c2b4 picture. The path's first row is 13 to 18 plus U[0, 1) and its first column 8 to 11 plus U[0, 1); distractor centres are
     * 1 to 34 and 1 to 86 plus U[0, 1); {@code minDist} is unused (footprints decide). The path's band (a 60 degree element's vertical
     * half extent 5.45, the staggered arm's 3 rows, the phase, the footprint ring) is 22 rows; the rest of the canvas is the distractors'.
     */
    static final Geo GEO = new Geo("c2b4 36x88", 36, 88, 16, 18, 6, .5, 0, 3, 13, 1, 6, 8, 1, 4, 1, 34, 1, 86, true, true);

    /** An element's pixels (row * cols + col) and the covered fraction of each. */
    record Cov(int[] px, double[] cov) {}

    /** The element's coverage at {@link #SS} x {@link #SS} sub-samples per pixel; throws when it leaves the image. */
    static Cov coverage(Geo g, El e) { return scan(g, e, null); }

    /**
     * The coverage, or null as soon as a covered pixel is nearer the border than {@link #MARGIN} or has a cell of its 3 x 3 neighbourhood
     * in {@code blocked} (so the element's footprint would meet a blocked cell). With {@code blocked} null nothing is rejected. Same pixels,
     * same coverages as a full scan: the early exit only saves the rest of the work.
     */
    static Cov scan(Geo g, El e, boolean[] blocked) {
        double th = Math.toRadians(e.deg()), ct = Math.cos(th), st = Math.sin(th);
        double ext = Math.hypot(g.halfLen(), g.halfThick());
        int r0 = (int) Math.floor(e.row() - ext), r1 = (int) Math.ceil(e.row() + ext), c0 = (int) Math.floor(e.col() - ext), c1 = (int) Math.ceil(e.col() + ext);
        if (r0 < 0 || c0 < 0 || r1 > g.rows() || c1 > g.cols()) throw new IllegalArgumentException("element leaves the image: " + e);
        var px = new ArrayList<Integer>();
        var cov = new ArrayList<Double>();
        for (int r = r0; r < r1; r++) {
            for (int c = c0; c < c1; c++) {
                int in = 0;
                for (int a = 0; a < SS; a++) {
                    for (int b = 0; b < SS; b++) {
                        double dy = r + (a + .5) / SS - e.row(), dx = c + (b + .5) / SS - e.col();
                        double along = dx * ct + dy * st, perp = -dx * st + dy * ct;
                        if (Math.abs(along) <= g.halfLen() && Math.abs(perp) <= g.halfThick()) in++;
                    }
                }
                if (in == 0) continue;
                if (blocked != null) {
                    if (r < MARGIN || c < MARGIN || r >= g.rows() - MARGIN || c >= g.cols() - MARGIN) return null;
                    for (int dr = -1; dr <= 1; dr++) for (int dc = -1; dc <= 1; dc++) if (blocked[(r + dr) * g.cols() + c + dc]) return null;
                }
                px.add(r * g.cols() + c);
                cov.add(in / (double) (SS * SS));
            }
        }
        return new Cov(px.stream().mapToInt(Integer::intValue).toArray(), cov.stream().mapToDouble(Double::doubleValue).toArray());
    }

    /**
     * Whether a point on the element's axis (spaced one cell apart, from end to end) lies in a pixel whose 3 x 3 neighbourhood meets {@code blocked}.
     * Such a point is inside the bar, so its pixel is covered and the footprint would meet the blocked cell: an exact, cheap rejection that
     * {@link #scan} would reach later.
     */
    static boolean axisClashes(Geo g, El e, boolean[] blocked) {
        double th = Math.toRadians(e.deg()), ct = Math.cos(th), st = Math.sin(th);
        for (double t = -g.halfLen(); t <= g.halfLen(); t += 1) {
            int r = (int) Math.floor(e.row() + t * st), c = (int) Math.floor(e.col() + t * ct);
            if (r < MARGIN || c < MARGIN || r >= g.rows() - MARGIN || c >= g.cols() - MARGIN) return true;
            for (int dr = -1; dr <= 1; dr++) for (int dc = -1; dc <= 1; dc++) if (blocked[(r + dr) * g.cols() + c + dc]) return true;
        }
        return false;
    }

    /** Whether every pixel of the element is at least {@link #MARGIN} from the border, so its footprint is not clipped. */
    static boolean inside(Geo g, int[] px) {
        for (int p : px) {
            int r = p / g.cols(), c = p % g.cols();
            if (r < MARGIN || c < MARGIN || r >= g.rows() - MARGIN || c >= g.cols() - MARGIN) return false;
        }
        return true;
    }

    // ------------------------------------------------------------------ retinal drive

    private static final ConcurrentHashMap<String, LaminartFrontEnd> FRONT = new ConcurrentHashMap<>();

    private static LaminartFrontEnd front(Geo g) {
        return FRONT.computeIfAbsent(g.rows() + "x" + g.cols(), k -> new LaminartFrontEnd(new LaminartLattice(g.rows(), g.cols(), 2), 1));
    }

    /** Sum of |u| (u+ plus u- of eqs 1 to 3, the production retina) over the lattice for an image of the given luminances. */
    static double drive(Geo g, int[] px, double[] lum) {
        int n = g.rows() * g.cols();
        float[] im = new float[n], up = new float[n], um = new float[n];
        for (int i = 0; i < px.length; i++) im[px[i]] = (float) lum[i];
        front(g).retina(im, 0, up, um, 0);
        double sum = 0;
        for (int i = 0; i < n; i++) sum += up[i] + um[i];
        return sum;
    }

    /** The drive of a pixel-aligned horizontal bar of the geometry's length and thickness at luminance 1: the unit of strength. */
    static double referenceDrive(Geo g) {
        if (g.halfThick() != .5) throw new IllegalArgumentException("the reference bar is one pixel thick");
        var c = coverage(g, new El(g.rows() / 2 + .5, g.cols() / 2, 0));
        for (double v : c.cov()) if (v != 1) throw new IllegalStateException("the reference bar is not pixel-aligned");
        return drive(g, c.px(), c.cov());
    }

    private static final ConcurrentHashMap<String, Double> REFERENCE = new ConcurrentHashMap<>();

    static double unit(Geo g) { return REFERENCE.computeIfAbsent(g.name(), k -> referenceDrive(g)); }

    /** The element drawn at its sub-pixel position and scaled so that its sum |u| is {@code strength} times {@link #unit}. */
    static Patch patch(Geo g, El e, double strength) {
        var c = coverage(g, e);
        double scale = strength * unit(g) / drive(g, c.px(), c.cov());
        double[] lum = new double[c.cov().length];
        for (int i = 0; i < lum.length; i++) lum[i] = c.cov()[i] * scale;
        return new Patch(c.px(), lum);
    }

    // ------------------------------------------------------------------ the recipe

    static Recipe recipe(Geo g, Random rng) {
        final int pathN = LaminartC2bRedraw.PATH_N;
        double strength = .10 + .20 * rng.nextDouble();
        double r0 = g.r0Base() + g.r0Step() * rng.nextInt(g.r0N()), c0 = g.c0Base() + g.c0Step() * rng.nextInt(g.c0N());
        El[] path = new El[pathN], stag = new El[pathN];
        int[] sign = new int[pathN];
        for (int i = 0; i < pathN; i++) {
            double pr = rng.nextDouble(), pc = rng.nextDouble(); // the sub-pixel phase of element i, both arms
            path[i] = new El(r0 + pr, c0 + i * g.spacing() + pc, 0);
            stag[i] = new El(r0 + pr + (i % 2 == 0 ? g.shift() : -g.shift()), c0 + i * g.spacing() + pc, 0);
            sign[i] = rng.nextBoolean() ? 1 : -1;
        }
        boolean[] blocked = new boolean[g.rows() * g.cols()];
        for (El[] arm : new El[][] {path, stag}) {
            for (double beta : LaminartC2bRedraw.BETAS) {
                int[][] px = new int[pathN][];
                for (int i = 0; i < pathN; i++) {
                    px[i] = coverage(g, new El(arm[i].row(), arm[i].col(), sign[i] * beta)).px();
                    if (!inside(g, px[i])) throw new IllegalStateException("a path element leaves the canvas: row " + arm[i].row() + ", beta " + beta);
                    for (int cell : ElementFootprint.of(g.rows(), g.cols(), px[i])) blocked[cell] = true;
                }
                if (ElementFootprint.shared(g.rows(), g.cols(), px) > 0) throw new IllegalStateException("two path elements share a footprint cell at beta " + beta);
            }
        }
        List<El> dist = new ArrayList<>();
        int tries = 0;
        while (dist.size() < g.distN() && tries++ < 50000) {
            double r = g.dRowBase() + rng.nextInt(g.dRowN()) + rng.nextDouble(), c = g.dColBase() + rng.nextInt(g.dColN()) + rng.nextDouble();
            double deg = 180 * rng.nextDouble();
            El d = new El(r, c, deg);
            if (axisClashes(g, d, blocked)) continue;
            Cov cv;
            try {
                cv = scan(g, d, blocked);
            } catch (IllegalArgumentException leaves) {
                continue;
            }
            if (cv == null) continue; // a pixel too near the border, or a footprint cell already taken
            int[] fp = ElementFootprint.of(g.rows(), g.cols(), cv.px());
            for (int cell : fp) blocked[cell] = true;
            dist.add(d);
        }
        return new Recipe(strength, path, sign, stag, dist.toArray(El[]::new));
    }

    // ------------------------------------------------------------------ the render check (no circuit)

    /** The render check of c2b4: what the design promises, counted over {@code stimuli} stimuli of {@code seed}. */
    static String renderCheck(long seed, int stimuli) {
        Geo g = GEO;
        var sb = new StringBuilder("C2b4 render check, " + g.name() + "\n");
        var f = (java.util.function.BiConsumer<String, Object[]>) (fmt, a) -> sb.append(String.format(Locale.ROOT, fmt, a)).append('\n');
        double unit = unit(g);
        f.accept("Unit of strength: sum |u| of a pixel-aligned 12 x 1 bar at luminance 1 = %.6f (strength s means the drive s x this)", new Object[] {unit});
        f.accept("One element, strength 0.2, at U[0, 1) phases (seed %d, 24 phases per angle): sum |u| against strength x unit = %.6f; luminance sum and peak range", new Object[] {seed, .2 * unit});
        double worstIso = 0;
        for (double deg : LaminartC2bRedraw.ISO_ANGLES) {
            var r = SeedStreams.laminartC2b4PhaseRng(seed, deg);
            double lo = Double.POSITIVE_INFINITY, hi = 0, pLo = Double.POSITIVE_INFINITY, pHi = 0;
            for (int p = 0; p < 24; p++) {
                var pt = patch(g, new El(g.rows() / 2 + r.nextDouble(), g.cols() / 2 + r.nextDouble(), deg), .2);
                worstIso = Math.max(worstIso, Math.abs(drive(g, pt.px(), pt.lum()) / (.2 * unit) - 1));
                lo = Math.min(lo, pt.sum());
                hi = Math.max(hi, pt.sum());
                pLo = Math.min(pLo, Arrays.stream(pt.lum()).max().orElse(0));
                pHi = Math.max(pHi, Arrays.stream(pt.lum()).max().orElse(0));
            }
            f.accept("  %2.0f deg: luminance sum %.4f to %.4f, peak luminance %.4f to %.4f", new Object[] {deg, lo, hi, pLo, pHi});
        }
        f.accept("  largest relative drive error over those elements: %.2e", new Object[] {worstIso});
        double worstDrive = 0, worstStag = 0, worstDist = 0;
        int pictures = 0, withShared = 0, noGo = 0, dMin = Integer.MAX_VALUE, dMax = 0, elements = 0;
        double dSum = 0, angleSum = 0, phaseRowSum = 0, phaseColSum = 0;
        int dCount = 0, pathCount = 0;
        for (int i = 0; i < stimuli; i++) {
            Recipe rc;
            try {
                rc = recipe(g, rng(seed, i));
            } catch (IllegalStateException ex) {
                noGo++;
                continue;
            }
            dMin = Math.min(dMin, rc.distractors().length);
            dMax = Math.max(dMax, rc.distractors().length);
            dSum += rc.distractors().length;
            for (var d : rc.distractors()) {
                angleSum += Math.abs(d.deg() - 90);
                dCount++;
            }
            for (var e : rc.path()) {
                phaseRowSum += e.row() - Math.floor(e.row());
                phaseColSum += e.col() - Math.floor(e.col());
                pathCount++;
            }
            for (double beta : LaminartC2bRedraw.BETAS) {
                Stim coll = LaminartC2bRedraw.render(g, rc, beta, false), stag = LaminartC2bRedraw.render(g, rc, beta, true);
                for (var st : new Stim[] {coll, stag}) {
                    pictures++;
                    int np = st.path().length;
                    int[][] px = new int[np + st.distractors().length][];
                    for (int e = 0; e < px.length; e++) px[e] = e < np ? st.path()[e].px() : st.distractors()[e - np].px();
                    if (ElementFootprint.shared(g.rows(), g.cols(), px) > 0) withShared++;
                    for (var grp : new Patch[][] {st.path(), st.distractors()}) {
                        for (var p : grp) {
                            worstDrive = Math.max(worstDrive, Math.abs(drive(g, p.px(), p.lum()) / (rc.strength() * unit) - 1));
                            elements++;
                        }
                    }
                }
                for (int e = 0; e < rc.path().length; e++) {
                    int shift = (int) Math.round(rc.staggered()[e].row() - rc.path()[e].row()) * g.cols();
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
        }
        int n = stimuli - noGo;
        f.accept("Over %d stimuli (seed %d), each at beta 0, 30, 60, both arms (%d pictures, %d elements rendered):", new Object[] {stimuli, seed, pictures, elements});
        f.accept("  largest relative error of sum |u| against strength x unit over every element: %.2e", new Object[] {worstDrive});
        f.accept("  pictures in which two elements share a footprint cell: %d of %d; recipes with an unplaceable path element: %d", new Object[] {withShared, pictures, noGo});
        f.accept("  staggered path elements against their collinear twin (pixel indices shifted by %.0f rows, luminance): largest difference %s", new Object[] {g.shift(), worstStag});
        f.accept("  distractor rasters collinear arm against staggered arm: largest difference %s", new Object[] {worstDist});
        f.accept("  distractors per stimulus (attempted %d): min %d, mean %.1f, max %d; mean |angle - 90| of a distractor %.1f degrees (45 for U[0, 180))", new Object[] {g.distN(), dMin, dSum / n, dMax, angleSum / dCount});
        f.accept("  path element phases: mean row phase %.3f, mean column phase %.3f (0.5 for U[0, 1))", new Object[] {phaseRowSum / pathCount, phaseColSum / pathCount});
        return sb.toString();
    }
}
