// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Area;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Tap;
import com.hellblazer.lamina.cortical.laminart.Rdr096Step0.Stim;
import com.hellblazer.lamina.cortical.laminart.Rdr097Starts.Start;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import static com.hellblazer.lamina.cortical.laminart.LaminartEquations.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Equations audit (docs/laminart/audit/notes-equations.md). The fast tests read committed end states and measure, term by
 * term, the balances the paper's text claims for eqs 17-21: whether layer 6's on-centre into layer 4 is held at or below
 * its off-surround (the "modulatory" 6-to-4 path, R&G 2001 p. 24), whether eq 19's f(sum W- m) is saturated, how much of a
 * line cell's horizontal input is its own centre tap, and whether one-sided horizontal input can be cancelled at all at
 * the printed psi and T+. The slow tests (tag slow) make single runs from rest with one reading changed: W- at a smaller
 * scale, or the H centre tap removed.
 */
class LaminartAuditEquationsTest {

    private static final System.Logger LOG = System.getLogger(LaminartAuditEquationsTest.class.getName());
    private static final int PLANE = 1, ROW5 = 5, ROW6 = 6;

    // ---------------------------------------------------------------- loading committed states

    /** The printed model's RDR-096 end state on Fig 4 from rest (coupled, V21 = 1). */
    static LaminartEquations printedFig4() {
        var run = Rdr096Step0.printedRun(Bin.CENTRE, Rdr096Step0.stim("FIG4"), Rdr096Step0.DEFAULT_PAD);
        var src = Rdr096Step0.Model.REAL.build(run);
        Rdr096Step0.readState(run.state(Rdr096Step0.ROOT), run, src);
        var eq = Rdr096Step0.Model.REAL.build(run);
        eq.loadState(src);
        return eq;
    }

    /** An RDR-097 end state of {@code setting} on {@code stim} from rest at the printed peak. */
    static LaminartEquations rdr097(Rdr097Runner.Setting setting, Stim stim) {
        double peak = Rdr097Phase0.PEAK;
        var src = setting.circuit().build(stim, peak);
        Rdr097Record.readState(Rdr097Record.state(Rdr097Runner.ROOT, setting.label(), stim.name(), peak, Start.REST),
                               Rdr097Record.key(setting.label(), stim.name(), peak, Start.REST), src);
        var eq = setting.circuit().build(stim, peak);
        eq.loadState(src);
        return eq;
    }

    // ---------------------------------------------------------------- reductions recomputed from the loaded state

    /** sum_r W- m into plane k, recomputed (the stored wMinusM is from the start of the last step). */
    static double[] wMinusM(LaminartEquations eq, Area a) {
        var out = new double[eq.n * K];
        for (int k = 0; k < K; k++) for (int r = 0; r < K; r++) eq.convSite(a.m, r * eq.n, a.wMinus[r][k], out, k * eq.n, true);
        return out;
    }

    /** sum H F(z) into plane k from the centre tap alone. */
    static double centreTap(Tap[] h) {
        for (var t : h) if (t.da() == 0 && t.db() == 0) return t.w();
        return 0;
    }

    /** The lattice index of readout cell {@code cell} (1-based) on grid row {@code row}. */
    static int idx(LaminartEquations eq, int row, int cell) {
        return row * eq.cols + LaminartReadout.fig45Col(cell, LaminartReadout.fig45Pad(eq.cols));
    }

    record Balance(String where, int cells, double c, double etaX, double fWm, double y, double m, double fWmMinus,
                   double drivingShare, double saturatedShare, double hCentreShare) {
        @Override
        public String toString() {
            return String.format(Locale.ROOT,
                                 "%-34s n=%3d  C %.4f  eta+x %.4f  f(W+m) %.4f  y %+.4f  m %.4f  f(W-m) %.4f  6->4 driving %.2f  f(W-m)>=0.9mu %.2f  Hcentre/hF %.3f",
                                 where, cells, c, etaX, fWm, y, m, fWmMinus, drivingShare, saturatedShare, hCentreShare);
        }
    }

    /**
     * Layer 4 terms of eq 18 (V1) or 23 (V2) on the horizontal plane, rows 5 and 6, over the readout cells given: the mean
     * bottom-up drive C (V1) or V12^4 F(z_V1) (V2), the on-centre eta+ x, the off-surround f(sum W+ m), y, m and f(sum W- m),
     * the share of cells where the on-centre alone beats the off-surround (eta+ x > f(W+ m): layer 6 drives layer 4), the
     * share where eq 19's f(W- m) is at least 0.9 mu, and the centre tap's share of sum H F(z).
     */
    static Balance balance(String where, LaminartEquations eq, boolean v1, int from, int to) {
        Area a = v1 ? eq.v1 : eq.v2;
        var wmm = wMinusM(eq, a);
        double h0 = centreTap(a.h[PLANE]);
        double c = 0, ex = 0, fw = 0, y = 0, m = 0, fwm = 0, drv = 0, sat = 0, hc = 0;
        int n = 0, nh = 0;
        for (int row : new int[] {ROW5, ROW6}) for (int cell = from; cell <= to; cell++) {
            int i = idx(eq, row, cell), ci = PLANE * eq.n + i;
            double drive = v1 ? a.c[ci] : eq.params.v12Y() * bigF(eq.v1.z[ci]);
            double etaX = ETA_PLUS * a.x[ci], fW = eq.f(a.wPlusM[ci]), fWm = eq.f(wmm[ci]);
            c += drive; ex += etaX; fw += fW; y += a.y[ci]; m += a.m[ci]; fwm += fWm;
            if (etaX > fW) drv++;
            if (fWm >= .9 * MU) sat++;
            // hF from the state: recomputed, as the stored hF is from the start of the last step
            double hF = 0;
            for (var t : a.h[PLANE]) {
                int p = row + t.da(), q = (i % eq.cols) + t.db();
                if (p < 0 || p >= eq.rows || q < 0 || q >= eq.cols) continue;
                hF += t.w() * bigF(a.z[PLANE * eq.n + p * eq.cols + q]);
            }
            if (hF > 1e-9) { hc += h0 * bigF(a.z[ci]) / hF; nh++; }
            n++;
        }
        return new Balance(where, n, c / n, ex / n, fw / n, y / n, m / n, fwm / n, drv / n, sat / n, nh == 0 ? 0 : hc / nh);
    }

    // ---------------------------------------------------------------- fast tests

    /**
     * Eq 18's balance on the line and past it, in three committed end states. R&G 2001 (p. 24, after eq 18) says the 6-to-4
     * off-surround "spatially overlaps with the on-center, with the consequence that the center excitation is inhibited
     * down into being subthreshold, or modulatory"; in the copy that is eta+ x at most f(sum W+ m). The test records the
     * share of cells where it fails, and how saturated eq 19's f(sum W- m) is.
     */
    @Test
    void layerFourBalanceInCommittedStates() {
        var out = new ArrayList<Balance>();
        var step1 = rdr097(Rdr097Phase0.step1Setting(), Rdr097Phase0.FIG4);
        out.add(balance("V21=0 Fig4 V1 line 6-43", step1, true, 6, 43));
        out.add(balance("V21=0 Fig4 V1 tail 44-51", step1, true, 44, 51));
        out.add(balance("V21=0 Fig4 V2 line 6-43", step1, false, 6, 43));
        out.add(balance("V21=0 Fig4 V2 past end 44-51", step1, false, 44, 51));
        out.add(balance("V21=0 Fig4 V2 before line 1-5", step1, false, 1, 5));
        var printed = printedFig4();
        out.add(balance("printed Fig4 V1 line 6-43", printed, true, 6, 43));
        out.add(balance("printed Fig4 V1 past end 44-51", printed, true, 44, 51));
        out.add(balance("printed Fig4 V2 line 6-43", printed, false, 6, 43));
        out.add(balance("printed Fig4 V2 past end 44-51", printed, false, 44, 51));
        out.add(balance("printed Fig4 V2 before line 1-5", printed, false, 1, 5));
        var sb = new StringBuilder("\n");
        for (var b : out) sb.append(b).append('\n');
        LOG.log(System.Logger.Level.INFO, sb.toString());
        for (var b : out) assertTrue(Double.isFinite(b.y()), b.where());
    }

    /**
     * Eqs 20-21 at equilibrium on a cell with horizontal input E from one side only (no layer 4 input, no attention, no
     * other-orientation interneurons): s solves s (1 + T-_kk s) = E and z* = (E - psi T+_kk s) / (1 + E + T+_kk s).
     * Since s is at most E, psi T+_kk below 1 means z* is above 0 for every E above 0: one-sided input cannot be
     * cancelled, only held under Gamma. Records the E at which z* reaches Gamma in V1 and V2, against one lobe of H.
     */
    @Test
    void oneSidedHorizontalInputIsNeverCancelledAtThePrintedPsiAndTPlus() {
        var eq = LaminartStimuli.FIG4.build(Bin.CENTRE, false);
        var sb = new StringBuilder("\n");
        for (var a : new Area[] {eq.v1, eq.v2}) {
            double tp = a.tPlus[PLANE][PLANE], tm = T_MINUS[PLANE][PLANE];
            assertTrue(PSI * tp < 1, "psi T+ below 1");
            double lo = 0, hi = 10;
            for (int it = 0; it < 200; it++) {
                double e = (lo + hi) / 2;
                if (zStar(e, tp, tm) < THETA_F) lo = e; else hi = e;
            }
            double sum = 0;
            for (var t : a.h[PLANE]) sum += t.w();
            double lobe = (sum - centreTap(a.h[PLANE])) / 2;
            sb.append(String.format(Locale.ROOT, "%s: T+_22 %.4f psi T+ %.4f  E_crit (z* = Gamma) %.4f  one H lobe %.4f  F(z) on the lobe needed %.4f  z*(E=0.1) %.4f%n",
                                    a.isV1 ? "V1" : "V2", tp, PSI * tp, lo, lobe, lo / lobe, zStar(.1, tp, tm)));
            assertTrue(zStar(1e-3, tp, tm) > 0, "z* positive for small one-sided input");
        }
        LOG.log(System.Logger.Level.INFO, sb.toString());
    }

    /**
     * Where eq 20 can put z below 0: only where psi sum_r T+_rk s_ijr exceeds the excitatory input. Past the line's ends
     * the horizontal plane's own s is bounded by its H drive, so negative z there needs the vertical plane's interneurons
     * (T+_21 s_vertical, the end-cut). Records, in committed states, the vertical plane's C, z and s and the horizontal z
     * at cells 1-8 and 41-48, and the smallest horizontal z on rows 5 and 6.
     */
    @Test
    void negativeZNeedsVerticalInterneuronsAtTheLineEnds() {
        var sb = new StringBuilder("\n");
        var states = new java.util.LinkedHashMap<String, LaminartEquations>();
        states.put("V21=0 Fig4", rdr097(Rdr097Phase0.step1Setting(), Rdr097Phase0.FIG4));
        states.put("printed Fig4", printedFig4());
        for (var e : states.entrySet()) {
            var eq = e.getValue();
            for (var a : new Area[] {eq.v1, eq.v2}) {
                double minZ = Double.POSITIVE_INFINITY;
                for (int row : new int[] {ROW5, ROW6}) for (int cell = 1; cell <= 51; cell++) minZ = Math.min(minZ, a.z[PLANE * eq.n + idx(eq, row, cell)]);
                sb.append(String.format(Locale.ROOT, "%s %s: min horizontal z rows 5-6 %.3e%n", e.getKey(), a.isV1 ? "V1" : "V2", minZ));
                for (int[] range : new int[][] {{1, 8}, {41, 48}}) {
                    sb.append("  cells ").append(range[0]).append('-').append(range[1]).append(" row 5: vert C / vert z / vert s / hor z / hor s\n");
                    for (int cell = range[0]; cell <= range[1]; cell++) {
                        int i = idx(eq, ROW5, cell);
                        sb.append(String.format(Locale.ROOT, "    %2d  %.4f %+.4f %.4f  %+.4f %.4f%n", cell, a.isV1 ? a.c[i] : Double.NaN, a.z[i], a.s[i],
                                                a.z[eq.n + i], a.s[eq.n + i]));
                    }
                }
            }
        }
        LOG.log(System.Logger.Level.INFO, sb.toString());
    }

    static double zStar(double e, double tp, double tm) {
        double s = (-1 + Math.sqrt(1 + 4 * tm * e)) / (2 * tm);
        return (e - PSI * tp * s) / (1 + e + tp * s);
    }

    // ---------------------------------------------------------------- slow: single runs with one reading changed

    /** Every tap of W- times {@code scale}, both areas (eq 19's kernel; the colour bar reads 0 to 4). */
    static Consumer<LaminartEquations> wMinusScale(double scale) {
        return eq -> {
            for (var a : new Area[] {eq.v1, eq.v2}) for (int r = 0; r < K; r++) for (int k = 0; k < K; k++) {
                var t = a.wMinus[r][k];
                var nt = new Tap[t.length];
                for (int i = 0; i < t.length; i++) nt[i] = new Tap(t[i].da(), t[i].db(), t[i].w() * scale);
                a.wMinus[r][k] = nt;
            }
        };
    }

    /** The centre tap of every H kernel removed, both areas (eq 20 and 21 then sum over other pyramids only). */
    static Consumer<LaminartEquations> noHCentre() {
        return eq -> {
            for (var a : new Area[] {eq.v1, eq.v2}) for (int k = 0; k < K; k++) {
                var l = new ArrayList<Tap>();
                for (var t : a.h[k]) if (t.da() != 0 || t.db() != 0) l.add(t);
                a.h[k] = l.toArray(Tap[]::new);
            }
        };
    }

    record Case(String name, Params params, double peak, Consumer<LaminartEquations> change) {}

    static String runCase(Case c) {
        java.util.function.Supplier<LaminartEquations> build = () -> {
            var eq = LaminartStimuli.FIG4.build(Bin.CENTRE, false, c.params(), LaminartStimuli.FIG1_PAD, c.peak(), 0, Options.OFF);
            c.change().accept(eq);
            return eq;
        };
        var r = LaminartRun.run(build, LaminartRun.Spec.RDR096);
        var eq = r.eq();
        var cells = Rdr097Measures.cells(eq, LaminartStimuli.FIG4);
        var line = Rdr097Measures.FIG4_LINE;
        var bal1 = balance("V1 line", eq, true, 6, 43);
        var bal2 = balance("V2 past end", eq, false, 44, 51);
        return String.format(Locale.ROOT,
                             "%-28s %s t=%.1f halvings=%d  S1 %.4f S2 %.4f R1 %.4f R2 %.4f G4a %+.4f lineEnd %.4f V1 44-46 %.3f %.3f %.3f%n    %s%n    %s%n    V1 readout %s%n    V2 readout %s%n",
                             c.name(), r.outcome(), r.t(), r.halvings(), Rdr097Measures.spread(cells.v1()),
                             Rdr097Measures.spread(cells.v2()), Rdr097Measures.asymmetry(cells.v1Row5(), cells.v1Row6(), line),
                             Rdr097Measures.asymmetry(cells.v2Row5(), cells.v2Row6(), line), Rdr097Measures.g4a(cells.v1()),
                             Rdr097Measures.lineEnd(cells.v1()), cells.v1()[43], cells.v1()[44], cells.v1()[45], bal1, bal2,
                             fmt(cells.v1()), fmt(cells.v2()));
    }

    static String fmt(double[] v) {
        var sb = new StringBuilder();
        for (double x : v) sb.append(String.format(Locale.ROOT, "%.3f ", x));
        return sb.toString();
    }

    /**
     * Fig 4 from rest under RDR-096's run rule, with V21 = 1 and V21 = 0, attention on and off, for: the printed copy, W-
     * scaled by 0.2 (colour bar 0 to 0.8, "a little stronger" than W+'s 0 to 0.6), and the H centre tap removed. Each
     * reading is a single change; nothing is fitted. Records go to the log.
     */
    @Test
    @Tag("slow")
    void singleReadingRunsOnFig4() throws Exception {
        double peak = LaminartStimuli.FIG4.attPeak;
        var cases = new ArrayList<Case>();
        Consumer<LaminartEquations> none = eq -> {};
        for (var p : new Params[] {Params.PRINTED, Params.PRINTED.withV21(0)}) {
            String v = p.v21() == 0 ? "V21=0" : "V21=1";
            for (double pk : new double[] {peak, 0}) {
                String at = pk == 0 ? "att off" : "att on";
                cases.add(new Case(v + " printed " + at, p, pk, none));
                cases.add(new Case(v + " W-x0.2 " + at, p, pk, wMinusScale(.2)));
                cases.add(new Case(v + " no H centre " + at, p, pk, noHCentre()));
            }
        }
        int threads = Integer.getInteger("audit.threads", Math.min(cases.size(), Runtime.getRuntime().availableProcessors()));
        var pool = Executors.newFixedThreadPool(threads);
        try {
            var tasks = new ArrayList<Callable<String>>();
            for (var c : cases) tasks.add(() -> runCase(c));
            var sb = new StringBuilder("\n");
            for (var f : pool.invokeAll(tasks)) sb.append(f.get());
            LOG.log(System.Logger.Level.INFO, sb.toString());
            var outFile = java.nio.file.Path.of(System.getProperty("audit.out", "target/audit-equations-runs.txt"));
            java.nio.file.Files.createDirectories(outFile.toAbsolutePath().getParent());
            java.nio.file.Files.writeString(outFile, sb.toString());
        } finally {
            pool.shutdown();
        }
    }
}
