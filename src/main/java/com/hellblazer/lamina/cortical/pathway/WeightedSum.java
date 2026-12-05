// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/**
 * Phase-A reduction over another population: {@code scratch[out + j*B + b] = outCoef[j] * Σ_i term(i, b) *
 * weights[i * nDst + j]} (eq 13's top-down Σ_J f2([C_J - γ_L]+) M_Ji; eq 17's bottom-up
 * (70/|J|) Σ_i X_i W_iJ Z^XL_i).
 *
 * @param term    the source term, evaluated at source cell i (its gate, if any, in the reading module's slab)
 * @param weights dense weights, row-major [source cell][target cell]
 * @param outCoef per-target coefficient
 */
public record WeightedSum(Term term, float[] weights, float[] outCoef, int nSrc, int nDst, int out) {

    /** A sum with no per-target coefficient (1). */
    public WeightedSum(Term term, float[] weights, int nSrc, int nDst, int out) {
        this(term, weights, ones(nDst), nSrc, nDst, out);
    }

    private static float[] ones(int n) {
        float[] c = new float[n];
        java.util.Arrays.fill(c, 1f);
        return c;
    }

    public WeightedSum {
        if (weights.length != nSrc * nDst) {
            throw new IllegalArgumentException("weights " + weights.length + " != " + nSrc + " x " + nDst);
        }
        if (outCoef.length != nDst) {
            throw new IllegalArgumentException("outCoef length " + outCoef.length);
        }
    }
}
