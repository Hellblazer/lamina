// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

/** K60: the LIST PARSE kit circuit has no algebraic chain and no equilibrium population, so it is unstaged and may take a law. */
class ListParseUnstagedTest {

    @Test
    void theListParseCircuitIsUnstaged() {
        var d = ListParseKitTest.seeded(5, ListParseKitTest.CHUNKS, ListParseParams.published(), 7L);
        assertFalse(new ListParseKitCircuit(d, 1).staged());
        assertFalse(new ListParseKitCircuit(d, 3).staged());
    }
}
