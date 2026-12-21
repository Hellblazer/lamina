// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ResonantListFirstCrossingTest {

    @Test
    void aLongerBatchMemberDoesNotExtendTheShorterMembersCrossingWindow() {
        int stepsPerUnit = 500;
        int[] shortList = {0};
        int[][] single = {shortList};
        // Without masking or off-surround, this chunk crosses just after the short list's settled read.
        var field = new Kg14Description(2, single, single, new float[] {1f, 0f}, new Kg14Params(1f, 0f, 0f, 0f));
        var rl = new ResonantList(ResonantListTest.recall(stepsPerUnit), ResonantListTest.FIXTURE_GAIN, ResonantListTest.CLOSED_ONLY);
        var alone = rl.settleBoth(field, single, stepsPerUnit);
        int[][] batch = {{0, 1}, shortList};
        var mixed = rl.settleBoth(field, batch, stepsPerUnit);
        var calibration = rl.settleBothForCalibration(field, batch, stepsPerUnit);
        var later = rl.probe(field, new float[2], shortList, -1, 0, stepsPerUnit, ResonantList.SETTLE_UNITS + ListParseProtocol.IOI);

        assertEquals(-1, alone.first()[0]);
        assertEquals(0, later.atReadout().chunk(), "the short list really does cross by the longer member's endpoint");
        assertEquals(alone.first()[0], mixed.first()[1], "the first crossing is bounded by the short list's own run");
        assertEquals(alone.settled()[0].chunk(), mixed.settled()[1].chunk());
        assertArrayEquals(alone.settled()[0].c(), mixed.settled()[1].c(), 0f);
        assertEquals(0, calibration.first()[1], "the filed calibration diagnostic keeps the batch-wide scan");
        assertArrayEquals(mixed.settled()[1].c(), calibration.settled()[1].c(), 0f);
    }
}
