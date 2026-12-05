// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import com.hellblazer.lamina.cortical.cartword.CartwordCircuit;
import com.hellblazer.lamina.cortical.cartword.CartwordProtocol;

/** Protocol drivers shared by the cortical tests. The protocol clock runs from step 0 of the run. */
final class CartwordRuns {

    private CartwordRuns() {}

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
