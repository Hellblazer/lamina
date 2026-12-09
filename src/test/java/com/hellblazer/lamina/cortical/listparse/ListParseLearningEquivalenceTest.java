// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.OneStepEquivalence;
import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.dynamics.ListParseMaskingField;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestReporter;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Equivalence of the kit's learning laws with the legacy oracle, one step from the same state (RDR-099 Phase 1
 * Step 4, lamina-fs7.8): G08 eq 6 ({@code InstarLaw}) and eq 8 ({@code OutstarLaw}) on {@link ListParseKitCircuit}
 * against {@link ListParseMaskingField#step}. This is an equivalence check. The fidelity anchors, the analytical
 * fixed points and the printed values, are the Phase 1 Step 1 solver tests ({@code InstarLawTest},
 * {@code OutstarLawTest}); agreement with a legacy class does not replace them. This test is deleted or rewritten in
 * Phase 4, when the legacy classes go.
 *
 * <p>Both sides start from the same activities {@code X, Y, C} and the same weights, and take one step. The kit's
 * law stage reads the slabs between phase A and phase B, so it sees the state before the step, as the legacy
 * simultaneous (Jacobi) update does. The kit's weights after the step are read as the exact value {@code hi - lo}.
 * The criterion is the RDR's, 2 ulps of the legacy float or 1e-6 ({@link OneStepEquivalence}); the margin of each run
 * is published to the test report. The legacy computes {@code (a gate (...)) dt} and the kit {@code dt a g (...)}, so
 * the two differ in operation order and agree to rounding, not bit for bit.
 *
 * <p><b>Eq 8 (M).</b> The legacy updates M over every item, {@code dM_ji = a2 f2(C_j) (Y_i - M_ji)}; the kit's outstar
 * does the same over the dense M, held {@code [item][chunk]} on the kit. The two agree.
 *
 * <p><b>Eq 6 (W), the surround.</b> The printed eq 6 sums {@code X_k} over every item {@code k != i}, and the kit
 * does ({@code InstarLaw}, owner decision 2026-12-09). The legacy class reads it two ways. With
 * {@link ListParseMaskingField.Params#surroundAllItems()} on, it sums over every item, as printed, and the kit
 * agrees with it. With it off, which is {@link ListParseMaskingField.Params#published()}, it sums only over the
 * items chunk j is connected to (its own taps), so {@code others_i = sum_{k in J, k != i} X_k}. That reading differs
 * from print, and the kit is not bent toward it: for the legacy default the test asserts that the kit's weight minus
 * the legacy's equals the term the printed sum adds, {@code dt a1 f2(C_j) (-h1 W_ij) sum_{k not in J} X_k}, per tap,
 * and that this term is well above the tolerance wherever an active item lies outside the chunk, so the rest of the
 * step is shown to match and the difference is shown to be the whole difference.
 *
 * <p>The gate is f2 on {@code [C]+} on both sides ({@code rectifyF2} defaults on; the kit's signal is rectified), so a
 * negative C shuts it on both.
 */
class ListParseLearningEquivalenceTest {

    static final int ITEMS = 5;
    static final float DT = 0.1f; // engineering: with f2 near 1 the step moves W and M by about 1e-2 to 1e-1, far above half an ulp
    /** Item activities X, in (0, 1): layer 4 is never negative. */
    static final float[] X = {.31f, .07f, .52f, .18f, .44f};
    /** Copy activities Y. */
    static final float[] Y = {.22f, .60f, .05f, .90f, .40f};

    /** A chunk set and the chunk activities C to start from; a shut gate (C <= 0) is in each. */
    record Field(String name, int[][] chunks, float[] c) {}

    static final Field PREFIXES = new Field("prefixes", prefixes(ITEMS), new float[] {2e-5f, 1e-5f, -.2f, .3f, 5e-5f});
    static final Field SCATTERED = new Field("scattered",
                                             new int[][] {{1, 3}, {0, 2, 4}, {2}, {0, 1, 2, 3, 4}, {4, 0}},
                                             new float[] {1e-5f, 3e-5f, 0f, 2e-5f, .1f});

    static int[][] prefixes(int n) {
        int[][] c = new int[n][];
        for (int k = 0; k < n; k++) {
            c[k] = new int[k + 1];
            for (int i = 0; i <= k; i++) {
                c[k][i] = i;
            }
        }
        return c;
    }

    /** Both sides' starting state: the description's W on the chunk's items and its M, distinct per tap. */
    record Start(ListParseDescription d, float[] legacyW, float[] legacyM) {}

    static Start start(Field f, ListParseParams kit) {
        int nc = f.chunks().length;
        Random rng = new Random(20261209L);
        float[] w = new float[ITEMS * nc];
        float[] m = new float[nc * ITEMS];
        for (int j = 0; j < nc; j++) {
            for (int i : f.chunks()[j]) {
                w[i * nc + j] = .05f + .9f * rng.nextFloat(); // engineering: any nonzero W in (0, 1)
            }
            for (int i = 0; i < ITEMS; i++) {
                m[j * ITEMS + i] = .05f + .9f * rng.nextFloat(); // engineering: any nonzero M in (0, 1)
            }
        }
        var d = new ListParseDescription(ITEMS, f.chunks(), w, m, kit);
        float[] lw = new float[nc * ITEMS];
        for (int j = 0; j < nc; j++) {
            for (int i = 0; i < ITEMS; i++) {
                lw[j * ITEMS + i] = w[i * nc + j];
            }
        }
        return new Start(d, lw, m.clone());
    }

    /** The kit circuit after one step from the state, learning compensated. */
    static ListParseKitCircuit kitStep(Start s, Field f) {
        var kit = new ListParseKitCircuit(s.d(), 1, Precision.COMPENSATED);
        int nc = f.chunks().length;
        float[] state = new float[kit.memberState()];
        System.arraycopy(X, 0, state, 0, ITEMS);
        System.arraycopy(Y, 0, state, ITEMS, ITEMS);
        System.arraycopy(f.c(), 0, state, 2 * ITEMS, nc);
        kit.load(0, state);
        kit.step(DT);
        return kit;
    }

    /** The legacy field with the same chunks, activities and weights, after one step. */
    static ListParseMaskingField legacyStep(Start s, Field f, ListParseMaskingField.Params params) {
        var legacy = new ListParseMaskingField(ITEMS, f.chunks(), params);
        System.arraycopy(f.c(), 0, legacy.c(), 0, f.chunks().length);
        System.arraycopy(s.legacyW(), 0, legacy.w(), 0, legacy.w().length);
        System.arraycopy(s.legacyM(), 0, legacy.m(), 0, legacy.m().length);
        legacy.step(X, Y, DT);
        return legacy;
    }

    static boolean open(ListParseMaskingField legacy, Field f, int j) {
        return legacy.f2(f.c()[j]) > 0f;
    }

    // ---------------------------------------------------------------- eq 8

    @Test
    void eq8OutstarMatchesTheLegacyOverEveryItemOnPrefixes(TestReporter out) {
        eq8(PREFIXES, out);
    }

    @Test
    void eq8OutstarMatchesTheLegacyOverEveryItemOnScatteredChunks(TestReporter out) {
        eq8(SCATTERED, out);
    }

    private static void eq8(Field f, TestReporter out) {
        var s = start(f, ListParseParams.published());
        var kit = kitStep(s, f);
        var legacy = legacyStep(s, f, ListParseMaskingField.Params.published());
        var eq = new OneStepEquivalence("G08 eq 8 " + f.name());
        int nc = f.chunks().length;
        var outstar = kit.outstar();
        for (int j = 0; j < nc; j++) {
            for (int i = 0; i < ITEMS; i++) {
                eq.compare(outstar.exact(i * nc + j), legacy.m()[j * ITEMS + i], s.legacyM()[j * ITEMS + i]);
            }
        }
        out.publishEntry("equivalence", eq.report());
        assertEquals(0, eq.failures(), eq.report());
        assertEquals(nc * ITEMS, eq.taps());
        int open = 0;
        for (int j = 0; j < nc; j++) {
            if (open(legacy, f, j)) {
                open++;
            }
        }
        assertTrue(open > 0 && open < nc, "the fixture has open and shut gates");
        assertEquals(open * ITEMS, eq.moved(), "M moved on exactly the open chunks' items: " + eq.report());
        assertEquals(0, eq.beyondUlps(), "every tap within 2 ulps, not on the 1e-6 bound: " + eq.report());
        assertTrue(eq.minMovement() > 1e-4, "the step is far above the tolerance, not trivially satisfied: " + eq.report());
    }

    // ---------------------------------------------------------------- eq 6, the printed sum

    @Test
    void eq6InstarMatchesTheLegacyWithTheAllItemsSurroundOnPrefixes(TestReporter out) {
        eq6AllItems(PREFIXES, out);
    }

    @Test
    void eq6InstarMatchesTheLegacyWithTheAllItemsSurroundOnScatteredChunks(TestReporter out) {
        eq6AllItems(SCATTERED, out);
    }

    private static void eq6AllItems(Field f, TestReporter out) {
        var s = start(f, ListParseParams.published());
        var kit = kitStep(s, f);
        var legacy = legacyStep(s, f, ListParseMaskingField.Params.published().withSurroundAllItems(true));
        var eq = new OneStepEquivalence("G08 eq 6 all-items surround " + f.name());
        var instar = kit.instar();
        var w = instar.weights();
        int taps = 0;
        for (int j = 0; j < f.chunks().length; j++) {
            for (int p = w.start()[j]; p < w.start()[j + 1]; p++) {
                int i = w.column()[p];
                eq.compare(instar.exact(p), legacy.w()[j * ITEMS + i], s.legacyW()[j * ITEMS + i]);
                taps++;
            }
        }
        out.publishEntry("equivalence", eq.report());
        assertEquals(0, eq.failures(), eq.report());
        assertEquals(taps, eq.taps());
        assertEquals(opentaps(legacy, f), eq.moved(), "W moved on exactly the open chunks' taps: " + eq.report());
        assertEquals(0, eq.beyondUlps(), "every tap within 2 ulps, not on the 1e-6 bound: " + eq.report());
        assertTrue(eq.significant() > .9 * eq.moved(),
                   "the step exceeds the 1e-6 bound at nine in ten moved taps: " + eq.report());
    }

    // ---------------------------------------------------------------- eq 6, the legacy default (own items)

    @Test
    void eq6InstarDiffersFromTheLegacyOwnItemsSurroundByExactlyTheTermThePrintedSumAddsOnPrefixes(TestReporter out) {
        eq6OwnItems(PREFIXES, out);
    }

    @Test
    void eq6InstarDiffersFromTheLegacyOwnItemsSurroundByExactlyTheTermThePrintedSumAddsOnScatteredChunks(
    TestReporter out) {
        eq6OwnItems(SCATTERED, out);
    }

    /**
     * Legacy default (own-items surround): per tap, kit - legacy = {@code dt a1 f2(C_j) (-h1 W_ij) (sum_all X -
     * sum_{k in J} X)}, the term the printed sum adds. W_ij is the weight before the step.
     */
    private static void eq6OwnItems(Field f, TestReporter out) {
        var params = ListParseParams.published();
        var s = start(f, params);
        var kit = kitStep(s, f);
        var legacy = legacyStep(s, f, ListParseMaskingField.Params.published());
        var lp = ListParseMaskingField.Params.published();
        var eq = new OneStepEquivalence("G08 eq 6 kit - legacy own-items = added term " + f.name());
        var instar = kit.instar();
        var w = instar.weights();
        double all = 0;
        for (float x : X) {
            all += x;
        }
        int outside = 0, equalTaps = 0;
        double minTerm = Double.POSITIVE_INFINITY;
        for (int j = 0; j < f.chunks().length; j++) {
            double own = 0;
            for (int i : f.chunks()[j]) {
                own += X[i];
            }
            double gate = legacy.f2(f.c()[j]);
            for (int p = w.start()[j]; p < w.start()[j + 1]; p++) {
                int i = w.column()[p];
                double before = s.legacyW()[j * ITEMS + i];
                double term = DT * lp.a1() * gate * (-lp.h1() * before * (all - own));
                float legacyW = legacy.w()[j * ITEMS + i];
                // the legacy float plus the added term, which the kit's exact value has to reach
                eq.compare(instar.exact(p), (float) (legacyW + term), s.legacyW()[j * ITEMS + i]);
                if (all - own > 0 && gate > 0) {
                    outside++;
                    minTerm = Math.min(minTerm, Math.abs(term));
                    assertTrue(Math.abs(instar.exact(p) - legacyW) > 100 * OneStepEquivalence.ABSOLUTE,
                               "the legacy own-items step is not the kit's step at chunk " + j + " item " + i);
                } else {
                    equalTaps++;
                    assertTrue(OneStepEquivalence.agrees(instar.exact(p), legacyW),
                               "no outside mass or a shut gate: the two steps are one step at chunk " + j + " item " + i);
                }
            }
        }
        out.publishEntry("equivalence", eq.report() + "; taps with an added term " + outside + " (min |term| " + minTerm
                                        + "), taps without " + equalTaps);
        assertEquals(0, eq.failures(), eq.report());
        assertTrue(outside > 0 && equalTaps > 0, "the fixture has taps with and without the added term");
        assertTrue(minTerm > 1e-3, "the added term is far above the tolerance: " + minTerm);
    }

    static int opentaps(ListParseMaskingField legacy, Field f) {
        int n = 0;
        for (int j = 0; j < f.chunks().length; j++) {
            if (open(legacy, f, j)) {
                n += f.chunks()[j].length;
            }
        }
        return n;
    }

    // ---------------------------------------------------------------- shut gates

    @Test
    void aShutGateLeavesTheKitWeightsAndTheirCompensationUntouched() {
        var f = PREFIXES;
        var s = start(f, ListParseParams.published());
        var kit = kitStep(s, f);
        int shut = 2; // C = -.2: f2 on [C]+ is 0
        var w = kit.instar().weights();
        for (int p = w.start()[shut]; p < w.start()[shut + 1]; p++) {
            assertEquals(s.legacyW()[shut * ITEMS + w.column()[p]], w.value()[p], "hi untouched at tap " + p);
            assertEquals(0f, kit.instar().lo(p), "lo untouched at tap " + p);
        }
        int nc = f.chunks().length;
        for (int i = 0; i < ITEMS; i++) {
            assertEquals(s.legacyM()[shut * ITEMS + i], kit.outstar().exact(i * nc + shut), "M untouched at item " + i);
        }
    }
}
