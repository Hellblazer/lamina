// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.kernel.Signal;
import com.hellblazer.lamina.cortical.layer.RateCheck;

import java.util.Objects;

/**
 * The instar law (kit record K60): KG14 eq 12 (Kazerounian &amp; Grossberg 2014, p. 12) and G08 eq 6 (Grossberg &amp;
 * Pearson 2008, p. 98) have one form,
 *
 * <pre>
 *   dW_ij/dt = a g(C_j) [(1 - W_ij) d x_i - h W_ij sum_{k != i} x_k]
 * </pre>
 *
 * with {@code g} the gate signal of the chunk's activity (KG14's f, eq 9, and G08's f2, eq 7, are Hill signals),
 * {@code x} the item activities of the lower slab, and the sum over every item {@code k != i} of the slab, as printed
 * (KG14 eq 12, whose equilibrium eq 13 is {@code x_i / sum_k x_k}; G08 eq 6). It is not restricted to the chunk's own
 * taps: an active item outside the chunk still lowers W_ij (owner decision 2026-12-09, replacing RDR-099 OR-3's
 * own-items sum). KG14 uses {@code a = 0.001} (section 7.2, p. 15) with implicit {@code d = h = 1} in eq 12.
 * G08 eq 6 uses {@code a = d = 1, h = 2}. The constants are description data. The items are the first
 * {@code w.cols()} cells at {@code itemAt} of the lower
 * slab.
 *
 * <p>The weights are the {@link SparseRows} the circuit's weighted sum reads. {@code SparseRows.value} is hi, the float
 * the kernel reads; {@code lo} is a second float array of the same layout. In {@link Precision#COMPENSATED} mode each
 * increment is Kahan's add, {@code y = inc - lo; t = hi + y; lo = (t - hi) - y; hi = t}, so the exact value is
 * {@code hi - lo}. In {@link Precision#PLAIN_FP32} mode it is {@code hi += inc} and lo stays 0. Readers outside the
 * step (controls, d_j, records) read {@link #exact}; the increment itself reads hi, since lo is at most half an ulp
 * of hi and the increment's own rounding is of that order. The step allocates nothing: the all-items sum is one total
 * per step, and {@code sum_{k != i} x_k} is that total minus {@code x_i}.
 *
 * <p>The gate (kit record K61, RDR-104) is any {@link Signal}: {@code u = rectified(c, gamma, lowerBound)}, then
 * {@code g = u} when the exponent n is 0 and {@code g = hill(u, n, h2)} when n is 1 or more. The printed instar laws
 * gated by a threshold-linear signal that this law then hosts are the navigation laws' eqs 8 (one law per scale) and 13
 * (RDR-104 Gap 1). At n = 0 {@link Kernels#hill} is never called and {@code h2} is ignored by the update: {@code Signal} admits n =
 * 0 with h2 above 0, and the gate is u either way. An unrectified gate ({@code rectify} false) is negative below threshold, and the weight
 * then moves away from its equilibrium, as the printed law does. A linear gate does not saturate: one step multiplies
 * the distance of tap i from its equilibrium {@code d x_i / (d x_i + h (T - x_i))} by
 * {@code 1 - dt a g (d x_i + h (T - x_i))}, with T the sum of every item; the approach is monotone while that factor is
 * in [0, 1) and diverges when it is below -1. A circuit that uses the linear gate states its largest gate and this
 * bound in its own RDR. The optional {@link RateCheck} checks the one-sided Euler bound and requires finite rates,
 * increments and resulting weights for each active tap.
 *
 * <p>The compensated add is correct only if the compiler keeps {@code (t - hi) - y}: Java evaluates float
 * arithmetic strictly and does not reassociate. A back end that does (fast-math) must compile this add without
 * reassociation, and the sub-half-ulp test in {@code InstarLawTest} must keep passing (K60).
 *
 * <p>Offsets are cell offsets into the lower and upper slab; with batch 1 (the only batch a law is allowed) a cell is
 * one float.
 */
public final class InstarLaw implements LearningLaw {

    private final float a;
    private final float d;
    private final float h;
    private final float gamma;
    private final float lowerBound;
    private final float h2;
    private final int n;
    private final boolean linearGate;
    private final int items;
    private final int gateAt;
    private final int itemAt;
    private final SparseRows w;
    private final int[] start;
    private final int[] column;
    private final float[] hi;
    private final float[] lo;
    private final Precision mode;
    private final boolean compensated;

    /**
     * @param a      rate (KG14 section 7.2, p. 15: 0.001; G08 eq 6: 1)
     * @param d      item gain (1; 1)
     * @param h      competition gain (1; 2)
     * @param gate   the gate signal of the chunk activity: threshold-linear, identity (n = 0) or Hill (n 1 or more)
     * @param gateAt cell offset of the chunk activities in the upper slab (C or c)
     * @param itemAt cell offset of the item activities in the lower slab (X or x)
     * @param w      the weights, target chunk j's taps over item columns; the law writes {@code w.value()} in place
     * @param wLo    the compensation array, one float per tap
     * @param mode   COMPENSATED or PLAIN_FP32
     */
    public InstarLaw(float a, float d, float h, Signal gate, int gateAt, int itemAt, SparseRows w, float[] wLo,
                     Precision mode) {
        Objects.requireNonNull(gate, "gate");
        Objects.requireNonNull(w, "w");
        Objects.requireNonNull(wLo, "wLo");
        Objects.requireNonNull(mode, "mode");
        if (!Float.isFinite(a) || !Float.isFinite(d) || !Float.isFinite(h)) {
            throw new IllegalArgumentException("a " + a + ", d " + d + ", h " + h);
        }
        if (wLo.length != w.value().length) {
            throw new IllegalArgumentException("wLo " + wLo.length + " != taps " + w.value().length);
        }
        if (gateAt < 0 || itemAt < 0) {
            throw new IllegalArgumentException("offsets " + gateAt + ", " + itemAt);
        }
        this.a = a;
        this.d = d;
        this.h = h;
        this.gamma = gate.gamma();
        this.lowerBound = gate.lowerBound();
        this.h2 = gate.h2();
        this.n = gate.n();
        this.linearGate = n == 0;
        this.items = w.cols();
        this.gateAt = gateAt;
        this.itemAt = itemAt;
        this.w = w;
        this.start = w.start();
        this.column = w.column();
        this.hi = w.value();
        this.lo = wLo;
        this.mode = mode;
        this.compensated = mode == Precision.COMPENSATED;
    }

    public SparseRows weights() { return w; }

    public Precision mode() { return mode; }

    @Override
    public Checkpoint newCheckpoint() {
        return Checkpoint.forWeights(hi, lo);
    }

    @Override
    public void update(float[] lowerCur, float[] upperCur, float dt) {
        float total = 0f; // sum over every item of the slab, once per step; sum_{k != i} x_k is total - x_i
        for (int i = 0; i < items; i++) {
            total += lowerCur[itemAt + i];
        }
        if (RateCheck.ON) {
            checkRates(lowerCur, upperCur, dt, total);
        }
        for (int j = 0; j < w.rows(); j++) {
            float g = gate(upperCur[gateAt + j]);
            if (g == 0f) {
                continue; // a shut gate adds exactly 0: leave hi and lo as they are
            }
            float scale = dt * a * g;
            int from = start[j], to = start[j + 1];
            for (int p = from; p < to; p++) {
                float x = lowerCur[itemAt + column[p]];
                float wp = hi[p];
                float inc = scale * (d * x * (1f - wp) - h * wp * (total - x));
                if (compensated) {
                    float y = inc - lo[p];
                    float t = hi[p] + y;
                    lo[p] = (t - hi[p]) - y;
                    hi[p] = t;
                } else {
                    hi[p] = wp + inc;
                }
            }
        }
    }

    private float gate(float activity) {
        float u = Kernels.rectified(activity, gamma, lowerBound);
        return linearGate ? u : Kernels.hill(u, n, h2);
    }

    // Preflight the whole slab so a rejected tap leaves both weights and compensation intact.
    private void checkRates(float[] lowerCur, float[] upperCur, float dt, float total) {
        for (int j = 0; j < w.rows(); j++) {
            float g = gate(upperCur[gateAt + j]);
            if (g == 0f) {
                continue;
            }
            float gain = a * g;
            // The float increment evaluates dt * a first, which can overflow even when gain and dt * lambda are finite.
            float scale = dt * a * g;
            for (int p = start[j]; p < start[j + 1]; p++) {
                float x = lowerCur[itemAt + column[p]];
                float wp = hi[p];
                float others = total - x;
                float rhs = d * x * (1f - wp) - h * wp * others;
                float rate = gain * rhs;
                float lambda = gain * (d * x + h * others);
                RateCheck.check(rate, lambda, dt, 0f, gateAt, j, p);

                float inc = scale * rhs;
                float y = compensated ? inc - lo[p] : inc;
                float nextHi = wp + y;
                float nextLo = compensated ? (nextHi - wp) - y : 0f;
                if (!Float.isFinite(inc) || !Float.isFinite(nextHi) || !Float.isFinite(nextLo)) {
                    throw new IllegalStateException("Instar Euler step: nonfinite increment " + inc + ", hi " + nextHi
                                                    + ", lo " + nextLo + " at gate offset " + gateAt
                                                    + " row " + j + " tap " + p);
                }
            }
        }
    }

    /** The exact value of tap p, {@code hi - lo}, as a double: a readout, not state. */
    public double exact(int p) {
        return (double) hi[p] - (double) lo[p];
    }

    /** The compensation of tap p, the second float of the pair: a readout, not state. */
    public float lo(int p) {
        return lo[p];
    }

    /**
     * The frozen copy of the weights for a checkpoint: {@code out[p] = float(hi - lo)}, the float nearest the exact
     * value. It is hi itself except where the exact value sits across a binade edge from hi (hi a power of two with lo
     * pushing below it) or exactly half an ulp from it.
     */
    public void frozen(float[] out) {
        if (out.length != hi.length) {
            throw new IllegalArgumentException("out " + out.length + " != taps " + hi.length);
        }
        for (int p = 0; p < hi.length; p++) {
            out[p] = hi[p] - lo[p];
        }
    }
}
