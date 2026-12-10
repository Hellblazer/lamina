// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.hellblazer.lamina.cortical.listparse.ListParseDescription;
import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.dynamics.ListParseSubject.Impl;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Solver tests for the LIST PARSE kit circuit ({@link com.hellblazer.lamina.cortical.listparse.ListParseKitCircuit})
 * and its eq 3 top-down term, Grossberg &amp; Pearson (2008) Eq (3). Frozen weights: the circuit is built with no law.
 */
@org.junit.jupiter.api.extension.ExtendWith(ListParseSubject.InertChunks.class) // every working-memory subject keeps its chunk at exactly 0
class ListParseCircuitTest {

    @Test
    @DisplayName("Eq(3) feedback term by hand: dY_i = -.1 Y + (1-Y)(I + b[X]+ + Σ_j f1(C_j) M_ji)")
    void layer6FeedbackByHand() {
        // one chunk over both items, C = .5 so f1 = 1, M = (.25, .5): the feedback into layer 6 is (.25, .5).
        // Self-excluded, so a lone chunk has no inhibition term and the step of 1 stays inside the kit's
        // Euler bound (|rate dt| <= 1.5); the legacy circuit gives the same zero inhibition.
        var d = new ListParseDescription(2, new int[][] {{0, 1}}, new float[2], new float[] {0.25f, 0.5f},
                                         ListParseParams.published().withTopDown(true).withSelfInhibition(false));
        var circ = Impl.build(d);
        circ.load(new float[] {0.2f, -0.1f}, new float[] {0.3f, 0.4f}, new float[] {0.5f});
        circ.step(new float[] {0.1f, 0f}, 1f);
        // Y0: -.1*.3 + (1-.3)(.1 + .7*.2 + .25) = -.03 + .7*.49 = .313 -> .3 + .313 = .613
        // Y1: -.1*.4 + (1-.4)(0 + .7*max(-.1,0) + .5) = -.04 + .3 = .26  -> .4 + .26 = .66
        assertEquals(0.613f, circ.y()[0], 1e-6f);
        assertEquals(0.66f, circ.y()[1], 1e-6f);
        // layer 4 is untouched by the feedback term
        // X0: -.1*.2 + (1-.2)(.1 + .05*.3) - 1.25*.2*(0 + .05*.4) = -.02 + .092 - .005 = .067 -> .267
        assertEquals(0.267f, circ.x()[0], 1e-6f);
    }

    @Test
    @DisplayName("No top-down term runs layer 6 on its feedback-free equation; the description refuses weights of the wrong size")
    void feedbackArgumentChecks() {
        // feedback off: Y0 = (1-0)(.1 + .7*0) = .1 from rest after a step of 1, no feedback contribution
        var a = Impl.workingMemory(4, ListParseParams.B);
        a.step(new float[] {0.1f, 0f, 0.1f, 0f}, 1f);
        assertEquals(0.1f, a.y()[0], 1e-7f);
        assertEquals(0f, a.y()[1], 0f);
        // the feedback weights M are items x chunks: a description with another length is refused
        var p = ListParseParams.published();
        assertThrows(IllegalArgumentException.class,
                     () -> new ListParseDescription(4, new int[][] {{0, 1}}, new float[4], new float[3], p));
    }

    @Test
    @DisplayName("Circuit step is simultaneous: from rest the chunks read X(t) = 0, not the updated X")
    void simultaneousUpdate() {
        var circ = Impl.prefixes(3, ListParseParams.B, ListParseParams.published());
        circ.step(new float[]{0.1f, 0f, 0f}, 0.1f);
        assertEquals(0.01f, circ.x()[0], 1e-7f);        // X moved: dX = I = .1, dt .1
        for (float v : circ.c()) assertEquals(0f, v, 0f);   // C read X = 0 at t
        circ.step(new float[3], 0.1f);
        assertTrue(circ.c()[0] > 0f, "C reads X one step later");
    }

    @Test
    @DisplayName("Feedback is omitted by default (paper's simulations); on, it adds Σ f1(C) M to layer 6")
    void feedbackOption() {
        var p = ListParseParams.published();
        // the default circuit has the feedback off, read from the circuit
        assertFalse(Impl.build(ListParseDescription.prefixes(2, p)).topDown());
        // The chunk over both items (chunk 1 of the Figure 13 field), alone and self-excluded: no inhibition
        // term, so the step of 1 stays inside the kit's Euler bound (|rate dt| <= 1.5).
        int[][] chunk = {{0, 1}};
        var on = Impl.build(ListParseDescription.of(2, chunk, p.withTopDown(true).withSelfInhibition(false)));
        var offTwin = Impl.build(ListParseDescription.of(2, chunk, p.withSelfInhibition(false)));
        // chunk active (f1 = 1) with M = .001 on both items: feedback adds .001 to each Y_i, so after
        // one step of 1 with Y = 0, X = 0, no input: Y_i = (1-0)(0 + 0 + .001) = .001 (on) vs 0 (off)
        var c = new float[] {0.5f};
        on.load(new float[2], new float[2], c);
        offTwin.load(new float[2], new float[2], c);
        on.step(new float[2], 1f);
        offTwin.step(new float[2], 1f);
        assertEquals(0.001f, on.y()[0], 1e-7f);
        assertEquals(0.001f, on.y()[1], 1e-7f);
        assertEquals(0f, offTwin.y()[0], 0f);
        assertTrue(on.topDown());
        assertFalse(offTwin.topDown());

        // an inactive chunk contributes f1(0) M = 0 to the sum: two chunks (the Figure 13 field over 2 items),
        // chunk 0 at 0 and chunk 1 at .5, M = .001 everywhere, so Y_i = dt * .001, from chunk 1 alone (a
        // contribution from chunk 0 would double it). dt = .5: the chunks inhibit each other, and the kit's
        // Euler bound (|rate dt| <= 1.5) refuses a step of 1.
        float dt = 0.5f;
        var two = Impl.build(ListParseDescription.prefixes(2, p.withTopDown(true)));
        two.load(new float[2], new float[2], new float[] {0f, 0.5f});
        two.step(new float[2], dt);
        assertEquals(dt * 0.001f, two.y()[0], 1e-8f);
        assertEquals(dt * 0.001f, two.y()[1], 1e-8f);
    }

    /** The legacy circuit took a working memory and a field that had to agree; the kit has one description. */
    @Test
    @DisplayName("The description refuses weights W of a size other than items x chunks")
    void descriptionRefusesMismatchedCapacity() {
        var p = ListParseParams.published();
        assertThrows(IllegalArgumentException.class,
                     () -> new ListParseDescription(3, new int[][] {{0}, {0, 1}}, new float[3], new float[6], p));
    }
}
