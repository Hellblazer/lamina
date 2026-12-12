# LAMINART (Raizada and Grossberg; Grossberg and Williamson; Grossberg and Raizada)

Status: printed in T3 for the layer equations ([Raizada and Grossberg 2001](https://doi.org/10.1080/13506280143000070), Visual Cognition, eqs 1 to 23, per the [RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md) reading); the appendix and the parameter tables were not checked by this survey. Equations are printed in the 2001 text, with the typo and gaps listed below.
lamina: built (package `cortical.laminart`, the default setting is the printed circuit). The capability bar is met at K = 2 on `core5-cg4` since [c10b7c5](https://github.com/Hellblazer/lamina/commit/c10b7c5) (2026-12-12); the printed parameters do not reproduce Figures 4c and 5c.

Claim tags: [printed] the statement or equation appears in an indexed source (T3 chunk id or document title given); [measured] a lamina record or a run in this repository produced it (path given); [inferred] my reasoning, with its basis stated.

## Papers

| Paper | Venue, identifier | Link | Notes |
| --- | --- | --- | --- |
| [Raizada and Grossberg 2001](https://doi.org/10.1080/13506280143000070) | Visual Cognition 8:431-466; doi [10.1080/13506280143000070](https://doi.org/10.1080/13506280143000070) | [doi](https://doi.org/10.1080/13506280143000070) | The model paper. Its equations are the ones lamina transcribed ([RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md)). The indexed text has eq 15 (V2 layer 6) and the LGN terms (eqs 4 to 7). |
| [Raizada and Grossberg 2001](https://doi.org/10.1080/13506280143000070) tech report | Titled RaizadaGrossberg-TR-2001-CerCor | none | Same content family as the 2003 paper below, not the Visual Cognition text. Not checked line by line. |
| [Raizada and Grossberg 2003](https://doi.org/10.1093/cercor/13.1.100) | Cerebral Cortex 13:100-113; doi [10.1093/cercor/13.1.100](https://doi.org/10.1093/cercor/13.1.100) | [doi](https://doi.org/10.1093/cercor/13.1.100) | The byline of the 2003 article is not in T3. Crossref lists R. D. S. Raizada as sole author. A 2003 citing paper in T3 ("Consciousness CLEARS the Mind") prints Raizada and Grossberg, and the T3 copy of the 2001 technical report has the same title. The author list is unsettled and is for Sam. The 2003 year is right. |
| [Grossberg and Raizada 2000](https://doi.org/10.1016/s0042-6989(99)00229-1) | Vision Research 40:1413-1432; doi [10.1016/s0042-6989(99)00229-1](https://doi.org/10.1016/s0042-6989(99)00229-1) | [doi](https://doi.org/10.1016/s0042-6989(99)00229-1) | Attention and contrast-sensitive grouping in the same circuit. The indexed text gives the layer 6 and layer 2/3 pathways in prose. |
| [Grossberg and Williamson 2001](https://doi.org/10.1093/cercor/11.1.37) | Cerebral Cortex 11:37-58; doi [10.1093/cercor/11.1.37](https://doi.org/10.1093/cercor/11.1.37) | [doi](https://doi.org/10.1093/cercor/11.1.37) | Journal version, indexed 2026-12-12. Development of the horizontal and interlaminar connections. The indexed text has the title match. |
| Grossberg and Williamson, tech reports | GrossbergWilliamson-TR-2000 and -TR-1998 | [2000 report](http://techlab.bu.edu/files/resources/articles_cns/GroWil2000.pdf) | Eqs 16 and 17 (pooled simple-cell signal) and eqs 20 and 21 (layer 4) are in the indexed 2000 report. The 1998 report has eqs 16 to 19 and no stable link. |

Two catalog defects. The catalog record for the 2000 technical report reads [Grossberg and Williamson 2001](https://doi.org/10.1093/cercor/11.1.37) and its chunks are that paper's text, but its file path points to a missing file named "Neural-network models of learning and memory: leading questions and an emerging framework". The catalog record for the Cerebral Cortex copy is the same paper. Both are listed in [`sources.md`](../sources.md) under catalog defects. The T3 metadata for the Visual Cognition and Cerebral Cortex 2003 records also needs a check before any citation is built from it.

## Capability

LAMINART is the Raizada and Grossberg circuit for V1 and V2 that binds contour fragments into groups. The paper's claim is that one set of laminar layers produces perceptual grouping, attention to a grouped object, and orientation-contrast effects [printed, per the lamina record: [RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md) research 1 and the README of [`docs/laminart`](../../../laminart)]. The attention result is the one lamina tests as C3; the grouping result as C2a and C2b ([`docs/laminart/README.md`](../../../laminart/README.md)).

[measured] The lamina verdict ([`docs/laminart/README.md`](../../../laminart/README.md); [47ee844](https://github.com/Hellblazer/lamina/commit/47ee844), 2026-12-10, with C2b revised in [c10b7c5](https://github.com/Hellblazer/lamina/commit/c10b7c5), 2026-12-12): at the printed parameters the circuit does not reproduce the paper's Figures 4c and 5c. On the setting `core5-cg4`, which moves five levers off print, at K = 2 (the paper's own orientation count) the circuit holds stable rest (C1), contour completion (C2a), attention (C3) and the Figure 1b and 3e orderings (C4). The path-among-distractors test (C2b) was not met on the first stimulus (c2b3, not matched in drive) and is met on the redesigned stimulus c2b4 (n = 24, all three contrasts above zero; [`docs/laminart/capability/README.md`](../../../laminart/capability/README.md)). The capability bar is met at K = 2. The six-plane build (lamina-jho) had three code defects, so its failure is no evidence about more planes.

## Layer and pathway structure

The paper's terms are used here, with the layer roles as the layer-roles table will read them.

Layer roles (V1 and V2 each have the same set):

- LGN (lateral geniculate nucleus, the relay before cortex): simple-cell signals are pooled into one signal per position and orientation, called C_ijk in the paper's notation. The LGN is inside the loop: eqs 6 and 7 build the on-center and off-surround inputs A and B from layer 6 x ([RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md) research 1, page 21 of the printed copy).
- Layer 6 (x): solved at equilibrium (eqs 14 and 15). Layer 6 of V2 has the same form as V1 with an extra term from V2 (V21 x^V2) [printed, Raizada and Grossberg 2001, eq 15](https://doi.org/10.1080/13506280143000070).
- Layer 4 (y, the pyramidal cells that receive the LGN input): excited by the pooled LGN signal C_ijk, with an excitatory on-center input from layer 6 and a Gaussian-filtered off-surround input from layer 6 [printed, Grossberg and Williamson 2001, eqs 20 and 21](https://doi.org/10.1093/cercor/11.1.37). Solved at equilibrium (eqs 17 and 18, page 24 of [Raizada and Grossberg 2001](https://doi.org/10.1080/13506280143000070)) [printed, per [RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md)].
- Layer 2/3 (z): the boundary and grouping layer. Its cells receive long-range excitation from other layer 2/3 cells with collinear receptive fields, called F(z) in the paper and "bipole" in later Grossberg papers [printed, Grossberg and Raizada 2000, text on bipole excitation](https://doi.org/10.1016/s0042-6989(99)00229-1). Equations 19 to 21 give its inhibition through interneurons; equation 20 has a sum over orientations r and equation 21 does not ([RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md)).

Pathways (the paper's names where it has them):

- Layer 6 to layer 4: on-center and off-surround. [RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md) records that eq 17 makes this path driving and the Figure 4 caption makes it modulatory. The records I read do not say which reading the kit uses (see the Open questions).
- Layer 4 to layer 2/3: the pooled layer 4 signal feeds the layer 2/3 cell as C.
- Layer 2/3 to layer 2/3: the long-range bipole excitation F(z).
- Interareal feedback: V2 layer 6 back to V1 layer 6 through the V21 term, and the attention term (att) added to the layer 6 and layer 2/3 inputs [printed, Raizada and Grossberg 2001, eq 15](https://doi.org/10.1080/13506280143000070). In the attention runs with V1 alone, the V2 term is replaced by a two-dimensional Gaussian spread [printed, Grossberg and Raizada 2000, eqs 15 and 16](https://doi.org/10.1016/s0042-6989(99)00229-1).

The layer 2/3 to layer 6 path, and the interareal path from V2 layer 2/3 to V1, were not checked in this survey.

## Equations

Status by source:

| Equations | Where printed | Status |
| --- | --- | --- |
| eqs 1 to 23 | [Raizada and Grossberg 2001](https://doi.org/10.1080/13506280143000070) (eq 15 and the LGN terms, eqs 4 to 7, in the indexed text; eqs 20 and 21 are [Grossberg and Williamson 2001](https://doi.org/10.1093/cercor/11.1.37)) | Printed. [RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md) transcribed them and read the page images (a rendering of the PDF, not the T3 text). |
| Layer 6 (14, 15), layer 4 (17, 18), layer 2/3 (19 to 21) | same | Printed. Eq 15 is in the indexed text. |
| Kernels W and H, and the T values | figures and text | [RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md): the W and H kernels are printed only as figures. Their scale and shape are readings, classed as I (not printed). |

Garbling, errors and gaps in the printed set [documented, per [RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md) research 1]:

- Eq 3 prints (q - i)^2 where the Gaussian needs (q - j)^2. The kit uses the correct form.
- Eq 7 prints x indexed by the output cell (i, j), which gives B no spatial spread. The kit reads it as x_pqk under the same Gaussian as eq 3, with sigma 1. This is a class I reading.
- Eq 21 has no sum over r, while eq 20 has one. The kit reads the sum over T- rows in eq 21 as the text describes ("interneurons at the same position but of all orientations"). This is a class T reading.
- The layer 6 to layer 4 path is driving in eq 17 and modulatory in the Figure 4 caption ([RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md) Gap 5, documented).

Equation 10 prints sigma2 = 0.5 (page 22) [printed, [RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md)].

[inferred] The printed set is complete enough to build the layer equations, because the kit already expresses eqs 1 to 23 and the transcription audit ([`docs/laminart/audit/laminart-implementation-audit.md`](../../../laminart/audit/laminart-implementation-audit.md)) found no transcription defect. The audit's verdict is the lamina record, not an independent check of the paper's text.

## Parameters

Printed in the paper, per [RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md): parameters for the LGN, simple cells, layer 6, layer 4, layer 2/3 and V2 ([RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md) research 1). This file does not restate their values; the lamina constants are in `LaminartCircuit` (PSI, THETA_F, LAMBDA, PHI, A_M and the T matrices T_PLUS and T_MINUS).

Not printed: the kernel shapes of W and H (figures only). The lamina setting `core5-cg4` moves five levers off print: the W+ and W- scales, the H scales for V1 and V2, the T+ scales for V1 and V2, the T- scale, psi, gamma, lambda, phi, and the C gain. The `LaminartCircuit.Options` record holds them ([src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java](https://github.com/Hellblazer/lamina/blob/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java)). Each lever is an engineered departure from print; the setting was chosen to pass the capability tests, not from a figure value that the paper prints.

Time step: one global dt of 0.1 with the fastest population set by s [measured, [RDR-095 Phase 0 Steps 2 and 3](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md#key-discoveries)].

## Authors' code

None for LAMINART. [RDR-100](../../../rdr/RDR-100-printed-equations-as-the-spec.md) (gap 1) records that no original simulation code survives for LIST PARSE, KG14, cARTWORD or LAMINART, and that the relevant theses are embargoed or not online. The lab code mirror holds [`telos/`](http://ccsrv1.psych.indiana.edu/cclab/images/cclab_files/telos_gpl.tar.gz) and [`hong-grossberg-2004-lightness/`](https://simonhong.org/uploads/VisionModel.zip) only, each linked to its public archive. Nothing from the mirror bears on this circuit.

## lamina status and records

Built in [`src/main/java/com/hellblazer/lamina/cortical/laminart/`](https://github.com/Hellblazer/lamina/tree/2f7457b293c113109bf180e8cd4b8221011f3da7/src/main/java/com/hellblazer/lamina/cortical/laminart/): `LaminartCircuit`, `LaminartCore5Cg4`, `LaminartFrontEnd`, `LaminartKernels`, `LaminartLattice`, `LaminartOrientations`. The circuit is an assembly on the kit (the layer and pathway kit in `cortical.kernel`, `cortical.pathway`, `cortical.layer`, `cortical.module`).

Records, in order:

- [RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md) (LAMINART on the laminar kit), closed 2026-12-07. It transcribed eqs 1 to 23, ran the Phase 0 digitizing and dt checks, and set the K-numbered kit changes.
- [RDR-096](../../../rdr/RDR-096-laminart-v2-bifurcation-and-the-unprinted-difference.md) (bifurcation and the unprinted difference): inconclusive. [RDR-097](../../../rdr/RDR-097-laminart-circuit-defects-behind-the-shape-misses.md) (circuit defects behind the shape misses) and [RDR-098](../../../rdr/RDR-098-laminart-combined-levers-w-minus-and-stable-states.md) (combined levers, w minus and stable states): not found. Records in [`docs/laminart/rdr-096/`](../../../laminart/rdr-096/) to `rdr-098/`.
- [RDR-100](../../../rdr/RDR-100-printed-equations-as-the-spec.md) (printed equations as the spec), accepted 2026-12-09. It set the bar as capability tests rather than figure reproduction.
- [RDR-101](../../../rdr/RDR-101-laminart-at-twelve-orientations-with-cross-orientation-controls.md) (LAMINART at twelve orientations), status deferred: K = 2 meets the capability bar and twelve orientations are an extension nothing depends on.

The survey's statement that lamina builds LAMINART at the paper's two orientations and meets its capability bar is right as of [c10b7c5](https://github.com/Hellblazer/lamina/commit/c10b7c5). The `laminart` README and the capability record said the bar was not met until they were corrected on 2026-12-12.

Verification of the kit's transcription: [`docs/laminart/audit/laminart-implementation-audit.md`](../../../laminart/audit/laminart-implementation-audit.md) and the README report that the FP64 copy agrees with the kit to 2.4e-5 [measured, README].

## Open questions

1. Whether the layer 6 to layer 4 path is driving or modulatory. Eq 17 says driving; the Figure 4 caption says modulatory. The kit's reading is the driving one (`Layer4` has no modulatory slot; [RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md) Gap 5 holds the question open). No run uses a modulatory reading. The matching study ([`docs/laminart/matching/README.md`](../../../laminart/matching/README.md)) measured the driving circuit: the prime alone leaves layer 2/3 below threshold (property 1 holds), and the matched-input enhancement is partial (layer 4 y falls 3.4%), and the suppression of an unmatched input shows only within a few pixels of the primed centre. Beads lamina-0v8 and lamina-xf8 hold the follow-ups (more controls; the print-setting run).
2. The printed Fig 4c and Fig 5c are not reproduced at the printed parameters. [RDR-096](../../../rdr/RDR-096-laminart-v2-bifurcation-and-the-unprinted-difference.md) to [RDR-098](../../../rdr/RDR-098-laminart-combined-levers-w-minus-and-stable-states.md) searched for the difference and did not find it. The records do not show whether the figure values themselves are digitizable enough to test the search ([RDR-095](../../../rdr/RDR-095-laminart-on-the-laminar-kit.md) research 3 lists the figure values as not yet digitized for Figure 4 and 5).
3. The appendix of the Visual Cognition paper and the 2003 Cerebral Cortex paper were not read in this survey. The 2003 paper's T3 metadata is wrong (see the catalog defect above).
4. The layer 2/3 to layer 6 path and the V2 to V1 layer 2/3 path are not in the survey's check.
5. The Raizada 2002 thesis that [RDR-100](../../../rdr/RDR-100-printed-equations-as-the-spec.md) names as embargoed is the source of the layer parameters that the paper cites. Its status is unchecked here.
