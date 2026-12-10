// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import com.hellblazer.lamina.dynamics.ListParseSubject.Impl;
import com.hellblazer.lamina.dynamics.ListParseSubject.InertChunks;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The working-memory subjects ({@link Impl#workingMemory}) hold their one chunk at exactly 0 (RDR-099 Phase 4
 * follow-up, lamina-3xh; the check the legacy harness ran after every test). The classes that read layers 4 and 6
 * through that subject carry {@link InertChunks}, which reads C of every such subject after each test; this class
 * shows the check sees a subject, passes one that is driven hard, and fails one that is not inert.
 */
@ExtendWith(InertChunks.class)
class ListParseInertChunkTest {

    private static final float DT = 5e-5f;

    /** Items 0..n-1 each presented for one time unit, five apart, then five more of silence. */
    private static void run(ListParseSubject s, int n) {
        var in = new float[n];
        for (int step = 0; step < (5 * n + 5) * 20_000; step++) {
            Arrays.fill(in, 0f);
            int k = step / 100_000;
            if (k < n && step % 100_000 < 20_000) in[k] = 0.1f;
            s.step(in, DT);
        }
    }

    @Test
    void aDrivenWorkingMemoryKeepsItsChunkAtExactlyZeroAndTheCheckReadsIt() {
        int before = InertChunks.checked();
        for (float b : new float[] {ListParseParams.B, ListParseParams.TABLE3_B}) {
            var wm = Impl.workingMemory(4, b);
            run(wm, 4);
            float[] x = wm.x(), y = wm.y(), c = wm.c();
            assertTrue(x[0] > 1e-3f && y[0] > 1e-3f, "the memory is driven, so a zero C is not the zero of an idle circuit: X0 " + x[0] + " Y0 " + y[0]);
            assertEquals(1, c.length);
            assertEquals(0f, c[0], 0f, "b = " + b + ": the chunk is exactly 0");
            assertEquals(0.0, wm.w(0, 0), 0.0, "W stays 0");
            assertEquals(0.0, wm.m(0, 0), 0.0, "M stays 0");
        }
        assertEquals(2, InertChunks.pending(), "both subjects are registered for the extension's check");
        InertChunks.check("explicit");
        assertEquals(before + 2, InertChunks.checked(), "the check read both subjects");
        assertEquals(0, InertChunks.pending());
    }

    @Test
    void theCheckFailsASubjectWhoseChunkLeavesZero() {
        var wm = Impl.workingMemory(3, ListParseParams.B);
        wm.load(new float[3], new float[3], new float[] {1e-9f});
        var e = assertThrows(AssertionError.class, () -> InertChunks.check("control"));
        assertTrue(e.getMessage().contains("left 0"), e.getMessage());
        assertEquals(0, InertChunks.pending(), "the failed subject is dropped, so the extension's own check passes");
    }
}
