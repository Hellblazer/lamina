// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.layer;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.TermSet;

/**
 * A population held at its equilibrium instead of integrated (kit record K55): the rate of {@link Shunt},
 * {@code -decay x + (ceiling - e x) P - (x + floor) Q}, set to zero, {@code x = (ceiling P - floor Q) / (decay + e P +
 * Q)}, with P and Q read from the same term lists an integrated {@link Layer23} reads. Raizada & Grossberg's layer 6
 * (eq 15, p. 23) and layer 4 pyramids (eq 18, p. 24) in V1, and eqs 22-23 in V2 (p. 25).
 *
 * <p>A separate class rather than a flag on the integrated layers: the integrated step is untouched, bit for bit,
 * and no branch enters its cell loop. It carries no habituative gate and takes no {@code RateGate} (kit-K5): an
 * equilibrium has no rate to gate, so a gate cannot be passed. The time scale and dt do not enter. The closed form
 * is {@link Kernels#shuntEquilibrium}. The denominator is at least {@code decay > 0} when P and Q are nonnegative.
 * In LAMINART's eqs 15, 18, 22 and 23 they are: every term is a rectified signal, the attention Gaussian, the
 * complex-cell C (a sum of rectified terms), x (itself an equilibrium of nonnegative P), or the Hill of eq 18 and
 * 23, nonnegative for any argument only because its exponent 6 is even. y and z can go negative (floors 1 and psi)
 * and no equilibrium population reads them linearly. With {@code -Dlamina.cortical.rateCheck=true} a denominator at
 * or below 0 or a non-finite result throws. Evaluation order among equilibrium populations is derived from the term graph by
 * the staged step ({@code AreaPair}, K57, RDR-095 Phase 1 Step 6): x_V2, x_V1, y_V2, y_V1 for LAMINART.
 */
public final class EquilibriumLayer implements Layer {

    private final int offset;
    private final int cells;
    private final Shunt shunt;
    private final TermSet drives;
    private final TermSet[] inhibition;
    private final Term[] reads;

    public EquilibriumLayer(int offset, int cells, Shunt shunt, Term[] drives, Term[] inhibition) {
        if (!(shunt.decay() > 0f)) {
            throw new IllegalArgumentException("an equilibrium population needs decay > 0: " + shunt.decay());
        }
        this.offset = offset;
        this.cells = cells;
        this.shunt = shunt;
        this.drives = new TermSet(cells, drives);
        this.inhibition = TermSet.ofAny(cells, inhibition);
        this.reads = new Term[drives.length + inhibition.length];
        System.arraycopy(drives, 0, reads, 0, drives.length);
        System.arraycopy(inhibition, 0, reads, drives.length, inhibition.length);
    }

    /** Every term the population reads, drives then inhibition (a copy): the staged step derives its order from them. */
    public Term[] terms() { return reads.clone(); }

    @Override public int offset() { return offset; }

    @Override public int cells() { return cells; }

    @Override public Habituated[] gates() { return new Habituated[0]; }

    @Override
    public void step(float[][] table, float[] next, int batch, float dt) {
        float decay = shunt.decay(), ceiling = shunt.ceiling(), floor = shunt.floor(), e = shunt.e();
        for (int i = 0; i < cells; i++) {
            for (int b = 0; b < batch; b++) {
                int base = i * batch + b;
                float p = drives.eval(table, base, i, b);
                float q = 0f;
                for (int t = 0; t < inhibition.length; t++) {
                    q += inhibition[t].eval(table, base, i, b);
                }
                float x = Kernels.shuntEquilibrium(decay, ceiling, floor, e, p, q);
                if (RateCheck.ON && !(decay + e * p + q > 0f && Float.isFinite(x))) {
                    throw new IllegalStateException("equilibrium denominator " + (decay + e * p + q) + " at offset " + offset + " cell " + i
                                                    + " member " + b);
                }
                next[offset + base] = x;
            }
        }
    }
}
