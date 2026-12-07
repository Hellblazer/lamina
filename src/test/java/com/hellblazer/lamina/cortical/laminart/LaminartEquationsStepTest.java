// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.laminart;

import com.hellblazer.lamina.cortical.laminart.LaminartData.Bin;
import com.hellblazer.lamina.cortical.laminart.LaminartData.Kernel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.hellblazer.lamina.cortical.laminart.LaminartEquations.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Guards on the FP64 LAMINART copy (ART-q1c2.2.14): one step from a seeded state, every population checked against
 * a reference written here from the printed equations (Raizada & Grossberg 2001, eqs 1-23). The reference reads the
 * kernels by {@link Kernel#at} and the lattice by coordinates; it shares no tap list, convolution or rate code with
 * {@link LaminartEquations}. It does share the printed constants, the kernel loader and {@code rot90}, so it guards
 * code slips, not a misreading of the page; {@link #printedConstantsAreThePagesValues} pins the constants to
 * literals of the page-checked values. A 5 by 5 lattice with the attention peak off-centre, both orientations carrying
 * different state, so a transposed T or a dropped attention term shows.
 */
class LaminartEquationsStepTest {

    static final int ROWS = 5, COLS = 7, // not square, so a rows/cols mix-up shows
                     N = ROWS * COLS, NK = N * K;
    static final double DT = .1, TOL = 1e-12;

    LaminartEquations eq;
    // state at t, copied before the step
    double[] vP, vM, x1, m1, z1, s1, y1, m2, z2, s2, x2, y2;

    static double[] raster() {
        var in = new double[N];
        for (int i = 0; i < ROWS; i++) in[i * COLS + 2] = .6; // a vertical bar
        in[COLS + 3] = .3;
        return in;
    }

    @BeforeEach
    void seed() {
        eq = new LaminartEquations(ROWS, COLS, raster(), .8, 1.5, 2.5, Bin.CENTRE, false);
        var rnd = new java.util.Random(95);
        for (double[] a : new double[][] {eq.vPlus, eq.vMinus}) for (int i = 0; i < N; i++) a[i] = .6 * rnd.nextDouble() - .1;
        for (var a : new LaminartEquations.Area[] {eq.v1, eq.v2}) {
            for (double[] arr : new double[][] {a.m, a.z, a.s, a.x}) {
                for (int c = 0; c < NK; c++) arr[c] = .8 * rnd.nextDouble();
            }
            // y straddles 0, as in real runs (mostly negative), so eq 20's [y]+ clips some cells and not others
            for (int c = 0; c < NK; c++) a.y[c] = -.4 + rnd.nextDouble();
        }
        vP = eq.vPlus.clone(); vM = eq.vMinus.clone();
        x1 = eq.v1.x.clone(); m1 = eq.v1.m.clone(); z1 = eq.v1.z.clone(); s1 = eq.v1.s.clone(); y1 = eq.v1.y.clone();
        x2 = eq.v2.x.clone(); m2 = eq.v2.m.clone(); z2 = eq.v2.z.clone(); s2 = eq.v2.s.clone(); y2 = eq.v2.y.clone();
        eq.step(DT);
    }

    // --- reference pieces, from the page ---

    static double f(double w) { return MU * Math.pow(w, NEXP) / (Math.pow(NU, NEXP) + Math.pow(w, NEXP)); }

    static double bigF(double z) { return Math.max(z - THETA_F, 0); }

    /** The W kernel from source orientation r to target k: printed r1-k1 and r2-k1, the k = 2 ones rotated. */
    static Kernel w(String base, int r, int k) {
        return k == 0 ? LaminartData.kernel(base + "-r" + (r + 1) + "-k1", Bin.CENTRE)
                      : LaminartData.kernel(base + "-r" + (2 - r) + "-k1", Bin.CENTRE).rot90();
    }

    static Kernel h(boolean v1, int k) {
        return LaminartData.kernel((v1 ? "h-v1" : "h-v2") + "-r" + (k + 1) + "-k" + (k + 1), Bin.CENTRE);
    }

    /** sum over lattice cells (p, q) of kernel(p - i, q - j) * src(p, q) of one orientation plane. */
    static double conv(Kernel ker, double[] src, int plane, int i, int j) {
        int c = ker.n() / 2;
        double acc = 0;
        for (int p = 0; p < ROWS; p++) for (int q = 0; q < COLS; q++) {
            int a = p - i + c, b = q - j + c;
            if (a < 0 || a >= ker.n() || b < 0 || b >= ker.n()) continue;
            acc += ker.at(a, b) * src[plane * N + p * COLS + q];
        }
        return acc;
    }

    static double gauss(double sigma, int da, int db) {
        return Math.exp(-(da * da + db * db) / (2 * sigma * sigma)) / (2 * Math.PI * sigma * sigma);
    }

    double att(int i, int j) {
        double d2 = (i - 1.5) * (i - 1.5) + (j - 2.5) * (j - 2.5);
        return .8 * Math.exp(-d2 / (2 * 1.5 * 1.5));
    }

    static double sumW(String base, double[] m, int k, int i, int j) {
        double s = 0;
        for (int r = 0; r < K; r++) s += conv(w(base, r, k), m, r, i, j);
        return s;
    }

    static double[] fz(double[] z) {
        var o = new double[NK];
        for (int c = 0; c < NK; c++) o[c] = bigF(z[c]);
        return o;
    }

    // --- one-step checks, per population ---

    @Test
    void yStraddlesZero() {
        int neg = 0;
        for (double v : y1) if (v < 0) neg++;
        assertTrue(neg > NK / 5 && neg < NK * 4 / 5, "negative y cells " + neg);
    }

    /**
     * The printed values (Raizada & Grossberg 2001 pp. 20-26) as checked against the page images in Phase 0 (review of
     * 5e5604a), held here as literals, so an edit to a constant in the copy fails here.
     */
    @Test
    void printedConstantsAreThePagesValues() {
        double[] got = {SIGMA1, DELTA_V, C1, C2, SIGMA2, GAMMA, ALPHA, PHI, THETA_F, V21, MU, NU, NEXP, ETA_PLUS,
                        ETA_MINUS, DELTA_M, DELTA_Z, DELTA_S, LAMBDA, PSI, A_EXCIT, A_INHIB, V12_6, V12_4,
                        T_PLUS_V2_SCALE};
        double[] page = {1, 1.25, 1.5, .075, .5, 10, .5, 2, .2, 1, 2, 1.1, 6, 2.1, 1.5, .01875, .0125, 2.5, 1.5, .5, 3, .5,
                         1, 5, .625};
        for (int k = 0; k < page.length; k++) assertEquals(page[k], got[k], 0, "constant " + k);
        double[][] tPlus = {{.9032, .1282}, {.1384, .8443}}, tMinus = {{.2719, .0388}, {.0428, .2506}};
        for (int r = 0; r < K; r++) for (int k = 0; k < K; k++) {
            assertEquals(tPlus[r][k], T_PLUS[r][k], 0, "T+ " + r + k);
            assertEquals(tMinus[r][k], T_MINUS[r][k], 0, "T- " + r + k);
        }
    }

    @Test
    void attentionIsOnAndOffCentre() {
        assertTrue(eq.att[2] > .3 && eq.att[2] != eq.att[N - 1], "att must vary over the lattice");
        for (int i = 0; i < ROWS; i++) for (int j = 0; j < COLS; j++) assertEquals(att(i, j), eq.att[i * COLS + j], TOL);
    }

    @Test
    void retinaEqs1To3() {
        var in = raster();
        for (int i = 0; i < ROWS; i++) for (int j = 0; j < COLS; j++) {
            double blur = 0;
            for (int p = 0; p < ROWS; p++) for (int q = 0; q < COLS; q++) {
                if (Math.abs(p - i) <= 4 && Math.abs(q - j) <= 4) blur += gauss(SIGMA1, p - i, q - j) * in[p * COLS + q];
            }
            assertEquals(in[i * COLS + j] - blur, eq.uPlus[i * COLS + j], TOL);
            assertEquals(blur - in[i * COLS + j], eq.uMinus[i * COLS + j], TOL);
        }
    }

    @Test
    void lgnEqs4To7() {
        for (int i = 0; i < ROWS; i++) for (int j = 0; j < COLS; j++) {
            int c = i * COLS + j;
            double a = C1 * (x1[c] + x1[N + c]); // eq 6
            double b = 0; // eq 7, sum over p, q, k of g x_pqk
            for (int p = 0; p < ROWS; p++) for (int q = 0; q < COLS; q++) {
                if (Math.abs(p - i) <= 4 && Math.abs(q - j) <= 4) {
                    b += gauss(SIGMA1, p - i, q - j) * (x1[p * COLS + q] + x1[N + p * COLS + q]);
                }
            }
            b *= C2;
            for (int sign = 0; sign < 2; sign++) {
                double v = sign == 0 ? vP[c] : vM[c];
                double u = sign == 0 ? eq.uPlus[c] : eq.uMinus[c];
                double p = Math.max(u, 0) * (1 + a);
                double next = v + DT * DELTA_V * (-v + (1 - v) * p - (1 + v) * b);
                assertEquals(next, sign == 0 ? eq.vPlus[c] : eq.vMinus[c], TOL, "v" + (sign == 0 ? "+" : "-") + " at " + c);
            }
        }
    }

    @Test
    void layer4InterneuronsEq19BothAreas() {
        for (int area = 0; area < 2; area++) {
            double[] m = area == 0 ? m1 : m2, x = area == 0 ? x1 : x2, mNew = area == 0 ? eq.v1.m : eq.v2.m;
            for (int k = 0; k < K; k++) for (int i = 0; i < ROWS; i++) for (int j = 0; j < COLS; j++) {
                int c = k * N + i * COLS + j;
                double fw = f(sumW("w-minus", m, k, i, j));
                double next = m[c] + DT * DELTA_M * (-m[c] + ETA_MINUS * x[c] - m[c] * fw);
                assertEquals(next, mNew[c], TOL, "V" + (area + 1) + " m at " + c);
            }
        }
    }

    @Test
    void layer23PyramidsEq20BothAreas() {
        for (int area = 0; area < 2; area++) {
            boolean v1 = area == 0;
            double[] z = v1 ? z1 : z2, y = v1 ? y1 : y2, s = v1 ? s1 : s2, zNew = v1 ? eq.v1.z : eq.v2.z;
            double tScale = v1 ? 1 : T_PLUS_V2_SCALE;
            var fz = fz(z);
            for (int k = 0; k < K; k++) for (int i = 0; i < ROWS; i++) for (int j = 0; j < COLS; j++) {
                int c = k * N + i * COLS + j;
                double hf = conv(h(v1, k), fz, k, i, j);
                double ts = 0;
                for (int r = 0; r < K; r++) ts += tScale * T_PLUS[r][k] * s[r * N + i * COLS + j];
                double p = LAMBDA * Math.max(y[c], 0) + hf + A_EXCIT * att(i, j);
                double next = z[c] + DT * DELTA_Z * (-z[c] + (1 - z[c]) * p - (z[c] + PSI) * ts);
                assertEquals(next, zNew[c], TOL, "V" + (area + 1) + " z at " + c);
            }
        }
    }

    @Test
    void layer23InterneuronsEq21BothAreas() {
        for (int area = 0; area < 2; area++) {
            boolean v1 = area == 0;
            double[] z = v1 ? z1 : z2, s = v1 ? s1 : s2, sNew = v1 ? eq.v1.s : eq.v2.s;
            var fz = fz(z);
            for (int k = 0; k < K; k++) for (int i = 0; i < ROWS; i++) for (int j = 0; j < COLS; j++) {
                int c = k * N + i * COLS + j;
                double hf = conv(h(v1, k), fz, k, i, j);
                double ts = 0;
                for (int r = 0; r < K; r++) ts += T_MINUS[r][k] * s[r * N + i * COLS + j]; // r the source orientation
                double next = s[c] + DT * DELTA_S * (-s[c] + hf + A_INHIB * att(i, j) - s[c] * ts);
                assertEquals(next, sNew[c], TOL, "V" + (area + 1) + " s at " + c);
            }
        }
    }

    @Test
    void simpleAndComplexCellsEqs8To12FromTheNewV() {
        double dl = SIGMA2 / 2, s2v = SIGMA2 * SIGMA2, norm = 1 / (2 * Math.PI * s2v);
        for (int k = 0; k < K; k++) for (int i = 0; i < ROWS; i++) for (int j = 0; j < COLS; j++) {
            double cSum = 0;
            for (int kk : new int[] {k, k + K}) { // eq 12: C_ijk = S_ijk + S_ij(k+K)
                double th = Math.PI * kk / K, rr = 0, ll = 0;
                for (int p = 0; p < ROWS; p++) for (int q = 0; q < COLS; q++) {
                    int dy = p - i, dx = q - j; // source minus target; eq 10's (i, j) is (column, row)
                    if (Math.abs(dy) > 3 || Math.abs(dx) > 3) continue;
                    double g1 = norm * Math.exp(-(Math.pow(dx + dl * Math.cos(th), 2) + Math.pow(dy + dl * Math.sin(th), 2)) / (2 * s2v));
                    double g2 = norm * Math.exp(-(Math.pow(dx - dl * Math.cos(th), 2) + Math.pow(dy - dl * Math.sin(th), 2)) / (2 * s2v));
                    double d = g1 - g2;
                    double on = Math.max(eq.vPlus[p * COLS + q], 0) - Math.max(eq.vMinus[p * COLS + q], 0);
                    rr += Math.max(d, 0) * on; // eq 8
                    ll += Math.max(-d, 0) * -on; // eq 9
                }
                cSum += GAMMA * Math.max(rr + ll - Math.abs(rr - ll), 0); // eq 11
            }
            assertEquals(cSum, eq.v1.c[k * N + i * COLS + j], TOL, "C at " + k + "," + i + "," + j);
        }
    }

    @Test
    void equilibriaEqs15_18_22_23FromTheNewValues() {
        var a = eq.v1;
        var b = eq.v2;
        for (int k = 0; k < K; k++) for (int i = 0; i < ROWS; i++) for (int j = 0; j < COLS; j++) {
            int c = k * N + i * COLS + j;
            double at = att(i, j);
            double p22 = V12_6 * bigF(a.z[c]) + PHI * bigF(b.z[c]) + at; // eq 22
            double x2e = p22 / (1 + p22);
            assertEquals(x2e, b.x[c], TOL, "V2 x at " + c);
            double p15 = ALPHA * a.c[c] + PHI * bigF(a.z[c]) + V21 * x2e + at; // eq 15
            double x1e = p15 / (1 + p15);
            assertEquals(x1e, a.x[c], TOL, "V1 x at " + c);
            double p23 = V12_4 * bigF(a.z[c]) + ETA_PLUS * x2e, q23 = f(sumW("w-plus", b.m, k, i, j)); // eq 23
            assertEquals((p23 - q23) / (1 + p23 + q23), b.y[c], TOL, "V2 y at " + c);
            double p18 = a.c[c] + ETA_PLUS * x1e, q18 = f(sumW("w-plus", a.m, k, i, j)); // eq 18
            assertEquals((p18 - q18) / (1 + p18 + q18), a.y[c], TOL, "V1 y at " + c);
        }
    }

    /** lambda per population, the coefficient-frozen self-rate at the state of t, its maximum over cells times dt. */
    @Test
    void lambdaPerPopulationFromTheSeededState() {
        double lv = 0, lm = 0, lz = 0, ls = 0;
        for (int i = 0; i < ROWS; i++) for (int j = 0; j < COLS; j++) {
            int c = i * COLS + j;
            double a = C1 * (x1[c] + x1[N + c]), bb = 0;
            for (int p = 0; p < ROWS; p++) for (int q = 0; q < COLS; q++) {
                if (Math.abs(p - i) <= 4 && Math.abs(q - j) <= 4) bb += gauss(SIGMA1, p - i, q - j) * (x1[p * COLS + q] + x1[N + p * COLS + q]);
            }
            bb *= C2;
            for (double u : new double[] {eq.uPlus[c], eq.uMinus[c]}) lv = Math.max(lv, DELTA_V * (1 + Math.max(u, 0) * (1 + a) + bb));
        }
        for (int area = 0; area < 2; area++) {
            boolean v1 = area == 0;
            double[] m = v1 ? m1 : m2, z = v1 ? z1 : z2, y = v1 ? y1 : y2, s = v1 ? s1 : s2;
            double tScale = v1 ? 1 : T_PLUS_V2_SCALE;
            var fz = fz(z);
            for (int k = 0; k < K; k++) for (int i = 0; i < ROWS; i++) for (int j = 0; j < COLS; j++) {
                int c = k * N + i * COLS + j;
                lm = Math.max(lm, DELTA_M * (1 + f(sumW("w-minus", m, k, i, j))));
                double tp = 0, tm = 0;
                for (int r = 0; r < K; r++) {
                    tp += tScale * T_PLUS[r][k] * s[r * N + i * COLS + j];
                    tm += T_MINUS[r][k] * s[r * N + i * COLS + j];
                }
                double p = LAMBDA * Math.max(y[c], 0) + conv(h(v1, k), fz, k, i, j) + A_EXCIT * att(i, j);
                lz = Math.max(lz, DELTA_Z * (1 + p + tp));
                ls = Math.max(ls, DELTA_S * (1 + tm));
            }
        }
        double[] want = {lv * DT, lm * DT, lz * DT, ls * DT};
        for (var pop : Pop.values()) assertEquals(want[pop.ordinal()], eq.maxLambdaDt[pop.ordinal()], TOL, pop.name());
    }
}
