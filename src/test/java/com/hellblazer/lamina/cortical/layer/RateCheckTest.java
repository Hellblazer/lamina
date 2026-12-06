// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.layer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** RDR-093 Phase 1: the Euler-increment guard, its throw path and its flag. */
class RateCheckTest {

    @Test
    void anIncrementPastTheBoundThrowsInEitherSign() {
        var up = assertThrows(IllegalStateException.class, () -> RateCheck.check(700f, 0.0025f, 12, 3, 1));
        assertTrue(up.getMessage().contains("offset 12 cell 3 member 1"), up.getMessage());
        assertThrows(IllegalStateException.class, () -> RateCheck.check(-700f, 0.0025f, 0, 0, 0));
    }

    @Test
    void anIncrementAtOrBelowTheBoundPasses() {
        assertEquals(1.5f, RateCheck.BOUND, 0f);
        assertDoesNotThrow(() -> RateCheck.check(600f, 0.0025f, 0, 0, 0)); // exactly 1.5
        assertDoesNotThrow(() -> RateCheck.check(-14f, 0.0025f, 0, 0, 0)); // the largest printed self-rate, 0.035
        assertDoesNotThrow(() -> RateCheck.check(0f, 0.0025f, 0, 0, 0));
    }

    @Test
    void theGuardIsOnInSurefire() {
        assertTrue(RateCheck.ON, "-Dlamina.cortical.rateCheck=true (pom surefire)");
    }
}
