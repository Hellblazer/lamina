// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Stim;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0.Lever;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0.Step6Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.P5;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.Step6Result;
import com.hellblazer.lamina.cortical.laminart.Rdr097Runner.Done;
import com.hellblazer.lamina.cortical.laminart.Rdr097Runner.Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

/**
 * The run configuration of RDR-097 Phase 2, steps 1 to 5 and 7 (the lever screen; ART-paqy.8 and its run beads). Steps 6 and 8
 * read these results. Step 8 does not run (no setting of steps 1 to 5 meets S2 at the rest tier, ledger), and step 6 runs on the
 * printed circuit only (no setting of steps 1 to 5 and 7 meets S1, S2, R1 and R2 at the rest tier): it is the last section of this
 * class, not a list of {@link P2Setting}s. Steps 1 to 5 and 7 are lists of {@link P2Setting} ({@link #settings(int)}).
 *
 * <p>Every setting runs on the four stimuli of the start rule, Fig 4 and Fig 5 with attention on at the printed peak 0.02 and
 * with attention off (peak 0, {@link Rdr097Runner#effectivePeak}), each from rest and from probe starts 1, 2 and 3: sixteen runs,
 * under {@link Spec#RDR096}. Start 0 is not used. Every parameter is as printed ({@link Params#PRINTED}, V21 = 1,
 * {@link Options#OFF}) except the lever the setting names:
 *
 * <pre>
 *   step 1  V2 T+ scale 0.7, 0.8, 0.9, 1.0 (Params.withTPlusV2Scale)   p2-tplus-0.7, -0.8, -0.9, -1.0   4 x 16 runs
 *   step 2  H_V2 scale 0.9, 0.8, 0.7 (Options.hV2Scale)                p2-hv2-0.9, -0.8, -0.7           3 x 16
 *   step 3  reflecting boundary (Options.reflect)                      p2-reflect                       16
 *   step 4  V12^4 = 2, printed 5 (Params.withV12Y)                     p2-v12y-2                        16
 *   step 5  symmetrised W (Options.symmetrisedW)                       p2-symw                          16
 *   step 7  V1 T+ scale 1.25; H_V1 scale 0.7, each alone               p2-v1tplus-1.25, p2-hv1-0.7  2 x 16
 * </pre>
 * 192 runs. The directories are under {@link Rdr097Runner#ROOT}, as Phase 0's. A run whose record is on disk is not made again
 * ({@link Rdr097Runner}); {@link Rdr097Phase2Report} scores what is on disk and {@link Rdr097Phase2Runs} (tagged slow) makes the runs.
 *
 * <p>Step 5 runs unless Phase 0 step 4 found P5 ({@link #step5Runs}), and step 7's two settings are the ones Phase 0 step 6 sent
 * on ({@link Rdr097Phase0Verdicts#toPhase2Step7}). The two are written here as constants, and {@link #step7FromDisk} derives
 * them from the on-disk step 6 records so that a test (and the run) can check the constants against the evidence.
 *
 * <p>Step 6a (the end of this class) is the attention peaks 0.05, 0.1 and 0.2 on the printed circuit, attention on only, in
 * {@code p2-printed}: the modulation check first (one blank-stimulus run per peak, from rest), then Figs 4 and 5 from rest and probe
 * starts 1 to 3 at each peak that passed it. It is not in {@link #STEPS} or {@link #settings}, whose runs are sixteen per setting.
 */
final class Rdr097Phase2 {

    private Rdr097Phase2() {}

    /** The printed attention peak of Figs 4 and 5, the peak the attention-on stimuli run at in steps 1 to 5 and 7. */
    static final double PEAK = Rdr097Phase0.PEAK;

    static final Stim FIG4 = Rdr097Phase0.FIG4, FIG5 = Rdr097Phase0.FIG5, FIG4_OFF = Rdr096Step0.stim("FIG4_ATT_OFF"),
        FIG5_OFF = Rdr096Step0.stim("FIG5_ATT_OFF");

    /** The four stimuli of the start rule: Figs 4 and 5 with attention on, then with attention off. */
    static final List<Stim> STIMS = List.of(FIG4, FIG5, FIG4_OFF, FIG5_OFF);

    /** Rest, then the probe starts 1 to 3 (start 0 is not used). */
    static final List<Start> STARTS = List.of(Start.REST, Start.START1, Start.START2, Start.START3);

    /** The steps this class configures, in the RDR's order. */
    static final List<Integer> STEPS = List.of(1, 2, 3, 4, 5, 7);

    static final double[] STEP1_SCALES = {.7, .8, .9, 1.0}, STEP2_SCALES = {.9, .8, .7};

    /** Step 4's V12^4 (printed 5). */
    static final double STEP4_V12Y = 2;

    /** Step 7's two settings, as Phase 0 step 6 sent them on: V1 T+ scale 1.25 and H_V1 scale 0.7, each alone. */
    static final List<Step6Setting> STEP7 = List.of(new Step6Setting(Lever.V1_TPLUS, 1.25), new Step6Setting(Lever.H_V1, .7));

    /** One setting of a step: the step, the runner setting (label, circuit, fingerprint) and what the lever is in words. */
    record P2Setting(int step, Setting setting, String text) {
        String label() { return setting.label(); }
    }

    /** One run of a setting: its stimulus, start and the peak it runs at (0 for the attention-off stimuli). */
    record Run(Stim stim, Start start, double peak) {}

    private static P2Setting of(int step, String label, Params params, Options options, String text) {
        return new P2Setting(step, Setting.of(label, params, options, 0), text);
    }

    // ---------------------------------------------------------------- the settings

    static List<P2Setting> step1Settings() {
        var l = new ArrayList<P2Setting>();
        for (double x : STEP1_SCALES) {
            l.add(of(1, "p2-tplus-" + x, Params.PRINTED.withTPlusV2Scale(x), Options.OFF, "V2 T+ scale " + x));
        }
        return List.copyOf(l);
    }

    static List<P2Setting> step2Settings() {
        var l = new ArrayList<P2Setting>();
        for (double x : STEP2_SCALES) {
            l.add(of(2, "p2-hv2-" + x, Params.PRINTED, Options.OFF.withHV2Scale(x), "H_V2 scale " + x));
        }
        return List.copyOf(l);
    }

    static List<P2Setting> step3Settings() {
        return List.of(of(3, "p2-reflect", Params.PRINTED, Options.OFF.withReflect(true), "reflecting boundary"));
    }

    static List<P2Setting> step4Settings() {
        return List.of(of(4, "p2-v12y-2", Params.PRINTED.withV12Y(STEP4_V12Y), Options.OFF, "V12^4 = 2 (printed 5)"));
    }

    static List<P2Setting> step5Settings() {
        return List.of(of(5, "p2-symw", Params.PRINTED, Options.OFF.withSymmetrisedW(true), "symmetrised W"));
    }

    /** Step 7's label: {@code p2-<lever>-<scale>}, as Phase 0 step 6's {@link Step6Setting#label()} without its step prefix. */
    static String step7Label(Step6Setting s) { return "p2-" + s.lever().tag + "-" + s.scale(); }

    static List<P2Setting> step7Settings() {
        var l = new ArrayList<P2Setting>();
        for (Step6Setting s : STEP7) l.add(of(7, step7Label(s), Params.PRINTED, s.options(), s.text() + " (V21 = 1, V2 as printed)"));
        return List.copyOf(l);
    }

    /** The settings of one step ({@link #STEPS}), in the order the RDR lists them. */
    static List<P2Setting> settings(int step) {
        return switch (step) {
            case 1 -> step1Settings();
            case 2 -> step2Settings();
            case 3 -> step3Settings();
            case 4 -> step4Settings();
            case 5 -> step5Settings();
            case 7 -> step7Settings();
            default -> throw new IllegalArgumentException("no Phase 2 step " + step + " here: steps 1 to 5 and 7 (step 6 is the printed circuit's: printedSetting(), step6(); step 8 does not run)");
        };
    }

    /** Every setting of steps 1 to 5 and 7, in the RDR's order. */
    static List<P2Setting> all() {
        var l = new ArrayList<P2Setting>();
        for (int step : STEPS) l.addAll(settings(step));
        return List.copyOf(l);
    }

    // ---------------------------------------------------------------- the runs of a setting

    /** The sixteen runs of a setting at attention peak {@code peak}, stimulus-major then start, with the peak each uses. */
    static List<Run> runs(double peak) {
        var l = new ArrayList<Run>();
        for (Stim stim : STIMS) for (Start start : STARTS) l.add(new Run(stim, start, Rdr097Runner.effectivePeak(stim, peak)));
        return List.copyOf(l);
    }

    /** The sixteen runs at the printed peak. */
    static List<Run> runs() { return runs(PEAK); }

    /** Where a run's record is. */
    static Path record(Path root, P2Setting s, Run r) { return Rdr097Record.record(root, s.label(), r.stim().name(), r.peak(), r.start()); }

    /** How many of a setting's sixteen records are on disk. */
    static int onDisk(Path root, P2Setting s) {
        int n = 0;
        for (Run r : runs()) if (java.nio.file.Files.exists(record(root, s, r))) n++;
        return n;
    }

    /** One setting's sixteen runs on up to {@code threads} threads; a run whose record is on disk is skipped. */
    static List<Done> run(P2Setting s, Path root, Spec spec, int threads) {
        return Rdr097Runner.run(s.setting(), STIMS, STARTS, PEAK, root, spec, threads);
    }

    /** A step's settings, one after the other (sixteen runs side by side within each), results in the settings' order. */
    static List<Done> step(int step, Path root, Spec spec, int threads) {
        var out = new ArrayList<Done>();
        for (P2Setting s : settings(step)) out.addAll(run(s, root, spec, threads));
        return out;
    }

    static List<Done> step1(Path root, Spec spec, int threads) { return step(1, root, spec, threads); }

    static List<Done> step2(Path root, Spec spec, int threads) { return step(2, root, spec, threads); }

    static List<Done> step3(Path root, Spec spec, int threads) { return step(3, root, spec, threads); }

    static List<Done> step4(Path root, Spec spec, int threads) { return step(4, root, spec, threads); }

    static List<Done> step5(Path root, Spec spec, int threads) { return step(5, root, spec, threads); }

    static List<Done> step7(Path root, Spec spec, int threads) { return step(7, root, spec, threads); }

    // ---------------------------------------------------------------- the gates on steps 5 and 7

    private static Rdr097Record rest(Path root, String label, String stim) { return Rdr097Record.find(root, label, stim, Rdr097Phase0.PEAK, Start.REST); }

    private static double r2(Rdr097Record r) { return Rdr097Measures.asymmetry(r.cells().v2Row5(), r.cells().v2Row6(), Rdr097Measures.FIG4_LINE); }

    /** Phase 0 step 4's verdict from the records under {@code root}, or null if either of its two runs is not on disk. */
    static P5 step4Verdict(Path root) {
        var c = rest(root, Rdr097Phase0.STEP4_CONTROL, "FIG4");
        var p = rest(root, Rdr097Phase0.STEP4_PERTURBED, "FIG4");
        if (c == null || p == null) return null;
        return Rdr097Phase0Verdicts.p5(Rdr097Phase0.endedAtReadTime(c, Rdr097Phase0.STEP4_READ_T), r2(c),
                                       Rdr097Phase0.endedAtReadTime(p, Rdr097Phase0.STEP4_READ_T), r2(p), p.maxDxDt());
    }

    /**
     * Whether step 5 (symmetrised W) runs: "unless Phase 0 step 4 found P5; that is, when step 4 found the state stable or left P5
     * undecided" (RDR-097, Phase 2 step 5). False when step 4's records are not on disk, since then nothing says it may run, and
     * false when step 4 is NOT_EVALUABLE (a run not read at t = 40000), a case the RDR does not settle. {@link #step5Refusal} says why.
     */
    static boolean step5Runs(Path root) {
        var v = step4Verdict(root);
        return v != null && v != P5.HOLDS && v != P5.NOT_EVALUABLE;
    }

    /** Why step 5 does not run, or null if it does. */
    static String step5Refusal(Path root) {
        var v = step4Verdict(root);
        if (v == null) return "Phase 0 step 4 is not on disk: nothing says step 5 may run";
        if (v == P5.HOLDS) return "Phase 0 step 4 found P5: step 5 does not run";
        if (v == P5.NOT_EVALUABLE) return "Phase 0 step 4 is not evaluable (a run was not read at t = 40000) and the RDR does not settle that case: step 5 does not run until Sam rules";
        return null;
    }

    /**
     * The settings Phase 0 step 6 sent to step 7, from its records under {@code root} through
     * {@link Rdr097Phase0Verdicts#toPhase2Step7}: empty if step 5 found the tail seeded by the grid's edges (step 6 does not run).
     * Throws if a step 6 lever run is not on disk.
     */
    static List<Step6Setting> step7FromDisk(Path root) {
        var five = rest(root, Rdr097Phase0.STEP5, "FIG4");
        if (five == null) throw new IllegalStateException("Phase 0 step 5 is not on disk: step 6, and so step 7, is not decided");
        if (!Rdr097Phase0Verdicts.step6Runs(Rdr097Phase0Verdicts.step5(five.outcome(), Rdr097Measures.spread(five.cells().v1())))) return List.of();
        var results = new ArrayList<Step6Result>();
        for (Step6Setting st : Rdr097Phase0.step6Settings()) {
            var r4 = rest(root, st.label(), "FIG4");
            var r5 = rest(root, st.label(), "FIG5");
            if (r4 == null || r5 == null) throw new IllegalStateException("Phase 0 step 6 run is not on disk: " + st.label());
            results.add(new Step6Result(st, Rdr097Phase0Verdicts.stopsSpread(r4.outcome(), Rdr097Measures.spread(r4.cells().v1()),
                                                                             r5.outcome(), Rdr097Measures.spread(r5.cells().v1()))));
        }
        return Rdr097Phase0Verdicts.toPhase2Step7(results);
    }

    // ---------------------------------------------------------------- step 6a: attention peaks on the printed circuit

    /** Step 6's larger peaks (x2.5, x5, x10 of the printed 0.02). */
    static final double[] STEP6_PEAKS = {.05, .1, .2};

    /** The directory of the printed circuit's step 6 runs, the modulation checks' (BLANK.p&lt;peak&gt;.rest) included. */
    static final String PRINTED_LABEL = "p2-printed";

    /** Step 6 runs attention on only: Figs 4 and 5, each from rest and probe starts 1 to 3 (RDR-097, Phase 2 step 6). */
    static final List<Stim> STEP6_STIMS = List.of(FIG4, FIG5);

    /** The printed circuit ({@link Params#PRINTED}, {@link Options#OFF}, column pad 0) as step 6's setting. */
    static P2Setting printedSetting() { return of(6, PRINTED_LABEL, Params.PRINTED, Options.OFF, "the printed circuit"); }

    /** The eight runs of a passing peak: Figs 4 and 5 with attention on at {@code peak}, stimulus-major then start. No attention-off run. */
    static List<Run> step6Runs(double peak) {
        var l = new ArrayList<Run>();
        for (Stim stim : STEP6_STIMS) for (Start start : STARTS) l.add(new Run(stim, start, Rdr097Runner.effectivePeak(stim, peak)));
        return List.copyOf(l);
    }

    /** A run of the plan with the peak it belongs to. */
    record Planned(double peak, Run run) {}

    /** The peaks that passed, in the order given; a null (a check not made yet) has not passed. */
    static List<Double> passingPeaks(List<Modulation> checks) {
        var l = new ArrayList<Double>();
        for (Modulation m : checks) if (m != null && m.passes()) l.add(m.peak()); // null: the peak's blank run is not on disk, so it has not passed
        return List.copyOf(l);
    }

    /** The runs step 6 makes after its checks ({@link #step6} runs the peaks this plan names): {@link #step6Runs} for each passing peak and nothing for a failing one. */
    static List<Planned> step6Plan(List<Modulation> checks) {
        var l = new ArrayList<Planned>();
        for (double peak : passingPeaks(checks)) for (Run r : step6Runs(peak)) l.add(new Planned(peak, r));
        return List.copyOf(l);
    }

    // ---- the modulation check

    /** The largest layer 2/3 z of one area and where it is: orientation plane, grid row and column. */
    record ZMax(double z, int plane, int row, int col) {}

    /**
     * The largest z of {@code z} (a plane-major {@code rows x cols} lattice of orientation planes: index plane * rows * cols +
     * row * cols + col, as the equations lay it out) and its cell; the first NaN, with its cell, if any is NaN.
     */
    static ZMax zMax(double[] z, int rows, int cols) {
        int n = rows * cols;
        if (n <= 0 || z.length != LaminartEquations.K * n) {
            throw new IllegalArgumentException("a z of " + z.length + " values is not " + LaminartEquations.K + " orientation planes of a " + rows + " x " + cols + " lattice");
        }
        int at = 0;
        for (int i = 0; i < z.length; i++) {
            if (Double.isNaN(z[i])) { at = i; break; }
            if (z[i] > z[at]) at = i;
        }
        return new ZMax(z[at], at / n, (at % n) / cols, at % cols);
    }

    /**
     * One peak's modulation check (RDR-097, Technical Design): the run's outcome and the largest layer 2/3 z of V1 and of V2 over
     * every row, column and orientation plane of the lattice at the end state. It passes when the run converged and both are at
     * or below 0.2, F's threshold ({@link Rdr097Measures#modulationMet}); the z is the raw layer 2/3 z, not its positive part.
     */
    record Modulation(double peak, Outcome outcome, ZMax v1, ZMax v2, boolean passes) {}

    /** The check from an end state's z arrays (V1's and V2's, on a {@code rows x cols} lattice). */
    static Modulation modulation(double peak, Outcome outcome, double[] v1z, double[] v2z, int rows, int cols) {
        var a = zMax(v1z, rows, cols);
        var b = zMax(v2z, rows, cols);
        return new Modulation(peak, outcome, a, b, Rdr097Measures.modulationMet(outcome == Outcome.CONVERGED, a.z(), b.z()));
    }

    /** Equal as numbers: -0.0 equals 0.0 (the record's largest z is {@code Math.max}'s, the state's is the first of its ties), NaN equals NaN. */
    private static boolean same(double a, double b) { return a == b || (Double.isNaN(a) && Double.isNaN(b)); }

    /**
     * The check at {@code peak} from the blank run on disk: the outcome from its record, the z from the end state saved beside
     * it (so the cell of the largest z is known). Null if the run is not on disk. The record's own largest z must agree with the
     * state's, else the files are not one run's and this throws.
     */
    static Modulation modulation(Path root, double peak) {
        var s = printedSetting().setting();
        var rec = Rdr097Record.find(root, s.label(), Rdr097Runner.BLANK.name(), peak, Start.REST);
        if (rec == null) return null;
        var eq = s.circuit().build(Rdr097Runner.BLANK, peak);
        Rdr097Record.readState(Rdr097Record.state(root, s.label(), Rdr097Runner.BLANK.name(), peak, Start.REST),
                               Rdr097Record.key(s.label(), Rdr097Runner.BLANK.name(), peak, Start.REST), eq);
        var m = modulation(peak, rec.outcome(), eq.v1.z, eq.v2.z, eq.rows, eq.cols);
        if (!same(m.v1().z(), rec.zMaxV1()) || !same(m.v2().z(), rec.zMaxV2())) {
            throw new IllegalStateException("the end state of the blank run at peak " + peak + " holds largest z " + m.v1().z() + " (V1) and " + m.v2().z()
                                            + " (V2), its record " + rec.zMaxV1() + " and " + rec.zMaxV2() + ": they are not one run's");
        }
        return m;
    }

    /** The modulation checks on disk, in {@link #STEP6_PEAKS} order; null for a peak whose blank run is not there. */
    static List<Modulation> modulations(Path root) {
        var l = new ArrayList<Modulation>();
        for (double peak : STEP6_PEAKS) l.add(modulation(root, peak));
        return l;
    }

    // ---- the runs

    /** How many of step 6's records are on disk: the blank runs and the eight runs of each peak. */
    static int step6OnDisk(Path root) {
        int n = 0;
        for (double peak : STEP6_PEAKS) {
            if (Files.exists(Rdr097Record.record(root, PRINTED_LABEL, Rdr097Runner.BLANK.name(), peak, Start.REST))) n++;
            for (Run r : step6Runs(peak)) if (Files.exists(record(root, printedSetting(), r))) n++;
        }
        return n;
    }

    /** The three modulation-check runs (blank stimulus, attention on at each peak, from rest), side by side on up to {@code threads}. */
    static List<Done> modulationRuns(Path root, Spec spec, int threads) {
        var s = printedSetting().setting();
        var tasks = new ArrayList<Callable<Done>>();
        for (double peak : STEP6_PEAKS) {
            tasks.add(() -> {
                var d = Rdr097Runner.runOne(s, Rdr097Runner.BLANK, Start.REST, peak, root, spec);
                System.out.println(PRINTED_LABEL + "/BLANK/p" + peak + " " + d.record().outcome()
                                   + String.format(java.util.Locale.ROOT, " t %.1f halvings %d", d.record().t(), d.record().halvings()) + (d.skipped() ? " (on disk)" : ""));
                return d;
            });
        }
        return Rdr096BistabilityProbe.parallel(tasks, threads);
    }

    /** One passing peak's eight runs, on up to {@code threads} threads; a run whose record is on disk is skipped. */
    static List<Done> peakRuns(double peak, Path root, Spec spec, int threads) {
        return Rdr097Runner.run(printedSetting().setting(), STEP6_STIMS, STARTS, peak, root, spec, threads);
    }

    /** Step 6's result: the check runs, the checks read from their end states, and the eight runs of each passing peak. */
    record Step6(List<Done> checks, List<Modulation> modulation, Map<Double, List<Done>> runs) {
        int runCount() {
            int n = checks.size();
            for (var l : runs.values()) n += l.size();
            return n;
        }
    }

    /** Step 6a: the three checks, then the eight runs of each peak that passed. A peak that failed is not run. */
    static Step6 step6(Path root, Spec spec, int threads) {
        var checkRuns = modulationRuns(root, spec, threads);
        var checks = modulations(root);
        var runs = new LinkedHashMap<Double, List<Done>>();
        for (double peak : step6Plan(checks).stream().map(Planned::peak).distinct().toList()) runs.put(peak, peakRuns(peak, root, spec, threads));
        return new Step6(checkRuns, checks, runs);
    }
}
