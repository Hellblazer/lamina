// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Measure;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Tri;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Tier;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Check;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Job;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.P1Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Reading;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase2.Counts;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase2.Inputs;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.Q;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.Support;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Verdict;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import static com.hellblazer.lamina.cortical.laminart.Rdr097ScorerTest.good4;
import static com.hellblazer.lamina.cortical.laminart.Rdr097ScorerTest.records;
import static com.hellblazer.lamina.cortical.laminart.Rdr097ScorerTest.withOutcome;
import static com.hellblazer.lamina.cortical.laminart.Rdr098ScorerTest.ALL_STABLE;
import static com.hellblazer.lamina.cortical.laminart.Rdr098ScorerTest.D;
import static com.hellblazer.lamina.cortical.laminart.Rdr098ScorerTest.N;
import static com.hellblazer.lamina.cortical.laminart.Rdr098ScorerTest.PEAK;
import static com.hellblazer.lamina.cortical.laminart.Rdr098ScorerTest.U;
import static com.hellblazer.lamina.cortical.laminart.Rdr098ScorerTest.X;
import static com.hellblazer.lamina.cortical.laminart.Rdr098ScorerTest.Y;
import static com.hellblazer.lamina.cortical.laminart.Rdr098ScorerTest.ov;
import static com.hellblazer.lamina.cortical.laminart.Rdr098ScorerTest.tailsOf;
import static com.hellblazer.lamina.cortical.laminart.Rdr098ScorerTest.verdicts;
import static com.hellblazer.lamina.cortical.laminart.Rdr098ScorerTest.withBlank;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-098 Phase 2's configuration ({@link Rdr098Phase2}): the run list of an admitted setting (28 new calibration runs and the
 * blank run, none of Phase 1's 16), the check lists (29 of 3000 units and 2 of 10000), the admission list read from the
 * committed Phase 1 records, where each record is and which root scoring reads it from, the modulation and 10000-unit
 * withholding as the scorer wires them, the outcome, and the plumbing on runs cut to t = 2 (a few milliseconds each; no run
 * converges, so every converged-state path is driven with a record rewritten as converged, which stands for the real run only
 * in what it reads: its outcome, dt and saved state).
 */
class Rdr098Phase2Test {

    static final Spec SHORT = Spec.RDR096.withCaps(2, 2);
    static final Path PHASE1 = Rdr098Phase1.ROOT;
    static final String X02 = "p1-wminus-0.2";

    private static Set<String> ids(List<Job> jobs) {
        var s = new HashSet<String>();
        for (Job j : jobs) assertTrue(s.add(j.id()), "unique " + j.id());
        return s;
    }

    // ---------------------------------------------------------------- the run list

    @Test
    void theCalibrationStimuliFromRestAndStarts1To3AreFortyFourRuns() {
        var all = Rdr098Phase2.calibrationJobs();
        assertEquals(44, all.size());
        assertEquals(44, ids(all).size());
        assertEquals(11, Rdr096Step0.CALIBRATION.size());
        for (var stim : Rdr096Step0.CALIBRATION) {
            assertEquals(List.of(Start.REST, Start.START1, Start.START2, Start.START3), all.stream().filter(j -> j.stim().name().equals(stim.name())).map(Job::start).toList(), stim.name());
        }
    }

    @Test
    void phase1MadeSixteenOfThemFigs4And5WithAttentionOnAndOffFromEveryStart() {
        var p1 = Rdr098Phase2.phase1Jobs();
        assertEquals(16, p1.size());
        assertEquals(16, ids(p1).size());
        assertEquals(Set.of("FIG4", "FIG5", "FIG4_ATT_OFF", "FIG5_ATT_OFF"), p1.stream().map(j -> j.stim().name()).collect(java.util.stream.Collectors.toSet()));
        // the same sixteen as RDR-097's start rule names, from its own definition
        var rdr097 = new ArrayList<Job>();
        for (var stim : Rdr097Phase2.STIMS) for (var start : Rdr097Phase2.STARTS) rdr097.add(new Job(stim, start));
        assertEquals(ids(rdr097), ids(p1));
        // and the runs Phase 1's stages make
        var stages = new ArrayList<Job>(Rdr098Phase1.stageA());
        stages.addAll(Rdr098Phase1.stageB());
        assertEquals(ids(stages), ids(p1));
    }

    @Test
    void theNewRunsAreTheOtherTwentyEightSevenStimuliOfFigs1And3AtFourStartsAndNothingOverlapsPhase1() {
        var added = Rdr098Phase2.newJobs();
        assertEquals(28, added.size());
        var newIds = ids(added);
        var oldIds = ids(Rdr098Phase2.phase1Jobs());
        for (String id : newIds) assertFalse(oldIds.contains(id), id + " was made in Phase 1");
        var union = new HashSet<>(newIds);
        union.addAll(oldIds);
        assertEquals(ids(Rdr098Phase2.calibrationJobs()), union, "the 28 and the 16 are the 44");
        assertEquals(Set.of("FIG1_LOW_FLANKERS", "FIG1_LOW_ALONE", "FIG1_HIGH_FLANKERS", "FIG1_HIGH_ALONE", "FIG3A", "FIG3B", "FIG3C"),
                     added.stream().map(j -> j.stim().name()).collect(java.util.stream.Collectors.toSet()));
        for (Job j : added) assertFalse(Rdr098Phase2.fromPhase1(j.stim().name(), j.start()), j.id());
        for (Job j : Rdr098Phase2.phase1Jobs()) assertTrue(Rdr098Phase2.fromPhase1(j.stim().name(), j.start()), j.id());
    }

    @Test
    void theBlankRunIsTheSettingsOwnFromRestAtThePrintedPeakAndTheRunListIsTwentyNine() {
        var blank = Rdr098Phase2.blankJob();
        assertEquals("BLANK", blank.stim().name());
        assertEquals(Start.REST, blank.start());
        assertEquals(.02, blank.peak(), 0, "attention on at the printed peak");
        assertEquals(.02, Rdr098Phase2.PEAK, 0);
        assertTrue(Rdr096Step0.CALIBRATION.stream().noneMatch(s -> s.name().equals("BLANK")), "not a calibration stimulus: it is not one of the 44");
        var runs = Rdr098Phase2.runJobs();
        assertEquals(29, runs.size());
        assertEquals(29, ids(runs).size());
        assertEquals(blank.id(), runs.get(28).id());
        assertEquals(Rdr098Phase2.newJobs().stream().map(Job::id).toList(), runs.subList(0, 28).stream().map(Job::id).toList());
    }

    @Test
    void everyRunUsesThePrintedPeakOrNoneWhereAttentionIsOffByDefinition() {
        for (Job j : Rdr098Phase2.runJobs()) {
            double want = j.stim().attPeak() == 0 ? 0 : .02;
            assertEquals(want, j.peak(), 0, j.id());
        }
        // Figs 1 and 3 carry no attention: peak 0; the blank run and the attention-on figures run at 0.02
        assertEquals(0, new Job(Rdr096Step0.stim("FIG3A"), Start.START2).peak(), 0);
    }

    @Test
    void theLongCheckIsOnTheFig4AndFig5RestEndStatesWithAttentionOnAtTenThousandUnits() {
        var l = Rdr098Phase2.longJobs();
        assertEquals(List.of("FIG4/rest", "FIG5/rest"), l.stream().map(Job::id).toList());
        for (Job j : l) assertEquals(.02, j.peak(), 0);
        assertEquals(10000, Rdr098Phase2.LONG_TIME, 0);
        assertEquals(3000, Rdr098Stability.DEFAULT_TIME, 0);
        for (Job j : l) assertTrue(Rdr098Phase2.fromPhase1(j.stim().name(), j.start()), "the end states are Phase 1's");
    }

    @Test
    void theCountsPerAdmittedSetting() {
        assertEquals(new Counts(0, 0, 0), Rdr098Phase2.counts(0));
        assertEquals(new Counts(29, 29, 2), Rdr098Phase2.counts(1));
        assertEquals(new Counts(58, 58, 4), Rdr098Phase2.counts(2));
    }

    // ---------------------------------------------------------------- where the records are

    @Test
    void recordPathsAreBuiltAsRdr097BuildsThem(@TempDir Path root) {
        var base = root.resolve(X02);
        assertEquals(base.resolve("FIG3A.p0.0.start2.fp64-run.txt"), Rdr097Record.record(root, X02, "FIG3A", 0, Start.START2));
        assertEquals(base.resolve("BLANK.p0.02.rest.fp64-run.txt"), Rdr097Record.record(root, X02, "BLANK", .02, Start.REST));
        var seen = new HashSet<Path>();
        for (Job j : Rdr098Phase2.runJobs()) {
            Path rec = Rdr097Record.record(root, X02, j.stim().name(), j.peak(), j.start());
            assertEquals(base, rec.getParent(), j.id());
            assertTrue(seen.add(rec), j.id());
            assertTrue(seen.add(Rdr097Record.state(root, X02, j.stim().name(), j.peak(), j.start())), j.id());
            assertTrue(seen.add(Rdr098Phase2.checkFile(root, X02, j, 3000)), j.id());
        }
        assertEquals(3 * 29, seen.size());
    }

    @Test
    void theThreeThousandUnitCheckKeepsPhase1sNameAndALongerOneHasItsOwn(@TempDir Path root) {
        var fig4 = new Job(Rdr098Phase1.FIG4, Start.REST);
        assertEquals(Rdr098Phase1.checkFile(root, X02, fig4), Rdr098Phase2.checkFile(root, X02, fig4, 3000));
        Path long4 = Rdr098Phase2.checkFile(root, X02, fig4, 10000);
        assertEquals(root.resolve(X02).resolve("FIG4.p0.02.rest.fp64-check-10000.txt"), long4);
        assertTrue(!long4.equals(Rdr098Phase2.checkFile(root, X02, fig4, 3000)));
        assertEquals(root.resolve(X02).resolve("FIG4.p0.02.rest.fp64-check-12.5.txt"), Rdr098Phase2.checkFile(root, X02, fig4, 12.5));
    }

    @Test
    void phase1sRecordsOfTheSettingAreOnDiskForTheSixteenAndNoneForThe28NewRuns() {
        // the committed evidence: the 16 are there, so Phase 2 has nothing to repeat; none of the 28 or the blank run is
        for (Job j : Rdr098Phase2.phase1Jobs()) {
            assertTrue(Files.exists(Rdr097Record.record(PHASE1, X02, j.stim().name(), j.peak(), j.start())), j.id());
            assertTrue(Files.exists(Rdr098Phase1.checkFile(PHASE1, X02, j)), "its 3000-unit check " + j.id());
        }
        for (Job j : Rdr098Phase2.runJobs()) assertFalse(Files.exists(Rdr097Record.record(PHASE1, X02, j.stim().name(), j.peak(), j.start())), j.id());
    }

    // ---------------------------------------------------------------- the admission list

    @Test
    void theAdmissionListReadFromTheCommittedPhase1RecordsIsWMinus02AndOnlyThat() {
        var admitted = Rdr098Phase2.admittedFromDisk(PHASE1);
        assertEquals(List.of(X02), admitted.stream().map(P1Setting::label).toList());
        assertEquals(Support.TEXT, admitted.get(0).support());
        // the exact work the slow runner makes for it
        assertEquals(new Counts(29, 29, 2), Rdr098Phase2.counts(admitted.size()));
    }

    @Test
    void anEmptyRootAdmitsNothingAndPhase2MakesNothing(@TempDir Path root) {
        var admitted = Rdr098Phase2.admittedFromDisk(root);
        assertTrue(admitted.isEmpty());
        assertEquals(new Counts(0, 0, 0), Rdr098Phase2.counts(admitted.size()));
        var e = assertThrows(IllegalStateException.class, () -> Rdr098Phase2.requireAdmitted(Rdr098Phase1.byLabel(X02), root));
        assertTrue(e.getMessage().contains("not admitted"), e.getMessage());
    }

    @Test
    void aSettingIsAdmittedOnItsPhase1ScoreAndASettingWithNoScoreIsNot() {
        Function<P1Setting, Rdr098Scorer.Score> by = s -> switch (s.label()) {
            case X02 -> Rdr098ScorerTest.q1Score();
            case "p1-wminus-0.15" -> Rdr098ScorerTest.q4Score(); // S1 and S2 met, R1 missed: not admitted
            default -> null;
        };
        assertEquals(List.of(X02), Rdr098Phase2.admitted(by).stream().map(P1Setting::label).toList());
        assertDoesNotThrow(() -> Rdr098Phase2.requireAdmitted(Rdr098Phase1.byLabel(X02), PHASE1));
        assertThrows(IllegalStateException.class, () -> Rdr098Phase2.requireAdmitted(Rdr098Phase1.byLabel("p1-wminus-0.15"), PHASE1));
        assertThrows(IllegalStateException.class, () -> Rdr098Phase2.requireAdmitted(Rdr098Phase1.byLabel("p1-wminus-0.5"), PHASE1));
    }

    // ---------------------------------------------------------------- scoring: each record is read from the root that made it

    private record Seen(List<String> keys, Inputs inputs) {}

    private static Seen watched(Rdr097Scorer.Records records, Rdr098Scorer.Verdicts verdicts) {
        var keys = new ArrayList<String>();
        var tails = tailsOf(records);
        var in = new Inputs((stim, start, peak) -> {
            keys.add(stim + "/" + start.id());
            return records.get(stim, start, peak);
        }, (stim, start, peak) -> {
            keys.add(stim + "/" + start.id());
            return tails.get(stim, start, peak);
        }, (stim, start, peak) -> {
            keys.add(stim + "/" + start.id());
            return verdicts.get(stim, start, peak);
        });
        return new Seen(keys, in);
    }

    @Test
    void scoringReadsEachRunFromTheRootThatMadeItAndTheBlankRunFromPhase2() {
        var s = Rdr098Phase1.byLabel(X02);
        // Phase 1's root holds a failing blank run it never made; if scoring read it the modulation check would fail
        var failingBlank = Rdr097ScorerTest.rec("BLANK", Start.REST, PEAK, Outcome.CONVERGED, good4(), .5);
        var p1 = watched(withBlank(records(r -> r), failingBlank), ALL_STABLE);
        var p2 = watched(records(r -> r), ALL_STABLE);
        var score = Rdr098Phase2.score(s, p1.inputs(), p2.inputs(), verdicts());
        assertTrue(score.longChecked());
        assertEquals(Y, score.confirmed().modulation());
        assertEquals(Y, score.confirmed().tier(Measure.G4A, Tier.ROBUST));
        assertFalse(p1.keys().isEmpty());
        assertFalse(p2.keys().isEmpty());
        for (String k : p1.keys()) assertTrue(Rdr098Phase2.fromPhase1(k.substring(0, k.indexOf('/')), Start.parse(k.substring(k.indexOf('/') + 1))), "Phase 1 root asked for " + k);
        for (String k : p2.keys()) assertFalse(Rdr098Phase2.fromPhase1(k.substring(0, k.indexOf('/')), Start.parse(k.substring(k.indexOf('/') + 1))), "Phase 2 root asked for " + k);
        assertTrue(p1.keys().contains("FIG4/rest") && p1.keys().contains("FIG5/start3"));
        assertTrue(p2.keys().contains("BLANK/rest") && p2.keys().contains("FIG3A/start1") && p2.keys().contains("FIG1_LOW_ALONE/rest"));
    }

    @Test
    void aBlankRunThatFailsTheModulationCheckWithholdsG4aG5aAndG5bAndNothingElse() {
        var s = Rdr098Phase1.byLabel(X02);
        var failing = Rdr097ScorerTest.rec("BLANK", Start.REST, PEAK, Outcome.CONVERGED, good4(), .5);
        var score = Rdr098Phase2.score(s, watched(records(r -> r), ALL_STABLE).inputs(), watched(withBlank(records(r -> r), failing), ALL_STABLE).inputs(), verdicts());
        assertEquals(N, score.confirmed().modulation());
        for (Measure m : new Measure[] {Measure.G4A, Measure.G5A, Measure.G5B}) {
            assertEquals(N, score.confirmed().tier(m, Tier.REST), m + " rest");
            assertEquals(N, score.confirmed().tier(m, Tier.ROBUST), m + " robust");
        }
        for (Measure m : List.of(Measure.S1, Measure.S2, Measure.R1, Measure.R2, Measure.G1, Measure.G2, Measure.G3)) {
            assertEquals(Y, score.confirmed().tier(m, Tier.REST), m.toString());
        }
        // the same when the blank run did not converge, and when its end state is not stable (the check at 3000 units)
        var nc = Rdr098Phase2.score(s, watched(records(r -> r), ALL_STABLE).inputs(),
                                    watched(withBlank(records(r -> r), withOutcome(Rdr097ScorerTest.rec("BLANK", Start.REST, PEAK, Outcome.CONVERGED, good4(), 0), Outcome.NOT_CONVERGED)), ALL_STABLE).inputs(), verdicts());
        assertEquals(N, nc.confirmed().tier(Measure.G4A, Tier.REST));
        for (Verdict v : new Verdict[] {X, D, null}) {
            var unstable = Rdr098Phase2.score(s, watched(records(r -> r), ALL_STABLE).inputs(), watched(records(r -> r), verdicts(ov("BLANK", Start.REST, v))).inputs(), verdicts());
            assertEquals(N, unstable.confirmed().tier(Measure.G5A, Tier.REST), "blank end state " + v);
        }
    }

    @Test
    void aVerdictOtherThanStableAtTenThousandUnitsWithholdsEveryMeasureReadFromThatRestEndStateAndAMissingOneCountsAsNotStable() {
        var s = Rdr098Phase1.byLabel(X02);
        var in = watched(records(r -> r), ALL_STABLE).inputs();
        for (Verdict v : new Verdict[] {X, D, null}) {
            var score = Rdr098Phase2.score(s, in, in, verdicts(ov("FIG4", Start.REST, v)));
            for (Measure m : new Measure[] {Measure.S1, Measure.S2, Measure.R1, Measure.R2, Measure.G4A}) {
                assertEquals(N, score.confirmed().tier(m, Tier.REST), v + " " + m);
                assertEquals(Y, score.stable().tier(m, Tier.REST), v + " " + m + ": met at 3000 units, which admission read");
            }
            assertEquals(Y, score.confirmed().tier(Measure.G5A, Tier.REST), v + ": Fig 5's own end state is stable");
            assertEquals(Verdict.STABLE, score.fig5Long());
        }
        for (Verdict v : new Verdict[] {X, D, null}) {
            var score = Rdr098Phase2.score(s, in, in, verdicts(ov("FIG5", Start.REST, v)));
            for (Measure m : new Measure[] {Measure.S1, Measure.S2, Measure.R1, Measure.R2, Measure.G5A, Measure.G5B}) assertEquals(N, score.confirmed().tier(m, Tier.REST), v + " " + m);
        }
    }

    @Test
    void theLongVerdictsAreReadFromTheLongCheckRecordsAndAnAbsentRecordIsNoVerdict(@TempDir Path root) throws IOException {
        var look = Rdr098Phase2.longVerdicts(root, X02, 10000);
        assertNull(look.get("FIG4", Start.REST, .02));
        var fig4 = new Job(Rdr098Phase1.FIG4, Start.REST);
        Path f = Rdr098Phase2.checkFile(root, X02, fig4, 10000);
        Files.createDirectories(f.getParent());
        for (Reading r : Reading.values()) {
            Files.writeString(f, Check.none(X02, fig4, r, "", 10000).text());
            assertEquals(new Check(X02, "FIG4", Start.REST, .02, r, "", 10000, Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN).verdict(),
                         look.get("FIG4", Start.REST, .02), r.toString());
        }
        // a 3000-unit check of the same run is another file and is not a long verdict
        Files.writeString(Rdr098Phase1.checkFile(root, X02, new Job(Rdr098Phase1.FIG5, Start.REST)), Check.none(X02, new Job(Rdr098Phase1.FIG5, Start.REST), Reading.STABLE, "", 3000).text());
        assertNull(look.get("FIG5", Start.REST, .02));
    }

    @Test
    void aPhase1RunThatDidNotConvergeIsNotMetAndNothingIsThrown() {
        // FIG5 start 3 of the setting did not converge in Phase 1; its record stands, and the score reads it as not met
        var rec = Rdr097Record.find(PHASE1, X02, "FIG5", .02, Start.START3);
        assertFalse(rec.converged());
        var score = Rdr098Phase2.score(Rdr098Phase1.byLabel(X02), Path.of("no", "such", "root"), PHASE1, 10000);
        var fig5 = score.stable().measures().get(Measure.S1).parts().stream().filter(p -> p.criterion().stims().contains("FIG5")).findFirst().orElseThrow();
        assertEquals(Tri.NO, fig5.starts().get(Start.START3).met());
        assertEquals(N, score.stable().tier(Measure.S1, Tier.ROBUST));
        assertEquals(Y, score.stable().tier(Measure.S1, Tier.REST), "the rest tier is read from the rest end states");
        // no long check on disk: admitted at 3000 units, so the rest tier is withheld at 10000
        assertEquals(Y, Rdr098Scorer.admitted(score));
        assertTrue(score.longChecked());
        assertNull(score.fig4Long());
        assertEquals(N, score.confirmed().tier(Measure.S1, Tier.REST));
        // the blank run is not on disk: the modulation condition is undecided
        assertEquals(U, score.stable().modulation());
    }

    // ---------------------------------------------------------------- the outcome

    @Test
    void theOutcomeReadsAnAdmittedSettingFromItsPhase2ScoreAndANonAdmittedQ4CandidateFromItsPhase1Score() {
        var table = Rdr098Phase1.all();
        Function<P1Setting, Rdr098Scorer.Score> phase1 = s -> switch (s.label()) {
            case X02 -> Rdr098ScorerTest.q1Score();
            case "p1-wminus-0.15" -> Rdr098ScorerTest.q4Score();
            case "p1-wminus-0.25" -> Rdr098ScorerTest.q5Score(); // S1 missed: neither admitted nor a candidate
            default -> null;
        };
        var asked = new ArrayList<String>();
        Function<P1Setting, Rdr098Scorer.Score> phase2 = s -> {
            asked.add(s.label());
            return Rdr098ScorerTest.q1Score();
        };
        var c = Rdr098Phase2.close(table, phase1, phase2, s -> null, List.of(), Rdr098ScorerTest.baseline());
        assertEquals(List.of(X02), asked, "Phase 2 scores are read only for the admitted setting");
        assertEquals(Q.Q1, c.outcome(), "text reading, every measure at the robust tier, guard kept");
        assertTrue(c.decided());
        assertEquals(Q.Q1, c.levels().get(X02).q());
        assertEquals(Q.Q4, c.levels().get("p1-wminus-0.15").q());
        assertFalse(c.levels().containsKey("p1-wminus-0.25"), "a setting that misses S1 is no candidate");
        assertFalse(c.levels().containsKey("p1-wminus-0.5"), "a setting with no score is not read");
        assertTrue(c.q4Counts10000Loss());
        assertEquals(Rdr098Scorer.Q4_COUNTS_10000_UNIT_LOSS, c.q4Counts10000Loss());
    }

    @Test
    void anAdmittedSettingThatLosesFig4At10000UnitsIsQ4AndTheRecordNamesIt() {
        var table = Rdr098Phase1.all();
        Function<P1Setting, Rdr098Scorer.Score> phase1 = s -> s.label().equals(X02) ? Rdr098ScorerTest.q1Score() : null;
        var c = Rdr098Phase2.close(table, phase1, s -> Rdr098ScorerTest.admittedWithLostFig4(), s -> null, List.of(), Rdr098ScorerTest.baseline());
        assertEquals(Q.Q4, c.outcome());
        assertEquals(List.of(X02), c.q4().stream().map(Rdr098Scorer.Q4Case::setting).toList());
        assertTrue(c.q4().get(0).reasons().stream().anyMatch(w -> w.contains("FIG4") && w.contains("10000") && w.contains("UNSTABLE")), c.q4().get(0).reasons().toString());
    }

    @Test
    void settingsTheCallerScoredEnterTheOutcomeAndNothingAdmittedIsQ5(@TempDir Path root) {
        var table = Rdr098Phase1.all();
        var none = Rdr098Phase2.close(table, s -> null, s -> { throw new AssertionError("nothing is admitted"); }, s -> null, List.of(), Rdr098ScorerTest.baseline());
        assertEquals(Q.Q5, none.outcome());
        var extra = Rdr098Phase2.close(table, s -> null, s -> null, s -> null, List.of(new Rdr098Scorer.Setting("p2-tplus-0.8", Support.OUTSIDE, Rdr098ScorerTest.q4Score())), Rdr098ScorerTest.baseline());
        assertEquals(Q.Q4, extra.outcome());
        assertEquals(List.of("p2-tplus-0.8"), extra.q4().stream().map(Rdr098Scorer.Q4Case::setting).toList());
    }

    @Test
    void noOutcomeIsReadForAnAdmittedSettingBeforePhase2HasRunAndTheRefusalSaysWhatIsMissing(@TempDir Path root) {
        // Phase 1's committed records admit the setting; the Phase 2 root is empty: a missing long check would read as not stable
        var e = assertThrows(IllegalStateException.class, () -> Rdr098Phase2.closeFromDisk(root, PHASE1, 10000, List.of()));
        assertTrue(e.getMessage().contains(X02) && e.getMessage().contains("not run"), e.getMessage());
        assertTrue(e.getMessage().contains("0 runs, 0 checks of 3000 units, 0 checks of 10000 units"), e.getMessage());
        assertEquals(Rdr098Phase2.missing(setting(), root, PHASE1, 10000), e.getMessage().substring(e.getMessage().indexOf(": ") + 2, e.getMessage().indexOf("; no outcome")));
    }

    @Test
    void missingNamesPhase1RunsAndEachPartOfPhase2AndIsNullOnlyWhenAllAreThere(@TempDir Path root, @TempDir Path phase1) {
        var s = setting();
        assertTrue(Rdr098Phase2.missing(s, root, phase1, 10000).contains("0 of 16 Phase 1 runs"), "an empty Phase 1 root");
        assertEquals(16, Rdr098Phase2.phase1OnDisk(s, PHASE1), "the committed Phase 1 records hold all 16");
        phase1Rest(phase1);
        assertEquals(2, Rdr098Phase2.phase1OnDisk(s, phase1));
        assertTrue(Rdr098Phase2.missing(s, root, phase1, 10000).contains("2 of 16"), "only two of the 16");
        Rdr098Phase2.confirm(s, root, phase1, SHORT, 2, 1, 2);
        var why = Rdr098Phase2.missing(s, root, phase1, 2);
        assertFalse(why.contains("Phase 2 has"), why + ": the 29, 29 and 2 are on disk");
        assertTrue(why.contains("2 of 16"), why);
    }

    @Test
    void theOutcomeClosesOnlyWhenTheAdmittedSettingsRecordsAreComplete() {
        var table = Rdr098Phase1.all();
        Function<P1Setting, Rdr098Scorer.Score> phase1 = s -> s.label().equals(X02) ? Rdr098ScorerTest.q1Score() : null;
        var e = assertThrows(IllegalStateException.class, () -> Rdr098Phase2.close(table, phase1, s -> Rdr098ScorerTest.q1Score(), s -> "2 long checks missing", List.of(), Rdr098ScorerTest.baseline()));
        assertTrue(e.getMessage().contains(X02) && e.getMessage().contains("2 long checks missing"), e.getMessage());
        // a candidate that was not admitted needs no Phase 2 records
        var cand = Rdr098Phase2.close(table, s -> s.label().equals("p1-wminus-0.15") ? Rdr098ScorerTest.q4Score() : null, s -> null, s -> "never asked", List.of(), Rdr098ScorerTest.baseline());
        assertEquals(Q.Q4, cand.outcome());
    }

    @Test
    void aCandidatePhase2NeverRanSaysSoWhereTheScorerWouldNameTheGuardAndModulationAsUndecided() {
        // Fig 4 and Fig 5 only: no Fig 1 or Fig 3 (the guard) and no blank run, as a Phase 1 candidate's records are
        var base = records(Rdr098ScorerTest.setCells("FIG4", Rdr098ScorerTest.REST, Rdr098ScorerTest.skew4()));
        Rdr097Scorer.Records stripped = (stim, start, peak) -> stim.startsWith("FIG1") || stim.startsWith("FIG3") || stim.equals("BLANK") ? null : base.get(stim, start, peak);
        var cand = Rdr098Scorer.score(stripped, tailsOf(stripped), ALL_STABLE, "cand", PEAK);
        var table = Rdr098Phase1.all();
        var asIs = Rdr098Scorer.close(List.of(new Rdr098Scorer.Setting("p1-wminus-0.15", Support.OUTSIDE, cand)), Rdr098ScorerTest.baseline(), true);
        assertTrue(asIs.q4().get(0).reasons().stream().anyMatch(r -> r.contains("undecided") || r.contains("UNKNOWN")), "the scorer's own words: " + asIs.q4().get(0).reasons());
        var lost = Rdr098ScorerTest.admittedWithLostFig4();
        Function<P1Setting, Rdr098Scorer.Score> phase1 = s -> s.label().equals(X02) ? Rdr098ScorerTest.q1Score() : s.label().equals("p1-wminus-0.15") ? cand : null;
        var c = Rdr098Phase2.close(table, phase1, s -> lost, s -> null, List.of(), Rdr098ScorerTest.baseline());
        var byLabel = new java.util.HashMap<String, List<String>>();
        for (var q : c.q4()) byLabel.put(q.setting(), q.reasons());
        var cr = byLabel.get("p1-wminus-0.15");
        assertTrue(cr.stream().anyMatch(r -> r.startsWith("not run in Phase 2")), cr.toString());
        assertTrue(cr.stream().noneMatch(r -> r.contains("undecided") || r.contains("UNKNOWN")), cr.toString());
        assertTrue(cr.stream().anyMatch(r -> r.contains("R1") && r.contains("not met")), "what was read stays: " + cr);
        // the admitted setting ran in Phase 2: its reasons are the scorer's, unchanged
        var ar = byLabel.get(X02);
        assertEquals(Rdr098Scorer.close(List.of(new Rdr098Scorer.Setting(X02, Support.TEXT, lost)), Rdr098ScorerTest.baseline(), true).q4().get(0).reasons(), ar);
        assertTrue(ar.stream().noneMatch(r -> r.contains("not run in Phase 2")), ar.toString());
    }

    // ---------------------------------------------------------------- the plumbing, on runs cut to t = 2

    private static P1Setting setting() { return Rdr098Phase1.byLabel(X02); }

    /** Phase 1's FIG4 and FIG5 rest runs, cut to t = 2 and rewritten as converged, under {@code phase1}: a stand-in for the end states of the real runs. */
    private static void phase1Rest(Path phase1) {
        for (Job j : Rdr098Phase2.longJobs()) {
            var rec = Rdr097Runner.runOne(setting().setting(), j.stim(), j.start(), Rdr098Phase2.PEAK, phase1, SHORT).record();
            withOutcome(rec, Outcome.CONVERGED).write(phase1);
        }
    }

    @Test
    void confirmMakesTwentyNineRunsTwentyNineChecksAndTwoLongChecksAndASecondCallMakesNothing(@TempDir Path root, @TempDir Path phase1) throws IOException {
        phase1Rest(phase1);
        var s = setting();
        var first = Rdr098Phase2.confirm(s, root, phase1, SHORT, 2, 1, 2);
        assertEquals(new Rdr098Phase2.Made(29, 29, 2), first);
        assertEquals(Rdr098Phase2.counts(1), Rdr098Phase2.onDisk(s, root, 2), "the plan's count is what is on disk");
        // a capped run does not converge: its check is recorded as not converged, nothing is thrown, and the verdict is not stable
        for (Job j : Rdr098Phase2.runJobs()) {
            assertTrue(Files.exists(Rdr097Record.state(root, s.label(), j.stim().name(), j.peak(), j.start())), j.id());
            var c = Rdr098Phase1.readCheck(Rdr098Phase1.checkFile(root, s.label(), j));
            assertEquals(Reading.NOT_CONVERGED, c.reading(), j.id());
            assertEquals(Verdict.UNDECIDED, c.verdict(), j.id());
        }
        // the blank run is at 0.02 from rest, and nothing was written for a Phase 1 run
        assertTrue(Files.exists(Rdr097Record.record(root, s.label(), "BLANK", .02, Start.REST)));
        for (Job j : Rdr098Phase2.phase1Jobs()) assertFalse(Files.exists(Rdr097Record.record(root, s.label(), j.stim().name(), j.peak(), j.start())), j.id());
        // the long checks are of the Phase 1 end states and sit under the Phase 2 root, in their own files
        for (Job j : Rdr098Phase2.longJobs()) {
            var c = Rdr098Phase1.readCheck(Rdr098Phase2.checkFile(root, s.label(), j, 2));
            assertEquals(2, c.time(), 0, j.id());
            // it is the check of this setting's Fig 4 or Fig 5 rest end state, at that run's own dt
            assertEquals(s.label(), c.setting(), j.id());
            assertEquals(j.stim().name(), c.stim());
            assertEquals(Start.REST, c.start());
            assertEquals(.02, c.peak(), 0);
            var phase1Rec = Rdr097Record.find(phase1, s.label(), j.stim().name(), j.peak(), j.start());
            assertEquals(phase1Rec.dt(), c.dt(), 0, j.id() + ": continued at the record's own dt");
            assertEquals(Rdr098Stability.RUN_DT, c.dt(), 0, j.id());
            assertEquals(Rdr098Stability.AMPLITUDE, c.d1Start(), 1e-18, j.id());
            // and of that end state: the same check made here from the Phase 1 state, step for step, agrees to the last digit
            var eq = Rdr098Spread.loadRdr097(s.setting(), j.stim(), j.peak(), j.start(), phase1);
            eq.loadState(eq);
            var ref = Rdr098Stability.check(new Rdr098Stability.Copy(eq, () -> s.setting().circuit().build(j.stim(), j.peak()), Rdr098Stability.mirrored(j.stim().name())), 2, phase1Rec.dt());
            assertEquals(ref.d1End(), c.d1End(), 0, j.id() + ": d1 at the end");
            assertEquals(ref.d2End(), c.d2End(), 0, j.id() + ": d2 at the end");
            assertEquals(ref.rEnd(), c.rEnd(), 0, j.id() + ": r at the end");
            assertEquals(ref.verdict().name(), c.reading().name(), j.id());
            assertTrue(c.reading() == Reading.STABLE || c.reading() == Reading.UNSTABLE || c.reading() == Reading.UNDECIDED, "a check ran: " + c.reading());
            assertFalse(Files.exists(Rdr098Phase1.checkFile(root, s.label(), j)), "no 3000-unit-named file for the long check " + j.id());
            assertFalse(Files.exists(Rdr098Phase2.checkFile(phase1, s.label(), j, 2)), "Phase 1's root is not written to");
        }
        assertEquals(new Rdr098Phase2.Made(0, 0, 0), Rdr098Phase2.confirm(s, root, phase1, SHORT, 2, 1, 2));
        // what confirm wrote is what scoring reads back: the blank end state's verdict, the long verdicts and the modulation condition
        var score = Rdr098Phase2.score(s, root, phase1, 2);
        var blank = Rdr098Phase1.readCheck(Rdr098Phase1.checkFile(root, s.label(), Rdr098Phase2.blankJob()));
        assertEquals(blank.verdict(), score.blank());
        assertEquals(N, score.stable().modulation(), "the capped blank run did not converge, so the modulation check is not met");
        assertTrue(score.longChecked());
        var look = Rdr098Phase2.longVerdicts(root, s.label(), 2);
        for (Job j : Rdr098Phase2.longJobs()) {
            assertEquals(Rdr098Phase1.readCheck(Rdr098Phase2.checkFile(root, s.label(), j, 2)).verdict(), look.get(j.stim().name(), Start.REST, .02), j.id());
        }
        // the Phase 1 rest end states of the stand-in are read from the Phase 1 root, the Phase 2 runs from the Phase 2 root
        var onlyPhase2 = Rdr098Phase2.score(s, root, Path.of("no", "such", "root"), 2);
        assertEquals(U, onlyPhase2.stable().tier(Measure.S1, Tier.REST), "without Phase 1's records the Fig 4 and Fig 5 rest runs are not there");
        assertEquals(N, score.stable().tier(Measure.S1, Tier.REST), "with them the stand-in rest end states (cut at t = 2, rewritten converged) are read, and S1 is not met");
        // a long check of another length is not a skip: it is refused when the one on disk ran
        var fig4 = Rdr098Phase2.longJobs().get(0);
        assertNotEquals(Reading.NOT_CONVERGED, Rdr098Phase1.readCheck(Rdr098Phase2.checkFile(root, s.label(), fig4, 2)).reading());
        assertThrows(IllegalStateException.class, () -> Rdr098Phase1.check(s.setting(), fig4, phase1, Rdr098Phase2.checkFile(root, s.label(), fig4, 2), 3));
    }

    @Test
    void theBlankRunsEndStateIsCheckedLikeAnyOtherAndIsNotMirrored(@TempDir Path root) {
        var s = setting();
        var blank = Rdr098Phase2.blankJob();
        var rec = Rdr097Runner.runOne(s.setting(), blank.stim(), blank.start(), Rdr098Phase2.PEAK, root, SHORT).record();
        withOutcome(rec, Outcome.CONVERGED).write(root);
        var c = Rdr098Phase1.check(s.setting(), blank, root, 1);
        assertTrue(c.reading() == Reading.STABLE || c.reading() == Reading.UNSTABLE || c.reading() == Reading.UNDECIDED, "a check ran: " + c.reading());
        assertEquals("BLANK", c.stim());
        assertEquals(.02, c.peak(), 0);
        assertFalse(Rdr098Stability.mirrored("BLANK"));
        // and the scorer's lookup finds it where the modulation condition asks
        assertEquals(c.verdict(), Rdr098Phase1.verdicts(root, s.label()).get("BLANK", Start.REST, .02));
    }

    @Test
    void aRunOfFigs1And3ThatDidNotConvergeIsRecordedAsSuchAndAConvergedOneIsChecked(@TempDir Path root) {
        var s = setting();
        for (String name : new String[] {"FIG1_LOW_FLANKERS", "FIG3C"}) {
            for (Start start : new Start[] {Start.REST, Start.START3}) {
                var job = new Job(Rdr096Step0.stim(name), start);
                var rec = Rdr097Runner.runOne(s.setting(), job.stim(), start, Rdr098Phase2.PEAK, root, SHORT).record();
                assertEquals(Outcome.NOT_CONVERGED, rec.outcome(), job.id());
                assertEquals(Reading.NOT_CONVERGED, Rdr098Phase1.check(s.setting(), job, root, 1).reading(), job.id());
                // the same state read as an end state: a check runs, from this start's own state, not mirrored
                withOutcome(rec, Outcome.CONVERGED).write(root);
                assertTrue(Rdr098Phase1.checkFile(root, s.label(), job).toFile().delete(), job.id());
                var c = Rdr098Phase1.check(s.setting(), job, root, 1);
                assertTrue(c.reading() == Reading.STABLE || c.reading() == Reading.UNSTABLE || c.reading() == Reading.UNDECIDED, job.id() + ": a check ran: " + c.reading());
                assertEquals(1, c.time(), 0, job.id());
                assertEquals(0, c.peak(), 0, job.id());
            }
        }
    }

    @Test
    void aLongCheckOfARunThatDidNotConvergeIsRecordedNotConvergedAndOnDiskIsNotRepeated(@TempDir Path root, @TempDir Path phase1) {
        var s = setting();
        var job = Rdr098Phase2.longJobs().get(0);
        Rdr097Runner.runOne(s.setting(), job.stim(), job.start(), Rdr098Phase2.PEAK, phase1, SHORT);
        var c = Rdr098Phase2.longCheck(s, job, phase1, root, 10000);
        assertEquals(Reading.NOT_CONVERGED, c.reading());
        assertEquals(10000, c.time(), 0);
        assertEquals(c, Rdr098Phase2.longCheck(s, job, phase1, root, 10000), "read back, not made again");
        assertEquals(Verdict.UNDECIDED, Rdr098Phase2.longVerdicts(root, s.label(), 10000).get("FIG4", Start.REST, .02), "not stable, so every measure read from it is withheld");
        assertNull(Rdr098Phase2.longVerdicts(root, s.label(), 10000).get("FIG5", Start.REST, .02));
    }

    // ---------------------------------------------------------------- off-decision overrides

    @Test
    void aCappedOffLengthOrOtherPhase1RunMayNotWriteUnderTheDecisionDirectory() {
        String def = Rdr098Phase2.ROOT.toString(), p1 = Rdr098Phase2.PHASE1_ROOT.toString();
        assertEquals(Path.of("docs", "laminart", "rdr-098", "phase2", "runs"), Rdr098Phase2.ROOT);
        assertEquals(Rdr098Phase1.ROOT, Rdr098Phase2.PHASE1_ROOT);
        assertDoesNotThrow(() -> Rdr098Phase2.requireOwnDirectory(null, 3000, 10000, null, null));
        assertDoesNotThrow(() -> Rdr098Phase2.requireOwnDirectory(null, 3000, 10000, def, p1));
        var cap = assertThrows(IllegalStateException.class, () -> Rdr098Phase2.requireOwnDirectory("2", 3000, 10000, null, null));
        assertTrue(cap.getMessage().contains("rdr098.phase2.dir"), cap.getMessage());
        assertThrows(IllegalStateException.class, () -> Rdr098Phase2.requireOwnDirectory("2", 3000, 10000, def, null), "the default path named again is not an override");
        assertThrows(IllegalStateException.class, () -> Rdr098Phase2.requireOwnDirectory(null, 1, 10000, null, null));
        assertThrows(IllegalStateException.class, () -> Rdr098Phase2.requireOwnDirectory(null, 3000, 5, def, null));
        // Phase 1 records read from elsewhere would make a long check of other end states the decision's
        var other = assertThrows(IllegalStateException.class, () -> Rdr098Phase2.requireOwnDirectory(null, 3000, 10000, null, "/tmp/phase1"));
        assertTrue(other.getMessage().contains("/tmp/phase1"), other.getMessage());
        assertThrows(IllegalStateException.class, () -> Rdr098Phase2.requireOwnDirectory(null, 3000, 10000, def, "/tmp/phase1"));
        assertDoesNotThrow(() -> Rdr098Phase2.requireOwnDirectory(null, 3000, 10000, null, p1), "the default Phase 1 directory named again is no override");
        assertDoesNotThrow(() -> Rdr098Phase2.requireOwnDirectory("2", 1, 2, "/tmp/elsewhere", "/tmp/phase1"));
        assertDoesNotThrow(() -> Rdr098Phase2.requireOwnDirectory(null, 3000, 10000, "/tmp/elsewhere", "/tmp/phase1"));
    }
}
