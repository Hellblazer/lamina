// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Invariant: the event readout of W1, W2a and W3 (the word's chunk leads while the final item resonates) does not depend on when the run is stopped.
 * The event happens in the first few hundred ms, so runs cut at 500, 600 and 700 ms must count the same trials. Until lamina-d21 these three claims
 * read the largest C^L at the end of the run, a quantity of the stop time: at reading A the rival words' singletons take over the lead at about 485 ms
 * in 20 of 100 random-noise trials, so the end reading counts different trials at 400 and at 600 ms.
 *
 * <p>Why a defect breaks it: an event that is cleared or re-evaluated at the last step, or that reads a state that has moved on, gives counts that
 * move with the horizon. {@link CartwordReadoutTimeTest} holds the same for W2c.
 *
 * <p>Control, so the invariant is not vacuous: the end reading, counted at 400 and 600 ms on the same random-noise trials at reading A, differs, and
 * the event count is neither all nor none.
 */
class CartwordReadoutHorizonTest {

    static final float[] HORIZONS = {500f, 600f, 700f};
    static final String[] SETTINGS = {"D", "A", "P"};

    /** The trials of one claim: W1 on both words, W2a at either noise, W3's pairs at either noise. */
    private static CartwordCapability.Trial[] trials(String claim) {
        return switch (claim) {
            case "W1" -> CartwordCapability.draw("W1", 0, CartwordCapability.ROUND, (r, i) -> CartwordCapability.word(r, i % 2, CartwordCapability.Noise.NONE, false, 0));
            case "W2a-D" -> CartwordCapability.draw("W2DET", 0, CartwordCapability.ROUND, (r, i) -> CartwordCapability.word(r, i % 2, CartwordCapability.Noise.DET, false, 0));
            case "W2a-R" -> CartwordCapability.draw("W2RANDOM", 0, CartwordCapability.ROUND, (r, i) -> CartwordCapability.word(r, i % 2, CartwordCapability.Noise.RANDOM, false, 0));
            case "W3-D" -> CartwordCapability.w3Trials(CartwordCapability.Noise.DET, 0, CartwordCapability.ROUND / 2);
            case "W3-R" -> CartwordCapability.w3Trials(CartwordCapability.Noise.RANDOM, 0, CartwordCapability.ROUND / 2);
            default -> throw new IllegalArgumentException(claim);
        };
    }

    static final String[] CLAIMS = {"W1", "W2a-D", "W2a-R", "W3-D", "W3-R"};

    /** The count of trials whose event fired, the count that restore under the rule (the rival's items silent to the horizon too), and the end reading's count. */
    static int[] counts(CartwordCapability.Setting s, String claim, float horizon) {
        CartwordCapability.Trial[] tr = trials(claim);
        CartwordCapability.Obs[] o = CartwordCapability.run(s, tr, horizon, false);
        int event = 0, restored = 0, end = 0;
        for (int i = 0; i < tr.length; i++) {
            if (o[i].wordLeadsWithFinal) event++;
            if (CartwordCapability.restored(o[i], tr[i], s.gammaL(), CartwordCapability.Readout.LEAD)) restored++;
            if (CartwordCapability.largestIs(o[i], CartwordCapability.chunkOf(tr[i].word), s.gammaL())) end++;
        }
        return new int[] {event, restored, end};
    }

    @Test
    void theEventReadoutCountsTheSameTrialsWhenTheRunIsStoppedAt500And600And700Ms() {
        boolean eventMixed = false;
        for (String name : SETTINGS) {
            CartwordCapability.Setting s = CartwordCapability.named(name);
            for (String claim : CLAIMS) {
                int[][] c = new int[HORIZONS.length][];
                for (int h = 0; h < HORIZONS.length; h++) c[h] = counts(s, claim, HORIZONS[h]);
                assertEquals(c[1][0], c[0][0], name + " " + claim + ": the event at 500 ms against 600 ms");
                assertEquals(c[1][0], c[2][0], name + " " + claim + ": the event at 700 ms against 600 ms");
                assertEquals(c[1][1], c[0][1], name + " " + claim + ": restored at 500 ms against 600 ms");
                assertEquals(c[1][1], c[2][1], name + " " + claim + ": restored at 700 ms against 600 ms");
                eventMixed |= c[1][0] > 0 && c[1][0] < CartwordCapability.ROUND;
            }
        }
        assertTrue(eventMixed, "control: some claim's event count is neither all nor none, so the comparison can fail");
    }

    @Test
    void theEndReadingMovesWithTheStopTimeAtReadingA() {
        CartwordCapability.Setting a = CartwordCapability.named("A");
        int at400 = counts(a, "W2a-R", 400f)[2], at600 = counts(a, "W2a-R", 600f)[2];
        assertNotEquals(at400, at600, "control: the largest C^L at the end of the run counts " + at400 + " at 400 ms and " + at600 + " at 600 ms");
    }
}
