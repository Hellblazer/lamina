// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.layer;

import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.Term;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-093 Phase 1 and lamina-82r.22: the Euler guard. Its premise is the Euler stability condition of the population's own equation,
 * dt times the decay rate under 2, for every population; a shunting population (e = 1) also keeps the increment bound it always had,
 * and an additive one (e = 0) does not take it, since nothing keeps an additive activity inside [-1, 1] (the LAMINART circuit's s reaches
 * about 7).
 */
class RateCheckTest {

    static final float SHUNT = 1f, ADD = 0f;

    @Test
    void aStepWhoseDecayRateTimesDtIsTwoOrMoreThrowsInEitherSign() {
        // lambda 700, dt 0.0025: 1.75 passes; 900: 2.25 throws, whatever the rate's sign or the population's form
        for (float e : new float[] {SHUNT, ADD}) {
            assertDoesNotThrow(() -> RateCheck.check(0f, 700f, 0.0025f, e, 0, 0, 0));
            var up = assertThrows(IllegalStateException.class, () -> RateCheck.check(1f, 900f, 0.0025f, e, 12, 3, 1));
            assertTrue(up.getMessage().contains("offset 12 cell 3 member 1"), up.getMessage());
            assertThrows(IllegalStateException.class, () -> RateCheck.check(-1f, 900f, 0.0025f, e, 0, 0, 0));
        }
        assertDoesNotThrow(() -> RateCheck.check(0f, 799f, 0.0025f, ADD, 0, 0, 0), "just under 2");
        assertThrows(IllegalStateException.class, () -> RateCheck.check(0f, 800f, 0.0025f, ADD, 0, 0, 0), "exactly 2 is not stable: the factor 1 + dt lambda is -1");
    }

    /** What the guard saw before for a shunting population: an increment past 1.5 in either sign, though the decay rate is within the Euler limit. */
    @Test
    void aShuntingPopulationStillThrowsOnAnIncrementPastOnePointFive() {
        assertEquals(1.5f, RateCheck.BOUND, 0f);
        assertThrows(IllegalStateException.class, () -> RateCheck.check(17f, 17f, 0.1f, SHUNT, 0, 0, 0), "increment 1.7, dt lambda 1.7");
        assertThrows(IllegalStateException.class, () -> RateCheck.check(-17f, 17f, 0.1f, SHUNT, 0, 0, 0));
        assertDoesNotThrow(() -> RateCheck.check(15f, 15f, 0.1f, SHUNT, 0, 0, 0), "exactly 1.5");
        assertDoesNotThrow(() -> RateCheck.check(-14f, 14f, 0.0025f, SHUNT, 0, 0, 0));
        assertDoesNotThrow(() -> RateCheck.check(0f, 0f, 0.0025f, SHUNT, 0, 0, 0));
    }

    /** What the guard used to refuse wrongly: an additive population that legitimately moves by more than 1.5 (s reaches 7) with a decay rate far inside the limit. */
    @Test
    void anAdditivePopulationMayMoveByMoreThanOnePointFiveWhileItIsEulerStable() {
        assertDoesNotThrow(() -> RateCheck.check(17f, 1f, 0.1f, ADD, 0, 0, 0), "increment 1.7, dt lambda 0.1");
        assertDoesNotThrow(() -> RateCheck.check(-70f, 1f, 0.1f, ADD, 0, 0, 0), "increment -7");
        assertThrows(IllegalStateException.class, () -> RateCheck.check(17f, 1f, 0.1f, SHUNT, 0, 0, 0), "the same step of a shunting population");
    }

    @Test
    void aNonFiniteRateOrDecayRateThrows() {
        for (float e : new float[] {SHUNT, ADD}) {
            assertThrows(IllegalStateException.class, () -> RateCheck.check(Float.NaN, 1f, 0.1f, e, 0, 0, 0));
            assertThrows(IllegalStateException.class, () -> RateCheck.check(Float.POSITIVE_INFINITY, 1f, 0.1f, e, 0, 0, 0));
            assertThrows(IllegalStateException.class, () -> RateCheck.check(1f, Float.NaN, 0.1f, e, 0, 0, 0));
            assertThrows(IllegalStateException.class, () -> RateCheck.check(1f, Float.POSITIVE_INFINITY, 0.1f, e, 0, 0, 0));
        }
    }

    /**
     * The decay rate bound: gate (decay + e P + 2 Q) / timeScale. eq 21's s: decay 1, e 0, P = sum H F(z), Q = sum T- s, time scale 1 / 2.5:
     * 2.5 (1 + 2 Q), the bound of the audit's first-step measurement.
     */
    @Test
    void theDecayRateBoundIsTheShuntingFormsWithQCountedTwice() {
        assertEquals(2.5f * (1f + 2f * 0.4f), RateCheck.lambda(1f, 1f, ADD, 3f, 0.4f, 1f / 2.5f), 1e-6f, "e 0: P does not enter");
        assertEquals(2.5f * (1f + 3f + 2f * 0.4f), RateCheck.lambda(1f, 1f, SHUNT, 3f, 0.4f, 1f / 2.5f), 1e-6f, "e 1: P enters once");
        assertEquals(0f, RateCheck.lambda(0f, 1f, SHUNT, 3f, 0.4f, 1f), 0f, "a closed rate gate stops the population");
    }

    /**
     * Through a layer step. An additive population with a drive of 17 and a decay of 1 moves by 1.7 at dt 0.1 (rate 17); its decay rate times
     * dt is 0.1, so it steps. The same drive on a shunting population (e = 1) has a decay rate 17 and an increment 1.7: it throws. An
     * additive population whose inhibition Q is large enough that dt (1 + 2 Q) passes 2 throws.
     */
    @Test
    void layersTakeTheStabilityConditionAndOnlyShuntingOnesTheIncrementBound() {
        int cells = 4, batch = 1;
        float[][] table = new float[Source.TABLE_SIZE][];
        table[Source.CUR] = new float[cells * batch];
        table[Source.INPUT] = new float[cells * batch];
        table[Source.SCRATCH] = new float[1];
        table[Source.OTHER_CUR] = new float[1];
        table[Source.OTHER_SCRATCH] = new float[1];
        java.util.Arrays.fill(table[Source.INPUT], 1f);
        float[] next = new float[cells * batch];
        Term[] drive = {new Linear(17f, Source.input(0))};
        Layer additive = new Layer23(0, cells, new Shunt(1f, 1f, 0f, 1f, 0f), drive, new Term[0], new Habituated[0], RateGate.none(Source.cur(0)));
        Layer shunting = new Layer23(0, cells, new Shunt(1f, 1f, 0f, 1f, 1f), drive, new Term[0], new Habituated[0], RateGate.none(Source.cur(0)));
        assertDoesNotThrow(() -> additive.step(table, next, batch, 0.1f));
        assertThrows(IllegalStateException.class, () -> shunting.step(table, next, batch, 0.1f));
        Layer inhibited = new Layer23(0, cells, new Shunt(1f, 1f, 0f, 1f, 0f), new Term[0], new Term[] {new Linear(10f, Source.input(0))}, new Habituated[0],
                                      RateGate.none(Source.cur(0)));
        assertDoesNotThrow(() -> inhibited.step(table, next, batch, 0.09f), "dt (1 + 2 Q) = 0.09 x 21 = 1.89");
        assertThrows(IllegalStateException.class, () -> inhibited.step(table, next, batch, 0.1f), "0.1 x 21 = 2.1");
    }

    @Test
    void theGuardIsOnInSurefire() {
        assertTrue(RateCheck.ON, "-Dlamina.cortical.rateCheck=true (pom surefire)");
    }
}
