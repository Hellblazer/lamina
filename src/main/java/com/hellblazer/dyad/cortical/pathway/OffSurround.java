// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.dyad.cortical.pathway;

/**
 * Inhibition from every other cell of the same population, {@code coef * Σ_{k≠i} term_k}, computed as the
 * phase-A total of {@code terms} minus the target cell's own terms.
 *
 * @param coef  printed coefficient
 * @param total scalar per-batch scratch source holding Σ_k term_k (written by a {@link Total})
 * @param terms the terms summed; the same array the {@link Total} sums
 */
public record OffSurround(float coef, Source total, Driving[] terms) {}
