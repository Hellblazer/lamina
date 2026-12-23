# Grossberg & Pearson (2008), LIST PARSE, segment 4 of 6: PDF pages 55 to 72

## Scope

PDF pages 55 to 72 (printed pages 53 to 70). Section 5.3 through Section 7.2.1. The start of Section 5.2 sits on the page before this segment. The bibliography starts on PDF page 78, outside this segment. Nothing on pages 55 to 72 is bibliography.

This part reports the cognitive simulations (immediate serial recall, error types, list length, delay, free recall) and the motor simulations (monkey copying, kinematics, temporal grouping). It then gives the unsimulated extension to conjunctive coding of item, order and position (Section 6), and a comparison with free-recall and serial-recall model families (Section 7).

## Section headings with PDF pages

- 5.3 Primacy, Bowing and the Serial Position Performance Curve (PDF 55)
- 5.4 Error Type Distributions (PDF 56)
- 5.5 List Length Effects (PDF 56)
- 5.6 Temporal Limitations Upon Recall (PDF 56)
- 5.7 A Unified View of Free and Serial Recall: Same Working Memory, Different Selection Strategies (PDF 57)
- 5.8 Simplifying Assumptions and Simulation Protocol (PDF 59)
- 5.9 Self-normalizing Dynamics, Load Effects, and Rehearsal (PDF 59)
- 5.10 Bowing and the Serial Position Performance Curve (PDF 60)
- 5.11 Sequential Movement Neurophysiology (PDF 61)
- 5.12 Velocity and Acceleration Approximations (PDF 63)
- 5.13 Temporal Grouping Effects (PDF 63)
- 6 Conjunctive Coding of Order and Position (PDF 64), with 6.1 Cognitive Data (PDF 64), 6.2 Neurophysiological Data (PDF 64), 6.3 Position Coding, Repeated Events, Numerical Estimation, and Sequence Prediction (PDF 65), 6.4 Reset Events and Positional Codes (PDF 70), 6.5 Spoonerisms and Other Positional Errors (PDF 70)
- 7 Comparative Analysis of Working Memory Models (PDF 71), with 7.1 Free Recall Models: Distinctiveness and Dual-Store Models (PDF 71), 7.2 Serial Recall Models (PDF 72), 7.2.1 Associative Chaining Theories (PDF 72)

## Content by section

Section 5.3 argues against end-effect accounts of order-error bowing. Most ordinal models (Farrell and Lewandowsky 2002; Page and Norris 1998) assume a primacy gradient and attribute the reduced order error at both ends to end effects. LIST PARSE says its working memory gradients are emergent from network interactions over real-time presentation, so recency can extend past one or two items. The text compares its simulation of Cowan et al. (1999) Figure 6b with the fit to Henson et al. (1996). The model matches the data for all list lengths. The largest departure is that subject performance on the first item was perfect at every list length, and the model's first item falls short. The authors propose that covert rehearsal in the two-second retention interval of Cowan et al. (1999) could explain it.

Section 5.4 reports the Henson et al. (1996) Experiment 1 simulation (six visual letters, 500 ms IOI, written recall). Figure 7 is the error-type distribution. These data fix the free parameters of Appendix equations (2) and (3) and the noise variance. Gaussian noise raises interchanges between neighbouring positions. Fill-in effects follow from a primacy gradient that survives when a later item wrongly takes the largest activity.

Section 5.5 describes the list-length simulation (Figure 8a; Crannell and Parrish 1957; Baddeley and Hitch 1975). Lists of 5 to 10 items were simulated, and a trial counted as correct only if every item was recalled in its correct position. The authors give three causes for the longer-list errors: normalisation in layer 4 lowers the activity of stored items and raises omissions in layer 6, more items allow more interchanges, and a longer presentation spreads the early-item activities together (Figure 12a).

Section 5.6 reports the unrehearsed delay simulation for three-item lists (Murdock 1961; Figure 8b data, Figure 8c simulation). Retention runs from 1 to 24 s. Performance plateaus near 20 per cent after about 9 s in both data and model. The text gives chance as 16.7 per cent (1 of 6 orders), and says the plateau arises because item activities become similar enough that noise decides order.

Section 5.7 holds that serial and free recall share one working memory and differ in rehearsal and selection strategy. The text argues that differences in IOI, item count and error definition, plus uncontrolled rehearsal, produce the differing serial position curves. Dalezman (1976) is cited for recency being lost when recall starts at the list beginning. Cowan et al. (2002) is cited for recall cued at items 1, 4 or 7 of nine.

Section 5.8 gives the protocol (Table 3, PDF 58). Free recall uses a 12.5 s.t.u. IOI (Tan and Ward 2000, fast condition). A rehearsal is a re-presentation of the rehearsed item, placed at the midpoint between two new items. Serial recall has no rehearsal and clears cognitive WM by reducing Vc. Free recall adds noise to the rehearsal selection. Section 5.9 explains load latency by self-normalisation, citing Sternberg et al. (1978), Grossberg (1978a), Boardman and Bullock (1991) and Rhodes et al. (2004). It runs 250 stochastic rehearsal trials and 100,000 noise trials per activity set.

Section 5.10 explains the bowed free-recall curve of Tan and Ward (2000) (Figure 9). The recency peak comes from final items that are just above threshold at recall onset, not from high activity. Figure 9g adds a 12.5 s post-list delay, which removes recency more than primacy. Continuous distracters (1.15 s between 100 ms items, F raised from 1.25 to 2) give stronger recency than delayed recall. The authors cite Davelaar et al. (2005) for dissociations they do not attempt to explain.

Section 5.11 applies the motor circuit to Averbeck et al. (2002) monkey copying (Figure 10). Cognitive WM runs at IOI 5 s.t.u. for sequences of three, four and five items, and the motor field F_i is held at zero until the 25th s.t.u. The recall cue comes at the 35th. The primacy gradient is contrast-enhanced by the GO signal and by eye-movement feedback (Averbeck et al. 2003a). Plan selection then feeds the VITE trajectory generator. The cognitive WM parameters for the monkey gradient (b = 2, e = 0.2, F = 15) were hand-chosen on the triangle and reused for the other shapes. The text says these differ from the human fit and gives three possible reasons without choosing one.

Section 5.12 compares internal velocity [DV]+GO and deceleration (B minus A) with monkey kinematics (Figure 16). The text notes that the rehearsal-timing signal is a deceleration (1 minus acceleration), while the figure plots acceleration.

Section 5.13 gives the temporal grouping account (Ryan 1969). A 200 ms pause between items three and four (IOI 7 s.t.u. in Figure 17a) raises order errors within groups, and bows form within each group. Figure 17b (IOI 5 and 10 s.t.u., no rehearsal) predicts that longer IOIs reduce primacy and may help the final items. The authors call this a prediction.

Section 6 proposes that conjunctive coding of item, order and absolute position comes from two networks: a repeat-capable item and order working memory (STORE; Bradski, Carpenter and Grossberg 1994), and a number map (SpaN; Grossberg and Repin 2003) with a PTS shift map (Grossberg and Kuperstein 1986/1989). Figure 18 is the circuit. Section 6.1 lists cognitive data (protrusions; spoonerisms; Conway and Christiansen 2001). Section 6.2 covers rank-order and conjunctive cells in neurophysiology. Section 6.3 proposes that number maps supply the positional input. Section 6.4 says each item needs a reset event to update the integrator. Section 6.5 explains spoonerisms by several list chunks, number-line outputs and inhibition of return. None of Section 6 is simulated.

Section 7.1 compares LIST PARSE with temporal distinctiveness models (Tan and Ward 2000 ratio rule), with the dual-store models of Davelaar et al. (2005, 2006), and with SAM, ACT-R and Howard and Kahana. The text says LIST PARSE lacks inter-item associations and episodic context, so it does not simulate the lag-recency effect. Section 7.2 sorts serial recall models into associative chaining, positional and ordinal schools. Section 7.2.1 argues against chaining, citing Lashley (1951) on typing errors and response timing.

## Architecture and mechanisms

Cognitive WM (Sections 5.8 and 5.11). Used with b = 0.2, e = 0.05, F = 1.25 for serial and free recall (Table 3, PDF 58), and with b = 2, e = 0.2, F = 15 for the monkey gradient (PDF 62). Clearing cognitive WM is done by reducing the volitional signal Vc, which raises F (PDF 59). Layer 4 normalisation and layer 6 omissions are named in Section 5.5 (PDF 56). The layer equations are in Section 4.1 and the appendix, which are not on these pages.

Motor WM (Section 5.11, PDF 62). A recurrent competitive field of motor plans. A volitional GO signal increases the contrast enhancement of the primed item. An eye-movement feedback term (sum over k not equal to i of E_k, Appendix equation 10) adds to it. Self-inhibition 100[S_i minus 0.5]+ from the plan selection field S_i (Appendix equation 9) stops perseveration. The selected plan feeds the VITE target T_i (Appendix equation 15). Rehearsal timing uses the internal velocity estimate [DV]+GO and the deceleration (B minus A), cited to Section 4.4.3 (PDF 63).

List chunks in layer 2/3 are command cells that prime the motor plans (6.3, PDF 70). A masking field of list chunks, with several chunks active at once, is cited to Section 2.4 (6.5, PDF 70). Inter-chunk associations are not modelled (6.3 and 7.1).

Sensory and motor WM hypercolumns with a list chunk between them (Figure 18, PDF 66). Each hypercolumn is drawn with the numbers 1 to 4 around it; the caption gives positions 1 to 4 for illustration only. The list chunk links sensory WM (adaptive filter) to motor WM (attentive prime). A number map with transfer functions of variable threshold and slope, a uniform input and an integrator supplies position. The figure is a schematic.

Number map and PTS shift map (6.3, PDF 65 and 66). The uniform input grows with the number of transient events, and the peak of maximal sensitivity shifts right as the total input grows. Section 6.4 says that if a reset event (fixation, or the end of a movement) gives a transient burst to the integrator, the number map count rises by one. Whether such events supply that input is raised as a question and not answered (PDF 70). Not simulated.

## Equations

No numbered equations appear on pages 55 to 72. The two displayed terms below sit in running text and refer to appendix equations. They are listed so the Appendix references can be traced.

| Label as printed | What it defines | Equation transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| Unnumbered term, referring to Appendix equation (10) | Feedback and attention term in the motor plan field, enhancing the primed item | Sum over k not equal to i of E_k | E_k: feedback signal from item k; k: index over other plans | 62 |
| Unnumbered term, referring to Appendix equation (9) | Feedback inhibition from plan selection field onto motor plan field | 100 [S_i minus 0.5]+ | S_i: plan selection activity; 0.5: constant in the rectified term (the text does not name it); [ ]+: rectification | 62 |

## Parameters

Every constant given a value on these pages, with its page and use.

1. Serial recall IOI, 500 ms (5 s.t.u.). PDF 56 (Section 5.4) and 58 (Table 3). Serial recall simulations.
2. Free recall IOI, 1250 ms (12.5 s.t.u.). PDF 58 (Table 3) and 59 (Section 5.8). Free recall simulations.
3. Item presentation duration, 1 s.t.u. (100 ms). PDF 58 (Table 3) and 59. All simulations.
4. Item magnitude I_i, 0.1. PDF 58 (Table 3) and 59. All simulations.
5. Cognitive WM b, 0.2. PDF 58 (Table 3). Serial and free recall.
6. Cognitive WM e, 0.05. PDF 58 (Table 3). Serial and free recall.
7. Cognitive WM F, 1.25. PDF 58 (Table 3) and 61 (baseline for the distracter case). Serial and free recall.
8. Cognitive WM F during distracter periods, 2. PDF 61 (Section 5.10). Continuous-distracter simulation.
9. Re-presentation time, 6.25 s.t.u. after the most recent item onset. PDF 59 (Section 5.8). Free recall rehearsal.
10. Rehearsal selection noise, uniform on [0, 0.2]. PDF 58 (Table 3). Free recall rehearsal.
11. Rehearsal selection threshold, 0.5. PDF 58 (Table 3). Free recall rehearsal.
12. Recall readout, activity recorded 5 s.t.u. after the task. PDF 58 (Table 3). Both recall protocols.
13. Gaussian noise, mean 0, variance 0.23. PDF 58 (Table 3); Section 5.4 (PDF 56) says the variance was fitted. Both recall protocols.
14. Output (omission) threshold, 0.165. PDF 58 (Table 3) and 60 (Section 5.9). Both recall protocols.
15. Noise trials per activity set, 100,000. PDF 58 (Table 3) and 60. Both recall protocols.
16. Rehearsal orders per free-recall simulation, 250. PDF 58 (Table 3) and 60 (Section 5.9).
17. Post-list delay in Figure 9g, 12.5 s (125 s.t.u.). PDF 60 (Section 5.10). Delayed free recall.
18. Distracter period between items, 1.15 s. PDF 61 (Section 5.10). Continuous-distracter free recall.
19. List lengths simulated for list-length effects, 5 to 10 items. PDF 56 (Section 5.5).
20. Unrehearsed retention intervals for three-item lists, 1 to 24 s. PDF 57 (Section 5.6).
21. Motor field F_i held at zero until the 25th s.t.u. PDF 61 (Section 5.11). Monkey simulation.
22. Recall cue for the motor simulation, 35th s.t.u. PDF 62 (Section 5.11). Monkey simulation.
23. Motor sequence lengths, 3, 4 and 5 items, IOI 5 s.t.u. PDF 61 (Section 5.11). Monkey simulation.
24. Cognitive WM b for the monkey gradient, 2. PDF 62 (Section 5.11). Monkey simulation.
25. Cognitive WM e for the monkey gradient, 0.2. PDF 62 (Section 5.11). Monkey simulation.
26. Cognitive WM F for the monkey gradient, 15. PDF 62 (Section 5.11). Monkey simulation.
27. Temporal grouping pause in Figure 17a, 200 ms (IOI 7 s.t.u.) between items 3 and 4; other IOIs 5 s.t.u.; six-item list. PDF 63 (Section 5.13) and 64 (caption).
28. Figure 17b IOIs, 5 and 10 s.t.u., six-item lists, no rehearsal. PDF 64 (caption).

The text also gives 16.7 per cent (chance for three-item order) and about 20 per cent (plateau), both on PDF 57. These are results, not parameters, and are not counted.

## Figures and tables

- Table 3 (PDF 58): simulation procedures for serial and free recall. Its values are the parameters 1 to 13 above.
- Figure 17 (panels a and b on PDF 63; caption on PDF 64). Panel (a): simulated order-error proportion by serial position, six-item lists, 200 ms pause between items 3 and 4. Panel (b): the same measure for IOIs of 5 and 10 s.t.u., no rehearsal. Both are simulations. The y-axis reads percent correct, though the caption calls the measure order errors.
- Figure 18 (PDF 66, caption on PDF 66): schematic of sensory and motor WM hypercolumns, list chunk and number map.

Figures cited on these pages but outside them: 2, 6, 7, 8, 9, 10, 11, 12, 14, 16. Their pages are outside this segment, except that Figure 8 and Figure 9 are described in text here.

## Simulations

1. Figure 7 (Henson et al. 1996; 5.4, PDF 56): six visual letters, 500 ms IOI, written recall, no rehearsal. Reports error-type probabilities and serial position curves. Parameters fitted to these data.
2. Figure 8a (Crannell and Parrish 1957; Baddeley and Hitch 1975; 5.5, PDF 56): lists of 5 to 10 items, whole-list correct recall. Reports an S-shaped decline with length.
3. Figure 8c (Murdock 1961; 5.6, PDF 57): three-item lists, retention 1 to 24 s, whole-list correct recall. Reports a plateau near 20 per cent after about 9 s.
4. Figure 9a to 9f (Tan and Ward 2000, fast condition; 5.8 to 5.10, PDF 59 to 60): 12.5 s.t.u. IOI, stochastic rehearsal, 250 rehearsal orders, 100,000 noise trials per set. Reports average activity, recall probability by serial position, rehearsal counts and rehearsal timing.
5. Figure 9g, dotted curve (5.10, PDF 60): as in 4, plus a 12.5 s post-list delay with no rehearsal. Reports loss of recency against the solid curve.
6. Figure 9g, dash-dot curve (5.10, PDF 61): as in 5, plus 1.15 s distracter periods with F set to 2. Reports stronger recency than in 5. The text calls it a demonstration and does not fit it to data.
7. Figure 10b (Averbeck et al. 2002; 5.11, PDF 61 to 62): motor plan field for three-, four- and five-item sequences, IOI 5 s.t.u., read at the marked time. Reports the motor primacy gradient next to the monkey population data of Figure 10a. The cognitive WM parameters were hand-chosen on the triangle.
8. Figure 16b (Averbeck et al. 2002; 5.12, PDF 63): internal velocity and deceleration estimates against monkey kinematics (Figure 16a). The text reports a close match.
9. Figure 17a (Ryan 1969; 5.13, PDF 63): six-item list with a 200 ms pause between items 3 and 4. Reports percent correct by serial position (y-axis label, PDF 63; the caption calls the measure order errors).
10. Figure 17b (5.13, PDF 63 to 64): six-item list with 5 and 10 s.t.u. IOIs, no rehearsal. Reports percent correct by serial position (y-axis label, PDF 63). A prediction, not fitted to data.

## Claims, predictions and limits

Claims stated on these pages: working memory gradients are emergent, so recency beyond one or two items does not need end effects alone (5.3); recency and bowing in free recall come from the same working memory as serial recall, with different rehearsal strategies (5.7); LIST PARSE is offered as the first neural explanation of the Tan and Ward (2000) ratio rule that the authors know of (7.1); item, order and absolute position can be coded conjunctively by a repeat-capable item and order network with a number map (6.3).

Predictions: serial recall with long IOIs and no rehearsal reduces primacy and may improve the final items (5.13, Figure 17b). Unrehearsed delays hurt order retention more than item retention for sub-span lists (5.6). The sum-of-feedback term supports contrast enhancement of the primed item before its first movement (5.11, PDF 62).

Limits the authors state: no inter-item associations or episodic cues, so the lag-recency effect and other associative free-recall data are not simulated (7.1). Section 6 is not simulated (6.3). The monkey and human fits use different cognitive WM parameters, and the authors offer three reasons without choosing (5.11). The first item in Cowan et al. (1999) departs from the fit, and the authors attribute this to possible covert rehearsal (5.3). Free-recall rehearsal is a modelling choice, and LIST PARSE makes no claim about the order of later rehearsals (5.8).

## Relations

Builds on: STORE Item and Order model (Bradski, Carpenter and Grossberg 1994); context-sensitive avalanche (Grossberg 1974, 1978a); ART (Grossberg 1978a, 1978b); SpaN (Grossberg and Repin 2003); PTS shift map (Grossberg and Kuperstein 1986/1989); CogEM (Section 2.2, Figure 3); recurrent competitive field (Grossberg 1973, 1980). The VITE trajectory generator is named without a citation on these pages.

Contrasts with: associative chaining (TODAM, Lewandowsky and Murdock 1989; Jordan 1986; Elman 1990; Botvinick and Plaut 2006a, 2006b); ordinal models (Page and Norris 1998; Farrell and Lewandowsky 2002); temporal distinctiveness (Tan and Ward 2000; Howard and Kahana 2002; Murdock 1960); dual-store models (Davelaar et al. 2005, 2006); SAM (Raaijmakers and Shiffrin 1980); ACT-R (Anderson et al. 1997, 1998).

Extends: Grossberg (1978a) for load latency in self-normalising dynamics; Averbeck et al. (2002, 2003a, 2003b) for the monkey data. Same shunting competition as Chey, Grossberg and Mingolla (1997), Cisek (2006) and Usher and McClelland (2001), who use it to describe the time course of perceptual and motor choice (5.11, PDF 61).

## Forward and backward references

Appendix equations cited here: (2) and (3), which define the cognitive WM and volitional gain and carry the free parameters fitted to Figure 7; (9), the motor plan field's inhibition term; (10), the feedback term E_k; (14), plan selection, cited but not located in the existing note; (15), the VITE target T_i. Full text (around line 634) also cites (16) and (17) for the difference and present-position vectors. Equations (2), (3), (9) and (10) are in the appendix at PDF 97 to 100, which the existing note tabulates. Appendix Section A.2 (presentation and rehearsal protocol) and A.9 (variable-rate rehearsal) are cited here for the rehearsal algorithm.

Sections 4.1 to 4.4 are cited for the layer equations, the motor WM field, the VITE generator and the rehearsal timing that this segment uses. They are outside these pages. Figures 2 and 11a are cited for the circuit diagrams.

Later parts depend on this segment's cognitive WM protocol (Table 3 values) and on the motor WM gradient (Section 5.11). Section 6 extends the circuit without simulation.

## Page log

page_view: p. 55 — end of section 5.2 text, section 5.3 (printed p. 53)
page_view: p. 56 — end of 5.3, sections 5.4, 5.5, 5.6 start (printed p. 54)
page_view: p. 57 — end of 5.6, section 5.7 start (printed p. 55)
page_view: p. 58 — end of 5.7, Table 3, Dalezman (printed p. 56)
page_view: p. 59 — Cowan et al. (2002), section 5.8, section 5.9 start (printed p. 57)
page_view: p. 60 — end of 5.9, section 5.10 start, Figure 9 text, 12.5 s delay (printed p. 58)
page_view: p. 61 — end of 5.10 distracter case, section 5.11 start (printed p. 59)
page_view: p. 62 — 5.11 continued, Averbeck eye-movement quote, two displayed terms, monkey parameters (printed p. 60)
page_view: p. 63 — 5.11 end, 5.12, 5.13 start, Figure 17a and 17b panels (printed p. 61)
page_view: p. 64 — Figure 17 caption, end of 5.13, section 6 start, 6.1, 6.2 start (printed p. 62)
page_view: p. 65 — end of 6.2, section 6.3 start (printed p. 63)
page_view: p. 66 — Figure 18 and caption, PTS shift map start (printed p. 64)
page_view: p. 67 — PTS shift map end, STORE model, predictive priming (printed p. 65)
page_view: p. 68 — hypercolumns, conjunctive coding, multiplexed hypercolumns (printed p. 66)
page_view: p. 69 — cross-bar and place value codes, context-sensitive avalanche (printed p. 67)
page_view: p. 70 — avalanche end, 6.4, 6.5 start (printed p. 68)
page_view: p. 71 — 6.5 end, section 7, 7.1 (printed p. 69)
page_view: p. 72 — 7.1 end, 7.2, 7.2.1 start (printed p. 70)

## Segment check

Counted: displayed equations on PDF 55 to 72: two, both inline display terms on PDF 62 (sum over k not equal to i of E_k; 100[S_i minus 0.5]+). No numbered equations. Parameter tables: one (Table 3, PDF 58). Figures: Figure 17 (PDF 63 and 64) and Figure 18 (PDF 66). Printed section headings 5.3 to 7.2.1 are all listed. Page log: PDF 55 to 72 all present; no pages added.

Added: nothing. The two displayed terms and Table 3 were already listed.

Checked against the page image (PDF 58, 62, 63, 66) and the text layer for the rest: Table 3 values b .2, e .05, F 1.25, IOI 5 and 12.5 s.t.u., item magnitude .1, noise var .23, threshold .165, 100,000 and 250 trials (10 parameter items); the two displayed terms on PDF 62 (2 equation items); Figure 17a and 17b axes (2); Figure 18 labels and caption (1). Total 15.

Corrected, old to new:
1. Parameters 17: "12.5 s (12.5 s.t.u.)" to "12.5 s (125 s.t.u.)". The text says a 12.5 second delay, and one s.t.u. is 100 ms.
2. Simulations 9: "proportion of order errors" to "percent correct by serial position (y-axis label)". The page 63 image reads PERCENT CORRECT.
3. Simulations 10: "order errors" to "percent correct" for the same reason (Figure 17b).
4. Architecture, Figure 18: "four cells for positions 1 to 4" to "numbers 1 to 4 around it; positions 1 to 4 for illustration only". The page 64 image and caption show labels, not cells.
5. Architecture, Section 6.3: "A reset event ... updates the integrator" to a conditional with the question left open, following Section 6.4 (PDF 70).

Not checked here, outside the segment: the Figure 8c reading of the Murdock plateau (PDF 26) and the Figure 7 "error-type" wording (PDF 25). The full note records both.
