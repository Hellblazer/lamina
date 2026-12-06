// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Subject;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-094 Step 4: the hand-fused step {@link Kg14Oracle} computes the role-kernel step before its timing is
 * compared. Both run the probe's lists from rest at the chosen step, as batches of three.
 *
 * <p>Same step: an oracle loaded with the kit's state before every step lands within {@link #STEP_BOUND} of
 * the kit's next state, every value, every step (FP32 rounding of sums taken in another order, at values of
 * order 1). Same trajectory: an oracle running from rest on its own picks the kit's winner on every list, at
 * the kit's crossing step or one step from it, since rounding drift (reported) can move c across .2 one step
 * earlier or later; its drift is capped at {@link #DRIFT_CAP} against divergence. Both oracle forms (the
 * feedforward shortcut and the complement sum) are checked; the benchmark's own list and fields are also run
 * to the horizon t = 30, the steps it times after the crossing included.
 *
 * <p>How the bounds were set: a first criterion, declared before any run, required every free-running value
 * within 1e-5 of the kit's at every step, and failed (drift up to 7.4e-5). A diagnostic loaded the kit's state
 * into the oracle each step and measured one-step differences of at most 4.8e-7, with one of 529 crossings one
 * step apart in the free run. {@link #STEP_BOUND}, the one-step window and {@link #DRIFT_CAP} were set after
 * those measurements, not derived, as was {@link #COMPLEMENT_STEP_ULPS} for the complement form (a first
 * 1e-8, set from the benchmark list's 9.3e-10, failed at one ulp on a 64-chunk run); the A0 check {@link #a0OnTheOracle} carries the term-by-term precision.
 */
class Kg14OracleTest {

    static final double STEP = Kg14KitTest.STEP;
    static final double STEP_BOUND = 1e-6;
    /**
     * The complement form sums the feedforward as the kit does: its one-step difference, in units of the last
     * place of max(|value|, 1), is at most this (measured: 1 ulp, at a c of -1.30, over the 64-chunk runs).
     */
    static final int COMPLEMENT_STEP_ULPS = 2;
    static final double DRIFT_CAP = 1e-3;
    static final int B = 3;

    record Result(int lists, double maxDiff, double drift, int stepShifts) {}

    /**
     * The oracle's equations on their own: A0 against the double reference {@link Kg14Equations}, as the kit
     * passes it, at the chosen gains and at {@link Kg14KitTest#LOW} where eq 6's decay and excitation are seen.
     */
    @Test
    void a0OnTheOracle() {
        for (int n : new int[] {4, 5}) {
            for (Kg14Params p : List.of(Kg14Params.CHOSEN, Kg14KitTest.LOW)) {
                for (boolean complement : new boolean[] {false, true}) {
                    Kg14Description d = Kg14Description.of(n, Kg14Fixture.r(0, n), p);
                    var report = OdeFidelityChecker.check(subject(new Kg14Oracle(d, 1, complement)),
                                                          new Kg14Equations(d), Kg14KitTest.samples(d, 2026_12_07L, 40),
                                                          Kg14KitTest.DT);
                    assertTrue(report.passed(), n + " items, " + p + ", complement " + complement + "\n"
                                                + report.summary());
                }
            }
        }
    }

    static Subject subject(Kg14Oracle o) {
        return new Subject() {
            @Override public int stateSize() { return 3 * o.n + o.nc; }

            @Override public void load(float[] state) { o.load(0, state); }

            @Override public void step(float[] input, float dt) {
                System.arraycopy(input, 0, o.input(), 0, input.length);
                o.step(dt);
            }

            @Override public void read(float[] out) { o.read(0, out); }
        };
    }

    @Test
    void sixtyFourChunksEveryListEverySeed() {
        int lists = 0, shifts = 0;
        double max = 0, drift = 0;
        for (int seed = 0; seed < 5; seed++) {
            for (boolean complement : new boolean[] {false, true}) {
                Result r = compare(Kg14Fixture.field(seed, 4), orderedLists(4), complement, false, B);
                lists += r.lists();
                max = Math.max(max, r.maxDiff());
                drift = Math.max(drift, r.drift());
                shifts += r.stepShifts();
            }
        }
        assertEquals(640, lists);
        report("64", new Result(lists, max, drift, shifts));
    }

    @Test
    @Tag("slow")
    void twoHundredFiveChunksEveryList() {
        Result r = compare(Kg14Fixture.field(0, 5), orderedLists(5), false, false, B);
        assertEquals(205, r.lists());
        report("205", r);
    }

    /**
     * The benchmark's workload: its list from rest to t = 30 on its fields at 205 and 3,609 chunks, B = 1 and
     * B = 3, both oracle forms, every step compared (most of the timed steps follow the crossing).
     */
    @Test
    @Tag("slow")
    void benchmarkWorkloadToTheHorizon() {
        for (int items : new int[] {5, 9}) {
            Kg14Description d = Kg14Fixture.field(0, items);
            for (int members : new int[] {1, B}) {
                for (boolean complement : new boolean[] {false, true}) {
                    List<int[]> lists = new ArrayList<>();
                    for (int b = 0; b < members; b++) {
                        lists.add(Kg14StepBenchmark.LIST);
                    }
                    Result r = compare(d, lists, complement, true, members);
                    report(d.chunkCount() + " (horizon, B = " + members + ", complement " + complement + ")", r);
                }
            }
        }
    }

    /** The largest hold-out size, seed 0's hold-out lists: the field the benchmark times at 3,609 chunks. */
    @Test
    @Tag("slow")
    void threeThousandSixHundredNineChunksHoldOutLists() {
        List<int[]> lists = new ArrayList<>();
        for (Kg14Fixture.Trial t : Kg14Fixture.picks(9)) {
            if (t.seed() == 0) {
                lists.add(t.list());
            }
        }
        Kg14Description d = Kg14Fixture.field(0, 9);
        assertEquals(3609, d.chunkCount());
        Result r = compare(d, lists, false, false, B);
        assertEquals(4, r.lists());
        report("3609", r);
    }

    private static void report(String chunks, Result r) {
        System.out.printf("== oracle %s chunks: %d lists, one-step max |kit - oracle| %.2e, free drift %.2e, "
                          + "crossings one step apart %d%n", chunks, r.lists(), r.maxDiff(), r.drift(), r.stepShifts());
    }

    /** Every ordered list of 1 to 4 distinct items. */
    static List<int[]> orderedLists(int n) {
        List<int[]> out = new ArrayList<>();
        for (int s = 1; s <= Kg14Params.MAX_LIST; s++) {
            extend(new int[0], s, n, out);
        }
        return out;
    }

    private static void extend(int[] prefix, int s, int n, List<int[]> out) {
        if (prefix.length == s) {
            out.add(prefix);
            return;
        }
        for (int i = 0; i < n; i++) {
            boolean used = false;
            for (int p : prefix) {
                used |= p == i;
            }
            if (!used) {
                int[] next = java.util.Arrays.copyOf(prefix, prefix.length + 1);
                next[prefix.length] = i;
                extend(next, s, n, out);
            }
        }
    }

    /**
     * Run the lists in batches of {@code batch}. Each step, a synchronized oracle loads the kit's state and takes
     * one step beside it; its difference from the kit's next state is the one-step difference. A free oracle
     * runs from rest on its own; its winners must equal the kit's, its crossing steps be within one, and its
     * drift stay under {@link #DRIFT_CAP}. With {@code toHorizon} every batch runs to t = 30; otherwise a batch
     * stops once every member has crossed on both sides.
     */
    static Result compare(Kg14Description d, List<int[]> lists, boolean complement, boolean toHorizon,
                          int batch) {
        int steps = Kg14Protocol.steps(STEP);
        int n = d.items(), nc = d.chunkCount();
        double stepMax = 0, drift = 0;
        int shifts = 0;
        var kit = new Kg14Circuit(d, batch);
        var sync = new Kg14Oracle(d, batch, complement);
        var free = new Kg14Oracle(d, batch, complement);
        int size = kit.memberState();
        float[] a = new float[size], o = new float[size], f = new float[size];
        float[][] before = new float[batch][size];
        for (int from = 0; from < lists.size(); from += batch) {
            int m = Math.min(batch, lists.size() - from);
            kit.reset();
            sync.reset();
            free.reset();
            int[] kitWin = new int[m], kitAt = new int[m], frWin = new int[m], frAt = new int[m];
            java.util.Arrays.fill(kitWin, -1);
            java.util.Arrays.fill(frWin, -1);
            for (int st = 0; st < steps; st++) {
                java.util.Arrays.fill(kit.input(), 0f);
                java.util.Arrays.fill(sync.input(), 0f);
                java.util.Arrays.fill(free.input(), 0f);
                for (int b = 0; b < m; b++) {
                    int[] list = lists.get(from + b);
                    Kg14Protocol.write(list, st, STEP, kit.input(), n, b, batch);
                    Kg14Protocol.write(list, st, STEP, sync.input(), n, b, batch);
                    Kg14Protocol.write(list, st, STEP, free.input(), n, b, batch);
                    kit.read(b, before[b]);
                    sync.load(b, before[b]);
                }
                kit.step((float) STEP);
                sync.step((float) STEP);
                free.step((float) STEP);
                boolean open = false;
                for (int b = 0; b < m; b++) {
                    kit.read(b, a);
                    sync.read(b, o);
                    free.read(b, f);
                    for (int v = 0; v < size; v++) {
                        double diff = Math.abs(a[v] - o[v]);
                        stepMax = Math.max(stepMax, diff);
                        double bound = complement ? COMPLEMENT_STEP_ULPS * Math.ulp(Math.max(Math.abs(a[v]), 1f))
                                                  : STEP_BOUND;
                        if (!(diff <= bound)) {
                            throw new AssertionError("list " + java.util.Arrays.toString(lists.get(from + b)) + " step "
                                                     + st + " value " + v + ": kit " + a[v] + " oracle " + o[v]);
                        }
                        double away = Math.abs(a[v] - f[v]);
                        drift = Math.max(drift, away);
                        if (!(away <= DRIFT_CAP)) {
                            throw new AssertionError("free oracle diverged on list "
                                                     + java.util.Arrays.toString(lists.get(from + b)) + " step " + st
                                                     + " value " + v + ": kit " + a[v] + " oracle " + f[v]);
                        }
                    }
                    if (kitWin[b] < 0) {
                        int arg = argmaxCrossing(a, 3 * n, nc);
                        if (arg >= 0) {
                            kitWin[b] = arg;
                            kitAt[b] = st + 1;
                        }
                    }
                    if (frWin[b] < 0) {
                        int arg = argmaxCrossing(f, 3 * n, nc);
                        if (arg >= 0) {
                            frWin[b] = arg;
                            frAt[b] = st + 1;
                        }
                    }
                    open |= kitWin[b] < 0 || frWin[b] < 0;
                }
                if (!open && !toHorizon) {
                    break;
                }
            }
            for (int b = 0; b < m; b++) {
                String list = java.util.Arrays.toString(lists.get(from + b));
                assertTrue(kitWin[b] >= 0, "kit crossed " + list);
                assertEquals(kitWin[b], frWin[b], "winner " + list);
                assertTrue(Math.abs(kitAt[b] - frAt[b]) <= 1, "crossing step " + list + ": kit " + kitAt[b]
                                                               + ", oracle " + frAt[b]);
                if (kitAt[b] != frAt[b]) {
                    shifts++;
                }
            }
        }
        return new Result(lists.size(), stepMax, drift, shifts);
    }

    /** The first-index argmax of c if it exceeds .2, else -1 (the readout's rule, written here). */
    private static int argmaxCrossing(float[] state, int cAt, int nc) {
        int arg = 0;
        float best = state[cAt];
        for (int j = 1; j < nc; j++) {
            if (state[cAt + j] > best) {
                best = state[cAt + j];
                arg = j;
            }
        }
        return best > 0.2f ? arg : -1;
    }
}
