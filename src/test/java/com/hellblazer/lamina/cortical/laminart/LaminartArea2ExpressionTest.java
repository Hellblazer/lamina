// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartData.Kernel;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static com.hellblazer.lamina.cortical.laminart.LaminartV1ExpressionTest.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-095 Phase 3, expression: LAMINART's two areas on the kit against the FP64 copy with V2 live. V2 (eqs 22 and 23,
 * its m, z and s as eqs 19-21 with its own H kernel and T+ scaled by 0.625) fed by V1's F(z) through V12, and V1's x
 * fed by V2's x through eq 14's V21 term. Tolerances as in {@link LaminartV1ExpressionTest}: one step at 1e-5
 * relative plus 1e-6 absolute; trajectories within the Phase 0 bound 7.52e-4. Each cross-area term is shown to move
 * its population by far more than the one-step tolerance, so a dropped term fails the one-step comparison. The
 * landing test places a single active cell in one area and finds its effect in the other at that cell and nowhere
 * else, in both directions, on the real two-area slab layout.
 */
class LaminartArea2ExpressionTest {

    static final String[] V2_NAMES = {"m2", "z2", "s2", "x2", "y2"};

    static LaminartKernels kernelsV2() {
        Kernel[][] wp = wSet("w-plus"), wm = wSet("w-minus");
        Kernel[] h = {LaminartData.kernel("h-v2-r1-k1", Bin.CENTRE), LaminartData.kernel("h-v2-r2-k2", Bin.CENTRE)};
        return new LaminartKernels(wp[0][0].n() / 2, (r, k, dr, dc) -> at(wp[r][k], dr, dc),
                                   (r, k, dr, dc) -> at(wm[r][k], dr, dc), h[0].n() / 2,
                                   (r, k, dr, dc) -> at(h[k], dr, dc));
    }

    static LaminartEquations copy2() {
        return new LaminartEquations(ROWS, COLS, image(7), ATT_PEAK, ATT_ROW, ATT_COL, Bin.CENTRE, false, true);
    }

    static LaminartCircuit circuit2() {
        var circ = new LaminartCircuit(new LaminartLattice(ROWS, COLS, K), B, kernels(), kernelsV2());
        circ.stimulus(f(image(7)), MEMBER, ATT_PEAK, ATT_ROW, ATT_COL);
        circ.stimulus(f(image(8)), 0, 0f, 0f, 0f);
        return circ;
    }

    static double[][] copyV2(LaminartEquations eq) {
        var a = eq.v2;
        return new double[][] {a.m, a.z, a.s, a.x, a.y};
    }

    static float get2(LaminartCircuit circ, int var, int cell, int b) {
        return circ.v2().state()[(circ.v2StateOffsets()[var] + cell) * B + b];
    }

    /** V1 as in Phase 2, then V2's m, z, s, x, y; z across F's threshold, y across 0. */
    static void seed2(LaminartEquations eq, LaminartCircuit circ) {
        seed(eq, circ);
        var r = new Random(96);
        double[][] st = copyV2(eq);
        double[] lo = {0, -.1, 0, 0, -.4}, span = {.6, .9, .6, .8, 1.1};
        float[] slab = circ.v2().state();
        for (int v = 0; v < st.length; v++) {
            for (int i = 0; i < st[v].length; i++) {
                st[v][i] = lo[v] + span[v] * r.nextDouble();
                slab[(circ.v2StateOffsets()[v] + i) * B + MEMBER] = (float) st[v][i];
                slab[(circ.v2StateOffsets()[v] + i) * B] = (float) (lo[v] + span[v] * r.nextDouble());
            }
        }
    }

    static void assertSameState2(LaminartEquations eq, LaminartCircuit circ, double rel, double abs, String when) {
        assertSameState(eq, circ, rel, abs, when);
        double[][] st = copyV2(eq);
        for (int v = 0; v < st.length; v++) {
            for (int i = 0; i < st[v].length; i++) {
                close(st[v][i], get2(circ, v, i, MEMBER), rel, abs, when + " " + V2_NAMES[v] + " " + i);
            }
        }
    }

    /** One K57 step from a seeded state: every value of both areas (eqs 1-23) at t+dt matches the copy. */
    @Test
    void oneStepFromASeededStateIsEqs1To23() {
        var eq = copy2();
        var circ = circuit2();
        seed2(eq, circ);
        eq.step(.1);
        circ.step(.1f);
        assertSameState2(eq, circ, REL, ABS, "one step");
        assertSameScratch(eq, circ, "one step");
        var a = eq.v2;
        double[][] want = {a.wMinusM, a.wPlusM, a.hF, a.tpS, a.tmS};
        float[] scratch = circ.v2().scratch();
        for (int v = 0; v < want.length; v++) {
            int from = circ.v2ScratchOffsets()[v];
            for (int i = 0; i < want[v].length; i++) {
                close(want[v][i], scratch[(from + i) * B + MEMBER], REL, ABS, "one step V2 " + SCRATCH_NAMES[v] + " " + i);
            }
        }
    }

    /**
     * Mutation tests through the real comparison: the copy with eq 22's V12^6 term, eq 23's V12^4 term or eq 14's
     * V21 term dropped, against unmutated production, fails the one-step test.
     */
    @Test
    void eachCrossAreaMutationFailsTheOneStepTest() {
        for (var m : new LaminartEquations.Mutation[] {LaminartEquations.Mutation.DROP_V12X,
                                                       LaminartEquations.Mutation.DROP_V12Y,
                                                       LaminartEquations.Mutation.DROP_V21}) {
            var eq = copy2();
            eq.mutations.add(m);
            var circ = circuit2();
            seed2(eq, circ);
            eq.step(.1);
            circ.step(.1f);
            org.junit.jupiter.api.Assertions.assertThrows(org.opentest4j.AssertionFailedError.class,
                                                          () -> assertSameState2(eq, circ, REL, ABS, m.name()),
                                                          m.name());
        }
    }

    /** The pair's Projection lists exactly the cross-area terms the layers read: V12 bottom-up, V21 top-down. */
    @Test
    void theProjectionIsTheCrossAreaTermsTheLayersRead() {
        var circ = circuit2();
        var proj = circ.pair().projection();
        java.util.List<Object> x2 = java.util.List.of(((com.hellblazer.lamina.cortical.layer.EquilibriumLayer)
                                                         circ.pair().equilibriumOrder().get(0)).terms());
        java.util.List<Object> x1 = java.util.List.of(((com.hellblazer.lamina.cortical.layer.EquilibriumLayer)
                                                         circ.pair().equilibriumOrder().get(1)).terms());
        java.util.List<Object> y2 = java.util.List.of(((com.hellblazer.lamina.cortical.layer.EquilibriumLayer)
                                                         circ.pair().equilibriumOrder().get(2)).terms());
        org.junit.jupiter.api.Assertions.assertEquals(2, proj.bottomUp().length);
        org.junit.jupiter.api.Assertions.assertEquals(1, proj.topDown().length);
        assertTrue(x2.stream().anyMatch(t -> t == proj.bottomUp()[0]), "x_V2 reads V12^6");
        assertTrue(y2.stream().anyMatch(t -> t == proj.bottomUp()[1]), "y_V2 reads V12^4");
        assertTrue(x1.stream().anyMatch(t -> t == proj.topDown()[0]), "x_V1 reads V21");
    }

    /** From rest, through t = 0's solve and 2000 steps, both areas within the Phase 0 bound at every 100th step. */
    @Test
    void aRunFromRestStaysWithinThePhase0Bound() {
        var eq = copy2();
        var circ = circuit2();
        circ.solve();
        assertSameState2(eq, circ, 0, PHASE0, "t = 0");
        for (int s = 1; s <= 2000; s++) {
            eq.step(.1);
            circ.step(.1f);
            if (s % 100 == 0) assertSameState2(eq, circ, 0, PHASE0, "step " + s);
        }
        double x2Max = 0;
        for (int i = 0; i < NK; i++) x2Max = Math.max(x2Max, get2(circ, 3, i, MEMBER));
        assertTrue(x2Max > .05, "V2 carries signal: " + x2Max);
    }

    /**
     * Run until the FP64 copy converges, both areas within the Phase 0 bound there; on 6 x 7 (a few seconds), with a
     * real-run assert. The trajectory comparison is of the coupled system: past the first step, production V2 reads
     * production V1 and the copy's V2 reads the copy's V1, which is how the 7.52e-4 bound was measured (Phase 0 ran V1
     * and V2 coupled). "The same input" for V12 holds exactly at the seeded one-step test, where both start from one
     * state.
     */
    @Test
    void aRunToTheCopysConvergenceStaysWithinThePhase0Bound() {
        var eq = new LaminartEquations(SMALL_ROWS, SMALL_COLS, image(7, SMALL_ROWS * SMALL_COLS), ATT_PEAK, ATT_ROW,
                                       ATT_COL, Bin.CENTRE, false, true);
        var circ = new LaminartCircuit(new LaminartLattice(SMALL_ROWS, SMALL_COLS, K), B, kernels(), kernelsV2());
        circ.stimulus(f(image(7, SMALL_ROWS * SMALL_COLS)), MEMBER, ATT_PEAK, ATT_ROW, ATT_COL);
        circ.stimulus(f(image(8, SMALL_ROWS * SMALL_COLS)), 0, 0f, 0f, 0f);
        circ.solve();
        int s = 0;
        while (s < 100_000) {
            s++;
            eq.step(.1);
            circ.step(.1f);
            if (eq.maxDxDt <= 1e-7) break;
        }
        assertTrue(s > 1000 && eq.maxDxDt <= 1e-7, "converged after a real run: step " + s);
        assertSameState2(eq, circ, 0, PHASE0, "converged at step " + s);
    }

    /**
     * Bottom-up: one V1 cell's z above threshold, everything else at rest and no stimulus; after the t = 0 solve, V2's
     * x is V12^6 F(z) / (1 + V12^6 F(z)) at that cell, for that member only, and 0 elsewhere. Top-down: V1's x differs
     * from a V1-only circuit with the same state at that cell only, by eq 14's V21 x_V2 term.
     */
    @Test
    void aCrossAreaReadLandsOnItsOwnCellInBothDirections() {
        var lattice = new LaminartLattice(ROWS, COLS, K);
        var two = new LaminartCircuit(lattice, B, kernels(), kernelsV2());
        var one = new LaminartCircuit(lattice, B, kernels());
        float[] dark = new float[N];
        for (var circ : new LaminartCircuit[] {two, one}) {
            circ.stimulus(dark, 0, 0f, 0f, 0f);
            circ.stimulus(dark, MEMBER, 0f, 0f, 0f);
        }
        int cell = lattice.index(2, 3, 1);
        float z = .9f, fz = z - LaminartCircuit.THETA_F;
        int zAt = (two.stateOffsets()[3] + cell) * B + MEMBER;
        two.v1().state()[zAt] = z;
        one.v1().state()[zAt] = z;
        two.solve();
        one.solve();
        float x2 = LaminartCircuit.V12_6 * fz / (1 + LaminartCircuit.V12_6 * fz);
        for (int b = 0; b < B; b++) {
            for (int i = 0; i < NK; i++) {
                float want = b == MEMBER && i == cell ? x2 : 0f;
                close(want, get2(two, 3, i, b), REL, ABS, "x_V2 member " + b + " cell " + i);
            }
        }
        for (int b = 0; b < B; b++) {
            for (int i = 0; i < NK; i++) {
                float with = get(two, 5, i, b), without = get(one, 5, i, b);
                if (b == MEMBER && i == cell) {
                    // x = P / (1 + P); adding V21 x2 to P moves x from P0 / (1 + P0) to (P0 + V21 x2) / (1 + P0 + V21 x2)
                    double p0 = without / (1 - without), p = p0 + LaminartCircuit.V21 * x2;
                    close(p / (1 + p), with, REL, ABS, "x_V1 at the cell");
                } else {
                    close(without, with, 0, 0, "x_V1 member " + b + " cell " + i);
                }
            }
        }
    }
}
