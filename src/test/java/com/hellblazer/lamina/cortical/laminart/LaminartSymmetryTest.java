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
 * <p>The premise. The printed W kernels are not mirror-symmetric (digitized to one grey level, RDR-097 research-4;
 * {@code LaminartAuditKitTest.hKernelsAreMirrorSymmetricAndWKernelsAreNot}), and T's off-diagonal entries differ
 * (.1282 against .1384), so the printed circuit is not mirror-symmetric and a transposition is not even approximately
 * so (the first test below measures the printed circuit's gap). The invariant is therefore of the circuit with W
 * replaced by the mean of itself and its three mirror images, which is what the FP64 copy's {@code symmetrisedW} does;
 * H is symmetric as printed and T does not enter a reflection that keeps each plane. Transposition, which swaps the planes, is not tested for that reason.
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

    /**
     * Control, so the test can see an asymmetry: with the printed W kernels, which are not mirror-symmetric, the same reflected
     * run is far from the mirror image once W has acted. This is the data's asymmetry, not a defect.
     */
    @Test
    void theControlPrintedKernelsAreNotMirrorSymmetric() {
        String[] worst = new String[1];
        double g = reflectionGap(true, 600, false, worst);
        System.out.printf("== LAMINART printed-kernel left-right gap after 600 steps %.2e at %s%n", g, worst[0]);
        assertTrue(g > 1e-3, "the printed kernels' asymmetry shows in the reflected run: " + g);
    }
}
