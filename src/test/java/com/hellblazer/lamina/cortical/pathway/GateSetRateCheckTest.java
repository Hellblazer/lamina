// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import com.hellblazer.lamina.cortical.kernel.Signal;
import com.hellblazer.lamina.cortical.layer.RateCheck;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GateSetRateCheckTest {

    @Test
    void decayIncludesRecoveryAndBothDepletionTerms() {
        assertTrue(RateCheck.ON);
        var gates = new GateSet(new Habituated(0.5f, 0.5f, 1f, 0, Source.cur(1), Signal.IDENTITY));
        float[][] table = {{1f, 1f}};
        float[] next = {9f};
        gates.update(table, next, 0, 0.5f);
        assertEquals(0.25f, next[0]);
        var failure = assertThrows(IllegalStateException.class, () -> gates.update(table, next, 0, 1f));
        assertTrue(failure.getMessage().contains("decay rate 2.0"));
        assertEquals(0.25f, next[0]);
    }

    @Test
    void signedSignalCanGiveALargeFiniteIncrement() {
        var gates = new GateSet(new Habituated(0.5f, 1f, 0f, 0, Source.cur(1), Signal.IDENTITY));
        float[] next = new float[1];
        gates.update(new float[][] {{8f, -1f}}, next, 0, 1f);
        assertEquals(12.5f, next[0]);
    }

    @Test
    void nonfiniteRateIsRejectedWithFiniteDecay() {
        var gates = new GateSet(new Habituated(1f, 1f, 0f, 0, Source.cur(1), Signal.IDENTITY));
        float[][] table = {{Float.POSITIVE_INFINITY, 1f}};
        assertThrows(IllegalStateException.class, () -> gates.update(table, new float[1], 0, 0.5f));
    }

    @Test
    void aLaterGateRejectionLeavesEveryDestinationUntouched() {
        var gates = new GateSet(new Habituated(1f, 0f, 0f, 0, Source.cur(2), Signal.IDENTITY),
                                new Habituated(1f, 1f, 0f, 1, Source.cur(2), Signal.IDENTITY));
        float[][] table = {{0f, 0f, 1f}};
        float[] next = {9f, 8f};
        assertThrows(IllegalStateException.class, () -> gates.update(table, next, 0, 1f));
        assertEquals(9f, next[0]);
        assertEquals(8f, next[1]);
    }

    @Test
    void aFiniteRateCanStillOverflowTheProspectiveGate() {
        var gates = new GateSet(new Habituated(0f, 1f, 0f, 0, Source.cur(1), Signal.IDENTITY));
        float[][] table = {{Float.MAX_VALUE, -1f}};
        float[] next = {9f};
        assertThrows(IllegalStateException.class, () -> gates.update(table, next, 0, 1f));
        assertEquals(9f, next[0]);
    }

    @Test
    void aliasedSignalContributesItsOwnDerivative() {
        var gates = new GateSet(new Habituated(0f, 1f, 0f, 0, Source.scratch(0), Signal.IDENTITY));
        float[] cur = {1f};
        float[][] table = {cur, cur};
        float[] next = new float[1];
        gates.update(table, next, 0, 0.5f);
        assertEquals(0.5f, next[0]);
        var failure = assertThrows(IllegalStateException.class, () -> gates.update(table, next, 0, 1f));
        assertTrue(failure.getMessage().contains("decay rate 2.0"));
    }

    @Test
    void rectifiedAliasedSignalUsesOneSidedDecayAtTheKink() {
        var gates = new GateSet(new Habituated(0f, 1f, 0f, 0, Source.cur(0), Signal.thresholdLinear(2f)));
        float[] cur = {1.75f};
        float[][] table = {cur};
        float[] next = new float[1];
        gates.update(table, next, 0, 1f);
        assertEquals(1.75f, next[0]);
        cur[0] = 2f;
        var failure = assertThrows(IllegalStateException.class, () -> gates.update(table, next, 0, 1f));
        assertTrue(failure.getMessage().contains("decay rate 2.0"));
    }
}
