# S07 matching-search

Level 2 document. It is built from the paper extracts in `papers/` (section 10 lists the thirteen used), the round 1 S07 report (revision r2, parts 1 to 3, in T3 collection art-architecture), and lamina's `cortical/match` package read at the locators given. A claim that rests on the round 1 report alone is marked [report]. An inference is marked [inferred].

## 1. Scope

S07 computes the match between a bottom-up item pattern and the top-down template of the winning category, the vigilance test on that match, the orienting activity and reset gates that a failed match charges, match tracking that raises vigilance after a predictive error, and the search that follows a reset.

The category choice, the template and weight learning, and the ART learning gate belong to S06 (object-scene). This document cites S06 for them and does not restate them. The item working memory that supplies the pattern is S08 (working-memory). The masking-field chunk layer that receives the reset gates is S09 (chunking-language). The thalamic and laminar realisation of reset and vigilance is S14 (laminar-thalamocortical).

## 2. Model lineage

| Model | Tumbler | Year and venue | What it adds to the match and reset | Replaced or absorbed by |
| --- | --- | --- | --- | --- |
| Grossberg 1980 | 1.12.380 | 1980, Psych Review 87:1-51 | Learned top-down template matched at F(1); mismatch suppresses F(1) and triggers nonspecific arousal; arousal resets F(2) by antagonistic rebound in gated dipoles, with a rebound when I* > I + A (A36, p.51); learning only during resonance (p.28). No vigilance rho and no 2/3 Rule `papers/1.12.380.md §1, §3, §10` | ART 1 (1.89.21), which gives the first full system of equations for the design |
| ART 1 | 1.89.21 | 1987, CVGIP 37:54-115 | Binary F1 with the 2/3 rule; orienting node A; vigilance rho = P/Q; reset as an event | Fuzzy ART (1.12.275 p.762: identical to ART 1 for binary inputs and fast learning); ART 2 for analog input |
| ART 2 | 1.89.25 | 1987, Applied Optics 26:4919-4930 | Analog F1 with three L2 normalisations (eqs 5, 6, 9); orienting pattern r (eq 20); reset test (eq 21) | Its STM equations are reused by ART 3 (1.89.22 p.150); not extended in the store |
| ART 3 | 1.89.22 | 1990, Neural Networks 3:129-152 | Chemical-transmitter search; one reset node r^b (eq 44) that zeroes the field | None in the store [inferred] |
| Fuzzy ART | 1.12.275 | 1991, Neural Networks 4:759-771 | Fuzzy AND (MIN) match |a ^ w| / |a| >= rho (eq 6); complement coding; box size bound |R_j| <= M(1 - rho) (eq 36) | Fuzzy ARTMAP (1.89.35) |
| ARTMAP | 1.12.315 | 1991, Neural Networks 4:565-588 | Map field and inter-ART reset (eq 36); match tracking (eqs 37 to 40) | Fuzzy ARTMAP (1.89.35) |
| Fuzzy ARTMAP | 1.89.35 | 1992, IEEE TNN 3:698-713 | Fuzzy ART modules; match tracking raises rho_a to slightly above the match (eq 36, p.704) | None in the store [inferred] |
| ARTPHONE | 1.12.311 | 1997, JEP:HPP 23:481-503 | Continuous orienting node: m (eq 12), a = psi max(0, rho - m) (eq 13), decay of the chunk by a (eq 14) | Only the continuous orienting law of the store; PHONET (1.12.585) has no orienting node |
| SMART | 1.12.348 | 2008, Brain Research | Spiking thalamocortical match and reset. The reset is a nonspecific burst that reaches layer 5 and, through habituating layer 6I, layer 4 (§2.6, §2.7, pp.21-22; words and simulation). ACh gates the layer 5 AHP (eq 28, p.30) | No match, vigilance or orienting equation; the paper prints none (section 8) |
| iSTART (Grossberg and Seidman) | 1.12.396 | 2006, Psych Review 113:483-525 | ART with vigilance fixed high (the orienting gain rho, p.19) and mismatch bursts that rebound a dipole when they exceed A (A29, A30, p.57); no new match or reset equation | A parameter setting of ART, not a new reset law |
| LAMINART (Raizada and Grossberg) | 1.12.354 | 2001, Visual Cognition | Attention in layer 6, folded through the layer 6 to 4 path (eqs 14, 17, 18) and direct to layer 2/3 (eqs 20, 21); no reset or vigilance term | Lamina's laminart package (section 8) |
| KG14 | 1.12.330 | 2014, Frontiers in Psychology 5:1053 | Supervised reset gate: R_j = 1 when c_j > 0.2 and c^M_j is empty or J; R_j = 0 when c^M_j is not J (eq 11, p.12). R_j gates eq 6, so a chunk committed to another list is shut | Lamina's KG14 field (cortical/kg14) |
| ARTWORD | 1.12.389 | 2000, Psych Review 107 (1999 preprint text) | Habituative collapse only; the mismatch reset is described (pp.13-14) but has no term in A1 to A5 | Not reset-bearing |
| PHONET | 1.12.585 | 1999, Perception and Psychophysics 61:1477-1500 | Transient and sustained working memories read as a ratio; no match or reset term | Not reset-bearing |

The line of descent that S07 needs is ART 1, then Fuzzy ART for the analog match, then ARTMAP and Fuzzy ARTMAP for match tracking, with ARTPHONE giving the continuous orienting node. SMART gives a thalamic account of reset in words and simulation, with no equation. ART 2 and ART 3 are separate lines of analog and transmitter search, and their match and reset equations are printed in full in the extracts but are not carried forward by later models in the store.

## 3. Circuit

The matching cycle has six stages. Each stage is listed with its drive and its output. The paper gives the population where it gives one; a stage that a paper does not split into populations is described as an equation.

| Stage | Drive | Output | Printed in | Note |
| --- | --- | --- | --- | --- |
| A. Item pattern | Item activity x_i from the working memory; for ART 2 the bottom level w_i | Normalised pattern (x_i = x_i / sum x in lamina; L2 in ART 2) | ART 2 eqs 8, 9 (p.7); KG14 eq 6 | Normalisation choice is a departure for lamina (section 8) |
| B. Template read-out | Winner J; its top-down weights z_Ji or W_iJ | Expectation V_i; for ART 1, X = I when F2 is inactive and X = I ^ V when it is active | ART 1 eq (47), p.82; ART 2 eq 4 (p.7) | Gain H = h(c_J) in lamina is engineered (section 8) |
| C. Match | A and B | m, the match of input and template | Section 4.1 | Form differs across the lineage |
| D. Orienting node | P times input count, Q times active count (ART 1 eq 2); or psi s max(0, rho - m) (ARTPHONE eq 13) | Arousal a | ART 1 eq 2 (p.69), ARTPHONE eq 13 (p.497) | ART 1 gives no membrane equation for A (1.89.21 §2) |
| E. Reset | A charges the active category; the category is suppressed for the presentation or its chunk is decayed | Suppressed or decayed category | ART 1 eq 4 (event); Fuzzy ART eq 7 (T_J = -1); ART 3 eq 45 and the zeroing list (p.152); ARTPHONE eq 14 | The continuous form in the lineage is ARTPHONE eq 14 |
| F. Match tracking | Predictive error on the map field | Raised vigilance rho_a | ARTMAP eqs 39, 40 (p.584); Fuzzy ARTMAP eq 36 (p.704) | Not built in lamina (section 8) |
| G. Search | Next winner after reset | New category, or the first node that passes the test | ART 1 eqs 102 and 103 (p.96); Theorem 7 (p.101); ARTMAP eq 41 | Search order is proved for ART 1 only [1.89.21] |
| H. Attentional path, layers 6 and 4 | Attention (Gaussian, eq 14) into layer 6; layer 6 to layer 4 on-center eta+ x (eq 17) | Layer 4 output (eq 18), balancing the on-center against the interneuron off-surround | LAMINART eqs 14, 17, 18 (1.12.354, pp.23-24) | Attention is subthreshold by design (p.11); no reset in this path |

Population detail for the SMART realisation, from 1.12.348 Table 2 (p.8) and §2 (pp.21-22). Layer 6II of V1 sends a modulatory feedback to LGN core cells and a driving input to the TRN (Table 2). The nonspecific nucleus is driven by convergent bottom-up excitation and inhibited by TRN, and projects to the layer 1 apical dendrites of layer 5 (§4.1; Table 2). The nonspecific burst reaches layer 1, drives layer 5 bursts, which activate layer 6I and layer 4, and the habituated transmitter on 6I to 4 favours weakly active cells (§2.6, §2.7; words and simulation). Nucleus basalis ACh gates the layer 5 AHP (eq 28, p.30). The extract gives no rule for when a layer 5 cell bursts, so that point is not carried here.

LAMINART's layer 6 to layer 4 path is the nearest the held papers come to an attentional match, and it carries no reset [1.12.354]. Attention enters layer 6 with coefficient 1 (eq 14, p.23). Layer 6 reaches layer 4 through an ungated on-center eta+ x, with eta+ = 2.1 (eq 17, p.24). Layer 4 is inhibited by f(sum W+ m) (eqs 17 and 18, p.24), and the equilibrium y = (C + eta+ x - f) / (1 + C + eta+ x + f) (eq 18) sets the balance. The paper calls the path modulatory (pp.10 to 11), but the W+ and W- magnitudes that decide whether it drives or modulates are not printed. iSTART does not change this circuit. It sets vigilance and the dipole arousal (section 4.2).

## 4. Equations of record

### 4.1 The match law

The printed match takes four forms in the lineage. A row gives the form, the locator and the note that a build needs.

| Paper | Form of m or r | Locator | Reset test | Note |
| --- | --- | --- | --- | --- |
| ART 1 | X = I ^ V when F2 is active, X = I when inactive; m = |X| / |I| | eq 47 (p.82); 2/3 rule defined p.64 | reset when |X|/|I| < rho (eq 23, p.76; eq 73, p.88) | Binary |
| ART 2 | r_i = (u_i + c p_i) / (e + |u| + |cp|) | eq 20 (p.8) | ||r|| < rho (eq 21, p.8); eq 22 (p.9) is ||r|| with e = 0 | Analog; needs the L2 normalisation of eqs 5, 6, 9 |
| ART 3 | r^b_i = (y^a2_i + y^b2_i) / (p^b_3 + |y^a2| + |y^b2|) | eq 44 (p.152) | ||r^b|| < rho^b (eq 45, p.152); 0 < rho^b < 1 (eq 46) | One reset node for the hierarchy (section 9) |
| Fuzzy ART | |I ^ w_J| / |I| with the fuzzy AND | eq 6 (p.764) | |I ^ w_J| / |I| < rho resets (eq 7, p.764, sets T_J = -1) | Analog; |I| constant by complement coding (eqs 9, 10, 13) |
| Fuzzy ARTMAP | |I ^ w_J| / |I| | eq 7 (extract §3, pp.700-701) | eq 9 | Same as Fuzzy ART; page per equation not recorded in the extract |
| ARTPHONE | m = sqrt(sum_i (I_i + w_i)^2) / (|I| + |w|) | eq 12 (p.497) | Drives a = psi max(0, rho - m) (eq 13, p.497) | Euclidean ratio; single input and template |
| KG14 (supervised) | Discrete: is chunk c_j committed to J, to another list, or to none | eq 11 (p.12) | R_j = 1 when c_j > 0.2 and c^M_j is empty or J; R_j = 0 when c^M_j is not J (c_j <= 0.2 with c^M_j = J is undefined) | Binary gate per chunk, not an overlap |
| Lamina OVERLAP | m = sum_i min(xh_i, H V_i + 1 - H) | MatchReset.java:304-310 | Continuous drive (section 8) | Fuzzy AND with L1 normalisation |
| Lamina SHAPE | m = max(0, (1 - H) + H r), r the Pearson correlation of deviations | MatchReset.java:302-303, 322-349 | Continuous drive | Engineered (RDR-100, lamina-63u) |
| Lamina IDENTITY | m = 1 - H mu, mu the teacher's mismatch in {0, 1} | MatchReset.java:285-287 | Continuous drive with vigilance 1 | Continuous form of KG14 eq 11 |
| iSTART (vigilance fixed high) | ART 1 form, unchanged | eq 47 (1.89.21 p.82); rho p.19 (1.12.396) | Same as ART 1 at the chosen rho | The paper prints no numeric vigilance; 0.5 and 0.8 are in Fig 3 only |
| LAMINART layer 4 | No match; y = (C + eta+ x - f(sum W+ m)) / (1 + C + eta+ x + f) | eq 18 (1.12.354 p.24) | None | Layer 4 balances bottom-up and top-down input; the paper prints no comparison |

Recommended form [inferred]. For analog input the stack should build the Fuzzy ART match (eq 6 of 1.12.275) with |I| held constant, rather than the ART 2 norm ratio or ARTPHONE's Euclidean ratio. Three reasons. The Fuzzy ART form is ART 1 eq 47 with the intersection replaced by the fuzzy AND, and the paper states the two coincide for binary input (1.12.275 p.762). It keeps rho on the ART 1 scale (eqs 4 and 5 of 1.89.21, p.69), where rho in [0, 1] is the fraction of the input that must be matched. And the ART 2 form needs the L2 normalisation of two levels and a second norm in the denominator, which the stack does not build. ARTPHONE's eq 12 is printed for one input and one template, which is the single-category case, so it is a poorer fit for the chunk field.

### 4.2 The orienting and reset law

| Paper | Orienting drive | Reset action | Locator |
| --- | --- | --- | --- |
| ART 1 | Net excitation P|I| against inhibition Q|X| | Event: reset of F2 when rho > |X|/|I| | eq 2 (p.69), eq 4 (p.69), eq 23 (p.76, render) |
| ART 2 | Threshold on rho / (e + |r|) | Event: reset when |r| < rho | eq 21 (p.8) |
| ART 3 | Reset node r^b from the two F2 layers | Zeroes layers 1 and 3 and the bound transmitter pools | eqs 44 to 46, p.152 |
| Fuzzy ART | Threshold on the match | T_J = -1 for the presentation | eq 7 (p.764) |
| ARTPHONE | a = psi max(0, rho - m) | Decays the chunk: u(delta + a) | eqs 13, 14 (p.497) |
| SMART | Nonspecific burst from mismatch; no equation, and the paper does not say how it is graded | Layer 5 burst, then the habituated 6I to layer 4 transmitter favours weakly active cells (§2.6, §2.7, pp.21-22; words and simulation) | 1.12.348 pp.21-22 |
| KG14 | Binary gate R_j | Gates off the chunk's bottom-up and self input | eq 11 (p.12) |
| iSTART | Nonspecific arousal burst from mismatch (Fig 2c, p.18; no equation); a mismatch burst above A rebounds a dipole (A29, A30, p.57) | Reset of F2 categories (Fig 2c) | 1.12.396 table p.18; A29, A30 p.57 |
| Grossberg 1980 | Nonspecific arousal from suppressed F(1) activity (§6, p.12; no equation) | Off rebound in the F(2) gated dipoles when arousal steps from I to I* > I + A (A36, A37, p.51) | 1.12.380 A23 to A37, pp.50-51 |
| LAMINART | No reset or orienting term | None | 1.12.354 eqs 1 to 23 (no reset or vigilance term) |
| Lamina | psi s max(0, rho - m) with a first-order node | Gate R_j charged by kappa a h(c_j), decay of c by iota R_j | MatchReset.java:258, 265, 266 |

Recommended form [inferred]. The stack should use the ARTPHONE pair, eq 13 for the drive and eq 14 for the action, with the ART 1 event (eq 4) as the threshold it approximates. ARTPHONE is the only printed continuous orienting law in the store, and it prints both psi and rho with values (psi 20 and rho 0.9, Fig 18, p.498). Its eq 13 has no time constant and no input-on factor, and the lamina node adds both (section 8), so a build should record both additions as engineered.

### 4.3 Match tracking

| Paper | Law | Locator | Note |
| --- | --- | --- | --- |
| ARTMAP | Trigger |x^ab| < rho |y^b| (eq 36, p.583); rho_a relaxes by d rho_a/dt = (rho_bar_a - rho_a) + gamma R r^c_a, gamma >> 1 (eq 40, p.584); r_a = 1 when rho_a |a| - |x^a| > 0 (eq 39, p.584) | pp.583-584 | No epsilon in the paper; gamma has only the bound >> 1 |
| Fuzzy ARTMAP | |x^ab| < rho_ab |y^b| (eq 35, p.704); rho_a raised to slightly above |A ^ w_J| / |A| (eq 36, p.704) | p.704 | Increment epsilon not printed; "slightly larger" is the only statement |
| ART 1 | Vigilance raised by environmental feedback (section 10) | 1.89.21 section 10 [report] | Discrete, no law |
| SMART | None printed. ACh gates the layer 5 AHP through eq 28; §2.8 gives vigilance in words | eq 28, p.30; §2.8, pp.21-22 | No vigilance variable, no match variable, no threshold |

Recommended form [inferred]. Build match tracking from ARTMAP eq 40 because it is the only printed continuous law. Its gamma is unprinted numerically, and the form is the one the paper gives for the map field, not for a single category. Fuzzy ARTMAP eq 36 is the discrete limit of the same idea and is the check on the ARTMAP form.

### 4.4 Printed equations for the recommended set

Transcribed from the extracts. Locators are the extract file and the printed equation and page.

Match and reset, ART 1 (`papers/1.89.21.md`, section 3 table):
- eq (2), p.69: P|I| > Q|X|. Orienting node A receives net excitation.
- eq (3), p.69: rho = P/Q.
- eq (4), p.69: reset initiated when rho > |X|/|I|.
- eq (5), p.69: reset prevented when rho <= |X|/|I|.
- eq (6), p.70: rho <= 1. The sentence that A is never activated while F2 is inactive precedes this equation on pp.69-70.
- eq (47), p.82: X = I when F2 is inactive; X = I ^ V(J) when node J is active.
- eq (50), p.83: |I ^ V(J)| >= rho |I| is necessary for no reset of J.

Match, Fuzzy ART (`papers/1.12.275.md`):
- eq (6), p.764: |I ^ w_J| / |I| >= rho resonates.
- eq (7), p.764: reset sets T_J = -1 for the presentation.
- eq (23), p.766: learning is applied only when the match criterion (6) holds.
- eq (36), p.767: |R_j| <= M(1 - rho) for complement-coded boxes, with M = 2 in the simulations.

Orienting, ARTPHONE (`papers/1.12.311.md`):
- eq (12), p.497: m = sqrt(sum_i (I_i + w_i)^2) / (|I| + |w|).
- eq (13), p.497: a = psi max(0, rho - m).
- eq (14), p.497: du_j/dt = g(r) {(beta - u_j) z_jw w_j+ - u_j (delta + a)}.
- eq (4), p.491: dz_jw/dt = zeta (1 - z_jw) - h(w_j+) z_jw; eq (6), p.491: h(x) = lambda x + mu x^2.

Reset, ART 3 (`papers/1.89.22.md`):
- eq (44), p.152: r^b_i = (y^a2_i + y^b2_i) / (p^b_3 + |y^a2| + |y^b2|).
- eq (45), p.152: reset occurs if |r^b| < rho^b.
- eq (46), p.152: 0 < rho^b < 1.

Match tracking, ARTMAP (`papers/1.12.315.md`):
- eq (36), p.583: |x^ab| < rho |y^b| triggers the inter-ART reset R = 1.
- eq (38), p.583: rho_a > |a ^ z_J| / |a|.
- eq (40), p.584: d rho_a/dt = (rho_bar_a - rho_a) + gamma R r^c_a, with gamma >> 1.

Supervised reset, KG14 (`papers/1.12.330.md`):
- eq (11), p.12: R_j = 1 when c_j > 0.2 and c^M_j is empty or J; R_j = 0 when c_j >= 0 and c^M_j is not J. The branch condition leaves c_j <= 0.2 with c^M_j = J undefined (1.12.330 §9 item 6).

## 5. Parameters

### 5.1 Printed constants for the recommended set

| Symbol | Printed value | Where | Model |
| --- | --- | --- | --- |
| rho (ARTPHONE orienting) | 0.9 | Fig 18 caption, p.498 | ARTPHONE |
| psi | 20 | Fig 18 caption, p.498 | ARTPHONE |
| kappa | 0 in Fig 18; 100 in Fig 7 | Fig 18 caption p.498; Fig 7 caption p.488 | ARTPHONE |
| delta, lambda, mu, zeta, theta | 0.28, 0.1, 2.2, 0.11, 0.22 (Fig 7); theta 0.2 (Fig 12, p.494) | Fig 7 caption p.488; Fig 12 caption p.494 | ARTPHONE |
| tau (integration gate) | 350 ms | Fig 7 caption; text p.491 | ARTPHONE |
| rho (ART 1 vigilance) | 0 < rho <= 1; values in the captions of Figs 7 to 9 | eq (6), p.70; Table 1 p.89 | ART 1 |
| P/Q | rho = P/Q | eq (3), p.69 | ART 1 |
| rho (Fuzzy ART) | 0.4 | Figs 8 and 10 captions, pp.767, 769 | Fuzzy ART |
| alpha | near 0 (conservative limit) | Figs 8, 10 captions | Fuzzy ART |
| beta | 1 (fast learning) | eq (8), p.764 | Fuzzy ART |
| M | 2 | §5, p.767 | Fuzzy ART |
| rho (ART 2) | 0.95 (Fig 8a); 0 (Fig 8b to e) | Fig 8 caption, text after eq 21 | ART 2 |
| c, d, a, b, theta | 0.1, 0.9, 10, 10, 0.2 (theta = 1/sqrt(M) in the text) | Fig 7 and Fig 8 captions; text p.4928 | ART 2 |
| e | 0 in the simulations | text before eq 20 | ART 2 |
| p^b_3 | 0.0001 | Table 4, p.151 | ART 3 |
| p^b_5, p^b_6 | 0.1, 1.0 | Table 4, p.151 | ART 3 |
| rho (ART 3) | .98, .94, .9, then .98 | eqs 19 to 22, pp.143 to 145 | ART 3 |
| delta t | .005 | eq 23, p.149 | ART 3 |
| rho_bar_a | 0 and 0.7 | §3.2, pp.571-572; Table 2 p.572 | ARTMAP |
| gamma | gamma >> 1 | eq 40, p.584 | ARTMAP |
| rho_bar_a | 0 (circle, letter); 1.0, 0.95, 0.9 (spirals) | Fuzzy ARTMAP §3 and Table I | Fuzzy ARTMAP |
| rho_ab | No value printed; the paper says any value "between 0 and 1" leaves fast-learn results unchanged | p.705 | Fuzzy ARTMAP |
| threshold (KG14 reset) | 0.2 | eq 11, p.12; §5.3 p.9 | KG14 |
| f0 (KG14 signal) | 0.75 | eq 9, p.11 | KG14 |
| rho (iSTART) | No numeric value; 0.5 and 0.8 in Fig 3 | Fig 3, p.20 (1.12.396) | iSTART |
| alpha, phi, V21, gamma (threshold) | 0.5, 2, 1, 0.2 | p.23 and p.13 (1.12.354) | LAMINART |
| mu, nu, n (eq 16) | 2, 1.1, 6 | p.23 | LAMINART |
| eta+, eta- | 2.1, 1.5 | p.24 | LAMINART |
| a(excit), a(inhib), psi (eq 20) | 3, 0.5, 0.5 | p.25 | LAMINART; this psi is the layer 2/3 gain of eq 20, not ARTPHONE's psi |
| Attention SD, peak | SD 1.5; peak 0.05 (Fig 2), 0.02 (Figs 4, 5) | p.26; p.25 | LAMINART |

### 5.2 Unprinted quantities a build needs

These need calibration or a source that prints them. The list is the set the extracts record as unprinted.

- ARTMAP: zbar and wbar (eqs 1 and 28) have only the bounds 0 < zbar < 1 and 0 < wbar < 1; beta (eqs 19 to 22) is "so small"; gamma has no number; the map field vigilance rho has no number, and the examples use rho_b > 0 only.
- Fuzzy ARTMAP: the match-tracking increment epsilon, which the paper describes only as "slightly larger" (p.704).
- Fuzzy ART: beta for slow recode, and the bound on |w_j| for beta < 1 (1.12.275 §9).
- ARTPHONE: epsilon in the integration gate (eq 10); the time constants of the arousal a, which eq 13 leaves algebraic; the input amplitude; whether r carries across trials (1.12.311 §9 item 5).
- ART 1: the vigilance values of Figs 7 to 9 are not transcribed in the extract.
- ART 2: A and D (eqs 1, 3); N and M for Figs 1, 3, 4, 11.
- ART 3: epsilon, A, B, the reset magnitude, and the slope of f (1.89.22 §4).
- SMART: a vigilance value and a reset threshold. The paper prints neither; its only ACh equation is eq 28, which gates the AHP (1.12.348 §10).

## 6. Interfaces

Sign is the sign of the effect on the receiving node. Time scale is given where a paper prints it.

| Source | Target | Signal | Sign | Type | Time scale | Locator |
| --- | --- | --- | --- | --- | --- | --- |
| Item activity (S08, or S09 item layer) | S07 match | x_i | Excitatory | Driving | Per step | ART 1 eq 47 (p.82); KG14 eq 6 |
| Winner template (S06 weights) | S07 match | V_J, W_iJ read only | Excitatory, gating | Top-down, gated | Per step | ART 2 eq 4 (p.7); ART 1 eq 47 |
| Winner chunk activity c_J | S07 gain | H = h(c_J) | Modulatory | Gain | Per step | Engineered (MatchReset.java:264, 284) |
| Vigilance rho (external) | S07 orienting node | rho | Threshold | Modulatory | Per trial | ART 1 eq 3 (p.69); ARTPHONE eq 13 |
| ACh level (nucleus basalis) | Layer 5 AHP (eq 3) | ACh gate, eq 28 | Modulatory | Gain on the AHP, not a threshold | Within trial, slow | SMART eq 28, p.30; §2.8, pp.21-22 (1.12.348) |
| Orienting node a (S07) | Reset gates R_j | a charges R | Excitatory charge, then inhibitory | Reset | Within trial | ARTPHONE eq 13 (p.497); lamina MatchReset.java:265 |
| Reset gates R_j (S07) | Chunk activity c_j (S09 chunk layer) | Shunt (1 - dt iota R) | Inhibitory | Reset | Within trial | ARTPHONE eq 14 (p.497); KG14 eq 11 (p.12) |
| Match m (S07) | Learning (S06) | Learning gate | Gating | Learning signal | Per step | Fuzzy ART eq 23 (p.766) |
| Predictive error | Vigilance rho_a (match tracking) | Raise | Excitatory | Threshold change | Within trial, relaxes between trials | ARTMAP eqs 39, 40 (pp.584); Fuzzy ARTMAP eq 36 (p.704) |
| Map-field reset R | Vigilance rho_a | gamma R r^c | Excitatory | Reset-driven | Within trial | ARTMAP eq 40 (p.584) |
| Teacher identity mu | Identity match | mu_J | Excitatory | Teacher signal (engineered) | Per trial | KG14 eq 11 (p.12); lamina IdentityTags |
| Commitment k_J (S06) | Match | m_eff = (1 - k) + k m | Modulatory | Blend (engineered) | Per step | Lamina Commitment.java:121-124 |
| Nonspecific burst | Layer 5 apical tufts | Reset burst | Modulatory | Reset | Within trial | SMART Table 2 (p.8); §2.6, p.21 (1.12.348) |

## 7. Results the subsystem must reproduce

These are the figures and counts the papers print. The printed measure is given. Where a paper prints no fit statistic, the result is a qualitative trace or a count, and that is stated.

| Result | Paper and locator | Printed measure | Fit statistic |
| --- | --- | --- | --- |
| Without the 2/3 rule, pattern A recodes forever between two nodes; with it, stable codes by trial 9, searches on trials 4 and 9 | ART 1 Fig 6, pp.66-67 | Recoding trace | None; qualitative |
| Vigilance series for four nested patterns | ART 1 Fig 8, p.70 | Category per vigilance | None |
| Stable category learning; direct access after learning; search order | ART 1 Theorems 5, 6, 7 (pp.95, 98, 101) | Proof | Proof, not a measurement |
| ||r|| against ||c dz_J||; reset when ||r|| < rho | ART 2 Fig 7 caption | Reset boundary | None |
| 50 inputs to 34 categories; lower vigilance gives 20; rho = 0 gives 6 | ART 2 Figs 1, 3, 4 (pp.4919-4921) | Category count | None |
| rho = 0.95: four categories, search on trials 1 to 5, direct access on 6 to 10 | ART 2 Fig 8(a), text pp.4928-4929 | Search pattern | None |
| rho = .98: nine mismatch resets; node 5 chosen at t = .215; input reset at t = .8 chooses node 1 | ART 3 Fig 23, p.144 | Reset count and times | None |
| rho = .94: seven mismatch resets; node 5 at t = .19 | ART 3 Fig 24, p.145 | Reset count and times | None |
| Vigilance raised at t = .1: search interval .09 against .215 in Fig 23 | ART 3 Fig 25, p.146 | Interval | None |
| Two nodes active for 2.6 < t < 7 in the distributed code | ART 3 Fig 27, p.148 | Activity interval | None |
| Complement coding with alpha = 0, beta = 1, rho = .4: eight rectangles cover the square; a new node at t = 4 because 2(1 - rho) = 1.2 is exceeded | Fuzzy ART Fig 8, p.767 | Frames | None |
| Without complement coding, categories proliferate | Fuzzy ART Fig 10, p.769 | Frames 1 to 6, 50, 500, 5000 | None |
| Box size bound |R_j| <= M(1 - rho) | Fuzzy ART eq 36, p.767 | Proof | Proof |
| On-line, rho_bar_a = 0: 94.9% at trial 300, 98.7% at 1,100, 99.7% at 1,400 | ARTMAP Table 2, p.572 | Percent correct over the previous 100 trials | Table values |
| On-line, rho_bar_a = 0.7: 94.1% at 300, 99.0% at 800 | ARTMAP Table 2, p.572 | Same | Table values |
| 100% over the last 1,300 trials in all 40 runs | ARTMAP §3.2, p.572 | Accuracy | Table values |
| Off-line forced choice: 73.1% (5 samples), 95.6% (125), 98.4% (500), 99.8% (1,000) | ARTMAP Table 3, p.575 | Mean of 10 runs | Table values |
| Conservative, rho_bar_a = 0.7: 83.1% (125), 97.7% (500), 100.0% (2,000) | ARTMAP Table 4, p.575 | Same | Table values |
| Circle in the square: 98.0% after one epoch on 100,000 points, 121 ART_a categories | Fuzzy ARTMAP Fig 5, p.705 | Accuracy and categories | None stated beyond the value |
| Two spirals: five epochs, 25 categories, 125 weights, against 138 for Lang and Witbrock | Fuzzy ARTMAP Table I, p.707 | Counts | Counts |
| Letter task: 94.7% best single run; 96.0% with voting | Fuzzy ARTMAP Tables IV, V, pp.710-711 | Accuracy | Table values |
| Mean probability error 14% over six Repp curves; boundary gap about 150 ms | ARTPHONE pp.486, 495 | Mean absolute error | Mean error, no per-curve table |
| Mismatch reset of the chunk by orienting arousal | ARTPHONE Fig 18, p.498 | Qualitative | None |
| Supervised resets while learning 4-3-2-1: 7, 3, 1, 1, 1, 0 | KG14 Fig 13, p.17 | Reset count per presentation | None |
| Vigilance 0.5 gives 4 categories after 20 letters; 0.8 gives 9 | iSTART Fig 3, p.20 (1.12.396) | Category count | None; qualitative |
| Attention's effect on the behavioural threshold is largest at low contrast | LAMINART Fig 2, pp.4, 15 (1.12.354) | Qualitative match to De Weerd et al. 1999 | None |
| Gamma 20 to 70 Hz with match; slower beta with mismatch (beta printed four ways, section 9 item 1); model deflections near 50 ms and 150 ms against data at 30 to 80 ms and 135 to 170 ms | SMART p.2, p.15 (Fig 9c caption), pp.19-20 (§2.5), p.23 (1.12.348) | Band and latency | None; qualitative only (the paper prints no fit statistic) |

The Fuzzy ARTMAP results depend on match tracking, which lamina does not build (section 8). They are targets for a build that includes it.

## 8. lamina status

The `cortical/match` package holds the reset and match for the KG14 chunk field, and its search trial. Each row is one printed law and what the code does with it. Constants marked engineered are tagged `engineering` or `lamina-63u` in the source.

| Printed law | lamina code | Match | Departures and engineered parts |
| --- | --- | --- | --- |
| ART 1 eq 47: X = I ^ V(J) (2/3 rule) | `MatchReset.matchOf`, OVERLAP branch, MatchReset.java:300-310 | Fuzzy AND, with V normalised to sum 1 | H = h(c_J) is continuous and H = 1 is the printed case. The gain 1 - H in min(xh, H V + 1 - H) is engineered (class comment item 3, lines 29-33). xh = x / sum x is an L1 norm (line 23). |
| ART 1 eqs 2, 3, 4: P|I| > Q|X|, rho = P/Q, reset when rho > |X|/|I| | `MatchReset.step` line 258: drive = psi s max(0, rho - m) | Graded; printed event | psi = 1 and tauA = 1/32 are engineered (MatchParams.java:49). s = total/(total + inputHalf), inputHalf = 0.005, is engineered: it keeps the node off when no item is active (class comment, item 4). |
| ARTPHONE eq 13: a = psi max(0, rho - m) | MatchReset.java:258 | Same form | Adds the factor s and the time constant tauA; the print gives an algebraic drive. |
| ARTPHONE eq 14: u decays by delta + a | MatchReset.java:266: c decays by iota R c | Decay by the reset gate, not by a | The gate R_j is charged from a by kappa a h(c_j) (line 265). Engineered. |
| ARTPHONE eq 12: m as a Euclidean ratio of norms | Not built. SHAPE (line 302-303) takes a correlation of deviations | Not the same | SHAPE is engineered (RDR-100, lamina-63u). Its degenerate cases are described in one paragraph of the class comment, not as numbered items. |
| ART 2 eq 6, eq 9: L2 normalisation of u and of x | Not built. Only a comment (MatchReset.java:23, 33) | Not built | xh is L1 (line 23). The L2 forms of eqs 6 and 9 are absent. |
| ART 2 eqs 20, 21: r and ||r|| < rho | Not built | Not built | The ART 2 orienting pattern is replaced by the overlap or shape match. |
| Fuzzy ART eq 6: |I ^ w_J| / |I| >= rho | OVERLAP (MatchKind.java:9-14) | Same test with |I| = 1 by normalisation | The template is normalised to sum 1 (lines 289 to 298) |
| Fuzzy ART eq 7: reset sets T_J = -1 for the presentation | Gate R_j held at 1 by `lambda = 0` (MatchParams.java:49) | Choice suppression is replaced by a decaying gate that shuts c | Engineered; the gate shuts the chunk's activity (iota = 64) |
| ART 3 eqs 44, 45: reset node r^b, zeroing | Not built | Not built | No reset node, no transmitter pool |
| ART 1 eq 6 and the rho <= 1 constraint | `MatchParams` vigilance range check, MatchParams.java:32 | Matches | None |
| ART 1 eq 5 and ARTMAP eq 24: rho <= 0 gives no reset | `MatchParams.withVigilance` javadoc, MatchParams.java:52 | Matches (0 is no search) | None |
| ARTMAP eqs 36 to 41: match tracking | Not built (grep over cortical/ for match track, ARTMAP, map field finds none) | Not built | Vigilance is a fixed parameter. |
| Fuzzy ARTMAP eqs 34 to 38: map field | Not built | Not built | None |
| KG14 eq 11: R_j = 1 when c_j > 0.2 and c^M_j is empty or J; R_j = 0 when c^M_j is not J | IDENTITY kind, `MatchReset.step` lines 245-256; `IdentityTags.mismatch` | Continuous form: m = 1 - H mu, with the gate charged by its own mismatch | Engineered. The selection signal is c^8 / (c^8 + 0.2^8) (line 356), exponent 8 engineered. Readout threshold 0.1 (MatchParams.java:49) is half of 0.2, engineered. The gate is per chunk, which answers the round 1 question about nonspecific reset (section 9, item 14). |
| KG14 eq 9: f = c^2 / (c^2 + f0^2), f0 = 0.75 | `Commitment.signal`, Commitment.java:112-118; uses `Kg14Params.F0` | Matches | None |
| SearchLearner trial | `SearchLearner` (class comment lines 17 to 26; Trial record line 40; SHUT line 43) | Search over crossing chunks | SHUT = 0.05 is a counting threshold, engineered (line 43) |
| Uncommitted node: ART 1 and Fuzzy ART (weights 1, match 1) | `Commitment` class, k_J commitment blend, Commitment.java:121-124 | Blend m_eff = (1 - k) + k m | Engineered (RDR-100). Learning side is S06. |
| LAMINART eqs 14 to 18 (layers 6 and 4) | `LaminartCircuit` layer wiring; eq 15 as EquilibriumLayer with Shunt(1, 1, 0, 1); eqs 17 and 18 as Shunt(1, 1, 1, 1) with Linear drives and a Hill term (1.12.354 code read, lines 218 to 224) | Matches print at `Options.PRINT`, which the code's constructor uses without an Options argument | `LaminartCore5Cg4.OPTIONS` (wPlusScale 0.5254, cGain 4, lambda 0.9897, tPlusV1Scale 0.7801, gamma 0.2582) is engineered and departs from print. No reset path, as the paper has none. |
| iSTART (vigilance high; dipole rebound) | Not built | Not built | No iSTART circuit or autism parameter in code [1.12.396 extract, code read] |

Lamina constants. Every number in `MatchParams.kg14` is engineered: psi 1, tauA 1/32, kappa 100, lambda 0, iota 64, readout 0.1, inputHalf 0.005 (MatchParams.java:49). MatchParams.java:5 and 10 say that only vigilance has a printed role, which the print agrees with, and the printed psi of ARTPHONE is 20 for the Fig 18 variant (section 9, item 16).

Not built, by grep [grep]. Match tracking; the map field and inter-ART reset; the ACh path to vigilance; the ART 2 F1 levels and L2 normalisation; ART 3 transmitter search and reset node; a habituating transmitter on the 6I to 4 reset path (round 1 report §9). The orienting node has no time-scale parameter in the print, and lamina's tauA is engineered.

## 9. Corrections and inconsistencies

1. MatchReset.java:37 and 47, MatchParams.java:6 and 10. "Boardman, Grossberg, Myers and Cohen 1997 eq 13 and eq 14" is not a store document. The arousal and the u decay are ARTPHONE eqs 13 and 14, which are Grossberg, Boardman and Cohen 1997 (1.12.311, p.497). Boardman et al. 1999 (1.12.585, PHONET) has no arousal equation; its eqs 1 to 21 are the transient channel, the gain and the fit. Lamina-oso covers the fix.
2. MatchReset.java:23 and 33. "ART 2 eq 20 normalizes u by its L2 norm" is wrong. The L2 normalisation of u is ART 2 eq (6), p.7, and of x is eq (9), p.7. Eq (20) is the orienting pattern r (1.89.25 §3 table).
3. MatchReset.java:37. "the rule rho |I| > |X| of ART 1 eq 2" points at the wrong equation. Eq (2) is P|I| > Q|X|. The form rho > |X|/|I| is eq (4), p.69, with rho = P/Q at eq (3).
4. MatchReset.java:39. "ART 1 eq 6, 'activation of A is always forbidden'" is printed on pp.69 to 70, before eq (6), not at eq (6) (1.89.21 §3 row (6)).
5. MatchReset.java:42. The quotation from Grossberg and Myers 2000, "a nonspecific arousal burst ... quickly drives chunk activity in the masking field to zero", is not in the 1.12.389 extract, which records the arousal burst on pp.13 to 14 and says the simulations use only habituative collapse. Check the wording against the print, or remove the quotation marks.
6. MatchReset.java:27. The quotation "we will henceforth consider an ART 2 system in which F2 makes a choice" is not in the 1.89.25 extract, which reads the choice rule from eqs 12 and 13. Check the print before the quotation stays.
7. MatchKind.java:11. `3841212` is the commit that introduced the overlap match (lamina-63u). The Javadoc identifies it as a commit since `1912241`.
8. Commitment.java:20. The locator "eq 9 p. 011" is not in the page form the README requires. KG14 eq 9 is printed on p.11 (1.12.330 §3 row 9).
9. Round 1 report, part 3, P4 (1.12.315). The question asks for the ARTMAP match-tracking equation "with the epsilon". ARTMAP eq 40 (p.584) has gamma >> 1 and no epsilon. Fuzzy ARTMAP (1.89.35 p.704) prints no epsilon either. The question's premise is wrong.
10. Round 1 report, part 3, P2 and the Fuzzy ARTMAP extract. The report says eq 36 of Fuzzy ARTMAP is "[excerpt]". The extract prints it on p.704 with "slightly larger" and no increment.
11. Round 1 report, part 2, §7 C7 ("KG14 reset is nonspecific to items"). The print answers it. KG14 eq 11 gates each chunk by its own c_j (1.12.330 p.12), and lamina's overlap case charges each gate by its own signal h(c_j) (MatchReset comment item 5). The claim is resolved as a gate per chunk, with the orienting node nonspecific only as ARTPHONE and SMART describe it.
12. Round 1 report, part 2, §5 (ART 1, ARTMAP) and part 3, P4. The round 1 report says ARTMAP "introduces" match tracking. The ARTMAP extract (1.12.315 §1, p.568) says it claims match tracking; the claim of introduction is not checked.
13. Round 1 notes (r2-notes), the 1.12.585 entry. It names the paper as JASA. The extract (1.12.585 header) gives Perception and Psychophysics 61(8), 1477-1500, 1999.
14. Round 1 notes, the MatchReset/ARTPHONE comparison. The notes say the arousal uses Euclidean eq 12 and psi 20 against lamina's 1. The psi of 20 is printed for the Fig 18 variant only (p.498). Lamina's psi = 1 is engineered, so this is a paper-to-code difference, not a defect.
15. ART 3 (1.89.22). Table 2 gives z^bc = 0.0001 at uncommitted nodes, while the text gives 0.001 (p.150). One is wrong; the simulations used one of them. The reset is one node r^b (eqs 44 to 46) while the text and Fig 21 describe a reset at layers 1 and 3 of F_b and F_c (pp.142, 152), so there is no printed reset equation per level. The Fig 28 caption names node 5 twice (p.149).
16. Fuzzy ART eq (34) (1.12.275 §9). |R_j| = M - |w_j| gives -M for an uncommitted node, since eq (14) sets |w_j| = 2M. Commitment's uncommitted state (section 8) has no box size, and a build should not read eq 34 at k = 0.
17. ARTPHONE eq 14 and the S15 round 1 report. The S15 report cites "eq A5" for the habituative gate. ARTPHONE has no appendix or A5; the gate is eqs 4 to 6 (1.12.311 §10, S15 subsection). The correction belongs to the S15 report.
18. Catalog years. 1.89.21 reads 2003 and is the reprint date of the T3 copy; the article is 1987 (1.89.21 header). 1.89.25 reads 2003; the article is 1987 (1.89.25 header). 1.89.22 reads 2002; the article is 1990 (1.89.22 header).
19. SMART (1.12.348), round 1 report part 2 §7 C2. The report says the nonspecific burst cannot know which areas caused a failure and then that it can reset several areas selectively, with habituation as the answer. The extract gives the path only in words and simulation (§2.6, §2.7, pp.21-22; Fig 10e). It does not say how the burst selects areas, so the report's tension stands as an open question [report].
20. The round 1 report says SMART (p.21) cites Grossberg and Seidman 2006 for a proof that layer 4 reset favours weakly active cells [report]. The SMART extract has no Grossberg and Seidman citation, and it states the weak-cell preference without a proof (§2.7, pp.21-22). The 1.12.396 extract has no statement about weakly active cells or layer 4; its nearest result is a rebound threshold for a dipole burst (A29, A30, p.57). The cited proof is in neither held text.
21. Round 1 report, part 3, P15. The report asks whether LAMINART has a reset path, since SMART says it does not (p.7 to 8). The 1.12.354 extract prints no reset or vigilance term in eqs 1 to 23, so SMART's statement is consistent with the paper.

## 10. Open items

Extracts used: papers/1.89.21 (ART 1), 1.89.22 (ART 3), 1.89.25 (ART 2), 1.89.35 (Fuzzy ARTMAP), 1.12.275 (Fuzzy ART), 1.12.315 (ARTMAP), 1.12.311 (ARTPHONE), 1.12.585 (PHONET), 1.12.330 (KG14), 1.12.389 (ARTWORD), 1.12.396 (iSTART), 1.12.354 (LAMINART), 1.12.348 (SMART). That is thirteen extracts. Five are the S07 list; eight are read for the locators and findings this document cites. Two more were added on 2026-12-15 for section 10 items 1 and 2: 1.12.380 (Grossberg 1980) and 1.12.262 (Gorchetchnikov, Versace and Hasselmo 2005). SMART (1.12.348) is extracted and read whole; its content here rests on that extract.

Open:

1. Grossberg 1980 (Psych Review 87), which the SMART extract cites in its ART lineage (p.7). Held and extracted as 1.12.380; answered. What SMART cites it for is printed: learned top-down expectancies (§4, p.7), matching at F(1) (§5, p.10; Appendix C, p.48), mismatch-triggered nonspecific arousal (§6, p.12), reset by gated-dipole rebound (A36, A37, p.51) and learning only in resonance (§15, p.28). It prints no vigilance and no 2/3 Rule; those are in 1.89.21 (`papers/1.12.380.md §10`). Lamina has no gated dipole: `MatchReset`'s reset gate R_J is engineered and is not this print's reset (`papers/1.12.380.md §11`).
2. Gorchetchnikov, Versace and Hasselmo 2005a, which SMART cites for the STDP window of eq 6 (p.28). Held and extracted as 1.12.262 (Neural Networks 18:458-466); answered. SMART eq 6, as the SMART extract transcribes it, is this paper's eq 14 with A = -10 per ms and C = -D/25 per ms, and SMART's D = (w_low - w0)/(w_high - w_low) is this paper's D = B - 1 with B from eq 19 [computed in `papers/1.12.262.md §10`]. The derivation is eqs 4 to 9, 14, 17 to 20 and the gated law eq 22, dw/dt = lambda(X_pre X_post (w_high - w_low) + w0 - w) f_G. Open in its place: the SMART extract writes eq 5 with (w_low - w_high), the opposite sign, and labels the window f_G with f_N undefined, where this paper's window is X_post and f_G is the gate [inferred from the SMART extract; the SMART print was not checked against it]. A build takes eq 22's form and checks the SMART print before it does.
3. Grossberg and Stone 1986, Carpenter and Grossberg 1991 (match tracking), Carpenter et al. 1992 as cited by SMART, Carpenter and Grossberg 1993, Banquet and Grossberg 1987: not extracted. The round 1 report lists them as missing in its §11.
4. ART 1 vigilance values for Figs 7 to 9: transcribed only by reference in the extract. A render of pp.70 to 72 would give them.
5. ARTMAP zbar, wbar, beta, gamma and the map-field rho, and Fuzzy ARTMAP epsilon: no held paper prints numbers for these. A build sets them by calibration, and the record of that calibration belongs with the RDR for the build.
6. The two quotations in MatchReset (section 9, items 5 and 6) need the printed page. Until they are checked the code comment should carry no quotation marks.
7. Fuzzy ART slow recode: the paper gives no beta below 1 and no bound for it. Commitment's fast-commit gain is engineered and has no printed rate to check against.
8. Whether ARTPHONE's time constant for a exists anywhere in the printed model (eq 13 is algebraic). A build chooses tauA; the choice is engineered in lamina and needs a recorded reason.
9. Lamina's SHAPE match has no printed counterpart. The papers cannot check it, and it stays recorded as engineered until a chunk-field result in the lamina records tests it.
10. iSTART's vigilance is a parameter setting, and the paper prints no number for it beyond Fig 3. Whether lamina's engineered constants should change for a hypervigilant run is a build choice, not a printed fact.
