// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * K50 (RDR-095 Phase 1 Step 2): a {@link WeightedSum} built from a sparse description, compiled by
 * {@link SumPass}, against an FP64 dense matrix product of the same weights.
 *
 * <p>The tolerance is the Phase 0 Step 3 FP32 tolerance, {@value #TOLERANCE} (T2 dyad_rdr/095-phase0), applied
 * here as a relative error to a one-step product. It sees a wrong tap only when the tap's share of its target's
 * sum exceeds it. The two small fixtures are built so every tap's share is at least {@value #MIN_SHARE}, and their
 * mutation tests drop or double each tap in turn and require the comparison to fail. The tolerance catches only
 * such gross faults; exact weights and summation order are held by the bit-for-bit tests below. The digitized LAMINART
 * kernels are not like that: their smallest taps carry 2.4e-4 to 6.9e-4 of a row (critique of 54f0c29), below the
 * tolerance. So the real kernels are checked bit for bit instead, against an FP32 dense loop in source order
 * ({@link #digitizedKernelIsBitIdenticalToTheDenseLoop}), where a 1% change in the smallest tap shows.
 */
class RowsFromDescriptionTest {

    static final double TOLERANCE = 7.52e-4;
    static final double MIN_SHARE = 2e-3; // above the tolerance, so one tap off moves its target past it
    static final int BATCH = 2;
    static final float X_MIN = .25f, X_MAX = 1f; // source range the share bound assumes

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
            x[k] = X_MIN + (X_MAX - X_MIN) * ((s >>> 40) / (float) (1L << 24)); // every tap counts
            assertTrue(x[k] >= X_MIN && x[k] < X_MAX);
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
    void literalDescriptionWithAnyTapDroppedOrDoubledFails() {
        var rows = new SparseRows(3, 3, START, COLUMN, VALUE);
        float[] x = sources(3, 11);
        double[] ref = dense(DENSE, 3, 3, x);
        for (int p = 0; p < rows.value().length; p++) {
            double dropped = worst(run(sum(dropTap(rows, p)), x), ref);
            double doubled = worst(run(sum(scaleTap(rows, p, 2f)), x), ref);
            assertTrue(dropped > TOLERANCE, "dropping tap " + p + " gives " + dropped);
            assertTrue(doubled > TOLERANCE, "doubling tap " + p + " gives " + doubled);
        }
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
    void latticeKernelWithAnyTapDroppedOrDoubledFails() {
        var rows = lattice();
        float[] x = sources(N, 23);
        double[] ref = dense(denseOf(rows), N, N, x);
        for (int p = 0; p < rows.value().length; p++) {
            assertTrue(worst(run(sum(dropTap(rows, p)), x), ref) > TOLERANCE, "dropping tap " + p);
            assertTrue(worst(run(sum(scaleTap(rows, p, 2f)), x), ref) > TOLERANCE, "doubling tap " + p);
        }
    }

    /** The share claim the tolerance argument rests on: each tap's smallest share of its target's sum. */
    @Test
    void everyTapIsVisibleAtTheTolerance() {
        for (var rows : new SparseRows[] {new SparseRows(3, 3, START, COLUMN, VALUE), lattice()}) {
            for (int j = 0; j < rows.rows(); j++) {
                double rowMax = 0;
                for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                    rowMax += rows.value()[p] * X_MAX;
                }
                for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                    double share = rows.value()[p] * X_MIN / rowMax;
                    assertTrue(share >= MIN_SHARE, "target " + j + " tap " + p + " share " + share);
                }
            }
        }
    }

    /** A dense matrix's sparse form lists each target's nonzero taps in source order, as the literal rows do. */
    @Test
    void fromDenseListsTapsInSourceOrder() {
        float[] w = new float[3 * 3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                w[i * 3 + j] = DENSE[i][j];
            }
        }
        var fromDense = SparseRows.fromDense(w, 3, 3);
        assertArrayEquals(START, fromDense.start());
        assertArrayEquals(COLUMN, fromDense.column());
        assertArrayEquals(VALUE, fromDense.value());
    }

    // The digitized W- kernels (Raizada & Grossberg Fig 7) from both source orientations into orientation 1,
    // on an 8 by 8 lattice, built as a description by coordinates: the shape LAMINART's eq 19 sum takes.
    static final int LR = 8, LC = 8, LN = LR * LC;

    static SparseRows wMinusIntoK1() {
        var kernels = new com.hellblazer.lamina.cortical.laminart.LaminartData.Kernel[] {
        com.hellblazer.lamina.cortical.laminart.LaminartData.kernel("w-minus-r1-k1",
                                                                     com.hellblazer.lamina.cortical.laminart.LaminartData.Bin.CENTRE),
        com.hellblazer.lamina.cortical.laminart.LaminartData.kernel("w-minus-r2-k1",
                                                                     com.hellblazer.lamina.cortical.laminart.LaminartData.Bin.CENTRE)};
        int[] start = new int[LN + 1];
        List<Integer> col = new ArrayList<>();
        List<Float> val = new ArrayList<>();
        for (int j = 0; j < LN; j++) {
            int ti = j / LC, tj = j % LC;
            for (int r = 0; r < 2; r++) {
                var ker = kernels[r];
                int c = ker.n() / 2;
                for (int p = 0; p < LR; p++) {
                    for (int q = 0; q < LC; q++) {
                        int a = p - ti + c, b = q - tj + c;
                        if (a < 0 || a >= ker.n() || b < 0 || b >= ker.n()) {
                            continue;
                        }
                        float v = (float) ker.w()[a * ker.n() + b];
                        if (v != 0f) {
                            col.add(r * LN + p * LC + q);
                            val.add(v);
                        }
                    }
                }
            }
            start[j + 1] = col.size();
        }
        float[] value = new float[val.size()];
        for (int p = 0; p < value.length; p++) {
            value[p] = val.get(p);
        }
        return new SparseRows(LN, 2 * LN, start, col.stream().mapToInt(Integer::intValue).toArray(), value);
    }

    /** The FP32 loop a dense matrix product runs: each target, sources in order, zeros skipped. */
    static float[] denseLoop(SparseRows s, float[] x) {
        float[][] w = new float[s.cols()][s.rows()];
        for (int j = 0; j < s.rows(); j++) {
            for (int p = s.start()[j]; p < s.start()[j + 1]; p++) {
                w[s.column()[p]][j] = s.value()[p];
            }
        }
        float[] y = new float[s.rows() * BATCH];
        for (int j = 0; j < s.rows(); j++) {
            for (int b = 0; b < BATCH; b++) {
                float acc = 0f;
                for (int i = 0; i < s.cols(); i++) {
                    if (w[i][j] != 0f) {
                        acc += x[i * BATCH + b] * w[i][j];
                    }
                }
                y[j * BATCH + b] = acc;
            }
        }
        return y;
    }

    static int bitDifferences(float[] a, float[] b) {
        int d = 0;
        for (int k = 0; k < a.length; k++) {
            if (Float.floatToRawIntBits(a[k]) != Float.floatToRawIntBits(b[k])) {
                d++;
            }
        }
        return d;
    }

    @Test
    void digitizedKernelIsBitIdenticalToTheDenseLoop() {
        var rows = wMinusIntoK1();
        float[] x = sources(2 * LN, 31);
        float[] ref = denseLoop(rows, x);
        assertTrue(bitDifferences(run(sum(rows), x), ref) == 0, "sparse sum differs from the dense loop");
        // within the FP64 tolerance too
        double[] ref64 = new double[ref.length];
        for (int j = 0; j < rows.rows(); j++) {
            for (int b = 0; b < BATCH; b++) {
                double acc = 0;
                for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                    acc += (double) rows.value()[p] * x[rows.column()[p] * BATCH + b];
                }
                ref64[j * BATCH + b] = acc;
            }
        }
        assertTrue(worst(run(sum(rows), x), ref64) <= TOLERANCE);
    }

    @Test
    void digitizedKernelWithItsSmallestTapOffByOnePercentIsNotBitIdentical() {
        var rows = wMinusIntoK1();
        float[] x = sources(2 * LN, 31);
        float[] ref = denseLoop(rows, x);
        int p = smallest(rows);
        assertTrue(bitDifferences(run(sum(scaleTap(rows, p, 1.01f)), x), ref) > 0, "1% on tap " + p + " unseen");
        assertTrue(bitDifferences(run(sum(dropTap(rows, p)), x), ref) > 0, "dropping tap " + p + " unseen");
    }

    /**
     * Every existing caller's rows, bit for bit: the rows the dense path compiled before K50 (the transposed matrix
     * through {@code Rows(float[], ...)}, which MaskPass still uses) against {@code Rows(fromDense)}, over random
     * non-square matrices with zeros and -0. The guard for LIST PARSE and KG14, which pin no digest.
     */
    @Test
    void fromDenseCompilesToThePreK50Rows() {
        var rnd = new java.util.Random(50);
        for (int trial = 0; trial < 200; trial++) {
            int nSrc = 1 + rnd.nextInt(9), nDst = 1 + rnd.nextInt(9), batch = 1 + rnd.nextInt(4);
            float[] w = new float[nSrc * nDst];
            for (int k = 0; k < w.length; k++) {
                int pick = rnd.nextInt(4);
                w[k] = pick == 0 ? 0f : pick == 1 ? -0f : rnd.nextFloat() - .3f;
            }
            float[] transposed = new float[nDst * nSrc];
            for (int i = 0; i < nSrc; i++) {
                for (int j = 0; j < nDst; j++) {
                    transposed[j * nSrc + i] = w[i * nDst + j];
                }
            }
            var old = new Rows(transposed, nDst, nSrc, batch);
            var now = new Rows(SparseRows.fromDense(w, nSrc, nDst), batch);
            assertArrayEquals(old.start, now.start, "start, trial " + trial);
            assertArrayEquals(old.index, now.index, "index, trial " + trial);
            assertEquals(old.value.length, now.value.length);
            for (int p = 0; p < old.value.length; p++) {
                assertEquals(Float.floatToRawIntBits(old.value[p]), Float.floatToRawIntBits(now.value[p]), "trial " + trial);
            }
        }
    }

    @Test
    void perTargetCoefficientScalesEachTarget() {
        var rows = new SparseRows(3, 3, START, COLUMN, VALUE);
        float[] coef = {2f, .5f, 3f};
        float[] x = sources(3, 13);
        float[] plain = run(sum(rows), x);
        float[] scaled = run(new WeightedSum(new Linear(1f, Source.cur(0)), rows, coef, 0), x);
        for (int j = 0; j < 3; j++) {
            for (int b = 0; b < BATCH; b++) {
                assertEquals(coef[j] * plain[j * BATCH + b], scaled[j * BATCH + b], 0f, "target " + j);
            }
        }
    }

    @Test
    void malformedDescriptionsAreRefused() {
        // start decreasing, with each row's columns otherwise valid: only the start check sees it
        assertThrows(IllegalArgumentException.class,
                     () -> new SparseRows(3, 3, new int[] {0, 2, 1, 3}, new int[] {0, 1, 2}, new float[] {1f, 1f, 1f}));
        // an explicit zero weight
        assertThrows(IllegalArgumentException.class,
                     () -> new SparseRows(3, 3, START, COLUMN, new float[] {.5f, 0f, .125f, 1f, .375f, .75f}));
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
