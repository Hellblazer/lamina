// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Spec;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Measure;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Tri;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Tier;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Check;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Driver;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Gate;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Job;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Made;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Next;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.P1Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr098Phase1.Reading;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.Score;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.Support;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Verdict;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static com.hellblazer.lamina.cortical.laminart.Rdr097ScorerTest.records;
import static com.hellblazer.lamina.cortical.laminart.Rdr097ScorerTest.withOutcome;
import static com.hellblazer.lamina.cortical.laminart.Rdr098ScorerTest.ALL_STABLE;
import static com.hellblazer.lamina.cortical.laminart.Rdr098ScorerTest.REST;
import static com.hellblazer.lamina.cortical.laminart.Rdr098ScorerTest.setCells;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-098 Phase 1's configuration ({@link Rdr098Phase1}): the settings table and each support class, the runs of each
 * stage, the routing (Stage B, Stage R, neither), Stage R's report-only status, the check record, and the plumbing on runs cut
 * to t = 2 (a few milliseconds each; no run converges, so every converged-state path is driven with a record rewritten as
 * converged, which stands for the real run only in what it reads: its outcome, dt and saved state).
 */
class Rdr098Phase1Test {

    static final Spec SHORT = Spec.RDR096.withCaps(2, 2);
    static final Options O = Options.OFF;
    static final Params P = Params.PRINTED;

    // ---------------------------------------------------------------- the table

    @Test
    void theTableHasStep1sFourScalesStep2sFourSettingsAndStep3sFourVariantsParentsFirst() {
        var all = Rdr098Phase1.all();
        assertEquals(12, all.size());
        var labels = new HashSet<String>();
        var seen = new HashSet<String>();
        for (var s : all) {
            assertTrue(labels.add(s.label()), "unique label " + s.label());
            assertTrue(Rdr097Record.LABEL.matcher(s.label()).matches(), s.label());
            if (s.parent() != null) assertTrue(seen.contains(s.parent()), s.label() + " comes after its parent " + s.parent());
            seen.add(s.label());
        }
        assertEquals(List.of(1, 1, 1, 1, 2, 2, 2, 2, 3, 3, 3, 3), all.stream().map(P1Setting::step).toList());
    }

    @Test
    void everyFactorNotNamedStaysPrintedAndEachSettingNamesWhatTheRdrSays() {
        var expect = new HashMap<String, Object[]>();
        for (double w : new double[] {.15, .2, .25, .5}) {
            expect.put("p1-wminus-" + w, new Object[] {P, O.withWMinusScale(w)});
            expect.put("p1-symw-wminus-" + w, new Object[] {P, O.withWMinusScale(w).withSymmetrisedW(true)});
        }
        var v2 = new Params(1.0, 1, 5, Params.PRINTED.lambda(), 0);
        expect.put(Rdr098Phase1.A, new Object[] {v2, new Options(1, false, false, 1.25, 1, 1)});
        expect.put(Rdr098Phase1.B, new Object[] {v2, new Options(1, false, false, 1, .7, 1)});
        expect.put(Rdr098Phase1.C, new Object[] {v2, new Options(1, false, true, 1.25, 1, 1)});
        expect.put(Rdr098Phase1.D, new Object[] {v2, new Options(1, false, true, 1, .7, 1)});
        assertEquals(expect.keySet(), new HashSet<>(Rdr098Phase1.all().stream().map(P1Setting::label).toList()));
        for (var s : Rdr098Phase1.all()) {
            assertEquals(expect.get(s.label())[0], s.params(), s.label());
            assertEquals(expect.get(s.label())[1], s.options(), s.label());
            assertFalse(s.options().layer4NoBottomUp(), s.label());
            assertTrue(s.setting().fingerprint().contains(s.options().toString()), s.label() + ": the setting is built from these factors");
            assertTrue(s.setting().fingerprint().contains(s.params().toString()), s.label());
        }
    }

    @Test
    void theConditionalSettingsNameTheirParentAndGate() {
        assertNull(Rdr098Phase1.byLabel("p1-wminus-0.2").parent());
        assertEquals(Gate.ALWAYS, Rdr098Phase1.byLabel("p1-wminus-0.2").gate());
        assertEquals(Gate.ALWAYS, Rdr098Phase1.byLabel(Rdr098Phase1.A).gate());
        assertEquals(Gate.ALWAYS, Rdr098Phase1.byLabel(Rdr098Phase1.B).gate());
        assertEquals(Rdr098Phase1.A, Rdr098Phase1.byLabel(Rdr098Phase1.C).parent());
        assertEquals(Rdr098Phase1.B, Rdr098Phase1.byLabel(Rdr098Phase1.D).parent());
        assertEquals(Gate.PARENT_MEETS_S1_S2, Rdr098Phase1.byLabel(Rdr098Phase1.C).gate());
        assertEquals(Gate.PARENT_MEETS_S1_S2, Rdr098Phase1.byLabel(Rdr098Phase1.D).gate());
        for (double w : Rdr098Phase1.STEP1_SCALES) {
            var s = Rdr098Phase1.byLabel(Rdr098Phase1.step3Label(w));
            assertEquals(Rdr098Phase1.step1Label(w), s.parent(), "each step 1 scale, brackets included");
            assertEquals(Gate.PARENT_MEETS_S1_S2_MISSES_R, s.gate());
            // the variant differs from its parent by symmetrised W alone
            assertEquals(Rdr098Phase1.byLabel(s.parent()).options().withSymmetrisedW(true), s.options());
            assertEquals(Rdr098Phase1.byLabel(s.parent()).params(), s.params());
        }
        assertEquals(Rdr098Phase1.byLabel(Rdr098Phase1.A).options().withSymmetrisedW(true), Rdr098Phase1.byLabel(Rdr098Phase1.C).options());
        assertEquals(Rdr098Phase1.byLabel(Rdr098Phase1.B).options().withSymmetrisedW(true), Rdr098Phase1.byLabel(Rdr098Phase1.D).options());
    }

    // ---------------------------------------------------------------- support classes

    @Test
    void theSupportClassOfEachSettingOfTheTable() {
        assertEquals(Support.PRINTED, Rdr098Scorer.support(P, O), "the printed model");
        var expect = Map.of("p1-wminus-0.15", Support.OUTSIDE, "p1-wminus-0.2", Support.TEXT, "p1-wminus-0.25", Support.TEXT, "p1-wminus-0.5", Support.OUTSIDE);
        for (var e : expect.entrySet()) assertEquals(e.getValue(), Rdr098Phase1.byLabel(e.getKey()).support(), e.getKey());
        for (String l : new String[] {Rdr098Phase1.A, Rdr098Phase1.B, Rdr098Phase1.C, Rdr098Phase1.D}) {
            assertEquals(Support.OUTSIDE, Rdr098Phase1.byLabel(l).support(), l);
        }
        for (double w : Rdr098Phase1.STEP1_SCALES) {
            assertEquals(Support.OUTSIDE, Rdr098Phase1.byLabel(Rdr098Phase1.step3Label(w)).support(), "step 3 at " + w);
        }
        // step 2's V2 T+ 1.0 alone is the text's "exactly the same" reading, 0.625 the printed default: both printed
        assertEquals(Support.PRINTED, Rdr098Scorer.support(P.withTPlusV2Scale(1.0), O));
        assertEquals(Support.PRINTED, Rdr098Scorer.support(P.withTPlusV2Scale(.625), O));
        assertEquals(Support.PRINTED, Rdr098Scorer.support(P.withTPlusV2Scale(LaminartEquations.T_PLUS_V2_SCALE), O));
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P.withTPlusV2Scale(.8), O), "another V2 T+ is not a printed value");
        // it is the other factor of step 2 that takes (a) and (b) outside, not V2 T+ 1.0
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P.withTPlusV2Scale(1.0), O.withTPlusV1Scale(1.25)));
        assertEquals(Support.TEXT, Rdr098Scorer.support(P.withTPlusV2Scale(1.0), O.withWMinusScale(.2)), "W- 0.2 with V2 T+ 1.0 is still the text reading");
    }

    // ---------------------------------------------------------------- the runs of each stage

    @Test
    void stageAIsFig4AndFig5FromRestWithAttentionOn() {
        var a = Rdr098Phase1.stageA();
        assertEquals(List.of("FIG4/rest", "FIG5/rest"), a.stream().map(Job::id).toList());
        for (var j : a) assertEquals(.02, j.peak(), 0);
    }

    @Test
    void stageBIsTheOtherFourteenAndStageRIsFourOfThem() {
        var b = Rdr098Phase1.stageB();
        assertEquals(14, b.size());
        assertEquals(14, new HashSet<>(b.stream().map(Job::id).toList()).size(), "no run twice");
        assertEquals("FIG4_ATT_OFF/rest", b.get(0).id());
        assertEquals("FIG5_ATT_OFF/rest", b.get(1).id());
        for (String stim : new String[] {"FIG4", "FIG5", "FIG4_ATT_OFF", "FIG5_ATT_OFF"}) {
            for (int k = 1; k <= 3; k++) {
                String id = stim + "/start" + k;
                assertTrue(b.stream().anyMatch(j -> j.id().equals(id)), id);
            }
        }
        for (var j : b) {
            assertEquals(j.stim().name().endsWith("_OFF") ? 0 : .02, j.peak(), 0, j.id());
            assertFalse(Rdr098Phase1.stageA().contains(j), "Stage A's runs are not repeated: " + j.id());
        }
        var r = Rdr098Phase1.stageR();
        assertEquals(List.of("FIG4/start1", "FIG4/start2", "FIG4/start3", "FIG5/start1"), r.stream().map(Job::id).toList());
        assertTrue(b.containsAll(r), "Stage B runs the same starts");
        for (var j : r) assertEquals(.02, j.peak(), 0);
        // RDR-097's counting starts for these figures
        var counted = new ArrayList<String>();
        for (var e : Rdr097Starts.COUNTING.entrySet()) if (e.getKey().startsWith("FIG")) for (int k : e.getValue()) counted.add(e.getKey() + "/start" + k);
        assertEquals(new HashSet<>(counted), new HashSet<>(r.stream().map(Job::id).toList()));
    }

    // ---------------------------------------------------------------- gates of the conditional settings

    static Score score(java.util.function.UnaryOperator<Rdr097Record> edit) { return Rdr098ScorerTest.score(records(edit), ALL_STABLE); }

    static Score meetsAll() { return score(r -> r); }

    static Score meetsS1S2MissesR1() { return score(setCells("FIG4", REST, Rdr098ScorerTest.skew4())); }

    static Score missesS1() { return score(setCells("FIG4", REST, Rdr098ScorerTest.over4())); }

    static Score fig5RestMissing() { return score(r -> r.stim().equals("FIG5") && r.start() == Start.REST ? null : r); }

    @Test
    void cAndDRunOnlyIfTheirParentMeetsS1AndS2AtTheRestTier() {
        var g = Gate.PARENT_MEETS_S1_S2;
        assertTrue(g.allows(meetsAll()));
        assertTrue(g.allows(meetsS1S2MissesR1()), "R1 is not asked");
        assertFalse(g.allows(missesS1()));
        assertFalse(g.allows(fig5RestMissing()), "a record not on disk is not a met measure");
        assertFalse(g.allows(null), "a parent with no score");
        assertFalse(g.allows(Rdr098ScorerTest.score(records(r -> r), Rdr098ScorerTest.verdicts(Rdr098ScorerTest.ov("FIG4", Start.REST, Verdict.UNSTABLE)))), "an unstable end state withholds S1 and S2");
        assertTrue(Gate.ALWAYS.allows(null));
    }

    @Test
    void step3RunsOnlyIfTheParentMeetsS1AndS2AtRestAndMissesR1R2OrBoth() {
        var g = Gate.PARENT_MEETS_S1_S2_MISSES_R;
        assertTrue(g.allows(meetsS1S2MissesR1()));
        assertFalse(g.allows(meetsAll()), "a parent that meets R1 and R2 goes to Stage B, not to step 3");
        assertFalse(g.allows(missesS1()));
        assertFalse(g.allows(fig5RestMissing()), "a record not on disk is not a miss");
        assertFalse(g.allows(null));
        // R2 alone missed
        var r2 = score(setCells("FIG4", REST, r2Miss()));
        assertEquals(Tri.YES, r2.stable().tier(Measure.R1, Tier.REST));
        assertEquals(Tri.NO, r2.stable().tier(Measure.R2, Tier.REST));
        assertTrue(g.allows(r2));
    }

    /** Fig 4 with V2's row 6 off by .03 on a line cell: R2 fails, R1 holds. */
    static Rdr097Measures.Cells r2Miss() {
        var c = Rdr097ScorerTest.good4();
        var row6 = Rdr097ScorerTest.flat(.2);
        row6[7] = .23;
        return new Rdr097Measures.Cells(c.v1(), c.v2(), c.v1Row5(), c.v1Row6(), c.v2Row5(), row6);
    }

    // ---------------------------------------------------------------- routing

    @Test
    void nextIsStageBForAnAdmissionCandidateStageRForAS1S2SettingThatMissesAndNothingOtherwise() {
        assertEquals(Next.STAGE_B, Rdr098Phase1.next(meetsAll()));
        assertEquals(Next.STAGE_R, Rdr098Phase1.next(meetsS1S2MissesR1()));
        assertEquals(Next.STAGE_R, Rdr098Phase1.next(score(setCells("FIG4", REST, r2Miss()))));
        assertEquals(Next.NONE, Rdr098Phase1.next(missesS1()));
        assertEquals(Next.NONE, Rdr098Phase1.next(score(setCells("FIG5", REST, Rdr098ScorerTest.over5()))));
        assertEquals(Next.PENDING, Rdr098Phase1.next(fig5RestMissing()));
    }

    @Test
    void nextIsPendingNotNoneWhenTheStageBGateReadsNoAndS1OrS2IsStillUnknown() {
        // R1 misses (Fig 4 skewed) while FIG5 from rest is not on disk, so S1 and S2 cannot be read yet
        var s = score(r -> r.stim().equals("FIG5") && r.start() == Start.REST ? null : setCells("FIG4", REST, Rdr098ScorerTest.skew4()).apply(r));
        assertEquals(Tri.NO, Rdr098Scorer.stageB(s), "the gate reads NO from R1 alone");
        assertEquals(Tri.UNKNOWN, s.stable().tier(Measure.S1, Tier.REST).and(s.stable().tier(Measure.S2, Tier.REST)));
        assertEquals(Next.PENDING, Rdr098Phase1.next(s), "a record the decision reads is not on disk");
        // with S1 or S2 a definite NO the gate's NO is final
        assertEquals(Next.NONE, Rdr098Phase1.next(missesS1()));
    }

    @Test
    void anUnstableUndecidedOrMissingStageAEndStateGoesNowhere() {
        for (Verdict v : new Verdict[] {Verdict.UNSTABLE, Verdict.UNDECIDED}) {
            for (String stim : new String[] {"FIG4", "FIG5"}) {
                var s = Rdr098ScorerTest.score(records(r -> r), Rdr098ScorerTest.verdicts(Rdr098ScorerTest.ov(stim, Start.REST, v)));
                assertEquals(Next.NONE, Rdr098Phase1.next(s), stim + " " + v + ": S1 and S2 are withheld, so neither stage runs");
            }
        }
    }

    /** Records the calls and answers with canned scores by label. */
    static final class Fake implements Driver {
        final Map<String, Score> scores = new HashMap<>();
        final Map<String, Check> checks = new HashMap<>();
        final Map<String, String> files = new HashMap<>();
        final List<String> made = new ArrayList<>(), written = new ArrayList<>();
        final List<List<Job>> jobs = new ArrayList<>();

        @Override public Made make(P1Setting s, String stage, List<Job> j) {
            made.add(s.label() + ":" + stage);
            jobs.add(j);
            return new Made(0, 0);
        }

        @Override public Score score(P1Setting s) { return scores.get(s.label()); }

        @Override public Check check(P1Setting s, Job job) { return checks.get(s.label() + ":" + job.id()); }

        @Override public void write(P1Setting s, String file, String text) {
            written.add(s.label() + ":" + file);
            files.put(s.label() + ":" + file, text);
        }
    }

    @Test
    void aStageBSettingGetsNoStageRAndAStageRSettingGetsNoStageB() {
        var d = new Fake();
        d.scores.put("p1-wminus-0.2", meetsAll());
        d.scores.put("p1-wminus-0.25", meetsS1S2MissesR1());
        d.scores.put("p1-wminus-0.15", missesS1());
        d.scores.put("p1-wminus-0.5", fig5RestMissing());

        var b = Rdr098Phase1.screen(Rdr098Phase1.byLabel("p1-wminus-0.2"), d);
        assertEquals(Next.STAGE_B, b.next());
        assertEquals(List.of("A", "B"), b.stages());
        assertEquals(List.of("p1-wminus-0.2:A", "p1-wminus-0.2:B"), d.made);
        assertEquals(Rdr098Phase1.stageA(), d.jobs.get(0));
        assertEquals(Rdr098Phase1.stageB(), d.jobs.get(1));
        assertFalse(d.written.contains("p1-wminus-0.2:stage-r.txt"), "no Stage R record for a Stage B setting");

        d.made.clear();
        d.jobs.clear();
        var r = Rdr098Phase1.screen(Rdr098Phase1.byLabel("p1-wminus-0.25"), d);
        assertEquals(Next.STAGE_R, r.next());
        assertEquals(List.of("A", "R"), r.stages());
        assertEquals(List.of("p1-wminus-0.25:A", "p1-wminus-0.25:R"), d.made);
        assertEquals(Rdr098Phase1.stageR(), d.jobs.get(1));
        assertTrue(d.written.contains("p1-wminus-0.25:stage-r.txt"));
        for (var js : d.jobs) assertFalse(js.stream().anyMatch(j -> j.stim().name().endsWith("_OFF")), "Stage R makes no attention-off run");

        d.made.clear();
        var none = Rdr098Phase1.screen(Rdr098Phase1.byLabel("p1-wminus-0.15"), d);
        assertEquals(List.of("A"), none.stages());
        assertEquals(Next.NONE, none.next());
        var pending = Rdr098Phase1.screen(Rdr098Phase1.byLabel("p1-wminus-0.5"), d);
        assertEquals(List.of("A"), pending.stages());
        assertEquals(Next.PENDING, pending.next());
        assertEquals(List.of("p1-wminus-0.15:A", "p1-wminus-0.5:A"), d.made);
    }

    @Test
    void aGatedSettingMakesNothingWhenItsParentDoesNotOpenTheGate() {
        var d = new Fake();
        d.scores.put(Rdr098Phase1.A, missesS1());
        var c = Rdr098Phase1.screen(Rdr098Phase1.byLabel(Rdr098Phase1.C), d);
        assertTrue(c.gated());
        assertEquals(List.of(), d.made);
        assertEquals(List.of(), d.written);
        assertTrue(c.reason().contains("ran and did not open the gate"), c.reason());
        assertTrue(c.reason().contains(Rdr098Phase1.A), c.reason());
        // parent never run: no score
        var dd = Rdr098Phase1.screen(Rdr098Phase1.byLabel(Rdr098Phase1.D), d);
        assertTrue(dd.gated());
        assertTrue(dd.reason().contains("not run"), dd.reason());
        assertFalse(dd.reason().contains("did not open"), dd.reason());
        // parent run but a record it needs is absent: not a miss
        d.scores.put(Rdr098Phase1.B, fig5RestMissing());
        var absent = Rdr098Phase1.screen(Rdr098Phase1.byLabel(Rdr098Phase1.D), d);
        assertTrue(absent.gated());
        assertTrue(absent.reason().contains("not run or its records are absent"), absent.reason());
        assertFalse(absent.reason().contains("did not open"), absent.reason());
        // a step 3 setting whose parent meets S1/S2 and misses R1 runs, and one whose parent is admitted does not
        d.scores.put("p1-wminus-0.25", meetsS1S2MissesR1());
        d.scores.put("p1-symw-wminus-0.25", meetsS1S2MissesR1());
        var open = Rdr098Phase1.screen(Rdr098Phase1.byLabel("p1-symw-wminus-0.25"), d);
        assertFalse(open.gated());
        assertEquals("", open.reason());
        d.scores.put("p1-wminus-0.2", meetsAll());
        var admitted = Rdr098Phase1.screen(Rdr098Phase1.byLabel("p1-symw-wminus-0.2"), d);
        assertTrue(admitted.gated());
        assertTrue(admitted.reason().contains("ran and did not open the gate"), "a parent that meets R1 and R2 goes to Stage B: " + admitted.reason());
        // (c) runs when (a) meets S1 and S2
        d.scores.put(Rdr098Phase1.A, meetsAll());
        d.scores.put(Rdr098Phase1.C, missesS1());
        assertFalse(Rdr098Phase1.screen(Rdr098Phase1.byLabel(Rdr098Phase1.C), d).gated());
    }

    @Test
    void screenTxtListsEachStageACheckWithItsReadingVerdictAndDtSoANoFromAMissingCheckIsNotAMissedBar() {
        var d = new Fake();
        var s = Rdr098Phase1.byLabel("p1-wminus-0.2");
        d.scores.put(s.label(), meetsAll());
        d.checks.put(s.label() + ":FIG4/rest", new Check(s.label(), "FIG4", Start.REST, .02, Reading.STABLE, "", 3000, .05, 1e-6, 1e-8, 1e-6, 1e-8, 1e-10, 1e-11, 0, 0));
        // FIG5's check is not on disk
        Rdr098Phase1.screen(s, d);
        var text = d.files.get(s.label() + ":screen.txt");
        assertTrue(text.contains("Stage A check FIG4/rest: STABLE, verdict STABLE, dt 0.05, time 3000.0"), text);
        assertTrue(text.contains("Stage A check FIG5/rest: no check record on disk"), text);
        d.checks.put(s.label() + ":FIG5/rest", Check.none(s.label(), new Job(Rdr098Phase1.FIG5, Start.REST), Reading.NOT_CONVERGED, "x", 3000));
        Rdr098Phase1.screen(s, d);
        text = d.files.get(s.label() + ":screen.txt");
        assertTrue(text.contains("Stage A check FIG5/rest: NOT_CONVERGED, verdict UNDECIDED"), text);
    }

    // ---------------------------------------------------------------- Stage R is report only

    @Test
    void stageRRecordsChangeNeitherAdmissionNorAnyOutcome() {
        var baseline = Rdr098ScorerTest.baseline();
        var rest = setCells("FIG4", REST, Rdr098ScorerTest.skew4());
        // the records Stage A leaves: Fig 4 and Fig 5 from rest only
        java.util.function.UnaryOperator<Rdr097Record> stageAOnly = r -> r.start() == Start.REST && (r.stim().equals("FIG4") || r.stim().equals("FIG5")) ? rest.apply(r) : null;
        var without = Rdr098ScorerTest.score(records(stageAOnly), ALL_STABLE);
        assertEquals(Next.STAGE_R, Rdr098Phase1.next(without));
        var stageR = Rdr098Phase1.stageR();
        var cases = new HashMap<String, java.util.function.UnaryOperator<Rdr097Record>>();
        cases.put("met", r -> r);
        cases.put("S1 over the bar", r -> r.stim().equals("FIG4") ? Rdr097ScorerTest.withCells(r, Rdr098ScorerTest.over4()) : r);
        cases.put("not converged", r -> withOutcome(r, Outcome.NOT_CONVERGED));
        for (var c : cases.entrySet()) {
            java.util.function.UnaryOperator<Rdr097Record> withR = r -> {
                if (stageAOnly.apply(r) != null) return stageAOnly.apply(r);
                boolean isR = stageR.stream().anyMatch(j -> j.stim().name().equals(r.stim()) && j.start() == r.start());
                return isR ? c.getValue().apply(rest.apply(r)) : null;
            };
            for (Verdict v : new Verdict[] {Verdict.STABLE, Verdict.UNSTABLE, Verdict.UNDECIDED, null}) {
                var with = Rdr098ScorerTest.score(records(withR), Rdr098ScorerTest.verdicts(Rdr098ScorerTest.ov("FIG4", Start.START1, v), Rdr098ScorerTest.ov("FIG4", Start.START2, v),
                                                                                         Rdr098ScorerTest.ov("FIG4", Start.START3, v), Rdr098ScorerTest.ov("FIG5", Start.START1, v)));
                String why = c.getKey() + " / " + v;
                assertEquals(Rdr098Scorer.admitted(without), Rdr098Scorer.admitted(with), why);
                assertEquals(Rdr098Scorer.stageB(without), Rdr098Scorer.stageB(with), why);
                assertEquals(Rdr098Scorer.q4Candidate(without), Rdr098Scorer.q4Candidate(with), why);
                assertEquals(Rdr098Phase1.next(without), Rdr098Phase1.next(with), why);
                for (Support support : Support.values()) {
                    assertEquals(Rdr098Scorer.reaches(without, support, baseline, true), Rdr098Scorer.reaches(with, support, baseline, true), why + " " + support);
                    assertEquals(Rdr098Scorer.level(without, support, baseline, true), Rdr098Scorer.level(with, support, baseline, true), why + " " + support);
                }
                var cw = Rdr098Scorer.close(List.of(new Rdr098Scorer.Setting("s", Support.TEXT, without)), baseline, true);
                var cv = Rdr098Scorer.close(List.of(new Rdr098Scorer.Setting("s", Support.TEXT, with)), baseline, true);
                assertEquals(cw.outcome(), cv.outcome(), why);
                assertEquals(cw.levels(), cv.levels(), why);
                assertEquals(cw.q4().stream().map(Rdr098Scorer.Q4Case::setting).toList(), cv.q4().stream().map(Rdr098Scorer.Q4Case::setting).toList(), why);
            }
        }
        // what Stage R does change is its own reading: the robust-tier S1 and S2
        var all = Rdr098ScorerTest.score(records(r -> r.start() == Start.REST || stageR.stream().anyMatch(j -> j.stim().name().equals(r.stim()) && j.start() == r.start()) ? r : null), ALL_STABLE);
        assertEquals(Tri.YES, all.stable().tier(Measure.S1, Tier.ROBUST));
        assertEquals(Tri.UNKNOWN, without.stable().tier(Measure.S1, Tier.ROBUST));
    }

    @Test
    void stageRTextStatesTheRobustTierS1AndS2AndThatNoOutcomeRuleReadsIt() {
        var s = Rdr098Phase1.byLabel("p1-wminus-0.25");
        var text = Rdr098Phase1.stageRText(s, score(setCells("FIG4", REST, Rdr098ScorerTest.skew4())));
        assertTrue(text.contains("S1: rest tier YES, robust tier YES"), text);
        assertTrue(text.contains("S2: rest tier YES, robust tier YES"), text);
        assertTrue(text.contains("FIG4 start3"), text);
        assertTrue(text.contains("FIG5 start1"), text);
        assertTrue(text.contains("text") || text.contains("TEXT"), "the support class is in the record");
        assertTrue(text.contains("Report only"), text);
    }

    // ---------------------------------------------------------------- the check record

    @Test
    void aCheckRecordReadsBackExactlyForEveryReading() {
        var job = new Job(Rdr098Phase1.FIG4, Start.START2);
        for (Reading r : Reading.values()) {
            var c = new Check("p1-wminus-0.2", "FIG4", Start.START2, .02, r, "why\nnot", 3000, .1f, 1e-6, 2.5e-7, 1e-6, 3e-7, 4e-8, 1e-9, .01, 0);
            var back = Check.parse(c.text());
            assertEquals(new Check(c.setting(), c.stim(), c.start(), c.peak(), r, "why not", 3000, (double) .1f, 1e-6, 2.5e-7, 1e-6, 3e-7, 4e-8, 1e-9, .01, 0), back, r.toString());
        }
        var none = Check.none("p1-wminus-0.2", job, Reading.NOT_CONVERGED, "x", 3000);
        var back = Check.parse(none.text());
        assertEquals(Reading.NOT_CONVERGED, back.reading());
        assertTrue(Double.isNaN(back.d1End()));
        assertEquals(Verdict.STABLE, check(Reading.STABLE).verdict());
        assertEquals(Verdict.UNSTABLE, check(Reading.UNSTABLE).verdict());
        for (Reading r : new Reading[] {Reading.UNDECIDED, Reading.NOT_CONVERGED}) {
            assertEquals(Verdict.UNDECIDED, check(r).verdict(), r + " counts as not met, as an undecided verdict does");
        }
    }

    static Check check(Reading r) { return Check.none("s", new Job(Rdr098Phase1.FIG4, Start.REST), r, "", 3000); }

    // ---------------------------------------------------------------- a run that ends not converged

    @Test
    void aProbeStartRunThatEndsNotConvergedIsRecordedAsNotStableAndS1S2AreNotMetAndNothingIsThrown(@TempDir Path root) {
        var s = Rdr098Phase1.byLabel("p1-wminus-0.25");
        var job = new Job(Rdr098Phase1.FIG4, Start.START1);
        var done = Rdr097Runner.runOne(s.setting(), job.stim(), job.start(), Rdr098Phase1.PEAK, root, SHORT);
        assertEquals(Outcome.NOT_CONVERGED, done.record().outcome());
        // the state is on disk but is not an end state: the old path refuses it
        var c = Rdr098Phase1.check(s.setting(), job, root, 1);
        assertEquals(Reading.NOT_CONVERGED, c.reading());
        assertEquals(Verdict.UNDECIDED, c.verdict());
        assertTrue(Files.exists(Rdr098Phase1.checkFile(root, s.label(), job)));
        assertEquals(c, Rdr098Phase1.readCheck(Rdr098Phase1.checkFile(root, s.label(), job)));
        assertEquals(Verdict.UNDECIDED, Rdr098Phase1.verdicts(root, s.label()).get("FIG4", Start.START1, .02));
        assertNull(Rdr098Phase1.verdicts(root, s.label()).get("FIG4", Start.START2, .02), "no check, no verdict");
        // the scorer reads S1 and S2 at that start as not met
        var score = Rdr098Phase1.score(s, root);
        var s1 = score.stable().measures().get(Measure.S1).parts().get(0);
        assertEquals(Tri.NO, s1.starts().get(Start.START1).met());
        assertEquals(Tri.UNKNOWN, s1.starts().get(Start.START2).met(), "a start not run is undecided, not met");
    }

    @Test
    void aConvergedRunIsCheckedOnItsSavedStateAndTheCheckIsSkippedOnASecondCall(@TempDir Path root) throws IOException {
        var s = Rdr098Phase1.byLabel("p1-wminus-0.2");
        var job = new Job(Rdr098Phase1.FIG4, Start.REST);
        var rec = Rdr097Runner.runOne(s.setting(), job.stim(), job.start(), Rdr098Phase1.PEAK, root, SHORT).record();
        withOutcome(rec, Outcome.CONVERGED).write(root); // the capped run's state stands for an end state: the check reads outcome, dt and state
        var c = Rdr098Phase1.check(s.setting(), job, root, 1);
        assertTrue(c.reading() == Reading.STABLE || c.reading() == Reading.UNSTABLE || c.reading() == Reading.UNDECIDED, "a check ran: " + c.reading());
        assertEquals(1.0, c.time(), 0);
        assertEquals(Rdr098Stability.RUN_DT, c.dt(), 0);
        assertEquals(Rdr098Stability.AMPLITUDE, c.d1Start(), 1e-18, "the perturbation's largest entry, none dropped at the top");
        assertTrue(c.d1End() >= 0);
        byte[] bytes = Files.readAllBytes(Rdr098Phase1.checkFile(root, s.label(), job));
        // delete the run record: a check on disk is read back without the run
        Files.delete(Rdr097Record.record(root, s.label(), "FIG4", job.peak(), Start.REST));
        assertEquals(c, Rdr098Phase1.check(s.setting(), job, root, 1));
        assertArrayEquals(bytes, Files.readAllBytes(Rdr098Phase1.checkFile(root, s.label(), job)), "not rewritten");
        var e = assertThrows(IllegalStateException.class, () -> Rdr098Phase1.check(s.setting(), job, root, 3000));
        assertTrue(e.getMessage().contains("not 3000"), e.getMessage());
    }

    @Test
    void aConvergedRunWithAStiffnessHalvingIsCheckedAtTheRecordsOwnFinalDtAndTheCheckRecordPrintsIt(@TempDir Path root) throws IOException {
        var s = Rdr098Phase1.byLabel("p1-wminus-0.2");
        var job = new Job(Rdr098Phase1.FIG4, Start.REST);
        var rec = Rdr097Runner.runOne(s.setting(), job.stim(), job.start(), Rdr098Phase1.PEAK, root, SHORT).record();
        var r = withOutcome(rec, Outcome.CONVERGED);
        double halved = r.dt() / 2;
        new Rdr097Record(r.setting(), r.stim(), r.start(), r.peak(), r.outcome(), r.t(), halved, r.endT(), r.rerun(), 1, r.lambdaDt(), r.maxDxDt(),
                         r.cells(), r.zMaxV1(), r.zMaxV2(), r.seed(), r.sources(), r.circuit()).write(root);
        var c = Rdr098Phase1.check(s.setting(), job, root, 1);
        assertTrue(c.reading() == Reading.STABLE || c.reading() == Reading.UNSTABLE || c.reading() == Reading.UNDECIDED, "a check ran: " + c.reading());
        assertEquals(halved, c.dt(), 0, "continued at the record's own final dt, not at the run's first");
        assertEquals(.05f, c.dt(), 1e-9);
        assertEquals(1.0, c.time(), 0);
        assertEquals(Rdr098Stability.AMPLITUDE, c.d1Start(), 1e-18);
        var text = Files.readString(Rdr098Phase1.checkFile(root, s.label(), job));
        assertTrue(text.contains("\ndt=" + halved + "\n"), text);
        assertEquals(c, Rdr098Phase1.readCheck(Rdr098Phase1.checkFile(root, s.label(), job)));
    }

    @Test
    void aRecordWhoseDtIsNeitherTheRunsNorItsHalvingIsRefusedNotChecked(@TempDir Path root) {
        var s = Rdr098Phase1.byLabel("p1-wminus-0.2");
        var job = new Job(Rdr098Phase1.FIG4, Start.REST);
        var rec = Rdr097Runner.runOne(s.setting(), job.stim(), job.start(), Rdr098Phase1.PEAK, root, SHORT).record();
        var r = withOutcome(rec, Outcome.CONVERGED);
        // one halving but a dt that is not the run's halved: some other run's record
        new Rdr097Record(r.setting(), r.stim(), r.start(), r.peak(), r.outcome(), r.t(), r.dt() / 3, r.endT(), r.rerun(), 1, r.lambdaDt(), r.maxDxDt(),
                         r.cells(), r.zMaxV1(), r.zMaxV2(), r.seed(), r.sources(), r.circuit()).write(root);
        assertThrows(IllegalStateException.class, () -> Rdr098Phase1.check(s.setting(), job, root, 1));
        assertFalse(Files.exists(Rdr098Phase1.checkFile(root, s.label(), job)), "no check record for a refused run");
    }

    // ---------------------------------------------------------------- the driver on disk

    @Test
    void stageAOnDiskMakesTwoRunsAndTwoChecksRoutesNothingFurtherAndASecondCallMakesNothing(@TempDir Path root) throws IOException {
        var s = Rdr098Phase1.byLabel("p1-wminus-0.25");
        var d = new Rdr098Phase1.Disk(root, SHORT, 2, 1);
        var first = Rdr098Phase1.screen(s, d);
        assertEquals(List.of("A"), first.stages());
        assertEquals(Next.NONE, first.next(), "capped runs do not converge, so S1 and S2 are not met");
        assertEquals(Tri.NO, Rdr098Scorer.stageB(first.score()));
        for (String stim : new String[] {"FIG4", "FIG5"}) {
            assertTrue(Files.exists(Rdr097Record.record(root, s.label(), stim, .02, Start.REST)), stim);
            assertTrue(Files.exists(Rdr097Record.state(root, s.label(), stim, .02, Start.REST)), stim);
            assertEquals(Reading.NOT_CONVERGED, Rdr098Phase1.readCheck(Rdr098Phase1.checkFile(root, s.label(), stim, .02, Start.REST)).reading());
        }
        assertTrue(Files.exists(Rdr097Record.dir(root, s.label()).resolve("screen.txt")));
        assertFalse(Files.exists(Rdr097Record.dir(root, s.label()).resolve("stage-r.txt")));
        var screen = Files.readString(Rdr097Record.dir(root, s.label()).resolve("screen.txt"));
        assertTrue(screen.contains("Stage A check FIG4/rest: NOT_CONVERGED, verdict UNDECIDED"), screen);
        assertTrue(screen.contains("Stage A check FIG5/rest: NOT_CONVERGED, verdict UNDECIDED"), screen);
        var again = d.make(s, "A", Rdr098Phase1.stageA());
        assertEquals(new Made(0, 0), again, "runs and checks on disk are skipped");
        // the first call made them
        var fresh = new Rdr098Phase1.Disk(root.resolve("elsewhere"), SHORT, 1, 1);
        assertEquals(new Made(2, 2), fresh.make(s, "A", Rdr098Phase1.stageA()));
    }

    // ---------------------------------------------------------------- step 4: the layer-6-only diagnostic

    @Test
    void theDiagnosticSettingHasTheSwitchOnV21AtZeroAndTheScaleAsAParameter() {
        assertEquals(0, Rdr098Phase1.DIAG_V21, 0);
        assertArrayEquals(new double[] {1, .25, .2}, Rdr098Phase1.DIAG_SCALES, 0);
        var s = Rdr098Phase1.diagnosticSetting(.25, Rdr098Phase1.DIAG_V21);
        assertTrue(s.fingerprint().contains("layer4NoBottomUp=true"), s.fingerprint());
        assertTrue(s.fingerprint().contains("wMinusScale=0.25"), s.fingerprint());
        assertTrue(s.fingerprint().contains("v21=0.0"), s.fingerprint());
        assertTrue(s.label().contains("v21-0.0") && s.label().contains("0.25"), s.label());
        // the other reading of V21 is its own label and fingerprint, so its records cannot be read as the first's
        var printed = Rdr098Phase1.diagnosticSetting(.25, 1);
        assertNotEquals(s.label(), printed.label());
        assertNotEquals(s.fingerprint(), printed.fingerprint());
        assertTrue(printed.fingerprint().contains("v21=1.0"), printed.fingerprint());
        // at scale 1 the W- scale is not named, as in every fingerprint; the switch still is
        var one = Rdr098Phase1.diagnosticSetting(1, 0);
        assertTrue(one.fingerprint().contains("layer4NoBottomUp=true") && !one.fingerprint().contains("wMinusScale"), one.fingerprint());
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(Params.PRINTED, Options.OFF.withLayer4NoBottomUp(true)), "the switch is not a printed factor");
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(Params.PRINTED, Options.OFF.withWMinusScale(.2).withLayer4NoBottomUp(true)));
    }

    @Test
    void theDiagnosticRunWritesItsReportAndTableAndSkipsARecordOnDisk(@TempDir Path root) throws IOException {
        var first = Rdr098Phase1.diagnose(.25, Rdr098Phase1.DIAG_V21, root, SHORT);
        assertFalse(first.skipped());
        assertEquals(Outcome.NOT_CONVERGED, first.record().outcome());
        assertTrue(first.report().contains("V21 0.0 (V2 feedback into V1 off)"), first.report());
        assertTrue(first.report().contains("not an end state at the stop rate"), first.report());
        assertTrue(first.report().contains("W- scale 0.25"), first.report());
        var lines = first.table().split("\n");
        assertEquals(1 + 51, lines.length, "a header and cells 1 to 51");
        assertTrue(lines[0].contains("V1 layer 4 y largest") && lines[0].contains("V1 layer 2/3 z largest"), lines[0]);
        var label = Rdr098Phase1.diagnosticLabel(.25, 0);
        assertTrue(Files.exists(Rdr097Record.dir(root, label).resolve("FIG4_ATT_OFF.l6only.report.txt")));
        assertTrue(Files.exists(Rdr097Record.dir(root, label).resolve("FIG4_ATT_OFF.l6only.table.tsv")));
        assertEquals(0, first.record().peak(), 0, "attention off");
        var again = Rdr098Phase1.diagnose(.25, 0, root, SHORT);
        assertTrue(again.skipped());
        assertEquals(first.table(), again.table());
        // the other V21 is a separate directory
        var other = Rdr098Phase1.diagnose(.25, 1, root, SHORT);
        assertFalse(other.skipped());
        assertTrue(other.report().contains("V21 1.0 (V2 feedback into V1 on)"), other.report());
    }

    @Test
    void theDiagnosticReadsLayer4YFromTheRebuiltStateNotTheSavedArraysAlone(@TempDir Path root) throws IOException {
        double scale = .25;
        var setting = Rdr098Phase1.diagnosticSetting(scale, Rdr098Phase1.DIAG_V21);
        var stim = Rdr098Phase1.FIG4_OFF;
        // a record on disk (a run cut to t = 2) and then a state stepped much further, so that V1 y is nonzero at an active cell
        Rdr097Runner.runOne(setting, stim, Start.REST, 0, root, SHORT);
        var ref = setting.circuit().build(stim, 0);
        for (int i = 0; i < 300; i++) ref.step(.1);
        double largest = 0;
        for (double y : ref.v1.y) largest = Math.max(largest, Math.abs(y));
        assertTrue(largest > 0, "the stepped copy has a nonzero V1 y");
        Rdr097Record.writeState(Rdr097Record.state(root, setting.label(), stim.name(), 0, Start.REST),
                                Rdr097Record.key(setting.label(), stim.name(), 0, Start.REST), ref);
        // the saved arrays alone leave y at its blank value: this is what the unfixed reader saw
        var raw = setting.circuit().build(stim, 0);
        Rdr097Record.readState(Rdr097Record.state(root, setting.label(), stim.name(), 0, Start.REST),
                               Rdr097Record.key(setting.label(), stim.name(), 0, Start.REST), raw);
        assertNotEquals(ref.v1.y[maxIndex(ref.v1.y)], raw.v1.y[maxIndex(ref.v1.y)], 0, "y is not among the saved arrays");

        var d = Rdr098Phase1.diagnose(scale, Rdr098Phase1.DIAG_V21, root, SHORT);
        assertTrue(d.skipped(), "the record on disk is read back");
        var lines = d.table().split("\n");
        double tableLargest = 0, lineLargest = 0;
        for (int cell = 1; cell <= 51; cell++) {
            var want = Rdr098Phase1.cellRange(ref.v1.y, ref.rows, ref.cols, cell);
            var got = lines[cell].split("\t");
            assertEquals(Integer.toString(cell), got[0]);
            assertEquals(want[0], Double.parseDouble(got[1]), 0, "largest y at cell " + cell);
            assertEquals(want[1], Double.parseDouble(got[2]), 0, "smallest y at cell " + cell);
            tableLargest = Math.max(tableLargest, Math.abs(want[0]));
            tableLargest = Math.max(tableLargest, Math.abs(want[1]));
            if (cell >= 6 && cell <= 43) lineLargest = Math.max(lineLargest, Math.max(Math.abs(want[0]), Math.abs(want[1])));
        }
        assertTrue(lineLargest > 1e-3, "y is clearly nonzero over the line cells, where the stimulus is: " + lineLargest);
        assertTrue(d.report().contains("over the line cells 6 to 43: largest |y| " + lineLargest), d.report());
        var tail = Rdr098Spread.peak(ref.v1.y, ref.rows, ref.cols);
        assertTrue(d.report().contains("largest " + tail.z() + " (row " + tail.row()), d.report());
        System.out.println("rebuilt-y check: largest |y| over the stepped copy " + largest + ", over table cells " + tableLargest
                           + ", over line cells 6 to 43 " + lineLargest + ", tail (cells 47 to 51) largest y " + tail.z() + ", saved-arrays-only y at the same index " + raw.v1.y[maxIndex(ref.v1.y)]);
    }

    private static int maxIndex(double[] a) {
        int best = 0;
        for (int i = 1; i < a.length; i++) if (Math.abs(a[i]) > Math.abs(a[best])) best = i;
        return best;
    }

    @Test
    void theDiagnosticReportStatesTheSettingsSupportClass(@TempDir Path root) {
        var d = Rdr098Phase1.diagnose(.25, Rdr098Phase1.DIAG_V21, root, SHORT);
        assertTrue(d.report().contains("support class: OUTSIDE"), d.report());
        assertEquals(Support.OUTSIDE, Rdr098Phase1.diagnosticSupport(.25, 0));
        assertEquals(Support.OUTSIDE, Rdr098Phase1.diagnosticSupport(1, 1), "the switch alone takes it outside the printed values");
    }

    // ---------------------------------------------------------------- off-decision overrides

    @Test
    void aCappedOrOffDecisionRunMayNotWriteUnderTheDecisionDirectory() {
        String def = Rdr098Phase1.ROOT.toString();
        assertDoesNotThrow(() -> Rdr098Phase1.requireOwnDirectory(null, Rdr098Phase1.DIAG_V21, null));
        assertDoesNotThrow(() -> Rdr098Phase1.requireOwnDirectory(null, Rdr098Phase1.DIAG_V21, def));
        var cap = assertThrows(IllegalStateException.class, () -> Rdr098Phase1.requireOwnDirectory("2", Rdr098Phase1.DIAG_V21, null));
        assertTrue(cap.getMessage().contains("rdr098.phase1.dir"), cap.getMessage());
        assertThrows(IllegalStateException.class, () -> Rdr098Phase1.requireOwnDirectory("2", Rdr098Phase1.DIAG_V21, def), "the default path named again is not an override");
        assertThrows(IllegalStateException.class, () -> Rdr098Phase1.requireOwnDirectory(null, 1, null));
        assertThrows(IllegalStateException.class, () -> Rdr098Phase1.requireOwnDirectory(null, .5, def));
        assertDoesNotThrow(() -> Rdr098Phase1.requireOwnDirectory("2", 1, "/tmp/elsewhere"));
    }
}
