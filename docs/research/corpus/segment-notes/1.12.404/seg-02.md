# 1.12.404 segment 2 of 4: PDF pages 17-32

## Scope

PDF pages 17 to 32 of 63. The printed folio matches the PDF page number on every page of this segment. Sections on these pages: 3.2 "Model simulations of the immediate serial recall task" (PDF p. 21), 3.3 "Microstimulation in saccade tasks" (PDF p. 26). PDF pages 17 to 20 hold Figures 6 to 9 as figure panels and captions; their text is on p. 16 (outside this segment). Pages 56 to 63 are references and are outside this segment; no bibliography page falls in 17 to 32.

This part of the paper shows the model's cell traces for the four benchmark oculomotor tasks (Figs 6 to 9), works through the immediate serial recall (ISR) task with a repeated spatial position (Figs 10 and 11), and then simulates two sets of SEF microstimulation experiments: the order effect in Histed and Miller (2006) (Figs 12 to 14) and the latency effect in Yang, Heinen and Missal (2008) (Fig 16), with the Histed and Miller latency null (Fig 15). Its argument is that SEF microstimulation changes the potency of plans in competition, not their storage or their motor timing, and that the Histed and Miller and Yang et al. results agree once the timing of stimulation relative to fixation offset is taken into account.

## Content by section

Figures 6 to 9 (PDF pp. 17 to 20, the four basic oculomotor tasks, after Hikosaka, Sakamoto and Usui 1989 as named on p. 16). Each figure has cortical traces in the left column and subcortical traces in the right column over 0 to 2000 ms, with rows for LIP, PPC area 7a, PFC WM, SEF, FEF and SC cells. Fig 6 is the gap 0 (saccade) task; the nigrocollicular gate opens only after fixation-related SNr activity stops, at about 600 ms. Fig 7 is the overlap task; the target is visible before fixation offset, and the saccade follows at about 1100 to 1150 ms once LIP fixation activity falls. Fig 8 is the delayed saccade task; the SEF direction cell is active and the FEF plan cell fires near 1750 ms, after fixation offset at about 1500 ms. Fig 9 is the gap 500 task; the saccade is reactive at about 1050 ms with almost no FEF plan or output activity. All four are simulations of the model. Stimulus timings are drawn in the top bars of each figure (F, T, E rows).

Section 3.2, Immediate serial recall (PDF pp. 21 to 25). The task has three phases: a fixation cue that the model saccades to and then holds, a sequence of cues at spatial positions presented while fixation is held, and removal of the fixation point, which acts as the go signal. The text walks through the states of Fig 10 (panels A to F, PDF p. 23): fixation excites LIP and opens the collicular gate, then the fixation cue is excluded from WM by weights between area 7a and PFC; the position-rank cues instated in WM form an activity gradient; on fixation removal the rehearsal gate R opens, SEF picks the most active WM representation, deletes it from WM, excites FEF and SC; the cycle repeats until WM is empty. Fig 11 (PDF p. 25, panels A to I) gives the traces for the sequence A-B-A-C, where the same position A is cued at ordinal positions 1 and 3. The traces show the WM gradient (M_ir) for A1, B2, A3, C4, and the SEF selection, SEF output, FEF output and SC bursts in the same order. The authors state the double peaks in LIP, FEF, SNr and SC arise because these areas are retinotopic and the map W^R transforms the target into the new gaze-centred position.

Section 3.3, Microstimulation in saccade tasks (PDF pp. 26 to 32). Histed and Miller (2006) protocol as printed: six adjacent cue pairs, a fixation of 500 ms before the first cue, a cue onset asynchrony (SOA) from 0 to 200 ms, and microstimulation over the first 900 ms of a 1000 ms delay. Fig 12 (p. 27) shows three sites with data (A) and model fits (B); the model shifts the microstimulation curves to the left, by an amount the authors say is proportional to the distance between the electrode and the cortical representation of the targets. Fig 13 (p. 29) shows control and microstimulation trials: microstimulation drives SEF selection and output cells and depletes habituative gates Z^D_ir, so a weaker WM representation is selected first. The authors predict that a longer delay between microstimulation offset and fixation offset, which the text calls the "recall now" cue, could improve ordering, once habituated SEF synapses recover (p. 28). Fig 14 (p. 30) shows the convergence effect: panel A is Histed and Miller data, panel B the model, and panel C the two-dimensional Gaussian kernel of microstimulation placed at the convergence zone; the authors say saccade trajectories climb this Gaussian. Fig 15 (p. 31): Histed and Miller found no change in saccade accuracy, peak velocity or latency; panel A shows latency only. The model's latency distributions are also unchanged (panel B, histograms between about 250 and 450 ms on a 100 to 500 ms axis). Fig 16 (p. 32): the Yang et al. (2008) gap 0 task, with monkeys holding fixation for 500 ms and a target appearing left or right. Microstimulation runs in one of two 100 ms windows, one starting 25 ms before target onset (early) and one starting 75 ms after target onset (late). Panels A to C are data and D to F are model traces, in three sites: late stimulation delays ipsiversive saccades (A, D), late delays all saccades (B, E), early facilitates contraversive saccades (C, F). The authors' account: stimulation consistent with FEF plans strengthens them and speeds the gate; stimulation inconsistent with the planned saccade slows the plan through FEF competition.

## Architecture and mechanisms

Stages used on these pages and where they appear: PPC area 7a onset cells P^X, P^I, P^Y (p. 21, Fig 10C); SPL counting cells P^C_r with rank preference 1 to 4 (p. 21, Fig 11C); LIP fixation and movement cells P^L (pp. 17 to 20, p. 21); PFC item-order-rank WM M_ir and the rank-sensitive gradient (p. 21, Fig 11D); SEF selection cells S^X_ir and S^Y_ir in a winner-take-all network, with recurrent inhibition, and SEF output cells S^O_i (pp. 21 to 22, Fig 11E,F); FEF plan F^P and output F^O cells, plus post-saccadic F^X cells (pp. 22 to 24); SC fixation and burst cells C_F, C_T (Figs 6 to 9). Three basal ganglia loops gate flows (Fig 10 BG panels): the WM loop with gate R, the FEF loop, and the collicular loop (p. 22). Within the collicular loop, direct pathway MSPNs G^D and indirect pathway MSPNs G^I act on SNr G^N (p. 23, Fig 10A; the SNr G^N trace is Fig 11H, p. 25). The habituative gate Z^D_ir and its depletion by microstimulation (pp. 28 to 29, Fig 13). Microstimulation is represented by a two-dimensional Gaussian kernel (p. 30 cites Section 4.8, Equation 26; see below). These pages do not say it enters the SEF cells as a shunted excitatory term.

## Equations

No numbered or displayed equation appears on PDF pp. 17 to 32. The table has no rows for this segment. The text does cite Equation 26 on p. 30 (Section 4.8) as the Gaussian kernel of microstimulation; that equation is on a later page and is not transcribed here. Notation in the figures and text (P, S, F, G, M, C with subscripts i, r, ir) is used without equations on these pages.

| label as printed | what it defines | transcribed | variables | PDF page |
|---|---|---|---|---|
| (none on these pages) | | | | |

## Parameters

No constant is given a numerical value on PDF pp. 17 to 32. The only numbers in the text are the experiment parameters of the cited studies and the simulated timings read from the figures: fixation 500 ms and delay 1000 ms and microstimulation 900 ms (Histed and Miller, p. 26); SOA 0 to 200 ms (p. 26); microstimulation windows of 100 ms starting 25 ms before and 75 ms after target onset (Yang et al., p. 31). No parameter table is on these pages.

## Figures and tables

- Fig 6, p. 17: gap 0 (saccade) task, cortical and subcortical cell traces; simulation.
- Fig 7, p. 18: overlap task traces; simulation.
- Fig 8, p. 19: delayed saccade task traces; simulation.
- Fig 9, p. 20: gap 500 task traces; simulation.
- Fig 10, p. 23: schematic of the model states A to F during ISR (BG, PPC, LIP, PFC, SEF, FEF, SC); schematic.
- Fig 11, p. 25: traces A to I for the A-B-A-C ISR sequence; simulation.
- Fig 12, p. 27: fraction of first saccades to the more ipsilateral target against SOA, three sites; A is data (Histed and Miller 2006), B is model; data and simulation.
- Fig 13, p. 29: control and microstimulation traces for Histed and Miller task; simulation.
- Fig 14, p. 30: saccade trajectories and convergence; A is data, B is model, C is the model Gaussian; data, simulation and schematic.
- Fig 15, p. 31: latency histograms for Histed and Miller; A is data, B is model; data and simulation.
- Fig 16, p. 32: latency and trajectories for Yang et al. three sites, data (A to C) and model (D to F); data and simulation.

## Simulations

1. Four oculomotor tasks (Figs 6 to 9, pp. 17 to 20): gap 0, overlap, delayed saccade, gap 500. Inputs: fixation and target timings as drawn in the top bars. Reported: the saccade time and which cells are active; latency values are not printed on these pages.
2. ISR task with the sequence A-B-A-C (Figs 10, 11, pp. 23, 25). Inputs: a fixation cue, four cues with spatial positions (A, B, A, C), fixation removal as the go signal. Reported: WM gradient and sequential SEF selection and saccade bursts; the A at ordinal 1 and 3 are both stored.
3. Histed and Miller microstimulation (Figs 12, 13, p. 27, 29). Inputs: six cue pairs, SOA 0 to 200 ms, stimulation for the first 900 ms of a 1000 ms delay, a Gaussian of microstimulation at one site. Parameter change: stimulation applied at three sites with different distances. Reported: the shift of the psychometric curves to the left, larger at sites closer to the representations.
4. Convergence (Fig 14, p. 30). Same inputs as 3, all six cue pairs, one site. Reported: the first saccade lands on the target farthest from the site and the second on the remaining target, so trajectories climb the Gaussian.
5. Histed and Miller latency (Fig 15B, p. 31). Control and microstimulation trials. Reported: latency histograms that overlap, with a peak near 275 to 300 ms.
6. Yang et al. latency (Fig 16D to F, p. 32). Gap 0 task with 100 ms microstimulation windows, three sites. Inputs: early (25 ms before target) and late (75 ms after) windows, ipsiversive and contraversive targets. Reported: late stimulation delays saccades (ipsi, or all), early stimulation facilitates contraversive saccades.

## Claims, predictions, limits

Stated by the authors on these pages:

- A localist Item-and-Order WM cannot store one item at two list positions; the position-rank representation can (p. 16).
- Microstimulation changes the potency of competition in SEF, not the storage of order in WM (p. 28).
- Prediction: a longer gap between microstimulation offset and fixation offset (the "recall now" cue) could improve ordering if habituation recovers (p. 28).
- Simulation result: in the model the magnitude of the order shift is proportional to the distance between the stimulating electrode and the cortical representations of targets (p. 27).
- Latency change under microstimulation comes from its timing near fixation offset (p. 31); the authors say this reconciles the Histed and Miller null with the Yang et al. effect (p. 32).
- Limit (implicit): the convergence and latency fits are made to plotted data, and the text gives no fit statistics on these pages.

## Relations

Builds on the Item-and-Order WM of Grossberg (1978a, 1978b) and on the basal ganglia loops of TELOS (Brown, Bullock and Grossberg, 2004), as cited in the introduction (before p. 17) and in the full text. Page 21 does not cite them. Uses data from Histed and Miller (2006), Yang, Heinen and Missal (2008), Averbeck et al. (2002) for the WM gradient, Bruce and Goldberg (1985) for FEF presaccadic cells, Hanes, Thompson and Schall (1995) and Isoda and Tanji (2003) for SEF response durations, and Goldberg and Bushnell (1981) for SEF and FEF visual latency (pp. 21 to 31).
## Forward and backward references

- Equation 26 (Gaussian microstimulation kernel): cited on p. 30 as Section 4.8. It is in full_text at the line that reads "with standard deviation sigma = 3" and "Equation 26", where microstimulation strength falls off as a Gaussian of distance from site i0 on a 9 by 9 grid.
- Equations 18, 20, 22, 24 (SEF cells excited by microstimulation) and 33 to 38 (BG loops, gate R) are not cited on pp. 17 to 32 (the only equation number on those pages is Equation 26, p. 30) and are defined in full_text. The gate R equation is Equation 38 and the BG weights are Equations 34 and 35 (full_text, BG section 4.12).
- Figure 2 (counting cells and item representations, cited on p. 21 as "recall Figure 2") and Figure 4 (three BG loops, cited on p. 22 and in Fig 10) are defined in full_text, not on these pages.
- Later parts are said to depend on this segment: the basal ganglia gating (Section 4.12) and the microstimulation kernel (Section 4.8) are referred back to from here.

## Page log

page_view: p. 17 — Fig 6, gap 0 traces, cortical and subcortical panels with F, T, E bars
page_view: p. 18 — Fig 7, overlap traces
page_view: p. 19 — Fig 8, delayed saccade traces
page_view: p. 20 — Fig 9, gap 500 traces
page_view: p. 21 — section 3.2 text, ISR task start
page_view: p. 22 — section 3.2 text, ISR steps and Fig 10 caption
page_view: p. 23 — Fig 10 schematic, panels A to F
page_view: p. 24 — section 3.2 text, Fig 11 traces
page_view: p. 25 — Fig 11 traces, panels A to I, A-B-A-C sequence
page_view: p. 26 — Fig 11 caption, section 3.3 start, Histed and Miller protocol
page_view: p. 27 — Fig 12, psychometric curves, data and model
page_view: p. 28 — text on habituation and recall-now prediction, no figure
page_view: p. 29 — Fig 13 control and microstimulation traces
page_view: p. 30 — Fig 14 trajectories, data, model, Gaussian kernel
page_view: p. 31 — Fig 15 latency histograms, A data, B model, and Yang et al. text
page_view: p. 32 — Fig 16, Yang et al. latency traces, data and model, and text

## Segment check

Counted on PDF pp. 17 to 32: 0 numbered or displayed equations (text layer and page images of all 16 pages checked; the only equation reference is Equation 26, cited on p. 30 and defined on a later page), 0 parameter tables, 11 figures (Figs 6 to 16, all in the note), and 2 printed section headings (3.2 on p. 21, 3.3 on p. 26, both in the note). Nothing was added to the note.

Page log: lines for pp. 17 to 32 are all present. Each page was rendered and viewed as an image; no page was added.

Checked against the page images, 24 items:
- Parameters (4): fixation 500 ms, 1000 ms delay with 900 ms stimulation, and SOA 0 to 200 ms (p. 26); Yang et al. windows of 100 ms starting 25 ms before and 75 ms after target onset (p. 31). All match.
- Figures and simulations (9): Fig 6 gate opening near 600 ms; Fig 7 saccade at 1100 to 1150 ms; Fig 8 fixation offset near 1500 ms and FEF plan near 1750 ms; Fig 9 saccade near 1050 ms; Fig 10 panels A to F; Fig 11 traces and the A1, B2, A3, C4 labels; Fig 12 three sites with A data and B model; Fig 14 panels A to C; Fig 16 panels A to F and the early and late assignments. All match apart from the corrections below.
- Text (11 pages: pp. 21 to 24, 26 to 28, 30 to 31): the fixation cue and gate sequence, the Histed and Miller protocol, the habituation and recall-now passage, and the Yang et al. timing. All match apart from the corrections below.
- Equations: the brief asks for eight equation rows. The segment has none, so none were checked.

Corrections (old to new):
1. Figs 6 to 9 description: "captions only" to "figure panels and captions".
2. Section 3.3, p. 28 prediction, and the Claims bullet: the "recall now" cue is fixation offset, not a separate cue. Old: "between stimulation offset and the 'recall now' cue". New: "between microstimulation offset and fixation offset, which the text calls the 'recall now' cue".
3. Fig 15: panel A shows latency only, not accuracy or peak velocity. Old: "found no change in saccade accuracy, peak velocity or latency (panel A)". New: "...or latency; panel A shows latency only".
4. Fig 15 panel B: the axis runs 100 to 500 ms and the data sit between about 250 and 450 ms. Old: "histograms from about 250 to 500 ms". New: "histograms between about 250 and 450 ms on a 100 to 500 ms axis".
5. Architecture: the wording "Microstimulation is a shunted excitatory term in SEF cells" was replaced by the Gaussian kernel wording (Section 4.8, Equation 26). That replacement overstated the scope. Within pp. 17 to 32 no shunted term is stated, so the note's sentence on these pages holds. But the paper does describe microstimulation as a shunted excitatory term whose values follow a Gaussian over the site (PDF p. 10, and PDF p. 44 for the source of excitation, both outside this segment). The shunted-term description is restored to the scope of the paper, not this segment.
