# GrossbergMyers-TR-1999, segment 3 of 4 (PDF pp. 35-51, printed pp. 31-47)

## Scope

PDF pages 35 to 51 (printed pages 31 to 47). Pages 35-51 contain no bibliography; the segment ends in the middle of Section 9 (Discussion). Headings as printed:

- 6.2 Multiple item grouping and masking competition (PDF 35, printed 31-33)
- 6.3 Resonant transfer (PDF 38, printed 34)
- 6.4 Competitive teaming (PDF 41-42, printed 37-38)
- 7 Simulations of the Repp et al. (1978) data (PDF 42, printed 38)
- 7.1 Method (PDF 43, printed 39)
- 7.2 Mapping network activations to response probabilities (PDF 44, printed 40-41)
- 7.3 Simulation results (PDF 45-48, printed 41-44)
- 8 Relation of ARTWORD to models of lexical segmentation (PDF 50, printed 46-47)
- 9 Discussion: resonant dynamics and silence in speech perception (PDF 50-51, printed 46-47; the segment ends partway through it)

The section's sub-parts 6.1 and the start of section 6 sit in segment 2. In this part the authors use the ARTWORD network, a speech-perception model built on Grossberg's adaptive resonance theory (ART) with a masking field, to simulate grouping of phoneme sequences into word chunks ("gray" vs "great", "chip" vs "ship"). The part reports open-loop and feedback simulations of multiple-item grouping, resonant transfer across silence, and competitive teaming among overlapping chunks, and then fits the model to the Repp et al. (1978) identification data.

## Content by section

**6.2 Multiple item grouping and masking competition (printed 31-33).** Without top-down feedback (Figure 10, printed 32), the GRAY chunk responds more strongly to a three-item sequence /g/ /r/ /ei/ than to a single item and keeps its competitive advantage over GREAT until about 260 msec, when its decay drops it below GREAT. The authors attribute the faster decay of GRAY to weaker self-excitatory feedback (term in Equation (A2), with the self-excitation proportional to list length N). With top-down feedback (Figure 11A, printed 33), GRAY passes its top-down threshold near 200 msec and resonates over the next 100-200 msec; its transmitter collapses near 225 msec, and the authors describe this as the onset of the positive feedback cycle. GREAT stays subliminal. Figure 11B (printed 33) adds a /t/ input after the sequence, which pushes GREAT over its resonant threshold, with a single resonance peak near 260 msec. The authors argue that GREAT's sublinimal priming by GRAY's resonance prepares a later grouping. They set the GREAT top-down threshold above the GRAY one to keep larger chunks from cascading into a resonance with every item.

**6.3 Resonant transfer (printed 33-34).** Figure 12 (printed 36, PDF 40) varies the silence between /ei/ and /t/. With a 60 msec silence (panel A), /t/ arrives while GRAY is strongly inhibiting GREAT and passes undetected. At 65 msec (panel B) /t/ arrives after GRAY's activation has peaked and GREAT wins through a resonant transfer, so the GRAY items become a single resonant event with GREAT. At 70 msec (C) GREAT still resonates, peaking near 320 msec after a transfer; at 75 msec (D) only GRAY resonates. The authors state that the window for a subliminal chunk to integrate a later item is limited: the text puts the GREAT integrative window at about 80 msec of silence in these simulations and notes that the Repp et al. data show integration over silences above 100 msec. Figure 13 (printed 37-38, PDF 41-42) is a shaded map of total GREAT chunk activation against /t/ duration (32-52 msec) and silence (70-100 msec). The authors read the boundary as the trading relation between "gray chip" and "great ship" at intermediate silences (the Repp et al. boundary "shows a clear rise at intermediate silence durations (40-80 msec)"). The darkest patches, with greatest GREAT activation, lie at about 68-70 msec silence (/t/ 34-36 msec) and at 83-89 msec silence (/t/ 44-50 msec). The authors say total chunk activation can be greater at longer silences, because stronger inputs over-suppress items.

**6.4 Competitive teaming (printed 37-38).** Figure 14 (printed 42, PDF 46) uses three chunks, GRAY, GREAT and CHIP, which share sensitivity to high-frequency noise in the stops /t/ and the affricate /tʃ/. Panel B (/tʃ/ of 70 msec) activates CHIP enough to inhibit GREAT below threshold, while panel A (/tʃ/ of 60 msec) does not. In panel C, GRAY-to-GREAT transfer is followed by a separate CHIP resonance, giving "great chip". In panel D a stronger /tʃ/ arrives after the same silence and yields sequential GRAY and CHIP resonances, "gray chip". The authors state the principle as competitive teaming: one chunk's resonance is blocked by joint activation of several competitors.

**7 Simulations of the Repp et al. (1978) data (printed 37-38, 39-44).** The network has 8 item codes (/g/, /r/, /ei/, /t/, /tʃ/, /ʃ/, /l/, /p/) and 4 chunks (GRAY, GREAT, CHIP, SHIP). Section 7.1 (printed 39) gives the stimulus design; section 7.2 (printed 40-41) gives the decision mapping; 7.3 (printed 40-44) reports the fit and boundary comparisons.

**8 Relation of ARTWORD to models of lexical segmentation (printed 46-47).** The authors compare ARTWORD with Cohort (Marslen-Wilson, 1987), TRACE (Elman & McClelland, 1986) and Shortlist (Norris, 1994), and cite McQueen et al. (1995) for the case for lateral competition. They argue that the other models lack a natural reset and an emergent silence representation. They say silence in ARTWORD is perceived when the rate of resonance breaks, rather than being a fixed feature as in TRACE. They also cite Grossberg (1999a) and Grossberg et al. (1997) for further problems with TRACE, MERGE, Shortlist and related models.

**9 Discussion (printed 46-47, partly in segment).** The authors restate the claims: grouping works by bottom-up activation of word chunks that feed back to their items; resonant waves shift attention across phonemes; silence duration controls both forward and backward effects; and the model extends earlier ART speech models (Grossberg 1978a, 1986; Cohen & Grossberg 1986; Grossberg et al. 1997). They quote Mattys on segmentation and sequential processing, and the discussion continues past PDF page 51.

## Architecture and mechanisms

- Working memory item nodes w_i, one per phoneme code (PDF 35, 44). Items have 62 msec fixed duration except /t/, /tʃ/, /ʃ/, whose durations depend on silence and noise (Equations A6-A8, printed 40).
- List chunk nodes u_j (chunks GRAY, GREAT, CHIP, SHIP), with self-excitation proportional to list length N (PDF 35, printed 31; Equation A2).
- Item-to-chunk transmitter z_iw and chunk-to-item transmitter z_ju; transmitter depletion produces habituative collapse (PDF 35, 36; printed 31-32, 34).
- Top-down feedback from chunks to items, with a top-down threshold (chunk thresholds in the text: GREAT higher than GRAY) (PDF 38, printed 34). Bottom-up thresholds for items (printed 34, 37).
- Lateral inhibition among items (printed 35).
- Competition among chunks and "competitive teaming" through shared inhibition (printed 37-38).
- Resonant transfer as the mechanism for silence-dependent switching between chunks (printed 33-34, Figures 12, 13).
- Reset (printed 46-47, Section 8): the authors name the lack of a natural reset as a limit of Cohort, TRACE and Shortlist, and compare Shortlist's bottom-up mismatch penalty with ART's mismatch reset.
- Masking field: larger chunks have stronger masking parameters (printed 34).

## Equations

Equations (1)-(8) printed on PDF 44-45, transcribed from the page images.

| Label as printed | What it defines | Equation | Variables | PDF page |
|---|---|---|---|---|
| (1) | Integrated GRAY chunk activity, from /g/ onset to /ei/ offset + 200 msec | U_GRAY = ∫_{/g/ on}^{/ei/ off+200} u_GRAY(t) dt | u_GRAY: activity of list chunk GRAY; U_GRAY integrated | 44 |
| (2) | Integrated GREAT chunk activity, from /g/ onset to /t/ offset + 200 msec | U_GREAT = ∫_{/g/ on}^{/t/ off+200} u_GREAT(t) dt | u_GREAT: list chunk GREAT | 44 |
| (3) | Integrated CHIP chunk activity, from /tʃ/ onset to /p/ offset + 200 msec | U_CHIP = ∫_{/tʃ/ on}^{/p/ off+200} u_CHIP(t) dt | u_CHIP | 44 |
| (4) | Integrated SHIP chunk activity, from /ʃ/ onset (not /tʃ/) to /p/ offset + 200 | U_SHIP = ∫_{/ʃ/ on}^{/p/ off+200} u_SHIP(t) dt | u_SHIP | 44 |
| (5) | Decision variable for "gray" | D_GRAY = U_GRAY / (U_GRAY + U_GREAT) | U_GRAY, U_GREAT (Luce 1959 ratio) | 45 |
| (6) | Decision variable for "chip" | D_CHIP = U_CHIP / (U_CHIP + U_SHIP) | U_CHIP, U_SHIP | 45 |
| (7) | Mapping to P(GRAY) | P(GRAY) = θ1 + θ2 Φ(θ3 D_GRAY + θ4) | Φ: cumulative normal, zero mean, unit variance; θ1-θ4 free | 45 |
| (8) | Mapping to P(CHIP) | P(CHIP) = θ5 + θ6 Φ(θ7 D_CHIP + θ8) | θ5-θ8 free | 45 |

Notes on the table. Equation (8) is transcribed from the image; the text layer garbled it. The text after (8) says P(GREAT) = 1 − P(GRAY) and P(SHIP) = 1 − P(CHIP). The equations (A1)-(A8) and (AG)-(AS) cited in the text are in Appendix A, which is not on these pages. The text also refers to Equations (A6)-(A8) (durations) and (A2)-(A3) (self-excitation and transmitters), neither of which is on these pages.

## Parameters

| Symbol | Value | Units | Page | Used in |
|---|---|---|---|---|
| Item duration (fixed items) | 62 | msec | 31, 40 | Section 6.2 Fig 10; Section 7.1 |
| Input magnitude | fixed, not given here | — | 40 | Section 7.1 |
| Top-down threshold, GREAT vs GRAY | γ_GREAT = 0.14 > γ_GRAY = 0.12 (checked on the page 34 image) | dimensionless | 34 | Section 6.2 |
| GRAY top-down activation onset | about 200 | msec | 31, 33 | Fig 11A |
| GRAY transmitter onset of positive feedback | about 225 | msec | 31, 33 | Fig 11A |
| GREAT resonance peak | about 260 | msec | 34 | Fig 11B |
| Integration window (sim.) | about 80 | msec of silence | 35 | Section 6.3 |
| /t/ onset in Fig 12 | 247 | msec | 36 | Fig 12 caption |
| Silence durations, Fig 12 | 60, 65, 70, 75 | msec | 36 | Fig 12 (A-D) |
| /t/ duration range, Fig 13 | 32-52 | msec | 37-38 | Fig 13 |
| Silence durations, Fig 13 | 65-100 | msec | 38 | Fig 13 |
| /tʃ/ durations, Fig 14 | 60 (A, C), 70 (B, D) | msec | 42 | Fig 14 |
| Integration window of chunks | 200 | msec after list offset | 40 | Equations (1)-(4) |
| Silence steps | 0-100 in 10 msec steps | msec | 40 | Section 7.1 (44 combinations with noise) |
| Noise durations | 62-182 in 40 msec steps | msec | 40 | Section 7.1 |
| Number of combinations | 44 | — | 40 | Section 7.1 |
| Data points fitted | 88 (44 gray, 44 chip) | — | 41 | Section 7.2 |
| Free parameters θ1-θ8 | 8 | — | 41 | Equations (7)-(8) |
| Optimiser | Nelder-Mead simplex, 500 iterations | — | 41 | Section 7.2 |
| Subjects in Repp et al. (1978) | 10 averaged | — | 42 | Section 7.3 |
| Variance accounted for | 91 | % | 42 | Section 7.3 |
| Forced choice alternatives | 4 | — | 40 | Section 7.2 |

The fitted values of θ1-θ8 are not on these pages. The full parameter set is in Appendix B, which is outside this segment. The text says all network parameters are fixed (printed 40).

## Figures and tables

- Figure 10 (PDF 36, printed 32): A. Two chunk responses to three item inputs without top-down feedback; B. differential activation. Simulation.
- Figure 11 (PDF 37, printed 33): simulation with top-down feedback. A. response of two chunks to three (A) or four (B) items; B. (text) GREAT resonance after /t/ input.
- Figure 12 (PDF 40, printed 36): simulation, four silence durations (60/65/70/75 msec), item and chunk trajectories and transmitter levels, showing resonant transfer.
- Figure 13 (PDF 42, printed 38): simulation. Shaded map of integrated GREAT chunk activation over /t/ duration (32-52 msec) against silence (65-100 msec).
- Figure 14 (PDF 46, printed 42): simulation. Four panels showing competitive teaming (A-D).
- Figure 15 (PDF 47, printed 43): data (solid) and ARTWORD predictions (dashed) for P(gray) (A) and P(chip) (B), with noise durations labelled. Data from Repp et al. (1978), simulation fit.
- Figure 16 (PDF 49, printed 45): A. category boundaries from Repp et al. (1978) data; B. ARTWORD predictions. Derived from Figure 15.
- Figure 17: referenced in the text (printed 44) with panels A-D, showing 40/50/60% contours. Its image and caption are not on PDF pages 35-51 (checked on page 48, text only); they lie outside this segment.

## Simulations

- Open-loop three-item sequence without top-down feedback (Figure 10), inputs as pulses of 62 msec and total duration 188 msec, matching "gray" of Repp et al. Reported: GRAY keeps advantage to about 260-300 msec.
- Closed-loop sequence with top-down feedback (Figure 11). Reported: GRAY resonance onset about 200 msec, transmitter collapse at 225 msec, GREAT resonance with /t/ input.
- Resonant transfer (Figure 12) with silence 60-75 msec. Reported: GREAT wins at 65 and 70 msec, GRAY alone at 75 msec. (Caption gives 60, 65, 70, 75 msec for panels A to D; the text's "60 msec silent interval" for panel A agrees.)
- Map over /t/ duration and silence (Figure 13). Reported: GREAT activation boundary and a rise in total chunk activation at 80-90 msec silences.
- Competitive teaming with /tʃ/ duration 60 and 70 msec (Figure 14). Reported: GREAT blocked by CHIP at 70 msec; "great chip" and "gray chip" percepts.
- Full fit to the Repp et al. (1978) data (Section 7): 44 silence-noise combinations, 8 free parameters fitted to 88 response probabilities by log-likelihood. Reported: 91% of variance; non-monotonic gray psychometric functions at long silences, due to CHIP inhibiting GREAT.
- Boundary comparison (Figures 16-17): model boundary matches data at short silences; the 50% gray-great boundary deviates at long silences; the authors attribute this to shallow gray-great decision slopes at long noise durations.

## Claims, predictions and limits

- Silence is perceived as an emergent property of a break in resonance rate, not a fixed feature (printed 47).
- The grouping and segmentation of "gray"/"great" and "chip"/"ship" depend on silence through resonant transfer and a limited integration window (printed 33-38).
- Limit stated by the authors: the model boundary deviates from the Repp et al. boundary at the longest silences and at 60-70 msec silence (gray-great) and 30 and 80 msec silence (chip-ship); the authors say they cannot tell whether these come from lexical competition or decision thresholds across subjects (printed 44).
- Prediction (printed 35, PDF 39): a listener would not perceive "gray" followed by "great" for silences between /ei/ and /t/ at which resonant transfer occurs; the network treats them as one event. The authors say this is a prediction for perceptual experiments; they state that further experiments are needed to decide which process explains the boundary deviations (printed 44).
- Limit: the time window for integration is set by network parameters, so a slower integration rate r would let GREAT resonate over longer silences (printed 35).
- Limit: input representation of /t/ at long silences is not known from data; the authors defer that (printed 44).

## Relations

- Builds on: earlier ART speech models (Grossberg 1978a, 1986; Cohen & Grossberg 1986; Grossberg et al. 1997), printed 47.
- Contrasts with: Cohort (Marslen-Wilson 1987), TRACE (Elman & McClelland 1986), Shortlist (Norris 1994) (printed 46-47). Argues against TRACE's fixed silence feature.
- Cited for competition evidence: McQueen et al. (1995) (printed 46-47).
- Data: Repp et al. (1978), with subject averages from 10 subjects (printed 42); the Repp et al. (1978) boundary is cited again at printed 37.
- Method cited: Luce (1959) choice rule (printed 40); Green & Swets (1974) for signal detection mapping (printed 41); Press et al. (1988) for Nelder-Mead (printed 41).
- Shortlist's "bottom-up mismatch" compared with ART mismatch reset (printed 46).
- Other critiques: Grossberg (1999a), Grossberg et al. (1997), for TRACE, MERGE, Shortlist, Interactive Activation, FLMP (printed 47).

## Forward and backward references

- Equations (A1), (A2), (A3), (A6), (A7), (A8), (AG)-(AS) are in Appendix A, which is not on these pages. Their symbols appear here: u_j, z_iw, z_ju, item durations. Appendix A is not in segment 3; find it in `full_text` (1.12.460.md), not checked here.
- Appendix B (fixed network parameters) is cited at printed 40. Not on these pages.
- Section 6.1 (the earlier simulation design, with item and chunk equations) precedes this segment; its symbols are used here without redefinition.
- Figure 17 is cited at printed 44 with its image outside these pages.
- Later parts are said to depend on: the Repp et al. (1978) fit (Section 7) and the segmentation comparison (Section 8), which are continued in the discussion past PDF page 51.

## Page log

page_view: p. 35 (printed 31) — text layer only: end of the 6.1 discussion and start of 6.2; no equations or figures
page_view: p. 36 (printed 32) — Figure 10: two-chunk response, A simulation, B differential activation, no top-down feedback
page_view: p. 37 (printed 33) — Figure 11: chunk response to three (A) and four (B) items with top-down feedback (text layer only, not viewed as image)
page_view: p. 38 (printed 34) — text: Figure 11B, GREAT threshold discussion, start of 6.3 (text layer only)
page_view: p. 39 (printed 35) — text: resonant transfer, silence window (text layer only)
page_view: p. 40 (printed 36) — Figure 12: four silence durations (60/65/70/75 msec), with item and chunk traces
page_view: p. 41 (printed 37) — text: Figure 13 discussion, 6.4 start (text layer only)
page_view: p. 42 (printed 38) — Figure 13: shaded GREAT activation map against /t/ duration and silence; text ends 6.4 start
page_view: p. 43 (printed 39) — text: Section 7.1 Method, first part (text layer only)
page_view: p. 44 (printed 40) — image viewed (200 dpi): Section 7.1 end, 7.2 start, Equations (1)-(4)
page_view: p. 45 (printed 41) — image viewed (200 dpi): Equations (5)-(8), 7.2 end, 7.3 start
page_view: p. 46 (printed 42) — Figure 14: competitive teaming, four panels
page_view: p. 47 (printed 43) — Figure 15: P(gray) and P(chip) data and model
page_view: p. 48 (printed 44) — image viewed: text only, Section 7.3 end, Figure 17 discussion; no figure
page_view: p. 49 (printed 45) — Figure 16: category boundaries, data and model
page_view: p. 50 (printed 46) — text: Section 8 start (text layer only)
page_view: p. 51 (printed 47) — text: Section 8 end and Section 9 start (text layer only); no bibliography on this page

Note: pages marked "text layer only" were read as text from the PDF text layer, which is noisy OCR in this document; the figure and equation pages were rendered at 130 dpi, and equation pages at 200 dpi were viewed.

## Bibliography pages

None. Pages 35-51 contain no bibliography.

## Segment check

Counted on the page images (sv-35 to sv-51 at 200 dpi). Equations: 8 displayed on printed pp. 40-41 (PDF 44-45); all 8 rows present. Parameter values: none in tables; the values in the text were checked. Figures: 10, 11, 12, 13, 14, 15, 16 on PDF 36-49; Figure 17 is not in this segment. Printed headings: 6.2, 6.3, 6.4, 7, 7.1, 7.2, 7.3, 8, 9, all present.

Added: nothing. Every equation, parameter, figure and heading in the segment already had a row or line.

Checked against the page images, 13 items: equations (1) to (8); the thresholds on printed p. 34; the Figure 12 caption (60/65/70/75 msec, /t/ onset 247 msec); Figure 12 panels C and D; the Figure 13 axes and darkest patches. Four were wrong, and the note has been corrected:
- Section 6.3 said the top-down thresholds were OCR-damaged θ_T; the symbol is γ, values 0.14 and 0.12 as printed.
- Figure 12, 70 msec (C): was "returns to GRAY"; C shows GREAT resonating (peak about 320 msec). 75 msec (D) is GRAY only.
- Figure 13 silence axis: was 70-100 msec; it runs 65-100. The darkest patches are at about 68-70 and 83-89 msec, not "80-90".
- Figure 10: was "data, A."; it is a simulation.

Page locations corrected (old to new): 6.3 PDF 37-38 / printed 33-34 to PDF 38 / printed 34; 6.4 PDF 40-41 / printed 36-37 to PDF 41-42 / printed 37-38; Section 7 PDF 41 / printed 37 to PDF 42 / printed 38; 7.3 PDF 44-48 / printed 40-44 to PDF 45-48 / printed 41-44; integration window page 36 to 35.

Not verified against the page image in this pass: the Figure 11 panel labels (A: three items, B: four items, as the caption reads); the text-layer locations of the 80 msec window (page 35, text only); the Figure 15 and 16 descriptions beyond the captions; the Figure 12 panel A and B traces beyond the caption. Page 39 and the remaining text-layer pages were read from the text layer. Check target was 15 items; 13 were checked.
