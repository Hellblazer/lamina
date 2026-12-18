// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hellblazer.lamina.cortical.pathway.Source;
import org.junit.jupiter.api.Test;

class ListParsePopulationRateCheckTest {

    @Test
    void selectionCountsOtherCellsInhibitionOnce() {
        var field = new PlanSelectionField(0, 2, 2, 0, 1, MotorParams.S_THRESHOLD);
        float[][] table = new float[Source.TABLE_SIZE][];
        table[Source.CUR] = new float[]{0f, 1f, 0f, 0f};
        table[Source.OTHER_CUR] = new float[]{0f};
        float[] next = new float[2];

        // For cell 0, lambda = .1 + 10. The rate is zero, so only the decay check can reject the step.
        assertDoesNotThrow(() -> field.step(table, next, 1, .15f));
        assertThrows(IllegalStateException.class, () -> field.step(table, next, 1, .2f));
    }

    @Test
    void selectionUsesTheLocalSelfExcitationSlopeAndChecksTheKink() {
        var field = new PlanSelectionField(0, 1, 1, 0, 1, MotorParams.S_THRESHOLD);
        float[][] table = new float[Source.TABLE_SIZE][];
        table[Source.CUR] = new float[]{.75f, 0f};
        table[Source.OTHER_CUR] = new float[]{0f};
        float[] next = new float[1];

        // The self-excitation slope reduces lambda from .35 to .1.
        assertDoesNotThrow(() -> field.step(table, next, 1, 10f));

        // At the kink the left-hand decay is .1 and the right-hand decay is -.4.
        table[Source.CUR][0] = MotorParams.S_THRESHOLD;
        assertThrows(IllegalStateException.class, () -> field.step(table, next, 1, 20f));
    }

    @Test
    void motorPlanIncludesTheHillSlopeAboveItsCeiling() {
        var field = new MotorPlanField(0, 1, 1, 2, 3, 0, 0, 1, MotorParams.printed());
        float[][] table = new float[Source.TABLE_SIZE][];
        table[Source.CUR] = new float[]{1.5f, 0f, 0f, 0f};
        table[Source.OTHER_CUR] = new float[]{0f};
        table[Source.INPUT] = new float[]{0f};
        float[] next = new float[1];

        // dt * lambda is about 2.1 with the Hill derivative and 1.9 with frozen excitation.
        // The magnitude of the increment is below 1.5 at both step sizes.
        assertDoesNotThrow(() -> field.step(table, next, 1, 4f));
        assertThrows(IllegalStateException.class, () -> field.step(table, next, 1, 4.85f));
    }

    @Test
    void rankCountsIncomingInhibitionOnce() {
        var field = new RankMap(0, 2, 0, 1, RankParams.engineered());
        float[][] table = new float[Source.TABLE_SIZE][];
        table[Source.CUR] = new float[]{0f, 0f};
        table[Source.OTHER_CUR] = new float[]{1f};
        float[] next = new float[2];

        // Both incoming sigmoids are near 1, so cell 0 has lambda near 101.
        assertDoesNotThrow(() -> field.step(table, next, 1, .015f));
        assertThrows(IllegalStateException.class, () -> field.step(table, next, 1, .02f));
    }

    @Test
    void rankWithAWideFloorAllowsAnIncrementWithinTheWiderSpan() {
        var field = new RankMap(0, 2, 0, 1, RankParams.engineered().withMapFloor(1f));
        float[][] table = new float[Source.TABLE_SIZE][];
        table[Source.CUR] = new float[]{1f, 0f};
        table[Source.OTHER_CUR] = new float[]{1f};
        float[] next = new float[2];

        field.step(table, next, 1, .009f);
        assertEquals(-.80045f, next[0], .00001f);
    }

    @Test
    void rankAtTheDefaultFloorRejectsAnIncrementExceedingTheEngineeringCap() {
        var field = new RankMap(0, 2, 0, 1, RankParams.engineered());
        float[][] table = new float[Source.TABLE_SIZE][];
        table[Source.CUR] = new float[]{1f, 0f};
        table[Source.OTHER_CUR] = new float[]{1f};
        float[] next = new float[2];

        // The step has dt * lambda near 1.72 but the magnitude of the increment exceeds 1.5.
        var error = assertThrows(IllegalStateException.class, () -> field.step(table, next, 1, .017f));
        assertTrue(error.getMessage().contains("within 1.5"));
    }

    @Test
    void positionAllowsLargeFiniteIncrementsAndRejectsNonfiniteRates() {
        var field = new PresentPosition(0, 1, 1, 2);
        float[][] table = new float[Source.TABLE_SIZE][];
        table[Source.CUR] = new float[]{0f, 4f, 2f};
        float[] next = new float[1];

        field.step(table, next, 1, 1f);
        assertEquals(8f, next[0]);
        table[Source.CUR][1] = Float.POSITIVE_INFINITY;
        assertThrows(IllegalStateException.class, () -> field.step(table, next, 1, 1f));

        table[Source.CUR] = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, 1f};
        var failure = assertThrows(IllegalStateException.class, () -> field.step(table, next, 1, 1f));
        assertTrue(failure.getMessage().contains("nonfinite position"));
        assertEquals(8f, next[0]);
    }
}
