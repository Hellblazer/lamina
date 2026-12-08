// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.Rdr096PassRule.Regions;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * The measures of RDR-097 (docs/rdr/RDR-097, "Measures", "Start rule, two tiers", "Modulation check"), as pure
 * functions over readouts. It runs no model and reads no file; {@link Rdr097Record} holds a run's readouts and
 * {@link Rdr097Scorer} reads them back. Every threshold here is the RDR's, declared before any run, and none is
 * changed: S1 and S2 below 0.02, R1 and R2 below 0.02, G4(a) at or above 0.057, G5(a) at or above 0.072, G5(b) at or
 * above 0.077, the guard G1 to G3 at margin above 0, the modulation check at or below 0.2.
 *
 * <p>Readouts. A curve is indexed by cell - 1 (cells 1 to 51); {@link Cells} holds one run's V1 readout, V2 readout
 * (the same quantity on z_V2: the horizontal plane's [z]+, mean of grid rows 5 and 6) and the horizontal-plane z of
 * row 5 and of row 6 on their own, unrectified, in both areas. {@code z} arrays use the lattice layout
 * {@code z[k*n + r*cols + c]}, n = rows * cols, plane k = 1 horizontal.
 *
 * <p>NaN: each bar here reads a NaN value as not met ({@link #evaluate}). {@link Rdr097Scorer} then reads a converged run whose reading is
 * NaN (a field the record does not hold) as UNKNOWN, not as a failure, and a run that did not converge as NO before it looks at the value.
 */
final class Rdr097Measures {

    private Rdr097Measures() {}

    // ---------------------------------------------------------------- thresholds (RDR-097, Measures)

    /** S1, S2: met when below. */
    static final double SPREAD_BAR = .02;
    /** R1, R2: met when below. */
    static final double ASYMMETRY_BAR = .02;
    /** G4(a), G5(a), G5(b): met at or above (half the paper's +0.115, +0.144, +0.154). */
    static final double G4A_BAR = .057, G5A_BAR = .072, G5B_BAR = .077;
    /** The modulation check: layer 2/3 z at or below this at every cell (F's threshold). */
    static final double MODULATION_BAR = .2;

    /** Cells 1 to 51 of Figs 4 and 5, and the cells S1 and S2 read (47 to 51). */
    static final int CELLS = 51, SPREAD_FIRST = 47, SPREAD_LAST = 51;
    /** The plane of the horizontal line and its two rows (0-indexed), as {@link LaminartReadout}. */
    static final int PLANE = 1, ROW5 = LaminartReadout.FIG45_ROW, ROW6 = LaminartReadout.FIG45_ROW + 1;

    static int[] range(int from, int to) {
        int[] r = new int[to - from + 1];
        for (int i = 0; i < r.length; i++) r[i] = from + i;
        return r;
    }

    private static int[] join(int[]... parts) {
        return java.util.Arrays.stream(parts).flatMapToInt(java.util.Arrays::stream).toArray();
    }

    /** R1, R2 on Fig 4: the line's cells 6 to 43. */
    static final int[] FIG4_LINE = range(6, 43);
    /** R1, R2 on Fig 5: the dash cells 6-9, 14-17, 22-25, 30-33 and 38-41. */
    static final int[] FIG5_DASH = join(range(6, 9), range(14, 17), range(22, 25), range(30, 33), range(38, 41));

    // ---------------------------------------------------------------- the readouts of one run

    /**
     * One run's readouts on cells 1 to 51 (Figs 4 and 5 and the blank stimulus): {@code v1} and {@code v2} the
     * rectified two-row means, {@code v1Row5}, {@code v1Row6}, {@code v2Row5}, {@code v2Row6} the raw horizontal-plane z
     * of each row. For a Fig 1 or Fig 3 stimulus only {@code v1} (and {@code v2}) is set and the row arrays are empty.
     */
    record Cells(double[] v1, double[] v2, double[] v1Row5, double[] v1Row6, double[] v2Row5, double[] v2Row6) {}

    /**
     * The empty columns beyond each edge of a Fig 4 or Fig 5 lattice, from its width (0 on the printed lattice, 12 on
     * Fig 4 padded by 12 columns): cells 1 to 51 sit at columns pad to pad + 50.
     */
    static int pad(int cols) { return LaminartReadout.fig45Pad(cols); }

    /**
     * The gate readout of {@code st} from a z array of a {@code rows} x {@code cols} lattice: {@link LaminartReadout#read}
     * for every stimulus. On Figs 4 and 5 (and the blank stimulus on the Fig 4 grid) that is [z]+ of plane 1 averaged
     * over rows 5 and 6, cut to cells 1 to 51 whatever the column padding, so the cells keep their meaning on a padded
     * lattice.
     */
    static double[] readout(double[] z, int rows, int cols, LaminartStimuli st) {
        int n = rows * cols;
        return LaminartReadout.read(st, rows, cols, (r, c, k) -> z[k * n + r * cols + c]);
    }

    /** Horizontal-plane z of grid row {@code row} at cells 1 to 51 (column padding skipped), raw. */
    static double[] row(double[] z, int rows, int cols, int row) {
        if (row < 0 || row >= rows) throw new IllegalArgumentException("row " + row + " is outside a " + rows + " row lattice");
        int pad = pad(cols), n = rows * cols;
        double[] out = new double[CELLS];
        for (int c = 0; c < CELLS; c++) out[c] = z[PLANE * n + row * cols + LaminartReadout.fig45Col(c + 1, pad)];
        return out;
    }

    /** Figs 4 and 5 (and the blank stimulus, which reads like Fig 4) are read along the line. */
    static boolean isLine(LaminartStimuli st) { return st == LaminartStimuli.FIG4 || st == LaminartStimuli.FIG5; }

    /** A run's readouts from its finished copy; {@code st} says which readout. */
    static Cells cells(LaminartEquations eq, LaminartStimuli st) {
        double[] z1 = eq.v1.z, z2 = eq.v2.z;
        double[] r1 = readout(z1, eq.rows, eq.cols, st), r2 = readout(z2, eq.rows, eq.cols, st);
        if (!isLine(st)) return new Cells(r1, r2, new double[0], new double[0], new double[0], new double[0]);
        return new Cells(r1, r2, row(z1, eq.rows, eq.cols, ROW5), row(z1, eq.rows, eq.cols, ROW6),
                         row(z2, eq.rows, eq.cols, ROW5), row(z2, eq.rows, eq.cols, ROW6));
    }

    /** The largest value of {@code z} (NaN if any is NaN): the modulation check reads layer 2/3 z at every cell and plane. */
    static double zMax(double[] z) {
        double mx = Double.NEGATIVE_INFINITY;
        for (double v : z) {
            if (Double.isNaN(v)) return Double.NaN;
            mx = Math.max(mx, v);
        }
        return mx;
    }

    // ---------------------------------------------------------------- S1, S2, R1, R2

    /** S1 on V1's readout, S2 on V2's: the mean over cells 47 to 51. */
    static double spread(double[] readout) {
        double sum = 0;
        for (int cell = SPREAD_FIRST; cell <= SPREAD_LAST; cell++) sum += readout[cell - 1];
        return sum / (SPREAD_LAST - SPREAD_FIRST + 1);
    }

    static boolean spreadMet(double value) { return value < SPREAD_BAR; }

    // ---------------------------------------------------------------- Phase 0 step 6's diagnostic cells (reported, never a bar)

    /** The cells just past Fig 4's line that Phase 0 step 6 reports V1's readout at (the line ends at cell 43). */
    static final int[] TAIL_CELLS = {44, 45, 46};
    /** The line-end level: V1's mean readout over these cells of Fig 4. */
    static final int LINE_END_FIRST = 38, LINE_END_LAST = 43;

    /** A readout at one cell (1-based, 1 to 51). */
    static double at(double[] readout, int cell) {
        if (cell < 1 || cell > readout.length) throw new IllegalArgumentException("cell " + cell + " is outside a readout of " + readout.length + " cells");
        return readout[cell - 1];
    }

    /** The line-end level of a Fig 4 readout: the mean over cells 38 to 43. NaN if any is NaN. */
    static double lineEnd(double[] readout) {
        double sum = 0;
        for (int cell = LINE_END_FIRST; cell <= LINE_END_LAST; cell++) sum += at(readout, cell);
        return sum / (LINE_END_LAST - LINE_END_FIRST + 1);
    }

    /** R1 on V1's rows, R2 on V2's: the largest |row 5 - row 6| over {@code cells} (1-based). NaN if any is NaN. */
    static double asymmetry(double[] row5, double[] row6, int[] cells) {
        double mx = 0;
        for (int cell : cells) {
            double d = Math.abs(row5[cell - 1] - row6[cell - 1]);
            if (Double.isNaN(d)) return Double.NaN;
            mx = Math.max(mx, d);
        }
        return mx;
    }

    static boolean asymmetryMet(double value) { return value < ASYMMETRY_BAR; }

    // ---------------------------------------------------------------- G4(a), G5(a), G5(b), A

    static Regions regions(String stim) {
        return switch (stim) {
            case "FIG4" -> Rdr096PassRule.regions(LaminartStimuli.FIG4.input());
            case "FIG5" -> Rdr096PassRule.regions(LaminartStimuli.FIG5.input());
            default -> throw new IllegalArgumentException("no regions for " + stim);
        };
    }

    /** G4(a) as {@link Rdr096PassRule#g4a} computes it: first third minus last third of Fig 4's curve. */
    static double g4a(double[] fig4) { return Rdr096PassRule.g4a(fig4, regions("FIG4")).margin(); }

    static double g5a(double[] fig5) { return Rdr096PassRule.g5a(fig5, regions("FIG5")).margin(); }

    static double g5b(double[] fig5) { return Rdr096PassRule.g5b(fig5, regions("FIG5")).margin(); }

    /** At or above the bar; NaN is not met. */
    static boolean g4aMet(double value) { return value >= G4A_BAR; }

    static boolean g5aMet(double value) { return value >= G5A_BAR; }

    static boolean g5bMet(double value) { return value >= G5B_BAR; }

    /** Attention gain A: G4(a) with attention on minus G4(a) with attention off, both from rest. Diagnosis only, no bar. */
    static double attentionGain(double[] fig4On, double[] fig4Off) { return g4a(fig4On) - g4a(fig4Off); }

    // ---------------------------------------------------------------- the guard G1 to G3

    static double g1(double[] flankers, double[] alone) { return Rdr096PassRule.g1(flankers, alone).margin(); }

    static double g2(double[] flankers, double[] alone) { return Rdr096PassRule.g2(flankers, alone).margin(); }

    /** G3's readouts are one value each (Fig 3's target region). */
    static double g3(double alone, double iso, double cross) { return Rdr096PassRule.g3(alone, iso, cross).margin(); }

    /** Margin above 0; NaN is not met. */
    static boolean guardMet(double margin) { return margin > 0; }

    // ---------------------------------------------------------------- the modulation check

    /**
     * The modulation check: a converged run whose layer 2/3 z in V1 and V2 is at or below 0.2 at every cell
     * ({@code zMaxV1}, {@code zMaxV2} are the largest z of each area). A run that did not converge fails; NaN fails.
     */
    static boolean modulationMet(boolean converged, double zMaxV1, double zMaxV2) {
        return converged && zMaxV1 <= MODULATION_BAR && zMaxV2 <= MODULATION_BAR;
    }

    // ---------------------------------------------------------------- the criteria

    enum Measure { S1, S2, R1, R2, G4A, G5A, G5B, G1, G2, G3 }

    /**
     * One criterion on the stimuli it reads. {@code group} names the counting starts it uses
     * ({@link Rdr097Starts#COUNTING}): FIG4, FIG5, G1, G2 or G3. S1, S2, R1 and R2 are one criterion per figure (the
     * RDR lists counting starts per figure, so each is read on Fig 4 with Fig 4's and on Fig 5 with Fig 5's; a setting
     * meets the measure when it meets both).
     */
    record Criterion(Measure measure, String group, List<String> stims) {
        boolean guard() { return measure == Measure.G1 || measure == Measure.G2 || measure == Measure.G3; }

        String id() { return measure.name() + (group.startsWith("FIG") ? "@" + group : ""); }
    }

    /** What a criterion reads off a run set: the value, and whether it is met. */
    record Eval(double value, boolean met) {}

    static final List<Criterion> CRITERIA;

    static {
        var l = new ArrayList<Criterion>();
        for (Measure m : new Measure[] {Measure.S1, Measure.S2, Measure.R1, Measure.R2}) {
            l.add(new Criterion(m, "FIG4", List.of("FIG4")));
            l.add(new Criterion(m, "FIG5", List.of("FIG5")));
        }
        l.add(new Criterion(Measure.G4A, "FIG4", List.of("FIG4")));
        l.add(new Criterion(Measure.G5A, "FIG5", List.of("FIG5")));
        l.add(new Criterion(Measure.G5B, "FIG5", List.of("FIG5")));
        l.add(new Criterion(Measure.G1, "G1", List.of("FIG1_LOW_FLANKERS", "FIG1_LOW_ALONE")));
        l.add(new Criterion(Measure.G2, "G2", List.of("FIG1_HIGH_FLANKERS", "FIG1_HIGH_ALONE")));
        l.add(new Criterion(Measure.G3, "G3", List.of("FIG3A", "FIG3B", "FIG3C")));
        CRITERIA = List.copyOf(l);
    }

    /** The criterion of a measure on a group (FIG4, FIG5, G1, G2, G3). */
    static Criterion criterion(Measure m, String group) {
        return CRITERIA.stream().filter(c -> c.measure() == m && c.group().equals(group)).findFirst()
                       .orElseThrow(() -> new IllegalArgumentException("no criterion " + m + " on " + group));
    }

    /** The value and verdict of {@code c} from the readouts of its stimuli ({@code cells} by stimulus name; all present). */
    static Eval evaluate(Criterion c, Function<String, Cells> cells) {
        Cells a = cells.apply(c.stims().get(0));
        boolean fig4 = c.group().equals("FIG4");
        int[] line = fig4 ? FIG4_LINE : FIG5_DASH;
        switch (c.measure()) {
            case S1 -> { double v = spread(a.v1()); return new Eval(v, spreadMet(v)); }
            case S2 -> { double v = spread(a.v2()); return new Eval(v, spreadMet(v)); }
            case R1 -> { double v = asymmetry(a.v1Row5(), a.v1Row6(), line); return new Eval(v, asymmetryMet(v)); }
            case R2 -> { double v = asymmetry(a.v2Row5(), a.v2Row6(), line); return new Eval(v, asymmetryMet(v)); }
            case G4A -> { double v = g4a(a.v1()); return new Eval(v, g4aMet(v)); }
            case G5A -> { double v = g5a(a.v1()); return new Eval(v, g5aMet(v)); }
            case G5B -> { double v = g5b(a.v1()); return new Eval(v, g5bMet(v)); }
            case G1 -> { double v = g1(a.v1(), cells.apply(c.stims().get(1)).v1()); return new Eval(v, guardMet(v)); }
            case G2 -> { double v = g2(a.v1(), cells.apply(c.stims().get(1)).v1()); return new Eval(v, guardMet(v)); }
            case G3 -> {
                double v = g3(a.v1()[0], cells.apply(c.stims().get(1)).v1()[0], cells.apply(c.stims().get(2)).v1()[0]);
                return new Eval(v, guardMet(v));
            }
        }
        throw new IllegalStateException();
    }

    // ---------------------------------------------------------------- the tiers

    /** A verdict that may not be decided yet: a run record that is not on disk leaves it UNKNOWN. */
    enum Tri {
        YES, NO, UNKNOWN;

        static Tri of(boolean b) { return b ? YES : NO; }

        /** NO if either is NO, else UNKNOWN if either is, else YES. */
        Tri and(Tri o) {
            if (this == NO || o == NO) return NO;
            return this == UNKNOWN || o == UNKNOWN ? UNKNOWN : YES;
        }
    }

    /** The rest tier: met from rest. */
    static Tri restTier(Tri fromRest) { return fromRest; }

    /**
     * The robust tier: met from rest and from at least two of the counting starts, or from every counting start when
     * fewer than two count. {@code counting} holds the verdict of each counting start (a start that did not converge is
     * NO). The verdict is NO as soon as it cannot be reached with the starts still UNKNOWN.
     */
    static Tri robustTier(Tri fromRest, Map<Integer, Tri> counting) {
        int need = Math.min(2, counting.size()), yes = 0, unknown = 0;
        for (Tri t : counting.values()) {
            if (t == Tri.YES) yes++;
            else if (t == Tri.UNKNOWN) unknown++;
        }
        Tri starts = yes >= need ? Tri.YES : yes + unknown < need ? Tri.NO : Tri.UNKNOWN;
        return fromRest.and(starts);
    }
}
