// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import org.junit.jupiter.api.Test;

import static com.hellblazer.lamina.cortical.pathway.InstarLawTest.F2_G08;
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
}
