// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartCapability.Scene;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** RDR-101 Step 6: the setting keys am and ln, from {@link LaminartCapability#parse} to the kit circuit. */
class LaminartSettingCrossTest {

    @Test
    void aTwelvePlaneSettingTakesA_mOf2point5AndNoFallbackUnlessToldOtherwise() {
        var dflt = LaminartCapability.parse("x:K=12").cross();
        assertEquals(2.5f, dflt.competitionGain());
        assertEquals(0f, dflt.normalizationGain());
        var am = LaminartCapability.parse("x:K=12,am=1.5").cross();
        assertEquals(1.5f, am.competitionGain());
        assertEquals(0f, am.normalizationGain());
        var ln = LaminartCapability.parse("x:K=12,ln=2.0").cross();
        assertEquals(2.5f, ln.competitionGain());
        assertEquals(2f, ln.normalizationGain());
        var both = LaminartCapability.parse("x:K=12,am=0,ln=2").cross();
        assertEquals(0f, both.competitionGain());
        assertEquals(2f, both.normalizationGain());
    }

    @Test
    void theOrderOfTheKeysDoesNotMatter() {
        var a = LaminartCapability.parse("x:am=1.5,ln=2.0,wp=.5,K=12");
        var b = LaminartCapability.parse("x:K=12,wp=.5,ln=2.0,am=1.5");
        assertEquals(a, b);
        assertEquals(1.5f, a.cross().competitionGain());
    }

    @Test
    void lnIsZeroOrTwoAndNothingElse() {
        for (String ln : new String[] {"1", "0.5", "-2", "2.5", "NaN"}) {
            assertThrows(IllegalArgumentException.class, () -> LaminartCapability.parse("x:K=12,ln=" + ln), "ln=" + ln);
        }
        assertEquals(0f, LaminartCapability.parse("x:K=12,ln=0").cross().normalizationGain());
        assertThrows(IllegalArgumentException.class, () -> LaminartCapability.parse("x:K=12,am=-1"));
        assertThrows(IllegalArgumentException.class, () -> LaminartCapability.parse("x:K=12,am=NaN"));
        assertThrows(IllegalArgumentException.class, () -> LaminartCapability.parse("x:K=12,am=Infinity"));
    }

    @Test
    void theTwoPlaneSettingsRefuseAmAndLnAndPrintAsBefore() {
        assertThrows(IllegalArgumentException.class, () -> LaminartCapability.parse("x:am=2.5"));
        assertThrows(IllegalArgumentException.class, () -> LaminartCapability.parse("x:ln=0"));
        assertThrows(IllegalArgumentException.class, () -> LaminartCapability.parse("x:K=2,am=2.5"));
        assertNull(LaminartCapability.parse("x:wp=.5").cross());
        assertNull(LaminartCapability.Setting.PRINT.cross());
        var core = LaminartCapability.parse(LaminartKitSetting.CORE5_CG4);
        assertEquals(-1, core.toString().indexOf("am="), "a two-plane setting prints as before");
        assertEquals(-1, core.toString().indexOf("ln="));
        assertTrue(LaminartCapability.parse("x:K=12,ln=2").toString().contains("am=2.5 ln=2.0"));
        assertThrows(IllegalArgumentException.class,
                     () -> new LaminartCapability.Setting("x", LaminartEquations.Params.PRINTED, LaminartEquations.Options.OFF,
                                                          LaminartEquations.Extras.DEFAULT, 1, 2, new LaminartCircuit.CrossOrientation(1f, 0f)));
    }

    @Test
    void theKitCircuitCarriesTheCrossOrientationOfItsSetting() {
        var blank = Scene.Raster.blank(5, 5);
        var plain = new LaminartCapabilityKit.Kit(LaminartCapability.parse("x:K=12"), blank, 0, 0, 0).circ;
        var fallback = new LaminartCapabilityKit.Kit(LaminartCapability.parse("x:K=12,ln=2"), blank, 0, 0, 0).circ;
        assertTrue(plain.competitionScratchOffsets()[0] >= 0, "K = 12 builds the competition");
        assertEquals(-1, plain.competitionScratchOffsets()[2], "no fallback without ln");
        assertTrue(fallback.competitionScratchOffsets()[2] >= 0, "ln=2.0 builds the fallback's pool");
        var two = new LaminartCapabilityKit.Kit(LaminartCapability.parse("x:wp=.5"), blank, 0, 0, 0).circ;
        assertEquals(-1, two.competitionScratchOffsets()[0], "K = 2 has neither");
        var viaSpec = LaminartKitSetting.circuit("x:K=12,am=1,ln=2", 5, 5);
        assertTrue(viaSpec.competitionScratchOffsets()[2] >= 0);
        assertEquals(-1, LaminartKitSetting.circuit(LaminartKitSetting.CORE5_CG4, 5, 5).competitionScratchOffsets()[0]);
    }

    /**
     * The setting's am is the gain of the circuit's competition, not only a number on the record: with z set in one cell, the
     * competition scratch of the circuit built from "K=12,am=a" is a times profile times G_1 times F(z), and a = 0 gives 0.
     */
    @Test
    void amReachesTheCircuitsCompetitionGain() {
        var lat = new LaminartLattice(5, 5, 12);
        var profile = LaminartOrientations.competitionProfile(12, LaminartOrientations.OMEGA_M);
        float gamma = LaminartCircuit.Options.PRINT.gamma();
        double[] seen = new double[3];
        float[] gains = {0f, 1.5f, 3f};
        for (int g = 0; g < gains.length; g++) {
            for (boolean viaKit : new boolean[] {false, true}) {
                String spec = "x:K=12,am=" + gains[g];
                var circ = viaKit ? new LaminartCapabilityKit.Kit(LaminartCapability.parse(spec), Scene.Raster.blank(5, 5), 0, 0, 0).circ
                                  : LaminartKitSetting.circuit(spec, 5, 5);
                circ.v1().state()[circ.stateOffsets()[3] + lat.index(2, 2, 0)] = .8f;
                circ.solve();
                int comp = circ.competitionScratchOffsets()[0];
                double got = circ.v1().scratch()[comp + lat.index(2, 3, 6)];
                double want = gains[g] * profile[0][6] * LaminartOrientations.gaussian1(0, -1) * (.8f - gamma);
                assertEquals(want, got, 1e-6, spec + (viaKit ? " (kit)" : " (spec)"));
                seen[g] = got;
            }
        }
        assertEquals(0.0, seen[0], 0.0, "am=0 turns the competition off");
        assertTrue(seen[1] > 1e-3, "and a positive am does not");
        assertEquals(2 * seen[1], seen[2], 1e-9, "the scratch is linear in am");
    }
}
