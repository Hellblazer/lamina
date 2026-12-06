// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.layer;

/**
 * Optional explicit-Euler stability guard, off unless {@code -Dlamina.cortical.rateCheck=true}: a step whose
 * {@code |rate * dt|} exceeds the bound, or is not a number, throws. A static final flag, so the check folds away when off.
 */
final class RateCheck {

    static final boolean ON = Boolean.getBoolean("lamina.cortical.rateCheck");
    static final float BOUND = 1.5f; // engineering: an Euler step that moves an activity by > 1.5 has left [-1, 1]

    private RateCheck() {}

    static void check(float rate, float dt, int offset, int i, int b) {
        if (!(Math.abs(rate * dt) <= BOUND)) { // NaN fails the comparison, so it throws too
            throw new IllegalStateException(
            "Euler step " + rate * dt + " at offset " + offset + " cell " + i + " member " + b);
        }
    }
}
