// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.cortical.pathway.SparseRows;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-fs7.22: the analytic states, the sampling plan and its intervals, and the learning rate as a parameter
 * (engineering departure, RDR-100; the default stays the printed .001), on the probe's 4-item field (64 chunks).
 */
class Kg14CapabilityStatesTest {

    static final Kg14Description FIELD = Kg14Fixture.field(5, 4);

    static double[][] uniformTargets(Kg14Description d) {
        SparseRows rows = Kg14Capability.layout(d);
        double[][] t = new double[d.chunkCount()][d.items()];
        for (int j = 0; j < d.chunkCount(); j++) {
            int n = rows.start()[j + 1] - rows.start()[j];
            for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                t[j][rows.column()[p]] = 1.0 / n;
            }
        }
        return t;
    }

    @Test
    void wilsonIntervals() {
        var none = Kg14CapabilityStates.wilson(0, 10);
        assertEquals(0.0, none.lo(), 1e-12);
        assertEquals(0.2775, none.hi(), 1e-3);
        var all = Kg14CapabilityStates.wilson(600, 600);
        assertEquals(1.0, all.hi(), 1e-12);
        assertEquals(0.9936, all.lo(), 1e-3);
        var half = Kg14CapabilityStates.wilson(50, 100);
        assertEquals(0.4038, half.lo(), 1e-3);
        assertEquals(0.5962, half.hi(), 1e-3);
        assertTrue(Kg14CapabilityStates.wilson(500, 600).below(Kg14CapabilityStates.wilson(600, 600)));
        assertFalse(Kg14CapabilityStates.wilson(595, 600).below(Kg14CapabilityStates.wilson(600, 600)), "overlapping intervals are not different");
    }

    @Test
    void wilsonMatchesLegacyBits() {
        double z = 1.96, z2 = z * z;
        for (int n : new int[] {1, 5, 73, 205, 600, 10_000}) {
            for (int k : new int[] {0, n / 2, n - 1, n}) {
                double p = (double) k / n;
                double centre = (p + z2 / (2 * n)) / (1 + z2 / n);
                double half = z * Math.sqrt(p * (1 - p) / n + z2 / (4.0 * n * n)) / (1 + z2 / n);
                var actual = Kg14CapabilityStates.wilson(k, n);
                assertEquals(k, actual.k());
                assertEquals(n, actual.n());
                assertEquals(Double.doubleToRawLongBits(Math.max(0, centre - half)), Double.doubleToRawLongBits(actual.lo()),
                             "lower bound for " + k + "/" + n);
                assertEquals(Double.doubleToRawLongBits(Math.min(1, centre + half)), Double.doubleToRawLongBits(actual.hi()),
                             "upper bound for " + k + "/" + n);
            }
        }
        var empty = Kg14CapabilityStates.wilson(0, 0);
        assertTrue(Double.isNaN(empty.p()));
        assertTrue(Double.isNaN(empty.lo()));
        assertTrue(Double.isNaN(empty.hi()));
    }

    @Test
    void noiseAmplitudesMatchTheLegacyStream() {
        int[][] lists = {{1, 2, 3}, {}, {3, 2}};
        for (long seed : new long[] {0, 11, Long.MAX_VALUE}) {
            for (int levelIndex : new int[] {0, 2}) {
                for (int draw : new int[] {0, 7}) {
                    double level = 0.2;
                    var rng = new java.util.SplittableRandom(seed * 1_000_003L + levelIndex * 10_007L + draw);
                    var small = Kg14Capability.amplitudes(lists, level, seed, levelIndex, draw);
                    var large = Kg14AtScale.amplitudes(lists, level, seed, levelIndex, draw);
                    for (int b = 0; b < lists.length; b++) {
                        var expected = new float[lists[b].length];
                        for (int p = 0; p < expected.length; p++) {
                            expected[p] = (float) (1 + level * (2 * rng.nextDouble() - 1));
                        }
                        assertArrayEquals(expected, small[b]);
                        assertArrayEquals(expected, large[b]);
                    }
                }
            }
        }
    }

    @Test
    void samplingIsSeededWithoutReplacement() {
        int[] a = Kg14CapabilityStates.sampleIndices(3080, 500, 7), b = Kg14CapabilityStates.sampleIndices(3080, 500, 7);
        assertArrayEquals(a, b);
        assertEquals(500, Arrays.stream(a).distinct().count());
        assertFalse(Arrays.equals(a, Kg14CapabilityStates.sampleIndices(3080, 500, 8)));
        var ci = Kg14CapabilityStates.medianCi(new double[] {1, 2, 3, 4, 5, 6, 7, 8, 9}, 1);
        assertEquals(5.0, ci.median());
        assertTrue(ci.lo() <= 5 && ci.hi() >= 5 && ci.lo() >= 1 && ci.hi() <= 9);
    }

    @Test
    void analyticStateIsOnTheLineFromW0ToTheTarget() {
        double[][] t = uniformTargets(FIELD);
        assertArrayEquals(FIELD.w(), Kg14CapabilityStates.analytic(FIELD, t, 1.0).w(), "d = 1 is W(0)");
        var target = Kg14CapabilityStates.analytic(FIELD, t, 0.0);
        SparseRows rows = Kg14Capability.layout(FIELD);
        float[] w = target.w();
        int chunks = FIELD.chunkCount();
        for (int j = 0; j < chunks; j++) {
            for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                assertEquals(1f / FIELD.chunkSize(j), w[rows.column()[p] * chunks + j], 1e-6f, "d = 0 is the target");
            }
        }
        double[] d = Kg14Capability.dj(rows, Kg14Capability.startWeights(FIELD), Kg14Capability.startWeights(target), t);
        double[] half = Kg14Capability.dj(rows, Kg14Capability.startWeights(FIELD), Kg14Capability.startWeights(Kg14CapabilityStates.analytic(FIELD, t, 0.5)), t);
        for (int j = 0; j < chunks; j++) {
            if (FIELD.chunkSize(j) > 1) {
                assertEquals(0.0, d[j], 1e-6);
                assertEquals(0.5, half[j], 1e-6, "d_j of the state is the d it was built at");
            }
        }
        var perChunk = Kg14CapabilityStates.analytic(FIELD, t, j -> j % 2 == 0 ? 0.25 : 0.75);
        double[] dd = Kg14Capability.dj(rows, Kg14Capability.startWeights(FIELD), Kg14Capability.startWeights(perChunk), t);
        for (int j = 0; j < chunks; j++) {
            if (FIELD.chunkSize(j) > 1) {
                assertEquals(j % 2 == 0 ? 0.25 : 0.75, dd[j], 1e-6);
            }
        }
    }

    @Test
    void sampledMeasuresRunAndFailOnBadWeights() {
        var good = Kg14CapabilityStates.sample(Kg14Capability.frozen(FIELD, Kg14Capability.startWeights(FIELD)), 3, Kg14Capability.DT);
        var again = Kg14CapabilityStates.sample(Kg14Capability.frozen(FIELD, Kg14Capability.startWeights(FIELD)), 3, Kg14Capability.DT);
        assertEquals(good.order(), again.order(), "seeded");
        assertEquals(good.noise()[2], again.noise()[2]);
        assertEquals(500, good.order().n());
        assertEquals(600, good.noise()[0].n());
        assertEquals(64, good.lists());
        assertEquals(12 + 120 + 552, good.orderAllPairs());
        var bad = Kg14CapabilityStates.sample(Kg14CapabilityTest.uniformField(FIELD), 3, Kg14Capability.DT);
        assertTrue(bad.exact() < good.exact());
        assertEquals(0, bad.order().k(), "a tie is not a win");
        assertTrue(bad.order().below(good.order()));
        assertTrue(bad.noise()[0].below(good.noise()[0]), "noise measure fails on uniform weights");
        assertTrue(bad.endMargin().below(good.endMargin()), "end-of-trial margin falls on uniform weights");
        assertFalse(Kg14CapabilityStates.bar(good, bad));
        assertFalse(Kg14CapabilityStates.bar(good, good), "a state is not better than itself");
        assertTrue(Kg14CapabilityStates.bar(bad, good), "the interval rule can be met");
    }

    // ------------------------------------------------------------------------------------------ the rate

    @Test
    void theRateDefaultsToThePrintedOne() {
        var printed = new Kg14LearningProtocol.Learner(FIELD, Precision.COMPENSATED, Kg14Capability.DT);
        var explicit = new Kg14LearningProtocol.Learner(FIELD, Precision.COMPENSATED, Kg14Capability.DT, 0.001f);
        assertEquals(Kg14Params.LEARNING_RATE, printed.alpha());
        for (int k = 1; k <= 3; k++) {
            var a = printed.present(k);
            var b = explicit.present(k);
            assertArrayEquals(a.dW(), b.dW(), "bit for bit at the printed rate");
            assertArrayEquals(a.gamma(), b.gamma());
        }
        assertArrayEquals(printed.exactWeights(), explicit.exactWeights());
    }

    @Test
    void aLargerRateLearnsFasterByThatFactor() {
        var printed = new Kg14LearningProtocol.Learner(FIELD, Precision.COMPENSATED, Kg14Capability.DT);
        var fast = new Kg14LearningProtocol.Learner(FIELD, Precision.COMPENSATED, Kg14Capability.DT, 0.01f);
        var a = printed.present(30); // a 4-item chunk's own trial
        var b = fast.present(30);
        assertEquals(a.winner(), b.winner());
        assertEquals(10.0, b.gamma()[29] / a.gamma()[29], 1e-3, "gamma_j scales with alpha");
        double na = 0, nb = 0;
        for (int p = 0; p < a.dW().length; p++) {
            na += a.dW()[p] * a.dW()[p];
            nb += b.dW()[p] * b.dW()[p];
        }
        assertEquals(10.0, Math.sqrt(nb / na), 0.05, "dW is about ten times as large");
        assertEquals(0.01f, fast.alpha());
    }

    @Test
    void theRateMustBePositiveAndFinite() {
        for (float bad : new float[] {0f, -0.001f, Float.NaN, Float.POSITIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> new Kg14Circuit(FIELD, 1, Precision.COMPENSATED, bad), "alpha " + bad);
        }
        assertTrue(new Kg14Circuit(FIELD, 1, Precision.COMPENSATED, 0.01f).law() != null);
    }
}
