// SPDX-License-Identifier: AGPL-3.0-or-later
/**
 * Boundary-gated surface filling-in on the lightness front end (bead lamina-y7q; port 2 of
 * docs/research/art-vision-audit.md). The printed equations are the filling-in stage of Fang and Grossberg (2009),
 * "From stereogram to surface: how the brain sees the world in depth", eqs 4-7, which follow Grossberg and Todorovic
 * (1988); Grossberg and Hong (2006) use the stage on the multiple-scale output of the lightness front end. The
 * equation map:
 * <ul>
 * <li>eqs 4, 5 the filling-in cells: {@link com.hellblazer.lamina.cortical.fillingin.SurfaceFillIn} (the integrators are engineered);</li>
 * <li>eqs 6, 7 the boundary-gated coefficients: {@link com.hellblazer.lamina.cortical.fillingin.BoundaryGate};</li>
 * <li>the default boundary, V2 layer 2/3 of LAMINART at {@code core5-cg4} (engineered setting and gains, slow):
 * {@link com.hellblazer.lamina.cortical.fillingin.LaminartBoundary};</li>
 * <li>the explicit option, the boundary from the lightness stage's contrast (engineered, interim):
 * {@link com.hellblazer.lamina.cortical.fillingin.LightnessBoundary};</li>
 * <li>the stage on the front end, with BHLAW anchoring of the filled-in activity:
 * {@link com.hellblazer.lamina.cortical.fillingin.SurfaceLightness}.</li>
 * </ul>
 * The ON and OFF channels with their opponent interaction, the binocular and depth structure and the spiking form of
 * the cited models are not built; the achromatic surface has one non-negative channel. docs/fillingin/README.md lists
 * every departure. The T3 text has no page markers, so the page in each {@code eq N p. PP} tag is inferred.
 */
package com.hellblazer.lamina.cortical.fillingin;
