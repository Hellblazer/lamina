// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The kit's LIST PARSE constants ({@link ListParseParams}) are the printed ones (Grossberg &amp; Pearson 2008,
 * Appendix A.3-A.5, pp. 96-98). Until RDR-099 Phase 4 this class held them equal to the legacy circuit's; the
 * legacy classes are gone, so each value is written in, as the legacy working memory and the legacy masking field's
 * published parameters held it at the deletion commit (lamina develop cc4e5e9), with its page.
 */
class ListParseConstantsTest {

    @Test
    void workingMemoryConstants() {
        assertEquals(0.1f, ListParseParams.ITEM_DECAY);   // eq 2 p. 096
        assertEquals(0.05f, ListParseParams.E);           // eq 2 p. 096
        assertEquals(1.25f, ListParseParams.F);           // eq 2 p. 096
        assertEquals(0.7f, ListParseParams.B);            // eq 3 p. 096 (A.3 prose)
        assertEquals(0.2f, ListParseParams.TABLE3_B);     // Table 3 p. 056
    }

    @Test
    void maskingFieldConstantsAndOptions() {
        var kit = ListParseParams.published();
        assertEquals(0.1f, kit.chunkDecay());             // eq 5 p. 097
        assertEquals(20f, kit.excitationGain());          // eq 5 p. 097
        assertEquals(10f, kit.normalizer());              // eq 5 p. 097
        assertEquals(0.001f, kit.selfExcitation());       // eq 5 p. 097
        assertEquals(2f, kit.inhibitionGain());           // eq 5 p. 097
        assertEquals(1e-6f, kit.f1Half());                // eq 4 p. 096
        assertEquals(0.001f, kit.initialWeight());        // eq 6 p. 098: W(0) = M(0) = .001
        assertTrue(kit.rectifyF1());                      // f1 on [C]+ (the printed form is singular below 0)
        assertTrue(kit.selfInhibition());                 // the masking sum includes k = j
        assertFalse(kit.inputFromLayer6());               // the chunks read layer 4
        assertEquals(1e-5f, ListParseParams.F2_HALF);     // eq 7 p. 098
        assertEquals(1f, ListParseParams.INSTAR_RATE);    // eq 6 p. 098: a1
        assertEquals(1f, ListParseParams.INSTAR_GAIN);    // eq 6 p. 098: d1
        assertEquals(2f, ListParseParams.INSTAR_COMPETITION); // eq 6 p. 098: h1
        assertEquals(1f, ListParseParams.OUTSTAR_RATE);   // eq 8 p. 098: a2
    }
}
