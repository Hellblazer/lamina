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

    private int check(int i) {
        if (i < 0 || i >= cells()) {
            throw new IndexOutOfBoundsException("cell " + i + " outside " + cells());
        }
        return i;
    }
}
