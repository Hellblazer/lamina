// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import com.hellblazer.lamina.cortical.cartword.CartwordCircuit;
import com.hellblazer.lamina.cortical.cartword.CartwordProtocol;
import com.hellblazer.lamina.cortical.cartword.GateParams;
import com.hellblazer.lamina.cortical.cartword.LowerParams;
import com.hellblazer.lamina.cortical.cartword.UpperParams;

/** Protocol drivers shared by the cortical tests. The protocol clock runs from step 0 of the run. */
final class CartwordRuns {

    private CartwordRuns() {}

    /**
     * Reading A, the figure-fitted reading of RDR-093 that was the default until 2026-12-12 ({@link UpperParams#readingA()}
     * with {@link CartwordProtocol#READING_A_AMPLITUDE}). The figure gates, the digitized quantities and the probe traces are
     * all at A, so every test that gates against them builds its circuit and protocol here.
     */
    static CartwordCircuit readingA(int batch) {
        return new CartwordCircuit(batch, LowerParams.published(), UpperParams.readingA(), GateParams.published());
    }

    /** {@code p} at reading A's input amplitude. */
    static CartwordProtocol readingA(CartwordProtocol p) {
        return p.withAmplitude(CartwordProtocol.READING_A_AMPLITUDE);
    }

    static long steps(CartwordProtocol p, float ms) {
        return Math.round(ms) * (long) p.stepsPerMs();
    }

    /** Advance the circuit from fromMs to toMs of the protocol; member b follows protocols[b]. */
    static void run(CartwordCircuit c, CartwordProtocol[] protocols, float fromMs, float toMs) {
        for (long s = steps(protocols[0], fromMs); s < steps(protocols[0], toMs); s++) {
            for (int b = 0; b < c.batch(); b++) {
                protocols[b].write(protocols[b].ms(s), c.input(), b, c.batch());
            }
            c.step(protocols[0].dt());
        }
    }

    static void run(CartwordOracle o, CartwordProtocol[] protocols, float fromMs, float toMs) {
        for (long s = steps(protocols[0], fromMs); s < steps(protocols[0], toMs); s++) {
            for (int b = 0; b < o.B; b++) {
                protocols[b].write(protocols[b].ms(s), o.input(), b, o.B);
            }
            o.step(protocols[0].dt());
        }
    }
}
