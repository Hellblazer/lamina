// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Stim;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Measure;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Tri;
import com.hellblazer.lamina.cortical.laminart.Rdr097Runner.Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Records;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Tier;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.Score;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.Support;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.Verdicts;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Copy;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Verdict;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * RDR-098 Phase 1's run configuration (ART-3kvd.2.1, .2.10, .2.11): the settings table with each setting's support class, the
 * Stage A, Stage B and Stage R runs with their stability checks and records, and the layer-6-only diagnostic of step 4.
 * Design of record: RDR-098, Implementation Plan, Phase 1. {@link Rdr098Phase1Runs} (slow) makes the runs;
 * {@link Rdr098Phase1Test} runs the plumbing on capped runs and the routing on synthetic scores.
 *
 * <p>Every run is the printed circuit with the factors a setting names, the CENTRE kernel reading, attention peak 0.02 for
 * Figs 4 and 5 (0 for the two attention-off stimuli), under {@link Spec#RDR096}; {@link Rdr097Runner} makes it and writes its
 * {@link Rdr097Record} and end state under {@code docs/laminart/rdr-098/phase1/runs/<setting>/}. A check record
 * ({@link Check}, {@code <run>.fp64-check.txt}) sits beside each run. A run or a check whose record is on disk is not made
 * again.
 *
 * <p>Routing, per setting ({@link #screen}): Stage A (FIG4 and FIG5 from rest, with a check each); then, read from
 * {@link Rdr098Scorer} on what is on disk, Stage B when the setting meets S1, S2, R1 and R2 at the rest tier on both figures
 * with both Stage A end states stable ({@link Rdr098Scorer#stageB}), else Stage R when it meets S1 and S2 at the rest tier
 * with stable end states and so does not reach Stage B, else nothing. Stage R is report only: its robust-tier S1 and S2 are
 * written to {@code stage-r.txt}, and no outcome rule reads them (the scorer is never given Stage R as a criterion; the test
 * {@code stageRRecordsChangeNeitherAdmissionNorAnyOutcome} pins that).
 *
 * <p>A run that ends not converged has no end state at the stop rate: its check is recorded as {@link Reading#NOT_CONVERGED}
 * (not stable; {@link Rdr098Scorer} reads S1 and S2 from it as not met) and nothing is thrown, where
 * {@link Rdr098Saved.Case#loaded} would throw. A converged run is continued at its record's own final dt: the run's step, or the
 * step a stiffness halving left it with ({@link #checkDt}); the check record prints that dt.
 */
final class Rdr098Phase1 {

    private Rdr098Phase1() {}

    static final double PEAK = Rdr097Phase2.PEAK;

    static final Path ROOT = Path.of("docs", "laminart", "rdr-098", "phase1", "runs");

    static final Stim FIG4 = Rdr097Phase2.FIG4, FIG5 = Rdr097Phase2.FIG5, FIG4_OFF = Rdr097Phase2.FIG4_OFF, FIG5_OFF = Rdr097Phase2.FIG5_OFF;

    // ---------------------------------------------------------------- the settings table

    /** When a setting runs: always, or only if its parent (an earlier setting of the table) reads as the gate says. */
    enum Gate {
        ALWAYS,
        /** Step 2 (c) and (d): the parent meets S1 and S2 at the rest tier (with stable end states, as every measure is read). */
        PARENT_MEETS_S1_S2,
        /** Step 3: the parent meets S1 and S2 at the rest tier and misses R1, R2 or both. */
        PARENT_MEETS_S1_S2_MISSES_R;

        boolean allows(Score parent) { return reading(parent) == Tri.YES; }

        /**
         * YES when the parent opens the gate, NO when its records are there and it does not, UNKNOWN when it was not run or a
         * record the reading needs is absent or undecided (a parent with no score is UNKNOWN).
         */
        Tri reading(Score parent) {
            if (this == ALWAYS) return Tri.YES;
            if (parent == null) return Tri.UNKNOWN;
            var st = parent.stable();
            Tri s12 = st.tier(Measure.S1, Tier.REST).and(st.tier(Measure.S2, Tier.REST));
            if (this == PARENT_MEETS_S1_S2) return s12;
            // a miss is a definite no on R1 or R2; a record not on disk is not a miss
            if (s12 != Tri.YES) return s12;
            return switch (st.tier(Measure.R1, Tier.REST).and(st.tier(Measure.R2, Tier.REST))) {
                case NO -> Tri.YES;
                case YES -> Tri.NO;
                case UNKNOWN -> Tri.UNKNOWN;
            };
        }
    }

    /**
     * One setting of the table: its step, label (the records' directory), the factors it names, its support class, the
     * setting that gates it ({@code parent}, a label, or null) and the runner setting that builds its circuit.
     */
    record P1Setting(int step, String label, Params params, Options options, String parent, Gate gate, String text, Setting setting) {

        static P1Setting of(int step, String label, Params params, Options options, String parent, Gate gate, String text) {
            return new P1Setting(step, label, params, options, parent, gate, text, Setting.of(label, params, options, 0));
        }

        Support support() { return Rdr098Scorer.support(params, options); }

        P1Setting withSetting(Setting s) { return new P1Setting(step, label, params, options, parent, gate, text, s); }
    }

    /** Step 1's W- scales: the text's 0.2 and 0.25, with 0.15 and 0.5 as brackets. */
    static final double[] STEP1_SCALES = {.15, .2, .25, .5};

    /** Step 2's V2 T+ (the text's "exactly the same" reading, printed), V1 T+ scale of (a) and H_V1 scale of (b). */
    static final double STEP2_V2_T_PLUS = 1.0, STEP2_A_V1_T_PLUS = 1.25, STEP2_B_H_V1 = .7;

    static String step1Label(double scale) { return "p1-wminus-" + scale; }

    static final String A = "p1-a-v1tplus-1.25", B = "p1-b-hv1-0.7", C = "p1-c-v1tplus-1.25-symw", D = "p1-d-hv1-0.7-symw";

    static List<P1Setting> step1() {
        var l = new ArrayList<P1Setting>();
        for (double w : STEP1_SCALES) l.add(P1Setting.of(1, step1Label(w), Params.PRINTED, Options.OFF.withWMinusScale(w), null, Gate.ALWAYS, "W- scale " + w));
        return List.copyOf(l);
    }

    static List<P1Setting> step2() {
        var v2 = Params.PRINTED.withTPlusV2Scale(STEP2_V2_T_PLUS);
        var a = Options.OFF.withTPlusV1Scale(STEP2_A_V1_T_PLUS);
        var b = Options.OFF.withHV1Scale(STEP2_B_H_V1);
        return List.of(P1Setting.of(2, A, v2, a, null, Gate.ALWAYS, "(a) V2 T+ 1.0, V1 T+ 1.25"),
                       P1Setting.of(2, B, v2, b, null, Gate.ALWAYS, "(b) V2 T+ 1.0, H_V1 0.7"),
                       P1Setting.of(2, C, v2, a.withSymmetrisedW(true), A, Gate.PARENT_MEETS_S1_S2, "(c) (a) with symmetrised W"),
                       P1Setting.of(2, D, v2, b.withSymmetrisedW(true), B, Gate.PARENT_MEETS_S1_S2, "(d) (b) with symmetrised W"));
    }

    static String step3Label(double scale) { return "p1-symw-wminus-" + scale; }

    static List<P1Setting> step3() {
        var l = new ArrayList<P1Setting>();
        for (double w : STEP1_SCALES) {
            l.add(P1Setting.of(3, step3Label(w), Params.PRINTED, Options.OFF.withWMinusScale(w).withSymmetrisedW(true), step1Label(w),
                               Gate.PARENT_MEETS_S1_S2_MISSES_R, "W- scale " + w + " with symmetrised W"));
        }
        return List.copyOf(l);
    }

    /** The table in run order: parents before the settings they gate. */
    static List<P1Setting> all() {
        var l = new ArrayList<P1Setting>();
        l.addAll(step1());
        l.addAll(step2());
        l.addAll(step3());
        return List.copyOf(l);
    }

    static P1Setting byLabel(String label) {
        for (var s : all()) if (s.label().equals(label)) return s;
        throw new IllegalArgumentException("no Phase 1 setting " + label);
    }

    // ---------------------------------------------------------------- the runs of each stage

    /** One run: a stimulus and a start; the peak it runs at is {@link Rdr097Runner#effectivePeak}. */
    record Job(Stim stim, Start start) {
        double peak() { return Rdr097Runner.effectivePeak(stim, PEAK); }

        String id() { return stim.name() + "/" + start.id(); }
    }

    /** Stage A: FIG4 and FIG5 with attention on, from rest (2 runs). */
    static List<Job> stageA() { return List.of(new Job(FIG4, Start.REST), new Job(FIG5, Start.REST)); }

    /** Stage R: FIG4 from starts 1 to 3 and FIG5 from start 1, RDR-097's counting starts for these figures (4 runs). */
    static List<Job> stageR() {
        return List.of(new Job(FIG4, Start.START1), new Job(FIG4, Start.START2), new Job(FIG4, Start.START3), new Job(FIG5, Start.START1));
    }

    /** Stage B: FIG4_ATT_OFF and FIG5_ATT_OFF from rest, and all four stimuli from starts 1 to 3 (14 runs). */
    static List<Job> stageB() {
        var l = new ArrayList<Job>();
        l.add(new Job(FIG4_OFF, Start.REST));
        l.add(new Job(FIG5_OFF, Start.REST));
        for (Stim stim : Rdr097Phase2.STIMS) for (Start s : new Start[] {Start.START1, Start.START2, Start.START3}) l.add(new Job(stim, s));
        return List.copyOf(l);
    }

    // ---------------------------------------------------------------- routing

    enum Next {
        /** A record the decision reads is not on disk. */
        PENDING,
        /** S1 and S2 are not met at the rest tier with stable end states: nothing more runs. */
        NONE,
        STAGE_B,
        STAGE_R
    }

    /** Where a setting goes after Stage A, from its score on what is on disk. */
    static Next next(Score s) {
        Tri b = Rdr098Scorer.stageB(s);
        if (b == Tri.YES) return Next.STAGE_B;
        Tri s12 = s.stable().tier(Measure.S1, Tier.REST).and(s.stable().tier(Measure.S2, Tier.REST));
        if (s12 == Tri.NO) return Next.NONE;
        // the gate's NO is final only once S1 and S2 are read: with either unknown, a record the decision reads is still to come
        return b == Tri.NO && s12 == Tri.YES ? Next.STAGE_R : Next.PENDING;
    }

    /** What a driver made new in one call: runs and checks that were not on disk already. */
    record Made(int runs, int checks) {}

    /** Makes jobs and reads a setting back; {@link Disk} does it on disk, a test's driver records the calls. */
    interface Driver {
        /** Makes the runs of {@code jobs} and a check beside each, skipping what is on disk; {@code stage} is "A", "B" or "R". */
        Made make(P1Setting s, String stage, List<Job> jobs);

        /** The setting's score from what is on disk. */
        Score score(P1Setting s);

        /** The check record of one run of the setting, or null when none is on disk. */
        Check check(P1Setting s, Job job);

        /** Writes a record file of the setting. */
        void write(P1Setting s, String file, String text);
    }

    /**
     * What {@link #screen} did with one setting. {@code reason} is empty unless the setting was gated out; then it says whether
     * the parent was not run or lacks records (the gate is unread) or ran and did not open the gate.
     */
    record Screened(P1Setting setting, boolean gated, Next next, List<String> stages, Score score, String reason) {}

    /**
     * One setting through Stage A and then Stage B or Stage R. {@code gated} is true when its parent's reading kept it
     * from running at all (nothing is made; the parent is scored from disk, so a parent that was never run gates it out).
     */
    static Screened screen(P1Setting s, Driver d) {
        if (s.parent() != null) {
            var parent = byLabelOrThis(s);
            var parentScore = d.score(parent);
            var reading = s.gate().reading(parentScore);
            if (reading != Tri.YES) return new Screened(s, true, Next.NONE, List.of(), null, gateReason(s, parentScore, reading));
        }
        var stages = new ArrayList<String>();
        d.make(s, "A", stageA());
        stages.add("A");
        var score = d.score(s);
        Next next = next(score);
        switch (next) {
            case STAGE_B -> {
                d.make(s, "B", stageB());
                stages.add("B");
                score = d.score(s);
            }
            case STAGE_R -> {
                d.make(s, "R", stageR());
                stages.add("R");
                score = d.score(s);
                d.write(s, "stage-r.txt", stageRText(s, score));
            }
            default -> { }
        }
        var checks = new ArrayList<String>();
        for (var job : stageA()) checks.add(checkLine(job, d.check(s, job)));
        d.write(s, "screen.txt", screenText(s, next, stages, score, checks));
        return new Screened(s, false, next, List.copyOf(stages), score, "");
    }

    private static P1Setting byLabelOrThis(P1Setting s) { return byLabel(s.parent()); }

    /** Why a setting did not run: its parent's reading was unread (not run, records absent or undecided) or definite and closed. */
    static String gateReason(P1Setting s, Score parentScore, Tri reading) {
        String parent = s.parent();
        if (parentScore == null) return "parent " + parent + " not run: no score";
        return reading == Tri.UNKNOWN
               ? "parent " + parent + " not run or its records are absent or undecided: the gate (" + s.gate() + ") reads UNKNOWN at the rest tier"
               : "parent " + parent + " ran and did not open the gate (" + s.gate() + ")";
    }

    /** One Stage A check as screen.txt lists it: its reading, the scorer's verdict and the dt and length it was continued at, or that none is on disk. */
    static String checkLine(Job job, Check c) {
        if (c == null) return "Stage A check " + job.id() + ": no check record on disk";
        return "Stage A check " + job.id() + ": " + c.reading() + ", verdict " + c.verdict() + ", dt " + c.dt() + ", time " + c.time();
    }

    static String screenText(P1Setting s, Next next, List<String> stages, Score score, List<String> checks) {
        var st = score.stable();
        var sb = new StringBuilder();
        sb.append("RDR-098 Phase 1 screen: ").append(s.label()).append(" (").append(s.text()).append(")\n");
        sb.append("support class: ").append(s.support()).append('\n');
        sb.append("params ").append(s.params()).append(" options ").append(s.options()).append('\n');
        sb.append("stages made: ").append(String.join(", ", stages)).append("; routed to ").append(next).append('\n');
        for (String c : checks) sb.append(c).append('\n');
        for (Measure m : List.of(Measure.S1, Measure.S2, Measure.R1, Measure.R2)) {
            sb.append(m).append(" at the rest tier (stable end states): ").append(st.tier(m, Tier.REST)).append('\n');
        }
        sb.append("Stage B gate: ").append(Rdr098Scorer.stageB(score)).append('\n');
        sb.append("admitted (3000 units): ").append(Rdr098Scorer.admitted(score)).append('\n');
        sb.append("Q4 candidate (S1 and S2 met at rest, not admitted): ").append(Rdr098Scorer.q4Candidate(score)).append('\n');
        return sb.toString();
    }

    /** Stage R's report: the robust-tier S1 and S2 and the values behind them, per figure and start. Report only. */
    static String stageRText(P1Setting s, Score score) {
        var st = score.stable();
        var sb = new StringBuilder();
        sb.append("RDR-098 Phase 1 Stage R: ").append(s.label()).append(" (").append(s.text()).append(")\n");
        sb.append("support class: ").append(s.support()).append('\n');
        sb.append("FIG4 starts 1 to 3 and FIG5 start 1, each end state checked for stability (3000 units); a run that did not converge or a verdict other than stable reads as not met.\n");
        for (Measure m : List.of(Measure.S1, Measure.S2)) {
            sb.append(m).append(": rest tier ").append(st.tier(m, Tier.REST)).append(", robust tier ").append(st.tier(m, Tier.ROBUST)).append('\n');
            for (var part : st.measures().get(m).parts()) {
                for (Start start : Start.values()) {
                    var sc = part.starts().get(start);
                    sb.append(String.format(Locale.ROOT, "  %s %s: %s, largest layer 2/3 z at cells 47 to 51 %s%n", part.criterion().stims().get(0), start.id(), sc.met(), sc.value()));
                }
            }
        }
        sb.append("Report only: no outcome rule reads Stage R (Q1 to Q5 and admission are read from the rest tier and the robust tier of the scorer, which this record does not enter).\n");
        return sb.toString();
    }

    // ---------------------------------------------------------------- the check record

    /** What a check record says. {@link #NOT_CONVERGED} is not a verdict of the check: no check ran. */
    enum Reading { STABLE, UNSTABLE, UNDECIDED, NOT_CONVERGED }

    /**
     * The stability check of one run's end state, or why none was made. {@code time} and {@code dt} are the continuation's (NaN
     * where no check ran).
     */
    record Check(String setting, String stim, Start start, double peak, Reading reading, String reason, double time, double dt,
                 double d1Start, double d1End, double d2Start, double d2End, double rStart, double rEnd, double dropped1, double dropped2) {

        /** The scorer's verdict: stable or unstable as read; undecided for every other reading, which counts as not met. */
        Verdict verdict() {
            return switch (reading) {
                case STABLE -> Verdict.STABLE;
                case UNSTABLE -> Verdict.UNSTABLE;
                case UNDECIDED, NOT_CONVERGED -> Verdict.UNDECIDED;
            };
        }

        static Check of(String setting, Job job, Rdr098Stability.Result r) {
            var reading = Reading.valueOf(r.verdict().name());
            return new Check(setting, job.stim().name(), job.start(), job.peak(), reading, r.reason(), r.time(), r.dt(), r.d1Start(), r.d1End(),
                             r.d2Start(), r.d2End(), r.rStart(), r.rEnd(), r.dropped1(), r.dropped2());
        }

        static Check none(String setting, Job job, Reading reading, String reason, double time) {
            double nan = Double.NaN;
            return new Check(setting, job.stim().name(), job.start(), job.peak(), reading, reason, time, nan, nan, nan, nan, nan, nan, nan, nan, nan);
        }

        String text() {
            return "# rdr098 check v1\n" + "setting=" + setting + "\nstim=" + stim + "\nstart=" + start.id() + "\npeak=" + peak + "\nreading=" + reading
                   + "\nreason=" + reason.replace('\n', ' ') + "\ntime=" + time + "\ndt=" + dt + "\nd1Start=" + d1Start + "\nd1End=" + d1End
                   + "\nd2Start=" + d2Start + "\nd2End=" + d2End + "\nrStart=" + rStart + "\nrEnd=" + rEnd + "\ndropped1=" + dropped1
                   + "\ndropped2=" + dropped2 + "\n";
        }

        static Check parse(String text) {
            var kv = new HashMap<String, String>();
            for (String line : text.split("\n")) {
                int i = line.indexOf('=');
                if (!line.startsWith("#") && i > 0) kv.put(line.substring(0, i), line.substring(i + 1));
            }
            Function<String, String> get = k -> {
                var v = kv.get(k);
                if (v == null) throw new IllegalArgumentException("the check record has no " + k + " line");
                return v;
            };
            Function<String, Double> num = k -> Double.parseDouble(get.apply(k));
            return new Check(get.apply("setting"), get.apply("stim"), Start.parse(get.apply("start")), num.apply("peak"), Reading.valueOf(get.apply("reading")),
                             get.apply("reason"), num.apply("time"), num.apply("dt"), num.apply("d1Start"), num.apply("d1End"), num.apply("d2Start"),
                             num.apply("d2End"), num.apply("rStart"), num.apply("rEnd"), num.apply("dropped1"), num.apply("dropped2"));
        }
    }

    static Path checkFile(Path root, String setting, String stim, double peak, Start start) {
        return Rdr097Record.dir(root, setting).resolve(Rdr097Record.base(stim, peak, start) + ".fp64-check.txt");
    }

    static Path checkFile(Path root, String setting, Job job) { return checkFile(root, setting, job.stim().name(), job.peak(), job.start()); }

    static Check readCheck(Path file) {
        try {
            return Check.parse(Files.readString(file, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The scorer's verdict lookup over the check records under {@code root}: null where none is on disk. */
    static Verdicts verdicts(Path root, String setting) {
        return (stim, start, peak) -> {
            Path f = checkFile(root, setting, stim, peak, start);
            return Files.exists(f) ? readCheck(f).verdict() : null;
        };
    }

    /** The setting's score from the records, end states and check records under {@code root}. */
    static Score score(P1Setting s, Path root) {
        return Rdr098Scorer.score(Records.disk(root, s.label()), Rdr098Spread.rdr097(s.setting(), root), verdicts(root, s.label()), s.label(), PEAK);
    }

    /**
     * The dt a converged run's end state is continued at: the record's own final dt. A run with no halving is continued at the
     * run's step ({@link Rdr098Stability#continuationDt}); one with {@code halvings} stiffness halvings ended at the run's step
     * halved that many times, which the record's dt must be, and is continued at that. Any other dt is another run's record and
     * is refused.
     */
    static double checkDt(double recordDt, int halvings) {
        if (halvings == 0) return Rdr098Stability.continuationDt(recordDt, 0);
        if (halvings < 0 || (float) (recordDt * Math.pow(2, halvings)) != LaminartGateRuns.DT) {
            throw new IllegalStateException("the record's dt " + recordDt + " with " + halvings + " halvings is not the run's dt " + Rdr098Stability.RUN_DT + " halved that often");
        }
        return recordDt;
    }

    /**
     * The check of a run's end state, {@code time} units at the run's dt, written beside the run; a check on disk is read back
     * (and must be of the same length: a longer or shorter one is another check, not a skip). The run must be on disk.
     */
    static Check check(Setting setting, Job job, Path root, double time) {
        return check(setting, job, root, checkFile(root, setting.label(), job), time);
    }

    /**
     * {@link #check(Setting, Job, Path, double)} with the run read from {@code runs} and the check record at {@code file}, which
     * need not be beside it (Phase 2 reads a Phase 1 end state and keeps its 10000-unit check in its own records).
     */
    static Check check(Setting setting, Job job, Path runs, Path file, double time) {
        if (Files.exists(file)) {
            var on = readCheck(file);
            boolean ran = on.reading() != Reading.NOT_CONVERGED;
            if (ran && on.time() != time) {
                throw new IllegalStateException("the check " + file + " was made over " + on.time() + " units, not " + time + "; remove it or run with that length");
            }
            return on;
        }
        var rec = Rdr097Record.find(runs, setting.label(), job.stim().name(), job.peak(), job.start());
        if (rec == null) throw new IllegalStateException("no run record for " + setting.label() + "/" + job.id() + " under " + runs);
        Check c;
        if (!rec.converged()) {
            c = Check.none(setting.label(), job, Reading.NOT_CONVERGED, "the run ended " + rec.outcome() + ": it has no end state at the stop rate, so it is not stable and meets no measure", time);
        } else {
            double dt = checkDt(rec.dt(), rec.halvings());
            var eq = Rdr098Spread.loadRdr097(setting, job.stim(), job.peak(), job.start(), runs);
            eq.loadState(eq); // C, x and y from the saved m, z and s
            Supplier<LaminartEquations> blank = () -> setting.circuit().build(job.stim(), job.peak());
            var r = Rdr098Stability.check(new Copy(eq, blank, Rdr098Stability.mirrored(job.stim().name())), time, dt);
            c = Check.of(setting.label(), job, r);
        }
        Rdr096Step0.writeAtomic(file, c.text().getBytes(StandardCharsets.UTF_8));
        return c;
    }

    // ---------------------------------------------------------------- the driver on disk

    /** The driver that makes runs and checks under {@code root}, on up to {@code threads} threads, with {@code time} units per check. */
    static final class Disk implements Driver {
        private final Path root;
        private final Spec spec;
        private final int threads;
        private final double time;

        Disk(Path root, Spec spec, int threads, double time) {
            this.root = root;
            this.spec = spec;
            this.threads = threads;
            this.time = time;
        }

        @Override public Made make(P1Setting s, String stage, List<Job> jobs) {
            var tasks = new ArrayList<Callable<int[]>>();
            int n = jobs.size();
            var count = new java.util.concurrent.atomic.AtomicInteger();
            for (Job job : jobs) {
                tasks.add(() -> {
                    var done = Rdr097Runner.runOne(s.setting(), job.stim(), job.start(), PEAK, root, spec);
                    boolean hadCheck = Files.exists(checkFile(root, s.label(), job));
                    var c = Rdr098Phase1.check(s.setting(), job, root, time);
                    System.out.println("[" + count.incrementAndGet() + "/" + n + "] " + s.label() + " stage " + stage + " " + job.id() + " " + done.record().outcome()
                                       + String.format(Locale.ROOT, " t %.1f", done.record().t()) + (done.skipped() ? " (run on disk)" : "") + ", check " + c.reading()
                                       + (hadCheck ? " (on disk)" : ""));
                    return new int[] {done.skipped() ? 0 : 1, hadCheck ? 0 : 1};
                });
            }
            int runs = 0, checks = 0;
            for (int[] m : Rdr096BistabilityProbe.parallel(tasks, threads)) {
                runs += m[0];
                checks += m[1];
            }
            return new Made(runs, checks);
        }

        @Override public Score score(P1Setting s) { return Rdr098Phase1.score(s, root); }

        @Override public Check check(P1Setting s, Job job) {
            Path f = checkFile(root, s.label(), job);
            return Files.exists(f) ? readCheck(f) : null;
        }

        @Override public void write(P1Setting s, String file, String text) {
            Rdr096Step0.writeAtomic(Rdr097Record.dir(root, s.label()).resolve(file), text.getBytes(StandardCharsets.UTF_8));
        }
    }

    // ---------------------------------------------------------------- step 4: the layer-6-only diagnostic

    /** Step 4's V21: 0, V2 feedback into V1 off, because G&R 2000 is a V1-only model and V2 feedback would confound the reading. A parameter of the diagnostic, so its record states it. */
    static final double DIAG_V21 = 0;

    /** Step 4's W- scales: the printed 1, and the text's 0.25 and 0.2. */
    static final double[] DIAG_SCALES = {1, .25, .2};

    static String diagnosticLabel(double wMinusScale, double v21) { return "p1-l6only-wminus-" + wMinusScale + "-v21-" + v21; }

    /** The support class of the diagnostic's setting: the layer-4 switch is not a printed factor, so it is outside whatever the scale. */
    static Support diagnosticSupport(double wMinusScale, double v21) {
        return Rdr098Scorer.support(Params.PRINTED.withV21(v21), Options.OFF.withWMinusScale(wMinusScale).withLayer4NoBottomUp(true));
    }

    /** Printed circuit but V21 = {@code v21}, W- scale {@code wMinusScale}, and V1's bottom-up term removed from eq 18 (kept in eq 15). */
    static Setting diagnosticSetting(double wMinusScale, double v21) {
        return Setting.of(diagnosticLabel(wMinusScale, v21), Params.PRINTED.withV21(v21),
                          Options.OFF.withWMinusScale(wMinusScale).withLayer4NoBottomUp(true), 0);
    }

    /** One diagnostic run: the run record and the report text. */
    record Diagnostic(Rdr097Record record, boolean skipped, String report, String table) {}

    /**
     * Refuses a capped run ({@code cap} non-null) or a V21 other than {@link #DIAG_V21} unless the records go to a directory
     * other than {@link #ROOT} ({@code dir}, the -D value or null): a capped run is not an end state and another V21 is another
     * reading, and neither may land in the decision records.
     */
    static void requireOwnDirectory(String cap, double v21, String dir) {
        boolean own = dir != null && !Path.of(dir).equals(ROOT);
        if (!own && (cap != null || v21 != DIAG_V21)) {
            throw new IllegalStateException("a capped run (rdr098.phase1.cap=" + cap + ") or a V21 other than " + DIAG_V21 + " (" + v21
                                            + ") would write under " + ROOT + ": set -Drdr098.phase1.dir to another directory");
        }
    }

    private static final int CELLS = Rdr097Measures.CELLS;

    /** The largest and smallest value of {@code a} over every row and plane at readout {@code cell} of the lattice. */
    static double[] cellRange(double[] a, int rows, int cols, int cell) {
        int n = rows * cols, pad = LaminartReadout.fig45Pad(cols), c = LaminartReadout.fig45Col(cell, pad);
        double mx = Double.NEGATIVE_INFINITY, mn = Double.POSITIVE_INFINITY;
        for (int k = 0; k < LaminartEquations.K; k++) {
            for (int r = 0; r < rows; r++) {
                double v = a[k * n + r * cols + c];
                if (Double.isNaN(v)) return new double[] {Double.NaN, Double.NaN};
                mx = Math.max(mx, v);
                mn = Math.min(mn, v);
            }
        }
        return new double[] {mx, mn};
    }

    /**
     * FIG4_ATT_OFF from rest on {@link #diagnosticSetting} (a record on disk is read back, not run), and V1's layer 4 y and layer
     * 2/3 z read from the saved end state: per readout cell 1 to 51 the largest and smallest y and the largest z over every row
     * and both planes (the table), and the largest y and z at cells 47 to 51 and over the line cells 6 to 43 (the report).
     * Written to {@code <label>/FIG4_ATT_OFF.report.txt} and {@code .table.tsv}. Report only; no stability check. A run that did
     * not converge is reported as such, with the values of the state it stopped in.
     */
    static Diagnostic diagnose(double wMinusScale, double v21, Path root, Spec spec) {
        var setting = diagnosticSetting(wMinusScale, v21);
        var stim = FIG4_OFF;
        var done = Rdr097Runner.runOne(setting, stim, Start.REST, 0, root, spec);
        var rec = done.record();
        var eq = Rdr098Spread.loadRdr097(setting, stim.name(), 0, Start.REST, root);
        eq.loadState(eq); // y (and x, C) are not saved: rebuilt from the saved m, z and s, as check() does
        var table = new StringBuilder("cell\tV1 layer 4 y largest\tV1 layer 4 y smallest\tV1 layer 2/3 z largest\n");
        double[] line = {Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY}, tail = line.clone();
        for (int cell = 1; cell <= CELLS; cell++) {
            var y = cellRange(eq.v1.y, eq.rows, eq.cols, cell);
            var z = cellRange(eq.v1.z, eq.rows, eq.cols, cell);
            table.append(cell).append('\t').append(y[0]).append('\t').append(y[1]).append('\t').append(z[0]).append('\n');
            double[] mine = {y[0], -y[1], z[0]};
            if (cell >= Rdr097Measures.FIG4_LINE[0] && cell <= Rdr097Measures.FIG4_LINE[Rdr097Measures.FIG4_LINE.length - 1]) fold(line, mine);
            if (cell >= Rdr097Measures.SPREAD_FIRST) fold(tail, mine);
        }
        var yTail = Rdr098Spread.peak(eq.v1.y, eq.rows, eq.cols);
        var zTail = Rdr098Spread.peak(eq.v1.z, eq.rows, eq.cols);
        String report = String.format(Locale.ROOT,
                                      "RDR-098 Phase 1 step 4: layer-6-only diagnostic (G&R 2000 Fig 4b), FIG4_ATT_OFF from rest, V1 bottom-up term c removed from eq 18 and kept in eq 15%n"
                                      + "setting %s: W- scale %s, V21 %s (V2 feedback into V1 %s)%n"
                                      + "support class: %s%n"
                                      + "run: %s at t %.1f, dt %s, halvings %d%s%n"
                                      + "V1 layer 4 y at cells 47 to 51: largest %s (row %d, plane %s, cell %d), largest |y| %s%n"
                                      + "V1 layer 4 y over the line cells 6 to 43: largest |y| %s%n"
                                      + "V1 layer 2/3 z at cells 47 to 51: largest %s (row %d, plane %s, cell %d)%n"
                                      + "V1 layer 2/3 z over the line cells 6 to 43: largest %s%n"
                                      + "reference: G&R 2000 reports layer 4 'only slightly above zero' (a simulation, no numeric bar); the layer 2/3 bar %s is R&G 2001's output threshold%n"
                                      + "report only; the per-cell table is %s.table.tsv%n",
                                      setting.label(), wMinusScale, v21, v21 == 0 ? "off" : "on",
                                      diagnosticSupport(wMinusScale, v21),
                                      flag(rec), rec.t(), rec.dt(), rec.halvings(), done.skipped() ? " (record already on disk)" : "",
                                      yTail.z(), yTail.row(), yTail.planeName(), yTail.cell(), Math.max(tail[0], tail[1]),
                                      Math.max(line[0], line[1]),
                                      zTail.z(), zTail.row(), zTail.planeName(), zTail.cell(),
                                      line[2], Rdr098Spread.BAR, BASE);
        Rdr096Step0.writeAtomic(Rdr097Record.dir(root, setting.label()).resolve(BASE + ".table.tsv"), table.toString().getBytes(StandardCharsets.UTF_8));
        Rdr096Step0.writeAtomic(Rdr097Record.dir(root, setting.label()).resolve(BASE + ".report.txt"), report.getBytes(StandardCharsets.UTF_8));
        System.out.print(report);
        return new Diagnostic(rec, done.skipped(), report, table.toString());
    }

    private static final String BASE = "FIG4_ATT_OFF.l6only";

    private static void fold(double[] into, double[] v) {
        for (int i = 0; i < into.length; i++) into[i] = Math.max(into[i], v[i]);
    }

    private static String flag(Rdr097Record r) {
        return r.converged() ? r.outcome().name() : r.outcome() + " (not an end state at the stop rate)";
    }
}
