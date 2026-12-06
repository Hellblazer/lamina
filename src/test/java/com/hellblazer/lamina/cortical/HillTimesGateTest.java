// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import com.hellblazer.lamina.cortical.kernel.Signal;
import com.hellblazer.lamina.cortical.pathway.HillOfGated;
import com.hellblazer.lamina.cortical.pathway.HillTimesGate;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.TermSet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * {@link HillTimesGate} is {@code cellCoef_i f2([C_i]+) Z_i} (the transmitter outside the signal) and
 * {@link HillOfGated} is {@code cellCoef_i f2([C_i Z_i]+)} (inside): per cell and member, in {@link TermSet#eval}
 * and in {@link TermSet#fill}.
 */
class HillTimesGateTest {

    static final int CELLS = 3, BATCH = 2;

    @Test
    void outsideAndInsideDifferAndEachMatchesItsFormula() {
        float[] state = new float[2 * CELLS * BATCH]; // C then Z, each [cell][batch]
        float[] coef = {1f, 2f, 3f};
        float[] cs = {0.9f, -0.4f, 0.3f, 0.5f, 0.2f, 0.7f}, zs = {0.5f, 0.6f, 0.7f, 0.8f, 0.9f, 0.3f};
        System.arraycopy(cs, 0, state, 0, cs.length);
        System.arraycopy(zs, 0, state, CELLS * BATCH, zs.length);
        float[][] table = new float[Source.TABLE_SIZE][];
        table[Source.CUR] = state;
        Signal f2 = Signal.hill(0f, 2, 1f, true);
        TermSet outside = new TermSet(CELLS, new HillTimesGate(coef, Source.cur(0), f2, CELLS * BATCH));
        TermSet inside = new TermSet(CELLS, new HillOfGated(coef, Source.cur(0), f2, CELLS * BATCH));
        float[] outFill = new float[CELLS * BATCH], inFill = new float[CELLS * BATCH];
        outside.fill(table, outFill, CELLS, BATCH);
        inside.fill(table, inFill, CELLS, BATCH);
        for (int i = 0; i < CELLS; i++) {
            for (int b = 0; b < BATCH; b++) {
                int k = i * BATCH + b;
                double c = Math.max(cs[k], 0), z = zs[k];
                double wantOut = coef[i] * (c * c / (1 + c * c)) * z;
                double wantIn = coef[i] * ((c * z) * (c * z) / (1 + (c * z) * (c * z)));
                assertEquals(wantOut, outside.eval(table, k, i, b), 1e-6, "eval outside, cell " + i + " member " + b);
                assertEquals(wantOut, outFill[k], 1e-6, "fill outside, cell " + i + " member " + b);
                assertEquals(wantIn, inside.eval(table, k, i, b), 1e-6, "eval inside, cell " + i + " member " + b);
                assertEquals(wantIn, inFill[k], 1e-6, "fill inside, cell " + i + " member " + b);
            }
        }
        assertNotEquals(outFill[0], inFill[0], 1e-3);
    }
}
