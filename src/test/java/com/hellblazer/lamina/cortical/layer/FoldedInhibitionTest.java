// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.layer;

import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Rectified;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.SumPass;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;
import org.junit.jupiter.api.Test;

import static com.hellblazer.lamina.cortical.pathway.Source.input;
import static com.hellblazer.lamina.cortical.pathway.Source.scratch;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-105: additive inhibition on a shunted cell, built on the unchanged kit by folding. The kit's rate is
 * {@code -decay x + (ceiling - e x) P - (x + floor) Q}, with P the sum of the drive terms and Q the sum of the inhibitory
 * terms.
 *
 * <p>Rule F1 (e = 1, ceiling B, floor C, B + C > 0, T not reading the cell's own value): a printed {@code -k T} is a drive
 * {@code -k/(B+C) T} plus an inhibition {@code +k/(B+C) T}, because {@code (B - x)(-k T) - (x + C)(k T)} is
 * {@code -k (B + C) T}. Rule F2: a pool with gain k and floor C_k in a population with floor C is
 * {@code -k (x + C) Q - k (C_k - C) Q}, and the remainder goes through F1. Rule F3 (d > 0): {@code -(d x + C) Q} is
 * {@code -(x + C/d)(d Q)}, so every inhibitory coefficient is scaled by d and the floor becomes C/d.
 *
 * <p>Each test compares the built population with the printed equation's analytical equilibrium. The controls build a
 * population without part of a fold (one side of the A16 pair, or the whole F2 remainder of A10) and must miss that
 * equilibrium, so the fold, not the setup, is what the tests check.
 */
class FoldedInhibitionTest {

    /** Rapid-change, two-cell motion circuit of 1.12.382, eq A16: dn_i/dt = -n_i + (1 - n_i) M_i - 5 [n_j]+, j the other direction. */
    static final float A16_GAIN = 5f;
    static final float M1 = 1f, M2 = .2f;
    /** n_1 = M_1 / (1 + M_1) with [n_2]+ = 0; n_2 = (M_2 - 5 n_1) / (1 + M_2). */
    static final double A16_N1 = M1 / (1.0 + M1);
    static final double A16_N2 = (M2 - A16_GAIN * A16_N1) / (1.0 + M2);
    static final double A16_TOLERANCE = 2e-5; // FP32 stall near |n_2| ~ 2 is about 8.3e-6 (RDR-105 research 9)

    /** 1.12.382 eq A10: (1/20) dh/dt = -h + (1 - h) P - 10 (h + .1) K - 50 h R, at fixed P, K, R. */
    static final float P = .7f, K = .3f, R = .05f;
    static final double A10_H = (.7 - 10 * .1 * .3) / (1 + .7 + 10 * .3 + 50 * .05); // 0.4 / 7.2, in exact decimals
    static final double TIGHT = 1e-6;

    /** The Rule F3 cell -x + (1 - x) P - (2 x + .5) Q at P = .6, Q = .4: x = (P - .5 Q) / (1 + P + 2 Q) = 0.4 / 2.4. */
    static final float F3_P = .6f, F3_Q = .4f, F3_D = 2f, F3_C = .5f;
    static final double F3_X = (.6 - .5 * .4) / (1 + .6 + 2 * .4); // 0.4 / 2.4, in exact decimals

    // ---- A16, Rule F1 on a stepped Layer23 ----

    /** INPUT: M at 0..1; SCRATCH: S at 0..1, S_i = [n_j]+; CUR: n at 0..1. */
    static float[][] a16Table() {
        float[][] t = new float[Source.TABLE_SIZE][];
        t[Source.INPUT] = new float[] {M1, M2};
        t[Source.SCRATCH] = new float[2];
        t[Source.CUR] = new float[2];
        return t;
    }

    /** S_i = sum_j W_ji [n_j]+ with W the swap: each cell reads the other direction. */
    static SumPass otherDirection() {
        return new SumPass(new WeightedSum(new Rectified(1f, Source.cur(0), 0f), new float[] {0f, 1f, 1f, 0f}, 2, 2, 0), 1);
    }

    /** Steps the layer from rest, recomputing S from the current state before every step. */
    static float[] stepA16(Term[] drives, Term[] inhibition, float dt, int steps) {
        float[][] t = a16Table();
        var layer = new Layer23(0, 2, new Shunt(1f, 1f, 0f, 1f), drives, inhibition, new Habituated[0],
                                RateGate.none(Source.cur(0)));
        var pass = otherDirection();
        float[] tmp = new float[pass.tmpSize()];
        float[] next = new float[2];
        for (int s = 0; s < steps; s++) {
            pass.run(t, tmp);
            layer.step(t, next, 1, dt);
            System.arraycopy(next, 0, t[Source.CUR], 0, 2);
        }
        return t[Source.CUR].clone();
    }

    @Test
    void a16FoldedByF1MatchesItsEquilibrium() {
        assertTrue(RateCheck.ON, "RateCheck must be on (-Dlamina.cortical.rateCheck=true, set by surefire)");
        // B + C = 1: -5 S folds to drive -5 S and inhibition +5 S on the same S
        float[] n = stepA16(new Term[] {new Linear(1f, input(0)), new Linear(-A16_GAIN, scratch(0))},
                            new Term[] {new Linear(A16_GAIN, scratch(0))}, .01f, 4000);
        assertEquals(A16_N1, n[0], A16_TOLERANCE, "n_1");
        assertEquals(A16_N2, n[1], A16_TOLERANCE, "n_2");
    }

    @Test
    void a16WithTheInhibitionHalfOnlyMisses() {
        float[] n = stepA16(new Term[] {new Linear(1f, input(0))}, new Term[] {new Linear(A16_GAIN, scratch(0))}, .01f, 4000);
        assertTrue(Math.abs(n[1] - A16_N2) > A16_TOLERANCE, "without the drive half n_2 = " + n[1]);
    }

    // ---- A10, Rule F2 ----

    /** INPUT: P at 0, K at 1, R at 2. */
    static float[][] a10Table() {
        float[][] t = new float[Source.TABLE_SIZE][];
        t[Source.INPUT] = new float[] {P, K, R};
        t[Source.SCRATCH] = new float[0];
        t[Source.CUR] = new float[1];
        return t;
    }

    static final Shunt A10_SHUNT = new Shunt(1f, 1f, 0f, 1f / 20f);

    /** -10 (h + .1) K = -10 h K - K; -K folds by F1 (B + C = 1) to drive -K and inhibition +K. */
    static Term[] a10Drives() {
        return new Term[] {new Linear(1f, input(0)), new Linear(-1f, input(1))};
    }

    static Term[] a10Inhibition() {
        return new Term[] {new Linear(11f, input(1)), new Linear(50f, input(2))};
    }

    static float closed(Shunt shunt, Term[] drives, Term[] inhibition, float[][] t) {
        float[] next = new float[1];
        new EquilibriumLayer(0, 1, shunt, drives, inhibition).step(t, next, 1, .1f);
        return next[0];
    }

    @Test
    void a10FoldedByF2ClosedFormMatches() {
        assertEquals(A10_H, closed(A10_SHUNT, a10Drives(), a10Inhibition(), a10Table()), TIGHT);
    }

    @Test
    void a10FoldedByF2SteppedMatches() {
        assertTrue(RateCheck.ON, "RateCheck must be on (-Dlamina.cortical.rateCheck=true, set by surefire)");
        float[][] t = a10Table();
        var layer = new Layer23(0, 1, A10_SHUNT, a10Drives(), a10Inhibition(), new Habituated[0], RateGate.none(Source.cur(0)));
        float[] next = new float[1];
        for (int s = 0; s < 4000; s++) {
            layer.step(t, next, 1, .002f); // lambda = 20 (1 + .4 + 2 * 5.8) = 260, dt lambda = .52
            t[Source.CUR][0] = next[0];
        }
        assertEquals(A10_H, t[Source.CUR][0], TIGHT);
    }

    @Test
    void a10WithoutTheF1RemainderMisses() {
        float h = closed(A10_SHUNT, new Term[] {new Linear(1f, input(0))},
                         new Term[] {new Linear(10f, input(1)), new Linear(50f, input(2))}, a10Table());
        assertTrue(Math.abs(h - A10_H) > TIGHT, "without -K h = " + h);
    }

    // ---- Rule F3 at d = 2 ----

    @Test
    void f3AtDTwoMatches() {
        float[][] t = new float[Source.TABLE_SIZE][];
        t[Source.INPUT] = new float[] {F3_P, F3_Q};
        t[Source.SCRATCH] = new float[0];
        t[Source.CUR] = new float[1];
        // -(2 x + .5) Q = -(x + .25)(2 Q): floor C/d, coefficient d
        float x = closed(new Shunt(1f, 1f, F3_C / F3_D, 1f), new Term[] {new Linear(1f, input(0))},
                         new Term[] {new Linear(F3_D, input(1))}, t);
        assertEquals(F3_X, x, TIGHT);
    }

    /** Steps a one-cell Layer23 from rest at dt .01 for 4000 steps over fixed inputs. */
    static float stepped(Shunt shunt, Term[] drives, Term[] inhibition, float[][] t) {
        var layer = new Layer23(0, 1, shunt, drives, inhibition, new Habituated[0], RateGate.none(Source.cur(0)));
        float[] next = new float[1];
        for (int s = 0; s < 4000; s++) {
            layer.step(t, next, 1, .01f);
            t[Source.CUR][0] = next[0];
        }
        return t[Source.CUR][0];
    }

    static float[][] fixedInputs(float... in) {
        float[][] t = new float[Source.TABLE_SIZE][];
        t[Source.INPUT] = in;
        t[Source.SCRATCH] = new float[0];
        t[Source.CUR] = new float[1];
        return t;
    }

    @Test
    void f3AtDTwoSteppedThroughTheNonzeroFloorRate() {
        assertTrue(RateCheck.ON, "RateCheck must be on (-Dlamina.cortical.rateCheck=true, set by surefire)");
        float x = stepped(new Shunt(1f, 1f, F3_C / F3_D, 1f), new Term[] {new Linear(1f, input(0))},
                          new Term[] {new Linear(F3_D, input(1))}, fixedInputs(F3_P, F3_Q));
        assertEquals(F3_X, x, TIGHT);
    }

    // ---- Rule F1 with B + C other than 1 ----

    /**
     * dx/dt = -x + (2 - x) P - (x + .5) Q - .5 T at P = .6, Q = .4, T = .3: x = (2 P - .5 Q - .5 T) / (1 + P + Q) = .85 / 2.
     * B + C = 2.5, so -.5 T folds to drive -.2 T and inhibition +.2 T; a fold that dropped 1 / (B + C) gives .3125.
     */
    static final double F1_X = (2 * .6 - .5 * .4 - .5 * .3) / (1 + .6 + .4);
    static final Shunt F1_SHUNT = new Shunt(1f, 2f, .5f, 1f);

    static Term[] f1Drives(float k) {
        return new Term[] {new Linear(1f, input(0)), new Linear(-k, input(2))};
    }

    static Term[] f1Inhibition(float k) {
        return new Term[] {new Linear(1f, input(1)), new Linear(k, input(2))};
    }

    @Test
    void f1WithCeilingTwoAndFloorHalfMatches() {
        assertTrue(RateCheck.ON, "RateCheck must be on (-Dlamina.cortical.rateCheck=true, set by surefire)");
        float k = .5f / 2.5f;
        assertEquals(F1_X, closed(F1_SHUNT, f1Drives(k), f1Inhibition(k), fixedInputs(.6f, .4f, .3f)), TIGHT);
        assertEquals(F1_X, stepped(F1_SHUNT, f1Drives(k), f1Inhibition(k), fixedInputs(.6f, .4f, .3f)), TIGHT);
    }

    @Test
    void f1WithoutTheOneOverBPlusCMisses() {
        float x = closed(F1_SHUNT, f1Drives(.5f), f1Inhibition(.5f), fixedInputs(.6f, .4f, .3f));
        assertTrue(Math.abs(x - F1_X) > TIGHT, "unscaled fold x = " + x);
    }
}
