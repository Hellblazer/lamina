// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Eq 4 on small lattices: the equilibrium of a four-cell cycle by hand, against an independent Gauss-Seidel solve of
 * the printed equation, the closed-form relaxation of a uniform input, the conservation of the input's sum in each
 * region, a wall that holds a region at its own value, and the step's allocation.
 */
class SurfaceFillInTest {

    static float[] randomY(int cells, long seed, float scale) {
        var rnd = new Random(seed);
        float[] y = new float[cells];
        for (int k = 0; k < cells; k++) y[k] = scale * rnd.nextFloat();
        return y;
    }

    /** A 2 x 2 surface has one boundary point, and every link of the four-cycle reads it, so r = mu / (1 + nu Y) on all four. */
    @Test
    void theFourCycleEquilibriumByHand() {
        // mu = 3, nu = 1, Y = 2: r = 3 / (1 + 2) = 1
        var gate = new BoundaryGate(new FillingInParams(1f, 3f, 1f), 2, 2);
        gate.gate(new float[] {2f});
        var cells = new SurfaceFillIn(gate);
        cells.load(new float[] {1f, 0f, 0f, 0f});
        cells.equilibrium();
        float r = 1f;
        // the cycle 0-1-3-2-0 has Laplacian eigenvalues 0, 2r, 2r, 4r; X = e0 splits over its modes
        float z0 = 0.25f + 1f / (4f * (1f + 4f * r)) + 1f / (2f * (1f + 2f * r));
        float z1 = 0.25f - 1f / (4f * (1f + 4f * r));
        float z3 = 0.25f + 1f / (4f * (1f + 4f * r)) - 1f / (2f * (1f + 2f * r));
        assertEquals(z0, cells.activity()[0], 1e-5f);
        assertEquals(z1, cells.activity()[1], 1e-5f);
        assertEquals(z1, cells.activity()[2], 1e-5f);
        assertEquals(z3, cells.activity()[3], 1e-5f);
        assertEquals(1f, cells.activity()[0] + cells.activity()[1] + cells.activity()[2] + cells.activity()[3], 1e-5f);
    }

    /** The equilibrium of eq 4 is z_i = (X_i + sum r_pq z_p) / (1 + sum r_pq): solved here by Gauss-Seidel in double from the gate's own coefficients. */
    @Test
    void theEquilibriumIsTheFixedPointOfThePrintedEquation() {
        int rows = 12, cols = 15;
        var gate = new BoundaryGate(new FillingInParams(0.01f, 50f, 40f), rows, cols);
        gate.gate(randomY(gate.boundaryCells(), 3, 1f));
        var rnd = new Random(5);
        float[] x = new float[rows * cols];
        for (int i = 0; i < x.length; i++) x[i] = rnd.nextFloat();
        var cells = new SurfaceFillIn(gate);
        cells.load(x);
        cells.equilibrium();
        double[] z = new double[x.length];
        for (int sweep = 0; sweep < 20000; sweep++) {
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    double sum = x[i * cols + j], d = 1;
                    if (j > 0) { double r = gate.east(i, j - 1); sum += r * z[i * cols + j - 1]; d += r; }
                    if (j < cols - 1) { double r = gate.east(i, j); sum += r * z[i * cols + j + 1]; d += r; }
                    if (i > 0) { double r = gate.south(i - 1, j); sum += r * z[(i - 1) * cols + j]; d += r; }
                    if (i < rows - 1) { double r = gate.south(i, j); sum += r * z[(i + 1) * cols + j]; d += r; }
                    z[i * cols + j] = sum / d;
                }
            }
        }
        for (int k = 0; k < z.length; k++) assertEquals(z[k], cells.activity()[k], 2e-4, "cell " + k);
    }

    /** With no gradient in z the diffusion terms vanish, so eq 4 is phi z' = X - z: z(t) = X (1 - exp(-t / phi)), by hand. */
    @Test
    void aUniformInputRelaxesAsTheClosedFormInBothIntegrators() {
        var gate = new BoundaryGate(new FillingInParams(1f, 1000f, 10000f), 6, 6);
        gate.gate(randomY(gate.boundaryCells(), 1, 1f));
        float[] x = new float[36];
        java.util.Arrays.fill(x, 0.8f);
        var implicit = new SurfaceFillIn(gate);
        implicit.load(x);
        implicit.reset();
        float dt = 1e-3f;
        implicit.step(dt);
        assertEquals(0.8f / (1f + 1f / dt), implicit.activity()[7], 1e-6f); // one backward-Euler step from 0: X / (1 + phi / dt)
        for (int n = 1; n < 2000; n++) implicit.step(dt);
        double exact = 0.8 * (1 - Math.exp(-2.0)); // t = 2000 dt = 2 phi
        assertEquals(exact, implicit.activity()[7], 2e-4); // first order in dt
        var gate2 = new BoundaryGate(new FillingInParams(1f, 2f, 3f), 6, 6); // explicit Euler needs a stable mu
        gate2.gate(randomY(gate2.boundaryCells(), 1, 1f));
        var explicit = new SurfaceFillIn(gate2);
        explicit.load(x);
        explicit.reset();
        explicit.stepExplicit(dt);
        assertEquals(0.8f * dt, explicit.activity()[7], 1e-7f); // one forward-Euler step from 0: (dt / phi) X
        for (int n = 1; n < 2000; n++) explicit.stepExplicit(dt);
        assertEquals(exact, explicit.activity()[7], 2e-4);
    }

    /** The implicit steps and the explicit steps reach the same equilibrium as the solve, for a non-uniform input and a boundary. */
    @Test
    void bothIntegratorsReachTheEquilibrium() {
        int rows = 8, cols = 9;
        var gate = new BoundaryGate(new FillingInParams(1f, 2f, 3f), rows, cols);
        gate.gate(randomY(gate.boundaryCells(), 9, 1f));
        float[] x = new float[rows * cols];
        var rnd = new Random(4);
        for (int i = 0; i < x.length; i++) x[i] = rnd.nextFloat();
        var ref = new SurfaceFillIn(gate);
        ref.load(x);
        ref.equilibrium();
        var implicit = new SurfaceFillIn(gate);
        implicit.load(x);
        for (int n = 0; n < 60; n++) implicit.step(1f);
        var explicit = new SurfaceFillIn(gate);
        explicit.load(x);
        float dt = 0.9f * explicit.stableExplicitStep();
        for (int n = 0; n < 400; n++) explicit.stepExplicit(dt);
        for (int k = 0; k < x.length; k++) {
            assertEquals(ref.activity()[k], implicit.activity()[k], 1e-4f, "implicit " + k);
            assertEquals(ref.activity()[k], explicit.activity()[k], 1e-4f, "explicit " + k);
        }
        // one step above the Gershgorin bound blows up
        var unstable = new SurfaceFillIn(gate);
        unstable.load(x);
        float worst = 0f;
        for (int n = 0; n < 400; n++) {
            unstable.stepExplicit(4f * unstable.stableExplicitStep()); // engineering: well beyond the bound
            for (float v : unstable.activity()) worst = Math.max(worst, Math.abs(v));
        }
        assertTrue(worst > 1e3f || Float.isNaN(worst), "an explicit step beyond the bound diverges: " + worst);
    }

    /** A full wall of near-zero conductance splits the lattice: each side sits at its own input, and each region's cells sum to its input's sum. */
    @Test
    void aClosedWallHoldsEachRegionAtItsOwnInputAndConservesItsSum() {
        int rows = 10, cols = 14, wall = 6; // wall between columns 6 and 7: corner column 6
        var gate = new BoundaryGate(new FillingInParams(0.001f, 1000f, 1e9f), rows, cols); // r across the wall is 1000 / (1 + 2e9) = 5e-7
        float[] y = new float[gate.boundaryCells()];
        for (int a = 0; a < rows - 1; a++) y[a * (cols - 1) + wall] = 1f;
        gate.gate(y);
        float[] x = new float[rows * cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) x[i * cols + j] = j <= wall ? 0.2f : 0.9f;
        }
        var cells = new SurfaceFillIn(gate);
        cells.load(x);
        cells.equilibrium();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) assertEquals(x[i * cols + j], cells.activity()[i * cols + j], 1e-4f);
        }
        // non-uniform input: conservation of each side's sum
        var rnd = new Random(2);
        for (int i = 0; i < x.length; i++) x[i] = rnd.nextFloat();
        cells.load(x);
        cells.equilibrium();
        double inLeft = 0, inRight = 0, outLeft = 0, outRight = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (j <= wall) { inLeft += x[i * cols + j]; outLeft += cells.activity()[i * cols + j]; }
                else { inRight += x[i * cols + j]; outRight += cells.activity()[i * cols + j]; }
            }
        }
        assertEquals(inLeft, outLeft, 1e-3);
        assertEquals(inRight, outRight, 1e-3);
        // a one-link gap in the wall lets the two sides share
        for (int a = 3; a <= 4; a++) y[a * (cols - 1) + wall] = 0f; // corners (3.5, 6.5), (4.5, 6.5) off: link at row 4 is fully open
        gate.gate(y);
        for (int i = 0; i < x.length; i++) x[i] = i % cols <= wall ? 0.2f : 0.9f;
        cells.load(x);
        cells.reset();
        cells.equilibrium();
        float left = cells.activity()[5 * cols + 1], right = cells.activity()[5 * cols + 12];
        assertTrue(right - left < 0.7f - 0.1f, "the gap lets the sides approach: " + left + " and " + right);
        assertTrue(cells.activity()[4 * cols + 6] > 0.2f + 0.1f && cells.activity()[4 * cols + 7] < 0.9f - 0.1f);
    }

    @Test
    void theSolvesAllocateNothing() {
        int rows = 40, cols = 40;
        var gate = new BoundaryGate(new FillingInParams(0.01f, 1000f, 10000f), rows, cols);
        gate.gate(randomY(gate.boundaryCells(), 6, 1f));
        float[] x = randomY(rows * cols, 8, 1f);
        var cells = new SurfaceFillIn(gate);
        cells.load(x);
        cells.equilibrium();
        cells.step(0.01f);
        var bean = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        long id = Thread.currentThread().threadId();
        long before = bean.getThreadAllocatedBytes(id);
        cells.reset();
        int it = cells.equilibrium();
        cells.step(0.01f);
        cells.stepExplicit(1e-6f);
        long used = bean.getThreadAllocatedBytes(id) - before;
        assertTrue(it > 0);
        assertTrue(used < 4096, "the solves allocated " + used + " bytes");
    }
}
