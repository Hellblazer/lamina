// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import com.hellblazer.lamina.cortical.kernel.Signal;

/** {@code coef * h(source_i)}: a Hill signal {@code h(w) = u^n / (h2 + u^n)}, {@code u = w - gamma} (rectified or not). */
public record Hill(float coef, Source source, Signal signal) implements Term {

    public Hill {
        if (signal.n() < 1) {
            throw new IllegalArgumentException("a Hill term needs exponent >= 1: " + signal.n());
        }
    }
}
