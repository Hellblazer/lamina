// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import java.util.ArrayList;
import java.util.List;

/**
 * An {@link OffSurround} compiled against the drives of the layer that reads it: {@code coef * (total - own)}
 * where own is the cell's own terms. A term that is the same object as one of the layer's drives reuses that
 * drive's value from the last {@link TermSet#eval}; the rest are a {@link TermSet} of their own.
 */
public final class Surround {

    private final float coef;
    private final int totalBuf, totalOff;
    private final int[] reuse;
    private final TermSet[] rest;

    public Surround(OffSurround o, TermSet drives, int cells) {
        coef = o.coef();
        totalBuf = o.total().buffer();
        totalOff = o.total().offset();
        List<Integer> slots = new ArrayList<>();
        List<Term> others = new ArrayList<>();
        for (Term t : o.terms()) {
            int slot = drives.slotOf(t);
            if (slot >= 0) {
                slots.add(slot);
            } else {
                others.add(t);
            }
        }
        reuse = slots.stream().mapToInt(Integer::intValue).toArray();
        rest = TermSet.ofAny(cells, others.toArray(new Term[0]));
    }

    /** Inhibition at cell i, member b; {@code driveValues} is the drive set's {@link TermSet#values()}. */
    public float eval(float[][] table, float[] driveValues, int base, int i, int b) {
        float own = 0f;
        for (int t = 0; t < reuse.length; t++) {
            own += driveValues[reuse[t]];
        }
        for (int t = 0; t < rest.length; t++) {
            own += rest[t].eval(table, base, i, b);
        }
        return coef * (table[totalBuf][totalOff + b] - own);
    }
}
