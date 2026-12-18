// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/**
 * A slow-weight law stepped by {@code AreaPair} between phase A and phase B of the unstaged step (kit record K60).
 * It reads the current slabs of both areas, as phase B does, and writes its weights in place.
 */
@FunctionalInterface
public interface LearningLaw {

    /**
     * One explicit Euler step of the weights from the current slabs.
     *
     * @param lowerCur the lower area's current slab
     * @param upperCur the upper area's current slab
     * @param dt       the step
     */
    void update(float[] lowerCur, float[] upperCur, float dt);

    /**
     * Creates a reusable checkpoint for one guarded AreaPair. Return null to leave the law's state outside
     * rollback. The pair calls this once at construction when the rate check is enabled.
     */
    default Checkpoint newCheckpoint() {
        return null;
    }

    interface Checkpoint {

        /** Saves the law's state without modifying it. All checkpoints are taken before any law update. */
        void save();

        /** Restores the saved state in place. This operation should not throw. */
        void restore();

        /** Allocates backup storage for the two arrays of a compensated weight slab. */
        static Checkpoint forWeights(float[] hi, float[] lo) {
            return new Checkpoint() {
                private final float[] savedHi = new float[hi.length];
                private final float[] savedLo = new float[lo.length];

                @Override
                public void save() {
                    System.arraycopy(hi, 0, savedHi, 0, hi.length);
                    System.arraycopy(lo, 0, savedLo, 0, lo.length);
                }

                @Override
                public void restore() {
                    System.arraycopy(savedHi, 0, hi, 0, hi.length);
                    System.arraycopy(savedLo, 0, lo, 0, lo.length);
                }
            };
        }
    }
}
