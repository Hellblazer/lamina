// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.pathway.FactoredMasking;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.SoftmaxMasking;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * lamina-377: the three pools of eq 6's masking term ({@link Kg14Selection}), each driven through the production
 * {@link Kg14Circuit} and checked against its equation written out in double, independently of the kit.
 */
class Kg14SelectionTest {

    static final double STEP = Kg14KitTest.STEP;

    /** The signal g of eq 10: {@code [c]+^2 / ([c]+^2 + G0^2)}. */
    static double g(double c) {
        double w = Math.max(c, 0);
        return w * w / (w * w + (double) Kg14Params.G0 * Kg14Params.G0);
    }

    /** {@code ω_JK = |K| (1 + |K∩J|)}. */
    static double omega(int[] j, int[] k) {
        return k.length * (1.0 + Kg14Equations.overlap(j, k));
    }

    /**
     * The fixture field with the masking gain E H at zero: the pool is computed and written as ever, but an
     * arbitrary activity state set by a test cannot drive the Euler step out of range (the kit's rate check is on
     * in tests), so the pool can be read at a large g.
     */
    static Kg14Description probe(int seed, int n) {
        return Kg14Description.of(n, Kg14Fixture.r(seed, n), new Kg14Params(1f, 10f, 0f, 0f));
    }

    /** A chunk-activity state: most chunks small, some zero, some negative (the rectifier), a few large. */
    static float[] activity(int chunks, long seed) {
        Random r = new Random(seed);
        float[] c = new float[chunks];
        for (int j = 0; j < chunks; j++) {
            int kind = r.nextInt(8);
            c[j] = kind == 0 ? 0.3f + 0.6f * r.nextFloat() : kind < 5 ? 0.001f + 0.1f * r.nextFloat() : kind == 5 ? 0f : -0.2f * r.nextFloat();
        }
        return c;
    }

    /** Set every chunk's c (member 0) in a batch-1 circuit and step once: the masking then reads that state. */
    static void presentActivity(Kg14Circuit circuit, float[] c) {
        float[] state = circuit.upper().state();
        System.arraycopy(c, 0, state, 0, c.length);
        circuit.step((float) STEP);
    }

    /** The printed m_J of the field over {@code d} in double, with the normalizer {@code norm(J)}. */
    static double printed(Kg14Description d, float[] c, int j, java.util.function.IntToDoubleFunction norm) {
        int[][] sets = d.sets();
        double sum = 0;
        for (int k = 0; k < sets.length; k++) {
            sum += g(c[k]) * omega(sets[j], sets[k]);
        }
        return sum / norm.applyAsDouble(j);
    }

    /** The softmax-pooled m_J of the field over {@code d} in double. */
    static double softmax(Kg14Description d, float[] c, int j, double beta) {
        int[][] sets = d.sets();
        double num = 0, den = 0;
        for (int k = 0; k < sets.length; k++) {
            if (k == j) {
                continue;
            }
            double gk = g(c[k]);
            double w = omega(sets[j], sets[k]) * Math.exp(beta * gk);
            num += w * gk;
            den += w;
        }
        return num / den;
    }

    static void assertClose(double expected, double actual, double rel, String what) {
        assertEquals(expected, actual, rel * Math.abs(expected) + 1e-12, what);
    }

    // ------------------------------------------------------------------------------------------ printed

    @Test
    void printedIsTheDefault() {
        Kg14Description d = Kg14Fixture.field(5, 5);
        int[][] lists = {{0, 1, 2, 3}, {4, 3}};
        var a = new Kg14Circuit(d, 2);
        var b = new Kg14Circuit(d, 2, Kg14Selection.PRINTED);
        for (int s = 0; s < 1500; s++) {
            for (int m = 0; m < 2; m++) {
                Kg14Protocol.write(lists[m], s, STEP, a.input(), 5, m, 2);
                Kg14Protocol.write(lists[m], s, STEP, b.input(), 5, m, 2);
            }
            a.step((float) STEP);
            b.step((float) STEP);
        }
        assertArrayEquals(a.upper().state(), b.upper().state(), "printed pool differs from the default");
        assertArrayEquals(a.lower().state(), b.lower().state());
    }

    // ------------------------------------------------------------------------------------------ A

    @Test
    void normalizerIsTheProtocolsTable() {
        double[][] table = {{5, 1214, 1723, 2232, 2741}, {6, 3027, 4188, 5349, 6510}, {7, 6296, 8511, 10726, 12941},
                            {8, 11615, 15382, 19149, 22916}, {9, 19674, 25587, 31500, 37413}};
        for (double[] row : table) {
            for (int s = 1; s <= 4; s++) {
                assertEquals(row[s], Kg14Selection.norm((int) row[0], s), 0.5, "n " + row[0] + ", size " + s);
            }
        }
    }

    @Test
    void normalizerIsThePrintedSumOfTheField() {
        // the closed form against the sum the printed pass takes over a field's own chunks
        for (int n = 5; n <= 7; n++) {
            Kg14Description d = Kg14Fixture.field(0, n);
            int[][] sets = d.sets();
            for (int j : new int[] {0, d.chunkCount() / 3, d.chunkCount() - 1}) {
                double sum = 0;
                for (int[] k : sets) {
                    sum += omega(sets[j], k);
                }
                assertEquals(sum, Kg14Selection.norm(n, sets[j].length), 1e-6, "n " + n + ", chunk " + j);
            }
        }
    }

    @Test
    void sizeNormalizedIsThePrintedFieldAtItsReferenceSize() {
        Kg14Description d = Kg14Fixture.field(5, 5);
        int[][] lists = {{0, 1, 2, 3}, {4, 3}, {1}};
        int m = lists.length;
        var printed = new Kg14Circuit(d, m);
        var sized = new Kg14Circuit(d, m, Kg14Selection.sizeNormalized());
        float peak = 0;
        for (int s = 0; s < 2400; s++) {
            for (int b = 0; b < m; b++) {
                Kg14Protocol.write(lists[b], s, STEP, printed.input(), 5, b, m);
                Kg14Protocol.write(lists[b], s, STEP, sized.input(), 5, b, m);
            }
            printed.step((float) STEP);
            sized.step((float) STEP);
            for (float v : printed.upper().state()) {
                peak = Math.max(peak, v);
            }
        }
        assertTrue(peak > 0.05f, "the run did not drive the chunks: peak " + peak);
        assertArrayEquals(printed.upper().state(), sized.upper().state(), "not bit-identical at the reference size");
    }

    @Test
    void sizeNormalizedMaskingIsTheEquationAtLargerSizes() {
        for (int n : new int[] {6, 7}) {
            Kg14Description d = probe(1, n);
            float[] c = activity(d.chunkCount(), 11L + n);
            var circuit = new Kg14Circuit(d, 1, Kg14Selection.sizeNormalized());
            presentActivity(circuit, c);
            int[][] sets = d.sets();
            Random pick = new Random(n);
            for (int q = 0; q < 25; q++) {
                int j = pick.nextInt(d.chunkCount());
                double expected = printed(d, c, j, jj -> Kg14Selection.norm(5, sets[jj].length));
                assertClose(expected, circuit.masking(j, 0), 2e-4, "n " + n + ", chunk " + j);
            }
        }
    }

    @Test
    void sizeNormalizedDoesNotDiluteWithTheCandidateCount() {
        // one active singleton {0} at c = .5; chunk {0 1} (its superset) reads its inhibition
        double[] seen = new double[2], printedSeen = new double[2];
        int at = 0;
        for (int n : new int[] {5, 9}) {
            Kg14Description d = probe(2, n);
            int[][] sets = d.sets();
            int one = -1, two = -1;
            for (int j = 0; j < sets.length; j++) {
                if (sets[j].length == 1 && sets[j][0] == 0) one = j;
                if (sets[j].length == 2 && sets[j][0] == 0 && sets[j][1] == 1 && two < 0) two = j;
            }
            float[] c = new float[d.chunkCount()];
            c[one] = 0.5f;
            var sized = new Kg14Circuit(d, 1, Kg14Selection.sizeNormalized());
            presentActivity(sized, c);
            var printed = new Kg14Circuit(d, 1);
            presentActivity(printed, c);
            seen[at] = sized.masking(two, 0);
            printedSeen[at] = printed.masking(two, 0);
            at++;
        }
        assertClose(seen[0], seen[1], 1e-5, "size-normalized inhibition changed with the field");
        assertTrue(printedSeen[1] < 0.15 * printedSeen[0], "the printed pool did not dilute: " + printedSeen[0] + " to " + printedSeen[1]);
    }

    // ------------------------------------------------------------------------------------------ B

    @Test
    void temperatureFollowsTheCandidateCount() {
        var rule = (Kg14Selection.SoftmaxPool) Kg14Selection.softmaxPool();
        assertEquals(4.0, Kg14Selection.KAPPA, 0.0);
        assertEquals(4.0 * Math.log(205), rule.beta(205), 1e-12);
        assertEquals(4.0 * Math.log(3609), rule.beta(3609), 1e-12);
        assertThrows(IllegalArgumentException.class, () -> new Kg14Selection.SoftmaxPool(-1));
        assertThrows(IllegalArgumentException.class, () -> new Kg14Selection.SoftmaxPool(Double.NaN));
    }

    @Test
    void softmaxMaskingIsTheEquation() {
        for (int n : new int[] {4, 5}) {
            Kg14Description d = probe(3, n);
            float[] c = activity(d.chunkCount(), 5L + n);
            var rule = (Kg14Selection.SoftmaxPool) Kg14Selection.softmaxPool();
            var circuit = new Kg14Circuit(d, 1, rule);
            presentActivity(circuit, c);
            double beta = rule.beta(d.chunkCount());
            for (int j = 0; j < d.chunkCount(); j += 3) {
                assertClose(softmax(d, c, j, beta), circuit.masking(j, 0), 1e-4, "n " + n + ", chunk " + j);
            }
        }
    }

    @Test
    void softmaxAtZeroTemperatureIsThePrintedMeanOverTheCompetitors() {
        Kg14Description d = probe(3, 5);
        float[] c = activity(d.chunkCount(), 9L);
        var circuit = new Kg14Circuit(d, 1, new Kg14Selection.SoftmaxPool(0));
        presentActivity(circuit, c);
        for (int j = 0; j < d.chunkCount(); j += 7) {
            assertClose(softmax(d, c, j, 0), circuit.masking(j, 0), 1e-4, "chunk " + j);
        }
    }

    @Test
    void softmaxOfEqualActivitiesIsThatActivity() {
        Kg14Description d = probe(3, 5);
        float[] c = new float[d.chunkCount()];
        java.util.Arrays.fill(c, 0.4f);
        var circuit = new Kg14Circuit(d, 1, Kg14Selection.softmaxPool());
        presentActivity(circuit, c);
        for (int j = 0; j < d.chunkCount(); j += 11) {
            assertClose(g(0.4), circuit.masking(j, 0), 1e-5, "chunk " + j);
        }
    }

    @Test
    void softmaxPoolIsNotDilutedByTheSilentChunks() {
        // one active singleton {0} at c = .5 (g = .2); the superset {0 1} reads it; N from 205 to 1,099
        double[] seen = new double[2], printedSeen = new double[2];
        int at = 0;
        for (int n : new int[] {5, 7}) {
            Kg14Description d = probe(2, n);
            int[][] sets = d.sets();
            int one = -1, two = -1;
            for (int j = 0; j < sets.length; j++) {
                if (sets[j].length == 1 && sets[j][0] == 0) one = j;
                if (sets[j].length == 2 && sets[j][0] == 0 && sets[j][1] == 1 && two < 0) two = j;
            }
            float[] c = new float[d.chunkCount()];
            c[one] = 0.5f;
            var pooled = new Kg14Circuit(d, 1, Kg14Selection.softmaxPool());
            presentActivity(pooled, c);
            var printed = new Kg14Circuit(d, 1);
            presentActivity(printed, c);
            seen[at] = pooled.masking(two, 0);
            printedSeen[at] = printed.masking(two, 0);
            at++;
        }
        assertTrue(seen[1] > 0.5 * seen[0], "softmax pool diluted: " + seen[0] + " to " + seen[1]);
        assertTrue(printedSeen[1] < 0.3 * printedSeen[0], "printed pool did not dilute: " + printedSeen[0] + " to " + printedSeen[1]);
    }

    // ------------------------------------------------------------------------------------------ the pathways

    @Test
    void masksRefuseWhatTheyCannotCompute() {
        var term = new Linear(1f, Source.cur(0));
        assertThrows(IllegalArgumentException.class, () -> new SoftmaxMasking(term, new int[][] {{0}, {1}}, 2, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new SoftmaxMasking(term, new int[][] {{0}}, 1, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new SoftmaxMasking(term, new int[][] {{0, 0}, {1}}, 2, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> new FactoredMasking(term, new int[][] {{0}, {1}}, 2, true, 0, new double[] {1}));
        assertThrows(IllegalArgumentException.class, () -> new FactoredMasking(term, new int[][] {{0}, {1}}, 2, true, 0, new double[] {1, 0}));
        assertThrows(IllegalArgumentException.class, () -> new Kg14Selection.SizeNormalized(3));
    }
}
