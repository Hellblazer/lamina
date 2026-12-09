// SPDX-License-Identifier: AGPL-3.0-or-later
/**
 * The retina-to-lightness front end of Hong and Grossberg (2004), "A neuromorphic model for achromatic and chromatic
 * surface representation of natural images", Neural Networks 17, 787-808 (T3 catalog 1.12.462), built from the
 * printed Appendix A equations.
 *
 * <p>Equation map (A-numbers are the paper's Appendix A; "engineered" marks where the class departs from print and
 * why; docs/lightness/README.md lists every departure):
 * <ul>
 * <li>A1-A3 photoreceptor outer segment: {@link com.hellblazer.lamina.cortical.lightness.PhotoreceptorAdaptation}.</li>
 * <li>A4-A8 inner segment and horizontal-cell network:
 * {@link com.hellblazer.lamina.cortical.lightness.HorizontalCellNetwork} (printed equations; the integrator is engineered).</li>
 * <li>A9-A16 one scale of the on-center off-surround contrast:
 * {@link com.hellblazer.lamina.cortical.lightness.CenterSurroundContrast}; A11-A15 and A22-A26 neighbourhood sums:
 * {@link com.hellblazer.lamina.cortical.lightness.BorderNormalizedGaussian}.</li>
 * <li>A17, A18 luminance signal and the multiple-scale pool: {@link com.hellblazer.lamina.cortical.lightness.LightnessFrontEnd}.</li>
 * <li>A19-A31 BHLAW anchoring, as the printed ODE and as the printed shortcut:
 * {@link com.hellblazer.lamina.cortical.lightness.BhlawAnchoring}.</li>
 * <li>A32-A47 grey-to-colour mapping: not implemented (no dynamics; outside the lightness capability).</li>
 * </ul>
 *
 * <p>Citation convention: the T3 text has no page markers, so the page in each {@code eq N p. PPP} tag is inferred
 * from the article's span; the equation number is exact, and {@code eq N} here is the paper's {@code AN}.
 *
 * <p>Why these are not {@code CorticalModule} layers: the kit's terms read a flat state slab through sparse weight
 * rows, and the medium-scale surround (radius 28) and the horizontal-cell network (radius 13, permeability a function
 * of the state) would need 100 million and 20 million tap rows at 200 x 200. These classes keep the kit's single
 * owner of the shunting form ({@link com.hellblazer.lamina.cortical.kernel.Kernels}) and its numerics rules (FP32,
 * structure-of-arrays buffers, no allocation after construction).
 */
package com.hellblazer.lamina.cortical.lightness;
