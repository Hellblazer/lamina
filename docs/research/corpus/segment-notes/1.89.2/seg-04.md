# Bullock, Grossberg, Guenther (1992), CAS/CNS TR-92-025, segment 4 of 4: PDF pp. 64-81

## Scope

PDF pages 64 to 81 (printed pages 59 to 61 on the first three, then unnumbered figure pages). The segment is the back matter after the references: the printed "FIGURE CAPTIONS" list and the fifteen figures, one per page from PDF p. 67 to p. 81. The references section sits earlier in the document (full text, before the captions); no bibliography is on these pages. Nothing in this part states a new result. It gives the captions that describe the model's processing stages (Figs 1 to 6), the simulated reach trajectories for the DIRECT model (Figs 7 to 11), the learning and mapping schemes (Figs 12 to 13), and the directional tuning comparison with motor cortex (Fig 14), with the coordinate definitions of the simulated arm in Fig 15.

Section headings as printed: "FIGURE CAPTIONS" (PDF p. 64, printed p. 59). No other headings appear on these pages.

## Content by section

FIGURE CAPTIONS (PDF pp. 64 to 66). Captions for Figs 1 to 15. Fig 1: processing stages of the DIRECT model. Fig 2: (a) the VITE trajectory model; (b) the DIRECT version with voluntary control of movement duration and VITE-like velocity profiles. Fig 3: a 2-D example space and its position map and position vector representations. Fig 4: self-organizing DIRECT model in map-vector notation. Fig 5: gating mechanisms that separate self-generated arm motion from other visible motion. Fig 6: loading a visually perceived target, and information flow for visually guided and blind reaches. Fig 7: Hollerbach et al. (1986) trajectories (a) and the fingertip simulation by linear interpolation in spherical coordinates (b). Fig 8: six trajectory conditions for one Hollerbach, Moore and Atkeson (1986) target. Figs 9 to 11: the same conditions for other targets. Fig 12: learning a motor-to-spatial map. Fig 13: three mappings from motion direction to muscle length or joint angle. Fig 14: directional tuning of a DIRECT DV_m cell (a) and the average over 500 measurements of different joint velocity cells against Kalaska et al. (1989) (b). Fig 15: coordinate definitions.

Figure pages (PDF pp. 67 to 81). These carry the drawings the captions describe. Their content is in the Figures and tables section below. The model's stage names as drawn match the captions and the main text.

## Architecture and mechanisms

Stages of the feedforward cascade, as drawn in Fig 1 (p. 67): target position, visual computation of target spatial coordinates, computation of a spatial difference vector, spatial-to-motor (direction-to-rotation) transformation, integration of joint angle increments, end effector position. A visual loop computes end effector spatial coordinates, with a multi-modal stage and a motor-to-spatial transformation fed by internal feedback. Fig 2a (p. 68) shows VITE: TPV minus PPV gives DV, multiplied by a GO signal, integrated at PPV. Fig 2b shows DIRECT: spatial DV to direction-to-rotation transform, GO gate, joint angle command integrator, with internal feedback.

Fig 4 (p. 70) names the cell populations: spatial PPV (PPV_s), spatio-motor PPV (PPV_sm), spatial TPV (TPV_s), spatial DV (DV_s), position-direction map PDM_ms, motor DV (DV_m), motor PPV (PPV_m), motor present position map PPM_m, and an endogenous random generator (ERG) that drives motor direction during babbling.

Fig 5 (p. 71): a comparator takes visually perceived movement speed and commanded arm speed with opposite signs. In the "self" case the gate output is zero, so visual input reaches the PPV_sm block. In the "other" case the output is non-zero and blocks that flow (caption, PDF p. 64). Fig 6 (p. 72): the same populations in three information flows, the visually guided reach (a, b) and the blind reach (c). In every panel PPV_m feeds PDM_ms and PPM_m, and the learned path from PPV_m through PPM_m reaches PPV_sm. In the blind reach visual input to PPV_sm is turned off, and corollary discharge routed through PPM_m updates the end effector position (text, Simulation IV).

Fig 12 (p. 78): PPM_m cells project to a set of PPV_sm cells (m1 to m6) that receive e1 to e6 from PPV_s; m-cells output with negative sign to DV_s; a1 to an of PPV_m receive DV_m input and drive end effector position.

Fig 13 (p. 79) gives three schemes for direction-to-joint mapping: (a) fixed weights from PDM_ms to joint increments (motor DV to joint); (b) microsynergies, a small set of joint-synergy cells; (c) a joint configuration (matching) layer between motion direction cells and microsynergies, with adaptable connections drawn as double arrows.

## Equations

No numbered or displayed equations are printed on PDF pp. 64 to 81. The equation table has no rows for this segment. The kinematic equations are in Appendix A, earlier in the document, and the DIRECT equations are in Section 4 (see Forward and backward references).

## Parameters

- Elbow joint clamp angle: 140 degrees (Fig 8c caption, p. 65; Simulation III in the text). Used to fix the PPV_m elbow component during the movement.
- Number of measurements for Fig 14b: 500 curves, averaged (Fig 14b caption, p. 66). The text (earlier pages) says they are spread across six DV_m cells with about 83 joint configurations each.
- Plot ranges, not parameters: workspace axes -450 to 450 mm (Figs 7 to 11, units in mm per Fig 7 caption); tuning axes -200 to 200 degrees and 5 to 40 spikes per second (Fig 14).

## Figures and tables

- Fig 1 (p. 67): schematic, DIRECT stages.
- Fig 2 (p. 68): schematic, VITE (a) and DIRECT (b).
- Fig 3 (p. 69): schematic, position map and position vector of a 2-D point.
- Fig 4 (p. 70): schematic, self-organizing DIRECT in map-vector notation.
- Fig 5 (p. 71): schematic, self/other gating; (a) and (b) show qualitative speed traces only.
- Fig 6 (p. 72): schematic, information flow for visually guided and blind reach.
- Fig 7 (p. 73): (a) data reproduced from Hollerbach et al. (1986), five trajectories (shoulder, elbow as two, wrist, fingertip), units mm; (b) simulation of the fingertip trajectories by linear interpolation in spherical coordinates.
- Fig 8 (p. 74): simulation, six panels (a) to (f) for one target; reported as trajectories only.
- Fig 9 (p. 75): simulation, same six conditions, different target.
- Fig 10 (p. 76): simulation, same six conditions, different target.
- Fig 11 (p. 77): simulation, same six conditions, different target.
- Fig 12 (p. 78): schematic, learning a motor-to-spatial map.
- Fig 13 (p. 79): schematic, three direction-to-joint mapping schemes.
- Fig 14 (p. 80): (a) simulation, one DV_m tuning curve; (b) simulation average (solid) and Kalaska et al. (1989) data (dashed), both as spikes per second.
- Fig 15 (p. 81): schematic, coordinate definitions: links L1 to L3, joint angles theta1 to theta3, and the head-to-hand vector R with angle phi.

## Simulations

Protocol and inputs are as captioned; the figures report trajectories and a tuning curve, with no numerical error measures on these pages.

- Fig 7b (p. 73): Hollerbach et al. (1986) fingertip targets, linear interpolation in spherical coordinate space. Reported: trajectories only.
- Fig 8 (p. 74): one Hollerbach, Moore and Atkeson (1986) target, panel C of Fig 7a. Six conditions: (a) unconstrained; (b) pointer used for reaching; (c) elbow clamped at 140 degrees; (d) blind reach using corollary discharge of end effector position in place of vision; (e) continuous inspection after a visual shift creates a mismatch; (f) nonlinear muscle plant activities. Reported: trajectories, end point at the target square.
- Figs 9, 10, 11 (pp. 75 to 77): the Fig 8 conditions at other targets. Reported: trajectories only.
- Fig 14a (p. 80): a typical DV_m cell's tuning. The page axis runs from 200 to -200 degrees of direction relative to the preferred direction, and spikes per second from 5 to 40. Reported: activity against direction.
- Fig 14b (p. 80): average of 500 measurements of different joint velocity cells in different parts of joint space, compared with Kalaska et al. (1989). Reported: model data scaled to cover the same range as the Kalaska data.

## Claims, predictions, limits

The captions name six runs for one target (Fig 8): unconstrained, pointer, clamped elbow, blind, visual shift and nonlinear plant. The pages show trajectories for each run. The captions state no fit measure and no claim that the Fig 14b model curve matches Kalaska et al. (1989); any such statement lies in the main text, outside this segment.

## Relations

Builds on the VITE model of Bullock and Grossberg (1988a, 1988b), shown in Fig 2a. Extends the kinematic and trajectory treatments in Hollerbach, Moore and Atkeson (1986), whose trajectories are reproduced in Fig 7a and used as targets in Fig 8. Compares the tuning curves with Kalaska, Cohen, Hyde and Prud'homme (1989), Fig 14b. The text does not tie Fig 12 or Fig 13 to the Vector Associative Map. It cites Gaudiano and Grossberg (1991) for the joint-angle integration of Section 4.5 (full text), and names the VAM design in Section 2.1 (full text).

## Forward and backward references

- Fig 1 is referred to in the text where the model's processing stages are first described (full text, the passage beginning "Figure 1 illustrates"). The stage names are defined there.
- Fig 2a (VITE) is introduced in the text at the start of the model's background (full text, around the VITE paragraph).
- Symbols TPV, PPV, DV, PDM_ms, DV_m, PPV_m and PPM_m are defined in the main text, Sections 2 to 4 (full text), before this segment.
- Fig 8c (clamped elbow) is the subject of Simulation III, Section 3.5; Fig 8d, blind reach, of Section 3.6; Fig 8e, visual shift, of Section 3.7; Fig 8f, nonlinear rotation commands, of Section 3.8 (full text).
- Fig 14 is discussed in Section 5 on neurobiological data (full text).
- Fig 15 coordinates are the basis of the kinematic equations in Appendix A (full text, after Section 7).
- Later parts depend on the Fig 4 and Fig 13 cell populations: the self-organizing map learning in Section 4 and the joint-space mapping in Section 4.5 (full text).

## Uncertain

- Fig 8 to 11 panels are read from the page image at 130 dpi. Trajectory details (for example small wiggles in panel 8f) are read by eye and not measured.
- The Fig 14a curve and the 12 degree sweep are stated in the main text, not on these pages. The caption on p. 80 gives only the averaging.
- Figs 7 and 8 are rotated on the page. Labels were read from the rotated image.
- No equations are printed on these pages, so the equation table has no rows.
- Fig 8f is captioned "nonlinear muscle plant activities" (p. 74 caption, p. 65 caption text). The forward-reference line citing "nonlinear rotation commands, of Section 3.8" disagrees with it; that line comes from the main text and was not checked here.
- Figs 3, 4 and 10 were not checked against the page image. Their descriptions rest on the page text layer.

## Page log

page_view: PDF p. 64 — FIGURE CAPTIONS heading, captions for Figs 1 to 7a (printed p. 59)
page_view: PDF p. 65 — caption continuation Fig 7b, captions Fig 8 (printed p. 60)
page_view: PDF p. 66 — caption continuation Fig 14b, caption Fig 15 (printed p. 61)
page_view: PDF p. 67 — Figure 1, DIRECT processing stages (schematic)
page_view: PDF p. 68 — Figure 2, VITE (a) and DIRECT (b) (schematic)
page_view: PDF p. 69 — Figure 3, position map and position vector (schematic)
page_view: PDF p. 70 — Figure 4, self-organizing DIRECT model (schematic)
page_view: PDF p. 71 — Figure 5, self and other gating (schematic)
page_view: PDF p. 72 — Figure 6, information flow for guided and blind reach (schematic, rotated)
page_view: PDF p. 73 — Figure 7, Hollerbach trajectories (a) and fingertip simulation (b) (rotated)
page_view: PDF p. 74 — Figure 8, six simulated conditions for one target (a) to (f)
page_view: PDF p. 75 — Figure 9, simulated trajectories, second target
page_view: PDF p. 76 — Figure 10, simulated trajectories, third target
page_view: PDF p. 77 — Figure 11, simulated trajectories, fourth target
page_view: PDF p. 78 — Figure 12, motor-to-spatial learning scheme (schematic)
page_view: PDF p. 79 — Figure 13, three direction-to-joint mapping schemes (schematic)
page_view: PDF p. 80 — Figure 14, tuning curves (a) model cell, (b) model average and Kalaska et al. data
page_view: PDF p. 81 — Figure 15, coordinate definitions (schematic)

## Segment check

Counted: no numbered or displayed equations on PDF pp. 64 to 81, so the equation table correctly has no rows. No parameter tables. Printed headings: one, "FIGURE CAPTIONS". Figures: all fifteen have an entry, Figs 1 to 15, and none was missing. Nothing was added.

Checked against the page image or caption text, about sixteen items: Fig 5 comparator signs and the gate output in the self and other cases (p. 71); Fig 8 workspace axes -450 to 450 (p. 74); Fig 12 labels e1 to e6, m1 to m6, a1 to an, PPM_m feeding the m cells, negative outputs to DV_s, and +/- inputs from DV_m (p. 78); Fig 13 three schemes (a) PDM_ms to DV_m to joint, (b) microsynergies, (c) matching layer with double arrows (p. 79); Fig 14 axes -200 to 200 and 5 to 40, solid model and dashed Kalaska (p. 80); Fig 15 labels L1 to L3, theta1 to theta3, R and phi (p. 81); the clamp angle 140 degrees and the 500 measurements from the caption text (pp. 65 and 66).

Corrected, old to new:
- Fig 7(a): "four joint trajectories" to five trajectories (shoulder, elbow as two, wrist, fingertip), per the caption.
- Fig 14b: "both curves scaled to the same range" to model data scaled to the Kalaska range, per the caption.
- Fig 14a: "360 degrees ... in 12 degree steps" removed; the page axis is -200 to 200 degrees, and the 12 degree sweep is not on these pages.
- Fig 14 summary: "population average" to average over 500 measurements of joint velocity cells, per the caption.
- Fig 2 summary: removed the Bullock and Grossberg (1988a, 1988b) citation, which the caption does not give.
- Claims: removed "the authors state that the tuning curve matches the Kalaska data"; no caption says this.
- Uncertain: added the Fig 8f naming conflict with the forward reference, and the figures not checked against the image.
