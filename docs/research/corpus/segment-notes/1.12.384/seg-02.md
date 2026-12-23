# Segment 2 of 3: PDF pp. 20-38 (printed pp. 19-37). Berzhanskaya, Grossberg and Mingolla (2007), 3D FORMOTION. tumbler 1.12.384

PDF page N prints page number N-1 (PDF 20 = printed 19, ..., PDF 38 = printed 37).

## Scope

PDF pages 20 to 38. The segment opens mid-section in "Chopsticks with visible and invisible occluders" (continued from segment 1) and runs through Figures 11 to 19, the Gelatinous ellipses section, the Discussion (with Table 1), the Conclusions, Acknowledgements, and the start of Appendix A (equations A1 to A6, Motion system Levels 1 and 2). The text continues on PDF 39 ("index d" ...). No bibliography pages are in this segment; the references start at PDF 52 (segment 3).

This part is where the model is applied to the chopsticks and ellipse displays, then tested by lesions. It argues that the difference between extrinsic terminators (occluder edges) and intrinsic terminators (true ends of a moving line) changes the motion signal, that depth-separated V2 boundaries select MT motion signals through a modulatory on-centre, off-surround projection, and that MT-to-V1 attentional feedback breaks the symmetry needed to put two crossing chopsticks in separate depths. The Discussion relates the model to earlier motion models and proposes testable predictions. Appendix A starts the equations of the motion system.

## Section headings as printed

- Chopsticks with visible and invisible occluders (p. 20, continued from p. 19 in segment 1)
- Gelatinous ellipses (p. 24)
- Discussion (p. 27)
  - Previous models of motion integration and segmentation (p. 27)
  - Model parameters (p. 29)
  - Conclusions: Mechanisms for Interaction of Form and Motion streams (p. 33)
- Table 1: Functional projections and properties of model cell types and predictions (p. 28)
- Acknowledgements (p. 35)
- Appendix A: 3D FORMOTION equations, parameters and implementation (p. 36)
  - I. Motion system (p. 36)
  - Level 1: Input (p. 37)
  - Level 2: Transient cells (p. 37)

## Content by section

Chopsticks with visible and invisible occluders (pp. 20-21, 23). Two chopstick displays are simulated, with visible occluders (Figure 3A) and invisible occluders (Figure 3B); the paper points to the authors' web page for them. With visible occluders the percept is coherent vertical motion; with invisible occluders the two chopsticks separate in depth and slide past one another. The two displays differ only at the chopstick ends. The explanation is the relative strength of unambiguous feature-tracking signals from the crossing point and from the ends: intrinsic ends (invisible occluders) give strong signals, extrinsic ends (visible occluders) weak ones. In the static image the chopsticks look like one X. The invisible-occluder simulation runs through the MT-MST circuit (asymmetric inhibition from D1 to D2, attention primes the top-left end in D1; Figure 12) and then the V2 form system (bipole cells cannot complete across the crossing gap until a bias breaks the tie; Figure 13). The bias can come from attention to the form system, from motion-to-form feedback, or from an asymmetry in the chopsticks (for example one thicker). The model uses depth-selective attentive feedback from MT that modulates V1 complex cells of the matching depth. The feedback equals the sum of motion signals at that depth and is not orientation- or direction-selective. The depth separation of boundaries is then done algorithmically, not by the dynamics: once the bipole activation of the attended chopstick completes over the crossing gap (Appendix Equation A43, not in this segment), the other boundary is pushed to the far depth "via mechanisms that are simulated in the full FACADE model" (Grossberg and Yazdanbakhsh, 2005; Kelly and Grossberg, 2000), which are not simulated here. For visible occluders (p. 23-24), the ends are extrinsic and give no strong motion; the vertical motion of the crossing point is unambiguous and strong. The result is coherent vertical motion in D2 (Figure 14B) and no significant motion in D1 (Figure 14A), because V2 boundaries of the two horizontal occluders, via narrow excitatory and wide inhibitory surround projections to MT, suppress motion at that depth.

Figure 11 (p. 19) is the Arrow display with invisible occluders, not a chopstick display: MT output in D1 for four frames of a circular trajectory of the shapes, consistent with translation of two separate shapes. Text on p. 20 states that the Lorenceau and Alais (2001) results follow from the model: a diamond with invisible occluders (Figure 4D) gives more "incorrect answers" than the visible-occluder case (Figure 4A), and the arrow rotation is answered correctly more often with visible occluders (Figure 4C) than with invisible ones (Figure 4F).

Gelatinous ellipses (pp. 24-26). Rigidity of a rotating ellipse depends on its shape (Figure 5). A thick (non-rigid) ellipse may show local motion perpendicular to the boundary, which is inconsistent with one object motion (Figure 15A). A thin (rigid) ellipse produces a dominant motion tangential to the boundary at points of highest curvature, consistent with rotation (Figure 15B). Satellites (Weiss and Adelson, 2000) capture the ambiguous ellipse motion: unambiguously moving dots on circular paths make a thick ellipse look rigid (Figure 16A); dots oscillating orthogonally to the contour make a thin ellipse look deforming (Figure 16B). Satellites in a different depth plane can still capture ellipse motion, and of two satellite pairs the nearer one wins, which the authors attribute to depth selectivity of V2-to-MT projections (Bradley and Andersen, 1998). The authors say these depth effects are "not simulated in the present article, but they are clearly implied". Figure 16 shows MT output for the satellite displays, which therefore is simulated; the depth-dependent capture is not.

Discussion, previous models (pp. 27-28, 33-34 for the conclusions). Compares the model with Lidén and Pack (1999) (T-junctions suppress motion but do not explain depth separation), Wilson, Ferrera and Yo (1992) (parallel Fourier and non-Fourier channels, which the authors say psychophysics does not support, citing Bowns 1996 and Cox and Derrington 1994), Lorenceau and Alais (2001) (a "veto" on motion integration by closed-contour shapes; the model instead uses anisotropic receptive fields), Hildreth (1983) and Grzywacz and Yuille (1991) on ellipses, Weiss et al. (2000) (multiple depth layers with smoothness), and Weiss, Simoncelli and Adelson (2002) (Bayesian motion). The authors say the model's normalised activities act as "real-time probabilities" and that filtering operations can be read as priors, but that local processes do not in themselves give the emergent computation. Separately, the authors say several prior motion models for gratings and plaids cannot explain the chopstick percepts, which they treat as a limiting case of a two-bar plaid (p. 27).

Model parameters (p. 29). Reduced parameter space, so cell firing rates from V1 or V2 cannot be used to set parameters. Table 2 of Appendix A (not in this segment) gives the full comparison. Four changes from earlier models are listed: (1) excitation and opponent-direction inhibition changed (C3, K3, C4, K4 at motion Level 2, Equations A7 and A8; C6 at Level 4, A11; D8, C9, D9 at Level 5, A16 and A21); (2) spatial kernel size changed (sigma_x, sigma_y at Level 5, A16), with one spatial scale chosen; (3) new layers such as motion Level 5 (Equation A14) for V2-to-MT boundary selection; (4) thresholds theta1, theta2 at Level 3 (A9) and theta at Level 5 (A17), which stop motion "leakage" into static occluder depth.

Lesion simulations (pp. 30-32). Figure 17: without MT-to-V1 feedback, V2 cannot separate the two chopstick boundaries in depth. Figure 18: without MST feedback (visible occluders), motion integration is incomplete and many spurious signals appear in D2 (compare Figure 14B). Figure 19: without V2-to-MT boundary selection, unwanted motion signals appear in D1 (compare Figure 14A). The authors propose testing these lesions by cooling, inhibitory agonist injection, or TMS, and note that loss of depth selectivity in MT with preserved motion computation agrees with recent V2/V3 cooling data (Ponce, Lomber and Born, 2006).

Conclusions (pp. 33-35). Interaction of form and motion streams is central. The authors argue against strict separation of P and M pathways for complex motion scenes (Schiller and Logothetis, 1990 for the lesion data). One alternative the authors name for binding motion to emergent boundaries: if layer 4 activity becomes conscious but layer 2/3 activity does not, no extra circuitry is needed (p. 34). Three predictions are named: (a) extrinsic and intrinsic terminator differences are already present in V1 input layers, through adaptation to static boundaries (Pack et al., 2004 is read as support, though feedforward versus feedback cannot be separated); (b) the V2 pale-stripe projection to MT carries occlusion information, so cells of closer depths are suppressed by occluder boundaries (Duncan et al., 2000 and Pack et al., 2004 did not include a no-occluder control); (c) laminar prediction: MT input cells modulated by V2 boundaries (A14) strongly active at boundary positions, and superficial long horizontal MT connections carry motion grouping (A17). The MT-to-V1 feedback is predicted to be a modulatory on-centre, off-surround network, like MST-to-MT. Motion-to-form projections can also distort boundaries (gelatinous ellipses; a follow-up, Berzhanskaya et al., 2004), and Fu et al. (2004) and TMS work (Silvanto, Lavie and Walsh, 2005; McGraw, Walsh and Barret, 2004) are cited for motion-dependent position shifts. Timing: motion to MT about 40 ms latency versus more than 50 ms for V1 simple and complex cells (Bullier, 2001; Bair et al., 2002). Ambiguous direction first and correct direction later (50-70 ms, Pack, Berezovskii and Born, 2001), and a 1-5 min alternation of coherent and transparent plaid motion (Hupe and Rubin, 2003) that can be explained by adaptation to an active motion direction at the MT-MST stage (Chey, Grossberg and Mingolla, 1997, section 7C; Grossberg, Mingolla and Viswanathan, 2001, section 3.10).

Acknowledgements (p. 35). Funding lines only (AFOSR, NGA, NSF, ONR). No content.

Appendix A, I. Motion system (pp. 36-38). Numerical method: all stages except simple cells (A23) are integrated with 4th-order Runge-Kutta at a fixed step; simple cells are at equilibrium. Each layer is a 60 x 60 grid per attribute combination; with 2 scales there are 2 x 8 motion cells per point, and 2 x 4 form cells per point. Figures show the central about 30 x 30 cells. Inputs are black-and-white frame sequences, not separated in depth. Dynamics are membrane equations (A1 to A3), with reversal potentials E_excit = 1, E_inhib = -1, E_leak = 0 unless noted. When E_inhib is near rest the inhibition is pure shunting, which keeps activity from saturating; A9 has no shunting term. Level 1 input: simplified ON and OFF boundary channels, 2 cells wide, with the leading edge in ON and the trailing edge in OFF; no ON/OFF interaction. Level 2 transient cells: non-directional transient cells b_ij (A4) from leaky-integrated inputs x (A5) times a habituative transmitter gate z (A6), modelling layer 4C-alpha cells with circular receptive fields (Livingstone and Hubel, 1984). Static inputs give weak responses after habituation (Muller et al., 2001). The text says the next two layers give direction selectivity robust to speed (Chey et al., 1997); those layers are on PDF 39 (next segment).

## Figures and tables

- Table 1 (p. 28): a table of model projections and properties, with references and predictions. It is a literature table (no data of its own). Functional projections: V1 4Ca to 4B, V1 to MT, V1 to V2, V2 to MT, MT to V1 feedback, V2 to V1 feedback. Properties: V1 adaptation, V1 transient nondirectional cells, V1 spatially offset inhibition, V2 figure-ground separation, MT figure-ground and disparity sensitivity, MT centre-surround, elongated MT receptive fields, attentional modulation in MT. Predictions: short-range anisotropic V1 filter; long-range anisotropic MT filter (footnote: no direct evidence yet of preferential role in grouping); V2-to-MT carries depth-separated form signal; MT-to-V1 carries figure-ground separation; MST-to-MT helps solve the aperture problem.
- Figure 11 (p. 19): Arrow display, invisible occluders. Simulated MT output (A16) in D1 for four frames. Simulation.
- Figure 12 (p. 21): Chopsticks, invisible occluders. MT output (A16) in D1 (A, rightward) and D2 (B, leftward). Simulation.
- Figure 13 (p. 22): Chopsticks, invisible occluders. Bipole output (A38), spatial scale 1, before (A) and after motion bias (B). Simulation.
- Figure 14 (p. 23): Chopsticks, visible occluders. MT output (A16) in D1 (A, no coherent signal) and D2 (B, coherent vertical). Simulation.
- Figure 15 (p. 25): Thick (A) and thin (B) ellipse. MT output (A16). Simulation.
- Figure 16 (p. 26): Ellipse with satellites: thick ellipse, rotating satellites (A); thin ellipse, stretching/contracting satellites (B). MT output (A16). Simulation.
- Figure 17 (p. 30): Chopsticks, invisible occluders, lesion of MT-to-V1 feedback. Bipole output (A38). Lesion simulation. Schematic of lesion on p. 30 as well.
- Figure 18 (p. 31): Chopsticks, visible occluders, lesion of MST feedback. MT output (A16). Lesion simulation.
- Figure 19 (p. 32): Chopsticks, visible occluders, lesion of V2-to-MT boundary selection. MT output (A16). Lesion simulation.

All figures 11-19 are simulation outputs, with arrows or line segments as the printed legends say. None is experimental data. The schematics on pp. 30-32 (lesion diagrams with V1, V2, MT, MST) are schematic.

## Simulations

1. Arrow display, invisible occluders (Figure 11, p. 19). Protocol: four frames on a circular trajectory of the shapes, MT output in D1 (A16). Reported: motion direction consistent with translation of two shapes. Parameters: as in Appendix A.
2. Chopsticks, invisible occluders, motion and form (Figures 12-13, pp. 21-22). Protocol: attentional priming of the top-left end in D1; asymmetric inhibition D1 to D2; bipole completion over the crossing gap (A38), with a bias from MT. Reported: opposite motion directions in D1 and D2; the attended boundary completes in D1. Bias is algorithmic for depth separation.
3. Chopsticks, visible occluders (Figure 14, pp. 23-24). Reported: only a weak motion signal in D1 (the caption says "weak", and suppressed in the middle of the display); coherent vertical motion in D2.
4. Ellipse, thick and thin (Figure 15, p. 25). Reported: thick ellipse gives local signals perpendicular to the contour (non-rigid); thin ellipse gives tangential signals (rigid).
5. Ellipse with satellites (Figure 16, p. 26). Reported: rotating satellites make the thick ellipse rigid; oscillating satellites make the thin ellipse deform. Depth-dependent satellite capture is described, not simulated.
6. Lesion, no MT-to-V1 feedback (Figure 17, p. 30). Reported: cannot separate chopstick boundaries in depth.
7. Lesion, no MST feedback, visible occluders (Figure 18, p. 31). Reported: incomplete integration; spurious signals in D2.
8. Lesion, no V2-to-MT boundary selection (Figure 19, p. 32). Reported: unwanted motion signals in D1.

No parameter values for these simulations are given on these pages beyond Appendix A's Level 2 values.

## Equations

| Label as printed | What it defines | Equation from the image | Variables | Printed page |
|---|---|---|---|---|
| (A1) | General layer dynamics | dy_n/dt = A_n f(y_n, I, F); outputs rectified, Y_n = [y_n]+ = max(y_n, 0) | y_n layer activity; A_n rate scale; I input; F feedback; Y_n output | 36 (p. 36) |
| (A2) | Membrane equation | C_m dV/dt = -[V - E_excit] g_excit - [V - E_inhib] g_inhib - [V - E_leak] g_leak | V membrane potential; C_m capacitance; g conductances; E reversal potentials | 36 |
| (A3) | Equilibrium membrane potential (divisive normalisation) | V = (E_excit g_excit + E_inhib g_inhib + E_leak g_leak) / (g_excit + g_inhib + g_leak) | as (A2) | 36 |
| (A4) | Non-directional transient cell activity | b_ij = sum_p x^p_ij z^p_ij | b_ij transient response at (i,j); p in {1,2} ON/OFF; x input cell; z transmitter gate | 37 (p. 37) |
| (A5) | Leaky integration of input cells | dx^p_ij/dt = A_1 (-B_1 x^p_ij + (C_1 - x^p_ij) I^p_ij) | x^p_ij input cell activity; I^p_ij input; A_1, B_1, C_1 constants | 37 |
| (A6) | Habituative transmitter gate | dz^p_ij/dt = A_2 (1 - z^p_ij - K_2 x^p_ij z^p_ij) | z^p_ij gate; A_2, K_2 constants | 37 |

Labels of equations referred to in the text but displayed on pages outside this segment: A7, A8, A9, A11, A14, A16, A17, A21, A23, A38, A43 (cited on pp. 20-33, defined later). Their meanings are given in the text here only where stated; they are not transcribed.

## Parameters

| Symbol | Value | Units | Page | Used in |
|---|---|---|---|---|
| E_excit | 1 | dimensionless | 36 | membrane equations (A2, A3), unless noted otherwise |
| E_inhib | -1 | dimensionless | 36 | (A2, A3), unless noted otherwise |
| E_leak | 0 | dimensionless | 36 | (A2, A3), unless noted otherwise |
| A_1 | 10 | not printed | 37 | Level 2 input cells (A5) |
| B_1 | 3 | not printed | 37 | Level 2 input cells (A5) |
| C_1 | 1 | not printed (maximum activity of x, p. 37) | 37 | Level 2 input cells (A5) |
| A_2 | 0.01 | not printed | 37 | Level 2 transmitter gate (A6) |
| K_2 | 20 | not printed | 37 | Level 2 transmitter gate (A6) |
| Grid | 60 x 60 per attribute | cells | 36 | all layers (numerical implementation) |
| Scales and directions | 2 spatial scales; 8 motion directions (2 x 8 motion cells per point); 2 x 4 form cells per point | cells | 36 | motion and form layers |

Integration: 4th-order Runge-Kutta, fixed step (step size not given on these pages). The text also refers to a Table 2 of parameters (not on these pages) and to thresholds theta_1, theta_2, theta, and kernel sizes sigma_x, sigma_y, with values not given on these pages. Calibrated constants are not labelled as calibrated on these pages. The authors say the parameter values are "in a robust parameter range" without quantitative comparison here.

## Claims, predictions, limits

Stated by the authors on these pages:
- The model is "firmly grounded in neurophysiological data" (p. 27), but parameters cannot be set from single-cell firing data because of the reduced parameter space (p. 29).
- The model explains the chopsticks, the Lorenceau-Alais shapes and the gelatinous ellipses (p. 27), and predicts the lesion outcomes of Figures 17-19.
- Predictions: short-range anisotropic V1 filter; long-range anisotropic MT filter; V2-to-MT carries depth-separated boundary signal; MT-to-V1 carries figure-ground separation (Table 1, p. 28); V1 suppression at near depth when occluder boundaries are presented, with a control of motion without occluders (p. 33); laminar MT predictions (A14, A17) (p. 33); MT-to-V1 feedback as modulatory on-centre, off-surround (p. 34); V1 to MT timing (p. 34); plaid adaptation (p. 35).
- Limits the authors state: depth separation of boundaries is algorithmic, from the FACADE model not simulated here (p. 23); depth-dependent satellite capture is not simulated (p. 25); the choice of boundary completion over the gap is by bias "from motion system", not derived (pp. 20-22); the feedforward versus feedback distinction in V1 cannot be settled from Pack et al. (2004) (p. 33); the V2-to-MT selection for the near-depth suppression has no neuronal evidence yet (p. 33); a "more selective motion binding" at a higher stage (A14 replication) "is not implemented in this article" (p. 34); the model is "a more lumped description" than multi-compartmental models (p. 29).
- The authors say the chopstick outcomes differ with "invisible" versus "visible" occluders only at the ends of the chopsticks (p. 20).

## Relations

Builds on: Baloch and Grossberg (1997), Baloch et al. (1997, 1998), Chey et al. (1997, 1998), Grossberg et al. (2001), Francis and Grossberg (1996), Grossberg and Yazdanbakhsh (2005), Kelly and Grossberg (2000), Grossberg (1973, 1980), Grossberg and Raizada (2000), Abbott et al. (1997), Livingstone and Hubel (1984).
Contrasts with: Lorenceau and Alais (2001) "veto" (p. 27); Lidén and Pack (1999) (p. 27); Wilson, Ferrera and Yo (1992) (p. 27); Weiss, Simoncelli and Adelson (2002), Bayesian (p. 29); Weiss and Adelson (2000) (satellites; the model addresses all variations of the ellipse display, p. 29). Hildreth (1983) and Grzywacz and Yuille (1991), and Weiss et al. (2000) (p. 27-30).
Extends to: Berzhanskaya et al. (2004) (follow-up; cited for motion-to-form distortion and other effects) (pp. 34-35).
Experimental data cited as support or as prediction: Duncan et al. (2000), Pack et al. (2004), Pack, Berezovskii and Born (2001), Ponce, Lomber and Born (2006), Bradley and Andersen (1998), Palanca and DeAngelis (2003), Bakin, Nakayama and Gilbert (2000), Zhou, Friedman and von der Heydt (2000), Movshon and Newsome (1996), Hupe and Rubin (2003), Fu et al. (2004), Silvanto, Lavie and Walsh (2005), McGraw, Walsh and Barret (2004), Bullier (2001), Bair et al. (2002), Schiller and Logothetis (1990), Mishkin, Ungerleider and Macko (1983).

## Forward and backward references

Backward (defined in the earlier part, PDF 1-19, or in segment 1): Figure 3A and 3B (chopstick displays); Figure 4A-F (Lorenceau-Alais displays); Figures 5, 6 and 7 (ellipse, model layers, form/motion architecture; Figure 7 V2 top-left is cited on pp. 23-24 for the X and horizontal boundaries); Equation A38 (form bipole output) and A16 (motion Level 5) are used on pp. 20-23 but defined on later pages (PDF 39-44, segment 3). Equation A43 (bipole completion over the gap) is cited on p. 23-24 and defined later.

Forward (later parts depend on this segment): the Level 2 transient cell and input definitions (A4-A6) feed the directional layers on PDF 39. The lesion results (Figures 17-19) and the parameter changes (pp. 29-30) are referred back to in the Appendix tables (Table 2, later pages) and in the Conclusions. The Level 5 terms (A14, A16, A17) that the Conclusions use as laminar predictions are defined in segment 3.

## Page log

page_view: p. 19 (PDF 20) — Figure 11, four-frame MT output of the arrow display with invisible occluders; the page's only text is the Figure 11 caption; the Figure 4 discussion continues on p. 20
page_view: p. 20 (PDF 21) — text: Lorenceau-Alais comparison, chopsticks visible/invisible occluders, depth-selective feedback
page_view: p. 21 (PDF 22) — Figure 12, MT output for chopsticks with invisible occluders, depth 1 (A) and depth 2 (B)
page_view: p. 22 (PDF 23) — Figure 13, bipole boundary output for chopsticks with invisible occluders, before and after motion bias
page_view: p. 23 (PDF 24) — Figure 14, MT output for chopsticks with visible occluders, depth 1 (A) and depth 2 (B); text on the remaining chopstick mechanism
page_view: p. 24 (PDF 25) — text: visible-occluder mechanism; gelatinous ellipse section; satellite effect
page_view: p. 25 (PDF 26) — Figure 15, MT output for thick (A) and thin (B) ellipse; text on satellite depth capture
page_view: p. 26 (PDF 27) — Figure 16, ellipse with rotating and oscillating satellites
page_view: p. 27 (PDF 28) — Discussion: previous models of motion integration and segmentation
page_view: p. 28 (PDF 29) — Table 1, functional projections, properties and predictions, with footnote
page_view: p. 29 (PDF 30) — Discussion: Bayesian models; Model parameters, four changes from earlier versions
page_view: p. 30 (PDF 31) — Figure 17, lesion of MT-to-V1 feedback, with schematic; text on Level 3 and Level 5 thresholds
page_view: p. 31 (PDF 32) — Figure 18, lesion of MST feedback, with schematic
page_view: p. 32 (PDF 33) — Figure 19, lesion of V2-to-MT boundary selection, with schematic; prediction text
page_view: p. 33 (PDF 34) — Conclusions: form and motion interaction; predictions on V2-to-MT and laminar distribution
page_view: p. 34 (PDF 35) — Conclusions: MT-to-V1 feedback, motion-to-form distortion, timing
page_view: p. 35 (PDF 36) — Conclusions: timing and plaid adaptation; Acknowledgements
page_view: p. 36 (PDF 37) — Appendix A header, I. Motion system, equations A1 to A3, reversal potentials
page_view: p. 37 (PDF 38) — Level 1 input, Level 2 transient cells, equations A4 to A6, Level 2 parameters

## Segment check

Counted on PDF pp. 20-38: six displayed equations (A1 to A6, pp. 36-37); nine figures (Figures 11 to 19, one of them with an annotated schematic on each of pp. 30-32); one table (Table 1, p. 28); the printed headings listed above; the Level 2 parameter values on p. 37. Rendered pages 36, 37, 38 (equations and parameters) and 22, 24 (Figures 12 and 14). The text layer of the other pages was read in full.

Added: nothing missing from the equation, table, figure or heading lists.

Corrected:
- A1 row: the rectified output Y_n = [y_n]+ = max(y_n, 0) was missing; added (p. 36).
- Simulation 3: "no MT signal in D1" changed to "only a weak motion signal in D1", as the Figure 14 caption says ("select only a weak motion signal", with suppression in the middle of the display).

Checked and matching the page image: A2, A3, A4, A5, A6 (every term, sign and the sum over p in A4); A1 with its dynamics; reversal potentials E_excit = 1, E_inhib = -1, E_leak = 0; A_1 = 10, B_1 = 3, C_1 = 1, A_2 = 0.01, K_2 = 20; grid 60 x 60 and 2 x 8, 2 x 4 cell counts; Figure 12 (A rightward in D1, B leftward in D2); Figure 14 (weak D1, coherent vertical D2).

Page log: a line for every page from 20 to 38 (PDF 20 to PDF 38, printed 19 to 37). None missing.
