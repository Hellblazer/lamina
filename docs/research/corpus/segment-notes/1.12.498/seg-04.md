# Short-Term Memory for Serial Order: The Start-End Model (Henson 1998), segment 4 of 4

## Scope

PDF pages 52 to 65 (printed pages 124 to 137). The segment holds the end of the error classification section, Appendix B (formal statement of the single-trial and multiple-trial versions of SEM, with Table B1), and the reference list (pages 131 to 137 are bibliography, PDF 59 to 65; Table B1 sits wholly on PDF 57; PDF 58, which is printed p. 130, carries the Table B1 note, its footnote on the F-ratio relations and the start of the references).

Printed section headings on these pages:
- Error classification, continued (p. 124 to 125, PDF 52 to 53)
- Appendix B (p. 125, PDF 53)
- Single-Trial Version of SEM, with Presentation and Recall (p. 125 to 127, PDF 53 to 55)
- Multiple-Trial Version of SEM, with Presentation, Retention Interval, Recall, Intertrial interval and Model Parameters (p. 127 to 130, PDF 55 to 58)
- Table B1 (p. 129, PDF 57)
- References (p. 130 to 137, PDF 58 to 65)

The part of the document these pages do: it finishes the scoring scheme for serial recall errors, then gives the full mathematical definition of SEM. The single-trial version covers one list of items with positional start and end markers, cueing, four-stage recall and suppression. The multiple-trial version adds general context, recoding of recalled items, phonological activation and decay, and time-based intervals. The parameter values fitted in Demonstrations 1 to 6 are listed in Table B1.

## Content by section

Error classification, continued (p. 124 to 125). Errors scored against output position are substitutions (transpositions, intrusions, phonological confusions) and omissions. Repetitions are a special class of transposition. Interpositions are transpositions between groups that keep their position within a group (Demonstration 3). Protrusions keep position between trials: input protrusions match the previous list's position, output protrusions match the previous report's position (Demonstration 5). Scoring against input position gives a distribution of omissions and transposition gradients (Demonstration 1). Intrusion gradients compare the current report with the previous trial, and are compared against a flat chance baseline. Citations: Henson (1996), Conrad (1960), Healy (1974).

Appendix B (p. 125). States that SEM has two versions. The single-trial version keeps only tokens from the most recent list and simulates N_L independent recall attempts. The multiple-trial version keeps tokens from earlier lists and reports, adds general context, rehearsal and phonological decay.

Single-Trial Version of SEM (p. 125 to 127). Presentation creates one token per item, with positional codes for item position within a group (eq. B1) and for group position within the list (eq. B2). Recall has four stages. Stage 1 cues each token with an overlap between the cue's positional codes and each token's codes (eq. B3, the overlap function, and an extension to L levels of grouping). Stage 2 is categorical selection (eq. B4): each vocabulary item competes with its most strongly cued token, reduced by its suppression, plus Gaussian noise with standard deviation G_C. Stage 3 is phonological selection (eq. B5): a second competition weights each item by phonological similarity to the Stage 2 winner, its phonological activation and its suppression, plus noise with standard deviation G_P. Stage 4 applies a threshold T_O (omission if below), then suppresses the output item and lets suppression of other items decay (eq. B6). Stages 1 to 5 repeat for each response. Stage 3 is bypassed in Demonstrations 1 to 5 (A_P = G_P = 0), and simplified in Demonstration 6 (A_P = 1, P_s = 1, P_D = 0). The similarity p(u, v) is 1 for identical items, P_s for confusable pairs (the text gives B and G) and P_D for dissimilar pairs (B and H).

Multiple-Trial Version of SEM (p. 127 to 130). Tokens from previous trials remain in memory (N_T greater than N_P). Each token carries a general context component p_C, which drifts by a factor E_C per episode (eq. B7). Each presented item sets its phonological activation to A_P, and all activations decay by exp(-R_P) per episode (eq. B8). Recall cues with positional codes and the current context, and the cue strength is the product of the three overlaps (eq. B9). The model stores only the last N_T tokens; the text says N_T greater than 4 N_P has negligible effect, and the demonstrations used N_T = 30. Each recalled item is recoded as a new token with the cue's codes, and reactivated. Retention (C_D episodes), recall (C_R episodes between items) and intertrial intervals (C_A + C_I contextual changes, and C_I phonological decay episodes) are defined by episode counts. The text says decay could be tied to time, which is left for later work.

Model Parameters (p. 129 to 130). Most parameters are fixed by design (N_P, N_G, N_V) or set to fixed values (S_{O,I}, S_I, S_{O,G}, S_G). Table B1 gives values fitted in Demonstrations 1 to 6. The note on p. 130 gives the relation F_{0,I} = E_{0,I}/S_{0,I}, F_I = E_I/S_I, F_{O,G} = E_{O,G}/S_{O,G}, F_G = E_G/S_G, with S_{O,I} = S_{O,G} = 1.00 and S_I = S_G = 0.80. Some parameters are constant across demonstrations (R_S, T_O). Others change because the model is introduced incrementally (G_C rises from 0.08 to 0.14 when positional codes are added in Demonstration 3) or to fit different data (G_P changes in Demonstration 6).

References (p. 130 to 137). Alphabetical list, Anders and Lillyquist (1971) to Young (1968). Named items relevant to this model include Henson (1996, dissertation; in press item repetition, Ranschburg), Henson, Norris, Page and Baddeley (1996, chaining models), Page and Norris (in press, primacy model), Brown, Preece and Hulme (in press, oscillator-based memory), Murdock (1993, TODAM2), Lewandowsky and Murdock (1989), Lewandowsky and Li (1994), Burgess and Hitch (1992, 1996), Houghton (1990), Estes (1991), Farrand and Jones (1996), Grossberg (1978), Anderson and Matessa (1997), Elman (1990). Page 137 ends with the acceptance date, April 2, 1998.

## Architecture and mechanisms

- Positional start and end markers for items within groups (s_I, e_I) and for groups within the list (s_G, e_G), with exponential change in strength by position. PDF 53, eqs. B1 and B2.
- Multi-level grouping by a product of overlaps over L levels. PDF 54 (p. 126).
- Token: a memory trace with positional item code, positional group code, and (multiple-trial only) general context code. PDF 53 and 56.
- Stage 1 cue matching (positional overlap). PDF 54.
- Stage 2 categorical competition with suppression and Gaussian noise. PDF 54.
- Stage 3 phonological competition over phonological similarity and activation (set to zero in Demonstrations 1 to 5). PDF 55.
- Stage 4 output threshold T_O, suppression r set to 1 on output, and recovery of suppression. PDF 55.
- Suppression recovery and phonological activation decay, both exponential per response or episode. PDF 55 and 56.
- General context drift per episode (E_C), with the cue at current context 1.00. PDF 56.
- Store limit N_T, overwriting the oldest token. PDF 57.
- Recoding of each recall as a new token (positional codes of the cue). PDF 57.

## Equations

| Label as printed | What it defines | Transcribed equation | Variables | PDF page |
|---|---|---|---|---|
| (B1) | Start and end marker strengths of item i within group g | s_I(i) = S_{O,I}(i) S_I^(i-1);  e_I(i) = E_{0,I} E_I^(N_I(g)-i) | S_{O,I}, S_I, E_{0,I}, E_I, N_I(g) | 53 |
| (B2) | Start and end marker strengths of group g within the list | s_G(g) = S_{0,G} S_G^(g-1);  e_G(g) = E_{0,G} E_G^(N_G-g) | S_{0,G}, S_G, E_{0,G}, E_G, N_G | 53 |
| (B3) | Cue strength of token t for response j, from positional overlaps | q^(t)(j) = o(p_I^(t), p_I^(j)), o(p_G^(t), p_G^(j)) | p_I, p_G: positional codes | 54 |
| overlap (displayed, unnumbered) | Overlap between two positional code vectors | o(p^(t), p^(j)) = (p^(t) . p^(j))^(1/2) exp{ -( sum_k (p_k^(t) - p_k^(j))^2 )^(1/2) } | p: two-component code, k indexes components | 54 |
| multi-level (displayed, unnumbered) | Cue strength across L grouping levels | q^(t)(j) = prod_m o(p_m^(j), p_m^(t)) | m = 1..L, p_m codes | 54 |
| (B4) | Stage 2 categorical competition strength | c_c^(u) = max{ q^(t) : i(t) = u } (1 - r^(u)) + n_C | i(t): item of token t; r^(u): suppression; n_C ~ N(0, G_C) | 54 |
| (B5) | Stage 3 phonological competition strength | c_P^(u) = c_c^(u) + p(u,v) a_P^(v) (1 - r^(u)) + n_P | p(u,v): phonological similarity; a_P^(v): activation of v; n_P ~ N(0, G_P) | 55 |
| (B6) | Suppression recovery per response | r^(u) -> r^(u) exp(-R_S) | R_S: decay rate of suppression | 55 |
| (B7) | General context drift per episode | p_C^(t) -> p_C^(t) E_C | E_C < 1 | 56 |
| (B8) | Phonological activation decay per episode | a_P^(u) -> a_P^(u) exp(-R_P) | R_P: decay rate of phonological activation | 56 |
| (B9) | Cue strength in the multiple-trial version | q^(t)(j) = o(p_I^(t), p_I^(j)) . o(p_G^(t), p_G^(j)) . o(p_C^(t), p_C^(j)) | p_C: general context | 56 |

Note on the table: the displayed p(u,v) rule in Stage 3 (p(u,v) = 1 if u = v; P_s if confusable; P_D if dissimilar) and the activation rule (a_P^(v) = A_P if v was in the most recent list, else 0) are given in the text on p. 55, not as numbered equations. They are recorded under Parameters.

## Parameters

- S_{O,I} = 1.00 and S_{0,G} = 1.00 (p. 130 note; "S_{O,I} = S_{O,G} = 1.00").
- S_I = 0.80 and S_G = 0.80 (p. 130 note).
- N_T = 30 (p. 129, "Demonstrations reported here used N_T = 30").
- A_P = 0 and G_P = 0 in Demonstrations 1 to 5 (p. 127; Stage 3 bypassed).
- A_P = 1, P_s = 1, P_D = 0 in Demonstration 6 (p. 127; simplified Stage 3).
- Table B1, p. 129 (PDF 57), values by demonstration (Demo 1 to 6), columns F_{O,I}, F_I, F_{O,G}, F_G, G_C, G_P, R_S, R_P, T_O, E_C, C_P, C_D, C_R, C_I, C_A. Full table:

| Demo | F_OI | F_I | F_OG | F_G | G_C | G_P | R_S | R_P | T_O | E_C | C_P | C_D | C_R | C_I | C_A |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| 1 | 0.60 | 0.60 | - | - | 0.08 | - | 0.50 | - | 0.35 | - | - | - | - | - | - |
| 2 | 0.60 | 0.60 | - | - | 0.08 | - | 0.50 | - | 0.35 | - | - | - | - | - | - |
| 3 | 0.40 | 0.60 | 0.00 | 0.60 | 0.14 | - | 0.50 | - | 0.35 | - | - | - | - | - | - |
| 4 | * | 0.60 | * | 0.60 | 0.14 | - | 0.50 | - | 0.35 | - | - | - | - | - | - |
| 5 | 0.60 | 0.60 | - | - | 0.08 | - | 0.50 | - | 0.35 | 0.98 | 1 | 0 | 1 | * | 5 |
| 6 | 0.60 | 0.60 | - | - | 0.06 | * | 0.50 | 0.20 | 0.35 | 0.98 | 1 | * | 1 | 0 | 5 |

The table note says "-" means not relevant or set to zero, and "*" means varied within the demonstration. Demonstration 4 has F_{O,I} varied (*) and F_{O,G} varied (*). Demonstration 6 has G_P and C_D varied.

Count of distinct constants with values on these pages: 23 (4 from the p. 130 note and N_T, 3 from the Demo 6 simplification, 15 Table B1 columns).

## Figures and tables

- Table B1, p. 129 (PDF 57): parameter values for Demonstrations 1 to 6. Data-fitting table; the values are fitted, not observed.
- No figures appear on these pages.

## Simulations

- Demonstrations 1 to 6 are named on these pages (error types at p. 124 to 125 cite Demonstrations 1, 3, 5 and 6; Table B1 lists their parameters). Their protocols, inputs and results are in the body before PDF 52 and are not on these pages. No simulation result is reported on PDF 52 to 65.

## Claims, predictions, limits

- The authors say that a storage limit of N_T greater than 4 N_P has negligible effect on predictions, and that N_T = 30 was used (p. 129).
- The authors say the phonological stage was effectively bypassed in Demonstrations 1 to 5 (A_P = G_P = 0), and that for lists of nonconfusable items this does not affect the predictions (p. 127).
- The authors say that decay of phonological activation and suppression might be uncoupled from contextual change by time-based parameters, and that this is beyond the scope of the present model (p. 129).
- The authors say the single-trial and multiple-trial versions differ only in Stage 1 and Stage 4 of recall (p. 128).
- Intrusion gradients from successive lists cannot always be assigned to within-trial or between-trial interference, but a comparison with a flat chance baseline is still possible (p. 125).
- The parameter fits are described as fitted to the data of each demonstration; some changes between demonstrations are said to be needed for incremental exposition and for fitting different data sets (p. 130).

## Relations

- Conrad (1960) for serial order intrusions; the text says protrusions are preferred to this term.
- Healy (1974) for the item and order distinction.
- Henson (1996) for error classification (p. 124). Henson, Norris, Page and Baddeley (1996) is in the references; these pages do not cite it.
- Lewandowsky and Murdock (1989), Lewandowsky and Li (1994), Murdock (1993) and Burgess and Hitch (1992) appear in the references; the text on these pages does not say which of them SEM builds on.
- The text on p. 124 and p. 125 names Demonstrations 1 to 6 of this article; they are the article's own results.

## Forward and backward references

- Symbols defined here and used earlier in the paper: S_{O,I}, S_I, E_{0,I}, E_I, S_{0,G}, S_G, E_{0,G}, E_G, G_C, G_P, R_S, R_P, T_O, E_C, C_P, C_D, C_R, C_I, C_A, A_P, P_s, P_D, N_T. I did not search full_text for where each is first defined in the body, so the location of their first mention before PDF 52 is not recorded here.
- Demonstrations 1 to 6 are referred to on these pages; their definitions are in the body, not in this segment.
- The results of Demonstrations 1 to 6 are reported in the body before PDF 52. These pages do not say which of those results use the equations here.

## Page log

- page_view: p. 52 (PDF; printed 124) — error classification, end of the section, text layer only; no image viewed.
- page_view: p. 53 (printed 125) — end of error classification, APPENDIX B, Single-Trial Version of SEM, Presentation, eqs. B1, B2; viewed at 200 dpi.
- page_view: p. 54 (printed 126) — Recall, eqs. B3 and overlap, multi-level product, B4; viewed at 200 dpi.
- page_view: p. 55 (printed 127) — Stage 3 eq. B5, p(u,v) and activation rule, Stage 4 eq. B6, Multiple-Trial Version intro; viewed at 200 dpi.
- page_view: p. 56 (printed 128) — Multiple-Trial Presentation, eqs. B7 and B8, Retention Interval, Recall, eq. B9; viewed at 200 dpi.
- page_view: p. 57 (printed 129) — N_T storage limit, Stage 4 recoding, Intertrial interval, Model Parameters, Table B1; viewed at 200 dpi.
- page_view: p. 58 (printed 130) — Table B1 note, footnote text on F ratios and S values, start of references (Anders to Brown); viewed at 200 dpi (segment check, sv-58.png).
- page_view: p. 59 (printed 131) — references Burgess and Hitch to Ebbinghaus; text layer only.
- page_view: p. 60 (printed 132) — references Ellis to Grossberg; text layer only.
- page_view: p. 61 (printed 133) — references Grossberg to Hitch and Morton; text layer only.
- page_view: p. 62 (printed 134) — references Houghton to Lewandowsky and Murdock (1989); text layer only.
- page_view: p. 63 (printed 135) — references Li and Lewandowsky to Murdock 1993 region, Murdock 1993 end; text layer only.
- page_view: p. 64 (printed 136) — references Murdock 1995 to Ratcliff; text layer only.
- page_view: p. 65 (printed 137) — references Reitman to Young, acceptance date April 2, 1998; text layer only.

Bibliography pages: 58 to 65 (PDF; printed 130 to 137). PDF 58 is partly body (Table B1 note and footnote text) and partly bibliography; the other seven pages are bibliography only. Pages 52, 58 to 65 were read from the text layer and not viewed as images, so this segment does not meet the brief's image-per-page requirement for those pages.

## Segment check

Counted: numbered equations on PDF 53 to 56 are B1, B2, B3, B4, B5, B6, B7, B8 and B9 (nine), plus the unnumbered overlap function (PDF 54) and the unnumbered multi-level cue product (PDF 54). The note has a row for each. Parameter table: Table B1 on PDF 57 (six demonstrations, fifteen columns). Printed headings: all listed in Scope are present. No figures on PDF 52 to 65. Footnote on PDF 58 gives the F-ratio relations and S values.

Added: nothing. The table, equations, footnote and headings are all covered.

Corrected:
- Scope: "PDF 58 carries the last lines of Table B1" changed to "Table B1 sits wholly on PDF 57; PDF 58 carries its footnote, the F-ratio note on p. 130 and the start of the references." The table ends on PDF 57.
- Claims: the time-decay sentence changed from "may be decoupled ... by time parameters" to "might be uncoupled ... by time-based parameters, and that this is beyond the scope of the present model", which is the printed wording.
- Page log p. 58: "text layer only; no image viewed" changed to viewed at 200 dpi.

Checked against page images (PDF 53 to 58), 20 items: equations B1, B2, the overlap function, the multi-level product, B3, B4, B5, B6, B7, B8, B9 (each term, sign, index and summation checked); Table B1 values for Demos 1, 3, 4, 5 and 6 (including the asterisks and the zero in Demo 3 F_OG); the footnote values S_{O,I} = S_{O,G} = 1.00 and S_I = S_G = 0.80; N_T = 30; the Demo 6 simplification A_P = 1, P_s = 1, P_D = 0. No errors found in these, and the note's equation rows, parameter values and page descriptions match the page images.

Not viewed as images: PDF 52 and PDF 59 to 65 (text layer only). These are the start of the error-classification text and the bibliography. The Page log lines for them state that. No equations or parameter values are on them.
