// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import com.hellblazer.lamina.cortical.kernel.Signal;

/**
 * {@code cellCoef_i * h(source_i * Z_i)}: a Hill signal of a gated source, scaled per target cell (eq 17's
 * self-excitation {@code |J| f2([C Z]+)}, the transmitter inside the signal).
 */
public record HillOfGated(float[] cellCoef, Source source, Signal signal, int gate) implements Term {

    public HillOfGated {
        if (signal.n() < 1) {
            throw new IllegalArgumentException("a Hill term needs exponent >= 1: " + signal.n());
        }
        cellCoef = cellCoef.clone();
    }
}
