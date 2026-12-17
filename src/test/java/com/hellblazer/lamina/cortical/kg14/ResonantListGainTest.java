// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.listparse.ResonantList.Reading;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The gain test's scoring of one trace (lamina-uii.1.5.7, docs/list-resonance/gain2/EXPECT.md), on hand-made readings. */
class ResonantListGainTest {

    static final int[] TAG = {0, 1, -1}; // chunk 0 carries list 0, chunk 1 list 1, chunk 2 no list

    static Reading[] trace(int... chunks) {
        Reading[] r = new Reading[chunks.length];
        for (int k = 0; k < chunks.length; k++) {
            r[k] = new Reading(chunks[k], new float[3], k);
        }
        return r;
    }

    static ResonantListGain.Judged judge(int... chunks) {
        return ResonantListGain.judge(trace(chunks), ResonantListGain.readingTimes(), TAG, 0);
    }

    @Test
    void theReadingTimesRunFromZeroToTheLastEveryInterval() {
        int[] at = ResonantListGain.readingTimes();
        assertEquals(15, at.length);
        assertEquals(0, at[0]);
        assertEquals(10, at[2]);
        assertEquals(70, at[14]);
    }

    @Test
    void aRecognitionAtTenHeldToTheEndIsRecognizedAndHeld() {
        assertEquals(new ResonantListGain.Judged(1, 10, 1, 1, 0), judge(-1, -1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0));
    }

    @Test
    void aLateRecognitionInsideTheWindowCountsWithoutTheSettledReading() {
        assertEquals(new ResonantListGain.Judged(0, 40, 1, 1, 0), judge(-1, -1, -1, 2, 2, -1, -1, -1, 0, 0, 0, 0, 0, 0, 0));
    }

    @Test
    void aWinnerThatFallsBelowThresholdOrLosesIsNotHeld() {
        assertEquals(new ResonantListGain.Judged(1, 10, 1, 0, 0), judge(-1, -1, 0, 0, -1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0));
        assertEquals(new ResonantListGain.Judged(1, 10, 1, 0, 0), judge(-1, -1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1));
    }

    @Test
    void aRecognitionAfterTheWindowIsNeitherInTimeNorHeld() {
        assertEquals(new ResonantListGain.Judged(0, 45, 0, 0, 0), judge(-1, -1, -1, -1, -1, -1, -1, -1, -1, 0, 0, 0, 0, 0, 0));
    }

    @Test
    void aRecognitionAtTheEndOfThePresentationHasTimeZero() {
        assertEquals(new ResonantListGain.Judged(1, 0, 1, 1, 0), judge(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0));
    }

    @Test
    void anotherListsChunkIsNoRecognition() {
        assertEquals(new ResonantListGain.Judged(0, -1, 0, 0, -1), judge(1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1));
    }
}
