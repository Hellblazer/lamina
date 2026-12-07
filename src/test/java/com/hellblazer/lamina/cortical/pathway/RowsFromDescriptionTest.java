// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * K50 (RDR-095 Phase 1 Step 2): a {@link WeightedSum} built from a sparse description, compiled by
 * {@link SumPass}, against an FP64 dense matrix product of the same weights.
 *
 * <p>The tolerance is the Phase 0 Step 3 FP32 tolerance, {@value #TOLERANCE} relative (T2 dyad_rdr/095-phase0).
 * It is a trajectory tolerance applied here to a one-step product, so the test has to show it can see a wrong
 * description: every tap in these fixtures contributes at least {@value #MIN_SHARE} of its target's sum, and
 * the mutation tests drop the smallest tap, or double it, and require the comparison to fail. A tolerance that
 * passed those mutations would pass nothing worth passing.
 */
class RowsFromDescriptionTest {

    static final double TOLERANCE = 7.52e-4;
    static final double MIN_SHARE = 2e-3; // above the tolerance, so one tap off moves its target past it
    static final int BATCH = 2;

    // a 3-cell lattice, literal rows: target j reads sources column[start[j] .. start[j+1])
    static final int[] START = {0, 2, 5, 6};
    static final int[] COLUMN = {0, 2, 0, 1, 2, 1};
    static final float[] VALUE = {0.5f, 0.25f, 0.125f, 1.0f, 0.375f, 0.75f};
    // the same matrix, dense [source][target]
    static final float[][] DENSE = {{0.5f, 0.125f, 0f}, {0f, 1.0f, 0.75f}, {0.25f, 0.375f, 0f}};

    static float[] sources(int n, long seed) {
        float[] x = new float[n * BATCH];
        long s = seed;
        for (int k = 0; k < x.length; k++) {
            s = s * 6364136223846793005L + 1442695040888963407L;
            x[k] = 0.25f + 0.75f * ((s >>> 40) / (float) (1L << 24)); // in [0.25, 1): every tap counts
        }
        return x;
    }

    static float[] run(WeightedSum w, float[] x) {
        var pass = new SumPass(w, BATCH);
        float[][] table = new float[Source.TABLE_SIZE][];
        table[Source.CUR] = x;
        table[Source.SCRATCH] = new float[w.nDst() * BATCH];
        pass.run(table, new float[pass.tmpSize()]);
        return table[Source.SCRATCH];
    }

    static double[] dense(float[][] w, int nSrc, int nDst, float[] x) {
        double[] y = new double[nDst * BATCH];
        for (int j = 0; j < nDst; j++) {
            for (int b = 0; b < BATCH; b++) {
                double acc = 0;
                for (int i = 0; i < nSrc; i++) {
                    acc += (double) w[i][j] * x[i * BATCH + b];
                }
                y[j * BATCH + b] = acc;
            }
        }
        return y;
    }

    /** The largest relative difference, |got - ref| / |ref|; every reference here is well away from 0. */
    static double worst(float[] got, double[] ref) {
        double e = 0;
        for (int k = 0; k < ref.length; k++) {
            e = Math.max(e, Math.abs(got[k] - ref[k]) / Math.abs(ref[k]));
        }
        return e;
    }

    static WeightedSum sum(SparseRows rows) {
        return new WeightedSum(new Linear(1f, Source.cur(0)), rows, 0);
    }

    /** Smallest tap of the description: its index p. */
    static int smallest(SparseRows r) {
        int p = 0;
        for (int k = 1; k < r.value().length; k++) {
            if (r.value()[k] < r.value()[p]) {
                p = k;
            }
        }
        return p;
    }

    static SparseRows dropTap(SparseRows r, int p) {
        int[] start = r.start().clone();
        for (int j = 0; j < r.rows(); j++) {
            if (start[j + 1] > p) {
                start[j + 1]--;
            }
        }
        int[] col = new int[r.column().length - 1];
        float[] val = new float[col.length];
        for (int k = 0, q = 0; k < r.column().length; k++) {
            if (k != p) {
                col[q] = r.column()[k];
                val[q++] = r.value()[k];
            }
        }
        return new SparseRows(r.rows(), r.cols(), start, col, val);
    }

    static SparseRows scaleTap(SparseRows r, int p, float f) {
        float[] val = r.value().clone();
        val[p] *= f;
        return new SparseRows(r.rows(), r.cols(), r.start(), r.column(), val);
    }

    @Test
    void literalDescriptionEqualsTheDenseProduct() {
        var rows = new SparseRows(3, 3, START, COLUMN, VALUE);
        float[] x = sources(3, 11);
        double e = worst(run(sum(rows), x), dense(DENSE, 3, 3, x));
        assertTrue(e <= TOLERANCE, "relative error " + e);
    }

    @Test
    void literalDescriptionWithItsSmallestTapDroppedOrDoubledFails() {
        var rows = new SparseRows(3, 3, START, COLUMN, VALUE);
        float[] x = sources(3, 11);
        double[] ref = dense(DENSE, 3, 3, x);
        int p = smallest(rows);
        double dropped = worst(run(sum(dropTap(rows, p)), x), ref);
        double doubled = worst(run(sum(scaleTap(rows, p, 2f)), x), ref);
        assertTrue(dropped > TOLERANCE, "dropping tap " + p + " gives " + dropped);
        assertTrue(doubled > TOLERANCE, "doubling tap " + p + " gives " + doubled);
    }

    // A 3 by 4 lattice with two orientations: a 3 by 3 neighbourhood kernel, same and cross orientation, cut at
    // the edges. Index (r, c, k) -> (r * 4 + c) * 2 + k, written out here; the circuit's own index is Step 4.
    static final int R = 3;
    static final int C = 4;
    static final int K = 2;
    static final int N = R * C * K;

    static float tap(int dr, int dc, boolean same) {
        float w = (dr == 0 && dc == 0) ? 0.4f : (dr == 0 || dc == 0) ? 0.2f : 0.1f;
        return same ? w : 0.3f * w;
    }

    static SparseRows lattice() {
        int[] start = new int[N + 1];
        List<Integer> col = new ArrayList<>();
        List<Float> val = new ArrayList<>();
        for (int j = 0; j < N; j++) {
            int k = j % K;
            int c = (j / K) % C;
            int r = j / (K * C);
            for (int i = 0; i < N; i++) { // sources in index order: the description's column order
                int ki = i % K;
                int ci = (i / K) % C;
                int ri = i / (K * C);
                int dr = ri - r;
                int dc = ci - c;
                if (Math.abs(dr) <= 1 && Math.abs(dc) <= 1) {
                    col.add(i);
                    val.add(tap(dr, dc, ki == k));
                }
            }
            start[j + 1] = col.size();
        }
        int[] column = col.stream().mapToInt(Integer::intValue).toArray();
        float[] value = new float[val.size()];
        for (int p = 0; p < value.length; p++) {
            value[p] = val.get(p);
        }
        return new SparseRows(N, N, start, column, value);
    }

    static float[][] denseOf(SparseRows s) {
        float[][] w = new float[s.cols()][s.rows()];
        for (int j = 0; j < s.rows(); j++) {
            for (int p = s.start()[j]; p < s.start()[j + 1]; p++) {
                w[s.column()[p]][j] = s.value()[p];
            }
        }
        return w;
    }

    @Test
    void latticeKernelEqualsTheDenseProduct() {
        var rows = lattice();
        float[] x = sources(N, 23);
        double e = worst(run(sum(rows), x), dense(denseOf(rows), N, N, x));
        assertTrue(e <= TOLERANCE, "relative error " + e);
    }

    @Test
    void latticeKernelWithItsSmallestTapDroppedOrDoubledFails() {
        var rows = lattice();
        float[] x = sources(N, 23);
        double[] ref = dense(denseOf(rows), N, N, x);
        int p = smallest(rows);
        assertTrue(worst(run(sum(dropTap(rows, p)), x), ref) > TOLERANCE, "dropping tap " + p);
        assertTrue(worst(run(sum(scaleTap(rows, p, 2f)), x), ref) > TOLERANCE, "doubling tap " + p);
    }

    /** The share claim the tolerance argument rests on: each tap's smallest share of its target's sum. */
    @Test
    void everyTapIsVisibleAtTheTolerance() {
        for (var rows : new SparseRows[] {new SparseRows(3, 3, START, COLUMN, VALUE), lattice()}) {
            for (int j = 0; j < rows.rows(); j++) {
                double rowMax = 0;
                for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                    rowMax += rows.value()[p]; // sources at most 1
                }
                for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                    double share = rows.value()[p] * 0.25 / rowMax; // sources at least 0.25
                    assertTrue(share >= MIN_SHARE, "target " + j + " tap " + p + " share " + share);
                }
            }
        }
    }

    /** A dense matrix and its sparse form compile to the same rows, so the summation order is unchanged. */
    @Test
    void denseAndSparseFormsCompileToTheSameRows() {
        float[] w = new float[3 * 3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                w[i * 3 + j] = DENSE[i][j];
            }
        }
        var fromDense = SparseRows.fromDense(w, 3, 3);
        var literal = new SparseRows(3, 3, START, COLUMN, VALUE);
        assertArrayEquals(literal.start(), fromDense.start());
        assertArrayEquals(literal.column(), fromDense.column());
        assertArrayEquals(literal.value(), fromDense.value());
        float[] x = sources(3, 5);
        float[] a = run(new WeightedSum(new Linear(1f, Source.cur(0)), w, 3, 3, 0), x);
        float[] b = run(sum(literal), x);
        for (int k = 0; k < a.length; k++) {
            assertTrue(Float.floatToRawIntBits(a[k]) == Float.floatToRawIntBits(b[k]), "bit " + k);
        }
    }

    @Test
    void malformedDescriptionsAreRefused() {
        // start not from 0
        assertThrows(IllegalArgumentException.class,
                     () -> new SparseRows(3, 3, new int[] {1, 2, 5, 6}, COLUMN, VALUE));
        // start decreasing
        assertThrows(IllegalArgumentException.class,
                     () -> new SparseRows(3, 3, new int[] {0, 5, 2, 6}, COLUMN, VALUE));
        // start does not end at the tap count
        assertThrows(IllegalArgumentException.class,
                     () -> new SparseRows(3, 3, new int[] {0, 2, 5, 5}, COLUMN, VALUE));
        // wrong start length
        assertThrows(IllegalArgumentException.class, () -> new SparseRows(3, 3, new int[] {0, 2, 6}, COLUMN, VALUE));
        // column out of range
        assertThrows(IllegalArgumentException.class,
                     () -> new SparseRows(3, 3, START, new int[] {0, 3, 0, 1, 2, 1}, VALUE));
        // columns out of order within a row (summation order would differ from the dense loop)
        assertThrows(IllegalArgumentException.class,
                     () -> new SparseRows(3, 3, START, new int[] {2, 0, 0, 1, 2, 1}, VALUE));
        // duplicate column within a row
        assertThrows(IllegalArgumentException.class,
                     () -> new SparseRows(3, 3, START, new int[] {0, 0, 0, 1, 2, 1}, VALUE));
        // value and column lengths differ
        assertThrows(IllegalArgumentException.class,
                     () -> new SparseRows(3, 3, START, COLUMN, new float[] {1f, 1f}));
        // out coefficient length must match the targets
        assertThrows(IllegalArgumentException.class,
                     () -> new WeightedSum(new Linear(1f, Source.cur(0)), new SparseRows(3, 3, START, COLUMN, VALUE),
                                           new float[2], 0));
    }
}
