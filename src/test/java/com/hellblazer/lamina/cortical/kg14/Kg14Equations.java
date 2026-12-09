// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.kg14;

import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Reference;

/**
 * KG14 eqs 2, 3, 6 and 7 (Kazerounian &amp; Grossberg 2014, pp. 9-11), learning off, as an analytic right-hand
 * side in double. It reads only the description's data (item count, member sets, weights, gains) and computes
 * sizes, overlaps and the masking normalizer with its own loops; it shares no code with the kit.
 *
 * <pre>
 *   dx_i/dt  = (.01 I_i + y_i - x_i Σ_k x_k - .7 x_i) Σ_k I_k                                          (2)
 *   dy_i/dt  = 5 (x_i - y_i)(1 - Σ_k I_k)                                                             (3)
 *   4 dc_J/dt = -.5 c_J + (1 - c_J) R (3 Σ_{i∈J} x_i Z_i W_iJ + 30 |J| f(c_J))
 *               - E (c_J + F)(L Σ_{k∉J} x_k Z_k + H Σ_K g(c_K)|K|(1+|K∩J|) / Σ_K |K|(1+|K∩J|))         (6)
 *   dZ_i/dt  = .01 (1 - Z_i) - Z_i (.1 x_i + 3 x_i^2)                                                  (7)
 *   f(w) = [w]+^2 / ([w]+^2 + .75^2),  g(w) = [w]+^2 / ([w]+^2 + 1)                                    (9, 10)
 * </pre>
 *
 * State {@code [x_0..x_{n-1}, y_0..y_{n-1}, Z_0..Z_{n-1}, c_0..c_{nc-1}]}, input {@code [I_0..I_{n-1}]}.
 */
final class Kg14Equations implements Reference {

    /** Wrong readings, each a single term, used to show the check is not vacuous. */
    enum Mutation {
        NONE, X_SURROUND_EXCLUDES_SELF, X_UNGATED, Y_UNGATED, Z_WITHOUT_SQUARE, C_BOTTOM_UP_UNGATED, C_FEEDFORWARD_OUT0,
        C_MASKING_EXCLUDES_SELF, C_SELF_WITHOUT_SIZE, C_UNRECTIFIED, C_TIME_SCALE_ONE, C_DECAY_DOUBLED,
        C_BOTTOM_UP_GAIN_DOUBLED, C_SELF_GAIN_DOUBLED, C_EXCITATION_UNSHUNTED, C_INHIBITION_WITHOUT_C,
        C_NORMALIZER_WITHOUT_OVERLAP
    }

    private final Kg14Description d;
    private final Mutation mutation;
    private final double[] norm;
    private final int[][] sets;
    private final float[] w;

    Kg14Equations(Kg14Description d) { this(d, Mutation.NONE, null); }

    Kg14Equations(Kg14Description d, Mutation mutation) { this(d, mutation, null); }

    /**
     * The normalizer taken per chunk size instead of from the field: {@code normBySize[s]} replaces
     * {@code Σ_K |K|(1 + |K∩J|)} for every chunk J of s items (index 0 unused). lamina-8jf's CF-N lesion
     * (a diagnostic, never a design): the 205-chunk values applied to a larger field. Nothing else changes.
     */
    Kg14Equations(Kg14Description d, double[] normBySize) { this(d, Mutation.NONE, normBySize); }

    private Kg14Equations(Kg14Description d, Mutation mutation, double[] normBySize) {
        this.d = d;
        this.mutation = mutation;
        this.sets = d.sets();
        this.w = d.w();
        norm = new double[sets.length];
        if (normBySize != null) {
            if (normBySize.length <= Kg14Params.MAX_LIST) {
                throw new IllegalArgumentException("normBySize needs entries 1.." + Kg14Params.MAX_LIST);
            }
            for (int j = 0; j < sets.length; j++) {
                norm[j] = normBySize[sets[j].length];
            }
            return;
        }
        for (int j = 0; j < sets.length; j++) {
            for (int k = 0; k < sets.length; k++) {
                if (k != j || mutation != Mutation.C_MASKING_EXCLUDES_SELF) {
                    double shared = mutation == Mutation.C_NORMALIZER_WITHOUT_OVERLAP ? 0 : overlap(sets[k], sets[j]);
                    norm[j] += sets[k].length * (1.0 + shared);
                }
            }
        }
    }

    int stateSize() { return 3 * d.items() + d.chunkCount(); }

    static int overlap(int[] a, int[] b) {
        int shared = 0;
        for (int u : a) for (int v : b) if (u == v) shared++;
        return shared;
    }

    /** The masking normalizer {@code Σ_K |K|(1 + |K∩J|)}. */
    double norm(int j) { return norm[j]; }

    double signal(double w, double half) {
        double u = mutation == Mutation.C_UNRECTIFIED ? w : Math.max(w, 0.0);
        return u * u / (u * u + half * half);
    }

    /** d signal / dw: {@code 2 u h^2 / (u^2 + h^2)^2}, 0 for w <= 0 (rectified). */
    static double signalSlope(double w, double half) {
        if (w <= 0) return 0;
        double h2 = half * half, den = w * w + h2;
        return 2 * w * h2 / (den * den);
    }

    @Override
    public void rhs(float[] s, float[] in, double[] out) {
        Kg14Params p = d.params();
        int n = d.items(), nc = d.chunkCount();
        double itot = 0, xtot = 0;
        for (int k = 0; k < n; k++) {
            itot += in[k];
            xtot += s[k];
        }
        for (int i = 0; i < n; i++) {
            double x = s[i], y = s[n + i], z = s[2 * n + i];
            double surround = mutation == Mutation.X_SURROUND_EXCLUDES_SELF ? xtot - x : xtot;
            double gate = mutation == Mutation.X_UNGATED ? 1 : itot;
            out[i] = (0.01 * in[i] + y - x * surround - 0.7 * x) * gate; // eq 2
            out[n + i] = 5 * (x - y) * (mutation == Mutation.Y_UNGATED ? 1 : 1 - itot); // eq 3
            double sq = mutation == Mutation.Z_WITHOUT_SQUARE ? 0 : 3 * x * x;
            out[2 * n + i] = 0.01 * (1 - z) - z * (0.1 * x + sq); // eq 7
        }
        for (int j = 0; j < nc; j++) {
            double c = s[3 * n + j];
            int size = sets[j].length;
            double[] sum = sums(s, j);
            double self = 30.0 * (mutation == Mutation.C_SELF_WITHOUT_SIZE ? 1 : size) * signal(c, 0.75)
                          * (mutation == Mutation.C_SELF_GAIN_DOUBLED ? 2 : 1);
            double bu = 3 * sum[0] * (mutation == Mutation.C_BOTTOM_UP_GAIN_DOUBLED ? 2 : 1);
            double shunt = mutation == Mutation.C_EXCITATION_UNSHUNTED ? 1 : 1 - c;
            double floor = mutation == Mutation.C_INHIBITION_WITHOUT_C ? p.f() : c + p.f();
            double decay = mutation == Mutation.C_DECAY_DOUBLED ? 1.0 : 0.5;
            double rate = -decay * c + shunt * 1.0 * (bu + self) - p.e() * floor * (p.l() * sum[1] + p.h() * sum[2]); // eq 6
            out[3 * n + j] = rate / (mutation == Mutation.C_TIME_SCALE_ONE ? 1 : 4);
        }
    }

    /**
     * The three sums eq 6 reads at chunk j, from the state alone: {@code Σ_{i∈J} x_i Z_i W_iJ},
     * {@code Σ_{k∉J} x_k Z_k} and the masking {@code Σ_K g(c_K)|K|(1+|K∩J|) / norm_J}.
     */
    double[] sums(float[] s, int j) {
        int n = d.items(), nc = d.chunkCount();
        boolean[] member = new boolean[n];
        double bu = 0;
        for (int i : sets[j]) {
            member[i] = true;
            double z = mutation == Mutation.C_BOTTOM_UP_UNGATED ? 1 : s[2 * n + i];
            bu += s[i] * z * w[i * nc + j];
        }
        double ff = 0;
        if (mutation != Mutation.C_FEEDFORWARD_OUT0) {
            for (int k = 0; k < n; k++) if (!member[k]) ff += s[k] * s[2 * n + k];
        }
        double mask = 0;
        for (int k = 0; k < nc; k++) {
            if (k == j && mutation == Mutation.C_MASKING_EXCLUDES_SELF) continue;
            mask += signal(s[3 * n + k], 1.0) * sets[k].length * (1.0 + overlap(sets[k], sets[j]));
        }
        return new double[] {bu, ff, mask / norm[j]};
    }

    /**
     * {@code d(dc_J/dt)/dc_J}, eq 6's Jacobian diagonal, at chunk activity c and the sums the step read:
     * {@code (-A - R(B bu + D|J| f) + (1-c) R D |J| f' - E(L ff + H m) - E(c+F) H g' |J|(1+|J|)/norm_J) / 4}.
     */
    double selfRate(int j, double c, double bu, double ff, double m) {
        Kg14Params p = d.params();
        int size = d.chunkSize(j);
        double rate = -0.5 - (3 * bu + 30.0 * size * signal(c, 0.75)) + (1 - c) * 30.0 * size * signalSlope(c, 0.75)
                      - p.e() * (p.l() * ff + p.h() * m)
                      - p.e() * (c + p.f()) * p.h() * signalSlope(c, 1.0) * size * (1.0 + size) / norm[j];
        return rate / 4;
    }
}
