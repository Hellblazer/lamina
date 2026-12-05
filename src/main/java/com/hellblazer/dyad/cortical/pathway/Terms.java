// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.dyad.cortical.pathway;

import com.hellblazer.dyad.cortical.kernel.Kernels;

/**
 * Evaluation of pathway records against a module's buffer table. Per-cell buffers are laid out
 * {@code [cell][batch]} from a variable's offset, so cell {@code i} of batch member {@code b} sits at
 * {@code offset + i * batch + b}; scalar buffers are {@code [batch]}. No allocation.
 */
public final class Terms {

    private Terms() {}

    /** Value of a per-cell source at cell i, member b. */
    public static float at(Source s, float[][] table, int i, int b, int batch) {
        return table[s.buffer()][s.offset() + i * batch + b];
    }

    /** Value of a scalar per-batch source for member b. */
    public static float scalar(Source s, float[][] table, int b) {
        return table[s.buffer()][s.offset() + b];
    }

    /** One driving term at target cell i, member b (see {@link Driving}). */
    public static float eval(Driving d, float[][] table, int i, int b, int batch) {
        float v = at(d.source(), table, i, b, batch);
        float z = d.gate() >= 0 ? table[Source.CUR][d.gate() + i * batch + b] : 1f;
        if (d.gateInside()) {
            v *= z;
        }
        float s = Kernels.signal(v, d.signal());
        if (!d.gateInside()) {
            s *= z;
        }
        s *= d.coef();
        if (d.cellCoef() != null) {
            s *= d.cellCoef()[i];
        }
        if (d.heaviside() != null) {
            s *= Kernels.heaviside(scalar(d.heaviside(), table, b));
        }
        return s;
    }

    /** Sum of several driving terms at cell i, member b. */
    public static float sum(Driving[] ds, float[][] table, int i, int b, int batch) {
        float p = 0f;
        for (Driving d : ds) {
            p += eval(d, table, i, b, batch);
        }
        return p;
    }

    /**
     * For each term of an off-surround, the index of the identical (same object) term among a layer's drives,
     * or -1: the layer reuses that drive's value at cell i instead of evaluating the term again.
     */
    public static int[] selfIndex(OffSurround o, Driving[] drives) {
        int[] idx = new int[o.terms().length];
        for (int t = 0; t < idx.length; t++) {
            idx[t] = -1;
            for (int k = 0; k < drives.length; k++) {
                if (drives[k] == o.terms()[t]) {
                    idx[t] = k;
                    break;
                }
            }
        }
        return idx;
    }

    /** Evaluate every drive at cell i into {@code values}; return their sum. */
    public static float evalAll(Driving[] ds, float[][] table, int i, int b, int batch, float[] values) {
        float p = 0f;
        for (int k = 0; k < ds.length; k++) {
            float v = eval(ds[k], table, i, b, batch);
            values[k] = v;
            p += v;
        }
        return p;
    }

    /** Off-surround inhibition at cell i, reusing drive values where {@code selfIndex} names one. */
    public static float surround(OffSurround o, int[] selfIndex, float[] driveValues, float[][] table, int i, int b,
                                 int batch) {
        Driving[] terms = o.terms();
        float own = 0f;
        for (int t = 0; t < terms.length; t++) {
            own += selfIndex[t] >= 0 ? driveValues[selfIndex[t]] : eval(terms[t], table, i, b, batch);
        }
        return o.coef() * (scalar(o.total(), table, b) - own);
    }

    /** Off-surround inhibition at cell i: coef * (total - own terms). */
    public static float surround(OffSurround o, float[][] table, int i, int b, int batch) {
        return o.coef() * (scalar(o.total(), table, b) - sum(o.terms(), table, i, b, batch));
    }

    /** Euler update of every listed gate at cell i, member b, into {@code next}. */
    public static void updateGates(Habituated[] gates, float[][] table, float[] next, int i, int b, int batch,
                                   float dt) {
        for (Habituated h : gates) {
            int k = h.gate() + i * batch + b;
            float z = table[Source.CUR][k];
            float s = Kernels.signal(at(h.source(), table, i, b, batch), h.signal());
            next[k] = z + dt * Kernels.habituativeRate(z, s, h.eps(), h.lambda(), h.mu());
        }
    }

    /** Phase-A total into scratch. */
    public static void reduce(Total t, float[][] table, int batch) {
        float[] scratch = table[Source.SCRATCH];
        for (int b = 0; b < batch; b++) {
            float acc = 0f;
            for (int i = 0; i < t.cells(); i++) {
                acc += sum(t.terms(), table, i, b, batch);
            }
            scratch[t.out() + b] = acc;
        }
    }

    /** Evaluate a term at every source cell into {@code tmp} [cell][batch]. */
    private static void evalCells(Driving d, int cells, float[][] table, int batch, float[] tmp) {
        for (int i = 0; i < cells; i++) {
            for (int b = 0; b < batch; b++) {
                tmp[i * batch + b] = eval(d, table, i, b, batch);
            }
        }
    }

    /** Phase-A weighted sum into scratch; {@code tmp} holds at least nSrc * batch values. */
    public static void reduce(WeightedSum w, float[][] table, int batch, float[] tmp) {
        float[] scratch = table[Source.SCRATCH];
        evalCells(w.term(), w.nSrc(), table, batch, tmp);
        for (int j = 0; j < w.nDst(); j++) {
            float c = w.outCoef() == null ? 1f : w.outCoef()[j];
            for (int b = 0; b < batch; b++) {
                float acc = 0f;
                for (int i = 0; i < w.nSrc(); i++) {
                    float wij = w.weights()[i * w.nDst() + j];
                    if (wij != 0f) {
                        acc += tmp[i * batch + b] * wij;
                    }
                }
                scratch[w.out() + j * batch + b] = c * acc;
            }
        }
    }

    /** Phase-A masking inhibition into scratch; {@code tmp} holds at least n * batch values. */
    public static void reduce(Masking m, float[][] table, int batch, float[] tmp) {
        float[] scratch = table[Source.SCRATCH];
        int n = m.n();
        evalCells(m.term(), n, table, batch, tmp);
        for (int j = 0; j < n; j++) {
            for (int b = 0; b < batch; b++) {
                float acc = 0f;
                for (int k = 0; k < n; k++) {
                    float kjk = m.kernel()[j * n + k];
                    if (kjk != 0f) {
                        acc += kjk * tmp[k * batch + b];
                    }
                }
                scratch[m.out() + j * batch + b] = acc;
            }
        }
    }
}
