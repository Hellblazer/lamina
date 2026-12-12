// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * W2c as a deterministic onset boundary (lamina-d21): the scan is monotone (every onset up to the boundary wins, none after the first loss), the
 * boundary is past the paper's 100 ms at D, A and P, it does not move with the step, and the recorded table is the scan's.
 */
class CartwordOnsetBoundaryTest {

    @Test
    void theBoundaryIsPastTheFiguresOnsetAtTheDefaultAndHoldsAtHalfTheStep() {
        CartwordCapability.Setting d = CartwordCapability.production();
        for (int word : new int[] {CartwordCapability.WORD_A, CartwordCapability.WORD_B}) {
            CartwordOnsetBoundary.Result full = CartwordOnsetBoundary.result(d, word, 50f, 1f);
            CartwordOnsetBoundary.Result half = CartwordOnsetBoundary.result(d, word, 50f, 0.5f);
            assertEquals(124, full.boundary(), "D, word " + word);
            assertEquals(full.boundary(), half.boundary(), "the boundary at half the step");
            // non-vacuity: the scan can lose, and loses for good
            assertEquals(125, full.firstLoss());
            assertEquals(0, full.winsAfterLoss(), "no onset wins after the first loss");
            assertTrue(full.boundary() > CartwordOnsetBoundary.CLAIM_MS);
        }
    }

    @Test
    void readingAClearsTheClaimByTwoMilliseconds() {
        CartwordOnsetBoundary.Result a = CartwordOnsetBoundary.result(CartwordCapability.readingA(), CartwordCapability.WORD_A, 50f, 1f);
        assertEquals(102, a.boundary());
        assertEquals(0, a.winsAfterLoss());
    }

    @Test
    void theRecordedTableIsTheScansAndEveryRowHoldsTheClaim() throws IOException {
        Path file = Path.of("docs/cartword/capability/out/w2c-boundary.tsv");
        assertTrue(Files.exists(file), "the boundary table is recorded in " + file);
        List<String> lines = Files.readAllLines(file);
        assertEquals(CartwordOnsetBoundary.HEADER, lines.get(0));
        Map<String, Integer> fiftyAtFullStep = new HashMap<>();
        int rows = 0;
        for (String line : lines.subList(1, lines.size())) {
            String[] f = line.split("\t");
            int boundary = Integer.parseInt(f[4]), firstLoss = Integer.parseInt(f[5]);
            assertEquals(firstLoss < 0 ? CartwordOnsetBoundary.TO : firstLoss - 1, boundary, line); // -1: no loss up to the end of the scan
            assertEquals(0, Integer.parseInt(f[6]), line);
            assertEquals(boundary - CartwordOnsetBoundary.CLAIM_MS, Integer.parseInt(f[7]), line);
            assertEquals(boundary > CartwordOnsetBoundary.CLAIM_MS ? "holds" : "fails", f[8], line);
            if (f[2].equals("50") && f[3].equals("1.00") && f[1].equals("1-_-3") && f[0].length() == 1) fiftyAtFullStep.put(f[0], boundary);
            rows++;
        }
        assertEquals(96, rows, "eight settings, three item-1 durations, two steps, two words");
        assertEquals(Map.of("D", 124, "A", 102, "P", 120), fiftyAtFullStep);
        // the step does not move the boundary by more than a ms at any setting, duration or word
        for (String line : lines.subList(1, lines.size())) {
            String[] f = line.split("\t");
            if (!f[3].equals("1.00")) continue;
            for (String other : lines.subList(1, lines.size())) {
                String[] g = other.split("\t");
                if (g[0].equals(f[0]) && g[1].equals(f[1]) && g[2].equals(f[2]) && g[3].equals("0.50")) {
                    assertTrue(Math.abs(Integer.parseInt(f[4]) - Integer.parseInt(g[4])) <= 1, line + " against " + other);
                }
            }
        }
    }
}
