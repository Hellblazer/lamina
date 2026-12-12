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
 * Invariant: the KG14 field has no preferred item and no preferred chunk index. Renaming the items by a
 * permutation pi and reordering the chunks by a permutation sigma (the chunk j of the original is chunk sigma(j) of
 * the relabeled field, with its set, its order and its weights carried across) gives a field whose trajectory
 * is the original's with the same renaming: the list pi(list) selects chunk sigma(winner) at the same step, and
 * c'[sigma(j)] follows c[j] through the whole run.
 *
 * <p>Why a defect breaks it: every place that treats an item or a chunk by its index instead of by its set, its
 * weights or its size is a source of asymmetry: a complement or membership test that is right in the middle of
 * the item range and wrong at an end, a masking pool that weights chunk 0 or the last chunk differently, a
 * readout that starts its argmax at a fixed chunk, a protocol that drives item {@code list[q]} through a
 * stale index, a sparse-row layout that mis-sorts when the item order within a chunk changes. A test that
 * pins the production winner list does not see these: the pinned run takes its own labelling.
 *
 * <p>Tolerance. The relabeled field sums items and chunks in another order, so FP32 values agree to rounding,
 * not bit for bit: the state check allows {@link #STATE_BOUND} on every c at the crossing step and halfway to it (the
 * drift two orders of summation reach over the run is of order 1e-6; the bound is 1e-5), and the winner
 * and its crossing step are exact.
 */
class Kg14RelabelingTest {

    static final double DT = Kg14KitTest.STEP;
    static final double STATE_BOUND = 1e-5;

    /** A field with items renamed by {@code item} and chunks moved to {@code chunk}: chunk j becomes chunk[j]. */
    static Kg14Description relabel(Kg14Description d, int[] item, int[] chunk) {
        int n = d.items(), nc = d.chunkCount();
        int[][] sets = new int[nc][], orders = new int[nc][];
        float[] w = new float[n * nc];
        float[] old = d.w();
        for (int j = 0; j < nc; j++) {
            int to = chunk[j];
            int[] set = d.sets()[j].clone(), order = d.order(j);
            for (int q = 0; q < set.length; q++) {
                set[q] = item[set[q]];
            }
            Arrays.sort(set);
            for (int q = 0; q < order.length; q++) {
                order[q] = item[order[q]];
            }
            sets[to] = set;
            orders[to] = order;
            for (int i = 0; i < n; i++) {
                w[item[i] * nc + to] = old[i * nc + j];
            }
        }
        return new Kg14Description(n, sets, orders, w, d.params());
    }

    static int[] permutation(int size, SplittableRandom rng) {
        int[] p = new int[size];
        for (int i = 0; i < size; i++) {
            p[i] = i;
        }
        for (int i = size - 1; i > 0; i--) {
            int k = rng.nextInt(i + 1);
            int t = p[i];
            p[i] = p[k];
            p[k] = t;
        }
        return p;
    }

    static int[] map(int[] list, int[] item) {
        int[] out = new int[list.length];
        for (int q = 0; q < list.length; q++) {
            out[q] = item[list[q]];
        }
        return out;
    }

    /** c of member 0 after {@code steps} steps from rest on {@code list}, in the field's own chunk order. */
    static float[] runC(Kg14Description d, int[] list, int steps) {
        Kg14Circuit circuit = new Kg14Circuit(d, 1);
        float[] input = circuit.input();
        for (int s = 0; s < steps; s++) {
            Kg14Protocol.write(list, s, DT, input, d.items(), 0, 1);
            circuit.step((float) DT);
        }
        float[] c = new float[d.chunkCount()];
        for (int j = 0; j < c.length; j++) {
            c[j] = circuit.c(j, 0);
        }
        return c;
    }

    private static void selectionIsRelabeled(Kg14Description d, List<int[]> lists, int relabelings, String name) {
        int n = d.items(), nc = d.chunkCount();
        Kg14Readout.Pick[] base = Kg14Readout.select(new Kg14Circuit(d, lists.size()), lists.toArray(int[][]::new), DT);
        for (int r = 0; r < relabelings; r++) {
            SplittableRandom rng = SeedStreams.rng("Kg14RelabelingTest", name, Stream.TEST, r);
            int[] item = permutation(n, rng), chunk = permutation(nc, rng);
            Kg14Description e = relabel(d, item, chunk);
            int[][] moved = lists.stream().map(l -> map(l, item)).toArray(int[][]::new);
            Kg14Readout.Pick[] got = Kg14Readout.select(new Kg14Circuit(e, lists.size()), moved, DT);
            for (int b = 0; b < lists.size(); b++) {
                String what = name + " relabeling " + r + " list " + Arrays.toString(lists.get(b));
                assertTrue(base[b].winner() >= 0, what + ": the original selects a chunk");
                assertEquals(chunk[base[b].winner()], got[b].winner(), what + ": winner is the renamed chunk");
                assertEquals(base[b].step(), got[b].step(), what + ": crossing step");
            }
        }
    }

    /** Every ordered list over 4 items (64 chunks), under three random relabelings. */
    @Test
    void everyListOfTheSixtyFourChunkFieldSelectsTheRenamedChunk() {
        selectionIsRelabeled(Kg14Fixture.field(0, 4), Kg14OracleTest.orderedLists(4), 3, "n4");
    }

    /** 205 chunks: 24 lists of every length, one relabeling per field. */
    @Test
    void listsOfTheTwoHundredFiveChunkFieldSelectTheRenamedChunk() {
        for (int seed : new int[] {1, 2}) {
            List<int[]> all = Kg14OracleTest.orderedLists(5), pick = new ArrayList<>();
            SplittableRandom rng = SeedStreams.rng("Kg14RelabelingTest", "n5-lists", Stream.TEST, seed);
            for (int k = 0; k < 24; k++) {
                pick.add(all.get(rng.nextInt(all.size())));
            }
            selectionIsRelabeled(Kg14Fixture.field(seed, 5), pick, 1, "n5-seed" + seed);
        }
    }

    /** The whole c vector, not only its argmax, follows the renaming. */
    @Test
    void theChunkStatesFollowTheRenamingAtEveryCheckStep() {
        Kg14Description d = Kg14Fixture.field(3, 5);
        int n = d.items(), nc = d.chunkCount();
        int[][] lists = {{0, 1, 2}, {4, 2}, {3}, {1, 3, 0, 4}};
        Kg14Readout.Pick[] picks = Kg14Readout.select(new Kg14Circuit(d, lists.length), lists, DT);
        double worst = 0;
        for (int r = 0; r < 2; r++) {
            SplittableRandom rng = SeedStreams.rng("Kg14RelabelingTest", "states", Stream.TEST, r);
            int[] item = permutation(n, rng), chunk = permutation(nc, rng);
            Kg14Description e = relabel(d, item, chunk);
            for (int l = 0; l < lists.length; l++) {
                int[] list = lists[l];
                assertTrue(picks[l].winner() >= 0, "the list " + Arrays.toString(list) + " selects");
                // the crossing step, where c is largest and the argmax decided, and halfway to it
                int steps = r == 0 ? picks[l].step() : picks[l].step() / 2;
                float[] a = runC(d, list, steps), b = runC(e, map(list, item), steps);
                double top = 0;
                for (int j = 0; j < nc; j++) {
                    double diff = Math.abs(a[j] - b[chunk[j]]);
                    worst = Math.max(worst, diff);
                    top = Math.max(top, a[j]);
                    assertTrue(diff <= STATE_BOUND, "list " + Arrays.toString(list) + " chunk " + j + ": " + a[j]
                                                    + " against renamed " + b[chunk[j]]);
                }
                if (r == 0) {
                    assertTrue(top > Kg14Params.THRESHOLD, "c crosses at the crossing step: top c " + top);
                }
            }
        }
        System.out.printf("== relabeling: worst |c - renamed c| %.2e%n", worst);
    }
}
