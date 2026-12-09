// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import java.util.Locale;

import static com.hellblazer.lamina.cortical.pathway.InstarLawTest.C_HALF;
import static com.hellblazer.lamina.cortical.pathway.InstarLawTest.F_KG14;
import static com.hellblazer.lamina.cortical.pathway.InstarLawTest.rows;

/**
 * K60 precision figures (RDR-099 carry items 1 and 3; lamina-fs7.6): the production {@link InstarLaw} on eq 12
 * (alpha .001, d = h = 1, f = .5) at the scale of spike 2: pinned item activities that give per-step increments of 7e-10
 * to 1.5e-9 on weights of .20 to .57, dt = 2^-8, 1.6e6 steps (the KG14 span, 410 trials of about 4,400 steps, is of this
 * order). Three arms from the same floats: COMPENSATED, PLAIN_FP32, and a double reference that integrates the same
 * law from the same float start, constants and items, so the figures isolate the arithmetic of the weight.
 *
 * <p>Run: {@code java -cp <test classpath> com.hellblazer.lamina.cortical.pathway.LawPrecisionFigures > precision.out}.
 */
public final class LawPrecisionFigures {

    static final int STEPS = 1_600_000;
    static final float DT = 1f / 256;
    static final float ALPHA = .001f;
    // chunks of two, two and three items: start weights, and the per-item residual r_i = x_i - W_i S that sets the increment
    static final double[][] W0 = {{.20, .57}, {.30, .45}, {.25, .35, .27}};
    static final double[][] R = {{3.7e-4, 7.5e-4}, {5.0e-4, 6.0e-4}, {4.0e-4, 5.5e-4, 7.0e-4}};

    private LawPrecisionFigures() {}

    public static void main(String[] args) {
        int nItems = 7, taps = 7;
        int[][] items = {{0, 1}, {2, 3}, {4, 5, 6}};
        float[] x = new float[nItems];
        float[][] w = new float[3][];
        for (int j = 0, i = 0; j < 3; j++) {
            double sw = 0, sr = 0;
            for (int q = 0; q < W0[j].length; q++) {
                sw += W0[j][q];
                sr += R[j][q];
            }
            double s = sr / (1 - sw);
            w[j] = new float[W0[j].length];
            for (int q = 0; q < W0[j].length; q++, i++) {
                x[i] = (float) (W0[j][q] * s + R[j][q]);
                w[j][q] = (float) W0[j][q];
            }
        }
        var comp = rows(nItems, items, w);
        var plain = rows(nItems, items, new float[][] {w[0].clone(), w[1].clone(), w[2].clone()});
        float[] lo = new float[taps], loPlain = new float[taps];
        var lawC = new InstarLaw(ALPHA, 1f, 1f, F_KG14, 0, 0, comp, lo, Precision.COMPENSATED);
        var lawP = new InstarLaw(ALPHA, 1f, 1f, F_KG14, 0, 0, plain, loPlain, Precision.PLAIN_FP32);
        float[] start = comp.value().clone();
        float[] c = {C_HALF, C_HALF, C_HALF};
        double[] ref = new double[taps];
        for (int p = 0; p < taps; p++) ref[p] = start[p];
        double scale = (double) DT * ALPHA * .5;
        double firstMin = Double.MAX_VALUE, firstMax = 0, lastMin = Double.MAX_VALUE, lastMax = 0;
        double[] inc = new double[taps];
        for (int n = 0; n < STEPS; n++) {
            lawC.update(x, c, DT);
            lawP.update(x, c, DT);
            for (int j = 0, p = 0; j < 3; j++) {
                double sum = 0;
                for (int i : items[j]) sum += x[i];
                for (int i : items[j]) {
                    inc[p] = scale * (x[i] * (1 - ref[p]) - ref[p] * (sum - x[i]));
                    p++;
                }
            }
            if (n == 0 || n == STEPS - 1) {
                for (double v : inc) {
                    double a = Math.abs(v);
                    if (n == 0) { firstMin = Math.min(firstMin, a); firstMax = Math.max(firstMax, a); }
                    else { lastMin = Math.min(lastMin, a); lastMax = Math.max(lastMax, a); }
                }
            }
            for (int p = 0; p < taps; p++) ref[p] += inc[p];
        }
        var out = new StringBuilder();
        out.append(String.format(Locale.ROOT,
            "K60 precision figures: InstarLaw, eq 12 (alpha .001, d = h = 1, f = .5), dt 2^-8, %d steps, %d weights%n", STEPS, taps));
        out.append(String.format(Locale.ROOT, "per-step |increment|: first step %.3e to %.3e, last step %.3e to %.3e%n",
                                 firstMin, firstMax, lastMin, lastMax));
        out.append(String.format(Locale.ROOT, "half an FP32 ulp at the start weights: %.3e (.20) to %.3e (.57)%n",
                                 Math.ulp(.20f) / 2, Math.ulp(.57f) / 2));
        out.append(String.format("%-4s %-9s %-9s %-11s %-11s %-11s %-11s %-11s %-12s %-12s%n", "tap", "W(0)", "float", "double move",
                                 "|(hi-lo)-d|", "|hi-d|", "|lo|", "plain move", "|plain-d|", "float-W0"));
        double maxExact = 0, maxHi = 0, minLo = Double.MAX_VALUE, maxLo = 0, maxPlainMove = 0, maxPlainErr = 0;
        int frozenDiffers = 0;
        float[] frozen = new float[taps];
        lawC.frozen(frozen);
        for (int j = 0, p = 0; j < 3; j++) {
            for (int q = 0; q < W0[j].length; q++, p++) {
                double exactErr = Math.abs(lawC.exact(p) - ref[p]);
                double hiErr = Math.abs((double) comp.value()[p] - ref[p]);
                double loAbs = Math.abs(lo[p]);
                double plainMove = (double) plain.value()[p] - start[p]; // net of the float32 start offset
                double plainErr = Math.abs((double) plain.value()[p] - ref[p]);
                maxExact = Math.max(maxExact, exactErr);
                maxHi = Math.max(maxHi, hiErr);
                minLo = Math.min(minLo, loAbs);
                maxLo = Math.max(maxLo, loAbs);
                maxPlainMove = Math.max(maxPlainMove, Math.abs(plainMove));
                maxPlainErr = Math.max(maxPlainErr, plainErr);
                if (frozen[p] != comp.value()[p]) frozenDiffers++;
                out.append(String.format(Locale.ROOT, "%-4d %-9.2f %-9.7f %-11.4e %-11.3e %-11.3e %-11.3e %-11.3e %-12.3e %-12.3e%n", p,
                                         W0[j][q], start[p], ref[p] - start[p], exactErr, hiErr, loAbs, plainMove, plainErr,
                                         start[p] - W0[j][q]));
            }
        }
        out.append(String.format(Locale.ROOT, "max |(hi - lo) - double|        %.3e%n", maxExact));
        out.append(String.format(Locale.ROOT, "max |hi - double| (hi alone)     %.3e%n", maxHi));
        out.append(String.format(Locale.ROOT, "|lo| (the error of reading hi)   %.3e to %.3e%n", minLo, maxLo));
        out.append(String.format(Locale.ROOT, "plain FP32 movement net of the float32 start offset: max |hi - start| %.3e%n", maxPlainMove));
        out.append(String.format(Locale.ROOT, "plain FP32 against double: max |hi - double| %.3e (the movement it lost)%n", maxPlainErr));
        out.append(String.format(Locale.ROOT, "frozen copy float(hi - lo) differs from hi at %d of %d taps%n", frozenDiffers, taps));
        // the unit test's scenario: one tap, no cancellation in the increment, closed-form reference; isolates the add
        var one = new InstarLawTest.SubUlp(Precision.COMPENSATED);
        one.run();
        double ref1 = InstarLawTest.SubUlp.reference();
        out.append(String.format(Locale.ROOT,
            "one-tap scenario of InstarLawTest (%d steps, increment 9.6e-10 on W .3, no cancellation): |(hi - lo) - closed form| %.3e, "
            + "|hi - closed form| %.3e, |lo| %.3e, movement %.3e%n", InstarLawTest.STEPS, Math.abs(one.law.exact(0) - ref1),
            Math.abs((double) one.w.value()[0] - ref1), Math.abs(one.lo[0]), ref1 - InstarLawTest.W_START));
        System.out.print(out);
    }
}
