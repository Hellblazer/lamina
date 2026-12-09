// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.dynamics.ListParseSubject.Impl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Random;

import static com.hellblazer.lamina.dynamics.ListParseSerialRecall.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Solver tests for the working memory and {@link ListParseSerialRecall}, Grossberg &amp;
 * Pearson (2008) LIST PARSE, against the paper's Figure 8a (whole-list recall by list length) and
 * Figure 8c (whole-list recall of 3-item lists by unrehearsed retention interval). The working memory is
 * {@link ListParseSubject.Impl#workingMemory}: layers 4 and 6 of either circuit, behind
 * {@link ListParseSerialRecall.Memory}.
 *
 * <p>Figure targets were read from the simulation curves of the 2008 technical-report PDF
 * (page 24) rendered at 300 dpi; read-off uncertainty is about ±2 percentage points. Nothing is
 * fitted: the parameters are the paper's Appendix values.
 *
 * <p>Tests moved to {@link ListParseSubject}: 6; legacy-free: 1; legacy-only: 0. The split is decided in
 * code by {@link ListParseSplitTest} (RDR-094 Step 2).
 */
@ExtendWith(ListParseSubject.WeightsUnchanged.class)
class ListParseSerialRecallSolverTest {

    private static final int   STEPS_PER_STU = 1000;
    private static final int   TRIALS        = 100_000;
    private static final long  SEED          = 11L;

    /** Figure 8a simulation curve, percent of lists correct, list lengths 2..10. */
    private static final float[] FIG_8A = {100f, 99f, 95f, 81f, 59f, 31f, 12f, 3f, 1f};
    /** Figure 8c simulation curve, 3-item lists: {retention seconds, percent correct}. */
    private static final float[][] FIG_8C = {
        {0f, 98f}, {1f, 93f}, {2f, 78f}, {3f, 62f}, {4f, 41f}, {5f, 32f}, {6f, 25f},
        {8f, 19f}, {10f, 18f}, {15f, 17f}, {18f, 17.5f}};

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("A0: step() is Eqs (2)-(3) term by term, chunk term omitted")
    void stepMatchesEquations(Impl impl) {
        var rng = new Random(SEED);
        int n = 7;
        var mem = impl.workingMemory(n, ListParseParams.B);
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

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Span-length list stores a primacy gradient above the output threshold")
    void primacyGradientAtSpan(Impl impl) {
        var y = storedGradient(impl.workingMemory(10, ListParseParams.B), 6, 0f, STEPS_PER_STU);
        for (int i = 0; i < y.length; i++) {
            assertTrue(y[i] > OUTPUT_THRESHOLD, "Y_" + i + " = " + y[i]);
            if (i > 0) assertTrue(y[i] < y[i - 1], "primacy broken at " + i);
        }
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Table 3's b = .2 stores recency below threshold, so it cannot produce Figure 8a")
    void table3ValueOfBCannotRecall(Impl impl) {
        var mem = impl.workingMemory(10, ListParseParams.TABLE3_B);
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

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Figure 8a: whole-list recall by list length, 2..10, within 5 points of the paper")
    void figure8a(Impl impl) {
        var rng = new Random(SEED);
        var mem = impl.workingMemory(10, ListParseParams.B);
        var report = new StringBuilder();
        for (int length = 2; length <= 10; length++) {
            var y = storedGradient(mem, length, 0f, STEPS_PER_STU);
            float pct = 100f * wholeListAccuracy(y, NOISE_SD, OUTPUT_THRESHOLD, TRIALS, rng);
            report.append(String.format("L=%d %.1f (paper %.0f)%n", length, pct, FIG_8A[length - 2]));
            assertEquals(FIG_8A[length - 2], pct, 5f, "L=" + length + "\n" + report);
        }
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Figure 8c: 3-item lists by retention interval, within 6 points; plateau at chance 1/6")
    void figure8c(Impl impl) {
        var rng = new Random(SEED);
        var mem = impl.workingMemory(3, ListParseParams.B);
        for (var point : FIG_8C) {
            var y = storedGradient(mem, 3, point[0] * STU_PER_SECOND, STEPS_PER_STU);
            float pct = 100f * wholeListAccuracy(y, NOISE_SD, OUTPUT_THRESHOLD, TRIALS, rng);
            assertEquals(point[1], pct, 6f, "retention " + point[0] + " s");
        }
        var late = storedGradient(mem, 3, 18f * STU_PER_SECOND, STEPS_PER_STU);
        float plateau = wholeListAccuracy(late, NOISE_SD, OUTPUT_THRESHOLD, TRIALS, rng);
        assertEquals(1f / 6f, plateau, 0.01f, "the gradient flattens: order is lost, items are kept");
    }

    @ParameterizedTest
    @EnumSource(Impl.class)
    @DisplayName("Order errors at span are mostly adjacent transpositions (Section 5.4, Figure 7)")
    void transpositionsAreLocal(Impl impl) {
        var y = storedGradient(impl.workingMemory(6, ListParseParams.B), 6, 0f, STEPS_PER_STU);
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
