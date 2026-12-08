// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;

/**
 * The gated stimuli of RDR-095 (Figs 1, 3, 4, 5), built from the Phase 0 rasters with the printed input strengths
 * (pp. 25-26) and the geometry recorded in T2 dyad_rdr/095-phase0 Step 1.
 */
public enum LaminartStimuli {
    FIG1_LOW_FLANKERS(.1, true), FIG1_LOW_ALONE(.1, false), FIG1_HIGH_FLANKERS(.6, true), FIG1_HIGH_ALONE(.6, false),
    FIG3A("fig3a", .2), FIG3B("fig3b", .2), FIG3C("fig3c", .2),
    FIG4("fig4b", .08, .02), FIG5("fig5b", .3, .02);

    static final int FIG1_PAD = 4; // class I: the Fig 1 raster is a crop with 4 cells cut at each end (095-phase0)
    static final double ATT_ROW = 5.5, ATT_COL = 5.5; // Fig 4a attention centre, on the line's left end
    /** RDR-097 Phase 0 step 2: the Fig 4 grid padded by this many empty columns beyond each edge (rows are not padded). */
    static final int FIG4_COL_PAD = 12;
    static final int FIG4_ROWS = 12, FIG4_COLS = 51;

    final String raster;
    final double strength, attPeak;
    final boolean flankers;
    final boolean fig1;

    LaminartStimuli(double strength, boolean flankers) {
        this.raster = "fig1a";
        this.strength = strength;
        this.attPeak = 0;
        this.flankers = flankers;
        this.fig1 = true;
    }

    LaminartStimuli(String raster, double strength) { this(raster, strength, 0); }

    LaminartStimuli(String raster, double strength, double attPeak) {
        this.raster = raster;
        this.strength = strength;
        this.attPeak = attPeak;
        this.flankers = true;
        this.fig1 = false;
    }

    /** The lattice and input raster I (rows x cols), scaled by the figure's input strength. */
    public record Input(int rows, int cols, double[] image) {}

    public Input input() { return input(FIG1_PAD); }

    /** As {@link #input()} with the Fig 1 crop pad a parameter (RDR-096 A6's FIG1_PAD reading); Figs 3 to 5 ignore it. */
    public Input input(int pad) { return input(pad, 0); }

    /**
     * As {@link #input(int)} with {@code colPad} empty columns added beyond each edge of the Fig 4 grid (RDR-097: 12, so
     * 51 columns become 75 and the line's cells 6 to 43 sit at columns 17 to 54). Rows are not padded, so the grid's row
     * edges remain. Only Fig 4 takes a column pad. {@link LaminartReadout} renumbers the cells so that 1 to 51 keep their
     * meaning, and {@link #build(Bin, boolean, LaminartEquations.Params, int, double, int, LaminartEquations.Options)}
     * moves the attention centre by the same {@code colPad} columns.
     */
    public Input input(int pad, int colPad) {
        if (pad < 0) throw new IllegalArgumentException("pad must not be negative: " + pad);
        if (colPad < 0) throw new IllegalArgumentException("column pad must not be negative: " + colPad);
        if (colPad > 0 && this != FIG4) throw new IllegalArgumentException("only Fig 4 takes a column pad: " + this);
        var r = LaminartData.stimulus(raster);
        int rows = r.rows(), cols = r.cols();
        double[] in;
        if (fig1) {
            int pr = rows + 2 * pad, pc = cols + 2 * pad;
            in = new double[pr * pc];
            for (int i = 0; i < rows; i++) for (int j = 0; j < cols; j++) {
                boolean target = i >= 11 && i <= 14; // the centre bar, raster rows 11-14
                if (r.v()[i * cols + j] > 0 && (flankers || target)) in[(i + pad) * pc + j + pad] = strength;
            }
            return new Input(pr, pc, in);
        }
        int pc = cols + 2 * colPad;
        in = new double[rows * pc];
        for (int i = 0; i < rows; i++) for (int j = 0; j < cols; j++) in[i * pc + j + colPad] = r.v()[i * cols + j] > 0 ? strength : 0;
        return new Input(rows, pc, in);
    }

    /**
     * RDR-097's blank stimulus: zero input at every cell of the Fig 4 grid (12 rows, 51 columns and {@code colPad} more
     * beyond each edge). With an attention peak it is the modulation check's stimulus: attention alone, from rest.
     */
    public static Input blankInput(int colPad) {
        if (colPad < 0) throw new IllegalArgumentException("column pad must not be negative: " + colPad);
        int cols = FIG4_COLS + 2 * colPad;
        return new Input(FIG4_ROWS, cols, new double[FIG4_ROWS * cols]);
    }

    public LaminartEquations build(Bin bin, boolean fp32) {
        var in = input();
        return new LaminartEquations(in.rows(), in.cols(), in.image(), attPeak, ATT_ROW, ATT_COL, bin, fp32);
    }

    /**
     * The copy for this stimulus with the varied parameters, the Fig 1 pad and the attention peak given (RDR-096: Figs 4
     * and 5 also run with attention off, peak 0). {@code build(bin, false, Params.PRINTED, FIG1_PAD, attPeak)} is
     * {@code build(bin, false)}.
     */
    public LaminartEquations build(Bin bin, boolean fp32, LaminartEquations.Params params, int pad, double attPeak) {
        var in = input(pad);
        return new LaminartEquations(in.rows(), in.cols(), in.image(), attPeak, ATT_ROW, ATT_COL, bin, fp32, true, params);
    }

    /**
     * The copy for this stimulus with RDR-097's switches: {@code options} on the equations and {@code colPad} empty
     * columns added beyond each edge of the Fig 4 grid, the attention centre moved by the same columns (attCol 5.5 + colPad). With colPad 0 and
     * {@link LaminartEquations.Options#OFF} it is {@link #build(Bin, boolean, LaminartEquations.Params, int, double)}.
     */
    public LaminartEquations build(Bin bin, boolean fp32, LaminartEquations.Params params, int pad, double attPeak,
                                   int colPad, LaminartEquations.Options options) {
        var in = input(pad, colPad);
        return new LaminartEquations(in.rows(), in.cols(), in.image(), attPeak, ATT_ROW, ATT_COL + colPad, bin, fp32, true,
                                     params, options);
    }

    /**
     * The blank stimulus on the Fig 4 grid with attention peak {@code attPeak} (0 for none), centred as Fig 4's is, and
     * the switches of {@code options}; {@code colPad} as in {@link #input(int, int)}.
     */
    public static LaminartEquations buildBlank(Bin bin, boolean fp32, LaminartEquations.Params params, double attPeak,
                                               int colPad, LaminartEquations.Options options) {
        var in = blankInput(colPad);
        return new LaminartEquations(in.rows(), in.cols(), in.image(), attPeak, ATT_ROW, ATT_COL + colPad, bin, fp32, true,
                                     params, options);
    }
}
