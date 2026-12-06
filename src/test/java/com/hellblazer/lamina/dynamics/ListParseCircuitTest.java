// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.dynamics.ListParseSubject.Impl;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Solver tests for {@link ListParseCircuit} and the feedback overload of
 * {@link ListParseWorkingMemory#step(float[], float[], float)}, Grossberg &amp; Pearson (2008) Eq (3).
 *
 * <p>Tests moved to {@link ListParseSubject}: 1; legacy-only: 3. The split is decided in code by
 * {@link ListParseSplitTest} (RDR-094 Step 2).
 */
@ExtendWith(ListParseSubject.WeightsUnchanged.class)
class ListParseCircuitTest {

    private static final ListParseMaskingField.Params P = ListParseMaskingField.Params.published();

    @Test
    @DisplayName("Eq(3) feedback term by hand: dY_i = -.1 Y + (1-Y)(I + b[X]+ + Σ_j f1(C_j) M_ji)")
    void layer6FeedbackByHand() {
        var mem = new ListParseWorkingMemory(2, 0.05f, 1.25f, 0.7f);
        mem.x()[0] = 0.2f; mem.x()[1] = -0.1f;
        mem.y()[0] = 0.3f; mem.y()[1] = 0.4f;
        float[] in = {0.1f, 0f};
        float[] fb = {0.25f, 0.5f};
        mem.step(in, fb, 1f);
        // Y0: -.1*.3 + (1-.3)(.1 + .7*.2 + .25) = -.03 + .7*.49 = .313 -> .3 + .313 = .613
        // Y1: -.1*.4 + (1-.4)(0 + .7*max(-.1,0) + .5) = -.04 + .3 = .26  -> .4 + .26 = .66
        assertEquals(0.613f, mem.y()[0], 1e-6f);
        assertEquals(0.66f, mem.y()[1], 1e-6f);
        // layer 4 is untouched by the feedback term
        // X0: -.1*.2 + (1-.2)(.1 + .05*.3) - 1.25*.2*(0 + .05*.4) = -.02 + .092 - .005 = .067 -> .267
        assertEquals(0.267f, mem.x()[0], 1e-6f);
    }

    @Test
    @DisplayName("Feedback length is checked; null feedback runs and leaves layer 6 on its feedback-free equation")
    void feedbackArgumentChecks() {
        var a = new ListParseWorkingMemory(4);
        float[] in = {0.1f, 0f, 0.1f, 0f};
        assertThrows(IllegalArgumentException.class, () -> a.step(in, new float[3], 0.01f));
        a.step(in, null, 1f);
        // Y0 = (1-0)(.1 + .7*0) = .1 from rest: no feedback contribution
        assertEquals(0.1f, a.y()[0], 1e-7f);
        assertEquals(0f, a.y()[1], 0f);
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Circuit step is simultaneous: from rest the chunks read X(t) = 0, not the updated X")
    void simultaneousUpdate(Impl impl) {
        var circ = impl.prefixes(3, ListParseParams.B, ListParseParams.published());
        circ.step(new float[]{0.1f, 0f, 0f}, 0.1f);
        assertEquals(0.01f, circ.x()[0], 1e-7f);        // X moved: dX = I = .1, dt .1
        for (float v : circ.c()) assertEquals(0f, v, 0f);   // C read X = 0 at t
        circ.step(new float[3], 0.1f);
        assertTrue(circ.c()[0] > 0f, "C reads X one step later");
    }

    @Test
    @DisplayName("Feedback is omitted by default (paper's simulations); on, it adds Σ f1(C) M to layer 6")
    void feedbackOption() {
        var off = ListParseCircuit.prefixes(2, ListParseWorkingMemory.PUBLISHED_B, P);
        assertFalse(off.topDownFeedback());
        var onField = ListParseMaskingField.prefixes(2, P);
        var on = new ListParseCircuit(new ListParseWorkingMemory(2), onField, true);
        var offTwin = new ListParseCircuit(new ListParseWorkingMemory(2), ListParseMaskingField.prefixes(2, P), false);
        // chunk 1 active (f1 = 1) with M = .001 on both items: feedback adds .001 to each Y_i, so after
        // one step of 1 with Y = 0, X = 0, no input: Y_i = (1-0)(0 + 0 + .001) = .001 (on) vs 0 (off)
        onField.c()[1] = 0.5f;
        offTwin.field().c()[1] = 0.5f;
        on.step(new float[2], 1f);
        offTwin.step(new float[2], 1f);
        assertEquals(0.001f, on.memory().y()[0], 1e-7f);
        assertEquals(0.001f, on.memory().y()[1], 1e-7f);
        assertEquals(0f, offTwin.memory().y()[0], 0f);
        // capacity mismatch is refused
        assertThrows(IllegalArgumentException.class,
                     () -> new ListParseCircuit(new ListParseWorkingMemory(3), ListParseMaskingField.prefixes(2, P), false));
    }
}
