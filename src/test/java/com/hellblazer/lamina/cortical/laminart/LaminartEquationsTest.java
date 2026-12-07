// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Checks on the RDR-095 Phase 0 instrument itself: the data loads as recorded, and the equilibria solve their ODEs. */
class LaminartEquationsTest {

    static double sum(LaminartData.Kernel k) {
        double s = 0;
        for (double w : k.w()) s += w;
        return s;
    }

    @Test
    void kernelsLoadAtTheRecordedSizesAndSums() {
        assertEquals(13, LaminartData.kernel("w-plus-r1-k1", Bin.CENTRE).n());
        assertEquals(17, LaminartData.kernel("h-v1-r1-k1", Bin.CENTRE).n());
        assertEquals(21, LaminartData.kernel("h-v2-r1-k1", Bin.CENTRE).n());
        // 095-phase0 Step 2, kernel sums at the reading in force
        assertEquals(19.739, sum(LaminartData.kernel("w-plus-r1-k1", Bin.CENTRE)), .001);
        assertEquals(164.906, sum(LaminartData.kernel("w-minus-r1-k1", Bin.CENTRE)), .001);
        var floor = sum(LaminartData.kernel("w-plus-r1-k1", Bin.FLOOR));
        var ceil = sum(LaminartData.kernel("w-plus-r1-k1", Bin.CEILING));
        assertTrue(floor < 19.739 && 19.739 < ceil);
    }

    @Test
    void rot90TurnsAVerticalKernelHorizontal() {
        var h = LaminartData.kernel("h-v1-r1-k1", Bin.CENTRE);
        var r = h.rot90();
        int n = h.n(), c = n / 2;
        // the vertical bipole's lobes lie along column c; the rotated one's along row c
        assertTrue(h.at(c - 5, c) > 0 && h.at(c, c - 5) == 0, "h is vertical");
        assertTrue(r.at(c, c - 5) > 0 && r.at(c - 5, c) == 0, "rot90 is horizontal");
        // counter-clockwise quarter turn, by index: r(i, j) = h(j, n-1-i), every tap
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) assertEquals(h.at(j, n - 1 - i), r.at(i, j), 0, "tap " + i + "," + j);
        }
    }

    @Test
    void equilibriumPopulationsSolveTheirOdes() {
        var eq = LaminartStimuli.FIG1_LOW_FLANKERS.build(Bin.CENTRE, false);
        for (int i = 0; i < 400; i++) eq.step(.05);
        assertTrue(Double.isFinite(eq.maxDxDt));
        var a = eq.v1;
        int n = eq.n;
        double maxX = 0, maxY = 0, maxC = 0;
        for (int c = 0; c < n * LaminartEquations.K; c++) {
            // eq 14 at rest: -x + (1 - x) P = 0
            double p = LaminartEquations.ALPHA * a.c[c] + LaminartEquations.PHI * LaminartEquations.bigF(a.z[c])
                       + LaminartEquations.V21 * eq.v2.x[c] + eq.att[c % n];
            maxX = Math.max(maxX, Math.abs(-a.x[c] + (1 - a.x[c]) * p));
            // eq 17 at rest: -y + (1 - y)(C + eta+ x) - (y + 1) f(sum W+ m)
            double q = eq.f(a.wPlusM[c]);
            maxY = Math.max(maxY, Math.abs(-a.y[c] + (1 - a.y[c]) * (a.c[c] + LaminartEquations.ETA_PLUS * a.x[c]) - (a.y[c] + 1) * q));
            maxC = Math.max(maxC, a.c[c]);
        }
        assertTrue(maxC > 0, "the stimulus reaches C");
        assertEquals(0, maxX, 1e-12);
        assertEquals(0, maxY, 1e-12);
    }
}
