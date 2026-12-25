// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Extras;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.stats.SeedStreams;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * The capability measures of lamina-n9v, declared before any run (bead text, restated here with the choices the bead
 * leaves open). Everything runs on the FP64 copy ({@link LaminartEquations}); the production confirmation reuses the same
 * scenes through the kit circuit.
 *
 * <p>Output threshold: z = 0.2 (eq 13's Gamma as printed), fixed for every setting, so a setting that moves Gamma cannot
 * move the bar. "Above threshold" is z above 0.2, "below" is z at or below it. Orientation planes: 0 vertical, 1
 * horizontal. Every measure reads layer 2/3 z.
 *
 * <ul>
 * <li>C1, stable rest. Blank input, no attention. (a) 12 random speckle starts: V1 and V2 z, m and s set at random on a
 * quarter of the cells of a 12 x 36 lattice (z up to 0.9); (b) 12 ghost-strip starts: two horizontal strips of 20 cells and
 * one vertical strip in V1 and V2 at z 0.6; (c) stimulus offset: the end state of a line-with-gap run, input then removed.
 * A sample passes when every z of both areas and planes is at or below 0.2 at the end (the run stops early once it is, with
 * a rate below 1e-4; the cap is t 1500). (d) perturbation decay: an end state of a single-line run, converged, is perturbed
 * by up to 1e-3 on z, m and s; the largest z difference to the unperturbed continuation after 1000 time units is at most 0.2
 * of its start. C1 is met when each family's exact 95% lower bound on its pass probability is at least 0.70.
 * <li>C2a, contour completion on a line. 12 x 52 lattice, line on rows 5-6, strength U[0.08, 0.30] (the paper's two line
 * strengths). Half are a single line of 18 to 30 cells, half two segments of 8 to 12 cells with a gap of 3 to 5 cells (the printed H kernel gives a gap's middle cell more support than the cell next to a line end only up to a gap of 6: for V2, at distance 4 from each side the two-sided sum 2.92 F equals the one-sided sum of the first cell past an end, 2.92 F; Fig 5's own gap is 4). A
 * sample passes when the line's interior cells (rows 5-6 mean) are above 0.2 in V2 plane 1, the gap's middle cell(s) are
 * above 0.2 in V2 plane 1 (gap stimuli), and no cell of V1 or V2 in either plane at Chebyshev distance 3 or more from the line's
 * bounding box is above 0.2. Met when the exact 95% lower bound on the pass probability is at least 0.70.
 * <li>C2b, path among distractors (the association-field design of Boutin et al. 2021 and of Field, Hayes and Hess, on a
 * two-orientation lattice). 20 x 48 lattice, a horizontal path of 5 bars (4 cells long, 2 thick, spacing 8) among 18
 * distractor bars of random angle. Path jitter beta turns each path bar by plus or minus beta (random sign); distractors are
 * identical across beta. Element response: mean over the element's pixels of the larger V2 [z]+ of the two planes. Delta(beta) =
 * mean path response minus mean distractor response per stimulus. Met when the 95% t interval of Delta(0) is above 0 and the
 * paired differences Delta(0)-Delta(30) and Delta(30)-Delta(60) have 95% t intervals above 0.
 * <li>C3, attention. 14 x 48 lattice, two equal horizontal bars (2 x 10) a random distance apart, strength U[0.10, 0.30].
 * Attention on one bar with peak 0.02 times the setting's attention scale, against no attention. Response: mean [z]+ in
 * plane 1 over the bar. Ratio of means over the samples, with a 95% bootstrap interval, in V1 and in V2. Met when both
 * intervals are above 1 and attention alone (blank input, 8 random positions) leaves every z at or below 0.2.
 * <li>C4, Figs 1b and 3 orderings: Fig 1b with flankers above without at readout cells 17 and 18, and Fig 3e iso below cross
 * below alone ({@link LaminartReadout}).
 * </ul>
 */
final class LaminartCapability {

    private LaminartCapability() {}

    static final double THRESH = .2;
    static final double DT = LaminartGateRuns.DT;
    static final double P_LOWER = .70;
    static final int K = 2;

    // ------------------------------------------------------------------ settings

    /** One circuit setting of the FP64 copy: the print is {@link #PRINT}; {@code attScale} multiplies the printed peaks. */
    record Setting(String name, Params params, Options options, Extras extras, double attScale, int orientations,
                   LaminartCircuit.CrossOrientation cross) {
        static final Setting PRINT = new Setting("print", Params.PRINTED, Options.OFF, Extras.DEFAULT, 1);

        /** {@code cross} is the kit circuit's cross-orientation controls (RDR-101): null at K = 2, A_m 2.5 and no fallback by default at K = 12. */
        Setting {
            if (orientations == LaminartOrientations.TWELVE_ORIENTATIONS && cross == null) {
                cross = new LaminartCircuit.CrossOrientation(LaminartCircuit.A_M, 0f);
            }
            if (orientations != LaminartOrientations.TWELVE_ORIENTATIONS && cross != null) {
                throw new IllegalArgumentException("cross-orientation controls (am, ln) belong to K = 12, not K = " + orientations);
            }
        }

        Setting(String name, Params params, Options options, Extras extras, double attScale, int orientations) {
            this(name, params, options, extras, attScale, orientations, null);
        }

        /** The print's two orientation planes (the FP64 copy has no other). */
        Setting(String name, Params params, Options options, Extras extras, double attScale) {
            this(name, params, options, extras, attScale, K);
        }

        LaminartEquations build(Scene.Raster sc, double attPeak, double attRow, double attCol) {
            if (orientations != K) throw new IllegalArgumentException("the FP64 copy has two orientation planes, not " + orientations);
            return new LaminartEquations(sc.rows(), sc.cols(), sc.image(), attPeak * attScale, attRow, attCol, Bin.CENTRE,
                                         false, true, params, options, extras);
        }

        @Override
        public String toString() {
            return name + " [" + params + " " + options + " " + extras + " attScale=" + attScale + (orientations == K ? "" : " orientations=" + orientations)
                   + (cross == null ? "" : " am=" + cross.competitionGain() + " ln=" + cross.normalizationGain()) + "]";
        }
    }

    /**
     * A setting from {@code name:key=value,...}; keys wm (W- scale), tp1, tp2 (V1, V2 T+ scale), h1, h2 (H scales), wp (W+
     * scale), tm (T- scale), psi, gam (Gamma), aex, ain (direct attention gains into z and s), attx (attention into layer 6), cg (complex-cell gain, C of eq 12),
     * att (attention peak scale), wrap (0 or 1), lam, v21, v12y, K (orientation planes, the kit only, even, default 2; lamina-jho),
     * am (A_m, the orientation competition's gain of eq 20's m; K = 12 only, default 2.5, any non-negative finite number) and ln (the fallback
     * pooled normalization: 0 for none, the default, or 2.0; any other value throws; K = 12 only; RDR-101). Unnamed keys keep the print;
     * the order of the keys does not matter, and am or ln at K = 2 throws.
     */
    static Setting parse(String spec) {
        String name = spec, kv = "";
        int colon = spec.indexOf(':');
        if (colon >= 0) {
            name = spec.substring(0, colon);
            kv = spec.substring(colon + 1);
        }
        Params p = Params.PRINTED;
        Options o = Options.OFF;
        Extras e = Extras.DEFAULT;
        double att = 1;
        int planes = K;
        Double am = null, ln = null;
        for (String t : kv.split(",")) {
            if (t.isBlank()) continue;
            String[] f = t.split("=");
            double v = Double.parseDouble(f[1]);
            switch (f[0].trim()) {
                case "wm" -> o = o.withWMinusScale(v);
                case "tp1" -> o = o.withTPlusV1Scale(v);
                case "tp2" -> p = p.withTPlusV2Scale(v);
                case "h1" -> o = o.withHV1Scale(v);
                case "h2" -> o = o.withHV2Scale(v);
                case "wp" -> e = e.withWPlusScale(v);
                case "tm" -> e = e.withTMinusScale(v);
                case "psi" -> e = e.withPsi(v);
                case "gam" -> e = e.withGammaF(v);
                case "aex" -> e = e.withAExcit(v);
                case "ain" -> e = e.withAInhib(v);
                case "attx" -> e = e.withAttX(v);
                case "cg" -> e = e.withCGain(v);
                case "sp" -> e = e.withSpeed(v);
                case "phi" -> e = e.withPhi(v);
                case "att" -> att = v;
                case "K" -> {
                    planes = (int) v;
                    if (planes != v || planes < 2 || planes % 2 != 0) throw new IllegalArgumentException("K must be an even integer of at least 2: " + f[1]);
                }
                case "am" -> {
                    if (!(v >= 0) || Double.isInfinite(v)) throw new IllegalArgumentException("am must be a finite number of at least 0: " + f[1]);
                    am = v;
                }
                case "ln" -> {
                    if (v != 0 && v != 2.0) throw new IllegalArgumentException("ln is 0 or 2.0: " + f[1]); // RDR-101: the fallback is off or Li 1998's 2.0
                    ln = v;
                }
                case "wrap" -> e = e.withWrap(v != 0);
                case "lam" -> p = p.withLambda(v);
                case "v21" -> p = p.withV21(v);
                case "v12y" -> p = p.withV12Y(v);
                default -> throw new IllegalArgumentException("unknown setting key " + f[0]);
            }
        }
        if ((am != null || ln != null) && planes != LaminartOrientations.TWELVE_ORIENTATIONS) {
            throw new IllegalArgumentException("am and ln are the K = 12 controls; this setting has K = " + planes);
        }
        var cross = planes == LaminartOrientations.TWELVE_ORIENTATIONS
                    ? new LaminartCircuit.CrossOrientation(am == null ? LaminartCircuit.A_M : am.floatValue(), ln == null ? 0f : ln.floatValue())
                    : null;
        return new Setting(name, p, o, e, att, planes, cross);
    }

    // ------------------------------------------------------------------ scenes

    /** Scene namespace: a lattice image and its geometry. */
    static final class Scene {
        private Scene() {}

        /** A raster: rows x cols, the input image already at its strength. */
        record Raster(int rows, int cols, double[] image) {
            static Raster blank(int rows, int cols) { return new Raster(rows, cols, new double[rows * cols]); }
        }
    }

    /** Layer 2/3 z of both areas, [plane][row][col]. */
    record Snap(int rows, int cols, double[] v1, double[] v2) {
        static Snap of(LaminartEquations eq) { return new Snap(eq.rows, eq.cols, eq.v1.z.clone(), eq.v2.z.clone()); }

        double z(boolean area2, int k, int r, int c) { return (area2 ? v2 : v1)[k * rows * cols + r * cols + c]; }

        /** Orientation planes in the snapshot. */
        int planes() { return v1.length / (rows * cols); }

        /** The horizontal plane (offset axis along the rows): 1 of two, K/2 of K. Plane 0 is vertical. */
        int horizontal() { return planes() / 2; }

        double max() {
            double mx = Double.NEGATIVE_INFINITY;
            for (double v : v1) mx = Math.max(mx, v);
            for (double v : v2) mx = Math.max(mx, v);
            return mx;
        }
    }

    // line scenes (C2a)

    static final int LINE_ROWS = 12, LINE_COLS = 52, LINE_ROW = 5;

    /** A line stimulus: segments {c0, c1} (inclusive columns) on rows 5-6; type 0 one segment, type 1 two with a gap. */
    record LineScene(Scene.Raster raster, int[][] segments, double strength) {
        boolean gap() { return segments.length == 2; }

        int hullC0() { return segments[0][0]; }

        int hullC1() { return segments[segments.length - 1][1]; }

        int gapC0() { return segments[0][1] + 1; }

        int gapC1() { return segments[1][0] - 1; }
    }

    static LineScene lineScene(Random rng, boolean gap) {
        double strength = .08 + .22 * rng.nextDouble();
        int[][] seg;
        if (!gap) {
            int len = 18 + rng.nextInt(13); // 18 to 30
            int c0 = 8 + rng.nextInt(LINE_COLS - 16 - len + 1);
            seg = new int[][] {{c0, c0 + len - 1}};
        } else {
            int l1 = 8 + rng.nextInt(5), l2 = 8 + rng.nextInt(5), g = 3 + rng.nextInt(3);
            int total = l1 + g + l2;
            int c0 = 8 + rng.nextInt(LINE_COLS - 16 - total + 1);
            seg = new int[][] {{c0, c0 + l1 - 1}, {c0 + l1 + g, c0 + l1 + g + l2 - 1}};
        }
        return new LineScene(rasterOf(seg, strength), seg, strength);
    }

    static Scene.Raster rasterOf(int[][] seg, double strength) {
        double[] im = new double[LINE_ROWS * LINE_COLS];
        for (int[] s : seg) for (int c = s[0]; c <= s[1]; c++) {
            im[LINE_ROW * LINE_COLS + c] = strength;
            im[(LINE_ROW + 1) * LINE_COLS + c] = strength;
        }
        return new Scene.Raster(LINE_ROWS, LINE_COLS, im);
    }

    /** One C2a sample's readings; the pass flags follow the measure text. */
    record C2a(boolean gap, int gapLen, double strength, double lineV2, double gapV2, double gapV1, double outsideV1, double outsideV2,
               boolean present, boolean filled, boolean noSpread) {
        boolean pass() { return present && (!gap || filled) && noSpread; }
    }

    static C2a scoreLine(LineScene sc, Snap s) {
        double line = 0;
        int n = 0;
        for (int[] seg : sc.segments()) for (int c = seg[0] + 1; c <= seg[1] - 1; c++) {
            line += rowMean(s, true, c);
            n++;
        }
        line /= n;
        double gapV2 = Double.NaN, gapV1 = Double.NaN;
        if (sc.gap()) {
            int c0 = sc.gapC0(), c1 = sc.gapC1(), mid0 = (c0 + c1) / 2, mid1 = (c0 + c1 + 1) / 2;
            gapV2 = (rowMean(s, true, mid0) + rowMean(s, true, mid1)) / 2;
            gapV1 = (rowMean(s, false, mid0) + rowMean(s, false, mid1)) / 2;
        }
        double o1 = outsideMax(s, false, sc), o2 = outsideMax(s, true, sc);
        boolean present = line > THRESH, filled = sc.gap() && gapV2 > THRESH, noSpread = o1 <= THRESH && o2 <= THRESH;
        return new C2a(sc.gap(), sc.gap() ? sc.gapC1() - sc.gapC0() + 1 : 0, sc.strength(), line, gapV2, gapV1, o1, o2, present, filled, noSpread);
    }

    private static double rowMean(Snap s, boolean area2, int c) {
        return (s.z(area2, s.horizontal(), LINE_ROW, c) + s.z(area2, s.horizontal(), LINE_ROW + 1, c)) / 2;
    }

    /** Largest z over both planes at Chebyshev distance 3 or more from the line's bounding box (rows 5-6, hull columns). */
    static double outsideMax(Snap s, boolean area2, LineScene sc) {
        double mx = Double.NEGATIVE_INFINITY;
        for (int k = 0; k < s.planes(); k++) for (int r = 0; r < s.rows(); r++) for (int c = 0; c < s.cols(); c++) {
            int dr = r < LINE_ROW ? LINE_ROW - r : Math.max(0, r - (LINE_ROW + 1));
            int dc = c < sc.hullC0() ? sc.hullC0() - c : Math.max(0, c - sc.hullC1());
            if (Math.max(dr, dc) >= 3) mx = Math.max(mx, s.z(area2, k, r, c));
        }
        return mx;
    }

    // path scenes (C2b)

    static final int PATH_ROWS = 20, PATH_COLS = 48, PATH_N = 5, PATH_SPACING = 8, DIST_N = 18;
    static final double ELEM_HALF_LEN = 2.0, ELEM_HALF_THICK = 1.0;

    /** One bar: centre (row, col) in half-integers, angle in degrees from horizontal. */
    record Elem(double row, double col, double deg) {}

    /** The recipe of one stimulus: strength, path elements with jitter signs, distractors; rendered at any jitter. */
    record PathRecipe(double strength, Elem[] path, int[] sign, Elem[] distractors) {}

    static PathRecipe pathRecipe(Random rng) {
        double strength = .10 + .20 * rng.nextDouble();
        int span = (PATH_N - 1) * PATH_SPACING;
        double r0 = 5.5 + rng.nextInt(PATH_ROWS - 10); // row centre in 5.5 .. 13.5, half-integers
        double c0 = 5.5 + rng.nextInt(PATH_COLS - span - 10);
        Elem[] path = new Elem[PATH_N];
        int[] sign = new int[PATH_N];
        for (int i = 0; i < PATH_N; i++) {
            path[i] = new Elem(r0, c0 + i * PATH_SPACING, 0);
            sign[i] = rng.nextBoolean() ? 1 : -1;
        }
        List<Elem> all = new ArrayList<>(List.of(path));
        List<Elem> dist = new ArrayList<>();
        int tries = 0;
        while (dist.size() < DIST_N && tries++ < 20000) {
            double r = 2.5 + rng.nextInt(PATH_ROWS - 4), c = 2.5 + rng.nextInt(PATH_COLS - 4);
            boolean ok = true;
            for (Elem e : all) if (Math.hypot(e.row() - r, e.col() - c) < 5.0) ok = false;
            if (!ok) continue;
            Elem d = new Elem(r, c, 180 * rng.nextDouble());
            dist.add(d);
            all.add(d);
        }
        return new PathRecipe(strength, path, sign, dist.toArray(Elem[]::new));
    }

    /** Pixel indices (row * cols + col) of a bar. */
    static int[] pixels(Elem e, int rows, int cols) {
        double th = Math.toRadians(e.deg()), ct = Math.cos(th), st = Math.sin(th);
        var out = new ArrayList<Integer>();
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
            double dy = r - e.row(), dx = c - e.col(); // pixel index minus element centre, both in index coordinates
            double along = dx * ct + dy * st, perp = -dx * st + dy * ct;
            if (Math.abs(along) <= ELEM_HALF_LEN && Math.abs(perp) <= ELEM_HALF_THICK) out.add(r * cols + c);
        }
        return out.stream().mapToInt(Integer::intValue).toArray();
    }

    /** A rendered path stimulus: the raster and the pixels of each path and distractor element. */
    record PathScene(Scene.Raster raster, int[][] path, int[][] distractors) {}

    static PathScene render(PathRecipe rc, double jitterDeg) {
        double[] im = new double[PATH_ROWS * PATH_COLS];
        int[][] path = new int[rc.path().length][], dist = new int[rc.distractors().length][];
        for (int i = 0; i < path.length; i++) {
            Elem e = rc.path()[i];
            path[i] = pixels(new Elem(e.row(), e.col(), rc.sign()[i] * jitterDeg), PATH_ROWS, PATH_COLS);
        }
        for (int i = 0; i < dist.length; i++) dist[i] = pixels(rc.distractors()[i], PATH_ROWS, PATH_COLS);
        for (int[] px : path) for (int p : px) im[p] = rc.strength();
        for (int[] px : dist) for (int p : px) im[p] = rc.strength();
        return new PathScene(new Scene.Raster(PATH_ROWS, PATH_COLS, im), path, dist);
    }

    /** Element response: mean over its pixels of the larger [z]+ of the two planes, in V2 (or V1). */
    static double elemResponse(Snap s, boolean area2, int[] px) {
        if (px.length == 0) return 0;
        double sum = 0;
        for (int p : px) {
            int r = p / s.cols(), c = p % s.cols();
            double best = Double.NEGATIVE_INFINITY;
            for (int k = 0; k < s.planes(); k++) best = Math.max(best, s.z(area2, k, r, c));
            sum += Math.max(0, best);
        }
        return sum / px.length;
    }

    /** Mean path response minus mean distractor response of one stimulus. */
    static double pathDelta(PathScene sc, Snap s, boolean area2) {
        double p = 0, d = 0;
        for (int[] px : sc.path()) p += elemResponse(s, area2, px);
        for (int[] px : sc.distractors()) d += elemResponse(s, area2, px);
        return p / sc.path().length - d / sc.distractors().length;
    }

    // attention scenes (C3)

    static final int ATT_ROWS = 14, ATT_COLS = 48, BAR_LEN = 10;

    /** Two equal bars on rows {a, a+1} and {b, b+1}; columns {ca, ca + 9} and {cb, cb + 9}. */
    record TwoBars(Scene.Raster raster, int rowA, int colA, int rowB, int colB, double strength) {
        double attRow(boolean a) { return (a ? rowA : rowB) + .5; }

        double attCol(boolean a) { return (a ? colA : colB) + (BAR_LEN - 1) / 2.; }

        int[] pixelsOf(boolean a) {
            int r0 = a ? rowA : rowB, c0 = a ? colA : colB;
            int[] out = new int[2 * BAR_LEN];
            int i = 0;
            for (int r = r0; r <= r0 + 1; r++) for (int c = c0; c < c0 + BAR_LEN; c++) out[i++] = r * ATT_COLS + c;
            return out;
        }
    }

    static TwoBars twoBars(Random rng) {
        double strength = .10 + .20 * rng.nextDouble();
        int ca = 3 + rng.nextInt(5), cb = ATT_COLS - 3 - BAR_LEN - rng.nextInt(5); // at least 15 columns between the bars
        int ra = 2 + rng.nextInt(ATT_ROWS - 5), rb = 2 + rng.nextInt(ATT_ROWS - 5);
        double[] im = new double[ATT_ROWS * ATT_COLS];
        for (int r = ra; r <= ra + 1; r++) for (int c = ca; c < ca + BAR_LEN; c++) im[r * ATT_COLS + c] = strength;
        for (int r = rb; r <= rb + 1; r++) for (int c = cb; c < cb + BAR_LEN; c++) im[r * ATT_COLS + c] = strength;
        return new TwoBars(new Scene.Raster(ATT_ROWS, ATT_COLS, im), ra, ca, rb, cb, strength);
    }

    /** Mean [z]+ in plane 1 over the pixels. */
    static double barResponse(Snap s, boolean area2, int[] px) {
        double sum = 0;
        for (int p : px) sum += Math.max(0, s.z(area2, s.horizontal(), p / s.cols(), p % s.cols()));
        return sum / px.length;
    }

    // ------------------------------------------------------------------ runs

    /** Run limits: cap in time units, convergence rate. */
    record Cfg(double capT, double tol) {
        static final Cfg SCREEN = new Cfg(2500, 1e-5);
        static final Cfg FINAL = new Cfg(5000, 1e-7);
    }

    record Run(LaminartEquations eq, double t, boolean converged, boolean diverged, int halvings) {}

    /**
     * Steps a copy from the state the supplier builds until its largest rate is at most {@code cfg.tol()}, the optional
     * {@code stop} holds (tested every 20 steps), or the cap. A stiffness failure (lambda dt above 0.5) restarts at half dt.
     */
    static Run run(Supplier<LaminartEquations> start, Cfg cfg, Predicate<LaminartEquations> stop) {
        double dt = DT;
        for (int halvings = 0; ; halvings++) {
            var eq = start.get();
            long cap = Math.round(cfg.capT() / dt);
            boolean stiff = false, conv = false, div = false;
            long steps = 0;
            while (steps < cap) {
                eq.step(dt);
                steps++;
                if (!Double.isFinite(eq.maxDxDt) || !(eq.maxAbsState() <= LaminartRun.STATE_BOUND)) {
                    div = true;
                    break;
                }
                if (!LaminartRun.stiffnessOk(eq)) {
                    stiff = true;
                    break;
                }
                if (eq.maxDxDt <= cfg.tol()) {
                    conv = true;
                    break;
                }
                if (stop != null && steps % 20 == 0 && stop.test(eq)) break;
            }
            if (!stiff || halvings == LaminartRun.MAX_HALVINGS) return new Run(eq, steps * dt, conv, div, halvings);
            dt /= 2;
        }
    }

    static Run run(Supplier<LaminartEquations> start, Cfg cfg) { return run(start, cfg, null); }

    // ------------------------------------------------------------------ statistics

    record Ci(double mean, double lo, double hi, int n) {
        @Override
        public String toString() { return String.format(Locale.ROOT, "%.4f [%.4f, %.4f] n=%d", mean, lo, hi, n); }
    }

    private static final double[] T975 = {Double.NaN, 12.706, 4.303, 3.182, 2.776, 2.571, 2.447, 2.365, 2.306, 2.262, 2.228};

    static double t975(int df) {
        if (df <= 10) return T975[df];
        double z = 1.959964, z3 = z * z * z, z5 = z3 * z * z;
        return z + (z3 + z) / (4. * df) + (5 * z5 + 16 * z3 + 3 * z) / (96. * df * df);
    }

    /** Mean with a two-sided 95% t interval. */
    static Ci tCi(double[] x) { return tCi(x, Double.NaN); }

    /** Mean with the interval {@code mean +- multiplier x se}; a NaN multiplier is the 95% t quantile (the fixed-n interval). */
    static Ci tCi(double[] x, double multiplier) {
        int n = x.length;
        double m = Arrays.stream(x).average().orElse(Double.NaN);
        if (n < 2) return new Ci(m, Double.NaN, Double.NaN, n);
        double ss = 0;
        for (double v : x) ss += (v - m) * (v - m);
        double se = Math.sqrt(ss / (n - 1) / n), h = (Double.isNaN(multiplier) ? t975(n - 1) : multiplier) * se;
        return new Ci(m, m - h, m + h, n);
    }

    /** Ratio of means sum(num)/sum(den) with a 95% percentile bootstrap interval (2000 resamples, fixed seed). */
    static Ci ratioCi(double[] num, double[] den) {
        int n = num.length;
        double sn = Arrays.stream(num).sum(), sd = Arrays.stream(den).sum();
        var rng = new Random(12345);
        double[] rs = new double[2000];
        for (int b = 0; b < rs.length; b++) {
            double a = 0, d = 0;
            for (int i = 0; i < n; i++) {
                int j = rng.nextInt(n);
                a += num[j];
                d += den[j];
            }
            rs[b] = a / d;
        }
        Arrays.sort(rs);
        return new Ci(sn / sd, rs[(int) (.025 * rs.length)], rs[(int) (.975 * rs.length) - 1], n);
    }

    /** Exact (Clopper-Pearson) lower end of a two-sided 95% interval for k passes of n. */
    static double cpLower(int k, int n) { return cpLower(k, n, .025); }

    /** The exact lower end at one-sided level {@code alpha}: the p at which P(X >= k) equals alpha. */
    static double cpLower(int k, int n, double alpha) {
        if (k <= 0) return 0;
        double lo = 0, hi = 1;
        for (int i = 0; i < 60; i++) {
            double p = (lo + hi) / 2;
            if (binomUpperTail(k, n, p) < alpha) lo = p;
            else hi = p;
        }
        return (lo + hi) / 2;
    }

    /** P(X >= k) for X ~ Binomial(n, p). */
    static double binomUpperTail(int k, int n, double p) {
        double sum = 0;
        for (int i = k; i <= n; i++) sum += Math.exp(logChoose(n, i) + i * Math.log(p) + (n - i) * Math.log1p(-p));
        return sum;
    }

    private static double logChoose(int n, int k) {
        double s = 0;
        for (int i = 1; i <= k; i++) s += Math.log(n - k + i) - Math.log(i);
        return s;
    }

    // ------------------------------------------------------------------ parallel map

    static <T, R> List<R> pmap(List<T> xs, Function<T, R> f, int threads) {
        if (threads <= 1) return xs.stream().map(f).toList();
        ExecutorService ex = Executors.newFixedThreadPool(threads);
        try {
            var futs = new ArrayList<Future<R>>();
            for (T x : xs) futs.add(ex.submit(() -> f.apply(x)));
            var out = new ArrayList<R>();
            for (var fu : futs) out.add(fu.get());
            return out;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        } finally {
            ex.shutdown();
        }
    }

    static Random rng(long seed, int idx) { return SeedStreams.laminartSceneRng(seed, idx); }

    // ------------------------------------------------------------------ C1

    static final int C1_ROWS = 12, C1_COLS = 36;

    /** A start state written into a blank copy's donor: speckle (type 0) or ghost strips (type 1). */
    static void perturbStart(LaminartEquations donor, int type, Random rng) {
        perturbStart(new double[][][] {{donor.v1.z, donor.v1.m, donor.v1.s}, {donor.v2.z, donor.v2.m, donor.v2.s}}, donor.n, K, type, rng);
    }

    /**
     * The same start on arrays: {@code areas[area][z, m, s]}, each {@code n * planes} cells in plane layout. The horizontal strips go in
     * plane {@code planes / 2} (plane 1 of two), the vertical strip in plane 0; the draws are the two-plane draws in the same order.
     */
    static void perturbStart(double[][][] areas, int n, int planes, int type, Random rng) {
        if (type == 0) {
            for (var a : areas) {
                for (int i = 0; i < n * planes; i++) {
                    if (rng.nextDouble() < .25) {
                        a[0][i] = .9 * rng.nextDouble();
                        a[1][i] = .3 * rng.nextDouble();
                        a[2][i] = .3 * rng.nextDouble();
                    }
                }
            }
        }
        if (type == 1) {
            int h = planes / 2;
            for (int rep = 0; rep < 2; rep++) {
                int r = 1 + rng.nextInt(C1_ROWS - 3), c0 = rng.nextInt(C1_COLS - 20 + 1);
                for (var a : areas) {
                    for (int rr = r; rr <= r + 1; rr++) for (int c = c0; c < c0 + 20; c++) a[0][h * n + rr * C1_COLS + c] = .6;
                }
            }
            int c = 1 + rng.nextInt(C1_COLS - 3), r0 = rng.nextInt(C1_ROWS - 8 + 1);
            for (var a : areas) {
                for (int rr = r0; rr < r0 + 8; rr++) for (int cc = c; cc <= c + 1; cc++) a[0][rr * C1_COLS + cc] = .6;
            }
        }
    }

    record C1Sample(String family, int idx, boolean pass, double endMax, double t, boolean converged) {}

    /** The copy holding the start state of (type, seed, idx) on {@code blank}. */
    static LaminartEquations c1StartDonor(Setting st, Scene.Raster blank, int type, long seed, int idx) {
        var rng = SeedStreams.laminartC1StartRng(seed, type, idx);
        var donor = st.build(blank, 0, 0, 0);
        perturbStart(donor, type, rng);
        return donor;
    }

    static C1Sample c1Start(Setting st, int type, long seed, int idx, Cfg cfg) {
        var blank = Scene.Raster.blank(C1_ROWS, C1_COLS);
        var donor = c1StartDonor(st, blank, type, seed, idx);
        Supplier<LaminartEquations> sup = () -> {
            var eq = st.build(blank, 0, 0, 0);
            eq.loadState(donor);
            return eq;
        };
        var run = run(sup, new Cfg(Math.min(cfg.capT(), 1500), 1e-8), eq -> allBelow(eq) && eq.maxDxDt <= 1e-4);
        double mx = Snap.of(run.eq()).max();
        return new C1Sample(type == 0 ? "speckle" : "strip", idx, !run.diverged() && mx <= THRESH, mx, run.t(), run.converged());
    }

    static boolean allBelow(LaminartEquations eq) { return Snap.of(eq).max() <= THRESH; }

    static LineScene c1OffsetScene(long seed, int idx) { return lineScene(SeedStreams.laminartC1OffsetRng(seed, idx), true); }

    static LineScene c1DecayScene(long seed, int idx) { return lineScene(SeedStreams.laminartC1DecaySceneRng(seed, idx), false); }

    static Random c1DecayPerturbationRng(long seed, int idx) { return SeedStreams.laminartC1DecayPerturbationRng(seed, idx); }

    /** C1(c): the end state of a line-with-gap run, input removed. */
    static C1Sample c1Offset(Setting st, long seed, int idx, Cfg cfg) {
        var sc = c1OffsetScene(seed, idx);
        var on = run(() -> st.build(sc.raster(), 0, 0, 0), cfg);
        var blank = Scene.Raster.blank(LINE_ROWS, LINE_COLS);
        var off = run(() -> {
            var eq = st.build(blank, 0, 0, 0);
            eq.loadState(on.eq());
            return eq;
        }, new Cfg(1500, 1e-8), eq -> allBelow(eq) && eq.maxDxDt <= 1e-4);
        double mx = Snap.of(off.eq()).max();
        return new C1Sample("offset", idx, !on.diverged() && !off.diverged() && mx <= THRESH, mx, off.t(), off.converged());
    }

    /** C1(d): a single-line end state, perturbed by up to 1e-3; passes when the difference to the unperturbed continuation shrinks to 0.2 of its start in 1000 units. */
    static C1Sample c1Decay(Setting st, long seed, int idx, Cfg cfg) {
        var sc = c1DecayScene(seed, idx);
        var on = run(() -> st.build(sc.raster(), 0, 0, 0), cfg);
        if (!on.converged()) return new C1Sample("decay", idx, false, Double.NaN, on.t(), false);
        var rng = c1DecayPerturbationRng(seed, idx);
        var donor = st.build(sc.raster(), 0, 0, 0);
        donor.loadState(on.eq());
        for (var a : new LaminartEquations.Area[] {donor.v1, donor.v2}) {
            for (int i = 0; i < a.z.length; i++) {
                a.z[i] = Math.min(1, Math.max(-LaminartEquations.PSI, a.z[i] + 1e-3 * (2 * rng.nextDouble() - 1)));
                a.m[i] = Math.max(0, a.m[i] + 1e-3 * (2 * rng.nextDouble() - 1));
                a.s[i] = Math.max(0, a.s[i] + 1e-3 * (2 * rng.nextDouble() - 1));
            }
        }
        var base = st.build(sc.raster(), 0, 0, 0);
        base.loadState(on.eq());
        var pert = st.build(sc.raster(), 0, 0, 0);
        pert.loadState(donor);
        double d0 = zDiff(base, pert);
        int steps = (int) Math.round(1000 / DT);
        for (int i = 0; i < steps; i++) {
            base.step(DT);
            pert.step(DT);
        }
        double d1 = zDiff(base, pert);
        return new C1Sample("decay", idx, d1 <= .2 * d0, d1 / d0, on.t(), true);
    }

    private static double zDiff(LaminartEquations a, LaminartEquations b) {
        double mx = 0;
        for (int i = 0; i < a.v1.z.length; i++) {
            mx = Math.max(mx, Math.abs(a.v1.z[i] - b.v1.z[i]));
            mx = Math.max(mx, Math.abs(a.v2.z[i] - b.v2.z[i]));
        }
        return mx;
    }

    // ------------------------------------------------------------------ report helpers

    static final class Report {
        final StringBuilder sb = new StringBuilder();
        boolean met = true;

        void line(String fmt, Object... a) { sb.append(String.format(Locale.ROOT, fmt, a)).append('\n'); }

        void family(String name, int pass, int n) {
            double lo = cpLower(pass, n);
            boolean ok = lo >= P_LOWER;
            line("  %-9s pass %d/%d, exact 95%% lower bound %.3f -> %s", name, pass, n, lo, ok ? "met" : "NOT met");
            met &= ok;
        }

        /** A family of a sequential run: the exact lower bound at the one-sided level {@code alpha} its last look spent. */
        void family(String name, int pass, int n, double alpha) {
            double lo = cpLower(pass, n, alpha);
            boolean ok = lo >= P_LOWER;
            line("  %-9s pass %d/%d, exact lower bound at one-sided level %.4f: %.3f -> %s", name, pass, n, alpha, lo, ok ? "met" : "NOT met");
            met &= ok;
        }
    }

    static Report c1(Setting st, int n, long seed, int threads, Cfg cfg) { return c1(st, n, seed, threads, cfg, false, false); }

    static Report c1(Setting st, int n, long seed, int threads, Cfg cfg, boolean quick) { return c1(st, n, seed, threads, cfg, quick, false); }

    /**
     * @param quick     only the speckle and strip families (the screening form)
     * @param offsetDecayOnly only the offset and decay families (the first two were run already)
     */
    static Report c1(Setting st, int n, long seed, int threads, Cfg cfg, boolean quick, boolean offsetDecayOnly) {
        var rep = new Report();
        rep.line("C1 stable rest, setting %s", st);
        var jobs = new ArrayList<Supplier<C1Sample>>();
        for (int i = 0; i < (offsetDecayOnly ? 0 : n); i++) {
            final int idx = i;
            jobs.add(() -> c1Start(st, 0, seed, idx, cfg));
        }
        for (int i = 0; i < (offsetDecayOnly ? 0 : n); i++) {
            final int idx = i;
            jobs.add(() -> c1Start(st, 1, seed, idx, cfg));
        }
        int m = quick ? 0 : n; // the exact lower bound reaches 0.70 only from 11 passes of 11, so the families need n of their own
        for (int i = 0; i < m; i++) {
            final int idx = i;
            jobs.add(() -> c1Offset(st, seed, idx, cfg));
        }
        for (int i = 0; i < m; i++) {
            final int idx = i;
            jobs.add(() -> c1Decay(st, seed, idx, cfg));
        }
        var res = pmap(jobs, Supplier::get, threads);
        for (var r : res) {
            rep.line("SAMPLE c1 %s %d pass=%b endMax=%.4f t=%.1f conv=%b", r.family(), r.idx(), r.pass(), r.endMax(), r.t(), r.converged());
        }
        for (String fam : new String[] {"speckle", "strip", "offset", "decay"}) {
            if (quick && (fam.equals("offset") || fam.equals("decay"))) continue;
            if (offsetDecayOnly && (fam.equals("speckle") || fam.equals("strip"))) continue;
            var sub = res.stream().filter(r -> r.family().equals(fam)).toList();
            rep.family(fam, (int) sub.stream().filter(C1Sample::pass).count(), sub.size());
        }
        rep.line("C1 %s", rep.met ? "MET" : "NOT MET");
        return rep;
    }

    // ------------------------------------------------------------------ C2a

    static Report c2a(Setting st, int n, long seed, int threads, Cfg cfg) {
        var rep = new Report();
        rep.line("C2a contour completion on a line, setting %s", st);
        var idxs = new ArrayList<Integer>();
        for (int i = 0; i < n; i++) idxs.add(i);
        var res = pmap(idxs, i -> {
            var sc = lineScene(rng(seed, i), i % 2 == 1);
            var run = run(() -> st.build(sc.raster(), 0, 0, 0), cfg);
            return new Object[] {scoreLine(sc, Snap.of(run.eq())), run};
        }, threads);
        int pass = 0;
        double[] gapV2 = res.stream().map(o -> (C2a) o[0]).filter(C2a::gap).mapToDouble(C2a::gapV2).toArray();
        double[] outMax = res.stream().map(o -> (C2a) o[0]).mapToDouble(o -> Math.max(o.outsideV1(), o.outsideV2())).toArray();
        double[] lineV2 = res.stream().map(o -> (C2a) o[0]).mapToDouble(C2a::lineV2).toArray();
        int i = 0;
        int present = 0, filled = 0, nogap = 0, noSpread = 0;
        for (var o : res) {
            var r = (C2a) o[0];
            var ru = (Run) o[1];
            if (r.pass()) pass++;
            if (r.present()) present++;
            if (r.filled()) filled++;
            if (r.noSpread()) noSpread++;
            rep.line("SAMPLE c2a %d gap=%b g=%d I=%.3f lineV2=%.3f gapV2=%.3f gapV1=%.3f outV1=%.3f outV2=%.3f pass=%b t=%.0f conv=%b",
                     i++, r.gap(), r.gapLen(), r.strength(), r.lineV2(), r.gapV2(), r.gapV1(), r.outsideV1(), r.outsideV2(), r.pass(), ru.t(), ru.converged());
            if (r.gap()) nogap++;
        }
        rep.line("  line interior V2 plane 1: %s", tCi(lineV2));
        rep.line("  gap middle V2 plane 1:    %s", tCi(gapV2));
        rep.line("  outside max V1/V2:        %s", tCi(outMax));
        rep.line("  parts: present %d/%d, filled %d/%d, no spread %d/%d", present, n, filled, nogap, noSpread, n);
        rep.family("joint", pass, n);
        rep.line("C2a %s", rep.met ? "MET" : "NOT MET");
        return rep;
    }

    // ------------------------------------------------------------------ C2b

    static final double[] JITTERS = {0, 30, 60};

    static Report c2b(Setting st, int n, long seed, int threads, Cfg cfg) {
        var rep = new Report();
        rep.line("C2b path among distractors, setting %s", st);
        var jobs = new ArrayList<int[]>();
        for (int i = 0; i < n; i++) for (int j = 0; j < JITTERS.length; j++) jobs.add(new int[] {i, j});
        var res = pmap(jobs, job -> {
            var rc = pathRecipe(rng(seed, job[0]));
            var sc = render(rc, JITTERS[job[1]]);
            var run = run(() -> st.build(sc.raster(), 0, 0, 0), cfg);
            var s = Snap.of(run.eq());
            return new double[] {pathDelta(sc, s, true), pathDelta(sc, s, false), run.converged() ? 1 : 0, run.t()};
        }, threads);
        double[][] d2 = new double[JITTERS.length][n], d1 = new double[JITTERS.length][n];
        for (int k = 0; k < jobs.size(); k++) {
            var job = jobs.get(k);
            d2[job[1]][job[0]] = res.get(k)[0];
            d1[job[1]][job[0]] = res.get(k)[1];
            rep.line("SAMPLE c2b %d jitter=%.0f deltaV2=%.4f deltaV1=%.4f conv=%.0f t=%.0f", job[0], JITTERS[job[1]], res.get(k)[0], res.get(k)[1], res.get(k)[2], res.get(k)[3]);
        }
        for (int j = 0; j < JITTERS.length; j++) rep.line("  jitter %2.0f  Delta V2 %s   V1 %s", JITTERS[j], tCi(d2[j]), tCi(d1[j]));
        double[] p01 = new double[n], p12 = new double[n];
        for (int i = 0; i < n; i++) {
            p01[i] = d2[0][i] - d2[1][i];
            p12[i] = d2[1][i] - d2[2][i];
        }
        var c0 = tCi(d2[0]);
        var c01 = tCi(p01);
        var c12 = tCi(p12);
        rep.line("  paired Delta(0)-Delta(30) V2 %s", c01);
        rep.line("  paired Delta(30)-Delta(60) V2 %s", c12);
        boolean ok = c0.lo() > 0 && c01.lo() > 0 && c12.lo() > 0;
        rep.line("  Delta(0) lower %.4f > 0: %b; 0-30 lower %.4f > 0: %b; 30-60 lower %.4f > 0: %b", c0.lo(), c0.lo() > 0, c01.lo(), c01.lo() > 0, c12.lo(), c12.lo() > 0);
        rep.met = ok;
        rep.line("C2b %s", ok ? "MET" : "NOT MET");
        return rep;
    }

    // ------------------------------------------------------------------ C3

    static final double ATT_PEAK = .02; // Fig 4 p. 26

    static Report c3(Setting st, int n, long seed, int threads, Cfg cfg) {
        var rep = new Report();
        rep.line("C3 attention, setting %s", st);
        var idxs = new ArrayList<Integer>();
        for (int i = 0; i < n; i++) idxs.add(i);
        var res = pmap(idxs, i -> {
            var sc = twoBars(rng(seed, i));
            var none = run(() -> st.build(sc.raster(), 0, 0, 0), cfg);
            var att = run(() -> st.build(sc.raster(), ATT_PEAK, sc.attRow(true), sc.attCol(true)), cfg);
            var sn = Snap.of(none.eq());
            var sa = Snap.of(att.eq());
            double[] out = new double[9];
            int o = 0;
            for (boolean area2 : new boolean[] {false, true}) {
                for (boolean a : new boolean[] {true, false}) {
                    out[o++] = barResponse(sa, area2, sc.pixelsOf(a));
                    out[o++] = barResponse(sn, area2, sc.pixelsOf(a));
                }
            }
            out[8] = none.converged() && att.converged() ? 1 : 0;
            return out;
        }, threads);
        double[][] c = new double[8][n];
        int conv = 0;
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < 8; k++) c[k][i] = res.get(i)[k];
            conv += (int) res.get(i)[8];
            rep.line("SAMPLE c3 %d V1 attA %.4f noA %.4f attB %.4f noB %.4f | V2 attA %.4f noA %.4f attB %.4f noB %.4f conv=%.0f", i,
                     c[0][i], c[1][i], c[2][i], c[3][i], c[4][i], c[5][i], c[6][i], c[7][i], res.get(i)[8]);
        }
        var r1 = ratioCi(c[0], c[1]);
        var r1b = ratioCi(c[2], c[3]);
        var r2 = ratioCi(c[4], c[5]);
        var r2b = ratioCi(c[6], c[7]);
        rep.line("  attended / none, V1 %s", r1);
        rep.line("  attended / none, V2 %s", r2);
        rep.line("  unattended bar attended-run / none, V1 %s   V2 %s", r1b, r2b);
        rep.line("  converged %d/%d", conv, n);
        boolean enh = r1.lo() > 1 && r2.lo() > 1;
        // attention alone
        var pos = new ArrayList<Integer>();
        for (int i = 0; i < 8; i++) pos.add(i);
        var alone = pmap(pos, i -> {
            var rng = SeedStreams.laminartAttentionAloneRng(seed, i);
            var blank = Scene.Raster.blank(ATT_ROWS, ATT_COLS);
            double r = rng.nextDouble() * (ATT_ROWS - 1), c0 = rng.nextDouble() * (ATT_COLS - 1);
            var run = run(() -> st.build(blank, ATT_PEAK, r, c0), new Cfg(Math.min(cfg.capT(), 2000), cfg.tol()));
            return new double[] {Snap.of(run.eq()).max(), run.converged() ? 1 : 0, run.diverged() ? 1 : 0};
        }, threads);
        double worst = Double.NEGATIVE_INFINITY;
        int silent = 0;
        for (int i = 0; i < alone.size(); i++) {
            double mx = alone.get(i)[0];
            worst = Math.max(worst, mx);
            if (mx <= THRESH && alone.get(i)[2] == 0) silent++;
            rep.line("SAMPLE c3alone %d maxZ=%.4f conv=%.0f", i, mx, alone.get(i)[1]);
        }
        rep.line("  attention alone: largest z over all cells %.4f, %d/%d positions subthreshold", worst, silent, alone.size());
        boolean ok = enh && silent == alone.size();
        rep.met = ok;
        rep.line("C3 enhancement %s, attention alone %s -> %s", enh ? "met" : "NOT met", silent == alone.size() ? "met" : "NOT met", ok ? "MET" : "NOT MET");
        return rep;
    }

    // ------------------------------------------------------------------ C4

    /** Fig 1b and Fig 3 orderings on the FP64 copy: returns the report with the readout values. */
    static Report c4(Setting st, int threads, Cfg cfg) {
        var rep = new Report();
        rep.line("C4 Figs 1b and 3 orderings, setting %s", st);
        var sts = new LaminartStimuli[] {LaminartStimuli.FIG1_LOW_FLANKERS, LaminartStimuli.FIG1_LOW_ALONE, LaminartStimuli.FIG3A,
                                         LaminartStimuli.FIG3B, LaminartStimuli.FIG3C};
        var out = pmap(Arrays.asList(sts), s -> {
            var in = s.input();
            var raster = new Scene.Raster(in.rows(), in.cols(), in.image());
            var run = run(() -> st.build(raster, 0, 0, 0), cfg);
            return new Object[] {LaminartRun.readout(s, run.eq()), run};
        }, threads);
        double[] w = (double[]) out.get(0)[0], wo = (double[]) out.get(1)[0];
        double[] a = (double[]) out.get(2)[0], iso = (double[]) out.get(3)[0], cross = (double[]) out.get(4)[0];
        boolean g1 = w[16] > wo[16] && w[17] > wo[17];
        boolean g3 = iso[0] < cross[0] && cross[0] < a[0];
        for (int k = 0; k < sts.length; k++) {
            var ru = (Run) out.get(k)[1];
            rep.line("  %-18s t=%.0f conv=%b", sts[k], ru.t(), ru.converged());
        }
        rep.line("  Fig 1b cells 17/18 with %.4f %.4f without %.4f %.4f -> %s", w[16], w[17], wo[16], wo[17], g1 ? "ordering holds" : "ORDERING LOST");
        rep.line("  Fig 3e bar alone %.4f cross %.4f iso %.4f -> %s", a[0], cross[0], iso[0], g3 ? "ordering holds" : "ORDERING LOST");
        rep.met = g1 && g3;
        rep.line("C4 %s", rep.met ? "MET" : "NOT MET");
        return rep;
    }

    // ------------------------------------------------------------------ screening search

    /** One screening evaluation of a setting at speed 10: 2 speckle and 2 strip starts, then 4 line scenes (2 lines, 2 gaps). */
    static String screenEval(Setting st, long seed, Cfg cfg) {
        int ghost = 0;
        double ghostMax = 0;
        for (int type = 0; type < 2; type++) for (int i = 0; i < 2; i++) {
            var r = c1Start(st, type, seed, i, cfg);
            if (r.pass()) ghost++;
            ghostMax = Math.max(ghostMax, r.endMax());
        }
        int line = 0, present = 0, filled = 0, nospread = 0, gaps = 0;
        double lineSum = 0, gapSum = 0, outMax = 0;
        if (ghost >= 2) {
            for (int i = 0; i < 4; i++) {
                var sc = lineScene(rng(seed, i), i % 2 == 1);
                var run = run(() -> st.build(sc.raster(), 0, 0, 0), cfg);
                var r = scoreLine(sc, Snap.of(run.eq()));
                if (r.pass()) line++;
                if (r.present()) present++;
                if (r.filled()) filled++;
                if (r.noSpread()) nospread++;
                lineSum += r.lineV2();
                if (r.gap()) {
                    gaps++;
                    gapSum += r.gapV2();
                }
                outMax = Math.max(outMax, Math.max(r.outsideV1(), r.outsideV2()));
            }
        }
        return String.format(Locale.ROOT, "ghost %d/4 ghostMax %.3f | line %d/4 present %d filled %d/2 nospread %d lineV2 %.3f gapV2 %.3f outMax %.3f", ghost, ghostMax,
                             line, present, filled, nospread, lineSum / 4, gaps == 0 ? 0 : gapSum / gaps, outMax);
    }

    /** A random setting from the search box, speed 10. */
    static Setting drawSetting(Random r, int idx) {
        java.util.function.DoubleBinaryOperator logu = (lo, hi) -> Math.exp(Math.log(lo) + (Math.log(hi) - Math.log(lo)) * r.nextDouble());
        double wp = logu.applyAsDouble(1, 8), wm = logu.applyAsDouble(.1, 1), cg = logu.applyAsDouble(1, 20), lam = logu.applyAsDouble(.5, 3),
               h = logu.applyAsDouble(.4, 1.2), tp1 = logu.applyAsDouble(.5, 2), tp2 = logu.applyAsDouble(.5, 2), psi = logu.applyAsDouble(.3, 2),
               gam = .1 + .3 * r.nextDouble(), tm = logu.applyAsDouble(.5, 2);
        String spec = String.format(Locale.ROOT, "s%d:wp=%.3f,wm=%.3f,cg=%.3f,lam=%.3f,h1=%.3f,h2=%.3f,tp1=%.3f,tp2=%.3f,psi=%.3f,gam=%.3f,tm=%.3f,sp=10", idx, wp, wm, cg,
                                    lam, h, h, tp1, tp2, psi, gam, tm);
        return parse(spec);
    }

    static void search(int n, long seed, int threads, Path out, int first) throws IOException {
        var idxs = new ArrayList<Integer>();
        for (int i = first; i < first + n; i++) idxs.add(i);
        var cfg = new Cfg(300, 1e-4);
        var lines = pmap(idxs, i -> {
            var rd = SeedStreams.laminartSettingRng(seed, i);
            for (int b = 0; b < 8; b++) rd.nextDouble();
            var st = drawSetting(rd, i);
            return st.name() + "\t" + screenEval(st, seed, cfg) + "\t" + specOf(st);
        }, threads);
        var sb = new StringBuilder();
        for (var l : lines) sb.append(l).append('\n');
        System.out.print(sb);
        if (out != null) Files.writeString(out, sb.toString(), java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
    }

    /** The spec string that {@link #parse} reads back to this setting (the keys of the search box). */
    static String specOf(Setting s) {
        var e = s.extras();
        var o = s.options();
        var p = s.params();
        return String.format(Locale.ROOT, "%s:wp=%.3f,wm=%.3f,cg=%.3f,lam=%.3f,h1=%.3f,h2=%.3f,tp1=%.3f,tp2=%.3f,psi=%.3f,gam=%.3f,tm=%.3f,sp=%.0f", s.name(), e.wPlusScale(),
                             o.wMinusScale(), e.cGain(), p.lambda(), o.hV1Scale(), o.hV2Scale(), o.tPlusV1Scale(), p.tPlusV2Scale(), e.psi(), e.gammaF(), e.tMinusScale(), e.speed());
    }

    // ------------------------------------------------------------------ driver

    /**
     * {@code LaminartCapability SETTING MEASURES N SEED THREADS [OUTFILE] [cap=T tol=R]}: runs the named measures
     * (c1, c2a, c2b, c3, c4, comma separated) for a setting spec ({@link #parse}) on N sampled stimuli, prints each report and
     * appends it to OUTFILE.
     */
    public static void main(String[] args) throws IOException {
        if (args[0].equals("evalspecs")) { // evalspecs FILE THREADS SEED: one spec per line, screenEval for each
            var specs = Files.readAllLines(Path.of(args[1])).stream().filter(l -> !l.isBlank()).toList();
            long sd = Long.parseLong(args[3]);
            var cfg0 = new Cfg(300, 1e-4);
            var res = pmap(new ArrayList<>(specs), sp -> parse(sp).name() + "\t" + screenEval(parse(sp), sd, cfg0) + "\t" + sp, Integer.parseInt(args[2]));
            res.forEach(System.out::println);
            return;
        }
        if (args[0].equals("search")) { // search N SEED THREADS OUT FIRST
            search(Integer.parseInt(args[1]), Long.parseLong(args[2]), Integer.parseInt(args[3]), Path.of(args[4]), Integer.parseInt(args[5]));
            return;
        }
        Setting st = parse(args[0]);
        String[] measures = args[1].split(",");
        int n = Integer.parseInt(args[2]);
        long seed = Long.parseLong(args[3]);
        int threads = Integer.parseInt(args[4]);
        Path out = args.length > 5 && !args[5].isEmpty() ? Path.of(args[5]) : null;
        Cfg cfg = Cfg.SCREEN;
        for (int i = 6; i < args.length; i++) {
            if (args[i].startsWith("cap=")) cfg = new Cfg(Double.parseDouble(args[i].substring(4)), cfg.tol());
            if (args[i].startsWith("tol=")) cfg = new Cfg(cfg.capT(), Double.parseDouble(args[i].substring(4)));
        }
        for (String m : measures) {
            long t0 = System.nanoTime();
            Report r = switch (m.trim()) {
                case "c1" -> c1(st, n, seed, threads, cfg);
                case "c1q" -> c1(st, n, seed, threads, cfg, true);
                case "c1od" -> c1(st, n, seed, threads, cfg, false, true);
                case "c2a" -> c2a(st, n, seed, threads, cfg);
                case "c2b" -> c2b(st, n, seed, threads, cfg);
                case "c3" -> c3(st, n, seed, threads, cfg);
                case "c4" -> c4(st, threads, cfg);
                default -> throw new IllegalArgumentException(m);
            };
            r.line("(%s, n=%d, seed=%d, cap=%.0f tol=%.0e, %.0f s)", m, n, seed, cfg.capT(), cfg.tol(), (System.nanoTime() - t0) / 1e9);
            System.out.print(r.sb);
            if (out != null) Files.writeString(out, r.sb.toString(), java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
        }
    }
}
