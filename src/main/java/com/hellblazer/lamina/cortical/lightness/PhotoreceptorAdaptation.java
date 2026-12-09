// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

import com.hellblazer.lamina.cortical.kernel.Kernels;

/**
 * The outer segment of the photoreceptor (Hong & Grossberg 2004, eqs A1-A3): light adaptation by an automatic gain
 * control z that the present input and the spatial mean of all inputs inactivate.
 *
 * <p>{@code dz/dt = (Bz - z) - z (C_I I_ij + C_Ibar Ibar)} (A2) is the shunting form with decay 0, ceiling Bz,
 * floor 0, drive P = 1 and inhibition Q = C_I I + C_Ibar Ibar, so both the rate and the equilibrium come from
 * {@link Kernels}. {@code s_ij = I_ij z_ij} (A1); at equilibrium {@code s = Bz I / (1 + C_I I + C_Ibar Ibar)} (A3).
 * Ibar is the mean of every input in the image (A2, "a spatial average Ibar of all inputs"), a scalar.
 *
 * <p>Two integrators. {@link #step} is forward Euler of A2 and is stable only for {@code dt < 2 / (1 + Q)}, which
 * for the printed C_I = 200 and C_Ibar = 600 is of order 1e-3 (the paper's equilibrium is the object; the
 * transient is not used). {@link #advance} is the exact solution of A2 over {@code dt} at the loaded input, which
 * is linear in z at fixed input: unconditionally stable and equal to Euler's limit (departure D1 in the README: a
 * method, not a change of equation). State and buffers are preallocated; no allocation per step.
 */
public final class PhotoreceptorAdaptation {

    private final LightnessParams p;
    private final int cells;
    private final float[] z;
    private final float[] q;      // Q = C_I I + C_Ibar Ibar, per cell
    private final float[] input;  // I, per cell
    private float mean;

    public PhotoreceptorAdaptation(LightnessParams p, int cells) {
        this.p = p;
        this.cells = cells;
        this.z = new float[cells];
        this.q = new float[cells];
        this.input = new float[cells];
        java.util.Arrays.fill(z, p.bz()); // A2: Bz is the asymptote "in the absence of input"
    }

    /** Load an image {@code I} (luminance, row-major): sets Ibar and Q. z is left where it is. */
    public void load(float[] image) {
        float sum = 0f;
        for (int i = 0; i < cells; i++) {
            input[i] = image[i];
            sum += image[i];
        }
        mean = sum / cells;
        for (int i = 0; i < cells; i++) {
            q[i] = p.ci() * input[i] + p.ciBar() * mean;
        }
    }

    /** Ibar of the loaded image. */
    public float mean() { return mean; }

    /** One forward-Euler step of A2 (stable only for {@code dt < 2 / (1 + max Q)}). */
    public void step(float dt) {
        for (int i = 0; i < cells; i++) {
            z[i] += dt * Kernels.shuntRate(z[i], 0f, p.bz(), 0f, 1f, 1f, q[i]);
        }
    }

    /** The exact solution of A2 over {@code dt} at the loaded input: {@code z = zeq + (z - zeq) exp(-(1 + Q) dt)}. */
    public void advance(float dt) {
        for (int i = 0; i < cells; i++) {
            float eq = Kernels.shuntEquilibrium(0f, p.bz(), 0f, 1f, 1f, q[i]);
            z[i] = eq + (z[i] - eq) * (float) Math.exp(-(1f + q[i]) * dt);
        }
    }

    /** z at the equilibrium of A2, {@code Bz / (1 + Q)}. */
    public void settle() {
        for (int i = 0; i < cells; i++) {
            z[i] = Kernels.shuntEquilibrium(0f, p.bz(), 0f, 1f, 1f, q[i]);
        }
    }

    /** {@code s = I z} (A1) into {@code out}. */
    public void outerSegment(float[] out) {
        for (int i = 0; i < cells; i++) {
            out[i] = input[i] * z[i];
        }
    }

    /** The gain z (zero-copy; read only). */
    public float[] gain() { return z; }

    /** Largest Q of the loaded image: the stiffness that bounds {@link #step}. */
    public float maxQ() {
        float m = 0f;
        for (int i = 0; i < cells; i++) {
            m = Math.max(m, q[i]);
        }
        return m;
    }
}
