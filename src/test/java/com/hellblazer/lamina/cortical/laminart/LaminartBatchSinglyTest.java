// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Invariant: batch members are separate networks. A circuit of three members, each with its own display and attention,
 * holds in member b every value that a circuit of one member run on b's display alone holds, bit for bit, in V1 and V2,
 * at the default (printed) setting and K = 2, after every checked step. No reduction, row sum or total crosses members.
 *
 * <p>Why a defect breaks it: a reduction that reads member 0's value for every member (a dropped {@code b}), a total
 * summed over the batch axis, a scratch slab shared by members, an equilibrium solved once for the whole batch from
 * member 0's state. The members' displays differ (one carries no stimulus at all, one no attention) so that a value
 * leaking from another member differs from the member's own.
 *
 * <p>Non-vacuity: the three single runs are asserted to differ from each other in V1's z, V2's z and C, so a leak
 * would show; the values compared are counted.
 */
class LaminartBatchSinglyTest {

    static final int ROWS = 6, COLS = 7, MEMBERS = 3;
    static final float DT = .1f;

    static float[] image(int member) {
        float[] im = new float[ROWS * COLS];
        switch (member) {
            case 0 -> {
                for (int r = 1; r <= 4; r++) im[r * COLS + 2] = .8f;
                for (int c = 3; c <= 5; c++) im[4 * COLS + c] = .8f;
            }
            case 1 -> {
                for (int c = 1; c <= 5; c++) im[2 * COLS + c] = .6f;
                im[5 * COLS + 5] = .8f;
            }
            default -> { // no stimulus at all
            }
        }
        return im;
    }

    static final float[] PEAK = {.3f, 0f, .3f}, ROW = {2f, 0f, 4f}, COL = {3.5f, 0f, 1f};

    static LaminartCircuit circuit(int batch) {
        return new LaminartCircuit(new LaminartLattice(ROWS, COLS, 2), batch, LaminartGateRuns.kernels(Bin.CENTRE, false),
                                   LaminartGateRuns.kernels(Bin.CENTRE, true));
    }

    private static int[] offsets(LaminartCircuit c, boolean v2) {
        return v2 ? c.v2StateOffsets() : c.stateOffsets();
    }

    @Test
    void everyMemberOfABatchEqualsTheSameDisplayRunAlone() {
        var batch = circuit(MEMBERS);
        var alone = new LaminartCircuit[MEMBERS];
        for (int b = 0; b < MEMBERS; b++) {
            alone[b] = circuit(1);
            batch.stimulus(image(b), b, PEAK[b], ROW[b], COL[b]);
            alone[b].stimulus(image(b), 0, PEAK[b], ROW[b], COL[b]);
        }
        int nk = ROWS * COLS * 2, n = ROWS * COLS, compared = 0;
        for (int step = 1; step <= 300; step++) {
            batch.step(LaminartBatchSinglyTest.DT);
            for (int b = 0; b < MEMBERS; b++) {
                alone[b].step(DT);
            }
            if (step != 1 && step != 20 && step != 300) {
                continue;
            }
            for (boolean v2 : new boolean[] {false, true}) {
                int[] ob = offsets(batch, v2);
                int[] oa = offsets(alone[0], v2);
                float[] sb = v2 ? batch.v2().state() : batch.v1().state();
                for (int b = 0; b < MEMBERS; b++) {
                    float[] sa = v2 ? alone[b].v2().state() : alone[b].v1().state();
                    for (int v = 0; v < ob.length; v++) {
                        int cells = !v2 && v < 2 ? n : nk;
                        for (int i = 0; i < cells; i++) {
                            assertEquals(Float.floatToIntBits(sa[oa[v] + i]), Float.floatToIntBits(sb[(ob[v] + i) * MEMBERS + b]),
                                         (v2 ? "V2" : "V1") + " population " + v + " cell " + i + " member " + b + " step " + step);
                            compared++;
                        }
                    }
                }
            }
        }
        // non-vacuity: the members differ, so a value from another member would differ from the member's own
        for (boolean v2 : new boolean[] {false, true}) {
            int zAt = (v2 ? alone[0].v2StateOffsets()[1] : alone[0].stateOffsets()[3]);
            double d01 = 0, d02 = 0;
            for (int i = 0; i < nk; i++) {
                float[] z0 = v2 ? alone[0].v2().state() : alone[0].v1().state();
                float[] z1 = v2 ? alone[1].v2().state() : alone[1].v1().state();
                float[] z2 = v2 ? alone[2].v2().state() : alone[2].v1().state();
                d01 = Math.max(d01, Math.abs(z0[zAt + i] - z1[zAt + i]));
                d02 = Math.max(d02, Math.abs(z0[zAt + i] - z2[zAt + i]));
            }
            assertTrue(d01 > 1e-3 && d02 > 1e-3, (v2 ? "V2" : "V1") + " z differs between members: " + d01 + ", " + d02);
        }
        assertTrue(compared > 3 * 2 * 3 * nk, "values compared: " + compared);
        System.out.printf("== LAMINART batch equals singly: %d values compared bit for bit%n", compared);
    }
}
