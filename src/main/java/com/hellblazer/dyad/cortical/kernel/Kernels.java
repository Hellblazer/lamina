// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.dyad.cortical.kernel;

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
        return -decay * x + (ceiling - x) * p - (x + floor) * q;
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
     * Output signal {@code u = w - gamma}, rectified to {@code [u]+} when asked; then the identity when
     * {@code n == 0}, otherwise the Hill function {@code u^n / (h2 + u^n)} (f1, f2, g: eqs 5, 12, 20).
     */
    public static float signal(float w, Signal s) {
        float u = w - s.gamma();
        if (s.rectify() && u < 0f) {
            u = 0f;
        }
        int n = s.n();
        if (n == 0) {
            return u;
        }
        if (n == 2) { // engineering: Hill exponent 2 fast path, same value as the loop
            float u2 = u * u;
            return u2 / (s.h2() + u2);
        }
        float un = u;
        for (int k = 1; k < n; k++) {
            un *= u;
        }
        return un / (s.h2() + un);
    }
}
