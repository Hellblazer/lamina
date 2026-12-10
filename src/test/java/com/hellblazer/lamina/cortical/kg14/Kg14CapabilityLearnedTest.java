// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.Kg14CapabilityStates.Interval;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-fs7.22, the learned-assignment test: the random field, the assignment arithmetic, the score and each of its measures failing
 * on a bad field, the bar's four conditions failing one at a time, and a short learning run, on the probe's 4-item field (64 chunks).
 */
class Kg14CapabilityLearnedTest {

    static final Kg14Description STRUCTURED = Kg14Fixture.field(5, 4);
    static Kg14CapabilityLearned.Score good;

    @BeforeAll
    static void scoreStructured() {
        good = Kg14CapabilityLearned.score(STRUCTURED, 5, Kg14Capability.DT);
    }

    /** Weights pulled toward 1/s by {@code lambda}: orders of a set differ by a fraction (1 - lambda) of what they did. */
    static Kg14Description blended(Kg14Description d, double lambda) {
        int chunks = d.chunkCount();
        float[] w = d.w();
        for (int j = 0; j < chunks; j++) {
            for (int i : d.sets()[j]) {
                w[i * chunks + j] = (float) ((1 - lambda) * w[i * chunks + j] + lambda / d.chunkSize(j));
            }
        }
        return new Kg14Description(d.items(), d.sets(), d.orders(), w, d.params());
    }

    // ------------------------------------------------------------------------------------------ the field

    @Test
    void randomFieldIsUniformOnZeroToTwiceTheChunkMean() {
        var r = Kg14CapabilityLearned.randomField(STRUCTURED, 5);
        int chunks = STRUCTURED.chunkCount();
        float[] w0 = STRUCTURED.w(), w = r.w();
        double[] meanOverChunks = new double[5];
        int[] n = new int[5];
        for (int j = 0; j < chunks; j++) {
            int s = STRUCTURED.chunkSize(j);
            double m = 0;
            for (int i : STRUCTURED.sets()[j]) {
                m += w0[i * chunks + j];
            }
            m /= s;
            for (int i : STRUCTURED.sets()[j]) {
                assertTrue(w[i * chunks + j] >= 0 && w[i * chunks + j] <= 2 * m + 1e-6, "chunk " + j + " item " + i + ": " + w[i * chunks + j] + " outside [0, " + 2 * m + "]");
                meanOverChunks[s] += w[i * chunks + j] / m / 2; // u in [0, 1]
                n[s]++;
            }
            assertEquals(1.0 / s, m, 1e-6, "the structured chunk's mean weight is 1/s");
        }
        for (int s = 2; s <= 4; s++) {
            assertEquals(0.5, meanOverChunks[s] / n[s], 0.06, "uniform: the mean of u is one half, " + s + " items");
        }
        assertArrayEquals(r.w(), Kg14CapabilityLearned.randomField(STRUCTURED, 5).w(), "seeded");
        assertFalse(Arrays.equals(r.w(), Kg14CapabilityLearned.randomField(STRUCTURED, 6).w()), "another seed differs");
        assertFalse(Arrays.equals(r.w(), STRUCTURED.w()));
        assertArrayEquals(STRUCTURED.orders()[7], r.orders()[7], "the list inventory is the structured field's");
    }

    @Test
    void calibratedFieldIsKg14Eq8WithPerChunkNoiseSummingToOne() {
        var c = Kg14CapabilityLearned.calibratedField(STRUCTURED, 5);
        int chunks = STRUCTURED.chunkCount();
        float[] w = c.w();
        double[] mean = new double[5];
        int[] n = new int[5];
        for (int j = 0; j < chunks; j++) {
            int s = STRUCTURED.chunkSize(j);
            double total = 0;
            int onSet = 0;
            for (int i = 0; i < STRUCTURED.items(); i++) {
                onSet += w[i * chunks + j] != 0f ? 1 : 0;
            }
            assertEquals(s, onSet, "nonzero exactly on the chunk's set; chunk " + j);
            for (int i : STRUCTURED.sets()[j]) {
                double v = w[i * chunks + j];
                total += v;
                mean[s] += v;
                n[s]++;
                if (s > 1) {
                    double p = Kg14Params.P * Math.sqrt((s + 1.0) / (s - 1.0));
                    assertTrue(v >= (1.0 / s) * (1 - p) - 1e-6 && v <= (1.0 / s) * (1 - p) + p + 1e-6, "chunk " + j + " weight " + v + " outside the eq 8 range");
                }
            }
            assertEquals(1.0, total, 1e-5, "sum r = 1 makes every chunk's weights sum to 1; chunk " + j);
            if (s == 1) {
                assertEquals(1f, w[STRUCTURED.sets()[j][0] * chunks + j]);
            }
        }
        for (int s = 1; s <= 4; s++) {
            assertEquals(1.0 / s, mean[s] / n[s], 1e-6 + (s == 1 ? 0 : 0.01), "mean weight is 1/s, " + s + " items");
        }
        // p_s: .3 for 2 items, .245 for 3, .2236 for 4 (the print's "p about .17 to .3")
        assertEquals(0.3, Kg14Params.P * Math.sqrt(3), 1e-9);
        assertEquals(0.2236, Kg14Params.P * Math.sqrt(5.0 / 3), 1e-4);
        assertArrayEquals(w, Kg14CapabilityLearned.calibratedField(STRUCTURED, 5).w(), "seeded");
        assertFalse(Arrays.equals(w, Kg14CapabilityLearned.calibratedField(STRUCTURED, 6).w()), "another seed differs");
        assertFalse(Arrays.equals(w, Kg14CapabilityLearned.randomField(STRUCTURED, 5).w()), "not the uniform start");
        assertArrayEquals(STRUCTURED.orders()[9], c.orders()[9], "the list inventory is the structured field's");
        // two chunks of one item set draw different r (per chunk, not per size)
        int a = -1, b = -1;
        for (int j = 0; j < chunks && b < 0; j++) {
            if (STRUCTURED.chunkSize(j) == 3) {
                if (a < 0) {
                    a = j;
                } else if (Arrays.equals(STRUCTURED.sets()[a], STRUCTURED.sets()[j])) {
                    b = j;
                }
            }
        }
        float[] va = new float[3], vb = new float[3];
        for (int q = 0; q < 3; q++) {
            va[q] = w[STRUCTURED.sets()[a][q] * chunks + a];
            vb[q] = w[STRUCTURED.sets()[b][q] * chunks + b];
        }
        assertFalse(Arrays.equals(va, vb), "the orders of one set are not permutations of one vector");
    }

    @Test
    void calibratedFieldScoresAndLearns() {
        var c = Kg14CapabilityLearned.calibratedField(STRUCTURED, 5);
        var s = Kg14CapabilityLearned.score(c, 5, Kg14Capability.DT);
        assertEquals(64, s.lists());
        for (int a : s.assigned()) {
            assertTrue(a >= -1 && a < 64);
        }
        var run = Kg14CapabilityLearned.learn(c, 5, 0.1f, 2, 1, Integer.MAX_VALUE, false, null, null);
        assertEquals(2, run.passes());
    }

    @Test
    void assignmentArithmetic() {
        int[] a = {3, 3, 1, 2, -1};
        assertEquals(2, Kg14CapabilityLearned.unique(a), "lists 2 and 3 have a winner no other list has");
        assertEquals(3, Kg14CapabilityLearned.distinct(a));
        assertEquals(1, Kg14CapabilityLearned.noWinner(a));
        assertEquals(2, Kg14CapabilityLearned.maxCapture(a));
        assertEquals(1, Kg14CapabilityLearned.capturingChunks(a));
        assertEquals(2, Kg14CapabilityLearned.churn(a, new int[] {3, 4, 1, 2, 0}));
        assertEquals(0.4, Kg14CapabilityLearned.credit(new int[] {3, 0, 1, 7, -1}, a), 1e-12, "the winner of a trial equals the final assignment on 2 of 5 lists; -1 is never credit");
        assertEquals(0, Kg14CapabilityLearned.unique(new int[] {-1, -1}));
    }

    // ------------------------------------------------------------------------------------------ the score

    @Test
    void structuredFieldIsRecognizedAndEveryMeasureFailsOnABadField() {
        assertEquals(64, good.lists());
        assertEquals(64, good.recognized(), "each list's own chunk wins it, uniquely and on every presentation");
        assertEquals(64, good.distinct());
        assertEquals(1.0, good.order().p(), "every other order has its own assigned chunk");
        assertEquals(1.0, good.noise()[0].p());
        for (int j = 0; j < 64; j++) {
            assertEquals(j, good.assigned()[j]);
        }
        assertArrayEquals(good.assigned(), Kg14CapabilityLearned.score(STRUCTURED, 5, Kg14Capability.DT).assigned(), "deterministic");

        // all orders of a set identical: the winners collide (the lowest index takes every order)
        var collide = Kg14CapabilityLearned.score(Kg14CapabilityTest.uniformField(STRUCTURED), 5, Kg14Capability.DT);
        assertTrue(collide.recognized() < good.recognized(), "recognized falls when winners collide: " + collide.recognized());
        assertTrue(collide.injective() < good.injective());
        assertTrue(collide.distinct() < good.distinct());
        assertEquals(0, collide.order().k(), "order: the permuted list has the same assigned chunk, a tie is a loss");
        assertTrue(collide.order().hi() < Kg14CapabilityLearned.BAR_ORDER);

        // almost no difference between orders: every list still has a winner of its own (injective) but it flips under 10% noise
        var fragile = Kg14CapabilityLearned.score(blended(STRUCTURED, 0.9997), 5, Kg14Capability.DT);
        assertEquals(good.injective(), fragile.injective(), "the clean winners are still all different");
        assertTrue(fragile.stable() < good.stable(), "stable falls: " + fragile.stable());
        assertTrue(fragile.recognized() < good.recognized(), "recognized falls on stability alone: " + fragile.recognized());
        assertTrue(fragile.noise()[1].p() < good.noise()[1].p() - 0.05, "noise 20% falls: " + fragile.noise()[1].p());
    }

    @Test
    void r0IsInformativeOnlyBelowTheBarsLowerBound() {
        Interval wide = Kg14CapabilityStates.wilson(100, 205);
        var low = new Kg14CapabilityLearned.Score(205, new int[205], 100, 100, 100, 100, 0, wide, wide, new Interval[3]);
        assertTrue(Kg14CapabilityLearned.r0Informative(low));
        var high = new Kg14CapabilityLearned.Score(205, new int[205], 205, 205, 205, 205, 0, Kg14CapabilityStates.wilson(205, 205), wide, new Interval[3]);
        assertFalse(Kg14CapabilityLearned.r0Informative(high));
        var near = new Kg14CapabilityLearned.Score(205, new int[205], 195, 195, 195, 195, 0, Kg14CapabilityStates.wilson(195, 205), wide, new Interval[3]);
        assertFalse(Kg14CapabilityLearned.r0Informative(near), "195 of 205 is not clearly below");
    }

    @Test
    void theBarFailsOnEachConditionAlone() {
        Interval all = Kg14CapabilityStates.wilson(600, 600), p20 = Kg14CapabilityStates.wilson(580, 600), p30 = Kg14CapabilityStates.wilson(500, 600);
        var ref = new Kg14CapabilityLearned.Score(205, new int[205], 205, 205, 205, 205, 0, Kg14CapabilityStates.wilson(205, 205), Kg14CapabilityStates.wilson(500, 500),
                                                  new Interval[] {all, p20, p30});
        assertTrue(Kg14CapabilityLearned.bar(ref, ref).met());
        // recognized: 202 of 205 is below 99% (203)
        var r202 = withRecognized(ref, 202);
        assertFalse(Kg14CapabilityLearned.bar(r202, ref).recognized());
        // 203 of 205 is 99.02% but its Wilson lower bound is below 95%? it is not: check the rule is both conditions
        var r203 = withRecognized(ref, 203);
        assertEquals(Kg14CapabilityStates.wilson(203, 205).lo() >= 0.95, Kg14CapabilityLearned.bar(r203, ref).recognized());
        assertTrue(Kg14CapabilityLearned.bar(withRecognized(ref, 205), ref).recognized());
        // order: 494 of 500 is 98.8%
        var order = new Kg14CapabilityLearned.Score(205, new int[205], 205, 205, 205, 205, 0, ref.recognizedCi(), Kg14CapabilityStates.wilson(494, 500), ref.noise());
        assertFalse(Kg14CapabilityLearned.bar(order, ref).order());
        // noise 20%: 3 points below the reference is the edge; 5 points below fails
        var n20 = new Kg14CapabilityLearned.Score(205, new int[205], 205, 205, 205, 205, 0, ref.recognizedCi(), ref.order(),
                                                  new Interval[] {all, Kg14CapabilityStates.wilson(550, 600), p30});
        assertFalse(Kg14CapabilityLearned.bar(n20, ref).noise20());
        assertTrue(Kg14CapabilityLearned.bar(n20, ref).noise30());
        var n30 = new Kg14CapabilityLearned.Score(205, new int[205], 205, 205, 205, 205, 0, ref.recognizedCi(), ref.order(),
                                                  new Interval[] {all, p20, Kg14CapabilityStates.wilson(450, 600)});
        assertFalse(Kg14CapabilityLearned.bar(n30, ref).noise30());
        assertTrue(Kg14CapabilityLearned.bar(n30, ref).noise20());
        assertFalse(Kg14CapabilityLearned.bar(n30, ref).met());
    }

    static Kg14CapabilityLearned.Score withRecognized(Kg14CapabilityLearned.Score s, int k) {
        return new Kg14CapabilityLearned.Score(s.lists(), s.assigned(), k, k, k, k, 0, Kg14CapabilityStates.wilson(k, s.lists()), s.order(), s.noise());
    }

    // ------------------------------------------------------------------------------------------ the run

    @Test
    void aShortLearningRunReportsItsTrajectoryAndCredit(@TempDir Path tmp) throws IOException {
        var start = Kg14CapabilityLearned.randomField(STRUCTURED, 5);
        var run = Kg14CapabilityLearned.learn(start, 5, 0.1f, 3, 1, Integer.MAX_VALUE, false, null, null);
        assertEquals(3, run.passes());
        assertFalse(run.settled());
        assertEquals(4, run.rows().size(), "checkpoint 0 and one after each pass");
        assertEquals(0, run.rows().get(0).churn());
        assertEquals(3, run.trialWinner().length);
        assertEquals(64, run.trialWinner()[0].length);
        assertEquals(64, run.assigned().length);
        var again = Kg14CapabilityLearned.learn(start, 5, 0.1f, 3, 1, Integer.MAX_VALUE, false, null, null);
        assertArrayEquals(run.assigned(), again.assigned(), "deterministic");
        assertEquals(Kg14CapabilityLearned.trajectory(run), Kg14CapabilityLearned.trajectory(again));
        assertTrue(Kg14CapabilityLearned.creditReport(run).contains("credit:"));
        // a rate so small the assignment cannot change settles at the first checkpoint that repeats it
        var still = Kg14CapabilityLearned.learn(start, 5, 1e-7f, 5, 1, 1, false, null, null);
        assertTrue(still.settled());
        assertEquals(1, still.passes());
        // a trial's winner is a chunk index or -1
        for (int w : run.trialWinner()[2]) {
            assertTrue(w >= -1 && w < 64);
        }
        Kg14CapabilityLearned.pilot(tmp, 5, 1, 1, new float[] {0.1f});
        assertTrue(Files.readString(tmp.resolve("pilot-seed5.txt")).contains("credit:"));
    }
}
