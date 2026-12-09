// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Solver tests for eqs A9-A16: Euler integration of A9 against the printed equilibrium A16, by hand and by brute force. */
class CenterSurroundContrastTest {

    static final LightnessParams P = LightnessParams.paper();

    @Test
    void uniformInputGivesZeroForTheOnCenterOffSurroundWithBEqualD() {
        // C = E = W S, so A16 = (B - D) W S / (A + 2 W S) = 0 when B = D = 1: the illumination is discounted
        var cs = new CenterSurroundContrast(P, 9, 9, 6, 3f);
        float[] s = new float[81];
        java.util.Arrays.fill(s, 1.7f);
        float[] x = new float[81];
        cs.load(s);
        cs.equilibrium(x);
        for (float v : x) assertEquals(0f, v, 1e-6f);
    }

    @Test
    void equilibriumIsA16ByHand() {
        // 1 x 3 image, radius 1, alpha 1, W_E = 0.6, A = 0.5, B = D = 1, S = (2, 1, 0).
        // taps: centre 1, side e^-1. Cell 0 sees itself and cell 1: E = 0.6 (2 + e^-1 1) / (1 + e^-1).
        var cs = new CenterSurroundContrast(P, 1, 3, 1, 1f);
        float[] s = {2f, 1f, 0f};
        float[] x = new float[3];
        cs.load(s);
        cs.equilibrium(x);
        double t = Math.exp(-1);
        double c0 = 0.6 * 2, e0 = 0.6 * (2 + t * 1) / (1 + t);
        assertEquals((c0 - e0) / (0.5 + c0 + e0), x[0], 1e-6);
        double c1 = 0.6 * 1, e1 = 0.6 * (t * 2 + 1 + t * 0) / (1 + 2 * t);
        assertEquals((c1 - e1) / (0.5 + c1 + e1), x[1], 1e-6);
        double c2 = 0, e2 = 0.6 * (t * 1 + 0) / (1 + t);
        assertEquals((c2 - e2) / (0.5 + c2 + e2), x[2], 1e-6);
        assertTrue(x[0] > 0 && x[2] < 0, "on-centre cells above the surround are positive, below are negative: no rectification");
    }

    @Test
    void eulerIntegrationOfA9ReachesA16() {
        int rows = 14, cols = 18;
        float[] s = new float[rows * cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                s[r * cols + c] = (c > 8 ? 2.0f : 0.4f) + (r % 3 == 0 && c % 5 == 0 ? 0.5f : 0f);
            }
        }
        var cs = new CenterSurroundContrast(P, rows, cols, 5, 2.5f);
        cs.load(s);
        float[] eq = new float[s.length];
        cs.equilibrium(eq);
        float[] x = new float[s.length]; // A9 integrated from rest
        for (int t = 0; t < 400; t++) {
            cs.step(x, 0.05f);
        }
        for (int i = 0; i < x.length; i++) assertEquals(eq[i], x[i], 1e-4f, "cell " + i);
    }

    @Test
    void weberLawContrastIsInvariantToScalingTheInputWhenTheDecayIsNegligible() {
        // A16 with A -> 0 is a ratio; scaling S by k leaves X unchanged to O(A / (k W S))
        int rows = 12, cols = 12;
        float[] s = new float[rows * cols];
        for (int i = 0; i < s.length; i++) s[i] = (i % 12 < 6 ? 1f : 2.5f);
        float[] big = new float[s.length];
        for (int i = 0; i < s.length; i++) big[i] = 1000f * s[i];
        float[] x1 = new float[s.length], x2 = new float[s.length];
        var cs = new CenterSurroundContrast(P, rows, cols, 4, 2f);
        cs.load(s);
        cs.equilibrium(x1);
        cs.load(big);
        cs.equilibrium(x2);
        float worst = 0f;
        for (int i = 0; i < s.length; i++) worst = Math.max(worst, Math.abs(x1[i] - x2[i]));
        assertTrue(worst < 0.2f && worst > 0f, "worst " + worst); // A = 0.5 against W S ~ 0.6..1.5 at k = 1
        // and at k = 1000 against k = 10^6, A is negligible in both
        float[] huge = new float[s.length];
        for (int i = 0; i < s.length; i++) huge[i] = 1e6f * s[i];
        float[] x3 = new float[s.length];
        cs.load(huge);
        cs.equilibrium(x3);
        for (int i = 0; i < s.length; i++) assertEquals(x2[i], x3[i], 1e-3f);
    }
}
