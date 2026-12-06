// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import com.hellblazer.lamina.cortical.cartword.CartwordCircuit;
import com.hellblazer.lamina.cortical.cartword.CartwordProtocol;
import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
        for (float v : in) assertEquals(0.01f, v, 0f);
        p.write(49.95f, in, 0, 1);
        assertArrayEquals(new float[] {0.05f, 0, 0, 0, 0}, in, 0f);
        p.write(50f, in, 0, 1);
        for (float v : in) assertEquals(0.01f, v, 0f);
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

    @Test
    void stepDoesNotAllocate() {
        var mx = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        CartwordCircuit c = new CartwordCircuit(3);
        for (int s = 0; s < 20_000; s++) c.step(CartwordProtocol.DT); // warm up past JIT tiering
        long tid = Thread.currentThread().threadId();
        long before = mx.getThreadAllocatedBytes(tid);
        for (int s = 0; s < 10_000; s++) c.step(CartwordProtocol.DT);
        long bytes = mx.getThreadAllocatedBytes(tid) - before;
        assertEquals(0L, bytes, "bytes allocated by 10,000 steps");
    }
}
