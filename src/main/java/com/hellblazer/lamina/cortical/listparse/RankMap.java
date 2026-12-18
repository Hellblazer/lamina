// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.layer.RateCheck;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Source;

/**
 * The rank map (Grossberg &amp; Repin 2003, SpaN, Appendix A.2, eqs A4 and A6): a line of nodes that turns the transient
 * count y into a position on a map, so that one node, the rank of the next item, is active between onsets. This is the
 * counting-cell population of lisTELOS (Silver et al. 2011, section 4.5, "updated algorithmically"), here an equation.
 *
 * <pre>
 *   s_r = ([y - T_r]+)^n / (beta^n + ([y - T_r]+)^n)                                 (A4, printed form)
 *   dp_r/dt = -D p_r + (1 - p_r) F s_r - (p_r + E) G s_{r+1}                          (A6, kernels reduced to one cell)
 * </pre>
 *
 * <p>Printed as written: the Hill sigmoid of the thresholded count with thresholds {@code T_r} rising linearly, and the
 * shunting on-center off-surround of A6 ({@link Kernels#shuntRate}, ceiling 1, floor E). Departures (see
 * {@link RankParams}): constant slopes beta_r, no normalisation (A5), and the Gaussian kernels F_ik and G_ik reduced to
 * the cell's own sigmoid (excitation) and the next node's sigmoid (inhibition). Node r is excited once the count has
 * reached r and quenched once it has reached r + 1, so after r onsets the one active cell is the cell of rank r + 1
 * (zero-based {@code r}).
 *
 * <p>The count y is the other area's scalar at {@code yAt}. Two passes over the cells per member: the sigmoids, then the
 * rates. No allocation after construction. One instance serves one circuit (the scratch is the instance's).
 */
public final class RankMap implements Layer {

    private final int offset;
    private final int cells;
    private final int yAt;
    private final RankParams params;
    private final float[] threshold;
    private final float h2;
    private final float[] sigmoid;

    /**
     * @param offset slab offset of p (in floats: cell offset times batch)
     * @param yAt    slab offset of the count y in the other area
     * @param batch  members per step; sizes the scratch
     */
    public RankMap(int offset, int cells, int yAt, int batch, RankParams params) {
        this.offset = offset;
        this.cells = cells;
        this.yAt = yAt;
        this.params = params;
        this.threshold = new float[cells];
        for (int r = 0; r < cells; r++) {
            threshold[r] = params.threshold(r);
        }
        this.h2 = params.sigmoidH2();
        this.sigmoid = new float[batch * (cells + 1)];
    }

    @Override public int offset() { return offset; }

    @Override public int cells() { return cells; }

    @Override public Habituated[] gates() { return new Habituated[0]; }

    /** Eq A4 for node r at count y. */
    float signal(int r, float y) {
        return Kernels.hill(Kernels.rectified(y, threshold[r], 0f), params.sigmoidN(), h2);
    }

    /** The map's rest state at count zero: the equilibrium of eq A6 with the sigmoids at y = 0, node r's value in {@code out[r]}. */
    void restState(float[] out) {
        for (int r = 0; r < cells; r++) {
            float on = signal(r, 0f);
            float off = r + 1 < cells ? signal(r + 1, 0f) : 0f;
            out[r] = Kernels.shuntEquilibrium(params.mapDecay(), 1f, params.mapFloor(), 1f, params.mapOnCenter() * on,
                                              params.mapOffSurround() * off);
        }
    }

    @Override
    public void step(float[][] table, float[] next, int batch, float dt) {
        float[] cur = table[Source.CUR];
        float[] other = table[Source.OTHER_CUR];
        for (int r = 0; r < cells; r++) {
            for (int b = 0; b < batch; b++) {
                sigmoid[r * batch + b] = signal(r, other[yAt + b]);
            }
        }
        for (int b = 0; b < batch; b++) {
            sigmoid[cells * batch + b] = 0f; // no node above the last
        }
        float decay = params.mapDecay(), floor = params.mapFloor();
        float onCenter = params.mapOnCenter(), offSurround = params.mapOffSurround();
        for (int r = 0; r < cells; r++) {
            for (int b = 0; b < batch; b++) {
                int base = r * batch + b;
                float p = cur[offset + base];
                float excite = onCenter * sigmoid[base];
                float inhibit = offSurround * sigmoid[base + batch];
                float rate = Kernels.shuntRate(p, decay, 1f, floor, 1f, excite, inhibit);
                if (RateCheck.ON) {
                    // The count supplies both drives independently of the rank activity p.
                    RateCheck.checkShunting(rate, decay + excite + inhibit, dt, 1f + floor, offset, r, b);
                }
                next[offset + base] = p + dt * rate;
            }
        }
    }
}
