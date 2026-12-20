// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.kg14.Kg14Circuit;
import com.hellblazer.lamina.cortical.kg14.Kg14Description;
import com.hellblazer.lamina.cortical.kg14.Kg14Gates;
import com.hellblazer.lamina.cortical.kg14.Kg14Params;
import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * RDR-103 checks for the closed loop between KG14's chunk field and LIST PARSE ({@link ResonantList}).
 * The Phase 2 fixtures use {@link #FIXTURE_GAIN} and the Phase 3 calibration check reads {@link ResonantList#G_X}.
 *
 * <p>Tests 1 to 7 are RDR lines 801 to 807 and the Test Plan; 8 to 10 are the pins that resolve lamina-2gc (RDR lines 370 to 383 and 755).
 */
class ResonantListTest {

    static final int ITEMS = ListStoreTest.ITEMS;
    static final int[][] LISTS = ListStoreTest.LISTS;
    static final int SPU = ListStoreTest.SPU;

    /** Fixture gain within the band spike D found usable (.0845 times 1/8 to 1/4, Key Discovery 23). */
    static final float FIXTURE_GAIN = 0.02f;

    static final ResonantList.Options CLOSED_ONLY = new ResonantList.Options(true, Kg14Gates.OFF, false);
    static final ResonantList.Options FULL = new ResonantList.Options(true, Kg14Gates.ON, true);

    static Kg14Description field() {
        return Kg14Description.seeded(ITEMS, 3, Kg14Params.CHOSEN, Kg14Params.LIST_CAP);
    }

    static ListRecall recall(int stepsPerUnit) {
        return ListRecall.standard(MotorParams.working()).withSteps(stepsPerUnit);
    }

    /** The store with LISTS[0..k) learned into the chunks of {@code field} that carry their item sets. */
    static ListStore learned(Kg14Description field, int k) {
        var s = new ListStore(ITEMS);
        for (int i = 0; i < k; i++) {
            s.learn(ListStoreTest.chunkOf(field, LISTS[i]), LISTS[i], new ListStore.Window(0, 5.0 * LISTS[i].length), SPU);
        }
        return s;
    }

    /** Test 1, RDR line 803 and Test Plan line 868: every option off, {@code recall} is {@code ListRecall.run}, bit for bit. */
    @Test
    void withEveryOptionOffRecallIsListRecallRunBitForBit() {
        var field = field();
        int nc = field.chunkCount(), k = LISTS.length;
        var s = learned(field, k);
        int[] cells = new int[k + 1];
        for (int i = 0; i < k; i++) {
            cells[i] = ListStoreTest.chunkOf(field, LISTS[i]);
        }
        cells[k] = ListStoreTest.chunkOf(field, new int[] {2, 3});
        var readouts = new ListRecall.Readout[] {new ListRecall.Readout(s.rows(nc, false), false),
                                                 new ListRecall.Readout(s.rows(nc, false), true),
                                                 new ListRecall.Readout(s.rows(nc, true), false)};
        var base = recall(500);
        var expectedTrace = new ListRecall.FieldTrace();
        int[][][] expected = base.run(field, cells, readouts, 7, expectedTrace);
        var trace = new ResonantList.Trace(false);
        int[][][] got = new ResonantList(base, FIXTURE_GAIN, ResonantList.Options.OPEN).recall(field, cells, readouts, 7, trace);
        assertTrue(expected[0][0].length > 0, "the reference run replays a list, so the comparison is not between two silences");
        assertTrue(Arrays.deepEquals(expected, got), "performed items, every readout and member");
        for (int b = 0; b <= k; b++) {
            assertArrayEquals(expectedTrace.cued[b], trace.cued[b], 0f, "the cued cell's c, member " + b);
            assertArrayEquals(expectedTrace.sum[b], trace.sum[b], 0f, "the field's total c, member " + b);
        }
    }

    /**
     * Test 2, RDR line 804 and Test Plan line 871: the converse of {@code ListStoreTest#theFieldDoesNotDependOnLayer6}. With the loop closed the cued
     * chunk's trace differs between the learned rows and a matrix of ones, and the two runs perform differently. Read with the loop closed alone
     * (the narrowest option set that closes it) and with the gates and the H form on.
     */
    @Test
    void theFieldDependsOnLayer6WhenTheLoopIsClosed() {
        var field = field();
        int nc = field.chunkCount(), cell = ListStoreTest.chunkOf(field, LISTS[2]);
        var s = learned(field, LISTS.length);
        float[] ones = new float[nc * ITEMS];
        Arrays.fill(ones, 1f);
        for (var options : new ResonantList.Options[] {CLOSED_ONLY, FULL}) {
            var rl = new ResonantList(recall(1000), FIXTURE_GAIN, options);
            var learnedTrace = new ResonantList.Trace(false);
            var onesTrace = new ResonantList.Trace(false);
            int[] withRows = rl.recall(field, new int[] {cell}, new ListRecall.Readout[] {new ListRecall.Readout(s.rows(nc, false), false)}, 7, learnedTrace)[0][0];
            int[] withOnes = rl.recall(field, new int[] {cell}, new ListRecall.Readout[] {new ListRecall.Readout(ones, false)}, 7, onesTrace)[0][0];
            assertTrue(!Arrays.equals(learnedTrace.cued[0], onesTrace.cued[0]), options + ": the cued chunk's c depends on M");
            assertTrue(!Arrays.equals(withRows, withOnes), options + ": a matrix of ones performs something else: " + Arrays.toString(withOnes));
        }
    }

    /**
     * Test 3, RDR line 805 and Test Plan line 873 (Key Discovery 22): with the H form an item that is not presented keeps Y exactly 0 at every step
     * of a store presentation, though every chunk's row is a row of ones. Controls: a presented item's Y rises, and without the H form an
     * unpresented item's Y does not stay 0, so the read-back does reach layer 6 and only H(Y_i) holds it off.
     */
    @Test
    void anUnpresentedItemsYStaysExactlyZeroWithTheHForm() {
        var field = field();
        int nc = field.chunkCount(), cell = ListStoreTest.chunkOf(field, new int[] {0, 1});
        int[] list = {0, 1};
        float[] ones = new float[nc * ITEMS];
        Arrays.fill(ones, 1f);
        var window = new ListStore.Window(0, 5.0 * list.length);
        var h = new ResonantList.Trace(true);
        new ResonantList(recall(1000), FIXTURE_GAIN, FULL).store(field, cell, list, ones, window, SPU, h);
        float presented = 0f;
        for (int s = 0; s < h.y[0].length; s++) {
            for (int i = 0; i < ITEMS; i++) {
                if (i >= list.length) {
                    assertEquals(0f, h.y[0][s][i], "item " + i + " is not presented, step " + s);
                } else {
                    presented = Math.max(presented, h.y[0][s][i]);
                }
            }
        }
        assertTrue(presented > 0f, "a presented item's Y rises: " + presented);
        var plain = new ResonantList.Trace(true);
        new ResonantList(recall(1000), FIXTURE_GAIN, new ResonantList.Options(true, Kg14Gates.ON, false)).store(field, cell, list, ones, window, SPU, plain);
        float unpresented = 0f;
        for (float[] y : plain.y[0]) {
            for (int i = list.length; i < ITEMS; i++) {
                unpresented = Math.max(unpresented, y[i]);
            }
        }
        assertTrue(unpresented > 0f, "without the H form the read-back raises an unpresented item: " + unpresented);
    }

    /** Bytes the calling thread has allocated. */
    private static long allocated() {
        return ((com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean()).getCurrentThreadAllocatedBytes();
    }

    /**
     * Test 4, RDR line 806, Failure Modes line 760 and Test Plan line 874: the step loops of store and recall, every option on, allocate nothing;
     * more steps allocate no more (the pattern of {@code ListStoreTest#theStepsOfStoreAndRecallAllocateNothing}).
     */
    @Test
    void theStepLoopsAllocateNothing() {
        var field = field();
        int nc = field.chunkCount(), cell = ListStoreTest.chunkOf(field, LISTS[1]);
        var s = learned(field, LISTS.length);
        float[] rows = s.rows(nc, false);
        var window = new ListStore.Window(0, 5.0 * LISTS[1].length);
        var rl = new ResonantList(recall(500), FIXTURE_GAIN, FULL);
        rl.store(field, cell, LISTS[1], rows, window, 500, null); // warm the classes and the JIT before measuring
        long a0 = allocated();
        rl.store(field, cell, LISTS[1], rows, window, 500, null);
        long a1 = allocated();
        rl.store(field, cell, LISTS[1], rows, window, 1000, null);
        long a2 = allocated();
        assertEquals(a1 - a0, a2 - a1, 4096, "ResonantList.store: bytes at 500 steps per unit " + (a1 - a0) + ", at 1000 " + (a2 - a1));
        var rd = new ListRecall.Readout[] {new ListRecall.Readout(rows, false)};
        rl.recall(field, new int[] {cell}, rd, 1, null);
        long b0 = allocated();
        rl.recall(field, new int[] {cell}, rd, 1, null);
        long b1 = allocated();
        new ResonantList(recall(1000), FIXTURE_GAIN, FULL).recall(field, new int[] {cell}, rd, 1, null);
        long b2 = allocated();
        assertEquals(b1 - b0, b2 - b1, 65536, "ResonantList.recall: bytes at 500 steps per unit " + (b1 - b0) + ", at 1000 " + (b2 - b1));
        // settle, probe and probePerformed (the scorers of the g_X sweep and of criterion (c)): doubling the steps per unit doubles the steps and adds no bytes per step
        int[][] two = {LISTS[0], LISTS[1]};
        rl.settle(field, two, 250);
        long c0 = allocated();
        rl.settle(field, two, 250);
        long c1 = allocated();
        rl.settle(field, two, 500);
        long c2 = allocated();
        assertEquals(c1 - c0, c2 - c1, 65536, "ResonantList.settle: bytes at 250 steps per unit " + (c1 - c0) + ", at 500 " + (c2 - c1));
        int[] prefix = Arrays.copyOf(LISTS[1], 2);
        int fin = LISTS[1][2];
        rl.probe(field, rows, prefix, fin, 1, 250);
        long d0 = allocated();
        rl.probe(field, rows, prefix, fin, 1, 250);
        long d1 = allocated();
        rl.probe(field, rows, prefix, fin, 1, 500);
        long d2 = allocated();
        assertEquals(d1 - d0, d2 - d1, 65536, "ResonantList.probe: bytes at 250 steps per unit " + (d1 - d0) + ", at 500 " + (d2 - d1));
        rl.probePerformed(field, rows, prefix, fin, 1, 250);
        long e0 = allocated();
        rl.probePerformed(field, rows, prefix, fin, 1, 250);
        long e1 = allocated();
        rl.probePerformed(field, rows, prefix, fin, 1, 500);
        long e2 = allocated();
        assertEquals(e1 - e0, e2 - e1, 65536, "ResonantList.probePerformed: bytes at 250 steps per unit " + (e1 - e0) + ", at 500 " + (e2 - e1));
        var sp = new ResonantList.ReadBackSplit(learnedMask(field, LISTS.length)); // lamina-c5b: the recorder adds nothing per step
        rl.probePerformed(field, rows, prefix, fin, 1, 250, sp);
        long f0 = allocated();
        rl.probePerformed(field, rows, prefix, fin, 1, 250, sp);
        long f1 = allocated();
        rl.probePerformed(field, rows, prefix, fin, 1, 500, sp);
        long f2 = allocated();
        assertEquals(f1 - f0, f2 - f1, 65536, "ResonantList.probePerformed with the read-back split: bytes at 250 steps per unit " + (f1 - f0) + ", at 500 " + (f2 - f1));
    }

    /**
     * Test 5, RDR line 806 and Test Plan lines 876 to 877: the cue-phase read-back carries no gate. With the z of the read-back forced to 0 on every
     * chunk the layer 6 trajectory over the cue (15 units) equals the one with z at 1, bit for bit. Control: after the cue, where the read-back is
     * gated, the two differ, so the lever reaches the read-back. The other half of the Test Plan's sentence, that the chunk's self-excitation is the
     * gated term, is {@code Kg14GatesTest#theSelfTermIsTheOneTheGateMultiplies}.
     */
    @Test
    void theCuePhaseReadBackCarriesNoGate() {
        var field = field();
        int nc = field.chunkCount(), cell = ListStoreTest.chunkOf(field, LISTS[2]);
        var s = learned(field, LISTS.length);
        var rd = new ListRecall.Readout[] {new ListRecall.Readout(s.rows(nc, false), false)};
        var base = recall(500);
        var open = new ResonantList.Trace(true);
        var shut = new ResonantList.Trace(true);
        var rl = new ResonantList(base, FIXTURE_GAIN, FULL);
        rl.withReadBackGate(1f).recall(field, new int[] {cell}, rd, 7, open);
        rl.withReadBackGate(0f).recall(field, new int[] {cell}, rd, 7, shut);
        int cueSteps = Math.round(base.cueUnits() * base.stepsPerUnit());
        for (int step = 0; step < cueSteps; step++) {
            assertArrayEquals(open.y[0][step], shut.y[0][step], 0f, "layer 6 during the cue, step " + step);
        }
        boolean differs = false;
        for (int step = cueSteps; step < open.y[0].length && !differs; step++) {
            differs = !Arrays.equals(open.y[0][step], shut.y[0][step]);
        }
        assertTrue(differs, "after the cue the gated read-back moves layer 6 with z");
    }

    /**
     * lamina-gxc: the first crossing (RDR-102's recognition measure) is read from the same run as the settled chunk. The settled readings are those of
     * {@code settle}; a weak gain crosses nothing; a list whose settled reading is a chunk has crossed by then; and the crossing chunk is the largest chunk at the
     * first step above .2, which need not be the settled chunk.
     */
    @Test
    void settleBothReadsTheFirstCrossingBesideTheSettledChunk() {
        var field = field();
        var base = recall(500);
        var weak = new ResonantList(base, 1e-9f, CLOSED_ONLY).settleBoth(field, LISTS, 500);
        var rl = new ResonantList(base, 10f, CLOSED_ONLY);
        var strong = rl.settleBoth(field, LISTS, 500);
        var plain = rl.settle(field, LISTS, 500);
        for (int b = 0; b < LISTS.length; b++) {
            assertEquals(-1, weak.first()[b], "a weak gain crosses nothing, list " + b);
            assertEquals(plain[b].chunk(), strong.settled()[b].chunk(), "the settled reading is settle's, list " + b);
            assertArrayEquals(plain[b].c(), strong.settled()[b].c(), 0f, "the settled c is settle's, list " + b);
            if (strong.settled()[b].chunk() >= 0) {
                assertTrue(strong.first()[b] >= 0, "a list settled on a chunk crossed .2 on the way, list " + b);
            }
        }
        // at this gain the field commits to a chunk early on lists 1 to 3 that it has left by the settled reading, and list 0 crosses on another chunk than it settles on
        assertTrue(strong.first()[1] >= 0 && strong.settled()[1].chunk() == -1, "list 1 crossed and then left: first " + strong.first()[1]);
        assertTrue(strong.first()[0] >= 0 && strong.first()[0] != strong.settled()[0].chunk(), "list 0 crosses on chunk " + strong.first()[0] + " and settles on " + strong.settled()[0].chunk());
    }

    /** lamina-uii.1.5.4: g_X is frozen at the sweep's choice (.0845 x 1/4), equal to the committed record and to the README, and the constructor without a gain uses it. */
    @Test
    void theFrozenGainIsTheSweepsChoiceAndTheDefaultConstructorUsesIt() throws Exception {
        assertEquals((float) (0.0845 * 0.25), ResonantList.G_X, 0f, "the grid value .0845 x 1/4");
        float recorded = Float.parseFloat(java.nio.file.Files.readString(java.nio.file.Path.of("docs/list-resonance/calibrate/gx.txt")).trim());
        assertEquals(recorded, ResonantList.G_X, 0f, "gx.txt, the run's record of the chosen gain");
        String readme = java.nio.file.Files.readString(java.nio.file.Path.of("docs/list-resonance/README.md"));
        assertTrue(readme.contains("g_X = 0.021125"), "the README states the frozen value");
        var field = field();
        int cell = ListStoreTest.chunkOf(field, LISTS[1]);
        var rows = new ListRecall.Readout[] {new ListRecall.Readout(learned(field, LISTS.length).rows(field.chunkCount(), false), false)};
        var explicit = new ResonantList(recall(500), ResonantList.G_X, FULL).recall(field, new int[] {cell}, rows, 3, null);
        var byDefault = new ResonantList(recall(500), FULL).recall(field, new int[] {cell}, rows, 3, null);
        assertTrue(Arrays.deepEquals(explicit, byDefault), "the default constructor is the frozen gain");
        // the gain acts on the settle and probe paths (X into the chunk cells); the readings of the default constructor are those of ResonantList.G_X, bit for bit
        var viaDefault = new ResonantList(recall(500), CLOSED_ONLY).settleBoth(field, LISTS, 500);
        var viaGain = new ResonantList(recall(500), ResonantList.G_X, CLOSED_ONLY).settleBoth(field, LISTS, 500);
        for (int b = 0; b < LISTS.length; b++) {
            assertArrayEquals(viaGain.settled()[b].c(), viaDefault.settled()[b].c(), 0f, "settled c, list " + b);
        }
        assertTrue(!Arrays.equals(viaGain.settled()[0].c(), new ResonantList(recall(500), 0.5f, CLOSED_ONLY).settleBoth(field, LISTS, 500).settled()[0].c()), "another gain reads differently, so the comparison discriminates");
        assertTrue(explicit[0][0].length > 0, "and the cue performs something, so the comparison is not between two silences");
    }

    /** The first crossing of a list does not depend on the other members of the batch: the same list alone settles and crosses as it does in the batch. */
    @Test
    void settleBothReadsEachMemberOnItsOwn() {
        var field = field();
        var rl = new ResonantList(recall(500), 10f, CLOSED_ONLY);
        var batch = rl.settleBoth(field, LISTS, 500);
        for (int b = 0; b < LISTS.length; b++) {
            var alone = rl.settleBoth(field, new int[][] {LISTS[b]}, 500);
            assertEquals(batch.first()[b], alone.first()[0], "first crossing of list " + b);
            assertEquals(batch.settled()[b].chunk(), alone.settled()[0].chunk(), "settled chunk of list " + b);
        }
    }

    /**
     * Test 6, RDR lines 394 to 397 and 808 (the sweep) and Test Plan line 878: the scorer reads each list at the settled chunk, the largest chunk
     * above .2 at 10 time units after the presentation ends. It reads at that step, reads the largest chunk and no other, and reads no chunk when
     * none is above .2. A weak gain leaves every chunk below .2 and a strong one puts some above; that pins the reading, not the recognition rate.
     */
    @Test
    void theSweepScorerReadsTheSettledChunk() {
        var field = field();
        var base = recall(1000);
        var weak = new ResonantList(base, 1e-9f, CLOSED_ONLY).settle(field, LISTS, 500);
        var strong = new ResonantList(base, 10f, CLOSED_ONLY).settle(field, LISTS, 500);
        assertEquals(LISTS.length, strong.length);
        boolean some = false;
        for (int b = 0; b < LISTS.length; b++) {
            long ends = new ListParseProtocol(LISTS[b], ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, 500).steps();
            assertEquals(-1, weak[b].chunk(), "a weak gain leaves every chunk below .2, list " + b);
            for (var r : new ResonantList.Reading[] {weak[b], strong[b]}) {
                assertEquals(ends + 10L * 500, r.step(), "read 10 time units after the presentation ends, list " + b);
                int arg = 0;
                for (int j = 1; j < r.c().length; j++) {
                    arg = r.c()[j] > r.c()[arg] ? j : arg;
                }
                assertEquals(r.c()[arg] > Kg14Params.THRESHOLD ? arg : -1, r.chunk(), "the largest chunk above .2, list " + b);
            }
            some |= strong[b].chunk() >= 0;
        }
        assertTrue(some, "a strong gain puts a chunk above .2 for some list");
    }

    /**
     * Test 7, RDR line 807 and criterion (c)'s control (line 498): C1, the chunk gate held at 1 (lambda = mu = 0 for z_J) with Z^X and eq 7's Z on,
     * is bit-identical to the same run with the gate option off. The run is a store presentation with the loop closed and the H form on.
     */
    @Test
    void theHeldGateControlIsBitIdenticalToTheGateOptionOff() {
        var field = field();
        int nc = field.chunkCount(), cell = ListStoreTest.chunkOf(field, LISTS[0]);
        float[] rows = learned(field, LISTS.length).rows(nc, false);
        var window = new ListStore.Window(0, 5.0 * LISTS[0].length);
        var off = new ResonantList.Trace(true);
        var c1 = new ResonantList.Trace(true);
        float[] rowOff = new ResonantList(recall(1000), FIXTURE_GAIN, new ResonantList.Options(true, Kg14Gates.OFF, true)).store(field, cell, LISTS[0], rows, window, SPU, off);
        float[] rowC1 = new ResonantList(recall(1000), FIXTURE_GAIN, new ResonantList.Options(true, Kg14Gates.of(Kg14Params.EPS, 0f, 0f), true)).store(field, cell, LISTS[0], rows, window, SPU, c1);
        float peak = 0f;
        for (float v : off.sum[0]) {
            peak = Math.max(peak, Math.abs(v)); // the sum of c over every chunk: most chunks are inhibited below 0
        }
        assertTrue(peak > 0f, "the loop moved the field, so the comparison is not between two silences");
        assertArrayEquals(rowOff, rowC1, 0f, "the stored row");
        assertArrayEquals(off.cued[0], c1.cued[0], 0f, "the committed chunk's c");
        assertArrayEquals(off.sum[0], c1.sum[0], 0f, "the field's total c");
        for (int s = 0; s < off.y[0].length; s++) {
            assertArrayEquals(off.y[0][s], c1.y[0][s], 0f, "layer 6, step " + s);
        }
    }

    /**
     * Test 8, lamina-2gc pin 1 (RDR lines 370 to 383, 755): one split step of the loop's chunk terms against {@code Kg14Circuit}'s own eq 6. KG14 is
     * loaded with x = g_X [X]+ and Z = Z^X and stepped with its own sums; a second KG14 is loaded at rest (x = 0, Z = 1, so its own sums are zero),
     * given {@link ResonantList#splitLoop} on the same c and stepped. The chunk increments agree to first order: the one-step difference is zero or falls
     * by a factor between 3.5 and 4.5 when dt halves.
     *
     * <p>That comparison is dominated by the coupling through KG14's masking pool (H is 562), so each term is pinned alone as well, from c = 0 where
     * the pool, the self-excitation and the other chunks' rectified signals are all 0: with only item 0 active the chunks that contain it differ by
     * the second-order size (the bottom-up sum), and with only item 5 active the chunks that do not contain it differ by the second-order size (the
     * off-surround, a hundred times the bottom-up sum). A coefficient wrong by a factor of 2 shows at the first-order size, 10 to 100 times these bounds.
     */
    @Test
    void oneSplitStepOfTheLoopAgreesWithKg14sOwnEq6ToFirstOrder() {
        var field = field();
        float[] x = {0.03f, 0.11f, 0f, 0.2f, 0.07f, 0.02f}; // LIST PARSE's layer 4, scaled down so that one step stays inside c > 0
        float[] zx = {1f, 0.8f, 0.6f, 1f, 0.9f, 0.5f};
        float dt = (float) Math.scalb(1.0, -7);
        double big = oneStepDifference(field, x, zx, dt, j -> true, true), small = oneStepDifference(field, x, zx, dt / 2f, j -> true, true);
        assertTrue(big < 1e-2, "the two arms agree to the step's own size: " + big);
        if (big != 0.0) {
            double ratio = big / small;
            assertTrue(ratio >= 3.5 && ratio <= 4.5, "the difference falls by " + ratio + " when dt halves (" + big + " to " + small + ")");
        }
        float[] one = new float[ITEMS], gate = new float[ITEMS];
        Arrays.fill(gate, 0.8f);
        float step = (float) Math.scalb(1.0, -8);
        one[0] = 1f;
        double bottomUp = oneStepDifference(field, one, gate, step, j -> Arrays.stream(field.sets()[j]).anyMatch(i -> i == 0), false);
        assertTrue(bottomUp < 1e-6, "the bottom-up sum alone, chunks containing item 0: " + bottomUp);
        one[0] = 0f;
        one[5] = 1f;
        double offSurround = oneStepDifference(field, one, gate, step, j -> Arrays.stream(field.sets()[j]).noneMatch(i -> i == 5), false);
        assertTrue(offSurround < 1e-5, "the off-surround alone, chunks not containing item 5: " + offSurround);
    }

    /** The largest difference in c over the chunks {@code kept} selects after one step of the two arms of test 8; c starts at 0, or varied in (0, .2] when {@code varied}. */
    private static double oneStepDifference(Kg14Description field, float[] x, float[] zx, float dt, java.util.function.IntPredicate kept, boolean varied) {
        int n = field.items(), nc = field.chunkCount();
        var own = new Kg14Circuit(field, 1);
        var split = new Kg14Circuit(field, 1);
        float[] a = new float[own.memberState()], b = new float[split.memberState()];
        int zAt = 2 * n, cAt = 3 * n; // [x][y][Z] then [c]
        for (int i = 0; i < n; i++) {
            a[i] = FIXTURE_GAIN * Math.max(x[i], 0f);
            a[zAt + i] = zx[i];
            b[zAt + i] = 1f; // Z at rest, x at rest: KG14's own sums are zero
        }
        for (int j = 0; j < nc; j++) {
            a[cAt + j] = b[cAt + j] = varied ? 0.1f + 0.05f * (j % 3) : 0f;
        }
        own.load(0, a);
        split.load(0, b);
        own.step(dt);
        ResonantList.splitLoop(field, FIXTURE_GAIN, x, zx, split.upper().state(), 1, dt);
        split.step(dt);
        double most = 0.0;
        for (int j = 0; j < nc; j++) {
            if (kept.test(j)) {
                most = Math.max(most, Math.abs(own.c(j, 0) - split.c(j, 0)));
            }
        }
        return most;
    }

    /**
     * Test 9, lamina-2gc pin 2 (RDR lines 392 to 393): Z^X with X held at a constant reaches {@code eps / (eps + lambda g_X X + mu (g_X X)^2)}, eq 7's
     * form on the signal g_X [X]+, within 1e-4. An item at X = 0 and one below 0 keep Z^X = 1.
     */
    @Test
    void zxHeldAtAConstantReachesEq7sEquilibrium() {
        float[] x = {0f, -1f, 10f, 20f};
        float[] zx = new float[x.length];
        Arrays.fill(zx, 1f);
        float dt = (float) Math.scalb(1.0, -6);
        int steps = (int) Math.round(120 / dt); // 120 time units, eighteen time constants of the slowest item here (X = 10, rate .15)
        for (int s = 0; s < steps; s++) {
            ResonantList.splitGate(FIXTURE_GAIN, x, zx, 1, dt);
        }
        for (int i = 0; i < x.length; i++) {
            double sig = FIXTURE_GAIN * Math.max(x[i], 0f);
            double eq = Kg14Params.EPS / (Kg14Params.EPS + Kg14Params.LAMBDA * sig + Kg14Params.MU * sig * sig);
            assertEquals(eq, zx[i], 1e-4, "Z^X at X = " + x[i]);
        }
        assertTrue(zx[3] < 0.5f, "a held item is depleted: " + zx[3]);
    }

    /**
     * Test 10, lamina-2gc pin 3 (RDR lines 370 to 383; line 755 overclaims the converse guard for this): the off-surround's sign. With only an item
     * outside chunk J active the loop's increment to c_J is negative; with only an item inside J active it is positive.
     */
    @Test
    void theOffSurroundIsNegativeForAnItemOutsideAndTheBottomUpPositiveForAnItemInside() {
        var field = field();
        int nc = field.chunkCount(), j = ListStoreTest.chunkOf(field, new int[] {0, 1});
        int inside = 0, outside = 5;
        assertTrue(field.w()[inside * nc + j] > 0f, "the item inside J has a bottom-up weight");
        float dt = (float) Math.scalb(1.0, -8);
        assertTrue(increment(field, outside, j, dt) < 0f, "an item outside J inhibits c_J");
        assertTrue(increment(field, inside, j, dt) > 0f, "an item inside J excites c_J");
    }

    /** The loop's increment to chunk j from one active item (X = .1, Z^X = 1), every c at 0. */
    private static float increment(Kg14Description field, int item, int j, float dt) {
        float[] x = new float[field.items()], zx = new float[field.items()], c = new float[field.chunkCount()];
        x[item] = 0.1f;
        Arrays.fill(zx, 1f);
        ResonantList.splitLoop(field, FIXTURE_GAIN, x, zx, c, 1, dt);
        return c[j];
    }

    /**
     * Not one of the ten: with every option off {@code store} is {@link ListStore#learn}, bit for bit: nothing reaches layer 6 from a field no item
     * excites, so the row is the time mean of Y under the commitment gate (eq 8's limit as a2 goes to 0; RDR-102 erratum).
     */
    @Test
    void withEveryOptionOffStoreIsListStoreLearnBitForBit() {
        var field = field();
        int nc = field.chunkCount(), cell = ListStoreTest.chunkOf(field, LISTS[1]);
        var window = new ListStore.Window(0, 5.0 * LISTS[1].length);
        var plain = new ListStore(ITEMS);
        plain.learn(cell, LISTS[1], window, SPU);
        float[] rows = learned(field, LISTS.length).rows(nc, false);
        float[] row = new ResonantList(recall(500), FIXTURE_GAIN, ResonantList.Options.OPEN).store(field, cell, LISTS[1], rows, window, SPU, null);
        assertArrayEquals(plain.row(cell), row, 0f);
    }

    /**
     * Not one of the ten: the probe reads at the final item's onset (after the prefix interval and the delay) and 10 units after it, and a final item
     * moves the field (with none, the same two instants are read, the screen of criterion (c)).
     */
    @Test
    void theProbeReadsAtTheFinalItemsOnsetAndTenUnitsLater() {
        var field = field();
        int nc = field.chunkCount(), spu = 500;
        float[] rows = learned(field, LISTS.length).rows(nc, false);
        var rl = new ResonantList(recall(spu), 10f, CLOSED_ONLY);
        int[] prefix = {0, 1};
        double delay = 2;
        var with = rl.probe(field, rows, prefix, 3, delay, spu);
        var without = rl.probe(field, rows, prefix, -1, delay, spu);
        long onset = (long) prefix.length * ListParseProtocol.IOI * spu + Math.round(delay * spu);
        assertEquals(onset, with.atOnset().step());
        assertEquals(onset + 10L * spu, with.atReadout().step());
        assertEquals(onset, without.atOnset().step());
        assertArrayEquals(with.atOnset().c(), without.atOnset().c(), 0f, "the final item has not come at its onset");
        assertTrue(!Arrays.equals(with.atReadout().c(), without.atReadout().c()), "the final item moves the field");
    }

    /**
     * Criterion (c) records the order the motor side performs after V_m rises, and does not score it (RDR-103 line 477). The two readings of the probe with
     * the motor side are those of the probe without it, bit for bit (the motor side reads layer 6 and writes nothing into it before the volition rises), and
     * the performance is a list of items within the item range (what it is, is recorded by the study and not asserted).
     */
    @Test
    void theProbeWithTheMotorSideReadsAsTheProbeDoesAndRecordsWhatIsPerformed() {
        var field = field();
        int nc = field.chunkCount(), spu = 500;
        float[] rows = learned(field, LISTS.length).rows(nc, false);
        var rl = new ResonantList(recall(spu), FIXTURE_GAIN, FULL);
        int[] prefix = {0, 1};
        var plain = rl.probe(field, rows, prefix, 3, 1, spu);
        var motor = rl.probePerformed(field, rows, prefix, 3, 1, spu);
        assertArrayEquals(plain.atOnset().c(), motor.probed().atOnset().c(), 0f);
        assertArrayEquals(plain.atReadout().c(), motor.probed().atReadout().c(), 0f);
        assertEquals(plain.atReadout().chunk(), motor.probed().atReadout().chunk());
        for (int item : motor.performed()) {
            assertTrue(item >= 0 && item < ITEMS, "performed item " + item);
        }
    }

    private static boolean[] learnedMask(Kg14Description field, int k) {
        var mask = new boolean[field.chunkCount()];
        for (int i = 0; i < k; i++) {
            mask[ListStoreTest.chunkOf(field, LISTS[i])] = true;
        }
        return mask;
    }

    /** lamina-c5b: the read-back split only reads. The readings and the performed order are those of the run without it, bit for bit. */
    @Test
    void theReadBackSplitObservesAndChangesNothing() {
        var field = field();
        int nc = field.chunkCount(), spu = 500;
        float[] rows = learned(field, LISTS.length).rows(nc, false);
        var rl = new ResonantList(recall(spu), FIXTURE_GAIN, FULL);
        int[] prefix = {0, 1};
        var plain = rl.probePerformed(field, rows, prefix, 3, 1, spu);
        var split = new ResonantList.ReadBackSplit(learnedMask(field, LISTS.length));
        var seen = rl.probePerformed(field, rows, prefix, 3, 1, spu, split);
        assertArrayEquals(plain.probed().atOnset().c(), seen.probed().atOnset().c(), 0f);
        assertArrayEquals(plain.probed().atReadout().c(), seen.probed().atReadout().c(), 0f);
        assertArrayEquals(plain.performed(), seen.performed());
        assertTrue(split.committedBefore() + split.committedAfter() > 0.0, "the committed rows read back something");
        assertThrows(IllegalArgumentException.class, () -> rl.probePerformed(field, rows, prefix, 3, 1, spu, new ResonantList.ReadBackSplit(new boolean[nc + 1])));
    }

    /**
     * lamina-c5b: the current is split by the source chunk. The same run read with every chunk called committed and with every chunk called other has the same
     * total, in the one part or the other; the split by the learned chunks adds to it. With the committed rows at the floor their part is nil and the rest's is
     * not; with the rest at the floor the rest's part is nil and the committed rows' is not.
     */
    @Test
    void theReadBackSplitSeparatesTheCommittedRowsFromTheRest() {
        var field = field();
        int nc = field.chunkCount(), spu = 500, k = LISTS.length;
        float[] rows = learned(field, k).rows(nc, false);
        boolean[] mask = learnedMask(field, k), all = new boolean[nc], none = new boolean[nc];
        Arrays.fill(all, true);
        var rl = new ResonantList(recall(spu), FIXTURE_GAIN, FULL);
        int[] prefix = {0, 1};
        var split = new ResonantList.ReadBackSplit(mask);
        var every = new ResonantList.ReadBackSplit(all);
        var nobody = new ResonantList.ReadBackSplit(none);
        rl.probePerformed(field, rows, prefix, 3, 1, spu, split);
        rl.probePerformed(field, rows, prefix, 3, 1, spu, every);
        rl.probePerformed(field, rows, prefix, 3, 1, spu, nobody);
        assertEquals(every.committedBefore(), nobody.restBefore(), 0.0);
        assertEquals(every.committedAfter(), nobody.restAfter(), 0.0);
        assertEquals(0.0, every.restBefore() + every.restAfter() + nobody.committedBefore() + nobody.committedAfter(), 0.0);
        assertEquals(every.committedBefore(), split.committedBefore() + split.restBefore(), 1e-9 * every.committedBefore(), "the two sources make the whole, before");
        assertEquals(every.committedAfter(), split.committedAfter() + split.restAfter(), 1e-9 * every.committedAfter(), "the two sources make the whole, after");
        assertTrue(split.committedBefore() > 0 && split.restBefore() > 0 && split.committedAfter() > 0 && split.restAfter() > 0,
                   "every part is read: " + split.committedBefore() + " " + split.restBefore() + " " + split.committedAfter() + " " + split.restAfter());
        float[] floor = new ListStore(ITEMS).rows(1, true);
        float[] noCommitted = rows.clone(), noRest = rows.clone();
        for (int j = 0; j < nc; j++) {
            for (int i = 0; i < ITEMS; i++) {
                (mask[j] ? noCommitted : noRest)[j * ITEMS + i] = floor[0];
            }
        }
        var a = new ResonantList.ReadBackSplit(mask);
        var b = new ResonantList.ReadBackSplit(mask);
        rl.probePerformed(field, noCommitted, prefix, 3, 1, spu, a);
        rl.probePerformed(field, noRest, prefix, 3, 1, spu, b);
        assertTrue(a.restBefore() > 0 && a.restAfter() > 0, "the rest still reads back");
        assertTrue(a.committedBefore() < 1e-6 * a.restBefore() && a.committedAfter() < 1e-6 * a.restAfter(), "committed rows at the floor read back nothing");
        assertTrue(b.committedBefore() > 0 && b.committedAfter() > 0, "the committed rows still read back");
        assertTrue(b.restBefore() < 1e-6 * b.committedBefore() && b.restAfter() < 1e-6 * b.committedAfter(), "the rest at the floor reads back nothing");
    }

    /** lamina-c5b: the split is an integral over time units, not a sum over steps: halving the step leaves it within a few percent. */
    @Test
    void theReadBackSplitIsAnIntegralInTimeUnits() {
        var field = field();
        int nc = field.chunkCount();
        float[] rows = learned(field, LISTS.length).rows(nc, false);
        boolean[] mask = learnedMask(field, LISTS.length);
        var coarse = new ResonantList.ReadBackSplit(mask);
        var fine = new ResonantList.ReadBackSplit(mask);
        new ResonantList(recall(250), FIXTURE_GAIN, FULL).probePerformed(field, rows, new int[] {0, 1}, 3, 1, 250, coarse);
        new ResonantList(recall(500), FIXTURE_GAIN, FULL).probePerformed(field, rows, new int[] {0, 1}, 3, 1, 500, fine);
        assertEquals(1.0, coarse.committedBefore() / fine.committedBefore(), .1);
        assertEquals(1.0, coarse.restBefore() / fine.restBefore(), .1);
        assertEquals(1.0, coarse.committedAfter() / fine.committedAfter(), .1);
    }

    /** lamina-c5b: the first phase is the time before the final item's onset, so it cannot depend on the final item; the second can. */
    @Test
    void theReadBackSplitsFirstPhaseEndsAtTheFinalItemsOnset() {
        var field = field();
        int nc = field.chunkCount(), spu = 500;
        float[] rows = learned(field, LISTS.length).rows(nc, false);
        boolean[] mask = learnedMask(field, LISTS.length);
        var rl = new ResonantList(recall(spu), FIXTURE_GAIN, FULL);
        int[] prefix = {0, 1};
        var with = new ResonantList.ReadBackSplit(mask);
        var without = new ResonantList.ReadBackSplit(mask);
        rl.probePerformed(field, rows, prefix, 3, 1, spu, with);
        rl.probePerformed(field, rows, prefix, -1, 1, spu, without);
        assertEquals(without.committedBefore(), with.committedBefore(), 0.0);
        assertEquals(without.restBefore(), with.restBefore(), 0.0);
        assertTrue(with.committedAfter() != without.committedAfter() || with.restAfter() != without.restAfter(), "the final item changes the current after its onset");
    }

    // ------------------------------------------------------------------ lamina-uii.1.5.7 spike: RDR-103 Alternative 3's read-back threshold

    private static void assertSameProbe(ResonantList.PerformedProbe a, ResonantList.PerformedProbe b, String what) {
        assertArrayEquals(a.probed().atOnset().c(), b.probed().atOnset().c(), 0f, what + ": c at onset");
        assertArrayEquals(a.probed().atReadout().c(), b.probed().atReadout().c(), 0f, what + ": c at the readout");
        assertArrayEquals(a.performed(), b.performed(), what + ": the performed order");
    }

    /** A threshold of 0 is f1([c]+), the default's own signal, bit for bit; a threshold above every c reads nothing back, as a forced z of 0 does. */
    @Test
    void theReadBackThresholdAtZeroIsTheDefaultAndAboveEveryChunkIsNoReadBack() {
        var field = field();
        int nc = field.chunkCount(), spu = 250;
        float[] rows = learned(field, LISTS.length).rows(nc, false);
        var g = new ResonantList(recall(spu), FIXTURE_GAIN, FULL);
        int[] prefix = {0, 1};
        var plain = g.probePerformed(field, rows, prefix, 3, 1, spu);
        assertSameProbe(plain, g.withReadBackThreshold(0f).probePerformed(field, rows, prefix, 3, 1, spu), "threshold 0");
        var none = g.withReadBackThreshold(2f).probePerformed(field, rows, prefix, 3, 1, spu);
        assertSameProbe(g.withReadBackGate(0f).probePerformed(field, rows, prefix, 3, 1, spu), none, "threshold 2 against z 0");
        assertFalse(Arrays.equals(plain.probed().atReadout().c(), none.probed().atReadout().c()), "the read-back moves the field in G");
    }

    /** The threshold is the probe's: recall keeps f1(c_J), so a recall with the threshold set is the recall without it. */
    @Test
    void theReadBackThresholdLeavesRecallAlone() {
        var field = field();
        int nc = field.chunkCount(), cell = ListStoreTest.chunkOf(field, LISTS[2]);
        var rd = new ListRecall.Readout[] {new ListRecall.Readout(learned(field, LISTS.length).rows(nc, false), false)};
        var rl = new ResonantList(recall(500), FIXTURE_GAIN, FULL);
        var plain = new ResonantList.Trace(true);
        var thresholded = new ResonantList.Trace(true);
        rl.recall(field, new int[] {cell}, rd, 7, plain);
        rl.withReadBackThreshold(.5f).recall(field, new int[] {cell}, rd, 7, thresholded);
        for (int step = 0; step < plain.y[0].length; step++) {
            assertArrayEquals(plain.y[0][step], thresholded.y[0][step], 0f, "layer 6, step " + step);
        }
    }

    /**
     * lamina-uii.1.5.7 gain test: the probe with its second reading at {@code SETTLE_UNITS} is the probe; with no final item the onset only names an instant, so a
     * probe at delay 10 reads at its onset what the probe at delay 0 reads 10 units after, and its later reading continues the same run.
     */
    @Test
    void theProbesSecondReadingTimeIsAParameterAndANoFinalOnsetIsOnlyAnInstant() {
        var field = field();
        int nc = field.chunkCount(), spu = 250;
        float[] rows = learned(field, LISTS.length).rows(nc, false);
        var g = new ResonantList(recall(spu), FIXTURE_GAIN, FULL);
        int[] list = LISTS[2];
        var plain = g.probe(field, rows, list, -1, 0, spu);
        var same = g.probe(field, rows, list, -1, 0, spu, ResonantList.SETTLE_UNITS);
        assertArrayEquals(plain.atOnset().c(), same.atOnset().c(), 0f);
        assertArrayEquals(plain.atReadout().c(), same.atReadout().c(), 0f);
        var late = g.probe(field, rows, list, -1, ResonantList.SETTLE_UNITS, spu, 30);
        assertArrayEquals(plain.atReadout().c(), late.atOnset().c(), 0f, "the reading at +10");
        assertEquals(plain.atReadout().step() + 30L * spu, late.atReadout().step());
        assertThrows(IllegalArgumentException.class, () -> g.probe(field, rows, list, -1, 0, spu, 0));
        var trace = g.probeTrace(field, rows, list, -1, 0, spu, new int[] {0, 5, 10, 25, 40});
        assertArrayEquals(plain.atOnset().c(), trace[0].c(), 0f, "the trace at 0 is the probe's onset");
        assertArrayEquals(plain.atReadout().c(), trace[2].c(), 0f, "the trace at +10 is the probe's readout");
        assertArrayEquals(late.atReadout().c(), trace[4].c(), 0f, "the trace at +40 is the later probe's readout");
        assertEquals(plain.atOnset().step() + 25L * spu, trace[3].step());
        assertThrows(IllegalArgumentException.class, () -> g.probeTrace(field, rows, list, -1, 0, spu, new int[] {5, 5}));
        assertThrows(IllegalArgumentException.class, () -> g.probeTrace(field, rows, list, -1, 0, spu, new int[] {-1}));
    }

    // ------------------------------------------------------------------ lamina-c5b fix round: the split's values, recomputed independently

    /** The three ways the read-back is taken: G's (gates on, H form), a forced z of .5 beside H, and neither gate nor H. */
    private static ResonantList[] splitVariants(int spu) {
        var g = new ResonantList(recall(spu), FIXTURE_GAIN, FULL);
        return new ResonantList[] {g, g.withReadBackGate(.5f), new ResonantList(recall(spu), FIXTURE_GAIN, CLOSED_ONLY)};
    }

    private static final String[] VARIANT_NAMES = {"G (gates on, H)", "forced z .5 with H", "no gate, no H"};

    /**
     * The split a step makes, from the state it reads and written out again here: {@code dt f1(c_J) z_J Σ_i M_Ji} and {@code dt f1 z Σ_i (1 - Y_i) H(Y_i) M_Ji} by the
     * source's class, as {committed current, rest current, committed applied, rest applied}. {@code z} is the chunk's gate when the read-back is gated, 1 when it is not.
     */
    private static double[] expectedStep(float[] c, float[] y, float[] rows, boolean[] mask, double h3, double dt, Double forcedZ, boolean useGate, boolean useH, ResonantList.Engine e) {
        double[] out = new double[4];
        for (int j = 0; j < mask.length; j++) {
            if (!(c[j] > 0f)) {
                continue;
            }
            double cj = c[j], f1 = cj * cj * cj / (h3 + cj * cj * cj);
            double z = !useGate ? 1.0 : forcedZ != null ? forcedZ : e.kg.chunkGate(j, 0);
            double sum = 0.0, applied = 0.0;
            for (int i = 0; i < ITEMS; i++) {
                double m = rows[j * ITEMS + i], yi = y[i];
                sum += m;
                applied += (1.0 - yi) * (useH ? (yi > 0.0 ? 1.0 : 0.0) : 1.0) * m;
            }
            int at = mask[j] ? 0 : 1;
            out[at] += dt * f1 * z * sum;
            out[2 + at] += dt * f1 * z * applied;
        }
        return out;
    }

    private static void assertClose(double want, double got, double rel, String what) {
        assertEquals(want, got, rel * Math.abs(want) + 1e-12, what);
    }

    /**
     * lamina-c5b: one step on a state set by hand. Chunk cells at 1e-6 (f1 .5), 3e-6, .4, 1e-9 (f1 1e-9) and a negative one, committed and other, a Y with a negative item, a zero item and
     * items near 1, rows that differ by item: the current and the applied drive are written out here, and the recorder agrees to float rounding. A constant factor, a sum over
     * item 0 only, a missing dt, f1, gate, shunt or H would each show. The applied drive summed over the sources is the sum over the items of the increment the read-back makes in Y.
     */
    @Test
    void theReadBackSplitOfOneStepIsDtF1ZSumOfTheRowAndItsAppliedDriveIsWhatYGains() {
        var field = field();
        int nc = field.chunkCount(), spu = 100;
        float[] rows = learned(field, LISTS.length).rows(nc, false);
        boolean[] mask = learnedMask(field, LISTS.length);
        int[] committed = new int[LISTS.length];
        for (int i = 0; i < LISTS.length; i++) {
            committed[i] = ListStoreTest.chunkOf(field, LISTS[i]);
        }
        int[] others = java.util.stream.IntStream.range(0, nc).filter(j -> !mask[j]).limit(3).toArray();
        double h3 = recall(spu).params().f1Cube();
        float dt = .01f, dtAfter = .02f;
        var variants = splitVariants(spu);
        for (int v = 0; v < variants.length; v++) {
            var e = variants[v].new Engine(field, 1);
            float[] c = e.kg.upper().state(); // [chunk][batch] then the chunk gates, which are left at their start
            Arrays.fill(c, 0, nc, 0f);
            c[committed[0]] = 1e-6f;
            c[committed[1]] = .4f;
            c[committed[2]] = -.3f;
            c[committed[3]] = 3e-6f;
            c[others[0]] = .2f;
            c[others[1]] = 1e-9f;
            c[others[2]] = 5e-6f;
            e.computeF1();
            boolean useGate = e.readBackGated(), useH = v < 2;
            Double forced = v == 1 ? Double.valueOf(.5) : null;
            float[] lower = new float[2 * ITEMS];
            float[] yStart = {.3f, -.2f, 0f, .6f, .9f, .05f};
            System.arraycopy(yStart, 0, lower, ITEMS, ITEMS);
            var split = new ResonantList.ReadBackSplit(mask);
            double[] before = expectedStep(c, yStart, rows, mask, h3, dt, forced, useGate, useH, e);
            double[] after = expectedStep(c, yStart, rows, mask, h3, dtAfter, forced, useGate, useH, e);
            e.splitReadBack(split, lower, rows, dt, useGate, useH, false);
            e.splitReadBack(split, lower, rows, dtAfter, useGate, useH, true);
            String n = VARIANT_NAMES[v];
            assertClose(before[0], split.committedBefore(), 1e-4, n + " committed current before");
            assertClose(before[1], split.restBefore(), 1e-4, n + " rest current before");
            assertClose(after[0], split.committedAfter(), 1e-4, n + " committed current after");
            assertClose(after[1], split.restAfter(), 1e-4, n + " rest current after");
            assertClose(before[2], split.appliedCommittedBefore(), 1e-4, n + " committed applied before");
            assertClose(before[3], split.appliedRestBefore(), 1e-4, n + " rest applied before");
            assertClose(after[2], split.appliedCommittedAfter(), 1e-4, n + " committed applied after");
            assertClose(after[3], split.appliedRestAfter(), 1e-4, n + " rest applied after");
            assertTrue(before[0] > 0 && before[1] > 0 && before[2] > 0 && before[3] > 0, n + ": every part of the step is nonzero, so the check is not vacuous");
            assertEquals(1, split.stepsBefore());
            assertEquals(1, split.stepsAfter());
            assertTrue(Math.abs(before[0] - before[2]) > 1e-3 * before[0], n + ": the shunt makes the applied drive differ from the current");
            // what the step adds to Y
            float[] pre = lower.clone();
            e.readBack(lower, rows, dt, useGate, useH, 0);
            double gained = 0.0;
            for (int i = 0; i < ITEMS; i++) {
                gained += lower[ITEMS + i] - pre[ITEMS + i];
            }
            assertClose(gained, split.appliedCommittedBefore() + split.appliedRestBefore(), 1e-3, n + ": the applied drive is the increment of Y");
        }
    }

    /**
     * lamina-c5b: a short run of the engine's own steps (the loop held by a layer 4 pattern, the read-back, KG14's step), with the expected split accumulated here from the state
     * each step reads. The two phases are switched at a step set here; the recorder agrees in all eight values and counts the steps of each phase. The applied drive, summed over
     * the sources and phases, is the total the read-back added to Y over the run.
     */
    @Test
    void theReadBackSplitOfAShortRunIsTheSumOfItsStepsAndItsAppliedDriveIsTheTotalGainOfY() {
        var field = field();
        int nc = field.chunkCount(), spu = 100, steps = 300, boundary = 120;
        float[] rows = learned(field, LISTS.length).rows(nc, false);
        boolean[] mask = learnedMask(field, LISTS.length);
        double h3 = recall(spu).params().f1Cube();
        float dt = 1f / spu;
        var variants = splitVariants(spu);
        for (int v = 0; v < variants.length; v++) {
            var e = variants[v].new Engine(field, 1);
            boolean useGate = e.readBackGated(), useH = v < 2;
            Double forced = v == 1 ? Double.valueOf(.5) : null;
            float[] lower = new float[2 * ITEMS];
            for (int i : LISTS[1]) {
                lower[i] = 1f; // layer 4 holds the items of the second list
            }
            float[] yStart = {.3f, .2f, 0f, .6f, -.1f, .05f};
            System.arraycopy(yStart, 0, lower, ITEMS, ITEMS);
            var split = new ResonantList.ReadBackSplit(mask);
            double[] want = new double[8];
            double gained = 0.0;
            for (int s = 0; s < steps; s++) {
                boolean after = s >= boundary;
                e.computeF1();
                float[] y = Arrays.copyOfRange(lower, ITEMS, 2 * ITEMS);
                double[] step = expectedStep(e.kg.upper().state(), y, rows, mask, h3, dt, forced, useGate, useH, e);
                for (int q = 0; q < 2; q++) {
                    want[(after ? 2 : 0) + q] += step[q];
                    want[4 + (after ? 2 : 0) + q] += step[2 + q];
                }
                e.splitReadBack(split, lower, rows, dt, useGate, useH, after);
                e.readBack(lower, rows, dt, useGate, useH, 0);
                for (int i = 0; i < ITEMS; i++) {
                    gained += lower[ITEMS + i] - y[i];
                }
                e.loopStep(lower, dt);
                e.kg.step(dt);
            }
            String n = VARIANT_NAMES[v];
            double[] got = {split.committedBefore(), split.restBefore(), split.committedAfter(), split.restAfter(),
                            split.appliedCommittedBefore(), split.appliedRestBefore(), split.appliedCommittedAfter(), split.appliedRestAfter()};
            for (int q = 0; q < 8; q++) {
                assertTrue(want[q] > 0, n + ": part " + q + " is read, so the check is not vacuous: " + Arrays.toString(want));
                assertClose(want[q], got[q], 1e-3, n + " part " + q);
            }
            assertEquals(boundary, split.stepsBefore(), n);
            assertEquals(steps - boundary, split.stepsAfter(), n);
            assertClose(gained, got[4] + got[5] + got[6] + got[7], 1e-2, n + ": the applied drive is the total gain of Y");
        }
    }

    /**
     * lamina-c5b: the phases of a probe, counted: the first is every step up to the final item's onset (the prefix and the delay), the second every step from the onset to the second
     * reading, ten time units later, and the run is recorded no further. The boundary is pinned from both sides, with and without the final item.
     */
    @Test
    void theReadBackSplitCountsTheStepsBeforeTheFinalItemsOnsetAndFromItToTheSecondReading() {
        var field = field();
        int nc = field.chunkCount(), spu = 100;
        float[] rows = learned(field, LISTS.length).rows(nc, false);
        boolean[] mask = learnedMask(field, LISTS.length);
        var rl = new ResonantList(recall(spu), FIXTURE_GAIN, FULL);
        int[] prefix = {0, 1, 2};
        for (double delay : new double[] {0, 1, 2.5}) {
            for (int finalItem : new int[] {3, -1}) {
                var split = new ResonantList.ReadBackSplit(mask);
                rl.probePerformed(field, rows, prefix, finalItem, delay, spu, split);
                long onset = new ListParseProtocol(prefix, ListParseProtocol.AMPLITUDE, ListParseProtocol.DURATION, ListParseProtocol.IOI, spu).steps() + Math.round(delay * spu);
                assertEquals(onset, split.stepsBefore(), "steps before the onset, delay " + delay + " final " + finalItem);
                assertEquals((long) ResonantList.SETTLE_UNITS * spu, split.stepsAfter(), "steps from the onset to the second reading, delay " + delay + " final " + finalItem);
            }
        }
    }
}
