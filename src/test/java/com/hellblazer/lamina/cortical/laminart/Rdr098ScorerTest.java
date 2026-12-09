// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Cells;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Measure;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Tri;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Records;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Tier;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.Q;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.Support;
import com.hellblazer.lamina.cortical.laminart.Rdr098Scorer.Verdicts;
import com.hellblazer.lamina.cortical.laminart.Rdr098Stability.Verdict;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import static com.hellblazer.lamina.cortical.laminart.Rdr097ScorerTest.fig1;
import static com.hellblazer.lamina.cortical.laminart.Rdr097ScorerTest.fig3;
import static com.hellblazer.lamina.cortical.laminart.Rdr097ScorerTest.flat;
import static com.hellblazer.lamina.cortical.laminart.Rdr097ScorerTest.good4;
import static com.hellblazer.lamina.cortical.laminart.Rdr097ScorerTest.records;
import static com.hellblazer.lamina.cortical.laminart.Rdr097ScorerTest.spread4;
import static com.hellblazer.lamina.cortical.laminart.Rdr097ScorerTest.withCells;
import static com.hellblazer.lamina.cortical.laminart.Rdr097ScorerTest.withOutcome;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link Rdr098Scorer} on hand-built records and verdicts: the stability withholding at both tiers, the modulation
 * withholding (the blank run's result and the blank end state's verdict), the 10000-unit rule, the guard baseline, the support classes, the Stage B gate and admission, and each
 * outcome Q1 to Q5 reached by the case built for it (the Q4 case under both readings of the 10000-unit rule). A "good"
 * record set meets every measure from every start with every end state stable; each test breaks one thing.
 */
class Rdr098ScorerTest {

    static final double PEAK = Rdr097ScorerTest.PEAK;
    static final Tri Y = Tri.YES, N = Tri.NO, U = Tri.UNKNOWN;
    static final Verdict S = Verdict.STABLE, X = Verdict.UNSTABLE, D = Verdict.UNDECIDED;
    static final List<Measure> GUARD = List.of(Measure.G1, Measure.G2, Measure.G3);

    // ---------------------------------------------------------------- verdict lookups

    record Ov(String stim, Start start, Verdict v) {}

    static Ov ov(String stim, Start start, Verdict v) { return new Ov(stim, start, v); }

    /**
     * Every end state stable except the overrides (a null verdict is a missing one). The lookup also checks that the scorer
     * asks at the peak the run was made at: the attention peak for Fig 4, Fig 5 and the blank, 0 for the rest.
     */
    static Verdicts verdicts(Ov... overrides) {
        var m = new HashMap<String, Verdict>();
        for (var o : overrides) m.put(o.stim() + "/" + o.start(), o.v());
        return (stim, start, peak) -> {
            assertEquals(Rdr097Scorer.attentionOn(stim) ? PEAK : 0, peak, 0, "the peak of " + stim);
            var key = stim + "/" + start;
            return m.containsKey(key) ? m.get(key) : S;
        };
    }

    static final Verdicts ALL_STABLE = verdicts();

    // ---------------------------------------------------------------- record cases

    @SafeVarargs
    static UnaryOperator<Rdr097Record> all(UnaryOperator<Rdr097Record>... ops) {
        return r -> {
            for (var op : ops) {
                if (r == null) return null;
                r = op.apply(r);
            }
            return r;
        };
    }

    static UnaryOperator<Rdr097Record> setCells(String stim, Predicate<Start> on, Cells c) {
        return r -> r.stim().equals(stim) && on.test(r.start()) ? withCells(r, c) : r;
    }

    static final Predicate<Start> ANY = s -> true, REST = s -> s == Start.REST, STARTS = Start::probe;

    /** Fig 4 with G4(a) of .05: under the bar of .057, the rest of Fig 4's measures fine. */
    static Cells weak4() { return new Cells(Rdr097MeasuresTest.fig4(.07, .02), flat(0), flat(.2), flat(.2), flat(.2), flat(.2)); }

    /** Fig 4 with V1's row 6 off by .03 on a line cell: R1 fails, everything else on Fig 4 holds. */
    static Cells skew4() {
        var row6 = flat(.2);
        row6[7] = .23;
        var c = good4();
        return new Cells(c.v1(), c.v2(), c.v1Row5(), row6, c.v2Row5(), c.v2Row6());
    }

    static Rdr098Scorer.GuardBaseline baseline() { return Rdr098Scorer.guardBaseline(records(r -> r), PEAK); }

    static Rdr098Scorer.Score score(Records r, Verdicts v) { return Rdr098Scorer.score(r, v, "test", PEAK); }

    static Rdr098Scorer.Score score(Records r, Verdicts v, Verdicts longV) { return Rdr098Scorer.score(r, v, longV, "test", PEAK); }

    static Rdr098Scorer.Level level(Rdr098Scorer.Score s, Support support) { return Rdr098Scorer.level(s, support, baseline(), true); }

    // ---------------------------------------------------------------- the stability withholding

    @Test
    void withEveryEndStateStableTheReadingIsRdr097sAtEveryMeasureAndTier() {
        var records = records(r -> r.stim().equals("FIG4") && r.start() == Start.START1 ? withCells(r, spread4()) : r);
        var s = score(records, ALL_STABLE);
        var base = Rdr097Scorer.score(records, "test", PEAK);
        for (Measure m : Measure.values()) {
            for (Tier t : Tier.values()) {
                assertEquals(base.tier(m, t), s.confirmed().tier(m, t), m + " " + t);
                assertEquals(base.tier(m, t), s.stable().tier(m, t), m + " " + t);
            }
        }
        assertEquals(base.modulation(), s.confirmed().modulation());
    }

    @Test
    void anUnstableOrUndecidedOrMissingEndStateWithholdsEveryMeasureReadFromItAtBothTiers() {
        var records = records(r -> r);
        for (Verdict v : new Verdict[] {X, D, null}) {
            var s = score(records, verdicts(ov("FIG4", Start.REST, v)));
            // everything read from Fig 4's rest end state: both tiers, since the robust tier needs the rest start too
            for (Measure m : new Measure[] {Measure.S1, Measure.S2, Measure.R1, Measure.R2, Measure.G4A}) {
                assertEquals(N, s.stable().tier(m, Tier.REST), v + " " + m + " rest");
                assertEquals(N, s.stable().tier(m, Tier.ROBUST), v + " " + m + " robust");
            }
            // what Fig 5 and the guard read is untouched
            for (Measure m : new Measure[] {Measure.G5A, Measure.G5B, Measure.G1, Measure.G2, Measure.G3}) {
                assertEquals(Y, s.stable().tier(m, Tier.REST), v + " " + m);
                assertEquals(Y, s.stable().tier(m, Tier.ROBUST), v + " " + m);
            }
        }
    }

    @Test
    void aVerdictOnOneFigureWithholdsOnlyThatFiguresPartOfS1ToR2() {
        var s = score(records(r -> r), verdicts(ov("FIG5", Start.REST, X)));
        var s1 = s.stable().measures().get(Measure.S1);
        assertEquals(Y, s1.parts().get(0).rest(), "the Fig 4 part");
        assertEquals(N, s1.parts().get(1).rest(), "the Fig 5 part");
        assertEquals(N, s1.rest());
        assertEquals(Y, s.stable().tier(Measure.G4A, Tier.ROBUST));
    }

    @Test
    void anEndStateOfACountingStartWithholdsOnlyThatStartSoTheRobustTierNeedsTwoStableOfFig4sThree() {
        var records = records(r -> r);
        var one = score(records, verdicts(ov("FIG4", Start.START1, X)));
        assertEquals(Y, one.stable().tier(Measure.S1, Tier.REST));
        assertEquals(Y, one.stable().tier(Measure.S1, Tier.ROBUST), "starts 2 and 3 are two stable counting starts");
        for (Verdict v : new Verdict[] {X, D, null}) {
            var two = score(records, verdicts(ov("FIG4", Start.START1, v), ov("FIG4", Start.START3, v)));
            assertEquals(Y, two.stable().tier(Measure.S1, Tier.REST), v + ": rest is read from the rest end state alone");
            assertEquals(N, two.stable().tier(Measure.S1, Tier.ROBUST), v + ": one stable counting start of three is not two");
            assertEquals(N, two.stable().tier(Measure.G4A, Tier.ROBUST));
        }
        // Fig 5 counts start 1 only: its start 2 end state is not read at the robust tier
        var f5 = score(records, verdicts(ov("FIG5", Start.START2, X), ov("FIG5", Start.START3, X)));
        assertEquals(Y, f5.stable().tier(Measure.G5A, Tier.ROBUST));
        var f5b = score(records, verdicts(ov("FIG5", Start.START1, D)));
        assertEquals(N, f5b.stable().tier(Measure.G5A, Tier.ROBUST));
        assertEquals(Y, f5b.stable().tier(Measure.G5A, Tier.REST));
    }

    @Test
    void aGuardCriterionThatReadsTwoStimuliNeedsBothEndStatesOfTheStartStable() {
        var records = records(r -> r);
        // G1 counts start 2 only, and reads FIG1_LOW_FLANKERS and FIG1_LOW_ALONE
        for (String stim : new String[] {"FIG1_LOW_FLANKERS", "FIG1_LOW_ALONE"}) {
            var s = score(records, verdicts(ov(stim, Start.START2, X)));
            assertEquals(Y, s.stable().tier(Measure.G1, Tier.REST), stim);
            assertEquals(N, s.stable().tier(Measure.G1, Tier.ROBUST), stim);
        }
        var rest = score(records, verdicts(ov("FIG1_LOW_ALONE", Start.REST, D)));
        assertEquals(N, rest.stable().tier(Measure.G1, Tier.REST));
        assertEquals(N, rest.stable().tier(Measure.G1, Tier.ROBUST));
        assertEquals(Y, rest.stable().tier(Measure.G2, Tier.REST));
        // G3 reads three stimuli
        var g3 = score(records, verdicts(ov("FIG3C", Start.REST, X)));
        assertEquals(N, g3.stable().tier(Measure.G3, Tier.REST));
    }

    @Test
    void aVerdictNeverTurnsANotMetReadingIntoMetNorAnUnknownOneIntoMet() {
        var failing = records(r -> r.stim().equals("FIG4") ? withCells(r, spread4()) : r);
        var s = score(failing, ALL_STABLE);
        assertEquals(N, s.confirmed().tier(Measure.S1, Tier.REST));
        assertEquals(N, s.confirmed().tier(Measure.S1, Tier.ROBUST));
        var notConverged = records(r -> r.stim().equals("FIG5") && r.start() == Start.REST ? withOutcome(r, LaminartRun.Outcome.NOT_CONVERGED) : r);
        assertEquals(N, score(notConverged, ALL_STABLE).confirmed().tier(Measure.G5A, Tier.REST), "no verdict can grant what the run did not reach");
        var missing = records(r -> r.stim().equals("FIG5") && r.start() == Start.START1 ? null : r);
        var m = score(missing, ALL_STABLE);
        assertEquals(U, m.confirmed().tier(Measure.G5A, Tier.ROBUST), "a missing record stays undecided under stable verdicts");
        // an unstable end state settles a start whose record is not on disk as not met; no verdict at all leaves it undecided
        var withX = score(missing, verdicts(ov("FIG5", Start.START1, X)));
        assertEquals(N, withX.confirmed().tier(Measure.G5A, Tier.ROBUST));
        assertEquals(N, withX.stable().measures().get(Measure.G5A).parts().get(0).starts().get(Start.START1).met());
        var noVerdict = score(missing, verdicts(ov("FIG5", Start.START1, null)));
        assertEquals(U, noVerdict.stable().measures().get(Measure.G5A).parts().get(0).starts().get(Start.START1).met());
        assertEquals(U, noVerdict.confirmed().tier(Measure.G5A, Tier.ROBUST));
        assertEquals(Y, withX.stable().measures().get(Measure.G5A).parts().get(0).starts().get(Start.REST).met());
    }

    // ---------------------------------------------------------------- the modulation check

    static Records withBlank(Records r, Rdr097Record blank) {
        return (stim, start, peak) -> stim.equals("BLANK") ? blank : r.get(stim, start, peak);
    }

    @Test
    void aFailedModulationCheckWithholdsG4aG5aAndG5bAndNothingElse() {
        var failed = withBlank(records(r -> r), Rdr097ScorerTest.rec("BLANK", Start.REST, PEAK, LaminartRun.Outcome.CONVERGED, good4(), .5));
        var s = score(failed, ALL_STABLE);
        assertEquals(N, s.stable().modulation());
        for (Measure m : new Measure[] {Measure.G4A, Measure.G5A, Measure.G5B}) {
            assertEquals(N, s.confirmed().tier(m, Tier.REST), m + " rest");
            assertEquals(N, s.confirmed().tier(m, Tier.ROBUST), m + " robust");
            assertEquals(Y, s.rdr097().tier(m, Tier.REST), m + ": RDR-097 alone reads them met");
        }
        for (Measure m : List.of(Measure.S1, Measure.S2, Measure.R1, Measure.R2, Measure.G1, Measure.G2, Measure.G3)) {
            assertEquals(Y, s.confirmed().tier(m, Tier.REST), m.toString());
            assertEquals(Y, s.confirmed().tier(m, Tier.ROBUST), m.toString());
        }
        // a blank run that did not converge fails the check too
        var nc = withBlank(records(r -> r), Rdr097ScorerTest.rec("BLANK", Start.REST, PEAK, LaminartRun.Outcome.NOT_CONVERGED, good4(), 0));
        assertEquals(N, score(nc, ALL_STABLE).confirmed().tier(Measure.G4A, Tier.REST));
        // V2's zMax counts too
        var v2 = Rdr097ScorerTest.rec("BLANK", Start.REST, PEAK, LaminartRun.Outcome.CONVERGED, good4(), .1);
        var v2Over = new Rdr097Record(v2.setting(), v2.stim(), v2.start(), v2.peak(), v2.outcome(), v2.t(), v2.dt(), v2.endT(), v2.rerun(), v2.halvings(),
                                      v2.lambdaDt(), v2.maxDxDt(), v2.cells(), .1, .21, v2.seed(), v2.sources(), v2.circuit());
        assertEquals(N, score(withBlank(records(r -> r), v2Over), ALL_STABLE).confirmed().tier(Measure.G5B, Tier.REST));
    }

    @Test
    void aPassedModulationCheckAtTheBarWithholdsNothingAndAMissingBlankRunLeavesTheThreeUndecided() {
        var atBar = withBlank(records(r -> r), Rdr097ScorerTest.rec("BLANK", Start.REST, PEAK, LaminartRun.Outcome.CONVERGED, good4(), .2));
        var s = score(atBar, ALL_STABLE);
        assertEquals(Y, s.confirmed().tier(Measure.G4A, Tier.ROBUST));
        Records none = (stim, start, peak) -> stim.equals("BLANK") ? null : records(r -> r).get(stim, start, peak);
        var m = score(none, ALL_STABLE);
        assertEquals(U, m.confirmed().tier(Measure.G4A, Tier.REST));
        assertEquals(U, m.confirmed().tier(Measure.G5B, Tier.ROBUST));
        assertEquals(Y, m.confirmed().tier(Measure.S1, Tier.ROBUST));
        // a measure that is not met stays not met under a missing blank run
        var weak = withBlank(records(setCells("FIG4", ANY, weak4())), null);
        assertEquals(N, score(weak, ALL_STABLE).confirmed().tier(Measure.G4A, Tier.REST));
    }

    // ---------------------------------------------------------------- the blank end state's verdict

    @Test
    void anUnstableUndecidedOrMissingBlankEndStateWithholdsG4aG5aAndG5bAndNothingElse() {
        var records = records(r -> r);
        for (Verdict v : new Verdict[] {X, D, null}) {
            var s = score(records, verdicts(ov("BLANK", Start.REST, v)));
            assertEquals(N, s.stable().modulation(), "" + v);
            assertEquals(Y, s.rdr097().modulation(), "RDR-097's own reading is unchanged: " + v);
            for (Measure m : new Measure[] {Measure.G4A, Measure.G5A, Measure.G5B}) {
                assertEquals(N, s.stable().tier(m, Tier.REST), v + " " + m + " rest");
                assertEquals(N, s.stable().tier(m, Tier.ROBUST), v + " " + m + " robust");
                assertEquals(N, s.confirmed().tier(m, Tier.REST), v + " " + m + " confirmed rest");
                assertEquals(Y, s.rdr097().tier(m, Tier.REST), m + ": RDR-097 alone reads them met");
            }
            for (Measure m : List.of(Measure.S1, Measure.S2, Measure.R1, Measure.R2, Measure.G1, Measure.G2, Measure.G3)) {
                assertEquals(Y, s.confirmed().tier(m, Tier.REST), v + " " + m);
                assertEquals(Y, s.confirmed().tier(m, Tier.ROBUST), v + " " + m);
            }
            assertEquals(v, s.blank());
        }
    }

    @Test
    void aStableBlankEndStateLeavesTheThreeAsTheModulationCheckOfRdr097ReadsThemAtEveryTier() {
        // modulation met, not met and undecided under RDR-097: a stable blank verdict changes none of them
        var met = records(r -> r);
        var failed = withBlank(met, Rdr097ScorerTest.rec("BLANK", Start.REST, PEAK, LaminartRun.Outcome.CONVERGED, good4(), .5));
        Records none = (stim, start, peak) -> stim.equals("BLANK") ? null : met.get(stim, start, peak);
        for (var r : List.of(met, failed, none)) {
            var s = score(r, verdicts(ov("BLANK", Start.REST, S)));
            var base = Rdr097Scorer.score(r, "test", PEAK);
            assertEquals(base.modulation(), s.stable().modulation());
            for (Measure m : new Measure[] {Measure.G4A, Measure.G5A, Measure.G5B}) {
                for (Tier t : Tier.values()) assertEquals(base.tier(m, t).and(base.modulation()), s.stable().tier(m, t), m + " " + t + ": RDR-097's tier with its own modulation check");
            }
        }
    }

    @Test
    void theBlankVerdictOnlyWithholdsItNeverTurnsAnUnmetOrUndecidedReadingIntoMet() {
        var failed = withBlank(records(r -> r), Rdr097ScorerTest.rec("BLANK", Start.REST, PEAK, LaminartRun.Outcome.CONVERGED, good4(), .5));
        for (Verdict v : new Verdict[] {S, X, D, null}) assertEquals(N, score(failed, verdicts(ov("BLANK", Start.REST, v))).stable().tier(Measure.G4A, Tier.REST), "" + v);
        // a missing blank record: stable leaves it undecided, a verdict that is not stable settles it as not met
        Records none = (stim, start, peak) -> stim.equals("BLANK") ? null : records(r -> r).get(stim, start, peak);
        assertEquals(U, score(none, verdicts(ov("BLANK", Start.REST, S))).stable().modulation());
        assertEquals(N, score(none, verdicts(ov("BLANK", Start.REST, X))).stable().modulation());
        // the 10000-unit rule keeps the withholding
        var s = score(records(r -> r), verdicts(ov("BLANK", Start.REST, X)), verdicts());
        assertEquals(N, s.confirmed().tier(Measure.G5A, Tier.REST));
        assertEquals(N, s.confirmed().modulation());
    }

    @Test
    void theBlankVerdictIsAskedAtTheAttentionPeakFromRest() {
        var asked = new java.util.ArrayList<String>();
        Verdicts spy = (stim, start, peak) -> {
            if (stim.equals("BLANK")) asked.add(start + "@" + peak);
            return S;
        };
        score(records(r -> r), spy);
        assertEquals(List.of("REST@" + PEAK), asked);
    }

    // ---------------------------------------------------------------- the guard baseline

    /**
     * The tiers RDR-097 Phase 0 step 0 recorded for the printed model (docs/laminart/rdr-097/scores/p0-step0-printed.txt):
     * the guard met from rest, G2 at the robust tier too, G1 and G3 not; no other measure met. Written out here, so the
     * test fails if the baseline's records or reading change, and does not compare the scorer with itself.
     */
    @Test
    void theGuardBaselineIsTheTiersRdr097RecordedForThePrintedModel() {
        var baseline = Rdr098Scorer.printedBaseline();
        assertEquals(Y, baseline.tier(Measure.G1, Tier.REST));
        assertEquals(N, baseline.tier(Measure.G1, Tier.ROBUST));
        assertEquals(Y, baseline.tier(Measure.G2, Tier.REST));
        assertEquals(Y, baseline.tier(Measure.G2, Tier.ROBUST));
        assertEquals(Y, baseline.tier(Measure.G3, Tier.REST));
        assertEquals(N, baseline.tier(Measure.G3, Tier.ROBUST));
        for (Measure m : new Measure[] {Measure.S1, Measure.S2, Measure.R1, Measure.R2, Measure.G4A, Measure.G5A, Measure.G5B}) {
            for (Tier t : Tier.values()) assertEquals(N, baseline.tier(m, t), "the printed model meets " + m + " at no tier: " + t);
        }
        assertEquals(U, baseline.score().modulation(), "the printed baseline has no blank run");
    }

    /** The table of the committed score file is read back and compared with the baseline's tiers, measure by measure. */
    @Test
    void theGuardBaselineMatchesTheCommittedScoreTextOfStep0() throws java.io.IOException {
        var text = java.nio.file.Files.readString(java.nio.file.Path.of("docs/laminart/rdr-097/scores/p0-step0-printed.txt"));
        var baseline = Rdr098Scorer.printedBaseline();
        int seen = 0;
        for (String line : text.split("\n")) {
            var f = line.trim().split("\\s+");
            if (f.length != 3 || !(f[1].equals("YES") || f[1].equals("NO")) || !(f[2].equals("YES") || f[2].equals("NO"))) continue;
            var m = Measure.valueOf(f[0]);
            assertEquals(Tri.valueOf(f[1]), baseline.tier(m, Tier.REST), m + " rest");
            assertEquals(Tri.valueOf(f[2]), baseline.tier(m, Tier.ROBUST), m + " robust");
            seen++;
        }
        assertEquals(Measure.values().length, seen, "every measure's row was found and compared");
    }

    @Test
    void anUnstablePrintedEndStateDoesNotShrinkTheGuardSetAndTheSettingsOwnUnstableGuardStateBreaksItsGuard() {
        var printedRecords = records(r -> r);
        var baseline = Rdr098Scorer.guardBaseline(printedRecords, PEAK);
        var plain = Rdr097Scorer.score(printedRecords, "printed", PEAK);
        for (Measure g : GUARD) {
            for (Tier t : Tier.values()) assertEquals(plain.tier(g, t), baseline.tier(g, t));
        }
        // the printed model run as a setting with an unstable G1 end state: its own G1 is withheld, the baseline's is not
        var asSetting = score(printedRecords, verdicts(ov("FIG1_LOW_FLANKERS", Start.REST, X)));
        assertEquals(N, asSetting.confirmed().tier(Measure.G1, Tier.REST));
        assertEquals(Y, baseline.tier(Measure.G1, Tier.REST), "the baseline is unchanged: it never takes a verdict");
        assertEquals(Y, Rdr098Scorer.guardBaseline(printedRecords, PEAK).tier(Measure.G1, Tier.REST));
        assertEquals(N, Rdr098Scorer.guard(asSetting, baseline, Tier.REST), "the setting's own guard end state is unstable");
        assertEquals(N, Rdr098Scorer.guard(asSetting, baseline, Tier.ROBUST));
        var stable = score(printedRecords, ALL_STABLE);
        assertEquals(Y, Rdr098Scorer.guard(stable, baseline, Tier.REST));
        assertEquals(Y, Rdr098Scorer.guard(stable, baseline, Tier.ROBUST));
    }

    @Test
    void theGuardComposesAsRdr097sDoesARobustClaimAlsoNeedsTheRestGuard() {
        var baseline = baseline();
        var breaksG3AtRest = score(records(r -> r.stim().equals("FIG3B") && r.start() == Start.REST ? withCells(r, fig3(.9)) : r), ALL_STABLE);
        assertEquals(Rdr097Scorer.guard(breaksG3AtRest.rdr097(), baseline.score(), Tier.ROBUST), Rdr098Scorer.guard(breaksG3AtRest, baseline, Tier.ROBUST));
        assertEquals(N, Rdr098Scorer.guard(breaksG3AtRest, baseline, Tier.ROBUST));
    }

    // ---------------------------------------------------------------- support classes

    static final Params P = Params.PRINTED;
    static final Options O = Options.OFF;

    @Test
    void thePrintedModelIsPrintedAndV2TPlusAtEitherPrintedReadingIsPrintedToo() {
        assertEquals(Support.PRINTED, Rdr098Scorer.support(P, O));
        assertEquals(Support.PRINTED, Rdr098Scorer.support(P.withTPlusV2Scale(.625), O), "0.625 alone");
        assertEquals(Support.PRINTED, Rdr098Scorer.support(P.withTPlusV2Scale(1.0), O), "1.0 alone");
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P.withTPlusV2Scale(.8), O), "0.8 is RDR-097's variant, not printed");
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P.withTPlusV2Scale(.9), O));
    }

    @Test
    void wMinusAtTheTextsTwoReadingsIsTextWithEveryOtherFactorPrinted() {
        assertEquals(Support.TEXT, Rdr098Scorer.support(P, O.withWMinusScale(.2)));
        assertEquals(Support.TEXT, Rdr098Scorer.support(P, O.withWMinusScale(.25)));
        assertEquals(Support.TEXT, Rdr098Scorer.support(P.withTPlusV2Scale(1.0), O.withWMinusScale(.2)), "V2 T+ 1.0 is printed");
        assertEquals(Support.TEXT, Rdr098Scorer.support(P.withTPlusV2Scale(1.0), O.withWMinusScale(.25)));
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P, O.withWMinusScale(.15)));
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P, O.withWMinusScale(.5)));
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P, O.withWMinusScale(.3)), "no other W- scale is a reading of the text");
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P, O.withWMinusScale(0)));
    }

    @Test
    void anyOtherFactorAwayFromPrintedIsOutsideWhateverWMinusIs() {
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P, O.withWMinusScale(.2).withTPlusV1Scale(1.25)), "text W- plus another factor");
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P, O.withHV1Scale(.7)));
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P, O.withHV2Scale(.8)));
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P.withV21(0), O));
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P.withV12Y(2), O));
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P.withLambda(1.4), O));
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P.withKernelSeed(3), O), "a kernel draw is not the printed reading");
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P, O.withReflect(true)));
    }

    @Test
    void theStep2CombinationsAndEveryOneWithSymmetrisedWAreOutside() {
        var v2 = P.withTPlusV2Scale(1.0);
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(v2, O.withTPlusV1Scale(1.25)), "(a) V1 T+ 1.25");
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(v2, O.withHV1Scale(.7)), "(b) H_V1 0.7");
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(v2, O.withTPlusV1Scale(1.25).withSymmetrisedW(true)), "(c)");
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(v2, O.withHV1Scale(.7).withSymmetrisedW(true)), "(d)");
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P, O.withSymmetrisedW(true)), "symmetrised W alone");
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P, O.withSymmetrisedW(true).withWMinusScale(.2)), "step 3: a text scale with symmetrised W");
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(P, O.withSymmetrisedW(true).withWMinusScale(.25)));
        assertEquals(Support.OUTSIDE, Rdr098Scorer.support(v2, O.withSymmetrisedW(true)));
    }

    // ---------------------------------------------------------------- Stage B gate, admission, Q4 candidate

    @Test
    void theStageBGateAndAdmissionAreMetWhenS1S2R1R2AreMetAtRestOnBothFiguresWithBothEndStatesStable() {
        var s = score(records(r -> r), ALL_STABLE);
        assertEquals(Y, Rdr098Scorer.stageB(s));
        assertEquals(Y, Rdr098Scorer.admitted(s));
        assertEquals(N, Rdr098Scorer.q4Candidate(s), "an admitted setting is not a candidate");
    }

    @Test
    void aStableMissOfAnyOfTheFourOnEitherFigureStopsBothAndOnlyS1AndS2MakeAQ4Candidate() {
        Map<String, Cells> miss = new HashMap<>();
        miss.put("S1 on Fig 4", spread4());
        miss.put("R1 on Fig 4", skew4());
        for (var e : miss.entrySet()) {
            var s = score(records(setCells("FIG4", REST, e.getValue())), ALL_STABLE);
            assertEquals(N, Rdr098Scorer.stageB(s), e.getKey());
            assertEquals(N, Rdr098Scorer.admitted(s), e.getKey());
        }
        var r1 = score(records(setCells("FIG4", REST, skew4())), ALL_STABLE);
        assertEquals(Y, Rdr098Scorer.q4Candidate(r1), "S1 and S2 met, R1 missed, end states stable: a Q4 candidate");
        var s1 = score(records(setCells("FIG4", REST, spread4())), ALL_STABLE);
        assertEquals(N, Rdr098Scorer.q4Candidate(s1), "S1 missed");
        var fig5 = score(records(setCells("FIG5", REST, Rdr097ScorerTest.spread5())), ALL_STABLE);
        assertEquals(N, Rdr098Scorer.stageB(fig5), "Fig 5 counts too");
        assertEquals(N, Rdr098Scorer.q4Candidate(fig5));
    }

    @Test
    void anUnstableUndecidedOrMissingRestEndStateOfEitherFigureStopsTheGateAndAdmission() {
        for (String stim : new String[] {"FIG4", "FIG5"}) {
            for (Verdict v : new Verdict[] {X, D, null}) {
                var s = score(records(r -> r), verdicts(ov(stim, Start.REST, v)));
                assertEquals(N, Rdr098Scorer.stageB(s), stim + " " + v);
                assertEquals(N, Rdr098Scorer.admitted(s), stim + " " + v);
                assertEquals(N, Rdr098Scorer.q4Candidate(s), stim + " " + v + ": S1 and S2 are withheld, so no candidate");
            }
        }
    }

    @Test
    void theGateAndAdmissionReadTheRestTierSoAStartsEndStateOrARobustMissDoesNotStopThem() {
        var unstableStart = score(records(r -> r), verdicts(ov("FIG4", Start.START1, X), ov("FIG4", Start.START2, X), ov("FIG4", Start.START3, X)));
        assertEquals(Y, Rdr098Scorer.stageB(unstableStart));
        assertEquals(Y, Rdr098Scorer.admitted(unstableStart));
        var robustMiss = score(records(setCells("FIG4", STARTS, spread4())), ALL_STABLE);
        assertEquals(Y, Rdr098Scorer.admitted(robustMiss));
        assertEquals(N, robustMiss.confirmed().tier(Measure.S1, Tier.ROBUST));
    }

    @Test
    void aMissingRecordLeavesTheGateUndecided() {
        var s = score(records(r -> r.stim().equals("FIG5") && r.start() == Start.REST ? null : r), ALL_STABLE);
        assertEquals(U, Rdr098Scorer.stageB(s));
        assertEquals(U, Rdr098Scorer.admitted(s));
    }

    // ---------------------------------------------------------------- the 10000-unit rule

    @Test
    void aVerdictOtherThanStableAt10000UnitsWithholdsEveryMeasureReadFromThatRestEndStateOfAnAdmittedSetting() {
        var records = records(r -> r);
        for (Verdict v : new Verdict[] {X, D, null}) {
            var s = score(records, ALL_STABLE, verdicts(ov("FIG4", Start.REST, v)));
            assertEquals(Y, Rdr098Scorer.admitted(s), "admission is decided at 3000 units");
            assertTrue(s.longChecked());
            for (Measure m : new Measure[] {Measure.S1, Measure.S2, Measure.R1, Measure.R2, Measure.G4A}) {
                assertEquals(Y, s.stable().tier(m, Tier.REST), v + " " + m + ": met at 3000 units");
                assertEquals(N, s.confirmed().tier(m, Tier.REST), v + " " + m + " rest");
                assertEquals(N, s.confirmed().tier(m, Tier.ROBUST), v + " " + m + " robust");
            }
            for (Measure m : new Measure[] {Measure.G5A, Measure.G5B, Measure.G1, Measure.G2, Measure.G3}) {
                assertEquals(Y, s.confirmed().tier(m, Tier.REST), v + " " + m);
            }
            var s1 = s.confirmed().measures().get(Measure.S1);
            assertEquals(N, s1.parts().get(0).rest());
            assertEquals(Y, s1.parts().get(1).rest(), "Fig 5's part is read from the other end state");
        }
        var fig5 = score(records, ALL_STABLE, verdicts(ov("FIG5", Start.REST, X)));
        for (Measure m : new Measure[] {Measure.S1, Measure.S2, Measure.R1, Measure.R2, Measure.G5A, Measure.G5B}) {
            assertEquals(N, fig5.confirmed().tier(m, Tier.REST), m.toString());
        }
        assertEquals(Y, fig5.confirmed().tier(Measure.G4A, Tier.ROBUST));
    }

    @Test
    void aStableVerdictAt10000UnitsChangesNothingAndTheAnnouncedVerdictsAreKept() {
        var s = score(records(r -> r), ALL_STABLE, verdicts());
        for (Measure m : Measure.values()) {
            for (Tier t : Tier.values()) assertEquals(s.stable().tier(m, t), s.confirmed().tier(m, t), m + " " + t);
        }
        assertEquals(S, s.fig4Long());
        assertEquals(S, s.fig5Long());
        var u = score(records(r -> r), ALL_STABLE, verdicts(ov("FIG4", Start.REST, D)));
        assertEquals(D, u.fig4Long());
    }

    @Test
    void theRuleAppliesOnlyToAnAdmittedSettingAndNeverGrantsAnything() {
        // not admitted (R1 missed at rest): the 10000-unit lookup is not asked about, and nothing changes
        var records = records(setCells("FIG4", REST, skew4()));
        Verdicts must = (stim, start, peak) -> {
            throw new AssertionError("a setting that is not admitted gets no 10000-unit check");
        };
        var s = score(records, ALL_STABLE, must);
        assertEquals(N, Rdr098Scorer.admitted(s));
        for (Measure m : Measure.values()) {
            for (Tier t : Tier.values()) assertEquals(s.stable().tier(m, t), s.confirmed().tier(m, t), m + " " + t);
        }
        // a measure not met stays not met; a stable verdict never grants it
        var admittedWeak = score(records(setCells("FIG4", ANY, weak4())), ALL_STABLE, verdicts());
        assertEquals(N, admittedWeak.confirmed().tier(Measure.G4A, Tier.REST));
    }

    @Test
    void anAdmittedSettingScoredWithoutItsLongCheckCannotBeGivenAnOutcome() {
        var s = score(records(r -> r), ALL_STABLE);
        assertFalse(s.longChecked());
        assertThrows(IllegalStateException.class, () -> Rdr098Scorer.level(s, Support.PRINTED, baseline(), true));
        // a setting that is not admitted needs none
        var notAdmitted = score(records(setCells("FIG4", REST, skew4())), ALL_STABLE);
        assertEquals(Q.Q4, Rdr098Scorer.level(notAdmitted, Support.PRINTED, baseline(), true).q());
    }

    // ---------------------------------------------------------------- outcomes Q1 to Q5, each by its case

    @Test
    void q1AReadingWithinThePapersMeetingEverythingAtTheRobustTierAndTheGuard() {
        var s = score(records(r -> r), ALL_STABLE, verdicts());
        for (Support support : new Support[] {Support.PRINTED, Support.TEXT}) {
            var l = level(s, support);
            assertEquals(Q.Q1, l.q(), support.toString());
            assertEquals(Tier.ROBUST, l.tier());
            assertTrue(l.decided());
        }
    }

    @Test
    void q1rAsQ1AtTheRestTierOnly() {
        // Fig 4's probe starts miss G4(a): the robust tier of G4(a) fails, the rest tier of all seven holds
        var s = score(records(setCells("FIG4", STARTS, weak4())), ALL_STABLE, verdicts());
        for (Support support : new Support[] {Support.PRINTED, Support.TEXT}) {
            var l = level(s, support);
            assertEquals(Q.Q1R, l.q(), support.toString());
            assertEquals(Tier.REST, l.tier());
        }
        assertEquals(N, s.confirmed().tier(Measure.G4A, Tier.ROBUST));
        assertEquals(Y, s.confirmed().tier(Measure.G4A, Tier.REST));
    }

    @Test
    void q2AsQ1OrQ1rForASettingOutsideThePapers() {
        var q1 = score(records(r -> r), ALL_STABLE, verdicts());
        assertEquals(Q.Q2, level(q1, Support.OUTSIDE).q());
        assertEquals(Tier.ROBUST, level(q1, Support.OUTSIDE).tier());
        var q1r = score(records(setCells("FIG4", STARTS, weak4())), ALL_STABLE, verdicts());
        assertEquals(Q.Q2, level(q1r, Support.OUTSIDE).q());
        assertEquals(Tier.REST, level(q1r, Support.OUTSIDE).tier());
    }

    @Test
    void q3SpreadAndSymmetryClosedAttentionNotWithTheTierNamedAndTheGuardPreserved() {
        // G4(a) misses at every start: S1, S2, R1, R2 and the guard hold at both tiers
        var both = score(records(setCells("FIG4", ANY, weak4())), ALL_STABLE, verdicts());
        for (Support support : Support.values()) {
            var l = level(both, support);
            assertEquals(Q.Q3, l.q(), support.toString());
            assertEquals(Tier.ROBUST, l.tier());
        }
        // the four hold at the rest tier only: Fig 4's probe starts miss S1 and G4(a) misses at rest too
        var restOnly = score(records(r -> r.stim().equals("FIG4") ? withCells(r, r.start() == Start.REST ? weak4() : spread4()) : r), ALL_STABLE, verdicts());
        var l = level(restOnly, Support.PRINTED);
        assertEquals(Q.Q3, l.q());
        assertEquals(Tier.REST, l.tier());
        // one of the three attention measures met is still not all of them
        var g5 = score(records(setCells("FIG5", ANY, new Cells(Rdr097MeasuresTest.fig5(.05, 0, .15, .10), flat(0), flat(.2), flat(.2), flat(.2), flat(.2)))),
                       ALL_STABLE, verdicts());
        assertEquals(Y, g5.confirmed().tier(Measure.G4A, Tier.ROBUST));
        assertEquals(Q.Q3, level(g5, Support.TEXT).q());
    }

    @Test
    void aFailedModulationCheckIsQ3NotQ1BecauseItMakesTheThreeAttentionMeasuresNotMet() {
        var failed = withBlank(records(r -> r), Rdr097ScorerTest.rec("BLANK", Start.REST, PEAK, LaminartRun.Outcome.CONVERGED, good4(), .5));
        var s = score(failed, ALL_STABLE, verdicts());
        assertEquals(Q.Q3, level(s, Support.PRINTED).q());
    }

    @Test
    void q3NeedsTheGuardSoASettingThatBreaksItFallsToQ4() {
        var breaksG2 = score(records(r -> r.stim().equals("FIG1_HIGH_FLANKERS") ? withCells(r, fig1(.9, .9)) : r), ALL_STABLE, verdicts());
        assertEquals(N, Rdr098Scorer.guard(breaksG2, baseline(), Tier.REST));
        var weak = score(records(all(setCells("FIG4", ANY, weak4()), r -> r.stim().equals("FIG1_HIGH_FLANKERS") ? withCells(r, fig1(.9, .9)) : r)),
                         ALL_STABLE, verdicts());
        assertEquals(Q.Q4, level(weak, Support.PRINTED).q(), "S1 and S2 met at rest with stable end states");
        assertEquals(Q.Q4, level(breaksG2, Support.PRINTED).q(), "an admitted setting that breaks the guard is Q4, not Q1 or Q1r");
        assertEquals(Q.Q4, level(breaksG2, Support.OUTSIDE).q());
    }

    @Test
    void anUnstableGuardEndStateOfTheSettingBreaksItsGuardSoItIsNotQ1() {
        var s = score(records(r -> r), verdicts(ov("FIG3A", Start.REST, X)), verdicts());
        assertEquals(N, Rdr098Scorer.guard(s, baseline(), Tier.REST));
        assertEquals(Q.Q4, level(s, Support.PRINTED).q());
    }

    @Test
    void q4SpreadClosedAndSymmetryNotAStableMissOfR1() {
        var s = score(records(setCells("FIG4", REST, skew4())), ALL_STABLE);
        var l = level(s, Support.TEXT);
        assertEquals(Q.Q4, l.q());
        assertNull(l.tier());
        assertEquals(N, Rdr098Scorer.admitted(s));
    }

    @Test
    void q5NothingFoundS1MissedOrAnUndecidedEndState() {
        var s1 = score(records(setCells("FIG4", REST, spread4())), ALL_STABLE);
        assertEquals(Q.Q5, level(s1, Support.PRINTED).q());
        // S1 and S2 met by the readings but Fig 4's rest end state undecided: no stable end state, so not Q4 either
        var undecided = score(records(r -> r), verdicts(ov("FIG4", Start.REST, D)));
        assertEquals(Q.Q5, level(undecided, Support.PRINTED).q());
        assertTrue(level(undecided, Support.PRINTED).decided());
    }

    @Test
    void firstThatAppliesQ1BeforeQ1rBeforeQ2BeforeQ3BeforeQ4() {
        // a setting that meets everything satisfies Q1, Q1r and Q4 as stated: the first is the outcome
        var s = score(records(r -> r), ALL_STABLE, verdicts());
        var reaches = Rdr098Scorer.reaches(s, Support.PRINTED, baseline(), true);
        assertEquals(Y, reaches.get(Q.Q1));
        assertEquals(Y, reaches.get(Q.Q1R));
        assertEquals(N, reaches.get(Q.Q2));
        assertEquals(N, reaches.get(Q.Q3), "Q3 is spread and symmetry closed and attention NOT");
        assertEquals(Y, reaches.get(Q.Q4));
        assertEquals(Q.Q1, level(s, Support.PRINTED).q());
    }

    // ---------------------------------------------------------------- Q4 and the 10000-unit rule: both readings

    @Test
    void theQ4ReadingIsAlwaysPassedAndTheClosingRecordsWhichOneWasApplied() {
        // board ask rdr098-q4-10000: the constant is the proposed reading, which counts such a setting as Q4
        assertTrue(Rdr098Scorer.Q4_COUNTS_10000_UNIT_LOSS);
        var settings = List.of(setting("lost-10000", Support.OUTSIDE, admittedWithLostFig4()));
        var proposed = Rdr098Scorer.close(settings, baseline(), Rdr098Scorer.Q4_COUNTS_10000_UNIT_LOSS);
        assertTrue(proposed.q4Counts10000Loss());
        assertEquals(Q.Q4, proposed.outcome());
        var other = Rdr098Scorer.close(settings, baseline(), !Rdr098Scorer.Q4_COUNTS_10000_UNIT_LOSS);
        assertFalse(other.q4Counts10000Loss());
        assertEquals(Q.Q5, other.outcome());
        // no overload reads the constant on the caller's behalf
        for (var m : Rdr098Scorer.class.getDeclaredMethods()) {
            if (m.getName().equals("level")) assertEquals(4, m.getParameterCount(), "level takes the reading");
            if (m.getName().equals("close")) assertEquals(3, m.getParameterCount(), "close takes the reading");
        }
    }

    static Rdr098Scorer.Score admittedWithLostFig4() {
        return score(records(r -> r), ALL_STABLE, verdicts(ov("FIG4", Start.REST, X)));
    }

    @Test
    void anAdmittedSettingThatLosesAMeasureAt10000UnitsIsQ4UnderTheProposedReading() {
        var s = admittedWithLostFig4();
        assertEquals(Y, Rdr098Scorer.admitted(s));
        var reaches = Rdr098Scorer.reaches(s, Support.PRINTED, baseline(), true);
        assertEquals(N, reaches.get(Q.Q1));
        assertEquals(N, reaches.get(Q.Q1R));
        assertEquals(N, reaches.get(Q.Q3), "the four are withheld by the 10000-unit rule");
        assertEquals(Y, reaches.get(Q.Q4), "Q4's stable end states are the 3000-unit verdicts of the admission record");
        assertEquals(Q.Q4, Rdr098Scorer.level(s, Support.PRINTED, baseline(), true).q());
    }

    @Test
    void theSameSettingIsNotQ4UnderTheOtherReadingAndFallsToQ5() {
        var s = admittedWithLostFig4();
        var reaches = Rdr098Scorer.reaches(s, Support.PRINTED, baseline(), false);
        assertEquals(N, reaches.get(Q.Q4), "the 10000-unit rule withheld S1 and S2");
        assertEquals(Q.Q5, Rdr098Scorer.level(s, Support.PRINTED, baseline(), false).q());
        // a setting with no loss is the same under both readings
        var clean = score(records(setCells("FIG4", REST, skew4())), ALL_STABLE);
        assertEquals(Q.Q4, Rdr098Scorer.level(clean, Support.PRINTED, baseline(), false).q());
        assertEquals(Q.Q4, Rdr098Scorer.level(clean, Support.PRINTED, baseline(), true).q());
        // so is one whose 3000-unit end state was not stable: the readings differ only in what the 10000-unit rule did
        var unstable3000 = score(records(r -> r), verdicts(ov("FIG4", Start.REST, X)));
        assertEquals(Q.Q5, Rdr098Scorer.level(unstable3000, Support.PRINTED, baseline(), true).q());
        assertEquals(Q.Q5, Rdr098Scorer.level(unstable3000, Support.PRINTED, baseline(), false).q());
    }

    // ---------------------------------------------------------------- the closing outcome over settings

    static Rdr098Scorer.Setting setting(String label, Support support, Rdr098Scorer.Score s) { return new Rdr098Scorer.Setting(label, support, s); }

    static Rdr098Scorer.Score q1Score() { return score(records(r -> r), ALL_STABLE, verdicts()); }

    static Rdr098Scorer.Score q3Score() { return score(records(setCells("FIG4", ANY, weak4())), ALL_STABLE, verdicts()); }

    static Rdr098Scorer.Score q4Score() { return score(records(setCells("FIG4", REST, skew4())), ALL_STABLE); }

    static Rdr098Scorer.Score q5Score() { return score(records(setCells("FIG4", REST, spread4())), ALL_STABLE); }

    @Test
    void theClosingOutcomeIsTheFirstOneAnySettingReaches() {
        var settings = List.of(setting("a", Support.OUTSIDE, q3Score()), setting("b", Support.TEXT, q1Score()), setting("c", Support.PRINTED, q5Score()));
        var c = Rdr098Scorer.close(settings, baseline(), true);
        assertEquals(Q.Q1, c.outcome());
        assertTrue(c.decided());
        assertEquals(Q.Q3, c.levels().get("a").q());
        assertEquals(Q.Q1, c.levels().get("b").q());
        assertEquals(Q.Q5, c.levels().get("c").q());
        var outside = Rdr098Scorer.close(List.of(setting("a", Support.OUTSIDE, q1Score()), setting("c", Support.PRINTED, q3Score())), baseline(), true);
        assertEquals(Q.Q2, outside.outcome());
        var q3 = Rdr098Scorer.close(List.of(setting("a", Support.OUTSIDE, q4Score()), setting("c", Support.PRINTED, q3Score())), baseline(), true);
        assertEquals(Q.Q3, q3.outcome());
    }

    @Test
    void q4IsClosedOnlyWhenNoSettingReachesQ1ToQ3AndTheRecordNamesEachQ4SettingAndWhy() {
        var settings = List.of(setting("r1-miss", Support.TEXT, q4Score()), setting("s1-miss", Support.TEXT, q5Score()),
                               setting("lost-10000", Support.OUTSIDE, admittedWithLostFig4()));
        var c = Rdr098Scorer.close(settings, baseline(), true);
        assertEquals(Q.Q4, c.outcome());
        assertTrue(c.decided());
        assertEquals(List.of("r1-miss", "lost-10000"), c.q4().stream().map(Rdr098Scorer.Q4Case::setting).toList());
        var why = c.q4().get(1).reasons();
        assertTrue(why.stream().anyMatch(w -> w.contains("FIG4") && w.contains("10000") && w.contains("UNSTABLE")), why.toString());
        var r1 = c.q4().get(0).reasons();
        assertTrue(r1.stream().anyMatch(w -> w.contains("R1") && w.contains("rest")), r1.toString());
        // under the other reading the lost-10000 setting is Q5 and is not named
        var other = Rdr098Scorer.close(settings, baseline(), false);
        assertEquals(Q.Q4, other.outcome());
        assertEquals(List.of("r1-miss"), other.q4().stream().map(Rdr098Scorer.Q4Case::setting).toList());
        var onlyLost = Rdr098Scorer.close(List.of(setting("lost-10000", Support.OUTSIDE, admittedWithLostFig4())), baseline(), false);
        assertEquals(Q.Q5, onlyLost.outcome());
        assertEquals(Q.Q4, Rdr098Scorer.close(List.of(setting("lost-10000", Support.OUTSIDE, admittedWithLostFig4())), baseline(), true).outcome());
    }

    @Test
    void q5IsClosedWhenNoSettingReachesAnything() {
        var c = Rdr098Scorer.close(List.of(setting("a", Support.PRINTED, q5Score())), baseline(), true);
        assertEquals(Q.Q5, c.outcome());
        assertTrue(c.decided());
        assertTrue(c.q4().isEmpty());
        var none = Rdr098Scorer.close(List.of(), baseline(), true);
        assertEquals(Q.Q5, none.outcome());
    }

    @Test
    void anOutcomeThatAnEarlierOneCouldStillOvertakeIsNotDecided() {
        // Fig 3's rest record is missing: the guard and so Q1 and Q1r are undecided, while Q4 holds
        var records = records(r -> r.stim().equals("FIG3A") && r.start() == Start.REST ? null : r);
        var s = score(records, ALL_STABLE, verdicts());
        var l = level(s, Support.PRINTED);
        assertEquals(Q.Q4, l.q());
        assertFalse(l.decided());
        var c = Rdr098Scorer.close(List.of(setting("a", Support.PRINTED, s)), baseline(), true);
        assertEquals(Q.Q4, c.outcome());
        assertFalse(c.decided());
        var withQ5 = Rdr098Scorer.close(List.of(setting("a", Support.PRINTED, s), setting("b", Support.PRINTED, q5Score())), baseline(), true);
        assertFalse(withQ5.decided());
    }
}
