// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.pathway.Precision;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Bit identity of a LIST PARSE run with both learning laws attached, across RDR-104's kit change K61 (lamina-3sc).
 * One presentation of the list 0 1 2 3 4 5 on the Fig 13 field (six items, six prefix chunks, top-down on) through
 * {@link ListParseLearningProtocol.Learner} in {@link Precision#COMPENSATED} mode, so eq 6 (the instar) and eq 8 (the
 * outstar) run inside every step. Every state value of both areas at the start of every step is folded into a 64-bit
 * FNV-1a digest of its raw float bits; after the presentation the instar's hi and lo of every tap and the outstar's
 * exact value and lo of every entry are folded in. The other digest tests construct no law (RDR-104, 104-research-5)
 * and the KG14 law tests pin the instar only (104-research-7); this one pins a run with the outstar too.
 *
 * <p>The pinned digest was taken on the kit before K61 (lamina fa78627). A deliberate change to the laws or the
 * circuit re-pins the digest and says why in its commit.
 */
class ListParseLearningBitIdentityTest {

    static final long DIGEST = 0x43153571738ece38L;

    static final long FNV_OFFSET = 0xcbf29ce484222325L;
    static final long FNV_PRIME = 0x100000001b3L;

    static long fold(long h, long bits) {
        return (h ^ bits) * FNV_PRIME;
    }

    /** The digest and the largest change of any instar weight and of any outstar entry over the presentation. */
    record Run(long digest, double movedW, double movedM) {}

    static Run run() {
        var d = ListParseDescription.prefixes(6, ListParseParams.published().withTopDown(true));
        var learner = new ListParseLearningProtocol.Learner(d, Precision.COMPENSATED,
                                                            ListParseProtocol.serial(0, 1, 2, 3, 4, 5));
        double[] w0 = learner.exactW();
        double[] m0 = learner.exactM();
        long[] h = {FNV_OFFSET};
        learner.present(new ListParseLearningProtocol.Observer() {
            @Override
            public void before(long step, ListParseKitCircuit c) {
                for (float v : c.lower().state()) {
                    h[0] = fold(h[0], Float.floatToRawIntBits(v));
                }
                for (float v : c.upper().state()) {
                    h[0] = fold(h[0], Float.floatToRawIntBits(v));
                }
            }
        });
        var circuit = learner.circuit();
        var instar = circuit.instar();
        var outstar = circuit.outstar();
        float[] hi = instar.weights().value();
        for (int p = 0; p < hi.length; p++) {
            h[0] = fold(h[0], Float.floatToRawIntBits(hi[p]));
            h[0] = fold(h[0], Float.floatToRawIntBits(instar.lo(p)));
        }
        for (int p = 0; p < learner.mEntries(); p++) {
            h[0] = fold(h[0], Double.doubleToRawLongBits(outstar.exact(p)));
            h[0] = fold(h[0], Float.floatToRawIntBits(outstar.lo(p)));
        }
        double movedW = 0, movedM = 0;
        double[] w1 = learner.exactW();
        double[] m1 = learner.exactM();
        for (int p = 0; p < w1.length; p++) {
            movedW = Math.max(movedW, Math.abs(w1[p] - w0[p]));
        }
        for (int p = 0; p < m1.length; p++) {
            movedM = Math.max(movedM, Math.abs(m1[p] - m0[p]));
        }
        return new Run(h[0], movedW, movedM);
    }

    @Test
    void runWithBothLawsIsBitIdentical() {
        Run r = run();
        assertTrue(r.movedW() > 0, "the instar moved no weight");
        assertTrue(r.movedM() > 0, "the outstar moved no entry");
        assertEquals(DIGEST, r.digest(), "LIST PARSE learning digest 0x" + Long.toHexString(r.digest()));
    }
}
