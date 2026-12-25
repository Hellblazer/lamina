// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartCapability.LineScene;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Scene;
import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Setting;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * lamina-6up: the seeds of the FP64 and kit LAMINART harnesses as they stood at 5997dfe. The scene stream was
 * {@code new Random(seed * 1000003 + index * 7919 + 17)}; each literal below is that expression worked out by hand at seed 17,
 * draw 2 of its family.
 */
class LaminartHarnessSeedTest {

    @ParameterizedTest
    @CsvSource({"17, 3, 17023825", "3, 17, 3134649"})
    void sceneStream(long seed, int index, long historical) {
        assertStream(historical, LaminartCapability.rng(seed, index));
    }

    /** C1 starts, index 100 * type + 2: the FP64 donor, and the kit's state cells, which hold the donor's values as floats. */
    @ParameterizedTest
    @CsvSource({"0, 17015906", "1, 17807806"})
    void c1Start(int type, long historical) {
        var st = Setting.PRINT;
        var blank = Scene.Raster.blank(LaminartCapability.C1_ROWS, LaminartCapability.C1_COLS);
        var expected = st.build(blank, 0, 0, 0);
        LaminartCapability.perturbStart(expected, type, new Random(historical));
        var donor = LaminartCapability.c1StartDonor(st, blank, type, 17, 2);
        var kit = LaminartCapabilityKit.startKit(st, blank, type, 17, 2);
        for (int area = 0; area < 2; area++) {
            var e = area == 0 ? expected.v1 : expected.v2;
            var d = area == 0 ? donor.v1 : donor.v2;
            assertArrayEquals(e.m, d.m);
            assertArrayEquals(e.z, d.z);
            assertArrayEquals(e.s, d.s);
            int[] o = area == 0 ? kit.circ.stateOffsets() : kit.circ.v2StateOffsets();
            float[] state = area == 0 ? kit.s1() : kit.s2();
            int om = area == 0 ? o[2] : o[0], oz = area == 0 ? o[3] : o[1], os = area == 0 ? o[4] : o[2];
            for (int i = 0; i < e.z.length; i++) {
                assertEquals((float) e.m[i], state[om + i]);
                assertEquals((float) e.z[i], state[oz + i]);
                assertEquals((float) e.s[i], state[os + i]);
            }
        }
    }

    /** The C1(c) and C1(d) scenes and the C1(d) perturbation, which both harnesses take from these methods: index 502, 902, 952. */
    @Test
    void c1ScenesAndPerturbation() {
        assertScene(LaminartCapability.lineScene(new Random(20975406L), true), LaminartCapability.c1OffsetScene(17, 2));
        assertScene(LaminartCapability.lineScene(new Random(24143006L), false), LaminartCapability.c1DecayScene(17, 2));
        assertStream(24538956L, LaminartCapability.c1DecayPerturbationRng(17, 2));
    }

    /** The C2b4 render check's phases, new Random(seed * 31 + (long) degrees): its luminance ranges as 5997dfe printed them at seed 17. */
    @Test
    void c2b4RenderPhases() {
        var actual = LaminartC2b4.renderCheck(17, 0).lines().filter(l -> l.contains(" deg: luminance sum ")).map(String::strip).toList();
        assertEquals(java.util.List.of("0 deg: luminance sum 2.4390 to 3.9293, peak luminance 0.1637 to 0.2308",
                                       "15 deg: luminance sum 3.2865 to 3.4015, peak luminance 0.2550 to 0.2691",
                                       "30 deg: luminance sum 3.2531 to 3.3867, peak luminance 0.2499 to 0.2592",
                                       "45 deg: luminance sum 3.0415 to 3.7810, peak luminance 0.1868 to 0.2841",
                                       "60 deg: luminance sum 3.2464 to 3.3855, peak luminance 0.2500 to 0.2601",
                                       "75 deg: luminance sum 3.2840 to 3.4087, peak luminance 0.2578 to 0.2688",
                                       "90 deg: luminance sum 2.4000 to 3.9293, peak luminance 0.1618 to 0.2308"), actual);
    }

    private static void assertStream(long historical, Random actual) {
        assertArrayEquals(new Random(historical).longs(8).toArray(), actual.longs(8).toArray());
    }

    private static void assertScene(LineScene expected, LineScene actual) {
        assertEquals(expected.strength(), actual.strength());
        assertArrayEquals(expected.segments(), actual.segments());
        assertArrayEquals(expected.raster().image(), actual.raster().image());
    }
}
