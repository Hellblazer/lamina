# Grossberg and Howe (2002), segment 2 of 3: PDF pages 19 to 36

## Scope

PDF pages 19 to 36 (printed pages 18 to 35). Page 19 carries the end of 3.2.2 and the start of 3.2.3. The bibliography is not in this segment; references begin later in the document (PDF page 49 per the whole-document note). Pages 19 to 36 have no numbered or displayed equation. The Appendix A equations start on PDF page 37, which is segment 3.

Section headings as printed, with the PDF page where each begins:
3.2.3 The ratio rule (19); 3.2.4 Exception to the ratio rule (20); 3.3 The Venetian blind effect (20); 3.4 Stereopsis with opposite contrast stimuli (23); 3.5 Da Vinci stereopsis (24); 3.5.1 Stimuli of Nakayama and Shimojo (1990) (25); 3.5.2 Stimulus of Gillam, Blackburn and Nakayama (1999) (27); 3.6 Lightness illusions (29); 4 Discussion (30); 4.1 Supporting physiological and anatomical data (30); 4.1.1 V1 binocular boundaries (30); 4.1.2 V1 monocular boundaries (31); 4.1.3 V2 boundaries (31); 4.1.4 Surfaces (31); 4.2 Comparison with other theories and models (32); 4.3 Model robustness and complexity (33); 4.4 Generalizing to Natural images, 3D Boundary Completion and 3D Attention (33); Appendix A: Model Equations (36, heading and introduction only).

This part of the paper tests the model's stereo stages against a run of published stimuli. It covers the ratio constraint on fusion, the Venetian blind effect, opposite-contrast stereopsis, da Vinci stereopsis (Nakayama and Shimojo; Gillam et al.), and the Craik-O'Brian-Cornsweet lightness effect. Section 4 then ties the model to the physiology it predicts, compares it with other models, argues that each of the four networks is needed, and sketches the 3D LAMINART extension to slanted surfaces, 3D boundary completion and attention.

## Content by section

3.2.3 The ratio rule (p. 19). The control experiment and the two odd-contrast experiments of Smallman and McKee (1995) differ only in the contrast of the left bar of the left input. The text states the critical contrast difference as a ratio constraint on the two eyes' contrasts. The critical ratio varied between subjects. The text says the model's maximum fusible contrast difference, plotted on log axes, has a best-fit line of slope 1 across both sets of data, which the authors take as consistency with the ratio rule.

3.2.4 Exception to the ratio rule (p. 20). Smallman and McKee (1995) found that when each eye sees a single bar, the bars match whatever their contrast difference. The model simulates this as dichoptic masking without retinal correspondence and refers back to Section 3.1.1 and Figure 5 (PDF 11, segment 1).

3.3 The Venetian blind effect (p. 20). The stereogram is from Howard and Rogers (1995, Figure 7.21). Every second bar of the low-frequency left grating corresponds to every third bar of the high-frequency right grating. Howard and Rogers describe the percept as short three-bar ramps sloping up from left to right, with steep returns. The model reproduces it: bar 1 in the zero plane, bar 2 near, bar 3 far, then the pattern repeats (Figure 11). The authors split the stimulus into the corresponding-bar part (Figure 12a) and the remaining bars (Figure 12b), which is Panum's limiting case, and add the two percepts. They conclude the effect is a complex case of the correspondence problem and Panum's limiting case.

3.4 Stereopsis with opposite contrast stimuli (pp. 23 to 24). Polarity-reversed stereograms (Figure 13a and 13b) are simulated. In 13a one pair of same-polarity edges fuses, giving a surface in one far plane. The model predicts that the degree of depth is set by the disparity of the fused edges. Howe and Watanabe (2002) are reported to favour this over a fixation-plane bias. In 13b, after a vergence change, two equally strong binocular boundaries do not suppress each other. No region is closed, so the model predicts no stable depth, and the authors add that binocular rivalry, which the model does not simulate, could give unstable surfaces (Grossberg 1987). The text says whether an anticorrelated stereogram gives stable depth depends on vergence, and attention could choose between the two matchings (Section 4.4). The model suggests that complex anticorrelated stereograms give little depth because unambiguous fusion gets harder as elements are added (p. 24).

3.5 Da Vinci stereopsis (p. 24). Monocular-binocular occlusion stimuli are introduced.

3.5.1 Stimuli of Nakayama and Shimojo (1990) (p. 25 to 26). A thick bar is seen by both eyes and a thin bar by the right eye only. Subjects see the thin bar behind the thick bar, at the depth given by fusing the right edges of the two bars (Figure 14a). The polarity-reversed version (Figure 14b, binocular bar white, monocular bar black) fuses the left edge of the thin bar instead, and gives the same percept. The authors state that this percept can be generated without independent knowledge of occlusion, which they say contradicts Nakayama and Shimojo's claim (see Section 4.2). The small squares in the top row are diffusion artefacts of a coarse grid that go away at high resolution.

3.5.2 Stimulus of Gillam, Blackburn and Nakayama (1999) (pp. 27 to 28). In Figure 15a the right eye sees two thin bars and the left eye one thick bar. Subjects report a thin near bar and a thin far bar. Gillam et al. argued that monocular gaps can induce stereopsis. The authors separate their display from Nakayama and Shimojo's, on the grounds that the latter depends on the separation of a monocular bar from a binocular bar. In 15b one right-eye bar is seen only monocularly, and the model predicts three surfaces at three depths.

3.6 Lightness illusions (p. 29). The V4 filling-in mechanism is said to be the one Grossberg and Todorovic (1988) used for lightness illusions. The authors claim the model therefore covers the same set of illusions, and cite Grossberg and Kelly (1999), Grossberg and Pessoa (1998), Kelly and Grossberg (2000) and Pessoa, Mingolla and Neumann (1995) as work on the same filling-in mechanism. The Craik-O'Brian-Cornsweet effect is simulated with binocular input, where Grossberg and Todorovic (1988) used monocular input. The left region looks darker, which the model attributes to the darker lightness signals from the left side of the cusp spreading through V4 in the nearest plane (Figure 16).

4 Discussion, 4.1 (p. 30 to 31). The authors say the model makes three predictions beyond current data: an inhibitory V1 circuit in layers 3B and 2/3A that switches off binocular cells when the two eyes differ too much in contrast; line-of-sight inhibition in a V2 disparity filter; and V4 surface filling-in. Section 4.1 gives the matching data for each. V1 layer 4 is the input layer, parvocellular input is taken from Schiller et al. (1990), and layer 4 outputs to 3B but not 2/3A (Callaway 1998). Layer 3B holds simple cells with polarity-specific binocular matching, and 2/3A pools both polarities. The obligate cells of Poggio (1991) (about 40 per cent of tuned excitatory neurons in Poggio and Talbot 1981) are placed in 2/3A and 3B interblobs. Section 4.1.2 says V1 monocular boundaries are a simplified form of the binocular network. Section 4.1.3 places the V2 boundaries in the pale stripes, with the disparity filter that suppresses false matches (Cumming and Parker 2000; Bakin et al. 2000). Section 4.1.4 says surfaces come from V1 blobs, V2 thin stripes and V4.

4.2 Comparison with other theories and models (p. 32 to 33). The ecological optics hypothesis of Nakayama and Shimojo (1990) is said to fit Figures 14 and 15 but not Figure 13. The disparity energy model (Ohzawa et al. 1990) and its extension by Fleet et al. (1996) are discussed. The unique-matching rule (Marr and Poggio 1976; Grimson 1981) is said to fail in Panum's limiting case (Panum 1858; Gillam et al. 1995; McKee et al. 1995). Grossberg and McLoughlin (1997) and McLoughlin and Grossberg (1998) had a non-laminar disparity filter. The present paper corrects their prediction about single bars: their model put unfused boundaries in the fixation plane, and this one adds them to all planes and lets the V2 filter remove them. The McCollough-effect model of Grossberg, Hwang and Mingolla (2002) is discussed, and the authors say that adding or omitting obligate cells would not change its simulations.

4.3 Model robustness and complexity (p. 33). Parameter values can vary widely, and only their relative sizes matter. Each of the four networks (V1 binocular, V1 monocular, V2 disparity filter, V4 surfaces) is said to be needed, with the reasons given for each. The authors say the model is "too simple" to explain all depth data.

4.4 Generalizing to natural images, 3D boundary completion and 3D attention (pp. 33 to 34). Two limits are named: the model represents only flat planes facing the observer, and it does not complete boundaries across missing pixels, nor model learning or top-down attention. The fix is the LAMINART model (Grossberg 1999; Grossberg, Mingolla and Ross 1997; Grossberg and Raizada 2000; Raizada and Grossberg 2001; Grossberg and Williamson 2001). Section 4.4 proposes that layer 4 drives 3B simple cells, which drive 2/3A complex cells; that 2/3A binocular cells code different disparities; and that layer 5 horizontal axons contact the layer 6 cells that feed back to layer 4 (Callaway and Wiser 1996). The layer 5-to-6 contacts are assumed to form in development as in Grossberg and Williamson (2001). This is described in words, with no equations or simulation. Slanted surfaces are said to be treated by Swaminathan and Grossberg (2001).

Appendix A (p. 36). The introduction says capital letters are variables and lower-case letters are constants, that Appendix A is read with Figure 1, and that each eye's stimulus is on a grid 55 units high and 70 wide, except for some figures (the sentence continues on PDF 37).

## Architecture and mechanisms

Stages used or described on these pages, with pages.
- Monocular-binocular interface: monocular boundaries are added to every depth plane in the V2 disparity filter along their lines of sight (pp. 19, 23, 25, 27, 28, 30).
- V2 disparity filter in the V2 pale stripes, with line-of-sight inhibition (cells sharing a monocular line of sight). The binocular boundaries are stronger and suppress the rest (pp. 19, 23, 25, 27, 28, 30, 31).
- V1 obligate cells in layers 2/3A and 3B: they respond to binocular, not monocular, stimulation (p. 31), and only when the two eyes' inputs are of approximately equal magnitude; the interneurons suppress them when the inputs differ too much (PDF 7 and 8). The ratio rule behaviour is on pp. 19 and 20.
- V1 binocular and monocular boundaries and their layers: layer 4 input, 3B, 2/3A, with 2/3A pooling both polarities (p. 31).
- V4 surface filling-in: boundary-gated diffusion of lightness, which fills only closed regions (pp. 19, 25, 27, 28, 29, 30, 31).
- Monocular-binocular interaction for da Vinci stereopsis, simulated without independent occlusion knowledge (pp. 25, 26, 27).
- LAMINART feedback loop, 2/3A to 6 to 4 to 3B to 2/3A, with layer 5 horizontal axons to layer 6 in the 3D extension (pp. 34, 36).
- Layer 6 to layer 4 top-down attention: shown in the Figure 17b caption (p. 35); the 3D version is stated on p. 36.

## Equations

No numbered or displayed equations appear on PDF pages 19 to 36. The table has no rows for this segment. The text uses symbols and pointers to Appendix A but writes no equation here.

## Parameters

grid: 55 units high by 70 units wide, per eye (Appendix A introduction, PDF p. 36). The sentence continues on PDF p. 37 with exceptions for some figures. This is the only constant given a value on these pages.

Stimulus geometry given in the figures and text, not as parameters: four left-eye bars against six right-eye bars (Figure 11); the right eye sees twice as many bars as the left (Figure 12b, p. 22); 3-bar Venetian blind ramps.

## Figures and tables

Figure 10 (p. 20): log-log simulation plot of the ratio constraint. Simulation. Crosses and circles lie on one line of slope 1.
Figure 11 (p. 21): simulation of the Venetian blind stereogram, five rows (V4, V2 final, V2 initial, V1 binocular, inputs). Simulation.
Figure 12a and 12b (p. 22): simulation of the two components of Figure 11, the corresponding-bar part and Panum's limiting case. Simulation.
Figure 13a and 13b (p. 23): simulation of a polarity-reversed stereogram at two vergence positions. Simulation.
Figure 14a and 14b (p. 26): simulation of Nakayama and Shimojo's da Vinci stimuli, conventional and polarity-reversed. Simulation.
Figure 15a and 15b (p. 28): simulation of the Gillam et al. stimulus and a variant with a monocular middle bar. Simulation.
Figure 16 (p. 30): simulation of the Craik-O'Brian-Cornsweet effect with binocular input. Simulation.
Figure 17 (p. 35): LAMINART architecture (a to e), reprinted from Grossberg and Raizada (2000). Schematic.
Figure 18 (p. 36): 3D LAMINART circuit with V2 and V1 layers 2/3A, 3B, 4, 5, 6 and LGN. Schematic.

No data tables on these pages. Figure 10 plots model output, not measured data.

## Simulations

Eleven simulation panels are shown on these pages (each a and b panel counts separately, and 11 and 12a and 12b are one stimulus in two parts).

1. Ratio constraint (Figure 10, p. 20). Inputs: one bar per eye at varied contrast, with one odd bar higher or lower. Reported: the minimum contrast of the lower bar that still fuses, plotted against the higher bar's contrast, on a line of slope 1. The caption and text give the two symbols opposite meanings, so the mapping is uncertain.
2. Venetian blind (Figure 11, p. 21). Inputs: a four-bar left grating and a six-bar right grating. Reported: bars 1, 2 and 3 in zero, near and far planes, then repeating.
3. Venetian blind component a (Figure 12a, p. 22). Corresponding bars only. Reported: zero plane.
4. Venetian blind component b (Figure 12b, p. 22). Panum's limiting case, two right bars per left bar. Reported: each left bar fused with two right bars.
5. Polarity-reversed, one vergence (Figure 13a, p. 23). Reported: one surface in the far plane.
6. Polarity-reversed, second vergence (Figure 13b, p. 23). Reported: two equal binocular boundaries, no enclosed region, no stable depth.
7. Nakayama and Shimojo, conventional (Figure 14a, p. 26). Reported: thick bar in a near plane, thin bar in a far plane.
8. Nakayama and Shimojo, polarity-reversed (Figure 14b, p. 26). Reported: same percept as 14a.
9. Gillam et al. (Figure 15a, p. 28). Two thin right-eye bars, one thick left-eye bar. Reported: thin near bar and thin far bar.
10. Gillam et al. variant (Figure 15b, p. 28). Middle right-eye bar monocular. Reported: three surfaces at three depths.
11. Craik-O'Brian-Cornsweet (Figure 16, p. 30). Binocular input, two regions of equal lightness with a cusp. Reported: the left region appears darker, uniformly.

No simulation parameters are tabulated for any figure on these pages. The figures do not print grid sizes except in the Appendix A introduction.

## Claims, predictions, limits

Claims stated in these pages: the model reproduces the ratio constraint, the Venetian blind percept, the Nakayama and Shimojo and Gillam et al. da Vinci percepts, the opposite-contrast depth prediction, the Craik-O'Brian-Cornsweet lightness effect, and that the same filling-in mechanism explains other lightness illusions (3.6). The authors claim the model is consistent with known physiology in layers 4, 3B, 2/3A, V2 pale stripes and V4 (4.1), and that each network is needed (4.3).

Predictions: an inhibitory V1 circuit in 3B and 2/3A that switches off binocular cells when the eyes differ too much in contrast; the V2 disparity filter with line-of-sight inhibition; V4 filling-in producing visible surfaces; the depth of polarity-reversed stereograms set by the fused edges alone; and the single-bar case is exempt from the ratio rule (3.2.4).

Limits: flat planes only; no boundary completion across missing pixels, no learning, no top-down attention in the built model (4.4); no V3, V3A or MT (4.1); no binocular rivalry (3.4); no stable depth for the 13b case; small simulation grids with pixel-scale diffusion artefacts (3.5.1).

## Relations

Builds on or refines: Grossberg and McLoughlin (1997) and McLoughlin and Grossberg (1998), the non-laminar disparity filter, which this paper refines (4.2). LAMINART (Grossberg 1999; Grossberg, Mingolla and Ross 1997; Grossberg and Raizada 2000; Raizada and Grossberg 2001; Grossberg and Williamson 2001) for the 3D extension (4.4). Grossberg and Todorovic (1988) for filling-in and lightness (3.6). Poggio (1991) for obligate cells (4.1.1). Callaway (1998) and Callaway and Wiser (1996) for layer projections (4.1, 4.4).

Contrasted with: the ecological optics hypothesis of Nakayama and Shimojo (1990), which the authors say cannot explain Figure 13 (4.2); the disparity energy model of Ohzawa et al. (1990), which the model modifies, and Fleet et al. (1996) (4.2); the unique-matching rule of Marr and Poggio (1976) and Grimson (1981) (4.2); Gillam et al. (1999) on monocular gaps (3.5.2); Grossberg, Hwang and Mingolla (2002), the McCollough-effect model (4.2); Smallman and McKee (1995), whose ratio rule the model is said to follow (3.2.3, 3.2.4).

Data the text cites from others: Howard and Rogers (1995), Howe and Watanabe (2002), Krol and van de Grind (1983), Julesz (1971), Smallman and McKee (1995), McKee et al. (1994, 1995). The paper gives no new psychophysics here.

## Forward and backward references

Backward: Figure 1 model diagram (cited on pp. 30, 33, 36; not shown in this segment); Section 2.1 and 2.2 for the binocular and monocular networks (cited on p. 31); Section 2.3 and Figure 3 for the disparity filter and the allelotropic shift (cited on p. 34); Section 3.1.1 and Figure 5 (PDF p. 11) for dichoptic masking, cited on p. 20; Section 3.1.4 for Panum's limiting case, cited on p. 22; Section 3.2.1 for the correspondence control, cited on p. 19; Section 4.2 for occlusion (cited on p. 25).

Forward: Section 4.4 is cited on p. 24 for the attentional extension of 13b. Appendix A (PDF p. 36 onwards) gives the equations that the Section 4 claims rest on. The Appendix A introduction tells the reader to read it with Figure 1. Figure 19 (PDF p. 39) and Figure 20 (PDF p. 44) are later simulation and phase plots, outside this segment. Section 4.4's 3D model is not simulated in this paper (the text gives no simulation), so nothing later in the text depends on the 3D circuit for its results.

Symbols: none on pages 19 to 36 are defined here that the reader would need from earlier pages except the disparity-filter terms (line-of-sight inhibition, depth inhibition, allelotropic shift), which appear in Section 2.3 (PDF p. 8, per the whole-document note).

## Page log

page_view: p. 19 — end of 3.2.2 and 3.2.3 ratio-rule text; no figure. Text only.
page_view: p. 20 — Figure 10 log-log plot (axes -1 to -0.1 and -1.1 to -0.2), crosses on the one-high-bar case, circles on the converse, all points on one line of slope 1; caption; 3.2.4; 3.3 start (Howard and Rogers).
page_view: p. 21 — Figure 11, Venetian blind simulation: left grating four bars, right grating six, five rows (V4 surfaces, V2 final, V2 initial, V1 binocular, inputs). Caption and the first part of the Panum-component text.
page_view: p. 22 — Figure 12a and 12b, the two components of the Venetian blind stimulus; text on Panum's limiting case and the additive percept.
page_view: p. 23 — 3.4 heading; Figure 13a and 13b (polarity-reversed simulation, same five-row layout); text on 13a.
page_view: p. 24 — 3.4 continued (13b, vergence, rivalry, complex anticorrelated stereograms); 3.5 heading and opening paragraph.
page_view: p. 25 — 3.5.1 text (Nakayama and Shimojo, thick and thin bar, diffusion artefacts).
page_view: p. 26 — Figure 14a and 14b (da Vinci simulation, conventional and polarity-reversed); text on the polarity-reversed case and the occlusion claim.
page_view: p. 27 — 3.5.2 text (Gillam, Blackburn and Nakayama; monocular gaps).
page_view: p. 28 — Figure 15a and 15b (Gillam simulation and monocular-middle-bar variant); text on the 15b percept.
page_view: p. 29 — 3.6 lightness text (filling-in, Grossberg and Todorovic 1988, binocular COCE).
page_view: p. 30 — Figure 16 (COCE simulation, five columns by five rows as in Figure 11, the two stimuli in the middle two panels of the bottom row); 4 Discussion and 4.1 opening; 4.1.1 heading and start.
page_view: p. 31 — 4.1.1 continued (layers 4, 3B, 2/3A, obligate cells), 4.1.2, 4.1.3 (V2 pale stripes, false matches), 4.1.4 (surfaces).
page_view: p. 32 — 4.2 text (ecological optics, disparity energy, unique matching, Grossberg and McLoughlin correction).
page_view: p. 33 — 4.2 end (McCollough model), 4.3 (robustness, complexity), 4.4 opening (two impediments).
page_view: p. 34 — 4.4 text (slanted surfaces, boundary completion, LAMINART, layer 3B and 2/3A routing); no figure. Figure 17 is on p. 35.
page_view: p. 35 — Figure 17 (a to e), LAMINART architecture reprinted from Grossberg and Raizada (2000).
page_view: p. 36 — Figure 18, 3D LAMINART circuit with V2 and V1 layers; text on layer 5 to 6 feedback, on-page layer 3B; Appendix A heading and introduction (grid 55 by 70).

Pages in this segment with no content beyond text: 19, 24, 25, 27, 29, 31, 32, 33, 34.
All 18 pages viewed at 130 dpi. No page needed 200 dpi (no equations or parameter tables on these pages).

## Segment check

Counted: 0 numbered or displayed equations on PDF pages 19 to 36 (text layer, confirmed on the rendered pages 20, 21, 23, 28, 30 and 36). Figures 10 to 18 are present: Figure 10 (p. 20), 11 (p. 21), 12 (p. 22), 13 (p. 23), 14 (p. 26), 15 (p. 28), 16 (p. 30), 17 (p. 35), 18 (p. 36). That is 11 simulation panel sets plus two schematics. Section headings: the 18 headings in the note's scope list (3.2.3 to Appendix A) are on the pages given, per the text layer. Parameter tables: none; the one numeric constant is the grid size on p. 36.

Added: nothing. No equation, table or figure was missing from the note.

Corrected:
- Architecture bullet 2: "V2 disparity filter, pale stripes, layer 3B, ... and inhibition across depth within the same cyclopean position" to "V2 disparity filter in the V2 pale stripes, with line-of-sight inhibition". The text places the filter in the V2 pale stripes, not in V1 layer 3B, and states the inhibition only along lines of sight.
- Architecture bullet 3: "V1 layer 3B binocular cells that are obligate: they respond when both eyes give similar contrast" to "V1 obligate cells in layers 2/3A and 3B: they respond to binocular, not monocular, stimulation". The text (p. 31) says obligate cells respond only to binocular stimulation. The page also gives the magnitude criterion (PDF 7 and 8: approximately equal inputs from the two eyes), so the bullet keeps both; the first version of this correction wrongly dropped the magnitude criterion.
- Figures list: Figure 17 page 34 to 35 (the caption is on PDF p. 35, as the page log already said).
- Page log p. 30: "four panels" to five columns by five rows, the COCE stimuli in the middle two panels of the bottom row.

Not verified here: the page-log claim that all 18 pages were viewed at 130 dpi. I rendered and looked at pages 20, 21, 23, 28, 30 and 36 only. Checked items against the page image: Figure 10 axes (-1 to -0.1 and -1.1 to -0.2), its symbol meaning (crosses one high bar, circles the converse, matching the caption), and its slope of about 1; Figure 11 (four left bars, six right bars, five rows); Figure 13 (one binocular bar in 13a, two in 13b); Figure 15 (two thin right bars and one thick left bar in 15a; three right bars in 15b); Figure 16 layout; grid 55 by 70 on p. 36; Figure 17 on p. 35 and Figure 18 on p. 36. Equation rows: none exist, so none could be checked. The fifteen-item minimum was not met on a page with no equations; the count is about 12 items.
