# 1.12.455 segment 3 of 5: PDF pages 37 to 54

Page convention: PDF page N is printed page N-2 throughout. Every page was rendered at 130 dpi and read as an image; the text layer was read alongside. No page is bibliography: the reference list starts after this segment.

## Scope

PDF pages 37 to 54 (printed 35 to 52). The segment opens in the middle of the Section 3 argument on working-memory storage and volitional gain control, runs through Section 4 (Motor Working Memory, the Trajectory Generator, Variable-Rate Volitional Control), and into Section 5 (Results: data explanations and simulations) as far as the printed sentence "The circuit is only part of a larger functional architecture (Figures 1 and 2) which is needed to perform even the most basic sequential motor" at PDF 54. The next segment continues that sentence with "performance tasks."

The part does two jobs. It extends the LIST PARSE cognitive working-memory circuit to a motor working-memory stage with a winner-take-all plan selection, a VITE-style trajectory generator, and a rehearsal signal gated by velocity-derived acceleration estimates (Section 4). It then reports how the cognitive circuit, with a small set of fitted constants, accounts for immediate serial recall, delayed recall, free recall with rehearsal, and list-length effects (Section 5).

## Content by section

Working Memory Storage and Reset by Volitional Gain Control (run-in, PDF 37, printed 35). Argues that a nonspecific volitional gain F, acting on inhibitory interneurons of the on-center off-surround working-memory circuit, sets storage versus reset. Low inhibitory gain allows storage; when volition is shut off, inhibition overwhelms excitation and stored activities collapse. Says anatomical experiments are needed to locate the gain mechanism. Cites Barbas and colleagues, Felleman and Van Essen (1991), and Grossberg and Seitz (2003) for laminar connectivity and V1 layer 4/6 map development, and Poggio and colleagues for depth-selective complex cells, as background for the laminar claims.

A Homolog Between Working Memory Storage and Visual Imagery and Fantasy (run-in, PDF 38, printed 36). Predicts that the layer 4 inhibitory interneurons that carry the volitional gain in working memory have a visual-cortex homolog. Raising that gain should let top-down expectations reach conscious percepts of imagery, and tonic hyperactivity of the same source should produce hallucinations of the kind seen in schizophrenia (Grossberg, 2000a). The text calls this a prediction, not a result.

4.2 Motor Working Memory (PDF 38, printed 36). Items in cognitive working memory (activity Y_i in layer 6) drive motor plan items (F_i) by a learned association assumed, not modeled. A volitional GO signal G gates read-out from cognitive to motor working memory on at recall times; the text says the same GO that enables motor performance also gates off that read-out. Motor items are rehearsed by a nonspecific rehearsal wave R. Each chosen item self-inhibits its source F_i to prevent perseveration. The text calls this a variant of Item-and-Order or Competitive Queuing (Boardman and Bullock, 1991; Grossberg 1978a, 1978b; Houghton and Hartley, 1996; Page and Norris, 1998; Rhodes et al., 2004), and says it reproduces dorsolateral prefrontal motor data from Averbeck et al. (2002, 2003a, 2003b), shown in Figure 9 (outside this segment).

Anatomical paragraph (unheaded, PDF 40, printed 38). Places cognitive working memory in ventrolateral prefrontal cortex and motor working memory in dorsolateral prefrontal and medial premotor cortex (SMA, pre-SMA). Cites lesion data (Bussey, Wise and Murray, 2001; Wang, Zhang and Li, 2000; Eacott and Gaffan, 1992; Parker and Gaffan, 1998) for visuo-motor association deficits after ventrolateral lesions, and monitoring deficits after mid-dorsolateral lesions (Petrides, 1991, 1995, 2000a). Notes that positional coding seen in SMA and pre-SMA is not modeled.

Sequential Rehearsal of Motor Plans (run-in, PDF 42, printed 40). A nonspecific rehearsal wave R reads the motor plan gradient F into the plan selection layer S, where a shunting on-center off-surround network carries out winner-take-all selection above a fixed threshold (Grossberg, 1973, 1980, 1988; neural evidence from Hanes and Schall, 1996). The winner self-inhibits F. This is the mechanism that gives serial order without perseveration.

4.3 Trajectory Generator (PDF 42 to 43, printed 40 to 41). The selected plan sets a Target Position Vector T. A Difference Vector D = T - P is formed against the Present Position Vector P, which is an outflow representation. A volitional GO signal G multiplies D, and P integrates (G)(D). The text calls this a VITE circuit (Bullock and Grossberg, 1988a) and lists the Three S's: synergy, synchrony and speed. It claims the circuit generates bell-shaped velocity profiles. Lists neural correlates in area 4 and area 5 (Bullock, Cisek and Grossberg, 1998) and basal ganglia gating (Horak and Anderson, 1984a, 1984b; Brown, Bullock and Grossberg, 1999, 2004).

4.4 Variable-Rate Volitional Control (PDF 43, printed 41). Volitional signals are nonspecific: one signal drives all its target cells, and the system's internal structure converts that into sequence-appropriate behavior (Coordinating Variable-Rate Rehearsal and Performance at Multiple Sites, PDF 43). The text lists four coordination requirements: G inhibits read-out from cognitive to motor working memory; G raises the gain of motor items already stored; the same V drives R and G, with a proposed common basal-ganglia source testable against Bullock, Cisek and Grossberg (1998); and anticipatory selection of the next plan before the current movement ends (Lashley, 1951).

Distance and Speed Estimates Are Not Sufficient (PDF 44, printed 42). Argues that distance-to-target cannot time anticipatory selection, because it does not separate movement speed from movement size. The bell-shaped velocity profile is rejected as a cue too: it is near zero at movement start and end, and in smooth sequences it does not reach zero between movements.

Using Acceleration/Deceleration Estimates to Control Volitional Signals (PDF 45, printed 43). Proposes that the trajectory stage (DV)(GO) also feeds two populations of cells that time-average outflow velocity at different rates. Fast cells A track velocity closely; slow cells B remember larger earlier velocities. B minus A is negative at movement onset and positive near offset. B excites R and A inhibits R, so R is released before the present movement finishes. Contrasts this with time-to-contact accounts (Bullock et al., 1999; Dessing and colleagues, 2004, 2005; Jacobs and Bullock, 1998; Lee, 1976), which the text leaves open as to whether the brain computes time-to-contact.

5. Results: Data Explanations and Simulations (PDF 46, printed 44). Opens with the protocol: ISR presentations every 5 simulation units (500 ms, from Figure 4, outside this segment); IFR presentations every 12.5 units (1.25 s, fast condition of Tan and Ward, 2000). Argues that the ISR protocols chosen minimize covert rehearsal.

IFR rehearsal (PDF 47, printed 45). A rehearsal re-presents one previously stored item at 6.25 units after each novel item. Whether any rehearsal occurs is drawn against the load-dependent rehearsal likelihood re-analyzed from Tan and Ward (2000, Figure 7b). Item selection adds uniform 0 to 0.2 activation to current activations, and the largest item above 0.5 is chosen. The text gives a biological reading of this as additive selection that takes longer with more activity to add.

Modality Effects (PDF 48, printed 46). Follows Page and Norris (1998) in treating the last auditory item as recalled from a separate echoic store (Crowder and Morton, 1968; Watkins and Watkins, 1980), read out algorithmically and kept out of the competitive stage. Cites the suffix effect (Crowder, 1978). Ties the echoic read-out to an auditory perception/production loop learned by imitation (Cohen, Grossberg and Stork, 1988; Grossberg, 2003b).

Error Simulation Assumptions (PDF 48 to 49, printed 46 to 47). Order errors are modeled as Gaussian noise (variance 0.015) added once to layer 6 activations at 5 units after the recall cue; omissions are modeled by an output threshold of 0.165. Justifies computing error statistics from 100,000 noise samples on fixed activations, not from full stochastic simulation. Says the parameters b, e, F and the noise variance were fit to Henson et al. (1996) Experiment 1, and the omission threshold to Tan and Ward (2000) fast condition.

Primacy and Bowing of Serial Position Gradient (PDF 50 to 51, printed 48 to 49). Contrasts LIST PARSE with ordinal models that rely on primacy gradients and end effects (Farrell and Lewandowsky, 2002; Page and Norris, 1998). Simulates Cowan et al. (1999) with 5 to 8 auditory items at 500 ms IOI and a visual distracter (Figure 5a, outside this segment). Says the model captures recency beyond one or two items, which end effects alone would not, and that the bow arises from layer 4 normalization and the layer 6 leaky integration. Describes how volitional gain F sets the span: large F gives early recency (reduced span); small F gives a primacy gradient and larger spans.

Error Type Distributions (PDF 53, printed 51). Simulates the Henson et al. (1996) six-item visual ISR error distribution (Figure 6). Reports the grid search used to fit the constants: b from 0.1 to 2 (step 0.1), e from 0.05 to 1 (step 0.05), F from 0.25 to 20 (step 0.25), noise variance from 0.01 to 0.025 (step 0.001). Chosen values: b = 0.7, e = 0.05, F = 1.25, variance = 0.015. Explains fill-in errors via Norris, Page and Baddeley (1994).

List Length Effects (PDF 54, printed 52). Simulates Crannell and Parrish (1957) and Baddeley and Hitch (1975) for 5 to 10 item lists, scoring only whole-list correct recall (Figure 8a). Attributes list errors to more interchange opportunities and longer compression time for early items.

Temporal Limitations Upon Recall (PDF 54, printed 52). Simulates Murdoch (1960) sub-span (3-item) serial recall after unrehearsed retention intervals of 1 to 24 s (Figure 8c). Reports a plateau near 20% after about 9 s, against a chance level of 16.7% (1 of 6 orderings) that the text gives as the floor for pure order guessing. Attributes the plateau to activations of the three items becoming similar enough that noise sets the recalled order. Figure 8b is cited for the plateau but is not on these pages.

## Architecture and mechanisms

Cognitive working memory (Figures 2, 10a, 11; equations in the Appendix): layer 4 cells X_i (shunting on-center off-surround, partial normalization, parameters b and F), layer 6 cells Y_i (leaky integrators, parameter e), volitional gain F acting on layer 4 inhibitory interneurons (PDF 37, 38, 49). Layer 4 and layer 6 form a positive feedback loop that gives primacy for short lists and bowed gradients with extended recency for long lists (PDF 51).

Motor working memory (Figures 2, 13a, 14a): motor plan storage cells F_i, self-normalizing, competing through inhibitory interneurons Q (Figure 14a); volitional GO gate G that stops read-out from Y to F (PDF 38, 39, 41, 44); rehearsal signal R; plan selection layer S with WTA and self-inhibition to F (PDF 42).

Trajectory generator, VITE (Figures 2, 13b, 14b): target vector T, present position P (outflow), difference D; the product D times G is integrated by P (PDF 43). Velocity signal (DG) feeds fast cells A and slow cells B (PDF 45, Figure 14c).

Rehearsal control (Figures 13c, 14c): R is excited by V and by B, and inhibited by A. B minus A gives the deceleration estimate that anticipates the next plan (PDF 45).

## Equations

No numbered or displayed equation appears on PDF pages 37 to 54, so the table has no rows. The equations the text cites are (2) and (3) of the Appendix, giving the layer 4 (X_i) and layer 6 (Y_i) dynamics with parameters b, e and F (cited at PDF 46 to 52). The Appendix begins at line 1380 of full_text, outside this segment.

## Parameters

Stated on these pages, with units, PDF page, and use:

1. Simulation time unit = 100 ms. PDF 47. All ISR and IFR simulations; Figure 8c delay conversion.
2. ISR presentation interval = 5 units (500 ms). PDF 46 to 47. ISR simulations (Cowan 1999; Henson 1996).
3. IFR presentation interval = 12.5 units (1.25 s). PDF 47. IFR simulations (Tan and Ward 2000, fast).
4. Rehearsal time = 6.25 units after each item onset. PDF 47. IFR rehearsal.
5. Input stimulus duration = 1 unit; magnitude = 0.1. PDF 47. All simulations.
6. Rehearsal probability: random draw in [0, 1] against the load-dependent likelihood (Figure 7b data). PDF 47. IFR.
7. Added activation for item selection: uniform in [0, 0.2]. PDF 47. IFR.
8. Selection threshold for rehearsal choice = 0.5. PDF 47. IFR.
9. Monte Carlo trials for IFR = 250. PDF 48 (and 52). IFR Figure 7.
10. Noise samples per error estimate = 100,000. PDF 49. All error simulations.
11. Gaussian noise variance = 0.015 (added at 5 units after recall cue). PDF 49 and 53. Fitted value.
12. Output (omission) threshold = 0.165. PDF 49 and 53. Fitted to Tan and Ward (2000).
13. b = 0.7. PDF 53. Fitted to Henson et al. (1996). Used in all cognitive simulations.
14. e = 0.05. PDF 53. Same.
15. F = 1.25. PDF 53. Same.
16. Grid for b: 0.1 to 2, step 0.1. PDF 53.
17. Grid for e: 0.05 to 1, step 0.05. PDF 53.
18. Grid for F: 0.25 to 20, step 0.25. PDF 53.
19. Grid for noise variance: 0.01 to 0.025, step 0.001. PDF 53.
20. Serial recall list length in Henson simulation = 6 items, 500 ms IOI. PDF 50.
21. Cowan et al. (1999) lists: 5 to 8 items at 500 ms (two per second). PDF 50.
22. Crannell and Parrish and Baddeley and Hitch lists: 5 to 10 items. PDF 54.
23. Murdoch (1960) lists: 3 items; retention 1 to 24 s. PDF 54.
24. Plateau in Murdoch simulation: about 20% after about 9 s. PDF 54. Result, not an input.
25. Chance for 3-item order: 16.7% (1 of 6). PDF 54. Analytic reference.

Figure 14 uses a 6-item list with 5-unit IOIs, V switched to 1 at about time 35, and G rising to 1 by about time 39 (read from the figure axes; the text gives only the list length and IOI). Figure 14 is a simulation, and its time values are approximate.

## Figures and tables

Figure 13 (PDF 39, printed 37). Three-panel schematic: (a) motor plan storage, WTA selection, rehearsal and GO gating; (b) VITE trajectory generator; (c) rehearsal control from velocity signals A, B and V. Schematic.

Figure 14 (PDF 41, printed 39). Simulation of motor working memory (a), VITE trajectories (b), and variable-rate rehearsal control (c) for a 6-item list at 5-unit IOIs. Reported traces: S, F, Q, G, T, D, P, R, B minus A, B, A, V. S peaks in sequence near times 38, 42, 46, 51, 55 and 59 (approximate, from axes). Simulation.

Figure 15 (PDF 45, printed 43). (a) Monkey sequential-copying velocity and acceleration from Averbeck et al. (2003a). Data, adapted with permission. (b) Internal estimates of velocity and acceleration (B and A minus B) used by the model to construct R. The caption does not say whether (b) is simulated output or an illustrative trace; treat it as a schematic.

Figures cited on these pages but not printed here: Figures 1, 2, 4, 5a, 5b, 6, 7, 8a, 8b, 8c, 9, 10a, 10b, 11. The text describes Figures 5a, 6, 7, 8a and 8c as simulations. Figure 9 is cited as the comparison for the macaque motor data (Averbeck et al.); its own caption is outside this segment.

Simulations inside this segment (count 6): Figure 14 motor circuit (PDF 41); Cowan et al. (1999) ISR, Figure 5a (PDF 50); Henson et al. (1996) error distribution, Figure 6 (PDF 50 and 53); Tan and Ward (2000) IFR, Figure 7 (PDF 52); Crannell and Parrish (1957) and Baddeley and Hitch (1975) list length, Figure 8a (PDF 54); Murdoch (1960) delayed recall, Figure 8c (PDF 54).

## Simulations

Motor circuit (Figure 14). Protocol: 6-item list, 5-unit IOIs, V on near time 35, G gates read-out, R from B minus A. Inputs: Y transfer to F, then G off. Reported: sequential selection of S and T with feedback inhibition of F; D settles toward zero for each item; the sequence of R peaks anticipates each item's completion. Result: the next plan is selected before the previous movement finishes. No quantitative fit is reported. The text says the motor working memory properties simulate macaque dorsolateral prefrontal recordings (Averbeck et al., 2002, 2003a, 2003b; PDF 42), with Figure 9 as the comparison outside this segment. The Figure 14 traces are not set against data on these pages.

Cowan et al. (1999) ISR (Figure 5a). Protocol: 5 to 8 auditory items, 500 ms IOI, visual distracter, written recall; final item recalled from echoic store; Gaussian noise at 5 units after recall cue; 100,000 samples. Result: close fit; the model misses perfect first-item recall in the data.

Henson et al. (1996) ISR error distribution (Figure 6). Protocol: 6 visual letters, 500 ms IOI, no rehearsal, grid search on b, e, F, variance. Result: fit chosen as b = 0.7, e = 0.05, F = 1.25, variance 0.015; the model reproduces neighboring-position interchanges and fill-in.

Tan and Ward (2000) IFR (Figure 7). Protocol: 20 words at 1.25 s, probabilistic rehearsal from load-dependent likelihood, 250 Monte Carlo runs, threshold 0.5, omission threshold 0.165. Reports item-recall bow, rehearsal distribution (7b), recall versus nominal, last-rehearsal and functional order (panels c to f). Result: close fits. The paper says the parameters were chosen on the six-item ISR task with limited additional assumptions, but the omission threshold (0.165) was fitted to the Tan and Ward fast condition (PDF 49, 53), and the load-dependent rehearsal likelihood is a re-analysis of those data (PDF 47).

List length (Figure 8a). Protocol: 5 to 10 item lists, same procedure as Henson, whole-list correct recall only. Result: the S-shaped decline in whole-list recall is the Crannell and Parrish data finding (PDF 54). The text cites Figure 8a for the simulated curve but does not describe its shape on these pages. It attributes list errors to more interchange opportunities from noise and to longer compression time for early items.

Delayed recall (Figure 8c). Protocol: 3-item lists after 1 to 24 s unrehearsed retention; 1 unit = 100 ms. Result: recall falls to about 20% after about 9 s, above the 16.7% chance floor.

## Claims, predictions, limits

Stated by the authors on these pages:

- A nonspecific volitional gain on layer 4 inhibitory interneurons controls storage and reset, and anatomical study is needed to find its locus (PDF 37).
- The same layer 4 gain mechanism predicts visual imagery and fantasy, and tonic hyperactivity predicts schizophrenic-type hallucinations (PDF 38; Grossberg 2000a).
- Cognitive working memory lies in ventrolateral prefrontal cortex; motor working memory in dorsolateral prefrontal and premotor areas (PDF 40). Not tested here.
- GO gates on motor performance and off cognitive read-out; a common basal-ganglia source of V would test the coordination of R and G (PDF 43). Stated as a test.
- Anticipatory selection depends on B minus A (PDF 45). The text argues this over time-to-contact accounts without experiments that discriminate them.
- Order errors in ISR come mostly from encoding confusions before first selection, not later from motor-stage noise (PDF 49).
- The model is the first cognitive neural model with quantitative fits to both free and serial recall (PDF 52; the authors' claim, uncheckable here).

Limits the authors state: simplifying assumptions in the error model (noise applied once, omissions from fixed activations) (PDF 49); noise limited to cognitive working memory (PDF 54); rehearsal distributions from Tan and Ward (2000) are load-dependent but stochastic in ways the model approximates (PDF 47); the motor stage's positional coding in SMA/pre-SMA is not modeled (PDF 40); the learned association from cognitive to motor items is assumed, not modeled (PDF 36). The circuit by itself is not enough for sequential motor performance and needs the larger architecture (Figures 1 and 2) (PDF 54).

## Relations

Builds on: Grossberg (1973, 1980, 1988) for the winner-take-all network; Grossberg (1978a, 1978b) for Competitive Queuing; Bullock and Grossberg (1988a) for VITE; Felleman and Van Essen (1991) for hierarchical laminar connectivity; Averbeck et al. (2002, 2003a, 2003b) for macaque motor data; Henson et al. (1996) and Tan and Ward (2000) for the fitting data; Cowan et al. (1999), Murdoch (1960), Crannell and Parrish (1957), Baddeley and Hitch (1975) for simulated phenomena.

Contrasts with: Page and Norris (1998) and Farrell and Lewandowsky (2002) on end effects and primacy gradients; time-to-contact accounts (Bullock et al., 1999; Dessing et al., 2004, 2005; Jacobs and Bullock, 1998; Lee, 1976); pure temporal decay accounts are not discussed on these pages; the text that raises them comes after PDF 54.

Extends: Boardman and Bullock (1991), Houghton and Hartley (1996), Rhodes et al. (2004) for Competitive Queuing; Grossberg (2000a) for imagery and hallucination.

## Forward and backward references

Backward (defined earlier, not in this segment): Figure 2 and the LIST PARSE circuit (full_text, caption at about line 56); Figures 10a and 10b (about line 300); Figure 11 (about line 317); Figure 9 (about line 286). The model's overall structure is set out in Section 2 (cited at PDF 38 as "see Section 2"). The layer 4/layer 6 equations (2) and (3) are in the Appendix at full_text line 1380.

Forward (later parts depend on this segment):
- The fitted constants b = 0.7, e = 0.05, F = 1.25, noise variance 0.015 and omission threshold 0.165 are used by all cognitive simulations (PDF 53 and 54: "All parameters were identical for all cognitive simulations", PDF 50). Later simulations (Figure 16, full_text about line 562) reuse the Henson protocol; they are on pages after PDF 54.
- The text ends mid-sentence at PDF 54, continuing into "performance tasks" on the next segment, which also builds the wider architecture (Figures 1 and 2).
- The Section 5 results are the basis for later claims about span, bow and recency.

## Page log

page_view: p. 37 (PDF), printed 35: end of Section 3 text; the volitional gain run-in, laminar connectivity citations, no figure.
page_view: p. 38 (PDF), printed 36: Homolog run-in, Section 4.2 heading and opening text, no figure.
page_view: p. 39 (PDF), printed 37: Figure 13 (a) to (c) schematic with caption starting on this page.
page_view: p. 40 (PDF), printed 38: Figure 13 caption continuation and unheaded anatomical paragraph on lesions and prefrontal areas.
page_view: p. 41 (PDF), printed 39: Figure 14 (a) to (c) simulation traces, caption.
page_view: p. 42 (PDF), printed 40: Figure 14 caption continuation, Sequential Rehearsal of Motor Plans, Section 4.3 heading and opening text.
page_view: p. 43 (PDF), printed 41: Section 4.3 continuation (VITE, Three S's, basal ganglia), Section 4.4 and Coordinating paragraph.
page_view: p. 44 (PDF), printed 42: Four coordination requirements continuation; Distance and Speed Estimates Are Not Sufficient.
page_view: p. 45 (PDF), printed 43: Figure 15 (a) data and (b) internal estimates; Using Acceleration/Deceleration Estimates run-in.
page_view: p. 46 (PDF), printed 44: Acceleration/deceleration continuation; Section 5 heading; Variation in Simulation Protocol.
page_view: p. 47 (PDF), printed 45: IFR rehearsal protocol and probabilistic selection.
page_view: p. 48 (PDF), printed 46: Selection biology paragraph, Modality Effects, Error Simulation Assumptions opening.
page_view: p. 49 (PDF), printed 47: Error Simulation Assumptions body (noise, omissions, 100,000 samples).
page_view: p. 50 (PDF), printed 48: Primacy and Bowing; Cowan simulation; Henson parameter-fit statement.
page_view: p. 51 (PDF), printed 49: Bowing mechanism, layer 4 and layer 6 dynamics, volitional gain F effect on span.
page_view: p. 52 (PDF), printed 50: Bow predictions for super-span ISR; Figure 7 Tan and Ward IFR simulation text.
page_view: p. 53 (PDF), printed 51: Figure 7 caption panels, Error Type Distributions, grid search and fitted constants.
page_view: p. 54 (PDF), printed 52: Fill-in effects, List Length Effects (Figure 8a), Temporal Limitations (Figure 8c), plateau and chance; sentence cut at segment end.

Bibliography pages in this segment: none.

## Segment check

Counted: numbered or displayed equations on PDF 37 to 54: none. The text cites Appendix equations (2) and (3) only. Parameter tables: none. Figures printed on these pages: Figure 13 (PDF 39), Figure 14 (PDF 41), Figure 15 (PDF 45). Printed section headings: 4.2, 4.3, 4.4, 5, and the run-in headings (Working Memory Storage and Reset, A Homolog, Sequential Rehearsal, Distance and Speed, Using Acceleration/Deceleration, Variation in Simulation Protocol, Modality Effects, Error Simulation Assumptions, Primacy and Bowing, Error Type Distributions, List Length Effects, Temporal Limitations). The note covers all of them.

Added: nothing. Every page PDF 37 to 54 has a line in the Page log, so no page view was added.

Checked against the page image: Figure 14 on PDF 41 (V steps to 1 near time 35; G reaches 1 near time 39 to 40; S peaks near 38, 42, 46, 51, 55 and 59). Figure 15 on PDF 45 (panel (b) is a schematic trace, as the note says). Pages PDF 42, 47, 49, 51, 53 and 54 were rendered to sv-NN-NN.png in the pageimg folder and not yet viewed.

Corrected: Section 4.2 entry, "G gates read-out ... on during performance and off during the gating phases" (old) to "G gates read-out from cognitive to motor working memory on at recall times; the same GO that enables motor performance also gates off that read-out" (new). The text on PDF 38 (lines 88 to 92) says this, and "gating phases" has no source there.

Not completed: the 15-item accuracy sample. Only the Figure 14 and Figure 15 items above were checked against the image; the eight equation rows could not be checked because no equations appear on these pages.
