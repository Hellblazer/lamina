// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import com.hellblazer.lamina.cortical.cartword.CartwordCircuit;
import com.hellblazer.lamina.cortical.cartword.CartwordProtocol;
import com.hellblazer.lamina.cortical.cartword.GateParams;
import com.hellblazer.lamina.cortical.cartword.LowerParams;
import com.hellblazer.lamina.cortical.cartword.UpperParams;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Bit identity of the cARTWORD trajectory across kit changes (RDR-094 Phase 1 Step 1: K1, K5 and K51 keep
 * the existing path bit for bit). Every state value of every member at every step of a 600 ms run of the
 * {@link CartwordStepTest#FIGS} protocols (B = 4, a silent member first) is folded into a 64-bit FNV-1a
 * digest of its raw float bits, for the default reading (the print with OR-8's prose self term, lamina-50b), for reading A and for
 * the printed readings. The reading A and printed digests were taken on the kit before K1, K5 and K51 (lamina develop b86597f), when reading A
 * was the default; reading A is selected explicitly now and its digest is the one it always had. The default's was taken when it became the default. The figure gates have tolerances; this test has
 * none, so a change that moves any bit of any state fails here even when every figure gate still passes.
 * A deliberate change to the cARTWORD circuit re-pins the digests and says why in its commit.
 */
class CartwordBitIdentityTest {

    static final long READING_A = 0x0a5a7ba4e35cd6d8L;
    static final long DEFAULT = 0x4720e6882387887dL;
    static final long PRINTED = 0xc3faeca27c7a651bL;

    static long digest(CartwordCircuit c, CartwordProtocol[] figs, float amplitude) {
        int m = figs.length;
        CartwordProtocol[] p = new CartwordProtocol[m];
        for (int b = 0; b < m; b++) {
            p[b] = amplitude > 0f ? figs[b].withAmplitude(amplitude) : figs[b];
        }
        float[] state = new float[CartwordCircuit.MEMBER_STATE];
        long h = 0xcbf29ce484222325L;
        long n = CartwordRuns.steps(p[0], 600f);
        for (long s = 0; s < n; s++) {
            for (int b = 0; b < m; b++) {
                p[b].write(p[b].ms(s), c.input(), b, m);
            }
            c.step(p[0].dt());
            for (int b = 0; b < m; b++) {
                c.read(b, state);
                for (float v : state) {
                    h = (h ^ Float.floatToRawIntBits(v)) * 0x100000001b3L;
                }
            }
        }
        return h;
    }

    @Test
    void readingATrajectoryIsBitIdentical() {
        long d = digest(CartwordRuns.readingA(CartwordStepTest.FIGS.length), CartwordStepTest.FIGS, CartwordProtocol.READING_A_AMPLITUDE);
        assertEquals(READING_A, d, "reading A digest 0x" + Long.toHexString(d));
    }

    /** The default is the print with OR-8's prose self term at the print's amplitude, and it is not reading A or the literal print. */
    @Test
    void defaultTrajectoryIsBitIdentical() {
        long d = digest(new CartwordCircuit(CartwordStepTest.FIGS.length), CartwordStepTest.FIGS, 0f);
        assertEquals(DEFAULT, d, "default digest 0x" + Long.toHexString(d));
        assertEquals(d, digest(new CartwordCircuit(CartwordStepTest.FIGS.length, LowerParams.published(), UpperParams.published(),
                                                   GateParams.published()), CartwordStepTest.FIGS, CartwordProtocol.PRINTED_AMPLITUDE),
                     "the default circuit is UpperParams.published() at the printed amplitude");
        org.junit.jupiter.api.Assertions.assertNotEquals(READING_A, d);
        org.junit.jupiter.api.Assertions.assertNotEquals(PRINTED, d);
    }

    @Test
    void printedTrajectoryIsBitIdentical() {
        long d = digest(new CartwordCircuit(CartwordStepTest.FIGS.length, LowerParams.published(),
                                            UpperParams.printed(), GateParams.published()),
                        CartwordStepTest.FIGS, CartwordProtocol.PRINTED_AMPLITUDE);
        assertEquals(PRINTED, d, "printed digest 0x" + Long.toHexString(d));
    }
}
