// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import java.util.Arrays;

/**
 * A {@link FactoredMasking} compiled for a batch. Per step: the term into {@code tmp} once per (chunk,
 * member); then, for each member, one pass over chunk memberships accumulates T and u_i, and one pass over
 * chunks writes m_J = (T + Σ_{i∈J} u_i - s_J g_J) / D_J. Every sum is per member: nothing adds across the
 * batch.
 *
 * <p>When K = J is excluded, m_J is a sum that includes g_J's own contribution minus that contribution, so
 * with only chunk J active it is a rounding residue of order 2^-24 s_J g_J / D_J rather than the dense
 * form's exact 0; the residue is inside the equivalence bound and may have either sign.
 *
 * <p>The u_i accumulators are the pass's own buffer, not part of {@code tmp}: in {@code tmp} their stores
 * may alias the term values, the JIT then reloads those on every member, and the pass ran 1.3x slower
 * (JMH, RDR-093 P1). Like every compiled pass it belongs to one module and runs on one thread at a time.
 */
public final class FactoredMaskPass implements MaskingPass {

    private final TermSet set;
    private final int n;
    private final int items;
    private final int out;
    private final int batch;
    private final float[] size; // |K|
    private final float[] self; // |J| (1 + |J|) if K = J is excluded, else 0
    private final float[] invD; // 1 / D_J
    private final int[] memStart; // members of chunk j: memItem[memStart[j] .. memStart[j + 1])
    private final int[] memItem; // member item times batch
    private final float[] u; // u_i per member, [item][batch]; separate from tmp so its stores cannot alias the signals

    public FactoredMaskPass(FactoredMasking m, int batch) {
        this.set = new TermSet(m.n(), m.term());
        this.n = m.n();
        this.items = m.items();
        this.out = m.out();
        this.batch = batch;
        int[][] members = m.members();
        this.size = new float[n];
        this.self = new float[n];
        this.invD = new float[n];
        this.memStart = new int[n + 1];
        double[] fixed = m.normalizer();
        long total = 0; // Σ_K |K|
        long[] cover = new long[items]; // Σ_{K∋i} |K|
        for (int k = 0; k < n; k++) {
            int s = members[k].length;
            size[k] = s;
            total += s;
            for (int i : members[k]) {
                cover[i] += s;
            }
            memStart[k + 1] = memStart[k] + s;
        }
        this.memItem = new int[memStart[n]];
        this.u = new float[items * batch];
        for (int j = 0; j < n; j++) {
            long s = members[j].length;
            long d = total;
            for (int p = 0; p < members[j].length; p++) {
                int i = members[j][p];
                memItem[memStart[j] + p] = i * batch;
                d += cover[i];
            }
            if (!m.includeSelf()) {
                d -= s * (1 + s);
                self[j] = s * (1 + s);
            }
            if (fixed == null && d <= 0) {
                throw new IllegalArgumentException("chunk " + j + ": masking normalizer D_J = " + d);
            }
            invD[j] = fixed == null ? (float) (1.0 / d) : (float) (1.0 / fixed[j]);
        }
    }

    /** Scratch the pass needs: the term per chunk and u per item, each per member. */
    @Override
    public int tmpSize() {
        return batch * n;
    }

    /**
     * Members outermost: each member's T and u are complete before its m is written, and the membership
     * loops carry no batch loop inside them (at B = 1 a one-trip inner loop per membership costs more than
     * the add it wraps).
     */
    @Override
    public void run(float[][] table, float[] tmp) {
        set.fill(table, tmp, batch);
        float[] u = this.u;
        Arrays.fill(u, 0f);
        float[] scratch = table[Source.SCRATCH];
        for (int b = 0; b < batch; b++) {
            float t = 0f;
            for (int k = 0; k < n; k++) {
                float v = size[k] * tmp[k * batch + b];
                t += v;
                for (int p = memStart[k]; p < memStart[k + 1]; p++) {
                    u[memItem[p] + b] += v;
                }
            }
            for (int j = 0; j < n; j++) {
                float acc = t;
                for (int p = memStart[j]; p < memStart[j + 1]; p++) {
                    acc += u[memItem[p] + b];
                }
                acc -= self[j] * tmp[j * batch + b];
                scratch[out + j * batch + b] = acc * invD[j];
            }
        }
    }
}
