// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Invariant: W2c's verdict does not depend on when the run is stopped. W2c asks whether the word's chunk led while
 * the final item was resonating, an event of the first few hundred ms, so reading it from runs cut at 500, 600 and
 * 700 ms must count the same trials. Until lamina-x0u the claim read the largest C^L at the end of the run, which
 * measures how long the chunk's lead lasts: a quantity of the stop time, not of the model.
 *
 * <p>Why a defect breaks it: a reading made at the last step (or one whose event is cleared or re-evaluated when the
 * run ends) gives counts that move with the horizon. The existing pin counts 9, 39 and 20 trials at the 600 ms
 * horizon only, and the old reading's 9, 39 and 19 at 600 ms is as stable there as the new one. This test is the
 * one that tells the two readings apart.
 *
 * <p>Control, so the invariant is not vacuous: the old reading (the winner at the end of the run) is counted at the
 * same three horizons, and must move with the horizon in at least one setting.
 */
class CartwordReadoutTimeTest {

    static final float[] HORIZONS = {500f, 600f, 700f};
    static final String[] SETTINGS = {"A", "P", "A+D1"};

    private static CartwordCapability.Trial[] trials() {
        return CartwordCapability.draw("W2S", 0, CartwordCapability.ROUND,
                                       (r, i) -> CartwordCapability.word(r, i % 2, CartwordCapability.Noise.NONE, true, 0));
    }

    /** W2c's pass count and the old reading's count for one setting stopped at {@code horizon}. */
    static int[] counts(CartwordCapability.Setting s, float horizon) {
        CartwordCapability.Trial[] tr = trials();
        CartwordCapability.Obs[] o = CartwordCapability.run(s, tr, horizon, false);
        int w2c = 0, old = 0;
        for (int i = 0; i < tr.length; i++) {
            if (o[i].wordLeadsWithFinal && o[i].firstCross[CartwordCapability.WORDS[tr[i].word][1]] < 0f) {
                w2c++;
            }
            if (CartwordCapability.largestIs(o[i], CartwordCapability.chunkOf(tr[i].word), s.gammaL())) {
                old++;
            }
        }
        return new int[] {w2c, old};
    }

    @Test
    void w2cCountsTheSameTrialsWhenTheRunIsStoppedAt500And600And700Ms() {
        boolean earlyStopCountsLess = false;
        for (String name : SETTINGS) {
            CartwordCapability.Setting s = CartwordCapability.named(name);
            int[][] c = new int[HORIZONS.length][];
            for (int h = 0; h < HORIZONS.length; h++) {
                c[h] = counts(s, HORIZONS[h]);
            }
            assertTrue(c[1][0] > 0 && c[1][0] < CartwordCapability.ROUND,
                       name + ": the count is not all or none, so the comparison can fail: " + c[1][0]);
            assertEquals(c[1][0], c[0][0], name + ": W2c at 500 ms against 600 ms");
            assertEquals(c[1][0], c[2][0], name + ": W2c at 700 ms against 600 ms");
            assertEquals(c[1][0], CartwordCapability.w2SilenceChunk().round(s, 0, new StringBuilder())[0],
                         name + ": the claim the harness scores counts what this reading counts");
            earlyStopCountsLess |= counts(s, 300f)[0] < c[1][0];
            System.out.printf("== W2c %s: W2c %d %d %d, old reading %d %d %d at 500, 600, 700 ms%n", name, c[0][0], c[1][0],
                              c[2][0], c[0][1], c[1][1], c[2][1]);
        }
        assertTrue(earlyStopCountsLess, "control: stopped at 300 ms the count is lower, so it can move with the stop time");
    }
}
