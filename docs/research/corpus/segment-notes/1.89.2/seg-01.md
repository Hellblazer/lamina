## Scope

Segment 1 of 4, PDF pages 1 to 21 (printed pp. 1 to 16). Covers the front matter (PDF pp. 1 to 5: OpenBU cover, title page, copyright page, author page, abstract, table of contents) and the body up to the start of section 2.2 (printed p. 16). Section 2.2 is continued in segment 2, and section 2.3 begins on PDF p. 22.

Printed section headings on these pages:
- 1. The Problem of Motor Equivalence (printed p. 1; PDF p. 6)
- 1.1. The Need for Internal Spatial Representations (p. 1; PDF p. 6)
- 1.2. Strategies for Achieving Motor Equivalence (p. 3; PDF p. 8)
- 1.3. Tool Use (p. 7; PDF p. 12)
- 1.4. Unexpected Perturbations (p. 8; PDF p. 13)
- 2. Overview of the DIRECT Model (p. 10; PDF p. 15)
- 2.1. Relationship to the VITE Model of Trajectory Formation (p. 12; PDF p. 17)
- 2.2. Classifying Processing Stages into Maps and Vectors (p. 14; PDF p. 19)

Figure 1 (p. 11), Figure 2 (p. 13) and Figure 3 (p. 15) are introduced in the text on these pages, but their drawings are not on these pages. The text says Figure 1 is the functional component diagram, Figure 2 the VITE and DIRECT schemata (2a, 2b), and Figure 3 the map and vector examples (3a to 3c).

Those are the section headings. The contents page also lists the bibliography (p. 50) and figure captions (p. 59), which are outside this segment.

This part of the paper sets up the problem and the model. It argues that motor equivalence (many joint configurations for one spatial goal) needs an internal body-centred spatial representation. It contrasts three control strategies: motor trajectory formation (MTF), spatial trajectory formation with target position mapping (STP) and spatial trajectory formation with direction mapping (STD). The authors argue for STD, in which a spatial direction is mapped to joint rotations, and they name the resulting model DIRECT. The section then gives the DIRECT stages in outline, relates them to the VITE model, and introduces the map and vector notation used later.

## Content by section

Front matter (PDF pp. 1 to 5). Title, authors (Daniel Bullock, Stephen Grossberg, Frank H. Guenther), Boston University CAS/CNS-92-025, June 1992, revised December 1992, "Journal of Cognitive Neuroscience, in press". The abstract (PDF p. 4) states the claim: the DIRECT model learns a direction-to-rotation transform during motor babbling and then controls reaches to prescribed targets with many joint combinations. It also states that the model handles tools of variable length, clamped joints, prism distortion and unexpected perturbations within a single movement, and that blind reaches are simulated. It names comparisons with human psychophysics, monkey motor cortex tuning curves, and alternative models.

1 and 1.1 (PDF pp. 6 to 7). Motor equivalence is defined as the use of several motor means for one spatially defined goal, when the effector has more degrees of freedom than the goal needs. The example is a seven-DOF arm moving a finger along a path in 3-D space. The section gives the finger-touch thought experiment (moving the right hand by an external force in the dark, then touching it with the left) to argue that an internal spatial representation mediates between the motor coordinates of the two arms. It cites Morasso (1981, 1986), Teulings, Thomassen and van Galen (1986), Abbs and Gracco (1984), and Kelso, Tuller, Vatikiotis-Bateson and Fowler (1984). It proposes a control cycle space_ext to vision to space_int to motor to space_ext.

1.2 (PDF pp. 8 to 11). Three strategies are compared: motor trajectory formation (MTF), spatial trajectory formation with target position mapping (STP) and spatial trajectory formation with direction mapping (STD). Morasso (1981) is cited for spatial invariance of hand paths with variable joint angles. The text argues that STD gives a one-to-many map that is linear in the superposition sense, so that combinations of joint increments remain correctly directed for small movements (eq. 1). STP is nonlinear (eq. 2), so combinations do not stay on-target. The synergy idea is introduced: a finite set of synergies, each tied to a movement direction at a joint configuration, combined in parallel. Lacquaniti et al. (1987) on handwriting scale is cited (PDF p. 12). Section 1.2 ends with the claim that motor equivalence is consistent with joint-angle contributions scaling with movement size.

1.3 Tool use (PDF pp. 12 to 13). Lacquaniti, Soechting and Terzuolo (1982) are cited for reaches with light rods strapped to the forearm. The text says STP systems would need a virtual-target offset that depends on the tool tip relative to the hand, which is not available in advance, so STP can give at best a two-step movement. In STD the same joint increments that move the fingertip move a held pointer, so the difference vector between pointer and target gives correct increments. Simulation II (section 3.4) is the forward reference.

1.4 Unexpected perturbations (PDF pp. 13 to 14). A clamped joint is handled by STD as long as the actual direction differs from the desired one by less than 90 degrees and the geometry allows a configuration that reaches the target. Simulation III (3.5) is the forward reference. Prism distortions are handled under continuous visual guidance as long as the perceived direction differs by less than 90 degrees; simulation V (3.7). The text cites Bock and Eckmiller (1986) for error accumulation in open-loop serial pointing, which the authors say STD predicts and STP does not. The quotation from Bock and Eckmiller is at p. 457 as printed.

2 Overview (PDF pp. 15 to 17). Figure 1 is described as four feedforward stages (target position in body-centred space, spatial difference vector DV, spatial-to-motor (direction-to-rotation) transform, and integration of joint increments) with three feedback loops: joint angle integrator to the direction-to-rotation transform; joint integrator to a multimodal stage and back through DV; and an external visual loop. Neural networks for the body-centred target representation are cited as Greve, Grossberg, Guenther and Bullock (1992), Grossberg, Guenther, Bullock and Greve (1992), and Guenther, Bullock, Greve and Grossberg (1992). Inverse dynamics is assumed to be handled by spinal and cerebellar circuits of the FLETE model (Bullock and Grossberg 1989, 1991; Bullock and Contreras-Vidal 1992; Bullock, Contreras-Vidal and Grossberg 1992). The section says movement self-terminates when the spatial DV reaches zero. Internal feedback is faster but lag-prone, visual feedback is slower but accurate. Two devices are proposed: visual dominance at low speed, internal dominance at high speed, and a low-speed terminal homing phase.

2.1 VITE (PDF pp. 17 to 18). Point-to-point kinematics (Woodworth 1899; Howarth and Beggs 1972; Nagasaki 1989) are explained by the VITE model of Bullock and Grossberg (1988a, 1988b), shown in Figure 2a. VITE computes a DV between a target position vector and a present position vector, multiplies it by a GO signal, and integrates it into the outflow command. AVITE (Gaudiano and Grossberg 1991) learns coordinate transforms within the motor generator; VAM (Gaudiano and Grossberg 1991, a second paper with the same year as printed) extends this to a hierarchy of DV stages. The text says the DIRECT model keeps the GO-gating of VITE (Figure 2b) so that duration control and realistic velocity profiles are preserved.

2.2 Maps and vectors (PDF pp. 19 to 21). Map codes are position codes; vector codes are feature codes. Grossberg (1989) is cited for difference map use in superior colliculus (Mays and Sparks 1980, 1981; Sparks 1978, 1991; Sparks and Jay 1987; Sparks and Mays 1981) and difference vector use in motor cortex (Evarts and Tanji 1974; Georgopoulos 1986, 1989; Georgopoulos, Kalaska, Caminiti and Massey 1982; Georgopoulos, Kalaska, Crutcher, Caminiti and Massey 1984; Georgopoulos, Schwartz and Kettner 1986; Tanji and Evarts 1976). Motor cortex DV cells are described as having broad unimodal direction tuning that may span 180 degrees. Figure 3 gives a point p in a 2-D space as a position map (3b) and as a two-neuron position vector (3c). The notation is then defined: subscript s for external spatial coordinates, m for joint coordinates; PPM_m (present joint position on a map), DV_s, PDM_ms (direction map combining present joint position and desired spatial direction). The displayed transform PDM_ms to DV_m is named the direction-to-rotation transform.

## Architecture and mechanisms

- Direction-to-rotation transform, PDM_ms to DV_m (p. 16, PDF p. 21): the learned map from present joint configuration plus desired spatial direction to joint rotation increments. Introduced here, used throughout.
- Target position representation (p. 10, PDF p. 15): a 3-D body-centred representation computed from visual, eye-position and head-position signals by a neural network, cited to the Greve et al. and Guenther et al. papers.
- Spatial difference vector DV (p. 10, PDF p. 15): compares the target representation with the end-effector representation in the same body-centred frame. Its magnitude and direction drive the rotations and it is driven to zero by the movement.
- Multimodal end-effector stage (p. 11, PDF p. 16): combines joint-configuration input or visual input to estimate end-effector position. Fed by a motor-to-spatial transform and by the external visual loop.
- Joint angle integrator (p. 11, PDF p. 16): integrates angle increments; feeds the direction-to-rotation transform and the multimodal stage.
- Three feedback loops (p. 11, PDF pp. 16 to 17): internal loop to the transform, internal loop to the multimodal stage, and external visual loop.
- GO signal (p. 13, PDF p. 18): multiplies joint rotation commands before integration; zero means desired rotations are computed without movement.
- Map and vector codes (pp. 14 to 16, PDF pp. 19 to 21): position maps (PM) and position vectors (PV); difference maps (DM) and difference vectors (DV); cell types in superior colliculus and motor cortex.
- Synergies (p. 6, PDF p. 11): finite set of joint-increment combinations tied to a direction at a configuration; combined linearly.
- Inverse dynamics (p. 11, PDF p. 16): assumed solved by spinal and cerebellar circuits (FLETE), not modelled here.

## Equations

Four rows, the two numbered equations and the two displayed unnumbered expressions on these pages.

| Label as printed | What it defines | Equation from image | Variables | PDF page |
|---|---|---|---|---|
| (1) | Joint-space to spatial velocity relation, near a fixed configuration | x-dot = J(theta) theta-dot | x: 3-D spatial position; theta: joint configuration; J: Jacobian of the manipulator; theta*: fixed configuration | 11 |
| (2) | Spatial position as a function of joint configuration (STP map) | x = f(theta), f nonlinear | x: 3-D position; theta: joint angles | 11 |
| (unnumbered, displayed p. 2) | Control cycle of mappings | space_ext -> vision -> space_int -> motor -> space_ext | external and internal 3-D space | 7 |
| (unnumbered, displayed p. 16) | Notation for the direction-to-rotation transform | PDM_ms -> DV_m | P: present position; D: direction; M: map; s: spatial; m: motor | 21 |

## Parameters

Constants and values on these pages:

- Clamped-joint and visual-perturbation tolerance: 90 degrees (the direction error below which STD still reaches the target). Printed pp. 8 and 9, PDF pp. 13 and 14. Used as a qualitative bound in the argument, not a simulation setting.
- Tool length in the Lacquaniti et al. (1982) experiment: 40 cm beyond the wrist. Printed p. 7, PDF p. 12. The text layer of this page reads "10 em". The page image at 200 dpi reads "40 cm", and the image was taken as the source.
- Direction preference tuning span of motor cortex DV cells: 180 degrees (broad unimodal tuning). Printed p. 16, PDF p. 21. Cited from the literature, not a model constant.
- Arm degrees of freedom in the motor equivalence example: seven DOF. Printed p. 1, PDF p. 6. Example, not a model value.

No simulation parameters appear on these pages; the simulation constants are in sections 3 and 4, outside this segment.

## Figures and tables

- Figure 1 (introduced p. 11, PDF p. 16; drawing not on these pages): schematic of the DIRECT feedforward stages and feedback loops. Schematic.
- Figure 2 (introduced p. 13, PDF p. 18; drawing not on these pages): VITE model (2a) and DIRECT with GO gating (2b). Schematic.
- Figure 3 (introduced p. 15, PDF p. 20; drawing not on these pages): map and vector representations of a point in 2-D space (3a to 3c). Schematic.

No data tables and no simulation figures on these pages.

## Simulations

None are reported on these pages. Forward references: simulation I, normal reaching (3.3); II, reaching with a tool (3.4); III, clamped joint (3.5); IV, blind reaching (3.6); V, visual shift (3.7); VI, nonlinear rotation commands (3.8). Only the reasons for these simulations are stated in this segment.

## Claims, predictions, limits

Stated by the authors in these pages:

- STD gives a linear superposition property that STP lacks, so combinations of synergies stay correctly directed for small movements (p. 6).
- Motor equivalence and tool use follow from STD without learning new mappings for each tool (pp. 7 to 8). The STP strategy would need a two-step correction.
- The model predicts error accumulation over open-loop serial pointing, which the authors say is observed in humans (Bock and Eckmiller 1986) (p. 9).
- A clamped joint or a visual shift under 90 degrees is compensated within one movement (pp. 8 to 9).
- Limit: STD produces error accumulation in open-loop series; the authors call this a disadvantage shared with human performance (p. 9).
- Limit: the one-to-many map must be controlled in both STP and STD (p. 5). For STP, a process must suppress every joint solution except the one continuous with the current configuration (p. 6). STD's superposition property keeps combined solutions correctly directed without that suppression step (p. 6).
- Limit: the STD and VITE correspondence is stated as broadly consistent, not derived (p. 13).

## Relations

- Builds on: VITE (Bullock and Grossberg 1988a, 1988b) for trajectory formation with a DV and GO signal (p. 12, PDF p. 17). AVITE (Gaudiano and Grossberg 1991) and VAM (Gaudiano and Grossberg 1991) for learned coordinate transforms (p. 13, PDF p. 18).
- Extends: the spinal and cerebellar FLETE model (Bullock and Grossberg 1989, 1991) is used for inverse dynamics but not modelled (p. 11, PDF p. 16).
- Contrasts with: STP models (position mapping), and motor trajectory formation, which the authors call unable to control spatial trajectory directly (pp. 4 to 5, PDF pp. 9 to 10).
- Empirical sources: Morasso (1981, 1986); Lacquaniti et al. (1982, 1987); Bock and Eckmiller (1986); Georgopoulos et al. (1982, 1984, 1986); Sparks and Mays (1981); Mays and Sparks (1980, 1981); Evarts and Tanji (1974); Tanji and Evarts (1976); Fu, Suarez and Ebner (1992).

## Forward and backward references

Symbols defined outside these pages:

- theta, theta-dot, J(theta), f(theta): used here with no further definition. The Jacobian and joint-space terms are formalised in section 4 (4.1 to 4.2 per the printed table of contents); the page numbers of those sections were not checked in full_text.
- DV, TPV, PPV, GO: defined here in outline (pp. 13 to 14), formally in sections 2.3 and 4.
- Body-centred target representation: section 4.1 (p. 26) per the printed table of contents. The text on p. 10 cites only Greve et al., Grossberg et al. and Guenther et al. and does not name section 4.1.
- Later parts depend on this segment for the direction-to-rotation transform (PDM_ms to DV_m), the spatial DV, the GO gating, and the map/vector notation used in sections 2.3, 3 and 4.
- Full_text lookup for Figure 1 and Figure 2 captions: the full_text file contains them as "## Figure 1" and "## Figure 2" headings with body text; captions were not compared line by line.

## Page log

page_view: PDF p. 1 — DEVONthink/OpenBU cover page with title and repository notice
page_view: PDF p. 2 — Title page with CAS/CNS-92-025 and copyright notice
page_view: PDF p. 3 — Author page with affiliations, date and reprint address
page_view: PDF p. 4 — Abstract and key words
page_view: PDF p. 5 — Table of contents
page_view: PDF p. 6 — Section 1 opening and 1.1 start (printed p. 1)
page_view: PDF p. 7 — 1.1 continued, control cycle display (printed p. 2)
page_view: PDF p. 8 — 1.1 end and 1.2 start (printed p. 3)
page_view: PDF p. 9 — 1.2 STP/STD definitions (printed p. 4)
page_view: PDF p. 10 — 1.2 STD and STP strategies, one-to-many map argument (printed p. 5)
page_view: PDF p. 11 — Equations (1) and (2), synergy summary (printed p. 6)
page_view: PDF p. 12 — Handwriting scaling, 1.3 start, 40 cm rods (printed p. 7)
page_view: PDF p. 13 — 1.3 tool use argument, 1.4 start, 90 degree bound (printed p. 8)
page_view: PDF p. 14 — 1.4 prism and Bock and Eckmiller (printed p. 9)
page_view: PDF p. 15 — Section 2 opening, Figure 1 introduction (printed p. 10)
page_view: PDF p. 16 — Figure 1 feedback loops, 2.1 start (printed p. 11)
page_view: PDF p. 17 — 2.1 VITE, Figure 2 introduction (printed p. 12)
page_view: PDF p. 18 — 2.1 AVITE/VAM, GO gating, 2.2 Figure 2 text (printed p. 13)
page_view: PDF p. 19 — 2.2 maps and vectors, Figure 3 introduction (printed p. 14)
page_view: PDF p. 20 — Figure 3 description and DM/DV definitions (printed p. 15)
page_view: PDF p. 21 — Motor cortex DV tuning, 180 degrees, notation and PDM_ms to DV_m (printed p. 16)

Bibliography pages: none in this segment (bibliography begins at printed p. 50).

Uncertain
- The rod length (PDF p. 12) reads 40 cm in the image and 10 em in the text layer. The image was taken as the source.
- Figure drawings for 1 to 3 are not on these pages; the notes above describe them from the text only.
- The forward-reference line numbers for section 4 are from the printed table of contents, not checked against the body.

## Segment check

Counted on the page images (PDF pp. 6 to 21, rendered at 200 dpi): two numbered equations, (1) on PDF p. 11 and (2) on PDF p. 11, and two displayed unnumbered expressions, the control cycle on PDF p. 7 and PDM_ms to DV_m on PDF p. 21. The table has all four. Parameter values: 40 cm (PDF p. 12), 90 degrees (PDF pp. 13 and 14), 180 degrees (PDF p. 21). No parameter tables. Figures 1 to 3 have no drawings in this segment, so none to add. Printed headings 1 to 2.2 match the image layout.

Added: nothing.

Corrected:
- Limit on p. 6, "the inverse kinematics is ill-posed for a redundant arm" (not in the text). Now: the one-to-many STD map must be controlled, and a process must suppress every solution except the one continuous with the current configuration.

Checked and correct: eq (1) xdot = J(theta) thetadot with J(theta*) near a fixed configuration; eq (2) x = f(theta), f nonlinear; control cycle arrows; PDM_ms to DV_m and its subscript definitions (p. 16); 40 cm rod length (p. 7); 180 degree direction tuning (p. 16); 90 degree bound for clamped joint and prism (p. 9 image); Bock and Eckmiller p. 457 quote and the accumulation claim (p. 9); the three feedback loops of Figure 1 (p. 11); the rod-length reading 40 cm rather than the text layer's 10 em.

Items checked: 10 of the 15 required, across PDF pp. 7, 11, 12, 14, 16, 21 only. The remaining items (Morasso and Lacquaniti citations, the 1.2 STP two-step claim, the section 2.1 VITE and AVITE statements, and the DV/TPV/PPV/GO definitions on pp. 13 to 14) were not checked against the page image.

