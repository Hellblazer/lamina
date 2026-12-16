// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

/** lamina-vk5.10. The gap is in the stimulus, before grouping. The surface drive never changes. */
class ContourFillJoinTest {
    record Fill(double leakage, double filling) {}

    static float[] outline(int n, boolean gap) {
        float[] input = new float[n * n];
        int a = n / 4, b = n - a;
        for (int r = a; r < b; r++) {
            for (int c = a; c < b; c++) {
                if (gap && r < a + 2 && c >= 3 * n / 8 && c < 5 * n / 8) continue;
                if (r < a + 2 || r >= b - 2 || c < a + 2 || c >= b - 2) input[r * n + c] = .12f;
            }
        }
        return input;
    }

    static Fill measure(int n, float[] z) {
        int a = n / 4, b = n - a;
        double sum = 0, exterior = 0, interior = 0;
        int driven = 0, undriven = 0;
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                float v = z[r * n + c];
                sum += v;
                if (r < a || r >= b || c < a || c >= b) exterior += v;
                if (r >= a + 2 && r < b - 2 && c >= a + 2 && c < b - 2) {
                    if (source(n, r, c)) driven++;
                    else {
                        interior += v;
                        undriven++;
                    }
                }
            }
        }
        assertEquals(4, driven);
        assertEquals(4, sum, .004, "unit source on four cells, including wall mass");
        return new Fill(exterior / sum, (interior / undriven) * (driven + undriven) / 4);
    }

    static boolean source(int n, int r, int c) {
        return (r == n / 2 || r == n / 2 - 1) && (c == n / 2 || c == n / 2 - 1);
    }

    static float[] solve(int n, String arm, float[] corners, FillingInParams params, float settle) {
        var gate = new BoundaryGate(params, n, n);
        gate.gate(corners);
        var surface = new SurfaceFillIn(gate);
        float[] drive = new float[n * n];
        for (int i = 0; i < drive.length; i++) if (source(n, i / n, i % n)) drive[i] = 1;
        surface.load(drive);
        int steps = surface.equilibrium();
        assertTrue(steps < SurfaceFillIn.MAX_ITERATIONS, "surface solve hit cap");
        float peak = 0;
        for (float y : corners) {
            assertTrue(Float.isFinite(y) && y >= 0);
            peak = Math.max(peak, y);
        }
        Fill f = measure(n, surface.activity());
        System.out.printf(Locale.ROOT, "%d\t%s\t%.8f\t%.8f\t%.8f\t%.2f\t%d%n",
                          n, arm, f.leakage, f.filling, peak, settle, steps);
        return surface.activity();
    }

    @Test
    void gapOnlyRemovesTheTopSegmentAndTheReadoutExcludesTheDrive() {
        int n = 32;
        float[] closed = outline(n, false), gap = outline(n, true);
        float[] z = new float[n * n];
        int removed = 0;
        for (int i = 0; i < z.length; i++) {
            if (closed[i] != gap[i]) {
                assertTrue(i / n >= 8 && i / n < 10 && i % n >= 12 && i % n < 20);
                assertEquals(0f, gap[i]);
                removed++;
            }
            if (i / n >= 10 && i / n < 22 && i % n >= 10 && i % n < 22) z[i] = 4f / 144;
        }
        assertEquals(16, removed);
        assertEquals(1, measure(n, z).filling, 1e-6);
        assertEquals(0, measure(n, z).leakage);
        java.util.Arrays.fill(z, 0);
        z[7 * n + 12] = .25f;
        z[24 * n + 12] = .25f;
        z[12 * n + 7] = .25f;
        z[12 * n + 24] = .25f;
        z[8 * n + 12] = .5f;
        z[23 * n + 12] = .5f;
        z[12 * n + 8] = .5f;
        z[12 * n + 23] = .5f;
        z[15 * n + 15] = 1;
        assertEquals(new Fill(.25, 0), measure(n, z));
    }

    @Test
    @Tag("slow")
    void pairedContours() {
        System.out.println("n\tarm\tleakage\tfilling\tpeakY\tsettle\titerations");
        var misses = new ArrayList<String>();
        for (int n : new int[] {32, 48}) {
            var boundary = LaminartBoundary.core5Cg4(n, n);
            var params = FillingInParams.printed();
            float[] wall = new float[(n - 1) * (n - 1)], gap = new float[wall.length];
            boundary.compute(outline(n, false), wall);
            assertTrue(boundary.lastConverged(), "closed contour failed to settle");
            Fill closed = measure(n, solve(n, "closed", wall, params, boundary.lastT()));
            boundary.compute(outline(n, true), gap);
            assertTrue(boundary.lastConverged(), "gap failed to settle");
            Fill open = measure(n, solve(n, "gap", gap, params, boundary.lastT()));
            float[] noWall = solve(n, "none", new float[wall.length], params, 0);
            assertArrayEquals(noWall, solve(n, "nu0", wall, params.ungated(), 0));
            Fill none = measure(n, noWall);
            // T2 [59346]. A scientific miss is a result. Numerical failures above invalidate it.
            int before = misses.size();
            if (closed.leakage + .05 > open.leakage) misses.add(n + " gap minus closed leakage < .05");
            if (open.leakage > none.leakage + .01) misses.add(n + " gap exceeds zero wall leakage by > .01");
            if (closed.leakage + .20 > none.leakage) misses.add(n + " zero wall minus closed leakage < .20");
            if (closed.filling < .50) misses.add(n + " closed filling < .50");
            if (closed.filling < none.filling + .20) misses.add(n + " closed minus zero wall filling < .20");
            System.out.println("size " + n + " " + (misses.size() == before ? "PASS" : "MISS"));
        }
        assertTrue(misses.isEmpty(), misses::toString);
    }
}
