// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.listparse.RankEquations.Mutation;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Solver tests of the item-order-rank front end (Grossberg &amp; Repin 2003, SpaN eqs A1 to A4 and A6, as engineered in
 * {@link RankParams}): the production classes ({@link ListParseRankCircuit}, {@link RankMap} and the kit layers around
 * them) against {@link RankEquations} (double, independent) one step at a time, against hand-computed equilibria with a
 * variable's inputs held, and on item lists that must receive their ranks without a code supplied from outside.
 */
class ListParseRankCircuitTest {

    static final int N = 5;
    static final int R = 4;
    static final int B = 3;
    static final RankParams RP = RankParams.engineered();
    static final int SPU = 500;

    static void load(ListParseRankCircuit c, int m, RankEquations e) {
        float[] onset = c.onset().state(), rank = c.rank().state();
        for (int i = 0; i < N; i++) {
            onset[i * B + m] = (float) e.x[i];
            onset[(N + i) * B + m] = (float) e.z[i];
        }
        onset[2 * N * B + m] = (float) e.y;
        for (int r = 0; r < R; r++) rank[r * B + m] = (float) e.p[r];
    }

    static RankEquations random(Random rng) {
        var e = new RankEquations(N, R);
        for (int i = 0; i < N; i++) {
            e.x[i] = rng.nextInt(3) == 0 ? 0 : .6 * rng.nextFloat();
            e.z[i] = .1 + .9 * rng.nextFloat();
        }
        e.y = rng.nextInt(4) == 0 ? 0 : RP.countStep() * 4.5 * rng.nextFloat(); // across the nodes' thresholds
        for (int r = 0; r < R; r++) e.p[r] = rng.nextFloat();
        return e;
    }

    static double rel(double x, double y) { return Math.abs(x - y) / Math.max(1.0, Math.abs(y)); }

    static double gap(ListParseRankCircuit c, int m, RankEquations e) {
        double worst = 0;
        for (int i = 0; i < N; i++) {
            worst = Math.max(worst, rel(c.x(i, m), e.x[i]));
            worst = Math.max(worst, rel(c.z(i, m), e.z[i]));
        }
        worst = Math.max(worst, rel(c.y(m) / RP.countStep(), e.y / RP.countStep()));
        for (int r = 0; r < R; r++) worst = Math.max(worst, rel(c.p(r, m), e.p[r]));
        return worst;
    }

    /** Step the circuit and the reference once from the same random states; the worst gap over members and trials. */
    static double oneStep(RankParams rp, Mutation mu, long seed) {
        Random rng = new Random(seed);
        double worst = 0;
        for (int trial = 0; trial < 40; trial++) {
            var c = new ListParseRankCircuit(N, R, B, rp);
            RankEquations[] ref = new RankEquations[B];
            double[][] in = new double[B][N];
            for (int m = 0; m < B; m++) {
                ref[m] = random(rng);
                load(c, m, ref[m]);
                for (int i = 0; i < N; i++) {
                    in[m][i] = rng.nextInt(3) == 0 ? .1f : 0f;
                    c.input()[i * B + m] = (float) in[m][i];
                }
            }
            double dt = 0.001;
            c.step((float) dt);
            for (int m = 0; m < B; m++) {
                ref[m].step(in[m], dt, rp, mu);
                worst = Math.max(worst, gap(c, m, ref[m]));
            }
        }
        return worst;
    }

    @Test
    void stepIsEquationsA1ToA6TermByTerm() {
        for (RankParams rp : new RankParams[] {RP, RP.withDepletion(40f), RP.withMapOffSurround(30f), RP.withMapFloor(.1f)}) {
            double gap = oneStep(rp, Mutation.NONE, 17L);
            assertTrue(gap < 2e-6, "gap " + gap + " at " + rp);
        }
    }

    @Test
    void everyMutatedReferenceIsDistinguished() {
        for (Mutation mu : Mutation.values()) {
            if (mu == Mutation.NONE) continue;
            double gap = oneStep(RP, mu, 17L);
            assertTrue(gap > 2e-5, mu + " gap only " + gap);
        }
    }

    // ---- hand-computed equilibria, one variable at a time, its inputs held by rewriting them each step ----

    @Test
    void itemActivityIsTheLeakyIntegratorOfItsInput() {
        var c = new ListParseRankCircuit(N, R, 1, RP);
        c.input()[2] = .1f;
        for (int k = 0; k < SPU; k++) c.step(1f / SPU);
        assertEquals(10.0 * .1 / 20.0, c.x(2, 0), 1e-5, "x* = g I / A of eq A1, time constant .05, 10 constants elapsed");
        assertEquals(0.0, c.x(1, 0), 0.0, "an item without input stays at 0");
    }

    @Test
    void transmitterEquilibriumUnderHeldActivity() {
        var c = new ListParseRankCircuit(N, R, 1, RP);
        for (int k = 0; k < 4 * SPU; k++) {
            c.onset().state()[0] = .05f; // x_0 held
            c.step(1f / SPU);
        }
        assertEquals(1.0 / (1.0 + 100.0 * .05), c.z(0, 0), 1e-4, "z* = B / (B + C x) of eq A2");
        assertEquals(1.0, c.z(1, 0), 1e-9, "a cell with x = 0 keeps z at 1");
    }

    @Test
    void countIntegratesTheSaturatedGatedActivity() {
        var c = new ListParseRankCircuit(N, R, 1, RP);
        for (int k = 0; k < SPU; k++) {
            c.onset().state()[0] = .05f; // x_0, z_0 held; y integrates kappa h(x z), eq A3 with Y = 0
            c.onset().state()[N] = .2f;
            c.onset().state()[1] = .05f; // x_1, z_1 held: two cells add
            c.onset().state()[N + 1] = .5f;
            c.step(1f / SPU);
        }
        double e = RP.onsetHalf();
        double expected = RP.countGain() * (.01 / (e + .01) + .025 / (e + .025));
        assertEquals(expected, c.y(0), 1e-5 * expected, "y(1) = kappa sum_i x_i z_i / (e + x_i z_i) times one time unit");
    }

    @Test
    void mapRestsAtItsEquilibriumForTheCount() {
        // hand computation of eq A6 at the zero of its rate, F = 1, G = 100, D = .05, E = .02, n = 4, beta = .05 step,
        // lead = .1 step: a node whose threshold is a tenth of a step below y has u / beta = 2 and s = 16/17
        double s = 16.0 / 17.0, d = .05, g = 100;
        var c = new ListParseRankCircuit(N, R, 1, RP);
        assertEquals(s / (d + s), c.p(0, 0), 1e-6, "rank 1 at count 0: .94955");
        assertEquals(0.0, c.p(1, 0), 1e-9, "no other rank at count 0");
        for (int k = 0; k < 30 * SPU; k++) {
            c.onset().state()[2 * N] = (float) (2 * RP.countStep()); // y held at two steps
            c.step(1f / SPU);
        }
        double s1 = Math.pow(22, 4) / (1 + Math.pow(22, 4)); // node 1: u = 1.1 step, u / beta = 22
        assertEquals(s / (d + s), c.p(2, 0), 1e-4, "rank 3 after two onsets");
        assertEquals((s1 - RP.mapFloor() * g * s) / (d + s1 + g * s), c.p(1, 0), 1e-4,
                     "rank 2 is quenched by node 3 and rests at (F s1 - E G s2) / (D + F s1 + G s2), below 0 because E exceeds F / G: -.0093");
        assertTrue(RP.mapFloor() > RP.mapOnCenter() / RP.mapOffSurround(), "E above F / G");
        assertEquals(0.0, c.p(3, 0), 1e-9, "node 4 has not reached its threshold");
    }

    // ---- the front end on lists of items ----

    /** The mass of each (item, rank) cell over a noise-free list, pulses of .1 for one unit every five. */
    static double[][] masses(int[] list, int pool, int ranks, double[] countAfter) {
        var fe = new ListParseRankCircuit(pool, ranks, 1, RP);
        var proto = new ListParseProtocol(list, 0.1f, 1, 5, SPU);
        double[][] mass = new double[pool][ranks];
        float[] out = new float[pool * ranks];
        float dt = 1f / SPU;
        long total = (long) (list.length * 5 + 5) * SPU;
        for (long s = 0; s < total; s++) {
            proto.write(s, fe.input(), pool, 0, 1);
            fe.drive(out);
            for (int r = 0; r < ranks; r++) {
                for (int i = 0; i < pool; i++) mass[i][r] += dt * out[r * pool + i];
            }
            fe.step(dt);
            if (countAfter != null && s % (5L * SPU) == 5L * SPU - 1 && s / (5L * SPU) < countAfter.length) {
                countAfter[(int) (s / (5L * SPU))] = fe.y(0);
            }
        }
        return mass;
    }

    @Test
    void eachOnsetAddsOneCountStep() {
        int[] list = {3, 1, 4, 0, 6, 2, 5};
        double[] y = new double[list.length];
        masses(list, 10, 8, y);
        for (int k = 0; k < list.length; k++) {
            assertEquals((k + 1) * RP.countStep(), y[k], .01 * RP.countStep() * (k + 1), "count after " + (k + 1) + " onsets");
        }
    }

    /** {@link #masses} at another pulse amplitude and parameter set. */
    static double[][] masses(int[] list, int pool, int ranks, float amplitude, RankParams rp, double[] countAfter) {
        var fe = new ListParseRankCircuit(pool, ranks, 1, rp);
        var proto = new ListParseProtocol(list, amplitude, 1, 5, SPU);
        double[][] mass = new double[pool][ranks];
        float[] out = new float[pool * ranks];
        float dt = 1f / SPU;
        long total = (long) (list.length * 5 + 5) * SPU;
        for (long s = 0; s < total; s++) {
            proto.write(s, fe.input(), pool, 0, 1);
            fe.drive(out);
            for (int r = 0; r < ranks; r++) {
                for (int i = 0; i < pool; i++) mass[i][r] += dt * out[r * pool + i];
            }
            fe.step(dt);
            if (countAfter != null && s % (5L * SPU) == 5L * SPU - 1 && s / (5L * SPU) < countAfter.length) {
                countAfter[(int) (s / (5L * SPU))] = fe.y(0);
            }
        }
        return mass;
    }

    /** The smallest mass an item has in its own (item, rank) cell, and the largest in any cell that is not its own. */
    static double[] diagonalAndOff(double[][] mass, int[] list, int pool, int ranks) {
        double diag = Double.MAX_VALUE, off = 0;
        for (int k = 0; k < list.length; k++) diag = Math.min(diag, mass[list[k]][k]);
        for (int i = 0; i < pool; i++) {
            for (int r = 0; r < ranks; r++) {
                boolean listed = false;
                for (int k = 0; k < list.length; k++) listed |= i == list[k] && r == k;
                if (!listed) off = Math.max(off, mass[i][r]);
            }
        }
        return new double[] {diag, off};
    }

    static final float[] AMPLITUDES = {.09f, .095f, .1f, .105f, .11f};

    @Test
    void everyItemGetsItsRankCellAtEveryAmplitudeAroundOneTenth() {
        int[] list = {3, 1, 4, 0, 6, 2, 5}; // seven items: the seventh node's threshold is the one an amplitude drift misses first
        for (float a : AMPLITUDES) {
            double[] y = new double[list.length];
            double[][] mass = masses(list, 10, 8, a, RP, y);
            for (int k = 0; k < list.length; k++) {
                assertEquals(1.0, y[k] / ((k + 1) * RP.countStep()), .01, "count after " + (k + 1) + " onsets at amplitude " + a);
            }
            double[] d = diagonalAndOff(mass, list, 10, 8);
            assertTrue(d[0] > .7 * a, "amplitude " + a + ": the weakest item carries " + d[0] + " in its cell, the plain pulse's mass is " + a);
            assertTrue(d[1] < .03 * a, "amplitude " + a + ": the largest mass outside the items' cells is " + d[1]);
        }
    }

    @Test
    void theUnsaturatedCountLosesARankCellAtAnAmplitudeOffByFivePercent() {
        // non-vacuity of the test above: the printed linear count dy/dt = sum x z (a half far above the transient, a gain equal
        // to it) counts each pulse as its mass, which goes as about the .27 power of the amplitude; at .095 an item loses its cell
        int[] list = {3, 1, 4, 0, 6, 2, 5};
        var linear = RP.withCountLaw(1000f, 1000f);
        double[] y = new double[list.length];
        double[][] atTenth = masses(list, 10, 8, .1f, linear, null);
        assertTrue(diagonalAndOff(atTenth, list, 10, 8)[0] > .7 * .1, "the linear count is tuned for .1 and holds there");
        double worst = Double.MAX_VALUE;
        for (float a : AMPLITUDES) {
            double[][] mass = masses(list, 10, 8, a, linear, y);
            worst = Math.min(worst, diagonalAndOff(mass, list, 10, 8)[0] / a);
        }
        assertTrue(worst < .5, "the linear count loses a cell at some amplitude of .09 to .11: weakest cell carries " + worst + " of the plain pulse");
    }

    @Test
    void theCountStepStaysWithinTwoPercentFromSevenHundredthsToTwoTenths() {
        int[] list = {3};
        for (float a : new float[] {.07f, .08f, .1f, .15f, .2f}) { // .05 gives .979 and .5 gives 1.04: the saturation is not complete
            double[] y = new double[1];
            masses(list, 10, 8, a, RP, y);
            assertEquals(1.0, y[0] / RP.countStep(), .02, "count step at amplitude " + a);
        }
    }

    @Test
    void everyItemIsInstatedInTheCellOfItsRankAndNowhereElse() {
        int[] list = {3, 1, 4, 0, 6, 2, 5};
        double[][] mass = masses(list, 10, 8, null);
        for (int k = 0; k < list.length; k++) {
            assertEquals(.1, mass[list[k]][k], .006, "item " + list[k] + " at rank " + (k + 1) + " carries the plain pulse's mass");
        }
        double off = 0;
        for (int i = 0; i < 10; i++) {
            for (int r = 0; r < 8; r++) {
                boolean listed = false;
                for (int k = 0; k < list.length; k++) listed |= i == list[k] && r == k;
                if (!listed) off = Math.max(off, mass[i][r]);
            }
        }
        assertTrue(off < .003, "the largest mass in a cell that no item belongs to: " + off);
    }

    @Test
    void aRepeatedItemGetsTwoCells() {
        int[] list = {3, 1, 3, 7};
        double[][] mass = masses(list, 10, 8, null);
        assertEquals(.1, mass[3][0], .006, "the repeated item at rank 1");
        assertEquals(.1, mass[3][2], .006, "and again at rank 3: a second cell, not the same one summed");
        assertTrue(mass[3][1] < .003 && mass[3][3] < .003, "and in no other rank: " + mass[3][1] + ", " + mass[3][3]);
        assertEquals(.1, mass[1][1], .006);
        assertEquals(.1, mass[7][3], .006);
    }

    @Test
    void resetRestoresTheRestState() {
        var fe = new ListParseRankCircuit(N, R, 1, RP);
        float p0 = fe.p(0, 0);
        for (int i = 0; i < N; i++) fe.input()[i] = .1f;
        for (int k = 0; k < 3 * SPU; k++) fe.step(1f / SPU);
        assertTrue(fe.y(0) > 0f && fe.z(0, 0) < 1f, "the circuit moved");
        fe.reset();
        assertEquals(0f, fe.y(0), 0f);
        assertEquals(1f, fe.z(0, 0), 0f);
        assertEquals(0f, fe.x(0, 0), 0f);
        assertEquals(p0, fe.p(0, 0), 0f);
        assertEquals(0f, fe.p(1, 0), 0f);
    }

    @Test
    void stepAndDriveAllocateNothing() {
        var mx = (com.sun.management.ThreadMXBean) java.lang.management.ManagementFactory.getThreadMXBean();
        assertTrue(mx.isThreadAllocatedMemorySupported() && mx.isThreadAllocatedMemoryEnabled(), "no per-thread counter");
        long tid = Thread.currentThread().threadId();
        long t0 = mx.getThreadAllocatedBytes(tid);
        sink = new float[1024];
        assertTrue(mx.getThreadAllocatedBytes(tid) - t0 >= 4096, "the counter missed a 4 KB allocation: the zero below would mean nothing");
        var fe = new ListParseRankCircuit(N, R, B, RP);
        float[] out = new float[N * R * B];
        for (int b = 0; b < B; b++) fe.input()[b] = .1f;
        for (int k = 0; k < 2000; k++) { // warm, and past an onset so every term has run
            fe.drive(out);
            fe.step(1f / SPU);
        }
        long before = mx.getThreadAllocatedBytes(tid);
        for (int k = 0; k < 4000; k++) {
            fe.drive(out);
            fe.step(1f / SPU);
        }
        assertEquals(0L, mx.getThreadAllocatedBytes(tid) - before, "bytes allocated by 4000 steps and drives");
        assertTrue(fe.y(0) > 0f, "the measured steps ran a live circuit");
    }

    static float[] sink;
}
