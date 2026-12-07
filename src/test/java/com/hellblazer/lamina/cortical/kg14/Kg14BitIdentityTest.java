// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Bit identity of the KG14 selective-field kit trajectory across RDR-095's kit changes (K50, K55, K56, K57;
 * ART-q1c2.2.13). Seed 0's five-item field (205 chunks), three members on the lists 0 1 2 3, 4 3 2 and 1 0, run to
 * t = 30 at the RDR-094 step; every state value of both areas at every step is folded into a 64-bit FNV-1a digest
 * of its raw float bits. The pinned digest was taken on the kit before K50 (lamina 12222d5), which already had K51.
 * A deliberate change to the circuit re-pins the digest and says why in its commit.
 */
class Kg14BitIdentityTest {

    static final long DIGEST = 0xe71bfa4aa8ff6782L;

    /** The digest and the largest chunk activity of the run; the second shows the run drove the field. */
    record Run(long digest, float peak) {}

    static Run run() {
        int[][] lists = {{0, 1, 2, 3}, {4, 3, 2}, {1, 0}};
        int m = lists.length;
        var c = new Kg14Circuit(Kg14Fixture.field(0, 5), m);
        double dt = Kg14KitTest.STEP;
        long h = 0xcbf29ce484222325L;
        float peak = 0f;
        long n = Kg14Protocol.steps(dt);
        for (long s = 0; s < n; s++) {
            for (int b = 0; b < m; b++) {
                Kg14Protocol.write(lists[b], s, dt, c.input(), c.items(), b, m);
            }
            c.step((float) dt);
            for (float v : c.lower().state()) {
                h = (h ^ Float.floatToRawIntBits(v)) * 0x100000001b3L;
            }
            for (float v : c.upper().state()) {
                h = (h ^ Float.floatToRawIntBits(v)) * 0x100000001b3L;
            }
            for (int j = 0; j < c.chunks(); j++) {
                for (int b = 0; b < m; b++) {
                    peak = Math.max(peak, c.c(j, b));
                }
            }
        }
        return new Run(h, peak);
    }

    @Test
    void trajectoryIsBitIdentical() {
        Run r = run();
        assertTrue(r.peak() > 0f, "the run left every chunk at rest");
        assertEquals(DIGEST, r.digest(), "KG14 digest 0x" + Long.toHexString(r.digest()));
    }
}
