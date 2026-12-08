// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Cells;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Measure;
import com.hellblazer.lamina.cortical.laminart.Rdr097Measures.Tri;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-097's measures on hand-built readouts of known value: S1, S2, R1, R2, the G4(a), G5(a), G5(b) bars, the attention
 * gain A, the guard G1 to G3, the modulation check and the tier rule. Nothing here runs the model except
 * {@link #theReadoutsOfAFinishedCopyReadV1AndV2AndTheRows}, which sets the z of a copy by hand.
 */
class Rdr097MeasuresTest {

    static final int ROWS = 12, COLS = 51, N = ROWS * COLS;

    /** A 51-cell curve of {@code v}. */
    static double[] flat(double v) {
        double[] a = new double[Rdr097Measures.CELLS];
        Arrays.fill(a, v);
        return a;
    }

    /** z of a 12 x 51 lattice: all 0, with plane 1's row 5 and row 6 set from the arrays (cells 1 to 51). */
    static double[] z(double[] row5, double[] row6) {
        double[] z = new double[2 * N];
        for (int c = 0; c < COLS; c++) {
            z[N + 5 * COLS + c] = row5[c];
            z[N + 6 * COLS + c] = row6[c];
        }
        return z;
    }

    // ---------------------------------------------------------------- readouts

    @Test
    void theReadoutIsTheRectifiedMeanOfRows5And6OnThePlaneOfTheHorizontalLine() {
        double[] r5 = flat(0), r6 = flat(0);
        r5[10] = -.1; r6[10] = .3;   // rectified: (0 + .3) / 2
        r5[11] = .2; r6[11] = .4;    // (.2 + .4) / 2
        double[] z = z(r5, r6);
        z[0 * N + 5 * COLS + 12] = 9;        // plane 0 is not read
        z[N + 4 * COLS + 13] = 9;            // row 4 is not read
        z[N + 7 * COLS + 14] = 9;            // row 7 is not read
        double[] got = Rdr097Measures.readout(z, ROWS, COLS, LaminartStimuli.FIG4);
        assertEquals(51, got.length);
        assertEquals(.15, got[10], 1e-15);
        assertEquals(.3, got[11], 1e-15);
        assertEquals(0, got[12], 0);
        assertEquals(0, got[13], 0);
        assertEquals(0, got[14], 0);
        // the same cells as LaminartReadout reads
        assertArrayEquals(LaminartReadout.read(LaminartStimuli.FIG5, ROWS, COLS, (r, c, k) -> z[k * N + r * COLS + c]),
                          Rdr097Measures.readout(z, ROWS, COLS, LaminartStimuli.FIG5), 0);
    }

    @Test
    void theRowsAreTheRawHorizontalPlaneZOfRow5AndRow6() {
        double[] r5 = flat(0), r6 = flat(0);
        r5[10] = -.1; r6[10] = .3;
        double[] z = z(r5, r6);
        assertEquals(-.1, Rdr097Measures.row(z, ROWS, COLS, 5)[10], 0, "raw, not rectified");
        assertEquals(.3, Rdr097Measures.row(z, ROWS, COLS, 6)[10], 0);
        assertEquals(0, Rdr097Measures.row(z, ROWS, COLS, 4)[10], 0);
        assertThrows(IllegalArgumentException.class, () -> Rdr097Measures.row(z, ROWS, COLS, 12));
    }

    @Test
    void aPaddedGridIsReadFromItsOffsetSoCells1To51KeepTheirMeaning() {
        int cols = 75, off = 12, n = ROWS * cols;
        double[] z = new double[2 * n];
        for (int c = 0; c < cols; c++) {
            z[n + 5 * cols + c] = c;
            z[n + 6 * cols + c] = c + .5;
        }
        double[] rd = Rdr097Measures.readout(z, ROWS, cols, LaminartStimuli.FIG4);
        assertEquals(51, rd.length);
        assertEquals(off + .25, rd[0], 1e-12, "cell 1 is column 12");
        assertEquals(off + 50 + .25, rd[50], 1e-12, "cell 51 is column 62");
        for (int i = 0; i < 51; i++) {
            double want = (LaminartReadout.plus(Rdr097Measures.row(z, ROWS, cols, 5)[i]) + LaminartReadout.plus(Rdr097Measures.row(z, ROWS, cols, 6)[i])) / 2;
            assertEquals(want, rd[i], 1e-12, "the readout is the rectified mean of the per-row cells, cell " + (i + 1));
        }
        assertArrayEquals(LaminartReadout.read(LaminartStimuli.FIG4, ROWS, cols, (r, c, k) -> z[k * n + r * cols + c]), rd, 0, "the shared read");
        assertEquals(LaminartReadout.fig45Pad(75), Rdr097Measures.pad(75));
        assertEquals(off, Rdr097Measures.row(z, ROWS, cols, 5)[0], 0);
        assertEquals(off + 50, Rdr097Measures.row(z, ROWS, cols, 5)[50], 0);
        assertEquals(12, Rdr097Measures.pad(75));
        assertEquals(0, Rdr097Measures.pad(51));
        assertThrows(IllegalArgumentException.class, () -> Rdr097Measures.pad(50), "narrower than 51 cells");
        assertThrows(IllegalArgumentException.class, () -> Rdr097Measures.pad(52), "an odd pad is not symmetric");
    }

    @Test
    void theReadoutsOfAFinishedCopyReadV1AndV2AndTheRows() {
        var eq = new LaminartEquations(ROWS, COLS, new double[N], 0, 5.5, 5.5, Bin.CENTRE, false, true);
        eq.v1.z[N + 5 * COLS + 46] = .2;  // V1 row 5, cell 47
        eq.v1.z[N + 6 * COLS + 46] = -.1;
        eq.v2.z[N + 5 * COLS + 47] = .5;  // V2 row 5, cell 48
        eq.v2.z[N + 6 * COLS + 47] = .1;
        Cells c = Rdr097Measures.cells(eq, LaminartStimuli.FIG4);
        assertEquals(.1, c.v1()[46], 1e-15);
        assertEquals(0, c.v2()[46], 0);
        assertEquals(.3, c.v2()[47], 1e-15);
        assertEquals(0, c.v1()[47], 0);
        assertEquals(.2, c.v1Row5()[46], 0);
        assertEquals(-.1, c.v1Row6()[46], 0);
        assertEquals(.5, c.v2Row5()[47], 0);
        assertEquals(.1, c.v2Row6()[47], 0);
        // a Fig 1 stimulus has no rows
        var fig1 = new LaminartEquations(16, 16, new double[256], 0, 5.5, 5.5, Bin.CENTRE, false, true);
        var f = Rdr097Measures.cells(fig1, LaminartStimuli.FIG1_LOW_FLANKERS);
        assertEquals(16, f.v1().length);
        assertEquals(0, f.v1Row5().length);
    }

    // ---------------------------------------------------------------- S1, S2

    @Test
    void theSpreadIsTheMeanOverCells47To51AndOnlyThose() {
        double[] r = flat(5);               // cells 1 to 46 are large and unread
        double[] want = {.01, .02, .03, 0, .0};
        for (int i = 0; i < 5; i++) r[46 + i] = want[i];
        assertEquals(.012, Rdr097Measures.spread(r), 1e-15);
        assertTrue(Rdr097Measures.spreadMet(Rdr097Measures.spread(r)));
        double[] hi = flat(0);
        hi[45] = 9;                         // cell 46 is not read
        assertEquals(0, Rdr097Measures.spread(hi), 0);
        hi[46] = .1;                        // cell 47 is
        assertEquals(.02, Rdr097Measures.spread(hi), 1e-15);
        double[] hi2 = flat(0);
        hi2[50] = .5;                       // cell 51 is
        assertEquals(.1, Rdr097Measures.spread(hi2), 1e-15);
    }

    @Test
    void theSpreadBarIsStrictlyBelow002AndNaNFails() {
        assertTrue(Rdr097Measures.spreadMet(Math.nextDown(.02)));
        assertFalse(Rdr097Measures.spreadMet(.02));
        assertFalse(Rdr097Measures.spreadMet(.0242), "T+ 1.0 on Fig 4 (research-7): 0.0242 misses");
        assertTrue(Rdr097Measures.spreadMet(.0126), "T+ 1.0 on Fig 5 (research-7): 0.0126 meets");
        assertFalse(Rdr097Measures.spreadMet(Double.NaN));
        double[] nan = flat(0);
        nan[48] = Double.NaN;
        assertFalse(Rdr097Measures.spreadMet(Rdr097Measures.spread(nan)));
    }

    // ---------------------------------------------------------------- R1, R2

    @Test
    void theLineCellsAreFig4Cells6To43AndFig5sDashCells() {
        assertEquals(38, Rdr097Measures.FIG4_LINE.length);
        assertEquals(6, Rdr097Measures.FIG4_LINE[0]);
        assertEquals(43, Rdr097Measures.FIG4_LINE[37]);
        assertArrayEquals(new int[] {6, 7, 8, 9, 14, 15, 16, 17, 22, 23, 24, 25, 30, 31, 32, 33, 38, 39, 40, 41}, Rdr097Measures.FIG5_DASH);
    }

    @Test
    void theLineCellsAreTheCellsTheStimulusRastersDrive() {
        var r4 = Rdr097Measures.regions("FIG4");
        assertEquals(6, r4.first());
        assertEquals(43, r4.last());
        var r5 = Rdr097Measures.regions("FIG5");
        int[] dash = r5.segments().stream().flatMapToInt(Arrays::stream).toArray();
        assertArrayEquals(Rdr097Measures.FIG5_DASH, dash, "the dashes of the Fig 5 raster");
        assertEquals(51, LaminartStimuli.FIG4.input().cols());
        assertEquals(51, LaminartStimuli.FIG5.input().cols());
    }

    @Test
    void theAsymmetryIsTheLargestAbsoluteRowDifferenceOverTheLineCellsOnly() {
        double[] r5 = flat(.3), r6 = flat(.3);
        assertEquals(0, Rdr097Measures.asymmetry(r5, r6, Rdr097Measures.FIG4_LINE), 0);
        r6[4] = .3 - .5;                    // cell 5: outside the line
        r6[43] = .3 + .5;                   // cell 44: outside
        assertEquals(0, Rdr097Measures.asymmetry(r5, r6, Rdr097Measures.FIG4_LINE), 0);
        r6[5] = .3 + .03;                   // cell 6: first line cell
        assertEquals(.03, Rdr097Measures.asymmetry(r5, r6, Rdr097Measures.FIG4_LINE), 1e-15);
        r5[42] = .3 + .05;                  // cell 43: last line cell, row 5 above row 6 (the other sign)
        assertEquals(.05, Rdr097Measures.asymmetry(r5, r6, Rdr097Measures.FIG4_LINE), 1e-15);
    }

    @Test
    void onFig5OnlyTheDashCellsAreRead() {
        double[] r5 = flat(0), r6 = flat(0);
        for (int cell : new int[] {10, 11, 12, 13, 18, 42, 5}) r6[cell - 1] = .4;  // the gaps, the end and cell 5: not read
        assertEquals(0, Rdr097Measures.asymmetry(r5, r6, Rdr097Measures.FIG5_DASH), 0);
        for (int cell : new int[] {6, 9, 14, 17, 22, 25, 30, 33, 38, 41}) {
            double[] q = flat(0);
            q[cell - 1] = -.07;
            assertEquals(.07, Rdr097Measures.asymmetry(r5, q, Rdr097Measures.FIG5_DASH), 1e-15, "dash cell " + cell);
        }
    }

    @Test
    void theAsymmetryBarIsStrictlyBelow002AndNaNFails() {
        assertTrue(Rdr097Measures.asymmetryMet(Math.nextDown(.02)));
        assertFalse(Rdr097Measures.asymmetryMet(.02));
        double[] r5 = flat(0), r6 = flat(0);
        r6[10] = Double.NaN;
        double v = Rdr097Measures.asymmetry(r5, r6, Rdr097Measures.FIG4_LINE);
        assertTrue(Double.isNaN(v));
        assertFalse(Rdr097Measures.asymmetryMet(v));
    }

    // ---------------------------------------------------------------- G4(a), G5(a), G5(b), A

    @Test
    void theGBarsAreRdr097sNotZero() {
        assertEquals(.057, Rdr097Measures.G4A_BAR, 0);
        assertEquals(.072, Rdr097Measures.G5A_BAR, 0);
        assertEquals(.077, Rdr097Measures.G5B_BAR, 0);
        assertTrue(Rdr097Measures.g4aMet(.057));
        assertFalse(Rdr097Measures.g4aMet(Math.nextDown(.057)));
        assertTrue(Rdr097Measures.g5aMet(.072));
        assertFalse(Rdr097Measures.g5aMet(Math.nextDown(.072)));
        assertTrue(Rdr097Measures.g5bMet(.077));
        assertFalse(Rdr097Measures.g5bMet(Math.nextDown(.077)));
        assertFalse(Rdr097Measures.g4aMet(.001), "RDR-096's zero bar is not the bar");
        assertFalse(Rdr097Measures.g4aMet(Double.NaN));
        assertFalse(Rdr097Measures.g5aMet(Double.NaN));
        assertFalse(Rdr097Measures.g5bMet(Double.NaN));
    }

    static void set(double[] curve, int[] cells, double v) { for (int c : cells) curve[c - 1] = v; }

    /** A Fig 4 curve whose first third is {@code first} and last third {@code last}. */
    static double[] fig4(double first, double last) {
        var r = Rdr097Measures.regions("FIG4");
        double[] c = flat(0);
        set(c, r.firstThird(), first);
        set(c, r.lastThird(), last);
        return c;
    }

    @Test
    void g4aIsRdr096sValueOnTheFirstAndLastThird() {
        var r = Rdr097Measures.regions("FIG4");
        assertEquals(13, r.firstThird().length);
        assertEquals(13, r.lastThird().length);
        assertEquals(.1 - .04, Rdr097Measures.g4a(fig4(.1, .04)), 1e-12);
        assertEquals(Rdr096PassRule.g4a(fig4(.1, .04), r).margin(), Rdr097Measures.g4a(fig4(.1, .04)), 0);
        assertTrue(Rdr097Measures.g4aMet(Rdr097Measures.g4a(fig4(.0571, 0))));
        assertFalse(Rdr097Measures.g4aMet(Rdr097Measures.g4a(fig4(.0569, 0))));
        assertFalse(Rdr097Measures.g4aMet(Rdr097Measures.g4a(fig4(.04, .1))), "a negative gradient");
    }

    /** A Fig 5 curve: gaps, past-end cells, first segment and the other segments. */
    static double[] fig5(double gaps, double pastEnd, double seg1, double others) {
        var r = Rdr097Measures.regions("FIG5");
        double[] c = flat(0);
        set(c, r.gaps(), gaps);
        set(c, r.pastEnd(), pastEnd);
        for (int i = 0; i < r.segments().size(); i++) set(c, r.segments().get(i), i == 0 ? seg1 : others);
        return c;
    }

    @Test
    void g5aIsTheGapMeanMinusThePastEndMeanAndG5bTheFirstSegmentMinusTheOthers() {
        double[] c = fig5(.15, .05, .30, .20);
        assertEquals(.10, Rdr097Measures.g5a(c), 1e-12);
        assertEquals(.10, Rdr097Measures.g5b(c), 1e-12);
        assertTrue(Rdr097Measures.g5aMet(Rdr097Measures.g5a(c)));
        assertTrue(Rdr097Measures.g5bMet(Rdr097Measures.g5b(c)));
        double[] low = fig5(.12, .05, .26, .20);   // G5(a) 0.07 (just under .072), G5(b) 0.06 (under .077)
        assertFalse(Rdr097Measures.g5aMet(Rdr097Measures.g5a(low)));
        assertFalse(Rdr097Measures.g5bMet(Rdr097Measures.g5b(low)));
        var r = Rdr097Measures.regions("FIG5");
        assertEquals(Rdr096PassRule.g5a(c, r).margin(), Rdr097Measures.g5a(c), 0);
        assertEquals(Rdr096PassRule.g5b(c, r).margin(), Rdr097Measures.g5b(c), 0);
    }

    @Test
    void theAttentionGainIsG4aOnMinusG4aOffAndHasNoBar() {
        assertEquals(.06 - .01, Rdr097Measures.attentionGain(fig4(.1, .04), fig4(.06, .05)), 1e-12);
        assertEquals(-.02, Rdr097Measures.attentionGain(fig4(.03, .0), fig4(.05, .0)), 1e-12, "negative gain is reported as it is");
    }

    // ---------------------------------------------------------------- the guard

    static double[] fig1(double at17, double at18) {
        double[] c = new double[34];
        c[16] = at17;
        c[17] = at18;
        return c;
    }

    @Test
    void theGuardIsMetWhenTheMarginIsAboveZero() {
        // G1: with flankers above without at cells 17 and 18
        assertEquals(.1, Rdr097Measures.g1(fig1(.3, .4), fig1(.2, .3)), 1e-12);
        assertEquals(-.05, Rdr097Measures.g1(fig1(.3, .25), fig1(.2, .3)), 1e-12, "the smaller of the two");
        // G2: with flankers below without
        assertEquals(.1, Rdr097Measures.g2(fig1(.1, .2), fig1(.2, .3)), 1e-12);
        // G3: iso below cross below alone
        assertEquals(.1, Rdr097Measures.g3(.4, .1, .2), 1e-12);
        assertEquals(-.1, Rdr097Measures.g3(.4, .3, .2), 1e-12);
        assertTrue(Rdr097Measures.guardMet(1e-300));
        assertFalse(Rdr097Measures.guardMet(0));
        assertFalse(Rdr097Measures.guardMet(-1e-9));
        assertFalse(Rdr097Measures.guardMet(Double.NaN));
    }

    // ---------------------------------------------------------------- the modulation check

    @Test
    void theModulationCheckNeedsAConvergedRunAndZAtOrBelow02InBothAreas() {
        assertTrue(Rdr097Measures.modulationMet(true, .2, .2), "at 0.2 is met");
        assertTrue(Rdr097Measures.modulationMet(true, -3, 0));
        assertFalse(Rdr097Measures.modulationMet(true, Math.nextUp(.2), 0), "V1 above");
        assertFalse(Rdr097Measures.modulationMet(true, 0, Math.nextUp(.2)), "V2 above");
        assertFalse(Rdr097Measures.modulationMet(false, 0, 0), "a run that does not converge fails the check");
        assertFalse(Rdr097Measures.modulationMet(true, Double.NaN, 0));
        assertFalse(Rdr097Measures.modulationMet(true, 0, Double.NaN));
    }

    @Test
    void zMaxIsTheLargestZOverEveryCellAndPlane() {
        assertEquals(.4, Rdr097Measures.zMax(new double[] {-1, .4, .1, 0}), 0);
        assertTrue(Double.isNaN(Rdr097Measures.zMax(new double[] {.1, Double.NaN, .3})));
    }

    // ---------------------------------------------------------------- the tiers

    @Test
    void theRestTierIsMetFromRest() {
        assertEquals(Tri.YES, Rdr097Measures.restTier(Tri.YES));
        assertEquals(Tri.NO, Rdr097Measures.restTier(Tri.NO));
        assertEquals(Tri.UNKNOWN, Rdr097Measures.restTier(Tri.UNKNOWN));
    }

    static Map<Integer, Tri> starts(Tri... t) {
        var m = new LinkedHashMap<Integer, Tri>();
        for (int i = 0; i < t.length; i++) m.put(i + 1, t[i]);
        return m;
    }

    @Test
    void theRobustTierNeedsRestAndTwoOfThreeCountingStarts() {
        Tri Y = Tri.YES, N = Tri.NO;
        assertEquals(Y, Rdr097Measures.robustTier(Y, starts(Y, Y, Y)));
        assertEquals(Y, Rdr097Measures.robustTier(Y, starts(Y, Y, N)));
        assertEquals(Y, Rdr097Measures.robustTier(Y, starts(N, Y, Y)));
        assertEquals(N, Rdr097Measures.robustTier(Y, starts(Y, N, N)));
        assertEquals(N, Rdr097Measures.robustTier(Y, starts(N, N, N)));
        assertEquals(N, Rdr097Measures.robustTier(N, starts(Y, Y, Y)), "not met from rest: not robust");
    }

    @Test
    void withFewerThanTwoCountingStartsEveryOneMustBeMet() {
        Tri Y = Tri.YES, N = Tri.NO;
        // one counting start (Fig 5 measures: start 1; G1: start 2)
        assertEquals(Y, Rdr097Measures.robustTier(Y, starts(Y)));
        assertEquals(N, Rdr097Measures.robustTier(Y, starts(N)), "the printed model's Fig 5 start 1 did not converge: no Fig 5 measure is robust");
        assertEquals(N, Rdr097Measures.robustTier(N, starts(Y)));
        // two counting starts (G3: starts 1 and 2): both
        assertEquals(Y, Rdr097Measures.robustTier(Y, starts(Y, Y)));
        assertEquals(N, Rdr097Measures.robustTier(Y, starts(Y, N)));
    }

    @Test
    void anUndecidedStartLeavesTheVerdictUnknownOnlyWhenItCouldStillChangeIt() {
        Tri Y = Tri.YES, N = Tri.NO, U = Tri.UNKNOWN;
        assertEquals(U, Rdr097Measures.robustTier(Y, starts(Y, U, N)), "one more yes would make it");
        assertEquals(Y, Rdr097Measures.robustTier(Y, starts(Y, Y, U)), "already two");
        assertEquals(N, Rdr097Measures.robustTier(Y, starts(N, N, U)), "two cannot be reached");
        assertEquals(U, Rdr097Measures.robustTier(U, starts(Y)), "rest not known");
        assertEquals(N, Rdr097Measures.robustTier(N, starts(U)), "rest failed: decided");
        assertEquals(Y, Tri.YES.and(Tri.YES));
        assertEquals(N, Tri.UNKNOWN.and(Tri.NO));
    }

    // ---------------------------------------------------------------- the criteria

    @Test
    void thereAre14CriteriaS1ToR2OnEachFigureAndG4aG5aG5bAndTheGuard() {
        assertEquals(14, Rdr097Measures.CRITERIA.size());
        for (Measure m : new Measure[] {Measure.S1, Measure.S2, Measure.R1, Measure.R2}) {
            assertEquals("FIG4", Rdr097Measures.criterion(m, "FIG4").group());
            assertEquals("FIG5", Rdr097Measures.criterion(m, "FIG5").group());
        }
        assertEquals("S1@FIG5", Rdr097Measures.criterion(Measure.S1, "FIG5").id());
        assertEquals("G1", Rdr097Measures.criterion(Measure.G1, "G1").id());
        assertTrue(Rdr097Measures.criterion(Measure.G3, "G3").guard());
        assertFalse(Rdr097Measures.criterion(Measure.G4A, "FIG4").guard());
        assertThrows(IllegalArgumentException.class, () -> Rdr097Measures.criterion(Measure.G4A, "FIG5"));
        assertEquals(java.util.List.of("FIG1_LOW_FLANKERS", "FIG1_LOW_ALONE"), Rdr097Measures.criterion(Measure.G1, "G1").stims());
        assertEquals(java.util.List.of("FIG1_HIGH_FLANKERS", "FIG1_HIGH_ALONE"), Rdr097Measures.criterion(Measure.G2, "G2").stims());
        assertEquals(java.util.List.of("FIG3A", "FIG3B", "FIG3C"), Rdr097Measures.criterion(Measure.G3, "G3").stims());
    }

    static Cells cells(double[] v1, double[] v2, double[] a5, double[] a6, double[] b5, double[] b6) {
        return new Cells(v1, v2, a5, a6, b5, b6);
    }

    @Test
    void evaluateReadsV1ForS1AndV2ForS2AndEachAreasRowsForR1AndR2() {
        double[] v1 = flat(0), v2 = flat(0), row = flat(0), skew = flat(0);
        v1[48] = .1;                // S1: mean over 47-51 = .02 (not met)
        v2[48] = .05;               // S2: .01 (met)
        skew[7] = .03;              // R1 reads V1's rows: 5 vs skew
        var c = cells(v1, v2, row, skew, row, row);
        Map<String, Cells> by = Map.of("FIG4", c);
        var s1 = Rdr097Measures.evaluate(Rdr097Measures.criterion(Measure.S1, "FIG4"), by::get);
        assertEquals(.02, s1.value(), 1e-15);
        assertFalse(s1.met());
        var s2 = Rdr097Measures.evaluate(Rdr097Measures.criterion(Measure.S2, "FIG4"), by::get);
        assertEquals(.01, s2.value(), 1e-15);
        assertTrue(s2.met());
        var r1 = Rdr097Measures.evaluate(Rdr097Measures.criterion(Measure.R1, "FIG4"), by::get);
        assertEquals(.03, r1.value(), 1e-15);
        assertFalse(r1.met());
        var r2 = Rdr097Measures.evaluate(Rdr097Measures.criterion(Measure.R2, "FIG4"), by::get);
        assertEquals(0, r2.value(), 0);
        assertTrue(r2.met());
    }

    @Test
    void evaluateOnFig5ReadsTheDashCellsAndTheGuardReadsItsStimuli() {
        double[] row = flat(0), skew = flat(0);
        skew[9] = .5;   // cell 10: a gap, not a dash cell
        var c5 = cells(flat(0), flat(0), row, skew, row, skew);
        var r1 = Rdr097Measures.evaluate(Rdr097Measures.criterion(Measure.R1, "FIG5"), s -> c5);
        assertEquals(0, r1.value(), 0);
        assertTrue(r1.met());
        var on = Rdr097Measures.evaluate(Rdr097Measures.criterion(Measure.G5B, "FIG5"), s -> cells(fig5(.15, .05, .30, .20), null, null, null, null, null));
        assertEquals(.10, on.value(), 1e-12);
        assertTrue(on.met());
        Map<String, Cells> g3 = Map.of("FIG3A", cells(new double[] {.4}, null, null, null, null, null),
                                      "FIG3B", cells(new double[] {.1}, null, null, null, null, null),
                                      "FIG3C", cells(new double[] {.2}, null, null, null, null, null));
        var e = Rdr097Measures.evaluate(Rdr097Measures.criterion(Measure.G3, "G3"), g3::get);
        assertEquals(.1, e.value(), 1e-12);
        assertTrue(e.met());
    }

    // ---------------------------------------------------------------- RDR-097 Phase 0 step 6's diagnostic cells

    @Test
    void theReadoutAtACellIsTheOneBasedEntryAndTheTailCellsAre44To46() {
        double[] r = new double[Rdr097Measures.CELLS];
        for (int i = 0; i < r.length; i++) r[i] = i + 1; // value = cell number
        assertEquals(1, Rdr097Measures.at(r, 1), 0);
        assertEquals(51, Rdr097Measures.at(r, 51), 0);
        assertArrayEquals(new int[] {44, 45, 46}, Rdr097Measures.TAIL_CELLS);
        assertArrayEquals(new double[] {44, 45, 46}, Arrays.stream(Rdr097Measures.TAIL_CELLS).mapToDouble(c -> Rdr097Measures.at(r, c)).toArray(), 0);
        assertThrows(IllegalArgumentException.class, () -> Rdr097Measures.at(r, 0));
        assertThrows(IllegalArgumentException.class, () -> Rdr097Measures.at(r, 52));
    }

    @Test
    void theLineEndLevelIsTheMeanOverCells38To43AndNothingElse() {
        double[] r = flat(9);
        for (int cell = 38; cell <= 43; cell++) r[cell - 1] = cell - 37; // 1 2 3 4 5 6: mean 3.5
        assertEquals(3.5, Rdr097Measures.lineEnd(r), 1e-15);
        r[36] = 100;  // cell 37
        r[43] = 100;  // cell 44
        assertEquals(3.5, Rdr097Measures.lineEnd(r), 1e-15, "cells 37 and 44 are outside the window");
        r[37] = Double.NaN;
        assertTrue(Double.isNaN(Rdr097Measures.lineEnd(r)), "NaN in the window is NaN, not a smaller mean");
    }
}
