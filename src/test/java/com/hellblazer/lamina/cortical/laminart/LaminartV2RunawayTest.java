// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The mechanism behind the Phase 3 gate misses (T2 dyad_rdr/095-gate-results; T3 debug-finding-laminart-v2-runaway-
 * background-z), pinned on the FP64 copy at the printed parameters, Fig 1 low contrast, bar alone, at convergence.
 * V1 alone holds the background at 0: its bipole stops outward completion, and only a subthreshold tail lies beside the
 * bar (eq 20 with psi 0.5 cannot hold z at 0 under one-sided H input). Coupled to V2, V2's layer 2/3 completes outward
 * along the bar axis over the whole lattice, and through V21 x_V2 (eq 14) and layer 4 (eq 18) drives V1 z to about
 * 0.2 at the lattice ends, where Fig 1b draws 0. A change of reading that removes the runaway fails here and says so.
 */
@Tag("slow")
class LaminartV2RunawayTest {

    static double[] converged(boolean withV2) {
        var st = LaminartStimuli.FIG1_LOW_ALONE;
        var in = st.input();
        var eq = new LaminartEquations(in.rows(), in.cols(), in.image(), 0, 0, 0, Bin.CENTRE, false, withV2);
        int steps = 0;
        do {
            eq.step(.1);
            steps++;
        } while (eq.maxDxDt > LaminartGateRuns.CONVERGED && steps < LaminartGateRuns.CAP_STEPS);
        assertTrue(eq.maxDxDt <= LaminartGateRuns.CONVERGED, "converged, withV2 " + withV2);
        int n = in.rows() * in.cols();
        return LaminartReadout.read(st, in.rows(), in.cols(), (r, c, k) -> eq.v1.z[k * n + r * in.cols() + c]);
    }

    @Test
    void v1AloneHoldsTheBackgroundAtZero() {
        double[] r = converged(false);
        assertEquals(0, r[0], 0, "cell 1");
        assertEquals(0, r[7], 0, "cell 8");
        assertEquals(0, r[33], 0, "cell 34");
        assertTrue(r[14] > .1, "the subthreshold tail beside the bar, cell 15: " + r[14]);
    }

    @Test
    void v2CompletesOutwardAndDrivesV1AtTheLatticeEnds() {
        double[] r = converged(true);
        assertTrue(r[0] > .15 && r[33] > .15, "V1 [z]+ at cells 1 and 34: " + r[0] + ", " + r[33]);
        assertTrue(r[7] > .1, "cell 8, between the lattice end and the bar: " + r[7]);
    }
}
