// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The printed normalisations of A11-A14 (and A22-A26), transcribed term by term, against the one-pass class. */
class BorderNormalizedGaussianTest {

    /** E_ij of A11 with E_pqij of A12, E of A13, N_ij of A14 and N of A15, in double precision, from the text. */
    static double printed(double[][] src, int i, int j, int eps, double alpha, double w) {
        int rows = src.length, cols = src[0].length;
        double fullSum = 0; // sum over N^E (A13), the whole disc
        for (int p = -eps; p <= eps; p++) {
            for (int q = -eps; q <= eps; q++) {
                if (Math.sqrt(p * p + q * q) <= eps) fullSum += Math.exp(-(p * p + q * q) / (alpha * alpha));
            }
        }
        double e = w / fullSum; // A13
        double data = 0, kernelSum = 0;
        for (int p = 0; p < rows; p++) {
            for (int q = 0; q < cols; q++) {
                if (Math.sqrt((i - p) * (i - p) + (j - q) * (j - q)) <= eps) { // N_ij, A14
                    double kern = e * Math.exp(-((p - i) * (p - i) + (q - j) * (q - j)) / (alpha * alpha)); // A12
                    data += src[p][q] * kern;
                    kernelSum += kern;
                }
            }
        }
        return data * (w / kernelSum); // A11
    }

    @Test
    void matchesTheTwoPrintedNormalisationsEverywhereIncludingTheBorder() {
        int rows = 9, cols = 11, eps = 4;
        double alpha = 2, w = 0.6;
        double[][] src = new double[rows][cols];
        float[] flat = new float[rows * cols];
        var rnd = new java.util.Random(5);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                src[r][c] = rnd.nextDouble() * 2;
                flat[r * cols + c] = (float) src[r][c];
            }
        }
        float[] out = new float[rows * cols];
        new BorderNormalizedGaussian(rows, cols, eps, (float) alpha, (float) w).apply(flat, out);
        double worst = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                worst = Math.max(worst, Math.abs(printed(src, r, c, eps, alpha, w) - out[r * cols + c]));
            }
        }
        assertEquals(0.0, worst, 2e-5);
    }

    @Test
    void uniformInputGivesTheKernelWeightEvenAtTheCorner() {
        // the border factor of A11 exists to keep a cut kernel from making halos
        float[] in = new float[7 * 7];
        java.util.Arrays.fill(in, 2f);
        float[] out = new float[7 * 7];
        new BorderNormalizedGaussian(7, 7, 3, 1.5f, 0.6f).apply(in, out);
        for (float v : out) {
            assertEquals(1.2f, v, 1e-5f);
        }
    }

    @Test
    void oneByThreeByHand() {
        // radius 1, alpha 1: cell 0 sees itself (tap 1) and cell 1 (tap e^-1), the disc cut at the border
        float[] in = {1f, 0f, 0f};
        float[] out = new float[3];
        new BorderNormalizedGaussian(1, 3, 1, 1f, 1f).apply(in, out);
        double t = Math.exp(-1);
        assertEquals(1 / (1 + t), out[0], 1e-6);
        assertEquals(t / (1 + 2 * t), out[1], 1e-6); // cell 1 sees both neighbours and itself
        assertEquals(0f, out[2], 1e-7f);
    }
}
