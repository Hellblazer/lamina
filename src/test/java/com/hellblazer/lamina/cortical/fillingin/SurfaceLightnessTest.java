// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import com.hellblazer.lamina.cortical.lightness.LightnessFrontEnd;
import com.hellblazer.lamina.cortical.lightness.LightnessParams;
import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The stage on the front end: the boundary falls on the luminance step, each side is filled to its own mean of M, the lightness is anchored, and the stage allocates nothing. */
class SurfaceLightnessTest {

    static final LightnessParams LP = LightnessParams.paper();
    static final int ROWS = 40, COLS = 48;

    static float[] twoLevel(float dark, float light) {
        float[] img = new float[ROWS * COLS];
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) img[r * COLS + c] = c < COLS / 2 ? dark : light;
        }
        return img;
    }

    @Test
    void theFilledSurfaceKeepsEachSidesMeanAndIsAnchoredToWhite() {
        var fe = new LightnessFrontEnd(LP, ROWS, COLS);
        fe.process(twoLevel(0.1f, 0.6f), 1e-5f);
        var stage = SurfaceLightness.lightnessContrast(LP, FillingInParams.printed(), ROWS, COLS); // the contrast boundary: wall conductance 0.05 is its scale
        assertTrue(stage.process(fe) > 0);
        int edge = COLS / 2 - 1; // the step is between columns 23 and 24: corner column 23
        float[] y = stage.boundary();
        for (int a = 0; a < ROWS - 1; a++) {
            for (int b = 0; b < COLS - 1; b++) {
                if (b == edge) assertTrue(y[a * (COLS - 1) + b] > 0.9f, "boundary on the step at row " + a);
                else assertTrue(y[a * (COLS - 1) + b] < 0.05f, "no boundary off the step at " + a + "," + b + ": " + y[a * (COLS - 1) + b]);
            }
        }
        // balance of eq 4 summed over one side: sum F - sum M = the flux in through the wall, sum over wall links of r (F other side - F this side)
        // (the wall conducts about 0.05 per link), and F is flatter than M inside each side
        for (int side = 0; side < 2; side++) {
            int c0 = side == 0 ? 0 : COLS / 2, c1 = side == 0 ? COLS / 2 : COLS;
            double sumM = 0, sumF = 0, flux = 0;
            float loM = Float.MAX_VALUE, hiM = -Float.MAX_VALUE, loF = Float.MAX_VALUE, hiF = -Float.MAX_VALUE;
            for (int r = 0; r < ROWS; r++) {
                for (int c = c0; c < c1; c++) {
                    float m = fe.pooled()[r * COLS + c], f = stage.filled()[r * COLS + c];
                    sumM += m; sumF += f;
                    loM = Math.min(loM, m); hiM = Math.max(hiM, m);
                    loF = Math.min(loF, f); hiF = Math.max(hiF, f);
                }
                float own = stage.filled()[r * COLS + (side == 0 ? edge : edge + 1)];
                float other = stage.filled()[r * COLS + (side == 0 ? edge + 1 : edge)];
                flux += stage.gate().east(r, edge) * (other - own);
            }
            float wall = stage.gate().east(10, edge); // 1000 / (1 + 10000 (Y + Y)), Y a little under 1 at this step
            assertTrue(wall > 0.04f && wall < 0.06f, "wall conductance " + wall);
            assertEquals(sumM + flux, sumF, 1e-3 * Math.abs(sumM), "side " + side + " balance");
            assertTrue(hiF - loF < 0.5f * (hiM - loM), "side " + side + " F range " + (hiF - loF) + " against M range " + (hiM - loM));
        }
        // anchoring: the blurred highest lightness is white (A31), and the light side reads lighter
        assertEquals(LP.white(), stage.anchoring().blurredMax(stage.lightness()), 1e-5f);
        assertTrue(stage.lightness()[20 * COLS + 40] > stage.lightness()[20 * COLS + 8]);
    }

    @Test
    void fillAllocatesNothing() {
        var fe = new LightnessFrontEnd(LP, ROWS, COLS);
        fe.process(twoLevel(0.2f, 0.9f), 1e-5f);
        var stage = SurfaceLightness.lightnessContrast(LP, FillingInParams.printed(), ROWS, COLS); // the allocation bound is the contrast boundary's; a LAMINART settle allocates
        stage.process(fe);
        var bean = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        long id = Thread.currentThread().threadId();
        long before = bean.getThreadAllocatedBytes(id);
        stage.process(fe);
        long used = bean.getThreadAllocatedBytes(id) - before;
        assertTrue(used < 4096, "process allocated " + used + " bytes");
    }
}
