// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import com.hellblazer.lamina.cortical.cartword.CartwordCircuit;
import com.hellblazer.lamina.cortical.cartword.CartwordProtocol;
import com.hellblazer.lamina.cortical.cartword.GateParams;
import com.hellblazer.lamina.cortical.cartword.LowerParams;
import com.hellblazer.lamina.cortical.cartword.UpperParams;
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

import java.util.concurrent.TimeUnit;

/**
 * RDR-093 Phase 2: one step of the role-kernel circuit against the hand-fused oracle, at B = 1 (69 values)
 * and B = 3 (207), driven by the Fig 3 protocol and restarted from the OR-3 state after 600 ms, so the
 * measured steps cover onsets, the overtake and the quiet tail. Each benchmark writes its own input, the
 * same work on both sides. {@code reading} selects reading A (the default, with the {@code HillTimesGate} self
 * term) or the printed readings, on both sides. Not run by surefire; run with {@code java -cp <test classpath> ...CartwordStepBenchmark}.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class CartwordStepBenchmark {

    @Param({"1", "3"})
    int batch;

    @Param({"A", "printed"})
    String reading;

    CartwordCircuit circuit;
    CartwordOracle oracle;
    CartwordProtocol protocol;
    long runSteps;
    long circuitStep;
    long oracleStep;

    @Setup
    public void setup() {
        boolean printed = "printed".equals(reading);
        circuit = printed
                  ? new CartwordCircuit(batch, LowerParams.published(), UpperParams.printed(), GateParams.published())
                  : new CartwordCircuit(batch, LowerParams.published(), UpperParams.readingA(), GateParams.published());
        oracle = new CartwordOracle(batch, printed);
        protocol = printed ? CartwordProtocol.fig3().withAmplitude(CartwordProtocol.PRINTED_AMPLITUDE)
                           : CartwordProtocol.fig3().withAmplitude(CartwordProtocol.READING_A_AMPLITUDE);
        runSteps = 600L * protocol.stepsPerMs(); // Fig 3 p. 448: 600 ms trace
    }

    @Benchmark
    public float roleKernel() {
        if (circuitStep == runSteps) {
            circuit.reset();
            circuitStep = 0;
        }
        float t = protocol.ms(circuitStep++);
        for (int b = 0; b < batch; b++) {
            protocol.write(t, circuit.input(), b, batch);
        }
        circuit.step(protocol.dt());
        return circuit.lowerAt(0, 0);
    }

    @Benchmark
    public float fusedOracle() {
        if (oracleStep == runSteps) {
            oracle.reset();
            oracleStep = 0;
        }
        float t = protocol.ms(oracleStep++);
        for (int b = 0; b < batch; b++) {
            protocol.write(t, oracle.input(), b, batch);
        }
        oracle.step(protocol.dt());
        return oracle.lo[0];
    }

    public static void main(String[] args) throws RunnerException {
        new Runner(new OptionsBuilder().include(CartwordStepBenchmark.class.getSimpleName()).build()).run();
    }
}
