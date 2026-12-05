// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.SumPass;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;

/**
 * RDR-093 P1 (ART-tvzs.14): the bottom-up sum b_J = (c / |J|) Σ_i g_i W_iJ (eq 17's shape) through
 * {@link SumPass}, which walks only each chunk's nonzero weights, against a hand-fused loop over chunk
 * membership. W is item-position weights over every ordered list of 1 to 4 distinct items over 5 items
 * (205 chunks) or 9 items (3,609). Not run by surefire.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class BottomUpBenchmark {

    @Param({"5", "9"})
    public int alphabet;

    @Param({"1", "3"})
    public int batch;

    private int n;
    private float[][] table;
    private SumPass pass;
    private float[] tmp;
    private float[] coef, weight, b;
    private int[] memStart, memItem;

    @Setup
    public void setup() {
        int[][] ch = FactoredMaskingTest.orderedLists(alphabet, 4);
        n = ch.length;
        float[] position = {0.15f, 0.1f, 0.05f, 0.025f};
        float[] w = new float[alphabet * n];
        coef = new float[n];
        memStart = new int[n + 1];
        for (int j = 0; j < n; j++) {
            coef[j] = 70f / ch[j].length;
            memStart[j + 1] = memStart[j] + ch[j].length;
            for (int p = 0; p < ch[j].length; p++) {
                w[ch[j][p] * n + j] = position[p];
            }
        }
        memItem = new int[memStart[n]];
        weight = new float[memStart[n]];
        for (int j = 0; j < n; j++) {
            for (int p = 0; p < ch[j].length; p++) {
                memItem[memStart[j] + p] = ch[j][p];
                weight[memStart[j] + p] = position[p];
            }
        }
        float[] g = new float[alphabet * batch];
        SplittableRandom r = new SplittableRandom(42);
        for (int k = 0; k < g.length; k++) {
            g[k] = (float) r.nextDouble();
        }
        table = new float[Source.TABLE_SIZE][];
        table[Source.CUR] = g;
        table[Source.SCRATCH] = new float[n * batch];
        pass = new SumPass(new WeightedSum(new Linear(1f, Source.cur(0)), w, coef, alphabet, n, 0), batch);
        tmp = new float[pass.tmpSize()];
        b = new float[n * batch];
        float[] viaPass = sumPass().clone(), fused = handFused();
        for (int k = 0; k < fused.length; k++) {
            if (Math.abs(viaPass[k] - fused[k]) > 1e-4f * Math.max(1f, Math.abs(fused[k]))) {
                throw new IllegalStateException("hand-fused and SumPass disagree at " + k);
            }
        }
    }

    @Benchmark
    public float[] sumPass() {
        pass.run(table, tmp);
        return table[Source.SCRATCH];
    }

    @Benchmark
    public float[] handFused() {
        float[] g = table[Source.CUR];
        for (int j = 0; j < n; j++) {
            for (int m = 0; m < batch; m++) {
                float acc = 0f;
                for (int p = memStart[j]; p < memStart[j + 1]; p++) {
                    acc += weight[p] * g[memItem[p] * batch + m];
                }
                b[j * batch + m] = coef[j] * acc;
            }
        }
        return b;
    }
}
