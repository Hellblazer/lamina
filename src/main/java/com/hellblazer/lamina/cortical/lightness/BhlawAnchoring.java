// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

import com.hellblazer.lamina.cortical.kernel.Kernels;

/**
 * Lightness anchoring by the Blurred-Highest-Luminance-As-White rule (Hong & Grossberg 2004, eqs A19-A31).
 *
 * <pre>
 *   dA_ij/dt = -B_A A_ij + psi (C_A - A_ij) M_ij                           (A19)
 *   dpsi/dt  = tau_psi {-psi + (B_psi - psi) T_psi - psi H}                 (A20)
 *   H = phi if any b_ij >= varpi, else 0                                    (A21)
 *   b_ij = sum_{N_ij} G_pqij A_pq                                           (A22-A26, the blur of A)
 * </pre>
 *
 * <p>The anchoring cells A are a membrane equation under a shared gain psi; H turns on when any blurred anchoring
 * signal reaches white (varpi) and lowers psi, which closes the loop that holds the blurred maximum at white. A19
 * and A20 are {@link Kernels#shuntRate} (A: decay B_A, ceiling C_A, drive psi M, no inhibition; psi: decay 1,
 * ceiling B_psi, drive T_psi, inhibition H). {@link #integrate} is that printed system, explicit Euler.
 *
 * <p>The paper's shortcut ({@link #shortcut}, A27-A31, "at least 100 times faster") sets
 * {@code psi' = B_A varpi / (max(G M) (C_A - varpi))} (A29), {@code A' = C_A psi' M / (B_A + psi' M)} (A30) and
 * rescales {@code A = A' varpi / max(G A')} (A31), so that the blurred maximum equals white exactly.
 * The two are compared by {@code BhlawAnchoringTest}.
 *
 * <p>psi is a scalar shared by every cell; its blur is one {@link BorderNormalizedGaussian} pass per step.
 * Buffers preallocated; no allocation per step.
 */
public final class BhlawAnchoring {

    private final LightnessParams p;
    private final int cells;
    private final BorderNormalizedGaussian blur;
    private final float[] blurred;
    private float psi;
    private float psiPrime;
    private float inhibition; // H of the last step

    public BhlawAnchoring(LightnessParams p, int rows, int cols) {
        this.p = p;
        this.cells = rows * cols;
        this.blur = new BorderNormalizedGaussian(rows, cols, p.epsA(), p.zetaA(), p.wA());
        this.blurred = new float[cells];
        reset();
    }

    /** psi at its tonic equilibrium without inhibition, {@code B_psi T_psi / (1 + T_psi)} (A20 with H = 0). */
    public void reset() {
        psi = Kernels.shuntEquilibrium(1f, p.bPsi(), 0f, 1f, p.tPsi(), 0f);
        inhibition = 0f;
    }

    /** The gain psi. */
    public float gain() { return psi; }

    /** H of the last {@link #integrate} step. */
    public float inhibition() { return inhibition; }

    /** The blur of the last call (zero-copy; read only). */
    public float[] blurred() { return blurred; }

    /** The predicted gain psi' of the last {@link #shortcut} call (A29). */
    public float psiPrime() { return psiPrime; }

    /** One forward-Euler step of A19-A21 on {@code a} and psi, driven by the pooled signal {@code m}. */
    public void integrate(float[] m, float[] a, float dt) {
        blur.apply(a, blurred);
        float top = 0f;
        for (int i = 0; i < cells; i++) {
            top = Math.max(top, blurred[i]);
        }
        inhibition = top >= p.white() ? p.phi() : 0f; // eq 21 p. 805
        for (int i = 0; i < cells; i++) {
            a[i] += dt * Kernels.shuntRate(a[i], p.bA(), p.cA(), 0f, 1f, psi * m[i], 0f);
        }
        psi += dt * p.tauPsi() * Kernels.shuntRate(psi, 1f, p.bPsi(), 0f, 1f, p.tPsi(), inhibition);
    }

    /** Blurred maximum of {@code x}, the quantity A21, A27 and A31 act on. */
    public float blurredMax(float[] x) {
        blur.apply(x, blurred);
        float top = 0f;
        for (int i = 0; i < cells; i++) {
            top = Math.max(top, blurred[i]);
        }
        return top;
    }

    /** A27-A31: {@code a} from the pooled signal {@code m} in one pass; returns psi' (A29). */
    public float shortcut(float[] m, float[] a) {
        float top = blurredMax(m);
        psiPrime = p.bA() * p.white() / (top * (p.cA() - p.white())); // eq 29 p. 805
        for (int i = 0; i < cells; i++) {
            a[i] = p.cA() * psiPrime * m[i] / (p.bA() + psiPrime * m[i]); // eq 30 p. 805
        }
        float scale = p.white() / blurredMax(a); // eq 31 p. 805
        for (int i = 0; i < cells; i++) {
            a[i] *= scale;
        }
        return psiPrime;
    }
}
