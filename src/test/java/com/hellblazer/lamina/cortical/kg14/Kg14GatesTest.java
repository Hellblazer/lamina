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
 * <p>Fidelity: a chunk held at c &gt; 0 drives its gate to the equilibrium of GM00 eq A5 (Grossberg and Myers
 * 2000, ARTWORD, with the signal {@code [c]+} of departure 2), {@code dz/dt = eps (1 - z) - z (lambda [c]+ + mu [c]+^2) = 0}, that is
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

    /** Holds chunk j at held for the given time with the input off, and returns that chunk's gate. */
    private static float held(Kg14Gates gates, int j, float held, double time) {
        var c = new Kg14Circuit(Kg14Fixture.field(0, 5), 1, gates);
        int steps = (int) Math.round(time / DT);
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
        float z = held(g, 3, c, 40); // engineering: 40 time units, many times 1 / (eps + lambda c + mu c^2)
        assertTrue(eq < 0.5, "the equilibrium is a real depletion: " + eq);
        assertEquals(eq, z, 1e-4, "z_J at c = 0.5 against eps / (eps + lambda c + mu c^2)");
    }

    @Test
    void aChunkAtOrBelowZeroLeavesItsGateAtOne() {
        assertEquals(1f, held(Kg14Gates.ON, 3, 0f, 40), "c = 0");
        assertEquals(1f, held(Kg14Gates.ON, 3, -0.5f, 40), "c = -0.5, rectified to 0");
    }

    @Test
    void theGateFallsAtTheRateOfEqA5() {
        float c = 0.5f; // engineering: a chunk activity in eq 6's working range
        var g = Kg14Gates.ON;
        double k = g.eps() + g.lambda() * c + g.mu() * (double) c * c;
        double zeq = g.eps() / k;
        double t = 1; // engineering: one time unit, about one time constant 1 / k
        double exact = zeq + (1 - zeq) * Math.exp(-k * t);
        double euler = zeq + (1 - zeq) * Math.pow(1 - k * DT, Math.round(t / DT)); // the explicit step's own recurrence
        float z = held(g, 3, c, t);
        assertTrue(exact > 0.4 && exact < 0.5, "z(1) is mid-fall, so a rate error shows: " + exact);
        assertEquals(euler, z, 1e-5, "z(1) against the Euler recurrence at the declared step");
        assertEquals(exact, z, 1e-3, "z(1) against zeq + (1 - zeq) exp(-k t); a rate of 1/2 or 1/4 is off by .2 or more");
    }

    /** One step from c = 0.5 at chunks j and k with the input off; z_j is set, z_k is 1. Returns {c_j, c_k} after. */
    private static float[] oneStep(Kg14Gates gates, int j, int k, float zj) {
        var c = new Kg14Circuit(Kg14Fixture.field(0, 5), 1, gates);
        c.upper().state()[j] = 0.5f;
        c.upper().state()[k] = 0.5f;
        if (gates.on()) {
            c.upper().state()[c.chunks() + j] = zj;
        }
        c.step((float) DT);
        return new float[] {c.c(j, 0), c.c(k, 0)};
    }

    @Test
    void theSelfTermIsTheOneTheGateMultiplies() {
        var d = Kg14Fixture.field(0, 5);
        int j = 0, k = 1;
        assertEquals(d.chunkSize(j), d.chunkSize(k), "two chunks of one size, so the self coefficient is the same");
        float[] ungated = oneStep(Kg14Gates.OFF, j, k, 1f);
        float[] open = oneStep(Kg14Gates.ON, j, k, 1f);
        float[] shut = oneStep(Kg14Gates.ON, j, k, 0f);
        assertEquals(ungated[0], open[0], "z_J = 1: the gated self term is the printed one, bit for bit");
        assertEquals(ungated[1], open[1], "z_J = 1: the control chunk too");
        assertEquals(ungated[1], shut[1], "z_J = 0 at chunk j leaves chunk k, whose z is 1, as it was");
        // the self term R D |J| f(c) is what z_j = 0 removes: c_j falls short of the ungated by dt / 4 (1 - c) R D |J| f(c)
        double f = 0.25 / (0.25 + Kg14Params.F0 * Kg14Params.F0); // c = 0.5, f = c^2 / (c^2 + F0^2)
        double self = Kg14Params.R * Kg14Params.D * d.chunkSize(j) * f;
        double expected = DT / Kg14Params.TIME_SCALE * (1 - 0.5) * self;
        assertTrue(expected > 1e-3, "the self term is large enough to see: " + expected);
        assertEquals(expected, ungated[0] - shut[0], 1e-6, "c_j loses exactly the self term when z_j = 0");
    }

    @Test
    void theGatedFieldIsNotThePrintedField() {
        assertTrue(digest(Kg14Gates.ON, new boolean[] {true}) != Kg14BitIdentityTest.DIGEST,
                   "the printed gates leave the digest, so the digest protocol does see them");
    }

    @Test
    void theGateConstantsAreChecked() {
        assertThrows(IllegalArgumentException.class, () -> Kg14Gates.of(0f, 0.1f, 3f));
        assertThrows(IllegalArgumentException.class, () -> Kg14Gates.of(-0.01f, 0.1f, 3f));
        assertThrows(IllegalArgumentException.class, () -> Kg14Gates.of(0.01f, -0.1f, 3f));
        assertThrows(IllegalArgumentException.class, () -> Kg14Gates.of(0.01f, 0.1f, -3f));
        assertThrows(IllegalArgumentException.class, () -> Kg14Gates.of(Float.NaN, 0.1f, 3f));
        assertDoesNotThrow(() -> Kg14Gates.of(0.01f, 0f, 0f));
    }

    @Test
    void loadAndReadRoundTripTheGatedState() {
        int[][] lists = {{0, 1, 2, 3}, {4, 3, 2}, {1, 0}};
        int m = lists.length;
        var a = new Kg14Circuit(Kg14Fixture.field(0, 5), m, Kg14Gates.ON);
        for (long s = 0; s < 1024; s++) { // engineering: four time units, long enough for a gate to leave 1 by more than float noise
            for (int b = 0; b < m; b++) {
                Kg14Protocol.write(lists[b], s, DT, a.input(), a.items(), b, m);
            }
            a.step((float) DT);
        }
        float lowest = 1f;
        for (int j = 0; j < a.chunks(); j++) {
            for (int b = 0; b < m; b++) {
                lowest = Math.min(lowest, a.chunkGate(j, b));
            }
        }
        assertTrue(lowest < 0.999f, "some gate has fallen, so the round trip carries z: " + lowest);
        var r = new Kg14Circuit(Kg14Fixture.field(0, 5), m, Kg14Gates.ON);
        float[] state = new float[a.memberState()];
        assertEquals(a.lower().stateSize() + 2 * a.chunks(), state.length);
        for (int b = 0; b < m; b++) {
            a.read(b, state);
            r.load(b, state);
        }
        assertTrue(java.util.Arrays.equals(a.lower().state(), r.lower().state()), "lower slab");
        assertTrue(java.util.Arrays.equals(a.upper().state(), r.upper().state()), "upper slab [c][z]");
    }
}
