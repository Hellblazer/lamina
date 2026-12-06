// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

/**
 * One LIST PARSE circuit as data: the number of items, each chunk's member items, the frozen weights, and the
 * constants. Learning (eqs 6 and 8) is not ported (RDR-094 Step 2; kit record K4): {@code w} and {@code m}
 * are fixed arrays, copied at construction.
 *
 * @param items  number of item cells (layers 4 and 6)
 * @param chunks member items of each chunk, distinct, each in {@code [0, items)}
 * @param w      bottom-up weights {@code W_ij}, row-major {@code [item][chunk]}; zero off a chunk's members (refused
 *               otherwise: the kit sums every nonzero entry, the equation only the members)
 * @param m      top-down weights {@code M_ji}, row-major {@code [chunk][item]}
 * @param params constants and reading options
 */
public record ListParseDescription(int items, int[][] chunks, float[] w, float[] m, ListParseParams params) {

    public ListParseDescription {
        if (items < 1) {
            throw new IllegalArgumentException("items " + items);
        }
        if (chunks.length == 0) {
            throw new IllegalArgumentException("no chunks");
        }
        int[][] copy = new int[chunks.length][];
        for (int j = 0; j < chunks.length; j++) {
            int[] c = chunks[j].clone();
            if (c.length == 0) {
                throw new IllegalArgumentException("chunk " + j + " is empty");
            }
            boolean[] seen = new boolean[items];
            for (int i : c) {
                if (i < 0 || i >= items) {
                    throw new IllegalArgumentException("chunk " + j + " item " + i + " outside [0, " + items + ")");
                }
                if (seen[i]) {
                    throw new IllegalArgumentException("chunk " + j + " repeats item " + i);
                }
                seen[i] = true;
            }
            copy[j] = c;
        }
        chunks = copy;
        if (w.length != items * chunks.length || m.length != chunks.length * items) {
            throw new IllegalArgumentException("weights " + w.length + ", " + m.length + " for " + items + " items x "
                                               + chunks.length + " chunks");
        }
        w = w.clone();
        m = m.clone();
        for (int j = 0; j < chunks.length; j++) {
            boolean[] member = new boolean[items];
            for (int i : chunks[j]) {
                member[i] = true;
            }
            for (int i = 0; i < items; i++) {
                float v = w[i * chunks.length + j];
                if (!Float.isFinite(v) || (!member[i] && v != 0f)) {
                    throw new IllegalArgumentException("W[" + i + "][" + j + "] = " + v
                                                       + (member[i] ? "" : " off chunk " + j + "'s members"));
                }
            }
        }
        for (int q = 0; q < m.length; q++) {
            if (!Float.isFinite(m[q])) {
                throw new IllegalArgumentException("M[" + q + "] = " + m[q]);
            }
        }
    }

    /** Every W from a member item and every M at {@link ListParseParams#initialWeight()} (A.5). */
    public static ListParseDescription of(int items, int[][] chunks, ListParseParams params) {
        int n = chunks.length;
        float[] w = new float[items * n];
        float[] m = new float[n * items];
        for (int j = 0; j < n; j++) {
            for (int i : chunks[j]) {
                if (i >= 0 && i < items) {
                    w[i * n + j] = params.initialWeight();
                }
            }
        }
        java.util.Arrays.fill(m, params.initialWeight());
        return new ListParseDescription(items, chunks, w, m, params);
    }

    /** The Figure 13 field: chunk k connected to items 0..k. */
    public static ListParseDescription prefixes(int items, ListParseParams params) {
        int[][] c = new int[items][];
        for (int k = 0; k < items; k++) {
            c[k] = new int[k + 1];
            for (int i = 0; i <= k; i++) {
                c[k][i] = i;
            }
        }
        return of(items, c, params);
    }

    public int chunkCount() { return chunks.length; }

    /** A copy of the member lists. */
    @Override
    public int[][] chunks() {
        int[][] c = new int[chunks.length][];
        for (int j = 0; j < chunks.length; j++) {
            c[j] = chunks[j].clone();
        }
        return c;
    }

    @Override public float[] w() { return w.clone(); }

    @Override public float[] m() { return m.clone(); }

    /** J: the number of items chunk j is connected to. */
    public int chunkSize(int j) { return chunks[j].length; }

    /** K∧J: the number of items chunks j and k share. */
    public int overlap(int j, int k) {
        int n = 0;
        for (int a : chunks[j]) {
            for (int b : chunks[k]) {
                if (a == b) {
                    n++;
                }
            }
        }
        return n;
    }

    /** The masking denominator {@code Σ_k K(1 + K∧J)} of chunk j, over {@code k = j} only when self-inclusive. */
    public long maskingDenominator(int j) {
        long d = 0;
        for (int k = 0; k < chunks.length; k++) {
            if (k == j && !params.selfInhibition()) {
                continue;
            }
            d += (long) chunks[k].length * (1 + overlap(j, k));
        }
        return d;
    }
}
