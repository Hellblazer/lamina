# Grossberg and Howe (2002), A laminar cortical model of stereopsis and three-dimensional surface perception. Segment 1 of 3.
tumbler: 1.12.436    segment: 1 of 3    PDF pages 1 to 18 (printed pages 1 to 17; PDF page = printed page + 1; PDF page 1 is the unnumbered title page)

## Scope

PDF pages 1 to 18. Printed headings in this range, with printed page numbers:

- Title page (unnumbered, PDF p. 1). Authors Grossberg and Howe, Boston University; Technical Report CAS/CNS-2002-002; submitted March 2002, revised August 2002.
- Abstract (p. 1) and keywords.
- 1 Introduction (pp. 2 to 5), with the five psychophysical constraints (1) to (5) set out as run-in paragraphs (pp. 3 to 6).
- 2 Model description (p. 6), with 2.1 V1 binocular boundaries (p. 6), 2.2 V1 monocular boundaries (p. 7), 2.3 V2 boundaries (p. 7), 2.4 Surfaces (p. 8).
- 3 Model simulations (p. 9), with 3.1 Dichoptic masking (p. 9), 3.1.1 The basic paradigm (p. 9), 3.1.2 Release from dichoptic masking (p. 11), 3.1.3 Return to dichoptic masking (p. 13), 3.1.4 Dichoptic masking in Panum's limiting case (p. 14).
- 3.2 Contrast variations of the correspondence problem (p. 15), 3.2.1 Control experiment (p. 15), 3.2.2 Contrast variations (p. 17, begun here; the text on it continues in segment 2).

This segment is the model's architecture and the first half of the simulations. Section 1 argues that a 3D surface percept needs four things the earlier laminar LAMINART model lacked: contrast-specific binocular fusion that still yields contrast-invariant boundaries, a contrast constraint on fusion, a solution to the correspondence problem that does not enforce unique matching, and a way to combine monocular and binocular edges by depth. Section 2 gives four component networks (V1 binocular boundaries, V1 monocular boundaries, V2 boundaries, V4 surfaces) and says the mathematics is in Appendix A. Section 3 runs the simulations of dichoptic masking, its release and return, and Panum's limiting case, then starts the correspondence-problem simulations. The paper gives no new psychophysics; it reproduces data from the cited studies.

## Content by section

Abstract (p. 1). States the model covers LGN, V1, V2 and V4, and lists the data it explains: dichoptic masking and the correspondence problem, interocular contrast and stereoacuity, Panum's limiting case, the Venetian blind illusion, polarity-reversed stereograms, da Vinci stereopsis, and lightness illusions. Claims it modifies and extends the disparity energy model.

Section 1, constraints (1) to (5) (pp. 2 to 5). Constraint (1): binocular fusion is contrast-specific (same-sign hypothesis, Howard and Rogers 1995, Figure 2a), but object boundaries must be contrast-invariant (Grossberg 1994, Figure 2b); the model reconciles them in V1 layers 4, 3B and 2/3A. Constraint (2): fusion should pair edges of similar contrast magnitude (McKee et al. 1994); the model does this with obligate binocular cells (Poggio 1991). Constraint (3): the correspondence problem (Julesz 1971; Howard and Rogers 1995). The unique-matching rule (Marr and Poggio 1976; Grimson 1981) fails for Panum's limiting case (Panum 1858; Gillam et al. 1995; McKee et al. 1995), so the model uses a V2 disparity filter that encourages but does not enforce unique matches (Figure 3). Constraint (4): monocular and binocular information combine to give depth to monocular regions, as in da Vinci stereopsis (Nakayama and Shimojo 1990) and dichoptic masking (McKee et al. 1994); varying the contrast of bars in Panum's limiting case alters depth (Smallman and McKee 1995). Constraint (5): visible surfaces are filling-in products in V4 and are bounded by connected boundaries (Figure 4; Grossberg 1994). Section 1 also reviews FACADE (Grossberg 1994, 1997) and the non-laminar stereo model of Grossberg and McLoughlin (1997) and McLoughlin and Grossberg (1998). That review says the FACADE stereo model could not explain fusion in the one-bar-per-eye case whatever the contrast difference (McKee et al. 1994; Smallman and McKee 1995). It cites Read et al. (2002), Cumming (2002) for rectification before binocular combination, and Tsao and Livingstone (in press) for positional rather than phase disparity. Predictions listed (p. 6): ratio-constraint cells in V1 layer 3B; disparity-filter cells in V2; filling-in confined to connected boundaries in V4. These were briefly reported in Howe and Grossberg (2001).

Section 2 and 2.1 (pp. 6 to 7). V1 binocular network in the interblob region, layers 4, 3B and 2/3A. Vertical contours only. Same-polarity layer 4 simple cells project to one layer 3B simple cell, which makes it disparity- and polarity-selective. Layer 3B inhibitory interneurons make the binocular cells obligate (Appendix B). Layer 3B simple cells of opposite polarity pool at layer 2/3A complex cells, which respond to both polarities. Displaced vertical contours are seen in front of or behind the fixation plane, per Appendix A eq. (A10). Model size: five depth planes, about 185,000 to 333,000 cells depending on the simulation. The text says this is to reduce computation and that only horizontal and vertical contours are modelled.

Section 2.2 (p. 7). V1 monocular network. Same design without binocular fusion, horizontal and vertical. Its outputs are added to all depth planes in V2 along lines of sight (Appendix A eqs. A12 and A13). The V2 filter removes most monocular boundaries that are not at the correct depth.

Section 2.3 (pp. 7 to 8). V2 disparity filter in the pale stripes, possibly layer 3B. In the Figure 3 example V1 makes four matches, two correct and two false. The filter has two inhibitions. Line-of-sight inhibition: a neuron inhibits every other neuron sharing one of its monocular lines of sight (solid lines). Depth inhibition: it inhibits the cell at the same cyclopean position in every other depth plane (dashed lines). Only vertical cells are filtered. The text says the filter can explain double matching in Panum's limiting case (Section 3.1.4). The text says false matches occur in V1 but less in V2 (Bakin, Nakayama and Gilbert 2000; Cumming and Parker 2000).
Section 2.4 (p. 8). Surfaces. LGN-like on-centre off-surround cells that obey cell membrane equations discount the illuminant (Grossberg and Todorovic 1988; Appendix A eqs. A1 to A3). Filling-in is diffusion (eqs. A17 to A23) that spreads only inside connected boundaries. V4 is the final filling-in stage, where visible surfaces are predicted to occur. Lightness is simulated to tie the work to Grossberg and Kelly (1999), Kelly and Grossberg (2000), and Grossberg, Mingolla and Williamson (1995). Only achromatic lightness is filled in. Figure 4 (p. 9) shows connected and open boundaries.

Section 3 intro (p. 9). Figures are read bottom-up: inputs and V1 monocular boundaries in the bottom rows, V1 binocular, V2 initial and final boundaries in the next rows, V4 surfaces in the top row; in the top four rows depth runs left to right with the fixation plane in the middle. The text says five depth planes, two near and two far.

Section 3.1.1 (pp. 9 to 11). Basic dichoptic masking (McKee et al. 1994). High-contrast bar to the left eye, low-contrast bar to the right, not in correspondence (Figure 5). Their monocular boundaries do not fuse in V1, so V2 adds them to all planes; the near-plane vertical boundaries are strongest and suppress the others, and the near plane alone encloses a bar region that fills in in V4. The high-contrast bar masks the low-contrast one. The paragraph on stereoacuity (p. 11) cites Schor and Heckmann (1989): raising contrast equally in both eyes improves stereoacuity, raising it in one eye lowers it. The model's account is that fusion happens in V1 in the first case and only in V2, with larger receptive fields, in the second. No numbers are given.

Section 3.1.2 (pp. 11 to 12). Release from masking (McKee et al. 1994; Figure 6a, McKee et al. 1995). Adding a high-contrast bar to the right eye lets the two high-contrast bars fuse in V1 as a far boundary. Its line-of-sight suppression removes the left bar from the fixation plane, so the low-contrast bar is no longer masked. Figure 6b (p. 12) adds a low-contrast bar next to the left high-contrast bar instead; the two low-contrast bars fuse, and the release happens again. The text calls 6b a new prediction, since McKee et al. (1994) used only 6a's configuration.

Section 3.1.3 (p. 13). Return to masking (Figure 7a, McKee et al. 1995). The added right bar is low contrast and does not fuse with the high-contrast left bar. The left bar of the right input shares a zero-disparity plane with the left input's bar and wins there, so the two bars are seen in the fixation plane and the masking returns.

Section 3.1.4 (pp. 14 to 15). Panum's limiting case (Figure 7b, McKee et al. 1995). One left bar, two right bars. V1 fuses the left bar with both right bars, in near and far planes. The surviving V2 boundaries are the two binocular bars plus monocular bars the filter did not suppress. The model predicts the single bar masks both bars equally, as reported. The text notes that Frisby (2001) and Wang et al. (2001) report no double matching in variants.

Section 3.2 and 3.2.1 (pp. 15 to 16). Contrast variations of the correspondence problem. The filter encourages unique matching but does not enforce it, to handle Panum's case; the text says the model covers all data of Smallman and McKee (1995). Control experiment (Figure 8a, Smallman and McKee 1995): two bars per eye, all high contrast, subjects saw two identical bars in the far plane. The model's V1 fuses the far-plane bars and makes one false near-plane match; the filter removes the false match through line-of-sight inhibition from the stronger binocular boundaries. Figure 8b is a more complicated version in which correct matches outnumber false ones; the false ones are suppressed. The text says the Venetian blind illusion (Figures 11 and 12, Section 3.3) and da Vinci stereopsis (Figures 14 and 15) extend this.

Section 3.2.2 (p. 17, figure on p. 17). Contrast variation (Smallman and McKee 1995). The first case has the left bar of the left input at much lower contrast than the other three. Observers saw it in the zero-disparity plane and two high-contrast bars, one near and one far (Figure 9a). The paragraph that gives the model's explanation begins here and continues in segment 2 (printed p. 18 onward). Figure 9b, a second contrast variant from the same study, is shown on this page; its explanation is not in this segment.

## Architecture and mechanisms

- LGN: on-centre off-surround cells obeying cell membrane equations, which discount the illuminant (A1 to A3, p. 8 as cited). Model LGN neurons here are not described beyond this.
- V1 layer 4: monocular simple cells, one per eye, interblob; same-polarity inputs only project to one binocular cell (pp. 6, 7).
- V1 layer 3B binocular simple cells: disparity- and polarity-selective (pp. 6, 7).
- V1 layer 3B inhibitory interneurons: mutual inhibition plus inhibition of the binocular cells, giving obligate behaviour (pp. 6, 7; Appendix B).
- V1 layers 3B and 2/3A complex cells: pool opposite polarities for contrast-invariant boundaries (p. 7).
- V1 monocular network: same as binocular network without fusion, horizontal and vertical (p. 7).
- V2, possibly layer 4: monocular line-of-sight addition across all depth planes (p. 7, Figure 3).
- V2 pale stripes, possibly layer 3B: disparity filter, with line-of-sight inhibition and across-depth inhibition, vertical cells only (pp. 7 to 8).
- V4: boundary-gated filling-in, final stage for visible surfaces (p. 8). Figure 1 also draws a thin-stripe path from V1 blobs and a pale-stripe path from V2 into V4 (p. 2).

## Equations

No numbered or displayed equations appear on pp. 1 to 18. Appendix A and B equations are cited by number in the text (A1 to A3, A10, A12, A13, A17 to A23, B), and those are in later segments. Equation rows: none on this segment.

## Parameters

No constant with a numeric value is given in the text of these pages. The two structural numbers are five depth planes (p. 6) and about 185,000 to 333,000 cells, depending on the simulation (p. 6). The text names no parameter symbols on these pages and cites no Table. Section 2 refers the reader to Appendix A for the mathematical description; that appendix is not in this segment.

## Figures and tables

- Figure 1, p. 2 (PDF 3): model circuit diagram: V1, V2, V4 layers, LGN, binocular and monocular pathways. Schematic.
- Figure 2, p. 3 (PDF 4): same-sign hypothesis (a) and contrast-invariant boundary (b). Schematic.
- Figure 3, p. 4 (PDF 5): V2 disparity filter, two bars per eye, four V1 matches. Schematic.
- Figure 4, p. 9 (PDF 10): open and connected boundaries, filling-in containment. Schematic.
- Figure 5, p. 10 (PDF 11): dichoptic masking, basic paradigm (McKee et al. 1994). Simulation: left high-contrast bar and right low-contrast bar, not in correspondence; reports V4 near-plane bar surface and masking.
- Figure 6a, b, p. 12 (PDF 13): release from dichoptic masking. Simulation: 6a adds a high-contrast bar to the right eye; 6b adds a low-contrast bar next to the left high-contrast bar. Both report release.
- Figure 7a, b, p. 14 (PDF 15): 7a return to masking, with a low-contrast added bar; 7b Panum's limiting case, one left bar and two right bars. Simulations.
- Figure 8a, b, p. 16 (PDF 17): 8a control, two identical bars in the far plane; 8b a more complicated version. Simulations.
- Figure 9a, b, p. 17 (PDF 18): contrast variants of the correspondence problem (Smallman and McKee 1995). Simulations. Only 9a is explained in this segment.

Counts: nine figure numbers, of which 1 to 4 are schematics and 5 to 9 are simulations. Fifteen panels in all: six schematic (1, 2a, 2b, 3, 4a, 4b) and nine simulations (5, 6a, 6b, 7a, 7b, 8a, 8b, 9a, 9b).

## Simulations

Each runs the four component networks on a stimulus and shows the layers in the Figure 5 layout.

- Figure 5, dichoptic masking. Inputs: left eye high-contrast bar, right eye low-contrast bar, no correspondence. Reported: V1 has no binocular boundaries, V2 keeps near-plane vertical boundaries, V4 shows one near-plane bar surface; the low bar is masked.
- Figure 6a, release. Inputs: as Figure 5 plus a second high-contrast bar in the right eye. Reported: the high-contrast bars fuse in V1 as far boundaries; the low-contrast right bar becomes visible in V4.
- Figure 6b, release (prediction). Inputs: as Figure 5 plus a low-contrast bar next to the left high-contrast bar. Reported: the two low bars fuse; release occurs as in 6a.
- Figure 7a, return to masking. Inputs: as Figure 6a, except that the added right-eye bar is low contrast rather than high contrast. Reported: no fusion with the high bar; two bar surfaces in the fixation plane; masking returns.
- Figure 7b, Panum's limiting case. Inputs: one left bar, two right bars. Reported: fusion with both right bars in near and far planes; the left bar masks both equally.
- Figure 8a, control. Inputs: two high-contrast bars per eye. Reported: two identical bars in the far plane; a V1 false match is removed by the filter.
- Figure 8b, complex correspondence. Inputs: three bars per eye, more correct than false matches. Reported: the false matches are suppressed; V4 shows three bar surfaces in the far plane (the text names only the fourth plot).
- Figure 9a, contrast variant. Inputs: left bar of the left input at much lower contrast than the other three. Reported as in the text: a low-contrast bar in the zero plane and two high-contrast bars near and far. The model explanation continues in segment 2.
- Figure 9b, another contrast variant. Shown on p. 17, no explanation in this segment.

No simulation in this segment changes a parameter in the text; the parameter values are in Appendix A.

## Claims, predictions, limits

Stated by the authors on these pages:

- Ratio constraint on fusion is explained by obligate binocular cells in V1 layer 3B (Section 1; Section 2.1).
- The V2 disparity filter solves the correspondence problem while encouraging, not enforcing, unique matches (Sections 1 and 2.3).
- The filter also eliminates monocular boundaries that are at the wrong depth (Section 2.2).
- Visible surfaces require connected boundaries and are filled in in V4 (Section 2.4).
- The model predicts neurons in V1 layer 3B with the obligate property, V2 disparity-filter cells, and V4 filling-in within connected boundaries (Section 1).
- The Figure 6b release is a new prediction (Section 3.1.2).
- The model covers only achromatic lightness; colour is not treated (Section 1).
- The model uses only horizontal and vertical contours and five depth planes, to reduce computation (Section 2).
- The text says the model is a generalisation of LAMINART to 3D vision (Section 1).
- Limits the text itself gives: Frisby (2001) and Wang et al. (2001) report variants without double matching (Section 3.1.4).

## Relations

Builds on or extends, as printed: LAMINART (Grossberg 1999; Grossberg, Mingolla and Ross 1997; Grossberg and Raizada 2000; Raizada and Grossberg 2001; Grossberg and Williamson 2001); FACADE (Grossberg 1994, 1997); the non-laminar stereo model of Grossberg and McLoughlin (1997) and McLoughlin and Grossberg (1998), whose data the new model resimulates (Section 1). It modifies and extends the disparity energy model of Ohzawa, DeAngelis and Freeman (1990), and keeps the rectification and positional disparity that the FACADE stereo model had added (Grossberg and McLoughlin 1997; McLoughlin and Grossberg 1998), which Read et al. (2002), Cumming (2002) and Tsao and Livingstone (in press) are cited as supporting. The new model keeps rectification as layer 4 preprocessing and uses allelotropic shifts (Figure 3). It contrasts with the unique-matching rule of Marr and Poggio (1976) and Grimson (1981). It is consistent with the lightness model of Grossberg and Todorovic (1988), Grossberg and Kelly (1999), Kelly and Grossberg (2000).

Data sources: McKee et al. (1994, 1995), Smallman and McKee (1995), Schor and Heckmann (1989), Howard and Rogers (1995), Nakayama and Shimojo (1990), Gillam et al. (1995, 1999), Panum (1858), Bakin, Nakayama and Gilbert (2000), Cumming and Parker (2000), Frisby (2001), Wang et al. (2001), Wallach (1976).

Earlier version: Howe and Grossberg (2001), briefly reported results (Section 1).

## Forward and backward references

- Appendix A, eqs. (A1) to (A3): LGN; cited at Section 2.4 (p. 8). Appendix A is after the references in the PDF; it is not in this segment, and I did not check its page in full_text.
- Eq. (A10): displaced vertical contours in front or behind fixation; cited Section 2.1 (p. 6).
- Eqs. (A12) and (A13): monocular boundary outputs added to all depth planes in V2 along their lines of sight; cited Section 2.2 (p. 7) only.
- Eqs. (A17) to (A23): V4 diffusion and gating; cited Section 2.4 (p. 8).
- The disparity filter has no equation cited on these pages beyond the Section 2.3 prose; its mathematics is in Appendix A (not in this segment).
- Appendix B: obligate system; cited Section 2.1 (p. 7) only.
- No table is cited on pp. 1 to 18. The allelotropic shifts are named in the Figure 3 caption and in Section 3.1.1, without a table number.
- Section 3.1.4 is referred back to from Section 2.3. Section 3.3 (Venetian blind) and the da Vinci simulations (Figures 14 and 15) are cited from Section 3.2.1. Those are in later segments.
- Section 4.1 (neurophysiological evidence) is cited from Section 2 as the source of the anatomy; not on these pages.
- The text in these pages depends on later parts for the full mathematics, the other simulations and the neurophysiology.

## Page log

- page_view: p. 1 (title page, unnumbered): title, authors, report number, dates, funding footnote. No content beyond these.
- page_view: p. 1 (PDF 2): abstract and keywords.
- page_view: p. 2 (PDF 3): Section 1 start, Figure 1 model circuit diagram.
- page_view: p. 3 (PDF 4): constraints (1) to (3), Figure 2 same-sign and contrast-invariance schematic.
- page_view: p. 4 (PDF 5): constraint (3) cont., Figure 3 V2 disparity filter, constraint (4) start.
- page_view: p. 5 (PDF 6): constraint (4) cont., constraint (5), FACADE review, monocular-binocular interface.
- page_view: p. 6 (PDF 7): FACADE limit, Section 1 predictions, Section 2, 2.1 start.
- page_view: p. 7 (PDF 8): 2.1 end, 2.2, 2.3 start, false-match discussion.
- page_view: p. 8 (PDF 9): 2.3 end (filter mechanism), 2.4 Surfaces.
- page_view: p. 9 (PDF 10): Figure 4 connected and open boundaries, Section 3 intro, 3.1.1 start.
- page_view: p. 10 (PDF 11): 3.1.1 cont., Figure 5 simulation.
- page_view: p. 11 (PDF 12): stereoacuity paragraph, 3.1.2 start.
- page_view: p. 12 (PDF 13): 3.1.2 cont., Figure 6a and 6b simulations.
- page_view: p. 13 (PDF 14): 3.1.3 Return to dichoptic masking, no figure.
- page_view: p. 14 (PDF 15): Figure 7a and 7b simulations, 3.1.4 start.
- page_view: p. 15 (PDF 16): 3.1.4 cont., 3.2, 3.2.1 start.
- page_view: p. 16 (PDF 17): 3.2.1 cont., Figure 8a and 8b simulations.
- page_view: p. 17 (PDF 18): 3.2.2 start, Figure 9a and 9b simulations.

Bibliography: none on pp. 1 to 18; the references begin on PDF p. 49.

## Segment check

Counted: no numbered or displayed equations on PDF pp. 1 to 18 (text layer and the page image of PDF p. 5 and p. 17 agree). Parameter tables: none. Figures: 15 panels (see Figures and tables). Printed section headings: Abstract, 1, 2, 2.1 to 2.4, 3, 3.1, 3.1.1 to 3.1.4, 3.2, 3.2.1, 3.2.2, all listed under Scope. Page log: all 18 PDF pages (title page and printed pp. 1 to 17) have a line.

Checked against the page image or text: Figure 3 (four matches, two false, schematic), Figure 8a and 8b (page image of PDF p. 17: 8b has three bars per eye and three V4 bars in the fourth plot), Figure 6b, 7a, 9a (text), Figure 5 (text), six Appendix citations (A1 to A3, A10, A12, A13, A17 to A23, B), two parameter values (five depth planes; 185,000 to 333,000 cells), and the Section 3.1.1 to 3.2.2 simulation descriptions.

Corrected (old to new):
- Figure 6b page: "p. 13" to "p. 12" (the figure is on printed p. 12, PDF 13).
- Section 2.3: removed "The text states that the filter is symmetric about fixation." (not in the text).
- Figure count: "Thirteen panels" to "Fifteen panels: six schematic (1, 2a, 2b, 3, 4a, 4b) and nine simulations".
- Equations list: removed "A15 to A17" (not cited in the text).
- Eq. (A10): "cited Section 2" to "cited Section 2.1 (p. 6)".
- Eqs. (A12) and (A13): "monocular and binocular additions ... cited Sections 2.2 and 2.3" to "monocular boundary outputs added to all depth planes ... cited Section 2.2 (p. 7) only".
- Appendix B: "cited Sections 1 and 2.1" to "cited Section 2.1 (p. 7) only".
- Parameters: removed the symbol list (beta, gamma, alpha, theta, eta, mu, s, m_dd') and the claim that they are in Appendix A; the text names none of them on these pages.
- Tables 1 and 2: "cited in Section 2.3 prose and Figure 3 caption" to "No table is cited on pp. 1 to 18".

Not changed: the Appendix A and B page locations, and the bibliography start page, which the segment text does not show.
