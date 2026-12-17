// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The sustained-lead boundary of ResonantListSuppress.Sustain at latency2's horizon: a run starting exactly dwell steps before it qualifies. */
class ResonantListSuppressSustainTest {

    private static long first(long dwell, long last, long runStart, long runEnd, long through) {
        var s = new ResonantListSuppress.Sustain(dwell, last);
        for (long t = 0; t <= through; t++) s.at(t, t >= runStart && t <= runEnd);
        return s.start();
    }

    @Test
    void startAtLastMinusDwellQualifies() {
        // engineering: 2000 steps per unit, dwell 5 units, horizon +50 from onset 0; a run from +45 held to the end
        assertEquals(90_000, first(10_000, 100_000, 90_000, 120_000, 120_000));
    }

    @Test
    void startOneStepLaterIsCensored() {
        assertEquals(-1, first(10_000, 100_000, 90_001, 120_000, 120_000));
    }

    @Test
    void runBrokenOneStepShortDoesNotQualify() {
        assertEquals(-1, first(10_000, 100_000, 90_000, 99_999, 120_000));
    }

    @Test
    void laterHorizonSeesTheLateStart() {
        assertEquals(90_001, first(10_000, 120_000, 90_001, 120_000, 120_000));
    }
}
