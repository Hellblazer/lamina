// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.layer;

import com.hellblazer.lamina.cortical.kernel.Signal;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Hill;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.RateGate;
import com.hellblazer.lamina.cortical.pathway.Rectified;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.SparseRows;
import com.hellblazer.lamina.cortical.pathway.SumPass;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.WeightedSum;
import org.junit.jupiter.api.Test;

import static com.hellblazer.lamina.cortical.pathway.Source.input;
import static com.hellblazer.lamina.cortical.pathway.Source.scratch;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * K55 (RDR-095 Phase 1 Step 3): a population evaluated at its equilibrium, x = (c P - f Q) / (d + e P + Q), from the
 * same terms an integrated population reads. Layer 6 (Raizada & Grossberg eqs 14-15, p. 23: decay 1, ceiling 1,
 * floor 0, Q = 0) and the layer 4 pyramids (eqs 17-18, p. 24: decay 1, ceiling 1, floor 1, Q = f(sum W+ m)).
 *
 * <p>K55 test 1: at a fixed input the closed form equals the same population ({@link Layer23}, same shunt and terms)
 * integrated to steady state, within {@value #TOLERANCE} relative (both FP32, so not the Phase 0 FP32-vs-FP64 7.52e-4);
 * the mutation that drops the floor term fails it. K55 test 2: the closed forms are the printed eqs 15 and 18.
 */
class EquilibriumPopulationTest {

    /** Same-precision identity, so far tighter than Phase 0's FP32-vs-FP64 7.52e-4; achieved agreement is ~1e-6. */
    static final double TOLERANCE = 1e-5;
    static final int CELLS = 6;
    static final int BATCH = 2;
    static final int N = CELLS * BATCH;
    // eqs 14-18, pp. 23-24
    static final float ALPHA = .5f, PHI = 2f, THETA_F = .2f, V21 = 1f, MU = 2f, NU = 1.1f, ETA_PLUS = 2.1f;

    /** INPUT: C at 0, z at N, x_V2 at 2N, att at 3N, layer 6 x at 4N, m at 5N; scratch: sum W+ m at 0. */
    static float[][] table() {
        float[] in = new float[6 * N];
        var rnd = new java.util.Random(55);
        for (int k = 0; k < in.length; k++) in[k] = .9f * rnd.nextFloat();
        float[][] t = new float[Source.TABLE_SIZE][];
        t[Source.INPUT] = in;
        t[Source.SCRATCH] = new float[N];
        t[Source.CUR] = new float[N];
        return t;
    }

    static Term[] layer6Drives() {
        return new Term[] {new Linear(ALPHA, input(0)), // alpha C
                           new Rectified(PHI, input(N), THETA_F), // phi F(z), F(z) = [z - Gamma]+
                           new Linear(V21, input(2 * N)), // V21 x_V2
                           new Linear(1f, input(3 * N))}; // att
    }

    static Term[] layer4Drives() {
        return new Term[] {new Linear(1f, input(0)), new Linear(ETA_PLUS, input(4 * N))}; // C + eta+ x
    }

    static Term[] layer4Inhibition() {
        return new Term[] {new Hill(MU, scratch(0), Signal.hill(0f, 6, (float) Math.pow(NU, 6), false))};
    }

    /** sum W+ m into scratch 0: a small ring of W+ taps over m, an ungated WeightedSum (K50). */
    static void wPlusM(float[][] t) {
        int[] start = new int[CELLS + 1];
        int[] col = new int[3 * CELLS];
        float[] val = new float[3 * CELLS];
        for (int j = 0, p = 0; j < CELLS; j++) {
            int[] src = {(j + CELLS - 1) % CELLS, j, (j + 1) % CELLS};
            java.util.Arrays.sort(src);
            for (int s : src) {
                col[p] = s;
                val[p++] = s == j ? .8f : .6f;
            }
            start[j + 1] = p;
        }
        var pass = new SumPass(new WeightedSum(new Linear(1f, input(5 * N)), new SparseRows(CELLS, CELLS, start, col, val), 0),
                               BATCH);
        pass.run(t, new float[pass.tmpSize()]);
    }

    static float[] closed(Shunt shunt, Term[] drives, Term[] inhibition, float[][] t) {
        var layer = new EquilibriumLayer(0, CELLS, shunt, drives, inhibition);
        float[] next = new float[N];
        layer.step(t, next, BATCH, .1f);
        return next;
    }

    static float[] integrated(Shunt shunt, Term[] drives, Term[] inhibition, float[][] t) {
        var layer = new Layer23(0, CELLS, shunt, drives, inhibition, new Habituated[0], RateGate.none(Source.cur(0)));
        float[] next = new float[N];
        for (int s = 0; s < 20000; s++) {
            layer.step(t, next, BATCH, .1f);
            float moved = 0f;
            for (int k = 0; k < N; k++) moved = Math.max(moved, Math.abs(next[k] - t[Source.CUR][k]));
            System.arraycopy(next, 0, t[Source.CUR], 0, N);
            if (moved < 1e-7f) return next.clone();
        }
        throw new AssertionError("no steady state in 20000 steps");
    }

    static double worst(float[] a, float[] b) {
        double e = 0;
        for (int k = 0; k < a.length; k++) e = Math.max(e, Math.abs(a[k] - b[k]) / Math.max(Math.abs(b[k]), 1e-3));
        return e;
    }

    @Test
    void layer6ClosedFormIsTheIntegratedSteadyState() {
        var t = table();
        var shunt = new Shunt(1f, 1f, 0f, 1f);
        double e = worst(closed(shunt, layer6Drives(), new Term[0], t), integrated(shunt, layer6Drives(), new Term[0], t));
        assertTrue(e <= TOLERANCE, "layer 6 relative error " + e);
    }

    @Test
    void layer4ClosedFormIsTheIntegratedSteadyState() {
        var t = table();
        wPlusM(t);
        var shunt = new Shunt(1f, 1f, 1f, 1f);
        double e = worst(closed(shunt, layer4Drives(), layer4Inhibition(), t),
                         integrated(shunt, layer4Drives(), layer4Inhibition(), t));
        assertTrue(e <= TOLERANCE, "layer 4 relative error " + e);
    }

    @Test
    void droppingTheFloorTermFails() {
        var t = table();
        wPlusM(t);
        float[] steady = integrated(new Shunt(1f, 1f, 1f, 1f), layer4Drives(), layer4Inhibition(), t);
        double e = worst(closed(new Shunt(1f, 1f, 0f, 1f), layer4Drives(), layer4Inhibition(), t), steady);
        assertTrue(e > TOLERANCE, "floor dropped, relative error only " + e);
    }

    /** K55 test 2: the closed forms are the printed eq 15, x = P / (1 + P), and eq 18, y = (P - Q) / (1 + P + Q). */
    @Test
    void closedFormsAreThePrintedEqs15And18() {
        var t = table();
        wPlusM(t);
        float[] in = t[Source.INPUT];
        float[] x = closed(new Shunt(1f, 1f, 0f, 1f), layer6Drives(), new Term[0], t);
        float[] y = closed(new Shunt(1f, 1f, 1f, 1f), layer4Drives(), layer4Inhibition(), t);
        for (int k = 0; k < N; k++) {
            double p6 = ALPHA * in[k] + PHI * Math.max(in[N + k] - THETA_F, 0) + V21 * in[2 * N + k] + in[3 * N + k];
            assertEquals(p6 / (1 + p6), x[k], 1e-6, "eq 15 at " + k);
            double w = t[Source.SCRATCH][k];
            double q = MU * Math.pow(w, 6) / (Math.pow(NU, 6) + Math.pow(w, 6));
            double p4 = in[k] + ETA_PLUS * in[4 * N + k];
            assertEquals((p4 - q) / (1 + p4 + q), y[k], 1e-6, "eq 18 at " + k);
        }
    }

    /** The additive form (e = 0) at equilibrium: x = (c P - f Q) / (d + Q). */
    @Test
    void additiveFormDropsPFromTheDenominator() {
        var t = table();
        wPlusM(t);
        var shunt = new Shunt(1f, 1f, 0f, 1f, 0f);
        double e = worst(closed(shunt, layer4Drives(), layer4Inhibition(), t),
                         integrated(shunt, layer4Drives(), layer4Inhibition(), t));
        assertTrue(e <= TOLERANCE, "additive relative error " + e);
    }

    /** Constants other than 1: decay != ceiling, floor between, time scale != 1 (which the closed form must ignore). */
    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({"0.7, 1.8, 0.4, 3, 1", "2.5, 0.5, 2, 1, 1", "0.7, 1.8, 0.4, 3, 0",
                                                  "2.5, 0.5, 1, 0.5, 0"})
    void anyShuntConstantsGiveTheIntegratedSteadyState(float decay, float ceiling, float floor, float timeScale, float e) {
        var t = table();
        wPlusM(t);
        var shunt = new Shunt(decay, ceiling, floor, timeScale, e);
        double err = worst(closed(shunt, layer4Drives(), layer4Inhibition(), t),
                           integrated(shunt, layer4Drives(), layer4Inhibition(), t));
        assertTrue(err <= 1e-5, "relative error " + err);
    }

    /** With the rate check on (surefire sets it), a denominator at or below 0 throws instead of giving a wrong x. */
    @Test
    void aNonPositiveDenominatorIsRefusedUnderTheRateCheck() {
        org.junit.jupiter.api.Assumptions.assumeTrue(RateCheck.ON, "-Dlamina.cortical.rateCheck=true");
        var t = table();
        var layer = new EquilibriumLayer(0, CELLS, new Shunt(1f, 1f, 0f, 1f), new Term[] {new Linear(-3f, input(0))},
                                         new Term[0]);
        assertThrows(IllegalStateException.class, () -> layer.step(t, new float[N], BATCH, .1f));
    }

    /** Two inhibitory terms are summed (the second, 0.5 x, is not dropped), and a nonzero offset only shifts the write. */
    @Test
    void twoInhibitoryTermsAndAnOffset() {
        var t = table();
        wPlusM(t);
        var shunt = new Shunt(.7f, 1.8f, .4f, 3f);
        Term[] inh = {layer4Inhibition()[0], new Linear(.5f, input(4 * N))};
        double err = worst(closed(shunt, layer4Drives(), inh, t), integrated(shunt, layer4Drives(), inh, t));
        assertTrue(err <= TOLERANCE, "two-term relative error " + err);
        float[] ref = closed(shunt, layer4Drives(), inh, t);
        int off = 5;
        float[] next = new float[off * BATCH + N];
        java.util.Arrays.fill(next, -7f);
        new EquilibriumLayer(off * BATCH, CELLS, shunt, layer4Drives(), inh).step(t, next, BATCH, .1f);
        for (int k = 0; k < off * BATCH; k++) assertEquals(-7f, next[k], "below the offset untouched");
        for (int k = 0; k < N; k++) assertEquals(ref[k], next[off * BATCH + k], "offset write " + k);
    }

    /** The closed form is the zero of the one shunting rate, so the two cannot drift. */
    @Test
    void shuntEquilibriumIsTheZeroOfShuntRate() {
        var rnd = new java.util.Random(57);
        for (int k = 0; k < 1000; k++) {
            float d = .1f + 2f * rnd.nextFloat(), c = .1f + 2f * rnd.nextFloat(), f = 2f * rnd.nextFloat();
            float e = rnd.nextBoolean() ? 1f : 0f, p = 3f * rnd.nextFloat(), q = 3f * rnd.nextFloat();
            float x = com.hellblazer.lamina.cortical.kernel.Kernels.shuntEquilibrium(d, c, f, e, p, q);
            float r = com.hellblazer.lamina.cortical.kernel.Kernels.shuntRate(x, d, c, f, e, p, q);
            assertTrue(Math.abs(r) <= 1e-5f * (d + c * p + f * q + 1f), "rate " + r + " at the equilibrium");
        }
    }

    /** K5 (view 095): no RateGate can reach an equilibrium population, by field or by constructor parameter. */
    @Test
    void noRateGateCanReachAnEquilibriumPopulation() {
        for (var f : EquilibriumLayer.class.getDeclaredFields()) {
            assertTrue(f.getType() != RateGate.class, "field " + f.getName() + " is a RateGate");
        }
        for (var c : EquilibriumLayer.class.getConstructors()) {
            for (var t : c.getParameterTypes()) assertTrue(t != RateGate.class, "constructor takes a RateGate");
        }
    }

    @Test
    void anEquilibriumPopulationHasNoHabituativeGatesAndNeedsADecay() {
        var layer = new EquilibriumLayer(0, CELLS, new Shunt(1f, 1f, 0f, 1f), layer6Drives(), new Term[0]);
        assertEquals(0, layer.gates().length);
        assertThrows(IllegalArgumentException.class,
                     () -> new EquilibriumLayer(0, CELLS, new Shunt(0f, 1f, 0f, 1f), layer6Drives(), new Term[0]));
    }
}
