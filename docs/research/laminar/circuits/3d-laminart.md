# 3D LAMINART (Grossberg and Howe; Cao and Grossberg; Grossberg and Swaminathan; Grossberg and Yazdanbakhsh; Grossberg, Kuhlmann and Mingolla)

Status: partly printed in T3. Equations are seen for [Grossberg and Swaminathan 2004](https://doi.org/10.1016/j.visres.2003.12.009) (numbered equations and kernel definitions), [Grossberg and Yazdanbakhsh 2005](https://doi.org/10.1016/j.visres.2005.01.006) (eqs 19, 20, 27 and the binocular filling-in domain equation), [Cao and Grossberg 2005](https://doi.org/10.1163/156856805774406756) (appendix eqs A42, A43, A48) and [Grossberg, Kuhlmann and Mingolla 2007](https://doi.org/10.1016/j.visres.2006.10.024) (appendix, eqs A39, A41). [Grossberg and Howe 2003](https://doi.org/10.1016/s0042-6989(03)00011-7) was not checked for equations.
lamina: not built. No package in `src/main/java/com/hellblazer/lamina/cortical` implements binocular stages, disparity, or depth-indexed filling-in.

Claim tags: [printed] the statement or equation appears in an indexed source (T3 chunk id or document title given); [measured] a lamina record or a run in this repository produced it (path given); [inferred] my reasoning, with its basis stated.

## Papers and tumblers

| Paper | Venue, identifier | Notes |
| --- | --- | --- |
| [Grossberg and Howe 2003](https://doi.org/10.1016/s0042-6989(03)00011-7) | Vision Research; doi 10.1016/s0042-6989(03)00011-7 | "A laminar cortical model of stereopsis and three-dimensional surface perception." The base of the binocular stages. Equations not checked here. |
| [Grossberg and Swaminathan 2004](https://doi.org/10.1016/j.visres.2003.12.009) | Vision Research 44:1147-1187; doi 10.1016/j.visres.2003.12.009 | Slanted and curved surfaces, development, attention and bistability. Page range from the reference list of Grossberg 2021 (T3). |
| [Cao and Grossberg 2005](https://doi.org/10.1163/156856805774406756) | Spatial Vision 18:515-578; doi 10.1163/156856805774406756 | "Closure and da Vinci stereopsis." Appendix equations A1 to A48 are in the indexed text (chunks for A42, A43, A48). |
| [Grossberg and Yazdanbakhsh 2005](https://doi.org/10.1016/j.visres.2005.01.006) | Vision Research; doi 10.1016/j.visres.2005.01.006 | Stratification, transparency and neon color spreading. Eqs 19, 20 and 27 seen. |
| [Grossberg, Kuhlmann and Mingolla 2007](https://doi.org/10.1016/j.visres.2006.10.024) | Vision Research; doi 10.1016/j.visres.2006.10.024 | Shape-from-texture. Appendix A39 to A41 seen. |

Related, not in this file's scope: [Cao and Grossberg 2012](https://doi.org/10.1016/j.neunet.2011.10.010) (spiking version of the stereo model, eqs 23, 31, 32 and 36 seen) and [Grossberg 2007](https://doi.org/10.1016/s0079-6123(06)65006-1) (review). The [survey](../README.md) lists both.

## Capability

The 3D LAMINART claim, as the T3 text states it, is that one laminar circuit produces binocular stereopsis, depth-ordered 3D surfaces, closure, and da Vinci stereopsis (a half-occluded region seen by one eye only), and links these to development, learning, grouping and attention [printed, Grossberg 2007 review](https://doi.org/10.1016/s0079-6123(06)65006-1), and [Grossberg 2003, Fig 11](https://doi.org/10.1177/1534582303002001003). The indexed text gives examples of simulated displays (Figures 9 and 10 of [Cao and Grossberg 2005](https://doi.org/10.1163/156856805774406756), figure images not indexed). [inferred] The capability is stated in qualitative form; I found no quantitative benchmark in the indexed text that lamina could test without digitizing figures.

## Layer and pathway structure

Layer roles, from the indexed text (the paper's own terms):

- LGN and V1 blobs: lightness signals from the LGN reach V1 blobs and then V2 thin stripes [printed, section "V2 Monocular Surface Filling-in", summarizing the 2005 model, Cao and Grossberg 2012](https://doi.org/10.1016/j.neunet.2011.10.010).
- V1 and V2 layer 2/3 (bipole cells): the binocular boundary stage. Bipole cells pool collinear boundary evidence across both eyes and across depths [printed, Fang and Grossberg 2009, section on bipole properties in V2 layer 2/3](https://doi.org/10.1163/156856809786618484), and [Cao and Grossberg 2012, section "V2 Monocular Surface Filling-in"](https://doi.org/10.1016/j.neunet.2011.10.010).
- V2 layer 4 (competitive stage): feeds the layer 2/3 bipole stage. The statement is printed in the 2007 texture paper of [Bhatt, Carpenter and Grossberg 2007](https://doi.org/10.1016/j.visres.2007.07.013) (eq A.21, Appendix A, bipole stage), not in a 3D LAMINART paper; I did not find the same sentence in the 3D papers.
- V2 thin stripes: monocular surface filling-in. They receive lightness from the LGN through V1 blobs and binocular boundary signals from V2 layer 2/3 bipole cells, which control monocular filling-in [printed, Cao and Grossberg 2012, section "V2 Monocular Surface Filling-in"](https://doi.org/10.1016/j.neunet.2011.10.010).
- V4: binocular filling-in. The binocular filling-in domain (FIDO, the surface compartment that carries the filled-in signal) receives inputs from both eyes through the LGN [printed, Fang and Grossberg 2009, binocular FIDO text](https://doi.org/10.1163/156856809786618484).
- Depth planes: monocular and binocular cells are indexed by depth d. Boundary and surface signals at each depth are competitive across depths (depth-competition cell g, Fig 16 caption) [printed, Grossberg, Kuhlmann and Mingolla 2007](https://doi.org/10.1016/j.visres.2006.10.024).
- Surface feedback to layer 2/3 and layer 4: the surface stage sends feedback back to the boundary stage, which the text calls surface-boundary feedback [printed, Cao and Grossberg 2005, figure caption](https://doi.org/10.1163/156856805774406756).

Pathways in the paper's names:

- Pruning: the pruning signal of the monocular FIDO ([Grossberg and Yazdanbakhsh 2005](https://doi.org/10.1016/j.visres.2005.01.006), eq 38 and Figure 8) inhibits the second-order binocular cell y^(2) at the depth where the pruned signal lies [printed, Grossberg and Yazdanbakhsh 2005, which also gives upsilon = 0.20 and delta = 10 for eqs 19 and 20](https://doi.org/10.1016/j.visres.2005.01.006).
- Disparity filter: a disparity filter suppresses groupings that correspond to false matches, using an equation like eq 27 of [Grossberg and Yazdanbakhsh 2005](https://doi.org/10.1016/j.visres.2005.01.006) [printed, text citing eq 27].
- Spread and blocking in the binocular FIDO: the spread scale delta = 2000 and the blocking scale rho = 200 appear in [Cao and Grossberg 2005](https://doi.org/10.1163/156856805774406756), eqs A42 and A43 [printed].

The depth-to-depth pathways for the slanted and curved surfaces of [Grossberg and Swaminathan 2004](https://doi.org/10.1016/j.visres.2003.12.009) are numbered in that paper's text and kernels (W^n, in the kernel definitions printed with eq 27 and Fig 9), and I did not map them to layers.

## Equations

| Paper | What is printed (seen) | Status |
| --- | --- | --- |
| [Grossberg and Swaminathan 2004](https://doi.org/10.1016/j.visres.2003.12.009) | Numbered equations including eq 62 (the angle M of a disparity-gradient kernel) and the definitions of the W kernels in the bipole and surface stages | Printed in the indexed text. Not checked for completeness. |
| [Grossberg and Yazdanbakhsh 2005](https://doi.org/10.1016/j.visres.2005.01.006) | Eqs 19, 20 (pruning rule), 27 (the cross-depth weight m_dd' = 1.3 for near to far), eqs 11 and 12 (V1 binocular stage), eq 40 (binocular FIDO equation) | Printed. Equation 27 is printed with its parameter. |
| [Cao and Grossberg 2005](https://doi.org/10.1163/156856805774406756) | Appendix A42, A43 (spread and blocking with delta = 2000, rho = 200), A48 (the V4 combination of monocular lightness signals from the two eyes) | Printed. The appendix is long (A1 to A48); this survey read only the sections named. |
| [Grossberg, Kuhlmann and Mingolla 2007](https://doi.org/10.1016/j.visres.2006.10.024) | Appendix eqs A39 (a term that combines E_ijks, at scale s, with U_ijkd, at depth d) and A41 (the Gaussian kernel A_ij with sigma_x and sigma_y) | Printed in the appendix. A39's full form was not read. |
| [Grossberg and Howe 2003](https://doi.org/10.1016/s0042-6989(03)00011-7) | Not checked | Unknown here. |

Garbling: several equations in T3 contain image-only symbols or rendering artifacts, for example the Figure 10 and Figure 9 displays. The [Cao and Grossberg 2005](https://doi.org/10.1163/156856805774406756) appendix equations come through as LaTeX in the T3 text, so I trust their structure more than their typography.

[inferred] The printed set is probably not complete for the full 3D model. The parameter lists the indexed text gives for each stage are partial, and I did not find a single table of all constants across the 2003 to 2007 papers.

## Parameters

Printed with values, from what this survey read: spread delta = 2000 and blocking rho = 200 ([Cao and Grossberg 2005](https://doi.org/10.1163/156856805774406756), A42 and A43); cross-depth weight m = 1.3 for near to far ([Grossberg and Yazdanbakhsh 2005](https://doi.org/10.1016/j.visres.2005.01.006)). The binocular FIDO equation (eq 40 of [Grossberg and Yazdanbakhsh 2005](https://doi.org/10.1016/j.visres.2005.01.006)) carries the constants alpha_bf and U_bf. Their values were not found in the chunks read.

Not printed in the sections read: the full table of constants, the kernel widths for every stage, and the number of depth planes used in each simulation.

## Authors' code

None in the [lab's local code mirror](https://sites.bu.edu/steveg/software). The mirror holds `telos/` and `hong-grossberg-2004-lightness/` only. Those are for other circuits.

## lamina status and records

Not built. The binocular and depth stages are absent from the `cortical` packages. The only stereo reference in `src/main/java/com/hellblazer/lamina/cortical` is the [package note in `fillingin/package-info.java`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/fillingin/package-info.java), and it is about the monocular filling-in stage. The LAMINART circuit (see [laminart.md](laminart.md)) gives the layer 2/3 boundary that the filling-in stage uses, but that boundary is monocular.

Any work toward 3D LAMINART would start from `laminart` (the layer 2/3 bipole and layer 4 stages) and `fillingin` (the gated diffusion), with the binocular and depth stages new. The [survey](../README.md)'s shortlist ranks this circuit second for that reason.

## Open questions

1. The equations of [Grossberg and Howe 2003](https://doi.org/10.1016/s0042-6989(03)00011-7) were not read. That paper is the stereopsis base for the 2005 and 2007 models, and its equations should be checked before any binocular stage is built.
2. The full constant table for the 2004 to 2007 papers is not assembled. The values above are the ones seen; the others are not in this survey.
3. The depth-to-depth and slant stages of [Grossberg and Swaminathan 2004](https://doi.org/10.1016/j.visres.2003.12.009) are not mapped to layers or to the kit's terms.
4. Whether the monocular and binocular boundary cells in these papers share the LAMINART layer 2/3 equations is an inference from the common bipole description. The equations were not compared term by term.
5. The 2005 and 2007 papers' figure-level results (Figures 9 and 10 in [Cao and Grossberg 2005](https://doi.org/10.1163/156856805774406756)) are images in T3 and cannot be checked from the text.
