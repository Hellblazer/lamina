// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical.lightness;

/**
 * The constants of the Hong and Grossberg (2004) retina-to-lightness model (Neural Networks 17, 787-808), Table 1
 * (p. 800), with Appendix A equation references for the model terms.
 *
 * @param bz       upper bound of the photoreceptor gain z (A2)
 * @param ci       small-time-scale input rate for gain control, C_I (A2)
 * @param ciBar    large-time-scale input rate for gain control, C_Ibar (A2)
 * @param bh       B_h of the horizontal-cell modulation (A4)
 * @param bs       B_s of the horizontal-cell modulation (A4), printed as Bz / C_I
 * @param aH       a_H of the horizontal-cell sigmoid (A5)
 * @param bH       b_H of the horizontal-cell sigmoid (A5)
 * @param betaP    shift of the gap-junction permeability (A7)
 * @param lambdaP  steepness of the gap-junction permeability (A7)
 * @param epsH     radius of the horizontal-cell neighbourhood (A8)
 * @param alphaS   small-scale surround width, alpha (A12)
 * @param alphaM   medium-scale surround width, alpha (A12)
 * @param epsES    small-scale surround radius, eps_E (A14)
 * @param epsEM    medium-scale surround radius, eps_E (A14)
 * @param a        passive decay of the contrast cells, A (A9)
 * @param b        depolarization constant of the contrast cells, B (A9)
 * @param d        hyperpolarization constant of the contrast cells, D (A9)
 * @param wE       weight of the center and of the surround kernel, W_E (A10, A11, A13)
 * @param wS       small-scale weight in the pool (A18)
 * @param wM       medium-scale weight in the pool (A18)
 * @param wL       large-scale (luminance) weight in the pool (A18)
 * @param biasS    tonic bias of the small scale, b_S (A18)
 * @param biasM    tonic bias of the medium scale, b_M (A18)
 * @param bA       decay of the anchoring cells, B_A (A19)
 * @param cA       depolarization constant of the anchoring cells, C_A (A19)
 * @param tauPsi   time constant of the gain control, tau_psi (A20)
 * @param bPsi     asymptote of the gain control, B_psi (A20)
 * @param phi      the suppressive signal's value when it is on, phi (A21)
 * @param tPsi     tonic excitation of the gain control, T_psi (A20)
 * @param white    the value of white, varpi (A21)
 * @param zetaA    width of the anchoring blur, zeta_A (A23, A24)
 * @param epsA     radius of the anchoring blur, eps_A (A25, A26)
 * @param wA       weight of the anchoring blur kernel, W_A (A23, A24)
 */
public record LightnessParams(float bz, float ci, float ciBar, float bh, float bs, float aH, float bH, float betaP,
                              float lambdaP, int epsH, float alphaS, float alphaM, int epsES, int epsEM, float a,
                              float b, float d, float wE, float wS, float wM, float wL, float biasS, float biasM,
                              float bA, float cA, float tauPsi, float bPsi, float phi, float tPsi, float white,
                              float zetaA, int epsA, float wA) {

    /** Table 1 (p. 800), with the blur of the "others" row (zeta_A = eps_A = 4). */
    public static LightnessParams paper() {
        float bz = 500f; // eq 2 p. 801 (A2, Table 1, p. 800)
        float ci = 200f; // eq 2 p. 801 (A2, Table 1, p. 800)
        return new LightnessParams(bz, ci, 600f, // eq 2 p. 801 (A2, Table 1, p. 800: C_Ibar)
                                   0.05f, // eq 4 p. 801 (A4, Table 1, p. 800: B_h)
                                   bz / ci, // eq 4 p. 801 (A4, Table 1, p. 800: B_s = B_z / C_I)
                                   6f, 0.1f, // eq 5 p. 801 (A5, Table 1, p. 800: a_H, b_H)
                                   0.08f, 0.01f, // eq 7 p. 802 (A7, Table 1, p. 800: beta_p, lambda_p)
                                   13, // eq 8 p. 803 (A8, Table 1, p. 800: eps_H)
                                   3f, 14f, // eq 12 p. 803 (A12, Table 1, p. 800: alpha small, medium)
                                   6, 28, // eq 14 p. 803 (A14, Table 1, p. 800: eps_E small, medium)
                                   0.5f, 1f, 1f, // eq 9 p. 803 (A9, Table 1, p. 800: A, B, D)
                                   0.6f, // eq 10 p. 803 (A10, Table 1, p. 800: W_E)
                                   0.2f, 0.2f, 0.6f, // eq 18 p. 803 (A18, Table 1, p. 800: w_s, w_m, w_l)
                                   0.001f, 0.001f, // eq 18 p. 803 (A18, Table 1, p. 800: b_S, b_M)
                                   1f, 10f, // eq 19 p. 803 (A19, Table 1, p. 800: B_A, C_A)
                                   0.01f, 1.3f, 8f, 1f, // eq 20 p. 803 (A20-A21, Table 1, p. 800: tau_psi, B_psi, phi, T_psi)
                                   0.5f, // eq 21 p. 803 (A21, Table 1, p. 800: varpi)
                                   4f, 4, // eq 23 p. 804 (A23-A26, Table 1, p. 800: zeta_A, eps_A, the "others" row)
                                   1f); // eq 23 p. 804 (A23-A24, Table 1, p. 800: W_A)
    }

    /** The wider BHLAW anchoring blur for the two-region Ganzfeld, with zeta_A = eps_A = 100 (Table 1 and section 4.3, p. 800). */
    public LightnessParams areaRule() {
        return new LightnessParams(bz, ci, ciBar, bh, bs, aH, bH, betaP, lambdaP, epsH, alphaS, alphaM, epsES, epsEM, a,
                                   b, d, wE, wS, wM, wL, biasS, biasM, bA, cA, tauPsi, bPsi, phi, tPsi, white,
                                   100f, 100, wA); // eq 23 p. 804 (A23-A26, Table 1, p. 800: zeta_A, eps_A, the two-region Ganzfeld setting)
    }

    /** A copy with the pool weights replaced (used by the ablations of the capability harness). */
    public LightnessParams withWeights(float ws, float wm, float wl) {
        return new LightnessParams(bz, ci, ciBar, bh, bs, aH, bH, betaP, lambdaP, epsH, alphaS, alphaM, epsES, epsEM, a,
                                   b, d, wE, ws, wm, wl, biasS, biasM, bA, cA, tauPsi, bPsi, phi, tPsi, white, zetaA,
                                   epsA, wA);
    }

    /** A copy with the horizontal-cell feedback gain B_h replaced; 0 removes the contrast adaptation (Fig 2E). */
    public LightnessParams withBh(float newBh) {
        return new LightnessParams(bz, ci, ciBar, newBh, bs, aH, bH, betaP, lambdaP, epsH, alphaS, alphaM, epsES, epsEM,
                                   a, b, d, wE, wS, wM, wL, biasS, biasM, bA, cA, tauPsi, bPsi, phi, tPsi, white,
                                   zetaA, epsA, wA);
    }

    /** A copy with a different horizontal-cell radius (small grids in the solver tests). */
    public LightnessParams withEpsH(int newEpsH) {
        return new LightnessParams(bz, ci, ciBar, bh, bs, aH, bH, betaP, lambdaP, newEpsH, alphaS, alphaM, epsES, epsEM,
                                   a, b, d, wE, wS, wM, wL, biasS, biasM, bA, cA, tauPsi, bPsi, phi, tPsi, white,
                                   zetaA, epsA, wA);
    }

    /** A copy with the gain-control rates replaced and B_s kept at the printed B_z / C_I of the new C_I. */
    public LightnessParams withGain(float newCi, float newCiBar) {
        return new LightnessParams(bz, newCi, newCiBar, bh, bz / newCi, aH, bH, betaP, lambdaP, epsH, alphaS, alphaM,
                                   epsES, epsEM, a, b, d, wE, wS, wM, wL, biasS, biasM, bA, cA, tauPsi, bPsi, phi, tPsi,
                                   white, zetaA, epsA, wA);
    }
}
