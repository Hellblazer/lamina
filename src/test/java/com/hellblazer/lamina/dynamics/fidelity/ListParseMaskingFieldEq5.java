// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics.fidelity;

import com.hellblazer.lamina.dynamics.ListParseMaskingField;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Reference;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Sample;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Subject;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Analytic right-hand side of the LIST PARSE masking field, Grossberg &amp; Pearson 2008 Eqs (4)-(8),
 * evaluated in double, independently of the production class (it shares only the chunk item lists and
 * recomputes sizes, overlaps and denominators with plain loops over item lists).
 *
 * <pre>
 *   dC_j/dt = -.1 C_j + (1-C_j)[20/(10+J) Σ_{i∈J} [X_i]+ W_ij + .001 J f1(C_j)]
 *             - 2(1+C_j) Σ_k f1(C_k) K(1+K∧J) / Σ_k K(1+K∧J)
 *   dW_ij/dt = a1 f2(C_j)[(1-W_ij) d1 X_i - h1 W_ij Σ_{k≠i} X_k]          (i ∈ J)
 *   dM_ji/dt = a2 f2(C_j)[Y_i - M_ji]
 * </pre>
 *
 * State layout {@code [C_0..C_{n-1}, W_{j=0,i=0}.., M_{j=0,i=0}..]} (row-major by chunk); input layout
 * {@code [X_0..X_{m-1}, Y_0..Y_{m-1}]}.
 */
public final class ListParseMaskingFieldEq5 implements Reference {

    private final int[][] chunks;
    private final int nItems;
    private final ListParseMaskingField.Params p;

    public ListParseMaskingFieldEq5(int nItems, int[][] chunks, ListParseMaskingField.Params p) {
        this.nItems = nItems;
        this.chunks = chunks;
        this.p = p;
    }

    public int stateSize() { return chunks.length + 2 * chunks.length * nItems; }

    private static double sig(double v, double half, boolean rectify) {
        double u = rectify ? Math.max(v, 0.0) : v;
        double u3 = u * u * u;
        return u3 / (half * half * half + u3);
    }

    private static int overlap(int[] a, int[] b) {
        int n = 0;
        for (int i : a) for (int j : b) if (i == j) n++;
        return n;
    }

    @Override
    public void rhs(float[] state, float[] in, double[] out) {
        int nc = chunks.length;
        int wBase = nc;
        int mBase = nc + nc * nItems;
        int src = p.inputFromLayer6() ? nItems : 0;          // chunk input: X (printed) or Y
        double[] c = new double[nc];
        for (int j = 0; j < nc; j++) c[j] = state[j];
        for (int j = 0; j < nc; j++) {
            double bu = 0;
            for (int i : chunks[j]) bu += Math.max(in[src + i], 0.0) * state[wBase + j * nItems + i];
            double num = 0, den = 0;
            for (int k = 0; k < nc; k++) {
                if (k == j && !p.selfInhibition()) continue;
                double coef = chunks[k].length * (1.0 + overlap(chunks[k], chunks[j]));
                num += sig(c[k], p.f1Half(), p.rectifyF1()) * coef;
                den += coef;
            }
            double inh = den > 0 ? p.inhibitionGain() * (1.0 + c[j]) * num / den : 0.0;
            double exc = p.excitationGain() / (p.normalizer() + chunks[j].length) * bu
                         + p.selfExcitation() * chunks[j].length * sig(c[j], p.f1Half(), p.rectifyF1());
            out[j] = -p.decay() * c[j] + (1.0 - c[j]) * exc - inh;
        }
        for (int j = 0; j < nc; j++) {
            double gate = p.learning() ? sig(c[j], p.f2Half(), p.rectifyF2()) : 0.0;
            for (int i = 0; i < nItems; i++) {
                boolean member = false;
                for (int q : chunks[j]) if (q == i) member = true;
                int wq = wBase + j * nItems + i;
                if (!member || !p.learning()) {
                    out[wq] = 0.0;
                } else {
                    double others = 0;
                    if (p.surroundAllItems()) {
                        for (int k = 0; k < nItems; k++) if (k != i) others += in[src + k];
                    } else {
                        for (int k : chunks[j]) if (k != i) others += in[src + k];
                    }
                    out[wq] = p.a1() * gate * ((1.0 - state[wq]) * p.d1() * in[src + i] - p.h1() * state[wq] * others);
                }
                int mq = mBase + j * nItems + i;
                out[mq] = p.learning() ? p.a2() * gate * (in[nItems + i] - state[mq]) : 0.0;
            }
        }
    }

    /** Subject adapter: loads the state into the production arrays and calls its real step(). */
    public static Subject subject(ListParseMaskingField field) {
        int nc = field.getChunkCount();
        int ni = field.getItemCount();
        return new Subject() {
            @Override public int stateSize() { return nc + 2 * nc * ni; }

            @Override public void load(float[] s) {
                System.arraycopy(s, 0, field.c(), 0, nc);
                System.arraycopy(s, nc, field.w(), 0, nc * ni);
                System.arraycopy(s, nc + nc * ni, field.m(), 0, nc * ni);
            }

            @Override public void step(float[] input, float dt) {
                var x = java.util.Arrays.copyOfRange(input, 0, ni);
                var y = java.util.Arrays.copyOfRange(input, ni, 2 * ni);
                field.step(x, y, dt);
            }

            @Override public void read(float[] out) {
                System.arraycopy(field.c(), 0, out, 0, nc);
                System.arraycopy(field.w(), 0, out, nc, nc * ni);
                System.arraycopy(field.m(), 0, out, nc + nc * ni, nc * ni);
            }
        };
    }

    /**
     * Seeded samples: chunk activities spread over the sigmoid's regimes ({@code ≥ 0.02} for two or more
     * chunks so the sampling mandate holds; others at the {@code f1} transition 1e-8..1e-5, at 0, or
     * negative), item activities in {@code [0, 0.4]}, layer 6 in {@code [0, 1]}, weights uniform in
     * {@code [0.01, 0.91]} for connected items and zero for unconnected ones (the class never changes those).
     */
    public static List<Sample> samples(ListParseMaskingField field, long seed, int count) {
        int nc = field.getChunkCount();
        int ni = field.getItemCount();
        var slots = new int[nc];
        for (int j = 0; j < nc; j++) slots[j] = j;
        var rng = new Random(seed);
        var out = new ArrayList<Sample>();
        for (int s = 0; s < count; s++) {
            var state = new float[nc + 2 * nc * ni];
            for (int j = 0; j < nc; j++) {
                state[j] = switch (rng.nextInt(4)) {
                    case 0 -> 0.2f + 0.6f * rng.nextFloat();
                    case 1 -> 0.02f + 0.18f * rng.nextFloat();
                    case 2 -> (float) Math.pow(10.0, -8.0 + 3.0 * rng.nextDouble());
                    default -> -0.3f * rng.nextFloat();
                };
            }
            // the sampling mandate: two or more distinct, coupled active chunks
            state[0] = 0.5f + 0.3f * rng.nextFloat();
            state[1] = 0.1f + 0.2f * rng.nextFloat();
            for (int q = 0; q < nc * ni; q++) {
                float w0 = field.w()[q];
                state[nc + q] = w0 == 0f ? 0f : 0.01f + 0.9f * rng.nextFloat();
                state[nc + nc * ni + q] = rng.nextFloat();
            }
            var in = new float[2 * ni];
            for (int i = 0; i < ni; i++) {
                in[i] = 0.4f * rng.nextFloat();
                in[ni + i] = rng.nextFloat();
            }
            out.add(new Sample("random#" + s, state, in, slots));
        }
        return out;
    }
}
