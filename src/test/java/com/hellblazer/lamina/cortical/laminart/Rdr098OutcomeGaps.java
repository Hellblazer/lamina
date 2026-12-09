// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Measure;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Tri;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Records;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Tier;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import com.hellblazer.lamina.cortical.laminart.Rdr098Outcome.Case;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Job;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Reading;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The record gaps the close critique of RDR-098's outcome found (ART-3kvd.3.5), read from the committed records, no run: the settings'
 * S1 and S2 under RDR-097's mean bar, the line's shape against the paper's Figs 4c and 5c, the quiet-line hole of S1, S2, R1 and R2, the
 * W- scale cliff, the 10000-unit reach, and the probe-start end states. {@link #text} is the section {@link Rdr098Outcome#outcomeText}
 * writes into {@code outcome.txt}. Nothing here enters a criterion or a score.
 */
final class Rdr098OutcomeGaps {

    private Rdr098OutcomeGaps() {}

    static final double PEAK = Rdr098Phase2.PEAK;
    static final String X02 = "p1-wminus-0.2", X025 = "p1-wminus-0.25";
    static final int FIRST_LINE_CELL = 6, LAST_LINE_CELL = 43, CELLS = 51;
    /** Cells 14 to 42 of Fig 4's line: inside the line, clear of its two ends. */
    static final int FLAT_FIRST = 14, FLAT_LAST = 42;

    private static String f(String fmt, Object... a) { return String.format(Locale.ROOT, fmt, a); }

    private static String num(double v) { return Double.isNaN(v) ? "-" : f("%.4f", v); }

    // ---------------------------------------------------------------- 1. the old bar

    /** RDR-097's S1 and S2 (the mean over cells 47 to 51 of the rest end state's readout) for one setting, Fig 4 then Fig 5. */
    record OldBar(String label, double s1Fig4, double s1Fig5, double s2Fig4, double s2Fig5) {
        static boolean met(double v) { return Rdr097Measures.spreadMet(v); }

        boolean s1Met() { return met(s1Fig4) && met(s1Fig5); }

        boolean s2Met() { return met(s2Fig4) && met(s2Fig5); }
    }

    static Records recordsOf(Case c) {
        return Records.disk(c.p1() != null ? Rdr098Phase2.PHASE1_ROOT : Rdr097Runner.ROOT, c.label());
    }

    private static double mean(Records records, String stim, boolean v1) {
        var r = records.get(stim, Start.REST, PEAK);
        if (r == null || !r.converged()) throw new IllegalStateException(stim + " rest: no converged record");
        return Rdr097Measures.spread(v1 ? r.cells().v1() : r.cells().v2());
    }

    static OldBar oldBar(Case c) {
        var rec = recordsOf(c);
        return new OldBar(c.label(), mean(rec, "FIG4", true), mean(rec, "FIG5", true), mean(rec, "FIG4", false), mean(rec, "FIG5", false));
    }

    static List<OldBar> oldBars(List<Case> cases) { return cases.stream().map(Rdr098OutcomeGaps::oldBar).toList(); }

    /** The Phase 1 settings that meet S2 at the rest tier under RDR-097's reading (the {@code rdr097} layer), of all of Phase 1's table. */
    static long phase1S2MetAtOldBar() {
        return Rdr098Phase1.all().stream().filter(s -> Rdr098Phase1.score(s, Rdr098Phase2.PHASE1_ROOT).rdr097().tier(Measure.S2, Tier.REST) == Tri.YES).count();
    }

    static String oldBarText(List<Case> cases) {
        var rows = oldBars(cases);
        var sb = new StringBuilder();
        sb.append("1. The bar RDR-097 used. The Q4 above rests on the S1 and S2 bar RDR-098 adopted (the largest layer 2/3 z at cells 47 to 51 at or below 0.2). RDR-097's bar was the mean of the rectified\n");
        sb.append("two-row readout over cells 47 to 51, met below ").append(Rdr097Measures.SPREAD_BAR).append(". The values at rest on Figs 4 and 5 (V1 for S1, V2 for S2; * marks a value that misses RDR-097's bar), from the\n");
        sb.append("rdr097 layer of phase1/scores/*.txt for the five Phase 1 settings and from phase0/rescore/rescore.tsv (RDR-097's five V2 settings):\n");
        sb.append(f("  %-22s %-9s %-9s %-9s %-9s%n", "setting", "S1 FIG4", "S1 FIG5", "S2 FIG4", "S2 FIG5"));
        int s1 = 0, s2 = 0, both = 0;
        for (var r : rows) {
            sb.append(f("  %-22s %-9s %-9s %-9s %-9s%n", r.label(), mark(r.s1Fig4()), mark(r.s1Fig5()), mark(r.s2Fig4()), mark(r.s2Fig5())));
            if (r.s1Met()) s1++;
            if (r.s2Met()) s2++;
            if (r.s1Met() && r.s2Met()) both++;
        }
        sb.append(f("Of the %d settings, %d meet S1 under that bar on both figures, %d meet S2, and %d meet both. ", rows.size(), s1, s2, both));
        sb.append(f("Of Phase 1's %d settings, %d meet S2 at the rest tier under it (the rdr097 layer).%n", Rdr098Phase1.all().size(), phase1S2MetAtOldBar()));
        sb.append("Under RDR-097's 0.02 mean bar no setting would be admitted and the outcome would be Q5, as RDR-097's was (its O4, not found); the Q4 rests on the below-threshold bar RDR-098 adopted.\n\n");
        return sb.toString();
    }

    private static String mark(double v) { return num(v) + (OldBar.met(v) ? "" : "*"); }

    // ---------------------------------------------------------------- 2. the shape

    static final String CURVE = "layer23_cross_section";

    /** The paper's Fig 4c or Fig 5c curve over cells 1 to 51 (NaN where it has no sample; floor and below-axis samples read 0). */
    static double[] paper(String file) { return Rdr096PassRule.paperCurve(Rdr096PassRule.load(file).samples(), CURVE, CELLS); }

    static double[] readout(Records records, String stim) {
        var r = records.get(stim, Start.REST, PEAK);
        if (r == null || !r.converged()) throw new IllegalStateException(stim + " rest: no converged record");
        return r.cells().v1();
    }

    static Records printedRecords() { return Rdr097Baseline.combined(Rdr097Baseline.imported(), Rdr097Runner.ROOT, Rdr097Phase0.STEP0); }

    static Records v21ZeroRecords() { return Records.disk(Rdr097Runner.ROOT, Rdr097Phase0.STEP1); }

    static Records x02Records() { return Records.disk(Rdr098Phase2.PHASE1_ROOT, X02); }

    /** Mean absolute deviation from the paper over cells 6 to 43, over the cells where the paper has a sample. */
    static double mad(double[] model, double[] paper) {
        double sum = 0;
        int n = 0;
        for (int c = FIRST_LINE_CELL; c <= LAST_LINE_CELL; c++) {
            if (Double.isNaN(paper[c - 1])) continue;
            sum += Math.abs(model[c - 1] - paper[c - 1]);
            n++;
        }
        return sum / n;
    }

    static int paperCells(double[] paper) {
        int n = 0;
        for (int c = FIRST_LINE_CELL; c <= LAST_LINE_CELL; c++) if (!Double.isNaN(paper[c - 1])) n++;
        return n;
    }

    private static double max(double[] a, int from, int to) {
        double m = Double.NEGATIVE_INFINITY;
        for (int c = from; c <= to; c++) if (!Double.isNaN(a[c - 1])) m = Math.max(m, a[c - 1]);
        return m;
    }

    private static double min(double[] a, int from, int to) {
        double m = Double.POSITIVE_INFINITY;
        for (int c = from; c <= to; c++) if (!Double.isNaN(a[c - 1])) m = Math.min(m, a[c - 1]);
        return m;
    }

    static double meanOver(double[] a, int from, int to) {
        double s = 0;
        for (int c = from; c <= to; c++) s += a[c - 1];
        return s / (to - from + 1);
    }

    private static String shapeFigure(String fig, String paperFile, String name) {
        var p = paper(paperFile);
        var w = readout(x02Records(), fig);
        var pr = readout(printedRecords(), fig);
        var z = readout(v21ZeroRecords(), fig);
        var sb = new StringBuilder();
        sb.append(f("%s, V1 line readout from rest at 0.02, cells 1 to 51, beside the paper's %s (%s; below-axis samples read 0, - where the paper has no sample):%n", fig, name, paperFile));
        sb.append(f("  %-5s %-11s %-11s %-11s %-11s%n", "cell", "W- x0.2", "printed", "V21 = 0", "paper"));
        for (int c = 1; c <= CELLS; c++) sb.append(f("  %-5d %-11s %-11s %-11s %-11s%n", c, num(w[c - 1]), num(pr[c - 1]), num(z[c - 1]), num(p[c - 1])));
        sb.append(f("Mean absolute deviation from the paper over cells %d to %d (%d cells with a paper sample): W- x0.2 %s, printed model %s, RDR-097's V21 = 0 run (phase0 step 1) %s.%n",
                    FIRST_LINE_CELL, LAST_LINE_CELL, paperCells(p), num(mad(w, p)), num(mad(pr, p)), num(mad(z, p))));
        return sb.toString();
    }

    static String shapeText() {
        var w4 = readout(x02Records(), "FIG4");
        var p4 = paper("fig4c.txt");
        int atOrBelow = 0;
        for (int c = FIRST_LINE_CELL; c <= LAST_LINE_CELL; c++) if (w4[c - 1] <= Rdr098Spread.BAR) atOrBelow++;
        var sb = new StringBuilder();
        sb.append("2. The shape. The RDR's headline is the shape of Figs 4c and 5c; no criterion scores it (the Fig 4c and Fig 5c readouts are reported, and Fig 1c's level miss is reported the same way). W- x0.2's V1\n");
        sb.append("line readout on Fig 4 and on Fig 5 from rest, beside the digitised paper curves (src/test/resources/com/hellblazer/lamina/cortical/laminart/gates/fig4c.txt and fig5c.txt, loaded through Rdr096PassRule):\n\n");
        sb.append(shapeFigure("FIG4", "fig4c.txt", "Fig 4c")).append('\n');
        sb.append(shapeFigure("FIG5", "fig5c.txt", "Fig 5c")).append('\n');
        sb.append(f("On Fig 4 the line is flat: cells %d to %d read %s to %s (mean %s), and %d of the %d line cells (%d to %d) read at or below %s; cell 7 is the one peak, %s. The paper's line cells (%d to %d) run from %s at cell 7 down to %s at cell %d.%n",
                    FLAT_FIRST, FLAT_LAST, num(min(w4, FLAT_FIRST, FLAT_LAST)), num(max(w4, FLAT_FIRST, FLAT_LAST)), num(meanOver(w4, FLAT_FIRST, FLAT_LAST)), atOrBelow,
                    LAST_LINE_CELL - FIRST_LINE_CELL + 1, FIRST_LINE_CELL, LAST_LINE_CELL, Rdr098Spread.BAR, num(w4[6]), FIRST_LINE_CELL, LAST_LINE_CELL,
                    num(p4[6]), num(p4[LAST_LINE_CELL - 1]), LAST_LINE_CELL));
        var p5 = paper("fig5c.txt");
        var w5 = readout(x02Records(), "FIG5");
        sb.append(f("The shape misses remain. Mean absolute deviation over cells %d to %d, W- x0.2 against the printed model and the V21 = 0 run: Fig 4 %s against %s and %s; Fig 5 %s against %s and %s.%n",
                    FIRST_LINE_CELL, LAST_LINE_CELL, num(mad(w4, p4)), num(mad(readout(printedRecords(), "FIG4"), p4)), num(mad(readout(v21ZeroRecords(), "FIG4"), p4)),
                    num(mad(w5, p5)), num(mad(readout(printedRecords(), "FIG5"), p5)), num(mad(readout(v21ZeroRecords(), "FIG5"), p5))));
        sb.append(f("For scale, the paper's Fig 4 line cells span %s to %s, and W- x0.2's cells %d to %d span %s to %s. No criterion reads these curves; this record changes no criterion and no outcome.%n%n",
                    num(min(p4, FIRST_LINE_CELL, LAST_LINE_CELL)), num(max(p4, FIRST_LINE_CELL, LAST_LINE_CELL)), FIRST_LINE_CELL, LAST_LINE_CELL, num(min(w4, FIRST_LINE_CELL, LAST_LINE_CELL)), num(max(w4, FIRST_LINE_CELL, LAST_LINE_CELL))));
        return sb.toString();
    }

    // ---------------------------------------------------------------- 3. the quiet line

    static String quietLineText(Rdr098Scorer.GuardBaseline baseline, Case admitted) {
        var w4 = readout(x02Records(), "FIG4");
        double g1 = Rdr098Outcome.g1(admitted);
        var sb = new StringBuilder();
        sb.append("3. The quiet-line hole. S1 and S2 read only the output past the line's end (cells 47 to 51) and R1 and R2 read only the difference between the two rows, so a line held entirely under the 0.2 output\n");
        sb.append("threshold has no output past its end and none to differ between rows, and meets all four. W- x0.2's Fig 4 line sits at about 0.18 (cells ").append(FLAT_FIRST).append(" to ").append(FLAT_LAST).append(" mean ")
          .append(num(meanOver(w4, FLAT_FIRST, FLAT_LAST))).append(", largest ").append(num(max(w4, FLAT_FIRST, FLAT_LAST))).append("), under the threshold except at cell 7 (").append(num(w4[6])).append("). Nothing in S1, S2, R1 or R2 stands against that.\n");
        sb.append("The only measure that stood against a Q3 for this setting is the guard on Figs 1 and 3, and it did so on G1 alone (").append(num(g1)).append(" against the printed model's ").append(num(Rdr098Outcome.baselineG1(baseline)))
          .append("); with G1 met the same records would read Q3.\n\n");
        return sb.toString();
    }

    // ---------------------------------------------------------------- 4. the cliff

    private static double peak(Rdr097Scorer.Score layer, Measure m, String stim, Start start) {
        for (var p : layer.measures().get(m).parts()) if (p.criterion().stims().contains(stim)) return p.starts().get(start).value();
        throw new IllegalArgumentException(m + " on " + stim);
    }

    static Rdr098Scorer.Score p1(String label) { return Rdr098Phase1.score(Rdr098Phase1.byLabel(label), Rdr098Phase2.PHASE1_ROOT); }

    static String cliffText() {
        var a = p1(X02);
        var b = p1(X025);
        var sb = new StringBuilder();
        sb.append("4. The cliff in the W- scale. The RDR reads the text's W- as a peak above 0.6 and up to about 1.0, which is W- x0.2 or x0.25 (Critical Assumptions, A2; a reading, not a printed value). Both are the text's reading and\n");
        sb.append("the outcome names x0.2. At rest, the largest layer 2/3 z at cells 47 to 51 (V1 for S1, V2 for S2; bar 0.2) and R1 and R2 (bar 0.02), from phase1/scores/:\n");
        sb.append(f("  %-14s %-13s %-13s %-13s %-13s%n", "setting", "FIG4 S1 / S2", "FIG5 S1 / S2", "FIG4 R1 / R2", "FIG5 R1 / R2"));
        for (var e : new Object[][] {{"W- x0.2", a}, {"W- x0.25", b}}) {
            var s = ((Rdr098Scorer.Score) e[1]).spread();
            sb.append(f("  %-14s %-13s %-13s %-13s %-13s%n", e[0],
                        num(peak(s, Measure.S1, "FIG4", Start.REST)) + " / " + num(peak(s, Measure.S2, "FIG4", Start.REST)),
                        num(peak(s, Measure.S1, "FIG5", Start.REST)) + " / " + num(peak(s, Measure.S2, "FIG5", Start.REST)),
                        num(peak(s, Measure.R1, "FIG4", Start.REST)) + " / " + num(peak(s, Measure.R2, "FIG4", Start.REST)),
                        num(peak(s, Measure.R1, "FIG5", Start.REST)) + " / " + num(peak(s, Measure.R2, "FIG5", Start.REST))));
        }
        var sa = a.spread();
        var sb25 = b.spread();
        sb.append(f("Phase 1 screened W- at x0.15, x0.2, x0.25 and x0.5; nothing between x0.2 and x0.25 was screened, so where between them the Fig 4 rest end state goes from S1 %s and S2 %s to S1 %s and S2 %s is not known.%n",
                    num(peak(sa, Measure.S1, "FIG4", Start.REST)), num(peak(sa, Measure.S2, "FIG4", Start.REST)), num(peak(sb25, Measure.S1, "FIG4", Start.REST)), num(peak(sb25, Measure.S2, "FIG4", Start.REST))));
        sb.append("The papers bound the scale to a band (above x0.15 and up to about x0.25), not to 0.2: the outcome is a statement about x0.2, and x0.25, the other end of the same reading, does not meet S1 or S2 at rest.\n\n");
        return sb.toString();
    }

    // ---------------------------------------------------------------- 5. the reach and the probe starts

    static String reachText(List<Case> cases) {
        var sb = new StringBuilder();
        sb.append("5. The 10000-unit reach and the probe starts. The reach of the 3000-unit check, ").append(Rdr098Saved.MEASURED_REACH).append(" time units to e-fold, was measured on synthetic systems (Phase 0 step 1). The figure for 10000 units, about ")
          .append(f("%.0f", Rdr098Saved.MEASURED_REACH * Rdr098Phase2.LONG_TIME / Rdr098Stability.DEFAULT_TIME)).append(", is arithmetic from that measured value (").append(Rdr098Saved.MEASURED_REACH).append(" x ").append((long) Rdr098Phase2.LONG_TIME)
          .append(" / ").append((long) Rdr098Stability.DEFAULT_TIME).append("), not a measurement.\n");
        sb.append("The probe starts. The Q4 reads the rest tier; the probe starts feed the robust tier. The end states they reach, FIG4 starts 1 to 3 and FIG5 start 1\n");
        sb.append("(Stage R's runs; V1 and V2 largest layer 2/3 z at cells 47 to 51, bar 0.2), with the 3000-unit check's reading of each end state:\n");
        sb.append(f("  %-22s %-12s %-9s %-9s %s%n", "setting", "stim/start", "V1 z", "V2 z", "check"));
        for (var c : cases) {
            if (c.p1() == null) continue;
            var s = p1(c.label()).spread();
            for (Job j : Rdr098Phase1.stageR()) {
                var file = Rdr098Phase1.checkFile(Rdr098Phase2.PHASE1_ROOT, c.label(), j);
                String check = Files.exists(file) ? Rdr098Phase1.readCheck(file).reading().toString() : "not checked";
                sb.append(f("  %-22s %-12s %-9s %-9s %s%n", c.label(), j.id(), num(peak(s, Measure.S1, j.stim().name(), j.start())), num(peak(s, Measure.S2, j.stim().name(), j.start())), check));
            }
        }
        for (var src : Rdr098Rescore.sources()) {
            if (src.label().equals("printed")) continue;
            for (var r : Rdr098Rescore.rows(src)) {
                if (!r.stim().equals("FIG4") || r.start() == Start.REST) continue;
                sb.append(f("  %-22s %-12s %-9s %-9s %s%n", r.setting(), r.stim() + "/" + r.start().id(), r.tail() == null ? "-" : num(r.tail().v1().z()), r.tail() == null ? "-" : num(r.tail().v2().z()),
                            "not checked (step 2 rechecked the rest end states only)"));
            }
        }
        var x = p1(X02).spread();
        sb.append(f("W- x0.2's row split at its Fig 4 probe starts: R1 %s, %s, %s; R2 %s, %s, %s (bar 0.02).%n",
                    num(peak(x, Measure.R1, "FIG4", Start.START1)), num(peak(x, Measure.R1, "FIG4", Start.START2)), num(peak(x, Measure.R1, "FIG4", Start.START3)),
                    num(peak(x, Measure.R2, "FIG4", Start.START1)), num(peak(x, Measure.R2, "FIG4", Start.START2)), num(peak(x, Measure.R2, "FIG4", Start.START3))));
        long robust = cases.stream().filter(c -> c.score().confirmed().tier(Measure.S1, Tier.ROBUST) == Tri.YES && c.score().confirmed().tier(Measure.S2, Tier.ROBUST) == Tri.YES).count();
        sb.append(f("So every setting read here holds, from each Fig 4 probe start, a state with output past the line's end, and where a check exists that state reads stable: the system is multistable. S1 and S2 are met at the robust tier by %d of the %d settings.%n", robust, cases.size()));
        sb.append("The closure Q4 names, S1 and S2 met on stable end states, holds from rest only.\n\n");
        return sb.toString();
    }

    // ---------------------------------------------------------------- the section

    /** Whether every probe-start end state of the Phase 1 settings that has a check reads stable and past the bar (the sentence in {@link #reachText} rests on it). */
    static boolean probeStartsStable(List<Case> cases) {
        for (var c : cases) {
            if (c.p1() == null) continue;
            var s = p1(c.label()).spread();
            for (Job j : Rdr098Phase1.stageR()) {
                var file = Rdr098Phase1.checkFile(Rdr098Phase2.PHASE1_ROOT, c.label(), j);
                if (!Files.exists(file)) return false;
                var reading = Rdr098Phase1.readCheck(file).reading();
                if (reading == Reading.NOT_CONVERGED) continue;
                if (reading != Reading.STABLE) return false;
                if (peak(s, Measure.S1, j.stim().name(), j.start()) <= Rdr098Spread.BAR) return false;
            }
        }
        return true;
    }

    static String text(List<Case> cases, Rdr098Scorer.GuardBaseline baseline, String admittedLabel) {
        var admitted = new ArrayList<>(cases).stream().filter(c -> c.label().equals(admittedLabel)).findFirst().orElseThrow();
        var sb = new StringBuilder();
        sb.append("Record gaps found at the close critique. The label does not change and no criterion or scoring changes; these are facts the record did not state.\n\n");
        sb.append(oldBarText(cases));
        sb.append(shapeText());
        sb.append(quietLineText(baseline, admitted));
        sb.append(cliffText());
        sb.append(reachText(cases));
        return sb.toString();
    }
}
