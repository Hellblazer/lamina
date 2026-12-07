// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.kernel.Signal;
import com.hellblazer.lamina.cortical.layer.Layer23;
import com.hellblazer.lamina.cortical.layer.Shunt;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Hill;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Rectified;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.SumPass;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Reference;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Sample;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Subject;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-095 Phase 1 Step 1 (ART-q1c2.2.4): the kit's additive drive form (K51, {@code e = 0}) integrates Raizada &
 * Grossberg 2001 eqs 19 and 21 term by term, through the production classes.
 *
 * <p>Eq 19, the layer 4 interneurons: {@code (1/delta_m) dm/dt = -m + eta- x - m f(sum W- m)}, with f of eq 16,
 * {@code f(w) = mu w^n / (nu^n + w^n)}. Eq 21, the layer 2/3 interneurons: {@code (1/delta_s) ds/dt = -s + sum H F(z)
 * + a_inhib att - s sum_r T- s}, with F of eq 13, {@code F(z) = [z - Gamma]+}. Both are the kit's shunt with decay 1,
 * ceiling 1, floor 0, {@code e = 0} and time scale {@code 1/delta}; the drive P and the inhibition Q are kit terms, the
 * lateral sums production {@link SumPass}es into scratch. Both populations are hosted by {@link Layer23}, a kit role
 * chosen for its term list, not for anatomy: Layer4 takes a single off-surround and cannot carry eq 19's inhibition
 * (RDR-095 Gap 1; K54 withdrawn). Floors are 0 in both equations, so no floor term is exercised here; the e = 1
 * cARTWORD gates cover floors. The lattice is a random dense weight matrix, not the paper's
 * kernels: the claim here is the form of the equation, and a dense matrix with every weight nonzero shows a wrong
 * index where a sparse kernel could hide it. Constants are the printed ones ({@link LaminartEquations}).
 *
 * <p>The reference right-hand side is FP64 and written from the equations, not from the kit; eq 21's T- sum reads the
 * printed 2 by 2 matrix itself, not the lattice fixture the kit is given, so the orientation convention {@code T-[r][k]}
 * (source r, target k) is checked. The {@code e = 1} form (the {@code -x P} term restored) must fail against the same
 * reference on most components, so the check sees the term K51 removes. Tolerance is the checker's A0 bar (relative
 * 1e-3, absolute 1e-6), not the Phase 0 trajectory bound: this is a one-step quotient against the instantaneous right-hand
 * side, and the absolute bar holds only for states below 1 (FP32 half-ulp over dt), which {@link #samples} enforces.
 */
class ShuntAdditiveFormTest {

    private static final int CELLS = 24; // a 3 by 4 lattice, two orientations; the layout is immaterial to the form
    private static final int BATCH = 2;
    private static final int N = CELLS * BATCH;
    private static final float DT = OdeFidelityChecker.DEFAULT_DT;

    // ---------------------------------------------------------------- shared harness

    /** A population stepped by one Layer23 after its lateral sums are run into scratch. */
    private record Rig(Layer23 layer, SumPass[] passes, int scratchSize, int inputSize) {

        Subject subject() {
            float[][] table = new float[Source.TABLE_SIZE][];
            table[Source.CUR] = new float[N];
            table[Source.SCRATCH] = new float[scratchSize];
            table[Source.OTHER_CUR] = new float[1];
            table[Source.OTHER_SCRATCH] = new float[1];
            table[Source.INPUT] = new float[inputSize];
            int tmp = 0;
            for (SumPass p : passes) tmp = Math.max(tmp, p.tmpSize());
            float[] scratchTmp = new float[tmp];
            float[] next = new float[N];
            return new Subject() {
                @Override public int stateSize() { return N; }

                @Override public void load(float[] state) { System.arraycopy(state, 0, table[Source.CUR], 0, N); }

                @Override public void step(float[] input, float dt) {
                    System.arraycopy(input, 0, table[Source.INPUT], 0, inputSize);
                    for (SumPass p : passes) p.run(table, scratchTmp);
                    System.arraycopy(table[Source.CUR], 0, next, 0, N);
                    layer.step(table, next, BATCH, dt);
                    System.arraycopy(next, 0, table[Source.CUR], 0, N);
                }

                @Override public void read(float[] out) { System.arraycopy(table[Source.CUR], 0, out, 0, N); }
            };
        }
    }

    /** Dense nonnegative weights, {@code [source][target]}, every entry nonzero, rows summing to about {@code 1.17 scale}. */
    private static float[] dense(long seed, float scale) {
        Random r = new Random(seed);
        float[] w = new float[CELLS * CELLS];
        for (int k = 0; k < w.length; k++) w[k] = (0.2f + r.nextFloat()) * 2f * scale / (1.2f * CELLS);
        return w;
    }

    /** {@code sum_i w[i][j] v[i b]} in FP64, the reference's own lateral sum. */
    private static double lateral(float[] w, float[] v, int j, int b) {
        double acc = 0;
        for (int i = 0; i < CELLS; i++) acc += (double) w[i * CELLS + j] * v[i * BATCH + b];
        return acc;
    }

    /** Random states with every cell active and different, so the sampling mandate holds and cross-cell terms show. */
    private static List<Sample> samples(long seed, int inputSize, float hi) {
        Random r = new Random(seed);
        int[] slots = new int[N];
        for (int k = 0; k < N; k++) slots[k] = k;
        var out = new ArrayList<Sample>();
        for (int s = 0; s < 40; s++) {
            float[] state = new float[N];
            for (int k = 0; k < N; k++) {
                state[k] = 0.05f + hi * r.nextFloat();
                assertTrue(state[k] < 1f, "the 1e-6 absolute bar holds only for states below 1");
            }
            float[] in = new float[inputSize];
            for (int k = 0; k < inputSize; k++) in[k] = r.nextFloat();
            out.add(new Sample("s" + s, state, in, slots));
        }
        return out;
    }

    // ---------------------------------------------------------------- eq 19

    /** Below f's knee (sum W- m about 0.6, f about 0.08) and past it (sum W- m about 1.9, f about 1.9). */
    private static final float[] W_MINUS = dense(19, (float) LaminartEquations.NU);
    private static final float[] W_MINUS_SAT = dense(190, 3f * (float) LaminartEquations.NU);

    private static Rig eq19(float e) {
        return eq19(e, W_MINUS);
    }

    /** Eq 19 on the kit: P = eta- x (x the layer 6 cells of eq 15, in the input buffer); Q = f(sum W- m), from scratch. */
    private static Rig eq19(float e, float[] wMinus) {
        Shunt shunt = new Shunt(1f, 1f, 0f, (float) (1 / LaminartEquations.DELTA_M), e);
        float h2 = (float) Math.pow(LaminartEquations.NU, LaminartEquations.NEXP);
        Signal f = Signal.hill(0f, (int) LaminartEquations.NEXP, h2, false);
        Term[] drive = {new Linear((float) LaminartEquations.ETA_MINUS, Source.input(0))};
        Term[] inhibition = {new Hill((float) LaminartEquations.MU, Source.scratch(0), f)};
        var pass = new SumPass(new WeightedSum(new Linear(1f, Source.cur(0)), wMinus, CELLS, CELLS, 0), BATCH);
        var layer = new Layer23(0, CELLS, shunt, drive, inhibition, new Habituated[0], RateGate.none(Source.cur(0)));
        return new Rig(layer, new SumPass[] {pass}, N, N);
    }

    private static final Reference EQ19 = eq19Reference(W_MINUS);

    /** Eq 19 as printed, FP64. */
    private static Reference eq19Reference(float[] wMinus) {
        return (state, input, out) -> {
        double mu = LaminartEquations.MU, nu6 = Math.pow(LaminartEquations.NU, LaminartEquations.NEXP);
        for (int j = 0; j < CELLS; j++) {
            for (int b = 0; b < BATCH; b++) {
                int k = j * BATCH + b;
                double w = lateral(wMinus, state, j, b);
                double wn = Math.pow(w, LaminartEquations.NEXP);
                double fw = mu * wn / (nu6 + wn);
                double m = state[k];
                out[k] = LaminartEquations.DELTA_M * (-m + LaminartEquations.ETA_MINUS * input[k] - m * fw);
            }
        }
        };
    }

    @Test
    void eq19IntegratesTermByTermAtEZero() {
        var report = OdeFidelityChecker.check(eq19(0f).subject(), EQ19, samples(190, N, 0.9f), DT);
        assertTrue(report.passed(), report.summary());
    }

    @Test
    void eq19IntegratesPastTheKneeOfF() {
        var report = OdeFidelityChecker.check(eq19(0f, W_MINUS_SAT).subject(), eq19Reference(W_MINUS_SAT),
                                              samples(191, N, 0.9f), DT);
        assertTrue(report.passed(), report.summary());
    }

    @Test
    void eq19RefusesTheShuntingFormAtEOne() {
        var report = OdeFidelityChecker.check(eq19(1f).subject(), EQ19, samples(190, N, 0.9f), DT);
        assertRefused(report, "e = 1 restores -m eta- x and must not match eq 19");
    }

    /** The control fails on most components, not on one: the removed term is present at every cell with P > 0. */
    private static void assertRefused(OdeFidelityChecker.Report report, String what) {
        assertTrue(report.components() > 0, what + ": nothing examined");
        assertTrue(report.violations().size() > report.components() / 2, what + ": " + report.summary());
    }

    // ---------------------------------------------------------------- eq 21

    private static final float[] H = dense(21, 1f);
    private static final float[] T_MINUS = tMinus();

    /** T- of eq 21 on the lattice: the printed 2 by 2 orientation matrix at each position, zero across positions. */
    private static float[] tMinus() {
        int pos = CELLS / 2;
        float[] w = new float[CELLS * CELLS];
        for (int r = 0; r < 2; r++) {
            for (int k = 0; k < 2; k++) {
                for (int p = 0; p < pos; p++) {
                    w[(r * pos + p) * CELLS + (k * pos + p)] = (float) LaminartEquations.T_MINUS[r][k];
                }
            }
        }
        return w;
    }

    /**
     * Eq 21 on the kit: P = sum H F(z) + a_inhib att, Q = sum_r T- s. The input buffer holds z at 0 and att at N; the
     * H F(z) sum goes to scratch 0, the T- s sum to scratch N.
     */
    private static Rig eq21(float e) {
        Shunt shunt = new Shunt(1f, 1f, 0f, (float) (1 / LaminartEquations.DELTA_S), e);
        Term[] drive = {new Linear(1f, Source.scratch(0)),
                        new Linear((float) LaminartEquations.A_INHIB, Source.input(N))};
        Term[] inhibition = {new Linear(1f, Source.scratch(N))};
        var hf = new SumPass(new WeightedSum(new Rectified(1f, Source.input(0), (float) LaminartEquations.THETA_F), H,
                                             CELLS, CELLS, 0), BATCH);
        var ts = new SumPass(new WeightedSum(new Linear(1f, Source.cur(0)), T_MINUS, CELLS, CELLS, N), BATCH);
        var layer = new Layer23(0, CELLS, shunt, drive, inhibition, new Habituated[0], RateGate.none(Source.cur(0)));
        return new Rig(layer, new SumPass[] {hf, ts}, 2 * N, 2 * N);
    }

    /** Eq 21 as printed, FP64. */
    private static final Reference EQ21 = (state, input, out) -> {
        float[] fz = new float[N];
        for (int k = 0; k < N; k++) fz[k] = (float) Math.max(input[k] - LaminartEquations.THETA_F, 0);
        for (int j = 0; j < CELLS; j++) {
            for (int b = 0; b < BATCH; b++) {
                int k = j * BATCH + b;
                double s = state[k];
                double p = lateral(H, fz, j, b) + LaminartEquations.A_INHIB * input[N + k];
                int r = j / (CELLS / 2), pos = j % (CELLS / 2); // target orientation k = r here, position pos
                double q = 0;
                for (int src = 0; src < 2; src++) {
                    q += LaminartEquations.T_MINUS[src][r] * state[(src * (CELLS / 2) + pos) * BATCH + b];
                }
                out[k] = LaminartEquations.DELTA_S * (-s + p - s * q);
            }
        }
    };

    @Test
    void eq21IntegratesTermByTermAtEZero() {
        var report = OdeFidelityChecker.check(eq21(0f).subject(), EQ21, samples(210, 2 * N, 0.9f), DT);
        assertTrue(report.passed(), report.summary());
    }

    @Test
    void eq21RefusesTheShuntingFormAtEOne() {
        var report = OdeFidelityChecker.check(eq21(1f).subject(), EQ21, samples(210, 2 * N, 0.9f), DT);
        assertRefused(report, "e = 1 restores -s P and must not match eq 21");
    }
}
