// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/**
 * A weight matrix as a sparse description (K50): for each target row {@code j}, the taps
 * {@code start[j] .. start[j+1]} name a source column and its weight. Columns within a row are strictly
 * increasing, so a sum over the row adds its terms in the order a dense loop over sources would, skipping
 * zeros: a description and the dense matrix it was read from give the same sums, bit for bit.
 *
 * @param rows   targets
 * @param cols   sources
 * @param start  {@code rows + 1} offsets into {@code column} and {@code value}, from 0, nondecreasing
 * @param column source index of each tap, in {@code [0, cols)}
 * @param value  weight of each tap, nonzero (a dense loop skips a zero weight; a tap of 0 would add 0 x, which is
 *               NaN for an infinite x)
 */
public record SparseRows(int rows, int cols, int[] start, int[] column, float[] value) {

    public SparseRows {
        if (rows < 0 || cols < 0) {
            throw new IllegalArgumentException("shape " + rows + " x " + cols);
        }
        if (start.length != rows + 1 || start[0] != 0) {
            throw new IllegalArgumentException("start must have " + (rows + 1) + " entries from 0");
        }
        if (column.length != value.length || start[rows] != column.length) {
            throw new IllegalArgumentException("start ends at " + start[rows] + "; " + column.length + " columns, "
                                               + value.length + " values");
        }
        for (int j = 0; j < rows; j++) {
            if (start[j + 1] < start[j]) {
                throw new IllegalArgumentException("start decreases at row " + j);
            }
            for (int p = start[j]; p < start[j + 1]; p++) {
                if (column[p] < 0 || column[p] >= cols) {
                    throw new IllegalArgumentException("row " + j + " column " + column[p] + " outside " + cols);
                }
                if (value[p] == 0f) {
                    throw new IllegalArgumentException("row " + j + " tap " + p + " has weight 0");
                }
                if (p > start[j] && column[p] <= column[p - 1]) {
                    throw new IllegalArgumentException("row " + j + " columns not strictly increasing at " + p);
                }
            }
        }
    }

    /**
     * The description of a dense row-major {@code [source][target]} matrix, by target: each target's nonzero
     * weights in source order.
     */
    public static SparseRows fromDense(float[] weights, int nSrc, int nDst) {
        if (weights.length != nSrc * nDst) {
            throw new IllegalArgumentException("weights " + weights.length + " != " + nSrc + " x " + nDst);
        }
        int[] start = new int[nDst + 1];
        int n = 0;
        for (int j = 0; j < nDst; j++) {
            for (int i = 0; i < nSrc; i++) {
                if (weights[i * nDst + j] != 0f) {
                    n++;
                }
            }
            start[j + 1] = n;
        }
        int[] column = new int[n];
        float[] value = new float[n];
        int p = 0;
        for (int j = 0; j < nDst; j++) {
            for (int i = 0; i < nSrc; i++) {
                float v = weights[i * nDst + j];
                if (v != 0f) {
                    column[p] = i;
                    value[p++] = v;
                }
            }
        }
        return new SparseRows(nDst, nSrc, start, column, value);
    }
}
