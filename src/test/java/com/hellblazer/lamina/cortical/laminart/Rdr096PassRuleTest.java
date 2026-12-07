// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartGateScore.Sample;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Amount;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Basis;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Check;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Envelope;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Mode;
import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Regions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-096 Phase 1 Step 0b (ART-7l1h.2): the pass rule's logic on synthetic fixtures, one passing and one failing case
 * for each rule. Reads no gate file apart from the stimulus rasters, the seal check and the header parse; nothing
 * here runs a model. The rule-to-test map is in docs/laminart/rdr-096/ledger.md.
 */
class Rdr096PassRuleTest {

    static final double SIGMA = 1e-4;

    static int[] cells(int from, int to) {
        int[] c = new int[to - from + 1];
        for (int i = 0; i < c.length; i++) c[i] = from + i;
        return c;
    }

    /** A model curve of {@code n} cells, every cell {@code v}. */
    static double[] flat(int n, double v) {
        double[] c = new double[n];
        Arrays.fill(c, v);
        return c;
    }

    static void fill(double[] c, int fromCell, int toCell, double v) {
        for (int cell = fromCell; cell <= toCell; cell++) c[cell - 1] = v;
    }

    static Sample s(String status, double y) { return new Sample("c", 1, y, status); }

    static Envelope env(double lo, double hi) { return new Envelope(new double[] {lo}, new double[] {hi}); }

    static Envelope env(double[] lo, double[] hi) { return new Envelope(lo, hi); }

    // ---- Step 2: regions, derived from the stimulus rasters, not from any curve ----

    @Test
    void fig4RegionsComeFromTheRaster() {
        Regions r = Rdr096PassRule.regions(LaminartStimuli.FIG4.input());
        assertEquals(6, r.first(), "1-based first cell of the line (raster column 5)");
        assertEquals(43, r.last());
        assertEquals(38, r.last() - r.first() + 1);
        assertArrayEquals(cells(6, 18), r.firstThird(), "first 13 cells");
        assertArrayEquals(cells(31, 43), r.lastThird(), "last 13 cells");
        assertEquals(1, r.segments().size());
        assertArrayEquals(cells(6, 43), r.segments().get(0));
        assertEquals(0, r.gaps().length, "a solid line has no gap cells");
        assertArrayEquals(cells(44, 51), r.pastEnd());
    }

    @Test
    void fig5RegionsComeFromTheRaster() {
        Regions r = Rdr096PassRule.regions(LaminartStimuli.FIG5.input());
        assertEquals(6, r.first());
        assertEquals(41, r.last());
        assertEquals(5, r.segments().size());
        assertArrayEquals(cells(6, 9), r.segments().get(0));
        assertArrayEquals(cells(14, 17), r.segments().get(1));
        assertArrayEquals(cells(22, 25), r.segments().get(2));
        assertArrayEquals(cells(30, 33), r.segments().get(3));
        assertArrayEquals(cells(38, 41), r.segments().get(4));
        assertArrayEquals(concat(cells(10, 13), cells(18, 21), cells(26, 29), cells(34, 37)), r.gaps());
        assertArrayEquals(cells(42, 51), r.pastEnd(), "the columns beyond the span, 1-based");
    }

    @Test
    void regionsReadRows5And6OnlyAndAnyOfTheTwo() {
        // a 8 x 10 raster: columns 2-3 have input in row 5 only, column 6 in row 6 only, a stray in row 0 is ignored
        int rows = 8, cols = 10;
        double[] im = new double[rows * cols];
        im[0 * cols + 0] = 1;
        im[5 * cols + 2] = 1;
        im[5 * cols + 3] = 1;
        im[6 * cols + 6] = 1;
        Regions r = Rdr096PassRule.regions(new LaminartStimuli.Input(rows, cols, im));
        assertEquals(3, r.first());
        assertEquals(7, r.last());
        assertEquals(2, r.segments().size());
        assertArrayEquals(cells(3, 4), r.segments().get(0));
        assertArrayEquals(new int[] {7}, r.segments().get(1));
        assertArrayEquals(cells(5, 6), r.gaps());
        assertArrayEquals(cells(8, 10), r.pastEnd());
        assertArrayEquals(new int[] {3, 4}, r.firstThird(), "ceil(5 / 3) = 2 cells");
        assertArrayEquals(new int[] {6, 7}, r.lastThird());
    }

    static int[] concat(int[]... parts) {
        return Arrays.stream(parts).flatMapToInt(Arrays::stream).toArray();
    }

    // ---- Step 3: G1 to G5, a passing and a failing fixture each ----

    @Test
    void g1WithFlankersAboveWithoutAtCells17And18() {
        double[] with = flat(34, .1), without = flat(34, .1);
        fill(with, 17, 18, .25);
        fill(without, 17, 18, .20);
        Check ok = Rdr096PassRule.g1(with, without);
        assertTrue(ok.pass());
        assertEquals(.05, ok.margin(), 1e-12);
        fill(with, 18, 18, .19); // below at cell 18 only
        Check bad = Rdr096PassRule.g1(with, without);
        assertFalse(bad.pass(), "both cells must hold");
        assertEquals(-.01, bad.margin(), 1e-12, "the margin is the smaller of the two");
        assertFalse(Rdr096PassRule.g1(flat(34, .2), flat(34, .2)).pass(), "equal is not above");
    }

    @Test
    void g2WithFlankersBelowWithoutAtCells17And18() {
        double[] with = flat(34, .1), without = flat(34, .1);
        fill(with, 17, 18, .24);
        fill(without, 17, 18, .28);
        assertTrue(Rdr096PassRule.g2(with, without).pass());
        fill(with, 17, 17, .29);
        assertFalse(Rdr096PassRule.g2(with, without).pass());
    }

    @Test
    void g3IsoBelowCrossBelowAlone() {
        assertTrue(Rdr096PassRule.g3(.16, .10, .15).pass());
        assertEquals(.01, Rdr096PassRule.g3(.16, .10, .15).margin(), 1e-12);
        assertFalse(Rdr096PassRule.g3(.16, .15, .10).pass(), "cross below iso");
        assertFalse(Rdr096PassRule.g3(.14, .10, .15).pass(), "alone below cross");
    }

    @Test
    void g4aFirstThirdAboveLastThird() {
        Regions r = Rdr096PassRule.regions(LaminartStimuli.FIG4.input());
        double[] c = flat(51, .05);
        fill(c, 6, 18, .30);
        fill(c, 31, 43, .10);
        Check ok = Rdr096PassRule.g4a(c, r);
        assertTrue(ok.pass());
        assertEquals(.20, ok.margin(), 1e-12);
        fill(c, 6, 18, .08);
        assertFalse(Rdr096PassRule.g4a(c, r).pass());
        assertFalse(Rdr096PassRule.g4a(flat(51, .1), r).pass(), "equal means are not above");
    }

    @Test
    void g4bAttentionEnhancementIsPositiveAtTheStartAndDecays() {
        Regions r = Rdr096PassRule.regions(LaminartStimuli.FIG4.input());
        double[] off = flat(51, .10), on = flat(51, .10);
        fill(on, 6, 18, .15);  // +0.05 over the first third
        fill(on, 31, 43, .11); // +0.01 over the last
        Check ok = Rdr096PassRule.g4b(on, off, r);
        assertTrue(ok.pass());
        assertEquals(.04, ok.margin(), 1e-12);
        // enhancement positive at the start but not above its last-third average
        fill(on, 31, 43, .16);
        Check noDecay = Rdr096PassRule.g4b(on, off, r);
        assertFalse(noDecay.pass());
        assertEquals(-.01, noDecay.margin(), 1e-12);
        // a suppression at the start
        fill(on, 6, 18, .08);
        fill(on, 31, 43, .05);
        assertFalse(Rdr096PassRule.g4b(on, off, r).pass(), "decays but is not above 0");
    }

    @Test
    void g5aGapCellsAbovePastEndCells() {
        Regions r = Rdr096PassRule.regions(LaminartStimuli.FIG5.input());
        double[] c = flat(51, .0);
        for (int cell : r.gaps()) c[cell - 1] = .30;
        for (int cell : r.pastEnd()) c[cell - 1] = .05;
        assertTrue(Rdr096PassRule.g5a(c, r).pass());
        for (int cell : r.pastEnd()) c[cell - 1] = .35;
        assertFalse(Rdr096PassRule.g5a(c, r).pass(), "the gaps are not filled");
    }

    @Test
    void g5bFirstSegmentAboveTheOtherSegments() {
        Regions r = Rdr096PassRule.regions(LaminartStimuli.FIG5.input());
        double[] c = flat(51, .0);
        for (int i = 0; i < r.segments().size(); i++) for (int cell : r.segments().get(i)) c[cell - 1] = i == 0 ? .5 : .3;
        Check ok = Rdr096PassRule.g5b(c, r);
        assertTrue(ok.pass());
        assertEquals(.2, ok.margin(), 1e-12);
        for (int cell : r.segments().get(0)) c[cell - 1] = .25;
        assertFalse(Rdr096PassRule.g5b(c, r).pass());
    }

    @Test
    void g5bComparesTheFirstSegmentWithTheMeanOfTheOthersNotTheirMaxLastOrMinimum() {
        Regions r = Rdr096PassRule.regions(LaminartStimuli.FIG5.input());
        double[] others = {.2, .4, .35, .25}; // mean 0.30, max 0.40, last 0.25, minimum 0.20
        double[] c = flat(51, .0);
        for (int i = 1; i < r.segments().size(); i++) for (int cell : r.segments().get(i)) c[cell - 1] = others[i - 1];
        for (int cell : r.segments().get(0)) c[cell - 1] = .35; // above the mean, below the max
        Check above = Rdr096PassRule.g5b(c, r);
        assertTrue(above.pass(), "0.35 is above the mean 0.30 of the other segments");
        assertEquals(.05, above.margin(), 1e-12);
        for (int cell : r.segments().get(0)) c[cell - 1] = .28; // below the mean, above the last and the minimum
        Check below = Rdr096PassRule.g5b(c, r);
        assertFalse(below.pass(), "0.28 is below the mean though above the last segment and the minimum");
        assertEquals(-.02, below.margin(), 1e-12);
    }

    @Test
    void g5cAttentionEnhancementOverTheFirstSegmentIsAboveZero() {
        Regions r = Rdr096PassRule.regions(LaminartStimuli.FIG5.input());
        double[] off = flat(51, .3), on = flat(51, .3);
        for (int cell : r.segments().get(0)) on[cell - 1] = .35;
        assertTrue(Rdr096PassRule.g5c(on, off, r).pass());
        for (int cell : r.segments().get(0)) on[cell - 1] = .25; // the RDR-095 finding: attention suppresses
        assertFalse(Rdr096PassRule.g5c(on, off, r).pass());
    }

    @Test
    void aCriterionWithMissingDataFailsAndIsNotNaNPassing() {
        Regions r = Rdr096PassRule.regions(LaminartStimuli.FIG4.input());
        double[] c = flat(51, Double.NaN);
        Check x = Rdr096PassRule.g4a(c, r);
        assertFalse(x.pass(), "no digitized cells in a region: not a pass");
        assertTrue(Double.isNaN(x.margin()));
    }

    @Test
    void aPaperCurveMeanSkipsCellsThatWereNotDigitized() {
        double[] c = flat(10, Double.NaN);
        c[2] = .2;
        c[4] = .4;
        assertEquals(.3, Rdr096PassRule.meanDigitized(c, new int[] {3, 4, 5}), 1e-12,
                     "cell 4 is missing (as Fig 4c cell 18)");
        assertTrue(Double.isNaN(Rdr096PassRule.meanDigitized(c, new int[] {1, 2})));
    }

    @Test
    void aModelCurveWithNaNInARegionFailsClosed() {
        Regions r = Rdr096PassRule.regions(LaminartStimuli.FIG4.input());
        double[] c = flat(51, .05);
        fill(c, 6, 18, .30);
        fill(c, 31, 43, .10);
        assertTrue(Rdr096PassRule.g4a(c, r).pass());
        c[9] = Double.NaN; // one NaN cell in the first third, as a diverged run would leave
        Check m = Rdr096PassRule.g4a(c, r);
        assertFalse(m.pass(), "a model curve is not allowed gaps");
        assertTrue(Double.isNaN(m.margin()));
        assertTrue(Double.isNaN(Rdr096PassRule.mean(c, new int[] {9, 10, 11})));
        assertTrue(Rdr096PassRule.g4aPaper(c, r).pass(), "the same curve read as a digitized one skips the cell");
        double[] f5 = flat(51, .1);
        Regions r5 = Rdr096PassRule.regions(LaminartStimuli.FIG5.input());
        f5[11] = Double.NaN; // a gap cell
        assertFalse(Rdr096PassRule.g5a(f5, r5).pass());
        assertTrue(Double.isNaN(Rdr096PassRule.g5a(f5, r5).margin()));
    }

    // ---- Item 1: the reading the shape criteria are scored at ----

    @Test
    void shapeVerdictIsTakenAtCentreAndTheOtherReadingsAreReportedOnly() {
        Map<Bin, Boolean> held = new LinkedHashMap<>();
        for (Bin b : Bin.values()) held.put(b, true);
        var all = Rdr096PassRule.stability(held);
        assertTrue(all.verdict());
        assertTrue(all.stable());
        assertEquals(4, all.readingsPassing());

        held.put(Bin.FLOOR, false); // a flip at another reading: verdict unchanged, reported unstable
        var flip = Rdr096PassRule.stability(held);
        assertTrue(flip.verdict(), "the verdict reading is CENTRE");
        assertFalse(flip.stable());
        assertEquals(3, flip.readingsPassing());

        held.put(Bin.CENTRE, false);
        assertFalse(Rdr096PassRule.stability(held).verdict(), "a fail at CENTRE fails the criterion");
        assertEquals(Bin.CENTRE, Rdr096PassRule.VERDICT_READING);
    }

    @Test
    void stabilityTakesTheEightDrawsToo() {
        Map<Bin, Boolean> held = new LinkedHashMap<>();
        for (Bin b : Bin.values()) held.put(b, true);
        boolean[] draws = {true, true, true, true, true, true, true, true};
        var all = Rdr096PassRule.stability(held, draws);
        assertTrue(all.stable());
        assertEquals(8, all.drawsPassing());
        draws[3] = false;
        var one = Rdr096PassRule.stability(held, draws);
        assertTrue(one.verdict(), "a draw that flips does not change the verdict");
        assertFalse(one.stable(), "but the criterion is reading-sensitive");
        assertEquals(7, one.drawsPassing());
        assertEquals(8, one.draws());
    }

    // ---- Step 5: the amount criterion ----

    @Test
    void envelopeIsMinAndMaxOverTheReadingsAndWidthIsTheirDifference() {
        Envelope e = Envelope.of(new double[][] {{.1, .5}, {.3, .4}, {.2, .6}, {.15, .45}});
        assertArrayEquals(new double[] {.1, .4}, e.lo(), 1e-12);
        assertArrayEquals(new double[] {.3, .6}, e.hi(), 1e-12);
        assertEquals(.2, e.width(0), 1e-12);
        assertEquals(.2, e.width(1), 1e-12);
    }

    @Test
    void valueSampleIsInsideTheEnvelopeWidenedBySigma() {
        Envelope e = env(.20, .22);
        for (double y : new double[] {.20, .21, .22, .22 + SIGMA, .20 - SIGMA}) {
            assertEquals(1, one(s("value", y), e).passed(), "y " + y + " passes");
        }
        for (double y : new double[] {.22 + SIGMA + 1e-9, .20 - SIGMA - 1e-9}) {
            Amount a = one(s("value", y), e);
            assertEquals(1, a.compared());
            assertEquals(0, a.passed(), "y " + y + " is outside the widened envelope");
        }
    }

    @Test
    void floorAndBelowAxisSamplesPassWhenTheEnvelopeReachesWithinSigmaOfZero() {
        for (String status : new String[] {"floor", "below-axis"}) {
            double y = status.equals("floor") ? 1e-6 : -.04; // the paper's value is not read
            assertEquals(1, one(s(status, y), env(0, .2)).passed(), status + " envelope reaches 0");
            assertEquals(1, one(s(status, y), env(SIGMA, .2)).passed(), status + " lo exactly sigma");
            Amount miss = one(s(status, y), env(SIGMA + 1e-9, .2));
            assertEquals(1, miss.compared(), status + " is compared");
            assertEquals(0, miss.passed(), status + " lo above sigma");
        }
        // the paper's value never enters: the same envelope gives the same result whatever y is
        assertEquals(0, one(s("floor", 0.0), env(.12, .23)).passed());
        assertEquals(0, one(s("floor", 0.9), env(.12, .23)).passed());
    }

    @Test
    void clippedEndSamplesAreNotCompared() {
        Amount a = one(s("clipped-end", -.07), env(.2, .3));
        assertEquals(0, a.compared());
        assertEquals(0, a.considered(), "a clipped-end point is not a sample at all");
    }

    @Test
    void uninformativeIsAnEnvelopeWiderThan005AndItIsReportedOnCalibration() {
        List<Sample> ss = List.of(s("value", .30), s("value", .30), s("floor", 0));
        Envelope printed = env(new double[] {.2, .2, 0}, new double[] {.2 + .049, .2 + .051, .051});
        Amount a = Rdr096PassRule.amount(ss, y(ss), printed, printed, SIGMA, Basis.ALL, Mode.CALIBRATION);
        assertEquals(3, a.considered());
        assertEquals(2, a.uninformative(), "width 0.049 is informative; 0.051 is not");
        assertEquals(3, a.compared(), "calibration compares every sample");
    }

    @Test
    void onHeldOutUninformativeSamplesAreSkippedByTheProtocolsEnvelopeNotTheCandidates() {
        List<Sample> ss = List.of(s("value", .30), s("value", .30), s("floor", 0));
        Envelope printed = env(new double[] {.1, .2, 0}, new double[] {.3, .2, .0}); // sample 0 is 0.2 wide
        Envelope candidate = env(new double[] {.29, .29, 0}, new double[] {.31, .31, 0}); // narrow everywhere
        Amount a = Rdr096PassRule.amount(ss, y(ss), candidate, printed, SIGMA, Basis.ALL, Mode.HELD_OUT);
        assertEquals(2, a.compared(), "sample 0 is uninformative under the printed model's envelope");
        assertEquals(1, a.uninformative());
        // a candidate with a wide envelope does not exempt itself from a sample
        Envelope wideCandidate = env(new double[] {.0, .0, 0}, new double[] {.9, .9, .0});
        Amount w = Rdr096PassRule.amount(ss, y(ss), wideCandidate, printed, SIGMA, Basis.ALL, Mode.HELD_OUT);
        assertEquals(2, w.compared());
        assertEquals(1, w.uninformative());
    }

    @Test
    void aHeldOutFigureWithMoreThan20PercentUninformativeIsCapped() {
        assertFalse(capped(2, 10), "exactly 20% is not more than 20%");
        assertTrue(capped(3, 10));
        assertFalse(capped(0, 3));
        // the printed model's own calibration figures would be capped by this rule (RDR 254-257): 8 of 30, 14 of 49
        assertTrue(capped(8, 30));
        assertTrue(capped(14, 49));
    }

    static boolean capped(int uninformative, int considered) {
        return new Amount(0, 0, uninformative, considered, 0).capped();
    }

    @Test
    void aFigurePassesOnAmountAtEightyPercentOfComparedSamples() {
        assertTrue(new Amount(5, 4, 0, 5, 0).passes(), "4 of 5 is exactly 80%");
        assertFalse(new Amount(5, 3, 0, 5, 0).passes());
        assertTrue(new Amount(10, 8, 0, 10, 0).passes());
        assertFalse(new Amount(10, 7, 0, 10, 0).passes());
        assertEquals(.8, new Amount(5, 4, 0, 5, 0).fraction(), 1e-12);
        Amount none = new Amount(0, 0, 0, 3, 3);
        assertTrue(Double.isNaN(none.fraction()));
        assertFalse(none.passes(), "no compared sample: no pass, and no criterion");
        assertFalse(none.hasCriterion());
    }

    @Test
    void aHeldOutFigureNeedsAtLeastThreeComparedSamplesForAnAmountCriterion() {
        assertFalse(new Amount(2, 2, 0, 4, 0).hasHeldOutCriterion(), "2 compared: ordering-only");
        assertTrue(new Amount(3, 3, 0, 4, 0).hasHeldOutCriterion());
        assertEquals(3, Rdr096PassRule.MIN_COMPARED_HELD_OUT);
    }

    @Test
    void basisSelectsWhichSampleClassesAreCompared() {
        List<Sample> ss = List.of(s("value", .21), s("value", .21), s("floor", 0), s("below-axis", -.04),
                                  s("clipped-end", -.07));
        Envelope e = env(flat5(.20), flat5(.22));
        Amount all = Rdr096PassRule.amount(ss, y(ss), e, e, SIGMA, Basis.ALL, Mode.CALIBRATION);
        assertEquals(4, all.compared());
        assertEquals(2, all.passed(), "the two floor-class samples miss: lo .20 is above sigma");
        Amount value = Rdr096PassRule.amount(ss, y(ss), e, e, SIGMA, Basis.VALUE_ONLY, Mode.CALIBRATION);
        assertEquals(2, value.compared());
        assertEquals(2, value.passed());
        Amount floors = Rdr096PassRule.amount(ss, y(ss), e, e, SIGMA, Basis.NON_VALUE_ONLY, Mode.CALIBRATION);
        assertEquals(2, floors.compared(), "an underpowered figure keeps its floor and below-axis samples");
        assertEquals(0, floors.passed());
        assertEquals(4, floors.considered(), "considered counts every non-clipped sample whatever the basis");
    }

    static double[] flat5(double v) { return flat(5, v); }

    static double[] y(List<Sample> ss) { return ss.stream().mapToDouble(Sample::y).toArray(); }

    /** One sample against one envelope, calibration, every class compared. */
    static Amount one(Sample smp, Envelope e) {
        return Rdr096PassRule.amount(List.of(smp), new double[] {smp.y()}, e, e, SIGMA, Basis.ALL, Mode.CALIBRATION);
    }

    // ---- the provenance record's sigma, and the seal ----

    @Test
    void sigmaIsParsedFromTheProvenanceHeaderNotFixed() {
        String h = "# Fig X\n# Source: somewhere\n# Axis maps fitted from the tick marks; max y-map residual 3e-05 (value "
                   + "units), x samples sit on integer cells within 0.005.\n# status: ...\ncurve 1.0 0.2 value\n";
        assertEquals(3e-5, Rdr096PassRule.sigma(h.getBytes(StandardCharsets.UTF_8)), 0);
        String h2 = h.replace("3e-05", "9.1e-07");
        assertEquals(9.1e-7, Rdr096PassRule.sigma(h2.getBytes(StandardCharsets.UTF_8)), 0);
        String dotted = h.replace("3e-05 (value units)", "0.0001. (value units)");
        assertEquals(1e-4, Rdr096PassRule.sigma(dotted.getBytes(StandardCharsets.UTF_8)), 0, "a trailing period");
        assertThrows(IllegalStateException.class,
                     () -> Rdr096PassRule.sigma("# no residual here\ncurve 1 .2 value\n".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void aSealedFileIsCheckedBeforeItIsParsed() throws IOException {
        byte[] real = LaminartGateScore.bytes("fig4c.txt");
        Rdr096PassRule.assertSealed("fig4c.txt", real); // holds
        byte[] tampered = real.clone();
        tampered[tampered.length - 3] ^= 1;
        assertThrows(AssertionError.class, () -> Rdr096PassRule.assertSealed("fig4c.txt", tampered));
        // load() asserts the seal first: bytes that would make the parser throw something else never reach it
        byte[] unparseable = "# max y-map residual nonsense\ncurve one two value\n".getBytes(StandardCharsets.UTF_8);
        assertThrows(RuntimeException.class, () -> LaminartGateScore.samples(unparseable), "the parser does throw here");
        assertThrows(AssertionError.class, () -> Rdr096PassRule.load("fig5c.txt", unparseable));
        assertThrows(AssertionError.class, () -> Rdr096PassRule.loadHeldOut("fig4c.txt", unparseable));
        assertThrows(AssertionError.class, () -> Rdr096PassRule.load("fig5c.txt", tampered));
        // an unsealed file has no seal to assert
        Rdr096PassRule.assertSealed("fig1b.txt", new byte[] {1});
    }

    @Test
    void aHeldOutLoadFailsClosedWhenTheFileHasNoSealEntry() {
        var err = assertThrows(AssertionError.class, () -> Rdr096PassRule.loadHeldOut("fig1b.txt"));
        assertTrue(err.getMessage().contains("no seal entry"), err.getMessage());
        assertEquals(46, Rdr096PassRule.loadHeldOut("fig4c.txt").samples().size(), "sealed, then parsed");
    }

    // ---- Step 6: the controls ----

    @Test
    void nullControlEveryPrintedFractionIsBelowEightyPercent() {
        Map<String, Amount> printed = new LinkedHashMap<>();
        printed.put("1b", new Amount(30, 6, 8, 30, 0));
        printed.put("3e", new Amount(3, 0, 0, 3, 0));
        var ok = Rdr096PassRule.nullControl(printed);
        assertTrue(ok.ok());
        assertTrue(ok.violations().isEmpty());

        printed.put("5c", new Amount(10, 8, 0, 10, 0)); // 80% is a pass, so the null control fails
        var bad = Rdr096PassRule.nullControl(printed);
        assertFalse(bad.ok());
        assertEquals(List.of("5c"), bad.violations());
    }

    @Test
    void nullControlIsUndefinedForAFigureWithNoAmountCriterion() {
        Map<String, Amount> printed = new LinkedHashMap<>();
        printed.put("1b", new Amount(30, 6, 8, 30, 0));
        printed.put("3e", new Amount(0, 0, 0, 3, 3)); // underpowered with no floor samples
        var r = Rdr096PassRule.nullControl(printed);
        assertTrue(r.ok(), "undefined is not a violation");
        assertEquals(List.of("3e"), r.undefined());
    }

    @Test
    void positiveControlPassesTheVariantAgainstItselfAndMissesThePrintedModelOnValueSamples() {
        // Fig 1b stand-in: four value samples and a floor; the variant sits 0.13 below the printed model
        List<Sample> ss = List.of(s("value", .25), s("value", .25), s("value", .24), s("value", .24), s("floor", 0));
        double[] variantCentre = {.25, .25, .24, .24, 0};
        Envelope variant = env(new double[] {.24, .24, .23, .23, 0}, new double[] {.26, .26, .25, .25, 0});
        Envelope printed = env(new double[] {.37, .37, .36, .36, .12}, new double[] {.39, .39, .38, .38, .20});
        var ok = Rdr096PassRule.positiveControl(ss, variantCentre, variant, printed, SIGMA);
        assertTrue(ok.self().passes());
        assertFalse(ok.printed().passes());
        assertEquals(0, ok.printed().passed());
        assertEquals(4, ok.printed().compared(), "the control rests on the value samples");
        assertTrue(ok.ok());
    }

    @Test
    void positiveControlFailsWhenThePlumbingCannotTellTheModelsApart() {
        List<Sample> ss = List.of(s("value", .25), s("value", .25), s("value", .24), s("value", .24), s("floor", 0));
        double[] variantCentre = {.25, .25, .24, .24, 0};
        Envelope variant = env(new double[] {.24, .24, .23, .23, 0}, new double[] {.26, .26, .25, .25, 0});
        // the printed model matches the variant on the value samples and differs only on the floor: the floor rule
        // would still miss it, but the control reads value samples, so it cannot show a miss
        Envelope printed = env(new double[] {.24, .24, .23, .23, .12}, new double[] {.26, .26, .25, .25, .20});
        var r = Rdr096PassRule.positiveControl(ss, variantCentre, variant, printed, SIGMA);
        assertTrue(r.printed().passes());
        assertFalse(r.ok());
        // and a variant outside its own envelope cannot pass itself
        var self = Rdr096PassRule.positiveControl(ss, new double[] {.5, .5, .5, .5, 0}, variant, printed, SIGMA);
        assertFalse(self.self().passes());
        assertFalse(self.ok());
    }

    // ---- Step 6: the power control ----

    @Test
    void aDrawPassesOnValueSamplesOnlyAgainstThePrintedEnvelope() {
        List<Sample> ss = List.of(s("value", 0), s("value", 0), s("value", 0), s("value", 0), s("value", 0),
                                  s("floor", 0));
        Envelope printed = env(new double[] {.2, .2, .2, .2, .2, 0}, new double[] {.3, .3, .3, .3, .3, 0});
        double[] inside = {.25, .25, .25, .25, .25, .9}; // the floor sample's draw output is far outside: not read
        Amount ok = Rdr096PassRule.drawAmount(ss, inside, printed, SIGMA);
        assertEquals(5, ok.compared(), "floor samples are not used");
        assertTrue(Rdr096PassRule.drawPasses(true, ok));
        double[] mostlyOut = {.25, .25, .9, .9, .9, 0};
        Amount bad = Rdr096PassRule.drawAmount(ss, mostlyOut, printed, SIGMA);
        assertFalse(Rdr096PassRule.drawPasses(true, bad));
        assertFalse(Rdr096PassRule.drawPasses(false, ok), "a non-converged or diverged draw fails every figure");
    }

    @Test
    void aFigureIsUnderpoweredWhenFewerThanSixOfEightDrawsPass() {
        assertFalse(Rdr096PassRule.power(draws(6)).underpowered());
        assertFalse(Rdr096PassRule.power(draws(8)).underpowered());
        var five = Rdr096PassRule.power(draws(5));
        assertTrue(five.underpowered());
        assertEquals(5, five.passing());
        assertEquals(8, five.draws());
        assertEquals(Basis.ALL, Rdr096PassRule.basis(Rdr096PassRule.power(draws(7))));
        assertEquals(Basis.NON_VALUE_ONLY, Rdr096PassRule.basis(five));
    }

    static boolean[] draws(int passing) {
        boolean[] d = new boolean[8];
        for (int i = 0; i < passing; i++) d[i] = true;
        return d;
    }

    @Test
    void anUnderpoweredFigureKeepsItsShapeCriteriaAndScoresOnFloorAndBelowAxisAlone() {
        List<Sample> ss = List.of(s("value", .21), s("floor", 0), s("below-axis", -.04));
        Envelope e = env(flat(3, 0), flat(3, .30));
        Amount floors = Rdr096PassRule.amount(ss, y(ss), e, e, SIGMA, Basis.NON_VALUE_ONLY, Mode.CALIBRATION);
        assertEquals(2, floors.compared());
        var shapeFail = Rdr096PassRule.figure(List.of(new Check("G", false, -.1)), floors);
        assertFalse(shapeFail.pass(), "the shape criteria stay in the conjunction");
        var shapeOk = Rdr096PassRule.figure(List.of(new Check("G", true, .1)), floors);
        assertTrue(shapeOk.pass());
        assertTrue(shapeOk.hasAmount());
    }

    @Test
    void aFigureWithNeitherValueNorFloorSamplesHasNoAmountCriterion() {
        // Fig 3e: three value samples and nothing else, underpowered
        List<Sample> ss = List.of(s("value", .25), s("value", .19), s("value", .25));
        Envelope e = env(flat(3, .1), flat(3, .16));
        Amount a = Rdr096PassRule.amount(ss, y(ss), e, e, SIGMA, Basis.NON_VALUE_ONLY, Mode.CALIBRATION);
        assertEquals(0, a.compared());
        var v = Rdr096PassRule.figure(List.of(new Check("G3", true, .0037)), a);
        assertFalse(v.hasAmount());
        assertTrue(v.pass(), "a figure with no amount criterion passes on its shape criteria");
        assertFalse(Rdr096PassRule.figure(List.of(new Check("G3", false, -.001)), a).pass());
    }

    @Test
    void aFigureWithAnAmountCriterionThatFailsFails() {
        Amount low = new Amount(10, 3, 0, 10, 0);
        var v = Rdr096PassRule.figure(List.of(new Check("G1", true, .01)), low);
        assertTrue(v.hasAmount());
        assertFalse(v.amountPass());
        assertFalse(v.pass());
    }

    @Test
    void theCalibrationSetCannotGateWhenFewerThanTwoFiguresKeepValueSamples() {
        boolean[] allPass = {true, true, true, true, true};
        assertTrue(Rdr096PassRule.calibrationPasses(allPass, new boolean[] {true, true, false, false, false}));
        assertFalse(Rdr096PassRule.canGate(new boolean[] {true, false, false, false, false}));
        assertFalse(Rdr096PassRule.calibrationPasses(allPass, new boolean[] {true, false, false, false, false}),
                    "one figure with value samples: the set cannot gate, whatever passes");
        assertFalse(Rdr096PassRule.calibrationPasses(allPass, new boolean[5]),
                    "no figure keeps value samples: the set cannot gate");
        assertFalse(Rdr096PassRule.calibrationPasses(new boolean[0], new boolean[] {true, true}),
                    "the set can gate but has no figure: the empty conjunction does not pass");
        assertFalse(Rdr096PassRule.calibrationPasses(new boolean[] {true, true, false, true, true},
                                                     new boolean[] {true, true, true, true, true}),
                    "every figure must pass");
    }

    // ---- Step 7: gap measures, and the rules for underpowered figures (item 2) ----

    @Test
    void fig1FloorMeasureIsTheMeanModelValueOverTheFloorClassSamples() {
        List<Sample> ss = new java.util.ArrayList<>();
        double[] model = new double[10];
        for (int i = 0; i < 8; i++) {
            ss.add(s("floor", 1e-6));
            model[i] = .1 * (i + 1); // 0.1 .. 0.8: mean 0.45
        }
        ss.add(s("value", .25));
        model[8] = 9;
        ss.add(s("clipped-end", 0));
        model[9] = 9;
        assertEquals(.45, Rdr096PassRule.floorMeasure(ss, model), 1e-12);
    }

    @Test
    void gap2MeasureIsTheMeanSignedErrorModelMinusPaperOnValueSamples() {
        List<Sample> ss = List.of(s("value", .30), s("value", .20), s("floor", 0), s("below-axis", -.04),
                                  s("clipped-end", -.07));
        double[] model = {.25, .22, 5, 5, 5};
        assertEquals((-.05 + .02) / 2, Rdr096PassRule.gap2Measure(ss, model), 1e-12);
    }

    @Test
    void aMoveIsAChangeAbove001WithThePredictedSign() {
        assertTrue(Rdr096PassRule.moves(-.096, -.0849, +1), "raised by 0.0111");
        assertFalse(Rdr096PassRule.moves(-.096, -.0861, +1), "raised by 0.0099");
        assertFalse(Rdr096PassRule.moves(-.096, -.10, +1), "wrong sign");
        assertTrue(Rdr096PassRule.moves(.2, .18, -1));
        assertFalse(Rdr096PassRule.moves(.2, .195, -1));
        assertTrue(Rdr096PassRule.moves(.2, .18, 0), "no stated direction: either sign");
        assertTrue(Rdr096PassRule.moves(.2, .22, 0));
        assertFalse(Rdr096PassRule.moves(.2, .205, 0));
        assertFalse(Rdr096PassRule.moves(.2, Double.NaN, +1));
    }

    @Test
    void aGap2MoveOnAFigureWhoseValueSamplesAreDroppedIsReportedAndDoesNotCount() {
        assertTrue(Rdr096PassRule.gap2Moves(-.096, -.07, +1, true));
        assertFalse(Rdr096PassRule.gap2Moves(-.096, -.07, +1, false), "an underpowered figure's value samples are not read");
    }

    @Test
    void theFitObjectiveIsTheMeanOfTheKeptFiguresMeanSquaredErrors() {
        assertEquals(.03, Rdr096PassRule.fitObjective(new double[] {.02, .04, 9}, new boolean[] {true, true, false}),
                     1e-12);
        assertTrue(Double.isNaN(Rdr096PassRule.fitObjective(new double[] {.02}, new boolean[] {false})));
        List<Sample> ss = List.of(s("value", .30), s("value", .20), s("floor", 0));
        assertEquals((.05 * .05 + .02 * .02) / 2, Rdr096PassRule.mseOnValueSamples(ss, new double[] {.25, .22, 7}), 1e-12);
    }

    // ---- the review round: scopes, the null control's vacuity, held-out verdict, input checks ----

    @Test
    void aNullControlWithNoDefinedFigureIsNotOk() {
        var none = Rdr096PassRule.nullControl(new LinkedHashMap<>());
        assertFalse(none.ok(), "nothing was measured: vacuous");
        Map<String, Amount> allUndefined = new LinkedHashMap<>();
        allUndefined.put("3e", new Amount(0, 0, 0, 3, 3));
        var r = Rdr096PassRule.nullControl(allUndefined);
        assertFalse(r.ok());
        assertEquals(List.of("3e"), r.undefined());
        assertTrue(r.violations().isEmpty());
    }

    @Test
    void powerNeedsExactlyEightDraws() {
        assertThrows(IllegalArgumentException.class, () -> Rdr096PassRule.power(new boolean[7]));
        assertThrows(IllegalArgumentException.class, () -> Rdr096PassRule.power(new boolean[9]));
        assertEquals(0, Rdr096PassRule.power(new boolean[8]).passing());
    }

    @Test
    void anUnknownSampleStatusIsRejected() {
        var bad = new Sample("c", 1, .2, "valve");
        assertThrows(IllegalArgumentException.class, () -> one(bad, env(.1, .3)));
        assertEquals(1, one(s("below-axis", -.1), env(0, .3)).compared(), "the four known statuses are accepted");
    }

    @Test
    void aPaperCurveRejectsTwoSamplesAtOneCell() {
        List<Sample> ss = List.of(new Sample("c", 3.001, .2, "value"), new Sample("c", 2.999, .3, "value"));
        assertThrows(IllegalStateException.class, () -> Rdr096PassRule.paperCurve(ss, "c", 10));
        assertEquals(.2, Rdr096PassRule.paperCurve(List.of(ss.get(0)), "c", 10)[2], 0);
    }

    static final Amount GOOD = new Amount(5, 5, 0, 5, 0);

    @Test
    void aDrawThatFailsOnAStimulusOfAnotherFigureFailsEveryCalibrationFigureOfThatDraw() {
        Amount[] calibration = {GOOD, GOOD, GOOD, GOOD, GOOD}; // figures 1b, 1c, 3e, 4c, 5c: every one would pass
        // eleven calibration stimuli; the draw diverges on the tenth, which belongs to Fig 5c only
        boolean[] converged = new boolean[11];
        Arrays.fill(converged, true);
        assertArrayEquals(new boolean[] {true, true, true, true, true},
                          Rdr096PassRule.drawPassesByFigure(converged, calibration));
        converged[9] = false;
        assertArrayEquals(new boolean[5], Rdr096PassRule.drawPassesByFigure(converged, calibration),
                          "Fig 1b, 1c, 3e and 4c fail too: the draw does not count on any figure");
    }

    @Test
    void aHeldOutStimulusFailingNeverChangesCalibrationPowerAndFailsEveryHeldOutFigure() {
        Amount[] calibration = {GOOD, GOOD, GOOD, GOOD, GOOD}, heldOut = {GOOD, GOOD};
        boolean[] calOk = new boolean[11], hoOk = {true, true, true, true};
        Arrays.fill(calOk, true);
        var fine = Rdr096PassRule.drawResult(calOk, calibration, hoOk, heldOut);
        assertArrayEquals(new boolean[] {true, true, true, true, true}, fine.calibration());
        assertArrayEquals(new boolean[] {true, true}, fine.heldOut());
        boolean[] hoBad = {true, false, true, true}; // one held-out stimulus diverged
        var held = Rdr096PassRule.drawResult(calOk, calibration, hoBad, heldOut);
        assertArrayEquals(fine.calibration(), held.calibration(), "calibration power is unchanged");
        assertArrayEquals(new boolean[2], held.heldOut(), "every held-out figure fails for that draw");
        boolean[] calBad = calOk.clone();
        calBad[0] = false;
        var cal = Rdr096PassRule.drawResult(calBad, calibration, hoOk, heldOut);
        assertArrayEquals(new boolean[5], cal.calibration());
        assertArrayEquals(fine.heldOut(), cal.heldOut(), "and the reverse: calibration failure leaves held-out alone");
        assertArrayEquals(new boolean[1], Rdr096PassRule.drawPassesByFigure(new boolean[0], new Amount[] {GOOD}),
                          "a draw with no convergence record does not pass");
    }

    @Test
    void heldOutPowerReadsAllValueSamplesAsCalibrationDoes() {
        // sample 0's printed envelope is 0.3 wide (uninformative); the draw output sits inside it, the others outside
        List<Sample> ss = List.of(s("value", 0), s("value", 0), s("value", 0), s("value", 0), s("value", 0));
        Envelope printed = env(new double[] {.1, .2, .2, .2, .2}, new double[] {.4, .22, .22, .22, .22});
        double[] draw = {.25, .5, .5, .5, .5};
        assertEquals(Rdr096PassRule.PowerSamples.ALL_VALUE, Rdr096PassRule.POWER_SAMPLES);
        Amount all = Rdr096PassRule.drawAmount(ss, draw, printed, SIGMA);
        assertEquals(5, all.compared(), "the wide-envelope sample counts toward the draw's 80%");
        assertEquals(1, all.passed());
        Amount informative = Rdr096PassRule.drawAmount(ss, draw, printed, SIGMA,
                                                       Rdr096PassRule.PowerSamples.INFORMATIVE_ONLY);
        assertEquals(4, informative.compared());
        assertEquals(0, informative.passed());
    }

    @Test
    void aHeldOutFigureWithTwoComparedSamplesIsOrderingOnlyAndWithThreeHasAnAmountCriterion() {
        var shape = List.of(new Check("G", true, .1));
        var two = Rdr096PassRule.heldOutFigure(shape, new Amount(2, 0, 0, 2, 0), Basis.ALL);
        assertFalse(two.hasAmount());
        assertTrue(two.orderingOnly());
        assertTrue(two.pass(), "no amount criterion: scored on shape alone, even though both samples miss");
        assertFalse(two.clean());
        var threeMiss = Rdr096PassRule.heldOutFigure(shape, new Amount(3, 2, 0, 3, 0), Basis.ALL);
        assertTrue(threeMiss.hasAmount());
        assertFalse(threeMiss.pass(), "2 of 3 is below 80%");
        var threeAll = Rdr096PassRule.heldOutFigure(shape, new Amount(3, 3, 0, 3, 0), Basis.ALL);
        assertTrue(threeAll.pass());
        assertTrue(threeAll.clean());
        assertFalse(Rdr096PassRule.heldOutFigure(List.of(new Check("G", false, -1)), new Amount(3, 3, 0, 3, 0),
                                                 Basis.ALL).pass(), "shape still counts");
    }

    @Test
    void theHeldOutMinimumDoesNotApplyToAnUnderpoweredFiguresFloorAndBelowAxisSamples() {
        var shape = List.of(new Check("G", true, .1));
        var floors = Rdr096PassRule.heldOutFigure(shape, new Amount(2, 0, 0, 5, 3), Basis.NON_VALUE_ONLY);
        assertTrue(floors.hasAmount(), "two floor-class samples are enough: the RDR's floor rule stands");
        assertFalse(floors.pass());
        assertFalse(floors.clean(), "an underpowered figure is not clean");
        var none = Rdr096PassRule.heldOutFigure(shape, new Amount(0, 0, 0, 5, 5), Basis.NON_VALUE_ONLY);
        assertFalse(none.hasAmount());
    }

    @Test
    void aCappedHeldOutFigureIsNotCleanWhateverItsBasis() {
        var shape = List.of(new Check("G", true, .1));
        var capped = Rdr096PassRule.heldOutFigure(shape, new Amount(4, 4, 3, 10, 6), Basis.ALL);
        assertTrue(capped.capped());
        assertFalse(capped.clean());
        assertTrue(capped.pass(), "capped figures still score; they count toward 'consistent' only");
        var notCapped = Rdr096PassRule.heldOutFigure(shape, new Amount(8, 8, 2, 10, 2), Basis.ALL);
        assertFalse(notCapped.capped());
        assertTrue(notCapped.clean());
    }
}
