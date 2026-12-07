// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/**
 * A term added to a target's excitation P or inhibition Q, one record per <em>form</em>. Each kind carries
 * only the features its form uses, so no field is optional. At construction a {@link TermSet} flattens the
 * terms of each kind into primitive arrays, one inner loop per kind; nothing is dispatched per cell.
 *
 * <p>Every kind reads {@link #source()} at the target cell's index. A gate is the offset of the habituative
 * transmitter Z in the reading module's own slab, indexed like the source. Some kinds read more than the source:
 * the gated kinds read their gate, {@link GatedHill} its enable, {@link Product} its factor. A walker of the term
 * graph must read those too, as the staged step's plan does ({@code module.StagePlan}).
 */
public sealed interface Term permits Linear, Gated, Rectified, Hill, GatedHill, HillOfGated, HillTimesGate,
                                Product {

    /** The term's input, read at the target cell's index. */
    Source source();
}
