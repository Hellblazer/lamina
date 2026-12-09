// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Solver tests for eqs A1-A3: the production class is integrated and compared with hand values and the analytic equilibrium. */
class PhotoreceptorAdaptationTest {

    static final LightnessParams P = LightnessParams.paper();

    @Test
    void equilibriumIsA3ByHand() {
        // one cell, I = 0.5, Ibar = 0.5: Q = 200 * 0.5 + 600 * 0.5 = 400; z = 500 / 401; s = I z = 250 / 401
        var pr = new PhotoreceptorAdaptation(P, 1);
        pr.load(new float[] {0.5f});
        pr.settle();
        float[] s = new float[1];
        pr.outerSegment(s);
        assertEquals(250f / 401f, s[0], 1e-6f);
        assertEquals(500f / 401f, pr.gain()[0], 1e-6f);
    }

    @Test
    void meanIsOverEveryInput() {
        // I = (0.2, 0.8): Ibar = 0.5, so Q = (200 * 0.2 + 300, 200 * 0.8 + 300) = (340, 460)
        var pr = new PhotoreceptorAdaptation(P, 2);
        pr.load(new float[] {0.2f, 0.8f});
        pr.settle();
        float[] s = new float[2];
        pr.outerSegment(s);
        assertEquals(0.5f, pr.mean(), 1e-7f);
        assertEquals(500f * 0.2f / 341f, s[0], 1e-5f);
        assertEquals(500f * 0.8f / 461f, s[1], 1e-5f);
    }

    @Test
    void eulerIntegrationOfA2ReachesTheEquilibrium() {
        var pr = new PhotoreceptorAdaptation(P, 3);
        pr.load(new float[] {0.05f, 0.5f, 0.9f});
        float dt = 0.5f / (1f + pr.maxQ()); // half the stability bound 2 / (1 + Q)
        for (int t = 0; t < 40 * (int) (1 + pr.maxQ()); t++) {
            pr.step(dt);
        }
        float[] euler = pr.gain().clone();
        pr.settle();
        for (int i = 0; i < 3; i++) {
            assertEquals(pr.gain()[i], euler[i], 1e-4f * pr.gain()[i], "cell " + i);
        }
    }

    @Test
    void exactStepEqualsEulerLimitAndIsStableWhereEulerIsNot() {
        var pr = new PhotoreceptorAdaptation(P, 1);
        pr.load(new float[] {0.5f});
        float tEnd = 2e-3f;
        pr.advance(tEnd);
        float exact = pr.gain()[0];
        // the same span by Euler with a step 1000 times smaller
        var ref = new PhotoreceptorAdaptation(P, 1);
        ref.load(new float[] {0.5f});
        for (int t = 0; t < 2000; t++) {
            ref.step(1e-6f);
        }
        assertEquals(ref.gain()[0], exact, 1e-3f * exact); // FP32 Euler over 2000 steps
        // Euler at 2.5 / (1 + Q) is past the bound 2 / (1 + Q): the error grows
        var bad = new PhotoreceptorAdaptation(P, 1);
        bad.load(new float[] {0.5f});
        float dt = 2.5f / (1f + bad.maxQ());
        float eq = 500f / 401f;
        float first = Math.abs(bad.gain()[0] - eq);
        for (int t = 0; t < 30; t++) {
            bad.step(dt);
        }
        assertTrue(Math.abs(bad.gain()[0] - eq) > 10f * first, "Euler past the bound did not diverge");
        // the exact step with the same large dt lands on the equilibrium
        var good = new PhotoreceptorAdaptation(P, 1);
        good.load(new float[] {0.5f});
        good.advance(30f * dt);
        assertEquals(eq, good.gain()[0], 1e-5f);
    }

    @Test
    void gainControlIsDivisiveAndWeberLike() {
        // scaling the whole image by k scales Q by k; at large k, s = Bz I / (C_I I + C_Ibar Ibar) is scale free (A3)
        float[] base = {0.1f, 0.4f, 0.7f};
        var a = new PhotoreceptorAdaptation(P, 3);
        var b = new PhotoreceptorAdaptation(P, 3);
        float[] big = {100f, 400f, 700f}; // x1000
        a.load(base);
        b.load(big);
        a.settle();
        b.settle();
        float[] sa = new float[3], sb = new float[3];
        a.outerSegment(sa);
        b.outerSegment(sb);
        for (int i = 0; i < 3; i++) {
            // the "1" in 1 + Q is 0.3% of Q at x1000 and 0.3% x 1000 smaller still; ratio within 0.1 / (1 + Q_base) of 1
            assertEquals(1f, sb[i] / sa[i], 0.02f, "cell " + i);
        }
        // and s never reaches Bs = Bz / C_I (A4's bound on s)
        for (float v : sb) {
            assertTrue(v < P.bs());
        }
    }
}
