// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.trace;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventTimesTest {

    @Test
    @DisplayName("A straight-line trace crosses where the line does, upward and downward, between samples")
    void linearTraceIsExact() {
        // v = 2t - 0.3 sampled at h = 0.1 passes 0.55 at t = 0.425, between samples 4 and 5
        double up = EventTimes.firstAbove(i -> 2 * (i * 0.1) - 0.3, 0, 20, 0, 0.1, 0.55);
        assertEquals(0.425, up, 1e-12);
        double down = EventTimes.firstAtOrBelow(i -> 1 - 2 * (i * 0.1), 0, 20, 0, 0.1, 0.33);
        assertEquals(0.335, down, 1e-12);
        // t0 offsets the time axis: the same crossing read as an offset from sample 2
        assertEquals(0.425 - 0.2, EventTimes.firstAbove(i -> 2 * (i * 0.1) - 0.3, 0, 20, -0.2, 0.1, 0.55), 1e-12);
    }

    @Test
    @DisplayName("Already past the level at the window start gives the start time; never crossing gives NaN")
    void windowEdges() {
        assertEquals(0.3, EventTimes.firstAbove(i -> 1, 3, 10, 0, 0.1, 0.5), 1e-12);
        assertEquals(0.3, EventTimes.firstAtOrBelow(i -> 0, 3, 10, 0, 0.1, 0.5), 1e-12);
        assertTrue(Double.isNaN(EventTimes.firstAbove(i -> 0, 0, 10, 0, 0.1, 0.5)));
        assertTrue(Double.isNaN(EventTimes.firstAtOrBelow(i -> 1, 0, 10, 0, 0.1, 0.5)));
        // the bracketing sample before the window is not read: the window starts the search
        assertEquals(0.5, EventTimes.firstAbove(i -> i >= 5 ? 1 : 0, 5, 10, 0, 0.1, 0.5), 1e-12);
    }

    @Test
    @DisplayName("rise and fall read the sample before the window and wait out a trace already past the level")
    void transitions() {
        double[] d = {-1, 1, 1, -1, -1, 3, -3};
        // rise into sample 1 (0.5), not counted again while d stays above; the next rise is into sample 5 (4.25)
        assertEquals(0.5, EventTimes.rise(i -> d[i], 0, d.length, 0, 1, 0), 1e-12);
        assertEquals(0.5, EventTimes.rise(i -> d[i], 1, d.length, 0, 1, 0), 1e-12);
        assertEquals(4.25, EventTimes.rise(i -> d[i], 2, d.length, 0, 1, 0), 1e-12);
        assertEquals(2.5, EventTimes.fall(i -> d[i], 0, d.length, 0, 1, 0), 1e-12);
        assertEquals(5.5, EventTimes.fall(i -> d[i], 4, d.length, 0, 1, 0), 1e-12);
        assertTrue(Double.isNaN(EventTimes.rise(i -> d[i], 6, d.length, 0, 1, 0)));
        // the copies these replace computed t - 1 + (-d0)/(d1 - d0) and t - 1 + d0/(d0 - d1): same bits at h = 1
        double[] r = {-0.3141592653589793, 0.7182818284590452, -0.123456789};
        assertEquals(1 - 1 + (-r[0]) / (r[1] - r[0]), EventTimes.rise(i -> r[i], 0, 3, 0, 1, 0), 0.0);
        assertEquals(2 - 1 + r[1] / (r[1] - r[2]), EventTimes.fall(i -> r[i], 0, 3, 0, 1, 0), 0.0);
    }

    @Test
    void crossingAtTheThresholdIsReportedAtTheBracketEndpoint() {
        double[] trace = {0.0, 0.5, 0.5, 1.0, 0.5, 0.0};
        assertEquals(2.5, EventTimes.firstAbove(i -> trace[i], 0, trace.length, 2.0, 0.25, 0.5));
        assertEquals(2.5, EventTimes.rise(i -> trace[i], 3, trace.length, 2.0, 0.25, 0.5));
        assertEquals(3.0, EventTimes.firstAtOrBelow(i -> trace[i], 3, trace.length, 2.0, 0.25, 0.5));
        assertEquals(3.0, EventTimes.fall(i -> trace[i], 4, trace.length, 2.0, 0.25, 0.5));
    }

    @Test
    @DisplayName("On sin t crossing 1/2 (t = pi/6) the interpolated error falls as h^2 and the first-sample error as h")
    void observedOrder() {
        double exact = Math.PI / 6;
        double[] hs = {0.04, 0.02, 0.01, 0.005};
        double[] interp = new double[hs.length];
        double[] sample = new double[hs.length];
        // The error at one grid is h^2 theta(1 - theta) times a constant, theta the crossing's place in its interval,
        // and theta moves as h halves; the mean over grid offsets spread across one interval is a clean power of h.
        int offsets = 64;
        for (int k = 0; k < hs.length; k++) {
            double h = hs[k];
            int n = (int) (2 / h);
            for (int j = 0; j < offsets; j++) {
                double t0 = (j + 0.5) / offsets * h;
                double e = Math.abs(EventTimes.firstAbove(i -> Math.sin(t0 + i * h), 0, n, t0, h, 0.5) - exact);
                // linear interpolation error bound: h^2/8 * max|v''| / |v'| = h^2/8 * tan at pi/6, to first order
                assertTrue(e <= h * h / 8 * Math.tan(exact) * 1.05, "h=" + h + " offset " + j + " error " + e);
                interp[k] += e / offsets;
                int first = 0;
                while (Math.sin(t0 + first * h) <= 0.5) first++;
                sample[k] += Math.abs(t0 + first * h - exact) / offsets;
            }
            assertTrue(interp[k] < sample[k] / 10, "h=" + h + " interp " + interp[k] + " sample " + sample[k]);
        }
        // fitted slopes of log mean error against log h over the three halvings
        assertEquals(2, slope(hs, interp), 0.1);
        assertEquals(1, slope(hs, sample), 0.1);
    }

    private static double slope(double[] h, double[] e) {
        int n = h.length;
        double mx = 0, my = 0;
        for (int k = 0; k < n; k++) {
            mx += Math.log(h[k]) / n;
            my += Math.log(e[k]) / n;
        }
        double sxy = 0, sxx = 0;
        for (int k = 0; k < n; k++) {
            sxy += (Math.log(h[k]) - mx) * (Math.log(e[k]) - my);
            sxx += (Math.log(h[k]) - mx) * (Math.log(h[k]) - mx);
        }
        return sxy / sxx;
    }
}
