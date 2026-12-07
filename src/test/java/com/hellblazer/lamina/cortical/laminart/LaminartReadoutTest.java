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

    @Test
    void theReadoutRectifiesAndAverages() {
        var in = LaminartStimuli.FIG3A.input();
        double[] v = LaminartReadout.read(LaminartStimuli.FIG3A, in.rows(), in.cols(),
                                          (r, c, k) -> k == 1 ? (c % 2 == 0 ? .5 : -.3) : 9);
        assertEquals(1, v.length);
        assertEquals(.5 * 4 / 7, v[0], 1e-12, "cols 16-22: four even at 0.5, three odd rectified to 0");
    }
}
