// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.P0;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.P3;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.P4;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.P5;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0.Lever;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0.Step6Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.Step5;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.Step6Result;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome.CONVERGED;
import static com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome.DIVERGED;
import static com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome.NOT_CONVERGED;
import static com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome.READ_AT_T;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Phase 0 verdict rules on hand-built readings, one case per branch of each bead's rule and the edges of each bar. */
class Rdr097Phase0VerdictsTest {

    // ---------------------------------------------------------------- P0 (step 1)

    @Test
    void p0HoldsWhenV1DoesNotSpreadAndV2Does() {
        assertEquals(P0.HOLDS, Rdr097Phase0Verdicts.p0(CONVERGED, .01, .3));
        assertEquals(P0.HOLDS, Rdr097Phase0Verdicts.p0(CONVERGED, -.001, .02), "S2 at the bar is not below it: V2 spreads");
    }

    @Test
    void v1SpreadsWhenS1IsAtOrAboveTheBar() {
        assertEquals(P0.V1_SPREADS, Rdr097Phase0Verdicts.p0(CONVERGED, .02, 0));
        assertEquals(P0.V1_SPREADS, Rdr097Phase0Verdicts.p0(CONVERGED, .2, .5));
        assertEquals(P0.V1_SPREADS, Rdr097Phase0Verdicts.p0(CONVERGED, Double.NaN, .5), "NaN fails closed");
    }

    @Test
    void neitherSpreadsWhenBothAreBelowTheBar() {
        assertEquals(P0.NEITHER_SPREADS, Rdr097Phase0Verdicts.p0(CONVERGED, .019, .019));
        assertEquals(P0.NEITHER_SPREADS, Rdr097Phase0Verdicts.p0(CONVERGED, 0, 0));
    }

    @Test
    void aRunThatDidNotConvergeMeetsNoMeasureAndIsReportedApart() {
        for (Outcome o : new Outcome[] {NOT_CONVERGED, DIVERGED, Outcome.STIFFNESS_UNMET, READ_AT_T}) {
            assertEquals(P0.NOT_CONVERGED, Rdr097Phase0Verdicts.p0(o, 0, 0), o.name());
        }
    }

    @Test
    void alternative3IsTakenWhenEitherFigureSpreadsInV1() {
        assertFalse(Rdr097Phase0Verdicts.alternative3(P0.HOLDS, P0.HOLDS));
        assertFalse(Rdr097Phase0Verdicts.alternative3(P0.HOLDS, P0.NEITHER_SPREADS));
        assertTrue(Rdr097Phase0Verdicts.alternative3(P0.HOLDS, P0.V1_SPREADS));
        assertTrue(Rdr097Phase0Verdicts.alternative3(P0.V1_SPREADS, P0.NEITHER_SPREADS));
        assertTrue(Rdr097Phase0Verdicts.alternative3(P0.NOT_CONVERGED, P0.HOLDS), "the S1 >= 0.02 branch, flagged");
    }

    // ---------------------------------------------------------------- P3 (step 2)

    @Test
    void p3HoldsOnlyWhenS1AndS2BothFallBelowTheBar() {
        assertEquals(P3.HOLDS, Rdr097Phase0Verdicts.p3(CONVERGED, .0, .019));
        assertEquals(P3.DOES_NOT_HOLD, Rdr097Phase0Verdicts.p3(CONVERGED, .0, .02));
        assertEquals(P3.DOES_NOT_HOLD, Rdr097Phase0Verdicts.p3(CONVERGED, .02, 0));
        assertEquals(P3.DOES_NOT_HOLD, Rdr097Phase0Verdicts.p3(CONVERGED, .3, .3));
        assertEquals(P3.DOES_NOT_HOLD, Rdr097Phase0Verdicts.p3(CONVERGED, Double.NaN, 0));
        assertEquals(P3.DOES_NOT_HOLD, Rdr097Phase0Verdicts.p3(NOT_CONVERGED, 0, 0), "a run that did not converge meets no measure");
    }

    // ---------------------------------------------------------------- P4 (step 3)

    static final double[] T = {10, 20, 30, 40, 50};

    @Test
    void tSIsTheFirstSampleWhereS1ExceedsTheBarAndNaNIfNone() {
        assertEquals(30, Rdr097Phase0Verdicts.tS(T, new double[] {0, .02, .0201, .5, .5}), 0, "exceeds: strictly above 0.02");
        assertTrue(Double.isNaN(Rdr097Phase0Verdicts.tS(T, new double[] {0, .02, .0, .01, -1})));
    }

    @Test
    void tLIsTheFirstSampleAtOrBelow1e7AndNaNIfNone() {
        assertEquals(30, Rdr097Phase0Verdicts.tL(T, new double[] {1, 1e-3, 1e-7, 1e-9, 1e-9}), 0, "1e-7 itself is at most 1e-7");
        assertEquals(40, Rdr097Phase0Verdicts.tL(T, new double[] {1, 1, 1.0000001e-7, 1e-8, 1e-9}), 0);
        assertTrue(Double.isNaN(Rdr097Phase0Verdicts.tL(T, new double[] {1, 1, 1, 1, 1})));
        assertTrue(Double.isNaN(Rdr097Phase0Verdicts.tL(T, new double[] {Double.NaN, Double.NaN, 1, 1, 1})), "NaN is not settled");
        assertEquals(10, Rdr097Phase0Verdicts.tL(T, new double[] {0, 0, 0, 0, 0}), 0, "a line that never moves is settled at the first sample");
    }

    @Test
    void p4HoldsIfSpreadAppearsAfterTheLineHasSettled() {
        assertEquals(P4.HOLDS, Rdr097Phase0Verdicts.p4(30, 40));
        assertEquals(P4.DOES_NOT_HOLD, Rdr097Phase0Verdicts.p4(30, 20));
        assertEquals(P4.DOES_NOT_HOLD, Rdr097Phase0Verdicts.p4(30, 30), "t_S > t_L is strict");
    }

    @Test
    void p4HasNoValueWhenTLOrTSDoesNotOccurInTheWindow() {
        assertEquals(P4.NOT_EVALUABLE, Rdr097Phase0Verdicts.p4(Double.NaN, 40));
        assertEquals(P4.NOT_EVALUABLE, Rdr097Phase0Verdicts.p4(30, Double.NaN));
        assertEquals(P4.NOT_EVALUABLE, Rdr097Phase0Verdicts.p4(Double.NaN, Double.NaN));
    }

    @Test
    void p4IsPendingWhenTheTwoRowReadingsDisagree() {
        assertEquals(P4.HOLDS, Rdr097Phase0Verdicts.p4(P4.HOLDS, P4.HOLDS));
        assertEquals(P4.DOES_NOT_HOLD, Rdr097Phase0Verdicts.p4(P4.DOES_NOT_HOLD, P4.DOES_NOT_HOLD));
        assertEquals(P4.NOT_EVALUABLE, Rdr097Phase0Verdicts.p4(P4.NOT_EVALUABLE, P4.NOT_EVALUABLE));
        assertEquals(P4.PENDING, Rdr097Phase0Verdicts.p4(P4.HOLDS, P4.DOES_NOT_HOLD));
        assertEquals(P4.PENDING, Rdr097Phase0Verdicts.p4(P4.DOES_NOT_HOLD, P4.HOLDS));
        assertEquals(P4.PENDING, Rdr097Phase0Verdicts.p4(P4.HOLDS, P4.NOT_EVALUABLE));
    }

    // ---------------------------------------------------------------- P5 (step 4)

    static final double READ_T = 40_000;

    @Test
    void aRecordIsReadAtTheFixedTimeOnlyIfItsOutcomeIsReadAtTAndItsTIsWithinOneStepOfIt() {
        assertTrue(Rdr097Phase0Verdicts.readAtFixedTime(READ_AT_T, 40_000, .1, READ_T));
        assertTrue(Rdr097Phase0Verdicts.readAtFixedTime(READ_AT_T, 40_000.0001, .1, READ_T));
        assertTrue(Rdr097Phase0Verdicts.readAtFixedTime(READ_AT_T, 39_999.95, .1, READ_T));
        assertFalse(Rdr097Phase0Verdicts.readAtFixedTime(READ_AT_T, 40_000.15, .1, READ_T), "more than a step away");
        assertFalse(Rdr097Phase0Verdicts.readAtFixedTime(READ_AT_T, 2, .1, READ_T), "a short or stale record is not the declared run");
        assertFalse(Rdr097Phase0Verdicts.readAtFixedTime(READ_AT_T, Double.NaN, .1, READ_T));
        assertFalse(Rdr097Phase0Verdicts.readAtFixedTime(READ_AT_T, 40_000, Double.NaN, READ_T));
        for (Outcome o : new Outcome[] {CONVERGED, NOT_CONVERGED, DIVERGED, Outcome.STIFFNESS_UNMET}) {
            assertFalse(Rdr097Phase0Verdicts.readAtFixedTime(o, 40_000, .1, READ_T), o.name());
        }
    }

    @Test
    void p5HoldsWhenTheControlIsSymmetricAndThePerturbedRunSplits() {
        assertEquals(P5.HOLDS, Rdr097Phase0Verdicts.p5(true, 1e-9, true, .02, 1e-9));
        assertEquals(P5.HOLDS, Rdr097Phase0Verdicts.p5(true, 0, true, .5, 1), "whatever its rate");
    }

    @Test
    void p5IsUndecidedWheneverTheControlSplitsWhateverThePerturbedRunShows() {
        assertEquals(P5.UNDECIDED_CONTROL_SPLITS, Rdr097Phase0Verdicts.p5(true, .02, true, .5, 0));
        assertEquals(P5.UNDECIDED_CONTROL_SPLITS, Rdr097Phase0Verdicts.p5(true, .02, true, 0, 0));
        assertEquals(P5.UNDECIDED_CONTROL_SPLITS, Rdr097Phase0Verdicts.p5(true, 3, true, 3, 1e-12));
        // the control is read first: the perturbed run's state does not matter once the control splits
        assertEquals(P5.UNDECIDED_CONTROL_SPLITS, Rdr097Phase0Verdicts.p5(true, .02, false, Double.NaN, Double.NaN), "perturbed run diverged");
        assertEquals(P5.UNDECIDED_CONTROL_SPLITS, Rdr097Phase0Verdicts.p5(true, .5, false, 0, 0), "perturbed run ended short");
    }

    @Test
    void theSymmetricStateIsStableOnlyIfThePerturbedRunIsSymmetricAndSettled() {
        assertEquals(P5.STABLE, Rdr097Phase0Verdicts.p5(true, 0, true, .019, 1e-7), "a rate of 1e-7 is at most 1e-7");
        assertEquals(P5.STABLE, Rdr097Phase0Verdicts.p5(true, 0, true, 0, 0));
        assertEquals(P5.UNDECIDED_MOVING, Rdr097Phase0Verdicts.p5(true, 0, true, .019, 1.0001e-7));
        assertEquals(P5.UNDECIDED_MOVING, Rdr097Phase0Verdicts.p5(true, 0, true, 0, .1));
    }

    @Test
    void aRunThatDidNotEndAtTheFixedTimeLeavesP5WithoutAReadingUnlessTheControlAlreadySplits() {
        assertEquals(P5.NOT_EVALUABLE, Rdr097Phase0Verdicts.p5(false, Double.NaN, true, 0, 0), "control diverged");
        assertEquals(P5.NOT_EVALUABLE, Rdr097Phase0Verdicts.p5(false, .5, true, 0, 0), "a control that ended short has no reading to split on");
        assertEquals(P5.NOT_EVALUABLE, Rdr097Phase0Verdicts.p5(true, 0, false, 0, 0), "perturbed run ended short or stiffness-unmet");
        assertEquals(P5.NOT_EVALUABLE, Rdr097Phase0Verdicts.p5(true, 0, true, Double.NaN, 0));
        assertEquals(P5.NOT_EVALUABLE, Rdr097Phase0Verdicts.p5(true, Double.NaN, true, 1, 0));
        assertEquals(P5.NOT_EVALUABLE, Rdr097Phase0Verdicts.p5(true, 0, true, 0, Double.NaN), "a symmetric perturbed run with no rate is not stable");
    }

    // ---------------------------------------------------------------- step 5

    @Test
    void step5SaysTheTailIsSeededByTheEdgesOnlyWhenS1IsStrictlyBelowTheBar() {
        assertEquals(Step5.EDGE_SEEDED, Rdr097Phase0Verdicts.step5(CONVERGED, .0199999));
        assertEquals(Step5.EDGE_SEEDED, Rdr097Phase0Verdicts.step5(CONVERGED, 0));
        assertEquals(Step5.EDGE_SEEDED, Rdr097Phase0Verdicts.step5(CONVERGED, -.01), "a negative S1 is below the bar");
        assertEquals(Step5.V1_OWN, Rdr097Phase0Verdicts.step5(CONVERGED, .02), "S1 = 0.02 is not below it: the tail is V1's own");
        assertEquals(Step5.V1_OWN, Rdr097Phase0Verdicts.step5(CONVERGED, .0200001));
        assertEquals(Step5.V1_OWN, Rdr097Phase0Verdicts.step5(CONVERGED, .0382));
        assertEquals(Step5.V1_OWN, Rdr097Phase0Verdicts.step5(CONVERGED, Double.NaN), "NaN fails closed: not below the bar");
    }

    @Test
    void step5AnUnconvergedRunIsV1sOwnWhateverItsS1() {
        for (Outcome o : new Outcome[] {NOT_CONVERGED, DIVERGED, Outcome.STIFFNESS_UNMET, READ_AT_T}) {
            assertEquals(Step5.NOT_CONVERGED, Rdr097Phase0Verdicts.step5(o, 0), o.name() + " with S1 = 0");
            assertEquals(Step5.NOT_CONVERGED, Rdr097Phase0Verdicts.step5(o, .5), o.name());
        }
    }

    @Test
    void step6RunsOnV1sOwnOrNonConvergenceAndNotWhenTheEdgesSeedTheTail() {
        assertFalse(Rdr097Phase0Verdicts.step6Runs(Step5.EDGE_SEEDED), "step 6 and Phase 2 steps 7 and 8 do not run");
        assertTrue(Rdr097Phase0Verdicts.step6Runs(Step5.V1_OWN));
        assertTrue(Rdr097Phase0Verdicts.step6Runs(Step5.NOT_CONVERGED), "a run that does not converge: the tail is V1's own and step 6 runs");
        assertEquals(3, Step5.values().length, "no pause state: the verdict is the rule's three cases and nothing else");
    }

    @Test
    void step5TheChangeFromStep1IsReportedBeyondOneThousandthAndNeverGatesTheVerdict() {
        assertEquals(0, Rdr097Phase0Verdicts.step5Change(.0382), 1e-15);
        assertEquals(.0382, Rdr097Phase0Verdicts.STEP1_FIG4_S1, 0);
        assertEquals(.01, Rdr097Phase0Verdicts.step5Change(.0482), 1e-12);
        assertEquals(-.0282, Rdr097Phase0Verdicts.step5Change(.01), 1e-12);
        assertFalse(Rdr097Phase0Verdicts.step5ChangeReported(.0382));
        assertFalse(Rdr097Phase0Verdicts.step5ChangeReported(.0391), "0.0009 above: inside");
        assertFalse(Rdr097Phase0Verdicts.step5ChangeReported(.0373), "0.0009 below: inside");
        assertTrue(Rdr097Phase0Verdicts.step5ChangeReported(.0393), "0.0011 above: reported");
        assertTrue(Rdr097Phase0Verdicts.step5ChangeReported(.0371), "0.0011 below: reported");
        assertTrue(Rdr097Phase0Verdicts.step5ChangeReported(Double.NaN), "a change that cannot be read is shown, not passed");
        // the verdict is the rule's alone: a large change and none give the same verdict at the same S1
        assertEquals(Step5.V1_OWN, Rdr097Phase0Verdicts.step5(CONVERGED, .0382), "no change: V1's own");
        assertEquals(Step5.V1_OWN, Rdr097Phase0Verdicts.step5(CONVERGED, .5), "a change of +0.46 is reported, and the verdict is the rule's");
        assertEquals(Step5.EDGE_SEEDED, Rdr097Phase0Verdicts.step5(CONVERGED, .01), "a change of -0.028 is reported, and the rule decides as written");
    }

    // ---------------------------------------------------------------- step 6

    @Test
    void aSettingStopsV1sSpreadOnlyWhenS1IsBelowTheBarOnBothFigures() {
        assertTrue(Rdr097Phase0Verdicts.stopsSpread(CONVERGED, .0199999, CONVERGED, .0199999));
        assertTrue(Rdr097Phase0Verdicts.stopsSpread(CONVERGED, 0, CONVERGED, -.01));
        assertFalse(Rdr097Phase0Verdicts.stopsSpread(CONVERGED, .02, CONVERGED, 0), "Fig 4 at the bar");
        assertFalse(Rdr097Phase0Verdicts.stopsSpread(CONVERGED, 0, CONVERGED, .02), "Fig 5 at the bar");
        assertFalse(Rdr097Phase0Verdicts.stopsSpread(CONVERGED, .0200001, CONVERGED, 0));
        assertFalse(Rdr097Phase0Verdicts.stopsSpread(CONVERGED, 0, CONVERGED, .0200001));
        assertFalse(Rdr097Phase0Verdicts.stopsSpread(CONVERGED, .0382, CONVERGED, .0128), "one figure meeting is not enough");
        assertFalse(Rdr097Phase0Verdicts.stopsSpread(CONVERGED, .0, CONVERGED, Double.NaN));
        assertFalse(Rdr097Phase0Verdicts.stopsSpread(CONVERGED, Double.NaN, CONVERGED, 0));
    }

    @Test
    void aRunThatDidNotConvergeCountsAsNotMeetingEvenWithAnS1UnderTheBar() {
        for (Outcome o : new Outcome[] {NOT_CONVERGED, DIVERGED, Outcome.STIFFNESS_UNMET, READ_AT_T}) {
            assertFalse(Rdr097Phase0Verdicts.stopsSpread(o, 0, CONVERGED, 0), "Fig 4 " + o);
            assertFalse(Rdr097Phase0Verdicts.stopsSpread(CONVERGED, 0, o, 0), "Fig 5 " + o);
            assertFalse(Rdr097Phase0Verdicts.stopsSpread(o, 0, o, 0), "both " + o);
        }
    }

    /** The eight settings in the listed order, each with the verdict {@code stops} gives it. */
    private static List<Step6Result> results(boolean... stops) {
        var settings = Rdr097Phase0.step6Settings();
        assertEquals(settings.size(), stops.length);
        var out = new ArrayList<Step6Result>();
        for (int i = 0; i < stops.length; i++) out.add(new Step6Result(settings.get(i), stops[i]));
        return out;
    }

    private static List<Step6Setting> sel(Step6Result... rs) { return List.of(rs).stream().map(Step6Result::setting).toList(); }

    @Test
    void theListedOrderIsT125T15T2ThenH09H08H07H06H05() {
        var s = Rdr097Phase0.step6Settings();
        assertEquals(List.of(Lever.V1_TPLUS, Lever.V1_TPLUS, Lever.V1_TPLUS, Lever.H_V1, Lever.H_V1, Lever.H_V1, Lever.H_V1, Lever.H_V1),
                     s.stream().map(Step6Setting::lever).toList());
        assertEquals(List.of(1.25, 1.5, 2.0, .9, .8, .7, .6, .5), s.stream().map(Step6Setting::scale).toList());
    }

    @Test
    void fromEachLeverTheFirstSettingInTheListedOrderGoesOnNotTheStrongest() {
        // T+: 1.25 no, 1.5 yes, 2.0 yes -> 1.5. H_V1: .9 no, .8 no, .7 yes, .6 yes, .5 yes -> .7
        var r = results(false, true, true, false, false, true, true, true);
        var got = Rdr097Phase0Verdicts.toPhase2Step7(r);
        assertEquals(List.of(r.get(1).setting(), r.get(5).setting()), got);
        assertEquals(2, got.size(), "at most two go on");
        assertTrue(Rdr097Phase0Verdicts.phase2Steps78Run(got));
    }

    @Test
    void theNearestSettingWinsEvenWhenEveryLaterOneAlsoStops() {
        var r = results(true, true, true, true, true, true, true, true);
        assertEquals(List.of(r.get(0).setting(), r.get(3).setting()), Rdr097Phase0Verdicts.toPhase2Step7(r), "T+ 1.25 and H_V1 0.9");
    }

    @Test
    void oneLeverAloneSendsOneSetting() {
        var tOnly = results(false, false, true, false, false, false, false, false);
        assertEquals(List.of(tOnly.get(2).setting()), Rdr097Phase0Verdicts.toPhase2Step7(tOnly));
        var hOnly = results(false, false, false, false, false, false, false, true);
        assertEquals(List.of(hOnly.get(7).setting()), Rdr097Phase0Verdicts.toPhase2Step7(hOnly));
        assertTrue(Rdr097Phase0Verdicts.phase2Steps78Run(Rdr097Phase0Verdicts.toPhase2Step7(hOnly)));
    }

    @Test
    void ifNoSettingStopsTheSpreadPhase2Steps7And8DoNotRun() {
        var none = results(false, false, false, false, false, false, false, false);
        var got = Rdr097Phase0Verdicts.toPhase2Step7(none);
        assertEquals(List.of(), got);
        assertFalse(Rdr097Phase0Verdicts.phase2Steps78Run(got));
        assertTrue(Rdr097Phase0Verdicts.uninformativeAboutHV1(none));
    }

    @Test
    void noHV1SettingPassingIsUninformativeAboutHV1WhateverTheTPlusSettingsDid() {
        assertTrue(Rdr097Phase0Verdicts.uninformativeAboutHV1(results(true, true, true, false, false, false, false, false)));
        assertFalse(Rdr097Phase0Verdicts.uninformativeAboutHV1(results(false, false, false, false, false, false, false, true)));
        assertFalse(Rdr097Phase0Verdicts.uninformativeAboutHV1(results(true, false, false, true, false, false, false, false)));
    }

    @Test
    void theSelectorRefusesResultsOutOfTheListedOrderOrIncomplete() {
        var r = new ArrayList<>(results(true, true, true, true, true, true, true, true));
        var swapped = new ArrayList<>(r);
        swapped.set(0, r.get(1));
        swapped.set(1, r.get(0));
        assertThrows(IllegalArgumentException.class, () -> Rdr097Phase0Verdicts.toPhase2Step7(swapped));
        assertThrows(IllegalArgumentException.class, () -> Rdr097Phase0Verdicts.toPhase2Step7(r.subList(0, 7)));
        assertThrows(IllegalArgumentException.class, () -> Rdr097Phase0Verdicts.uninformativeAboutHV1(r.subList(0, 7)));
    }

    @Test
    void aLargerPeakThatLowersTheLineEndLevelAndBringsS1UnderTheBarIsFlaggedAndOtherwiseNot() {
        // reference line-end level at peak 0.02 under V21 = 0 is 0.30
        assertTrue(Rdr097Phase0Verdicts.tailFollowsLineLevel(CONVERGED, .0199999, .25, .30));
        assertFalse(Rdr097Phase0Verdicts.tailFollowsLineLevel(CONVERGED, .02, .25, .30), "S1 at the bar is not below it");
        assertFalse(Rdr097Phase0Verdicts.tailFollowsLineLevel(CONVERGED, .01, .30, .30), "the level did not fall");
        assertFalse(Rdr097Phase0Verdicts.tailFollowsLineLevel(CONVERGED, .01, .35, .30), "the level rose");
        assertFalse(Rdr097Phase0Verdicts.tailFollowsLineLevel(NOT_CONVERGED, .01, .25, .30), "a run that did not converge shows nothing");
        assertFalse(Rdr097Phase0Verdicts.tailFollowsLineLevel(CONVERGED, .01, Double.NaN, .30));
        assertFalse(Rdr097Phase0Verdicts.tailFollowsLineLevel(CONVERGED, .01, .25, Double.NaN));
    }
}
