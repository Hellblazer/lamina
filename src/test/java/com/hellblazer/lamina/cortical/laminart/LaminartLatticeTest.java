// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.layer.Layer23;
import com.hellblazer.lamina.cortical.layer.Shunt;
import com.hellblazer.lamina.cortical.module.AreaPair;
import com.hellblazer.lamina.cortical.module.CorticalModule;
import com.hellblazer.lamina.cortical.module.Projection;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.Masking;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.Total;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * RDR-095 Phase 1 Step 4: the LAMINART lattice index. A 3 by 4 lattice with two orientations, non-square so a
 * row-stride and column-stride mix-up shows, against a hand-enumerated table; and a projection read from
 * area 2 at a cell of area 1 lands on the cell with the same (row, column, orientation).
 */
class LaminartLatticeTest {

    static final int ROWS = 3;
    static final int COLS = 4;
    static final int ORIENTATIONS = 2;

    /** {row, column, orientation, flat index}, written out by hand: orientation planes, each row-major. */
    static final int[][] TABLE = {
    {0, 0, 0, 0}, {0, 1, 0, 1}, {0, 2, 0, 2}, {0, 3, 0, 3},
    {1, 0, 0, 4}, {1, 1, 0, 5}, {1, 2, 0, 6}, {1, 3, 0, 7},
    {2, 0, 0, 8}, {2, 1, 0, 9}, {2, 2, 0, 10}, {2, 3, 0, 11},
    {0, 0, 1, 12}, {0, 1, 1, 13}, {0, 2, 1, 14}, {0, 3, 1, 15},
    {1, 0, 1, 16}, {1, 1, 1, 17}, {1, 2, 1, 18}, {1, 3, 1, 19},
    {2, 0, 1, 20}, {2, 1, 1, 21}, {2, 2, 1, 22}, {2, 3, 1, 23}};

    @Test
    void indexMatchesTheHandEnumeratedTable() {
        var lattice = new LaminartLattice(ROWS, COLS, ORIENTATIONS);
        assertEquals(24, lattice.cells());
        assertEquals(12, lattice.planeCells());
        for (int[] t : TABLE) {
            assertEquals(t[3], lattice.index(t[0], t[1], t[2]), "(" + t[0] + ", " + t[1] + ", " + t[2] + ")");
            assertEquals(t[0], lattice.row(t[3]), "row of " + t[3]);
            assertEquals(t[1], lattice.column(t[3]), "column of " + t[3]);
            assertEquals(t[2], lattice.orientation(t[3]), "orientation of " + t[3]);
            assertEquals(t[3] % lattice.planeCells(), lattice.planeIndex(t[0], t[1]), "plane index of (" + t[0] + ", " + t[1] + ")");
        }
    }

    /**
     * Plane rows on the 3 x 4 lattice, radius 1, weight 100 + 10 dr + dc (source minus target), written out by hand for
     * a corner (clipped to 4 sources), an edge (6) and an interior cell (9), in source order row then column.
     */
    @Test
    void planeRowsMatchTheHandEnumeratedRows() {
        var rows = new LaminartLattice(ROWS, COLS, ORIENTATIONS).planeRows(1, (dr, dc) -> 100 + 10 * dr + dc);
        int[][] cols = {{0, 1, 4, 5}, // target 0 at (0, 0)
                        {0, 1, 2, 4, 5, 6}, // target 1 at (0, 1)
                        {0, 1, 2, 4, 5, 6, 8, 9, 10}}; // target 5 at (1, 1)
        float[][] vals = {{100, 101, 110, 111},
                          {99, 100, 101, 109, 110, 111},
                          {89, 90, 91, 99, 100, 101, 109, 110, 111}};
        int[] targets = {0, 1, 5};
        for (int t = 0; t < targets.length; t++) {
            int j = targets[t], from = rows.start()[j];
            assertEquals(cols[t].length, rows.start()[j + 1] - from, "row length of " + j);
            for (int e = 0; e < cols[t].length; e++) {
                assertEquals(cols[t][e], rows.column()[from + e], "source " + e + " of " + j);
                assertEquals(vals[t][e], rows.value()[from + e], 0f, "weight " + e + " of " + j);
            }
        }
    }

    /** Attention: the same Gaussian value in every orientation's plane, for one member only, [cell][batch]. */
    @Test
    void attentionIsReplicatedOverOrientationForOneMember() {
        var lattice = new LaminartLattice(ROWS, COLS, ORIENTATIONS);
        int batch = 2, from = 6;
        float[] input = new float[from + lattice.cells() * batch];
        LaminartCircuit.attention(lattice, input, from, batch, 1, .8f, 1f, 2f);
        for (int r = 0; r < ROWS; r++) {
            for (int q = 0; q < COLS; q++) {
                double d2 = (r - 1) * (r - 1) + (q - 2) * (q - 2);
                float want = (float) (.8 * Math.exp(-d2 / (2 * 1.5 * 1.5)));
                for (int k = 0; k < ORIENTATIONS; k++) {
                    int at = from + lattice.index(r, q, k) * batch;
                    assertEquals(want, input[at + 1], 1e-7f, "member 1 at (" + r + ", " + q + ", " + k + ")");
                    assertEquals(0f, input[at], 0f, "member 0 untouched");
                }
            }
        }
        for (int i = 0; i < from; i++) assertEquals(0f, input[i], 0f, "before the offset");
    }

    @Test
    void coordinatesOutsideTheLatticeAreRefused() {
        var lattice = new LaminartLattice(ROWS, COLS, ORIENTATIONS);
        assertThrows(IndexOutOfBoundsException.class, () -> lattice.index(3, 0, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> lattice.index(0, 4, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> lattice.index(0, 0, 2));
        assertThrows(IndexOutOfBoundsException.class, () -> lattice.index(-1, 0, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> lattice.planeIndex(0, 4));
        assertThrows(IndexOutOfBoundsException.class, () -> lattice.row(24));
        assertThrows(IndexOutOfBoundsException.class, () -> lattice.index(0, -1, 0)); // would alias the row before
        assertThrows(IndexOutOfBoundsException.class, () -> lattice.index(0, 0, -1));
        assertThrows(IndexOutOfBoundsException.class, () -> lattice.planeIndex(-1, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> lattice.row(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> lattice.column(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> lattice.orientation(-1));
        assertThrows(IllegalArgumentException.class, () -> new LaminartLattice(0, 4, 2));
        assertThrows(IllegalArgumentException.class, () -> new LaminartLattice(3, 0, 2));
        assertThrows(IllegalArgumentException.class, () -> new LaminartLattice(3, 4, 0));
    }

    /**
     * Area 2 holds a value per (cell, member) that names its cell; area 1's layer reads it through a top-down
     * projection term (OTHER_CUR) at area 2's second variable. One step of x' = -x + (1 - x) p from x = 0 with
     * dt 1 gives x = p exactly, so area 1's cell must hold the value of area 2's cell at the same coordinates.
     * Both sides index through the one lattice, so this pins the cross-area read (no permutation, the batch stride,
     * the variable offset), not the layout; the hand table above pins the layout.
     */
    @Test
    void projectionFromArea2LandsOnTheSameCoordinates() {
        var lattice = new LaminartLattice(ROWS, COLS, ORIENTATIONS);
        int n = lattice.cells();
        int batch = 2;
        int area2Var = 1; // read area 2's second variable, so a variable offset that ignores the batch shows
        Term topDown = new Linear(1f, Source.otherCur(area2Var * n * batch));
        var projection = new Projection(new Term[0], new Term[] {topDown}, new Habituated[0], new Habituated[0]);
        var layer = new Layer23(0, n, new Shunt(1f, 1f, 0f, 1f), projection.topDown(), new Term[0],
                                new Habituated[0], RateGate.none(Source.cur(0)));
        var area1 = new CorticalModule(n, 0, batch, new Total[0], new WeightedSum[0], new Masking[0],
                                       new Layer[] {layer});
        var area2 = new CorticalModule(2 * n, 0, batch, new Total[0], new WeightedSum[0], new Masking[0],
                                       new Layer[0]);
        float[] s2 = area2.state();
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                for (int k = 0; k < ORIENTATIONS; k++) {
                    for (int b = 0; b < batch; b++) {
                        s2[(area2Var * n + lattice.index(r, c, k)) * batch + b] = code(r, c, k, b);
                    }
                }
            }
        }
        new AreaPair(area1, area2, projection).step(new float[n * batch], 1f);
        float[] s1 = area1.state();
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                for (int k = 0; k < ORIENTATIONS; k++) {
                    for (int b = 0; b < batch; b++) {
                        assertEquals(code(r, c, k, b), s1[lattice.index(r, c, k) * batch + b],
                                     "(" + r + ", " + c + ", " + k + ") member " + b);
                    }
                }
            }
        }
    }

    /** A value in (0, 1) naming the coordinates, exact in FP32. */
    static float code(int r, int c, int k, int b) {
        return (1 + ((r * COLS + c) * ORIENTATIONS + k) * 2 + b) / 64f;
    }
}
