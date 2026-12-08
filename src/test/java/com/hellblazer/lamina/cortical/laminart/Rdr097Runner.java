// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr096BistabilityProbe.Mix;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Stim;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.function.Supplier;

/**
 * The one runner every RDR-097 run bead configures. It takes a circuit setting, a list of stimuli, a list of starts
 * (rest and probe starts 1 to 3) and an attention peak, runs each combination under {@link Spec#RDR096} through
 * {@link LaminartRun}, and writes one {@link Rdr097Record} per run (with the end state) under
 * {@code docs/laminart/rdr-097/runs/<setting>/}. A run whose record is on disk is not run again, as in
 * {@link Rdr096BistabilityProbe}. {@link Rdr097Scorer} reads the records back.
 *
 * <p>The setting is a label, a {@link Circuit} (a factory that builds the copy at rest for a stimulus and an attention
 * peak) and a fingerprint text naming what the circuit is. {@link Setting#of} builds the usual one from {@link Params},
 * {@link Options} and a column pad. The runner loads a probe start's state into that copy
 * ({@link Rdr097Starts#withStart}). A setting whose lattice differs from the committed starts' (Fig 4 padded by 12
 * columns) cannot take a probe start and is run from rest only; its readouts are still cells 1 to 51
 * ({@link Rdr097Measures#pad}). Every record carries the fingerprint and the lattice of the copy it was run on
 * ({@link Rdr097Record#circuit}); a record on disk under the same label with another fingerprint is an error, not a
 * skip, so a changed circuit cannot be read as the old one's run.
 *
 * <p>Stimuli are {@link Rdr096Step0#CALIBRATION}'s (the 11, attention off as {@code FIG4_ATT_OFF} and
 * {@code FIG5_ATT_OFF}) and {@link #BLANK} for the modulation check. A stimulus that is attention off by definition
 * (Figs 1 and 3, the two ATT_OFF) runs at peak 0 whatever peak is asked; the others run at the peak asked, or at their
 * own when it is NaN. The record carries the peak the run used. The blank stimulus has no probe starts: the modulation
 * check is made from rest.
 */
final class Rdr097Runner {

    private Rdr097Runner() {}

    static final Path ROOT = Path.of("docs", "laminart", "rdr-097", "runs");

    /**
     * The blank stimulus on the Fig 4 grid, attention on (the modulation check). It reads like Fig 4, is built by
     * {@link LaminartStimuli#buildBlank} (the grid padded as the setting's column pad says) and runs from rest only.
     */
    static final Stim BLANK = new Stim("BLANK", LaminartStimuli.FIG4, LaminartStimuli.FIG4.attPeak);

    /** Builds the setting's copy at rest on {@code stim} with attention peak {@code attPeak}. */
    @FunctionalInterface
    interface Circuit {
        LaminartEquations build(Stim stim, double attPeak);
    }

    /**
     * A circuit setting: the label its records go under, how to build it, and the text that names the circuit (the part of
     * the record's fingerprint that the lattice does not give).
     */
    record Setting(String label, Circuit circuit, String fingerprint) {
        Setting {
            if (!Rdr097Record.LABEL.matcher(label).matches()) {
                throw new IllegalArgumentException("a setting label is letters, digits and . _ = + -: " + label);
            }
            if (fingerprint == null || fingerprint.contains("\n")) throw new IllegalArgumentException("a fingerprint is one line of text");
        }

        /** A setting built by hand: its fingerprint says only that, so a change in the circuit is caught by the lattice alone. */
        Setting(String label, Circuit circuit) { this(label, circuit, "custom circuit"); }

        /**
         * The circuit with {@code params} and {@code options} (the RDR-097 switches), kernel reading CENTRE, FP64, default
         * Fig 1 pad, and {@code colPad} empty columns beyond each edge of the Fig 4 grid (0 for the grid as it was; only
         * Fig 4, FIG4_ATT_OFF and the blank stimulus take a column pad). The blank stimulus is
         * {@link LaminartStimuli#buildBlank}; every other stimulus is the seven-argument {@code LaminartStimuli.build}.
         */
        static Setting of(String label, Params params, Options options, int colPad) {
            if (colPad < 0) throw new IllegalArgumentException("column pad must not be negative: " + colPad);
            return new Setting(label, (stim, peak) -> stim.name().equals(BLANK.name())
                                                      ? LaminartStimuli.buildBlank(Bin.CENTRE, false, params, peak, colPad, options)
                                                      : stim.st().build(Bin.CENTRE, false, params, Rdr096Step0.DEFAULT_PAD, peak, colPad, options),
                               "params=" + params + " options=" + options + " colPad=" + colPad);
        }

        /** {@link #of} with the switches off and no column pad: {@code params} on the printed circuit. */
        static Setting params(String label, Params params) { return of(label, params, Options.OFF, 0); }
    }

    /** One run's record, and whether it was on disk already. */
    record Done(Rdr097Record record, boolean skipped) {}

    /** The peak a stimulus runs at: its own (0) if attention off by definition, else {@code peak}, or its default when NaN. */
    static double effectivePeak(Stim stim, double peak) {
        if (stim.attPeak() == 0) return 0;
        return Double.isNaN(peak) ? stim.attPeak() : peak;
    }

    /** The fingerprint a record of {@code setting} on the copy {@code eq} carries. */
    static String fingerprint(Setting setting, LaminartEquations eq) {
        return setting.fingerprint() + " lattice=" + eq.rows + "x" + eq.cols;
    }

    private static boolean hasProbeStarts(Stim stim) {
        return Rdr096Step0.CALIBRATION.stream().anyMatch(s -> s.name().equals(stim.name()));
    }

    /**
     * One run: rest or a probe start of {@code stim} under {@code spec}; the record and state are written under
     * {@code root}, and a run whose record is there is read back and not run.
     */
    static Done runOne(Setting setting, Stim stim, Start start, double peak, Path root, Spec spec) {
        return runOne(setting, stim, start, peak, root, spec, STANDARD, null);
    }

    /**
     * How a run is driven: {@link LaminartRun#run(Supplier, Spec)} to convergence ({@link #STANDARD}), or a fixed-time
     * {@link LaminartRun#runAtT}, or a run with a probe sampled along the way. The supplier builds the copy at its start
     * and is called again at every stiffness restart.
     */
    @FunctionalInterface
    interface Driver {
        LaminartRun.Result run(Supplier<LaminartEquations> from, Spec spec);
    }

    static final Driver STANDARD = LaminartRun::run;

    /**
     * What a run writes beside its record, before the record (so the record still marks the run complete): called with
     * the run's result, the directory the record goes in and the base name {@link Rdr097Record#base} of its files.
     */
    @FunctionalInterface
    interface Extra {
        void write(LaminartRun.Result result, Path dir, String base);
    }

    /** {@link #runOne(Setting, Stim, Start, double, Path, Spec)} with its own driver and an optional extra file. */
    static Done runOne(Setting setting, Stim stim, Start start, double peak, Path root, Spec spec, Driver driver, Extra extra) {
        double p = effectivePeak(stim, peak);
        Path file = Rdr097Record.record(root, setting.label(), stim.name(), p, start);
        if (Files.exists(file)) {
            var on = Rdr097Record.read(file);
            String want = fingerprint(setting, setting.circuit().build(stim, p)); // builds the copy at rest; no step is taken
            if (!want.equals(on.circuit())) {
                throw new IllegalStateException("the record " + file + " was run on another circuit than setting " + setting.label()
                                                + " now builds: on disk " + on.circuit() + ", now " + want
                                                + "; give the new circuit its own label or remove the old records");
            }
            return new Done(on, true);
        }
        if (start.probe() && !hasProbeStarts(stim)) {
            throw new IllegalArgumentException(stim.name() + " has no committed probe starts; run it from rest");
        }
        Mix mix = start.probe() ? Rdr097Starts.regenerate(stim, start.index()) : null;
        Supplier<LaminartEquations> from = () -> {
            var eq = setting.circuit().build(stim, p);
            if (mix == null) return eq;
            try {
                return Rdr097Starts.withStart(eq, mix);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("setting " + setting.label() + " cannot take the committed start " + start.index() + " of "
                                                   + stim.name() + " (its lattice is " + eq.rows + " x " + eq.cols + "): " + e.getMessage(), e);
            }
        };
        var r = driver.run(from, spec);
        var eq = r.eq();
        var cells = Rdr097Measures.cells(eq, stim.st());
        Rdr097Record.writeState(Rdr097Record.state(root, setting.label(), stim.name(), p, start),
                                Rdr097Record.key(setting.label(), stim.name(), p, start), eq);
        if (extra != null) extra.write(r, Rdr097Record.dir(root, setting.label()), Rdr097Record.base(stim.name(), p, start));
        var rec = new Rdr097Record(setting.label(), stim.name(), start, p, r.outcome(), r.t(), r.dt(), r.endT(), r.rerun(), r.halvings(),
                                   eq.maxLambdaDt.clone(), eq.maxDxDt, cells, Rdr097Measures.zMax(eq.v1.z),
                                   Rdr097Measures.zMax(eq.v2.z), mix == null ? 0 : mix.seed(), mix == null ? null : Rdr097Starts.sourcesText(mix),
                                   fingerprint(setting, eq));
        rec.write(root);
        return new Done(rec, false);
    }

    /**
     * Every stimulus at every start, on {@code threads} threads, results in the order stimulus-major then start. A run
     * whose record is on disk is skipped. The first failure stops the rest and is rethrown.
     */
    static List<Done> run(Setting setting, List<Stim> stims, List<Start> starts, double peak, Path root, Spec spec, int threads) {
        return run(setting, stims, starts, peak, root, spec, threads, STANDARD, null);
    }

    /** As above with the runs driven by {@code driver} and each writing {@code extra} beside its record. */
    static List<Done> run(Setting setting, List<Stim> stims, List<Start> starts, double peak, Path root, Spec spec, int threads,
                          Driver driver, Extra extra) {
        var tasks = new ArrayList<Callable<Done>>();
        int total = stims.size() * starts.size();
        var count = new java.util.concurrent.atomic.AtomicInteger();
        for (Stim stim : stims) {
            for (Start start : starts) {
                tasks.add(() -> {
                    var d = runOne(setting, stim, start, peak, root, spec, driver, extra);
                    System.out.println("[" + count.incrementAndGet() + "/" + total + "] " + setting.label() + "/" + stim.name() + "/" + start.id()
                                       + " " + d.record().outcome() + String.format(Locale.ROOT, " t %.1f halvings %d", d.record().t(), d.record().halvings())
                                       + (d.skipped() ? " (on disk)" : ""));
                    return d;
                });
            }
        }
        return Rdr096BistabilityProbe.parallel(tasks, threads);
    }

    /** As above under {@link Spec#RDR096} into {@link #ROOT} on the processors the host grants. */
    static List<Done> run(Setting setting, List<Stim> stims, List<Start> starts, double peak) {
        return run(setting, stims, starts, peak, ROOT, Spec.RDR096, Runtime.getRuntime().availableProcessors());
    }
}
