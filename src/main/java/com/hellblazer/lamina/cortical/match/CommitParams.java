// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

/**
 * The constants of {@link Commitment}, ART's uncommitted nodes on the KG14 chunk field (lamina-63u). Both are engineered (RDR-100).
 *
 * @param rate  gamma, the rate at which a chunk's commitment charges per unit of its learning signal, per time unit; 1 commits a chunk
 *              that wins a trial (about five time units at {@code f(c)} near .9) to within a percent
 * @param bias  beta, the gain a fully committed chunk's bottom-up input gets over an uncommitted one's: the input is scaled by
 *              {@code 1 + beta k_J}; the choice function's preference for committed nodes, Fuzzy ART's small choice parameter
 */
public record CommitParams(float rate, float bias) {

    public CommitParams {
        if (!(rate > 0f) || !(bias >= 0f) || !Float.isFinite(rate + bias)) {
            throw new IllegalArgumentException("rate " + rate + ", bias " + bias);
        }
    }
}
