// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.layer;

import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Rectified;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.SumPass;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;
import org.junit.jupiter.api.Test;

import static com.hellblazer.lamina.cortical.pathway.Source.input;
import static com.hellblazer.lamina.cortical.pathway.Source.scratch;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 1.12.384 eqs A7 and A8 p.38 on the unchanged kit: a term that reads another cell at an offset needs no new term type.
 * <pre>
 *   dc^d_ij/dt = A3 (-B3 c^d_ij + C3 b_ij - K3 [c^D_XY]+)     A7, directional interneurons
 *   de^d_ij/dt = A4 (-B4 e^d_ij + C4 b_ij - K4 [c^D_XY]+)     A8, directional transients
 * </pre>
 * Both populations are additive (e = 0, no inhibitory pool): the veto is a drive of coefficient -K. The read of c at
 * direction D and position (X, Y) is one {@link WeightedSum} of {@link Rectified} c over a shift matrix with one unit
 * entry per target cell, computed once per step into scratch and read by both populations.
 * <p>
 * The text gives one example of the offset (p.38): d = 45 degrees reads D = 135 degrees at X = i + 1, Y = j + 1. The
 * map for the other directions is unprinted (extract section 6): here (X, Y) is one cell along d, rounded to the
 * lattice, and D = d + 90 degrees, which fits the example [inferred, extract A7]. Cells whose offset leaves the lattice
 * get no veto. The map is fixture data both paths read, so the test checks the read, not the map. The input b (eq A4)
 * is a fixture bar; {@link #transients()} says why it drives one row only.
 */
class OffsetVetoTest {

    static final int SIDE = 5, DIRS = 8, N = DIRS * SIDE * SIDE;
    // engineering: float Euler against double; measured floor 3.7e-5 at the end state (a float stall on the most
    // vetoed e cell), 4e-7 at the transient checkpoints; the bound is about 2.7 times the larger
    static final double TOLERANCE = 1e-4;
    // Table A1 eqs 7 and 8, text p.38
    static final float A3 = 5, B3 = 2, C3 = .5f, K3 = 20, A4 = 30, B4 = 1, C4 = .5f, K4 = 20;
    static final float DT = 1e-3f;
    static final int STEPS = 3000;

    static int cell(int d, int i, int j) {
        return (d * SIDE + i) * SIDE + j;
    }

    /** One cell along direction d (d * 45 degrees), rounded to the lattice. */
    static int dx(int d) {
        return (int) Math.round(Math.cos(d * Math.PI / 4));
    }

    static int dy(int d) {
        return (int) Math.round(Math.sin(d * Math.PI / 4));
    }

    /** Shift matrix [src * N + dst]: c^d_ij reads c^D_XY. With shifted false, the read stays at (i, j) (the control). */
    static float[] veto(boolean shifted) {
        float[] w = new float[N * N];
        for (int d = 0; d < DIRS; d++) {
            int big = (d + 2) % DIRS;
            for (int i = 0; i < SIDE; i++)
                for (int j = 0; j < SIDE; j++) {
                    int x = shifted ? i + dx(d) : i, y = shifted ? j + dy(d) : j;
                    if (x >= 0 && x < SIDE && y >= 0 && y < SIDE) w[cell(big, x, y) * N + cell(d, i, j)] = 1;
                }
        }
        return w;
    }

    /**
     * Eq A4's b, a fixture bar along row j = 2 with a distinct value at each position, zero elsewhere, scaled by
     * 1 + .15 d so that reading the wrong direction D changes the veto (eq A4 has no d; the scale is fixture only). Under the inferred map the cardinal directions close into loops over a unit square and the diagonals over
     * a diamond, each a ring of four rectified vetoes with loop gain (K3 / B3)^4 = 10^4. With every cell in such a ring
     * driven, A7 is unstable along it at rate A3 (K3 - B3) = 90 per unit time and amplifies rounding until float and
     * double settle in different states (measured: the gap grows about 100-fold every 50 steps). A one-row bar drives no
     * whole ring, so the veto chains are at most two cells long and the comparison is well posed.
     */
    static float[] transients() {
        float[] b = new float[N];
        for (int d = 0; d < DIRS; d++)
            for (int i = 0; i < SIDE; i++) b[cell(d, i, 2)] = (1f + .15f * d) * (.2f + .6f * (float) ((.37 * i) % 1));
        return b;
    }

    /** Both populations stepped on the kit for STEPS; returns {c, e}. */
    static float[][] kit(float[] w, int steps) {
        float[][] tc = new float[Source.TABLE_SIZE][], te = new float[Source.TABLE_SIZE][];
        float[] b = transients(), s = new float[N];
        tc[Source.INPUT] = te[Source.INPUT] = b;
        tc[Source.SCRATCH] = te[Source.SCRATCH] = s;
        tc[Source.CUR] = new float[N];
        te[Source.CUR] = new float[N];
        var read = new SumPass(new WeightedSum(new Rectified(1f, Source.cur(0), 0f), w, N, N, 0), 1);
        var c = new Layer23(0, N, new Shunt(B3, 1f, 0f, 1f / A3, 0f),
                            new Term[] {new Linear(C3, input(0)), new Linear(-K3, scratch(0))}, new Term[0],
                            new Habituated[0], RateGate.none(Source.cur(0)));
        var e = new Layer23(0, N, new Shunt(B4, 1f, 0f, 1f / A4, 0f),
                            new Term[] {new Linear(C4, input(0)), new Linear(-K4, scratch(0))}, new Term[0],
                            new Habituated[0], RateGate.none(Source.cur(0)));
        float[] tmp = new float[read.tmpSize()], nc = new float[N], ne = new float[N];
        for (int step = 0; step < steps; step++) {
            read.run(tc, tmp);
            c.step(tc, nc, 1, DT);
            e.step(te, ne, 1, DT);
            System.arraycopy(nc, 0, tc[Source.CUR], 0, N);
            System.arraycopy(ne, 0, te[Source.CUR], 0, N);
        }
        return new float[][] {tc[Source.CUR], te[Source.CUR]};
    }

    /** The printed equations, term by term, in double, with the offset read written out; returns {c, e, max |dc/dt|}. */
    static double[][] printed(int steps) {
        float[] b = transients();
        double[] c = new double[N], e = new double[N], rate = new double[N];
        for (int step = 0; step < steps; step++) {
            double[] dc = new double[N], de = new double[N];
            for (int d = 0; d < DIRS; d++)
                for (int i = 0; i < SIDE; i++)
                    for (int j = 0; j < SIDE; j++) {
                        int x = i + dx(d), y = j + dy(d), k = cell(d, i, j);
                        double v = x >= 0 && x < SIDE && y >= 0 && y < SIDE ? Math.max(c[cell((d + 2) % DIRS, x, y)], 0) : 0;
                        dc[k] = A3 * (-B3 * c[k] + C3 * b[k] - K3 * v);
                        de[k] = A4 * (-B4 * e[k] + C4 * b[k] - K4 * v);
                    }
            for (int k = 0; k < N; k++) {
                c[k] += DT * dc[k];
                e[k] += DT * de[k];
            }
            rate = dc;
        }
        double moving = 0;
        for (double r : rate) moving = Math.max(moving, Math.abs(r));
        return new double[][] {c, e, {moving}};
    }

    static double worst(float[][] kit, double[][] ref) {
        double worst = 0;
        for (int p = 0; p < 2; p++)
            for (int k = 0; k < N; k++) worst = Math.max(worst, Math.abs(ref[p][k] - kit[p][k]));
        return worst;
    }

    @Test
    void shiftMatrixHoldsTheTextsExample() {
        float[] w = veto(true);
        // d = 45 degrees (index 1) at (1, 1) reads D = 135 degrees (index 3) at (2, 2), p.38
        assertEquals(1f, w[cell(3, 2, 2) * N + cell(1, 1, 1)]);
        // one source per target inside the lattice, none past its edge
        int inside = 0, total = 0;
        for (int dst = 0; dst < N; dst++) {
            int n = 0;
            for (int src = 0; src < N; src++) if (w[src * N + dst] != 0) n++;
            assertTrue(n <= 1, "target " + dst + " has " + n + " sources");
            inside += n;
            total++;
        }
        assertTrue(inside > total / 2 && inside < total, "edge cells read nothing: " + inside + " of " + total);
    }

    /** Steps compared: t = .05 and .1 mid-transient, where A3 and A4 set the state, and the end state at t = 3. */
    static final int[] CHECKPOINTS = {50, 100, STEPS};

    @Test
    void a7AndA8FollowThePrintedEquations() {
        double[][] end = printed(STEPS);
        assertTrue(end[2][0] < 1e-4, "printed equations not at steady state: |dc/dt| " + end[2][0]);
        boolean vetoed = false;
        for (int k = 0; k < N; k++) vetoed |= end[0][k] < 0;
        assertTrue(vetoed, "no interneuron driven below 0; the veto never bit");
        float[] w = veto(true);
        for (int steps : CHECKPOINTS) {
            double worst = worst(kit(w, steps), printed(steps));
            assertTrue(worst <= TOLERANCE, "kit against printed A7 and A8 at step " + steps + ", worst " + worst);
        }
    }

    @Test
    void vetoReadAtTheCellsOwnPositionDeparts() {
        double[][] ref = printed(STEPS);
        double veto = 0;
        for (int k = 0; k < N; k++) veto = Math.max(veto, -Math.min(ref[0][k], 0));
        double worst = worst(kit(veto(false), STEPS), ref);
        assertTrue(worst > veto / 2, "unshifted read, worst " + worst + " against the largest veto " + veto);
    }
}
