// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Two results Kazerounian &amp; Grossberg 2014 (Frontiers in Psychology 5:1053) print, asserted on the production
 * classes: the list-chunk counts of the field over 4 to 9 items, and which chunk the 64-chunk field selects for
 * the sequences 1, 1-2, 1-2-3 and 1-2-3-4.
 *
 * <p>Parameters: {@link Kg14Params#CHOSEN}, the only gain set {@link Kg14Params} publishes and the one the
 * default kit tests run ({@link Kg14Fixture#field}), with the default (printed) masking pool
 * {@link Kg14Selection#PRINTED}. The paper does not print the gains E, F, L and H, so the set holds chosen values
 * (RDR-094 discovery 13) beside the printed constants; the feedforward off-surround is also a chosen reading of
 * an ill-formed term ({@link Kg14Circuit}). The gains were calibrated with these four sequences on fields of 64
 * and 205 chunks (T2 {@code dyad_rdr/094-measure-5-kg14-calibration-protocol}: correct chunk size), so a pass
 * of the selectivity assertion shows that the production circuit still selects these chunks, not that the print
 * alone predicts it. The weight vectors r are the probe's for seeds 0 to 4, the same fit set.
 *
 * <p>Items are 0-based here: the paper's sequence 1-2-3 is the list {@code {0, 1, 2}}.
 */
class Kg14PrintedTargetsTest {

    @Test
    void listChunkCounts() {
        // Kazerounian & Grossberg 2014: the counting formula with 64 and 2080 on p. 8; all six counts on p. 12
        int[][] printed = {{4, 64}, {5, 205}, {6, 516}, {7, 1099}, {8, 2080}, {9, 3609}};
        for (int[] p : printed) {
            assertEquals(p[1], Kg14Description.seeded(p[0], 0L, Kg14Params.CHOSEN).chunkCount(), p[0] + " items");
        }
    }

    @Test
    void sixtyFourChunkFieldSelectsTheChunkThatCodesEachSequence() {
        // Kazerounian & Grossberg 2014, pp. 13-15 (Figs 6-8): the chunk that codes the stored sequence wins
        int[][] sequences = {{0}, {0, 1}, {0, 1, 2}, {0, 1, 2, 3}};
        List<String> misses = new ArrayList<>();
        int runs = 0;
        for (int seed = 0; seed < 5; seed++) {
            Kg14Description d = Kg14Fixture.field(seed, 4);
            assertEquals(64, d.chunkCount());
            var circuit = new Kg14Circuit(d, 1);
            for (int[] list : sequences) {
                // one list per call: each sequence is its own run from rest
                var pick = Kg14Readout.select(circuit, new int[][] {list}, Kg14KitTest.STEP)[0];
                boolean exact = pick.winner() >= 0 && d.exact(pick.winner(), list);
                String outcome = String.format("seed %d, list %s: chunk %d %s at t = %.4f, exact %b", seed,
                                               Arrays.toString(list), pick.winner(),
                                               pick.winner() < 0 ? "none" : Arrays.toString(d.order(pick.winner())),
                                               pick.step() * Kg14KitTest.STEP, exact);
                System.out.println("== kg14 printed target " + outcome);
                if (!exact) {
                    misses.add(outcome);
                }
                runs++;
            }
        }
        assertEquals(20, runs);
        assertTrue(misses.isEmpty(), String.join("\n", misses));
    }
}
