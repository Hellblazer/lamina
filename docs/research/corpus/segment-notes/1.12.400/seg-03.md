# Gnadt and Grossberg (2007), SOVEREIGN, segment 3 of 6: PDF pages 39 to 57

tumbler 1.12.400. Basis: all 19 page images viewed (pages 39 to 57, rendered at 130 dpi); text layer read in full. No page carries a numbered equation, so the equation table is empty for this segment; the equations this part points to are in the Appendix (pp. 73 to 104), which the whole-document note covers.

## Scope

Pages 39 to 57, body text and figures, with the start of Section 3. No bibliography falls in this range.

Headings as printed:
- 2.5.3 Reactive Orienting System (p. 39)
- 2.5.4 Reactive Approach System (p. 39)
- 2.5.5 Planned Orienting System (p. 40)
- 2.5.6 Planned Approach System (p. 40)
- 2.5.7 Endogenous Random Generator (p. 40)
- 2.6 Visual and Motor Working Memory and Planning System (p. 41)
- 2.6.1 Working Memory (p. 44)
- 2.6.2 Masking Field (p. 45)
- 2.6.3 Drive Representation and Sensory-Drive Heterarchy (p. 46)
- 2.6.4 Sensory-Motor Top-Down Readout (p. 48)
- 2.6.5 Gated Multipoles (p. 50)
- 3. End-to-end SOVEREIGN Simulations (p. 56)
- 3.1 Motivated Choice Experiment (p. 56)

The unheaded maze trial after learning runs from p. 54 to p. 56, between 2.6.5 and Section 3.

This part covers the motor side of the controller and the working-memory side of the planner. The Reactive Orienting and Reactive Approach systems turn visual target signals into head-orienting and body-approach commands through the Motor DV System, a spatial-to-motor transform, and GO gates. The Planned Orienting and Planned Approach systems do the same from planned targets. The Endogenous Random Generator fires at a dead end so the animat turns and keeps exploring. Section 2.6 then argues that a route learned by exploration can be stored as a chunk in working memory, and that repeated reward strengthens the chunk under a given drive. The visual and motor memories each use STORE 2 working memory and a masking field, and feed a Gated Multipole with three drive channels. A Drive Representation and a Sensory-Drive Heterarchy supply the motivational signals. Section 2.6.4 combines the Motivated WHAT and WHERE decisions into a Planned DV. Section 2.6.5 covers how a multipole picks one drive channel, and how a rebound burst can switch that channel. Section 3 opens with the Motivated Choice Experiment.

## Content by section

2.5.3 and 2.5.4 (p. 39). The Reactive Orienting System (ROS) is driven by head-orienting commands from the Motor DV System (Figure 14, p. 37, outside this segment). The Reactive DVC angle field projects to the DVS, which the innate spatial-to-motor transform (DVM) turns into a motor command. The authors say the DIRECT model (Bullock et al., 1993) suggests how this transform could be learned. A second input comes from peripheral Magno signals: the Head-Orienting Movement module releases a burst (called Phi) that can activate the DVS and gate itself through GO_M. Sufficient GO_M activity excites the Orienting GO_P, which starts a head turn away from the visual target. The text calls this an attentional shift. The orienting GO_P sets head speed, and GO stays on until the DVC field is zero. Volitional computation and stability limits are said to lie in circuits such as the basal ganglia, "beyond the scope of this project." The Reactive Approach System (RAS) follows the same route for body approach. The Approach GO_P derives its activity mainly from a volitional signal released on DVC activation, a phasic proximity signal stops it, and incentive motivation from the Sensory-Drive Heterarchy amplifies it (equation 104, cited to Section A9.3). The authors say this speedup "emulates the well-known increase in running speed" near a goal, citing Hull (1932, 1934).

2.5.5 and 2.5.6 (p. 40). The Planned Orienting System (POS) and Planned Approach System (PAS) repeat the ROS and RAS with planned DVC inputs from the Motor DV System (Figure 14). The PAS text adds that the Approach GO_P is influenced by Sensory-Drive Heterarchy incentive signals. The RAS and PAS texts say the Approach GO_P inhibits random orienting signals from the ERG; the POS text does not mention the ERG.

2.5.7 (pp. 40 to 41). The animat sees a triangle cue and approaches it. The text gives this as an example ("say, for instance"): motion cues win the Spatial Attention competition and a head turn to the left follows. A stable Fuzzy ART match then sends the body-centred target to the Reactive Visual TPV module, and the animat approaches and counter-rotates. At the target the distance signal reaches zero and no visual cue is left. The ERG, adapted from the Vector Associative Map model of Gaudiano and Grossberg (1991), then produces a random burst in body-centred motor coordinates. The burst turns the animat from the current cue and starts the Magno system's orienting response. The ERG is disinhibited at a dead end after a short delay, so exploration continues if no reward comes.

2.6 (pp. 41 to 42). Rats are said to follow learned spatial plans, or motor habits, even when the plan leads them wrong. The evidence cited is Carr and Watson (1908) on the Hampton Court maze, Dennis (1932) on arms that end in open space, and Stoltz and Lott (1964) on rats running over a food pile. The authors use these to motivate a stored plan. Figure 16 shows a looping exploratory path with the turn sequence Forward, Turnaround, Forward, Turnaround, Forward, Right, Forward, Turnaround, Forward, against a direct path of Forward, Left, Forward. The question the section asks is how the practised path is simplified in memory. Two candidate answers are motor equivalence (Saltzman, 1979) and a geometric sense (Leonard and McNaughton, 1990). The authors prefer a third: repeated exploration selects rewarded plans by conditioning, "This is what happens in SOVEREIGN."

2.6.1 Working Memory (pp. 44 to 45). Each memory uses STORE 2 (Bradski et al., 1992). The visual memory orders invariant 3D object categories from the View-Invariant Category Learning module (Section A4.1). Normalization gives a recency gradient. The motor memory converts net displacement (distance and angle) into a single map position, through an algorithmic vector-to-map transform. The text names a DODOG transform (Gaudiano and Grossberg, 1991) feeding a recurrent competitive field (Grossberg, 1982a). Figure 18 labels this stage "Self-Organizing Map," gated by the NET distance and angle. Both working memories then feed a Gated Multipole, and the motor one is written after a head-orienting turn is complete.

2.6.2 Masking Field (p. 45). A modified masking field (Cohen and Grossberg, 1986, 1987; Grossberg, 1978) codes lists in two layers, F1 for input items and F2 for list chunks. Three changes are listed: F1 inputs are scaled by a size factor; bottom-up weights are taken at steady state after long-term memory learning; and F1 inputs obey ART1 constraints (Carpenter and Grossberg, 1987), via equations (50) to (52). Winning chunks in F2 are stored on reset. Competition within F2 suppresses sub-sequences of a longer plan.

2.6.3 Drive Representation and Sensory-Drive Heterarchy (pp. 46 to 47). The Drive Representation takes internal drive, US and conditioned-reinforcer inputs. The Sensory-Drive Heterarchy chooses a winning sensory-drive combination and sends incentive signals to the multipole. Both are built on CogEM (Grossberg 1982b, 1984a, 2000a, 2000b; Grossberg and Seidman, 2006). The unheaded schematic on p. 46 shows CS1 and CS2 in a sensory competition for short-term memory, an incentive motivational path from Drive, a conditioned reinforcer path, and a motor learning path. Figure 19 (caption, p. 47) gives the same three learning types: conditioned reinforcer learning (S to D), incentive motivational learning (D to S), and motor learning (S to M). The text lists a "polyvalent constraint": a drive cell fires strongly only when reinforcer input and internal drive input both arrive large. So an external cue cannot drive action toward a drive that is already satisfied.

2.6.4 Sensory-Motor Top-Down Readout (p. 48). The readout combines the Motivated WHAT and WHERE decisions into a Planned DV. The text cites equations (70) to (81) for the WHAT and WHERE DV fields and the convergence cells, and equation (120) for the NET inhibition of the DV fields. It requires both primes, because mazes with the same cue sequence but different motor commands need both. Figure 20a (p. 49) draws this: ON and OFF channels for WHAT (s+, s-, q^s+, q^s-, p^s+, p^s-, w^s+, w^s-, tonic T_s) and WHERE (q^m+, q^m-, p^m+, p^m-, w^m+, w^m-, tonic T_m), NET t+ and t-, and Planned DV u+ and u-.

2.6.5 Gated Multipoles (pp. 50 to 51). Chunks are linked to drive representations, because rats chunk maze sequences by reward type (Dallal and Meck, 1990). Each working-memory category feeds a four-layer Gated Multipole with three drive channels; a gated dipole has two. Layers 1 to 4 carry the drive-channel inputs, a habituative transmitter, a winner-take-all, and a non-specific excitatory signal from the SDH. Equations (54) to (61) and (62) to (65) set these. Only plans that get enough SDH support can release a planned command over a reactive one. The text gives a four-step rebound: (1) the prepotent channel wins and depletes its transmitter; (2) top-down on-centre off-surround feedback holds the winner; (3) a nonspecific arousal burst, sent when the NET displacement mismatches the learned readout, rebounds the least-habituated channel; (4) the new channel is held by the same feedback and can be conditioned. A single global winner-take-all (equation 66) then picks the Motivated WHAT and WHERE decisions.

Maze trial after learning (pp. 54 to 56, unheaded). The animat starts facing the triangle, hungry, so the planned approach to the triangle is followed by a planned head turn to the left, then approach to the square, where food is delivered. Reactive movement is overridden by planned movement. Learning then ties the Triangle chunk to the exploratory drive, the Triangle-Square chunk and the Forward-Left motor chunk to hunger. The text describes this as "reinforcement of a successful planned response sequence." The text also says the animat's body is "passively aligned with the head" during the square approach.

3 and 3.1 (pp. 56 to 57). Section 3 names three simulations: a Motivated Choice Experiment, a Multiple Reward Experiment, and a Shortest Path Experiment. Each summary is given six parts: setup, trajectories, step-by-step dynamics, input snapshots, multi-trial learning, and a summary of properties. Section 3.1 sets the protocol: the Forward-Left-Forward sequence, rewarded with food under hunger, and the Forward-Right-Forward sequence, rewarded with water under thirst. Trials 1 to 5 are hunger trials, 6 to 10 thirst trials, and trial 11 retests hunger, "to demonstrate that learning under each drive is preserved." Long-term memory uses a slow learning rate, unquantified in the text. Figure 22 (p. 57) is the exploratory-learning figure: panel (a) shows a left-arm goal reached through perspective insets, panel (b) lists the chunks (F1,L), (triangle, square) and (triangle), and panel (c) shows the chunk transitions (F1,L) to (F1,S), (triangle square) to (F1,S) and (triangle) to (F1,L). The caption continues on p. 58, outside this segment.

## Architecture and mechanisms (with page)

- Reactive Orienting and Approach systems: DVC angle and distance fields, DVS, DVM, Orienting GO_P, Approach GO_P, GO_M (Magno gate), Head-Orienting Movement module, Phi burst (p. 39).
- Planned Orienting and Approach systems: Planned DVC, same DVS and DVM (p. 40).
- Endogenous Random Generator: VAM-based random burst, disinhibited at a dead end after a delay (pp. 40 to 41).
- Visual working memory (Figure 17, p. 43): Fuzzy ART classifier, View-Invariant Category Learning (also fed by the Head-Orienting Movement module), STORE working memory, masking field, second working memory, Gated Multipoles, Drive Representation, Drive and US inputs, Winner-Take-All to the Motivated WHAT decision.
- Motor working memory (Figure 18, p. 44): NET, distance-activation gate with Orienting GO_P, self-organizing map (or DODOG transform), working memory, masking field, second working memory, Gated Multipoles, Motivated WHERE decision.
- Drive Representation and Sensory-Drive Heterarchy (pp. 46 to 47): CogEM stages (S, D, M), polyvalent constraint.
- Gated Multipole (pp. 50 to 51): four layers; three drive channels; habituative transmitters; winner-take-all in layer 3; SDH-gated layer 4; four-step rebound.
- Sensory-Motor Top-Down Readout (Figure 20a, p. 49): WHAT DV and WHERE DV (ON and OFF), tonic cells, convergence cells, NET, Planned DV.
- Figure 20b (p. 49): Gated Multipole readout wiring with z, u, q, v, p fields, w^2 and w^1 weights, arousal burst, A_s/m tonic cells T_1/2, mismatch cell U_sm, NET and Planned DV, Drive and US inputs, and an activation gradient s from working memory.

## Equations

No numbered or displayed equation is printed on pp. 39 to 57. Equations are cited on these pages, and their definitions are in the Appendix. Cited labels and where they are defined, per the whole-document note's table (the Appendix pages were not viewed in this pass): (47) Section A4.2, p. 85; (48) to (53) masking field, pp. 86 to 87; (54) to (61) gated multipole layers, pp. 88 to 89; (62) to (65) learning, pp. 89 to 90; (66) global winner-take-all, p. 91; (67) Drive Representation, p. 92; (68) and (69) Sensory-Drive Heterarchy, p. 92; (70) and (71) top-down readout, p. 93; (76) to (81) sensory-motor cells and Planned DV, pp. 94 to 95; (83) to (88) arousal and mismatch, pp. 95 to 96; (104) speed multiplier, p. 100; (105) ERG, p. 100; (120) NET, p. 103.

The full_text has the masking field (48) with its D_1 feedback term near lines 1229 to 1254, and the gated multipole (54) near line 1275.

Equation rows: 0.

## Parameters

No constant with a value is printed on pp. 39 to 57. The text gives counts of trials in Section 3.1 (five hunger, five thirst, one hunger retest) and structural counts (four layers, three drive channels). Those are protocol and structure, not parameters. The slow learning rate in Section 3.1 has no value. Count: 0.

## Figures and tables

- Figure 15 is cited on p. 39 but its image is on p. 38, outside this segment.
- Figure 16 (p. 42): two overhead plus-maze paths, exploratory loop (left) and stored direct path (right); a schematic.
- Figure 17 (p. 43): flow diagram of the visual working memory and planning system; a schematic.
- Figure 18 (p. 44): flow diagram of the motor working memory and planning system; a schematic.
- Figure 19 (p. 47 caption; image on p. 46): CogEM S, D, M schematic; a schematic.
- Figure 20a (p. 49): WHAT and WHERE DV readout wiring; a schematic.
- Figure 20b (p. 49; caption p. 50): gated multipole wiring with two "Non-print" labels; a schematic.
- Figure 21 (a) and (b) on p. 52; (c) and (d) on p. 53; caption on p. 54. Simulation output: masking field STM activity and gated multipole responses to one input (the triangle; a) and to two inputs (triangle and square; c). The panels show the STM activities across list indices, the ART weights and the input bars, and the SDH, US, Drive, z, u, q, v, p and weight panels for (b) and (d). Read from the axes: in (a) the input bar at node 1 is about 1.5; in (c) input bars at nodes 1 and 3 are about 0.6 and 0.87. These are approximate readings. Simulation.
- Figure 22 (p. 57): (a) maze path with perspective insets; (b) and (c) chunk ellipses for exploratory learning; schematic with no numeric axes. Caption continues on p. 58.

Figures in this segment: 7 (Figures 16 to 22), and the Figure 21 entry counts as one.

## Simulations

1. Trial after learning (pp. 54 to 56): one planned trial, Forward-Left-Forward while hungry, reproduced as a narrative of module states; no plotted results. Reported: planned approach to the triangle, planned head turn to the left, planned approach to the square, food reward, and weight changes described in words. Figure 21 supplies the module responses for the triangle and square inputs.
2. Motivated Choice Experiment (Section 3.1, p. 56): protocol only on this segment. Inputs: hunger or thirst drive, food and water rewards, slow LTM learning rate. Results are on pp. 58 to 66 (Figures 23 to 26), outside this segment.

Numbered simulations in this segment: 1 (item 2). Item 1 is the unnumbered worked trial.

## Claims, predictions, limits

- Repeated random exploration is said to shift control from reactive to planned (p. 42), and incentive signals from the Sensory-Drive Heterarchy are said to enhance attention on the visual target cue (p. 55).
- Visual and motor list chunks "can disambiguate decisions that only one of them would find ambiguous" (p. 42). The example is on p. 9: two environments with the same visual cue sequence but different motor sequences, or the reverse.
- "The planned response often takes precedence" in the visual competition, based on rat studies (p. 41).
- A drive cell "cannot fire vigorously" without both a reinforcer and a drive input (polyvalent constraint, p. 48).
- Head turns are designed to a velocity that "precludes a body roll over" (p. 39). This is a design choice, not a result.
- Limits in these pages: volitional gating and stability limits are said to lie in circuits "beyond the scope of this project" (p. 39); the ERG is only a random burst, with no noise model given on these pages.

## Relations

Built on or cited as foundations (as printed): Bullock et al. (1993) DIRECT (p. 39); Gaudiano and Grossberg (1991) VAM and DODOG (pp. 41, 45); Carr and Watson (1908), Dennis (1932), Stoltz and Lott (1964) motor habits (p. 41); Saltzman (1979) motor equivalence and Leonard and McNaughton (1990) geometric sense (p. 42); Bradski et al. (1992) STORE 2 (p. 44); Grossberg (1982a) recurrent competitive field (p. 45); Cohen and Grossberg (1986, 1987) and Grossberg (1978) masking field (p. 45); Carpenter and Grossberg (1987) ART1 (p. 45); Dallal and Meck (1990) on rat chunking by reward (p. 50); Grossberg (1982b, 1984a, 2000a, 2000b) and Grossberg and Seidman (2006) CogEM (p. 46); Hull (1932, 1934) on running speed (p. 39).

## Forward and backward references

Backward (to earlier parts, as the text states them):
- Section 2.1 (p. 6): a reactive exploratory trial is recalled on p. 54 as the source of the Forward-Left-Forward example.
- Section 2.2 (pp. 8 to 10): the What and Where streams, Figure 2, and drive inputs.
- Figure 5 (cited on p. 39, 40, 54, 55) and Figure 10 (p. 40, 54): the Head-Orienting Movement module and Motor Approach and Orienting System.
- Figure 12 and Figure 14 (pp. 37, 54): NET displacement and Motor DV System.
- Stale cross-references: p. 39 cites the Sensory-Drive Heterarchy as Section 2.4.3, and p. 40 as Section 2.6.3. The module is in 2.6.3 (p. 46). The ERG is cited as Section 2.3.7 (p. 40) and the ROS as Section 2.3.3 (p. 41), while the headings are 2.5.7 and 2.5.3. The RAS is cited as Section 2.3.4 (p. 40), heading 2.5.4. The Gated Multipole is cited as Section 2.4.5 (pp. 45, 46), heading 2.6.5 (p. 50). The Spatial Attention competition is cited to Figure 5 (p. 40), and its figure is Figure 9 in the existing note.
- Appendix sections cited: A4.1 (view-invariant categories), A4.2 (object working memory), A4.3 (masking field), A4.4 (object list working memory), A4.5 (gated multipole), A4.6 (winner-take-all), A5 (drive representation), A6 (SDH), A7 (vector-to-map), A8 (top-down readout), A9.2, A9.3 (speed and ERG), A10 (NET).

Forward (what later parts depend on from here):
- Section 3 simulations (pp. 56 onward) depend on the Gated Multipole and readout of 2.6.4 and 2.6.5, and on the chunk stores of 2.6.1 to 2.6.2.
- Figures 23 to 28 (pp. 58 to 69) report the results of the Motivated Choice, Multiple Reward and Shortest Path experiments, which depend on the rebound and the drive channels described here.

## Page log

page_view: p. 39 — Sections 2.5.3 and 2.5.4 text (ROS, RAS, Phi burst, Hull 1932 and 1934); no equations; no constants.
page_view: p. 40 — end of 2.5.4; Sections 2.5.5 (POS), 2.5.6 (PAS), 2.5.7 start (ERG); text only.
page_view: p. 41 — end of 2.5.7 (ERG turn-around, dead-end disinhibition); start of Section 2.6 (motor habits; Carr and Watson, Dennis, Stoltz and Lott); text only.
page_view: p. 42 — Figure 16 (two overhead plus-maze paths); end of 2.6 (motor equivalence, plan simplification); text only.
page_view: p. 43 — Figure 17 flow diagram, visual working memory and planning system, with caption; no numeric values.
page_view: p. 44 — Figure 18 flow diagram, motor working memory and planning system, with caption; start of 2.6.1.
page_view: p. 45 — 2.6.1 end (STORE 2, vector-to-map transform); 2.6.2 masking field text citing equations (50) to (52); no constants printed.
page_view: p. 46 — 2.6.2 end; 2.6.3 text (Drive Representation, SDH, CogEM); unnumbered CogEM S, D, M schematic.
page_view: p. 47 — Figure 19 caption and text on the three learning types; polyvalent constraint begins; no equations.
page_view: p. 48 — polyvalent constraint end; 2.6.4 Sensory-Motor Top-Down Readout text; no equations printed.
page_view: p. 49 — Figure 20a (WHAT and WHERE DV readout wiring, Planned DV, NET) and Figure 20b (gated multipole wiring with two "Non-print" labels); no text layer; image is the source.
page_view: p. 50 — Figure 20 caption; 2.6.5 Gated Multipoles text citing equations (54) to (66); three drive channels; four layers.
page_view: p. 51 — four-step rebound mechanism; global winner-take-all citing equation (66); no equations printed.
page_view: p. 52 — Figure 21 (a) and (b) plots, one input (triangle); masking field STM and gated multipole panels; numeric axes; no text layer.
page_view: p. 53 — Figure 21 (c) and (d) plots, two inputs (triangle and square); numeric axes; no text layer.
page_view: p. 54 — Figure 21 caption; start of the maze trial after learning (triangle categorization, NET reset).
page_view: p. 55 — maze trial continued: planned approach to triangle, planned left head turn, square cue, learning of Forward-Left; text only.
page_view: p. 56 — end of trial (food reward, learning); Section 3 introduction; 3.1 Motivated Choice Experiment protocol; text only.
page_view: p. 57 — Figure 22 (a) maze with perspective insets; (b) and (c) chunk ellipses for exploratory learning; caption continues on p. 58 (outside segment); no numeric axes.

Pages not viewed in this segment: none. Bibliography pages in segment: none.

## Uncertain

- Figure 21 input bar heights are read from the axes and are approximate.
- The stale section numbers listed under backward references are as printed; the note does not resolve which numbering the authors meant.
- The text says (p. 54) that the reactive trial in Section 2.1 is the one the planned trial resembles. The planned trial is not a separately numbered simulation.
- Whether the SDH cited as 2.4.3 on p. 39 is the same module as 2.6.3 is inferred from the module's name and role, not stated.

## Correction to the whole-document note

The whole-document note's page log for p. 54 says the Figure 21 image is on p. 53. On the page images, Figure 21 (a) and (b) are on p. 52 and (c) and (d) on p. 53, with the caption on p. 54. Recorded here; the whole-document note was not edited.

## Segment check

Counted on pp. 39 to 57: displayed or numbered equations 0 (the text layer has no equation labels, and pp. 43, 44, 45, 46, 49, 52, 53 and 57 were viewed as images); parameter tables 0; printed tables 0; printed subsection headings 13 (2.5.3 to 2.5.7, 2.6, 2.6.1 to 2.6.5, 3, 3.1), all present in the note; figures 7 (Figures 16 to 22, Figure 21 counted once). Equations cited in the text on these pages: 14 label groups, all located on the page the note gives, though their Appendix definitions were not checked.

Added: Head-Orienting Movement module as an input to View-Invariant Category Learning in Figure 17 (p. 43). No equation rows or parameters were missing; none exist in the segment.

Checked against the page text or images: 14 cited-equation locations, 8 figures (Figure 17, 18, 19 schematic, 20a, 20b, 21a, 21c, 22), and the page log covers every page from 39 to 57 with one line each. No printed parameter value exists to check.

Corrected (old to new):
- Figure 21c, input bar at node 3: about 0.75 to about 0.87 (zoomed reading, approximate).
- Figure 17 architecture list: added the Head-Orienting Movement module input.
- ROS cross-reference "Section 2.3.3 (p. 40)" to "(p. 41)": the text on p. 41 carries it.
- Gated Multipole cross-reference "Section 2.4.5 (pp. 44, 45, 46)" to "(pp. 45, 46)": p. 44 has none.
- ERG attribution: "Both [POS and PAS] say the Approach GO_P inhibits random orienting signals from the ERG" to "The RAS and PAS texts say ...; the POS text does not mention the ERG."
- PAS: "shaped by" to "influenced by" incentive signals from the Sensory-Drive Heterarchy.
- 2.5.7 example: stated as fact to the text's own hypothetical ("say, for instance").
- Claim "balanced by bottom-up and top-down salience (pp. 42, 55)" removed as not in the text; replaced with what pp. 42 and 55 say.
- Quote "can disambiguate ... acting alone, may find ambiguous" to "... would find ambiguous" (p. 42).
- Quote "often take precedence" to "often takes precedence" (p. 41).

Not checked: the Appendix definition pages (pp. 73 to 104) and the example on p. 9, both outside this segment.
