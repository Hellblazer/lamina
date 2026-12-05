// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

/**
 * The cARTWORD list-chunk code: five items, seven chunks (five singletons, "1-2-3" and "1-4-5"), the
 * bottom-up weights W (items x chunks), the top-down weights M = W^T, and the masking kernel (OR-7: the sum
 * over K excludes K = J).
 */
public final class ChunkCode {

    public static final int ITEMS = 5; // eq 17 p. 455: five acoustic items
    public static final int CHUNKS = 7; // Fig 3 p. 448 (and Figs 5-7): five singletons and two list chunks

    private static final int[][] MEMBERS = {{0}, {1}, {2}, {3}, {4}, {0, 1, 2}, {0, 3, 4}}; // Fig 3 p. 448 and Fig 7 p. 451 captions: chunk 6 = 1-2-3, chunk 7 = 1-4-5

    private ChunkCode() {}

    /** Member items of chunk j (0-based). */
    public static int[] members(int j) {
        return MEMBERS[j].clone();
    }

    /** Member items of every chunk, chunk-major (0-based). */
    public static int[][] members() {
        int[][] m = new int[CHUNKS][];
        for (int j = 0; j < CHUNKS; j++) {
            m[j] = MEMBERS[j].clone();
        }
        return m;
    }

    /** |J| per chunk. */
    public static float[] sizes() {
        float[] s = new float[CHUNKS];
        for (int j = 0; j < CHUNKS; j++) {
            s[j] = MEMBERS[j].length;
        }
        return s;
    }

    /** W, row-major [item][chunk]. */
    public static float[] bottomUp(UpperParams p) {
        float[] w = new float[ITEMS * CHUNKS];
        for (int i = 0; i < ITEMS; i++) {
            w[i * CHUNKS + i] = p.diagonalWeight();
        }
        float[] list = {0.15f, 0.1f, 0.05f}; // eq 17 p. 455: list-chunk weights by item position
        for (int j = ITEMS; j < CHUNKS; j++) {
            for (int k = 0; k < MEMBERS[j].length; k++) {
                w[MEMBERS[j][k] * CHUNKS + j] = list[k];
            }
        }
        return w;
    }

    /** M = W^T, row-major [chunk][item]. */
    public static float[] topDown(UpperParams p) {
        float[] w = bottomUp(p);
        float[] m = new float[CHUNKS * ITEMS];
        for (int i = 0; i < ITEMS; i++) {
            for (int j = 0; j < CHUNKS; j++) {
                m[j * ITEMS + i] = w[i * CHUNKS + j];
            }
        }
        return m;
    }

    /**
     * Normalized dense masking kernel [J][K] = |K|(1 + |K∩J|) / Σ_K |K|(1 + |K∩J|), the sums over K != J
     * (diagonal 0) unless {@code includeSelf} (OR-7). Production uses the factored form from {@link #members()};
     * this kernel is the reference it is checked against.
     */
    public static float[] maskingKernel(boolean includeSelf) {
        float[] k = new float[CHUNKS * CHUNKS];
        for (int j = 0; j < CHUNKS; j++) {
            float den = 0f;
            float[] row = new float[CHUNKS];
            for (int c = 0; c < CHUNKS; c++) {
                if (c == j && !includeSelf) {
                    continue;
                }
                row[c] = MEMBERS[c].length * (1f + overlap(MEMBERS[c], MEMBERS[j]));
                den += row[c];
            }
            for (int c = 0; c < CHUNKS; c++) {
                k[j * CHUNKS + c] = row[c] / den;
            }
        }
        return k;
    }

    private static int overlap(int[] a, int[] b) {
        int n = 0;
        for (int x : a) {
            for (int y : b) {
                if (x == y) {
                    n++;
                }
            }
        }
        return n;
    }
}
