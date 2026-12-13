// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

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

import com.hellblazer.lamina.cortical.pathway.Precision;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * RDR-094 Step 4 (ART-tvzs.15): one step of the KG14 selective field, the role-kernel circuit against the
 * hand-fused {@link Kg14Oracle}, at the chosen gains and step, seed 0's field. {@code items} 5 to 9 give 205,
 * 516, 1,099, 2,080 and 3,609 chunks. Two oracle arms: {@code fusedOracle} takes the feedforward sum as the
 * total less the chunk's own items (an algebraic shortcut the kit does not take), {@code fusedComplement} sums
 * the items outside the chunk as the kit's complement weighted sum does; the kit against the second is the
 * fusion ratio, the first against the second the shortcut's. Every member presents the list 0, 1, 2, 3 from
 * rest; {@code window} {@code full} runs to t = 30 and restarts, covering onsets, crossing and tail;
 * {@code toCrossing} restarts at the list's crossing step, the steps a hold-out pass counts. Each benchmark
 * writes its own input, the same work on every arm. Not run by surefire; run with
 * {@code java -cp <test classpath> com.hellblazer.lamina.cortical.kg14.Kg14StepBenchmark}.
 *
 * <p>RDR-103 Phase 1 Step 3: {@code maxList} 4 builds the field with {@link Kg14Fixture#field} (the probe's weights,
 * lists to 4: {@code items} 6 is 516 chunks); {@code maxList} 5 builds it with {@link Kg14Description#seeded} at seed 0,
 * {@link Kg14Params#CHOSEN} and lists to {@link Kg14Params#LIST_CAP}: the uncalibrated seeded field ({@code
 * ListRecallStudy.field} passes the same description through {@code Kg14CapabilityLearned.calibratedField}, which the
 * step cost does not need; {@code items} 6 is 1,236 chunks). The oracle arms run at {@code maxList} 4 only. {@code roleKernelGated} is {@code roleKernel} with {@link Kg14Gates#ON}; the
 * two are the same step apart from the chunk gate. The lines between the GATES markers are the only ones that name
 * {@code Kg14Gates}, so a revision before the option can be benchmarked by deleting them
 * ({@code docs/list-resonance/bench/run.sh}).
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class Kg14StepBenchmark {

    static final int[] LIST = {0, 1, 2, 3};

    @Param({"5", "6", "7", "8", "9"})
    int items;

    @Param({"1", "3"})
    int batch;

    @Param({"4", "5"})
    int maxList;

    @Param({"full", "toCrossing"})
    String window;

    Kg14Circuit circuit;
    // GATES-BEGIN
    Kg14Circuit gated;
    long gatedStep;
    // GATES-END
    Kg14Circuit learning; // batch 1 only: a law refuses batch above 1 (K60)
    Kg14Oracle oracle;
    Kg14Oracle complement;
    double dt;
    int runSteps;
    long circuitStep;
    long learningStep;
    long oracleStep;
    long complementStep;

    @Setup
    public void setup() {
        Kg14Description d = maxList == Kg14Params.MAX_LIST ? Kg14Fixture.field(0, items)
                                                           : Kg14Description.seeded(items, 0, Kg14Params.CHOSEN, maxList);
        circuit = new Kg14Circuit(d, batch);
        // GATES-BEGIN
        gated = new Kg14Circuit(d, batch, Kg14Gates.ON);
        // GATES-END
        learning = batch == 1 ? new Kg14Circuit(d, 1, Precision.COMPENSATED) : null;
        // the oracle does not model lists of 5, so the oracle arms run at maxList 4 only
        oracle = maxList == Kg14Params.MAX_LIST ? new Kg14Oracle(d, batch) : null;
        complement = maxList == Kg14Params.MAX_LIST ? new Kg14Oracle(d, batch, true) : null;
        dt = Kg14KitTest.STEP;
        if ("full".equals(window)) {
            runSteps = Kg14Protocol.steps(dt);
        } else {
            var pick = Kg14Readout.select(new Kg14Circuit(d, 1), new int[][] {LIST}, dt)[0];
            if (pick.winner() < 0) {
                throw new IllegalStateException("list " + Arrays.toString(LIST) + " does not cross at " + items);
            }
            runSteps = pick.step();
        }
    }

    @Benchmark
    public float roleKernel() {
        if (circuitStep == runSteps) {
            circuit.reset();
            circuitStep = 0;
        }
        float[] in = circuit.input();
        Arrays.fill(in, 0f);
        for (int b = 0; b < batch; b++) {
            Kg14Protocol.write(LIST, circuitStep, dt, in, items, b, batch);
        }
        circuitStep++;
        circuit.step((float) dt);
        return circuit.c(0, 0);
    }

    // GATES-BEGIN
    /** {@link #roleKernel} with the chunk gates on (RDR-103). */
    @Benchmark
    public float roleKernelGated() {
        if (gatedStep == runSteps) {
            gated.reset();
            gatedStep = 0;
        }
        float[] in = gated.input();
        Arrays.fill(in, 0f);
        for (int b = 0; b < batch; b++) {
            Kg14Protocol.write(LIST, gatedStep, dt, in, items, b, batch);
        }
        gatedStep++;
        gated.step((float) dt);
        return gated.c(0, 0);
    }
    // GATES-END

    /**
     * K60: the same step with eq 12 attached (COMPENSATED), batch 1 only; run with
     * {@code Kg14StepBenchmark.roleKernelEq12 -p batch=1}. The weights keep what they learned across restarts of the
     * window (reset restores the state, not the weights); the movement per window is small against the weights.
     */
    @Benchmark
    public float roleKernelEq12() {
        if (learningStep == runSteps) {
            learning.reset();
            learningStep = 0;
        }
        float[] in = learning.input();
        Arrays.fill(in, 0f);
        Kg14Protocol.write(LIST, learningStep, dt, in, items, 0, 1);
        learningStep++;
        learning.step((float) dt);
        return learning.c(0, 0);
    }

    @Benchmark
    public float fusedOracle() {
        if (oracleStep == runSteps) {
            oracle.reset();
            oracleStep = 0;
        }
        float[] in = oracle.input();
        Arrays.fill(in, 0f);
        for (int b = 0; b < batch; b++) {
            Kg14Protocol.write(LIST, oracleStep, dt, in, items, b, batch);
        }
        oracleStep++;
        oracle.step((float) dt);
        return oracle.c(0, 0);
    }

    @Benchmark
    public float fusedComplement() {
        if (complementStep == runSteps) {
            complement.reset();
            complementStep = 0;
        }
        float[] in = complement.input();
        Arrays.fill(in, 0f);
        for (int b = 0; b < batch; b++) {
            Kg14Protocol.write(LIST, complementStep, dt, in, items, b, batch);
        }
        complementStep++;
        complement.step((float) dt);
        return complement.c(0, 0);
    }

    public static void main(String[] args) throws RunnerException {
        // maxList 4 only: the oracle arms do not model lists of 5
        new Runner(new OptionsBuilder().include(Kg14StepBenchmark.class.getSimpleName()).param("maxList", "4").build()).run();
    }
}
