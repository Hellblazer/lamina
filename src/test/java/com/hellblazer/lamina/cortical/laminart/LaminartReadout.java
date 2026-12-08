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
    static final int FIG45_CELLS = 51;

    /**
     * The empty columns beyond each edge of a Fig 4 or Fig 5 lattice, from its width (RDR-097 pads Fig 4 by 12; 0 is the
     * grid as it was). Cells 1 to 51 sit at columns pad to pad + 50, so a padded lattice's readout is the same 51 cells.
     */
    static int fig45Pad(int cols) {
        int extra = cols - FIG45_CELLS;
        if (extra < 0 || extra % 2 != 0) throw new IllegalArgumentException("not a Fig 4 or 5 lattice width: " + cols);
        return extra / 2;
    }

    /** The column of readout cell {@code cell} (1-indexed, 1 to 51) on a lattice padded by {@code pad} columns per side. */
    static int fig45Col(int cell, int pad) { return cell - 1 + pad; }

    /** RDR-097 Phase 0 step 4: the perturbation of V2's horizontal-plane z, 1e-6, on row 5, readout cells 6 to 43. */
    static final int PERTURB_ROW = 5, PERTURB_CELL0 = 6, PERTURB_CELL1 = 43, PERTURB_PLANE = 1;
    static final double PERTURB_DELTA = 1e-6;

    /**
     * RDR-097 Phase 0 step 4's hook: at t = 0 adds {@link #PERTURB_DELTA} to V2's horizontal-plane z on grid row
     * {@link #PERTURB_ROW}, cells {@link #PERTURB_CELL0} to {@link #PERTURB_CELL1}, on a lattice padded by {@code pad}
     * columns per side (0 for the Fig 4 grid as it is). Call it on the copy a {@code LaminartRun.runAtT} supplier builds,
     * before it returns it.
     */
    static void perturbV2Row5(LaminartEquations eq, int pad) {
        eq.addToV2Z(PERTURB_PLANE, PERTURB_ROW, fig45Col(PERTURB_CELL0, pad), fig45Col(PERTURB_CELL1, pad), PERTURB_DELTA);
    }

    /** RDR-098's N: readout cells 44 to 46, 1-indexed, just past the right end of the Fig 4 line (cells 6 to 43). */
    static final int N_CELL0 = 44, N_CELL1 = 46, N_CELLS = N_CELL1 - N_CELL0 + 1;
    static final int N_HORIZONTAL_PLANE = 1, N_VERTICAL_PLANE = 0; // the plane indices read() uses: 1 for the horizontal line

    /** N: the signed row-mean z at cells 44 to 46; {@code horizontal[i]} and {@code vertical[i]} are cell {@code 44 + i}. */
    record N(double[] horizontal, double[] vertical) {}

    /**
     * RDR-098's N, a diagnostic readout: V1 layer 2/3 z at cells 44, 45 and 46, each the mean of grid rows 5 and 6, on
     * the horizontal plane (plane 1) and the vertical plane (plane 0). Unlike {@link #read} it is NOT rectified: negative z
     * stays negative, so it can be set beside the paper's negative values in Fig 4c. Valid on a Fig 4 or Fig 5 lattice at
     * any pad ({@link #fig45Pad} throws for another width); cells are numbered as {@link #read} numbers them.
     */
    static N signedN(int rows, int cols, ZAt z) {
        int pad = fig45Pad(cols);
        if (rows <= FIG45_ROW + 1) throw new IllegalArgumentException("not a Fig 4 or 5 lattice height: " + rows);
        double[] h = new double[N_CELLS], v = new double[N_CELLS];
        for (int i = 0; i < N_CELLS; i++) {
            int c = fig45Col(N_CELL0 + i, pad);
            h[i] = (z.at(FIG45_ROW, c, N_HORIZONTAL_PLANE) + z.at(FIG45_ROW + 1, c, N_HORIZONTAL_PLANE)) / 2;
            v[i] = (z.at(FIG45_ROW, c, N_VERTICAL_PLANE) + z.at(FIG45_ROW + 1, c, N_VERTICAL_PLANE)) / 2;
        }
        return new N(h, v);
    }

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
                int pad = fig45Pad(cols);
                double[] v = new double[FIG45_CELLS];
                for (int cell = 1; cell <= FIG45_CELLS; cell++) {
                    int c = fig45Col(cell, pad);
                    v[cell - 1] = (plus(z.at(FIG45_ROW, c, 1)) + plus(z.at(FIG45_ROW + 1, c, 1))) / 2;
                }
                yield v;
            }
        };
    }
}
