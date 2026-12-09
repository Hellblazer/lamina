// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.Rdr098Spread.Peak;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link Rdr098Spread#peak} on hand-built z arrays (layout {@code z[k*n + r*cols + c]}): the largest value over every row and
 * both planes at cells 47 to 51, where it is, and that nothing outside those cells counts.
 */
class Rdr098SpreadTest {

    static final int ROWS = 12, COLS = 51;

    static double[] zeros(int rows, int cols) { return new double[LaminartEquations.K * rows * cols]; }

    static void set(double[] z, int rows, int cols, int plane, int row, int cell, double v) {
        z[plane * rows * cols + row * cols + LaminartReadout.fig45Col(cell, LaminartReadout.fig45Pad(cols))] = v;
    }

    @Test
    void theBarIsLaminartsOutputThreshold() {
        assertEquals(LaminartEquations.THETA_F, Rdr098Spread.BAR, 0);
        assertEquals(.2, Rdr098Spread.BAR, 0);
        assertEquals(47, Rdr098Spread.FIRST);
        assertEquals(51, Rdr098Spread.LAST);
    }

    @Test
    void anAllZeroStateHasPeakZeroAndMeetsTheBar() {
        var p = Rdr098Spread.peak(zeros(ROWS, COLS), ROWS, COLS);
        assertEquals(0, p.z(), 0);
        assertTrue(p.met());
    }

    @Test
    void thePeakIsFoundInTheVerticalPlaneAndInAnyRowAndItsPositionIsReported() {
        var z = zeros(ROWS, COLS);
        set(z, ROWS, COLS, LaminartReadout.N_HORIZONTAL_PLANE, LaminartReadout.FIG45_ROW, 49, .15); // the readout's own cells
        var p0 = Rdr098Spread.peak(z, ROWS, COLS);
        assertEquals(new Peak(.15, LaminartReadout.FIG45_ROW, LaminartReadout.N_HORIZONTAL_PLANE, 49), p0);
        set(z, ROWS, COLS, LaminartReadout.N_VERTICAL_PLANE, 8, 51, .21);
        var p1 = Rdr098Spread.peak(z, ROWS, COLS);
        assertEquals(new Peak(.21, 8, LaminartReadout.N_VERTICAL_PLANE, 51), p1);
        assertEquals("vertical", p1.planeName());
        assertFalse(p1.met());
        set(z, ROWS, COLS, LaminartReadout.N_HORIZONTAL_PLANE, 0, 47, .3);
        var p2 = Rdr098Spread.peak(z, ROWS, COLS);
        assertEquals(new Peak(.3, 0, LaminartReadout.N_HORIZONTAL_PLANE, 47), p2);
        assertEquals("horizontal", p2.planeName());
    }

    @Test
    void aValueExactlyAtTheBarMeetsAndTheNextDoubleAboveDoesNot() {
        var z = zeros(ROWS, COLS);
        set(z, ROWS, COLS, 0, 3, 50, LaminartEquations.THETA_F);
        assertTrue(Rdr098Spread.peak(z, ROWS, COLS).met());
        set(z, ROWS, COLS, 0, 3, 50, Math.nextUp(LaminartEquations.THETA_F));
        assertFalse(Rdr098Spread.peak(z, ROWS, COLS).met());
    }

    @Test
    void cellsOutsideFortySevenToFiftyOneAreNotRead() {
        int pad = 12, cols = COLS + 2 * pad;
        var z = zeros(ROWS, cols);
        for (int cell : new int[] {1, 6, 43, 44, 45, 46}) set(z, ROWS, cols, 1, 5, cell, 5);
        for (int plane = 0; plane < LaminartEquations.K; plane++) {
            for (int r = 0; r < ROWS; r++) {
                z[plane * ROWS * cols + r * cols + 0] = 7;            // the left padding
                z[plane * ROWS * cols + r * cols + cols - 1] = 7;     // the right padding
                z[plane * ROWS * cols + r * cols + pad + 51] = 7;     // the column just past cell 51
            }
        }
        assertEquals(0, Rdr098Spread.peak(z, ROWS, cols).z(), 0);
        set(z, ROWS, cols, 1, 5, 47, .01);
        assertEquals(new Peak(.01, 5, 1, 47), Rdr098Spread.peak(z, ROWS, cols), "a padded lattice's cells keep their numbers");
    }

    @Test
    void aNegativeOnlyStateHasANegativePeakAndMeets() {
        var z = zeros(ROWS, COLS);
        java.util.Arrays.fill(z, -.4);
        var p = Rdr098Spread.peak(z, ROWS, COLS);
        assertEquals(-.4, p.z(), 0);
        assertTrue(p.met());
    }

    @Test
    void aNaNInTheCellsIsNotMetAndASizeThatIsNotTheLatticeIsRefused() {
        var z = zeros(ROWS, COLS);
        set(z, ROWS, COLS, 1, 4, 48, Double.NaN);
        var p = Rdr098Spread.peak(z, ROWS, COLS);
        assertTrue(Double.isNaN(p.z()));
        assertFalse(p.met());
        assertEquals(4, p.row());
        assertEquals(48, p.cell());
        assertThrows(IllegalArgumentException.class, () -> Rdr098Spread.peak(new double[10], ROWS, COLS));
        assertThrows(IllegalArgumentException.class, () -> Rdr098Spread.peak(zeros(ROWS, 40), ROWS, 40), "not a Fig 4 or 5 width");
    }

    @Test
    void aTailHoldsEachAreasPeak() {
        var v1 = zeros(ROWS, COLS);
        var v2 = zeros(ROWS, COLS);
        set(v1, ROWS, COLS, 1, 5, 47, .05);
        set(v2, ROWS, COLS, 0, 9, 50, .4);
        var t = Rdr098Spread.of(v1, v2, ROWS, COLS);
        assertEquals(new Peak(.05, 5, 1, 47), t.v1());
        assertEquals(new Peak(.4, 9, 0, 50), t.v2());
    }
}
