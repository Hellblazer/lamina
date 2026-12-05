// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;



import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Solver tests for ShuntingCompetition — K&G 2014 Eq(2).
 *
 * <p>ODE: dx_i/dt = -A*x_i + (B - x_i)*I_i - (x_i + C) * sum_{j!=i} f(x_j)
 *
 * <p>Tests drive the production class directly (RDR-031 rule).
 */
class ShuntingCompetitionSolverTest {

    private static final float TOLERANCE = 1e-4f;
    private static final float DT = 0.01f;

    @Test
    @DisplayName("Test 1: Analytical equilibrium — isolated node, no off-surround")
    void testAnalyticalEquilibrium() {
        // Single node: off-surround is always zero
        // dx/dt = -A*x + (B - x)*I = 0  =>  x* = B*I / (A + I)
        var sc = new ShuntingCompetition(1);
        // A=0.7 (default), B=1.0 (default), I=0.01
        var I = 0.01f;
        var input = new float[] { I };

        // Drive to equilibrium
        for (int i = 0; i < 5000; i++) {
            sc.step(input, DT);
        }

        // Expected: x* = B*I / (A + I) = 1.0*0.01 / (0.7 + 0.01) = 0.01/0.71 ≈ 0.01408
        var expected = sc.B * I / (sc.A + I);
        assertEquals(expected, sc.x[0], 0.001f,
                     "Isolated node should converge to B*I/(A+I)");
    }

    @Test
    @DisplayName("Test 2: Primacy gradient — earlier items dominate")
    void testPrimacyGradient() {
        var sc = new ShuntingCompetition(3);
        var dt = 0.005f; // smaller dt for stability with competition

        // Phase 1: Only node 0 receives input
        var input1 = new float[] { 0.5f, 0.0f, 0.0f };
        for (int i = 0; i < 500; i++) {
            sc.step(input1, dt);
        }

        // Phase 2: Nodes 0 and 1 receive input
        var input2 = new float[] { 0.5f, 0.5f, 0.0f };
        for (int i = 0; i < 500; i++) {
            sc.step(input2, dt);
        }

        // Phase 3: All three nodes receive input
        var input3 = new float[] { 0.5f, 0.5f, 0.5f };
        for (int i = 0; i < 500; i++) {
            sc.step(input3, dt);
        }

        // Node 0 was activated first, so it should have highest activation
        // Node 1 second, node 2 last
        assertTrue(sc.x[0] > sc.x[1],
                   "Node 0 (earliest) should have higher activation than node 1: "
                   + sc.x[0] + " > " + sc.x[1]);
        assertTrue(sc.x[1] > sc.x[2],
                   "Node 1 should have higher activation than node 2 (latest): "
                   + sc.x[1] + " > " + sc.x[2]);
    }

    @Test
    @DisplayName("Test 3: Dynamics equation correctness — single step term-by-term")
    void testDynamicsEquation() {
        var sc = new ShuntingCompetition(3);
        // Set known state
        sc.x[0] = 0.3f;
        sc.x[1] = 0.5f;
        sc.x[2] = 0.1f;

        var input = new float[] { 0.2f, 0.1f, 0.4f };

        // Record state before step
        var x0_before = sc.x[0];
        var x1_before = sc.x[1];
        var x2_before = sc.x[2];

        sc.step(input, DT);

        // Manually compute expected values for node 0:
        // off-surround_0 = f(x1) + f(x2) = max(0, 0.5) + max(0, 0.1) = 0.6
        var offSurround0 = Math.max(0f, x1_before) + Math.max(0f, x2_before);
        var dx0 = -sc.A * x0_before + (sc.B - x0_before) * input[0] - (x0_before + sc.C) * offSurround0;
        var expected0 = x0_before + dx0 * DT;
        expected0 = Math.max(-sc.C, Math.min(sc.B, expected0));

        assertEquals(expected0, sc.x[0], TOLERANCE,
                     "Node 0 should match ODE term-by-term");

        // Node 1:
        var offSurround1 = Math.max(0f, x0_before) + Math.max(0f, x2_before);
        var dx1 = -sc.A * x1_before + (sc.B - x1_before) * input[1] - (x1_before + sc.C) * offSurround1;
        var expected1 = x1_before + dx1 * DT;
        expected1 = Math.max(-sc.C, Math.min(sc.B, expected1));

        assertEquals(expected1, sc.x[1], TOLERANCE,
                     "Node 1 should match ODE term-by-term");

        // Node 2:
        var offSurround2 = Math.max(0f, x0_before) + Math.max(0f, x1_before);
        var dx2 = -sc.A * x2_before + (sc.B - x2_before) * input[2] - (x2_before + sc.C) * offSurround2;
        var expected2 = x2_before + dx2 * DT;
        expected2 = Math.max(-sc.C, Math.min(sc.B, expected2));

        assertEquals(expected2, sc.x[2], TOLERANCE,
                     "Node 2 should match ODE term-by-term");
    }

    @Test
    @DisplayName("Test 4: Bounds enforcement — activity stays in [-C, B]")
    void testBoundsEnforcement() {
        var sc = new ShuntingCompetition(2);
        sc.C = 0.2f; // Non-zero lower saturation depth

        // Artificially push above B
        sc.x[0] = sc.B + 1.0f;
        sc.x[1] = 0.0f;
        sc.step(new float[] { 0.0f, 0.0f }, DT);
        assertTrue(sc.x[0] <= sc.B,
                   "Activity should not exceed B after step");

        // Artificially push below -C
        sc.x[0] = -sc.C - 1.0f;
        sc.x[1] = 0.0f;
        sc.step(new float[] { 0.0f, 0.0f }, DT);
        assertTrue(sc.x[0] >= -sc.C,
                   "Activity should not go below -C after step");

        // Drive with strong competition to test clamping under dynamics
        sc.reset();
        sc.x[0] = 0.0f;
        sc.x[1] = 1.0f; // Strong competitor
        // Node 0 gets no input but strong off-surround from node 1
        for (int i = 0; i < 1000; i++) {
            sc.step(new float[] { 0.0f, 1.0f }, DT);
        }
        assertTrue(sc.x[0] >= -sc.C,
                   "Activity should remain >= -C under strong competition");
        assertTrue(sc.x[1] <= sc.B,
                   "Activity should remain <= B even with strong input");
    }

    @Test
    @DisplayName("Test 6: Symmetric equilibrium — 3 equal inputs converge to analytical value")
    void testSymmetricEquilibriumQuantitative() {
        // 3 nodes with identical constant input — validates quantitative equilibrium
        // for the competitive case (relates to K&G 2014 Fig 3A regime).
        //
        // At equilibrium with 3 identical nodes, each has off-surround = 2*x from the other two.
        // dx/dt = 0 = -A*x + (B-x)*I - (x+C)*2*x
        // With A=0.7, B=1.0, C=0.0, I=0.01:
        // 0 = -0.7x + (1-x)*0.01 - 2x^2
        // 0 = -2x^2 - 0.71x + 0.01
        // Quadratic: 2x^2 + 0.71x - 0.01 = 0
        // x = (-0.71 + sqrt(0.71^2 + 4*2*0.01)) / (2*2)
        //   = (-0.71 + sqrt(0.5841)) / 4
        //   = (-0.71 + 0.7643) / 4 = 0.01358
        var sc = new ShuntingCompetition(3);
        var I = 0.01f;
        var input = new float[] { I, I, I };

        for (int t = 0; t < 10_000; t++) {
            sc.step(input, DT);
        }

        // Analytical equilibrium for 3 equal nodes
        float a = 2f;
        float b = sc.A + I;
        float c = -sc.B * I;
        float xStar = (-b + (float) Math.sqrt(b * b - 4 * a * c)) / (2 * a);

        for (int i = 0; i < 3; i++) {
            assertEquals(xStar, sc.x[i], 0.001f,
                         "Node " + i + " should converge to symmetric equilibrium " + xStar);
        }
    }

    @Test
    @DisplayName("Test 5: Winner-take-all — strong input suppresses competitors")
    void testWinnerTakeAll() {
        var sc = new ShuntingCompetition(3);

        // Give node 1 a much stronger input than the others
        var input = new float[] { 0.1f, 1.0f, 0.1f };

        // Run to near-equilibrium
        for (int i = 0; i < 5000; i++) {
            sc.step(input, DT);
        }

        // Node 1 should dominate
        assertTrue(sc.x[1] > sc.x[0],
                   "Winner (node 1) should have higher activation than node 0: "
                   + sc.x[1] + " > " + sc.x[0]);
        assertTrue(sc.x[1] > sc.x[2],
                   "Winner (node 1) should have higher activation than node 2: "
                   + sc.x[1] + " > " + sc.x[2]);

        // Losers should be suppressed near zero or below
        assertTrue(sc.x[0] < 0.1f,
                   "Loser (node 0) should be suppressed: " + sc.x[0]);
        assertTrue(sc.x[2] < 0.1f,
                   "Loser (node 2) should be suppressed: " + sc.x[2]);
    }

}
