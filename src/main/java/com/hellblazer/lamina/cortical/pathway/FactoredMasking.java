// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/**
 * Masking-field inhibition (eq 17, p. 455) computed from chunk membership instead of an explicit kernel.
 * With g_K the term at chunk K, the dense sum Σ_K g_K |K| (1 + |K∩J|) equals T + Σ_{i∈J} u_i, where
 * T = Σ_K g_K |K| and u_i = Σ_{K∋i} g_K |K|. When the sum excludes K = J (OR-7) the term g_J |J| (1 + |J|)
 * is subtracted. The normalizer D_J is the same sum with every g = 1, an exact integer. The cost is
 * O(chunks x items per chunk) per step instead of O(chunks^2).
 *
 * <p>The identity needs each chunk's items to be distinct, and every chunk to have at least one item; the
 * constructor checks both and keeps its own copy of the member lists.
 *
 * @param members     member items of each chunk; chunk count is {@code members.length}
 * @param items       number of items; every member is in [0, items)
 * @param includeSelf whether the sum over K includes K = J
 * @param out         per-member scratch offset of chunk 0's m (times batch, as for the other reductions)
 */
public record FactoredMasking(Term term, int[][] members, int items, boolean includeSelf, int out)
    implements Masking {

    public FactoredMasking {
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
        return new FactoredMaskPass(this, batch);
    }
}
