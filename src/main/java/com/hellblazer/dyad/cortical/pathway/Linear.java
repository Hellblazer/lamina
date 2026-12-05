// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.dyad.cortical.pathway;

/** {@code coef * source_i}: an identity signal, ungated. */
public record Linear(float coef, Source source) implements Term {}
