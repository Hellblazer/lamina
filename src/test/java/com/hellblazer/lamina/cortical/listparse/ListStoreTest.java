// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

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
        s.addUnlearned(99, new int[] {2, 3});
        float[] before = s.row(0);
        s.learn(10, LISTS[0], new ListStore.Window(0, 10), SPU);
        s.learn(20, LISTS[1], new ListStore.Window(0, 15), SPU);
        assertArrayEquals(before, s.row(s.cell(99)), "an uncommitted chunk's row is untouched");
        assertEquals(0, s.cell(10) < 0 ? 1 : 0);
        assertTrue(s.learned(s.cell(10)) && s.learned(s.cell(20)) && !s.learned(s.cell(99)));
        float[] r10 = s.row(s.cell(10));
        s.learn(20, LISTS[1], new ListStore.Window(0, 15), SPU); // the same list again replaces its row and leaves chunk 10's alone
        assertArrayEquals(r10, s.row(s.cell(10)));
        assertEquals(0.001f, s.row(s.cell(99))[0], 0f);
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

    @Test
    void aCuedChunkReplaysItsListAndTheControlsReplayNothing() {
        var s = learned();
        int control = s.addUnlearned(50, new int[] {2, 3});
        int k = LISTS.length;
        int[] cells = new int[k + 1];
        for (int i = 0; i < k; i++) {
            cells[i] = s.cell(CHUNK[i]);
        }
        cells[k] = control;
        var r = ListRecall.standard(MotorParams.working());
        int[][] out = r.run(s.description(false), cells, 7);
        for (int i = 0; i < k; i++) {
            assertArrayEquals(LISTS[i], out[i], "list " + Arrays.toString(LISTS[i]));
        }
        assertEquals(0, out[k].length, "an unlearned chunk replays nothing");
        int[][] zero = r.run(s.description(true), cells, 7);
        for (int[] z : zero) {
            assertEquals(0, z.length, "M = 0 replays nothing");
        }
        int[][] quiet = r.withNoise(0f).run(s.description(false), cells, 7);
        for (int i = 0; i < k; i++) {
            assertArrayEquals(LISTS[i], quiet[i]);
        }
    }

    /** A cue that does not reach the live buffer does nothing: the module ping-pongs its state arrays, so the cue is written to the current one each step. */
    @Test
    void theCueActsOnTheLiveStateEveryStep() {
        var s = learned();
        var d = s.description(false);
        int cell = s.cell(CHUNK[2]);
        var weak = ListRecall.standard(MotorParams.working()).withCue(0.05f, 15f);
        assertEquals(0, weak.run(d, new int[] {cell}, 1)[0].length, "a cue below the knee reads nothing back");
        var strong = ListRecall.standard(MotorParams.working());
        assertArrayEquals(LISTS[2], strong.run(d, new int[] {cell}, 1)[0]);
    }

    @Test
    void theReplayHoldsAcrossTheCuePlateau() {
        var s = learned();
        var d = s.description(false);
        int cell = s.cell(CHUNK[3]);
        for (float gain : new float[] {1.5f, 2f, 3f, 4f}) {
            var r = ListRecall.standard(MotorParams.working()).withCue(gain, 15f);
            assertArrayEquals(LISTS[3], r.run(d, new int[] {cell}, 3)[0], "cue gain " + gain);
        }
    }
}
