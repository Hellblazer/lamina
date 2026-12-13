// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

/**
 * The per-chunk habituative gate of KG14's field (RDR-103 Phase 1), on or off. Off is the printed field. On, each
 * chunk J carries a gate {@code z_J} that its own activity depletes, {@code dz_J/dt = eps (1 - z_J) - z_J (lambda [c_J]+
 * + mu [c_J]+^2)} (Gorchetchnikov and Grossberg 2000, eq A5, with the signal {@code [c]+} of departure 2), and the
 * self-excitation {@code R D |J| f(c_J)} of eq 6 is multiplied by {@code z_J} (departure 1: the print has the self term
 * ungated; GM00 eq A2 and Grossberg and Kazerounian 2011 eq 17 gate it).
 *
 * <p>The constants default to the item gate's own, {@link Kg14Params#EPS}, {@link Kg14Params#LAMBDA} and
 * {@link Kg14Params#MU}; eq 6's time scale 4 does not apply to z. With {@code lambda = mu = 0} z stays at 1 and the
 * gated field's trajectory is the default's, bit for bit.
 *
 * @param on     whether the chunk layer carries the gates
 * @param eps    the recovery rate, positive
 * @param lambda the linear depletion, not negative
 * @param mu     the quadratic depletion, not negative
 */
public record Kg14Gates(boolean on, float eps, float lambda, float mu) {

    /** The printed field: no chunk gate. */
    public static final Kg14Gates OFF = new Kg14Gates(false, Kg14Params.EPS, Kg14Params.LAMBDA, Kg14Params.MU);

    /** The chunk gate with the item gate's constants, eq 7 p. 010. */
    public static final Kg14Gates ON = new Kg14Gates(true, Kg14Params.EPS, Kg14Params.LAMBDA, Kg14Params.MU);

    public Kg14Gates {
        if (!(eps > 0f) || !(lambda >= 0f) || !(mu >= 0f) || !Float.isFinite(eps + lambda + mu)) { // engineering: a gate that recovers and does not grow
            throw new IllegalArgumentException("eps " + eps + ", lambda " + lambda + ", mu " + mu);
        }
    }

    /** The chunk gate with constants other than the item gate's. */
    public static Kg14Gates of(float eps, float lambda, float mu) {
        return new Kg14Gates(true, eps, lambda, mu);
    }
}
