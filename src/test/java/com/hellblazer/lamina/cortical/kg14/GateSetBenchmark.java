// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kernel.Signal;
import com.hellblazer.lamina.cortical.pathway.GateSet;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Source;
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

import java.util.concurrent.TimeUnit;

/**
 * RDR-103 Phase 1 Step 3 (Key Discovery 19): {@link GateSet#update} of the chunk layer's one gate alone, over every
 * chunk and member of a field of {@code chunks} slots, as the chunk layer's cell loop calls it. The gate is the one
 * {@link Kg14Circuit} adds with {@link Kg14Gates#ON}: the item gate's constants, source {@code c} through a
 * threshold-linear signal at 0, {@code z} in the cells after {@code c}. {@code c} is held (the table is not swapped),
 * so every call does the same work. Nothing is allocated in the benchmark method. Not run by surefire; run with
 * {@code org.openjdk.jmh.Main GateSetBenchmark}.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class GateSetBenchmark {

    /** 516 chunks is six items with lists to 4; 1,236 is six items with lists to 5. */
    @Param({"516", "1236"})
    int chunks;

    @Param({"1", "3"})
    int batch;

    GateSet gates;
    float[][] table;
    float[] next;

    @Setup
    public void setup() {
        gates = new GateSet(new Habituated(Kg14Params.EPS, Kg14Params.LAMBDA, Kg14Params.MU, chunks * batch,
                                           Source.cur(0), Signal.thresholdLinear(0f)));
        table = new float[Source.TABLE_SIZE][];
        float[] cur = new float[2 * chunks * batch]; // engineering: [c][z]
        for (int k = 0; k < chunks * batch; k++) {
            cur[k] = ((k * 37) % 100) / 100f - 0.2f; // engineering: c over -0.2 to 0.8, some below threshold
            cur[chunks * batch + k] = 0.5f; // engineering: z mid-range
        }
        table[Source.CUR] = cur;
        next = new float[cur.length];
    }

    @Benchmark
    public float update() {
        for (int i = 0; i < chunks; i++) {
            for (int b = 0; b < batch; b++) {
                gates.update(table, next, i * batch + b, (float) Kg14KitTest.STEP);
            }
        }
        return next[chunks * batch];
    }
}
