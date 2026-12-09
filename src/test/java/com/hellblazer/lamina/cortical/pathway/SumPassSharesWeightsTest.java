// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import org.junit.jupiter.api.Test;

import static com.hellblazer.lamina.cortical.pathway.Source.cur;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * K60 (RDR-099): the kernel reads hi. A learning law writes {@link SparseRows#value()} in place, so the compiled
 * {@link SumPass} must read that array, not a copy taken at construction (the copy {@code Rows} made before K60).
 */
class SumPassSharesWeightsTest {

    @Test
    void aSumReadsTheWeightsAsTheyAreWhenItRuns() {
        var rows = new SparseRows(2, 3, new int[] {0, 2, 3}, new int[] {0, 2, 1}, new float[] {.5f, .25f, .75f});
        var pass = new SumPass(new WeightedSum(new Linear(1f, cur(0)), rows, 0), 1);
        float[] x = {1f, 2f, 4f};
        float[][] table = new float[Source.TABLE_SIZE][];
        table[Source.CUR] = x;
        table[Source.SCRATCH] = new float[2];
        pass.run(table, new float[pass.tmpSize()]);
        assertEquals(.5f * 1f + .25f * 4f, table[Source.SCRATCH][0], 0f);
        assertEquals(.75f * 2f, table[Source.SCRATCH][1], 0f);
        rows.value()[0] = .625f; // a law's in-place write of the hi weight
        rows.value()[2] = .5f;
        pass.run(table, new float[pass.tmpSize()]);
        assertEquals(.625f * 1f + .25f * 4f, table[Source.SCRATCH][0], 0f, "the sum reads the written weight");
        assertEquals(.5f * 2f, table[Source.SCRATCH][1], 0f, "the sum reads the written weight");
    }
}
