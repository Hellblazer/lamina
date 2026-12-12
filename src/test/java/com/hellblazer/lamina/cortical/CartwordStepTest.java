// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import com.hellblazer.lamina.cortical.cartword.CartwordCircuit;
import com.hellblazer.lamina.cortical.cartword.CartwordProtocol;
import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** RDR-093 Phase 1: role-kernel step against the hand-fused oracle, batch independence, no allocation. */
class CartwordStepTest {

    /**
     * A silent member first: its G never opens while the figures' G opens at 43 ms, so a kernel that reads
     * a scalar such as G at the wrong member (member 0 for all) cuts the figures' top-down feedback and is
     * caught here.
     */
    static final CartwordProtocol[] FIGS = {
        new CartwordProtocol(java.util.List.of(), CartwordProtocol.AMPLITUDE, CartwordProtocol.MS_PER_UNIT,
                             CartwordProtocol.DT),
        CartwordProtocol.fig3(), CartwordProtocol.fig5(), CartwordProtocol.fig6()};

    /** OR-5: the noise segment puts amplitude/5 on every item, nothing outside it. */
    @Test
    void noiseSegmentSpreadsAmplitudeOverItems() {
        CartwordProtocol p = CartwordProtocol.fig6();
        float[] in = new float[5];
        p.write(75f, in, 0, 1);
        for (float v : in) assertEquals(CartwordProtocol.AMPLITUDE / 5, v, 0f);
        p.write(49.95f, in, 0, 1);
        assertArrayEquals(new float[] {CartwordProtocol.AMPLITUDE, 0, 0, 0, 0}, in, 0f);
        p.write(50f, in, 0, 1);
        for (float v : in) assertEquals(CartwordProtocol.AMPLITUDE / 5, v, 0f);
        assertEquals(2000, CartwordRuns.steps(p, 50f));
        assertEquals(50f, p.ms(2000), 0f);
    }

    @Test
    void batchMembersAreBitIdenticalToSingleRunsAtEveryStep() {
        int M = FIGS.length;
        CartwordCircuit batched = new CartwordCircuit(M);
        CartwordCircuit[] singles = new CartwordCircuit[M];
        for (int m = 0; m < M; m++) singles[m] = new CartwordCircuit(1);
        float[] a = new float[CartwordCircuit.MEMBER_STATE], b = new float[CartwordCircuit.MEMBER_STATE];
        long n = CartwordRuns.steps(FIGS[0], 600f);
        for (long s = 0; s < n; s++) {
            for (int m = 0; m < M; m++) {
                FIGS[m].write(FIGS[m].ms(s), batched.input(), m, M);
                FIGS[m].write(FIGS[m].ms(s), singles[m].input(), 0, 1);
                singles[m].step(FIGS[m].dt());
            }
            batched.step(FIGS[0].dt());
            for (int m = 0; m < M; m++) {
                batched.read(m, a);
                singles[m].read(0, b);
                if (!java.util.Arrays.equals(a, b)) {
                    assertArrayEquals(b, a, 0f, "member " + m + " step " + s);
                }
            }
        }
    }

    /** Production steps with the rate guard on: a step far past the stable dt trips it (RateCheck, all three layers). */
    @Test
    void anUnstableStepTripsTheRateGuard() {
        CartwordCircuit c = new CartwordCircuit(1);
        CartwordProtocol p = CartwordProtocol.fig3();
        float bigDt = 1f; // 400x the production step; F's self-rate of about 12 per unit gives an increment near 12
        assertThrows(IllegalStateException.class, () -> {
            for (long s = 0; s < 2_000; s++) {
                p.write(s * bigDt * p.msPerUnit(), c.input(), 0, 1);
                c.step(bigDt);
            }
        });
    }

    /**
     * The measured steps run the Fig 3, 5 and 6 protocols (B = 3), so the gate G opens, chunks, gates and
     * masking are all live and the step is measured where it does work, not at the all-zero state. Warm-up
     * runs fresh circuits through the same inputs first, so JIT compilation is outside the measure; input is
     * copied from a table built beforehand, so the protocol's own list iteration is not counted either.
     */
    @Test
    void stepDoesNotAllocate() {
        var mx = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        CartwordProtocol[] protos = {CartwordProtocol.fig3(), CartwordProtocol.fig5(), CartwordProtocol.fig6()};
        int spm = protos[0].stepsPerMs(), ms = 250, steps = ms * spm; // 10,000 steps at dt 0.0025 and 10 ms per unit
        float[][] rows = new float[ms][5 * protos.length];
        for (int t = 0; t < ms; t++) {
            for (int b = 0; b < protos.length; b++) protos[b].write(t, rows[t], b, protos.length);
        }
        for (int pass = 0; pass < 4; pass++) drive(new CartwordCircuit(protos.length), rows, spm, steps);
        CartwordCircuit c = new CartwordCircuit(protos.length);
        long tid = Thread.currentThread().threadId();
        long before = mx.getThreadAllocatedBytes(tid);
        drive(c, rows, spm, steps);
        long bytes = mx.getThreadAllocatedBytes(tid) - before;
        assertEquals(0L, bytes, "bytes allocated by " + steps + " steps of Fig 3, 5 and 6 input");
        // not vacuous: at 250 ms the gate is open in the driven runs, with chunk 6 (index 5) above gamma_L = 0.2
        for (int b = 0; b < 3; b++) {
            assertTrue(c.upperAt(CartwordCircuit.CL + 5, b) > 0.2f, "chunk 6 live in member " + b);
            assertTrue(c.upperAt(CartwordCircuit.Y, b) > 0f, "Y_1 driven in member " + b);
        }
    }

    private static void drive(CartwordCircuit c, float[][] rows, int spm, int steps) {
        float[] in = c.input();
        for (int s = 0; s < steps; s++) {
            System.arraycopy(rows[s / spm], 0, in, 0, in.length);
            c.step(CartwordProtocol.DT);
        }
    }
}
