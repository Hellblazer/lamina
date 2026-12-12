// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import com.hellblazer.lamina.stats.SeedStreams;
import com.hellblazer.lamina.stats.SeedStreams.Stream;
import org.junit.jupiter.api.Test;

import java.util.SplittableRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Invariant: the two list chunks are exchangeable. The words 1-2-3 and 1-4-5 are the same code on different items:
 * the map pi of items (1 to 1, 2 to 4, 3 to 5, 4 to 2, 5 to 3, in the paper's numbering) with the map sigma of
 * chunks it induces (the singletons follow their item, chunk 6 and chunk 7 exchange) takes the field to itself.
 * So when every input to item i is moved to item pi(i), including every draw of the random noise, the state follows:
 * x'[pi(i)] = x[i] and C^L'[sigma(j)] = C^L[j] throughout the run, and the winner of the mirrored trial is the
 * mirror of the winner. "Swap the rival's noise and the winner swaps."
 *
 * <p>Why a defect breaks it: any item or chunk index that the model treats differently from its mirror image:
 * a list chunk whose members are listed in another order (its weights by position follow the list), a masking
 * overlap counted for one word only, a gate or threshold applied to chunk 7 and not to chunk 6, a noise draw that
 * favours a feature. The capability harness scores words 1-2-3 and 1-4-5 alternately, but a defect that helps one
 * word by a margin of a few trials in fifty moves a pass count that is compared with a bar and not with the other
 * word's.
 *
 * <p>Tolerance: summation orders differ by the permutation. The two runs are bit-identical until about 60 ms, when the
 * first sums that differ in order appear; rounding is then amplified by the switching of the field (a gap of 2e-5 at
 * 100 ms in a probe run, falling back to 2e-6 once the field settles). {@link #BOUND} is a decade above the worst
 * gap measured over these trials ({@link #PRINTED_BOUND} for the printed reading); a defect that favours a word by a weight or a gain moves states by 1e-2 and more.
 */
class CartwordMirrorTest {

    static final int[] PI = {0, 3, 4, 1, 2};
    static final int[] SIGMA = {0, 3, 4, 1, 2, 6, 5};
    static final double BOUND = 1e-3;
    /** The printed reading keeps a slow mode that holds rounding differences near 1e-3 at 600 ms (measured 1.2e-3). */
    static final double PRINTED_BOUND = 1e-2;
    static final int TRIALS = 16;

    private static final int[] ITEM_SLOTS = {CartwordCircuit.F, CartwordCircuit.E, CartwordCircuit.CI,
                                             CartwordCircuit.ZYF, CartwordCircuit.ZFE, CartwordCircuit.ZEI};
    private static final int[] UPPER_ITEM_SLOTS = {CartwordCircuit.Y, CartwordCircuit.X, CartwordCircuit.ZIY,
                                                   CartwordCircuit.ZIX, CartwordCircuit.ZXL};
    private static final int[] CHUNK_SLOTS = {CartwordCircuit.CL, CartwordCircuit.ZL};

    /** The largest |a - mirror b| over every state of every member. */
    static double mirrorGap(CartwordCircuit a, CartwordCircuit b) {
        double worst = 0;
        int m = a.batch();
        for (int k = 0; k < m; k++) {
            for (int base : ITEM_SLOTS) {
                for (int i = 0; i < ChunkCode.ITEMS; i++) {
                    worst = Math.max(worst, Math.abs(a.lowerAt(base + i, k) - b.lowerAt(base + PI[i], k)));
                }
            }
            for (int base : UPPER_ITEM_SLOTS) {
                for (int i = 0; i < ChunkCode.ITEMS; i++) {
                    worst = Math.max(worst, Math.abs(a.upperAt(base + i, k) - b.upperAt(base + PI[i], k)));
                }
            }
            for (int base : CHUNK_SLOTS) {
                for (int j = 0; j < ChunkCode.CHUNKS; j++) {
                    worst = Math.max(worst, Math.abs(a.upperAt(base + j, k) - b.upperAt(base + SIGMA[j], k)));
                }
            }
        }
        return worst;
    }

    private static int winner(CartwordCircuit c, int member) {
        int w = 0;
        for (int j = 1; j < ChunkCode.CHUNKS; j++) {
            if (c.upperAt(CartwordCircuit.CL + j, member) > c.upperAt(CartwordCircuit.CL + w, member)) {
                w = j;
            }
        }
        return w;
    }

    private static void mirrorRun(String name, boolean silentMiddle, int atLeast) {
        CartwordCapability.Setting s = CartwordCapability.named(name);
        CartwordCapability.Trial[] trials = new CartwordCapability.Trial[TRIALS];
        for (int i = 0; i < TRIALS; i++) {
            SplittableRandom r = SeedStreams.rng("CartwordMirrorTest", name + silentMiddle, Stream.TEST, i);
            trials[i] = CartwordCapability.word(r, i % 2, silentMiddle ? CartwordCapability.Noise.NONE
                                                                       : CartwordCapability.Noise.RANDOM, silentMiddle, 0);
            trials[i].begin();
        }
        CartwordCircuit a = s.circuit().apply(TRIALS), b = s.circuit().apply(TRIALS);
        float dt = CartwordProtocol.DT;
        int spm = Math.round(1f / (dt * CartwordProtocol.MS_PER_UNIT));
        float[] in = new float[ChunkCode.ITEMS * TRIALS];
        double worst = 0;
        for (long step = 0; step < 600L * spm; step++) {
            float t = (float) ((double) step / spm);
            for (int k = 0; k < TRIALS; k++) {
                trials[k].write(t, s.amplitude(), a.input(), k, TRIALS);
                for (int i = 0; i < ChunkCode.ITEMS; i++) {
                    b.input()[PI[i] * TRIALS + k] = a.input()[i * TRIALS + k];
                }
            }
            a.step(dt);
            b.step(dt);
            if (step % (50L * spm) == 50L * spm - 1) {
                double gap = mirrorGap(a, b);
                worst = Math.max(worst, gap);
                assertTrue(gap <= (name.equals("P") ? PRINTED_BOUND : BOUND), name + " at " + (step + 1) / spm + " ms: state differs from its mirror by " + gap);
            }
        }
        int lists = 0, aWins = 0, bWins = 0;
        for (int k = 0; k < TRIALS; k++) {
            int wa = winner(a, k), wb = winner(b, k);
            assertEquals(SIGMA[wa], wb, name + " trial " + k + ": the mirrored trial's winner is the mirror of the winner");
            if (wa == 5) { lists++; aWins++; }
            if (wa == 6) { lists++; bWins++; }
        }
        // non-vacuity: the winners the mirror is checked on are list chunks of both words, not one singleton or one word
        assertTrue(aWins >= atLeast && bWins >= atLeast, name + ": winners of both list chunks occur, 1-2-3 " + aWins + ", 1-4-5 " + bWins);
        System.out.printf("== cARTWORD mirror %s %s: worst gap %.2e, list-chunk winners %d of %d%n", name,
                          silentMiddle ? "silence" : "random noise", worst, lists, TRIALS);
    }

    @Test
    void mirroredRandomNoiseTrialsGiveMirroredStatesAndWinnersAtTheProductionReading() {
        mirrorRun("D", false, 2);
    }

    @Test
    void mirroredRandomNoiseTrialsGiveMirroredStatesAndWinnersAtTheFigureFittedReading() {
        mirrorRun("A", false, 2);
    }

    @Test
    void mirroredRandomNoiseTrialsGiveMirroredStatesAndWinnersAtThePrintedReading() {
        mirrorRun("P", false, 2);
    }

    @Test
    void mirroredSilenceTrialsGiveMirroredStatesAndWinners() {
        mirrorRun("A", true, 1);
    }
}
