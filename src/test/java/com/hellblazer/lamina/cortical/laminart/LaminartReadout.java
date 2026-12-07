// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

/**
 * The figure-gate readout decided in T2 dyad_rdr/095-gate-readout before any gate was read: [z]+, V1 layer 2/3 z
 * rectified at 0, in the orientation plane of the stimulus bars, over the bar cross-section. Fig 1 (16 x 34, vertical
 * bars, plane 0): curve cell x = 1..34 along the rows, the mean over the bar's columns 7 and 8. Fig 3 (39 x 39,
 * horizontal target, plane 1): one value, the mean over rows 19-20, cols 16-22. Figs 4 and 5 (51 x 12, horizontal
 * line, plane 1): curve cell x = 1..51 along the columns, the mean over rows 5 and 6. Coordinates are 0-indexed; the
 * gate files' curve cells are 1-indexed, so value i of a curve is cell i + 1.
 */
final class LaminartReadout {

    private LaminartReadout() {}

    /** z at (row, col, orientation plane), 0-indexed. */
    interface ZAt {
        double at(int r, int c, int k);
    }

    static final int FIG1_BAR_COL = 7; // 095-phase0 Step 1: raster cols 3-4 plus the 4-cell pad
    static final int FIG1_RASTER_COLS = 8, FIG1_RASTER_BAR_COL = 3, FIG1_DEFAULT_PAD = 4;

    /**
     * The Fig 1 pad of a lattice, from its width: the raster is 8 wide and the pad is added at both ends. RDR-096's A6
     * runs the Fig 1 stimuli at another pad; the bar columns and the curve follow the pad.
     */
    static int fig1Pad(int cols) {
        int extra = cols - FIG1_RASTER_COLS;
        if (extra < 0 || extra % 2 != 0) throw new IllegalArgumentException("not a Fig 1 lattice width: " + cols);
        return extra / 2;
    }

    /**
     * The index into a Fig 1 curve read at {@code pad} of the gate curve's cell {@code cell} (1-indexed, as the gate
     * files and the digitized curves count at the default pad of 4): the same raster row, so cell - 1 + (pad - 4).
     */
    static int fig1Index(int cell, int pad) { return cell - 1 + (pad - FIG1_DEFAULT_PAD); }
    static final int FIG3_ROW0 = 19, FIG3_ROW1 = 20, FIG3_COL0 = 16, FIG3_COL1 = 22; // 095-phase0 Step 1: target 7 x 2
    static final int FIG45_ROW = 5; // 095-phase0 Step 1: the line at rows 5-6

    static double plus(double z) { return Math.max(z, 0); }

    static double[] read(LaminartStimuli st, int rows, int cols, ZAt z) {
        return switch (st) {
            case FIG1_LOW_FLANKERS, FIG1_LOW_ALONE, FIG1_HIGH_FLANKERS, FIG1_HIGH_ALONE -> {
                int barCol = FIG1_RASTER_BAR_COL + fig1Pad(cols); // 7 at the default pad
                double[] v = new double[rows];
                for (int r = 0; r < rows; r++) {
                    v[r] = (plus(z.at(r, barCol, 0)) + plus(z.at(r, barCol + 1, 0))) / 2;
                }
                yield v;
            }
            case FIG3A, FIG3B, FIG3C -> {
                double sum = 0;
                int count = 0;
                for (int r = FIG3_ROW0; r <= FIG3_ROW1; r++) {
                    for (int c = FIG3_COL0; c <= FIG3_COL1; c++) {
                        sum += plus(z.at(r, c, 1));
                        count++;
                    }
                }
                yield new double[] {sum / count};
            }
            case FIG4, FIG5 -> {
                double[] v = new double[cols];
                for (int c = 0; c < cols; c++) {
                    v[c] = (plus(z.at(FIG45_ROW, c, 1)) + plus(z.at(FIG45_ROW + 1, c, 1))) / 2;
                }
                yield v;
            }
        };
    }
}
