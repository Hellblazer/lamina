// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.layer.RateCheck;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Source;

/**
 * The present position P of the trajectory generator (Grossberg &amp; Pearson 2008, A.7, eq 17), the integrator of the
 * Vector-Integration-To-Endpoint model: it moves toward the target at a rate the GO signal sets.
 *
 * <pre>
 *   dP_i/dt = [D_i]+ G
 * </pre>
 *
 * <p>No decay and no saturation, so it is not a shunting form and is written here, not through
 * {@link Kernels#shuntRate}. D is this area's variable at {@code dAt}; G is this area's scalar at {@code gAt}.
 */
public final class PresentPosition implements Layer {

    private final int offset;
    private final int cells;
    private final int dAt;
    private final int gAt;

    /**
     * @param offset slab offset of P (in floats: cell offset times batch)
     * @param dAt    slab offset of D in this area
     * @param gAt    slab offset of G in this area
     */
    public PresentPosition(int offset, int cells, int dAt, int gAt) {
        this.offset = offset;
        this.cells = cells;
        this.dAt = dAt;
        this.gAt = gAt;
    }

    @Override public int offset() { return offset; }

    @Override public int cells() { return cells; }

    @Override public Habituated[] gates() { return new Habituated[0]; }

    @Override
    public void step(float[][] table, float[] next, int batch, float dt) {
        float[] cur = table[Source.CUR];
        for (int i = 0; i < cells; i++) {
            for (int b = 0; b < batch; b++) {
                int base = i * batch + b;
                float rate = Kernels.rectified(cur[dAt + base], 0f, 0f) * cur[gAt + b];
                float position = cur[offset + base] + dt * rate;
                if (RateCheck.ON) {
                    RateCheck.check(rate, 0f, dt, 0f, offset, i, b);
                    if (!Float.isFinite(position)) {
                        throw new IllegalStateException("Euler step: nonfinite position " + position + " at offset "
                                                        + offset + " cell " + i + " member " + b);
                    }
                }
                next[offset + base] = position;
            }
        }
    }
}
