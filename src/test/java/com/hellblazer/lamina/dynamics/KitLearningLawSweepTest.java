// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import com.hellblazer.lamina.cortical.kg14.Kg14Circuit;
import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import com.hellblazer.lamina.cortical.listparse.ListParseDescription;
import com.hellblazer.lamina.cortical.listparse.ListParseKitCircuit;
import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.cortical.pathway.Precision;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static com.hellblazer.lamina.dynamics.ListParseSelectivityTest.sequences;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * One step of the kit's learning laws against a direct double-precision evaluation of the printed equations, over
 * every chunk of a field (RDR-099 Phase 4 follow-up, lamina-3xh). The Phase 1 hand cases ({@code InstarLawTest},
 * {@code OutstarLawTest}) pin a few taps; these sweeps pin all of them, so a wrong tap index, a skipped chunk or an
 * item outside the chunk dropped from the sum shows on a chunk the hand case does not have. The legacy classes that
 * served as the oracle before Phase 4 are gone; the reference here is the equation, written in this file and
 * sharing no code with the kit.
 *
 * <pre>
 *   G08 eq 6   dW_ij = a1 f2(C_j) [(1 - W_ij) d1 X_i - h1 W_ij sum_{k != i} X_k]   a1 = d1 = 1, h1 = 2, k over every item
 *   G08 eq 8   dM_ji = a2 f2(C_j) [Y_i - M_ji]                                     a2 = 1, i over every item
 *   G08 eq 7   f2(C) = C^3 / (1e-5^3 + C^3), C rectified
 *   KG14 eq 12 dW_iJ = alpha f(c_J) [(1 - W_iJ) x_i - W_iJ sum_{k != i} x_k]       alpha = .001, k over every item
 *   KG14 eq 9  f(c) = c^2 / (c^2 + .75^2), c rectified
 * </pre>
 *
 * Both sides start from the same X (and Y), the same weights and the same chunk activities and take one step; the law
 * reads the state before the step. The kit's weight is the exact value {@code hi - lo}. A step is large enough that
 * every open tap moves by far more than the tolerance, so agreement is not the vacuous kind, and a shut gate (C at or
 * below 0) leaves {@code hi} bit-equal with {@code lo} at 0.
 */
class KitLearningLawSweepTest {

    // ------------------------------------------------------------------ the printed equations, in double

    /** G08 eq 7, constants as printed. */
    static double f2(double c) {
        if (c <= 0) return 0;
        double c3 = c * c * c;
        return c3 / (1e-15 + c3);
    }

    /** KG14 eq 9, constants as printed. */
    static double f(double c) {
        if (c <= 0) return 0;
        return c * c / (c * c + .75 * .75);
    }

    /** One Euler step of {@code dW = a g [(1 - W) d x_i - h W (sum - x_i)]}; {@code sum} over every item. */
    static double instar(double w, double a, double g, double d, double h, double xi, double sum, double dt) {
        return w + dt * a * g * ((1 - w) * d * xi - h * w * (sum - xi));
    }

    static double sum(float[] x) {
        double s = 0;
        for (float v : x) s += v;
        return s;
    }

    /** The largest |kit - reference| over the taps, and the smallest |reference - start| over the moved taps. */
    static final class Margin {
        double worstError, worstRelative, minMovement = Double.POSITIVE_INFINITY;
        int taps, moved;

        void compare(double kit, double reference, double start, boolean open) {
            taps++;
            double move = Math.abs(reference - start);
            worstError = Math.max(worstError, Math.abs(kit - reference));
            if (open) {
                moved++;
                minMovement = Math.min(minMovement, move);
                worstRelative = Math.max(worstRelative, Math.abs(kit - reference) / move);
            }
        }

        @Override public String toString() {
            return String.format("%d taps, %d on open gates, worst error %.2e (%.2e of the movement), smallest movement %.2e", taps,
                                 moved, worstError, worstRelative, minMovement);
        }
    }

    // ------------------------------------------------------------------ LIST PARSE eqs 6 and 8

    static final int ITEMS = 5;
    static final float DT = 0.1f;
    /** Layer 4 X, in (0, 1). */
    static final float[] X = {.31f, .07f, .52f, .18f, .44f};
    /** Layer 6 Y. */
    static final float[] Y = {.22f, .60f, .05f, .90f, .40f};

    /** A chunk set and the chunk activities to start from. */
    record Field(String name, int[][] chunks, float[] c) {}

    static Field prefixes() {
        var chunks = new int[ITEMS][];
        for (int k = 0; k < ITEMS; k++) {
            chunks[k] = new int[k + 1];
            for (int i = 0; i <= k; i++) chunks[k][i] = i;
        }
        return new Field("prefixes", chunks, new float[] {2e-5f, 1e-5f, -.2f, .3f, 5e-5f});
    }

    static Field scattered() {
        return new Field("scattered", new int[][] {{1, 3}, {0, 2, 4}, {2}, {0, 1, 2, 3, 4}, {4, 0}},
                         new float[] {1e-5f, 3e-5f, 0f, 2e-5f, .1f});
    }

    /** The 205 chunks of 1 to 4 ordered items over five; a third shut (zero or negative), the rest at 1e-5 to 1e-4. */
    static Field all205() {
        var list = sequences(ITEMS, 1, 4);
        assertEquals(205, list.size());
        var rng = new Random(12L);
        var c = new float[list.size()];
        for (int j = 0; j < c.length; j++) {
            int kind = rng.nextInt(3);
            c[j] = kind == 0 ? (rng.nextBoolean() ? 0f : -.05f - .5f * rng.nextFloat()) : 1e-5f + 9e-5f * rng.nextFloat();
        }
        return new Field("205 chunks", list.toArray(new int[0][]), c);
    }

    /** Weights W (on the chunk's items) and M (every item) in (.05, .95), distinct per tap. */
    static ListParseDescription start(Field f) {
        int nc = f.chunks().length;
        var rng = new Random(20261209L);
        float[] w = new float[ITEMS * nc];
        float[] m = new float[nc * ITEMS];
        for (int j = 0; j < nc; j++) {
            for (int i : f.chunks()[j]) w[i * nc + j] = .05f + .9f * rng.nextFloat();
            for (int i = 0; i < ITEMS; i++) m[j * ITEMS + i] = .05f + .9f * rng.nextFloat();
        }
        return new ListParseDescription(ITEMS, f.chunks(), w, m, ListParseParams.published());
    }

    static ListParseKitCircuit stepped(ListParseDescription d, Field f) {
        var kit = new ListParseKitCircuit(d, 1, Precision.COMPENSATED);
        float[] state = new float[kit.memberState()];
        System.arraycopy(X, 0, state, 0, ITEMS);
        System.arraycopy(Y, 0, state, ITEMS, ITEMS);
        System.arraycopy(f.c(), 0, state, 2 * ITEMS, f.chunks().length);
        kit.load(0, state);
        kit.step(DT);
        return kit;
    }

    static void sweepEq6(Field f) {
        var d = start(f);
        var kit = stepped(d, f);
        int nc = f.chunks().length;
        float[] w0 = d.w();
        double all = sum(X);
        var margin = new Margin();
        var instar = kit.instar();
        var rows = instar.weights();
        double ownItemsGap = 0;
        for (int j = 0; j < nc; j++) {
            double g = f2(f.c()[j]);
            double own = 0;
            for (int i : f.chunks()[j]) own += X[i];
            assertEquals(f.chunks()[j].length, rows.start()[j + 1] - rows.start()[j], "chunk " + j + " has a tap per item");
            for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                int i = rows.column()[p];
                double before = w0[i * nc + j];
                double reference = instar(before, 1, g, 1, 2, X[i], all, DT);
                margin.compare(instar.exact(p), reference, before, g > 0);
                if (g > 0) {
                    double ownReading = instar(before, 1, g, 1, 2, X[i], own, DT); // the legacy sum over the chunk's own items
                    ownItemsGap = Math.max(ownItemsGap, Math.abs(ownReading - reference));
                } else {
                    assertEquals(Float.floatToRawIntBits(w0[i * nc + j]), Float.floatToRawIntBits(rows.value()[p]), "hi untouched, shut gate, tap " + p);
                    assertEquals(0f, instar.lo(p), 0f, "lo untouched, shut gate, tap " + p);
                }
            }
        }
        var what = "G08 eq 6 on " + f.name() + ": " + margin;
        System.out.println(what);
        assertEquals(rows.value().length, margin.taps, what);
        assertTrue(margin.worstRelative < 1e-4 && margin.worstError < 1e-6, what); // the RDR criterion is 1e-6; the movement is far above it
        assertTrue(margin.moved > 0 && margin.moved < margin.taps, "the field has open and shut gates: " + what);
        assertTrue(margin.minMovement > 1e-5, "every open tap moves by far more than the error: " + what);
        // not vacuous in the other direction: the printed sum over every item is not the sum over the chunk's own items
        assertTrue(ownItemsGap > 1e-3, "the own-items sum gives another step (largest gap " + ownItemsGap + "): " + what);
    }

    static void sweepEq8(Field f) {
        var d = start(f);
        var kit = stepped(d, f);
        int nc = f.chunks().length;
        float[] m0 = d.m();
        var margin = new Margin();
        var outstar = kit.outstar();
        int shut = 0;
        for (int j = 0; j < nc; j++) {
            double g = f2(f.c()[j]);
            for (int i = 0; i < ITEMS; i++) {
                double before = m0[j * ITEMS + i];
                double reference = before + DT * 1 * g * (Y[i] - before);
                margin.compare(outstar.exact(i * nc + j), reference, before, g > 0);
                if (g == 0) {
                    shut++;
                    assertEquals(before, outstar.exact(i * nc + j), 0.0, "shut gate leaves M_" + j + i);
                }
            }
        }
        var what = "G08 eq 8 on " + f.name() + ": " + margin;
        System.out.println(what);
        assertEquals(nc * ITEMS, margin.taps, what);
        assertTrue(margin.worstRelative < 1e-4 && margin.worstError < 1e-6, what); // the RDR criterion is 1e-6; the movement is far above it
        assertTrue(margin.moved > 0 && shut > 0, "the field has open and shut gates: " + what);
        assertTrue(margin.minMovement > 1e-5, "every open tap moves by far more than the error: " + what);
    }

    @Test
    void g08Eq6OverThePrefixChunks() { sweepEq6(prefixes()); }

    @Test
    void g08Eq6OverScatteredChunks() { sweepEq6(scattered()); }

    @Test
    void g08Eq6OverAll205Chunks() { sweepEq6(all205()); }

    @Test
    void g08Eq8OverThePrefixChunks() { sweepEq8(prefixes()); }

    @Test
    void g08Eq8OverScatteredChunks() { sweepEq8(scattered()); }

    @Test
    void g08Eq8OverAll205Chunks() { sweepEq8(all205()); }

    // ------------------------------------------------------------------ KG14 eq 12

    /** One step of .1, the same as DT: the loaded state gives decay rates up to 9.37 (a shunting cell under input), so .5 and .25 put dt times that rate past the Euler bound of 2 that RateCheck enforces. */
    static final float KG_DT = 0.1f;
    /** L = H = 0 takes the lateral inhibition out of the c layer so the step at KG_DT passes the Euler guard; eq 12 does not read E, F, L or H. */
    static final Kg14Params GAINS = new Kg14Params(1f, 10f, 0f, 0f);

    /** Chunk activities c: a third at or below 0 (shut, some negative), the rest in [.9, 1). */
    static float[] kgActivities(int nc) {
        var rng = new Random(9L);
        var c = new float[nc];
        for (int j = 0; j < nc; j++) {
            int kind = rng.nextInt(3);
            c[j] = kind == 0 ? (rng.nextBoolean() ? 0f : -.05f - .5f * rng.nextFloat()) : .9f + .1f * rng.nextFloat();
        }
        return c;
    }

    /** The kit's chunk set, every weight replaced by a distinct value in (.05, .95); the sets are the description's. */
    static Kg14Description restart(Kg14Description d, long seed) {
        int nc = d.chunkCount();
        var rng = new Random(seed);
        float[] w = new float[d.items() * nc];
        for (int j = 0; j < nc; j++) for (int i : d.sets()[j]) w[i * nc + j] = .05f + .9f * rng.nextFloat();
        return new Kg14Description(d.items(), d.sets(), d.orders(), w, d.params());
    }

    static void sweepKg14Eq12(Kg14Description d, float[] c, String name) {
        int nc = d.chunkCount();
        float[] x = {.31f, .07f, .52f, .18f, .44f};
        var kit = new Kg14Circuit(d, 1, Precision.COMPENSATED);
        float[] state = new float[kit.memberState()];
        System.arraycopy(x, 0, state, 0, ITEMS);
        java.util.Arrays.fill(state, 2 * ITEMS, 3 * ITEMS, 1f); // Z, which eq 12 does not read
        System.arraycopy(c, 0, state, 3 * ITEMS, nc);
        kit.load(0, state);
        kit.step(KG_DT);
        float[] w0 = d.w();
        double all = sum(x);
        var margin = new Margin();
        var law = kit.law();
        var rows = law.weights();
        double ownItemsGap = 0;
        for (int j = 0; j < nc; j++) {
            double g = f(c[j]);
            double own = 0;
            for (int i : d.sets()[j]) own += x[i];
            assertEquals(d.sets()[j].length, rows.start()[j + 1] - rows.start()[j], "chunk " + j + " has a tap per item");
            for (int p = rows.start()[j]; p < rows.start()[j + 1]; p++) {
                int i = rows.column()[p];
                double before = w0[i * nc + j];
                double reference = instar(before, .001, g, 1, 1, x[i], all, KG_DT);
                margin.compare(law.exact(p), reference, before, g > 0);
                if (g > 0) {
                    ownItemsGap = Math.max(ownItemsGap, Math.abs(instar(before, .001, g, 1, 1, x[i], own, KG_DT) - reference));
                } else {
                    assertEquals(Float.floatToRawIntBits(w0[i * nc + j]), Float.floatToRawIntBits(rows.value()[p]), "hi untouched, shut gate, tap " + p);
                    assertEquals(0f, law.lo(p), 0f, "lo untouched, shut gate, tap " + p);
                }
            }
        }
        var what = "KG14 eq 12 on " + name + ": " + margin;
        System.out.println(what);
        assertEquals(rows.value().length, margin.taps, what);
        assertTrue(margin.worstRelative < 1e-4 && margin.worstError < 1e-6, what); // the RDR criterion is 1e-6; the movement is far above it
        assertTrue(margin.moved > nc / 4 && margin.moved < margin.taps, "the field has open and shut gates: " + what);
        assertTrue(margin.minMovement > 1e-8, "every open tap moves by far more than the error: " + what);
        assertTrue(ownItemsGap > 1e-6, "the own-items sum gives another step (largest gap " + ownItemsGap + "): " + what);
    }

    @Test
    void kg14Eq12OverAll205Chunks() {
        var d = restart(Kg14Description.seeded(ITEMS, 5L, GAINS), 77L);
        assertEquals(205, d.chunkCount());
        sweepKg14Eq12(d, kgActivities(205), "205 chunks");
    }

    @Test
    void kg14Eq12OverScatteredChunks() {
        int[][] sets = {{1, 3}, {0, 2, 4}, {2}, {0, 1, 2, 3}, {0, 4}, {1, 2, 4}};
        int[][] orders = {{3, 1}, {2, 0, 4}, {2}, {0, 1, 2, 3}, {4, 0}, {1, 2, 4}};
        var base = new Kg14Description(ITEMS, sets, orders, restartWeights(sets), GAINS);
        sweepKg14Eq12(base, new float[] {.75f, .95f, .9f, 0f, -.3f, .99f}, "scattered chunks");
    }

    private static float[] restartWeights(int[][] sets) {
        int nc = sets.length;
        var rng = new Random(31L);
        float[] w = new float[ITEMS * nc];
        for (int j = 0; j < nc; j++) for (int i : sets[j]) w[i * nc + j] = .05f + .9f * rng.nextFloat();
        return w;
    }
}
