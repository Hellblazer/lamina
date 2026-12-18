// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import com.hellblazer.lamina.cortical.kernel.Signal;
import org.junit.jupiter.api.Test;

import static com.hellblazer.lamina.cortical.pathway.InstarLawTest.F2_G08;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * K60 (RDR-099 Phase 1 Step 1): the outstar law, G08 eq 8 (Grossberg &amp; Pearson 2008, p. 098), through the
 * production {@link OutstarLaw}.
 *
 * <pre>
 *   eq 8   dM_ji/dt = a2 f2(C_j) [Y_i - M_ji],  a2 = 1 (RDR-099 OR-5, as the legacy class),  M(0) = .001
 *          f2(C) = C^3 / (1e-5^3 + C^3)  (eq 7; rectified)
 * </pre>
 *
 * With the gate and Y held, one explicit Euler step is {@code M' - Y = (M - Y)(1 - dt a2 f2)}, so n steps leave
 * {@code (M0 - Y)(1 - dt a2 f2)^n} and M converges to Y. M is a dense [chunk][item] array; the law reads the chunk
 * activities from the upper slab and Y from the lower slab.
 */
class OutstarLawTest {

    static OutstarLaw law(float a2, int rows, int cols, float[] m, float[] lo, Precision mode) {
        return new OutstarLaw(a2, F2_G08, 0, 0, rows, cols, m, lo, mode);
    }

    /**
     * G08 eq 8, p. 098, gate and Y pinned (a2 = 1): chunk 0 has C = .5 (f2 = 1), chunk 1 has C = 1e-8 (f2 = 1e-9, the
     * gate shut). M of chunk 0 converges to Y within 1e-6, after n steps its distance is (M0 - Y)(1 - dt)^n; M of
     * chunk 1 stays at its start within 1e-6.
     */
    @Test
    void g08Eq8ConvergesToYWhileTheGateIsOpenAndStaysWhileItIsShut() {
        float[] y = {.7f, .2f, .4f};
        float[] c = {.5f, 1e-8f};
        float[] m = {.001f, .001f, .001f, .001f, .001f, .001f};
        float dt = .01f;
        var law = law(1f, 2, 3, m, new float[6], Precision.COMPENSATED);
        for (int n = 1; n <= 3000; n++) {
            law.update(y, c, dt);
            if (n == 100) {
                for (int i = 0; i < 3; i++) {
                    double expected = (.001 - y[i]) * Math.pow(1 - dt, n);
                    assertEquals(expected, law.exact(i) - y[i], Math.abs(expected) * 1e-3, "item " + i);
                }
            }
        }
        for (int i = 0; i < 3; i++) {
            assertEquals(y[i], law.exact(i), 1e-6, "open gate tracks Y_" + i);
            assertEquals(.001, law.exact(3 + i), 1e-6, "shut gate leaves M_1" + i);
        }
    }

    /**
     * G08 eq 8, p. 098, one step, a2 = .8, dt = .5, Y = (.3, .05, .2), two chunks over three items.
     *
     * <pre>
     *   chunk 0, C = .5, f2 = 1:          M (.1 .05 .4)   a2 dt f2 = .4   M' = (.18 .05 .32)
     *   chunk 1, C = 2e-6, f2 = .0079365:  M (.6 .2 .9)    a2 dt f2 = .0031746   M' = M + .0031746 (Y - M)
     *                                      = (.6 - .00095238, .2 - .00047619, .9 - .00222222)
     * </pre>
     */
    @Test
    void g08Eq8OneStepEqualsTheHandComputationOfEveryTerm() {
        float[] y = {.3f, .05f, .2f};
        float[] c = {.5f, 2e-6f};
        float[] m = {.1f, .05f, .4f, .6f, .2f, .9f};
        float[] m0 = m.clone();
        var law = law(.8f, 2, 3, m, new float[6], Precision.COMPENSATED);
        law.update(y, c, .5f);
        double f2 = 8e-18 / (1e-15 + 8e-18); // C = 2e-6: C^3 = 8e-18
        double[] dm = {.4 * (y[0] - m0[0]), .4 * (y[1] - m0[1]), .4 * (y[2] - m0[2]),
                       .4 * f2 * (y[0] - m0[3]), .4 * f2 * (y[1] - m0[4]), .4 * f2 * (y[2] - m0[5])};
        double[] literal = {.18, .05, .32, .6 - .00095238, .2 - .00047619, .9 - .00222222};
        for (int p = 0; p < 6; p++) {
            assertEquals(m0[p] + dm[p], law.exact(p), Math.abs(dm[p]) * 1e-6 + 1e-12, "entry " + p);
            assertEquals(literal[p], law.exact(p), 5e-8, "entry " + p + " against the decimal hand value (the float of the decimal start is up to 3e-8 off)");
        }
    }

    /** The outstar in the compensated pair: a sub-half-ulp increment accumulates in hi - lo and not in plain FP32. */
    @Test
    void aSubHalfUlpIncrementAccumulatesOnlyInTheCompensatedMode() {
        float dt = 1f / 256, a2 = .001f, y0 = .30025f, m0 = .3f;
        int steps = 10_000;
        float[] y = {y0};
        float[] c = {.5f};
        float[] mc = {m0}, mp = {m0};
        float[] loc = {0f}, lop = {0f};
        var comp = law(a2, 1, 1, mc, loc, Precision.COMPENSATED);
        var plain = law(a2, 1, 1, mp, lop, Precision.PLAIN_FP32);
        double inc = (double) dt * a2 * (y0 - m0);
        assertTrue(inc < Math.ulp(m0) / 20, "precondition: increment " + inc + " far below half an ulp");
        for (int n = 0; n < steps; n++) {
            comp.update(y, c, dt);
            plain.update(y, c, dt);
        }
        double k = (double) dt * a2;
        double reference = y0 - (y0 - (double) m0) * Math.pow(1 - k, steps); // M' = M + k (Y - M)
        assertEquals(reference, comp.exact(0), 1e-9, "hi - lo against the double closed form");
        assertTrue(reference - m0 > 9e-6, "the setup moves the weight: " + (reference - m0));
        assertEquals(Float.floatToRawIntBits(m0), Float.floatToRawIntBits(mp[0]), "plain FP32 drops every increment");
        assertEquals((double) m0, plain.exact(0), 0.0);
    }

    /**
     * The item-major layout a circuit's top-down sum reads (a {@code SparseRows} by target item, taps over chunks): entry
     * {@code i * rows + j} is M_ji. The same step as the chunk-major test above gives the same values, laid out
     * transposed; the lo accessor reads the compensation of the same entry.
     */
    @Test
    void anItemMajorArrayHoldsTheSameEntriesTransposed() {
        float[] y = {.3f, .05f, .2f};
        float[] c = {.5f, 2e-6f};
        float[] chunkMajor = {.1f, .05f, .4f, .6f, .2f, .9f}; // [chunk][item]
        float[] itemMajor = {.1f, .6f, .05f, .2f, .4f, .9f}; // [item][chunk]
        var a = law(.8f, 2, 3, chunkMajor, new float[6], Precision.COMPENSATED);
        var b = new OutstarLaw(.8f, F2_G08, 0, 0, 2, 3, itemMajor, new float[6], Precision.COMPENSATED, true);
        for (int n = 0; n < 50; n++) {
            a.update(y, c, .5f);
            b.update(y, c, .5f);
        }
        for (int j = 0; j < 2; j++) {
            for (int i = 0; i < 3; i++) {
                assertEquals(Float.floatToRawIntBits(chunkMajor[j * 3 + i]), Float.floatToRawIntBits(itemMajor[i * 2 + j]),
                             "M_" + j + i + " hi");
                assertEquals(a.exact(j * 3 + i), b.exact(i * 2 + j), 0.0, "M_" + j + i + " exact");
                assertEquals(a.lo(j * 3 + i), b.lo(i * 2 + j), 0f, "M_" + j + i + " lo");
            }
        }
        assertTrue(a.lo(3) != 0f || a.lo(4) != 0f || a.lo(5) != 0f, "the compensation is live in the run");
    }

    @Test
    void aLoArrayOfTheWrongLengthIsRefused() {
        assertThrows(IllegalArgumentException.class,
                     () -> law(1f, 2, 3, new float[6], new float[5], Precision.COMPENSATED));
        assertThrows(IllegalArgumentException.class,
                     () -> law(1f, 2, 3, new float[5], new float[5], Precision.COMPENSATED));
    }

    // ---------------------------------------------------------------- K61: the linear gate (RDR-104)

    /**
     * K61, G08 eq 8 with a threshold-linear gate {@code g = [c - gamma]+} (Signal n = 0), gate and Y held. Explicit
     * Euler gives {@code M_n - Y = (M_0 - Y)(1 - dt a2 g)^n} exactly; the test asserts it at three n to within n float
     * epsilons of the largest |Y|, for g = .5 and for g = .25 (the rate is proportional to g: no Hill saturation). A gate
     * computed as the Hill value {@code u / (h2 + u)} (h2 = .25) misses the closed form by far more than the tolerance.
     * A chunk below threshold leaves its row bit-unchanged, hi and lo.
     */
    @Test
    void k61LinearGateMatchesTheEulerClosedFormAndShutsBelowThreshold() {
        float gamma = .2f, a2 = 1f, dt = .01f, h2 = .25f;
        float[] y = {.7f, .2f, .4f};
        for (float cOpen : new float[] {.7f, .45f}) {
            float[] c = {cOpen, .1f}; // chunk 1 is below threshold
            float[] m = {.001f, .001f, .001f, .001f, .001f, .001f};
            float[] lo = new float[6];
            var law = new OutstarLaw(a2, Signal.thresholdLinear(gamma), 0, 0, 2,
                                     3, m, lo, Precision.COMPENSATED);
            float u = cOpen - gamma; // the gate the law computes, in float
            double k = (double) (dt * a2 * u);
            double kWrong = (double) dt * a2 * (u / (h2 + u));
            for (int n = 1; n <= 400; n++) {
                law.update(y, c, dt);
                if (n == 50 || n == 200 || n == 400) {
                    double tol = n * Math.ulp(1f) * .7;
                    for (int i = 0; i < 3; i++) {
                        double expected = y[i] + (.001f - y[i]) * Math.pow(1 - k, n);
                        double wrong = y[i] + (.001f - y[i]) * Math.pow(1 - kWrong, n);
                        assertEquals(expected, law.exact(i), tol, "g " + u + " n " + n + " item " + i);
                        assertTrue(Math.abs(wrong - law.exact(i)) > 10 * tol,
                                   "the Hill value u/(h2+u) must miss: g " + u + " n " + n + " item " + i);
                    }
                }
            }
            for (int i = 3; i < 6; i++) {
                assertEquals(Float.floatToRawIntBits(.001f), Float.floatToRawIntBits(m[i]), "shut row hi " + i);
                assertEquals(0, Float.floatToRawIntBits(lo[i]), "shut row lo " + i);
            }
        }
    }

    /**
     * K61: an n = 0 gate is the rectified value itself, and {@code h2} is not read at n = 0 ({@code Signal} admits
     * n = 0 with h2 > 0). One step from lo = 0 with u = .5 (not 1, where u and u/(h2+u) could be confused) equals the
     * hand value {@code M + (dt a2 u)(Y - M)} bit for bit, for the gate {@code Signal(gamma, 0, .25, true)}; the hand
     * value with the gate {@code u / (h2 + u)} differs.
     */
    @Test
    void k61AnNZeroGateIsTheRectifiedValueWhateverH2() {
        float gamma = .2f, a2 = .8f, dt = .5f, h2 = .25f;
        float[] y = {.3f, .05f, .2f};
        float[] c = {.7f};
        float[] m = {.1f, .05f, .4f};
        float[] m0 = m.clone();
        var law = new OutstarLaw(a2, new Signal(gamma, 0, h2, true), 0, 0, 1, 3,
                                 m, new float[3], Precision.COMPENSATED);
        law.update(y, c, dt);
        float u = c[0] - gamma;
        assertTrue(u != 1f, "precondition: u " + u);
        float scale = dt * a2 * u;
        float scaleWrong = dt * a2 * (u / (h2 + u));
        for (int i = 0; i < 3; i++) {
            float hand = m0[i] + scale * (y[i] - m0[i]);
            float wrong = m0[i] + scaleWrong * (y[i] - m0[i]);
            assertEquals(Float.floatToRawIntBits(hand), Float.floatToRawIntBits(m[i]), "entry " + i);
            if (y[i] != m0[i]) {
                assertTrue(wrong != m[i], "the Hill value must differ: entry " + i);
            }
        }
    }

    /**
     * K61 hazard: an unrectified n = 0 gate below threshold is negative, and the step moves M away from Y by the
     * factor {@code 1 - dt a2 g > 1}, as the printed law does. The javadoc of {@link OutstarLaw} states it.
     */
    @Test
    void k61ANegativeUnrectifiedGateMovesTheWeightAwayFromItsTarget() {
        float gamma = .2f, dt = .1f;
        float[] y = {.5f};
        float[] c = {.1f}; // u = -.1
        float[] m = {.3f};
        var law = new OutstarLaw(1f, new Signal(gamma, 0, 0f, false), 0, 0, 1, 1,
                                 m, new float[1], Precision.COMPENSATED);
        law.update(y, c, dt);
        double factor = 1 - (double) (dt * (c[0] - gamma));
        assertTrue(factor > 1, "precondition: factor " + factor);
        assertEquals((.3f - .5f) * factor, law.exact(0) - y[0], 1e-7);
    }

    /**
     * K61: the linear gate does not saturate. At u = 1.5 (c = 1.75, gamma = .25), dt = .25, a2 = 1, M = 0 and Y = 1,
     * one step gives exactly .375; a gate capped at 1 would give .25. The other K61 tests sample u at most .5, where
     * a cap at 1 is invisible (independent review, lamina/astra-reply-k61-rdr104-close-20261215).
     */
    @Test
    void k61TheLinearGateDoesNotSaturateAboveOne() {
        float[] m = {0f};
        var law = new OutstarLaw(1f, Signal.thresholdLinear(.25f), 0, 0, 1, 1, m, new float[1], Precision.COMPENSATED);
        law.update(new float[] {1f}, new float[] {1.75f}, .25f);
        assertEquals(Float.floatToRawIntBits(.375f), Float.floatToRawIntBits(m[0]), "M " + m[0]);
    }

    @Test
    void rateCheckRejectsBoundaryAtLaterRowWithoutChangingWeights() {
        float[] m = {.25f, .75f};
        float[] lo = {Math.ulp(.25f) / 4, Math.ulp(.75f) / 4};
        float[] originalLo = lo.clone();
        var law = new OutstarLaw(1f, Signal.thresholdLinear(0f), 0, 0, 2, 1, m, lo, Precision.COMPENSATED);

        var error = assertThrows(IllegalStateException.class,
                                 () -> law.update(new float[] {2f}, new float[] {.5f, 2f}, 1f));
        assertTrue(error.getMessage().contains("decay rate 2.0"));
        assertTrue(error.getMessage().contains("cell 1"));
        assertArrayEquals(new float[] {.25f, .75f}, m);
        assertArrayEquals(originalLo, lo);
    }

    @Test
    void rateCheckRejectsNonfiniteRateOnlyWithAnOpenGate() {
        float[] m = {.25f};
        var law = new OutstarLaw(1f, Signal.thresholdLinear(0f), 0, 0, 1, 1, m, new float[1], Precision.PLAIN_FP32);
        float[] y = {Float.POSITIVE_INFINITY};

        law.update(y, new float[] {0f}, 1f);
        assertEquals(.25f, m[0]);

        var error = assertThrows(IllegalStateException.class, () -> law.update(y, new float[] {1f}, 1f));
        assertTrue(error.getMessage().contains("rate Infinity"));
        assertEquals(.25f, m[0]);
    }

    @Test
    void rateCheckRejectsIncrementOverflowFromActualScale() {
        float[] m = {0f};
        float[] lo = {0f};
        var law = new OutstarLaw(0x1.0p127f, Signal.IDENTITY, 0, 0, 1, 1, m, lo, Precision.COMPENSATED);

        // a2*g=.5 and dt*lambda=1, but dt*a2 overflows before multiplication by g.
        var error = assertThrows(IllegalStateException.class,
                                 () -> law.update(new float[] {1f}, new float[] {0x1.0p-128f}, 2f));
        assertTrue(error.getMessage().contains("increment Infinity"));
        assertEquals(0f, m[0]);
        assertEquals(0f, lo[0]);
    }

    @Test
    void rateCheckRejectsWeightOverflowFromFiniteIncrement() {
        float[] m = {Float.MAX_VALUE};
        float[] lo = {0f};
        var law = new OutstarLaw(1f, Signal.IDENTITY, 0, 0, 1, 1, m, lo, Precision.COMPENSATED);

        var error = assertThrows(IllegalStateException.class,
                                 () -> law.update(new float[] {0f}, new float[] {-1f}, 1f));
        assertTrue(error.getMessage().contains("hi Infinity"));
        assertEquals(Float.MAX_VALUE, m[0]);
        assertEquals(0f, lo[0]);
    }
}
