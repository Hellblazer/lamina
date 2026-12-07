// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import com.hellblazer.lamina.cortical.cartword.CartwordCircuit;
import com.hellblazer.lamina.cortical.cartword.CartwordProtocol;
import com.hellblazer.lamina.cortical.module.AreaPair;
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
 * RDR-095 kit record K57: the staged step's own cost on one circuit. Both arms step cARTWORD's two modules (reading
 * A, the Fig 3 protocol, restarted after 600 ms); {@code plain} through {@code AreaPair.step}'s unstaged path,
 * {@code staged} through an AreaPair given an empty chain, which takes the five-stage path. cARTWORD has no
 * equilibrium population, so the staged arm's phase A' set and equilibrium list are empty, and its extra cost is the
 * second bind, the empty A' passes and the chain call; the two arms step bit for bit alike (StagedStepTest). A circuit
 * with equilibrium populations has no unstaged form to compare against. Not run by surefire; run with
 * {@code java -cp <test classpath> com.hellblazer.lamina.cortical.StagedStepBenchmark}.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(2)
public class StagedStepBenchmark {

    @Param({"1", "3"})
    int batch;

    CartwordCircuit plainCircuit;
    CartwordCircuit stagedCircuit;
    AreaPair plain;
    AreaPair staged;
    CartwordProtocol protocol;
    long runSteps;
    long plainStep;
    long stagedStep;

    @Setup
    public void setup() {
        plainCircuit = new CartwordCircuit(batch);
        stagedCircuit = new CartwordCircuit(batch);
        plain = new AreaPair(plainCircuit.lower(), plainCircuit.upper(), plainCircuit.projection());
        staged = new AreaPair(stagedCircuit.lower(), stagedCircuit.upper(), stagedCircuit.projection(),
                              (lower, upper) -> { });
        if (plain.staged() || !staged.staged()) {
            throw new IllegalStateException("arms do not take the paths they name");
        }
        protocol = CartwordProtocol.fig3();
        runSteps = 600L * protocol.stepsPerMs(); // Fig 3 p. 448: 600 ms trace
    }

    @Benchmark
    public float plain() {
        if (plainStep == runSteps) {
            plainCircuit.reset();
            plainStep = 0;
        }
        float t = protocol.ms(plainStep++);
        for (int b = 0; b < batch; b++) {
            protocol.write(t, plainCircuit.input(), b, batch);
        }
        plain.step(plainCircuit.input(), protocol.dt());
        return plainCircuit.lowerAt(0, 0);
    }

    @Benchmark
    public float staged() {
        if (stagedStep == runSteps) {
            stagedCircuit.reset();
            staged.invalidate();
            stagedStep = 0;
        }
        float t = protocol.ms(stagedStep++);
        for (int b = 0; b < batch; b++) {
            protocol.write(t, stagedCircuit.input(), b, batch);
        }
        staged.step(stagedCircuit.input(), protocol.dt());
        return stagedCircuit.lowerAt(0, 0);
    }

    public static void main(String[] args) throws RunnerException {
        new Runner(new OptionsBuilder().include(StagedStepBenchmark.class.getSimpleName()).build()).run();
    }
}
