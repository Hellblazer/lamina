// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import com.hellblazer.lamina.cortical.listparse.ListParseDescription;
import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.dynamics.ListParseSubject.Impl;
import com.hellblazer.lamina.dynamics.ListParseSubject.Kit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Hand cases and equilibria for the LIST PARSE chunk field on the kit circuit, Grossberg &amp; Pearson (2008)
 * Appendix A.4-A.5, Eqs (4)-(8) (RDR-099 Phase 4: these ran on the legacy masking field until it was deleted).
 * The A0 comparison of the production step against the double reference is {@code ListParseKitTest}'s.
 *
 * <p>Derivatives are read as {@code (after - before)/dt} from one Euler step of dt = 1/16: the step is the exact map
 * {@code s' = s + dt RHS(s)} with every term evaluated at the pre-step state, so the difference returns the
 * right-hand side with no truncation (the kit's Euler guard refuses dt = 1, where a self-rate of 2.7 is past 1.5;
 * 1/16 is a power of two, so the division is exact). The weights are read as the laws' exact values (hi - lo).
 *
 * <p>Hand field: 3 items; chunk 0 = {0} (J=1), chunk 1 = {0,1} (J=2), chunk 2 = {1,2} (J=2).
 * Weights: chunk 0 (item 0: .5); chunk 1 (.4, .25); chunk 2 (items 1, 2: .3, .5). Layer 4
 * {@code X = (.2, .1, .3)}, layer 6 {@code Y = (.3, .05, .2)}, {@code C = (2e-6, 1e-6, .5)}, so
 * {@code f1(C) = (8/9, 1/2, 1)}. Overlaps K∧J: (0,1)=1, (0,2)=0, (1,2)=1, diagonal = sizes.
 *
 * <p>The kit sums eq 6's competition over every item k != i, as printed; the legacy field summed over the chunk's
 * connected items by default, so the learning hand cases below are recomputed for the all-items surround.
 *
 * <p>Legacy tests retired by RDR-099 Phase 4 (commit 749fa6c) with no test of the same name here. The reason for each
 * is written here because the commit message did not carry it.
 * <ul>
 *   <li>{@code MaskingFieldFig8Test.ca6_figure8_atUnitGains}, {@code figure8_gate} and {@code ca6_sensitivities}: the
 *       tests ran the RDR-084 placeholder field at E = F = L = H = 1, and Figures 6 to 8 do not reproduce from the
 *       printed equations at any gains ({@code docs/masking-field/kg2014-fig6-8-replication.md}); the gate was already
 *       {@code @Disabled} for that reason and the sensitivities only printed. The primacy gradient the first test
 *       asserted is covered on the kit by {@code Kg14StoreTwoTest.publishedConstantsArePurePrimacyToTwelve}. Two of its
 *       invariants are dropped, not moved: "a 1-chunk leads after item 1" and "the race ends within the window", both
 *       at unit gains. Nothing on the kit asserts them.</li>
 *   <li>{@code ListParseMaskingFieldSolverTest.signalFunctions}: the f1 and f2 point values (half-points 1e-6 and 1e-5,
 *       exponent 3) were methods of the legacy class. On the kit f1 is inside eq 5 and is checked only through the A0
 *       oracle, {@code ListParseKitTest.a0EquationsTwoThreeAndFiveOnTheProductionClass}; no test asserts an f1 or f2
 *       point value. f2 is inside the law, and the hand case {@link #learning_byHand} reads it at three values of C.</li>
 *   <li>{@code f1Singular}: the unrectified singularity at C^3 = -1e-18 is covered only through the A0 oracle, whose
 *       variants include {@code withRectifyF1(false)} ({@code a0EquationsTwoThreeAndFiveOnTheProductionClass}) and whose
 *       wrong readings include the unrectified bottom-up term ({@code ListParseKitTest.a0RejectsEachWrongReading}); no
 *       test puts C at the singular value itself.</li>
 *   <li>{@code learning_surroundAllItems}: all-items is the kit's only surround, so the option is gone. The all-items
 *       value is asserted by {@link #learning_byHand} in this class.</li>
 *   <li>{@code a0_odeFidelity} and {@code a0_options}: {@code ListParseKitTest.a0EquationsTwoThreeAndFiveOnTheProductionClass}
 *       and {@code a0SingleChunk}, over the kit's option variants (self-inhibition off, Layer 6 input, top-down, B,
 *       unrectified f1). The legacy learning-off and all-items-surround options no longer exist.</li>
 *   <li>{@code smallRegimeRelative}: {@code ListParseKitTest.smallRegimeRelative}, the same 800 comparisons on the kit
 *       circuit.</li>
 *   <li>{@code feedbackSum}: the kit has no feedback method on the circuit. The Eq (3) top-down term
 *       {@code Σ_j f1(C_j) M_ji} is read inside layer 6 and is checked only through the A0 oracle
 *       ({@code ListParseKitTest.a0PrefixFieldAtInitialWeights} and the {@code withTopDown(true)} variants of
 *       {@code a0EquationsTwoThreeAndFiveOnTheProductionClass}); the test subject's {@code feedback()} helper is read as a
 *       peak in the closed-loop runs and its value is not asserted.</li>
 * </ul>
 */
class ListParseChunkFieldSolverTest {

    private static final ListParseParams P = ListParseParams.published();
    private static final int[][] HAND = {{0}, {0, 1}, {1, 2}};
    private static final float[] X = {0.2f, 0.1f, 0.3f};
    private static final float[] Y = {0.3f, 0.05f, 0.2f};
    private static final float DT = 0.0625f;

    private static ListParseDescription handDescription(ListParseParams p) {
        var w = new float[9];                                     // [item][chunk]
        w[0 * 3 + 0] = 0.5f;                                      // W_{0,0}
        w[0 * 3 + 1] = 0.4f; w[1 * 3 + 1] = 0.25f;                // W_{0,1} W_{1,1}
        w[1 * 3 + 2] = 0.3f; w[2 * 3 + 2] = 0.5f;                 // W_{1,2} W_{2,2}
        var m = new float[9];
        Arrays.fill(m, p.initialWeight());
        return new ListParseDescription(3, HAND, w, m, p);
    }

    private static final float[] C = {2e-6f, 1e-6f, 0.5f};

    private static Kit hand(ListParseParams p) {
        var f = Impl.build(handDescription(p));
        f.load(X, Y, C);
        return f;
    }

    private static Kit handLearning(ListParseParams p) {
        var f = Impl.learning(handDescription(p), Precision.COMPENSATED);
        f.load(X, Y, C);
        return f;
    }

    /** Right-hand sides {dC, dW, dM} as one Euler step of size DT reports them; W and M row-major {@code [chunk][item]}. */
    private record Deriv(double[] dc, double[] dw, double[] dm) {}

    private static Deriv derivative(Kit f) {
        var c0 = f.c();
        var w0 = f.w();
        var m0 = f.m();
        f.step(new float[f.getCapacity()], DT);
        var c1 = f.c();
        var w1 = f.w();
        var m1 = f.m();
        var dc = new double[c0.length];
        var dw = new double[w0.length];
        var dm = new double[m0.length];
        for (int i = 0; i < dc.length; i++) dc[i] = ((double) c1[i] - c0[i]) / DT;
        for (int i = 0; i < dw.length; i++) { dw[i] = (w1[i] - w0[i]) / DT; dm[i] = (m1[i] - m0[i]) / DT; }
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
        var d = derivative(hand(P)).dc;
        assertEquals(-1.2617408, d[0], 1e-5);
        assertEquals(-1.2869647, d[1], 1e-5);
        assertEquals(-2.3232424, d[2], 1e-5);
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
        assertEquals(6.0, f.denominator(0), 0.0);
        assertEquals(6.0, f.denominator(1), 0.0);
        assertEquals(5.0, f.denominator(2), 0.0);
        var d = derivative(f).dc;
        assertEquals(-1.1506295, d[0], 1e-5);
        assertEquals(-1.7499281, d[1], 1e-5);
        assertEquals(-1.6323333, d[2], 1e-5);
    }

    @Test
    @DisplayName("The inhibitory denominator normalizes the total strength to 1: all f1 = 1 gives inh = 2(1+C)")
    void inhibitionNormalized() {
        for (boolean self : new boolean[]{true, false}) {
            var f = Impl.build(handDescription(P.withSelfInhibition(self)));
            f.load(new float[3], Y, new float[]{0.5f, 0.5f, 0.5f});   // f1(.5) = 1 - 8e-18 = 1 in FP32
            // x = 0: dC_j = -.1*.5 + (1-.5)(.001 J) - 2(1.5) = -.05 + .0005 J - 3
            var d = derivative(f).dc;
            for (int j = 0; j < 3; j++) {
                assertEquals(-.05 + .5 * .001 * f.chunkSize(j) - 3.0, d[j], 1e-5, "self=" + self + " chunk " + j);
            }
        }
    }

    @Test
    @DisplayName("Chunks are arbitrary item subsets: sizes, overlaps and denominators; weights exist only on connected items")
    void arbitrarySubsets() {
        var f = hand(P);
        assertArrayEquals(new int[]{1, 2, 2}, new int[]{f.chunkSize(0), f.chunkSize(1), f.chunkSize(2)});
        assertEquals(1, f.overlap(1, 2));
        assertEquals(0, f.overlap(0, 2));
        assertEquals(2, f.overlap(2, 2));
        assertArrayEquals(new double[]{8, 12, 11}, new double[]{f.denominator(0), f.denominator(1), f.denominator(2)});
        var naive = Impl.build(ListParseDescription.of(3, HAND, P));
        assertEquals(0f, naive.wHi(0, 2));                        // item 2 is not in chunk 0
        assertEquals(0.001f, naive.wHi(2, 1));
        // M connects every chunk to every item
        for (float v : naive.mHi()) assertEquals(0.001f, v);
    }

    @Test
    @DisplayName("Prefix factory: chunk k is connected to items 0..k (Figure 13)")
    void prefixFactory() {
        var f = Impl.build(ListParseDescription.prefixes(6, P));
        for (int k = 0; k < 6; k++) {
            assertEquals(k + 1, f.chunkSize(k));
            for (int i = 0; i < 6; i++) assertEquals(i <= k ? 0.001f : 0f, f.wHi(k, i), "W(" + i + "," + k + ")");
            // prefix overlaps: K∧J = min(K, J)
            for (int j = 0; j < 6; j++) assertEquals(Math.min(j, k) + 1, f.overlap(j, k));
        }
        // denominator of the 1-item chunk: Σ_k (k+1)(1+1) = 2*21
        assertEquals(42.0, f.denominator(0));
    }

    @Test
    @DisplayName("Invalid chunk sets are refused")
    void validation() {
        assertThrows(IllegalArgumentException.class, () -> ListParseDescription.of(3, new int[][]{}, P));
        assertThrows(IllegalArgumentException.class, () -> ListParseDescription.of(3, new int[][]{{}}, P));
        assertThrows(IllegalArgumentException.class, () -> ListParseDescription.of(3, new int[][]{{0, 0}}, P));
        assertThrows(IllegalArgumentException.class, () -> ListParseDescription.of(3, new int[][]{{3}}, P));
        assertThrows(IllegalArgumentException.class, () -> ListParseDescription.of(0, new int[][]{{0}}, P));
    }

    @Test
    @DisplayName("Layer 6 input option: the chunk input reads Y, not X")
    void inputFromLayer6_byHand() {
        // Y = (.3, .05, .2) replaces X = (.2, .1, .3) in Σ_i [in_i]+ W_ij:
        // chunk 0: bu = .3*.5 = .15 ; chunk 1: .3*.4 + .05*.25 = .1325 ; chunk 2: .05*.3 + .2*.5 = .115
        // exc_j = 20/(10+J) bu + .001 J f1 : (.2727273 + .0008889, .2208333 + .001, .1916667 + .002)
        // inh unchanged (1.4444473, 1.4629644, 2.4242424)
        // dC0 = -2e-7 + .2736162 - 1.4444473 = -1.1708319 ; dC1 = -1e-7 + .2218333 - 1.4629644 = -1.2411314
        // dC2 = -.05 + .5*.1936667 - 2.4242424 = -2.3774091
        var d = derivative(hand(P.withInputFromLayer6(true))).dc;
        assertEquals(-1.1708319, d[0], 1e-5);
        assertEquals(-1.2411314, d[1], 1e-5);
        assertEquals(-2.3774091, d[2], 1e-5);
        // Dropped from the legacy case: its Eq (6) surround read from Y. The kit's instar reads X whatever the
        // option (ListParseKitCircuit passes xAt to InstarLaw), so there is no kit reading to assert.
    }

    // ------------------------------------------------------------------ Eqs (6), (8) by hand and equilibrium

    @Test
    @DisplayName("Eq(6) and Eq(8) by hand: gate f2(C_j) = (.00794, .000999, 1), competition over every item")
    void learning_byHand() {
        // f2 = C^3/(1e-15 + C^3): C = 2e-6 -> 8e-18/(1e-15 + 8e-18) = .0079365 ; 1e-6 -> .000999 ; .5 -> 1
        // d1 = 1, h1 = 2, a1 = a2 = 1. Σ_{k≠i} X_k over every item (the kit's reading, as printed): ΣX = .6,
        // so (.4, .5, .3) for items 0, 1, 2.
        // dW_00 = .0079365 [(1-.5)*.2 - 2*.5*.4]   = .0079365 (.1 - .4)    = -.00238095
        // dW_01 = .000999  [(1-.4)*.2 - 2*.4*.4]   = .000999 (.12 - .32)   = -1.998e-4
        // dW_11 = .000999  [(1-.25)*.1 - 2*.25*.5] = .000999 (.075 - .25)  = -1.74825e-4
        // dW_12 = 1.0      [(1-.3)*.1 - 2*.3*.5]   = .07 - .3              = -.23
        // dW_22 = 1.0      [(1-.5)*.3 - 2*.5*.3]   = .15 - .3              = -.15
        // dM_ji = f2 (Y_i - .001): chunk 0 = .0079365*(.299, .049, .199) ; chunk 2 = (.299, .049, .199)
        var d = derivative(handLearning(P));
        assertEquals(-0.00238095, d.dw[0 * 3 + 0], 1e-7);
        assertEquals(-1.998e-4, d.dw[1 * 3 + 0], 1e-7);
        assertEquals(-1.74825e-4, d.dw[1 * 3 + 1], 1e-7);
        assertEquals(-0.23, d.dw[2 * 3 + 1], 1e-6);
        assertEquals(-0.15, d.dw[2 * 3 + 2], 1e-6);
        assertEquals(0.0079365 * 0.299, d.dm[0 * 3 + 0], 1e-7);
        assertEquals(0.0079365 * 0.049, d.dm[0 * 3 + 1], 1e-7);
        assertEquals(0.0079365 * 0.199, d.dm[0 * 3 + 2], 1e-7);
        assertEquals(0.299, d.dm[2 * 3 + 0], 1e-6);
        assertEquals(0.049, d.dm[2 * 3 + 1], 1e-6);
        assertEquals(0.199, d.dm[2 * 3 + 2], 1e-6);
        // unconnected weights never move
        assertEquals(0.0, d.dw[0 * 3 + 1], 0.0);                  // W for item 1 -> chunk 0
        assertEquals(0.0, d.dw[0 * 3 + 2], 0.0);
        assertEquals(0.0, d.dw[2 * 3 + 0], 0.0);                  // item 0 -> chunk 2
    }

    @Test
    @DisplayName("Eq(6) equilibrium (instar): W_i = d1 X_i / (d1 X_i + h1 Σ_{k≠i} X_k) with the gate held open")
    void instarEquilibrium() {
        var f = Impl.learning(ListParseDescription.of(3, new int[][]{{0, 1, 2}}, P), Precision.COMPENSATED);
        var x = new float[]{0.3f, 0.1f, 0.2f};
        for (int s = 0; s < 3000; s++) {
            f.load(x, new float[3], new float[]{0.5f});           // X and the gate f2 = 1 held
            f.step(new float[3], 0.01f);
        }
        // W_0 = .3/(.3 + 2*.3) = 1/3 ; W_1 = .1/(.1 + 2*.5) = 1/11 ; W_2 = .2/(.2 + 2*.4) = .2
        assertEquals(1.0 / 3.0, f.w(0, 0), 1e-4);
        assertEquals(1.0 / 11.0, f.w(0, 1), 1e-4);
        assertEquals(0.2, f.w(0, 2), 1e-4);
    }

    @Test
    @DisplayName("Eq(8) equilibrium (outstar): M_ji tracks Y_i when the gate is open, and not when it is shut")
    void outstarEquilibrium() {
        var f = Impl.learning(ListParseDescription.of(3, new int[][]{{0}, {1}}, P), Precision.COMPENSATED);
        var y = new float[]{0.7f, 0.2f, 0.4f};
        for (int s = 0; s < 3000; s++) {
            f.load(new float[3], y, new float[]{0.5f, 1e-8f});    // chunk 0 gate open; chunk 1 gate ~ 1e-9
            f.step(new float[3], 0.01f);
        }
        for (int i = 0; i < 3; i++) assertEquals(y[i], f.m(0, i), 1e-4, "open gate tracks Y_" + i);
        for (int i = 0; i < 3; i++) assertEquals(0.001, f.m(1, i), 1e-6, "shut gate leaves M_1" + i);
    }

    @Test
    @DisplayName("Figure 13 regime: f2 gate ~1e-6 at C ~ 1e-7, so weights move by a negligible amount")
    void gateNegligibleAtFigure13Magnitude() {
        var f = Impl.learning(ListParseDescription.prefixes(6, P), Precision.COMPENSATED);
        var x = new float[]{0.4f, 0.3f, 0.2f, 0.1f, 0.05f, 0f};
        var c = new float[6];
        Arrays.fill(c, 1e-7f);
        f.load(x, x, c);
        var d = derivative(f);
        for (double v : d.dw) assertTrue(Math.abs(v) < 1e-6 * 0.4, "dW = " + v);
        for (double v : d.dm) assertTrue(Math.abs(v) < 1e-6 * 0.4, "dM = " + v);
    }

    // ------------------------------------------------------------------ equilibrium of Eq (5)

    @Test
    @DisplayName("Eq(5) equilibrium: a lone chunk settles at the root of -.1C + (1-C)(20/11 X W + .001 f1) - 2(1+C) f1 = 0")
    void singleChunkEquilibrium() {
        float x0 = 0.1f;
        // the field ran alone with learning off and X held at x0; here X is set to x0 before every step, so
        // the chunk reads x0 (the circuit's own layer 4 and 6 move off it and are not read)
        var f = Impl.build(ListParseDescription.of(1, new int[][]{{0}}, P));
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
}
