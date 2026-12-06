// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import com.hellblazer.lamina.cortical.kernel.Signal;

/**
 * {@code cellCoef_i * h(source_i) * Z_i}: a Hill signal of the source, scaled per target cell and multiplied by
 * the habituative transmitter outside the signal (eq 17's self-excitation as the prose writes it,
 * {@code |J| f2([C]+) Z}). {@link HillOfGated} is the transmitter inside the signal.
 */
public record HillTimesGate(float[] cellCoef, Source source, Signal signal, int gate) implements Term {

    public HillTimesGate {
        if (signal.n() < 1) {
            throw new IllegalArgumentException("a Hill term needs exponent >= 1: " + signal.n());
        }
        cellCoef = cellCoef.clone();
    }
}
