# Cao and Grossberg (2004), segment 3 of 4: PDF pages 33 to 48

## Scope
PDF pages 33 to 48 (printed pages 31 to 46). Page 48 is the start of Appendix A. The text layer on PDF page 33 carries only the Figure 17 caption. The section that holds Figures 17 to 20 begins before this segment, on printed page 30 or earlier; the heading is not on these pages. Printed headings on these pages:
- 3.3.2 Contrast variations of the correspondence problem (continues from before; ends on printed 32 and 33 with Figures 18 and 19)
- 3.3.3 The Venetian blind effect (printed 34)
- 3.3.4 Experiments of Gillam et al. (1999) (printed 34 to 38)
- 3.3.5 Stereopsis with opposite-contrast stimuli (printed 38 to 40)
- 4. Discussion (printed 43 to 45)
- Appendix A. Model Equations (printed 46; continues on PDF page 49, outside this segment)

No bibliography pages fall in this segment (references are PDF pages 60 to 63).

The part is the end of the Section 3 simulation set, the Discussion, and the start of the equations. The 3.3 simulations show the enhanced model, with surface-to-boundary feedback from V2 thin stripes to V2 pale-stripe layer 4, explaining correspondence-problem contrast variants, the Venetian blind stereogram, Gillam et al. (1999) da Vinci displays, and polarity-reversed stereograms. The Discussion states two hypotheses and lists predicted and tested consequences. Appendix A gives the membrane equations and the LGN equations with their parameter values.

## Content by section
3.3.2 (tail, printed 33 to 34). The second contrast-variation simulation is Figure 19, where the left bar of the left input has much higher contrast than the other three bars. The authors say the explanation is similar and omit it. The first variation (Figure 18, after Smallman and McKee 1995) is explained by the two strong V1 binocular boundaries suppressing weaker boundaries that share lines of sight through disparity-filter inhibition, with a fixation-plane bias resolving the lower-contrast bar.

3.3.3 Venetian blind effect (printed 34; Figure 20, after Howard and Rogers 1995). A low-frequency grating goes to the left eye and a high-frequency one to the right. Every second left bar corresponds to every third right bar. The authors say the enhanced model explains this as Grossberg and Howe (2003) did, and omit the detail. Figure 20 uses a 30 by 115 grid.

3.3.4 Experiments of Gillam et al. (1999) (printed 34 to 38; Figures 21 and 22). Figure 21: the right eye sees two thin bars, the left eye one thick bar. Subjects report a near thin bar and a far thin bar. The left edge of the thick bar fuses with the left thin bar in the near plane, and its right edge with the right thin bar in the far plane, because same-contrast edges fuse. The unmatched edges stay monocular. Surface-to-boundary feedback, not the disparity filter alone, suppresses the fixation-plane monocular boundaries, so the near and far monocular bars survive. Figure 22 is a variant: the left eye sees one bar, the right three. The middle right bar cannot fuse. The model predicts three surfaces at three depths, as Gillam et al. reported. The authors say this explanation is more consistent than the one in Grossberg and Howe (2003).

3.3.5 Opposite-contrast stimuli (printed 38 to 40; Figures 23 to 25). Figure 23 (after Grossberg and Howe 2003): a black bar to one eye and a white bar to the other, on the same gray background. Subjects report a black bar abutting a white bar in a far plane. The authors say the enhanced model gives a better account than the earlier one. Opposite-polarity edges do not fuse in the model's initial V1 stage, so only the same-polarity pair forms a binocular boundary in the far plane. Surface feedback then removes the other depths. Figure 24 is a variant with black and white bars in corresponding retinal positions. Subjects report no stable surface, and the authors say the explanation is close to the 2003 one and omit it. Figure 25 (after Nakayama and Shimojo 1990, printed as "Simojo" in the caption) uses polarity-reversed da Vinci stimuli. The caption says the explanation is that of the original case in Figure 6, with the right edge of the thick bar fusing with the left edge of the thin bar.

4. Discussion (printed 43 to 45). The authors state two hypotheses.
- (1) Grouping suppresses false matches. Inhibitory interneurons in V2 layer 2/3 realise a disparity filter of line-of-sight inhibition in the pale stripes (Figure 5a). The inhibition has a fixation-plane advantage, which the authors say may develop from expanded cortical receptive fields at the fixation plane. They call this hypothesis new. They also say development of these connections remains future work.
- (2) Surface-to-boundary feedback modulates grouping strength. The authors say it replaces cyclopean inhibition, which Grossberg and Howe (2003) needed. They describe it as previously used for figure-ground data and for one da Vinci case (Grossberg and McLoughlin 1997).
The Discussion lists further claims: connected boundaries must contain filling-in for feedback to reach the boundary stream, and horizontal boundaries are added to all depth planes (Figure 4), a prediction Yazdanbakhsh and Watanabe (2004) tested. It also lists extensions to stratification, transparency and 3D neon colour spreading (Grossberg and Yazdanbakhsh 2003a, 2003b, 2005), slanted and curved surfaces, Necker cube and binocular rivalry (Grossberg and Swaminathan 2004; Yazdanbakhsh and Grossberg 2005), Julesz stereograms (Fang and Grossberg 2004), and a predicted brightness change and watercolour colour mixing across boundary gaps (Tse 2005; Pinna, Brelstaff and Spillmann 2001; Pinna and Grossberg 2005). The authors say testing whether V2 thin-stripe interactions support one filling-in stage is still open. They also say the model is close to processing natural 3D scenes. The habituative transmitter gate (Grossberg 1968, 1969, 1980; Francis, Grossberg and Mingolla 1994; called depressing synapses by Abbott et al. 1997) is said to drive perceptual switches in Necker cube and rivalry stimuli.

Appendix A (printed 46, A1 to A4). The model neuron is a single voltage compartment. The equations are in the Grossberg (1973) and Hodgkin (1964) form. The LGN equations are shunting, with a Gaussian off-surround. The text says a single parameter set was used, and that the same symbol may take different values in different equations. It gives the simulation grid sizes and luminance values. The LGN steady-state solution is on PDF page 49, outside this segment.

## Architecture and mechanisms (in these pages)
- V2 layer 4 receives V1 monocular and binocular boundary signals and feeds V2 layer 2/3 (printed 34, 38).
- V2 layer 2/3 acts as the disparity filter (line-of-sight inhibition) and controls monocular surface filling-in in the V2 thin stripes (printed 34, 38, 43).
- V2 thin-stripe monocular surfaces send surface-to-boundary feedback to V2 layer 4 (printed 34 to 40, 43).
- V1 binocular boundaries (same-polarity fusion) are added to V2 layer 4 (printed 34, 38, 39).
- V4 fills in regions enclosed by connected boundaries (printed 32 to 40).
- A fixation-plane bias favours boundaries in the fixation plane (printed 34, 38).
- Habituative transmitter gates (depressing synapses) in recurrent circuits (printed 44 to 45; text only, not modelled here).
- LGN on-centre off-surround with contrast normalisation (Appendix A, printed 46).

## Equations
| Label | Defines | Equation (from image, PDF 48) | Variables | PDF page |
|---|---|---|---|---|
| (A1) | Single-compartment membrane equation | C_m dv(t)/dt = (E_leak − v(t)) g_leak + (E_excit − v(t)) g_excit(t) + (E_inhib − v(t)) g_inhib(t) | v membrane potential; C_m capacitance; E reversal potentials; g_leak leak conductance; g_excit, g_inhib total excitatory and inhibitory input | 48 |
| (A2) | A1 with C_m = 1, g_leak = A, E_excit = B, E_inhib = −C, E_leak = 0 | dv/dt = −Av + (B − v) g_excit − (C + v) g_inhib | A decay rate; B maximum potential; C minimum potential | 48 |
| (A3) | LGN cell membrane equation | dx^(L/R)_ij/dt = −α x^(L/R)_ij + (β − x^(L/R)_ij) I^(L/R)_ij − x^(L/R)_ij Σ_{p≠i, q≠j} G_pqij I^(L/R)_pq | x LGN potential at (i,j) for left/right pathway; α decay; β maximum potential; I luminance (on-centre); G off-surround kernel | 48 |
| (A4) | Gaussian off-surround kernel | G_pqij = exp(−((p − i)² + (q − j)²) / (2σ²)) | σ kernel size; (p,q) surround position; (i,j) centre | 48 |

No other numbered or displayed equations appear on PDF pages 33 to 48. The inline expressions in Section 3 are not numbered.

## Parameters
| Symbol | Value | Units | Page | Where used |
|---|---|---|---|---|
| α (LGN decay, A3) | 10^-5 | not stated | 48 (printed 46) | LGN equation A3 |
| β (LGN max potential, A3) | 9.9 | not stated | 48 | LGN equation A3 |
| σ (kernel size, A4) | 1.5 | not stated | 48 | Gaussian off-surround G |
| C_m | 1 | — | 48 | Set in A1 to give A2 |
| E_leak | 0 | — | 48 | A1 and A2 |
| Background luminance | 2 | arbitrary | 48 | All simulations |
| Light gray bar luminance | 0.4 | arbitrary | 48 | Figures 6 to 22 |
| Dark gray bar luminance | 0.1 | arbitrary | 48 | Figures 6 to 22 |
| White bar luminance | 40 | arbitrary | 48 | Figures 23 to 25 |
| Black bar luminance | 0.1 | arbitrary | 48 | Figures 23 to 25 |
| Grid, each eye | 30 high by 60 wide | units | 48 | All simulations except below |
| Grid, Figure 17 | 30 by 70 | units | 48 | Figure 17 |
| Grid, Figure 20 | 30 by 115 | units | 48 | Figure 20 |

A, B, C (A2) are named but given no value in these pages. A and B and C are set by the authors as "a single set of parameters", and the text gives no numbers. The text gives E_excit = B, E_inhib = −C and g_leak = A, and these are symbols, not values.

## Figures and tables
- Figure 17 (p. 31, PDF 33): simulation, more complicated variation of Fig. 16. V4 row: three dark bars at the far plane, nothing at the other four planes. Final V2 boundaries: three boxes at far. Left and right inputs: three bars each.
- Figure 18 (p. 32, PDF 34): simulation of a contrast variation of the Smallman and McKee (1995) correspondence problem.
- Figure 19 (p. 33, PDF 35): simulation of a second contrast variation of Smallman and McKee (1995).
- Figure 20 (p. 35, PDF 37): simulation of the Venetian blind effect, Howard and Rogers (1995).
- Figure 21 (p. 36, PDF 38): simulation of the da Vinci display of Gillam et al. (1999).
- Figure 22 (p. 37, PDF 39): simulation of a variation of Figure 21.
- Figure 23 (p. 40, PDF 42): simulation of stereopsis with a polarity-reversed stereogram (Grossberg and Howe 2003).
- Figure 24 (p. 41, PDF 43): simulation of a variation of Figure 23.
- Figure 25 (p. 42, PDF 44): simulation of the polarity-reversed da Vinci stimulus of Nakayama and Shimojo (1990).
All nine figures are model simulations with a schematic layout, not data. Each shows (a) the final V4, V2 and V1 layers and (b) the initial and final surface-to-boundary and monocular surface signals for the right and left inputs. No quantitative data are plotted.

## Simulations
Each simulation uses the same parameter set (Appendix A) and the same five depth planes (very near, near, fixation, far, very far). Inputs are the left and right luminance images on the grid sizes above. The reported result is the final V2 boundaries and the V4 surfaces per depth plane. Figure 17 uses the 30 by 70 grid, Figure 20 the 30 by 115 grid, and Figures 23 to 25 the white and black luminance values.
- Figures 18 and 19: contrast variants of Smallman and McKee (1995); the outer bars differ in contrast. Figure 18 (PDF 34) V4 row: dark surfaces at near and far, a faint one at fixation; the text explains it by fixation-plane bias and line-of-sight inhibition. Figure 19 (PDF 35) V4 row: dark surfaces at near, fixation and far; the authors give no separate explanation, only that it is similar to Figure 18.
- Figure 20: Venetian blind stimulus. Result: the enhanced model gives the same explanation as Grossberg and Howe (2003); the text omits the detail.
- Figures 21 and 22: Gillam et al. (1999) displays. Result: two thin bars at near and far, and three bars at three depths.
- Figures 23 to 25: polarity-reversed stereograms. Result: a black bar abutting a white bar in the far plane (Fig. 23); no stable percept (Fig. 24); the Fig. 6 explanation for Nakayama and Shimojo (1990) (Fig. 25).

## Claims, predictions, limits (as stated by the authors in these pages)
- Claim: grouping in V2 layer 2/3 suppresses false matches through line-of-sight inhibition (hypothesis 1, new).
- Claim: surface-to-boundary feedback replaces cyclopean inhibition (hypothesis 2 consequence).
- Prediction: horizontal boundaries are added to all depth planes; connected boundaries are needed for surface-to-boundary feedback (Yazdanbakhsh and Watanabe 2004 said to have tested it).
- Prediction: watercolour-illusion colour mixing across boundary gaps in bistable transparency.
- Prediction: development of line-of-sight inhibitory connections (future work).
- Limits: the model considers only horizontal and vertical contours and five depth planes (Section 2, outside this segment). The Discussion says the stereogram work has brought the model "to the threshold of being able to process natural 3D scenes". Figures 19 and 20 are explained by reference to an earlier case, and the authors omit their detail. Figure 22 is explained in the text.

## Relations (as printed)
- Builds on and changes: Grossberg and Howe (2003), 3D LAMINART; replaces its cyclopean inhibition.
- Builds on: Grossberg and McLoughlin (1997); McLoughlin and Grossberg (1998) for the disparity filter with line-of-sight inhibition, "but without a laminar interpretation".
- Experiments simulated: Smallman and McKee (1995); Howard and Rogers (1995); Gillam et al. (1999); Nakayama and Shimojo (1990) (printed "shimojo" in text, "Simojo" in caption); Grossberg and Howe (2003) cases.
- Extends: Grossberg (1994, 1997); Kelly and Grossberg (2000) for surface-to-boundary feedback in figure-ground data.
- Related grouping: Grossberg, Mingolla and Ross (1997); Grossberg and Raizada (2000); Grossberg and Williamson (2001); Grossberg and Swaminathan (2004); Yazdanbakhsh and Grossberg (2005); Fang and Grossberg (2004).
- Cited as support: Tse (2005), whose bistable-transparency brightness changes the authors read as consistent with the boundary-gap prediction.
- Appendix A cites Grossberg (1973), Hodgkin (1964), Grossberg and Todorović (1988) for the equations.

## Forward and backward references
- Symbols used here and defined elsewhere: "Section 3.1" (cited at printed 34) is the earlier Nakayama and Shimojo discussion (full_text line 146); "Figure 6" (printed 43) is the original da Vinci case, earlier in the document; "Figure 5a" and "Figure 4" (printed 43, 44) are the laminar circuit diagram and the connected-boundary diagram, earlier in the document (full_text line 96 for Figure 4). Figure 16 and the earlier 3.3 subsections are also earlier; full_text heading lines 138 to 275 cover them.
- Appendix A continues with the LGN steady-state solution and later equations on PDF page 49, and an Appendix B (Obligate Theorem) starts later (full_text line 703).
- Later parts depend on the equations here: Section 3 simulations and Figures 17 to 25 use the parameters given in Appendix A.

## Page log
- page_view: p. 31 (PDF 33) — Figure 17 caption and panels (a) and (b); simulation.
- page_view: p. 32 (PDF 34) — Figure 18 panels (a) and (b), simulation; caption.
- page_view: p. 33 (PDF 35) — Figure 19 panels (a) and (b), simulation; caption.
- page_view: p. 34 (PDF 36) — text of 3.3.2 end, 3.3.3 and the start of 3.3.4.
- page_view: p. 35 (PDF 37) — Figure 20 panels (a) and (b), simulation; caption.
- page_view: p. 36 (PDF 38) — 3.3.4 text on Gillam et al. (1999) and Figure 21 panels, simulation.
- page_view: p. 37 (PDF 39) — Figure 22 panels (a) and (b), simulation; caption.
- page_view: p. 38 (PDF 40) — 3.3.4 Figure 22 explanation text.
- page_view: p. 39 (PDF 41) — 3.3.4 end and 3.3.5 text.
- page_view: p. 40 (PDF 42) — Figure 23 panels (a) and (b), simulation; caption.
- page_view: p. 41 (PDF 43) — Figure 24 panels (a) and (b), simulation; caption.
- page_view: p. 42 (PDF 44) — Figure 25 panels (a) and (b), simulation; caption.
- page_view: p. 43 (PDF 45) — 3.3.5 end and 4. Discussion, hypothesis 1 and 2 text.
- page_view: p. 44 (PDF 46) — Discussion, cited extensions (transparency, Necker cube, Julesz).
- page_view: p. 45 (PDF 47) — Discussion, habituative transmitters and Julesz stereograms; end of Discussion.
- page_view: p. 46 (PDF 48) — Appendix A heading, equations A1 to A4, LGN and parameter text (rendered at 200 dpi).
Bibliography: none in this segment.

## Segment check
Counted on the page images, PDF 33 to 48. Equations: four numbered (A1 to A4, all on PDF 48); none on 33 to 47. Headings: 3.3.2 tail, 3.3.3, 3.3.4, 3.3.5, 4 Discussion and Appendix A are all in the note. Figures: nine (17 to 25), all in Simulations. Parameter values: all in the Parameters section that are on these pages.

Added: nothing. Equation rows already present for A1 to A4 match the page.

Checked against the page image (18 items): A1, A2, A3 and A4 with every term, sign, index and the p≠i, q≠j sum range (4); α = 10^-5, β = 9.9, σ = 1.5, C_m = 1, E_leak = 0, background 2, light gray 0.4, dark gray 0.1, white 40, black 0.1, grid 30 by 60, Figure 17 grid 30 by 70, Figure 20 grid 30 by 115 (11); Figures 17, 22 and 25 descriptions (3).

Corrected: Figure 17 description. Old: "Schematic of five depth planes with V4, V2 and V1 layers, right and left inputs." New: "V4 row: three dark bars at the far plane, nothing at the other four planes. Final V2 boundaries: three boxes at far. Left and right inputs: three bars each." The old wording was generic and did not say what the figure shows.

Not checked in this pass: Figures 18, 19, 20, 21, 23 and 24 (their Result lines rest on the text), and the Page log descriptions for PDF 34 to 47 other than those above.

Page log: complete. Sixteen lines for PDF 33 to 48 (printed 31 to 46), none missing.
