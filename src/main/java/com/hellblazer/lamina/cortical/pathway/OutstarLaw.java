// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.kernel.Signal;

import java.util.Objects;

/**
 * The outstar law (kit record K60): G08 eq 8 (Grossberg &amp; Pearson 2008, p. 98),
 *
 * <pre>
 *   dM_ji/dt = a2 g(C_j) [Y_i - M_ji]
 * </pre>
 *
 * with {@code g} the chunk's Hill signal (f2, eq 7), {@code Y} the copy activities of the lower slab, and {@code M} a
 * dense array, row-major [chunk j][item i] or, when {@code itemMajor}, [item i][chunk j] (the layout of a
 * {@link SparseRows} by target item, which is how a circuit's top-down sum reads M). Precision modes and the exact
 * readout are as for {@link InstarLaw}: hi is {@code m}, the array the circuit reads; {@code mLo} the compensation; the
 * exact value is {@code hi - lo}.
 */
public final class OutstarLaw implements LearningLaw {

    private final float a2;
    private final float gamma;
    private final float lowerBound;
    private final float h2;
    private final int n;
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
     * @param gate   the Hill signal of the chunk activity, exponent 1 or more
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
        if (gate.n() < 1) {
            throw new IllegalArgumentException("the gate needs a Hill exponent of 1 or more: " + gate.n());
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
    public void update(float[] lowerCur, float[] upperCur, float dt) {
        for (int j = 0; j < rows; j++) {
            float g = Kernels.hill(Kernels.rectified(upperCur[gateAt + j], gamma, lowerBound), n, h2);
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
