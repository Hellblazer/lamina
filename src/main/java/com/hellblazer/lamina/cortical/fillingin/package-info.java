// SPDX-License-Identifier: AGPL-3.0-or-later
/**
 * Boundary-gated surface filling-in on the lightness front end (bead lamina-y7q; port 2 of
 * docs/research/art-vision-audit.md). The diffusion and gate come from Fang and Grossberg (2009),
 * "From stereogram to surface: how the brain sees the world in depth" (catalog 1.12.437, eqs 4-7, pp. 22-23 of the
 * preprint). Lamina feeds the multiple-scale output of Hong and Grossberg (2004, A18) into that stage.
 * This choice of surface input follows Grossberg and Hong (2006) in concept. The implementation uses
 * Fang and Grossberg's diffusion equations and an engineered anchoring step (docs/fillingin/README.md, D6).
 * <ul>
 * <li>eqs 4, 5 the filling-in cells: {@link com.hellblazer.lamina.cortical.fillingin.SurfaceFillIn} (the integrators are engineered);</li>
 * <li>eqs 6, 7 the boundary-gated coefficients: {@link com.hellblazer.lamina.cortical.fillingin.BoundaryGate};</li>
 * <li>the default boundary, V2 layer 2/3 of LAMINART at {@code core5-cg4} (engineered setting and gains, slow):
 * {@link com.hellblazer.lamina.cortical.fillingin.LaminartBoundary};</li>
 * <li>the explicit option, the boundary from the lightness stage's contrast (engineered, interim):
 * {@link com.hellblazer.lamina.cortical.fillingin.LightnessBoundary};</li>
 * <li>the stage on the front end, with BHLAW anchoring applied to the filled-in activity as an engineering departure:
 * {@link com.hellblazer.lamina.cortical.fillingin.SurfaceLightness}.</li>
 * </ul>
 * The ON and OFF channels with their opponent interaction, the binocular and depth structure and the spiking form of
 * the cited models are not built; the achromatic surface has one non-negative channel. docs/fillingin/README.md lists
 * every departure.
 */
package com.hellblazer.lamina.cortical.fillingin;
