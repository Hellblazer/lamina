// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.stats.SeedStreams;
import com.hellblazer.lamina.stats.SeedStreams.Stream;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The default-suite twin of {@link Kg14OracleTest}'s slow gates: the hand-fused oracle and the role-kernel step
 * agree on the fields the slow gates run at (205 chunks, five items; 1,099 chunks, seven items), on a seeded
 * handful of lists that holds every list length, instead of every list.
 *
 * <p>Invariant: two independent implementations of the same equations, written without sharing the masking
 * pass, the sparse weighted sums or the readout, take the same one step from the same state (within the bound
 * the slow gate declares), and run free from rest they pick the same chunk at the same step, up to one. They
 * can disagree only if one of them has a defect that depends on the size of the field: an accumulator that
 * saturates, a normalizer that is capped, a loop whose tail is wrong for a chunk count that is not a multiple of
 * the unroll, an index that overflows. The 64-chunk default gate has none of those sizes.
 *
 * <p>Non-vacuity: each field's chunk count is asserted, each list is asserted to be selected by its own chunk (so
 * the agreement is on a settled winner), and the lists cover every length the field selects exactly.
 */
class Kg14OracleReducedTest {

    /**
     * {@code count} lists: one of each length first, then any, or only lists of {@code minLength} and above. At 1,099
     * chunks the field selects a list of two or three items by a superset of it (the superset steal, lamina-8t0),
     * and the supersets over the items the list never presents tie exactly in c, so which of them crosses first
     * is a rounding matter and an oracle with another summation order may name another: those lists are no
     * test of the step. Lists of four items are selected by their own chunk there, with no tie.
     */
    private static List<int[]> lists(int items, int count, String name, int minLength) {
        List<int[]> all = Kg14OracleTest.orderedLists(items).stream().filter(x -> x.length >= minLength).toList();
        List<int[]> out = new ArrayList<>();
        SplittableRandom rng = SeedStreams.rng("Kg14OracleReducedTest", name, Stream.TEST, 0);
        for (int len = minLength; len <= Kg14Params.MAX_LIST && out.size() < count; len++) { // one of each length first
            final int l = len;
            List<int[]> of = all.stream().filter(x -> x.length == l).toList();
            out.add(of.get(rng.nextInt(of.size())));
        }
        while (out.size() < count) {
            out.add(all.get(rng.nextInt(all.size())));
        }
        return out;
    }

    private static void check(Kg14Description d, int chunks, int count, boolean complement, String name,
                              int minLength) {
        assertEquals(chunks, d.chunkCount());
        List<int[]> lists = lists(d.items(), count, name, minLength);
        assertEquals(Kg14Params.MAX_LIST - minLength + 1, lists.stream().mapToInt(x -> x.length).distinct().count(),
                     "every list length from " + minLength + " is present");
        // non-vacuity: the kit selects each list by its own chunk, so the comparison runs on a settled winner
        Kg14Readout.Pick[] picks = Kg14Readout.select(new Kg14Circuit(d, lists.size()), lists.toArray(int[][]::new),
                                                      Kg14OracleTest.STEP);
        for (int b = 0; b < lists.size(); b++) {
            assertTrue(picks[b].winner() >= 0 && d.exact(picks[b].winner(), lists.get(b)),
                       "list " + java.util.Arrays.toString(lists.get(b)) + " is selected by its own chunk");
        }
        Kg14OracleTest.Result r = Kg14OracleTest.compare(d, lists, complement, false, Kg14OracleTest.B);
        assertEquals(count, r.lists());
        System.out.printf("== reduced oracle %d chunks, complement %b: %d lists, one-step max %.2e, drift %.2e, "
                          + "crossings one step apart %d%n", chunks, complement, r.lists(), r.maxDiff(), r.drift(),
                          r.stepShifts());
    }

    @Test
    void twoHundredFiveChunksSeededLists() {
        check(Kg14Fixture.field(0, 5), 205, 6, false, "205", 1);
    }

    @Test
    void twoHundredFiveChunksComplementForm() {
        check(Kg14Fixture.field(1, 5), 205, 6, true, "205c", 1);
    }

    @Test
    void oneThousandNinetyNineChunksSeededLists() {
        check(Kg14Fixture.field(0, 7), 1099, 6, true, "1099", 4);
    }
}
