// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.P0;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.P3;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.P4;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0Verdicts.P5;
import org.junit.jupiter.api.Test;

import static com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome.CONVERGED;
import static com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome.DIVERGED;
import static com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome.NOT_CONVERGED;
import static com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome.READ_AT_T;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
}
