// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;

/**
 * The verdict rules of RDR-097 Phase 0 steps 1 to 4 (docs/rdr/RDR-097, Implementation Plan, Phase 0; Failure Modes), as
 * pure functions over what the runs read. Every bar is the RDR's and is read from {@link Rdr097Measures}
 * ({@link Rdr097Measures#SPREAD_BAR}, {@link Rdr097Measures#ASYMMETRY_BAR}) or {@link LaminartGateRuns#CONVERGED} (1e-7, the
 * rate a settled run is at or below); none is set here.
 *
 * <p>Where the RDR's text leaves a case without a verdict the function returns {@code NOT_EVALUABLE} or {@code PENDING}
 * and says so; it never picks one. Those cases need a board ask before the result is used.
 */
final class Rdr097Phase0Verdicts {

    private Rdr097Phase0Verdicts() {}

    /** The rate at or below which the line has settled (t_L) and the symmetric state is called stable (step 4). */
    static final double SETTLED = LaminartGateRuns.CONVERGED;

    // ---------------------------------------------------------------- step 1: P0

    enum P0 {
        /** S1 < 0.02 and S2 >= 0.02: V1 does not spread by itself and V2 still does. */
        HOLDS,
        /** S1 >= 0.02: V1 has its own spread (the Alternative 3 branch; no outcome is recorded). */
        V1_SPREADS,
        /** S1 < 0.02 and S2 < 0.02: neither area spreads without the coupling; record it and proceed. */
        NEITHER_SPREADS,
        /**
         * The run did not converge by t = 40000, so by the Failure Modes rule it meets no measure and S1 does not meet
         * its bar: it takes the S1 >= 0.02 branch. Reported apart so that the branch is not taken unseen.
         */
        NOT_CONVERGED
    }

    /** P0 on one figure from its V21 = 0 run: the outcome and the readings S1, S2. */
    static P0 p0(Outcome outcome, double s1, double s2) {
        if (outcome != Outcome.CONVERGED) return P0.NOT_CONVERGED;
        if (!(s1 < Rdr097Measures.SPREAD_BAR)) return P0.V1_SPREADS;
        return s2 >= Rdr097Measures.SPREAD_BAR ? P0.HOLDS : P0.NEITHER_SPREADS;
    }

    /** Whether either figure sends the RDR to Alternative 3: revised for V1 levers and re-gated before Phase 2. */
    static boolean alternative3(P0... figures) {
        for (P0 p : figures) if (p == P0.V1_SPREADS || p == P0.NOT_CONVERGED) return true;
        return false;
    }

    // ---------------------------------------------------------------- step 2: P3

    enum P3 { HOLDS, DOES_NOT_HOLD }

    /**
     * P3 from the padded Fig 4 run: holds when S1 and S2 both fall below 0.02. A run that did not converge meets no
     * measure (Failure Modes), so P3 does not hold on it.
     */
    static P3 p3(Outcome outcome, double s1, double s2) {
        boolean met = outcome == Outcome.CONVERGED && s1 < Rdr097Measures.SPREAD_BAR && s2 < Rdr097Measures.SPREAD_BAR;
        return met ? P3.HOLDS : P3.DOES_NOT_HOLD;
    }

    // ---------------------------------------------------------------- step 3: P4

    /** t_S: the first sample at which S1 exceeds 0.02; NaN if none does. */
    static double tS(double[] t, double[] s1) {
        for (int i = 0; i < t.length; i++) if (s1[i] > Rdr097Measures.SPREAD_BAR) return t[i];
        return Double.NaN;
    }

    /** t_L: the first sample at which {@code rate} (the largest rate over the line's cells) is at most 1e-7; NaN if none is. */
    static double tL(double[] t, double[] rate) {
        for (int i = 0; i < t.length; i++) if (rate[i] <= SETTLED) return t[i];
        return Double.NaN;
    }

    enum P4 {
        HOLDS, DOES_NOT_HOLD,
        /** t_L or t_S does not occur in the sampled window, so t_S > t_L has no value: the RDR gives no rule for it. */
        NOT_EVALUABLE,
        /** The two readings of "every rate on cells 6 to 43" give different verdicts: a board ask for Sam, P4 pending. */
        PENDING
    }

    /** P4 on one reading of t_L: holds if t_S > t_L. */
    static P4 p4(double tL, double tS) {
        if (Double.isNaN(tL) || Double.isNaN(tS)) return P4.NOT_EVALUABLE;
        return tS > tL ? P4.HOLDS : P4.DOES_NOT_HOLD;
    }

    /** P4 from both readings: their common verdict, or PENDING when they differ. */
    static P4 p4(P4 rows56, P4 allRows) { return rows56 == allRows ? rows56 : P4.PENDING; }

    // ---------------------------------------------------------------- step 4: P5

    /**
     * Whether a step-4 record was read at the fixed time: outcome READ_AT_T and its t within one step of {@code readT}. A
     * record that ended short, or at another time, is not the declared run and has no reading of R2 at {@code readT}.
     */
    static boolean readAtFixedTime(Outcome outcome, double t, double dt, double readT) {
        return outcome == Outcome.READ_AT_T && Math.abs(t - readT) < dt;
    }

    enum P5 {
        /** The perturbed run's R2 >= 0.02: the symmetric state is unstable. */
        HOLDS,
        /** R2 < 0.02 and the largest rate <= 1e-7: the symmetric state is stable; the printed model's asymmetry comes from the digitized W. */
        STABLE,
        /** The control's R2 >= 0.02: the copy splits the rows with no perturbation, so P5 is undecided whatever the perturbed run shows. */
        UNDECIDED_CONTROL_SPLITS,
        /** The perturbed run's R2 < 0.02 and it is still moving (largest rate above 1e-7). */
        UNDECIDED_MOVING,
        /** A run that P5 needs ended other than at t = 40000 (diverged, stiffness unmet, short or stale): no reading of R2 there. The RDR gives no rule. */
        NOT_EVALUABLE
    }

    /**
     * P5 from the control and the perturbed run (both Fig 4, symmetrised W, read at t = 40000, see {@link #readAtFixedTime}):
     * whether each was read there, R2, and for the perturbed run its largest rate. The control is read first: if it was read and
     * its R2 is at or above the bar, P5 is undecided whatever the perturbed run shows (a perturbed run that diverged or ended short
     * included); a control that was not read has no R2 to split on.
     */
    static P5 p5(boolean controlRead, double controlR2, boolean perturbedRead, double perturbedR2, double perturbedMaxRate) {
        if (!controlRead || Double.isNaN(controlR2)) return P5.NOT_EVALUABLE;
        if (controlR2 >= Rdr097Measures.ASYMMETRY_BAR) return P5.UNDECIDED_CONTROL_SPLITS;
        if (!perturbedRead || Double.isNaN(perturbedR2)) return P5.NOT_EVALUABLE;
        if (perturbedR2 >= Rdr097Measures.ASYMMETRY_BAR) return P5.HOLDS;
        if (Double.isNaN(perturbedMaxRate)) return P5.NOT_EVALUABLE;
        return perturbedMaxRate <= SETTLED ? P5.STABLE : P5.UNDECIDED_MOVING;
    }
}
