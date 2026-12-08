// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Measure;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Tri;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase2.P2Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Records;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Score;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Tier;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

/**
 * Scores what is on disk of RDR-097 Phase 2, steps 1 to 5 and 7 and step 6a (the attention peaks on the printed circuit, below), and writes {@code scores/<label>.txt} for each setting that has
 * records (docs/laminart/rdr-097/ledger.md, Output layout). It reads the records under {@code runs/} through
 * {@link Rdr097Scorer} and runs nothing; the rules are the scorer's and {@link Rdr097Measures}', none is set here.
 *
 * <p>Per setting: every run's stimulus, start, outcome, t and stiffness-restart count; S1, S2, R1, R2, G4(a), G5(a) and G5(b)
 * at the rest tier and at the robust tier, each with the per-start values the scorer gives (a start that did not converge counts
 * as not meeting, and a record that is not on disk leaves a verdict UNKNOWN); and the attention gain A, for diagnosis only. The
 * guard (G1 to G3) is not scored: it reads Figs 1 and 3, which are Phase 3's.
 *
 * <p>Per step, as plain observations that decide nothing: which of its settings meet S1, S2, R1 and R2 at the rest tier
 * (the input of Phase 2 step 6) and which meet S2 at the rest tier (the input of step 8; not for step 7, whose settings step 8 does not take). The settings are listed in the order
 * the RDR lists them, which is the order "the first setting in order" reads from. Step 8 does not run (no setting of steps 1 to 5
 * meets S2 at the rest tier) and step 6 runs on the printed circuit only (no setting of steps 1 to 5 and 7 meets all four), so the
 * step 6 section reads one circuit, {@code p2-printed}, at each peak.
 */
final class Rdr097Phase2Report {

    private Rdr097Phase2Report() {}

    static final Path SCORES = Rdr097Phase0Report.SCORES;

    /** The measures Phase 2 scores; the guard is Phase 3's. */
    static final List<Measure> MEASURES = List.of(Measure.S1, Measure.S2, Measure.R1, Measure.R2, Measure.G4A, Measure.G5A, Measure.G5B);

    private static String f(String fmt, Object... a) { return String.format(Locale.ROOT, fmt, a); }

    private static String num(double v) { return Double.isNaN(v) ? "-" : f("%.6f", v); }

    // ---------------------------------------------------------------- one setting

    /** The table of runs (stimulus, start, outcome, t, restarts), one row per run, "not run yet" for a record not on disk; returns how many are. */
    private static int runRows(StringBuilder sb, Records records, List<Rdr097Phase2.Run> runs) {
        sb.append(f("  %-14s %-7s %-14s %10s %9s%n", "stimulus", "start", "outcome", "t", "restarts"));
        int on = 0;
        for (var run : runs) {
            var r = records.get(run.stim().name(), run.start(), run.peak());
            if (r == null) {
                sb.append(f("  %-14s %-7s not run yet%n", run.stim().name(), run.start().id()));
                continue;
            }
            on++;
            sb.append(f("  %-14s %-7s %-14s %10.1f %9d%s%n", r.stim(), r.start().id(), r.outcome(), r.t(), r.halvings(), r.rerun() ? "  (rerun to 40000)" : ""));
        }
        return on;
    }

    /** Every measure of {@link #MEASURES} at both tiers, with the per-start value of each of its criteria. */
    private static void measureRows(StringBuilder sb, Score score) {
        sb.append(f("%-5s %-7s %-7s%n", "", "rest", "robust"));
        for (Measure m : MEASURES) {
            var ms = score.measures().get(m);
            sb.append(f("%-5s %-7s %-7s%n", m, ms.rest(), ms.robust()));
            for (var p : ms.parts()) {
                sb.append("  ").append(p.criterion().id()).append(": ");
                for (Start st : Start.values()) {
                    var v = p.starts().get(st);
                    boolean counts = st == Start.REST;
                    for (int k : p.counting()) if (k == st.index()) counts = true;
                    sb.append(st.id()).append(counts ? " " : "* ").append(num(v.value())).append(' ').append(v.met());
                    if (Double.isNaN(v.value()) && v.met() == Tri.NO) sb.append(" (did not converge)");
                    sb.append("; ");
                }
                sb.append("rest tier ").append(p.rest()).append(", robust tier ").append(p.robust()).append('\n');
            }
        }
    }

    /** One setting's section, from {@code records} (stimulus, start, peak -> record or null). */
    static String setting(Records records, P2Setting s) {
        var sb = new StringBuilder();
        sb.append(f("RDR-097 Phase 2 step %d: %s%n", s.step(), s.text()));
        sb.append("setting ").append(s.label()).append(": ").append(s.setting().fingerprint()).append('\n');
        var score = Rdr097Scorer.score(records, s.label(), Rdr097Phase2.PEAK);
        sb.append(f("Runs (Figs 4 and 5, attention on at peak %s and attention off at peak 0, from rest and probe starts 1 to 3; 16 declared):%n", Rdr097Phase2.PEAK));
        int on = runRows(sb, records, Rdr097Phase2.runs());
        sb.append(f("%d of 16 runs on disk.%n%n", on));
        sb.append("Measures, attention on (peak ").append(Rdr097Phase2.PEAK).append("); an * marks a start that does not count toward the robust tier (RDR-097, Start rule); "
                                                                          + "a start that did not converge counts as not meeting; guard (G1 to G3): Phase 3\n");
        measureRows(sb, score);
        sb.append("A (G4(a) attention on minus attention off, both from rest; diagnosis only) ").append(num(score.attentionGain())).append('\n');
        return sb.toString();
    }

    static String setting(Path root, P2Setting s) { return setting(Records.disk(root, s.label()), s); }

    // ---------------------------------------------------------------- one step

    /** The tiers a setting meets S1, S2, R1 and R2 at, together: the rest-tier verdict of the four. */
    static Tri meetsAllFourAtRest(Score s) {
        Tri t = Tri.YES;
        for (Measure m : List.of(Measure.S1, Measure.S2, Measure.R1, Measure.R2)) t = t.and(s.tier(m, Tier.REST));
        return t;
    }

    static Tri meetsS2AtRest(Score s) { return s.tier(Measure.S2, Tier.REST); }

    private static String names(List<String> l) { return l.isEmpty() ? "none" : String.join(", ", l); }

    /**
     * The step's observations from the scores of its settings (in order): which meet S1, S2, R1 and R2 at the rest tier, which meet
     * S2 at the rest tier, and which are not decided yet. Plain statements; nothing is selected here.
     */
    static String observations(int step, List<P2Setting> settings, Function<P2Setting, Score> scores) {
        var all = new ArrayList<String>();
        var allUnknown = new ArrayList<String>();
        var s2 = new ArrayList<String>();
        var s2Unknown = new ArrayList<String>();
        for (P2Setting s : settings) {
            var score = scores.apply(s);
            switch (meetsAllFourAtRest(score)) {
                case YES -> all.add(s.label());
                case UNKNOWN -> allUnknown.add(s.label());
                case NO -> {}
            }
            switch (meetsS2AtRest(score)) {
                case YES -> s2.add(s.label());
                case UNKNOWN -> s2Unknown.add(s.label());
                case NO -> {}
            }
        }
        var sb = new StringBuilder(f("Step %d, rest tier, attention on at peak %s (observations; they decide nothing):%n", step, Rdr097Phase2.PEAK));
        sb.append("  meet S1, S2, R1 and R2 (input of step 6): ").append(names(all)).append('\n');
        if (!allUnknown.isEmpty()) sb.append("    not yet decided (records missing): ").append(String.join(", ", allUnknown)).append('\n');
        // step 8 takes its V2 setting from steps 1 to 5 only (RDR-097, Phase 2 step 8), so step 7 has no such line
        if (step != 7) {
            sb.append("  meet S2 (input of step 8): ").append(names(s2)).append('\n');
            if (!s2Unknown.isEmpty()) sb.append("    not yet decided (records missing): ").append(String.join(", ", s2Unknown)).append('\n');
        }
        return sb.toString();
    }

    private static Score score(Path root, P2Setting s) { return Rdr097Scorer.score(root, s.label(), Rdr097Phase2.PEAK); }

    /** A step's report: each of its settings, then the step's observations. */
    static String step(Path root, int step) {
        var settings = Rdr097Phase2.settings(step);
        var sb = new StringBuilder();
        for (P2Setting s : settings) sb.append(setting(root, s)).append('\n');
        return sb.append(observations(step, settings, s -> score(root, s))).toString();
    }

    static String step1(Path root) { return step(root, 1); }

    static String step2(Path root) { return step(root, 2); }

    static String step3(Path root) { return step(root, 3); }

    static String step4(Path root) { return step(root, 4); }

    static String step5(Path root) { return step(root, 5); }

    static String step7(Path root) { return step(root, 7); }


    // ---------------------------------------------------------------- step 6a: attention peaks on the printed circuit

    private static String z(Rdr097Phase2.ZMax m) { return f("max z %.6f at plane %d row %d col %d", m.z(), m.plane(), m.row(), m.col()); }

    /**
     * One peak of step 6: its modulation check (the blank run's outcome, t and restarts, the largest layer 2/3 z of V1 and of V2
     * with its cell, read from the saved end state), and, for a peak that passed, its eight runs and every measure at both tiers.
     * A peak that failed is reported and not scored; a peak with no blank run on disk is "not run yet". The attention gain A is not
     * defined here: step 6 has no attention-off run.
     */
    static String step6Peak(Path root, double peak) {
        var label = Rdr097Phase2.PRINTED_LABEL;
        var sb = new StringBuilder(f("RDR-097 Phase 2 step 6: attention peak %s on the printed circuit%n", peak));
        sb.append("setting ").append(label).append(": ").append(Rdr097Phase2.printedSetting().setting().fingerprint()).append('\n');
        sb.append(f("Modulation check (blank stimulus, attention on at peak %s, from rest; the run must converge and layer 2/3 z in V1 and in V2 must be at or below %s at every row, column and orientation plane):%n",
                    peak, Rdr097Measures.MODULATION_BAR));
        var m = Rdr097Phase2.modulation(root, peak);
        if (m == null) {
            sb.append("modulation check: not run yet\n");
            return sb.append(f("%nRuns (attention on at peak %s; 8 declared): none, the modulation check is not run yet%n", peak)).toString();
        }
        var rec = Rdr097Record.find(root, label, Rdr097Runner.BLANK.name(), peak, Start.REST);
        sb.append(f("  blank run: %s t %.1f restarts %d%s%n", rec.outcome(), rec.t(), rec.halvings(), rec.rerun() ? " (rerun to 40000)" : ""));
        sb.append("  V1 ").append(z(m.v1())).append('\n').append("  V2 ").append(z(m.v2())).append('\n');
        if (!m.passes()) {
            sb.append("modulation check: FAIL");
            sb.append(m.outcome() == LaminartRun.Outcome.CONVERGED ? "" : " (the run did not converge)").append('\n');
            return sb.append("This peak is not run on the printed circuit and supports no outcome there (RDR-097, Technical Design).\n").toString();
        }
        sb.append("modulation check: PASS\n\n");
        var records = Records.disk(root, label);
        sb.append(f("Runs (Figs 4 and 5, attention on at peak %s, from rest and probe starts 1 to 3; no attention-off run; 8 declared):%n", peak));
        int on = runRows(sb, records, Rdr097Phase2.step6Runs(peak));
        sb.append(f("%d of 8 runs on disk.%n%n", on));
        sb.append("Measures, attention on (peak ").append(peak).append("); an * marks a start that does not count toward the robust tier (RDR-097, Start rule); "
                                                                      + "a start that did not converge counts as not meeting; guard (G1 to G3): Phase 3\n");
        measureRows(sb, Rdr097Scorer.score(records, label, peak));
        return sb.append("A is not defined here: there is no attention-off run at this peak.\n").toString();
    }

    /**
     * Step 6's observations, as plain statements that decide nothing: which peaks meet S1, S2, R1 and R2 at the rest tier (the
     * Phase 3 admission input, together with the modulation check each of them passed), which failed the check, which are not
     * decided yet, and S1 at each peak (P6: whether a larger peak removes V1's tail).
     */
    static String step6Observations(Path root) {
        var label = Rdr097Phase2.PRINTED_LABEL;
        var records = Records.disk(root, label);
        var meet = new ArrayList<String>();
        var failed = new ArrayList<String>();
        var notChecked = new ArrayList<String>();
        var missing = new ArrayList<String>();
        var s1 = new ArrayList<String>();
        for (double peak : Rdr097Phase2.STEP6_PEAKS) {
            var m = Rdr097Phase2.modulation(root, peak);
            String p = Double.toString(peak);
            if (m == null) {
                notChecked.add(p);
                s1.add(p + " not run yet");
                continue;
            }
            if (!m.passes()) {
                failed.add(p);
                s1.add(p + " not run (failed the modulation check)");
                continue;
            }
            var score = Rdr097Scorer.score(records, label, peak);
            switch (meetsAllFourAtRest(score)) {
                case YES -> meet.add(p);
                case UNKNOWN -> missing.add(p);
                case NO -> {}
            }
            var parts = score.measures().get(Measure.S1).parts();
            s1.add(p + " " + num(parts.get(0).starts().get(Start.REST).value()) + " / " + num(parts.get(1).starts().get(Start.REST).value()));
        }
        var sb = new StringBuilder(f("Step 6, printed circuit, rest tier, attention on (Phase 3 admission input; observations, they decide nothing):%n"));
        sb.append("  meet S1, S2, R1 and R2 at the rest tier: ").append(names(meet)).append('\n');
        if (!failed.isEmpty()) sb.append("  failed the modulation check (not run, support no outcome): ").append(String.join(", ", failed)).append('\n');
        if (!notChecked.isEmpty()) sb.append("  not yet decided (modulation check not run): ").append(String.join(", ", notChecked)).append('\n');
        if (!missing.isEmpty()) sb.append("  not yet decided (records missing): ").append(String.join(", ", missing)).append('\n');
        sb.append("  S1 at each peak, Fig 4 / Fig 5, rest: ").append(String.join("; ", s1)).append('\n');
        return sb.toString();
    }

    /** Step 6's report: each peak's section, then the observations. */
    static String step6(Path root) {
        var sb = new StringBuilder();
        for (double peak : Rdr097Phase2.STEP6_PEAKS) sb.append(step6Peak(root, peak)).append('\n');
        return sb.append(step6Observations(root)).toString();
    }

    // ---------------------------------------------------------------- the files

    /**
     * The score text by label of every setting that has at least one record under {@code root}: its section, then its step's
     * observations (so each file carries the step-level facts). A setting with no record is skipped, not written as "not run yet".
     * Step 6's {@code p2-printed} holds every peak in one file, when any of its records is on disk.
     */
    static Map<String, String> all(Path root) {
        var m = new LinkedHashMap<String, String>();
        for (int step : Rdr097Phase2.STEPS) {
            var settings = Rdr097Phase2.settings(step);
            String obs = null;
            for (P2Setting s : settings) {
                if (Rdr097Phase2.onDisk(root, s) == 0) continue;
                if (obs == null) obs = observations(step, settings, x -> score(root, x));
                m.put(s.label(), setting(root, s) + "\n" + obs);
            }
        }
        if (Rdr097Phase2.step6OnDisk(root) > 0) m.put(Rdr097Phase2.PRINTED_LABEL, step6(root));
        return m;
    }

    /** Writes {@code <scores>/<label>.txt} for each setting with records under {@code root}; returns the files. */
    static List<Path> write(Path root, Path scores) {
        var out = new ArrayList<Path>();
        try {
            Files.createDirectories(scores);
            for (var e : all(root).entrySet()) {
                Path file = scores.resolve(e.getKey() + ".txt");
                Files.writeString(file, e.getValue());
                out.add(file);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out;
    }
}
