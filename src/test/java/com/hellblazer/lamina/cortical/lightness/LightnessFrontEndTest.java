// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Wiring of the stages on a small grid: the stage equations hold between the stages' buffers, and the step allocates nothing. */
class LightnessFrontEndTest {

    static final LightnessParams P = LightnessParams.paper();

    static float[] twoLevel(int rows, int cols, float dark, float light) {
        float[] img = new float[rows * cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) img[r * cols + c] = c < cols / 2 ? dark : light;
        }
        return img;
    }

    @Test
    void stagesComposeAsFig1() {
        int rows = 40, cols = 48;
        float[] img = twoLevel(rows, cols, 0.1f, 0.6f);
        var fe = new LightnessFrontEnd(P, rows, cols);
        assertTrue(fe.process(img, 1e-5f) > 0, "horizontal cells settled");
        // A1-A3: s = Bz I / (1 + C_I I + C_Ibar Ibar), Ibar = 0.35
        float s0 = 500f * 0.1f / (1f + 200f * 0.1f + 600f * 0.35f);
        assertEquals(s0, fe.lightAdapted()[5], 1e-5f);
        // A17, A18: M = [w_s (X_s + b_S) + w_m (X_m + b_M) + w_l S]+
        for (int i = 0; i < img.length; i += 37) {
            float m = 0.2f * (fe.contrastSmall()[i] + 0.001f) + 0.2f * (fe.contrastMedium()[i] + 0.001f) + 0.6f * fe.retinal()[i];
            assertEquals(Math.max(m, 0f), fe.pooled()[i], 1e-6f);
        }
        // A31: the blurred highest anchored value is white
        assertEquals(P.white(), fe.anchoring().blurredMax(fe.lightness()), 1e-5f);
        // the light half is lighter than the dark half, in every stage's final output
        assertTrue(fe.lightness()[20 * cols + 40] > fe.lightness()[20 * cols + 8]);
    }

    @Test
    void processIsDeterministicAndAllocatesNothing() {
        int rows = 36, cols = 36;
        float[] img = twoLevel(rows, cols, 0.2f, 0.9f);
        var fe = new LightnessFrontEnd(P, rows, cols);
        fe.process(img, 1e-5f);
        float[] first = fe.lightness().clone();
        var bean = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        long id = Thread.currentThread().threadId();
        fe.process(img, 1e-5f); // warm
        long before = bean.getThreadAllocatedBytes(id);
        fe.process(img, 1e-5f);
        long used = bean.getThreadAllocatedBytes(id) - before;
        assertTrue(used < 4096, "process allocated " + used + " bytes");
        for (int i = 0; i < first.length; i++) assertEquals(first[i], fe.lightness()[i], 0f);
    }

    @Test
    void integratedAnchoringAgreesWithTheShortcutOnTheFrontEndsOwnPool() {
        int rows = 36, cols = 36;
        float[] img = twoLevel(rows, cols, 0.2f, 0.9f);
        var a = new LightnessFrontEnd(P, rows, cols);
        var b = new LightnessFrontEnd(P, rows, cols);
        a.process(img, 1e-5f);
        b.processIntegrated(img, 1e-5f, 20000, 0.05f);
        float worst = 0f;
        for (int i = 0; i < img.length; i++) worst = Math.max(worst, Math.abs(a.lightness()[i] - b.lightness()[i]) / P.white());
        System.out.println("front end, integrated vs shortcut anchoring: worst difference in white " + worst + ", psi' " + a.anchoring().psiPrime()
                           + " vs psi " + b.anchoring().gain() + ", pooled max " + java.util.Arrays.stream(toD(a.pooled())).max().orElse(0));
        assertTrue(worst < 0.1f, "worst " + worst);
    }

    private static double[] toD(float[] f) {
        double[] d = new double[f.length];
        for (int i = 0; i < f.length; i++) d[i] = f[i];
        return d;
    }
}
