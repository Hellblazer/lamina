// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Ci;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.PathRecipe;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.PathScene;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Scene;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Setting;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Snap;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static com.hellblazer.lamina.cortical.laminart.LaminartCapability.*;

/**
 * lamina-79q: the lever-drop table and the C2b diagnosis, on the production kit circuit ({@link LaminartCapabilityKit}).
 * Several settings run as threads inside one JVM, each setting's measures sequential.
 *
 * <p>{@code LaminartMinimal eval SPECFILE MEASURES SEED THREADS [OUT [INNER]]}: one {@link LaminartCapability#parse} spec per line
 * (blank and # lines skipped; INNER threads inside each c1, c2b and c3 task); MEASURES a comma list of c1, c2a, c2b, c3, c4 as {@link LaminartCapabilityKit}.
 * {@code LaminartMinimal c2bdiag SPEC N SEED THREADS [OUT]}: the path-among-distractors Delta at jitters 0 to 90 in steps of
 * 15, by plane, and the response of one isolated bar at the same angles. {@code c2bscr SPEC N SEED THREADS [OUT]}: the same
 * path elements collinear and staggered (contour gain with the element footprint held fixed).
 *
 * <p>lamina-79q, 2026-12-10: {@code c2b2check SEED N} the render check of the redrawn C2b ({@link LaminartC2bRedraw}, no circuit);
 * {@code c2b2run SPEC SEED THREADS [OUT]} the isolated-element response by angle, then the redrawn C2b measure. The old C2b and the
 * diagnostics above stay as they were; {@code eval} also takes {@code c2b2} as a measure.
 *
 * <p>lamina-79q, 2026-12-10, second declaration: {@code c2b3check SEED N [OUT]} and {@code c2b3run SPEC SEED THREADS [OUT]} are the same
 * for the redraw at the old C2b's own scale (20 x 48, {@link LaminartC2bRedraw#ORIGINAL}); {@code eval} also takes {@code c2b3}.
 */
final class LaminartMinimal {

    private LaminartMinimal() {}

    static final double[] SWEEP = {0, 15, 30, 45, 60, 75, 90};

    static String evalOne(Setting st, String measures, long seed, int inner) {
        var sb = new StringBuilder("=== ").append(st.name()).append(" ===\n");
        for (String m : measures.split(",")) {
            long t0 = System.nanoTime();
            var r = switch (m.trim()) {
                case "c1" -> LaminartCapabilityKit.c1(st, seed, inner);
                case "c2a" -> LaminartCapabilityKit.c2a(st, seed, 1);
                case "c2b" -> LaminartCapabilityKit.c2b(st, seed, inner);
                case "c2b2" -> LaminartC2bRedraw.c2b(st, seed, inner);
                case "c2b3" -> LaminartC2bRedraw.c2b(LaminartC2bRedraw.ORIGINAL, st, seed, inner);
                case "c2b4" -> LaminartC2bRedraw.c2b(LaminartC2b4.GEO, st, seed, inner);
                case "c3" -> LaminartCapabilityKit.c3(st, seed, inner);
                case "c4" -> LaminartCapabilityKit.c4(st);
                default -> throw new IllegalArgumentException(m);
            };
            r.line("(kit %s, %s, seed=%d, %.0f s)", m, st.name(), seed, (System.nanoTime() - t0) / 1e9);
            sb.append(r.sb);
        }
        return sb.toString();
    }

    /** One task per (setting, measure): a spec line may end in {@code |m1,m2} to name its own measures. */
    static void eval(Path specs, String measures, long seed, int threads, Path out, int inner) throws Exception {
        var tasks = new ArrayList<Runnable>();
        for (String l : Files.readAllLines(specs)) {
            if (l.isBlank() || l.startsWith("#")) continue;
            String spec = l.trim(), ms = measures;
            int bar = spec.indexOf('|');
            if (bar >= 0) {
                ms = spec.substring(bar + 1).trim();
                spec = spec.substring(0, bar).trim();
            }
            var st = parse(spec);
            for (String m : ms.split(",")) tasks.add(() -> emit(evalOne(st, m.trim(), seed, inner), out));
        }
        ExecutorService ex = Executors.newFixedThreadPool(threads);
        var futs = new ArrayList<Future<?>>();
        for (var t : tasks) futs.add(ex.submit(t));
        for (var f : futs) f.get();
        ex.shutdown();
    }

    static synchronized void emit(String s, Path out) {
        System.out.print(s);
        System.out.flush();
        if (out != null) {
            try {
                Files.writeString(out, s, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    // ------------------------------------------------------------------ C2b diagnosis

    /**
     * Every readout here is over the element's footprint, its pixels and their 8-neighbour ring ({@link ElementFootprint}, lamina-c24),
     * the cells a shared ring cell excepted. Path elements first, then distractors.
     */
    private static int[][] footprints(PathScene sc, Snap s) {
        int[][] px = new int[sc.path().length + sc.distractors().length][];
        System.arraycopy(sc.path(), 0, px, 0, sc.path().length);
        System.arraycopy(sc.distractors(), 0, px, sc.path().length, sc.distractors().length);
        return ElementFootprint.exclusive(s.rows(), s.cols(), px);
    }

    /** Mean path response minus mean distractor response, taking one plane ({@code plane} 0 or 1) or the larger of both (-1). */
    private static double delta(PathScene sc, Snap s, boolean area2, int plane) {
        double p = 0, d = 0;
        int[][] fp = footprints(sc, s);
        int np = sc.path().length;
        for (int i = 0; i < fp.length; i++) {
            double v = ElementFootprint.mean(s, area2, plane, fp[i]);
            if (i < np) p += v;
            else d += v;
        }
        return p / np - d / sc.distractors().length;
    }

    static String diag(Setting st, int n, long seed, int threads) throws Exception {
        var sb = new StringBuilder();
        var line = (java.util.function.BiConsumer<String, Object[]>) (f, a) -> sb.append(String.format(Locale.ROOT, f, a)).append('\n');
        line.accept("C2b diagnosis, kit, setting %s, %d stimuli", new Object[] {st, n});
        ExecutorService ex = Executors.newFixedThreadPool(threads);
        // path scenes: [stimulus][jitter] -> {dV2 max, dV2 plane0, dV2 plane1, dV1 max}
        var futs = new ArrayList<Future<double[]>>();
        for (int i = 0; i < n; i++) {
            final int idx = i;
            for (int j = 0; j < SWEEP.length; j++) {
                final int jj = j;
                futs.add(ex.submit(() -> {
                    var rc = pathRecipe(rng(seed, idx));
                    var sc = render(rc, SWEEP[jj]);
                    var s = LaminartCapabilityKit.settle(st, sc.raster(), 0, 0, 0).kit().snap();
                    return new double[] {delta(sc, s, true, -1), delta(sc, s, true, 0), delta(sc, s, true, 1), delta(sc, s, false, -1)};
                }));
            }
        }
        // isolated bar at each angle, strength 0.2, centre (9.5, 24): V1 and V2 mean z over the bar, plane 0 and plane 1
        var bars = new ArrayList<Future<double[]>>();
        for (double deg : SWEEP) {
            bars.add(ex.submit(() -> {
                var e = new Elem(9.5, 24, deg);
                int[] px = pixels(e, PATH_ROWS, PATH_COLS);
                double[] im = new double[PATH_ROWS * PATH_COLS];
                for (int p : px) im[p] = .2;
                var s = LaminartCapabilityKit.settle(st, new Scene.Raster(PATH_ROWS, PATH_COLS, im), 0, 0, 0).kit().snap();
                int[] cells = ElementFootprint.of(PATH_ROWS, PATH_COLS, px);
                return new double[] {ElementFootprint.mean(s, false, 0, cells), ElementFootprint.mean(s, false, 1, cells), ElementFootprint.mean(s, true, 0, cells),
                                     ElementFootprint.mean(s, true, 1, cells), px.length};
            }));
        }
        double[][][] r = new double[n][SWEEP.length][];
        int k = 0;
        for (int i = 0; i < n; i++) for (int j = 0; j < SWEEP.length; j++) r[i][j] = futs.get(k++).get();
        double[][] b = new double[SWEEP.length][];
        for (int j = 0; j < SWEEP.length; j++) b[j] = bars.get(j).get();
        ex.shutdown();

        line.accept("Delta by jitter (mean, 95%% t interval), V2 larger-of-planes, V2 plane 0 (horizontal bars), V2 plane 1, V1 larger-of-planes", new Object[0]);
        for (int j = 0; j < SWEEP.length; j++) {
            line.accept("  jitter %3.0f  V2max %s", new Object[] {SWEEP[j], col(r, j, 0)});
            line.accept("              V2p0  %s", new Object[] {col(r, j, 1)});
            line.accept("              V2p1  %s", new Object[] {col(r, j, 2)});
            line.accept("              V1max %s", new Object[] {col(r, j, 3)});
        }
        line.accept("Paired steps in V2 larger-of-planes (Delta(a) - Delta(b)):", new Object[0]);
        for (int j = 0; j + 1 < SWEEP.length; j++) {
            double[] d = new double[n];
            for (int i = 0; i < n; i++) d[i] = r[i][j][0] - r[i][j + 1][0];
            line.accept("  %3.0f - %3.0f  %s", new Object[] {SWEEP[j], SWEEP[j + 1], tCi(d)});
        }
        double[] mirror = new double[n];
        for (int i = 0; i < n; i++) mirror[i] = r[i][2][0] - r[i][4][0];
        line.accept("Mirror pair Delta(30) - Delta(60), V2 larger-of-planes: %s", new Object[] {tCi(mirror)});
        line.accept("Isolated bar (strength 0.2), mean z over its footprint (pixels and 8-neighbour ring): angle, V1 p0, V1 p1, V2 p0, V2 p1, pixels", new Object[0]);
        for (int j = 0; j < SWEEP.length; j++) {
            line.accept("  %3.0f  %.4f %.4f %.4f %.4f  %d", new Object[] {SWEEP[j], b[j][0], b[j][1], b[j][2], b[j][3], (int) b[j][4]});
        }
        return sb.toString();
    }


    /**
     * Contour integration free of the element's own footprint: the same path elements (same angles, same footprints) as a
     * collinear row and as a staggered row (alternate elements moved 3 rows up and down, a whole-row shift, so each
     * footprint is unchanged), the same distractors in both (those near either arrangement dropped). Gain(beta) is the paired
     * difference in mean path-element response, collinear minus staggered.
     */
    static String scramble(Setting st, int n, long seed, int threads) throws Exception {
        double[] betas = {0, 30, 60, 90};
        var sb = new StringBuilder(String.format(Locale.ROOT, "C2b scramble control, kit, setting %s, %d stimuli%n", st, n));
        ExecutorService ex = Executors.newFixedThreadPool(threads);
        var futs = new ArrayList<Future<double[]>>();
        for (int i = 0; i < n; i++) {
            for (double beta : betas) {
                final int idx = i;
                futs.add(ex.submit(() -> {
                    var rc = pathRecipe(rng(seed, idx));
                    var stag = new Elem[rc.path().length];
                    for (int e = 0; e < stag.length; e++) {
                        var p = rc.path()[e];
                        stag[e] = new Elem(p.row() + (e % 2 == 0 ? 3 : -3), p.col(), p.deg());
                    }
                    var keep = new ArrayList<Elem>();
                    for (var d : rc.distractors()) {
                        boolean ok = true;
                        for (var q : stag) if (Math.hypot(q.row() - d.row(), q.col() - d.col()) < 5.0) ok = false;
                        if (ok) keep.add(d);
                    }
                    var coll = new PathRecipe(rc.strength(), rc.path(), rc.sign(), keep.toArray(Elem[]::new));
                    var scr = new PathRecipe(rc.strength(), stag, rc.sign(), keep.toArray(Elem[]::new));
                    var sc1 = render(coll, beta);
                    var s1 = LaminartCapabilityKit.settle(st, sc1.raster(), 0, 0, 0).kit().snap();
                    var sc2 = render(scr, beta);
                    var s2 = LaminartCapabilityKit.settle(st, sc2.raster(), 0, 0, 0).kit().snap();
                    return new double[] {pathMean(sc1, s1, true), pathMean(sc2, s2, true), pathMean(sc1, s1, false), pathMean(sc2, s2, false)};
                }));
            }
        }
        double[][] r = new double[n * betas.length][];
        for (int k = 0; k < r.length; k++) r[k] = futs.get(k).get();
        ex.shutdown();
        sb.append("Mean path-element response (larger of planes), collinear and staggered, and their paired difference:\n");
        for (int j = 0; j < betas.length; j++) {
            double[] c2 = new double[n], s2 = new double[n], g2 = new double[n], g1 = new double[n];
            for (int i = 0; i < n; i++) {
                var x = r[i * betas.length + j];
                c2[i] = x[0];
                s2[i] = x[1];
                g2[i] = x[0] - x[1];
                g1[i] = x[2] - x[3];
            }
            sb.append(String.format(Locale.ROOT, "  jitter %2.0f  V2 collinear %.4f staggered %.4f gain %s   V1 gain %s%n", betas[j], tCi(c2).mean(), tCi(s2).mean(), tCi(g2), tCi(g1)));
        }
        double[] d = new double[n];
        for (int i = 0; i < n; i++) d[i] = r[i * betas.length + 1][0] - r[i * betas.length + 1][1] - (r[i * betas.length + 2][0] - r[i * betas.length + 2][1]);
        sb.append(String.format(Locale.ROOT, "Gain(30) - Gain(60), V2: %s%n", tCi(d)));
        for (int i = 0; i < n; i++) d[i] = r[i * betas.length][0] - r[i * betas.length][1] - (r[i * betas.length + 3][0] - r[i * betas.length + 3][1]);
        sb.append(String.format(Locale.ROOT, "Gain(0) - Gain(90), V2: %s%n", tCi(d)));
        return sb.toString();
    }

    private static double pathMean(PathScene sc, Snap s, boolean area2) {
        double p = 0;
        int[][] fp = footprints(sc, s);
        for (int i = 0; i < sc.path().length; i++) p += ElementFootprint.mean(s, area2, -1, fp[i]);
        return p / sc.path().length;
    }

    private static Ci col(double[][][] r, int j, int c) {
        double[] x = new double[r.length];
        for (int i = 0; i < r.length; i++) x[i] = r[i][j][c];
        return tCi(x);
    }

    public static void main(String[] args) throws Exception {
        switch (args[0]) {
            case "eval" -> eval(Path.of(args[1]), args[2], Long.parseLong(args[3]), Integer.parseInt(args[4]), args.length > 5 && !args[5].isEmpty() ? Path.of(args[5]) : null,
                      args.length > 6 ? Integer.parseInt(args[6]) : 1);
            case "c2bdiag" -> {
                String s = diag(parse(args[1]), Integer.parseInt(args[2]), Long.parseLong(args[3]), Integer.parseInt(args[4]));
                emit(s, args.length > 5 ? Path.of(args[5]) : null);
            }
            case "c2bscr" -> {
                String s = scramble(parse(args[1]), Integer.parseInt(args[2]), Long.parseLong(args[3]), Integer.parseInt(args[4]));
                emit(s, args.length > 5 ? Path.of(args[5]) : null);
            }
            case "c2b2check" -> emit(LaminartC2bRedraw.renderCheck(Long.parseLong(args[1]), Integer.parseInt(args[2])), args.length > 3 ? Path.of(args[3]) : null);
            case "c2b3check" -> emit(LaminartC2bRedraw.renderCheck(LaminartC2bRedraw.ORIGINAL, Long.parseLong(args[1]), Integer.parseInt(args[2])), args.length > 3 ? Path.of(args[3]) : null);
            case "c2b4check" -> emit(LaminartC2b4.renderCheck(Long.parseLong(args[1]), Integer.parseInt(args[2])), args.length > 3 ? Path.of(args[3]) : null);
            case "c2b3run" -> {
                var st = parse(args[1]);
                long seed = Long.parseLong(args[2]);
                int threads = Integer.parseInt(args[3]);
                var out = args.length > 4 && !args[4].isEmpty() ? Path.of(args[4]) : null;
                var g = LaminartC2bRedraw.ORIGINAL;
                long t0 = System.nanoTime();
                emit(LaminartC2bRedraw.isolated(g, st, threads) + String.format(Locale.ROOT, "(isolated, %.0f s)%n", (System.nanoTime() - t0) / 1e9), out);
                t0 = System.nanoTime();
                var r = LaminartC2bRedraw.c2b(g, st, seed, threads);
                r.line("(kit c2b3, %s, seed=%d, %.0f s)", st.name(), seed, (System.nanoTime() - t0) / 1e9);
                emit(r.sb.toString(), out);
            }
            case "c2b2run" -> {
                var st = parse(args[1]);
                long seed = Long.parseLong(args[2]);
                int threads = Integer.parseInt(args[3]);
                var out = args.length > 4 && !args[4].isEmpty() ? Path.of(args[4]) : null;
                long t0 = System.nanoTime();
                emit(LaminartC2bRedraw.isolated(st, threads) + String.format(Locale.ROOT, "(isolated, %.0f s)%n", (System.nanoTime() - t0) / 1e9), out);
                t0 = System.nanoTime();
                var r = LaminartC2bRedraw.c2b(st, seed, threads);
                r.line("(kit c2b2, %s, seed=%d, %.0f s)", st.name(), seed, (System.nanoTime() - t0) / 1e9);
                emit(r.sb.toString(), out);
            }
            default -> throw new IllegalArgumentException(args[0]);
        }
    }
}
