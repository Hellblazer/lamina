# SOVEREIGN, segment 4 of 6 (PDF pp. 58-76)

## Scope

PDF pages 58 to 76. The segment opens partway through Section 3.1 (Motivated Choice Experiment, heading on p. 56, outside this segment) and ends on p. 76, in the middle of the Appendix item A1 (Parvo processing). No bibliography page falls in this segment; the references begin after the appendix in a later segment. Bibliography pages: none.

This part does three things. It finishes the first simulation series (Section 3.1: learning two routes under hunger and thirst, Figures 22 to 26). It reports the two further simulation series, Section 3.2 (multiple reward sites, Figure 27) and Section 3.3 (shortest path, Figure 28). It then argues that the model explains three kinds of latent learning (Section 3.4), gives the General Discussion and Conclusions (Section 4), and opens the Appendix of model equations: the membrane equation, its shunting and additive forms, and the Parvo image-processing steps.

## Section headings on these pages

- Continuation of 3.1 Motivated Choice Experiment (pp. 58-63).
- 3.2 Multiple Reward Experiment, pp. 64-67.
- 3.3 Shortest Path Experiment, pp. 67-70.
- 3.4 Latent Learning, pp. 70-71.
- 4 General Discussion and Conclusions, pp. 71-72.
- Appendix. Model Equations, p. 73.
- A1. Parvo processing, pp. 73-76 (the item continues past p. 76).

## Content by section

Section 3.1, continuation (pp. 58-62). Figure 22 is referred to on p. 58 but is not on these pages. The text describes a training trial and a test trial in the corridor-and-plus maze. Magno signals, set by the animat's starting shift in the corridor, trigger a head turn at the choice point. The Triangle, Square and Star cues are categorised into the Visual Memory System, and plan chunks are sampled into the Motor Memory System. The hunger trial ends at food, the thirst trial at water. Figure 23 (p. 59) shows the second training trial, with a top-down mismatch that triggers an arousal burst and a rebound in the Gated Multipole module. Figure 24 (p. 60) is a simulation of the Working Memory and Gated Multipole fields after two inputs, the Triangle-Square chunk, are applied. Figure 25 (p. 61) shows the test trial under planned control. Section 3.1 then reports learned conditioned reinforcement (CR) and incentive motivation over eleven trials (p. 62): five Forward-Left-Forward trials under hunger, five Forward-Right-Forward trials under thirst, and one final hunger test. The text says the thirst CR rises only after trial 5 and that the exploratory drive acquires CR and incentive learning throughout. It concludes that the model can learn different routes to one goal under different motivational states.

Section 3.2, Multiple Reward Experiment (pp. 64-67). The animat visits two food or water sites and shuttles between them. In the first phase (Figure 27a and 27c-f, p. 65) the animat works under reactive control. After reward is removed, an ERG-triggered head turn brings the Star cue into view, and the Forward-Left and Triangle-Square chunks sample the Forward-Turnaround command (they do not read it out). Incentive signals from the Sensory-Drive Heterarchy raise running speed and attentional gain (p. 64). The chunks then sample the Forward2-Straight command, whose subscript 2 denotes an approach of twice the arm length (p. 64). In the second phase (Figure 27b, p. 66) the same sequence runs under planned control. Figure 27c and 27d give hunger CR and incentive curves over seven trials. Figure 27e and 27f give exploratory curves, which rise and then fall as hunger learning saturates. The text says the model learns to revisit goal locations and that an alternating pair of chunks eventually takes over the shuttling.

Section 3.3, Shortest Path Experiment (pp. 67-70). Three phases shown in Figure 28a to 28c. In the first, the animat explores at random, with high exploratory and hunger inputs, from a left-shifted start; it visits the triangle, square and star cues, then the triangle and plus cues, returns to the triangle, and receives food at the star (pp. 67-68). The exploratory chunks carry over to the hunger drive at reward. The second trial starts shifted right and produces an arousal-driven channel switch. In the third, the animat starts centred and the Triangle chunk reactivates the alternate Gated Multipole channel, so it turns right directly. The text says repeated experience amplifies the shortest-path chunk. Figure 28 panels are schematic route and chunk diagrams, not data.

Section 3.4, Latent Learning (pp. 70-71). The text names three Munn (1950) paradigms. Reward introduced after unrewarded training (Blodgett 1929; Tolman and Honzik 1930, with Reynolds 1945 failing to reproduce), exploration before maze learning (Haney 1931; Daub 1933; Buxton 1940), and cue learning under a different drive (Leeper 1935, with Hull 1933 and the negative studies Spence and Lippett 1946, Kendler 1946, 1947a, 1947b, Grice 1948, Walker 1948). The model accounts for the first two through the exploratory drive (ERG), which is inhibited by hunger and thirst and excites the Motor Approach and Orienting System. Learning to that drive is transferred to the consummatory drive only on reward. The third is accounted for by US inputs acting as sampling signals on the Drive Representation, which gives active chunks CR and incentive properties (equations (62) and (65)). The authors call the third paradigm weak, but also say it "has been experimentally demonstrated in a simple case" (p. 70).

Section 4, General Discussion and Conclusions (pp. 71-72). The authors list five strengths: end-to-end on-line vision, working memory of sequences, cognitive-emotional plan selection, no explicit spatial goal gradient (contrasted with Barto and Sutton 1981, Dayan 1987, Schmajuk 1990), compact list chunks, reliable single-trial learning of a maze when the goal is found during exploration, and the same sequence of events producing different responses when different drives are prepotent (p. 71). They state one weakness: all navigation is route-based. The model has no place-field, head-direction or theta mechanism (O'Keefe and Dostrovsky 1971; O'Keefe and Nadel 1978; Burgess et al. 1995), and p. 72 names entorhinal grid cells (Hafting et al. 2005) and two modelling efforts (Fuhs and Touretzky 2006; Gorchetchnikov and Grossberg 2007).

Appendix, Model Equations (p. 73). Neuron and population activities obey a membrane or shunting equation. The text derives a shunting form (eq. 2), its steady state (eq. 3) and an additive limit (eq. 4). Simulations were run in Matlab with Runge-Kutta 4th order, iteration to steady state, or direct evaluation at steady state. The text sets out notation: lower-case variables, upper-case constants and control signals, and superscripts for group (d = L or R).

A1, Parvo processing (pp. 73-76). The Visual Form and Motion System renders a 3D OpenGL scene in colour, then computes the Parvo form signal in eight steps. Step 1 captures a 384 x 288 RGB view. Step 2 forms a luminance Y channel (eq. 5). Step 3 segments the target by its unique grey value and requires at least 25 pixels. Step 4 applies a Laplacian-of-Gaussian edge filter (eq. 6-7). Step 5 centres the target. Step 6 applies a log-polar transform. Step 7 centres it again by scaling and rotating. Step 8 coarse-codes the result into a 12 x 16 Invariant Visual Target Map, with a Gaussian of sigma 12 sampled every 24 pixels. Page 74 covers the maze geometry (10,000-unit arms, DMAX = 21,000), the camera, the approach speeds and the slow-down rule. Page 75 covers the head-orienting control. Both are described in the parameter table below.

## Architecture and mechanisms

Visual Memory System Gated Multipole module (Figure 17) and Motor Memory System Gated Multipole module (Figure 18), used on pp. 58-68 for categorisation, plan chunk storage and channel selection. A top-down mismatch triggers an arousal burst that selects an alternate Visual Memory System Gated Multipole channel (p. 59; p. 68); the Figure 24 caption (p. 60) calls the event a rebound. Drive Representation module (pp. 61-62), fed by consummatory (hunger, thirst) and exploratory drive inputs, returning CR and incentive signals. Sensory-Drive Heterarchy module (pp. 62, 64, 66), which selects the motivational channel and gates Parvo gain and running speed. Spatial Attention module (p. 74, equation 30 normalisation; p. 75). Reactive Visual TPV module (p. 75). Approach GOP, which sets the approach speed (p. 74). Head-orienting control: a fast phase then a slow phase (p. 75). Motor List Working Memory module (p. 64). Gated Multipole rebound (p. 60, p. 68). Exploratory drive (ERG) as an endogenous, habituative input (pp. 70-71). Parvo form stream: colour render, luminance, segmentation, LoG edges, log-polar transform, coarse coding into the Invariant Visual Target Map, which is categorised by unsupervised Fuzzy ART for storage in the Visual Working Memory and Planning System (p. 75; the Fuzzy ART citation is not printed here).

## Equations

| Label as printed | What it defines | Transcription | Variables | PDF page |
|---|---|---|---|---|
| (1) | Membrane or shunting equation for a neuron or population | C_m dV/dt = -[V - E_leak] gamma_leak - [V - E_excit] gamma_excit(t) - [V - E_inhib] gamma_inhib(t) | V membrane potential; C_m capacitance; gamma_leak leakage conductance; gamma_excit, gamma_inhib time-varying conductances; E reversal potentials | 73 |
| (2) | Shunting form after reversal potentials are set | dV/dt = -AV + [B - V] gamma_excit(t) - [V + E] gamma_inhib(t) | A combined decay; B excitatory reversal; E inhibitory reversal (E_inhib = -E) | 73 |
| (3) | Steady-state response | V = (B gamma_excit - E gamma_inhib) / (A + gamma_excit + gamma_inhib) | as (2) | 73 |
| (4) | Additive approximation, valid when A >> gamma_excit and A >> gamma_inhib | dV/dt = -AV + B gamma_excit(t) - E gamma_inhib(t) | as (2) | 73 |
| (5) | Luminance Y from RGB | y(i,j) = (1/2) r(i,j) + (1/3) g(i,j) + (1/6) b(i,j) | r, g, b colour components at pixel (i,j) | 76 |
| (6) | Laplacian-of-Gaussian kernel, 3 x 3 | h(n1,n2) = (n1^2 + n2^2 - 2 sigma^2) h_g(n1,n2) / (2 pi sigma^6 sum_n1 sum_n2 h_g) | n1, n2 kernel indices 1 to 3; sigma | 76 |
| (7) | Gaussian term used in (6) | h_g(n1,n2) = exp(-(n1^2 + n2^2) / (2 sigma^2)) | sigma = 0.1 | 76 |

Equation (1) text reads "gamma_leak is the leakage conductance neuron"; the noun "conductance of the neuron" seems to be intended. The transcription above keeps the printed symbols.

## Parameters

| Symbol | Value | Units | PDF page | Used in |
|---|---|---|---|---|
| E_leak | 0 | none | 73 | reversal assignment for (1) |
| E_excit | B (unspecified) | none | 73 | (1), (2), (4) |
| E_inhib | -E (unspecified) | none | 73 | (1), (2), (4) |
| A | not given (leak term; "combined with other terms") | none | 73 | (2) to (4) |
| sigma (LoG) | 0.1 | none | 76 | (6), (7); edge filter, step 4 |
| LoG kernel size | 3 x 3 | pixels | 76 | step 4 |
| Y channel weights | 1/2, 1/3, 1/6 | none | 76 | (5), step 2 |
| Minimum target area | 25 | pixels | 76 | step 3 |
| Gaussian coarse-coding sigma | 12 | pixels | 76 | step 8 |
| Coarse-coding sample period | 24 | pixels | 76 | step 8 |
| Invariant Visual Target Map | 12 x 16 | pixels (height x width) | 76 | step 8 |
| Camera resolution | 384 x 288 | pixels | 74 | step 1; aspect ratio 4/3 |
| Horizontal field of view | 45 | degrees | 74 | camera |
| Vertical field of view | 37.5 | degrees | 74 | camera |
| Camera height (Z) | 500 | world units | 74 | camera |
| Maze arm length | 10,000 | world units | 74 | maze geometry |
| Wall height | 1,000 | world units | 74 | maze geometry |
| Corridor width | 1,000 | world units | 74 | maze geometry |
| DMAX | 21,000 | world units | 74 | normalisation of distance input to the Spatial Attention module (eq. 30) |
| Minimum approach step | 35 | world units | 74 | step size base |
| Step multipliers 3, 4, 5, 6 | 105, 140, 175, 210 | world units per step | 74 | very slow, slow, normal, motivated |
| Normal approach speed | 175 | world units per step | 74 | reactive and planned approach |
| Motivated approach speed | 210 | world units per step | 74 | Approach GOP with incentive input |
| Slow approach speed | 140 | world units per step | 75 | final slow-down level |
| DVM slow-down thresholds | 750 and 375 | world units (activity equivalents) | 74 to 75 | speed drops at 750, then again at 375 |
| Head-orienting baseline | 2.5 | degrees per step | 75 | head turn |
| Head-orienting multipliers | 2 (very slow, slow), 3 (normal), 6 (motivated), 1.5 (second phase) | none | 75 | 5, 7.5, 15 and 3.75 degrees per step |
| First head-orienting phase | 45 | degrees of head rotation | 75 | fast phase, to move target out of view |
| Trials per drive, Section 3.1 | 5 hunger, 5 thirst, 1 test (11 total) | trials | 62, 64 | Figure 26 |
| Forward2 approach | twice arm length | none | 64 | Forward2-Straight command |

Parameter count: 30 rows, counting the three-value Y weights and the four-value step multipliers as one row each.

## Figures and tables

Figure 23 (p. 59): (a) perspective views during the second training trial; (b) short-term memory ellipses for the chunks stored in the Visual and Motor Memory System during exploratory learning (caption). Schematic with a sketch of the maze views.
Figure 24 (p. 60): simulation. Working Memory and Gated Multipole fields (z_ij, u_ij, q_ij, v_ij, p_ij, w2, w1, DR, input y) after the Triangle-Square chunk is applied, showing winner-take-all and top-down readout. The caption describes a rebound after a top-down mismatch.
Figure 25 (p. 61): perspective views and chunk ellipses for the test trial under planned control. Schematic.
Figure 26 (pp. 63-64): simulation. Six panels (a) to (f), each with three rows (sensory, motor, total) over eleven trials: CR to hunger, thirst and exploratory drives, and incentive motivation from the exploratory, hunger and thirst channels. The caption panel (f) reads "vision"; the text uses "sensory" for the same quantity.
Figure 27 (pp. 65-66): simulation. Panels (a) and (b) are maze route and chunk schematics for reactive and planned multiple-reward shuttling. Panels (c) to (f) are plots over seven trials of hunger and exploratory CR and incentive motivation.
Figure 28 (pp. 69-70): simulation-based diagrams. Panels (a), (b), (c) show chunk ellipses and routes for the three shortest-path phases. Schematic, not plotted data.

## Simulations

Three series on these pages. Section 3.1 (pp. 58-62, Figures 23-26): two training trials and a test trial, then eleven trials of learning under hunger and thirst drives. Protocol: animat starts shifted left or right, or centred, with drive inputs set per trial. Reported: CR and incentive curves over trials 1 to 11; exploratory CR is low for the first five trials and rises rapidly after trial 5; hunger incentive motivation is large at first and decreases later as thirst learning proceeds (p. 62). Section 3.2 (pp. 64-67, Figure 27): reactive and planned shuttling between two reward sites under a constant hunger drive. Reported: CR and incentive over seven trials. Section 3.3 (pp. 67-70, Figure 28): three phases of exploration from varying starts, ending with a direct alternate-channel read-out for the shortest path. Reported as diagrams only. Parameter changes between series: starting shift, drive inputs, and reward removal (p. 64, p. 66). The text does not give numeric results for Figure 28 beyond the diagrams.

## Claims, predictions, limits

The authors claim the model learns different routes to one goal under different motivational states (p. 62), revisits goal locations under a constant drive (p. 67), selects shortest paths through repeated experience (p. 70), and explains two of three latent-learning paradigms (p. 71). They call the third paradigm weak. They state the model is route-based, lacks spatial navigation (p. 71), and that the detailed circuits will be modified. The discussion asserts single-trial learning is reliable when the goal is found during exploration (p. 71). The text also says "no explicit spatial goal gradient" is needed (p. 71). The simulation results are presented as qualitative trial curves, with no fit to data on these pages.

## Relations

The text builds on Grossberg (1973) for the membrane equation, Hodgkin (1964) for the same form, Schalkoff (1989) for the Laplacian-of-Gaussian filter, and VIEWNET, Bradski and Grossberg (1993), for the Parvo view-processing steps. It contrasts with Barto and Sutton (1981), Dayan (1987) and Schmajuk (1990), which use an explicit spatial goal gradient. Latent-learning evidence is cited from Munn (1950), Blodgett (1929), Tolman and Honzik (1930), Reynolds (1945), Haney (1931), Daub (1933), Buxton (1940), Leeper (1935), Hull (1933), Spence and Lippett (1946), Kendler (1946, 1947a, 1947b), Grice (1948) and Walker (1948). Place-cell and grid-cell background is cited to O'Keefe and Dostrovsky (1971), O'Keefe and Nadel (1978), Burgess et al. (1995), Hafting et al. (2005), Fuhs and Touretzky (2006) and Gorchetchnikov and Grossberg (2007).

## Forward and backward references

Earlier parts defining symbols used here, as printed in full_text: Section 2.6.5 (Gated Multipoles, dynamics of Masking Field and Working Memory modules, Figures 17 and 18) is the source of the Gated Multipole mechanism. Section A4.5 (Gated multipoles) and A4.6 (Winner-take-all) appear in full_text. Section 2.3.6 and Figure 15d define the DVM distance field used for slow-down on p. 74. Figure 5 defines the Visual Form and Motion System, the Spatial Attention module and the Reactive Visual TPV module. Figure 10 defines the Motor Approach and Orienting System. Figure 20b defines the alternate-channel selection used on p. 68. Figure 22 (p. 57, not in this segment) is the first figure of Section 3.1. Equations (30), (62)-(65), (67)-(69) and (104) are cited but are not on these pages; locate them in the other segments of full_text. Section A5, the exploratory drive, is cited on pp. 58 and 62 but no heading "A5" matched in full_text on a narrow search.

Later parts: the Section 4 conclusions depend on the Section 3 results (the route-based claim) and on the Section A1 Parvo steps, which are continued on p. 76 and in the next segment. Section 3.4's latent-learning account depends on the exploratory drive mechanism, which is developed in Section A5.

## Page log

page_view: p. 58 — end of Section 3.1 narrative: Figure 22 summary text of the first hunger-and-triangle training trial and test trial; no figure on the page.
page_view: p. 59 — Figure 23 (a) perspective views and (b) short-term memory ellipses; text for training trial 2 (thirst).
page_view: p. 60 — Figure 24, Working Memory and Gated Multipole field plots, with caption.
page_view: p. 61 — Figure 25 (a) and (b) with caption; text on the test trial and start of the CR series.
page_view: p. 62 — text only; learned CR and incentive over eleven trials, hunger and thirst, exploratory input.
page_view: p. 63 — Figure 26 panels (a) to (f), plots with no caption (caption on p. 64).
page_view: p. 64 — Figure 26 caption; Section 3.2 heading and start of text on multiple reward sites.
page_view: p. 65 — Figure 27 (a) and (b) route schematics with chunk ellipses; (c) to (f) trial plots.
page_view: p. 66 — Figure 27 caption; Section 3.2 phase 2 text.
page_view: p. 67 — text only; end of Section 3.2 and start of Section 3.3 (shortest path) trial 1.
page_view: p. 68 — text only; shortest path trial 2 and the planned direct channel in trial 3.
page_view: p. 69 — Figure 28 (a) and (b) with partial caption; Section 3.3 on the figure page.
page_view: p. 70 — Figure 28 (c) caption tail; Section 3.4 Latent Learning text.
page_view: p. 71 — text only; the three latent-learning mechanisms and Section 4 General Discussion.
page_view: p. 72 — text only; end of the Section 4 discussion, the spatial navigation sentences and citations. Otherwise blank.
page_view: p. 73 — Appendix Model Equations; equations (1) to (4) and notation text; A1 heading.
page_view: p. 74 — text only; A1 maze geometry and camera parameters, approach speeds.
page_view: p. 75 — text only; head-orienting control and the start of the Parvo steps.
page_view: p. 76 — equations (5) to (7) and Parvo steps 3 to 8.

## Printed oddities (recorded, not corrected)

Figure 26 caption panel (f) says "vision" where the other panels say "sensory". The equation (1) sentence on p. 73 has a missing word, "leakage conductance neuron". Figure 27 caption (a) ends with an incomplete clause. The paper says "the animate receives a water reward" (p. 62); it means "animat".

## Segment check

Counted: equations (1) to (7) on pp. 73 and 76, all rows present; no equation on these pages is missing. Equations (30), (62)-(65), (67)-(69) and (104) are cited only. Parameter table: 30 rows, none missing from the text layer of pp. 74-75. Figures 22 (referred to on p. 58 only), 23 to 28 are all identified; no figure is missing. Printed section headings on the segment: 3.1 continuation, 3.2, 3.3, 3.4, 4, Appendix, A1, all present.

Checked against page images: equations (1) to (7) (pp. 73, 76), Figure 23 caption (p. 59), Figure 27 caption (p. 66). Checked against the text layer only: parameter rows, Figure 26 caption, the section descriptions. Page log: every page 58 to 76 has a line.

Corrected (old to new):
- Figure 23 (b): "short-term memory ellipses for the hunger and thirst routes" to "ellipses for the chunks stored during exploratory learning" (caption, p. 59).
- Section 3.2: "the learned chunks read out a Forward-Turnaround command" to "Forward-Left and Triangle-Square chunks sample the Forward-Turnaround command" (p. 64; the text says sample).
- Simulations, Section 3.1: "exploratory CR and incentive rise after trial 5 and fall as hunger learning saturates" to exploratory CR low for trials 1 to 5 then rising, and hunger incentive falling as thirst learning proceeds (pp. 62-63). The fall-as-hunger-saturates pattern belongs to Section 3.2 (p. 67).
- Section 4 strengths: the note listed three of the five strengths; added the single-trial learning strength and the drive-dependent response strength (p. 71).

Verified on the p. 65 image: Figure 27c to 27f plot seven trials, and the exploratory CR peaks at trial 4. Section 3.4 (p. 70) corrected as above; the heading position on p. 56 was checked on the page 56 text.
