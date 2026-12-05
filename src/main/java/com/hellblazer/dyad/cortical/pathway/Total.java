// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.dyad.cortical.pathway;

/**
 * Phase-A reduction: {@code scratch[out + b] = Σ_i Σ_t terms[t](i, b)} over {@code cells} cells, per batch
 * member. Used for G (eq 6) and the off-surround totals.
 */
public record Total(Driving[] terms, int cells, int out) {}
