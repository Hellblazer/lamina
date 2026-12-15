# S11 timing

Level 2 document. Built from the eleven paper extracts for this subsystem (papers/1.12.310.md, 1.12.319.md, 1.12.343.md, 1.12.349.md, 1.12.368.md, 1.12.373.md, 1.12.381.md, 1.12.396.md, 1.12.403.md, 1.12.409.md, 1.12.412.md), the round 1 reader report (T3 art-architecture, spec-r1-S11-timing-2026-12-15, parts 1 to 3), the cross-subsystem notes (r2-notes.txt), and lamina's code under src/main/java/com/hellblazer/lamina/cortical. Every extract was read whole. Locators give the printed equation, page or section; "p." is the printed page of the paper. Where the round 1 report and an extract disagree, the extract governs and section 9 records the change.

## 1. Scope

S11 computes an interval. A population of cells with a spread of response rates learns to peak at the CS-US interval, and the population output gates the learning and attention that follow. The subsystem holds the spectral timing circuit in its START form (Grossberg and Merrill 1992, papers/1.12.349.md), its later extensions nSTART (Franklin and Grossberg 2017, papers/1.12.381.md) and iSTART (Grossberg and Seidman 2006, papers/1.12.396.md), and the biophysical versions of the same population in the cerebellum (Fiala, Grossberg and Bullock 1996, papers/1.12.409.md) and the striosomes of the substantia nigra (Brown, Bullock and Grossberg 1999, papers/1.12.412.md).

The boundary with neighbouring subsystems runs as follows. The drive representation D, the amygdala A and the orbitofrontal stage O are S10. The orienting system that the timing output inhibits is S07, and its reset is S07 too. The cerebellar readout that reaches eye movement is S13. The dopamine signal from the substantia nigra is S10's (specification O56, settled: S10 sec 1 and sec 2 rows 3 and 5); S11 takes it as a learning signal. The spatial homologue, spectral spacing for grid cells, belongs to S12; it is listed here because the papers present it as the same mechanism. The sensory input S_i comes from S01 or S06 [inferred from papers/1.12.381.md section 7]. The motor model AVITEWRITE (papers/1.12.319.md) carries a spectral component of its own; its equations belong to S13 and appear here only in section 4 to show that they are not the START form.

## 2. Model lineage

The table lists the models in order of publication. The extract column names the locator for the model's printed equations. Where a model is not in the store, the row says so.

| Order | Model and tumbler | Printed in | What it adds | Later use or replacement | Extract |
| --- | --- | --- | --- | --- | --- |
| 1 | Grossberg and Schmajuk 1989, Neural Networks 2:79-102 | not in T3; their held 1987 READ paper (1.12.369) cites the timing work as in preparation, p. 232 [inferred to be this paper] | one spectrum per CS | START gives one spectrum per drive representation, not per sensory representation (papers/1.12.349.md section 8) | none; round 1 report section 11 |
| 2 | START: Grossberg and Merrill 1992, Cognitive Brain Research 1:3-38, tumbler 1.12.349 | 1.12.349 | spectral timing with ART-style reset, drive D, orienting A and the Now Print N | reference version for this build (section 5); nSTART, iSTART, the cerebellar and striosomal papers all restate it | papers/1.12.349.md |
| 3 | Grossberg and Merrill 1996, J Cognitive Neuroscience 8:257-277 | not in T3 | cerebellar START readout (cited by 1.12.349 and 1.12.381; not read) | none read | none |
| 4 | Fiala, Grossberg and Bullock 1996, J Neurosci 16:3760-3774, tumbler 1.12.409 | 1.12.409 | mGluR1 to phosphoinositide cascade as the biochemical source of the spectrum; population of 60 cascades differing in B_max | cited by 1.12.412, 1.12.396, 1.12.343 | papers/1.12.409.md |
| 5 | Brown, Bullock and Grossberg 1999, J Neurosci 19:10502-10511, tumbler 1.12.412 | 1.12.412 | striosomal spectrum G Y gates the dopamine cells through an inhibitory projection | 1.12.343 section 8 treats it as the SNc reward filter | papers/1.12.412.md |
| 6 | Grossberg and Seidman 2006, Psychological Review 113:483-525, tumbler 1.12.396 (iSTART) | 1.12.396 | imbalanced START; Appendix B restates START as equations B1 to B11 with its own labels | none; no changed value printed | papers/1.12.396.md |
| 7 | Franklin and Grossberg 2017, CABN 17:24-76 (online 30 November 2016), tumbler 1.12.381 (nSTART) | 1.12.381 | 20 channels with a new rate formula; sensory and OFC habituative gates; OFC and BDNF terms; Now Print driven by amygdala A instead of D | 1.12.343 cites it as 2017; same work | papers/1.12.381.md |
| 8 | Gorchetchnikov and Grossberg 2007, tumbler 1.12.310 | 1.12.310 | spatial homologue (spectral spacing) for dentate granule cells; no timing equation | cited as "previously presented" for spectral timing | papers/1.12.310.md |
| 9 | Paine, Grossberg and Van Gemmert 2004 (AVITEWRITE), tumbler 1.12.319 | 1.12.319 | motor spectral component g_i in closed form, with a climbing-fibre law | base model Grossberg and Paine 2000 is not in T3 | papers/1.12.319.md |
| 10 | Grossberg 2013, ART review, Neural Networks 37:1-47, tumbler 1.12.373 | 1.12.373 | summary: spectrum "over hundreds of milliseconds to seconds" (section 47.1, p. 27) | summary only; prints no timing equation | papers/1.12.373.md |
| 11 | Grossberg 2021, chapter 15 "Adaptively Timed Learning", tumbler 1.12.343 | 1.12.343 | summary of START, nSTART, SNc and cerebellar timing; figures 15.7, 15.9, 15.11, 15.13 carry the spectral equations | summary; no numbers | papers/1.12.343.md |
| 12 | Grossberg 2021, chapter 16 "Learning Maps to Navigate Space", tumbler 1.12.368 | 1.12.368 | Spectral Spacing: dorsoventral rates 1 to 0.1 for grid scale; STM, MTM, LTM laws in Figure 16.25 | S12 | papers/1.12.368.md |
| 13 | Grossberg 2022, music, tumbler 1.12.403 | 1.12.403 | cerebellar spectral timing invoked for rhythm, in words | none; no equation or parameter | papers/1.12.403.md |

The timing model that this subsystem builds is row 2. Rows 6, 7, 4 and 5 are variants of it, and rows 9, 12 and 8 are homologues, not variants.

## 3. Circuit

### 3.1 START as printed (1.12.349)

START has nine populations. The paper assigns areas in words and gives no laminar layers (papers/1.12.349.md section 2). The timing circuit is a population model with no layer 6, 4 or 2/3 roles.

| Stage | Population | Area (paper's mapping) | Driven by | Projects to | Equation |
| --- | --- | --- | --- | --- | --- |
| 1 | Sensory short-term memory S_i (CS_i), S_0 (US) | sensory, not localised | external input I_i(t), off-surround f_S(S_k) | f_D to D through C_i; f_x to x_ij | 1 |
| 2 | Drive representation D | drive; hippocampal final common path (sec 17) | sum f_D(S_i) C_i; gamma_D R | C_i, N, E; orienting system A (inhibitory) | 3 |
| 3 | Conditioned-reinforcer weights C_i | S_i to D pathway | S_i (gate), f_C(D) | D | 4 |
| 4 | Spectral activation x_ij, channel j | dentate granule cell spines (sec 20) | f_x(S_i), rate r_j | f(x_ij) | 5, 6 |
| 5 | Habituative transmitter Y_ij | dentate spines | f(x_ij) by mass action | gate in 7, 8, 11 | 7 |
| 6 | Gated signal f(x_ij) Y_ij | dentate spines | 4 and 5 | 8, 11 | section 4.6 (no equation) |
| 7 | Spectral LTM trace z_ij | dentate spines, read at CA3 (sec 21) | gate f(x_ij) Y_ij; target N | R | 8 |
| 8 | Now Print N | transient, downstream of D (sec 8) | f_C(D), E, threshold | learning target in 8 | 9 |
| 9 | Interneuron E and output R | slow interneuron (sec 4.8); CA3 pyramids (sec 21) | f_C(D); sum f(x) Y z | D through gamma_D; response | 10, 11 |

The orienting system A has no equation. The paper says D inhibits A so that an expected non-occurrence of the reward does not reset attention (papers/1.12.349.md section 1, section 7 "D to A"), and the reset itself is S07.

### 3.2 nSTART (1.12.381)

nSTART keeps the spectral population and changes what drives it. The populations, as printed (papers/1.12.381.md section 2):

| Population | Symbol | Driven by | Projects to | Equation |
| --- | --- | --- | --- | --- |
| Sensory cortex (thalamus lumped in) | S_i | CS I_1, US I_0, top-down O_i | O_i via w_Si; A via F_i; spectrum via x_ij | 2, 4 |
| Sensory habituative gate | S_mi | total excitation of S_i | gates S_i | 6 |
| Orbitofrontal cortex | O_i | f_S(S_i) gated by w_Si; A; H; B_Oi | S_i (feedback); P; weights | 7 |
| Amygdala drive | A | f_S(S_i) gated by F_i | O via w_Ai; N; P | 14 |
| Conditioned reinforcer weights | F_i | S_i and A | A | 15 |
| Hippocampal state | H | R and B_H | O via w_Hi; B_Oi | 16 |
| Hippocampal and OFC BDNF | B_H, B_Oi | R; H gated by w_Hi | H; O | 27, 12 |
| Inhibitory interneuron | E | A | N | 26 |
| Now Print | N | A and E | z_ij | 25 |
| Spectrum, 20 channels | x_ij, y_ij, z_ij, g_ij, h_ij | S_i at rates r_j | R | 18 to 24 |
| Output | R = sum h_ij | spectrum | H; B_H | 17 |
| Pontine nuclei | P = A + O_1 | A and O_1 | CR read-out; cerebellum not simulated | 28 |

The paper assigns no laminar layers (papers/1.12.381.md section 2).

### 3.3 Cerebellar and striosomal versions

The cerebellar cascade (papers/1.12.409.md section 2) is one Purkinje dendrite with about a dozen state variables (B, A, G, I, D, C, R_o, R_i, [Ca], V, N, g-bar) and cGMP as a forcing input. The population response P(t) sums 60 such cascades that differ in receptor number. The interpositus nucleus receives P(t) as a disinhibitory gate, but the paper gives no nuclear equation. The striosomal circuit (papers/1.12.412.md section 2) has rate states x_ij (eq 9), a calcium spike G_ij (eq 11) and a calcium availability Y_ij (eq 12) per striosomal population j, with the timed output [G_ij Y_ij - Gamma_S]+ inhibiting the dopamine cells D (eq 5). Both are population models without laminar roles.

### 3.4 AVITEWRITE spectral component (1.12.319)

The motor model has a Purkinje spectral component g_i (eq 2) that is phase-delayed by (i-1)Delta t and multiplied into a climbing-fibre learning law (eq 3) and a sum R = sum h_i (eq 4) (papers/1.12.319.md section 3). Its circuit sits in Figure 1 boxes 5 and 8 (cerebellum and working memory). It is not START; see section 4.

## 4. Equations of record

### 4.1 The recommended model: START as printed in 1.12.349

The build takes START from papers/1.12.349.md section 3. All equations are printed there with locators. Transcription is from the rendered pages, as the extract records them. The kit column names the lamina term that carries the form.

Eq 1 (p. 10): dS_i/dt = -alpha_A S_i + beta_A (1 - S_i)(I_i(t) + f_S(S_i)) - gamma_A S_i sum over k not i of f_S(S_k). Kit: shunting on-centre off-surround (Kernels.shuntRate, kernel/Kernels.java line 29, with the off-surround sum built from pathway terms [inferred]).

Eq 2 (p. 10): f(w) = [w - m]+. Kit: rectified (Kernels.rectified). The threshold m is not printed (extract section 9).

Eq 3 (p. 10): dD/dt = -alpha_D D + beta_D sum over i of f_D(S_i) C_i + gamma_D R. Kit: weighted sum of rectified signals plus a linear term.

Eq 4 (p. 11): dC_i/dt = alpha_C S_i (-C_i + beta_C (1 - C_i) f_C(D)). Kit: gated, shunted learning law. No kit law is matched; InstarLaw and OutstarLaw are compared with this form in section 8.

Eq 5 (p. 11): dx_ij/dt = r_j (-x_ij + (1 - x_ij) f_x(S_i)). Kit: shunting (Kernels.shuntRate). When this maps to shuntRate, r_j must enter the decay argument and both the excitatory (p) and inhibitory (q) gains, not only the decay. The signal f_x is unresolved (section 9.1, item 1).

Eq 6 (p. 11): f(x_ij) = x_ij^8 / (delta_ij^8 + x_ij^8). Kit: Hill, n = 8, h2 = delta^8 (Kernels.hill, line 66).

Eq 7 (p. 11): dY_ij/dt = alpha_Y (1 - Y_ij) - beta_Y f(x_ij) Y_ij. Kit: habituative gate (Habituated with eps = alpha_Y, lambda = beta_Y, mu = 0, signal f(x_ij)).

Eq 8 (p. 12): dz_ij/dt = alpha_z f(x_ij) Y_ij (-z_ij + N). Kit: gated learning law with a target. No kit term matches (OutstarLaw is a Hill-gated law with a different gate; see section 8).

Eq 9 (p. 13): N = [f_C(D) - E - epsilon]+. Kit: rectified with threshold E + epsilon (Kernels.rectified).

Eq 10 (p. 13): dE/dt = alpha_E (-E + f_C(D)). Kit: linear first-order low-pass; no named term.

Eq 11 (p. 14): R = sum over i, j of f(x_ij) Y_ij z_ij. Kit: product of three gated factors, summed. HillTimesGate (f(x) y) with WeightedSum over z covers it (section 8). Gated.java is only the two-factor record.

### 4.2 Why this form is recommended [inferred]

The START equations are the only set in T3 whose constants are printed with their equations in one place (papers/1.12.349.md section 4, Fig 9 caption, printed p. 12); the threshold m and delta_ij are not printed there or anywhere in T3. Both later papers restate START in the same stage order. nSTART (1.12.381) prints its own constants. iSTART (1.12.396, Appendix B) prints only the exponent 8 and the rate range 10 to 0.0025; its other constants are symbolic. The round 1 report also chose this version as the reference, and the extracts agree. The later papers change constants, the channel count and the Now Print driver, so a build from GM1992 needs one decision for each of those.

### 4.3 Lineage of each law

The papers print different forms of the same law. The table lists each form with its locator. Forms that differ in more than constants are marked "form changed". Where an entry says "not printed", the paper prints the symbol but no value.

| Law | GM1992 (1.12.349) | nSTART (1.12.381) | iSTART App B (1.12.396) | Chapter 15 (1.12.343) | Striosomal (1.12.412) |
| --- | --- | --- | --- | --- | --- |
| Sensory state | eq 1, shunt, gamma_A off-surround | eq 2, shunt with S_mi gate and O_i scaling; decay 15; off-surround | B1, as GM1992; prose says delta_A | Fig 15.7 (structure only) | not present |
| Signal threshold | eq 2, [w - m]+; m unprinted | eq 4, max(S - 0.02, 0) | B2, mu unprinted | not printed | eq 11, f_G a step at 0 |
| Drive or amygdala | eq 3, D, gamma_D = 0 | eq 14, A: decay 20, gain beta_A = 40, ceiling 10 | B3 = GM1992 eq 3, unprinted constants | not printed | eq 1 to 4, S_, P (different state) |
| Conditioned reinforcer | eq 4, a_C S_i (-C + b_C (1 - C) f_C(D)) | eq 15, 0.5 f_S(S_i)(-F + 0.2 A); gate linear in S | B4 = GM1992 eq 4, unprinted constants | not printed | not present |
| Spectral activation | eq 5, r_j(-x + (1 - x) f_x(S_i)) | eq 20, same form with f_S(S_i) | B5, same | Fig 15.7, r_i(-A x + (1 - B x) I) | eq 9, r_j(-x + (1 - x) I_i) |
| Rates r_j | Fig 9 caption and eq 5: 10.125 / (0.0125 + j); j = 1 to 80 | eq 21: 5.125 / (0.0125 + 15 (j + 1)); j = 1 to 20 | "10 (fast) to 0.0025 (slow)", text only | per cell, not printed | eq 10: alpha_r / (beta_r + j); 50 and 1; n unprinted |
| Signal f(x) | eq 6, Hill n = 8, delta unprinted | eq 19, Hill n = 8, 0.01^8 (page image) | B6, Hill n = 8, delta unprinted | Fig 15.9, Hill n, B constant, not printed | not used (step) |
| Habituative transmitter | eq 7, a_Y = 1, b_Y = 125 | eq 22, 0.5 (1 - y) - 10 f y | B7, unprinted | Fig 15.9, C (1 - y) - D f y; unprinted | eq 12, a_Y = 1, b_Y = 80, threshold Gamma_Y 0.18 |
| Gated signal | f(x) Y (no threshold) | eq 23, max(f y - 0.03, 0) | not separate | not separate | eq 5, [G Y - Gamma_S]+ |
| Learning law | eq 8, a_z f(x) Y (-z + N); a_z = 1 | eq 24, 2 g (-z + 2 N); the decay term is multiplied by g (form changed) | B8, alpha_z unprinted | Fig 15.11, E f y (-z + I_US); E unprinted | eq 13, alpha_z [G Y - Gamma_S]+ (-Z + gamma_S (N+ - N-)); gamma_S 10000 |
| Now Print | eq 9, [f_C(D) - E - epsilon]+; eq 10, a_E = 240 | eq 25, max(A - E - 0.04, 0); eq 26, dE/dt = 40 (A - E) (driver A, not D) | B9 and B10, driver D, unprinted constants | described in words | N+ and N- (eq 7, 8): rectified deviations of D from its mean |
| Output | eq 11, sum f y z | eq 17 and 18, sum of h = 8 f y z (coefficient 8 unresolved) | B11, sum f y z | Fig 15.13, sum f y z | eq 5, D sum of inhibition |
| Dopamine baseline | none | none | none | none | eq 6, D-bar: D - D-bar, tau_D-bar 4 |

Three of these differences change behaviour rather than constants. nSTART changes the Now Print driver from D to A (row "Now Print"). nSTART changes the learning law to a form in which the decay term is gated (row "Learning law"). The striosomal law adds a dopamine teaching term with both signs (row "Learning law"). The other differences are constants.

### 4.4 AVITEWRITE spectral component

Eq 2 of 1.12.319 is g_i = gamma tau^2 (B - tau^2.9), with tau = t - (i-1) Delta t, gamma = 0.0136 and B = 25 (papers/1.12.319.md section 3, p. 18). It is an explicit power law, not a Gaussian and not a START rate form. Its learning law is eq 3, dz_i/dt = alpha_z g_i (-z_i + alpha (TPV - PPV)) H(TPV - PPV). It is not the START learning law (eq 8, GM1992). The S11 round 1 report called eq 2 "Gaussian times decay"; that was wrong (section 9).

## 5. Parameters

### 5.1 Printed constants for the recommended model (1.12.349)

All values are from the Fig 9 caption (printed p. 12) unless the table says otherwise (papers/1.12.349.md section 4). The paper does not say how any value was chosen. Section 1 of the paper says one set serves all simulations; Fig 16 changes the STM set (see the last rows).

| Symbol | Printed value | Locator |
| --- | --- | --- |
| alpha_A | 1.2 | Fig 9; eq 1 |
| beta_A | 120 | Fig 9; eq 1 |
| gamma_A | 12 | Fig 9; eq 1 |
| alpha_D | 120 | Fig 9; eq 3 |
| beta_D | 120 | Fig 9; eq 3 |
| gamma_D | 0 | Fig 9; eq 3 (R-to-D feedback off) |
| threshold of f_D | 0.05 | Fig 9; eq 2 |
| alpha_C | 0.5 | Fig 9; eq 4 |
| beta_C | 25 | Fig 9; eq 4 |
| threshold of f_C | 0.05 | Fig 9; eq 2 |
| threshold of f_A (argument printed A) | 0.1 | Fig 9; no equation uses f_A |
| threshold of f_x (argument printed A) | 0.7 | Fig 9; eq 5 |
| r_j | 10.125 / (0.0125 + j), j = 1 to 80 | Fig 9; eq 5 |
| channels n | 80 | sec 9 (p. 16); sec 21 (p. 24) |
| alpha_Y | 1.0 | Fig 9; eq 7 |
| beta_Y | 125 | Fig 9; eq 7 |
| alpha_z | 1.0 | Fig 9; eq 8 |
| epsilon | 0.02 | Fig 9; eq 9 |
| alpha_E | 240 | Fig 9; eq 10 |
| I_i (CS input) | 2 | Fig 9, last clause |
| stimulus intensity of CS and US | 10 | Fig 9, first sentence (see section 9.2, item 5) |
| CS and US duration | 0.05 units | Fig 9; Fig 11 text |
| CS onset to US onset | 0.5 units | Fig 9; Fig 11 |
| Hill exponent | 8 | eq 6 |
| gamma (unidentified) | 0.2 | Fig 9 caption; no equation uses a bare gamma |
| delta (unidentified) | 0.0 | Fig 9 caption; eq 6 uses delta_ij |
| Fig 16 STM set: alpha_A, beta_A, gamma_A | 0.6, 60, 60 | Fig 16 caption (p. 18) |
| Fig 16 US inputs I_1, I_0 | 10 | Fig 16 caption |

The rate formula gives r_1 = 10.0 and r_80 = 0.127 [inferred: arithmetic on the printed formula, not a printed value]. The text figure "0.0025" (sec 4.4, p. 11) needs j near 4050 and is not reached with 80 channels (section 9, item 1).

### 5.2 Printed constants for nSTART (1.12.381), for the variant

All printed in Table 2 (pp. 59-60) or inside equations (papers/1.12.381.md section 4).

| Symbol | Printed value | Locator |
| --- | --- | --- |
| beta_S | 25 | Table 2; eq 2 |
| beta_O | 12.5 | Table 2; eq 7 |
| beta_A | 40 (partial lesions 30, 20) | Table 2; eq 14; p. 47 |
| beta_H | 5 | Table 2; eq 16 |
| I_1 (CS), I_0 (US) | 1; 1, 2 or 4 | Table 2; Fig 8 |
| input map | I = 16 sigma / (1 + 3 sigma); sigma unprinted | p. 43 |
| F_0 (US trace), F_1 initial | 0.50; 0.05 | Table 2; p. 66 |
| w initial, N, S, O initial | 0.01; 1 | Table 2 |
| r_j, j = 1 to 20 | 0.171 to 0.016 (eq 21) | Table 2; eq 21 |
| sensory decay, threshold | 15; 0.02 | eq 2; eq 4 |
| O decay, tonic, gains | 10; 0.03; 0.0625, 0.75, 10, 800 | eq 7 |
| O gate, off-surround | 0.5, 2.5; 10 | eqs 6, 7, 13 |
| OFC habituative rate | 0.5, 2.5 (eq 13) | eq 13 |
| weight gains | 4 and 2; 0.1 A; 0.5 H | eqs 8 to 11 |
| BDNF gains | 3.125 (eq 12); 2 and 25 (eq 27) | eqs 12, 27 |
| amygdala decay, saturation | 20; 10 | eq 14 |
| conditioned weight | 0.5; 0.2 | eq 15 |
| hippocampal decay, saturation, gains | 15; 2; 0.625, 0.5 | eq 16 |
| spectral output coefficient | 8 (unresolved) | eq 18 |
| habituative transmitter | 0.5; 10 | eq 22 |
| gated signal threshold | 0.03 | eq 23 |
| learning gain, teacher | 2; 2N | eq 24 |
| Now Print threshold; interneuron rate | 0.04; 40 | eqs 25, 26 |
| f(x) half-saturation | 0.01^8 | eq 19 |

### 5.3 Cerebellar and striosomal constants (for the alternate sources)

From 1.12.409 (papers/1.12.409.md section 4, Table 1 and captions): K_d of glutamate on mGluR1 0.296 uM (Hill 1); PLC activation K_d 20 uM (Hill 2 as printed in eq 5; section 9, item 1); IP3 binding 0.2 (eq 8); IP3R cooperativity 1.65; R_max 1, k13/k12 0.81, k15/k14 0.0556 (Fig 4); pump half-activation 0.2 uM (Hill 2); exchanger half-activation 2 uM; V0 slope 134 (eq 16); Boltzmann step 22.5 mV (eq 17); g_K Ca exponent 2.6; K+ reversal -85 mV; V_b -50 mV; calcineurin Hill 3 (eq 20); Table 1: k22 = 12, N_max = 2, k23 = 2, k24 = 0.4, g_max = 600; Fig 7 g-bar 100, B_max 1.5; population scale alpha = 0.1 (Fig 10); N = 60 cascades (Fig 10 caption); B_max values from 360 down to 0.264 (Fig 10 caption); integration RK4, step 0.0005 to 0.002 s (p. 3767). The time constants tau_1 and tau_2 of the cGMP burst (eq 19) are not printed.

From 1.12.412 (papers/1.12.412.md section 4, Table 2 p. 17): alpha_r 50; beta_r 1.0; Gamma_G 0.37; alpha_G 5.0; beta_G 20.0; B_G 5.0; alpha_Y 1.0; beta_y 80; Gamma_Y 0.18; Gamma_S 0.2; gamma_S 10000; alpha_z 0.1; w_RS 1.2; tau_S 30; tau_WS 20; W_S^max 2.5; beta_WS 0.2; A_S 0.7; Gamma_N 0.0; tau_P 200; tau_UP 4; tau_D 15; W_PD 50; W_SP 2.0; W_RP 0.8; W_UP 140; Gamma_P 0.135; tau_Dbar 4; I_D 0.15; h_D 0.1. Integrate-and-fire (Table 2, p. 18): V_I 0.5; R 1333; C 0.025; sigma_noise 0.4; R_DA 80; R_PPTN 6667; C_PPTN 0.005; sigma_PPTN 0.1. The unit of tau and alpha is not printed.

From 1.12.319 (papers/1.12.319.md section 4): eq 2 gamma 0.0136, B 25, Delta t 0.06 (0.055 in Table 3), exponent 2.9; eq 3 alpha_z 0.3, alpha 0.08; eq 6 S 0.3; eq 8 J 20, gamma1 8; eq 1 mu1 1, mu2 0.25, epsilon 0.001; eq 12 D 0.05.

### 5.4 Unprinted quantities and what settles them

The build needs the following values that no extract prints. Each row names the source that would settle it, where one is held.

| Quantity | Where it is needed | Printed status | What settles it |
| --- | --- | --- | --- |
| Threshold m of f_S | GM1992 eq 1, 2 | not printed (eq 2 "m") | calibration; no held paper prints it |
| Half-saturation delta_ij of f(x) | GM1992 eq 6 | caption delta = 0.0 conflicts with eq 6 (section 9, item 3) | calibration; GS1989 if held |
| Time unit of the rates | every rate | implied 1000 ms by the appendix (1.12.349, printed p. 38); not stated | GS1989 (not in T3) |
| Time step, initial conditions, tolerances | every stage | GM1992 sec 5 prints LSODA in double precision; step, initial conditions and tolerances are not printed (FG2016 sec 5 gives RK4, step not printed) | none held |
| Channel count and rate range | the spectrum | 80 (GM1992) and 20 (nSTART) printed; rate endpoint 0.0025 text-only | calibration; GS1989 |
| Constants of Chapter 15 and Figure 15.9, 15.11 | a chapter-form build | not printed (1.12.343 section 4) | none held |
| Now Print threshold and interneuron rate for nSTART | variant only | printed in eqs 25, 26 | done (section 5.2) |
| cGMP rise and decay tau_1, tau_2 | cerebellar build | not printed (1.12.409 eq 19) | Fiala et al. 1996 Table 1 is blank for them; none held |
| Calcium and IP3 constants in 1.12.409 Table 1 | cerebellar build | blank in the text layer for k1 to k21 | render pass, or the paper's own Table 1 page |
| Grossberg and Merrill 1996 cerebellar equations | cerebellar readout | not in T3 | retrieval of the 1996 paper |

## 6. Interfaces

Each signal the circuit exchanges with another subsystem. Sign is excitatory (+), inhibitory (-) or signed. Type is driving, modulatory, gating, learning signal, reset or structural. Time scale is as printed; "unprinted" means the paper gives no unit.

| Source (subsystem) | Target (subsystem) | Signal | Sign | Type | Time scale | Locator |
| --- | --- | --- | --- | --- | --- | --- |
| CS input (S01, S06) | S_i (S11) | I_i(t) | + | driving | 0.05 units pulse | 1.12.349 eq 1; 1.12.381 eq 2 |
| US input via PPTN (S10) | z_ij and C_0 (S11) | I_US | + | learning signal | 0.05 units | 1.12.349 sec 4.2, eq 3; 1.12.343 Fig 15.11 |
| S_i (S11) | D (S10) | f_D(S_i) C_i | + | driving | trial | 1.12.349 eq 3 |
| D (S10) | C_i (S11) | f_C(D) | + | learning signal | trial | 1.12.349 eq 4 |
| D (S10) | A, orienting (S07) | D inhibits A | - | gating | unprinted | 1.12.349 sec 1, sec 24 (text only); 1.12.396 Fig 9 |
| D (S10) | N and E (S11) | f_C(D) | + | driving to transient | slow (a_E) and transient | 1.12.349 eq 9, 10 |
| A (S10) | N and E (S11) | A | + | driving to transient (nSTART) | ms | 1.12.381 eqs 25, 26 |
| N (S11) | z_ij (S11) | teaching target | + | learning signal | transient | 1.12.349 eq 8; 1.12.381 eq 24 |
| R (S11) | D (S10) | gamma_D R | + | feedback driving | ISI | 1.12.349 eq 3 (zero in Fig 9) |
| R (S11) | response, motor (S13) | output released | + | driving | ISI | 1.12.349 sec 3 (text only); 1.12.403 Fig 13B |
| S10 drive D or A to H, O (S10) | BDNF, OFC (S10) | consolidation signal | + | modulatory | s | 1.12.381 eqs 12, 27 |
| O_i (S10) | S_i (S01, S03, S06) | O_i gain on sensory excitation | + | modulatory (attention) | ms | 1.12.381 eq 2 |
| O_1 and A (S10) | P (S13, cerebellar read-out) | P = A + O_1 | + | driving, output | ms | 1.12.381 eq 28 |
| Cerebellar Purkinje sum (S11) | interpositus nucleus (S13, S14) | P(t) pause, disinhibition | - then sign flip | gating | 100 ms to 4 s | 1.12.409 eq 22, p. 3768-3769 |
| CS (S01, S06) | Purkinje cells via parallel fibres (S11) | glu, timed | + | driving | 50 ms to sustained | 1.12.409 eq 1, p. 3768 |
| climbing fibre (US) | Purkinje cells (S11) | cGMP burst | + | learning signal | tau_1, tau_2 unprinted | 1.12.409 eq 19 |
| striosomal spectrum (S11) | dopamine cells D (S10) | [G Y - Gamma_S]+ Z | - | driving, timed inhibition | about 2 s, from 100 ms after CS | 1.12.412 eq 5; Fig 5 caption |
| SNc dopamine N+ and N- (S10) | striosome weights Z (S11) | signed learning gate | + and - | learning | transient | 1.12.412 eq 13 |
| spectrum (S11) | CA3 (S14, S07) | gated output | + | driving | ms | 1.12.349 sec 21 |
| dentate-CA3 timing T (S11) | orienting system A (S07) | timed inhibition | - | gating | seconds | 1.12.373 sec 48.1; 1.12.343 p. 548 |
| spectrum (S11) | orbitofrontal categories (S10) | motivated attention | + | modulatory | adaptively timed | 1.12.343 p. 549 |
| spectral spacing (S11 homology) | grid cell spectra (S12) | structural homology, no signal | none | structural | not stated | 1.12.310 sec 10; 1.12.368 sec 8 |
| AVITEWRITE spectral component g_i (S11 form) | cerebellar R (S13) | sum h_i to WM (S08) | + | driving | per trial | 1.12.319 eqs 2 to 5 |

Two interfaces change between papers. In START the Now Print is driven by D, which is S10's drive; in nSTART it is driven by A, which is S10's amygdala. The striosome output reaches the S10 dopamine cells directly and not through S10's value stages.

## 7. Results the subsystem must reproduce

These are the figures and numbers the papers present. Each is an acceptance target for a build. The papers print no fit statistic for any START, nSTART, cerebellar or striosomal result unless stated, so the measure is qualitative where the row says so.

| Result | Printed target | Measure | Locator | Status |
| --- | --- | --- | --- | --- |
| NM timing at four ISIs | ISIs 125, 250, 500, 1000 ms (rabbit); a peak at the ISI | qualitative | 1.12.349 sec 2, Fig 1 | not fitted |
| Weber law and inverted U | output peak rises then falls with ISI (ISIs 0.125 to 1.0 units); learning curves widen with ISI | qualitative | 1.12.349 sec 12, Fig 17; 1.12.403 Fig 12Bd | not fitted |
| Two ISIs in one experiment | double peak at 0.2 and 0.7 units | qualitative | 1.12.349 sec 13, Fig 19 | not fitted |
| ISI shift | gradual and abrupt shifts 0.2 to 0.7 and back | qualitative ("qualitatively mimic") | 1.12.349 sec 14, Fig 21 | not fitted |
| Partial reinforcement | 80% and 20% give the same peak time, different level | qualitative | 1.12.349 sec 15, Fig 23 | not fitted |
| Time averaging across two CSs | composite peak between the two single-CS peaks | qualitative | 1.12.349 sec 16, Fig 24 | not fitted |
| Stability | output keeps its shape from trial 50 to 100; asymptote before trial 25 | qualitative | 1.12.349 sec 10, Fig 14 | not fitted |
| Robustness | timing peak stays under alpha_z times 1/2, 2, 5; STM and drive rates times 1/2 to 4 | qualitative | 1.12.349 sec 11, Fig 15 | the factor 4 population change is unreported |
| Secondary conditioning | output peak near CS1 time, not the US time | qualitative | 1.12.349 sec 6, Fig 13 | not fitted |
| Trace peaks (nSTART) | R peaks near 125, 250, 500, 1000 ms | qualitative | 1.12.381 Fig 8b, p. 43 | not fitted |
| nSTART at ISI 1000 ms | R peak 0.5616 at 911 ms (20 trials); 0.5393 at 949 ms (40 trials) | model output | 1.12.381 p. 47 | no data fit |
| Pontine output | P peak 1.311 at 639 ms (20 trials); 1.689 at 601 ms (40 trials) | model output | 1.12.381 p. 47 | no data fit |
| Hippocampal R after one trial | compares with McEchron and Disterhoft 1997 | "compare well", no statistic | 1.12.381 Fig 11e, f, p. 51 | not fitted |
| Trace lesions | 80% hippocampal lesion: weaker, premature CR; OFC lesion 5 and 10%: trace impairment | qualitative | 1.12.381 Fig 12, p. 52; Fig 15b, d | not fitted |
| Cerebellar spectrum span | about 4 s for sustained glutamate; about 2 s for a 50 ms pulse | qualitative, from Figs 8 and 9 | 1.12.409 sec 1, p. 3768 | not fitted |
| Cerebellar population response | broad peak to 150 ms input; slice data peak at 300 to 700 ms | qualitative | 1.12.409 Fig 10B, p. 3769 | no numerical peak time |
| CR strength against ISI | inverted U, shape of Steinmetz 1990a normalised to 86% CRs | shape only | 1.12.409 Fig 13, p. 3770 | no fit statistic |
| Double peak after alternating ISIs | peaks near 350 and 1000 ms US times | qualitative | 1.12.409 Fig 14, p. 3770 | not fitted |
| SNc responses | CS burst, timed inhibition after learning, dip at omitted reward | qualitative | 1.12.412 Figs 1 to 3, pp. 9-10 | no fit statistic |
| Higher-order SNc | no PPTN response to a later CS in the higher-order task | qualitative | 1.12.412 Fig 3A, p. 10 | not fitted |
| Motor timing, AVITEWRITE | total correlation 0.89 +/- 0.10 (variable shift), 0.80 +/- 0.12 (zero shift) | eq 14 correlation | 1.12.319 Table 1, p. 8 | the only printed fit statistic for a spectral form; a motor target, S13 |
| Grid spacing along dorsoventral axis | spacing rises as response rate falls | qualitative ("quantitatively simulate", p. 589) | 1.12.368 Fig 16.26, p. 593 | no fit statistic |

## 8. lamina status

No class in src/main/java/com/hellblazer/lamina/cortical implements START, nSTART, iSTART, the cerebellar cascade, the striosomal circuit, AVITEWRITE, or spectral spacing. A grep for "spectral", "START", "nSTART", "striosom", "dopamin", "Purkinje", "climbing", "mGluR", "time cell" and "Weber" finds no timing identifier (checked for this document; the hits for "timing" are comments in listparse, which concern LIST PARSE). No constant of section 5 is in the code, so there is nothing to compare, and no engineered constant is named as such.

The kit terms that the START equations need exist. Each is listed with its source line, checked in this pass:

| Need | Kit term | Location | Matches | Gap |
| --- | --- | --- | --- | --- |
| shunting on-centre off-surround (GM eq 1, 5) | Kernels.shuntRate | kernel/Kernels.java line 29, seven arguments | the outer form when the off-surround sum is built from terms | the off-surround sum over k is not one call [inferred] |
| rectified threshold (GM eq 2, 9) | Kernels.rectified; Rectified record | kernel/Kernels.java (javadoc "max(w - gamma, lo)"); pathway/Rectified.java line 5 | max(w - gamma, 0) | none |
| Hill signal (GM eq 6) | Kernels.hill; Hill record | kernel/Kernels.java line 66; pathway/Hill.java line 16 | u^n / (h2 + u^n) with n = 8, h2 = delta^8 | delta unprinted |
| habituative gate (GM eq 7) | Kernels.habituativeRate; Habituated record | kernel/Kernels.java line 46; pathway/Habituated.java line 12 (fields eps, lambda, mu, gate, source, signal) | eps (1 - z) - z (lambda s + mu s^2), mu = 0 | none for GM; nSTART and iSTART use the same form |
| heaviside step (BBG eq 11) | Kernels.heaviside | kernel/Kernels.java line 51 | strict H(0) = 0 | only the striosomal build |
| gated product (GM eq 11, nSTART eq 18) | HillTimesGate record with WeightedSum over z | pathway/HillTimesGate.java lines 7 and 11 (cellCoef * h(source) * Z); WeightedSum.java line 14, used at kg14/Kg14Circuit.java line 203 | f(x) y, then the sum with weights z gives sum f y z | none; Gated.java line 5 is only the two-factor record |
| outstar learning (GM eq 8 family) | OutstarLaw | pathway/OutstarLaw.java line 22; update at line 97: dM = dt a2 g (Y - M), g = hill(rectified(gate)) | the outstar form with a Hill gate | GM eq 8 gates by f(x) Y, a linear sampling gate; nSTART eq 24 has a decay term gated by g; neither matches [inferred] |
| instar learning (striosome eq 13 family) | InstarLaw | pathway/InstarLaw.java | a g(C) [(1 - W) d x - h W sum x] | not the striosome law (signed N+ and N-) |
| rate gate (BBG eq 2 family) | RateGate, GateSet | pathway/ | not read against the BBG learning law | dopamine-gated LTM law (BBG eq 2) has no kit term |

Two gaps would need a kit change, and the RDR process decides them: the dopamine-gated learning law (BBG eqs 2 and 13), and a Ca-spike state with threshold and depletion (BBG eqs 11, 12). The integrate-and-fire readout (BBG eq 14) and the quadratic IAF of the Gorchetchnikov spiking model (1.12.310 eq 9) have no kit term either. The three-factor output of GM eq 11 is covered by HillTimesGate and WeightedSum, as the table in this section shows.

The circuit is not laminar. START, nSTART, the cerebellar and striosomal populations have no layer 6, 4 or 2/3 roles, so a START build is a standalone population beside cortical.module, not an instance of LAMINART or a layer role. The kit's Layer4 and Layer6 role kernels are not used by any timing circuit [inferred from the layer lists in sections 2 and 3].

## 9. Corrections and inconsistencies

### 9.1 Corrections to the round 1 report

1. Stage 4 (f_x). The report said f_x is the sigmoid of eq 6, garbled. The print of eq 5 uses f_x of eq 2 with threshold 0.7 (Fig 9), and eq 6 is the Hill function f(x_ij). The text says the sigmoid of eq 6 is used "except in equation (8)" (p. 10), which does not fit eq 5. Papers/1.12.349.md section 9 records this as unresolved. The build takes eq 5 as written and marks f_x unresolved.
2. Stage 3 (eq 4). The report called the gated law garbled. The render gives dC_i/dt = alpha_C S_i (-C_i + beta_C (1 - C_i) f_C(D)) (papers/1.12.349.md section 3).
3. Stage 1 and parameters (gamma). The report read the Fig 9 caption gamma as 0.2 for CS feedback. The print gives gamma_A = 12 in eq 1 and leaves the bare gamma = 0.2 unidentified (papers/1.12.349.md section 4).
4. Stage 4 rate range. Confirmed as the report said, but the report's "6 ms to 2 s" time scale (section 6) does not follow from the printed rate formula under any stated unit. With the implied 1000 ms unit, 1/r runs from 0.1 unit (100 ms) at j = 1 to 7.9 units at j = 80 [inferred: arithmetic on the printed formula, not a printed value]. The FG2016 rates, in ms, give 5.9 ms to 61 ms [inferred: arithmetic on the printed formula with the unit assumed].
5. Channel count. The report cites sec 20 for the 80 channels. The print gives 80 in sec 9 (p. 16) and sec 21 (p. 24) (papers/1.12.349.md section 10).
6. Robustness. The report said Fig 15 covers a population change of four times. Fig 15 covers learning-rate and STM and drive rates; the factor-four population change is in "unreported simulations" (sec 21, p. 24) (papers/1.12.349.md section 6).
7. Time unit. The report stated 1 unit = 1000 ms as printed. The appendix implies it (trial of 2 units against 2000 ms) and the text never states it (papers/1.12.349.md section 4).
8. nSTART eq 14. The report wrote amygdala decay -2A. The print is -20A (papers/1.12.381.md eq 14, p. 66).
9. nSTART eq 15. The report wrote dF_i/dt = 0.5 (f_S - F + 0.2A). The print is 0.5 f_S(S_i)(-F_i + 0.2A) (eq 15, p. 66).
10. nSTART eq 16. The report wrote -1.5H. The print is -15H (eq 16, p. 67). The report's eq 2 leak was also read as 1.5; the print is -15 S_i (eq 2, p. 64).
11. nSTART eq 19. The report read the constant as 0.018. The page image gives 0.01 with exponent 8, so the half-saturation is 0.01^8 (papers/1.12.381.md section 9).
12. nSTART eq 24. The report wrote dz/dt = 2g - z + 2N and C5 as "rate 2 with teacher 2N and decay 1". The print is dz/dt = 2 g (-z + 2N): the decay term is multiplied by g (eq 24, p. 67).
13. nSTART time unit locator. The report gave p. 42 for the 1 to 2000 ms trial. The print is p. 41 (papers/1.12.381.md section 5).
14. AVITEWRITE eq 2. The report called it "Gaussian times decay". The print is g_i = gamma tau^2 (B - tau^2.9) (papers/1.12.319.md section 3, p. 18). The design README line 487 has the same form, so the README is right and the report's description is wrong.
15. Phrase "hundreds of milliseconds to seconds". The report attributed it to FG2016 p. 38. The phrase is in 1.12.373 section 47.1 (p. 27) and in 1.12.343 p. 540; the FG2016 extract does not carry it (papers/1.12.373.md section 10).
16. Grossberg 2012 ART review. The report and the S10 and S15 reports give 1.12.373 as a 2012 book. It is the 2013 Neural Networks review, 37:1-47 (papers/1.12.373.md section 1 and 10). The book's four T3 ids are a different work.

### 9.2 Inconsistencies within the papers

1. Rate endpoint, 1.12.349. The text (sec 4.4, p. 11) gives "from 10 (fast) to 0.0025 (slow)". The caption formula gives 0.127 at j = 80. The 0.0025 needs j near 4050. Both the text figure and 1.12.396 Appendix B4 print 0.0025 (papers/1.12.349.md section 9; papers/1.12.396.md section 4).
2. Sigmoid cross-reference, 1.12.349. "Except in equation (8)" points at the learning law; the sigmoid is eq 6 (p. 10).
3. Delta, 1.12.349. Eq 6 has delta_ij^8. The caption gives delta = 0.0, which makes f(x) a step for x > 0, not the sigmoid of Fig 9a and the text.
4. Single parameter set, 1.12.349. Sec 1 says all simulations use one set. Sec 11 and the Fig 16 caption change the STM set (p. 18).
5. Stimulus intensity, 1.12.349. The caption gives intensity 10 and I_i = 2; the paper does not say which drives eq 1.
6. Orienting constants, 1.12.349. The caption lists f_A = [A - 0.1]+; no equation uses it.
7. Fig 17 ISI list, 1.12.349. 0.5 and 0.500 are printed as two ISIs.
8. Coefficient 8 in the output, 1.12.381 eq 18. The coefficient has no definition in text, Table 2 or the caption of Fig 11d.
9. Table 2 cross-references, 1.12.381. Rows 7, 15, 16, 20 and 27 give equation numbers that point at other equations (for example row 7 "See Equation 5" for the weights in eqs 9 to 11).
10. B_Ci for B_Oi, 1.12.381 eqs 7 and 13. Printed as B_Ci; eq 12 and the prose give B_Oi; read as B_Oi [inferred].
11. Input map, 1.12.381. Table 2 gives I_1 = 1 and I_0 = 1, 2 or 4; the text defines I = 16 sigma / (1 + 3 sigma) of an unprinted intensity sigma (p. 43).
12. Cross-reference in 1.12.396. Appendix B2 says the sigmoid is used "in equation (B8)", which is the learning law; the sigmoid is B6. Appendix B1 prose names delta_A, the printed eq B1 uses gamma_A.
13. Learning law sign, 1.12.412 eq 13. The text describes LTP of Z when a dopamine burst arrives, but the equation has both N+ and N-, so Z also falls with a dip (p. 15).
14. Striosome figure, 1.12.412. Fig 5 caption gives a CS onset of 2 s, while the Fig 5 axis reads 500 ms (p. 9). Not resolved.
15. Pairings, 1.12.409. Fig 11 caption gives 30 pairings; the text (p. 3769) gives 36. ISI 500 ms agrees.
16. B_max, 1.12.409. The text gives a range 0.1 to 500 (p. 3768); the largest printed value is 360 (Figs 8 to 10).
17. Fig 9 caption, 1.12.409. A threshold of 2.585 is not in the list, which ends at 2.8579.
18. Half-maximum, 1.12.409 eqs 5 and 12. The printed constants are 20 and 0.2 with squared Ca, so the half-maximum falls at sqrt(20) and sqrt(0.2) uM, not 20 and 0.2 uM as the text says (p. 3763, p. 3764). A build must choose (papers/1.12.409.md section 9, item 1).
19. Beta band, 1.12.373 sec 32 and 38. The beta band is 4 to 20 Hz in the text, and the Berke et al. reference titled "23 to 30 Hz" lies outside it.
20. Spectral timing title, 1.12.368. The chapter cites Chapter 15 for the spectral equations and prints none of its own.
21. Spiking-model delta, 1.12.310 eq 8. The window boundaries are printed with a minus sign and read as empty intervals; the offsets suggest plus (papers/1.12.310.md section 9).
22. AVITEWRITE "GRO signal", 1.12.319 eq 6. Called GRO in the text; S in the equations. Most likely a typo for S [inferred].

### 9.3 Lamina code and catalog

1. lamina code comment, cortical/kg14/Kg14Gates.java line 7, cites "Gorchetchnikov and Grossberg 2000, eq A5". The 2007 paper (1.12.310) is a different work; the 2000 citation was not checked against the store (papers/1.12.310.md section 11).
2. Catalog, 1.12.412 (Brown, Bullock, Grossberg 1999): author and year fields empty; the title page gives the values (papers/1.12.412.md header).
3. Catalog, 1.12.343 (Grossberg 2021, chapter 15): author and year empty (papers/1.12.343.md header).
4. Catalog, 1.12.368 (Grossberg 2021, chapter 16): author line empty; the book gives the author and year (papers/1.12.368.md header).
5. Catalog, 1.12.373: catalog year 2012 is the online date; the journal year is 2013 (papers/1.12.373.md header).
6. Catalog, 1.12.381: year 2016 is the online date; the print year is 2017 (papers/1.12.381.md header).
7. Catalog, 1.12.310: catalog year 2007 for Neural Networks; the held PDF is the 2006 technical report CAS/CNS-TR-06-005 (papers/1.12.310.md header).

## 10. Open items

1. Channel count and rate range. The build needs 80 or 20 channels and a rate formula. Printed evidence supports 80 with the caption formula (GM1992) and 20 with the nSTART formula (FG2016). Grossberg and Schmajuk 1989 (not in T3) is the parameter source that GM1992 says it scaled by 1000 (papers/1.12.349.md section 8). Settling it needs that paper, or a calibration decision.
2. Time unit. The GM1992 rates imply 1000 ms per unit, and the FG2016 rates are in milliseconds. The two spectra do not share one time scale. At the fast end the GM1992 time constant is 100 ms against 5.9 ms for nSTART, a factor of about 17; at the slow end it is 7.9 s against 61 ms, a factor of about 130 [inferred: arithmetic on the printed rates, with the unit assumption]. Settling it needs GS1989, which states the unit in its own parameters.
3. Half-saturation of f(x). The GM1992 caption gives delta = 0, which cannot be the eq 6 sigmoid. The value is needed for any START fit. Settling it needs GS1989 or a calibration against Fig 1.
4. Threshold m of f_S, and the form of f_x in eq 5. Both are needed for the sensory stage. The render pass the round 1 report owed for GM1992 eqs 2, 4 and 6 and FG2016 eqs 2, 16, 20, 26 and 27 is closed by papers/1.12.349.md and papers/1.12.381.md. The f_x of eq 5 remains open, and m is printed nowhere.
5. Now Print driver. START uses D and nSTART uses A. Which one a build uses changes the teaching signal, and no paper settles it for a build that wants both. The choice follows the scope of S10.
6. Cerebellar time constants tau_1 and tau_2 of the cGMP burst, and the Table 1 values for k1 to k21, which the text layer leaves blank. A render pass of 1.12.409 Table 1 would settle the second; the first is not printed in the paper.
7. Grossberg and Merrill 1996 (cerebellar START readout, its Fig 16a) is not in T3. It is needed for the cerebellar readout interface to S13 and for any cerebellar constant.
8. MacDonald et al. 2011 (time cell onset and spread), cited by 1.12.343, 1.12.381 and 1.12.373 for the Weber property in recorded cells. It is the only source for a numerical time-cell target. Not in T3.
9. Gibbon 1977 (scalar timing) and Smith 1968 (eyeblink CS-US data, Fig 1 of GM1992). Both are cited for the Weber fraction and the data; neither is in T3, and the Weber fraction is not printed in any held paper.
10. Grossberg and Paine 2000 (AVITEWRITE base model, 1.12.319 section 8). It settles whether eq 2 is a START form; the extract says the 1992 paper cannot settle it alone. Not in T3.
11. Chapter 15 numbers. The chapter prints no numeric parameter, and its gate and learning constants C, D and E stay unprinted (1.12.343 section 4). It cannot settle any constant.
12. Chapter 16 and Spectral Spacing parameters: the habituation rate, the mapping from mu_m to the response-rate list, and the constants A, B, C, gamma, eta_m, lambda and mu_m of Figure 16.25 (1.12.368 section 4). Settling these needs Grossberg and Pilly (in press), which is not held.
13. Integration step and initial conditions for every START, nSTART and cerebellar run. No held paper prints them for the Fig 9 set; nSTART uses RK4 with a step not printed (1.12.381 section 5).
14. The orienting D to A gate. No equation in any START paper contains A (papers/1.12.396.md section 9, item 3). The gate's form is a build decision that no paper settles.
15. The striosomal Fig 5 time axis (section 9.2, item 14). A render of Fig 5 of 1.12.412 would settle it.
