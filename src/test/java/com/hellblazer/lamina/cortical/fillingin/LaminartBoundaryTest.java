// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import com.hellblazer.lamina.cortical.laminart.LaminartKitSetting;
import com.hellblazer.lamina.cortical.laminart.LaminartLattice;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LaminartBoundaryTest {

    /** The read: sum over orientation of [z - Gamma]+, the mean of the four cells around each corner, times the gain. */
    @Test
    void readSumsOrientationsRectifiesAveragesAndScales() {
        int rows = 4, cols = 5, plane = rows * cols;
        var circuit = LaminartKitSetting.circuit(LaminartKitSetting.CORE5_CG4, rows, cols);
        var lb = new LaminartBoundary(circuit, new LaminartLattice(rows, cols, 2), 0.25f, 2f, 0.1f, 1e-5f, 10f);
        float[] z = circuit.v2().state();
        int z2 = circuit.v2StateOffsets()[1];
        z[z2 + 1 * cols + 1] = 0.75f; // orientation 0, cell (1, 1): F = 0.5
        z[z2 + plane + 1 * cols + 1] = 0.45f; // orientation 1, same cell: F = 0.2
        z[z2 + 1 * cols + 2] = 0.2f; // below Gamma: no output
        float[] y = new float[(rows - 1) * (cols - 1)];
        lb.read(y);
        int bc = cols - 1;
        for (int a = 0; a < rows - 1; a++) {
            for (int b = 0; b < bc; b++) {
                boolean around = a <= 1 && a + 1 >= 1 && b <= 1 && b + 1 >= 1; // the corner's four cells include (1, 1)
                assertEquals(around ? 2f * 0.25f * 0.7f : 0f, y[a * bc + b], 1e-6f, "corner " + a + "," + b);
            }
        }
    }

    /** A bright line settles to a boundary along it and none far from it (the shape of LAMINART C2a). */
    @Test
    void aLineSettlesToABoundaryAlongItAndNoneFarAway() {
        int rows = 12, cols = 52;
        var circuit = LaminartKitSetting.circuit(LaminartKitSetting.CORE5_CG4, rows, cols);
        float gamma = LaminartKitSetting.gamma(LaminartKitSetting.CORE5_CG4);
        var lb = new LaminartBoundary(circuit, new LaminartLattice(rows, cols, 2), gamma, 1f, LaminartKitSetting.dt(), LaminartKitSetting.rateTol(), 2500f);
        float[] image = new float[rows * cols];
        for (int r = 5; r <= 6; r++) {
            for (int c = 14; c < 38; c++) image[r * cols + c] = 0.12f;
        }
        float[] y = new float[(rows - 1) * (cols - 1)];
        lb.compute(image, y);
        assertTrue(lb.lastConverged(), "settled at t " + lb.lastT());
        int bc = cols - 1;
        assertTrue(y[5 * bc + 25] > 0f, "boundary on the line: " + y[5 * bc + 25]);
        for (int b = 0; b < bc; b++) {
            assertEquals(0f, y[0 * bc + b], 0f, "row 0, far from the line, corner " + b);
            assertEquals(0f, y[(rows - 2) * bc + b], 0f, "row " + (rows - 2) + ", far from the line, corner " + b);
        }
    }
}
