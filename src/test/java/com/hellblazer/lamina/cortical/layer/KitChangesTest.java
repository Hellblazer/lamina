// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.layer;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.kernel.Signal;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Hill;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.Modulatory;
import com.hellblazer.lamina.cortical.pathway.OffSurround;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.TermSet;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-094 Phase 1 Step 1: kit changes K1 (per-cell Hill coefficient), K5 (population rate gate) and K51
 * (additive drive form, shared with RDR-095), each against the step it is specified to compute. The
 * equivalence of the unchanged path is the cARTWORD gate set, run unchanged; the tests here pin the new
 * paths and the bit-for-bit identity of each default (scalar coefficient, {@code RateGate.none}, e = 1).
 *
 * <p>Layout of the hand-built buffer table: a population of {@link #CELLS} cells at offset 0 of the state
 * slab, {@code [cell][batch]}; its transmitter gate (when present) at offset {@link #GATE}; the input
 * {@code [cell][batch]} at offset 0; the scratch holds a per-member total {@code [batch]} at offset 0.
 */
class KitChangesTest {

    private static final int CELLS = 3;
    private static final int BATCH = 2;
    private static final int N = CELLS * BATCH;
    private static final int GATE = N;
    private static final float DT = 0.01f;
    private static final Signal SIG = Signal.hill(0f, 2, 0.25f, true);

    private static float[][] table(long seed, float t0, float t1) {
        Random r = new Random(seed);
        float[][] t = new float[Source.TABLE_SIZE][];
        t[Source.CUR] = new float[2 * N];
        for (int k = 0; k < 2 * N; k++) {
            t[Source.CUR][k] = 0.05f + 0.9f * r.nextFloat();
        }
        t[Source.INPUT] = new float[N];
        for (int k = 0; k < N; k++) {
            t[Source.INPUT][k] = r.nextFloat();
        }
        t[Source.SCRATCH] = new float[] {t0, t1};
        t[Source.OTHER_CUR] = new float[1];
        t[Source.OTHER_SCRATCH] = new float[1];
        return t;
    }

    private static float[] step(Layer layer, float[][] table) {
        float[] next = table[Source.CUR].clone();
        layer.step(table, next, BATCH, DT);
        return next;
    }

    private static void assertBits(float expected, float actual, String what) {
        assertEquals(Float.floatToRawIntBits(expected), Float.floatToRawIntBits(actual),
                     what + ": expected " + expected + " got " + actual);
    }

    // ---------------------------------------------------------------- K51

    @Test
    void k51ShuntAtEOneIsTodaysShuntingFormBitForBit() {
        Random r = new Random(51);
        for (int n = 0; n < 100_000; n++) {
            float x = 4f * r.nextFloat() - 2f, a = 10f * r.nextFloat(), bc = 2f * r.nextFloat();
            float c = 2f * r.nextFloat(), p = 50f * r.nextFloat(), q = 50f * r.nextFloat();
            float today = -a * x + (bc - x) * p - (x + c) * q;
            assertBits(today, Kernels.shuntRate(x, a, bc, c, 1f, p, q), "e = 1");
            assertBits(today, Kernels.shuntRate(x, a, bc, c, p, q), "six-argument form");
        }
    }

    @Test
    void k51ShuntAtEZeroDropsTheMinusXPTerm() {
        Random r = new Random(510);
        for (int n = 0; n < 100_000; n++) {
            float x = 4f * r.nextFloat() - 2f, a = 10f * r.nextFloat(), bc = 2f * r.nextFloat();
            float c = 2f * r.nextFloat(), p = 50f * r.nextFloat(), q = 50f * r.nextFloat();
            assertBits(-a * x + bc * p - (x + c) * q, Kernels.shuntRate(x, a, bc, c, 0f, p, q), "e = 0");
        }
    }

    @Test
    void k51ShuntTakesOnlyZeroOrOneAndDefaultsToOne() {
        assertEquals(1f, new Shunt(0.1f, 1f, 0f, 1f).e(), 0f);
        assertEquals(0f, new Shunt(0.1f, 1f, 0f, 1f, 0f).e(), 0f);
        assertThrows(IllegalArgumentException.class, () -> new Shunt(0.1f, 1f, 0f, 1f, 0.5f));
        assertThrows(IllegalArgumentException.class, () -> new Shunt(0.1f, 1f, 0f, 1f, -1f));
        assertThrows(IllegalArgumentException.class, () -> new Shunt(0.1f, 1f, 0f, 1f, Float.NaN));
    }

    @Test
    void k51EveryRoleKernelStepsTheAdditiveFormAtEZero() {
        float a = 0.7f, bc = 1f, c = 0.2f, scale = 2f;
        Shunt additive = new Shunt(a, bc, c, scale, 0f);
        Term[] drive = {new Linear(0.5f, Source.input(0))};
        Layer[] layers = {
            new Layer4(0, CELLS, additive, drive, new OffSurround(1f, Source.scratch(0), new Term[0]), new Habituated[0]),
            new Layer6(0, CELLS, additive, drive, new Modulatory[0], new OffSurround[0], new Habituated[0]),
            new Layer23(0, CELLS, additive, drive, new Term[0], new Habituated[0])};
        float[] qOf = {Float.NaN, 0f, 0f}; // Layer4's q is the scratch total, per member
        for (int l = 0; l < layers.length; l++) {
            float[][] t = table(7, 0.3f, 0.6f);
            float[] next = step(layers[l], t);
            for (int i = 0; i < CELLS; i++) {
                for (int b = 0; b < BATCH; b++) {
                    int k = i * BATCH + b;
                    float x = t[Source.CUR][k], p = t[Source.INPUT][k] * 0.5f;
                    float q = l == 0 ? t[Source.SCRATCH][b] : qOf[l];
                    float rate = (-a * x + bc * p - (x + c) * q) / scale;
                    assertBits(x + DT * rate, next[k], layers[l].getClass().getSimpleName() + " cell " + i + " member " + b);
                }
            }
        }
    }

    // ---------------------------------------------------------------- K1

    @Test
    void k1ScalarHillIsAUniformCoefficientBitForBit() {
        Term scalar = new Hill(0.37f, Source.cur(0), SIG);
        Term perCell = new Hill(new float[] {0.37f, 0.37f, 0.37f}, Source.cur(0), SIG);
        Shunt s = new Shunt(0.1f, 1f, 1f, 1f);
        float[][] t = table(11, 0f, 0f);
        float[] a = step(new Layer23(0, CELLS, s, new Term[] {scalar}, new Term[0], new Habituated[0]), t);
        float[] b = step(new Layer23(0, CELLS, s, new Term[] {perCell}, new Term[0], new Habituated[0]), t);
        for (int k = 0; k < N; k++) {
            assertBits(a[k], b[k], "eval, slot " + k);
        }
        float[] fa = new float[N], fb = new float[N];
        new TermSet(scalar).fill(t, fa, CELLS, BATCH);
        new TermSet(perCell).fill(t, fb, CELLS, BATCH);
        for (int k = 0; k < N; k++) {
            assertBits(fa[k], fb[k], "fill, slot " + k);
        }
    }

    @Test
    void k1ScalarHillValueIsTheSignalTimesTheCoefficient() {
        float[][] t = table(12, 0f, 0f);
        float[] out = new float[N];
        new TermSet(new Hill(0.37f, Source.cur(0), SIG)).fill(t, out, CELLS, BATCH);
        for (int k = 0; k < N; k++) {
            float u = Kernels.rectified(t[Source.CUR][k], SIG.gamma(), SIG.lowerBound());
            assertBits(Kernels.hill(u, SIG.n(), SIG.h2()) * 0.37f, out[k], "slot " + k);
        }
    }

    @Test
    void k1APerCellCoefficientScalesOnlyItsOwnCell() {
        float[] coef = {0.2f, 5f, 0.7f};
        TermSet set = new TermSet(new Hill(coef, Source.cur(0), SIG));
        float[][] t = table(13, 0f, 0f);
        float[] filled = new float[N];
        set.fill(t, filled, CELLS, BATCH);
        for (int i = 0; i < CELLS; i++) {
            for (int b = 0; b < BATCH; b++) {
                int k = i * BATCH + b;
                float u = Kernels.rectified(t[Source.CUR][k], SIG.gamma(), SIG.lowerBound());
                float expected = Kernels.hill(u, SIG.n(), SIG.h2()) * coef[i];
                assertBits(expected, set.eval(t, k, i, b), "eval cell " + i + " member " + b);
                assertBits(expected, filled[k], "fill cell " + i + " member " + b);
            }
        }
        // changing cell 1's coefficient changes cell 1's step and no other
        Shunt s = new Shunt(0.1f, 1f, 1f, 1f);
        float[] base = step(new Layer23(0, CELLS, s, new Term[] {new Hill(new float[] {1f, 1f, 1f}, Source.cur(0), SIG)},
                                        new Term[0], new Habituated[0]), t);
        float[] one = step(new Layer23(0, CELLS, s, new Term[] {new Hill(new float[] {1f, 3f, 1f}, Source.cur(0), SIG)},
                                       new Term[0], new Habituated[0]), t);
        for (int i = 0; i < CELLS; i++) {
            for (int b = 0; b < BATCH; b++) {
                int k = i * BATCH + b;
                if (i == 1) {
                    assertNotEquals(base[k], one[k], "cell 1 member " + b);
                } else {
                    assertBits(base[k], one[k], "cell " + i + " member " + b);
                }
            }
        }
    }

    @Test
    void k1HillCopiesItsCoefficientsAndRefusesAnEmptyArray() {
        float[] coef = {1f, 2f};
        Hill h = new Hill(coef, Source.cur(0), SIG);
        coef[0] = 9f;
        assertEquals(1f, h.cellCoef()[0], 0f);
        assertThrows(IllegalArgumentException.class, () -> new Hill(new float[0], Source.cur(0), SIG));
    }

    // ---------------------------------------------------------------- K5

    private static Layer layer23(RateGate g) {
        return new Layer23(0, CELLS, new Shunt(0.3f, 1f, 0.5f, 2f), new Term[] {new Linear(2f, Source.input(0))},
                           new Term[] {new Linear(0.8f, Source.cur(0))},
                           new Habituated[] {new Habituated(0.01f, 0.1f, 3f, GATE, Source.cur(0), Signal.thresholdLinear(0f))},
                           g);
    }

    private static float ungatedRate(float[][] t, int k) {
        float x = t[Source.CUR][k];
        return Kernels.shuntRate(x, 0.3f, 1f, 0.5f, t[Source.INPUT][k] * 2f, x * 0.8f) / 2f;
    }

    @Test
    void k5NoneIsTodaysStepBitForBit() {
        float[][] t = table(21, 0.3f, 0.6f);
        float[] next = step(layer23(RateGate.none(Source.cur(0))), t);
        for (int k = 0; k < N; k++) {
            assertBits(t[Source.CUR][k] + DT * ungatedRate(t, k), next[k], "slot " + k);
        }
        assertEquals(1f, RateGate.none(Source.cur(0)).bias(), 0f);
        assertEquals(0f, RateGate.none(Source.cur(0)).slope(), 0f);
    }

    @Test
    void k5AGatedPopulationStepsByTheFactorOfItsMember() {
        float bias = 0.25f, slope = 1.5f;
        float[][] t = table(22, 0.3f, 0.6f);
        float[] next = step(layer23(new RateGate(Source.scratch(0), bias, slope)), t);
        for (int i = 0; i < CELLS; i++) {
            for (int b = 0; b < BATCH; b++) {
                int k = i * BATCH + b;
                float g = bias + slope * t[Source.SCRATCH][b];
                assertBits(t[Source.CUR][k] + DT * (g * ungatedRate(t, k)), next[k], "cell " + i + " member " + b);
            }
        }
    }

    @Test
    void k5AGateOfZeroFreezesThePopulationButNotItsTransmitter() {
        // bias 1, slope -1 on a total of 1 for member 0 (frozen) and 0 for member 1 (ungated): STORE 2's y gate
        float[][] t = table(23, 1f, 0f);
        float[] gated = step(layer23(new RateGate(Source.scratch(0), 1f, -1f)), t);
        float[] none = step(layer23(RateGate.none(Source.cur(0))), t);
        for (int i = 0; i < CELLS; i++) {
            int frozen = i * BATCH, open = i * BATCH + 1;
            assertBits(t[Source.CUR][frozen], gated[frozen], "member 0 frozen, cell " + i);
            assertBits(none[open], gated[open], "member 1 ungated, cell " + i);
            assertBits(none[GATE + frozen], gated[GATE + frozen], "transmitter not gated, cell " + i);
            assertNotEquals(t[Source.CUR][GATE + frozen], gated[GATE + frozen], "transmitter moves, cell " + i);
        }
    }

    @Test
    void k5Layer4AndLayer6CarryTheGate() {
        float[][] t = table(24, 1f, 0.5f);
        Shunt s = new Shunt(0.7f, 1f, 0f, 1f, 0f);
        Term[] drive = {new Linear(0.01f, Source.input(0))};
        RateGate g = new RateGate(Source.scratch(0), 0f, 1f); // STORE 2's x gate: factor = the total
        float[] x4 = step(new Layer4(0, CELLS, s, drive, new OffSurround(1f, Source.scratch(0), new Term[0]),
                                     new Habituated[0], g), t);
        float[] x6 = step(new Layer6(0, CELLS, s, drive, new Modulatory[0], new OffSurround[0], new Habituated[0], g), t);
        for (int i = 0; i < CELLS; i++) {
            for (int b = 0; b < BATCH; b++) {
                int k = i * BATCH + b;
                float x = t[Source.CUR][k], p = t[Source.INPUT][k] * 0.01f, factor = t[Source.SCRATCH][b];
                float r4 = Kernels.shuntRate(x, 0.7f, 1f, 0f, 0f, p, t[Source.SCRATCH][b]) / 1f;
                float r6 = Kernels.shuntRate(x, 0.7f, 1f, 0f, 0f, p, 0f) / 1f;
                assertBits(x + DT * (factor * r4), x4[k], "Layer4 cell " + i + " member " + b);
                assertBits(x + DT * (factor * r6), x6[k], "Layer6 cell " + i + " member " + b);
            }
        }
    }

    // ---------------------------------------------------------------- RateCheck under K5

    @Test
    void rateCheckBoundsTheRateTheStepApplies() {
        assertTrue(RateCheck.ON, "-Dlamina.cortical.rateCheck=true (pom surefire)");
        // a drive of 300 on x = 0 with ceiling 1: rate 300, |rate * dt| = 3 > 1.5 at every cell ungated
        float[][] t = table(31, 0f, 1f);
        java.util.Arrays.fill(t[Source.INPUT], 1f);
        java.util.Arrays.fill(t[Source.CUR], 0, N, 0f);
        Layer hot = new Layer23(0, CELLS, new Shunt(0f, 1f, 0f, 1f), new Term[] {new Linear(300f, Source.input(0))},
                                new Term[0], new Habituated[0], new RateGate(Source.scratch(0), 0f, 0f));
        assertDoesNotThrow(() -> step(hot, t), "a gate of 0 never throws");
        Layer open = new Layer23(0, CELLS, new Shunt(0f, 1f, 0f, 1f), new Term[] {new Linear(300f, Source.input(0))},
                                 new Term[0], new Habituated[0], RateGate.none(Source.cur(0)));
        assertThrows(IllegalStateException.class, () -> step(open, t), "the same step ungated throws");
        // a rate that passes ungated (100 * .01 = 1) throws once the factor (member 1: total 1, slope 2) lifts it to 2
        Layer lifted = new Layer23(0, CELLS, new Shunt(0f, 1f, 0f, 1f), new Term[] {new Linear(100f, Source.input(0))},
                                   new Term[0], new Habituated[0], new RateGate(Source.scratch(0), 0f, 2f));
        Layer plain = new Layer23(0, CELLS, new Shunt(0f, 1f, 0f, 1f), new Term[] {new Linear(100f, Source.input(0))},
                                  new Term[0], new Habituated[0], RateGate.none(Source.cur(0)));
        assertDoesNotThrow(() -> step(plain, t));
        var e = assertThrows(IllegalStateException.class, () -> step(lifted, t));
        assertTrue(e.getMessage().contains("member 1"), e.getMessage());
    }
}
