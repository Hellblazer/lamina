// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.OneStepEquivalence;
import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.dynamics.MaskingField;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestReporter;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Equivalence of the kit's instar law with the legacy oracle, one step from the same state (RDR-099 Phase 1 Step 4,
 * lamina-fs7.8): KG14 eq 12 ({@code InstarLaw} on {@link Kg14Circuit}) against the eq 12 term of
 * {@link MaskingField#step} with learning on. This is an equivalence check. The fidelity anchors, the analytical fixed
 * point {@code W -> x_i / sum_k x_k} (eq 13) and the gate integral, are the Phase 1 Step 1 solver tests
 * ({@code InstarLawTest}); agreement with a legacy class does not replace them. This test is deleted or rewritten in
 * Phase 4, when the legacy classes go.
 *
 * <p>Both sides start from the same item activities {@code x}, the same chunk activities {@code c} and the same
 * weights, and take one step. Only the eq 12 term is compared: the weights after the step, never {@code c}. The legacy
 * field's gains E, F, L, H are RDR-084 placeholders, and they enter only {@code dc}, so they do not enter the
 * comparison; alpha = .001 is published. The kit's weights are read as the exact value {@code hi - lo}. The criterion is
 * the RDR's, 2 ulps of the legacy float or 1e-6 ({@link OneStepEquivalence}); each run's margin is published to the
 * test report. The legacy computes {@code (alpha f (...)) dt} and the kit {@code dt alpha f (...)}, so the two agree
 * to rounding, not bit for bit.
 *
 * <p><b>The surround.</b> The legacy field's eq 12 sums {@code x_k} over every item {@code k != i}, as printed
 * (eq 13's equilibrium is {@code x_i / sum_k x_k}), and the kit's law does the same, so the step needs no allowance
 * for a difference in reading; the fixture keeps every item active, so items outside a chunk enter the sum on both
 * sides. The two differ elsewhere: the legacy also updates the weights from items outside each chunk (its unconnected
 * W starts at 0 and grows), and the kit has no such taps. Only the kit's taps, the chunk's own items, are compared;
 * the test also asserts that the legacy's unconnected weights moved, which is why they are left out.
 *
 * <p><b>The gate.</b> The kit's f is rectified ({@code Signal.hill(..., true)}); the legacy f is not by default
 * ({@link MaskingField.Params#rectifiedSignals()} off, where f is an even function of a negative c and opens the
 * gate). The comparison with a negative c therefore runs the legacy with rectification on, and the default legacy is
 * compared on c >= 0 only.
 */
class Kg14LearningEquivalenceTest {

    static final int ITEMS = 5; // 205 chunks of 1 to 4 items
    static final float DT = 0.5f; // engineering: the step the kit's Euler guard (rate dt <= 1.5) lets the circuit take on these activities; alpha f dt is then about 3e-4
    /**
     * E, F, L, H do not enter eq 12. L = H = 0 takes the lateral inhibition out of the c layer, so that the kit circuit
     * can take the step at DT without tripping its Euler guard (|rate dt| <= 1.5); the weights are what is compared.
     */
    static final Kg14Params GAINS = new Kg14Params(1f, 10f, 0f, 0f); // engineering: gains outside eq 12, see above
    /** Item activities x, all active, so the items outside each chunk enter the surround. */
    static final float[] X = {.31f, .07f, .52f, .18f, .44f};

    /** A seeded kit field and the legacy field over the same chunks and weights. */
    record Fields(Kg14Description d, MaskingField legacy, float[] c, float[] legacyBefore) {}

    /** Chunk activities c: a third at or below 0 (a shut gate, with negatives), the rest in [.9, 1). */
    static float[] chunkActivities(int nc, boolean nonNegative) {
        Random rng = new Random(9L);
        float[] c = new float[nc];
        for (int j = 0; j < nc; j++) {
            int kind = rng.nextInt(3);
            if (kind == 0) {
                c[j] = nonNegative || rng.nextBoolean() ? 0f : -.05f - .5f * rng.nextFloat();
            } else {
                c[j] = .9f + .1f * rng.nextFloat(); // f(.9) = .59: W moves by about 1e-4, and (1 - c) is small, which keeps the c layer's Euler step legal at DT
            }
        }
        return c;
    }

    static Fields fields(MaskingField.Params params, boolean nonNegative) {
        var d = Kg14Description.seeded(ITEMS, 5L, GAINS);
        int nc = d.chunkCount();
        int[][] sets = d.sets();
        float[] w = d.w();
        float[][] member = new float[nc][];
        for (int j = 0; j < nc; j++) {
            member[j] = new float[sets[j].length];
            for (int q = 0; q < sets[j].length; q++) {
                member[j][q] = w[sets[j][q] * nc + j];
            }
        }
        var legacy = new MaskingField(ITEMS, sets, member, params);
        legacy.setLearning(true);
        float[] c = chunkActivities(nc, nonNegative);
        System.arraycopy(c, 0, legacy.c(), 0, nc);
        return new Fields(d, legacy, c, legacy.w().clone());
    }

    /** The kit circuit after one step from the same state: x, y = 0, Z = 1, c. */
    static Kg14Circuit kitStep(Fields f) {
        var kit = new Kg14Circuit(f.d(), 1, Precision.COMPENSATED);
        float[] state = new float[kit.memberState()];
        System.arraycopy(X, 0, state, 0, ITEMS);
        java.util.Arrays.fill(state, 2 * ITEMS, 3 * ITEMS, 1f); // Z, which eq 12 does not read
        System.arraycopy(f.c(), 0, state, 3 * ITEMS, f.d().chunkCount());
        kit.load(0, state);
        kit.step(DT);
        return kit;
    }

    private static void compare(Fields f, MaskingField.Params params, TestReporter out, String name) {
        var kit = kitStep(f);
        f.legacy().step(X, DT);
        int nc = f.d().chunkCount();
        var eq = new OneStepEquivalence(name);
        var law = kit.law();
        var w = law.weights();
        int open = 0, openTaps = 0;
        for (int j = 0; j < nc; j++) {
            boolean gateOpen = (params.rectifiedSignals() ? Math.max(f.c()[j], 0f) : f.c()[j]) != 0f;
            if (gateOpen) {
                open++;
                openTaps += w.start()[j + 1] - w.start()[j];
            }
            for (int p = w.start()[j]; p < w.start()[j + 1]; p++) {
                int i = w.column()[p];
                eq.compare(law.exact(p), f.legacy().w()[j * ITEMS + i], f.legacyBefore()[j * ITEMS + i]);
            }
        }
        out.publishEntry("equivalence", eq.report());
        assertEquals(0, eq.failures(), eq.report());
        assertEquals(w.value().length, eq.taps());
        assertTrue(open > nc / 4 && open < nc, "the fixture has open and shut gates: " + open + " of " + nc);
        assertEquals(openTaps, eq.moved(), "W moved on exactly the open chunks' taps: " + eq.report());
        assertEquals(0, eq.beyondUlps(), "every tap within 2 ulps, not on the 1e-6 bound: " + eq.report());
        assertTrue(eq.significant() > .9 * openTaps,
                   "the step exceeds the 1e-6 bound at nine in ten open taps, so it is not trivially satisfied: "
                   + eq.report());
        // the legacy's unconnected weights (zero before) also learned; the kit has no such taps
        int unconnected = 0;
        for (int j = 0; j < nc; j++) {
            boolean[] in = new boolean[ITEMS];
            for (int i : f.d().sets()[j]) {
                in[i] = true;
            }
            for (int i = 0; i < ITEMS; i++) {
                if (!in[i] && f.legacy().w()[j * ITEMS + i] != 0f) {
                    unconnected++;
                }
            }
        }
        assertTrue(unconnected > 0, "the legacy updates items outside the chunk, which the kit has no taps for");
    }

    @Test
    void eq12MatchesTheLegacyWithRectifiedSignalsAcrossAll205Chunks(TestReporter out) {
        var params = MaskingField.Params.published().withRectifiedSignals(true);
        compare(fields(params, false), params, out, "KG14 eq 12, rectified legacy, mixed-sign c");
    }

    @Test
    void eq12MatchesTheDefaultLegacyWhereCIsNonNegative(TestReporter out) {
        var params = MaskingField.Params.published();
        compare(fields(params, true), params, out, "KG14 eq 12, default legacy, c >= 0");
    }

    @Test
    void aShutGateLeavesTheKitWeightsAndTheirCompensationUntouched() {
        var params = MaskingField.Params.published().withRectifiedSignals(true);
        var f = fields(params, false);
        var kit = kitStep(f);
        var w = kit.law().weights();
        int shut = 0;
        for (int j = 0; j < f.d().chunkCount(); j++) {
            if (f.c()[j] > 0f) {
                continue;
            }
            shut++;
            for (int p = w.start()[j]; p < w.start()[j + 1]; p++) {
                assertEquals(f.legacyBefore()[j * ITEMS + w.column()[p]], w.value()[p], "hi untouched at chunk " + j);
                assertEquals(0f, kit.law().lo(p), "lo untouched at chunk " + j);
            }
        }
        assertTrue(shut > 0, "the fixture has shut gates");
    }
}
