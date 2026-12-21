// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.fillingin;

/**
 * The constants of the boundary-gated filling-in stage: the rate of eq 4 and the diffusion rate and gating strength
 * of eq 6.
 *
 * @param phiZ the rate of the filling-in cells, phi_z of eq 4 ("positive rate parameter much smaller than one so
 *             that filling-in is fast"; no value is printed, so this one is engineered and moves only the time scale
 *             of {@link SurfaceFillIn#step}, never the equilibrium)
 * @param mu   the diffusion rate, mu of eq 6 (1000)
 * @param nu   the strength of the gating inhibition, nu of eq 6 (10000)
 */
public record FillingInParams(float phiZ, float mu, float nu) {

    public FillingInParams {
        if (!(phiZ > 0f) || !(mu > 0f) || !(nu >= 0f)) {
            throw new IllegalArgumentException("phiZ " + phiZ + ", mu " + mu + ", nu " + nu);
        }
    }

    /** mu and nu as printed (Fang and Grossberg 2009, preprint eq 6, p. 23). The rate phi_z is engineered. */
    public static FillingInParams printed() {
        return new FillingInParams(0.001f, // engineering: phi_z is printed only as "much smaller than one"
                                   1000f, // eq 6 p. 23 (preprint)
                                   10000f); // eq 6 p. 23 (preprint)
    }

    /** The same stage with the gate removed (nu = 0): the ablation of the filling-in capability tests. */
    public FillingInParams ungated() { return new FillingInParams(phiZ, mu, 0f); }
}
