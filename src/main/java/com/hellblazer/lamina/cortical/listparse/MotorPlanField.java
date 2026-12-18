// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.listparse;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.layer.Layer;
import com.hellblazer.lamina.cortical.layer.RateCheck;
import com.hellblazer.lamina.cortical.pathway.Habituated;
import com.hellblazer.lamina.cortical.pathway.Source;

/**
 * The motor plan field F (Grossberg &amp; Pearson 2008, A.6, eq 9): a recurrent competitive field that holds the
 * motor plan as an activation gradient. This is the performance role of LIST PARSE: the cognitive working memory's
 * layer 6 gradient Y enters it through the volitional read-out gate, a selection from the plan selection field
 * inhibits the selected plan cell (inhibition of return), and the GO signal both boosts the recurrence and closes
 * the gate.
 *
 * <pre>
 *   2 dF_i/dt = -.1 F_i + (1 - F_i) [ (1+G) f3(F_i) + (1 - f4(G)) f5(Y_i) ]
 *               - F_i [ ior [S_i - .5]+ + iorTrace [T_i]+ + (1+G) sum_{k != i} f3(Q_k) + (1 - f4(G)) sum_{k != i} f5(Y_k) ]
 *   f3(Z) = Z^1.2 / (.8^1.2 + Z^1.2) (eq 10)   f4(Z) = Z^n / (.02^n + Z^n) (eq 11, printed n = 2)   f5(Z) = [Z - .165]+ (eq 12)
 * </pre>
 *
 * <p>Printed as written: the decay, the shunting form (a {@link Kernels#shuntRate} with ceiling 1 and floor 0, over
 * time scale 2), the recurrent {@code (1+G) f3(F_i)}, the gated thresholded input from layer 6, the off-surround
 * that balances the excitation, and {@code ior = 100} on {@code [S_i - .5]+}. The attentional boost E_i of eq 9 is
 * omitted: the paper uses it only in the monkey copying task (A.6). The two departures are in {@link MotorParams}:
 * the exponent of f4 and the extra inhibition of return {@code iorTrace [T_i]+}, both zero-effect at their printed
 * values (exponent 2, trace 0).
 *
 * <p>Layer 6 enters through the module's external input, {@code [item][batch]} from offset {@code yAt}; G is read in
 * the other area's slab at {@code gAt}; Q, S and T are this area's own variables at {@code qAt}, {@code sAt} and
 * {@code tAt}. Two passes per step, over scratch the layer owns: the per-cell signals and their sums over the
 * population, then the rates. No allocation after construction. One instance serves one circuit (the scratch is
 * the instance's).
 */
public final class MotorPlanField implements Layer {

    private final int offset;
    private final int cells;
    private final int qAt;
    private final int sAt;
    private final int tAt;
    private final int gAt;
    private final int yAt;
    private final MotorParams params;
    private final float f4H2;
    private final float[] f3q;
    private final float[] f5y;
    private final float[] sumF3q;
    private final float[] sumF5y;

    /**
     * @param offset slab offset of F (in floats: {@code cell offset * batch})
     * @param qAt    slab offset of Q in this area
     * @param sAt    slab offset of S in this area
     * @param tAt    slab offset of T in this area
     * @param gAt    slab offset of G in the other area
     * @param yAt    offset of layer 6's Y in the external input
     * @param batch  members per step; sizes the scratch
     */
    public MotorPlanField(int offset, int cells, int qAt, int sAt, int tAt, int gAt, int yAt, int batch,
                          MotorParams params) {
        this.offset = offset;
        this.cells = cells;
        this.qAt = qAt;
        this.sAt = sAt;
        this.tAt = tAt;
        this.gAt = gAt;
        this.yAt = yAt;
        this.params = params;
        this.f4H2 = params.f4H2();
        this.f3q = new float[cells * batch];
        this.f5y = new float[cells * batch];
        this.sumF3q = new float[batch];
        this.sumF5y = new float[batch];
    }

    /** Eq 10: {@code Z^1.2 / (.8^1.2 + Z^1.2)}, 0 for Z at or below 0. */
    static float f3(float z) {
        if (z <= 0f) {
            return 0f;
        }
        float zp = (float) Math.pow(z, MotorParams.F3_EXPONENT);
        return zp / (F3_H + zp);
    }

    /** Derivative of the rectified Hill signal, including the zero slope at the origin. */
    private static double f3Slope(float x) {
        if (x <= 0f) {
            return 0d;
        }
        double n = MotorParams.F3_EXPONENT;
        double xp = Math.pow(x, n);
        double denominator = F3_H + xp;
        return n * F3_H * (xp / x) / (denominator * denominator);
    }

    /** {@code .8^1.2}, from the printed half point and exponent. */
    private static final float F3_H = (float) Math.pow(MotorParams.F3_HALF, MotorParams.F3_EXPONENT);

    @Override public int offset() { return offset; }

    @Override public int cells() { return cells; }

    @Override public Habituated[] gates() { return new Habituated[0]; }

    @Override
    public void step(float[][] table, float[] next, int batch, float dt) {
        float[] cur = table[Source.CUR];
        float[] other = table[Source.OTHER_CUR];
        float[] y = table[Source.INPUT];
        java.util.Arrays.fill(sumF3q, 0f);
        java.util.Arrays.fill(sumF5y, 0f);
        for (int i = 0; i < cells; i++) {
            for (int b = 0; b < batch; b++) {
                int base = i * batch + b;
                float a = f3(cur[qAt + base]);
                float c = Kernels.rectified(y[yAt + base], MotorParams.F5_THRESHOLD, 0f);
                f3q[base] = a;
                f5y[base] = c;
                sumF3q[b] += a;
                sumF5y[b] += c;
            }
        }
        float decay = MotorParams.F_DECAY, scale = MotorParams.F_TIME_SCALE;
        float ior = params.iorGain(), trace = params.iorTraceGain();
        int n = params.gateExponent();
        for (int i = 0; i < cells; i++) {
            for (int b = 0; b < batch; b++) {
                int base = i * batch + b;
                float g = other[gAt + b];
                float onePlusG = 1f + g;
                float gate = MotorParams.gate(g, n, f4H2);
                float x = cur[offset + base];
                float p = onePlusG * f3(x) + gate * f5y[base];
                float q = ior * Kernels.rectified(cur[sAt + base], MotorParams.S_THRESHOLD, 0f)
                          + trace * Kernels.rectified(cur[tAt + base], 0f, 0f)
                          + onePlusG * (sumF3q[b] - f3q[base]) + gate * (sumF5y[b] - f5y[base]);
                float rate = Kernels.shuntRate(x, decay, 1f, 0f, 1f, p, q) / scale;
                if (RateCheck.ON) {
                    // The off-surround uses Q and Y. Only this cell's own f3(F) changes with x.
                    double headroom = 1d - x;
                    double selfExciteSlope = headroom * onePlusG * f3Slope(x);
                    float lambda = (float) ((decay + (double) p + q - selfExciteSlope) / scale);
                    RateCheck.check(rate, lambda, dt, 1f, offset, i, b);
                }
                next[offset + base] = x + dt * rate;
            }
        }
    }
}
