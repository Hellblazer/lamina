// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The read-back store and cued recall (lamina-qio): the outstar row is the fixed point of eq 8 under the commitment gate, a row changes only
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
     * {@code ∫ g Y dt / ∫ g dt}, which is what {@code learn} sets in one presentation; a2 is not what the row depends on.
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
}
