// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.cartword;

/**
 * Engineered departures from the printed cARTWORD equations (RDR-100: a departure is engineered, recorded and
 * never the default). {@link #PRINT} is the default of every constructor and leaves the circuit bit for bit as
 * printed (CartwordBitIdentityTest). Each departure answers one failing capability test of
 * docs/cartword/capability/README.md (lamina-1eg).
 *
 * <p>D1, the item signal. Eq 17 sends the working-memory activity X_i to the list chunks as the identity,
 * {@code X_i Z^XL_i}. D1 sends {@code buGainScale * f(X_i) Z^XL_i} with {@code f(w) = w^2 / (itemHalf2 + w^2)}, the
 * Hill form the other signals of the model use (f1, f2, g). Below the half-saturation the signal is quadratic, so
 * the item activity that noise leaves in working memory counts for much less than a presented item. Under random
 * per-step noise the chunk that leads at the end of the noise segment otherwise keeps the lead through the final
 * item (capability README, W2a and W3 diagnosis).
 */
public record Departures(boolean itemSignal, float itemHalf2, float buGainScale) {

    /** As printed: identity item signal, gain unchanged. */
    public static final Departures PRINT = new Departures(false, 1f, 1f); // engineering: print is the default

    /** D1: Hill item signal, half-saturation 0.2^2 (the item activity scale of Fig 3), gain 0.4 so f(0.2) buGain 0.4 = 0.2 buGain. */
    public static final Departures D1 = new Departures(true, 0.04f, 0.4f); // engineering: RDR-100 departure D1, 0.04 = 0.2^2 at the item activity scale, 0.4 = 0.2 / f(0.2)
}
