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
 *
 * <p>D3, the thresholded item signal (second pass). D1's signal with a threshold:
 * {@code buGainScale * f(X_i) Z^XL_i} with {@code f(w) = [w - itemThreshold]+^2 / (itemHalf2 + [w - itemThreshold]+^2)}.
 * Every other inter-area signal of the model is thresholded (gamma_I, gamma_Y, gamma_F, gamma_L); eq 17's item term alone
 * is not. Item activity below the threshold then adds nothing to the chunks, so the activity random noise leaves on the
 * items cannot start the competition between the chunks that share item 1, which commits on any lead however small.
 */
public record Departures(boolean itemSignal, float itemHalf2, float buGainScale, float itemThreshold) {

    /** The D1 form: Hill item signal without a threshold. */
    public Departures(boolean itemSignal, float itemHalf2, float buGainScale) {
        this(itemSignal, itemHalf2, buGainScale, 0f); // engineering: threshold 0 is D1's signal
    }

    /** As printed: identity item signal, gain unchanged. */
    public static final Departures PRINT = new Departures(false, 1f, 1f, 0f); // engineering: print is the default

    /** D1: Hill item signal, half-saturation 0.2^2 (the item activity scale of Fig 3), gain 0.4 so f(0.2) buGain 0.4 = 0.2 buGain. */
    public static final Departures D1 = new Departures(true, 0.04f, 0.4f); // engineering: RDR-100 departure D1, 0.04 = 0.2^2 at the item activity scale, 0.4 = 0.2 / f(0.2)

    /**
     * D3 at threshold {@code theta}: D1's Hill signal on {@code [X - theta]+}, half-saturation 0.2^2 as in D1, gain set
     * so that an item at 0.2 (the item activity scale of Fig 3) sends the printed drive 0.2.
     */
    public static Departures thresholdedItems(float theta) {
        return thresholdedItems(theta, 0.04f); // engineering: 0.04 = 0.2^2, D1's half-saturation
    }

    /** D3 with half-saturation squared {@code half2}; the gain is set the same way, for an item at 0.2. */
    public static Departures thresholdedItems(float theta, float half2) {
        float u = 0.2f - theta; // engineering: 0.2 is the item activity scale of Fig 3, as in D1
        float f = u * u / (half2 + u * u);
        return new Departures(true, half2, 0.2f / f, theta); // engineering: RDR-100 departure D3
    }
}
