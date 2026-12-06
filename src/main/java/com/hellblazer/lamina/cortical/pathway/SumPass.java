// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

/**
 * A {@link WeightedSum} compiled for a batch: the source term is evaluated once per (cell, member) into the
 * caller's {@code tmp}, then each target's sum runs over the nonzero weights of its column only.
 */
public final class SumPass {

    private final TermSet set;
    private final Rows byTarget;
    private final float[] outCoef;
    private final int nSrc;
    private final int nDst;
    private final int out;
    private final int batch;

    public SumPass(WeightedSum w, int batch) {
        this.set = new TermSet(w.nSrc(), w.term());
        this.nSrc = w.nSrc();
        this.nDst = w.nDst();
        this.out = w.out();
        this.batch = batch;
        this.outCoef = w.outCoef();
        float[] transposed = new float[nDst * nSrc];
        for (int i = 0; i < nSrc; i++) {
            for (int j = 0; j < nDst; j++) {
                transposed[j * nSrc + i] = w.weights()[i * nDst + j];
            }
        }
        this.byTarget = new Rows(transposed, nDst, nSrc, batch);
    }

    /** Scratch the pass needs: one value per source cell per member. */
    public int tmpSize() { return nSrc * batch; }

    public void run(float[][] table, float[] tmp) {
        set.fill(table, tmp, nSrc, batch);
        float[] scratch = table[Source.SCRATCH];
        for (int j = 0; j < nDst; j++) {
            for (int b = 0; b < batch; b++) {
                float acc = 0f;
                for (int p = byTarget.start[j]; p < byTarget.start[j + 1]; p++) {
                    acc += tmp[byTarget.index[p] + b] * byTarget.value[p];
                }
                scratch[out + j * batch + b] = outCoef[j] * acc;
            }
        }
    }
}
