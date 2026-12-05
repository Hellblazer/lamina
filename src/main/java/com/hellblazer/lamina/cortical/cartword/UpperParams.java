// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

/** Constants of the upper (item and chunk) area: Y (eq 13), X (eq 15), C^L (eq 17). */
public record UpperParams(float decay, float ceiling, float e, float driveIY, float d, float eta, float surroundX,
                          float gammaL, float buGain, float chunkFloor, float chunkTimeScale, float f2Half2,
                          float gHalf2, float diagonalWeight, int hillExponent, boolean rectifyChunkSignals,
                          boolean maskingIncludesSelf) {

    public static UpperParams published() {
        return new UpperParams(
        0.1f, // eq 13 p. 454: passive decay of Y, X, C^L
        1f, // eq 13 p. 454: excitatory saturation of Y, X, C^L
        0.05f, // eq 13 p. 454: e, C^I -> Y, C^I -> X and Y -> X gain
        2f, // eq 13 p. 454: C^I -> Y and C^I -> X drive coefficient (2e)
        0.7f, // eq 13 p. 454: d, X -> Y feedback
        8f, // eq 13 p. 454: eta, top-down chunk -> Y priming
        1.25f, // eq 15 p. 454: X off-surround gain
        0.2f, // eq 6 p. 452: gamma_L, chunk output threshold (G, top-down)
        70f, // eq 17 p. 454: bottom-up gain, divided by |J|
        1f, // eq 17 p. 454: C^L inhibitory saturation (C^L + 1)
        0.5f, // eq 17 p. 454: C^L time constant
        1f, // eq 12 p. 453: f2 half-saturation squared
        0.04f, // eq 20 p. 455: g half-saturation squared (0.2^2)
        0.1f, // eq 17 p. 455: W_ii, item -> singleton chunk weight
        2, // eq 12 p. 453 and eq 20 p. 455: f2, g exponent
        true, // OR-6: chunk self and masking signals rectified, f2([C Z]+) and g([C]+)
        false); // OR-7: masking sum over K != J
    }
}
