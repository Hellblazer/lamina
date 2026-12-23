// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.store;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.pathway.Linear;
import com.hellblazer.lamina.cortical.pathway.OffSurround;
import com.hellblazer.lamina.cortical.pathway.Source;
import com.hellblazer.lamina.cortical.pathway.Surround;
import com.hellblazer.lamina.cortical.pathway.Term;
import com.hellblazer.lamina.cortical.pathway.TermSet;

/**
 * RDR-107 Step 2: the kit's folded form of STORE 1's F1 is the printed one in float32.
 *
 * <p>Eq 2 (p. 472) prints {@code dx_i/dt = (A I_i + y_i - x_i x) I}. The kit computes the bracket as
 * {@code Kernels.shuntRate} with decay 0, ceiling 1, floor 0 and e = 0, the drive P from the term set
 * {@code A I_i + y_i}, and the inhibition Q from an off-surround with no terms of its own over the total of x. The
 * test evaluates P and Q through the kit's own {@link TermSet} and {@link Surround}, calls the kernel, and compares
 * with the printed bracket computed directly, both in float32, over 1000 random states. Declared tolerance:
 * {@code 1e-6 (|P| + |x_i x|)}. Falsifier: any state above it, which would mean the folded form is not the printed
 * one in float.
 */
class StoreFormTest {

    @Test
    void foldedFormIsThePrintedBracket() {
        int n = StoreParams.FIG4_ITEMS;
        float a = 0.3f;
        Term[] drives = {new Linear(a, Source.input(0)), new Linear(1f, Source.cur(n))};
        TermSet p = new TermSet(n, drives);
        Surround q = new Surround(new OffSurround(1f, Source.scratch(0), new Term[0]), p, n);

        float[] state = new float[n + n], input = new float[n], scratch = new float[1];
        float[][] table = new float[Source.TABLE_SIZE][];
        table[Source.CUR] = state;
        table[Source.INPUT] = input;
        table[Source.SCRATCH] = scratch;

        Random r = new Random(107L);
        double worst = 0;
        int states = 0;
        for (int trial = 0; trial < 1000; trial++) {
            float total = 0f;
            for (int k = 0; k < n; k++) {
                state[k] = r.nextFloat() * 2f;
                state[n + k] = r.nextFloat() * 2f;
                input[k] = 0f;
                total += state[k];
            }
            input[r.nextInt(n)] = 1f;
            scratch[0] = total;
            int i = r.nextInt(n);

            float pv = p.eval(table, i, i, 0);
            float qv = q.eval(table, p.values(), i, i, 0);
            float kit = Kernels.shuntRate(state[i], 0f, 1f, 0f, 0f, pv, qv);

            float printed = a * input[i] + state[n + i] - state[i] * total;
            float scale = Math.abs(a * input[i] + state[n + i]) + Math.abs(state[i] * total);
            double miss = Math.abs(kit - printed) / scale;
            worst = Math.max(worst, miss);
            states++;
            assertTrue(Math.abs(kit - printed) <= 1e-6f * scale,
                       "trial " + trial + " cell " + i + ": kit " + kit + ", printed " + printed + ", scale " + scale);
        }
        System.out.println("StoreFormTest: " + states + " states, worst |kit - printed| / (|P| + |x x_total|) = " + worst);
    }
}
