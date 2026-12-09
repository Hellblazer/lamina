// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Measure;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Tri;
import com.hellblazer.lamina.cortical.laminart.Rdr097Runner.Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Records;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Tier;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Check;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Job;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.P1Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.Closing;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.Score;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Verdict;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * RDR-098's outcome (ART-3kvd.3.5): the closing of {@link Rdr098Phase2#closeFromDisk} over the committed records, with RDR-097's five V2
 * settings passed as the extra Q4 candidates ({@link #extra}), and the two files it writes, the Phase 2 score of each admitted setting
 * ({@code phase2/scores/<label>.txt}, {@link #scoreText}) and {@code docs/laminart/rdr-098/outcome.txt} ({@link #outcomeText}). It reads
 * records, end states and check records and makes no run.
 *
 * <p>The five V2 settings are the Phase 0 step 5 re-score of the saved RDR-097 end states ({@link Rdr098Rescore}) with step 2's verdicts on
 * their rest end states ({@code phase0/recheck/recheck.tsv}); their support class is {@link Rdr098Scorer#support} of the factors
 * {@link #V2_FACTORS} names, checked against the setting's own fingerprint so the table cannot drift from the runs.
 */
final class Rdr098Outcome {

    private Rdr098Outcome() {}

    static final Path ROOT = Path.of("docs", "laminart", "rdr-098");
    static final Path SCORES = Rdr098Phase2.ROOT.getParent().resolve("scores");
    static final Path OUTCOME = ROOT.resolve("outcome.txt");
    static final Path RECHECK = ROOT.resolve("phase0", "recheck", "recheck.tsv");

    // ---------------------------------------------------------------- RDR-097's five V2 settings

    /** One RDR-097 V2 setting's factors. */
    record Factors(String label, Params params, Options options) {
        Rdr098Scorer.Support support() { return Rdr098Scorer.support(params, options); }

        /** The runner setting these factors build, whose fingerprint is compared with RDR-097's own. */
        Setting setting() { return Setting.of(label, params, options, 0); }
    }

    /** V2 T+ 0.8, 0.9, 1.0 (ratios to V1's T+) and H_V2 0.7, 0.8, as {@link Rdr097Phase2} builds them. */
    static final List<Factors> V2_FACTORS = List.of(
        new Factors("p2-tplus-0.8", Params.PRINTED.withTPlusV2Scale(.8), Options.OFF),
        new Factors("p2-tplus-0.9", Params.PRINTED.withTPlusV2Scale(.9), Options.OFF),
        new Factors("p2-tplus-1.0", Params.PRINTED.withTPlusV2Scale(1.0), Options.OFF),
        new Factors("p2-hv2-0.7", Params.PRINTED, Options.OFF.withHV2Scale(.7)),
        new Factors("p2-hv2-0.8", Params.PRINTED, Options.OFF.withHV2Scale(.8)));

    /** The factors of a V2 setting by label; refuses one whose fingerprint is not RDR-097's. */
    static Factors factors(String label) {
        var f = V2_FACTORS.stream().filter(x -> x.label().equals(label)).findFirst().orElseThrow(() -> new IllegalArgumentException("no RDR-097 V2 setting " + label));
        var p2 = Rdr097Phase2.all().stream().filter(x -> x.label().equals(label)).findFirst()
                             .orElseThrow(() -> new IllegalStateException("Rdr097Phase2 has no setting " + label));
        if (!p2.setting().fingerprint().equals(f.setting().fingerprint())) {
            throw new IllegalStateException(label + ": RDR-097 ran " + p2.setting().fingerprint() + ", the table here says " + f.setting().fingerprint());
        }
        return f;
    }

    /**
     * The five V2 settings as Q4 candidates: the Phase 0 step 5 re-score of their saved end states with step 2's verdicts on the rest end
     * states, each with its support class.
     */
    static List<Rdr098Scorer.Setting> extra(Path recheckTsv) {
        var recheck = Rdr098Rescore.recheckVerdicts(recheckTsv);
        var out = new ArrayList<Rdr098Scorer.Setting>();
        for (var src : Rdr098Rescore.sources()) {
            if (src.label().equals("printed")) continue;
            var summary = Rdr098Rescore.summarize(src, Rdr098Rescore.rows(src), recheck);
            out.add(new Rdr098Scorer.Setting(src.label(), factors(src.label()).support(), summary.score()));
        }
        return List.copyOf(out);
    }

    /** The outcome from the committed records: Phase 1's, Phase 2's and the five V2 settings'. */
    static Closing closing() {
        return Rdr098Phase2.closeFromDisk(Rdr098Phase2.ROOT, Rdr098Phase2.PHASE1_ROOT, Rdr098Phase2.LONG_TIME, extra(RECHECK));
    }

    // ---------------------------------------------------------------- the Phase 2 score of one admitted setting

    private static String f(String fmt, Object... a) { return String.format(Locale.ROOT, fmt, a); }

    private static String num(double v) { return Double.isNaN(v) ? "-" : f("%.6f", v); }

    private static Path rootOf(Job j) { return Rdr098Phase2.fromPhase1(j.stim().name(), j.start()) ? Rdr098Phase2.PHASE1_ROOT : Rdr098Phase2.ROOT; }

    /** The check record of a run: the 3000-unit one beside the run's records (Phase 1 or Phase 2), a longer one always under Phase 2's root. */
    private static Check checkOf(P1Setting s, Job j, double time) {
        Path root = time == Rdr098Stability.DEFAULT_TIME ? rootOf(j) : Rdr098Phase2.ROOT;
        Path file = Rdr098Phase2.checkFile(root, s.label(), j, time);
        return Files.exists(file) ? Rdr098Phase1.readCheck(file) : null;
    }

    /** Every Phase 2 job: the 44 calibration runs and the blank run. */
    static List<Job> jobs() {
        var l = new ArrayList<Job>(Rdr098Phase2.calibrationJobs());
        l.add(Rdr098Phase2.blankJob());
        return List.copyOf(l);
    }

    static final List<Measure> MEASURES = List.of(Measure.S1, Measure.S2, Measure.R1, Measure.R2, Measure.G4A, Measure.G5A, Measure.G5B, Measure.G1, Measure.G2, Measure.G3);

    /** The Fig 1c readout of one stimulus at rest (V1, cells 1-indexed in the array's order), or null. */
    private static double[] fig1(P1Setting s, String stim) {
        var r = Records.disk(Rdr098Phase2.ROOT, s.label()).get(stim, Start.REST, 0);
        return r == null || !r.converged() ? null : r.cells().v1();
    }

    /** Fig 1b at low contrast, the cells G1 reads (17 and 18): V1 layer 2/3 readout with and without flankers from rest. */
    static String fig1b(String name, Records records) {
        var w = records.get("FIG1_LOW_FLANKERS", Start.REST, 0);
        var a = records.get("FIG1_LOW_ALONE", Start.REST, 0);
        if (w == null || a == null || !w.converged() || !a.converged()) return "Fig 1b (G1), " + name + ": not read: a run is missing or did not converge\n";
        var sb = new StringBuilder("Fig 1b, low contrast, V1 layer 2/3 readout from rest at the cells G1 reads, " + name + " (G1 margin is the smaller of with minus without; above 0 is met):\n");
        sb.append(f("  %-5s %-14s %-14s %-14s%n", "cell", "with flankers", "without", "with minus without"));
        for (int c = 17; c <= 18; c++) sb.append(f("  %-5d %-14s %-14s %-14s%n", c, num(w.cells().v1()[c - 1]), num(a.cells().v1()[c - 1]), num(w.cells().v1()[c - 1] - a.cells().v1()[c - 1])));
        return sb.toString();
    }

    /** Fig 1c at high contrast: V1 layer 2/3 readout at cells 13 to 22 with flankers and at cells 15 to 20 without, beside the digitised paper values. */
    static String fig1c(String name, Records records) {
        var sb = new StringBuilder();
        var paper = Rdr096PassRule.load("fig1c.txt").samples();
        var pw = Rdr096PassRule.paperCurve(paper, "with_flankers", 34);
        var pa = Rdr096PassRule.paperCurve(paper, "without_flankers", 34);
        var w = records.get("FIG1_HIGH_FLANKERS", Start.REST, 0);
        var a = records.get("FIG1_HIGH_ALONE", Start.REST, 0);
        sb.append("Fig 1c, high contrast (I = 0.6), V1 layer 2/3 readout from rest, ").append(name).append(" beside the digitised paper values (gates/fig1c.txt):\n");
        if (w == null || a == null || !w.converged() || !a.converged()) {
            sb.append("  not read: a run is missing or did not converge\n");
            return sb.toString();
        }
        sb.append(f("  %-5s %-14s %-14s%n", "cell", "with flankers", "paper"));
        for (int c = 13; c <= 22; c++) sb.append(f("  %-5d %-14s %-14s%n", c, num(w.cells().v1()[c - 1]), num(pw[c - 1])));
        sb.append(f("  %-5s %-14s %-14s%n", "cell", "without", "paper"));
        for (int c = 15; c <= 20; c++) sb.append(f("  %-5d %-14s %-14s%n", c, num(a.cells().v1()[c - 1]), num(pa[c - 1])));
        return sb.toString();
    }

    /** The Phase 2 score file of an admitted setting. */
    static String scoreText(P1Setting s, Rdr098Scorer.GuardBaseline baseline) {
        var score = Rdr098Phase2.score(s, Rdr098Phase2.ROOT, Rdr098Phase2.PHASE1_ROOT, Rdr098Phase2.LONG_TIME);
        var p1 = Rdr098Phase1Report.disk(s, Rdr098Phase2.PHASE1_ROOT);
        var support = s.support();
        var sb = new StringBuilder();
        sb.append("RDR-098 Phase 2 score: ").append(s.label()).append(" (").append(s.text()).append(")\n");
        sb.append("setting ").append(s.label()).append(": ").append(s.setting().fingerprint()).append('\n');
        sb.append("support class: ").append(support).append('\n');
        sb.append("Records: the 16 Figs 4 and 5 runs are Phase 1's (docs/laminart/rdr-098/phase1/runs/").append(s.label()).append("/), the 28 other calibration runs and\n");
        sb.append("the blank run at 0.02 are Phase 2's (docs/laminart/rdr-098/phase2/runs/").append(s.label()).append("/); every run uses the CENTRE kernel reading and the printed peak 0.02.\n\n");

        sb.append("Runs (11 calibration stimuli from rest and probe starts 1 to 3, 44; and the blank run), with the 3000-unit stability check:\n");
        sb.append(f("  %-18s %-7s %-5s %-14s %10s %9s  %s%n", "stimulus", "start", "from", "outcome", "t", "restarts", "check"));
        int converged = 0, notConverged = 0, stable = 0;
        for (var j : jobs()) {
            var r = Records.disk(rootOf(j), s.label()).get(j.stim().name(), j.start(), j.peak());
            var c = checkOf(s, j, Rdr098Stability.DEFAULT_TIME);
            if (r == null) {
                sb.append(f("  %-18s %-7s not run%n", j.stim().name(), j.start().id()));
                continue;
            }
            if (r.converged()) converged++;
            else notConverged++;
            if (c != null && c.reading() == Rdr098Phase1.Reading.STABLE) stable++;
            sb.append(f("  %-18s %-7s %-5s %-14s %10.1f %9d  %s%s%n", j.stim().name(), j.start().id(), Rdr098Phase2.fromPhase1(j.stim().name(), j.start()) ? "p1" : "p2",
                        r.outcome(), r.t(), r.halvings(), c == null ? "no check on disk" : c.reading().toString(), r.rerun() ? "  (rerun to 40000)" : ""));
        }
        sb.append(f("%d runs converged, %d did not; %d 3000-unit checks read STABLE (reach %s time units).%n%n", converged, notConverged, stable, Rdr098Saved.MEASURED_REACH));

        sb.append("10000-unit checks of the attention-on rest end states (Phase 2, the Phase 1 end states continued 10000 units; verdict other than stable withholds every measure read from that end state):\n");
        for (var j : Rdr098Phase2.longJobs()) {
            var c = checkOf(s, j, Rdr098Phase2.LONG_TIME);
            sb.append("  ").append(j.id()).append(": ");
            if (c == null) sb.append("no check on disk\n");
            else sb.append(f("%s; d1 %.3e to %.3e, d2 %.3e to %.3e, r %.3e to %.3e, dropped %.4f / %.4f, dt %s, time %s%n", c.reading(), c.d1Start(), c.d1End(), c.d2Start(), c.d2End(),
                             c.rStart(), c.rEnd(), c.dropped1(), c.dropped2(), c.dt(), c.time()));
        }
        sb.append(f("Reach. The 3000-unit reach was measured on synthetic systems (Phase 0 step 1): %s time units to e-fold. The detection bar is growth of 10 times in the check's length, so the reach scales with the\n", Rdr098Saved.MEASURED_REACH));
        sb.append(f("length: for 10000 units it is about %.0f time units to e-fold (%s x 10000 / 3000; arithmetic, not measured). A slower unstable mode reads stable or undecided.%n%n",
                    Rdr098Saved.MEASURED_REACH * Rdr098Phase2.LONG_TIME / Rdr098Stability.DEFAULT_TIME, Rdr098Saved.MEASURED_REACH));

        sb.append("Measures and the guard, attention on (peak 0.02); an * marks a start that does not count toward the robust tier (RDR-097, Start rule); a start that did not converge counts as not meeting.\n");
        sb.append("G1 to G3 are the guard on Figs 1 and 3 (margin above 0 is met); a measure of Fig 4 or Fig 5 is read at the tiers as RDR-097 reads them.\n\n");
        Rdr098Phase1Report.layer(sb, "rdr097", "RDR-097's reading as it is: S1 and S2 are the mean of the rectified two-row readout over cells 47 to 51, met below " + Rdr097Measures.SPREAD_BAR, score.rdr097(), MEASURES);
        Rdr098Phase1Report.layer(sb, "spread", "S1 and S2 read as the peak z (largest layer 2/3 z at cells 47 to 51 over every row and both planes), met at or below " + Rdr098Spread.BAR
                                              + "; the value shown for S1 and S2 is that z", score.spread(), MEASURES);
        Rdr098Phase1Report.layer(sb, "stable", "a start counts as met only when spread reads it met and every end state it reads has verdict stable (3000 units); G4(a), G5(a) and G5(b) also need the blank run's modulation check",
                                 score.stable(), MEASURES);
        Rdr098Phase1Report.layer(sb, "confirmed", "the stable layer with the 10000-unit rule on the rest end states of FIG4 (" + score.fig4Long() + ") and FIG5 (" + score.fig5Long() + "); outcomes Q1 to Q3 read this layer",
                                 score.confirmed(), MEASURES);

        sb.append("Modulation check at 0.02 (blank stimulus from rest, attention on; layer 2/3 z at or below 0.2 at every cell, converged, blank end state stable):\n");
        var blank = Records.disk(Rdr098Phase2.ROOT, s.label()).get(Rdr097Runner.BLANK.name(), Start.REST, Rdr098Phase2.PEAK);
        if (blank == null) sb.append("  no blank record on disk\n");
        else sb.append(f("  %s at t %.1f; largest z V1 %s, V2 %s; RDR-097's condition %s; blank end state verdict %s; with the verdict %s%n", blank.outcome(), blank.t(), num(blank.zMaxV1()),
                         num(blank.zMaxV2()), score.rdr097().modulation(), score.blank(), score.stable().modulation()));
        sb.append('\n');

        sb.append("Guard, G1 to G3 against the printed model's result as RDR-097 recorded it (the baseline never shrinks):\n");
        sb.append(f("  %-4s %-14s %-14s %-14s %-14s%n", "", "printed rest", "printed robust", "setting rest", "setting robust"));
        for (Measure g : Rdr097Scorer.GUARD) {
            sb.append(f("  %-4s %-14s %-14s %-14s %-14s%n", g, baseline.tier(g, Tier.REST), baseline.tier(g, Tier.ROBUST), score.confirmed().tier(g, Tier.REST), score.confirmed().tier(g, Tier.ROBUST)));
        }
        sb.append("  guard at the rest tier: ").append(Rdr098Scorer.guard(score, baseline, Tier.REST)).append("; guard for a robust-tier claim (rest and robust): ")
          .append(Rdr098Scorer.guard(score, baseline, Tier.ROBUST)).append("\n\n");
        sb.append(fig1b(s.label(), Records.disk(Rdr098Phase2.ROOT, s.label())));
        sb.append(fig1b("the printed model", Rdr097Baseline.combined(Rdr097Baseline.imported(), Rdr097Runner.ROOT, Rdr097Phase0.STEP0))).append('\n');
        sb.append(fig1c(s.label(), Records.disk(Rdr098Phase2.ROOT, s.label())));
        sb.append(fig1c("the printed model", Rdr097Baseline.combined(Rdr097Baseline.imported(), Rdr097Runner.ROOT, Rdr097Phase0.STEP0))).append('\n');

        Rdr098Phase1Report.peaks(sb, p1);
        Rdr098Phase1Report.n(sb, p1);
        sb.append('\n');
        var reaches = Rdr098Scorer.reaches(score, support, baseline, Rdr098Scorer.Q4_COUNTS_10000_UNIT_LOSS);
        var level = Rdr098Scorer.level(score, support, baseline, Rdr098Scorer.Q4_COUNTS_10000_UNIT_LOSS);
        sb.append("Outcome conditions for this setting (the scorer's): ");
        for (var e : reaches.entrySet()) sb.append(e.getKey()).append(' ').append(e.getValue()).append("; ");
        sb.append("\nits own outcome: ").append(level.q()).append(level.tier() == null ? "" : " at the " + level.tier().name().toLowerCase(Locale.ROOT) + " tier").append(", decided ").append(level.decided()).append('\n');
        return sb.toString();
    }

    /** Writes {@code <scores>/<label>.txt} for each admitted setting; returns the files. */
    static List<Path> writeScores(Path scores, Rdr098Scorer.GuardBaseline baseline) {
        var out = new ArrayList<Path>();
        for (var s : Rdr098Phase2.admittedFromDisk(Rdr098Phase2.PHASE1_ROOT)) {
            Rdr098Phase0Report.write(scores, s.label() + ".txt", scoreText(s, baseline));
            out.add(scores.resolve(s.label() + ".txt"));
        }
        return out;
    }

    static Map<String, Verdict> recheck() { return Rdr098Rescore.recheckVerdicts(RECHECK); }

    // ---------------------------------------------------------------- the outcome record

    /** One setting the closing read: its label, support class, score and where its records are. */
    record Case(String label, Rdr098Scorer.Support support, Score score, String source, P1Setting p1, Factors v2) {}

    /** The settings {@link Rdr098Phase2#close} reads, in its order: Phase 1's table (admitted settings with their Phase 2 scores, Q4 candidates with their Phase 1 scores), then the five V2 settings. */
    static List<Case> cases(List<Rdr098Scorer.Setting> extra) {
        var out = new ArrayList<Case>();
        for (P1Setting s : Rdr098Phase1.all()) {
            var p1 = Rdr098Phase1.score(s, Rdr098Phase2.PHASE1_ROOT);
            if (Rdr098Scorer.admitted(p1) == Tri.YES) {
                out.add(new Case(s.label(), s.support(), Rdr098Phase2.score(s, Rdr098Phase2.ROOT, Rdr098Phase2.PHASE1_ROOT, Rdr098Phase2.LONG_TIME), "Phase 1 and Phase 2 records", s, null));
            } else if (Rdr098Scorer.q4Candidate(p1) == Tri.YES) {
                out.add(new Case(s.label(), s.support(), p1, "Phase 1 records", s, null));
            }
        }
        for (var e : extra) out.add(new Case(e.label(), e.support(), e.score(), "RDR-097 records, Phase 0 steps 2 and 5", null, factors(e.label())));
        return List.copyOf(out);
    }

    private static Rdr097Scorer.StartScore part(Score s, Measure m, String stim, Start start) {
        for (var p : s.confirmed().measures().get(m).parts()) if (p.criterion().stims().contains(stim)) return p.starts().get(start);
        throw new IllegalArgumentException(m + " has no criterion on " + stim);
    }

    private static String v(Score s, Measure m, String stim, Start start) {
        var x = part(s, m, stim, start);
        return num(x.value()) + " " + x.met();
    }

    private static String tiers(Score s, Measure m) { return m + " rest " + s.confirmed().tier(m, Tier.REST) + ", robust " + s.confirmed().tier(m, Tier.ROBUST); }

    private static List<String> lines(Path file, java.util.function.Predicate<String> keep) {
        try {
            return Files.readAllLines(file).stream().map(String::strip).filter(keep).toList();
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /** The printed model's G1 margin at rest, from the baseline score. */
    private static double baselineValue(Rdr098Scorer.GuardBaseline baseline) {
        for (var p : baseline.score().measures().get(Measure.G1).parts()) return p.starts().get(Start.REST).value();
        throw new IllegalStateException("no G1 criterion");
    }

    /** G1's margin of a case from rest (Fig 1b, low contrast, with flankers above without at cells 17 and 18). */
    static double g1(Case c) { return part(c.score(), Measure.G1, "FIG1_LOW_FLANKERS", Start.REST).value(); }

    /** The printed model's G1 margin from rest. */
    static double baselineG1(Rdr098Scorer.GuardBaseline baseline) { return baselineValue(baseline); }

    private static String peakLine(Score s, Measure m, String stim, Start start) {
        var x = part(s, m, stim, start);
        return Double.isNaN(x.value()) ? x.met().toString() : num(x.value());
    }

    /** N of a setting's FIG4 and FIG5 rest end states (V1 layer 2/3 z at cells 44 to 46, signed, mean of rows 5 and 6), or null where none is saved. */
    private static List<String> nLines(Case c) {
        var out = new ArrayList<String>();
        Setting setting = c.p1() != null ? c.p1().setting() : c.v2().setting();
        Path root = c.p1() != null ? Rdr098Phase2.PHASE1_ROOT : Rdr097Runner.ROOT;
        for (String stim : List.of("FIG4", "FIG5")) {
            if (!Files.exists(Rdr097Record.state(root, c.label(), stim, Rdr098Phase2.PEAK, Start.REST))) {
                out.add(stim + ": no saved end state");
                continue;
            }
            var n = Rdr098Saved.readN(Rdr098Spread.loadRdr097(setting, stim, Rdr098Phase2.PEAK, Start.REST, root));
            out.add(f("%s: horizontal plane %s, %s, %s; vertical plane %s, %s, %s (cells 44, 45, 46)", stim, num(n.horizontal()[0]), num(n.horizontal()[1]), num(n.horizontal()[2]),
                      num(n.vertical()[0]), num(n.vertical()[1]), num(n.vertical()[2])));
        }
        return out;
    }

    private static String stabilityLine(Case c, Map<String, Verdict> recheck) {
        if (c.v2() != null) {
            return "step 2 (Phase 0, 3000 units) on the RDR-097 rest end states: FIG4 " + recheck.get(c.label() + "-FIG4") + ", FIG5 " + recheck.get(c.label() + "-FIG5") + " (reach " + Rdr098Saved.MEASURED_REACH + ")";
        }
        var sb = new StringBuilder("Stage A (Phase 1, 3000 units, reach " + Rdr098Saved.MEASURED_REACH + ") on the rest end states:");
        for (var j : Rdr098Phase1.stageA()) {
            Path file = Rdr098Phase1.checkFile(Rdr098Phase2.PHASE1_ROOT, c.label(), j);
            sb.append(' ').append(j.stim().name()).append(' ').append(Files.exists(file) ? Rdr098Phase1.readCheck(file).reading().toString() : "no check on disk").append(';');
        }
        return sb.substring(0, sb.length() - 1);
    }

    /** What the outcome record says of one setting that read Q4: facts first, then the scorer's reasons it did not reach Q1 to Q3. */
    private static void settingBlock(StringBuilder sb, Case c, Closing closing, Map<String, Verdict> recheck, Rdr098Scorer.GuardBaseline baseline, boolean admitted) {
        var s = c.score();
        var q4 = closing.q4().stream().filter(q -> q.setting().equals(c.label())).findFirst().orElseThrow(() -> new IllegalStateException(c.label() + " is not a Q4 case"));
        sb.append("Setting ").append(c.label()).append(admitted ? " (admitted to Phase 2)" : " (Q4 candidate)").append('\n');
        sb.append("  support class: ").append(c.support()).append(c.v2() != null ? "; factors " + c.v2().params() + " " + c.v2().options() : c.p1() != null ? "; " + c.p1().setting().fingerprint() : "").append('\n');
        sb.append("  records: ").append(c.source()).append('\n');
        sb.append("  tier read for Q4: rest (S1 and S2 on both figures, stable end states); outcome of its own: ").append(closing.levels().get(c.label()).q()).append('\n');
        sb.append("  S1 / S2 at rest, largest layer 2/3 z at cells 47 to 51 (V1 / V2, bar 0.2): FIG4 ").append(peakLine(s, Measure.S1, "FIG4", Start.REST)).append(" / ").append(peakLine(s, Measure.S2, "FIG4", Start.REST))
          .append(", FIG5 ").append(peakLine(s, Measure.S1, "FIG5", Start.REST)).append(" / ").append(peakLine(s, Measure.S2, "FIG5", Start.REST)).append('\n');
        sb.append("  tiers: ").append(tiers(s, Measure.S1)).append("; ").append(tiers(s, Measure.S2)).append("; FIG4 starts 1 to 3 V1 ")
          .append(peakLine(s, Measure.S1, "FIG4", Start.START1)).append(", ").append(peakLine(s, Measure.S1, "FIG4", Start.START2)).append(", ").append(peakLine(s, Measure.S1, "FIG4", Start.START3))
          .append("; FIG5 start 1 V1 ").append(peakLine(s, Measure.S1, "FIG5", Start.START1)).append('\n');
        sb.append("  R1 / R2 at rest (bar below 0.02): FIG4 ").append(peakLine(s, Measure.R1, "FIG4", Start.REST)).append(" / ").append(peakLine(s, Measure.R2, "FIG4", Start.REST))
          .append(", FIG5 ").append(peakLine(s, Measure.R1, "FIG5", Start.REST)).append(" / ").append(peakLine(s, Measure.R2, "FIG5", Start.REST)).append("; ").append(tiers(s, Measure.R1)).append("; ").append(tiers(s, Measure.R2)).append('\n');
        sb.append("  stability: ").append(stabilityLine(c, recheck)).append('\n');
        sb.append("  N, V1 layer 2/3 z at cells 44 to 46, signed, mean of rows 5 and 6, rest end states:\n");
        for (String l : nLines(c)) sb.append("    ").append(l).append('\n');
        if (admitted) {
            sb.append("  G4(a), G5(a), G5(b) at rest (bars 0.057, 0.072, 0.077): ").append(v(s, Measure.G4A, "FIG4", Start.REST)).append("; ").append(v(s, Measure.G5A, "FIG5", Start.REST)).append("; ")
              .append(v(s, Measure.G5B, "FIG5", Start.REST)).append('\n');
            sb.append("  guard at rest, printed baseline / setting: G1 ").append(baseline.tier(Measure.G1, Tier.REST)).append(" / ").append(v(s, Measure.G1, "FIG1_LOW_FLANKERS", Start.REST))
              .append("; G2 ").append(baseline.tier(Measure.G2, Tier.REST)).append(" / ").append(v(s, Measure.G2, "FIG1_HIGH_FLANKERS", Start.REST)).append("; G3 ").append(baseline.tier(Measure.G3, Tier.REST)).append(" / ")
              .append(v(s, Measure.G3, "FIG3A", Start.REST)).append("; guard ").append(Rdr098Scorer.guard(s, baseline, Tier.REST)).append('\n');
            var blank = Records.disk(Rdr098Phase2.ROOT, c.label()).get(Rdr097Runner.BLANK.name(), Start.REST, Rdr098Phase2.PEAK);
            sb.append("  modulation check at 0.02: blank run ").append(blank.outcome()).append(" at t ").append(f("%.1f", blank.t())).append(", largest z V1 ").append(num(blank.zMaxV1())).append(", V2 ").append(num(blank.zMaxV2()))
              .append(", ").append(s.blank()).append(", check ").append(s.confirmed().modulation()).append('\n');
            sb.append("  10000-unit checks of the rest end states: FIG4 ").append(s.fig4Long()).append(", FIG5 ").append(s.fig5Long()).append(" (reach about ")
              .append(f("%.0f", Rdr098Saved.MEASURED_REACH * Rdr098Phase2.LONG_TIME / Rdr098Stability.DEFAULT_TIME)).append(" time units to e-fold, arithmetic from the measured ").append(Rdr098Saved.MEASURED_REACH).append(" at 3000, not measured at 10000)\n");
        } else if (c.p1() != null) {
            sb.append("  G4(a), G5(a), G5(b), the guard and the modulation check: not run in Phase 2 (the setting was not admitted)\n");
        } else {
            sb.append("  G4(a) and G5(a), G5(b) at rest: ").append(v(s, Measure.G4A, "FIG4", Start.REST)).append("; ").append(v(s, Measure.G5A, "FIG5", Start.REST)).append("; ").append(v(s, Measure.G5B, "FIG5", Start.REST))
              .append(" (RDR-097's records, before a modulation check, which was not run); guard and modulation check: not run\n");
        }
        sb.append("  why it did not reach Q1 to Q3 (the scorer's reasons):\n");
        for (String r : q4.reasons()) sb.append("    ").append(r).append('\n');
        sb.append('\n');
    }

    /** {@code docs/laminart/rdr-098/outcome.txt}: the outcome, the rule that selected it, and the record the RDR lists. */
    static String outcomeText(Closing closing, List<Case> cases, Rdr098Scorer.GuardBaseline baseline) {
        var recheck = recheck();
        var sb = new StringBuilder();
        var admittedLabels = Rdr098Phase2.admittedFromDisk(Rdr098Phase2.PHASE1_ROOT).stream().map(P1Setting::label).toList();
        sb.append("RDR-098 outcome (ART-3kvd.3.5)\n");
        sb.append("Written by Rdr098OutcomeTest from the committed records; no run is made. Settings read: ").append(cases.size()).append(" (")
          .append(String.join(", ", cases.stream().map(Case::label).toList())).append(").\n\n");
        sb.append("Outcome: ").append(closing.outcome()).append(closing.outcome() == Rdr098Scorer.Q.Q4 ? ", spread closed" : "").append("; decided ").append(closing.decided()).append(".\n");
        sb.append("The close critique found record gaps (the bar RDR-097 used, the line's shape, the quiet-line hole, the W- scale cliff, the 10000-unit reach, the probe starts); they are stated under \"Record gaps\" below. None changes the label.\n");
        sb.append("Correction after the cycle critique (T2 ART/critique-c7ff883-none-2026-12-09-r1): the label Q4 is the scorer's, but no setting reproduces the papers. The S1/S2 bar adopted after acceptance takes the captions' requirement that activity past the line's end stays below the output threshold, and not their requirements that the line's cells fire above threshold and that above-threshold activity forms between Fig 5's segments (R&G 2001, T3 chunk 569150f5). W- x0.2 fails both: its Fig 4 line cells read about 0.18 and its Fig 5 gap cells about 0.10 (tables under \"Record gaps\"). Under RDR-097's bar no setting is admitted and the outcome is Q5. Read the result as not found; nothing should be built on W- x0.2.\n\n");

        sb.append("Rule. The RDR closes with the first outcome that applies (Implementation Plan, Phase 2: Confirmation and outcome). Whether each setting reaches each outcome, from the scorer:\n");
        sb.append(f("  %-22s %-9s %-5s %-5s %-5s %-5s %-5s%n", "setting", "support", "Q1", "Q1r", "Q2", "Q3", "Q4"));
        for (var c : cases) {
            var r = Rdr098Scorer.reaches(c.score(), c.support(), baseline, closing.q4Counts10000Loss());
            sb.append(f("  %-22s %-9s %-5s %-5s %-5s %-5s %-5s%n", c.label(), c.support(), r.get(Rdr098Scorer.Q.Q1), r.get(Rdr098Scorer.Q.Q1R), r.get(Rdr098Scorer.Q.Q2), r.get(Rdr098Scorer.Q.Q3), r.get(Rdr098Scorer.Q.Q4)));
        }
        sb.append("Q1, Q1r and Q2 need S1, S2, R1, R2, G4(a), G5(a) and G5(b) and the guard (Q1 at the robust tier, Q1r and Q2 at the rest tier, Q2 for a setting outside the papers). Q3 needs S1, S2, R1, R2 and the guard, with not all of G4(a),\n");
        sb.append("G5(a) and G5(b). Q4 needs some setting with S1 and S2 met at the rest tier on both figures with stable end states, and no Q1 to Q3. The guard is G1, G2 and G3 as the printed model meets them from rest (RDR-097\n");
        sb.append("scores/p0-step0-printed.txt): G1, G2 and G3 at the rest tier.\n\n");

        for (var c : cases) {
            if (!admittedLabels.contains(c.label())) continue;
            var s = c.score();
            sb.append("Reading of the admitted setting ").append(c.label()).append(" (support class ").append(c.support()).append(") against each outcome:\n");
            sb.append("  S1, S2, R1 and R2 at the rest tier: met on both figures with every read end state stable at 3000 units, and the Fig 4 and Fig 5 rest end states stable at 10000 units (").append(tiers(s, Measure.S1)).append("; ")
              .append(tiers(s, Measure.S2)).append("; ").append(tiers(s, Measure.R1)).append("; ").append(tiers(s, Measure.R2)).append(").\n");
            sb.append("  Q1 (robust tier): no. S1, S2, R1 and R2 are not met at the robust tier, because the probe starts spread (FIG4 starts 1 to 3 V1 ").append(peakLine(s, Measure.S1, "FIG4", Start.START1)).append(", ")
              .append(peakLine(s, Measure.S1, "FIG4", Start.START2)).append(", ").append(peakLine(s, Measure.S1, "FIG4", Start.START3)).append(" against 0.2).\n");
            sb.append("  Q1r and Q2 (rest tier, all seven measures): no. G4(a), G5(a) and G5(b) at rest are ").append(num(part(s, Measure.G4A, "FIG4", Start.REST).value())).append(", ").append(num(part(s, Measure.G5A, "FIG5", Start.REST).value()))
              .append(" and ").append(num(part(s, Measure.G5B, "FIG5", Start.REST).value())).append(", against 0.057, 0.072 and 0.077; the modulation check at 0.02 is met, so they are read, and they miss. Q2 also needs support class outside, and this setting is ")
              .append(c.support()).append(".\n");
            sb.append("  Q3 (S1, S2, R1, R2 and the guard, not all three attention measures): no, on the guard. G1 (Fig 1b, low contrast, with flankers above without at cells 17 and 18) is ").append(num(part(s, Measure.G1, "FIG1_LOW_FLANKERS", Start.REST).value()))
              .append(" from rest, where the printed model's is ").append(num(baselineValue(baseline))).append(" (RDR-097 scores/p0-step0-printed.txt); G2 and G3 hold. The rest-tier guard is broken, and the RDR names this case under Q4.\n");
            sb.append("  No other setting meets R1 and R2 at the rest tier, so none reaches Q3, and no setting outside the papers meets the seven measures, so none reaches Q2.\n");
            sb.append("  Q4: every setting listed below meets S1 and S2 at the rest tier on both figures with stable end states, and none reaches Q1 to Q3.\n\n");
        }

        boolean needed = cases.stream().filter(c -> admittedLabels.contains(c.label()))
                              .anyMatch(c -> !Rdr098Scorer.reaches(c.score(), c.support(), baseline, true).equals(Rdr098Scorer.reaches(c.score(), c.support(), baseline, false)));
        sb.append("The 10000-unit rule. Q4_COUNTS_10000_UNIT_LOSS is true (ask rdr098-q4-10000, answered 2026-12-09, option 1, recorded on bead ART-uqjn). The reading was ").append(needed ? "needed" : "not needed").append(": ")
          .append("both 10000-unit checks of the admitted setting's rest end states read STABLE, the confirmed layer equals the stable layer on every measure at both tiers, and the outcome is the same under either reading (")
          .append(Rdr098Scorer.close(closingSettings(cases), baseline, true).outcome()).append(" with it, ").append(Rdr098Scorer.close(closingSettings(cases), baseline, false).outcome()).append(" without).\n\n");

        sb.append("Q4 record: each setting, why it did not reach Q1 to Q3.\n\n");
        for (var c : cases) settingBlock(sb, c, closing, recheck, baseline, admittedLabels.contains(c.label()));

        sb.append("Attention peak: the printed 0.02 for every run. Kernel reading CENTRE.\n\n");
        sb.append("Fig 1c is a level miss, reported and not targeted. Its values:\n");
        for (var c : cases) {
            if (!admittedLabels.contains(c.label())) continue;
            sb.append(fig1c(c.label(), Records.disk(Rdr098Phase2.ROOT, c.label())));
        }
        sb.append(fig1c("the printed model", Rdr097Baseline.combined(Rdr097Baseline.imported(), Rdr097Runner.ROOT, Rdr097Phase0.STEP0)));
        sb.append("No other setting has a Fig 1 record, so Fig 1c's values for them are not known.\n\n");

        sb.append("Phase 0 steps 2 to 5 (the committed files):\n");
        var verdicts = recheck.values();
        sb.append("  step 2 (docs/laminart/rdr-098/phase0/recheck/recheck.tsv): ").append(verdicts.size()).append(" verdicts at 3000 units, ").append(verdicts.stream().filter(x -> x == Verdict.STABLE).count()).append(" STABLE, ")
          .append(verdicts.stream().filter(x -> x == Verdict.UNSTABLE).count()).append(" UNSTABLE, ").append(verdicts.stream().filter(x -> x == Verdict.UNDECIDED).count()).append(" UNDECIDED.\n");
        for (String l : lines(ROOT.resolve("phase0", "attention", "step3-blank.txt"), x -> x.startsWith("run:") || x.startsWith("largest") || x.startsWith("modulation check (") || x.startsWith("stability check"))) {
            sb.append("  step 3 (phase0/attention/step3-blank.txt): ").append(l).append('\n');
        }
        for (String l : lines(ROOT.resolve("phase0", "attention", "step4-summary.txt"), x -> x.startsWith("attention") || x.startsWith("mid-line") || x.startsWith("line mean"))) {
            sb.append("  step 4 (phase0/attention/step4-summary.txt): ").append(l).append('\n');
        }
        sb.append("  step 5 (phase0/rescore/summary.txt), S1 and S2 under the new bar from saved end states:\n");
        for (String l : lines(ROOT.resolve("phase0", "rescore", "summary.txt"), x -> x.startsWith("setting ") || ((x.startsWith("printed ") || x.startsWith("p2-")) && x.contains("stable/")))) sb.append("    ").append(l).append('\n');
        sb.append('\n');

        sb.append("Stage R's robust-tier S1 and S2 (report only; phase1/runs/<setting>/stage-r.txt):\n");
        for (var c : cases) {
            if (c.p1() == null || admittedLabels.contains(c.label())) continue;
            Path file = Rdr098Phase2.PHASE1_ROOT.resolve(c.label(), "stage-r.txt");
            if (!Files.exists(file)) continue;
            sb.append("  ").append(c.label()).append(":\n");
            for (String l : lines(file, x -> x.startsWith("S1:") || x.startsWith("S2:") || x.matches("(FIG4 start[123]|FIG5 start1): .*"))) {
                sb.append(l.startsWith("S") ? "    " : "      ").append(l.startsWith("S") ? l : l.replace("largest layer 2/3 z at cells 47 to 51 ", "z ")).append('\n');
            }
        }
        sb.append("  p1-wminus-0.2 reached Stage B, which has no Stage R; its probe starts are in phase2/scores/p1-wminus-0.2.txt.\n\n");

        sb.append("Layer-6-only diagnostic (Phase 1 step 4, report only, support class outside; phase1/runs/p1-l6only-*/FIG4_ATT_OFF.l6only.report.txt):\n");
        for (String label : List.of("p1-l6only-wminus-1.0-v21-0.0", "p1-l6only-wminus-0.25-v21-0.0", "p1-l6only-wminus-0.2-v21-0.0")) {
            sb.append("  ").append(label).append(":\n");
            for (String l : lines(Rdr098Phase2.PHASE1_ROOT.resolve(label, "FIG4_ATT_OFF.l6only.report.txt"), x -> x.startsWith("setting ") || x.startsWith("run:") || x.startsWith("V1 layer"))) sb.append("    ").append(l).append('\n');
        }
        sb.append('\n');
        sb.append(Rdr098OutcomeGaps.text(cases, baseline, admittedLabels.get(0)));
        sb.append("Nothing is adopted into the kit.\n");
        return sb.toString();
    }

    private static List<Rdr098Scorer.Setting> closingSettings(List<Case> cases) {
        return cases.stream().map(c -> new Rdr098Scorer.Setting(c.label(), c.support(), c.score())).toList();
    }

    /** Writes {@code outcome.txt}. */
    static void writeOutcome(Path file, Closing closing, List<Case> cases, Rdr098Scorer.GuardBaseline baseline) {
        Rdr098Phase0Report.write(file.getParent(), file.getFileName().toString(), outcomeText(closing, cases, baseline));
    }
}
