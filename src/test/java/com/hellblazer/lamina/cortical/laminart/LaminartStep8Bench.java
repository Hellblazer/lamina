// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CyclicBarrier;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-101 Phase 1 Step 8: step cost and heap of a production circuit at K = 2 and K = 12, on the kit's lattices, at batch 1,
 * 2 and 6, and the scaling over threads (each thread its own circuit, as Phase 3 runs them). Not JMH: the question is ms per
 * step and retained heap, and the thread sweep needs several circuits in one JVM; a JMH fork per cell would not show the
 * contention between them. Each cell builds the circuit as {@link LaminartCapabilityKit.Kit} does (the kit kernels through
 * {@link LaminartOrientations#kernels}, V1 and V2, {@link LaminartCircuit.Options#PRINT}), loads a bar stimulus, warms the
 * state, and times {@link #REPS} runs of enough steps for {@link #targetMs} each; the figure is the fastest run's ms per step
 * (the run least disturbed by the host), with the slowest beside it.
 *
 * <p>Retained heap is the used heap after a full GC with the circuit held minus the used heap after a full GC before it was
 * built; construction allocation is the thread's allocated bytes over the constructor, which counts the transient boxed lists
 * of {@code LaminartLattice.orientedRows} that the retained figure does not.
 *
 * <p>Run: {@code java -Xmx14g -cp <test classpath> com.hellblazer.lamina.cortical.laminart.LaminartStep8Bench [cells|scale|construct]}
 * (docs/laminart/bench/run-rdr101-step8.sh). The test below is a smoke run on a tiny lattice and is tagged slow.
 */
@Tag("slow")
public class LaminartStep8Bench {

    static final float DT = LaminartGateRuns.DT;
    static final int WARM_STEPS = 100; // engineering: past the onset transient; the cost is not state dependent beyond a non-zero state
    static final int REPS = 3; // engineering
    static double targetMs = 3000; // engineering: each timed run lasts about this long (the smoke test shortens it)

    record Lattice(String name, int rows, int cols) {}

    static final Lattice C2B = new Lattice("20x48", 20, 48);
    static final Lattice C2A = new Lattice("12x52", 12, 52);

    /** A circuit at K planes, batch members all loaded with the same bar-and-line stimulus. */
    static LaminartCircuit build(int rows, int cols, int k, int batch) {
        var lat = new LaminartLattice(rows, cols, k);
        var circ = new LaminartCircuit(lat, batch, LaminartOrientations.kernels(LaminartGateRuns.kernels(Bin.CENTRE, false), k),
                                       LaminartOrientations.kernels(LaminartGateRuns.kernels(Bin.CENTRE, true), k),
                                       LaminartCircuit.Options.PRINT, k == 12 ? new LaminartCircuit.CrossOrientation(LaminartCircuit.A_M, 0f) : null);
        float[] im = new float[rows * cols];
        for (int c = cols / 4; c < 3 * cols / 4; c++) im[(rows / 2) * cols + c] = 1f; // a horizontal line
        for (int r = rows / 4; r < 3 * rows / 4; r++) im[r * cols + cols / 2] = 1f; // and a vertical one across it
        for (int b = 0; b < batch; b++) circ.stimulus(im, b, 1f, rows / 2f, cols / 4f);
        return circ;
    }

    static float maxZ(LaminartCircuit c) {
        float[] s = c.v1().state();
        int z = c.stateOffsets()[3] * c.batch(), nk = c.v1().stateSize() / c.batch(), len = Math.min(s.length - z, nk * c.batch());
        float m = 0f;
        for (int i = 0; i < len; i++) m = Math.max(m, s[z + i]);
        return m;
    }

    static void warm(LaminartCircuit c, int steps) {
        for (int s = 0; s < steps; s++) c.step(DT);
        float z = maxZ(c);
        if (!(z > 0f) || !Float.isFinite(z)) throw new IllegalStateException("state not warmed: max z " + z);
    }

    static long usedAfterGc() {
        for (int i = 0; i < 3; i++) System.gc();
        var rt = Runtime.getRuntime();
        return rt.totalMemory() - rt.freeMemory();
    }

    static long allocated() {
        return ((com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean()).getThreadAllocatedBytes(Thread.currentThread().threadId());
    }

    /** Fastest and slowest of {@link #REPS} timed runs, in ms per step, after a probe sets the run length. */
    static double[] time(LaminartCircuit c) {
        long t0 = System.nanoTime();
        for (int s = 0; s < 5; s++) c.step(DT);
        double probe = (System.nanoTime() - t0) / 5e6;
        int steps = (int) Math.max(10, Math.ceil(targetMs / probe));
        double best = Double.MAX_VALUE, worst = 0;
        for (int r = 0; r < REPS; r++) {
            long t = System.nanoTime();
            for (int s = 0; s < steps; s++) c.step(DT);
            double ms = (System.nanoTime() - t) / 1e6 / steps;
            best = Math.min(best, ms);
            worst = Math.max(worst, ms);
        }
        return new double[]{best, worst, steps};
    }

    static String mb(long bytes) { return String.format(Locale.ROOT, "%.0f", bytes / 1048576.0); }

    /** One thread, one circuit: the cell table. */
    static void cells(int[] ks, Lattice[] lattices, int[] batches, int warm) {
        System.out.println("| K | lattice | batch | ms/step (best, worst) | ms per settle-step | construction alloc MB | retained MB constructed | retained MB warm | retained MB per member |");
        System.out.println("|---|---|---|---|---|---|---|---|---|");
        for (int k : ks) {
            for (var l : lattices) {
                for (int b : batches) {
                    long base = usedAfterGc();
                    long a0 = allocated();
                    var c = build(l.rows(), l.cols(), k, b);
                    long alloc = allocated() - a0;
                    long constructed = usedAfterGc() - base;
                    warm(c, warm);
                    long warmed = usedAfterGc() - base;
                    var t = time(c);
                    System.out.printf(Locale.ROOT, "| %d | %s | %d | %.2f (%.2f) | %.2f | %s | %s | %s | %s |%n", k, l.name(), b, t[0], t[1],
                                      t[0] / b, mb(alloc), mb(constructed), mb(warmed), mb(warmed / b));
                    System.out.flush();
                    c = null;
                }
            }
        }
    }

    /** T threads, each its own circuit of the given batch, stepping together: per-thread ms/step and the settle-steps per second. */
    static void scale(int k, Lattice l, int batch, int[] threads, int warm) throws Exception {
        for (int nt : threads) {
            long base = usedAfterGc();
            var circuits = new ArrayList<LaminartCircuit>();
            for (int i = 0; i < nt; i++) {
                var c = build(l.rows(), l.cols(), k, batch);
                warm(c, warm);
                circuits.add(c);
            }
            long held = usedAfterGc() - base;
            var barrier = new CyclicBarrier(nt);
            double[] ms = new double[nt];
            List<Thread> ts = new ArrayList<>();
            for (int i = 0; i < nt; i++) {
                final int id = i;
                var th = new Thread(() -> {
                    try {
                        var c = circuits.get(id);
                        barrier.await();
                        double best = Double.MAX_VALUE;
                        int steps = k == 12 ? 40 : 200;
                        for (int r = 0; r < REPS; r++) {
                            barrier.await();
                            long t = System.nanoTime();
                            for (int s = 0; s < steps; s++) c.step(DT);
                            best = Math.min(best, (System.nanoTime() - t) / 1e6 / steps);
                        }
                        ms[id] = best;
                    } catch (Exception e) {
                        throw new IllegalStateException(e);
                    }
                });
                ts.add(th);
                th.start();
            }
            for (var th : ts) th.join();
            double mean = 0, worst = 0;
            for (double m : ms) {
                mean += m / nt;
                worst = Math.max(worst, m);
            }
            System.out.printf(Locale.ROOT, "| %d | %s | %d | %d | %.2f (%.2f) | %.1f | %s | %s |%n", k, l.name(), batch, nt, mean, worst,
                              1000.0 * nt * batch / worst, mb(held), mb(held / nt));
            System.out.flush();
            circuits.clear();
        }
    }

    /** Construction alone, for a run under a small -Xmx: prints that it fit. */
    static void construct(int k, Lattice l) {
        long a0 = allocated();
        var c = build(l.rows(), l.cols(), k, 1);
        System.out.printf(Locale.ROOT, "constructed K = %d %s batch 1 under max heap %s MB, allocated %s MB, circuit %s%n", k, l.name(),
                          mb(Runtime.getRuntime().maxMemory()), mb(allocated() - a0), c.batch());
    }

    public static void main(String[] args) throws Exception {
        String mode = args.length > 0 ? args[0] : "cells";
        switch (mode) {
            case "cells" -> cells(new int[]{2, 12}, new Lattice[]{C2B, C2A}, new int[]{1, 2, 6}, WARM_STEPS);
            case "scale" -> {
                System.out.println("| K | lattice | batch | threads | ms/step per thread mean (worst) | settle-steps/s aggregate | retained MB total | per circuit |");
                System.out.println("|---|---|---|---|---|---|---|---|");
                scale(12, C2B, 1, new int[]{1, 2, 4, 6, 8}, WARM_STEPS);
                scale(12, C2B, 6, new int[]{1, 2, 4, 8}, WARM_STEPS);
                scale(2, C2B, 1, new int[]{1, 4, 8}, WARM_STEPS);
            }
            case "construct" -> {
                construct(12, C2B);
                construct(12, C2A);
            }
            default -> throw new IllegalArgumentException(mode);
        }
    }

    @Test
    void smoke() throws Exception {
        targetMs = 50;
        for (int k : new int[]{2, 12}) {
            var c = build(6, 8, k, 2);
            warm(c, 20);
            var t = time(c);
            assertTrue(t[0] > 0 && Double.isFinite(t[0]));
            assertTrue(usedAfterGc() > 0);
        }
        scale(12, new Lattice("6x8", 6, 8), 1, new int[]{2}, 5);
    }
}
