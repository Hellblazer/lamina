// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.lightness.LightnessStimuli.Display;
import com.hellblazer.lamina.cortical.lightness.LightnessStimuli.Rect;
import com.hellblazer.lamina.stats.SeedStreams;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ForkJoinPool;
import java.util.function.Supplier;
import java.util.stream.IntStream;

/**
 * The capability harness of lamina-8cv: L1 to L4, declared before any run, scored over sampled displays with 95%
 * confidence intervals, and each measure run against an ablated model that must fail it.
 *
 * <p><b>Declarations</b> (fixed before the harness was first run; the bead states the four capabilities, this class
 * states how each is scored). All displays are 200 x 200, the paper's grid. The model is deterministic; the sampling
 * is over displays (reflectance patterns, layouts, gray ladders).
 *
 * <ul>
 * <li><b>L1 illumination invariance.</b> Random Mondrian reflectance maps (12 overlapping rectangles, rho log-uniform
 * in [0.05, 0.9]) under uniform illumination k = 0.1, 0.2, 0.5, 1, 2, 5, 10. For each map and each k, the relative L2
 * error of an output map against the same map at k = 1. Per map the worst k. Holds iff the upper 95% bound over maps
 * of that worst error is below 5% for the contrast channels (X small and X medium stacked) and for the anchored
 * lightness A. The pooled M is reported.</li>
 * <li><b>L2 gradient discounting.</b> A uniform surface rho in [0.1, 0.8] (log-uniform) under E = 1 + g i / (N - 1),
 * g in [0.8, 2.0], against a real reflectance edge with the same luminance step (rho below, rho (1 + g) above, E = 1).
 * The response R of a channel is its max minus its min over rows and columns 20 to 180. Holds iff R(gradient) /
 * R(edge) has an upper 95% bound below 0.1 for each contrast channel. Reported, with the paper's own numbers: the
 * same ratio for M and A, and Fig 7 as printed (B2, B3): the lightness ratio of the two patches, left over right,
 * which the paper gives as 0.94 against the input's 0.67; scored as 0.85 to 1.0 (discounted, with the printed
 * residual bias that the right patch looks a bit lighter).</li>
 * <li><b>L3 anchoring</b>, scored on the paper's printed claims in pairs (what must happen, what must not).
 * The lightness of a patch is the mean of A over the central half of the patch, in units of white (varpi).
 * <i>BHLAW</i>: in the 10-patch Mondrian the lightest patch is the lightest region and reads 0.8 to 1.2 of white.
 * <i>Articulation</i> (section 3.4): the darkest patch's lightness falls as patches are added, 2 to 5 to 10, at a fixed cell of 80 x 32 pixels;
 * must not: the lightest patch leaves 0.8 to 1.2 of white. <i>Configuration</i>: the darkest patch is darker in the ten
 * strips in random order than in the 10-strip staircase (the same strips, the same widths, only the arrangement differs;
 * the first version compared 16-pixel strips with 32 x 80 cells and so confounded arrangement with patch size). <i>Insulation</i>: a white frame darkens the darkest patch of a
 * 5-strip staircase; must not: a black frame changes it by more than 10%. <i>Area effect</i> (Figs 4, 12, with the
 * area-rule blur): in a two-field ganzfeld the lower field's lightness rises with its area fraction, f = 0.1 to 0.9,
 * and is at least 0.9 of white at f = 0.9, where the highest field is above white; must not: at f = 0.1 the highest
 * field is anything but within 10% of white. Each effect holds iff the lower 95% bound of its sampled difference is
 * above zero.</li>
 * <li><b>L4 simultaneous contrast</b> (section 3.3, Fig 8). Two patches of equal luminance (0.15 to 0.45), one on a
 * dark surround (0.03 to 0.1), one on a light one (0.6 to 1.0), side by side, 30 to 50 pixels. Holds iff the patch
 * on dark reads lighter and the lower 95% bound of the difference, in units of white, is above 0.005; must not: the
 * same patches on equal surrounds differ by more than 0.002 of white.</li>
 * </ul>
 *
 * <p>Ablations (each declared to fail the measure it is run against; one declaration was refuted, see
 * docs/lightness/README.md): <i>noRetina</i> skips the photoreceptor and
 * horizontal-cell stages (L1); <i>noSurround</i> sets the contrast channels' surround to zero (L2); <i>noAnchoring</i>
 * reads M for A (L3 BHLAW); <i>luminanceOnly</i> pools only the large scale (L3 articulation and configuration);
 * <i>flat</i> is luminance only with no horizontal-cell feedback (L4).
 */
final class LightnessCapability {

    /** One model run's outputs, copied. */
    record Out(float[] retinal, float[] xs, float[] xm, float[] pooled, float[] lightness, float psiPrime) {}

    interface Model {
        Out run(float[] image);
    }

    /** A model per worker thread, released when the measure that uses the pool is done (each model holds about 100 MB). */
    static final class Pool {
        private final java.util.concurrent.ConcurrentHashMap<Thread, Model> models = new java.util.concurrent.ConcurrentHashMap<>();
        private final Supplier<Model> factory;
        final String name;

        Pool(String name, Supplier<Model> factory) {
            this.name = name;
            this.factory = factory;
        }

        Out run(float[] image) { return models.computeIfAbsent(Thread.currentThread(), t -> factory.get()).run(image); }

        void release() { models.clear(); }
    }

    static final float HC_TOL = 1e-4f;

    /**
     * The census of the horizontal-cell solves of a run: how many reached {@link #HC_TOL} at the state they returned, and the largest
     * right side of A6 among all of them. A solve that does not reach it is counted, not hidden: the first solver declared convergence at
     * residuals of 1e-2 to 0.2 and no measure said so.
     */
    static final java.util.concurrent.atomic.AtomicInteger HC_SOLVES = new java.util.concurrent.atomic.AtomicInteger(),
            HC_UNSETTLED = new java.util.concurrent.atomic.AtomicInteger();
    static final java.util.concurrent.atomic.AtomicLong HC_WORST_BITS = new java.util.concurrent.atomic.AtomicLong();

    private static void census(LightnessFrontEnd fe, int steps) {
        HC_SOLVES.incrementAndGet();
        if (steps <= 0) HC_UNSETTLED.incrementAndGet();
        long bits = Float.floatToIntBits(fe.horizontal().lastResidual()); // non-negative floats order as their bits
        HC_WORST_BITS.accumulateAndGet(bits, Math::max);
    }

    static float hcWorstResidual() { return Float.intBitsToFloat((int) HC_WORST_BITS.get()); }

    static Model full(LightnessParams p) {
        var fe = new LightnessFrontEnd(p, LightnessStimuli.N, LightnessStimuli.N);
        return image -> {
            census(fe, fe.process(image, HC_TOL));
            return copy(fe);
        };
    }

    static Model noRetina(LightnessParams p) {
        var fe = new LightnessFrontEnd(p, LightnessStimuli.N, LightnessStimuli.N);
        return image -> {
            fe.processFromRetinal(image);
            return copy(fe);
        };
    }

    /** The contrast channels with no surround: X = (B C - D 0) / (A + C + 0), C = W_E S (A16 with E = 0). */
    static Model noSurround(LightnessParams p) {
        var fe = new LightnessFrontEnd(p, LightnessStimuli.N, LightnessStimuli.N);
        return image -> {
            census(fe, fe.process(image, HC_TOL));
            Out o = copy(fe);
            for (int i = 0; i < o.xs().length; i++) {
                float x = Kernels.shuntEquilibrium(p.a(), p.b(), p.d(), 1f, p.wE() * o.retinal()[i], 0f);
                o.xs()[i] = x;
                o.xm()[i] = x;
            }
            return o;
        };
    }

    /** M read as the lightness. */
    static Model noAnchoring(LightnessParams p) {
        var fe = new LightnessFrontEnd(p, LightnessStimuli.N, LightnessStimuli.N);
        return image -> {
            census(fe, fe.process(image, HC_TOL));
            Out o = copy(fe);
            return new Out(o.retinal(), o.xs(), o.xm(), o.pooled(), o.pooled().clone(), o.psiPrime());
        };
    }

    private static Out copy(LightnessFrontEnd fe) {
        return new Out(fe.retinal().clone(), fe.contrastSmall().clone(), fe.contrastMedium().clone(), fe.pooled().clone(),
                       fe.lightness().clone(), fe.anchoring().psiPrime());
    }

    static final LightnessParams PAPER = LightnessParams.paper();
    static final LightnessParams AREA = PAPER.areaRule();

    // ---- plumbing ----

    private final ForkJoinPool pool;
    private final List<String> report = new ArrayList<>();

    LightnessCapability(int threads) { this.pool = new ForkJoinPool(threads); }

    private <T> List<T> parallel(int n, java.util.function.IntFunction<T> f) {
        try {
            return pool.submit(() -> IntStream.range(0, n).parallel().mapToObj(f).toList()).get();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    void line(String s) {
        report.add(s);
        System.out.println(s);
    }

    List<String> report() { return report; }

    static double norm(float[] a) {
        double s = 0;
        for (float v : a) s += (double) v * v;
        return Math.sqrt(s);
    }

    static double relativeError(float[] a, float[] ref) {
        double s = 0;
        for (int i = 0; i < a.length; i++) s += (double) (a[i] - ref[i]) * (a[i] - ref[i]);
        return Math.sqrt(s) / norm(ref);
    }

    static double relativeError(float[] a1, float[] a2, float[] r1, float[] r2) {
        double s = 0;
        for (int i = 0; i < a1.length; i++) {
            s += (double) (a1[i] - r1[i]) * (a1[i] - r1[i]) + (double) (a2[i] - r2[i]) * (a2[i] - r2[i]);
        }
        double d = norm(r1) * norm(r1) + norm(r2) * norm(r2);
        return Math.sqrt(s / d);
    }

    // ---- L1 ----

    record L1(LightnessStats contrast, LightnessStats pooled, LightnessStats lightness, double[] contrastByK, double[] lightnessByK,
              boolean holds) {}

    static final float[] SCALES = {0.1f, 0.2f, 0.5f, 1f, 2f, 5f, 10f};

    L1 l1(Pool model, int patterns, long seed0) {
        List<double[]> rows = parallel(patterns, p -> {
            float[] rho = LightnessStimuli.mondrianReflectance(SeedStreams.consecutiveSeed(seed0, p));
            Out[] outs = new Out[SCALES.length];
            for (int k = 0; k < SCALES.length; k++) outs[k] = model.run(LightnessStimuli.scaled(rho, SCALES[k]));
            Out ref = outs[3];
            double[] r = new double[3 * SCALES.length];
            for (int k = 0; k < SCALES.length; k++) {
                r[k] = relativeError(outs[k].xs(), outs[k].xm(), ref.xs(), ref.xm());
                r[SCALES.length + k] = relativeError(outs[k].pooled(), ref.pooled());
                r[2 * SCALES.length + k] = relativeError(outs[k].lightness(), ref.lightness());
            }
            return r;
        });
        double[] wc = new double[patterns], wm = new double[patterns], wl = new double[patterns];
        double[] byKc = new double[SCALES.length], byKl = new double[SCALES.length];
        for (int p = 0; p < patterns; p++) {
            double[] r = rows.get(p);
            for (int k = 0; k < SCALES.length; k++) {
                wc[p] = Math.max(wc[p], r[k]);
                wm[p] = Math.max(wm[p], r[SCALES.length + k]);
                wl[p] = Math.max(wl[p], r[2 * SCALES.length + k]);
                byKc[k] += r[k] / patterns;
                byKl[k] += r[2 * SCALES.length + k] / patterns;
            }
        }
        var c = LightnessStats.of(wc);
        var m = LightnessStats.of(wm);
        var l = LightnessStats.of(wl);
        boolean holds = c.hi() < 0.05 && l.hi() < 0.05;
        line(String.format("L1 [%s] worst-k relative error over %d maps: contrast %s; pooled %s; lightness %s", model.name, patterns, c, m, l));
        StringBuilder sb = new StringBuilder("   mean error by k (contrast / lightness): ");
        for (int k = 0; k < SCALES.length; k++) sb.append(String.format("x%.1f %.4f/%.4f  ", SCALES[k], byKc[k], byKl[k]));
        line(sb.toString());
        line("   L1 " + (holds ? "HOLDS" : "FAILS") + " (upper 95% bound < 0.05 on contrast and lightness)");
        return new L1(c, m, l, byKc, byKl, holds);
    }

    // ---- L2 ----

    record L2(LightnessStats xs, LightnessStats xm, LightnessStats pooled, LightnessStats lightness, boolean holds) {}

    private static final Rect CENTRE = new Rect(20, 180, 20, 180);

    private static double response(float[] x) { return CENTRE.max(x) - CENTRE.min(x); }

    L2 l2(Pool model, int samples, long seed0) {
        List<double[]> rows = parallel(samples, s -> {
            Random rnd = new Random(SeedStreams.consecutiveSeed(seed0, s));
            float rho = LightnessStimuli.logUniform(rnd, 0.1f, 0.8f);
            float g = 0.8f + 1.2f * rnd.nextFloat();
            Out gr = model.run(LightnessStimuli.gradient(rho, g));
            Out ed = model.run(LightnessStimuli.edge(rho, g));
            return new double[] {response(gr.xs()) / response(ed.xs()), response(gr.xm()) / response(ed.xm()),
                                 response(gr.pooled()) / response(ed.pooled()), response(gr.lightness()) / response(ed.lightness())};
        });
        double[][] col = new double[4][samples];
        for (int s = 0; s < samples; s++) for (int k = 0; k < 4; k++) col[k][s] = rows.get(s)[k];
        var xs = LightnessStats.of(col[0]);
        var xm = LightnessStats.of(col[1]);
        var pm = LightnessStats.of(col[2]);
        var la = LightnessStats.of(col[3]);
        boolean holds = xs.hi() < 0.1 && xm.hi() < 0.1;
        line(String.format("L2 [%s] gradient response / edge response over %d surfaces: X small %s; X medium %s; pooled %s; lightness %s",
                           model.name, samples, xs, xm, pm, la));
        line("   L2 " + (holds ? "HOLDS" : "FAILS") + " (upper 95% bound < 0.1 on both contrast channels)");
        return new L2(xs, xm, pm, la, holds);
    }

    /** Fig 7 as printed: lightness of the left patch over the right, and the background slope in output over input. */
    record Fig7(double lightnessRatio, double inputRatio, double slopeRatio, boolean holds) {}

    Fig7 fig7(Pool model) {
        Display d = LightnessStimuli.fig7();
        Out o = model.run(d.image());
        float left = d.regions()[0].interior().mean(o.lightness()), right = d.regions()[1].interior().mean(o.lightness());
        float inLeft = d.regions()[0].interior().mean(d.image()), inRight = d.regions()[1].interior().mean(d.image());
        // background slope along the middle column strip (j in 5..25, away from the patches), rows 10 to 40 against input
        Rect strip = new Rect(10, 40, 5, 25), strip2 = new Rect(165, 195, 5, 25);
        double slopeOut = (strip2.mean(o.lightness()) - strip.mean(o.lightness())) / Math.max(strip.mean(o.lightness()), 1e-9);
        double slopeIn = (strip2.mean(d.image()) - strip.mean(d.image())) / strip.mean(d.image());
        double ratio = left / right;
        boolean holds = ratio >= 0.85 && ratio < 1.0;
        line(String.format("L2b [%s] Fig 7 as printed: patch lightness left/right %.3f (paper 0.94; input luminance %.3f, paper 0.67); "
                           + "background rise out/in %.3f (paper's slope ratio 0.07/0.1 = 0.70)", model.name, ratio, inLeft / inRight, slopeOut / slopeIn));
        line("   L2b " + (holds ? "HOLDS" : "FAILS") + " (0.85 <= ratio < 1.0)");
        return new Fig7(ratio, inLeft / inRight, slopeOut / slopeIn, holds);
    }

    // ---- L3 ----

    /** Lightness of a region in units of white. */
    static double inWhite(Out o, Rect region, LightnessParams p) { return region.interior().mean(o.lightness()) / p.white(); }

    record L3(LightnessStats bhlaw, LightnessStats articulation25, LightnessStats articulation510, LightnessStats configuration,
              LightnessStats insulationWhite, LightnessStats insulationBlack, double[] areaLow, double[] areaHigh, boolean[] holds,
              double psiInRange) {}

    L3 l3(Pool model, Pool areaModel, int samples, long seed0, double[] psiPrimeOut) {
        LightnessParams p = PAPER;
        // articulation, configuration, insulation, BHLAW: per sample
        List<double[]> rows = parallel(samples, s -> {
            long seed = SeedStreams.consecutiveSeed(seed0, s);
            double[] r = new double[12];
            Out[] art = new Out[3];
            int[] counts = {2, 5, 10};
            for (int k = 0; k < 3; k++) {
                Display d = LightnessStimuli.articulation(counts[k], seed);
                art[k] = model.run(d.image());
                r[k] = inWhite(art[k], d.regions()[d.indexOf(LightnessStimuli.BLACK)], p);
                r[3 + k] = inWhite(art[k], d.regions()[d.indexOf(LightnessStimuli.WHITE)], p);
                if (counts[k] == 10) r[9] = art[k].psiPrime();
            }
            Display stair = LightnessStimuli.staircase10();
            Out so = model.run(stair.image());
            r[6] = inWhite(so, stair.regions()[stair.indexOf(LightnessStimuli.BLACK)], p);
            Display strips = LightnessStimuli.shuffledStrips10(seed);
            r[11] = inWhite(model.run(strips.image()), strips.regions()[strips.indexOf(LightnessStimuli.BLACK)], p);
            Display none = LightnessStimuli.insulated(seed, 0f), white = LightnessStimuli.insulated(seed, LightnessStimuli.WHITE),
                    black = LightnessStimuli.insulated(seed, LightnessStimuli.BLACK);
            r[7] = inWhite(model.run(none.image()), none.regions()[0], p);
            r[8] = inWhite(model.run(white.image()), white.regions()[0], p);
            r[10] = inWhite(model.run(black.image()), black.regions()[0], p);
            return r;
        });
        double[][] c = new double[12][samples];
        for (int s = 0; s < samples; s++) for (int k = 0; k < 12; k++) c[k][s] = rows.get(s)[k];
        double[] a25 = new double[samples], a510 = new double[samples], conf = new double[samples], insW = new double[samples],
                insB = new double[samples], top = new double[samples * 3];
        double inRange = 0;
        for (int s = 0; s < samples; s++) {
            a25[s] = c[0][s] - c[1][s];
            a510[s] = c[1][s] - c[2][s];
            conf[s] = c[6][s] - c[11][s]; // staircase minus the same ten strips in random order
            insW[s] = c[7][s] - c[8][s];
            insB[s] = Math.abs(c[10][s] - c[7][s]) / c[7][s];
            for (int k = 0; k < 3; k++) top[3 * s + k] = c[3 + k][s];
            if (c[9][s] >= 0.13 && c[9][s] <= 0.65) inRange++;
        }
        // the lightest patch of the 10-patch Mondrian
        double[] bh = new double[samples];
        for (int s = 0; s < samples; s++) bh[s] = c[5][s];
        var sBh = LightnessStats.of(bh);
        var sTop = LightnessStats.of(top);
        var sA25 = LightnessStats.of(a25);
        var sA510 = LightnessStats.of(a510);
        var sConf = LightnessStats.of(conf);
        var sW = LightnessStats.of(insW);
        var sB = LightnessStats.of(insB);
        double[] topRange = {Double.MAX_VALUE, -Double.MAX_VALUE};
        for (double v : top) { topRange[0] = Math.min(topRange[0], v); topRange[1] = Math.max(topRange[1], v); }
        // area effect, area-rule parameters
        float[] fr = {0.1f, 0.3f, 0.5f, 0.7f, 0.9f};
        float[] ratios = {0.1f, 0.3f};
        double[] areaLow = new double[fr.length], areaHigh = new double[fr.length];
        List<double[]> ar = areaModel == null ? java.util.Collections.nCopies(ratios.length * fr.length, new double[] {0, 0}) : parallel(ratios.length * fr.length, i -> {
            Display d = LightnessStimuli.twoField(ratios[i / fr.length], fr[i % fr.length]);
            Out o = areaModel.run(d.image());
            return new double[] {inWhite(o, d.regions()[1], AREA), inWhite(o, d.regions()[0], AREA)};
        });
        boolean areaMonotone = true;
        for (int j = 0; j < fr.length; j++) {
            for (int i = 0; i < ratios.length; i++) {
                areaLow[j] += ar.get(i * fr.length + j)[0] / ratios.length;
                areaHigh[j] += ar.get(i * fr.length + j)[1] / ratios.length;
            }
        }
        for (int i = 0; i < ratios.length; i++) {
            for (int j = 1; j < fr.length; j++) areaMonotone &= ar.get(i * fr.length + j)[0] > ar.get(i * fr.length + j - 1)[0];
        }
        boolean areaEnd = true;
        for (int i = 0; i < ratios.length; i++) {
            areaEnd &= ar.get(i * fr.length + 4)[0] >= 0.9 && ar.get(i * fr.length + 4)[1] > 1.0
                       && Math.abs(ar.get(i * fr.length)[1] - 1.0) <= 0.1;
        }
        boolean hBhlaw = sBh.lo() >= 0.8 && sBh.hi() <= 1.2;
        boolean hArtRise = sA25.lo() > 0 && sA510.lo() > 0;
        boolean hArtTop = topRange[0] >= 0.8 && topRange[1] <= 1.2;
        boolean hConf = sConf.lo() > 0;
        boolean hInsWhite = sW.lo() > 0;
        boolean hInsBlack = sB.hi() < 0.1;
        boolean hAreaRise = areaModel != null && areaMonotone;
        boolean hAreaEnd = areaModel != null && areaEnd;
        line(String.format("L3 [%s] BHLAW: lightest patch of the 10-patch Mondrian reads %s of white (n=%d)", model.name, sBh, samples));
        line(String.format("   articulation: darkest patch, 2 minus 5 patches %s; 5 minus 10 patches %s; lightest patch over all %.3f..%.3f of white", sA25, sA510, topRange[0], topRange[1]));
        line(String.format("   configuration: staircase minus the same strips in random order, darkest patch %s", sConf));
        line(String.format("   insulation: no frame minus white frame %s; black frame relative change %s", sW, sB));
        if (areaModel == null) {
            line("   area effect: not run for this model");
        } else {
            StringBuilder sb = new StringBuilder("   area effect (mean over L2/L1 = 0.1, 0.3): f = 0.1 0.3 0.5 0.7 0.9; lower field in white: ");
            for (double v : areaLow) sb.append(String.format("%.3f ", v));
            sb.append("; highest field in white: ");
            for (double v : areaHigh) sb.append(String.format("%.3f ", v));
            line(sb.toString());
        }
        line(String.format("   psi' within the printed ODE's reachable range [0.13, 0.65] (A20) in %.0f%% of 10-patch displays; mean psi' %.3f",
                           100 * inRange / samples, java.util.Arrays.stream(c[9]).average().orElse(0)));
        line(String.format("   L3 BHLAW %s; articulation rise %s, top patch within 20%% of white %s; configuration %s; insulation by white %s, black frame <10%% %s; "
                           + "area rise %s, area end (>=0.9 at f=0.9, highest above white, within 10%% at f=0.1) %s",
                           v(hBhlaw), v(hArtRise), v(hArtTop), v(hConf), v(hInsWhite), v(hInsBlack), v(hAreaRise), v(hAreaEnd)));
        psiPrimeOut[0] = inRange / samples;
        return new L3(sBh, sA25, sA510, sConf, sW, sB, areaLow, areaHigh, new boolean[] {hBhlaw, hArtRise, hArtTop, hConf, hInsWhite, hInsBlack, hAreaRise, hAreaEnd}, inRange / samples);
    }

    private static String v(boolean b) { return b ? "HOLDS" : "FAILS"; }

    /** Indices of {@link L3#holds()}. */
    static final int BHLAW = 0, ARTICULATION_RISE = 1, ARTICULATION_TOP = 2, CONFIGURATION = 3, INSULATION_WHITE = 4, INSULATION_BLACK = 5,
            AREA_RISE = 6, AREA_END = 7;

    // ---- L4 ----

    record L4(LightnessStats difference, LightnessStats control, boolean holds) {}

    L4 l4(Pool model, int samples, long seed0) {
        List<double[]> rows = parallel(samples, s -> {
            Random rnd = new Random(SeedStreams.consecutiveSeed(seed0, s));
            float patch = 0.15f + 0.3f * rnd.nextFloat(), dark = 0.03f + 0.07f * rnd.nextFloat(), light = 0.6f + 0.4f * rnd.nextFloat();
            int size = 30 + 2 * rnd.nextInt(11);
            Display d = LightnessStimuli.simultaneous(patch, dark, light, size);
            Out o = model.run(d.image());
            double diff = inWhite(o, d.regions()[0], PAPER) - inWhite(o, d.regions()[1], PAPER);
            Display c = LightnessStimuli.simultaneous(patch, dark, dark, size);
            Out oc = model.run(c.image());
            double ctl = inWhite(oc, c.regions()[0], PAPER) - inWhite(oc, c.regions()[1], PAPER);
            return new double[] {diff, ctl};
        });
        double[] diff = new double[samples], ctl = new double[samples];
        for (int s = 0; s < samples; s++) {
            diff[s] = rows.get(s)[0];
            ctl[s] = rows.get(s)[1];
        }
        var d = LightnessStats.of(diff);
        var c = LightnessStats.of(ctl);
        boolean holds = d.lo() > 0.005 && Math.max(Math.abs(c.lo()), Math.abs(c.hi())) <= 0.002;
        line(String.format("L4 [%s] patch on dark minus patch on light, in white: %s; control (equal surrounds): %s", model.name, d, c));
        line("   L4 " + (holds ? "HOLDS" : "FAILS") + " (lower 95% bound > 0.005; control within 0.002)");
        return new L4(d, c, holds);
    }

    // ---- run ----

    /** Everything the harness measured: the full model, then each ablation against the measure it must fail. */
    record Verdicts(L1 l1, L2 l2, Fig7 fig7, L3 l3, L4 l4, L1 noRetinaL1, L2 noSurroundL2, L3 noAnchoringL3, L3 luminanceOnlyL3, L4 flatL4,
                    List<String> report) {}

    static Verdicts run(int samples, int threads) {
        var h = new LightnessCapability(threads);
        HC_SOLVES.set(0);
        HC_UNSETTLED.set(0);
        HC_WORST_BITS.set(0);
        Pool full = new Pool("full", () -> full(PAPER));
        Pool area = new Pool("full, area-rule blur", () -> full(AREA));
        Pool noRetina = new Pool("noRetina", () -> noRetina(PAPER));
        Pool noSurround = new Pool("noSurround", () -> noSurround(PAPER));
        Pool noAnchoring = new Pool("noAnchoring", () -> noAnchoring(PAPER));
        Pool luminanceOnly = new Pool("luminanceOnly", () -> full(PAPER.withWeights(0f, 0f, 1f)));
        Pool flat = new Pool("flat", () -> full(PAPER.withWeights(0f, 0f, 1f).withBh(0f)));
        long t0 = System.nanoTime();
        h.line("== lamina-8cv capability harness, " + samples + " samples per measure, " + threads + " threads");
        h.line("-- full model");
        L1 l1 = h.l1(full, samples, 1000);
        L2 l2 = h.l2(full, samples, 2000);
        Fig7 f7 = h.fig7(full);
        L3 l3 = h.l3(full, area, samples, 3000, new double[1]);
        area.release();
        L4 l4 = h.l4(full, samples, 4000);
        full.release();
        h.line("-- ablations");
        L1 a1 = h.l1(noRetina, samples, 1000);
        noRetina.release();
        L2 a2 = h.l2(noSurround, samples, 2000);
        noSurround.release();
        L3 a3 = h.l3(noAnchoring, null, samples, 3000, new double[1]);
        noAnchoring.release();
        L3 a3b = h.l3(luminanceOnly, null, samples, 3000, new double[1]);
        luminanceOnly.release();
        L4 a4 = h.l4(flat, samples, 4000);
        flat.release();
        h.line(String.format("== horizontal-cell solves: %d, of which %d did not reach the tolerance %.0e; largest right side of A6 at a returned state %.1e",
                             HC_SOLVES.get(), HC_UNSETTLED.get(), HC_TOL, hcWorstResidual()));
        h.line(String.format("== done in %.0f s", (System.nanoTime() - t0) / 1e9));
        return new Verdicts(l1, l2, f7, l3, l4, a1, a2, a3, a3b, a4, h.report());
    }

    /** {@code -Dlightness.samples} (default 12) displays per measure, {@code -Dlightness.out} the report file. */
    public static void main(String[] args) throws IOException {
        int samples = Integer.getInteger("lightness.samples", 12);
        int threads = Integer.getInteger("lightness.threads", Runtime.getRuntime().availableProcessors());
        Path out = Path.of(System.getProperty("lightness.out", "target/lightness-capability.txt"));
        Verdicts v = run(samples, threads);
        Files.createDirectories(out.toAbsolutePath().getParent());
        Files.write(out, v.report());
    }
}
