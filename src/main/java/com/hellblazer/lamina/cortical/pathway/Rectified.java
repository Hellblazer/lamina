// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/** {@code coef * [source_i - gamma]+}: a threshold-linear signal. */
public record Rectified(float coef, Source source, float gamma) implements Term {}
