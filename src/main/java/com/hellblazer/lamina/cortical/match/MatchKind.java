// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

/**
 * How {@link MatchReset} scores the item pattern against the winner's template.
 */
public enum MatchKind {

    /**
     * The fuzzy AND of the normalized item pattern with the normalized template, {@code m = sum_i min(xh_i, H V_i + 1 - H)}
     * (ART 1 eq 47 with the fuzzy AND of Fuzzy ART). The match of commit 3841212 (lamina-63u). It does not separate two orders of the same items, because
     * the item working memory is nearly flat.
     */
    OVERLAP,

    /**
     * The correlation of the item pattern with the template over the items either holds, {@code m = (1 - H) + H r}, {@code r} the
     * Pearson correlation. Engineered (RDR-100 departure, lamina-63u); see {@link MatchReset}.
     */
    SHAPE,

    /**
     * The teacher's identity comparison in place of a pattern match, {@code m = 1 - H mu}, {@code mu} the winner's mismatch input of
     * {@link IdentityTags}: 1 when the chunk is committed to a list other than the one presented. Engineered, a continuous form of the
     * supervised reset KG14 prints (lamina-63u, fifth round); see {@link MatchReset} and {@link IdentityTags}. Vigilance 1.
     */
    IDENTITY
}
