// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The readout cells of dyad_rdr/095-gate-readout sit on the stimulus bars: each cross-section's cells carry input,
 * and the cells beside them across the bar do not.
 */
class LaminartReadoutTest {

    static double at(LaminartStimuli.Input in, int r, int c) { return in.image()[r * in.cols() + c]; }

    @Test
    void fig1ReadsTheBarColumnsAlongTheBarAxis() {
        var in = LaminartStimuli.FIG1_LOW_FLANKERS.input();
        assertEquals(34, in.rows());
        assertEquals(16, in.cols());
        int c = LaminartReadout.FIG1_BAR_COL;
        int barRows = 0;
        for (int r = 0; r < in.rows(); r++) {
            assertEquals(at(in, r, c), at(in, r, c + 1), "row " + r + " across the 2-wide bar");
            assertEquals(0, at(in, r, c - 1), "row " + r + " left of the bar");
            assertEquals(0, at(in, r, c + 2), "row " + r + " right of the bar");
            if (at(in, r, c) > 0) barRows++;
        }
        assertEquals(12, barRows, "three 4-cell bars");
        var alone = LaminartStimuli.FIG1_LOW_ALONE.input();
        for (int r = 0; r < alone.rows(); r++) {
            boolean target = r >= 15 && r <= 18; // curve cells 16-19, 1-indexed
            assertEquals(target, at(alone, r, c) > 0, "row " + r);
        }
    }

    @Test
    void fig3ReadsTheTargetBar() {
        for (var st : new LaminartStimuli[] {LaminartStimuli.FIG3A, LaminartStimuli.FIG3B, LaminartStimuli.FIG3C}) {
            var in = st.input();
            for (int r = LaminartReadout.FIG3_ROW0; r <= LaminartReadout.FIG3_ROW1; r++) {
                for (int c = LaminartReadout.FIG3_COL0; c <= LaminartReadout.FIG3_COL1; c++) {
                    assertTrue(at(in, r, c) > 0, st + " target cell " + r + "," + c);
                }
                assertEquals(0, at(in, r, LaminartReadout.FIG3_COL0 - 1), st + " left end");
                assertEquals(0, at(in, r, LaminartReadout.FIG3_COL1 + 1), st + " right end");
            }
            for (int c = LaminartReadout.FIG3_COL0; c <= LaminartReadout.FIG3_COL1; c++) {
                assertEquals(0, at(in, LaminartReadout.FIG3_ROW0 - 1, c), st + " above");
                assertEquals(0, at(in, LaminartReadout.FIG3_ROW1 + 1, c), st + " below");
            }
        }
    }

    @Test
    void figs4And5ReadTheLineRows() {
        for (var st : new LaminartStimuli[] {LaminartStimuli.FIG4, LaminartStimuli.FIG5}) {
            var in = st.input();
            assertEquals(12, in.rows());
            assertEquals(51, in.cols());
            int r = LaminartReadout.FIG45_ROW, on = 0;
            for (int c = 0; c < in.cols(); c++) {
                assertEquals(at(in, r, c), at(in, r + 1, c), st + " col " + c + " across the 2-wide line");
                assertEquals(0, at(in, r - 1, c), st + " above");
                assertEquals(0, at(in, r + 2, c), st + " below");
                if (at(in, r, c) > 0) on++;
            }
            assertEquals(st == LaminartStimuli.FIG4 ? 38 : 20, on, st + " cells on the line");
        }
    }

    /** Encodes the cell and the plane: z = k * 1000 + r * 10 + c, negated where (r + c + k) % 3 == 0. */
    static double code(int r, int c, int k) {
        double z = k * 1000 + r * 10 + c;
        return (r + c + k) % 3 == 0 ? -z : z;
    }

    static double plus(double z) { return Math.max(z, 0); }

    @Test
    void fig1ReadoutIsPerRowMeanOfTheTwoBarColumnsInPlane0() {
        for (var st : new LaminartStimuli[] {LaminartStimuli.FIG1_LOW_FLANKERS, LaminartStimuli.FIG1_LOW_ALONE,
                                             LaminartStimuli.FIG1_HIGH_FLANKERS, LaminartStimuli.FIG1_HIGH_ALONE}) {
            var in = st.input();
            double[] v = LaminartReadout.read(st, in.rows(), in.cols(), LaminartReadoutTest::code);
            assertEquals(34, v.length, st.toString());
            int negated = 0;
            for (int r = 0; r < 34; r++) {
                int c = LaminartReadout.FIG1_BAR_COL;
                assertEquals((plus(code(r, c, 0)) + plus(code(r, c + 1, 0))) / 2, v[r], 1e-12, st + " row " + r);
                if (code(r, c, 0) < 0) negated++;
                if (code(r, c + 1, 0) < 0) negated++;
            }
            assertTrue(negated > 10, "rectification exercised on both columns: " + negated);
            // by hand: z(1,7,0) = 17, z(1,8,0) = -18 (rectified to 0); z(2,7,0) = -27 (to 0), z(2,8,0) = 28
            assertEquals(8.5, v[1], 1e-12);
            assertEquals(14, v[2], 1e-12);
        }
    }

    @Test
    void fig3ReadoutIsTheMeanOverFourteenTargetCellsInPlane1() {
        for (var st : new LaminartStimuli[] {LaminartStimuli.FIG3A, LaminartStimuli.FIG3B, LaminartStimuli.FIG3C}) {
            var in = st.input();
            double[] v = LaminartReadout.read(st, in.rows(), in.cols(), LaminartReadoutTest::code);
            assertEquals(1, v.length, st.toString());
            double sum = 0;
            for (int r = 19; r <= 20; r++) for (int c = 16; c <= 22; c++) sum += plus(code(r, c, 1));
            assertEquals(sum / 14, v[0], 1e-12, st.toString());
        }
        // vary with the row alone: z depends on r only, so the mean names the rows read
        var in = LaminartStimuli.FIG3A.input();
        double[] v = LaminartReadout.read(LaminartStimuli.FIG3A, in.rows(), in.cols(), (r, c, k) -> k == 1 ? r : 99);
        assertEquals(19.5, v[0], 1e-12, "rows 19 and 20");
        // and with the column alone: cols 16-22
        v = LaminartReadout.read(LaminartStimuli.FIG3A, in.rows(), in.cols(), (r, c, k) -> k == 1 ? c : 99);
        assertEquals(19, v[0], 1e-12, "cols 16 to 22");
        // rectified: the negative half is dropped, not averaged in
        v = LaminartReadout.read(LaminartStimuli.FIG3A, in.rows(), in.cols(), (r, c, k) -> k == 1 ? (c % 2 == 0 ? .5 : -.3) : 9);
        assertEquals(.5 * 4 / 7, v[0], 1e-12, "cols 16-22: four even at 0.5, three odd rectified to 0");
    }

    @Test
    void figs4And5ReadoutIsPerColumnMeanOfTheTwoLineRowsInPlane1() {
        for (var st : new LaminartStimuli[] {LaminartStimuli.FIG4, LaminartStimuli.FIG5}) {
            var in = st.input();
            double[] v = LaminartReadout.read(st, in.rows(), in.cols(), LaminartReadoutTest::code);
            assertEquals(51, v.length, st.toString());
            int negated = 0;
            for (int c = 0; c < 51; c++) {
                int r = LaminartReadout.FIG45_ROW;
                assertEquals((plus(code(r, c, 1)) + plus(code(r + 1, c, 1))) / 2, v[c], 1e-12, st + " col " + c);
                if (code(r, c, 1) < 0) negated++;
                if (code(r + 1, c, 1) < 0) negated++;
            }
            assertTrue(negated > 20, "rectification exercised on both rows: " + negated);
            // by hand: z(5,0,1) = 1050 + 0 with (5+0+1)%3 == 0 -> -1050 (0); z(6,0,1) = 1060 -> 530
            assertEquals(530, v[0], 1e-12);
        }
    }

    // --- RDR-098 N: signed z at cells 44-46, both planes, mean of rows 5 and 6 ---

    @Test
    void nIsTheSignedRowMeanAtCells44To46InPlane1ForHorizontalAndPlane0ForVertical() {
        var n = LaminartReadout.signedN(12, 51, LaminartReadoutTest::code);
        assertEquals(3, n.horizontal().length);
        assertEquals(3, n.vertical().length);
        int negated = 0;
        for (int i = 0; i < 3; i++) {
            int c = 43 + i; // cells 44-46 on the unpadded lattice
            assertEquals((code(5, c, 1) + code(6, c, 1)) / 2, n.horizontal()[i], 1e-12, "horizontal cell " + (44 + i));
            assertEquals((code(5, c, 0) + code(6, c, 0)) / 2, n.vertical()[i], 1e-12, "vertical cell " + (44 + i));
            for (int r = 5; r <= 6; r++) for (int k = 0; k <= 1; k++) if (code(r, c, k) < 0) negated++;
        }
        assertTrue(negated >= 4, "negative inputs exercised on both planes and rows: " + negated);
        // by hand: z(5,43,1) = 1093 (+), z(6,43,1) = 1103 (+) -> 1098
        assertEquals(1098, n.horizontal()[0], 1e-12);
        // by hand: z(5,44,1) = 1094 (+), z(6,44,1) = 1104 with (6+44+1)%3 == 0 -> -1104; mean -5, kept negative
        assertEquals(-5, n.horizontal()[1], 1e-12);
        // by hand, plane 0: z(5,43,0) = 93 with (5+43)%3 == 0 -> -93; z(6,43,0) = 103 (+); mean 5
        assertEquals(5, n.vertical()[0], 1e-12);
        // by hand, plane 0: z(5,44,0) = 94 (+), z(6,44,0) = 104 (+) -> 99; z(5,45,0) = 95, z(6,45,0) = 105 with
        // (6+45)%3 == 0 -> -105; cell 46 vertical = (95 - 105) / 2 = -5
        assertEquals(99, n.vertical()[1], 1e-12);
        assertEquals(-5, n.vertical()[2], 1e-12);
        assertTrue(n.horizontal()[1] < 0 && n.vertical()[2] < 0, "negative values are not rectified");
    }

    @Test
    void nSelectsThePlanesByTheirOwnValues() {
        var n = LaminartReadout.signedN(12, 51, (r, c, k) -> k == 1 ? 7 : -3);
        for (int i = 0; i < 3; i++) {
            assertEquals(7, n.horizontal()[i], 1e-12);
            assertEquals(-3, n.vertical()[i], 1e-12);
        }
    }

    @Test
    void nAveragesExactlyRows5And6() {
        var n = LaminartReadout.signedN(12, 51, (r, c, k) -> r == 5 ? 2 : r == 6 ? -8 : 1000);
        for (int i = 0; i < 3; i++) {
            assertEquals(-3, n.horizontal()[i], 1e-12);
            assertEquals(-3, n.vertical()[i], 1e-12);
        }
    }

    @Test
    void nOnAPaddedLatticeReadsCells44To46AtShiftedColumns() {
        int pad = 12, cols = 51 + 2 * pad;
        var padded = LaminartReadout.signedN(12, cols, (r, c, k) -> code(r, c - pad, k));
        var plain = LaminartReadout.signedN(12, 51, LaminartReadoutTest::code);
        assertEquals(75, cols);
        for (int i = 0; i < 3; i++) {
            assertEquals(plain.horizontal()[i], padded.horizontal()[i], 1e-12);
            assertEquals(plain.vertical()[i], padded.vertical()[i], 1e-12);
        }
        // cell 44 sits at column 55 on the padded lattice
        var raw = LaminartReadout.signedN(12, cols, (r, c, k) -> c == 55 && r == 5 && k == 1 ? 10 : 0);
        assertEquals(5, raw.horizontal()[0], 1e-12);
        assertEquals(0, raw.horizontal()[1], 1e-12);
        assertEquals(0, raw.horizontal()[2], 1e-12);
    }

    @Test
    void nOnTheRealFig4AndFig5LatticesAndNotOnOthers() {
        for (var st : new LaminartStimuli[] {LaminartStimuli.FIG4, LaminartStimuli.FIG5}) {
            var in = st.input();
            var n = LaminartReadout.signedN(in.rows(), in.cols(), LaminartReadoutTest::code);
            assertEquals(3, n.horizontal().length, st.toString());
        }
        var fig1 = LaminartStimuli.FIG1_LOW_FLANKERS.input();
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> LaminartReadout.signedN(fig1.rows(), fig1.cols(), LaminartReadoutTest::code));
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> LaminartReadout.signedN(12, 50, LaminartReadoutTest::code));
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> LaminartReadout.signedN(12, 52, LaminartReadoutTest::code));
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> LaminartReadout.signedN(6, 51, LaminartReadoutTest::code));
    }

    @Test
    void readIsUnchangedByNOnTheSameField() {
        var in = LaminartStimuli.FIG4.input();
        double[] v = LaminartReadout.read(LaminartStimuli.FIG4, in.rows(), in.cols(), LaminartReadoutTest::code);
        // cell 45 = col 44: plane 1 rows 5, 6 are 1094 and -1104 -> rectified mean 547, while N keeps -5
        assertEquals(547, v[44], 1e-12);
        assertEquals(-5, LaminartReadout.signedN(in.rows(), in.cols(), LaminartReadoutTest::code).horizontal()[1], 1e-12);
    }

    // --- Fig 1 at another pad (RDR-096 A6): the readout follows the pad ---

    /** z = a function of the raster coordinates, so a pad-p lattice and the pad-4 lattice hold the same field on the raster. */
    static LaminartReadout.ZAt rasterField(int pad, java.util.function.BiFunction<Integer, Integer, Double> f) {
        return (r, c, k) -> {
            int ri = r - pad, ci = c - pad;
            return ri >= 0 && ri < 26 && ci >= 0 && ci < 8 ? f.apply(ri, ci) + k : -5;
        };
    }

    @Test
    void theFig1ReadoutAtAnyPadIsTheDefaultPadsAtMatchingBarCells() {
        var st = LaminartStimuli.FIG1_LOW_FLANKERS;
        java.util.function.BiFunction<Integer, Integer, Double> f = (r, c) -> 1. + r * 10 + (c == 3 ? 100 : c == 4 ? 200 : 0);
        var in4 = st.input(4);
        double[] ref = LaminartReadout.read(st, in4.rows(), in4.cols(), rasterField(4, f));
        assertEquals(34, ref.length);
        for (int pad : new int[] {0, 1, 2, 3, 4, 5, 6, 9}) {
            var in = st.input(pad);
            double[] v = LaminartReadout.read(st, in.rows(), in.cols(), rasterField(pad, f));
            assertEquals(26 + 2 * pad, v.length, "pad " + pad);
            for (int row = 0; row < 26; row++) {
                // gate cell (1-indexed, default pad) of raster row `row` is row + 4 + 1
                int cell = row + 4 + 1;
                assertEquals(ref[cell - 1], v[LaminartReadout.fig1Index(cell, pad)], 0, "pad " + pad + " raster row " + row);
                assertEquals((f.apply(row, 3) + f.apply(row, 4)) / 2, v[row + pad], 1e-12, "the two bar columns, pad " + pad);
            }
            // the pad cells read the field's outside value, rectified
            if (pad > 0) assertEquals(0, v[0], 0, "pad cell");
        }
    }

    @Test
    void theFig1BarColumnIsThePadPlusThreeAndTheDefaultIsTheConstant() {
        assertEquals(LaminartReadout.FIG1_BAR_COL, LaminartReadout.FIG1_RASTER_BAR_COL + LaminartReadout.fig1Pad(16));
        for (int pad : new int[] {0, 2, 4, 7}) {
            var in = LaminartStimuli.FIG1_LOW_FLANKERS.input(pad);
            assertEquals(pad, LaminartReadout.fig1Pad(in.cols()));
            int c = LaminartReadout.FIG1_RASTER_BAR_COL + pad;
            int barRows = 0;
            for (int r = 0; r < in.rows(); r++) {
                assertEquals(at(in, r, c), at(in, r, c + 1), "pad " + pad + " row " + r);
                assertEquals(0, at(in, r, c - 1), "pad " + pad + " row " + r + " left of the bar");
                assertEquals(0, at(in, r, c + 2), "pad " + pad + " row " + r + " right of the bar");
                if (at(in, r, c) > 0) barRows++;
            }
            assertEquals(12, barRows, "pad " + pad);
        }
        assertEquals(3, LaminartReadout.fig1Index(4, 4), "the default pad is the gate curve's own index");
        assertEquals(1, LaminartReadout.fig1Index(4, 2));
        assertEquals(5, LaminartReadout.fig1Index(4, 6));
    }

    @Test
    void aNonFig1WidthAndANegativePadAreRefused() {
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> LaminartReadout.fig1Pad(7));
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> LaminartReadout.fig1Pad(9));
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> LaminartStimuli.FIG1_LOW_FLANKERS.input(-1));
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> LaminartStimuli.FIG1_LOW_FLANKERS.build(LaminartData.Bin.CENTRE, false, LaminartEquations.Params.PRINTED, -2, 0));
    }
}
