// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.SplittableRandom;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Immediate serial recall of six items read from the cognitive working memory alone (Grossberg &amp; Pearson, LIST
 * PARSE), against the per-position percent correct read off the circles of TR-06-002 Figure 6 (the Henson et al. 1996
 * Experiment 1 study; Figure 7 in the TR-08 manuscript): about 92, 85, 85, 78, 72, 79, each to about 3 points.
 *
 * <p>The production {@link ListParseKitCircuit} (layer 4 X, eq 2; layer 6 Y, eq 3; top-down off) is driven by
 * {@link ListParseProtocol#serial}. Item k, counted from 0, has its onset at {@code k * IOI}: 0, 5, ..., 25. The recall
 * cue of A.2 is one IOI after the last onset, t = 30 ({@link ListParseProtocol#steps}), and A.2 adds the noise five units
 * after the cue, so Y is read at t = 35. {@code ListParsePerformanceHarness} raises its cue at {@code L * 5 + 5} = 35 and
 * adds its noise at t = 40, so Y at t = 40 is tabled too.
 *
 * <p>Readout: seeded zero-mean Gaussian noise is added to the six Y_i once, and the items are sorted by decreasing
 * activity. The three SDs are the three printed readings: SD .015, variance .015, variance .23. A.2's omission
 * threshold (.165) is not applied. It could only lower a percentage, and at SD .015 the smallest Y at b = .7 is six
 * SDs above it.
 *
 * <p>Figure 6 supports the reading b = .7 (A.3), SD .015 (A.2). At t = 35 it is within 6 points of the read-off at every
 * position, and it is the only one of the six that is; the largest miss is position 6, 84.4 against 79. At b = .2
 * (Table 3) the gradient rises with position, and at either larger SD the percentages fall below 35. At t = 40 none of
 * the six is within 6 points (b = .7, SD .015 misses position 2 by 6.9 and position 5 by 7.1).
 */
class ListParseFigure6Test {

    private static final int ITEMS = 6;
    private static final int TRIALS = 100_000;
    private static final long SEED = 6L;
    /** A.2: five time units from the recall cue to the noise. */
    private static final int READ_DELAY = 5;
    private static final int PAPER_READ = ITEMS * ListParseProtocol.IOI + READ_DELAY;
    private static final int HARNESS_READ = PAPER_READ + READ_DELAY;
    private static final float[] B = {ListParseParams.B, ListParseParams.TABLE3_B};
    private static final double[] SD = {0.015, Math.sqrt(0.015), Math.sqrt(0.23)};
    private static final double[] FIGURE = {92, 85, 85, 78, 72, 79};
    /** Points allowed at each position: the read-off is good to about 3. */
    private static final double TOLERANCE = 6;

    /** Y_i at {@link #PAPER_READ} and {@link #HARNESS_READ} after one presentation of items 0..5 from rest. */
    private static float[][] gradients(float b) {
        var protocol = ListParseProtocol.serial(0, 1, 2, 3, 4, 5);
        var circuit = new ListParseKitCircuit(ListParseDescription.prefixes(ITEMS, ListParseParams.published().withB(b)), 1);
        long paper = (long) PAPER_READ * protocol.stepsPerUnit(), harness = (long) HARNESS_READ * protocol.stepsPerUnit();
        float dt = protocol.dt();
        float[][] y = new float[2][ITEMS];
        for (long s = 0; s <= harness; s++) { // the state before step s is the state at time s * dt
            if (s == paper || s == harness) {
                for (int i = 0; i < ITEMS; i++) {
                    y[s == paper ? 0 : 1][i] = circuit.y(i, 0);
                }
            }
            protocol.write(s, circuit.input(), ITEMS, 0, 1);
            circuit.step(dt);
        }
        return y;
    }

    /** Percent of trials in which item i is recalled in position i, for noisy Y sorted largest first. */
    private static double[] percentCorrect(float[] y, double sd) {
        var rng = new SplittableRandom(SEED);
        int[] correct = new int[ITEMS];
        double[] noisy = new double[ITEMS];
        for (int t = 0; t < TRIALS; t++) {
            for (int i = 0; i < ITEMS; i++) {
                noisy[i] = y[i] + sd * rng.nextGaussian();
            }
            for (int i = 0; i < ITEMS; i++) { // item i is in position i when exactly i items exceed it
                int above = 0;
                for (int k = 0; k < ITEMS; k++) {
                    if (noisy[k] > noisy[i]) {
                        above++;
                    }
                }
                if (above == i) {
                    correct[i]++;
                }
            }
        }
        double[] percent = new double[ITEMS];
        for (int i = 0; i < ITEMS; i++) {
            percent[i] = 100.0 * correct[i] / TRIALS;
        }
        return percent;
    }

    @Test
    void figure6SerialPositionCurveUnderEachPrintedReading() throws IOException {
        var out = new StringBuilder("LIST PARSE TR-06 Figure 6, six items, " + TRIALS + " noise trials, seed " + SEED
                                    + "\nfigure read-off: " + Arrays.toString(FIGURE) + "\n");
        double[][][][] percent = new double[2][B.length][SD.length][]; // [read time][b][sd]
        float[][][] y = new float[B.length][][];
        for (int m = 0; m < B.length; m++) {
            y[m] = gradients(B[m]);
        }
        for (int r = 0; r < 2; r++) {
            out.append(String.format(Locale.ROOT, "%nY read at t = %d (%s)%n", r == 0 ? PAPER_READ : HARNESS_READ,
                                     r == 0 ? "paper: cue 30 + 5" : "harness: cue 35 + 5"));
            for (int m = 0; m < B.length; m++) {
                out.append(String.format(Locale.ROOT, "  b=%.1f Y_1..6 = %s%n", B[m], Arrays.toString(y[m][r])));
            }
            out.append("    b      SD     p1     p2     p3     p4     p5     p6    MAD  max|d|\n");
            for (int m = 0; m < B.length; m++) {
                for (int n = 0; n < SD.length; n++) {
                    double[] p = percentCorrect(y[m][r], SD[n]);
                    percent[r][m][n] = p;
                    out.append(String.format(Locale.ROOT, "  %.1f  %.4f", B[m], SD[n]));
                    for (double v : p) {
                        out.append(String.format(Locale.ROOT, " %6.1f", v));
                    }
                    out.append(String.format(Locale.ROOT, " %6.1f  %6.1f%n", meanDifference(p), maxDifference(p)));
                }
            }
        }
        System.out.println(out);
        Files.createDirectories(Path.of("target"));
        Files.writeString(Path.of("target", "listparse-figure6.txt"), out.toString(), StandardCharsets.UTF_8);

        for (double[][][] read : percent) {
            for (double[][] row : read) {
                for (double[] p : row) {
                    for (double v : p) {
                        assertTrue(v >= 0 && v <= 100, "percent " + v);
                    }
                }
            }
        }
        double[] supported = percent[0][0][0]; // t = 35, b = .7, SD .015
        for (int i = 0; i < ITEMS; i++) {
            assertTrue(Math.abs(supported[i] - FIGURE[i]) <= TOLERANCE,
                       "position " + (i + 1) + ": " + supported[i] + " against " + FIGURE[i] + "\n" + out);
        }
    }

    private static double meanDifference(double[] p) {
        double sum = 0;
        for (int i = 0; i < ITEMS; i++) {
            sum += Math.abs(p[i] - FIGURE[i]);
        }
        return sum / ITEMS;
    }

    private static double maxDifference(double[] p) {
        double max = 0;
        for (int i = 0; i < ITEMS; i++) {
            max = Math.max(max, Math.abs(p[i] - FIGURE[i]));
        }
        return max;
    }
}
