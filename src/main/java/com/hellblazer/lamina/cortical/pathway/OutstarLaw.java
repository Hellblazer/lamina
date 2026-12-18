// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.kernel.Signal;
import com.hellblazer.lamina.cortical.layer.RateCheck;

import java.util.Objects;

/**
 * The outstar law (kit record K60): G08 eq 8 (Grossberg &amp; Pearson 2008, p. 98),
 *
 * <pre>
 *   dM_ji/dt = a2 g(C_j) [Y_i - M_ji]
 * </pre>
 *
 * with {@code g} the chunk's gate signal (G08's f2, eq 7, is a Hill signal), {@code Y} the copy activities of the lower
 * slab, and {@code M} a dense array, row-major [chunk j][item i] or, when {@code itemMajor}, [item i][chunk j] (the
 * layout of a {@link SparseRows} by target item, which is how a circuit's top-down sum reads M). Precision modes and
 * the exact readout are as for {@link InstarLaw}: hi is {@code m}, the array the circuit reads; {@code mLo} the
 * compensation; the exact value is {@code hi - lo}.
 *
 * <p>The gate (kit record K61, RDR-104) is any {@link Signal}: {@code u = rectified(c, gamma, lowerBound)}, then
 * {@code g = u} when the exponent n is 0 and {@code g = hill(u, n, h2)} when n is 1 or more. The printed outstar laws
 * gated by a threshold-linear signal (RDR-104 Gap 1) are MOTIVATOR eq 6, which this law then hosts, and eq 7, a printed
 * instar whose update this law carries with T_k as the gate, S_j as the target and a2 = 1 / eps (the mapping is
 * inferred; RDR-104 Gap 1); Grossberg 1976 Part I eq 6 and
 * DIRECT eqs 14 and 21, once the circuit carries their computed target as a slab; and pARTSCAN eq 22, which also waits
 * on kit gap G12. At n = 0 {@link Kernels#hill} is never called and {@code h2} is ignored by the update: {@code Signal} admits n = 0
 * with h2 above 0, and the gate is u either way. An unrectified gate ({@code rectify} false) is negative below threshold, and M then moves
 * away from Y, as the printed law does. A linear gate does not saturate: one step multiplies {@code M - Y} by
 * {@code 1 - dt a2 g}; the approach is monotone while that factor is in [0, 1) and diverges when it is below -1, that
 * is when {@code dt a2 g} is above 2. A circuit that uses the linear gate states its largest gate and this bound in its
 * own RDR. The optional {@link RateCheck} checks the one-sided Euler bound and requires finite rates, increments
 * and resulting weights for each active entry.
 */
public final class OutstarLaw implements LearningLaw {

    private final float a2;
    private final float gamma;
    private final float lowerBound;
    private final float h2;
    private final int n;
    private final boolean linearGate;
    private final int gateAt;
    private final int yAt;
    private final int rows;
    private final int cols;
    private final int rowStride;
    private final int colStride;
    private final float[] hi;
    private final float[] lo;
    private final Precision mode;
    private final boolean compensated;

    /**
     * @param a2     rate (eq 8: 1, RDR-099 OR-5)
     * @param gate   the gate signal of the chunk activity: threshold-linear, identity (n = 0) or Hill (n 1 or more)
     * @param gateAt cell offset of the chunk activities in the upper slab
     * @param yAt    cell offset of the copy activities Y in the lower slab
     * @param rows   chunks
     * @param cols   items
     * @param m      M, {@code rows * cols} floats, written in place
     * @param mLo    the compensation array, the same layout
     * @param mode   COMPENSATED or PLAIN_FP32
     */
    public OutstarLaw(float a2, Signal gate, int gateAt, int yAt, int rows, int cols, float[] m, float[] mLo,
                      Precision mode) {
        this(a2, gate, gateAt, yAt, rows, cols, m, mLo, mode, false);
    }

    /**
     * @param itemMajor M is laid out {@code [item][chunk]}, entry {@code i * rows + j}, instead of {@code [chunk][item]}
     */
    public OutstarLaw(float a2, Signal gate, int gateAt, int yAt, int rows, int cols, float[] m, float[] mLo,
                      Precision mode, boolean itemMajor) {
        Objects.requireNonNull(gate, "gate");
        Objects.requireNonNull(m, "m");
        Objects.requireNonNull(mLo, "mLo");
        Objects.requireNonNull(mode, "mode");
        if (!Float.isFinite(a2)) {
            throw new IllegalArgumentException("a2 " + a2);
        }
        if (rows < 0 || cols < 0 || m.length != rows * cols || mLo.length != m.length) {
            throw new IllegalArgumentException("M " + m.length + " and mLo " + mLo.length + " != " + rows + " x " + cols);
        }
        if (gateAt < 0 || yAt < 0) {
            throw new IllegalArgumentException("offsets " + gateAt + ", " + yAt);
        }
        this.a2 = a2;
        this.gamma = gate.gamma();
        this.lowerBound = gate.lowerBound();
        this.h2 = gate.h2();
        this.n = gate.n();
        this.linearGate = n == 0;
        this.gateAt = gateAt;
        this.yAt = yAt;
        this.rows = rows;
        this.cols = cols;
        this.rowStride = itemMajor ? 1 : cols;
        this.colStride = itemMajor ? rows : 1;
        this.hi = m;
        this.lo = mLo;
        this.mode = mode;
        this.compensated = mode == Precision.COMPENSATED;
    }

    public Precision mode() { return mode; }

    @Override
    public Checkpoint newCheckpoint() {
        return Checkpoint.forWeights(hi, lo);
    }

    @Override
    public void update(float[] lowerCur, float[] upperCur, float dt) {
        if (RateCheck.ON) {
            checkRates(lowerCur, upperCur, dt);
        }
        for (int j = 0; j < rows; j++) {
            float g = gate(upperCur[gateAt + j]);
            if (g == 0f) {
                continue; // a shut gate adds exactly 0: leave hi and lo as they are
            }
            float scale = dt * a2 * g;
            int row = j * rowStride;
            for (int i = 0; i < cols; i++) {
                int p = row + i * colStride;
                float inc = scale * (lowerCur[yAt + i] - hi[p]);
                if (compensated) {
                    float y = inc - lo[p];
                    float t = hi[p] + y;
                    lo[p] = (t - hi[p]) - y;
                    hi[p] = t;
                } else {
                    hi[p] += inc;
                }
            }
        }
    }

    private float gate(float activity) {
        float u = Kernels.rectified(activity, gamma, lowerBound);
        return linearGate ? u : Kernels.hill(u, n, h2);
    }

    // Preflight the whole slab so a rejected entry leaves both weights and compensation intact.
    private void checkRates(float[] lowerCur, float[] upperCur, float dt) {
        for (int j = 0; j < rows; j++) {
            float g = gate(upperCur[gateAt + j]);
            if (g == 0f) {
                continue;
            }
            float lambda = a2 * g;
            // The float increment evaluates dt * a2 first, which can overflow even when lambda and dt * lambda are finite.
            float scale = dt * a2 * g;
            int row = j * rowStride;
            for (int i = 0; i < cols; i++) {
                int p = row + i * colStride;
                float wp = hi[p];
                float rhs = lowerCur[yAt + i] - wp;
                float rate = lambda * rhs;
                RateCheck.check(rate, lambda, dt, 0f, gateAt, j, i);

                float inc = scale * rhs;
                float y = compensated ? inc - lo[p] : inc;
                float nextHi = wp + y;
                float nextLo = compensated ? (nextHi - wp) - y : 0f;
                if (!Float.isFinite(inc) || !Float.isFinite(nextHi) || !Float.isFinite(nextLo)) {
                    throw new IllegalStateException("Outstar Euler step: nonfinite increment " + inc + ", hi " + nextHi
                                                    + ", lo " + nextLo + " at gate offset " + gateAt
                                                    + " row " + j + " column " + i);
                }
            }
        }
    }

    /** The exact value of entry p (in the layout of {@code m}), {@code hi - lo}, as a double: a readout, not state. */
    public double exact(int p) {
        return (double) hi[p] - (double) lo[p];
    }

    /** The compensation of entry p: a readout of the second float of the pair. */
    public float lo(int p) {
        return lo[p];
    }

    /** The frozen copy of M for a checkpoint: {@code out[p] = float(hi - lo)}, the float nearest the exact value. */
    public void frozen(float[] out) {
        if (out.length != hi.length) {
            throw new IllegalArgumentException("out " + out.length + " != entries " + hi.length);
        }
        for (int p = 0; p < hi.length; p++) {
            out[p] = hi[p] - lo[p];
        }
    }
}
