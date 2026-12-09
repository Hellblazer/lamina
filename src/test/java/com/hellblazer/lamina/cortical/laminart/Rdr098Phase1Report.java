// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Measure;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Tri;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Records;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Check;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Job;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.P1Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr098Spread.Tails;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

/**
 * The score report of RDR-098 Phase 1, one file per setting with records: {@code scores/<label>.txt} under
 * {@code docs/laminart/rdr-098/phase1/}, laid out as RDR-097's score files are ({@link Rdr097Phase2Report}). It reads the
 * run records, end states and check records under {@code runs/} through {@link Rdr098Scorer} and runs no circuit; every
 * rule is the scorer's.
 *
 * <p>Per setting: the runs (outcome, t, stiffness restarts, the stability check's reading); the measures S1, S2, R1, R2,
 * G4(a), G5(a) and G5(b) at both tiers with the value and verdict of every criterion at every start, once for each layer of
 * {@link Rdr098Scorer.Score}: {@code rdr097} (RDR-097's reading, S1 and S2 as means), {@code spread} (S1 and S2 as the
 * largest layer 2/3 z at cells 47 to 51), {@code stable} (end states must be stable) and {@code confirmed} (the 10000-unit
 * rule; at Phase 1 none is applied, so it is the stable layer). Where the S1 and S2 peaks sit; Stage A's check readings, the
 * Stage B gate, admission and the Q4 candidate; and N, V1 layer 2/3 z at cells 44 to 46, on the FIG4 and FIG5 rest end
 * states. The guard (G1 to G3) is not scored: it reads Figs 1 and 3, which are not run here.
 */
final class Rdr098Phase1Report {

    private Rdr098Phase1Report() {}

    static final Path SCORES = Path.of("docs", "laminart", "rdr-098", "phase1", "scores");

    /** The measures Phase 1 scores. */
    static final List<Measure> MEASURES = List.of(Measure.S1, Measure.S2, Measure.R1, Measure.R2, Measure.G4A, Measure.G5A, Measure.G5B);

    /** What a report reads: the records, the end states' peaks, the verdicts, the check records and N, each null where none is on disk. */
    record Inputs(Records records, Tails tails, Rdr098Scorer.Verdicts verdicts, Function<Job, Check> checks, Function<String, LaminartReadout.N> n) {}

    /** The inputs from {@code root}: records, saved end states and check records of the setting. */
    static Inputs disk(P1Setting s, Path root) {
        var tails = Rdr098Spread.rdr097(s.setting(), root);
        Function<Job, Check> checks = job -> {
            Path f = Rdr098Phase1.checkFile(root, s.label(), job);
            return Files.exists(f) ? Rdr098Phase1.readCheck(f) : null;
        };
        Function<String, LaminartReadout.N> n = stim -> {
            if (!Files.exists(Rdr097Record.state(root, s.label(), stim, Rdr098Phase1.PEAK, Start.REST))) return null;
            return Rdr098Saved.readN(Rdr098Spread.loadRdr097(s.setting(), stim, Rdr098Phase1.PEAK, Start.REST, root));
        };
        return new Inputs(Records.disk(root, s.label()), tails, Rdr098Phase1.verdicts(root, s.label()), checks, n);
    }

    private static String f(String fmt, Object... a) { return String.format(Locale.ROOT, fmt, a); }

    private static String num(double v) { return Double.isNaN(v) ? "-" : f("%.6f", v); }

    // ---------------------------------------------------------------- the runs

    private static final List<Rdr097Phase2.Run> RUNS = Rdr097Phase2.runs(Rdr098Phase1.PEAK);

    /** The sixteen runs of a setting, one row each, "not run yet" for a record not on disk; returns how many are on disk. */
    private static int runRows(StringBuilder sb, Inputs in) {
        sb.append(f("  %-14s %-7s %-14s %10s %9s  %s%n", "stimulus", "start", "outcome", "t", "restarts", "stability check (3000 units)"));
        int on = 0;
        for (var run : RUNS) {
            var r = in.records().get(run.stim().name(), run.start(), run.peak());
            if (r == null) {
                sb.append(f("  %-14s %-7s not run yet%n", run.stim().name(), run.start().id()));
                continue;
            }
            on++;
            var c = in.checks().apply(new Job(run.stim(), run.start()));
            sb.append(f("  %-14s %-7s %-14s %10.1f %9d  %s%s%n", r.stim(), r.start().id(), r.outcome(), r.t(), r.halvings(),
                        c == null ? "no check on disk" : c.reading().toString(), r.rerun() ? "  (rerun to 40000)" : ""));
        }
        return on;
    }

    // ---------------------------------------------------------------- the measures of one layer

    /** Every measure of {@link #MEASURES} at both tiers with each criterion's per-start value; an * marks a start that does not count toward the robust tier. */
    private static void measureRows(StringBuilder sb, Rdr097Scorer.Score score) { measureRows(sb, score, MEASURES); }

    /** {@link #measureRows(StringBuilder, Rdr097Scorer.Score)} for the measures given (Phase 2 adds the guard G1 to G3). */
    static void measureRows(StringBuilder sb, Rdr097Scorer.Score score, List<Measure> measures) {
        sb.append(f("%-5s %-7s %-7s%n", "", "rest", "robust"));
        for (Measure m : measures) {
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
        sb.append("modulation condition on G4(a), G5(a), G5(b): ").append(score.modulation()).append('\n');
    }

    private static void layer(StringBuilder sb, String name, String what, Rdr097Scorer.Score score) { layer(sb, name, what, score, MEASURES); }

    static void layer(StringBuilder sb, String name, String what, Rdr097Scorer.Score score, List<Measure> measures) {
        sb.append("Layer ").append(name).append(": ").append(what).append('\n');
        measureRows(sb, score, measures);
        sb.append('\n');
    }

    // ---------------------------------------------------------------- where the S1 and S2 peaks sit

    private static String where(Rdr098Spread.Peak p) { return f("%s at row %d, %s plane, cell %d", num(p.z()), p.row(), p.planeName(), p.cell()); }

    static void peaks(StringBuilder sb, Inputs in) {
        sb.append("S1 and S2 peaks: the largest layer 2/3 z at cells 47 to 51 over every row and both planes of each converged end state (met at or below ")
          .append(Rdr098Spread.BAR).append(")\n");
        for (String stim : List.of("FIG4", "FIG5")) {
            for (Start st : Start.values()) {
                var r = in.records().get(stim, st, Rdr098Phase1.PEAK);
                String head = f("  %-5s %-7s", stim, st.id());
                if (r == null) {
                    sb.append(head).append(" not run yet\n");
                } else if (!r.converged()) {
                    sb.append(head).append(" ").append(r.outcome()).append(": no end state at the stop rate, not met\n");
                } else {
                    var t = in.tails().get(stim, st, Rdr098Phase1.PEAK);
                    if (t == null) sb.append(head).append(" no end state on disk\n");
                    else sb.append(head).append(" V1 ").append(where(t.v1())).append("; V2 ").append(where(t.v2())).append('\n');
                }
            }
        }
        sb.append('\n');
    }

    // ---------------------------------------------------------------- Stage A, the gate

    private static String checkDetail(Job job, Check c) {
        if (c == null) return Rdr098Phase1.checkLine(job, null);
        var sb = new StringBuilder(Rdr098Phase1.checkLine(job, c));
        if (!Double.isNaN(c.d1Start())) {
            sb.append(f("; d1 %.3e to %.3e, d2 %.3e to %.3e, r %.3e to %.3e, dropped %.4f / %.4f", c.d1Start(), c.d1End(), c.d2Start(), c.d2End(),
                        c.rStart(), c.rEnd(), c.dropped1(), c.dropped2()));
        }
        return sb.toString();
    }

    private static void gate(StringBuilder sb, Rdr098Scorer.Score score, Inputs in) {
        sb.append("Stage A check readings:\n");
        for (var job : Rdr098Phase1.stageA()) sb.append("  ").append(checkDetail(job, in.checks().apply(job))).append('\n');
        sb.append("Stage B gate (S1, S2, R1 and R2 met at the rest tier on both figures, both Stage A end states stable): ").append(Rdr098Scorer.stageB(score)).append('\n');
        sb.append("admitted (3000 units): ").append(Rdr098Scorer.admitted(score)).append('\n');
        sb.append("Q4 candidate (S1 and S2 met at the rest tier, not admitted): ").append(Rdr098Scorer.q4Candidate(score)).append('\n');
        sb.append("routed to: ").append(Rdr098Phase1.next(score)).append('\n');
        sb.append('\n');
    }

    // ---------------------------------------------------------------- N

    static void n(StringBuilder sb, Inputs in) {
        sb.append("N: V1 layer 2/3 z at readout cells 44 to 46, signed, mean of grid rows 5 and 6, on the rest end state at peak ").append(Rdr098Phase1.PEAK).append('\n');
        for (String stim : List.of("FIG4", "FIG5")) {
            var r = in.records().get(stim, Start.REST, Rdr098Phase1.PEAK);
            if (r == null) {
                sb.append("  ").append(stim).append(" rest: not run yet\n");
                continue;
            }
            var n = in.n().apply(stim);
            if (n == null) {
                sb.append("  ").append(stim).append(" rest: no end state on disk\n");
                continue;
            }
            sb.append("  ").append(stim).append(" rest (").append(r.outcome()).append(" at t ").append(f("%.1f", r.t())).append(")\n");
            sb.append("    cell  horizontal-plane z   vertical-plane z\n");
            for (int i = 0; i < LaminartReadout.N_CELLS; i++) {
                sb.append(f("    %4d  %-19s %s%n", LaminartReadout.N_CELL0 + i, n.horizontal()[i], n.vertical()[i]));
            }
        }
    }

    // ---------------------------------------------------------------- one setting

    /** One setting's report from {@code in}. */
    static String setting(P1Setting s, Inputs in) {
        var score = Rdr098Scorer.score(in.records(), in.tails(), in.verdicts(), s.label(), Rdr098Phase1.PEAK);
        var sb = new StringBuilder();
        sb.append(f("RDR-098 Phase 1 step %d: %s%n", s.step(), s.text()));
        sb.append("setting ").append(s.label()).append(": ").append(s.setting().fingerprint()).append('\n');
        sb.append("support class: ").append(s.support()).append('\n');
        sb.append(f("Runs (Figs 4 and 5, attention on at peak %s and attention off at peak 0, from rest and probe starts 1 to 3; 16 declared):%n", Rdr098Phase1.PEAK));
        int on = runRows(sb, in);
        sb.append(f("%d of 16 runs on disk.%n%n", on));
        sb.append("Measures, attention on (peak ").append(Rdr098Phase1.PEAK).append("); an * marks a start that does not count toward the robust tier (RDR-097, Start rule); ")
          .append("a start that did not converge counts as not meeting; guard (G1 to G3): not run here\n\n");
        layer(sb, "rdr097", "RDR-097's reading as it is: S1 and S2 are the mean of the rectified two-row readout over cells 47 to 51, met below "
                            + Rdr097Measures.SPREAD_BAR, score.rdr097());
        layer(sb, "spread", "S1 and S2 read as the peak z (largest layer 2/3 z at cells 47 to 51 over every row and both planes), met at or below "
                            + Rdr098Spread.BAR + "; the value shown for S1 and S2 is that z, every other measure as in rdr097", score.spread());
        layer(sb, "stable", "a start counts as met only when spread reads it met and every end state it reads has verdict stable (3000 units); "
                            + "G4(a), G5(a) and G5(b) also need the blank run's modulation check", score.stable());
        if (score.longChecked()) {
            layer(sb, "confirmed", "the stable layer with the 10000-unit rule on the rest end states of FIG4 (" + score.fig4Long() + ") and FIG5 (" + score.fig5Long() + ")", score.confirmed());
        } else {
            sb.append("Layer confirmed: not applied at Phase 1 (no 10000-unit lookup); it is the stable layer.\n\n");
        }
        if (score.stable().modulation() == Tri.UNKNOWN) {
            sb.append("Note: the modulation check reads the blank stimulus from rest at the peak, which Phase 1 does not run, so a tier of G4(a), G5(a) or G5(b) whose starts all meet reads UNKNOWN, not YES, in every layer; "
                      + "their per-start values above are the reading.\n\n");
        }
        peaks(sb, in);
        gate(sb, score, in);
        n(sb, in);
        return sb.toString();
    }

    static String setting(P1Setting s, Path root) { return setting(s, disk(s, root)); }

    // ---------------------------------------------------------------- the files

    /** How many of a setting's run records are on disk under {@code root}. */
    static int onDisk(Path root, P1Setting s) {
        int n = 0;
        for (var run : RUNS) if (Files.exists(Rdr097Record.record(root, s.label(), run.stim().name(), run.peak(), run.start()))) n++;
        return n;
    }

    /** The report text by label of every setting of {@link Rdr098Phase1#all()} with at least one run record under {@code root}. */
    static Map<String, String> all(Path root) {
        var m = new LinkedHashMap<String, String>();
        for (P1Setting s : Rdr098Phase1.all()) {
            if (onDisk(root, s) > 0) m.put(s.label(), setting(s, root));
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
                Files.writeString(file, e.getValue(), StandardCharsets.UTF_8);
                out.add(file);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out;
    }
}
