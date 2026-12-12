// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityStates.Interval;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** lamina-63u: the no-worse-than-the-start rule and the verdict of the calibrated-start harness. */
class Kg14CapabilityCalibratedTest {

    static Kg14CapabilityLearned.Score score(int recognized, Interval order, Interval n20, Interval n30) {
        Interval all = Kg14CapabilityStates.wilson(600, 600);
        return new Kg14CapabilityLearned.Score(205, new int[205], recognized, recognized, recognized, recognized, 0, Kg14CapabilityStates.wilson(recognized, 205), order,
                                               new Interval[] {all, n20, n30});
    }

    @Test
    void keepsAllowsAFallOfTheStartsHalfWidthAndNoMore() {
        Interval start = Kg14CapabilityStates.wilson(560, 600);
        double half = (start.hi() - start.lo()) / 2;
        assertTrue(half > 0.01 && half < 0.03, "half-width " + half);
        assertTrue(Kg14CapabilityCalibrated.keeps(start, start));
        assertTrue(Kg14CapabilityCalibrated.keeps(Kg14CapabilityStates.wilson(600, 600), start), "a rise passes");
        assertTrue(Kg14CapabilityCalibrated.keeps(Kg14CapabilityStates.wilson(560 - (int) (0.5 * half * 600), 600), start), "a fall of half the half-width passes");
        assertFalse(Kg14CapabilityCalibrated.keeps(Kg14CapabilityStates.wilson(560 - (int) (1.5 * half * 600), 600), start), "a fall of 1.5 half-widths fails");
    }

    @Test
    void verdictNeedsTheBarAndBothNoWorseLines() {
        Interval ord = Kg14CapabilityStates.wilson(500, 500), p20 = Kg14CapabilityStates.wilson(580, 600), p30 = Kg14CapabilityStates.wilson(500, 600);
        var structured = score(205, ord, p20, p30);
        assertTrue(Kg14CapabilityCalibrated.verdict(structured, structured, structured).met());
        // a start that is better than the learned field at noise 30 by more than its half-width: the bar can pass and the keep line fail
        var start = score(100, ord, Kg14CapabilityStates.wilson(585, 600), Kg14CapabilityStates.wilson(560, 600));
        var learned = score(205, ord, p20, p30);
        var v = Kg14CapabilityCalibrated.verdict(learned, start, structured);
        assertTrue(v.bar().met());
        assertTrue(v.keeps20(), "580 against 585 of 600 is within the half-width");
        assertFalse(v.keeps30(), "500 against 560 of 600 is not");
        assertFalse(v.met());
        assertFalse(Kg14CapabilityCalibrated.verdict(score(100, ord, p20, p30), start, structured).met(), "recognized fails the bar");
    }

    /**
     * The arm names are matched explicitly. {@code reset} once ended in "set" and so ran with the item-set key; the recorded 120 of 205 is the
     * arm with neither fast commit nor an eligibility rule.
     */
    @Test
    void armNamesSelectTheirOwnConfiguration() {
        var reset = Kg14CapabilityCalibrated.ArmConfig.of("reset");
        assertFalse(reset.fast() || reset.sameSet() || reset.wm(), "the plain identity reset has no fast commit and no rule");
        assertTrue(Kg14CapabilityCalibrated.ArmConfig.of("resetfast").fast());
        assertFalse(Kg14CapabilityCalibrated.ArmConfig.of("resetfast").sameSet());
        assertTrue(Kg14CapabilityCalibrated.ArmConfig.of("resetset").sameSet());
        assertFalse(Kg14CapabilityCalibrated.ArmConfig.of("resetset").fast());
        var fastSet = Kg14CapabilityCalibrated.ArmConfig.of("resetfastset");
        assertTrue(fastSet.fast() && fastSet.sameSet() && !fastSet.wm());
        var fastWm = Kg14CapabilityCalibrated.ArmConfig.of("resetfastwm");
        assertTrue(fastWm.fast() && !fastWm.sameSet() && fastWm.wm());
        assertFalse(fastWm.printedAlpha() || fastWm.randomStart(), "the declared arm keeps alpha 1.0 and the calibrated start");
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> Kg14CapabilityCalibrated.ArmConfig.of("resetfastsets"));
    }

    /** lamina-0la: each ablation arm is {@code resetfastwm} with exactly one piece put back, or both alpha and fast commit. */
    @Test
    void ablationArmsPutBackOnePieceEach() {
        var pa = Kg14CapabilityCalibrated.ArmConfig.of("resetfastwmpa");
        assertTrue(pa.fast() && pa.wm() && !pa.sameSet() && pa.printedAlpha() && !pa.randomStart());
        var a0 = Kg14CapabilityCalibrated.ArmConfig.of("resetwm");
        assertTrue(!a0.fast() && a0.wm() && !a0.sameSet() && !a0.printedAlpha() && !a0.randomStart());
        var both = Kg14CapabilityCalibrated.ArmConfig.of("resetwmpa");
        assertTrue(!both.fast() && both.wm() && !both.sameSet() && both.printedAlpha() && !both.randomStart());
        var rs = Kg14CapabilityCalibrated.ArmConfig.of("resetfastwmrs");
        assertTrue(rs.fast() && rs.wm() && !rs.sameSet() && !rs.printedAlpha() && rs.randomStart());
        for (String old : new String[] {"reset", "resetset", "resetfast", "resetfastset"}) {
            var c = Kg14CapabilityCalibrated.ArmConfig.of(old);
            assertFalse(c.printedAlpha() || c.randomStart(), old + " is unchanged");
        }
        assertEquals(0.001f, Kg14Params.LEARNING_RATE, "the printed alpha");
    }

    /**
     * lamina-j3c: fast commit's rate is alpha A (Commitment.learn), so the gain follows the arm's alpha. At alpha 1.0 it is the A = 1000 of every
     * earlier record, so those arms are reproduced; at the printed alpha it is 1e6, and the product is the same.
     */
    @Test
    void fastGainHoldsTheFastCommitRate() {
        assertEquals(1000f, Kg14CapabilityCalibrated.fastGain(1.0f), 0f, "alpha 1.0: the recorded A");
        assertEquals(1_000_000f, Kg14CapabilityCalibrated.fastGain(Kg14Params.LEARNING_RATE), 0f, "the printed alpha");
        for (float alpha : new float[] {1.0f, .1f, Kg14Params.LEARNING_RATE}) {
            assertEquals(Kg14CapabilityCalibrated.FAST_RATE, alpha * Kg14CapabilityCalibrated.fastGain(alpha), 1e-3f * Kg14CapabilityCalibrated.FAST_RATE);
        }
        assertEquals(Kg14Params.LEARNING_RATE, Kg14CapabilityCalibrated.parseAlpha("printed"), 0f);
        assertEquals(1.0f, Kg14CapabilityCalibrated.parseAlpha("1.0"), 0f);
        assertEquals(Kg14Params.LEARNING_RATE, Kg14ScaleLearned.ALPHA, 0f, "the scale study trains at the printed rate");
        assertEquals(Kg14CapabilityCalibrated.fastGain(Kg14ScaleLearned.ALPHA), Kg14ScaleLearned.FAST, 0f);
    }
}
