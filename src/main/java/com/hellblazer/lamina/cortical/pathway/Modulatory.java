// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/**
 * A term inside the target's excitation multiplied by H of the target itself:
 * {@code coef * H(x_i) * source_i} (eq 13's {@code eta H(Y_i) {...}}, p. 454). Its only form is a term
 * inside the shunt, so it cannot be applied as a gain on the target's state (RDR-093 survey failure 5).
 *
 * @param coef   printed coefficient
 * @param source the modulating input per target cell (eq 13: the phase-A top-down sum td_i)
 */
public record Modulatory(float coef, Source source) {}
