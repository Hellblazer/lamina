// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartGateScore.Sample;
import com.hellblazer.lamina.cortical.laminart.LaminartRun.Outcome;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Power;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Group;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Run;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0Scorer.Cause;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0Scorer.Rec;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0Scorer.Source;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The Step 0 driver's decision and wiring, on synthetic inputs (ART-7l1h.3). {@link #decide} is pinned case by case.
 * The pipeline tests give {@link Rdr096Step0Scorer#score} synthetic runs whose readouts are the digitized figures'
 * own curves plus a constant, so each outcome is known in advance: a printed model that equals the paper violates the
 * null control; draws that sit inside the printed envelope are powered, draws far outside it are not, and draws that
 * did not converge fail every figure by non-convergence.
 */
class Rdr096Step0ScorerTest {

    static Power power(int passing) { return new Power(passing, 8, passing < 6); }

    static final List<String> FIGS = List.of("1b", "1c", "3e", "4c", "5c");

    // ---------------------------------------------------------------- decide

    @Test
    void sixOfEightDrawsPowerAFigureAndFiveDoNot() {
        var d = Rdr096Step0Scorer.decide(FIGS, List.of(power(6), power(5), power(8), power(0), power(7)), 0);
        assertEquals(List.of("1b", "3e", "5c"), d.keepValueSamples());
        assertEquals(List.of("1c", "4c"), d.underpowered());
        assertFalse(d.stop());
        assertTrue(d.text().startsWith("PROCEED"), d.text());
        assertFalse(d.fig1bUnderpowered());
    }

    @Test
    void fewerThanTwoFiguresWithValueSamplesStopsTheSearch() {
        var one = Rdr096Step0Scorer.decide(FIGS, List.of(power(8), power(0), power(1), power(5), power(2)), 0);
        assertTrue(one.stop());
        assertEquals(List.of("1b"), one.keepValueSamples());
        assertTrue(one.text().startsWith("STOP"), one.text());
        assertTrue(one.text().contains("Step 0 power-control stop"), one.text());
        assertTrue(one.text().contains("ART-7l1h.9 still runs"), one.text());
        var none = Rdr096Step0Scorer.decide(FIGS, List.of(power(0), power(0), power(0), power(0), power(0)), 0);
        assertTrue(none.stop());
        assertTrue(none.keepValueSamples().isEmpty());
        var two = Rdr096Step0Scorer.decide(FIGS, List.of(power(6), power(6), power(0), power(0), power(0)), 0);
        assertFalse(two.stop(), "exactly two keep their value samples: the set can gate");
    }

    @Test
    void aStopWithEveryDrawConvergedIsTheEnvelope() {
        var d = Rdr096Step0Scorer.decide(FIGS, List.of(power(1), power(2), power(3), power(0), power(5)), 0);
        assertTrue(d.stop());
        assertTrue(d.causes().values().stream().allMatch(c -> c == Cause.ENVELOPE), d.causes().toString());
        assertTrue(d.text().contains("The close is \"inconclusive: envelope too narrow\""), d.text());
        assertTrue(d.fig1bUnderpowered());
        assertTrue(d.text().contains("Fig 1b is underpowered; its floor samples still gate"), d.text());
    }

    @Test
    void drawsThatFailByNonConvergenceAreNotCalledAnEnvelopeProblem() {
        // 4 draws did not converge: every figure fails them. Every figure passes the other 4: with the non-converged draws
        // passing, 8 would pass, so the envelope is not what underpowers the figures.
        var d = Rdr096Step0Scorer.decide(FIGS, List.of(power(4), power(4), power(4), power(4), power(4)), 4);
        assertTrue(d.stop());
        assertTrue(d.causes().values().stream().allMatch(c -> c == Cause.NON_CONVERGENCE), d.causes().toString());
        assertTrue(d.text().contains("NON_CONVERGENCE (4 of the draws did not converge"), d.text());
        assertTrue(d.text().contains("alone underpower them, not the envelope"), d.text());
        assertFalse(d.text().contains("The close is \"inconclusive: envelope too narrow\""), "the close does not name the wrong cause: " + d.text());
        assertTrue(d.text().contains("names these causes per figure"), d.text());
        assertEquals(4, d.nonConvergedDraws());
    }

    /** The label of figure 1b when {@code n} draws did not converge and {@code e} converged and failed on amount (p = 8 - n - e). */
    static Cause label(int n, int e) {
        // the other four figures pass every draw they can, so only 1b is underpowered when 8 - n - e < 6
        var d = Rdr096Step0Scorer.decide(FIGS, List.of(power(8 - n - e), power(8 - n), power(8 - n), power(8 - n), power(8 - n)), n);
        return d.causes().get("1b");
    }

    @Test
    void theCauseLabelIsTheEnvelopeWhenItsFailuresAloneUnderpowerTheFigure() {
        // e >= 3 and n < 3
        assertEquals(Cause.ENVELOPE, label(0, 3));
        assertEquals(Cause.ENVELOPE, label(2, 3), "p = 3: 3 + 2 non-converged draws would still be 5 < 6");
        assertEquals(Cause.ENVELOPE, label(0, 8));
        assertEquals(Cause.ENVELOPE, label(1, 5));
    }

    @Test
    void theCauseLabelIsNonConvergenceWhenTheNonConvergedDrawsAloneUnderpowerTheFigure() {
        // n >= 3 and e < 3
        assertEquals(Cause.NON_CONVERGENCE, label(3, 0), "8 - 3 = 5 draws could pass: below 6 with no envelope failure at all");
        assertEquals(Cause.NON_CONVERGENCE, label(3, 2));
        assertEquals(Cause.NON_CONVERGENCE, label(8, 0));
    }

    @Test
    void theCauseLabelIsBothWhenEachAloneUnderpowersTheFigure() {
        assertEquals(Cause.BOTH, label(3, 3));
        assertEquals(Cause.BOTH, label(4, 4));
        assertEquals(Cause.BOTH, label(3, 5));
    }

    @Test
    void theCauseLabelIsJointWhenNeitherAloneUnderpowersTheFigureAndTogetherTheyDo() {
        assertEquals(Cause.JOINT, label(1, 2), "p = 5");
        assertEquals(Cause.JOINT, label(2, 1), "p = 5");
        assertEquals(Cause.JOINT, label(2, 2), "p = 4");
        assertNull(label(0, 2), "p = 6 is powered: no label");
        assertNull(label(2, 0));
        assertNull(label(1, 1));
        var d = Rdr096Step0Scorer.decide(FIGS, List.of(power(4), power(4), power(4), power(4), power(4)), 2);
        assertTrue(d.stop());
        assertTrue(d.text().contains("JOINT (2 of the draws did not converge on every calibration stimulus, 2 converged and failed on amount)"), d.text());
        assertTrue(d.text().contains("neither alone underpowers the figure"), d.text());
        assertFalse(d.text().contains("The close is \"inconclusive: envelope too narrow\""), d.text());
        assertEquals(2, d.envelopeFailures().get("1b"));
    }

    @Test
    void aMixOfCausesNamesThemPerFigureAndKeepsEnvelopeTooNarrowForTheEnvelopeFiguresOnly() {
        // n = 2: 1b passes 3 (e 3, ENVELOPE), 1c passes 4 (e 2, JOINT), the rest pass none (e 6, ENVELOPE)
        var d = Rdr096Step0Scorer.decide(FIGS, List.of(power(3), power(4), power(0), power(0), power(0)), 2);
        assertTrue(d.stop());
        assertEquals(Cause.ENVELOPE, d.causes().get("1b"));
        assertEquals(Cause.JOINT, d.causes().get("1c"));
        assertTrue(d.text().contains("1b, 3e, 4c, 5c: ENVELOPE") || d.text().contains("1b: ENVELOPE"), d.text());
        assertTrue(d.text().contains("1c: JOINT"), d.text());
        assertTrue(d.text().contains("only for the figures labelled ENVELOPE (1b, 3e, 4c, 5c)"), d.text());
        assertFalse(d.text().contains("The close is \"inconclusive: envelope too narrow\""), d.text());
    }

    @Test
    void aProceedNamesTheCauseOfEachUnderpoweredFigureAndNeverSaysEnvelopeTooNarrowWithoutIt() {
        // with n non-converged draws no figure can pass more than 8 - n, so a PROCEED with n = 2 has powered figures at 6
        var joint = Rdr096Step0Scorer.decide(FIGS, List.of(power(6), power(6), power(6), power(4), power(6)), 2);
        assertFalse(joint.stop());
        assertEquals(Cause.JOINT, joint.causes().get("4c"));
        assertTrue(joint.text().startsWith("PROCEED"), joint.text());
        assertTrue(joint.text().contains("4c: JOINT"), joint.text());
        assertTrue(joint.text().contains("neither alone underpowers the figure"), joint.text());
        assertFalse(joint.text().contains("envelope too narrow"), "a JOINT figure is not labelled envelope too narrow: " + joint.text());
        var env = Rdr096Step0Scorer.decide(FIGS, List.of(power(6), power(6), power(6), power(3), power(6)), 2);
        assertEquals(Cause.ENVELOPE, env.causes().get("4c"));
        assertTrue(env.text().contains("4c: ENVELOPE"), env.text());
        assertTrue(env.text().contains("\"envelope too narrow\" for 4c only"), env.text());
        // a figure underpowered by non-convergence alone has n >= 3, which leaves every figure below 6: that is a stop, never a proceed
        var non = Rdr096Step0Scorer.decide(FIGS, List.of(power(5), power(5), power(5), power(5), power(5)), 3);
        assertTrue(non.stop());
        assertFalse(non.text().contains("The close is \"inconclusive: envelope too narrow\""), non.text());
    }

    @Test
    void anImpossibleCountOfNonConvergedDrawsAndAWrongNumberOfPowersAreRefused() {
        // 8 draws did not converge, so no figure can have passed one
        assertThrows(IllegalArgumentException.class, () -> Rdr096Step0Scorer.decide(FIGS, List.of(power(1), power(6), power(6), power(6), power(6)), 8));
        assertThrows(IllegalArgumentException.class, () -> Rdr096Step0Scorer.decide(FIGS, List.of(power(6)), 0));
        // a powered figure with fewer failing draws than non-converged ones is also impossible
        assertThrows(IllegalArgumentException.class, () -> Rdr096Step0Scorer.decide(FIGS, List.of(power(6), power(6), power(6), power(6), power(6)), 3));
    }

    // ---------------------------------------------------------------- the pipeline on synthetic runs

    static double[] paperCurve(Rdr096Step0Scorer.Figure fig, String curve) {
        var d = Rdr096PassRule.load(fig.file());
        int cells = d.samples().stream().filter(s -> s.curve().equals(curve)).mapToInt(s -> Double.isNaN(s.x()) ? 1 : (int) Math.round(s.x())).max().orElseThrow();
        return Rdr096PassRule.paperCurve(d.samples(), curve, cells);
    }

    /** The readout of a stimulus at pad 4: the digitized curve of its figure (0 where undigitized) plus {@code shift}. */
    static double[] readout(String stim, double shift) {
        for (var fig : Rdr096Step0Scorer.FIGURES) {
            for (var e : fig.curveStim().entrySet()) {
                if (!e.getValue().equals(stim) && !(stim.endsWith("_ATT_OFF") && e.getValue().equals(stim.replace("_ATT_OFF", "")))) continue;
                var st = Rdr096Step0.stim(e.getValue());
                if (st.st().name().startsWith("FIG3")) { // a bar's single value: the digitized sample's own y (its x is not a cell)
                    double y = Rdr096PassRule.load(fig.file()).samples().stream().filter(sm -> sm.curve().equals(e.getKey())).findFirst().orElseThrow().y();
                    return new double[] {y + shift};
                }
                var in = st.st().input();
                int len = st.fig1() ? in.rows() : st.st().name().startsWith("FIG3") ? 1 : in.cols();
                double[] out = new double[len];
                double[] paper = paperCurve(fig, e.getKey());
                for (int i = 0; i < len; i++) out[i] = (i < paper.length && !Double.isNaN(paper[i]) ? paper[i] : 0) + shift;
                if (stim.endsWith("_ATT_OFF")) for (int i = 0; i < len; i++) out[i] *= .5; // attention off is below attention on
                return out;
            }
        }
        throw new IllegalArgumentException(stim);
    }

    /** A pad-8 curve from a pad-4 one: the same raster rows, 4 cells further in. */
    static double[] pad8(double[] pad4) {
        double[] o = new double[pad4.length + 8];
        for (int cell = 1; cell <= pad4.length; cell++) o[LaminartReadout.fig1Index(cell, 8)] = pad4[cell - 1];
        return o;
    }

    static Rec rec(Outcome outcome, double[] readout) { return new Rec(outcome, false, 0, 100, readout, null); }

    /** Changes a run's readout after it is built (at its own pad: a pad 8 readout has 42 cells). */
    interface Tweak { void apply(Run run, double[] readout); }

    /** A source: {@code shift.apply(run)} is the shift of its readout, {@code outcome.apply(run)} its outcome. */
    static Source source(Function<Run, Double> shift, Function<Run, Outcome> outcome, boolean positive, boolean draws) {
        return source(shift, outcome, positive, draws, (run, r) -> {});
    }

    static Source source(Function<Run, Double> shift, Function<Run, Outcome> outcome, boolean positive, boolean draws, Tweak tweak) {
        return run -> {
            if (run.group() == Group.POSITIVE && !positive) return null;
            if (run.group() == Group.POWER && !draws) return null;
            double[] r = readout(run.stim().name(), shift.apply(run));
            double[] out = run.pad() == 8 ? pad8(r) : r;
            tweak.apply(run, out);
            return rec(outcome.apply(run), out);
        };
    }

    /** The cells (0-indexed in a pad 4 readout) of the stimulus' curve whose digitized samples are not values, clipped-end ones left out. */
    static List<Integer> nonValueCells(String stim) {
        var cells = new java.util.ArrayList<Integer>();
        for (var fig : Rdr096Step0Scorer.FIGURES) {
            for (var e : fig.curveStim().entrySet()) {
                if (!e.getValue().equals(stim)) continue;
                for (Sample smp : Rdr096PassRule.load(fig.file()).samples()) {
                    if (smp.curve().equals(e.getKey()) && !smp.status().equals("value") && !smp.status().equals("clipped-end")) {
                        cells.add(Double.isNaN(smp.x()) ? 0 : (int) Math.round(smp.x()) - 1);
                    }
                }
            }
        }
        return cells;
    }

    /** Text of the report from the heading that starts with {@code heading} to the next heading. */
    static String section(String text, String heading) {
        int a = text.indexOf("## " + heading);
        assertTrue(a >= 0, "no section " + heading);
        int b = text.indexOf("\n## ", a + 3);
        return b < 0 ? text.substring(a) : text.substring(a, b);
    }

    static final Function<Run, Outcome> CONVERGED = r -> Outcome.CONVERGED;

    /** Printed model 0.3 above the paper; the draws at {@code drawShift}; the positive control 0.13 above the printed. */
    static Source standard(double drawShift, Function<Run, Outcome> outcome) {
        return source(r -> switch (r.group()) {
            case PRINTED -> .3;
            case POSITIVE -> .43;
            case POWER -> drawShift;
        }, outcome, true, true);
    }

    @Test
    void aPrintedModelFarFromThePaperHoldsTheNullControlAndDrawsInsideItsEnvelopeArePowered() {
        var rep = Rdr096Step0Scorer.score(standard(.3, CONVERGED));
        assertTrue(rep.nullControl().ok(), "violations " + rep.nullControl().violations());
        assertFalse(rep.provisional());
        assertTrue(rep.printedNotConverged().isEmpty());
        assertFalse(rep.text().contains("PROVISIONAL"), "nothing is provisional when every run is on disk and converged");
        for (var f : FIGS) {
            assertEquals(0, rep.printedAll().get(f).passed(), "fig " + f + ": 0.3 above the paper, no sample passes");
            assertTrue(rep.printedAll().get(f).compared() > 0);
            assertEquals(8, rep.power().get(f).passing(), "fig " + f + ": the draws equal the printed model");
        }
        assertFalse(rep.decision().stop());
        assertTrue(rep.decision().text().startsWith("PROCEED"), rep.decision().text());
        assertTrue(rep.positiveOk(), rep.text());
        assertEquals(0, rep.positive().printed().passed(), "the printed envelope misses the variant 0.13 above it");
        assertTrue(rep.positive().self().passes());
        assertTrue(rep.missing().isEmpty());
        assertTrue(rep.text().contains("Null control (each fraction below 80%): OK"), rep.text());
        assertTrue(rep.text().contains("Draws pinned at zero entries"), "the overstated-power note travels with the power numbers");
        assertTrue(rep.text().contains("POWER_SAMPLES = " + Rdr096PassRule.POWER_SAMPLES), "the power numbers say which sample reading they use");
    }

    @Test
    void aPrintedModelThatEqualsThePaperViolatesTheNullControl() {
        var rep = Rdr096Step0Scorer.score(source(r -> 0., CONVERGED, true, true));
        assertFalse(rep.nullControl().ok());
        assertTrue(rep.nullControl().violations().containsAll(FIGS) || !rep.nullControl().violations().isEmpty(), rep.nullControl().toString());
        assertTrue(rep.text().contains("VIOLATED"), rep.text());
        for (var f : FIGS) if (rep.nullControl().violations().contains(f)) assertTrue(rep.printedAll().get(f).passes());
    }

    @Test
    void drawsFarOutsideThePrintedEnvelopeLeaveEveryFigureUnderpoweredAndTheSearchStops() {
        var rep = Rdr096Step0Scorer.score(standard(1.5, CONVERGED));
        for (var f : FIGS) assertEquals(0, rep.power().get(f).passing());
        assertTrue(rep.decision().stop());
        assertTrue(rep.decision().underpowered().containsAll(FIGS));
        assertTrue(rep.decision().text().contains("The close is \"inconclusive: envelope too narrow\""), rep.decision().text());
        // the null control is scored on the amount criterion in force: floor and below-axis samples alone
        for (var f : FIGS) assertEquals(0, rep.nullControl().violations().stream().filter(f::equals).count());
        assertTrue(rep.text().contains("UNDERPOWERED"), rep.text());
        // the other power-sample reading is reported beside it, and the n and e of each figure
        for (var f : FIGS) assertEquals(0, rep.powerOther().get(f).passing());
        assertTrue(rep.text().contains("other reading ("), rep.text());
        assertTrue(Pattern.compile("1b +0 of 8 +0 of 8 +UNDERPOWERED +0 +8 +ENVELOPE").matcher(rep.text()).find(), rep.text());
    }

    @Test
    void aDrawThatDidNotConvergeOnOneStimulusFailsEveryCriterionOfTheScopeOnThatDraw() {
        // draws 1 to 4 did not converge on FIG5_ATT_OFF alone, which only G5c reads: the ledger's scope rule fails every
        // criterion on those draws, G1 included. Draws 5 to 8 converged everywhere.
        var rep = Rdr096Step0Scorer.score(standard(.3, r -> r.group() == Group.POWER && r.seed() <= 4 && r.stim().name().equals("FIG5_ATT_OFF")
                                                                ? Outcome.NOT_CONVERGED : Outcome.CONVERGED));
        for (var f : FIGS) assertEquals(4, rep.power().get(f).passing(), "fig " + f);
        for (var id : Rdr096Step0Scorer.CRITERIA) {
            assertEquals(4, rep.stability().get(id).drawsPassing(), id + " holds on the 4 draws that converged everywhere, not on the others");
        }
        assertEquals(4, rep.stability().get("G1").drawsPassing(), "G1 reads no attention-off stimulus and still fails the 4 draws");
        assertTrue(rep.decision().stop());
        assertEquals(4, rep.decision().nonConvergedDraws());
        assertTrue(rep.decision().causes().values().stream().allMatch(c -> c == Cause.NON_CONVERGENCE));
        assertTrue(rep.text().contains("NOT converged: FIG5_ATT_OFF=NOT_CONVERGED"), rep.text());
        // evidence, not label: their readouts equal the printed model's, so all 4 would have passed on amount
        for (var f : FIGS) assertEquals(4, rep.nonConvergedWouldPass().get(f), f);
        assertTrue(Pattern.compile("1b +4 of 8 +4 of 8 +UNDERPOWERED +4 +0 +NON_CONVERGENCE +4 of 4").matcher(rep.text()).find(), rep.text());
    }

    @Test
    void theCauseLabelOfARunComesFromTheDrawsThatFailedByNonConvergenceAndTheOnesThatFailedOnAmount() {
        // draws 1 to 4: not converged, readouts as the printed model's (they would pass on amount). Draws 5 to 8: converged,
        // 1.5 above the envelope (they fail). n = 4, e = 4, p = 0: each alone underpowers every figure.
        var rep = Rdr096Step0Scorer.score(source(r -> switch (r.group()) {
            case PRINTED -> .3;
            case POSITIVE -> .43;
            case POWER -> r.seed() <= 4 ? .3 : 1.5;
        }, r -> r.group() == Group.POWER && r.seed() <= 4 && r.stim().name().equals("FIG3A") ? Outcome.DIVERGED : Outcome.CONVERGED, true, true));
        for (var f : FIGS) {
            assertEquals(0, rep.power().get(f).passing());
            assertEquals(Cause.BOTH, rep.decision().causes().get(f), f);
            assertEquals(4, rep.decision().envelopeFailures().get(f));
            assertEquals(4, rep.nonConvergedWouldPass().get(f));
        }
        assertTrue(rep.text().contains("BOTH (4 of the draws did not converge on every calibration stimulus, 4 converged and failed on amount)"), rep.text());
        assertTrue(rep.text().contains("NOT converged: FIG3A=DIVERGED"), rep.text());
    }

    @Test
    void theShapeCriteriaAreReportedAtTheFourReadingsAndTheEightDraws() {
        var rep = Rdr096Step0Scorer.score(standard(.3, CONVERGED));
        assertEquals(List.of("G1", "G2", "G3", "G4a", "G4b", "G5a", "G5b", "G5c"), List.copyOf(rep.stability().keySet()));
        // the synthetic curves are the digitized ones plus a constant, so every criterion the paper's curve holds is held at
        // every reading and on every draw (G4b and G5c read the attention-off curve at half the attention-on one)
        for (var e : rep.stability().entrySet()) {
            var st = e.getValue();
            assertEquals(4, st.readings(), e.getKey());
            assertEquals(8, st.draws(), e.getKey());
            assertEquals(4, st.readingsPassing(), e.getKey());
            assertEquals(8, st.drawsPassing(), e.getKey());
            assertTrue(st.verdict() && st.stable(), e.getKey());
        }
        assertTrue(rep.text().contains("G4b"), rep.text());
    }

    @Test
    void aCriterionThatFlipsAtAnotherReadingIsCountedAtThatReadingAndTheVerdictStaysAtCentre() {
        // the printed model's four readings differ, so a source that reads the wrong reading is caught: G1 flips at FLOOR
        // only (CENTRE holds), G2 flips at CENTRE only (the verdict misses)
        var rep = Rdr096Step0Scorer.score(source(r -> r.group() == Group.PRINTED ? PRINTED_SHIFT.get(r.bin()) : r.group() == Group.POSITIVE ? .7 : .35,
                                                 CONVERGED, true, true, (run, ro) -> {
            if (run.group() != Group.PRINTED || run.pad() != 4) return;
            if (run.bin() == Bin.FLOOR && run.stim().name().equals("FIG1_LOW_FLANKERS")) for (int c : new int[] {16, 17}) ro[c] -= 1;
            if (run.bin() == Bin.CENTRE && run.stim().name().equals("FIG1_HIGH_FLANKERS")) for (int c : new int[] {16, 17}) ro[c] += 1;
        }));
        var g1 = rep.stability().get("G1");
        assertTrue(g1.verdict(), "CENTRE holds");
        assertEquals(3, g1.readingsPassing());
        assertFalse(g1.stable());
        var g2 = rep.stability().get("G2");
        assertFalse(g2.verdict(), "the verdict is the CENTRE reading's");
        assertEquals(3, g2.readingsPassing());
        assertFalse(g2.stable());
        for (var id : List.of("G3", "G4a", "G4b", "G5a", "G5b", "G5c")) assertEquals(4, rep.stability().get(id).readingsPassing(), id);
        var line = rep.text().lines().filter(l -> l.startsWith("G1 ")).findFirst().orElseThrow();
        assertTrue(Pattern.compile("G1 +\\+0\\.0152 +-0\\.9848 +\\+0\\.0152 +\\+0\\.0152 \\| holds +NO +3 of 4").matcher(line).find(), line);
    }

    @Test
    void aCriterionHeldInFewerThanHalfTheDrawsIsFlaggedForSamAndNothingIsChanged() {
        // G1 misses on draws 1 to 5 (the flankers' cells 17 and 18 are pushed under the alone curve); it holds in 3 of 8
        var rep = Rdr096Step0Scorer.score(source(r -> r.group() == Group.PRINTED ? .3 : r.group() == Group.POSITIVE ? .43 : .3, CONVERGED, true, true, (run, ro) -> {
            if (run.group() == Group.POWER && run.seed() <= 5 && run.stim().name().equals("FIG1_LOW_FLANKERS")) for (int c : new int[] {16, 17}) ro[c] -= 1;
        }));
        assertEquals(1, rep.flaggedCriteria().size(), rep.flaggedCriteria().toString());
        assertTrue(rep.flaggedCriteria().get(0).startsWith("G1 held in 3 of 8 draws (verdict at CENTRE holds; 0 draws did not converge"), rep.flaggedCriteria().get(0));
        assertTrue(rep.text().contains("goes to Sam; this scorer changes nothing"), rep.text());
        assertTrue(rep.stability().get("G1").verdict(), "the verdict stays at CENTRE: the flag decides nothing");
        // draws that did not converge count against a criterion in the flag, which is report-only
        var nc = Rdr096Step0Scorer.score(standard(.3, r -> r.group() == Group.POWER && r.seed() <= 5 && r.stim().name().equals("FIG3C") ? Outcome.NOT_CONVERGED : Outcome.CONVERGED));
        assertEquals(8, nc.flaggedCriteria().size(), "every criterion is held in 3 of 8 draws: " + nc.flaggedCriteria());
        assertTrue(nc.flaggedCriteria().get(0).contains("5 draws did not converge on every calibration stimulus and count against every criterion"), nc.flaggedCriteria().get(0));
    }

    // ---------------------------------------------------------------- the four readings reach the envelopes

    static final Map<Bin, Double> PRINTED_SHIFT = new EnumMap<>(Map.of(Bin.FLOOR, .2, Bin.CENTRE, .3, Bin.CEILING, .4, Bin.ZERO_AT_HALF, .5));
    static final Map<Bin, Double> POSITIVE_SHIFT = new EnumMap<>(Map.of(Bin.FLOOR, .6, Bin.CENTRE, .7, Bin.CEILING, .8, Bin.ZERO_AT_HALF, .9));

    @Test
    void theEnvelopesAreTheFourReadingsNotTheCentreAlone() {
        // the printed model reads .2, .3, .4, .5 above the paper at FLOOR, CENTRE, CEILING, ZERO_AT_HALF; every draw reads .35
        // (inside the four-reading envelope, outside CENTRE's alone); the variant reads .6 to .9
        var rep = Rdr096Step0Scorer.score(source(r -> switch (r.group()) {
            case PRINTED -> PRINTED_SHIFT.get(r.bin());
            case POSITIVE -> POSITIVE_SHIFT.get(r.bin());
            case POWER -> .35;
        }, CONVERGED, true, true));
        for (var f : FIGS) {
            assertEquals(8, rep.power().get(f).passing(), "fig " + f + ": a draw inside the four-reading envelope passes");
            var a = rep.printedAll().get(f);
            assertTrue(a.considered() > 0);
            assertEquals(a.considered(), a.uninformative(), "fig " + f + ": every sample's envelope is .3 wide, from .2 to .5 above the paper");
            assertEquals(0, a.passed(), "the paper is below the whole envelope");
        }
        assertTrue(rep.nullControl().ok());
        assertTrue(rep.positiveOk(), rep.text());
        assertTrue(rep.positive().self().passes(), "the variant's CENTRE reading is inside its own four-reading envelope");
        assertEquals(0, rep.positive().printed().passed(), "the variant's .7 is outside the printed envelope, which stops at .5");
        assertTrue(Pattern.compile("mean width on the \\d+ Fig 1b value samples 0\\.3000").matcher(rep.text()).find(),
                   "the variant's envelope runs from .6 to .9: " + rep.text());
        assertTrue(Pattern.compile("mean amount shift on Fig 1b value samples, T\\+ 1\\.0 minus printed, at CENTRE: \\+0\\.4000").matcher(rep.text()).find(),
                   "the shift is read at CENTRE: .7 - .3: " + rep.text());
    }

    @Test
    void aDrawOutsideTheFourReadingEnvelopeIsNotPowered() {
        var rep = Rdr096Step0Scorer.score(source(r -> switch (r.group()) {
            case PRINTED -> PRINTED_SHIFT.get(r.bin());
            case POSITIVE -> POSITIVE_SHIFT.get(r.bin());
            case POWER -> .55;
        }, CONVERGED, true, true));
        for (var f : FIGS) assertEquals(0, rep.power().get(f).passing(), f);
    }

    // ---------------------------------------------------------------- the null control's basis

    @Test
    void anUnderpoweredFigureIsNullControlledOnItsFloorAndBelowAxisSamplesAlone() {
        // the printed model equals the paper on every value sample and misses (reads .3 at) every floor and below-axis sample;
        // the draws are far off, so every figure is underpowered. On every sample 3e, 4c and 5c would pass at 80% or more
        // (3e: 3 of 3, 4c: 41 of 44), which would violate the null control; on the samples in force they pass none.
        var rep = Rdr096Step0Scorer.score(source(r -> r.group() == Group.POWER ? 1.5 : 0., CONVERGED, true, true, (run, ro) -> {
            if (run.group() != Group.PRINTED || run.pad() != 4) return;
            for (int c : nonValueCells(run.stim().name().replace("_ATT_OFF", ""))) ro[c] = .3;
        }));
        for (var f : FIGS) assertTrue(rep.decision().underpowered().contains(f), f);
        assertTrue(rep.printedAll().get("4c").passes(), "every sample compared: 41 of 44 pass");
        assertTrue(rep.printedAll().get("3e").passes());
        assertTrue(rep.nullControl().ok(), "the null control reads the samples in force: " + rep.nullControl());
        assertEquals(List.of("3e", "5c"), rep.nullControl().undefined(), "no floor or below-axis samples, so no amount criterion");
        assertEquals(8, rep.inForce().get("1b").compared(), "1b: its eight floor samples");
        assertEquals(0, rep.inForce().get("1b").passed());
        assertEquals(8, rep.inForce().get("1c").compared());
        assertEquals(3, rep.inForce().get("4c").compared(), "4c: its three below-axis samples");
        assertEquals(0, rep.inForce().get("4c").passed());
        assertEquals(0, rep.inForce().get("3e").compared());
        assertTrue(rep.text().contains("4c   41 of 44"), rep.text());
        assertTrue(Pattern.compile("4c +41 of 44 +93\\.2% +0 of +3 +0\\.0%").matcher(rep.text()).find(), rep.text());
    }

    // ---------------------------------------------------------------- the FIG1_PAD diagnostic

    @Test
    void thePad8DiagnosticReadsThePlottedCellsThroughFig1IndexAndSaysSo() {
        var same = Rdr096Step0Scorer.score(standard(.3, CONVERGED));
        var lines = same.text().lines().filter(l -> l.contains("pad 8 CONVERGED")).toList();
        assertEquals(16, lines.size(), "4 readings x the 4 Fig 1 stimuli");
        for (var l : lines) assertTrue(l.endsWith("max |pad 8 - pad 4| over the 34 cells 0.0000"), l);
        // pad 8's readout is the pad 4 one moved 4 cells in; comparing cell for cell without fig1Index would not give 0
        double[] flanked = readout("FIG1_LOW_FLANKERS", .3);
        double off = 0;
        for (int c = 0; c < flanked.length - 4; c++) off = Math.max(off, Math.abs(flanked[c + 4] - flanked[c]));
        assertTrue(off > .05, "the synthetic curve is not shift-invariant, so a pad 4 index into pad 8 would show " + off);
        // one cell of the pad 8 readout moved: cell 10 of the plotted cells sits at fig1Index(10, 8)
        var moved = Rdr096Step0Scorer.score(source(r -> .3, CONVERGED, true, true, (run, ro) -> {
            if (run.group() == Group.PRINTED && run.pad() == 8 && run.bin() == Bin.FLOOR && run.stim().name().equals("FIG1_LOW_ALONE")) {
                ro[LaminartReadout.fig1Index(10, 8)] += .25;
            }
        }));
        var line = moved.text().lines().filter(l -> l.contains("FLOOR") && l.contains("FIG1_LOW_ALONE") && l.contains("pad 8 CONVERGED")).findFirst().orElseThrow();
        assertTrue(line.endsWith("over the 34 cells 0.2500"), line);
        assertEquals(15, moved.text().lines().filter(l -> l.contains("pad 8 CONVERGED") && l.endsWith("cells 0.0000")).count());
        // cells outside the 34 (the 4 padding rows at each end of the 42) are not compared
        var outside = Rdr096Step0Scorer.score(source(r -> .3, CONVERGED, true, true, (run, ro) -> {
            if (run.group() == Group.PRINTED && run.pad() == 8 && run.stim().name().equals("FIG1_LOW_ALONE")) {
                ro[0] += 5;
                ro[41] += 5;
            }
        }));
        assertTrue(outside.text().lines().filter(l -> l.contains("FIG1_LOW_ALONE") && l.contains("pad 8 CONVERGED")).allMatch(l -> l.endsWith("cells 0.0000")));
    }

    // ---------------------------------------------------------------- the rest

    @Test
    void withoutThePowerGroupTheNullControlIsProvisionalAndTheDecisionPending() {
        var rep = Rdr096Step0Scorer.score(source(r -> .3, CONVERGED, true, false));
        assertTrue(rep.provisional());
        assertNull(rep.power());
        assertNull(rep.decision());
        assertTrue(rep.nullControl().ok());
        assertTrue(rep.text().contains("PROVISIONAL"), rep.text());
        assertTrue(rep.text().contains("pending: the power group is incomplete"), rep.text());
        assertEquals(1, rep.missing().size());
        assertTrue(rep.missing().get(0).startsWith("power: 88 of 88 runs missing"), rep.missing().toString());
        var noPositive = Rdr096Step0Scorer.score(source(r -> .3, CONVERGED, false, true));
        assertNull(noPositive.positive());
        assertFalse(noPositive.positiveOk());
        assertNotNull(noPositive.decision());
        assertTrue(noPositive.text().contains("not scored: the positive group is incomplete"), noPositive.text());
    }

    @Test
    void theScorerNeedsThePrintedGroupAndFailsClosedWithoutIt() {
        var e = assertThrows(IllegalStateException.class, () -> Rdr096Step0Scorer.score(run -> null));
        assertTrue(e.getMessage().contains("printed group is required"), e.getMessage());
        var oneMissing = assertThrows(IllegalStateException.class, () -> Rdr096Step0Scorer.score(
            run -> run.group() == Group.PRINTED && run.stim().name().equals("FIG5") && run.bin() == Bin.FLOOR && run.pad() == 4 ? null
                : rec(Outcome.CONVERGED, readout(run.stim().name(), .3))));
        assertTrue(oneMissing.getMessage().contains("1 of 60"), oneMissing.getMessage());
    }

    @Test
    void aPrintedRunThatDidNotConvergeStaysInTheEnvelopeAndMakesTheNullControlThePowerAndTheStopProvisional() {
        // the non-converged run reads 0.1 higher than the other three readings: if it were dropped or replaced, Fig 3e's
        // envelope would have zero width and no uninformative sample
        Function<Run, Outcome> ceilingFig3c = r -> r.group() == Group.PRINTED && r.bin() == Bin.CEILING && r.stim().name().equals("FIG3C")
                                                    ? Outcome.NOT_CONVERGED : Outcome.CONVERGED;
        var rep = Rdr096Step0Scorer.score(source(r -> switch (r.group()) {
            case PRINTED -> .3;
            case POSITIVE -> .43;
            case POWER -> .3;
        }, ceilingFig3c, true, true, (run, ro) -> {
            if (ceilingFig3c.apply(run) == Outcome.NOT_CONVERGED) for (int i = 0; i < ro.length; i++) ro[i] += .1;
        }));
        assertTrue(rep.printedAll().get("3e").uninformative() >= 1,
                   "the non-converged run's readout is in the envelope: " + rep.printedAll().get("3e"));
        assertEquals(1, rep.printedNotConverged().size());
        assertTrue(rep.text().contains("WARNING printed-model runs that did not converge"), rep.text());
        assertTrue(rep.text().contains("printed/CEILING/FIG3C NOT_CONVERGED"), rep.text());
        assertTrue(rep.text().contains("their readouts are used as they stand"), "the warning says plainly that the readouts are used: " + rep.text());
        assertFalse(rep.text().contains("are not used as converged"), "the old wording said the opposite");
        for (var heading : List.of("Null control", "Power control", "Decision")) {
            assertTrue(section(rep.text(), heading).contains("PROVISIONAL: 1 printed-model run(s) did not converge"),
                       heading + ": " + section(rep.text(), heading));
        }
        // the run stays in the envelope: it is read, so the report is built and the decision is made
        assertNotNull(rep.decision());
        assertTrue(rep.decision().text().startsWith("PROCEED"), rep.decision().text());
        assertFalse(section(rep.text(), "Positive control").contains("PROVISIONAL"));
    }

    @Test
    void aPad8RunThatDidNotConvergeIsReportedApartAndMakesNothingProvisional() {
        var rep = Rdr096Step0Scorer.score(standard(.3, r -> r.group() == Group.PRINTED && r.pad() == Rdr096Step0.PAD8 && r.bin() == Bin.FLOOR
                                                            && r.stim().name().equals("FIG1_LOW_ALONE") ? Outcome.NOT_CONVERGED : Outcome.CONVERGED));
        assertTrue(rep.printedNotConverged().isEmpty(), "a pad 8 run is not in the envelope: " + rep.printedNotConverged());
        assertTrue(rep.text().contains("WARNING printed-model pad 8 runs that did not converge"), rep.text());
        assertTrue(rep.text().contains("printed-pad8/FLOOR/FIG1_LOW_ALONE NOT_CONVERGED"), rep.text());
        assertFalse(rep.text().contains("WARNING printed-model runs that did not converge"), rep.text());
        assertFalse(rep.text().contains("PROVISIONAL: "), rep.text());
    }

    @Test
    void aNaNAtAComparedSampleOfAPrintedRunIsRefusedAndAtASampleNeverComparedIsNot() {
        // Fig 4c has no digitized sample at cell 18: a NaN there is never compared. Cell 20 is a value sample.
        var never = Rdr096Step0Scorer.score(source(r -> .3, CONVERGED, true, true, (run, ro) -> {
            if (run.group() == Group.PRINTED && run.pad() == 4 && run.bin() == Bin.CENTRE && run.stim().name().equals("FIG4")) ro[17] = Double.NaN;
        }));
        assertNotNull(never.decision());
        assertFalse(never.stability().get("G4a").verdict(), "a NaN in a region fails the criterion (ledger item 1)");
        assertEquals(3, never.stability().get("G4a").readingsPassing(), "at the other three readings it holds");
        var compared = assertThrows(IllegalStateException.class, () -> Rdr096Step0Scorer.score(source(r -> .3, CONVERGED, true, true, (run, ro) -> {
            if (run.group() == Group.PRINTED && run.pad() == 4 && run.bin() == Bin.CENTRE && run.stim().name().equals("FIG4")) ro[19] = Double.NaN;
        })));
        assertTrue(compared.getMessage().contains("NaN at a compared sample"), compared.getMessage());
        assertTrue(compared.getMessage().contains("the printed model, Fig 4c, CENTRE"), compared.getMessage());
        // and the positive control's envelope refuses it too
        var positive = assertThrows(IllegalStateException.class, () -> Rdr096Step0Scorer.score(source(r -> .3, CONVERGED, true, true, (run, ro) -> {
            if (run.group() == Group.POSITIVE && run.start() == Rdr096Step0.Start.REST && run.bin() == Bin.CEILING && run.stim().name().equals("FIG1_LOW_ALONE")) ro[16] = Double.NaN;
        })));
        assertTrue(positive.getMessage().contains("the positive control, Fig 1b, CEILING"), positive.getMessage());
    }

    @Test
    void clippedEndSamplesReadNaNAndGetNoValueOtherNaNIsRefused() {
        var samples = Rdr096PassRule.load("fig4c.txt").samples();
        double[] at = Rdr096PassRule.modelAt(samples, Map.of("layer23_cross_section", new double[51]));
        var env = Rdr096Step0Scorer.noNaN(samples, at, "test");
        for (int i = 0; i < samples.size(); i++) {
            if (samples.get(i).status().equals("clipped-end")) assertTrue(Double.isNaN(at[i]) && env[i] == 0, "sample " + i);
            else assertEquals(at[i], env[i], 0);
        }
        int firstCompared = 0;
        while (samples.get(firstCompared).status().equals("clipped-end")) firstCompared++;
        at[firstCompared] = Double.NaN;
        assertThrows(IllegalStateException.class, () -> Rdr096Step0Scorer.noNaN(samples, at, "test"));
    }

    @Test
    void aPositiveControlReadFromARunThatDidNotConvergeIsNotOk() {
        var rep = Rdr096Step0Scorer.score(standard(.3, r -> r.group() == Group.POSITIVE && r.start() == Rdr096Step0.Start.REST
                                                                && r.bin() == Bin.FLOOR && r.stim().name().equals("FIG1_LOW_ALONE")
                                                                ? Outcome.NOT_CONVERGED : Outcome.CONVERGED));
        assertTrue(rep.positive().ok(), "the scorer alone is satisfied");
        assertFalse(rep.positiveOk(), "a Fig 1b run it read did not converge");
        assertTrue(rep.text().contains("a Fig 1b run did not converge"), rep.text());
    }

    @Test
    void theSecondStartsOfThePositiveControlAreComparedAndABistableOneIsReportedButDoesNotMakeTheControlNotOk() {
        var rep = Rdr096Step0Scorer.score(source(r -> switch (r.group()) {
            case PRINTED -> .3;
            case POSITIVE -> r.start() == Rdr096Step0.Start.PRINTED && r.bin() == Bin.CENTRE && r.stim().name().equals("FIG3A") ? .45 : .43;
            case POWER -> .3;
        }, CONVERGED, true, true));
        assertTrue(rep.text().contains("bistable 1 [CENTRE/FIG3A 0.0200]"), rep.text());
        assertTrue(rep.positiveOk(), "bistability is reported and is not part of ok: " + rep.text());
    }

    @Test
    void bistabilityCountsTheComparedSamplesOnly() {
        // +0.02 on the printed-start run, at a cell no digitized sample reads (Fig 4c cell 18; Fig 1b cell 4) and at one it reads
        var rep = Rdr096Step0Scorer.score(source(r -> r.group() == Group.POSITIVE ? .43 : .3, CONVERGED, true, true, (run, ro) -> {
            if (run.group() != Group.POSITIVE || run.start() != Rdr096Step0.Start.PRINTED) return;
            String s = run.stim().name();
            if (run.bin() == Bin.CENTRE && s.equals("FIG4")) ro[17] += .02;               // cell 18: not digitized
            if (run.bin() == Bin.FLOOR && s.equals("FIG1_LOW_ALONE")) ro[3] += .02;       // cell 4: between floor samples, not digitized
            if (run.bin() == Bin.CEILING && s.equals("FIG4_ATT_OFF")) ro[19] += .02;      // cell 20: a value sample of Fig 4c
            if (run.bin() == Bin.ZERO_AT_HALF && s.equals("FIG1_LOW_ALONE")) ro[16] += .02; // cell 17: a value sample of Fig 1b
        }));
        var line = rep.text().lines().filter(l -> l.contains("both starts converged")).findFirst().orElseThrow();
        assertTrue(line.contains("bistable 2 ["), line);
        assertTrue(line.contains("CEILING/FIG4_ATT_OFF 0.0200") && line.contains("ZERO_AT_HALF/FIG1_LOW_ALONE 0.0200"), line);
        assertFalse(line.contains("CENTRE/FIG4 ") || line.contains("FLOOR/FIG1_LOW_ALONE"), "a difference at a cell nothing compares is not bistability: " + line);
    }

    @Test
    void theComparedCellsOfAStimulusAreItsFiguresDigitizedSamples() {
        var dig = new LinkedHashMap<String, Rdr096PassRule.Digitized>();
        for (var f : Rdr096Step0Scorer.FIGURES) dig.put(f.name(), Rdr096PassRule.load(f.file()));
        var fig4 = Rdr096Step0Scorer.comparedCells("FIG4", dig, 51);
        assertTrue(fig4[19] && !fig4[17], "cell 20 is digitized, cell 18 is not");
        assertTrue(!fig4[0], "cell 1 is clipped-end or absent in Fig 4c: " + Arrays.toString(fig4));
        assertArrayEqualsMask(fig4, Rdr096Step0Scorer.comparedCells("FIG4_ATT_OFF", dig, 51));
        var f1 = Rdr096Step0Scorer.comparedCells("FIG1_LOW_ALONE", dig, 34);
        assertTrue(f1[0] && f1[14] && f1[16] && f1[33] && !f1[3] && !f1[7] && !f1[29], "Fig 1b without flankers: cells 1, 15 to 20 and 34 are digitized, cells 4, 8 and 30 are not");
        assertArrayEqualsMask(new boolean[] {true}, Rdr096Step0Scorer.comparedCells("FIG3B", dig, 1));
        assertThrows(IllegalArgumentException.class, () -> Rdr096Step0Scorer.comparedCells("FIG6", dig, 1));
    }

    private static void assertArrayEqualsMask(boolean[] a, boolean[] b) { assertTrue(Arrays.equals(a, b), Arrays.toString(a) + " vs " + Arrays.toString(b)); }

    @Test
    void marginsArePassRuleMarginsOnTheStimuliReadouts() {
        double[] fl = new double[34], alone = new double[34];
        fl[16] = .3; fl[17] = .25; alone[16] = .2; alone[17] = .2;
        var m = Rdr096Step0Scorer.margins(s -> switch (s) {
            case "FIG1_LOW_FLANKERS" -> fl;
            case "FIG1_LOW_ALONE" -> alone;
            case "FIG1_HIGH_FLANKERS" -> alone;
            case "FIG1_HIGH_ALONE" -> fl;
            case "FIG3A" -> new double[] {.3};
            case "FIG3B" -> new double[] {.1};
            case "FIG3C" -> new double[] {.2};
            default -> new double[51];
        });
        assertEquals(.05, m.get("G1"), 1e-12, "min(.3-.2, .25-.2)");
        assertEquals(.05, m.get("G2"), 1e-12, "min(.3-.2, .25-.2) with the curves swapped");
        assertEquals(.1, m.get("G3"), 1e-12, "min(cross - iso, alone - cross)");
        assertEquals(0, m.get("G4a"), 1e-12);
    }

    @Test
    void theFiguresAreTheOnesTheCommittedResultsTestReads() {
        assertEquals(Rdr096PassRuleResultsTest.FIGURES.size(), Rdr096Step0Scorer.FIGURES.size());
        for (int i = 0; i < Rdr096Step0Scorer.FIGURES.size(); i++) {
            var mine = Rdr096Step0Scorer.FIGURES.get(i);
            var theirs = Rdr096PassRuleResultsTest.FIGURES.get(i);
            assertEquals(theirs.name(), mine.name());
            assertEquals(theirs.file(), mine.file());
            var theirCurves = new LinkedHashMap<String, String>();
            theirs.curves().forEach((curve, st) -> theirCurves.put(curve, st.name()));
            assertEquals(theirCurves, mine.curveStim(), "Fig " + mine.name());
        }
    }

    @Test
    void theCentreRunsAreComparedWithRdr095sCommittedReadouts(@org.junit.jupiter.api.io.TempDir java.nio.file.Path tmp) throws java.io.IOException {
        var src = standard(.3, CONVERGED);
        var same = Rdr096Step0.printedRun(Bin.CENTRE, Rdr096Step0.stim("FIG4"), 4);
        var off = Rdr096Step0.printedRun(Bin.CENTRE, Rdr096Step0.stim("FIG5"), 4);
        for (var r : List.of(same, off)) {
            double[] ro = src.get(r).readout().clone();
            if (r == off) ro[3] += 1e-3;
            double[] line = Arrays.copyOf(ro, ro.length + 6);
            line[ro.length] = 100;
            line[ro.length + 1] = 1;
            LaminartGateRuns.write(tmp.resolve("CENTRE").resolve(r.stim().name() + ".fp64.txt"), "# x\n" + LaminartGateRuns.line("fp64", line));
        }
        var rep = Rdr096Step0Scorer.score(src, tmp);
        var lines = rep.text().lines().toList();
        var fig4 = lines.stream().filter(l -> l.contains("CENTRE") && l.contains("FIG4 ") && l.contains("max readout difference")).findFirst().orElseThrow();
        var fig5 = lines.stream().filter(l -> l.contains("CENTRE") && l.contains("FIG5 ") && l.contains("max readout difference")).findFirst().orElseThrow();
        assertFalse(fig4.contains("DIFFERS"), fig4);
        assertTrue(fig5.contains("DIFFERS"), fig5);
        assertTrue(lines.stream().anyMatch(l -> l.contains("FIG3A") && l.contains("no committed readout")), "an absent reference is said so");
        assertFalse(lines.stream().anyMatch(l -> l.contains("ATT_OFF") && l.contains("max readout difference")), "RDR-095 ran no attention-off stimulus");
    }
}
