// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.dyad.cortical.pathway;

/**
 * Phase-A masking-field inhibition, dense literal form (eq 17, p. 455):
 * {@code m_J = Σ_K kernel[J*n + K] * term(K)}, with {@code kernel[J*n+K] = |K|(1 + |K∩J|) / D_J} and
 * {@code D_J} the same sum without the signal. Self-inclusion is a property of the kernel: cARTWORD
 * excludes K = J (OR-7), so its diagonal is 0. The factored O(chunks x items) form is the first
 * performance phase (P1), admitted by equivalence to this one.
 */
public record Masking(Driving term, float[] kernel, int n, int out) {

    public Masking {
        if (kernel.length != n * n) {
            throw new IllegalArgumentException("kernel " + kernel.length + " != " + n + "^2");
        }
    }
}
