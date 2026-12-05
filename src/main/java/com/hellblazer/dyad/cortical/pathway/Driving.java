// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.dyad.cortical.pathway;

import com.hellblazer.dyad.cortical.kernel.Signal;

/**
 * A term added to the target's excitation P (or, listed as inhibition, to Q):
 * {@code coef * cellCoef[i] * signal(source_i [* Z_i]) [* Z_i] * H(scalar)}.
 *
 * @param coef       printed coefficient
 * @param cellCoef   per-target-cell coefficient (eq 17's |J|), or null for 1
 * @param source     the signal's source, read at the target cell's index
 * @param signal     the output signal function applied to the source
 * @param gate       offset of the habituative gate Z in the reading module's own slab, or -1 for none
 * @param gateInside true when the gate multiplies inside the signal (eq 17's f2(C Z)), false when outside
 * @param heaviside  a scalar per-batch source whose Heaviside multiplies the term (eq 4's G), or null
 */
public record Driving(float coef, float[] cellCoef, Source source, Signal signal, int gate, boolean gateInside,
                      Source heaviside) {

    /** An ungated term {@code coef * signal(source_i)}. */
    public static Driving of(float coef, Source source, Signal signal) {
        return new Driving(coef, null, source, signal, -1, false, null);
    }

    /** A term gated outside the signal: {@code coef * signal(source_i) * Z_i}. */
    public static Driving gated(float coef, Source source, Signal signal, int gate) {
        return new Driving(coef, null, source, signal, gate, false, null);
    }
}
