// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import com.hellblazer.lamina.cortical.fillingin.FillingInStimuli.Display;
import com.hellblazer.lamina.cortical.fillingin.FillingInStimuli.Rect;
import com.hellblazer.lamina.cortical.laminart.LaminartKitSetting;
import com.hellblazer.lamina.cortical.laminart.LaminartLattice;
import com.hellblazer.lamina.cortical.lightness.LightnessFrontEnd;
import com.hellblazer.lamina.stats.SeedStreams;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.function.IntFunction;
import java.util.stream.IntStream;

import static com.hellblazer.lamina.cortical.fillingin.FillingInCapability.*;

/**
 * F1, F2, F3a and F3b of {@link FillingInCapability}, same stimuli, seeds, thresholds and verdict rules, with the
 * boundary from LAMINART at {@code core5-cg4} ({@link LaminartBoundary}) beside the interim boundary (D1) in the same
 * run. The declaration is the dated section "2026-12-10, LAMINART boundary" of docs/fillingin/README.md, written before
 * the scored run.
 *
 * <p>Two things differ from the first harness, both declared: the LAMINART input is the front end's S times
 * {@code inGain}, and Y is sum_k F of V2 times {@code outGain} averaged onto the half lattice. The gap of F2 is opened
 * over the width of the wall, {@link #openWideGap}: seven boundary columns centred on the wall's corner column, so a
 * wall that is several cells thick is opened as the one-column D1 wall was (for D1 the two operators give the same
 * boundary, which the report checks against the first run).
 *
 * <p>Run: {@code FillingInLaminartCapability MODE INGAIN OUTGAIN THREADS [OUTFILE]}, MODE {@code score} (F1 to F3, or {@code score12} and {@code score3} as two runs of the same stimuli) or
 * {@code diag} (the four squares of the first run that missed F1, with the wall profiles).
 */
final class FillingInLaminartCapability {

    static final String SPEC = LaminartKitSetting.CORE5_CG4;
    static final float CAP_T = 2500f; // engineering: the cap of the LAMINART capability runs
    static final float LONG_CHECKPOINT = 2500f; // engineering: the cap of the first scored run, kept as the checkpoint of the rerun
    static final int WALL_HALF_WIDTH = 3; // engineering: the gap opens boundary columns c0-1-3 .. c0-1+3
    /** The squares of the first scored run (seeds 5000 + k) whose D1 contrast was under 0.95. */
    static final long[] F1_MISSES = {5002, 5006, 5016, 5023}; // docs/fillingin/capability-run.txt

    final float inGain, outGain;
    /** The cap on settle time of this run: {@link #CAP_T}, or the {@code fillingin.cap} property (the F3 rerun of 2026-12-10 uses 10000). */
    final float capT;

    /** Per-thread models: a front end, the D1 stage and the LAMINART stage for one display size. */
    final class Models {
        final LightnessFrontEnd fe;
        final SurfaceLightness d1, lam;
        final LaminartBoundary boundary;
        final float[] input;

        Models(int n) {
            fe = new LightnessFrontEnd(LP, n, n);
            d1 = SurfaceLightness.lightnessContrast(LP, PRINTED, n, n); // D1, named since LAMINART became the default
            lam = SurfaceLightness.lightnessContrast(LP, PRINTED, n, n); // its boundary comes from this harness's own LaminartBoundary and gains, through computeBoundary(source, image)
            boundary = new LaminartBoundary(LaminartKitSetting.circuit(SPEC, n, n), new LaminartLattice(n, n, 2), // engineering: two orientations, the kit's lattice
                                            LaminartKitSetting.gamma(SPEC), outGain, LaminartKitSetting.dt(), LaminartKitSetting.rateTol(), capT);
            input = new float[n * n];
        }

        /** The LAMINART boundary of the processed front end into {@code lam.boundary()}; the input is S times inGain. */
        void laminartBoundary() {
            float[] s = fe.retinal();
            for (int i = 0; i < input.length; i++) input[i] = s[i] * inGain;
            lam.computeBoundary(boundary, input);
        }
    }

    private final ThreadLocal<Models> small = ThreadLocal.withInitial(() -> new Models(FillingInStimuli.SMALL));
    private final ThreadLocal<Models> large = ThreadLocal.withInitial(() -> new Models(FillingInStimuli.N));
    private final ForkJoinPool pool;
    private final List<String> report = new ArrayList<>();

    FillingInLaminartCapability(float inGain, float outGain, int threads) { this(inGain, outGain, threads, CAP_T); }

    FillingInLaminartCapability(float inGain, float outGain, int threads, float capT) {
        this.capT = capT;
        this.inGain = inGain;
        this.outGain = outGain;
        this.pool = new ForkJoinPool(threads);
    }

    List<String> report() { return report; }

    void line(String s) {
        report.add(s);
        System.out.println(s);
    }

    private <T> List<T> parallel(int n, IntFunction<T> f) {
        try {
            return pool.submit(() -> IntStream.range(0, n).parallel().mapToObj(f).toList()).get();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** Open g links of the left wall over the wall's width: the rows of {@link FillingInCapability#openGap}, boundary columns c0-4 .. c0+2. */
    static void openWideGap(float[] y, Rect sq, int n, int g) {
        if (g == 0) return;
        int bc = n - 1, b0 = sq.c0() - 1;
        int mid = (sq.r0() + sq.r1()) / 2 - g / 2;
        for (int a = mid - 1; a <= mid + g - 1; a++) {
            for (int b = b0 - WALL_HALF_WIDTH; b <= b0 + WALL_HALF_WIDTH; b++) y[a * bc + b] = 0f;
        }
    }

    /** The boundary row across the left wall, columns c0-5 .. c0+3, on the row of the square's middle. */
    static String wallProfile(float[] y, Rect sq, int n) {
        int bc = n - 1, a = (sq.r0() + sq.r1()) / 2 - 1;
        StringBuilder sb = new StringBuilder();
        for (int b = sq.c0() - 5; b <= sq.c0() + 3; b++) sb.append(String.format(" %.3f", y[a * bc + b]));
        return sb.toString();
    }

    /** The boundary column across the top wall, rows r0-5 .. r0+3, at the square's middle column. */
    static String topProfile(float[] y, Rect sq, int n) {
        int bc = n - 1, b = (sq.c0() + sq.c1()) / 2 - 1;
        StringBuilder sb = new StringBuilder();
        for (int a = sq.r0() - 5; a <= sq.r0() + 3; a++) sb.append(String.format(" %.3f", y[a * bc + b]));
        return sb.toString();
    }

    // ---- F1, F2 ----

    record Arm(double[] contrastByGap, double closure, String left, String top) {}

    record SquareResult(long seed, double rho, int side, Arm d1, Arm lam, boolean converged, float settleT, double peakY) {}

    Arm arm(Models m, SurfaceLightness stage, float[] pooled, Rect sq, int n) {
        float[] closed = stage.boundary().clone();
        double[] byGap = new double[GAPS.length];
        for (int k = 0; k < GAPS.length; k++) {
            System.arraycopy(closed, 0, stage.boundary(), 0, closed.length);
            openWideGap(stage.boundary(), sq, n, GAPS[k]);
            stage.fill(pooled);
            byGap[k] = contrast(stage.filled(), pooled, sq, n);
        }
        return new Arm(byGap, wallClosure(closed, sq, n), wallProfile(closed, sq, n), topProfile(closed, sq, n));
    }

    SquareResult square(long seed) {
        Models m = small.get();
        int n = FillingInStimuli.SMALL;
        Display d = FillingInStimuli.square(seed);
        Rect sq = d.regions()[0];
        m.fe.process(d.image(), HC_TOL);
        float[] pooled = m.fe.pooled();
        m.d1.computeBoundary(m.fe.retinal());
        Arm a1 = arm(m, m.d1, pooled, sq, n);
        m.laminartBoundary();
        double peak = 0;
        for (float v : m.lam.boundary()) peak = Math.max(peak, v);
        Arm a2 = arm(m, m.lam, pooled, sq, n);
        return new SquareResult(seed, d.rho()[0], sq.r1() - sq.r0(), a1, a2, m.boundary.lastConverged(), m.boundary.lastT(), peak);
    }

    record F12(int f1D1, int f1Lam, int f2D1, int f2Lam, int n) {}

    F12 f1f2(long[] seeds, boolean full) {
        List<SquareResult> rs = parallel(seeds.length, k -> square(seeds[k]));
        int n = rs.size();
        int f1a = 0, f1b = 0, f2a = 0, f2b = 0, conv = 0;
        double[][] ca = new double[GAPS.length][n], cb = new double[GAPS.length][n];
        int monoA = 0, monoB = 0;
        line("");
        line("F1/F2: " + n + " square displays, 96 x 96, LAMINART core5-cg4, input gain " + inGain + ", output gain " + outGain);
        line("  per display: seed, rho, side | C at g = 0, 1, 3, 6 for D1 and for LAMINART | weakest crossing link (boundary sum) | settle t, peak Y");
        for (int k = 0; k < n; k++) {
            SquareResult r = rs.get(k);
            if (r.d1().contrastByGap()[0] >= F1_BAR) f1a++;
            if (r.lam().contrastByGap()[0] >= F1_BAR) f1b++;
            if (r.d1().contrastByGap()[2] <= F2_BAR) f2a++;
            if (r.lam().contrastByGap()[2] <= F2_BAR) f2b++;
            if (r.converged()) conv++;
            boolean da = true, db = true;
            for (int g = 0; g < GAPS.length; g++) {
                ca[g][k] = r.d1().contrastByGap()[g];
                cb[g][k] = r.lam().contrastByGap()[g];
                if (g > 0) {
                    da &= ca[g][k] <= ca[g - 1][k] + 1e-6;
                    db &= cb[g][k] <= cb[g - 1][k] + 1e-6;
                }
            }
            if (da) monoA++;
            if (db) monoB++;
            line(String.format("  %d rho %.3f side %d | D1 %s | LAM %s | closure D1 %.3f LAM %.3f | t %.1f%s peak Y %.3f", r.seed(), r.rho(), r.side(),
                               fmt4(r.d1().contrastByGap()), fmt4(r.lam().contrastByGap()), r.d1().closure(), r.lam().closure(), r.settleT(),
                               r.converged() ? "" : " NOT CONVERGED", r.peakY()));
            if (!full || r.d1().contrastByGap()[0] < F1_BAR || r.lam().contrastByGap()[0] < F1_BAR) {
                line("      left wall, boundary columns c0-5..c0+3, middle row:  D1" + r.d1().left() + " | LAM" + r.lam().left());
                line("      top wall, boundary rows r0-5..r0+3, middle column:   D1" + r.d1().top() + " | LAM" + r.lam().top());
            }
        }
        for (int g = 0; g < GAPS.length; g++) {
            double[] ta = tInterval(ca[g]), tb = tInterval(cb[g]);
            line(String.format("  contrast kept C, gap %d: D1 mean %.4f [%.4f, %.4f]; LAMINART mean %.4f [%.4f, %.4f], min %.4f", GAPS[g], ta[0], ta[1], ta[2],
                               tb[0], tb[1], tb[2], java.util.Arrays.stream(cb[g]).min().orElse(0)));
        }
        line("  C falls with the gap on D1 " + monoA + " of " + n + ", LAMINART " + monoB + " of " + n + "; LAMINART settle converged on " + conv + " of " + n);
        line("  F1 (C >= " + F1_BAR + " at g = 0): D1 " + wilsonText(f1a, n) + " -> " + verdict(f1a, n));
        line("  F1 (C >= " + F1_BAR + " at g = 0): LAMINART " + wilsonText(f1b, n) + " -> " + verdict(f1b, n));
        line("  F2 (C <= " + F2_BAR + " at g = " + GAP + "): D1 " + wilsonText(f2a, n) + " -> " + verdict(f2a, n));
        line("  F2 (C <= " + F2_BAR + " at g = " + GAP + "): LAMINART " + wilsonText(f2b, n) + " -> " + verdict(f2b, n));
        return new F12(f1a, f1b, f2a, f2b, n);
    }

    static String verdict(int k, int n) { return wilson(k, n)[0] >= WILSON_BAR ? "holds" : "misses"; }

    static String fmt4(double[] c) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < c.length; i++) sb.append(i == 0 ? "" : " ").append(String.format("%.3f", c[i]));
        return sb.toString();
    }

    // ---- F3 ----

    record F3Result(String kind, double[] port1, double[] d1, double[] lam, boolean converged, float settleT) {}

    F3Result f3(Display d) {
        Models m = large.get();
        m.fe.process(d.image(), HC_TOL);
        float white = LP.white();
        m.d1.process(m.fe);
        m.laminartBoundary();
        m.lam.fill(m.fe.pooled());
        return new F3Result(d.kind(), patches(m.fe.lightness(), d, white), patches(m.d1.lightness(), d, white), patches(m.lam.lightness(), d, white),
                            m.boundary.lastConverged(), m.boundary.lastT());
    }

    private static double[] patches(float[] lightness, Display d, float white) {
        double[] out = new double[d.regions().length];
        for (int i = 0; i < out.length; i++) out[i] = d.regions()[i].interior().mean(lightness, FillingInStimuli.N) / white;
        return out;
    }

    record F3Verdict(int patchD1, int patchLam, int patches, int orderD1, int orderLam, int displays) {}

    F3Verdict f3(int articulationSeeds) {
        List<Display> displays = f3Displays(articulationSeeds);
        List<F3Result> rs = parallel(displays.size(), k -> f3(displays.get(k)));
        int pa = 0, pb = 0, np = 0, oa = 0, ob = 0, conv = 0;
        List<Double> da = new ArrayList<>(), db = new ArrayList<>();
        line("");
        line("F3: " + rs.size() + " displays, 200 x 200, LAMINART core5-cg4, input gain " + inGain + ", output gain " + outGain);
        for (int k = 0; k < rs.size(); k++) {
            F3Result r = rs.get(k);
            if (r.converged()) conv++;
            for (int i = 0; i < r.port1().length; i++) {
                double x = Math.abs(r.d1()[i] - r.port1()[i]), y = Math.abs(r.lam()[i] - r.port1()[i]);
                da.add(x);
                db.add(y);
                if (x <= F3A_BAR) pa++;
                if (y <= F3A_BAR) pb++;
                np++;
            }
            boolean ka = orderKept(r.port1(), r.d1()), kb = orderKept(r.port1(), r.lam());
            if (ka) oa++;
            if (kb) ob++;
            line(String.format("  display %d (%s) t %.1f%s order D1 %b LAM %b; port 1 %s; D1 %s; LAM %s", k, r.kind(), r.settleT(), r.converged() ? "" : " NOT CONVERGED",
                               ka, kb, fmt3(r.port1()), fmt3(r.d1()), fmt3(r.lam())));
        }
        double[] ta = tInterval(da.stream().mapToDouble(Double::doubleValue).toArray());
        double[] tb = tInterval(db.stream().mapToDouble(Double::doubleValue).toArray());
        line(String.format("  |filled - port 1| in white: D1 mean %.4f [%.4f, %.4f]; LAMINART mean %.4f [%.4f, %.4f], max %.4f", ta[0], ta[1], ta[2], tb[0], tb[1], tb[2],
                           db.stream().mapToDouble(Double::doubleValue).max().orElse(0)));
        line("  LAMINART settle converged on " + conv + " of " + rs.size());
        line("  F3a (|difference| <= " + F3A_BAR + " of white): D1 " + wilsonText(pa, np) + " -> " + verdict(pa, np));
        line("  F3a (|difference| <= " + F3A_BAR + " of white): LAMINART " + wilsonText(pb, np) + " -> " + verdict(pb, np));
        line("  F3b (order of pairs separated by more than " + F3B_SEPARATION + " kept): D1 " + wilsonText(oa, rs.size()) + " -> " + verdict(oa, rs.size()));
        line("  F3b (order of pairs separated by more than " + F3B_SEPARATION + " kept): LAMINART " + wilsonText(ob, rs.size()) + " -> " + verdict(ob, rs.size()));
        return new F3Verdict(pa, pb, np, oa, ob, rs.size());
    }


    // ---- F3 rerun with the cap raised (2026-12-10), both caps scored from one trajectory ----

    /** The weakest crossing link of each side of {@code r}: {left, right, top, bottom} boundary sums, and the row or column of each. */
    static double[][] sideClosures(float[] y, Rect r, int n) {
        int bc = n - 1;
        double[] least = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
        double[] at = new double[4];
        for (int i = r.r0(); i < r.r1(); i++) {
            double l = y[(i - 1) * bc + r.c0() - 1] + y[i * bc + r.c0() - 1], rt = y[(i - 1) * bc + r.c1() - 1] + y[i * bc + r.c1() - 1];
            if (l < least[0]) { least[0] = l; at[0] = i; }
            if (rt < least[1]) { least[1] = rt; at[1] = i; }
        }
        for (int j = r.c0(); j < r.c1(); j++) {
            double t = y[(r.r0() - 1) * bc + j - 1] + y[(r.r0() - 1) * bc + j], b = y[(r.r1() - 1) * bc + j - 1] + y[(r.r1() - 1) * bc + j];
            if (t < least[2]) { least[2] = t; at[2] = j; }
            if (b < least[3]) { least[3] = b; at[3] = j; }
        }
        return new double[][] {least, at};
    }

    /** One state of the LAMINART stage on a display: the time reached, whether the rule held, the last rate, patch lightness, side closures. */
    record Snap(float t, boolean settled, double rate, double[] lightness, double[][][] sides) {}

    record LongResult(String kind, double[] port1, double[] d1, double[] rho, Snap early, Snap end) {}

    private Snap snapshot(Models m, Display d, java.nio.file.Path boundaryFile) {
        float white = LP.white();
        m.boundary.read(m.lam.boundary());
        m.lam.fill(m.fe.pooled());
        float[] y = m.lam.boundary();
        double[][][] sides = new double[d.regions().length][][];
        for (int i = 0; i < sides.length; i++) sides[i] = sideClosures(y, d.regions()[i], FillingInStimuli.N);
        saveBoundary(boundaryFile, y);
        return new Snap(m.boundary.lastT(), m.boundary.lastConverged(), m.boundary.lastRate(), patches(m.lam.lightness(), d, white), sides);
    }

    private static void saveBoundary(java.nio.file.Path file, float[] y) {
        try {
            java.nio.file.Files.createDirectories(file.toAbsolutePath().getParent());
            java.nio.ByteBuffer bb = java.nio.ByteBuffer.allocate(y.length * Float.BYTES);
            bb.asFloatBuffer().put(y);
            try (var out = new java.util.zip.GZIPOutputStream(java.nio.file.Files.newOutputStream(file))) { out.write(bb.array()); }
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    static final java.nio.file.Path BOUNDARY_DIR = java.nio.file.Path.of(System.getProperty("fillingin.boundaryDir", "target/f3-boundary"));

    LongResult f3Long(Display d, int k, float checkpoint) {
        Models m = large.get();
        m.fe.process(d.image(), HC_TOL);
        float white = LP.white();
        m.d1.process(m.fe);
        double[] d1 = patches(m.d1.lightness(), d, white), port1 = patches(m.fe.lightness(), d, white);
        float[] s = m.fe.retinal();
        for (int i = 0; i < m.input.length; i++) m.input[i] = s[i] * inGain;
        m.boundary.begin(m.input);
        float chunk = 500f; // engineering: progress is printed every 500 time units
        for (float t = chunk; ; t += chunk) {
            boolean done = m.boundary.advance(Math.min(t, checkpoint));
            System.out.printf("  progress display %d t %.1f rate %.3g%s%n", k, m.boundary.lastT(), m.boundary.lastRate(), done ? " settled" : "");
            if (done || t >= checkpoint) break;
        }
        Snap early = snapshot(m, d, BOUNDARY_DIR.resolve(String.format("display-%02d-t%d.bin.gz", k, Math.round(checkpoint))));
        System.out.printf("  display %d checkpoint t %.1f settled %b rate %.3g%n", k, early.t(), early.settled(), early.rate());
        for (float t = checkpoint + chunk; !m.boundary.lastConverged() && m.boundary.lastT() < capT; t += chunk) {
            m.boundary.advance(Math.min(t, capT));
            System.out.printf("  progress display %d t %.1f rate %.3g%s%n", k, m.boundary.lastT(), m.boundary.lastRate(), m.boundary.lastConverged() ? " settled" : "");
        }
        Snap end = snapshot(m, d, BOUNDARY_DIR.resolve(String.format("display-%02d-end.bin.gz", k)));
        double[] rho = new double[d.rho().length];
        for (int i = 0; i < rho.length; i++) rho[i] = d.rho()[i];
        return new LongResult(d.kind(), port1, d1, rho, early, end);
    }

    /** F3 at the LAMINART boundary scored at the checkpoint and at the cap from one run per display. */
    void f3Long(int articulationSeeds, float checkpoint) {
        List<Display> displays = f3Displays(articulationSeeds);
        List<LongResult> rs = parallel(displays.size(), k -> {
            LongResult r = f3Long(displays.get(k), k, checkpoint);
            System.out.printf("  display %d (%s) done: t %.1f settled %b rate %.3g%n", k, r.kind(), r.end().t(), r.end().settled(), r.end().rate());
            return r;
        });
        line("");
        line("F3 rerun: " + rs.size() + " displays, 200 x 200, LAMINART core5-cg4, input gain " + inGain + ", output gain " + outGain + ", checkpoint t " + checkpoint + ", cap t " + capT);
        int np = 0, pa1 = 0, pa2 = 0, o1 = 0, o2 = 0, oD = 0, pD = 0, settled1 = 0, settled2 = 0;
        for (int k = 0; k < rs.size(); k++) {
            LongResult r = rs.get(k);
            boolean ka = orderKept(r.port1(), r.early().lightness()), kb = orderKept(r.port1(), r.end().lightness()), kd = orderKept(r.port1(), r.d1());
            if (ka) o1++;
            if (kb) o2++;
            if (kd) oD++;
            if (r.early().settled()) settled1++;
            if (r.end().settled()) settled2++;
            for (int i = 0; i < r.port1().length; i++) {
                np++;
                if (Math.abs(r.early().lightness()[i] - r.port1()[i]) <= F3A_BAR) pa1++;
                if (Math.abs(r.end().lightness()[i] - r.port1()[i]) <= F3A_BAR) pa2++;
                if (Math.abs(r.d1()[i] - r.port1()[i]) <= F3A_BAR) pD++;
            }
            line(String.format("  display %d (%s): at t %.1f %s (rate %.3g), at t %.1f %s (rate %.3g); order D1 %b, early %b, end %b", k, r.kind(), r.early().t(),
                               r.early().settled() ? "settled" : "UNSETTLED", r.early().rate(), r.end().t(), r.end().settled() ? "settled" : "UNSETTLED", r.end().rate(), kd, ka, kb));
            line("      port 1 " + fmt3(r.port1()));
            line("      D1     " + fmt3(r.d1()));
            line("      t " + (int) checkpoint + " " + fmt3(r.early().lightness()));
            line("      end    " + fmt3(r.end().lightness()));
            line("      patch luminance ratio rho " + fmt3(r.rho()));
            line("      weakest crossing link per patch at the end, sides left/right/top/bottom (boundary sum; at t " + (int) checkpoint + " in brackets):");
            for (int i = 0; i < r.port1().length; i++) {
                double[][] e = r.end().sides()[i], c = r.early().sides()[i];
                line(String.format("        patch %d: %.2f %.2f %.2f %.2f  [%.2f %.2f %.2f %.2f]  at %.0f %.0f %.0f %.0f", i, e[0][0], e[0][1], e[0][2], e[0][3], c[0][0], c[0][1], c[0][2], c[0][3],
                                   e[1][0], e[1][1], e[1][2], e[1][3]));
            }
        }
        int nd = rs.size();
        line(String.format("  settled at the checkpoint on %d of %d, at the cap on %d of %d", settled1, nd, settled2, nd));
        line("  F3a D1 (reference): " + wilsonText(pD, np) + " -> " + verdict(pD, np));
        line("  F3a cap " + (int) checkpoint + ": " + wilsonText(pa1, np) + " -> " + verdict(pa1, np));
        line("  F3a cap " + (int) capT + ": " + wilsonText(pa2, np) + " -> " + verdict(pa2, np));
        line("  F3b D1 (reference): " + wilsonText(oD, nd) + " -> " + verdict(oD, nd));
        line("  F3b cap " + (int) checkpoint + ": " + wilsonText(o1, nd) + " -> " + verdict(o1, nd));
        line("  F3b cap " + (int) capT + ": " + wilsonText(o2, nd) + " -> " + verdict(o2, nd));
    }

    private static String fmt3(double[] a) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < a.length; i++) sb.append(i == 0 ? "" : " ").append(String.format("%.3f", a[i]));
        return sb.append("]").toString();
    }

    record Verdict(F12 f12, F3Verdict f3, List<String> report) {}

    static long[] squareSeeds(int squares) { return SeedStreams.consecutive(FIRST_SQUARE_SEED, squares); }

    static Verdict run(String mode, float inGain, float outGain, int squares, int articulationSeeds, int threads) {
        var h = new FillingInLaminartCapability(inGain, outGain, threads, Float.parseFloat(System.getProperty("fillingin.cap", String.valueOf(CAP_T))));
        h.line("filling-in with the LAMINART boundary, lamina-y7q: mode " + mode + ", mu " + PRINTED.mu() + " nu " + PRINTED.nu() + ", setting " + SPEC);
        h.line("Wilson intervals treat patches and displays of one kind as independent; they are narrower than the sampling warrants.");
        F12 a = null;
        F3Verdict b = null;
        if (mode.equals("diag")) {
            a = h.f1f2(F1_MISSES, false);
        } else {
            long[] seeds = squareSeeds(squares);
            if (!mode.equals("score3") && !mode.equals("score3long")) a = h.f1f2(seeds, true);
            if (mode.equals("score3long")) h.f3Long(articulationSeeds, Float.parseFloat(System.getProperty("fillingin.checkpoint", String.valueOf(LONG_CHECKPOINT))));
            else if (!mode.equals("score12")) b = h.f3(articulationSeeds);
        }
        h.pool.shutdown();
        return new Verdict(a, b, h.report());
    }

    public static void main(String[] args) throws Exception {
        String mode = args[0];
        float in = Float.parseFloat(args[1]), out = Float.parseFloat(args[2]);
        int threads = Integer.parseInt(args[3]);
        var v = run(mode, in, out, Integer.getInteger("fillingin.squares", 24), Integer.getInteger("fillingin.seeds", 12), threads);
        if (args.length > 4) {
            java.nio.file.Path p = java.nio.file.Path.of(args[4]);
            java.nio.file.Files.createDirectories(p.toAbsolutePath().getParent());
            java.nio.file.Files.write(p, v.report());
        }
        System.exit(0);
    }
}
