// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import java.util.Arrays;

/**
 * A {@link SoftmaxMasking} compiled for a batch. Per member: the weights {@code e_K = e^{β g_K}} once per chunk;
 * one pass over chunk memberships accumulates {@code T = Σ|K| e_K}, {@code T' = Σ|K| e_K g_K} and the per-item
 * {@code u_i = Σ_{K∋i} |K| e_K}, {@code u'_i} likewise with g; one pass over chunks writes
 * {@code m_J = (T' + Σ_{i∈J} u'_i - s_J e_J g_J) / (T + Σ_{i∈J} u_i - s_J e_J)}, {@code s_J = |J|(1 + |J|)}.
 * Every sum is per member and nothing adds across the batch. The pool sums are accumulated in double: a sharp pool
 * has weights that differ by many orders of magnitude, and the self term is removed from sums it dominates. The
 * state and the written m are float.
 */
public final class SoftmaxMaskPass implements MaskingPass {

    private final TermSet set;
    private final int n;
    private final int items;
    private final int out;
    private final int batch;
    private final double beta;
    private final double[] size; // |K|
    private final double[] self; // |J| (1 + |J|)
    private final int[] memStart; // members of chunk j: memItem[memStart[j] .. memStart[j + 1])
    private final int[] memItem; // member item
    private final double[] e; // e^{beta g_K} of the member being run
    private final double[] u; // Σ_{K∋i} |K| e_K, per item, of the member being run
    private final double[] ug; // Σ_{K∋i} |K| e_K g_K

    public SoftmaxMaskPass(SoftmaxMasking m, int batch) {
        this.set = new TermSet(m.n(), m.term());
        this.n = m.n();
        this.items = m.items();
        this.out = m.out();
        this.batch = batch;
        this.beta = m.beta();
        int[][] members = m.members();
        this.size = new double[n];
        this.self = new double[n];
        this.memStart = new int[n + 1];
        for (int k = 0; k < n; k++) {
            int s = members[k].length;
            size[k] = s;
            self[k] = s * (1.0 + s);
            memStart[k + 1] = memStart[k] + s;
        }
        this.memItem = new int[memStart[n]];
        for (int k = 0; k < n; k++) {
            System.arraycopy(members[k], 0, memItem, memStart[k], members[k].length);
        }
        this.e = new double[n];
        this.u = new double[items];
        this.ug = new double[items];
    }

    /** Scratch the pass needs: the term per chunk and member. */
    @Override
    public int tmpSize() {
        return batch * n;
    }

    @Override
    public void run(float[][] table, float[] tmp) {
        set.fill(table, tmp, batch);
        float[] scratch = table[Source.SCRATCH];
        for (int b = 0; b < batch; b++) {
            Arrays.fill(u, 0.0);
            Arrays.fill(ug, 0.0);
            double t = 0.0, tg = 0.0;
            for (int k = 0; k < n; k++) {
                double g = tmp[k * batch + b];
                e[k] = Math.exp(beta * g);
                double w = size[k] * e[k];
                double wg = w * g;
                t += w;
                tg += wg;
                for (int p = memStart[k]; p < memStart[k + 1]; p++) {
                    u[memItem[p]] += w;
                    ug[memItem[p]] += wg;
                }
            }
            for (int j = 0; j < n; j++) {
                double den = t, num = tg;
                for (int p = memStart[j]; p < memStart[j + 1]; p++) {
                    den += u[memItem[p]];
                    num += ug[memItem[p]];
                }
                double ownW = self[j] * e[j];
                den -= ownW;
                num -= ownW * tmp[j * batch + b];
                scratch[out + j * batch + b] = (float) (num / den);
            }
        }
    }
}
