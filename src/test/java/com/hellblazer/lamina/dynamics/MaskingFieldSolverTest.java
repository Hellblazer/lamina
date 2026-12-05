// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import com.hellblazer.lamina.dynamics.fidelity.MaskingFieldEq6;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Solver tests for {@link MaskingField} — K&amp;G 2014 Eq(6)-(10), (12), RDR-084 / ART-gc9h.
 *
 * <p>Every test drives the production class (RDR-031). The reference right-hand side in
 * {@link MaskingFieldEq6} is double precision and shares no code with the class. The hand-computed
 * cases carry their arithmetic in comments; the numbers were worked out on paper from the printed
 * equations, then checked against the class, not read off it.
 *
 * <p>Hand field used below: items {0,1}; chunk 0 codes {0} with weight 1; chunk 1 codes {0,1} with
 * weights (0.6, 0.4). Item activities {@code x = (0.2, 0.1)}, gates {@code Z = 1}, activities
 * {@code c = (0.5, 0.3)}, parameters published with {@code E = F = L = H = 1}, time scale 4.
 */
class MaskingFieldSolverTest {

    private static final MaskingField.Params PUBLISHED = MaskingField.Params.published();

    private static MaskingField handField(MaskingField.Params p) {
        return new MaskingField(2, new int[][]{{0}, {0, 1}}, new float[][]{{1f}, {0.6f, 0.4f}}, p);
    }

    /** dc_j/dt as the production step reports it: one Euler step, then (after - before)/dt. */
    private static float[] derivative(MaskingField f, float[] x, float dt) {
        var before = f.c().clone();
        f.step(x, dt);
        var d = new float[before.length];
        for (int j = 0; j < d.length; j++) d[j] = (f.c()[j] - before[j]) / dt;
        return d;
    }

    // ------------------------------------------------------------------ term by term, by hand

    @Test
    @DisplayName("Eq(6) by hand: dc/dt on the two-chunk field equals the paper arithmetic")
    void eq6_byHand() {
        var f = handField(PUBLISHED);
        f.c()[0] = 0.5f;
        f.c()[1] = 0.3f;
        // chunk 0 ({0}, |J|=1):
        //   bu = 0.2*1 = 0.2 ; ff = 0.2 (item 1 has no weight to chunk 0)
        //   f(0.5) = 0.25/(0.25+0.5625) = 0.307692 ; g(0.5) = 0.25/1.25 = 0.2 ; g(0.3) = 0.09/1.09 = 0.082569
        //   denominator = |K0|(1+|K0∩J0|) + |K1|(1+|K1∩J0|) = 1*2 + 2*2 = 6
        //   lateral = (0.2*1*2 + 0.082569*2*2)/6 = 0.730275/6 = 0.121713
        //   exc = 3*0.2 + 30*1*0.307692 = 9.830769 ; (1-c)*exc = 4.915385
        //   inh = E(c+F)(L ff + H lateral) = 1.5*(0.2+0.121713) = 0.482569
        //   dc0/dt = (-0.5*0.5 + 4.915385 - 0.482569)/4 = 1.045704
        // chunk 1 ({0,1}, |J|=2):
        //   bu = 0.2*0.6 + 0.1*0.4 = 0.16 ; f(0.3) = 0.09/0.6525 = 0.137931
        //   denominator = 1*(1+1) + 2*(1+2) = 8 ; lateral = (0.2*1*2 + 0.082569*2*3)/8 = 0.895413/8 = 0.111927
        //   exc = 3*0.16 + 30*2*0.137931 = 8.755862 ; (1-c)*exc = 6.129103
        //   inh = 1.3*(0.16+0.111927) = 0.353505
        //   dc1/dt = (-0.5*0.3 + 6.129103 - 0.353505)/4 = 1.406400
        var d = derivative(f, new float[]{0.2f, 0.1f}, 0.01f);
        assertEquals(1.045704f, d[0], 1e-4f);
        assertEquals(1.406400f, d[1], 1e-4f);
        assertEquals(6f, f.denominator(0), 0f);
        assertEquals(8f, f.denominator(1), 0f);
    }

    @Test
    @DisplayName("Eq(7) by hand: dZ/dt = eps(1-Z) - Z(lambda x + mu x^2)")
    void eq7_byHand() {
        var f = handField(PUBLISHED);
        var z0 = f.z().clone();
        f.step(new float[]{0.2f, 0.1f}, 0.01f);
        // Z = 1: dZ0/dt = 0.01*0 - 1*(0.1*0.2 + 3*0.04) = -0.14 ; dZ1/dt = -(0.1*0.1 + 3*0.01) = -0.04
        assertEquals(-0.14f, (f.z()[0] - z0[0]) / 0.01f, 1e-4f);
        assertEquals(-0.04f, (f.z()[1] - z0[1]) / 0.01f, 1e-4f);
    }

    @Test
    @DisplayName("Eq(7): the gate relaxes to eps/(eps + lambda x + mu x^2) under constant activity")
    void eq7_equilibrium() {
        var f = handField(PUBLISHED);
        var x = new float[]{0.5f, 0f};
        for (int s = 0; s < 4000; s++) f.step(x, 0.01f);
        float expected = 0.01f / (0.01f + 0.1f * 0.5f + 3f * 0.25f);  // 0.0123457
        assertEquals(expected, f.z()[0], 1e-4f);
        assertEquals(1f, f.z()[1], 1e-6f, "an unstimulated gate stays at 1");
    }

    @Test
    @DisplayName("Self-inclusion: a lone chunk inhibits itself through the recurrent sum (k = j is in both sums)")
    void selfInclusion() {
        var f = new MaskingField(1, new int[][]{{0}}, new float[][]{{1f}}, PUBLISHED);
        f.c()[0] = 0.6f;
        // x = 0. denominator = |J|(1+|J∩J|) = 2 and numerator = g(c)*1*2, so lateral = g(0.6) = 0.264706
        //   dc/dt = (-0.5*0.6 + 0.4*30*f(0.6) - 1.6*g(0.6))/4 = (-0.3 + 4.682927 - 0.423529)/4 = 0.989849
        // A self-excluding sum would have lateral = 0 and give (-0.3 + 4.682927)/4 = 1.095732.
        var d = derivative(f, new float[]{0f}, 0.01f);
        assertEquals(0.989849f, d[0], 1e-4f);
        assertTrue(Math.abs(d[0] - 1.095732f) > 0.05f, "must differ from the self-excluded value");
    }

    @Test
    @DisplayName("Fixed denominator: inactive chunks still count in the normalization")
    void fixedDenominator() {
        var f = handField(PUBLISHED);
        f.c()[0] = 0.5f;
        f.c()[1] = 0f;               // chunk 1 is silent: g(0) = 0
        // numerator for chunk 0 = 0.2*1*2 = 0.4 ; the denominator stays 6 (not 2 over the active set)
        //   lateral = 0.4/6 = 0.066667 ; dc0/dt = (-0.25 + 0.5*30*0.307692 - 1.5*0.066667)/4 = 1.066346
        // an active-set denominator would give lateral 0.2 and dc0/dt = 1.016346
        var d = derivative(f, new float[]{0f, 0f}, 0.01f);
        assertEquals(1.066346f, d[0], 1e-4f);
        assertEquals(6f, f.denominator(0), 0f);
        // and the denominator does not move with activity
        f.c()[1] = 0.9f;
        f.step(new float[]{0f, 0f}, 0.01f);
        assertEquals(6f, f.denominator(0), 0f);
        assertEquals(8f, f.denominator(1), 0f);
    }

    @Test
    @DisplayName("Feedforward off-surround is an unrestricted sum over all items, shunted by E(c+F)")
    void feedforwardOffSurround() {
        // chunk {0} carries a weight on item 1 as well (as learning would leave it): the excitatory sum
        // is restricted to J = {0}, the feedforward off-surround is not.
        var f = new MaskingField(2, new int[][]{{0}}, new float[][]{{1f}}, PUBLISHED);
        f.w()[1] = 0.5f;                       // W_{1,0}
        f.c()[0] = 0f;
        // x = (0.2, 0.1): bu = 0.2 ; ff = 0.2 + 0.1*0.5 = 0.25 ; c = 0 so f = g = 0, lateral = 0
        //   dc/dt = (0 + 1*(3*0.2) - 1*(0+1)*(1*0.25))/4 = (0.6 - 0.25)/4 = 0.0875
        var d = derivative(f, new float[]{0.2f, 0.1f}, 0.01f);
        assertEquals(0.0875f, d[0], 1e-5f);
    }

    @Test
    @DisplayName("f and g are distinct sigmoids: f half-max 0.75 (Eq 9), g half-max 1.0 (Eq 10), g0 > f0")
    void signalFunctions() {
        var f = handField(PUBLISHED);
        assertEquals(0.5f, f.f(0.75f), 1e-6f);
        assertEquals(0.5f, f.g(1.0f), 1e-6f);
        assertEquals(0.64f, f.f(1.0f), 1e-6f);
        assertEquals(0.36f, f.g(0.75f), 1e-6f);
        for (float w : new float[]{0.1f, 0.4f, 0.75f, 1f, 2f}) assertTrue(f.f(w) > f.g(w), "f > g at " + w);
        assertEquals(0f, f.f(0f), 0f);
        // as printed the signals are even in c; the rectified reading is a parameter
        assertEquals(f.f(0.5f), f.f(-0.5f), 0f);
        var r = handField(PUBLISHED.withRectifiedSignals(true));
        assertEquals(0f, r.f(-0.5f), 0f);
        assertEquals(0f, r.g(-0.5f), 0f);
        assertEquals(f.f(0.5f), r.f(0.5f), 0f);
    }

    // ------------------------------------------------------------------ Eq(8)

    @Test
    @DisplayName("Eq(8): p_|J| = p sqrt((|J|+1)/(|J|-1)), p = 3/(10 sqrt 3); weights sum to 1 with r >= 0")
    void eq8_weights() {
        assertEquals(0.17320508f, MaskingField.P, 1e-7f);
        assertEquals(0.3f, MaskingField.fluctuationCoefficient(2), 1e-6f);              // p*sqrt(3)
        assertEquals(0.24494897f, MaskingField.fluctuationCoefficient(3), 1e-6f);       // p*sqrt(2)
        assertEquals(0.2236068f, MaskingField.fluctuationCoefficient(4), 1e-6f);        // p*sqrt(5/3)
        assertThrows(IllegalArgumentException.class, () -> MaskingField.fluctuationCoefficient(1));

        var rng = new Random(20260805L);
        for (int n = 2; n <= 8; n++) {
            var r = MaskingField.noiseVector(n, rng);
            float rs = 0;
            for (float v : r) { assertTrue(v >= 0f); rs += v; }
            assertEquals(1f, rs, 1e-6f, "r sums to 1 at |J|=" + n);

            var w = MaskingField.eq8Weights(r);
            float pj = MaskingField.fluctuationCoefficient(n);
            float ws = 0;
            for (int i = 0; i < n; i++) {
                ws += w[i];
                // invert Eq(8): r_ij = (W_ij - (1/|J|)(1-p_|J|)) / p_|J|
                assertEquals(r[i], (w[i] - (1f / n) * (1f - pj)) / pj, 1e-5f, "r_ij recovered at |J|=" + n);
            }
            assertEquals(1f, ws, 1e-6f, "sum of weights is 1 at |J|=" + n);
        }
        assertArrayEquals(new float[]{1f}, MaskingField.eq8Weights(new float[]{1f}), 0f);
    }

    @Test
    @DisplayName("The published fields: 64 chunks (4 items), 205 (5 items); every chunk's weights sum to 1")
    void publishedFieldGeometry() {
        var f4 = MaskingField.allSequences(4, 4, PUBLISHED, 1L);
        var f5 = MaskingField.allSequences(5, 4, PUBLISHED, 1L);
        assertEquals(64, f4.getChunkCount());
        assertEquals(205, f5.getChunkCount());
        for (var f : new MaskingField[]{f4, f5}) {
            for (int j = 0; j < f.getChunkCount(); j++) {
                float s = 0;
                for (int i = 0; i < f.getItemCount(); i++) s += f.weight(i, j);
                assertEquals(1f, s, 1e-5f, "chunk " + j);
                for (int i = 0; i < f.getItemCount(); i++) {
                    boolean member = false;
                    for (int m : f.chunkItems(j)) member |= (m == i);
                    if (!member) assertEquals(0f, f.weight(i, j), 0f, "no synapse outside the chunk");
                }
            }
        }
        // the |J|! orderings of one item set carry the |J|! permutations of the noise vector
        var seen = new HashSet<String>();
        for (int j = 0; j < f4.getChunkCount(); j++) {
            var items = f4.chunkItems(j);
            if (items.length != 3) continue;
            var sorted = items.clone();
            java.util.Arrays.sort(sorted);
            if (sorted[0] != 0 || sorted[1] != 1 || sorted[2] != 2) continue;
            seen.add(String.format("%.6f/%.6f/%.6f", f4.weight(0, j), f4.weight(1, j), f4.weight(2, j)));
        }
        assertEquals(6, seen.size(), "3! distinct weight patterns over the set {0,1,2}");
    }

    @Test
    @DisplayName("Chunks at non-zero start positions ([2,6) and [3,6)) are expressible and overlap by items")
    void nonZeroStartPositions() {
        var f = new MaskingField(6, new int[][]{{2, 3, 4, 5}, {3, 4, 5}},
                                 new float[][]{MaskingField.eq8Weights(new float[]{.25f, .25f, .25f, .25f}),
                                               MaskingField.eq8Weights(new float[]{1f / 3, 1f / 3, 1f / 3})}, PUBLISHED);
        assertEquals(3, f.overlap(0, 1));
        assertEquals(4, f.overlap(0, 0));
        // denominator of [2,6): 4*(1+4) + 3*(1+3) = 32 ; of [3,6): 4*(1+3) + 3*(1+3) = 28
        assertEquals(32f, f.denominator(0), 0f);
        assertEquals(28f, f.denominator(1), 0f);
        assertEquals(0f, f.weight(0, 0), 0f);
        assertEquals(0f, f.weight(2, 1), 0f);
    }

    // ------------------------------------------------------------------ A0: finite-difference fidelity

    @Test
    @DisplayName("A0: step() matches the analytic Eq(6)/(7) RHS at published parameters (E=F=L=H=1)")
    void a0_published() {
        var field = MaskingField.allSequences(4, 3, PUBLISHED, 7L);
        int nc = field.getChunkCount();
        var ref = new MaskingFieldEq6(4, chunks(field), PUBLISHED, false);
        var samples = MaskingFieldEq6.samples(field, 20260805L, 25);
        var report = OdeFidelityChecker.check(MaskingFieldEq6.subject(field, false), ref, samples);
        System.out.println("[A0] MaskingField published, " + nc + " chunks: " + report.summary());
        assertTrue(report.passed(), report.summary());
        assertEquals(25 * (nc + 4 + nc * 4), report.components(), "every state component was examined");
    }

    @Test
    @DisplayName("A0: every parameter is live — E, F, L, H, time scale, rectification each match their own RHS, and not the others'")
    void a0_parameterRegimes() {
        var variants = new MaskingField.Params[]{
                PUBLISHED.withEFLH(0.7f, 0.4f, 1.3f, 2.1f),
                PUBLISHED.withTimeScale(1f),
                PUBLISHED.withRectifiedSignals(true),
        };
        for (var p : variants) {
            var field = MaskingField.allSequences(4, 3, p, 11L);
            var samples = MaskingFieldEq6.samples(field, 5L, 20);
            var own = OdeFidelityChecker.check(MaskingFieldEq6.subject(field, false),
                                               new MaskingFieldEq6(4, chunks(field), p, false), samples);
            assertTrue(own.passed(), p + ": " + own.summary());
            var other = OdeFidelityChecker.check(MaskingFieldEq6.subject(field, false),
                                                 new MaskingFieldEq6(4, chunks(field), PUBLISHED, false), samples);
            assertFalse(other.passed(), p + " must differ from the published-parameter equation");
        }
    }

    @Test
    @DisplayName("A0 negative controls: g0 = f0 (one sigmoid for both) and a changed H are detected")
    void a0_negativeControls() {
        var field = MaskingField.allSequences(4, 3, PUBLISHED, 3L);
        var samples = MaskingFieldEq6.samples(field, 9L, 20);
        var oneSigmoid = new MaskingField.Params(0.5f, 3f, 30f, 1f, 1f, 1f, 1f, 0.01f, 0.1f, 3f, 0.001f,
                                                 0.75f, 0.75f, 4f, false);
        assertFalse(OdeFidelityChecker.check(MaskingFieldEq6.subject(field, false),
                                             new MaskingFieldEq6(4, chunks(field), oneSigmoid, false), samples).passed(),
                    "f used where g belongs must be caught");
        assertFalse(OdeFidelityChecker.check(MaskingFieldEq6.subject(field, false),
                                             new MaskingFieldEq6(4, chunks(field), PUBLISHED.withEFLH(1f, 1f, 1f, 2f), false),
                                             samples).passed(), "a different H must be caught");
    }

    @Test
    @DisplayName("A0: learning on — step() also matches Eq(12) for the weights; learning off leaves W bit-identical")
    void a0_learning() {
        var field = MaskingField.allSequences(4, 3, PUBLISHED, 13L);
        var samples = MaskingFieldEq6.samples(field, 21L, 15);
        // dt = 0.5, not the default 0.05: W components near 1 have an FP32 half-ulp of 6e-8, which a 0.05
        // quotient turns into 1.2e-6 and exceeds the checker's 1e-6 absolute floor for the tiny dW/dt (alpha = 0.001).
        // The production map is one exact Euler step, so a larger dt costs nothing in accuracy.
        var on = OdeFidelityChecker.check(MaskingFieldEq6.subject(field, true),
                                          new MaskingFieldEq6(4, chunks(field), PUBLISHED, true), samples, 0.5f);
        System.out.println("[A0] MaskingField learning on: " + on.summary());
        assertTrue(on.passed(), on.summary());
        // the reference with learning disabled must NOT match a learning subject: Eq(12) is live
        assertFalse(OdeFidelityChecker.check(MaskingFieldEq6.subject(field, true),
                                             new MaskingFieldEq6(4, chunks(field), PUBLISHED, false), samples, 0.5f).passed());

        var f = handField(PUBLISHED);
        var w0 = f.w().clone();
        f.c()[0] = 0.9f;
        f.step(new float[]{0.2f, 0.1f}, 0.01f);
        assertArrayEquals(w0, f.w(), 0f, "learning is off by default");
    }

    @Test
    @DisplayName("Eq(12) by hand: dW_ij/dt = alpha f(c_j)[(1-W_ij) x_i - W_ij sum_{k!=i} x_k]")
    void eq12_byHand() {
        var f = handField(PUBLISHED);
        f.setLearning(true);
        f.c()[1] = 0.3f;
        var w0 = f.w().clone();
        f.step(new float[]{0.2f, 0.1f}, 1f);
        // chunk 1: f(0.3) = 0.137931 ; W_01 = 0.6 : 0.001*0.137931*((0.4)*0.2 - 0.6*0.1) = 0.001*0.137931*0.02 = 2.7586e-6
        //                                W_11 = 0.4 : 0.001*0.137931*((0.6)*0.1 - 0.4*0.2) = 0.001*0.137931*(-0.02) = -2.7586e-6
        assertEquals(2.7586e-6f, f.weight(0, 1) - w0[1 * 2 + 0], 1e-7f);
        assertEquals(-2.7586e-6f, f.weight(1, 1) - w0[1 * 2 + 1], 1e-7f);
        // chunk 0 at c = 0: f(0) = 0, so nothing learns
        assertEquals(w0[0], f.weight(0, 0), 0f);
    }

    private static int[][] chunks(MaskingField f) {
        var out = new int[f.getChunkCount()][];
        for (int j = 0; j < out.length; j++) out[j] = f.chunkItems(j);
        return out;
    }
}
