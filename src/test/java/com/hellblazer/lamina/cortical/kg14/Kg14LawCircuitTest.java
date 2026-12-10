// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.pathway.Precision;
import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * K60 on the KG14 field: the circuit is unstaged (no algebraic chain, no equilibrium population), so a law is
 * accepted at batch 1 and refused above it; the frozen constructor attaches none; and with eq 12 attached a
 * presented list moves the weights, which the kernel reads on the next step.
 */
class Kg14LawCircuitTest {

    static final int ITEMS = 5; // 205 chunks
    static final int[] LIST = {0, 1, 2, 3};

    @Test
    void theKg14CircuitIsUnstagedWithAndWithoutALaw() {
        var d = Kg14Fixture.field(0, ITEMS);
        assertFalse(new Kg14Circuit(d, 1).staged());
        assertFalse(new Kg14Circuit(d, 3).staged());
        assertFalse(new Kg14Circuit(d, 1, Precision.COMPENSATED).staged());
    }

    @Test
    void theFrozenConstructorAttachesNoLawAndALawRefusesBatchAboveOne() {
        var d = Kg14Fixture.field(0, ITEMS);
        assertNull(new Kg14Circuit(d, 1).law());
        assertNotNull(new Kg14Circuit(d, 1, Precision.COMPENSATED).law());
        assertThrows(IllegalArgumentException.class, () -> new Kg14Circuit(d, 2, Precision.COMPENSATED));
    }

    static void drive(Kg14Circuit c, int s, double dt) {
        float[] in = c.input();
        Arrays.fill(in, 0f);
        Kg14Protocol.write(LIST, s, dt, in, ITEMS, 0, 1);
        c.step((float) dt);
    }

    /**
     * Eq 12 attached, the list 0 1 2 3 from rest for 4 time units: the winning chunk's gate opens and its weights move.
     * The circuit's bottom-up sum is built over the law's own {@link com.hellblazer.lamina.cortical.pathway.SparseRows},
     * and {@code SumPass} reads that array (SumPassSharesWeightsTest), so the kernel reads the hi the law writes.
     */
    @Test
    void anAttachedLawMovesTheWeightsAndTheKernelReadsThem() {
        var d = Kg14Fixture.field(0, ITEMS);
        var c = new Kg14Circuit(d, 1, Precision.COMPENSATED);
        var rows = c.law().weights();
        float[] start = rows.value().clone();
        double dt = Kg14KitTest.STEP;
        int steps = (int) (4 / dt);
        for (int s = 0; s < steps; s++) {
            drive(c, s, dt);
        }
        int moved = 0;
        for (int p = 0; p < start.length; p++) {
            if (c.law().exact(p) != start[p]) moved++;
        }
        assertTrue(moved > 0, "some weight moved under eq 12");
        assertTrue(moved < start.length, "chunks with a shut gate did not move");
        assertSame(rows, c.lower().sums()[0].byTarget(), "the bottom-up sum reads the law's own weights");
        assertArrayEquals(start, new Kg14Circuit(d, 1).lower().sums()[0].byTarget().value(),
                          "learning wrote the circuit's copy, not the description: a circuit built after it starts from W(0)");
    }

    static float[] sink;

    /**
     * A step with eq 12 attached allocates nothing, at both precisions: the law's update runs inside the step, so
     * {@code Kg14KitTest.stepDoesNotAllocate} (no law) does not see it. The measured steps are the list 0 1 2 3 at
     * the dyadic step, after four unmeasured passes of the same, and eq 12 must have moved a weight inside them, so
     * the update loop ran and not only its early-out on a shut gate.
     */
    @Test
    void stepWithTheLawDoesNotAllocate() {
        var mx = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        assertTrue(mx.isThreadAllocatedMemorySupported() && mx.isThreadAllocatedMemoryEnabled(),
                   "per-thread allocation counter unavailable: a zero would mean nothing");
        long tid = Thread.currentThread().threadId();
        long t0 = mx.getThreadAllocatedBytes(tid);
        sink = new float[1024];
        assertTrue(mx.getThreadAllocatedBytes(tid) - t0 >= 4096, "the counter missed a 4 KB allocation");
        var d = Kg14Fixture.field(0, 4);
        double dt = Kg14KitTest.STEP;
        int steps = 4096; // engineering: 16 time units at 2^-8, every pulse
        for (Precision precision : Precision.values()) {
            for (int pass = 0; pass < 4; pass++) driveLaw(new Kg14Circuit(d, 1, precision), steps, dt);
            // plain FP32 absorbs eq 12's increments (the hi weights do not move), so the gate is what shows the law ran
            var c = new Kg14Circuit(d, 1, precision);
            var start = new double[c.law().weights().value().length];
            for (int p = 0; p < start.length; p++) start[p] = c.law().exact(p);
            long before = mx.getThreadAllocatedBytes(tid);
            float top = driveLaw(c, steps, dt);
            long bytes = mx.getThreadAllocatedBytes(tid) - before;
            assertEquals(0L, bytes, "bytes allocated by " + steps + " steps with eq 12 attached, " + precision);
            int moved = 0;
            for (int p = 0; p < start.length; p++) if (c.law().exact(p) != start[p]) moved++;
            assertTrue(top > 0.01f, "a chunk's gate opened (c above .01) in the measured steps, " + precision + ": " + top);
            if (precision == Precision.COMPENSATED) assertTrue(moved > 0, "eq 12 moved a weight in the measured steps");
        }
    }

    private static float driveLaw(Kg14Circuit c, int steps, double dt) {
        float top = Float.NEGATIVE_INFINITY;
        for (int s = 0; s < steps; s++) {
            Kg14Protocol.write(LIST, s, dt, c.input(), c.items(), 0, 1);
            c.step((float) dt);
            for (int j = 0; j < c.chunks(); j++) top = Math.max(top, c.c(j, 0));
        }
        return top;
    }
}
