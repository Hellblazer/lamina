// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

/**
 * The LAMINART lattice index (RDR-095 Phase 1 Step 4): (row, column, orientation) to the flat cell index the
 * kit sees. Orientation planes, each row-major: {@code index = (k * rows + r) * cols + c}, the layout of the
 * FP64 reference copy, so a state read from the kit needs no permutation to compare. Area 1 and area 2 share
 * the layout, as do layers 6, 4 and 2/3 and the input buffer. The LGN has no orientation axis and uses the
 * plane index {@code r * cols + c}. The geometry lives here, at circuit level (kit-K3 revision 3); the kit
 * sees only flat indices.
 */
public record LaminartLattice(int rows, int cols, int orientations) {

    /** A kernel weight at source minus target offset (dr rows, dc columns). */
    @FunctionalInterface
    public interface Weight {
        double at(int dr, int dc);
    }

    /** A kernel weight from source orientation r to target orientation k at source minus target offset (dr, dc). */
    @FunctionalInterface
    public interface OrientedWeight {
        double at(int r, int k, int dr, int dc);
    }

    public LaminartLattice {
        if (rows < 1 || cols < 1 || orientations < 1) {
            throw new IllegalArgumentException("lattice " + rows + " x " + cols + " x " + orientations);
        }
    }

    /** Cells of one orientation plane (and of the LGN). */
    public int planeCells() { return rows * cols; }

    /** Cells of an oriented population. */
    public int cells() { return rows * cols * orientations; }

    public int index(int r, int c, int k) {
        if (k < 0 || k >= orientations) {
            throw new IndexOutOfBoundsException("orientation " + k + " outside " + orientations);
        }
        return k * planeCells() + planeIndex(r, c);
    }

    /** The unoriented index (LGN). */
    public int planeIndex(int r, int c) {
        if (r < 0 || r >= rows || c < 0 || c >= cols) {
            throw new IndexOutOfBoundsException("(" + r + ", " + c + ") outside " + rows + " x " + cols);
        }
        return r * cols + c;
    }

    public int row(int i) { return (check(i) % planeCells()) / cols; }

    public int column(int i) { return check(i) % cols; }

    public int orientation(int i) { return check(i) / planeCells(); }

    /**
     * Plane to plane rows: target plane cell j reads the plane cells within {@code radius} of it, clipped at the
     * border, in source-index order (row, then column), with weight {@code w(dr, dc)} rounded to float; zero
     * weights are skipped.
     */
    public com.hellblazer.lamina.cortical.pathway.SparseRows planeRows(int radius, Weight w) {
        return rows(radius, w, 1);
    }

    /**
     * Oriented to plane rows: target plane cell j reads every orientation's cells within {@code radius} of it, source
     * order orientation, row, column (so the columns increase), weight {@code w(dr, dc)} for each orientation.
     */
    public com.hellblazer.lamina.cortical.pathway.SparseRows planeFromOriented(int radius, Weight w) {
        return rows(radius, w, orientations);
    }

    /**
     * Oriented to oriented rows: target cell (k, row, column) reads every orientation r's cells within {@code radius},
     * clipped at the border, in source-index order (orientation, row, column), weight {@code w(r, k, dr, dc)} rounded
     * to float; zero weights are skipped. W+, W- (eqs 17-19), H (eq 20) and T (eqs 20-21, radius 0).
     */
    public com.hellblazer.lamina.cortical.pathway.SparseRows orientedRows(int radius, OrientedWeight w) {
        int n = planeCells(), all = cells();
        int[] start = new int[all + 1];
        var col = new java.util.ArrayList<Integer>();
        var val = new java.util.ArrayList<Float>();
        for (int j = 0; j < all; j++) {
            int k = j / n, r = (j % n) / cols, c = j % cols;
            for (int src = 0; src < orientations; src++) {
                for (int p = Math.max(0, r - radius); p <= Math.min(rows - 1, r + radius); p++) {
                    for (int q = Math.max(0, c - radius); q <= Math.min(cols - 1, c + radius); q++) {
                        float v = (float) w.at(src, k, p - r, q - c);
                        if (v != 0f) {
                            col.add(src * n + p * cols + q);
                            val.add(v);
                        }
                    }
                }
            }
            start[j + 1] = col.size();
        }
        float[] value = new float[val.size()];
        for (int t = 0; t < value.length; t++) {
            value[t] = val.get(t);
        }
        return new com.hellblazer.lamina.cortical.pathway.SparseRows(all, all, start,
                                                                     col.stream().mapToInt(Integer::intValue).toArray(),
                                                                     value);
    }

    private com.hellblazer.lamina.cortical.pathway.SparseRows rows(int radius, Weight w, int planes) {
        int n = planeCells();
        int[] start = new int[n + 1];
        var col = new java.util.ArrayList<Integer>();
        var val = new java.util.ArrayList<Float>();
        for (int j = 0; j < n; j++) {
            int r = j / cols, c = j % cols;
            for (int k = 0; k < planes; k++) {
                for (int p = Math.max(0, r - radius); p <= Math.min(rows - 1, r + radius); p++) {
                    for (int q = Math.max(0, c - radius); q <= Math.min(cols - 1, c + radius); q++) {
                        float v = (float) w.at(p - r, q - c);
                        if (v != 0f) {
                            col.add(k * n + p * cols + q);
                            val.add(v);
                        }
                    }
                }
            }
            start[j + 1] = col.size();
        }
        float[] value = new float[val.size()];
        for (int t = 0; t < value.length; t++) {
            value[t] = val.get(t);
        }
        return new com.hellblazer.lamina.cortical.pathway.SparseRows(n, planes * n, start,
                                                                     col.stream().mapToInt(Integer::intValue).toArray(),
                                                                     value);
    }

    private int check(int i) {
        if (i < 0 || i >= cells()) {
            throw new IndexOutOfBoundsException("cell " + i + " outside " + cells());
        }
        return i;
    }
}
