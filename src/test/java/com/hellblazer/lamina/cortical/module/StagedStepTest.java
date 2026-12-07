// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.module;

import com.hellblazer.lamina.cortical.kernel.Signal;
import com.hellblazer.lamina.cortical.layer.EquilibriumLayer;
import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.layer.Layer23;
import com.hellblazer.lamina.cortical.layer.Shunt;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Hill;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.Masking;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Rectified;
import com.hellblazer.lamina.cortical.pathway.SparseRows;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.Total;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static com.hellblazer.lamina.cortical.pathway.Source.cur;
import static com.hellblazer.lamina.cortical.pathway.Source.input;
import static com.hellblazer.lamina.cortical.pathway.Source.otherCur;
import static com.hellblazer.lamina.cortical.pathway.Source.scratch;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * K57 (RDR-095 Phase 1 Step 6): the staged step. A two-area fixture shaped like LAMINART's algebraic chain, small
 * enough to check by hand. Lower area (V1): v and m integrated, C written by the chain from v (C = 1.5 [v]+, the
 * stand-in for eqs 10-12), x and y at equilibrium (eqs 15, 18 shapes: x reads C, x_V2 and the input; y reads C, x and
 * a Hill of the W+ m sum). Upper area (V2): m2 integrated, x2 and y2 at equilibrium (x2 reads V1's C and m2; y2 reads
 * x2 and the W+ m2 sum). Expected order x2, x, y2, y, which is RDR-095's x_V2, x_V1, y_V2, y_V1.
 */
class StagedStepTest {

    static final int CELLS = 4, BATCH = 2, W = CELLS * BATCH;
    static final float NU6 = (float) Math.pow(1.1, 6);
    static final double TOL = 1e-5;

    // lower slab: v 0, m W, C 2W, x 3W, y 4W; lower scratch: W+ m sum 0, total of v W
    static final int V = 0, M = W, C = 2 * W, X = 3 * W, Y = 4 * W;
    // upper slab: m2 0, x2 W, y2 2W; upper scratch: W+ m2 sum 0
    static final int M2 = 0, X2 = W, Y2 = 2 * W;

    static final Shunt PLAIN = new Shunt(1f, 1f, 0f, 1f), FLOOR1 = new Shunt(1f, 1f, 1f, 1f);

    record Fixture(AreaPair pair, CorticalModule lower, CorticalModule upper, Layer x, Layer y, Layer x2, Layer y2,
                   WeightedSum wPlus, WeightedSum wPlus2, Total vTotal) {}

    static SparseRows ring() {
        int[] start = new int[CELLS + 1];
        int[] col = new int[3 * CELLS];
        float[] val = new float[3 * CELLS];
        for (int j = 0, p = 0; j < CELLS; j++) {
            int[] src = {(j + CELLS - 1) % CELLS, j, (j + 1) % CELLS};
            java.util.Arrays.sort(src);
            for (int s : src) {
                col[p] = s;
                val[p++] = s == j ? .8f : .6f;
            }
            start[j + 1] = p;
        }
        return new SparseRows(CELLS, CELLS, start, col, val);
    }

    static Term hillOfScratch0() {
        return new Hill(2f, scratch(0), Signal.hill(0f, 6, NU6, false));
    }

    static Layer23 integrated(int offset, Shunt s, Term[] drives, Term[] inhibition) {
        return new Layer23(offset, CELLS, s, drives, inhibition, new Habituated[0], RateGate.none(cur(offset)));
    }

    /** Layer at offset: equilibrium when staged, otherwise the same shunt and terms integrated. */
    static Layer pop(boolean staged, int offset, Shunt s, Term[] drives, Term[] inhibition) {
        return staged ? new EquilibriumLayer(offset, CELLS, s, drives, inhibition) : integrated(offset, s, drives,
                                                                                                inhibition);
    }

    static Term[] none() { return new Term[0]; }

    /** staged: x, y, x2, y2 at equilibrium and C by the chain; otherwise all integrated, C a Layer23 (e = 0). */
    static Fixture fixture(boolean staged) {
        Layer v = integrated(V, PLAIN, new Term[] {new Linear(1f, input(0))}, none());
        Layer m = integrated(M, PLAIN, new Term[] {new Linear(.8f, cur(X)), new Linear(.5f, cur(V))}, none());
        Layer x = pop(staged, X, PLAIN,
                      new Term[] {new Linear(.5f, cur(C)), new Linear(1f, otherCur(X2)), new Linear(1f, input(0))},
                      none());
        Layer y = pop(staged, Y, FLOOR1, new Term[] {new Linear(1f, cur(C)), new Linear(2.1f, cur(X))},
                      new Term[] {hillOfScratch0()});
        var wPlus = new WeightedSum(new Linear(1f, cur(M)), ring(), 0);
        var vTotal = new Total(new Term[] {new Linear(1f, cur(V))}, CELLS, W);
        Layer[] lowerLayers = staged ? new Layer[] {v, m, x, y}
                                     : new Layer[] {v, m, integrated(C, new Shunt(1f, 1f, 0f, 1f, 0f),
                                                                      new Term[] {new Rectified(1.5f, cur(V), 0f)},
                                                                      none()), x, y};
        var lower = new CorticalModule(5 * CELLS, CELLS + 1, BATCH, new Total[] {vTotal}, new WeightedSum[] {wPlus},
                                       new Masking[0], lowerLayers);

        Layer m2 = integrated(M2, PLAIN, new Term[] {new Linear(.7f, otherCur(Y)), new Linear(.4f, cur(X2))}, none());
        Layer x2 = pop(staged, X2, PLAIN, new Term[] {new Linear(1f, otherCur(C)), new Linear(.3f, cur(M2))}, none());
        Layer y2 = pop(staged, Y2, FLOOR1, new Term[] {new Linear(1f, cur(X2))}, new Term[] {hillOfScratch0()});
        var wPlus2 = new WeightedSum(new Linear(1f, cur(M2)), ring(), 0);
        var upper = new CorticalModule(3 * CELLS, CELLS, BATCH, new Total[0], new WeightedSum[] {wPlus2},
                                       new Masking[0], new Layer[] {m2, x2, y2});

        var projection = new Projection(none(), none(), new Habituated[0], new Habituated[0]);
        AreaPair pair = staged ? new AreaPair(lower, upper, projection, StagedStepTest::chain)
                               : new AreaPair(lower, upper, projection);
        seed(lower, upper);
        return new Fixture(pair, lower, upper, x, y, x2, y2, wPlus, wPlus2, vTotal);
    }

    /** The chain stand-in: C = 1.5 [v]+ in the lower slab. */
    static void chain(float[] lower, float[] upper) {
        for (int k = 0; k < W; k++) lower[C + k] = 1.5f * Math.max(lower[V + k], 0f);
    }

    static void seed(CorticalModule lower, CorticalModule upper) {
        var rnd = new Random(57);
        float[] lo = lower.state(), up = upper.state();
        for (int k = 0; k < W; k++) {
            lo[V + k] = rnd.nextFloat() - .3f;
            lo[M + k] = rnd.nextFloat();
            up[M2 + k] = rnd.nextFloat();
        }
    }

    static float[] drive() {
        var rnd = new Random(58);
        float[] in = new float[W];
        for (int k = 0; k < W; k++) in[k] = .2f + rnd.nextFloat();
        return in;
    }

    static double[] wSum(float[] slab, int from) {
        var rows = ring();
        double[] out = new double[W];
        for (int j = 0; j < CELLS; j++) {
            for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                for (int b = 0; b < BATCH; b++) out[j * BATCH + b] += rows.value()[p] * slab[from + rows.column()[p] * BATCH + b];
            }
        }
        return out;
    }

    static double hill(double w) {
        double u6 = Math.pow(w, 6);
        return 2 * u6 / (NU6 + u6);
    }

    static void assertNear(double expected, double actual, String what) {
        assertTrue(Math.abs(expected - actual) <= TOL * Math.max(1, Math.abs(expected)),
                   what + ": expected " + expected + ", got " + actual);
    }

    /** Eqs 15 and 18 shapes, and the chain, from the slabs' own values: every equilibrium at one time point. */
    static void assertClosedForms(float[] lo, float[] up, float[] in, String when) {
        double[] wm = wSum(lo, M), wm2 = wSum(up, M2);
        for (int k = 0; k < W; k++) {
            assertNear(1.5 * Math.max(lo[V + k], 0f), lo[C + k], when + " C " + k);
            double p2 = lo[C + k] + .3 * up[M2 + k];
            assertNear(p2 / (1 + p2), up[X2 + k], when + " x2 " + k);
            double p = .5 * lo[C + k] + up[X2 + k] + in[k];
            assertNear(p / (1 + p), lo[X + k], when + " x " + k);
            double py2 = up[X2 + k], qy2 = hill(wm2[k]);
            assertNear((py2 - qy2) / (1 + py2 + qy2), up[Y2 + k], when + " y2 " + k);
            double py = lo[C + k] + 2.1 * lo[X + k], qy = hill(wm[k]);
            assertNear((py - qy) / (1 + py + qy), lo[Y + k], when + " y " + k);
        }
    }

    /** K57 test 1: with no equilibrium population and no chain, AreaPair.step is today's phaseA, phaseB, swap. */
    @Test
    void aCircuitWithNoEquilibriumPopulationStepsAsBefore() {
        var a = fixture(false);
        var b = fixture(false);
        assertFalse(a.pair().staged());
        float[] in = drive();
        for (int s = 0; s < 50; s++) {
            a.pair().step(in, .1f);
            b.lower().bind(b.upper(), in);
            b.upper().bind(b.lower(), in);
            b.lower().phaseA();
            b.upper().phaseA();
            b.lower().phaseB(.1f);
            b.upper().phaseB(.1f);
            b.lower().swap();
            b.upper().swap();
        }
        assertArrayEquals(b.lower().state(), a.lower().state());
        assertArrayEquals(b.upper().state(), a.upper().state());
    }

    /** The order is derived from what each equilibrium population reads: x_V2, x_V1, y_V2, y_V1. */
    @Test
    void equilibriumOrderIsDerivedFromTheTermGraph() {
        var f = fixture(true);
        assertTrue(f.pair().staged());
        List<Layer> order = f.pair().equilibriumOrder();
        assertEquals(4, order.size());
        assertSame(f.x2(), order.get(0));
        assertSame(f.x(), order.get(1));
        assertSame(f.y2(), order.get(2));
        assertSame(f.y(), order.get(3));
    }

    /** Phase A' holds exactly the reductions an equilibrium population reads: the W+ sums, not the total of v. */
    @Test
    void phaseAPrimeIsTheReductionsTheEquilibriaRead() {
        var f = fixture(true);
        assertEquals(List.of(f.wPlus()), f.lower().primeReductions());
        assertEquals(List.of(f.wPlus2()), f.upper().primeReductions());
        assertEquals(List.of(), fixture(false).lower().primeReductions());
    }

    /**
     * K57 test 2: after one step, y equals eq 18's shape with the W+ m sum at t+dt and x equals eq 15's at the t+dt
     * values; m moved in the step, and the y that reuses the phase-A (time t) sum is measurably different.
     */
    @Test
    void oneStepLeavesEveryEquilibriumAtTheNewTimePoint() {
        var f = fixture(true);
        float[] in = drive();
        f.pair().solveEquilibria(in);
        float[] mBefore = f.lower().state().clone();
        f.pair().step(in, .1f);
        float[] lo = f.lower().state(), up = f.upper().state();
        double moved = 0;
        for (int k = 0; k < W; k++) moved = Math.max(moved, Math.abs(lo[M + k] - mBefore[M + k]));
        assertTrue(moved > 1e-2, "m(t+dt) != m(t): " + moved);
        assertClosedForms(lo, up, in, "t+dt");

        double[] stale = wSum(mBefore, M);
        double worst = 0;
        for (int k = 0; k < W; k++) {
            double py = lo[C + k] + 2.1 * lo[X + k], qy = hill(stale[k]);
            worst = Math.max(worst, Math.abs((py - qy) / (1 + py + qy) - lo[Y + k]));
        }
        assertTrue(worst > 100 * TOL, "the phase-A sum must give a different y: " + worst);
    }

    /** K57 test 3: iterated to a fixed point, the staged circuit is the closed forms and the integrated fixed point. */
    @Test
    void theFixedPointIsTheIntegratedFixedPoint() {
        float[] in = drive();
        var staged = fixture(true);
        var integrated = fixture(false);
        settle(staged.pair(), staged.lower(), staged.upper(), in);
        settle(integrated.pair(), integrated.lower(), integrated.upper(), in);
        assertClosedForms(staged.lower().state(), staged.upper().state(), in, "fixed point");
        for (int k = 0; k < 5 * W; k++) {
            assertEquals(integrated.lower().state()[k], staged.lower().state()[k], 1e-4, "lower " + k);
        }
        for (int k = 0; k < 3 * W; k++) {
            assertEquals(integrated.upper().state()[k], staged.upper().state()[k], 1e-4, "upper " + k);
        }
    }

    static void settle(AreaPair pair, CorticalModule lower, CorticalModule upper, float[] in) {
        float[] lo = new float[lower.state().length], up = new float[upper.state().length];
        for (int s = 0; s < 50000; s++) {
            System.arraycopy(lower.state(), 0, lo, 0, lo.length);
            System.arraycopy(upper.state(), 0, up, 0, up.length);
            pair.step(in, .1f);
            float d = 0;
            for (int k = 0; k < lo.length; k++) d = Math.max(d, Math.abs(lo[k] - lower.state()[k]));
            for (int k = 0; k < up.length; k++) d = Math.max(d, Math.abs(up[k] - upper.state()[k]));
            if (d < 1e-8f) return;
        }
        throw new AssertionError("no fixed point in 50000 steps");
    }

    /** K57 test 4: construction refuses a cycle among equilibrium populations. */
    @Test
    void anEquilibriumCycleIsRefused() {
        var a = new EquilibriumLayer(0, CELLS, PLAIN, new Term[] {new Linear(1f, otherCur(0))}, none());
        var b = new EquilibriumLayer(0, CELLS, PLAIN, new Term[] {new Linear(1f, otherCur(0))}, none());
        var lower = new CorticalModule(CELLS, 0, BATCH, new Total[0], new WeightedSum[0], new Masking[0],
                                       new Layer[] {a});
        var upper = new CorticalModule(CELLS, 0, BATCH, new Total[0], new WeightedSum[0], new Masking[0],
                                       new Layer[] {b});
        var projection = new Projection(none(), none(), new Habituated[0], new Habituated[0]);
        var e = assertThrows(IllegalArgumentException.class, () -> new AreaPair(lower, upper, projection));
        assertTrue(e.getMessage().contains("cycle"), e.getMessage());
    }

    /** An equilibrium population that reads itself is a cycle of one. */
    @Test
    void anEquilibriumThatReadsItselfIsRefused() {
        var a = new EquilibriumLayer(0, CELLS, PLAIN, new Term[] {new Linear(.5f, cur(0))}, none());
        var lower = new CorticalModule(CELLS, 0, BATCH, new Total[0], new WeightedSum[0], new Masking[0],
                                       new Layer[] {a});
        var upper = new CorticalModule(CELLS, 0, BATCH, new Total[0], new WeightedSum[0], new Masking[0],
                                       new Layer[0]);
        var projection = new Projection(none(), none(), new Habituated[0], new Habituated[0]);
        assertThrows(IllegalArgumentException.class, () -> new AreaPair(lower, upper, projection));
    }

    /** Phase A' runs before the equilibrium stage, so a reduction it needs may not read an equilibrium population. */
    @Test
    void aPhaseAPrimeReductionThatReadsAnEquilibriumIsRefused() {
        var x = new EquilibriumLayer(0, CELLS, PLAIN, new Term[] {new Linear(1f, input(0))}, none());
        var y = new EquilibriumLayer(W, CELLS, PLAIN, new Term[] {new Linear(1f, scratch(0))}, none());
        var sumOfX = new WeightedSum(new Linear(1f, cur(0)), ring(), 0);
        var lower = new CorticalModule(2 * CELLS, CELLS, BATCH, new Total[0], new WeightedSum[] {sumOfX},
                                       new Masking[0], new Layer[] {x, y});
        var upper = new CorticalModule(CELLS, 0, BATCH, new Total[0], new WeightedSum[0], new Masking[0],
                                       new Layer[0]);
        var projection = new Projection(none(), none(), new Habituated[0], new Habituated[0]);
        var e = assertThrows(IllegalArgumentException.class, () -> new AreaPair(lower, upper, projection));
        assertTrue(e.getMessage().contains("phase A'"), e.getMessage());
    }

    /**
     * The dependency, not the tie-break, decides: y is listed first (index 0) and reads x (index 1), so x is solved
     * first. Solved in index order, y would read x before x is solved and a second pass would move it.
     */
    @Test
    void dependencyOrderOverridesTheTieBreak() {
        var y = new EquilibriumLayer(0, CELLS, PLAIN, new Term[] {new Linear(2f, cur(W))}, none());
        var x = new EquilibriumLayer(W, CELLS, PLAIN, new Term[] {new Linear(3f, input(0))}, none());
        var lower = new CorticalModule(2 * CELLS, 0, BATCH, new Total[0], new WeightedSum[0], new Masking[0],
                                       new Layer[] {y, x});
        var upper = new CorticalModule(CELLS, 0, BATCH, new Total[0], new WeightedSum[0], new Masking[0],
                                       new Layer[0]);
        var pair = new AreaPair(lower, upper, new Projection(none(), none(), new Habituated[0], new Habituated[0]));
        assertEquals(List.of(x, y), pair.equilibriumOrder());
        float[] in = drive();
        pair.solveEquilibria(in);
        float[] once = lower.state().clone();
        for (int k = 0; k < W; k++) assertTrue(once[k] > 0f, "y read the solved x: " + k);
        pair.solveEquilibria(in);
        assertArrayEquals(once, lower.state(), "one pass in the derived order is already the fixed point");
    }

    /** Phase A' reductions run with no order among them, so one that reads another reduction's output is refused. */
    @Test
    void aPhaseAPrimeReductionThatReadsAnotherReductionIsRefused() {
        var first = new WeightedSum(new Linear(1f, input(0)), ring(), 0);
        var second = new WeightedSum(new Linear(1f, scratch(0)), ring(), W);
        var x = new EquilibriumLayer(0, CELLS, PLAIN, new Term[] {new Linear(1f, scratch(W))}, none());
        var lower = new CorticalModule(CELLS, 2 * CELLS, BATCH, new Total[0], new WeightedSum[] {first, second},
                                       new Masking[0], new Layer[] {x});
        var upper = new CorticalModule(CELLS, 0, BATCH, new Total[0], new WeightedSum[0], new Masking[0],
                                       new Layer[0]);
        var projection = new Projection(none(), none(), new Habituated[0], new Habituated[0]);
        var e = assertThrows(IllegalArgumentException.class, () -> new AreaPair(lower, upper, projection));
        assertTrue(e.getMessage().contains("weighted sum 0"), e.getMessage());
    }

    /** After {@link AreaPair#invalidate}, the next step solves the equilibria again from the current state first. */
    @Test
    void invalidateMakesTheNextStepSolveFirst() {
        float[] in = drive(), changed = drive();
        for (int k = 0; k < changed.length; k++) changed[k] *= .5f;
        var a = fixture(true);
        var b = fixture(true);
        a.pair().step(in, .1f);
        b.pair().step(in, .1f);
        a.pair().invalidate();
        a.pair().step(changed, .1f);
        b.pair().solveEquilibria(changed);
        b.pair().step(changed, .1f);
        assertArrayEquals(b.lower().state(), a.lower().state());
        assertArrayEquals(b.upper().state(), a.upper().state());
        var c = fixture(true);
        c.pair().step(in, .1f);
        c.pair().step(changed, .1f);
        assertFalse(java.util.Arrays.equals(c.lower().state(), a.lower().state()), "without it the step differs");
    }

    /**
     * K57 test 5: the rate check does not flag an equilibrium population. A drive that moves an integrated twin by
     * far more than the Euler bound in one step leaves the equilibrium population's step quiet.
     */
    @Test
    void theRateCheckDoesNotFlagAnEquilibriumPopulation() {
        Assumptions.assumeTrue(Boolean.getBoolean("lamina.cortical.rateCheck"), "-Dlamina.cortical.rateCheck=true");
        Term[] big = {new Linear(1e4f, input(0))};
        var projection = new Projection(none(), none(), new Habituated[0], new Habituated[0]);
        var eq = new CorticalModule(CELLS, 0, BATCH, new Total[0], new WeightedSum[0], new Masking[0],
                                    new Layer[] {new EquilibriumLayer(0, CELLS, PLAIN, big, none())});
        var other = new CorticalModule(CELLS, 0, BATCH, new Total[0], new WeightedSum[0], new Masking[0],
                                       new Layer[0]);
        var pair = new AreaPair(eq, other, projection);
        float[] in = drive();
        pair.step(in, .1f);
        assertTrue(eq.state()[0] > .99f, "x = P / (1 + P) near 1: " + eq.state()[0]);

        var twin = new CorticalModule(CELLS, 0, BATCH, new Total[0], new WeightedSum[0], new Masking[0],
                                      new Layer[] {integrated(0, PLAIN, big, none())});
        var twinPair = new AreaPair(twin, new CorticalModule(CELLS, 0, BATCH, new Total[0], new WeightedSum[0],
                                                             new Masking[0], new Layer[0]), projection);
        assertThrows(IllegalStateException.class, () -> twinPair.step(in, .1f), "the check is live");
    }

    /** K57 test 6: at t = 0 the equilibrium populations hold their solved values, not zero. */
    @Test
    void atTimeZeroTheEquilibriaHoldTheirSolvedValues() {
        var f = fixture(true);
        float[] in = drive();
        f.pair().solveEquilibria(in);
        float[] lo = f.lower().state(), up = f.upper().state();
        assertClosedForms(lo, up, in, "t = 0");
        for (int k = 0; k < W; k++) assertTrue(lo[X + k] > 0f && up[X2 + k] > 0f, "solved, not zero: " + k);
    }

    /** The first staged step solves t = 0 itself when the caller has not. */
    @Test
    void theFirstStepSolvesTimeZeroFirst() {
        float[] in = drive();
        var a = fixture(true);
        var b = fixture(true);
        b.pair().solveEquilibria(in);
        a.pair().step(in, .1f);
        b.pair().step(in, .1f);
        assertArrayEquals(b.lower().state(), a.lower().state());
        assertArrayEquals(b.upper().state(), a.upper().state());
    }
}
