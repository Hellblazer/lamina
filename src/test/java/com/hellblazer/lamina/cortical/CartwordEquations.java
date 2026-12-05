// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker;

/**
 * Analytic right-hand side of cARTWORD eqs 4-20 (Grossberg & Kazerounian 2011, pp. 452-455), written from
 * the page images via docs/cartword/transcription.md (eq 10 per its section 7: 2 E_i, no e). Double
 * precision, one method per equation, no production import: the constants and the chunk code are restated
 * here, not read from the production params.
 *
 * <p>State layout (per member, 69 values): lower F, E, C^I, Z^YF, Z^FE, Z^EI (5 each); upper Y, X, Z^IY,
 * Z^IX, Z^XL (5 each), C^L, Z^L (7 each). Input: I_1..I_5. Readings: OR-6 rectified chunk signals, OR-7
 * masking sum over K != J.
 */
public final class CartwordEquations implements OdeFidelityChecker.Reference {

    /** A deliberately wrong term, to show the check catches it. */
    public enum Mutation { NONE, X_SURROUND_INCLUDES_SELF, CL_SELF_UNRECTIFIED, Y_PRIMING_WITHOUT_H, G_ALWAYS_OPEN, G_THRESHOLD_ZERO }

    static final int N = 5, C = 7;
    static final int F = 0, E = 5, CI = 10, ZYF = 15, ZFE = 20, ZEI = 25;
    static final int Y = 30, X = 35, ZIY = 40, ZIX = 45, ZXL = 50, CL = 55, ZL = 62, SIZE = 69;

    // eq 4-20 constants, pp. 452-455
    static final double b = .2, e = .05, gI = .5, gY = .5, gL = .2, gF = .65, PSI = .125, d = .7, ETA = 8;
    static final double EPS = .01, LAM = .1, MU = 3;
    static final int[][] CHUNK = {{0}, {1}, {2}, {3}, {4}, {0, 1, 2}, {0, 3, 4}};
    static final double[][] W = new double[N][C];

    static {
        for (int i = 0; i < N; i++) W[i][i] = .1;
        W[0][5] = .15; W[1][5] = .1; W[2][5] = .05;
        W[0][6] = .15; W[3][6] = .1; W[4][6] = .05;
    }

    private final Mutation mutation;

    public CartwordEquations() { this(Mutation.NONE); }

    public CartwordEquations(Mutation mutation) { this.mutation = mutation; }

    static double pos(double w) { return w > 0 ? w : 0; }

    static double H(double w) { return w > 0 ? 1 : 0; }

    /** eq 5: f1(w) = w^2 / (0.01^2 + w^2). */
    static double f1(double w) { return w * w / (1e-4 + w * w); }

    /** eq 12: f2(w) = w^2 / (1 + w^2). */
    static double f2(double w) { return w * w / (1 + w * w); }

    /** eq 20: g(w) = w^2 / (0.2^2 + w^2). */
    static double g(double w) { return w * w / (.04 + w * w); }

    /** eqs 7, 9, 11, 14, 16, 18, 19: dZ/dt = eps (1 - Z) - Z (lambda s + mu s^2). */
    static double hab(double z, double s) { return EPS * (1 - z) - z * (LAM * s + MU * s * s); }

    /** eq 6: G = H(Σ_J [C^L_J - gamma_L]+). */
    double eq6(float[] s) {
        if (mutation == Mutation.G_ALWAYS_OPEN) return 1;
        double th = mutation == Mutation.G_THRESHOLD_ZERO ? 0 : gL;
        double t = 0;
        for (int j = 0; j < C; j++) t += pos(s[CL + j] - th);
        return H(t);
    }

    /** eq 4: F. */
    static double eq4(float[] s, float[] in, int i, double G) {
        double sur = 0;
        for (int k = 0; k < N; k++) if (k != i) sur += pos(s[CI + k] - gI);
        double f = s[F + i];
        double p = in[i] + b * s[E + i] + pos(s[CI + i] - gI) + 3 * G * f1(pos(s[Y + i] - gY)) * s[ZYF + i];
        return -.1 * f + (1 - f) * p - 4 * f * sur;
    }

    /** eq 8: E. */
    static double eq8(float[] s, float[] in, int i) {
        double sur = 0;
        for (int k = 0; k < N; k++) if (k != i) sur += in[k] + s[F + k];
        double x = s[E + i];
        return -.1 * x + (1 - x) * (e * in[i] + e * s[F + i] * s[ZFE + i]) - e * x * sur;
    }

    /** eq 10: C^I. */
    static double eq10(float[] s, int i) {
        double x = s[CI + i];
        return -.1 * x + (1 - x) * (2 * s[E + i] * s[ZEI + i] + PSI * f2(pos(x - gI)));
    }

    /** eq 13: Y, with the top-down sum Σ_J f2([C^L_J - gamma_L]+) M_Ji (OR-9). */
    double eq13(float[] s, int i) {
        double td = 0;
        for (int j = 0; j < C; j++) td += f2(pos(s[CL + j] - gL)) * W[i][j];
        double y = s[Y + i];
        return -.1 * y + (1 - y) * (2 * e * s[CI + i] * s[ZIY + i] + d * s[X + i] + ETA * (mutation == Mutation.Y_PRIMING_WITHOUT_H ? 1 : H(y)) * td);
    }

    /** eq 15: X. */
    double eq15(float[] s, int i) {
        double sur = 0;
        for (int k = 0; k < N; k++) {
            if (k != i || mutation == Mutation.X_SURROUND_INCLUDES_SELF) {
                sur += 2 * e * s[CI + k] * s[ZIX + k] + e * s[Y + k];
            }
        }
        double x = s[X + i];
        return -.1 * x + (1 - x) * (2 * e * s[CI + i] * s[ZIX + i] + e * s[Y + i]) - 1.25 * x * sur;
    }

    /** eq 17: C^L (time constant 0.5; masking over K != J, OR-7). */
    double eq17(float[] s, int j) {
        int J = CHUNK[j].length;
        double bu = 0;
        for (int i = 0; i < N; i++) bu += s[X + i] * W[i][j] * s[ZXL + i];
        bu *= 70.0 / J;
        double num = 0, den = 0;
        for (int k = 0; k < C; k++) {
            if (k == j) continue;
            double coef = CHUNK[k].length * (1.0 + overlap(CHUNK[k], CHUNK[j]));
            num += g(pos(s[CL + k])) * coef;
            den += coef;
        }
        double c = s[CL + j];
        double arg = c * s[ZL + j];
        double self = J * (mutation == Mutation.CL_SELF_UNRECTIFIED ? f2(arg) : f2(pos(arg)));
        return (-.1 * c + (1 - c) * (bu + self) - (c + 1) * num / den) / .5;
    }

    static int overlap(int[] a, int[] b2) {
        int n = 0;
        for (int x : a) for (int y : b2) if (x == y) n++;
        return n;
    }

    @Override
    public void rhs(float[] s, float[] in, double[] out) {
        double G = eq6(s);
        for (int i = 0; i < N; i++) {
            out[F + i] = eq4(s, in, i, G);
            out[E + i] = eq8(s, in, i);
            out[CI + i] = eq10(s, i);
            out[ZYF + i] = hab(s[ZYF + i], pos(s[Y + i] - gY)); // eq 7
            out[ZFE + i] = hab(s[ZFE + i], pos(s[F + i] - gF)); // eq 9
            out[ZEI + i] = hab(s[ZEI + i], s[E + i]); // eq 11
            out[Y + i] = eq13(s, i);
            out[X + i] = eq15(s, i);
            out[ZIY + i] = hab(s[ZIY + i], s[CI + i]); // eq 14
            out[ZIX + i] = hab(s[ZIX + i], s[CI + i]); // eq 16
            out[ZXL + i] = hab(s[ZXL + i], s[X + i]); // eq 18
        }
        for (int j = 0; j < C; j++) {
            out[CL + j] = eq17(s, j);
            out[ZL + j] = hab(s[ZL + j], s[CL + j]); // eq 19 (C^L unrectified, as printed)
        }
    }
}
