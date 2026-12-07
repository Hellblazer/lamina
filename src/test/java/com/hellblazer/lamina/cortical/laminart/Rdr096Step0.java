// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Supplier;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * The run configuration and runner of RDR-096 Phase 1 Step 0 (ART-7l1h.3; design of record: dyad
 * docs/rdr/RDR-096, "Phase 1: Diagnostics", Step 0, "Pass rule" controls). Three run groups, 236 FP64 runs, all under
 * {@link Spec#RDR096} through {@link LaminartRun}:
 * <ul>
 * <li>{@link Group#PRINTED}: the printed model from rest at the four kernel readings on the 11 calibration stimuli (44),
 *     and at {@link #PAD8} on the four Fig 1 stimuli (16). They give every variant its second start.
 * <li>{@link Group#POSITIVE}: V2 T+ scale 1.0, four readings, 11 stimuli, two starts (88): from rest, and from the
 *     printed model's converged state on the same stimulus and reading. The FIG1_PAD stimuli are not part of it: the
 *     RDR counts 4 x 11 x 2 = 88 and the control reads Fig 1b at the default pad.
 * <li>{@link Group#POWER}: kernel draws 1 to 8 from rest on the 11 stimuli (88).
 * </ul>
 * The 11 are the nine of RDR-095 and Figs 4 and 5 with attention off (peak 0), named {@code FIG4_ATT_OFF} and
 * {@code FIG5_ATT_OFF} here.
 *
 * <p>Output layout (docs/laminart/rdr-096/ledger.md): {@code step0/<case>/[<READING>/]<STIM>.<start>.fp64.txt} (the
 * RDR-095 line format) and {@code .fp64-run.txt} (the run record of {@link LaminartGateRuns#runRecord}); case is
 * {@code printed}, {@code printed-pad8}, {@code positive-tplus-1.0} or {@code draw-<seed>}; a draw has no reading
 * directory. A printed run that converged also writes {@code <STIM>.rest.fp64-state.gz}, the full state a second start
 * loads ({@link #writeState}): it holds what {@link LaminartEquations#loadState} reads (LGN v, and m, z, s, hF of both
 * areas), in binary, so the second start is the printed run's state exactly and does not depend on another host's
 * floating point. The run record, written last, marks a run complete. A second start whose printed run did not converge
 * writes {@code <STIM>.<start>.fp64-refused.txt} instead; a run writes one of the two, and writing either deletes the
 * other, so a stale file of an earlier attempt cannot contradict the new one.
 */
final class Rdr096Step0 {

    private Rdr096Step0() {}

    static final Path ROOT = Path.of("docs", "laminart", "rdr-096", "step0");
    /** The run rule of every Step 0 run (convergence 1e-7, cap 10000, rerun to 40000, stiffness check): the variants' rule. */
    static final Spec SPEC = Spec.RDR096;
    /** A6's FIG1_PAD reading, declared in the ledger (ART-7l1h.1, item 7) before any run. */
    static final int PAD8 = 8;
    static final int DEFAULT_PAD = LaminartStimuli.FIG1_PAD;
    static final double POSITIVE_TPLUS = 1.0;
    static final int DRAWS = Rdr096PassRule.DRAWS;
    static final Bin[] READINGS = Bin.values();

    // ---------------------------------------------------------------- the stimuli

    /** A calibration stimulus: the {@link LaminartStimuli} and the attention peak it runs at. */
    record Stim(String name, LaminartStimuli st, double attPeak) {
        boolean fig1() { return st.fig1; }
    }

    private static Stim of(LaminartStimuli s) { return new Stim(s.name(), s, s.attPeak); }

    private static Stim attOff(LaminartStimuli s) { return new Stim(s.name() + "_ATT_OFF", s, 0); }

    /** The 11: Figs 1, 3, 4 and 5 as gated, then Figs 4 and 5 with attention off. */
    static final List<Stim> CALIBRATION = List.of(
        of(LaminartStimuli.FIG1_LOW_FLANKERS), of(LaminartStimuli.FIG1_LOW_ALONE), of(LaminartStimuli.FIG1_HIGH_FLANKERS),
        of(LaminartStimuli.FIG1_HIGH_ALONE), of(LaminartStimuli.FIG3A), of(LaminartStimuli.FIG3B),
        of(LaminartStimuli.FIG3C), of(LaminartStimuli.FIG4), of(LaminartStimuli.FIG5), attOff(LaminartStimuli.FIG4),
        attOff(LaminartStimuli.FIG5));

    static Stim stim(String name) {
        return CALIBRATION.stream().filter(s -> s.name().equals(name)).findFirst()
                          .orElseThrow(() -> new IllegalArgumentException("no calibration stimulus " + name));
    }

    // ---------------------------------------------------------------- the runs

    enum Group {
        PRINTED, POSITIVE, POWER;

        String id() { return name().toLowerCase(Locale.ROOT); }

        static Group of(String id) {
            for (Group g : values()) if (g.id().equals(id.trim().toLowerCase(Locale.ROOT))) return g;
            throw new IllegalArgumentException("unknown run group " + id + " (printed, positive, power)");
        }
    }

    enum Start {
        REST, PRINTED;

        String id() { return name().toLowerCase(Locale.ROOT); }
    }

    /**
     * One run. {@code bin} is the kernel reading, CENTRE for a draw ({@code seed} above 0, which has no reading);
     * {@code tPlus} is V2's T+ scale; {@code pad} the Fig 1 pad.
     */
    record Run(Group group, Bin bin, int seed, Stim stim, int pad, double tPlus, Start start) {

        Params params() { return Params.PRINTED.withTPlusV2Scale(tPlus).withKernelSeed(seed); }

        String caseName() {
            return switch (group) {
                case PRINTED -> pad == DEFAULT_PAD ? "printed" : "printed-pad" + pad;
                case POSITIVE -> "positive-tplus-" + tPlus;
                case POWER -> "draw-" + seed;
            };
        }

        Path dir(Path root) {
            Path c = root.resolve(caseName());
            return seed > 0 ? c : c.resolve(bin.name());
        }

        String base() { return stim.name() + "." + start.id(); }

        Path fp64(Path root) { return dir(root).resolve(base() + ".fp64.txt"); }

        /** The run record, written last: its presence says the run is complete. */
        Path record(Path root) { return dir(root).resolve(base() + ".fp64-run.txt"); }

        /** What a second start writes instead of a record when the printed model's run did not converge. */
        Path refusal(Path root) { return dir(root).resolve(base() + ".fp64-refused.txt"); }

        /** The printed model's converged state on this stimulus and reading (written by the printed group). */
        Path state(Path root) { return dir(root).resolve(stim.name() + ".rest.fp64-state.gz"); }

        /** The printed run this run's second start reads: same stimulus, reading and pad, T+ 0.625, from rest. */
        Run partner() { return new Run(Group.PRINTED, bin, 0, stim, pad, Params.PRINTED.tPlusV2Scale(), Start.REST); }

        int cells() { var in = stim.st().input(pad); return in.rows() * in.cols(); }

        /** Identity written into a state file and checked on load, so a second start cannot read another run's state. */
        String key() { return group.id() + "/" + caseName() + "/" + bin + "/" + stim.name() + "/" + start.id() + "/" + params(); }
    }

    /** The printed model from rest on a stimulus at a reading and pad. */
    static Run printedRun(Bin bin, Stim s, int pad) {
        return new Run(Group.PRINTED, bin, 0, s, pad, Params.PRINTED.tPlusV2Scale(), Start.REST);
    }

    /** V2 T+ 1.0 on a stimulus at a reading, from rest or from the printed model's state. */
    static Run positiveRun(Bin bin, Stim s, Start start) {
        return new Run(Group.POSITIVE, bin, 0, s, DEFAULT_PAD, POSITIVE_TPLUS, start);
    }

    /** Kernel draw {@code seed} (1 to 8) from rest. */
    static Run drawRun(int seed, Stim s) {
        return new Run(Group.POWER, Bin.CENTRE, seed, s, DEFAULT_PAD, Params.PRINTED.tPlusV2Scale(), Start.REST);
    }

    /** The runs of a group, in a fixed order (readings, then stimuli, then starts). */
    static List<Run> runs(Group g) {
        var out = new ArrayList<Run>();
        switch (g) {
            case PRINTED -> {
                for (Bin b : READINGS) for (Stim s : CALIBRATION) out.add(printedRun(b, s, DEFAULT_PAD));
                for (Bin b : READINGS) for (Stim s : CALIBRATION) if (s.fig1()) out.add(printedRun(b, s, PAD8));
            }
            case POSITIVE -> {
                for (Bin b : READINGS) for (Stim s : CALIBRATION) for (Start st : Start.values()) {
                    out.add(positiveRun(b, s, st));
                }
            }
            case POWER -> {
                for (int seed = 1; seed <= DRAWS; seed++) for (Stim s : CALIBRATION) out.add(drawRun(seed, s));
            }
        }
        return List.copyOf(out);
    }

    // ---------------------------------------------------------------- the model a run builds

    /** What a run builds and reads; {@link #REAL} is the stimulus, the test fixtures replace it. */
    interface Model {
        LaminartEquations build(Run run);

        double[] readout(Run run, LaminartEquations eq);

        Model REAL = new Model() {
            @Override
            public LaminartEquations build(Run run) {
                return run.stim().st().build(run.bin(), false, run.params(), run.pad(), run.stim().attPeak());
            }

            @Override
            public double[] readout(Run run, LaminartEquations eq) { return LaminartRun.readout(run.stim().st(), eq); }
        };
    }

    // ---------------------------------------------------------------- the printed state a second start loads

    private static final String STATE_MAGIC = "rdr096-step0-state 1";

    /** The state a second start loads: the LGN v, and m, z, s and hF of V1 and V2. */
    static double[][] stateArrays(LaminartEquations eq) {
        return new double[][] {eq.vPlus, eq.vMinus, eq.v1.m, eq.v1.z, eq.v1.s, eq.v1.hF, eq.v2.m, eq.v2.z, eq.v2.s,
                               eq.v2.hF};
    }

    /** Writes the state of a finished printed run (gzipped big-endian doubles, exact), tagged with the run's identity. */
    static void writeState(Path file, Run printedRun, LaminartEquations eq) {
        var bytes = new ByteArrayOutputStream();
        try (var out = new DataOutputStream(new GZIPOutputStream(bytes))) {
            out.writeUTF(STATE_MAGIC);
            out.writeUTF(printedRun.key());
            out.writeInt(eq.rows);
            out.writeInt(eq.cols);
            double[][] arrays = stateArrays(eq);
            out.writeInt(arrays.length);
            for (double[] a : arrays) {
                out.writeInt(a.length);
                for (double v : a) out.writeDouble(v);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        writeAtomic(file, bytes.toByteArray());
    }

    /**
     * Overwrites the state of {@code target}, a copy of the printed run built on the same stimulus, with the file's,
     * after checking that the file is {@code printedRun}'s own state and the lattice and array sizes match.
     */
    static void readState(Path file, Run printedRun, LaminartEquations target) {
        byte[] data;
        try {
            data = Files.readAllBytes(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        try (var in = new DataInputStream(new GZIPInputStream(new ByteArrayInputStream(data)))) {
            if (!STATE_MAGIC.equals(in.readUTF())) throw new IllegalStateException(file + " is not a step0 state file");
            String key = in.readUTF();
            if (!key.equals(printedRun.key())) {
                throw new IllegalStateException(file + " holds the state of " + key + ", not of " + printedRun.key());
            }
            int rows = in.readInt(), cols = in.readInt();
            if (rows != target.rows || cols != target.cols) {
                throw new IllegalStateException(file + " is a " + rows + " x " + cols + " lattice, the run's is "
                                                + target.rows + " x " + target.cols);
            }
            double[][] arrays = stateArrays(target);
            if (in.readInt() != arrays.length) throw new IllegalStateException(file + ": wrong number of arrays");
            for (double[] a : arrays) {
                if (in.readInt() != a.length) throw new IllegalStateException(file + ": wrong array length");
                for (int i = 0; i < a.length; i++) a[i] = in.readDouble();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // ---------------------------------------------------------------- executing a run

    /**
     * A run's end, without the copy ({@code result.eq()} is null): the outcome, time, rerun and halvings, for the tally.
     * {@code refused} is set, and {@code result} null, for a second start whose printed run did not converge: RDR-096
     * refuses a second start from a state that is not converged.
     */
    record Summary(Run run, LaminartRun.Result result, String refused, boolean skipped) {}

    static LaminartRun.Result stripped(LaminartRun.Result r) {
        return new LaminartRun.Result(r.outcome(), null, r.steps(), r.dt(), r.t(), r.rerun(), r.halvings(), r.endSteps(),
                                      r.endT(), List.of(), List.of(), null);
    }

    /** The fp64 file's values: readout..., t, converged (1/0), max lambda dt of v, m, z, s (the RDR-095 format). */
    static String fp64Text(double[] readout, LaminartRun.Result run) {
        var eq = run.eq();
        double[] tail = {run.t(), run.converged() ? 1 : 0, eq.maxLambdaDt[0], eq.maxLambdaDt[1], eq.maxLambdaDt[2],
                         eq.maxLambdaDt[3]};
        double[] all = new double[readout.length + tail.length];
        System.arraycopy(readout, 0, all, 0, readout.length);
        System.arraycopy(tail, 0, all, readout.length, tail.length);
        return "# readout..., t, converged, max lambda dt v m z s\n" + LaminartGateRuns.line("fp64", all);
    }

    /**
     * Runs one run under {@code spec} and writes its outputs under {@code root}. A second start reads the printed
     * model's state file; when the printed run's record says it did not converge the second start is refused (a
     * refusal file, no run), and when there is no record at all the printed group has not run and this throws. With
     * {@code resume} a run whose record (or refusal) is on disk is not run again.
     */
    static Summary execute(Run run, Path root, Spec spec, Model model, boolean resume) {
        if (resume && Files.exists(run.record(root))) return new Summary(run, readSummary(run.record(root)), null, true);
        if (resume && Files.exists(run.refusal(root))) return new Summary(run, null, readRefusal(run, root), true);
        Supplier<LaminartEquations> start;
        if (run.start() == Start.REST) {
            start = () -> model.build(run);
        } else {
            Run partner = run.partner();
            if (!Files.exists(partner.record(root))) {
                throw new IllegalStateException("no printed run " + partner.record(root) + ": run the printed group first");
            }
            var printedOutcome = readSummary(partner.record(root)).outcome();
            if (printedOutcome != Outcome.CONVERGED) {
                String why = "the printed model's run on " + partner.stim().name() + " at " + partner.bin() + " ended "
                             + printedOutcome + ", not converged; a second start needs its converged state";
                writeAtomic(run.refusal(root), (why + "\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
                deleteIfExists(run.record(root));
                deleteIfExists(run.fp64(root));
                return new Summary(run, null, why, false);
            }
            start = () -> secondStart(run, root, model);
        }
        var r = LaminartRun.run(start, spec);
        double[] readout = model.readout(run, r.eq());
        if (run.group() == Group.PRINTED) {
            if (r.converged()) writeState(run.state(root), run, r.eq());
            else deleteIfExists(run.state(root)); // a state left by an earlier attempt is not this run's
        }
        deleteIfExists(run.refusal(root));
        writeAtomic(run.fp64(root), fp64Text(readout, r).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        writeAtomic(run.record(root), recordText(run, readout, r, keepCells()).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return new Summary(run, stripped(r), null, false);
    }

    /**
     * The second start of {@code run}: its own copy (its parameters, kernels and input) loaded with the converged state
     * of the printed run on the same stimulus, reading and pad ({@link LaminartEquations#loadState}).
     */
    static LaminartEquations secondStart(Run run, Path root, Model model) {
        Run partner = run.partner();
        var variant = model.build(run);
        var source = model.build(partner);
        readState(partner.state(root), partner, source);
        variant.loadState(source);
        return variant;
    }

    /**
     * {@code laminart.step0.cells=true} keeps layer 6 x and layer 4 y per cell in the positive and power groups' records;
     * by default they are left out. The printed group always keeps them (A1a reads them).
     */
    static boolean keepCells() { return Boolean.parseBoolean(System.getProperty("laminart.step0.cells", "false")); }

    /**
     * The run record of {@link LaminartGateRuns#runRecord}. A1a reads x and y of the printed model only, so a control's
     * record omits them unless {@code cells} ({@link #keepCells}; the printed group always keeps them) to keep the committed
     * outputs small; the record then says so.
     */
    static String recordText(Run run, double[] readout, LaminartRun.Result r, boolean cells) {
        String text = LaminartGateRuns.runRecord(readout, r);
        if (cells || run.group() == Group.PRINTED) return text;
        var sb = new StringBuilder("# x and y per cell omitted for this control (laminart.step0.cells is not true); the printed group keeps them\n");
        for (String l : text.split("\n")) {
            if (l.startsWith("x1 ") || l.startsWith("y1 ") || l.startsWith("x2 ") || l.startsWith("y2 ")) continue;
            sb.append(l).append('\n');
        }
        return sb.toString();
    }

    private static void deleteIfExists(Path p) {
        try {
            Files.deleteIfExists(p);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String readRefusal(Run run, Path root) {
        try {
            return Files.readString(run.refusal(root)).trim();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The outcome, time, rerun and halvings of a run record on disk. */
    static LaminartRun.Result readSummary(Path record) {
        try {
            var m = LaminartGateRuns.parseRunRecord(Files.readString(record));
            var outcome = Outcome.values()[(int) m.get("outcome")[0]];
            return new LaminartRun.Result(outcome, null, 0, m.get("dt")[0], m.get("t")[0], m.get("rerun")[0] == 1,
                                          (int) m.get("halvings")[0], 0, m.get("end-t")[0], List.of(), List.of(), null);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Runs {@code runs} on {@code threads} threads, the largest lattices first, and returns their summaries in the order
     * given. Each run is deterministic and independent of the others, so the thread count changes the wall time only.
     * The first failure stops the rest and is rethrown.
     */
    static List<Summary> runAll(List<Run> runs, Path root, Spec spec, Model model, int threads, boolean resume) {
        var order = new ArrayList<>(runs);
        order.sort(Comparator.comparingInt(Run::cells).reversed());
        ExecutorService pool = Executors.newFixedThreadPool(Math.max(1, threads));
        var done = new java.util.concurrent.atomic.AtomicInteger();
        var futures = new java.util.IdentityHashMap<Run, Future<Summary>>();
        try {
            for (Run r : order) {
                futures.put(r, pool.submit(() -> {
                    var s = execute(r, root, spec, model, resume);
                    String what = s.refused() != null ? "REFUSED" : s.result().outcome() + " t " + String.format(Locale.ROOT, "%.1f", s.result().t())
                                                                    + (s.result().rerun() ? " rerun" : "") + (s.skipped() ? " (on disk)" : "");
                    System.out.println("[" + done.incrementAndGet() + "/" + runs.size() + "] " + r.caseName() + "/"
                                       + (r.seed() > 0 ? "" : r.bin() + "/") + r.base() + " " + what);
                    return s;
                }));
            }
            var out = new ArrayList<Summary>();
            for (Run r : runs) out.add(futures.get(r).get());
            return out;
        } catch (java.util.concurrent.ExecutionException e) {
            pool.shutdownNow();
            throw new IllegalStateException("a run failed: " + e.getCause(), e.getCause());
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } finally {
            pool.shutdown();
        }
    }

    /** The tally line of a batch: outcomes, and the reruns to 40000 reported separately. */
    static LaminartRun.Tally tally(List<Summary> summaries) {
        return LaminartRun.Tally.of(summaries.stream().filter(s -> s.result() != null).map(Summary::result).toList());
    }

    static void writeAtomic(Path p, byte[] data) {
        try {
            Files.createDirectories(p.getParent());
            Path tmp = p.resolveSibling(p.getFileName() + ".tmp");
            Files.write(tmp, data);
            Files.move(tmp, p, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
