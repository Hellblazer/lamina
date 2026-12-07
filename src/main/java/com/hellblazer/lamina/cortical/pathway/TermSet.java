// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.kernel.Signal;

import java.util.ArrayList;
import java.util.List;

/**
 * A list of {@link Term}s flattened by kind into primitive arrays (structure of arrays): coefficients,
 * buffer indices, offsets, gates and signal parameters, one array per feature of each kind. {@link #eval}
 * runs one inner loop per kind over those arrays; a kind with no terms costs a length check. There is no
 * switch on kind, no interface call and no test of an optional feature in it. {@link #fill} is the same
 * evaluation turned over (terms outside, cells inside) for the phase-A reductions.
 *
 * <p>Per-cell buffers are laid out {@code [cell][batch]} from a variable's offset, so cell {@code i} of
 * member {@code b} sits at {@code offset + base}, {@code base = i * batch + b}; scalar sources are
 * {@code [batch]} and are read at {@code offset + b}. A term's buffer is looked up in the module's buffer
 * table at use. No allocation after construction.
 *
 * <p>Terms are evaluated kind by kind (linear, gated, rectified, Hill, gated Hill, Hill of gated, Hill times gate), so a
 * sum may add its terms in a different order than they were listed: the same value to float rounding.
 */
public final class TermSet {

    private static final int LIN = 0, GAT = 1, REC = 2, HIL = 3, GH = 4, HG = 5, HT = 6, PR = 7, KINDS = 8; // engineering: kind ids, in slot order

    private final Term[] original;
    private final int cells;
    private final int[] slotOf;
    private final float[] values;
    private final int gatAt, recAt, hilAt, ghAt, hgAt, htAt, prAt;

    private final float[] linCoef;
    private final int[] linBuf, linOff;

    private final float[] gatCoef;
    private final int[] gatBuf, gatOff, gatGate;

    private final float[] recCoef, recGamma;
    private final int[] recBuf, recOff;

    private final float[][] hilCell;
    private final float[] hilGamma, hilLo, hilH2;
    private final int[] hilBuf, hilOff, hilN, hilStride;

    private final float[] ghCoef, ghGamma, ghLo, ghH2;
    private final int[] ghBuf, ghOff, ghN, ghGate, ghEnBuf, ghEnOff;

    private final float[][] hgCell;
    private final float[] hgGamma, hgLo, hgH2;
    private final int[] hgBuf, hgOff, hgN, hgGate;

    private final float[][] htCell;
    private final float[] htGamma, htLo, htH2;
    private final int[] htBuf, htOff, htN, htGate;

    private final float[] prCoef;
    private final int[] prBuf, prOff, prFBuf, prFOff;

    /**
     * @param cells the number of cells the set is evaluated at; a per-cell {@link Hill} coefficient array must
     *              have that many entries, or one (shared by every cell)
     */
    public TermSet(int cells, Term... terms) {
        original = terms.clone();
        this.cells = cells;
        List<Linear> lin = new ArrayList<>();
        List<Gated> gat = new ArrayList<>();
        List<Rectified> rec = new ArrayList<>();
        List<Hill> hil = new ArrayList<>();
        List<GatedHill> gh = new ArrayList<>();
        List<HillOfGated> hg = new ArrayList<>();
        List<HillTimesGate> ht = new ArrayList<>();
        List<Product> pr = new ArrayList<>();
        int[] within = new int[terms.length];
        int[] kind = new int[terms.length];
        for (int k = 0; k < terms.length; k++) {
            switch (terms[k]) {
                case Linear t -> { kind[k] = LIN; within[k] = lin.size(); lin.add(t); }
                case Gated t -> { kind[k] = GAT; within[k] = gat.size(); gat.add(t); }
                case Rectified t -> { kind[k] = REC; within[k] = rec.size(); rec.add(t); }
                case Hill t -> { kind[k] = HIL; within[k] = hil.size(); hil.add(t); }
                case GatedHill t -> { kind[k] = GH; within[k] = gh.size(); gh.add(t); }
                case HillOfGated t -> { kind[k] = HG; within[k] = hg.size(); hg.add(t); }
                case HillTimesGate t -> { kind[k] = HT; within[k] = ht.size(); ht.add(t); }
                case Product t -> { kind[k] = PR; within[k] = pr.size(); pr.add(t); }
            }
        }
        int[] start = new int[KINDS];
        start[GAT] = lin.size();
        start[REC] = start[GAT] + gat.size();
        start[HIL] = start[REC] + rec.size();
        start[GH] = start[HIL] + hil.size();
        start[HG] = start[GH] + gh.size();
        start[HT] = start[HG] + hg.size();
        start[PR] = start[HT] + ht.size();
        slotOf = new int[terms.length];
        for (int k = 0; k < terms.length; k++) {
            slotOf[k] = start[kind[k]] + within[k];
        }
        values = new float[Math.max(1, terms.length)];
        gatAt = start[GAT];
        recAt = start[REC];
        hilAt = start[HIL];
        ghAt = start[GH];
        hgAt = start[HG];
        htAt = start[HT];
        prAt = start[PR];

        int n = lin.size();
        linCoef = new float[n]; linBuf = new int[n]; linOff = new int[n];
        for (int t = 0; t < n; t++) {
            Linear d = lin.get(t);
            linCoef[t] = d.coef(); linBuf[t] = d.source().buffer(); linOff[t] = d.source().offset();
        }
        n = gat.size();
        gatCoef = new float[n]; gatBuf = new int[n]; gatOff = new int[n]; gatGate = new int[n];
        for (int t = 0; t < n; t++) {
            Gated d = gat.get(t);
            gatCoef[t] = d.coef(); gatBuf[t] = d.source().buffer(); gatOff[t] = d.source().offset();
            gatGate[t] = d.gate();
        }
        n = rec.size();
        recCoef = new float[n]; recGamma = new float[n]; recBuf = new int[n]; recOff = new int[n];
        for (int t = 0; t < n; t++) {
            Rectified d = rec.get(t);
            recCoef[t] = d.coef(); recGamma[t] = d.gamma(); recBuf[t] = d.source().buffer();
            recOff[t] = d.source().offset();
        }
        n = hil.size();
        hilCell = new float[n][]; hilGamma = new float[n]; hilLo = new float[n]; hilH2 = new float[n];
        hilBuf = new int[n]; hilOff = new int[n]; hilN = new int[n]; hilStride = new int[n];
        for (int t = 0; t < n; t++) {
            Hill d = hil.get(t);
            Signal s = d.signal();
            hilCell[t] = d.cellCoef(); hilGamma[t] = s.gamma(); hilLo[t] = s.lowerBound(); hilH2[t] = s.h2();
            hilN[t] = s.n(); hilBuf[t] = d.source().buffer(); hilOff[t] = d.source().offset();
            if (hilCell[t].length != 1 && hilCell[t].length != cells) {
                throw new IllegalArgumentException("Hill term " + t + ": " + hilCell[t].length
                                                   + " coefficients for " + cells + " cells");
            }
            hilStride[t] = hilCell[t].length == 1 ? 0 : 1; // one shared coefficient reads entry 0 for every cell
        }
        n = gh.size();
        ghCoef = new float[n]; ghGamma = new float[n]; ghLo = new float[n]; ghH2 = new float[n];
        ghBuf = new int[n]; ghOff = new int[n]; ghN = new int[n]; ghGate = new int[n];
        ghEnBuf = new int[n]; ghEnOff = new int[n];
        for (int t = 0; t < n; t++) {
            GatedHill d = gh.get(t);
            Signal s = d.signal();
            ghCoef[t] = d.coef(); ghGamma[t] = s.gamma(); ghLo[t] = s.lowerBound(); ghH2[t] = s.h2();
            ghN[t] = s.n(); ghBuf[t] = d.source().buffer(); ghOff[t] = d.source().offset(); ghGate[t] = d.gate();
            ghEnBuf[t] = d.enable().buffer(); ghEnOff[t] = d.enable().offset();
        }
        n = hg.size();
        hgCell = new float[n][]; hgGamma = new float[n]; hgLo = new float[n]; hgH2 = new float[n];
        hgBuf = new int[n]; hgOff = new int[n]; hgN = new int[n]; hgGate = new int[n];
        for (int t = 0; t < n; t++) {
            HillOfGated d = hg.get(t);
            Signal s = d.signal();
            hgCell[t] = d.cellCoef(); hgGamma[t] = s.gamma(); hgLo[t] = s.lowerBound(); hgH2[t] = s.h2();
            hgN[t] = s.n(); hgBuf[t] = d.source().buffer(); hgOff[t] = d.source().offset(); hgGate[t] = d.gate();
        }
        n = ht.size();
        htCell = new float[n][]; htGamma = new float[n]; htLo = new float[n]; htH2 = new float[n];
        htBuf = new int[n]; htOff = new int[n]; htN = new int[n]; htGate = new int[n];
        for (int t = 0; t < n; t++) {
            HillTimesGate d = ht.get(t);
            Signal s = d.signal();
            htCell[t] = d.cellCoef(); htGamma[t] = s.gamma(); htLo[t] = s.lowerBound(); htH2[t] = s.h2();
            htN[t] = s.n(); htBuf[t] = d.source().buffer(); htOff[t] = d.source().offset(); htGate[t] = d.gate();
        }
        n = pr.size();
        prCoef = new float[n]; prBuf = new int[n]; prOff = new int[n]; prFBuf = new int[n]; prFOff = new int[n];
        for (int t = 0; t < n; t++) {
            Product d = pr.get(t);
            prCoef[t] = d.coef(); prBuf[t] = d.source().buffer(); prOff[t] = d.source().offset();
            prFBuf[t] = d.factor().buffer(); prFOff[t] = d.factor().offset();
        }
    }

    /**
     * The set as an array of length 0 (no terms) or 1: a consumer loops over it, so a population with none of
     * a kind of input costs a zero-trip loop, not a call.
     */
    public static TermSet[] ofAny(int cells, Term... terms) {
        return terms.length == 0 ? new TermSet[0] : new TermSet[] {new TermSet(cells, terms)};
    }

    /**
     * The slot in {@link #values} that holds {@code term}'s value after an {@link #eval}, found by identity
     * (the same object, not an equal one), or -1 when this set does not hold it.
     */
    public int slotOf(Term term) {
        for (int k = 0; k < original.length; k++) {
            if (original[k] == term) {
                return slotOf[k];
            }
        }
        return -1;
    }

    /** Each term's value at the last evaluated cell, by slot (zero-copy; do not modify). */
    public float[] values() { return values; }

    /**
     * Sum of every term against {@code table} at target cell i, member b ({@code base = i * batch + b}); each
     * term's value is left in {@link #values}. One small method per kind, so the whole evaluation inlines
     * into the layer's cell loop; the running sum passes through each, so a kind with no terms adds nothing
     * (not even 0f, which the compiler cannot drop).
     */
    public float eval(float[][] table, int base, int i, int b) {
        float[] cur = table[Source.CUR];
        float p = linear(table, base, 0f);
        p = gated(table, cur, base, p);
        p = rectified(table, base, p);
        p = hill(table, base, i, p);
        p = gatedHill(table, cur, base, b, p);
        p = hillOfGated(table, cur, base, i, p);
        p = hillTimesGate(table, cur, base, i, p);
        return product(table, base, p);
    }

    private float linear(float[][] table, int base, float p) {
        for (int t = 0; t < linCoef.length; t++) {
            float v = table[linBuf[t]][linOff[t] + base] * linCoef[t];
            values[t] = v;
            p += v;
        }
        return p;
    }

    private float gated(float[][] table, float[] cur, int base, float p) {
        for (int t = 0; t < gatCoef.length; t++) {
            float v = table[gatBuf[t]][gatOff[t] + base] * cur[gatGate[t] + base] * gatCoef[t];
            values[gatAt + t] = v;
            p += v;
        }
        return p;
    }

    private float rectified(float[][] table, int base, float p) {
        for (int t = 0; t < recCoef.length; t++) {
            float v = Kernels.rectified(table[recBuf[t]][recOff[t] + base], recGamma[t], 0f) * recCoef[t];
            values[recAt + t] = v;
            p += v;
        }
        return p;
    }

    private float hill(float[][] table, int base, int i, float p) {
        for (int t = 0; t < hilGamma.length; t++) {
            float u = Kernels.rectified(table[hilBuf[t]][hilOff[t] + base], hilGamma[t], hilLo[t]);
            float v = Kernels.hill(u, hilN[t], hilH2[t]) * hilCell[t][i * hilStride[t]];
            values[hilAt + t] = v;
            p += v;
        }
        return p;
    }

    private float gatedHill(float[][] table, float[] cur, int base, int b, float p) {
        for (int t = 0; t < ghCoef.length; t++) {
            float u = Kernels.rectified(table[ghBuf[t]][ghOff[t] + base], ghGamma[t], ghLo[t]);
            float v = Kernels.hill(u, ghN[t], ghH2[t]) * cur[ghGate[t] + base] * ghCoef[t]
                      * Kernels.heaviside(table[ghEnBuf[t]][ghEnOff[t] + b]);
            values[ghAt + t] = v;
            p += v;
        }
        return p;
    }

    private float hillOfGated(float[][] table, float[] cur, int base, int i, float p) {
        for (int t = 0; t < hgGamma.length; t++) {
            float u = Kernels.rectified(table[hgBuf[t]][hgOff[t] + base] * cur[hgGate[t] + base], hgGamma[t], hgLo[t]);
            float v = Kernels.hill(u, hgN[t], hgH2[t]) * hgCell[t][i];
            values[hgAt + t] = v;
            p += v;
        }
        return p;
    }

    private float hillTimesGate(float[][] table, float[] cur, int base, int i, float p) {
        for (int t = 0; t < htGamma.length; t++) {
            float u = Kernels.rectified(table[htBuf[t]][htOff[t] + base], htGamma[t], htLo[t]);
            float v = Kernels.hill(u, htN[t], htH2[t]) * cur[htGate[t] + base] * htCell[t][i];
            values[htAt + t] = v;
            p += v;
        }
        return p;
    }

    private float product(float[][] table, int base, float p) {
        for (int t = 0; t < prCoef.length; t++) {
            float v = table[prBuf[t]][prOff[t] + base] * table[prFBuf[t]][prFOff[t] + base] * prCoef[t];
            values[prAt + t] = v;
            p += v;
        }
        return p;
    }

    /**
     * Every term's sum at every cell of every member into {@code out[i * batch + b]}, term by term: for the
     * phase-A reductions, which run once per step over whole populations and so loop over terms outside and
     * cells inside (long trip counts, per-term parameters read once). {@code out} is overwritten. The cell count
     * is the one the set was built with, so a per-cell coefficient array always matches it.
     */
    public void fill(float[][] table, float[] out, int batch) {
        int n = cells * batch;
        java.util.Arrays.fill(out, 0, n, 0f);
        float[] cur = table[Source.CUR];
        for (int t = 0; t < linCoef.length; t++) {
            float[] src = table[linBuf[t]];
            int o = linOff[t];
            float c = linCoef[t];
            for (int k = 0; k < n; k++) {
                out[k] += src[o + k] * c;
            }
        }
        for (int t = 0; t < gatCoef.length; t++) {
            float[] src = table[gatBuf[t]];
            int o = gatOff[t], g = gatGate[t];
            float c = gatCoef[t];
            for (int k = 0; k < n; k++) {
                out[k] += src[o + k] * cur[g + k] * c;
            }
        }
        for (int t = 0; t < recCoef.length; t++) {
            float[] src = table[recBuf[t]];
            int o = recOff[t];
            float c = recCoef[t], gamma = recGamma[t];
            for (int k = 0; k < n; k++) {
                out[k] += Kernels.rectified(src[o + k], gamma, 0f) * c;
            }
        }
        for (int t = 0; t < hilGamma.length; t++) {
            float[] src = table[hilBuf[t]];
            float[] cell = hilCell[t];
            int o = hilOff[t], e = hilN[t];
            float gamma = hilGamma[t], lo = hilLo[t], h2 = hilH2[t];
            if (hilStride[t] == 0) { // one shared coefficient: one flat loop over cells x batch, as before K1
                float c = cell[0];
                for (int k = 0; k < n; k++) {
                    out[k] += Kernels.hill(Kernels.rectified(src[o + k], gamma, lo), e, h2) * c;
                }
            } else if (batch == 1) { // per-cell at batch 1: member k is cell k, one flat loop
                for (int k = 0; k < n; k++) {
                    out[k] += Kernels.hill(Kernels.rectified(src[o + k], gamma, lo), e, h2) * cell[k];
                }
            } else {
                for (int i = 0; i < cells; i++) {
                    float c = cell[i];
                    for (int b = 0; b < batch; b++) {
                        int k = i * batch + b;
                        out[k] += Kernels.hill(Kernels.rectified(src[o + k], gamma, lo), e, h2) * c;
                    }
                }
            }
        }
        for (int t = 0; t < ghCoef.length; t++) {
            float[] src = table[ghBuf[t]], enable = table[ghEnBuf[t]];
            int o = ghOff[t], g = ghGate[t], eo = ghEnOff[t], e = ghN[t];
            float c = ghCoef[t], gamma = ghGamma[t], lo = ghLo[t], h2 = ghH2[t];
            for (int i = 0; i < cells; i++) {
                for (int b = 0; b < batch; b++) {
                    int k = i * batch + b;
                    out[k] += Kernels.hill(Kernels.rectified(src[o + k], gamma, lo), e, h2) * cur[g + k] * c
                              * Kernels.heaviside(enable[eo + b]);
                }
            }
        }
        for (int t = 0; t < hgGamma.length; t++) {
            float[] src = table[hgBuf[t]];
            float[] cell = hgCell[t];
            int o = hgOff[t], g = hgGate[t], e = hgN[t];
            float gamma = hgGamma[t], lo = hgLo[t], h2 = hgH2[t];
            for (int i = 0; i < cells; i++) {
                for (int b = 0; b < batch; b++) {
                    int k = i * batch + b;
                    out[k] += Kernels.hill(Kernels.rectified(src[o + k] * cur[g + k], gamma, lo), e, h2) * cell[i];
                }
            }
        }
        for (int t = 0; t < htGamma.length; t++) {
            float[] src = table[htBuf[t]];
            float[] cell = htCell[t];
            int o = htOff[t], g = htGate[t], e = htN[t];
            float gamma = htGamma[t], lo = htLo[t], h2 = htH2[t];
            for (int i = 0; i < cells; i++) {
                for (int b = 0; b < batch; b++) {
                    int k = i * batch + b;
                    out[k] += Kernels.hill(Kernels.rectified(src[o + k], gamma, lo), e, h2) * cur[g + k] * cell[i];
                }
            }
        }
        for (int t = 0; t < prCoef.length; t++) {
            float[] src = table[prBuf[t]], fac = table[prFBuf[t]];
            int o = prOff[t], fo = prFOff[t];
            float c = prCoef[t];
            for (int k = 0; k < n; k++) {
                out[k] += src[o + k] * fac[fo + k] * c;
            }
        }
    }
}
