# 1.12.397 segment 1 of 5: PDF pages 1-19 (printed pages 1-17)

## Scope

PDF pages 1 to 19. Printed page numbers are PDF page minus 2 (PDF 3 = printed 1, PDF 19 = printed 17). PDF 1 is the title page and PDF 2 the abstract. Headings as printed:

- Abstract (PDF 2)
- 1 Introduction (printed 1-4; PDF 3-6)
- 2 Model description (printed 5; PDF 7)
- 2.1 Laminar Architecture (printed 8-9; PDF 10-11)
- 2.2 V1 colinear bipole cells (printed 9-10; PDF 11-12)
- 2.3 V1 and V2 angle cells (printed 10-11; PDF 12-13)
- 2.4 V2 disparity-gradient cells (printed 11-12; PDF 13-14)
- 2.5 V4 surface representation (printed 14-15; PDF 16-17)
- 3 Overview of model interpretation of 2D images in 3D (printed 16-17; PDF 18-19)

Bibliography: none in these pages. The references in the text run to later pages of the document.

This part introduces the 3D LAMINART model, a laminar cortical circuit for perceiving slanted and curved 3D surfaces and 2D images such as Necker cubes. It argues that three cell types (colinear bipole cells, non-colinear "angle" cells, and disparity-gradient cells) are variants of one perceptual grouping design in layer 2/3A of V1 and V2. It states the filling-in problem for curved surfaces that the model solves (the lightness dissipation problem, section 2.5), and it gives the architecture in Figures 2 and 3. Section 3 is a qualitative account of how angle cells bias disparity-gradient cells toward near-to-far, flat, or far-to-near interpretations. No simulation results appear in these pages; Section 4 is later.

## Content by section

**Abstract (PDF 2).** Summarises the whole report: 3D boundaries from non-classical interactions in V1 and V2; the unified grouping circuit; simulations of colinear and angle selectivity, slanted-surface boundaries, 3D filling-in, Necker cube representation and bistability; slant aftereffects and 3D neon colour spreading; habituating transmitters that control development and bistability; attention propagating along object boundaries.

**1 Introduction (printed 1-4).** Monocular cues are ambiguous (Figure 1a, same parallelogram read as near-to-far or far-to-near depending on context; Kawabata 1986 on Necker cube percepts changing over time). Reviews disparity and neurophysiology: V2 cells tuned to relative disparity (Thomas et al. 2002), disparity edges (von der Heydt et al. 2000), angles (Pasupathy and Connor 1999), border ownership (Zhou et al. 2000), figure-ground (Bakin et al. 2000); V4 cells for slanted 3D boundaries (Hinkle and Connor 2001); curvature tuning in V4, IT and parietal cortex. Reviews psychophysics of disparity gradients: pre-attentive detection of slant targets (Holliday and Braddick 1991; He and Nakayama 1995; Nakayama and Silverman 1986); tracking on slanted surfaces (Viswanathan and Mingolla 1999); disparity-gradient aftereffects (Ryan and Gillam 1993; Lee 1999). Cites illusory surface work (Nakayama and Shimojo 1992) and the cube colinearity case (Tse 1999, Figure 1b). Printed p. 4 states the central proposal: boundary grouping and surface filling-in are distinct and complementary (Grossberg 1984, 1994; Grossberg and Mingolla 1985a; Grossberg and Todorovic 1988; Grossberg 2000); filling-in must be controlled across depth planes. The model's three cell types are said to share one design theme of horizontal connections in layer 2/3A, with statistics of the visual environment setting their distribution. Habituation is said to drive development (Grossberg and Seitz 2003; Grunewald and Grossberg 1998; Olson and Grossberg 1998). The 3D LAMINART model extends the 2D LAMINART (Grossberg 1999; Grossberg et al. 1997; Grossberg and Raizada 2000; Grossberg and Williamson 2001; Raizada and Grossberg 2001) and the planar-3D extension of Grossberg and Howe (2003), which in turn embeds FACADE concepts (Grossberg 1994; Grossberg and McLoughlin 1997; McLoughlin and Grossberg 1998). The claimed novelty is that 3D grouping mechanisms are essential for the slanted and curved data (printed p. 5).

**2 Model description (printed 5-7).** Adds three cell types to the 3D LAMINART: colinear bipole cells, non-colinear bipole cells (angle cells), and disparity-gradient cells. Colinear and angle cells are activated by line segments and angles. Disparity-gradient cells group boundaries across depth and control filling-in. Figure 2a is the block diagram; Figure 2b the laminar circuit. Figure 3 is the fuller laminar scheme. The simulations omit the interactions in layers 1, 4 and 6 (printed 8); Figure 3 shows how they embed (printed 7).

**2.1 Laminar Architecture (printed 8-9).** The cell placements are offered as best-available interpretation, not experimental fact. The authors say that "definitive" anatomical and neurophysiological experiments on 3D slanted and curved surface perception have not been done, and they present the cell types as testable predictions. The order of operations is claimed to be fixed. Layer 2/3A of V1 has complex cells (inputs from simple cells of opposite polarity, Callaway 1998; Poggio 1972). Binocular combination in 3B and 2/3A is taken from Grossberg and Howe (2002) and assumed already computed. The V1 2/3A to V2 2/3A projection cites Tootell and Hamilton (1989). The V2 angle cells follow Pasupathy and Connor (1999). Curved 3D boundaries generalise the 2D bipole receptive field; relatability (Kellman and Shipley 1991) is said to extend to 3D (Kellman 2003). Appendix Section B.4.4 is cited for this (printed 9). Angle cells and disparity-gradient cells interact in layer 2/3A of V2 (Amir et al. 1993). Feedback from V2 to V1 is on-centre off-surround via layer 6 of V2 and 6 to 4 interactions of V1, citing Hupe et al. (1998), Grossberg (1999), Grossberg and Raizada (2000), and Lee and Blake (2002) on reduced V1 activity during binocular rivalry. The article restricts itself to straight (slanted) groupings and says the results generalise to curved surfaces.

**2.2 V1 colinear bipole cells (printed 9-10).** Long-range horizontal connections in layer 2/3A link colinear segments among cells tuned to the same disparity, citing Callaway (1998), Bosking et al. (1997), Schmidt et al. (1997), and Grossberg and Williamson (2001) on development. Excitation through the horizontal connections is balanced by disynaptic inhibition through interneuron pools. One-sided input gives "one-against-one" and does not reach threshold. Input from one side combined with bottom-up input can activate the cell (Bringuier et al. 1999; Crook et al. 2002; see Appendix equation (3)). Two-sided input gives "two-against-one" and reaches threshold (von der Heydt and Peterhans 1989; von der Heydt et al. 1984). The section cites attention and grouping work (Grossberg and Raizada 2000; Ito and Gilbert 1999; Roelfsema et al. 1998; Roelfsema and Spekreijse 1999; Bakin et al. 2000; Kapadia et al. 1995; Polat et al. 1998).

**2.3 V1 and V2 angle cells (printed 10-11).** Reviews angle-tuned cells in cat area 17 (Shevelev 1998), macaque V2 (Hegde and Van Essen 2000) and V4 (Pasupathy and Connor 1999). The model's non-colinear bipole cells in V1 layer 2/3A are tuned to angles through horizontal connections at different orientations (Grossberg and Mingolla 1987; Neumann and Stiehl 1990). They need input from two or three sides, and in the absence of bottom-up input they are activated only when they receive sufficient excitation from all their sides. V2 angle cells in layer 2/3A get bottom-up input from V1 angle cells and horizontal input from disparity-gradient cells. V2 horizontal connections are longer than V1's (Amir et al. 1993; Grosof et al. 1993; Ramsden et al. 2001; von der Heydt et al. 1984).

**2.4 V2 disparity-gradient cells (printed 11-12).** Reviews relative-disparity sensitivity (DeAngelis 2000), the aftereffects of Ryan and Gillam (1993), Lee (1999) (aftereffect slant opposite to adapting slant), and Seyama et al. (2000) (tilt dependence). Neurophysiology: relative disparity in V2 (Thomas et al. 2002); disparity-gradient bar cells in V4 (Hinkle and Connor 2001); slant and tilt cells in MT (Nguyenkim and DeAngelis 2001); parietal (Sakata et al. 1999) and IT (Janssen et al. 2000). Model: V2 layer 2/3A disparity-gradient cells are tuned to disparity and gradient, are orientation-tuned, receive bottom-up input from V1 colinear cells, and horizontal input from V2 angle cells and other disparity-gradient cells.

**2.5 V4 surface representation (printed 14-15).** Surfaces are filled in between boundaries at corresponding disparities in V4 (Grossberg 1994; Grossberg and Todorovic 1988). Filling-in support is cited from Paradiso and Nakayama (1991), Pessoa and Neumann (1998), Pessoa, Thompson and Noe (1998), Lamme et al. (1999), Rossi et al. (1996). Previous models (Grossberg 1997; Kelly and Grossberg 2000) had a boundary act as a barrier only at its own depth. The problem posed is the "lightness dissipation problem": a slanted surface's boundary has gaps at some depths and not others, so lightness could leak out. The solution (printed p. 15, Figure 5) is that a boundary is a strong barrier at its own depth and a weak barrier at nearby depths. This makes closed compartments at each depth. The filled-in activity is stronger where boundaries are strong, because lightness dissipates more through weak boundaries. The tilted surface representation is attributed to this differential filling-in (Section 4.6.2, later). The depth-spread hypothesis builds on Grossberg (1994, 1997).

**3 Overview of model interpretation of 2D images in 3D (printed 16-17).** Angle cells bias disparity-gradient cells, and grouping among disparity-gradient cells selects the 3D interpretation. Figure 6a shows how angles favour near-to-far, flat or far-to-near. Figure 6b suggests a hypercolumn arrangement of angle cells grouped by depth preference, which the authors say has no direct evidence. The example is a right triangle versus a parallelogram. The parallelogram is read as flat or as a tilted rectangle (Figure 1a). The triangle is read only as flat. V1 angle cells fire at corners and colinear cells along straight edges. Colinear cells drive all three disparity-gradient populations (positive, zero, negative) equally at their own position. V2 angle cells drive them selectively, with the selectivity "assumed to be learned from general image statistics", and at nearby positions. Printed p. 17 ends the segment.

## Architecture and mechanisms

- LGN: on-centre off-surround processing (Figure 2a). Layer 6 to 4 on-centre off-surround divisive normalisation (Figure 3, citing Grossberg 1973, 1980; Heeger 1992).
- V1 layer 4 monocular simple cells feed binocular simple cells in layer 3B. Layer 2/3A complex cells are contrast-insensitive combinations of simple cells (printed p. 8, 7).
- V1 layer 2/3A colinear bipole cells: long-range horizontal excitation with disynaptic inhibitory interneuron pools; bipole property from balanced excitation and normalising inhibition (printed 9-10).
- V1 layer 2/3A non-colinear bipole (angle) cells: angle tuning through long-range connections at different orientations (printed 10).
- V1 to V2 layer 2/3A feedforward; V2 layer 2/3A to V1 layer 2/3A feedback through V2 layer 6 and V1 layers 5 and 6 to 4 (Figure 3 caption, printed 7).
- V2 layer 2/3A: V2 angle cells (bottom-up from V1 angle cells) and disparity-gradient cells (bottom-up from V1 colinear cells). Horizontal connections between them, longer than in V1 (printed 10-11).
- Disparity-gradient cells: three populations per position, orientation and disparity (positive, zero, negative gradient). Positive cells link near to far; negative cells far to near; zero cells link within a depth (Figure 4, printed 13, and text printed 14).
- V4: filling-in between boundaries at corresponding disparities; boundary barrier weak at nearby depths (printed 14-15).
- Habituative transmitters are mentioned in the Abstract and Introduction only; no mechanism is given in these pages.

## Equations

None. These pages contain no numbered or displayed equations. The text refers to Appendix equation (3) (printed 10, PDF 12) and Appendix Section B.4.4 (printed 9, PDF 11) without printing them. Mathematics is in the Appendix, which is outside this segment.

## Parameters

None given a numerical value on these pages. Named constructs with no value: the three disparity-gradient populations (positive, zero, negative) and depth labels D1 to D3 (Figures 2b, 3, 4) and D1 to D5 (Figure 4 caption).

## Figures and tables

- Figure 1 (printed 2, PDF 4): (a) schematic of ambiguous parallelogram and bold 3D boxes read as near-to-far or far-to-near. (b) schematic Necker-type cube with a grey occluding bar; the cube edges are colinear in 2D but not in 3D (Tse 1999). Schematic.
- Figure 2 (printed 6, PDF 8): (a) block diagram of LGN, V1 angle and colinear cells, V2 angle and disparity-gradient cells, V4 surface representation. (b) laminar circuit of V1 layer 2/3A, V2 layer 2/3A, and depths D1 to D3. Schematic.
- Figure 3 (printed 7, PDF 9): full 3D LAMINART laminar scheme. V1 is drawn with layers 2/3A, 3B, 4, 5 and 6; V2 with layers 2/3A, 4 and 6; plus the LGN and D1 to D3. Layer 1 is not drawn. Schematic (after Grossberg and Raizada 2000).
- Figure 4 (printed 13, PDF 15): three panels of disparity-gradient cell connections (positive, zero, negative) across depths D1 to D5. Schematic.
- Figure 5 (printed 15, PDF 17): (a) tilted rectangle; (b) multi-depth boundary representation with gaps; (c) combined barriers at D1 and D2. Schematic; no data.
- Figure 6 (printed 17, PDF 19): (a) activation of disparity-gradient populations by angle (A to D) and colinear inputs on a 2D cell lattice; (b) hypercolumn map of angle preferences around depth labels. Schematic illustrating the model's connectivity, not a simulation output.

Total in segment: 6 figures (Figures 1 to 6). No tables. No simulations with inputs and results on these pages.

## Simulations

None reported on PDF 1 to 19. The text says simulations (Section 4) follow.

## Claims, predictions, limits

- Claim: 3D boundary representations arise from non-classical interactions in V1 and V2 feedback circuits; colinear, angle and disparity-gradient cells are variants of one grouping circuit (printed 1 and 4).
- Claim: boundary grouping and surface filling-in are distinct and complementary processes; filling-in is controlled across depth by a weak-barrier hypothesis (printed 4, 14-15).
- Prediction: the cell types (disparity-gradient cells in V2, depth-selective hypercolumn organisation of angle cells) are testable predictions; the authors state direct evidence is lacking (printed 8, 16-17).
- Limit: the model omits interactions in layers 1, 4 and 6 that its targeted data do not need (printed 8, Figure 3).
- Limit: the article treats straight (slanted) groupings; curved surfaces are said to follow "in much the same way" (printed 9).
- Limit: the selectivity of V2 angle cells for disparity-gradient cells is "assumed to be learned from general image statistics" (printed 17). No learning mechanism is given here.
- Claim: the V2-to-V1 feedback is on-centre off-surround and suppresses the non-dominant eye (printed 9).

## Relations

- Builds on: 2D LAMINART (Grossberg 1999; Grossberg et al. 1997; Grossberg and Raizada 2000; Grossberg and Williamson 2001; Raizada and Grossberg 2001); planar 3D LAMINART and stereo (Grossberg and Howe 2003); FACADE (Grossberg 1994; Grossberg and McLoughlin 1997; McLoughlin and Grossberg 1998).
- Extends: the model adds colinear bipole, angle and disparity-gradient cells to the planar 3D LAMINART, and claims 3D grouping is essential here (printed 5).
- Contrasts with: earlier filling-in models in which a boundary blocks only its own depth (Grossberg 1997; Kelly and Grossberg 2000) (printed 14).
- Contrasts with 2D grouping principles: the cube edges are colinear in 2D and not in 3D (Tse 1999) (printed 3).

## Forward and backward references

- Appendix equation (3): horizontal plus bottom-up input combination (printed 10, PDF 12). Not in these pages; in `full_text` the Appendix is later.
- Appendix Section B.4.4: curved disparity-gradient receptive fields (printed 9, PDF 11). Not in these pages.
- Section 4.1: self-organisation of layer 2/3A horizontal connections into colinear and angle cells (printed 8, 10). Later.
- Section 4.6.2: tilted surface representation from differential filling-in (printed 15). Later.
- Section 4 (simulations): Necker cube interpretation (printed 5). Later.
- Section 5: 3D grouping data, slant aftereffects, alternative models (printed 5). Later.
- I did not search `full_text` for these targets; the locations above are as printed.
- Later parts depend on: the disparity-gradient and angle cell definitions (sections 2.3 and 2.4), the three-population design (printed 17), and the differential-barrier filling-in rule (printed 15).

## Page log

- page_view: p. 1 — title page: Grossberg and Swaminathan, CAS/CNS TR-2003-002, January 2003 revised October 2003; funding footnotes.
- page_view: p. 2 — Abstract and keywords (printed unnumbered).
- page_view: p. 3 — printed 1: Introduction, cues to slant and tilt, Figure 1a text.
- page_view: p. 4 — printed 2: Figure 1 (a) and (b) with caption; text not on page.
- page_view: p. 5 — printed 3: neurophysiology and psychophysics review; cube colinearity.
- page_view: p. 6 — printed 4: filling-in and grouping distinct; statement of 3D LAMINART and habituation.
- page_view: p. 7 — printed 5: Section 2 introduction; three added cell types; section roadmap.
- page_view: p. 8 — printed 6: Figure 2 (a) block diagram and (b) laminar circuit, with caption.
- page_view: p. 9 — printed 7: Figure 3 full 3D LAMINART laminar scheme, with caption.
- page_view: p. 10 — printed 8: Section 2.1 Laminar Architecture (begins).
- page_view: p. 11 — printed 9: Section 2.1 continued; 2.2 heading (colinear bipole cells) begins.
- page_view: p. 12 — printed 10: Section 2.2 continued; 2.3 V1 and V2 angle cells begins.
- page_view: p. 13 — printed 11: Section 2.3 continued; 2.4 V2 disparity-gradient cells begins.
- page_view: p. 14 — printed 12: Section 2.4 continued; no figure.
- page_view: p. 15 — printed 13: Figure 4 disparity-gradient cell connections, with caption.
- page_view: p. 16 — printed 14: Figure 4 text; Section 2.5 V4 surface representation, lightness dissipation problem.
- page_view: p. 17 — printed 15: Figure 5 (a) to (c) with caption; text on depth-barrier solution.
- page_view: p. 18 — printed 16: Section 2.5 continued; Section 3 begins.
- page_view: p. 19 — printed 17: Section 3 continued; Figure 6 (a) and (b) with caption.

Bibliography pages: none. All 19 pages of the segment were viewed as images.

## Segment check

Counted. Numbered or displayed equations on PDF 1 to 19: none. The text layer has only the references to Appendix equation (3) and Section B.4.4, and the page images of PDF 4, 17 and 19 show no equations. Parameter tables: none. Tables: none. Figures: six (Figures 1 to 6), all present with their printed and PDF pages. Printed headings: Abstract, 1, 2, 2.1 to 2.5 and 3, all present with the page ranges given in Scope.

Added: nothing. The Page log has one line for each of PDF pages 1 to 19.

Checked against the page images (PDF 4, 17, 19, existing renders in the segment's pageimg folder): Figure 1 (both panels, caption, and the printed-2 page), Figure 5 (panels a to c, D1 and D2 labels, caption), Figure 6 (panels a and b, caption). The descriptions match.

Checked against the text layer: 2.1 feedback layers (printed 9); 2.2 one-against-one and two-against-one (printed 10); 2.3 two or three sides for angle cells (printed 11); 2.4 Figure 4 connection directions (printed 13 to 14); 2.5 depth-barrier rule and the direction of filled-in activity (printed 15); section 3 triangle read only as flat (printed 17); PDF page of Figures 2 to 6 (8, 9, 15, 17, 19). Equation rows: none exist, so none were checked. Parameter values: none exist. Total items checked: fifteen.

Corrected in the second check: the Section 2 layer list, the Section 2.3 activation wording, the Figure 3 layer description, and the layer 1 paragraph below.

Layer 1 is named only in the Figure 2 caption, which says the full model routes feedback "via layer 1 (Figure 3)". Figure 3 draws no layer 1 (checked on PDF 9), so the Section 2 and Figure 3 lines now list it as named in the caption, not as drawn.
