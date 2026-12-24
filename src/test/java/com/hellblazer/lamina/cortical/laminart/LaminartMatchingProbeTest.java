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
 * Probe of the ART matching rule on the kit (lamina-5ji), at K = 2 on {@code core5-cg4}. One bar on a 14 x 48 lattice
 * (the C3 geometry), four conditions per seed:
 * <ul>
 *   <li>BU: bottom-up bar only, no prime.</li>
 *   <li>MATCH: the same bar with the attentional prime (peak 0.02, Fig 4 p. 26) on the bar.</li>
 *   <li>MISMATCH: the same bar with the prime on an empty place in the same row.</li>
 *   <li>PRIME: the prime alone, on a blank scene.</li>
 * </ul>
 * Reads V1 layer 6 x (eq 14), layer 4 y (eq 18), layer 2/3 z (eq 20) on the bar's pixels, and V2 layer 6 x (eq 22). Writes
 * docs/laminart/matching/probe-core5-cg4-k2.txt. Not a gate: nothing is compared with a threshold of the paper.
 */
@Tag("slow")
class LaminartMatchingProbeTest {

    static final int SEEDS = 12;
    static final int BAR = 10;

    record Geo(int row, int col, int primeRow, int primeCol, double strength) {}

    static Geo geometry(Random rng) {
        double strength = .10 + .20 * rng.nextDouble(); // C3's U[0.10, 0.30]
        int ca = 3 + rng.nextInt(5);
        int ra = 2 + rng.nextInt(LaminartCapability.ATT_ROWS - 5);
        int far = LaminartCapability.ATT_COLS - 3 - BAR - rng.nextInt(5); // at least 15 columns away from the bar
        return new Geo(ra, ca, ra, far, strength);
    }

    static LaminartCapabilityKit.Kit kit(LaminartCapability.Setting st, Geo g, boolean bar, double peak, double row, double col) {
        int rows = LaminartCapability.ATT_ROWS, cols = LaminartCapability.ATT_COLS;
        double[] im = new double[rows * cols];
        if (bar) {
            for (int r = g.row(); r <= g.row() + 1; r++) {
                for (int c = g.col(); c < g.col() + BAR; c++) im[r * cols + c] = g.strength();
            }
        }
        return new LaminartCapabilityKit.Kit(st, new LaminartCapability.Scene.Raster(rows, cols, im), peak, row, col);
    }

    /** Max over the planes of a variable at one pixel, for a state array laid out [plane][pixel]. */
    static double maxPlanes(float[] s, int off, int n, int planes, int pixel) {
        double m = -Double.MAX_VALUE;
        for (int k = 0; k < planes; k++) m = Math.max(m, s[off + k * n + pixel]);
        return m;
    }

    static double mean(double[] v) {
        double t = 0;
        for (double x : v) t += x;
        return t / v.length;
    }

    /** [y, z, x1, x2 (V2 layer 6), max z off the bar in any plane] over the bar's pixels, after the run. */
    static double[] measure(LaminartCapabilityKit.Kit k, int[] px) {
        int n = k.n, planes = k.lat.orientations();
        float[] s1 = k.s1(), s2 = k.s2();
        int[] o1 = k.circ.stateOffsets(); // m, z, s, x, y at 2..6 of [vPlus, vMinus, m, z, s, x, y, c]
        int[] o2 = k.circ.v2StateOffsets(); // m, z, s, x, y
        double[] y = new double[px.length], z = new double[px.length], x1 = new double[px.length], x2 = new double[px.length];
        for (int i = 0; i < px.length; i++) {
            y[i] = maxPlanes(s1, o1[6], n, planes, px[i]);
            z[i] = maxPlanes(s1, o1[3], n, planes, px[i]);
            x1[i] = maxPlanes(s1, o1[5], n, planes, px[i]);
            x2[i] = maxPlanes(s2, o2[3], n, planes, px[i]);
        }
        boolean[] onBar = new boolean[n];
        for (int p : px) onBar[p] = true;
        double off = -Double.MAX_VALUE;
        for (int p = 0; p < n; p++) if (!onBar[p]) off = Math.max(off, maxPlanes(s1, o1[3], n, planes, p));
        return new double[] {mean(y), mean(z), mean(x1), mean(x2), off};
    }

    static int[] barPixels(Geo g) {
        int cols = LaminartCapability.ATT_COLS;
        int[] out = new int[2 * BAR];
        int i = 0;
        for (int r = g.row(); r <= g.row() + 1; r++) for (int c = g.col(); c < g.col() + BAR; c++) out[i++] = r * cols + c;
        return out;
    }

    /** The runs of one print-setting probe: how many reached the kit's rate tolerance, how many diverged, the latest stop. */
    static final class Runs {
        private int total, converged, diverged;
        private double longest;

        LaminartCapabilityKit.Kit drive(LaminartCapabilityKit.Kit k) {
            var r = LaminartCapabilityKit.drive(k, 2500, LaminartCapabilityKit.RATE_TOL, null);
            total++;
            if (r.converged()) converged++;
            if (r.diverged()) diverged++;
            longest = Math.max(longest, r.t());
            return k;
        }

        String summary() {
            return String.format(Locale.ROOT, "# convergence: %d of %d runs reached the rate tolerance, %d diverged, latest stop t=%.1f%n",
                                 converged, total, diverged, longest);
        }
    }

    @Test
    void matchingProbe() throws IOException {
        singleBar(LaminartCapability.parse(LaminartKitSetting.CORE5_CG4), "core5-cg4", "probe-core5-cg4-k2.txt", null);
    }

    /**
     * {@link #matchingProbe} at the print setting ({@link LaminartCircuit.Options#PRINT}), everything else unchanged
     * (bead lamina-xf8). A measurement, not a gate: it asserts nothing beyond the runs completing, and the output records
     * how many of them reached the rate tolerance. Writes docs/laminart/matching/probe-print-k2.txt.
     */
    @Test
    void matchingProbePrint() throws IOException {
        singleBar(LaminartCapability.Setting.PRINT, "print", "probe-print-k2.txt", new Runs());
    }

    private static void singleBar(LaminartCapability.Setting st, String setting, String file, Runs runs) throws IOException {
        Random rng = new Random(20261211L);
        StringBuilder out = new StringBuilder();
        out.append("# LAMINART matching-rule probe (lamina-5ji), ").append(setting).append(" K=2, seeds=").append(SEEDS).append('\n');
        out.append("# columns per condition: y z x1 x2 offMaxZ (bar-pixel means of layer 4 y, layer 2/3 z, layer 6 x,\n")
           .append("# V2 layer 6 x; offMaxZ the largest z off the bar)\n");
        double[][] bu = new double[SEEDS][], match = new double[SEEDS][], mism = new double[SEEDS][], prime = new double[SEEDS][];
        for (int i = 0; i < SEEDS; i++) {
            Geo g = geometry(rng);
            int[] px = barPixels(g);
            // the run is the kit's own drive to convergence (LaminartCapabilityKit.settle), with the prime placed by the Kit
            bu[i] = measure(drive(runs, kit(st, g, true, 0, 0, 0)), px);
            match[i] = measure(drive(runs, kit(st, g, true, LaminartCapability.ATT_PEAK, g.row() + .5, g.col() + (BAR - 1) / 2.)), px);
            mism[i] = measure(drive(runs, kit(st, g, true, LaminartCapability.ATT_PEAK, g.primeRow() + .5, g.primeCol() + (BAR - 1) / 2.)), px);
            prime[i] = measure(drive(runs, kit(st, g, false, LaminartCapability.ATT_PEAK, g.row() + .5, g.col() + (BAR - 1) / 2.)), px);
            out.append(String.format(Locale.ROOT, "SEED %d strength=%.4f bar=(%d,%d) farPrime=(%d,%d)%n", i, g.strength(), g.row(), g.col(), g.primeRow(), g.primeCol()));
            line(out, "  BU    ", bu[i]);
            line(out, "  MATCH ", match[i]);
            line(out, "  MISM  ", mism[i]);
            line(out, "  PRIME ", prime[i]);
        }
        out.append("# means over seeds\n");
        line(out, "  BU    ", col(bu));
        line(out, "  MATCH ", col(match));
        line(out, "  MISM  ", col(mism));
        line(out, "  PRIME ", col(prime));
        Path dir = Path.of("docs/laminart/matching");
        Files.createDirectories(dir);
        if (runs != null) out.append(runs.summary());
        Files.writeString(dir.resolve(file), out.toString());
    }

    /**
     * Two bars (C3's geometry, LaminartCapability.twoBars): bottom-up only, then the prime on bar A, then the prime on bar B.
     * Reads each bar's pixels in each condition. Property 3 is bar B under the prime on A against bar B bottom-up alone.
     */
    @Test
    void twoBarProbe() throws IOException {
        twoBars(LaminartCapability.parse(LaminartKitSetting.CORE5_CG4), "core5-cg4", "probe-two-bars-core5-cg4-k2.txt", null);
    }

    /** {@link #twoBarProbe} at the print setting (bead lamina-xf8). A measurement, not a gate. */
    @Test
    void twoBarProbePrint() throws IOException {
        twoBars(LaminartCapability.Setting.PRINT, "print", "probe-two-bars-print-k2.txt", new Runs());
    }

    private static void twoBars(LaminartCapability.Setting st, String setting, String file, Runs runs) throws IOException {
        Random rng = new Random(20261211L);
        StringBuilder out = new StringBuilder();
        out.append("# LAMINART two-bar matching probe (lamina-5ji), ").append(setting).append(" K=2, seeds=").append(SEEDS).append('\n');
        out.append("# per bar: y z x1 x2 offMaxZ (the bar's own pixels; offMaxZ the largest z off both bars)\n");
        double[][] aBu = new double[SEEDS][], bBu = new double[SEEDS][], aAtt = new double[SEEDS][], bAtt = new double[SEEDS][];
        double[][] bAttB = new double[SEEDS][], aAttB = new double[SEEDS][];
        for (int i = 0; i < SEEDS; i++) {
            LaminartCapability.TwoBars tb = LaminartCapability.twoBars(rng);
            int[] pa = tb.pixelsOf(true), pb = tb.pixelsOf(false);
            var sc = tb.raster();
            double ar = tb.attRow(true), ac = tb.attCol(true), br = tb.attRow(false), bc = tb.attCol(false);
            var bu = drive(runs, new LaminartCapabilityKit.Kit(st, sc, 0, 0, 0));
            var attA = drive(runs, new LaminartCapabilityKit.Kit(st, sc, LaminartCapability.ATT_PEAK, ar, ac));
            var attB = drive(runs, new LaminartCapabilityKit.Kit(st, sc, LaminartCapability.ATT_PEAK, br, bc));
            aBu[i] = measureBar(bu, pa, pb);
            bBu[i] = measureBar(bu, pb, pa);
            aAtt[i] = measureBar(attA, pa, pb);
            bAtt[i] = measureBar(attA, pb, pa);
            aAttB[i] = measureBar(attB, pa, pb);
            bAttB[i] = measureBar(attB, pb, pa);
            out.append(String.format(Locale.ROOT, "SEED %d strength=%.4f rowA=%d colA=%d rowB=%d colB=%d%n", i, tb.strength(), tb.rowA(), tb.colA(), tb.rowB(), tb.colB()));
            line(out, "  A bottom-up only  ", aBu[i]);
            line(out, "  A with prime on A ", aAtt[i]);
            line(out, "  A with prime on B ", aAttB[i]);
            line(out, "  B bottom-up only  ", bBu[i]);
            line(out, "  B with prime on A ", bAtt[i]);
            line(out, "  B with prime on B ", bAttB[i]);
        }
        out.append("# means over seeds\n");
        line(out, "  A bottom-up only  ", col(aBu));
        line(out, "  A with prime on A ", col(aAtt));
        line(out, "  A with prime on B ", col(aAttB));
        line(out, "  B bottom-up only  ", col(bBu));
        line(out, "  B with prime on A ", col(bAtt));
        line(out, "  B with prime on B ", col(bAttB));
        Path dir = Path.of("docs/laminart/matching");
        Files.createDirectories(dir);
        if (runs != null) out.append(runs.summary());
        Files.writeString(dir.resolve(file), out.toString());
    }

    /** As {@link #measure} with the bar's own pixels and the other bar's pixels excluded from offMaxZ. */
    static double[] measureBar(LaminartCapabilityKit.Kit k, int[] own, int[] other) {
        int n = k.n, planes = k.lat.orientations();
        float[] s1 = k.s1(), s2 = k.s2();
        int[] o1 = k.circ.stateOffsets(), o2 = k.circ.v2StateOffsets();
        double[] y = new double[own.length], z = new double[own.length], x1 = new double[own.length], x2 = new double[own.length];
        for (int i = 0; i < own.length; i++) {
            y[i] = maxPlanes(s1, o1[6], n, planes, own[i]);
            z[i] = maxPlanes(s1, o1[3], n, planes, own[i]);
            x1[i] = maxPlanes(s1, o1[5], n, planes, own[i]);
            x2[i] = maxPlanes(s2, o2[3], n, planes, own[i]);
        }
        boolean[] excl = new boolean[n];
        for (int p : own) excl[p] = true;
        for (int p : other) excl[p] = true;
        double off = -Double.MAX_VALUE;
        for (int p = 0; p < n; p++) if (!excl[p]) off = Math.max(off, maxPlanes(s1, o1[3], n, planes, p));
        return new double[] {mean(y), mean(z), mean(x1), mean(x2), off};
    }

    static double[] col(double[][] rows) {
        double[] m = new double[5];
        for (int j = 0; j < 5; j++) {
            double t = 0;
            for (double[] r : rows) t += r[j];
            m[j] = t / rows.length;
        }
        return m;
    }

    static void line(StringBuilder out, String label, double[] v) {
        out.append(String.format(Locale.ROOT, "%s y=%.6f z=%.6f x1=%.6f x2=%.6f offMaxZ=%.6f%n", label, v[0], v[1], v[2], v[3], v[4]));
    }

    /** {@link #drive(LaminartCapabilityKit.Kit)}, counted in {@code runs} when it is given. */
    static LaminartCapabilityKit.Kit drive(Runs runs, LaminartCapabilityKit.Kit k) {
        return runs == null ? drive(k) : runs.drive(k);
    }

    static LaminartCapabilityKit.Kit drive(LaminartCapabilityKit.Kit k) {
        LaminartCapabilityKit.drive(k, 2500, LaminartCapabilityKit.RATE_TOL, null);
        return k;
    }
}
