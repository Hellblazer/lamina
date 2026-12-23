# Grossberg, Hwang & Mingolla (2002), segment 3 of 3: PDF pp. 33 to 46

## Scope

PDF pages 33 to 46 (14 pages). Printed page numbers match PDF page numbers 33 to 42; PDF pages 43 to 46 are references. The segment holds the end of the Discussion (the heading of Section 4 falls before p. 33), Section 5 Conclusion, the Appendix "Equations and Parameters" (pp. 35 to 40), the Parameters block (p. 41), and the reference list (pp. 42 to 46).

The Discussion end sets out what the model is said to explain without simulation: fixation versus scanning induction (Stromeyer and Dawson 1978), extinction by achromatic viewing (Skowbo et al. 1974; Savoy 1984), the duration-not-number acquisition effect (Skowbo and White 1983), the logarithmic time course of establishment (Riggs et al. 1974), perceptual-organization dependence (Jenkins and Ross 1977; Meyer and Phillips 1980; Uhlark et al. 1977; Meyer and Dougherty 1987), and the Broerse and O'Shea (1995) and Broerse et al. (1999) edge-and-spread color account, with Watanabe (1995) on occluded stripes. The Appendix gives the full equations and parameter values for the circuit that Sections 2 and 3 describe in words: retina/LGN shunting cells with habituative transmitter gates, BCS cells set to four constants, the corticogeniculate feedback pathway, monocular and binocular FCS with signal functions f and g, and the binocular FIDO with boundary-gated diffusion.

## Section headings as printed

- Discussion, continuing from p. 32 (heading not on these pages). Pp. 33 to 34.
- 5 Conclusion, p. 34.
- APPENDIX: Equations and Parameters, p. 35. Subsections: Retina and LGN cells (Figure 2, Stage I), p. 35; Monocular transmitter habituation (Figure 2, Pathway 1), p. 36; BCS cells (Figure 2, Stage IV), p. 37; Corticogeniculate feedback pathway (Figure 2, Pathway 2), p. 37; Binocular summation, p. 38; Binocular transmitter habituation, p. 39; Cortical bottom-up FCS pathway (Figure 2, Pathway 5), p. 39; Binocular FIDO and binocular boundary, p. 39.
- Parameters, p. 41.
- References, pp. 42 to 46.

## Content by section

Discussion (pp. 33 to 34). The text gives four uses of the model beyond the simulated cases. The first is the scanning and fixation contrast: scanning is said to adapt pathways equally on average, and fixation adapts only the pathways whose receptive fields sit inside the colored stripes, which accounts for the retinotopic selectivity of Stromeyer and Dawson (1978). The second is extinction: achromatic gratings drive magenta and green LGN cells equally, so earlier imbalance disappears (Skowbo et al. 1974), and a binocular achromatic grating does not clear the other eye's imbalance (Savoy 1984). The third is duration versus number: the unit of learning is the duration of the induction stimulus, during which transmitter depletes and recovers and the slow weight learns (Skowbo and White 1983). The fourth is the time course of establishment: weight change is fast at first and then decelerates, which the text ties to the roughly linear growth against log adaptation time in Riggs et al. (1974). The page 34 paragraphs cover perceptual organization. Jenkins and Ross (1977), Meyer and Phillips (1980) and Uhlark et al. (1977) found the ME only for one organization of reversible vertical and horizontal gratings; Meyer and Dougherty (1987) attribute this to FACADE-type filling-in stopped by the boundary contour. Broerse and O'Shea (1995) and Broerse et al. (1999) make the same filling-in conjecture with edge colors and spread colors. Watanabe (1995) found the ME inside the visible parts of partly occluded stripes only, which the text reads as consistent with FACADE figure-ground completion (Grossberg 1994, 1997).

Conclusion (p. 34). The article claims to extend FACADE theory to the ME, particularly the interocular properties. It states the mechanism as the topographic mapping between boundary and surface representations that compensates for displacement caused by binocular fusion and allelotropia.

Appendix (pp. 35 to 40). The appendix states the numerical method: a one-dimensional array of 300 units, Euler integration with step 0.2, and C code with a GNU compiler on Linux (p. 35). Stage I (Eqs 1 to 12) defines achromatic, magenta and green inputs per eye, with the achromatic input feeding the chromatic inputs at fraction rho (Eqs 2, 3, 7). Gratings are one black and two colored stripes of amplitude 10.0 (Eqs 5 and 6). Retina/LGN cells are shunting on-center off-surround cells with Gaussian kernels, solved at equilibrium (Eqs 8 to 11), and half-wave rectified (Eq 12). Pathway 1 (Eqs 13, 14) is the transmitter habituation gate that gives gated output T_i = S_i t_i. BCS cells (Eq 15, p. 37) are assigned one of four constants at edge positions, labeled by ocularity and orientation (45 and 135 degrees); the text says the other cases are "similarly derived" from Eq 15. Pathway 2 (Eq 16) is the corticogeniculate weight, learning only when BCS input A_j and transmitter output T_i are both active. Eq 17 is the feedback gating of LGN output, summed over ocularity, orientation and BCS position. Stage III opponent processing (Eq 18) and Pathway 5 (Eq 19) lead to binocular summation (Eqs 20 to 23) with signal functions f (Eq 21) and g (Eq 22). Binocular transmitter habituation (Eqs 24, 25) and opponent output (Eq 26) follow. Pathway 5 learning is Eq 27 (p. 39). Stage VI (Eqs 28 to 33, pp. 39 to 40) is the binocular boundary (learned by Eq 29 from sharpened FCS signal o_i of Eq 30), boundary-gated permeability P_ki (Eq 28), diffusive filling-in with nearest neighbors N_i = {i-1, i+1} (Eqs 31, 32), and opponent output (Eq 33).

Parameters (p. 41). The printed block gives every constant that appears in Eqs 1 to 33 with a value, plus the two symbol ambiguities noted below. On p. 14 the four BCS constants were chosen within 0 to 1, subject to the ordering constraints B_B > B_M, M_M > M_B, B_B > M_B and M_M > B_M, and searched to fit the experimental data; all other parameter values were fixed across cases. The pages of this segment do not say how the other constants were set.

References (pp. 42 to 46). A bibliography. Confirmed from the page images: no equations, tables or parameters.

## Architecture and mechanisms

Retina/LGN cells, Stage I (p. 35 to 36): three input types per eye, shunting on-center off-surround (Eqs 8 to 11), half-wave rectification (Eq 12).

Monocular transmitter gate, Pathway 1 (p. 36): transmitter t_i with depletion rate mu1 S_i and recovery rate eta1 (Eq 13); output T_i = S_i t_i (Eq 14). The achromatic cells have mu1 = 0.05, the chromatic cells mu1 = 1.0 (p. 41).

BCS cells, Stage IV (p. 37): four constants B_B, B_M, M_M, M_B at stimulus edges (Eq 15), tuned to orientation (45 and 135 degrees) and ocularity.

Corticogeniculate feedback, Pathway 2 (p. 37): multiplicative gate on LGN output (Eq 17), weights z learned by Eq 16.

Opponent color, Pathway 3 (p. 38): R^(m|g) = [r^(m|g) - r^(g|m)]+ (Eq 18).

Binocular summation, Stage V (pp. 38 to 39): binocular FCS membrane equation with excitatory f and inhibitory g applied to the left and right monocular signals (Eq 20).

Binocular transmitter, p. 39: a second gate on the binocular FCS, which the text calls non-critical and included "to maintain symmetry" (Eqs 24 to 26).

Cortical bottom-up FCS, Pathway 5 (p. 39): weight Z_i learned by Eq 27, with three different gamma2 values for same-color, achromatic-to-chromatic and different-color association (p. 41).

Boundary, Pathway 4 (p. 40): B_ji learned from sharpened binocular FCS o_i (Eqs 29, 30). Eq 30 uses an exponent n = 50.0 and threshold Omega.

Binocular FIDO, Stage VI (p. 40): permeability P_ki falls as boundary signals rise (Eq 28), nearest-neighbor filling-in (Eqs 31, 32), opponent output (Eq 33).

## Equations

Every numbered equation on these pages (Eqs 1 to 33, pp. 35 to 40). Transcribed from the 200 dpi page images. Parameter equations are not numbered.

| Label as printed | What it defines | Equation as printed | Variables | PDF page |
|---|---|---|---|---|
| (1) | Achromatic input | I^a_i = a_i | a_i | 35 |
| (2) | Magenta input | I^m_i = m_i + rho a_i | m_i, a_i, rho | 35 |
| (3) | Green input | I^g_i = g_i + rho a_i | g_i, a_i, rho | 35 |
| (4) | Shorthand for (2) and (3) | I^(m\|g)_i = (m_i \| g_i) + rho a_i | m, g, rho | 35 |
| (5) | Magenta grating | I^m_i = 10.0 if 75 <= i < 125 or 175 <= i < 225; 0.0 otherwise | i | 35 |
| (6) | Homogeneous magenta field | I^m_i = 10.0 if 75 <= i < 225; 0.0 otherwise | i | 35 |
| (7) | Chromatic input, left eye | I^(l)(m\|g)_i = (m^l_i \| g^l_i) + rho a^l_i | eye l, rho | 35 |
| (8) | Retina/LGN membrane | ds_i/dt = -A1 s_i + (B1 - s_i) sum_k I_k C1ki - (s_i + D1) sum_k I_k E1ki | s_i, I_k, A1, B1, D1, C1ki, E1ki | 36 |
| (9) | Excitatory kernel | C1ki = C1 exp[-(1/theta1^2)(k-i)^2 log2] | C1, theta1 | 36 |
| (10) | Inhibitory kernel | E1ki = E1 exp[-(1/lambda1^2)(k-i)^2 log2] | E1, lambda1 | 36 |
| (11) | Equilibrium of (8) | s_i = sum_k (B1 C1ki - D1 E1ki) I_k / (A1 + sum_k (C1ki + E1ki) I_k) | as (8) | 36 |
| (12) | Half-wave rectification | S_i = [s_i]+ | s_i | 36 |
| (13) | Transmitter habituation | dt_i/dt = eta1 [L1 - (1 + mu1 S_i) t_i] | t_i, eta1, L1, mu1, S_i | 36 |
| (14) | Transmitter-gated output | T_i = S_i t_i | S_i, t_i | 36 |
| (15) | BCS activity at edges, binocular gratings | A_j = B_B for j in {75, 125, 175, 225}; 0.0 otherwise | A_j, B_B | 37 |
| (16) | Corticogeniculate weight | dz_ji/dt = gamma1 A_j T_i (-z_ji + kappa1 T_i) | z_ji, gamma1, kappa1, A_j, T_i | 37 |
| (17) | Feedback-gated LGN output | r_i = sum_o sum_d sum_j A^od_j z^odec_ji T^ec_i | r_i, A, z, T | 37 |
| (18) | Opponent monocular color | R^(m\|g)_i = [r^(m\|g)_i - r^(g\|m)_i]+ | r_i | 38 |
| (19) | Pathway 5 signal | y_i = R_i Z_i | R_i, Z_i | 38 |
| (20) | Binocular summation membrane | ds^b_i/dt = -A2 s^b_i + (B2 - s^b_i) sum_k C2ki [f(y^l_k) + f(y^r_k)] - (s^b_i + D2) sum_k E2ki [g(y^l_k) + g(y^r_k)] | s^b_i, A2, B2, D2, C2ki, E2ki, y^l, y^r | 38 |
| (21) | Excitatory signal function | f(x) = [x - Gamma]+^2 / (alpha^2 + [x - Gamma]+^2) | x, alpha, Gamma | 38 |
| (22) | Inhibitory signal function | g(x) = [x - Gamma]+ / (alpha + [x - Gamma]+) | x, alpha, Gamma | 38 |
| (23) | Binocular FCS rectification | S^b_i = [s^b_i]+ | s^b_i | 39 |
| (24) | Binocular transmitter | dt^b_i/dt = eta2 [L2 - (1 + mu2 S^b_i) t^b_i] | t^b_i, eta2, L2, mu2, S^b_i | 39 |
| (25) | Binocular gated output | T^b_i = S^b_i t^b_i | S^b_i, t^b_i | 39 |
| (26) | Opponent binocular output | O^b,(m\|g)_i = [T^b,(m\|g)_i - T^b,(g\|m)_i]+ | T^b_i | 39 |
| (27) | Pathway 5 learning | dZ_i/dt = gamma2 R_i O^b_i (-Z_i + kappa2 O^b_i) | Z_i, R_i, O^b_i, gamma2, kappa2 | 39 |
| (28) | Boundary-gated permeability | P_ki = delta / (beta + nu sum_o sum_d sum_j A^od_j (B^od_jk + B^od_ji)) | P_ki, A, B, delta, beta, nu | 40 |
| (29) | Binocular boundary learning | dB_ji/dt = gamma3 A_j o^b_i (-B_ji + kappa3 o^b_i) | B_ji, A_j, o^b_i, gamma3, kappa3 | 40 |
| (30) | Sharpened boundary signal | o^b_i = [ (O^b_i)^n / ( omega^n + sum_k (C3ki O_k)^n ) - Omega ]+ | O^b_i, n, omega, C3ki, O_k, Omega | 40 |
| (31) | Nonlinear diffusive filling-in | dx_i/dt = -x_i + sum_{k in N_i} (x_k - x_i) P_ki + O^b_i | x_i, P_ki, O^b_i | 40 |
| (32) | Neighborhood | N_i = {i-1, i+1} | i | 40 |
| (33) | Opponent FIDO output | X^(m\|g)_i = [x^(m\|g)_i - x^(g\|m)_i]+ | x_i | 40 |

Note on Eqs 9 and 10: the kernels carry log 2 in the exponent as printed, with Gaussian width theta1 or lambda1. Eq 20 and Eq 22 are as printed; the text after Eq 22 (p. 39) reads "where Gamma and alpha are constants".

Eq 24 prints L_2. The parameter block (p. 41) gives a value only for L_1 (1.0), and the printed pages do not say whether L_2 is meant to be the same constant.

## Parameters

Printed on p. 41 and in the text on pp. 35 to 40. Symbol, value, page, use.

Retina/LGN (Eqs 5 to 11): N = 300 (p. 35, 41), rho = 0.5, A1 = 1.0, B1 = 9.0, C1 = 4.0, D1 = 5.0, E1 = 0.4, theta1 = 1.0, lambda1 = 8.0 (p. 41). Used in Eqs 2, 3, 7, 8 to 11.

Monocular transmitter (Eq 13): eta1 = 0.5, L1 = 1.0, mu1 = 1.0 for chromatic cells, mu1 = 0.05 for achromatic cells (p. 41).

BCS (Eq 15): B_B = 0.30, M_M = 0.44, B_M = 0.23, M_B = 0.21 (p. 41).

Corticogeniculate (Eq 16): gamma1 = 0.1, kappa1 = 1.0 (p. 41).

Binocular summation (Eqs 20 to 22): A2 = 10.0, B2 = 5.0, C2 = 4.0, D2 = 1.0, E2 = 0.4, theta2 = 1.0, lambda2 = 8.0, alpha = 3.0, Gamma = 0.0 (p. 41).

Binocular transmitter (Eq 24): eta2 = 0.1, L = 1.0 (printed L_1 in the block; L_2 in the equation), mu2 = 0.1 (p. 41).

Bottom-up FCS (Eq 27): kappa2 = 0.5; gamma2 = 0.2 for same-color association, 0.002 for achromatic-to-chromatic, 0.0005 for different-color association (p. 41).

Binocular FIDO and boundary (Eqs 28 to 30): delta = 1000.0, beta = 0.01, nu = 30.0, gamma3 = 1.0, kappa3 = 10.0, omega = 0.70, C3 = 1.0, theta3 = 20.0, n = 50.0, Omega = 0.24 (p. 41). No beta3 is printed on these pages.

Stated in the text on these pages, not in the block: Euler step 0.2 and array size 300 (p. 35); grating amplitude 10.0 (Eqs 5, 6, p. 35); initial corticogeniculate weights z = 0.0001 (p. 37); initial bottom-up FCS weights Z = 0.03 (p. 39); initial boundary strengths B_ji = 0.00001 with 50 iterations of integration (p. 40).

Counts: 45 values in the block (pp. 41), 6 stated values in the text (pp. 35 to 40). Total 51 parameter entries, with the two mu1 values and the three gamma2 values counted separately.

## Figures and tables

No figures or tables on pp. 33 to 46. The Parameters block (p. 41) is the only table-like layout and is transcribed above.

## Simulations

None on these pages. The Appendix gives the discretization and equations for the simulations reported in Section 3 (outside this segment).

## Claims, predictions, limits

Claims on these pages (pp. 33 to 34): the four non-simulated properties listed above are explained by the model; the model is one in which the main concepts were not derived to fit ME data, and FACADE predicts parallel boundary and surface streams. The Conclusion (p. 34) claims the interocular properties of the ME arise from mechanisms that map boundary and surface representations topographically, compensating for binocular fusion and allelotropia.

Limits stated on these pages: the scanning and fixation accounts are not simulated (p. 33); the Discussion says the simulations of the habituative process under other presentation conditions are "not reported here" (p. 33).

## Relations

Built on, as cited on these pages: Dresp and Grossberg (1997, 1999); Elder and Zucker (1998); Lamme et al. (1999); Rogers-Ramachandran and Ramachandran (1998) (parallel boundary and surface streams); Stromeyer and Dawson (1978); Skowbo et al. (1974); Savoy (1984); Skowbo and White (1983); Riggs et al. (1974); Jenkins and Ross (1977); Meyer and Phillips (1980); Uhlark et al. (1977); Meyer and Dougherty (1987); Broerse and O'Shea (1995); Broerse et al. (1999); Watanabe (1995); Grossberg (1994, 1997).

The appendix pages (35 to 40) cite no work. The references behind its model elements are all cited in Section 2, not on these pages: Abbott et al. (1997) and Carpenter and Grossberg (1981) for transmitter gating; Przybyszewski et al. (2000), Sillito et al. (1994) and Murphy et al. (1999) for the feedback gate; Hubel and Wiesel (1962), Pettigrew et al. (1968) and Kato et al. (1981) for the BCS ocularity cells. Savoy (1987) is cited for the isoluminant assumption on p. 29 (outside this segment).

The Conclusion contrasts nothing new beyond the Discussion.

Contrasted with, on these pages: Bedford's accounts are not discussed here; the Discussion's Meyer and Dougherty (1987) account is cited as a filling-in account of the same type as FACADE.

## Forward and backward references

Eq 9 and Eq 10 kernels: the Gaussian width parameters theta and lambda are defined in the Appendix on p. 36; the same kernel form is reused for Eq 20 (binocular kernels, p. 38, "defined in the same manner as in Equation (9) and (10)") and Eq 30 (C3ki, p. 40).

Eq 15 (BCS constants): the constants B_B, B_M, M_M, M_B are defined in Section 2.2 and searched in Section 3 (p. 14); this segment gives their values.

Eq 17 (feedback gating r_i) uses A_j and z^odec_ji defined in Eqs 15 and 16; Eq 16 is the learning law for z.

Eq 19 (y_i = R_i Z_i) uses R_i from Eq 18 and Z_i from Eq 27.

Eq 20 uses f and g from Eqs 21, 22 on the monocular signals y^l and y^r from Eq 19 (both eyes).

Eq 28 uses A^od_j from Eq 15 and the binocular boundary B^od from Eq 29.

Eq 30 uses O^b_i and O_k, the binocular FCS activity; the text (p. 40) says o^b_i sharpens O^b_i. O^b_i is the opponent output of Eq 26 (p. 39).

Later parts: the Discussion and Conclusion on these pages depend on the circuit only through the simulated and described results of Sections 3 and 4.

## Page log

page_view: p. 33 — Discussion, continued: scanning and fixation, extinction (Skowbo et al. 1974; Savoy 1984), duration versus number (Skowbo and White 1983), time course (Riggs et al. 1974). Text only; no figure or equation.
page_view: p. 34 — Discussion, continued: perceptual organization (Jenkins and Ross 1977; Meyer and Phillips 1980; Uhlark et al. 1977; Meyer and Dougherty 1987), Broerse and O'Shea (1995), Broerse et al. (1999), Watanabe (1995); Section 5 Conclusion. Text only.
page_view: p. 35 — Appendix opening: 300 units, Euler step 0.2, C on Linux; Eqs 1 to 7 (inputs, grating and field definitions with amplitude 10.0).
page_view: p. 36 — Eqs 8 to 14 (retina/LGN membrane, kernels with log 2, equilibrium, rectification, transmitter habituation and gated output).
page_view: p. 37 — BCS cells text; Eq 15 (BCS edge activity); Corticogeniculate text; Eqs 16 and 17.
page_view: p. 38 — Eqs 18 to 22 (opponent color, binocular summation membrane, signal functions f and g).
page_view: p. 39 — Eqs 23 to 27 (binocular rectification, binocular transmitter with L_2 printed, opponent output, Pathway 5 learning). Text "where Gamma and alpha are constants".
page_view: p. 40 — Eqs 28 to 33 (permeability, boundary learning, sharpened boundary with exponent n and threshold Omega, filling-in, neighbors, opponent FIDO output).
page_view: p. 41 — Parameters block: values as in the Parameters section above; n = 50.0; no beta3; L_1 = 1.0 for eta2.
page_view: p. 42 — References A to Harris (1980). Bibliography only.
page_view: p. 43 — References Grieve and Sillito (1995) to Harris (1980) and Grossberg (1968) to Grossberg and Todorovic (1988). Bibliography only.
page_view: p. 44 — References Hay et al. (1963) to Meyer and Dougherty (1987). Bibliography only.
page_view: p. 45 — References Meyer and Phillips (1980) to Sillito et al. (1994). Bibliography only.
page_view: p. 46 — References Skowbo et al. (1974) to White et al. (1978). Bibliography only.

Bibliography pages: 42 to 46 (confirmed from the page images; no equations, tables or parameters).

## Index quality

The text layer is clean for the equations on pp. 35 to 40 once checked against the page images. The L_1/L_2 mismatch of Eq 24 is in the printed document, not an extraction error. The orientation degree symbol is damaged in the text layer and was read from the images (p. 37).

## Uncertain

Eq 24: L_2 in the printed equation; the block gives L_1 = 1.0 for eta2. The text does not say which is meant. This is the one item a port must settle by choice.

Whether the remaining block constants were fitted or chosen: nothing on these pages says so.

## Segment check

Counted: 33 numbered equations (Eqs 1 to 33, pp. 35 to 40), 8 printed section subheadings in the Appendix plus the Discussion, Conclusion, Parameters and References headings, one parameter block (p. 41), and no figures or tables on pp. 33 to 46. The note has a row for each of the 33 equations and for each heading.

Checked against the page images (pp. 35, 36, 40, 41): Eqs 1 to 14 and 28 to 33 (20 equation rows, every term, sign and range), and the parameter values of the p. 41 block, all 45 of them (N, rho, A1, B1, C1, D1, E1, theta1, lambda1, eta1, L1, mu1 chromatic and achromatic, B_B, M_M, B_M, M_B, gamma1, kappa1, A2, B2, C2, D2, E2, alpha, Gamma, eta2, mu2, kappa2, delta, beta, nu, gamma3, kappa3, omega, C3, theta3, n, Omega). Pages 37 to 39 were rendered in the second check and agree with the table.

Added: nothing. Corrected in the second check: the placement of Abbott et al. (1997) and Carpenter and Grossberg (1981) in the appendix references, and the p. 14 statement on parameter sources. No equation row differed from the page image. The Eq 24 L_2 versus L_1 point stands as recorded above.

Page log: lines present for every page from 33 to 46. Pages 33 and 34 were logged as text only, and that matches the text layer. No page was missing.
