# S08 working memory

Level 2 document. Built from the nine S08 paper extracts (`../papers/1.12.303.md`, `1.12.330`, `1.12.373`, `1.12.271`, `1.12.379`, `1.12.455`, `1.12.394`, `1.12.398`, `1.12.404`), the round 1 S08 report (T3, collection art-architecture, parts 1/3, 2/4, 3/4 and 4/4), and lamina code under `src/main/java/com/hellblazer/lamina/cortical/`. Two extracts outside the S08 list were used for checks in sections 4 and 9: `../papers/1.12.322.md` (Cohen and Grossberg 1987) and `../papers/1.12.302.md` (cARTWORD). Locators give the extract, then the paper's equation or page.

## 1. Scope

S08 holds an ordered list in short-term memory. It stores the order as a graded activity pattern over item cells (STORE, and the layer 4 and layer 6 loop of LIST PARSE), keeps a repeated item apart by its rank (STORE 3, lisTELOS), and reads the stored order out one item at a time at a rate that a volitional gain sets (LIST PARSE motor side, with VITE). The behaviours the papers fit are immediate serial recall, immediate and delayed free recall, and the sequential copying of a monkey.

The boundaries follow the README. The list chunks that the store feeds are masking fields and belong to S09; this document gives a chunk equation only where the working-memory side reads or writes it. ART match, reset and the orienting system are S07. VITE and DIRECT reaching and the saccade loops of lisTELOS (SEF selection, FEF plan, superior colliculus) are S13; S08 covers the sequence-plan stage and the rank front end. Volition, reward and the Now Print dopamine signal are S10, START timing is S11, and the laminar layer design across areas is S14.

## 2. Model lineage

| Order | Model (tumbler) | Publication | What it adds | Later form |
| --- | --- | --- | --- | --- |
| 1 | Item-and-order principles (Grossberg 1978, "A theory of human memory", Progress in Theoretical Biology 5:233-374, and the other 1978 work cited with it; the letters 1978a and 1978b differ between citing papers) | not held | LTM Invariance Principle and Normalization Rule, stated in words (1.12.271 section 2.1; 1.12.398 section 2.4). The held 1.12.326 is the companion chapter, "Communication, memory, and development" (PTB 5:183-232), which prints the shunting STM laws (eqs 3, 5), the signal-function table (Table I, p. 193) and a gated instar (eq 19), and no item-and-order memory (`papers/1.12.326.md` header, §10) | absorbed into STORE |
| 2a | Bradski, Carpenter and Grossberg 1992, IJCNN paper and TR CAS/CNS-92-003 (1.12.256) | IJCNN 1992, DOI 10.1109/IJCNN.1992.226984 | STORE with the decay B (eq 1, the 1994 STORE 2 eq 7), closed-form totals and invariance (eqs 3 to 5), and a WTA repeat selector (eq 6, alpha .01, beta 2.0, gamma 10, theta 50); A = .01 and B = .7 printed together for the repeat runs (Fig 5 caption p. 5; sec 4 p. 6) (`papers/1.12.256.md` §3, §4) | extended by the 1994 paper (row 3), which replaces eq 6 by its eq 24 |
| 2 | Cohen and Grossberg 1986 (1.12.303) | Human Neurobiology 5:1-22 | Masking field A4: Poisson random growth (eq 1), self-similar growth, conservation of synaptic sites (eqs 12, 13) | replaced by 1987 and KG14 |
| 3 | Bradski, Carpenter and Grossberg 1994, STORE (1.12.271) | Biological Cybernetics 71:469-480 | STORE 0 and 1 (eqs 2, 4, 6), STORE 2 with decay B (eq 7), STORE 3 repeats by WTA (eqs 24-26) or by position gradient shift (eqs 27-32) | item store of LIST PARSE; KG14 eq 2 is STORE 2 (1.12.330 eq 2) |
| 4 | Cohen and Grossberg 1987 (1.12.322) | Applied Optics 26:1866-1891 | Same masking field with the adaptive filter; structurally stabilized design (Figs 14-16) | g0 = 16 branch (section 4.3, table F) |
| 5 | Grossberg and Pearson 2006, TR-06-002 (1.12.455) | technical report, submitted April 2006 | First full LIST PARSE report; prints f1 twice (eqs 4 and 6); no Table 3 | superseded by item 6 for numbering |
| 6 | Grossberg and Pearson 2008, TR-08-002 manuscript (1.12.398) | the article's manuscript; catalog venue Psychological Review 2008 | LIST PARSE with 21 equations and Table 3; motor side eqs 9-21 | reference for the cognitive side and for the code |
| 7 | Silver, Grossberg, Bullock, Histed and Miller 2011, lisTELOS (1.12.404) | Neural Networks (in press) | Rank-selective working memory with counting cells (Table 1), SEF selection, three basal ganglia loops | reference for rank and for the selection stage |
| 8 | Kazerounian and Grossberg 2014, KG14 (1.12.330) | Frontiers in Psychology 5:1053 | Real-time list chunk learning: chunk field (eq 6), habituative gate (eq 7), instar (eq 12), reset (eq 11) | reference for chunk learning |
| 9 | Grossberg 2013 review (1.12.373) | Neural Networks 37:1-47 | Survey of ART, LIST PARSE, lisTELOS; four printed equations (eqs 1-4), no parameters | not a parameter source |
| 10 | Grossberg 2018 (1.12.379) | Brain and Neuroscience Advances 2 | pART; no equations; reprints lisTELOS latencies (Fig 13) from Silver 2011 | not a parameter source |
| 11 | Grossberg 2021 chapter (1.12.394) | Conscious MIND Resonant BRAIN, Oxford University Press | VITE and LIST PARSE motor side in prose; no numbered equations | not a parameter source |
| 12 | Grossberg and Repin 2003, SpaN | not held | Onset and count map (eqs A1-A6) used by lisTELOS (section 4.5) and by lamina RankMap | no tumbler; needed (section 10) |
| 13 | Grossberg 2022 music (chunk dabc72b0) | not extracted | Sequence statements | no tumbler; needed (section 10) |

Which LIST PARSE version the code follows: TR-08-002 (1.12.398). The code's equation labels match that report, and TR-06-002 (1.12.455) differs from it by one from eq 6 on because TR-06 prints f1 twice. Section 4.1 gives the table.

## 3. Circuit

### 3.1 LIST PARSE, cognitive side

Source: 1.12.398 section 2 (table) and equations 2 to 8, read from rendered pages.

| Population | Area and layer, as the paper gives it | Driven by | Projects to | Equation |
| --- | --- | --- | --- | --- |
| Item input I_i | Below the figure; unitized item categories | Pulse of magnitude .1 and one unit (A.2, p. 95) | X_i and Y_i | input |
| X_i, item store | vlPFC, layer 4 | I_i and e[Y_i]+; off-surround from other channels | Y through [X]+; chunk through W | eq 2 |
| Y_i, item gradient | vlPFC, layer 6 (labelled 5/6 in Figs 2 and 11) | I_i, b[X_i]+, sum over chunks f1(C_j) M_ji | X through e[Y]+; motor plan through f5(Y) | eq 3 |
| C_j, list chunk | Layer 2/3 | [X]+ through W_ij; self-excitation; masking by other chunks | Y through M_ji | eq 5 |
| W_ij | Layer 4 to layer 2/3 | X_i, gated by f2(C_j) | C_j | eq 6 |
| M_ji | Layer 2/3 to layer 6 | Y_i, gated by f2(C_j) | Y through f1 | eq 8 |
| Layer 5 | Not modelled; relay in the text (A.5, p. 98) | none | none | none |

The motor side is in the same paper. The motor plan F_i (dorsolateral PFC, eq 9) takes Y through the gate 1 minus f4(G) and the attention boost E_i, and it inhibits itself after selection through the term 100[S_i - .5]+. Plan selection S_i (eq 14) is winner-take-all and drives the target T_i (eq 15), with the difference D_i (eq 16), present position P_i (eq 17), GO signal G (eq 18), rate estimators A and B (eqs 19 and 20) and rehearsal R (eq 21). The volitional gain F of eq 2 is proposed to come from the basal ganglia (1.12.398 section 2 and section 4.1.3). The paper's regions are given as proposals in its section 2 and are not modelled.

### 3.2 STORE, the item-and-order reference

Source: 1.12.271 sections 2 to 3, equations rendered and checked.

F1 holds the activities x_i and F2 holds the stored copies y_i (eqs 2 and 3). The input I_i is binary, from an F0 categorizer (eq 1). The gate I equals the sum of the inputs and switches F1 on during presentation, and the complement I^c switches F2 on between presentations. STORE 2 adds a decay term B x_i (eq 7), which gives the primacy, bowed and recency gradients of Figs 3 and 4. STORE 3 separates repeated items into channels, either by a winner-take-all preprocessor (eqs 24 to 26) or by a positional gradient shift with an integrator (eqs 27 to 32). The paper prints no dynamics for the item short-term memory on A3 and cites Grossberg 1978a, 1978b for them (1.12.303 section 4, unprinted list; 1.12.271 section 8).

### 3.3 lisTELOS working memory

Source: 1.12.404 section 2, equations 12 to 17 read from the rendered pages (pp. 39 to 41).

Parietal onset cells (area 7a, eqs 5 to 8) and LIP cells (eq 9) feed the prefrontal working memory M_ir (eq 12, with the rank term W^C and the rank count P^C). Counting cells are binary in Table 1, and section 4.5 says they are updated algorithmically with no equation. The working memory has an interneuron layer M^Q (eq 16). A selected item is deleted from M by the term 1000[S^Y - .5]+ of eq 12, where S^Y is the SEF selection cell. The SEF selection, the FEF plan and the superior colliculus are S13.

## 4. Equations of record

### 4.1 Which LIST PARSE numbering the code follows

The two reports print the same model. TR-06 prints the signal f1 of eq 4 a second time as eq 6 (1.12.455, eq 6, p. 80). Every equation from eq 6 on is therefore one higher in TR-06 than in TR-08. Equations 1 to 5 agree between the two reports.

| Equation | TR-06 print (1.12.455) | TR-08 print (1.12.398) | Lamina label (location) |
| --- | --- | --- | --- |
| 2, item store X | 2 | 2 | ListParseKitCircuit.java:120 (Layer4) |
| 3, item gradient Y | 3 | 3 | ListParseKitCircuit.java:127 (Layer6) |
| 4, f1 | 4 (repeated as 6) | 4 | ListParseKitCircuit.java:114 "eq 4" |
| 5, chunk C | 5 | 5 | ListParseKitCircuit.java:149 (Layer23) |
| 6, instar W | 7 | 6 | ListParseParams.java:52-54 "eq 6"; InstarLaw.java:14 |
| 7, f2 | 8 | 7 | ListParseKitCircuit.java:171 "eq 7" |
| 8, outstar M | 9 | 8 | OutstarLaw.java:13; ListParseParams.java:55 "eq 8" |
| 9, motor plan F | 10 | 9 | MotorPlanField.java:10 "eq 9" |
| 10, f3 | 11 | 10 | MotorPlanField.java:77 "Eq 10" |
| 11, f4 | 12 | 11 | MotorPlanField.java:19 "eq 11" |
| 12, f5 | 13 | 12 | MotorPlanField.java:19 "eq 12" |
| 13, inhibitory Q | 14 | 13 | ListParseMotorCircuit.java:89 "eq 13" |
| 14, plan selection S | 15 | 14 | ListParseMotorCircuit.java:34 "eq 14" |
| 15, target T | 16 | 15 | ListParseMotorCircuit.java:91 "eq 15" |
| 16, difference D | 17 | 16 | ListParseMotorCircuit.java:99 "eq 16" |
| 17, present position P | 18 | 17 | PresentPosition.java:10; ListParseMotorCircuit.java:36 |
| 18, GO G | 19 | 18 | ListParseMotorCircuit.java:102 "eq 18" |
| 19, fast estimator A | 20 | 19 | ListParseMotorCircuit.java:104 "eq 19" |
| 20, slow estimator B | 21 | 20 | ListParseMotorCircuit.java:105 "eq 20" |
| 21, rehearsal R | 22 | 21 | ListParseMotorCircuit.java:106 "eq 21" |

The code matches TR-08 on every label. The "one lower" reading in the round 1 extract of 1.12.455 is TR-06's duplicate f1 read against the code. The code's page locators (p. 096 to 098) are article pages in its own header. The TR-08 text puts eqs 6 and 7 on p. 97 and the code says p. 098 (1.12.398 table, section 3). The article's pagination was not held, so that difference stays open (section 10).

### 4.2 Printed equations of the recommended build

Transcribed from the extracts, which read each equation from the rendered page. TR-08 numbering throughout.

| Eq (page) | Printed form | Source |
| --- | --- | --- |
| LP 1 (95) | C_m dV/dt = -(V - E_leak) g_leak - (V - E_inhib) g_inhib - (V - E_excit) g_excit; E_excit = 1, E_inhib = -1, E_leak = 0 | 1.12.398 eq 1 (p. 95); reversals from 1.12.455 eq 1 (p. 78, TR-06); C_m not printed; not used in the simulations |
| LP 2 (96) | dX_i/dt = -.1 X_i + (1 - X_i)(I_i + e[Y_i]+) - F X_i sum over k != i of (I_k + e[Y_k]+) | 1.12.398 eq 2 |
| LP 3 (96) | dY_i/dt = -.1 Y_i + (1 - Y_i)(I_i + b[X_i]+ + sum over j of f1(C_j) M_ji) | 1.12.398 eq 3 |
| LP 4 (96) | f1(C) = C^3 / ((.000001)^3 + C^3) | 1.12.398 eq 4 |
| LP 5 (97) | dC_j/dt = -.1 C_j + (1 - C_j)[(20/(10 + J)) sum_i [X_i]+ W_ij + .001 J f1(C_j)] - 2 (1 + C_j) [sum_k f1(C_k) K(1 + K^J)] / [sum_k K(1 + K^J)] | 1.12.398 eq 5 |
| LP 6 (97) | dW_ij/dt = a1 f2(C_j) [(1 - W_ij) d1 X_i - h1 W_ij sum over k != i of X_k]; a1 = 1, d1 = 1, h1 = 2 | 1.12.398 eq 6 |
| LP 7 (97) | f2(Z) = Z^3 / ((.00001)^3 + Z^3) | 1.12.398 eq 7 |
| LP 8 (98) | dM_ji/dt = a2 f2(C_j) [Y_i - M_ji]; a2 = 1, M(0) = .001 | 1.12.398 eq 8 |
| LP 9 (98) | 2 dF_i/dt = -.1 F_i + (1 - F_i)[(1 + G) f3(F_i) + E_i + (1 - f4(G)) f5(Y_i)] - F_i [100[S_i - .5]+ + (1 + G) sum_{k != i} f3(Q_k) + sum_{k != i} E_k + (1 - f4(G)) sum_{k != i} f5(Y_k)] | 1.12.398 eq 9 |
| LP 10 (98) | f3(Z) = Z^1.2 / (.8^1.2 + Z^1.2) | 1.12.398 eq 10 |
| LP 11 (98) | f4(Z) = Z^2 / (.02^2 + Z^2) | 1.12.398 eq 11 |
| LP 12 (98) | f5(Z) = [Z - .165]+ | 1.12.398 eq 12 |
| LP 13 (99) | dQ_i/dt = F_i - Q_i | 1.12.398 eq 13 |
| LP 14 (99) | dS_i/dt = -.1 S_i + (1 - S_i)([R]+ F_i + [S_i - .5]+) - 20 S_i sum_{k != i} [S_k - .5]+ | 1.12.398 eq 14 |
| LP 15 (100) | dT_i/dt = -.5 T_i + (1 - T_i) 100 [S_i - .5]+ | 1.12.398 eq 15 |
| LP 16 (100) | dD_i/dt = -D_i + [T_i]+ - P_i | 1.12.398 eq 16 |
| LP 17 (100) | dP_i/dt = [D_i]+ G | 1.12.398 eq 17 |
| LP 18 (100) | dG/dt = -G + V_m | 1.12.398 eq 18 |
| LP 19 (101) | dA/dt = phi [-.1 A + G sum_i [D_i]+], phi = 3 | 1.12.398 eq 19 |
| LP 20 (101) | dB/dt = theta [-.1 B + G sum_i [D_i]+], theta = 1 | 1.12.398 eq 20 |
| LP 21 (101) | dR/dt = -R + V_m + 10 (B - A) | 1.12.398 eq 21 |
| KG14 2 (9) | dx_i/dt = (.01 I_i + y_i - x_i X - .7 x_i) I, with X and I the totals of x and I | 1.12.330 eq 2 (rendered) |
| KG14 3 (10) | dy_i/dt = 5 (x_i - y_i) I^C, I^C = 1 - I | 1.12.330 eq 3 |
| KG14 6 (10) | 4 dc_j/dt = -A c_j + (1 - c_j)[R_j (B sum_{i in J} x_i Z_i W_ij + D abs(J) f(c_j))] - E (c_j + F)[L sum_{k != i} x_k Z_k W_kj + H (sum_K g(c_k) abs(K)(1 + abs(K intersect J))) / (sum_K abs(K)(1 + abs(K intersect J)))] | 1.12.330 eq 6 (rendered) |
| KG14 7 (10) | dZ_i/dt = eps (1 - Z_i) - Z_i (lambda x_i + mu x_i^2) | 1.12.330 eq 7 (rendered) |
| KG14 8 (10-11) | W_ij(0) = (1/abs(J))(1 - p_abs(J)) + r_ij p_abs(J), with p_abs(J) = p sqrt((abs(J)+1)/(abs(J)-1)) and p = 3/(10 sqrt 3) | 1.12.330 eq 8 (rendered); undefined at abs(J) = 1 |
| KG14 9 (11) | f(w) = w^2 / (w^2 + f0^2), f0 = .75 | 1.12.330 eq 9 |
| KG14 10 (11) | g(w) = w^2 / (w^2 + g0^2), g0 = 1 | 1.12.330 eq 10 |
| KG14 11 (12) | R_j = 1 if c_j > .2 and c^M_j is empty or J; 0 if c_j >= 0 and c^M_j != J | 1.12.330 eq 11 (rendered); branch gap in section 9 |
| KG14 12 (12) | dW_ij/dt = alpha f(c_j) [(1 - W_ij) x_i - W_ij sum_{k != i} x_k], alpha = .001 (printed in sec 7.2, p. 15) | 1.12.330 eq 12 |
| KG14 13 (12) | dW_ij/dt = alpha f(c_j) [x_i - W_ij sum_k x_k] | 1.12.330 eq 13, exact rewrite of eq 12 |
| WM 12 (39) | dM_ir/dt = -.1 M_ir + (1 - M_ir)[2 mu W^P_i P^C_r sum_j W^C_ije f5(P^Y_i) + .7 f4(M_ir) upsilon_ir] - M_ir [.4 sum_{kq != ir} M^Q_kq + 1000 [S^Y_ir - .5]+]; upsilon mean 1, SD 1 | 1.12.404 eq 12 (rendered) |
| WM 13 (40) | mu = 1 if the task uses working memory, 0 otherwise | 1.12.404 eq 13 |
| WM 14 (40) | W^P_i = 1 for i != 41, 0 for i = 41 | 1.12.404 eq 14 |
| WM 15 (40) | f5(x) = x for x >= .4, 0 otherwise | 1.12.404 eq 15 |
| WM 16 (41) | dM^Q_ir/dt = -.1 M^Q_ir + (1 - M^Q_ir) .2 M_ir | 1.12.404 eq 16 |
| WM 17 (41) | f4(x) = x for x >= .05, 0 otherwise | 1.12.404 eq 17 |
| 1986 eq 3 (13) | dx_i/dt = -A x_i + (B - x_i) P_i - (x_i + C) Q_i | 1.12.303 eq 3 (rendered) |
| 1986 eq 4 (14) | P_i = sum over j in J of I_j p_ji z_ji + D f(x_i); Q_i = sum over m of g(x_m) E_mi (eq 5) | 1.12.303 eqs 4, 5 |
| 1986 eqs 9-10 (15) | E_KJ = F_|J| G_|K| H_|K cap J|; dx_i/dt = -A x + (B - x)[sum I_j p_ji + D_|J| f(x)] - (x + C) sum g(x_m) E_KJ | 1.12.303 eqs 9, 10 |
| 1986 eqs 17-19 (18-19) | G_|K| = |K|; H_|K cap J| = 1 + |K cap J|; F_|J| = F / sum_{m,K} |K|(1 + |K cap J|) | 1.12.303 eqs 17-19 |
| 1986 eqs 20-21 (20) | f(w) = [w]+^2 / (f0 + [w]+^2), f0 = 1; g(w) = [w]+^2 / (g0 + [w]+^2), g0 = .16 | 1.12.303 eqs 20, 21 |
| STORE 2 eq 7 (473) | dx_i/dt = (A I_i + y_i - x_i x - B x_i) I; invariance x_k -> x_k(t_{i-1}) / (x + B) (eq 11) | 1.12.271 eqs 7, 11 |
| STORE 1 eq 2 (472) | dx_i/dt = (A I_i + y_i - x_i x) I; dy_i/dt = (x_i - y_i) I^c | 1.12.271 eqs 2, 3 |
| STORE 3 eq 24 (476) | dw_j/dt = C(-D w_j + (1 - w_j)[f(w_j) + r_j I_sigma] - w_j[sum_{k != j} f(w_k) + E y_j]), f(w) = F w^2 | 1.12.271 eq 24 |
| Silver 1 (35) | dx_i/dt = -A x_i + (B - x_i) I^E_i - x_i I^I_i | 1.12.404 eq 1 |

Two printed forms in this table need a note. KG14 eq 6 carries the leading factor 4 on dc/dt (time scale TIME_SCALE); 1.12.330 section 9 item 4 records that the text does not explain it. The KG14 reset (eq 11) gives no branch for c_j <= .2 with c^M_j = J, so the reset there is undefined (1.12.330 section 9 item 6). The commitment c^M_j has no update equation (1.12.330 section 3).

### 4.3 Lineage tables for laws printed in more than one form

Each table gives the form per paper. The recommendation follows in 4.4.

Table A, the item store (layer 4 and layer 6, or F1 and F2):

| Paper | Form | Constants printed |
| --- | --- | --- |
| STORE 1 (1.12.271 eq 2, 3) | dx = (A I + y - x x) I; dy = (x - y) I^c | A (figure-specific) |
| STORE 2 (1.12.271 eq 7; 1.12.256 eq 1) | dx = (A I + y - x x - B x) I | A, B (figure-specific); A = .01 with B = .7 printed together in 1.12.256 (Fig 5 caption p. 5; sec 4 p. 6) |
| LIST PARSE (1.12.398 eqs 2, 3) | layer 4: dX = -.1 X + (1 - X)(I + e[Y]+) - F X sum_{k != i}(I_k + e[Y_k]+); layer 6: dY = -.1 Y + (1 - Y)(I + b[X]+ + top-down) | e, F, b printed by species |
| KG14 (1.12.330 eqs 2, 3) | dx = (.01 I + y - x X - .7 x) I; dy = 5 (x - y) I^C | .01, .7, 5 printed |
| lisTELOS (1.12.404 eq 12) | dM = -.1 M + (1 - M)[bottom-up 2 mu W^P W^C f5 + .7 f4(M) upsilon] - M[.4 sum M^Q + 1000[S^Y - .5]+] | printed; with noise |

The three item-store forms differ in what the shunt divides by and in whether a layer 6 copy exists. STORE 1 and KG14 tie the off-surround to the total x including the cell itself. LIST PARSE sums the off-surround over the other channels only, and its layer 6 is a shunting integrator with no lateral competition (1.12.398 eq 3). STORE's y tracks x with a gate, which the LIST PARSE layer 6 does not do.

Table B, the masking field of list chunks:

| Paper | Form | Constants |
| --- | --- | --- |
| Cohen and Grossberg 1986 (1.12.303 eqs 9, 10, 15-19) | dx = -A x + (B - x)[sum I p z + D_|J| f(x)] - (x + C) sum g(x_m) F_|J| G_|K| H_|K cap J|, with G = abs(K), H = 1 + abs(K cap J) | A = 1, B = 1, D = 4, C = 1 or .125, F = 1088 or 8704 (p. 21) |
| Cohen and Grossberg 1987 (1.12.322, Applied Optics) | same network; g(w) = [w]+^2/(g0 + [w]+^2) | g0 = 16 (p. 1889, the table row "g0 | 16") |
| LIST PARSE eq 5 (1.12.398) | dC = -.1 C + (1 - C)[20/(10 + J) sum_i [X_i]+ W_ij + .001 J f1(C)] - 2 (1 + C) [sum_k f1(C_k) K(1 + K^J)] / [sum_k K(1 + K^J)] | every constant printed |
| KG14 eq 6 (1.12.330) | 4 dc = -A c + (1 - c)[R (B sum x Z W + D abs(J) f(c))] - E (c + F)[L sum x Z W + H (sum g(c_K) abs(K)(1 + abs(K cap J))) / (sum abs(K)(1 + abs(K cap J)))] | A, B, D, R, TIME_SCALE printed; E, F, L, H not printed |
| cARTWORD eq 17 (1.12.302, p. 454-455) | 0.5 dC = -.1 C + (1 - C){(70/abs(J)) sum X_i W_ij Z_i + abs(J) f2(C Z)} - (C + 1){sum_K g(C_K) abs(K)(1 + abs(K cap J)) / sum_K abs(K)(1 + abs(K cap J))} | 70, .1, .5 printed |

The three chunk forms share the same masking sum (the normalized sum over K of abs(K)(1 + abs(K cap J))). They differ in the bottom-up normalization (LIST PARSE 20/(10 + J), cARTWORD 70/abs(J), KG14 with B = 3 and no normalization of the input, the normalization sitting in the initial weights of eq 8) and in the self-excitation (LIST PARSE .001 J; the 1986 form D abs(J); KG14 D abs(J) with D = 30; cARTWORD abs(J) f2 with the gate inside). The cARTWORD form is the one the lamina masking pathway computes (section 8).

Table C, the instar (bottom-up learning):

| Paper | Form | Constants |
| --- | --- | --- |
| Grossberg 1976 eq 6 (1.12.278, per the round 2 note; not read here) | dz/dt = (-z + theta_i) x_2j | recorded in the S15 instar table |
| Grossberg 2013 eq 4 (1.12.373, p. 3) | dz_ij/dt = M f_j(x_j) [h_i(x_i) - z_ij] | no competition term; no constants printed |
| LIST PARSE eq 6 (1.12.398) | dW = a1 f2(C) [(1 - W) d1 X_i - h1 W sum_{k != i} X_k] | a1 = 1, d1 = 1, h1 = 2 (A.5, p. 97-98) |
| KG14 eq 12 (1.12.330) | dW = alpha f(c) [(1 - W) x_i - W sum_{k != i} x_k] | alpha = .001 (p. 15); h = 1 implicit |
| lamina InstarLaw.java:14 | dW = a g(C) [(1 - W) d x_i - h W sum_{k != i} x_k] | a, d, h as the caller sets them |

The LIST PARSE and KG14 forms are one family, with the competition coefficient h1 = 2 printed in LIST PARSE and h = 1 implicit in KG14 (both 1.12.330 section 3 and 1.12.398 eq 6). The 1973 to 1976 instar differs in form, which the S15 table records.

Table D, the outstar:

| Paper | Form | Constants |
| --- | --- | --- |
| Grossberg 2013 eq 3 (1.12.373, p. 3) | dz_ij/dt = M f_i(x_i) [h_j(x_j) - z_ij] | M not printed |
| LIST PARSE eq 8 (1.12.398) | dM_ji/dt = a2 f2(C_j) [Y_i - M_ji] | a2 = 1 (A.5, p. 98) |
| lamina OutstarLaw.java:13 | dM_ji/dt = a2 g(C_j) [Y_i - M_ji] | a2 = 1 (OR-5) |

The forms agree in shape. The lamina outstar gates with g of the rectified chunk (section 8).

Table E, the habituative transmitter gate:

| Paper | Form | Constants |
| --- | --- | --- |
| Grossberg 2013 eq 2 (1.12.373, p. 3) | dy/dt = H (K - y) - L f(x) y (mass-action depletion) | H, K, L not printed; no lambda or mu term |
| KG14 eq 7 (1.12.330) | dZ/dt = eps (1 - Z) - Z (lambda x + mu x^2) | eps = .01, lambda = .1, mu = 3 (p. 10) |
| lisTELOS eq 19 (1.12.404, S^Y gate) | dZ/dt = .01 (1 - Z) - Z [(S^Y)^2 + 25 (S^Y)^4] | printed |
| lisTELOS eq 23 (1.12.404, S^X gate) | dZ/dt = .1 (1 - Z) - Z [(S^X)^2 + 20 (S^X)^4] | printed |
| lamina Kernels.java:46-47 | eps (1 - z) - z (lambda s + mu s^2) | caller sets |

The lamina kernel has the KG14 form. The lisTELOS gates use squared and fourth-power signals and their own constants. Grossberg 2013 has no lambda and mu terms (1.12.373 eq 2).

Table F, the signal functions:

| Paper | Form | Half-point |
| --- | --- | --- |
| LIST PARSE f1 (eq 4) | C^3 / (1e-6^3 + C^3) | half point 1e-6 |
| LIST PARSE f2 (eq 7) | Z^3 / (1e-5^3 + Z^3) | half point 1e-5 |
| LIST PARSE f3 (eq 10) | Z^1.2 / (.8^1.2 + Z^1.2) | half point .8 |
| LIST PARSE f4 (eq 11) | Z^2 / (.02^2 + Z^2) | half point .02 |
| KG14 f, g (eqs 9, 10) | w^2 / (w^2 + f0^2), f0 = .75; w^2 / (w^2 + g0^2), g0 = 1 | half points .75 and 1 |
| Cohen and Grossberg 1986 f, g (eqs 20, 21) | [w]+^2 / (f0 + [w]+^2), f0 = 1; [w]+^2 / (g0 + [w]+^2), g0 = .16 | the constant is squared, so the half points are 1 and .4 (1.12.303 section 9 item 6) |
| Cohen and Grossberg 1987 g (1.12.322 table) | [w]+^2 / (g0 + [w]+^2), g0 = 16 | half point 4 |
| lisTELOS f2, f3, f7, f10 (eqs 10, 11, 21, 45) | x^2/(.2^2+x^2); x^3/(.4^3+x^3); x^4/(.5^4+x^4); x^10/(.4^10+x^10) | thresholds printed |

Table G, the shunting membrane:

| Paper | Form | Note |
| --- | --- | --- |
| LIST PARSE eq 1 (1.12.398, p. 95) | C_m dV/dt = conductance form with E_excit = 1, E_inhib = -1, E_leak = 0 | Runge-Kutta named, step not printed |
| lisTELOS eq 1 (1.12.404, p. 35) | dx = -A x + (B - x) I^E - x I^I | general form |
| Grossberg 2013 eq 1 (1.12.373, p. 3) | dx = -A x + (B - C x)[I + sum f y D z] - (E + F x)[J + sum g Y G Z] | C = F = 0 additive; E = 0 silent inhibition |
| lamina Kernels.java:29-31 | shuntRate = -decay x + (ceiling - e x) P - (x + floor) Q | inhibitory coefficient fixed at 1 (1.12.373 eq 1's inhibitory bracket is (E + F x_i): E is the floor, and the x coefficient F has no slot; an F above 0 folds by Rule F3, S15 §4.1) |

Table H, selection and reset thresholds:

| Paper | Threshold | Role |
| --- | --- | --- |
| LIST PARSE eq 14 (1.12.398) | .5, off-surround 20 | winner-take-all selection of a plan |
| lisTELOS eq 12 (1.12.404) | deletion 1000 [S^Y - .5]+ | removes the selected item from working memory |
| lisTELOS eqs 15, 38, 43 (1.12.404) | .4 (eq 15); .3 (eq 38 gate on R by M^N, p.49; eq 43 gate on T by B^N, p.50) | rectification of the working memory input; gate threshold |
| KG14 eq 11 (1.12.330) | .2 | chunk selection and reset |
| 1973 vigilance (1.12.373 section 14.2, p. 10) | rho abs(I) - abs(X*) > 0 | match test (S07) |

### 4.4 Recommendation [inferred]

The item store and the motor side should be built from LIST PARSE, TR-08 numbering, eqs 2 to 21. Its constants are printed, and the code already implements it, so no value is chosen by the build. STORE eqs 2, 3 and 7 are the analytic reference for the bowed gradient and the invariance (1.12.271 eqs 11, 12), and the build should check its output against those statements. The chunk field should use LIST PARSE eq 5, whose constants are all printed (KG14 eq 6 is not; cARTWORD eq 17, an S09 form, prints its own). KG14 eq 6 needs four gains that the paper does not print (E, F, L, H), and the lamina values are a calibration (RDR-094, section 8). The chunk learning law should be LIST PARSE eq 6 with h1 = 2, because h1 is printed; KG14 eq 12 is the same law with h = 1, and the paper gives no reason for the difference. The reset should be KG14 eq 11 with its threshold .2, since it is the only printed reset of a chunk, and the branch gap must be closed first. The habituative gate is KG14 eq 7 if one is wanted: LIST PARSE has no gate in its printed model. The rank front end is lisTELOS eq 12, whose bottom-up term carries the printed coefficient 2 and threshold .4 (eq 15); the onset and count cells need SpaN, which is not held.

## 5. Parameters

Printed constants of the recommended models, with the locator for each.

| Symbol | Value | Where printed | Notes |
| --- | --- | --- | --- |
| time unit | 100 ms | 1.12.398 A.2, p. 95 | |
| pulse magnitude, duration | .1; one unit | A.2, p. 95 | |
| inter-onset interval, serial recall | 5 units (500 ms) | A.2, p. 95 | |
| inter-onset interval, free recall | 12.5 units (1.25 s) | A.2, p. 95 | |
| decay of X, Y, C, S, F | .1 | eqs 2, 3, 5, 9, 14 | |
| e, human; e, monkey | .05; .2 | eq 2; A.3 p. 96; Table 3 p. 56 | fitted (human); hand-chosen (monkey) |
| F, human; F, monkey | 1.25; 15 | eq 2; A.3 p. 96; Table 3 | fitted; monkey hand-chosen to the triangle |
| b, human | .7 (A.3); .2 (Table 3) | A.3 p. 96; Table 3 p. 56 | the two printed values disagree (section 9) |
| b, monkey | 2.3 (A.3); 2 (sec 5.11, p. 60) | A.3 p. 96; sec 5.11 | disagree |
| chunk gain, normalizer, self-excitation, masking | 20; 10; .001; 2 | eq 5, p. 97 | prose gives 1/(10 + J) (p. 97) |
| f1 half point; f2 half point | 1e-6; 1e-5 | eqs 4, 7 | |
| a1, d1, h1 | 1, 1, 2 | A.5, p. 97-98 | |
| a2 | 1 | eq 8; A.5 p. 98 | |
| W(0), M(0) | .001 | A.4, A.5 | |
| f3 exponent; half point | 1.2; .8 | eq 10, p. 98 | |
| f4 exponent; half point | 2; .02 | eq 11, p. 98 | |
| f5 threshold | .165 | eq 12, p. 98 | fitted to Tan and Ward 2000 (sec 5.1) |
| motor decay; time scale | .1; 2 | eq 9, p. 98 | |
| inhibition of return gain | 100 | eq 9 | |
| selection threshold; competition | .5; 20 | eq 14, p. 99 | |
| target drive; decay | 100; .5 | eq 15, p. 100 | |
| rehearsal gain | 10 | eq 21, p. 101 | |
| phi; theta | 3; 1 | A.9, p. 101 | |
| noise on Y | SD .015 (A.2); variance .015 (sec 5.1, p. 51); variance .23 (Table 3, p. 56) | A.2 p. 95; sec 5.1; Table 3 | three readings; section 9 |
| attention boost E | pulse .4, one unit, two steps before selection | A.6, pp. 98-99 | |
| free-recall selection noise; threshold | uniform [0, .2]; .5 | A.2 pp. 95-96; Table 3 | |
| free-recall rehearsal | uniform [0, 1] tested against the rehearsal count of Fig 9b | Table 3 | |
| KG14 pulse duration; interval | .75; .75 | sec 6.1.1, p. 9 | |
| KG14 eq 2 input; decay | .01; .7 | eq 2, p. 9 | prose on p. 10 gives .1 (a misprint, 1.12.330 section 9 item 1) |
| KG14 eq 3 rate | 5 | eq 3, p. 10 | |
| KG14 A; B; time scale; D; R | .5; 3; 4; 30; 1 | text after eq 6, p. 10; eq 6; sec 6.2.4, p. 11 | |
| KG14 eps, lambda, mu | .01; .1; 3 | eq 7, p. 10 | |
| KG14 p | 3/(10 sqrt 3) | eq 8, p. 11 | |
| KG14 f0; g0 | .75; 1 | eqs 9, 10, p. 11 | |
| KG14 reset threshold | .2 | eq 11, p. 12 | |
| KG14 alpha (instar rate) | .001 | sec 7.2, p. 15 | not on the eq 12 page |
| KG14 list length and chunk count | chunks of 1 to 4 items (MAX_LIST 4); chunk counts for 4 to 9 input items are 64, 205, 516, 1099, 2080, 3609 | sec 7.1, p. 12 | |
| lisTELOS WM: decay; bottom-up gain; self-excitation; off-surround; deletion | .1; 2; .7; .4; 1000 | eq 12, p. 39 | |
| lisTELOS WM: f5, f4 thresholds | .4; .05 | eqs 15, 17 | |
| lisTELOS M^Q gain; decay | .2; .1 | eq 16, p. 41 | |
| lisTELOS upsilon | mean 1, SD 1 | eq 12 text, p. 41 | no clipping printed |
| 1986 A; B; D; f0; g0 | 1; 1; 4; 1; .16 | Interaction constants, 1.12.303 p. 21 | g0 is .16 in 1986 and 16 in 1987 |
| 1986 C; F | 1 (Figs 6-13) or .125 (Figs 14-16); 1088 or 8704 | p. 21 | |
| 1986 p | 1/(10 sqrt 3) | eq A3, p. 21 | |
| 1986 lambda (Poisson mean) | about 4 | text after eq 1, p. 8 | |
| STORE 2 PGS (Table 2) | A .02; B .7; C 10; D .01; E 8; F 40; T .5; dt .1; eta+ .05; eta- .1; n 7 | 1.12.271 Table 2 | |
| STORE item inputs | per figure (for example A = 1.3, .3, .04 in Fig 3a) | 1.12.271 Fig 3, Sec 4 | |

Unprinted, and needing calibration if a build uses the model:

LIST PARSE: the membrane capacitance C_m (eq 1); the integration step and the state initial values (A.1 names only fourth-order Runge-Kutta); the random seeds; the number of chunks and motor plans beyond one chunk per possible sequence (A.4); the learning rate of W and M beyond a1 and a2 in the simulations; the top-down term's inclusion in the simulations (section 10). KG14: E, F, L and H of eq 6, which the code calibrates; the commitment update c^M_j (1.12.330 section 9 item 6); the initial values of c, Z and x; the integration method and time step. lisTELOS: the counting-cell update rule (sec 4.5, algorithmic, no equation); the time unit of the rates; the noise clipping; the trial count and seed behind Figs 12 and 14; the grid boundary handling in the Gaussian kernel (eq 26). STORE: the WTA constants C, D, E, F, T, A, n and the values r_j (Table 1 has none printed); the asymptote S; the A3 item dynamics (cited to Grossberg 1978a, 1978b). Cohen and Grossberg 1986: the integration method, the stop rule for "equilibrates" (p. 13), and the threshold that makes a node active.

## 6. Interfaces

| Signal | From | To | Sign and type | Time scale | Locator | Other subsystem |
| --- | --- | --- | --- | --- | --- | --- |
| Item pulse I_i | Item categories (lower stages) | X_i and Y_i | excitatory, driving | 1 unit (100 ms), pulse | LP eqs 2, 3; A.2 | S01 front end or S09 categories |
| Item STM pattern I_j (1986, STORE) | F1 item field or A2 to A3 | A4 or F1 | excitatory, driving | item duration | 1986 eq 4; STORE eq 1 | S09 (1986 A4), S06 or S07 (STORE F0) |
| Top-down chunk expectation sum_j f1(C_j) M_ji | Chunks C_j | Layer 6 Y | excitatory, additive in the print; the paper gives no label | per item | LP eq 3 | S09 |
| Instar W_ij, gated by f2(C_j) | Layer 4 X | Chunk C_j | excitatory, learned | learning rate a1 = 1 | LP eq 6 | S09 |
| Outstar M_ji, gated by f2(C_j) | Chunk C_j | Layer 6 Y | learned, read-out | learning rate a2 = 1 | LP eq 8 | S09 |
| Chunk off-surround 2 (1 + C) sum f1 K(1 + K^J) | Other chunks | Chunk C_j | inhibitory, masking | per item | LP eq 5 | S09 |
| Volitional gain F | Basal ganglia (proposed) | Layer 4 competition | inhibitory, gating | sustained over the list | LP eq 2; sec 4.1.3 | S10 |
| Volition V_m | Volition (basal ganglia, proposed) | G (eq 18) and R (eq 21) | excitatory, gating | recall phase; rate 1 | LP eqs 18, 21; A.8 | S10 |
| GO G | G | Read-out gate 1 minus f4(G) on Y through motor plan | inhibitory, gating | movement | LP eq 9 | S13 |
| Attention boost E_i | FEF or SEF (not modelled) | Motor plan F_i | excitatory, modulatory | pulse of one unit, two steps before selection | LP eq 9; A.6 | S13 |
| Motor plan S_i | Plan selection | Target T_i (VITE) | excitatory, driving | movement; gain 100 | LP eq 15 | S13 |
| Self-inhibition 100 [S_i - .5]+ | Selected plan | F_i | inhibitory (inhibition of return) | per selection | LP eq 9 | within S08 |
| Rehearsal R | R | Gate on the plan selection input | excitatory, gating | rate 1 per unit | LP eqs 14, 21 | S13 |
| Velocity estimators A, B | G sum [D]+ | R: B excites, A inhibits | +, -, gating | phi = 3, theta = 1 | LP eqs 19-21 | S13 |
| Item onset P^Y (parietal) | Area 7a | Working memory M | excitatory, gated by mu, threshold f5 | per item | lisTELOS eq 12 | S13 |
| Rank count P^C | Parietal counting cells (SPL) | Working memory M_ir | excitatory, rank conjunction | per cue | lisTELOS eq 12; sec 2.1 | S08 rank front end; S07 or S13 not decided |
| SEF selection S^Y | SEF | Working memory M_ir | inhibitory, deletion of the selected item | per selection | lisTELOS eq 12 | S13 |
| Working memory through R (SNr gate) | Substantia nigra pars reticulata | R | gating; release when M^N below .3 | 1/20 rate | lisTELOS eq 38 | S13 (basal ganglia) |
| Chunk reset R_j | Commitment and chunk activity | Chunk C_j input | reset, multiplicative | event | KG14 eq 11 | S07 |
| Dopamine Now Print | SNc and VTA | Learning sites of the list chunks | modulatory, learning signal | per trial, phasic | 1.12.379 Fig 4a, sec 2.9 (no equation in the paper) | S10 |
| STM activity x_k | F1 (STORE) | Competitive chunk layer through an adaptive filter | excitatory, driving | STM | 1.12.271 sec 2.1 | S09 or S06 |
| Rehearsal wave | Basal ganglia (1.12.379) or nonspecific | F1 read-out gate | excitatory, gating | per item | 1.12.271 sec 2 p. 470; 1.12.379 sec 3.7 | S10, S13 |

Time scales are printed as stated. LIST PARSE rates are per unit of 100 ms, and the velocity estimators run at phi = 3 and theta = 1 (A.9).

## 7. Results the subsystem must reproduce

The papers fit or describe the following. Acceptance is the printed measure: a count, a quoted value, a fit (where the paper states one), or a qualitative shape. Most results carry no fit statistic (1.12.398 section 6; 1.12.404 section 6).

| Result | Source (locator) | Printed measure | Use as target |
| --- | --- | --- | --- |
| Order-error proportions by serial position, six letters, ISR | LP Figs 6-7, sec 5.1 pp. 51-52 (Henson et al. 1996) | fitted; no statistic; error types dominated by neighbour transpositions | qualitative shape; the fit fixed b, e, F, noise and threshold, so it is not a validation |
| Cowan et al. 1999 attended auditory ISR, lists of 5 to 8 | LP Fig 6a, b, sec 5.3 pp. 53-54 | fit of list-length curves; first item perfect in the model, not in the data | qualitative; the first-item departure is recorded |
| Whole-list accuracy against list length, 5 to 10 | LP Fig 8a, sec 5.5 (Crannell and Parrish 1957; Baddeley and Hitch 1975) | S-shaped curve; no numbers in the text | qualitative |
| Delayed recall plateau | LP Fig 8c, sec 5.6 (Murdock 1961) | plateau near 20 percent after about 9 s; chance 16.7 percent for three items | the 20 percent is read from the text |
| Immediate free recall, 1.25 s IOI | LP Fig 9a-g, secs 5.8-5.10 (Tan and Ward 2000) | described as "closely fit"; recency and primacy shapes; rehearsal counts | qualitative |
| Monkey copying, triangle, trapezoid, inverted triangle, square | LP Fig 10, sec 5.11 (Averbeck et al. 2002, held as 1.89.4) | parameters hand-chosen to the triangle at one time point. Data side (Averbeck Fig 2, read from the render): triangle strengths at template onset .64, .20, .17; the rank order holds from about -200 ms to 0 and not at -500 ms; trapezoid and inverted triangle are M157's shapes only (`papers/1.89.4.md` §2, §6, §9) | a fit to one sequence; the others are checks. Averbeck's strength is a classification share that sums to 1 per 25 ms bin, so a check normalises F_i across items first [inferred] (`papers/1.89.4.md` §3, §10) |
| Internal velocity and deceleration | LP Fig 16, sec 5.12 | "closely match" the monkey kinematics | qualitative |
| Temporal grouping, a 200 ms pause between items 3 and 4 | LP Fig 17, sec 5.13 | predicted; not tested against data | a prediction, not a target |
| Chunk counts for 4 to 9 items | KG14 p. 12 | 64, 205, 516, 1099, 2080, 3609 | exact counts; each checks by the formula |
| Chunk counts with one or two redundant copies | KG14 pp. 13-14 | 128, 192; 410, 615 | exact counts |
| Unsupervised learning of 205 sequences | KG14 p. 15 | 122 to 135 of 205 learned to a unique chunk (59 to 66 percent) | count |
| Supervised resets while learning 4-3-2-1 | KG14 p. 17, Fig 13 | 7, 3, 1, 1, 1, 0 resets in successive presentations | count |
| Selectivity of chunks, lists {0}, {0,1}, {0,1,2} | 1986 Figs 6-13 (p. 11-13) | one item activates only the A4 nodes it feeds; 44 F2 nodes fed by {0}; 82 fed by {0,1}, one active in STM | qualitative, with counts |
| Partial-choice maxima | 1986 p. 13 (text, not bar values) | .163, .07, .007; .246, .04; .184, .004 | quoted values |
| Primacy, recency, bow in STORE | 1.12.271 Fig 3a, 3b, 4 | recency at A = 1.3; bow at position 4 at A = .3; primacy at A = .04; bow at 7 (alpha .3) and 2 (alpha 1.2) | qualitative; the total S = 1.04 at A = .04 follows from eq 6 |
| Invariance across inputs | 1.12.271 Fig 13 (STORE 2B, B = .99) | invariant ratios for inputs in pairs and patterns | qualitative |
| Repeat channels | 1.12.271 Figs 7, 8, 11 | seven repeats of one item activate seven nodes | qualitative |
| Saccade latencies in four paradigms | Silver 2011 Fig 5 caption, 1.12.404 p. 17; reprinted in 1.12.379 Fig 13 | gap 500 64 ms; saccade 137 ms; overlap 137 ms; memory-guided 256 ms | numbers as printed; no statistic |
| Sequential order shift from SEF microstimulation | Silver 2011 Figs 12-14 | shift proportional to electrode-to-target distance; no statistic | qualitative |
| Velocity amplification on a second target | 1.12.394 sec 6, p. 409 | peak velocity 2.3 times larger with G already positive | a single simulated ratio, no tolerance |
| Temporal span | 1.12.373 secs 51-52.1, pp. 30-32 | transient span about 4; immediate span about 7 | predictions in the review; Cowan 2001 gives 4 plus or minus 1 |
| Primacy and bow for six and twenty items | 1.12.379 Fig 11 (p. 26) | qualitative | qualitative |

## 8. lamina status

Each row was checked against the code at the location given. Where the print and the code differ, the difference is named as a departure (a choice the code states) or an engineered value.

| Component | Location | Implements | Against the print |
| --- | --- | --- | --- |
| Item layers X and Y | listparse/ListParseKitCircuit.java:114-127 | eqs 2, 3 with Shunt, Rectified e[Y]+ and off-surround; Layer4 and Layer6 role kernels | matches; constants in ListParseParams.java:39-42 |
| Chunk layer C | listparse/ListParseKitCircuit.java:141-149 (Layer23) | eq 5 with masking | matches constants ListParseParams.java:44-48; selfInhibition true (k = j included, as printed) |
| f1 | ListParseKitCircuit.java:114 | Hill cube, rectified | departure: rectifyF1 = true (ListParseParams.java:61); the print is singular at C = -1e-6 |
| f2 and learning gate | ListParseKitCircuit.java:170-171 | Hill cube on [C]+ | departure: the code's comment says eq 7 "is singular below 0"; the singularity is at C = -1e-5 |
| Instar W | pathway/InstarLaw.java:14, 113-122 | a g(C)[(1 - W) d x - h W (total - x_i)] with the gate Hill of [C]+; a1 = d1 = 1, h1 = 2 (ListParseParams.java:52-54) | the sum over k != i is the total minus x_i, as printed; the gate is rectified (see f2) |
| Outstar M | pathway/OutstarLaw.java:13; ListParseParams.java:55 | a2 g(C)[Y - M] with a2 = 1 | matches eq 8 with the rectified gate |
| Top-down term of eq 3 | ListParseParams.java:16, 58-61 | topDown false in published() | the print includes it; the code comment says the paper omits it in every simulation, which is open (section 10) |
| Motor plan F, f3, f4, f5 | listparse/MotorPlanField.java:10, 19, 77; MotorParams.java:63-71 | eqs 9-12 with the printed half points | matches the printed constants |
| Q, S, T, D, P, G, A, B, R | ListParseMotorCircuit.java:89-106; PresentPosition.java:10 | eqs 13-21 | matches TR-08 labels; the constants are in MotorParams.java:49-95 |
| Motor departures | MotorParams.java:50-60 | rate decay 1 (working()); gate exponent 8; IOR trace 20; competition floor .4 | departures, marked engineering; the paper does not print them |
| Performance level | MotorParams.java:84 | .45 | not in the print; engineered |
| Labels on printed constants | MotorParams.java:92-95 (PHI, THETA, REHEARSAL_GAIN), 63-71 (F_DECAY, F3, F4, F5), 74-88 (S and T constants) | the labels say "engineering: printed value" | the values match the print; the labels misdescribe them (section 9) |
| Noise and cue | listparse/ListRecall.java:50-67 | NOISE_SD .015, NOISE_DELAY 5, CAPACITY 40, CUE 1 | the SD matches A.2; CUE and CAPACITY are not printed |
| Rank front end | listparse/ListParseRankCircuit.java:46-47; RankParams.java:58-72 | lisTELOS eq 12 bottom-up term with SpaN onset and count in place of counting cells | departure: DRIVE_GAIN 7 (print: 2, eq 12); SIGMOID_N 4 and MAP_OFF_SURROUND 100 are SpaN values, labelled engineering |
| Rank map | listparse/RankMap.java (header) | analog counting cells (SpaN eq A6) | departure from the binary counting cells of Table 1 |
| Time-mean storage | listparse/ListStore.java:25-28, 106 | row set to the time mean of Y | engineered rule; differs from the endpoint of eq 8 at a2 = 1 (RDR-102 erratum, ListStoreTest) |
| Recognition gain | listparse/ResonantList.java:160-164 | G_X = .021125, calibrated against STORE 2's x at 22 | calibration; not a printed term |
| KG14 constants | kg14/Kg14Params.java:18-40 | ALPHA, BETA .75; X_INPUT .01; X_DECAY .7; Y_RATE 5; A .5; B 3; TIME_SCALE 4; D 30; R 1; EPS .01; LAMBDA .1; MU 3; P; F0 .75; G0 1; exponent 2; THRESHOLD .2; MAX_LIST 4 | every printed constant matches 1.12.330 section 11 |
| KG14 calibrated gains | Kg14Params.java:42-43 | CHOSEN = (E 1, F 10, L 17.7828, H 562.341) | not printed; calibrated under RDR-094 discovery 13 and labelled engineering |
| KG14 learning-rate locator | Kg14Params.java:31 | "eq 12 p. 011" | the value is printed on p. 15 and eq 12 is on p. 12 (section 9) |
| KG14 layers | kg14/Kg14Circuit.java:188 (Layer4, eq 2), :194 (Layer6, eq 3), :220 (Layer23, eq 6) | assembled from the kit | matches the equations; the Habituated gate of eq 7 sits in the Layer4 construction |
| KG14 departures | Kg14Circuit.java:75-76 | self term gated by Z (print: ungated); gate signal [c]+ | departures named in the code; the code's comment cites GM00 eq A2 and GK11 eq 17 for the gate |
| KG14 instar locator | pathway/InstarLaw.java:10 | "KG14 eq 12, p. 11" and "G08 eq 6, p. 98" | eq 12 is on p. 12; G08 eq 6 is on p. 97 in TR-08 (section 9) |
| Masking pathway | pathway/Masking.java:5; DenseMasking.java:5; FactoredMasking.java:5 | "eq 17, p. 455": the normalized sum of the chunk masking | this is cARTWORD eq 17 on pp. 454-455 (1.12.302); KG14 prints eqs 1 to 13 only (section 9) |
| Shunt | kernel/Kernels.java:29-31 | shuntRate with the inhibitory coefficient fixed at 1 | kit limit: no x coefficient F of 1.12.373 eq 1 (E there is the floor), though an F above 0 folds by Rule F3 (S15 §4.1); no circuit here needs F != 1 [inferred] |
| Habituative gate | kernel/Kernels.java:46-47 | eps (1 - z) - z (lambda s + mu s^2) | the KG14 form; not the lisTELOS form (squared and fourth power) |
| Not built, grep-verified | src/main | no class for STORE 1, 2 or 3 (STORE appears only in comments: ResonantList.java:162, Kg14Circuit.java:43); lisTELOS named only in RankMap, RankParams, ListParseRankCircuit; no VITE, CogEM, SACCART or spectral-timing class; no Poisson growth | the SEF, FEF, superior colliculus and basal ganglia loops of lisTELOS are absent; so are the layer 5 roles, the number-map position code and inter-chunk associations |

## 9. Corrections and inconsistencies

Round 1 report (T3 art-architecture, S08 parts):

1. Part 2 section 7 (C2): the human b in Table 3 is called a likely transcription error. Table 3 (p. 56, rendered) prints b = .2, and A.3 (p. 96) prints b = .7. Both are printed; the conflict stands (1.12.398 sections 4 and 9).
2. Part 2 section 6 (layer 6 entry): f1 is given as C^1.5 / (.000001 + C^1.5). The print is C^3 / ((.000001)^3 + C^3) (1.12.398 eq 4, p. 96; 1.12.455 eq 4, p. 79).
3. Part 2 section 6 (f3 entry): f3 is given as 2.8 Z^2.1 over a denominator. The print is Z^1.2 / (.8^1.2 + Z^1.2) (1.12.398 eq 10, p. 98).
4. Part 1 section 2 (STORE row): the catalog tumbler of STORE is "not resolved". It is 1.12.271 (Bradski, Carpenter and Grossberg 1994, Biological Cybernetics 71:469-480).
5. Part 1 section 2: Silver et al. 2011 is said to be in J Neurophysiol. It is in Neural Networks (1.12.404, title block).
6. Part 1 section 2: the Grossberg and Pearson 2008 DOI 10.1037/a0012618 is given. The 1.12.398 extract records no DOI and a catalog venue only; the DOI is not verified here.
7. Part 1 section 2 and part 4 (section 12): 1.12.373 is called the ART 2012 book chapter. It is Grossberg 2013, Neural Networks 37:1-47, a review (1.12.373 title block). The catalog year 2012 is the online date.
8. Part 1 section 2: 1.12.394 is called a 2014 chapter. It is Grossberg 2021 in Conscious MIND Resonant BRAIN (1.12.394 title block; the year comes from the copyright line).
9. Part 1 section 2 (LIST PARSE TR-06 row): the numbering "runs one higher from eq 4 on". It runs one higher from eq 6 on, because eq 4 agrees and TR-06 repeats f1 as eq 6 (1.12.455 eqs 4, 6).
10. Part 1 section 3.2: "Eq 9 uses E_i without a definition". E_i is the attention boost of A.6 (1.12.398, eq 9 and A.6, pp. 98-99).
11. Part 2 section 9 (lamina status): DRIVE_GAIN = 7, SIGMOID_N = 4 and MAP_OFF_SURROUND = 100 are called printed. RankParams.java:58-72 labels them engineering; lisTELOS eq 12 prints the coefficient 2 (1.12.404 eq 12), and SIGMOID_N is a SpaN constant.
12. Part 2 section 7 (C10) says the ListRecall constants CUE, NOISE_SD and CAPACITY match the paper's serial recall protocol, and marks that as inferred from file names. The code labels CUE and CAPACITY engineering (ListRecall.java:53, 67) and NOISE_SD as the A.2 interface (line 50). The print has no CUE or CAPACITY.

Extract-level corrections (the extract disagrees with the print or the code, and the print or code is checked against the rendered page or the source):

13. 1.12.303 section 11: the masking pathway is said to cite "KG14 eq 17 (p. 455)". The comment reads "eq 17, p. 455" with no paper named (pathway/FactoredMasking.java:5, DenseMasking.java:5, Masking.java:5). That is cARTWORD eq 17 on pp. 454-455 (1.12.302, eq 17). KG14 prints eqs 1 to 13 (1.12.330 section 3). Fix the citation.
14. 1.12.303 section 9 and the round 2 note: the 1986 g0 = .16 and the 1987 g0 = 16 differ. Both are printed: 1.12.303 p. 21 prints .16 and 1.12.322 prints 16 (p. 1889, the table row "g0 | 16", line 96 of the extract). The S09 part 2 note (C7) attributes 16 to 1987, which is correct; the 1986 value is .16, not a misprint of 16.
15. 1.12.303 section 8: the 1984a tumbler is given as 1.12.297. The 1.12.339 extract names 1.12.306 for the same paper, and 1.12.306 is Hong and Grossberg 2004 (round 2 note). 1984a is not held, and the tumbler is unresolved.
16. 1.12.330 section 9 item 1 and the code: eq 2 carries .01, and the prose on p. 10 says .1. The code (Kg14Params.java:20) is right.
17. 1.12.330 section 9 item 9: the Figure 11 caption counts (77, 144, 221, 298, 442 at trials 16000, 32000, 48000, 54000, 90000) cannot be reconciled with 205 sequences in a fixed cycle (trial/205 gives 78, 156, 234, 263, 439). The paper's count is inconsistent with its protocol.
18. 1.12.330 section 9 item 6: the reset eq 11 has no branch for c_j <= .2 with c^M_j = J. The prose uses the threshold .2 (Section 5.3, p. 9).
19. 1.12.398 section 9: TR-08 internal cross-references. Section 4.4.1 cites eq (10) for the (1 + G) term; the term is in eq 9. A.2 cites f5 as eq 13; it is eq 12, and eq 13 is Q. A.2 cites the threshold .165 as eq 10; it is in eqs 9 and 12. Figure cross-references in section 5.1 and Table 3 are off (Henson data are Fig 7; Tan and Ward are Fig 9; the rehearsal count is Fig 9b).
20. 1.12.398 section 9: TR-08 prints noise as SD .015 (A.2), variance .015 (sec 5.1, p. 51) and variance .23 (Table 3, p. 56). The same report uses two units for one symbol.
21. 1.12.455 section 9 (C4) and 1.12.398 section 9: the input normalizer is 1/(10 + J) in the prose and 20/(10 + J) in eq 5. The equation is used.
22. 1.12.455 section 9 (C6) and lamina ListParseParams.java:16: the top-down term is said to be omitted in every simulation. The TR-06 extract did not find that statement, and the TR-08 extract did not check it (section 10).
23. 1.12.455 section 11: the lamina code cites the LIST PARSE eqs by page 098 for eqs 6 and 7 (ListParseParams.java:50-54, 171; InstarLaw.java:10). The TR-08 page for both is 97 (1.12.398 table). The code says its pages are the article's, which was not held (section 10).
24. 1.12.330 section 11 and the code: LEARNING_RATE .001 is on p. 15 (sec 7.2), and the code cites "eq 12 p. 011" (Kg14Params.java:31). The eq 12 page is p. 12 (1.12.330 table). InstarLaw.java:10 cites p. 11 for eq 12; the page is p. 12.
25. 1.12.303 section 8 relays the S08 and S09 reader notes that the 1987 appendix has mass-action coefficients (A2 to A25). The 1.12.322 extract has the masking field with the same form and g0 = 16; the A2 to A25 numbering was not checked against that extract.
26. Catalog (round 2 note): 1.12.412, Brown, Bullock and Grossberg 1999 (cited by 1.12.379 section 8), has no author or year. 1.12.395's title does not match its PDF (MOTIVATOR). 1.12.455 has no author and no year (catalog title GrossbergPearson-TR-06-002). 1.12.398's catalog venue is Psychological Review 2008; the PDF is TR-08-002, submitted April 2006. 1.12.394 has blank author and year. 1.12.373 is catalogued 2012 (the online date); the journal is Neural Networks 2013.
27. Lamina comment ListParseKitCircuit.java:170: the singularity of eq 7 is at C = -1e-5 (the denominator vanishes there), not at every C below 0.

## 10. Open items

1. Journal pagination of the 2008 article. The code's page locators (p. 096 to 098) are article pages. TR-08 puts eqs 6 and 7 on p. 97 and the code says p. 098. The published article is needed to settle it.
2. Human and monkey b and the noise reading. The print gives human b = .7 (A.3) and .2 (Table 3), monkey b = 2.3 (A.3) and 2 (sec 5.11), and noise as SD .015 (A.2), variance .015 (sec 5.1) and variance .23 (Table 3). The published article or the authors' simulation code is the source that could settle which values the figures used. The TR-06 report does not settle it (its noise is also SD in A.2 and variance in sec 5.1).
3. The top-down term of LIST PARSE eq 3 in the simulations. The code's published() sets topDown false, and ListParseParams.java:16 says the paper omits the term in every simulation. The 1.12.398 extract records eq 3 with the term as printed and does not record an omission statement. The 1.12.455 extract did not find that statement in TR-06. A check of the TR-08 simulation descriptions (pp. 51 to 54) and of A.3 (p. 96) would settle it.
4. Integration method and time step for LIST PARSE, KG14, STORE and the 1986 field. The source that would settle it is a simulation appendix; none is held for these papers.
5. The lisTELOS sign and index checks. Eq 8 has a decay sign that is hard to read at 110 dpi, and eqs 24 and 27 have inner indices read at that resolution (1.12.404 section 9). A higher-resolution render of pp. 37, 44 and 45 would settle them. Eq 26 reads 0.4 on the render, against 4.0 in the text dump; 0.4 is used.
6. Noise clipping in lisTELOS eq 12. The noise is mean 1 and SD 1 per step, so it is negative about 16 percent of the time, and the paper does not say whether it is clipped (1.12.404 section 9). A simulation appendix or the authors' code would settle it.
7. The rank front end (SpaN). The counting-cell rule of lisTELOS section 4.5 is algorithmic and has no equation. The onset and count equations of SpaN (Grossberg and Repin 2003, eqs A1 to A6) that lamina's RankMap uses are not held and have no tumbler. The paper that settles both is the SpaN paper.
8. The item-level short-term memory dynamics on A3 (the STORE and 1986 field input) are cited to Grossberg 1978a and 1978b. "A theory of human memory" (Progress in Theoretical Biology 5:233-374) is the work that settles the LTM invariance and the item dynamics, and it is not held. The held 1.12.326, catalogued under that title, is the companion chapter "Communication, memory, and development" (PTB 5:183-232), which prints no item-and-order memory (`papers/1.12.326.md` §10). The letters 1978a and 1978b name different works in different citing papers, so a citation here names the title. The 1992 STORE 1 paper (Bradski, Carpenter and Grossberg, Neural Computation 4:270-286) is also not held. The held 1992 paper by the same authors, 1.12.256, is the IJCNN paper on STORE with decay and a repeat selector, not STORE 1; it cites the Neural Computation paper as "In Press" (`papers/1.12.256.md` §10). It gives a STORE 2 check: eqs 3 to 5 print the stored values at the end of each long input for any A and B, so a test can assert them against `Kg14Circuit`'s x layer (at A = .01, B = .7: x_1(t_1) = .014005, x_1(t_2) = .019113, x_2(t_2) = .013647 [computed in `papers/1.12.256.md` §6]).
9. The commitment update c^M_j of KG14 (1.12.330 section 3 and section 9 item 6) has no equation in KG14. The candidates are Carpenter and Grossberg 1987 (ART 1) and cARTWORD (1.12.302, held, not checked for a commitment rule). Neither has been read for this point.
10. KG14 E, F, L and H are calibrated in lamina (RDR-094 discovery 13) and unprinted in the paper. A KG14 erratum or the authors' code would settle them; the calibration rule is recorded in lamina's T2 record and was not read.
11. The instar competition coefficient differs between LIST PARSE (h1 = 2) and KG14 (h = 1), with no stated reason in either paper (1.12.398 eq 6; 1.12.330 eq 12). The 1976 instar (1.12.278) is recorded in the S15 table. Whether the difference is a choice or a correction needs the authors' statement, which is not in the held set.
12. The masking sum normalization of 1986 (eqs 15 to 19) and the 1987 appendix (A2 to A25 in the S09 note) were checked only for g0. The 1987 appendix was not read in full. The extract of 1.12.322 shows the field and its constants; the full comparison remains open.
13. Cohen and Grossberg 1984a (the masking field concept) is not held, and its tumbler is unresolved (item 15 of section 9). The 1982a self-similar growth and 1985 random growth cited by 1.12.303 are not held either.
14. The Grossberg 2022 music chunk (dabc72b0) has no tumbler and was not extracted. It is on the round 1 list (section 12 of part 4) and should be extracted to close S08.
15. The round 1 part 1 exists as two T3 entries titled "(1/3)". This document uses the entry 0f45425e, which part 4 names. The other entry (e729ce7e) has different content and was not read in full; it should be checked against the title list.
16. The Silver 2011 counting cells need a binary-versus-analog check: Table 1 is binary, and lamina uses analog SpaN counts, which the paper's text does not support (1.12.404 section 11). Settle with the SpaN paper and the lisTELOS Table 1 text at higher resolution.
17. The data behind the fits: Averbeck et al. 2002 is held and extracted (1.89.4); it is the source of the LIST PARSE Fig 10 panels, and its section 6 gives the values a check asserts. Two cautions from it. Averbeck's strength of representation is the share of trials classified to each segment in a 25 ms bin, so the strengths sum to 1 per bin, while the LIST PARSE F_i are activities; a Fig 10 check normalises F_i across items first [inferred] (`papers/1.89.4.md` §3, §10). The trapezoid and inverted triangle come from one monkey (M157), and the square possibly from a mixture (§9). The paper prints no fit statistic. Still not held: Averbeck et al. 2003a, 2003b; Histed and Miller 2006; Henson et al. 1996; Tan and Ward 2000; Murdock 1961, 1962; Page and Norris 1998; Cowan 1999. These are needed to check the LIST PARSE Figs 6 to 9 and the Silver Figs 12 to 16 (round 1 part 4, section 11).
18. The KG14 Figure 11 presentation counts (section 9 item 17) cannot be reconciled with the stated protocol. The authors' simulation data would settle them.
