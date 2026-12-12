// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Amount;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Basis;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Digitized;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Envelope;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Mode;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Power;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.PowerSamples;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Regions;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Group;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Run;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Start;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Stim;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

/**
 * The Step 0 scorer of RDR-096 (ART-7l1h.3): reads the runs {@link Rdr096Step0} wrote and applies
 * {@link Rdr096PassRule} to them. It reimplements none of the rule; it assembles the printed model's four-reading
 * envelopes, the eight kernel draws and the positive control's four readings, and hands them to the scorer.
 *
 * <p>What it computes, under the ledger's rules (docs/laminart/rdr-096/ledger.md):
 * <ul>
 * <li>each calibration figure's printed-model pass fraction (every sample compared, as the RDR reports it) and under
 *     the amount criterion in force after the power control, which is what the null control asserts (item 2);
 * <li>G1 to G5 (G1, G2, G3, G4a, G4b, G5a, G5b, G5c) at the four readings and on the eight draws:
 *     {@link Rdr096PassRule#stability}; the verdict stays at CENTRE (item 1). A criterion on a draw holds when that
 *     draw converged on every calibration stimulus (the scope rule of the ledger's "Draw convergence": one stimulus
 *     failing fails every criterion and figure of the scope) and its margin is above 0;
 * <li>the positive control on Fig 1b (T+ 1.0 as the "paper"), which is ok only when the scorer says so and every
 *     Fig 1b run it read converged (a Step 0 rule recorded in the ledger: a control read from runs that did not converge
 *     says nothing). Its bistability is reported and is not part of ok (also a Step 0 rule recorded in the ledger);
 * <li>each figure's power (draws passing of 8, per-scope convergence), also on the other power-sample reading, the
 *     figures that keep value samples and the decision ({@link #decide}).
 * </ul>
 * A section whose runs are not all on disk is reported "not scored"; the printed group is required. With the draws
 * missing, the null control is provisional (every sample compared). A printed run that did not converge stays in the
 * envelope (the RDR is silent) and makes the null control, the power result and the stop decision PROVISIONAL.
 */
final class Rdr096Step0Scorer {

    private Rdr096Step0Scorer() {}

    // ---------------------------------------------------------------- reading the outputs

    /** A run as the scorer sees it; {@code outcome} is null for a second start the runner refused. */
    record Rec(Outcome outcome, boolean rerun, int halvings, double t, double[] readout, String refused) {
        boolean converged() { return outcome == Outcome.CONVERGED; }

        boolean refusedStart() { return outcome == null; }
    }

    /** Where runs come from: the files, or a test's synthetic runs. Null when a run is absent. */
    interface Source { Rec get(Run run); }

    record FileSource(Path root) implements Source {
        @Override
        public Rec get(Run run) {
            try {
                if (Files.exists(run.refusal(root))) {
                    return new Rec(null, false, 0, Double.NaN, null, Files.readString(run.refusal(root)).trim());
                }
                if (!Files.exists(run.record(root))) return null;
                var m = LaminartGateRuns.parseRunRecord(Files.readString(run.record(root)));
                return new Rec(Outcome.values()[(int) m.get("outcome")[0]], m.get("rerun")[0] == 1,
                               (int) m.get("halvings")[0], m.get("t")[0], m.get("readout"), null);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }

    // ---------------------------------------------------------------- the figures and criteria

    /** A calibration figure: its digitized file and the stimulus each digitized curve is read from. */
    record Figure(String name, String file, Map<String, String> curveStim) {}

    static final List<Figure> FIGURES = List.of(
        new Figure("1b", "fig1b.txt", Map.of("with_flankers", "FIG1_LOW_FLANKERS", "without_flankers", "FIG1_LOW_ALONE")),
        new Figure("1c", "fig1c.txt", Map.of("with_flankers", "FIG1_HIGH_FLANKERS", "without_flankers", "FIG1_HIGH_ALONE")),
        new Figure("3e", "fig3e.txt", Map.of("bar_alone", "FIG3A", "iso_orientation", "FIG3B", "cross_orientation", "FIG3C")),
        new Figure("4c", "fig4c.txt", Map.of("layer23_cross_section", "FIG4")),
        new Figure("5c", "fig5c.txt", Map.of("layer23_cross_section", "FIG5")));

    /** The shape criteria of G1 to G5, in report order. */
    static final List<String> CRITERIA = List.of("G1", "G2", "G3", "G4a", "G4b", "G5a", "G5b", "G5c");

    /** The criteria's margins from the readouts of the stimuli (by stimulus name); NaN where a readout is absent. */
    static Map<String, Double> margins(Function<String, double[]> readout) {
        Regions r4 = Rdr096PassRule.regions(LaminartStimuli.FIG4.input()), r5 = Rdr096PassRule.regions(LaminartStimuli.FIG5.input());
        Map<String, Double> m = new LinkedHashMap<>();
        m.put("G1", Rdr096PassRule.g1(readout.apply("FIG1_LOW_FLANKERS"), readout.apply("FIG1_LOW_ALONE")).margin());
        m.put("G2", Rdr096PassRule.g2(readout.apply("FIG1_HIGH_FLANKERS"), readout.apply("FIG1_HIGH_ALONE")).margin());
        m.put("G3", Rdr096PassRule.g3(readout.apply("FIG3A")[0], readout.apply("FIG3B")[0], readout.apply("FIG3C")[0]).margin());
        m.put("G4a", Rdr096PassRule.g4a(readout.apply("FIG4"), r4).margin());
        m.put("G4b", Rdr096PassRule.g4b(readout.apply("FIG4"), readout.apply("FIG4_ATT_OFF"), r4).margin());
        m.put("G5a", Rdr096PassRule.g5a(readout.apply("FIG5"), r5).margin());
        m.put("G5b", Rdr096PassRule.g5b(readout.apply("FIG5"), r5).margin());
        m.put("G5c", Rdr096PassRule.g5c(readout.apply("FIG5"), readout.apply("FIG5_ATT_OFF"), r5).margin());
        return m;
    }

    // ---------------------------------------------------------------- the decision

    /**
     * Why a figure is underpowered (ledger, "Step 0 runner and scorer rules"). Of the eight draws, {@code p} pass the
     * figure, {@code n} did not converge on every calibration stimulus (they fail every figure) and {@code e} converged
     * and still failed on amount; p + n + e is 8. A figure is underpowered with fewer than {@link Rdr096PassRule#MIN_POWERED}
     * passing. {@link #ENVELOPE}: the envelope failures alone underpower it (e at least 3, n below 3).
     * {@link #NON_CONVERGENCE}: the non-converged draws alone do (n at least 3, e below 3). {@link #BOTH}: each does.
     * {@link #JOINT}: neither does alone and together they do. The label changes the close's wording only, never the stop.
     */
    enum Cause {
        ENVELOPE, NON_CONVERGENCE, BOTH, JOINT;

        /** How many failing draws alone leave a figure below the minimum: 8 - 6 + 1 = 3. */
        static final int ALONE = Rdr096PassRule.DRAWS - Rdr096PassRule.MIN_POWERED + 1;

        static Cause of(int nonConverged, int envelopeFailures) {
            boolean env = envelopeFailures >= ALONE, non = nonConverged >= ALONE;
            return env && non ? BOTH : env ? ENVELOPE : non ? NON_CONVERGENCE : JOINT;
        }
    }

    /**
     * The Step 0 decision. {@code powers} has one entry per figure of {@code figures}; {@code nonConvergedDraws} is how
     * many of the eight draws did not converge on every calibration stimulus (a draw failing that way fails every
     * figure, ledger "Draw convergence"). {@code stop}: fewer than two figures keep their value samples.
     * {@code envelopeFailures} is e of {@link Cause} per figure.
     */
    record Decision(boolean stop, List<String> keepValueSamples, List<String> underpowered, Map<String, Cause> causes,
                    Map<String, Integer> envelopeFailures, boolean fig1bUnderpowered, int nonConvergedDraws, String text) {}

    static Decision decide(List<String> figures, List<Power> powers, int nonConvergedDraws) {
        if (figures.size() != powers.size()) throw new IllegalArgumentException("one power per figure");
        var keep = new ArrayList<String>();
        var under = new ArrayList<String>();
        var causes = new LinkedHashMap<String, Cause>();
        var envFail = new LinkedHashMap<String, Integer>();
        boolean[] keeps = new boolean[figures.size()];
        for (int i = 0; i < figures.size(); i++) {
            Power p = powers.get(i);
            int e = p.draws() - p.passing() - nonConvergedDraws;
            if (e < 0) throw new IllegalArgumentException("more non-converged draws than failing draws");
            envFail.put(figures.get(i), e);
            keeps[i] = !p.underpowered();
            if (keeps[i]) {
                keep.add(figures.get(i));
            } else {
                under.add(figures.get(i));
                causes.put(figures.get(i), Cause.of(nonConvergedDraws, e));
            }
        }
        boolean stop = !Rdr096PassRule.canGate(keeps);
        boolean fig1b = under.contains("1b");
        var sb = new StringBuilder();
        if (stop) {
            sb.append("STOP: ").append(keep.size()).append(" of ").append(figures.size())
              .append(" calibration figures keep their value samples (").append(keep.isEmpty() ? "none" : String.join(", ", keep))
              .append("); at least ").append(Rdr096PassRule.MIN_FIGURES_WITH_VALUES).append(" are needed. The calibration set cannot gate and the candidate search stops at Step 0:")
              .append(" close ART-7l1h.4, .5, .6, .7, .8, .10, .11, .12, .13 and .14 as not run, reason \"Step 0 power-control stop\"; ART-7l1h.9 still runs.");
            sb.append(" Why underpowered: ").append(whyAll(under, causes, nonConvergedDraws, envFail)).append('.');
            if (causes.values().stream().allMatch(c -> c == Cause.ENVELOPE)) {
                sb.append(" The close is \"inconclusive: envelope too narrow\".");
            } else {
                var envelope = under.stream().filter(f -> causes.get(f) == Cause.ENVELOPE).toList();
                sb.append(" The close is inconclusive and names these causes per figure; \"envelope too narrow\" is the wording only for the figures labelled ENVELOPE (")
                  .append(envelope.isEmpty() ? "none" : String.join(", ", envelope)).append(").");
            }
        } else {
            sb.append("PROCEED: ").append(keep.size()).append(" of ").append(figures.size())
              .append(" calibration figures keep their value samples (").append(String.join(", ", keep)).append("); Phase 1 starts.");
            if (!under.isEmpty()) {
                sb.append(" Underpowered, value samples dropped, shape and floor samples kept: ")
                  .append(whyAll(under, causes, nonConvergedDraws, envFail)).append('.');
                var envelope = under.stream().filter(f -> causes.get(f) == Cause.ENVELOPE).toList();
                if (!envelope.isEmpty()) {
                    sb.append(" Their results are labelled \"envelope too narrow\" for ").append(String.join(", ", envelope)).append(" only.");
                }
            }
        }
        if (fig1b) sb.append(" Fig 1b is underpowered; its floor samples still gate.");
        return new Decision(stop, List.copyOf(keep), List.copyOf(under), causes, envFail, fig1b, nonConvergedDraws, sb.toString());
    }

    /** The underpowered figures' causes in words, figures with the same label and counts together. */
    static String whyAll(List<String> under, Map<String, Cause> causes, int nonConverged, Map<String, Integer> envelopeFailures) {
        var groups = new LinkedHashMap<String, List<String>>();
        for (String f : under) groups.computeIfAbsent(causes.get(f) + " " + envelopeFailures.get(f), k -> new ArrayList<>()).add(f);
        var parts = new ArrayList<String>();
        for (var g : groups.values()) parts.add(why(g, causes.get(g.get(0)), nonConverged, envelopeFailures.get(g.get(0))));
        return String.join("; ", parts);
    }

    /** One group of figures' cause in words: the label, n and e, and what alone underpowers them. */
    static String why(List<String> figures, Cause c, int nonConverged, int envelopeFailures) {
        String counts = nonConverged + " of the draws did not converge on every calibration stimulus, " + envelopeFailures
                        + " converged and failed on amount";
        String figs = String.join(", ", figures);
        return switch (c) {
            case ENVELOPE -> figs + ": ENVELOPE (" + counts + "), the envelope alone underpowers them";
            case NON_CONVERGENCE -> figs + ": NON_CONVERGENCE (" + counts + "), the non-converged draws alone underpower them, not the envelope";
            case BOTH -> figs + ": BOTH (" + counts + "), the non-converged draws and the envelope failures each underpower them alone";
            case JOINT -> figs + ": JOINT (" + counts + "), neither alone underpowers the figure and together they do";
        };
    }

    // ---------------------------------------------------------------- the report

    /**
     * What the scorer computed, for the tests and the text. {@code provisional}: the power group is not on disk.
     * {@code printedNotConverged}: the printed runs that did not converge; they stay in the envelope and make the null
     * control, the power result and the stop decision PROVISIONAL. {@code inForce}: the null control's amounts under the
     * amount criterion in force. {@code powerOther}: power on the other power-sample reading (reported, not used).
     * {@code nonConvergedWouldPass}: per figure, how many non-converged draws would pass on amount alone (evidence, not
     * used in the cause label).
     */
    record Report(String text, boolean provisional, List<String> printedNotConverged, Rdr096PassRule.NullControl nullControl,
                  Map<String, Amount> printedAll, Map<String, Amount> inForce, Map<String, Power> power,
                  Map<String, Power> powerOther, Map<String, Integer> nonConvergedWouldPass, Decision decision,
                  Rdr096PassRule.PositiveControl positive, boolean positiveOk,
                  Map<String, Rdr096PassRule.Stability> stability, List<String> flaggedCriteria, List<String> missing) {}

    private static Run printedRun(Bin bin, String stim, int pad) { return Rdr096Step0.printedRun(bin, Rdr096Step0.stim(stim), pad); }

    /**
     * The model values at the samples with a zero where a clipped-end sample reads NaN, so an envelope can be built. A
     * clipped-end sample is never compared; a NaN at any other sample is a NaN the scorer would compare, and throws.
     */
    static double[] noNaN(List<LaminartGateScore.Sample> samples, double[] at, String what) {
        double[] o = at.clone();
        for (int i = 0; i < o.length; i++) {
            if (!Double.isNaN(o[i])) continue;
            if (samples.get(i).status().equals("clipped-end")) o[i] = 0;
            else throw new IllegalStateException("NaN at a compared sample (" + samples.get(i).curve() + " x " + samples.get(i).x() + ") of " + what);
        }
        return o;
    }

    private static String f(String fmt, Object... a) { return String.format(Locale.ROOT, fmt, a); }

    /** RDR-095's committed printed-model readouts, the reference for the cross-check. */
    static final Path RDR095_RESULTS = Path.of("docs", "laminart", "gates-results");

    static Report score(Source src) { return score(src, null); }

    /**
     * Reads every run of the three groups from {@code src}; absent runs are collected, not thrown. With
     * {@code rdr095} (the directory holding RDR-095's BIN/STIM.fp64.txt) the printed model's CENTRE runs are also
     * compared with RDR-095's committed readouts of the same code and stimuli.
     */
    static Report score(Source src, Path rdr095) {
        Map<Group, Map<Run, Rec>> got = new EnumMap<>(Group.class);
        Map<Group, List<Run>> absent = new EnumMap<>(Group.class);
        for (Group g : Group.values()) {
            got.put(g, new LinkedHashMap<>());
            absent.put(g, new ArrayList<>());
            for (Run r : Rdr096Step0.runs(g)) {
                Rec rec = src.get(r);
                if (rec == null) absent.get(g).add(r);
                else got.get(g).put(r, rec);
            }
        }
        var missing = new ArrayList<String>();
        for (Group g : Group.values()) {
            if (!absent.get(g).isEmpty()) {
                missing.add(g.id() + ": " + absent.get(g).size() + " of " + Rdr096Step0.runs(g).size() + " runs missing, first "
                            + absent.get(g).get(0).record(Rdr096Step0.ROOT));
            }
        }
        if (!absent.get(Group.PRINTED).isEmpty()) {
            throw new IllegalStateException("the printed group is required and is not complete: " + missing.get(0));
        }
        boolean havePositive = absent.get(Group.POSITIVE).isEmpty(), havePower = absent.get(Group.POWER).isEmpty();
        var out = new StringBuilder();
        out.append("# RDR-096 Step 0 score (ART-7l1h.3). Generated by Rdr096Step0Scorer from the runs under docs/laminart/rdr-096/step0.\n");
        out.append("# Rules: docs/laminart/rdr-096/ledger.md (items 1 to 3, draw convergence, power samples). Nothing here is written to the ledger yet.\n\n");

        // ---- runs read
        out.append("## Runs read\n");
        for (Group g : Group.values()) {
            var recs = new ArrayList<>(got.get(g).values());
            int conv = 0, notConv = 0, div = 0, stiff = 0, refused = 0, reruns = 0, restarts = 0;
            for (Rec r : recs) {
                if (r.refusedStart()) refused++;
                else {
                    switch (r.outcome()) {
                        case CONVERGED -> conv++;
                        case NOT_CONVERGED -> notConv++;
                        case DIVERGED -> div++;
                        case STIFFNESS_UNMET -> stiff++;
                        case READ_AT_T -> {}
                    }
                    if (r.rerun()) reruns++;
                    restarts += r.halvings();
                }
            }
            out.append(f("%-9s %3d of %3d on disk: converged %d, not-converged %d, diverged %d, stiffness-unmet %d, second starts refused %d; reruns past t 10000 %d; stiffness restarts %d%n",
                         g.id(), recs.size(), Rdr096Step0.runs(g).size(), conv, notConv, div, stiff, refused, reruns, restarts));
        }
        var notConvergedPrinted = new ArrayList<String>();
        var notConvergedPad8 = new ArrayList<String>();
        for (var e : got.get(Group.PRINTED).entrySet()) {
            if (!e.getValue().converged()) {
                String id = e.getKey().caseName() + "/" + e.getKey().bin() + "/" + e.getKey().stim().name() + " " + e.getValue().outcome();
                // only the default-pad runs build the envelope, the baselines and the shape criteria; a pad 8 run feeds
                // the pad 8 diagnostic and its own second start, nothing the null control, power or decision reads
                (e.getKey().pad() == Rdr096Step0.DEFAULT_PAD ? notConvergedPrinted : notConvergedPad8).add(id);
            }
        }
        if (!notConvergedPad8.isEmpty()) {
            out.append("WARNING printed-model pad 8 runs that did not converge. They are read only by the pad 8 diagnostic, and their "
                       + "second starts are refused; the envelope, the controls and the decision do not read them: ")
               .append(notConvergedPad8).append('\n');
        }
        if (!notConvergedPrinted.isEmpty()) {
            out.append("WARNING printed-model runs that did not converge. The RDR is silent on them, so their readouts are used as they stand "
                       + "(in the envelope, the baselines and the shape criteria); their second starts are refused. The null control, the power "
                       + "result and the stop decision are PROVISIONAL until they converge: ")
               .append(notConvergedPrinted).append('\n');
        }
        String provisionalNote = notConvergedPrinted.isEmpty() ? "" : "PROVISIONAL: " + notConvergedPrinted.size()
                                                                       + " printed-model run(s) did not converge and their readouts are in the envelope.\n";
        for (String m : missing) out.append("MISSING ").append(m).append('\n');
        out.append('\n');

        // ---- digitized figures, printed envelopes
        Map<String, Digitized> dig = new LinkedHashMap<>();
        Map<String, Envelope> printedEnv = new LinkedHashMap<>();
        Map<String, double[]> printedCentreAt = new LinkedHashMap<>();
        for (Figure fig : FIGURES) {
            Digitized d = Rdr096PassRule.load(fig.file());
            dig.put(fig.name(), d);
            double[][] byReading = new double[Rdr096Step0.READINGS.length][];
            for (int i = 0; i < byReading.length; i++) {
                Bin bin = Rdr096Step0.READINGS[i];
                double[] at = Rdr096PassRule.modelAt(d.samples(), curves(fig, s -> got.get(Group.PRINTED).get(printedRun(bin, s, Rdr096Step0.DEFAULT_PAD)).readout()));
                byReading[i] = noNaN(d.samples(), at, "the printed model, Fig " + fig.name() + ", " + bin);
                if (bin == Rdr096PassRule.VERDICT_READING) printedCentreAt.put(fig.name(), at);
            }
            printedEnv.put(fig.name(), Envelope.of(byReading));
        }

        // ---- the power control (needed for the amount criterion in force)
        Map<String, Power> power = null, powerOther = null;
        Map<String, Integer> wouldPass = null;
        PowerSamples other = Rdr096PassRule.POWER_SAMPLES == PowerSamples.ALL_VALUE ? PowerSamples.INFORMATIVE_ONLY : PowerSamples.ALL_VALUE;
        Decision decision = null;
        int nonConvergedDraws = 0;
        var drawConv = new ArrayList<boolean[]>();
        var drawOutcomes = new ArrayList<String>();
        if (havePower) {
            int nFig = FIGURES.size();
            boolean[][] pass = new boolean[nFig][Rdr096Step0.DRAWS], passInf = new boolean[nFig][Rdr096Step0.DRAWS];
            int[] wouldPassCount = new int[nFig];
            for (int seed = 1; seed <= Rdr096Step0.DRAWS; seed++) {
                final int sd = seed;
                boolean[] conv = new boolean[Rdr096Step0.CALIBRATION.size()];
                var oc = new StringBuilder();
                for (int i = 0; i < conv.length; i++) {
                    Rec r = got.get(Group.POWER).get(drawRun(sd, Rdr096Step0.CALIBRATION.get(i)));
                    conv[i] = r.converged();
                    if (!conv[i]) oc.append(' ').append(Rdr096Step0.CALIBRATION.get(i).name()).append('=').append(r.outcome());
                }
                drawConv.add(conv);
                boolean all = true;
                for (boolean c : conv) all &= c;
                if (!all) nonConvergedDraws++;
                drawOutcomes.add(oc.toString());
                Amount[] amounts = new Amount[nFig], amountsInf = new Amount[nFig];
                for (int fi = 0; fi < nFig; fi++) {
                    Figure fig = FIGURES.get(fi);
                    Digitized d = dig.get(fig.name());
                    double[] at = Rdr096PassRule.modelAt(d.samples(), curves(fig, s -> got.get(Group.POWER).get(drawRun(sd, Rdr096Step0.stim(s))).readout()));
                    amounts[fi] = Rdr096PassRule.drawAmount(d.samples(), at, printedEnv.get(fig.name()), d.sigma(), Rdr096PassRule.POWER_SAMPLES);
                    amountsInf[fi] = Rdr096PassRule.drawAmount(d.samples(), at, printedEnv.get(fig.name()), d.sigma(), other);
                    if (!all && Rdr096PassRule.drawPasses(true, amounts[fi])) wouldPassCount[fi]++; // amount alone, convergence ignored
                }
                boolean[] p = Rdr096PassRule.drawPassesByFigure(conv, amounts), pi = Rdr096PassRule.drawPassesByFigure(conv, amountsInf);
                for (int fi = 0; fi < nFig; fi++) {
                    pass[fi][seed - 1] = p[fi];
                    passInf[fi][seed - 1] = pi[fi];
                }
            }
            power = new LinkedHashMap<>();
            powerOther = new LinkedHashMap<>();
            wouldPass = new LinkedHashMap<>();
            for (int fi = 0; fi < FIGURES.size(); fi++) {
                power.put(FIGURES.get(fi).name(), Rdr096PassRule.power(pass[fi]));
                powerOther.put(FIGURES.get(fi).name(), Rdr096PassRule.power(passInf[fi]));
                wouldPass.put(FIGURES.get(fi).name(), wouldPassCount[fi]);
            }
            decision = decide(new ArrayList<>(power.keySet()), new ArrayList<>(power.values()), nonConvergedDraws);
        }

        // ---- null control
        Map<String, Amount> printedAll = new LinkedHashMap<>(), inForce = new LinkedHashMap<>();
        for (Figure fig : FIGURES) {
            Digitized d = dig.get(fig.name());
            Envelope env = printedEnv.get(fig.name());
            double[] paper = Rdr096PassRule.paperAt(d.samples());
            printedAll.put(fig.name(), Rdr096PassRule.amount(d.samples(), paper, env, env, d.sigma(), Basis.ALL, Mode.CALIBRATION));
            Basis basis = power == null ? Basis.ALL : Rdr096PassRule.basis(power.get(fig.name()));
            inForce.put(fig.name(), Rdr096PassRule.amount(d.samples(), paper, env, env, d.sigma(), basis, Mode.CALIBRATION));
        }
        var nc = Rdr096PassRule.nullControl(inForce);
        boolean provisional = power == null;
        out.append("## Null control: the printed model's pass fraction per figure (four-reading envelope, calibration rule)\n");
        out.append(provisional ? "PROVISIONAL: the power control is not on disk, so every sample is compared.\n"
                               : "Amount criterion in force after the power control (ledger item 2): underpowered figures are scored on floor and below-axis samples only.\n");
        out.append(provisionalNote);
        out.append(f("%-4s %-22s %-22s %s%n", "fig", "every sample compared", "in force", "uninformative (envelope > 0.05) of considered"));
        for (Figure fig : FIGURES) {
            Amount a = printedAll.get(fig.name()), b = inForce.get(fig.name());
            out.append(f("%-4s %2d of %2d  %-10s %2d of %2d  %-10s %d of %d%n", fig.name(), a.passed(), a.compared(), pct(a),
                         b.passed(), b.compared(), b.hasCriterion() ? pct(b) : "undefined", a.uninformative(), a.considered()));
        }
        out.append("Null control (each fraction below 80%): ").append(nc.ok() ? "OK" : "VIOLATED " + nc.violations() + " undefined " + nc.undefined()).append('\n');
        for (Figure fig : FIGURES) {
            if (printedAll.get(fig.name()).passes()) out.append("NOTE ").append(fig.name()).append(" reaches 80% with every sample compared.\n");
        }
        out.append('\n');

        // ---- shape criteria: four readings and eight draws
        out.append("## G1 to G5 on the printed model at the four readings, and on the eight draws (verdict at CENTRE; the rest is reported)\n");
        Map<Bin, Map<String, Double>> byBin = new EnumMap<>(Bin.class);
        for (Bin bin : Rdr096Step0.READINGS) {
            byBin.put(bin, margins(s -> got.get(Group.PRINTED).get(printedRun(bin, s, Rdr096Step0.DEFAULT_PAD)).readout()));
        }
        Map<String, boolean[]> heldInDraw = new LinkedHashMap<>();
        Map<String, double[]> drawMargins = new LinkedHashMap<>();
        if (havePower) {
            for (String id : CRITERIA) {
                heldInDraw.put(id, new boolean[Rdr096Step0.DRAWS]);
                drawMargins.put(id, new double[Rdr096Step0.DRAWS]);
            }
            for (int seed = 1; seed <= Rdr096Step0.DRAWS; seed++) {
                final int sd = seed;
                var m = margins(s -> got.get(Group.POWER).get(drawRun(sd, Rdr096Step0.stim(s))).readout());
                boolean scopeConverged = true; // the ledger's scope rule: one calibration stimulus failing fails every criterion of the scope
                for (boolean c : drawConv.get(seed - 1)) scopeConverged &= c;
                for (String id : CRITERIA) {
                    drawMargins.get(id)[seed - 1] = m.get(id);
                    heldInDraw.get(id)[seed - 1] = scopeConverged && m.get(id) > 0;
                }
            }
        }
        Map<String, Rdr096PassRule.Stability> stability = new LinkedHashMap<>();
        out.append(f("%-4s %-9s %-9s %-9s %-9s | %-7s %-6s %-13s %-13s%n", "", "CENTRE", "FLOOR", "CEILING", "ZERO_HALF", "verdict", "stable", "readings held", "draws held"));
        for (String id : CRITERIA) {
            Map<Bin, Boolean> held = new EnumMap<>(Bin.class);
            for (Bin bin : Rdr096Step0.READINGS) held.put(bin, byBin.get(bin).get(id) > 0);
            var st = havePower ? Rdr096PassRule.stability(held, heldInDraw.get(id)) : Rdr096PassRule.stability(held);
            stability.put(id, st);
            out.append(f("%-4s %+9.4f %+9.4f %+9.4f %+9.4f | %-7s %-6s %d of %d         %s%n", id, byBin.get(Bin.CENTRE).get(id),
                         byBin.get(Bin.FLOOR).get(id), byBin.get(Bin.CEILING).get(id), byBin.get(Bin.ZERO_AT_HALF).get(id),
                         st.verdict() ? "holds" : "MISSES", st.stable() ? "yes" : "NO", st.readingsPassing(), st.readings(),
                         havePower ? st.drawsPassing() + " of " + st.draws() : "not scored"));
        }
        var flagged = new ArrayList<String>();
        if (havePower) {
            for (var e : stability.entrySet()) {
                if (e.getValue().drawsPassing() * 2 < e.getValue().draws()) {
                    flagged.add(e.getKey() + " held in " + e.getValue().drawsPassing() + " of " + e.getValue().draws() + " draws (verdict at CENTRE "
                                + (e.getValue().verdict() ? "holds" : "misses") + "; " + nonConvergedDraws
                                + " draws did not converge on every calibration stimulus and count against every criterion)");
                }
            }
            out.append(flagged.isEmpty() ? "Ledger item 1 check: every criterion holds in at least half the draws.\n"
                                         : "Ledger item 1 check, criteria held in fewer than half the draws: " + flagged
                                           + ". Whether that is a reason to treat a criterion differently goes to Sam; this scorer changes nothing.\n");
            out.append("Margins per draw (x: the draw did not converge on every calibration stimulus, or the margin is not above 0; a non-converged draw fails every criterion):\n");
            for (String id : CRITERIA) {
                out.append(f("  %-4s", id));
                for (int i = 0; i < Rdr096Step0.DRAWS; i++) out.append(f(" %+8.4f%s", drawMargins.get(id)[i], heldInDraw.get(id)[i] ? " " : "x"));
                out.append('\n');
            }
        } else {
            out.append("Draws: not scored (power group incomplete).\n");
        }
        out.append('\n');

        // ---- power control
        out.append("## Power control: eight kernel draws from rest on the 11 stimuli, scored on each figure's value samples against the printed envelope\n");
        if (havePower) {
            out.append("Draw convergence (ledger: a draw that does not converge or diverges on any calibration stimulus fails every figure):\n");
            for (int i = 0; i < Rdr096Step0.DRAWS; i++) {
                out.append(f("  draw %d: %s%s%n", i + 1, drawOutcomes.get(i).isEmpty() ? "converged on all 11" : "NOT converged:",
                             drawOutcomes.get(i)));
            }
            out.append(provisionalNote);
            out.append(f("%-4s %-15s %-26s %-13s %-4s %-4s %-9s %s%n", "fig", "draws passing", "other reading (" + other + ")", "status", "n", "e", "cause",
                         "n = draws not converged on every calibration stimulus, e = converged draws that failed on amount; non-converged draws that would pass on amount"));
            for (Figure fig : FIGURES) {
                Power p = power.get(fig.name()), po = powerOther.get(fig.name());
                int envFail = p.draws() - p.passing() - nonConvergedDraws;
                out.append(f("%-4s %d of %d          %d of %d                      %-13s %-4d %-4d %-9s %d of %d%n", fig.name(), p.passing(), p.draws(), po.passing(), po.draws(),
                             p.underpowered() ? "UNDERPOWERED" : "powered", nonConvergedDraws, envFail,
                             p.underpowered() ? Cause.of(nonConvergedDraws, envFail) : "-", wouldPass.get(fig.name()), nonConvergedDraws));
            }
            out.append("Power is read on all value samples (ledger, POWER_SAMPLES = " + Rdr096PassRule.POWER_SAMPLES + "); the other-reading column is the other reading, reported and not used. "
                       + "The last column is evidence for the cause and is not used in the label (ledger, \"Step 0 runner and scorer rules\").\n");
            out.append("Draws pinned at zero entries are narrower than the envelope, so a figure's power may be overstated (fix check a2bbd14e24fc, one critic).\n");
        } else {
            out.append("not scored: the power group is incomplete\n");
        }
        out.append('\n');

        // ---- positive control
        Rdr096PassRule.PositiveControl pc = null;
        boolean positiveOk = false;
        out.append("## Positive control: V2 T+ 1.0 on Fig 1b (the variant's output is the \"paper\")\n");
        if (havePositive) {
            Figure fig = FIGURES.get(0);
            Digitized d = dig.get("1b");
            double[][] byReading = new double[Rdr096Step0.READINGS.length][];
            double[] centreAt = null;
            boolean fig1bConverged = true;
            for (int i = 0; i < byReading.length; i++) {
                Bin bin = Rdr096Step0.READINGS[i];
                for (String s : fig.curveStim().values()) fig1bConverged &= got.get(Group.POSITIVE).get(positiveRun(bin, s, Start.REST)).converged();
                double[] at = Rdr096PassRule.modelAt(d.samples(), curves(fig, s -> got.get(Group.POSITIVE).get(positiveRun(bin, s, Start.REST)).readout()));
                byReading[i] = noNaN(d.samples(), at, "the positive control, Fig 1b, " + bin);
                if (bin == Rdr096PassRule.VERDICT_READING) centreAt = at;
            }
            Envelope variantEnv = Envelope.of(byReading);
            pc = Rdr096PassRule.positiveControl(d.samples(), centreAt, variantEnv, printedEnv.get("1b"), d.sigma());
            double shift = Rdr096PassRule.gap2Measure(d.samples(), centreAt) - Rdr096PassRule.gap2Measure(d.samples(), printedCentreAt.get("1b"));
            double width = 0;
            int nValue = 0;
            for (int i = 0; i < d.samples().size(); i++) {
                if (d.samples().get(i).status().equals("value")) {
                    width += variantEnv.width(i);
                    nValue++;
                }
            }
            out.append(f("variant four-reading envelope: mean width on the %d Fig 1b value samples %.4f%n", nValue, width / nValue));
            out.append(f("variant against its own four-reading envelope: %d of %d value samples pass (%s)%n", pc.self().passed(), pc.self().compared(), pct(pc.self())));
            out.append(f("printed model's envelope against the variant:   %d of %d value samples pass (%s); the RDR expects a miss%n", pc.printed().passed(), pc.printed().compared(), pct(pc.printed())));
            out.append(f("mean amount shift on Fig 1b value samples, T+ 1.0 minus printed, at CENTRE: %+.4f (the RDR says about 0.13)%n", shift));
            out.append("Fig 1b runs the control read all converged: ").append(fig1bConverged ? "yes" : "NO").append('\n');
            positiveOk = pc.ok() && fig1bConverged;
            out.append("Positive control: ").append(positiveOk ? "OK" : "NOT OK").append(pc.ok() ? "" : " (scorer)").append(fig1bConverged ? "" : " (a Fig 1b run did not converge)").append('\n');
            out.append("Second starts (variant from rest against from the printed model's state, readouts compared at the compared samples of the stimulus' figure, strictly above 0.01; reported, not part of ok):\n");
            int bistable = 0, bothConverged = 0, refused = 0, notConverged = 0;
            var bistableList = new ArrayList<String>();
            for (Bin bin : Rdr096Step0.READINGS) for (Stim s : Rdr096Step0.CALIBRATION) {
                Rec a = got.get(Group.POSITIVE).get(positiveRun(bin, s.name(), Start.REST)), b = got.get(Group.POSITIVE).get(positiveRun(bin, s.name(), Start.PRINTED));
                if (b.refusedStart()) {
                    refused++;
                    continue;
                }
                if (a.converged() && b.converged()) bothConverged++;
                else notConverged++;
                double diff = LaminartRun.maxDiff(a.readout(), b.readout(), comparedCells(s.name(), dig, a.readout().length));
                if (LaminartRun.bistable(a.converged(), b.converged(), diff)) {
                    bistable++;
                    bistableList.add(bin + "/" + s.name() + " " + f("%.4f", diff));
                }
            }
            out.append(f("  both starts converged %d of 44; a start not converged %d; refused %d; bistable %d %s%n", bothConverged, notConverged, refused, bistable, bistableList));
        } else {
            out.append("not scored: the positive group is incomplete\n");
        }
        out.append('\n');

        // ---- the decision
        out.append("## Decision\n");
        out.append(provisionalNote);
        out.append(decision == null ? "pending: the power group is incomplete\n" : decision.text() + "\n");
        if (decision != null && !decision.underpowered().isEmpty()) {
            for (var e : decision.causes().entrySet()) {
                out.append("  ").append(e.getKey()).append(": underpowered, cause ").append(e.getValue()).append(" (n ").append(nonConvergedDraws)
                   .append(", e ").append(decision.envelopeFailures().get(e.getKey())).append(")\n");
            }
        }
        out.append("Fewer than two figures keeping value samples is the only stop. The cause label changes the close's wording and never the stop; \"envelope too narrow\" is the close only when the envelope alone underpowers every underpowered figure.\n\n");

        // ---- the printed model's baselines, and the FIG1_PAD runs
        out.append("## Printed model baselines at CENTRE (Phase 1 compares against these)\n");
        double[] mse = new double[FIGURES.size()];
        boolean[] keeps = new boolean[FIGURES.size()];
        for (int i = 0; i < FIGURES.size(); i++) {
            Figure fig = FIGURES.get(i);
            Digitized d = dig.get(fig.name());
            double[] at = printedCentreAt.get(fig.name());
            mse[i] = Rdr096PassRule.mseOnValueSamples(d.samples(), at);
            keeps[i] = power == null || !power.get(fig.name()).underpowered();
            out.append(f("fig %-3s Gap 2 measure (mean model - paper, value samples) %+.4f   mean squared error %.6f%n", fig.name(),
                         Rdr096PassRule.gap2Measure(d.samples(), at), mse[i]));
        }
        out.append(f("Fig 1 floor measure (mean [z]+ over floor samples of Fig 1b) %.4f%n", Rdr096PassRule.floorMeasure(dig.get("1b").samples(), printedCentreAt.get("1b"))));
        out.append(f("fit objective (mean of the figures that keep value samples%s) %.6f%n", power == null ? ", all five: power not scored" : "", Rdr096PassRule.fitObjective(mse, keeps)));
        out.append("\nFIG1_PAD reading (pad 8, 42-cell lattice; compared on the 34 plotted cells through fig1Index): printed model against pad 4\n");
        for (Bin bin : Rdr096Step0.READINGS) for (Stim s : Rdr096Step0.CALIBRATION) {
            if (!s.fig1()) continue;
            Rec r4 = got.get(Group.PRINTED).get(printedRun(bin, s.name(), Rdr096Step0.DEFAULT_PAD)), r8 = got.get(Group.PRINTED).get(printedRun(bin, s.name(), Rdr096Step0.PAD8));
            double mx = 0;
            for (int cell = 1; cell <= r4.readout().length; cell++) mx = Math.max(mx, Math.abs(r8.readout()[LaminartReadout.fig1Index(cell, Rdr096Step0.PAD8)] - r4.readout()[cell - 1]));
            out.append(f("  %-12s %-20s pad 8 %s, max |pad 8 - pad 4| over the 34 cells %.4f%n", bin, s.name(), r8.outcome(), mx));
        }
        out.append('\n');

        // ---- cross-check against RDR-095's committed readouts
        if (rdr095 != null) {
            out.append("## Cross-check: the printed model from rest at the four readings against RDR-095's committed FP64 readouts (same code and stimuli, RDR-095's run rule)\n");
            out.append("Readout difference above 1e-6 is marked DIFFERS; platform rounding between hosts is far below that.\n");
            for (Bin bin : Rdr096Step0.READINGS) for (Stim s : Rdr096Step0.CALIBRATION) {
                Path ref = rdr095.resolve(bin.name()).resolve(s.name() + ".fp64.txt");
                if (s.name().endsWith("_ATT_OFF")) continue;
                if (!Files.exists(ref)) {
                    out.append(f("  %-12s %-20s no committed readout%n", bin, s.name()));
                    continue;
                }
                try {
                    double[] old = LaminartGateRuns.values(ref);
                    Rec r = got.get(Group.PRINTED).get(printedRun(bin, s.name(), Rdr096Step0.DEFAULT_PAD));
                    double mx = 0;
                    for (int i = 0; i < r.readout().length; i++) mx = Math.max(mx, Math.abs(old[i] - r.readout()[i]));
                    out.append(f("  %-12s %-20s max readout difference %.2e, t %.1f (RDR-095 %.1f)%s%n", bin, s.name(), mx, r.t(), old[r.readout().length],
                                 mx > 1e-6 ? " DIFFERS" : ""));
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }
            out.append('\n');
        }

        // ---- what the ledger takes from this report
        out.append("## What the ledger gets from this report (ledger.md, \"Tries\" and a Step 0 results section; not written by this scorer)\n");
        out.append("- Tries rows: step0/printed 44 runs, step0/printed-pad8 16 runs, step0/positive-tplus-1.0 88 runs, step0/draw-1 to draw-8 88 runs; for each, the outcome counts above and the reruns past t 10000.\n");
        out.append("- Null control: each figure's printed pass fraction (both columns) and whether it holds (all below 80%).\n");
        out.append("- Positive control: variant against itself, printed against variant, the amount shift, converged and bistable counts.\n");
        out.append("- Power control: draws passing per figure (and the other-reading count), the draws that did not converge and on which stimulus, n and e per figure, the figures underpowered and their cause label; the zero-entry caveat.\n");
        out.append("- G1 to G5 per reading and per draw (stability); which criteria are reading-sensitive. If the printed model fails a criterion in more draws than it passes it, that goes to Sam before any candidate is scored (ledger item 1).\n");
        out.append("- The decision and, on a stop, the beads to close with \"Step 0 power-control stop\" and the RDR close (\"inconclusive: envelope too narrow\" only when the envelope alone underpowers every underpowered figure; otherwise the causes named).\n");
        out.append("- Baselines above (Gap 2 measures, Fig 1 floor measure, fit objective).\n");
        return new Report(out.toString(), provisional, List.copyOf(notConvergedPrinted), nc, printedAll, inForce, power, powerOther, wouldPass,
                          decision, pc, positiveOk, stability, flagged, missing);
    }

    /**
     * The cells of a stimulus' readout that a digitized sample compares: the samples of the curve the stimulus is read
     * for in its figure, clipped-end ones left out (they are never compared). An attention-off stimulus uses its attention-on
     * stimulus' cells. This is what the RDR's "any compared sample" means for the bistability check.
     */
    static boolean[] comparedCells(String stim, Map<String, Digitized> dig, int length) {
        String base = stim.endsWith("_ATT_OFF") ? stim.substring(0, stim.length() - "_ATT_OFF".length()) : stim;
        boolean[] mask = new boolean[length];
        for (Figure fig : FIGURES) {
            for (var e : fig.curveStim().entrySet()) {
                if (!e.getValue().equals(base)) continue;
                for (var smp : dig.get(fig.name()).samples()) {
                    if (!smp.curve().equals(e.getKey()) || smp.status().equals("clipped-end")) continue;
                    mask[Double.isNaN(smp.x()) ? 0 : (int) Math.round(smp.x()) - 1] = true;
                }
                return mask;
            }
        }
        throw new IllegalArgumentException("no figure reads " + stim);
    }

    private static Run drawRun(int seed, Stim s) { return Rdr096Step0.drawRun(seed, s); }

    private static Run positiveRun(Bin bin, String stim, Start start) {
        return Rdr096Step0.positiveRun(bin, Rdr096Step0.stim(stim), start);
    }

    private static String pct(Amount a) { return a.compared() == 0 ? "-" : f("%.1f%%", 100 * a.fraction()); }

    private static Map<String, double[]> curves(Figure fig, Function<String, double[]> readoutOfStim) {
        Map<String, double[]> m = new LinkedHashMap<>();
        for (var e : fig.curveStim().entrySet()) m.put(e.getKey(), readoutOfStim.apply(e.getValue()));
        return m;
    }
}
