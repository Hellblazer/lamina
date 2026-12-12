// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import com.hellblazer.lamina.cortical.lightness.LightnessParams;

/**
 * The boundary signal of the lightness front end's own contrast (an interim input, departure F1 in
 * docs/fillingin/README.md): the strength of a boundary at each corner of four cells is the complement of the
 * gap-junction permeability of the horizontal-cell network (Hong and Grossberg 2004, eq A7) taken at the largest
 * luminance difference across that corner.
 *
 * <pre>
 *   P(d)   = 1 - 1 / (1 + exp(-(|d| - beta_p) / lambda_p))                             (A7)
 *   Delta  = max over the four neighbour pairs of the corner (a+0.5, b+0.5) of |S_pq - S_ij|
 *   Y_ab   = (E(Delta) - E(0)) / (1 - E(0)),   E(Delta) = 1 - P(Delta) = 1 / (1 + exp(-(Delta - beta_p) / lambda_p))
 * </pre>
 *
 * <p>E(0) is subtracted because 1 - P is 3.35e-4 even for equal cells (beta_p / lambda_p is 8), and the gate's nu of 10000
 * turns that into an eight-fold cut of every link; with it removed a flat region has Y = 0 and a step reaches 1. Nothing else
 * is removed. The first version subtracted a floor of 0.05 (a difference of about beta_p - 3 lambda_p) that had no derivation:
 * it cut Y to zero for every difference below 0.05 and left weak edges, whose S differs by 0.054 to 0.065 across the wall, with
 * a boundary sum of 0.05 to 0.2 where closed walls have 1.5 to 2.0 (docs/fillingin/README.md, "Where F1 misses").
 *
 * <p>The input is S, the retinally adapted signal of the front end ({@code LightnessFrontEnd.retinal()}), the signal
 * A7 reads. Y is in (0, 1): near zero where the four cells agree to within beta_p, one across a step of a few
 * beta_p. This is not the printed boundary of the surface stage, which is the layer 2/3 output of LAMINART; it is
 * the lightness stage's own edge signal, which the horizontal cells already use to cut the diffusion of the
 * retinal signal at a luminance edge. The boundary lattice is the half-offset one of {@link BoundaryGate}.
 * Allocates nothing.
 */
public final class LightnessBoundary {

    private final float beta, lambda;
    /** 1 - A7 at a difference of zero: the value removed so that equal cells have no boundary. */
    private final float baseline;
    private final int rows, cols;

    public LightnessBoundary(LightnessParams p, int rows, int cols) {
        this.beta = p.betaP();
        this.lambda = p.lambdaP();
        this.baseline = (float) (1.0 / (1.0 + Math.exp(beta / lambda))); // A7 at |dS| = 0, complemented
        this.rows = rows;
        this.cols = cols;
    }

    /**
     * Boundary strength for a largest neighbour difference {@code delta}: 1 - A7 less its value at zero, rescaled to
     * reach one, {@code ((1 - A7) - (1 - A7(0))) / (1 - (1 - A7(0)))}.
     */
    public float strength(float delta) {
        float edge = (float) (1.0 / (1.0 + Math.exp(-(delta - beta) / lambda))); // A7 (eq 7 p. 804), complemented
        return Math.max(0f, (edge - baseline) / (1f - baseline));
    }

    /** {@code y} of {@code (rows - 1) x (cols - 1)} corners from {@code s} of {@code rows x cols} cells. */
    public void compute(float[] s, float[] y) {
        int bc = cols - 1;
        for (int a = 0; a < rows - 1; a++) {
            for (int b = 0; b < bc; b++) {
                int top = a * cols + b, bottom = top + cols;
                float nw = s[top], ne = s[top + 1], sw = s[bottom], se = s[bottom + 1];
                float delta = Math.max(Math.max(Math.abs(nw - ne), Math.abs(sw - se)), Math.max(Math.abs(nw - sw), Math.abs(ne - se)));
                y[a * bc + b] = strength(delta);
            }
        }
    }
}
