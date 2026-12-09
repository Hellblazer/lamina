// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

/**
 * The normalized Gaussian neighbourhood sum of the surround (A11-A15) and of the anchoring blur (A22-A26), over
 * the disc of radius {@code eps} (centre included), cut at the image border.
 *
 * <p>Printed form: {@code sum_{N_ij} x_pq K_pqij} with {@code K_pqij = K exp{-((p-i)^2 + (q-j)^2) / alpha^2}} and
 * {@code K = W / sum_{N} exp{-(p^2 + q^2) / alpha^2}} over the full disc (A12, A13, A23, A24), times
 * {@code W / sum_{N_ij} K_pqij} over the disc cut by the border (A11, A22, the factor that is "mostly just 1,
 * except for the positions along the border"). Both normalisations divide by a sum of the same Gaussian taps, so
 * the product is {@code W * sum_{N_ij} x g / sum_{N_ij} g}: the Gaussian-weighted mean over the cut disc, times W.
 * This class computes that, in one pass that accumulates the data sum and the weight sum together;
 * {@code BorderNormalizedGaussianTest} checks it against the two printed normalisations transcribed term by term.
 * One pass over a precomputed tap table; no allocation after construction.
 */
final class BorderNormalizedGaussian {

    private final int rows, cols, radius, width;
    private final float weight;
    private final float[] tap;  // exp{-(dr^2 + dc^2) / alpha^2} on the disc, 0 outside; row-major in (dr, dc) shifted by the radius
    private final int[] span;   // largest |dc| on the disc at row offset dr + radius

    /**
     * @param radius eps (A14, A25)
     * @param alpha  the kernel width, alpha (A12) or zeta_A (A23)
     * @param weight W_E (A11) or W_A (A22)
     */
    BorderNormalizedGaussian(int rows, int cols, int radius, float alpha, float weight) {
        if (rows < 1 || cols < 1 || radius < 0 || !(alpha > 0f)) {
            throw new IllegalArgumentException("rows " + rows + " cols " + cols + " radius " + radius + " alpha " + alpha);
        }
        this.rows = rows;
        this.cols = cols;
        this.radius = radius;
        this.weight = weight;
        this.width = 2 * radius + 1; // engineering: diameter of the tap table
        this.tap = new float[width * width];
        this.span = new int[width];
        for (int dr = -radius; dr <= radius; dr++) {
            for (int dc = -radius; dc <= radius; dc++) {
                if (dr * dr + dc * dc <= radius * radius) {
                    tap[width * (dr + radius) + dc + radius] = (float) Math.exp(-(dr * dr + dc * dc) / (double) (alpha * alpha)); // eq 12 p. 805
                    span[dr + radius] = Math.max(span[dr + radius], Math.abs(dc));
                }
            }
        }
    }

    int radius() { return radius; }

    /** The tap of the full kernel at offset (dr, dc): {@code exp{-(dr^2 + dc^2) / alpha^2}}, 0 outside the disc. */
    float tap(int dr, int dc) { return tap[width * (dr + radius) + dc + radius]; }

    /** {@code dst = W * sum_{N_ij} src g / sum_{N_ij} g}. {@code src} and {@code dst} are row-major and distinct. */
    void apply(float[] src, float[] dst) {
        for (int r = 0; r < rows; r++) {
            int lo = Math.max(0, r - radius), hi = Math.min(rows - 1, r + radius);
            for (int c = 0; c < cols; c++) {
                float sum = 0f, norm = 0f;
                for (int rr = lo; rr <= hi; rr++) {
                    int dr = rr - r;
                    int sp = span[dr + radius];
                    int c0 = Math.max(0, c - sp), c1 = Math.min(cols - 1, c + sp);
                    int tapBase = width * (dr + radius) + radius - c;
                    int srcBase = rr * cols;
                    for (int cc = c0; cc <= c1; cc++) {
                        float g = tap[tapBase + cc];
                        sum += g * src[srcBase + cc];
                        norm += g;
                    }
                }
                dst[r * cols + c] = weight * (sum / norm);
            }
        }
    }
}
