// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.cortical.pathway.Precision;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The per-chunk gate of RDR-103 Phase 1 on KG14's field ({@link Kg14Gates}).
 *
 * <p>Bit identity: with the option off, and with the gates on at lambda = mu = 0, the lower slab and the c region of
 * the upper slab fold into {@link Kg14BitIdentityTest#DIGEST}, the digest of the printed field's run (the same run:
 * seed 0, five items, lists 0 1 2 3, 4 3 2 and 1 0, to t = 30 at the RDR-094 step). With the gates on the upper slab
 * is {@code [c][z]}, so the digest folds only the first {@code chunks * batch} values of it.
 *
 * <p>Fidelity: a chunk held at c &gt; 0 drives its gate to the equilibrium of GM00 eq A5 (Gorchetchnikov and
 * Grossberg 2000), {@code dz/dt = eps (1 - z) - z (lambda [c]+ + mu [c]+^2) = 0}, that is
 * {@code z = eps / (eps + lambda c + mu c^2)}; a chunk at c &lt;= 0 has no depletion and keeps z = 1.
 */
class Kg14GatesTest {

    private static final double DT = Kg14KitTest.STEP;

    /** The digest of the run, over the lower slab then the c region of the upper slab. */
    private static long digest(Kg14Gates gates, boolean[] zStayedOne) {
        int[][] lists = {{0, 1, 2, 3}, {4, 3, 2}, {1, 0}};
        int m = lists.length;
        var c = new Kg14Circuit(Kg14Fixture.field(0, 5), m, gates);
        long h = 0xcbf29ce484222325L;
        long n = Kg14Protocol.steps(DT);
        int cRegion = c.chunks() * m;
        for (long s = 0; s < n; s++) {
            for (int b = 0; b < m; b++) {
                Kg14Protocol.write(lists[b], s, DT, c.input(), c.items(), b, m);
            }
            c.step((float) DT);
            for (float v : c.lower().state()) {
                h = (h ^ Float.floatToRawIntBits(v)) * 0x100000001b3L;
            }
            float[] upper = c.upper().state();
            for (int k = 0; k < cRegion; k++) {
                h = (h ^ Float.floatToRawIntBits(upper[k])) * 0x100000001b3L;
            }
            if (gates.on()) {
                for (int j = 0; j < c.chunks(); j++) {
                    for (int b = 0; b < m; b++) {
                        if (c.chunkGate(j, b) != 1f) {
                            zStayedOne[0] = false;
                        }
                    }
                }
            }
        }
        return h;
    }

    @Test
    void optionOffLeavesTheDigestUnchanged() {
        assertEquals(Kg14BitIdentityTest.DIGEST, digest(Kg14Gates.OFF, new boolean[] {true}),
                     "gates off: the printed field's digest");
        var off = new Kg14Circuit(Kg14Fixture.field(0, 5), 3, Kg14Gates.OFF);
        assertEquals(off.chunks(), off.upper().stateSize(), "gates off: the upper slab is [c]");
        assertEquals(off.lower().stateSize() + off.chunks(), off.memberState());
    }

    @Test
    void gatesAtZeroDepletionEqualTheDefaultBitForBit() {
        var zero = Kg14Gates.of(Kg14Params.EPS, 0f, 0f);
        var c = new Kg14Circuit(Kg14Fixture.field(0, 5), 3, zero);
        assertEquals(2 * c.chunks(), c.upper().stateSize(), "gates on: the upper slab is [c][z]");
        assertEquals(c.lower().stateSize() + 2 * c.chunks(), c.memberState());
        boolean[] one = {true};
        assertEquals(Kg14BitIdentityTest.DIGEST, digest(zero, one), "gates on, lambda = mu = 0: the printed digest");
        assertTrue(one[0], "z left 1 with no depletion");
    }

    @Test
    void aLearningLawWithTheGatesOnIsRefused() {
        var d = Kg14Fixture.field(0, 5);
        assertThrows(IllegalArgumentException.class,
                     () -> new Kg14Circuit(d, 1, Precision.COMPENSATED, Kg14Selection.PRINTED, Kg14Params.LEARNING_RATE,
                                           Kg14Gates.ON));
        assertDoesNotThrow(() -> new Kg14Circuit(d, 1, Precision.COMPENSATED, Kg14Selection.PRINTED,
                                                 Kg14Params.LEARNING_RATE, Kg14Gates.OFF));
    }

    /** Holds chunk j at held for t = 40 with the input off, and returns that chunk's gate. */
    private static float held(Kg14Gates gates, int j, float held) {
        var c = new Kg14Circuit(Kg14Fixture.field(0, 5), 1, gates);
        int steps = (int) Math.round(40 / DT); // engineering: 40 time units, many times 1 / (eps + lambda c + mu c^2)
        for (int s = 0; s < steps; s++) {
            c.upper().state()[j] = held; // batch 1: c_j is at cell j of the [c] region
            c.step((float) DT);
        }
        return c.chunkGate(j, 0);
    }

    @Test
    void aChunkHeldHighDrivesItsGateToTheEquilibriumOfEqA5() {
        float c = 0.5f; // engineering: a chunk activity in eq 6's working range
        var g = Kg14Gates.ON;
        double eq = g.eps() / (g.eps() + g.lambda() * c + g.mu() * (double) c * c);
        float z = held(g, 3, c);
        assertTrue(eq < 0.5, "the equilibrium is a real depletion: " + eq);
        assertEquals(eq, z, 1e-4, "z_J at c = 0.5 against eps / (eps + lambda c + mu c^2)");
    }

    @Test
    void aChunkAtOrBelowZeroLeavesItsGateAtOne() {
        assertEquals(1f, held(Kg14Gates.ON, 3, 0f), "c = 0");
        assertEquals(1f, held(Kg14Gates.ON, 3, -0.5f), "c = -0.5, rectified to 0");
    }
}
