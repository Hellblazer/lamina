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
        assertEquals(1.0, LaminartOrientations.massScale(2));
    }

    /** The horizontal plane of K is a turn of minus 90 degrees: the two-plane lattice's rot90, an exact permutation of the grid. */
    @Test
    void theHorizontalPlaneIsTheTwoPlaneHorizontalKernelTimesTheMassScale() {
        for (int k : new int[] {12}) { // lamina-82r.1: K is 2 or 12; Step 3 rewrites this for K = 12 without the mass scale
            var many = LaminartOrientations.kernels(TWO, k);
            double s = LaminartOrientations.massScale(k);
            int h = k / 2;
            for (int dr = -TWO.wRadius(); dr <= TWO.wRadius(); dr++) {
                for (int dc = -TWO.wRadius(); dc <= TWO.wRadius(); dc++) {
                    // source vertical or horizontal, target horizontal: the same two-plane entries (0 to 1 cross, 1 to 1 same)
                    assertEquals(s * TWO.wPlus().at(1, 1, dr, dc), many.wPlus().at(h, h, dr, dc), 1e-12, "W+ same " + k);
                    assertEquals(s * TWO.wPlus().at(0, 1, dr, dc), many.wPlus().at(0, h, dr, dc), 1e-12, "W+ cross " + k);
                    assertEquals(s * TWO.wMinus().at(1, 1, dr, dc), many.wMinus().at(h, h, dr, dc), 1e-12, "W- same " + k);
                    // target vertical: unturned
                    assertEquals(s * TWO.wPlus().at(0, 0, dr, dc), many.wPlus().at(0, 0, dr, dc), 1e-12, "W+ vertical " + k);
                    assertEquals(s * TWO.wPlus().at(1, 0, dr, dc), many.wPlus().at(h, 0, dr, dc), 1e-12, "W+ vertical cross " + k);
                }
            }
            for (int dr = -TWO.hRadius(); dr <= TWO.hRadius(); dr++) {
                for (int dc = -TWO.hRadius(); dc <= TWO.hRadius(); dc++) {
                    assertEquals(TWO.h().at(0, 0, dr, dc), many.h().at(0, 0, dr, dc), 1e-12, "H vertical " + k);
                }
            }
        }
    }

    /** Every target receives the two-plane circuit's total weight from a uniform source activity, in W+, W- and T. */
    @Test
    void aTargetReceivesTheTwoPlaneMass() {
        for (int k : new int[] {12}) { // lamina-82r.1: the K = 4 and K = 6 cases are gone with the K guard; Step 3 rewrites this for K = 12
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
