// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

/**
 * Constants of the upper (item and chunk) area: Y (eq 13), X (eq 15), C^L (eq 17), and the readings that select
 * behaviour there.
 *
 * <p>{@link #published()} is the production default, reading A (RDR-093 research 8): the circuit's constants as
 * printed, with three readings of the text that the printed equations leave open or contradict:
 * <ul>
 * <li>OR-2, the input amplitude 0.05 ({@link CartwordProtocol#AMPLITUDE}); the printed alternative 0.1 is read
 *     off the figures' input axes ({@link CartwordProtocol#PRINTED_AMPLITUDE}).
 * <li>OR-8, eq 17's self-excitation as the prose (p. 455) writes it, {@code |J| f2([C^L_J]+) Z^L_J}, with the
 *     transmitter outside f2 ({@code chunkSelfGateOutside} true); the printed alternative is
 *     {@code |J| f2([C^L_J Z^L_J]+)}, the transmitter inside.
 * <li>OR-18, eq 19's habituative gate Z^L depleted by {@code [C^L_J - gamma_L]+} ({@code chunkGateThresholded}
 *     true), the thresholded pattern eqs 7 and 9 use; the printed alternative is the raw {@code C^L_J}.
 * </ul>
 * {@link #printed()} selects the printed alternative of OR-8 and OR-18; with {@link CartwordProtocol#PRINTED_AMPLITUDE}
 * it is the printed reading of all three. OR-6 ({@code rectifyChunkSignals}) and OR-7 ({@code maskingIncludesSelf})
 * are unchanged by A: they were selected at the printed readings, and the flip tests that perceive nothing
 * (rectification off, or K = J included) are recorded from A only.
 */
public record UpperParams(float decay, float ceiling, float e, float driveIY, float d, float eta, float surroundX,
                          float gammaL, float buGain, float chunkFloor, float chunkTimeScale, float f2Half2,
                          float gHalf2, float diagonalWeight, int hillExponent, boolean rectifyChunkSignals,
                          boolean maskingIncludesSelf, boolean chunkSelfGateOutside, boolean chunkGateThresholded) {

    /** The production default: constants as printed, readings A (OR-8 prose self term, OR-18 thresholded Z^L drive). */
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
        true, // OR-6: chunk self and masking signals rectified, g([C]+) and the self signal f2([C]+) (reading A only; printed OR-8 has f2([C Z]+)); selected on Fig 3 at the printed readings
        false, // OR-7: masking sum over K != J
        true, // OR-8: self term |J| f2([C]+) Z^L as the prose writes it (printed: f2([C Z]+))
        true); // OR-18: Z^L (eq 19) depleted by [C^L - gamma_L]+ (printed: raw C^L)
    }

    /** {@link #published()} with the printed alternatives of OR-8 (f2([C Z]+)) and OR-18 (Z^L depleted by raw C^L). */
    public static UpperParams printed() {
        UpperParams u = published();
        return new UpperParams(u.decay, u.ceiling, u.e, u.driveIY, u.d, u.eta, u.surroundX, u.gammaL, u.buGain,
                               u.chunkFloor, u.chunkTimeScale, u.f2Half2, u.gHalf2, u.diagonalWeight, u.hillExponent,
                               u.rectifyChunkSignals, u.maskingIncludesSelf, false, false);
    }
}
