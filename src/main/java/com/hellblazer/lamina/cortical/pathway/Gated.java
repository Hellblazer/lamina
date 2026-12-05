// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/** {@code coef * source_i * Z_i}: an identity signal gated by a habituative transmitter. */
public record Gated(float coef, Source source, int gate) implements Term {}
