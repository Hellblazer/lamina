// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartData.Kernel;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-095 Phase 3 figure-gate runs (ART-q1c2.2.11). For every gated stimulus and every kernel reading (the reading
 * in force, {@link Bin#CENTRE}, and the three sensitivity readings of 095-phase0), the production LaminartCircuit (V1
 * and V2, FP32) runs from rest to readout rule 3's cap, t = 10000 at dt 0.1 (the FP32 kit does not reach 1e-7), and
 * the FP64 copy runs from rest to 1e-7 or the cap. Each run's readout ({@link LaminartReadout}) is written under
 * target/laminart-gates/BIN/STIM.txt; nothing here reads a gate file or scores a gate. The one figure printed is the
 * FP32 error at the readout values at the reading in force, max |kit - FP64| per stimulus, whose treatment is
 * stated before scoring (dyad_rdr/095-gate-readout). The copy's maximum lambda dt per population is written beside it
 * (the stiffness repeat at the readings in force).
 *
 * <p>Run: {@code ./mvnw -q test -Dtest=LaminartGateRuns -Dsurefire.excludedGroups=none} through lab-remote.
 * {@code -Dlaminart.gates.bins=CENTRE} limits the readings; {@code -Dlaminart.gates.steps} shortens both runs (for a
 * smoke run only; the gates read the full run).
 */
@Tag("slow")
class LaminartGateRuns {

    static final float DT = .1f; // 095-phase0 Step 3: dt 0.1, set by the stiffness rule
    static final int CAP_STEPS = 100_000; // engineering: readout rule 3's cap, t = 10000, at dt 0.1
    static final double CONVERGED = 1e-7; // 095-phase0 readout rule 3
    static final int K = 2;
    static final Path OUT = Path.of("target", "laminart-gates");

    static final LaminartStimuli[][] GROUPS = {
        {LaminartStimuli.FIG1_LOW_FLANKERS, LaminartStimuli.FIG1_LOW_ALONE, LaminartStimuli.FIG1_HIGH_FLANKERS,
         LaminartStimuli.FIG1_HIGH_ALONE},
        {LaminartStimuli.FIG3A, LaminartStimuli.FIG3B, LaminartStimuli.FIG3C},
        {LaminartStimuli.FIG4, LaminartStimuli.FIG5}};

    static Kernel[][] wSet(String base, Bin bin) {
        Kernel r1k1 = LaminartData.kernel(base + "-r1-k1", bin), r2k1 = LaminartData.kernel(base + "-r2-k1", bin);
        Kernel[][] out = new Kernel[K][K];
        out[0][0] = r1k1;
        out[1][0] = r2k1;
        out[1][1] = r1k1.rot90();
        out[0][1] = r2k1.rot90();
        return out;
    }

    /** The kernels of one area at a reading, as the FP64 copy builds them. */
    static LaminartKernels kernels(Bin bin, boolean v2) {
        Kernel[][] wp = wSet("w-plus", bin), wm = wSet("w-minus", bin);
        String h = v2 ? "h-v2" : "h-v1";
        Kernel[] hk = {LaminartData.kernel(h + "-r1-k1", bin), LaminartData.kernel(h + "-r2-k2", bin)};
        return new LaminartKernels(wp[0][0].n() / 2, (r, k, dr, dc) -> LaminartV1ExpressionTest.at(wp[r][k], dr, dc),
                                   (r, k, dr, dc) -> LaminartV1ExpressionTest.at(wm[r][k], dr, dc), hk[0].n() / 2,
                                   (r, k, dr, dc) -> LaminartV1ExpressionTest.at(hk[k], dr, dc));
    }

    /** The kit's readout per member after the cap; the last entry of each is the final max |dz/dt| (z, both areas). */
    static double[][] kit(LaminartStimuli[] group, Bin bin, int steps) {
        var in0 = group[0].input();
        int rows = in0.rows(), cols = in0.cols(), batch = group.length;
        var lattice = new LaminartLattice(rows, cols, K);
        var circ = new LaminartCircuit(lattice, batch, kernels(bin, false), kernels(bin, true));
        for (int b = 0; b < batch; b++) {
            var in = group[b].input();
            float[] im = new float[in.image().length];
            for (int i = 0; i < im.length; i++) im[i] = (float) in.image()[i];
            circ.stimulus(im, b, (float) group[b].attPeak, (float) LaminartStimuli.ATT_ROW,
                          (float) LaminartStimuli.ATT_COL);
        }
        int z = circ.stateOffsets()[3], nk = lattice.cells();
        float[] before = new float[nk * batch];
        for (int s = 0; s < steps; s++) {
            if (s == steps - 1) System.arraycopy(circ.v1().state(), z * batch, before, 0, nk * batch);
            circ.step(DT);
        }
        float[] st = circ.v1().state();
        double[][] out = new double[batch][];
        for (int b = 0; b < batch; b++) {
            final int m = b;
            double[] read = LaminartReadout.read(group[b], rows, cols,
                                                 (r, c, k) -> st[(z + lattice.index(r, c, k)) * batch + m]);
            double rate = 0;
            for (int i = 0; i < nk; i++) {
                rate = Math.max(rate, Math.abs(st[(z + i) * batch + b] - before[i * batch + b]) / DT);
            }
            out[b] = append(read, rate);
        }
        return out;
    }

    /** The FP64 copy from rest to 1e-7 or the cap (RDR-095's rule: a cap in steps, no rerun, no stiffness restart). */
    static LaminartRun.Result copyRun(LaminartStimuli st, Bin bin, int cap) {
        return LaminartRun.run(() -> st.build(bin, false), LaminartRun.Spec.rdr095(cap));
    }

    /** The FP64 copy's readout from rest to 1e-7 or the cap; appended: t, converged (1 or 0), max lambda dt v, m, z, s. */
    static double[] copy(LaminartStimuli st, Bin bin, int cap) { return copyLine(st, copyRun(st, bin, cap)); }

    /** The fp64 file's values for a finished run: readout..., t, converged (1 or 0), max lambda dt v, m, z, s. */
    static double[] copyLine(LaminartStimuli st, LaminartRun.Result run) {
        var eq = run.eq();
        double[] read = LaminartRun.readout(st, eq);
        double[] tail = {run.t(), run.converged() ? 1 : 0, eq.maxLambdaDt[0], eq.maxLambdaDt[1], eq.maxLambdaDt[2],
                         eq.maxLambdaDt[3]};
        double[] out = new double[read.length + tail.length];
        System.arraycopy(read, 0, out, 0, read.length);
        System.arraycopy(tail, 0, out, read.length, tail.length);
        return out;
    }

    /**
     * The run record (STIM.fp64-run.txt), written beside the fp64 file whose line format it leaves unchanged: the
     * parameters and kernel reading the run used (so a seed-3 run is not mistaken for CENTRE), the outcome, t, dt, the end
     * t, whether the run went on to the 40000 rerun, the stiffness restarts, the max lambda dt per population, the readout,
     * the sampled trajectory if there was one, and layer 6 x and layer 4 y per cell for V1 and V2 (RDR-096 A1a reads
     * these) from the state at the end of stepping. Cell order is the copy's: index k * rows * cols + row * cols + col, k
     * the orientation plane. One tag then the values per line.
     */
    static String runRecord(double[] readout, LaminartRun.Result run) {
        var eq = run.eq();
        var sb = new StringBuilder("# run record: parameters, kernel reading, outcome, t, dt, end-t, rerun-to-40000 (1/0), stiffness"
                                   + " halvings, max lambda dt v m z s, readout, samples (t then readout), then x (layer 6) and y"
                                   + " (layer 4) per cell, V1 then V2, at end-t; cell index k*rows*cols + row*cols + col;"
                                   + " lattice " + eq.rows + " x " + eq.cols + "\n");
        var p = eq.params;
        sb.append(line("params", new double[] {p.tPlusV2Scale(), p.v21(), p.v12Y(), p.lambda(), p.kernelSeed()}));
        sb.append("bin ").append(eq.bin).append('\n');
        sb.append("outcome ").append(run.outcome()).append('\n');
        sb.append(line("t", new double[] {run.t()})).append(line("dt", new double[] {run.dt()}));
        sb.append(line("end-t", new double[] {run.endT()}));
        sb.append(line("rerun", new double[] {run.rerun() ? 1 : 0})).append(line("halvings", new double[] {run.halvings()}));
        sb.append(line("lambda-dt", eq.maxLambdaDt)).append(line("readout", readout));
        for (int i = 0; i < run.samples().size(); i++) {
            double[] v = run.samples().get(i);
            double[] row = new double[v.length + 1];
            row[0] = run.sampleT().get(i);
            System.arraycopy(v, 0, row, 1, v.length);
            sb.append(line("sample-" + (i + 1), row));
        }
        sb.append(line("x1", eq.v1.x)).append(line("y1", eq.v1.y)).append(line("x2", eq.v2.x)).append(line("y2", eq.v2.y));
        return sb.toString();
    }

    /** A run record's lines by tag; the outcome and bin lines are under "outcome" and "bin" as their ordinals. */
    static java.util.Map<String, double[]> parseRunRecord(String text) {
        var out = new java.util.HashMap<String, double[]>();
        for (String l : text.split("\n")) {
            if (l.startsWith("#") || l.isBlank()) continue;
            String[] t = l.trim().split(" ");
            if (t[0].equals("outcome")) {
                out.put("outcome", new double[] {LaminartRun.Outcome.valueOf(t[1]).ordinal()});
                continue;
            }
            if (t[0].equals("bin")) {
                out.put("bin", new double[] {Bin.valueOf(t[1]).ordinal()});
                continue;
            }
            double[] v = new double[t.length - 1];
            for (int i = 1; i < t.length; i++) v[i - 1] = Double.parseDouble(t[i]);
            out.put(t[0], v);
        }
        return out;
    }

    static double[] append(double[] a, double v) {
        double[] o = java.util.Arrays.copyOf(a, a.length + 1);
        o[a.length] = v;
        return o;
    }

    static String line(String tag, double[] v) {
        var sb = new StringBuilder(tag);
        for (double x : v) sb.append(' ').append(String.format(Locale.ROOT, "%.9g", x));
        return sb.append('\n').toString();
    }

    static void write(Path p, String s) {
        try {
            Files.createDirectories(p.getParent());
            Files.writeString(p, s);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Test
    void runEveryStimulusAtEveryReading() throws Exception {
        String binsProp = System.getProperty("laminart.gates.bins", "CENTRE,FLOOR,CEILING,ZERO_AT_HALF");
        int steps = Integer.getInteger("laminart.gates.steps", CAP_STEPS);
        List<Bin> bins = new ArrayList<>();
        for (String s : binsProp.split(",")) bins.add(Bin.valueOf(s.trim()));
        ExecutorService pool = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
        List<Future<?>> jobs = new ArrayList<>();
        List<LaminartRun.Result> runs = java.util.Collections.synchronizedList(new ArrayList<>());
        for (Bin bin : bins) {
            for (LaminartStimuli[] group : GROUPS) {
                jobs.add(pool.submit(() -> {
                    double[][] r = kit(group, bin, steps);
                    for (int b = 0; b < group.length; b++) {
                        write(OUT.resolve(bin.name()).resolve(group[b].name() + ".kit.txt"),
                              "# readout..., final max |dz/dt| (V1 z) at step " + steps + ", dt 0.1\n"
                              + line("kit", r[b]));
                    }
                }));
                for (LaminartStimuli st : group) {
                    jobs.add(pool.submit(() -> {
                        var run = copyRun(st, bin, steps);
                        runs.add(run);
                        write(OUT.resolve(bin.name()).resolve(st.name() + ".fp64.txt"),
                              "# readout..., t, converged, max lambda dt v m z s\n" + line("fp64", copyLine(st, run)));
                        write(OUT.resolve(bin.name()).resolve(st.name() + ".fp64-run.txt"), runRecord(LaminartRun.readout(st, run.eq()), run));
                    }));
                }
            }
        }
        for (Future<?> f : jobs) f.get();
        pool.shutdown();
        System.out.println("FP64 copy runs: " + LaminartRun.Tally.of(runs));
        if (bins.contains(Bin.CENTRE)) {
            var sb = new StringBuilder("# FP32 error at the readout values, reading in force: max |kit - FP64| per stimulus\n");
            for (LaminartStimuli[] group : GROUPS) {
                for (LaminartStimuli st : group) {
                    double[] kit = values(OUT.resolve("CENTRE").resolve(st.name() + ".kit.txt"));
                    double[] cp = values(OUT.resolve("CENTRE").resolve(st.name() + ".fp64.txt"));
                    int len = kit.length - 1;
                    double err = 0;
                    for (int i = 0; i < len; i++) {
                        assertTrue(Double.isFinite(kit[i]), st + " kit readout not finite");
                        err = Math.max(err, Math.abs(kit[i] - cp[i]));
                    }
                    sb.append(String.format(Locale.ROOT, "%s %.3e kit-rate %.3e fp64-t %.1f converged %d%n", st, err,
                                            kit[len], cp[len], (int) cp[len + 1]));
                }
            }
            write(OUT.resolve("fp32-readout-error.txt"), sb.toString());
            System.out.print(sb);
        }
    }

    static double[] values(Path p) throws IOException {
        for (String l : Files.readAllLines(p)) {
            if (l.startsWith("#")) continue;
            String[] t = l.trim().split(" ");
            double[] v = new double[t.length - 1];
            for (int i = 1; i < t.length; i++) v[i - 1] = Double.parseDouble(t[i]);
            return v;
        }
        throw new IOException("no values in " + p);
    }
}
