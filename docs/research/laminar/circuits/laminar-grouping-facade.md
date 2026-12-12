# Laminar grouping and FACADE (Ross, Grossberg and Mingolla; Kelly and Grossberg; Grossberg and Mingolla; Grossberg and Pessoa; Grossberg)

Status: partly printed in T3. The 1985 and 1987 boundary-contour papers are indexed; the 1987 paper's appendix with the boundary contour system equations is in T3 (chunk ef6ccf2e). The 2000 Ross, Grossberg and Mingolla paper is indexed (tumbler 1.12.440) and its equations were not read here. Kelly and Grossberg 2000 is not in T3.
lamina: partly built. The boundary stage that the filling-in code uses comes from LAMINART (`LaminartBoundary`), not from a FACADE or boundary contour system implementation. No code implements the Ross et al. layers.

Claim tags: [printed] the statement or equation appears in an indexed source (T3 chunk id or document title given); [measured] a lamina record or a run in this repository produced it (path given); [inferred] my reasoning, with its basis stated.

## Papers and tumblers

| Paper | Venue, identifier | Tumbler | Notes |
| --- | --- | --- | --- |
| Ross, Grossberg and Mingolla 2000 | Neural Networks; doi 10.1016/s0893-6080(00)00040-x | 1.12.440 | "Visual cortical mechanisms of perceptual grouping: interacting layers, networks, columns, and maps." Indexed 2026-12-08. Equations not read. |
| Kelly and Grossberg 2000 | not in T3 | none | No catalog title match, and no content match in T3 for the terms neon color spreading, boundary contour system or contrast-sensitive grouping in 2000. Missing. The brief lists it; it is not in the survey's corpus gaps list either. |
| Grossberg and Mingolla 1985 | Perception and Psychophysics 38:141-171; doi 10.3758/bf03198851 | 1.12.339 | "Neural dynamics of perceptual grouping: textures, boundaries, and emergent segmentations." Indexed. Equations not read. |
| Grossberg and Mingolla 1987 | Boundary webs, illuminants and shape-from-shading | T3 chunk ef6ccf2e (tumbler not looked up) | Indexed 2026-12-11. Contains "Appendix: Boundary Contour System Equations". |
| Grossberg and Pessoa 1998 | Texture segregation, surface representation, and figure-ground separation | T3 chunk 9d00bf37 (tumbler not looked up) | Indexed 2026-12-11. T3 metadata gives the year 1998 and no venue. |
| Grossberg 1994 | 3-D vision and figure-ground separation by visual cortex; Perception and Psychophysics 55:48-120 | T3 chunk 740aec8e (tumbler not looked up) | The page range is from the reference list of Cao and Grossberg 2005 in T3, not from the 1994 record. |

The survey's table gives the appendix equations to the 1985 paper. The appendix that T3 holds is the 1987 paper's (ef6ccf2e). Whether the 1985 paper has its own equation appendix was not checked.

## Capability

The survey describes Ross et al. 2000 as the laminar version of the perceptual grouping model, with interacting layers, columns and maps. I identified the paper in T3 by its title and author block (chunk db3cebe5) and did not read its text, so the capability claim is the survey's, not checked here.

The 1985 and 1987 papers are the monocular boundary contour system (BCS, the grouping stages) and feature contour system (FCS, the filling-in stages). T3 has the 1987 appendix that defines the BCS equations (chunk ef6ccf2e); its content was not read. The 1998 Grossberg and Pessoa paper describes its model as a context-sensitive grouping and 3-D surface representation that simulates texture percepts (chunk 9d00bf37) [printed, that chunk's abstract text].

The survey says FACADE, in its non-laminar form, is the source of the 3D LAMINART surface stages. That statement was not checked against a T3 sentence.

## Layer and pathway structure

The layer roles of Ross et al. 2000 were not read in this survey. The layer 2/3 bipole stage and the layer 4 competitive stage are described in T3 texts of 2007 by Bhatt, Carpenter and Grossberg (chunk e4b1e9a1) and Grossberg's 2007 review (`3d-laminart.md`). [inferred] Ross et al. probably uses the same stage names, since it and the LAMINART papers address the same grouping circuit. Neither the citation pattern nor the stage names were checked against the Ross et al. text.

The 1987 appendix names the BCS stages in its equations (ef6ccf2e). The stage names and their order were not read, so the list of stages is not given here.

## Equations

| Source | Status |
| --- | --- |
| Grossberg and Mingolla 1987, "Appendix: Boundary Contour System Equations" (chunk ef6ccf2e) | Present in T3. The stages are defined "below" in the appendix. The equations were not read in this survey. |
| Grossberg and Mingolla 1985 | Indexed, equations not read. |
| Ross, Grossberg and Mingolla 2000 | Indexed, equations not read. The survey says they are numbered in the text. Not confirmed. |
| Kelly and Grossberg 2000 | Missing from T3. Equations unknown. |
| Grossberg and Pessoa 1998 | Indexed, equations not read. |

Garbling: the 1987 appendix uses the text extraction of a 1987 journal, so symbols may be lost; this was not checked.

The survey says "numbered equations (1985 appendix, 2000 text)". Neither claim was confirmed in this survey: the appendix found is the 1987 paper's, and the 2000 text's equations were not read.

## Parameters

Not read. The BCS parameters are in the 1985 and 1987 papers' appendices or text, not in a table this survey checked. No parameter values are given here, to avoid inventing them.

## Authors' code

None in `/Users/hal.hildebrand/git/grossberg-lab-code` for FACADE or the BCS. The mirror holds `telos/` and `hong-grossberg-2004-lightness/`. The second has a filling-in source file, covered in `lightness-filling-in.md`, not the boundary contour system.

## lamina status and records

- The boundary stage used by the filling-in code is LAMINART's layer 2/3 boundary (`LaminartBoundary` in `src/main/java/com/hellblazer/lamina/cortical/fillingin`), with the lightness contrast as an alternative (`LightnessBoundary`). The fillingin README (`docs/fillingin/README.md`) records that the LAMINART boundary is the default since 2026-12-11 (lamina-zlz).
- No class in `cortical` implements the BCS of 1985 or 1987, the FCS, or the Ross et al. columns and maps. The `fillingin` package implements the gated diffusion of Fang and Grossberg 2009, not FACADE.
- `docs/fillingin/README.md` uses the FACADE name for the surface stage, but the code uses LAMINART's boundary. The README's language is looser than the code.

Partly built means: the surface stage (filling-in) is built, and its boundary comes from a different circuit than the one the papers in this file describe.

## Open questions

1. Kelly and Grossberg 2000 is missing from T3. The brief lists it, and it is cited in 3D LAMINART and FACADE texts. Its record should be found before a citation is built.
2. Whether Ross et al. 2000's layer and column stages map one-to-one onto LAMINART layers 2/3 and 4. The LAMINART circuit is the one lamina built; the Ross et al. circuit is not built, and the difference is not recorded.
3. The equations of the 1985 paper and the 2000 Ross et al. paper were not read. A numbered-equation check is needed before the survey's claim about them is recorded.
4. The 1987 appendix's stage definitions were not compared with the stages in `laminart` or `fillingin`.
5. The survey's note that FACADE's non-laminar form is the source of the 3D LAMINART surface stages was not checked against a T3 sentence.
