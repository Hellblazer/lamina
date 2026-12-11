// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-101 Step 4: H at K = 12, {@link LaminartOrientations#bipole}. Each test names the term it checks: h(d) is the centre column
 * of R&G 2001 Fig 8 (the kernel files; the value rule is {@link LaminartData}'s, (e + 0.5) cmax / 64, 0 for e = 0), c is
 * Ross, Grossberg and Mingolla 2000 eq 26 (RGM) as RDR-101 reads it, and the circuit's sum is eq 20's sum H F(z).
 */
class LaminartBipoleTest {

    static double[] radial(boolean v2) {
        var two = LaminartGateRuns.kernels(Bin.CENTRE, v2);
        double[] r = new double[two.hRadius() + 1];
        for (int d = 0; d < r.length; d++) r[d] = two.h().at(0, 0, d, 0);
        return r;
    }

    /** The plane of an edge at {@code deg} degrees from the column axis towards the row axis (plane 0 is a vertical edge). */
    static int plane(double deg) { return Rdr101Support.plane(deg); }

    @Test
    void onAxisSamePlaneTapsAreThePrintedRadialProfile() {
        for (boolean v2 : new boolean[] {false, true}) {
            double[] radial = radial(v2);
            var h = LaminartOrientations.bipole(radial, 12);
            int last = 0;
            for (int d = 0; d < radial.length; d++) {
                if (radial[d] > 0) last = d;
                // plane 0 is a vertical edge: its axis is the row axis; plane 6 is horizontal: the column axis (h(d), eq 20's radial factor)
                assertEquals(radial[d], h.at(0, 0, d, 0), 1e-12, "plane 0, d " + d + (v2 ? " V2" : " V1"));
                assertEquals(radial[d], h.at(0, 0, -d, 0), 1e-12);
                assertEquals(radial[d], h.at(6, 6, 0, d), 1e-12, "plane 6, d " + d);
            }
            assertEquals(v2 ? 9 : 7, last, "the last nonzero entry of the radial profile");
            assertEquals((v2 ? 62 : 60) + .5, radial[0] * 64 / (v2 ? .6503 : .9005), 1e-9, "the value rule at d = 0");
        }
    }

    @Test
    void theKernelIsSymmetricUnderTheHalfTurnAndTheMirrorAboutTheTargetsAxis() {
        double[] radial = radial(true);
        var h = LaminartOrientations.bipole(radial, 12);
        int rad = radial.length;
        for (int t = 0; t < 12; t++) {
            for (int r = 0; r < 12; r++) {
                for (int dr = -rad; dr <= rad; dr++) {
                    for (int dc = -rad; dc <= rad; dc++) {
                        // RGM eq 26 with the internal sgn(m) dropped (A3): (m, n) -> (-m, -n) leaves c unchanged
                        assertEquals(h.at(r, t, dr, dc), h.at(r, t, -dr, -dc), 1e-12, "half turn " + r + " " + t);
                    }
                }
            }
        }
        // mirror about the target's axis: the lattice maps onto itself for axes along a row (plane 6), a column (plane 0) or a diagonal (3, 9);
        // the source plane turns to its mirror image, 2 t - r
        for (int t : new int[] {0, 3, 6, 9}) {
            for (int r = 0; r < 12; r++) {
                int rm = Math.floorMod(2 * t - r, 12);
                for (int dr = -rad; dr <= rad; dr++) {
                    for (int dc = -rad; dc <= rad; dc++) {
                        int mr, mc; // the displacement reflected across the target's axis (row, column coordinates)
                        switch (t) {
                            case 0 -> { mr = dr; mc = -dc; } // vertical axis
                            case 6 -> { mr = -dr; mc = dc; } // horizontal axis
                            case 3 -> { mr = -dc; mc = -dr; } // the edge along (-1, 1) in (column, row)
                            default -> { mr = dc; mc = dr; } // plane 9: the edge along (1, 1)
                        }
                        assertEquals(h.at(r, t, dr, dc), h.at(rm, t, mr, mc), 1e-12, "mirror, target " + t + " source " + r);
                    }
                }
            }
        }
    }

    @Test
    void aPlaneAtPlusAMirrorsThePlaneAtMinusA() {
        double[] radial = radial(true);
        var h = LaminartOrientations.bipole(radial, 12);
        int rad = radial.length;
        for (int a = 1; a < 6; a++) {
            for (int r = 0; r < 12; r++) {
                for (int dr = -rad; dr <= rad; dr++) {
                    for (int dc = -rad; dc <= rad; dc++) {
                        // a reflection of the columns takes the plane at angle a to the plane at -a
                        assertEquals(h.at(r, a, dr, dc), h.at((12 - r) % 12, 12 - a, dr, -dc), 1e-12, "plane " + a + " against " + (12 - a) + " source " + r);
                    }
                }
            }
        }
    }

    /**
     * The H support from a straight collinear line of the target plane's own sources, through the target along its edge direction, the
     * lattice cells within half a cell of the line, target cell included, within H's reach: equal across all twelve planes to 1e-6, per
     * area (the rescale of RDR-101 Step 4). The line is built here from the geometry, not from the production helper. The factors and
     * every plane's masses are reported.
     */
    @Test
    void aCollinearLineOfOwnPlaneSourcesSupportsEveryPlaneEquallyAndTheFactorsAndMassesAreReported() {
        for (boolean v2 : new boolean[] {false, true}) {
            double[] radial = radial(v2);
            var h = LaminartOrientations.bipole(radial, 12);
            double[] scale = LaminartOrientations.bipoleScales(LaminartOrientations.bipoleTable(radial, 12), radial.length, 12);
            double[] line = new double[12], same = new double[12], all = new double[12];
            int rad = radial.length, cellsOnAxis = 0;
            for (int t = 0; t < 12; t++) {
                double ex = Math.cos(Math.PI * t / 12 + Math.PI / 2), ey = Math.sin(Math.PI * t / 12 + Math.PI / 2); // edge direction as (column, row)
                int cells = 0;
                for (int r = 0; r < 12; r++) {
                    for (int dr = -rad; dr <= rad; dr++) {
                        for (int dc = -rad; dc <= rad; dc++) {
                            double w = h.at(r, t, dr, dc);
                            all[t] += w;
                            if (r == t) {
                                same[t] += w;
                                if (Math.abs(dc * ey - dr * ex) <= .5 + 1e-9) { // cross product: the cell centre's distance from the line
                                    line[t] += w;
                                    cells++;
                                }
                            }
                        }
                    }
                }
                if (t == 0) cellsOnAxis = cells;
                assertTrue(cells >= cellsOnAxis && cells <= 3 * cellsOnAxis, "plane " + t + " line cells " + cells + " against the axis plane's " + cellsOnAxis);
            }
            StringBuilder sb = new StringBuilder("H by target plane, " + (v2 ? "V2" : "V1") + " (factor / collinear-line support / same-plane mass / all-source mass):");
            for (int t = 0; t < 12; t++) sb.append(String.format(" %d: %.4f / %.4f / %.4f / %.4f;", t, scale[t], line[t], same[t], all[t]));
            System.out.println(sb);
            for (int t = 0; t < 12; t++) {
                assertEquals(line[0], line[t], 1e-6 * line[0], "collinear-line support, plane " + t + (v2 ? " V2" : " V1"));
                assertTrue(line[t] > 0 && all[t] >= same[t] && same[t] >= line[t], "plane " + t);
            }
            assertEquals(all[0], all[6], 1e-6 * all[0], "planes 0 and 6, every source");
            assertEquals(all[2], all[4], 1e-6 * all[2], "30 and 60 degrees as lattice transposes, every source");
        }
    }

    /**
     * The rescale multiplies a target plane's whole kernel by one factor: every source plane's taps are the unscaled taps times it, so
     * the same-plane to cross-plane proportion is kept. The axis planes' factor is 1, and the factor is the axis plane's collinear-line
     * support over the plane's own, from the unscaled table.
     */
    @Test
    void theRescaleIsOneFactorPerTargetPlaneAppliedToEverySourcePlane() {
        for (boolean v2 : new boolean[] {false, true}) {
            double[] radial = radial(v2);
            var h = LaminartOrientations.bipole(radial, 12);
            double[][][] raw = LaminartOrientations.bipoleTable(radial, 12);
            int rad = radial.length, side = 2 * rad + 1;
            double[] scale = LaminartOrientations.bipoleScales(raw, rad, 12);
            assertEquals(1.0, scale[0], 0.0);
            assertEquals(1.0, scale[6], 1e-9, "plane 6 is plane 0's transpose");
            for (int t = 0; t < 12; t++) {
                assertEquals(LaminartOrientations.lineSupport(raw, rad, 12, 0) / LaminartOrientations.lineSupport(raw, rad, 12, t), scale[t], 1e-12, "plane " + t);
                assertTrue(t == 0 || t == 6 ? Math.abs(scale[t] - 1) < 1e-9 : scale[t] > 1.2 && scale[t] < 3, "plane " + t + ": " + scale[t]); // the lattice line at an oblique angle carries less of the kernel
                for (int r = 0; r < 12; r++) {
                    for (int dr = -rad; dr <= rad; dr++) {
                        for (int dc = -rad; dc <= rad; dc++) {
                            assertEquals(scale[t] * raw[r][t][side * (dr + rad) + dc + rad], h.at(r, t, dr, dc), 1e-12, "plane " + t + " source " + r);
                        }
                    }
                }
            }
        }
    }

    /**
     * RGM eq 26 at the C2b centre displacements (distance 8, V2), at real displacements, so no lattice tap enters. A path of bars
     * at +beta and -beta (opposite signs) 8 apart along a row: in the target's frame the neighbour is at (m, n) = (8 cos beta,
     * -8 sin beta) with its edge turned 2 beta from the target's, which is the co-circular tangent at beta = 30 degrees
     * (m 6.928, n -4: arctan(2n/m) = -49.1 degrees against -60) and far from it at 60 degrees.
     */
    @Test
    void theContinuousWeightAtTheC2bCentreDisplacementsIsRgmEq26() {
        double[] radial = radial(true);
        double collinear = LaminartOrientations.bipoleWeight(radial, 12, plane(0), plane(0), 0, 8);
        assertEquals(radialH8(radial), collinear, 1e-12, "the collinear weight is h(8)");
        double opposite30 = LaminartOrientations.bipoleWeight(radial, 12, plane(-30), plane(30), 0, 8);
        assertEquals(.1803, opposite30 / collinear, 1e-3, "30-degree opposite-sign pair");
        double opposite60 = LaminartOrientations.bipoleWeight(radial, 12, plane(-60), plane(60), 0, 8);
        assertTrue(opposite60 / collinear < 1e-6, "60-degree opposite-sign pair: " + opposite60 / collinear);
        for (double beta : new double[] {30, 60}) {
            double same = LaminartOrientations.bipoleWeight(radial, 12, plane(beta), plane(beta), 0, 8);
            assertTrue(same / collinear < 1e-6, "same-sign pair at " + beta + ": " + same / collinear);
        }
        // the mirror image of the 30-degree pair (target at -30, neighbour at +30) is co-circular too, with the same weight
        double mirrored = LaminartOrientations.bipoleWeight(radial, 12, plane(30), plane(-30), 0, 8);
        assertEquals(opposite30, mirrored, 1e-12 * collinear, "mirror pair");
        System.out.printf("V2 H at distance 8, relative to collinear: 30 deg opposite %.5f, 60 deg opposite %.3e%n", opposite30 / collinear, opposite60 / collinear);
    }

    private static double radialH8(double[] radial) { return radial[8]; }

    /** Eq 20's sum H F(z): z set in two cells, a co-circular 30-degree pair, zero elsewhere; the H F(z) scratch at the target is the hand sum. */
    @Test
    void theCircuitsHFOfZAtTheTargetIsTheHandSum() {
        var lat = new LaminartLattice(9, 9, 12);
        var two1 = LaminartGateRuns.kernels(Bin.CENTRE, false);
        var two2 = LaminartGateRuns.kernels(Bin.CENTRE, true);
        var k1 = LaminartOrientations.kernels(two1, 12);
        var circ = new LaminartCircuit(lat, 1, k1, LaminartOrientations.kernels(two2, 12));
        int z = circ.stateOffsets()[3], hF = circ.scratchOffsets()[4];
        float gamma = LaminartCircuit.Options.PRINT.gamma();
        // target: plane for an edge at +30 degrees, cell (4, 4); sources: the -30 degree plane at (4, 8) and (4, 0), 4 cells either side
        int pt = plane(30), ps = plane(-30);
        float[] zs = circ.v1().state();
        zs[z + lat.index(4, 8, ps)] = .9f;
        zs[z + lat.index(4, 0, ps)] = .8f;
        circ.solve();
        double want = 0;
        want += k1.h().at(ps, pt, 0, 4) * (.9f - gamma); // eq 13: F(z) = [z - Gamma]+
        want += k1.h().at(ps, pt, 0, -4) * (.8f - gamma);
        double got = circ.v1().scratch()[hF + lat.index(4, 4, pt)];
        assertTrue(want > 1e-3, "the pair reaches the target: " + want);
        assertEquals(want, got, 1e-6, "H F(z) at the target (eq 20)");
        // another plane at the same cell gets a different, smaller sum, and cells with no source in range get 0
        assertTrue(circ.v1().scratch()[hF + lat.index(4, 4, plane(0))] < got);
        assertEquals(0.0, circ.v1().scratch()[hF + lat.index(0, 0, pt)], 0.0, "no source within the kernel's reach"); // (4, 8) is 8.9 away
    }

    /**
     * The circuit wires H as (source r, target k). The pair above is swap-symmetric (planes 4 and 8 at (0, 4) give one weight both
     * ways), so it cannot tell r from k; source plane 7 onto target plane 6 five columns away has about half the weight of the
     * reverse (6 onto 7), and the scratch must follow the first.
     */
    @Test
    void theCircuitsHWiringIsSourceThenTargetOnAnAsymmetricPair() {
        var lat = new LaminartLattice(9, 9, 12);
        var two1 = LaminartGateRuns.kernels(Bin.CENTRE, false);
        var k1 = LaminartOrientations.kernels(two1, 12);
        var circ = new LaminartCircuit(lat, 1, k1, LaminartOrientations.kernels(LaminartGateRuns.kernels(Bin.CENTRE, true), 12));
        int z = circ.stateOffsets()[3], hF = circ.scratchOffsets()[4];
        float gamma = LaminartCircuit.Options.PRINT.gamma();
        // source plane 7 at (4, 7), target plane 6 at (4, 2): source minus target is (0, 5)
        circ.v1().state()[z + lat.index(4, 7, 7)] = .9f;
        circ.solve();
        double forward = k1.h().at(7, 6, 0, 5), reverse = k1.h().at(6, 7, 0, 5);
        assertTrue(Math.abs(forward - reverse) > 1e-3, "the pair is asymmetric: " + forward + " against " + reverse);
        double got = circ.v1().scratch()[hF + lat.index(4, 2, 6)];
        assertEquals(forward * (.9f - gamma), got, 1e-6, "H F(z), source 7 onto target 6");
        assertTrue(Math.abs(reverse * (.9f - gamma) - got) > 1e-4, "not the swapped weight");
    }

    /**
     * At the same cell (m = n = 0) the table's "factor 1" is the limit along n = 0, which for another plane is
     * cos^90(theta_r - theta_k): h(0) for the same plane, 0.0442 h(0) one plane (15 degrees) away, and for two planes away
     * (30 degrees, 2.4e-6) below the drop rule, so 0 in the lattice kernel. The continuous weight shows the tail the lattice drops.
     */
    @Test
    void theSameCellCrossPlaneTapsAreTheCosinePowerOfTheOrientationDifference() {
        for (boolean v2 : new boolean[] {false, true}) {
            double[] radial = radial(v2);
            var h = LaminartOrientations.bipole(radial, 12);
            double[] scale = LaminartOrientations.bipoleScales(LaminartOrientations.bipoleTable(radial, 12), radial.length, 12); // the per-plane rescale multiplies every tap of the target plane
            for (int t = 0; t < 12; t++) {
                String at = "target " + t + (v2 ? " V2" : " V1");
                assertEquals(scale[t] * radial[0], h.at(t, t, 0, 0), 1e-12, "same plane, " + at);
                for (int sign : new int[] {-1, 1}) {
                    int near = Math.floorMod(t + sign, 12), far = Math.floorMod(t + 2 * sign, 12);
                    assertEquals(scale[t] * Math.pow(Math.cos(Math.PI / 12), 90) * radial[0], h.at(near, t, 0, 0), 1e-12, "one plane, source " + near + ", " + at);
                    assertEquals(.0442, h.at(near, t, 0, 0) / h.at(t, t, 0, 0), 5e-5, "0.0442 of h(0), source " + near + ", " + at);
                    assertEquals(0.0, h.at(far, t, 0, 0), 0.0, "two planes: dropped, source " + far + ", " + at);
                    assertEquals(Math.pow(Math.cos(Math.PI / 6), 90) * radial[0], LaminartOrientations.bipoleWeight(radial, 12, far, t, 0, 0), 1e-15,
                                 "two planes, continuous, source " + far + ", " + at);
                }
                for (int s = 0; s < 12; s++) {
                    if (Math.min(Math.floorMod(s - t, 12), Math.floorMod(t - s, 12)) > 2) assertEquals(0.0, h.at(s, t, 0, 0), 0.0, "beyond two planes, " + at);
                }
            }
        }
    }
}
