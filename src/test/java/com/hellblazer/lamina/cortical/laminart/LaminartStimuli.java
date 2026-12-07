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
    public Input input(int pad) {
        if (pad < 0) throw new IllegalArgumentException("pad must not be negative: " + pad);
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
        in = new double[rows * cols];
        for (int i = 0; i < in.length; i++) in[i] = r.v()[i] > 0 ? strength : 0;
        return new Input(rows, cols, in);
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
}
