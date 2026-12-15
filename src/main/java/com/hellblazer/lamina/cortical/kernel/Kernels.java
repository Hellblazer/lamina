// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kernel;

/**
 * The shared rate equations of the laminar circuit, as pure static functions over floats.
 *
 * <p>{@link #shuntRate} (with its zero, {@link #shuntEquilibrium}) is the one owner of the shunting equation in this package (RDR-093 survey failure
 * 9: the equation hand-written at many sites with the floor sign drifting). Every layer calls it; a source
 * scan in the tests checks that no other main class writes the shunting form.
 */
public final class Kernels {

    private Kernels() {}

    /**
     * Shunting rate {@code -A x + (B - e x) P - (x + C) Q} (Grossberg & Kazerounian 2011, eq 3, p. 452, at
     * {@code e = 1}). {@code e} is the drive's saturation weight (kit record K51): {@code e = 1} is the
     * shunting form, bit for bit as before K51 ({@code 1.0f * x == x}); {@code e = 0} with {@code B = 1} is
     * additive in P (Raizada & Grossberg eqs 19 and 21; Kazerounian & Grossberg 2014 eqs 2 and 3).
     *
     * @param x       activity
     * @param decay   passive decay A
     * @param ceiling excitatory saturation B
     * @param floor   inhibitory saturation C (the activity is bounded below by -C)
     * @param e       1 (shunting) or 0 (additive drive)
     * @param p       total excitatory input
     * @param q       total inhibitory input
     */
    public static float shuntRate(float x, float decay, float ceiling, float floor, float e, float p, float q) {
        return -decay * x + (ceiling - e * x) * p - (x + floor) * q;
    }

    /**
     * The shunting rate's zero in x: {@code (ceiling P - floor Q) / (decay + e P + Q)} (kit record K55), the
     * equilibrium of {@link #shuntRate} at fixed P and Q. Kept beside it so the two cannot drift apart (RDR-093
     * survey failure 9). Raizada & Grossberg eqs 15 and 18, pp. 23-24, and eqs 22-23, p. 25.
     */
    public static float shuntEquilibrium(float decay, float ceiling, float floor, float e, float p, float q) {
        return (ceiling * p - floor * q) / (decay + e * p + q);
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

    /**
     * Hill function {@code u^n / (h2 + u^n)} of the thresholded argument u (f1, f2, g: eqs 5, 12, 20), for n of 1 or
     * more. At n = 0 it returns {@code u / (h2 + u)}, not u (RDR-104 Gap 2): a linear gate does not call it, as the
     * learning laws do not at n = 0 (K61), and the Hill pathway terms, {@code MotorParams} and {@code RankParams} refuse
     * n below 1. A new caller that passes an exponent from its own parameters must refuse n below 1 too;
     * {@code HillTimesGateTest} pins the n = 0 value.
     */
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
