// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;


import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Solver tests for HabituativeTransmitter — K&G 2014 Eq(7).
 *
 * <p>ODE: dZ_i/dt = epsilon*(1 - Z_i) - Z_i*(lambda*x_i + mu*x_i^2)
 *
 * <p>Tests instantiate the production class directly and verify quantitative
 * agreement with the analytical equilibrium and ODE term structure.
 *
 * @author Hal Hildebrand
 */
class HabituativeTransmitterSolverTest {

    private static final float TOLERANCE = 1e-4f;
    private static final float DT = 0.01f;

    @Test
    @DisplayName("Test 1: Analytical equilibrium — constant x=0.01 converges to Z*~0.885")
    void testAnalyticalEquilibrium() {
        var n = 1;
        var ht = new HabituativeTransmitter(n);
        var x = new float[] { 0.01f };

        // Z* = epsilon / (epsilon + lambda*x + mu*x^2)
        //    = 0.01 / (0.01 + 0.1*0.01 + 3.0*0.0001)
        //    = 0.01 / (0.01 + 0.001 + 0.0003)
        //    = 0.01 / 0.0113 ≈ 0.88496
        var expectedZ = ht.epsilon / (ht.epsilon + ht.lambda * 0.01f + ht.mu * 0.01f * 0.01f);

        // epsilon=0.01 is slow — need ~50s simulated time to converge
        // 50s / 0.01 dt = 50,000 steps
        for (int i = 0; i < 50_000; i++) {
            ht.step(x, DT);
        }

        assertEquals(expectedZ, ht.z[0], 0.01f,
                     "Transmitter should converge to analytical equilibrium Z*≈0.885");
    }

    @Test
    @DisplayName("Test 2: Recovery to unity — x=0, depleted z recovers toward 1.0")
    void testRecoveryToUnity() {
        var n = 1;
        var ht = new HabituativeTransmitter(n);
        ht.z[0] = 0.5f; // start depleted
        var x = new float[] { 0.0f };

        // With x=0, dz/dt = epsilon*(1 - z), so z → 1.0
        // Time constant is 1/epsilon = 100s; need ~500s (5*tau) to converge
        for (int i = 0; i < 50_000; i++) {
            ht.step(x, DT);
        }

        assertEquals(1.0f, ht.z[0], 0.01f,
                     "With zero input, transmitter should recover toward 1.0");
    }

    @Test
    @DisplayName("Test 3: Depletion under sustained input — z decreases monotonically")
    void testDepletionUnderSustainedInput() {
        var n = 1;
        var ht = new HabituativeTransmitter(n);
        // Start at z=1.0 (default)
        var x = new float[] { 0.1f };

        var prevZ = ht.z[0];
        for (int i = 0; i < 500; i++) {
            ht.step(x, DT);
            assertTrue(ht.z[0] <= prevZ + TOLERANCE,
                       "z should decrease monotonically under sustained input (step " + i + ")");
            prevZ = ht.z[0];
        }

        // Should have depleted significantly from 1.0
        assertTrue(ht.z[0] < 1.0f,
                   "z should be depleted below 1.0");

        // Run to convergence and check equilibrium
        for (int i = 0; i < 50_000; i++) {
            ht.step(x, DT);
        }
        var equilibrium = ht.epsilon / (ht.epsilon + ht.lambda * 0.1f + ht.mu * 0.1f * 0.1f);
        assertEquals(equilibrium, ht.z[0], 0.01f,
                     "z should approach equilibrium under sustained input");
    }

    @Test
    @DisplayName("Test 4: Quadratic term effect — faster depletion at higher activity")
    void testQuadraticTermEffect() {
        var ht_low = new HabituativeTransmitter(1);
        var ht_high = new HabituativeTransmitter(1);
        var x_low = new float[] { 0.05f };
        var x_high = new float[] { 0.5f };

        // Run both for the same number of steps
        for (int i = 0; i < 500; i++) {
            ht_low.step(x_low, DT);
            ht_high.step(x_high, DT);
        }

        // Higher activity should deplete more due to the mu*x^2 term
        assertTrue(ht_high.z[0] < ht_low.z[0],
                   "Higher activity should cause more depletion (quadratic term)");

        // Verify the equilibrium difference is amplified by the quadratic term
        // Without quadratic: Z* = eps/(eps + lam*x) → ratio = (eps+lam*x_low)/(eps+lam*x_high)
        // With quadratic:    Z* = eps/(eps + lam*x + mu*x^2) → ratio is larger
        var eqLow = ht_low.epsilon / (ht_low.epsilon + ht_low.lambda * 0.05f + ht_low.mu * 0.05f * 0.05f);
        var eqHigh = ht_high.epsilon / (ht_high.epsilon + ht_high.lambda * 0.5f + ht_high.mu * 0.5f * 0.5f);
        var eqLowLinear = ht_low.epsilon / (ht_low.epsilon + ht_low.lambda * 0.05f);
        var eqHighLinear = ht_high.epsilon / (ht_high.epsilon + ht_high.lambda * 0.5f);

        var ratioWithQuadratic = eqLow / eqHigh;
        var ratioLinearOnly = eqLowLinear / eqHighLinear;
        assertTrue(ratioWithQuadratic > ratioLinearOnly,
                   "Quadratic term should amplify depletion difference between low and high activity");
    }

    @Test
    @DisplayName("Test 5: Dynamics equation correctness — single step ODE term-by-term")
    void testDynamicsEquationCorrectness() {
        var ht = new HabituativeTransmitter(1);
        ht.z[0] = 0.7f;
        var x = new float[] { 0.05f };

        var z_before = ht.z[0];
        ht.step(x, DT);
        var z_after = ht.z[0];

        // dz = epsilon*(1 - z) - z*(lambda*x + mu*x^2)
        var recovery = ht.epsilon * (1f - z_before);           // 0.01 * 0.3 = 0.003
        var linearDepletion = ht.lambda * x[0];                // 0.1 * 0.05 = 0.005
        var quadraticDepletion = ht.mu * x[0] * x[0];          // 3.0 * 0.0025 = 0.0075
        var depletion = z_before * (linearDepletion + quadraticDepletion);
        var expectedDz = recovery - depletion;
        var expectedZ = z_before + expectedDz * DT;

        assertEquals(expectedZ, z_after, TOLERANCE,
                     "Single step should match ODE: dz = eps*(1-z) - z*(lam*x + mu*x^2)");
    }

    @Test
    @DisplayName("Test 6: Gated output — step returns x_i * z_i after state update")
    void testGatedOutput() {
        var ht = new HabituativeTransmitter(3);
        ht.z[0] = 0.8f;
        ht.z[1] = 0.5f;
        ht.z[2] = 0.3f;
        var x = new float[] { 0.1f, 0.2f, 0.05f };

        var output = ht.step(x, DT);

        assertEquals(3, output.length, "Output length should match dimension");
        // Output should be x_i * z_i using post-update z
        for (int i = 0; i < 3; i++) {
            assertEquals(x[i] * ht.z[i], output[i], TOLERANCE,
                         "Output[" + i + "] should be x[i] * z[i] (post-update)");
        }
    }

    @Test
    @DisplayName("Test 7: Bounds — z stays in [0, 1] under extreme conditions")
    void testBounds() {
        var ht = new HabituativeTransmitter(2);

        // Test upper bound: artificially set z > 1
        ht.z[0] = 1.5f;
        ht.z[1] = 0.5f;
        var x = new float[] { 0.0f, 0.0f };
        ht.step(x, DT);
        assertTrue(ht.z[0] <= 1.0f, "z should be clamped to at most 1.0");
        assertTrue(ht.z[0] >= 0.0f, "z should be at least 0.0");

        // Test lower bound: very large input to drive z toward 0
        ht.z[0] = 0.01f;
        x = new float[] { 100.0f, 100.0f };
        for (int i = 0; i < 100; i++) {
            ht.step(x, DT);
        }
        assertTrue(ht.z[0] >= 0.0f, "z should never go below 0.0");
        assertTrue(ht.z[1] >= 0.0f, "z should never go below 0.0");
        assertTrue(ht.z[0] <= 1.0f, "z should never exceed 1.0");
        assertTrue(ht.z[1] <= 1.0f, "z should never exceed 1.0");
    }
}
