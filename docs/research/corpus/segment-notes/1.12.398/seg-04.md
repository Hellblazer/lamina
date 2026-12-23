# 1.12.398 segment 4 of 6: PDF pages 52 to 68 (printed pp. 51 to 67)

## Scope

PDF pages 52 to 68, printed pages 51 to 67. PDF page = printed page + 1. No bibliography pages in this segment.

Section headings as printed (PDF pages in brackets):
- 5. Data Simulations and Methods (52)
- 5.1 Serial Recall Simulations (52-53)
- 5.2 Modality Effects (53-54)
- 5.3 Primacy, Bowing and the Serial Position Performance Curve (54-55)
- 5.4 Error Type Distributions (55)
- 5.5 List Length Effects (55)
- 5.6 Temporal Limitations Upon Recall (55-56)
- 5.7 A Unified View of Free and Serial Recall: Same Working Memory, Different Selection Strategies (56-57)
- 5.8 Simplifying Assumptions and Simulation Protocol (58)
- 5.9 Self-normalizing Dynamics, Load Effects, and Rehearsal (58-59)
- 5.10 Bowing and the Serial Position Performance Curve (59-60)
- 5.11 Sequential Movement Neurophysiology (60-61)
- 5.12 Velocity and Acceleration Approximations (62)
- 5.13 Temporal Grouping Effects (62-63)
- 6. Conjunctive Coding of Order and Position (63)
- 6.1 Cognitive Data (63)
- 6.2 Neurophysiological Data (63-64)
- 6.3 Position Coding, Repeated Events, Numerical Estimation, and Sequence Prediction (64-68), with unnumbered subsections "Hypercolumns and Repeats", "Conjunctive Coding of Item, Order, and Position" (66) and "Context-sensitive avalanches" (68)

Paragraph on what this part does: it opens in the middle of the discussion of LIST PARSE's velocity-based timing (the end of a bell-shaped velocity argument, PDF 52, referring to Appendix equation (21)). It then gives the simulation section, which fits the cognitive working memory of LIST PARSE to serial recall, free recall, and sequential movement data, one protocol per data set, with the modular approach stated on PDF 52. Section 5.7 argues that serial and free recall share one working memory. Section 6 proposes that cells conjunctively code item, order and list position, using a number map (a Position-Threshold-Slope shift map) as a second input.

## Content by section

- 5 and 5.1 (PDF 52-53): Serial recall simulations use no rehearsal. Parameters b, e, F and the noise variance were fit by grid search to Henson et al. (1996, Experiment 1, Figure 6). The omission threshold (.165) was fit to Tan & Ward (2000, Experiment 1 fast condition, Figure 8). Order errors come from Gaussian noise added once to layer 6 activities Y_i, five s.t.u. after the recall cue; 100,000 noise trials are run, the largest item is taken first and zeroed to prevent perseveration. The authors justify the single-time noise by saying its error patterns are similar to those from continuous noise.
- 5.2 Modality Effects (53-54): Recency for auditory lists is attributed to a separate echoic buffer (Page & Norris, 1998; Crowder & Morton, 1968; Watkins & Watkins, 1980 for persistence over more than 4 s; Crowder, 1978 suffix effect). The last item is read out algorithmically from echoic memory in LIST PARSE and bypasses competition and noise.
- 5.3 (54-55): Contrasts LIST PARSE with end-effect accounts of ordinal models (Page & Norris, 1998; Farrell & Lewandowsky, 2002). Figure 6a simulates the serial position data of Cowan et al. (1999), lists of 3 to 8 items at 500 ms IOI with a visual distracter, against Figure 6b. The authors name the first item as the most significant departure: subjects recalled the first item of every list length perfectly, and the model does not reproduce this. Recency gradients are argued to be emergent, depending on list length, rehearsal schedule, volition and attention (Figure 12c).
- 5.4 (55): Simulation of Henson et al. (1996) six-item visual ISR error distributions, Figure 7. Fill-in effects are produced (Norris, Page & Baddeley, 1994).
- 5.5 (55): Figure 8a. List-length S-curve, Crannell & Parrish (1957, circles) and Baddeley & Hitch (1975, squares), lists of 5 to 10 items; only fully correct lists count.
- 5.6 (55-56): Delayed recall, Murdock (1960, 1961). Figure 8b data, Figure 8c simulation, 3-item lists, retention 1 to 24 s (1 s.t.u. = 100 ms). Plateau near 20% after about 9 s, against chance 16.7% for order.
- 5.7 (56-57): Claim that free and serial recall use the same working memory and differ only in selection and rehearsal strategy, following Grossberg (1978a, 1978b). Table 3 gives the two protocols. Dalezman (1976): recency is attenuated when free recall starts from the list beginning. Cowan, Saults, Elliott & Moreno (2002): nine-item lists recalled from the 1st, 4th or 7th item.
- 5.8 (58): Free recall (IFR) protocol. Tan & Ward (2000) fast condition, 1.25 s IOI, 12.5 s.t.u. Rehearsal re-presents an item at the midpoint between presentations. Two storage and rehearsal strategies are contrasted in Table 3 (serial recall clears cognitive WM to maximise differentiation; immediate free recall keeps items active and adds rehearsal to them, with noise to speed rehearsal).
- 5.9 (58-59): Load effects from self-normalisation, citing Sternberg et al. (1978), Grossberg (1978a), Boardman & Bullock (1991), Rhodes et al. (2004). 250 rehearsal orders per IFR trial set; 100,000 noise trials per activity set.
- 5.10 (59-60): Figure 9 (Tan & Ward, 2000, IFR). Recency arises because the final items are just above threshold, not because they are strongly active. Figure 9g: 12.5 s post-list delay attenuates recency. Continuous-distracter free recall, with F raised from 1.25 to 2 during 1.15 s distracter periods, gives stronger recency (Davelaar et al., 2005 dissociations not addressed).
- 5.11 (60-61): Motor WM and volition. Averbeck et al. (2002) copying task, sequences of length 3, 4 and 5, Figure 10b. Motor plan field F_i holds zero until the 25th s.t.u. and is loaded from cognitive WM; recall cue at the 35th s.t.u. Plan selection, VITE trajectory generator (named without a citation on these pages), feedback inhibition term. Monkey gradient differs from human gradient; parameters for the motor case (b = 2, e = .2, F = 15) were hand-chosen to fit the triangle sequence (Averbeck et al., 2002). Authors state they are agnostic as to why the shapes differ.
- 5.12 (62): Velocity and acceleration: internal DV(GO) and (B - A) are said to match the Averbeck et al. (2002) kinematics (Figure 16a vs 16b, figures not on these pages). Authors note the timing signal is really a deceleration (1 - acceleration).
- 5.13 (62-63): Temporal grouping (Ryan, 1969). Figure 17a: six-item list, 500 ms IOIs, extra 200 ms pause between items 3 and 4, simulated order errors by position. Figure 17b: IOIs of 5 (solid) and 10 (dashed) s.t.u. with no rehearsal, after Watkins, Neath & Sechler (1989). Predicted: longer IOIs reduce primacy and can improve the final items.
- 6.1 (63): Position effects in cognition: Henson (1998b) intrusions and protrusions; Conway & Christiansen (2001) repetition effect; spoonerisms.
- 6.2 (63-64): Neurophysiology of rank-order and conjunctive position cells, Averbeck et al. (2003a), Barone & Jacobs (1989), Funahashi et al. (1997), Inoue & Mikami (2006), Kermadi & Joseph (1995), Ninokura et al. (2003, 2004), Shima & Tanji (1998, 2000).
- 6.3 (64-68; "Hypercolumns and Repeats" and "Conjunctive Coding of Item, Order, and Position" on 67; "Context-sensitive avalanches" on 68): Proposal that a parietal/frontal number map (Dehaene, 1997; Nieder & Miller, 2004; Pesenti et al., 2000; Pinel et al., 1999; Rickard et al., 2000) supplies absolute position. Grossberg & Repin (2003) SpaN model is the source of the number map; Grossberg & Kuperstein (1986/1989) PTS shift map. Repetition is handled by STORE hypercolumns (Bradski, Carpenter & Grossberg, 1994). Predictive priming of a whole sequence starts from the context-sensitive avalanche concept (Grossberg, 1974, 1978a; Grossberg & Pepe, 1971; Grossberg, 1969), which the proposal extends: a list chunk primes the whole motor sequence, and the number map handles both repetition and prediction (PDF 66 to 68). The avalanche circuit alone does not code absolute position or repeats (PDF 67). A cross-bar alternative for one-dimensional features and place-value number codes (Grossberg & Repin, 2003) is offered.

## Architecture and mechanisms

- Cognitive working memory (Item and Order WM): shunting on-centre off-surround recurrent network with layer 4 normalisation and layer 6 output (Appendix eqs 2, 3). Competitive normalisation, compression over time, omission threshold for item errors (PDF 52-53).
- Motor working memory (motor plan field F_i): recurrent competitive field; GO signal and visual feedback from the eye movement preceding the arm movement contrast-enhance the primacy gradient (term sum_{k != i} E_k, PDF 61). Plan selection S_i, threshold, feedback inhibition suppresses the chosen plan (term 100[S_i - .5]+, PDF 61), VITE trajectory generator, target position T_i. Volitional GO and rehearsal signal V_m (PDF 61, referring to Figures 2 and 14).
- Rehearsal gate R, read from velocity-based signals: activity B excites R, activity A inhibits it; (B - A) gates rehearsal (PDF 52, Appendix eq. 21).
- Echoic memory buffer for last audible item (PDF 53-54).
- Number map: Successive transient sensory signals integrate to an integrator amplitude, which gives a uniform input to a PTS shift map of transfer functions with variable thresholds and slopes. Position is read from the peak (Figure 18, PDF 65).
- Sensory and motor working memories built as hypercolumns of item cells, conjunctively coded with position; sensory list chunks (adaptive filter) prime motor WM (attentive prime) (Figure 18, PDF 65-66).
- Cross-bar conjunctive circuit alternative (PDF 68).

## Equations

No numbered or displayed equations are printed on these pages. The appendix equations are referred to by number (eqs 2, 3, 9, 10, 14, 15, 21) and their content is not printed here. Two in-text terms are given:

| Label as printed | What it defines | Transcribed from image | Variables | PDF page |
|---|---|---|---|---|
| In-text term, "Appendix Equation (10)" | Visual-feedback contrast term in the motor plan field | sum over k != i of E_k | E_k: eye-movement feedback signal; k, i: plan indices | 61 |
| In-text term, "Appendix Equation (9)" | Feedback inhibition from selection to field (prevents perseveration) | 100[S_i - .5]+ | S_i: plan selection activity; [.]+: rectification | 61 |

## Parameters

Printed values on these pages:

1. b = .2, cognitive WM, serial recall and free recall (Table 3, PDF 57)
2. e = .05, cognitive WM, serial and free recall (Table 3, PDF 57)
3. F = 1.25, cognitive WM, serial and free recall (Table 3, PDF 57); raised to F = 2 during 1.15 s distracter periods (PDF 60)
4. Output (omission) threshold .165 (PDF 52, 57, 59; Table 3 recall protocol)
5. Gaussian noise variance .015, layer 6 order-error sims (PDF 52, 53; text of 5.1 says it was fit)
6. Gaussian noise variance .23, recall protocol in Table 3 (PDF 57). This conflicts with item 5 as printed; the two values are not reconciled in the text.
7. Item presentation: 1 s.t.u. duration, magnitude .1 (Table 3, PDF 57; 5.8 PDF 58)
8. Serial recall IOI 500 ms = 5 s.t.u. (Table 3; PDF 57; 5.4 PDF 55)
9. Free recall IOI 1250 ms = 12.5 s.t.u. (Table 3; 5.8 PDF 58); rehearsal re-presentation at 6.25 s.t.u. (PDF 58)
10. Selection threshold .5 for re-presentation (Table 3 free recall, PDF 57)
11. Re-presentation selection noise uniform on [0, .2] (Table 3)
12. Recall activity recorded 5 s.t.u. after task (Table 3; 5.1 PDF 53)
13. Recall noise trials 100,000; rehearsal orders 250 (Table 3; 5.9 PDF 59)
14. Post-list delay 12.5 s (PDF 59)
15. Distracter periods 1.15 s after 100 ms item presentations (PDF 60)
16. Retention intervals 1 to 24 s, 1 s.t.u. = 100 ms (PDF 56); plateau about 20%; chance 16.7% (1 in 6 orders) (PDF 56)
17. Extra pause of 200 ms between items 3 and 4 (IOI 7 s.t.u.), other IOIs 5 s.t.u. (Figure 17a, PDF 62)
18. IOIs 5 and 10 s.t.u. for 6-item lists with no rehearsal (Figure 17b, PDF 63; text at PDF 63)
19. Cognitive WM variables b = 2, e = .2, F = 15 (Appendix eqs 2-3), hand-chosen to fit the motor plan gradient F_i for the triangle sequence in Averbeck et al. (2002), then used for the 3-, 4- and 5-item sequences (PDF 61). Not the Table 3 cognitive WM values in item 1 to 3.
20. Motor WM activities held at zero until the 25th s.t.u.; recall cue at the 35th s.t.u. (PDF 60-61)
21. Serial position lists: 3 to 8 items at 500 ms IOI (Cowan et al., 1999; PDF 54); 5 to 10 items (Crannell & Parrish, 1957; PDF 55); 9 items with recall cued at 1st, 4th or 7th item (Cowan et al., 2002; PDF 58); 3 items (Murdock, PDF 56); 6 items (Henson et al., 1996, PDF 55)
22. Sequences of length 3, 4 and 5 (Averbeck et al., 2002 sims, PDF 60)

## Figures and tables

- Table 3, Simulation procedures for serial and free recall tasks (PDF 57). Table, transcribed in full in Parameters above.
- Figure 17, order errors by serial position, six-item lists (PDF 62 graphs, caption PDF 63). Simulation: (a) 200 ms pause between items 3 and 4; (b) IOIs of 5 and 10 s.t.u.
- Figure 18, circuit for conjunctive item, order and position coding (PDF 65). Schematic, no simulation; numbered circles are hypercolumns at illustrative positions 1 to 4; bar graph shows integrator amplitude.

Figures 6 to 10, 12, 14, 16 are cited on these pages but printed elsewhere in the document; not on these pages.

## Simulations

- S1, serial recall, Henson et al. (1996) Exp. 1 fit (5.1, PDF 52-53): no rehearsal, IOI 5 s.t.u., six-item lists, noise at 5 s.t.u. after cue, 100,000 trials. Fitted b, e, F, noise variance and threshold. Reports order and item errors in Figures 6-7.
- S2, serial position, Cowan et al. (1999) (5.3, PDF 54): 3-8 item lists, 500 ms IOI, last item read from echoic store. Figure 6a vs 6b; close match, except the first item, which subjects recalled perfectly and the model does not.
- S3, error-type distribution, Henson et al. (1996) (5.4, PDF 55): Figure 7; fill-in effects reproduced.
- S4, list length, Crannell & Parrish (1957) and Baddeley & Hitch (1975) (5.5, PDF 55): Figure 8a; 5-10 items, whole-list correctness.
- S5, unrehearsed retention, Murdock (1961) (5.6, PDF 55-56): 3-item lists, 1-24 s delay, Figure 8c; plateau near 20%.
- S6, free recall with rehearsal, Tan & Ward (2000) fast condition (5.8-5.10, PDF 58-60): 12.5 s.t.u. IOI; 250 rehearsal orders; Figure 9. Reports the recency mechanism (9a-9f); delayed recall (9g, 12.5 s delay); continuous-distracter recall (F raised to 2).
- S7, sequential motor plan, Averbeck et al. (2002) copying task (5.11, PDF 60-61): sequences of 3, 4, 5; Figure 10b; plan field loaded at 25 s.t.u.; recall cue at 35 s.t.u.
- S8, velocity and acceleration timing (5.12, PDF 62): comparison of internal signals with Figure 16a kinematics; no separate protocol given.
- S9, temporal grouping with a 200 ms pause, 6-item lists (5.13, Figure 17a, PDF 62).
- S10, extended IOI with no rehearsal, 6-item lists, IOI 10 s.t.u. (5.13, Figure 17b, PDF 62).

## Claims, predictions, limits

Stated by the authors in these pages:
- End effects do not fully explain recency; extended recency gradients emerge from cognitive WM dynamics (5.3, PDF 54).
- Several factors are argued to create the serial vs free recall differences; rehearsal strategy is "one such factor" and may account for some of them, with recall order a possible large source (5.7, PDF 56-57). The separate-working-memory claim is the authors' proposal, not a demonstrated result.
- Dalezman (1976) finding, cited as consistent with the view: recency is attenuated when recall starts at the list beginning (PDF 56-57).
- Longer IOIs with no rehearsal can improve the final items' order encoding, against pure decay accounts (5.13, PDF 63).
- Positional coding is proposed to come from number maps. The proposal is offered as the basis for protrusions and spoonerisms, which models without explicit position coding have not simulated (6.1, 6.3, PDF 63-65).
- Limits stated: noise simplified to one time point; no LTM-STM interactions included (5.10, PDF 60); the monkey and human motor/cognitive gradients differ and the cause is not identified (5.11, PDF 61); the motor parameters were hand-fit; the model makes no claim about the order of multiple rehearsals beyond the first (5.8, PDF 58); the Davelaar et al. (2005) dissociations are not explained (5.10, PDF 60); prefrontal hypercolumns with number-order constraints "may exist" by analogy with visual and orbitofrontal cortex (6.3, PDF 68).
- Models without explicit position coding have not simulated protrusions and spoonerisms (6.1, PDF 63).

## Relations

Builds on: Grossberg (1978a, 1978b) item-and-order WM and ART for list chunks (5.7, PDF 56); Grossberg (1973, 1980) recurrent competitive field (5.11, PDF 60); Grossberg (1969, 1974, 1978a), Grossberg & Pepe (1971) avalanche and serial-learning models (6.3, PDF 66, 68); Bradski, Carpenter & Grossberg (1994) STORE (6.3, PDF 66); Grossberg & Kuperstein (1986/1989) PTS shift map (6.3, PDF 65); Grossberg & Repin (2003) SpaN number model (6.3, PDF 64-67); Bullock et al. (1999) time-to-contact anticipation (5.12, PDF 52); Bullock, Grossberg & Guenther (1993) babbling-based sensorimotor loop (5.2, PDF 54). The VITE trajectory generator (5.11, PDF 61) is named without a citation on these pages.

Contrasts with: Page & Norris (1998) and Farrell & Lewandowsky (2002), ordinal models that attribute recency to end effects (5.3, PDF 54); Norris, Page & Baddeley (1994) fill-in (5.4, PDF 55); Watkins & Watkins (1980) and Crowder (1978) on echoic persistence (5.2, PDF 53).

Data sources simulated: Henson et al. (1996); Tan & Ward (2000); Cowan et al. (1999); Cowan, Saults, Elliott & Moreno (2002); Crannell & Parrish (1957); Baddeley & Hitch (1975); Murdock (1960, 1961); Averbeck et al. (2002, 2003a, 2003b); Dalezman (1976); Watkins, Neath & Sechler (1989); Ryan (1969); Klein et al. (2005) (5.3 PDF 54, 5.7 PDF 57).

## Forward and backward references

- Appendix equations (2), (3): cognitive WM and layer 4/6 dynamics, defining b, e, F, V_c. Defined in the Appendix, not on these pages; I did not locate their page in full_text. Used on PDF 52-61.
- Appendix equation (9) (feedback inhibition, 100[S_i - .5]+) and (10) (sum E_k contrast): defined in the Appendix (PDF 61 refers to them). Not located in full_text.
- Appendix equation (14) (plan selection) and (15) (VITE target): referenced on PDF 61.
- Appendix equation (21): rehearsal gate R from B - A, referenced on PDF 52.
- Appendix Section A.2: item presentation protocol and rehearsal algorithm, referenced on PDF 52 and 58.
- Section 4.4.3 (velocity estimates) referenced on PDF 62.
- Section 3.2, 3.9 and 3.14 (earlier sections), Sections 2.4, 2.5 (earlier), and Figure 12 (earlier pages), Figures 2 and 14 (earlier), Figure 16a (later or earlier, not on these pages), and Figure 10 (earlier) are referenced on these pages.
- Later parts: the Appendix supplies every equation used in 5.x and 6.x; eqs 2-3, 9, 10, 14 and 15 are cited on PDF 60 to 61, and their content is not printed in this segment. Section 6 is said to be the basis for future conjunctive-cell models (6, PDF 63).

## Page log

- page_view: p. 52 (PDF) — printed p. 51: end of velocity/rehearsal argument; Section 5 intro; 5.1 serial recall simulation protocol start.
- page_view: p. 53 — printed p. 52: 5.1 continued (noise, 100,000 trials); 5.2 modality effects start.
- page_view: p. 54 — printed p. 53: 5.2 continued; 5.3 primacy and bowing (Figure 6 discussion).
- page_view: p. 55 — printed p. 54: 5.3 continued; 5.4 error-type distributions; 5.5 list length; 5.6 start.
- page_view: p. 56 — printed p. 55: 5.6 continued (Murdock); 5.7 unified view start.
- page_view: p. 57 — printed p. 56: Table 3 (simulation procedures), Dalezman (1976). Table rendered at -r 200.
- page_view: p. 58 — printed p. 57: Cowan et al. (2002); 5.8 simplifying assumptions and simulation protocol.
- page_view: p. 59 — printed p. 58: 5.9 load effects and rehearsal begin on the previous page; 5.10 bowing begins on this page.
- page_view: p. 60 — printed p. 59: 5.10 continued (delay and distracter); 5.11 begins.
- page_view: p. 61 — printed p. 60: 5.11 continued; equation fragments sum E_k and 100[S_i - .5]+ in text. Rendered at -r 200.
- page_view: p. 62 — printed p. 61: 5.12 velocity and acceleration; 5.13 temporal grouping; Figure 17 panels (a) and (b).
- page_view: p. 63 — printed p. 62: Figure 17 caption; 5.13 end; section 6, 6.1 and 6.2 start. Rendered at -r 200.
- page_view: p. 64 — printed p. 63: 6.2 end; 6.3 number maps and SpaN model.
- page_view: p. 65 — printed p. 64: 6.3 continued; PTS shift map; Figure 18 schematic with caption. Rendered at -r 200.
- page_view: p. 66 — printed p. 65: 6.3 continued; STORE hypercolumns, conjunctive coding of item, order and position.
- page_view: p. 67 — printed p. 66: 6.3 continued; "Hypercolumns and Repeats" (STORE); "Conjunctive Coding of Item, Order, and Position"; start of the multiplexed-hypercolumn question.
- page_view: p. 68 — printed p. 67: 6.3 continued; multiplexed hypercolumns in visual and orbitofrontal cortex; cross-bar circuit; place-value codes; "Context-sensitive avalanches". No bibliography on this page.

## Segment check

Counted: 18 numbered section headings (5 to 5.13, 6, 6.1 to 6.3) and 3 unnumbered 6.3 subsections; 2 equation fragments printed in text on PDF 61 (sum over k != i of E_k; 100[S_i - .5]+); 1 parameter table (Table 3, PDF 57); 2 figures (Figure 17, PDF 63; Figure 18, PDF 65). Rendered and read PDF 57 (Table 3) and PDF 65 (Figure 18). Page log covers every page 52 to 68.

Added: nothing missing from the note's rows. Table 3's rehearsal protocol steps are only partly in the note: the free recall steps (uniform draw in [0, 1] against the expected rehearsal count from Figure 7b; re-presentation excluding the current IOI, maximum sum above .5) and the serial recall reset of V_c are summarised, not transcribed.

Checked against page image or text layer (about 20 items): equations 9 and 10 terms (PDF 61); parameters 1 to 3, 4, 5, 6, 9, 14, 16, 19; Table 3 values (PDF 57); Figure 18 caption and bar graph (PDF 65); Figure 17 caption (PDF 63); section pages for 5.2, 5.3, 5.7, 5.8, 5.11, 6.3.

Corrected (old to new):
- 5.8 page span: (57-58) to (58).
- Cross-bar circuit page: PDF 67 to PDF 68.
- "Hypercolumns and Repeats" and "Conjunctive Coding of Item, Order, and Position": PDF 66 to PDF 67. "Context-sensitive avalanches" stays PDF 68.
- Prefrontal hypercolumn statement: "a prediction, not tested (PDF 67)" to "may exist by analogy (PDF 68)".
- Parameter 4 threshold pages: PDF 58 to PDF 59 (line 400).
- Parameter 5 noise .015 page: PDF 53 to PDF 52, 53.
- Parameter 18 Figure 17b: PDF 62 to PDF 63.
- Parameter 20 motor timing: PDF 61 to PDF 60-61.
- Claim on serial vs free recall: "Subject rehearsal strategy ... explains most ... differences" to "several factors ... rehearsal may account for some; the separate working memory is the authors' proposal".
- Dalezman: "predicted" to "finding, cited as consistent with the view".
- Page log p. 59 and p. 67/68 descriptions adjusted to the actual page contents.
