// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartData.Kernel;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Options;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Params;
import com.hellblazer.lamina.cortical.laminart.LaminartEquations.Tap;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-097 Prerequisites: the switches of the reference copy (H_V2 scale, reflecting boundary, symmetrised W, V1 T+ scale,
 * H_V1 scale), the Fig 4
 * grid padded by 12 columns, the blank stimulus, the per-cell rate trace and the row-5 perturbation. Each has a test of
 * its effect on a small hand-built case, against an expectation computed in the test and not from the code under test.
 * That each is inert when off, against the committed RDR-096 records, is {@link LaminartRdr097InertnessTest}.
 */
class LaminartRdr097SwitchesTest {

    static final int R = 20, C = 20, N = R * C;

    static LaminartEquations lattice(Options opts) {
        return new LaminartEquations(R, C, new double[N], 0, 0, 0, Bin.CENTRE, false, true, Params.PRINTED, opts);
    }

    /** The mirror of an index across the grid's edges, the edge cell not repeated, found by bouncing one edge at a time. */
    static int bounce(int p, int n) {
        if (n == 1) return 0;
        while (p < 0 || p >= n) p = p < 0 ? -p : 2 * (n - 1) - p;
        return p;
    }

    /** sum over taps of w * src at the target's tap cell, the cell outside the grid read mirrored or as 0. */
    static double ref(double[] src, int srcOff, Tap[] taps, int rows, int cols, int i, int j, boolean reflect) {
        double acc = 0;
        for (var t : taps) {
            int p = i + t.da(), q = j + t.db();
            if (reflect) {
                p = bounce(p, rows);
                q = bounce(q, cols);
            } else if (p < 0 || p >= rows || q < 0 || q >= cols) {
                continue;
            }
            acc += t.w() * src[srcOff + p * cols + q];
        }
        return acc;
    }

    static double tapAt(Tap[] taps, int da, int db) {
        for (var t : taps) if (t.da() == da && t.db() == db) return t.w();
        return 0;
    }

    // ---------------------------------------------------------------- options

    @Test
    void everySwitchIsOffInTheDefaultOptions() {
        var off = Options.OFF;
        assertEquals(1.0, off.hV2Scale());
        assertFalse(off.reflect());
        assertFalse(off.symmetrisedW());
        assertEquals(off, new Options(1, false, false));
        assertEquals(new Options(.8, true, true), off.withHV2Scale(.8).withReflect(true).withSymmetrisedW(true));
        assertEquals(off, off.withReflect(true).withReflect(false));
        assertEquals(off, lattice(off).options);
        var seven = new LaminartEquations(5, 7, new double[35], 0, 2, 3, Bin.CENTRE, false);
        assertEquals(Options.OFF, seven.options, "the constructors that name no options build with every switch off");
        assertThrows(IllegalArgumentException.class, () -> new Options(-.1, false, false));
        assertThrows(IllegalArgumentException.class, () -> new Options(Double.NaN, false, false));
    }

    // ---------------------------------------------------------------- V1 T+ scale and H_V1 scale

    @Test
    void theV1TPlusAndHV1ScalesAreOffInTheDefaultOptionsAndRoundTrip() {
        var off = Options.OFF;
        assertEquals(1.0, off.tPlusV1Scale());
        assertEquals(1.0, off.hV1Scale());
        assertEquals(off, new Options(1, false, false, 1, 1));
        assertEquals(new Options(1, false, false), off, "the three-switch constructor leaves both at 1");
        assertEquals(new Options(.8, true, true, .7, .6),
                     off.withHV2Scale(.8).withReflect(true).withSymmetrisedW(true).withTPlusV1Scale(.7).withHV1Scale(.6));
        assertEquals(.7, off.withTPlusV1Scale(.7).tPlusV1Scale());
        assertEquals(1.0, off.withTPlusV1Scale(.7).hV1Scale(), "each copy changes one switch");
        assertEquals(.6, off.withHV1Scale(.6).hV1Scale());
        assertEquals(1.0, off.withHV1Scale(.6).tPlusV1Scale(), "each copy changes one switch");
        assertEquals(off, off.withTPlusV1Scale(.7).withTPlusV1Scale(1).withHV1Scale(.6).withHV1Scale(1));
    }

    @Test
    void aV1TPlusOrHV1ScaleThatIsNotFiniteOrIsNegativeIsRejected() {
        for (double bad : new double[] {-.1, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> new Options(1, false, false, bad, 1), "T+ V1 " + bad);
            assertThrows(IllegalArgumentException.class, () -> new Options(1, false, false, 1, bad), "H_V1 " + bad);
            assertThrows(IllegalArgumentException.class, () -> Options.OFF.withTPlusV1Scale(bad), "withTPlusV1Scale " + bad);
            assertThrows(IllegalArgumentException.class, () -> Options.OFF.withHV1Scale(bad), "withHV1Scale " + bad);
        }
        assertEquals(0.0, Options.OFF.withTPlusV1Scale(0).tPlusV1Scale(), "zero is allowed");
        assertEquals(0.0, Options.OFF.withHV1Scale(0).hV1Scale(), "zero is allowed");
    }

    @Test
    void optionsTextIsTheThreeSwitchTextWhileBothV1ScalesAreOneSoRunFingerprintsStillMatch() {
        assertEquals("Options[hV2Scale=1.0, reflect=false, symmetrisedW=false]", Options.OFF.toString());
        assertEquals("Options[hV2Scale=0.5, reflect=true, symmetrisedW=true]",
                     new Options(.5, true, true).withTPlusV1Scale(1).withHV1Scale(1).toString());
        assertEquals("Options[hV2Scale=1.0, reflect=true, symmetrisedW=false]", new Options(1, true, false).toString(),
                     "the literal of the committed run records");
        var t = Options.OFF.withTPlusV1Scale(.8).toString();
        var h = Options.OFF.withHV1Scale(.8).toString();
        assertEquals("Options[hV2Scale=1.0, reflect=false, symmetrisedW=false, tPlusV1Scale=0.8, hV1Scale=1.0]", t);
        assertEquals("Options[hV2Scale=1.0, reflect=false, symmetrisedW=false, tPlusV1Scale=1.0, hV1Scale=0.8]", h);
        assertFalse(t.equals(Options.OFF.toString()) || h.equals(Options.OFF.toString()) || t.equals(h),
                    "a switch that is on changes the fingerprint");
    }

    @Test
    void tPlusV1ScaleMultipliesV1sFourEntriesAndLeavesV2sTPlusAndEveryHBitForBit() {
        var printed = lattice(Options.OFF);
        var scaled = lattice(Options.OFF.withTPlusV1Scale(.8));
        double[][] t = {{.9032, .1282}, {.1384, .8443}};
        for (int r = 0; r < 2; r++) for (int k = 0; k < 2; k++) {
            assertEquals(t[r][k], printed.v1.tPlus[r][k], 0, "printed V1 T+ [" + r + "][" + k + "]");
            assertEquals(.8 * t[r][k], scaled.v1.tPlus[r][k], 0, "V1 T+ [" + r + "][" + k + "] is 0.8 times the printed entry");
            assertEquals(.625 * t[r][k], scaled.v2.tPlus[r][k], 0, "V2 T+ is tPlusV2Scale times the printed entry, not times V1's");
            assertEquals(printed.v2.tPlus[r][k], scaled.v2.tPlus[r][k], 0, "V2's T+ is bit for bit as it was");
        }
        for (int k = 0; k < 2; k++) {
            assertArrayEquals(printed.v1.h[k], scaled.v1.h[k], "H_V1 is unchanged");
            assertArrayEquals(printed.v2.h[k], scaled.v2.h[k], "H_V2 is unchanged");
            assertArrayEquals(printed.v1.wPlus[0][k], scaled.v1.wPlus[0][k], "W is unchanged");
            assertArrayEquals(printed.v1.wMinus[1][k], scaled.v1.wMinus[1][k], "W is unchanged");
        }
    }

    @Test
    void tPlusV1ScaleLeavesV2sTPlusAsTheV2ScaleTimesThePrintedMatrixWhateverTheV1Scale() {
        var params = Params.PRINTED.withTPlusV2Scale(.4);
        for (double sc : new double[] {0, .3, 1, 2}) {
            var eq = new LaminartEquations(R, C, new double[N], 0, 0, 0, Bin.CENTRE, false, true, params, Options.OFF.withTPlusV1Scale(sc));
            double[][] t = {{.9032, .1282}, {.1384, .8443}};
            for (int r = 0; r < 2; r++) for (int k = 0; k < 2; k++) {
                assertEquals(.4 * t[r][k], eq.v2.tPlus[r][k], 0, "V2 [" + r + "][" + k + "] at V1 scale " + sc);
                assertEquals(sc * t[r][k], eq.v1.tPlus[r][k], 0, "V1 [" + r + "][" + k + "] at V1 scale " + sc);
            }
        }
    }

    @Test
    void hV1ScaleMultipliesEveryV1TapAndLeavesV2sHAndTPlusAndWBitForBit() {
        var printed = lattice(Options.OFF);
        var scaled = lattice(Options.OFF.withHV1Scale(.8));
        for (int k = 0; k < 2; k++) {
            var a = printed.v1.h[k];
            var b = scaled.v1.h[k];
            assertEquals(a.length, b.length, "no tap is added or dropped");
            assertTrue(a.length > 20, "taps " + a.length);
            for (int t = 0; t < a.length; t++) {
                assertEquals(a[t].da(), b[t].da());
                assertEquals(a[t].db(), b[t].db());
                assertEquals(.8 * a[t].w(), b[t].w(), 0, "tap " + t + " of plane " + k);
            }
            assertArrayEquals(printed.v2.h[k], scaled.v2.h[k], "H_V2 is unchanged");
            assertArrayEquals(printed.v1.wPlus[0][k], scaled.v1.wPlus[0][k], "W is unchanged");
            assertArrayEquals(printed.v2.wMinus[1][k], scaled.v2.wMinus[1][k], "W is unchanged");
        }
        for (int r = 0; r < 2; r++) {
            assertArrayEquals(printed.v1.tPlus[r], scaled.v1.tPlus[r], "V1 T+ is unchanged");
            assertArrayEquals(printed.v2.tPlus[r], scaled.v2.tPlus[r], "V2 T+ is unchanged");
        }
    }

    @Test
    void hV1ScaleMovesV1sLateralDriveAndNotV2s() {
        double[] drive2 = new double[2];
        double[] drive1 = new double[2];
        int i = 0;
        for (double sc : new double[] {1, .8}) {
            var eq = lattice(Options.OFF.withHV1Scale(sc));
            eq.v1.z[N + 10 * C + 10] = .5;
            eq.v2.z[N + 10 * C + 10] = .5;
            eq.step(.1);
            for (int c = N; c < 2 * N; c++) {
                drive2[i] += Math.abs(eq.v2.hF[c]);
                drive1[i] += Math.abs(eq.v1.hF[c]);
            }
            i++;
        }
        assertTrue(drive1[0] > 0);
        assertEquals(.8 * drive1[0], drive1[1], 1e-14, "V1's H drive, the drive of its interneurons too, is 0.8 times the printed one");
        assertEquals(drive2[0], drive2[1], 0, "V2's is not");
    }

    @Test
    void hV1ScaleMovesTheDriveOfV1sInterneuronsByTheSameFactor() {
        // eq 21 from rest: s' = dt DELTA_S (sum H F(z) + a_inhib att), linear in the H term, so the change the H term
        // makes (scale minus scale 0, which drops every tap) is 0.8 times as large at 0.8
        double[][] s1 = new double[3][], s2 = new double[3][];
        double[] scales = {0, 1, .8};
        for (int j = 0; j < 3; j++) {
            var eq = lattice(Options.OFF.withHV1Scale(scales[j]));
            eq.v1.z[N + 10 * C + 10] = .5;
            eq.v2.z[N + 10 * C + 10] = .5;
            eq.step(.1);
            s1[j] = eq.v1.s.clone();
            s2[j] = eq.v2.s.clone();
        }
        double moved = 0;
        for (int c = 0; c < s1[0].length; c++) {
            double d1 = s1[1][c] - s1[0][c];
            moved += Math.abs(d1);
            assertEquals(.8 * d1, s1[2][c] - s1[0][c], 1e-15, "V1 s at " + c);
            assertEquals(s2[1][c], s2[2][c], 0, "V2 s at " + c);
        }
        assertTrue(moved > 0, "the H term reaches V1's interneurons");
    }

    @Test
    void tPlusV1ScaleMovesTheTPlusInputV1sEq20Reads() {
        double[][] tp = new double[2][];
        double[][] tp2 = new double[2][];
        double[] scales = {1, .8};
        for (int j = 0; j < 2; j++) {
            var eq = lattice(Options.OFF.withTPlusV1Scale(scales[j]));
            for (int k = 0; k < 2; k++) {
                eq.v1.s[k * N + 10 * C + 10] = .5;
                eq.v2.s[k * N + 10 * C + 10] = .5;
            }
            eq.step(.1);
            tp[j] = eq.v1.tpS.clone();
            tp2[j] = eq.v2.tpS.clone();
        }
        double sum = 0;
        for (int c = 0; c < tp[0].length; c++) {
            sum += tp[0][c];
            assertEquals(.8 * tp[0][c], tp[1][c], 1e-15, "V1 sum_r T+ s at " + c);
            assertEquals(tp2[0][c], tp2[1][c], 0, "V2's at " + c);
        }
        assertTrue(sum > 0, "the T+ term is driven");
    }

    // ---------------------------------------------------------------- H_V2 scale

    @Test
    void hV2ScaleMultipliesEveryV2TapAndLeavesV1Alone() {
        var printed = lattice(Options.OFF);
        var scaled = lattice(Options.OFF.withHV2Scale(.8));
        for (int k = 0; k < 2; k++) {
            var a = printed.v2.h[k];
            var b = scaled.v2.h[k];
            assertEquals(a.length, b.length, "no tap is added or dropped");
            assertTrue(a.length > 20, "taps " + a.length);
            for (int t = 0; t < a.length; t++) {
                assertEquals(a[t].da(), b[t].da());
                assertEquals(a[t].db(), b[t].db());
                assertEquals(.8 * a[t].w(), b[t].w(), 0, "tap " + t + " of plane " + k);
            }
            assertArrayEquals(printed.v1.h[k], scaled.v1.h[k], "H_V1 is unchanged");
            assertArrayEquals(printed.v1.wPlus[0][k], scaled.v1.wPlus[0][k], "W is unchanged");
            assertArrayEquals(printed.v2.wMinus[1][k], scaled.v2.wMinus[1][k], "W is unchanged");
        }
        assertArrayEquals(printed.v2.tPlus[0], scaled.v2.tPlus[0], "T+ is unchanged");
    }

    @Test
    void hV2ScaleMovesV2sLateralDriveAndNotV1s() {
        double[] drive2 = new double[2];
        double[] drive1 = new double[2];
        int i = 0;
        for (double sc : new double[] {1, .8}) {
            var eq = lattice(Options.OFF.withHV2Scale(sc));
            eq.v1.z[N + 10 * C + 10] = .5;
            eq.v2.z[N + 10 * C + 10] = .5;
            eq.step(.1);
            for (int c = N; c < 2 * N; c++) {
                drive2[i] += Math.abs(eq.v2.hF[c]);
                drive1[i] += Math.abs(eq.v1.hF[c]);
            }
            i++;
        }
        assertTrue(drive2[0] > 0);
        assertEquals(.8 * drive2[0], drive2[1], 1e-14, "V2's H drive is 0.8 times the printed one");
        assertEquals(drive1[0], drive1[1], 0, "V1's is not");
    }

    @Test
    void hV2ScaleOfOneIsTheSameTaps() {
        var printed = lattice(Options.OFF);
        var one = lattice(Options.OFF.withHV2Scale(1));
        for (int k = 0; k < 2; k++) assertArrayEquals(printed.v2.h[k], one.v2.h[k]);
    }

    // ---------------------------------------------------------------- reflecting boundary

    @Test
    void aReflectedTapOneCellOutsideTheLeftEdgeReadsCell2NotCell1() {
        // a 3 x 6 lattice, values 1..6 along row 0 (1-indexed cells), 11..16 along row 1, 21..26 along row 2
        var src = new double[18];
        for (int i = 0; i < 3; i++) for (int j = 0; j < 6; j++) src[i * 6 + j] = 10 * i + j + 1;
        var dst = new double[18];
        var reflecting = new LaminartEquations(3, 6, new double[18], 0, 1, 1, Bin.CENTRE, false, true,
                                               Params.PRINTED, Options.OFF.withReflect(true));
        var plain = new LaminartEquations(3, 6, new double[18], 0, 1, 1, Bin.CENTRE, false, true, Params.PRINTED,
                                          Options.OFF);
        // the tap one cell to the left of the target
        reflecting.convSite(src, 0, new Tap[] {new Tap(0, -1, 1)}, dst, 0, false);
        assertEquals(2, dst[0], "cell 1 reads one cell beyond the left edge: the mirror is cell 2, the edge cell not repeated");
        assertEquals(1, dst[1], "cell 2 reads cell 1");
        assertEquals(5, dst[5]);
        assertEquals(12, dst[6]);
        java.util.Arrays.fill(dst, 0);
        plain.convSite(src, 0, new Tap[] {new Tap(0, -1, 1)}, dst, 0, false);
        assertEquals(0, dst[0], "the zero boundary reads 0 there");
        assertEquals(1, dst[1]);
        // right edge: the tap one cell to the right of cell 6 reads cell 5; two cells beyond reads cell 4
        java.util.Arrays.fill(dst, 0);
        reflecting.convSite(src, 0, new Tap[] {new Tap(0, 1, 1)}, dst, 0, false);
        assertEquals(5, dst[5]);
        assertEquals(6, dst[4]);
        java.util.Arrays.fill(dst, 0);
        reflecting.convSite(src, 0, new Tap[] {new Tap(0, 2, 1)}, dst, 0, false);
        assertEquals(4, dst[5]);
        assertEquals(5, dst[4]);
        // rows: the tap one row above row 1 reads row 2
        java.util.Arrays.fill(dst, 0);
        reflecting.convSite(src, 0, new Tap[] {new Tap(-1, 0, 1)}, dst, 0, false);
        assertEquals(11, dst[0]);
        assertEquals(1, dst[6]);
        assertEquals(11, dst[12], "row 3 reads row 2");
        // and the sum accumulates onto what is there
        java.util.Arrays.fill(dst, 100);
        reflecting.convSite(src, 0, new Tap[] {new Tap(0, -1, 2)}, dst, 0, true);
        assertEquals(104, dst[0]);
    }

    @Test
    void aTapReachingPastTheOppositeEdgeFoldsAgain() {
        var src = new double[] {1, 2, 3}; // one row, three cells
        var dst = new double[3];
        var eq = new LaminartEquations(1, 3, new double[3], 0, 0, 1, Bin.CENTRE, false, true, Params.PRINTED,
                                       Options.OFF.withReflect(true));
        // the mirror sequence of columns going left from cell 1 is 2, 3, 2, 1, 2 (0-indexed 1, 2, 1, 0, 1)
        for (int reach = 1; reach <= 5; reach++) {
            java.util.Arrays.fill(dst, 0);
            eq.convSite(src, 0, new Tap[] {new Tap(0, -reach, 1)}, dst, 0, false);
            assertEquals(src[bounce(-reach, 3)], dst[0], "reach " + reach);
        }
        assertEquals(2, src[bounce(-1, 3)]);
        assertEquals(3, src[bounce(-2, 3)]);
        assertEquals(1, src[bounce(-4, 3)]);
    }

    /** Sets the nonzero cells near each of the four edges. */
    static void pokeEdges(double[] a, int off, double v) {
        for (int[] rc : new int[][] {{10, 1}, {10, 18}, {1, 10}, {18, 10}, {2, 3}, {17, 16}}) a[off + rc[0] * C + rc[1]] = v;
    }

    static double maxDiff(double[] a, double[] b) {
        double mx = 0;
        for (int i = 0; i < a.length; i++) mx = Math.max(mx, Math.abs(a[i] - b[i]));
        return mx;
    }

    @Test
    void layer23HReadsTheMirroredCellsAtTheEdges() {
        for (boolean reflect : new boolean[] {false, true}) {
            var eq = lattice(Options.OFF.withReflect(reflect));
            for (var area : new LaminartEquations.Area[] {eq.v1, eq.v2}) pokeEdges(area.z, N, .5);
            double[] f = new double[N];
            for (int i = 0; i < N; i++) f[i] = LaminartEquations.bigF(.5) * (eq.v1.z[N + i] > 0 ? 1 : 0);
            eq.step(.1);
            for (var area : new LaminartEquations.Area[] {eq.v1, eq.v2}) {
                double[] got = java.util.Arrays.copyOfRange(area.hF, N, 2 * N);
                double[] want = new double[N];
                for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) want[i * C + j] = ref(f, 0, area.h[1], R, C, i, j, reflect);
                assertEquals(0, maxDiff(want, got), 1e-13, (area == eq.v1 ? "V1" : "V2") + " reflect " + reflect);
                if (reflect) {
                    double[] zero = new double[N];
                    for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) zero[i * C + j] = ref(f, 0, area.h[1], R, C, i, j, false);
                    assertTrue(maxDiff(zero, want) > 1e-3, "the case is not vacuous: the two boundaries differ at the edge");
                }
            }
        }
    }

    @Test
    void layer4WMinusReadsTheMirroredCellsAtTheEdges() {
        for (boolean reflect : new boolean[] {false, true}) {
            var eq = lattice(Options.OFF.withReflect(reflect));
            for (var area : new LaminartEquations.Area[] {eq.v1, eq.v2}) {
                pokeEdges(area.m, 0, .3);
                pokeEdges(area.m, N, .2);
            }
            double[] v1m = eq.v1.m.clone(), v2m = eq.v2.m.clone();
            eq.step(.1);
            for (var area : new LaminartEquations.Area[] {eq.v1, eq.v2}) {
                double[] m = area == eq.v1 ? v1m : v2m;
                for (int k = 0; k < 2; k++) {
                    double[] want = new double[N], zero = new double[N], got = java.util.Arrays.copyOfRange(area.wMinusM, k * N, (k + 1) * N);
                    for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) {
                        for (int rr = 0; rr < 2; rr++) {
                            want[i * C + j] += ref(m, rr * N, area.wMinus[rr][k], R, C, i, j, reflect);
                            zero[i * C + j] += ref(m, rr * N, area.wMinus[rr][k], R, C, i, j, false);
                        }
                    }
                    assertEquals(0, maxDiff(want, got), 1e-13, "plane " + k + " reflect " + reflect);
                    if (reflect) assertTrue(maxDiff(zero, want) > 1e-3);
                }
            }
        }
    }

    @Test
    void layer4WPlusReadsTheMirroredCellsAtTheEdges() {
        for (boolean reflect : new boolean[] {false, true}) {
            var eq = lattice(Options.OFF.withReflect(reflect));
            for (var area : new LaminartEquations.Area[] {eq.v1, eq.v2}) {
                pokeEdges(area.m, 0, .3);
                pokeEdges(area.m, N, .2);
            }
            eq.step(.1);
            // wPlusM is built from the m of the end of the step, which is what the area holds
            for (var area : new LaminartEquations.Area[] {eq.v1, eq.v2}) {
                for (int k = 0; k < 2; k++) {
                    double[] want = new double[N], zero = new double[N], got = java.util.Arrays.copyOfRange(area.wPlusM, k * N, (k + 1) * N);
                    for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) {
                        for (int rr = 0; rr < 2; rr++) {
                            want[i * C + j] += ref(area.m, rr * N, area.wPlus[rr][k], R, C, i, j, reflect);
                            zero[i * C + j] += ref(area.m, rr * N, area.wPlus[rr][k], R, C, i, j, false);
                        }
                    }
                    assertEquals(0, maxDiff(want, got), 1e-13, "plane " + k + " reflect " + reflect);
                    if (reflect) assertTrue(maxDiff(zero, want) > 1e-4);
                }
            }
        }
    }

    @Test
    void theSimpleCellKernelsOfEqs8To9ReadTheMirroredCellsAtTheEdges() {
        for (boolean reflect : new boolean[] {false, true}) {
            var eq = lattice(Options.OFF.withReflect(reflect));
            // v+ on the second cell from each edge and v- on the two cells inside it: at the second cell the kernel's
            // tap two cells outward reads outside the grid, the mirror reads the v+ cell, and the zero boundary reads 0
            for (int a = 6; a < 14; a++) {
                eq.vPlus[a * C + 1] = .4;
                eq.vMinus[a * C + 2] = .3;
                eq.vMinus[a * C + 3] = .3;
                eq.vPlus[a * C + C - 2] = .4;
                eq.vMinus[a * C + C - 3] = .3;
                eq.vMinus[a * C + C - 4] = .3;
                eq.vPlus[1 * C + a] = .4;
                eq.vMinus[2 * C + a] = .3;
                eq.vMinus[3 * C + a] = .3;
                eq.vPlus[(R - 2) * C + a] = .4;
                eq.vMinus[(R - 3) * C + a] = .3;
                eq.vMinus[(R - 4) * C + a] = .3;
            }
            eq.step(.1);
            // C is built from v at the end of the step
            double[] on = new double[N], off = new double[N];
            for (int i = 0; i < N; i++) {
                on[i] = LaminartEquations.pos(eq.vPlus[i]) - LaminartEquations.pos(eq.vMinus[i]);
                off[i] = -on[i];
            }
            double[] want = new double[2 * N], zero = new double[2 * N];
            for (int k = 0; k < 2; k++) for (int i = 0; i < R; i++) for (int j = 0; j < C; j++) {
                for (var mode : new boolean[] {reflect, false}) {
                    double sum = 0;
                    for (int kk : new int[] {k, k + 2}) {
                        double rr = ref(on, 0, eq.doogPos[kk], R, C, i, j, mode), ll = ref(off, 0, eq.doogNeg[kk], R, C, i, j, mode);
                        sum += LaminartEquations.GAMMA * LaminartEquations.pos(rr + ll - Math.abs(rr - ll));
                    }
                    (mode == reflect ? want : zero)[k * N + i * C + j] = sum;
                }
            }
            assertEquals(0, maxDiff(want, eq.v1.c), 1e-12, "reflect " + reflect);
            if (reflect) assertTrue(maxDiff(zero, want) > 1e-4, "the case is not vacuous: " + maxDiff(zero, want) + " max |want| " + maxDiff(want, new double[2 * N]));
        }
    }

    @Test
    void theRetinaAndTheLgnStayZeroBoundary() {
        var in = new double[N];
        for (int i = 0; i < R; i++) for (int j = 0; j < 3; j++) in[i * C + j] = .6; // a bar on the left edge
        var plain = new LaminartEquations(R, C, in, .5, 10, 0, Bin.CENTRE, false, true, Params.PRINTED, Options.OFF);
        var mirror = new LaminartEquations(R, C, in, .5, 10, 0, Bin.CENTRE, false, true, Params.PRINTED, Options.OFF.withReflect(true));
        assertArrayEquals(plain.uPlus, mirror.uPlus, "eqs 1-2: the retina blur");
        assertArrayEquals(plain.uMinus, mirror.uMinus, "eqs 1-2: the retina blur");
        assertTrue(plain.uPlus[10 * C] != 0 || plain.uMinus[10 * C] != 0, "the edge carries signal, so the check sees a difference");
        plain.step(.1);
        mirror.step(.1);
        assertArrayEquals(plain.cellB, mirror.cellB, "eq 7: the LGN's own convolution");
        assertTrue(plain.cellB[10 * C] != 0, "nonzero at the edge");
        assertArrayEquals(plain.vPlus, mirror.vPlus, "eqs 4-5 at the first step");
    }

    // ---------------------------------------------------------------- symmetrised W

    @Test
    void aKernelIsReplacedByTheMeanOfItselfAndItsThreeMirrorImages() {
        var k = new Kernel(3, new double[] {1, 2, 3, 4, 5, 6, 7, 8, 10});
        var s = LaminartEquations.symmetrised(k);
        assertEquals(3, s.n());
        assertArrayEquals(new double[] {5.25, 5, 5.25, 5, 5, 5, 5.25, 5, 5.25}, s.w());
        // an already symmetric kernel is not changed
        assertArrayEquals(s.w(), LaminartEquations.symmetrised(s).w());
    }

    static Map<Long, Double> byCell(Tap[] taps) {
        var m = new HashMap<Long, Double>();
        for (var t : taps) m.put(((long) t.da() << 32) ^ (t.db() & 0xffffffffL), t.w());
        return m;
    }

    static double at(Map<Long, Double> m, int da, int db) {
        return m.getOrDefault(((long) da << 32) ^ (db & 0xffffffffL), 0.);
    }

    @Test
    void everySymmetrisedWKernelEqualsEachOfItsMirrorImagesExactly() {
        var printed = lattice(Options.OFF);
        var sym = lattice(Options.OFF.withSymmetrisedW(true));
        boolean printedIsAsymmetric = false;
        int kernels = 0;
        for (var area : new LaminartEquations.Area[] {sym.v1, sym.v2}) {
            for (var set : new Tap[][][][] {area.wPlus, area.wMinus}) {
                for (int r = 0; r < 2; r++) for (int k = 0; k < 2; k++) {
                    var m = byCell(set[r][k]);
                    kernels++;
                    for (var t : set[r][k]) {
                        assertEquals(t.w(), at(m, t.da(), -t.db()), 0, "left-right");
                        assertEquals(t.w(), at(m, -t.da(), t.db()), 0, "up-down");
                        assertEquals(t.w(), at(m, -t.da(), -t.db()), 0, "both");
                    }
                }
            }
        }
        assertEquals(16, kernels);
        for (var area : new LaminartEquations.Area[] {printed.v1, printed.v2}) {
            for (var set : new Tap[][][][] {area.wPlus, area.wMinus}) {
                for (int r = 0; r < 2; r++) for (int k = 0; k < 2; k++) {
                    var m = byCell(set[r][k]);
                    for (var t : set[r][k]) if (t.w() != at(m, t.da(), -t.db()) || t.w() != at(m, -t.da(), t.db())) printedIsAsymmetric = true;
                }
            }
        }
        assertTrue(printedIsAsymmetric, "the printed W kernels are not mirror-symmetric, so the test sees the switch");
    }

    @Test
    void symmetrisingWKeepsEachKernelsMassAndLeavesHAlone() {
        var printed = lattice(Options.OFF);
        var sym = lattice(Options.OFF.withSymmetrisedW(true));
        for (int r = 0; r < 2; r++) for (int k = 0; k < 2; k++) {
            assertEquals(mass(printed.v1.wPlus[r][k]), mass(sym.v1.wPlus[r][k]), 1e-12);
            assertEquals(mass(printed.v2.wMinus[r][k]), mass(sym.v2.wMinus[r][k]), 1e-12);
        }
        for (int k = 0; k < 2; k++) {
            assertArrayEquals(printed.v1.h[k], sym.v1.h[k]);
            assertArrayEquals(printed.v2.h[k], sym.v2.h[k]);
        }
    }

    static double mass(Tap[] t) {
        double s = 0;
        for (var x : t) s += x.w();
        return s;
    }

    // ---------------------------------------------------------------- Fig 4 padded by 12 columns

    static double at(LaminartStimuli.Input in, int r, int c) { return in.image()[r * in.cols() + c]; }

    @Test
    void thePaddedFig4GridHasTwelveEmptyColumnsBeyondEachEdgeAndTheSameRows() {
        var plain = LaminartStimuli.FIG4.input();
        var padded = LaminartStimuli.FIG4.input(LaminartStimuli.FIG1_PAD, LaminartStimuli.FIG4_COL_PAD);
        assertEquals(12, LaminartStimuli.FIG4_COL_PAD);
        assertEquals(12, padded.rows(), "the pad adds columns only: the row edges remain");
        assertEquals(51 + 24, padded.cols());
        for (int r = 0; r < 12; r++) for (int c = 0; c < padded.cols(); c++) {
            double want = c >= 12 && c < 12 + 51 ? at(plain, r, c - 12) : 0;
            assertEquals(want, at(padded, r, c), 0, "row " + r + " col " + c);
        }
        assertEquals(plain.image().length, LaminartStimuli.FIG4.input(4, 0).image().length);
        assertArrayEquals(plain.image(), LaminartStimuli.FIG4.input(4, 0).image(), "no column pad is the unpadded grid");
    }

    @Test
    void afterRenumberingTheLineOccupiesCells6To43OnRows5And6() {
        var plain = LaminartStimuli.FIG4.input();
        var padded = LaminartStimuli.FIG4.input(LaminartStimuli.FIG1_PAD, 12);
        assertEquals(12, LaminartReadout.fig45Pad(padded.cols()));
        assertEquals(0, LaminartReadout.fig45Pad(plain.cols()));
        Set<Integer> cells = new HashSet<>();
        for (int cell = 1; cell <= 51; cell++) {
            int col = LaminartReadout.fig45Col(cell, 12);
            assertEquals(cell - 1 + 12, col);
            boolean on = at(padded, LaminartReadout.FIG45_ROW, col) > 0;
            assertEquals(on, at(padded, LaminartReadout.FIG45_ROW + 1, col) > 0);
            assertEquals(on, at(plain, LaminartReadout.FIG45_ROW, cell - 1) > 0, "cell " + cell + " keeps its meaning");
            if (on) cells.add(cell);
        }
        assertEquals(38, cells.size());
        assertEquals(6, java.util.Collections.min(cells));
        assertEquals(43, java.util.Collections.max(cells));
        // and the 24 pad columns carry no input anywhere
        for (int r = 0; r < 12; r++) for (int c = 0; c < 12; c++) {
            assertEquals(0, at(padded, r, c));
            assertEquals(0, at(padded, r, padded.cols() - 1 - c));
        }
    }

    @Test
    void theReadoutOfAPaddedLatticeIsTheSame51CellsOfTheUnpaddedOne() {
        var padded = LaminartStimuli.FIG4.input(4, 12);
        // z encodes the cell number of the column in the padded lattice's own numbering: col - 12 + 1
        double[] v = LaminartReadout.read(LaminartStimuli.FIG4, padded.rows(), padded.cols(),
                                          (r, c, k) -> k == 1 ? c - 12 + 1 : -9);
        assertEquals(51, v.length);
        for (int cell = 1; cell <= 51; cell++) assertEquals(cell, v[cell - 1], 0, "cell " + cell);
        // the two line rows are 5 and 6 of the grid, which the pad leaves alone
        v = LaminartReadout.read(LaminartStimuli.FIG4, padded.rows(), padded.cols(), (r, c, k) -> k == 1 ? r : -9);
        assertEquals(5.5, v[0], 0);
        assertEquals(5.5, v[50], 0);
        // the unpadded lattice reads as it did
        var plain = LaminartStimuli.FIG4.input();
        v = LaminartReadout.read(LaminartStimuli.FIG4, plain.rows(), plain.cols(), (r, c, k) -> k == 1 ? c + 1 : -9);
        for (int cell = 1; cell <= 51; cell++) assertEquals(cell, v[cell - 1], 0);
        assertThrows(IllegalArgumentException.class, () -> LaminartReadout.fig45Pad(52));
        assertThrows(IllegalArgumentException.class, () -> LaminartReadout.fig45Pad(50));
    }

    @Test
    void theAttentionCentreMovesWithThePadSoItSitsOnTheLinesLeftEndAsBefore() {
        double peak = .02;
        var plain = LaminartStimuli.FIG4.build(Bin.CENTRE, false, Params.PRINTED, LaminartStimuli.FIG1_PAD, peak, 0, Options.OFF);
        var padded = LaminartStimuli.FIG4.build(Bin.CENTRE, false, Params.PRINTED, LaminartStimuli.FIG1_PAD, peak, 12, Options.OFF);
        assertEquals(12, padded.rows);
        assertEquals(75, padded.cols);
        for (int r = 0; r < 12; r++) for (int c = 0; c < 51; c++) {
            assertEquals(plain.att[r * 51 + c], padded.att[r * 75 + c + 12], 0, "row " + r + " cell " + (c + 1));
        }
        // the largest attention sits on cells 6 and 7 in both, which are the line's left end and the next cell
        for (var eq : new LaminartEquations[] {plain, padded}) {
            int pad = LaminartReadout.fig45Pad(eq.cols);
            double best = 0;
            Set<Integer> cells = new HashSet<>();
            for (int i = 0; i < eq.n; i++) best = Math.max(best, eq.att[i]);
            for (int r = 5; r <= 6; r++) for (int cell = 1; cell <= 51; cell++) {
                if (eq.att[r * eq.cols + LaminartReadout.fig45Col(cell, pad)] == best) cells.add(cell);
            }
            assertEquals(Set.of(6, 7), cells);
        }
        // same stimulus as the plain one on the line
        assertArrayEquals(LaminartStimuli.FIG4.build(Bin.CENTRE, false, Params.PRINTED, 4, peak).att, plain.att);
    }

    @Test
    void onlyFig4TakesAColumnPad() {
        assertThrows(IllegalArgumentException.class, () -> LaminartStimuli.FIG5.input(4, 12));
        assertThrows(IllegalArgumentException.class, () -> LaminartStimuli.FIG3A.input(4, 12));
        assertThrows(IllegalArgumentException.class, () -> LaminartStimuli.FIG1_LOW_ALONE.input(4, 12));
        assertThrows(IllegalArgumentException.class, () -> LaminartStimuli.FIG4.input(4, -1));
    }

    // ---------------------------------------------------------------- blank stimulus

    @Test
    void theBlankStimulusIsZeroEverywhereOnTheFig4Grid() {
        var blank = LaminartStimuli.blankInput(0);
        assertEquals(12, blank.rows());
        assertEquals(51, blank.cols());
        assertEquals(12 * 51, blank.image().length);
        for (double v : blank.image()) assertEquals(0, v, 0);
        var wide = LaminartStimuli.blankInput(12);
        assertEquals(75, wide.cols());
        for (double v : wide.image()) assertEquals(0, v, 0);
    }

    @Test
    void theBlankStimulusRunsWithAttentionAndWithout() {
        var on = LaminartStimuli.buildBlank(Bin.CENTRE, false, Params.PRINTED, .1, 0, Options.OFF);
        var off = LaminartStimuli.buildBlank(Bin.CENTRE, false, Params.PRINTED, 0, 0, Options.OFF);
        var fig4 = LaminartStimuli.FIG4.build(Bin.CENTRE, false, Params.PRINTED, 4, .1);
        assertEquals(12, on.rows);
        assertEquals(51, on.cols);
        for (double v : on.uPlus) assertEquals(0, v, 0);
        for (double v : on.uMinus) assertEquals(0, v, 0);
        assertArrayEquals(fig4.att, on.att, "the attention is Fig 4's: centred at row 5.5, cell 6.5, at the peak given");
        for (double v : off.att) assertEquals(0, v, 0);
        double top = 0;
        for (double v : on.att) top = Math.max(top, v);
        assertTrue(top > .08 && top < .1, "peak " + top);
        for (int s = 0; s < 20; s++) {
            off.step(.1);
            assertEquals(0, off.maxDxDt, 0, "no input and no attention: the state stays at rest");
        }
        for (int s = 0; s < 20; s++) on.step(.1);
        assertTrue(on.maxDxDt > 0, "attention alone drives something");
    }

    // ---------------------------------------------------------------- per-cell rate trace

    static LaminartEquations bar(boolean withV2, Options opts) {
        var in = new double[5 * 7];
        for (int i = 0; i < 5; i++) in[i * 7 + 3] = .6;
        return new LaminartEquations(5, 7, in, .05, 2, 3, Bin.CENTRE, false, withV2, Params.PRINTED, opts);
    }

    @Test
    void theGridMaximumOfTheCellTraceEqualsTheLargestRateTheCopyAlreadyReports() {
        for (boolean withV2 : new boolean[] {true, false}) for (var opts : new Options[] {Options.OFF, Options.OFF.withReflect(true)}) {
            var eq = bar(withV2, opts);
            double spread = 0;
            for (int s = 1; s <= 120; s++) {
                eq.step(.1);
                assertTrue(eq.maxDxDt > 0);
                assertEquals(eq.maxDxDt, eq.cellDxDtMax(), 0, "step " + s);
                double[] trace = eq.cellDxDt();
                assertEquals(35, trace.length);
                double mx = 0, mn = Double.MAX_VALUE;
                for (double v : trace) {
                    mx = Math.max(mx, v);
                    mn = Math.min(mn, v);
                }
                assertEquals(eq.maxDxDt, mx, 0, "the plain maximum of the array is the same number");
                spread = Math.max(spread, mx - mn);
            }
            assertTrue(spread > 0, "the cells differ: the trace is per cell");
        }
    }

    @Test
    void theCellTraceIsTheMaximumOverEveryPopulationOfBothAreasAtThatCell() {
        // all zero but one cell of V1's layer 2/3: rates are nonzero only where H, W, T or the LGN reach from it
        int big = 21;
        int cell = 2 * big + 2;
        var eq = new LaminartEquations(big, big, new double[big * big], 0, 0, 0, Bin.CENTRE, false, true);
        int n = big * big;
        eq.v1.z[n + cell] = .5;
        eq.step(.1);
        double w0 = tapAt(eq.v1.h[1], 0, 0);
        double zRate = Math.abs(LaminartEquations.DELTA_Z * (-.5 + .5 * (w0 * LaminartEquations.bigF(.5))));
        double sRate = LaminartEquations.DELTA_S * (w0 * LaminartEquations.bigF(.5));
        assertEquals(Math.max(zRate, sRate), eq.cellDxDt(2, 2), 1e-14, "the larger of z's and s's rates at the cell");
        assertEquals(0, eq.cellDxDt(big - 1, big - 1), 0, "a cell beyond every kernel's reach");
        assertEquals(0, eq.cellDxDt(big - 1, 2), 0);
        assertEquals(0, eq.cellDxDt(2, big - 1), 0);
        assertTrue(eq.cellDxDt(2, 3) > 0, "and the next cell, which H reaches");
        assertEquals(eq.maxDxDt, eq.cellDxDtMax(), 0);
        // V2 alone: V1 sits at rest, so the trace here is V2's
        var eq2 = new LaminartEquations(big, big, new double[n], 0, 0, 0, Bin.CENTRE, false, true);
        eq2.v2.z[n + cell] = .5;
        eq2.step(.1);
        double h2 = tapAt(eq2.v2.h[1], 0, 0);
        double z2 = Math.abs(LaminartEquations.DELTA_Z * (-.5 + .5 * (h2 * LaminartEquations.bigF(.5))));
        double s2 = LaminartEquations.DELTA_S * (h2 * LaminartEquations.bigF(.5));
        assertEquals(Math.max(z2, s2), eq2.cellDxDt(2, 2), 1e-14);
        assertEquals(eq2.maxDxDt, eq2.cellDxDtMax(), 0);
        // a copy at rest has a trace of zeros, so the trace is of the step and not carried over
        var rest = new LaminartEquations(big, big, new double[n], 0, 0, 0, Bin.CENTRE, false, true);
        rest.step(.1);
        assertEquals(0, rest.cellDxDtMax(), 0);
    }

    @Test
    void aNaNRateMakesTheCellAndTheGridMaximumNaNAsItDoesForTheExistingMaximum() {
        var eq = bar(true, Options.OFF);
        eq.v1.z[2 * 7 + 3] = Double.NaN;
        eq.step(.1);
        assertTrue(Double.isNaN(eq.maxDxDt));
        assertTrue(Double.isNaN(eq.cellDxDtMax()));
        assertTrue(Double.isNaN(eq.cellDxDt(2, 3)));
        assertFalse(Double.isNaN(eq.cellDxDt(0, 0)), "only the cell that holds the NaN");
    }

    @Test
    void theCellTraceDoesNotChangeWhatTheCopyComputes() {
        var a = bar(true, Options.OFF);
        var b = bar(true, Options.OFF);
        for (int s = 0; s < 50; s++) {
            a.step(.1);
            b.step(.1);
            b.cellDxDt(); // reading it is free of side effects
        }
        assertArrayEquals(a.state(), b.state());
        assertEquals(a.maxDxDt, b.maxDxDt, 0);
    }

    // ---------------------------------------------------------------- row-5 perturbation

    @Test
    void thePerturbationChangesExactlyV2sHorizontalZOnRow5Cells6To43ByExactly1em6() {
        for (int pad : new int[] {0, 12}) {
            var base = LaminartStimuli.FIG4.build(Bin.CENTRE, false, Params.PRINTED, 4, .02, pad, Options.OFF);
            var pert = LaminartStimuli.FIG4.build(Bin.CENTRE, false, Params.PRINTED, 4, .02, pad, Options.OFF);
            LaminartReadout.perturbV2Row5(pert, pad);
            int rows = base.rows, cols = base.cols, n = base.n, nk = n * 2;
            double[] a = base.state(), b = pert.state();
            assertEquals(a.length, b.length);
            // state(): vPlus, vMinus, then per area m, z, s, x, y, c, hF; V2's z is the second array of the second area
            int v2z = 2 * n + 7 * nk + nk;
            Set<Integer> expected = new HashSet<>();
            for (int cell = 6; cell <= 43; cell++) expected.add(v2z + 1 * n + 5 * cols + (cell - 1 + pad));
            assertEquals(38, expected.size());
            Set<Integer> changed = new HashSet<>();
            for (int i = 0; i < a.length; i++) {
                if (a[i] != b[i]) {
                    changed.add(i);
                    assertEquals(1e-6, b[i] - a[i], 0, "index " + i);
                }
            }
            assertEquals(expected, changed, "pad " + pad);
            assertEquals(12, rows);
            assertEquals(51 + 2 * pad, cols);
        }
        assertEquals(1e-6, LaminartReadout.PERTURB_DELTA, 0);
        assertEquals(5, LaminartReadout.PERTURB_ROW);
    }

    @Test
    void thePerturbationHookRunsInsideTheSupplierOfAFixedTimeRun() {
        var run = LaminartRun.runAtT(() -> {
            var eq = LaminartStimuli.FIG4.build(Bin.CENTRE, false, Params.PRINTED, 4, .02, 0, Options.OFF);
            LaminartReadout.perturbV2Row5(eq, 0);
            return eq;
        }, LaminartRun.Spec.RDR096, 1);
        assertEquals(LaminartRun.Outcome.READ_AT_T, run.outcome());
        assertEquals(10, run.steps());
        assertEquals(run.eq().maxDxDt, run.eq().cellDxDtMax(), 0);
    }

    @Test
    void addToV2ZTouchesOnlyTheNamedPlaneRowAndColumns() {
        var eq = lattice(Options.OFF);
        var before = eq.state();
        eq.addToV2Z(0, 3, 4, 6, .1);
        var after = eq.state();
        int nk = 2 * N, v2z = 2 * N + 7 * nk + nk;
        int changed = 0;
        for (int i = 0; i < before.length; i++) {
            if (before[i] != after[i]) {
                changed++;
                int rel = i - v2z;
                assertTrue(rel >= 0 && rel < N, "plane 0 of V2's z: " + i);
                assertEquals(3, rel / C);
                assertTrue(rel % C >= 4 && rel % C <= 6);
                assertEquals(.1, after[i] - before[i], 0);
            }
        }
        assertEquals(3, changed);
        assertThrows(IllegalArgumentException.class, () -> eq.addToV2Z(2, 3, 4, 6, 1));
        assertThrows(IllegalArgumentException.class, () -> eq.addToV2Z(0, 20, 4, 6, 1));
        assertThrows(IllegalArgumentException.class, () -> eq.addToV2Z(0, 3, 4, 20, 1));
        assertThrows(IllegalArgumentException.class, () -> eq.addToV2Z(0, 3, 6, 4, 1));
    }
}
