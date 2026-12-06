// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.layer;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.pathway.GateSet;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Modulatory;
import com.hellblazer.lamina.cortical.pathway.ModulatorySet;
import com.hellblazer.lamina.cortical.pathway.OffSurround;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.Surround;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.TermSet;

/**
 * The layer 6 role: a population driven bottom-up and top-down, with modulatory terms inside its excitation
 * and off-surrounds, either list possibly empty (cARTWORD F, eq 4, and Y, eq 13).
 */
public final class Layer6 implements Layer {

    private final int offset;
    private final int cells;
    private final Shunt shunt;
    private final RateGate rateGate;
    private final TermSet drives;
    private final ModulatorySet modulatory;
    private final Surround[] surround;
    private final GateSet gateSet;
    private final Habituated[] gates;

    /** An ungated population ({@link RateGate#none}). */
    public Layer6(int offset, int cells, Shunt shunt, Term[] drives, Modulatory[] modulatory, OffSurround[] surround,
                  Habituated[] gates) {
        this(offset, cells, shunt, drives, modulatory, surround, gates, RateGate.none(Source.cur(offset)));
    }

    public Layer6(int offset, int cells, Shunt shunt, Term[] drives, Modulatory[] modulatory, OffSurround[] surround,
                  Habituated[] gates, RateGate rateGate) {
        this.offset = offset;
        this.cells = cells;
        this.shunt = shunt;
        this.rateGate = rateGate;
        this.drives = new TermSet(drives);
        this.modulatory = new ModulatorySet(modulatory);
        this.surround = new Surround[surround.length];
        for (int s = 0; s < surround.length; s++) {
            this.surround[s] = new Surround(surround[s], this.drives);
        }
        this.gates = gates.clone();
        this.gateSet = new GateSet(gates);
    }

    @Override public int offset() { return offset; }

    @Override public int cells() { return cells; }

    @Override public Habituated[] gates() { return gates.clone(); }

    @Override
    public void step(float[][] table, float[] next, int batch, float dt) {
        float[] cur = table[Source.CUR];
        float[] driveValues = drives.values();
        float decay = shunt.decay(), ceiling = shunt.ceiling(), floor = shunt.floor(), scale = shunt.timeScale(), e = shunt.e();
        float[] gateTotal = table[rateGate.total().buffer()];
        int gateOff = rateGate.total().offset();
        float gateBias = rateGate.bias(), gateSlope = rateGate.slope();
        for (int i = 0; i < cells; i++) {
            for (int b = 0; b < batch; b++) {
                int base = i * batch + b;
                int k = offset + base;
                float x = cur[k];
                float p = drives.eval(table, base, i, b);
                p += modulatory.eval(table, Kernels.heaviside(x), base);
                float q = 0f;
                for (int s = 0; s < surround.length; s++) {
                    q += surround[s].eval(table, driveValues, base, i, b);
                }
                float g = gateBias + gateSlope * gateTotal[gateOff + b]; // K5: exactly 1 under RateGate.none
                float rate = g * (Kernels.shuntRate(x, decay, ceiling, floor, e, p, q) / scale);
                if (RateCheck.ON) {
                    RateCheck.check(rate, dt, offset, i, b);
                }
                next[k] = x + dt * rate;
                gateSet.update(table, next, base, dt);
            }
        }
    }
}
