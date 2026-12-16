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
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-105 follow-up (lamina-vk5.7): the two-scale MST competitions 1.12.382 eq A17 and 1.12.384 eq A21, written on a
 * stepped {@link Layer23} by Rule F1. Both have the printed form
 *
 * <pre>
 *   tau dn_c/dt = -n_c + (1 - n_c) I_c - k1 sum_{c'} W1(c', c) [n_c']+ - k2 sum_{c'} W2(c', c) n_c'
 * </pre>
 *
 * with the cross-direction off-surround W1 (same scale, other directions, a spatial Gaussian) and the smaller-scale sum
 * W2 (same direction and position, every smaller scale). Both inhibitions are additive. Ceiling 1 and floor 0 give
 * B + C = 1, so Rule F1 writes each {@code -k T} as a drive {@code -k T} and an inhibition {@code +k T} on the same T.
 *
 * <p>The smaller-scale sum is not rectified, so a smaller-scale cell below 0 makes the folded inhibition Q negative.
 * {@link RateCheck}'s bound {@code (decay + e P + 2 Q) / timeScale} is then too low, so each test states its step size
 * against the bound taken from |P| and |Q| and asserts it at every step. The inputs are chosen so Q goes negative.
 *
 * <p>Each kit population is compared with the printed equation integrated in double precision by explicit Euler at
 * the same step, along the whole trajectory and at its steady state. The grid is 2 directions by 2 scales by 2
 * positions, which is a test configuration, not a paper figure.
 */
class FoldedMotionCompetitionTest {

    static final int DIRS = 2, SCALES = 2, POS = 2, N = DIRS * SCALES * POS;
    static final double SPACING = 6; // engineering: test grid spacing, inside both printed kernel widths
    static final double TRAJECTORY_TOLERANCE = 2e-5; // FP32 kit against the FP64 printed equation

    static int cell(int s, int d, int x) {
        return (s * DIRS + d) * POS + x;
    }

    /** One printed law: time scale, the two gains, the cross weights W1 and the excitatory input I. */
    record Law(String name, float tau, float k1, float k2, float[] w1, float[] input, float dt, int steps) {}

    /** W1 dense row-major [src][dst]: same scale, other direction, direction weight times the spatial kernel. */
    static float[] crossWeights(double opponent, double sigma, double norm) {
        float[] w = new float[N * N];
        for (int s = 0; s < SCALES; s++)
            for (int d = 0; d < DIRS; d++)
                for (int x = 0; x < POS; x++)
                    for (int dd = 0; dd < DIRS; dd++)
                        for (int xx = 0; xx < POS; xx++) {
                            if (dd == d) continue;
                            double dist = SPACING * (xx - x);
                            // with two directions every other direction is the opponent
                            w[cell(s, dd, xx) * N + cell(s, d, x)] = (float) (opponent * norm * Math.exp(
                            -.5 * dist * dist / (sigma * sigma)));
                        }
        return w;
    }

    /** W2 dense row-major [src][dst]: every smaller scale at the same direction and position. */
    static float[] smallerScaleWeights() {
        float[] w = new float[N * N];
        for (int s = 0; s < SCALES; s++)
            for (int sm = 0; sm < s; sm++)
                for (int d = 0; d < DIRS; d++)
                    for (int x = 0; x < POS; x++) w[cell(sm, d, x) * N + cell(s, d, x)] = 1f;
        return w;
    }

    /** Excitatory inputs; the smaller-scale cells of direction 1 get none, so cross inhibition drives them below 0. */
    static float[] inputs(float o) {
        float[] in = new float[N];
        in[cell(0, 0, 0)] = .8f;
        in[cell(0, 0, 1)] = .6f;
        in[cell(1, 0, 0)] = .5f;
        in[cell(1, 0, 1)] = .4f;
        in[cell(1, 1, 0)] = .3f * (1f + o); // A21: M (1 + O), the attention gain on one cell
        in[cell(1, 1, 1)] = .05f;
        return in;
    }

    /** 1.12.382 eq A17 p.45: tau 1, cross gain .01 with Z = 2 for the opponent (A19), P with sigma 20 (A18), unit scale gain. */
    static Law a17() {
        return new Law("A17", 1f, .01f, 1f, crossWeights(2, 20, 1), inputs(0f), .01f, 4000);
    }

    /** 1.12.384 eq A21 p.42: A9 = 400, D9 = 10, C9 = 1 (Table A1); w = 2 for the opponent (A20); P sigma 8 normalised (A19). */
    static Law a21() {
        return new Law("A21", 1f / 400f, 10f, 1f, crossWeights(2, 8, 1 / (2 * Math.PI * 64)), inputs(.05f), 2.5e-4f, 4000);
    }

    void check(Law law) {
        assertTrue(RateCheck.ON, "RateCheck must be on (-Dlamina.cortical.rateCheck=true, set by surefire)");
        float[][] t = new float[Source.TABLE_SIZE][];
        t[Source.INPUT] = law.input();
        t[Source.SCRATCH] = new float[2 * N];
        t[Source.CUR] = new float[N];
        var cross = new SumPass(new WeightedSum(new Rectified(1f, Source.cur(0), 0f), law.w1(), N, N, 0), 1);
        float[] w2 = smallerScaleWeights();
        var smaller = new SumPass(new WeightedSum(new Linear(1f, Source.cur(0)), w2, N, N, N), 1);
        // Rule F1, B + C = 1: each -k T is a drive -k T and an inhibition +k T on the same T
        Term[] drives = {new Linear(1f, input(0)), new Linear(-law.k1(), scratch(0)), new Linear(-law.k2(), scratch(N))};
        Term[] inhibition = {new Linear(law.k1(), scratch(0)), new Linear(law.k2(), scratch(N))};
        var layer = new Layer23(0, N, new Shunt(1f, 1f, 0f, law.tau()), drives, inhibition, new Habituated[0],
                                RateGate.none(Source.cur(0)));
        float[] tmpCross = new float[cross.tmpSize()], tmpSmaller = new float[smaller.tmpSize()], next = new float[N];

        double[] ref = new double[N];
        double worst = 0, minQ = Double.MAX_VALUE, worstEuler = 0;
        for (int step = 0; step < law.steps(); step++) {
            cross.run(t, tmpCross);
            smaller.run(t, tmpSmaller);
            for (int c = 0; c < N; c++) {
                double p = t[Source.INPUT][c] - law.k1() * t[Source.SCRATCH][c] - law.k2() * t[Source.SCRATCH][N + c];
                double q = law.k1() * t[Source.SCRATCH][c] + law.k2() * t[Source.SCRATCH][N + c];
                minQ = Math.min(minQ, q);
                worstEuler = Math.max(worstEuler, law.dt() * (1 + Math.abs(p) + 2 * Math.abs(q)) / law.tau());
            }
            layer.step(t, next, 1, law.dt());
            System.arraycopy(next, 0, t[Source.CUR], 0, N);

            // the printed equation, term by term, in double
            double[] rate = new double[N];
            for (int c = 0; c < N; c++) {
                double crossSum = 0, smallerSum = 0;
                for (int src = 0; src < N; src++) {
                    crossSum += law.w1()[src * N + c] * Math.max(ref[src], 0);
                    smallerSum += w2[src * N + c] * ref[src];
                }
                rate[c] = (-ref[c] + (1 - ref[c]) * law.input()[c] - law.k1() * crossSum - law.k2() * smallerSum) / law.tau();
            }
            for (int c = 0; c < N; c++) {
                ref[c] += law.dt() * rate[c];
                worst = Math.max(worst, Math.abs(ref[c] - t[Source.CUR][c]));
            }
            if (step == law.steps() - 1) {
                double moving = 0;
                for (double r : rate) moving = Math.max(moving, Math.abs(r));
                assertTrue(moving < 1e-5, law.name() + " printed equation not at steady state: |dn/dt| " + moving);
            }
        }
        assertTrue(minQ < 0, law.name() + " never drove the folded inhibition below 0; min Q " + minQ);
        assertTrue(worstEuler < 2, law.name() + " step size fails the |Q| Euler bound: dt lambda " + worstEuler);
        assertTrue(worst <= TRAJECTORY_TOLERANCE, law.name() + " kit against printed equation, worst " + worst);
    }

    @Test
    void a17FoldedByF1FollowsThePrintedEquation() {
        check(a17());
    }

    @Test
    void a21FoldedByF1FollowsThePrintedEquation() {
        check(a21());
    }

    @Test
    void a21WithoutTheInhibitionHalfDeparts() {
        var law = a21();
        float[][] t = new float[Source.TABLE_SIZE][];
        t[Source.INPUT] = law.input();
        t[Source.SCRATCH] = new float[2 * N];
        t[Source.CUR] = new float[N];
        var cross = new SumPass(new WeightedSum(new Rectified(1f, Source.cur(0), 0f), law.w1(), N, N, 0), 1);
        var smaller = new SumPass(new WeightedSum(new Linear(1f, Source.cur(0)), smallerScaleWeights(), N, N, N), 1);
        Term[] drives = {new Linear(1f, input(0)), new Linear(-law.k1(), scratch(0)), new Linear(-law.k2(), scratch(N))};
        var layer = new Layer23(0, N, new Shunt(1f, 1f, 0f, law.tau()), drives, new Term[0], new Habituated[0],
                                RateGate.none(Source.cur(0)));
        float[] a = new float[cross.tmpSize()], b = new float[smaller.tmpSize()], next = new float[N];
        for (int step = 0; step < law.steps(); step++) {
            cross.run(t, a);
            smaller.run(t, b);
            layer.step(t, next, 1, law.dt());
            System.arraycopy(next, 0, t[Source.CUR], 0, N);
        }
        // without the inhibition half the subtraction is shunted by (1 - n) and the state leaves the printed one; a miss of
        // 100 trajectory tolerances is the bar (the observed miss is about 600)
        var full = new float[N];
        System.arraycopy(t[Source.CUR], 0, full, 0, N);
        double[] ref = printedSteadyState(law);
        double worst = 0;
        for (int c = 0; c < N; c++) worst = Math.max(worst, Math.abs(ref[c] - full[c]));
        assertTrue(worst > 100 * TRAJECTORY_TOLERANCE, "drive half alone, worst " + worst);
    }

    /** The printed equation integrated in double to its steady state, for the control's reference. */
    static double[] printedSteadyState(Law law) {
        float[] w2 = smallerScaleWeights();
        double[] ref = new double[N];
        for (int step = 0; step < law.steps(); step++) {
            double[] rate = new double[N];
            for (int c = 0; c < N; c++) {
                double crossSum = 0, smallerSum = 0;
                for (int src = 0; src < N; src++) {
                    crossSum += law.w1()[src * N + c] * Math.max(ref[src], 0);
                    smallerSum += w2[src * N + c] * ref[src];
                }
                rate[c] = (-ref[c] + (1 - ref[c]) * law.input()[c] - law.k1() * crossSum - law.k2() * smallerSum) / law.tau();
            }
            for (int c = 0; c < N; c++) ref[c] += law.dt() * rate[c];
        }
        return ref;
    }
}
