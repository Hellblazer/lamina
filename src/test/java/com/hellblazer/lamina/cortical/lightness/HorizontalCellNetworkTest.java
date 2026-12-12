// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Solver tests for eqs A4-A8: hand solutions, the analytic uniform fixed point, and the explicit integrator against the production solver. */
class HorizontalCellNetworkTest {

    static final LightnessParams P = LightnessParams.paper();

    @Test
    void permeabilityIsA7() {
        var hc = new HorizontalCellNetwork(P.withEpsH(1), 2, 2);
        assertEquals(1f / (1f + (float) Math.exp(-8.0)), hc.permeability(0f), 1e-6f); // |dS| = 0: u = -beta / lambda = -8
        assertEquals(0.5f, hc.permeability(P.betaP()), 1e-6f); // |dS| = beta_p: the midpoint
        assertEquals(0f, hc.permeability(0.5f), 1e-12f); // far above beta_p: closed
        // the printed form, -1 / (1 + exp[-u]) + 1, at an arbitrary point
        float diff = 0.1f;
        double u = (diff - 0.08) / 0.01;
        assertEquals(-1 / (1 + Math.exp(-u)) + 1, hc.permeability(diff), 1e-6);
    }

    @Test
    void permeabilityTableTracksA7ToBelowTwoMillionths() {
        var hc = new HorizontalCellNetwork(P.withEpsH(1), 2, 2);
        float worst = 0f;
        for (float d = 0f; d < 0.7f; d += 3.3e-5f) {
            worst = Math.max(worst, Math.abs(hc.lookup(d) - hc.permeability(d)));
        }
        assertTrue(worst < 2e-6f, "worst table error " + worst);
        assertEquals(0f, hc.lookup(5f), 0f); // far past the table
    }

    @Test
    void modulationIsA4AndA5() {
        var hc = new HorizontalCellNetwork(P.withEpsH(1), 2, 2);
        // h = 0: H = 0, f = Bh e^0 = 0.05, S = s / (0.05 (2.5 - s) + 1); at s = 1: 1 / (0.075 + 1)
        assertEquals(1f / 1.075f, hc.modulate(1f, 0f), 1e-6f);
        // h = 0.1 = bH: H = aH / 2 = 3; f = 0.05 e^3
        double f = 0.05 * Math.exp(3);
        assertEquals(1 / (f * 1.5 + 1), hc.modulate(1f, 0.1f), 1e-5);
        // the sigmoid saturates at aH
        assertEquals(6f, hc.sigmoid(100f), 1e-3f);
    }

    @Test
    void twoCellsByHand() {
        // Bh = 0: S = s, so A6 is linear. Two cells in reach of each other: P = p(|s1 - s2|).
        // (1 + p)(h1) - p h2 = s1 and (1 + p) h2 - p h1 = s2: h1 + h2 = s1 + s2, (1 + 2 p)(h1 - h2) = s1 - s2.
        var hc = new HorizontalCellNetwork(P.withEpsH(1).withBh(0f), 1, 2);
        float[] light = {0.30f, 0.34f};
        int steps = hc.settle(light, 400, 1e-7f);
        assertTrue(steps > 0, "settle did not converge");
        double p = 1 / (1 + Math.exp((0.04 - 0.08) / 0.01));
        double sum = 0.64, diff = -0.04 / (1 + 2 * p);
        assertEquals((sum + diff) / 2, hc.hc(0, 0), 1e-5);
        assertEquals((sum - diff) / 2, hc.hc(0, 1), 1e-5);
        assertTrue(hc.residual(light) < 1e-4f);
    }

    @Test
    void aStepEdgeClosesTheJunctionAndKeepsTheLevels() {
        // two cells whose inputs differ by 1.0 >> beta_p: P ~ 0, so each h is its own S (leak 1, input S)
        var hc = new HorizontalCellNetwork(P.withEpsH(1).withBh(0f), 1, 2);
        float[] light = {0.2f, 1.2f};
        hc.settle(light, 400, 1e-7f);
        assertEquals(0.2f, hc.hc(0, 0), 1e-4f);
        assertEquals(1.2f, hc.hc(0, 1), 1e-4f);
    }

    @Test
    void uniformInputHasTheAnalyticFixedPoint() {
        // uniform s: S is uniform, every P = 1, the diffusion term is 0, so A6 is h = S(h) = s / (f(H(h)) (Bs - s) + 1)
        float s0 = 1.0f;
        var hc = new HorizontalCellNetwork(P.withEpsH(2), 8, 8);
        float[] light = new float[64];
        java.util.Arrays.fill(light, s0);
        assertTrue(hc.settle(light, 400, 1e-7f) > 0);
        // bisection on g(h) = S(h) - h, decreasing in h
        double lo = 0, hi = s0;
        for (int i = 0; i < 100; i++) {
            double mid = (lo + hi) / 2;
            double hh = mid * mid;
            double sig = 6 * hh / (0.01 + hh);
            double sOut = s0 / (0.05 * Math.exp(sig) * (2.5 - s0) + 1);
            if (sOut > mid) lo = mid; else hi = mid;
        }
        float expected = (float) ((lo + hi) / 2);
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                assertEquals(expected, hc.hc(r, c), 1e-4f);
            }
        }
        assertTrue(hc.residual(light) < 1e-4f);
    }

    /** A bright half and a dark half with a ramp of noise; Mondrian-like enough to open and close junctions. */
    static float[] twoRegions(int rows, int cols, float dark, float bright) {
        float[] out = new float[rows * cols];
        var rnd = new java.util.Random(3);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                out[r * cols + c] = (c < cols / 2 ? dark : bright) * (1f + 0.02f * (rnd.nextFloat() - 0.5f));
            }
        }
        return out;
    }

    @Test
    void explicitIntegratorAtTheStableStepReachesTheProductionSolversFixedPoint() {
        int rows = 12, cols = 16;
        var params = P.withEpsH(3);
        float[] light = twoRegions(rows, cols, 0.2f, 2.0f);
        var implicit = new HorizontalCellNetwork(params, rows, cols);
        // 1e-5: the right side of A6 is read at the returned state; the FP32 floor of this 12 x 16 grid is about 1e-6 (measured: 1e-6 is reached, 3e-7 is not), so 1e-5 is a decade above it
        assertTrue(implicit.settle(light, 400, 1e-5f) > 0);
        float[] want = new float[rows * cols];
        implicit.copyHc(want);

        var explicit = new HorizontalCellNetwork(params, rows, cols);
        float[] prev = new float[rows * cols], cur = new float[rows * cols];
        int steps = 0;
        float dt = 0f;
        for (; steps < 20000; steps++) {
            explicit.copyHc(prev);
            if (steps == 0) {
                dt = 1e-3f; // below any bound of this grid (|N| = 28)
            }
            explicit.explicitStep(light, dt);
            explicit.copyHc(cur);
            float change = 0f;
            for (int i = 0; i < cur.length; i++) change = Math.max(change, Math.abs(cur[i] - prev[i]));
            if (steps > 10 && change < 1e-7f) break;
            // grow the step toward half the bound, as an adaptive explicit integrator would
            dt = Math.min(dt * 1.05f, 0.5f * explicit.stableDt());
        }
        assertTrue(steps < 20000, "explicit integration did not settle");
        explicit.copyHc(cur);
        float worst = 0f;
        for (int i = 0; i < cur.length; i++) worst = Math.max(worst, Math.abs(cur[i] - want[i]));
        assertEquals(0f, worst, 2e-3f);
        assertTrue(explicit.residual(light) < 1e-3f);
        assertTrue(implicit.residual(light) < 1e-3f);
    }

    @Test
    void explicitStepRefusesPastTheGershgorinBound() {
        int rows = 12, cols = 16;
        var hc = new HorizontalCellNetwork(P.withEpsH(3), rows, cols);
        float[] light = twoRegions(rows, cols, 0.2f, 2.0f);
        hc.residual(light); // computes P
        float bound = hc.stableDt();
        // d_max <= |N| = 28 (disc of radius 3), so the bound is at least 2 / (1 + 2 * 28); closed junctions raise it
        assertTrue(bound >= 2f / 57f - 1e-7f && bound <= 2f, "bound " + bound);
        assertThrows(IllegalArgumentException.class, () -> hc.explicitStep(light, 4f * bound));
    }

    @Test
    void thePseudoTimeStepDoesNotChangeTheFixedPoint() {
        int rows = 10, cols = 14;
        float[] light = twoRegions(rows, cols, 0.3f, 1.8f);
        float[] steps = {0.25f, 0.5f, 1f};
        float[][] out = new float[steps.length][rows * cols];
        for (int k = 0; k < steps.length; k++) {
            var hc = new HorizontalCellNetwork(P.withEpsH(3), rows, cols);
            hc.pseudoTimeStep(steps[k]);
            assertTrue(hc.settle(light, 800, 1e-6f) > 0);
            hc.copyHc(out[k]);
        }
        for (int k = 1; k < steps.length; k++) {
            for (int i = 0; i < out[0].length; i++) assertEquals(out[0][i], out[k][i], 1e-3f);
        }
    }

    @Test
    void stepControlKeepsALargeMaximumStepFromChatteringOnABrightIsland() {
        // S and P are taken from the previous pseudo-time step. On a bright island whose junctions sit near beta_p the lagged
        // loop overshoots at a step of 0.25 or more and alternates between two states (measured on this display with the step
        // fixed); the controlled step halves on a reversal and settles. The grid is the 60 x 60 display of the finding.
        int n = 60;
        float[] img = new float[n * n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                boolean patch = ((i > 12 && i < 21) || (i > 39 && i < 48)) && j > 25 && j < 35;
                img[i * n + j] = (patch ? 0.3f : 0.1f) * (1f + i * (200f / n) / 125f);
            }
        }
        var pr = new PhotoreceptorAdaptation(P, n * n);
        pr.load(img);
        pr.settle();
        float[] light = new float[n * n];
        pr.outerSegment(light);
        var hc = new HorizontalCellNetwork(P, n, n);
        hc.pseudoTimeStep(4f);
        int steps = hc.settle(light, 300, 1e-4f);
        assertTrue(steps > 0 && steps < 150, "steps " + steps);
        assertTrue(hc.residual(light) < 1e-3f, "residual " + hc.residual(light));
    }

    @Test
    void feedbackLowersTheBrightRegionMoreThanTheDark() {
        // Fig 2: the HCs of the light region deliver more suppressive feedback; S = s / (f(H) (Bs - s) + 1) < s
        int rows = 12, cols = 16;
        var hc = new HorizontalCellNetwork(P.withEpsH(3), rows, cols);
        float[] light = twoRegions(rows, cols, 0.2f, 2.0f);
        assertTrue(hc.settle(light, 400, 1e-5f) > 0);
        float[] s = hc.modulated();
        float dark = s[6 * cols + 2] / light[6 * cols + 2], bright = s[6 * cols + 13] / light[6 * cols + 13];
        assertTrue(bright < dark, "bright " + bright + " dark " + dark);
        assertTrue(bright < 1f && dark <= 1f);
    }

    /** The 60 x 60 mosaic of ten random grays (the 2 x 5 display of the capability harness at a third of its size), light-adapted. */
    private static float[] mosaic(int n, long seed) {
        java.util.Random rnd = new java.util.Random(seed);
        float[] rho = LightnessStimuli.shuffled(LightnessStimuli.ladder(10), rnd);
        float[] img = new float[n * n];
        java.util.Arrays.fill(img, LightnessStimuli.SURROUND_RHO);
        int h = n * 4 / 5 / 2, w = n * 4 / 5 / 5, r0 = n / 10, c0 = n / 10;
        for (int r = 0; r < 2; r++) {
            for (int c = 0; c < 5; c++) {
                for (int i = r0 + r * h; i < r0 + (r + 1) * h; i++) {
                    for (int j = c0 + c * w; j < c0 + (c + 1) * w; j++) img[i * n + j] = rho[r * 5 + c] * LightnessStimuli.FIELD_E;
                }
            }
        }
        var pr = new PhotoreceptorAdaptation(P, n * n);
        pr.load(img);
        pr.settle();
        float[] light = new float[n * n];
        pr.outerSegment(light);
        return light;
    }

    /**
     * The flag. The earlier solver stopped on the size of its own last step and solved each step to a residual relative to h / dt, which is
     * 1000 at the smallest step: on this display (seed 5) the conjugate gradient left the step at zero, the loop reported convergence, and
     * the right side of A6 was 8e-2 against a tolerance of 1e-4 (12 of 12 seeds of this family ended above 9e-4). The flag now reads the right
     * side of A6 at the returned state.
     */
    @Test
    void settleReportsConvergenceOnlyWhenTheRightSideOfA6IsBelowTolerance() {
        int n = 60;
        float[] light = mosaic(n, 5);
        var hc = new HorizontalCellNetwork(P, n, n);
        int steps = hc.settle(light, 400, 1e-4f);
        assertTrue(steps > 0, "steps " + steps);
        float fresh = hc.residual(light);
        assertTrue(fresh < 1e-4f, "right side of A6 " + fresh);
        assertEquals(fresh, hc.lastResidual(), 1e-7f);
        // a budget that is too short is reported as not reached, with the residual still above the tolerance
        var cut = new HorizontalCellNetwork(P, n, n);
        assertEquals(-5, cut.settle(light, 5, 1e-4f));
        assertTrue(cut.lastResidual() >= 1e-4f && cut.residual(light) >= 1e-4f, "residual " + cut.lastResidual());
    }

    /** The neighbour count and the explicit stability bound of the class note: 528 lattice points in the radius-13 disc, 2 / (1 + 2 d_max) = 1.89e-3 on a uniform field. */
    @Test
    void theNeighbourCountAndTheStableStepAreThoseOfTheNote() {
        var hc = new HorizontalCellNetwork(P, 200, 200);
        assertEquals(528, hc.neighbours());
        float[] light = new float[200 * 200];
        java.util.Arrays.fill(light, 1f);
        hc.residual(light);
        assertEquals(1.89e-3f, hc.stableDt(), 1e-5f);
    }

    /**
     * The stop is on the right side of A6 and not on how far one step moved h. With the pseudo-time step held at 1e-3 a step
     * moves h by at most 1e-3 of F, far under any tolerance, while F itself is still large: the first stop rule, which read
     * the change, declared this converged after the first step (probe p3 of the tests audit, a stop rule 100 times looser, was
     * caught by no other test).
     */
    @Test
    void aTinyStepDoesNotMakeASettleLookConverged() {
        int n = 60;
        float[] light = mosaic(n, 5);
        var hc = new HorizontalCellNetwork(P, n, n);
        hc.pseudoTimeStep(1e-3f);
        int steps = hc.settle(light, 3, 1e-4f);
        assertEquals(-3, steps);
        float fresh = hc.residual(light);
        assertTrue(fresh > 1e-2f, "F is still " + fresh + " after three steps of 1e-3");
        assertEquals(fresh, hc.lastResidual(), 1e-6f);
    }

    /**
     * The 1e-4 stop is at the solution to the accuracy of the measures. The comparison state is the best the solver can reach, not a
     * tighter tolerance: the right side of A6 has an FP32 floor on these grids (it wanders between 1.4e-5 and 3.3e-5 on seeds 5 to 7
     * over 300, 600 and 1200 steps, about 1e-6 on the 12 x 16 grid of the explicit-integrator test, and 3.9e-5 to 6.0e-5 on the 200 x
     * 200 displays at the cap of 400 steps), so a tolerance of 1e-5 is never reached and one of 3e-5 is reached on some seeds and not on others. A tolerance of
     * 1e-7 is under every floor: the run goes to its cap and returns minus the cap, with the state at the floor.
     */
    @Test
    void theStateAtTheToleranceIsTheStateAtTheFloorToTheAccuracyOfTheMeasuresOnTheMosaic() {
        int n = 60;
        for (long seed : new long[] {5, 6, 7}) {
            float[] light = mosaic(n, seed);
            var loose = new HorizontalCellNetwork(P, n, n);
            var floor = new HorizontalCellNetwork(P, n, n);
            assertTrue(loose.settle(light, 600, 1e-4f) > 0, "seed " + seed);
            assertEquals(-600, floor.settle(light, 600, 1e-7f), "1e-7 is under the FP32 floor, so the run ends at its cap (seed " + seed + ")");
            // the floor state is at a solution, to the measured floor of this grid
            assertTrue(floor.lastResidual() > 1e-6f && floor.lastResidual() < 5e-5f, "seed " + seed + " residual at the cap " + floor.lastResidual());
            float[] a = new float[n * n], b = new float[n * n];
            loose.copyHc(a);
            floor.copyHc(b);
            float h = 0f, s = 0f;
            for (int k = 0; k < a.length; k++) h = Math.max(h, Math.abs(a[k] - b[k]));
            for (int k = 0; k < a.length; k++) s = Math.max(s, Math.abs(loose.modulated()[k] - floor.modulated()[k]));
            assertTrue(s < 2e-3f, "seed " + seed + " max |dS| " + s + ", max |dh| " + h);
        }
    }

    /**
     * Seed 3004 with ten patches, the display on which the first stop rule declared convergence at a residual of 1.3e-2 against
     * a tolerance of 1e-4 (tests audit; docs/lightness/README.md D2). 200 x 200, about 20 seconds, so slow: run it with
     * {@code -Dsurefire.excludedGroups=none -Dtest=HorizontalCellNetworkTest}. The residual at the returned state, read fresh, is
     * under the tolerance, and the state at the floor (a run to the cap) gives the same lightness to 1e-3 of white.
     */
    @Test
    @Tag("slow")
    void theSeed3004DisplayIsAtASolutionWhenSettleSaysSo() {
        float[] img = LightnessStimuli.articulation(10, 3004).image();
        var loose = new LightnessFrontEnd(P, 200, 200);
        int steps = loose.process(img, 1e-4f);
        assertTrue(steps > 0, "steps " + steps);
        float fresh = loose.horizontal().residual(loose.lightAdapted());
        assertTrue(fresh < 1e-4f, "right side of A6 at the returned state " + fresh);
        assertEquals(fresh, loose.horizontal().lastResidual(), 1e-7f);
        // 1e-7 is under the FP32 floor of this grid (3.9e-5 to 6.0e-5 on three of the capability displays): the run goes to its cap of 400 steps
        var tight = new LightnessFrontEnd(P, 200, 200);
        assertEquals(-400, tight.process(img, 1e-7f, 400));
        assertTrue(tight.horizontal().lastResidual() < 1e-4f, "residual at the cap " + tight.horizontal().lastResidual());
        float worst = 0f;
        for (int k = 0; k < img.length; k++) worst = Math.max(worst, Math.abs(loose.lightness()[k] - tight.lightness()[k]) / P.white());
        assertTrue(worst < 1e-3f, "lightness differs by " + worst + " of white");
    }

    /**
     * The harness display that needed the most steps: seed 3000, black frame (the insulation measure). Its solve takes 407 steps, so at the
     * front end's old cap of 400 it returned a state whose right side of A6 was 0.88 and the capability harness did not say so. The solve
     * now ends under the tolerance within the front end's cap.
     */
    @Test
    @Tag("slow")
    void theSlowestHarnessDisplayReachesTheToleranceWithinTheFrontEndCap() {
        float[] img = LightnessStimuli.insulated(3000, LightnessStimuli.BLACK).image();
        var fe = new LightnessFrontEnd(P, 200, 200);
        int steps = fe.process(img, 1e-4f);
        assertTrue(steps > 0, "steps " + steps);
        assertTrue(fe.horizontal().lastResidual() < 1e-4f, "right side of A6 " + fe.horizontal().lastResidual());
        assertTrue(steps > 400, "this display is the one that did not fit in 400 steps (" + steps + ")");
    }
}
