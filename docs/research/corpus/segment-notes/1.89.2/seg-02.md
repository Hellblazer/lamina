# Bullock, Grossberg, Guenther (1992), CAS/CNS TR-92-025: segment 2 of 4 (PDF pp. 22-42)

## Scope

PDF pages 22 to 42, which print pages 17 to 37. The segment covers the end of section 2 (2.3, the autonomous learning of the DIRECT transformations during motor babbling), all of section 3 (computer simulations, 3.1 to 3.8), all of section 4 (formal specification of the DIRECT model, 4.1 to 4.6), and the opening of section 5 (comparison with neurobiological data), which runs on into segment 3. No bibliography pages fall in this segment.

The paper defines the DIRECT model, a neural network that learns, without a goal, to map visual spatial directions onto joint rotations during a babbling phase, and then uses that map to reach to targets. Section 2.3 gives the learning story in words, section 3 reports six simulations of a planar three-joint arm, and section 4 gives the equations. The section 4 equations are the ones the simulations use.

## Content by section

2.3 Autonomous learning during motor babbling (printed pp. 17-20, PDF 22-25). The Endogenous Random Generator (ERG; Gaudiano and Grossberg, 1991) drives movement commands through DVm to PPVm, so babbling moves the arm with no goal. Visual feedback serves two purposes: it tunes the motor-to-spatial map (position) and the direction-to-rotation map (direction). The direction signal DVs is a difference between the target-side and end-effector-side pathways, delayed by one synapse on the end-effector side, so DVs codes the direction of hand movement. PDMms is where DVs and the configuration PPVm combine, and its cells learn the babbled DVm that produced the observed direction. The text names two ways the vector-to-map step could be built: self-organizing feature maps (Grossberg 1976, 1982; Grossberg and Kuperstein 1986, 1989; Kohonen 1988; von der Malsburg 1973; Willshaw and von der Malsburg 1976), either directly from PPVm plus DVs, or via PPMm first. The motor-to-spatial map is learned by associating PPMm codes with PPVsm positions. In goal-directed reaching the target is not the end effector, so TPVs and PPVs differ; the arm is steered by computing the difference at DVs and sending a series of DVm vectors. Blind reaching uses the motor pathway PPVm to PPMm to PPVsm. Gating signals route visual input to PPVs or TPVs depending on whether attention is on the self or on a target. Visual end-effector position takes precedence over corollary discharge at PPVsm.

3 Computer simulations (printed pp. 21-26, PDF 26-31). The arm is three-joint and planar, with the wrist treated as redundancy. Integration is fourth-order Runge-Kutta with dt 0.4, and each training trial has 50 steps.

3.1 Training (pp. 21-22, PDF 26-27). Weights start at zero. The first trial and every tenth subsequent trial get a new random initial configuration (p. 21). Each trial generates a random DVm (babbling), updates all stages by the section 4 equations, and applies learning equations (14) and (21). A typical session is 40,000 DVm samples, about 18 minutes of CPU on an SGI Iris 4D/240GTX. Training always has vision, no tool, no clamp, and no shift.

3.2 Performance (pp. 22-23, PDF 27-28). A target is loaded into TPVs and held there. Figure 6b shows the visually guided reach, where PPVs is gated in and DVs is the difference between target and end effector. Figure 6c shows the blind reach, where PPVsm is estimated through the motor pathway. The reach is carried out by DVs to PDMms to DVm, with integration at PPVm.

3.3 Simulation I, normal reaching (p. 23, PDF 28). Visually guided reaches with no clamp or tool. The trajectories match linear interpolation in spherical coordinates (Figure 7b). Figure 8a shows one trajectory, whose end effector, wrist and elbow roughly match human data from Hollerbach, Moore and Atkeson (1986), panel C of Figure 7a.

3.4 Simulation II, reaching with a tool (pp. 23-24, PDF 28-29). A 150 mm tool at 160 degrees to the hand, no retraining, visual data taken from the tool tip. Figure 8b. The text says similar results hold for many lengths and angles.

3.5 Simulation III, clamped joint (p. 24, PDF 29). The elbow is fixed at 140 degrees in performance only. Figure 8c. The PPVm components for the elbow command are held fixed, so the internal joint feedback stays correct. The text notes external clamping could work if proprioception corrects the command before PDMms, citing Bullock and Grossberg (1988a).

3.6 Simulation IV, blind reaching (pp. 24-25, PDF 29-30). Visual input to PPVsm is turned off, so the corollary-discharge pathway PPVm to PPMm to PPVsm is used. Figure 8d is said to be nearly identical to Figure 8a. Accuracy is limited by the coarse PPMm coding of joint space. The text says a finer PPMm would give more accurate blind reaches.

3.7 Simulation V, visual shift (p. 25, PDF 30). A 30-degree rotation of DVs before PDMms, as prism goggles would cause in Cartesian coordinates. Figure 8e. The text argues this result depends on the spatial-direction-to-joint map and would not hold for a target-position-to-joint map (STP), which would need a multi-step correction.

3.8 Simulation VI, nonlinear rotation commands (p. 26, PDF 31). Integration at PPVm is replaced by the nonlinear rule of section 4.5, in both training and performance. Trajectories stay similar to the earlier runs. The text cites Figure 8b for this run, which is the same label it gives the tool run in 3.4; see Uncertain.

4 Formal specification (printed pp. 26-37, PDF 31-42). Equations (3) to (21) are listed in the equations table below.

4.1 Self-organizing body-centered representation (pp. 26-29, PDF 31-34). Summarizes Bullock, Greve, Grossberg and Guenther (1992), Greve, Grossberg, Guenther and Bullock (1992), Grossberg, Guenther, Bullock and Greve (1992), and Guenther, Bullock, Greve and Grossberg (1992). Eye corollary discharges give a head-centered cyclopean representation (theta, phi, gamma). Learning uses the Vector Associative Map (VAM; Gaudiano and Grossberg 1991) and neck signals give a body-centered one. The six-cell vector v is three antagonist pairs; equations (3) to (8) map v to theta, phi and R. The simulations use only R and phi, with theta fixed at 0. The text argues spherical coordinates fit the eye and arm anatomy, and that Figure 7b, a linear interpolation in this space, is consistent with the human data in Figure 7a. It also says Cartesian coordinates could be used instead.

4.2 Spatial difference vector (pp. 29-30, PDF 34-35). D = T - M component-wise (equation 9). Magnitude is small in training because it is the one-step movement of the end effector. In performance it can be large, and PDMms is insensitive to amplitude, so only direction matters.

4.3 Position-direction map (pp. 30-32, PDF 35-37). Cell k of PDMms has activity c_k, set by an input I_k (equation 10) that counts how well DVs and PPMm match its preferred direction and limb configuration. Equations (11) and (12) gate each component by a per-cell window. Cells are arranged as 30 direction zones of 12 degrees by 7 zones per joint, giving 30 x 7 x 7 x 7 = 10,290 cells. Learning in the simulations is restricted in a schedule: the seven most active cells learn for the first half of trials, the three most active for the second half, and c_max is 1.0 with the next largest falling from 0.5 to 0.2. The text says the exact parameter values were not optimised. It describes a large neighbourhood early in training, reduced slowly as training proceeds, as what raises map accuracy, and cites Grossberg (1986, section 23) for a neighbourhood that shrinks automatically in a self-organizing map. The simulations did not use a neighbourhood; they used the seven-cell and three-cell schedule above, and the text says the same qualitative results hold for any similar scheme.

4.4 Learning the direction-to-rotation transform (pp. 32-34, PDF 37-39). DVm gets an ERG term plus a PDMms-weighted term (equation 13, algebraic). During training the ERG drives one member of each antagonist pair with a uniform random value and the other to zero. Learning is outstar (equation 14), with the LTM trace z tracking r_i, gated by c_k. The text says boundedness follows from the shunting form of the underlying equation for r_i. The outstar law is equation (14), named as such on p. 33.

4.5 Linear and nonlinear integration (pp. 34-35, PDF 39-40). PPVm joint angles integrate net DVm activity, with the excitatory and inhibitory members of each pair subtracted. Equation (15) is the linear rule, with epsilon = 0.25. Equation (16) is the nonlinear rule, where the change in angle shrinks as the joint nears its ends of range, with psi_rest taken as half the range. The text says the nonlinear version is functionally equivalent to a nonlinear mapping from PPVm commands to limb configuration.

4.6 Mapping from limb configuration to multimodal end-effector position (pp. 35-36, PDF 40-41). PPMm is a grid of 25 x 25 x 25 cells, one per small region of joint space (equation 17). Each cell projects to PPVsm through modifiable synapses. With visual feedback, PPVsm is the normalised visual input (equation 19). Without it, PPVsm is the weighted sum of PPMm activity (equation 20). Equation (18) is the equilibrium form with a large gain zeta. The outstar law for the PPMm to PPVsm synapses is equation (21).

5 Start of neurobiological comparisons (p. 37, PDF 42). Cites motor cortex, SMA and putamen cells tuned to movement direction (Georgopoulos et al. 1984; Kettner, Schwartz and Georgopoulos 1988; Kalaska et al. 1989; Alexander and Crutcher 1990; Caminiti, Johnson and Urbano 1990). Kettner et al. (1988) is cited for showing the tuning is to direction, not target position. Alexander and Crutcher (1990) is cited for cells coding external-space cursor direction. The text is cut at the page foot and continues in segment 3.

## Architecture and mechanisms

Stages named in the text, with the page where each is introduced or used:
- ERG, Endogenous Random Generator, drives babbling (p. 17, PDF 22).
- DVm, joint rotation (motor direction) vector, with excitatory and inhibitory antagonist members, learned by outstar (pp. 17, 32-34).
- PPVm, present motor position (joint angles), integrates DVm (pp. 17, 34).
- PPVs, visual end-effector position; TPVs, visual target position; both in body-centred spherical coordinates (pp. 18, 22, 28).
- PPVsm, multimodal end-effector position, normalised sum of visual and motor-derived inputs (pp. 18, 35-36).
- DVs, spatial direction vector, the difference TPVs minus PPVsm (pp. 18, 30).
- PPMm, grid of joint-configuration cells (p. 35).
- PDMms, position-direction map of 10,290 cells, which maps DVs and PPMm to a learned DVm (pp. 18, 30-32).
- Pathways: the direction-to-rotation transform DVs to PDMms to DVm; the motor-to-spatial transform PPVm to PPMm to PPVsm; the visual pathway PPVs to PPVsm.
- Mechanisms: an outstar learning law (eq 14, eq 21); normalisation and high-gain visual dominance at PPVsm (p. 36); a self/other gate that routes visual input to PPVs or TPVs (p. 20); corollary discharge; a VAM for the head-centred and body-centred maps (p. 27); a nonlinear integration rule for joint commands (p. 34).

## Equations

Each row is one equation on these pages. The transcriptions were read from the rendered page at 200 dpi.

| Label | What it defines | Equation as printed | Variables | PDF p. |
|---|---|---|---|---|
| (3) | v1 and v2 are a complementary pair | v1 + v2 = 1 | v1, v2 visual cell activities | 33 |
| (4) | horizontal angle theta from v2 | theta = -90 deg + 180 deg x v2 | theta, v2 | 33 |
| (5) | v3 and v4 are a complementary pair | v3 + v4 = 1 | v3, v4 | 33 |
| (6) | vertical angle phi from v4 | phi = -90 deg + 180 deg x v4 | phi, v4 | 33 |
| (7) | v5 and v6 are a complementary pair | v5 + v6 = 1 | v5, v6 | 33 |
| (8) | distance R as a linear fit in v6 | R = alpha v6 + beta | R, v6, alpha, beta (linear fit constants, values not given) | 33 |
| (9) | spatial difference vector component | d_i = t_i - m_i, i = 1..6 | d_i (DVs), t_i (TPVs), m_i (PPVsm) | 35 |
| (10) | input to PDMms cell k | I_k = sum_{i=1}^{2} d_i^k + sum_{j=1}^{3} a_j^k | I_k, d_i^k, a_j^k | 36 |
| (11) | gated direction component for cell k | d_i^k = d_i if d_i^{k-} < d_i < d_i^{k+}, else 0 | d_i^{k-}, d_i^{k+} (cell window, values not given) | 36 |
| (12) | gated joint component for cell k | a_j^k = a_j if a_j^{k-} < a_j < a_j^{k+}, else 0 | a_j^{k-}, a_j^{k+} (cell window, values not given) | 36 |
| (13) | DVm activity | r_i = x_i + sum_k c_k z_ki | r_i, x_i (ERG), c_k, z_ki (LTM trace) | 37 |
| (14) | outstar learning of z_ki | dz_ki/dt = gamma c_k (-delta z_ki + r_i) | gamma = 1, delta = 0.2 | 38 |
| (15) | linear integration at PPVm | da_i/dt = epsilon (r_i^E - r_i^I) | a_i (joint angle command, deg), epsilon = 0.25 | 39 |
| (16) | nonlinear integration at PPVm | da_i/dt = epsilon (r_i^E - r_i^I)[ abs(psi_max - psi_rest) - abs(psi_i - psi_rest) ] | psi_i joint angle, psi_max, psi_rest = (psi_max - psi_min)/2 | 39 |
| (17) | PPMm cell activity, one cell per joint-space box | j_k = 1 if a_j^{k-} < a_j < a_j^{k+} for all j, else 0 | j_k, a_j^{k-}, a_j^{k+} (25 zones per joint) | 40 |
| (18) | equilibrium PPVsm activity (antagonist pair) | m_i = (zeta e_i + sum_k j_k Z_ki) / (zeta (e_i + e_I) + sum_k j_k (Z_ki + Z_kI)) | m_i, e_i (visual), zeta large gain, Z_ki, I = antagonist index | 41 |
| (19) | PPVsm with visual feedback | m_i = e_i / (e_i + e_I), 1 <= i <= 6 | e_i visual end-effector data | 41 |
| (20) | PPVsm without visual feedback | m_i = sum_k j_k Z_ki / sum_k j_k (Z_ki + Z_kI) | as above | 41 |
| (21) | outstar learning of Z_ki | dZ_ki/dt = eta j_k (-kappa Z_ki + m_i) | eta = 1, kappa = 0.2 | 41 |

Rows: 19 (equations 3 to 21 as printed; 3 through 8 are on one page, 10 through 12 share a page).

## Parameters

- Integration: fourth-order Runge-Kutta, dt = 0.4, 50 steps per training trial (p. 21, PDF 26).
- Training: new initial arm configuration every tenth trial, from trial 1 (p. 21, PDF 26).
- Training volume: about 40,000 DVm samples, about 18 min CPU on an SGI Iris 4D/240GTX (p. 22, PDF 27). Used in training, not a model constant.
- Direction zones of PDMms: 30 zones of 12 deg each (p. 31, PDF 36).
- Joint zones of PDMms: 7 per joint (p. 31, PDF 36); total 30 x 7 x 7 x 7 = 10,290 cells.
- Learning schedule of PDMms: seven most active cells for the first 50% of trials, three most active for the last 50% (p. 32, PDF 37).
- c_max = 1.0; the next largest c_k falls from 0.5 early in training to 0.2 late (p. 32, PDF 37).
- gamma (eq 14) = 1; delta (eq 14) = 0.2 (p. 33, PDF 38).
- epsilon (eq 15) = 0.25 (p. 34, PDF 39).
- psi_rest (eq 16) = (psi_max - psi_min)/2 (p. 35, PDF 39-40). Equation is definitional, not a value.
- PPMm zones: 25 per joint, 25 x 25 x 25 cells (p. 35, PDF 40).
- eta (eq 21) = 1; kappa (eq 21) = 0.2 (p. 36, PDF 41).
- Simulation II tool: 150 mm, attached at 160 deg (p. 23, PDF 28).
- Simulation III clamp: elbow at 140 deg (p. 24, PDF 29).
- Simulation V shift: 30 deg rotation of DVs (p. 25, PDF 30).
- Not given a value on these pages: alpha and beta (eq 8), zeta (eq 18), d^{k+/-} and a^{k+/-} windows (eqs 11, 12, 17), and the psi_max, psi_min joint limits.

## Figures and tables

- Figure 4 (p. 17, PDF 22): block diagram of the DIRECT model with stages and two learned transforms, marked by filled semicircles. Schematic. The figure body is not visible in the rendered pages; only the caption shows.
- Figure 5 (p. 21, PDF 26): the self/other gating mechanism. Schematic. Caption only on these pages.
- Figure 6 (pp. 21 and 23, PDF 26 and 28): panels 6a to 6c show the target loading, visually guided and blind reach flows. Schematic. Caption appears twice in the text layer; the body is not visible.
- Figure 7 (p. 23, PDF 28): 7a from Hollerbach, Moore and Atkeson (1986), measured human reach trajectories (data); 7b, linear interpolation in spherical coordinates (simulation). The body is not visible.
- Figure 8 (p. 23-24, PDF 28-29): simulated reach trajectories, panels 8a (normal), 8b (tool, or Simulation VI, see Uncertain), 8c (clamp), 8d (blind), 8e (shift). Simulation; the body is not visible.
- Figure 12 (p. 35, PDF 40): blow-up of the stages that learn the PPMm to PPVsm feedback mapping. Schematic.
- Figures 9, 10 and 11 are cited on p. 26 for the trajectories under conditions I to VI; they are not on these pages.

Figure bodies do not appear in the rendered text pages of this segment. The captions and labels do. Whether the figure artwork is on separate pages later in the document is not checked here.

## Simulations

Simulation runs described on these pages. Inputs are the same for all: a planar three-joint arm, a random-babbling trained model, and a target loaded into TPVs.

- I, normal reaching (p. 23, Figure 8a): visually guided, no change to the arm. Reported result: trajectories close to linear interpolation in spherical space and to Hollerbach et al. (1986) human data in shape.
- II, tool (pp. 23-24, Figure 8b): 150 mm tool at 160 deg, performance only, visually guided with the tool tip as end effector. Reported: reach to target; text says similar for other lengths and angles.
- III, clamped elbow (p. 24, Figure 8c): elbow at 140 deg in performance only, internal joint feedback corrected. Reported: target reached despite the clamp.
- IV, blind reach (pp. 24-25, Figure 8d): visual input to PPVsm off, corollary-discharge pathway used. Reported: nearly identical to Simulation I (Figure 8a). Text attributes accuracy limits to coarse PPMm coding.
- V, visual shift (p. 25, Figure 8e): DVs output rotated by 30 deg before PDMms, visually guided. Reported: target reached; text says an STP map would need a correction mode.
- VI, nonlinear integration (p. 26, Figure 8b as cited): PPVm integration replaced by equation (16) in training and performance. Reported: trajectories similar to earlier runs.

No parameter sweeps, error measures or numerical accuracy are reported on these pages.

## Claims, predictions, limits

Stated by the authors on these pages:
- Babbling-based learning of the direction-to-rotation map and of the motor-to-spatial map is sufficient for reaching, tool use with unseen tools, clamped joints, visual shift and blind reach, with no retraining (pp. 17-25).
- Spatial-direction-to-joint-angle mapping (STD) is needed for the visual shift result; a target-to-joint (STP) map would not produce it without a multi-step correction (p. 25).
- Blind reaches are less accurate than visual reaches, because PPMm codes joint space coarsely; a finer PPMm would help (p. 25). This is presented as the model's explanation of the in vivo pattern (Bock and Eckmiller 1986; Ott and Eckmiller 1988; Soechting and Flanders 1989).
- Spherical coordinates are not required; Cartesian ones could be used (p. 29).
- The exact parameter values in section 4.3 were not optimised (p. 32).
- Outstar convergence proofs are cited (Grossberg 1968, 1969, 1982; Clark and Ravishankar 1990a, 1990b) for the LTM traces (p. 33).
- The text says the surface form of the motor behaviour gives little hint of the internal coordinate transformation (p. 23).

Limits stated: the model is planar (theta fixed at 0, p. 29), the wrist is a redundant extra joint and not claimed to match human wrist motion (p. 21), and the blind-reach result depends on PPMm resolution (p. 25).

## Relations

- Builds on and cites: Piaget (1963) for the circular reaction (p. 17); Gaudiano and Grossberg (1991) for the ERG and VAM (pp. 17, 27); Grossberg (1968, 1969, 1973, 1976, 1982, 1986) for outstar learning, shunting equations and feature maps (pp. 20, 33, 36); Grossberg and Kuperstein (1986, 1989) for normalisation and visual dominance (pp. 20, 36); Bullock and Grossberg (1988a) for arm inflow correction (p. 24); Bullock, Greve, Grossberg and Guenther (1992), Greve et al. (1992), Grossberg et al. (1992), and Guenther et al. (1992) for the body-centred representation (pp. 26-27).
- Data cited for comparison: Hollerbach, Moore and Atkeson (1986) human reaches (pp. 23, 29); Georgopoulos et al. (1984), Kettner et al. (1988), Kalaska et al. (1989), Alexander and Crutcher (1990), Caminiti, Johnson and Urbano (1990) on motor cortex (p. 37); Bock and Eckmiller (1986), Ott and Eckmiller (1988), Soechting and Flanders (1989) on visual versus blind reach accuracy (p. 25).
- Contrasted with: the STP (spatial target to joint) approach, which the text sets against STD on the visual shift result (p. 25).
- Lacquaniti, Soechting and Terzuolo (1982), cited on tool use in section 1.3 (not on these pages), is the reference the text uses to set up the tool-use argument.

## Forward and backward references

- Symbols and equations used here and defined elsewhere: Figure 1 and sections 1 to 2 define the stages DVs, DVm, PPVm, PPVs, TPVs, PDMms and PPVsm in a first pass (the notation is set out at p. 17-18, earlier in section 2 and in `full_text` near the section 2 "map-vector" passage). Section 1.2 defines the STP alternative (p. 25 refers to it). The DVm notation for the ERG input is defined here, on p. 32.
- Equation (14) is cited on p. 22 for the training procedure. Equation (21) is cited there too.
- Section 4.1 is cited on p. 23 for the human data discussion.
- Section 4.5 is cited on p. 26 for Simulation VI.
- Appendix A (kinematic equations for the simulated arm, cited on p. 21) is not in this segment; it is in a later segment.
- Later parts are said to depend on section 4: section 5 (pp. 37 onward, in segment 3) and section 6 (the comparison with alternative models, cited in section 1 as the place the comparison is made). Figures 9, 10 and 11 (p. 26) are said to show trajectories under conditions I to VI.

## Uncertain

- Simulation VI on p. 26 is cited as Figure 8b. Simulation II on p. 23 uses the same label for the tool trajectory. The two cannot both be Figure 8b. The printed text is what is recorded; which trajectory the figure shows is not established from these pages.
- Figure bodies (4 to 8 and 12) are not visible in the rendered pages; only captions and labels are. Figure contents are not described beyond their captions and the text.
- Equation (8) has alpha and beta from a linear fit, and eq 10 to 12 and 17 have cell windows, whose values are not printed here.
- Equation transcriptions were read from the 200 dpi page images, not the text layer. The text layer garbles several symbols (for example PPVm, DVm), so the table follows the images.
- Page 37 (PDF 42) ends mid-sentence and continues in segment 3.

## Page log

page_view: PDF p. 22 — printed p. 17; section 2.3 heading; text on motor babbling and the ERG; Figure 4 caption, figure body not visible.
page_view: PDF p. 23 — printed p. 18; text on visual feedback calibration and the DVs and PPVm roles.
page_view: PDF p. 24 — printed p. 19; text on DVs-to-DVm learning and the vector-to-map step at PDMms.
page_view: PDF p. 25 — printed p. 20; text on learning the motor-to-spatial map, goal-directed reaching, and the self/other gating.
page_view: PDF p. 26 — printed p. 21; Figure 5 caption; section 3 intro, the arm model, RK4 dt 0.4 and 50 steps; 3.1 training steps 1-2.
page_view: PDF p. 27 — printed p. 22; training steps 3-4, 40,000 samples, 18 min CPU; 3.2 performance, Figures 6b and 6c.
page_view: PDF p. 28 — printed p. 23; end of 3.2, Figure 6 and 3.3 Simulation I, Figure 7 caption; 3.4 tool begins.
page_view: PDF p. 29 — printed p. 24; 3.4 tool (150 mm, 160 deg), Figure 8, 3.5 clamped elbow 140 deg, 3.6 blind reaching begins.
page_view: PDF p. 30 — printed p. 25; 3.6 end, 3.7 visual shift 30 deg, Figure 8e reference.
page_view: PDF p. 31 — printed p. 26; end of 3.7, 3.8 Simulation VI, Figures 9 to 11 reference, section 4 intro, 4.1 begins.
page_view: PDF p. 32 — printed p. 27; 4.1 body-centred representation, VAM reference, Figure 7 reference.
page_view: PDF p. 33 — printed p. 28; equations (3) to (8).
page_view: PDF p. 34 — printed p. 29; 4.1 end, spherical coordinate argument, 4.2 starts.
page_view: PDF p. 35 — printed p. 30; equation (9); 4.3 starts.
page_view: PDF p. 36 — printed p. 31; equations (10) to (12); 4.3 continues; cell count 30 x 7 x 7 x 7 = 10,290.
page_view: PDF p. 37 — printed p. 32; equation (13); training schedule for PDMms, c_k values; 4.4 starts.
page_view: PDF p. 38 — printed p. 33; equation (14), gamma and delta values; outstar text.
page_view: PDF p. 39 — printed p. 34; equations (15) and (16); 4.5 starts.
page_view: PDF p. 40 — printed p. 35; equation (17); Figure 12 caption; 4.6 starts, 25 x 25 x 25 cells.
page_view: PDF p. 41 — printed p. 36; equations (18) to (21); eta and kappa values.
page_view: PDF p. 42 — printed p. 37; section 5 start, neurobiological data on motor cortex direction tuning, continues in segment 3.

## Segment check

Counted on the page images at 200 dpi: 19 numbered equations, (3) to (21), on PDF pp. 33, 35, 36, 37, 38, 39, 40 and 41. The note has a row for each, so none was added. Parameter tables: none on these pages. Figures with captions on these pages: 4, 5, 6, 7, 8, 12, and the text reference to 9 to 11; all present in the note. Printed section headings 2.3, 3, 3.1 to 3.8, 4, 4.1 to 4.6 and 5 (start) are present; the heading for section 2.3 and the section 5 text on PDF p. 42 were not rendered in this check.

Checked against the page images: all 19 equation rows (every term, index, sign and summation range), plus the parameter values epsilon = 0.25, gamma = 1, delta = 0.2, eta = 1, kappa = 0.2, c_max = 1.0 with the 0.5 to 0.2 range, the 50 steps and dt = 0.4, the 150 mm tool at 160 deg, the 140 deg clamp, the 30 deg shift, the 30 x 7 x 7 x 7 = 10,290 count, and the 25 x 25 x 25 PPMm grid. The figure and simulation descriptions for Simulations I to VI and the Figure 8b citation on p. 26 were also checked.

Corrected:
- Training initial configuration: "every tenth trial" changed to "the first trial and every tenth subsequent trial" (p. 21).
- The note said p. 32 calls equation (11) the outstar law. Page 32 does not say this, and the outstar law is named on p. 33 as equation (14). The Uncertain bullet is removed and the 4.4 note now points to (14).

Not corrected: the Figure 8b label collision between Simulation II (p. 23) and Simulation VI (p. 26) is confirmed as printed; it stays in Uncertain.
