# Segment 1 of 4: PDF pages 1 to 16 (printed pages 1 to 14 of the report)

Document: Cao, Y. and Grossberg, S., "A Laminar Cortical Model of Stereopsis and 3D Surface Perception: Closure and da Vinci Stereopsis", Technical Report CAS/CNS-TR-2004-007, Boston University, September 2004. Printed page = PDF page minus 2 for the body text. PDF 1 is the title page, PDF 2 the abstract.

## Scope

PDF pages 1 to 16. The title page (p. 1) and abstract (p. 2) are unnumbered. The body starts at PDF 3, printed p. 1.

Headings as printed:
- Abstract (PDF 2)
- 1. Introduction (PDF 3 to 10, printed 1 to 8)
- 2. Model description (PDF 11 to 16, printed 9 to 14); subsections 2.1 V1 monocular boundaries (PDF 11), 2.2 V1 binocular boundaries (PDF 11 to 13), 2.3 V2 boundaries (PDF 13 to 14), 2.4 V2 monocular surfaces (PDF 14 to 15), 2.5 V4 surfaces (PDF 15)
- 3. Model simulations (PDF 15); 3.1 Variations of da Vinci Stereopsis (PDF 15 to 16). The segment ends inside the Figure 6 caption on PDF 16.

Bibliography: none on these pages. It starts at PDF 60 (text pages 60 to 63 are references).

This part sets out the authors' argument. The 3D LAMINART model of Grossberg and Howe (2003) explained many stereopsis data without perceptual grouping or surface-to-boundary feedback. The authors add two things: surface-to-boundary feedback from V2 thin stripes to the V2 pale-stripe boundary stream, and a disparity filter realised as line-of-sight inhibition among layer 2/3 bipole-grouping interneurons. They argue that these two additions explain da Vinci stereopsis variants and a closure percept that the earlier model could not produce. The section 1 introduction lists seven constraints; the model section gives the circuit and the layer roles; the start of section 3 gives the simulation format and the first simulation, the original da Vinci display.

## Content by section

Abstract (PDF 2). States the two developments: surface-to-boundary feedback from V2 thin stripes to pale stripes explains stereopsis data, and the binocular false-match problem is folded into Gestalt grouping. Says the enhanced model explains the Grossberg and Howe (2003) data (dichoptic masking, correspondence, stereoacuity with interocular contrast differences, Panum's limiting case, Venetian blind illusion, polarity-reversed stereograms, da Vinci stereopsis) and the closure data and da Vinci variants that earlier models could not explain.

1. Introduction (PDF 3 to 10). Motivates depth perception in LGN, V1, V2 and V4. Reviews the 3D LAMINART model and what it did not include (perceptual grouping and surface-to-boundary feedback). Describes the boundary-surface complementarity argument, citing Grossberg (1994, 1997) and Kelly and Grossberg (2000). Figure 1 (PDF 4) shows the earlier model. Items (1) to (7) list the seven constraints. Constraints 1 to 4 and 6 come from Grossberg and Howe (2003). Constraints 5 (3D grouping removes false matches) and 7 (surface-to-boundary feedback) are said to be needed for data beyond the 2003 model (PDF 4, 10). The Discussion calls hypothesis 1 (grouping that removes false matches) new and hypothesis 2 (surface-to-boundary feedback) used before (PDF 45). Item (1) is the same-sign hypothesis and contrast-invariant boundaries. Item (2) is the obligate property in layer 3B. Item (3) is the correspondence problem and the disparity filter (Figure 3, PDF 6). Item (4) is the monocular-binocular interface and its treatment of Panum's limiting case, da Vinci stereopsis, and dichoptic masking. Item (5) is 3D bipole grouping that also suppresses false matches. Item (6) is surface formation by boundary-gated filling-in, with Figure 4 (PDF 9) on connected boundaries. Item (7) is surface-to-boundary feedback, which strengthens and prunes boundaries. Page 8 ends with the claim that the model reproduces the earlier model's data while adding closure and da Vinci variants "without the use of cyclopean inhibition".

2. Model description (PDF 11 to 16). Introduces five component networks (V1 monocular boundaries, V1 binocular boundaries, V2 boundaries, V2 monocular surfaces, V4 surfaces). The model considers only horizontal and vertical contours and five depth planes. Figure 5a (PDF 12) is the laminar circuit diagram and Figure 5b (PDF 13) the block diagram. The full mathematics is in the Appendix, which is not in this segment.
- 2.1 V1 monocular boundaries: LGN on-center off-surround cells, layer 4 oriented simple cells with one contrast polarity, layer 2/3 complex cells summing opposite polarities, and bipole grouping in layer 2/3.
- 2.2 V1 binocular boundaries: layer 3B binocular simple cells, same-sign selective, with inhibitory interneurons that make them obligate cells (Poggio, 1991).
- 2.3 V2 boundaries: V2 pale stripe; layer 4 combines monocular outputs (added to all depth planes along lines of sight) with binocular V1 layer 2/3 inputs and with surface-to-boundary feedback. The disparity filter and line-of-sight inhibition are described (PDF 14).
- 2.4 V2 monocular surfaces: V2 thin stripe; boundary-gated filling-in from LGN lightness, with an account of why filling-in needs a connected boundary (Figure 4). Filled-in monocular surfaces send contour-sensitive feedback to V2 layer 4.
- 2.5 V4 surfaces: V4 receives boundary signals from V2 layer 2/3 and lightness from both eyes via V1 blobs and V2 thin stripes. Monocular surfaces in V2 thin stripes are predicted to be invisible; visible surfaces are generated in V4.

3. Model simulations (PDF 15 to 16). Describes two cases to be simulated: da Vinci variants and a closure example. States that surface-to-boundary feedback should not undermine the Grossberg and Howe (2003) data. Gives the figure format: Part (I) boundaries and V4 surfaces, read bottom-up; Part (II) V2 monocular surfaces and feedback for both eyes, with depth increasing from left to right across Near planes, Fixation, and Far planes. Section 3.1 describes the Nakayama and Shimojo (1990) display: a thick bar to both eyes and a thin bar to the right eye only. Subjects see the thin bar behind the thick bar. Grossberg and Howe (2003) simulated the case where the thin-bar fusion is at a far plane. The new variant fuses the right thin-bar edge at the fixation plane and the left thin-bar edge at a far plane (described at PDF 15; its simulation is Figure 7, outside this segment).

## Architecture and mechanisms

- LGN on-center off-surround cells (PDF 11, 14): discount uniform illumination; respond to luminance borders. Feed V1 blob and interblob streams.
- V1 layer 4 monocular simple cells (PDF 11): oriented, sensitive to one contrast polarity (dark-light or light-dark). Source of input to layer 3B.
- V1 layer 3B binocular simple cells (PDF 11): same-sign binocular fusion, disparity-selective. Layer 3B inhibitory interneurons suppress a cell whose two eye inputs differ too much in magnitude (obligate property).
- V1 layer 2/3 complex cells, monocular and binocular (PDF 11): sum opposite-polarity simple cells, giving contrast-invariant boundaries. Layer 2/3 also carries bipole grouping: long-range horizontal excitation between collinear, coaxial cells, with short-range disynaptic inhibition through inhibitory interneurons (PDF 11, 7 to 8).
- Bipole property, two cases (PDF 7 to 8): a one-sided inducer gives "one-against-one" and no suprathreshold response unless bottom-up input adds to it; two colinear inducers give "two-against-one" and a suprathreshold response with no bottom-up input. The authors cite von der Heydt and Peterhans (1989) and von der Heydt, Peterhans and Baumgartner (1984).
- Disparity filter (PDF 6, 12, 14; Figure 3 on PDF 6): inhibitory interneurons in V2 layer 2/3 inhibit cells that share a monocular line of sight (line-of-sight inhibition). The filter is symmetric about the fixation plane and favours it, so the fixation-plane matches usually win. The text says it replaces the cyclopean inhibition of Grossberg and Howe (2003) (PDF 7). Table 2 gives the coefficients (in Appendix, not this segment).
- V2 pale stripe layer 4 (PDF 13 to 14): monocular outputs added to all depth planes along lines of sight. Layer 4 cell activity is enhanced by a left or right surface-to-boundary excitatory feedback input, and suppressed otherwise (PDF 14).
- V2 pale stripe layer 2/3 (PDF 14 in text; Figure 5a on PDF 12): bipole cells, the disparity filter (DF) is a labelled complex-cell glyph with an arrow into the central bipole cell of the layer 2/3 stack, not into the inhibitory pool.
- V2 thin stripe, monocular surfaces (PDF 14 to 15): boundary-gated diffusion (Grossberg and Todorovic, 1988), defined in the Appendix. Surface propagation stops at connected boundaries.
- Surface-to-boundary feedback (PDF 10, 15): on-center off-surround networks across disparity within the surface system sense whether a region is filled in. Feedback strengthens boundaries around filled-in regions and prunes redundant boundaries at the same position and other depths (on-center off-surround across disparity within position in the boundary system). This is constraint 7.
- Developmental bias favouring the fixation plane (PDF 10): the text says it works with boundary enhancement to explain stereopsis data the 3D LAMINART model could not explain. The text does not say how it is implemented on these pages.
- V4 surfaces (PDF 15): visible surfaces, formed by filling-in combining monocular lightness from both eyes. Enclosure by connected boundaries is required (PDF 9).

## Equations

No numbered equation appears on PDF 1 to 16. The model mathematics is in the Appendix. Equation rows for this segment: 0. The equations the text cites from later pages are listed under Forward and backward references.

## Parameters

Constants with a value on these pages:
- Number of depth planes: five (PDF 11, printed p. 9). Used in the model as the depth dimension of all networks; the text says it reduces computational load.
- Orientation coverage: horizontal and vertical contours only (PDF 11). A scope limit, not a value.

No parameter table is on these pages. Table 2 (line-of-sight inhibition coefficients) is in the Appendix, outside the segment.

## Figures and tables

- Figure 1 (PDF 4): model circuit diagram, reproduced from Grossberg and Howe (2003). Schematic.
- Figure 2 (PDF 5): (a) same-sign hypothesis for L and R eye views; (b) an ellipse whose boundary changes contrast polarity along its perimeter. Schematic.
- Figure 3 (PDF 6): V2 disparity filter, four matches from two bars per eye, with line-of-sight inhibition among them. Schematic.
- Figure 4 (PDF 9): (a) a closed rectangle at Depth 1 (connected boundary) and an open bracket at Depth 2; (b) a filled rectangle at Depth 1 (filling-in contained) and leaking arrows at Depth 2. Schematic, reproduced from Grossberg and Howe (2003).
- Figure 5a (PDF 12): enhanced 3D LAMINART circuit diagram, V1 interblob / V2 pale stripe boundary stream and V1 blob / V2 thin stripe surface stream. Schematic.
- Figure 5b (PDF 13): block diagram of the enhanced model (LGN for each eye, V1 monocular and binocular boundaries, V2 layers 4 and 2/3, V2 and V1 monocular surfaces, V4 binocular surface). Schematic.
- Figure 6 (PDF 16, caption starts here; the figure is on PDF 16 and the caption continues on PDF 17): (a) rows of V4 surfaces, V2 final boundaries with and without line-of-sight inhibition, V2 initial boundaries, V1 binocular boundaries, and inputs for Very Near, Near, Fixation, Far, Very Far; (b) monocular surfaces and surface-to-boundary signals, left and right eyes. Simulation of the original Nakayama and Shimojo (1990) display.

Note on Figure 6 (a): the V4 surface column shows a dark rectangle at Near and a thin dark bar at Far, and no surface at Fixation or the two extreme planes, as read from the image at 130 dpi. The V2 final boundaries with line-of-sight inhibition show a rectangle at Near and Far, and the version without line-of-sight inhibition keeps extra vertical boundaries at the Fixation and Very Near/Far columns.

## Simulations

Simulation 1 (Figure 6, PDF 16; text PDF 15 to 16): the original da Vinci display. Protocol: thick bar in both eyes, thin bar in the right eye only, five depth planes (Very Near, Near, Fixation, Far, Very Far). Read bottom-up, as the text directs, the first (bottom) row of Figure 6(a) shows the inputs and the outer-plane V1 monocular boundaries; the V1 binocular boundaries are in the row above it. Reported: V4 surfaces appear at Near and Far. The text says the display was explained by Grossberg and Howe (2003) and reported experimentally by Nakayama and Shimojo (1990); the segment does not state a separate quantitative match. Parameter changes: none stated on these pages beyond the line-of-sight inhibition switched off in the fourth row from the bottom, labelled "without Line-of-Sight Inhibition". The page does not say how the switch is made; "all coefficients of Table 2 set to zero" is an inference, not stated text. Results of that switch are shown in the image: extra boundaries remain.

The variant with the fixation-plane and far-plane fusion (text PDF 15) is not simulated on these pages. Its figure is outside this segment.

## Claims, predictions, limits

Claims by the authors on these pages:
- Constraints 5 and 7 are needed for closure and da Vinci data beyond the 2003 model (PDF 2, 4, 10).
- The disparity filter is realised as line-of-sight inhibition within the V2 layer 2/3 grouping process, which combines false-match suppression with Gestalt grouping (PDF 6 to 8, 14). The text says this makes cyclopean inhibition unnecessary (PDF 7, 10).
- The model does not enforce unique matches; it encourages them (PDF 6, printed p. 4). The authors contrast this with the unique-matching rule (Grimson, 1981; Marr and Poggio, 1976), which they say fails for Panum's limiting case.
- Monocular surfaces in V2 thin stripes are predicted to be invisible; visible surfaces arise in V4 (PDF 15).
- Visible surfaces in V4 require a closed connected boundary (PDF 9). This is a prediction about visibility and is not tested on these pages.
- Surface-to-boundary feedback is necessary for some stereo displays: "indispensable" for some percepts (PDF 14).
- Emergent 3D groupings can suppress false matches based on local disparities, which the authors say matches psychophysics (PDF 8). Cites Ramachandran and Nelson (1976), Tausch (1953), Wilde (1950).

Limits stated by the authors:
- Horizontal and vertical contours only; five depth planes (PDF 11).
- Achromatic lightness only; chromatic stages not modelled (PDF 9, "The present model considers only the filling-in of achromatic lightness").
- The developmental bias favouring the fixation plane is added to boundary enhancement to explain some data (PDF 10). The text does not describe how the bias is implemented here.
- The authors list Grossberg and Howe (2003) simulations as preserved, but say the feedback could in principle change relative boundary strength across depths (PDF 15).

## Relations

Works the text says it builds on, extends, replaces or contrasts with (as printed):
- Grossberg and Howe (2003): the 3D LAMINART model; built upon and modified. The disparity filter placement and cyclopean inhibition are changed (PDF 3, 7).
- Grossberg and Swaminathan (2004): 3D grouping across depths; extended here. Cited again at PDF 8, 14.
- Grossberg (1994, 1997); Grossberg and McLoughlin (1997): FACADE theory and surface-to-boundary feedback. The authors say Grossberg and McLoughlin (1997) used feedback for one da Vinci variant before the 3D LAMINART model (PDF 10).
- Grossberg and Howe (2003) also contrasted: they did not need feedback for several da Vinci variants (PDF 10).
- Ohzawa, DeAngelis and Freeman (1990): the disparity energy model. The model revises it (PDF 3).
- Cao and Grossberg (2004) and Grossberg and Cao (2004): preliminary versions (PDF 11).
- Poggio (1991): obligate cells (PDF 5, 11).
- Nakayama and Shimojo (1990): da Vinci display modelled (PDF 7, 10, 15).
- McKee et al. (1994, 1995), Smallman and McKee (1995), Howard and Rogers (1995), Gillam et al. (1995, 1999), Panum (1858): the psychophysical data sets. McKee et al. (1994) and Smallman and McKee (1995) are cited for dichoptic masking and contrast variations (PDF 5, 7, 10).
- Grossberg and Todorovic (1988): boundary-gated filling-in (PDF 9, 14).
- Grimson (1981), Marr and Poggio (1976): unique-matching rule, which this model does not adopt (PDF 6).
- Kelly and Grossberg (2000): figure-ground feedback (PDF 3, 14).
- von der Heydt and Peterhans (1989), von der Heydt, Peterhans and Baumgartner (1984), Bringuier et al. (1999), Crook, Engelmann and Lowel (2002): bipole and horizontal-connection physiology (PDF 8).

## Forward and backward references

Backward (symbols or results from earlier, used here):
- Constraints 1 to 4 and 6 from Grossberg and Howe (2003): cited in section 1 (PDF 4). Their statement is in the 2003 paper, not in this document.
- Figure 1 is reproduced from Grossberg and Howe (2003) (PDF 4).

Forward (used here, defined or elaborated later):
- Equations (A30) to (A35), the layer 2/3 bipole dynamics and line-of-sight disparity inhibition, cited at PDF 14. In full_text they are at lines 596 to 629, in "Appendix A. Model Equations". Equation (A30) has a term I^g from V2 layer 4 and a G^P term for inhibition across disparities.
- Table 2, line-of-sight inhibition coefficients M_dd', cited at PDF 14. In full_text it is at line 631, in Appendix A.
- The boundary-gated diffusion equation, the monocular input to all depth planes, and the surface-to-boundary feedback equations: cited in 2.3 and 2.4 (PDF 13 to 15) as "defined in the Appendix". In full_text, Appendix A.
- Obligate theorem: referred to in the Appendix (full_text line 488 and "Appendix B. Obligate Theorem" at line 703).
- Table 1 (positional shifts s and s'), cited in the Appendix text (full_text line 629).
- Figure 7 (the variant of the da Vinci display, text PDF 15) and Figures 8 to 10 (not on these pages).

Later parts are said to depend on this segment's framing: the simulation format (PDF 15, "Each simulation figure includes two parts"), and the closure and da Vinci variant simulations, which the text says follow from constraints 5 and 7.

## Page log

page_view: p. 1 (PDF) — title page: title, authors Cao and Grossberg, Boston University, Technical Report CAS/CNS-TR-2004-007, September 2004, footnote on funding.
page_view: p. 2 — abstract and keywords.
page_view: p. 3 — section 1 introduction, paragraphs 1 to 2 (printed p. 1).
page_view: p. 4 — Figure 1 (model circuit diagram, reproduced from Grossberg and Howe 2003); constraint (1) (printed p. 2).
page_view: p. 5 — Figure 2 (same-sign hypothesis; ellipse with changing contrast polarity); constraint (2) and (3) (printed p. 3).
page_view: p. 6 — Figure 3 (V2 disparity filter); unique-matching discussion (printed p. 4).
page_view: p. 7 — constraint (4) (Monocular-Binocular Interface Problem) and (5) start (printed p. 5).
page_view: p. 8 — constraint (5) continued, constraint (6) start (printed p. 6).
page_view: p. 9 — Figure 4 (open and connected boundaries, filling-in containment); constraint (6) continued, on filling-in and connectedness (printed p. 7).
page_view: p. 10 — constraint (7) (surface-to-boundary feedback), overview of earlier model simulations, and aims of the section (printed p. 8).
page_view: p. 11 — section 2 model description, 2.1 V1 monocular boundaries, 2.2 V1 binocular boundaries start (printed p. 9).
page_view: p. 12 — Figure 5(a), enhanced 3D LAMINART circuit diagram (printed p. 10).
page_view: p. 13 — Figure 5(b), block diagram; 2.2 end and 2.3 V2 boundaries start (printed p. 11).
page_view: p. 14 — 2.3 V2 boundaries (feedback, disparity filter, Table 2 reference), 2.4 start (printed p. 12).
page_view: p. 15 — 2.4 end, 2.5 V4 surfaces, section 3 model simulations, 3.1 start (printed p. 13).
page_view: p. 16 — Figure 6 (simulation of the original da Vinci display, panels a and b); caption begins, continues on p. 17 (printed p. 14).

Bibliography pages: none in this segment.

## Segment check

Counted on PDF 1 to 16 from the text layer and page images (pages 9, 12, 13 and 16 viewed as images). Numbered or displayed equations: 0. The only equation numbers on these pages are the citations (A30) to (A35) at PDF 14. Parameter tables on these pages: 0 (Table 2 is in the Appendix). Figures: 6 numbered figures on these pages, with Figure 5 in parts a and b; all are listed in the note. Printed section headings: Abstract, 1, 2, 2.1 to 2.5, 3, 3.1; all present. Page log: all 16 pages have a line; none missing.

Added: LGN cells for each eye to the Figure 5b description.

Checked against the page images or the Appendix text (full_text lines 596 to 631): equation (A30) terms, sign and constants (I^g from V2 layer 4, the summed H^E_g less H^I_g term, the G^P term); equation (A35) G^P, with gamma3 = 5 and M_dd' from Table 2; the five depth planes; the Table 2 cross-reference; Figure 4 panels; Figure 5a disparity filter glyph; Figure 5b blocks; Figure 6(a) row order and contents; Figure 6(b) row order; the Figure 6(a) V4 column; the Simulation 1 protocol; the bipole one-against-one and two-against-one cases; the line-of-sight inhibition text (PDF 14); the constraint list (PDF 4 to 10). Eight equation rows could not be checked in the form the brief names, because the segment contains none. The cited Appendix equations were checked in their place.

Corrected (old to new):
- Figure 4 panels: "open and connected boundaries at Depth 1 and Depth 2" to a closed rectangle at Depth 1 and an open bracket at Depth 2, with contained filling-in at Depth 1 and leaking arrows at Depth 2.
- Figure 5a: disparity filter "drawn as a box feeding their inhibitory pool" to a labelled complex-cell glyph with an arrow into the central layer 2/3 bipole cell.
- Figure 6(a): "Inputs and V1 binocular boundaries are shown in the first row" to the bottom row holding the inputs and the outer-plane V1 monocular boundaries, with V1 binocular boundaries in the row above.
- Figure 6(a): "all coefficients of Table 2 set to zero" to an inference the page does not state, marked as such.
- Figure 6(a) V4 column: "dark rectangle at the Near and Far columns" to a dark rectangle at Near and a thin bar at Far.
- Page log p. 4: "constraints (1) and start of (2)" to "constraint (1)"; p. 6: removed "and start of (4)", which begins at PDF 7; p. 9: "constraint (6) and (7) start" to "constraint (6) continued", since (7) begins at PDF 10.
- Cites given as printed page numbers, now PDF numbers: "PDF 7" for the connected-boundary rule to PDF 9; "PDF 8" for the developmental bias and the surface-to-boundary feedback to PDF 10; "PDF 6" for the emergent-grouping claim to PDF 8; "PDF 6" for von der Heydt and the bipole physiology to PDF 8; "PDF 4" for Grimson and Marr and Poggio to PDF 6; "PDF 3, 9" for Poggio to PDF 5, 11; "PDF 6, 12" for Grossberg and Todorovic to PDF 9, 12; "PDF 3, 8" for McKee and Smallman and McKee to PDF 5, 6, 10; "PDF 4, 15" for Nakayama and Shimojo to PDF 6, 10, 15; "PDF 8, 12" for Grossberg and Swaminathan to PDF 8, 12 (also cited at PDF 3); "PDF 8" for Grossberg and McLoughlin (1997) and Grossberg and Howe (2003) contrasts to PDF 10; "PDF 8 to 9" for the bipole passage to PDF 7 to 8; "PDF 2, 8" for constraints 5 and 7 to PDF 2, 4, 10; "PDF 7, 8" for cyclopean inhibition to PDF 7, 10; "PDF 6 to 7" for achromatic lightness to PDF 9.

The note's cites are PDF page numbers throughout, with one exception: the page log's "(printed p. N)" entries, which are labelled as printed. The Scope section states the offset.
