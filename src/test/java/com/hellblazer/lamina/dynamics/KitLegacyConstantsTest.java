// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics;

import com.hellblazer.lamina.cortical.listparse.ListParseParams;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The kit's LIST PARSE constants ({@link ListParseParams}) are the legacy circuit's, bit for bit. A moved test
 * passes on both implementations only if the two read the same numbers; this pins them so a drift in either
 * fails here, by name, rather than as a shifted Figure 13 curve.
 */
class KitLegacyConstantsTest {

    @Test
    void workingMemoryConstants() {
        assertEquals(ListParseWorkingMemory.DECAY, ListParseParams.ITEM_DECAY);
        assertEquals(ListParseWorkingMemory.PUBLISHED_E, ListParseParams.E);
        assertEquals(ListParseWorkingMemory.PUBLISHED_F, ListParseParams.F);
        assertEquals(ListParseWorkingMemory.PUBLISHED_B, ListParseParams.B);
        assertEquals(ListParseCircuit.TABLE3_B, ListParseParams.TABLE3_B);
    }

    @Test
    void maskingFieldConstantsAndOptions() {
        var legacy = ListParseMaskingField.Params.published();
        var kit = ListParseParams.published();
        assertEquals(legacy.decay(), kit.chunkDecay());
        assertEquals(legacy.excitationGain(), kit.excitationGain());
        assertEquals(legacy.normalizer(), kit.normalizer());
        assertEquals(legacy.selfExcitation(), kit.selfExcitation());
        assertEquals(legacy.inhibitionGain(), kit.inhibitionGain());
        assertEquals(legacy.f1Half(), kit.f1Half());
        assertEquals(legacy.wInit(), kit.initialWeight());
        assertEquals(legacy.mInit(), kit.initialWeight());
        assertEquals(legacy.rectifyF1(), kit.rectifyF1());
        assertEquals(legacy.selfInhibition(), kit.selfInhibition());
        assertEquals(legacy.inputFromLayer6(), kit.inputFromLayer6());
    }
}
