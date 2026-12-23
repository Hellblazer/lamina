# Grossberg and Pessoa, Texture segregation, surface representation, and figure-ground separation: segment 1 of 3 (PDF pp. 1 to 17)

## Scope

PDF pages 1 to 17. PDF page 1 is the title page, page 2 the unnumbered abstract, and body pages carry printed folios 1 to 15 (PDF page = folio + 2). Headings as printed, with folio:

- Abstract (unnumbered), folio none (PDF 2)
- 1 Introduction, p. 1
- 1.1 Asymmetries in Chromatic Texture Segregation, p. 3
- 2 Review of FACADE Theory, p. 6
- 2.1 A Monocular BCS Model of Cortical Boundary Segmentation, p. 6
- 2.2 Filling-In of Monocular Surface Representations within the FCS, p. 9
- 2.3 Binocular Boundary Segmentation by the BCS, p. 9
- 2.4 3-D Surface Formation within the FCS, p. 12
- 2.5 The Asymmetry Between Near and Far, p. 14 (the sentence "Because the output" at the foot of p. 14 runs on past this segment)

This part sets up the problem and the machinery. Filtering by oriented spatial-frequency channels is a widespread view of texture segregation. The authors argue it cannot explain the chromatic element-arrangement data of Beck and colleagues, which show three asymmetries: a background effect (strong on black, weak on white), an orientation effect (horizontal interspaces interfere more than vertical ones), and a depth effect (horizontal interspaces seen in front improve segregation, squares in front do not). Section 2 reviews FACADE theory in heuristic terms: the monocular boundary contour system (BCS) and feature contour system (FCS), their binocular copies at different depths, the size-disparity correlation, surface capture by boundaries, and the near-far asymmetry. No simulation or data analysis appears on these pages.

## Content by section

Abstract (p. 2). Chromatic segregation of element-arrangement patterns "cannot be completely explained" by the filtering used for achromatic segregation. The model uses FACADE mechanisms to simulate red and blue square data on equiluminant elements, on dark or light backgrounds, on striped backgrounds and on notched stripes, plus near and far asymmetries under 3-D viewing. Two properties are named: spatial impenetrability (grouping is inhibited across regions of noncolinear elements) and boundary-surface consistency (feedback between boundary and surface removes spurious groupings and separates figure from ground).

1 Introduction (p. 1). The spatial-frequency hypothesis (Bergen and Landy 1991; Daugman 1988; Graham, Beck and Sutter 1992; Malik and Perona 1990; Sutter, Beck, and Graham 1989) casts segregation as oriented spatial-frequency operators resembling cortical simple cells. The authors call it inadequate for image segmentation in general and cite context-sensitive grouping (Beck et al. 1983; Gregory and Heard 1979; Kanizsa 1979; Kawabata 1984; Petry and Meyer 1987; von der Heydt et al. 1984) and 3-D surface representation (Gibson 1950; He and Nakayama 1994; Kanizsa 1979; Nakayama and Shimojo 1990) as further stages. The monocular model of Grossberg and Mingolla (1985a, 1985b, 1987) had multiple-scale filters and grouping; its extension to depth (Grossberg 1987a, 1994, 1995) is FACADE theory. Boundaries and surfaces follow different, complementary rules (Grossberg 1987a; Grossberg, Mingolla, and Todorovic 1989) and interact reciprocally, interpreted as pathways between the interblob and blob streams from V1 to V4 (Grossberg 1994a). Element-arrangement patterns (Beck et al. 1991, 1987; Graham et al. 1992; Sutter et al. 1989) are introduced with Figure 1A. Beck et al. (1987) attributed segregation to oriented simple-cell-like responses, and Sutter et al. (1989) showed segregation is minimal when area times contrast is equal for large and small squares. Beck (1994) and Pessoa, Beck, and Mingolla (1996) extended this to red and blue elements, where segregation falls as interspace luminance rises (p. 2 to 3).

1.1 Asymmetries in Chromatic Texture Segregation (p. 3). Three findings are chosen as the hardest test. (i) Segregation is strong on black and weak on white. Pessoa et al. (1996) found that the interspace-to-square luminance ratio matters, not absolute luminance, and that contrast polarity matters. Full-wave rectification or squaring responds to contrast amount but not polarity, so it does not explain this. (ii) Horizontal interspaces interfere more than vertical ones (Beck 1994). Beck read this as grouping that horizontal interspaces disrupt, since they are orthogonal to the vertical arrangement of squares; the authors say simple filtering cannot readily explain it. (iii) Segregation falls with interspace luminance, and falls faster when the whole interspace or the horizontal interspaces brighten than when the vertical ones do (Beck 1994; the text cites "Figure 6, left"). (iv) Binocular disparity does not help when squares are in front, but helps when horizontal interspaces are in front, where the squares amodally complete behind the lines (Figure 2B, top two rows). Filtering alone cannot account for the change.

2 Review of FACADE Theory (p. 6). FACADE theory has two complementary systems. The BCS forms boundaries, regularizes and completes them, and groups or segregates regions from scenic information at several spatial scales (Grossberg 1987b, 1994; Grossberg and Marshall 1989; Grossberg and McLoughlin 1997; Grossberg and Mingolla 1985a, 1985b, 1987; Grossberg et al. 1995, 1997; Grossberg and Wyse 1991; McLoughlin and Grossberg 1997). The FCS represents surfaces, compensates for illumination and fills in brightness, color, depth and form (Arrington 1994; Cohen and Grossberg 1984; Grossberg 1987a, 1987b; Grossberg and Mingolla 1985a; Grossberg and Todorovic 1988; Grossberg et al. 1995; Paradiso and Nakayama 1991; Pessoa et al. 1995; Neumann 1996). The review is heuristic. Mathematical versions with simulations are cited (Francis and Grossberg 1996a, 1996b; Francis et al. 1994; Gove et al. 1995; Grossberg and McLoughlin 1997; Grossberg et al. 1995; Waxman et al. 1995). The model in this paper is simplified for focus and tractability.

2.1 A Monocular BCS Model of Cortical Boundary Segmentation (pp. 6 to 9). Each BCS copy is a filter followed by a grouping (boundary completion) network. The stream runs from LGN through V1 interblobs and V2 interstripes to V4 (DeYoe and van Essen 1988). LGN ON and OFF cells have antagonistic surrounds and shunting dynamics, which discount the illuminant and extract ratio contrasts (Grossberg 1983; Schiller 1992). Simple cells are oriented, polarity-sensitive, and come in opposite-polarity pairs that compete (Ferster 1988; Liu et al. 1992; Ohzawa et al. 1990). Their half-wave rectified outputs summate at complex cells that pool both polarities, which gives an oriented full-wave rectification of the image. Complex cells feed endstopped hypercomplex cells through spatial competition (excitation at like orientation and position, inhibition of nearby similar orientations) and push-pull orientational competition, with maximal inhibition between perpendicular orientations. Graham et al. (1992) also used a double-filter model but pooled both polarities simultaneously at complex cells; the authors' BCS filters one polarity per simple cell, thresholds that activation, and then pools across polarity at complex cells. Bipole cells are cooperative AND gates. They fire when both lobes of their receptive field carry suitably oriented inducers, and they feed back to hypercomplex cells in a cooperative-competitive (CC) loop. The cells were predicted by Cohen and Grossberg (1984), Grossberg (1984), and Grossberg and Mingolla (1985a, 1985b), then reported in V2 by von der Heydt, Peterhans and Baumgartner (1984). Spatial impenetrability follows: a horizontal bipole cell is inhibited by vertical hypercomplex cells (Grossberg 1987a; Grossberg and Mingolla 1987). Figure 3 shows these stages.

2.2 Filling-In of Monocular Surface Representations within the FCS (p. 9). LGN inputs to ON and OFF filling-in domains (FIDOs) diffuse rapidly across neighboring cells. BCS boundaries restrict diffusion by lowering gap-junction permeability, which makes compartments. OFF activity is subtracted from ON activity at double-opponent cells. In monocular single-scale simulations the double-opponent activity represents surface brightness (Gove et al. 1995; Grossberg et al. 1995).

2.3 Binocular Boundary Segmentation by the BCS (pp. 9 to 12). The binocular theory uses several BCS copies and FCS copies, each at a range of relative depth (Figure 4A). It is meant to explain depth ordering, amodal completion behind opaque occluders, modal completion behind transparent ones, and 2-D pictures giving 3-D percepts. Mathematical definitions are in Grossberg and McLoughlin (1997) and the neural principles in Grossberg (1994). Figure 4B adds BF intercopies, inhibitory gating signals from nearer to farther BCS copies, partially ordered, so that near boundaries prevent far surfaces from filling in behind occluders. Figure 5 gives the macrocircuit. Monocular preprocessing (MPL, MPR) discounts the illuminant and sends pathway 1 to BCS simple cells at several receptive-field sizes, pathway 2 to FCS opponent colors (red-green, blue-yellow, black-white), and pathway 3 to complex cells. Complex cells show the size-disparity correlation (Julesz and Schumer 1981; Kulikowski 1978; Richards and Kaye 1974; Schor and Tyler 1981; Schor and Wood 1983; Schor et al. 1984; Tyler 1975, 1983): larger scales fuse a wider disparity range. Competition across disparity sharpens these. Pathway 4 maps scale into depth: hypercomplex outputs at all scales tuned to one depth range converge on shared bipole cells that feed back to the same hypercomplex cells, giving overlapping CC loops per depth range. Pathways 7 to 10 appear in Figure 5 but are not described in this segment.

2.4 3-D Surface Formation within the FCS (pp. 12 to 14). In the full model, BCS signals both bound the filling-in and generate it, so that FCS signals with no depth selectivity are captured by a surface at a prescribed depth. Pathway 6 (Figure 6A) carries each BCS copy's output to its FCS copy; pathway 5 carries the monocular FCS signals to all FCS copies, a one-to-many input. Each FCS copy holds three FIDO pairs for the opponent colors. Capture requires spatial and orientational coincidence with the BCS inputs, through double-opponent cells, and filling-in is contained only by a connected boundary. Figure 6 gives three feedback interactions: (A) boundaries regulate filling-in of color; (B) a spatial contrast mechanism sets the boundaries of connected filling-in components; (C) contrast-based FCS outputs excite BCS cells at the same disparity and position and inhibit those at smaller disparities ("boundary pruning"). The combined circuit is called a FACADE filter. It passes monocular FIDO output to the binocular FIDO only where monocular FCS inputs match the binocular BCS boundaries, and suppresses all other FCS input.

Each FIDO consists of two opponent syncytia, which feed a double-opponent output network built from (a) and (b) on-center off-surround shunting networks, (c) boundary gating of the diffusive flow across both syncytia, and (d) subtractive opponency between the two networks' outputs (Figure 7). The on-center off-surround networks produce output only where a boundary acts as a barrier and causes a spatial gradient, so brightness or color cannot pass a depth plane that lacks a matching boundary. Double-opponency prevents incorrectly matched 2-D signals from giving visible percepts, notably in binocular rivalry (Grossberg 1994, Sections 45 to 48). The authors predict that the monocular double-opponent cells carry no visible brightness or color. They generate amodal surface percepts that identify occluded surfaces (Grossberg 1997, Section 23).

2.5 The Asymmetry Between Near and Far (pp. 14 to 15). Feedback runs from FCS to BCS and between BCS and FCS copies at different depths. These interactions produce the asymmetry seen when occluders gain ownership of shared boundaries and occluded surfaces are amodally completed behind modal occluders (Grossberg 1994, 1997). Within a monocular FIDO, only regions bounded by a connected boundary can contain their diffusing activity. The rest of the argument is in the next segment.

## Architecture and mechanisms

- Monocular preprocessing (MPL, MPR): illuminant discount; pp. 11 to 12.
- LGN ON and OFF cells, antagonistic surrounds, shunting equations: p. 8.
- BCS simple cells, oriented, polarity-sensitive, opposite-polarity pairs in competition, half-wave rectified: pp. 8 to 9.
- Complex cells pooling both polarities (oriented full-wave rectification): p. 8.
- Endstopped hypercomplex cells, spatial and push-pull orientational competition: p. 8.
- Bipole cells as AND gates, and the CC loop: p. 9.
- Spatial impenetrability (inhibition from perpendicular hypercomplex cells): p. 9.
- BCS and FCS copies by relative depth, and BF intercopies: p. 10.
- Pathways 1 to 3 (preprocessing to BCS, FCS, and complex cells): p. 12.
- Size-disparity correlation and disparity competition: p. 12.
- Scale-into-depth transformation (pathway 4), overlapping CC loops per depth range: p. 12.
- Monocular FIDOs, opponent syncytia, double-opponent cells: pp. 9, 14, 15.
- Filling-in generated and bounded by BCS (pathway 6, pathway 5 to all copies): pp. 12 to 13.
- Surface capture by spatial and orientational coincidence: p. 13.
- FACADE filter (monocular and binocular FIDO matching): pp. 13 to 14.
- Boundary pruning from contrast-based FCS outputs (Figure 6C): p. 13.
- Near-far asymmetry through FCS to BCS feedback: pp. 14 to 15.

## Equations

No numbered or displayed equation appears on pages 1 to 17. The text names stages in words only, and the page images show no equation. The table has no rows for this segment.

| Label as printed | What it defines | Equation as printed | Variables | PDF page |
|---|---|---|---|---|
| none | none | none | none | none |

## Parameters

None. No constant is given a value on pages 1 to 17. The text gives no stimulus size, grid size, kernel scale or threshold.

## Figures and tables

- Figure 1 (p. 2; PDF 4): (A) a pattern of filled and unfilled squares, with arrows marking the surround and the interspace; (B) an even-symmetric operator (excitatory and inhibitory lobes) and two oriented receptive-field sketches, a large vertical one over the striped region and a large oblique one over the checkerboard region. Schematic.
- Figure 2A (p. 4; PDF 6): six chromatic element-arrangement displays of red and blue squares, with squares arranged vertically in the top region and diagonally in the bottom. Backgrounds are black or white, or the interspaces or segments are white (vertical or horizontal). The caption says the displays are intended for illustration of main properties only. Stimulus illustrations, not data.
- Figure 2B (p. 5; PDF 7): stereo pairs for uncrossed fusion, with horizontal interspaces in front, squares in front on white, and small vertical segments added to horizontal lines. Stimulus illustrations, not data.
- Figure 3 (p. 7; PDF 9): schematic of simple, complex, hypercomplex and bipole cells, with excitatory and inhibitory signs. Schematic.
- Figure 4 (p. 10; PDF 12): schematic of BCS and FCS copies by increasing depth, without (A) and with (B) BF intercopies. Schematic.
- Figure 5 (p. 11; PDF 13): macrocircuit of monocular preprocessing, BCS, FCS, and pathways 1 to 10. Schematic.
- Figure 6 (p. 13; PDF 15): FCS to BCS feedback, parts A to C. Schematic.
- Figure 7 (p. 15; PDF 17): FIDO with two opponent syncytia and shunting networks. Schematic.

No table appears. Seven figure numbers (Figures 1 to 7); Figures 1 and 2 have A and B panels, nine panels in all, all schematic or stimulus illustrations; none is data or a simulation.

## Simulations

None on pages 1 to 17. Protocols, inputs and results begin later in the document.

## Claims, predictions, limits

The abstract says chromatic segregation "cannot be completely explained" by the filtering used for achromatic segregation (p. 2). They say filtering alone cannot account for the depth effect (pp. 3 to 6). They say simpler filtering schemes cannot readily explain the horizontal-interspace effect, while "more sophisticated filtering schemes may be able to" (p. 3). They say the depth effect for horizontal interspaces needs figure-ground mechanisms (p. 3). For small vertical segments added to horizontal lines, the Figure 2B caption gives a pop-out account (thinner horizontal lines favour pop-out; the vertical segments make it poorer) and cites no source (p. 5). The Figure 2 caption says the displays are intended for illustration of main properties only (p. 4). They predict that monocular double-opponent cells carry no visible brightness and generate amodal surface percepts (p. 14). They state the model is simplified for focus and tractability (p. 6). The binocular filtering and the surface mechanisms are presented as heuristic summaries; the authors refer the mathematics to Grossberg and McLoughlin (1997) (p. 9).

## Relations

The text names these as predecessors: the monocular model of Grossberg and Mingolla (1985a, 1985b, 1987), extended by Grossberg (1987a, 1994, 1995) into FACADE theory; the mathematical and computational treatment of Grossberg and McLoughlin (1997); and the boundary and surface rules of Grossberg (1987a) and Grossberg, Mingolla and Todorovic (1989). It contrasts itself with Graham, Beck and Sutter (1992), whose double-filter model pools both polarities at complex cells, with Sutter, Beck and Graham (1989) and Beck et al. (1987), who argue that spatial-frequency filtering suffices, and with the filtering accounts of Bergen and Landy (1991), Daugman (1988) and Malik and Perona (1990). The chromatic data come from Beck (1994) and Pessoa, Beck and Mingolla (1996), and the polarity and luminance-ratio result from Pessoa et al. (1996). He and Nakayama (1994) is cited for the surface role.

## Forward and backward references

Pages 1 to 17 refer forward to Section 3, the data analysis (p. 6), and to Grossberg (1994, Sections 45 to 48) and Grossberg (1997, Section 23) for double-opponent and amodal arguments. The text refers to "Figure 6, left" (p. 3; PDF 5) for the interspace-luminance data, but Figure 6 as printed in this segment (p. 13) is the FCS to BCS feedback schematic, so that reference does not resolve inside these pages. The full_text extraction has the same reference once, at line 63. No text on pp. 1 to 17 says which later sections depend on the stages reviewed here.

No equation or symbol defined elsewhere is used on these pages. Circuit pathway numbers 1 to 10 (Figure 5) are defined only partly here: 1 to 6 are described and 7 to 10 are not.

## Page log

page_view: p. 1 — PDF page 1, title block, authors Grossberg and Pessoa, Technical Report CAS/CNS-TR-96-025, footnotes on support and acknowledgments.
page_view: p. 2 — PDF page 2, unnumbered abstract and key words.
page_view: p. 3 — PDF page 3, folio 1: Introduction, element-arrangement patterns, Beck and Sutter references.
page_view: p. 4 — PDF page 4, folio 2: Figure 1 (schematic) and text on the spatial-frequency account, Sutter et al. (1989) and Beck's chromatic luminance result.
page_view: p. 5 — PDF page 5, folio 3: Section 1.1, three asymmetries, and the "Figure 6, left" reference.
page_view: p. 6 — PDF page 6, folio 4: Figure 2A, six chromatic element-arrangement illustrations.
page_view: p. 7 — PDF page 7, folio 5: Figure 2B, stereo illustrations and caption.
page_view: p. 8 — PDF page 8, folio 6: Section 2 opening, FACADE summary, Section 2.1 begins.
page_view: p. 9 — PDF page 9, folio 7: Figure 3 schematic (simple, complex, hypercomplex, bipole cells).
page_view: p. 10 — PDF page 10, folio 8: Section 2.1 continued (LGN, simple and complex cells, CC loop, bipole cells).
page_view: p. 11 — PDF page 11, folio 9: Section 2.1 end (spatial impenetrability) and Section 2.2 and 2.3 opening.
page_view: p. 12 — PDF page 12, folio 10: Figure 4 schematic (BCS and FCS copies, BF intercopies).
page_view: p. 13 — PDF page 13, folio 11: Figure 5 macrocircuit, pathways 1 to 10.
page_view: p. 14 — PDF page 14, folio 12: Section 2.3 on pathways 1 to 4, size-disparity correlation, Section 2.4 opening.
page_view: p. 15 — PDF page 15, folio 13: Section 2.4 on surface capture, Figure 6 (FCS to BCS feedback schematic).
page_view: p. 16 — PDF page 16, folio 14: FACADE filter, FIDO summary, Section 2.5 opening.
page_view: p. 17 — PDF page 17, folio 15: Figure 7 FIDO schematic; the sentence from p. 14 continues past this page.

Bibliography: no reference list on pages 1 to 17. The references lie outside this segment.

## Segment check

Counted: numbered or displayed equations on pp. 1 to 17: 0. The text layer has no equation numbers and no "=" sign outside the page markers. Page images were viewed for PDF pp. 4 to 17 (second verification); pp. 1 to 3 were checked by text layer only. Parameter tables: 0. Tables: 0. Figure panels: 9 (Figures 1A, 1B, 2A, 2B, 3, 4, 5, 6, 7), all viewed. Printed headings: 9 (Abstract, 1, 1.1, 2, 2.1 to 2.5), all present on the pages stated.

Added: nothing. No equation, parameter, table, figure or heading was missing.

Corrected (old to new):
- Sutter et al. (1989), Section 1: "segregation vanishes when area times contrast is equal" to "segregation is minimal when area times contrast is equal" (p. 2 text says "minimal").
- Depth-effect claim in Section 1.1 summary: "needs figure-ground mechanisms (p. 4)" to "(p. 3)"; the sentence is on printed p. 3.
- Figure 1 entry: added the surround and interspace arrows in panel A and the two receptive-field sketches in panel B, which the entry had left out.
- Figure 2A entry: added the layout (squares vertical in the top region, diagonal in the bottom) and the caption's wording "intended for illustration of main properties only".
- Figure 2B pop-out claim: "cite it as based on informal observations" to "the Figure 2B caption gives a pop-out account ... and cites no source (p. 5)". The text has no "informal" or observation wording on pp. 3 to 5.
- Figure count: "Seven figures" to seven figure numbers with nine panels.

Verified without change: the Section 1.1 items (i) to (iv) against p. 3; the Figure 5 pathways 1 to 10 and the Figure 6 A to C feedback; the Figure 7 FIDO structure; the Figure 3 and Figure 4 descriptions; the Figure 2B stereo content; the "Figure 6, left" reference not resolving on pp. 1 to 17; the Section 3 forward reference (p. 6); the Page log, which has a line for each of pp. 1 to 17 with none missing.
