// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.layer;

/**
 * One population's phase-B step: read the module's buffer table, write the population's next state (and
 * the gates it owns) into {@code next}. One call per layer per step; the cell loop is inside.
 */
public interface Layer {

    /** Offset of the population's activity in its module's slab. */
    int offset();

    /** Number of cells. */
    int cells();

    /** The gates this layer updates (a copy); with {@link #offset} and {@link #cells}, its whole write set. */
    com.hellblazer.lamina.cortical.pathway.Habituated[] gates();

    void step(float[][] table, float[] next, int batch, float dt);
}
