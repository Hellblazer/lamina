// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

/**
 * The constants of {@link Commitment}, ART's uncommitted nodes on the KG14 chunk field (lamina-63u). All three are engineered (RDR-100).
 *
 * @param rate  gamma, the rate at which a chunk's commitment charges per unit of its learning signal, per time unit; 1 commits a chunk
 *              that wins a trial (about five time units at {@code f(c)} near .9) to within a percent
 * @param bias  beta, the gain a fully committed chunk's bottom-up input gets over an uncommitted one's: the input is scaled by
 *              {@code 1 + beta k_J}; the choice function's preference for committed nodes, Fuzzy ART's small choice parameter
 * @param fast  A, the extra instar gain of an uncommitted chunk: eq 12's rate is {@code alpha (1 + A (1 - k_J))}, so a chunk that has
 *              not committed writes the list into its template in one trial (fast commit) and a committed one learns at {@code alpha}
 *              (slow recode; Carpenter, Grossberg and Rosen 1991 Fuzzy ART); 0 is no extra gain, the law as it was
 */
public record CommitParams(float rate, float bias, float fast) {

    /** No fast commit: A = 0. */
    public CommitParams(float rate, float bias) {
        this(rate, bias, 0f);
    }

    public CommitParams {
        if (!(rate > 0f) || !(bias >= 0f) || !(fast >= 0f) || !Float.isFinite(rate + bias + fast)) {
            throw new IllegalArgumentException("rate " + rate + ", bias " + bias + ", fast " + fast);
        }
    }
}
