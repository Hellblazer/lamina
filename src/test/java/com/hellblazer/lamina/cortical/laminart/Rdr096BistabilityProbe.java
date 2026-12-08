// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Model;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Run;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Stim;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Is the PRINTED model (V2 T+ scale 0.625) bistable? Every printed run of Step 0 starts from rest; the positive control
 * (T+ 1.0) ends 0.2 to 0.3 apart from rest and from the printed model's converged state at 43 of 44 pairs. This probe
 * starts the printed model from other places and asks whether it always comes back to the committed printed-from-rest
 * readout (docs/laminart/rdr-096/step0/printed/&lt;READING&gt;/&lt;STIM&gt;.rest.fp64-run.txt).
 *
 * <p>Per reading (default CENTRE) and stimulus (the 11 of {@link Rdr096Step0#CALIBRATION}, default pad), K starts
 * (default 4):
 * <ul>
 * <li>The variant: V2 T+ 1.0 from rest under {@link Rdr096Step0#SPEC}, one run per stimulus; its end state is saved
 *     (the Step 0 state format, tagged with the variant run's identity) when it converged.
 * <li>Start 0, deliberate: the printed model (PRINTED params, same reading and stimulus) loaded with the variant's end state.
 * <li>Starts 1 to K-1, random and seeded ({@link #seed}: a hash of the stimulus name and the start index, fixed): a
 *     convex mixture ({@link #mix}) of 2 or 3 converged states from the pool, with weights from normalised exponentials
 *     (a flat Dirichlet), each state value then multiplied by 1 + 0.2 u (u uniform in [-1, 1]) and clipped to the
 *     variable's valid range ({@link #LOWER}, {@link #UPPER}). The pool is the printed from-rest state of the other
 *     stimuli on the same lattice, plus this stimulus' variant end state; the stimulus' own printed state is never in
 *     it. Stimuli on another lattice cannot be mixed (a state is a lattice of cells), so the pool is the stimuli of one
 *     lattice: the four Fig 1 stimuli, Figs 3A to 3C, and Figs 4 and 5 with attention on and off. Each pool is 3 printed
 *     states and the variant's, so a stimulus draws its mixtures from at most 4 states, not 11.
 * </ul>
 * Each start is run under the same rule and compared to the committed printed-from-rest readout at the compared cells
 * ({@link Rdr096Step0Scorer#comparedCells}); bistable is {@link LaminartRun#bistable} (both converged, strictly above
 * 0.01). The start's own readout distance from printed-rest is recorded, so a "not bistable" result shows whether the
 * start was away from the rest branch.
 *
 * <p>Output: {@link #ROOT}{@code /<READING>/<STIM>.variant.fp64-run.txt} and {@code .variant.fp64-state.gz}, and
 * {@code <STIM>.start<k>.fp64-run.txt} (the run record of {@link LaminartGateRuns#runRecord} without the per-cell x and
 * y, preceded by a provenance comment and {@code probe-*} lines) or {@code <STIM>.start<k>.fp64-refused.txt}, and
 * {@link #ROOT}{@code /summary.txt}. A record is written last and marks its run complete; a run whose record is on disk is
 * not run again ({@code laminart.probe.resume}, default true).
 *
 * <p>System properties: {@code laminart.probe.bins} (default CENTRE; comma list), {@code laminart.probe.k} (default 4),
 * {@code laminart.probe.stims} (default all 11; comma list), {@code laminart.probe.threads} (default the processors the
 * host grants), {@code laminart.probe.resume} (default true), {@code laminart.probe.out} (default {@link #ROOT}),
 * {@code laminart.probe.step0} (default {@link Rdr096Step0#ROOT}, where the printed runs are read).
 * <pre>
 *   ./mvnw -q test -Dtest=Rdr096BistabilityProbe -Dsurefire.excludedGroups=none
 * </pre>
 */
@Tag("slow")
class Rdr096BistabilityProbe {

    static final Path ROOT = Path.of("docs", "laminart", "rdr-096", "probes", "bistability");
    static final int DEFAULT_K = 4;
    /** Relative size of the multiplicative noise on each state value: 1 + NOISE u. */
    static final double NOISE = .2;
    static final double TOL = LaminartRun.BISTABLE_TOL;
    static final int PAD = Rdr096Step0.DEFAULT_PAD;

    // ---------------------------------------------------------------- the bounds of the state

    /**
     * Lower bound of each array of {@link Rdr096Step0#stateArrays} (LGN v+, v-, then m, z, s, hF of V1 and V2), from the
     * equations: v in (-1, 1) (eqs 4-5, drives non-negative); m in [0, eta-] (eq 19, x in [0, 1)); z in (-psi, 1) (eq 20);
     * s and hF non-negative (eq 21; F(z) is a rectified z), with no upper bound beyond the kernels' mass. hF is
     * recomputed from z at the start of the next step, so its value at load is not used.
     */
    static final double[] LOWER = {-1, -1, 0, -LaminartEquations.PSI, 0, 0, 0, -LaminartEquations.PSI, 0, 0};
    static final double[] UPPER = {1, 1, LaminartEquations.ETA_MINUS, 1, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY,
                                   LaminartEquations.ETA_MINUS, 1, Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY};

    /** Clips every array to its valid range, in place. */
    static void clip(double[][] state) {
        if (state.length != LOWER.length) throw new IllegalArgumentException("a state has " + LOWER.length + " arrays");
        for (int a = 0; a < state.length; a++) {
            for (int i = 0; i < state[a].length; i++) state[a][i] = Math.min(UPPER[a], Math.max(LOWER[a], state[a][i]));
        }
    }

    static double[][] snapshot(LaminartEquations eq) {
        double[][] a = Rdr096Step0.stateArrays(eq), out = new double[a.length][];
        for (int i = 0; i < a.length; i++) out[i] = a[i].clone();
        return out;
    }

    // ---------------------------------------------------------------- the random starts

    /** A converged state of the pool, named by where it came from ({@code printed:<STIM>} or {@code variant:<STIM>}). */
    record Source(String name, double[][] state) {}

    /** A random start: its seed, the sources and weights it mixed, and the mixed, perturbed and clipped state. */
    record Mix(long seed, List<String> sources, double[] weights, double[][] state) {}

    /** The fixed seed of a start: a hash of the stimulus name and the start index. */
    static long seed(String stim, int index) { return (long) stim.hashCode() * 1_000_003L + index; }

    /**
     * Start {@code index} of {@code stim}: 2 or 3 states drawn without replacement from the pool (all of it when it is
     * smaller), flat-Dirichlet weights, the weighted sum, each value times 1 + {@link #NOISE} u, clipped. Deterministic in
     * (stimulus name, index, pool order).
     */
    static Mix mix(String stim, int index, List<Source> pool) {
        if (pool.size() < 2) throw new IllegalArgumentException("a mixture needs a pool of at least 2 states, not " + pool.size());
        long seed = seed(stim, index);
        var rnd = new Random(seed);
        int n = Math.min(2 + rnd.nextInt(2), pool.size());
        var left = new ArrayList<>(pool);
        var chosen = new ArrayList<Source>();
        for (int i = 0; i < n; i++) chosen.add(left.remove(rnd.nextInt(left.size())));
        double[] w = new double[n];
        double sum = 0;
        for (int i = 0; i < n; i++) sum += w[i] = -Math.log(1 - rnd.nextDouble()); // Exp(1): normalised, a flat Dirichlet
        for (int i = 0; i < n; i++) w[i] /= sum;
        double[][] shape = chosen.get(0).state(), out = new double[shape.length][];
        for (int a = 0; a < shape.length; a++) {
            out[a] = new double[shape[a].length];
            for (int i = 0; i < out[a].length; i++) {
                double v = 0;
                for (int s = 0; s < n; s++) v += w[s] * chosen.get(s).state()[a][i];
                double u = 2 * rnd.nextDouble() - 1;
                out[a][i] = v * (1 + NOISE * u);
            }
        }
        clip(out);
        return new Mix(seed, chosen.stream().map(Source::name).toList(), w, out);
    }

    /** {@code eq} with its state set to {@code state}, then C and the equilibria rebuilt from it ({@link LaminartEquations#loadState}). */
    static LaminartEquations withState(LaminartEquations eq, double[][] state) {
        double[][] target = Rdr096Step0.stateArrays(eq);
        if (target.length != state.length) throw new IllegalArgumentException("wrong number of state arrays");
        for (int a = 0; a < target.length; a++) {
            if (target[a].length != state[a].length) throw new IllegalArgumentException("state array " + a + " has another length");
            System.arraycopy(state[a], 0, target[a], 0, target[a].length);
        }
        eq.loadState(eq);
        return eq;
    }

    // ---------------------------------------------------------------- the comparison

    private static Map<String, Rdr096PassRule.Digitized> digitized;

    private static synchronized Map<String, Rdr096PassRule.Digitized> digitized() {
        if (digitized == null) {
            var m = new LinkedHashMap<String, Rdr096PassRule.Digitized>();
            for (var fig : Rdr096Step0Scorer.FIGURES) m.put(fig.name(), Rdr096PassRule.load(fig.file()));
            digitized = m;
        }
        return digitized;
    }

    /** The compared cells of a stimulus' readout (the samples of the curve it is read for; see {@link Rdr096Step0Scorer#comparedCells}). */
    static boolean[] compared(String stim, int length) { return Rdr096Step0Scorer.comparedCells(stim, digitized(), length); }

    /** The largest readout difference at the compared cells. */
    static double diff(String stim, double[] a, double[] b) { return LaminartRun.maxDiff(a, b, compared(stim, a.length)); }

    /** Leader clustering of readouts by the bistability rule: within 0.01 at the compared cells joins a cluster. null gets -1. */
    static int[] clusters(String stim, List<double[]> readouts) {
        int[] id = new int[readouts.size()];
        var leaders = new ArrayList<double[]>();
        for (int i = 0; i < id.length; i++) {
            double[] r = readouts.get(i);
            if (r == null) {
                id[i] = -1;
                continue;
            }
            id[i] = -1;
            for (int c = 0; c < leaders.size() && id[i] < 0; c++) if (!(diff(stim, r, leaders.get(c)) > TOL)) id[i] = c;
            if (id[i] < 0) {
                leaders.add(r);
                id[i] = leaders.size() - 1;
            }
        }
        return id;
    }

    // ---------------------------------------------------------------- the items and their files

    /** One start of one stimulus at one reading; index 0 is the deliberate one. */
    record Item(Bin bin, Stim stim, int index) {
        /** The printed model from rest: the committed run to compare to, and the parameters and reading the start runs under. */
        Run printed() { return Rdr096Step0.printedRun(bin, stim, PAD); }

        /** The T+ 1.0 variant from rest, whose end state is start 0 and a pool member. */
        Run variant() { return Rdr096Step0.positiveRun(bin, stim, Rdr096Step0.Start.REST); }

        String base() { return stim.name() + ".start" + index; }

        Path record(Path root) { return dir(root, bin).resolve(base() + ".fp64-run.txt"); }

        Path refusal(Path root) { return dir(root, bin).resolve(base() + ".fp64-refused.txt"); }
    }

    static Path dir(Path root, Bin bin) { return root.resolve(bin.name()); }

    static Path variantRecord(Path root, Bin bin, Stim s) { return dir(root, bin).resolve(s.name() + ".variant.fp64-run.txt"); }

    static Path variantState(Path root, Bin bin, Stim s) { return dir(root, bin).resolve(s.name() + ".variant.fp64-state.gz"); }

    static Path summary(Path root) { return root.resolve("summary.txt"); }

    // ---------------------------------------------------------------- the variant

    /** The variant's run: its outcome and time, and whether its end state is on disk (a converged run only). */
    record Variant(Outcome outcome, double t, boolean skipped) {
        boolean usable() { return outcome == Outcome.CONVERGED; }
    }

    /**
     * Runs the variant (T+ 1.0 from rest) under {@code spec} and writes its end state (when converged) then its record.
     * With {@code resume} a variant whose record is on disk is read, not run.
     */
    static Variant runVariant(Bin bin, Stim stim, Path root, Spec spec, Model model, boolean resume) {
        Run run = Rdr096Step0.positiveRun(bin, stim, Rdr096Step0.Start.REST);
        Path record = variantRecord(root, bin, stim), state = variantState(root, bin, stim);
        if (resume && Files.exists(record)) {
            var s = Rdr096Step0.readSummary(record);
            return new Variant(s.outcome(), s.t(), true);
        }
        var r = LaminartRun.run(() -> model.build(run), spec);
        double[] readout = model.readout(run, r.eq());
        if (r.converged()) Rdr096Step0.writeState(state, run, r.eq());
        else deleteIfExists(state);
        Rdr096Step0.writeAtomic(record, stripCells(LaminartGateRuns.runRecord(readout, r)).getBytes(StandardCharsets.UTF_8));
        return new Variant(r.outcome(), r.t(), false);
    }

    /** A run record without the per-cell x and y lines (large; the probe reads the readout only). */
    static String stripCells(String text) {
        var sb = new StringBuilder();
        for (String l : text.split("\n")) {
            if (l.startsWith("x1 ") || l.startsWith("y1 ") || l.startsWith("x2 ") || l.startsWith("y2 ")) continue;
            sb.append(l).append('\n');
        }
        return sb.toString();
    }

    // ---------------------------------------------------------------- the pool and the starts

    /**
     * The converged states a random start of {@code item} may mix: the printed from-rest state of every other stimulus
     * at the item's reading whose lattice is the item's, in {@link Rdr096Step0#CALIBRATION} order, then the item's own
     * variant end state. The item's own printed state is never in it. Each file is read as its own run's state (the
     * production identity check, untouched, passes), then only its arrays are used.
     */
    static List<Source> pool(Item item, Path root, Path step0, Model model) {
        var target = model.build(item.printed());
        var out = new ArrayList<Source>();
        for (Stim s : Rdr096Step0.CALIBRATION) {
            if (s.name().equals(item.stim().name())) continue;
            Run p = Rdr096Step0.printedRun(item.bin(), s, PAD);
            if (!Files.exists(p.state(step0))) continue;
            var eq = model.build(p);
            if (eq.rows != target.rows || eq.cols != target.cols) continue;
            Rdr096Step0.readState(p.state(step0), p, eq);
            out.add(new Source("printed:" + s.name(), snapshot(eq)));
        }
        Path vs = variantState(root, item.bin(), item.stim());
        if (Files.exists(vs)) {
            Run v = item.variant();
            var eq = model.build(v);
            Rdr096Step0.readState(vs, v, eq);
            out.add(new Source("variant:" + item.stim().name(), snapshot(eq)));
        }
        return out;
    }

    /** Start 0: the printed model's copy (PRINTED params, the item's reading and stimulus) loaded with the variant's end state. */
    static LaminartEquations deliberateStart(Item item, Path root, Model model) {
        Run v = item.variant();
        var source = model.build(v);
        Rdr096Step0.readState(variantState(root, item.bin(), item.stim()), v, source);
        var eq = model.build(item.printed());
        eq.loadState(source);
        return eq;
    }

    /** A random start: the printed model's copy with the mixed state. */
    static LaminartEquations randomStart(Item item, Mix mix, Model model) {
        return withState(model.build(item.printed()), mix.state());
    }

    // ---------------------------------------------------------------- a start's run

    /** A start's committed printed-from-rest result. */
    record Rest(double[] readout, boolean converged, double t) {}

    static Rest rest(Run printed, Path step0) {
        try {
            var m = LaminartGateRuns.parseRunRecord(Files.readString(printed.record(step0)));
            return new Rest(m.get("readout"), (int) m.get("outcome")[0] == Outcome.CONVERGED.ordinal(), m.get("t")[0]);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * A start's result as the record holds it. {@code refused} is set (and the rest null) for a start that could not be
     * made: no usable variant end state, or a pool of fewer than 2.
     */
    record StartRec(Item item, String refused, String kind, long seed, String sources, Outcome outcome, double t,
                    double[] readout, double startDistance, double diff, boolean restConverged, boolean bistable, boolean skipped) {
        boolean converged() { return refused == null && outcome == Outcome.CONVERGED; }
    }

    private static final Pattern HEADER = Pattern.compile("# probe kind=(\\S+) seed=(-?\\d+) sources=(.*)");

    /**
     * Runs one start under {@code spec}: builds it, reads its own distance from printed-rest, runs the printed model from
     * it, compares the end readout to printed-rest at the compared cells, and writes the record. Needs the printed run's
     * record on disk under {@code step0}, and, for start 0 and the pool, the variant's state under {@code root}.
     */
    static StartRec runStart(Item item, Path root, Path step0, Spec spec, Model model, boolean resume) {
        Path record = item.record(root), refusal = item.refusal(root);
        if (resume && Files.exists(record)) return readStart(item, record, true);
        if (resume && Files.exists(refusal)) return refused(item, read(refusal), true);
        Run printed = item.printed();
        Rest rest = rest(printed, step0);
        String kind, sources;
        long seed = seed(item.stim().name(), item.index());
        double[] weights;
        Supplier<LaminartEquations> start;
        if (item.index() == 0) {
            if (!Files.exists(variantState(root, item.bin(), item.stim()))) {
                return refuse(item, root, "the T+ 1.0 variant from rest did not converge on " + item.stim().name() + " at " + item.bin()
                                          + ", so there is no end state to start from");
            }
            kind = "deliberate";
            sources = "variant:" + item.stim().name() + "@1";
            weights = new double[] {1};
            start = () -> deliberateStart(item, root, model);
        } else {
            var pool = pool(item, root, step0, model);
            if (pool.size() < 2) return refuse(item, root, "the pool holds " + pool.size() + " converged states, a mixture needs 2");
            Mix mix = mix(item.stim().name(), item.index(), pool);
            kind = "random";
            seed = mix.seed();
            weights = mix.weights();
            var sb = new StringBuilder();
            for (int i = 0; i < weights.length; i++) {
                sb.append(i > 0 ? "," : "").append(mix.sources().get(i)).append('@').append(String.format(Locale.ROOT, "%.4f", weights[i]));
            }
            sources = sb.toString();
            start = () -> randomStart(item, mix, model);
        }
        double startDistance = diff(item.stim().name(), model.readout(printed, start.get()), rest.readout());
        var r = LaminartRun.run(start, spec);
        double[] readout = model.readout(printed, r.eq());
        double d = diff(item.stim().name(), readout, rest.readout());
        boolean bistable = LaminartRun.bistable(rest.converged(), r.converged(), d);
        var text = new StringBuilder("# probe kind=" + kind + " seed=" + seed + " sources=" + sources + "\n");
        text.append("# printed model (PRINTED params, ").append(item.bin()).append(", ").append(item.stim().name())
            .append(") from start ").append(item.index()).append("; probe-start-distance is the start's own readout against printed-rest, probe-diff the end readout against printed-rest, both at the compared cells\n");
        text.append(LaminartGateRuns.line("probe-weights", weights));
        text.append(LaminartGateRuns.line("probe-start-distance", new double[] {startDistance}));
        text.append(LaminartGateRuns.line("probe-diff", new double[] {d}));
        text.append(LaminartGateRuns.line("probe-rest-converged", new double[] {rest.converged() ? 1 : 0}));
        text.append(LaminartGateRuns.line("probe-bistable", new double[] {bistable ? 1 : 0}));
        text.append(stripCells(LaminartGateRuns.runRecord(readout, r)));
        deleteIfExists(refusal);
        Rdr096Step0.writeAtomic(record, text.toString().getBytes(StandardCharsets.UTF_8));
        return new StartRec(item, null, kind, seed, sources, r.outcome(), r.t(), readout, startDistance, d, rest.converged(), bistable, false);
    }

    private static StartRec refuse(Item item, Path root, String why) {
        deleteIfExists(item.record(root));
        Rdr096Step0.writeAtomic(item.refusal(root), (why + "\n").getBytes(StandardCharsets.UTF_8));
        return refused(item, why, false);
    }

    private static StartRec refused(Item item, String why, boolean skipped) {
        return new StartRec(item, why, null, 0, null, null, Double.NaN, null, Double.NaN, Double.NaN, false, false, skipped);
    }

    static StartRec readStart(Item item, Path record, boolean skipped) {
        String text = read(record);
        Matcher h = HEADER.matcher(text.lines().findFirst().orElse(""));
        if (!h.matches()) throw new IllegalStateException(record + " has no probe header");
        var m = LaminartGateRuns.parseRunRecord(text);
        return new StartRec(item, null, h.group(1), Long.parseLong(h.group(2)), h.group(3), Outcome.values()[(int) m.get("outcome")[0]],
                            m.get("t")[0], m.get("readout"), m.get("probe-start-distance")[0], m.get("probe-diff")[0],
                            m.get("probe-rest-converged")[0] == 1, m.get("probe-bistable")[0] == 1, skipped);
    }

    // ---------------------------------------------------------------- the whole probe

    /** Runs every variant, then every start, on {@code threads} threads, writes summary.txt and returns its text. */
    static String run(List<Bin> bins, List<Stim> stims, int k, Path root, Path step0, Spec spec, Model model, int threads,
                      boolean resume) {
        var done = new AtomicInteger();
        var vtasks = new ArrayList<Callable<Variant>>();
        var vitems = new ArrayList<Item>();
        for (Bin b : bins) for (Stim s : stims) vitems.add(new Item(b, s, 0));
        vitems.sort(Comparator.comparingInt((Item i) -> i.printed().cells()).reversed());
        int total = vitems.size() * (1 + k);
        for (Item i : vitems) {
            vtasks.add(() -> {
                var v = runVariant(i.bin(), i.stim(), root, spec, model, resume);
                System.out.println("[" + done.incrementAndGet() + "/" + total + "] variant " + i.bin() + "/" + i.stim().name() + " " + v.outcome()
                                   + String.format(Locale.ROOT, " t %.1f", v.t()) + (v.skipped() ? " (on disk)" : ""));
                return v;
            });
        }
        parallel(vtasks, threads);
        var items = new ArrayList<Item>();
        for (Item i : vitems) for (int j = 0; j < k; j++) items.add(new Item(i.bin(), i.stim(), j));
        var stasks = new ArrayList<Callable<StartRec>>();
        for (Item i : items) {
            stasks.add(() -> {
                var r = runStart(i, root, step0, spec, model, resume);
                System.out.println("[" + done.incrementAndGet() + "/" + total + "] " + i.bin() + "/" + i.base() + " "
                                   + (r.refused() != null ? "REFUSED" : r.outcome() + String.format(Locale.ROOT, " t %.1f start-distance %.4f diff %.4f %s", r.t(),
                                                                                              r.startDistance(), r.diff(), r.bistable() ? "BISTABLE" : "same")
                                                                       + (r.skipped() ? " (on disk)" : "")));
                return r;
            });
        }
        parallel(stasks, threads);
        String text = summarize(bins, stims, k, root, step0);
        Rdr096Step0.writeAtomic(summary(root), text.getBytes(StandardCharsets.UTF_8));
        return text;
    }

    /** The tasks on {@code threads} threads, results in the order given; the first failure stops the rest and is rethrown. */
    static <T> List<T> parallel(List<Callable<T>> tasks, int threads) {
        ExecutorService pool = Executors.newFixedThreadPool(Math.max(1, threads));
        try {
            var fs = new ArrayList<Future<T>>();
            for (var t : tasks) fs.add(pool.submit(t));
            var out = new ArrayList<T>();
            for (var f : fs) out.add(f.get());
            return out;
        } catch (ExecutionException e) {
            pool.shutdownNow();
            throw new IllegalStateException("a probe run failed: " + e.getCause(), e.getCause());
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } finally {
            pool.shutdown();
        }
    }

    // ---------------------------------------------------------------- the summary

    /**
     * summary.txt from the records on disk: one line per start, one per stimulus (the distinct end states and the starts
     * that reached the non-rest one), and the totals per reading and overall.
     */
    static String summarize(List<Bin> bins, List<Stim> stims, int k, Path root, Path step0) {
        var out = new StringBuilder();
        out.append("# RDR-096 bistability probe of the PRINTED model (T+ 0.625): ").append(k).append(" starts per stimulus (start 0 the T+ 1.0 variant's\n")
           .append("# end state, the rest random mixtures), compared to the committed printed-from-rest readout at the compared cells; bistable = both converged\n")
           .append("# and the readouts differ strictly above ").append(TOL).append(". start-distance is the start's own readout against printed-rest.\n");
        int bistableAll = 0, startsAll = 0, refusedAll = 0, notConvergedAll = 0, awayAll = 0, multiAll = 0, stimAll = 0, missingAll = 0;
        for (Bin bin : bins) {
            int bistable = 0, starts = 0, refused = 0, notConverged = 0, away = 0, multi = 0, nStim = 0, missing = 0;
            out.append("\n## ").append(bin).append('\n');
            for (Stim s : stims) {
                nStim++;
                Run printed = Rdr096Step0.printedRun(bin, s, PAD);
                Rest rest = rest(printed, step0);
                out.append(String.format(Locale.ROOT, "%s %s: printed-rest %s", bin, s.name(), rest.converged() ? "converged" : "NOT CONVERGED"));
                Path vr = variantRecord(root, bin, s);
                if (Files.exists(vr)) {
                    var vm = LaminartGateRuns.parseRunRecord(read(vr));
                    out.append(String.format(Locale.ROOT, "; variant %s t %.1f, its end readout %.4f from printed-rest%n",
                                             Outcome.values()[(int) vm.get("outcome")[0]], vm.get("t")[0], diff(s.name(), vm.get("readout"), rest.readout())));
                } else {
                    out.append("; variant MISSING\n");
                }
                var recs = new ArrayList<StartRec>();
                for (int j = 0; j < k; j++) {
                    var item = new Item(bin, s, j);
                    if (Files.exists(item.record(root))) recs.add(readStart(item, item.record(root), false));
                    else if (Files.exists(item.refusal(root))) recs.add(refused(item, read(item.refusal(root)), false));
                    else {
                        out.append(String.format(Locale.ROOT, "  start %d MISSING%n", j));
                        missing++;
                    }
                }
                var readouts = new ArrayList<double[]>();
                readouts.add(rest.converged() ? rest.readout() : null);
                for (var r : recs) readouts.add(r.converged() ? r.readout() : null);
                int[] cluster = clusters(s.name(), readouts);
                var reached = new ArrayList<Integer>();
                for (int j = 0; j < recs.size(); j++) {
                    var r = recs.get(j);
                    starts++;
                    if (r.refused() != null) {
                        refused++;
                        out.append(String.format(Locale.ROOT, "  start %d REFUSED: %s%n", r.item().index(), r.refused()));
                        continue;
                    }
                    if (!r.converged()) notConverged++;
                    if (r.startDistance() > TOL) away++;
                    if (r.bistable()) {
                        bistable++;
                        reached.add(r.item().index());
                    }
                    out.append(String.format(Locale.ROOT, "  start %d %s seed %d [%s] start-distance %.4f -> %s t %.1f, diff from printed-rest %.4f, %s, end state %s%n",
                                             r.item().index(), r.kind(), r.seed(), r.sources(), r.startDistance(), r.outcome(), r.t(), r.diff(),
                                             r.bistable() ? "BISTABLE" : r.converged() ? "not bistable" : "not converged (never bistable)",
                                             cluster[j + 1] < 0 ? "-" : "#" + cluster[j + 1]));
                }
                int distinct = (int) Arrays.stream(cluster).filter(c -> c >= 0).distinct().count();
                if (distinct > 1) multi++;
                out.append(String.format(Locale.ROOT, "  %s %s: %d distinct end state(s) among printed-rest and the converged starts; starts that reached a non-rest end state: %s%n",
                                         bin, s.name(), distinct, reached));
            }
            out.append(String.format(Locale.ROOT, "TOTAL %s: stimuli %d, starts %d (refused %d, not converged %d, missing %d), starts whose own readout was above %.2f from printed-rest %d, "
                                                  + "BISTABLE starts %d, stimuli with more than one distinct end state %d%n", bin, nStim, starts, refused, notConverged, missing, TOL, away,
                                     bistable, multi));
            bistableAll += bistable;
            startsAll += starts;
            refusedAll += refused;
            notConvergedAll += notConverged;
            awayAll += away;
            multiAll += multi;
            stimAll += nStim;
            missingAll += missing;
        }
        out.append(String.format(Locale.ROOT, "%nTOTAL all readings: stimuli %d, starts %d (refused %d, not converged %d, missing %d), starts whose own readout was above %.2f from printed-rest %d, "
                                              + "BISTABLE starts %d, stimuli with more than one distinct end state %d%n", stimAll, startsAll, refusedAll, notConvergedAll, missingAll, TOL, awayAll,
                                 bistableAll, multiAll));
        return out.toString();
    }

    // ---------------------------------------------------------------- small helpers

    private static String read(Path p) {
        try {
            return Files.readString(p).trim();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void deleteIfExists(Path p) {
        try {
            Files.deleteIfExists(p);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static List<Bin> bins() {
        return Arrays.stream(System.getProperty("laminart.probe.bins", "CENTRE").split(",")).map(String::trim).filter(s -> !s.isEmpty())
                     .map(s -> Bin.valueOf(s.toUpperCase(Locale.ROOT))).toList();
    }

    static List<Stim> stims() {
        String p = System.getProperty("laminart.probe.stims", "");
        if (p.isBlank()) return Rdr096Step0.CALIBRATION;
        return Arrays.stream(p.split(",")).map(String::trim).map(Rdr096Step0::stim).toList();
    }

    static int k() { return Integer.getInteger("laminart.probe.k", DEFAULT_K); }

    static int threads() { return Integer.getInteger("laminart.probe.threads", Runtime.getRuntime().availableProcessors()); }

    static boolean resume() { return Boolean.parseBoolean(System.getProperty("laminart.probe.resume", "true")); }

    static Path out() { return Path.of(System.getProperty("laminart.probe.out", ROOT.toString())); }

    static Path step0() { return Path.of(System.getProperty("laminart.probe.step0", Rdr096Step0.ROOT.toString())); }

    @Test
    void probe() {
        var bins = bins();
        var stims = stims();
        int k = k();
        assertTrue(k >= 1, "laminart.probe.k is at least 1");
        long t0 = System.nanoTime();
        String text = run(bins, stims, k, out(), step0(), Rdr096Step0.SPEC, Model.REAL, threads(), resume());
        System.out.println(text);
        System.out.println("probe wall " + (System.nanoTime() - t0) / 1_000_000_000L + " s on " + threads() + " threads");
        assertTrue(!text.contains("MISSING"), "every variant and start has a record or a refusal");
        assertEquals(bins.size() * stims.size() * k, text.lines().filter(l -> l.startsWith("  start ")).count()
                                                       - text.lines().filter(l -> l.startsWith("  start ") && l.contains("MISSING")).count(),
                     "one summary line per start");
    }
}
