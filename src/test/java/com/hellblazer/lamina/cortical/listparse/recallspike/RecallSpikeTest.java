// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse.recallspike;

import com.hellblazer.lamina.cortical.kg14.ListRecallSpikeBridge;
import com.hellblazer.lamina.cortical.listparse.ListRecall;
import com.hellblazer.lamina.cortical.listparse.ListStore;
import com.hellblazer.lamina.cortical.listparse.MotorParams;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The spike code of RDR-102's assumptions 7, 8 and 10 on a small draw (5 items, 6 lists): the levers at their defaults are the shipped recall. */
class RecallSpikeTest {

    private static final ListRecallSpikeBridge.Draw DRAW = ListRecallSpikeBridge.train(5, 6, 2);

    @Tag("slow") // a recall run is about 30 s; outside the default suite, run with -Dsurefire.excludedGroups=none
    @Test
    void theBaselineIsTheShippedRecall() {
        var r = ListRecall.standard(MotorParams.working());
        ListStore s = DRAW.store();
        int[] members = RecallSpike.members(DRAW);
        var ro = RecallSpike.readouts(DRAW, s);
        int[][][] shipped = r.run(DRAW.frozen(), members, ro, 1000L * DRAW.seed());
        var spike = SpikeRecall.run(r, DRAW.frozen(), members, ro, 1000L * DRAW.seed(), SpikeRecall.Drive.SPLIT, SpikeRecall.CueForm.SHUNT, r.stepsPerUnit());
        for (int q = 0; q < ro.length; q++) {
            for (int m = 0; m < members.length; m++) {
                assertArrayEquals(shipped[q][m], spike.performed()[q][m], "readout " + q + " member " + m);
            }
        }
        assertEquals(DRAW.lists().length, RecallSpike.exactLists(DRAW, spike.performed()[0]), "every list replays at the default");
    }

    @Tag("slow") // a recall run is about 30 s; outside the default suite, run with -Dsurefire.excludedGroups=none
    @Test
    void theFusedDriveStaysNearTheSplitOne() {
        var r = ListRecall.standard(MotorParams.working());
        int[] members = RecallSpike.members(DRAW);
        var ro = RecallSpike.readouts(DRAW, DRAW.store());
        var split = SpikeRecall.run(r, DRAW.frozen(), members, ro, 7L, SpikeRecall.Drive.SPLIT, SpikeRecall.CueForm.SHUNT, 500);
        var fused = SpikeRecall.run(r, DRAW.frozen(), members, ro, 7L, SpikeRecall.Drive.FUSED, SpikeRecall.CueForm.SHUNT, 500);
        double worst = RecallSpike.maxAbsDiff(split.y(), fused.y(), 0);
        assertTrue(worst > 0, "the two drives are different arithmetic");
        assertTrue(worst < 0.05, "the drives differ by order dt: " + worst);
        double lift = 0;
        for (float v : fused.y()[0][0]) {
            lift = Math.max(lift, v);
        }
        assertTrue(lift > 0.1, "the read-back reaches layer 6 under the fused drive: " + lift);
    }

    @Tag("slow") // a recall run is about 30 s; outside the default suite, run with -Dsurefire.excludedGroups=none
    @Test
    void theOtherCueFormsReadNothingBackFromTheZeroedRows() {
        var r = ListRecall.standard(MotorParams.working());
        int[] members = RecallSpike.members(DRAW);
        var ro = RecallSpike.readouts(DRAW, DRAW.store());
        for (var form : new SpikeRecall.CueForm[] {SpikeRecall.CueForm.ADDITIVE, SpikeRecall.CueForm.SURROUND}) {
            var res = SpikeRecall.run(r, DRAW.frozen(), members, ro, 7L, SpikeRecall.Drive.SPLIT, form, 500);
            assertEquals(0, RecallSpike.performing(res.performed()[1], members.length - 1), form + ": M = 0 performs nothing");
            assertTrue(RecallSpike.exactLists(DRAW, res.performed()[0]) > 0, form + ": the read-back performs something");
        }
    }

    @Test
    void theLoopedFromRestRowsAreTheStoresRows() {
        float[][] rest = RecallSpike.presentInOrder(DRAW, true);
        ListStore s = DRAW.store();
        for (int i = 0; i < DRAW.lists().length; i++) {
            for (int j : DRAW.committed()[i]) {
                float[] ref = s.row(j);
                for (int k = 0; k < ref.length; k++) {
                    assertEquals(ref[k], rest[i][k], 1e-6f, "list " + i + " chunk " + j + " tap " + k);
                }
            }
        }
    }

    @Test
    void carryingWorkingMemoryOverChangesTheLaterRowsAndNotTheFirst() {
        float[][] rest = RecallSpike.presentInOrder(DRAW, true), carry = RecallSpike.presentInOrder(DRAW, false);
        assertArrayEquals(rest[0], carry[0], 0f, "the first presentation starts from rest either way");
        double later = 0;
        for (int i = 1; i < rest.length; i++) {
            for (int k = 0; k < rest[i].length; k++) {
                later = Math.max(later, Math.abs(rest[i][k] - carry[i][k]));
            }
        }
        assertTrue(later > 0, "a later presentation sees the residue of the one before: " + Arrays.toString(carry[1]));
    }
}
