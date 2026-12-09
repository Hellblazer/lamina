// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/**
 * A slow-weight law stepped by {@code AreaPair} between phase A and phase B of the unstaged step (kit record K60).
 * It reads the current slabs of both areas, as phase B does, and writes its weights in place.
 */
public interface LearningLaw {

    /**
     * One explicit Euler step of the weights from the current slabs.
     *
     * @param lowerCur the lower area's current slab
     * @param upperCur the upper area's current slab
     * @param dt       the step
     */
    void update(float[] lowerCur, float[] upperCur, float dt);
}
