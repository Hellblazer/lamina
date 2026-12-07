// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Bit identity of the LIST PARSE kit trajectory across RDR-095's kit changes (K50, K55, K56, K57; ART-q1c2.2.13).
 * Three members of the four-item prefix field with top-down feedback, on the lists 0 1 2 3, 3 2 1 0 and 1 2,
 * run for the longest list's protocol; every state value of both areas at every step is folded into a 64-bit
 * FNV-1a digest of its raw float bits. The pinned digest was taken on the kit before K50 (lamina 12222d5), which
 * already had K51, so the K51 e = 1 check is RDR-094's (no pre-K51 LIST PARSE kit circuit exists). A deliberate
 * change to the circuit re-pins the digest and says why in its commit.
 */
class ListParseBitIdentityTest {

    static final long DIGEST = 0xcd578b9c0ef19b09L;

    /** The digest and the largest chunk activity of the run; the second shows the run drove the field. */
    record Run(long digest, float peak) {}

    static Run run() {
        int[][] lists = {{0, 1, 2, 3}, {3, 2, 1, 0}, {1, 2}};
        int m = lists.length;
        var d = ListParseDescription.prefixes(4, ListParseParams.published().withTopDown(true));
        var c = new ListParseKitCircuit(d, m);
        ListParseProtocol[] p = new ListParseProtocol[m];
        for (int b = 0; b < m; b++) {
            p[b] = ListParseProtocol.serial(lists[b]);
        }
        long h = 0xcbf29ce484222325L;
        float peak = 0f;
        long n = p[0].steps();
        for (long s = 0; s < n; s++) {
            for (int b = 0; b < m; b++) {
                p[b].write(s, c.input(), c.items(), b, m);
            }
            c.step(p[0].dt());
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
        assertEquals(DIGEST, r.digest(), "LIST PARSE digest 0x" + Long.toHexString(r.digest()));
    }
}
