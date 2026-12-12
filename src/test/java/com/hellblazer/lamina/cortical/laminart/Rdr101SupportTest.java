// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.Geo;
import com.hellblazer.lamina.cortical.laminart.LaminartC2bRedraw.Recipe;
import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static com.hellblazer.lamina.cortical.laminart.LaminartCapability.rng;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** RDR-101 Step 4: {@link Rdr101Support}, the R11 support diagnostic. */
class Rdr101SupportTest {

    static final Geo G = LaminartC2bRedraw.ORIGINAL;

    /** Every sign pattern of the five path elements, on one picture's geometry, no distractors: half the neighbour pairs are opposite-sign, as R11 averages them. */
    static List<Recipe> allSigns() {
        Recipe base = LaminartC2bRedraw.recipe(G, rng(1, 0));
        List<Recipe> out = new ArrayList<>();
        for (int bits = 0; bits < 32; bits++) {
            int[] sign = new int[5];
            for (int i = 0; i < 5; i++) sign[i] = (bits >> i & 1) == 0 ? 1 : -1;
            out.add(new Recipe(base.strength(), base.path(), sign, base.staggered(), new LaminartC2bRedraw.El[0]));
        }
        return out;
    }

    /** H by RDR-101's rule, undropped, at integer displacements: R11's kernel row "eq 26 on lattice cells, half-turn reading, times h(d)". */
    static LaminartLattice.OrientedWeight continuous(boolean v2) {
        double[] radial = LaminartBipoleTest.radial(v2);
        return (r, k, dr, dc) -> LaminartOrientations.bipoleWeight(radial, 12, r, k, dr, dc);
    }

    /** R11's interior-pair values, V2, one plane, no distractors, to 1e-3: col30 0.257, stag30 0.046, col60 0, stag60 0, C30/C0 0.211, C60/C0 0. */
    @Test
    void reproducesR11sInteriorPairValuesInV2() {
        var c = Rdr101Support.contrast(G, allSigns(), continuous(true), Rdr101Support.onePlane(), false);
        System.out.printf(Locale.ROOT, "R11 V2 one plane: col0 %.4f stag0 %.4f col30 %.4f stag30 %.4f col60 %.4f stag60 %.4f C30/C0 %.4f C60/C0 %.4f%n",
                          c.col0(), c.stag0(), c.col30(), c.stag30(), c.col60(), c.stag60(), c.c30() / c.c0(), c.c60() / c.c0());
        assertEquals(.257, c.col30(), 1e-3, "collinear arm at 30");
        assertEquals(.046, c.stag30(), 1e-3, "staggered arm at 30");
        assertEquals(0, c.col60(), 1e-3, "collinear arm at 60");
        assertEquals(0, c.stag60(), 1e-3, "staggered arm at 60");
        assertEquals(.211, c.c30() / c.c0(), 1e-3, "C30/C0");
        assertEquals(0, c.c60() / c.c0(), 1e-3, "C60/C0");
    }

    /** R11: V1 gives 0.21 for C30/C0 with one plane. */
    @Test
    void reproducesR11sInteriorPairRatioInV1() {
        var c = Rdr101Support.contrast(G, allSigns(), continuous(false), Rdr101Support.onePlane(), false);
        assertEquals(.21, c.c30() / c.c0(), 1e-2, "V1 C30/C0");
        assertEquals(0, c.c60() / c.c0(), 1e-3, "V1 C60/C0");
    }

    /**
     * The lattice makes the measured tuning uneven: the plane 15 degrees off a horizontal element answers it harder than its own plane
     * does (1.084), where before the front end's lobes were area-integrated an element at plane 1 drove plane 0 harder than its own (1.42). The test asks for 1 at the own plane and positive, finite values elsewhere; the matrix is printed.
     */
    @Test
    void theMeasuredSpreadIsOneAtTheOwnPlaneAndFiniteElsewhere() {
        float[][] s = Rdr101Support.measuredSpread(G);
        StringBuilder sb = new StringBuilder("measured plane spread (plane 6, horizontal element), degrees off: ");
        for (int off = 0; off <= 6; off++) sb.append(String.format(Locale.ROOT, "%d: %.3f; ", 15 * off, s[6][(6 + off) % 12]));
        sb.append("\n  plane 1 element, plane 0 and 1:").append(String.format(Locale.ROOT, " %.3f %.3f", s[1][0], s[1][1]));
        sb.append("\n  perpendicular plane by element plane:");
        for (int p = 0; p < 6; p++) sb.append(String.format(Locale.ROOT, " %d: %.3f;", p, s[p][(p + 6) % 12]));
        System.out.println(sb);
        for (int p = 0; p < 12; p++) {
            assertEquals(1f, s[p][p], 0f);
            for (int r = 0; r < 12; r++) assertTrue(s[p][r] > 0 && Float.isFinite(s[p][r]), "plane " + p + " source " + r + ": " + s[p][r]);
        }
    }

    /** The c2b3 seed of record (RDR-101: the stimuli of the K = 2 and K = 6 runs). */
    static final long SEED_OF_RECORD = 2001;

    /**
     * The diagnostic itself: the first 36 c2b3 stimuli of seed 2001, V1 and V2, the measured spread, the production K = 12 kernel.
     * Prints C0, C30, C60, r = (C30 - C60)/C0 and (C0 - C30)/C0 with the picture's distractors as sources and without, then the
     * ordering of C0, C30 and C60. Pinned (RDR-101 Step 4, H's total over the source planes the printed mass, a collinear line of a
     * plane's own sources supporting it as the axis planes' does): [V1 with, V1 without, V2 with, V2 without] C0, C30, C60. V2 with and
     * without distractors and V1 without them order C0 > C30 > C60, asserted. V1 with distractors does not, under any kernel tried, the
     * unscaled one included: C0 is the largest of the three but C60 exceeds C30. For the record, with H's mass at 3.4 to 5.6 times the
     * printed (area-sampled, collinear-line rescale only) the pins were V1 with .0839 .1441 .2008, V1 without .9860 .6701 .0568, V2 with
     * .2740 .2279 .1407, V2 without .9035 .6319 .0555, so r = (C30 - C60)/C0 was -.676, .622, .318 and .638; it is now -.2407, .4506,
     * .1841 and .4973. Before the area sampling r with / without distractors was V1 -0.6373 / 0.5208 and V2 0.2454 / 0.5222 before any
     * rescale, and V2 with distractors gave C0 0.3028, C30 0.3655, C60 0.2277 after the same-plane-mass rescale of d991bf8 and C0 0.3028,
     * C30 0.3908, C60 0.2434 after the collinear-line rescale on centre-sampled H (d7864b2).
     */
    @Test
    void theDiagnosticPrintsTheContrastsInV1AndV2AtTheSeedOfRecord() {
        float[][] spread = Rdr101Support.measuredSpread(G);
        double[][] want = {PIN_V1_WITH, PIN_V1_WITHOUT, PIN_V2_WITH, PIN_V2_WITHOUT};
        double[][] got = new double[4][];
        int at = 0;
        for (boolean v2 : new boolean[] {false, true}) {
            var h = LaminartOrientations.kernels(LaminartGateRuns.kernels(Bin.CENTRE, v2), 12).h();
            for (boolean distractors : new boolean[] {true, false}) {
                var c = Rdr101Support.contrast(G, SEED_OF_RECORD, 36, h, spread, distractors);
                System.out.printf(Locale.ROOT, "RDR-101 support diagnostic, %s, first 36 c2b3 stimuli, seed %d, %s: C0 %.4f C30 %.4f C60 %.4f r = (C30 - C60)/C0 = %.4f (C0 - C30)/C0 = %.4f; order %s%n",
                                  v2 ? "V2" : "V1", SEED_OF_RECORD, distractors ? "with distractors" : "no distractors", c.c0(), c.c30(), c.c60(), c.r(),
                                  (c.c0() - c.c30()) / c.c0(), c.c0() > c.c30() && c.c30() > c.c60() ? "C0 > C30 > C60" : "not C0 > C30 > C60");
                assertTrue(Double.isFinite(c.r()));
                got[at++] = new double[] {c.c0(), c.c30(), c.c60()};
            }
        }
        String[] name = {"V1 with distractors", "V1 without distractors", "V2 with distractors", "V2 without distractors"};
        for (int i = 0; i < 4; i++) for (int j = 0; j < 3; j++) assertEquals(want[i][j], got[i][j], 5e-4, name[i] + " C" + new String[] {"0", "30", "60"}[j]);
        for (int i = 1; i < 4; i++) assertTrue(got[i][0] > got[i][1] && got[i][1] > got[i][2], name[i] + ": C0 > C30 > C60");
    }

    static final double[] PIN_V1_WITH = {.2526, .1171, .1779}, PIN_V1_WITHOUT = {.9821, .4640, .0215}, PIN_V2_WITH = {.3648, .1801, .1130}, PIN_V2_WITHOUT = {.8774, .4465, .0103};
}
