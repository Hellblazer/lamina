// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.cortical.pathway.SparseRows;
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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-fs7.22: the capability harness on a small field (the probe's 4-item field, seed 5: 64 chunks) and a span of 2
 * passes. The harness's own claims are tested: both sides of the comparison go through one path, the noise observer is
 * inert at amplitude 1, the draws are seeded, and each of the four measures falls on a deliberately bad weight set.
 */
class Kg14CapabilityTest {

    static final int ITEMS = 4;
    static Kg14Description field;
    static Kg14Capability.Measures good;
    static Kg14Capability.Measures uniform;

    @BeforeAll
    static void measureFieldAndBadFields() {
        field = Kg14Fixture.field(5, ITEMS);
        good = Kg14Capability.measure(Kg14Capability.frozen(field, Kg14Capability.startWeights(field)), 11, 2, Kg14Capability.LEVELS,
                                      Kg14Capability.DT);
        uniform = Kg14Capability.measure(uniformField(field), 11, 2, Kg14Capability.LEVELS, Kg14Capability.DT);
    }

    /** Every chunk's weights set to 1/s over its items: all orders of a set tie. */
    static Kg14Description uniformField(Kg14Description d) {
        int chunks = d.chunkCount();
        float[] w = new float[d.items() * chunks];
        for (int j = 0; j < chunks; j++) {
            for (int i : d.sets()[j]) {
                w[i * chunks + j] = 1f / d.chunkSize(j);
            }
        }
        return new Kg14Description(d.items(), d.sets(), d.orders(), w, d.params());
    }

    /** Chunks a and b (two orders of one set) exchange their weight columns. */
    static Kg14Description swapped(Kg14Description d, int a, int b) {
        assertArrayEquals(d.sets()[a], d.sets()[b]);
        int chunks = d.chunkCount();
        float[] w = d.w();
        for (int i = 0; i < d.items(); i++) {
            float t = w[i * chunks + a];
            w[i * chunks + a] = w[i * chunks + b];
            w[i * chunks + b] = t;
        }
        return new Kg14Description(d.items(), d.sets(), d.orders(), w, d.params());
    }

    // ------------------------------------------------------------------------------------------ one path

    @Test
    void frozenFieldIsTheLearnersFrozenDescription() {
        var learner = new Kg14LearningProtocol.Learner(field, Precision.COMPENSATED, Kg14Capability.DT);
        for (int k = 1; k <= 5; k++) {
            learner.present(k);
        }
        double[] exact = learner.exactWeights();
        assertFalse(Arrays.equals(exact, Kg14Capability.startWeights(field)), "the trials moved the weights");
        assertArrayEquals(learner.frozenDescription().w(), Kg14Capability.frozen(field, exact).w(), "float(hi - lo), bit for bit");
        assertArrayEquals(field.w(), Kg14Capability.frozen(field, Kg14Capability.startWeights(field)).w(), "W(0) round trip");
    }

    @Test
    void theObserverLeavesTheReadoutAlone() {
        int chunks = field.chunkCount();
        var circuit = new Kg14Circuit(field, chunks);
        int[][] lists = field.orders();
        var plain = Kg14Readout.select(circuit, lists, Kg14Capability.DT);
        var observed = Kg14Capability.read(circuit, lists, Kg14Capability.DT, null);
        assertEquals(Arrays.toString(plain), Arrays.toString(observed.picks()), "no amplitudes: the same picks and steps");
        float[][] ones = new float[chunks][];
        for (int b = 0; b < chunks; b++) {
            ones[b] = new float[lists[b].length];
            Arrays.fill(ones[b], 1f);
        }
        var scaled = Kg14Capability.read(circuit, lists, Kg14Capability.DT, ones);
        assertEquals(Arrays.toString(plain), Arrays.toString(scaled.picks()), "amplitude 1: the same picks and steps");
        for (int b = 0; b < chunks; b++) {
            assertArrayEquals(observed.c()[b], scaled.c()[b], "amplitude 1: the same c at every readout");
        }
    }

    @Test
    void noiseIsSeededAndLevelZeroIsClean() {
        int[][] lists = field.orders();
        float[][] a = Kg14Capability.amplitudes(lists, 0.2, 11, 1, 3), b = Kg14Capability.amplitudes(lists, 0.2, 11, 1, 3);
        assertTrue(Arrays.deepEquals(a, b), "same seed, level and draw: the same amplitudes");
        assertFalse(Arrays.deepEquals(a, Kg14Capability.amplitudes(lists, 0.2, 11, 1, 4)), "another draw differs");
        assertFalse(Arrays.deepEquals(a, Kg14Capability.amplitudes(lists, 0.2, 12, 1, 3)), "another seed differs");
        for (float[] row : a) {
            for (float v : row) {
                assertTrue(v >= 0.8f && v <= 1.2f, "within the level: " + v);
            }
        }
        for (float[] row : Kg14Capability.amplitudes(lists, 0, 11, 0, 0)) {
            for (float v : row) {
                assertEquals(1f, v);
            }
        }
        var circuit = new Kg14Circuit(field, field.chunkCount());
        var clean = Kg14Capability.read(circuit, lists, Kg14Capability.DT, null);
        var zero = Kg14Capability.read(circuit, lists, Kg14Capability.DT, Kg14Capability.amplitudes(lists, 0, 11, 0, 0));
        for (int j = 0; j < lists.length; j++) {
            assertArrayEquals(clean.c()[j], zero.c()[j]);
        }
        var noisy = Kg14Capability.read(circuit, lists, Kg14Capability.DT, Kg14Capability.amplitudes(lists, 0.3, 11, 2, 0));
        boolean moved = false;
        for (int j = 0; j < lists.length; j++) {
            moved |= !Arrays.equals(clean.c()[j], noisy.c()[j]);
        }
        assertTrue(moved, "30% noise changes the readout");
    }

    // ------------------------------------------------------------------------------------------ the measures

    @Test
    void measuresHaveTheDeclaredShape() {
        var m = good;
        assertEquals(64, m.lists());
        assertEquals(12 + 120 + 552, m.orderPairs(), "pairs of one set's other orders: 6 sets x 2 x 1, 4 x 6 x 5, 1 x 24 x 23");
        assertEquals(3, m.noiseCorrect().length);
        for (int l = 0; l < 3; l++) {
            assertTrue(m.noiseCorrect()[l] <= 64 * 2);
        }
        for (int j = 0; j < 64; j++) {
            if (m.margin()[j] < 0) {
                throw new AssertionError("a winner margin is never negative");
            }
            if (m.exact() == 64) {
                assertEquals(m.margin()[j], m.ownMargin()[j], "on a correctly picked list the two margins are one number");
            }
        }
    }

    @Test
    void theEndOfTrialReadoutIsTheLearningTrialsEnd() {
        // A learning trial on W(0) (batch 1, from rest) ends 1,280 steps after its crossing; the c it ends with is the
        // c readEnd keeps for that list in the batch: amendment 1's "end of the trial".
        var learner = new Kg14LearningProtocol.Learner(field, Precision.COMPENSATED, Kg14Capability.DT);
        var circuit = new Kg14Circuit(Kg14Capability.frozen(field, Kg14Capability.startWeights(field)), field.chunkCount());
        var end = Kg14Capability.readEnd(circuit, field.orders(), Kg14Capability.DT);
        for (int j : new int[] {0, 7, 40}) {
            float[][] last = new float[1][];
            var trial = learner.present(j + 1, new Kg14LearningProtocol.Observer() {
                @Override
                public void after(int step, Kg14Circuit c) {
                    last[0] = c.upper().state().clone();
                }
            });
            assertEquals(end.picks()[j].winner(), trial.winner());
            assertEquals(end.picks()[j].step() + Kg14Capability.postSteps(Kg14Capability.DT), trial.end(), "crossing plus 1,280 steps");
            // the learner has a law attached (the weights move during a trial by about 1e-5), so compare within that
            assertArrayEquals(end.c()[j], last[0], 1e-3f, "c at the end of list " + j);
        }
        assertEquals(1280, Kg14Capability.postSteps(Kg14Capability.DT));
        assertTrue(Kg14Capability.postSteps(Kg14Capability.DT) > 0);
        for (int j = 0; j < field.chunkCount(); j++) {
            assertTrue(Kg14Capability.winnerMargin(end.c()[j]) >= 0);
        }
        // at the trial end the margin is no longer the pinned threshold: the crossing margin has almost no spread, the end margin has
        double[] atCross = good.margin(), atEnd = good.endMargin();
        assertTrue(Kg14Capability.median(atEnd) != Kg14Capability.median(atCross));
    }

    @Test
    void marginArithmetic() {
        float[] c = {0.1f, 0.25f, 0.2f, 0.05f};
        assertEquals(0.05, Kg14Capability.winnerMargin(c), 1e-7);
        assertEquals(0.05, Kg14Capability.ownMargin(c, 1), 1e-7);
        assertEquals(-0.05, Kg14Capability.ownMargin(c, 2), 1e-7, "a rival wins: negative");
        assertEquals(0, Kg14Capability.argmax(new float[] {0.3f, 0.3f}), "a tie goes to the lowest index");
    }

    @Test
    void exactPickFailsWhenTwoOrdersExchangeTheirWeights() {
        int a = -1, b = -1;
        int[][] sets = field.sets();
        for (int j = 0; j < sets.length && b < 0; j++) {
            if (sets[j].length == 4) {
                if (a < 0) a = j; else b = j;
            }
        }
        var bad = Kg14Capability.measure(swapped(field, a, b), 11, 2, Kg14Capability.LEVELS, Kg14Capability.DT);
        assertTrue(bad.exact() <= good.exact() - 2, "both exchanged lists now pick the other's chunk: " + bad.exact() + " against " + good.exact());
        assertTrue(bad.noiseCorrect()[0] < good.noiseCorrect()[0], "and the noise measure sees it too");
    }

    @Test
    void everyMeasureFailsOnUniformWeights() {
        var g = good;
        var u = uniform;
        assertTrue(u.exact() < g.exact(), "exact pick: ties go to the lowest index, " + u.exact() + " against " + g.exact());
        assertEquals(0, u.orderWins(), "order: orders of a set are identical to it, and a tie is not a win");
        assertTrue(g.orderFraction() > 0.5, "while the field with distinct weights tells orders apart: " + g.orderFraction());
        assertEquals(0.0, u.minEndMargin(), 1e-4, "margin (trial end): tied chunks leave no gap");
        assertTrue(u.medianEndMargin() < g.medianEndMargin());
        assertTrue(g.minEndMargin() > 1e-2, "while the good field's smallest gap is clear: " + g.minEndMargin());
        assertTrue(u.medianMargin() < g.medianMargin());
        for (int l = 0; l < 3; l++) {
            assertTrue(u.noiseFraction(l) < g.noiseFraction(l), "noise level " + l);
        }
    }

    @Test
    void judgeAppliesTheDeclaredRules() {
        var g = good;
        var u = uniform;
        var up = Kg14Capability.judge(u, g);
        assertTrue(up.exactNoWorse() && up.marginBetter() && up.orderBetter() && up.noiseBetter() && up.met());
        var down = Kg14Capability.judge(g, u);
        assertFalse(down.exactNoWorse());
        assertFalse(down.marginBetter() || down.orderBetter() || down.noiseBetter());
        assertFalse(down.met());
        var same = Kg14Capability.judge(g, g);
        assertTrue(same.exactNoWorse());
        assertEquals(0, same.betterCount(), "equal is not better");
        assertFalse(same.met());

        // the margin rule wants the median up and the minimum not down
        double[] hi = {0.1, 0.2, 0.3}, lowMin = {0.01, 0.4, 0.5};
        var base = new Kg14Capability.Measures(3, 3, 0, hi, hi, hi, hi, hi, hi, new int[3], 10, 5, new double[] {.1, .2}, 1, new int[] {3, 3});
        var medianUpMinDown = new Kg14Capability.Measures(3, 3, 0, lowMin, lowMin, lowMin, lowMin, lowMin, lowMin, new int[3], 10, 5, new double[] {.1, .2}, 1, new int[] {3, 3});
        assertFalse(Kg14Capability.judge(base, medianUpMinDown).marginBetter(), "minimum down");
        // the noise rule wants the mean up and no level down
        var mixed = new Kg14Capability.Measures(3, 3, 0, hi, hi, hi, hi, hi, hi, new int[3], 10, 5, new double[] {.1, .2}, 1, new int[] {2, 3});
        var mixedAfter = new Kg14Capability.Measures(3, 3, 0, hi, hi, hi, hi, hi, hi, new int[3], 10, 5, new double[] {.1, .2}, 1, new int[] {3, 2});
        assertFalse(Kg14Capability.judge(mixed, mixedAfter).noiseBetter(), "a level down, mean equal");
        var lifted = new Kg14Capability.Measures(3, 3, 0, hi, hi, hi, hi, hi, hi, new int[3], 10, 5, new double[] {.1, .2}, 1, new int[] {3, 3});
        assertTrue(Kg14Capability.judge(mixed, lifted).noiseBetter());
        // exact pick no worse: one fewer fails
        var oneLess = new Kg14Capability.Measures(3, 2, 0, hi, hi, hi, hi, hi, hi, new int[3], 10, 5, new double[] {.1, .2}, 1, new int[] {3, 3});
        assertFalse(Kg14Capability.judge(base, oneLess).exactNoWorse());
    }

    // ------------------------------------------------------------------------------------------ d_j

    @Test
    void djIsOneAtTheStartAndZeroAtTheTarget() {
        SparseRows rows = Kg14Capability.layout(field);
        double[] w0 = Kg14Capability.startWeights(field);
        double[][] t = new double[rows.rows()][field.items()];
        for (int j = 0; j < rows.rows(); j++) {
            for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                t[j][rows.column()[p]] = 1.0 / (rows.start()[j + 1] - rows.start()[j]);
            }
        }
        double[] atStart = Kg14Capability.dj(rows, w0, w0, t);
        double[] target = new double[w0.length];
        for (int j = 0; j < rows.rows(); j++) {
            for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                target[p] = t[j][rows.column()[p]];
            }
        }
        double[] atTarget = Kg14Capability.dj(rows, w0, target, t);
        for (int j = 0; j < rows.rows(); j++) {
            if (field.chunkSize(j) == 1) {
                assertTrue(Double.isNaN(atStart[j]), "a singleton has no d_j");
            } else {
                assertEquals(1.0, atStart[j], 1e-12);
                assertEquals(0.0, atTarget[j], 1e-12);
            }
        }
    }

    // ------------------------------------------------------------------------------------------ the span

    @Test
    void twoPassSpanRunsEndToEnd(@TempDir Path tmp) throws IOException {
        int chunks = field.chunkCount();
        SparseRows rows = Kg14Capability.layout(field);
        double[][] t = new double[chunks][field.items()];
        for (int j = 0; j < chunks; j++) {
            for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                t[j][rows.column()[p]] = 1.0 / (rows.start()[j + 1] - rows.start()[j]);
            }
        }
        Path out = tmp.resolve("out"), work = tmp.resolve("work");
        Kg14Capability.Verdict v = Kg14Capability.span(5, field, t, 2, 2, 1, work, out);
        assertNotEquals(null, v);
        for (String f : new String[] {"before-seed5.txt", "after-seed5.txt", "span-seed5.txt", "lists-before-seed5.tsv", "lists-after-seed5.tsv"}) {
            assertTrue(Files.size(out.resolve(f)) > 0, f);
        }
        try (var kept = Files.list(out.resolve("records"))) {
            assertTrue(kept.noneMatch(p -> p.getFileName().toString().startsWith("pass-")), "pass files are not kept");
        }
        var scan = Kg14Capability.scanPasses(work.resolve("records"), 2);
        assertEquals(2 * chunks, scan.trials());
        assertTrue(scan.n3() >= 0 && scan.n3() < 1, "a non-winner's gate integral is below the winner's: " + scan.n3());
        String text = Files.readString(out.resolve("span-seed5.txt"));
        assertTrue(text.contains("trajectory"), text);
        // the 'after' side is the learner's own frozen weights: its picks equal the checkpoint the run wrote
        var cp = Kg14LearningProtocol.readCheckpoint(work.resolve("records").resolve(Kg14LearningProtocol.checkpointFile(2)));
        var m = Kg14Capability.measure(Kg14Capability.frozen(field, cp.weights()), Kg14Capability.noiseSeed(5), 1, Kg14Capability.LEVELS, Kg14Capability.DT);
        int exact = 0;
        for (int j = 0; j < chunks; j++) {
            if (cp.winner()[j] == j) exact++;
        }
        assertEquals(exact, m.exact(), "the harness's exact pick on the frozen weights equals the checkpoint's");
    }
}
