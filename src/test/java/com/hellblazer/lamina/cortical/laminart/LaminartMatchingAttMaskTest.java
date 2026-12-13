// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Random;

/**
 * lamina-0v8: the attention-mask control for the below-bar probe, with V2 absent. The prime's attention term (eq 14's att) is
 * removed at the unmatched bar's pixels only; the primed bar keeps its attention, and every other input is as in
 * {@link LaminartMatchingV21Test}. If the residual layer 4 fall of the unmatched bar comes from direct attention reaching its
 * cells, it shrinks with the mask. If it comes from the off-surround or the horizontal connections from the primed bar, it stays.
 *
 * <p>Output: {@code docs/laminart/matching/probe-attmask-core5-cg4-k2.txt}. Run through lab-remote as a slow test.
 */
@Tag("slow")
class LaminartMatchingAttMaskTest {

    static final int SEEDS = LaminartMatchingNearProbeTest.SEEDS;
    static final int BAR = LaminartMatchingProbeTest.BAR;
    static final double T95_DF11 = 2.201;

    /** Zero the attention input at the given pixels (all orientation planes). Attention lives at input offset 2n (eq 14's att). */
    static void maskAttention(LaminartMatchingV21Test.V1Run run, int[] pixels) {
        int cols = LaminartCapability.ATT_COLS;
        float[] in = run.circ.input();
        int att = 2 * run.n;
        for (int p : pixels) {
            int r = p / cols, c = p % cols;
            for (int k = 0; k < run.planes; k++) in[att + run.lat.index(r, c, k)] = 0f;
        }
    }

    static double[] paired(double[] d) {
        double m = LaminartMatchingProbeTest.mean(d);
        double ss = 0;
        for (double x : d) ss += (x - m) * (x - m);
        double sd = Math.sqrt(ss / (d.length - 1));
        double half = T95_DF11 * sd / Math.sqrt(d.length);
        return new double[] {m, sd, m - half, m + half};
    }

    static void report(StringBuilder out, String label, double[] rel) {
        double[] p = paired(rel);
        int fell = 0;
        for (double x : rel) if (x < 0) fell++;
        out.append(String.format(Locale.ROOT, "%s mean=%.6f sd=%.6f 95%% [%.6f, %.6f] negative in %d of %d seeds%n",
                                 label, p[0], p[1], p[2], p[3], fell, rel.length));
    }

    @Test
    void attentionMaskControl() throws IOException {
        var st = LaminartCapability.parse(LaminartKitSetting.CORE5_CG4);
        Random rng = new Random(20261213L); // the seed stream of belowNonmatchProbe
        int rows = LaminartCapability.ATT_ROWS, cols = LaminartCapability.ATT_COLS;
        // index: 0 A bottom-up, 1 A primed, 2 A primed with B masked, 3 B bottom-up, 4 B primed, 5 B primed with B masked
        double[][][] res = new double[SEEDS][6][];
        int[] ca = new int[SEEDS], ra = new int[SEEDS];
        double[] strengths = new double[SEEDS];
        for (int i = 0; i < SEEDS; i++) {
            double strength = .10 + .20 * rng.nextDouble();
            int c0 = 3 + rng.nextInt(5);
            int r0 = 2 + rng.nextInt(rows - 6);
            int rb = r0 + 3;
            ca[i] = c0;
            ra[i] = r0;
            strengths[i] = strength;
            double[] im = new double[rows * cols];
            for (int c = c0; c < c0 + BAR; c++) {
                for (int r = r0; r <= r0 + 1; r++) im[r * cols + c] = strength;
                for (int r = rb; r <= rb + 1; r++) im[r * cols + c] = strength;
            }
            var sc = new LaminartCapability.Scene.Raster(rows, cols, im);
            int[] pa = LaminartMatchingNearProbeTest.pixels(r0, c0);
            int[] pb = LaminartMatchingNearProbeTest.pixels(rb, c0);
            double pr = r0 + .5, pc = c0 + (BAR - 1) / 2.;

            var bu = new LaminartMatchingV21Test.V1Run(st, sc, 0, 0, 0).settle();
            var prime = new LaminartMatchingV21Test.V1Run(st, sc, LaminartCapability.ATT_PEAK, pr, pc).settle();
            var masked = new LaminartMatchingV21Test.V1Run(st, sc, LaminartCapability.ATT_PEAK, pr, pc);
            maskAttention(masked, pb);
            masked.settle();

            res[i][0] = bu.measureBar(pa, pb);
            res[i][1] = prime.measureBar(pa, pb);
            res[i][2] = masked.measureBar(pa, pb);
            res[i][3] = bu.measureBar(pb, pa);
            res[i][4] = prime.measureBar(pb, pa);
            res[i][5] = masked.measureBar(pb, pa);
        }

        StringBuilder out = new StringBuilder();
        out.append("# LAMINART attention-mask control for the below-bar probe (lamina-0v8), core5-cg4 K=2, V2 absent, seeds=")
           .append(SEEDS).append('\n');
        out.append("# Same geometry and seed stream as probe-v21-core5-cg4-k2.txt. The masked run zeroes the attention input at B's\n");
        out.append("# pixels only; A keeps its attention. Per bar: y z x1 (own pixels); offMaxZ the largest z off both bars.\n");
        String[] names = {"A BU", "A PRIME", "A PRIME, B masked", "B BU", "B PRIME", "B PRIME, B masked"};
        for (int i = 0; i < SEEDS; i++) {
            out.append(String.format(Locale.ROOT, "SEED %d strength=%.4f colA=%d rowA=%d rowB=%d%n", i, strengths[i], ca[i], ra[i], ra[i] + 3));
            for (int k = 0; k < 6; k++) {
                double[] a = res[i][k];
                out.append(String.format(Locale.ROOT, "  %-18s y=%.6f z=%.6f x1=%.6f offMaxZ=%.6f%n", names[k], a[0], a[1], a[2], a[3]));
            }
        }

        out.append("# paired relative changes, prime over bottom-up minus 1, 12 seeds\n");
        for (int bar = 0; bar < 2; bar++) {
            String b = bar == 0 ? "A" : "B";
            int bu = bar == 0 ? 0 : 3, pr = bar == 0 ? 1 : 4, mk = bar == 0 ? 2 : 5;
            double[] yU = new double[SEEDS], yM = new double[SEEDS], zU = new double[SEEDS], zM = new double[SEEDS];
            double[] x1U = new double[SEEDS], x1M = new double[SEEDS];
            for (int i = 0; i < SEEDS; i++) {
                yU[i] = res[i][pr][0] / res[i][bu][0] - 1;
                yM[i] = res[i][mk][0] / res[i][bu][0] - 1;
                zU[i] = res[i][pr][1] / res[i][bu][1] - 1;
                zM[i] = res[i][mk][1] / res[i][bu][1] - 1;
                x1U[i] = res[i][pr][2] - res[i][bu][2];
                x1M[i] = res[i][mk][2] - res[i][bu][2];
            }
            out.append("bar ").append(b).append('\n');
            report(out, "  y, unmasked", yU);
            report(out, "  y, B's attention masked", yM);
            report(out, "  z, unmasked", zU);
            report(out, "  z, B's attention masked", zM);
            report(out, "  x1 absolute, unmasked", x1U);
            report(out, "  x1 absolute, B's attention masked", x1M);
        }

        Path dir = Path.of("docs/laminart/matching");
        Files.createDirectories(dir);
        Files.writeString(dir.resolve("probe-attmask-core5-cg4-k2.txt"), out.toString());
    }
}
