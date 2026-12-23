# 1.12.397 segment 2 of 5: PDF pages 20-38 (printed pp. 18-36)

## Scope

PDF pages 20 to 38, printed pages 18 to 36. Printed headings on these pages, with PDF page:

- Section 3 continued (printed 18-20, PDF 20-22): Fig. 6a text, Fig. 7 (PDF 21), summary paragraph (PDF 22).
- 4 Model simulations (printed 20, PDF 22)
- 4.1 Development of colinear and non-colinear bipole cells (printed 21, PDF 23)
- 4.1.1 Simulation set-up (printed 22, PDF 24)
- 4.1.2 Input presentation (printed 24, PDF 26)
- 4.1.3 Activity-dependent habituative transmitter gates (printed 24, PDF 26)
- 4.1.4 Simulation results (printed 25, PDF 27)
- 4.2 Necker cube simulation (printed 25, PDF 27)
- 4.2.1 Input generation (printed 27, PDF 29)
- 4.2.2 Activation of layer 2/3 cells in V1 (printed 27, PDF 29)
- 4.2.3 Activation of layer 2/3A cells in V2 (printed 28, PDF 30)
- 4.2.4 Grouping and attentional propagation by disparity-gradient cells (printed 30, PDF 32)
- 4.2.5 Breaking of T-junctions (printed 31, PDF 33)
- 4.2.6 Filling-in and near-to-far inhibition (printed 33, PDF 35)
- 4.2.7 Disambiguation by grouping (printed 36, PDF 38; the text refers to Fig. 16a, which is in the next segment)

No bibliography pages in this segment. The references start at PDF page 83 (per the existing note).

This part does two things. Section 3 finishes the argument that angle cells bias which disparity-gradient cells fire, and that grouping among disparity-gradient cells then picks a globally consistent depth reading of a 2D image (triangle versus parallelogram). Section 4 gives the simulations: a developmental run in which V1 layer 2/3A horizontal connections self-organize into angle and colinear bipole cells (Sec. 4.1), and a Necker cube run through the simplified circuit of Fig. 2b in which attention, T-junction breaking, near-to-far pruning and disambiguation produce one 3D percept of the cube (Sec. 4.2).

## Content by section

**Section 3, printed 18-20.** Fig. 6a is cited (on the previous segment's page) for the V2 angle cells A-D activating disparity-gradient cells: angle B mostly zero, C zero vertical and positive oblique, D zero vertical and negative oblique. Fig. 6b is a hypercolumn arrangement in which angles at the top favour positive disparity-gradient cells (near-to-far surfaces) and angles at the bottom favour negative ones (far-to-near), a selectivity the authors say is learned from image statistics. Fig. 7 (printed 19) shows the triangle (a) and parallelogram (b) cases. For the triangle, the three corners share the vertical and horizontal edges, so all of them sit at one depth and the oblique edge is represented within depth. For the parallelogram, the vertical edges share no corner, so they can take different depths, and the balance of positive and negative cross-depth grouping sets whether the parallelogram reads near-to-far, far-to-near, or flat. Summary (printed 20): 3D interpretation starts with angle-cell biasing of disparity-gradient cells and is completed by grouping among them.

**4 Model simulations, printed 20-21.** The developmental equations are in Appendix A and the Necker equations in Appendix B. The simulations use the laminar circuit of Fig. 2b, because horizontal connections in V1 and V2 are said to be rate-limiting for the targeted properties. Inputs to V1 layer 2/3A are hand-generated, "consistent with" earlier simulations (Grossberg and Howe 2002; Grossberg and Raizada 2000; Grossberg and Williamson 2001).

**4.1, printed 21-25.** Sixteen excitatory cells per position in layer 2/3A code the angle and colinear cells. Each excitatory cell has four inhibitory interneurons (left, right, top, bottom), and their learned interactions with the cell give the bipole property (Fig. 8b). Excitatory weights are learned by the instar law and the interneuron weights by the outstar law, both starting at zero (citing Grossberg 1968, 1976a, 1980; Kohonen 1989; Grossberg and Williamson 2001). Habituative transmitter gates (Grossberg 1969, 1976b, 1980; Abbott et al. 1997; Markram and Tsodyks 1996; Tsodyks et al. 1998) stop one winning cell from taking every similar angle. The authors cite cortical map and development results that depend on such gates (Grossberg and Seitz 2003; Grunewald and Grossberg 1998; Olson and Grossberg 1998) and say the same gates later drive bistable Necker percepts. Result (printed 25): after about 6000 presentations some cells tune to angles and others to colinear lines.

**4.2, printed 25-36.** The Necker cube is simulated on a simplified circuit (Fig. 2b) with four cell types: V1 angle and colinear bipole cells, and V2 angle and disparity-gradient cells. The authors say the simplification should not change the result, because the rate-limiting interactions are kept. Attention is modelled by a larger input to the features near the attended vertex (vertex B, Fig. 9a), following Kawabata (1986). Depth parameters are D1 (fixation depth), D2 and D3 (further depths). The sub-sections run as follows. V1 corners give angle activity and straight edges give colinear activity (4.2.2, Fig. 10). V2 disparity-gradient cells receive equal colinear input and selective angle input (4.2.3, Figs. 11, 12). Attention spreads along the highlighted square's arms (4.2.4, Fig. 13a, which the authors say is consistent with Roelfsema et al. 1998 and with Grossberg and Raizada 2000). T-junctions break so that only the first square has a closed boundary (4.2.5, Fig. 13b; Kelly and Grossberg 1999; FACADE, Grossberg 1994). Filling-in is confined to depth-selective domains, and near-to-far inhibition prunes redundant boundaries (4.2.6, Figs. 14, 15). The first square ends at D1 and the second at all depths (4.2.7). Angle cells at the first square's corners at D1 are then strongest, and the cross disparity-gradient cells near those corners are most active at D1 (Fig. 16a, next segment).

## Architecture and mechanisms

- V1 layer 2/3A colinear bipole cells: long-range horizontal excitation with inhibition from four interneurons per cell (printed 22). Printed 22 (PDF 24) and 25 (PDF 27) describe the mechanism; printed 21 (PDF 23) gives the layer 2/3A cell pool.
- V1 layer 2/3A non-colinear bipole (angle) cells: same circuit, tuned to angles. A cell fires with direct bottom-up input, or with sufficient input from both sides (printed 22, PDF 24).
- V2 layer 2/3A angle cells: fed by V1 angle cells, with horizontal input from disparity-gradient cells (printed 36, PDF 38; Fig. 11 on printed 28, PDF 30).
- V2 layer 2/3A disparity-gradient cells: three populations (positive, zero, negative) at each position, orientation, disparity (printed 25-26, PDF 27-28). Positive cells link near to far, negative far to near, zero within depth (carried from printed 13, PDF 15 by Fig. 4).
- Habituative transmitter gates: multiply the combined bottom-up and horizontal input; they habituate after a win (printed 24, PDF 26).
- Near-to-far inhibition (boundary pruning): a closed-boundary surface at a near depth inhibits boundaries at further depths at the same positions (printed 33-35, PDF 35-37).
- Competition across depth within a position: angle cells and disparity-gradient cells at different depths and disparities compete (printed 30 and 36).

## Equations

No numbered or displayed equation appears on PDF pages 20 to 38. The equation table has zero rows. The text cites equations only by reference: "equation (3)" in the Appendix (full_text, Appendix A.2, "In equation (3), the total input"), and the Appendix sections A (developmental) and B (Necker; B.4.4 on disparity-gradient kernels). Those are outside this segment.

## Parameters

| Symbol or item | Value | Units | Page (printed/PDF) | Used for |
|---|---|---|---|---|
| excitatory cells per position | 16 | count | printed 22 / PDF 24 | developmental model, layer 2/3A |
| cells receiving vertical-oriented 3B input | half of 16 (8) | count | printed 22 / PDF 24 | derived from "half" |
| inhibitory interneurons per excitatory cell | 4 | count | printed 22 / PDF 24 | left, right, top, bottom pools |
| input presentations to convergence | approximately 6000 | presentations | printed 25 / PDF 27 | developmental run |
| distinct inputs in developmental run | 6 (four right angles, vertical and horizontal segments) | count | printed 23 caption / PDF 25 | Fig. 8c |
| cells per input (minimum) | at least 2 | count | printed 25 / PDF 27 | competition after habituation |
| orientations | 4 (horizontal, vertical, two obliques) | count | printed 26 / PDF 28 | Necker simulation |
| disparities | 3 (D1, D2, D3) | count | printed 26 / PDF 28 | Necker simulation |
| angles | 8 (corners of the Necker cube) | count | printed 26 / PDF 28 | Necker simulation |
| disparity-gradients | 3 (zero, positive, negative) | count | printed 26 / PDF 28 | Necker simulation |
| colinear and angle cells per edge | 11 | count | printed 28 caption / PDF 30 | Fig. 10 output |

The Necker highlight, the attention gain and the time step are not given values on these pages (the text says only "a larger input").

## Figures and tables

- Fig. 7 (printed 19, PDF 21): schematic of V2 angle, disparity-gradient and colinear activation for the triangle (a) and the parallelogram (b). Schematic.
- Fig. 8 (printed 23, PDF 25): (a) setup with five positions; (b) four interneurons per cell; (c) six inputs; (d) developmental result, weights of 16 cells at one position. (a)-(c) schematic, (d) simulation.
- Fig. 9 (printed 26, PDF 28): (a) Necker input schematic; the caption names highlights at vertices A, B and H, but only B is drawn; (b) input to layer 2/3A at D1, D2, D3 for vertex B, hand-generated. Schematic and input.
- Fig. 10 (printed 28, PDF 30): simulated V1 colinear bipole (a) and angle (b) output for the Necker input at D1-D3. Simulation.
- Fig. 11 (printed 28, PDF 30): schematic of disparity-gradient activation by one colinear bipole cell and three V2 angle cell types (three rows), at three disparity-gradient types. Schematic.
- Fig. 12 (printed 29, PDF 31): (a) schematic of activation by angle and colinear cells for the Necker cube; (b) combined activation by disparity-gradient cell type. Schematic; the caption does not say whether it is simulated output.
- Fig. 13 (printed 32, PDF 34): (a) T-junction gap schematic; (b) simulated boundaries at D1-D3 for rows -, 0, +. Simulation for (b).
- Fig. 14 (printed 34, PDF 36): boundary pruning, panels a-e. Schematic.
- Fig. 15 (printed 35, PDF 37): (a) near-to-far pruning schematic; (b) simulated boundaries at D1-D3 for rows -, 0, +. Simulation for (b).

Fig. 6 and Fig. 16 are cited on these pages but are on other segments' pages.

## Simulations

1. Developmental (Sec. 4.1, printed 21-25). Protocol: 16 cells per position, 4 interneurons per cell, 6 inputs picked at random each iteration, all centred on one position, weights from zero, instar and outstar learning, habituative gates. Reported: weights converge after about 6000 presentations; some cells tune to angles and others to colinear lines (Fig. 8d). The paper gives no quantitative measure.
2. Necker cube (Sec. 4.2, printed 25-36). Protocol: simplified circuit (Fig. 2b), four orientations, three disparities, eight angles, three disparity-gradients, hand-generated input with a larger input to the attended vertex B. Reported: V1 angle cells at corners and colinear cells along edges (Fig. 10); V2 disparity-gradient activation (Figs. 11, 12); T-junction break leaving a closed boundary only for the first square (Fig. 13b); pruning that leaves the first square at D1 and the second at D1-D3 (Fig. 15b); larger activation of the first square's corner angle cells at D1 (Sec. 4.2.7). The paper gives no quantitative measure of any of these.

## Claims, predictions, limits

- Authors' claim: angle cells bias disparity-gradient cells, and grouping among them disambiguates 2D images in 3D (printed 20).
- Authors' claim: the selectivity of angle cells for near-to-far or far-to-near is learned from 3D image statistics (printed 18, 29); Appendix B.4.4 is cited for the mathematics.
- Authors' claim: habituative gates are the mechanism that makes the developmental run diverse, and the same gates drive bistability (printed 24-25).
- Limits stated on these pages: the simplified circuit (Fig. 2b) is a reduction of the full 3D LAMINART model of Fig. 3 made to ease computation (printed 25). The printed page does not say which layers the reduction omits. Authors also state that "definitive" anatomical and neurophysiological tests of the 3D cell types have not been done (printed 8, outside this segment).
- Stated without a simulation on these pages: angle cells in the top and bottom halves of the hypercolumn bias near-to-far and far-to-near (printed 18).

## Relations

Builds on: Grossberg and Williamson (2001) for the developmental model of colinear bipole cells; Grossberg and Raizada (2000) and Raizada and Grossberg (2001) for the 2D LAMINART attention and binocular rivalry; Grossberg and Howe (2002, 2003) for the stereo and 3D planar extension; Grossberg (1994) for FACADE, T-junctions and boundary pruning; Kelly and Grossberg (1999, 2000) for figure-ground and Necker-type simulation; Grossberg and Mingolla (1985a, b) for boundary grouping; Grossberg and Mcloughlin (1997) for 3D surfaces.
Consistent with: Kawabata (1986), whose finding that the Necker interpretation depends on which angle is attended the authors say attention can reproduce with similar results (printed 27), and Roelfsema et al. (1998), whose attention-spreading data the model follows (printed 30).
Cited for data on these pages: Callaway (1998); Callaway and Wiser (1996); Abbott et al. (1997); Markram and Tsodyks (1996); Tsodyks et al. (1998); Roelfsema et al. (1998); Kawabata (1986); von der Heydt et al. (2000); Zhou et al. (2000); Albert (1999).

## Forward and backward references

- Backward: Appendix A (developmental equations; A.2 defines "equation (3)") and Appendix B (Necker equations; B.4.4 disparity-gradient kernels), both in full_text after the references-free body near line 640 ("## APPENDIX"). Section 2.2 (V1 colinear bipole cells, equation (3) in the Appendix) is in an earlier segment. Section 3 is cited for the selectivity of angle cells (printed 29).
- Forward: Fig. 16a and the cross disparity-gradient activation are in the next segment (printed 36 onwards). Section 5 (aftereffects, binocular and monocular cue interaction) is cited in the paper's road map (printed 5) and is in a later segment.
- Symbols used here and defined elsewhere: disparity-gradient populations (zero, positive, negative) and depth labels D1-D3 are introduced in Sec. 2.4 (earlier segment).

## Page log

- page_view: p. 20 (PDF) / 18 (printed): Fig. 6a and b text, hypercolumn description.
- page_view: p. 21 / 19: Fig. 7 (triangle and parallelogram), grouping text, start of Sec. 4 at the foot.
- page_view: p. 22 / 20: end of Sec. 3 summary; Sec. 4 heading and intro.
- page_view: p. 23 / 21: Sec. 4 intro; 4.1 heading and intro on the competition problem.
- page_view: p. 24 / 22: 4.1.1 set-up, interneurons, instar and outstar learning.
- page_view: p. 25 / 23: Fig. 8 (a)-(d), developmental setup and result.
- page_view: p. 26 / 24: 4.1.2 input presentation; 4.1.3 habituative transmitter gates.
- page_view: p. 27 / 25: 4.1.3 end; 4.1.4 results (about 6000 presentations); 4.2 heading.
- page_view: p. 28 / 26: Fig. 9 (a) input schematic and (b) model input at D1-D3.
- page_view: p. 29 / 27: 4.2.1 input generation; 4.2.2 V1 angle and colinear segregation.
- page_view: p. 30 / 28: Fig. 10 (V1 colinear and angle output); 4.2.3 heading; Fig. 11 (V2 activation).
- page_view: p. 31 / 29: Fig. 12 (a) and (b), V2 activation for the Necker input.
- page_view: p. 32 / 30: 4.2.4 grouping and attentional propagation.
- page_view: p. 33 / 31: 4.2.4 end; 4.2.5 T-junction breaking.
- page_view: p. 34 / 32: Fig. 13 (a) schematic and (b) simulated boundaries at D1-D3.
- page_view: p. 35 / 33: 4.2.6 heading and filling-in text.
- page_view: p. 36 / 34: Fig. 14 boundary pruning panels a-e.
- page_view: p. 37 / 35: 4.2.6 end; Fig. 15 (a) and (b) near-to-far pruning.
- page_view: p. 38 / 36: 4.2.7 disambiguation text; refers to Fig. 16a (next segment).

## Segment check

Counted: no numbered or displayed equations on PDF pages 20 to 38. The text layer has none, and the rendered figure pages checked (PDF 25, 28, 30, 31, 34, 37) show none. Parameter tables: none on these pages. Figures: 7 to 15 (Figs. 7 to 15 are on these pages; Figs. 6 and 16 are not). Printed headings: 4, 4.1, 4.1.1 to 4.1.4, 4.2, 4.2.1 to 4.2.7 are all present. Page log: PDF 20 to 38 each have a line; none added.

Added: nothing. Every heading, figure and parameter on these pages already had a row.

Checked against the page images (9 figure items, plus the equation-free sweep): Fig. 7 (triangle and parallelogram panels, schematic); Fig. 8 (five positions, four interneurons and two cell types per position, six inputs in panel c, result in panel d); Fig. 9 (highlight at vertex B and input at D1 to D3; the A and H highlights are in the caption only, not checked); Fig. 10 (D1 to D3 panels for both colinear and angle output; cell count not counted); Fig. 11 (three angle rows, three disparity-gradient columns); Fig. 12 (schematic, caption silent on simulation); Fig. 13 (rows -, 0, +, simulation in panel b); Fig. 14 (panels a to e, schematic); Fig. 15 (first square inhibited at D2 and D3, second square at D1 to D3). Parameters checked against the text layer: 16 cells, 4 interneurons, about 6000 presentations, 6 inputs, 11 cells per edge (caption). Parameter rows were checked against the text layer, not the images. The equation table has zero rows, so no equation rows were checked.

Corrected:
1. Figures, Fig. 11: "at four corners" to one colinear cell and three V2 angle cell types (three rows), three disparity-gradient types. The image shows three angle rows.
2. Architecture, colinear bipole cells: "disynaptic inhibition via interneuron pools" to "inhibition from four interneurons per cell". "Disynaptic" is not on these pages.
3. Claims and limits: "omits layers 1, 4 and 6 and the full 3D LAMINART feedback" to "a reduction of the full 3D LAMINART model of Fig. 3 made to ease computation; the printed page does not say which layers the reduction omits." Layers 1, 4 and 6 are not named on these pages.

Not checked here: the note's statement that positive cells link near to far and negative far to near "carried from printed 13, PDF 15 by Fig. 4" rests on an earlier segment, so this check does not confirm it. The near-to-far and far-to-near reading is stated on printed 19 for the parallelogram.
