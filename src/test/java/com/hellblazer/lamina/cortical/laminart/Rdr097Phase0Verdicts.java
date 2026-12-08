// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0.Lever;
import com.hellblazer.lamina.cortical.laminart.Rdr097Phase0.Step6Setting;

import java.util.ArrayList;
import java.util.List;

/**
 * The verdict rules of RDR-097 Phase 0 steps 1 to 6 (docs/rdr/RDR-097, Implementation Plan, Phase 0; Failure Modes), as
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

    // ---------------------------------------------------------------- step 5: edge-seeded or V1's own

    /** Step 1's Fig 4 S1, the value step 5 is expected to repeat; a change of more than {@link #STEP5_CHANGE} from it is reported. */
    static final double STEP1_FIG4_S1 = .0382, STEP5_CHANGE = .001;

    enum Step5 {
        /** S1 < 0.02: V1's tail on Fig 4 is seeded by the grid's edges. Step 6 and Phase 2 steps 7 and 8 do not run; Phase 2 runs steps 1 to 6 as accepted. */
        EDGE_SEEDED,
        /** S1 >= 0.02: the tail is V1's own, and step 6 runs. */
        V1_OWN,
        /** The run did not converge: by the Failure Modes rule it is V1's own and step 6 runs. Reported apart, so that its S1 (which the bar does not apply to) is not read as a result. */
        NOT_CONVERGED
    }

    /** Step 5's verdict on its one run: strictly below the bar and converged is edge-seeded; everything else (at or above, NaN, not converged) is V1's own. */
    static Step5 step5(Outcome outcome, double s1) {
        if (outcome != Outcome.CONVERGED) return Step5.NOT_CONVERGED;
        return s1 < Rdr097Measures.SPREAD_BAR ? Step5.EDGE_SEEDED : Step5.V1_OWN;
    }

    /** Whether step 6 (and so Phase 2 steps 7 and 8) runs on a step 5 verdict. */
    static boolean step6Runs(Step5 v) { return v != Step5.EDGE_SEEDED; }

    /** S1 minus step 1's 0.0382: informational, in the record. It never changes {@link #step5}'s verdict. */
    static double step5Change(double s1) { return s1 - STEP1_FIG4_S1; }

    /** Whether the change is more than 0.001 either way (the RDR says it is then reported); a change that cannot be read is reported too. */
    static boolean step5ChangeReported(double s1) {
        double c = step5Change(s1);
        return Double.isNaN(c) || Math.abs(c) > STEP5_CHANGE;
    }

    // ---------------------------------------------------------------- step 6: which settings stop V1's spread

    /**
     * A setting stops V1's own spread when S1 < 0.02 on both figures; a run that does not converge counts as not meeting, whatever
     * its S1.
     */
    static boolean stopsSpread(Outcome outcomeFig4, double s1Fig4, Outcome outcomeFig5, double s1Fig5) {
        return outcomeFig4 == Outcome.CONVERGED && s1Fig4 < Rdr097Measures.SPREAD_BAR
               && outcomeFig5 == Outcome.CONVERGED && s1Fig5 < Rdr097Measures.SPREAD_BAR;
    }

    /** One setting and whether it stops V1's spread ({@link #stopsSpread}). */
    record Step6Result(Step6Setting setting, boolean stops) {}

    private static void checkListedOrder(List<Step6Result> results) {
        var listed = Rdr097Phase0.step6Settings();
        if (results.size() != listed.size()) {
            throw new IllegalArgumentException("step 6 has " + listed.size() + " settings; got " + results.size());
        }
        for (int i = 0; i < listed.size(); i++) {
            if (!listed.get(i).equals(results.get(i).setting())) {
                throw new IllegalArgumentException("result " + i + " is " + results.get(i).setting() + ", the listed order has " + listed.get(i));
            }
        }
    }

    /**
     * From each lever the first setting in the listed order that stops V1's spread (the one nearest the printed value) goes to Phase 2
     * step 7, so at most two go on, V1 T+ before H_V1. {@code results} is all eight settings in {@link Rdr097Phase0#step6Settings}' order.
     * The three peak runs are not here: they decide nothing.
     */
    static List<Step6Setting> toPhase2Step7(List<Step6Result> results) {
        checkListedOrder(results);
        var out = new ArrayList<Step6Setting>();
        for (Lever lever : Lever.values()) {
            for (var r : results) {
                if (r.setting().lever() == lever && r.stops()) {
                    out.add(r.setting());
                    break;
                }
            }
        }
        return List.copyOf(out);
    }

    /** Phase 2 steps 7 and 8 run only if some setting goes on from step 6. */
    static boolean phase2Steps78Run(List<Step6Setting> selected) { return !selected.isEmpty(); }

    /** If no H_V1 setting stops the spread, step 6 is uninformative about H_V1 (reported with the outcome). */
    static boolean uninformativeAboutHV1(List<Step6Result> results) {
        checkListedOrder(results);
        return results.stream().noneMatch(r -> r.setting().lever() == Lever.H_V1 && r.stops());
    }

    /**
     * For a step 6 peak run: an observation, not a finding. True when the run converged, its S1 is below the bar and its line-end level is
     * below a reference level. The RDR names no comparison level; the report uses step 1's Fig 4 run (V21 = 0, printed V1, peak 0.02)
     * and prints both levels. It decides nothing, and no conclusion is drawn from it here.
     */
    static boolean tailFollowsLineLevel(Outcome outcome, double s1, double lineEnd, double referenceLineEnd) {
        return outcome == Outcome.CONVERGED && s1 < Rdr097Measures.SPREAD_BAR && lineEnd < referenceLineEnd;
    }
}
