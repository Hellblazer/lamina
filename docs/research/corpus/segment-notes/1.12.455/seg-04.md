# 1.12.455 segment 4: PDF pp. 55-72

## Scope

PDF pp. 55-72, printed pp. 53-70 (printed = PDF minus 2). PDF 55 opens mid-sentence in the motor-plan discussion. Body text runs PDF 55-62. PDF 63-72 is the reference list, headed "REFERENCES" on PDF 63 (printed 61), and every page of it was viewed and is bibliography.

Headings as printed (printed page [PDF page]):
- Sequential Movement Neurophysiology (53 [55]; continues 54 [56])
- Velocity and Acceleration Approximations (54 [56])
- Explanations of Other Data Properties within the LIST PARSE Framework (54-56 [56-58]), with an unheaded paragraph on phonemic similarity (56 [58])
- 6. COMPARATIVE ANALYSIS OF WORKING MEMORY MODELS (56 [58])
- 6.1 Free Recall Modeling (56-57 [58-59])
- 6.2 Serial Recall Modeling (57-59 [59-61]), with run-in paragraphs Associative Chaining Theories (58 [60]), Positional Theories (58 [60]) and Ordinal Theories (59 [61])
- 6.3 Advances of the LIST PARSE Model (59-60 [61-62])
- REFERENCES (61-70 [63-72])

This part argues that the cognitive working memory gradient can be carried into a motor plan field that reproduces the copying data of Averbeck et al. (2002), and it gives velocity and deceleration estimates used to time rehearsal. It then lists further phenomena the model is said to explain (temporal grouping, IOI effects, phonemic similarity) and compares LIST PARSE with free-recall, associative chaining, positional and ordinal models. It ends with a claim of unified quantitative coverage.

## Content by section

Sequential Movement Neurophysiology (PDF 55-56). The motor plan field Fi is a recurrent competitive field. It is simulated against the Averbeck et al. (2002, Figure 9a) data for 3, 4 and 5 item sequences. Four response properties are listed: the primacy gradient in cognitive working memory Yi is transferred to the motor plans before the first movement; GO-based gain and visual feedback from the preceding saccade contrast-enhance the item to be performed (quoting Averbeck et al. 2003a, p. 132); the maximal plan Si is selected and feedback-inhibits Fi; and the data leave open whether the primacy gradient re-establishes after the last item. The cognitive and motor gradients differ, and the authors give three possible reasons (species, task, learning level) without choosing one. Figure 9b is not on these pages.

Velocity and Acceleration Approximations (PDF 56). Internal estimates of velocity (DV)(GO) and deceleration (B - A) are said to closely match the monkey kinematics of the copying task (Figure 15a, 15b; not on these pages). The text notes that the timing signal is a deceleration, (1 - acceleration), while the plotted quantity is acceleration.

Explanations of Other Data Properties (PDF 56-58). Temporal grouping (Ryan 1969) follows from integration times: items entering close together reach similar activations, so order errors are more likely within groups than across them, and bows form within groups. Figure 16a and 16b give the IOI simulations (see Simulations). Phonemic similarity is not simulated. The authors place a second, phonological reconstruction stage between plan selection S and motor target T, following Page and Norris (1998) and Henson (1998b).

6. Comparative Analysis (PDF 58). Baddeley (1986) is the reference framework, with its central executive, phonological loop and visuo-spatial sketchpad.

6.1 Free Recall (PDF 58-59). The paper compares LIST PARSE with temporal distinctiveness models (Bjork and Whitten 1974; Crowder 1976; Howard and Kahana 2002; Murdoch 1960; Nairne 1990; Tan and Ward 2000) and offers a neural version of the Tan and Ward ratio rule. Unrehearsed items drift toward a sub-threshold equilibrium, rehearsal boosts activity, and early rehearsals favour list-initial items.

6.2 Serial Recall (PDF 59-61). Three schools are reviewed. Associative chaining (TODAM, Lewandowsky and Murdock 1989; Jordan 1986; Elman 1990) is criticised on the basis of Lashley (1951) and Henson et al. (1996). Positional theories (Burgess 1995; Burgess and Hitch 1992, 1999; Henson 1998b; Johnson 1991) are criticised on four counts, one of them that they typically do not treat repetitions. The ordinal class (Bradski et al. 1994; Cohen and Grossberg 1987; Farrell and Lewandowsky 2002; Grossberg 1978a, 1978b; Hartley and Houghton 1996; Nigrin 1993; Page 1994; Page and Norris 1998) includes LIST PARSE. Its listed gaps are item repetition (Ranschburg effect; Henson 1998a) and some positional error data.

6.3 Advances (PDF 61-62). The paper claims four advances over Page and Norris (1998) and competitive queuing: gradients arise from self-organizing dynamics; a unified account of ISR and IFR data; a testable laminar implementation of competitive queuing; and a link to laminar visual circuits (Grossberg 2003a; Raizada and Grossberg 2003).

## Architecture and mechanisms

- Recurrent shunting on-center off-surround (recurrent competitive field) in Fi, self-normalizing (PDF 55).
- Cognitive working memory Yi integrates items for times set by presentation; its primacy gradient is read into Fi before the first movement (PDF 55-56).
- GO-based gain enhancement and eye-movement visual feedback (PDF 56).
- Plan selection Si: the maximal plan is amplified above threshold and selected, sent to motor target position Ti, and feedback-inhibits Fi (PDF 56).
- Volitional signal V, which keeps rehearsal running (PDF 56).
- Cognitive list chunking and the other performance circuits, omitted from these simulations (PDF 55).
- Velocity and deceleration estimates from neural outflow (PDF 56).
- Competitive dynamics and rehearsal boost; recency from short retention intervals (PDF 58-59).
- Phonological reconstruction between S and T, presumed and not simulated (PDF 58).

## Equations

No numbered or displayed equation appears on PDF 55-72. Table rows: 0.

Inline expressions only: (DV)(GO), (B - A), (1 - acceleration), delta T and T (the ratio rule of Figure 7d and 7f). The Appendix equations (2) and (3) are cited on PDF 56. They are printed in the Appendix, which lies outside this segment (full_text from line 1380). full_text line 162 cites equation (1) of the Appendix for the shunting equation.

## Parameters

Each constant given a value on PDF 55-72.

1. b = 2. PDF 56. Cognitive WM gradient shape, equations (2) and (3) of the Appendix. Hand-chosen to fit the triangle gradient in Fi (Figure 9b); then used for the four and five item sequences.
2. e = 0.2 (printed "e =. 2"). PDF 56. As for b.
3. F = 15. PDF 56. As for b.
4. Motor plan field held at zero until the 25th simulation time unit, all list lengths. PDF 55. Algorithmic buffer loading.
5. Recall cue at the 35th simulation time unit. PDF 55.
6. IOI 5 simulation time units, 3, 4 and 5 item sequences (Figure 9b). PDF 55. Protocol as in serial recall Figures 5, 6 and 8.
7. Six-item lists for Figure 16a and 16b. PDF 57-58. Stimulus duration, stimulus magnitude, noise variance and other protocol values identical to the Henson et al. (1996) Figure 6 simulation; the values are not given here.
8. Figure 16a: IOI 5 simulation time units between items other than the pause. PDF 57 (caption).
9. Figure 16a: IOI 7 simulation time units between items 3 and 4. PDF 57 (caption).
10. Text: 500 ms IOIs and an added 200 ms pause between items 3 and 4 (Figure 16a). PDF 57. Text and caption use different units; the conversion is not stated on these pages.
11. Figure 16b: IOI 5 simulation time units, all items (solid). PDF 57 (caption).
12. Figure 16b: IOI 10 simulation time units, all items (dashed). PDF 57 (caption). Text (PDF 58) gives ten simulation time unit IOIs with no rehearsals.

## Figures and tables

Figure 16 (PDF 57). (a) Order-error simulation for six items with a pause after item 3; (b) IOI 5 against IOI 10. Simulation. This is the only figure on these pages. Cited but not shown here: Figure 9a and 9b (Averbeck data; the LIST PARSE Fi simulation), Figure 15a and 15b (kinematics), Figure 6 (Henson et al. 1996 protocol), Figure 11, Figures 1 and 2, Figures 5, 6 and 8, and Figure 7d and 7f. There is no table on these pages.

## Simulations

S1. Motor plan field Fi for three, four and five item sequences (Figure 9b; PDF 55-56). IOI 5 units. Fi held at zero until unit 25; recall cue at unit 35. Cognitive gradient parameters b = 2, e = 0.2, F = 15, hand-chosen for the triangle. Reported: primacy gradient in Fi, contrast enhancement before performance, self-selection and inhibition. The text gives no numerical comparison with Averbeck et al. (2002).

S2. Velocity and deceleration estimates (Figure 15b; PDF 56). Protocol not given on these pages. Reported: "closely match" the monkey kinematics of Figure 15a.

S3. Temporal grouping, six items with a pause (Figure 16a; PDF 57). IOI 5 units, IOI 7 units between items 3 and 4, otherwise as Henson et al. (1996) Figure 6. Measure: percent correct by serial position, y-axis labelled "PERCENT CORRECT". Read from the image, approximately: position 1 about 90, 2 about 83, 3 about 89, 4 about 84, 5 about 72, 6 about 84; the line breaks at the pause. The caption and the text call this measure the proportion of order errors, which the y-axis label does not match. The text calls the grouping effect well established (Ryan 1969) and does not compare with data.

S4. Extended IOI, six items, no rehearsal (Figure 16b; PDF 57-58). IOI 5 (solid) against IOI 10 (dashed). Read from the image, approximately, positions 1 to 6: solid 93, 86, 85, 80, 74, 85; dashed 80, 72, 84, 87, 85, 92. The dashed curve is lower at positions 1 and 2 and higher at 4 to 6. The text predicts reduced primacy and improved list ends for extended IOIs (PDF 57-58).

## Claims, predictions, limits

Claims: the motor plan field reproduces the primacy and copying-order properties of Averbeck et al. (2002), and the velocity and deceleration estimates match monkey kinematics (PDF 55-56). LIST PARSE is the first model to give a unified quantitative account of these data classes with laminar circuits (PDF 61), and it makes detailed predictions about how granular neocortical circuits may specialise (PDF 62).

Predictions: extended IOIs with rehearsal prevented lower primacy and may raise list-end performance; longer delays between items help order encoding for short lists, against pure decay accounts (PDF 57-58). Order errors are more likely within temporal groups (PDF 56-57). Saw-tooth phonological confusions follow from the second stage (PDF 58).

Limits stated by the authors: the cognitive and motor gradients differ, and the reason is left open (PDF 56). The primacy re-establishment in Fi is ambiguous in the data (PDF 56). Phonemic similarity is not simulated (PDF 58). Ordinal models lack full treatments of item repetition (PDF 61); Bradski et al. (1994) gives a partial treatment. The cognitive circuit is part of a larger architecture, and chunking and performance circuits were left out of these simulations (PDF 55).

## Relations

Built on, as cited: Grossberg (1973, 1980) for self-normalizing recurrent fields; Grossberg (1978a, 1978b) for Item and Order working memory and competitive queuing; Averbeck et al. (2002, 2003a, 2003b) for the copying data; Ryan (1969) for temporal grouping; Tan and Ward (2000) for the ratio rule that the paper recasts neurally. Watkins, Neath and Sechler (1989) is cited only as one example of long-IOI studies with distracters (PDF 57), not as a base for the model.

Contrasted with: Page and Norris (1998) (primacy model); Henson (1998b) (start-end model); Burgess and Hitch (1999) and Burgess (1995) (positional); Lewandowsky and Murdock (1989) (TODAM); Jordan (1986); Elman (1990); Lashley (1951). Farrell and Lewandowsky (2002) is cited as an ordinal model, the same class as LIST PARSE.

Baddeley (1986) is the framework the comparison is read against.

## Forward and backward references

- Section 3.2 (PDF 55-56, "as noted in Section 3.2", "as discussed in Section 3.2"): earlier, outside this segment.
- Equations (2) and (3) (PDF 56): Appendix, outside this segment (full_text from line 1380). Equation (1) is cited from full_text line 162.
- Figure 9a and 9b: earlier pages; Averbeck plots and the LIST PARSE Fi simulation.
- Figures 1 and 2 (PDF 58): stages S and T and the wider architecture.
- Figure 11 (PDF 56): cognitive gradient fit to human data, earlier.
- Figure 6 (PDF 57-58): Henson et al. (1996) protocol used for Figure 16.
- Full text, line 527: a separate parameter set (b = .7, e = .05, F = 1.25) and fitting grid for the human simulated task. It is not on these pages, and the monkey values here (b = 2, e = 0.2, F = 15) differ from it.
- The text gives b = 2 for the monkey fit (PDF 56). The existing note records an Appendix value of 2.3 for monkey b. Not checked in this segment.
- The authors state no dependence of later parts on these pages.

## Page log

page_view: p. 55 - Opens mid-sentence in the motor-plan discussion. Fi recurrent field, motor plan held at zero until unit 25, recall cue at unit 35, Figure 9b cited.
page_view: p. 56 - Four response properties of Fi; GO gain and eye-movement feedback; Si selection and feedback inhibition; b = 2, e = .2, F = 15 hand-chosen for the triangle; velocity and deceleration estimates; kinematic match to Figure 15.
page_view: p. 57 - Figure 16 (a) and (b); temporal-grouping protocol (IOI 7 between items 3 and 4); percent-correct axis; grouping text; IOI prediction begins.
page_view: p. 58 - IOI prediction text; Figure 16b protocol (ten unit IOIs, no rehearsal); phonemic similarity paragraph; Section 6 opening; 6.1 start.
page_view: p. 59 - Free recall ratio rule (end of 6.1); 6.2 start; three schools framing.
page_view: p. 60 - Associative chaining (TODAM, Jordan, Elman, Lashley critique); positional theories and critique.
page_view: p. 61 - Ordinal theories and their gaps; 6.3 start; LIST PARSE as the first unified account.
page_view: p. 62 - Section 6.3 close: advances, competitive queuing implementation, visual-cortex link. End of body text.
page_view: p. 63 - REFERENCES heading; bibliography, Agam through Barbas (2000).
page_view: p. 64 - Bibliography, Barbas, Medalla through Bullock, Bongers (1999).
page_view: p. 65 - Bibliography, Bullock and Grossberg (1988a) through Carpenter and Grossberg (1993).
page_view: p. 66 - Bibliography, Chafee and Goldman-Rakic (1998) through Cowan, Saults, Elliott and Moreno (2002).
page_view: p. 67 - Bibliography, Cowan, Saults and Nugent (1997a) through Dombrowski (2001).
page_view: p. 68 - Bibliography, Dominey through Funahashi, Bruce and Goldman-Rakic (1991).
page_view: p. 69 - Bibliography, Funahashi (1993) through Grossberg (1982).
page_view: p. 70 - Bibliography, Grossberg (1986) through Grossberg and Seidman (2006).
page_view: p. 71 - Bibliography, Grossberg and Seitz (2003) through Henson et al. (1996).
page_view: p. 72 - Bibliography, Hickok and Poeppel (2004) through Jensen and Lisman (1996).

Bibliography pages: 63 to 72 (PDF).

## Segment check

Counted: displayed or numbered equations on PDF 55-72, 0 (text layer read in full for 55-62; PDF 63-72 is bibliography). Parameter tables, 0. Figures on these pages, 1 (Figure 16, PDF 57, viewed as image). Printed section headings, 8 (Sequential Movement Neurophysiology, Velocity and Acceleration Approximations, Explanations of Other Data Properties, 6, 6.1, 6.2, 6.3, REFERENCES); all present in the note.

Added: nothing. Every heading, figure, parameter and simulation on these pages already had a row.

Checked against the page image or text layer: b = 2, e = .2, F = 15 (PDF 56, text layer); 500 ms IOI, 200 ms pause, six items (PDF 57, text layer); 25th and 35th simulation time units (PDF 55); Figure 16a and 16b read from the PDF 57 image: 16a about 91, 83, 90, 84, 72, 84; 16b solid 93, 86, 85, 80, 74, 85, dashed 80, 72, 84, 87, 85, 92. Both agree with S3 and S4 within a point. Caption "IOI equal to 7" and text "200 ms pause" were already recorded as different units.

Corrected: nothing. No wrong values found in the items checked.

Not checked: PDF 56 and PDF 63-72 were not rendered as images; their page-log lines rest on the text layer and the first entries of the bibliography.
