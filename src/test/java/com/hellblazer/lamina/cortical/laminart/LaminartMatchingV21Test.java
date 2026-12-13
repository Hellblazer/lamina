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
 * lamina-0v8: the V21 = 0 control for the below-bar probe. The unmatched bar B lies 2.5 px below the primed bar A on
 * core5-cg4 at K = 2. The probe runs the same 12 seeds and geometry as {@link LaminartMatchingNearProbeTest#belowNonmatchProbe},
 * with the V2 to V1 feedback removed. Each seed is paired: the V21 = 0 and V21 = 1 changes are taken on the same draw.
 *
 * <p>V21 = 0 is the circuit built with no V2 kernels. Eq 14 then has no V21 term, and V12 feeds only V2, so the V1 equations are
 * exactly those with V21 = 0. V2 layer 6 is not measured in this control, so V21 = 1 is reported on V1 (x1, z, y) and on V2 x2.
 *
 * <p>Output: {@code docs/laminart/matching/probe-v21-core5-cg4-k2.txt}. Run through lab-remote as a slow test.
 */
@Tag("slow")
class LaminartMatchingV21Test {

    static final int SEEDS = LaminartMatchingNearProbeTest.SEEDS;
    static final int BAR = LaminartMatchingProbeTest.BAR;
    /** Two-sided 95% Student t quantile at 11 degrees of freedom (12 paired seeds). */
    static final double T95_DF11 = 2.201;

    /** One V1 circuit with no V2 kernels: the V21 term of eq 14 is absent. */
    static final class V1Run {
        final LaminartCircuit circ;
        final LaminartLattice lat;
        final int n, planes, nk, z1;

        V1Run(LaminartCapability.Setting st, LaminartCapability.Scene.Raster sc, double peak, double row, double col) {
            lat = new LaminartLattice(sc.rows(), sc.cols(), st.orientations());
            n = lat.planeCells();
            planes = lat.orientations();
            nk = lat.cells();
            circ = new LaminartCircuit(lat, 1,
                                       LaminartOrientations.kernels(LaminartGateRuns.kernels(LaminartData.Bin.CENTRE, false),
                                                                    st.orientations()),
                                       null, LaminartCapabilityKit.options(st), st.cross());
            z1 = circ.stateOffsets()[3];
            double[] image = sc.image();
            float[] im = new float[image.length];
            for (int i = 0; i < im.length; i++) im[i] = (float) image[i];
            circ.stimulus(im, 0, (float) (peak * st.attScale()), (float) row, (float) col);
        }

        /** Steps until the V1 layer 2/3 rate is at most the kit's tolerance, or 2500 time units. */
        V1Run settle() {
            long cap = Math.round(2500f / LaminartGateRuns.DT);
            float[] prev = new float[nk];
            for (long steps = 1; steps <= cap; steps++) {
                float[] s = circ.v1().state();
                for (int i = 0; i < nk; i++) prev[i] = s[z1 + i];
                circ.step(LaminartGateRuns.DT);
                s = circ.v1().state();
                double rate = 0;
                for (int i = 0; i < nk; i++) {
                    if (!Double.isFinite(s[z1 + i])) throw new IllegalStateException("V1 diverged at step " + steps);
                    rate = Math.max(rate, Math.abs(s[z1 + i] - prev[i]) / LaminartGateRuns.DT);
                }
                if (steps >= 5 && rate <= LaminartCapabilityKit.RATE_TOL) break;
            }
            return this;
        }

        /** [y, z, x1, max z off both bars] over the own pixels, after the run. */
        double[] measureBar(int[] own, int[] other) {
            int[] o = circ.stateOffsets();
            float[] s = circ.v1().state();
            double[] y = new double[own.length], z = new double[own.length], x1 = new double[own.length];
            for (int i = 0; i < own.length; i++) {
                y[i] = LaminartMatchingProbeTest.maxPlanes(s, o[6], n, planes, own[i]);
                z[i] = LaminartMatchingProbeTest.maxPlanes(s, o[3], n, planes, own[i]);
                x1[i] = LaminartMatchingProbeTest.maxPlanes(s, o[5], n, planes, own[i]);
            }
            boolean[] excl = new boolean[n];
            for (int p : own) excl[p] = true;
            for (int p : other) excl[p] = true;
            double off = -Double.MAX_VALUE;
            for (int p = 0; p < n; p++) if (!excl[p]) off = Math.max(off, LaminartMatchingProbeTest.maxPlanes(s, o[3], n, planes, p));
            return new double[] {LaminartMatchingProbeTest.mean(y), LaminartMatchingProbeTest.mean(z),
                                 LaminartMatchingProbeTest.mean(x1), off};
        }
    }

    /** Mean, sample standard deviation, and the 95% interval of the mean, over paired differences. */
    static double[] paired(double[] d) {
        double m = LaminartMatchingProbeTest.mean(d);
        double ss = 0;
        for (double x : d) ss += (x - m) * (x - m);
        double sd = Math.sqrt(ss / (d.length - 1));
        double half = T95_DF11 * sd / Math.sqrt(d.length);
        return new double[] {m, sd, m - half, m + half};
    }

    static int fell(double[] d) {
        int k = 0;
        for (double x : d) if (x < 0) k++;
        return k;
    }

    static void report(StringBuilder out, String label, double[] rel) {
        double[] p = paired(rel);
        out.append(String.format(Locale.ROOT, "%s mean=%.6f sd=%.6f 95%% [%.6f, %.6f] fell in %d of %d seeds%n",
                                 label, p[0], p[1], p[2], p[3], fell(rel), rel.length));
    }

    @Test
    void v21ZeroControl() throws IOException {
        var st = LaminartCapability.parse(LaminartKitSetting.CORE5_CG4);
        Random rng = new Random(20261213L); // the seed stream of belowNonmatchProbe
        int rows = LaminartCapability.ATT_ROWS, cols = LaminartCapability.ATT_COLS;
        // index: 0 A bottom-up, 1 A primed, 2 B bottom-up, 3 B primed
        double[][][] v0 = new double[SEEDS][4][]; // V21 = 0: [y, z, x1, offMaxZ]
        double[][][] v1 = new double[SEEDS][4][]; // V21 = 1: [y, z, x1, x2, offMaxZ]
        int[] ca = new int[SEEDS], ra = new int[SEEDS];
        double[] strengths = new double[SEEDS];
        for (int i = 0; i < SEEDS; i++) {
            double strength = .10 + .20 * rng.nextDouble(); // C3's U[0.10, 0.30]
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

            var bu0 = new V1Run(st, sc, 0, 0, 0).settle();
            var att0 = new V1Run(st, sc, LaminartCapability.ATT_PEAK, pr, pc).settle();
            v0[i][0] = bu0.measureBar(pa, pb);
            v0[i][1] = att0.measureBar(pa, pb);
            v0[i][2] = bu0.measureBar(pb, pa);
            v0[i][3] = att0.measureBar(pb, pa);

            var bu1 = LaminartMatchingProbeTest.drive(new LaminartCapabilityKit.Kit(st, sc, 0, 0, 0));
            var att1 = LaminartMatchingProbeTest.drive(new LaminartCapabilityKit.Kit(st, sc, LaminartCapability.ATT_PEAK, pr, pc));
            v1[i][0] = LaminartMatchingProbeTest.measureBar(bu1, pa, pb);
            v1[i][1] = LaminartMatchingProbeTest.measureBar(att1, pa, pb);
            v1[i][2] = LaminartMatchingProbeTest.measureBar(bu1, pb, pa);
            v1[i][3] = LaminartMatchingProbeTest.measureBar(att1, pb, pa);
        }

        StringBuilder out = new StringBuilder();
        out.append("# LAMINART V21 = 0 control for the below-bar probe (lamina-0v8), core5-cg4 K=2, seeds=").append(SEEDS).append('\n');
        out.append("# Geometry and seed stream as belowNonmatchProbe: B 2.5 px below the primed A, prime at A's centre.\n");
        out.append("# V21 = 0: circuit with no V2 kernels (no V21 term in eq 14); V2 not measured.\n");
        out.append("# V21 = 1: the full circuit, as in probe-below-core5-cg4-k2.txt; recomputed here on the same draws.\n");
        out.append("# per bar: y z x1 (own pixels); V21 = 1 also x2; offMaxZ the largest z off both bars.\n");
        for (int i = 0; i < SEEDS; i++) {
            out.append(String.format(Locale.ROOT, "SEED %d strength=%.4f colA=%d rowA=%d rowB=%d%n", i, strengths[i], ca[i], ra[i], ra[i] + 3));
            String[] names = {"A BU", "A PRIME-A", "B BU", "B PRIME-A"};
            for (int k = 0; k < 4; k++) {
                double[] a = v0[i][k];
                out.append(String.format(Locale.ROOT, "  V21=0 %-10s y=%.6f z=%.6f x1=%.6f offMaxZ=%.6f%n", names[k], a[0], a[1], a[2], a[3]));
            }
            for (int k = 0; k < 4; k++) {
                double[] a = v1[i][k];
                out.append(String.format(Locale.ROOT, "  V21=1 %-10s y=%.6f z=%.6f x1=%.6f x2=%.6f offMaxZ=%.6f%n", names[k], a[0], a[1], a[2], a[3], a[4]));
            }
        }

        out.append("# paired changes, PRIME-A over bottom-up, 12 seeds; relative = prime / bottom-up - 1, absolute for x1 in V21 = 0\n");
        for (int bar = 0; bar < 2; bar++) {
            String b = bar == 0 ? "A" : "B";
            int bu = bar == 0 ? 0 : 2, pr = bar == 0 ? 1 : 3;
            double[] yRel0 = new double[SEEDS], zRel0 = new double[SEEDS], x1Abs0 = new double[SEEDS];
            double[] yRel1 = new double[SEEDS], zRel1 = new double[SEEDS], x1Rel1 = new double[SEEDS], x2Rel1 = new double[SEEDS];
            double[] x1Abs1 = new double[SEEDS];
            for (int i = 0; i < SEEDS; i++) {
                yRel0[i] = v0[i][pr][0] / v0[i][bu][0] - 1;
                zRel0[i] = v0[i][pr][1] / v0[i][bu][1] - 1;
                x1Abs0[i] = v0[i][pr][2] - v0[i][bu][2];
                yRel1[i] = v1[i][pr][0] / v1[i][bu][0] - 1;
                zRel1[i] = v1[i][pr][1] / v1[i][bu][1] - 1;
                x1Rel1[i] = v1[i][pr][2] / v1[i][bu][2] - 1;
                x1Abs1[i] = v1[i][pr][2] - v1[i][bu][2];
                x2Rel1[i] = v1[i][pr][3] / v1[i][bu][3] - 1;
            }
            out.append("bar ").append(b).append('\n');
            report(out, "  V21=0 y rel", yRel0);
            report(out, "  V21=0 z rel", zRel0);
            report(out, "  V21=0 x1 abs", x1Abs0);
            report(out, "  V21=1 y rel", yRel1);
            report(out, "  V21=1 z rel", zRel1);
            report(out, "  V21=1 x1 rel", x1Rel1);
            report(out, "  V21=1 x1 abs", x1Abs1);
            report(out, "  V21=1 x2 rel", x2Rel1);
        }

        Path dir = Path.of("docs/laminart/matching");
        Files.createDirectories(dir);
        Files.writeString(dir.resolve("probe-v21-core5-cg4-k2.txt"), out.toString());
    }
}
