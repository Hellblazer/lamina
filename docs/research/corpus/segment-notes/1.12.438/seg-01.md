# 1.12.438 segment 1 of 3: PDF pages 1 to 16

## Scope

Pages 1 to 16 of 47 (Cao and Grossberg, "Stereopsis and 3D surface perception by spiking neurons in laminar cortical circuits: A method for converting neural rate models into spiking models", Neural Networks, in press; submitted December 28, 2010, revised October 16, 2011). Printed headings on these pages:

- Title page, Acknowledgements (p. 1)
- Abstract, Keywords (p. 2)
- 1. Introduction: From rate-based models to spiking models of brain and behavior (p. 3)
  - 1.1 Explaining 3D percepts with laminar cortical models of spiking neurons (p. 3)
  - 1.2 Converting rate models into spiking models for implementation in VLSI chips (p. 3)
  - 1.3 Seven organizational principles for explaining how the brain sees in depth (p. 6), items (1) to (7) on pp. 6 to 11
- 2. Model Description (p. 12)
  - 2.1 to 2.10 (pp. 12 to 15)
- 3. Model simulations (p. 15)
  - 3.1 Variations of da Vinci Stereopsis (p. 15; the simulation is Figure 5 on p. 16)

Pages 1 to 16 hold the introduction, the seven constraints, and the model description in prose. The model's equations (1) to (45) and Tables 1 and 2 are in Section 4, which begins after this segment. The only simulation here is Figure 5. The paper's introduction argues that rate-based models are conceptually easier to develop, cheaper to simulate, and often quantitatively adequate, so spiking dynamics are not rate-limiting for many data, and that a rate model can be converted into a spiking model once its mechanisms are understood. The paper's stated aim is a spiking version of the 3D LAMINART model, called 3D sLAMINART, for embodiment in low-power VLSI chips.

No bibliography pages fall in this segment; references begin at p. 43 (full text, line 621).

## Content by section

Abstract (p. 2). A laminar cortical model of stereopsis and 3D surface perception built from spiking neurons, covering LGN, V1, V2 and V4. It is claimed to simulate the 3D surface percepts of 18 psychophysical experiments, and to give a general method of converting rate models with membrane (shunting) equations into spiking models.

1.1 (p. 3). Three themes are joined: 3D perception through boundaries and surfaces, hierarchical laminar organization of neocortex, and communication by discrete spikes. The model is said to contribute to processing natural scenes with laminar spiking circuits.

1.2 (p. 3). Motivates spiking models by VLSI chips that use spikes to save power and heat, citing the DARPA SyNAPSE program. Cao and Grossberg (2005) is the rate-based 3D LAMINART model, which the authors say quantitatively simulates 18 experiments with one set of parameters and whose cell types all have anatomical and neurophysiological support. Cites Grossberg (1973, 1980) and Hodgkin (1964) for the shunting equations, and Grossberg and Versace (2008) for a SMART model whose spiking dynamics go beyond rate predictions. The SMART paragraph (p. 6) is cited as an example, not as work this paper does.

1.3 (pp. 6 to 11). Seven constraints the circuit embodies:
(1) Same-sign binocular fusion (Howard and Rogers 1995; Howe and Watanabe 2003) reconciled with contrast-invariant boundaries (Grossberg 1994), both through V1 interblob layers 4, 3B and 2/3A. Figure 2 (p. 6).
(2) Contrast magnitude constraint on fusion, via obligate cells in V1 layer 3B (Poggio 1991; McKee et al. 1994). The text reads "obligate" as responding when left and right inputs have approximately equal contrast.
(3) Correspondence problem: the authors argue the unique-matching rule (Grimson 1981; Marr and Poggio 1976) fails in Panum's limiting case (Gillam et al. 1995; McKee et al. 1995; Panum 1858). The model encourages unique matches through a disparity filter (Grossberg and McLoughlin 1997; McLoughlin and Grossberg 1998) that uses inhibition between cells at different depths. Figure 3 (p. 7).
(4) Monocular-binocular interface: monocular boundary outputs are added to all depth planes in V2 pale stripes along their lines of sight, possibly in layer 4 (Grossberg 1994, 1997; Grossberg and Howe 2003). Cites Smallman and McKee (1995) and McKee et al. (1994) for monocular-binocular interactions.
(5) 3D perceptual grouping by layer 2/3 pyramidal cells in V2 pale stripes: collinear long-range excitation with disynaptic inhibition gives the bipole property. Grouping is said to suppress false binocular matches through the same inhibitory interneurons. Cites Bringuier et al. (1999), Crook, Engelmann and Lowel (2002), Grossberg and Raizada (2000), Ito and Gilbert (1999), Roelfsema et al. (1998), Roelfsema and Spekreijse (1999), Bakin et al. (2000), Kapadia et al. (1995), Polat et al. (1998), Grossberg and Swaminathan (2004); the psychophysics cited for the suppression include Ramachandran and Nelson (1976), Tausch (1953) and Wilde (1950). Figure 4 (p. 10) is cited under (5) and (6).
(6) Surface formation: filling-in of lightness, gated by connected boundaries, is said to occur in V4 only for surfaces enclosed by connected boundaries (Grossberg 1994, FACADE; Grossberg and Todorovic 1988). Figure 4 shows a connected boundary in one depth plane containing filling-in and an open one not containing it. Only achromatic lightness is modeled; colour is deferred to Grossberg and Hong (2006). Surfaces also require 3D surface capture.
(7) Surface-to-boundary feedback: surface contours from successfully filled-in regions strengthen the surrounding boundaries and prune redundant ones at the same position and farther depths (Grossberg 1994, 1997; Grossberg and McLoughlin 1997). A developmental bias favoring the fixation plane is needed to fit some stereopsis data. The authors also link this to eye-movement control through ARTSCAN (Cao, Grossberg and Markowitz 2011; Fazl, Grossberg and Mingolla 2009; Grossberg 2009), predicting V3A commands; this is a prediction of other work, not simulated here.

Section 2 (pp. 12 to 15). Model description. The boundary stream runs from retina/LGN through V1 monocular and binocular boundaries to V2 binocular boundaries; the surface stream runs from retina/LGN through V1 and V2 monocular surfaces to V4. Only horizontal and vertical contours and five depth planes are simulated, to reduce computation (p. 12).

2.1 integrate-and-fire neurons: fire at threshold, reset after firing (eqs 1 to 6, Section 4).
2.2 LGN cells: circular on-center off-surround; discount the illuminant and enhance contrast (eqs 7 to 9).
2.3 V1 monocular simple cells: layer 4 oriented filters, sensitive to one contrast polarity (dark-light or light-dark) but not both; off-surround interactions sharpen tuning (eqs 10 to 16).
2.4 V1 binocular simple cells: layer 3B, fed by layer 4 monocular cells of the same polarity; disparity set by the retinal disparity of those inputs; inhibitory interneurons make them obligate cells; recurrent inhibition gives "two-against-one" normalization. The authors say the circuits for V1 binocular simple cells and V2 binocular bipole cells seem computationally homologous (p. 13). Spike timing from the two eyes can differ, and the authors say Cao and Grossberg (2011) analyse this (eqs 17 to 19).
2.5 V1 layer 2/3 complex cells: pool simple cells of both polarities at one position and orientation, giving contrast-invariant boundaries (eqs 20 to 21).
2.6 V2 layer 4 binocular cells: pale-stripe layer 4 gets binocular complex-cell input at matched disparity, monocular inputs along lines of sight (Yazdanbakhsh and Watanabe 2004), and surface-to-boundary feedback that enhances active cells. The feedback is said to be indispensable for da Vinci stereopsis (eq 22).
2.7 V2 layer 2/3 complex cells: bipole grouping (Grossberg 1999a, 1999b; Grossberg, Mingolla and Ross 1997; Grossberg and Raizada 2000; Grossberg and Williamson 2001). Spiking synchrony is not guaranteed, and collinear excitation can overdrive firing unless a refractory period limits spike rate (eqs 23 to 29). The disparity filter is part of this inhibition (eq 30).
2.8 V2 monocular surfaces in thin stripes: filling-in fed by layer 2/3 boundaries and left/right LGN lightness via V1 blobs. The rate model's boundary-gated diffusion coefficients (inverse boundary strengths, Grossberg and Todorovic 1988) cannot be used with discrete spikes, so a habituating gate that is a differential equation replaces them (eqs 31 to 38).
2.9 Surface-to-boundary feedback: enhances boundaries around filled-in surfaces and suppresses redundant ones (eqs 39 to 42).
2.10 V4 surfaces: visible 3D surfaces are placed in V4, which combines monocular lightness from both eyes; V2 thin-stripe surfaces are predicted to be invisible or amodal (eqs 43 to 45).

Section 3 (pp. 15 to 16). Simulation conventions and the da Vinci experiment (Nakayama and Shimojo 1990). Described on p. 15 and shown in Figure 5 on p. 16. Details under Simulations below.

## Architecture and mechanisms

Stages introduced or used on pp. 1 to 16, with pages:
- LGN on-center off-surround cells, one per eye (p. 12, 14; Figure 1a, p. 4). The text and figure name no ON or OFF cell types.
- V1 layer 4 monocular simple cells, oriented, dark-light or light-dark polarity (p. 12).
- V1 layer 3B binocular simple cells, selective for disparity and contrast polarity (same-sign hypothesis), made obligate by inhibitory interneurons with recurrent inhibition (pp. 12 to 13).
- V1 layer 2/3 complex cells, both polarities pooled (p. 13).
- V1 blobs (lightness path) and interblobs (boundary path) (p. 4, 6).
- V2 layer 4 pale-stripe cells with monocular input added to all depth planes and surface-to-boundary feedback (p. 13).
- V2 layer 2/3 pale-stripe bipole cells with long-range collinear excitation, disynaptic inhibitory interneurons, self-normalizing inhibition, a refractory term, and a line-of-sight disparity filter labelled DF in Figure 1a (pp. 9, 13 to 14, Figure 1a on p. 4).
- V2 thin-stripe monocular surfaces with boundary-gated filling-in (p. 14).
- V4 binocular surface cells (p. 15 and 4).
- Spiking mechanisms: integrate-and-fire membrane (p. 12, 13). Binary and exponentially decaying spike signals are not on pp. 1 to 16; they are defined in Section 4.

## Equations

No numbered or displayed equation is printed on pp. 1 to 16. Equation numbers (1) to (45) are cited in text on pp. 12 to 15 only as pointers to Section 4 (full text line 320 onward). The table therefore has no rows for this segment. The equations to be transcribed in segments 2 and 3 are those cited here: (1) to (6) integrate-and-fire and spike definitions, (7) to (9) LGN, (10) to (16) V1 layer 4 simple cells, (17) to (19) layer 3B binocular cells, (20) to (21) V1 complex cells, (22) V2 layer 4, (23) to (29) bipole grouping and refractory terms, (30) disparity filter, (31) to (38) boundary gate and filling-in, (39) to (42) surface contour feedback, (43) to (45) V4 surfaces.

## Parameters

Values printed on pp. 1 to 16. Each is in the text or caption at the page given.
- Simulation grid: 30 units high by 60 units wide, each eye's input (p. 15). Figure 15 uses 30 by 70 and Figure 19 uses 30 by 115 (p. 15, not on these pages as figures).
- Background luminance 2, arbitrary units (p. 15).
- Light gray bars luminance 1; dark gray bars 0.1; Figures 5 to 22 (p. 15).
- White bars luminance 4; black bars 0.1; Figures 23 to 25 (p. 15).
- Five depth planes (p. 12, 15 by the figure layout).
- Iterations per experiment: 2000 (p. 15).
- Time step: 0.001 (p. 15).
- Firing rates counted over iterations 1 to 2000 for the lower four rows (LGN to V2 layer 4), and over iterations 500 to 2000 for the top two rows (V2 layer 2/3 and V4) (p. 15).
- Simulation software: Matlab (p. 15).
- Obligate and equal-contrast matching: no value on these pages.

Table 1, Table 2 and the parameter values of eqs (7) to (45) are not on pp. 1 to 16 and are not transcribed here.

## Figures and tables

- Figure 1a (p. 4): schematic of the 3D LAMINART circuit, V1 interblob and blob streams, V2 pale and thin stripes, V4, LGN, DF disparity filter. Schematic.
- Figure 1b (p. 5): block diagram of the enhanced 3D LAMINART model, reproduced from Cao and Grossberg (2005). Schematic.
- Figure 2 (p. 6): (a) same-sign hypothesis, left and right eye views; (b) ellipse whose boundary changes contrast polarity relative to background. Schematic.
- Figure 3 (p. 7): V2 disparity filter, four matches from two edges per eye, two false matches off the fixation plane, line-of-sight inhibition. Schematic.
- Figure 4 (p. 10): (a) open and connected boundaries; (b) filling-in contained only in the near plane where the binocular boundary completes the contour. Schematic.
- Figure 5 (p. 16): simulation of the da Vinci stereopsis display (Nakayama and Shimojo 1990). Simulation.

Tables: none printed on pp. 1 to 16. Table 1 (allelotropic shift) and Table 2 (line-of-sight coefficients) are in Section 4 (full text line 432 for Table 1; Table 2 follows the disparity-filter equation there).

## Simulations

Figure 5 (p. 16), the only simulation on these pages.
- Protocol (p. 15): 30 by 60 grid, five depth planes, background 2, light gray 1, dark gray 0.1, step 0.001, 2000 iterations, rates counted over 1 to 2000 (lower four rows) and 500 to 2000 (top two rows).
- Input: thick bar presented to both eyes, thin bar to the right eye only.
- Rows, bottom to top (caption p. 16): input; LGN and V1 monocular; V1 binocular (layer 3B); V2 layer 4; V2 layer 2/3; V4 surfaces. Depth runs very near, near, fixation, far, very far, left to right.
- Reported result, from the text (p. 15 to 16): the thick bar's boundaries register binocularly in the near plane in V1; the right edge of the thin bar matches the right edge of the thick bar and registers binocularly in the far plane; the left edge of the thin bar is monocular and is added to all depth planes in V2 layer 4. The V4 row in the figure has a surface in all five columns, with a dark bar in the near and far columns (columns 2 and 4). The text on pp. 15 to 16 does not describe the V4 row; the bar placement is from the figure.
- Subjects' reported percept (Nakayama and Shimojo 1990, p. 15): thin bar behind the thick bar.
- No quantitative comparison with data on these pages. The claim is qualitative match.

## Claims, predictions, limits

Claims on these pages:
- The 3D sLAMINART model simulates the 3D surface percepts of 18 psychophysical experiments (p. 2, 3). The rate predecessor did so with one parameter set (p. 3). The spiking text does not state that claim for itself on these pages.
- The disparity filter, realized in V2 layer 2/3 interneurons, links the correspondence solution to Gestalt grouping (p. 9).
- Monocular boundaries are added to all depth planes and binocular boundaries pick out the correct depth (p. 8, 15).
- Surface-to-boundary feedback is indispensable for da Vinci stereopsis (p. 13).
- Spiking dynamics are not rate-limiting for many data, since the brain averages over spikes in space and time (p. 3).
- Obligate binocular cells are hard to implement with spikes because left and right spikes do not always arrive together (p. 13).

Limits stated on these pages:
- Horizontal and vertical contours only; five depth planes; extensible to finer depth (p. 12).
- Achromatic lightness only; colour filling-in deferred (p. 11).
- Binocular spike timing analysed elsewhere (Cao and Grossberg 2011), not here (p. 13).
- Spike synchrony is not guaranteed; refractory period needed (p. 14).

## Relations

Works the text says it builds on, extends or contrasts with, as printed on pp. 1 to 16:
- Cao and Grossberg (2005): the rate-based 3D LAMINART model, converted here (pp. 3, 5, 6, 12).
- Grossberg (1994): FACADE theory, extended to spiking neurons (p. 6, 11, 14).
- Grossberg (1997); Grossberg and McLoughlin (1997): monocular-binocular interface and boundary pruning (pp. 8, 11).
- McLoughlin and Grossberg (1998): disparity filter (p. 8).
- Grossberg and Howe (2003): monocular boundaries added to all depth planes (p. 8).
- Grossberg and Raizada (2000); Grossberg and Williamson (2001); Grossberg (1999a, 1999b); Grossberg, Mingolla and Ross (1997): bipole grouping (pp. 9, 13).
- Grossberg and Todorovic (1988): boundary-gated filling-in; the rate coefficients the spiking model replaces (pp. 10, 14).
- Grossberg and Hong (2006): lightness and colour filling-in, colour deferred (p. 11).
- Grossberg and Swaminathan (2004): grouping of slanted and curved percepts (p. 9).
- Poggio (1991): obligate cell (p. 7, 12).
- Grossberg (1973, 1980); Hodgkin (1964): shunting membrane equations (p. 3).
- Grossberg and Versace (2008): spiking laminar SMART model, cited as a case where spiking dynamics predict beyond rate models (p. 5 to 6).
- Cao and Grossberg (2011): spiking binocular fusion analysis, cited at p. 13 without a status; the reference list (p. 43) gives it as "Submitted for publication".
- Data cited on these pages: Nakayama and Shimojo (1990); Howard and Rogers (1995); Howe and Watanabe (2003); McKee et al. (1994, 1995); Smallman and McKee (1995); Gillam et al. (1995); Panum (1858); Julesz (1971); Grimson (1981); Marr and Poggio (1976); Ramachandran and Nelson (1976); Tausch (1953); Wilde (1950); Hubel and Wiesel (1968).
- Other citations on these pages: Bringuier et al. (1999); Crook, Engelmann and Lowel (2002); Ito and Gilbert (1999); Roelfsema, Lamme and Spekreijse (1998); Roelfsema and Spekreijse (1999); Bakin et al. (2000); Kapadia, Ito, Gilbert and Westheimer (1995); Polat et al. (1998); von der Heydt and Peterhans (1989); von der Heydt, Peterhans and Baumgartner (1984); Yazdanbakhsh and Watanabe (2004); Paradiso and Nakayama (1991); Pessoa and Neumann (1998); Pessoa, Thompson and Noe (1998); Lamme, Rodriguez-Rodriguez and Spekreijse (1999); Rossi, Rittenhouse and Paradiso (1996); Grossberg and Mingolla (1985a); Grossberg and Swaminathan (2004); Grossberg and Yazdanbakhsh (2005); Kelly and Grossberg (2000); Grossberg and Kelly (1999); Cao, Grossberg and Markowitz (2011); Fazl, Grossberg and Mingolla (2009); Grossberg (2009); Grossberg, Yazdanbakhsh, Cao and Swaminathan (2008).

## Forward and backward references

Backward (defined earlier in the paper): none; this segment starts with the title page.

Forward (used here, defined in Section 4, full text line 320 onward):
- Equations (1) to (45) as listed under Equations. Cited on pp. 12 to 15 as "see equations (1-6)" and so on. The equation labels in the text are the printed labels.
- Table 1 (allelotropic shift s, Section 4, full text line 432). Used in Figure 3 caption (p. 7) and the disparity filter discussion.
- Table 2 (line-of-sight coefficients M_dd') used in the disparity filter equation (full text line 527). Not cited on pp. 1 to 16.
- Dependence: pp. 1 to 16 do not state which equations the simulations need. The Figure 5 description on pp. 15 to 16 cites equations 7-8, 14-15, 17-19 and 22.

## Page log

page_view: p. 1 — title page, authors, affiliation, running title, "Neural Networks, in press", submission and revision dates, correspondence address, acknowledgements. Text only.
page_view: p. 2 — abstract and keywords. Text only.
page_view: p. 3 — Section 1.1 and 1.2 text; no figure, no equation.
page_view: p. 4 — Figure 1a, laminar circuit diagram (LGN, V1 layers 4, 3B, 2/3A, V1 blobs and interblob, V2 thin and pale stripes, V4, DF, legend for complex, simple and inhibitory cells and on-center off-surround cells). Schematic; no equation.
page_view: p. 5 — Figure 1b, block diagram of the enhanced 3D LAMINART model (reproduced from Cao and Grossberg 2005) and Figure 1 caption; the SMART paragraph begins at the foot of the page. Schematic.
page_view: p. 6 — Section 1.3 item (1), Figure 2 (same-sign hypothesis and contrast-reversal ellipse). Schematic.
page_view: p. 7 — item (2), Figure 3 (V2 disparity filter, four matches, line-of-sight inhibition). Schematic.
page_view: p. 8 — items (3) and (4) text; no figure, no equation.
page_view: p. 9 — item (5) text, bipole grouping; no figure, no equation.
page_view: p. 10 — item (5) end, item (6), Figure 4 (open and connected boundaries, depth 1 and depth 2). Schematic.
page_view: p. 11 — item (6) end, item (7), surface contours, ARTSCAN. Text only.
page_view: p. 12 — Section 2 opening and 2.1 to 2.4 text; equation pointers (1-6), (7-9), (10-16). No displayed equation.
page_view: p. 13 — Section 2.4 end to 2.7 text; equation pointers (17-19), (20-21), (22). No displayed equation.
page_view: p. 14 — Section 2.7 end, 2.8 text; equation pointer (23-29), (30); Table 1 not printed here. No displayed equation.
page_view: p. 15 — Section 2.8 end, 2.9, 2.10, Section 3 simulation conventions (grid, luminance, iterations, step, rate windows), 3.1 text. Equation pointers (31-38), (39-42), (43-45), (7-8), (14-15), (17-19). No displayed equation.
page_view: p. 16 — Figure 5, da Vinci stereopsis simulation with its caption (six rows, five depth planes). Simulation figure.
page_view: pp. 1 to 16 all viewed; no page without a text layer (text layer confirmed on every page). No bibliography on these pages.

## Bibliography

No bibliography pages in this segment. Pages 1 to 16 hold no reference list.

## Notes on the existing whole-document note

The existing note at the corpus notes path is not used except for orientation. Its page list for p. 5 places Figure 1a there; page 4 holds Figure 1a and page 5 holds Figure 1b. That was checked against the page images and is recorded here.

## Segment check

Counted: no numbered or displayed equation on pp. 1 to 16. Page images of pp. 12, 15 and 16 confirm that only in-text pointers (1) to (45) appear. Section headings 1 to 3.1 and 2.1 to 2.10 are all present. Tables: none on these pages. Figures 1a, 1b, 2, 3, 4 and 5 are all present in the note. Page log: all of pp. 1 to 16 have a line; no page was missing, so none was added.

Checked (18 items): 11 equation-pointer ranges against the text, 4 parameter values against the text (grid, luminance, iterations and step, Matlab), and 3 figure descriptions against the page images (Figure 1a on p. 4, Figure 4 on p. 10, Figure 5 on p. 16).

Added: nothing (no missing equations, tables, figures or headings).

Corrected, old to new:
- Page log p. 12: equation pointers "(1-6), (7-9), (10-16), (17-19)" to "(1-6), (7-9), (10-16)". The (17-19) pointer is on p. 13.
- Page log p. 13: equation pointers "(17-19), (20-21), (22), (23-29)" to "(17-19), (20-21), (22)". The (23-29) pointer is on p. 14, which the p. 14 log already records.
- Simulations, Figure 5 V4 row: "shows surface percepts in the near and far columns, as the authors describe (thick bar near, thin bar far)" to "has a surface in all five columns, with a dark bar in the near and far columns (columns 2 and 4). The text on pp. 15 to 16 does not describe the V4 row; the bar placement is from the figure." The authors do not describe the V4 row in the text.
- Page log p. 4, Figure 1a legend: added the on-center off-surround entry, which the legend on the page also shows.

Not changed: the parameter line for firing-rate windows says "lower four rows (LGN to V2 layer 4)". The text on p. 15 says "the first four rows that represent LGN to V2 layer 4", and the figure's bottom four rows are input, LGN and V1 monocular, V1 binocular and V2 layer 4. The note follows the text, so it stays as written.
