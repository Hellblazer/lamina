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

    /** A 2 x 2 surface has one boundary point; every link of the four-cycle has it for both gating points (the other is off the canvas), so r = mu / (1 + 2 nu Y) on all four. */
    @Test
    void theFourCycleEquilibriumByHand() {
        // mu = 5, nu = 1, Y = 2: r = 5 / (1 + 4) = 1
        var gate = new BoundaryGate(new FillingInParams(1f, 5f, 1f), 2, 2);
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

    /**
     * The stop rule is one the float solver can meet. On a 96 x 96 square with a closed wall (conductance 1000 inside, the gated wall near
     * 0.05 across it) the solve ends well below the cap, and its answer is within 4e-6 of the largest activity of a double-precision
     * conjugate gradient solve to 1e-13. With the first tolerance, 1e-6, the residual never got there and every solve ran to the cap of
     * 4000 iterations (README, D2).
     */
    @Test
    void theSolveStopsBeforeTheCapAndMatchesADoublePrecisionSolve() {
        int n = 96;
        var gate = new BoundaryGate(FillingInParams.printed(), n, n);
        float[] y = new float[gate.boundaryCells()];
        int bc = n - 1;
        for (int a = 30; a < 66; a++) { // a wall two points thick around the square [32, 64)^2 (boundary lattice offset by one half)
            for (int b = 30; b < 66; b++) {
                boolean ring = (a == 31 || a == 63 || b == 31 || b == 63) && a >= 31 && a <= 63 && b >= 31 && b <= 63;
                if (ring) y[a * bc + b] = 1f;
            }
        }
        gate.gate(y);
        float[] x = new float[n * n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) x[i * n + j] = (i >= 32 && i < 64 && j >= 32 && j < 64) ? 0.5f : 0.2f;
        }
        var cells = new SurfaceFillIn(gate);
        cells.load(x);
        cells.reset();
        int it = cells.equilibrium();
        assertTrue(it < SurfaceFillIn.MAX_ITERATIONS / 2, "iterations " + it);
        assertEquals(it, cells.lastIterations());
        double[] ref = doubleSolve(gate, x, n);
        double err = 0, max = 0;
        for (int k = 0; k < ref.length; k++) {
            err = Math.max(err, Math.abs(cells.activity()[k] - ref[k]));
            max = Math.max(max, Math.abs(ref[k]));
        }
        assertTrue(err / max < 4e-6, "relative error " + err / max);
    }

    /**
     * The same on the displays the capability gate runs: three of its 96 x 96 squares (seeds 5000, 5006, 5016), the lightness stage's own
     * pooled signal and gate (the lightness-contrast boundary). The solve ends before the cap and is within 4e-6 of the largest
     * activity of the double solve (measured 2.0e-6 to 2.6e-6 at 692 to 773 iterations, docs/fillingin/cg-solver-probe.txt).
     */
    @Test
    void theSolveOnCapabilitySquaresStopsBeforeTheCapAndMatchesADoublePrecisionSolve() {
        var lp = com.hellblazer.lamina.cortical.lightness.LightnessParams.paper();
        for (long seed : new long[] {5000, 5006, 5016}) {
            int n = 96;
            var fe = new com.hellblazer.lamina.cortical.lightness.LightnessFrontEnd(lp, n, n);
            fe.process(FillingInStimuli.square(seed).image(), 1e-4f);
            var stage = SurfaceLightness.lightnessContrast(lp, FillingInParams.printed(), n, n);
            stage.process(fe);
            float[] m = fe.pooled();
            var cells = new SurfaceFillIn(stage.gate());
            cells.load(m);
            cells.reset();
            int it = cells.equilibrium();
            assertTrue(it < SurfaceFillIn.MAX_ITERATIONS / 2, "seed " + seed + " iterations " + it);
            double[] ref = doubleSolve(stage.gate(), m, n);
            double err = 0, max = 0;
            for (int k = 0; k < ref.length; k++) {
                err = Math.max(err, Math.abs(cells.activity()[k] - ref[k]));
                max = Math.max(max, Math.abs(ref[k]));
            }
            assertTrue(err / max < 4e-6, "seed " + seed + " relative error " + err / max);
        }
    }

    /**
     * Grid refinement. With no boundary signal every link has conductance mu, and a step input X = 0 | 1 on a two-row strip has the
     * continuum solution z = 1 - 0.5 exp(-x / lambda) on the bright side with lambda^2 = mu (lattice units). Halving the spacing at a fixed
     * physical lambda (mu 16 on 160 columns, 64 on 320, 256 on 640: lambda 4, 8 and 16 cells, the step at the same physical place) must
     * cut the error against that solution by four, the order of the five-point stencil. Measured: errors 3.3e-3, 9.0e-4 and 2.3e-4, ratios 3.65 and 3.84,
     * approaching four from below. The solver's own error (4e-6 of the largest activity) is far under all three.
     */
    @Test
    void halvingTheSpacingCutsTheErrorAgainstTheContinuumStepByFour() {
        double coarse = stepError(160, 16f), fine = stepError(320, 64f), finer = stepError(640, 256f);
        assertTrue(coarse > 1e-3 && coarse < 5e-3, "coarse error " + coarse);
        double first = coarse / fine, second = fine / finer;
        assertTrue(first > 3.4 && first < 4.4, "error ratio " + first + " (" + coarse + ", " + fine + ")");
        assertTrue(second > first && second < 4.4, "error ratio " + second + " (" + fine + ", " + finer + ")");
    }

    /** Largest difference, over the bright half's cell centres, between the solved step and z = 1 - 0.5 exp(-x / lambda), x in cells. */
    private static double stepError(int cols, float mu) {
        var gate = new BoundaryGate(new FillingInParams(1f, mu, 1f), 2, cols);
        gate.gate(new float[gate.boundaryCells()]);
        float[] x = new float[2 * cols];
        for (int i = 0; i < 2; i++) {
            for (int j = cols / 2; j < cols; j++) x[i * cols + j] = 1f;
        }
        var cells = new SurfaceFillIn(gate);
        cells.load(x);
        cells.reset();
        assertTrue(cells.equilibrium() < SurfaceFillIn.MAX_ITERATIONS);
        double lambda = Math.sqrt(mu), err = 0;
        for (int j = cols / 2; j < cols; j++) {
            double xx = j - cols / 2 + 0.5;
            err = Math.max(err, Math.abs(cells.activity()[j] - (1 - 0.5 * Math.exp(-xx / lambda))));
        }
        return err;
    }

    /** {@code (I + L) z = x} by conjugate gradient in double with the Jacobi preconditioner, to a relative residual of 1e-13. */
    static double[] doubleSolve(BoundaryGate g, float[] x, int n) {
        int cells = n * n;
        double[] z = new double[cells], r = new double[cells], p = new double[cells], ap = new double[cells], inv = new double[cells];
        double bn = 0;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double d = 1;
                if (j > 0) d += g.east(i, j - 1);
                if (j < n - 1) d += g.east(i, j);
                if (i > 0) d += g.south(i - 1, j);
                if (i < n - 1) d += g.south(i, j);
                inv[i * n + j] = 1 / d;
                r[i * n + j] = x[i * n + j];
                bn += (double) x[i * n + j] * x[i * n + j];
            }
        }
        double rz = 0;
        for (int k = 0; k < cells; k++) {
            p[k] = inv[k] * r[k];
            rz += r[k] * p[k];
        }
        for (int it = 0; it < 20000; it++) {
            double dap = 0;
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    int at = i * n + j;
                    double acc = p[at];
                    if (j > 0) acc += g.east(i, j - 1) * (p[at] - p[at - 1]);
                    if (j < n - 1) acc += g.east(i, j) * (p[at] - p[at + 1]);
                    if (i > 0) acc += g.south(i - 1, j) * (p[at] - p[at - n]);
                    if (i < n - 1) acc += g.south(i, j) * (p[at] - p[at + n]);
                    ap[at] = acc;
                    dap += p[at] * acc;
                }
            }
            double alpha = rz / dap, rn = 0, next = 0;
            for (int k = 0; k < cells; k++) {
                z[k] += alpha * p[k];
                r[k] -= alpha * ap[k];
                rn += r[k] * r[k];
            }
            if (Math.sqrt(rn) < 1e-13 * Math.sqrt(bn)) break;
            for (int k = 0; k < cells; k++) next += r[k] * inv[k] * r[k];
            double beta = next / rz;
            rz = next;
            for (int k = 0; k < cells; k++) p[k] = inv[k] * r[k] + beta * p[k];
        }
        return z;
    }
}
