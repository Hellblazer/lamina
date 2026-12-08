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
 * Scores what is on disk of RDR-097 Phase 2, steps 1 to 5 and 7, and writes {@code scores/<label>.txt} for each setting that has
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
 * the RDR lists them, which is the order "the first setting in order" reads from.
 */
final class Rdr097Phase2Report {

    private Rdr097Phase2Report() {}

    static final Path SCORES = Rdr097Phase0Report.SCORES;

    /** The measures Phase 2 scores; the guard is Phase 3's. */
    static final List<Measure> MEASURES = List.of(Measure.S1, Measure.S2, Measure.R1, Measure.R2, Measure.G4A, Measure.G5A, Measure.G5B);

    private static String f(String fmt, Object... a) { return String.format(Locale.ROOT, fmt, a); }

    private static String num(double v) { return Double.isNaN(v) ? "-" : f("%.6f", v); }

    // ---------------------------------------------------------------- one setting

    /** One setting's section, from {@code records} (stimulus, start, peak -> record or null). */
    static String setting(Records records, P2Setting s) {
        var sb = new StringBuilder();
        sb.append(f("RDR-097 Phase 2 step %d: %s%n", s.step(), s.text()));
        sb.append("setting ").append(s.label()).append(": ").append(s.setting().fingerprint()).append('\n');
        var score = Rdr097Scorer.score(records, s.label(), Rdr097Phase2.PEAK);
        sb.append(f("Runs (Figs 4 and 5, attention on at peak %s and attention off at peak 0, from rest and probe starts 1 to 3; 16 declared):%n", Rdr097Phase2.PEAK));
        sb.append(f("  %-14s %-7s %-14s %10s %9s%n", "stimulus", "start", "outcome", "t", "restarts"));
        int on = 0;
        for (var run : Rdr097Phase2.runs()) {
            var r = records.get(run.stim().name(), run.start(), run.peak());
            if (r == null) {
                sb.append(f("  %-14s %-7s not run yet%n", run.stim().name(), run.start().id()));
                continue;
            }
            on++;
            sb.append(f("  %-14s %-7s %-14s %10.1f %9d%s%n", r.stim(), r.start().id(), r.outcome(), r.t(), r.halvings(), r.rerun() ? "  (rerun to 40000)" : ""));
        }
        sb.append(f("%d of 16 runs on disk.%n%n", on));
        sb.append("Measures, attention on (peak ").append(Rdr097Phase2.PEAK).append("); an * marks a start that does not count toward the robust tier (RDR-097, Start rule); "
                                                                          + "a start that did not converge counts as not meeting; guard (G1 to G3): Phase 3\n");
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

    // ---------------------------------------------------------------- the files

    /**
     * The score text by label of every setting that has at least one record under {@code root}: its section, then its step's
     * observations (so each file carries the step-level facts). A setting with no record is skipped, not written as "not run yet".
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
