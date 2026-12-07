// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.cartword.CartwordCircuit;
import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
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
 * RDR-095 Phase 4: the speed of one production LAMINART step (V1 and V2, the staged AreaPair path, FP32, dt 0.1,
 * the CENTRE kernels) at the paper's three lattices: Fig 1 (34 x 16, rows x columns, after the 4-cell pad), Fig 3 (39 x 39) and
 * Figs 4/5 (12 x 51), one stimulus of each ({@code FIG1_LOW_FLANKERS}, {@code FIG3A}, {@code FIG4}). The circuit
 * is built as {@link LaminartGateRuns#kit} builds it, batch 1; the state is warmed by {@link #WARM_STEPS} steps in
 * setup so the measured steps run on a non-zero state, and the benchmark is one {@code step(DT)}. Not run by
 * surefire. It sits in the laminart test package because LaminartGateRuns' kernel builder and LaminartStimuli's
 * rasters are package-private. Run with
 * {@code java -cp <test classpath> org.openjdk.jmh.Main LaminartStepBenchmark} (docs/laminart/bench/run-kit-costs.sh
 * shows the classpath).
 *
 * <p><b>Per-cell figures.</b> The cell is the state value, a variable at one lattice position, per batch member, the
 * unit CartwordStepBenchmark names ("B = 1 (69 values)", {@code CartwordCircuit.MEMBER_STATE}). For LAMINART,
 * {@link #stateValues} is {@code v1().stateSize() + v2().stateSize()} at batch 1: with n = rows x cols and
 * nk = n x 2 orientations, V1 holds v+, v- (n each) and m, z, s, x, y, C (nk each), V2 holds m, z, s, x, y (nk each),
 * so 12 nk values per member. Of these the integrated ones are v+, v- (n), and m, z, s of each area (3 nk x 2):
 * {@link #integratedValues}; x and y of each area are solved at equilibrium each step, C is the simple-cell
 * output. Per-cell ns = ns/op / {@link #stateValues}; the same division of CartwordStepBenchmark's
 * {@code roleKernel} ns/op by {@code CartwordCircuit.MEMBER_STATE x batch} (69 at B = 1) gives cARTWORD's figure,
 * so the two compare as ns per state value per step. A step is not the same work per value in the two circuits
 * (LAMINART's weighted sums read kernel neighbourhoods of the W and H radii, against
 * cARTWORD's small populations), so the ratio compares the kit's cost per stored value, not
 * per multiply-add.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class LaminartStepBenchmark {

    static final int WARM_STEPS = 1000; // engineering: t = 100 at dt 0.1, past the onset transient, state far from rest
    static final int K = LaminartGateRuns.K;
    static final float DT = LaminartGateRuns.DT;

    @Param({"FIG1_LOW_FLANKERS", "FIG3A", "FIG4"})
    String stimulus;

    LaminartCircuit circuit;
    int rows;
    int cols;
    int cells;

    /** State values per batch member of V1 and V2 together (12 nk): the per-cell denominator. */
    public static int stateValues(LaminartStimuli st) {
        var in = st.input();
        var c = circuit(st, in);
        return (c.v1().stateSize() + c.v2().stateSize()) / c.batch();
    }

    /** The integrated state values per member: v+, v- and m, z, s of V1 and of V2 (2 n + 6 nk). */
    public static int integratedValues(LaminartStimuli st) {
        var in = st.input();
        int n = in.rows() * in.cols();
        return 2 * n + 6 * n * K; // engineering: v+ v- plus m z s in two areas
    }

    /** Oriented cells of one area: rows x cols x orientations. */
    public static int orientedCells(LaminartStimuli st) {
        var in = st.input();
        return in.rows() * in.cols() * K;
    }

    /** The cARTWORD figure this is compared with: its state values per member (69), per-cell ns = ns/op / this x batch. */
    public static int cartwordStateValues() { return CartwordCircuit.MEMBER_STATE; }

    static LaminartCircuit circuit(LaminartStimuli st, LaminartStimuli.Input in) {
        var lattice = new LaminartLattice(in.rows(), in.cols(), K);
        var circ = new LaminartCircuit(lattice, 1, LaminartGateRuns.kernels(Bin.CENTRE, false),
                                       LaminartGateRuns.kernels(Bin.CENTRE, true));
        float[] im = new float[in.image().length];
        for (int i = 0; i < im.length; i++) im[i] = (float) in.image()[i];
        circ.stimulus(im, 0, (float) st.attPeak, (float) LaminartStimuli.ATT_ROW, (float) LaminartStimuli.ATT_COL);
        return circ;
    }

    @Setup
    public void setup() {
        var st = LaminartStimuli.valueOf(stimulus);
        var in = st.input();
        rows = in.rows();
        cols = in.cols();
        circuit = circuit(st, in);
        for (int s = 0; s < WARM_STEPS; s++) circuit.step(DT);
        cells = stateValues(st);
        float z = circuit.v1().state()[circuit.stateOffsets()[3] * circuit.batch() + cellOfMax()];
        if (!(z > 0f) || !Float.isFinite(z)) throw new IllegalStateException("state not warmed: max z " + z);
        System.out.printf("LAMINART %s: %d x %d x %d, nk %d, state values/member %d (integrated %d); "
                          + "cARTWORD state values/member %d%n", stimulus, rows, cols, K, rows * cols * K, cells,
                          integratedValues(st), cartwordStateValues());
    }

    private int cellOfMax() {
        int z = circuit.stateOffsets()[3], best = 0, nk = rows * cols * K;
        float[] s = circuit.v1().state();
        for (int i = 1; i < nk; i++) if (s[(z + i) * circuit.batch()] > s[(z + best) * circuit.batch()]) best = i;
        return best;
    }

    @Benchmark
    public float step() {
        circuit.step(DT);
        return circuit.v1().state()[circuit.stateOffsets()[3] * circuit.batch()];
    }

    public static void main(String[] args) throws RunnerException {
        new Runner(new OptionsBuilder().include(LaminartStepBenchmark.class.getSimpleName()).build()).run();
    }
}
