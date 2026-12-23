# Segment 2 of 6, tumbler 1.12.400: SOVEREIGN (Gnadt and Grossberg 2007), pp. 20 to 38

## Scope

PDF pages 20 to 38 of 109 (printed pages 20 to 38). Pages 105 to 109 are the reference list and are outside this segment.

Printed headings on these pages: 2.5 Motor Approach and Orienting System (p. 24); 2.5.1 Sensory-Motor NET Movement (p. 31); 2.5.2 Motor DV System (p. 37). The first two pages (20 to 23) continue a subsection whose heading is on p. 19, outside this segment; the text there is the Motion Left/Right Decision and Spatial Attention material, with Figures 8 and 9.

This part of the document describes how the animat's motor system turns visual target and motion signals into movement. It sets out the Spatial Attention competition that chooses between approaching a visual target (Parvo) and turning away under peripheral motion (Magno). It then gives the Motor Approach and Orienting System: the difference-vector computation, the NET displacement estimate built from visual, vestibular and motor-copy signals, and the Motor DV control hierarchy that orders reactive and planned head-orienting and body-approach commands. It ends with a worked maze trial (triangle cue, then square cue, then reward) that is illustrated by the simulations in Figures 11 and 13.

## Content by section

Pp. 20 to 21 (Figure 8, subsection continuation). Figure 8 shows the Motion Left/Right Decision module on two approach frames. Panel (a): left score dL = 28, right score dR = 34, animat shifted right. Panel (b): dL = 35, dR = 14, animat shifted left. The Spatial Attention module is described as a two-layer feedforward winner-take-all network that chooses among Left Magno, Parvo and Right Magno. Parvo is time-averaged (Section A3, eq. 27) and scaled by an incentive gain (eq. 29). Parvo amplitude is inversely proportional to distance, computed by Reactive Visual TPV (eq. 30). Motion signals are time-averaged (eqs. 26, 28). A second-stage winner is chosen (eqs. 31 to 33), each output is thresholded (eqs. 34 to 36), and the result drives an heuristic motor plant (Section A3). Random ERG signals can trigger orienting or approach when no output is consistently strong. Head-orienting and approach movements are said to alternate and accumulate sequences of approach-orient commands.

Pp. 22 to 23 (Figure 9). Figure 9 plots the Spatial Attention competition (Left, Parvo, Right) and the Head-Orienting output against the Body Approach Step. Panel (a): animat starts shifted right; the Right signal wins under nominal Parvo gain and the head orients right near step 49 to 51. Panel (b): animat on the left side (caption, p. 23; the body text on p. 21 says the animat approaches along the corridor centreline) with motivational feedback raising Parvo gain and approach speed; the Parvo signal wins and the animat continues. The text names the speed-sensitive threshold as 2 in (a), but the plotted Threshold line sits at 1 in both panels. The caption of (b) says motivational feedback reduces the Head-Orienting threshold; the plot does not show a change. Both are reported as printed. The summary paragraph on p. 23 gives the full processing order when navigation begins: form processed by Figure-Ground Separation, Reactive Visual TPV converts head-centred to body-centred coordinates, Fuzzy ART categorises the target, the Spatial Attention competition selects a focus, and a movement gate enables either approach (Reactive Visual TPV Storage) or head orienting (Head-Orienting Movement module). The Fuzzy ART match-mismatch-reset cycle uses complement coding (Section A1.2, eq. 11) and runs as the animat turns away from targets.

P. 24 to 26 (2.5, Figure 10). Figure 10 is the flow diagram of the Motor Approach and Orienting System: Reactive Visual TPV, Reactive Visual TPV Storage, Motivated WHAT and WHERE Decisions, NET_S, NET_C, NET_MV, S-MV Mismatch, NET, Reactive DV, Planned DV, Tonic, Top-down Readout Mismatch, and the Orienting GO_P signal. Target position comes either from Reactive Visual TPV (body-centred distance and angle) or from learned top-down signals of the Motivated decisions. NET is an approximate measure of head-orienting and body displacement (Section A10, eqs. 120, 121). The Reactive DV is the difference between NET and Stored TPV through learned weights (Section A9, eq. 89). The Planned DV is driven by top-down commands with NET subtracted (Section A8, eqs. 78, 79). NET_S is Reactive Visual TPV Storage minus Reactive Visual TPV (Section A10, eq. 117). NET_MV is vestibular and proprioceptive integration (Section A10, eq. 109). S-MV Mismatch is a slow VAM-learned correction (Section A10, eqs. 110, 115). The Top-down Readout Mismatch releases a control signal that switches the top-down choice when NET and the learned command disagree, for example when a strong motion signal interrupts a planned response. Four adaptive sites are summarised on p. 26: fast VAM learning from Reactive Visual TPV to NET_S; slow continuous learning from NET_MV to S-MV Mismatch; fast learning from NET to Reactive DV while vision is on; top-down learning from Motivated decisions to Planned DV after new plan items are stored. The trial description on pp. 26 to 31 walks through the triangle cue (reactive approach, head turn left, learned Forward-Left), the square cue (approach, reward), and the Triangle-Square and Forward chunks learning under hunger drive.

Figure 11 (pp. 27 to 29) gives five panels of the Motor Approach and Orienting System response: (a) reactive orienting, (b) reactive approach after facing the cue, (c) head turn away during approach under motion, (d) planned approach after top-down readout, (e) planned orienting after the planned approach. The caption on p. 29 lists (a) to (e). The text on p. 30 cites a panel 11f for the planned head turn to the left; no such panel is printed on these pages.

Pp. 31 to 33 (2.5.1, Figure 12). Sensory-Motor NET Movement is described as a variant of the DIRECT arm-reaching model (Bullock, Grossberg and Guenther, 1993), also adapted as DIVA speech control (Guenther, 1995). Vectors are fast differential equations approximated algebraically. Figure 12 has the modules Reactive Visual TPV (x), Reactive Visual TPV Storage (y), NET_S (z), S-MV Mismatch (s), NET_C (v), NET (t), M-V Mismatch (u), NET_MV (r), PPV_V (p), PPV_M (q), with inputs Vestibular Feedback (F), Motor Copy (C), a Reset burst, and the Approach GO_P gate and GO_M gate. The M-V Mismatch uses VAM learning on continuously (Section A10, eqs. 106, 107). NET_MV is driven mainly by PPV_M, with a compensatory term when vestibular and motor signals differ. Angular integration resets at attentional shift; distance and angle integration reset at volitional onset.

Pp. 34 to 36 (Figure 13). Figure 13 shows five distance-field panels of the Sensory-Motor NET Movement module: (a) after storing a Reactive Visual TPV, with w1 and w3 updated; (b) NET computed from vision and proprioception; (c) gain of vestibular and proprioceptive integrators calibrated by w1; (d) NET computed from vision with NET_MV calibrated by w2; (e) NET computed without vision, using calibrated vestibular and proprioceptive feedback.

Pp. 37 to 38 (2.5.2, Figures 14 and 15). The Motor DV System has four modules: Reactive DV (v), Reactive DVC (t), Planned DV (u), Planned DVC (s). The four direct and four competitive connections are described in the text. The angle field of Reactive DV inhibits the distance field of Reactive DVC, so orienting precedes reactive approach. The angle field of Reactive DV also inhibits the distance field of Planned DVC. The distance field of Planned DV inhibits the angle field of Planned DVC. Both Planned DVC fields inhibit both Reactive DVC fields, so a planned command overrides a reactive one. Figure 15 gives four pathway schematics: (a) Reactive Orienting System (Parvo and Magno input, Head-Orienting Movement module burst, gated by GO_P, outflow DVM); (b) Reactive Approach System (Parvo DVC, DVS via innate coordinate transform; Approach GO_P takes the phasic "target object nearby" and "incentive motivation speed" inputs and drives the ERG output); (c) Planned Orienting System; (d) Planned Approach System.

## Architecture and mechanisms

Stages and mechanisms introduced or used on these pages, with pages:
- Spatial Attention competition: two-layer feedforward winner-take-all on Left Magno, Parvo, Right Magno (p. 21).
- Motion Left/Right Decision module: directional transient cells in left and right hemifields, net scores dL and dR (p. 20).
- Head-Orienting Movement module: fed by Magno peripheral motion, can override approach (pp. 21, 23, 29, 30).
- Reactive Visual TPV and Reactive Visual TPV Storage, with the Approach or Orienting GO_P gate on the storage update (pp. 25, 32).
- NET_S, NET_C, NET_MV, S-MV Mismatch, NET, and M-V Mismatch with PPV_V and PPV_M (pp. 24 to 25, 33).
- Motivated WHAT and WHERE Decisions, Planned DV, Top-down Readout Mismatch, and Tonic (p. 24 to 26).
- Reactive DV and Planned DV, and their DVC control stages (pp. 37 to 38).
- Motor outflow DVS and DVM, with the GO_P (volitional) and GO_M (motor) gates and an ERG that can release exploratory movement (pp. 21, 27 to 28, 38). The ERG is not expanded on pp. 20 to 38; the text calls it "random signals from the ERG" (p. 21).
- Fuzzy ART Classifier with complement coding and match-mismatch-reset (p. 23).
- Drive Representation incentive signal added to the Parvo gain (pp. 21, 30, 31).
- Sensory-Drive Heterarchy reinforcement, mentioned as feeding the Spatial Attention module (p. 23, see Figure 17).

## Equations

No numbered or displayed equation is printed on pp. 20 to 38. The pages cite equations only by number (Section A1.2 eq. 11; Section A3 eqs. 26 to 36; Section A8 eqs. 78, 79; Section A9 eqs. 89, 92, 94, 95, 96, 101, 103; Section A10 eqs. 106, 107, 109, 110, 115 to 118, 120, 121). The equations themselves are in the appendix, pp. 40 onward, outside this segment. The equation table therefore has zero rows. The cited equations are listed under Forward and backward references, not transcribed here.

## Parameters

- Speed-sensitive threshold, value 2, "in this case". Text p. 21 and Figure 9a caption (p. 23). Used in the head-orienting decision; compared with the orienting decision signal.
- Head-Orienting threshold line, value 1, as drawn in Figure 9a and 9b (p. 22). Used as the plotted threshold for the Head-Orienting Signal. This conflicts with the value 2 in the text; reported as printed.

No other constant is given a value on these pages. Parvo baseline gain (eq. 29) and the incentive gain are named but not valued here.

## Figures and tables

- Figure 8 (p. 20): Motion Left/Right Decision module response on two approach frames; simulation output from the 3D virtual-reality scene; scores dL and dR shown.
- Figure 9 (pp. 22 to 23): Spatial Attention competition and Head-Orienting output over body-approach steps, two runs; simulation.
- Figure 10 (p. 24): Motor Approach and Orienting System flow diagram; schematic.
- Figure 11 (pp. 27 to 29): simulation of Motor Approach and Orienting System response, five lettered panels (a to e on pp. 27 to 28); the caption on p. 29 says "six panels" but lists a to e only.
- Figure 12 (p. 33): Sensory-Motor NET Movement module diagram; schematic.
- Figure 13 (pp. 34 to 36): five-panel simulation of Sensory-Motor NET Movement distance fields (a to e); simulation.
- Figure 14 (p. 37): Motor DV System diagram; schematic.
- Figure 15 (p. 38): four panels (a to d) of the Reactive and Planned Orienting and Approach systems; schematic.

Counting: 8 figure numbers. Simulation panels on these pages: Figure 8 (a, b), Figure 9 (a, b), Figure 11 (a to e), Figure 13 (a to e), 14 in all.

## Simulations

Motion Left/Right Decision and Spatial Attention (Figures 8, 9). Inputs: a 3D virtual corridor with a triangle cue; animat starting shifted right (8a, 9a) or left (8b, 9b, per the captions; the p. 21 text puts the 9b animat on the centreline), with motivational feedback in 9b. Reported: dL and dR scores (Figure 8: 28/34 and 35/14); Spatial Attention competition over approach steps 1 to 51 in 9a and 1 to 48 in 9b; head-orienting output reaches about 2 at step 49 to 51 in 9a with the threshold line at 1; in 9b the Parvo signal wins and the head-orienting output stays at 0.

Motor Approach and Orienting System (Figure 11). Inputs: reactive cue (triangle or square) with distance d and angle a, body-centred Reactive Visual TPV Storage, planned command from Motivated decisions, and a motion event at the periphery. Reported: the on and off channel activity of each module with DVS and DVM outflow across five panels (orienting to face cue, approach, head turn away under motion, planned approach, planned orienting). Parameter changes are not given; the states are chosen by the scenario.

Sensory-Motor NET Movement (Figure 13). Each field is drawn as a bar pair labelled d+ and d- (distance response); the paper does not call these inputs or assign them to visual or vestibular channels. Reported: NET_S, NET_MV, S-MV Mismatch, W1, W2, W3 values after each calibration step (a to e). Parameter changes are not given. The distances are shown as normalised bars; no units.

## Claims, predictions, limits

The authors state that the animat's head-orienting movements happen more readily near the choice point, because the corridor walls move outward on the retina (p. 23). They state that a planned movement overrides a reactive one once learned (pp. 26, 31, 38). They state that the NET_MV pathway lets the animat keep estimating displacement in the dark or on slippery terrain (p. 25) and that vestibular signals can compensate for inaccurate proprioception (Figure 13c caption). Figures 8 to 15 are qualitative. No quantitative comparison with animal data is given on these pages.
## Relations

The text says it builds on or uses: DIRECT model of arm reaching (Bullock, Grossberg and Guenther, 1993) and its speech adaptation DIVA (Guenther, 1995) (p. 32). Vector Associative Map learning (Gaudiano and Grossberg, 1991) (p. 26 only; p. 32 cites DIRECT and DIVA, not Gaudiano and Grossberg). Fuzzy ART (named on p. 23 without citation on these pages). These pages do not cite a source for GO or ERG gating. Figure 17 (Visual Working Memory and Planning System, Sensory-Drive Heterarchy) is referred to from pp. 23, 30. Section 2.3.1 (NET movement) is referred to from p. 31. Section 2.1 (initial reactive exploratory trial) is referred to from p. 26. Section 2.6 (Motor Working Memory and Planning System) is referred to from p. 24. Figure 2 (overall architecture) is referred to from pp. 24, 30, 31 and 37; Figure 3a from pp. 23 and 26; Figure 3b from p. 30; Figure 4 (trajectory) from p. 31.

## Forward and backward references

Symbols and equations used on these pages and defined elsewhere:
- Equations 11 (Section A1.2, complement coding), 26 to 36 (Section A3, Parvo and Magno time averaging, gain, Spatial Attention winner-take-all, thresholds), 30 (Reactive Visual TPV distance-inverse salience): Section A1 and A3 of the appendix, in full_text.
- Equations 78, 79 (Section A8, Planned DV); 89, 92, 94, 95, 96, 101, 103 (Section A9, Reactive DV and DVC, GO gates); 106, 107, 109, 110, 115, 116, 117, 118, 120, 121 (Section A10, M-V and S-MV mismatch, NET_MV, NET_S, NET, VAM learning): appendix Sections A8 to A10, in full_text.
- Symbols NET_S, NET_C, NET_MV, NET, PPV_V, PPV_M, TPV, DV, DVS, DVM, DVC, GO_P, GO_M, ERG, w1, w2, w3: defined in this segment (pp. 24 to 33), with the appendix giving the equations.
- Later parts are said to depend on this segment for: the planned-versus-reactive control hierarchy (Motor DV System, p. 37), the Head-Orienting Movement module as the trigger that interrupts a planned approach (pp. 26, 30), the NET displacement as the signal that terminates approach and orienting (pp. 25, 31), and the Triangle and Triangle-Square chunks learning under hunger drive (p. 31), which the trial and the learned-chunk sections of later segments use.

## Page log

page_view: p. 20 — Figure 8 (a and b) panels with scores dL = 28, dR = 34 and dL = 35, dR = 14; the Figure 8 caption begins at the foot of the page
page_view: p. 21 — Figure 8 caption continuation and Spatial Attention module text (equations cited by number)
page_view: p. 22 — Figure 9 (a and b) plots of Spatial Attention competition and head-orienting output
page_view: p. 23 — Figure 9 caption and the processing summary paragraph
page_view: p. 24 — Section 2.5 heading and Figure 10 flow diagram
page_view: p. 25 — Motor Approach and Orienting System text on NET estimates
page_view: p. 26 — four adaptive sites summary and the start of the maze trial
page_view: p. 27 — Figure 11 (a and b) simulation panels
page_view: p. 28 — Figure 11 (c, d and e) simulation panels
page_view: p. 29 — Figure 11 caption (a to e)
page_view: p. 30 — Motor Approach and Orienting System trial text (triangle and square cues, Figure 11f referenced)
page_view: p. 31 — maze trial summary, reward, learned chunks; Section 2.5.1 heading
page_view: p. 32 — Sensory-Motor NET Movement text (DIRECT, DIVA, VAM)
page_view: p. 33 — Figure 12 diagram and NET_MV text
page_view: p. 34 — Figure 13 (a and b) simulation panels
page_view: p. 35 — Figure 13 (c, d and e) simulation panels
page_view: p. 36 — Figure 13 caption and M-V mismatch text
page_view: p. 37 — Section 2.5.2 heading, Figure 14 diagram, Motor DV competitive connections
page_view: p. 38 — Figure 15 (a to d) schematics and caption

## Segment check

Counted: numbered or displayed equations on pp. 20 to 38: none (the text layer and the page images show only citations to appendix equation numbers). Parameter tables: none. Printed headings: 3 (2.5 on p. 24, 2.5.1 on p. 31, 2.5.2 on p. 37), all in the note. Figures: 8 (Figures 8 to 15), all in the note; simulation panels: 14.

Added: nothing. No equation, table, figure or heading on these pages is missing from the note.

Checked against the page images (pp. 20, 22, 24, 28, 33, 35, 37, 38): 17 items. Figure 8 scores dL and dR for both frames; Figure 9 threshold line at 1 in both panels; head-orienting signal reaching 2 near step 51 in 9a and staying at 0 in 9b; approach-step ranges 51 and 48; Figure 10 module list; Figure 11 five lettered panels; Figure 12 module symbols and the F, C and GO gate inputs; Figure 13 five panels; Figure 14 DV modules v, t, u, s; Figure 15 panel layout. Parameter values: threshold 2 in the text (p. 21) and caption (p. 23); plotted threshold 1 (p. 22). Equation rows: none exist on these pages, so none were checked.

Corrected, old to new:
- Figure 15 (b): "Approach GO_P gated by ERG and incentive speed" to "Approach GO_P takes the phasic target-nearby and incentive-speed inputs and drives the ERG output". The image shows the ERG as an output of GO_P.
- Figure 11 list: "six-panel simulation" to "five lettered panels (a to e)"; the caption says "six panels" but lists a to e. Noted in the list.
- Simulation panel count: 15 to 14 (2 + 2 + 5 + 5).
- Relations: Gaudiano and Grossberg 1991 "(p. 26, 32)" to "(p. 26 only)"; p. 32 cites DIRECT and DIVA. The sentence saying Gaudiano and Grossberg 1991 is used for GO and ERG gates is removed; the pages cite no source for GO or ERG gating.
- ERG "(endogenous random generator)" to "not expanded on pp. 20 to 38".
- Figure 9b position: the Content and Simulations sections now give the caption (left, p. 23) and the body text (centreline, p. 21) as a disagreement, reported as printed.
- Page log p. 20: "top of the page is Figure 8 caption, no body text" to the panels and their scores, with the caption starting at the foot.

Not changed: the Figure 13 description lists NET_S, NET_MV, S-MV Mismatch and W1 to W3; the panels also show Reactive Visual TPV, its Storage, NET_C, NET, M-V Mismatch, PPV_V and PPV_M. The list is incomplete, not wrong.

Page log: a line for every page from 20 to 38; none missing.
