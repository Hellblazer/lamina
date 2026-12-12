// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

/**
 * Hand-fused FP32 cARTWORD step over the production's batched slab layout: two slabs
 * {@code [variable][cell][batch]} (lower 30, upper 39 per member), simultaneous explicit Euler, every
 * equation written inline. The reference point for the role-kernel step: equivalence in tests, speed in the
 * JMH benchmark. No production import. Reading A by default (OR-8 self term {@code |J| f2([C]+) Z^L}, OR-18 Z^L
 * depleted by {@code [C - gamma_L]+}); {@code printed} selects {@code |J| f2([C Z]+)} and the raw C^L drive.
 */
public final class CartwordOracle {

    static final int N = 5, C = 7;
    static final float b = .2f, e = .05f, gI = .5f, gY = .5f, gL = .2f, gF = .65f, PSI = .125f, d = .7f, ETA = 8f;
    static final float EPS = .01f, LAM = .1f, MU = 3f;
    static final int[] SIZE = {1, 1, 1, 1, 1, 3, 3};
    static final float[] W = new float[N * C];
    static final float[] K = new float[C * C];

    static {
        for (int i = 0; i < N; i++) W[i * C + i] = .1f;
        W[0 * C + 5] = .15f; W[1 * C + 5] = .1f; W[2 * C + 5] = .05f;
        W[0 * C + 6] = .15f; W[3 * C + 6] = .1f; W[4 * C + 6] = .05f;
        int[][] ch = {{0}, {1}, {2}, {3}, {4}, {0, 1, 2}, {0, 3, 4}};
        for (int j = 0; j < C; j++) {
            float den = 0f;
            float[] row = new float[C];
            for (int k = 0; k < C; k++) {
                if (k == j) continue;
                row[k] = ch[k].length * (1f + CartwordEquations.overlap(ch[k], ch[j]));
                den += row[k];
            }
            for (int k = 0; k < C; k++) K[j * C + k] = row[k] / den;
        }
    }

    final int B;
    float[] lo, up, loN, upN;
    final float[] input;
    private final float[] fsur, esur, xsur, G, td, bj, m;

    final boolean selfInside, rawDrive;

    public CartwordOracle(int batch) {
        this(batch, false);
    }

    public CartwordOracle(int batch, boolean printed) {
        this(batch, printed, printed);
    }

    /** {@code selfInside}: eq 17's printed {@code f2([C Z]+)}; {@code rawDrive}: eq 19's printed raw C^L drive of Z^L. The default reading is (false, true). */
    public CartwordOracle(int batch, boolean selfInside, boolean rawDrive) {
        this.selfInside = selfInside;
        this.rawDrive = rawDrive;
        B = batch;
        lo = new float[30 * B]; up = new float[39 * B]; loN = new float[30 * B]; upN = new float[39 * B];
        input = new float[N * B];
        fsur = new float[B]; esur = new float[B]; xsur = new float[B]; G = new float[B];
        td = new float[N * B]; bj = new float[C * B]; m = new float[C * B];
        reset();
    }

    public void reset() {
        java.util.Arrays.fill(lo, 0f);
        java.util.Arrays.fill(up, 0f);
        java.util.Arrays.fill(lo, 15 * B, 30 * B, 1f);
        java.util.Arrays.fill(up, 10 * B, 25 * B, 1f);
        java.util.Arrays.fill(up, 32 * B, 39 * B, 1f);
    }

    public float[] input() { return input; }

    int L(int v, int i, int bb) { return (v * N + i) * B + bb; }

    int U(int slot, int bb) { return slot * B + bb; }

    static float pos(float w) { return w > 0f ? w : 0f; }

    static float hill(float u, float h2) { float u2 = u * u; return u2 / (h2 + u2); }

    static float hab(float z, float s) { return EPS * (1f - z) - z * (LAM * s + MU * s * s); }

    public void step(float dt) {
        // phase A
        for (int bb = 0; bb < B; bb++) {
            float fs = 0, es = 0, xs = 0, gs = 0;
            for (int i = 0; i < N; i++) {
                fs += pos(lo[L(2, i, bb)] - gI);
                es += input[i * B + bb] + lo[L(0, i, bb)];
                xs += 2 * e * lo[L(2, i, bb)] * up[U(15 + i, bb)] + e * up[U(i, bb)];
            }
            for (int j = 0; j < C; j++) gs += pos(up[U(25 + j, bb)] - gL);
            fsur[bb] = fs; esur[bb] = es; xsur[bb] = xs; G[bb] = gs > 0f ? 1f : 0f;
            for (int i = 0; i < N; i++) {
                float t = 0;
                for (int j = 0; j < C; j++) t += hill(pos(up[U(25 + j, bb)] - gL), 1f) * W[i * C + j];
                td[i * B + bb] = t;
            }
            for (int j = 0; j < C; j++) {
                float t = 0, mm = 0;
                for (int i = 0; i < N; i++) t += up[U(5 + i, bb)] * up[U(20 + i, bb)] * W[i * C + j];
                bj[j * B + bb] = (70f / SIZE[j]) * t;
                for (int k = 0; k < C; k++) mm += K[j * C + k] * hill(pos(up[U(25 + k, bb)]), .04f);
                m[j * B + bb] = mm;
            }
        }
        // phase B
        for (int i = 0; i < N; i++) {
            for (int bb = 0; bb < B; bb++) {
                float I = input[i * B + bb];
                float F = lo[L(0, i, bb)], Ev = lo[L(1, i, bb)], CI = lo[L(2, i, bb)];
                float zyf = lo[L(3, i, bb)], zfe = lo[L(4, i, bb)], zei = lo[L(5, i, bb)];
                float Yv = up[U(i, bb)], Xv = up[U(5 + i, bb)];
                float ziy = up[U(10 + i, bb)], zix = up[U(15 + i, bb)], zxl = up[U(20 + i, bb)];
                float sC = pos(CI - gI);
                float sY = pos(Yv - gY);
                float dF = -.1f * F + (1 - F) * (I + b * Ev + sC + 3f * G[bb] * hill(sY, 1e-4f) * zyf) - 4f * F * (fsur[bb] - sC);
                float dE = -.1f * Ev + (1 - Ev) * (e * I + e * F * zfe) - e * Ev * (esur[bb] - (I + F));
                float dC = -.1f * CI + (1 - CI) * (2f * Ev * zei + PSI * hill(sC, 1f));
                float dY = -.1f * Yv + (1 - Yv) * (2 * e * CI * ziy + d * Xv + ETA * (Yv > 0f ? 1f : 0f) * td[i * B + bb]);
                float on = 2 * e * CI * zix + e * Yv;
                float dX = -.1f * Xv + (1 - Xv) * on - 1.25f * Xv * (xsur[bb] - on);
                loN[L(0, i, bb)] = F + dt * dF;
                loN[L(1, i, bb)] = Ev + dt * dE;
                loN[L(2, i, bb)] = CI + dt * dC;
                loN[L(3, i, bb)] = zyf + dt * hab(zyf, sY);
                loN[L(4, i, bb)] = zfe + dt * hab(zfe, pos(F - gF));
                loN[L(5, i, bb)] = zei + dt * hab(zei, Ev);
                upN[U(i, bb)] = Yv + dt * dY;
                upN[U(5 + i, bb)] = Xv + dt * dX;
                upN[U(10 + i, bb)] = ziy + dt * hab(ziy, CI);
                upN[U(15 + i, bb)] = zix + dt * hab(zix, CI);
                upN[U(20 + i, bb)] = zxl + dt * hab(zxl, Xv);
            }
        }
        for (int j = 0; j < C; j++) {
            for (int bb = 0; bb < B; bb++) {
                float c = up[U(25 + j, bb)], zl = up[U(32 + j, bb)];
                float self = selfInside ? SIZE[j] * hill(pos(c * zl), 1f) : SIZE[j] * hill(pos(c), 1f) * zl;
                float dC = (-.1f * c + (1 - c) * (bj[j * B + bb] + self) - (c + 1) * m[j * B + bb]) / .5f;
                upN[U(25 + j, bb)] = c + dt * dC;
                upN[U(32 + j, bb)] = zl + dt * hab(zl, rawDrive ? c : pos(c - gL));
            }
        }
        float[] t = lo; lo = loN; loN = t;
        t = up; up = upN; upN = t;
    }

    /** Member bb's state in the 69-value layout of {@link CartwordEquations}. */
    public void read(int bb, float[] out) {
        for (int s = 0; s < 30; s++) out[s] = lo[s * B + bb];
        for (int s = 0; s < 39; s++) out[30 + s] = up[s * B + bb];
    }
}
