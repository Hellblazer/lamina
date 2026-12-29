// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

/**
 * Eq 1 (p. 009) on a dyadic time grid: the list's q-th item (0-based) is on during the step whose start
 * {@code t = n dt} lies in {@code [q (alpha + beta), q (alpha + beta) + alpha)}, one item at a time, with
 * amplitude 1. With {@code dt = 2^-k}, {@code k >= 2}, every pulse edge is a step start and every t is exact
 * in double, so the pulse covers exactly {@code alpha / dt} steps. This is the probe's {@code drive_on}.
 */
public final class Kg14Protocol {

    private Kg14Protocol() {}

    /** Whether dt is {@code 2^-k} with {@code k >= 2}. */
    public static boolean dyadic(double dt) {
        return dt > 0 && dt <= Kg14Params.ALPHA / 3 && dt == Math.scalb(1.0, Math.getExponent(dt)); // engineering: alpha / 3 = 2^-2, the coarsest grid holding every pulse edge
    }

    /** Steps to {@link Kg14Params#T_END} at dt. */
    public static int steps(double dt) {
        require(dt);
        return Math.toIntExact(Math.round(Kg14Params.T_END / dt));
    }

    /** The item the list drives at step n, or -1 between items and after the last. */
    public static int itemAt(int[] list, long n, double dt) {
        double t = n * dt;
        double period = (double) Kg14Params.ALPHA + Kg14Params.BETA;
        int q = (int) Math.floor(t / period);
        if (q < 0 || q >= list.length) {
            return -1;
        }
        return t < q * period + Kg14Params.ALPHA ? list[q] : -1;
    }

    /** The step at which the list's last pulse ends. */
    public static int lastPulseEnd(int[] list, double dt) {
        int lastItem = list.length - 1;
        return Math.toIntExact(Math.round((lastItem * ((double) Kg14Params.ALPHA + Kg14Params.BETA) + Kg14Params.ALPHA) / dt));
    }

    /** Write member b's column of the input buffer {@code [item][batch]} for step n. */
    public static void write(int[] list, long n, double dt, float[] input, int items, int b, int batch) {
        int on = itemAt(list, n, dt);
        for (int i = 0; i < items; i++) {
            input[i * batch + b] = i == on ? 1f : 0f;
        }
    }

    static void require(double dt) {
        if (!dyadic(dt)) {
            throw new IllegalArgumentException("dt must be 2^-k with k >= 2: " + dt);
        }
    }
}
