// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.kernel.Signal;
import com.hellblazer.lamina.cortical.layer.RateCheck;

/**
 * The {@link Habituated} gates a layer updates, flattened into primitive arrays. The unchecked update takes
 * one pass over the gates. A gate's signal is {@code max(w - gamma, lo)} (identity or threshold-linear), so a
 * rectified and an unrectified gate differ only in the number {@code lo}; a Hill signal on a gate is refused
 * at construction (no gate in the circuit has one).
 */
public final class GateSet {

    private final float[] eps, lambda, mu, gamma, lo;
    private final int[] gate, buf, off;

    public GateSet(Habituated... gates) {
        int n = gates.length;
        eps = new float[n]; lambda = new float[n]; mu = new float[n]; gamma = new float[n]; lo = new float[n];
        gate = new int[n]; buf = new int[n]; off = new int[n];
        for (int t = 0; t < n; t++) {
            Habituated h = gates[t];
            Signal s = h.signal();
            if (s.n() != 0) {
                throw new IllegalArgumentException("a gate's signal must be linear or threshold-linear, not Hill n="
                                                   + s.n());
            }
            eps[t] = h.eps(); lambda[t] = h.lambda(); mu[t] = h.mu(); gamma[t] = s.gamma(); lo[t] = s.lowerBound();
            gate[t] = h.gate(); buf[t] = h.source().buffer(); off[t] = h.source().offset();
        }
    }

    /**
     * Euler update of every gate at cell i, member b ({@code base = i * batch + b}).
     * Reads the source snapshot in {@code table} and writes into the separate destination {@code next}.
     */
    public void update(float[][] table, float[] next, int base, float dt) {
        float[] cur = table[Source.CUR];
        if (RateCheck.ON) {
            checkSteps(table, cur, base, dt);
        }
        for (int t = 0; t < gate.length; t++) {
            int k = gate[t] + base;
            float z = cur[k];
            float s = Kernels.rectified(table[buf[t]][off[t] + base], gamma[t], lo[t]);
            next[k] = z + dt * Kernels.habituativeRate(z, s, eps[t], lambda[t], mu[t]);
        }
    }

    private void checkSteps(float[][] table, float[] cur, int base, float dt) {
        for (int t = 0; t < gate.length; t++) {
            int k = gate[t] + base;
            float z = cur[k];
            float[] source = table[buf[t]];
            float s = Kernels.rectified(source[off[t] + base], gamma[t], lo[t]);
            float rate = Kernels.habituativeRate(z, s, eps[t], lambda[t], mu[t]);
            float decay = eps[t] + (lambda[t] * s + mu[t] * s * s);
            if (source == cur && off[t] == gate[t]) {
                // A self-signal also varies with z. At the rectification kink use the larger one-sided decay.
                if (s > lo[t]) {
                    decay += z * (lambda[t] + 2f * (mu[t] * s)); // engineering: derivative of mu s^2
                } else if (z - gamma[t] == lo[t]) {
                    decay += Math.max(0f, z * lambda[t]);
                }
            }
            // GateSet receives a flattened cell/member index; this scalar gate has no shunting increment cap.
            RateCheck.check(rate, decay, dt, 0f, gate[t], base, 0);
            float nextGate = z + dt * rate;
            if (!Float.isFinite(nextGate)) {
                throw new IllegalStateException("Euler step: nonfinite gate value " + nextGate + " at offset "
                                                + gate[t] + " flattened cell/member " + base);
            }
        }
    }
}
