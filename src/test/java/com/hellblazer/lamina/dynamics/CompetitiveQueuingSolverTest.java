// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;


import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Solver tests for CompetitiveQueuing — K&G 2014 Eqs(2,3,7).
 *
 * <p>Composes ShuntingCompetition (Eq 2) + HabituativeTransmitter (Eq 7)
 * to produce transmitter-gated competitive queuing with sequential readout.
 *
 * <p>Shunting competition: dx_i/dt = -A*x_i + (B - x_i)*I_i - (x_i + C) * sum_{j!=i} f(x_j)
 * <p>Habituative transmitter: dZ_i/dt = epsilon*(1 - Z_i) - Z_i*(lambda*x_i + mu*x_i^2)
 * <p>Gated output: y_i = g(x_i) * Z_i, where g(x) = max(0, x)
 *
 * <p>Tests drive the production class directly (RDR-031 rule).
 *
 * @author Hal Hildebrand
 */
class CompetitiveQueuingSolverTest {

    private static final float TOLERANCE = 1e-4f;
    private static final float DT = 0.005f; // smaller dt for stability with competition

    @Test
    @DisplayName("Test 1: Primacy gradient — store 3 items sequentially, x_1 > x_2 > x_3")
    void testPrimacyGradient() {
        var cq = new CompetitiveQueuing(3);

        // Phase 1: Only node 0 receives input
        var input1 = new float[] { 0.5f, 0.0f, 0.0f };
        for (int i = 0; i < 300; i++) {
            cq.step(input1, DT);
        }

        // Phase 2: Nodes 0 and 1 receive input
        var input2 = new float[] { 0.5f, 0.5f, 0.0f };
        for (int i = 0; i < 300; i++) {
            cq.step(input2, DT);
        }

        // Phase 3: All three nodes receive input
        var input3 = new float[] { 0.5f, 0.5f, 0.5f };
        for (int i = 0; i < 300; i++) {
            cq.step(input3, DT);
        }

        // Node 0 was activated first, so it should have highest activation
        assertTrue(cq.competition.x[0] > cq.competition.x[1],
                   "Node 0 (earliest) should have higher activation than node 1: "
                   + cq.competition.x[0] + " > " + cq.competition.x[1]);
        assertTrue(cq.competition.x[1] > cq.competition.x[2],
                   "Node 1 should have higher activation than node 2 (latest): "
                   + cq.competition.x[1] + " > " + cq.competition.x[2]);
    }

    @Test
    @DisplayName("Test 2: Transmitter-gated output — y = g(x)*Z, primacy order with negligible depletion")
    void testTransmitterGatedOutput() {
        var cq = new CompetitiveQueuing(3);
        // Negligible depletion: Z stays near 1.0, so y ≈ x preserves primacy order
        cq.transmitter.lambda = 0.001f;
        cq.transmitter.mu = 0.01f;

        // Establish primacy gradient
        var input1 = new float[] { 0.5f, 0.0f, 0.0f };
        for (int i = 0; i < 300; i++) {
            cq.step(input1, DT);
        }
        var input2 = new float[] { 0.5f, 0.5f, 0.0f };
        for (int i = 0; i < 300; i++) {
            cq.step(input2, DT);
        }
        var input3 = new float[] { 0.5f, 0.5f, 0.5f };
        float[] y = null;
        for (int i = 0; i < 300; i++) {
            y = cq.step(input3, DT);
        }

        // With negligible depletion, Z ≈ 1 for all nodes, so y ≈ x
        // Primacy gradient dominates: y[0] > y[1] > y[2]
        assertTrue(y[0] > y[1],
                   "Gated output y[0] > y[1] with negligible depletion: " + y[0] + " > " + y[1]);
        assertTrue(y[1] > y[2],
                   "Gated output y[1] > y[2] with negligible depletion: " + y[1] + " > " + y[2]);

        // All Z values should be near 1.0
        for (int i = 0; i < 3; i++) {
            assertTrue(cq.transmitter.z[i] > 0.9f,
                       "Z[" + i + "] should remain near 1.0 with negligible depletion: " + cq.transmitter.z[i]);
        }

        // Verify gated output formula: y_i = max(0, x_i) * z_i
        for (int i = 0; i < 3; i++) {
            float expected = Math.max(0f, cq.competition.x[i]) * cq.transmitter.z[i];
            assertEquals(expected, y[i], TOLERANCE,
                         "y[" + i + "] should equal max(0, x[" + i + "]) * z[" + i + "]");
        }
    }

    @Test
    @DisplayName("Test 3: Sequential readout — suppress winner, next item becomes active")
    void testSequentialReadout() {
        var cq = new CompetitiveQueuing(3);
        // Negligible depletion during storage so primacy gradient dominates
        cq.transmitter.lambda = 0.001f;
        cq.transmitter.mu = 0.01f;

        // Storage phase: establish primacy gradient
        var input1 = new float[] { 0.5f, 0.0f, 0.0f };
        for (int i = 0; i < 300; i++) {
            cq.step(input1, DT);
        }
        var input2 = new float[] { 0.5f, 0.5f, 0.0f };
        for (int i = 0; i < 300; i++) {
            cq.step(input2, DT);
        }
        var input3 = new float[] { 0.5f, 0.5f, 0.5f };
        for (int i = 0; i < 300; i++) {
            cq.step(input3, DT);
        }

        // Initial winner should be node 0 (highest primacy, Z near 1.0)
        assertEquals(0, cq.getWinner(),
                     "Initial winner should be node 0 (highest primacy)");

        // Readout: suppress winner by removing its input.
        // Node 0's activity decays, nodes 1 and 2 maintain input.
        var readout1 = new float[] { 0.0f, 0.5f, 0.5f };
        for (int i = 0; i < 500; i++) {
            cq.step(readout1, DT);
        }

        // Node 1 should now be the winner (next in primacy order)
        assertEquals(1, cq.getWinner(),
                     "After suppressing node 0, node 1 should become winner");

        // Suppress node 1
        var readout2 = new float[] { 0.0f, 0.0f, 0.5f };
        for (int i = 0; i < 500; i++) {
            cq.step(readout2, DT);
        }

        // Node 2 should now be the winner
        assertEquals(2, cq.getWinner(),
                     "After suppressing nodes 0 and 1, node 2 should become winner");
    }

    @Test
    @DisplayName("Test 4: Transmitter depletion — higher activity depletes Z faster")
    void testTransmitterDepletionDuringReadout() {
        var cq = new CompetitiveQueuing(3);
        // Use default transmitter params (mu=3.0) for meaningful depletion

        // Establish primacy gradient
        var input1 = new float[] { 0.5f, 0.0f, 0.0f };
        for (int i = 0; i < 300; i++) {
            cq.step(input1, DT);
        }
        var input2 = new float[] { 0.5f, 0.5f, 0.0f };
        for (int i = 0; i < 300; i++) {
            cq.step(input2, DT);
        }
        var input3 = new float[] { 0.5f, 0.5f, 0.5f };
        for (int i = 0; i < 300; i++) {
            cq.step(input3, DT);
        }

        // Node 0 has been active longest and at highest level (primacy).
        // Higher activity → stronger depletion via Z*(lambda*x + mu*x^2).
        // Z[0] should be more depleted than Z[2] (last activated, lowest x).
        assertTrue(cq.transmitter.z[0] < cq.transmitter.z[2],
                   "Z[0] should be more depleted than Z[2] after storage: "
                   + cq.transmitter.z[0] + " < " + cq.transmitter.z[2]);

        // Z ordering should follow inverse primacy: Z[0] < Z[1] < Z[2]
        // because node 0 had highest activity for longest duration
        assertTrue(cq.transmitter.z[0] < cq.transmitter.z[1],
                   "Z[0] < Z[1] (more active → more depleted): "
                   + cq.transmitter.z[0] + " < " + cq.transmitter.z[1]);
        assertTrue(cq.transmitter.z[1] < cq.transmitter.z[2],
                   "Z[1] < Z[2] (more active → more depleted): "
                   + cq.transmitter.z[1] + " < " + cq.transmitter.z[2]);
    }

    @Test
    @DisplayName("Test 5: Dynamics equation correctness — single step dx and dZ match ODEs")
    void testDynamicsEquationCorrectness() {
        var cq = new CompetitiveQueuing(3);

        // Set known state for competition
        cq.competition.x[0] = 0.3f;
        cq.competition.x[1] = 0.5f;
        cq.competition.x[2] = 0.1f;

        // Set known state for transmitter
        cq.transmitter.z[0] = 0.8f;
        cq.transmitter.z[1] = 0.6f;
        cq.transmitter.z[2] = 0.9f;

        var input = new float[] { 0.2f, 0.1f, 0.4f };

        // Record state before step
        float x0 = cq.competition.x[0], x1 = cq.competition.x[1], x2 = cq.competition.x[2];
        float z0 = cq.transmitter.z[0], z1 = cq.transmitter.z[1], z2 = cq.transmitter.z[2];

        float[] y = cq.step(input, DT);

        // --- Verify shunting competition ODE (Eq 2) ---
        // totalF = max(0, x0) + max(0, x1) + max(0, x2) = 0.3 + 0.5 + 0.1 = 0.9
        float totalF = Math.max(0f, x0) + Math.max(0f, x1) + Math.max(0f, x2);

        // Node 0: dx_0 = -A*x0 + (B-x0)*I0 - (x0+C)*(totalF - f(x0))
        float A = cq.competition.A, B = cq.competition.B, C = cq.competition.C;
        float off0 = totalF - Math.max(0f, x0);
        float dx0 = -A * x0 + (B - x0) * input[0] - (x0 + C) * off0;
        float expectedX0 = Math.max(-C, Math.min(B, x0 + dx0 * DT));

        // Node 1
        float off1 = totalF - Math.max(0f, x1);
        float dx1 = -A * x1 + (B - x1) * input[1] - (x1 + C) * off1;
        float expectedX1 = Math.max(-C, Math.min(B, x1 + dx1 * DT));

        // Node 2
        float off2 = totalF - Math.max(0f, x2);
        float dx2 = -A * x2 + (B - x2) * input[2] - (x2 + C) * off2;
        float expectedX2 = Math.max(-C, Math.min(B, x2 + dx2 * DT));

        assertEquals(expectedX0, cq.competition.x[0], TOLERANCE,
                     "x[0] should match shunting ODE term-by-term");
        assertEquals(expectedX1, cq.competition.x[1], TOLERANCE,
                     "x[1] should match shunting ODE term-by-term");
        assertEquals(expectedX2, cq.competition.x[2], TOLERANCE,
                     "x[2] should match shunting ODE term-by-term");

        // --- Verify transmitter ODE (Eq 7) ---
        // Transmitter sees POST-step x values from competition
        float eps = cq.transmitter.epsilon;
        float lam = cq.transmitter.lambda;
        float mu = cq.transmitter.mu;

        // dz_0 = epsilon*(1-z0) - z0*(lambda*x0_new + mu*x0_new^2)
        float dz0 = eps * (1f - z0) - z0 * (lam * expectedX0 + mu * expectedX0 * expectedX0);
        float expectedZ0 = Math.max(0f, Math.min(1f, z0 + dz0 * DT));

        float dz1 = eps * (1f - z1) - z1 * (lam * expectedX1 + mu * expectedX1 * expectedX1);
        float expectedZ1 = Math.max(0f, Math.min(1f, z1 + dz1 * DT));

        float dz2 = eps * (1f - z2) - z2 * (lam * expectedX2 + mu * expectedX2 * expectedX2);
        float expectedZ2 = Math.max(0f, Math.min(1f, z2 + dz2 * DT));

        assertEquals(expectedZ0, cq.transmitter.z[0], TOLERANCE,
                     "z[0] should match transmitter ODE term-by-term");
        assertEquals(expectedZ1, cq.transmitter.z[1], TOLERANCE,
                     "z[1] should match transmitter ODE term-by-term");
        assertEquals(expectedZ2, cq.transmitter.z[2], TOLERANCE,
                     "z[2] should match transmitter ODE term-by-term");

        // --- Verify gated output (Eq 3) ---
        // y_i = max(0, x_i_new) * z_i_new
        assertEquals(Math.max(0f, cq.competition.x[0]) * cq.transmitter.z[0], y[0], TOLERANCE,
                     "y[0] = g(x[0]) * z[0]");
        assertEquals(Math.max(0f, cq.competition.x[1]) * cq.transmitter.z[1], y[1], TOLERANCE,
                     "y[1] = g(x[1]) * z[1]");
        assertEquals(Math.max(0f, cq.competition.x[2]) * cq.transmitter.z[2], y[2], TOLERANCE,
                     "y[2] = g(x[2]) * z[2]");
    }

    @Test
    @DisplayName("Test 6: Composition correctness — identical to standalone ShuntingCompetition + HabituativeTransmitter")
    void testCompositionCorrectness() {
        var cq = new CompetitiveQueuing(3);

        // Standalone instances with identical parameters
        var sc = new ShuntingCompetition(3);
        var ht = new HabituativeTransmitter(3);

        // Ensure parameters match
        sc.A = cq.competition.A;
        sc.B = cq.competition.B;
        sc.C = cq.competition.C;
        ht.epsilon = cq.transmitter.epsilon;
        ht.lambda = cq.transmitter.lambda;
        ht.mu = cq.transmitter.mu;

        var input = new float[] { 0.3f, 0.1f, 0.5f };

        // Run both for multiple steps
        for (int t = 0; t < 500; t++) {
            float[] yComposed = cq.step(input, DT);

            // Standalone: step competition first, then transmitter with competition output
            sc.step(input, DT);
            float[] yStandalone = ht.step(sc.x, DT);

            // x arrays should be identical
            for (int i = 0; i < 3; i++) {
                assertEquals(sc.x[i], cq.competition.x[i], TOLERANCE,
                             "x[" + i + "] mismatch at step " + t);
                assertEquals(ht.z[i], cq.transmitter.z[i], TOLERANCE,
                             "z[" + i + "] mismatch at step " + t);
            }
        }

        // Final state should match exactly
        for (int i = 0; i < 3; i++) {
            assertEquals(sc.x[i], cq.competition.x[i], 0f,
                         "Final x[" + i + "] should be bitwise identical");
            assertEquals(ht.z[i], cq.transmitter.z[i], 0f,
                         "Final z[" + i + "] should be bitwise identical");
        }
    }

    @Test
    @DisplayName("Test 7: K&G 2014 Fig 3A regime — primacy gradient with paper-scale parameters")
    void testKG2014Fig3APrimacyGradient() {
        // K&G 2014 Fig 3A: sequential 3-item encoding produces primacy gradient.
        // The gradient arises from shunting competition + habituative transmitter:
        // earlier items accumulate more activity before competition arrives,
        // AND their transmitter gates are less depleted (less time active).
        var cq = new CompetitiveQueuing(3);
        // Use slow transmitter params so primacy in x dominates gated output
        cq.transmitter.lambda = 0.001f;
        cq.transmitter.mu = 0.01f;

        float I = 0.01f; // K&G 2014 input coefficient

        // Sequential cumulative encoding (items persist in WM)
        float[] phase1 = { I, 0f, 0f };
        for (int t = 0; t < 2000; t++) cq.step(phase1, DT);

        float[] phase2 = { I, I, 0f };
        for (int t = 0; t < 2000; t++) cq.step(phase2, DT);

        float[] phase3 = { I, I, I };
        for (int t = 0; t < 2000; t++) cq.step(phase3, DT);

        // Primacy gradient in raw activity: x_1 > x_2 > x_3
        assertTrue(cq.competition.x[0] > cq.competition.x[1],
                   "x_1 > x_2 (primacy): " + cq.competition.x[0] + " > " + cq.competition.x[1]);
        assertTrue(cq.competition.x[1] > cq.competition.x[2],
                   "x_2 > x_3 (primacy): " + cq.competition.x[1] + " > " + cq.competition.x[2]);

        // Quantitative: activities in K&G 2014 Fig 3A range [0.003, 0.02]
        for (int i = 0; i < 3; i++) {
            assertTrue(cq.competition.x[i] > 0.003f && cq.competition.x[i] < 0.02f,
                       "x[" + i + "]=" + cq.competition.x[i]
                       + " should be in Fig 3A range [0.003, 0.02]");
        }
    }
}
