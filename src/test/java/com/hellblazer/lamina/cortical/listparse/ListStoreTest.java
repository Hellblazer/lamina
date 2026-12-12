// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The read-back store and cued recall (lamina-qio): the outstar row is the fixed point of eq 9 under the commitment gate, a row changes only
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
     * Eq 9, {@code dM/dt = a2 g (Y - M)}, integrated over many presentations at a small a2 reaches the gate-weighted time average
     * {@code ∫ g Y dt / ∫ g dt}, which is what {@code learn} sets in one presentation; a2 is not what the row depends on.
     */
    @Test
    void theRowIsTheFixedPointOfEq9() {
        var s = new ListStore(ITEMS);
        int[] list = {0, 1};
        var w = new ListStore.Window(0, 10);
        float[] fixed = s.fixedPoint(list, w, 1000);
        float[] limit = s.fixedPointIsEq9sLimit(list, w, 1000, 5e-3, 160); // a2 g T = .05 per presentation: (1 - .05)^160 = 3e-4
        for (int i = 0; i < ITEMS; i++) {
            assertEquals(fixed[i], limit[i], 4e-3f, "item " + i);
        }
        assertTrue(fixed[0] > fixed[1] && fixed[1] > .05f, "the primacy gradient: " + Arrays.toString(fixed));
        float[] other = s.fixedPointIsEq9sLimit(list, w, 1000, 1e-2, 120); // a different a2 gives the same row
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
        assertEquals((float) ListStore.TAP_FLOOR, s.rows(30, true)[10 * ITEMS], 0f);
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
}
