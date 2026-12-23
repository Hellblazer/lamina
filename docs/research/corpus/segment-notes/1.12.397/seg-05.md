# Segment 5 of 5: Appendix B.4.2 to B.5 and the reference list (PDF pp. 77 to 94)

tumbler: 1.12.397. Grossberg and Swaminathan (2003), "A laminar cortical model for 3D perception of slanted and curved surfaces and of 2D images: development, attention, and bistability", CAS/CNS TR-2003-002.

## Scope

PDF pages 77 to 94. Printed pages 75 to 92. Pages 77 to 82 are the last part of Appendix B (B.4.1 end, B.4.2 to B.4.4, B.5) with the equations and the parameter values of the disparity-gradient cells, the disparity-gradient kernel and the LGN and filling-in stages. Pages 83 to 94 are the reference list, headed REFERENCES on PDF 83 (printed 81), and end at Zhou, Friedman and von der Heydt (2000) on PDF 94. Every reference page was viewed as an image and contains bibliography only.

This part gives the constants and equations that the simulations of the disparity-gradient layer and the surface filling-in use. Nothing here is a simulation result or a figure.

## Content by section

B.4.1, end (PDF 77, printed 75). Gives the rate of the inhibitory interneurons of disparity-gradient cells (the eq 41 interneuron term s^g_ijkdmu), the inhibitory weights B^{gg+}, B^{ag+}, B^{gg-}, B^{ag-} and the parameter values of the disparity-gradient cells. Refers to eq 42 for H^{Eg}.

B.4.2 Habituation of excitatory input (PDF 77). The total input to a disparity-gradient cell, J^g (eq 50), is gated multiplicatively by the excitatory habituative transmitter h^{gE} (eq 51), "as in (7)". The text gives A_h, B_h, theta and epsilon for this gate.

B.4.3 Habituation of inhibitory input (PDF 77 to 78). The inhibitory input G^P of eq 46 habituates through the transmitter equations of eqs 39 and 40, because the habituation depends only on the source cell type (angle cells for h^{aI}, disparity-gradient cells for h^{gI}). No new equation or value is given here.

B.4.4 Disparity-gradient cell kernels (PDF 78 to 80). Gives the connection weights W^g of eqs 52 and 53 for the left and right branches, the kernel H_ijkdm of eqs 54 and 55 as a product of six Gaussian factors, and the six terms Gamma_ij, Gamma_k, Gamma_kk, Gamma_d, Gamma_m and Gamma_mm (eqs 56 to 63), with the orientation K (eq 58) and the disparity gradient M (eq 62). The text says the kernel generalizes the bipole kernel of Gove, Grossberg and Mingolla (1995) to slanted and curved 3D grouping. The kernel terms Gamma_k and Gamma_kk are said to satisfy the relatability conditions of Kellman and Shipley (1991). The sigma values are on PDF 80.

B.5 Surface filling-in equations (PDF 80 to 82). Gives the LGN ON and OFF shunting networks (eqs 64 and 65), their Gaussian centre and surround kernels (eqs 66 to 69), their equilibrium forms (eqs 70 and 71), the opponent outputs (eqs 72 and 73), the ON and OFF filling-in equations (eqs 74 and 75), the boundary-gated diffusion coefficient psi (eq 76) and the boundary signal Z (eq 77). The text says the boundary at a depth is a barrier to filling-in at that depth and a weak barrier at other depths, following Grossberg (1994). It cites Grossberg and Todorovic (1988) as the basis of the equations and Grossberg (1980) and Mingolla et al. (1999) for the LGN stage.

## Architecture and mechanisms

Disparity-gradient cell: excitatory input J^g from H^{Eg} (eq 42), bottom-up input gamma1 I^g and inhibition H^{Ig} (eq 45), gated by h^{gE} (eq 51, PDF 77).

Kernel: six exponential factors (eqs 54 and 55): distance Gamma_ij, orientation Gamma_k with K, orientation difference Gamma_kk, disparity Gamma_d, disparity-gradient Gamma_m with M, and disparity-gradient difference Gamma_mm.

LGN stage (PDF 80 to 81): ON cell x+ and OFF cell x- as shunting networks with on-centre off-surround and off-centre on-surround kernels C and S; opponent outputs X+ (difference, rectified) and X- (sum, rectified).

Filling-in (PDF 81): ON and OFF filling-in cells F+ and F- at each depth d, diffusion among the four nearest neighbours N, with diffusion coefficient psi gated by the same-depth boundary Z_ijd (strong barrier) and by the nearest- and second-nearest-depth boundaries Z_ijL and Z_ijM (weak barriers, weights theta1 and theta2).

## Equations

Each numbered equation on PDF 77 to 82 has one row. "Transcription" is read from the 200 dpi page image.

| Label | What it defines | Transcription | Variables | PDF page |
|---|---|---|---|---|
| (50) | Total input J^g to a disparity-gradient cell | J^g_ijkdm = [ sum_v H^{Eg}_ijkdmv + gamma1 I^g_ijkdm - H^{Ig}_ijkdm ]+ | J, H^{Eg}, I^g, H^{Ig}, gamma1, v | 77 |
| (51) | Excitatory habituative transmitter h^{gE} | d/dt h^{gE} = (A_h + 1/(1 + theta [J^g - eps]+)) (1 - h^{gE}) - B_h h^{gE} [J^g - eps]+ | h^{gE}, A_h, B_h, theta, eps, J^g | 77 |
| (52) | Left-branch kernel weight W^g_{ijd0030m1} | W^g = [H_ijkdm]+ | W^g, H, ijd0030m1 | 78 |
| (53) | Right-branch kernel weight W^g_{ijd0030m2} | W^g = [-H_ijkdm]+ | W^g, H | 78 |
| (54) | Kernel H_ijkdm as a product of six exponentials | H_ijkdm = sign(i) e^{-Gamma_ij} e^{-Gamma_k} e^{-Gamma_kk} e^{-Gamma_d} e^{-Gamma_m} e^{-Gamma_mm} | H, sign(i), six Gamma terms | 78 |
| (55) | Same kernel as one exponential | H_ijkdm = sign(i) exp(-Gamma_ij - Gamma_k - Gamma_kk - Gamma_d - Gamma_m - Gamma_mm) | H, Gamma terms | 78 |
| (56) | Distance term | Gamma_ij = (i + j)^2 / (2 sigma_ij^2) | Gamma_ij, i, j, sigma_ij | 78 |
| (57) | Orientation term | Gamma_k = K^2 / (2 sigma_k^2) | Gamma_k, K, sigma_k | 78 |
| (58) | Orientation of position (i,j) relative to (0,0) | K = arctan( i / ((i^2 + j^2)/(2j) - j) ) | K, i, j | 78 |
| (59) | Orientation-difference term | Gamma_kk = (k - K)^2 / (2 sigma_kk^2) | Gamma_kk, k, K, sigma_kk | 79 |
| (60) | Disparity term | Gamma_d = d^2 / (2 sigma_d^2) | Gamma_d, d, sigma_d | 79 |
| (61) | Disparity-gradient term | Gamma_m = M^2 / (2 sigma_m^2) | Gamma_m, M, sigma_m | 79 |
| (62) | Disparity gradient of (i,d) relative to (0,0) | M = arctan( i / ((i^2 + d^2)/(2d) - d) ) | M, i, d (j unused for horizontal orientation) | 79 |
| (63) | Disparity-gradient difference term | Gamma_mm = (m - M)^2 / (2 sigma_mm^2) | Gamma_mm, m, M, sigma_mm | 79 |
| (64) | ON LGN cell x+ (shunting) | d/dt x+_ij = -alpha_x x+_ij + (U - x+_ij) P_ij - (L + x+_ij) Q_ij | x+, alpha_x, U, L, P, Q | 80 |
| (65) | OFF LGN cell x- (shunting) | d/dt x-_ij = -alpha_x x-_ij + (U - x-_ij) P_ij - (L + x-_ij) Q_ij | x-, alpha_x, U, L, P, Q | 80 |
| (66) | On-centre input P | P_ij = sum_pq C_pq I_{i+p, j+q} | P, C_pq, I | 80 |
| (67) | Off-surround input Q | Q_ij = sum_pq S_pq I_{i+p, j+q} | Q, S_pq, I | 80 |
| (68) | Centre kernel C_pq | C_pq = A_1/(2 pi sigma_c^2) exp{ -(p^2 + q^2)/(2 sigma_c^2) } | C, A_1, sigma_c, p, q | 80 |
| (69) | Surround kernel S_pq | S_pq = A_2/(2 pi sigma_s^2) exp{ +(p^2 + q^2)/(2 sigma_s^2) } (no minus sign in the exponent, as printed) | S, A_2, sigma_s, p, q | 80 |
| (70) | Equilibrium ON activity | x+_ij = [ sum_pq (U C_pq - L S_pq) I_{i+p,j+q} ]+ / ( alpha_x + sum_pq (C_pq + S_pq) I_{i+p,j+q} ) | x+, U, L, C, S, alpha_x | 81 |
| (71) | Equilibrium OFF activity | x-_ij = [ sum_pq (U S_pq - L C_pq) I_{i+p,j+q} ]+ / ( alpha_x + sum_pq (C_pq + S_pq) I_{i+p,j+q} ) | x-, U, L, C, S, alpha_x | 81 |
| (72) | ON LGN output | X+_ij = [ x+_ij - x-_ij ]+ | X+, x+, x- | 81 |
| (73) | OFF LGN output (a sum, as printed) | X-_ij = [ x-_ij + x+_ij ]+ | X-, x+, x- | 81 |
| (74) | ON filling-in cell F+ | d/dt F+_ijd = -alpha_f F+_ijd + sum_{(p,q) in N} (F+_pqd - F+_ijd) psi_ijpqd + X+_ij | F+, alpha_f, psi, X+, N | 81 |
| (75) | OFF filling-in cell F- | d/dt F-_ijd = -alpha_f F-_ijd + sum_{(p,q) in N} (F-_pqd - F-_ijd) psi_ijpqd + X-_ij | F-, alpha_f, psi, X- | 81 |
| (76) | Boundary-gated diffusion coefficient | psi_ijpqd = delta / (1 + eps (Z_ijd + Z_pqd + theta1 (Z_ijL + Z_pqL) + theta2 (Z_ijM + Z_pqM))) | psi, delta, eps, Z, theta1, theta2 | 81 |
| (77) | Boundary signal at depth d | Z_ijd = sum_{r,o} [ g_ijrdo - theta_f ]+ | Z, g, theta_f | 81 |

Equation (56) is printed with a sum inside the square, as the earlier note records. Equations (72) and (73) are both printed with a plus inside the bracket, and (73) is a sum. These are printed forms and the note does not change them.

## Parameters

Each value with its page and use. The paper gives no parameter table. The count is 42 printed values across these pages (13 in B.4.1, 6 inhibitory weights, 4 in eq 51, 6 kernel sigmas, 13 in B.5; eps appears twice with different values, in (51) and (76)).

B.4.1, end, PDF 77 (disparity-gradient cells): delta_E = 0.5; alpha_g = 0.8; gamma1 = 1.7; gamma2 = 3; gamma3 = 1; gamma4 = 2; beta_c = 0.2; zeta_a = 0.1; zeta_g = 0.05; beta_g = 0.1; beta_a = 0.25; theta_g = 0.15; delta_I = 3. Used in eqs 41 to 49.

Inhibitory weights, PDF 77: B^{gg+}_krmo = 1.2 if k = r and m = o, else 0.01; B^{ag+}_ktv = 0.4 if the orientation of arm v of angle t is k, else 0.01; B^{gg-} = 1.2; B^{ag-} = 0.4. Used in the interneuron and inhibition terms of eqs 45 and 49.

Excitatory habituation, PDF 77, eq (51): A_h = 0.005; B_h = 0.030; theta = 1000; eps = 0.64.

Kernel, PDF 80 (top of page): sigma_ij = 10; sigma_k = 0.5; sigma_kk = 0.3; sigma_d = 4; sigma_m = 0.1; sigma_mm = 0.1. Used in eqs 56, 57, 59, 60, 61, 63.

LGN and filling-in, PDF 82: alpha_x = 100; U = 50; L = 50; A_1 = 1; A_2 = 0.03361; sigma_c = 0.5; sigma_s = 1.5; alpha_f = 0.1; delta = 100; eps = 1000; theta_1 = 0.1; theta_2 = 0.05; theta_f = 0.1. Used in eqs 64 to 77.

The paper gives no numbers for the bottom-up input I^g, the depth values D1 to D3, the grid, or the integration step. The source of these values is not stated.

## Figures and tables

No figures and no tables on PDF 77 to 94. The reference list is text.

## Simulations

No simulation results or simulation descriptions on these pages. PDF 82 (printed 80) says only three depths are used in the simulations (D1, D2, D3; see Section 4.2), with no values for the depths.

## Claims, predictions, limits

Stated by the authors on these pages: the kernel terms give the relatability of Kellman and Shipley (1991), and the boundary at a depth is a strong barrier at that depth and a weak barrier at nearby depths (Grossberg 1994). The LGN stage "discounts the illuminant" and computes Weber-law contrasts (PDF 80). The text makes no quantitative claim about these equations on these pages.

## Relations

Builds on or follows: Grossberg and Todorovic (1988), the filling-in equations generalized here; Grossberg (1994), the depth-barrier proposal; Gove, Grossberg and Mingolla (1995), the bipole kernel; Kellman and Shipley (1991), the relatability condition; Grossberg (1980) and Mingolla et al. (1999), the LGN stage. Cited as printed.

## Forward and backward references

Symbols used here and defined elsewhere, located in the appendix pages before PDF 77 or in the main text (the full_text file was not searched for these):
- H^{Eg} (eq 42) and g_ijkdm (eq 41), used in eqs 50, 74 and 77.
- H^{Ig} (eq 45), G^P (eq 46), and the transmitters h^{aI} (eq 39) and h^{gI} (eq 40), used in B.4.3.
- The habituative transmitter of eq (7), which eq 51 follows.
- The ON FIDO of Section 4.2.6, named in the text after eq 74.
- The depth values D1, D2 and D3 of Section 4.2, named in the text after eq 76.
- The terms I^g (eq 43) and the interneuron s^g_ijkdmu (eq 41) named at PDF 77.

Later parts depend on these equations: the disparity-gradient cell response and its kernel (Section 4.2 and later, through eqs 50 to 63), and the filled-in surface at each depth (Section 4.6.2, through eqs 74 to 77).

## Page log

page_view: p. 77 — B.4.1 end (disparity-gradient parameters and inhibitory weights), B.4.2 with eqs 50 and 51; printed p. 75.
page_view: p. 78 — B.4.3 text; B.4.4 with eqs 52 to 55 and 56 to 58; printed p. 76.
page_view: p. 79 — eqs 59 to 63 (Gamma terms and M); printed p. 77.
page_view: p. 80 — kernel sigma values; B.5 text; eqs 64 to 69; printed p. 78.
page_view: p. 81 — eqs 70 to 77 (equilibrium LGN, opponent outputs, FIDO equations, psi, Z); printed p. 79.
page_view: p. 82 — text on psi and Z; LGN and filling-in parameter values; printed p. 80.
page_view: p. 83 — REFERENCES heading; bibliography (Abbott to Carman and Welch 1992); printed p. 81.
page_view: p. 84 — bibliography (Carpenter and Grossberg 1981 to Grossberg 1976a); printed p. 82.
page_view: p. 85 — bibliography (Grossberg 1976b to Grossberg, Hwang and Mingolla); printed p. 83.
page_view: p. 86 — bibliography (Grossberg and Kelly 1999 to Grossberg and Todorovic 1988); printed p. 84.
page_view: p. 87 — bibliography (Grossberg and Williamson 2001 to Holliday and Braddick 1991); printed p. 85.
page_view: p. 88 — bibliography (Hupé to Kelly and Grossberg 2000); printed p. 86.
page_view: p. 89 — bibliography (Kohonen 1989 to Marill 1991); printed p. 87.
page_view: p. 90 — bibliography (Markram and Tsodyks 1996 to Olson and Grossberg 1998); printed p. 88.
page_view: p. 91 — bibliography (Ozhawa 1998 to Raizada and Grossberg 2001); printed p. 89.
page_view: p. 92 — bibliography (Ramsden, Hung and Roe 2001 to Shevelev 1998); printed p. 90.
page_view: p. 93 — bibliography (Sinha and Poggio 1996 to Viswanathan and Mingolla 1999); printed p. 91; text layer in the merge check.
page_view: p. 94 — bibliography (von der Heydt 1989 to Zhou, Friedman and von der Heydt 2000); printed p. 92; text layer in the merge check.

Note: the printed page for these PDF pages is the number at the foot of each page, which the page images show as 75 to 92. The reference pages on PDF 83 to 94 show printed 81 to 92 at the foot.

## Confirmation of references

PDF pages 83 to 94 are the reference list, viewed as images, and contain no equations, figures, or parameter values.

## Segment check

Checked by a second reader against the 200 dpi page images of PDF 77 to 82 (sv-77 to sv-82) and the reference pages' text layer.

Counted: 28 numbered equations (50 to 77). Every one has a row. Eq 55 is the single-exponential form of eq 54 and has its own row. No parameter table, no figure and no printed section heading was missing from the note. Figures 2a and 5 are cited in the text on PDF 80 but are not on these pages; the note's "no figures" line stands.

Added: nothing.

Corrected: nothing. Every row matched its page image: eqs 50 to 77 (every term, sign, index and summation range), the sigma values on PDF 80, the disparity-gradient and inhibitory parameters on PDF 77, the habituation values (A_h 0.005, B_h 0.030, theta 1000, eps 0.64) on PDF 77, and the LGN and filling-in values on PDF 82 (alpha_x 100, U 50, L 50, A_1 1, A_2 0.03361, sigma_c 0.5, sigma_s 1.5, alpha_f 0.1, delta 100, eps 1000, theta_1 0.1, theta_2 0.05, theta_f 0.1).

Printed forms kept as printed: eq 69 has no minus sign in the surround exponent; eq 73 is a sum; eq 56 has a squared sum in the numerator.

Page log: lines for PDF 77 to 94 are all present (18 lines). No page missing.
