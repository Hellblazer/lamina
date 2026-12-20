// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Gates;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The read-back store and cued recall (lamina-qio): the outstar row is the time mean of Y under the commitment gate (eq 8's limit as a2 goes to 0; at the printed a2 = 1 the endpoint differs, RDR-102 erratum), a row changes only
 * for the committed chunk, and a cued chunk replays its list through the unchanged motor side, with M zeroed and with an unlearned chunk
 * replaying nothing.
 */
class ListStoreTest {

    static final int ITEMS = 6;
    static final int[][] LISTS = {{0, 1}, {1, 2, 3}, {3, 0, 4, 1}, {5, 2, 1, 4, 0}};
    static final int[] CHUNK = {10, 20, 30, 40};
    static final int SPU = 2000;

    static ListStore learned() {
        var s = new ListStore(ITEMS);
        for (int i = 0; i < LISTS.length; i++) {
            s.learn(CHUNK[i], LISTS[i], new ListStore.Window(0, 5.0 * LISTS[i].length), SPU);
        }
        return s;
    }

    /**
     * The study lever of RDR-102 critical assumption 9: with eq 3's term fed a zero f1 the row is the default path's, bit for bit, and settles in one
     * pass; fed f1 = 1 it adds drive to layer 6, so a row changes and the passes settle.
     */
    @Test
    void theTopDownLeverIsTheDefaultPathAtZeroAndChangesTheRowAtOne() {
        var w = new ListStore.Window(0, 10);
        var plain = new ListStore(ITEMS);
        plain.learn(10, LISTS[0], w, SPU);
        var off = new ListStore(ITEMS);
        var r0 = off.learnTopDown(10, LISTS[0], w, SPU, time -> 0.0, 5, 1e-6f);
        assertArrayEquals(plain.row(10), off.row(10), 0f);
        assertEquals(2, r0.passes(), "the second presentation reproduces the first and stops");
        var on = new ListStore(ITEMS);
        var r1 = on.learnTopDown(10, LISTS[0], w, SPU, time -> 1.0, 60, 1e-6f);
        assertTrue(r1.change() <= 1e-6f, "settled after " + r1.passes() + " passes, last change " + r1.change());
        float[] a = plain.row(10), b = on.row(10);
        float most = 0f;
        for (int i = 0; i < ITEMS; i++) {
            most = Math.max(most, Math.abs(a[i] - b[i]));
        }
        assertTrue(most > 0f, "eq 3's term moves the row");
    }

    /**
     * Eq 8, {@code dM/dt = a2 g (Y - M)}, integrated over many presentations at a small a2 reaches the gate-weighted time average
     * {@code ∫ g Y dt / ∫ g dt}, which is what {@code learn} sets in one presentation. This is the small-a2 limit only: at the printed a2 = 1 the endpoint of M differs from it (the erratum tests below).
     */
    @Test
    void theRowIsTheFixedPointOfEq9() {
        var s = new ListStore(ITEMS);
        int[] list = {0, 1};
        var w = new ListStore.Window(0, 10);
        float[] fixed = s.fixedPoint(list, w, 1000);
        float[] limit = s.fixedPointIsEq9sLimit(list, w, 1000, 5e-3f, 160); // a2 g T = .05 per presentation: (1 - .05)^160 = 3e-4
        for (int i = 0; i < ITEMS; i++) {
            assertEquals(fixed[i], limit[i], 4e-3f, "item " + i);
        }
        assertTrue(fixed[0] > fixed[1] && fixed[1] > .05f, "the primacy gradient: " + Arrays.toString(fixed));
        float[] other = s.fixedPointIsEq9sLimit(list, w, 1000, 1e-2f, 120); // a different a2 gives the same row
        for (int i = 0; i < ITEMS; i++) {
            assertEquals(fixed[i], other[i], 4e-3f, "item " + i);
        }
    }

    /** Y of the stored list, before each step, at the open steps of {@code w}: {@code [step][item]}, as {@code fixedPoint} reads it (eq 3, no top-down). */
    private static float[][] yTrace(int[] list, ListStore.Window w, int spu) {
        var d = ListParseDescription.of(ITEMS, new int[][] {list.clone()}, ListParseParams.published().withTopDown(false));
        var circuit = new ListParseKitCircuit(d, 1);
        circuit.reset();
        var protocol = new ListParseProtocol(list, ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, spu);
        long from = Math.round(w.from() * spu), to = Math.round(w.to() * spu);
        var y = new float[(int) (to - from)][ITEMS];
        for (long s = 0; s < to; s++) {
            if (s < protocol.steps()) {
                protocol.write(s, circuit.input(), ITEMS, 0, 1);
            } else {
                Arrays.fill(circuit.input(), 0f);
            }
            if (s >= from) {
                for (int i = 0; i < ITEMS; i++) {
                    y[(int) (s - from)][i] = circuit.y(i, 0);
                }
            }
            circuit.step(protocol.dt());
        }
        return y;
    }

    /** The time mean of the trace, per item (the slow-learning limit, and the mean of M over the presentation window at periodic state). */
    private static double[] meanOf(float[][] y) {
        double[] m = new double[ITEMS];
        for (float[] row : y) {
            for (int i = 0; i < ITEMS; i++) {
                m[i] += row[i];
            }
        }
        for (int i = 0; i < ITEMS; i++) {
            m[i] /= y.length;
        }
        return m;
    }

    /**
     * The periodic endpoint of the Euler recursion of eq 8 at g = 1, {@code M += a dt (Y - M)} over the trace repeated with M carried:
     * {@code M* = r sum_n (1-r)^(N-1-n) Y_n / (1 - (1-r)^N)}, r = a dt. In closed form from the trace, not by iterating.
     */
    private static double[] endpointOf(float[][] y, double a, int spu) {
        double r = a / spu, keep = 1.0;
        double[] acc = new double[ITEMS];
        for (float[] row : y) { // Horner: acc = (1 - r) acc + r Y_n, so the last step has weight r and the first (1-r)^(N-1) r
            for (int i = 0; i < ITEMS; i++) {
                acc[i] = (1 - r) * acc[i] + r * row[i];
            }
            keep *= 1 - r;
        }
        for (int i = 0; i < ITEMS; i++) {
            acc[i] /= 1 - keep;
        }
        return acc;
    }

    /**
     * lamina-i8p, RDR-102 erratum. Eq 8 prints a2 = 1 (p. 098), and at a2 = 1 over a presentation of ten units the row that repeated
     * presentations settle at is the periodic endpoint, which weights recent Y more than early Y. The stored row is the time mean, the
     * slow-learning limit. Same order of the list's items, different ratios: the first item stands 2.8 times the second in the mean and 1.4 times
     * in the endpoint. The production Y of {@code ListParseKitCircuit} is the input of both, and the explicit eq 8 of
     * {@code fixedPointIsEq9sLimit} at a2 = 1 agrees with the closed form.
     */
    @Test
    void theRowIsTheTimeMeanAndNotTheEndpointAtTheA2ThatEq8Prints() {
        var s = new ListStore(ITEMS);
        int[] list = {0, 1};
        var w = new ListStore.Window(0, 10);
        float[] stored = s.fixedPoint(list, w, SPU);
        float[][] y = yTrace(list, w, SPU);
        double[] mean = meanOf(y), end = endpointOf(y, ListParseParams.OUTSTAR_RATE, SPU);
        float[] explicit = s.fixedPointIsEq9sLimit(list, w, SPU, ListParseParams.OUTSTAR_RATE, 5); // exp(-10) per presentation: settled
        for (int i = 0; i < 2; i++) {
            assertEquals(mean[i], stored[i], 2e-4, "the stored row is the mean of Y, item " + i);
            assertEquals(end[i], explicit[i], 2e-4, "explicit eq 8 at a2 = 1 is the closed-form endpoint, item " + i);
        }
        double[] m = end.clone(), cycle = new double[ITEMS]; // M started at the endpoint, carried through one presentation at a2 = 1: its mean is the mean of Y
        for (float[] row : y) {
            for (int i = 0; i < ITEMS; i++) {
                cycle[i] += m[i] / y.length;
                m[i] += ListParseParams.OUTSTAR_RATE / SPU * (row[i] - m[i]);
            }
        }
        for (int i = 0; i < 2; i++) {
            assertEquals(mean[i], cycle[i], 1e-5, "the window mean of the periodic M is the mean of Y, item " + i);
            assertEquals(end[i], m[i], 1e-5, "and M returns to the endpoint after the presentation, item " + i);
        }
        assertTrue(mean[0] > mean[1] && end[0] > end[1], "same order");
        assertTrue(end[0] / end[1] < .6 * (mean[0] / mean[1]), "ratios differ: " + mean[0] / mean[1] + " against " + end[0] / end[1]);
        assertTrue(end[1] > 1.5 * mean[1], "the later item gains the most: " + mean[1] + " to " + end[1]);
    }

    /**
     * The rows of lists of two to five items, in list order, as the mean the store writes and as the periodic endpoint at a2 = 1 (recomputed
     * here from the production Y; the tolerance is 5e-4 of the row; the stored row, {@code ListStore.fixedPoint}, is checked against the mean for every length). The order of every row is the same in both; the gradient flattens, the
     * first-to-last ratio of the five-item row from 10.2 to 2.0.
     */
    @Test
    void theMeanAndTheEndpointOfListsOfTwoToFiveItems() {
        double[][] mean = {{.226928, .080990}, {.267577, .146645, .053192}, {.296293, .191328, .106228, .039291},
                           {.316563, .222916, .145408, .082114, .030986}};
        double[][] end = {{.311897, .216013}, {.361713, .296465, .211120}, {.389208, .334925, .280406, .206262},
                          {.399619, .353686, .308894, .265474, .201807}};
        var report = new java.util.ArrayList<String>(java.util.List.of("length\titem\tstored\tmean_of_Y\tendpoint_at_a2_1"));
        for (int k = 0; k < LISTS.length; k++) {
            int[] list = LISTS[k];
            var w = new ListStore.Window(0, 5.0 * list.length);
            float[][] y = yTrace(list, w, SPU);
            double[] m = meanOf(y), e = endpointOf(y, ListParseParams.OUTSTAR_RATE, SPU);
            float[] stored = new ListStore(ITEMS).fixedPoint(list, w, SPU); // what the store writes, for every length
            for (int n = 0; n < list.length; n++) {
                report.add(String.format(java.util.Locale.ROOT, "%d\t%d\t%.6f\t%.6f\t%.6f", list.length, n + 1, stored[list[n]], m[list[n]], e[list[n]]));
                assertEquals(mean[k][n], stored[list[n]], 5e-4, "the stored row is the mean, length " + list.length + " item " + n);
                assertEquals(m[list[n]], stored[list[n]], 2e-4, "the stored row is the mean of the production Y, length " + list.length + " item " + n);
                assertEquals(mean[k][n], m[list[n]], 5e-4, "mean, length " + list.length + " item " + n);
                assertEquals(end[k][n], e[list[n]], 5e-4, "endpoint, length " + list.length + " item " + n);
                if (n > 0) {
                    assertTrue(m[list[n - 1]] > m[list[n]] && e[list[n - 1]] > e[list[n]], "same order, length " + list.length + " at " + n);
                }
            }
            double rm = m[list[0]] / m[list[list.length - 1]], re = e[list[0]] / e[list[list.length - 1]];
            assertTrue(re < rm / 1.9, "the ratio of first to last falls, length " + list.length + ": " + rm + " to " + re);
            if (list.length == 5) {
                assertEquals(10.2, rm, .1);
                assertEquals(2.0, re, .05);
            }
        }
        // the record of ledger row r102-05: rewrite it with -Dliststore.out=docs/list-store-recall/mean-and-endpoint.tsv
        String out = System.getProperty("liststore.out");
        if (out != null) {
            try {
                java.nio.file.Files.write(java.nio.file.Path.of(out), report);
            } catch (java.io.IOException x) {
                throw new java.io.UncheckedIOException(x);
            }
        }
    }

    /** The endpoint tends to the mean as a2 goes to 0: the distance falls with a2 and is small where the existing check ran (a2 = 5e-3). */
    @Test
    void theEndpointTendsToTheMeanAsA2GoesToZero() {
        int[] list = {0, 1};
        var w = new ListStore.Window(0, 10);
        float[][] y = yTrace(list, w, SPU);
        double[] mean = meanOf(y);
        double last = Double.MAX_VALUE;
        for (double a : new double[] {1, 1e-1, 1e-2, 1e-3, 1e-4}) {
            double[] end = endpointOf(y, a, SPU);
            double d = Math.max(Math.abs(end[0] - mean[0]), Math.abs(end[1] - mean[1]));
            assertTrue(d < last, "a2 " + a + ": distance " + d + " after " + last);
            last = d;
        }
        assertTrue(last < 1e-3 * mean[0], "at a2 = 1e-4 the endpoint is within 1e-3 of the mean, relative: " + last);
    }

    @Test
    void aRowDoesNotDependOnTheStep() {
        var s = new ListStore(ITEMS);
        var w = new ListStore.Window(0, 15);
        float[] a = s.fixedPoint(LISTS[1], w, 2000), b = s.fixedPoint(LISTS[1], w, 20000);
        for (int i = 0; i < ITEMS; i++) {
            assertEquals(b[i], a[i], 2e-3f, "item " + i);
        }
    }

    @Test
    void onlyTheCommittedChunkLearns() {
        var s = new ListStore(ITEMS);
        float[] before = s.row(99);
        s.learn(10, LISTS[0], new ListStore.Window(0, 10), SPU);
        s.learn(20, LISTS[1], new ListStore.Window(0, 15), SPU);
        assertArrayEquals(before, s.row(99), "an uncommitted chunk's row is untouched");
        assertTrue(s.learned(10) && s.learned(20) && !s.learned(99));
        float[] r10 = s.row(10);
        s.learn(20, LISTS[1], new ListStore.Window(0, 15), SPU); // the same list again replaces its row and leaves chunk 10's alone
        assertArrayEquals(r10, s.row(10));
        assertEquals(0.001f, s.row(99)[0], 0f);
        float[] m = s.rows(30, false);
        assertArrayEquals(r10, Arrays.copyOfRange(m, 10 * ITEMS, 11 * ITEMS), "the matrix carries the row at its chunk");
        assertEquals(0.001f, m[5 * ITEMS], 0f);
        assertEquals(ListStore.TAP_FLOOR, s.rows(30, true)[10 * ITEMS], 0f);
    }

    @Test
    void aChunkCannotBeGivenAListOfAnotherItemSet() {
        var s = new ListStore(ITEMS);
        s.learn(10, LISTS[0], new ListStore.Window(0, 10), SPU);
        try {
            s.learn(10, LISTS[1], new ListStore.Window(0, 15), SPU);
            throw new AssertionError("expected a refusal");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("item set"));
        }
    }

    /** The chunk of KG14's field with these items, in this order (the first one of that set). */
    static int chunkOf(Kg14Description d, int[] list) {
        int[] set = list.clone();
        Arrays.sort(set);
        for (int j = 0; j < d.chunkCount(); j++) {
            if (Arrays.equals(d.sets()[j], set)) {
                return j;
            }
        }
        throw new IllegalArgumentException(Arrays.toString(list));
    }

    /**
     * KG14's chunk cell, cued with working memory empty, drives eq 3's term through its own activity and f1; the rows learned under the
     * chunk's commitment replay the list, and M = 0 and a cued chunk that learned nothing replay nothing.
     */
    @Test
    void aCuedChunkReplaysItsListAndTheControlsReplayNothing() {
        var field = Kg14Description.seeded(ITEMS, 3, Kg14Params.CHOSEN, Kg14Params.LIST_CAP);
        var s = new ListStore(ITEMS);
        int k = LISTS.length;
        int[] cells = new int[k + 1];
        for (int i = 0; i < k; i++) {
            cells[i] = chunkOf(field, LISTS[i]);
            s.learn(cells[i], LISTS[i], new ListStore.Window(0, 5.0 * LISTS[i].length), SPU);
        }
        cells[k] = chunkOf(field, new int[] {2, 3});
        var r = ListRecall.standard(MotorParams.working());
        int nc = field.chunkCount();
        int[][][] out = r.run(field, cells, new ListRecall.Readout[] {new ListRecall.Readout(s.rows(nc, false), false), new ListRecall.Readout(s.rows(nc, true), false)}, 7);
        for (int i = 0; i < k; i++) {
            assertArrayEquals(LISTS[i], out[0][i], "list " + Arrays.toString(LISTS[i]));
        }
        assertEquals(0, out[0][k].length, "an unlearned chunk replays nothing");
        for (int[] z : out[1]) {
            assertEquals(0, z.length, "M = 0 replays nothing");
        }
    }

    /**
     * The open loop (RDR-102, Scope Verification): KG14's field does not read layer 6, so its trajectory is the cue's alone and one run of it serves
     * every readout. Two runs of the same cue, the same field and the same noise differ only in M, so in the state layer 6 reaches: the learned rows,
     * and a matrix of ones that drives every item to near 1. The cued cell's c and the sum of c over every chunk must agree bit for bit at every
     * step. They differ if layer 6 reaches the field by any route (the item input, a chunk cell's state, the cue). The two runs must also perform
     * differently, so the comparison is not between two runs of the same layer 6.
     */
    @Test
    void theFieldDoesNotDependOnLayer6() {
        var field = Kg14Description.seeded(ITEMS, 3, Kg14Params.CHOSEN, Kg14Params.LIST_CAP);
        var s = new ListStore(ITEMS);
        int nc = field.chunkCount(), cell = chunkOf(field, LISTS[2]);
        s.learn(cell, LISTS[2], new ListStore.Window(0, 5.0 * LISTS[2].length), SPU);
        float[] ones = new float[nc * ITEMS];
        Arrays.fill(ones, 1f);
        var r = ListRecall.standard(MotorParams.working()).withSteps(1000);
        var learnedTrace = new ListRecall.FieldTrace();
        var onesTrace = new ListRecall.FieldTrace();
        int[] withRows = r.run(field, new int[] {cell}, new ListRecall.Readout[] {new ListRecall.Readout(s.rows(nc, false), false)}, 7, learnedTrace)[0][0];
        int[] withOnes = r.run(field, new int[] {cell}, new ListRecall.Readout[] {new ListRecall.Readout(ones, false)}, 7, onesTrace)[0][0];
        assertArrayEquals(LISTS[2], withRows, "the learned rows replay the list");
        assertTrue(!Arrays.equals(withRows, withOnes), "a matrix of ones performs something else: " + Arrays.toString(withOnes));
        assertArrayEquals(learnedTrace.cued[0], onesTrace.cued[0], 0f, "the cued cell's c does not depend on layer 6");
        assertArrayEquals(learnedTrace.sum[0], onesTrace.sum[0], 0f, "the field's total c does not depend on layer 6");
    }

    /**
     * KG14's chunk cell is bistable (eq 6's self-excitation): a cue held 15 units takes the cued cell high, and it stays high after the cue is
     * released, which is why the read-back lasts past the cue and the cue need not be held to the end (README, "Before the study: the levers").
     * The cell's c at the last step of the run (95 units after the cue is released) is above .9.
     */
    @Test
    void theCuedChunkCellHoldsAfterTheCueIsReleased() {
        var field = Kg14Description.seeded(ITEMS, 3, Kg14Params.CHOSEN, Kg14Params.LIST_CAP);
        int cell = chunkOf(field, LISTS[2]);
        var s = new ListStore(ITEMS);
        s.learn(cell, LISTS[2], new ListStore.Window(0, 5.0 * LISTS[2].length), SPU);
        var r = ListRecall.standard(MotorParams.working()).withSteps(1000);
        var trace = new ListRecall.FieldTrace();
        r.run(field, new int[] {cell}, new ListRecall.Readout[] {new ListRecall.Readout(s.rows(field.chunkCount(), false), false)}, 7, trace);
        float[] c = trace.cued[0];
        int released = (int) (r.cueUnits() * 1000);
        assertTrue(c[released - 1] > .9f, "high at the release: " + c[released - 1]);
        assertTrue(c[c.length - 1] > .9f, "still high 95 units after the release: " + c[c.length - 1]);
        System.out.println("cued cell c at release " + c[released - 1] + ", at the end " + c[c.length - 1]);
    }

    /** A cue that leaves c below f1's half-activation point (1e-6) reads nothing back. */
    @Test
    void aWeakCueReadsNothingBack() {
        var field = Kg14Description.seeded(ITEMS, 3, Kg14Params.CHOSEN, Kg14Params.LIST_CAP);
        var s = new ListStore(ITEMS);
        int cell = chunkOf(field, LISTS[2]);
        s.learn(cell, LISTS[2], new ListStore.Window(0, 5.0 * LISTS[2].length), SPU);
        var weak = ListRecall.standard(MotorParams.working()).withCue(1e-9f, 15f);
        var rd = new ListRecall.Readout[] {new ListRecall.Readout(s.rows(field.chunkCount(), false), false)};
        assertEquals(0, weak.run(field, new int[] {cell}, rd, 1)[0][0].length);
    }
    /**
     * The float running mean {@code M += (Y - M)/k} is the time average {@code ∫ Y dt / ∫ dt}: against the same average summed in double
     * over the same circuit trajectory, at the study's step (dt 5e-5, 200,000 open steps), the row agrees to 1e-5 of its largest tap.
     */
    @Test
    void theFloatRunningMeanIsTheDoubleTimeAverage() {
        int[] list = {0, 1};
        int spu = ListParseProtocol.STEPS_PER_UNIT;
        var w = new ListStore.Window(0, 10);
        var params = ListParseParams.published();
        var s = new ListStore(ITEMS);
        float[] fixed = s.fixedPoint(list, w, spu);
        var circuit = new ListParseKitCircuit(ListParseDescription.of(ITEMS, new int[][] {{0, 1}}, params.withTopDown(false)), 1);
        circuit.reset();
        var protocol = new ListParseProtocol(list, ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, spu);
        double[] sum = new double[ITEMS];
        long to = Math.round(w.to() * spu);
        for (long k = 0; k < to; k++) {
            protocol.write(k, circuit.input(), ITEMS, 0, 1);
            for (int i = 0; i < ITEMS; i++) {
                sum[i] += circuit.y(i, 0);
            }
            circuit.step(protocol.dt());
        }
        double top = 0;
        for (double v : sum) {
            top = Math.max(top, v / to);
        }
        for (int i = 0; i < ITEMS; i++) {
            assertEquals(Math.max(sum[i] / to, ListStore.TAP_FLOOR), fixed[i], 1e-5 * top, "item " + i);
        }
    }

    /** Bytes the calling thread has allocated; the step loops of the store and of recall must not add to it as steps are added. */
    private static long allocated() {
        return ((com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean()).getCurrentThreadAllocatedBytes();
    }

    /** More steps allocate no more: the allocation of a run is its construction, not its steps (CLAUDE.md, numerical computing first). */
    @Test
    void theStepsOfStoreAndRecallAllocateNothing() {
        var s = new ListStore(ITEMS);
        var w = new ListStore.Window(0, 10);
        s.fixedPoint(LISTS[0], w, 1000); // warm the classes and the JIT before measuring
        long a0 = allocated();
        s.fixedPoint(LISTS[0], w, 1000);
        long a1 = allocated();
        s.fixedPoint(LISTS[0], w, 4000); // 30,000 more open steps
        long a2 = allocated();
        assertEquals(a1 - a0, a2 - a1, 4096, "ListStore.fixedPoint: bytes at 1000 steps per unit " + (a1 - a0) + ", at 4000 " + (a2 - a1));

        var field = Kg14Description.seeded(ITEMS, 3, Kg14Params.CHOSEN, Kg14Params.LIST_CAP);
        int cell = chunkOf(field, LISTS[1]);
        s.learn(cell, LISTS[1], new ListStore.Window(0, 15), SPU);
        var rd = new ListRecall.Readout[] {new ListRecall.Readout(s.rows(field.chunkCount(), false), false)};
        var r = ListRecall.standard(MotorParams.working());
        r.withSteps(500).run(field, new int[] {cell}, rd, 1);
        long b0 = allocated();
        r.withSteps(500).run(field, new int[] {cell}, rd, 1);
        long b1 = allocated();
        r.withSteps(1000).run(field, new int[] {cell}, rd, 1); // 55,000 more steps
        long b2 = allocated();
        assertEquals(b1 - b0, b2 - b1, 65536, "ListRecall.run: bytes at 500 steps per unit " + (b1 - b0) + ", at 1000 " + (b2 - b1));
    }

    // ------------------------------------------------------------------ the b1 store (lamina-uii.1.4.4, RDR-103 reading b1)

    private static final int B1_SPU = 500; // engineering: the step size of ResonantListTest's store tests, a quarter of the study's
    private static final float B1_TOLERANCE = 1e-6f; // RDR-103 line 417, as RDR-102's TD_TOLERANCE
    private static final int B1_PASSES = 60; // RDR-103 line 417
    private static final java.util.function.IntFunction<ListStore.Window> B1_WINDOW = len -> new ListStore.Window(0, 5.0 * len);

    private static ResonantList b1Loop() {
        return new ResonantList(ResonantListTest.recall(B1_SPU), ResonantListTest.FIXTURE_GAIN, ResonantListTest.FULL);
    }

    private static boolean onList(int[] list, int item) {
        return Arrays.stream(list).anyMatch(x -> x == item);
    }

    /** The chunks of the field that carry this item set, in index order: one for each order of the set, the twins of {@code list}. */
    private static int[] twinsOf(Kg14Description field, int[] list) {
        int[] set = list.clone();
        Arrays.sort(set);
        return java.util.stream.IntStream.range(0, field.chunkCount()).filter(j -> Arrays.equals(field.sets()[j], set)).toArray();
    }

    /**
     * Key Discovery 22, by construction of the H form: an item not on the list has Y exactly 0 through the presentation, so its tap is the floor
     * and no more. A tap above the floor off the list is the fault. Controls: the on-list taps are well above the floor, and the same draw without
     * the H form puts a tap above the floor on an item not on the list (the assertion has something to catch).
     */
    @Test
    void everyOffListTapOfAB1RowIsExactlyTheFloor() {
        var field = ResonantListTest.field();
        int[][] lists = {LISTS[0], LISTS[1]};
        int[][] committed = {{chunkOf(field, lists[0])}, {chunkOf(field, lists[1])}};
        var s = new ListStore(ITEMS);
        s.learnResonantDraw(b1Loop(), field, lists, committed, B1_WINDOW, B1_SPU, B1_PASSES, B1_TOLERANCE);
        for (int i = 0; i < lists.length; i++) {
            float[] row = s.row(committed[i][0]);
            for (int item = 0; item < ITEMS; item++) {
                boolean on = onList(lists[i], item);
                if (on) {
                    assertTrue(row[item] > 1e-3f, "list " + i + " item " + item + " is on the list: " + row[item]);
                } else {
                    assertEquals(ListStore.TAP_FLOOR, row[item], 0f, "list " + i + " item " + item + " is not on the list");
                }
            }
        }
        var plain = new ListStore(ITEMS);
        var noH = new ResonantList(ResonantListTest.recall(B1_SPU), ResonantListTest.FIXTURE_GAIN, new ResonantList.Options(true, Kg14Gates.ON, false));
        plain.learnResonantDraw(noH, field, lists, committed, B1_WINDOW, B1_SPU, B1_PASSES, B1_TOLERANCE);
        float off = 0f;
        for (int i = 0; i < lists.length; i++) {
            float[] row = plain.row(committed[i][0]);
            for (int item = 0; item < ITEMS; item++) {
                if (!onList(lists[i], item)) {
                    off = Math.max(off, row[item]);
                }
            }
        }
        assertTrue(off > ListStore.TAP_FLOOR, "without the H form an off-list tap is above the floor: " + off);
    }

    /**
     * The passes and the last change are reported for every row, as {@code TopDownRow} does: the list index, the chunk, passes in 2 to 59 (it stops when it settles, short of the cap), a last
     * change within the tolerance when the row settled, the row stored equal to the row reported last, and the first presentation's row (from the
     * A.5 initial weight) different from it.
     */
    @Test
    void passesAndChangeAreReportedForEveryRow() {
        var field = ResonantListTest.field();
        int[][] lists = {LISTS[0], LISTS[1]};
        int[][] committed = {{chunkOf(field, lists[0])}, {chunkOf(field, lists[1])}};
        var s = new ListStore(ITEMS);
        var log = s.learnResonantDraw(b1Loop(), field, lists, committed, B1_WINDOW, B1_SPU, B1_PASSES, B1_TOLERANCE);
        assertEquals(2, log.size(), "one row for each committed chunk");
        for (int k = 0; k < log.size(); k++) {
            var r = log.get(k);
            assertEquals(k, r.list());
            assertEquals(committed[k][0], r.chunk());
            assertTrue(r.row().passes() >= 2 && r.row().passes() < B1_PASSES, "list " + k + " passes " + r.row().passes());
            assertTrue(r.row().change() <= B1_TOLERANCE, "list " + k + " settled after " + r.row().passes() + " passes, last change " + r.row().change());
            assertArrayEquals(r.row().last(), s.row(r.chunk()), 0f);
            assertFalse(Arrays.equals(r.row().first(), r.row().last()), "list " + k + ": the loop changes the row after the first presentation");
        }
    }

    /**
     * A row still changing at the pass cap is used as it stands, with its passes and last change reported; it is not a failure (the reading of
     * lamina-uii.1.4.3). At one pass the row is the first presentation's, its change from the initial weight is far above the tolerance, and the
     * rows of the lists after it are still learned.
     */
    @Test
    void anUnsettledRowIsUsedAsItStandsAndReported() {
        var field = ResonantListTest.field();
        int[][] lists = {LISTS[0], LISTS[1]};
        int[][] committed = {{chunkOf(field, lists[0])}, {chunkOf(field, lists[1])}};
        var s = new ListStore(ITEMS);
        var log = s.learnResonantDraw(b1Loop(), field, lists, committed, B1_WINDOW, B1_SPU, 1, B1_TOLERANCE);
        assertEquals(2, log.size(), "an unsettled row does not stop the draw");
        for (var r : log) {
            assertEquals(1, r.row().passes());
            assertTrue(r.row().change() > B1_TOLERANCE, "unsettled: last change " + r.row().change());
            assertArrayEquals(r.row().first(), r.row().last(), 0f);
            assertArrayEquals(r.row().last(), s.row(r.chunk()), 0f, "the row is used as it stands");
        }
    }

    /**
     * Twins are the chunks of one item set that differ in order ({0,1} and {1,0}), both committed to one list. They settle one at a time in chunk-index
     * order whatever order the draw names them in, each with the rows already learned in place: the log lists the lower index first, naming them
     * either way gives the same rows bit for bit, and the second twin's row is the row a single call makes with the first twin's row in the store.
     * Control: settled the other way round the first twin's row is not the same (the order is observable).
     */
    @Test
    void twinsSettleOneAtATimeInChunkIndexOrderWhateverOrderTheyAreNamedIn() {
        var field = ResonantListTest.field();
        int[] tw = twinsOf(field, LISTS[0]);
        assertEquals(2, tw.length, "the field has two chunks of the item set {0,1}");
        int[][] one = {LISTS[0]};
        var a = new ListStore(ITEMS);
        var logA = a.learnResonantDraw(b1Loop(), field, one, new int[][] {{tw[1], tw[0]}}, B1_WINDOW, B1_SPU, B1_PASSES, B1_TOLERANCE);
        var b = new ListStore(ITEMS);
        b.learnResonantDraw(b1Loop(), field, one, new int[][] {{tw[0], tw[1]}}, B1_WINDOW, B1_SPU, B1_PASSES, B1_TOLERANCE);
        assertEquals(tw[0], logA.get(0).chunk(), "the lower chunk index settles first");
        assertEquals(tw[1], logA.get(1).chunk());
        assertArrayEquals(a.row(tw[0]), b.row(tw[0]), 0f);
        assertArrayEquals(a.row(tw[1]), b.row(tw[1]), 0f);
        var seq = new ListStore(ITEMS);
        seq.learnResonant(b1Loop(), field, tw[0], LISTS[0], B1_WINDOW.apply(2), B1_SPU, B1_PASSES, B1_TOLERANCE);
        assertArrayEquals(a.row(tw[0]), seq.row(tw[0]), 0f);
        seq.learnResonant(b1Loop(), field, tw[1], LISTS[0], B1_WINDOW.apply(2), B1_SPU, B1_PASSES, B1_TOLERANCE);
        assertArrayEquals(a.row(tw[1]), seq.row(tw[1]), 0f, "the second twin settles with the first twin's row in place");
        var rev = new ListStore(ITEMS);
        rev.learnResonant(b1Loop(), field, tw[1], LISTS[0], B1_WINDOW.apply(2), B1_SPU, B1_PASSES, B1_TOLERANCE);
        rev.learnResonant(b1Loop(), field, tw[0], LISTS[0], B1_WINDOW.apply(2), B1_SPU, B1_PASSES, B1_TOLERANCE);
        assertFalse(Arrays.equals(a.row(tw[0]), rev.row(tw[0])), "settled second, the lower twin's row is not the one it gets settled first");
    }

    /**
     * The lists of a draw settle in the draw's order with the rows learned so far in place: the second list's row is the row of a single call made
     * on a store that holds the first list's row, and not the row of the same call on an empty store.
     */
    @Test
    void theListsOfADrawSettleInOrderWithTheEarlierRowsInPlace() {
        var field = ResonantListTest.field();
        int[][] lists = {LISTS[0], LISTS[1]};
        int c0 = chunkOf(field, lists[0]), c1 = chunkOf(field, lists[1]);
        var draw = new ListStore(ITEMS);
        draw.learnResonantDraw(b1Loop(), field, lists, new int[][] {{c0}, {c1}}, B1_WINDOW, B1_SPU, B1_PASSES, B1_TOLERANCE);
        var inPlace = new ListStore(ITEMS);
        inPlace.learnResonant(b1Loop(), field, c0, lists[0], B1_WINDOW.apply(2), B1_SPU, B1_PASSES, B1_TOLERANCE);
        inPlace.learnResonant(b1Loop(), field, c1, lists[1], B1_WINDOW.apply(3), B1_SPU, B1_PASSES, B1_TOLERANCE);
        assertArrayEquals(draw.row(c0), inPlace.row(c0), 0f);
        assertArrayEquals(draw.row(c1), inPlace.row(c1), 0f, "the second row is the one made with the first row in place");
        var alone = new ListStore(ITEMS);
        alone.learnResonant(b1Loop(), field, c1, lists[1], B1_WINDOW.apply(3), B1_SPU, B1_PASSES, B1_TOLERANCE);
        assertFalse(Arrays.equals(draw.row(c1), alone.row(c1)), "an empty store gives the second list another row: the rows in place are read");
    }

    /** A chunk's row is its item set's: a list of another item set is refused before any presentation, as {@code learn} refuses it. */
    @Test
    void aChunkOfAnotherItemSetIsRefusedByTheB1Store() {
        var field = ResonantListTest.field();
        var s = new ListStore(ITEMS);
        int c = chunkOf(field, LISTS[0]);
        try {
            s.learnResonant(b1Loop(), field, c, LISTS[1], B1_WINDOW.apply(3), B1_SPU, B1_PASSES, B1_TOLERANCE);
            throw new AssertionError("expected a refusal");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("item set"), expected.getMessage());
        }
        assertEquals(0, s.learnedChunks());
    }
}
