// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.dynamics.ListParseSubject.Impl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Solver tests for the working memory and its recall readout, Grossberg &amp;
 * Pearson (2008) LIST PARSE, against the paper's Figure 8a (whole-list recall by list length) and
 * Figure 8c (whole-list recall of 3-item lists by unrehearsed retention interval). The working memory is
 * {@link ListParseSubject.Impl#workingMemory}: layers 4 and 6 of the kit circuit. The presentation protocol and
 * the noise, threshold and sort readout (Sections 5.2 to 5.6, Appendix A.2) are the static helpers below, which
 * the deleted main class {@code ListParseSerialRecall} held; nothing but this test used them.
 *
 * <p>Figure targets were read from the simulation curves of the 2008 technical-report PDF
 * (page 24) rendered at 300 dpi; read-off uncertainty is about ±2 percentage points. Nothing is
 * fitted: the parameters are the paper's Appendix values.
 *
 */
@org.junit.jupiter.api.extension.ExtendWith(ListParseSubject.InertChunks.class) // every working-memory subject keeps its chunk at exactly 0
class ListParseSerialRecallSolverTest {

    private static final int   STEPS_PER_STU = 1000;
    private static final int   TRIALS        = 100_000;
    private static final long  SEED          = 11L;

    /** Input pulse magnitude (Appendix A.2). */
    private static final float PULSE_MAGNITUDE = 0.1f;
    /** Input pulse duration in s.t.u. (Appendix A.2). */
    private static final float PULSE_DURATION = 1f;
    /** Serial recall inter-onset interval in s.t.u., 500 ms (Appendix A.2). */
    private static final float SERIAL_IOI = 5f;
    /** Time from the recall cue to the noisy read of Y, s.t.u. (Appendix A.2). */
    private static final float READ_DELAY = 5f;
    /** Output (omission) threshold on noisy Y (Appendix A.2). */
    private static final float OUTPUT_THRESHOLD = 0.165f;
    /**
     * Noise standard deviation on Y (Appendix A.2). GP08 prints three readings: standard deviation .015 (A.2),
     * variance .015 (Sections 5.1 to 5.2), var = .23 (Table 3); only the A.2 reading reproduces Figures 8a and 8c.
     */
    private static final float NOISE_SD = 0.015f;
    /** Simulation time units per second (one s.t.u. = 100 ms). */
    private static final float STU_PER_SECOND = 10f;

    /**
     * Present {@code length} items to a fresh memory and return the noise-free layer 6 gradient at the read time,
     * {@code READ_DELAY} after the recall cue, which falls one IOI after the last onset plus {@code retentionStu}.
     */
    private static float[] storedGradient(ListParseSubject memory, int length, float retentionStu, int stepsPerStu) {
        if (length < 1 || length > memory.getCapacity()) {
            throw new IllegalArgumentException("length " + length + " outside 1.." + memory.getCapacity());
        }
        memory.reset();
        float dt = 1f / stepsPerStu;
        int ioiSteps = Math.round(SERIAL_IOI * stepsPerStu);
        int pulseSteps = Math.round(PULSE_DURATION * stepsPerStu);
        long cueStep = (long) length * ioiSteps + Math.round(retentionStu * stepsPerStu);
        long readStep = cueStep + Math.round(READ_DELAY * stepsPerStu);
        float[] input = new float[memory.getCapacity()];
        for (long s = 0; s < readStep; s++) {
            java.util.Arrays.fill(input, 0f);
            long item = s / ioiSteps;
            if (item < length && s - item * ioiSteps < pulseSteps) input[(int) item] = PULSE_MAGNITUDE;
            memory.step(input, dt);
        }
        float[] out = new float[length];
        System.arraycopy(memory.y(), 0, out, 0, length);
        return out;
    }

    /**
     * One recall trial: add noise once, then select by decreasing activity above threshold.
     *
     * @param scratch  work array of at least {@code gradient.length}
     * @param recalled receives presented-item indices in recall order
     * @return number of items recalled (the rest were omitted)
     */
    private static int recallTrial(float[] gradient, float noiseSd, float threshold, Random rng, float[] scratch,
                                   int[] recalled) {
        int n = gradient.length;
        for (int i = 0; i < n; i++) scratch[i] = gradient[i] + noiseSd * (float) rng.nextGaussian();
        int count = 0;
        for (int r = 0; r < n; r++) {
            int best = -1;
            float bestV = Float.NEGATIVE_INFINITY;
            for (int i = 0; i < n; i++) {
                if (scratch[i] > bestV) {
                    bestV = scratch[i];
                    best = i;
                }
            }
            if (bestV > threshold) recalled[count++] = best;
            scratch[best] = Float.NEGATIVE_INFINITY;
        }
        return count;
    }

    /** True when every item is recalled in its presented position. */
    private static boolean wholeListCorrect(int[] recalled, int count, int length) {
        if (count != length) return false;
        for (int i = 0; i < length; i++) if (recalled[i] != i) return false;
        return true;
    }

    /** Fraction of {@code trials} noise trials on {@code gradient} that recall the whole list correctly. */
    private static float wholeListAccuracy(float[] gradient, float noiseSd, float threshold, int trials, Random rng) {
        int n = gradient.length;
        float[] scratch = new float[n];
        int[] recalled = new int[n];
        int correct = 0;
        for (int t = 0; t < trials; t++) {
            int count = recallTrial(gradient, noiseSd, threshold, rng, scratch, recalled);
            if (wholeListCorrect(recalled, count, n)) correct++;
        }
        return (float) correct / trials;
    }

    /** Figure 8a simulation curve, percent of lists correct, list lengths 2..10. */
    private static final float[] FIG_8A = {100f, 99f, 95f, 81f, 59f, 31f, 12f, 3f, 1f};
    /** Figure 8c simulation curve, 3-item lists: {retention seconds, percent correct}. */
    private static final float[][] FIG_8C = {
        {0f, 98f}, {1f, 93f}, {2f, 78f}, {3f, 62f}, {4f, 41f}, {5f, 32f}, {6f, 25f},
        {8f, 19f}, {10f, 18f}, {15f, 17f}, {18f, 17.5f}};

    @Test
    @DisplayName("A0: step() is Eqs (2)-(3) term by term, chunk term omitted")
    void stepMatchesEquations() {
        var rng = new Random(SEED);
        int n = 7;
        var mem = Impl.workingMemory(n, ListParseParams.B);
        for (int trial = 0; trial < 50; trial++) {
            var x = new float[n];
            var y = new float[n];
            var in = new float[n];
            for (int i = 0; i < n; i++) {
                x[i] = rng.nextFloat() * 1.2f - 0.1f;
                y[i] = rng.nextFloat() * 1.2f - 0.1f;
                in[i] = rng.nextBoolean() ? 0.1f : 0f;
            }
            double e = 0.05, f = 1.25, b = 0.7, dt = 0.01;
            var ex = new double[n];
            var ey = new double[n];
            for (int i = 0; i < n; i++) {
                double surround = 0;
                for (int k = 0; k < n; k++) if (k != i) surround += in[k] + e * Math.max(y[k], 0);
                double dX = -.1 * x[i] + (1 - x[i]) * (in[i] + e * Math.max(y[i], 0)) - f * x[i] * surround;
                double dY = -.1 * y[i] + (1 - y[i]) * (in[i] + b * Math.max(x[i], 0));
                ex[i] = x[i] + dt * dX;
                ey[i] = y[i] + dt * dY;
            }
            mem.load(x, y, new float[1]);
            mem.step(in, (float) dt);
            for (int i = 0; i < n; i++) {
                assertEquals(ex[i], mem.x()[i], 1e-6, "X_" + i);
                assertEquals(ey[i], mem.y()[i], 1e-6, "Y_" + i);
            }
        }
    }

    @Test
    @DisplayName("Span-length list stores a primacy gradient above the output threshold")
    void primacyGradientAtSpan() {
        var y = storedGradient(Impl.workingMemory(10, ListParseParams.B), 6, 0f, STEPS_PER_STU);
        for (int i = 0; i < y.length; i++) {
            assertTrue(y[i] > OUTPUT_THRESHOLD, "Y_" + i + " = " + y[i]);
            if (i > 0) assertTrue(y[i] < y[i - 1], "primacy broken at " + i);
        }
    }

    @Test
    @DisplayName("Table 3's b = .2 stores recency below threshold, so it cannot produce Figure 8a")
    void table3ValueOfBCannotRecall() {
        var mem = Impl.workingMemory(10, ListParseParams.TABLE3_B);
        var y = storedGradient(mem, 6, 0f, STEPS_PER_STU);
        for (int i = 0; i < y.length; i++) {
            assertTrue(y[i] < OUTPUT_THRESHOLD, "Y_" + i + " = " + y[i]);
            if (i > 0) assertTrue(y[i] > y[i - 1], "expected recency at " + i);
        }
    }

    @Test
    @DisplayName("Readout: below-threshold items are omitted; the rest come out by decreasing activity")
    void readoutOmitsAndSorts() {
        var g = new float[] {0.30f, 0.10f, 0.40f, 0.20f};
        var recalled = new int[4];
        int count = recallTrial(g, 0f, OUTPUT_THRESHOLD, new Random(SEED), new float[4], recalled);
        assertEquals(3, count);
        assertArrayEquals(new int[] {2, 0, 3}, java.util.Arrays.copyOf(recalled, count));
        assertFalse(wholeListCorrect(recalled, count, 4));
    }

    @Test
    @DisplayName("Figure 8a: whole-list recall by list length, 2..10, within 5 points of the paper")
    void figure8a() {
        var rng = new Random(SEED);
        var mem = Impl.workingMemory(10, ListParseParams.B);
        var report = new StringBuilder();
        for (int length = 2; length <= 10; length++) {
            var y = storedGradient(mem, length, 0f, STEPS_PER_STU);
            float pct = 100f * wholeListAccuracy(y, NOISE_SD, OUTPUT_THRESHOLD, TRIALS, rng);
            report.append(String.format("L=%d %.1f (paper %.0f)%n", length, pct, FIG_8A[length - 2]));
            assertEquals(FIG_8A[length - 2], pct, 5f, "L=" + length + "\n" + report);
        }
    }

    @Test
    @DisplayName("Figure 8c: 3-item lists by retention interval, within 6 points; plateau at chance 1/6")
    void figure8c() {
        var rng = new Random(SEED);
        var mem = Impl.workingMemory(3, ListParseParams.B);
        for (var point : FIG_8C) {
            var y = storedGradient(mem, 3, point[0] * STU_PER_SECOND, STEPS_PER_STU);
            float pct = 100f * wholeListAccuracy(y, NOISE_SD, OUTPUT_THRESHOLD, TRIALS, rng);
            assertEquals(point[1], pct, 6f, "retention " + point[0] + " s");
        }
        var late = storedGradient(mem, 3, 18f * STU_PER_SECOND, STEPS_PER_STU);
        float plateau = wholeListAccuracy(late, NOISE_SD, OUTPUT_THRESHOLD, TRIALS, rng);
        assertEquals(1f / 6f, plateau, 0.01f, "the gradient flattens: order is lost, items are kept");
    }

    @Test
    @DisplayName("Order errors at span are mostly adjacent transpositions (Section 5.4, Figure 7)")
    void transpositionsAreLocal() {
        var y = storedGradient(Impl.workingMemory(6, ListParseParams.B), 6, 0f, STEPS_PER_STU);
        var rng = new Random(SEED);
        var scratch = new float[6];
        var recalled = new int[6];
        long adjacent = 0, remote = 0;
        for (int t = 0; t < TRIALS; t++) {
            int count = recallTrial(y, NOISE_SD, OUTPUT_THRESHOLD, rng, scratch, recalled);
            for (int p = 0; p < count; p++) {
                int d = Math.abs(recalled[p] - p);
                if (d == 1) adjacent++;
                else if (d > 1) remote++;
            }
        }
        assertTrue(adjacent > 0, "no order errors at span");
        assertTrue(adjacent > 5 * remote, "adjacent " + adjacent + " remote " + remote);
    }
}
