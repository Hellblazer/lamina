# Lightness and boundary-gated filling-in (Hong and Grossberg; Grossberg and Hong; Fang and Grossberg; Grossberg and Todorovic)

Status: printed in T3 for the lightness equations ([Hong and Grossberg 2004](https://doi.org/10.1016/j.neunet.2004.02.007), appendix A1 to A47; A1 also in [Grossberg and Hong 2006](https://doi.org/10.1163/156856806776923399)) and for the filling-in equations ([Fang and Grossberg 2009](https://doi.org/10.1163/156856809786618484), eqs 4 to 7). Table 1 of [Hong and Grossberg 2004](https://doi.org/10.1016/j.neunet.2004.02.007) is garbled in T3. Fang and Grossberg 2009 eqs 4 to 7 were read in full (T3 217aea03): eq 4 gives z dynamics with four-neighbour diffusion through gates r plus input; eq 5 gives the neighbourhood; eq 6 gives r = mu / (1 + nu sum Y) with mu = 1000 and nu = 10000; eq 7 gives the boundary offsets at half lattice positions.
lamina: built. Package `cortical.lightness` (front end, A1 to A31; the chromatic stages A32 to A47 are not built) and package `cortical.fillingin` (the gated diffusion, eqs 4 to 7).

Claim tags: [printed] the statement or equation appears in an indexed source (T3 chunk id or document title given); [measured] a lamina record or a run in this repository produced it (path given); [inferred] my reasoning, with its basis stated.

## Papers

| Paper | Venue, identifier | Link | Notes |
| --- | --- | --- | --- |
| [Hong and Grossberg 2004](https://doi.org/10.1016/j.neunet.2004.02.007) | Neural Networks 17:787-808; doi [10.1016/j.neunet.2004.02.007](https://doi.org/10.1016/j.neunet.2004.02.007) | [doi](https://doi.org/10.1016/j.neunet.2004.02.007) | "A neuromorphic model for achromatic and chromatic surface representation of natural images." The lightness front end. Indexed 2026-10-26. |
| [Grossberg and Hong 2006](https://doi.org/10.1163/156856806776923399) | Spatial Vision; doi [10.1163/156856806776923399](https://doi.org/10.1163/156856806776923399) | [doi](https://doi.org/10.1163/156856806776923399) | "A neural model of surface perception: lightness, anchoring, and filling-in." Gives the anchoring and the filling-in input. The T3 copy a9da2e61 is TR CAS/CNS TR-2003-16 (revised May 2005), not the Spatial Vision print. Indexed 2026-12-11. |
| [Fang and Grossberg 2009](https://doi.org/10.1163/156856809786618484) | Spatial Vision 22; doi [10.1163/156856809786618484](https://doi.org/10.1163/156856809786618484) | [doi](https://doi.org/10.1163/156856809786618484) | "From stereogram to surface: how the brain sees the world in depth." The filling-in gate of eqs 4 to 7. The T3 copy is a preprint marked "to appear", submitted April 2007, not the print. Indexed 2026-12-08. |
| [Grossberg and Todorovic 1988](https://doi.org/10.3758/BF03207869) | Perception and Psychophysics 43:241-277; doi [10.3758/BF03207869](https://doi.org/10.3758/BF03207869) (venue and DOI from the lamina README, not from T3 metadata) | [doi](https://doi.org/10.3758/BF03207869) | "Neural dynamics of 1-D and 2-D brightness perception." T3 metadata has the year and title only. |

[`docs/fillingin/README.md`](../../../fillingin/README.md) cites [Grossberg and Todorovic 1988](https://doi.org/10.3758/BF03207869) as the text it checked its equations against (indexed 2026-12-10 local time), and the README now names [Fang and Grossberg 2009](https://doi.org/10.1163/156856809786618484) for the filling-in gate.

## Capability

The lightness front end is meant to recover the perceived lightness of a surface from the retinal image, discounting the illumination and anchoring the lightest patch to white [printed, [Hong and Grossberg 2004](https://doi.org/10.1016/j.neunet.2004.02.007) and [Grossberg and Hong 2006](https://doi.org/10.1163/156856806776923399)]. The filling-in stage spreads the lightness of a surface inside its boundary, and a gap in the boundary lets the spread leak out [printed, [Fang and Grossberg 2009](https://doi.org/10.1163/156856809786618484), and [Grossberg and Todorovic 1988](https://doi.org/10.3758/BF03207869) as cited in it].

The capability bars and their results are the lamina record's, given in [`docs/lightness/README.md`](../../../lightness/README.md) and [`docs/fillingin/README.md`](../../../fillingin/README.md), and summarized below. They are not the printed paper's claims tested by an outside check.

## Layer and pathway structure

These stages are not laminar in the sense of [laminart.md](laminart.md). The Hong and Grossberg front end is a set of retinal, horizontal-cell and center-surround stages [printed, [Hong and Grossberg 2004](https://doi.org/10.1016/j.neunet.2004.02.007), appendix A1 to A31]:

- Photoreceptor (A1 to A3): the outer-segment signal s, gain-controlled by the input and the scalar mean of all inputs.
- Horizontal cells (A4 to A8): a feedback network on the inner segment, with gap-junction permeability between neighbours (A7).
- Center-surround contrast (A9 to A16): two center-surround scales, small and medium, that give contrast channels X.
- Pooling and anchoring (A17 to A31): the three scales pool into M (A18, with the luminance signal L = S from A17), and the BHLAW anchoring stage (A19 to A31, which the lamina README calls the BHLAW shortcut) turns M into lightness A.

Pathways in the filling-in stage ([Fang and Grossberg 2009](https://doi.org/10.1163/156856809786618484), eqs 4 to 7, T3 217aea03):

- Diffusion among the four nearest neighbours (eq 5), with the diffusion gated by the boundary on each link (eq 6).
- The gate on a link is mu over (1 + nu times the boundary summed over the boundary points that bracket the link). Eq 6 gives the form and eq 7 the boundary offsets at half lattice positions [printed, read in full].
- The filling-in input X is the pooled output M of the front end ([Grossberg and Hong 2006](https://doi.org/10.1163/156856806776923399); not checked against an equation).

Layers: the stages are not described as cortical layers. The boundary that gates the fill comes from another circuit (LAMINART layer 2/3, [laminart.md](laminart.md)) in the lamina default, or from the lightness contrast (departure D1, below).

## Equations

[Hong and Grossberg 2004](https://doi.org/10.1016/j.neunet.2004.02.007) (appendix, equations as the lamina README numbers them):

| Eq | Content | Status |
| --- | --- | --- |
| A1, A2 | s = I z; dz/dt = (B_z - z) - z (C_I I + C_Ibar Ibar) | Printed ([Grossberg and Hong 2006](https://doi.org/10.1163/156856806776923399), for A1; [Hong and Grossberg 2004](https://doi.org/10.1016/j.neunet.2004.02.007), for the surrounding stages). Time stepper engineered (D1 in the record). |
| A3 | s = B_z I / (1 + C_I I + C_Ibar Ibar) | Printed. |
| A4, A5 | S = s / (B_h e^H (B_s - s) + 1), with H = a_H h^2 / (b_H^2 + h^2) | Printed. |
| A6 to A8 | horizontal-cell dynamics over a disc of radius 13 without its centre | Printed. Integrator engineered (D2). |
| A9 to A16 | center-surround contrast X; the surround E is border-normalized Gaussian | Printed. Computed as one weighted mean (D3). |
| A17 to A31 | pooling M, luminance signal L = S, and the BHLAW anchoring | Printed. |
| A32 to A47 | chromatic stages | Printed; not built (no dynamics in the lamina scope). |

Garbling: Table 1 of [Hong and Grossberg 2004](https://doi.org/10.1016/j.neunet.2004.02.007) is garbled in T3. The lamina README reads its rows in its own table and in `LightnessParams`. The T3 copy has no page markers. The lamina README infers the page for each appendix equation from the appendix span (pages 804 and 805), and the equation numbers are exact.

The appendix numbering in the stored copy (ef5e507e) needs a check against the print before this table is relied on. One reader found simple cells at A25 to A31, complex cells at A33 to A37 and a filling-in section at A38 to A42. Another read A1 to A31 as retinal, on-off and anchoring stages and A32 to A47 as grey-to-colour.

[Fang and Grossberg 2009](https://doi.org/10.1163/156856809786618484), eqs 4 to 7 (the filling-in stage, as recorded in [`docs/fillingin/README.md`](../../../fillingin/README.md)):

| Eq | Content | Status |
| --- | --- | --- |
| 4 | phi_z dz/dt = -z + sum over the four neighbours of (z_pq - z_ij) r_pqij + X_ij | Printed; read in full (indexed text of [Fang and Grossberg 2009](https://doi.org/10.1163/156856809786618484), T3 217aea03). |
| 5 | n(i,j) = the four nearest neighbours | Printed. |
| 6 | r_pqij = mu / (1 + nu sum over omega of sum over k of Y_lmk), with mu = 1000 and nu = 10000 | Printed, read in full. The sum over k is taken before the gate in the code (D4). |
| 7 | omega: the two boundary points at the ends of the segment that crosses the link; the boundary lattice offset by 0.5 | Printed, read in full. |
| (decay) | phi_z "much smaller than one"; no value printed | Engineered: 0.001 in `FillingInParams`. It sets only the time scale. |

The heading "Equations of Model Processing Stages" in [Fang and Grossberg 2009](https://doi.org/10.1163/156856809786618484) sits above eqs 4 to 7 in the T3 copy.

[Grossberg and Hong 2006](https://doi.org/10.1163/156856806776923399): the stored copy is text, not an image. Its long-range gated propagation is in section 2.4 with eqs A38 to A44. The form should be read from those equations before it is quoted ([`docs/fillingin/README.md`](../../../fillingin/README.md)).

## Parameters

[Hong and Grossberg 2004](https://doi.org/10.1016/j.neunet.2004.02.007): the constants of A1 to A31 are in `LightnessParams` ([src/main/java/com/hellblazer/lamina/cortical/lightness](https://github.com/Hellblazer/lamina/tree/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/lightness)). Table 1 is garbled, so the values in the code are the lamina record's reading of it, and the record notes the reading. B_h is 0.05 in Table 1 of Hong and Grossberg 2004 and 0.04 in Table 2 of [Grossberg and Hong 2006](https://doi.org/10.1163/156856806776923399). The two printed values conflict, and which one `LightnessParams` uses is not recorded here. The lightness README lists six departures from print (D1 to D6), among them the time stepper, the Gaussian sum, the horizontal-cell integrator and the anchoring shortcut.

[Fang and Grossberg 2009](https://doi.org/10.1163/156856809786618484): mu = 1000 and nu = 10000 (eq 6), as printed. The README notes that [Grossberg and Todorovic 1988](https://doi.org/10.3758/BF03207869) used 300 and 1 for a 40 by 40 grid. The two lamina gains (input 10, output 5.6) were fitted on held-out squares (seeds 9000 to 9003), and the README records them as engineered. The decay constant 0.001 is engineered (no value printed).

## Authors' code

[The lightness model source](https://web.archive.org/web/20160403063041/http://simonhong.org/uploads/VisionModel.zip) is Windows (MFC) source. No licence is stated (the survey). I read its file list and function names only, to see where the filling-in and diffusion code lives:

- [`FillingIns.cpp`](https://web.archive.org/web/20160403063041/http://simonhong.org/uploads/VisionModel.zip) (161 lines): `CAnalysisView::RetinalFillingInII`.
- [`DiffusionNn.cpp`](https://web.archive.org/web/20160403063041/http://simonhong.org/uploads/VisionModel.zip) (49 lines): classes `CDiffusionNn` and `CDiffusionCn`.
- [`FCS.cpp`](https://web.archive.org/web/20160403063041/http://simonhong.org/uploads/VisionModel.zip) (87 lines): `CAnalysisView::FCS_TECH_PointCenter`.

I did not read the bodies, so nothing in this file's method comparison comes from the code. The lamina README says the same for [`FillingIns.cpp`](https://web.archive.org/web/20160403063041/http://simonhong.org/uploads/VisionModel.zip). Any comparison of the lightness results (the top patch, the area end, the black frame) would need the bodies read, for method only. No code from the mirror is in lamina.

## lamina status and records

Built. The lightness front end is in `cortical.lightness`; the filling-in stage is in `cortical.fillingin` (`SurfaceFillIn`, `BoundaryGate`, `LaminartBoundary`, `LightnessBoundary`, `SurfaceLightness`).

Lightness ([`docs/lightness/README.md`](../../../lightness/README.md), re-measured 2026-12-12):

- Met: L1 (illumination invariance), L2 (gradient discounting), L2b (Fig 7 as printed), L3 BHLAW anchoring of the lightest patch, the articulation rise, the white-frame insulation effect, the area-effect rise (at the lower bound), and L4 simultaneous contrast.
- Not met: four L3 claims. The top patch under articulation (0.781 against 0.8). The black-frame insulation bound (not decidable: the grid moves it by more than the miss). Configuration (no effect where a positive one is declared). The end of the area-effect curve (0.796 against 0.9).
- The earlier articulation and configuration results were withdrawn after two harness defects were found on 2026-12-12 (the README's D2).

Filling-in ([`docs/fillingin/README.md`](../../../fillingin/README.md)):

- With the default boundary (LAMINART's, at the `core5-cg4` setting, input gain 10, output gain 5.6): F1 holds (24 of 24), F2 holds, F3b holds (17 of 17), F3a holds (121 of 138, Wilson lower bound 0.812 by the README's figure).
- With the lightness-contrast boundary (departure D1, the explicit option): F2, F3a and F3b hold, and F1 misses (21 of 24 closed shapes, lower bound 0.690 against 0.70).

The default setting of the boundary moves levers off print, and the two gains were fitted on held-out squares (the README says so). [measured, README]

Chromatic stages (A32 to A47) are not built. The lightness README says they have no dynamics and are outside the lightness capability.

## Open questions

1. The T3 copy of [Fang and Grossberg 2009](https://doi.org/10.1163/156856809786618484) is a preprint marked "to appear" (submitted April 2007). Eqs 4 to 7 should be checked against the print when it is available.
2. The [Grossberg and Hong 2006](https://doi.org/10.1163/156856806776923399) gate form is in the text at section 2.4 (eqs A38 to A44). It has to be read from there before it is quoted.
3. The authors' code ([`FillingIns.cpp`](https://web.archive.org/web/20160403063041/http://simonhong.org/uploads/VisionModel.zip), [`DiffusionNn.cpp`](https://web.archive.org/web/20160403063041/http://simonhong.org/uploads/VisionModel.zip)) has not been read for method. The lamina README names this as open.
4. Table 1 of [Hong and Grossberg 2004](https://doi.org/10.1016/j.neunet.2004.02.007) is garbled in T3. The code's reading of it is the record's, not a check against the paper's figure.
5. The chromatic stages are not built. Whether any chromatic result depends on them is not recorded in lamina.
