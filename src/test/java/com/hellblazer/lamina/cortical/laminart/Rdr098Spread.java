// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Model;
import com.hellblazer.lamina.cortical.laminart.Rdr097Runner.Setting;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Optional;

/**
 * The S1 and S2 quantity of RDR-098 (Technical Design, "Scorer"): the largest layer 2/3 z at readout cells 47 to 51 over
 * every grid row and both orientation planes of a converged end state. S1 reads V1's, S2 V2's; either is met at or below
 * the output threshold {@link LaminartEquations#THETA_F} (0.2, R&amp;G 2001's fixed output threshold; the code's {@code GAMMA}
 * is eq 11's gain, another symbol). RDR-097's quantity is the mean of the rectified horizontal-plane two-row readout over
 * the same cells ({@link Rdr097Measures#spread}); this one does not replace it, {@link Rdr098Scorer} reports the two side
 * by side and takes the bar from this one. Reads arrays only: it runs no circuit.
 *
 * <p>Where the largest z sits is kept ({@link Peak}): a mean over the horizontal line's two rows cannot show a peak in the
 * vertical plane or in another row, and this one is there to.
 */
final class Rdr098Spread {

    private Rdr098Spread() {}

    /** The bar: met at or below. */
    static final double BAR = LaminartEquations.THETA_F;

    static final int FIRST = Rdr097Measures.SPREAD_FIRST, LAST = Rdr097Measures.SPREAD_LAST;

    /**
     * The largest z and where it is: grid {@code row} (0-indexed, as {@link LaminartReadout#FIG45_ROW}), orientation
     * {@code plane} (0 vertical, 1 horizontal) and readout {@code cell} (1-indexed, 47 to 51). A NaN z (the position is the
     * first NaN found) is not met.
     */
    record Peak(double z, int row, int plane, int cell) {
        boolean met() { return z <= BAR; }

        String planeName() { return plane == LaminartReadout.N_HORIZONTAL_PLANE ? "horizontal" : plane == LaminartReadout.N_VERTICAL_PLANE ? "vertical" : "-"; }
    }

    /** One end state's V1 and V2 peaks. */
    record Tail(Peak v1, Peak v2) {}

    /** The end state of a run, as its tail: null when there is no end state on disk. Asked only about a run that converged. */
    @FunctionalInterface
    interface Tails {
        Tail get(String stim, Start start, double peak);
    }

    // ---------------------------------------------------------------- the quantity

    /** The peak of one area's layer 2/3 z ({@code z[k*n + r*cols + c]}, plane k) on a {@code rows} x {@code cols} Fig 4 or Fig 5 lattice. */
    static Peak peak(double[] z, int rows, int cols) {
        int n = rows * cols, planes = LaminartEquations.K, pad = LaminartReadout.fig45Pad(cols);
        if (z.length != planes * n) throw new IllegalArgumentException("z holds " + z.length + " values, a " + rows + " x " + cols + " lattice with " + planes + " planes holds " + planes * n);
        double best = Double.NEGATIVE_INFINITY;
        int row = -1, plane = -1, cell = -1;
        for (int k = 0; k < planes; k++) {
            for (int r = 0; r < rows; r++) {
                for (int cl = FIRST; cl <= LAST; cl++) {
                    double v = z[k * n + r * cols + LaminartReadout.fig45Col(cl, pad)];
                    if (Double.isNaN(v)) return new Peak(Double.NaN, r, k, cl);
                    if (v > best) {
                        best = v;
                        row = r;
                        plane = k;
                        cell = cl;
                    }
                }
            }
        }
        return new Peak(best, row, plane, cell);
    }

    static Tail of(double[] zV1, double[] zV2, int rows, int cols) { return new Tail(peak(zV1, rows, cols), peak(zV2, rows, cols)); }

    /** The tail of a copy holding an end state. */
    static Tail of(LaminartEquations eq) { return of(eq.v1.z, eq.v2.z, eq.rows, eq.cols); }

    // ---------------------------------------------------------------- the saved end states

    /** RDR-097's states of {@code setting} under {@code root}: a state file that is not there is no end state. The circuit is rebuilt from the setting, and the record's fingerprint must be the setting's. */
    static Tails rdr097(Setting setting, Path root) {
        var cache = new HashMap<String, Optional<Tail>>();
        return (stim, start, peak) -> cache.computeIfAbsent(stim + "/" + start.id() + "/" + peak, k -> {
            if (!Files.exists(Rdr097Record.state(root, setting.label(), stim, peak, start))) return Optional.empty();
            return Optional.of(of(loadRdr097(setting, stim, peak, start, root)));
        }).orElse(null);
    }

    /**
     * {@link Rdr098Saved#loadRdr097} for any start, not rest only, and without {@link LaminartEquations#loadState}: the saved
     * arrays are vPlus, vMinus, m, z, s and hF, so z is read as saved but y, x and C are not rebuilt and hold their blank
     * values. A caller that reads y, x or C, or steps the copy, calls {@code eq.loadState(eq)} after this.
     */
    static LaminartEquations loadRdr097(Setting setting, String stim, double peak, Start start, Path root) {
        return loadRdr097(setting, Rdr096Step0.stim(stim), peak, start, root);
    }

    /** As above for a stimulus given as one, so that the blank stimulus (not one of the 11 calibration stimuli) can be loaded. */
    static LaminartEquations loadRdr097(Setting setting, Rdr096Step0.Stim stimulus, double peak, Start start, Path root) {
        String stim = stimulus.name();
        var eq = setting.circuit().build(stimulus, peak);
        String want = Rdr097Runner.fingerprint(setting, eq), got = Rdr097Record.read(Rdr097Record.record(root, setting.label(), stim, peak, start)).circuit();
        if (!want.equals(got)) throw new IllegalStateException(setting.label() + "/" + stim + ": the record was run on " + got + ", the setting now builds " + want);
        Rdr097Record.readState(Rdr097Record.state(root, setting.label(), stim, peak, start), Rdr097Record.key(setting.label(), stim, peak, start), eq);
        return eq;
    }

    /**
     * The printed model's states as {@link Rdr097Baseline#combined} reads its records: the rest state is RDR-096 Step 0's
     * ({@code step0}, reading CENTRE), the probe starts of Figs 4 and 5 are RDR-097's step 0 re-run ({@code setting} under
     * {@code runs}). Any other stimulus has none.
     */
    static Tails printed(Path step0, Setting setting, Path runs) {
        var starts = rdr097(setting, runs);
        var cache = new HashMap<String, Optional<Tail>>();
        return (stim, start, peak) -> {
            if (!Rdr097Baseline.RERUN.contains(stim)) return null;
            if (start.probe()) return starts.get(stim, start, peak);
            return cache.computeIfAbsent(stim, s -> {
                var st = Rdr096Step0.stim(s);
                var run = Rdr096Step0.printedRun(LaminartData.Bin.CENTRE, st, Rdr096Step0.DEFAULT_PAD);
                if (!Files.exists(run.state(step0))) return Optional.empty();
                var eq = Model.REAL.build(run);
                Rdr096Step0.readState(run.state(step0), run, eq);
                return Optional.of(of(eq));
            }).filter(t -> Rdr096Step0.stim(stim).attPeak() == peak).orElse(null);
        };
    }

    /** {@link #printed} under the default paths. */
    static Tails printed() { return printed(Rdr096Step0.ROOT, Rdr097Phase0.step0Setting(), Rdr097Runner.ROOT); }
}
