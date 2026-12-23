// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Hong and Grossberg (2004), Fig. A1A (p. 802): the shift of the retinal sensitivity curve S against log I, by eq A4
 * with h from 0 to 0.5 in steps of 0.1, at a mean luminance of 10^2 (Fig. A1 caption) and the Table 1 constants
 * (p. 800) with B_s = B_z / C_I. The curves come from {@link PhotoreceptorAdaptation} (A1 to A3) and
 * {@link HorizontalCellNetwork#modulate} (A4, A5). The figure is a plot with no printed values and was not digitised.
 * What is asserted is the closed form of the printed equations and the two properties the paper states for the panel:
 * the shifts are perfect when B_s = B_z / C_I (p. 801), and the shift accelerates at first and then decelerates
 * (p. 802).
 *
 * <p>The closed form is derived here and is not printed. With k = 1 + C_Ibar Ibar, A3 is s = B_z I / (k + C_I I), so
 * B_s - s = B_s k / (k + C_I I), and A4 becomes S = B_s I / (I + K(h)) with
 * K(h) = k (1 + B_h e^H B_s) / C_I and H from A5. The half-saturation K(h) is the only thing h changes, so on a log I
 * axis every curve is the h = 0 curve moved by log10(K(h) / K(0)).
 *
 * <p>Ibar of A2 is the mean of the loaded image, so the probe intensity sits in one cell and the other cells hold the
 * value that keeps the mean at 10^2. The display is a device of the test: A2 sees the image only through I and Ibar.
 */
class LightnessPrintedTargetsTest {

    static final LightnessParams P = LightnessParams.paper();
    static final float MEAN = 100f;           // Fig A1: mean luminance 10^2 (p. 802)
    static final int CELLS = 1001;            // the filler stays non-negative up to I = 1001 x 100
    static final float[] H_STEPS = {0f, 0.1f, 0.2f, 0.3f, 0.4f, 0.5f}; // Fig A1A (p. 802)
    static final float TOLERANCE = 1e-4f;     // relative; above the FP32 error of a 1001-term mean

    /** S of one cell at intensity {@code i}, mean {@link #MEAN}, horizontal-cell potential {@code h}: A1-A3 then A4, A5. */
    static float response(float i, float h) {
        var pr = new PhotoreceptorAdaptation(P, CELLS);
        float[] image = new float[CELLS];
        java.util.Arrays.fill(image, (MEAN * CELLS - i) / (CELLS - 1));
        image[0] = i;
        pr.load(image);
        assertEquals(MEAN, pr.mean(), MEAN * TOLERANCE, "Ibar");
        pr.settle();
        float[] s = new float[CELLS];
        pr.outerSegment(s);
        return new HorizontalCellNetwork(P.withEpsH(1), 2, 2).modulate(s[0], h);
    }

    /** The intensity at which the production curve for {@code h} passes B_s / 2, by bisection on log10 I. */
    static double halfSaturation(float h) {
        double lo = 0, hi = 5;
        for (int n = 0; n < 40; n++) {
            double mid = (lo + hi) / 2;
            if (response((float) Math.pow(10, mid), h) < P.bs() / 2) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        return Math.pow(10, (lo + hi) / 2);
    }

    /** K(h) of the class note, from A4, A5 and A3 in double. */
    static double analyticHalfSaturation(float h) {
        double hh = (double) h * h;
        double sigmoid = P.aH() * hh / ((double) P.bH() * P.bH() + hh); // A5
        double f = P.bh() * Math.exp(sigmoid);                          // A4
        return (1 + (double) P.ciBar() * MEAN) * (1 + f * P.bs()) / P.ci();
    }

    /** A1 to A5 at Table 1: every point of the six curves is the closed form B_s I / (I + K(h)). */
    @Test
    void theSixCurvesOfFigA1AAreTheClosedFormOfA1ToA5() {
        assertEquals(2.5f, P.bs(), 0f); // B_s = B_z / C_I = 500 / 200 (Table 1, p. 800)
        for (float h : H_STEPS) {
            double k = analyticHalfSaturation(h);
            for (int e = -2; e <= 10; e++) {
                float i = (float) Math.pow(10, e / 2.0); // 10^-1 to 10^5
                double want = P.bs() * i / (i + k);
                assertEquals(want, response(i, h), want * TOLERANCE, "h " + h + " I " + i);
            }
        }
    }

    /** "Perfect shifts" at B_s = B_z / C_I (p. 801): the curve for h is the h = 0 curve moved along log I. */
    @Test
    void eachCurveIsTheUnshadedCurveMovedAlongLogI() {
        double base = halfSaturation(0f);
        for (float h : H_STEPS) {
            double half = halfSaturation(h);
            for (double x : new double[] {-2, -1, -0.5, 0.5, 0.9}) { // log10 offsets from the half-saturation point
                float atBase = response((float) (base * Math.pow(10, x)), 0f);
                float atH = response((float) (half * Math.pow(10, x)), h);
                assertEquals(atBase, atH, 2 * TOLERANCE * atBase, "h " + h + " offset " + x);
            }
        }
    }

    /** Fig A1A (p. 802): the steps of 0.1 in h move the curve right, by more at first and by less afterwards. */
    @Test
    void theShiftAcceleratesThenDecelerates() {
        double base = halfSaturation(0f);
        double[] shift = new double[H_STEPS.length];
        for (int n = 0; n < H_STEPS.length; n++) {
            shift[n] = Math.log10(halfSaturation(H_STEPS[n]) / base);
            // the derived value: log10(K(h) / K(0))
            double want = Math.log10(analyticHalfSaturation(H_STEPS[n]) / analyticHalfSaturation(0f));
            assertEquals(want, shift[n], 1e-3, "shift at h " + H_STEPS[n]);
        }
        double[] step = new double[H_STEPS.length - 1];
        for (int n = 0; n < step.length; n++) {
            step[n] = shift[n + 1] - shift[n];
            assertTrue(step[n] > 0, "step " + n + " " + step[n]);
        }
        assertTrue(step[1] > step[0], "no initial acceleration: " + step[0] + " then " + step[1]);
        for (int n = 2; n < step.length; n++) {
            assertTrue(step[n] < step[n - 1], "no deceleration at step " + n + ": " + step[n - 1] + " then " + step[n]);
        }
    }
}
