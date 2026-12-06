// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Sample;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Subject;
import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-094 Step 2 gates on the kit circuit itself: A0 fidelity of eqs 2, 3 and 5 on the production class
 * against {@link ListParseEquations} (double, independent), batch members bit-identical to single runs at
 * every step, and no allocation in a step.
 */
class ListParseKitTest {

    static final float DT = 0.1f;
    static final int[][] CHUNKS = {{0}, {1, 3}, {0, 1, 2}, {2, 3, 4}, {0, 1, 2, 3, 4}, {1, 2}};

    /** A description with seeded weights: W in [.01, .91] at members, M in [.01, .91] everywhere. */
    static ListParseDescription seeded(int items, int[][] chunks, ListParseParams p, long seed) {
        Random r = new Random(seed);
        int nc = chunks.length;
        float[] w = new float[items * nc], m = new float[nc * items];
        for (int j = 0; j < nc; j++) for (int i : chunks[j]) w[i * nc + j] = 0.01f + 0.9f * r.nextFloat();
        for (int q = 0; q < m.length; q++) m[q] = 0.01f + 0.9f * r.nextFloat();
        return new ListParseDescription(items, chunks, w, m, p);
    }

    static Subject subject(ListParseKitCircuit c) {
        return new Subject() {
            @Override public int stateSize() { return c.memberState(); }
            @Override public void load(float[] state) { c.load(0, state); }
            @Override public void step(float[] input, float dt) {
                System.arraycopy(input, 0, c.input(), 0, input.length);
                c.step(dt);
            }
            @Override public void read(float[] out) { c.read(0, out); }
        };
    }

    /**
     * X and Y in [.05, .9]; each chunk in one regime: active [.02, .6], the f1 transition [1e-8, 1e-5], 0, or
     * negative [-.3, -.01]; input either silent or one item at .1. The activity slots are the X cells.
     */
    static List<Sample> samples(ListParseDescription d, long seed, int count) {
        Random r = new Random(seed);
        int n = d.items(), nc = d.chunkCount();
        int[] slots = new int[n];
        for (int i = 0; i < n; i++) slots[i] = i;
        List<Sample> out = new ArrayList<>();
        for (int k = 0; k < count; k++) {
            float[] s = new float[2 * n + nc];
            for (int i = 0; i < 2 * n; i++) s[i] = 0.05f + 0.85f * r.nextFloat();
            for (int j = 0; j < nc; j++) {
                switch (r.nextInt(4)) {
                    case 0 -> s[2 * n + j] = 0.02f + 0.58f * r.nextFloat();
                    case 1 -> s[2 * n + j] = (float) (1e-8 * Math.pow(1e3, r.nextDouble()));
                    case 2 -> s[2 * n + j] = 0f;
                    default -> s[2 * n + j] = -(0.01f + 0.29f * r.nextFloat());
                }
            }
            float[] in = new float[n];
            if (r.nextBoolean()) in[r.nextInt(n)] = 0.1f;
            out.add(new Sample("s" + k, s, in, slots));
        }
        return out;
    }

    static List<ListParseParams> variants() {
        ListParseParams p = ListParseParams.published();
        return List.of(p, p.withTopDown(true), p.withInputFromLayer6(true), p.withSelfInhibition(false),
                       p.withB(ListParseParams.TABLE3_B), p.withRectifyF1(false).withTopDown(true),
                       p.withSelfInhibition(false).withInputFromLayer6(true).withTopDown(true));
    }

    @Test
    void a0EquationsTwoThreeAndFiveOnTheProductionClass() {
        int examined = 0;
        for (ListParseParams p : variants()) {
            ListParseDescription d = seeded(5, CHUNKS, p, 94L);
            var report = OdeFidelityChecker.check(subject(new ListParseKitCircuit(d, 1)), new ListParseEquations(d),
                                                  samples(d, 2026_12_06L, 60), DT);
            assertTrue(report.passed(), p + "\n" + report.summary());
            examined += report.components();
        }
        assertEquals(variants().size() * 60 * (2 * 5 + CHUNKS.length), examined);
    }

    /** The prefix field of Figure 13 at the A.5 initial weights, with the top-down term on. */
    @Test
    void a0PrefixFieldAtInitialWeights() {
        ListParseDescription d = ListParseDescription.prefixes(6, ListParseParams.published().withTopDown(true));
        var report = OdeFidelityChecker.check(subject(new ListParseKitCircuit(d, 1)), new ListParseEquations(d),
                                              samples(d, 13L, 60), DT);
        assertTrue(report.passed(), report.summary());
    }

    /** Each wrong reading fails, in its own population only: the check is not vacuous. */
    @Test
    void a0RejectsEachWrongReading() {
        ListParseDescription d = seeded(5, CHUNKS, ListParseParams.published().withTopDown(true), 94L);
        int n = 5;
        record Case(ListParseEquations.Mutation m, int from, int to) {}
        for (Case c : List.of(new Case(ListParseEquations.Mutation.X_SURROUND_INCLUDES_SELF, 0, n),
                              new Case(ListParseEquations.Mutation.Y_WITHOUT_TOP_DOWN, n, 2 * n),
                              new Case(ListParseEquations.Mutation.C_SELF_WITHOUT_J, 2 * n, 2 * n + CHUNKS.length),
                              new Case(ListParseEquations.Mutation.C_MASKING_FLOOR_ZERO, 2 * n, 2 * n + CHUNKS.length))) {
            var report = OdeFidelityChecker.check(subject(new ListParseKitCircuit(d, 1)),
                                                  new ListParseEquations(d, c.m()), samples(d, 2026_12_06L, 60), DT);
            assertFalse(report.passed(), c.m() + " passed");
            assertTrue(report.violations().stream().allMatch(v -> v.component() >= c.from() && v.component() < c.to()),
                       c.m() + "\n" + report.summary());
        }
    }

    /**
     * Figure 13 regime (C about 1e-7): the checker's 1e-6 absolute floor would pass anything here, so dC is
     * held to 1e-3 relative.
     */
    @Test
    void smallRegimeRelative() {
        ListParseDescription d = ListParseDescription.prefixes(4, ListParseParams.published());
        ListParseEquations ref = new ListParseEquations(d);
        ListParseKitCircuit c = new ListParseKitCircuit(d, 1);
        Random r = new Random(99L);
        float dt = 1e-3f;
        float[] after = new float[c.memberState()];
        double[] rhs = new double[c.memberState()];
        int examined = 0;
        for (int trial = 0; trial < 200; trial++) {
            float[] s = new float[c.memberState()];
            for (int i = 0; i < 8; i++) s[i] = (float) (0.05 + 0.5 * r.nextDouble());
            for (int j = 0; j < 4; j++) s[8 + j] = (float) (1e-8 + 2e-7 * r.nextDouble());
            float[] in = new float[4];
            c.load(0, s);
            ref.rhs(s, in, rhs);
            c.step(dt);
            c.read(0, after);
            for (int j = 0; j < 4; j++) {
                double fd = ((double) after[8 + j] - s[8 + j]) / dt;
                assertEquals(rhs[8 + j], fd, Math.abs(rhs[8 + j]) * 1e-3 + 1e-12, "trial " + trial + " chunk " + j);
                examined++;
            }
        }
        assertEquals(800, examined);
    }

    /** Three members at different pulse phases: member m sees its list shifted by m time units. */
    @Test
    void batchMembersAreBitIdenticalToSingleRunsAtEveryStep() {
        ListParseDescription d = seeded(5, CHUNKS, ListParseParams.published().withTopDown(true), 7L);
        int M = 3, spu = 1000;
        ListParseProtocol[] protos = {new ListParseProtocol(new int[] {0, 1, 2, 3, 4}, 0.1f, 1, 5, spu),
                                      new ListParseProtocol(new int[] {3, 1, 4}, 0.1f, 2, 3, spu),
                                      new ListParseProtocol(new int[] {2, 0}, 0.1f, 1, 2, spu)};
        long[] shift = {0, spu, 2L * spu};
        ListParseKitCircuit batched = new ListParseKitCircuit(d, M);
        ListParseKitCircuit[] singles = new ListParseKitCircuit[M];
        for (int m = 0; m < M; m++) singles[m] = new ListParseKitCircuit(d, 1);
        float[] a = new float[batched.memberState()], b = new float[batched.memberState()];
        float dt = 1f / spu;
        long steps = 30L * spu;
        boolean differ = false;
        for (long s = 0; s < steps; s++) {
            for (int m = 0; m < M; m++) {
                long t = Math.max(0, s - shift[m]);
                protos[m].write(t, batched.input(), 5, m, M);
                protos[m].write(t, singles[m].input(), 5, 0, 1);
                singles[m].step(dt);
            }
            batched.step(dt);
            for (int m = 0; m < M; m++) {
                batched.read(m, a);
                singles[m].read(0, b);
                if (!java.util.Arrays.equals(a, b)) assertArrayEquals(b, a, 0f, "member " + m + " step " + s);
            }
            batched.read(0, a);
            batched.read(1, b);
            differ |= !java.util.Arrays.equals(a, b);
        }
        assertTrue(differ, "members never differed: the test would not see a cross-member read");
        for (int m = 0; m < M; m++) {
            for (int j = 0; j < CHUNKS.length; j++) {
                assertTrue(Float.isFinite(batched.c(j, m)), "member " + m + " chunk " + j);
            }
            assertTrue(batched.x(0, m) > 0f || batched.x(3, m) > 0f || batched.x(2, m) > 0f, "member " + m + " driven");
        }
    }

    @Test
    void stepDoesNotAllocate() {
        var mx = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        ListParseDescription d = seeded(5, CHUNKS, ListParseParams.published().withTopDown(true), 7L);
        ListParseProtocol p = ListParseProtocol.serial(0, 1, 2, 3, 4).withStepsPerUnit(1000);
        int M = 3, steps = 20_000;
        float[][] rows = new float[steps / 100][5 * M];
        for (int t = 0; t < rows.length; t++) for (int b = 0; b < M; b++) p.write(t * 100L, rows[t], 5, b, M);
        for (int pass = 0; pass < 4; pass++) drive(new ListParseKitCircuit(d, M), rows, steps, p.dt());
        ListParseKitCircuit c = new ListParseKitCircuit(d, M);
        long tid = Thread.currentThread().threadId();
        long before = mx.getThreadAllocatedBytes(tid);
        drive(c, rows, steps, p.dt());
        long bytes = mx.getThreadAllocatedBytes(tid) - before;
        assertEquals(0L, bytes, "bytes allocated by " + steps + " steps");
        for (int b = 0; b < M; b++) {
            assertTrue(c.x(0, b) > 0f && c.y(0, b) > 0f, "items driven in member " + b);
            assertTrue(c.c(0, b) != 0f, "chunk 0 moved in member " + b);
        }
    }

    private static void drive(ListParseKitCircuit c, float[][] rows, int steps, float dt) {
        float[] in = c.input();
        for (int s = 0; s < steps; s++) {
            System.arraycopy(rows[s / 100], 0, in, 0, in.length);
            c.step(dt);
        }
    }
}
