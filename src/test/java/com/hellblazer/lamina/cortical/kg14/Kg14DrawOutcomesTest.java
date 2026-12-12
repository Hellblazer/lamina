// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.kg14.Kg14DrawOutcomes.Cell;
import com.hellblazer.lamina.cortical.kg14.Kg14DrawOutcomes.Outcome;
import com.hellblazer.lamina.cortical.kg14.Kg14ScaleLearned.Member;
import com.hellblazer.lamina.cortical.kg14.Kg14ScaleLearned.Miss;
import com.hellblazer.lamina.cortical.kg14.Kg14ScaleLearned.Trial;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** lamina-mi8: the structured field is symmetric under relabeling the items, so a draw has one outcome per list length; the per-draw scoring of that. */
class Kg14DrawOutcomesTest {

    private static List<Trial> score(int n, int seed, int[][] lists) {
        Kg14Description st = Kg14Fixture.field(seed, n);
        List<Member> ms = new ArrayList<>();
        for (int[] l : lists) {
            ms.add(new Member(Kg14ScaleLearned.chunkOf(st, l), l.length, true, false));
        }
        return Kg14ScaleLearned.score("base", st, Kg14ScaleLearned.PRINTED, null, st, n, seed, ms);
    }

    /**
     * One draw, several lists of one length, one outcome. At n = 8, seed 6 (2,080 chunks) six different 3-item lists are each taken by a chunk
     * of the list plus one item, and three different 1-item lists are each exact. The winners are different chunks, so the equality is of the
     * outcome and the crossing step, not of the pick. The recorded base arm (16,308 lists at n = 6 to 9, seeds 5 to 9) has no cell of
     * (n, seed, length) with two outcomes.
     */
    @Test
    void everyListOfOneLengthInADrawHasTheSameOutcome() {
        int[][] threes = {{0, 1, 2}, {5, 2, 7}, {7, 6, 0}, {3, 4, 1}, {6, 0, 5}, {2, 7, 4}};
        List<Trial> three = score(8, 6, threes);
        for (Trial t : three) {
            assertEquals(Miss.SUPER1, t.miss(), "list " + Kg14ScaleLearned.join(t.list()));
            assertEquals(three.get(0).step(), t.step(), "the same crossing step");
        }
        assertEquals(threes.length, three.stream().map(Trial::winner).distinct().count(), "six different winners");
        List<Trial> ones = score(8, 6, new int[][] {{1}, {4}, {7}});
        for (Trial t : ones) {
            assertEquals(Miss.EXACT, t.miss(), "list " + Kg14ScaleLearned.join(t.list()));
            assertEquals(ones.get(0).step(), t.step());
        }
        // the same draw read as cells: two cells, neither mixed
        List<String[]> rows = new ArrayList<>();
        for (Trial t : three) {
            rows.add(t.line(Kg14Fixture.field(6, 8)).split("\t", -1));
        }
        for (Trial t : ones) {
            rows.add(t.line(Kg14Fixture.field(6, 8)).split("\t", -1));
        }
        List<Cell> cells = Kg14DrawOutcomes.cells(rows);
        assertEquals(List.of(Outcome.EXACT, Outcome.MISS), cells.stream().map(Cell::outcome).toList());
        assertEquals(List.of("exact", "SUPER1"), cells.stream().map(Cell::label).toList());
    }

    private static String[] row(int n, int seed, int length, boolean exact, String cls) {
        String[] r = new String[15];
        java.util.Arrays.fill(r, "");
        r[1] = "" + n;
        r[2] = "" + seed;
        r[5] = "" + length;
        r[11] = exact ? "1" : "0";
        r[12] = cls;
        return r;
    }

    @Test
    void cellsGroupListsByDrawAndLength() {
        List<String[]> rows = new ArrayList<>();
        for (int i = 0; i < 336; i++) {
            rows.add(row(8, 6, 3, false, "SUPER1"));
        }
        for (int i = 0; i < 336; i++) {
            rows.add(row(8, 5, 3, true, "EXACT"));
        }
        rows.add(row(8, 5, 1, true, "EXACT"));
        rows.add(row(8, 5, 1, false, "SUPER1"));
        List<Cell> cells = Kg14DrawOutcomes.cells(rows);
        assertEquals(3, cells.size());
        assertEquals(List.of(5, 5, 6), cells.stream().map(Cell::seed).toList(), "n, seed, length order");
        assertEquals(List.of(Outcome.MIXED, Outcome.EXACT, Outcome.MISS), cells.stream().map(Cell::outcome).toList());
        assertEquals("mixed 1/2", cells.get(0).label());
        assertEquals(336, cells.get(2).lists());
    }

    /** Five draws cannot pass the bar: the Wilson lower bound of 5 of 5 is .566, and 73 draws are the fewest that reach .95. */
    @Test
    void verdictIsOverDraws() {
        assertEquals("no miss in 5 draws, underpowered (all exact gives lower 0.566)", Kg14DrawOutcomes.verdict(5, 5));
        assertEquals("FAIL (2 of 5 draws miss)", Kg14DrawOutcomes.verdict(3, 5));
        assertEquals("PASS", Kg14DrawOutcomes.verdict(Kg14DrawOutcomes.DRAWS_FOR_BAR, Kg14DrawOutcomes.DRAWS_FOR_BAR));
        assertTrue(Kg14CapabilityStates.wilson(Kg14DrawOutcomes.DRAWS_FOR_BAR, Kg14DrawOutcomes.DRAWS_FOR_BAR).lo() >= 0.95);
        assertTrue(Kg14CapabilityStates.wilson(Kg14DrawOutcomes.DRAWS_FOR_BAR - 1, Kg14DrawOutcomes.DRAWS_FOR_BAR - 1).lo() < 0.95);
        assertEquals("none", Kg14DrawOutcomes.verdict(0, 0));
    }

    /** The table of the n = 8 case: two of five draws lose every length-3 list, and the table counts those as 3 of 5 draws exact, not 1,008 of 1,680 lists. */
    @Test
    void tableCountsDrawsNotLists() {
        List<String[]> rows = new ArrayList<>();
        for (int seed = 5; seed <= 9; seed++) {
            boolean miss = seed == 6 || seed == 8;
            for (int i = 0; i < 336; i++) {
                rows.add(row(8, seed, 3, !miss, miss ? "SUPER1" : "EXACT"));
            }
            rows.add(row(8, seed, 2, true, "EXACT"));
        }
        String t = Kg14DrawOutcomes.table(rows, "base");
        assertTrue(t.contains("| n 8, length 3 | 5 | 3 | 2 | 0 | 0.600 [0.231, 0.882] | 1680 | FAIL (2 of 5 draws miss) |"), t);
        assertTrue(t.contains("| n 8, length 2 | 5 | 5 | 0 | 0 | 1.000 [0.566, 1.000] | 5 | no miss in 5 draws, underpowered (all exact gives lower 0.566) |"), t);
        assertTrue(t.contains("| n 8 | 5 | 3 | 2 |"), t);
        assertTrue(t.contains("| 8, seed 6 | exact (1) | SUPER1 (336) |"), t);
        assertTrue(t.contains("No cell is mixed"), t);
        rows.add(row(8, 5, 3, false, "SUPER1"));
        assertFalse(Kg14DrawOutcomes.table(rows, "base").contains("No cell is mixed"));
    }

    /** The routing: the structured arms are scored per draw, the start and learned arms as lists. */
    @Test
    void onlyTheStructuredArmsAreScoredPerDraw() {
        assertEquals(java.util.Set.of("base", "base-sn", "base-c", "base-sn-c"), Kg14ScaleLearned.SYMMETRIC_ARMS);
    }
}
