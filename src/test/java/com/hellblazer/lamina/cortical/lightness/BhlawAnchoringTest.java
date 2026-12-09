// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Solver tests for eqs A19-A31: the printed ODE integrated, the shortcut by hand, and the two against each other. */
class BhlawAnchoringTest {

    static final LightnessParams P = LightnessParams.paper();

    static float[] uniform(int n, float v) {
        float[] a = new float[n];
        java.util.Arrays.fill(a, v);
        return a;
    }

    @Test
    void shortcutOnUniformPooledSignalIsWhiteByHand() {
        // blurred max of M = m0; psi' = B_A varpi / (m0 (C_A - varpi)) (A29); psi' m0 = 0.5 / 9.5;
        // A' = C_A psi' m0 / (B_A + psi' m0) = 10 (0.5 / 9.5) / (1 + 0.5 / 9.5) = 0.5 = varpi (A30); A31's factor is 1
        var an = new BhlawAnchoring(P, 12, 12);
        float[] m = uniform(144, 0.2f);
        float[] a = new float[144];
        float psi = an.shortcut(m, a);
        assertEquals(0.5f / (9.5f * 0.2f), psi, 1e-6f);
        for (float v : a) assertEquals(0.5f, v, 1e-5f);
    }

    @Test
    void shortcutAnchorsTheBlurredMaximumToWhiteWhateverThePattern() {
        int rows = 20, cols = 20;
        float[] m = new float[rows * cols];
        var rnd = new java.util.Random(11);
        for (int i = 0; i < m.length; i++) m[i] = 0.05f + 0.4f * rnd.nextFloat();
        var an = new BhlawAnchoring(P, rows, cols);
        float[] a = new float[m.length];
        an.shortcut(m, a);
        assertEquals(P.white(), an.blurredMax(a), 1e-5f); // A31: the blurred highest anchoring value equals white
        // ordering is preserved: A is an increasing function of M (A30)
        for (int i = 0; i < m.length; i++) {
            for (int j = i + 1; j < m.length; j += 37) {
                assertEquals(Float.compare(m[i], m[j]), Float.compare(a[i], a[j]), "cells " + i + " " + j);
            }
        }
    }

    @Test
    void integratedLoopHoldsTheBlurredMaximumAtWhite() {
        // Uniform M = 0.2: the loop settles where psi M is the value that gives A = varpi, psi* = 0.5 / (9.5 * 0.2)
        int rows = 10, cols = 10;
        var an = new BhlawAnchoring(P, rows, cols);
        float[] m = uniform(rows * cols, 0.2f);
        float[] a = new float[rows * cols];
        for (int t = 0; t < 12000; t++) an.integrate(m, a, 0.05f);
        float psiStar = 0.5f / (9.5f * 0.2f);
        assertEquals(psiStar, an.gain(), 0.05f * psiStar);
        assertEquals(P.white(), an.blurredMax(a), 0.05f * P.white());
    }

    @Test
    void integratedAndShortcutAgreeOnAPattern() {
        int rows = 24, cols = 24;
        float[] m = new float[rows * cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) m[r * cols + c] = (c < 12 ? 0.12f : 0.3f) + (r > 12 && c < 12 ? 0.05f : 0f);
        }
        var ode = new BhlawAnchoring(P, rows, cols);
        float[] a = new float[m.length];
        for (int t = 0; t < 15000; t++) ode.integrate(m, a, 0.05f);
        var sc = new BhlawAnchoring(P, rows, cols);
        float[] b = new float[m.length];
        sc.shortcut(m, b);
        float worst = 0f;
        for (int i = 0; i < m.length; i++) worst = Math.max(worst, Math.abs(a[i] - b[i]) / P.white());
        assertTrue(worst < 0.05f, "integrated vs shortcut, worst relative to white: " + worst);
        assertEquals(sc.psiPrime(), ode.gain(), 0.05f * sc.psiPrime());
    }

    @Test
    void aStrongBottomUpSignalViolatesTheRuleBecausePsiCannotFallBelowItsFloor() {
        // Section 2.3: H "lowers but does not completely shut off" psi; with a strong bottom-up signal the BHLAW rule is violated.
        // psi's floor is B_psi T_psi / (1 + T_psi + phi) = 1.3 / 10 = 0.13 (A20 with H = phi).
        int rows = 8, cols = 8;
        var an = new BhlawAnchoring(P, rows, cols);
        float[] m = uniform(rows * cols, 1.0f);
        float[] a = new float[rows * cols];
        for (int t = 0; t < 8000; t++) an.integrate(m, a, 0.05f);
        assertEquals(0.13f, an.gain(), 0.01f);
        assertTrue(an.blurredMax(a) > 1.5f * P.white(), "blurred max " + an.blurredMax(a));
    }
}
