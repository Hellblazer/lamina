// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/**
 * {@code coef * source_i * factor_i}: the product of two per-cell inputs, unrectified (kit record K56; Raizada &
 * Grossberg eq 4's {@code [u]+ A}, with {@code [u]+} precomputed). Both read at the target cell's index. A kind of
 * its own so {@link Gated}, whose second factor is a gate in the reader's slab, stays as it is.
 */
public record Product(float coef, Source source, Source factor) implements Term {}
