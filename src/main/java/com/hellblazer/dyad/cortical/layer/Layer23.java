// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.dyad.cortical.layer;

import com.hellblazer.dyad.cortical.kernel.Kernels;
import com.hellblazer.dyad.cortical.pathway.Driving;
import com.hellblazer.dyad.cortical.pathway.Habituated;
import com.hellblazer.dyad.cortical.pathway.Source;
import com.hellblazer.dyad.cortical.pathway.Terms;

/**
 * The layer 2/3 role: a population with drives (its own recurrent self-excitation among them), inhibitory
 * inputs against a floor, and a time scale (cARTWORD CI, eq 10, and the masking field CL, eq 17).
 */
public final class Layer23 implements Layer {

    private final int offset;
    private final int cells;
    private final Shunt shunt;
    private final Driving[] drives;
    private final Driving[] inhibition;
    private final Habituated[] gates;

    public Layer23(int offset, int cells, Shunt shunt, Driving[] drives, Driving[] inhibition, Habituated[] gates) {
        this.offset = offset;
        this.cells = cells;
        this.shunt = shunt;
        this.drives = drives.clone();
        this.inhibition = inhibition.clone();
        this.gates = gates.clone();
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
                float p = Terms.sum(drives, table, i, b, batch);
                float q = Terms.sum(inhibition, table, i, b, batch);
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
