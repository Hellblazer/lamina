// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/**
 * A phase-A masking-field inhibition m_J (eq 17, p. 455), in one of two forms that compute the same sum:
 * {@link DenseMasking} from an explicit kernel, and {@link FactoredMasking} from chunk membership; and
 * {@link SoftmaxMasking}, the same overlap weights pooled by a softmax over the competitors.
 */
public sealed interface Masking permits DenseMasking, FactoredMasking, SoftmaxMasking {

    /** The pass that runs this masking for a batch of {@code batch} members. */
    MaskingPass compile(int batch);
}
