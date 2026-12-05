// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.layer;

/**
 * The shunting constants of one population: {@code timeScale * dx/dt = -decay x + (ceiling - x) P -
 * (x + floor) Q}.
 */
public record Shunt(float decay, float ceiling, float floor, float timeScale) {

    public Shunt {
        if (timeScale <= 0f) {
            throw new IllegalArgumentException("timeScale must be > 0: " + timeScale);
        }
    }
}
