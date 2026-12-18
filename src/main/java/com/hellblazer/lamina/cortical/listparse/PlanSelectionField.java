// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.layer.RateCheck;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Source;

/**
 * The plan selection field S (Grossberg &amp; Pearson 2008, A.6, eq 14): a winner-take-all recurrent field that selects
 * the most active motor plan once the rehearsal wave R opens it.
 *
 * <pre>
 *   dS_i/dt = -.1 S_i + (1 - S_i) ( [R]+ F_i + [S_i - .5]+ ) - 20 S_i sum_{k != i} [S_k - .5]+
 * </pre>
 *
 * <p>Printed as written: a {@link Kernels#shuntRate} with decay .1, ceiling 1 and floor 0; the excitation is the plan
 * cell F_i gated on by the positive rehearsal signal plus self-excitation above the .5 threshold; the inhibition is
 * 20 times the supra-threshold activity of every other selection cell (above {@code competitionFloor}, printed .5; a
 * lower floor is the engineered departure of {@link MotorParams}). A cell above .5 is the selected plan: it
 * inhibits its own plan cell through eq 9 (inhibition of return, {@link MotorPlanField}) and excites its target cell
 * through eq 15.
 *
 * <p>F is this area's variable at {@code fAt}; R is the other area's scalar at {@code rAt}. One pass over the cells
 * for the supra-threshold total, one for the rates. No allocation after construction.
 */
public final class PlanSelectionField implements Layer {

    private final int offset;
    private final int cells;
    private final int fAt;
    private final int rAt;
    private final float competitionFloor;
    private final float[] sumSupra;

    /**
     * @param offset slab offset of S (in floats: cell offset times batch)
     * @param fAt    slab offset of F in this area
     * @param rAt    slab offset of R in the other area
     * @param competitionFloor the activity above which a cell inhibits the others; printed {@link MotorParams#S_THRESHOLD}
     */
    public PlanSelectionField(int offset, int cells, int fAt, int rAt, int batch, float competitionFloor) {
        this.offset = offset;
        this.cells = cells;
        this.fAt = fAt;
        this.rAt = rAt;
        this.competitionFloor = competitionFloor;
        this.sumSupra = new float[batch];
    }

    @Override public int offset() { return offset; }

    @Override public int cells() { return cells; }

    @Override public Habituated[] gates() { return new Habituated[0]; }

    @Override
    public void step(float[][] table, float[] next, int batch, float dt) {
        float[] cur = table[Source.CUR];
        float[] other = table[Source.OTHER_CUR];
        java.util.Arrays.fill(sumSupra, 0f);
        for (int i = 0; i < cells; i++) {
            for (int b = 0; b < batch; b++) {
                sumSupra[b] += Kernels.rectified(cur[offset + i * batch + b], competitionFloor, 0f);
            }
        }
        for (int i = 0; i < cells; i++) {
            for (int b = 0; b < batch; b++) {
                int base = i * batch + b;
                float x = cur[offset + base];
                float supra = Kernels.rectified(x, MotorParams.S_THRESHOLD, 0f);
                float p = Kernels.rectified(other[rAt + b], 0f, 0f) * cur[fAt + base] + supra;
                float q = MotorParams.S_INHIBITION
                          * (sumSupra[b] - Kernels.rectified(x, competitionFloor, 0f));
                float rate = Kernels.shuntRate(x, MotorParams.S_DECAY, 1f, 0f, 1f, p, q);
                if (RateCheck.ON) {
                    // The inhibitory sum excludes this cell. At the excitation kink, use the larger left-hand decay.
                    float selfExciteSlope = x > MotorParams.S_THRESHOLD ? 1f - x : 0f;
                    float lambda = MotorParams.S_DECAY + p + q - selfExciteSlope;
                    RateCheck.check(rate, lambda, dt, 1f, offset, i, b);
                }
                next[offset + base] = x + dt * rate;
            }
        }
    }
}
