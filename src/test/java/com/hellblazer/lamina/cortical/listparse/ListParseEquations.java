// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Reference;

/**
 * LIST PARSE eqs 2, 3 and 5 (Grossberg &amp; Pearson 2008, Appendix A.3-A.5, pp. 96-97), learning frozen, as an
 * analytic right-hand side in double. It reads only the description's data (items, member lists, weights,
 * constants) and computes overlaps, sizes and denominators with its own loops; it shares no code with the
 * kit.
 *
 * <pre>
 *   dX_i/dt = -.1 X_i + (1 - X_i)(I_i + e[Y_i]+) - F X_i Σ_{k≠i}(I_k + e[Y_k]+)                   (2)
 *   dY_i/dt = -.1 Y_i + (1 - Y_i)(I_i + b[X_i]+ + Σ_j f1(C_j) M_ji)                              (3)
 *   f1(C)   = C^3 / (1e-6^3 + C^3)                                                                (4)
 *   dC_j/dt = -.1 C_j + (1 - C_j)[20/(10+J) Σ_{i∈J} [X_i]+ W_ij + .001 J f1(C_j)]
 *             - 2[1 + C_j] Σ_k f1(C_k) K(1+K∧J) / Σ_k K(1+K∧J)                                    (5)
 * </pre>
 *
 * State {@code [X_0..X_{n-1}, Y_0..Y_{n-1}, C_0..C_{nc-1}]}, input {@code [I_0..I_{n-1}]}. The options of
 * {@link ListParseParams} apply: the top-down term only when {@code topDown}, the chunks read Y when
 * {@code inputFromLayer6}, the masking sum over {@code k = j} only when {@code selfInhibition} (an empty sum
 * gives 0), f1 on {@code [C]+} when {@code rectifyF1}.
 */
final class ListParseEquations implements Reference {

    /** Wrong readings, each a single term, used to show the check is not vacuous. */
    enum Mutation {
        NONE, X_SURROUND_INCLUDES_SELF, X_FEEDBACK_UNRECTIFIED, Y_WITHOUT_TOP_DOWN, Y_FEEDFORWARD_UNRECTIFIED,
        C_SELF_WITHOUT_J, C_MASKING_FLOOR_ZERO, C_BOTTOM_UP_UNRECTIFIED
    }

    private double yPlus(double y) { return mutation == Mutation.X_FEEDBACK_UNRECTIFIED ? y : Math.max(y, 0.0); }

    private final ListParseDescription d;
    private final Mutation mutation;

    ListParseEquations(ListParseDescription d) { this(d, Mutation.NONE); }

    ListParseEquations(ListParseDescription d, Mutation mutation) {
        this.d = d;
        this.mutation = mutation;
    }

    int stateSize() { return 2 * d.items() + d.chunkCount(); }

    private double f1(double c) {
        ListParseParams p = d.params();
        double u = p.rectifyF1() ? Math.max(c, 0.0) : c;
        double h = p.f1Half();
        return u * u * u / (h * h * h + u * u * u);
    }

    @Override
    public void rhs(float[] s, float[] in, double[] out) {
        ListParseParams p = d.params();
        int n = d.items(), nc = d.chunkCount();
        int[][] ch = d.chunks();
        float[] w = d.w(), m = d.m();
        double[] f = new double[nc];
        for (int j = 0; j < nc; j++) f[j] = f1(s[2 * n + j]);
        // eq 2
        double total = 0;
        for (int k = 0; k < n; k++) total += in[k] + p.e() * yPlus(s[n + k]);
        for (int i = 0; i < n; i++) {
            double x = s[i];
            double own = in[i] + p.e() * yPlus(s[n + i]);
            double others = mutation == Mutation.X_SURROUND_INCLUDES_SELF ? total : total - own;
            out[i] = -p.itemDecay() * x + (1 - x) * own - p.surround() * x * others;
        }
        // eq 3
        for (int i = 0; i < n; i++) {
            double y = s[n + i];
            double td = 0;
            if (p.topDown() && mutation != Mutation.Y_WITHOUT_TOP_DOWN) {
                for (int j = 0; j < nc; j++) td += f[j] * m[j * n + i];
            }
            double x = mutation == Mutation.Y_FEEDFORWARD_UNRECTIFIED ? s[i] : Math.max(s[i], 0.0);
            out[n + i] = -p.itemDecay() * y + (1 - y) * (in[i] + p.b() * x + td);
        }
        // eq 5
        int src = p.inputFromLayer6() ? n : 0;
        for (int j = 0; j < nc; j++) {
            double c = s[2 * n + j];
            int J = ch[j].length;
            double bu = 0;
            for (int i : ch[j]) {
                double a = mutation == Mutation.C_BOTTOM_UP_UNRECTIFIED ? s[src + i] : Math.max(s[src + i], 0.0);
                bu += a * w[i * nc + j];
            }
            double self = mutation == Mutation.C_SELF_WITHOUT_J ? p.selfExcitation() * f[j]
                                                                : p.selfExcitation() * J * f[j];
            double exc = p.excitationGain() / (p.normalizer() + J) * bu + self;
            double num = 0, den = 0;
            for (int k = 0; k < nc; k++) {
                if (k == j && !p.selfInhibition()) continue;
                int shared = 0;
                for (int a : ch[k]) for (int b : ch[j]) if (a == b) shared++;
                double coef = ch[k].length * (1.0 + shared);
                num += f[k] * coef;
                den += coef;
            }
            double floor = mutation == Mutation.C_MASKING_FLOOR_ZERO ? 0 : 1;
            double inh = den > 0 ? p.inhibitionGain() * (floor + c) * num / den : 0;
            out[2 * n + j] = -p.chunkDecay() * c + (1 - c) * exc - inh;
        }
    }
}
