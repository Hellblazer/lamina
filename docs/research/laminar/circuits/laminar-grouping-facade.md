# Laminar grouping and FACADE (Ross, Grossberg and Mingolla; Kelly and Grossberg; Grossberg and Mingolla; Grossberg and Pessoa; Grossberg)

Status: partly printed in T3. The 1985 and 1987 boundary-contour papers are indexed; the 1987 paper's appendix with the boundary contour system equations is in T3. The [2000 Ross, Grossberg and Mingolla paper](https://doi.org/10.1016/s0893-6080(00)00040-x) is indexed and its equations were not read here. [Kelly and Grossberg 2000](https://doi.org/10.3758/bf03212158) is in T3 as document e6bfd466.
lamina: partly built. The boundary stage that the filling-in code uses comes from LAMINART ([`LaminartBoundary`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/fillingin/LaminartBoundary.java)), not from a FACADE or boundary contour system implementation. No code implements the Ross et al. layers.

Claim tags: [printed] the statement or equation appears in an indexed source (T3 chunk id or document title given); [measured] a lamina record or a run in this repository produced it (path given); [inferred] my reasoning, with its basis stated.

## Papers and tumblers

| Paper | Venue, identifier | Notes |
| --- | --- | --- |
| [Ross, Grossberg and Mingolla 2000](https://doi.org/10.1016/s0893-6080(00)00040-x) | Neural Networks; doi 10.1016/s0893-6080(00)00040-x | "Visual cortical mechanisms of perceptual grouping: interacting layers, networks, columns, and maps." Indexed 2026-12-08. Equations not read. |
| [Kelly and Grossberg 2000](https://doi.org/10.3758/bf03212158) | Perception and Psychophysics 62:1596-1618; doi 10.3758/bf03212158 | In T3 as document e6bfd466 (67 chunks): technical report CAS/CNS-98-026 of the paper, read in full. Its appendix defining the model equations is not in the indexed text, and the main text prints no equations. The T3 copy gives pages 1596-1619 and the file gives 1596-1618; both are unverified against Crossref. |
| [Grossberg and Mingolla 1985](https://doi.org/10.3758/bf03198851) | Perception and Psychophysics 38:141-171; doi 10.3758/bf03198851 | "Neural dynamics of perceptual grouping: textures, boundaries, and emergent segmentations." Indexed. Equations not read. |
| [Grossberg and Mingolla 1987](https://doi.org/10.1016/s0734-189x(87)80015-4) | Boundary webs, illuminants and shape-from-shading (1987; DOI not resolved here) | Indexed 2026-12-11. Contains "Appendix: Boundary Contour System Equations". |
| [Grossberg and Pessoa 1998](https://doi.org/10.1016/s0042-6989(97)00180-6) | Vision Research 38:2657-2684; doi 10.1016/s0042-6989(97)00180-6 | Texture segregation, surface representation, and figure-ground separation. Indexed 2026-12-11. T3 metadata gives the year 1998 and no venue; the venue is from Crossref. |
| [Grossberg 1994](https://doi.org/10.3758/bf03206880) | 3-D vision and figure-ground separation by visual cortex; Perception and Psychophysics 55:48-120 | The page range is from the reference list of [Cao and Grossberg 2005](https://doi.org/10.1163/156856805774406756) in T3, not from the 1994 record. The T3 copy b5aa9f1b was read in full. It has no equations and reuses earlier simulations. It names the stages: BCS filter, end cuts, bipoles, binocular filter, FCS shunting syncytia gated by BCS, and FIDOs in opponent pairs. Its loci are V4 (binocular FIDO), and V2 interstripe and thin stripe. |

The survey's table gives the appendix equations to the 1985 paper. The appendix that T3 holds is the 1987 paper's. Whether the 1985 paper has its own equation appendix was not checked.

## Capability

The survey describes Ross et al. 2000 as the laminar version of the perceptual grouping model, with interacting layers, columns and maps. I identified the paper in T3 by its title and author block and did not read its text, so the capability claim is the survey's, not checked here.

The 1985 and 1987 papers are the monocular boundary contour system (BCS, the grouping stages) and feature contour system (FCS, the filling-in stages). T3 has the 1987 appendix that defines the BCS equations; its content was not read. [Grossberg and Pessoa 1998](https://doi.org/10.1016/s0042-6989(97)00180-6) describes its model as a context-sensitive grouping and 3-D surface representation that simulates texture percepts [printed, that paper's abstract text].

The survey says FACADE, in its non-laminar form, is the source of the 3D LAMINART surface stages. That statement was not checked against a T3 sentence.

## Layer and pathway structure

The layer roles of Ross et al. 2000 were not read in this survey. The layer 2/3 bipole stage and the layer 4 competitive stage are described in T3 texts of 2007 by Bhatt, Carpenter and Grossberg and in [Grossberg's 2007 review](https://doi.org/10.1016/s0079-6123(06)65006-1) (see [3d-laminart.md](3d-laminart.md)). [inferred] Ross et al. probably uses the same stage names, since it and the LAMINART papers address the same grouping circuit. Neither the citation pattern nor the stage names were checked against the Ross et al. text.

The 1987 appendix names the BCS stages in its equations. The stage names and their order were not read, so the list of stages is not given here.

## Equations

| Source | Status |
| --- | --- |
| [Grossberg and Mingolla 1987](https://doi.org/10.1016/s0734-189x(87)80015-4), "Appendix: Boundary Contour System Equations" | Present in T3. The stages are defined "below" in the appendix. The equations were not read in this survey. |
| [Grossberg and Mingolla 1985](https://doi.org/10.3758/bf03198851) | Indexed, equations not read. |
| [Ross, Grossberg and Mingolla 2000](https://doi.org/10.1016/s0893-6080(00)00040-x) | Indexed, equations not read. The survey says they are numbered in the text. Not confirmed. |
| [Kelly and Grossberg 2000](https://doi.org/10.3758/bf03212158) | In T3 (e6bfd466). The main text prints no equations, and the appendix defining the model equations is not in the indexed text. |
| [Grossberg and Pessoa 1998](https://doi.org/10.1016/s0042-6989(97)00180-6) | Indexed, equations not read. |

Garbling: the 1987 appendix uses the text extraction of a 1987 journal, so symbols may be lost; this was not checked.

The survey says "numbered equations (1985 appendix, 2000 text)". Neither claim was confirmed in this survey: the appendix found is the 1987 paper's, and the 2000 text's equations were not read.

## Parameters

Not read. The BCS parameters are in the 1985 and 1987 papers' appendices or text, not in a table this survey checked. No parameter values are given here, to avoid inventing them.

## Authors' code

None in the lab's local code mirror for FACADE or the BCS. The mirror holds `telos/` and `hong-grossberg-2004-lightness/`. The second has a filling-in source file, covered in [lightness-filling-in.md](lightness-filling-in.md), not the boundary contour system.

## lamina status and records

- The boundary stage used by the filling-in code is LAMINART's layer 2/3 boundary ([`LaminartBoundary`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/fillingin/LaminartBoundary.java) in `src/main/java/com/hellblazer/lamina/cortical/fillingin`), with the lightness contrast as an alternative ([`LightnessBoundary`](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/fillingin/LightnessBoundary.java)). The [fillingin README](../../../fillingin/README.md) records that the LAMINART boundary is the default since 2026-12-11 (lamina-zlz).
- No class in `cortical` implements the BCS of 1985 or 1987, the FCS, or the Ross et al. columns and maps. The `fillingin` package implements the gated diffusion of Fang and Grossberg 2009, not FACADE.
- [`docs/fillingin/README.md`](../../../fillingin/README.md) uses the FACADE name for the surface stage, but the code uses LAMINART's boundary. The README's language is looser than the code.

Partly built means: the surface stage (filling-in) is built, and its boundary comes from a different circuit than the one the papers in this file describe.

## Open questions

1. The appendix of Kelly and Grossberg 2000 that defines the model equations is not in the T3 text (e6bfd466). Its equations need another source before the model is built from this paper.
2. Whether Ross et al. 2000's layer and column stages map one-to-one onto LAMINART layers 2/3 and 4. The LAMINART circuit is the one lamina built; the Ross et al. circuit is not built, and the difference is not recorded.
3. The equations of the 1985 paper and the 2000 Ross et al. paper were not read. A numbered-equation check is needed before the survey's claim about them is recorded.
4. The 1987 appendix's stage definitions were not compared with the stages in `laminart` or `fillingin`.
5. The survey's note that FACADE's non-laminar form is the source of the 3D LAMINART surface stages was not checked against a T3 sentence.
