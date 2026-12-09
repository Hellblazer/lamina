// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

import com.hellblazer.lamina.cortical.kernel.Kernels;

/**
 * One scale of the on-center off-surround contrast stage (Hong & Grossberg 2004, eqs A9-A16), a shunting
 * membrane equation with a one-pixel excitatory center and a broad inhibitory Gaussian surround.
 *
 * <pre>
 *   dX_ij/dt = -A X_ij + (B - X_ij) C_ij - (X_ij + D) E_ij                   (A9)
 *   C_ij = W_E S_ij                                                          (A10)
 *   E_ij = (sum_{N_ij} S_pq E_pqij) W_E / sum_{N_ij} E_pqij                  (A11-A15)
 *   X_ij = (B C_ij - D E_ij) / (A + C_ij + E_ij)                             (A16, the equilibrium)
 * </pre>
 *
 * <p>A9 is {@link Kernels#shuntRate} with decay A, ceiling B, floor D, drive C and inhibition E, and A16 is
 * {@link Kernels#shuntEquilibrium}; no other form of the equation is written here. E is the border-normalized
 * Gaussian sum ({@link BorderNormalizedGaussian}). The stage has no rectification of negative values (section 2.2
 * p. 790); with the printed B = D = 1 a uniform input gives X = 0 for every A, the property by which "the output
 * of this antagonistic process discounts illumination" (section 2.2).
 *
 * <p>The surround E depends on the input only, so it is computed once per input ({@link #load}); {@link #step}
 * integrates A9 against it and {@link #equilibrium} sets A16. Buffers preallocated.
 */
public final class CenterSurroundContrast {

    private final LightnessParams p;
    private final int cells;
    private final BorderNormalizedGaussian surround;
    private final float[] drive;    // C
    private final float[] inhibit;  // E

    /** @param radius eps_E (A14)  @param alpha alpha (A12) */
    public CenterSurroundContrast(LightnessParams p, int rows, int cols, int radius, float alpha) {
        this.p = p;
        this.cells = rows * cols;
        this.surround = new BorderNormalizedGaussian(rows, cols, radius, alpha, p.wE());
        this.drive = new float[cells];
        this.inhibit = new float[cells];
    }

    /** Compute C (A10) and E (A11) from the retinally adapted signal {@code S}. */
    public void load(float[] signal) {
        surround.apply(signal, inhibit);
        for (int i = 0; i < cells; i++) {
            drive[i] = p.wE() * signal[i];
        }
    }

    /** One forward-Euler step of A9 on {@code x}, against the loaded C and E. */
    public void step(float[] x, float dt) {
        for (int i = 0; i < cells; i++) {
            x[i] += dt * Kernels.shuntRate(x[i], p.a(), p.b(), p.d(), 1f, drive[i], inhibit[i]);
        }
    }

    /** {@code x = (B C - D E) / (A + C + E)} (A16) for the loaded input. */
    public void equilibrium(float[] x) {
        for (int i = 0; i < cells; i++) {
            x[i] = Kernels.shuntEquilibrium(p.a(), p.b(), p.d(), 1f, drive[i], inhibit[i]);
        }
    }

    /** E of the loaded input (zero-copy; read only). */
    public float[] surroundInput() { return inhibit; }
}
