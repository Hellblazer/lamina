// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import com.hellblazer.lamina.cortical.lightness.LightnessParams;
import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The interim boundary is 1 - A7 at the largest neighbour difference: hand values at 0, beta_p and a large step, and the corner geometry. */
class LightnessBoundaryTest {

    static final LightnessParams P = LightnessParams.paper(); // beta_p 0.08, lambda_p 0.01

    @Test
    void strengthIsTheComplementOfTheGapJunctionPermeabilityLessItsValueAtZero() {
        var b = new LightnessBoundary(P, 2, 2);
        double f = 1.0 / (1.0 + Math.exp(8.0)); // 1 - A7 at d = 0 (beta_p / lambda_p = 8)
        assertEquals((0.5 - f) / (1 - f), b.strength(0.08f), 1e-6);                       // d = beta_p: 1 - A7 = 0.5
        assertEquals(0f, b.strength(0f), 1e-7f);                                             // d = 0: 1 - A7 = 3.35e-4, removed
        assertEquals((1 / (1 + Math.exp(4.0)) - f) / (1 - f), b.strength(0.04f), 1e-6);         // 1 - A7 = 1 / (1 + e^4) = 0.018, kept
        assertEquals(((1.0 / (1.0 + Math.exp(-1.0))) - f) / (1 - f), b.strength(0.09f), 1e-6); // d = beta_p + lambda_p
        assertEquals(1f, b.strength(0.5f), 1e-6f);
        // A7 itself: P = 1 - 1 / (1 + exp(-(d - beta) / lambda)); (1 - P - f) / (1 - f)
        double d = 0.07, p = 1 - 1 / (1 + Math.exp(-(d - 0.08) / 0.01));
        assertEquals((1 - p - f) / (1 - f), b.strength(0.07f), 1e-6);
    }

    @Test
    void aCornerReadsTheLargestOfTheFourNeighbourPairs() {
        // 3 x 3: left two columns 0.2, right column 0.5: the edge is between columns 1 and 2, corner column 1
        float[] s = {0.2f, 0.2f, 0.5f, 0.2f, 0.2f, 0.5f, 0.2f, 0.2f, 0.5f};
        float[] y = new float[4];
        new LightnessBoundary(P, 3, 3).compute(s, y);
        float flat = 0f; // equal cells
        assertEquals(flat, y[0], 1e-6f);  // corner (0.5, 0.5): all 0.2
        assertEquals(1f, y[1], 1e-6f);    // corner (0.5, 1.5): pairs 0.2 / 0.5
        assertEquals(flat, y[2], 1e-6f);
        assertEquals(1f, y[3], 1e-6f);
        // a diagonal step: only the one cell differs; every pair that contains it differs
        float[] t = {0.2f, 0.2f, 0.2f, 0.2f, 0.2f, 0.2f, 0.2f, 0.2f, 0.6f};
        new LightnessBoundary(P, 3, 3).compute(t, y);
        assertEquals(flat, y[0], 1e-6f);
        assertEquals(flat, y[1], 1e-6f);
        assertEquals(flat, y[2], 1e-6f);
        assertEquals(1f, y[3], 1e-6f);
    }

    @Test
    void computeAllocatesNothing() {
        var b = new LightnessBoundary(P, 80, 80);
        float[] s = new float[6400], y = new float[79 * 79];
        b.compute(s, y);
        var bean = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        long id = Thread.currentThread().threadId();
        long before = bean.getThreadAllocatedBytes(id);
        b.compute(s, y);
        long used = bean.getThreadAllocatedBytes(id) - before;
        assertTrue(used < 1024, "compute allocated " + used + " bytes");
    }
}
