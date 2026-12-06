// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.kernel.Signal;
import com.hellblazer.lamina.cortical.pathway.DenseMasking;
import com.hellblazer.lamina.cortical.pathway.FactoredMasking;
import com.hellblazer.lamina.cortical.pathway.Hill;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.MaskingPass;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.Term;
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
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.util.SplittableRandom;
import java.util.concurrent.TimeUnit;

/**
 * RDR-093 P1 (ART-tvzs.14): one masking pass, dense against factored, and the factored pass against a
 * hand-fused loop computing the same factored sum with no pathway machinery. Chunks are every ordered list
 * of 1 to 4 distinct items over 5 items (205) or 9 items (3,609), at B = 1 and B = 3, with the term either
 * Linear (the signal itself) or the Hill signal cARTWORD's masking uses (n = 2, unthresholded, rectified).
 * {@code hillCell} is the same Hill term with a per-cell coefficient array of ones (kit record K1): same
 * values as {@code hill}, so the difference between the two rows is the cost of the per-cell path: at B = 1
 * the flat loop reading one coefficient per member, at B = 3 the cell-by-member loop.
 * Not run by surefire; run with {@code java -cp <test classpath> org.openjdk.jmh.Main MaskingBenchmark}.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class MaskingBenchmark {

    static final Signal HILL = Signal.hill(0f, 2, 0.0625f, true);

    @Param({"5", "9"})
    public int alphabet;

    @Param({"1", "3"})
    public int batch;

    @Param({"linear", "hill", "hillCell"})
    public String term;

    private int n;
    private int items;
    private boolean hill;
    private float[][] table;
    private MaskingPass dense;
    private MaskingPass factored;
    private float[] denseTmp;
    private float[] factoredTmp;
    // hand-fused state
    private float[] size, self, invD, u, sg, m;
    private int[] memStart, memItem;

    @Setup
    public void setup() {
        int[][] ch = FactoredMaskingTest.orderedLists(alphabet, 4);
        n = ch.length;
        items = alphabet;
        hill = term.startsWith("hill");
        float[] g = new float[n * batch];
        SplittableRandom r = new SplittableRandom(42);
        for (int k = 0; k < g.length; k++) {
            g[k] = (float) r.nextDouble();
        }
        table = new float[Source.TABLE_SIZE][];
        table[Source.CUR] = g;
        table[Source.SCRATCH] = new float[n * batch];
        Term t = !hill ? new Linear(1f, Source.cur(0))
                : term.equals("hillCell") ? new Hill(ones(n), Source.cur(0), HILL)
                : new Hill(1f, Source.cur(0), HILL);
        dense = new DenseMasking(t, FactoredMaskingTest.denseKernel(ch, false), n, 0).compile(batch);
        factored = new FactoredMasking(t, ch, items, false, 0).compile(batch);
        denseTmp = new float[dense.tmpSize()];
        factoredTmp = new float[factored.tmpSize()];

        size = new float[n];
        self = new float[n];
        invD = new float[n];
        memStart = new int[n + 1];
        long total = 0;
        long[] cover = new long[items];
        for (int k = 0; k < n; k++) {
            size[k] = ch[k].length;
            total += ch[k].length;
            for (int i : ch[k]) {
                cover[i] += ch[k].length;
            }
            memStart[k + 1] = memStart[k] + ch[k].length;
        }
        memItem = new int[memStart[n]];
        for (int j = 0; j < n; j++) {
            long s = ch[j].length, d = total - s * (1 + s);
            for (int p = 0; p < ch[j].length; p++) {
                memItem[memStart[j] + p] = ch[j][p];
                d += cover[ch[j][p]];
            }
            self[j] = s * (1 + s);
            invD[j] = (float) (1.0 / d);
        }
        u = new float[items];
        sg = new float[n];
        m = new float[n * batch];
        float[] pass = factored().clone(), fused = handFused();
        for (int k = 0; k < pass.length; k++) {
            if (Math.abs(pass[k] - fused[k]) > 1e-4f * Math.max(1f, Math.abs(fused[k]))) {
                throw new IllegalStateException("hand-fused and factored disagree at " + k);
            }
        }
    }

    private static float[] ones(int n) {
        float[] c = new float[n];
        java.util.Arrays.fill(c, 1f);
        return c;
    }

    @Benchmark
    public float[] dense() {
        dense.run(table, denseTmp);
        return table[Source.SCRATCH];
    }

    @Benchmark
    public float[] factored() {
        factored.run(table, factoredTmp);
        return table[Source.SCRATCH];
    }

    /** The same factored sum written out by hand for this one term, member by member. */
    @Benchmark
    public float[] handFused() {
        float[] g = table[Source.CUR];
        for (int b = 0; b < batch; b++) {
            java.util.Arrays.fill(u, 0f);
            float t = 0f;
            for (int k = 0; k < n; k++) {
                float w = g[k * batch + b];
                float s = hill ? Kernels.hill(Kernels.rectified(w, 0f, 0f), 2, 0.0625f) : w;
                sg[k] = s;
                float v = size[k] * s;
                for (int p = memStart[k]; p < memStart[k + 1]; p++) {
                    u[memItem[p]] += v;
                }
                t += v;
            }
            for (int j = 0; j < n; j++) {
                float acc = t;
                for (int p = memStart[j]; p < memStart[j + 1]; p++) {
                    acc += u[memItem[p]];
                }
                m[j * batch + b] = (acc - self[j] * sg[j]) * invD[j];
            }
        }
        return m;
    }

    public static void main(String[] args) throws RunnerException {
        new Runner(new OptionsBuilder().include(MaskingBenchmark.class.getSimpleName()).build()).run();
    }
}
