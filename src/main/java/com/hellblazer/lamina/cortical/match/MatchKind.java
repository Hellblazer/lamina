// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.match;

/**
 * How {@link MatchReset} scores the item pattern against the winner's template.
 */
public enum MatchKind {

    /**
     * The fuzzy AND of the normalized item pattern with the normalized template, {@code m = sum_i min(xh_i, H V_i + 1 - H)}
     * (ART 1 eq 4 with the fuzzy AND of Fuzzy ART). The 3841212 match. It does not separate two orders of the same items, because
     * the item working memory is nearly flat.
     */
    OVERLAP,

    /**
     * The correlation of the item pattern with the template over the items either holds, {@code m = (1 - H) + H r}, {@code r} the
     * Pearson correlation. Engineered (RDR-100 departure, lamina-63u); see {@link MatchReset}.
     */
    SHAPE
}
