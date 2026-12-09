// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/** A {@link Masking} compiled for a batch; run once per step in phase A. */
public sealed interface MaskingPass permits MaskPass, FactoredMaskPass, SoftmaxMaskPass {

    /** Scratch the pass needs, in floats. */
    int tmpSize();

    /** Write m_J for every chunk and member into the module's scratch. */
    void run(float[][] table, float[] tmp);
}
