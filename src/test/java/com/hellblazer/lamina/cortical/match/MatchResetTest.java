// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

import com.hellblazer.lamina.cortical.pathway.SparseRows;
import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-63u, the orienting subsystem against hand computations and the analytic solutions of its linear pieces. The field:
 * three items, two chunks, chunk 0 over items 0 to 2 with W = (.5, .3, .2), chunk 1 over items 0 and 1 with W = (.2, .8).
 */
class MatchResetTest {

    static final float DT = 1f / 256;
    static final float THETA = 0.2f;

    static SparseRows weights() {
        return new SparseRows(2, 3, new int[] {0, 3, 5}, new int[] {0, 1, 2, 0, 1}, new float[] {.5f, .3f, .2f, .2f, .8f});
    }

    static MatchParams params(float rho, float tauA, float kappa, float lambda, float iota) {
        return new MatchParams(rho, 1f, tauA, kappa, lambda, iota, THETA, 0.01f);
    }

    static double h(double c) { return c * c / (c * c + THETA * THETA); }

    // ---------------------------------------------------------------------------------------------------- match

    /** x = (.4, .4, .2), chunk 0 at c = 1: H = 1/1.04; X = min(x, H W + 1 - H) = (.4, .326923, .2), m = .926923. */
    @Test
    void matchIsTheHandComputation() {
        MatchReset r = new MatchReset(weights(), params(.9f, .03f, 100f, 0f, 64f));
        float[] x = {.4f, .4f, .2f}, c = {1f, .1f};
        double H = h(1), g = 1 - H;
        double m = Math.min(.4, H * .5 + g) + Math.min(.4, H * .3 + g) + Math.min(.2, H * .2 + g);
        assertEquals(.926923, m, 1e-6, "the hand value itself");
        assertEquals(m, r.matchOf(x, 0, 1f, c, 0), 1e-6);
        assertEquals(0, r.winner());
        assertEquals(H * .3, r.expectation(1), 1e-6);
    }

    /** A template is read as a pattern: scaled by 2 it matches the same, where the fuzzy AND of the raw weights would pass any pattern it dominates. */
    @Test
    void templateIsNormalized() {
        SparseRows big = new SparseRows(1, 3, new int[] {0, 3}, new int[] {0, 1, 2}, new float[] {1.0f, .6f, .4f});
        SparseRows one = new SparseRows(1, 3, new int[] {0, 3}, new int[] {0, 1, 2}, new float[] {.5f, .3f, .2f});
        float[] x = {.1f, .1f, .8f}, c = {1f};
        float a = new MatchReset(big, params(.9f, .03f, 100f, 0f, 64f)).matchOf(x, 0, 1f, c, 0);
        float b = new MatchReset(one, params(.9f, .03f, 100f, 0f, 64f)).matchOf(x, 0, 1f, c, 0);
        assertEquals(b, a, 1e-6);
        assertTrue(a < .7f, "the pattern is mostly item 2 and the template is not: " + a);
    }

    /** The match is the share of the item pattern the template covers: it does not depend on the scale of x. */
    @Test
    void matchDoesNotDependOnTheScaleOfTheItemPattern() {
        MatchReset r = new MatchReset(weights(), params(.9f, .03f, 100f, 0f, 64f));
        float[] c = {1f, .1f};
        float a = r.matchOf(new float[] {.4f, .4f, .2f}, 0, 1f, c, 0);
        float b = r.matchOf(new float[] {.04f, .04f, .02f}, 0, .1f, c, 0);
        assertEquals(a, b, 1e-6);
    }

    /** With no chunk active the matched pattern is the input (the 2/3 Rule with F2 off): m = 1, and no arousal is possible. */
    @Test
    void noActiveChunkMatchesPerfectly() {
        MatchReset r = new MatchReset(weights(), params(1f, .03f, 100f, 0f, 64f));
        float[] x = {.4f, .1f, .5f}, c = {0f, 0f};
        assertEquals(1f, r.matchOf(x, 0, 1f, c, 0), 1e-6);
        for (int i = 0; i < 100; i++) {
            r.step(x, 0, c, 0, DT);
        }
        assertEquals(0f, r.arousal(), 0f);
    }

    /** A template that is the pattern matches 1 at full gain; an item the chunk does not hold costs its share. */
    @Test
    void identicalTemplateMatchesAndMissingItemCostsItsShare() {
        MatchReset r = new MatchReset(weights(), params(.9f, .03f, 100f, 0f, 64f));
        float[] c = {50f, 0f}; // H = 1 - 1.6e-6
        assertEquals(1.0, r.matchOf(new float[] {.5f, .3f, .2f}, 0, 1f, c, 0), 1e-4);
        // chunk 1 (W = .2, .8 on items 0, 1) against x = (.5, .3, .2): min(.5,.2) + min(.3,.8) + min(.2,0) = .5
        assertEquals(.5, r.matchOf(new float[] {.5f, .3f, .2f}, 0, 1f, new float[] {0f, 50f}, 0), 1e-4);
    }

    // ---------------------------------------------------------------------------------------------------- the orienting node

    /** da/dt = (-a + psi s (rho - m)) / tau: the Euler recurrence in closed form, and the ODE's solution within Euler's error. */
    @Test
    void orientingNodeFollowsItsLinearEquation() {
        float tau = .25f, rho = .95f;
        MatchReset r = new MatchReset(weights(), params(rho, tau, 0f, 0f, 0f)); // kappa 0: the gates never charge, c is never touched
        float[] x = {.4f, .4f, .2f}, c = {1f, .1f};
        double m = .926923, total = 1.0, s = total / (total + .01), inf = s * (rho - m);
        double hstep = DT / tau;
        int n = 256; // one time unit
        for (int k = 1; k <= n; k++) {
            r.step(x, 0, c, 0, DT);
            assertEquals(inf * (1 - Math.pow(1 - hstep, k)), r.arousal(), 1e-6, "step " + k);
        }
        assertEquals(inf * (1 - Math.exp(-1 / tau)), r.arousal(), 0.01 * inf, "the ODE");
        assertEquals(1f, c[0], 0f);
    }

    /** Above vigilance the node stays at 0 exactly. */
    @Test
    void goodMatchLeavesTheNodeOff() {
        MatchReset r = new MatchReset(weights(), params(.9f, .03f, 100f, 0f, 64f));
        float[] x = {.5f, .3f, .2f}, c = {50f, 0f};
        for (int k = 0; k < 500; k++) {
            r.step(x, 0, c, 0, DT);
        }
        assertEquals(0f, r.arousal(), 0f);
        assertEquals(0f, r.gate(0), 0f);
        assertEquals(50f, c[0], 0f);
    }

    // ---------------------------------------------------------------------------------------------------- the reset gate

    /**
     * dR/dt = kappa a h(c) (1 - R) - lambda R at a fixed a: R(t) = (kappa a h / q)(1 - exp(-q t)), q = kappa a h + lambda. The node follows its
     * drive in one step (tau = dt), so after the first step a is the drive and the Euler recurrence has the closed form checked here.
     */
    @Test
    void gateChargesAsItsLinearEquationSays() {
        float kappa = 20f, lambda = .5f, rho = .95f;
        MatchReset r = new MatchReset(weights(), params(rho, DT, kappa, lambda, 0f)); // iota 0: c is untouched
        float[] x = {.4f, .4f, .2f}, c = {1f, .1f};
        double a = (1.0 / 1.01) * (rho - .926923), q = kappa * a * h(1) + lambda, rInf = kappa * a * h(1) / q;
        int n = 512;
        for (int k = 1; k <= n; k++) {
            r.step(x, 0, c, 0, DT);
        }
        assertEquals(a, r.arousal(), 1e-6);
        assertEquals(rInf * (1 - Math.pow(1 - DT * q, n - 1)), r.gate(0), 1e-5, "the Euler recurrence, a held from the first step");
        double t = (n - 1) * (double) DT;
        assertEquals(rInf * (1 - Math.exp(-q * t)), r.gate(0), 0.02 * rInf, "the ODE");
    }

    /** A weakly active chunk charges at its own, smaller rate: the gate follows h(c_J), not the winner's. */
    @Test
    void gateRateFollowsTheChunksOwnSignal() {
        MatchReset r = new MatchReset(weights(), params(.95f, DT, 20f, 0f, 0f));
        float[] x = {.4f, .4f, .2f}, c = {1f, .2f};
        for (int k = 0; k < 300; k++) {
            r.step(x, 0, c, 0, DT);
        }
        // d ln(1 - R) / dt = -kappa a h: the ratio of the two chunks' exponents is h(1) / h(.2) = .9615 / .5
        double e0 = -Math.log(1 - r.gate(0)), e1 = -Math.log(1 - r.gate(1));
        assertEquals(h(1) / h(.2), e0 / e1, 0.02 * h(1) / h(.2));
    }

    /** With lambda 0 a charged gate stays for the trial. */
    @Test
    void resetPersistsWithoutRelease() {
        MatchReset r = new MatchReset(weights(), params(.0f, .03f, 100f, 0f, 0f));
        r.setGate(0, .7f);
        float[] x = {.4f, .4f, .2f}, c = {1f, .1f};
        for (int k = 0; k < 1000; k++) {
            r.step(x, 0, c, 0, DT);
        }
        assertEquals(.7f, r.gate(0), 0f);
    }

    // ---------------------------------------------------------------------------------------------------- the inhibition

    /** dc/dt = -iota R c with R held: c(t) = c0 exp(-iota R t); the Euler recurrence (1 - dt iota R)^n exactly. */
    @Test
    void gatedChunkDecaysByItsGate() {
        float iota = 16f;
        MatchReset r = new MatchReset(weights(), params(0f, .03f, 0f, 0f, iota));
        r.setGate(0, .5f);
        float[] x = {.4f, .4f, .2f}, c = {.8f, .1f};
        int n = 128;
        for (int k = 0; k < n; k++) {
            r.step(x, 0, c, 0, DT);
        }
        assertEquals(.8 * Math.pow(1 - DT * iota * .5, n), c[0], 1e-5);
        assertEquals(.8 * Math.exp(-iota * .5 * n * DT), c[0], 0.01 * .8);
        assertEquals(.1f, c[1], 0f, "the open chunk is untouched");
    }

    /** Vigilance 0 is no search: c is bit for bit what it was, and nothing in the node or the gates moves. */
    @Test
    void zeroVigilanceChangesNothing() {
        MatchReset r = new MatchReset(weights(), MatchParams.kg14(0f));
        float[] x = {.4f, .1f, .5f}, c = {.9f, .3f};
        for (int k = 0; k < 2000; k++) {
            r.step(x, 0, c, 0, DT);
        }
        assertEquals(.9f, c[0], 0f);
        assertEquals(.3f, c[1], 0f);
        assertEquals(0f, r.arousal(), 0f);
        assertEquals(0, r.shut(0f));
    }

    // ---------------------------------------------------------------------------------------------------- the whole loop

    /**
     * A mismatched, active chunk is shut and stays shut: the node fires while the template fails, the gate charges, the chunk's activity
     * is driven to near zero, the template is withdrawn, the match returns to 1 and the node falls back to 0.
     */
    @Test
    void mismatchedChunkIsShutAndStaysShut() {
        MatchReset r = new MatchReset(weights(), MatchParams.kg14(.95f));
        float[] x = {.1f, .1f, .6f}, c = {1f, 0f}; // chunk 0 holds item 2 at .2 only: m is about .5 at full gain
        float peak = 0f;
        for (int k = 0; k < 2560; k++) { // ten time units; nothing re-excites the chunk here
            r.step(x, 0, c, 0, DT);
            peak = Math.max(peak, r.arousal());
        }
        assertTrue(peak > .1f, "the node fired: " + peak);
        assertTrue(r.gate(0) > .5f, "the gate is shut: " + r.gate(0));
        assertTrue(c[0] < 1e-3f, "the chunk is down: " + c[0]);
        assertEquals(0f, r.arousal(), 1e-3f, "the node is back at rest once the template is withdrawn");
        assertEquals(0f, r.gate(1), 0f, "the other chunk was never active");
    }

    // ---------------------------------------------------------------------------------------------------- the step

    @Test
    void stepAllocatesNothing() {
        MatchReset r = new MatchReset(weights(), MatchParams.kg14(.95f));
        float[] x = {.1f, .1f, .6f}, c = {1f, .1f};
        for (int k = 0; k < 20000; k++) { // warm up
            r.step(x, 0, c, 0, DT);
            c[0] = 1f;
        }
        var bean = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        long id = Thread.currentThread().threadId();
        long before = bean.getThreadAllocatedBytes(id);
        for (int k = 0; k < 20000; k++) {
            r.step(x, 0, c, 0, DT);
            c[0] = 1f;
        }
        assertTrue(bean.getThreadAllocatedBytes(id) - before < 4096, "allocated " + (bean.getThreadAllocatedBytes(id) - before));
    }

    @Test
    void parametersAreChecked() {
        assertThrows(IllegalArgumentException.class, () -> MatchParams.kg14(1.5f));
        assertThrows(IllegalArgumentException.class, () -> new MatchParams(.5f, 1f, 0f, 1f, 0f, 1f, .2f, .01f));
        assertThrows(IllegalArgumentException.class, () -> new MatchParams(.5f, 1f, .1f, 1f, 0f, 1f, 0f, .01f));
    }
}
