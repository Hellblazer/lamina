# Segment 4 of 4: PDF pages 49 to 63

## Scope

Pages 49 to 63 of "A neural model of sequential movement planning and control of eye movements: Item-Order-Rank working memory and saccade selection by the supplementary eye fields" (tumbler 1.12.404). The segment opens mid-way through section 4.13 (the WM gate loop, begun on p. 48) and closes with the References (pp. 56 to 63). It holds the three remaining basal ganglia (BG) gate loops (4.14 FEF, 4.15 collicular), the Discussion (5 to 5.5), Acknowledgements, and bibliography.

Section headings as printed on these pages:
- 4.13 (continuation, p. 49): the WM rehearsal gate loop, end of text
- 4.14 The FEF loop: Movement of saccade plans from plan layer to output layer (pp. 49 to 51)
- 4.15 Collicular loop: Gating excitation of superior colliculus and saccade production (pp. 51 to 52)
- 5. Discussion (pp. 52 to 55), with 5.1 Rank-selective working memory (p. 53), 5.2 Working memory storage and item selection (p. 53), 5.3 Spatial working memory and coordinate systems (p. 54), 5.4 Basal ganglia gating of working memory (p. 54), 5.5 Supplementary eye field as a selection system (p. 54)
- Acknowledgements (p. 55)
- References (pp. 56 to 63)

This part of the paper finishes the model's three BG gates. Each gate is a pair of striatal medium spiny neuron (MSPN) populations (direct and indirect pathways), a globus pallidus external segment (GPe) stage, and a substantia nigra pars reticulata (SNr) stage that drives a thalamic or collicular gate. The FEF loop lets a plan move from the FEF plan layer to the FEF output layer only when FEF and LIP agree on the same saccade plan. The collicular loop gates excitation of superior colliculus (SC) and is held closed while a central fixation cue is present. The Discussion argues that rank-selective Item-Order-Rank WM and SEF selection explain a range of data, and lists predictions and open questions.

## Content by section

**4.13 continuation (p. 49).** The WM loop's rehearsal gate R opens when the direct pathway is active and closes when the SNr inhibition from the indirect pathway is strong. Gate R controls flow from PFC WM cells M_ir to SEF input cells S_ir^X. Fixation cues at the centre of the visual field engage the indirect pathway and hold the gate closed. Eq. 38 is the gate equation.

**4.14 FEF loop (pp. 49 to 51).** Saccade plans selected by SEF excite FEF plan-layer cells F_i^P. A BG loop then gates whether F^P can excite FEF output-layer cells F_i^O through thalamic gate T_i (Eq. 31 is the FEF output equation, earlier in the paper). The direct pathway B_i^D receives excitation from LIP P_i^L and FEF plan F_i^P and is inhibited by the summed FEF plan activity. The direct pathway therefore fires only when FEF and LIP agree on one plan (p. 49). The indirect pathway B_i^I is set to a constant by Eq. 40, and the GPe cells B_i^G also act as constants (p. 50). SNr cells B_i^N receive direct-pathway inhibition and indirect-pathway inhibition (Eq. 42). Thalamic gate T_i is relieved when B^N falls below 0.3 and opens quickly because of the fast rate in Eq. 43 (p. 51). The authors say this loop lets the model balance planned and reactive saccades, citing TELOS (Brown, Bullock and Grossberg, 2004). Without it, downstream areas could receive inconsistent plans and produce saccadic averaging.

**4.15 Collicular loop (pp. 51 to 52).** FEF output cells F_i^O and LIP cells P_i^L drive SC cells C_i (Eq. 32, earlier). A third BG loop gates this drive. The direct pathway G_i^D (Eq. 44) combines LIP activity above 0.25, FEF output activity passed through the sigmoid f10 (Eq. 45), and sums of LIP and FEF output activity as inhibition. The indirect pathway G_i^I (Eq. 46) is excited only at the location i = 41 (centre of visual field) through the map W_i^F (Eq. 35, p. 48). GPe cells G_i^G (Eq. 47) and SNr cells G_i^N (Eq. 48) complete the loop. SC cannot fire until G^N is sufficiently inhibited. The authors state that two BG loops allow the system to prepare a saccade before the fixation point is removed. Once the cue goes, the indirect pathway falls and the saccade is produced if FEF and LIP still agree.

**5 Discussion (pp. 52 to 55).**
- 5.1 Rank-selective WM (p. 53). The model stores sequences with repeated items at arbitrary positions, using PPC numerosity and rank representations (Nieder et al., 2006; Sawamura et al., 2002), as proposed by Grossberg and Pearson (2008). It extends the superior parietal lobule (SPL) counting-cell account to rank of presented cues, not only of performed actions. The authors note that this prediction needs electrophysiological tests (Nieder et al., 2006, saw enumeration during cue presentation). They list open questions: when the counting population resets, whether all or only task-relevant cues are counted, and whether counting-cell bandwidth limits sequence length.
- 5.2 WM storage and item selection (p. 53). lisTELOS separates Item-Order-Rank WM in PFC from SEF selection gated by BG. LIST PARSE (Grossberg and Pearson, 2008) separates storage from selection too, for verbal and arm sequences. The authors say verbal, spatial and motor WMs may share one circuit (Grossberg, 1978a), and that a unified theory remains to be built.
- 5.3 Coordinate systems (p. 54). Input and output areas use retinotopic frames. WM and SEF selection use a craniotopic frame, stable across the sequence. Evidence for craniotopic coding in SEF (Bon and Lucchetti, 1990; Lee and Tehovnik, 1995; Schall, 1991; Sommer and Tehovnik, 1999) is contrasted with PFC data that show topography but not frame (Rainer, Asaad and Miller, 1998). Further study is required.
- 5.4 BG gating of WM (p. 54). The BG control flow from WM to SEF. Conditional routing (Stocco, Lebiere and Anderson, 2010) is cited as the mechanism. The authors say BG role in WM input and output is recent in the literature (Cools et al., 2007; Frank et al., 2001; Grossberg and Pearson, 2008; O'Reilly and Frank, 2006).
- 5.5 SEF as a selection system (pp. 54 to 55). The SEF is the most expanded model area, with more populations than any other region (Figures 1 and 18). SEF is said to select rank-sensitive saccade plans (Isoda and Tanji, 2002, 2003; Lu et al., 2002), and the authors reconcile this with conflict and action-selection accounts (Nachev et al., 2005; Parton et al., 2007; So and Stuphorn, 2010; Taylor et al., 2007). The text asks what SEF learns (Mann et al., 1988; Chen and Wise, 1995a, 1995b, 1996) and calls for study of how SEF representations change with task and environment.

**Acknowledgements (p. 55).** CELEST (NSF SBE-0354378) and DARPA SyNAPSE (HR0011-09-C-0001).

**References (pp. 56 to 63).** Bibliography. Confirmed on each page; no figures or equations. The citations used in this segment are listed in the Relations section below.

## Architecture and mechanisms

- WM rehearsal gate R (Eq. 38, p. 49): BG loop between PFC WM cells M_ir, MSPNs M^D and M^I, GPe M^G, SNr M^N, and SEF input S_ir^X (from 4.13, begun p. 48).
- FEF plan-to-output gate T_i (Eqs. 39 to 43, pp. 49 to 51): direct pathway B^D (p. 49), indirect pathway B^I as constant (Eq. 40, p. 50), GPe B^G as constant (Eq. 41, p. 50), SNr B^N (Eq. 42, p. 50), thalamic gate T_i (Eq. 43, p. 51). The FEF plan layer F^P, FEF output layer F^O, and LIP P^L are named in the text, defined in earlier sections.
- Collicular gate (Eqs. 44 to 48, pp. 51 to 52): direct pathway G^D (Eq. 44, p. 51), sigmoid signal f10 (Eq. 45, p. 51), indirect pathway G^I with central map W^F (Eq. 46, p. 51), GPe G^G (Eq. 47, p. 52), SNr G^N (Eq. 48, p. 52). Its output inhibits SC cells C_i (Eq. 32, earlier).
- Fixation cue mechanism: the central cue at i = 41 engages the indirect pathway in both the WM loop (through M^I and W^F) and the collicular loop (through G^I and W^F). The two loops are held closed during fixation and open when it is removed.
- Sigmoid signal functions f10 (Eq. 45) and steep sigmoids in the collicular direct pathway; a rectified threshold of 0.25 on LIP activity appears in Eqs. 44 and 46.

## Equations

Each row transcribed from the page image at 200 dpi. "Variables" lists symbols as printed on the page.

| Label as printed | What it defines | Equation transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| (38) | WM rehearsal gate R | (1/20) dR/dt = -0.1R + (1 - R) 20 [0.3 - M^N]^+ | R gate; M^N SNr activity of WM loop | 49 |
| (39) | FEF loop direct pathway B_i^D | dB_i^D/dt = (1 - B_i^D)[3 P_i^L + 20 F_i^P] - (B_i^D + 0.58)[1 + 9 Σ_i F_i^P] | B_i^D direct MSPN; P_i^L LIP; F_i^P FEF plan layer | 49 |
| (40) | FEF loop indirect pathway B_i^I | dB_i^I/dt = -B_i^I + 1.0 | B_i^I indirect MSPN (constant) | 50 |
| (41) | GPe stage B_i^G | dB_i^G/dt = (1 - B_i^G) 0.5 - (B_i^G + 1)[0.12 + 0.08 [B_i^I]^+] | B_i^G GPe; B_i^I indirect MSPN | 50 |
| (42) | SNr stage B_i^N | dB_i^N/dt = (1 - B_i^N) 100 - (B_i^N + 1)[54 [B_i^D]^+ + 80 [B_i^G]^+] | B_i^N SNr; B_i^D; B_i^G | 50 |
| (43) | Thalamic gate T_i | (1/15) dT_i/dt = -0.1 T_i + (1 - T_i) 10 [0.3 - B_i^N]^+ | T_i thalamic gate; B_i^N SNr | 50 |
| (44) | Collicular direct pathway G_i^D | dG_i^D/dt = (1 - G_i^D)[50 [P_i^L - 0.25]^+ + 100 f10(F_i^O)] - (G_i^D + 0.58)[1 + 20 Σ_j [P_j^L - 0.25]^+ + f10(F_i^O)] | G_i^D direct MSPN; P_i^L, P_j^L LIP; F_i^O FEF output | 51 |
| (45) | Sigmoid signal f10 | f10(x) = x^10 / (0.4^10 + x^10) | x generic input | 51 |
| (46) | Collicular indirect pathway G_i^I | dG_i^I/dt = (1 - G_i^I)[5 W_i^F [P_i^L - 0.25]^+] - (G_i^I + 0.58) | G_i^I indirect MSPN; W_i^F central map (Eq. 35); P_i^L LIP | 51 |
| (47) | Collicular GPe stage G_i^G | dG_i^G/dt = (1 - G_i^G) 0.5 - (G_i^G + 1)[0.2 + 0.8 [G_i^I]^+] | G_i^G GPe; G_i^I | 52 |
| (48) | Collicular SNr stage G_i^N | dG_i^N/dt = (1 - G_i^N) 100 - (G_i^N + 1)[54 [G_i^D]^+ + 80 [G_i^G]^+] | G_i^N SNr; G_i^D; G_i^G | 52 |

Equation (38) also sits on p. 49 and is the same WM loop equation as printed in the 4.13 text. The equations at the top of p. 50 (40 to 43) are inside the FEF loop. Equation (48) uses the same SNr form as (42), with the collicular inputs. Equation (46) is the collicular indirect MSPN equation, not an SNr form.

## Parameters

Constants with a value on these pages. "Where used" gives the equation label.

| Symbol and role | Value | Units | Page | Where used |
|---|---|---|---|---|
| Time-scale of gate R | 1/20 | none | 49 | (38) |
| Decay of gate R | 0.1 | none | 49 | (38) |
| Gain on SNr inhibition of R | 20 | none | 49 | (38) |
| Threshold on M^N for R | 0.3 | activity | 49 | (38) |
| Gain on LIP term in B^D | 3 | none | 49 | (39) |
| Gain on FEF plan term in B^D | 20 | none | 49 | (39) |
| Offset in B^D decay term | 0.58 | activity | 49 | (39) |
| Gain on summed FEF plan inhibition | 9 | none | 49 | (39) |
| Constant drive of indirect MSPN B^I | 1.0 | activity | 50 | (40) |
| Constant drive of GPe B^G | 0.5 | none | 50 | (41) |
| GPe baseline term | 0.12 | activity | 50 | (41) |
| GPe modulation by B^I | 0.08 | none | 50 | (41) |
| Constant excitation of SNr B^N | 100 | none | 50 | (42) |
| Gain on direct inhibition of B^N | 54 | none | 50 | (42) |
| Gain on indirect inhibition of B^N | 80 | none | 50 | (42) |
| Time-scale of thalamic gate T | 1/15 | none | 50 | (43) |
| Decay of T | 0.1 | none | 50 | (43) |
| Gain on SNr inhibition of T | 10 | none | 50 | (43) |
| Threshold on B^N for T | 0.3 | activity | 50 | (43) |
| Gain on LIP term in G^D | 50 | none | 51 | (44) |
| Gain on FEF output term in G^D | 100 | none | 51 | (44) |
| LIP threshold for G^D and G^I | 0.25 | activity | 51 | (44), (46) |
| Offset in G^D decay term | 0.58 | activity | 51 | (44), (46) |
| Gain on summed LIP inhibition in G^D | 20 | none | 51 | (44) |
| Sigmoid half-point scale in f10 | 0.4 | activity | 51 | (45) |
| Sigmoid exponent in f10 | 10 | none | 51 | (45) |
| Gain on central-cue term in G^I | 5 | none | 51 | (46) |
| Constant GPe drive in G^G | 0.2 | activity | 52 | (47) |
| GPe modulation by G^I | 0.8 | none | 52 | (47) |
| Gate-related constant excitation of G^N | 100 | none | 52 | (48) |
| Gain on direct inhibition of G^N | 54 | none | 52 | (48) |
| Gain on indirect inhibition of G^N | 80 | none | 52 | (48) |

Parameter count on these pages: 32 rows above (some constants repeat across equations and are listed once per equation).

The centre-of-field index i = 41 (Eq. 35, p. 48) is a model index, not a physical value. The text says W^F picks out i = 41 and zeroes all other locations.

## Figures and tables

Pages 49 to 63 contain no figures. The text refers to Figures 1, 3, 4 and 18 (earlier pages). Table content on these pages is the equation and parameter tables above.

## Simulations

No simulation protocol or results are reported on pp. 49 to 63. The Discussion refers to "our simulations" and to model simulation of SEF microstimulation data (p. 55), but those results are in Section 3, earlier in the paper.

## Claims, predictions and limits (stated by the authors on these pages)

- Predicts that SPL counting cells track the rank of cues as they are presented, not only of sequential actions (p. 53). The authors say this needs electrophysiology to confirm.
- Predicts that rank-selective activity should exist in PFC as broadly tuned representations of preferred rank, if rank-selective WM is inherited from SPL counting cells (p. 53).
- Predicts that SEF selects saccade plans from WM (p. 55), supported by model simulation of microstimulation data (earlier).
- Limit: the authors ask how SEF representations change with learning, task and environment, and call for future study (p. 55). The page does not say SEF learning is absent from the model.
- Limit: the coordinate frame of PFC spatial WM is unknown; the model uses craniotopic WM and SEF (p. 54).
- Limit: the indirect pathway in the FEF loop is held constant in all simulations. The authors say other versions could use it for finer control, as TELOS does (p. 50).
- Claim: without the FEF gate, inconsistent plans could reach downstream areas and cause saccadic averaging (p. 51).
- Claim: the collicular loop lets the system prepare a saccade before the fixation point is removed (p. 52).

## Relations

- Builds on TELOS (Brown, Bullock and Grossberg, 2004), cited for the FEF plan and output gating and for planned and reactive saccades (pp. 50, 51).
- Extends LIST PARSE (Grossberg and Pearson, 2008): "The lisTELOS model goes beyond LIST PARSE by simulating an Item-Order-Rank WM and frontal-parietal resonance in opening BG gates" (p. 53).
- Extends the SPL counting-cell account (Sawamura et al., 2002; Nieder et al., 2006) to presented cues (p. 53).
- Uses the BG gating account of Alexander and Crutcher (1990), Mink (1996), Gancarz and Grossberg (1999), Bullock and Grossberg (1988, 1991), Hikosaka and Wurtz (1983) (pp. 54 and earlier).
- Relates to conditional routing (Stocco, Lebiere and Anderson, 2010) for BG gating of WM output (p. 54).
- Contrasts with SEF conflict-resolution and action-selection accounts (Nachev et al., 2005; Parton et al., 2007; So and Stuphorn, 2010; Taylor et al., 2007) (pp. 54 to 55). The authors say the model unifies a range of data that have hinted at SEF's function without being clear or consistent enough to settle it (p. 55).
- Contrasts with the PFC coordinate-frame evidence of Rainer, Asaad and Miller (1998) (p. 54).
- Cites Grossberg (1978a) for the claim that verbal, spatial and motor WM may use a similar circuit (p. 53).

## Forward and backward references

- Eq. 31, defined earlier (outside this segment). The text on p. 49 says it is the condition under which the FEF loop gate opens: FEF plan layer and LIP in coherence ("Recall that in Equation 31").
- Eq. 32, SC equation, defined in §4.10 (full_text). Used here as the target of the collicular gate (pp. 51 to 52).
- Eq. 35, the central-cue map W_i^F, defined on p. 48 (outside this segment). Used in Eq. 46 (p. 51).
- Eqs. 33 to 37 (MSPN and GPe equations of the WM loop), on p. 48 (outside this segment). Eq. 37 is the WM SNr equation that Eq. 38 uses.
- Eqs. 27 to 30 (FEF plan layer, interneuron, and SC threshold), in §4.9 and §4.10 (full_text). Used in the FEF loop (pp. 49 to 50).
- Eq. 21, signal function f7, and Eq. 17, f4, in §4.6 and §4.7 (full_text).
- Downstream: the later Results (§3) rely on these gates through the model simulations. The Discussion (pp. 52 to 55) relies on the FEF and collicular loops for its account of SEF selection and of the fixation-dependent gate.

## Page log

- page_view: p. 49 — end of §4.13 (WM gate R, Eq. 38); §4.14 start; Eq. 39 (direct pathway B^D)
- page_view: p. 50 — Eqs. 40 to 43 (indirect MSPN, GPe, SNr, thalamic gate T_i); §4.14 text
- page_view: p. 51 — Eqs. 44 to 46 (collicular direct and indirect MSPN, sigmoid f10); §4.15 start
- page_view: p. 52 — Eqs. 47 and 48 (GPe and SNr of the collicular loop); §4.15 end; §5 start
- page_view: p. 53 — §5.1 and §5.2 (text only; no equations)
- page_view: p. 54 — §5.3, §5.4, §5.5 start (text only)
- page_view: p. 55 — §5.5 end; Acknowledgements (text only)
- page_view: p. 56 — References, first page (bibliography)
- page_view: p. 57 — References (bibliography)
- page_view: p. 58 — References (bibliography)
- page_view: p. 59 — References (bibliography)
- page_view: p. 60 — References (bibliography)
- page_view: p. 61 — References (bibliography)
- page_view: p. 62 — References (bibliography)
- page_view: p. 63 — References, last page (bibliography)

Bibliography pages: 56 to 63, confirmed as bibliography on each page.

## Segment check

Counted: 11 numbered equations on pp. 49 to 52 (Eqs. 38 to 48). All 11 are in the equation table. No parameter tables, no figures, no simulation tables on these pages. Printed headings 4.13 (cont.), 4.14, 4.15, 5, 5.1 to 5.5, Acknowledgements and References are all covered.

Added: nothing. No equation, heading or page was missing.

Checked against the page images (pp. 49 to 52, rendered at 200 dpi): all 11 equation rows, every term, sign, index and bracket. Four parameter values (LIP threshold 0.25, f10 with 0.4 and exponent 10, time scale 1/15 on T, gains 54 and 80 on SNr). Three descriptions (the FEF coherence gate on p. 49, the collicular central-cue map on p. 51, the two-BG-loop timing claim on p. 52). Pages 53 to 63 were checked on the text layer only; they have no equations.

Corrected:
- Equation section: "Equation (46) and (48) use the same SNr form as (42)" changed to "Equation (48) uses the same SNr form as (42). Equation (46) is the collicular indirect MSPN equation, not an SNr form." (46) is a direct MSPN membrane equation on p. 51.
- Claims, p. 51: "BG gates prevent inconsistent plans reaching downstream areas and prevent saccadic averaging" changed to "without the FEF gate, inconsistent plans could reach downstream areas and cause saccadic averaging". The text says "could lead to", conditional on the mechanism being absent.
- Relations, p. 55: "explains a range of data these accounts do not" changed to "unifies a range of data that have hinted at SEF's function without being clear or consistent enough to settle it". The text does not contrast with the named accounts in those words.

Not checked: the note's statement that the WM loop's indirect pathway uses the central map W^F (section "Fixation cue mechanism") and that Eq. 31 is the FEF output equation. Neither is on these pages. Page log: every page from 49 to 63 has a line; none was missing. Pages 53 to 63 are logged as page_view but I did not render them in this check.
