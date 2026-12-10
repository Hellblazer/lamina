// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.pathway.Precision;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker;
import com.hellblazer.lamina.dynamics.fidelity.Subjects;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Hand cases of KG14's chunk field on {@link Kg14Circuit}, Kazerounian &amp; Grossberg 2014 eqs 6-10 and 12
 * (pp. 10-11), as the legacy {@code MaskingFieldSolverTest} ran them before RDR-099 Phase 4 deleted the legacy
 * class. The A0 comparison against the double reference, with its wrong-reading controls, is {@code Kg14KitTest}'s.
 *
 * <p>Hand field: items {0,1}; chunk 0 codes {0} with weight 1; chunk 1 codes {0,1} with weights (.6, .4). Item
 * activities {@code x = (.2, .1)}, gates {@code Z = 1}, activities {@code c = (.5, .3)}, gains the literal print
 * {@code E = F = L = H = 1}. The numbers were worked on paper from the printed equations; the kit's off-surround
 * reads every item outside J ({@code Σ_{k∉J} x_k Z_k}, RDR-094 discoveries 12 and 13), where the legacy field read
 * a different set, so the chunk-0 and the off-surround values below are recomputed for it.
 *
 * <p>Derivatives are {@code (after - before)/dt} from one Euler step of dt = 2^-7: the step is the exact map
 * {@code s' = s + dt RHS(s)} with every term evaluated at the pre-step state.
 *
 * <p>Legacy tests with no kit equivalent, dropped: the f and g signal functions as methods (the kit's are Hill
 * kernels inside the circuit; the half-maxima .75 and 1, the exponent 2 and the rectification are pinned by the
 * wrong-reading controls of {@code Kg14KitTest.a0RejectsEachWrongReading}); the legacy options for the time scale,
 * unrectified signals and E, F, L, H as free parameters (the kit's time scale 4 and its rectifiers are fixed, and
 * E, F, L, H are read from the description, {@code Kg14KitTest.a0AtOtherGains}); the {@code allSequences} factory and
 * its noise vector (the kit builds fields from {@link Kg14Description#of}); the three {@code a0_*} tests that
 * compared the legacy class against {@code MaskingFieldEq6} (the same comparison on the kit class is
 * {@code Kg14KitTest.a0EquationsTwoThreeSixSevenOnTheProductionClass}).
 */
class Kg14FieldHandTest {

    private static final Kg14Params PRINT = new Kg14Params(1f, 1f, 1f, 1f);
    private static final float DT = (float) Math.scalb(1.0, -7);
    private static final int[][] SETS = {{0}, {0, 1}};

    private static Kg14Description hand(Kg14Params p) {
        // [item][chunk]: chunk 0 = {0} weight 1; chunk 1 = {0, 1} weights (.6, .4)
        return new Kg14Description(2, SETS, SETS, new float[] {1f, 0.6f, 0f, 0.4f}, p);
    }

    /** State {@code [x, y, Z, c]}. */
    private static void load(Kg14Circuit c, float[] x, float[] z, float[] cc) {
        int n = x.length;
        var s = new float[c.memberState()];
        System.arraycopy(x, 0, s, 0, n);
        System.arraycopy(z, 0, s, 2 * n, n);
        System.arraycopy(cc, 0, s, 3 * n, cc.length);
        c.load(0, s);
    }

    private static float[] read(Kg14Circuit c) {
        var out = new float[c.memberState()];
        c.read(0, out);
        return out;
    }

    /** d/dt of the whole state by one Euler step, silent input. */
    private static double[] derivative(Kg14Circuit c) {
        var before = read(c);
        Arrays.fill(c.input(), 0f);
        c.step(DT);
        var after = read(c);
        var d = new double[before.length];
        for (int q = 0; q < d.length; q++) d[q] = ((double) after[q] - before[q]) / DT;
        return d;
    }

    @Test
    @DisplayName("Eq(6) by hand: dc/dt on the two-chunk field equals the paper arithmetic")
    void eq6_byHand() {
        var c = new Kg14Circuit(hand(PRINT), 1);
        load(c, new float[] {0.2f, 0.1f}, new float[] {1f, 1f}, new float[] {0.5f, 0.3f});
        // f(w) = w^2/(w^2 + .75^2), g(w) = w^2/(w^2 + 1): f(.5) = .307692, f(.3) = .137931, g(.5) = .2, g(.3) = .082569
        // chunk 0 ({0}, |J| = 1): bu = .2*1 = .2 ; off-surround = x1 Z1 = .1 (item 1 is outside J)
        //   denominator = |K0|(1+|K0∩J0|) + |K1|(1+|K1∩J0|) = 1*2 + 2*2 = 6
        //   masking = (.2*1*2 + .082569*2*2)/6 = .730275/6 = .121713
        //   exc = 3*.2 + 30*1*.307692 = 9.830769 ; (1-c) exc = 4.915385
        //   inh = E (c+F)(L .1 + H .121713) = 1.5*.221713 = .332570
        //   dc0/dt = (-.5*.5 + 4.915385 - .332570)/4 = 1.083204
        // chunk 1 ({0,1}, |J| = 2): bu = .2*.6 + .1*.4 = .16 ; off-surround 0 (no item outside J)
        //   denominator = 1*(1+1) + 2*(1+2) = 8 ; masking = (.2*1*2 + .082569*2*3)/8 = .895413/8 = .111927
        //   exc = 3*.16 + 30*2*.137931 = 8.755862 ; (1-c) exc = 6.129103 ; inh = 1.3*.111927 = .145505
        //   dc1/dt = (-.5*.3 + 6.129103 - .145505)/4 = 1.458400
        var d = derivative(c);
        assertEquals(1.083204, d[6], 1e-4);
        assertEquals(1.458400, d[7], 1e-4);
    }

    @Test
    @DisplayName("Eq(7) by hand: dZ/dt = eps(1-Z) - Z(lambda x + mu x^2)")
    void eq7_byHand() {
        var c = new Kg14Circuit(hand(PRINT), 1);
        load(c, new float[] {0.2f, 0.1f}, new float[] {1f, 1f}, new float[] {0.5f, 0.3f});
        var d = derivative(c);
        // Z = 1: dZ0/dt = .01*0 - 1*(.1*.2 + 3*.04) = -.14 ; dZ1/dt = -(.1*.1 + 3*.01) = -.04
        assertEquals(-0.14, d[4], 1e-4);
        assertEquals(-0.04, d[5], 1e-4);
    }

    @Test
    @DisplayName("Eq(7): the gate relaxes to eps/(eps + lambda x + mu x^2) under constant activity")
    void eq7_equilibrium() {
        var c = new Kg14Circuit(hand(PRINT), 1);
        var x = new float[] {0.5f, 0f};
        var z = new float[] {1f, 1f};
        for (int s = 0; s < 4000; s++) {
            var st = read(c);
            z[0] = st[4];
            z[1] = st[5];
            load(c, x, z, new float[] {0f, 0f});                  // x held, Z carried
            Arrays.fill(c.input(), 0f);
            c.step(0.01f);
        }
        float expected = 0.01f / (0.01f + 0.1f * 0.5f + 3f * 0.25f); // .0123457
        assertEquals(expected, read(c)[4], 1e-4f);
        assertEquals(1f, read(c)[5], 1e-6f, "an unstimulated gate stays at 1");
    }

    @Test
    @DisplayName("Self-inclusion: a lone chunk inhibits itself through the recurrent sum (k = j is in both sums)")
    void selfInclusion() {
        var one = new Kg14Description(1, new int[][] {{0}}, new int[][] {{0}}, new float[] {1f}, PRINT);
        var c = new Kg14Circuit(one, 1);
        load(c, new float[] {0f}, new float[] {1f}, new float[] {0.6f});
        // x = 0. denominator = |J|(1+|J∩J|) = 2 and numerator = g(c)*1*2, so masking = g(.6) = .264706
        //   dc/dt = (-.5*.6 + .4*30*f(.6) - 1.6*g(.6))/4 = (-.3 + 4.682927 - .423529)/4 = .989849
        // A self-excluding sum would have masking 0 and give (-.3 + 4.682927)/4 = 1.095732.
        var d = derivative(c);
        assertEquals(0.989849, d[3], 1e-4);
        assertTrue(Math.abs(d[3] - 1.095732) > 0.05, "must differ from the self-excluded value");
    }

    @Test
    @DisplayName("Fixed denominator: inactive chunks still count in the normalization")
    void fixedDenominator() {
        var c = new Kg14Circuit(hand(PRINT), 1);
        load(c, new float[] {0f, 0f}, new float[] {1f, 1f}, new float[] {0.5f, 0f}); // chunk 1 silent: g(0) = 0
        // numerator for chunk 0 = .2*1*2 = .4 ; the denominator stays 6 (not 2 over the active set)
        //   masking = .4/6 = .066667 ; dc0/dt = (-.25 + .5*30*.307692 - 1.5*.066667)/4 = 1.066346
        // an active-set denominator would give masking .2 and dc0/dt = 1.016346
        assertEquals(1.066346, derivative(c)[6], 1e-4);
        // and the denominator does not move with activity: with c1 = .9, g(.9) = .447514,
        //   masking0 = (.4 + .447514*4)/6 = .365009 ; dc0/dt = (-.25 + .5*30*.307692 - 1.5*.365009)/4 = .954468
        load(c, new float[] {0f, 0f}, new float[] {1f, 1f}, new float[] {0.5f, 0.9f});
        assertEquals(0.954468, derivative(c)[6], 1e-4);
    }

    @Test
    @DisplayName("Feedforward off-surround is the sum over the items outside J, shunted by E(c+F)")
    void feedforwardOffSurround() {
        var one = new Kg14Description(2, new int[][] {{0}}, new int[][] {{0}}, new float[] {1f, 0f}, PRINT);
        var c = new Kg14Circuit(one, 1);
        load(c, new float[] {0.2f, 0.1f}, new float[] {1f, 1f}, new float[] {0f});
        // x = (.2, .1): bu = .2 ; the item outside J = {0} is item 1, so ff = .1 ; c = 0 so f = g = 0, masking 0
        //   dc/dt = (0 + 1*(3*.2) - 1*(0+1)*(1*.1))/4 = (.6 - .1)/4 = .125
        // (the legacy field read ff = .25 here: its sum ran over every item through a weight it had learned.)
        assertEquals(0.125, derivative(c)[2 * 3], 1e-5);
    }

    // ------------------------------------------------------------------ Eq(8)

    @Test
    @DisplayName("Eq(8): p_|J| = p sqrt((|J|+1)/(|J|-1)), p = 3/(10 sqrt 3); weights sum to 1 with r on the simplex")
    void eq8_weights() {
        assertEquals(0.17320508, Kg14Params.P, 1e-7);
        assertEquals(0.3, Kg14Params.P * Math.sqrt(3.0), 1e-6);                  // s = 2: p*sqrt(3)
        assertEquals(0.24494897, Kg14Params.P * Math.sqrt(2.0), 1e-6);           // s = 3: p*sqrt(2)
        assertEquals(0.2236068, Kg14Params.P * Math.sqrt(5.0 / 3.0), 1e-6);      // s = 4: p*sqrt(5/3)
        double[][] r = {null, null, {0.7, 0.3}, {0.5, 0.3, 0.2}, {0.4, 0.3, 0.2, 0.1}};
        var d = Kg14Description.of(4, r, PRINT);
        int nc = d.chunkCount();
        for (int s = 2; s <= 4; s++) {
            int j = 0;
            while (d.chunkSize(j) != s) j++;                                       // the first chunk of s items: identity order
            double p = Kg14Params.P * Math.sqrt((s + 1.0) / (s - 1.0));
            double sum = 0;
            for (int q = 0; q < s; q++) {
                double w = d.w()[d.sets()[j][q] * nc + j];
                sum += w;
                // invert eq 8: r_i = (W_i - (1/s)(1 - p_s)) / p_s
                assertEquals(r[s][q], (w - (1.0 / s) * (1 - p)) / p, 1e-5, "r recovered at s=" + s + " item " + q);
            }
            assertEquals(1.0, sum, 1e-6, "sum of weights is 1 at s=" + s);
        }
        assertEquals(1f, d.w()[0 * nc + 0], 0f, "a singleton has weight 1");
        assertThrows(IllegalArgumentException.class,
                     () -> Kg14Description.of(4, new double[][] {null, null, {0.7, 0.4}, {0.5, 0.3, 0.2}, {0.4, 0.3, 0.2, 0.1}}, PRINT));
    }

    @Test
    @DisplayName("The printed fields: 64 chunks (4 items), 205 (5 items); every chunk's weights sum to 1")
    void publishedFieldGeometry() {
        var f4 = Kg14Description.seeded(4, 1L, PRINT);
        var f5 = Kg14Description.seeded(5, 1L, PRINT);
        assertEquals(64, f4.chunkCount());
        assertEquals(205, f5.chunkCount());
        for (var f : new Kg14Description[] {f4, f5}) {
            int nc = f.chunkCount();
            for (int j = 0; j < nc; j++) {
                float s = 0;
                var member = new HashSet<Integer>();
                for (int i : f.sets()[j]) member.add(i);
                for (int i = 0; i < f.items(); i++) {
                    s += f.w()[i * nc + j];
                    if (!member.contains(i)) assertEquals(0f, f.w()[i * nc + j], 0f, "no synapse outside the chunk");
                }
                assertEquals(1f, s, 1e-5f, "chunk " + j);
            }
        }
        // the |J|! orderings of one item set carry the |J|! permutations of the noise vector
        var seen = new HashSet<String>();
        int nc = f4.chunkCount();
        for (int j = 0; j < nc; j++) {
            if (!Arrays.equals(f4.sets()[j], new int[] {0, 1, 2})) continue;
            seen.add(String.format("%.6f/%.6f/%.6f", f4.w()[0 * nc + j], f4.w()[1 * nc + j], f4.w()[2 * nc + j]));
        }
        assertEquals(6, seen.size(), "3! distinct weight patterns over the set {0,1,2}");
    }

    @Test
    @DisplayName("Chunks at non-zero start positions ([2,6) and [3,6)) are expressible and the production step matches the equations")
    void nonZeroStartPositions() {
        int[][] sets = {{2, 3, 4, 5}, {3, 4, 5}};
        var w = new float[12];                                                     // [item][chunk]
        for (int i = 2; i <= 5; i++) w[i * 2] = 0.25f;
        for (int i = 3; i <= 5; i++) w[i * 2 + 1] = 1f / 3;
        var d = new Kg14Description(6, sets, sets, w, PRINT);
        assertEquals(0f, d.w()[0 * 2 + 0], 0f);
        assertEquals(0f, d.w()[2 * 2 + 1], 0f);
        // weight on an item outside a chunk's set is refused
        var bad = w.clone();
        bad[0] = 0.1f;
        assertThrows(IllegalArgumentException.class, () -> new Kg14Description(6, sets, sets, bad, PRINT));
        // overlap 3, denominators 32 and 28 (4*(1+4) + 3*(1+3), 4*(1+3) + 3*(1+3)) enter the reference by its own loops
        var report = OdeFidelityChecker.check(Subjects.kg14(new Kg14Circuit(d, 1)), new Kg14Equations(d),
                                              Kg14KitTest.samples(d, 5L, 20), Kg14KitTest.DT);
        assertTrue(report.passed(), report.summary());
    }

    // ------------------------------------------------------------------ Eq(12)

    @Test
    @DisplayName("Eq(12) by hand: dW_ij/dt = alpha f(c_j)[(1-W_ij) x_i - W_ij sum_{k!=i} x_k], exact weights; a shut gate learns nothing")
    void eq12_byHand() {
        var c = new Kg14Circuit(hand(PRINT), 1, Precision.COMPENSATED);
        load(c, new float[] {0.2f, 0.1f}, new float[] {1f, 1f}, new float[] {0f, 0.3f});
        var law = c.law();
        var rows = law.weights();
        var before = new double[rows.value().length];
        for (int p = 0; p < before.length; p++) before[p] = law.exact(p);
        Arrays.fill(c.input(), 0f);
        c.step(1f / 128);
        // chunk 1: f(.3) = .137931 ; W_01 = .6 : .001*.137931*((.4)*.2 - .6*.1) = .001*.137931*.02 = 2.7586e-6
        //                                W_11 = .4 : .001*.137931*((.6)*.1 - .4*.2) = .001*.137931*(-.02) = -2.7586e-6
        // chunk 0 at c = 0: f(0) = 0, so nothing learns
        int seen = 0;
        for (int j = 0; j < rows.rows(); j++) {
            for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                double dw = (law.exact(p) - before[p]) * 128;
                int item = rows.column()[p];
                if (j == 0) assertEquals(0.0, dw, 0.0, "chunk 0 gate is shut");
                else if (item == 0) { assertEquals(2.7586e-6, dw, 1e-7); seen++; }
                else { assertEquals(-2.7586e-6, dw, 1e-7); seen++; }
            }
        }
        assertEquals(2, seen);
        // frozen circuit: no law
        assertNull(new Kg14Circuit(hand(PRINT), 1).law());
    }
}
