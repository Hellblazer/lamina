// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import com.hellblazer.lamina.cortical.kernel.Signal;

/**
 * {@code coef * h(source_i) * Z_i * H(enable)}: a Hill signal gated outside by a transmitter and enabled
 * by the Heaviside of a scalar per-batch source (eq 4's gated top-down term, enabled by G).
 */
public record GatedHill(float coef, Source source, Signal signal, int gate, Source enable) implements Term {

    public GatedHill {
        if (signal.n() < 1) {
            throw new IllegalArgumentException("a Hill term needs exponent >= 1: " + signal.n());
        }
    }
}
