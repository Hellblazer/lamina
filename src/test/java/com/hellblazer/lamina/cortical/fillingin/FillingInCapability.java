// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import com.hellblazer.lamina.cortical.fillingin.FillingInStimuli.Display;
import com.hellblazer.lamina.cortical.fillingin.FillingInStimuli.Rect;
import com.hellblazer.lamina.cortical.lightness.LightnessFrontEnd;
import com.hellblazer.lamina.cortical.lightness.LightnessParams;
import com.hellblazer.lamina.stats.SeedStreams;
import com.hellblazer.lamina.stats.TestStats;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.function.IntFunction;
import java.util.stream.IntStream;

/**
 * The capability harness of lamina-y7q: F1 to F3, declared before the first run (the declarations here and in
 * docs/fillingin/README.md are the same text) and scored once.
 *
 * <p><b>Declarations.</b> The boundary is the interim one, {@link LightnessBoundary} on the front end's S; the filling-in
 * input is the front end's pooled M (A18); mu and nu are the printed 1000 and 10000. The contrast kept by the fill of
 * a square is {@code C = (mean F inside - mean F outside) / (mean M inside - mean M outside)}, the means over the
 * square and over everything else; the balance of eq 4 gives C = 1 for a wall that does not conduct.
 *
 * <ul>
 * <li><b>F1, filling-in stays inside a closed boundary.</b> 24 displays of {@link FillingInStimuli#square} (96 x 96).
 * A display passes iff C >= 0.95. F1 holds iff the lower end of the 95% Wilson interval of the pass proportion is at
 * least 0.70 (24 of 24, 22 of 24 or better).</li>
 * <li><b>F2, filling-in leaks through a gap.</b> The same 24 displays with a gap of g = 3 pixels opened in the left
 * side of the wall (g links fully open: g + 1 consecutive boundary points set to zero). A display passes iff
 * C(g = 3) <= 0.90, a loss of contrast of at least 10%, more than ten times the closed wall's 0.8%. F2 holds iff the
 * Wilson lower bound is at least 0.70. Reported: C at g = 0, 1, 3, 6, and whether C falls with g on each display.
 * (A first bar of 0.5 was dropped before any display was scored: a probe of the stage on a synthetic square, X = 1
 * inside and 0 outside, gave C(g = 3) of 0.56, 0.74 and 0.82 for squares of side 24, 36 and 48, because the cells'
 * own decay limits how much a gap passes. The probe set the size of the effect, not a threshold on any display.)</li>
 * <li><b>F3, the filled-in surface lightness matches port 1's anchored lightness.</b> 17 displays at 200 x 200: the
 * 10-patch articulation display at 12 seeds, the staircase, Fig 7, and three simultaneous-contrast displays (138
 * patches). The lightness of a patch is the mean over its central half, in units of white; the filled-in lightness is
 * the BHLAW shortcut on F (A27-A31), port 1's is {@code LightnessFrontEnd.lightness()}. <b>F3a</b> a patch passes iff
 * the two differ by at most 0.10 of white; holds iff the Wilson lower bound over patches is at least 0.70.
 * <b>F3b</b> a display passes iff every pair of patches that port 1 separates by more than 0.05 of white keeps its
 * order in the filled-in lightness; holds iff the Wilson lower bound over displays is at least 0.70 (17 of 17,
 * 15 of 17 gives 0.66, so 16 of 17 or better).</li>
 * </ul>
 *
 * <p>Ablation (declared to fail): the same stage with nu = 0 (no gate) must fail F1. Its F3a is reported.
 * Patches within a display and displays of one kind are not independent; the Wilson intervals treat them as if
 * they were, which makes them narrower than they should be, and the report says so.
 */
final class FillingInCapability {

    static final float HC_TOL = 1e-4f;

    /** Horizontal-cell solves of a run, and how many did not reach {@link #HC_TOL} at the state they returned (a solve that does not is counted, not hidden). */
    static final java.util.concurrent.atomic.AtomicInteger HC_SOLVES = new java.util.concurrent.atomic.AtomicInteger(),
            HC_UNSETTLED = new java.util.concurrent.atomic.AtomicInteger();

    private static void census(int steps, com.hellblazer.lamina.cortical.lightness.LightnessFrontEnd fe) {
        HC_SOLVES.incrementAndGet();
        if (steps <= 0) HC_UNSETTLED.incrementAndGet();
    }
    static final LightnessParams LP = LightnessParams.paper();
    static final FillingInParams PRINTED = FillingInParams.printed();
    static final float F1_BAR = 0.95f, F2_BAR = 0.90f, F3A_BAR = 0.10f, F3B_SEPARATION = 0.05f, WILSON_BAR = 0.70f;
    static final long FIRST_SQUARE_SEED = 5000L;
    static final int GAP = 3;
    static final int[] GAPS = {0, 1, 3, 6};

    /** Per-thread models: a front end and the stages for one display size. */
    static final class Models {
        final LightnessFrontEnd fe;
        final SurfaceLightness gated, ungated;

        Models(int n) {
            fe = new LightnessFrontEnd(LP, n, n);
            gated = SurfaceLightness.lightnessContrast(LP, PRINTED, n, n); // D1: the first scored run's boundary, named since LAMINART became the default
            ungated = SurfaceLightness.lightnessContrast(LP, PRINTED.ungated(), n, n);
        }
    }

    private final ThreadLocal<Models> small = ThreadLocal.withInitial(() -> new Models(FillingInStimuli.SMALL));
    private final ThreadLocal<Models> large = ThreadLocal.withInitial(() -> new Models(FillingInStimuli.N));
    private final ForkJoinPool pool;
    private final List<String> report = new ArrayList<>();

    FillingInCapability(int threads) { this.pool = new ForkJoinPool(threads); }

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

    // ---- statistics ----

    /** The 95% Wilson interval of k successes in n: {lower, upper}. */
    static double[] wilson(int k, int n) {
        var interval = TestStats.wilsonWithScaledZSquared(k, n, 1.96);
        return new double[] {interval.lo(), interval.hi()};
    }

    private static final double[] T95 = {0, 12.706, 4.303, 3.182, 2.776, 2.571, 2.447, 2.365, 2.306, 2.262, 2.228, 2.201,
        2.179, 2.160, 2.145, 2.131, 2.120, 2.110, 2.101, 2.093, 2.086, 2.080, 2.074, 2.069, 2.064, 2.060, 2.056, 2.052,
        2.048, 2.045, 2.042};

    /** {mean, lower, upper} of a two-sided 95% Student t interval (1.96 beyond 31 values). */
    static double[] tInterval(double[] x) {
        int n = x.length;
        double m = 0;
        for (double v : x) m += v;
        m /= n;
        double ss = 0;
        for (double v : x) ss += (v - m) * (v - m);
        double sd = n > 1 ? Math.sqrt(ss / (n - 1)) : 0;
        double t = n < 2 ? Double.POSITIVE_INFINITY : (n - 1 < T95.length ? T95[n - 1] : 1.96);
        double half = t * sd / Math.sqrt(n);
        return new double[] {m, m - half, m + half};
    }

    static String wilsonText(int k, int n) {
        double[] w = wilson(k, n);
        return String.format("%d/%d, Wilson 95%% [%.3f, %.3f]", k, n, w[0], w[1]);
    }

    // ---- F1, F2 ----

    /** One square display: C at each gap width with the printed gate, and with no gate. */
    record SquareResult(long seed, double[] contrastByGap, double ungated, double wallClosure, double inside, double outside, int iterations) {}

    /** The contrast kept by F against M: (mean F in - mean F out) / (mean M in - mean M out). */
    static double contrast(float[] f, float[] m, Rect sq, int n) {
        double fi = 0, fo = 0, mi = 0, mo = 0;
        int ni = 0, no = 0;
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                if (sq.contains(r, c)) {
                    fi += f[r * n + c];
                    mi += m[r * n + c];
                    ni++;
                } else {
                    fo += f[r * n + c];
                    mo += m[r * n + c];
                    no++;
                }
            }
        }
        double dm = mi / ni - mo / no;
        return Math.abs(dm) < 1e-9 ? Double.NaN : (fi / ni - fo / no) / dm;
    }

    /** Open g links of the left wall: set g + 1 consecutive boundary points on the corner column left of the square to zero. */
    static void openGap(float[] y, Rect sq, int n, int g) {
        if (g == 0) return;
        int bc = n - 1, b = sq.c0() - 1;
        int mid = (sq.r0() + sq.r1()) / 2 - g / 2; // the first open link is the one from row mid to mid + 1 across the wall
        for (int a = mid - 1; a <= mid + g - 1; a++) y[a * bc + b] = 0f;
    }

    /** The smallest boundary sum over the links that cross the wall, which is the closure: both gating points on at least ~1 means every link is shut. */
    static double wallClosure(float[] y, Rect sq, int n) {
        int bc = n - 1;
        double least = Double.MAX_VALUE;
        for (int i = sq.r0(); i < sq.r1(); i++) { // links across the left and right sides
            least = Math.min(least, y[(i - 1) * bc + sq.c0() - 1] + y[i * bc + sq.c0() - 1]);
            least = Math.min(least, y[(i - 1) * bc + sq.c1() - 1] + y[i * bc + sq.c1() - 1]);
        }
        for (int j = sq.c0(); j < sq.c1(); j++) { // links across the top and bottom
            least = Math.min(least, y[(sq.r0() - 1) * bc + j - 1] + y[(sq.r0() - 1) * bc + j]);
            least = Math.min(least, y[(sq.r1() - 1) * bc + j - 1] + y[(sq.r1() - 1) * bc + j]);
        }
        return least;
    }

    SquareResult square(long seed) {
        Models m = small.get();
        int n = FillingInStimuli.SMALL;
        Display d = FillingInStimuli.square(seed);
        Rect sq = d.regions()[0];
        census(m.fe.process(d.image(), HC_TOL), m.fe);
        float[] pooled = m.fe.pooled();
        m.gated.computeBoundary(m.fe.retinal());
        float[] closed = m.gated.boundary().clone();
        double[] byGap = new double[GAPS.length];
        int it = 0;
        for (int k = 0; k < GAPS.length; k++) {
            System.arraycopy(closed, 0, m.gated.boundary(), 0, closed.length);
            openGap(m.gated.boundary(), sq, n, GAPS[k]);
            it = m.gated.fill(pooled);
            byGap[k] = contrast(m.gated.filled(), pooled, sq, n);
        }
        m.ungated.computeBoundary(m.fe.retinal());
        m.ungated.fill(pooled);
        double un = contrast(m.ungated.filled(), pooled, sq, n);
        return new SquareResult(seed, byGap, un, wallClosure(closed, sq, n), d.rho()[0], 1.0, it);
    }

    record F12(boolean f1, boolean f2, int f1Pass, int f2Pass, int n, int ablationPass, int monotone) {}

    static long[] squareSeeds(long seed0, int samples) { return SeedStreams.consecutive(seed0, samples); }

    F12 f1f2(int samples, long seed0) {
        long[] seeds = squareSeeds(seed0, samples);
        List<SquareResult> rs = parallel(samples, k -> square(seeds[k]));
        int f1 = 0, f2 = 0, ab = 0, mono = 0, shut = 0;
        double[][] byGap = new double[GAPS.length][rs.size()];
        for (int k = 0; k < rs.size(); k++) {
            SquareResult r = rs.get(k);
            if (r.contrastByGap()[0] >= F1_BAR) f1++;
            if (r.contrastByGap()[2] <= F2_BAR) f2++;
            if (r.ungated() >= F1_BAR) ab++;
            boolean down = true;
            for (int g = 1; g < GAPS.length; g++) down &= r.contrastByGap()[g] <= r.contrastByGap()[g - 1] + 1e-6;
            if (down) mono++;
            if (r.wallClosure() > 1.0) shut++;
            for (int g = 0; g < GAPS.length; g++) byGap[g][k] = r.contrastByGap()[g];
        }
        int n = rs.size();
        line("");
        line("F1/F2: " + n + " square displays, 96 x 96, seeds " + seed0 + ".." + (seed0 + n - 1));
        for (int g = 0; g < GAPS.length; g++) {
            double[] t = tInterval(byGap[g]);
            line(String.format("  contrast kept C, gap %d: mean %.4f [%.4f, %.4f], min %.4f, max %.4f", GAPS[g], t[0], t[1], t[2],
                               java.util.Arrays.stream(byGap[g]).min().orElse(0), java.util.Arrays.stream(byGap[g]).max().orElse(0)));
        }
        double[] un = rs.stream().mapToDouble(SquareResult::ungated).toArray();
        double[] tu = tInterval(un);
        line(String.format("  contrast kept with no gate (nu = 0): mean %.4f [%.4f, %.4f]", tu[0], tu[1], tu[2]));
        line("  wall closure: the weakest crossing link has boundary sum above 1 on " + shut + " of " + n + " displays");
        line("  C falls with the gap (g = 0 to 1 to 3 to 6) on " + mono + " of " + n + " displays");
        line("  F1 (C >= " + F1_BAR + " at g = 0): " + wilsonText(f1, n) + " -> " + (wilson(f1, n)[0] >= WILSON_BAR ? "holds" : "fails"));
        line("  F2 (C <= " + F2_BAR + " at g = " + GAP + "): " + wilsonText(f2, n) + " -> " + (wilson(f2, n)[0] >= WILSON_BAR ? "holds" : "fails"));
        line("  ablation, no gate, F1: " + wilsonText(ab, n) + " -> " + (wilson(ab, n)[0] >= WILSON_BAR ? "holds (the ablation did not fail)" : "fails, as declared"));
        return new F12(wilson(f1, n)[0] >= WILSON_BAR, wilson(f2, n)[0] >= WILSON_BAR, f1, f2, n, ab, mono);
    }

    // ---- F3 ----

    /** Per patch: port 1's lightness, the filled-in lightness and the ungated one, each in units of white. */
    record F3Result(String kind, double[] port1, double[] filled, double[] ungated, int iterations) {}

    static List<Display> f3Displays(int articulationSeeds) {
        List<Display> d = new ArrayList<>();
        for (int s = 1; s <= articulationSeeds; s++) d.add(FillingInStimuli.articulation10(s));
        d.add(FillingInStimuli.staircase10());
        d.add(FillingInStimuli.fig7());
        d.add(FillingInStimuli.simultaneous(0.3f, 0.05f, 0.8f, 40));
        d.add(FillingInStimuli.simultaneous(0.2f, 0.03f, 0.6f, 30));
        d.add(FillingInStimuli.simultaneous(0.45f, 0.1f, 1.0f, 50));
        return d;
    }

    private static double[] patches(float[] lightness, Display d, float white) {
        double[] out = new double[d.regions().length];
        for (int i = 0; i < out.length; i++) out[i] = d.regions()[i].interior().mean(lightness, FillingInStimuli.N) / white;
        return out;
    }

    F3Result f3(Display d) {
        Models m = large.get();
        census(m.fe.process(d.image(), HC_TOL), m.fe);
        float white = LP.white();
        int it = m.gated.process(m.fe);
        m.ungated.process(m.fe);
        return new F3Result(d.kind(), patches(m.fe.lightness(), d, white), patches(m.gated.lightness(), d, white),
                            patches(m.ungated.lightness(), d, white), it);
    }

    /** Pairs port 1 separates by more than the bar must keep their order. */
    static boolean orderKept(double[] a, double[] b) {
        for (int i = 0; i < a.length; i++) {
            for (int j = i + 1; j < a.length; j++) {
                if (Math.abs(a[i] - a[j]) > F3B_SEPARATION && (a[i] < a[j]) != (b[i] < b[j])) return false;
            }
        }
        return true;
    }

    record F3Verdict(boolean f3a, boolean f3b, int patchPass, int patches, int orderPass, int displays, int ungatedPatchPass) {}

    F3Verdict f3(int articulationSeeds) {
        List<Display> displays = f3Displays(articulationSeeds);
        List<F3Result> rs = parallel(displays.size(), k -> f3(displays.get(k)));
        int pp = 0, np = 0, op = 0, up = 0, uo = 0;
        List<Double> diffs = new ArrayList<>();
        java.util.Map<String, List<Double>> byKind = new java.util.TreeMap<>();
        for (F3Result r : rs) {
            for (int i = 0; i < r.port1().length; i++) {
                double dl = Math.abs(r.filled()[i] - r.port1()[i]);
                diffs.add(dl);
                byKind.computeIfAbsent(r.kind(), k -> new ArrayList<>()).add(dl);
                if (dl <= F3A_BAR) pp++;
                if (Math.abs(r.ungated()[i] - r.port1()[i]) <= F3A_BAR) up++;
                np++;
            }
            if (orderKept(r.port1(), r.filled())) op++;
            if (orderKept(r.port1(), r.ungated())) uo++;
        }
        int nd = rs.size();
        line("");
        line("F3: " + nd + " displays, 200 x 200, " + np + " patches");
        double[] t = tInterval(diffs.stream().mapToDouble(Double::doubleValue).toArray());
        line(String.format("  |filled - port 1| in white: mean %.4f [%.4f, %.4f], max %.4f", t[0], t[1], t[2], diffs.stream().mapToDouble(Double::doubleValue).max().orElse(0)));
        for (var e : byKind.entrySet()) {
            double[] tk = tInterval(e.getValue().stream().mapToDouble(Double::doubleValue).toArray());
            line(String.format("    %-15s %3d patches: mean %.4f, max %.4f", e.getKey(), e.getValue().size(), tk[0],
                               e.getValue().stream().mapToDouble(Double::doubleValue).max().orElse(0)));
        }
        line("  F3a (|difference| <= " + F3A_BAR + " of white): " + wilsonText(pp, np) + " -> " + (wilson(pp, np)[0] >= WILSON_BAR ? "holds" : "fails"));
        line("  F3b (order of pairs separated by more than " + F3B_SEPARATION + " kept): " + wilsonText(op, nd) + " -> " + (wilson(op, nd)[0] >= WILSON_BAR ? "holds" : "fails"));
        line("  ablation, no gate: F3a " + wilsonText(up, np) + ", F3b " + wilsonText(uo, nd));
        for (int k = 0; k < nd; k++) {
            F3Result r = rs.get(k);
            if (!orderKept(r.port1(), r.filled()) || java.util.stream.IntStream.range(0, r.port1().length).anyMatch(i -> Math.abs(r.filled()[i] - r.port1()[i]) > F3A_BAR)) {
                line("  display " + k + " (" + r.kind() + ") port 1 " + fmt(r.port1()) + " filled " + fmt(r.filled()));
            }
        }
        return new F3Verdict(wilson(pp, np)[0] >= WILSON_BAR, wilson(op, nd)[0] >= WILSON_BAR, pp, np, op, nd, up);
    }

    private static String fmt(double[] a) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < a.length; i++) sb.append(i == 0 ? "" : " ").append(String.format("%.3f", a[i]));
        return sb.append("]").toString();
    }

    record Verdict(F12 f12, F3Verdict f3, List<String> report) {}

    static Verdict run(int squares, int articulationSeeds, int threads) {
        var h = new FillingInCapability(threads);
        HC_SOLVES.set(0);
        HC_UNSETTLED.set(0);
        h.line("filling-in capability, lamina-y7q: " + squares + " square displays, " + articulationSeeds + " articulation seeds, mu "
               + PRINTED.mu() + " nu " + PRINTED.nu());
        h.line("Wilson intervals treat patches and displays of one kind as independent; they are narrower than the sampling warrants.");
        F12 a = h.f1f2(squares, FIRST_SQUARE_SEED);
        F3Verdict b = h.f3(articulationSeeds);
        h.pool.shutdown();
        h.line("");
        h.line("horizontal-cell solves: " + HC_SOLVES.get() + ", of which " + HC_UNSETTLED.get() + " did not reach the tolerance " + HC_TOL);
        return new Verdict(a, b, h.report());
    }
}
