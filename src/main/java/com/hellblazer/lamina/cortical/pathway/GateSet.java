// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.pathway;

import com.hellblazer.lamina.cortical.kernel.Kernels;
import com.hellblazer.lamina.cortical.kernel.Signal;

/**
 * The {@link Habituated} gates a layer updates, flattened into primitive arrays: one loop over the gates, no
 * test per gate. A gate's signal is {@code max(w - gamma, lo)} (identity or threshold-linear), so a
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

    /** Euler update of every gate at cell i, member b ({@code base = i * batch + b}), against {@code table} into {@code next}. */
    public void update(float[][] table, float[] next, int base, float dt) {
        float[] cur = table[Source.CUR];
        for (int t = 0; t < gate.length; t++) {
            int k = gate[t] + base;
            float z = cur[k];
            float s = Kernels.rectified(table[buf[t]][off[t] + base], gamma[t], lo[t]);
            next[k] = z + dt * Kernels.habituativeRate(z, s, eps[t], lambda[t], mu[t]);
        }
    }
}
