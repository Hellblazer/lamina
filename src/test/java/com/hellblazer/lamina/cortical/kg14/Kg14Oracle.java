// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import java.util.Arrays;

/**
 * Hand-fused FP32 step of the KG14 selective field (eqs 2, 3, 6, 7, pp. 9-11) over the circuit's slab layout:
 * lower {@code [x][y][Z]}, upper {@code [c]}, each {@code [variable][cell][batch]}, simultaneous explicit
 * Euler, every equation written inline. The reference point for the role-kernel step (RDR-094 Step 4):
 * equivalence in {@code Kg14OracleTest}, speed in {@code Kg14StepBenchmark}. It takes the description's data
 * (sets, W) and gains; the equation constants are its own literals.
 *
 * <pre>
 *   dx_i = (.01 I_i + y_i - x_i X - .7 x_i) I                     X = Σ x, I = Σ input
 *   dy_i = 5 (x_i - y_i)(1 - I)
 *   dZ_i = .01 (1 - Z_i) - Z_i (.1 x_i + 3 x_i^2)
 *   4 dc_J = -.5 c + (1 - c)(3 bu_J + 30 |J| f(c)) - E (c + F)(L ff_J + H m_J)
 *   bu_J = Σ_{i∈J} x_i Z_i W_iJ,  ff_J = Σ_{k∉J} x_k Z_k = S - Σ_{i∈J} x_i Z_i
 *   m_J  = (T + Σ_{i∈J} u_i) / D_J,  T = Σ_K g_K |K|,  u_i = Σ_{K∋i} g_K |K|,  D_J the same with g = 1
 *   f(c) = [c]+^2 / (.5625 + [c]+^2),  g(c) = [c]+^2 / (1 + [c]+^2)
 * </pre>
 *
 * The masking is the kit's factored identity and the bottom-up sum runs over each chunk's own items (W is zero
 * elsewhere), as the kit's passes do. The feedforward sum has two forms: by default the total less the chunk's
 * own items, O(|J|) per chunk, an algebraic shortcut the kit does not take; with {@code complementSum} it walks
 * the items outside the chunk, O(n - |J|), the work of the kit's complement weighted sum. The benchmark times
 * both, so the kit/oracle ratio separates fusion from that shortcut. Summation order differs from the kit's,
 * so trajectories agree to rounding, not bit for bit.
 */
final class Kg14Oracle {

    final int n, nc, B;
    float[] lo, up, loN, upN;
    final float[] input;
    private final int[][] sets;
    private final boolean complementSum;
    private final int[] outStart, outItem; // items outside each chunk, flat: chunk j's at outStart[j]..outStart[j+1]
    private final float[] wSet;   // [chunk][q]: W of the chunk's q-th set item, flat at chunk * MAX_LIST
    private final float[] sizeF;  // |J|
    private final float[] invD;   // 1 / D_J
    private final float[] itot, xtot, stot, ttot, s, u; // per member / per item scratch
    private final float E, F, L, H;
    private float[] recBu, recFf, recM; // the last step's per-chunk sums, kept only after record()

    Kg14Oracle(Kg14Description d, int batch) {
        this(d, batch, false);
    }

    Kg14Oracle(Kg14Description d, int batch, boolean complementSum) {
        this(d, batch, complementSum, null);
    }

    /**
     * With {@code normBySize} non-null, the masking normalizer D_J of every chunk of s items is
     * {@code normBySize[s]} instead of the field's own (lamina-8jf's CF-N lesion, a diagnostic and never a
     * design). Null leaves every value as the other constructors compute it.
     */
    Kg14Oracle(Kg14Description d, int batch, boolean complementSum, double[] normBySize) {
        this.complementSum = complementSum;
        n = d.items();
        nc = d.chunkCount();
        B = batch;
        sets = d.sets();
        float[] w = d.w();
        wSet = new float[nc * Kg14Params.MAX_LIST];
        outStart = new int[nc + 1];
        outItem = new int[nc * n];
        for (int j = 0, at = 0; j < nc; j++) {
            outStart[j] = at;
            boolean[] member = new boolean[n];
            for (int i : sets[j]) {
                member[i] = true;
            }
            for (int i = 0; i < n; i++) {
                if (!member[i]) {
                    outItem[at++] = i;
                }
            }
            outStart[j + 1] = at;
        }
        sizeF = new float[nc];
        invD = new float[nc];
        int[] perItem = new int[n];
        for (int[] set : sets) {
            for (int i : set) {
                perItem[i] += set.length;
            }
        }
        long total = 0;
        for (int[] set : sets) {
            total += set.length;
        }
        for (int j = 0; j < nc; j++) {
            sizeF[j] = sets[j].length;
            long dj = total;
            for (int q = 0; q < sets[j].length; q++) {
                wSet[j * Kg14Params.MAX_LIST + q] = w[sets[j][q] * nc + j];
                dj += perItem[sets[j][q]];
            }
            invD[j] = normBySize == null ? (float) (1.0 / dj) : (float) (1.0 / normBySize[sets[j].length]);
        }
        Kg14Params p = d.params();
        E = p.e();
        F = p.f();
        L = p.l();
        H = p.h();
        lo = new float[3 * n * B];
        loN = new float[3 * n * B];
        up = new float[nc * B];
        upN = new float[nc * B];
        input = new float[n * B];
        itot = new float[B];
        xtot = new float[B];
        stot = new float[B];
        ttot = new float[B];
        s = new float[n * B];
        u = new float[n * B];
        reset();
    }

    void reset() {
        Arrays.fill(lo, 0f);
        Arrays.fill(up, 0f);
        Arrays.fill(lo, 2 * n * B, 3 * n * B, 1f);
    }

    float[] input() { return input; }

    void step(float dt) {
        final int n = this.n, nc = this.nc, B = this.B;
        final int yo = n * B, zo = 2 * n * B;
        Arrays.fill(itot, 0f);
        Arrays.fill(xtot, 0f);
        Arrays.fill(stot, 0f);
        Arrays.fill(ttot, 0f);
        Arrays.fill(u, 0f);
        // totals and the gated item signal x Z
        for (int i = 0; i < n; i++) {
            for (int b = 0; b < B; b++) {
                int k = i * B + b;
                float x = lo[k];
                float sk = x * lo[zo + k];
                s[k] = sk;
                itot[b] += input[k];
                xtot[b] += x;
                stot[b] += sk;
            }
        }
        // g(c)|K| into T and u_i
        for (int j = 0; j < nc; j++) {
            int[] set = sets[j];
            for (int b = 0; b < B; b++) {
                float c = up[j * B + b];
                float v = c > 0f ? c * c : 0f;
                float gk = v / (1f + v) * sizeF[j];
                ttot[b] += gk;
                for (int i : set) {
                    u[i * B + b] += gk;
                }
            }
        }
        // eqs 2, 3, 7
        for (int i = 0; i < n; i++) {
            for (int b = 0; b < B; b++) {
                int k = i * B + b;
                float x = lo[k], y = lo[yo + k], z = lo[zo + k], in = itot[b];
                float dx = (.01f * input[k] + y - x * xtot[b] - .7f * x) * in;
                float dy = 5f * (x - y) * (1f - in);
                float dz = .01f * (1f - z) - z * (.1f * x + 3f * x * x);
                loN[k] = x + dt * dx;
                loN[yo + k] = y + dt * dy;
                loN[zo + k] = z + dt * dz;
            }
        }
        // eq 6
        for (int j = 0; j < nc; j++) {
            int[] set = sets[j];
            float size = sizeF[j], inv = invD[j];
            for (int b = 0; b < B; b++) {
                float bu = 0f, own = 0f, us = 0f;
                for (int q = 0; q < set.length; q++) {
                    int k = set[q] * B + b;
                    bu += s[k] * wSet[j * Kg14Params.MAX_LIST + q];
                    own += s[k];
                    us += u[k];
                }
                float ff;
                if (complementSum) {
                    ff = 0f;
                    for (int q = outStart[j]; q < outStart[j + 1]; q++) {
                        ff += s[outItem[q] * B + b];
                    }
                } else {
                    ff = stot[b] - own;
                }
                float m = (ttot[b] + us) * inv;
                if (recBu != null) {
                    recBu[j * B + b] = bu;
                    recFf[j * B + b] = ff;
                    recM[j * B + b] = m;
                }
                float c = up[j * B + b];
                float v = c > 0f ? c * c : 0f;
                float f = v / (.5625f + v);
                float dc = (-.5f * c + (1f - c) * (3f * bu + 30f * size * f) - E * (c + F) * (L * ff + H * m)) / 4f;
                upN[j * B + b] = c + dt * dc;
            }
        }
        float[] t = lo;
        lo = loN;
        loN = t;
        t = up;
        up = upN;
        upN = t;
    }

    /** Load member b from {@code [x][y][Z][c]}, the circuit's {@code read} order. */
    void load(int b, float[] in) {
        for (int v = 0; v < 3 * n; v++) {
            lo[v * B + b] = in[v];
        }
        for (int j = 0; j < nc; j++) {
            up[j * B + b] = in[3 * n + j];
        }
    }

    /** Member b's state as {@code [x][y][Z][c]}, the circuit's {@code read} order. */
    void read(int b, float[] out) {
        for (int v = 0; v < 3 * n; v++) {
            out[v] = lo[v * B + b];
        }
        for (int j = 0; j < nc; j++) {
            out[3 * n + j] = up[j * B + b];
        }
    }

    float c(int j, int b) { return up[j * B + b]; }

    /** From now on keep each step's bottom-up, feedforward and masking sums per chunk (of the state it read). */
    void record() {
        recBu = new float[nc * B];
        recFf = new float[nc * B];
        recM = new float[nc * B];
    }

    /** The bottom-up sum of chunk j, member b, of the state the last step read; needs {@link #record()}. */
    float bottomUp(int j, int b) { return recBu[j * B + b]; }

    /** The feedforward sum of chunk j, member b, of the state the last step read; needs {@link #record()}. */
    float feedforward(int j, int b) { return recFf[j * B + b]; }

    /** The masking m_J of chunk j, member b, of the state the last step read; needs {@link #record()}. */
    float masking(int j, int b) { return recM[j * B + b]; }

    /** 1 / D_J of chunk j as the step uses it. */
    float invNorm(int j) { return invD[j]; }
}
