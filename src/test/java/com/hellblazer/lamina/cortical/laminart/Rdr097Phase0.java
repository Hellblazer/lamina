// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Stim;
import com.hellblazer.lamina.cortical.laminart.Rdr097Runner.Done;
import com.hellblazer.lamina.cortical.laminart.Rdr097Runner.Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;

/**
 * The run configuration of RDR-097 Phase 0 (ART-paqy.3 to .7, .25): seven steps, each a list of {@link Rdr097Runner} runs, with
 * the run counts, settings, starts, specs and output directories fixed here and nowhere else. A step makes no run when
 * it is only configured: {@link Rdr097Phase0Runs} (tagged slow) calls the {@code stepN} methods, and a run whose record
 * is on disk under its directory is not made again. Every run is on Fig 4 or Fig 5 with attention on at the printed peak 0.02, under
 * {@link Spec#RDR096} (reading CENTRE, FP64, T+ 0.625), in the circuit its step fixes: the printed model (steps 0, 2, 3), the printed model
 * with V21 = 0 (step 1, and steps 5 and 6 with their lever), or the printed model with W symmetrised (step 4, perturbed or not).
 *
 * <pre>
 *   step 0  printed model from probe starts 1 to 3 on Figs 4 and 5     6 runs   p0-step0-printed
 *   step 1  V21 = 0 from rest on Figs 4 and 5                          2 runs   p0-step1-v21-0
 *   step 2  Fig 4 padded by 12 columns, from rest                      1 run    p0-step2-pad12
 *   step 3  Fig 4 from rest, readout and rate trace every 10 to 10000  1 run    p0-step3-timecourse
 *   step 4  Fig 4, symmetrised W, to t = 40000, unperturbed, perturbed 2 runs   p0-step4-unperturbed, p0-step4-perturbed
 *   step 5  Fig 4, V21 = 0, reflecting boundary, from rest             1 run    p0-step5-v21-0-reflect
 *   step 6  V21 = 0, V1 T+ scale 1.25, 1.5, 2.0 and H_V1 scale          16 runs  p0-step6-v1tplus-1.25, -1.5, -2.0;
 *           0.9, 0.8, 0.7, 0.6, 0.5 each alone, Figs 4 and 5, rest              p0-step6-hv1-0.9, -0.8, -0.7, -0.6, -0.5
 *           Fig 4, V21 = 0, printed V1, peak 0.05, 0.1, 0.2, rest      3 runs   p0-step6-peak
 * </pre>
 * The directories are those of docs/laminart/rdr-097/ledger.md, under {@link Rdr097Runner#ROOT}. Step 6's three peak runs share
 * one directory: the peak is in each record's file name. They are exempt from the modulation check (RDR-097, Technical Design):
 * no blank-stimulus run is made for them, they admit no circuit and decide nothing.
 *
 * <p>Step 3 writes its time series beside its record ({@link #timecourse}); step 4's runs are fixed-time
 * ({@link LaminartRun#runAtT}, outcome READ_AT_T) and the perturbation is applied inside the supplier that builds the
 * copy, so a stiffness restart builds the perturbed copy again. {@link Rdr097Phase0Report} scores what is on disk.
 */
final class Rdr097Phase0 {

    private Rdr097Phase0() {}

    static final String STEP0 = "p0-step0-printed", STEP1 = "p0-step1-v21-0", STEP2 = "p0-step2-pad12", STEP3 = "p0-step3-timecourse",
        STEP4_CONTROL = "p0-step4-unperturbed", STEP4_PERTURBED = "p0-step4-perturbed";

    static final String STEP5 = "p0-step5-v21-0-reflect", STEP6_PEAK = "p0-step6-peak";

    static final Stim FIG4 = Rdr096Step0.stim("FIG4"), FIG5 = Rdr096Step0.stim("FIG5");

    /** The printed attention peak of Figs 4 and 5. */
    static final double PEAK = LaminartStimuli.FIG4.attPeak;

    /** Step 3's spec: {@link Spec#RDR096} with the readout and the rate trace sampled every 10 time units up to t = 10000. */
    static final Spec STEP3_SPEC = Spec.RDR096.withSampling(10, 10_000);

    /** Step 6's three diagnostic peaks, on Fig 4 with V21 = 0 and printed V1. */
    static final List<Double> STEP6_PEAKS = List.of(.05, .1, .2);

    /** The V1 lever a step 6 setting turns (each alone): V1's T+ ({@link Options#withTPlusV1Scale}) or V1's H kernels ({@link Options#withHV1Scale}). */
    enum Lever {
        V1_TPLUS("v1tplus", "V1 T+ scale"), H_V1("hv1", "H_V1 scale");

        final String tag, text;

        Lever(String tag, String text) {
            this.tag = tag;
            this.text = text;
        }
    }

    /** One lever at one scale, with V21 = 0. */
    record Step6Setting(Lever lever, double scale) {
        /** The directory: {@code p0-step6-<lever>-<scale>}, the scale as {@link Double#toString} writes it. */
        String label() { return "p0-step6-" + lever.tag + "-" + scale; }

        Options options() {
            return switch (lever) {
                case V1_TPLUS -> Options.OFF.withTPlusV1Scale(scale);
                case H_V1 -> Options.OFF.withHV1Scale(scale);
            };
        }

        /** "V1 T+ scale 1.5" or "H_V1 scale 0.7". */
        String text() { return lever.text + " " + scale; }
    }

    /**
     * The sixteen lever runs' eight settings in the order the RDR lists them (RDR-097, Phase 0 step 6): V1 T+ scale 1.25, 1.5, 2.0, then
     * H_V1 scale 0.9, 0.8, 0.7, 0.6, 0.5. "The first setting in the order listed" is read from this order.
     */
    static List<Step6Setting> step6Settings() {
        var l = new ArrayList<Step6Setting>();
        for (double v : new double[] {1.25, 1.5, 2.0}) l.add(new Step6Setting(Lever.V1_TPLUS, v));
        for (double v : new double[] {.9, .8, .7, .6, .5}) l.add(new Step6Setting(Lever.H_V1, v));
        return List.copyOf(l);
    }

    /** Step 4's read time. */
    static final double STEP4_READ_T = 40_000;

    /** Step 4's circuit: W replaced by the mean of itself and its three mirror images. */
    static final Options SYMMETRISED_W = Options.OFF.withSymmetrisedW(true);

    static final List<Start> PROBE_STARTS = List.of(Start.START1, Start.START2, Start.START3);

    /** The two figures the steps read, in order. */
    static List<Stim> fig45() { return List.of(FIG4, FIG5); }

    static int threads() { return Integer.getInteger("rdr097.threads", Runtime.getRuntime().availableProcessors()); }

    /** Where the records go: {@code rdr097.out} (a test's temp root) or {@link Rdr097Runner#ROOT}. */
    static Path out() { return Path.of(System.getProperty("rdr097.out", Rdr097Runner.ROOT.toString())); }

    // ---------------------------------------------------------------- the settings

    static Setting step0Setting() { return Setting.params(STEP0, Params.PRINTED); }

    static Setting step1Setting() { return Setting.params(STEP1, Params.PRINTED.withV21(0)); }

    static Setting step2Setting() { return Setting.of(STEP2, Params.PRINTED, Options.OFF, LaminartStimuli.FIG4_COL_PAD); }

    static Setting step3Setting() { return Setting.params(STEP3, Params.PRINTED); }

    static Setting step4ControlSetting() { return Setting.of(STEP4_CONTROL, Params.PRINTED, SYMMETRISED_W, 0); }

    /**
     * The control's circuit with V2's horizontal-plane z on grid row 5, cells 6 to 43, raised by 1e-6 at t = 0
     * ({@link LaminartReadout#perturbV2Row5}). The perturbation is part of building the copy, so every build of it (the first
     * and each stiffness restart) is perturbed, and the build checks its own footprint: 38 entries of V2's z, all on row 5 of
     * plane 1, each raised by 1e-6, and nothing else.
     */
    static Setting step4PerturbedSetting() {
        var control = step4ControlSetting();
        return new Setting(STEP4_PERTURBED, (stim, peak) -> {
            var eq = control.circuit().build(stim, peak);
            var before = eq.v2.z.clone();
            var v1 = eq.v1.z.clone();
            LaminartReadout.perturbV2Row5(eq, Rdr097Measures.pad(eq.cols));
            checkFootprint(before, eq.v2.z, eq.rows, eq.cols, Rdr097Measures.pad(eq.cols));
            if (!java.util.Arrays.equals(v1, eq.v1.z)) throw new IllegalStateException("the perturbation changed V1's z");
            return eq;
        }, control.fingerprint() + " perturbV2Row5(row 5, cells 6 to 43, plane 1, +1e-6)");
    }

    /** The cells whose z differs between {@code before} and {@code after}: exactly row 5, plane 1, cells 6 to 43, each by 1e-6. */
    static void checkFootprint(double[] before, double[] after, int rows, int cols, int pad) {
        int n = rows * cols, touched = 0;
        for (int i = 0; i < before.length; i++) {
            if (before[i] == after[i]) continue;
            int k = i / n, r = (i % n) / cols, c = i % cols;
            boolean inside = k == LaminartReadout.PERTURB_PLANE && r == LaminartReadout.PERTURB_ROW
                             && c >= LaminartReadout.fig45Col(LaminartReadout.PERTURB_CELL0, pad)
                             && c <= LaminartReadout.fig45Col(LaminartReadout.PERTURB_CELL1, pad);
            if (!inside) throw new IllegalStateException("the perturbation touched plane " + k + " row " + r + " column " + c);
            if (Math.abs(after[i] - before[i] - LaminartReadout.PERTURB_DELTA) > 1e-15) {
                throw new IllegalStateException("the perturbation at plane " + k + " row " + r + " column " + c + " is " + (after[i] - before[i]));
            }
            touched++;
        }
        int want = LaminartReadout.PERTURB_CELL1 - LaminartReadout.PERTURB_CELL0 + 1;
        if (touched != want) throw new IllegalStateException("the perturbation touched " + touched + " entries, not " + want);
    }

    /** Step 5: V21 = 0 and the reflecting boundary, the grid unpadded, printed V1 and V2. */
    static Setting step5Setting() { return Setting.of(STEP5, Params.PRINTED.withV21(0), Options.OFF.withReflect(true), 0); }

    /** Step 6's lever run: V21 = 0 (V2 stays coupled, as in step 1) and the one lever. */
    static Setting step6Setting(Step6Setting s) { return Setting.of(s.label(), Params.PRINTED.withV21(0), s.options(), 0); }

    /** Step 6's three peak runs: V21 = 0 and printed V1 (every switch off). */
    static Setting step6PeakSetting() { return Setting.of(STEP6_PEAK, Params.PRINTED.withV21(0), Options.OFF, 0); }

    // ---------------------------------------------------------------- step 0

    /**
     * Before the six runs: each regenerated start of Fig 4 and Fig 5 is the committed one, by seed, sources and weights
     * (the header of the start record) and by {@code probe-start-distance}. A start that is not the committed one would
     * make the baseline a different experiment, so this throws before any run.
     */
    static void preflight(Path probes) {
        for (Stim stim : fig45()) {
            for (int k = 1; k <= 3; k++) {
                var item = new Rdr096BistabilityProbe.Item(LaminartData.Bin.CENTRE, stim, k);
                var committed = Rdr097Baseline.start(probes, stim, k);
                if (committed == null) throw new IllegalStateException("no committed start record " + item.record(probes));
                var mix = Rdr097Starts.regenerate(stim, k);
                String where = stim.name() + " start " + k;
                if (mix.seed() != committed.seed()) throw new IllegalStateException(where + ": seed " + mix.seed() + ", committed " + committed.seed());
                if (!Rdr097Starts.sourcesText(mix).equals(committed.sources())) {
                    throw new IllegalStateException(where + ": sources " + Rdr097Starts.sourcesText(mix) + ", committed " + committed.sources());
                }
                double want = committedStartDistance(item, probes), got = Rdr097Starts.startDistance(stim, k, mix);
                if (Math.abs(want - got) > 1e-6) throw new IllegalStateException(where + ": start distance " + got + ", committed " + want);
            }
        }
    }

    private static double committedStartDistance(Rdr096BistabilityProbe.Item item, Path probes) {
        try {
            return LaminartGateRuns.parseRunRecord(Files.readString(item.record(probes))).get("probe-start-distance")[0];
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Six runs: Figs 4 and 5, attention on, printed model, from probe starts 1 to 3. */
    static List<Done> step0(Path root, Spec spec, int threads) {
        preflight(Rdr096BistabilityProbe.ROOT);
        return Rdr097Runner.run(step0Setting(), fig45(), PROBE_STARTS, PEAK, root, spec, threads);
    }

    // ---------------------------------------------------------------- steps 1 and 2

    /** Two runs: V21 = 0 (V2 still coupled), Figs 4 and 5, attention on, from rest. */
    static List<Done> step1(Path root, Spec spec, int threads) {
        return Rdr097Runner.run(step1Setting(), fig45(), List.of(Start.REST), PEAK, root, spec, threads);
    }

    /** One run: Fig 4 padded by 12 columns beyond each edge, attention on, from rest. */
    static List<Done> step2(Path root, Spec spec, int threads) {
        return Rdr097Runner.run(step2Setting(), List.of(FIG4), List.of(Start.REST), PEAK, root, spec, threads);
    }

    // ---------------------------------------------------------------- steps 5 and 6

    /** One run: Fig 4 with V21 = 0 and the reflecting boundary, on the unpadded grid, attention on, from rest. */
    static List<Done> step5(Path root, Spec spec, int threads) {
        return Rdr097Runner.run(step5Setting(), List.of(FIG4), List.of(Start.REST), PEAK, root, spec, threads);
    }

    /**
     * Nineteen runs from rest, independent, on up to {@code threads} threads: the eight {@link #step6Settings} on Figs 4 and 5 at the
     * printed peak (the settings' order, Fig 4 before Fig 5), then Fig 4 at peaks 0.05, 0.1 and 0.2 with printed V1. A run whose record
     * is on disk is skipped. Step 6 runs only if step 5's verdict says it does ({@link Rdr097Phase0Verdicts#step6Runs}); that is the
     * caller's check, made before this is called.
     */
    static List<Done> step6(Path root, Spec spec, int threads) {
        var tasks = new ArrayList<Callable<Done>>();
        for (Step6Setting s : step6Settings()) {
            var setting = step6Setting(s);
            for (Stim stim : fig45()) tasks.add(() -> logged(Rdr097Runner.runOne(setting, stim, Start.REST, PEAK, root, spec, Rdr097Runner.STANDARD, null)));
        }
        var peakSetting = step6PeakSetting();
        for (double peak : STEP6_PEAKS) tasks.add(() -> logged(Rdr097Runner.runOne(peakSetting, FIG4, Start.REST, peak, root, spec, Rdr097Runner.STANDARD, null)));
        return Rdr096BistabilityProbe.parallel(tasks, threads);
    }

    private static Done logged(Done d) {
        var r = d.record();
        System.out.println(r.setting() + "/" + r.stim() + "/p" + r.peak() + " " + r.outcome() + String.format(Locale.ROOT, " t %.1f halvings %d", r.t(), r.halvings())
                           + (d.skipped() ? " (on disk)" : ""));
        return d;
    }

    // ---------------------------------------------------------------- step 3

    /**
     * What the time series holds at each sample: S1 (V1's readout, mean over cells 47 to 51), and the largest per-cell rate
     * ({@link LaminartEquations#cellDxDt}) over grid rows 5 and 6 at cells 6 to 43 and over every row at the same columns.
     * NaN anywhere makes the value NaN.
     */
    static double[] sample(LaminartEquations eq) {
        double s1 = Rdr097Measures.spread(Rdr097Measures.readout(eq.v1.z, eq.rows, eq.cols, LaminartStimuli.FIG4));
        double[] rate = eq.cellDxDt();
        int pad = Rdr097Measures.pad(eq.cols);
        double rows56 = 0, all = 0;
        for (int cell = Rdr097Measures.FIG4_LINE[0]; cell <= Rdr097Measures.FIG4_LINE[Rdr097Measures.FIG4_LINE.length - 1]; cell++) {
            int c = LaminartReadout.fig45Col(cell, pad);
            for (int r = 0; r < eq.rows; r++) {
                double v = rate[r * eq.cols + c];
                all = max(all, v);
                if (r == Rdr097Measures.ROW5 || r == Rdr097Measures.ROW6) rows56 = max(rows56, v);
            }
        }
        return new double[] {s1, rows56, all};
    }

    private static double max(double a, double b) { return Double.isNaN(a) || Double.isNaN(b) ? Double.NaN : Math.max(a, b); }

    /** The file of step 3's time series, beside its record. */
    static Path timecourse(Path root) {
        return Rdr097Record.dir(root, STEP3).resolve(Rdr097Record.base(FIG4.name(), PEAK, Start.REST) + ".timecourse.txt");
    }

    /** A time series: the sample times, and S1 and the two largest rates at each. */
    record Trace(double[] t, double[] s1, double[] rows56, double[] allRows) {}

    static String timecourseText(LaminartRun.Result r) {
        var sb = new StringBuilder("# rdr097 step 3 time course of FIG4 from rest, attention peak ").append(PEAK)
                                                                                                   .append(": t, S1 (V1 readout, mean of cells 47 to 51), largest per-cell rate over grid rows 5 and 6 at cells 6 to 43,"
                                                                                                           + " largest per-cell rate over every row at cells 6 to 43; one line per sample\n");
        sb.append("# outcome ").append(r.outcome()).append(" t ").append(r.t()).append(" dt ").append(r.dt()).append(" halvings ").append(r.halvings())
          .append(" samples ").append(r.sampleT().size()).append('\n');
        for (int i = 0; i < r.sampleT().size(); i++) {
            double[] s = r.samples().get(i);
            sb.append(r.sampleT().get(i)).append(' ').append(s[0]).append(' ').append(s[1]).append(' ').append(s[2]).append('\n');
        }
        return sb.toString();
    }

    static Trace parseTimecourse(String text) {
        var t = new ArrayList<Double>();
        var s1 = new ArrayList<Double>();
        var a = new ArrayList<Double>();
        var b = new ArrayList<Double>();
        for (String l : text.split("\n")) {
            if (l.isBlank() || l.startsWith("#")) continue;
            String[] f = l.trim().split(" ");
            if (f.length != 4) throw new IllegalArgumentException("not a time course line: " + l);
            t.add(Double.parseDouble(f[0]));
            s1.add(Double.parseDouble(f[1]));
            a.add(Double.parseDouble(f[2]));
            b.add(Double.parseDouble(f[3]));
        }
        return new Trace(arr(t), arr(s1), arr(a), arr(b));
    }

    private static double[] arr(List<Double> l) { return l.stream().mapToDouble(Double::doubleValue).toArray(); }

    /**
     * Why a series is not step 3's declared window, or null if it is: the first sample at t = {@code sampleEveryT} (10), the samples
     * {@code sampleEveryT} apart, the last at {@code sampleMaxT} (10000), each to within {@code tol} (a step: t is steps times dt).
     */
    static String windowDefect(double[] t, double tol) {
        double every = STEP3_SPEC.sampleEveryT(), max = STEP3_SPEC.sampleMaxT();
        if (t.length == 0) return "no samples";
        if (Double.isNaN(tol) || tol <= 0) tol = Spec.RDR096.dt();
        if (Math.abs(t[0] - every) > tol) return String.format(Locale.ROOT, "it starts at t = %.1f, not %s", t[0], fmt(every));
        for (int i = 1; i < t.length; i++) {
            if (Math.abs(t[i] - t[i - 1] - every) > tol) {
                return String.format(Locale.ROOT, "the spacing between samples %d and %d is %.1f, not %s", i, i + 1, t[i] - t[i - 1], fmt(every));
            }
        }
        if (Math.abs(t[t.length - 1] - max) > tol) return String.format(Locale.ROOT, "it ends at t = %.1f, not %s", t[t.length - 1], fmt(max));
        return null;
    }

    private static String fmt(double x) { return String.format(Locale.ROOT, "%.0f", x); }

    static Trace readTimecourse(Path root) {
        try {
            return parseTimecourse(Files.readString(timecourse(root)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** One run: Fig 4 from rest, with {@link #sample} read at every sample time; the series is written beside the record. */
    static List<Done> step3(Path root, Spec spec) {
        Rdr097Runner.Extra extra = (r, dir, base) -> Rdr096Step0.writeAtomic(dir.resolve(base + ".timecourse.txt"),
                                                                              timecourseText(r).getBytes(StandardCharsets.UTF_8));
        return Rdr097Runner.run(step3Setting(), List.of(FIG4), List.of(Start.REST), PEAK, root, spec, 1,
                                (from, s) -> LaminartRun.run(from, s, Rdr097Phase0::sample), extra);
    }

    // ---------------------------------------------------------------- step 4

    /**
     * Two fixed-time runs of Fig 4 from rest with symmetrised W, each to {@code readT} (outcome READ_AT_T): the control
     * first in the list, then the perturbed one. They are independent, so they run side by side on up to {@code threads}
     * threads; each writes its record as it finishes.
     */
    static List<Done> step4(Path root, Spec spec, double readT, int threads) {
        var tasks = new ArrayList<Callable<Done>>();
        for (Setting setting : List.of(step4ControlSetting(), step4PerturbedSetting())) {
            tasks.add(() -> {
                var d = Rdr097Runner.runOne(setting, FIG4, Start.REST, PEAK, root, spec, (from, s) -> LaminartRun.runAtT(from, s, readT), null);
                System.out.println(setting.label() + " " + d.record().outcome() + String.format(Locale.ROOT, " t %.1f dt %.6f halvings %d max rate %.3e",
                                   d.record().t(), d.record().dt(), d.record().halvings(), d.record().maxDxDt()) + (d.skipped() ? " (on disk)" : ""));
                return d;
            });
        }
        return Rdr096BistabilityProbe.parallel(tasks, threads);
    }

    /** True if a step-4 record ended where it should: outcome READ_AT_T and t within one step of {@code readT} ({@link Rdr097Phase0Verdicts#readAtFixedTime}). */
    static boolean endedAtReadTime(Rdr097Record r, double readT) {
        return Rdr097Phase0Verdicts.readAtFixedTime(r.outcome(), r.t(), r.dt(), readT);
    }

    static boolean endedAtReadTime(Done d, double readT) { return endedAtReadTime(d.record(), readT); }
}
