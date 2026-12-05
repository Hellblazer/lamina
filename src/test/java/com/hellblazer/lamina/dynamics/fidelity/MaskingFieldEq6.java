// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.dynamics.fidelity;

import com.hellblazer.lamina.dynamics.MaskingField;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Reference;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Sample;
import com.hellblazer.lamina.dynamics.fidelity.OdeFidelityChecker.Subject;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Analytic right-hand side of the masking field, Kazerounian &amp; Grossberg 2014 Eq(6), Eq(7), Eq(12),
 * evaluated in double, independently of the production class (it shares only the chunk item lists, the
 * structure, and recomputes overlaps, sizes and denominators with plain loops over item lists).
 *
 * <pre>
 *   4 dc_j/dt = -A c_j + (1-c_j)(B Σ_{i∈J} x_i Z_i W_ij + D|J| f(c_j))
 *               - E(c_j+F)(L Σ_k x_k Z_k W_kj + H Σ_k g(c_k)|K|(1+|K∩J|) / Σ_k |K|(1+|K∩J|))
 *   dZ_i/dt   = ε(1-Z_i) - Z_i(λ x_i + μ x_i²)
 *   dW_ij/dt  = α f(c_j)[(1-W_ij) x_i - W_ij Σ_{k≠i} x_k]          (only when learning is on)
 * </pre>
 *
 * State layout {@code [c_0..c_{n-1}, Z_0..Z_{m-1}, W_{j=0,i=0}..W_{j=n-1,i=m-1}]} (W row-major by chunk);
 * input layout {@code x_0..x_{m-1}}.
 */
public final class MaskingFieldEq6 implements Reference {

    private final int[][] chunks;
    private final int nItems;
    private final MaskingField.Params p;
    private final boolean learning;

    public MaskingFieldEq6(int nItems, int[][] chunks, MaskingField.Params p, boolean learning) {
        this.nItems = nItems;
        this.chunks = chunks;
        this.p = p;
        this.learning = learning;
    }

    public int stateSize() { return chunks.length + nItems + chunks.length * nItems; }

    private double sig(double v, double half) {
        double u = p.rectifiedSignals() ? Math.max(v, 0.0) : v;
        return u * u / (u * u + half * half);
    }

    private static int overlap(int[] a, int[] b) {
        int n = 0;
        for (int i : a) for (int j : b) if (i == j) n++;
        return n;
    }

    @Override
    public void rhs(float[] state, float[] x, double[] out) {
        int nc = chunks.length;
        double[] c = new double[nc];
        for (int j = 0; j < nc; j++) c[j] = state[j];
        double[] z = new double[nItems];
        for (int i = 0; i < nItems; i++) z[i] = state[nc + i];
        double sumX = 0;
        for (int i = 0; i < nItems; i++) sumX += x[i];
        for (int j = 0; j < nc; j++) {
            double bu = 0;
            for (int i : chunks[j]) bu += x[i] * z[i] * state[nc + nItems + j * nItems + i];
            double ff = 0;
            for (int k = 0; k < nItems; k++) ff += x[k] * z[k] * state[nc + nItems + j * nItems + k];
            double num = 0, den = 0;
            for (int k = 0; k < nc; k++) {
                double coef = chunks[k].length * (1.0 + overlap(chunks[k], chunks[j]));
                num += sig(c[k], p.g0()) * coef;
                den += coef;
            }
            double exc = p.b() * bu + p.d() * chunks[j].length * sig(c[j], p.f0());
            double inh = p.e() * (c[j] + p.f()) * (p.l() * ff + p.h() * num / den);
            out[j] = (-p.a() * c[j] + (1.0 - c[j]) * exc - inh) / p.timeScale();
        }
        for (int i = 0; i < nItems; i++) {
            out[nc + i] = p.epsilon() * (1.0 - z[i]) - z[i] * (p.lambda() * x[i] + p.mu() * x[i] * x[i]);
        }
        for (int j = 0; j < nc; j++) {
            for (int i = 0; i < nItems; i++) {
                int q = nc + nItems + j * nItems + i;
                if (!learning) { out[q] = 0.0; continue; }
                double others = 0;
                for (int k = 0; k < nItems; k++) if (k != i) others += x[k];
                out[q] = p.alpha() * sig(c[j], p.f0()) * ((1.0 - state[q]) * x[i] - state[q] * others);
            }
        }
    }

    /** Subject adapter: loads the state straight into the production arrays and calls its real step(). */
    public static Subject subject(MaskingField field, boolean learning) {
        int nc = field.getChunkCount();
        int ni = field.getItemCount();
        return new Subject() {
            @Override public int stateSize() { return nc + ni + nc * ni; }

            @Override public void load(float[] s) {
                System.arraycopy(s, 0, field.c(), 0, nc);
                System.arraycopy(s, nc, field.z(), 0, ni);
                System.arraycopy(s, nc + ni, field.w(), 0, nc * ni);
                field.setLearning(learning);
            }

            @Override public void step(float[] input, float dt) { field.step(input, dt); }

            @Override public void read(float[] out) {
                System.arraycopy(field.c(), 0, out, 0, nc);
                System.arraycopy(field.z(), 0, out, nc, ni);
                System.arraycopy(field.w(), 0, out, nc + ni, nc * ni);
            }
        };
    }

    /**
     * Seeded samples over the field's current weights: chunk activities spanning {@code [-F, 0.8]}
     * (negative ones are states the equation permits), gates in {@code [0.3, 1]}, item activities in
     * {@code [0, 0.4]}. Every sample obeys the sampling mandate (two or more active chunks with distinct
     * activities, visibly coupled).
     */
    public static List<Sample> samples(MaskingField field, long seed, int count) {
        int nc = field.getChunkCount();
        int ni = field.getItemCount();
        var slots = new int[nc];
        for (int j = 0; j < nc; j++) slots[j] = j;
        var rng = new Random(seed);
        var out = new ArrayList<Sample>();
        for (int s = 0; s < count; s++) {
            var state = new float[nc + ni + nc * ni];
            float floor = -field.params().f();
            for (int j = 0; j < nc; j++) {
                // roughly a third of the chunks strongly active, a third mildly, a third negative
                state[j] = switch (rng.nextInt(3)) {
                    case 0 -> 0.2f + 0.6f * rng.nextFloat();
                    case 1 -> 0.02f + 0.18f * rng.nextFloat();
                    default -> floor * rng.nextFloat();
                };
            }
            for (int i = 0; i < ni; i++) state[nc + i] = 0.3f + 0.7f * rng.nextFloat();
            // W: the field's own weights perturbed, including weights to items outside the chunk
            for (int q = 0; q < nc * ni; q++) {
                state[nc + ni + q] = Math.max(0f, field.w()[q] + 0.1f * (rng.nextFloat() - 0.3f));
            }
            var x = new float[ni];
            for (int i = 0; i < ni; i++) x[i] = 0.4f * rng.nextFloat();
            out.add(new Sample("random#" + s, state, x, slots));
        }
        return out;
    }
}
