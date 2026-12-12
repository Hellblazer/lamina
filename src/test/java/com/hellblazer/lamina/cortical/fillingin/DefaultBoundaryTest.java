// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

import com.hellblazer.lamina.cortical.laminart.LaminartKitSetting;
import com.hellblazer.lamina.cortical.laminart.LaminartLattice;
import com.hellblazer.lamina.cortical.lightness.LightnessFrontEnd;
import com.hellblazer.lamina.cortical.lightness.LightnessParams;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The default boundary of the surface stage is LAMINART's, at the setting, gain set and cap that scored F1 to F3 in
 * docs/fillingin/README.md (core5-cg4, input gain 10, output gain 5.6, cap t = 10000); the lightness contrast is the
 * explicit option. The numbers are written out here, not read from the constants under test.
 */
class DefaultBoundaryTest {

    static final LightnessParams LP = LightnessParams.paper();
    static final int ROWS = 12, COLS = 14;

    static float[] twoLevel(float dark, float light) {
        float[] img = new float[ROWS * COLS];
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) img[r * COLS + c] = c < COLS / 2 ? dark : light;
        }
        return img;
    }

    @Test
    void theDefaultStageIsLaminartAtTheRecordedGainsAndCap() {
        var stage = new SurfaceLightness(LP, FillingInParams.printed(), ROWS, COLS);
        assertTrue(stage.usesLaminartBoundary());
        assertNotNull(stage.laminartBoundary());
        assertEquals(10f, stage.inputGain(), 0f);
        assertEquals(5.6f, stage.laminartBoundary().gain(), 0f);
        assertEquals(10000f, stage.laminartBoundary().capT(), 0f);
    }

    @Test
    void theLightnessContrastIsTheNamedOption() {
        var stage = SurfaceLightness.lightnessContrast(LP, FillingInParams.printed(), ROWS, COLS);
        assertFalse(stage.usesLaminartBoundary());
        assertNull(stage.laminartBoundary());
    }

    /** The default stage's boundary is the harness's {@code core5-cg4} circuit on S times 10, read at 5.6 and settled to 10000, bit for bit. */
    @Test
    void theDefaultBoundaryIsTheRecordedCircuitOnSTimesTheGainAndDiffersFromTheContrast() {
        var fe = new LightnessFrontEnd(LP, ROWS, COLS);
        fe.process(twoLevel(0.1f, 0.6f), 1e-5f);
        var stage = new SurfaceLightness(LP, FillingInParams.printed(), ROWS, COLS);
        assertTrue(stage.process(fe) > 0);

        String spec = LaminartKitSetting.CORE5_CG4;
        var ref = new LaminartBoundary(LaminartKitSetting.circuit(spec, ROWS, COLS), new LaminartLattice(ROWS, COLS, 2), LaminartKitSetting.gamma(spec),
                                       5.6f, LaminartKitSetting.dt(), LaminartKitSetting.rateTol(), 10000f);
        float[] input = fe.retinal().clone();
        for (int i = 0; i < input.length; i++) input[i] *= 10f;
        float[] y = new float[(ROWS - 1) * (COLS - 1)];
        ref.compute(input, y);
        assertTrue(ref.lastConverged(), "the reference settled at t " + ref.lastT());
        assertArrayEquals(y, stage.boundary());

        int edge = COLS / 2 - 1, bc = COLS - 1; // the step is between columns 6 and 7: corner column 6
        float max = 0f;
        for (float v : y) max = Math.max(max, v);
        assertTrue(max > 0f, "the LAMINART boundary is not empty");
        assertTrue(y[(ROWS / 2) * bc + edge] > 0f, "boundary on the step");

        var contrast = SurfaceLightness.lightnessContrast(LP, FillingInParams.printed(), ROWS, COLS);
        contrast.process(fe);
        assertFalse(java.util.Arrays.equals(contrast.boundary(), stage.boundary()), "the two boundaries differ");
    }
}
