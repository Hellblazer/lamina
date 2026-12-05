// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.dyad.cortical.kernel;

/**
 * An output signal function as data (see {@link Kernels#signal}): threshold {@code gamma}, Hill exponent
 * {@code n} (0 for threshold-linear or identity), squared half-saturation {@code h2}, and whether the
 * thresholded argument is rectified.
 */
public record Signal(float gamma, int n, float h2, boolean rectify) {

    /** The identity w (no threshold, no rectification). */
    public static final Signal IDENTITY = new Signal(0f, 0, 0f, false);

    public Signal {
        if (n < 0) {
            throw new IllegalArgumentException("Hill exponent must be >= 0: " + n);
        }
        if (n > 0 && h2 <= 0f) {
            throw new IllegalArgumentException("Hill half-saturation squared must be > 0: " + h2);
        }
    }

    /** Threshold-linear {@code [w - gamma]+}. */
    public static Signal thresholdLinear(float gamma) {
        return new Signal(gamma, 0, 0f, true);
    }

    /** Hill {@code u^n / (h2 + u^n)} of {@code u = w - gamma}, rectified or not. */
    public static Signal hill(float gamma, int n, float h2, boolean rectify) {
        return new Signal(gamma, n, h2, rectify);
    }
}
