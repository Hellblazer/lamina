// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Measure;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Tri;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Records;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Tier;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.Verdicts;
import com.hellblazer.lamina.cortical.laminart.Rdr098Spread.Tail;
import com.hellblazer.lamina.cortical.laminart.Rdr098Spread.Tails;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Verdict;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * RDR-098 Phase 0 step 5 (ART-3kvd.1.14): the saved end states of the printed model and of RDR-097's five V2 settings (V2 T+
 * 0.8, 0.9, 1.0 and H_V2 0.7, 0.8), Figs 4 and 5 with attention on, from rest and probe starts 1 to 3, read under the new S1 and S2
 * bar ({@link Rdr098Spread}) beside RDR-097's mean. No run is made: it reads {@code *.fp64-state.gz} and the records beside them.
 *
 * <p>The printed model's rest states are RDR-096 Step 0's ({@code docs/laminart/rdr-096/step0/printed/CENTRE}), its starts are
 * RDR-097's step 0 re-run ({@code docs/laminart/rdr-097/runs/p0-step0-printed}); the V2 settings are all RDR-097's
 * ({@code docs/laminart/rdr-097/runs/p2-*}). Whether a run converged is the record's. Each row's S1 and S2 are
 * {@link Rdr098Scorer#spreadStart}, the scorer's own reading, so this table and the scorer cannot differ.
 */
final class Rdr098Rescore {

    private Rdr098Rescore() {}

    static final double PEAK = Rdr097Phase2.PEAK;

    static final List<String> FIGS = List.of("FIG4", "FIG5");

    /** One setting: its label, records and end states. */
    record Source(String label, Records records, Tails tails) {}

    /** The printed model, then the five V2 settings. */
    static List<Source> sources() {
        var out = new ArrayList<Source>();
        out.add(new Source("printed", Rdr097Baseline.combined(Rdr097Baseline.imported(), Rdr097Runner.ROOT, Rdr097Phase0.STEP0), Rdr098Spread.printed()));
        for (String label : Rdr098Saved.V2_SETTINGS) {
            var p2 = Rdr097Phase2.all().stream().filter(x -> x.label().equals(label)).findFirst()
                                 .orElseThrow(() -> new IllegalStateException("Rdr097Phase2 has no setting " + label));
            out.add(new Source(label, Records.disk(Rdr097Runner.ROOT, label), Rdr098Spread.rdr097(p2.setting(), Rdr097Runner.ROOT)));
        }
        return List.copyOf(out);
    }

    /** One end state's reading. {@code record} is null when the run is not on disk. */
    record Row(String setting, String stim, Start start, Rdr097Record record, Tail tail, double mean1, double mean2, Tri s1, Tri s2) {
        String caseId() { return setting + "-" + stim + "-" + start.id(); }

        boolean converged() { return record != null && record.converged(); }
    }

    static List<Row> rows(Source src) {
        var out = new ArrayList<Row>();
        for (String stim : FIGS) {
            var s1 = Rdr097Measures.criterion(Measure.S1, stim);
            var s2 = Rdr097Measures.criterion(Measure.S2, stim);
            for (Start start : Start.values()) {
                var rec = src.records().get(stim, start, PEAK);
                var a = Rdr098Scorer.spreadStart(src.records(), src.tails(), s1, start, PEAK);
                var b = Rdr098Scorer.spreadStart(src.records(), src.tails(), s2, start, PEAK);
                boolean read = rec != null && rec.converged() && a.met() != Tri.UNKNOWN;
                Tail tail = read ? src.tails().get(stim, start, PEAK) : null;
                double m1 = read ? Rdr097Measures.spread(rec.cells().v1()) : Double.NaN;
                double m2 = read ? Rdr097Measures.spread(rec.cells().v2()) : Double.NaN;
                out.add(new Row(src.label(), stim, start, rec, tail, m1, m2, a.met(), b.met()));
            }
        }
        return List.copyOf(out);
    }

    // ---------------------------------------------------------------- text

    static final String HEADER = String.join("\t", "case", "setting", "stimulus", "start", "converged", "run outcome",
                                             "V1 max z", "V1 row", "V1 plane", "V1 cell", "V2 max z", "V2 row", "V2 plane", "V2 cell",
                                             "RDR-097 mean S1", "RDR-097 mean S2", "S1 met", "S2 met");

    private static String num(double v) { return Double.isNaN(v) ? "-" : String.format(Locale.ROOT, "%.6f", v); }

    private static String met(Tri t) { return t == Tri.YES ? "yes" : t == Tri.NO ? "no" : "undecided"; }

    /** One tsv line. Row is the grid row, 0-indexed (the line is rows 5 and 6); plane is vertical (0) or horizontal (1); cell is the readout cell, 1-indexed. */
    static String line(Row r) {
        var sb = new StringBuilder();
        sb.append(r.caseId()).append('\t').append(r.setting()).append('\t').append(r.stim()).append('\t').append(r.start().id()).append('\t');
        sb.append(r.record() == null ? "no record" : r.converged() ? "yes" : "no").append('\t').append(r.record() == null ? "-" : r.record().outcome());
        for (var p : r.tail() == null ? new Rdr098Spread.Peak[] {null, null} : new Rdr098Spread.Peak[] {r.tail().v1(), r.tail().v2()}) {
            if (p == null) sb.append("\t-\t-\t-\t-");
            else sb.append('\t').append(num(p.z())).append('\t').append(p.row()).append('\t').append(p.planeName()).append('\t').append(p.cell());
        }
        sb.append('\t').append(num(r.mean1())).append('\t').append(num(r.mean2())).append('\t').append(met(r.s1())).append('\t').append(met(r.s2()));
        return sb.toString();
    }

    static String table(List<Row> rows) {
        var sb = new StringBuilder(HEADER).append('\n');
        for (var r : rows) sb.append(line(r)).append('\n');
        return sb.toString();
    }

    // ---------------------------------------------------------------- the step 2 verdicts

    /** The step 2 verdicts of the rest end states, by case id ({@code <setting>-<stim>}), from {@code recheck.tsv}; empty if the file is not there. */
    static Map<String, Verdict> recheckVerdicts(Path recheckTsv) {
        var out = new HashMap<String, Verdict>();
        if (!Files.exists(recheckTsv)) return out;
        try {
            for (String l : Files.readAllLines(recheckTsv)) {
                var f = l.split("\t", -1);
                if (f.length <= Rdr098Phase0Report.VERDICT_COLUMN || f[0].equals("case")) continue;
                try {
                    out.put(f[Rdr098Phase0Report.ID_COLUMN], Verdict.valueOf(f[Rdr098Phase0Report.VERDICT_COLUMN]));
                } catch (IllegalArgumentException e) {
                    // not a verdict line
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out;
    }

    /** Step 2 verdicts for the rest end states of one setting; a missing one is null (the scorer counts it as not stable). */
    static Verdicts verdictsOf(String label, Map<String, Verdict> recheck) {
        return (stim, start, peak) -> start == Start.REST ? recheck.get(label + "-" + stim) : null;
    }

    // ---------------------------------------------------------------- the summary

    /** The setting's reading at the rest tier (and the robust tier) on both figures: the scorer's, with step 2's verdicts on the rest end states. */
    record Summary(String setting, Rdr098Scorer.Score score, List<Row> rows, Verdict fig4, Verdict fig5) {
        Tri met(Measure m, Tier t) { return score.spread().tier(m, t); }

        Tri stableMet(Measure m, Tier t) { return score.stable().tier(m, t); }
    }

    static Summary summarize(Source src, List<Row> rows, Map<String, Verdict> recheck) {
        var score = Rdr098Scorer.score(src.records(), src.tails(), verdictsOf(src.label(), recheck), src.label(), PEAK);
        return new Summary(src.label(), score, rows, recheck.get(src.label() + "-FIG4"), recheck.get(src.label() + "-FIG5"));
    }

    private static String peaks(List<Row> rows, Start start, boolean v1) {
        var sb = new StringBuilder();
        for (String stim : FIGS) {
            for (var r : rows) {
                if (!r.stim().equals(stim) || r.start() != start) continue;
                if (sb.length() > 0) sb.append(", ");
                sb.append(stim).append(' ').append(r.tail() == null ? (r.record() == null ? "no record" : r.converged() ? "no state" : "not converged")
                                                                     : num((v1 ? r.tail().v1() : r.tail().v2()).z()));
            }
        }
        return sb.toString();
    }

    static String summaryText(List<Summary> all) {
        var sb = new StringBuilder();
        sb.append("RDR-098 Phase 0 step 5 (ART-3kvd.1.14): S1 and S2 under the new bar, from saved end states, no runs.\n");
        sb.append("Bar: the largest layer 2/3 z at readout cells 47 to 51, over every grid row and both orientation planes of a converged end state, at or\n");
        sb.append("below 0.2 (LaminartEquations.THETA_F). V1 for S1, V2 for S2. A run that did not converge does not meet. RDR-097's mean is in rescore.tsv beside it.\n");
        sb.append("Rest tier: the rest end state on both Fig 4 and Fig 5, attention on at 0.02. Robust tier: also two of Fig 4's starts 1 to 3 and Fig 5's start 1.\n");
        sb.append("Step 2 verdicts (docs/laminart/rdr-098/phase0/recheck/recheck.tsv) are on the rest end states: 'S1 stable' and 'S2 stable' are met only with both rest end states stable.\n\n");
        sb.append(String.format(Locale.ROOT, "%-14s %-8s %-8s %-8s %-8s %-18s %-9s %-9s%n", "setting", "S1 rest", "S2 rest", "S1 rob.", "S2 rob.", "step 2 FIG4/FIG5", "S1 stable", "S2 stable"));
        for (var s : all) {
            sb.append(String.format(Locale.ROOT, "%-14s %-8s %-8s %-8s %-8s %-18s %-9s %-9s%n", s.setting(), met(s.met(Measure.S1, Tier.REST)), met(s.met(Measure.S2, Tier.REST)),
                                    met(s.met(Measure.S1, Tier.ROBUST)), met(s.met(Measure.S2, Tier.ROBUST)),
                                    (s.fig4() == null ? "none" : s.fig4().name().toLowerCase(Locale.ROOT)) + "/" + (s.fig5() == null ? "none" : s.fig5().name().toLowerCase(Locale.ROOT)),
                                    met(s.stableMet(Measure.S1, Tier.REST)), met(s.stableMet(Measure.S2, Tier.REST))));
        }
        sb.append("\nLargest z at the rest end states (V1 for S1, V2 for S2), and at the probe starts:\n");
        for (var s : all) {
            sb.append(s.setting()).append('\n');
            sb.append("  rest   V1 ").append(peaks(s.rows(), Start.REST, true)).append("; V2 ").append(peaks(s.rows(), Start.REST, false)).append('\n');
            for (Start st : new Start[] {Start.START1, Start.START2, Start.START3}) {
                sb.append("  ").append(String.format(Locale.ROOT, "%-6s", st.id())).append(" V1 ").append(peaks(s.rows(), st, true)).append("; V2 ").append(peaks(s.rows(), st, false)).append('\n');
            }
        }
        return sb.toString();
    }

    // ---------------------------------------------------------------- the flow

    record Result(List<Row> rows, List<Summary> summaries) {}

    /** Reads every source, writes {@code rescore.tsv} and {@code summary.txt} into {@code out}. {@code recheckTsv} may be absent. */
    static Result write(Path out, Path recheckTsv) {
        var recheck = recheckVerdicts(recheckTsv);
        var rows = new ArrayList<Row>();
        var summaries = new ArrayList<Summary>();
        for (var src : sources()) {
            var r = rows(src);
            rows.addAll(r);
            summaries.add(summarize(src, r, recheck));
        }
        Rdr098Phase0Report.write(out, "rescore.tsv", table(rows));
        Rdr098Phase0Report.write(out, "summary.txt", summaryText(summaries));
        return new Result(List.copyOf(rows), List.copyOf(summaries));
    }
}
