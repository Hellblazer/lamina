// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/**
 * Phase-A reduction over another population: {@code scratch[out + j*B + b] = outCoef[j] * Σ_i term(i, b) *
 * w_ij} (eq 13's top-down Σ_J f2([C_J - γ_L]+) M_Ji; eq 17's bottom-up (70/|J|) Σ_i X_i W_iJ Z^XL_i). The
 * weights are a sparse description by target (K50); a dense matrix is read into one.
 *
 * @param term     the source term, evaluated at source cell i (its gate, if any, in the reading module's slab)
 * @param byTarget the weights, target j's taps over source cells
 * @param outCoef  per-target coefficient
 * @param out      scratch offset of the sum
 */
public record WeightedSum(Term term, SparseRows byTarget, float[] outCoef, int out) {

    public WeightedSum {
        if (outCoef.length != byTarget.rows()) {
            throw new IllegalArgumentException("outCoef length " + outCoef.length + " != " + byTarget.rows());
        }
    }

    /** A sparse sum with no per-target coefficient (1). */
    public WeightedSum(Term term, SparseRows byTarget, int out) {
        this(term, byTarget, ones(byTarget.rows()), out);
    }

    /** Dense weights, row-major [source cell][target cell]. */
    public WeightedSum(Term term, float[] weights, float[] outCoef, int nSrc, int nDst, int out) {
        this(term, SparseRows.fromDense(weights, nSrc, nDst), outCoef, out);
    }

    /** Dense weights with no per-target coefficient (1). */
    public WeightedSum(Term term, float[] weights, int nSrc, int nDst, int out) {
        this(term, SparseRows.fromDense(weights, nSrc, nDst), ones(nDst), out);
    }

    public int nSrc() { return byTarget.cols(); }

    public int nDst() { return byTarget.rows(); }

    private static float[] ones(int n) {
        float[] c = new float[n];
        java.util.Arrays.fill(c, 1f);
        return c;
    }
}
