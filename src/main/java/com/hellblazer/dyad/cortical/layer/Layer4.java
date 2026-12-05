// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.dyad.cortical.layer;

import com.hellblazer.dyad.cortical.kernel.Kernels;
import com.hellblazer.dyad.cortical.pathway.Driving;
import com.hellblazer.dyad.cortical.pathway.Habituated;
import com.hellblazer.dyad.cortical.pathway.OffSurround;
import com.hellblazer.dyad.cortical.pathway.Source;
import com.hellblazer.dyad.cortical.pathway.Terms;

/**
 * The layer 4 role: a population with on-centre drives and an off-surround (cARTWORD E, eq 8, and X, eq
 * 15). No modulatory term: layer 4 is driven, not primed.
 */
public final class Layer4 implements Layer {

    private final int offset;
    private final int cells;
    private final Shunt shunt;
    private final Driving[] drives;
    private final OffSurround surround;
    private final Habituated[] gates;
    private final int[] surroundSelf;
    private final float[] driveValues;

    public Layer4(int offset, int cells, Shunt shunt, Driving[] drives, OffSurround surround, Habituated[] gates) {
        this.offset = offset;
        this.cells = cells;
        this.shunt = shunt;
        this.drives = drives.clone();
        this.surround = surround;
        this.gates = gates.clone();
        this.surroundSelf = Terms.selfIndex(surround, this.drives);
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
                float q = Terms.surround(surround, surroundSelf, driveValues, table, i, b, batch);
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
