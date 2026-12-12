// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import org.junit.jupiter.api.Test;

import java.util.SplittableRandom;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The library circuit of {@code core5-cg4} is the capability harness's circuit of the same spec, bit for bit. */
class LaminartCore5Cg4Test {

    static final int ROWS = 14, COLS = 18, STEPS = 1500;

    @Test
    void theConstantsAreTheCapabilitySettings() {
        String spec = LaminartKitSetting.CORE5_CG4;
        assertEquals(LaminartKitSetting.gamma(spec), LaminartCore5Cg4.GAMMA, 0f);
        assertEquals(LaminartKitSetting.dt(), LaminartCore5Cg4.DT, 0f);
        assertEquals(LaminartKitSetting.rateTol(), LaminartCore5Cg4.RATE_TOL, 0f);
        assertEquals(LaminartCapabilityKit.options(LaminartCapability.parse(spec)), LaminartCore5Cg4.OPTIONS);
    }

    @Test
    void theCircuitStepsLikeTheHarnessCircuitOnAnImage() {
        var lib = LaminartCore5Cg4.circuit(ROWS, COLS);
        var ref = LaminartKitSetting.circuit(LaminartKitSetting.CORE5_CG4, ROWS, COLS);
        var rng = new SplittableRandom(20261211L);
        float[] image = new float[ROWS * COLS];
        for (int r = 3; r < 11; r++) { // a vertical bar (3, about S times the input gain of the filling-in stage), and speckle off it, so every pathway carries a signal
            image[r * COLS + 8] = 3f;
            image[r * COLS + 9] = 3f;
        }
        for (int i = 0; i < image.length; i++) image[i] += rng.nextInt(8) == 0 ? 0.1f * (float) rng.nextDouble() : 0f;
        lib.stimulus(image, 0, 0f, 0f, 0f);
        ref.stimulus(image, 0, 0f, 0f, 0f);
        for (int s = 0; s < STEPS; s++) {
            lib.step(LaminartCore5Cg4.DT);
            ref.step(LaminartCore5Cg4.DT);
        }
        assertArrayEquals(ref.v1().state(), lib.v1().state());
        assertArrayEquals(ref.v2().state(), lib.v2().state());
        float peak1 = 0f, peak2 = 0f;
        for (float v : lib.v1().state()) peak1 = Math.max(peak1, Math.abs(v));
        for (float v : lib.v2().state()) peak2 = Math.max(peak2, Math.abs(v));
        assertTrue(peak1 > 0f && peak2 > 0f, "both areas moved: V1 peak " + peak1 + ", V2 peak " + peak2); // so equality is not of two zero states
    }
}
