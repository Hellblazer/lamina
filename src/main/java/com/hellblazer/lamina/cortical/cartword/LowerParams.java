// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

/** Constants of the lower (acoustic item) area: F (eq 4), E (eq 8), C^I (eq 10). */
public record LowerParams(float decay, float ceiling, float b, float e, float gammaI, float gammaY, float gammaF,
                          float topDownGain, float surroundF, float driveCI, float psi, float f1Half2,
                          float f2Half2, int hillExponent) {

    public static LowerParams published() {
        return new LowerParams(
        0.1f, // eq 4 p. 452: passive decay of F, E, C^I
        1f, // eq 4 p. 452: excitatory saturation of F, E, C^I
        0.2f, // eq 4 p. 452: b, E -> F feedback
        0.05f, // eq 8 p. 453: e, input and F -> E gain and E surround
        0.5f, // eq 4 p. 452: gamma_I, C^I output threshold
        0.5f, // eq 4 p. 452: gamma_Y, Y output threshold
        0.65f, // eq 9 p. 453: gamma_F, F output threshold to Z^FE
        3f, // eq 4 p. 452: top-down Y -> F gain
        4f, // eq 4 p. 452: C^I -> F off-surround gain
        2f, // eq 10 p. 453: E -> C^I drive (2 E_i, no e; transcription section 7)
        0.125f, // eq 10 p. 453: Psi, C^I recurrent self-excitation
        1e-4f, // eq 5 p. 452: f1 half-saturation squared (0.01^2)
        1f, // eq 12 p. 453: f2 half-saturation squared
        2); // eq 5 p. 452 and eq 12 p. 453: f1, f2 exponent
    }
}
