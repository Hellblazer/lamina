// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

/**
 * Constants of the upper (item and chunk) area: Y (eq 13), X (eq 15), C^L (eq 17), and the readings that select
 * behaviour there.
 *
 * <p>{@link #published()} is the default: the equations as printed (p. 454) except for OR-6, OR-7 and
 * OR-8 below, where OR-8 takes the prose's form of eq 17's self term over the equation's, and the printed input amplitude ({@link CartwordProtocol#AMPLITUDE}, 0.1):
 * <ul>
 * <li>OR-8, eq 17's self-excitation as the prose (p. 455) writes it, {@code |J| f2([C^L_J]+) Z^L_J}, with the
 *     transmitter outside f2 ({@code chunkSelfGateOutside} true); the printed alternative is
 *     {@code |J| f2([C^L_J Z^L_J]+)}, the transmitter inside. The text supports the first. Measured on the capability
 *     tests (docs/cartword/capability/README.md, "The default reading") it is the one open reading that helps
 *     the paper's own claims (W2c 42 of 50 against 39 for the literal print; as revised 2026-12-12 the W2c comparison was a pass proportion over harness jitter, and the boundary holds past the paper's 100 ms at all three readings).
 * <li>OR-18, eq 19's habituative gate Z^L depleted by the raw {@code C^L_J} as printed ({@code chunkGateThresholded} false).
 * </ul>
 * {@link #readingA()} is the reading RDR-093 selected, fitted to the digitized figure traces: the same circuit with
 * OR-18 thresholded, Z^L depleted by {@code [C^L_J - gamma_L]+}, the pattern eqs 7 and 9 use, and the input amplitude
 * {@link CartwordProtocol#READING_A_AMPLITUDE} (OR-2, 0.05, fitted pulse by pulse to the digitized F traces). Both
 * were chosen to fit figures, which RDR-100 forbids as a ground for a default; the claim that each does worse than the print on the
 * paper's own claims did not survive the audit of 2026-12-12 (capability README, "The default reading"). A stays selectable as the recorded historical reading and is bit for bit what it was
 * (CartwordBitIdentityTest). {@link #printed()} is the literal print, OR-8's alternative included. OR-6 ({@code rectifyChunkSignals}) and
 * OR-7 ({@code maskingIncludesSelf}) are the same in all three: they were selected at the printed readings, and the flips that
 * perceive nothing (rectification off, or K = J included) are recorded from A and from the print.
 */
public record UpperParams(float decay, float ceiling, float e, float driveIY, float d, float eta, float surroundX,
                          float gammaL, float buGain, float chunkFloor, float chunkTimeScale, float f2Half2,
                          float gHalf2, float diagonalWeight, int hillExponent, boolean rectifyChunkSignals,
                          boolean maskingIncludesSelf, boolean chunkSelfGateOutside, boolean chunkGateThresholded) {

    /**
     * The default: constants as printed, with OR-8's prose self term (the transmitter outside f2) and OR-18 as printed (Z^L
     * depleted by the raw C^L); use it with {@link CartwordProtocol#AMPLITUDE}.
     */
    public static UpperParams published() {
        return build(false, true);
    }

    /**
     * Reading A, the figure-fitted reading of RDR-093 (OR-8 prose, OR-18 thresholded Z^L drive); use it with
     * {@link CartwordProtocol#READING_A_AMPLITUDE}. Bit for bit the circuit that was the default before 2026-12-12.
     */
    public static UpperParams readingA() {
        return build(true, true);
    }

    /** {@link #published()} with the printed alternative of OR-8 (f2([C Z]+)): the literal print, with {@link CartwordProtocol#PRINTED_AMPLITUDE}. */
    public static UpperParams printed() {
        return build(false, false);
    }

    private static UpperParams build(boolean thresholdedGate, boolean selfOutside) {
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
        true, // OR-6: chunk self and masking signals rectified, g([C]+) and the self signal f2([C]+); selected on Fig 3 at the printed readings
        false, // OR-7: masking sum over K != J
        selfOutside, // OR-8: self term |J| f2([C]+) Z^L as the prose writes it (printed: f2([C Z]+))
        thresholdedGate); // OR-18: Z^L (eq 19) depleted by [C - gamma_L]+ (reading A; printed: raw C^L)
    }
}
