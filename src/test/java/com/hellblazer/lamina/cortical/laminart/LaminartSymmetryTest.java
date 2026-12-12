// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Invariant: a display reflected left to right, or top to bottom, gives the reflected state. The two orientation
 * planes of K = 2 are the vertical and the horizontal, and a reflection about a vertical or a horizontal axis leaves
 * each plane in place; so the state of the reflected run at the reflected cell of the same plane equals the original's,
 * in every population of V1 and V2 (the LGN, the simple cells, layers 6, 4 and 2/3, the interneurons), attention
 * reflected with the display.
 *
 * <p>Why a defect breaks it: anything that treats left from right or up from down differently: a kernel clipped
 * at one border and not the other, a source-minus-target offset taken with the wrong sign for a kernel that is not
 * even, a row layout that mis-orders a border cell's taps, an attention peak or retina offset by a fraction of a
 * cell. A test that reads one stimulus's readout against a pinned value takes the defect with it: the pin is the
 * defect's own output.
 *
 * <p>The premise (lamina-8p5). The printed W kernels are not mirror-symmetric and T's off-diagonal entries differ
 * (.1282 against .1384), so the printed circuit is not mirror-symmetric and a transposition is not even approximately
 * so. This is a property of the print, not of the digitization: the figures are 13 x 13 indexed rasters read losslessly,
 * a symmetric matrix quantises to symmetric levels (the H kernels do, in every one of their pairs), and the W kernels'
 * mirror pairs differ by one grey level in 12 to 35 of 78 pairs, in a pattern the W+ and W- figures share
 * ({@code docs/laminart/audit/w-kernel-asymmetry.py}); the kernels are self-organised (Grossberg and Williamson 2000),
 * so the print has no reason to be exactly symmetric. The values stay as printed. The invariant is therefore of the
 * circuit with W replaced by the mean of itself and its three mirror images, which is what the FP64 copy's
 * {@code symmetrisedW} does: it separates the code from the data. H is symmetric as printed and T does not enter a
 * reflection that keeps each plane. Transposition, which swaps the planes, is not tested for that reason.
 *
 * <p>The shipped kernels are tested for what they are: asymmetric by at most one grey level (the first test of the
 * printed circuit), and with a left-right gap that is exactly proportional to that asymmetry (the second), so the whole
 * of the printed circuit's gap is the data's and none is amplified by the code.
 *
 * <p>Tolerance: the reflected run sums in another order; measured worst gap over 10,000 steps (t = 1000) is 7e-7 and
 * does not grow, the bound is 1e-5.
 */
class LaminartSymmetryTest {

    static final int ROWS = 6, COLS = 7;
    static final float DT = .1f;
    static final double BOUND = 1e-5;

    /** A vertical bar, a horizontal bar off its end, and a dim dot: no reflection maps it to itself. */
    static float[] image() {
        float[] im = new float[ROWS * COLS];
        for (int r = 1; r <= 4; r++) im[r * COLS + 2] = .8f;
        for (int c = 3; c <= 5; c++) im[4 * COLS + c] = .8f;
        im[1 * COLS + 5] = .4f;
        return im;
    }

    static LaminartKernels symmetrised(LaminartKernels k) {
        LaminartLattice.OrientedWeight[] w = {k.wPlus(), k.wMinus()}, out = new LaminartLattice.OrientedWeight[2];
        for (int i = 0; i < 2; i++) {
            final var o = w[i];
            out[i] = (r, kk, dr, dc) -> (o.at(r, kk, dr, dc) + o.at(r, kk, -dr, dc) + o.at(r, kk, dr, -dc)
                                         + o.at(r, kk, -dr, -dc)) / 4;
        }
        return new LaminartKernels(k.wRadius(), out[0], out[1], k.hRadius(), k.h());
    }

    static LaminartCircuit run(float[] im, float peak, float attRow, float attCol, int steps, boolean symmetric) {
        var k1 = LaminartGateRuns.kernels(Bin.CENTRE, false);
        var k2 = LaminartGateRuns.kernels(Bin.CENTRE, true);
        if (symmetric) {
            k1 = symmetrised(k1);
            k2 = symmetrised(k2);
        }
        var circ = new LaminartCircuit(new LaminartLattice(ROWS, COLS, 2), 1, k1, k2);
        circ.stimulus(im, 0, peak, attRow, attCol);
        for (int s = 0; s < steps; s++) {
            circ.step(DT);
        }
        return circ;
    }

    private record Population(String name, boolean oriented, float[] state, int offset) {}

    private static List<Population> populations(LaminartCircuit c) {
        List<Population> out = new ArrayList<>();
        int[] s1 = c.stateOffsets(), s2 = c.v2StateOffsets();
        String[] n1 = {"v+", "v-", "m", "z", "s", "x", "y", "C"}, n2 = {"m2", "z2", "s2", "x2", "y2"};
        for (int i = 0; i < s1.length; i++) {
            out.add(new Population(n1[i], i >= 2, c.v1().state(), s1[i]));
        }
        for (int i = 0; i < s2.length; i++) {
            out.add(new Population(n2[i], true, c.v2().state(), s2[i]));
        }
        return out;
    }

    /** The largest |a at (r, c, k) - b at the reflected cell|; {@code worst} receives the population and cell. */
    static double gap(LaminartCircuit a, LaminartCircuit b, boolean flipColumns, String[] worst) {
        var lat = new LaminartLattice(ROWS, COLS, 2);
        double max = 0;
        var pa = populations(a);
        var pb = populations(b);
        for (int v = 0; v < pa.size(); v++) {
            for (int k = 0; k < (pa.get(v).oriented() ? 2 : 1); k++) {
                for (int r = 0; r < ROWS; r++) {
                    for (int c = 0; c < COLS; c++) {
                        int rr = flipColumns ? r : ROWS - 1 - r, cc = flipColumns ? COLS - 1 - c : c;
                        boolean o = pa.get(v).oriented();
                        int ia = o ? lat.index(r, c, k) : lat.planeIndex(r, c), ib = o ? lat.index(rr, cc, k) : lat.planeIndex(rr, cc);
                        double d = Math.abs(pa.get(v).state()[pa.get(v).offset() + ia] - pb.get(v).state()[pb.get(v).offset() + ib]);
                        if (d > max) {
                            max = d;
                            worst[0] = pa.get(v).name() + " plane " + k + " cell (" + r + ", " + c + ")";
                        }
                    }
                }
            }
        }
        return max;
    }

    static float[] reflected(float[] im, boolean flipColumns) {
        float[] out = new float[im.length];
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                out[flipColumns ? r * COLS + COLS - 1 - c : (ROWS - 1 - r) * COLS + c] = im[r * COLS + c];
            }
        }
        return out;
    }

    private static double reflectionGap(boolean flipColumns, int steps, boolean symmetric, String[] worst) {
        float peak = .3f, row = 2f, col = 3.5f;
        var a = run(image(), peak, row, col, steps, symmetric);
        var b = run(reflected(image(), flipColumns), peak, flipColumns ? row : ROWS - 1 - row,
                    flipColumns ? COLS - 1 - col : col, steps, symmetric);
        return gap(a, b, flipColumns, worst);
    }

    private static void check(boolean flipColumns) {
        String[] worst = new String[1];
        double largest = 0;
        for (int steps : new int[] {1, 10, 60, 600, 3000}) {
            double g = reflectionGap(flipColumns, steps, true, worst);
            largest = Math.max(largest, g);
            assertTrue(g <= BOUND, (flipColumns ? "left-right" : "top-bottom") + " reflection after " + steps + " steps: gap " + g
                                   + " at " + worst[0]);
        }
        System.out.printf("== LAMINART %s reflection: worst gap %.2e%n", flipColumns ? "left-right" : "top-bottom", largest);
    }

    @Test
    void aLeftRightReflectedDisplayGivesTheReflectedStateInEveryPopulation() {
        check(true);
    }

    @Test
    void aTopBottomReflectedDisplayGivesTheReflectedStateInEveryPopulation() {
        check(false);
    }

    /** W with the asymmetric part of each kernel scaled by {@code lambda}: 0 is the symmetrised kernel, 1 the printed. */
    static LaminartKernels blended(LaminartKernels k, double lambda) {
        var s = symmetrised(k);
        LaminartLattice.OrientedWeight[] p = {k.wPlus(), k.wMinus()}, q = {s.wPlus(), s.wMinus()},
                out = new LaminartLattice.OrientedWeight[2];
        for (int i = 0; i < 2; i++) {
            final var printed = p[i];
            final var mean = q[i];
            out[i] = (r, kk, dr, dc) -> (float) (mean.at(r, kk, dr, dc)
                                                 + lambda * (printed.at(r, kk, dr, dc) - mean.at(r, kk, dr, dc)));
        }
        return new LaminartKernels(k.wRadius(), out[0], out[1], k.hRadius(), k.h());
    }

    private static double blendedGap(double lambda, int steps) {
        float peak = .3f, row = 2f, col = 3.5f;
        var k1 = blended(LaminartGateRuns.kernels(Bin.CENTRE, false), lambda);
        var k2 = blended(LaminartGateRuns.kernels(Bin.CENTRE, true), lambda);
        var runs = new LaminartCircuit[2];
        for (int m = 0; m < 2; m++) {
            runs[m] = new LaminartCircuit(new LaminartLattice(ROWS, COLS, 2), 1, k1, k2);
            runs[m].stimulus(m == 0 ? image() : reflected(image(), true), 0, peak, row, m == 0 ? col : COLS - 1 - col);
            for (int s = 0; s < steps; s++) {
                runs[m].step(DT);
            }
        }
        return gap(runs[0], runs[1], true, new String[1]);
    }

    /**
     * The printed kernels' mirror asymmetry, as the kit reads them (CENTRE: 0 for grey level 0, else the bin's centre): the
     * largest difference between mirror pairs is one grey level's step (colormap gray(64) over 0 to .6 for W+ and 0 to 4
     * for W-; measured 1.00 for both), and it is not zero.
     */
    @Test
    void thePrintedWKernelsAreAsymmetricByAtMostOneGreyLevel() {
        var k = LaminartGateRuns.kernels(Bin.CENTRE, false);
        int n = k.wRadius();
        var w = new LaminartLattice.OrientedWeight[] {k.wPlus(), k.wMinus()};
        double[] step = {.6 / 64, 4. / 64};
        for (int i = 0; i < 2; i++) {
            double worst = 0;
            for (int r = 0; r < 2; r++) {
                for (int kk = 0; kk < 2; kk++) {
                    for (int dr = -n; dr <= n; dr++) {
                        for (int dc = -n; dc <= n; dc++) {
                            worst = Math.max(worst, Math.abs(w[i].at(r, kk, dr, dc) - w[i].at(r, kk, dr, -dc)));
                            worst = Math.max(worst, Math.abs(w[i].at(r, kk, dr, dc) - w[i].at(r, kk, -dr, dc)));
                        }
                    }
                }
            }
            System.out.printf("== LAMINART %s largest mirror-pair difference %.5f = %.2f grey levels%n", i == 0 ? "W+" : "W-",
                              worst, worst / step[i]);
            assertTrue(worst > .5 * step[i], "the print's W is not mirror-symmetric: " + worst);
            assertTrue(worst <= step[i] * (1 + 1e-6), "no mirror pair differs by more than one grey level: " + worst);
        }
    }

    /**
     * The printed circuit's left-right gap after 600 steps is the kernel asymmetry's linear response: with the asymmetric
     * part of W scaled by lambda the gap doubles when lambda does (measured 2.145e-3, 4.290e-3, 8.579e-3, 1.716e-2 at lambda .125 to
     * 1), and it is at the rounding floor at 0. A code asymmetry would show at lambda 0, an amplification as a gap that grows
     * faster than lambda.
     */
    @Test
    void theGapOfThePrintedCircuitIsLinearInTheKernelAsymmetry() {
        double g0 = blendedGap(0, 600), g25 = blendedGap(.25, 600), g50 = blendedGap(.5, 600), g100 = blendedGap(1, 600);
        System.out.printf("== LAMINART left-right gap after 600 steps by lambda 0, .25, .5, 1: %.2e %.2e %.2e %.2e%n", g0, g25, g50, g100);
        assertTrue(g0 <= BOUND, "symmetrised kernels: " + g0);
        assertTrue(g100 > 1e-3, "the printed kernels' asymmetry shows in the reflected run: " + g100);
        assertTrue(Math.abs(g100 / g50 - 2) < .1, "gap(1) / gap(.5) = " + g100 / g50);
        assertTrue(Math.abs(g50 / g25 - 2) < .1, "gap(.5) / gap(.25) = " + g50 / g25);
    }
}
