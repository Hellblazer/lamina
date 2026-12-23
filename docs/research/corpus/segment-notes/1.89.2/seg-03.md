# Segment 3 of 4: PDF pages 43 to 63 (printed pages 38 to 58)

## Scope

PDF pages 43 to 63 of Bullock, Grossberg and Guenther (1992), CAS/CNS TR-92-025, "A self-organizing neural model of motor equivalent reaching and tool use by a multijoint arm". Printed page numbers are PDF page minus 5.

Section headings on these pages, as printed:

- End of the neurobiological comparison, unnumbered text continuing from section 5 (printed 38 to 42; the heading of section 5 is on an earlier segment). Figure 13 and Figure 14 discussions are here.
- 6. Comparisons with Other Approaches to Redundant Control (printed 42 to 46; PDF 47 to 51)
- 7. Concluding Remarks (printed 47 to 48; PDF 52 to 53)
- APPENDIX A - KINEMATIC EQUATIONS (printed 49; PDF 54)
- REFERENCES (printed 50 to 58; PDF 55 to 63)

This part of the paper finishes the comparison with motor cortical data. It then places the DIRECT model against synergy-based, optimization-based and earlier vector-model approaches to redundancy, argues for on-line compensation without relearning, lists extensions (eye-head coordination, speech, VITE and VITEWRITE), and gives the kinematic equations of the simulated two-dimensional arm with a tool. Pages 55 to 63 are the reference list; every page of it was viewed and confirmed as bibliography.

## Content by section

Printed 38 to 42 (PDF 43 to 47), the end of section 5. The authors consider the workspace-dependence study of Kettner, Schwartz and Georgopoulos (1988), in which preferred direction of shoulder-related motor cortical cells rotates with the shoulder joint between workspace regions. They read that as a fixed joint-space direction per cell. Figure 13 is introduced as three learning schemes for the direction-to-rotation mapping. The authors argue that Caminiti et al. (1990) data, showing cells responding in many parts of joint space, leave only DVm cells (scheme a) and microsynergy cells (schemes b and c) as candidates; they cite agreement with Bullock and Grossberg (1988a, 1991) and Mussa-Ivaldi (1988). They discuss whether a motor cortical cell acts on one muscle or a pool (Asanuma and Sakata 1967; Schwartz, Kettner and Georgopoulos 1988) and conclude that simulations with schemes (a) and (b) both succeed. The broad directional tuning of Schwartz, Kettner and Georgopoulos (1988), a cosine tuning function, is then explained two ways. The first, broadly tuned input, is rejected in simulation because trajectories deviate. The second, which the authors favour, is that DVm cells average over a distributed synergy. Figure 14 reports 500 DVm tuning curves (six cells, about 83 joint configurations each) averaged to a curve close to Kalaska, Cohen, Hyde and Prud'homme (1989). The text says a quantitative comparison is not appropriate for a two-dimensional arm. A prediction follows: broad tuning of motor cortical cells may come from the distributed mapping rather than from broad spatial tuning higher up.

Printed 42 to 46 (PDF 47 to 51), section 6. The DIRECT model is set against the redundancy literature: Bernstein (1967) sensorimotor coordination; Saltzman (1979) and Soechting and Lacquaniti (1981) on synergies and frozen joints, quoted with a linear elbow-shoulder velocity constraint; Greene (1982) on virtual arms and mode switching; optimization with extra constraints (Jordan 1988; Kawato 1990; Uno, Kawato and Suzuki 1989; Shanno 1990). The authors claim on-line compensation for constraints such as a frozen joint, without relearning. They distinguish their synergy use from Hinton (1984), who used synergies to increase efficiency, and from Berkinblit, Gelfand and Feldman (1986), whose joint-increment rule (equation 22) does not move the end effector along the desired vector. They then cite Mel (1990, pp. 17, 66-68) as a similar but less developed mapping. The DIRECT model is said to explain how the controller develops without prior knowledge of the joint-to-3-D relation, how modalities combine, and how transformations retune.

Printed 47 to 48 (PDF 52 to 53), section 7. The approach is said to apply to eye-head coordination (a body-centred spatial DV mapping to both neck and eye muscles, with a bite-bar example) and speech (Guenther 1992). The authors state that the DIRECT model will be extended to keep the kinematic properties explained by the VITE model (Bullock and Grossberg 1988a, 1988b, 1989, 1991). In the present implementation PDMms activity is all or none, so the magnitude of DVm does not track that of DVs, unlike VITE; the synthesis is explored in VITEWRITE (Bullock, Grossberg and Mannes 1992). The concluding paragraph claims that explaining positionally accurate tool use through general motor-equivalent competence bears on how social tool use evolved. That claim is the authors' speculation and no data are reported for it.

Printed 49 (PDF 54), Appendix A. Forward kinematics from three joint angles to end-effector Cartesian coordinates, a tool extension, and the Cartesian-to-spherical conversion into R and phi. The appendix also gives the arm segment lengths and joint ranges used in the simulations. Figure 15 is a coordinate-frame figure; its caption is printed but no drawing is visible on the rendered page.

Printed 50 to 58 (PDF 55 to 63), references. Alphabetical list from Abbs and Gracco (1984) to Woodworth (1899). Several entries are marked as submitted, in press or unpublished: Fu, Suarez and Ebner (1992); Greve et al. (1992); Grossberg et al. (1992); Guenther et al. (1992); Guenther (1992, thesis).

## Architecture and mechanisms

The mechanisms on these pages are the ones already named in the earlier parts of the paper, used here for comparison and extension.

- DVm cells (printed 39 and 41, PDF 44 and 46): the motor cortical stage whose members are weighted sums (synergies) of PDMms outputs. Their directional tuning is broad because each DVm cell takes part in many synergies (printed 41, PDF 46).
- PDMms cells: sharply tuned in direction and joint configuration; they project to all DVm cells in a weighted combination (printed 41, PDF 46). Their all-or-none activity is named as a limit (printed 48, PDF 53).
- Microsynergy cells spanning several joints (printed 39, scheme b, PDF 44), and the hard-wired multi-muscle cells of scheme (c) with the matching layer that carries efference copy (printed 39, PDF 44).
- Matching layer and reciprocal connections (printed 39, PDF 44): fire when the arm is in a configuration and either efference copy or a desired-direction input is active; learning by spontaneous microsynergy activation (printed 39, PDF 44).
- The joint-increment rule of Berkinblit, Gelfand and Feldman (1986), equation 22 (printed 46, PDF 51): a separate rule per joint, with a working vector W_i for joint i.
- The VITE and VITEWRITE trajectory generators, cited as the intended extension (printed 48, PDF 53).
- Eye-head coordination with a body-centred spatial DV feeding neck and eye muscles (printed 47 and 48, PDF 52 and 53).

## Equations

Seven numbered equations are printed on these pages. Rows transcribed from the page images at 200 dpi (PDF 51 and PDF 54). Equations 23 to 28 are printed without a PDF-page label in the text layer; they are read from the image.

| Label as printed | What it defines | Equation transcribed from image | Variables | PDF page |
|---|---|---|---|---|
| (22) | Joint-angle increment of joint i in the Berkinblit, Gelfand and Feldman (1986) model | theta_i dot = k_i [D, W_i] = k_i abs(D) abs(W_i) sin(alpha_i), i = 1, 2, 3 | theta_i joint angle; [D, W_i] the cross product of D and W_i; D desired movement vector; W_i working vector of joint i; k_i constant; alpha_i angle between D and W_i | 51 |
| (23) | End-effector x coordinate from joint angles | x_ee = L1 sin(theta1) + L2 sin(theta1 + theta2 - pi) + L3 sin(theta1 + theta2 + theta3) | L1, L2, L3 segment lengths; theta1 to theta3 joint angles | 54 |
| (24) | End-effector y coordinate from joint angles | y_ee = L1 cos(theta1) + L2 cos(theta1 + theta2 - pi) + L3 cos(theta1 + theta2 + theta3) | as (23) | 54 |
| (25) | End-effector x coordinate with a tool | x_ee = L1 sin(theta1) + L2 sin(theta1 + theta2 - pi) + L3 sin(theta1 + theta2 + theta3) + L_tool sin(theta1 + theta2 + theta3 + theta_tool - pi) | as (23); L_tool, theta_tool tool length and angle | 54 |
| (26) | End-effector y coordinate with a tool | y_ee = L1 cos(theta1) + L2 cos(theta1 + theta2 - pi) + L3 cos(theta1 + theta2 + theta3) + L_tool cos(theta1 + theta2 + theta3 + theta_tool - pi) | as (25) | 54 |
| (27) | Radial coordinate R of the end effector relative to the eye | R = sqrt((x_ee - x_eye)^2 + (y_ee - y_eye)^2) | x_eye, y_eye eye position in the same frame | 54 |
| (28) | Angular coordinate phi of the end effector relative to the eye | phi = arctan((y_eye - y_ee) / (x_ee - x_eye)) | as (27) | 54 |

Unnumbered displayed equation, quoted from Soechting and Lacquaniti (1981, p. 719) on printed 43 (PDF 48): phi dot = k theta dot + c, the linear elbow-shoulder velocity constraint. It is inside a block quotation and is recorded here because it is displayed; it is not a numbered equation of the paper.

Forward and backward references for equations: the spherical representation (R, phi) of 3-D space is described in Section 4.1, earlier in the paper (printed, cited on printed 49, PDF 54). Equation 22 is the model that the DIRECT model is compared against, not one the DIRECT model uses.

## Parameters

Values given on these pages. Units and page are as printed.

| Symbol | Value | Units | Page (PDF) | Where used |
|---|---|---|---|---|
| L1 | 280 | mm | 54 | Upper arm segment length in (23) to (26) |
| L2 | 280 | mm | 54 | Forearm segment length in (23) to (26) |
| L3 | 160 | mm | 54 | Hand segment length in (23) to (26) |
| theta1 range | 30 < theta1 < 240 | degrees | 54 | Joint-angle range of the simulated arm |
| theta2 range | 30 < theta2 < 180 | degrees | 54 | Joint-angle range of the simulated arm |
| theta3 range | 30 < theta3 < 190 | degrees | 54 | Joint-angle range of the simulated arm |
| Sweep | 360 degrees in thirty 12 degree steps | degrees | 46 (PDF 46, printed 41) | Directional tuning curve of a DVm cell (Figure 14a) |
| Curves averaged | 500 | count | 46 (PDF 46, printed 41) | Average DVm tuning curve (Figure 14b) |
| DVm cells sampled | six | count | 46 (PDF 46, printed 41) | The 500 curves are spread across six DVm cells |
| Configurations per DVm cell | approximately 83 | count | 46 (PDF 46, printed 41) | Joint configurations sampled per DVm cell |

Symbols given no value on these pages: k_i in (22), L_tool and theta_tool in (25) and (26), and the eye position x_eye, y_eye in (27) and (28).

## Figures and tables

- Figure 13 (caption printed 39, PDF 44): schematic of three learning schemes for the direction-to-rotation mapping. Schematic. The drawing is not visible on the rendered page, only the caption and text.
- Figure 14 (caption printed 42, PDF 47): panel a is one DVm cell's tuning curve over a 360 degree sweep, panel b the average of 500 curves against the Kalaska et al. (1989) averaged single-cell curve. The plot is not visible on the rendered pages; only the caption and text are printed. Panel a is a simulation, panel b a comparison of simulation with data.
- Figure 15 (caption printed 49, PDF 54): coordinate frames of the simulated model. Schematic. The drawing is not visible on the rendered page.
- Tables: none on these pages.

## Simulations

One simulation is described on these pages. Protocol: after training of the DIRECT model in the simulations described earlier in the paper, a single small region of joint space is chosen near one joint configuration, the direction of motion is swept through 360 degrees in thirty 12 degree steps, and DVm activation is recorded for each direction (printed 41, PDF 46). Inputs: sharply tuned PDMms direction input. Reported results: a single-cell tuning curve (Figure 14a), and the mean of 500 such curves across six DVm cells and about 83 configurations each (Figure 14b), which the text describes as very similar to Kalaska et al. (1989). The authors say that because the arm is two-dimensional, a quantitative comparison is not appropriate. Trajectory results from the earlier simulations are cited but are not on these pages.

## Claims, predictions, limits

- Prediction (printed 42, PDF 47): broad directional tuning of motor cortical cells may be due to the distributed mapping from spatial directions to joint rotations, not to broad spatial tuning at higher levels. Stated as requiring experimental verification.
- Claim (printed 40, PDF 45): a broadly tuned input to PDMms would give trajectories that deviate greatly, so sharp directional information seems required; the authors are said to be exploring relaxing this.
- Claim (printed 40, PDF 45): many anatomies from single-muscle to multijoint cells can self-organize and show the same robustness in simulation.
- Claim (printed 44, PDF 49): synergy-based and optimization approaches lose flexibility to external constraints that arise during performance; the DIRECT model keeps it, without relearning.
- Claim (printed 46, PDF 51): the DIRECT model learns the usefulness of a synergy as a function of joint configuration and direction, which Hinton (1984) does not address.
- Claim (printed 48, PDF 53): a tool-use account follows from general motor-equivalent competence. Speculation, no data.
- Limits stated by the authors: the implementation is two-dimensional and simplified (printed 42, 48); PDMms activity is all or none, so DVm magnitude does not scale with DVs as in VITE (printed 48, PDF 53); the simulated arm geometry differs from a monkey in three dimensions (printed 41, PDF 46).

## Relations

The paper says it builds on or extends:

- Bullock and Grossberg (1988a, 1988b, 1989, 1991), the VITE model, whose kinematic properties the DIRECT model is to retain (printed 48, PDF 53).
- Bullock, Grossberg and Mannes (1992), VITEWRITE, a synthesis of the two (printed 48, PDF 53).
- Bullock and Grossberg (1988a, see also 1991) and Mussa-Ivaldi (1988), whose interpretation the authors agree with on the candidate cell types (printed 39, PDF 44).
- Burnod et al. (1990), a model of visuomotor transformation that the authors use for scheme (c) (printed 38, PDF 43).
- Berkinblit, Gelfand and Feldman (1986), whose joint-increment equation (22) the authors critique (printed 46, PDF 51).
- Hinton (1984), whose synergies raise efficiency, not reduce degrees of freedom (printed 45, PDF 50).
- Greene (1982), virtual arms and mode switching (printed 43, PDF 48).
- Soechting and Lacquaniti (1981), a linear elbow-shoulder velocity constraint quoted at length (printed 43, PDF 48).
- Mel (1990), a similar but less developed redundant mapping (printed 47, PDF 52).
- Kettner, Schwartz and Georgopoulos (1988), the workspace-dependence data that the rotation of preferred direction matches (printed 38, PDF 43).
- Caminiti et al. (1990) and Georgopoulos et al. (1984), the cell data used to pick candidate cell types (printed 39, PDF 44).
- Schwartz, Kettner and Georgopoulos (1988), cosine directional tuning (printed 40, PDF 45).
- Kalaska, Cohen, Hyde and Prud'homme (1989), the averaged tuning curve compared with the model (printed 41 to 42, PDF 46 to 47).
- Asanuma and Sakata (1967), single versus multiple muscle activation by deep stimulation (printed 39, PDF 44).
- Jordan (1988), Kawato (1990), Uno, Kawato and Suzuki (1989), Shanno (1990), optimization approaches (printed 44, PDF 49).
- Saltzman (1979), Bernstein (1967), Berkinblit, Feldman and Fukson (1986) on sensorimotor coordination and synergies (printed 42, PDF 47).
- Greve et al. (1992), Grossberg et al. (1992) and Guenther et al. (1992), the self-organizing body-centred representation that the DIRECT model takes as input. They are cited in earlier sections (the Figure 1 and section 4.1 discussions, not on these pages) and appear on these pages only in the reference list (PDF 58 and 59). Guenther (1992, thesis) is cited for the speech-production extension (printed 48, PDF 53).

## Forward and backward references

- PDMms, DVm, DVs, PPVm and the map and vector stages are defined in the earlier parts of the paper (see full_text, the section 2 stages and the maps and vectors classification). This segment uses them without restating definitions.
- Section 4.1 (internal spherical representation of 3-D space) is referred to in the appendix (printed 49, PDF 54). Its text is not on these pages.
- Figure 4 is cited for PDMms cells (printed 39, PDF 44); it is earlier in the document.
- Later parts of the paper, the simulations of section 5 and the trajectory results, are referred to from this segment as the basis of Figure 14. The authors say the VITE-style trajectory properties are for future work, so nothing later depends on this segment's equations apart from the appendix kinematics.

## Uncertain

- Figure 13, Figure 14 and Figure 15 are printed as captions with text, but the drawings and plots do not appear on the rendered pages. This may be a figure-placement or extraction problem in the PDF. The figure rows above record what the captions and text say, not what the plots show.
- The printed page 38 (PDF 43) is in the middle of a sentence carried over from the previous segment; the start of section 5's Figure 13 discussion is not on these pages.
- The equation transcriptions in the table were read from images at 200 dpi, and the text layer gives only partial equation tokens. The symbol k_i is not given a value anywhere on these pages.

## Page log

page_view: PDF p. 43 — printed 38. End of section 5 text on the Kettner, Schwartz and Georgopoulos workspace data, and the start of the Figure 13 scheme discussion. Text only.
page_view: PDF p. 44 — printed 39. Figure 13 caption, scheme (a) to (c) discussion, Caminiti data, Asanuma and Sakata. Text only; no schematic visible.
page_view: PDF p. 45 — printed 40. Muscle-activation discussion, Schwartz et al. cosine tuning, first interpretation. Text only.
page_view: PDF p. 46 — printed 41. Second interpretation, DVm synergy averaging, Figure 14a and 14b description. Text only; no plot visible.
page_view: PDF p. 47 — printed 42. Kalaska comparison, Figure 14 caption, prediction, start of section 6. Text only; no plot visible.
page_view: PDF p. 48 — printed 43. Synergy and frozen-joint approaches, Soechting and Lacquaniti quote, Greene (1982). Text only.
page_view: PDF p. 49 — printed 44. Virtual arm and flexibility argument, optimization approaches (Jordan, Kawato, Uno). Text only.
page_view: PDF p. 50 — printed 45. On-line compensation, Hinton (1984) and Berkinblit, Gelfand and Feldman (1986) comparison. Text only.
page_view: PDF p. 51 — printed 46. Equation (22), critique of the joint-increment model, Mel (1990) mention. Equation page, viewed at 200 dpi.
page_view: PDF p. 52 — printed 47. Mel (1990) comparison, start of section 7, eye-head coordination. Text only.
page_view: PDF p. 53 — printed 48. VITE extension, PDMms all-or-none limit, VITEWRITE, closing paragraph. Text only.
page_view: PDF p. 54 — printed 49. Appendix A, equations (23) to (28), parameter values, Figure 15 caption. Equation page, viewed at 200 dpi; no drawing visible for Figure 15.
page_view: PDF p. 55 — printed 50. Start of REFERENCES, Abbs and Gracco to Bullock and Grossberg (1992). Bibliography.
page_view: PDF p. 56 — printed 51. Bibliography, Bullock and Grossberg (1988a) to Burnod et al. (1990). Bibliography.
page_view: PDF p. 57 — printed 52. Bibliography, Burnod to Georgopoulos (1989). Bibliography.
page_view: PDF p. 58 — printed 53. Bibliography, Georgopoulos et al. (1982) to Grossberg (1982). Bibliography.
page_view: PDF p. 59 — printed 54. Bibliography, Grossberg (1986) to Hollerbach et al. (1986). Bibliography.
page_view: PDF p. 60 — printed 55. Bibliography, Hollerbach to Lacquaniti et al. (1987). Bibliography.
page_view: PDF p. 61 — printed 56. Bibliography, Lacquaniti to Ott and Eckmiller (1988). Bibliography.
page_view: PDF p. 62 — printed 57. Bibliography, Piaget (1963) to Teulings et al. (1986). Bibliography.
page_view: PDF p. 63 — printed 58. Bibliography, Teulings to Woodworth (1899). Bibliography; the page ends the list.

## Segment check

Counted on PDF 43 to 63: seven numbered equations (22 to 28), the unnumbered quoted velocity constraint on printed 43, the appendix parameter values (L1, L2, L3, three joint-angle ranges), the Figure 14 simulation values (360 degrees in thirty 12 degree steps, 500 curves, six DVm cells, about 83 configurations), and three figure captions (Figures 13, 14, 15). Page 54 (printed 49) was rendered at 200 dpi and checked against the image.

Added: nothing. The note already had a row for every numbered equation, every parameter value, the unnumbered displayed equation, and all three figures. No parameter tables or section headings are missing.

Corrected: equation (22) variables cell, old "theta_i joint angle; D desired movement vector;" to new "theta_i joint angle; [D, W_i] the cross product of D and W_i; D desired movement vector;". The page image (PDF 51) prints [D, W_i] as a cross product; the note did not say so.

Checked against the page image, with no change needed: equations (22) (PDF 51), (23) to (28) (PDF 54), the appendix values L1 = L2 = 280 mm, L3 = 160 mm and the three joint-angle ranges (PDF 54), the Figure 14 sweep, 500 curves, six cells and 83 configurations (PDF 46), and the Figure 15 caption with no drawing on the rendered page (PDF 54). Figure 13's absent schematic was checked on the PDF 44 image: the caption and text only, no schematic below it.
