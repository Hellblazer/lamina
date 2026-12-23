## Scope

PDF pages 33 to 48 (printed pages 31 to 46) of "The Resonant Dynamics of Speech Perception: Interword Integration and Duration-Dependent Backward Effects" (tumbler 1.12.389, segment 3 of 4). Section 6.2 begins on the page before this segment, and section 9 continues past it. No bibliography falls in these pages; the text runs to the discussion mid-paragraph at PDF 48.

Headings as printed, with PDF page: 6.3 Resonant transfer (33); 6.4 Competitive teaming (38); 7 Simulations of the Repp et al. (1988) data (40; the body text says 1978 throughout, so 1988 is a printing error in the heading); 7.1 Method (40); 7.2 Mapping network activations to response probabilities (41); 7.3 Simulation results (42); 8 Relation of ARTWORD to models of lexical segmentation (46); 9 Discussion: Resonant dynamics and silence in speech perception (47).

This part of the document first shows, with simulations of the two-chunk grouping network (GRAY and GREAT), how top-down feedback from a resonating chunk can subliminally prime a competitor, and how a /t/ item is grouped backward into GREAT or left with GRAY depending on silence and noise timing (Figs 11 to 13). It then adds a third chunk, CHIP, to show competitive teaming (Fig 14). Section 7 maps the four-alternative response probabilities of ARTWORD onto the Repp et al. (1978) data, fits eight free parameters, and compares the derived category boundaries to the data (Figs 15 to 17). Sections 8 and 9 place ARTWORD against lexical segmentation models (Cohort, TRACE, Shortlist) and argue that resonant transfer needs reset and a real-time treatment of silence.

## Content by section

6.3 Resonant transfer (PDF 33 to 38). Three-item and four-item sequences (/g/, /r/, /ei/ and then /t/) are simulated. Figure 11 shows that GRAY resonates on the first three items while GREAT, which has no bottom-up input without /t/, receives a subliminal boost. With a /t/ of comparable strength (Fig 11B), GREAT dominates the single resonance at about 260 ms. The text sets GREAT's top-down feedback threshold at 0.14 and GRAY's at 0.12 so that the larger chunk needs more evidence to fire. Figure 12 varies the silence between /ei/ and /t/ over 60, 65, 70 and 75 ms. At 60 ms /t/ arrives while GRAY is strongly inhibiting GREAT ("too little, too soon"); at 65 ms the GRAY chunk has habituatively collapsed and GREAT wins by resonant transfer; at 70 ms GREAT resonates, and at 75 ms the network shifts back to GRAY. The text says an 80 ms silence exceeds GREAT's grouping window with the chosen /t/ strength and integration rate Gamma. The authors state that the Repp et al. (1978) GREAT chunk integrates over silences above 100 ms, so the window in the model is narrower than in the data and depends on Gamma. Figure 13 is a grid of silence (65 to 100 ms) against /t/ duration (32 to 52 ms) shaded by total GREAT activation; the boundary between resonance and no resonance moves to longer /t/ durations as silence grows, and the authors read this as a partial account of the "gray chip"/"great ship" trading relation (cf. regions 2 and 3 of Fig 1, earlier in the paper). The text notes a nonlinear effect: total chunk activation is largest at 80 to 90 ms silence with a /t/ just long enough to transfer, because lateral inhibition in working memory suppresses items more with longer inputs.

6.4 Competitive teaming (PDF 38 to 40). Three chunks (GRAY, GREAT, CHIP) are simulated with the /t/ and the affricate /tʃ/ input. CHIP and GREAT compete directly because both respond to high-frequency noise. Figure 14A and B (/tʃ/ input 60 ms and 70 ms): a 70 ms /tʃ/ activates CHIP enough to suppress GREAT through CHIP to GREAT inhibition; 60 ms does not. Figure 14C and D (the /I/ and /p/ items follow /tʃ/): C gives a GRAY to GREAT transfer and then a separate CHIP resonance, which the authors read as "great chip"; D gives GRAY then CHIP, which they read as "gray chip". Figure 14 is a simulation with four item codes plus CHIP, with item and transmitter trajectories over 1000 ms.

7 Simulations of the Repp et al. data (PDF 40 to 46). 7.1 Method: ARTWORD is built with eight item codes (/g/, /r/, /ei/, /t/, /tʃ/, /ʃ/, /I/, /p/; the affricate and fricative marks are read from the image, the text layer drops them) and four chunks (GRAY, GREAT, CHIP, SHIP). All network parameters are fixed (Appendix B). Items last 62 ms except /t/, /tʃ/ and /ʃ/, whose durations are set by Equations (A6) to (A8). Silence runs from 0 to 100 ms in 10 ms steps and noise from 62 to 182 ms in 40 ms steps, giving 44 combinations. 7.2: chunk activation is integrated from list onset to 200 ms after list offset; decision variables are defined by Eqs (1) to (6); response probabilities by Eqs (7) and (8). Eight free parameters are fitted by maximum log likelihood to 88 data points (44 GRAY and 44 CHIP probabilities), using Nelder-Mead for 500 iterations. 7.3: the model accounts for 91% of the variance of the single-word response probabilities (PDF 42), which are compared with the Repp et al. (1978) responses averaged over 10 subjects. Figure 15 plots response probabilities against silence for each noise duration (62, 102, 142, 182 ms), data solid and model dashed. The model reproduces the decline of GRAY and CHIP with longer noise, and the monotonic rise of CHIP with silence. For long noise (102 to 182 ms) the GRAY response rises with silence, which the authors attribute to CHIP inhibiting GREAT through competitive teaming. Figure 16 gives 50% category boundaries for data and model. Figure 17 adds 40% and 60% contours for GRAY-GREAT (A data, B model) and CHIP-SHIP (C data, D model). The model's GRAY-GREAT 50% boundary departs from the data at the longest silences, which the authors say appears to be due to the shallower slope of the gray-great decision functions at longer noise durations, and the model assigns too high a probability to a GRAY resonance there (PDF 46). They say the boundary could be driven downwards by less /t/ input at those silences, but that the input representation must be deferred without more data. The CHIP-SHIP boundaries agree in region and in the flattening with silence. The data have upward swerves at 60 to 70 ms (GRAY-GREAT) and at 30 and 80 ms (CHIP-SHIP) that the model lacks; the authors cannot tell whether these reflect co-active lexical competition or differing subject thresholds.

8 Relation to lexical segmentation models (PDF 46 to 47). The authors compare ARTWORD with Cohort (Marslen-Wilson, 1987), TRACE (Elman and McClelland, 1986) and Shortlist (Norris, 1994), and cite McQueen et al. (1995) on lateral inhibition between candidates. Shortlist's bottom-up mismatch penalty is said to resemble ART mismatch reset but to lack top-down flow. The authors argue that none of these models has a reset mechanism for sequential competitions. In TRACE a hand-coded silence feature acts as a fixed competitor; in ARTWORD silence is an emergent property of a break in the rate of resonance.

9 Discussion (PDF 47 to 48). Summary of the model's claims: grouping by feedback from word chunks, shifting attentional focus, categorisation dependent on both activation strength and item duration, backward effects of later input on earlier percepts, and silence as a determinant of resonant transfer. The text cites Newman and Sawusch (1996) and Mattys (1997) on segmentation, Rosen (1992) on temporal envelope cues, and the phonemic restoration, lexical identification shift (Ganong, 1980; McQueen, 1991; Gordon, Eberhardt and Rueckl, 1993) and attention literature. The phonemic restoration data are reviewed earlier in the paper. The lexical identification and attention passages are on PDF 48, where the paragraph runs into the next segment.

## Architecture and mechanisms

Working memory items (w_i) with a bottom-up threshold (called w in the text, value not given here); list chunks (u_j) that feed back to items; item-to-chunk transmitters (z_iw) and chunk-to-item transmitters (z_ju) that deplete during resonance (habituative collapse); chunk thresholds for feedback (GREAT 0.14, GRAY 0.12); lateral inhibition among working memory items; chunk competition (GRAY, GREAT, CHIP, SHIP) with inhibition from CHIP to GREAT; and an integration rate Gamma that sets how quickly the grouping network integrates items. Resonant transfer (p. 34 / PDF 36): a chunk whose transmitter is depleted hands its supported items to a competitor. Competitive teaming (p. 36 to 37): conjoint subliminal activation of several competitors can suppress a chunk that would otherwise resonate.

## Equations

Eight numbered equations are on these pages. Equations (1) to (6) are on PDF 41 (printed 39), (7) and (8) on PDF 42 (printed 40). Transcriptions from the 200 dpi images:

| Label as printed | What it defines | Equation as transcribed | Variables | PDF page |
|---|---|---|---|---|
| (1) | GRAY integrated activation | U_GRAY = integral from /g/ on to /ei/ off + 200 of u_GRAY(t) dt | u_GRAY list chunk activity; t time | 41 |
| (2) | GREAT integrated activation | U_GREAT = integral from /g/ on to /t/ off + 200 of u_GREAT(t) dt | u_GREAT list chunk activity | 41 |
| (3) | CHIP integrated activation | U_CHIP = integral from /tʃ/ on to /p/ off + 200 of u_CHIP(t) dt | u_CHIP; /tʃ/ is the affricate ("ch") | 41 |
| (4) | SHIP integrated activation | U_SHIP = integral from /ʃ/ on to /p/ off + 200 of u_SHIP(t) dt | u_SHIP; /ʃ/ fricative | 41 |
| (5) | GRAY decision variable | D_GRAY = U_GRAY / (U_GRAY + U_GREAT) | Luce (1959) ratio | 41 |
| (6) | CHIP decision variable | D_CHIP = U_CHIP / (U_CHIP + U_SHIP) | Luce ratio | 41 |
| (7) | GRAY response probability | P(GRAY) = theta_1 + theta_2 Phi(theta_3 D_GRAY + theta_4) | Phi standard normal CDF; theta_1..theta_4 free | 42 |
| (8) | CHIP response probability | P(CHIP) = theta_5 + theta_6 Phi(theta_7 D_CHIP + theta_8) | Phi; theta_5..theta_8 free | 42 |

Text-only references to equations not on these pages: (A6) to (A8) set the /t/, /tʃ/ and /ʃ/ durations from silence and noise (cited at PDF 38 and 40; defined in Appendix A, not in this segment). The dynamical equations for w_i, u_j, z_iw and z_ju are in Appendix A (cited PDF 41).

## Parameters

Each constant given a value on these pages, with where it is used:

- GREAT feedback threshold = 0.14 (PDF 33, Fig 11 and Sec 6.2 comparison): larger chunk needs more evidence.
- GRAY feedback threshold = 0.12 (PDF 33): same use.
- Item durations 62 ms for all items except /t/, /tʃ/, /ʃ/ (PDF 40, Sec 7.1).
- Silence duration 0 to 100 ms in 10 ms steps (PDF 40).
- Noise duration 62 to 182 ms in 40 ms steps (PDF 40).
- 44 silence and noise combinations (PDF 40).
- Silence values 60, 65, 70, 75 ms in Fig 12 (PDF 35); /t/ onset 247 ms in panel A, 252, 257 and 262 ms in panels B, C and D (PDF 35).
- Silence 80 ms as the window boundary in the text (PDF 36), no integration rate given.
- /t/ input duration 32 to 52 ms, silence 65 to 100 ms, Fig 13 grid (PDF 37).
- /tʃ/ input durations 60 ms (Fig 14 A, C) and 70 ms (Fig 14 B, D) (PDF 39).
- Integration window per chunk (Eqs 1 to 4, PDF 41): from each chunk's first phoneme onset to 200 ms after its last phoneme offset. GRAY and GREAT start at /g/ on, CHIP at /tʃ/ on, SHIP at /ʃ/ on. The text gives the general form as list onset to 200 ms after list offset.
- Free parameters theta_1 to theta_8, fitted (PDF 42).
- Gaussian noise with zero mean and unit variance on the decision variable (PDF 41).
- Nelder-Mead simplex, 500 iterations (PDF 42).
- 88 data points: 44 GRAY and 44 CHIP probabilities (PDF 42).
- Eight item codes and four list chunks in the Repp simulation (PDF 40).
- 10 subjects averaged in the Repp et al. (1978) data (PDF 42).
- 91 percent of variance accounted for (PDF 42, a result, not an input).
- Repp et al. GREAT integration over silences above 100 ms (PDF 36, a data value).
- Integration rate Gamma and bottom-up threshold w appear as symbols with no value given on these pages (Gamma PDF 36, w PDF 38).

No parameter table is printed in these pages. The values of Gamma, w and the Appendix B constants are not on these pages.

## Figures and tables

Figure 11 (PDF 34, p. 32): two-chunk response to three or four items with top-down feedback; simulation, GRAY and GREAT chunk, transmitter and item traces.
Figure 12 (PDF 35, p. 33): transfer of resonance at silences 60, 65, 70, 75 ms; simulation.
Figure 13 (PDF 37, p. 35): trading relation of /t/ duration and silence; simulation, shaded total GREAT activation.
Figure 14 (PDF 39, p. 37): competitive teaming, four panels of GRAY, GREAT, CHIP chunks and items; simulation.
Figure 15 (PDF 43, p. 41): GRAY (A) and CHIP (B) response probabilities against silence for noise 62 to 182 ms; data (solid) and model (dashed); data and simulation.
Figure 16 (PDF 44, p. 42): derived category boundaries; A data (Repp et al. 1978), B model; data and simulation.
Figure 17 (PDF 45, p. 43): 40/50/60 percent contours for GRAY-GREAT (A data, B model) and CHIP-SHIP (C data, D model); data and simulation.

## Simulations

1. Two-chunk resonance with three or four items (Fig 11). Protocol: /g/, /r/, /ei/ then optional /t/ with top-down feedback. Reported: GRAY resonance alone in A; GREAT resonance with /t/ in B, peak near 260 ms.
2. Silence sweep for resonant transfer (Fig 12). Protocol: /t/ onset at 247 ms in panel A, later in B to D as the silence grows (252, 257, 262 ms), silence 60 to 75 ms. Reported: GRAY at 60 ms, GREAT by transfer at 65 and 70 ms, GRAY again at 75 ms.
3. Silence by /t/ duration grid (Fig 13). Protocol: silence 65 to 100 ms, /t/ 32 to 52 ms. Reported: boundary of GREAT resonance; peak total GREAT activation at 80 to 90 ms silence with a just-sufficient /t/.
4. Three chunks with competitive teaming (Fig 14). Protocol: /tʃ/ at 60 or 70 ms, followed or preceded by /I/ and /p/. Reported: CHIP suppresses GREAT at 70 ms (B); coexisting GREAT and CHIP resonances at 60 ms (C); GRAY then CHIP at 70 ms (D).
5. Fit to the Repp et al. (1978) data (Sec 7, Figs 15 to 17). Protocol: 44 combinations, eight free parameters fitted to 88 probabilities, Nelder-Mead 500 iterations. Reported: 91 percent of variance; the GRAY-GREAT 50 percent boundary deviates at long silences; CHIP-SHIP boundary matches in region and slope.

## Claims, predictions, limits

Stated by the authors in these pages: resonant transfer explains the "gray chip"/"great ship" trading relation; silence is an emergent property of resonance rate and not a fixed feature; resonant transfer requires ART reset and real-time treatment of silence; competitive teaming explains "great chip" and "gray chip" percepts; the model's GRAY-GREAT boundary mismatch at long silences may depend on the acoustic-phonetic input mapping, which is not known precisely enough to fix; upward swerves in the data are not explained. The authors state that the GREAT integration window in the model (80 ms silence in the text) is narrower than the 100 ms or more observed by Repp et al. (1978), and that a slower Gamma would widen it.

## Relations

Builds on: Grossberg (1978a, 1986), Cohen and Grossberg (1986), Grossberg et al. (1997), ART (Carpenter and Grossberg 1991; Grossberg 1999b; Grossberg and Stone 1986) for learning in the same pathways. Data: Repp et al. (1978) (main fit target), Repp et al. data on the GREAT integration window (over 100 ms), Mattys (1997) on time as a processing dimension. Contrasts with: TRACE (Elman and McClelland 1986), Cohort (Marslen-Wilson 1987), Shortlist (Norris 1994), McQueen et al. (1995), Interactive Activation, MERGE and Fuzzy Logical Model of Perception (Grossberg 1999a; Grossberg et al. 1997). Lexical identification shift: Ganong (1980), McQueen (1991), Gordon, Eberhardt and Rueckl (1993). Other: Luce (1959) (decision ratio), Green and Swets (1974) (Gaussian response noise), Press, Flannery, Teukolsky and Vetterling (1988) (Nelder-Mead), Newman and Sawusch (1996), Rosen (1992), Dorman et al. (1979), Bastian et al. (1961).

## Forward and backward references

Backward: the paper's "Fig 1" trading-relation regions (PDF 38, cited); the "Equation (A6)" acoustic-phonetic mapping (PDF 38, 40; defined in Appendix A, not in this segment); the four-item and three-item definitions of section 6.2 (begins before PDF 33). The Repp et al. (1978) "silence" window and the 62 to 182 ms noise range are introduced in an earlier section (not in this segment).
Forward: Appendix A (dynamical equations and A6 to A8) and Appendix B (fixed parameters) are cited here; the discussion continues past PDF 48 into the phonemic restoration and attention material, and the paper uses the grouping and resonance results later.
The equations here depend on Appendix A (u_j, the chunk activity equation). The integrals in Eqs (1) to (4) depend on the timing definitions of /x/ on and /x/ off in Sec 7.1.

## Page log

page_view: p. 31 (PDF 33) — printed page with the end of Fig 11 discussion and start of 6.3; text layer, image not viewed.
page_view: p. 32 (PDF 34) — Figure 11, two panels A and B, chunk, transmitter and item traces; viewed.
page_view: p. 33 (PDF 35) — Figure 12, four panels A to D with /t/ onset at 247 ms; viewed.
page_view: p. 34 (PDF 36) — prose, resonant transfer discussion, Figure 12 text; text layer, image not viewed.
page_view: p. 35 (PDF 37) — Figure 13, contour plot of silence against /t/ duration; viewed.
page_view: p. 36 (PDF 38) — prose, competitive teaming start, Fig 13 discussion; text layer, image not viewed.
page_view: p. 37 (PDF 39) — Figure 14, four panels of three-chunk dynamics; viewed.
page_view: p. 38 (PDF 40) — prose, section 7 and 7.1 Method, Equation (A6) to (A8) references; text layer, image not viewed.
page_view: p. 39 (PDF 41) — equations (1) to (6) and 7.2 text; 200 dpi image viewed.
page_view: p. 40 (PDF 42) — equations (7) and (8), 7.3 start; 200 dpi image viewed.
page_view: p. 41 (PDF 43) — Figure 15, GRAY and CHIP probabilities; viewed.
page_view: p. 42 (PDF 44) — Figure 16, derived category boundaries; viewed.
page_view: p. 43 (PDF 45) — Figure 17, four panels of 40 to 60 percent contours; viewed.
page_view: p. 44 (PDF 46) — prose, end of 7.3 and section 8 start; text layer, image not viewed.
page_view: p. 45 (PDF 47) — prose, section 8 and start of 9; text layer, image not viewed.
page_view: p. 46 (PDF 48) — prose, section 9, text ends mid-paragraph; text layer, image not viewed.

Pages not viewed as images: PDF 33, 36, 38, 40, 46, 47, 48. These are prose pages; their content was read from the text layer, and the page log says so. No bibliography is in this segment.

## Segment check

Counted: eight numbered equations, (1) to (8), all on PDF 41 and 42, all present as rows. No parameter table and no printed section headings beyond 6.3, 6.4, 7, 7.1 to 7.3, 8 and 9 (all in the note's Scope). Figures 11 to 17 are all on PDF 34 to 45; each is listed.

Checked against the page image (15 items): equations (1) to (8) on PDF 41 and 42, every term, sign, index and integration limit (8 items); the 88 data points, 10 subjects, 91 percent of variance and 500 Nelder-Mead iterations on PDF 42 (4 items); Figure 12 on PDF 35 and Figure 15 on PDF 43 (3 items).

Added: nothing. Every equation, figure and printed heading in the segment already has a row.

Corrected:
- Parameters, Fig 12 onset: "/t/ onset 247 ms (PDF 35)" changed to 247 ms in panel A and 252, 257, 262 ms in panels B to D. The vertical lines on the page differ per panel.
- Simulation 2, Fig 12 protocol: "/t/ onset at 247 ms" changed to the same per-panel onsets.

Page log: lines for PDF 33 to 48 are complete (16 lines). Pages still read from the text layer only: PDF 33, 36, 38, 40, 46, 47, 48. These are prose pages, and the 1.12.389 note's log already says so. The 80 ms GREAT window and the Repp 100 ms figure on PDF 36 were not checked against the image.
