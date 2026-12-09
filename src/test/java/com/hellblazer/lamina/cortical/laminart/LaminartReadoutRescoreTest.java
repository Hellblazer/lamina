// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartGateScore.Sample;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Model;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Re-scores saved Fig 4 and Fig 5 end states (attention on, from rest) under other readouts of the same state, against
 * the digitised Fig 4c and 5c. It runs no circuit: each state is read from its {@code *.fp64-state.gz} and
 * {@link LaminartEquations#loadState} rebuilds y, x and C. Writes {@code docs/laminart/readout-rescore/table.txt}.
 *
 * <p>Paper values: the digitised samples with status value or below-axis, the below-axis ones at their path geometry
 * (not clamped to 0, since the point is whether a readout can go negative). Clipped-end points are not samples.
 */
class LaminartReadoutRescoreTest {

    static final Path OUT = Path.of("docs", "laminart", "readout-rescore", "table.txt");
    static final int H = LaminartReadout.N_HORIZONTAL_PLANE, V = LaminartReadout.N_VERTICAL_PLANE;
    static final int ROW_A = LaminartReadout.FIG45_ROW, ROW_B = ROW_A + 1;
    static final double GAMMA_OUT = LaminartEquations.THETA_F;
    static final double ZERO_EPS = 1e-3, NEG_EPS = 1e-6;

    // ---------------------------------------------------------------- a state seen through one area

    /** One area's layer arrays ({@code a[k * n + r * cols + c]}) on a lattice. */
    record View(double[] z, double[] y, double[] x, int rows, int cols) {
        int n() { return rows * cols; }

        double at(double[] a, int k, int r, int c) { return a[k * n() + r * cols + c]; }
    }

    /** A readout: a value at (row, grid column) of a view. The curve is the mean of its rows 5 and 6 unless {@code rowsOnly} says one. */
    record Readout(String id, String what, Cell fn, int[] rows) {
        double[] curve(View v) {
            int pad = LaminartReadout.fig45Pad(v.cols());
            double[] out = new double[LaminartReadout.FIG45_CELLS];
            for (int cell = 1; cell <= out.length; cell++) {
                int c = LaminartReadout.fig45Col(cell, pad);
                double s = 0;
                for (int r : rows) s += fn.at(v, r, c);
                out[cell - 1] = s / rows.length;
            }
            return out;
        }
    }

    @FunctionalInterface
    interface Cell {
        double at(View v, int r, int c);
    }

    static double plus(double a) { return Math.max(a, 0); }

    static final int[] BOTH = {ROW_A, ROW_B}, FIVE = {ROW_A}, SIX = {ROW_B};

    static List<Readout> readouts() {
        var l = new ArrayList<Readout>();
        l.add(new Readout("1-plusz-h", "[z]+ horizontal, rows 5-6 mean (current)", (v, r, c) -> plus(v.at(v.z(), H, r, c)), BOTH));
        l.add(new Readout("2-z-h", "signed z horizontal", (v, r, c) -> v.at(v.z(), H, r, c), BOTH));
        l.add(new Readout("3a-z-h-minus-v", "signed z horizontal minus vertical", (v, r, c) -> v.at(v.z(), H, r, c) - v.at(v.z(), V, r, c), BOTH));
        l.add(new Readout("3b-z-h-plus-v", "signed z horizontal plus vertical", (v, r, c) -> v.at(v.z(), H, r, c) + v.at(v.z(), V, r, c), BOTH));
        l.add(new Readout("3c-z-v", "signed z vertical alone", (v, r, c) -> v.at(v.z(), V, r, c), BOTH));
        l.add(new Readout("3d-plusz-h-plus-plusz-v", "[z]+ horizontal plus [z]+ vertical", (v, r, c) -> plus(v.at(v.z(), H, r, c)) + plus(v.at(v.z(), V, r, c)), BOTH));
        l.add(new Readout("4a-plusz-h-row5", "[z]+ horizontal, row 5 alone", (v, r, c) -> plus(v.at(v.z(), H, r, c)), FIVE));
        l.add(new Readout("4b-plusz-h-row6", "[z]+ horizontal, row 6 alone", (v, r, c) -> plus(v.at(v.z(), H, r, c)), SIX));
        l.add(new Readout("4c-z-h-row5", "signed z horizontal, row 5 alone", (v, r, c) -> v.at(v.z(), H, r, c), FIVE));
        l.add(new Readout("4d-z-h-row6", "signed z horizontal, row 6 alone", (v, r, c) -> v.at(v.z(), H, r, c), SIX));
        l.add(new Readout("5-F(z)-h", "F(z) = [z - 0.2]+ horizontal, rows 5-6 mean (eq 13)", (v, r, c) -> plus(v.at(v.z(), H, r, c) - GAMMA_OUT), BOTH));
        l.add(new Readout("6a-y4-h", "layer 4 y horizontal, rows 5-6 mean", (v, r, c) -> v.at(v.y(), H, r, c), BOTH));
        l.add(new Readout("6b-x6-h", "layer 6 x horizontal, rows 5-6 mean", (v, r, c) -> v.at(v.x(), H, r, c), BOTH));
        return List.copyOf(l);
    }

    // ---------------------------------------------------------------- the states

    /** A state: its id, and the loaded copy (y, x, C rebuilt). */
    record State(String id, String fig, LaminartEquations eq, String file) {
        View v1() { return new View(eq.v1.z, eq.v1.y, eq.v1.x, eq.rows, eq.cols); }

        View v2() { return new View(eq.v2.z, eq.v2.y, eq.v2.x, eq.rows, eq.cols); }
    }

    static State printed(Bin bin, String fig) {
        var st = Rdr096Step0.stim(fig);
        var run = Rdr096Step0.printedRun(bin, st, Rdr096Step0.DEFAULT_PAD);
        var eq = Model.REAL.build(run);
        Rdr096Step0.readState(run.state(Rdr096Step0.ROOT), run, eq);
        eq.loadState(eq);
        return new State("printed-" + bin, fig, eq, run.fp64(Rdr096Step0.ROOT).toString());
    }

    static State rdr097(String id, Rdr097Runner.Setting setting, Path root, Rdr096Step0.Stim stim) {
        double peak = new Rdr098Phase1.Job(stim, Start.REST).peak();
        var eq = Rdr098Spread.loadRdr097(setting, stim, peak, Start.REST, root);
        eq.loadState(eq);
        return new State(id, stim.name(), eq, Rdr097Record.state(root, setting.label(), stim.name(), peak, Start.REST).toString());
    }

    static List<State> states() {
        var l = new ArrayList<State>();
        for (String fig : List.of("FIG4", "FIG5")) {
            var stim = Rdr096Step0.stim(fig);
            for (Bin b : List.of(Bin.CENTRE, Bin.CEILING, Bin.FLOOR, Bin.ZERO_AT_HALF)) l.add(printed(b, fig));
            l.add(rdr097("rdr097-v21-0", Rdr097Phase0.step1Setting(), Rdr097Runner.ROOT, stim));
            l.add(rdr097("rdr098-wminus-0.2", Rdr098Phase1.byLabel(Rdr098Phase1.step1Label(0.2)).setting(), Rdr098Phase1.ROOT, stim));
        }
        return List.copyOf(l);
    }

    // ---------------------------------------------------------------- the paper

    /** The digitised curve: NaN where there is no sample. Value and below-axis samples; clipped-end points are dropped. */
    static double[] paper(String file) {
        double[] c = new double[LaminartReadout.FIG45_CELLS];
        java.util.Arrays.fill(c, Double.NaN);
        for (Sample s : Rdr096PassRule.loadHeldOut(file).samples()) {
            if (s.status().equals("clipped-end") || Double.isNaN(s.x())) continue;
            int i = (int) Math.round(s.x()) - 1;
            if (!Double.isNaN(c[i])) throw new IllegalStateException(file + " has two samples at cell " + (i + 1));
            c[i] = s.y();
        }
        return c;
    }

    // ---------------------------------------------------------------- the score

    record Score(double mad643, int n643, double madAll, int nAll, int signHit, int signN, int negHit, int negN, int falseNeg, double min) {}

    static int sign(double a) { return a > ZERO_EPS ? 1 : a < -ZERO_EPS ? -1 : 0; }

    static Score score(double[] model, double[] paper) {
        double s643 = 0, sAll = 0, min = Double.POSITIVE_INFINITY;
        int n643 = 0, nAll = 0, signHit = 0, signN = 0, negHit = 0, negN = 0, falseNeg = 0;
        for (int cell = 1; cell <= paper.length; cell++) {
            double p = paper[cell - 1], m = model[cell - 1];
            min = Math.min(min, m);
            if (Double.isNaN(p)) continue;
            double d = Math.abs(m - p);
            sAll += d;
            nAll++;
            if (cell >= 6 && cell <= 43) {
                s643 += d;
                n643++;
            }
            if (cell >= 44) {
                signN++;
                if (sign(m) == sign(p)) signHit++;
            }
            if (p < 0) {
                negN++;
                if (m < -NEG_EPS) negHit++;
            } else if (m < -NEG_EPS) {
                falseNeg++;
            }
        }
        return new Score(s643 / n643, n643, sAll / nAll, nAll, signHit, signN, negHit, negN, falseNeg, min);
    }

    static double[] currentReading(State s, boolean v1) {
        var eq = s.eq();
        int n = eq.rows * eq.cols, cols = eq.cols;
        double[] z = v1 ? eq.v1.z : eq.v2.z;
        return LaminartReadout.read(LaminartStimuli.valueOf(s.fig()), eq.rows, cols, (r, c, k) -> z[k * n + r * cols + c]);
    }

    // ---------------------------------------------------------------- the table

    record Row(State state, String area, Readout readout, Score score, Score base, double[] curve) {}

    static String fmt(double d) { return String.format(Locale.ROOT, "%.4f", d); }

    static String row(Row r) {
        var s = r.score();
        return String.format(Locale.ROOT, "%-18s %-5s %-3s %-26s %7s %7s %4d %4d  %d/%d  %d/%d  %3d  %8s  %8s  %8s",
                             r.state().id(), r.state().fig(), r.area(), r.readout().id(), fmt(s.mad643()), fmt(s.madAll()), s.n643(), s.nAll(),
                             s.signHit(), s.signN(), s.negHit(), s.negN(), s.falseNeg(), fmt(s.min()),
                             fmt(r.base().mad643() - s.mad643()), fmt(r.base().madAll() - s.madAll()));
    }

    static final String HEADER = String.format(Locale.ROOT, "%-18s %-5s %-3s %-26s %7s %7s %4s %4s  %-3s  %-3s  %3s  %8s  %8s  %8s",
                                               "state", "fig", "area", "readout", "MAD6-43", "MADall", "n6-43", "nAll", "sgn", "neg", "fNg", "min", "gain6-43", "gainAll");

    @Test
    void rescoreTheSavedStates() throws IOException {
        var paper = Map.of("FIG4", paper("fig4c.txt"), "FIG5", paper("fig5c.txt"));
        // non-vacuity: the digitised curves hold what the files say (cell 18 of Fig 4c is not digitised)
        assertEquals(44, count(paper.get("FIG4"), 1, 51));
        assertEquals(37, count(paper.get("FIG4"), 6, 43));
        assertEquals(49, count(paper.get("FIG5"), 1, 51));
        assertEquals(38, count(paper.get("FIG5"), 6, 43));

        var states = states();
        assertEquals(12, states.size());
        var rows = new ArrayList<Row>();
        var readouts = readouts();
        for (var st : states) {
            for (String area : List.of("V1", "V2")) {
                var view = area.equals("V1") ? st.v1() : st.v2();
                double[] p = paper.get(st.fig());
                var base = score(readouts.get(0).curve(view), p);
                for (var ro : readouts) {
                    double[] curve = ro.curve(view);
                    rows.add(new Row(st, area, ro, score(curve, p), base, curve));
                }
            }
            // the table's reading 1 is LaminartReadout.read on the same state, both areas
            assertTrue(maxAbsDiff(currentReading(st, true), readouts.get(0).curve(st.v1())) < 1e-12, st.id() + " V1");
            assertTrue(maxAbsDiff(currentReading(st, false), readouts.get(0).curve(st.v2())) < 1e-12, st.id() + " V2");
        }
        assertEquals(12 * 2 * readouts.size(), rows.size());

        // and for the printed CENTRE states it is the curve the run saved, to the file's 9 digits
        for (var st : states) {
            if (!st.id().equals("printed-CENTRE")) continue;
            double[] saved = savedCurve(Path.of(st.file()));
            assertTrue(maxAbsDiff(saved, readouts.get(0).curve(st.v1())) < 5e-9, st.id() + "/" + st.fig() + " against " + st.file());
        }

        var sb = new StringBuilder();
        sb.append("# Readout re-score of saved Fig 4 and Fig 5 end states (attention on, from rest) against fig4c.txt and fig5c.txt.\n");
        sb.append("# No circuit was run: each state is read from its *.fp64-state.gz and eq.loadState rebuilds y, x, C.\n");
        sb.append("# MAD6-43: mean |readout - paper| over digitised cells 6-43; MADall: over every digitised value or below-axis cell (Fig 4c: 44 cells, no cell 18, clipped ends dropped; Fig 5c: 49 cells).\n");
        sb.append("# sgn: digitised cells 44-51 where the sign class (+, 0, - with a 1e-3 zero band) of readout and paper agree.\n");
        sb.append("# neg: paper cells below 0 (Fig 4c cells 2, 45, 46) where the readout is below -1e-6. fNg: cells where the paper is not negative and the readout is below -1e-6.\n");
        sb.append("# min: smallest readout value over all 51 cells. gain: MAD of readout 1 minus MAD of this readout, same state, figure and area (positive = lower deviation).\n");
        sb.append("# V1 is the area the captions name (Fig 4c and 5c: \"Cross-section of V1 layer 2/3 activity\"); V2 rows are for completeness.\n\n");
        sb.append(HEADER).append('\n');
        for (String area : List.of("V1", "V2")) {
            for (var r : rows) if (r.area().equals(area)) sb.append(row(r)).append('\n');
            sb.append('\n');
        }

        sb.append("## Best readout per state, figure and area (lowest MAD)\n");
        sb.append(String.format(Locale.ROOT, "%-18s %-5s %-3s  %-26s %7s  %-26s %7s  %7s %7s%n", "state", "fig", "area", "best 6-43", "MAD", "best all", "MAD", "r1 6-43", "r1 all"));
        double bestGain643 = Double.NEGATIVE_INFINITY, bestGainAll = Double.NEGATIVE_INFINITY;
        String bestGain643At = "", bestGainAllAt = "";
        for (var st : states) {
            for (String area : List.of("V1", "V2")) {
                Row b643 = null, bAll = null, r1 = null;
                for (var r : rows) {
                    if (r.state() != st || !r.area().equals(area)) continue;
                    if (r1 == null) r1 = r;
                    if (b643 == null || r.score().mad643() < b643.score().mad643()) b643 = r;
                    if (bAll == null || r.score().madAll() < bAll.score().madAll()) bAll = r;
                }
                sb.append(String.format(Locale.ROOT, "%-18s %-5s %-3s  %-26s %7s  %-26s %7s  %7s %7s%n", st.id(), st.fig(), area, b643.readout().id(), fmt(b643.score().mad643()),
                                        bAll.readout().id(), fmt(bAll.score().madAll()), fmt(r1.score().mad643()), fmt(r1.score().madAll())));
                if (area.equals("V1")) {
                    double g6 = r1.score().mad643() - b643.score().mad643(), ga = r1.score().madAll() - bAll.score().madAll();
                    if (g6 > bestGain643) { bestGain643 = g6; bestGain643At = st.id() + "/" + st.fig() + "/" + b643.readout().id(); }
                    if (ga > bestGainAll) { bestGainAll = ga; bestGainAllAt = st.id() + "/" + st.fig() + "/" + bAll.readout().id(); }
                }
            }
        }
        sb.append(String.format(Locale.ROOT, "%nLargest V1 gain over readout 1: cells 6-43 %s (%s); all cells %s (%s)%n", fmt(bestGain643), bestGain643At, fmt(bestGainAll), bestGainAllAt));

        sb.append("\n## V1 readouts that reproduce a paper negative (neg > 0), any state\n");
        int hits = 0;
        for (var r : rows) {
            if (r.area().equals("V1") && r.score().negHit() > 0) {
                sb.append(row(r)).append('\n');
                hits++;
            }
        }
        if (hits == 0) sb.append("none\n");

        sb.append("\n## V1 readout values at the cells where the paper is negative (Fig 4c cells 2, 45, 46; paper -0.0438, -0.0015, -0.0389), Fig 4 states\n");
        sb.append(String.format(Locale.ROOT, "%-18s %-26s %9s %9s %9s%n", "state", "readout", "cell 2", "cell 45", "cell 46"));
        for (var r : rows) {
            if (r.area().equals("V1") && r.state().fig().equals("FIG4")) {
                sb.append(String.format(Locale.ROOT, "%-18s %-26s %9s %9s %9s%n", r.state().id(), r.readout().id(), fmt(r.curve()[1]), fmt(r.curve()[44]), fmt(r.curve()[45])));
            }
        }
        sb.append("\n## Paper values used (cell: value)\n");
        for (var e : paper.entrySet()) {
            sb.append(e.getKey()).append(':');
            for (int i = 0; i < e.getValue().length; i++) if (!Double.isNaN(e.getValue()[i])) sb.append(' ').append(i + 1).append(':').append(fmt(e.getValue()[i]));
            sb.append('\n');
        }

        Files.createDirectories(OUT.getParent());
        Files.writeString(OUT, sb.toString());
    }

    static int count(double[] a, int from, int to) {
        int n = 0;
        for (int i = from; i <= to; i++) if (!Double.isNaN(a[i - 1])) n++;
        return n;
    }

    static double maxAbsDiff(double[] a, double[] b) {
        assertEquals(a.length, b.length);
        double m = 0;
        for (int i = 0; i < a.length; i++) m = Math.max(m, Math.abs(a[i] - b[i]));
        return m;
    }

    /** The first 51 numbers after "fp64" on the saved curve file's second line. */
    static double[] savedCurve(Path fp64) throws IOException {
        for (String l : Files.readAllLines(fp64)) {
            if (l.startsWith("#") || l.isBlank()) continue;
            String[] t = l.trim().split("\\s+");
            double[] c = new double[LaminartReadout.FIG45_CELLS];
            for (int i = 0; i < c.length; i++) c[i] = Double.parseDouble(t[i + 1]);
            return c;
        }
        throw new IllegalStateException("no curve line in " + fp64);
    }
}
