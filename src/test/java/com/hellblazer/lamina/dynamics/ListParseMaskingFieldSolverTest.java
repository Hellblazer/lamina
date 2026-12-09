// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import com.hellblazer.lamina.cortical.listparse.ListParseDescription;
import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.dynamics.ListParseSubject.Impl;
import com.hellblazer.lamina.dynamics.fidelity.ListParseMaskingFieldEq5;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Solver tests for {@link ListParseMaskingField}, Grossberg &amp; Pearson (2008) Appendix A.4-A.5, Eqs (4)-(8).
 *
 * <p>Every test drives the production class (RDR-031). The reference right-hand side in
 * {@link ListParseMaskingFieldEq5} is double precision and shares no code with the class. Hand cases
 * carry their arithmetic in comments, worked from the printed equations, then checked against the class.
 *
 * <p>Derivatives are read as {@code (after - before)/1} from one Euler step of size 1: the step is the
 * exact map {@code s' = s + dt RHS(s)} with every term evaluated at the pre-step state, so {@code dt = 1}
 * returns the right-hand side with no truncation and the FP32 resolution of the difference stays far below
 * the quantities tested.
 *
 * <p>Hand field: 3 items; chunk 0 = {0} (J=1), chunk 1 = {0,1} (J=2), chunk 2 = {1,2} (J=2).
 * Weights: chunk 0 (item 0: .5); chunk 1 (.4, .25); chunk 2 (items 1, 2: .3, .5). Layer 4
 * {@code X = (.2, .1, .3)}, layer 6 {@code Y = (.3, .05, .2)}, {@code C = (2e-6, 1e-6, .5)}, so
 * {@code f1(C) = (8/9, 1/2, 1)}. Overlaps K∧J: (0,1)=1, (0,2)=0, (1,2)=1, diagonal = sizes.
 *
 * <p>Tests moved to {@link ListParseSubject}: 1; legacy-only: 18. The split is decided in code by
 * {@link ListParseSplitTest} (RDR-094 Step 2).
 */
@ExtendWith(ListParseSubject.WeightsUnchanged.class)
class ListParseMaskingFieldSolverTest {

    private static final ListParseMaskingField.Params P = ListParseMaskingField.Params.published();
    private static final int[][] HAND = {{0}, {0, 1}, {1, 2}};
    private static final float[] X = {0.2f, 0.1f, 0.3f};
    private static final float[] Y = {0.3f, 0.05f, 0.2f};

    private static ListParseMaskingField hand(ListParseMaskingField.Params p) {
        var f = new ListParseMaskingField(3, HAND, p);
        f.w()[0] = 0.5f;                                         // W_{0,0}
        f.w()[3] = 0.4f; f.w()[4] = 0.25f;                       // W_{0,1} W_{1,1}
        f.w()[7] = 0.3f; f.w()[8] = 0.5f;                        // W_{1,2} W_{2,2}
        f.c()[0] = 2e-6f; f.c()[1] = 1e-6f; f.c()[2] = 0.5f;
        return f;
    }

    /** Right-hand sides {dC, dW, dM} as one Euler step of size 1 reports them. */
    private record Deriv(float[] dc, float[] dw, float[] dm) {}

    private static Deriv derivative(ListParseMaskingField f, float[] x, float[] y) {
        var c0 = f.c().clone();
        var w0 = f.w().clone();
        var m0 = f.m().clone();
        f.step(x, y, 1f);
        var dc = new float[c0.length];
        var dw = new float[w0.length];
        var dm = new float[m0.length];
        for (int i = 0; i < dc.length; i++) dc[i] = f.c()[i] - c0[i];
        for (int i = 0; i < dw.length; i++) { dw[i] = f.w()[i] - w0[i]; dm[i] = f.m()[i] - m0[i]; }
        return new Deriv(dc, dw, dm);
    }

    // ------------------------------------------------------------------ Eq (5) by hand

    @Test
    @DisplayName("Eq(5) by hand, self-inclusive inhibition")
    void eq5_byHand() {
        // chunk 0: bu = .2*.5 = .1 ; exc = 20/11*.1 + .001*1*(8/9) = .1818182 + .0008889 = .1827071
        //   denominator Σ_k K(1+K∧J) = 1*2 + 2*2 + 2*1 = 8 ; numerator = (8/9)*2 + .5*4 + 1*2 = 5.777778
        //   inh = 2(1+2e-6)*5.777778/8 = 1.4444473
        //   dC0 = -.1*2e-6 + (1-2e-6)*.1827071 - 1.4444473 = -1.2617408
        // chunk 1: bu = .2*.4 + .1*.25 = .105 ; exc = 20/12*.105 + .001*2*.5 = .175 + .001 = .176
        //   denominator = 1*2 + 2*3 + 2*2 = 12 ; numerator = (8/9)*2 + .5*6 + 1*4 = 8.777778
        //   inh = 2(1+1e-6)*8.777778/12 = 1.4629644
        //   dC1 = -1e-7 + (1-1e-6)*.176 - 1.4629644 = -1.2869647
        // chunk 2: bu = .1*.3 + .3*.5 = .18 ; exc = 20/12*.18 + .001*2*1 = .3 + .002 = .302
        //   denominator = 1*1 + 2*2 + 2*3 = 11 ; numerator = (8/9)*1 + .5*4 + 1*6 = 8.888889
        //   inh = 2*1.5*8.888889/11 = 2.4242424
        //   dC2 = -.05 + .5*.302 - 2.4242424 = -2.3232424
        var d = derivative(hand(P), X, Y).dc;
        assertEquals(-1.2617408f, d[0], 1e-5f);
        assertEquals(-1.2869647f, d[1], 1e-5f);
        assertEquals(-2.3232424f, d[2], 1e-5f);
    }

    @Test
    @DisplayName("Eq(5) by hand, self-excluded inhibition (option): k = j dropped from numerator and denominator")
    void eq5_byHand_selfExcluded() {
        // chunk 0: denominator 2*2 + 2*1 = 6 ; numerator = .5*4 + 1*2 = 4 ; inh = 2(1+2e-6)*4/6 = 1.3333360
        //   dC0 = -2e-7 + .1827071 - 1.3333360 = -1.1506295
        // chunk 1: denominator 1*2 + 2*2 = 6 ; numerator = (8/9)*2 + 1*4 = 5.777778 ; inh = 2(1+1e-6)*5.777778/6 = 1.9259279
        //   dC1 = -1e-7 + .176 - 1.9259279 = -1.7499281
        // chunk 2: denominator 1*1 + 2*2 = 5 ; numerator = (8/9)*1 + .5*4 = 2.888889 ; inh = 3*2.888889/5 = 1.7333333
        //   dC2 = -.05 + .151 - 1.7333333 = -1.6323333
        var f = hand(P.withSelfInhibition(false));
        assertEquals(6f, f.denominator(0), 0f);
        assertEquals(6f, f.denominator(1), 0f);
        assertEquals(5f, f.denominator(2), 0f);
        var d = derivative(f, X, Y).dc;
        assertEquals(-1.1506295f, d[0], 1e-5f);
        assertEquals(-1.7499281f, d[1], 1e-5f);
        assertEquals(-1.6323333f, d[2], 1e-5f);
    }

    @Test
    @DisplayName("The inhibitory denominator normalizes the total strength to 1: all f1 = 1 gives inh = 2(1+C)")
    void inhibitionNormalized() {
        for (boolean self : new boolean[]{true, false}) {
            var f = hand(P.withSelfInhibition(self));
            java.util.Arrays.fill(f.c(), 0.5f);               // f1(.5) = 1 - 8e-18 = 1 in FP32
            // x = 0: dC_j = -.1*.5 + (1-.5)(.001 J) - 2(1.5) = -.05 + .0005 J - 3
            var d = derivative(f, new float[3], Y).dc;
            for (int j = 0; j < 3; j++) {
                assertEquals(-.05f + .5f * .001f * f.chunkSize(j) - 3f, d[j], 1e-6f, "self=" + self + " chunk " + j);
            }
        }
    }

    @Test
    @DisplayName("Chunks are arbitrary item subsets: sizes, overlaps and denominators")
    void arbitrarySubsets() {
        var f = hand(P);
        assertArrayEquals(new int[]{1, 2, 2}, new int[]{f.chunkSize(0), f.chunkSize(1), f.chunkSize(2)});
        assertArrayEquals(new int[]{1, 2}, f.chunkItems(2));
        assertEquals(1, f.overlap(1, 2));
        assertEquals(0, f.overlap(0, 2));
        assertEquals(2, f.overlap(2, 2));
        assertArrayEquals(new float[]{8, 12, 11}, new float[]{f.denominator(0), f.denominator(1), f.denominator(2)});
        // weights exist only on connected items
        assertEquals(0f, new ListParseMaskingField(3, HAND, P).weight(2, 0));
        assertEquals(0.001f, new ListParseMaskingField(3, HAND, P).weight(1, 2));
        // M connects every chunk to every item
        for (float v : new ListParseMaskingField(3, HAND, P).m()) assertEquals(0.001f, v);
    }

    @Test
    @DisplayName("Prefix factory: chunk k is connected to items 0..k (Figure 13)")
    void prefixFactory() {
        var f = ListParseMaskingField.prefixes(6, P);
        assertEquals(6, f.getChunkCount());
        for (int k = 0; k < 6; k++) {
            assertEquals(k + 1, f.chunkSize(k));
            for (int i = 0; i < 6; i++) assertEquals(i <= k ? 0.001f : 0f, f.weight(i, k), "W(" + i + "," + k + ")");
            // prefix overlaps: K∧J = min(K, J)
            for (int j = 0; j < 6; j++) assertEquals(Math.min(j, k) + 1, f.overlap(j, k));
        }
        // denominator of the 1-item chunk: Σ_k (k+1)(1+1) = 2*21
        assertEquals(42f, f.denominator(0));
    }

    @Test
    @DisplayName("Invalid chunk sets are refused")
    void validation() {
        assertThrows(IllegalArgumentException.class, () -> new ListParseMaskingField(3, new int[][]{}, P));
        assertThrows(IllegalArgumentException.class, () -> new ListParseMaskingField(3, new int[][]{{}}, P));
        assertThrows(IllegalArgumentException.class, () -> new ListParseMaskingField(3, new int[][]{{0, 0}}, P));
        assertThrows(IllegalArgumentException.class, () -> new ListParseMaskingField(3, new int[][]{{3}}, P));
        assertThrows(IllegalArgumentException.class, () -> new ListParseMaskingField(65, new int[][]{{0}}, P));
    }

    // ------------------------------------------------------------------ signal functions

    @Test
    @DisplayName("f1 half-point 1e-6 (Eq 4), f2 half-point 1e-5 (Eq 7), cubic")
    void signalFunctions() {
        var f = hand(P);
        assertEquals(0.5f, f.f1(1e-6f), 1e-5f);
        assertEquals(0.5f, f.f2(1e-5f), 1e-5f);
        assertEquals(8f / 9f, f.f1(2e-6f), 1e-5f);                // 8/(1+8)
        assertEquals(1f, f.f1(0.5f), 0f);
        assertEquals(0f, f.f1(0f), 0f);
        // regime of Figure 13: C = 1e-7 gives f1 = 1e-3/(1+1e-3), f2 = 1e-6/(1+1e-6)
        assertEquals(1e-3f / 1.001f, f.f1(1e-7f), 2e-6f);
        assertEquals(1e-6f, f.f2(1e-7f), 1e-8f);
    }

    @Test
    @DisplayName("Printed f1 is singular on negative C (C^3 = -1e-18); rectified f1 is 0 there")
    void f1Singular() {
        var raw = hand(P.withRectification(false, false));
        float u = -1e-6f;
        float v = raw.f1(u);                                      // denominator 1e-18 + (-1e-6)^3 = 0 exactly
        assertTrue(Float.isInfinite(v) || Float.isNaN(v) || Math.abs(v) > 1e3f, "unrectified f1(-1e-6) = " + v);
        assertTrue(Math.abs(raw.f2(-1e-5f)) > 1e3f || Float.isInfinite(raw.f2(-1e-5f)) || Float.isNaN(raw.f2(-1e-5f)));
        var rect = hand(P);
        assertEquals(0f, rect.f1(-1e-6f), 0f);
        assertEquals(0f, rect.f1(-0.5f), 0f);
        assertEquals(0f, rect.f2(-1e-5f), 0f);
    }

    @Test
    @DisplayName("Layer 6 input option: the chunk input and the Eq (6) surround read Y, not X; Eq (8) is unchanged")
    void inputFromLayer6_byHand() {
        // Y = (.3, .05, .2) replaces X = (.2, .1, .3) in Σ_i [in_i]+ W_ij:
        // chunk 0: bu = .3*.5 = .15 ; chunk 1: .3*.4 + .05*.25 = .1325 ; chunk 2: .05*.3 + .2*.5 = .115
        // exc_j = 20/(10+J) bu + .001 J f1 : (.2727273 + .0008889, .2208333 + .001, .1916667 + .002)
        // inh unchanged (1.4444473, 1.4629644, 2.4242424)
        // dC0 = -2e-7 + .2736162 - 1.4444473 = -1.1708319 ; dC1 = -1e-7 + .2218333 - 1.4629644 = -1.2411314
        // dC2 = -.05 + .5*.1936667 - 2.4242424 = -2.3774091
        var f = hand(P.withInputFromLayer6(true));
        var d = derivative(f, X, Y);
        assertEquals(-1.1708319f, d.dc[0], 1e-5f);
        assertEquals(-1.2411314f, d.dc[1], 1e-5f);
        assertEquals(-2.3774091f, d.dc[2], 1e-5f);
        // Eq (6) surround from Y: chunk 2 = {1,2}: dW_12 = 1.0 [(1-.3)*.05 - 2*.3*.2] = .035 - .12 = -.085
        //                                           dW_22 = [(1-.5)*.2 - 2*.5*.05] = .1 - .05 = .05
        assertEquals(-0.085f, d.dw[7], 1e-6f);
        assertEquals(0.05f, d.dw[8], 1e-6f);
        // Eq (8) tracks Y either way
        assertEquals(0.299f, d.dm[6], 1e-6f);
    }

    // ------------------------------------------------------------------ Eqs (6), (8) by hand and equilibrium

    @Test
    @DisplayName("Eq(6) and Eq(8) by hand: gate f2(C_j) = (.00794, .000999, 1)")
    void learning_byHand() {
        // f2 = C^3/(1e-15 + C^3): C = 2e-6 -> 8e-18/(1e-15 + 8e-18) = .0079365 ; 1e-6 -> .000999 ; .5 -> 1
        // surround Σ_{k≠i} X_k is over the chunk's connected items. d1 = 1, h1 = 2, a1 = a2 = 1.
        // dW_00 = .0079365 [(1-.5)*.2 - 2*.5*0]                = .00079365
        // dW_01 = .000999  [(1-.4)*.2 - 2*.4*.1] ; dW_11 = .000999 [(1-.25)*.1 - 2*.25*.2]
        //       = .000999*(.12-.08) = 3.996e-5       ; = .000999*(.075-.1) = -2.4975e-5
        // dW_12 = 1.0 [(1-.3)*.1 - 2*.3*.3] = .07-.18 = -.11 ; dW_22 = [(1-.5)*.3 - 2*.5*.1] = .15-.1 = .05
        // dM_ji = f2 (Y_i - .001): chunk 0 = .0079365*(.299, .049, .199) ; chunk 2 = (.299, .049, .199)
        var d = derivative(hand(P), X, Y);
        assertEquals(7.9365e-4f, d.dw[0], 1e-7f);
        assertEquals(3.996e-5f, d.dw[3], 1e-7f);
        assertEquals(-2.4975e-5f, d.dw[4], 1e-7f);
        assertEquals(-0.11f, d.dw[7], 1e-6f);
        assertEquals(0.05f, d.dw[8], 1e-6f);
        assertEquals(0.0079365f * 0.299f, d.dm[0], 1e-7f);
        assertEquals(0.0079365f * 0.049f, d.dm[1], 1e-7f);
        assertEquals(0.0079365f * 0.199f, d.dm[2], 1e-7f);
        assertEquals(0.299f, d.dm[6], 1e-6f);
        assertEquals(0.049f, d.dm[7], 1e-6f);
        assertEquals(0.199f, d.dm[8], 1e-6f);
        // unconnected weights never move
        assertEquals(0f, d.dw[1], 0f);                            // W_{1,0}: item 1 -> chunk 0
        assertEquals(0f, d.dw[2], 0f);
        assertEquals(0f, d.dw[6], 0f);                            // W_{0,2}
    }

    @Test
    @DisplayName("Eq(6) surround option: Σ_{k≠i} over all items instead of the connected ones")
    void learning_surroundAllItems() {
        // chunk 0 = {0}: connected surround = 0 ; all-items surround = .1 + .3 = .4
        // dW_00 = .0079365 [(1-.5)*.2 - 2*.5*.4] = .0079365*(.1 - .4) = -.00238095
        var d = derivative(hand(P.withSurroundAllItems(true)), X, Y);
        assertEquals(-0.00238095f, d.dw[0], 1e-7f);
    }

    @Test
    @DisplayName("Eq(6) equilibrium (instar): W_i = d1 X_i / (d1 X_i + h1 Σ_{k≠i} X_k) with the gate held open")
    void instarEquilibrium() {
        var f = new ListParseMaskingField(3, new int[][]{{0, 1, 2}}, P);
        var x = new float[]{0.3f, 0.1f, 0.2f};
        for (int s = 0; s < 3000; s++) {
            f.c()[0] = 0.5f;                                      // gate f2 = 1
            f.step(x, new float[3], 0.01f);
        }
        // W_0 = .3/(.3 + 2*.3) = 1/3 ; W_1 = .1/(.1 + 2*.5) = 1/11 ; W_2 = .2/(.2 + 2*.4) = .2
        assertEquals(1f / 3f, f.weight(0, 0), 1e-4f);
        assertEquals(1f / 11f, f.weight(1, 0), 1e-4f);
        assertEquals(0.2f, f.weight(2, 0), 1e-4f);
    }

    @Test
    @DisplayName("Eq(8) equilibrium (outstar): M_ji tracks Y_i when the gate is open, and not when it is shut")
    void outstarEquilibrium() {
        var f = new ListParseMaskingField(3, new int[][]{{0}, {1}}, P);
        var y = new float[]{0.7f, 0.2f, 0.4f};
        for (int s = 0; s < 3000; s++) {
            f.c()[0] = 0.5f;                                      // chunk 0 gate open
            f.c()[1] = 1e-8f;                                     // chunk 1 gate f2 = 1e-9/(1e-9... ) ~ 1e-9
            f.step(new float[3], y, 0.01f);
        }
        for (int i = 0; i < 3; i++) assertEquals(y[i], f.memory(0, i), 1e-4f, "open gate tracks Y_" + i);
        for (int i = 0; i < 3; i++) assertEquals(0.001f, f.memory(1, i), 1e-6f, "shut gate leaves M_1" + i);
    }

    @Test
    @DisplayName("Figure 13 regime: f2 gate ~1e-6 at C ~ 1e-7, so weights move by a negligible amount")
    void gateNegligibleAtFigure13Magnitude() {
        var f = ListParseMaskingField.prefixes(6, P);
        java.util.Arrays.fill(f.c(), 1e-7f);
        var x = new float[]{0.4f, 0.3f, 0.2f, 0.1f, 0.05f, 0f};
        var d = derivative(f, x, x);
        for (float v : d.dw) assertTrue(Math.abs(v) < 1e-6f * 0.4f, "dW = " + v);
        for (float v : d.dm) assertTrue(Math.abs(v) < 1e-6f * 0.4f, "dM = " + v);
    }

    // ------------------------------------------------------------------ equilibrium of Eq (5)

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Eq(5) equilibrium: a lone chunk settles at the root of -.1C + (1-C)(20/11 X W + .001 f1) - 2(1+C) f1 = 0")
    void singleChunkEquilibrium(Impl impl) {
        float x0 = 0.1f;
        // the field ran alone with learning off and X held at x0; here X is set to x0 before every step, so
        // the chunk reads x0 (the circuit's own layer 4 and 6 move off it and are not read)
        var f = impl.frozen(ListParseDescription.of(1, new int[][]{{0}}, ListParseParams.published()));
        var x = new float[]{x0};
        var none = new float[1];
        for (int s = 0; s < 400_000; s++) {                       // 20 time units
            f.load(x, f.y(), f.c());
            f.step(none, 5e-5f);
        }
        // root by bisection in double. J = 1: Σ_k f1 K(1+K∧J)/Σ K(1+K∧J) = f1 exactly (self-inclusive)
        double lo = 0, hi = 1e-3;
        for (int it = 0; it < 200; it++) {
            double mid = 0.5 * (lo + hi);
            double f1 = Math.pow(mid, 3) / (1e-18 + Math.pow(mid, 3));
            double g = -0.1 * mid + (1 - mid) * (20.0 / 11.0 * x0 * 0.001 + 0.001 * f1) - 2 * (1 + mid) * f1;
            if (g > 0) lo = mid; else hi = mid;
        }
        double root = 0.5 * (lo + hi);
        assertTrue(root > 1e-8 && root < 1e-7, "root " + root);
        assertEquals(root, f.c()[0], root * 1e-3, "settled " + f.c()[0] + " vs root " + root);
    }

    // ------------------------------------------------------------------ A0: step() against the double reference

    @Test
    @DisplayName("A0: step() matches the double-precision RHS (OdeFidelityChecker; mandate-conforming samples)")
    void a0_odeFidelity() {
        var field = new ListParseMaskingField(5, new int[][]{{0}, {1, 3}, {0, 1, 2}, {2, 3, 4}, {0, 1, 2, 3, 4}, {1, 2}}, P);
        var ref = new ListParseMaskingFieldEq5(5, new int[][]{{0}, {1, 3}, {0, 1, 2}, {2, 3, 4}, {0, 1, 2, 3, 4}, {1, 2}}, P);
        var samples = ListParseMaskingFieldEq5.samples(field, 20261205L, 60);
        var report = OdeFidelityChecker.check(ListParseMaskingFieldEq5.subject(field), ref, samples);
        assertTrue(report.passed(), report.summary());
        assertTrue(report.components() >= 60 * (6 + 2 * 30), "examined " + report.components());
    }

    @Test
    @DisplayName("A0 with the options flipped: self-excluded inhibition, all-items surround, learning off, Layer 6 input")
    void a0_options() {
        var chunks = new int[][]{{0}, {1, 3}, {0, 1, 2}, {2, 3, 4}, {0, 1, 2, 3, 4}, {1, 2}};
        var variants = new ListParseMaskingField.Params[]{
            P.withSelfInhibition(false), P.withSurroundAllItems(true), P.withLearning(false),
            P.withInputFromLayer6(true), P.withInputFromLayer6(true).withSurroundAllItems(true)};
        for (var p : variants) {
            var field = new ListParseMaskingField(5, chunks, p);
            var samples = ListParseMaskingFieldEq5.samples(field, 77L, 40);
            var report = OdeFidelityChecker.check(ListParseMaskingFieldEq5.subject(field),
                                                  new ListParseMaskingFieldEq5(5, chunks, p), samples);
            assertTrue(report.passed(), p + "\n" + report.summary());
        }
    }

    @Test
    @DisplayName("Small regime (Figure 13, C ~ 1e-7): step() matches the reference to 1e-3 relative on dC")
    void smallRegimeRelative() {
        // The checker's absolute 1e-6 floor would pass anything here; test the regime with its own bar.
        var chunks = new int[][]{{0}, {0, 1}, {0, 1, 2}, {0, 1, 2, 3}};
        var rng = new Random(99L);
        int examined = 0;
        for (int trial = 0; trial < 200; trial++) {
            var field = new ListParseMaskingField(4, chunks, P);
            var state = new float[field.getChunkCount() + 2 * field.getChunkCount() * 4];
            for (int j = 0; j < 4; j++) state[j] = (float) (1e-8 + 2e-7 * rng.nextDouble());
            for (int q = 0; q < 16; q++) {
                state[4 + q] = field.w()[q] == 0f ? 0f : (float) (5e-4 + 1e-3 * rng.nextDouble());
                state[20 + q] = 1e-3f;
            }
            var in = new float[8];
            for (int i = 0; i < 4; i++) in[i] = (float) (0.05 + 0.5 * rng.nextDouble());
            var subject = ListParseMaskingFieldEq5.subject(field);
            subject.load(state.clone());
            var rhs = new double[state.length];
            new ListParseMaskingFieldEq5(4, chunks, P).rhs(state, in, rhs);
            subject.step(in.clone(), 1e-3f);
            for (int j = 0; j < 4; j++) {
                double fd = (field.c()[j] - state[j]) / 1e-3;
                assertEquals(rhs[j], fd, Math.abs(rhs[j]) * 1e-3 + 1e-12, "trial " + trial + " chunk " + j);
                examined++;
            }
        }
        assertEquals(800, examined);
    }

    // ------------------------------------------------------------------ top-down feedback output

    @Test
    @DisplayName("feedback(): out_i = Σ_j f1(C_j) M_ji")
    void feedbackSum() {
        var f = hand(P);
        float[] m = f.m();
        // M rows: chunk 0 (.1,.2,.3), chunk 1 (.4,.5,.6), chunk 2 (.7,.8,.9)
        for (int q = 0; q < 9; q++) m[q] = 0.1f * (q + 1);
        var out = new float[3];
        f.feedback(out);
        // f1 = (8/9, 1/2, 1)
        assertEquals(8f / 9f * 0.1f + 0.5f * 0.4f + 0.7f, out[0], 1e-5f);
        assertEquals(8f / 9f * 0.2f + 0.5f * 0.5f + 0.8f, out[1], 1e-5f);
        assertEquals(8f / 9f * 0.3f + 0.5f * 0.6f + 0.9f, out[2], 1e-5f);
        assertThrows(IllegalArgumentException.class, () -> f.feedback(new float[2]));
    }
}
