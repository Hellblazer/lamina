// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Bit identity of the LIST PARSE kit trajectory across RDR-095's kit changes (K50, K55, K56, K57; ART-q1c2.2.13).
 * Three members of the seeded five-item field with six chunks and top-down feedback, on the lists 0 1 2 3 4,
 * 4 3 2 1 0 and 1 2 3, run for the longest list's protocol; every state value of both areas at every step is folded
 * into a 64-bit FNV-1a digest of its raw float bits. The run drives the chunk field above ten times f1's half point,
 * so chunk competition and top-down feedback act at scale. The pinned digest was taken on the kit before K50 (lamina
 * 12222d5). A deliberate change to the circuit re-pins the digest and says why in its commit.
 *
 * <p>K51 at e = 1: no LIST PARSE kit circuit exists before K51, so its e = 1 claim is by composition. Every Shunt
 * the circuit builds is the four-argument (e = 1) form, checked here on the source, and KitChangesTest shows the
 * kernel at e = 1 equals the pre-K51 rate bit for bit over 100,000 samples.
 */
class ListParseBitIdentityTest {

    static final long DIGEST = 0xabc532915962e7e1L;

    /** The digest and the largest chunk activity of the run. */
    record Run(long digest, float peak) {}

    static Run run() {
        int[][] lists = {{0, 1, 2, 3, 4}, {4, 3, 2, 1, 0}, {1, 2, 3}};
        int m = lists.length;
        var d = ListParseKitTest.seeded(5, ListParseKitTest.CHUNKS, ListParseParams.published().withTopDown(true), 7L);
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
        assertTrue(r.peak() > 10 * ListParseParams.F1_HALF, "chunk field not driven past f1's half point: " + r.peak());
        assertEquals(DIGEST, r.digest(), "LIST PARSE digest 0x" + Long.toHexString(r.digest()));
    }

    @Test
    void everyPopulationIsTheShuntingFormAtEOne() throws IOException {
        String src = Files.readString(Path.of("src/main/java/com/hellblazer/lamina/cortical/listparse/ListParseKitCircuit.java"));
        int at = src.indexOf("new Shunt("), count = 0;
        while (at >= 0) {
            int i = at + "new Shunt(".length(), depth = 1, commas = 0;
            for (; depth > 0; i++) {
                char ch = src.charAt(i);
                if (ch == '(') depth++;
                else if (ch == ')') depth--;
                else if (ch == ',' && depth == 1) commas++;
            }
            assertEquals(3, commas, "a Shunt with an explicit e at offset " + at);
            count++;
            at = src.indexOf("new Shunt(", i);
        }
        assertTrue(count >= 2, "item and chunk shunts found: " + count);
    }
}
