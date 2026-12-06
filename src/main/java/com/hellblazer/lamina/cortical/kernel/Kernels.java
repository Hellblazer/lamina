// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kernel;

/**
 * The shared rate equations of the laminar circuit, as pure static functions over floats.
 *
 * <p>{@link #shuntRate} is the one owner of the shunting equation in this package (RDR-093 survey failure
 * 9: the equation hand-written at many sites with the floor sign drifting). Every layer calls it; a source
 * scan in the tests checks that no other main class writes the shunting form.
 */
public final class Kernels {

    private Kernels() {}

    /**
     * Shunting rate {@code -A x + (B - x) P - (x + C) Q} (Grossberg & Kazerounian 2011, eq 3, p. 452).
     *
     * @param x       activity
     * @param decay   passive decay A
     * @param ceiling excitatory saturation B
     * @param floor   inhibitory saturation C (the activity is bounded below by -C)
     * @param p       total excitatory input
     * @param q       total inhibitory input
     */
    public static float shuntRate(float x, float decay, float ceiling, float floor, float p, float q) {
        return shuntRate(x, decay, ceiling, floor, 1f, p, q);
    }

    /**
     * Shunting rate with the drive's saturation weight {@code e} (kit record K51):
     * {@code -A x + (B - e x) P - (x + C) Q}. {@code e = 1} is {@link #shuntRate(float, float, float, float,
     * float, float)} bit for bit ({@code 1.0f * x == x}); {@code e = 0} with {@code B = 1} is additive in P
     * (Raizada & Grossberg eqs 19 and 21; Kazerounian & Grossberg 2014 eqs 2 and 3).
     */
    public static float shuntRate(float x, float decay, float ceiling, float floor, float e, float p, float q) {
        return -decay * x + (ceiling - e * x) * p - (x + floor) * q;
    }

    /**
     * Habituative transmitter rate {@code eps (1 - z) - z (lambda s + mu s^2)} (eqs 7, 9, 11, 14, 16, 18,
     * 19, pp. 452-455).
     */
    public static float habituativeRate(float z, float s, float eps, float lambda, float mu) {
        return eps * (1f - z) - z * (lambda * s + mu * s * s);
    }

    /** Heaviside H(w) = 1 if w > 0, else 0 (eq 6, p. 452; eq 13, p. 454). Strict: H(0) = 0. */
    public static float heaviside(float w) {
        return w > 0f ? 1f : 0f;
    }

    /**
     * Thresholded argument {@code max(w - gamma, lo)}: {@code lo = 0} gives the rectified {@code [w - gamma]+},
     * {@code lo = -infinity} leaves {@code w - gamma} unrectified ({@link Signal#lowerBound}). One branch-free
     * form for both, so a signal's rectification is a number in an array, not a test in a loop.
     */
    public static float rectified(float w, float gamma, float lo) {
        float u = w - gamma;
        return u < lo ? lo : u;
    }

    /** Hill function {@code u^n / (h2 + u^n)} of the thresholded argument u (f1, f2, g: eqs 5, 12, 20). */
    public static float hill(float u, int n, float h2) {
        if (n == 2) { // engineering: Hill exponent 2 fast path, same value as the loop
            float u2 = u * u;
            return u2 / (h2 + u2);
        }
        float un = u;
        for (int k = 1; k < n; k++) {
            un *= u;
        }
        return un / (h2 + un);
    }
}
