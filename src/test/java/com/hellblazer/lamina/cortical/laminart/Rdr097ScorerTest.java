// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Cells;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Measure;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Tri;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Records;
import com.hellblazer.lamina.cortical.laminart.Rdr097Scorer.Tier;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.function.UnaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The scorer on hand-built run records: every measure at both tiers, the per-figure reading of S1, S2, R1 and R2 with each
 * figure's own counting starts, a run that does not converge, a missing record, the guard, A and the modulation check.
 * A "good" set meets every measure at every start; each test breaks one thing.
 */
class Rdr097ScorerTest {

    static final double PEAK = .02;
    static final Tri Y = Tri.YES, N = Tri.NO, U = Tri.UNKNOWN;

    // ---------------------------------------------------------------- hand-built records

    static double[] flat(double v) { return Rdr097MeasuresTest.flat(v); }

    /** A Fig 4 cell set that meets S1, S2, R1, R2 and G4(a) (.1 first third, .02 last third, 0 at 47-51, rows equal). */
    static Cells good4() {
        double[] c = Rdr097MeasuresTest.fig4(.1, .02);
        return new Cells(c, c.clone(), flat(.2), flat(.2), flat(.2), flat(.2));
    }

    /** A Fig 5 cell set that meets S1, S2, R1, R2, G5(a) (.1) and G5(b) (.1). */
    static Cells good5() {
        double[] c = Rdr097MeasuresTest.fig5(.1, 0, .2, .1);
        return new Cells(c, c.clone(), flat(.2), flat(.2), flat(.2), flat(.2));
    }

    static Cells one(double[] v1) { return new Cells(v1, v1, new double[0], new double[0], new double[0], new double[0]); }

    static Cells fig1(double a17, double a18) { return one(Rdr097MeasuresTest.fig1(a17, a18)); }

    static Cells fig3(double v) { return one(new double[] {v}); }

    static Rdr097Record rec(String stim, Start start, double peak, Outcome outcome, Cells cells, double zMax) {
        return new Rdr097Record("test", stim, start, peak, outcome, 100, .1, 100, false, 0, new double[4], .001, cells, zMax, zMax,
                                start.probe() ? 7 : 0, start.probe() ? "printed:X@1.0000" : null, "test-circuit");
    }

    /** The cell sets of the good stimuli. */
    static Map<String, Cells> goodCells() {
        var m = new HashMap<String, Cells>();
        m.put("FIG4", good4());
        m.put("FIG5", good5());
        m.put("FIG4_ATT_OFF", new Cells(Rdr097MeasuresTest.fig4(.04, .02), flat(0), flat(0), flat(0), flat(0), flat(0)));
        m.put("FIG1_LOW_FLANKERS", fig1(.3, .4));
        m.put("FIG1_LOW_ALONE", fig1(.2, .3));
        m.put("FIG1_HIGH_FLANKERS", fig1(.1, .2));
        m.put("FIG1_HIGH_ALONE", fig1(.2, .3));
        m.put("FIG3A", fig3(.4));
        m.put("FIG3B", fig3(.1));
        m.put("FIG3C", fig3(.2));
        return m;
    }

    /** An in-memory record set, every stimulus at rest and starts 1 to 3, all converged; {@code edit} may change or remove (null) one. */
    static Records records(UnaryOperator<Rdr097Record> edit) {
        var map = new HashMap<String, Rdr097Record>();
        for (var e : goodCells().entrySet()) {
            for (Start s : Start.values()) {
                double peak = Rdr097Scorer.attentionOn(e.getKey()) ? PEAK : 0;
                var r = rec(e.getKey(), s, peak, Outcome.CONVERGED, e.getValue(), 0);
                r = edit.apply(r);
                if (r != null) map.put(key(e.getKey(), s, peak), r);
            }
        }
        var blank = rec("BLANK", Start.REST, PEAK, Outcome.CONVERGED, good4(), .1);
        map.put(key("BLANK", Start.REST, PEAK), blank);
        return (stim, start, peak) -> map.get(key(stim, start, peak));
    }

    static String key(String stim, Start s, double peak) { return stim + "/" + s + "/" + peak; }

    static Rdr097Record withCells(Rdr097Record r, Cells c) {
        return new Rdr097Record(r.setting(), r.stim(), r.start(), r.peak(), r.outcome(), r.t(), r.dt(), r.endT(), r.rerun(), r.halvings(),
                                r.lambdaDt(), r.maxDxDt(), c, r.zMaxV1(), r.zMaxV2(), r.seed(), r.sources(), r.circuit());
    }

    static Rdr097Record withOutcome(Rdr097Record r, Outcome o) {
        return new Rdr097Record(r.setting(), r.stim(), r.start(), r.peak(), o, r.t(), r.dt(), r.endT(), r.rerun(), r.halvings(),
                                r.lambdaDt(), r.maxDxDt(), r.cells(), r.zMaxV1(), r.zMaxV2(), r.seed(), r.sources(), r.circuit());
    }

    /** V1 readout of a Fig 4 set with S1 failing: cells 47 to 51 at .1. */
    static Cells spread4() {
        var c = good4();
        double[] v1 = c.v1().clone();
        for (int i = 46; i < 51; i++) v1[i] = .1;
        return new Cells(v1, c.v2(), c.v1Row5(), c.v1Row6(), c.v2Row5(), c.v2Row6());
    }

    static Rdr097Scorer.Score score(Records r) { return Rdr097Scorer.score(r, "test", PEAK); }

    // ---------------------------------------------------------------- the good set

    @Test
    void aSettingThatMeetsEverythingFromEveryStartMeetsEveryMeasureAtBothTiers() {
        var s = score(records(r -> r));
        for (Measure m : Measure.values()) {
            assertEquals(Y, s.tier(m, Tier.REST), m + " rest");
            assertEquals(Y, s.tier(m, Tier.ROBUST), m + " robust");
        }
        assertEquals((.1 - .02) - (.04 - .02), s.attentionGain(), 1e-12, "A: G4(a) on minus off, from rest");
        assertEquals(Y, s.modulation());
        assertEquals(2, s.measures().get(Measure.S1).parts().size(), "S1 is read on Fig 4 and on Fig 5");
        assertEquals(1, s.measures().get(Measure.G4A).parts().size());
    }

    @Test
    void aConvergedRunWhoseReadingIsNaNIsUndecidedAndNotAFailure() {
        // an imported RDR-096 start record holds V1's readout only: V2's is NaN
        double[] nan = new double[51];
        java.util.Arrays.fill(nan, Double.NaN);
        var c = good4();
        var noV2 = new Cells(c.v1(), nan, nan, nan, nan, nan);
        var s = score(records(r -> r.stim().equals("FIG4") && r.start() == Start.START1 ? withCells(r, noV2) : r));
        var part = s.measures().get(Measure.S2).parts().get(0);
        assertEquals(U, part.starts().get(Start.START1).met());
        assertEquals(Y, part.starts().get(Start.START2).met());
        assertEquals(Y, part.robust(), "starts 2 and 3 are two counting starts that meet");
        var s1 = s.measures().get(Measure.S1).parts().get(0);
        assertEquals(Y, s1.starts().get(Start.START1).met(), "V1's reading is there");
        // a run that did not converge is decided, NaN or not
        var nc = score(records(r -> r.stim().equals("FIG4") && r.start() == Start.START1 ? withOutcome(withCells(r, noV2), Outcome.NOT_CONVERGED) : r));
        assertEquals(N, nc.measures().get(Measure.S2).parts().get(0).starts().get(Start.START1).met());
    }

    // ---------------------------------------------------------------- the tiers

    @Test
    void notMetFromRestIsNotMetAtEitherTier() {
        var s = score(records(r -> r.stim().equals("FIG4") && r.start() == Start.REST ? withCells(r, spread4()) : r));
        assertEquals(N, s.tier(Measure.S1, Tier.REST));
        assertEquals(N, s.tier(Measure.S1, Tier.ROBUST), "the robust tier needs rest too");
        assertEquals(Y, s.tier(Measure.S2, Tier.REST), "S2 reads V2, which is fine");
        assertEquals(Y, s.tier(Measure.G4A, Tier.ROBUST));
    }

    @Test
    void theRobustTierNeedsTwoOfFig4sThreeCountingStarts() {
        for (Start broken : new Start[] {Start.START1, Start.START2, Start.START3}) {
            var one = score(records(r -> r.stim().equals("FIG4") && r.start() == broken ? withCells(r, spread4()) : r));
            assertEquals(Y, one.tier(Measure.S1, Tier.ROBUST), "one start broken: " + broken);
            assertEquals(Y, one.tier(Measure.S1, Tier.REST));
        }
        var two = score(records(r -> r.stim().equals("FIG4") && (r.start() == Start.START1 || r.start() == Start.START3) ? withCells(r, spread4()) : r));
        assertEquals(N, two.tier(Measure.S1, Tier.ROBUST), "two broken, one left");
        assertEquals(Y, two.tier(Measure.S1, Tier.REST), "rest is fine: the rest tier is met");
    }

    @Test
    void aStartThatDoesNotConvergeCountsAsNotMeeting() {
        for (Outcome o : new Outcome[] {Outcome.NOT_CONVERGED, Outcome.DIVERGED, Outcome.STIFFNESS_UNMET}) {
            var s = score(records(r -> r.stim().equals("FIG4") && r.start() != Start.REST ? withOutcome(r, o) : r));
            assertEquals(Y, s.tier(Measure.S1, Tier.REST), o + ": rest converged");
            assertEquals(N, s.tier(Measure.S1, Tier.ROBUST), o + ": no counting start meets");
            var rest = score(records(r -> r.stim().equals("FIG4") && r.start() == Start.REST ? withOutcome(r, o) : r));
            assertEquals(N, rest.tier(Measure.S1, Tier.REST), o + " from rest does not meet, whatever its readout says");
        }
    }

    @Test
    void fig5MeasuresCountOnlyStart1SoTheyAreRobustOnlyIfStart1ConvergesAndMeets() {
        // the printed model did not converge from Fig 5's start 1: it meets no Fig 5 measure at the robust tier
        var s = score(records(r -> r.stim().equals("FIG5") && r.start() == Start.START1 ? withOutcome(r, Outcome.NOT_CONVERGED) : r));
        for (Measure m : new Measure[] {Measure.S1, Measure.S2, Measure.R1, Measure.R2, Measure.G5A, Measure.G5B}) {
            assertEquals(Y, s.tier(m, Tier.REST), m + " rest");
            assertEquals(N, s.tier(m, Tier.ROBUST), m + " robust");
        }
        assertEquals(Y, s.tier(Measure.G4A, Tier.ROBUST), "Fig 4 is unaffected");
        // starts 2 and 3 of Fig 5 are run and reported but do not count
        var other = score(records(r -> r.stim().equals("FIG5") && r.start() != Start.REST && r.start() != Start.START1 ? withOutcome(r, Outcome.NOT_CONVERGED) : r));
        assertEquals(Y, other.tier(Measure.G5A, Tier.ROBUST));
        assertEquals(Y, other.tier(Measure.S1, Tier.ROBUST));
    }

    @Test
    void s1S2R1R2AreScoredPerFigureWithEachFiguresOwnStartsAndBothAreRequired() {
        // Fig 4 meets S1 everywhere, Fig 5 fails S1 at rest: S1 not met although Fig 4 is
        var f5 = score(records(r -> r.stim().equals("FIG5") && r.start() == Start.REST ? withCells(r, spread5()) : r));
        assertEquals(N, f5.tier(Measure.S1, Tier.REST));
        assertEquals(Y, f5.measures().get(Measure.S1).parts().get(0).rest(), "the Fig 4 part meets it");
        assertEquals(N, f5.measures().get(Measure.S1).parts().get(1).rest(), "the Fig 5 part does not");
        assertEquals(Y, f5.tier(Measure.G4A, Tier.REST));
        // Fig 4 fails S1 at starts 1 and 2 (two of its three counting starts); Fig 5 is fine at its one counting start: S1 robust NO
        var f4 = score(records(r -> r.stim().equals("FIG4") && (r.start() == Start.START1 || r.start() == Start.START2) ? withCells(r, spread4()) : r));
        assertEquals(N, f4.tier(Measure.S1, Tier.ROBUST));
        // Fig 5 fails S1 at starts 2 and 3 only (not its counting start 1), Fig 4 is fine: S1 robust YES
        var f5b = score(records(r -> r.stim().equals("FIG5") && (r.start() == Start.START2 || r.start() == Start.START3) ? withCells(r, spread5()) : r));
        assertEquals(Y, f5b.tier(Measure.S1, Tier.ROBUST));
    }

    /** A Fig 5 set with S1 failing. */
    static Cells spread5() {
        var c = good5();
        double[] v1 = c.v1().clone();
        for (int i = 46; i < 51; i++) v1[i] = .1;
        return new Cells(v1, c.v2(), c.v1Row5(), c.v1Row6(), c.v2Row5(), c.v2Row6());
    }

    @Test
    void theRowAsymmetryMeasuresReadEachAreasRowsOnTheLineCells() {
        var skew = flat(.2);
        skew[7] = .2 + .03; // Fig 4 cell 8, inside the line
        var c = good4();
        var r1 = score(records(r -> r.stim().equals("FIG4") && r.start() == Start.REST ? withCells(r, new Cells(c.v1(), c.v2(), c.v1Row5(), skew, c.v2Row5(), c.v2Row6())) : r));
        assertEquals(N, r1.tier(Measure.R1, Tier.REST));
        assertEquals(Y, r1.tier(Measure.R2, Tier.REST), "V2's rows are fine");
        var r2 = score(records(r -> r.stim().equals("FIG4") && r.start() == Start.REST ? withCells(r, new Cells(c.v1(), c.v2(), c.v1Row5(), c.v1Row6(), c.v2Row5(), skew)) : r));
        assertEquals(Y, r2.tier(Measure.R1, Tier.REST));
        assertEquals(N, r2.tier(Measure.R2, Tier.REST));
    }

    @Test
    void theGMeasuresUseRdr097sBarsNotZero() {
        // G4(a) of .05: positive (RDR-096's bar) but under .057
        var weak = new Cells(Rdr097MeasuresTest.fig4(.07, .02), flat(0), flat(.2), flat(.2), flat(.2), flat(.2));
        var s = score(records(r -> r.stim().equals("FIG4") && r.start() == Start.REST ? withCells(r, weak) : r));
        assertEquals(N, s.tier(Measure.G4A, Tier.REST));
        var enough = new Cells(Rdr097MeasuresTest.fig4(.08, .02), flat(0), flat(.2), flat(.2), flat(.2), flat(.2));
        var t = score(records(r -> r.stim().equals("FIG4") && r.start() == Start.REST ? withCells(r, enough) : r));
        assertEquals(Y, t.tier(Measure.G4A, Tier.REST));
        // G5(a) .06 and G5(b) .06 are under .072 and .077
        var c5 = new Cells(Rdr097MeasuresTest.fig5(.11, .05, .16, .10), flat(0), flat(.2), flat(.2), flat(.2), flat(.2));
        var u = score(records(r -> r.stim().equals("FIG5") && r.start() == Start.REST ? withCells(r, c5) : r));
        assertEquals(N, u.tier(Measure.G5A, Tier.REST));
        assertEquals(N, u.tier(Measure.G5B, Tier.REST));
    }

    // ---------------------------------------------------------------- the guard criteria and their counting starts

    @Test
    void g1CountsStart2OnlyG2StartsOneToThreeAndG3StartsOneAndTwo() {
        Cells badG1 = fig1(.1, .1);   // G1: flankers (.1) below alone (.2): fails
        // G1: break FIG1_LOW_FLANKERS at starts 1 and 3 (not counting): robust still met
        var g1 = score(records(r -> r.stim().equals("FIG1_LOW_FLANKERS") && (r.start() == Start.START1 || r.start() == Start.START3) ? withCells(r, badG1) : r));
        assertEquals(Y, g1.tier(Measure.G1, Tier.ROBUST));
        // at start 2 it fails
        var g1b = score(records(r -> r.stim().equals("FIG1_LOW_ALONE") && r.start() == Start.START2 ? withCells(r, fig1(.9, .9)) : r));
        assertEquals(Y, g1b.tier(Measure.G1, Tier.REST));
        assertEquals(N, g1b.tier(Measure.G1, Tier.ROBUST));
        // G3: starts 1 and 2 both required; start 3 is not
        var g3 = score(records(r -> r.stim().equals("FIG3B") && r.start() == Start.START3 ? withCells(r, fig3(.9)) : r));
        assertEquals(Y, g3.tier(Measure.G3, Tier.ROBUST));
        var g3b = score(records(r -> r.stim().equals("FIG3B") && r.start() == Start.START2 ? withCells(r, fig3(.9)) : r));
        assertEquals(N, g3b.tier(Measure.G3, Tier.ROBUST));
        // G2: two of three
        var g2 = score(records(r -> r.stim().equals("FIG1_HIGH_FLANKERS") && r.start() == Start.START3 ? withCells(r, fig1(.9, .9)) : r));
        assertEquals(Y, g2.tier(Measure.G2, Tier.ROBUST));
        var g2b = score(records(r -> r.stim().equals("FIG1_HIGH_FLANKERS") && r.start() != Start.REST ? withCells(r, fig1(.9, .9)) : r));
        assertEquals(N, g2b.tier(Measure.G2, Tier.ROBUST));
    }

    @Test
    void aCriterionThatReadsTwoStimuliNeedsBothRunsOfTheStartToConverge() {
        var s = score(records(r -> r.stim().equals("FIG1_LOW_ALONE") && r.start() == Start.START2 ? withOutcome(r, Outcome.NOT_CONVERGED) : r));
        assertEquals(N, s.tier(Measure.G1, Tier.ROBUST), "G1's one counting start has a run that did not converge");
        assertEquals(Y, s.tier(Measure.G1, Tier.REST));
    }

    // ---------------------------------------------------------------- the guard

    @Test
    void theGuardIsPreservedWhenEveryOneThePrintedModelMeetsIsStillMet() {
        var good = score(records(r -> r));
        // printed model: G2 failed at rest
        var printed = score(records(r -> r.stim().equals("FIG1_HIGH_FLANKERS") ? withCells(r, fig1(.9, .9)) : r));
        assertEquals(N, printed.tier(Measure.G2, Tier.REST));
        assertEquals(Y, printed.tier(Measure.G1, Tier.REST));
        assertEquals(Y, Rdr097Scorer.guardPreserved(good, printed, Tier.REST), "meets all three");
        // a setting that breaks G3 only, which the printed model meets
        var breaks3 = score(records(r -> r.stim().equals("FIG3B") ? withCells(r, fig3(.9)) : r));
        assertEquals(N, Rdr097Scorer.guardPreserved(breaks3, printed, Tier.REST));
        assertEquals(N, Rdr097Scorer.guardPreserved(breaks3, printed, Tier.ROBUST));
        // a setting that also fails G2, which the printed model failed too: that one is not required
        var failsG2Only = score(records(r -> r.stim().equals("FIG1_HIGH_FLANKERS") ? withCells(r, fig1(.8, .8)) : r));
        assertEquals(Y, Rdr097Scorer.guardPreserved(failsG2Only, printed, Tier.REST));
        // the comparison is at the same tier: the printed model meets G3 at rest but not robustly
        var printed3 = score(records(r -> r.stim().equals("FIG3B") && r.start() == Start.START1 ? withCells(r, fig3(.9)) : r));
        assertEquals(Y, printed3.tier(Measure.G3, Tier.REST));
        assertEquals(N, printed3.tier(Measure.G3, Tier.ROBUST));
        assertEquals(N, Rdr097Scorer.guardPreserved(breaks3, printed3, Tier.REST), "G3 met at rest by the printed model, broken by the setting");
        var sameAsPrinted3 = score(records(r -> r.stim().equals("FIG3B") && r.start() == Start.START1 ? withCells(r, fig3(.9)) : r));
        assertEquals(Y, Rdr097Scorer.guardPreserved(sameAsPrinted3, printed3, Tier.ROBUST), "robust: G3 not met by the printed model, not required");
    }

    @Test
    void theGuardIsUnknownWhileARequiredCriterionIsNotRunYet() {
        var printed = score(records(r -> r));
        var partial = score(records(r -> r.stim().equals("FIG3A") && r.start() == Start.REST ? null : r));
        assertEquals(U, partial.tier(Measure.G3, Tier.REST));
        assertEquals(U, Rdr097Scorer.guardPreserved(partial, printed, Tier.REST));
    }

    /** The printed model as measured: G1 to G3 met at rest, only G2 at the robust tier (G1 and G3 fail at their counting start 2). */
    static Rdr097Scorer.Score printedAsMeasured() {
        var printed = score(records(r -> r.start() == Start.START2 && r.stim().equals("FIG1_LOW_ALONE") ? withCells(r, fig1(.9, .9))
                                         : r.start() == Start.START2 && r.stim().equals("FIG3B") ? withCells(r, fig3(.9)) : r));
        assertEquals(Y, printed.tier(Measure.G1, Tier.REST));
        assertEquals(Y, printed.tier(Measure.G2, Tier.REST));
        assertEquals(Y, printed.tier(Measure.G3, Tier.REST));
        assertEquals(N, printed.tier(Measure.G1, Tier.ROBUST));
        assertEquals(Y, printed.tier(Measure.G2, Tier.ROBUST));
        assertEquals(N, printed.tier(Measure.G3, Tier.ROBUST));
        return printed;
    }

    @Test
    void aRobustClaimFailsTheGuardWhenG3BreaksAtRestThoughG2HoldsRobustly() {
        var printed = printedAsMeasured();
        var breaks3 = score(records(r -> r.stim().equals("FIG3B") && r.start() == Start.REST ? withCells(r, fig3(.9)) : r));
        assertEquals(Y, breaks3.tier(Measure.G2, Tier.ROBUST));
        assertEquals(Y, Rdr097Scorer.guardPreserved(breaks3, printed, Tier.ROBUST), "the robust tier alone misses it: G3 is not required there");
        assertEquals(N, Rdr097Scorer.guardPreserved(breaks3, printed, Tier.REST));
        assertEquals(N, Rdr097Scorer.guard(breaks3, printed, Tier.ROBUST));
        assertEquals(N, Rdr097Scorer.guard(breaks3, printed, Tier.REST));
    }

    @Test
    void aRobustClaimFailsTheGuardWhenG1BreaksAtRestThoughG2HoldsRobustly() {
        var printed = printedAsMeasured();
        var breaks1 = score(records(r -> r.stim().equals("FIG1_LOW_FLANKERS") && r.start() == Start.REST ? withCells(r, fig1(.1, .1)) : r));
        assertEquals(N, breaks1.tier(Measure.G1, Tier.REST));
        assertEquals(Y, breaks1.tier(Measure.G2, Tier.ROBUST));
        assertEquals(Y, Rdr097Scorer.guardPreserved(breaks1, printed, Tier.ROBUST));
        assertEquals(N, Rdr097Scorer.guard(breaks1, printed, Tier.ROBUST));
        assertEquals(N, Rdr097Scorer.guard(breaks1, printed, Tier.REST));
    }

    @Test
    void aSettingThatMeetsAllThreeAtRestButLosesG2RobustlyPassesForRestAndFailsForRobust() {
        var printed = printedAsMeasured();
        var losesG2 = score(records(r -> r.stim().equals("FIG1_HIGH_FLANKERS") && r.start() != Start.REST ? withCells(r, fig1(.9, .9)) : r));
        assertEquals(Y, losesG2.tier(Measure.G2, Tier.REST));
        assertEquals(N, losesG2.tier(Measure.G2, Tier.ROBUST));
        assertEquals(Y, Rdr097Scorer.guard(losesG2, printed, Tier.REST));
        assertEquals(N, Rdr097Scorer.guard(losesG2, printed, Tier.ROBUST));
    }

    @Test
    void aSettingThatKeepsEverythingPassesForBothClaims() {
        var printed = printedAsMeasured();
        var good = score(records(r -> r));
        assertEquals(Y, Rdr097Scorer.guard(good, printed, Tier.REST));
        assertEquals(Y, Rdr097Scorer.guard(good, printed, Tier.ROBUST));
    }

    @Test
    void theComposedGuardIsUnknownWhenARestRecordIsMissingEvenThoughTheRobustTierAloneIsMet() {
        var printed = printedAsMeasured();
        var partial = score(records(r -> r.stim().equals("FIG3A") && r.start() == Start.REST ? null : r));
        assertEquals(Y, Rdr097Scorer.guardPreserved(partial, printed, Tier.ROBUST), "G3 is not required at the robust tier");
        assertEquals(U, Rdr097Scorer.guardPreserved(partial, printed, Tier.REST));
        assertEquals(U, Rdr097Scorer.guard(partial, printed, Tier.ROBUST));
        assertEquals(U, Rdr097Scorer.guard(partial, printed, Tier.REST));
    }

    @Test
    void aBrokenCriterionOutranksAMissingOneInTheComposedGuard() {
        var printed = printedAsMeasured();
        var mixed = score(records(r -> r.stim().equals("FIG3A") && r.start() == Start.REST ? null
                                       : r.stim().equals("FIG1_LOW_FLANKERS") && r.start() == Start.REST ? withCells(r, fig1(.1, .1)) : r));
        assertEquals(N, Rdr097Scorer.guard(mixed, printed, Tier.ROBUST));
    }

    @Test
    void aRobustTierBreakOutranksAnUndecidedRestTier() {
        var printed = printedAsMeasured();
        var mixed = score(records(r -> r.stim().equals("FIG3A") && r.start() == Start.REST ? null
                                       : r.stim().equals("FIG1_HIGH_FLANKERS") && r.start() != Start.REST ? withCells(r, fig1(.9, .9)) : r));
        assertEquals(U, Rdr097Scorer.guardPreserved(mixed, printed, Tier.REST));
        assertEquals(N, Rdr097Scorer.guardPreserved(mixed, printed, Tier.ROBUST));
        assertEquals(N, Rdr097Scorer.guard(mixed, printed, Tier.ROBUST), "the tiers compose with NO over UNKNOWN");
    }

    // ---------------------------------------------------------------- missing records

    @Test
    void aMissingRecordLeavesTheVerdictUnknownUnlessTheOthersDecideIt() {
        // Fig 5 start 1 not run: Fig 5 measures' robust tier is unknown, the rest tier is known
        var s = score(records(r -> r.stim().equals("FIG5") && r.start() == Start.START1 ? null : r));
        assertEquals(Y, s.tier(Measure.G5A, Tier.REST));
        assertEquals(U, s.tier(Measure.G5A, Tier.ROBUST));
        assertEquals(Y, s.tier(Measure.G4A, Tier.ROBUST));
        // S1 needs Fig 4 and Fig 5: Fig 4 yes, Fig 5 unknown
        assertEquals(U, s.tier(Measure.S1, Tier.ROBUST));
        // Fig 4 start 3 missing but starts 1 and 2 meet: decided
        var t = score(records(r -> r.stim().equals("FIG4") && r.start() == Start.START3 ? null : r));
        assertEquals(Y, t.tier(Measure.G4A, Tier.ROBUST));
        // Fig 4 start 3 missing, start 1 fails: start 2 could make two? no: one yes at most plus none -> NO
        var u = score(records(r -> r.stim().equals("FIG4") && r.start() == Start.START3 ? null
                                   : r.stim().equals("FIG4") && r.start() == Start.START1 ? withCells(r, spread4()) : r));
        assertEquals(U, u.tier(Measure.S1, Tier.ROBUST), "start 3 could still make two of three");
        var v = score(records(r -> r.stim().equals("FIG4") && r.start() == Start.START3 ? null
                                   : r.stim().equals("FIG4") && r.start() != Start.REST ? withCells(r, spread4()) : r));
        assertEquals(N, v.tier(Measure.S1, Tier.ROBUST), "starts 1 and 2 failed: two cannot be reached");
        // rest missing: the rest tier is unknown
        var w = score(records(r -> r.stim().equals("FIG4") && r.start() == Start.REST ? null : r));
        assertEquals(U, w.tier(Measure.G4A, Tier.REST));
        assertTrue(Double.isNaN(w.attentionGain()));
    }

    @Test
    void aPresentRunThatDidNotConvergeIsNoBeforeAMissingRunIsUnknown() {
        // G1 reads start 2 of both Fig 1 stimuli; one did not converge, the other is not on disk, in either order
        String flank = "FIG1_LOW_FLANKERS", alone = "FIG1_LOW_ALONE";
        for (String bad : new String[] {flank, alone}) {
            String missing = bad.equals(flank) ? alone : flank;
            var s = score(records(r -> r.start() != Start.START2 ? r
                                       : r.stim().equals(missing) ? null
                                       : r.stim().equals(bad) ? withOutcome(r, Outcome.NOT_CONVERGED) : r));
            var part = s.measures().get(Measure.G1).parts().get(0);
            assertEquals(N, part.starts().get(Start.START2).met(), bad + " did not converge and " + missing + " is missing: does not meet");
            assertTrue(Double.isNaN(part.starts().get(Start.START2).value()));
            assertEquals(N, s.tier(Measure.G1, Tier.ROBUST), "start 2 is G1's one counting start");
            assertEquals(Y, s.tier(Measure.G1, Tier.REST));
        }
        // a missing run alone is still unknown
        var u = score(records(r -> r.start() == Start.START2 && r.stim().equals(alone) ? null : r));
        assertEquals(U, u.measures().get(Measure.G1).parts().get(0).starts().get(Start.START2).met());
        assertEquals(U, u.tier(Measure.G1, Tier.ROBUST));
    }

    // ---------------------------------------------------------------- A and the modulation check

    @Test
    void theAttentionGainIsFromRestAndNaNWhenARunDidNotConverge() {
        var on = score(records(r -> r));
        assertEquals(.08 - .02, on.attentionGain(), 1e-12);
        var off = score(records(r -> r.stim().equals("FIG4_ATT_OFF") && r.start() == Start.REST ? withOutcome(r, Outcome.NOT_CONVERGED) : r));
        assertTrue(Double.isNaN(off.attentionGain()));
        // a start's runs never enter A
        var starts = score(records(r -> r.stim().equals("FIG4") && r.start() != Start.REST ? withCells(r, spread4()) : r));
        assertEquals(on.attentionGain(), starts.attentionGain(), 0);
        // and A has no bar: a negative A changes no verdict
        var neg = score(records(r -> r.stim().equals("FIG4_ATT_OFF") ? withCells(r, new Cells(Rdr097MeasuresTest.fig4(.3, .0), flat(0), flat(0), flat(0), flat(0), flat(0))) : r));
        assertTrue(neg.attentionGain() < 0);
        for (Measure m : Measure.values()) assertEquals(on.tier(m, Tier.ROBUST), neg.tier(m, Tier.ROBUST));
    }

    @Test
    void theModulationCheckReadsTheBlankRunAtThePeak() {
        assertEquals(Y, score(records(r -> r)).modulation());
        // above 0.2
        Records base = records(r -> r);
        Records hot = (stim, start, peak) -> stim.equals("BLANK") ? rec("BLANK", Start.REST, peak, Outcome.CONVERGED, good4(), .21) : base.get(stim, start, peak);
        assertEquals(N, Rdr097Scorer.score(hot, "test", PEAK).modulation());
        Records unconverged = (stim, start, peak) -> stim.equals("BLANK") ? rec("BLANK", Start.REST, peak, Outcome.NOT_CONVERGED, good4(), 0) : base.get(stim, start, peak);
        assertEquals(N, Rdr097Scorer.score(unconverged, "test", PEAK).modulation(), "a run that does not converge fails the check");
        Records none = (stim, start, peak) -> stim.equals("BLANK") ? null : base.get(stim, start, peak);
        assertEquals(U, Rdr097Scorer.score(none, "test", PEAK).modulation());
        // a record at another peak is not this peak's
        assertEquals(U, Rdr097Scorer.score(base, "test", .5).modulation());
    }

    // ---------------------------------------------------------------- the report and the disk

    @Test
    void theReportListsEveryMeasureAtBothTiers() {
        String text = Rdr097Scorer.report(score(records(r -> r)));
        for (Measure m : Measure.values()) assertTrue(text.contains(m.name()), m.name());
        assertTrue(text.contains("rest") && text.contains("robust"));
        assertTrue(text.contains("S1@FIG4") && text.contains("S1@FIG5"), "S1 per figure");
        assertTrue(text.contains("start2* "), "a start that does not count toward the robust tier is starred: " + text);
        assertTrue(text.contains("A (diagnosis only") && text.contains("modulation check YES"), text);
    }

    @Test
    void theScorerReadsTheRecordsOfOneSettingOffDisk(@TempDir Path root) {
        Records mem = records(r -> r);
        for (var stim : goodCells().keySet()) {
            for (Start s : Start.values()) {
                double peak = Rdr097Scorer.attentionOn(stim) ? PEAK : 0;
                var r = mem.get(stim, s, peak);
                new Rdr097Record("disk", r.stim(), r.start(), r.peak(), r.outcome(), r.t(), r.dt(), r.endT(), r.rerun(), r.halvings(),
                                 r.lambdaDt(), r.maxDxDt(), r.cells(), r.zMaxV1(), r.zMaxV2(), r.seed(), r.sources(), r.circuit()).write(root);
            }
        }
        var blank = mem.get("BLANK", Start.REST, PEAK);
        new Rdr097Record("disk", "BLANK", Start.REST, PEAK, blank.outcome(), blank.t(), blank.dt(), blank.endT(), false, 0, blank.lambdaDt(),
                         blank.maxDxDt(), blank.cells(), blank.zMaxV1(), blank.zMaxV2(), 0, null, blank.circuit()).write(root);
        var s = Rdr097Scorer.score(root, "disk", PEAK);
        for (Measure m : Measure.values()) assertEquals(Y, s.tier(m, Tier.ROBUST), m.name());
        assertEquals(Y, s.modulation());
        var other = Rdr097Scorer.score(root, "another", PEAK);
        for (Measure m : Measure.values()) assertEquals(U, other.tier(m, Tier.REST), "another setting has no records: unknown, not failed");
    }
}
