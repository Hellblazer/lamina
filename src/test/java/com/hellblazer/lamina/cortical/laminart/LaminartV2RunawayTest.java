// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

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

    /** V1's and V2's [z]+ readout (the gate cells: plane 0, mean of the two bar columns) at convergence. */
    record Z(double[] v1, double[] v2) {}

    static Z converged(boolean withV2, LaminartEquations.Mutation... drop) {
        var st = LaminartStimuli.FIG1_LOW_ALONE;
        var in = st.input();
        var eq = new LaminartEquations(in.rows(), in.cols(), in.image(), 0, 0, 0, Bin.CENTRE, false, withV2);
        for (var m : drop) eq.mutations.add(m);
        int steps = 0;
        do {
            eq.step(LaminartGateRuns.DT);
            steps++;
        } while (eq.maxDxDt > LaminartGateRuns.CONVERGED && steps < LaminartGateRuns.CAP_STEPS);
        assertTrue(eq.maxDxDt <= LaminartGateRuns.CONVERGED, "converged, withV2 " + withV2 + ", dropped " + List.of(drop));
        int n = in.rows() * in.cols();
        double[] z1 = LaminartReadout.read(st, in.rows(), in.cols(), (r, c, k) -> eq.v1.z[k * n + r * in.cols() + c]);
        double[] z2 = LaminartReadout.read(st, in.rows(), in.cols(), (r, c, k) -> eq.v2.z[k * n + r * in.cols() + c]);
        return new Z(z1, z2);
    }

    @Test
    void v1AloneHoldsTheBackgroundAtZero() {
        double[] r = converged(false).v1();
        assertEquals(0, r[0], 0, "cell 1");
        assertEquals(0, r[7], 0, "cell 8");
        assertEquals(0, r[33], 0, "cell 34");
        assertTrue(r[14] > .1, "the subthreshold tail beside the bar, cell 15: " + r[14]);
    }

    @Test
    void v2CompletesOutwardAndDrivesV1AtTheLatticeEnds() {
        var z = converged(true);
        double[] r = z.v1(), v2 = z.v2();
        // V2 at the ends measured 0.268 (2026-12-07); V2 peaks 0.37 to 0.50 nearer the bars. The bar is "active", not a level.
        assertTrue(v2[0] > .1 && v2[33] > .1, "V2 [z]+ at cells 1 and 34, the completion that drives V1: " + v2[0] + ", " + v2[33]);
        assertTrue(r[0] > .15 && r[33] > .15, "V1 [z]+ at cells 1 and 34: " + r[0] + ", " + r[33]);
        assertTrue(r[7] > .1, "cell 8, between the lattice end and the bar: " + r[7]);
    }

    /**
     * The mechanism, not only the effect: with eq 14's V21 x_V2 term dropped (the FP64 copy's DROP_V21), V2 still
     * completes outward to the lattice ends, but V1 no longer receives it and holds the background at 0 as V1 alone
     * does (V1 then evolves bit-identically to V1 alone: 0 * x_V2 adds exactly 0).
     */
    @Test
    void v2CompletesOutwardButV1StaysAtZeroWithoutTheV21Path() {
        var z = converged(true, LaminartEquations.Mutation.DROP_V21);
        double[] r = z.v1(), v2 = z.v2();
        // measured 0.233 (2026-12-07)
        assertTrue(v2[0] > .1 && v2[33] > .1, "V2 [z]+ at cells 1 and 34 still active: " + v2[0] + ", " + v2[33]);
        assertEquals(0, r[0], 0, "cell 1");
        assertEquals(0, r[7], 0, "cell 8");
        assertEquals(0, r[33], 0, "cell 34");
    }
}
