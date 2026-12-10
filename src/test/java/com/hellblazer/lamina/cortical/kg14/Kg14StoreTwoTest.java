// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * STORE 2 (Kazerounian &amp; Grossberg 2014 eqs 2 and 3, pp. 9-10) on {@link Kg14Circuit}: the behavioural
 * criteria A1-A4 that ran on the legacy gated item working memory until RDR-099 Phase 4 deleted it. The A0
 * comparison of eqs 2 and 3 against the double reference is {@code Kg14KitTest}'s.
 *
 * <p>Protocol (eq 1, p. 9): each item is a unit pulse of duration alpha = .75 followed by an interval beta = .75
 * with every input off. The circuit has one chunk over item 0; eqs 2 and 3 do not read the chunk field, so the
 * items' layers are the whole of what these tests look at. They run at the dyadic step 2^-8 the kit tests use
 * (the legacy tests ran at .005, which is not a power of two).
 *
 * <p>Legacy tests with no kit equivalent, dropped: the A0 parameter regimes (the kit's input coefficient .01, decay .7
 * and relaxation 5 are constants, {@link Kg14Params}); A4's bowed (gain .15) and recency (gain 1) gradients
 * (expressible only by changing the input coefficient); the {@code add()} slot claim, its overflow refusal and its
 * unclaimed-slot failure (the kit has no claims: the item count is the description's, and the one writer per slot
 * is {@code Kg14KitTest.gatePlacementAndOneWriterPerSlot}).
 */
class Kg14StoreTwoTest {

    private static final float DT = (float) Math.scalb(1.0, -8); // engineering: the step RDR-094 chose (Kg14KitTest.STEP)
    private static final int PULSE_STEPS = 192;                  // .75 / 2^-8 (eq 1 p. 009: alpha = beta = .75)

    private static Kg14Circuit circuit(int items) {
        return new Kg14Circuit(new Kg14Description(items, new int[][] {{0}}, new int[][] {{0}}, oneWeight(items),
                                                   Kg14Params.CHOSEN), 1);
    }

    private static float[] oneWeight(int items) {
        var w = new float[items];                                 // [item][chunk], one chunk
        w[0] = 1f;
        return w;
    }

    private static float[] x(Kg14Circuit c) {
        var out = new float[c.items()];
        for (int i = 0; i < out.length; i++) out[i] = c.x(i, 0);
        return out;
    }

    private static float[] y(Kg14Circuit c) {
        var out = new float[c.items()];
        for (int i = 0; i < out.length; i++) out[i] = c.y(i, 0);
        return out;
    }

    private static void pulse(Kg14Circuit c, int slot, int steps, float dt) {
        Arrays.fill(c.input(), 0f);
        c.input()[slot] = 1f;
        for (int s = 0; s < steps; s++) c.step(dt);
    }

    private static void silence(Kg14Circuit c, int steps, float dt) {
        Arrays.fill(c.input(), 0f);
        for (int s = 0; s < steps; s++) c.step(dt);
    }

    private static void store(Kg14Circuit c, int slot) {
        pulse(c, slot, PULSE_STEPS, DT);
        silence(c, PULSE_STEPS, DT);
    }

    private static float[] storeAll(Kg14Circuit c, int items) {
        for (int i = 0; i < items; i++) store(c, i);
        return x(c);
    }

    private static float sum(float[] v) { float s = 0; for (float f : v) s += f; return s; }

    @Test
    @DisplayName("A1: >50% retained over 2000+ idle steps, produced by gated dynamics (class has step())")
    void a1_retentionByGating() {
        assertTrue(OdeFidelityChecker.stepMethodCount(Kg14Circuit.class) >= 1, "a class with no step() cannot satisfy A1");
        var c = circuit(6);
        var stored = storeAll(c, 6);
        float before = sum(stored);
        assertTrue(before > 0.05f, "six items are stored: " + before);
        var yBefore = y(c);
        silence(c, 2500, DT);
        assertTrue(sum(x(c)) > 0.5f * before, "retained " + sum(x(c)) + " of " + before);
        // the gate drives dx/dt to exactly zero: activities are bit-identical, not merely close
        assertArrayEquals(stored, x(c), 0f, "I=0 freezes x exactly");
        // ... while the second layer genuinely integrated (it relaxed toward x)
        float gapBefore = 0, gapAfter = 0;
        for (int i = 0; i < 6; i++) {
            gapBefore += Math.abs(yBefore[i] - stored[i]);
            gapAfter += Math.abs(y(c)[i] - x(c)[i]);
        }
        assertTrue(gapAfter < gapBefore, "y relaxed toward x: " + gapBefore + " -> " + gapAfter);
    }

    /** x0/x1 drift (max-min over first) as items 3..6 arrive, at the given step. */
    private static float ratioDrift(float dt) {
        int pulse = Math.round(0.75f / dt);
        var c = circuit(6);
        float first = 0, min = 0, max = 0;
        for (int item = 0; item < 6; item++) {
            pulse(c, item, pulse, dt);
            silence(c, pulse, dt);
            if (item == 1) { first = c.x(0, 0) / c.x(1, 0); min = first; max = first; }
            if (item >= 2) {
                float r = c.x(0, 0) / c.x(1, 0);
                min = Math.min(min, r);
                max = Math.max(max, r);
            }
        }
        return (max - min) / first;
    }

    @Test
    @DisplayName("A2: |ratio drift| < 1% of x0/x1 as items 3..6 arrive (published pulse timing, dt = 2^-8)")
    void a2_ltmInvariance() {
        float drift = ratioDrift(DT);
        System.out.println("[A2] kit x0/x1 drift over items 3..6 at dt=2^-8 = " + (100 * drift) + "%");
        assertTrue(drift < 0.01f, "drift " + (100 * drift) + "% (RDR-084 bar: < 1%)");
        var c = circuit(6);
        store(c, 0);
        store(c, 1);
        float first = c.x(0, 0) / c.x(1, 0);
        assertTrue(first > 1f && Float.isFinite(first), "a ratio of distinct stored activities: " + first);
    }

    @Test
    @DisplayName("A2 (logged, not asserted): drift at other steps, for the record")
    void a2_driftAtOtherStepsIsLoggedNotAsserted() {
        for (float dt : new float[] {(float) Math.scalb(1.0, -6), DT, (float) Math.scalb(1.0, -11)}) {
            System.out.println("[A2] x0/x1 drift at dt=" + dt + " = " + (100 * ratioDrift(dt)) + "%");
        }
    }

    @Test
    @DisplayName("A3'': storing item N+1 changes stored activities; strictly reduces them in the normalizing regime")
    void a3_revisitedAndNormalizing() {
        int capacity = 30;
        var c = circuit(capacity);
        int reducedRuns = 0, grownRuns = 0;
        for (int k = 0; k < capacity; k++) {
            var prior = x(c);
            float total = sum(prior);
            store(c, k);
            if (k == 0) continue;
            boolean normalizing = total > 1f - 0.7f;             // Σx_k > 1 - decay (eq 2 p. 009)
            for (int i = 0; i < k; i++) {
                float delta = c.x(i, 0) - prior[i];
                assertTrue(Math.abs(delta) > 1e-6f, "item " + i + " must be revisited when item " + k + " arrives");
                if (normalizing) {
                    assertTrue(delta < 0f, "normalizing regime (total " + total + "): item " + i
                                           + " must be reduced by item " + k + ", delta=" + delta);
                }
            }
            if (normalizing) reducedRuns++; else grownRuns++;
        }
        assertTrue(reducedRuns >= 3, "normalizing regime exercised: " + reducedRuns);
        assertTrue(grownRuns >= 3, "growth regime exercised: " + grownRuns);
    }

    @Test
    @DisplayName("At the printed constants the gradient is pure primacy for every L in 2..12 (bow is at L=22, RF-084-29)")
    void publishedConstantsArePurePrimacyToTwelve() {
        for (int len = 2; len <= 12; len++) {
            var g = storeAll(circuit(len), len);
            for (int i = 0; i < len - 1; i++) assertTrue(g[i] > g[i + 1], "L=" + len + " x[" + i + "]");
        }
    }

    @Test
    @DisplayName("reset() clears the activities of both layers")
    void resetClearsEverything() {
        var c = circuit(4);
        storeAll(c, 3);
        assertTrue(sum(x(c)) > 0f && sum(y(c)) > 0f);
        c.reset();
        assertEquals(0f, sum(x(c)));
        assertEquals(0f, sum(y(c)));
    }

    @Test
    @DisplayName("Two instances driven through the same protocol hold bit-identical state")
    void identicalProtocolGivesBitIdenticalState() {
        assertArrayEquals(storeAll(circuit(6), 6), storeAll(circuit(6), 6), 0f);
    }
}
