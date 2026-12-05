// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.module;

/**
 * Two cortical areas joined by a {@link Projection}, and the one place the two-area step sequence is
 * written (RDR-093 survey failure 9: the bottom-up/top-down sequence hand-written at four sites). A step
 * binds each area to the other, runs phase A of both, phase B of both, then swaps both, so every derivative
 * reads one time point (simultaneous explicit Euler).
 */
public final class AreaPair {

    private final CorticalModule lower;
    private final CorticalModule upper;
    private final Projection projection;

    public AreaPair(CorticalModule lower, CorticalModule upper, Projection projection) {
        if (lower.batch() != upper.batch()) {
            throw new IllegalArgumentException("batch " + lower.batch() + " != " + upper.batch());
        }
        this.lower = lower;
        this.upper = upper;
        this.projection = projection;
    }

    public CorticalModule lower() { return lower; }

    public CorticalModule upper() { return upper; }

    public Projection projection() { return projection; }

    /** One step; {@code input} is the lower area's external input [cell][batch]. */
    public void step(float[] input, float dt) {
        lower.bind(upper, input);
        upper.bind(lower, input);
        lower.phaseA();
        upper.phaseA();
        lower.phaseB(dt);
        upper.phaseB(dt);
        lower.swap();
        upper.swap();
    }
}
