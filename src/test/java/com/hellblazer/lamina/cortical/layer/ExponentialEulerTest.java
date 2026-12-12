// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.layer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A linear population against its exact solution. With the inputs P and Q held constant the shunting form is linear in x:
 * {@code timeScale dx/dt = -(decay + e P + Q) x + (ceiling P - floor Q)}, so {@code dx/dt = -k (x - x*)} with
 * {@code k = (decay + e P + Q) / timeScale} and {@code x* = (ceiling P - floor Q) / (decay + e P + Q)}, and the exact solution
 * is {@code x(t) = x* + (x0 - x*) exp(-k t)} (the step an exponential integrator takes; Hochbruck and Ostermann 2010). The kit's
 * explicit Euler step is then the closed form {@code x_n = x* + (x0 - x*) (1 - h)^n}, {@code h = k dt}. Three invariants follow, each
 * an exact statement and not a fitted slope ({@link EulerOrderTest} fits the order on smooth driven problems):
 * <ol>
 *   <li>The production step computes that closed form: the FP32 run of N steps through {@link Layer23} and {@code Kernels.shuntRate}
 *   equals {@code x* + (x0 - x*) (1 - h)^N} to FP32 rounding. It reads every constant of the shunting form (decay, ceiling, floor,
 *   e, time scale) at once, and a misplaced one moves the value by far more than rounding.</li>
 *   <li>Its distance from the exact solution is first order with a known constant: {@code (1 - h)^N - exp(-k T)} is
 *   {@code -exp(-k T) k T h / 2} to leading order, so the ratio of the measured difference to that term is 1 + O(h): within 10% at
 *   h = .01, and the sign shows Euler decaying faster than the exact solution.</li>
 *   <li>One step of size h from x0 lands at {@code x* + (1 - h)(x0 - x*)}: between x0 and x* for h at most 1 (the step is a convex
 *   combination, so the activity stays in [-floor, ceiling]), past x* but closer for h in (1, 2) (oscillation), farther for h above
 *   2 (divergence). The stability bound {@code dt k <= 1} the ode-integration skill states is this one.</li>
 * </ol>
 *
 * <p>Why a defect breaks them: any term of the shunting rate that is dropped, misweighted or given the wrong sign changes k or x*,
 * so the closed form and the stability factor {@code 1 - h} move by the size of the term, orders above FP32 rounding.
 */
class ExponentialEulerTest {

    /** decay, ceiling, floor, time scale, e, P, Q, x0, horizon T, steps N (h = k T / N <= .02). */
    record Case(String name, float decay, float ceiling, float floor, float scale, float e, double p, double q, double x0, double horizon) {
        Shunt shunt() { return new Shunt(decay, ceiling, floor, scale, e); }

        double k() { return (decay + e * p + q) / scale; }

        double xStar() { return (ceiling * p - floor * q) / (decay + e * p + q); }

        /** Steps so that h = k dt is about .01. */
        int steps() { return (int) Math.ceil(k() * horizon / .01); }
    }

    static final Case[] CASES = {
        new Case("shunting, floor .5", 1f, 1f, .5f, 1f, 1f, .8, .6, .1, 1.0),
        new Case("additive, KG14 x", .7f, 1f, 0f, 1f, 0f, .3, .2, .05, 3.0),
        new Case("fast, scale .05", 1f, 1f, 0f, .05f, 1f, 2, .5, 0, .04),
        new Case("slow, scale 4, floor .25", .5f, 1f, .25f, 4f, 1f, .4, .3, .9, 12.0),
    };

    static double euler(Case c, int n) {
        double h = c.k() * c.horizon / n;
        return c.xStar() + (c.x0 - c.xStar()) * Math.pow(1 - h, n);
    }

    static double exact(Case c) {
        return c.xStar() + (c.x0 - c.xStar()) * Math.exp(-c.k() * c.horizon);
    }

    @Test
    void theProductionStepIsTheClosedFormOfExplicitEuler() {
        for (Case c : CASES) {
            int n = c.steps();
            double got = EulerOrderTest.runLayer(c.shunt(), t -> c.p, t -> c.q, c.x0, c.horizon, n);
            assertEquals(euler(c, n), got, 2e-5, c.name + ": N = " + n + ", h = " + c.k() * c.horizon / n);
            assertTrue(Math.abs(c.x0 - c.xStar()) > .1, c.name + ": the run starts away from its fixed point");
        }
    }

    @Test
    void eulerLeavesTheExactSolutionByTheFirstOrderTermAndFallsBelowIt() {
        for (Case c : CASES) {
            int n = c.steps();
            double h = c.k() * c.horizon / n, kt = c.k() * c.horizon;
            double leading = -(c.x0 - c.xStar()) * Math.exp(-kt) * kt * h / 2;
            double got = EulerOrderTest.runLayer(c.shunt(), t -> c.p, t -> c.q, c.x0, c.horizon, n) - exact(c);
            assertTrue(Math.abs(leading) > 5e-5, c.name + ": the leading term is above FP32 noise: " + leading);
            assertEquals(1.0, got / leading, .1, c.name + ": measured difference " + got + " against the leading term " + leading);
            // Euler's pull toward x* is stronger than the exponential's: it sits nearer the fixed point
            assertTrue(Math.abs(euler(c, n) - c.xStar()) < Math.abs(exact(c) - c.xStar()), c.name + ": Euler is nearer the fixed point than the exact solution");
        }
    }

    /**
     * The kit's guard ({@code RateCheck}, on in the test run) bounds the decay rate by {@code (decay + e P + 2 Q) / timeScale}, at
     * least k, and throws when dt times it reaches 2. So a step with h = k dt of 2 or more always throws, and the steps below it are
     * checked against the closed form: this test asserts both, and that each regime (h at most 1, between 1 and 2, past 2) was
     * reached by at least one step that ran or was refused.
     */
    @Test
    void oneStepFromX0LandsAtTheStabilityFactorOfTheStepSize() {
        double[] hs = {.25, .9, 1.0, 1.2, 1.5, 1.9, 2.5, 4.0};
        int convex = 0, oscillating = 0, refused = 0;
        for (Case c : CASES) {
            double bound = (c.decay + c.e * c.p + 2 * c.q) / c.scale;
            for (double h : hs) {
                double dt = h / c.k();
                if (dt * bound >= 2) {
                    assertTrue(h > 1, c.name + ": the guard does not refuse h = " + h + " at or below the convex bound");
                    assertThrows(IllegalStateException.class, () -> EulerOrderTest.runLayer(c.shunt(), t -> c.p, t -> c.q, c.x0, dt, 1),
                                 c.name + ": h = " + h + " is refused");
                    refused++;
                    continue;
                }
                assertTrue(h < 2, c.name + ": a step with h = " + h + " runs only below 2");
                double got = EulerOrderTest.runLayer(c.shunt(), t -> c.p, t -> c.q, c.x0, dt, 1);
                double d0 = c.x0 - c.xStar(), d1 = got - c.xStar();
                assertEquals((1 - h) * d0, d1, 2e-5, c.name + ": one step of h = " + h);
                if (h <= 1) {
                    assertTrue(d1 * d0 >= -1e-6 && Math.abs(d1) <= Math.abs(d0) + 1e-6, c.name + ": h = " + h + " stays on x0's side, nearer x*");
                    assertTrue(got >= -c.floor - 1e-6 && got <= c.ceiling + 1e-6, c.name + ": h = " + h + " stays in [-floor, ceiling]: " + got);
                    convex++;
                } else {
                    assertTrue(d1 * d0 < 0 && Math.abs(d1) < Math.abs(d0), c.name + ": h = " + h + " crosses x* and is nearer");
                    oscillating++;
                }
            }
        }
        assertTrue(convex >= 8 && oscillating >= 4 && refused >= 8, "regimes reached: convex " + convex + ", oscillating " + oscillating
                                                                     + ", refused " + refused);
    }
}
