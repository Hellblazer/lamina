// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.match.WmEligibility;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Letters alone must fill KG14's working memory as pulses sent by hand to the cell of each letter's k-th occurrence do. */
class LetterInputTest {

    private static final double DT = ListRecallStudy.DT;

    @Test
    void everyListFillsTheCellsOfItsOccurrences() {
        List<int[]> all = new ArrayList<>();
        extend(new int[0], all);
        assertEquals(3 + 9 + 24 + 54 + 90, all.size());
        var d = Kg14Description.seeded(RepeatRecallStudy.CELLS, 1, Kg14Params.CHOSEN, Kg14Params.LIST_CAP);
        double[][] gaps = all.parallelStream().map(letters -> gaps(d, letters)).toArray(double[][]::new);
        double worst = Arrays.stream(gaps).mapToDouble(g -> g[0]).max().orElseThrow(), stray = Arrays.stream(gaps).mapToDouble(g -> g[1]).max().orElseThrow();
        System.err.printf("largest relative gap %.5f, largest stray cell %.7f%n", worst, stray);
        assertTrue(worst < 0.01, "a cell differs by " + worst);
        assertTrue(stray < WmEligibility.ACTIVE / 100, "a cell that is not the list's holds " + stray);
    }

    @Test
    void aStretchedListKeepsItsShapeInTime() {
        int[] list = {0, 1, 0, 2, 1};
        for (float stretch : RepeatRecallStudy.STRETCH) {
            var in = new LetterInput(RepeatRecallStudy.LETTERS, RepeatRecallStudy.OCCURRENCES).shown(stretch, null);
            float[] cells = new float[RepeatRecallStudy.CELLS];
            int on = 0, last = 0;
            for (int s = 0; s < 20 / DT; s++) {
                in.write(list, s, DT, cells);
                float sum = 0;
                for (float c : cells) {
                    sum += c;
                }
                if (sum > 0) {
                    on++;
                    last = s + 1;
                }
            }
            assertEquals(Math.round(list.length * Kg14Params.ALPHA * stretch / DT), on);
            assertEquals(in.lastPulseEnd(list, DT), last);
        }
        assertEquals(Kg14Protocol.lastPulseEnd(list, DT), new LetterInput(RepeatRecallStudy.LETTERS, RepeatRecallStudy.OCCURRENCES).lastPulseEnd(list, DT));
    }

    /** The largest relative gap over the list's cells, and the largest activity of any other cell, at the end of the presentation. */
    private static double[] gaps(Kg14Description d, int[] letters) {
        Kg14Circuit hand = new Kg14Circuit(d, 1), fed = new Kg14Circuit(d, 1);
        var in = new LetterInput(RepeatRecallStudy.LETTERS, RepeatRecallStudy.OCCURRENCES);
        int[] cells = RepeatRecallStudy.cells(letters);
        long steps = Math.round(letters.length * ((double) Kg14Params.ALPHA + Kg14Params.BETA) / DT);
        for (long s = 0; s < steps; s++) {
            Kg14Protocol.write(cells, s, DT, hand.input(), hand.items(), 0, 1);
            in.write(letters, s, DT, fed.input());
            hand.step((float) DT);
            fed.step((float) DT);
        }
        double worst = 0, stray = 0;
        for (int i = 0; i < hand.items(); i++) {
            double a = hand.x(i, 0) * hand.z(i, 0), b = fed.x(i, 0) * fed.z(i, 0);
            int cell = i;
            if (Arrays.stream(cells).anyMatch(c -> c == cell)) {
                worst = Math.max(worst, Math.abs(b - a) / a);
            } else {
                stray = Math.max(stray, b);
            }
        }
        return new double[] {worst, stray};
    }

    private static void extend(int[] list, List<int[]> out) {
        for (int q = 0; q < RepeatRecallStudy.LETTERS && list.length < 5; q++) {
            int letter = q;
            if (Arrays.stream(list).filter(x -> x == letter).count() < RepeatRecallStudy.OCCURRENCES) {
                int[] next = Arrays.copyOf(list, list.length + 1);
                next[list.length] = q;
                out.add(next);
                extend(next, out);
            }
        }
    }
}
