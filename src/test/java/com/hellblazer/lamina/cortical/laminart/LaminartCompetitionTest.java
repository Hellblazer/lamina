// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartCircuit.CrossOrientation;
import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-101 Step 5: eq 20's inhibition at K = 12, (z + psi)(sum_r T+_rk s_r + m_k + N_k), driven through the production
 * {@link LaminartCircuit}. m is Bhatt 2007 A.28 with A.19's orientation profile (omega_m 2.5, all r) and A.3's G_1; N is Li 1998
 * A.6 read as shunting, 2.0 times the square of the mean over the cells within distance 2 of sum_r F(z); F is eq 13.
 */
class LaminartCompetitionTest {

    static final float GAMMA = LaminartCircuit.Options.PRINT.gamma();
    static final LaminartKernels V1 = LaminartOrientations.kernels(LaminartGateRuns.kernels(Bin.CENTRE, false), 12);
    static final LaminartKernels V2 = LaminartOrientations.kernels(LaminartGateRuns.kernels(Bin.CENTRE, true), 12);

    static LaminartCircuit circuit(int rows, int cols, LaminartCircuit.Options o, CrossOrientation cross) {
        return new LaminartCircuit(new LaminartLattice(rows, cols, 12), 1, V1, V2, o, cross);
    }

    /** Eq 13's F(z). */
    static double f(double z) { return Math.max(z - GAMMA, 0); }

    @Test
    void theCompetitionScratchIsAmTimesTheProfileTimesG1TimesFOfZ() {
        for (boolean v2 : new boolean[] {false, true}) {
            float am = 3f;
            var circ = circuit(5, 5, LaminartCircuit.Options.PRINT, new CrossOrientation(am, 0f));
            var lat = new LaminartLattice(5, 5, 12);
            int z = v2 ? circ.v2StateOffsets()[1] : circ.stateOffsets()[3], comp = circ.competitionScratchOffsets()[v2 ? 1 : 0];
            float[] state = v2 ? circ.v2().state() : circ.v1().state();
            float[] scratch = v2 ? circ.v2().scratch() : circ.v1().scratch();
            state[z + lat.index(2, 2, 0)] = .8f; // z at one position in plane 0 only
            circ.solve();
            var profile = LaminartOrientations.competitionProfile(12, 2.5);
            for (int t = 0; t < 12; t++) {
                for (int[] at : new int[][] {{2, 2}, {2, 3}, {1, 1}, {0, 4}}) {
                    int dr = at[0] - 2, dc = at[1] - 2; // the cell's offset from the source: source minus target is the negative
                    double want = am * profile[0][t] * LaminartOrientations.gaussian1(-dr, -dc) * f(.8f); // A.28: A_m w_m'(r, k) G_1 F(z)
                    assertEquals(want, scratch[comp + lat.index(at[0], at[1], t)], 1e-6, "plane " + t + " cell " + at[0] + "," + at[1] + (v2 ? " V2" : " V1"));
                }
            }
            double g00 = LaminartOrientations.gaussian1(0, 0);
            assertEquals(g00, 0.1592, 1e-3, "G_1(0, 0) at radius 3, unit sum"); // 1 / (2 pi) = 0.1592 untruncated
            assertEquals(am * profile[0][6] * g00 * f(.8f), scratch[comp + lat.index(2, 2, 6)], 1e-6, "A_m w_m'(0, 6) G_1(0, 0) F(z)");
            double sum = 0;
            for (int dr = -3; dr <= 3; dr++) for (int dc = -3; dc <= 3; dc++) sum += LaminartOrientations.gaussian1(dr, dc);
            assertEquals(1.0, sum, 1e-12, "G_1 has unit sum");
        }
    }

    @Test
    void theProfileSumsToOneOverEveryPlaneAndPeaksAtThePerpendicular() {
        var w = LaminartOrientations.competitionProfile(12, 2.5);
        for (int t = 0; t < 12; t++) {
            double sum = 0;
            int arg = 0;
            for (int r = 0; r < 12; r++) {
                sum += w[r][t];
                if (w[r][t] > w[arg][t]) arg = r;
            }
            assertEquals(1.0, sum, 1e-12);
            assertEquals((t + 6) % 12, arg);
            assertTrue(w[t][t] > 0, "r = k is included");
        }
    }

    @Test
    void thePoolIsTheMeanOverTheCellsWithinDistanceTwoOfTheSumOverPlanes() {
        var circ = circuit(5, 5, LaminartCircuit.Options.PRINT, new CrossOrientation(2.5f, 2f));
        var lat = new LaminartLattice(5, 5, 12);
        int z = circ.stateOffsets()[3], pool = circ.competitionScratchOffsets()[2];
        circ.v1().state()[z + lat.index(2, 2, 0)] = .8f;
        circ.v1().state()[z + lat.index(2, 2, 3)] = .6f; // a second plane at the same cell adds to the sum over r
        circ.solve();
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                boolean reaches = (2 - r) * (2 - r) + (2 - c) * (2 - c) <= 4;
                double want = reaches ? (f(.8f) + f(.6f)) / 13 : 0; // Li A.6: the mean over the 13 grid points within distance 2, a cell beyond the border counting with F = 0 (lamina-dph)
                for (int t : new int[] {0, 6, 9}) assertEquals(want, circ.v1().scratch()[pool + lat.index(r, c, t)], 1e-6, "pool at " + r + "," + c + " plane " + t);
            }
        }
    }

    /** lamina-dph: on a black canvas a cell beyond the border holds F(z) = 0, so the mean divides by 13 at the border row (it was 9) and the corner (it was 6). */
    @Test
    void thePoolDividesByThirteenAtTheBorderAndTheCorner() {
        assertEquals(13, LaminartCircuit.POOL_CELLS);
        var circ = circuit(5, 5, LaminartCircuit.Options.PRINT, new CrossOrientation(2.5f, 2f));
        var lat = new LaminartLattice(5, 5, 12);
        int z = circ.stateOffsets()[3], pool = circ.competitionScratchOffsets()[2];
        circ.v1().state()[z + lat.index(0, 0, 4)] = .8f; // the corner cell
        circ.v1().state()[z + lat.index(4, 2, 7)] = .5f; // a border-row cell
        circ.solve();
        double corner = f(.8f), edge = f(.5f);
        assertEquals(corner / 13, circ.v1().scratch()[pool + lat.index(0, 0, 0)], 1e-7, "the corner's own pool: 6 in-lattice cells in its disc, divisor 13");
        assertEquals(corner / 13, circ.v1().scratch()[pool + lat.index(1, 1, 9)], 1e-7, "an interior cell the corner's activity reaches");
        assertEquals(edge / 13, circ.v1().scratch()[pool + lat.index(4, 2, 3)], 1e-7, "the border row's own pool: 9 in-lattice cells in its disc, divisor 13");
        assertEquals(edge / 13, circ.v1().scratch()[pool + lat.index(2, 2, 3)], 1e-7, "an interior cell the border cell reaches");
        assertEquals(0, circ.v1().scratch()[pool + lat.index(0, 4, 3)], 0, "out of reach of both");
    }

    @Test
    void scratchHoldsThePoolOnlyWithTheFallback() {
        var without = circuit(4, 4, LaminartCircuit.Options.PRINT, new CrossOrientation(2.5f, 0f));
        var with = circuit(4, 4, LaminartCircuit.Options.PRINT, new CrossOrientation(2.5f, 2f));
        int nk = 4 * 4 * 12;
        assertEquals(-1, without.competitionScratchOffsets()[2]);
        assertEquals(-1, without.competitionScratchOffsets()[3]);
        assertEquals(nk, with.v1().scratch().length - without.v1().scratch().length, "one more slab per area with the fallback");
        assertEquals(nk, with.v2().scratch().length - without.v2().scratch().length);
        var k2 = new LaminartCircuit(new LaminartLattice(4, 4, 2), 1, LaminartGateRuns.kernels(Bin.CENTRE, false), LaminartGateRuns.kernels(Bin.CENTRE, true));
        assertEquals(-1, k2.competitionScratchOffsets()[0], "K = 2 has no competition");
        assertEquals(6 * nk, without.v2().scratch().length, "V2's scratch: five reductions and the competition's");
        assertEquals(7 * nk, with.v2().scratch().length, "and the pool");
    }

    @Test
    void aTwelvePlaneCircuitRequiresItsCrossOrientationButTheShortConstructorsGiveA_m() {
        var lat = new LaminartLattice(4, 4, 12);
        assertThrows(IllegalArgumentException.class, () -> new LaminartCircuit(lat, 1, V1, V2, LaminartCircuit.Options.PRINT, null));
        var dflt = new LaminartLattice(4, 4, 12);
        var a = new LaminartCircuit(dflt, 1, V1, V2);
        var b = new LaminartCircuit(dflt, 1, V1, V2, LaminartCircuit.Options.PRINT, new CrossOrientation(LaminartCircuit.A_M, 0f));
        assertEquals(2.5f, LaminartCircuit.A_M);
        assertEquals(b.v1().scratch().length, a.v1().scratch().length, "the short constructor is A_m = 2.5 and no fallback");
        assertEquals(b.competitionScratchOffsets()[0], a.competitionScratchOffsets()[0]);
    }

    /** One Euler step from a constructed state: the circuit's dz is eq 20 evaluated term by term from the circuit's own y, input and reductions. */
    @Test
    void oneEulerStepIsEq20TermByTerm() {
        for (float normalization : new float[] {0f, 2f}) {
            for (boolean v2 : new boolean[] {false, true}) {
                var circ = circuit(6, 7, LaminartCircuit.Options.PRINT, new CrossOrientation(2.5f, normalization));
                var lat = new LaminartLattice(6, 7, 12);
                float[] im = new float[42];
                for (int c = 1; c < 6; c++) im[2 * 7 + c] = im[3 * 7 + c] = .8f;
                circ.stimulus(im, 0, .02f, 2.5f, 3f);
                for (int s = 0; s < 40; s++) circ.step(.1f);
                int nk = lat.cells(), n = lat.planeCells();
                int[] so = v2 ? circ.v2StateOffsets() : circ.stateOffsets();
                int zAt = v2 ? so[1] : so[3], sAt = v2 ? so[2] : so[4], yAt = v2 ? so[4] : so[6];
                float[] st = v2 ? circ.v2().state() : circ.v1().state(), scr = v2 ? circ.v2().scratch() : circ.v1().scratch();
                var rnd = new Random(5);
                for (int i = 0; i < nk; i++) {
                    st[zAt + i] = rnd.nextFloat() * .7f; // z from .0 to .7: some past Gamma, some not; at .9 the collinear-line-rescaled H (RDR-101 Step 4) takes a step of 1.57, past the rate check's 1.5 (the same-plane-mass rescale of d991bf8 did too)
                    st[sAt + i] = rnd.nextFloat() * .5f;
                }
                circ.solve();
                int[] sc = v2 ? circ.v2ScratchOffsets() : circ.scratchOffsets();
                int hF = v2 ? sc[2] : sc[4], tPlus = v2 ? sc[3] : sc[5];
                int comp = circ.competitionScratchOffsets()[v2 ? 1 : 0], pool = circ.competitionScratchOffsets()[v2 ? 3 : 2];
                float[] z0 = java.util.Arrays.copyOfRange(st, zAt, zAt + nk), y = java.util.Arrays.copyOfRange(st, yAt, yAt + nk);
                double[] want = new double[nk];
                for (int i = 0; i < nk; i++) {
                    double zi = z0[i];
                    // eq 20: drives lambda [y]+ + sum H F(z) + a_excit att; inhibition sum_r T+ s + m (+ N)
                    double e = LaminartCircuit.Options.PRINT.lambda() * Math.max(y[i], 0) + scr[hF + i] + LaminartCircuit.A_EXCIT * circ.input()[2 * n + i];
                    double inhibition = scr[tPlus + i] + scr[comp + i] + (normalization == 0f ? 0 : normalization * scr[pool + i] * scr[pool + i]);
                    want[i] = LaminartCircuit.DELTA_Z * (-zi + (1 - zi) * e - (zi + LaminartCircuit.Options.PRINT.psi()) * inhibition); // (1 / delta_z) dz/dt = eq 20
                }
                circ.step(.1f);
                st = v2 ? circ.v2().state() : circ.v1().state(); // the step swaps the buffers
                int worst = 0;
                for (int i = 0; i < nk; i++) {
                    double got = (st[zAt + i] - z0[i]) / .1;
                    assertEquals(want[i], got, 1e-5, "dz/dt at cell " + i + (v2 ? " V2" : " V1") + ", N " + normalization);
                    if (Math.abs(want[i]) > Math.abs(want[worst])) worst = i;
                }
                assertTrue(Math.abs(want[worst]) > .01, "the rates are not all small: " + want[worst]);
            }
        }
    }

    /**
     * The settled z at one position with constant drives: lambda and H are zeroed so that E = a_excit att is constant, and s settles
     * on its own (eq 21 with no H F(z)), so T+ s is constant; then z_k = (E - psi I_k) / (1 + E + I_k), with I_k = T+ s_k + m_k (+ N)
     * and m_k, N depending on every plane's z, solved here in double by damped iteration and compared with the circuit's settled z.
     */
    @Test
    void theSettledZIsTheEq20EquilibriumWithTheCompetitionInTheInhibition() {
        for (float normalization : new float[] {0f, 2f}) {
            var o = LaminartCircuit.Options.PRINT.withLambda(0f).withHV1Scale(0f).withHV2Scale(0f);
            float am = 2.5f;
            var circ = circuit(1, 1, o, new CrossOrientation(am, normalization));
            circ.stimulus(new float[1], 0, .5f, 0f, 0f); // attention only, at the one position: att = .5
            for (int s = 0; s < 6000; s++) circ.step(.1f);
            var profile = LaminartOrientations.competitionProfile(12, 2.5);
            double g00 = LaminartOrientations.gaussian1(0, 0), e = LaminartCircuit.A_EXCIT * circ.input()[2];
            for (boolean v2 : new boolean[] {false, true}) {
                int[] so = v2 ? circ.v2StateOffsets() : circ.stateOffsets(), sc = v2 ? circ.v2ScratchOffsets() : circ.scratchOffsets();
                float[] st = v2 ? circ.v2().state() : circ.v1().state(), scr = v2 ? circ.v2().scratch() : circ.v1().scratch();
                int zAt = v2 ? so[1] : so[3], tPlus = v2 ? sc[3] : sc[5];
                double[] tps = new double[12], z = new double[12];
                for (int k = 0; k < 12; k++) tps[k] = scr[tPlus + k];
                double residual = 1;
                for (int round = 0; round < 200000 && residual > 1e-13; round++) {
                    double[] next = new double[12];
                    double pool = 0;
                    for (int r = 0; r < 12; r++) pool += f(z[r]);
                    pool /= 13; // Li A.6's mean over the 13 grid points within distance 2: the other 12 lie beyond the 1 x 1 lattice and hold F = 0 (lamina-dph)
                    for (int k = 0; k < 12; k++) {
                        double m = 0;
                        for (int r = 0; r < 12; r++) m += am * profile[r][k] * g00 * f(z[r]); // A.28 on one position: G_1(0, 0) only
                        double inh = tps[k] + m + normalization * pool * pool; // eq 20's inhibition
                        next[k] = (e - LaminartCircuit.PSI * inh) / (1 + e + inh); // eq 20 at equilibrium
                    }
                    residual = 0;
                    for (int k = 0; k < 12; k++) {
                        residual = Math.max(residual, Math.abs(next[k] - z[k]));
                        z[k] += .05 * (next[k] - z[k]); // damped: the fallback's square makes the plain iteration oscillate
                    }
                }
                assertTrue(residual <= 1e-13, "the double-precision solve converged: " + residual);
                for (int k = 0; k < 12; k++) {
                    assertEquals(z[k], st[zAt + k], 1e-5, "settled z, plane " + k + (v2 ? " V2" : " V1") + ", N " + normalization);
                }
                assertTrue(z[0] > GAMMA, "the equilibrium is past Gamma, so the competition acts: " + z[0]);
            }
        }
    }
}
