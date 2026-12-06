// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/**
 * A {@link DenseMasking} compiled for a batch: the term is evaluated once per (cell, member) into the caller's
 * {@code tmp}, then each row runs over the nonzero kernel entries only.
 */
public final class MaskPass implements MaskingPass {

    private final TermSet set;
    private final Rows rows;
    private final int n;
    private final int out;
    private final int batch;

    public MaskPass(DenseMasking m, int batch) {
        this.set = new TermSet(m.n(), m.term());
        this.n = m.n();
        this.out = m.out();
        this.batch = batch;
        this.rows = new Rows(m.kernel(), n, n, batch);
    }

    /** Scratch the pass needs: one value per cell per member. */
    @Override
    public int tmpSize() { return n * batch; }

    @Override
    public void run(float[][] table, float[] tmp) {
        set.fill(table, tmp, n, batch);
        float[] scratch = table[Source.SCRATCH];
        for (int j = 0; j < n; j++) {
            for (int b = 0; b < batch; b++) {
                float acc = 0f;
                for (int p = rows.start[j]; p < rows.start[j + 1]; p++) {
                    acc += rows.value[p] * tmp[rows.index[p] + b];
                }
                scratch[out + j * batch + b] = acc;
            }
        }
    }
}
