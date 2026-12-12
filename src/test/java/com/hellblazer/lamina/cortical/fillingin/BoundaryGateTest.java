// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Eqs 6 and 7: the coefficients by hand on a 3 x 3 surface, against a literal transcription of the printed omega, a wall at the canvas edge, and no allocation. */
class BoundaryGateTest {

    /** mu = 1000, nu = 10: the boundary strengths below give 500, 250 and 1000 by hand. */
    static final FillingInParams P = new FillingInParams(0.001f, 1000f, 10f);

    @Test
    void coefficientsOnAThreeByThreeSurfaceByHand() {
        var gate = new BoundaryGate(P, 3, 3);
        // boundary lattice 2 x 2: corners (0.5, 0.5), (0.5, 1.5), (1.5, 0.5), (1.5, 1.5)
        gate.gate(new float[] {0.1f, 0f, 0f, 0.3f});
        assertEquals(1000f / 3f, gate.east(0, 0), 1e-3f);   // omega: (0.5, 0.5) and (-0.5, 0.5), outside, taken equal to it: 1 + 10 * 0.2
        assertEquals(1000f, gate.east(0, 1), 1e-3f);  // (0.5, 1.5) = 0
        assertEquals(500f, gate.east(1, 0), 1e-3f);   // (0.5, 0.5) + (1.5, 0.5) = 0.1
        assertEquals(250f, gate.east(1, 1), 1e-3f);   // (0.5, 1.5) + (1.5, 1.5) = 0.3
        assertEquals(1000f, gate.east(2, 0), 1e-3f);  // (1.5, 0.5) = 0
        assertEquals(1000f / 7f, gate.east(2, 1), 1e-3f);   // (1.5, 1.5) twice = 0.6
        assertEquals(1000f / 3f, gate.south(0, 0), 1e-3f);  // (0.5, 0.5) twice = 0.2
        assertEquals(500f, gate.south(0, 1), 1e-3f);  // (0.5, 0.5) + (0.5, 1.5)
        assertEquals(1000f, gate.south(0, 2), 1e-3f); // (0.5, 1.5)
        assertEquals(1000f, gate.south(1, 0), 1e-3f); // (1.5, 0.5) = 0
        assertEquals(250f, gate.south(1, 1), 1e-3f);  // (1.5, 0.5) + (1.5, 1.5)
        assertEquals(1000f / 7f, gate.south(1, 2), 1e-3f);  // (1.5, 1.5) twice = 0.6
    }

    /** Eq 7 as printed, in half-integer coordinates: omega for (p, q) a neighbour of (i, j), each of the four directions, from both ends. */
    @Test
    void theGateIsEq6WithTheOmegaOfEq7FromEitherEnd() {
        int rows = 5, cols = 6;
        var rnd = new Random(7);
        float[] y = new float[(rows - 1) * (cols - 1)];
        for (int k = 0; k < y.length; k++) y[k] = rnd.nextFloat();
        var gate = new BoundaryGate(P, rows, cols);
        gate.gate(y);
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                for (int[] d : dirs) {
                    int p = i + d[0], q = j + d[1];
                    if (p < 0 || p >= rows || q < 0 || q >= cols) continue;
                    double sum = 0;
                    // omega(p, q, i, j), eq 7, as printed
                    if (p == i - 1) sum = at(y, rows, cols, i - 0.5, j - 0.5) + at(y, rows, cols, i - 0.5, j + 0.5);
                    if (p == i + 1) sum = at(y, rows, cols, i + 0.5, j - 0.5) + at(y, rows, cols, i + 0.5, j + 0.5);
                    if (q == j - 1) sum = at(y, rows, cols, i - 0.5, j - 0.5) + at(y, rows, cols, i + 0.5, j - 0.5);
                    if (q == j + 1) sum = at(y, rows, cols, i - 0.5, j + 0.5) + at(y, rows, cols, i + 0.5, j + 0.5);
                    double r = 1000.0 / (1.0 + 10.0 * sum); // eq 6
                    float got = d[0] != 0 ? gate.south(Math.min(i, p), j) : gate.east(i, Math.min(j, q));
                    assertEquals(r, got, r * 1e-5, "link (" + i + "," + j + ") to (" + p + "," + q + ")");
                }
            }
        }
    }

    /** A wall that reaches the canvas edge has the same conductance at its end links as inside: Y = 1 on both sides, r = mu / (1 + 2 nu) everywhere along it. */
    @Test
    void aWallThatTouchesTheEdgeHasTheSameEndLinkConductanceAsAnInteriorOne() {
        int rows = 6, cols = 7;
        var gate = new BoundaryGate(P, rows, cols);
        float[] y = new float[gate.boundaryCells()];
        int bc = cols - 1;
        for (int a = 0; a < rows - 1; a++) y[a * bc + 2] = 1f; // a vertical wall between columns 2 and 3, top to bottom
        gate.gate(y);
        float wall = 1000f / (1f + 2f * 10f);
        for (int i = 0; i < rows; i++) assertEquals(wall, gate.east(i, 2), 1e-3f, "row " + i); // rows 0 and rows - 1 are the edge links
        float[] x = new float[(rows - 1) * bc];
        for (int b = 0; b < bc; b++) x[2 * bc + b] = 1f; // a horizontal wall between rows 2 and 3, left to right
        gate.gate(x);
        for (int j = 0; j < cols; j++) assertEquals(wall, gate.south(2, j), 1e-3f, "column " + j);
    }

    private static double at(float[] y, int rows, int cols, double a, double b) {
        int ia = (int) Math.floor(a), ib = (int) Math.floor(b); // corner (ia, ib) is the point (ia + 0.5, ib + 0.5)
        ia = Math.max(0, Math.min(rows - 2, ia)); // a point outside the image takes the value of the other point of its pair:
        ib = Math.max(0, Math.min(cols - 2, ib)); // the same corner row (or column), clamped
        return y[ia * (cols - 1) + ib];
    }

    @Test
    void noBoundaryLeavesEveryLinkAtMu() {
        var gate = new BoundaryGate(P, 4, 4);
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 3; j++) assertEquals(1000f, gate.east(i, j), 0f);
        }
        gate.gate(new float[9]);
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 4; j++) assertEquals(1000f, gate.south(i, j), 0f);
        }
    }

    @Test
    void gateAllocatesNothing() {
        var gate = new BoundaryGate(P, 60, 60);
        float[] y = new float[gate.boundaryCells()];
        java.util.Arrays.fill(y, 0.5f);
        gate.gate(y);
        var bean = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        long id = Thread.currentThread().threadId();
        long before = bean.getThreadAllocatedBytes(id);
        gate.gate(y);
        long used = bean.getThreadAllocatedBytes(id) - before;
        assertTrue(used < 1024, "gate allocated " + used + " bytes");
    }
}
