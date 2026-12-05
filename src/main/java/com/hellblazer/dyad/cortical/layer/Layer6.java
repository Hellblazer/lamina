// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.dyad.cortical.layer;

import com.hellblazer.dyad.cortical.kernel.Kernels;
import com.hellblazer.dyad.cortical.pathway.Driving;
import com.hellblazer.dyad.cortical.pathway.Habituated;
import com.hellblazer.dyad.cortical.pathway.Modulatory;
import com.hellblazer.dyad.cortical.pathway.OffSurround;
import com.hellblazer.dyad.cortical.pathway.Source;
import com.hellblazer.dyad.cortical.pathway.Terms;

/**
 * The layer 6 role: a population driven bottom-up and top-down, with modulatory terms inside its excitation
 * and off-surrounds, either list possibly empty (cARTWORD F, eq 4, and Y, eq 13).
 */
public final class Layer6 implements Layer {

    private final int offset;
    private final int cells;
    private final Shunt shunt;
    private final Driving[] drives;
    private final Modulatory[] modulatory;
    private final OffSurround[] surround;
    private final Habituated[] gates;
    private final int[][] surroundSelf;
    private final float[] driveValues;

    public Layer6(int offset, int cells, Shunt shunt, Driving[] drives, Modulatory[] modulatory, OffSurround[] surround,
                  Habituated[] gates) {
        this.offset = offset;
        this.cells = cells;
        this.shunt = shunt;
        this.drives = drives.clone();
        this.modulatory = modulatory.clone();
        this.surround = surround.clone();
        this.gates = gates.clone();
        this.surroundSelf = new int[surround.length][];
        for (int s = 0; s < surround.length; s++) {
            surroundSelf[s] = Terms.selfIndex(surround[s], drives);
        }
        this.driveValues = new float[drives.length];
    }

    @Override public int offset() { return offset; }

    @Override public int cells() { return cells; }

    @Override public Habituated[] gates() { return gates.clone(); }

    @Override
    public void step(float[][] table, float[] next, int batch, float dt) {
        float[] cur = table[Source.CUR];
        for (int i = 0; i < cells; i++) {
            for (int b = 0; b < batch; b++) {
                int k = offset + i * batch + b;
                float x = cur[k];
                float p = Terms.evalAll(drives, table, i, b, batch, driveValues);
                for (Modulatory m : modulatory) {
                    p += m.coef() * Kernels.heaviside(x) * Terms.at(m.source(), table, i, b, batch);
                }
                float q = 0f;
                for (int s = 0; s < surround.length; s++) {
                    q += Terms.surround(surround[s], surroundSelf[s], driveValues, table, i, b, batch);
                }
                float rate = Kernels.shuntRate(x, shunt.decay(), shunt.ceiling(), shunt.floor(), p, q)
                             / shunt.timeScale();
                if (RateCheck.ON) {
                    RateCheck.check(rate, dt, offset, i, b);
                }
                next[k] = x + dt * rate;
                Terms.updateGates(gates, table, next, i, b, batch, dt);
            }
        }
    }
}
