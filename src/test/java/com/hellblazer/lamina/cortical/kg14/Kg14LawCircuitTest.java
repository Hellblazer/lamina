// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.pathway.Precision;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * K60 on the KG14 field: the circuit is unstaged (no algebraic chain, no equilibrium population), so a law is
 * accepted at batch 1 and refused above it; the frozen constructor attaches none; and with eq 12 attached a
 * presented list moves the weights, which the kernel reads on the next step.
 */
class Kg14LawCircuitTest {

    static final int ITEMS = 5; // 205 chunks
    static final int[] LIST = {0, 1, 2, 3};

    @Test
    void theKg14CircuitIsUnstagedWithAndWithoutALaw() {
        var d = Kg14Fixture.field(0, ITEMS);
        assertFalse(new Kg14Circuit(d, 1).staged());
        assertFalse(new Kg14Circuit(d, 3).staged());
        assertFalse(new Kg14Circuit(d, 1, Precision.COMPENSATED).staged());
    }

    @Test
    void theFrozenConstructorAttachesNoLawAndALawRefusesBatchAboveOne() {
        var d = Kg14Fixture.field(0, ITEMS);
        assertNull(new Kg14Circuit(d, 1).law());
        assertNotNull(new Kg14Circuit(d, 1, Precision.COMPENSATED).law());
        assertThrows(IllegalArgumentException.class, () -> new Kg14Circuit(d, 2, Precision.COMPENSATED));
    }

    static void drive(Kg14Circuit c, int s, double dt) {
        float[] in = c.input();
        Arrays.fill(in, 0f);
        Kg14Protocol.write(LIST, s, dt, in, ITEMS, 0, 1);
        c.step((float) dt);
    }

    /**
     * Eq 12 attached, the list 0 1 2 3 from rest for 4 time units: the winning chunk's gate opens and its weights move.
     * The circuit's bottom-up sum is built over the law's own {@link com.hellblazer.lamina.cortical.pathway.SparseRows},
     * and {@code SumPass} reads that array (SumPassSharesWeightsTest), so the kernel reads the hi the law writes.
     */
    @Test
    void anAttachedLawMovesTheWeightsAndTheKernelReadsThem() {
        var d = Kg14Fixture.field(0, ITEMS);
        var c = new Kg14Circuit(d, 1, Precision.COMPENSATED);
        var rows = c.law().weights();
        float[] start = rows.value().clone();
        double dt = Kg14KitTest.STEP;
        int steps = (int) (4 / dt);
        for (int s = 0; s < steps; s++) {
            drive(c, s, dt);
        }
        int moved = 0;
        for (int p = 0; p < start.length; p++) {
            if (c.law().exact(p) != start[p]) moved++;
        }
        assertTrue(moved > 0, "some weight moved under eq 12");
        assertTrue(moved < start.length, "chunks with a shut gate did not move");
        assertSame(rows, c.lower().sums()[0].byTarget(), "the bottom-up sum reads the law's own weights");
        assertArrayEquals(start, new Kg14Circuit(d, 1).lower().sums()[0].byTarget().value(),
                          "learning wrote the circuit's copy, not the description: a circuit built after it starts from W(0)");
    }
}
