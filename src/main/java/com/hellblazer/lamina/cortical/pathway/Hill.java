// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import com.hellblazer.lamina.cortical.kernel.Signal;

/**
 * {@code cellCoef_i * h(source_i)}: a Hill signal {@code h(w) = u^n / (h2 + u^n)}, {@code u = w - gamma}
 * (rectified or not), scaled per target cell (kit record K1; LIST PARSE eq 5's {@code .001 |J| f1(C_j)}, KG14
 * eq 6's {@code D |J| f(c_J)}).
 *
 * <p>{@code cellCoef} has one entry per target cell, or one entry for a coefficient shared by every cell: the
 * scalar constructor stores that one-entry form, and {@link TermSet} reads it at stride 0, so the term is the
 * same float multiply {@code h * coef} as before K1, bit for bit, with no branch in the cell loop. As with
 * {@link HillTimesGate}, the caller sizes a per-cell array to the population it targets.
 */
public record Hill(float[] cellCoef, Source source, Signal signal) implements Term {

    public Hill {
        if (signal.n() < 1) {
            throw new IllegalArgumentException("a Hill term needs exponent >= 1: " + signal.n());
        }
        if (cellCoef.length == 0) {
            throw new IllegalArgumentException("a Hill term needs at least one coefficient");
        }
        cellCoef = cellCoef.clone();
    }

    /** One coefficient for every cell. */
    public Hill(float coef, Source source, Signal signal) {
        this(new float[] {coef}, source, signal);
    }
}
