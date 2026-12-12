// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.stats.SeedStreams;
import com.hellblazer.lamina.stats.SeedStreams.Stream;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.SplittableRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Invariant: the readout is horizon-independent. {@link Kg14Readout} names the argmax of c at the first step
 * whose end has some c above {@link Kg14Params#THRESHOLD} and stops; the run it reads is cut at
 * {@link Kg14Params#T_END}, a horizon the probe chose. A selection is a property of the field and the list, not
 * of where the run was cut, so running on past the readout, to the horizon and to twice the horizon, must leave
 * the selected chunk the largest c and above the threshold. If it does not, the readout named a transient (a
 * chunk that led for a while on the way to another), and the horizon, the threshold and the step at which
 * the readout stops are what decide the answer.
 *
 * <p>Why a defect breaks it: a readout that takes the first chunk over the threshold instead of the largest, a
 * threshold set low enough to fire on a superset's early rise, a rule that stops before the selection has
 * separated from its rivals; each names a chunk that the field then abandons. Reading the winner and nothing
 * after the winner (as {@code select} does) cannot see it: the test runs the circuit itself, past the stop.
 *
 * <p>Non-vacuity: every list is asserted to select (a list with no winner would be skipped by a comparison
 * that only reads winners), and the number of lists checked is asserted.
 */
class Kg14HorizonTest {

    static final double DT = Kg14KitTest.STEP;

    /** Winner by the readout, then the chunk with the largest c and its value at {@code steps}, {@code 2 * steps}. */
    record Check(int winner, int[] argmax, double[] top) {}

    static Check check(Kg14Circuit circuit, int[] list) {
        Kg14Readout.Pick pick = Kg14Readout.select(circuit, new int[][] {list}, DT)[0];
        int horizon = Kg14Protocol.steps(DT);
        circuit.reset();
        Arrays.fill(circuit.input(), 0f);
        int[] argmax = new int[2];
        double[] top = new double[2];
        for (int s = 0; s < 2 * horizon; s++) {
            Kg14Protocol.write(list, s, DT, circuit.input(), circuit.items(), 0, 1);
            circuit.step((float) DT);
            if (s + 1 == horizon || s + 1 == 2 * horizon) {
                int k = s + 1 == horizon ? 0 : 1, a = 0;
                for (int j = 1; j < circuit.chunks(); j++) {
                    if (circuit.c(j, 0) > circuit.c(a, 0)) {
                        a = j;
                    }
                }
                argmax[k] = a;
                top[k] = circuit.c(a, 0);
            }
        }
        return new Check(pick.winner(), argmax, top);
    }

    private static int run(Kg14Description d, List<int[]> lists) {
        Kg14Circuit circuit = new Kg14Circuit(d, 1);
        for (int[] list : lists) {
            Check c = check(circuit, list);
            String what = "list " + Arrays.toString(list) + " on " + d.chunkCount() + " chunks";
            assertTrue(c.winner() >= 0, what + " selects by the horizon");
            assertEquals(c.winner(), c.argmax()[0], what + ": still the largest c at t = " + Kg14Params.T_END);
            assertEquals(c.winner(), c.argmax()[1], what + ": still the largest c at t = " + 2 * Kg14Params.T_END);
            assertTrue(c.top()[0] > Kg14Params.THRESHOLD, what + ": above the threshold at the horizon, c " + c.top()[0]);
            assertTrue(c.top()[1] > Kg14Params.THRESHOLD, what + ": above the threshold at twice it, c " + c.top()[1]);
        }
        return lists.size();
    }

    /** Every ordered list over 4 items: 64 chunks. */
    @Test
    void everyListOfTheSixtyFourChunkFieldKeepsItsSelectionPastTheHorizon() {
        assertEquals(64, run(Kg14Fixture.field(0, 4), Kg14OracleTest.orderedLists(4)));
    }

    /** A seeded sample of the 205-chunk field's lists, every length present. */
    @Test
    void sampledListsOfTheTwoHundredFiveChunkFieldKeepTheirSelectionPastTheHorizon() {
        List<int[]> all = Kg14OracleTest.orderedLists(5), pick = new ArrayList<>();
        SplittableRandom rng = SeedStreams.rng("Kg14HorizonTest", "n5", Stream.TEST, 0);
        for (int len = 1; len <= Kg14Params.MAX_LIST; len++) {
            final int l = len;
            List<int[]> of = all.stream().filter(x -> x.length == l).toList();
            for (int k = 0; k < 4; k++) {
                pick.add(of.get(rng.nextInt(of.size())));
            }
        }
        assertEquals(16, run(Kg14Fixture.field(0, 5), pick));
    }
}
