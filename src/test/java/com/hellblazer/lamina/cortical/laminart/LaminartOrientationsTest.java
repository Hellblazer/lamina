// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** lamina-jho: K orientation planes. K = 2 is the print; K > 2 is {@link LaminartOrientations}. */
class LaminartOrientationsTest {

    static final LaminartKernels TWO = LaminartGateRuns.kernels(Bin.CENTRE, false);

    @Test
    void twoPlanesAreThePrintUnchanged() {
        assertSame(TWO, LaminartOrientations.kernels(TWO, 2));
        assertSame(LaminartCircuit.T_PLUS, LaminartOrientations.tMatrix(LaminartCircuit.T_PLUS, 2));
    }

    static final double[][] WV = LaminartOrientations.crossProfile(12, .84), WM = LaminartOrientations.crossProfile(12, 2.5);

    /**
     * The horizontal plane of K = 12 is a turn of minus 90 degrees: the two-plane lattice's rot90, an exact permutation of the grid.
     * RDR-101: the same plane is the printed same kernel (A.19's diagonal, no 2/K), the other planes the printed cross kernel times w_v.
     */
    @Test
    void theHorizontalPlaneIsTheTwoPlaneHorizontalKernelAndTheVerticalIsUnturned() {
        var many = LaminartOrientations.kernels(TWO, 12);
        int h = 6;
        for (int dr = -TWO.wRadius(); dr <= TWO.wRadius(); dr++) {
            for (int dc = -TWO.wRadius(); dc <= TWO.wRadius(); dc++) {
                assertEquals(TWO.wPlus().at(1, 1, dr, dc), many.wPlus().at(h, h, dr, dc), 1e-7, "W+ same, target horizontal");
                assertEquals(TWO.wMinus().at(1, 1, dr, dc), many.wMinus().at(h, h, dr, dc), 1e-7, "W- same, target horizontal");
                assertEquals(TWO.wPlus().at(0, 0, dr, dc), many.wPlus().at(0, 0, dr, dc), 1e-7, "W+ same, target vertical");
                for (int r = 0; r < 12; r++) {
                    if (r != h) assertEquals(WV[r][h] * TWO.wPlus().at(0, 1, dr, dc), many.wPlus().at(r, h, dr, dc), 1e-7, "W+ cross to horizontal from " + r);
                    if (r != 0) assertEquals(WV[r][0] * TWO.wPlus().at(1, 0, dr, dc), many.wPlus().at(r, 0, dr, dc), 1e-7, "W+ cross to vertical from " + r);
                }
            }
        }
        for (int dr = -TWO.hRadius(); dr <= TWO.hRadius(); dr++) {
            for (int dc = -TWO.hRadius(); dc <= TWO.hRadius(); dc++) {
                assertEquals(TWO.h().at(0, 0, dr, dc), many.h().at(0, 0, dr, dc), 1e-12, "H vertical");
            }
        }
    }

    /** RDR-101 Step 3, eqs 17-19 (W+, W-) and eqs 20-21 (T+, T-): at every target plane the same-plane entry is the printed one, turned or interpolated. */
    @Test
    void theSamePlaneIsThePrintedSameOrientationValueAtEveryTarget() {
        var many = LaminartOrientations.kernels(TWO, 12);
        for (int t = 0; t < 12; t++) {
            double[] wp = LaminartOrientations.turned(TWO.wPlus(), TWO.wRadius(), 0, t, 12), wm = LaminartOrientations.turned(TWO.wMinus(), TWO.wRadius(), 0, t, 12);
            int n = 2 * TWO.wRadius() + 1;
            for (int dr = -TWO.wRadius(); dr <= TWO.wRadius(); dr++) {
                for (int dc = -TWO.wRadius(); dc <= TWO.wRadius(); dc++) {
                    int i = n * (dr + TWO.wRadius()) + dc + TWO.wRadius();
                    assertEquals(wp[i], many.wPlus().at(t, t, dr, dc), 0, "W+ same, target " + t);
                    assertEquals(wm[i], many.wMinus().at(t, t, dr, dc), 0, "W- same, target " + t);
                }
            }
            // the turn keeps the printed mass: the same plane carries the full printed same mass, not 2/K of it
            assertEquals(mass(TWO.wPlus(), 0, 0, TWO.wRadius()), mass(many.wPlus(), t, t, TWO.wRadius()), 1e-6 * mass(TWO.wPlus(), 0, 0, TWO.wRadius()), "W+ same mass " + t);
            assertEquals(mass(TWO.wMinus(), 0, 0, TWO.wRadius()), mass(many.wMinus(), t, t, TWO.wRadius()), 1e-6 * Math.abs(mass(TWO.wMinus(), 0, 0, TWO.wRadius())), "W- same mass " + t);
            double c = Math.cos(Math.toRadians(180. * t / 12)), v = c * c;
            for (float[][] t2 : new float[][][] {LaminartCircuit.T_PLUS, LaminartCircuit.T_MINUS}) {
                var tk = LaminartOrientations.tMatrix(t2, 12);
                assertEquals((float) (v * t2[0][0] + (1 - v) * t2[1][1]), tk[t][t], 1e-6, "T same (interpolated printed diagonal), target " + t);
            }
        }
    }

    /** The other planes together carry the printed cross mass, W+ and W- (eqs 17-19) and T+ and T- (eqs 20-21), to 1e-6. */
    @Test
    void theCrossWeightsOverOtherPlanesSumToThePrintedCrossMass() {
        var many = LaminartOrientations.kernels(TWO, 12);
        double cp = mass(TWO.wPlus(), 1, 0, TWO.wRadius()), cm = mass(TWO.wMinus(), 1, 0, TWO.wRadius());
        assertEquals(cp, mass(TWO.wPlus(), 0, 1, TWO.wRadius()), 1e-9 * cp, "the printed cross kernels have one mass");
        for (int t = 0; t < 12; t++) {
            double sp = 0, sm = 0;
            for (int r = 0; r < 12; r++) {
                if (r == t) continue;
                sp += mass(many.wPlus(), r, t, TWO.wRadius());
                sm += mass(many.wMinus(), r, t, TWO.wRadius());
            }
            assertEquals(cp, sp, 1e-6 * cp, "W+ cross mass, target " + t);
            assertEquals(cm, sm, 1e-6 * Math.abs(cm), "W- cross mass, target " + t);
        }
        for (float[][] t2 : new float[][][] {LaminartCircuit.T_PLUS, LaminartCircuit.T_MINUS}) {
            var tk = LaminartOrientations.tMatrix(t2, 12);
            for (int t = 0; t < 12; t++) {
                double c = Math.cos(Math.toRadians(180. * t / 12)), v = c * c;
                double off = v * t2[1][0] + (1 - v) * t2[0][1], sum = 0;
                for (int r = 0; r < 12; r++) if (r != t) sum += tk[r][t];
                assertEquals(off, sum, 1e-6 * off, "T cross mass, target " + t);
            }
        }
    }

    /** A.19's profile: sums to 1 over the other planes, zero diagonal, peak at the perpendicular, symmetric, shift-invariant. */
    @Test
    void theCrossProfileIsA19sPerpendicularPeakedWeight() {
        for (double omega : new double[] {.84, 2.5}) {
            var w = LaminartOrientations.crossProfile(12, omega);
            for (int t = 0; t < 12; t++) {
                double sum = 0;
                int arg = -1;
                for (int r = 0; r < 12; r++) {
                    sum += w[r][t];
                    if (arg < 0 || w[r][t] > w[arg][t]) arg = r;
                    assertEquals(w[t][r], w[r][t], 1e-15, "symmetric");
                    assertEquals(w[(r + 1) % 12][(t + 1) % 12], w[r][t], 1e-15, "shift invariant");
                }
                assertEquals(1.0, sum, 1e-12, "omega " + omega + " target " + t);
                assertEquals(0.0, w[t][t], 0, "diagonal");
                assertEquals((t + 6) % 12, arg, "peak at the perpendicular plane, omega " + omega);
            }
        }
        // A.19: exp(-(K/2 - d)^2 / (2 omega^2)) before normalising; the ratio of two entries is checkable by hand
        var w = LaminartOrientations.crossProfile(12, .84);
        assertEquals(Math.exp(-(1.0) / (2 * .84 * .84)), w[5][0] / w[6][0], 1e-12, "d = 5 against d = 6");
        assertEquals(Math.exp(-(1.0) / (2 * .84 * .84)), w[7][0] / w[6][0], 1e-12, "the circular distance: plane 7 is d = 5 from plane 0");
    }

    /** Every target receives the two-plane circuit's total weight from a uniform source activity, in W+, W- and T: the same plane's printed mass and the other planes' printed cross mass, with no 2/K factor. */
    @Test
    void aTargetReceivesTheTwoPlaneMass() {
        for (int k : new int[] {12}) {
            var many = LaminartOrientations.kernels(TWO, k);
            for (int t = 0; t < k; t++) {
                double wp = 0, wm = 0;
                for (int r = 0; r < k; r++) wp += mass(many.wPlus(), r, t, TWO.wRadius());
                for (int r = 0; r < k; r++) wm += mass(many.wMinus(), r, t, TWO.wRadius());
                double wp2 = mass(TWO.wPlus(), 0, 0, TWO.wRadius()) + mass(TWO.wPlus(), 1, 0, TWO.wRadius());
                double wm2 = mass(TWO.wMinus(), 0, 0, TWO.wRadius()) + mass(TWO.wMinus(), 1, 0, TWO.wRadius());
                double tol = 1e-9; // a turned kernel is rescaled to the unturned one's mass
                assertEquals(wp2, wp, tol * wp2, "W+ mass, K " + k + " target " + t);
                assertEquals(wm2, wm, tol * wm2, "W- mass, K " + k + " target " + t);
            }
            double h0 = mass(TWO.h(), 0, 0, TWO.hRadius());
            for (int t = 0; t < k; t++) {
                double ht = mass(many.h(), t, t, TWO.hRadius());
                assertEquals(h0, ht, 1e-9 * h0, "H mass (a one-pixel line turned), K " + k + " plane " + t);
            }
            var tp = LaminartOrientations.tMatrix(LaminartCircuit.T_PLUS, k);
            for (int t = 0; t < k; t++) {
                double sum = 0;
                for (int r = 0; r < k; r++) sum += tp[r][t];
                // vertical target: .9032 + .1384, horizontal target: .8443 + .1282, between them in between
                double v = Math.cos(Math.toRadians(180. * t / k - (t >= k / 2 ? 180 : 0)));
                v *= v;
                double want = v * (.9032 + .1384) + (1 - v) * (.8443 + .1282);
                assertEquals(want, sum, 1e-5, "T+ mass, K " + k + " target " + t);
                assertTrue(tp[t][t] > tp[(t + k / 2) % k][t], "same orientation above the perpendicular, target " + t);
            }
        }
    }

    private static double mass(LaminartLattice.OrientedWeight w, int r, int k, int radius) {
        double sum = 0;
        for (int dr = -radius; dr <= radius; dr++) for (int dc = -radius; dc <= radius; dc++) sum += w.at(r, k, dr, dc);
        return sum;
    }

    /** A kernel turned by 60 degrees and back by the symmetric plane is its reflection: plane k and plane K-k mirror across the column axis. */
    @Test
    void planesAtMinusAnglesMirrorEachOther() {
        var many = LaminartOrientations.kernels(TWO, 12);
        // H of plane 2 (30 degrees from vertical) and plane 10 (minus 30): equal up to the digitized kernel's own asymmetry
        double a = 0, d = 0;
        for (int dr = -8; dr <= 8; dr++) for (int dc = -8; dc <= 8; dc++) {
            a += many.h().at(2, 2, dr, dc);
            d += Math.abs(many.h().at(2, 2, dr, dc) - many.h().at(10, 10, dr, -dc));
        }
        assertTrue(d < .1 * a, "the plane at +30 mirrors the plane at -30: |diff| " + d + " of " + a);
    }

    @Test
    void theSettingNamesItsPlanesAndRefusesWhatTheCopyCannotRun() {
        assertEquals(2, LaminartCapability.parse("x:wp=.5").orientations());
        assertEquals(12, LaminartCapability.parse("x:wp=.5,K=12").orientations());
        assertEquals(-1, LaminartCapability.Setting.PRINT.toString().indexOf("orientations"), "a two-plane setting prints as before");
        assertThrows(IllegalArgumentException.class, () -> LaminartCapability.parse("x:K=3"));
        assertThrows(IllegalArgumentException.class, () -> LaminartCapability.parse("x:K=0"));
        var s12 = LaminartCapability.parse("x:K=12");
        assertThrows(IllegalArgumentException.class, () -> s12.build(LaminartCapability.Scene.Raster.blank(4, 4), 0, 0, 0));
        assertEquals(LaminartCircuit.Options.PRINT, LaminartCapabilityKit.options(s12)); // K is not an Options lever
    }

    /** A horizontal line drives the horizontal plane (K/2) of V1 above every other plane; a vertical one drives plane 0. */
    @Test
    void aLineDrivesItsOwnPlane() {
        for (int k : new int[] {12}) { // lamina-82r.1: K is 2 or 12
            var lat = new LaminartLattice(14, 14, k);
            var v2 = LaminartGateRuns.kernels(Bin.CENTRE, true);
            var circ = new LaminartCircuit(lat, 1, LaminartOrientations.kernels(TWO, k), LaminartOrientations.kernels(v2, k));
            float[] im = new float[14 * 14];
            for (int c = 2; c < 12; c++) im[6 * 14 + c] = im[7 * 14 + c] = .3f;
            circ.stimulus(im, 0, 0f, 0f, 0f);
            for (int i = 0; i < 300; i++) circ.step(.1f);
            int z = circ.stateOffsets()[3];
            StringBuilder sb = new StringBuilder("K " + k + " centre-cell z by plane:");
            double[] centre = new double[k];
            for (int p = 0; p < k; p++) {
                centre[p] = circ.v1().state()[z + lat.index(6, 7, p)];
                assertTrue(Double.isFinite(centre[p]));
                sb.append(String.format(" %.4f", centre[p]));
            }
            System.out.println(sb);
            for (int p = 0; p < k; p++) if (p != k / 2) assertTrue(centre[k / 2] > centre[p], sb.toString());
        }
    }

    /** RDR-101 Step 1: only the print's K = 2 and the K = 12 of this RDR are built; any other K throws, in every constructor path. */
    @Test
    void anyKButTwoAndTwelveIsRefused() {
        for (int k : new int[] {0, 1, 3, 4, 6, 8, 24}) {
            assertThrows(IllegalArgumentException.class, () -> LaminartOrientations.kernels(TWO, k), "kernels, K " + k);
            assertThrows(IllegalArgumentException.class, () -> LaminartOrientations.tMatrix(LaminartCircuit.T_PLUS, k), "tMatrix, K " + k);
        }
        var v2 = LaminartGateRuns.kernels(Bin.CENTRE, true);
        for (int k : new int[] {4, 6}) {
            assertThrows(IllegalArgumentException.class, () -> new LaminartCircuit(new LaminartLattice(8, 8, k), 1, TWO, v2), "circuit, K " + k);
        }
        assertEquals(TWO.wRadius(), LaminartOrientations.kernels(TWO, 12).wRadius()); // K = 12 is built
        assertEquals(12, LaminartOrientations.tMatrix(LaminartCircuit.T_PLUS, 12).length);
    }
}
