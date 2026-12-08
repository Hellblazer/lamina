// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartData.Kernel;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Tap;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Kernel audit (docs/laminart/audit/notes-kernels.md): the mirror symmetry of every spatial kernel the copy builds, and
 * whether a row-symmetric input to the copy stays row-symmetric. The Fig 4 line fills grid rows 5 and 6 of a 12-row
 * grid, so the reflection that maps row 5 to row 6 is r -> 11 - r, which maps the grid onto itself; on a kernel it is
 * the tap offset da -> -da.
 */
class LaminartAuditKernelsTest {

    private static final System.Logger LOG = System.getLogger(LaminartAuditKernelsTest.class.getName());
    private static final String[] W_FILES = {"w-plus-r1-k1", "w-plus-r2-k1", "w-minus-r1-k1", "w-minus-r2-k1"};
    private static final String[] H_FILES = {"h-v1-r1-k1", "h-v1-r2-k2", "h-v2-r1-k1", "h-v2-r2-k2"};

    private static Map<Long, Double> map(Tap[] taps) {
        var m = new HashMap<Long, Double>();
        for (var t : taps) m.put(key(t.da(), t.db()), t.w());
        return m;
    }

    private static long key(int da, int db) { return ((long) da << 32) ^ (db & 0xffffffffL); }

    private static double at(Map<Long, Double> m, int da, int db) { return m.getOrDefault(key(da, db), 0.0); }

    /** max |w(da, db) - w(sa * da, sb * db)| over the taps: (-1, 1) is the row reflection, (1, -1) the column one. */
    private static double mirrorGap(Tap[] taps, int sa, int sb) {
        var m = map(taps);
        double gap = 0;
        for (var t : taps) gap = Math.max(gap, Math.abs(t.w() - at(m, sa * t.da(), sb * t.db())));
        return gap;
    }

    private static double mirrorGap(Kernel k, int sa, int sb) {
        int n = k.n(), c = n / 2;
        double gap = 0;
        for (int a = 0; a < n; a++) for (int b = 0; b < n; b++) {
            int a2 = c + sa * (a - c), b2 = c + sb * (b - c);
            gap = Math.max(gap, Math.abs(k.at(a, b) - k.at(a2, b2)));
        }
        return gap;
    }

    private static Kernel rot270(Kernel k) { return k.rot90().rot90().rot90(); }

    private static LaminartEquations fig4(Options options) {
        return LaminartStimuli.FIG4.build(Bin.CENTRE, false, Params.PRINTED, LaminartStimuli.FIG1_PAD, LaminartStimuli.FIG4.attPeak, 0, options);
    }

    @Test
    void everyKernelFileIsOddSizedSoTheCentreCellIsExact() {
        for (var f : W_FILES) assertEquals(1, LaminartData.kernel(f, Bin.CENTRE).n() % 2, f);
        for (var f : H_FILES) assertEquals(1, LaminartData.kernel(f, Bin.CENTRE).n() % 2, f);
    }

    /**
     * The digitized W files are not mirror-symmetric: up-down, left-right and point mirrors each differ from the file by
     * one colour bin at most, and by more than rounding. The horizontal plane's own kernel (k = 2 from r = 2) is the
     * r1-k1 file turned a quarter, so its row reflection is the file's left-right mirror.
     */
    @Test
    void theDigitizedWFilesDifferFromTheirMirrorsByUpToOneBin() {
        for (var f : W_FILES) {
            var k = LaminartData.kernel(f, Bin.CENTRE);
            double bin = f.startsWith("w-plus") ? .6 / 64 : 4.0 / 64;
            double ud = mirrorGap(k, -1, 1), lr = mirrorGap(k, 1, -1), pt = mirrorGap(k, -1, -1);
            double cwCcw = 0;
            var ccw = k.rot90();
            var cw = rot270(k);
            for (int i = 0; i < ccw.w().length; i++) cwCcw = Math.max(cwCcw, Math.abs(ccw.w()[i] - cw.w()[i]));
            LOG.log(System.Logger.Level.INFO, String.format("%s: up-down %.6f bins, left-right %.6f bins, point %.6f bins, CW vs CCW quarter turn %.6f bins",
                    f, ud / bin, lr / bin, pt / bin, cwCcw / bin));
            assertTrue(Math.max(ud, lr) > 1e-12, f + " is mirror-symmetric");
            assertTrue(ud <= bin * (1 + 1e-9) && lr <= bin * (1 + 1e-9) && pt <= bin * (1 + 1e-9), f + " differs from a mirror by more than one bin");
        }
    }

    /**
     * W as built (V1 and V2, all four r-k pairs, W+ and W-) under the row reflection that maps grid row 5 to row 6. The
     * printed circuit is not symmetric; the symmetrised one is, exactly.
     */
    @Test
    void wAsBuiltIsNotRowSymmetricAndTheSymmetrisedWIsExactly() {
        var printed = fig4(Options.OFF);
        var sym = fig4(Options.OFF.withSymmetrisedW(true));
        double worst = 0;
        for (var area : new String[] {"v1", "v2"}) {
            for (int r = 0; r < 2; r++) for (int k = 0; k < 2; k++) {
                var p = area.equals("v1") ? printed.v1 : printed.v2;
                var s = area.equals("v1") ? sym.v1 : sym.v2;
                double gp = mirrorGap(p.wPlus[r][k], -1, 1), gm = mirrorGap(p.wMinus[r][k], -1, 1);
                LOG.log(System.Logger.Level.INFO, String.format("%s W r%d k%d: row-reflection gap W+ %.6g, W- %.6g", area, r + 1, k + 1, gp, gm));
                worst = Math.max(worst, Math.max(gp, gm));
                for (int sa = -1; sa <= 1; sa += 2) for (int sb = -1; sb <= 1; sb += 2) {
                    assertEquals(0, mirrorGap(s.wPlus[r][k], sa, sb), 0, area + " symmetrised W+ r" + r + " k" + k);
                    assertEquals(0, mirrorGap(s.wMinus[r][k], sa, sb), 0, area + " symmetrised W- r" + r + " k" + k);
                }
            }
        }
        // the horizontal plane's own kernels, the ones a horizontal line drives, are not row-symmetric
        assertTrue(mirrorGap(printed.v1.wPlus[1][1], -1, 1) > 1e-3);
        assertTrue(mirrorGap(printed.v1.wMinus[1][1], -1, 1) > 1e-3);
        assertTrue(worst > 1e-3);
    }

    /** H, V1 and V2: exactly mirror-symmetric in both axes, and each horizontal file is its vertical file turned a quarter. */
    @Test
    void theBipoleKernelsAreExactlySymmetricAndTheHorizontalFilesAreTheVerticalOnesTurned() {
        for (var f : H_FILES) {
            var k = LaminartData.kernel(f, Bin.CENTRE);
            assertEquals(0, mirrorGap(k, -1, 1), 0, f + " up-down");
            assertEquals(0, mirrorGap(k, 1, -1), 0, f + " left-right");
        }
        for (var v : new String[] {"h-v1", "h-v2"}) {
            var vert = LaminartData.kernel(v + "-r1-k1", Bin.CENTRE);
            var hor = LaminartData.kernel(v + "-r2-k2", Bin.CENTRE);
            assertEquals(java.util.Arrays.toString(vert.rot90().w()), java.util.Arrays.toString(hor.w()), v);
        }
        var eq = fig4(Options.OFF);
        for (var a : new LaminartEquations.Area[] {eq.v1, eq.v2}) for (int k = 0; k < 2; k++) {
            assertEquals(0, mirrorGap(a.h[k], -1, 1), 0);
            assertEquals(0, mirrorGap(a.h[k], 1, -1), 0);
        }
    }

    /**
     * Simple-cell kernels (eq 10): theta 0 and pi (k = 1, 3) are row-symmetric; the row reflection takes theta pi/2
     * (k = 2) to 3 pi/2 (k = 4) exactly; and [D^(k+K)]+ = [-D^(k)]+, so eq 12's pool C_k = S_k + S_(k+K) is
     * row-symmetric for a row-symmetric input. Also the positive lobe sits at the source offset -delta (cos, sin) in
     * (column, row), as eq 10 prints it: G(i - delta cos theta, ...) - G(i + delta cos theta, ...).
     */
    @Test
    void theSimpleCellKernelsMapOntoEachOtherUnderTheRowReflection() {
        var eq = fig4(Options.OFF);
        for (int k : new int[] {0, 2}) {
            assertEquals(0, mirrorGap(eq.doogPos[k], -1, 1), 0, "k " + (k + 1));
            assertEquals(0, mirrorGap(eq.doogNeg[k], -1, 1), 0, "k " + (k + 1));
        }
        var p2 = map(eq.doogPos[1]);
        var p4 = map(eq.doogPos[3]);
        assertEquals(p2.size(), p4.size());
        for (var t : eq.doogPos[1]) assertEquals(t.w(), at(p4, -t.da(), t.db()), 0, "k 2 reflected is k 4");
        for (int k = 0; k < 2; k++) {
            var neg = map(eq.doogNeg[k]);
            var pos = map(eq.doogPos[k + 2]);
            assertEquals(neg.size(), pos.size());
            for (var e : neg.entrySet()) assertEquals(e.getValue(), pos.get(e.getKey()), 0, "[-D^k]+ = [D^(k+K)]+");
        }
        // eq 10's sign: for theta 0 the positive lobe is at column offset -1 (source left of target), none at 0
        var p1 = map(eq.doogPos[0]);
        assertTrue(at(p1, 0, -1) > 0 && at(p1, 0, 1) == 0 && at(p1, 0, 0) == 0);
        // theta pi/2: positive lobe at row offset -1 (source above the target), so k = 1 is the vertical edge
        assertTrue(at(p2, -1, 0) > 0 && at(p2, 1, 0) == 0);
    }

    /** max over rows r < 6 and every column of |f(r) - f(11 - r)| for one n-cell plane at offset o. */
    private static double rowGap(double[] f, int o, int rows, int cols) {
        double g = 0;
        for (int r = 0; r < rows / 2; r++) for (int c = 0; c < cols; c++) {
            g = Math.max(g, Math.abs(f[o + r * cols + c] - f[o + (rows - 1 - r) * cols + c]));
        }
        return g;
    }

    /** The row gap of every state array of the copy: LGN v+, v-, retina u+, and m, z, s, x, y, c, hF of both areas. */
    private static double stateRowGap(LaminartEquations eq) {
        int rows = eq.rows, cols = eq.cols, n = eq.n;
        double g = 0;
        for (var f : new double[][] {eq.uPlus, eq.uMinus, eq.vPlus, eq.vMinus, eq.att}) g = Math.max(g, rowGap(f, 0, rows, cols));
        for (var a : new LaminartEquations.Area[] {eq.v1, eq.v2}) {
            for (var f : new double[][] {a.m, a.z, a.s, a.x, a.y, a.c, a.hF}) {
                for (int k = 0; k < 2; k++) g = Math.max(g, rowGap(f, k * n, rows, cols));
            }
        }
        return g;
    }

    /**
     * Fig 4 from rest, attention on, double precision, dt as the runs use. With symmetrised W the whole state stays
     * row-symmetric to rounding (no operation of the copy breaks the symmetry: no offset or centre convention, no
     * boundary asymmetry); with the printed W the gap appears at once and is of the size of the kernel's one-bin
     * asymmetry times the activity.
     */
    @Test
    void aRowSymmetricInputStaysRowSymmetricToRoundingWhenWIsSymmetric() {
        var sym = fig4(Options.OFF.withSymmetrisedW(true));
        var printed = fig4(Options.OFF);
        assertEquals(12, sym.rows);
        assertEquals(0, stateRowGap(sym), 1e-15, "the built copy (retina, attention) is row-symmetric");
        double dt = LaminartGateRuns.DT;
        int[] marks = {1, 10, 100, 500, 2000};
        int done = 0;
        double symGap = 0, printedGap = 0, maxZ = 0;
        for (int mark : marks) {
            for (; done < mark; done++) {
                sym.step(dt);
                printed.step(dt);
            }
            symGap = stateRowGap(sym);
            printedGap = stateRowGap(printed);
            maxZ = 0;
            for (double z : sym.v2.z) maxZ = Math.max(maxZ, Math.abs(z));
            LOG.log(System.Logger.Level.INFO, String.format("step %d (t %.1f): row gap symmetrised W %.3e, printed W %.3e; V2 max |z| %.4f",
                    mark, mark * dt, symGap, printedGap, maxZ));
        }
        assertTrue(symGap < 1e-12, "symmetrised W: row gap " + symGap + " above the rounding floor");
        assertTrue(printedGap > 1e3 * Math.max(symGap, 1e-15), "printed W: row gap " + printedGap + " not above the symmetrised one");
    }

    /**
     * Slow: the symmetrised-W Fig 4 run from rest to t = 4000, the row gap logged every 250 time units with the largest
     * rate. The Phase 2 step 5 record (p2-symw) stopped here at t = 3347 on the 1e-7 rate rule with a row gap of 1.7e-9;
     * the Phase 0 step 4 control (same circuit, same start) read at t = 40000 has 0.12. A gap that rises from the rounding
     * floor smoothly is a symmetric state that is unstable, seeded by rounding.
     */
    @Test
    @org.junit.jupiter.api.Tag("slow")
    void theSymmetrisedRunLeavesTheRoundingFloorSlowly() {
        var sym = fig4(Options.OFF.withSymmetrisedW(true));
        double dt = LaminartGateRuns.DT;
        int every = (int) Math.round(250 / dt), steps = (int) Math.round(4000 / dt);
        for (int s = 1; s <= steps; s++) {
            sym.step(dt);
            if (s % every == 0 || s == 1 || s == 10 || s == 100 || s == 1000) {
                LOG.log(System.Logger.Level.INFO, String.format("slow: t %.1f row gap %.3e max rate %.3e", s * dt, stateRowGap(sym), sym.maxDxDt));
            }
        }
    }
}
