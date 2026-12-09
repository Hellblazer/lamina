// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/**
 * Masking-field inhibition pooled by a softmax over the competing chunks, computed from chunk membership as
 * {@link FactoredMasking} is. With g_K the term at chunk K, {@code ω_JK = |K|(1 + |K∩J|)} the printed overlap
 * weight (eq 17, p. 455) and {@code β} an inverse temperature,
 *
 * <pre>m_J = Σ_{K≠J} ω_JK e^{β g_K} g_K / Σ_{K≠J} ω_JK e^{β g_K}</pre>
 *
 * a divisive normalization (Carandini and Heeger 2011, Nat Rev Neurosci 13:51, the form
 * {@code R = d / (σ + Σ w d)}) of the off-surround by a softmax-weighted pool: each competitor's weight is its
 * overlap weight times {@code e^{β g_K}}, the retrieval weight of a modern Hopfield network (Ramsauer et al.
 * 2020, "Hopfield Networks is All You Need", the update {@code softmax(β X^T ξ)}). At {@code β = 0} the pool
 * is the printed arithmetic mean over K ≠ J; as β grows it tends to the largest g among the overlapping
 * competitors, weighted by overlap, so one strongly active competitor is not diluted by the silent ones. The
 * sum excludes K = J: with a sharp pool a chunk's own g would be the pool and the chunk would inhibit itself.
 *
 * <p>The sums over K factor as in {@link FactoredMasking}: {@code Σ_K ω_JK x_K = Σ_K |K| x_K + Σ_{i∈J} Σ_{K∋i}
 * |K| x_K}, once for {@code x = e^{βg}} and once for {@code x = e^{βg} g}.
 *
 * @param term    the signal g_K, per chunk
 * @param members member items of each chunk; chunk count is {@code members.length}
 * @param items   number of items; every member is in [0, items)
 * @param beta    inverse temperature, finite and not negative
 * @param out     per-member scratch offset of chunk 0's m (times batch, as for the other reductions)
 */
public record SoftmaxMasking(Term term, int[][] members, int items, double beta, int out) implements Masking {

    public SoftmaxMasking {
        if (!(beta >= 0) || !Double.isFinite(beta)) {
            throw new IllegalArgumentException("beta " + beta);
        }
        if (members.length < 2) { // engineering: a pool excluding K = J needs a competitor
            throw new IllegalArgumentException("a pool over " + members.length + " chunk needs a competitor");
        }
        members = members.clone();
        for (int j = 0; j < members.length; j++) {
            int[] m = members[j].clone();
            if (m.length == 0) {
                throw new IllegalArgumentException("chunk " + j + " has no items");
            }
            boolean[] seen = new boolean[items];
            for (int i : m) {
                if (i < 0 || i >= items) {
                    throw new IllegalArgumentException("chunk " + j + " item " + i + " outside [0, " + items + ")");
                }
                if (seen[i]) {
                    throw new IllegalArgumentException("chunk " + j + " repeats item " + i);
                }
                seen[i] = true;
            }
            members[j] = m;
        }
    }

    /** A copy of the member lists. */
    @Override
    public int[][] members() {
        int[][] c = new int[members.length][];
        for (int j = 0; j < members.length; j++) {
            c[j] = members[j].clone();
        }
        return c;
    }

    /** Chunk count. */
    public int n() {
        return members.length;
    }

    @Override
    public MaskingPass compile(int batch) {
        return new SoftmaxMaskPass(this, batch);
    }
}
