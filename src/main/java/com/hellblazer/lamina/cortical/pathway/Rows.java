// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/**
 * The nonzero entries of a dense row-major matrix, row by row, in column order: the same terms in the same
 * order as a dense loop that skips zeros, with the skip done once at construction instead of per cell. The
 * column index is stored already multiplied by {@code scale} (the batch), so a product reads
 * {@code x[index[p] + b]}.
 */
final class Rows {

    final int[] start;
    final int[] index;
    final float[] value;

    /**
     * A sparse description's taps, the column index multiplied by {@code scale}. The weights are the description's own
     * array, so a write to {@link SparseRows#value()} reaches the next sum (kit record K60).
     */
    Rows(SparseRows s, int scale) {
        start = s.start().clone();
        index = new int[s.column().length];
        value = s.value(); // shared, not copied: a learning law writes SparseRows.value in place and the kernel reads it (K60)
        for (int p = 0; p < index.length; p++) {
            index[p] = s.column()[p] * scale;
        }
    }

    Rows(float[] dense, int rows, int cols, int scale) {
        start = new int[rows + 1];
        int n = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (dense[r * cols + c] != 0f) {
                    n++;
                }
            }
            start[r + 1] = n;
        }
        index = new int[n];
        value = new float[n];
        int p = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                float v = dense[r * cols + c];
                if (v != 0f) {
                    index[p] = c * scale;
                    value[p] = v;
                    p++;
                }
            }
        }
    }
}
