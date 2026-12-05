// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/**
 * Phase-A masking-field inhibition, dense literal form (eq 17, p. 455), for any kernel:
 * {@code m_J = Σ_K kernel[J*n + K] * term(K)}, with {@code kernel[J*n+K] = |K|(1 + |K∩J|) / D_J} and
 * {@code D_J} the same sum without the signal. Self-inclusion is a property of the kernel: cARTWORD
 * excludes K = J (OR-7), so its diagonal is 0. O(n^2) per step; {@link FactoredMasking} computes the same
 * sum from chunk membership and is checked against this form.
 */
public record DenseMasking(Term term, float[] kernel, int n, int out) implements Masking {

    @Override
    public MaskingPass compile(int batch) {
        return new MaskPass(this, batch);
    }

    public DenseMasking {
        if (kernel.length != n * n) {
            throw new IllegalArgumentException("kernel " + kernel.length + " != " + n + "^2");
        }
    }
}
