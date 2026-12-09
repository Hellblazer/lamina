// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Stim;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Tri;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Records;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Check;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Job;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.P1Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.Closing;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.GuardBaseline;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.Score;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.Verdicts;
import com.hellblazer.lamina.cortical.laminart.Rdr098Spread.Tails;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.function.Function;

/**
 * RDR-098 Phase 2's run configuration (ART-3kvd.3.1): for each setting Phase 1 admitted, the calibration runs Phase 1 did not make,
 * the setting's own blank run at the printed peak, a stability check on each new end state, and a longer check on the Fig 4 and
 * Fig 5 rest end states. Design of record: RDR-098, Implementation Plan, Phase 2. {@link Rdr098Phase2Runs} (slow) makes the runs;
 * {@link Rdr098Phase2Test} runs the plumbing on capped runs and the arithmetic on synthetic scores.
 *
 * <p>Runs. The calibration stimuli ({@link Rdr096Step0#CALIBRATION}, 11) from rest and probe starts 1 to 3 are 44 runs. Phase 1
 * made 16 of them (Stage A and Stage B: Figs 4 and 5 with attention on and off, from every start; {@link #phase1Jobs}), so
 * {@link #newJobs} is the other 28: Figs 1 and 3, seven stimuli at four starts. The blank run ({@link Rdr097Runner#BLANK}, from
 * rest, at the printed peak 0.02) is the setting's own modulation check. {@link #runJobs} is those 29. Each run is made by
 * {@link Rdr097Runner} as in Phase 1 and gets a 3000-unit check beside it ({@link Rdr098Phase1.Disk}); a run or check whose
 * record is on disk is not made again.
 *
 * <p>The 10000-unit check ({@link #longJobs}) applies to the attention-on Fig 4 and Fig 5 rest end states only, not to the attention-off
 * ones, and is made from the end states Phase 1 saved, so it reads them
 * from the Phase 1 records and keeps its own record under the Phase 2 root, in a file whose name carries the length
 * ({@link #checkFile}), because the 3000-unit check of the same end state is already in the Phase 1 records and a check of
 * another length is another check ({@link Rdr098Phase1#check}). It is made once per admitted setting, in addition to its 3000-unit
 * check at Phase 1, which admission was decided on.
 *
 * <p>Where the records are. Phase 1's stay where they are ({@link Rdr098Phase1#ROOT}); Phase 2 writes only under
 * {@link #ROOT}, one directory per setting under the same label. Scoring reads each job from the root that made it
 * ({@link #fromPhase1}), so no record is read from two places and no Phase 1 record is rewritten.
 *
 * <p>Outcome. {@link #score} reads a setting's records, end states, 3000-unit verdicts (the blank end state's included, which
 * the modulation check needs) and 10000-unit verdicts into {@link Rdr098Scorer#score}, whose confirmed layer withholds every
 * measure read from the Fig 4 or Fig 5 rest end state (attention on only; the attention-off end states get no 10000-unit check) that is not stable at 10000 units, and G4(a), G5(a) and G5(b) when the blank run fails
 * the modulation check; {@link #close} reads the outcome Q1 to Q5 from those scores. A run that did not converge is handled as in
 * Phase 1: its check is recorded as not converged, nothing is thrown, and no measure is met from it.
 */
final class Rdr098Phase2 {

    private Rdr098Phase2() {}

    /** The printed attention peak, as in Phase 1. */
    static final double PEAK = Rdr098Phase1.PEAK;

    /** The Fig 4 and Fig 5 rest end states' check length, in time units (RDR-098, Phase 2). */
    static final double LONG_TIME = 10000;

    static final Path ROOT = Path.of("docs", "laminart", "rdr-098", "phase2", "runs");

    /** Rest, then the probe starts 1 to 3: the start rule's counting starts. */
    static final List<Start> STARTS = Rdr097Phase2.STARTS;

    // ---------------------------------------------------------------- the runs

    /** Every calibration stimulus at every start, stimulus-major: 44 runs. */
    static List<Job> calibrationJobs() {
        var l = new ArrayList<Job>();
        for (Stim stim : Rdr096Step0.CALIBRATION) for (Start s : STARTS) l.add(new Job(stim, s));
        return List.copyOf(l);
    }

    /** The 16 runs Phase 1 made for an admitted setting: Stage A and Stage B. */
    static List<Job> phase1Jobs() {
        var l = new ArrayList<Job>(Rdr098Phase1.stageA());
        l.addAll(Rdr098Phase1.stageB());
        return List.copyOf(l);
    }

    private static String key(String stim, Start start) { return stim + "/" + start.id(); }

    private static final Set<String> PHASE1 = keys(phase1Jobs());

    private static Set<String> keys(List<Job> jobs) {
        var s = new HashSet<String>();
        for (Job j : jobs) s.add(key(j.stim().name(), j.start()));
        return Set.copyOf(s);
    }

    /** True when Phase 1 made this stimulus at this start, so its records are under the Phase 1 root. */
    static boolean fromPhase1(String stim, Start start) { return PHASE1.contains(key(stim, start)); }

    /** The 28 calibration runs Phase 1 did not make: the seven stimuli of Figs 1 and 3 at rest and starts 1 to 3. */
    static List<Job> newJobs() {
        var l = new ArrayList<Job>();
        for (Job j : calibrationJobs()) if (!fromPhase1(j.stim().name(), j.start())) l.add(j);
        return List.copyOf(l);
    }

    /** The setting's blank run: the blank stimulus from rest at the printed peak, for the modulation check. */
    static Job blankJob() { return new Job(Rdr097Runner.BLANK, Start.REST); }

    /** What Phase 2 runs for one setting, each with a 3000-unit check: the 28 new runs and the blank run. */
    static List<Job> runJobs() {
        var l = new ArrayList<Job>(newJobs());
        l.add(blankJob());
        return List.copyOf(l);
    }

    /** The end states that also get the long check: Fig 4 and Fig 5 with attention on, from rest. */
    static List<Job> longJobs() { return List.of(new Job(Rdr098Phase1.FIG4, Start.REST), new Job(Rdr098Phase1.FIG5, Start.REST)); }

    /** What a run of Phase 2 makes: runs, 3000-unit checks, 10000-unit checks. */
    record Counts(int runs, int checks, int longChecks) {}

    /** What Phase 2 makes for {@code admitted} settings: 29 runs, 29 checks and 2 long checks each. */
    static Counts counts(int admitted) { return new Counts(admitted * runJobs().size(), admitted * runJobs().size(), admitted * longJobs().size()); }

    // ---------------------------------------------------------------- the admission list

    /** The settings of Phase 1's table whose score says admitted, in the table's order, from {@code phase1Score}. */
    static List<P1Setting> admitted(Function<P1Setting, Score> phase1Score) {
        var l = new ArrayList<P1Setting>();
        for (P1Setting s : Rdr098Phase1.all()) {
            var score = phase1Score.apply(s);
            if (score != null && Rdr098Scorer.admitted(score) == Tri.YES) l.add(s);
        }
        return List.copyOf(l);
    }

    /** The admission list from the Phase 1 records, end states and checks under {@code phase1Root}: the settings Phase 2 runs for. */
    static List<P1Setting> admittedFromDisk(Path phase1Root) { return admitted(s -> Rdr098Phase1.score(s, phase1Root)); }

    /** Refuses a setting that is not on the admission list in {@code phase1Root}: Phase 2 runs for admitted settings only. */
    static void requireAdmitted(P1Setting s, Path phase1Root) {
        if (admittedFromDisk(phase1Root).stream().noneMatch(a -> a.label().equals(s.label()))) {
            throw new IllegalStateException(s.label() + " is not admitted by the Phase 1 records under " + phase1Root + ": Phase 2 does not run for it");
        }
    }

    // ---------------------------------------------------------------- the check records

    /**
     * The check record of a run for a check of {@code time} units: {@code <run>.fp64-check.txt} for the 3000 units of
     * {@link Rdr098Stability#DEFAULT_TIME} (Phase 1's name), {@code <run>.fp64-check-<time>.txt} for any other length.
     */
    static Path checkFile(Path root, String setting, Job job, double time) {
        if (time == Rdr098Stability.DEFAULT_TIME) return Rdr098Phase1.checkFile(root, setting, job);
        String len = time == Math.rint(time) ? Long.toString((long) time) : Double.toString(time);
        return Rdr097Record.dir(root, setting).resolve(Rdr097Record.base(job.stim().name(), job.peak(), job.start()) + ".fp64-check-" + len + ".txt");
    }

    /** The long check of a Fig 4 or Fig 5 rest end state: the run read from {@code phase1Root}, the record kept under {@code root}. */
    static Check longCheck(P1Setting s, Job job, Path phase1Root, Path root, double time) {
        return Rdr098Phase1.check(s.setting(), job, phase1Root, checkFile(root, s.label(), job, time), time);
    }

    /** The scorer's 10000-unit lookup over the long check records under {@code root}: null where none is on disk, which counts as not stable. */
    static Verdicts longVerdicts(Path root, String setting, double time) {
        return (stim, start, peak) -> {
            Path f = checkFile(root, setting, jobOf(stim, start, peak), time);
            return Files.exists(f) ? Rdr098Phase1.readCheck(f).verdict() : null;
        };
    }

    private static Job jobOf(String stim, Start start, double peak) {
        Stim st = stim.equals(Rdr097Runner.BLANK.name()) ? Rdr097Runner.BLANK : Rdr096Step0.stim(stim);
        if (Rdr097Runner.effectivePeak(st, PEAK) != peak) throw new IllegalArgumentException(stim + " is not run at peak " + peak);
        return new Job(st, start);
    }

    // ---------------------------------------------------------------- making them

    /** What {@link #confirm} made new: runs, 3000-unit checks and 10000-unit checks that were not on disk already. */
    record Made(int runs, int checks, int longChecks) {}

    /**
     * Phase 2 for one admitted setting: the 29 runs with their 3000-unit checks (on up to {@code threads} threads, under
     * {@code root}), then the two long checks of the Fig 4 and Fig 5 rest end states from the Phase 1 records in
     * {@code phase1Root}. Records on disk are skipped, so a call made again makes nothing. The caller has checked admission
     * ({@link #requireAdmitted}).
     */
    static Made confirm(P1Setting s, Path root, Path phase1Root, Spec spec, int threads, double time, double longTime) {
        var disk = new Rdr098Phase1.Disk(root, spec, threads, time);
        var made = disk.make(s, "2", runJobs());
        var tasks = new ArrayList<Callable<Integer>>();
        for (Job job : longJobs()) {
            tasks.add(() -> {
                boolean had = Files.exists(checkFile(root, s.label(), job, longTime));
                var c = longCheck(s, job, phase1Root, root, longTime);
                System.out.println(s.label() + " " + (int) longTime + "-unit check " + job.id() + ": " + c.reading() + (had ? " (on disk)" : ""));
                return had ? 0 : 1;
            });
        }
        int longs = 0;
        for (int n : Rdr096BistabilityProbe.parallel(tasks, threads)) longs += n;
        return new Made(made.runs(), made.checks(), longs);
    }

    /**
     * How many of a setting's records are on disk under {@code root}: the 29 runs, their checks (in Phase 1's file, whatever length a
     * smoke run gave them) and the long checks of {@code longTime} units.
     */
    static Counts onDisk(P1Setting s, Path root, double longTime) {
        int runs = 0, checks = 0, longs = 0;
        for (Job j : runJobs()) {
            if (Files.exists(Rdr097Record.record(root, s.label(), j.stim().name(), j.peak(), j.start()))) runs++;
            if (Files.exists(Rdr098Phase1.checkFile(root, s.label(), j))) checks++;
        }
        for (Job j : longJobs()) if (Files.exists(checkFile(root, s.label(), j, longTime))) longs++;
        return new Counts(runs, checks, longs);
    }

    /** Where Phase 2 reads Phase 1's records from by default. */
    static final Path PHASE1_ROOT = Rdr098Phase1.ROOT;

    /**
     * Refuses a run that would put something other than the decision into {@link #ROOT}: a capped run, checks of another length
     * than 3000 and 10000 units, or Phase 1 records read from somewhere other than {@link #PHASE1_ROOT} (a long check made from other
     * end states is not the decision's), unless the files go to a directory other than {@link #ROOT} ({@code dir}, the -D value or
     * null). {@code phase1Dir} is the -D value for Phase 1's records, or null.
     */
    static void requireOwnDirectory(String cap, double time, double longTime, String dir, String phase1Dir) {
        boolean own = dir != null && !Path.of(dir).equals(ROOT);
        boolean otherPhase1 = phase1Dir != null && !Path.of(phase1Dir).equals(PHASE1_ROOT);
        if (!own && (cap != null || time != Rdr098Stability.DEFAULT_TIME || longTime != LONG_TIME || otherPhase1)) {
            throw new IllegalStateException("a capped run (rdr098.phase2.cap=" + cap + "), checks of " + time + " and " + longTime + " units rather than "
                                            + Rdr098Stability.DEFAULT_TIME + " and " + LONG_TIME + ", or Phase 1 records read from " + phase1Dir
                                            + " rather than " + PHASE1_ROOT + " would write under " + ROOT + ": set -Drdr098.phase2.dir to another directory");
        }
    }

    // ---------------------------------------------------------------- completeness

    /** Phase 1's records of the setting that are on disk under {@code phase1Root}, of its 16 runs. */
    static int phase1OnDisk(P1Setting s, Path phase1Root) {
        int n = 0;
        for (Job j : phase1Jobs()) if (Files.exists(Rdr097Record.record(phase1Root, s.label(), j.stim().name(), j.peak(), j.start()))) n++;
        return n;
    }

    /**
     * What is missing for an outcome to be read for an admitted setting, or null when nothing is: its 16 Phase 1 runs, and the 29 runs,
     * 29 checks and two long checks of Phase 2 ({@link #counts}).
     */
    static String missing(P1Setting s, Path root, Path phase1Root, double longTime) {
        var problems = new ArrayList<String>();
        int p1 = phase1OnDisk(s, phase1Root);
        if (p1 != phase1Jobs().size()) problems.add(p1 + " of " + phase1Jobs().size() + " Phase 1 runs on disk under " + phase1Root);
        var on = onDisk(s, root, longTime);
        if (!on.equals(counts(1))) problems.add("Phase 2 has " + describe(on) + " under " + root + ", not " + describe(counts(1)));
        return problems.isEmpty() ? null : String.join("; ", problems);
    }

    // ---------------------------------------------------------------- scoring

    /** What the scorer reads from one root: records, end states and 3000-unit verdicts, each null where none is on disk. */
    record Inputs(Records records, Tails tails, Verdicts verdicts) {

        static Inputs disk(P1Setting s, Path root) {
            return new Inputs(Records.disk(root, s.label()), Rdr098Spread.rdr097(s.setting(), root), Rdr098Phase1.verdicts(root, s.label()));
        }
    }

    /**
     * A setting's score from Phase 1's inputs (its 16 runs) and Phase 2's (the other 28 and the blank run): each lookup goes to the
     * inputs of the root that made that run ({@link #fromPhase1}), and {@code longVerdicts} is the 10000-unit lookup. The setting must
     * be admitted for the long lookup to be asked.
     */
    static Score score(P1Setting s, Inputs phase1, Inputs phase2, Verdicts longVerdicts) {
        Records records = (stim, start, peak) -> (fromPhase1(stim, start) ? phase1.records() : phase2.records()).get(stim, start, peak);
        Tails tails = (stim, start, peak) -> (fromPhase1(stim, start) ? phase1.tails() : phase2.tails()).get(stim, start, peak);
        Verdicts verdicts = (stim, start, peak) -> (fromPhase1(stim, start) ? phase1.verdicts() : phase2.verdicts()).get(stim, start, peak);
        return Rdr098Scorer.score(records, tails, verdicts, longVerdicts, s.label(), PEAK);
    }

    /** {@link #score(P1Setting, Inputs, Inputs, Verdicts)} from the records under {@code phase1Root} and {@code root}. */
    static Score score(P1Setting s, Path root, Path phase1Root, double longTime) {
        return score(s, Inputs.disk(s, phase1Root), Inputs.disk(s, root), longVerdicts(root, s.label(), longTime));
    }

    /**
     * The RDR's outcome from the settings of Phase 1's table: an admitted setting (by its Phase 1 score) is scored with its Phase 2
     * records; a setting that meets S1 and S2 at the rest tier and is not admitted is a Q4 candidate and enters with its Phase 1
     * score; any other setting is not read. {@code extra} are further Q4 candidates the caller scored (RDR-097's five V2 settings
     * as re-scored in Phase 0 step 5). The reading of the 10000-unit rule is {@link Rdr098Scorer#Q4_COUNTS_10000_UNIT_LOSS}.
     *
     * <p>No outcome is read before Phase 2 has run: {@code missing} says, for an admitted setting, what is not on disk (null when
     * nothing is), and an admitted setting with anything missing throws. A missing 10000-unit check would otherwise count as not
     * stable and read as a result. A candidate Phase 2 did not run keeps its Phase 1 reading, and its Q4 reasons say it was not
     * run in Phase 2 where they would otherwise name the guard, G4(a), G5(a), G5(b) or the modulation check as undecided.
     */
    static Closing close(List<P1Setting> table, Function<P1Setting, Score> phase1Score, Function<P1Setting, Score> phase2Score,
                         Function<P1Setting, String> missing, List<Rdr098Scorer.Setting> extra, GuardBaseline baseline) {
        var settings = new ArrayList<Rdr098Scorer.Setting>();
        var ran = new HashSet<String>();
        for (P1Setting s : table) {
            var p1 = phase1Score.apply(s);
            if (p1 == null) continue;
            if (Rdr098Scorer.admitted(p1) == Tri.YES) {
                String why = missing.apply(s);
                if (why != null) throw new IllegalStateException(s.label() + " is admitted but Phase 2 has not run for it: " + why + "; no outcome is read until it has");
                settings.add(new Rdr098Scorer.Setting(s.label(), s.support(), phase2Score.apply(s)));
                ran.add(s.label());
            } else if (Rdr098Scorer.q4Candidate(p1) == Tri.YES) {
                settings.add(new Rdr098Scorer.Setting(s.label(), s.support(), p1));
            }
        }
        settings.addAll(extra);
        var c = Rdr098Scorer.close(settings, baseline, Rdr098Scorer.Q4_COUNTS_10000_UNIT_LOSS);
        var q4 = new ArrayList<Rdr098Scorer.Q4Case>();
        for (var q : c.q4()) q4.add(ran.contains(q.setting()) ? q : notRun(q));
        return new Closing(c.outcome(), c.decided(), c.levels(), List.copyOf(q4), c.q4Counts10000Loss());
    }

    /** What the scorer says of a measure or check nothing was run for: the readings that are undecided only because the run was not made. */
    private static boolean unread(String reason) {
        return reason.contains(" undecided at the ") || reason.startsWith("guard undecided") || (reason.startsWith("modulation check at ") && reason.contains(" UNKNOWN"));
    }

    private static Rdr098Scorer.Q4Case notRun(Rdr098Scorer.Q4Case q) {
        var reasons = new ArrayList<String>();
        boolean dropped = false;
        for (String r : q.reasons()) {
            if (unread(r)) dropped = true;
            else reasons.add(r);
        }
        if (dropped) reasons.add("not run in Phase 2: G4(a), G5(a), G5(b), the guard and the modulation check were not read");
        return new Rdr098Scorer.Q4Case(q.setting(), List.copyOf(reasons));
    }

    /**
     * {@link #close} from the records on disk under {@code phase1Root} and {@code root}, against the printed model's committed baseline;
     * an admitted setting whose Phase 1 or Phase 2 records are not all on disk ({@link #missing}) is refused.
     */
    static Closing closeFromDisk(Path root, Path phase1Root, double longTime, List<Rdr098Scorer.Setting> extra) {
        return close(Rdr098Phase1.all(), s -> Rdr098Phase1.score(s, phase1Root), s -> score(s, root, phase1Root, longTime),
                     s -> missing(s, root, phase1Root, longTime), extra, Rdr098Scorer.printedBaseline());
    }

    static String describe(Counts c) {
        return String.format(Locale.ROOT, "%d runs, %d checks of %d units, %d checks of %d units", c.runs(), c.checks(), (long) Rdr098Stability.DEFAULT_TIME, c.longChecks(), (long) LONG_TIME);
    }
}
