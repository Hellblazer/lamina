// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.module;

import com.hellblazer.lamina.cortical.kernel.Signal;
import com.hellblazer.lamina.cortical.layer.EquilibriumLayer;
import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.layer.Layer23;
import com.hellblazer.lamina.cortical.layer.Shunt;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.InstarLaw;
import com.hellblazer.lamina.cortical.pathway.LearningLaw;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.Masking;
import com.hellblazer.lamina.cortical.pathway.OutstarLaw;
import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.SparseRows;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.Total;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;
import org.junit.jupiter.api.Test;

import static com.hellblazer.lamina.cortical.pathway.Source.cur;
import static com.hellblazer.lamina.cortical.pathway.Source.input;
import static com.hellblazer.lamina.cortical.pathway.Source.otherScratch;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * K60 (RDR-099 Phase 1 Step 1): the law stage of {@link AreaPair}'s unstaged step. Four items x in the lower area
 * (decay 1, input drive), three chunks c in the upper area, each reading its phase-A sum {@code sum_i x_i W_ij}
 * (a {@link WeightedSum} over the law's own {@link SparseRows}), and KG14 eq 12 (p. 011) attached.
 *
 * <p>The stage sits between phase A and phase B, so (1) the law reads the slabs at t, not t + dt: a law placed after the
 * swap would read the next step's activities, and (2) phase A's sums were taken with the weights before the step.
 * Both are asserted by comparing against a hand computation and against the answer a misplaced law would give.
 */
class AreaPairLawStageTest {

    static final int ITEMS = 4, CHUNKS = 3;
    static final float DT = .1f, ALPHA = .5f; // alpha is raised from .001 so one step moves the weights visibly
    static final Signal F = Signal.hill(0f, 2, .75f * .75f, true); // eq 9 p. 011
    static final Shunt PLAIN = new Shunt(1f, 1f, 0f, 1f);
    static final int[][] ITEM_OF = {{0, 1, 2}, {1, 3}, {0, 3}};
    static final float[][] W0 = {{.5f, .4f, .25f}, {.6f, .3f}, {.7f, .2f}};
    static final float[] X0 = {.2f, .1f, .3f, .4f};
    static final float[] C0 = {.75f, .3f, 0f}; // f = (.5, .1379310, 0)

    static Term[] none() { return new Term[0]; }

    static Projection projection() {
        return new Projection(none(), none(), new Habituated[0], new Habituated[0]);
    }

    static Layer23 integrated(int cells, Term[] drives) {
        return new Layer23(0, cells, PLAIN, drives, none(), new Habituated[0], RateGate.none(cur(0)));
    }

    static SparseRows rows() {
        int n = 7;
        int[] start = new int[CHUNKS + 1];
        int[] column = new int[n];
        float[] value = new float[n];
        int p = 0;
        for (int j = 0; j < CHUNKS; j++) {
            for (int q = 0; q < ITEM_OF[j].length; q++) {
                column[p] = ITEM_OF[j][q];
                value[p++] = W0[j][q];
            }
            start[j + 1] = p;
        }
        return new SparseRows(CHUNKS, ITEMS, start, column, value);
    }

    /** Lower: x' = -x + (1 - x) I and the sums of x W into its scratch; upper: c' = -c + (1 - c) (sum of x W). */
    record Fixture(AreaPair pair, CorticalModule lower, CorticalModule upper, SparseRows w, InstarLaw law, float[] lo) {}

    static Fixture fixture(int batch, boolean withLaw) {
        var w = rows();
        float[] lo = new float[w.value().length];
        var lower = new CorticalModule(ITEMS * batch, CHUNKS * batch, batch, new Total[0],
                                       new WeightedSum[] {new WeightedSum(new Linear(1f, cur(0)), w, 0)},
                                       new Masking[0],
                                       new Layer[] {integrated(ITEMS, new Term[] {new Linear(1f, input(0))})});
        var upper = new CorticalModule(CHUNKS * batch, 0, batch, new Total[0], new WeightedSum[0], new Masking[0],
                                       new Layer[] {integrated(CHUNKS, new Term[] {new Linear(1f, otherScratch(0))})});
        InstarLaw law = new InstarLaw(ALPHA, 1f, 1f, F, 0, 0, w, lo, Precision.COMPENSATED);
        AreaPair pair = withLaw ? new AreaPair(lower, upper, projection(), null, new LearningLaw[] {law})
                                : new AreaPair(lower, upper, projection());
        System.arraycopy(X0, 0, lower.state(), 0, ITEMS);
        System.arraycopy(C0, 0, upper.state(), 0, CHUNKS);
        return new Fixture(pair, lower, upper, w, law, lo);
    }

    static float[] drive() {
        return new float[] {.5f, .5f, .5f, .5f};
    }

    /** Eq 12 from the given slabs, one chunk at a time, term by term, in double; the sum is over all items k != i. */
    static double[] hand(float[] w0, float[] x, float[] c) {
        double[] out = new double[w0.length];
        int p = 0;
        for (int j = 0; j < CHUNKS; j++) {
            double f = (double) c[j] * c[j] / ((double) c[j] * c[j] + .75 * .75);
            double sum = 0;
            for (int i = 0; i < ITEMS; i++) sum += x[i];
            for (int i : ITEM_OF[j]) {
                double excite = (1 - w0[p]) * x[i];
                double inhibit = w0[p] * (sum - x[i]);
                out[p] = w0[p] + DT * ALPHA * f * (excite - inhibit);
                p++;
            }
        }
        return out;
    }

    /**
     * One step with eq 12 attached, from a known state: the weights equal eq 12 evaluated on the slabs as they stood
     * before the step. The step moves x by about .04 and c by about .05, so eq 12 on the slabs after the step is a
     * different answer (asserted), and a law placed after the swap fails here.
     */
    @Test
    void theLawReadsTheSlabsAtTAndNotAtTPlusDt() {
        var f = fixture(1, true);
        float[] x0 = f.lower().state().clone(), c0 = f.upper().state().clone();
        float[] w0 = f.w().value().clone();
        f.pair().step(drive(), DT);
        double[] expected = hand(w0, x0, c0);
        double[] after = hand(w0, f.lower().state(), f.upper().state());
        double moved = 0, misplaced = 0;
        for (int p = 0; p < expected.length; p++) {
            double dw = expected[p] - w0[p];
            assertEquals(expected[p], f.law().exact(p), Math.abs(dw) * 1e-6 + 1e-12, "tap " + p);
            moved = Math.max(moved, Math.abs(dw));
            misplaced = Math.max(misplaced, Math.abs(after[p] - expected[p]));
        }
        assertTrue(moved > 1e-3, "the step moves a weight: " + moved);
        assertTrue(misplaced > 1e-4, "eq 12 on the slabs after the step would differ: " + misplaced);
        assertEquals(Float.floatToRawIntBits(w0[5]), Float.floatToRawIntBits(f.w().value()[5]), "gate shut, chunk 2");
    }

    /**
     * Phase A runs before the law: the sums phase A took, and so the c the step produced, used the weights before the
     * update. c' = c + dt (-c + (1 - c) S_j) with S_j = sum_i x_i W_ij at the old weights.
     */
    @Test
    void phaseASeesTheWeightsBeforeTheLawStep() {
        var f = fixture(1, true);
        float[] w0 = f.w().value().clone();
        f.pair().step(drive(), DT);
        int p = 0;
        for (int j = 0; j < CHUNKS; j++) {
            double s = 0;
            for (int i : ITEM_OF[j]) s += (double) X0[i] * w0[p++];
            double c = C0[j] + DT * (-C0[j] + (1 - C0[j]) * s);
            assertEquals(c, f.upper().state()[j], 1e-6, "chunk " + j);
        }
    }

    /** The law's weights reach the next step's sum: phase A of step 2 reads the hi weights step 1 wrote. */
    @Test
    void theNextStepSumReadsTheUpdatedWeights() {
        var f = fixture(1, true);
        f.pair().step(drive(), DT);
        float[] w1 = f.w().value().clone();
        float[] x1 = f.lower().state().clone();
        f.pair().step(drive(), DT);
        double expected = 0;
        for (int q = 0; q < 3; q++) expected += (double) x1[ITEM_OF[0][q]] * w1[q];
        assertEquals(expected, f.lower().scratch()[0], 1e-6, "scratch of step 2 is sum x W with the written weights");
    }

    /**
     * An empty law list steps like no law list: the same slabs bit for bit as a pair built without one. Both pairs are
     * built by the code after the change, so this does not compare against the pair as it stepped before the law
     * stage; the drift gate for that is the oracle bit-identity tests ({@code Kg14BitIdentityTest},
     * {@code ListParseBitIdentityTest} and the rest), which hold the frozen path to recorded values.
     */
    @Test
    void withNoLawTheStepIsTheStepOfThePairWithoutTheStage() {
        var a = fixture(1, false);
        var b = fixture(1, false);
        var withEmpty = new AreaPair(b.lower(), b.upper(), projection(), null, new LearningLaw[0]);
        for (int s = 0; s < 5; s++) {
            a.pair().step(drive(), DT);
            withEmpty.step(drive(), DT);
        }
        assertArrayEquals(a.lower().state(), b.lower().state());
        assertArrayEquals(a.upper().state(), b.upper().state());
        assertArrayEquals(a.w().value(), b.w().value());
    }

    @Test
    void laterLawChecksTheAlreadyUpdatedWeightAndRollbackRestoresSharedArrays() {
        var f = fixture(1, false);
        f.lower().state()[0] = Float.MAX_VALUE / 2f;
        f.lower().state()[1] = -Float.MAX_VALUE;
        f.upper().state()[0] = 1f;
        float[] hi = {0f};
        float[] lo = {-0f};
        var first = new OutstarLaw(1f, Signal.IDENTITY, 0, 0, 1, 1, hi, lo, Precision.COMPENSATED);
        var second = new OutstarLaw(1f, Signal.IDENTITY, 0, 1, 1, 1, hi, lo, Precision.COMPENSATED);
        var pair = new AreaPair(f.lower(), f.upper(), projection(), null, new LearningLaw[] {first, second});

        // The first law writes MAX/2. The second law sees -MAX - MAX/2, which overflows.
        var failure = assertThrows(IllegalStateException.class, () -> pair.step(drive(), 1f));
        assertTrue(failure.getMessage().contains("rate -Infinity"), failure::toString);
        assertEquals(Float.floatToRawIntBits(0f), Float.floatToRawIntBits(hi[0]));
        assertEquals(Float.floatToRawIntBits(-0f), Float.floatToRawIntBits(lo[0]));
    }

    // ---------------------------------------------------------------- refusals

    /** Members of one learning stream cannot share weights that change (K4, per-member weights, is not built). */
    @Test
    void aLawOnABatchOfTwoIsRefusedAtConstruction() {
        var control = fixture(2, false); // a pair with no law at batch 2 is fine
        assertEquals(2, control.pair().lower().batch());
        assertThrows(IllegalArgumentException.class, () -> fixture(2, true));
    }

    /** The staged path (K57) reads the weights in phase A', where a law would need a ruling on before or after. */
    @Test
    void aLawOnAStagedPairIsRefusedAtConstruction() {
        var w = rows();
        var law = new InstarLaw(ALPHA, 1f, 1f, F, 0, 0, w, new float[w.value().length], Precision.COMPENSATED);
        var lowerChain = new CorticalModule(ITEMS, 0, 1, new Total[0], new WeightedSum[0], new Masking[0],
                                            new Layer[] {integrated(ITEMS, none())});
        var upper = new CorticalModule(CHUNKS, 0, 1, new Total[0], new WeightedSum[0], new Masking[0],
                                       new Layer[] {integrated(CHUNKS, none())});
        // staged by an algebraic chain
        var control = new AreaPair(lowerChain, upper, projection(), (lo, up) -> { }, new LearningLaw[0]);
        assertTrue(control.staged());
        assertThrows(IllegalArgumentException.class,
                     () -> new AreaPair(lowerChain, upper, projection(), (lo, up) -> { }, new LearningLaw[] {law}));
        // staged by an equilibrium population
        var lowerEq = new CorticalModule(ITEMS, 0, 1, new Total[0], new WeightedSum[0], new Masking[0],
                                         new Layer[] {new EquilibriumLayer(0, ITEMS, PLAIN,
                                                                           new Term[] {new Linear(1f, input(0))},
                                                                           none())});
        assertTrue(new AreaPair(lowerEq, upper, projection()).staged());
        assertThrows(IllegalArgumentException.class,
                     () -> new AreaPair(lowerEq, upper, projection(), null, new LearningLaw[] {law}));
        assertFalse(fixture(1, true).pair().staged(), "a law on an unstaged pair is accepted");
    }
}
