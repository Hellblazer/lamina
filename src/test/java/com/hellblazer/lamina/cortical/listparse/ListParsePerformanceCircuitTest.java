// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The performance circuit (storage side plus motor side, {@link ListParsePerformanceCircuit}): the storage side is
 * bit-identical to the plain kit circuit with the performance path attached and run, and short lists come back in order
 * once the rehearsal gate opens.
 */
class ListParsePerformanceCircuitTest {

    static ListParseDescription inert(int items) {
        return new ListParseDescription(items, new int[][] {{0}}, new float[items], new float[items], ListParseParams.published());
    }

    @Test
    void storageSideIsBitIdenticalWithThePerformancePathAttached() {
        int[][] lists = {{0, 1, 2, 3, 4}, {4, 3, 2, 1, 0}, {1, 2, 3}};
        int m = lists.length;
        var d = ListParseKitTest.seeded(5, ListParseKitTest.CHUNKS, ListParseParams.published().withTopDown(true), 7L);
        var plain = new ListParseKitCircuit(d, m);
        var perf = new ListParsePerformanceCircuit(d, MotorParams.engineered(), m, 8);
        ListParseProtocol[] p = new ListParseProtocol[m];
        for (int b = 0; b < m; b++) p[b] = ListParseProtocol.serial(lists[b]);
        long n = p[0].steps();
        for (long s = 0; s < n; s++) {
            for (int b = 0; b < m; b++) {
                p[b].write(s, plain.input(), plain.items(), b, m);
                p[b].write(s, perf.input(), perf.items(), b, m);
                perf.setVolition(b, s > n / 2 ? 1f : 0f); // the motor side runs, and must not reach back
            }
            plain.step(p[0].dt());
            perf.step(p[0].dt());
            assertArrayEquals(plain.lower().state(), perf.storage().lower().state(), "lower at step " + s);
            assertArrayEquals(plain.upper().state(), perf.storage().upper().state(), "upper at step " + s);
        }
        assertTrue(perf.selections(0) > 0, "the motor side did run: selections " + perf.selections(0));
    }

    @Test
    void shortListsAreRecalledInOrderAfterTheGateOpens() {
        var c = new ListParseCapabilityShim().runShort(MotorParams.engineered(), 3);
        for (var t : c) {
            assertArrayEquals(t.list(), t.performed(), Arrays.toString(t.list()) + " performed " + Arrays.toString(t.performed()));
        }
    }

    @Test
    void inhibitionOfReturnIsWhatStopsPerseveration() {
        // the engineered circuit and the same circuit with both inhibitions of return knocked out, on the same lists
        var cond = new ListParsePerformanceHarness.Condition("ior", MotorParams.engineered(), 4, 0f, 8);
        var knock = new ListParsePerformanceHarness.Condition("ior-off", MotorParams.engineered().withIorGain(0f).withIorTraceGain(0f), 4, 0f, 8);
        var with = ListParsePerformanceHarness.runBatch(cond, 8, 5L);
        var without = ListParsePerformanceHarness.runBatch(knock, 8, 5L);
        int perseverated = 0, perseveratedWith = 0;
        for (var t : without) if (ListParsePerformanceHarness.perseverated(t)) perseverated++;
        for (var t : with) if (ListParsePerformanceHarness.perseverated(t)) perseveratedWith++;
        assertEquals(0, perseveratedWith, "with inhibition of return nothing is repeated");
        assertTrue(perseverated >= 6, "without it the list is performed again and again: " + perseverated + "/8");
    }

    @Test
    void aPlainRepeatMergesAndARankCodedRepeatIsRecalled() {
        var plain = new ListParsePerformanceHarness.Condition("rep-plain", MotorParams.engineered(), 4, 0f, 8).withRepeats(1);
        var rank = plain.withName("rep-rank").rankCoded(4);
        for (var t : ListParsePerformanceHarness.runBatch(plain, 8, 6L)) {
            assertEquals(3, t.performed().length, "the repeated item is performed once: " + Arrays.toString(t.performed()));
            assertFalse(ListParsePerformanceHarness.exact(t));
        }
        for (var t : ListParsePerformanceHarness.runBatch(rank, 8, 6L)) {
            assertArrayEquals(t.list(), t.performed(), "rank-coded input recalls the list with its repeat");
        }
    }

    @Test
    void variantsOnTheSameCellSeeScoredOnTheSameLists() {
        var a = new ListParsePerformanceHarness.Condition("a", MotorParams.printed(), 5, 0.015f, 4);
        var b = new ListParsePerformanceHarness.Condition("b", MotorParams.working(), 5, 0.015f, 4);
        assertEquals(ListParsePerformanceHarness.cellSeed(1L, a), ListParsePerformanceHarness.cellSeed(1L, b));
        var ta = ListParsePerformanceHarness.runBatch(a, 4, 9L);
        var tb = ListParsePerformanceHarness.runBatch(b, 4, 9L);
        for (int i = 0; i < 4; i++) assertArrayEquals(ta[i].list(), tb[i].list());
        var other = new ListParsePerformanceHarness.Condition("a", MotorParams.printed(), 6, 0.015f, 4);
        assertTrue(ListParsePerformanceHarness.cellSeed(1L, a) != ListParsePerformanceHarness.cellSeed(1L, other), "another length is another seed");
    }

    @Test
    void printedCircuitWithTheLegacyRateDecayReproducesFigure15Intervals() {
        // Grossberg & Pearson Figure 15, six items: intervals within .5 units of the figure, the legacy test's tolerance
        var c = new ListParsePerformanceHarness.Condition("fig15", MotorParams.printed().withRateDecay(MotorParams.ENGINEERED_RATE_DECAY), 6, 0f, 1);
        var t = ListParsePerformanceHarness.runBatch(c, 1, 1L)[0];
        assertArrayEquals(t.list(), Arrays.copyOf(t.performed(), 6));
        for (int i = 1; i < 6; i++) {
            float model = t.times()[i] - t.times()[i - 1];
            float fig = ListParsePerformanceHarness.FIG_15_SELECT[i] - ListParsePerformanceHarness.FIG_15_SELECT[i - 1];
            assertEquals(fig, model, ListParsePerformanceHarness.FIG_15_TOLERANCE, "interval " + i);
        }
        // and the printed rate decay does not: every interval is more than 6 units, the legacy finding
        var slow = new ListParsePerformanceHarness.Condition("fig15-printed", MotorParams.printed(), 6, 0f, 1);
        var u = ListParsePerformanceHarness.runBatch(slow, 1, 1L)[0];
        for (int i = 1; i < 5; i++) assertTrue(u.times()[i] - u.times()[i - 1] > 6f, "printed interval " + i);
    }

    @Test
    void performanceStepAllocatesNothing() {
        var mx = (com.sun.management.ThreadMXBean) java.lang.management.ManagementFactory.getThreadMXBean();
        assertTrue(mx.isThreadAllocatedMemorySupported() && mx.isThreadAllocatedMemoryEnabled(), "no per-thread counter");
        long tid = Thread.currentThread().threadId();
        long t0 = mx.getThreadAllocatedBytes(tid);
        sink = new float[1024];
        assertTrue(mx.getThreadAllocatedBytes(tid) - t0 >= 4096, "the counter missed a 4 KB allocation: the zero below would mean nothing");
        int m = 3;
        var d = ListParseKitTest.seeded(5, ListParseKitTest.CHUNKS, ListParseParams.published().withTopDown(true), 7L);
        var pc = new ListParsePerformanceCircuit(d, MotorParams.engineered(), m, 16);
        var proto = ListParseProtocol.serial(0, 1, 2, 3, 4).withStepsPerUnit(1000);
        int steps = 20_000;
        for (int pass = 0; pass < 2; pass++) { // warm
            pc.reset();
            for (int st = 0; st < steps; st++) {
                for (int b = 0; b < m; b++) { proto.write(st, pc.input(), 5, b, m); pc.setVolition(b, st > steps / 2 ? 1f : 0f); }
                pc.step(proto.dt());
            }
        }
        pc.reset();
        long before = mx.getThreadAllocatedBytes(tid);
        for (int st = 0; st < steps; st++) {
            for (int b = 0; b < m; b++) { proto.write(st, pc.input(), 5, b, m); pc.setVolition(b, st > steps / 2 ? 1f : 0f); }
            pc.step(proto.dt());
        }
        assertEquals(0L, mx.getThreadAllocatedBytes(tid) - before, "bytes allocated by " + steps + " steps");
        assertTrue(pc.selections(0) > 0, "the measured steps included selections");
    }

    static float[] sink;

    @Test
    void aLearnedRankRecallsARepeatWithNoCodeSuppliedFromOutside() {
        // the plain input of the test above, through the item-order-rank front end: the repeat gets its own cell by count
        var plain = new ListParsePerformanceHarness.Condition("rep-learned", MotorParams.working(), 4, 0f, 8).withRepeats(1);
        var learned = plain.learned(ListParsePerformanceHarness.LEARNED_RANKS);
        for (var t : ListParsePerformanceHarness.runBatch(learned, 8, 6L)) {
            assertArrayEquals(t.list(), t.performed(), "the learned rank recalls the list with its repeat");
        }
    }

    @Test
    void distinctItemListsAreRecalledInOrderThroughTheFrontEnd() {
        for (int length = 2; length <= 4; length++) {
            var c = new ListParsePerformanceHarness.Condition("distinct-learned", MotorParams.working(), length, 0f, 8)
                    .learned(ListParsePerformanceHarness.LEARNED_RANKS);
            for (var t : ListParsePerformanceHarness.runBatch(c, 8, 5L)) {
                assertArrayEquals(t.list(), t.performed(), "length " + length);
            }
        }
    }

    @Test
    void aBrokenFrontEndFailsTheRepeatScorer() {
        // each control removes one equation's effect; the scorer that passes the engineered front end must fail it
        var base = new ListParsePerformanceHarness.Condition("rep-ctl", MotorParams.working(), 4, 0f, 8).withRepeats(1)
                .learned(ListParsePerformanceHarness.LEARNED_RANKS);
        var rp = RankParams.engineered();
        for (var broken : new RankParams[] {rp.withDepletion(0f), rp.withMapOffSurround(0f), rp.withDriveGain(0f)}) {
            long exact = Arrays.stream(ListParsePerformanceHarness.runBatch(base.withRank(broken), 8, 6L))
                               .filter(ListParsePerformanceHarness::exact).count();
            assertEquals(0L, exact, "exact trials with " + broken);
        }
    }

    @Test
    void performanceStepWithTheFrontEndAllocatesNothing() {
        var mx = (com.sun.management.ThreadMXBean) java.lang.management.ManagementFactory.getThreadMXBean();
        assertTrue(mx.isThreadAllocatedMemorySupported() && mx.isThreadAllocatedMemoryEnabled(), "no per-thread counter");
        long tid = Thread.currentThread().threadId();
        int m = 2, pool = 5, ranks = 4;
        var d = inert(pool * ranks);
        var pc = new ListParsePerformanceCircuit(d, MotorParams.working(), m, 16, new ListParseRankCircuit(pool, ranks, m, RankParams.engineered()));
        var proto = ListParseProtocol.serial(0, 1, 0, 3).withStepsPerUnit(500);
        int steps = 20_000;
        for (int pass = 0; pass < 4; pass++) { // warm
            pc.reset();
            for (int st = 0; st < steps; st++) {
                for (int b = 0; b < m; b++) { proto.write(st, pc.input(), pool, b, m); pc.setVolition(b, st > steps / 2 ? 1f : 0f); }
                pc.step(proto.dt());
            }
        }
        pc.reset();
        long before = mx.getThreadAllocatedBytes(tid);
        for (int st = 0; st < steps; st++) {
            for (int b = 0; b < m; b++) { proto.write(st, pc.input(), pool, b, m); pc.setVolition(b, st > steps / 2 ? 1f : 0f); }
            pc.step(proto.dt());
        }
        assertEquals(0L, mx.getThreadAllocatedBytes(tid) - before, "bytes allocated by " + steps + " steps with the front end");
        assertTrue(pc.ranks().y(0) > 0f, "the front end ran");
    }

    @Test
    void withoutVolitionNothingIsPerformed() {
        var cond = new ListParsePerformanceHarness.Condition("v0", MotorParams.engineered(), 4, 0f, 4).withVolition(false);
        for (var t : ListParsePerformanceHarness.runBatch(cond, 4, 3L)) assertEquals(0, t.performed().length);
    }

    /** Small helper so the three tests above read the same way. */
    static final class ListParseCapabilityShim {
        ListParsePerformanceHarness.Trial[] runShort(MotorParams mp, int length) {
            var cond = new ListParsePerformanceHarness.Condition("short", mp, length, 0f, 8);
            return ListParsePerformanceHarness.runBatch(cond, 8, 5L);
        }
    }
}
