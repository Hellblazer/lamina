// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.layer;

/**
 * The shunting constants of one population: {@code timeScale * dx/dt = -decay x + (ceiling - e x) P -
 * (x + floor) Q}.
 *
 * <p>{@code e} is 1 or 0 (kit record K51): 1 is the shunting form, 0 with ceiling 1 is the form additive in
 * its drive (Raizada & Grossberg eqs 19 and 21; Kazerounian & Grossberg 2014 eqs 2 and 3). It is a number
 * the kernel multiplies x by, not a branch; at 1 the step is the shunting form bit for bit, since
 * {@code 1.0f * x == x} exactly.
 */
public record Shunt(float decay, float ceiling, float floor, float timeScale, float e) {

    public Shunt {
        if (timeScale <= 0f) {
            throw new IllegalArgumentException("timeScale must be > 0: " + timeScale);
        }
        if (e != 0f && e != 1f) {
            throw new IllegalArgumentException("e must be 0 or 1: " + e);
        }
    }

    /** The shunting form, {@code e = 1}. */
    public Shunt(float decay, float ceiling, float floor, float timeScale) {
        this(decay, ceiling, floor, timeScale, 1f);
    }
}
