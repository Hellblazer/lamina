// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/** A {@link Total} compiled for a batch: {@code scratch[out + b] = Σ_i Σ_t term_t(i, b)}. */
public final class TotalPass {

    private final TermSet set;
    private final int cells;
    private final int out;
    private final int batch;

    public TotalPass(Total t, int batch) {
        this.set = new TermSet(t.cells(), t.terms());
        this.cells = t.cells();
        this.out = t.out();
        this.batch = batch;
    }

    /** Scratch the pass needs: one value per cell per member. */
    public int tmpSize() { return cells * batch; }

    public void run(float[][] table, float[] tmp) {
        set.fill(table, tmp, cells, batch);
        float[] scratch = table[Source.SCRATCH];
        for (int b = 0; b < batch; b++) {
            float acc = 0f;
            for (int i = 0; i < cells; i++) {
                acc += tmp[i * batch + b];
            }
            scratch[out + b] = acc;
        }
    }
}
