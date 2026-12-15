# S01 front end

Level 2 document for subsystem S01 of the modular cortical stack. Built from the ten paper extracts that the S01 list names (`papers/1.12.278.md`, `1.12.301.md`, `1.12.306.md`, `1.12.337.md`, `1.12.354.md`, `1.12.373.md`, `1.12.383.md`, `1.12.469.md`, `1.12.472.md`, `1.12.487.md`), the round 1 S01 report (`spec-r1-S01-front-end-2026-12-15`, parts 1 to 3), the round 2 cross-subsystem notes where they touch S01, and the lamina code at the lines named in section 8. All ten extracts were read whole. Where an extract and the round 1 report disagree, the extract is taken and the change is recorded in section 9.

## 1. Scope

S01 computes the signal that the boundary and surface stages read from a luminance image. It covers photoreceptor gain control, horizontal-cell feedback through gap junctions, multi-scale on-centre off-surround contrast, the large-scale luminance channel, the pooled contrast signal M that S03 anchors, and the lateral geniculate nucleus (LGN) relay with its feedback. The stages discount the illuminant and normalise contrast. The ON and OFF channels are separate in the Gove et al. 1995 and Grossberg and Todorovic 1988 models. The Hong and Grossberg 2004 model keeps only the ON channel.

The boundary with S02 falls where LGN signals enter the oriented simple cells: 1.12.472 eqs 14 and 15, 1.12.354 eqs 8 and 9, 1.12.469 A11. The boundary with S03 falls at two points. The LGN ON and OFF signals are the filling-in input (1.12.472 eqs 51, 55, 56; 1.12.383 A38). The pooled contrast signal M (1.12.306 A18) is the interface: S01 stops at M and S03 takes it. Anchoring (1.12.306 A19 to A31) belongs to S03, because lamina composes it on the filled-in surface (section 10, item 4).

The layer 6 signal that gates LGN in the LAMINART models comes from S14, and the endstopped feedback that gates LGN in the Gove model comes from the Competition 1 stage of S02. S01 consumes both.

## 2. Model lineage

The table lists the papers in publication order, each with the stages it adds. The catalog year is given where it differs from the document.

| Order | Tumbler | Paper | What it adds to S01 | Later model that replaces or absorbs it |
| --- | --- | --- | --- | --- |
| 1 | 1.12.278 | Grossberg 1976, Biol. Cybern. 23, 121-134 | Shunting normalisation of the input (eqs 1 and 2, p. 122) and the additive threshold-linear stage C (eqs 11 and 12, pp. 127-128). No retinal equation is printed. | None in the front end. The instar and normalisation forms are the S15 subject. |
| 2 | 1.12.337 | Grossberg 1987, Percept. Psychophys. 41, 87-116 | LGN wavelength-sensitive inputs pooled into the boundary and feature-contour streams (sec. 23, p. 105). Discounted colour edges as the feature-contour input (sec. 5, p. 90). No equations, and no photoreceptor or horizontal-cell stage in the extract. | No equation in the held set is traced to it [inferred]. |
| 3 | 1.12.469 | Grossberg and Todorovic 1988, Percept. Psychophys. 43, 241-277 | Level 2 on-cells and off-cells as shunting centre-surround with log2 power-law kernels (A4, A5). Discounting shown in Fig. 10 (p. 251). | 1.12.383 generalises its boundary-gated diffusion (sec. 4.4, p. 30). In lamina the gate is replaced by the Fang and Grossberg 2009 form (S03). |
| 4 | 1.12.487 | Grossberg 1994, Percept. Psychophys. 55, 48-120 | Monocular preprocessing stage MP, "compared with LGN data" (Fig. 11 caption, p. 64). Illuminant discounting placed in MP (Fig. 28 caption, p. 87). No equations. | None in the held set. |
| 5 | 1.12.472 | Gove, Grossberg and Mingolla 1995, Vis. Neurosci. 12, 1027-1052 | ON and OFF shunting retina with Gaussian kernels (eqs 1 to 7). LGN ON and OFF relay with corticogeniculate feedback (eqs 8 to 13). The only printed relay with feedback in the held set. | None in the held set. |
| 6 | 1.12.354 | Raizada and Grossberg 2001, Vis. Cognit. (LAMINART) | Linear difference-of-Gaussians retina (eqs 1 to 3) and an LGN ON and OFF population with layer 6 gain (eqs 4 to 7, pp. 20-21). | 1.12.301 prints no equations and cites this paper for the layer 6 to layer 4 path. |
| 7 | 1.12.306 | Hong and Grossberg 2004, Neural Netw. 17, 787-808 | Photoreceptor gain (A1 to A3), horizontal-cell gap-junction feedback (A4 to A8), two-scale on-centre off-surround contrast (A9 to A18), BHLAW anchoring (A19 to A31). ON contrast is kept and may go negative (sec. 2.2, p. 790). No OFF channel and no LGN stage. | The paper says it simplifies a more complete model (intro, p. 788), which is 1.12.383. |
| 8 | 1.12.383 | Grossberg and Hong, technical report CAS/CNS TR-2003-16 (submitted October 2004, revised May 2005); catalog year 2006, Spatial Vision | The 2004 front end with changed constants (Table 2, p. 31). Retina and LGN lumped (sec. 2.2, p. 14; A9 to A24). Long-range filling-in (A38 to A44) and BHCAW anchoring (A45 to A53). | The 2006 print is not held. The simulations use a step H (A53, p. 42) in place of the leaky H (A47 to A49). |
| 9 | 1.12.373 | Grossberg 2013, Neural Netw. 37, 1-47 | Words only. LGN supplies layer 4 by a direct route and by a route through layer 6, together normalising contrast (sec. 22.1, p. 15; Fig. 5a, p. 14). | Not applicable. |
| 10 | 1.12.301 | Grossberg 2021, Front. Syst. Neurosci. 15:650263 | Verbal account. LGN drives layers 4 and 6. The layer 6 to layer 4 path is modulatory (sec. 4.3). Top-down V1-to-LGN priming, layer not printed (sec. 4.2). No equations. | Not applicable. |

The order of publication and the order of dependence differ. Hong and Grossberg 2004 is the simpler model, and the technical report from 2004 and 2005 is the fuller one that it simplifies.

## 3. Circuit

The front end is a chain of stages before cortex in the retina-LGN models, and a chain of stages in the lightness model that run from photoreceptor to the pool M, which S03 takes as its input. The table lists each population with the paper's symbol, its drive, its output and the equation that defines it.

| Population | Symbol | Drive | Output | Source |
| --- | --- | --- | --- | --- |
| Photoreceptor outer segment | z, s | image I, spatial mean Ibar | s to inner segment | 1.12.306 A1 to A3 |
| Photoreceptor inner segment | S | s, HC feedback H | S to HC network and contrast stage | 1.12.306 A4 |
| Horizontal-cell syncytium | h, H, P | S (driving), neighbours through P | H feeds back on S through A4 | 1.12.306 A5 to A8 |
| ON contrast, small and medium scale | X^s, X^m | centre C = W_E S, surround E | pool M | 1.12.306 A9 to A16 |
| Luminance | L | S | pool M | 1.12.306 A17 |
| Pool, output to S03 | M | X^s, X^m, L, tonic biases | S03 anchoring stage (interface) | 1.12.306 A18 |
| Retinal ON and OFF cells | x+, x- | image through C and S kernels | r+, r- through T | 1.12.472 eqs 1, 2, 5, 6, 7 |
| LGN ON and OFF relay | r+, r- | T(x+), E, M | simple cells (S02), filling-in (S03) | 1.12.472 eqs 8, 9, 12, 13 |
| Endstopped feedback | E | sum over orientation of Competition 1 output w, less W | gated excitation of relay | 1.12.472 eq 10 |
| LGN interneuron | M | sum over orientation of w, less W | inhibition of relay | 1.12.472 eq 11 |
| Retinal ON and OFF cells (LAMINART) | u+, u- | image through Gaussian G | [u]+ to LGN | 1.12.354 eqs 1 to 3 |
| LGN ON and OFF (LAMINART) | v+, v- | [u]+, A, B | simple cells R and L (S02) | 1.12.354 eqs 4, 5 |
| Layer 6 gain on LGN | A, B | layer 6 x (S14) | LGN, as (1 + A) and B | 1.12.354 eqs 6, 7 |
| Level 2 on-cells and off-cells | x, xbar | image through C and E | Level 3 (S02) and syncytium (S03) | 1.12.469 A1 to A10 |
| Input normalisation (1976) | x_1i | I_i and the total of other inputs | K_ij, S* (stage C) | 1.12.278 eqs 1, 2, 11, 12 |

No front-end population is laminar, except that the layer 6 gain of 1.12.354 is the output of V1 layer 6 (S14). The endstopped feedback of 1.12.472 is taken from the Competition 1 stage and the paper assigns it no layer. The paper mentions layer 6 only as background anatomy (p. 1031).

## 4. Equations of record

### 4.1 Recommendation

The recommended forms are these [inferred]. The front-end stages, photoreceptor gain (A1 to A3), horizontal-cell feedback (A4 to A8), contrast (A9 to A16), luminance (A17) and pool (A18), build from Hong and Grossberg 2004, because it prints every equation of that pipeline, its constants are checked against the page render (1.12.306 section 4, Table 1), and lamina already builds it. The anchoring equations (A19 to A31) are S03's. The LGN relay builds from Gove et al. 1995 eqs 8 to 13, because it is the only printed relay with a bottom-up gate on its feedback. The LAMINART path keeps Raizada and Grossberg 2001 eqs 1 to 7 for its own LGN. The two feedback forms are not merged by any held paper, so the spec has to choose one per path.

The retina is a real choice. Hong and Grossberg 2004 has photoreceptor gain and horizontal-cell feedback, no OFF channel, and lets ON contrast go negative (sec. 2.2, p. 790). Gove et al. 1995 has an ON and OFF channel and no gain control or horizontal cells (eqs 1 to 7, pp. 1046-1047). Raizada and Grossberg 2001 has a linear difference-of-Gaussians retina (eqs 1 to 3, p. 20). No held paper maps one retina onto another.

### 4.2 Hong and Grossberg 2004 (1.12.306), recommended stages

Transcriptions follow the extract. Each equation was checked on the page render unless the extract marks otherwise.

| Eq | Printed form | Locator |
| --- | --- | --- |
| A1 | s_ij = I_ij z_ij | p. 801 |
| A2 | dz_ij/dt = (B_z - z_ij) - z_ij (C_I I_ij + C_Ibar Ibar); Ibar a spatial average of all inputs | p. 801 |
| A3 | s_ij = B_z I_ij / (1 + C_I I_ij + C_Ibar Ibar) | p. 801 |
| A4 | S_ij = s_ij / (B_h exp(H_ij) (B_s - s_ij) + 1); general form with f(H) in place of B_h exp(H) | p. 801 |
| A5 | H_ij = a_H h_ij^2 / (b_H^2 + h_ij^2) | p. 801 |
| A6 | dh_ij/dt = -h_ij + sum over N^H_ij of P_pqij (h_pq - h_ij) + S_ij | p. 802 |
| A7 | P_pqij = 1 - 1 / (1 + exp[-(abs(S_ij - S_pq) - beta_p) / lambda_p]) | p. 802 |
| A8 | N^H_ij = {(p,q) not equal (i,j): distance at most eps_H} | p. 803 |
| A9 | dX_ij/dt = -A X_ij + (B - X_ij) C_ij - (X_ij + D) E_ij | p. 803 |
| A10 | C_ij = W_E S_ij | p. 803 |
| A11 | E_ij = (sum over N^E_ij of S_pq E_pqij) W_E / (sum over N^E_ij of E_pqij) | p. 803 |
| A12 | E_pqij = E exp(-((p - i)^2 + (q - j)^2) / alpha^2) | p. 803 |
| A13 | E = W_E / sum over N^E of exp(-(p^2 + q^2) / alpha^2) | p. 803 |
| A14 | N^E_ij = {(p,q): distance at most eps_E, 0 <= p, q <= 199} | p. 803 |
| A16 | X_ij = (B C_ij - D E_ij) / (A + C_ij + E_ij), the equilibrium of A9 | p. 803 |
| A17 | L_ij = S_ij | p. 803 |
| A18 | M_ij = [w_s (X^s_ij + b_S) + w_m (X^m_ij + b_M) + w_l L_ij]_+ | p. 803 |
The anchoring equations A19 to A35 (BHLAW, the steady-state shortcut A27 to A31, and the normalised lightness A35) belong to S03, section 4.2 there. Their white value varpi is printed as 0.5 in Table 1 (p. 800).

### 4.3 Gove, Grossberg and Mingolla 1995 (1.12.472), LGN relay

| Eq | Printed form | Locator |
| --- | --- | --- |
| 1 | dx+_ij/dt = -D x+_ij + (U - x+_ij) sum_pq C_pqij I_pq - (x+_ij + L) sum_pq S_pqij I_pq | p. 1046 |
| 2 | dx-_ij/dt = -D x-_ij + (U - x-_ij) sum_pq S_pqij I_pq - (x-_ij + L) sum_pq C_pqij I_pq | p. 1046 |
| 3 | C_pqij = C g2(p, q, i, j, sigma_c); S_pqij = S g2(p, q, i, j, sigma_s) | p. 1046 |
| 4 | g2 = (1 / (2 pi sigma^2)) exp{-(1 / (2 sigma^2)) [(p - i)^2 + (q - j)^2]} | p. 1046 |
| 5 | x+_ij = sum_pq (U C_pqij - L S_pqij) I_pq / (D + sum_pq (C_pqij + S_pqij) I_pq) | p. 1046 |
| 6 | x-_ij = sum_pq (U S_pqij - L C_pqij) I_pq / (D + sum_pq (C_pqij + S_pqij) I_pq) | p. 1047 |
| 7 | T(x) = max(0, x) | p. 1047 |
| 8 | dr+_ij/dt = -D r+_ij + (U - r+_ij) [T(x+_ij) + T(x+_ij) sum_pq C_pqij E_pq] - (r+_ij + L) sum_pq S_pqij M_pq | p. 1047-1048 |
| 9 | dr-_ij/dt = as eq 8 with x- in the gating term | p. 1048 |
| 10 | E_ij = T(sum_k w_ijk - W) | p. 1048 |
| 11 | M_ij = T(sum_k w_ijk - W) | p. 1048 |
| 12 | r+_ij = [U T(x+_ij) + U T(x+_ij) sum_pq C_pqij E_pq - L sum_pq S_pqij M_pq] / [D + T(x+_ij) + T(x+_ij) sum_pq C_pqij E_pq + sum_pq S_pqij M_pq] | p. 1048 |
| 13 | r- equilibrium, eq 12 with x- in the T terms | p. 1048 |

Eqs 10 and 11 have the same printed form. The paper gives them different names for different roles (1.12.472 section 9 item 7).

### 4.4 Raizada and Grossberg 2001 (1.12.354), LAMINART retina and LGN

| Eq | Printed form | Locator |
| --- | --- | --- |
| 1 | u+_ij = I_ij - sum_pq G_pq(i, j, sigma1) I_pq | p. 20 |
| 2 | u-_ij = -I_ij + sum_pq G_pq(i, j, sigma1) I_pq | p. 20 |
| 3 | G_pq(i, j, sigma) = (1 / (2 pi sigma^2)) exp{-(1 / (2 sigma^2)) [(p - i)^2 + (q - i)^2]}, printed with (q - i)^2 where (q - j)^2 is meant | p. 20 |
| 4 | (1 / delta_v) dv+_ij/dt = -v+_ij + (1 - v+_ij) [u+_ij]+ (1 + A_ij) - (1 + v+_ij) B_ij | p. 21 |
| 5 | eq 4 with v- and u- | p. 21 |
| 6 | A_ij = C1 sum_k x_ijk | p. 21 |
| 7 | B_ij = C2 sum_pqk G_pq(i, j, sigma1) x_pqk | p. 21 |

Eq 7 says G is defined by "equation (4)" in the text. It is defined by eq 3 (1.12.354 section 9).

### 4.5 Grossberg and Todorovic 1988 (1.12.469), Level 2

| Eq | Printed form | Locator |
| --- | --- | --- |
| A1 | dx_ij/dt = -A x_ij + (B - x_ij) C_ij - (x_ij + D) E_ij | p. 276 |
| A2, A3 | C_ij = sum_pq I_pq C_pqij; E_ij = sum_pq I_pq E_pqij | p. 276 |
| A4 | C_pqij = C exp{-alpha^-2 log2[(p - i)^2 + (q - j)^2]} (read from the page image; not a Gaussian) | p. 276 |
| A5 | E_pqij = E exp{-beta^-2 log2[(p - i)^2 + (q - j)^2]} | p. 276 |
| A6 | x_ij = sum_pq (B C_pqij - D E_pqij) I_pq / [A + sum_pq (C_pqij + E_pqij) I_pq] | p. 276 |
| A10 | X_ij = max(x_ij, 0) | p. 276 |

### 4.6 Lineage of the shunting centre-surround law

The membrane law of the front end is printed in six papers. The table compares the printed forms. The constants are in section 5.

| Law element | Hong and Grossberg 2004 (1.12.306) | Technical report 2004/05 (1.12.383) | Gove et al. 1995 (1.12.472) | Raizada and Grossberg 2001 (1.12.354) | Grossberg and Todorovic 1988 (1.12.469) | Grossberg 1976 (1.12.278) |
| --- | --- | --- | --- | --- | --- | --- |
| Membrane | A9: -A X + (B - X) C - (X + D) E | A9, same form | eq 1: -D x + (U - x) C I - (x + L) S I | eq 4 (LGN): -v + (1 - v)[u]+(1 + A) - (1 + v) B | A1: -A x + (B - x) C - (x + D) E | eq 1: -A x + (B - x) I - x sum of other I |
| Decay and bounds | A = 0.5, B = 1, D = 1 | A = 0.5, B = 1, D = 1 | D = U = L = 1 | delta_v = 1.25 | A = 1, B = 90, D = 60 (2-D set) | none printed |
| Equilibrium | A16: (B C - D E) / (A + C + E) | A18, same form | eq 5: (U C - L S) I / (D + (C + S) I) | none printed | A6: same form with I in the sums | eq 2: B I_i / (A + I) |
| Kernel | exp(-d^2 / alpha^2), normalised by A11 and A13 | A12 and A13, same, with alpha for centre and beta for surround | (1 / (2 pi sigma^2)) exp(-d^2 / (2 sigma^2)); sigma_c 0.58, sigma_s 2.90 | (1 / (2 pi sigma^2)) exp(-d^2 / (2 sigma^2)); sigma1 = 1 | log2 power-law (A4, A5), not Gaussian | none |
| Rectification | none on X; [ ]+ on the pool M (A18) | [x]+ on X (A22, A23) | T(x) = max(0, x) (eq 7) | [u]+ inside eq 4 | max(x, 0) (A10) | [u]+ in stage C (eq 11) |

Two kernel conventions differ. A width of alpha in the Hong and Grossberg form is a Gaussian with sigma^2 = alpha^2 / 2 in the Gove form [inferred]. Hong and Grossberg normalise the surround by the sum of its taps (A11). Gove et al. give a kernel with unit area through the prefactor of eq 4 [inferred].

### 4.7 LGN feedback, Gove et al. 1995 against Raizada and Grossberg 2001

| Term | Gove et al. 1995 (eqs 8 to 11) | Raizada and Grossberg 2001 (eqs 4 to 7) |
| --- | --- | --- |
| Source | Competition 1 output w, summed over orientation (eqs 10, 11) | V1 layer 6 x (eqs 6, 7) |
| Excitatory path | T(x+) sum C E, gated by the bottom-up signal (eq 8) | A = C1 sum_k x multiplies [u]+ as (1 + A) (eq 4) |
| Inhibitory path | M = T(sum w - W), through the S kernel (eqs 8, 11) | B = C2 sum G x subtracts (1 + v) B (eq 4) |
| Threshold | W = 0.16 (p. 1048) | none printed |
| Sign as printed | The paper says both feedback streams are excitatory (p. 1031). Eq 8 makes M inhibitory on the relay. | On-centre gain positive, off-surround negative (eqs 6, 7). |

Both forms gate the feedback by the bottom-up signal. In Gove et al. the feedback term is T(x+) times the feedback sum (eq 8), so it adds to the input and acts only where retinal input is present (p. 1048). In Raizada and Grossberg the gain (1 + A) multiplies [u]+ (eq 4), so it scales the input. The two forms differ in whether the feedback adds or scales. Both are printed. Which one the stack uses is a design decision and is listed in section 10.

## 5. Parameters

### 5.1 Printed constants for the recommended models

The table gives the Hong and Grossberg 2004 constants as printed and the technical report constants beside them. The lamina column gives the value in `LightnessParams.paper()`, with its line in `src/main/java/com/hellblazer/lamina/cortical/lightness/LightnessParams.java`.

| Symbol | Hong and Grossberg 2004, Table 1 (p. 800) | Technical report, Table 2 (p. 31) and Table 3 (p. 43) | lamina `LightnessParams.paper()` | Used in |
| --- | --- | --- | --- | --- |
| B_z | 500 | 500 | 500 (line 54) | A2, A3 |
| C_I | 200 | 200 | 200 (line 55) | A2, A3 |
| C_Ibar | 600 | 600 | 600 (line 56) | A2, A3 |
| B_h | 0.05 | 0.04 | 0.05 (line 57) | A4 |
| B_s | B_z / C_I (formula) | B_z / C_I (formula) | 2.5 (line 58) | A4 |
| a_H | 6 | 6 | 6 (line 59) | A5 |
| b_H | 0.1 | 0.1 | 0.1 (line 59) | A5 |
| beta_p | 0.08 | 0.08 | 0.08 (line 60) | A7 |
| lambda_p | 0.01 | 0.01 | 0.01 (line 60) | A7 |
| eps_H | 13 | 8 | 13 (line 61) | A8 |
| alpha, small and medium | 3 and 14 | surround beta 3 and 14; centre alpha 0.2 | 3 and 14 (line 62) | A12, A13 |
| eps_E, small and medium | 6 and 28 | eps_C 6 and eps_E 28 | 6 and 28 (line 63) | A14 |
| A, B, D | 0.5, 1, 1 | 0.5, 1, 1 | 0.5, 1, 1 (line 64) | A9, A16 |
| W_E | 0.6 | 0.6 (W_C and W_E) | 0.6 (line 65) | A10, A13 |
| w_s, w_m, w_l | 0.2, 0.2, 0.6 | 0.25, 0.25, 0.5 | 0.2, 0.2, 0.6 (line 66) | A18 |
| b_S, b_M | 0.001, 0.001 | b_M 0.01 | 0.001, 0.001 (line 67) | A18 |

The anchoring constants (B_A, C_A, tau_Psi, B_Psi, T_Psi, varphi, varpi, zeta_A, eps_A, the area-rule blur, W_A, m and the chromatic Omega) are in S03, section 5.1 and section 4.6, with their 2004 and technical report values.

The Hong and Grossberg 2004 values are the ones lamina uses, and every one matches the 2004 print (1.12.306 section 11). The technical report values differ on B_h, eps_H, the surround weights and b_M. They are a different printed version, not an error in the code.

### 5.2 Constants of the LGN and retina models

| Model | Symbol | Printed value | Locator |
| --- | --- | --- | --- |
| Gove et al. 1995 | D, U, L (retina) | 1, 1, 1 | p. 1047 |
| Gove et al. 1995 | sigma_c, sigma_s (retina) | 0.58, 2.90 | p. 1047 |
| Gove et al. 1995 | C, S (retina) | 1.19, 1.20 | p. 1047 |
| Gove et al. 1995 | D, U, L (relay) | 1, 1, 1 | p. 1048 |
| Gove et al. 1995 | C, sigma_c (relay) | 100, 1.0 | p. 1048 |
| Gove et al. 1995 | S, sigma_s (relay) | 10, 3.0 | p. 1048 |
| Gove et al. 1995 | W (relay threshold) | 0.16 | p. 1048 |
| Gove et al. 1995 | Fig. 16 input | 56 by 60 pixels | Fig. 16 caption, p. 1040 |
| Raizada and Grossberg 2001 | sigma1 (retina) | 1 | p. 20 |
| Raizada and Grossberg 2001 | delta_v (LGN) | 1.25 | p. 21 |
| Raizada and Grossberg 2001 | C1 (eq 6) | 1.5 | p. 21 |
| Raizada and Grossberg 2001 | C2 (eq 7) | 0.075 | p. 21 |
| Grossberg and Todorovic 1988 | A, B, D, gamma, C, M, alpha, epsilon, E, beta, delta, L (2-D, 16 by 16) | A 1, B 90, D 60, gamma 1, C 18, M 1, alpha 0.25, epsilon 1, E 1, beta 2, delta 100, L 15 | p. 277 |
| Grossberg and Todorovic 1988 | same symbols (2-D, 30 by 30 and 40 by 40) | E 0.5, beta 3, delta 300, L 10 | p. 277 |
| Grossberg and Todorovic 1988 | same symbols (1-D) | C 4, M 10, alpha 1, epsilon 100, E 0.5, beta 8, delta 100000, L 5 | p. 277, read from the page image |

The Raizada and Grossberg sigma2 (0.5, eq 10), gamma (10, eq 11) and K (2) belong to the simple cells in S02. The Grossberg and Todorovic 1-D row was read from the page image, and the text layer does not carry it (1.12.469 section 4).

### 5.3 Unprinted quantities

Hong and Grossberg 2004 prints no time step or integration method for A2, A6, A9, A19 and A20, no initial values, no value or grid for Ibar, and no illumination values behind its figures except Fig. 2B and Fig. 7 (1.12.306 section 4). It prints no grid spacing in degrees.

Gove et al. 1995 prints no time constant for any stage, no initial state, no stopping tolerance for the corticogeniculate loop beyond "no significant change" (p. 1052), and no pixel-to-visual-angle scale (1.12.472 section 4).

Raizada and Grossberg 2001 prints no time step and no integrator. Its DOOG and G kernel radii are unprinted (1.12.354 section 4).

Grossberg and Todorovic 1988 prints no grid spacing in physical units, no time step, and the Mondrian luminance values only in a caption (1.12.469 section 4).

Grossberg and Hong (technical report) prints no dt for any stage, and no tau_H for the leaky suppressive signal A47 (1.12.383 section 4).

The pixel-to-visual-angle scale is unprinted in every front-end paper, so the H04 surround (alpha = 3 and 14 on a 200 by 200 grid) and the Gove surround (sigma_s = 2.90 on a 56 by 60 input) cannot be compared in degrees.

## 6. Interfaces

| Source | Target | Signal | Sign | Type | Time scale | Locator |
| --- | --- | --- | --- | --- | --- | --- |
| Image I | photoreceptor gain z (S01) | luminance | excitatory | driving | per image | 1.12.306 A1 to A3, p. 800 |
| Ibar, spatial mean of all inputs | photoreceptor gain z | inhibitory | modulatory (gain) | the paper says the term approximates the effect of recent eye scanning | not printed | 1.12.306 A2, pp. 800-801 |
| HC potential h through H | inner segment S (S01) | inhibitory | modulatory (divisive) | fast, pseudo-time | per image | 1.12.306 A4, A5 |
| S | HC network | excitatory | driving | fast | per image | 1.12.306 A6 |
| HC permeability P | HC diffusion | gate | gating | fast | per image | 1.12.306 A7 |
| S | contrast stage (S01) | excitatory centre, inhibitory surround | driving and inhibitory | fast | per image | 1.12.306 A9 to A11 |
| M (pool, S01) | S03 anchoring stage | pooled contrast M | excitatory | driving | not printed | 1.12.306 A18 |
| Retinal ON and OFF cells x+, x- (S01) | LGN ON and OFF relay r+, r- (S01) | excitatory centre, inhibitory surround | driving | equilibrium | not printed | 1.12.472 eqs 1 to 7 |
| LGN relay r+, r- | simple cells (S02) | ON and OFF signals, opposite polarity | excitatory | driving | equilibrium | 1.12.472 eqs 14, 15, p. 1048 |
| LGN relay r+, r- | filling-in FIDO (S03) | ON and OFF input | excitatory | driving | equilibrium | 1.12.472 eqs 51, 55, 56, p. 1052 |
| Competition 1 output w (S02) | E and M (S01) | threshold of summed orientation | excitatory (E) and inhibitory (M, on relay) | modulatory | equilibrium, once per loop cycle | 1.12.472 eqs 10, 11, pp. 1048, 1052 |
| V1 layer 6 x (S14) | LGN gain A and off-surround B (S01) | on-centre gain and off-surround | modulatory | modulatory | fast | 1.12.354 eqs 6, 7, p. 21 |
| LGN ON and OFF v+, v- (S01) | simple cells R, L (S02) | ON and OFF signals | excitatory | driving | fast | 1.12.354 eqs 8, 9, p. 21 |
| Luminance L = S (S01) | filling-in input M (S03) | luminance | excitatory | driving | not printed | 1.12.383 A24, A38 |
| Level 2 X (S01) | Level 3 oriented cells (S02) and syncytium (S03) | rectified contrast | excitatory | driving | equilibrium | 1.12.469 A10, A22 |
| Monocular preprocessing MP (S01) | BCS simple cells (S02) and FCS (S03) | monocular contrast and illuminant-discounted FC | excitatory | driving | fast | 1.12.487 Fig. 11, pp. 64-65 |

## 7. Results the subsystem must reproduce

The results are acceptance targets for a build. Each one gives the printed measure. The papers print no fit statistic for the front end, so every target is either a printed value or a qualitative statement.

| Result | Figure and locator | Printed measure | Kind |
| --- | --- | --- | --- |
| Illuminant discounting, two light patches | 1.12.306 Fig. 7, p. 793 | output luminance ratio 0.94, input ratio 0.67 | numeric (one pair) |
| Articulation, black patch | 1.12.306 Fig. 9, p. 794 | about 1.7 log perceived reflectance (two-Mondrian); about 1.3 log (five-Mondrian). Data from Gilchrist et al. 1999 | data; model curves qualitative |
| Configuration, black patch | 1.12.306 Fig. 10, p. 795 | about 1.4 log (staircase) against about 0.9 log (Mondrian) | data; model curves qualitative |
| Insulation, black patch | 1.12.306 Fig. 11, p. 796 | about 1.4 log (five-staircase) against about 0.8 log (under white surround) | data; model curve qualitative |
| Area effect, two-field Ganzfeld | 1.12.306 Fig. 12, pp. 796-797 | curve shape only | qualitative |
| Simultaneous contrast | 1.12.306 Fig. 8B, p. 794 | qualitative | qualitative |
| Shift of sensitivity with ambient light | 1.12.306 Fig. 2B, pp. 789, 793 | qualitative, matches Normann and Perlman (1979) and Werblin (1971) curves | qualitative |
| Robustness to a 20 percent change in B_s | 1.12.306 Fig. A2, p. 802 | articulation stays robust | qualitative |
| Light adaptation, operating range shift | 1.12.383 Fig. 1C, p. 20 | Weber law "over a wide range" | qualitative |
| Illuminant discounting, lightness constancy | 1.12.383 Fig. 13, p. 21 | a small bias predicted for the brighter patch | qualitative |
| Articulation, configuration, insulation, area | 1.12.383 Figs. 4G, 5E and 5F, 6E, 7C, 8B and 8C, pp. 25-26 | "closely fits" for area, no statistic | qualitative |
| Brightness of the Ehrenstein disk | 1.12.472 Fig. 9, pp. 1034-1035 | disk brighter than surround | qualitative |
| Darkness of the reverse-contrast Ehrenstein disk | 1.12.472 Fig. 10, pp. 1035-1036 | interior darker; darkness buttons at line ends | qualitative |
| Line-end LGN response | 1.12.472 Fig. 17, p. 1040 | LGN ON and OFF activity strongest at bar ends; strongest along the sides in the retina | qualitative |
| Illuminant discounting, edges | 1.12.469 Fig. 10, p. 251 | luminance ratio 1:3 across all edges, under even and uneven illumination | ratio (one pair) |
| Level 2 response to luminance | 1.12.469 Fig. 17, p. 263 | Weber-like rise, then saturation at a value set by the step ratio; axes labelled -15.0 to 6.0 | qualitative |

The extract confirms the length-tuning and line-end claim for LGN cells, citing Murphy and Sillito 1987 and Redies et al. 1986 (1.12.472 section 6, p. 1032). The round 1 report adds the feature-linked synchronisation of Sillito et al. 1994 (round 1 report, part 1, section 1). That claim is not in the extract, and Sillito et al. 1994 is not held.

The acceptance test the round 1 reader proposed for a first LGN build is this: LGN ON activity is higher at the line ends than along the sides (1.12.472 Fig. 17, p. 1040). That test uses the relay of section 4.3 alone [inferred]. The disk brightness of 1.12.472 Fig. 9 (pp. 1034 to 1035) is not a boundary-free test. Its panels show the LGN activity (9B), the BCS completion that closes the circle (9C) and the FIDO filling-in that makes the disk brighter (9D). It needs the S02 and S03 stages, so it is a surface target, not an S01 test.

## 8. lamina status

Each row gives what the code does, whether it matches the print, and the departures. Line numbers are from the files as they stand.

| Class | Stage | Print | Match | Departures and notes |
| --- | --- | --- | --- | --- |
| `lightness/PhotoreceptorAdaptation.java` (lines 10 to 12, 48, 58, 66) | A1 to A3 | 1.12.306 A2 | Form matches. The loaded Q is C_I I + C_Ibar Ibar (line 48), and the shunt call is shuntRate(z, 0, Bz, 0, 1, 1, Q) (line 58), which is A2 with decay 0. | Forward Euler is stable only for dt below 2 / (1 + Q), about 1e-3 for the printed constants. `advance` is the exact solution of A2 over dt (line 66), an engineered integrator (departure D1 in `docs/lightness/README.md`). |
| `lightness/HorizontalCellNetwork.java` (lines 14, 15, 53, 67, 105, 160 to 165) | A4 to A8 | 1.12.306 A4 to A8 | A7 matches: `1 / (1 + exp(u))` with u = (dS - beta_p) / lambda_p (lines 160 to 165) is the printed P. Neighbourhood A8 at eps_H = 13 (line 67). | Permeability is read from a table with spacing 1e-4 (line 53), engineered (D4). The steady state is solved by backward Euler with a Jacobi-preconditioned conjugate gradient. The solver constants are engineered: CG_RELATIVE 1e-3 (line 50), CG_LIMIT 500 (line 51), TABLE_SPAN 40 lambda_p (line 54), MIN_STEP 1e-3 (line 60). The padding is eps_H on each side (line 68). |
| `lightness/CenterSurroundContrast.java` (lines 11 to 16, 47, 54, 58 to 65) | A9, A10, A16 | 1.12.306 A9, A10, A16 | Form matches. C = W_E S (line 47). The step is shuntRate(x, a, b, d, 1, drive, inhibit) (line 54), which is A9 with inhibitory gain fixed at 1. Equilibrium at line 58. | No rectification on X, as printed (sec. 2.2, p. 790). |
| `lightness/BorderNormalizedGaussian.java` (line 43, `apply` at line 56) | A11, A12, A13, A22 to A26 | 1.12.306 A11 to A13, A22 to A26 | The tap exp(-(dr^2 + dc^2) / alpha^2) (line 43) matches A12. `apply` computes W sum(src g) / sum(g) (A11). | The comment on line 43 cites "eq 12 p. 805". The print is p. 803 (section 9). |
| `lightness/LightnessFrontEnd.java` (lines 93, 94, 122, 123) | A17, A18 | 1.12.306 A17, A18 | Form matches. The pool is v = w_s(X^s + b_S) + w_m(X^m + b_M) + w_l L, then `Math.max(v, 0)` (lines 93, 94 and 122, 123). | The comments on lines 93 and 122 cite "eq 18 p. 805". The print is p. 803. |
| `lightness/LightnessParams.java` (lines 54 to 72, 79) | Table 1 | 1.12.306 Table 1 | Every value matches the 2004 print (section 5.1). | The comments cite p. 804 and p. 805 for every row. Table 1 is on p. 800. Equations are A2, A4, A5 on p. 801, A7 on p. 802, A8 to A21 on p. 803, A23 to A31 on p. 804. |
| `laminart/LaminartFrontEnd.java` (lines 38 to 51, javadoc) | R01 eqs 1 to 12 | 1.12.354 eqs 1 to 7 | DELTA_V 1.25 (eq 4), C1 1.5 (eq 6), C2 0.075 (eq 7), SIGMA1 1 (eq 3). The javadoc gives the time scale as 1/delta_v = 0.8, which is the reciprocal of the printed constant. | G_RADIUS 4 and D_RADIUS 3 are engineered kernel cuts. C1, C2 and gamma are commented "page inferred". The print places C1 and C2 on p. 21 and gamma on p. 22 (section 9 item 32). |
| `kernel/Kernels.java` (shuntRate at lines 29 and 30; shuntEquilibrium below it) | shunting rate and its equilibrium | 1.12.278 eqs 1, 2 and 1.12.306 A9, A16 | Form -decay x + (ceiling - e x) p - (x + floor) q, returned at line 30. | The inhibitory term at Kernels.java:30 is (x + floor) q, so the coefficient of x in that term is fixed at 1. Every S01 shunt is built on it. |

Not built in lamina, from the S01 papers:

Gove et al. 1995 has no LGN relay class. The grep for `corticogeniculate`, `Gove` and `endstop` finds nothing under `src/main/java/com/hellblazer/lamina/cortical`, so the relay (eqs 8 to 13), the endstopped feedback (eq 10) and the interneuron (eq 11) are absent.

The OFF channel of the retina appears only in the LAMINART path, not in the lightness path. The lightness path has no LGN relay of any kind. Hong and Grossberg 2004 does not use the word LGN (1.12.306 section 10), and the round 1 report found no relay class in the lightness package (round 1 report, part 2, section 9).

The chromatic stages of Hong and Grossberg 2004 (A32 to A47) are not built. The printed Omega = 2 has no field in `LightnessParams`.

The technical report's stages are not built: the complex-cell gate (A33 to A37), the long-range propagation (A38 to A44), the leaky suppressive signal (A47 to A49), and the steep sigmoid with m = 100 (1.12.383 section 11).

The Level 2 shunting on-cells and off-cells of Grossberg and Todorovic 1988, with log2 kernels (A1 to A10), are not built as one circuit (1.12.469 section 11).

Engineered constants, named as such: the solver constants above, the table step in `HorizontalCellNetwork`, the exact integrator in `PhotoreceptorAdaptation`, the kernel cuts G_RADIUS and D_RADIUS, and the K = 12 settings LOBE_SUBSAMPLES and ALONG_RATIO in `LaminartFrontEnd`, which the lamina record marks as RDR-101 work and not as printed. Callers of `LightnessParams.paper()` and `areaRule()` are in test code and the capability harness, not in production code (1.12.306 section 11).

## 9. Corrections and inconsistencies

Round 1 report, corrected by the extracts:

1. The Gove relay constants are on p. 1048, after eq 13. The round 1 report gives p. 1049 (1.12.472 sections 4 and 10).
2. The Fig. 16 input of 56 by 60 pixels is on p. 1040. The round 1 report gives pp. 1037-1038 (1.12.472 section 4).
3. The Gove kernels of eqs 3 and 4 are on p. 1046 and their constants on p. 1047. The round 1 report gives p. 1047 for both (1.12.472 section 3).
4. The illuminant-discounting ratio pair of Hong and Grossberg 2004 is on p. 793. The round 1 report gives pp. 793-794 and p. 794 (1.12.306 section 6).
5. The white constant is settled. Its symbol is varpi, printed as 0.5 in Table 1 (p. 800), and the same symbol is the threshold in A21. The round 1 report, section 7e, left the threshold as a separate symbol and the white as unresolved (1.12.306 section 3 note, section 9 item 2). The anchoring stage that uses varpi is in S03.
6. The round 1 report says Hong and Grossberg 2004 A6, A7 and A12 are garbled. The render gives A7 (p. 802), A6 (p. 802) and A12 (p. 803) in clean form (1.12.306 section 3).
7. The round 1 report says 1.12.383 was read from excerpts only and is a 2006 Spatial Vision article. The extract read all 57 pages of technical report CAS/CNS TR-2003-16, submitted October 2004 and revised May 2005 (1.12.383 header and section 5).
8. The round 1 report cites "Grossberg 2012, ch. 22, sec. 22.1" as a book. Tumbler 1.12.373 is Grossberg 2013 in Neural Networks 37, a journal review. Section 22.1 (p. 15) is a section of that review (1.12.373 header).
9. The round 1 report gives Grossberg and Todorovic 1988 kernels as Gaussian. The printed A4 and A5 are log2 power-law kernels (1.12.469 section 3 and section 9 item 1).
10. The round 1 question for 1.12.278 asks about a shunting amacrine interaction in stage C. The paper prints stage C as additive (eq 12, p. 127-128) and gives the shunting amacrine as a conditional prediction ("if a shunting role for amacrine cells is sought", p. 128). The shunting is in eqs 1 and 2, which normalise the input (1.12.278 section 10).
11. The round 1 questions for 1.12.301 and 1.12.337 ask for printed equations. Neither paper prints one. The answers are verbal (1.12.301 section 3; 1.12.337 section 3).
12. The Raizada and Grossberg LGN equations 4 to 7 are printed in full on the page render (1.12.354 section 3). The round 1 report had them as lost and gave the code's reading (round 1 part 1, section 3).
13. The round 1 report quotes Gove et al. for the gate on feedback as "cannot, by itself, activate model LGN cells" (pp. 1048-1049). The extract gives the printed sentence as "the feedback can only enhance the activity of cells that already receive retinal input" (1.12.472 section 10). The round 1 wording was not checked against the page and is not used here.

Within the papers:

14. Raizada and Grossberg eq 3 is printed with (q - i)^2 in the second term, where (q - j)^2 is meant. The code reads (q - j)^2 (`LaminartFrontEnd` javadoc). The analysis note `docs/research/laminart-analysis.md` line 43 records the same typo (1.12.354 section 3).
15. Raizada and Grossberg eq 7 indexes the layer 6 sum as x_ijk. The sum is over p, q and k, so the index should be x_pqk. The code reads x_pqk (1.12.354 section 9).
16. Hong and Grossberg 2004 A18 has a rectifier that the text does not mention (1.12.306 section 9 item 5). The rectifier is present in `LightnessFrontEnd` (section 8).
17. Hong and Grossberg 2004 A4 says B_s is "a constant close to" B_z / C_I. Table 1 prints the formula. The text tests a 20 percent change (1.12.306 section 9 item 3).
18. Hong and Grossberg 2004 Appendix C says eps_H is defined in A9. The definition is A8 (1.12.306 section 9 item 1).
19. Gove et al. 1995 uses C for six kernels: the retina (1.19, p. 1047), the relay (100, p. 1048), Competition 1 (1.0, p. 1049), Competition 2 (4.323, p. 1050), Competition 2F (4.95, p. 1051) and Competition 1F (47.6, p. 1051). The paper does not rename them (1.12.472 section 9 item 4).
20. Gove et al. 1995 has the feedback described as excitatory (p. 1031) with the interneuron inhibitory (eq 8). The two agree in role, and eqs 10 and 11 have the same printed form (1.12.472 section 9 items 6, 7).
21. Grossberg and Todorovic 1988 prints the log2 kernel with a self term log2(0) at the centre (1.12.469 section 9 item 2). The alpha of the log2 kernel has no half-strength reading in the printed form (item 3).
22. Grossberg and Todorovic 1988 prints the 1-D parameter set from a page image that the text layer cuts short. It is read as C 4, M 10, alpha 1, epsilon 100, E 0.5, beta 8, delta 100000, L 5 (1.12.469 section 4). The reading has not been checked at higher resolution.
23. The technical report puts the horizontal-cell feedback at "Figure 10" in the text under A4 and at "Figure 9" in section 2.1. Figure 10 is the multi-scale centre-surround figure (1.12.383 section 9 item 1).
24. The technical report cites Table 2 for the anchoring kernel sizes. They are in Table 3 (1.12.383 section 9 item 2).
25. The technical report cites Figure 8C for the area effect and Figure 7C in its caption. The area-effect simulation is Figure 7C (1.12.383 section 9 item 6).
26. The surround scale of Hong and Grossberg is alpha and of the technical report beta (1.12.383 section 4). The centre scale alpha = 0.2 is new in the technical report, and the naming differs across the two papers. The values are not in conflict.
27. Grossberg 2021 says the layer of origin of V1-to-LGN feedback is not printed anywhere (1.12.301 section 9). Raizada and Grossberg print the LGN gain as V1 layer 6 (eqs 6, 7, p. 21). The two papers disagree on whether the layer is printed.

Catalog and code locators:

28. `lightness/package-info.java` line 4 cites the Hong and Grossberg 2004 paper as "T3 catalog 1.12.462". The catalog tumbler of the paper is 1.12.306.
29. `lightness/LightnessParams.java` comments on lines 54 to 72 and 79 cite p. 804 and p. 805 for Table 1 and for A2 to A31. Table 1 is on p. 800 and the equations are on pp. 801 to 804 (section 8).
30. `lightness/BorderNormalizedGaussian.java` line 43 cites "eq 12 p. 805". The print is p. 803.
31. `lightness/LightnessFrontEnd.java` lines 93 and 122 cite "eq 18 p. 805". The print is p. 803.
32. `laminart/LaminartFrontEnd.java` lines 42, 43 and 46 say C1, C2 and gamma are "page inferred; not read on the image". The print places C1 and C2 on p. 21 and gamma on p. 22 (1.12.354 section 10).
33. 1.12.469 has a catalog file path that does not exist on disk. The PDF was exported from DEVONthink to the scratchpad (1.12.469 header).
34. 1.12.373 carries catalog year 2012, which is the online date. The journal year is 2013 (1.12.373 header).
35. 1.12.383 carries catalog venue Spatial Vision, 2006. The PDF is technical report TR-2003-16 (1.12.383 header).
36. The 1.12.339 extract names 1.12.306 as Cohen and Grossberg 1984a. Tumbler 1.12.306 is Hong and Grossberg 2004. Cohen and Grossberg 1984a is not held (round 2 notes).

## 10. Open items

1. The retina is undecided. Hong and Grossberg 2004 (photoreceptor and horizontal cells, no OFF channel) and Gove et al. 1995 (ON and OFF, no gain control) do not map onto each other, and no held paper does. A decision is needed before a single front end can be built.
2. The corticogeniculate feedback has two printed sources: the endstopped Competition 1 output in Gove et al. (eqs 10, 11) and the V1 layer 6 gain in Raizada and Grossberg (eqs 6, 7). Their biological sign is open. Gove et al. call both streams excitatory (p. 1031). Raizada and Grossberg have an excitatory on-centre and an inhibitory off-surround. Sillito et al. 1994, the central data, is not held (`docs/research/missing-papers.md` line 26). Montero 1990, cited for the excitatory sign, has no T3 presence check on record (round 1 report, part 3, section 11).
3. The pixel-to-visual-angle scale is unprinted in every front-end paper. Until it is fixed, the Hong and Grossberg surround and the Gove surround cannot be compared, and the 2004 kernel widths cannot be set in degrees.
4. Closed: anchoring is S03's, and S01 hands M to S03 (section 6). The basis is lamina's own composition: SurfaceLightness.java:100 to 108 runs the 306 shortcut on the filled-in surface after filling-in. Hong and Grossberg 2004 applies anchoring to M, before filling-in. The 2004/05 technical report applies its BHCAW anchoring to the filled-in F (1.12.383 A45, A50). No held paper prints the 306 shortcut on F (S03 section 10, item 4), so that composition stays an open lamina decision there.
5. The 2006 Spatial Vision print of Grossberg and Hong is not held. The technical report's Table 2 values and its stage forms may differ from the published version (1.12.383 header). The leaky suppressive signal H (A47) has an unprinted tau_H, and the simulations use the step form A53 (1.12.383 section 4).
6. The Grossberg and Todorovic 1-D parameter set (p. 277) is read from a page image that is not clear in the text layer. It needs a higher-resolution render before the 1-D path is built.
7. The Gove et al. time constant for the relay and the loop tolerance are unprinted (1.12.472 section 4). The round 1 report proposes that the relay be built on the LightnessFrontEnd output, with the endstopped feedback supplied as an input map. That design is not tested in any paper.
8. The numeric data behind the anchoring targets (Gilchrist et al. 1999) are printed only as approximate values in Hong and Grossberg. The Gilchrist paper (catalog 1.12.567) is in the catalog and was not read for this document (round 1 report, part 3 section 11).
9. Murphy and Sillito 1987, Redies et al. 1986, Montero 1990, Weber et al. 1989, Dubin and Cleland 1977, Funke and Eysel 1992, Grossberg 1983 (BBS), Cohen and Grossberg 1984, Perona and Malik 1990, Kamermans et al. 1996 and Briggs and Usrey 2009 are cited by the front-end papers. Their presence in T3 was not checked (round 1 report, part 3, section 11). Cohen and Grossberg 1984 is not held (round 2 notes).
10. The Raizada and Grossberg DOOG and G kernel radii and time step are unprinted. The code's radii are engineered (section 8).
