# 3D LAMINART (Grossberg and Howe; Cao and Grossberg; Grossberg and Swaminathan; Grossberg and Yazdanbakhsh; Grossberg, Kuhlmann and Mingolla)

Status: partly printed in T3. Equations are seen for [Grossberg and Swaminathan 2004](https://doi.org/10.1016/j.visres.2003.12.009) (numbered equations and kernel definitions), [Grossberg and Yazdanbakhsh 2005](https://doi.org/10.1016/j.visres.2005.01.006) (eqs 19, 20, 27 and the binocular filling-in domain equation), [Cao and Grossberg 2005](https://doi.org/10.1163/156856805774406756) (appendix eqs A28, A29, A35, A42, A43, A46 to A50) and [Grossberg, Kuhlmann and Mingolla 2007](https://doi.org/10.1016/j.visres.2006.10.024) (appendix, eqs A39, A41). [Grossberg and Howe 2003](https://doi.org/10.1016/s0042-6989(03)00011-7) was read in full; its Appendix A (A1 to A22) gives the constants, and the disparity filter is at A14 and A15.
lamina: not built. No package in `src/main/java/com/hellblazer/lamina/cortical` implements binocular stages, disparity, or depth-indexed filling-in.

Claim tags: [printed] the statement or equation appears in an indexed source (T3 chunk id or document title given); [measured] a lamina record or a run in this repository produced it (path given); [inferred] my reasoning, with its basis stated.

## Papers and tumblers

| Paper | Venue, identifier | Notes |
| --- | --- | --- |
| [Grossberg and Howe 2003](https://doi.org/10.1016/s0042-6989(03)00011-7) | Vision Research; doi 10.1016/s0042-6989(03)00011-7 | "A laminar cortical model of stereopsis and three-dimensional surface perception." The base of the binocular stages. Read in full; Appendix A (A1 to A22) gives the constants, and Appendix B states the ordering 0 < beta < gamma2 < alpha < gamma2 + beta. |
| [Grossberg and Swaminathan 2004](https://doi.org/10.1016/j.visres.2003.12.009) | Vision Research 44:1147-1187; doi 10.1016/j.visres.2003.12.009 | Slanted and curved surfaces, development, attention and bistability. Page range from the reference list of Grossberg 2021 (T3). |
| [Cao and Grossberg 2005](https://doi.org/10.1163/156856805774406756) | Spatial Vision 18:515-578; doi 10.1163/156856805774406756 | "Closure and da Vinci stereopsis." Appendix equations A1 to A50 are in the indexed text (chunks for A42, A43, A48). |
| [Grossberg and Yazdanbakhsh 2005](https://doi.org/10.1016/j.visres.2005.01.006) | Vision Research; doi 10.1016/j.visres.2005.01.006 | Stratification, transparency and neon color spreading. Eqs 6 to 12, 19, 20, 27, 35 to 39 and 40 seen. |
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
- Depth planes: monocular and binocular cells are indexed by depth d. The depth indexing is printed in [Grossberg and Yazdanbakhsh 2005](https://doi.org/10.1016/j.visres.2005.01.006) and [Fang and Grossberg 2009](https://doi.org/10.1163/156856809786618484), with three depths at disparity shifts -16, 0 and +16 [printed]. [Grossberg, Kuhlmann and Mingolla 2007](https://doi.org/10.1016/j.visres.2006.10.024) has a depth-competition cell g (Fig 16 caption), but that paper is a monocular model with no disparity filter, so it does not supply the binocular depth-indexed cells.
- Surface feedback to layer 2/3 and layer 4: the surface stage sends feedback back to the boundary stage [printed, Cao and Grossberg 2005, eqs A28, A29 and A46 to A48](https://doi.org/10.1163/156856805774406756); [printed, Grossberg and Yazdanbakhsh 2005, eqs 19, 20 and 35](https://doi.org/10.1016/j.visres.2005.01.006).

No 3-D paper prints the folded 2/3 to 6 to 4 loop in its equations. [Grossberg and Yazdanbakhsh 2005](https://doi.org/10.1016/j.visres.2005.01.006) has layer 6 (eqs 6 to 8) feeding layer 4 through off-surround interneurons m (eqs 9 to 12), and its text describes the loop from layer 2/3, but layer 6 never receives layer 2/3 input in the equations (text only, line 401). Attention enters that paper as a Gaussian input to layer 6 (eq 7) whose sigma is not printed.

Pathways in the paper's names:

- Pruning: the pruning signal p is eq 35 of [Grossberg and Yazdanbakhsh 2005](https://doi.org/10.1016/j.visres.2005.01.006); the paper's text cites it as eq 38, a wrong cross-reference. Eqs 35 to 39 are the surface-to-boundary pruning group. Pruning subtracts delta times p from V2 layer 4 at the farther depths [printed, eqs 19 and 20, with delta = 10 and upsilon = 0.20].
- Disparity filter: Grossberg and Howe 2003 places it in V2 layer 3B (A14, A15). [Cao and Grossberg 2005](https://doi.org/10.1163/156856805774406756) places it in V2 layer 2/3 (A35), with the cyclopean inhibition removed. Eq 27 of [Grossberg and Yazdanbakhsh 2005](https://doi.org/10.1016/j.visres.2005.01.006) is line-of-sight disparity inhibition that acts only on vertical (k = 1) bipole cells: near cells are inhibited by far cells with m = 1.3, and far cells by near cells with m = 2.8 [printed].
- Spread and blocking in V2 thin-stripe monocular filling-in: the spread scale delta = 2000 and the blocking scale rho = 200 appear in [Cao and Grossberg 2005](https://doi.org/10.1163/156856805774406756), eqs A42 and A43, within the appendix group A36 to A45 [printed].

The depth-to-depth pathways for the slanted and curved surfaces of [Grossberg and Swaminathan 2004](https://doi.org/10.1016/j.visres.2003.12.009) are numbered in that paper's text and kernels (W^n, in the kernel definitions printed with eq 27 and Fig 9), and I did not map them to layers.

## Equations

| Paper | What is printed (seen) | Status |
| --- | --- | --- |
| [Grossberg and Swaminathan 2004](https://doi.org/10.1016/j.visres.2003.12.009) | Numbered equations including eq 62 (the angle M of a disparity-gradient kernel) and the definitions of the W kernels in the bipole and surface stages | Printed in the indexed text. The paper omits layers 6 and 4 (T3 text, line 87), uses direct V2 to V1 feedback (eqs 16 and 25), takes attention as an input bias, and has no disparity filter. Printed errors: eq 65 vs eq 71 (P and Q swapped), eq 73 (a sum where the text says a difference), eq 69 (positive exponent), eq 56 ((i+j)^2 where i^2 + j^2 is needed), eqs 58 and 62 (division by zero for some kernels), and eq 49 (H^{Ed} where the text has H^{Eg}). |
| [Grossberg and Yazdanbakhsh 2005](https://doi.org/10.1016/j.visres.2005.01.006) | Eqs 6 to 8 (layer 6), 9 to 12 (off-surround interneurons m), 19 and 20 (pruning, delta = 10, upsilon = 0.20), 27 (line-of-sight disparity inhibition on vertical bipoles, m = 1.3 near to far and 2.8 far to near), 35 to 39 (surface-to-boundary pruning group; p is eq 35), 40 (binocular FIDO equation) | Printed. The layer 6 Gaussian attention input (eq 7) has no printed sigma, and alpha_bf is not printed. |
| [Cao and Grossberg 2005](https://doi.org/10.1163/156856805774406756) | Appendix A28, A29 (surface-to-boundary feedback, alpha_f 1.1, delta 0.2, theta_f 0.03), A35 (disparity filter in V2 layer 2/3), A36 to A45 (thin-stripe monocular filling-in in V2; A42, A43 give delta = 2000 and rho = 200), A46 to A48 (feedback through a Gabor filter on the filled-in output F), A49 and A50 (V4 combination, alpha 1, delta 1000, rho 400) | Printed. The appendix runs A1 to A50; this survey read only the sections named. |
| [Grossberg, Kuhlmann and Mingolla 2007](https://doi.org/10.1016/j.visres.2006.10.024) | Appendix eqs A39 (a term that combines E_ijks, at scale s, with U_ijkd, at depth d) and A41 (the Gaussian kernel A_ij with sigma_x and sigma_y) | Printed in the appendix. A39's full form was not read. |
| [Grossberg and Howe 2003](https://doi.org/10.1016/s0042-6989(03)00011-7) | Appendix A (A1 to A22): LGN alpha = 1e-5, beta = 9.9, sigma = 1.5; Gabor phi = 4.4, tau = 3 pi, sigma = 0.6; layer 3B gamma2 = 4.5, beta = 4; obligate cells gamma1 = 0.29, alpha = 6; V4 gate f = 1000 and h = 10000 (A20 to A22, where the gate's Y is not defined). Disparity filter in V2 layer 3B (A14, A15). Appendix B states 0 < beta < gamma2 < alpha < gamma2 + beta. | Read in full. |

Garbling: several equations in T3 contain image-only symbols or rendering artifacts, for example the Figure 10 and Figure 9 displays. The [Cao and Grossberg 2005](https://doi.org/10.1163/156856805774406756) appendix equations come through as LaTeX in the T3 text, so I trust their structure more than their typography.

[inferred] The printed set is probably not complete for the full 3D model. The parameter lists the indexed text gives for each stage are partial, and I did not find a single table of all constants across the 2003 to 2007 papers.

## Parameters

Printed with values, from what this survey read: spread delta = 2000 and blocking rho = 200 ([Cao and Grossberg 2005](https://doi.org/10.1163/156856805774406756), A42 and A43); cross-depth weights m = 1.3 for near to far and m = 2.8 for far to near ([Grossberg and Yazdanbakhsh 2005](https://doi.org/10.1016/j.visres.2005.01.006), eq 27); the layer 3B, obligate-cell and V4 gate constants of [Grossberg and Howe 2003](https://doi.org/10.1016/s0042-6989(03)00011-7) listed in its equations row. The binocular FIDO equation (eq 40 of [Grossberg and Yazdanbakhsh 2005](https://doi.org/10.1016/j.visres.2005.01.006)) carries alpha_bf and U_bf. The paper does not print alpha_bf, and the value of U_bf was not found in the chunks read.

Not printed in the sections read: the full table of constants, the kernel widths for every stage, and the number of depth planes used in each simulation.

## Authors' code

None in the lab's local code mirror. The mirror holds `telos/` and `hong-grossberg-2004-lightness/` only. Those are for other circuits.

## lamina status and records

Not built. The binocular and depth stages are absent from the `cortical` packages. The only stereo reference in `src/main/java/com/hellblazer/lamina/cortical` is the [package note in `fillingin/package-info.java`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/fillingin/package-info.java), and it is about the monocular filling-in stage. The LAMINART circuit (see [laminart.md](laminart.md)) gives the layer 2/3 boundary that the filling-in stage uses, but that boundary is monocular.

Any work toward 3D LAMINART would start from `laminart` (the layer 2/3 bipole and layer 4 stages) and `fillingin` (the gated diffusion), with the binocular and depth stages new. The [survey](../README.md)'s shortlist ranks this circuit second for that reason.

## Open questions

1. [Grossberg and Howe 2003](https://doi.org/10.1016/s0042-6989(03)00011-7) prints its constants in Appendix A (A1 to A22) and its disparity filter at A14 and A15. Its V4 gate (A20 to A22) uses a Y that the appendix never defines, so that gate needs a source before any binocular stage is built.
2. The full constant table for the 2004 to 2007 papers is not assembled. The values above are the ones seen; the others are not in this survey.
3. The depth-to-depth and slant stages of [Grossberg and Swaminathan 2004](https://doi.org/10.1016/j.visres.2003.12.009) are not mapped to layers or to the kit's terms.
4. Whether the monocular and binocular boundary cells in these papers share the LAMINART layer 2/3 equations is an inference from the common bipole description. The equations were not compared term by term.
5. The 2005 and 2007 papers' figure-level results (Figures 9 and 10 in [Cao and Grossberg 2005](https://doi.org/10.1163/156856805774406756)) are images in T3 and cannot be checked from the text.
