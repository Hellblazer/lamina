# 1.12.383 segment 3 of 3: pp. 39-57

## Scope

PDF pages 39-57 of "A Neural Model of Surface Perception: Lightness, Anchoring, and Filling-In". Printed headings in this range: the Appendix A continuation (equations A34 to A53, the end of the boundary-gating subsection and the filling-in, anchoring and gain-control subsections), "Filling-in" (p. 39), "Lightness Anchoring" (p. 41), "APPENDIX B" (p. 43), and "References" (p. 44, running to p. 57). Pages 44 to 57 are bibliography.

This part gives the mathematics of the last two model stages. Appendix A states how complex-cell gating points are chosen (A36, A37), how the pooled filling-in input M is formed (A38), how filling-in spreads through a gated conductance kernel (A39 to A44), and how the anchoring stage fixes an absolute lightness scale through a tonic gain signal and a blurred highest-luminance signal (A45 to A53). Appendix B gives the luminance formula used to generate the background-luminance stimuli (B1).

## Content by section

Appendix A, continuation (pp. 39 to 40). The activation function of the cell potential, A34 and A35, is a ratio with power 1.7 in x (p. 39). The text says 1.7 gave the best boundary strength across simulations and that image quality degrades away from it, "data not shown". Complex cells gate horizontal connections that cross their gating fields. Equations A36 and A37 give the gating strength as the product of a Gaussian gating weight and the complex-cell activation. For each crossing connection the gating point is taken as the maximum of A37, searched over 10 equidistant points on the cross-section between the gating ellipse and the connection (p. 39). Figure A3 (p. 40) shows the simple- and complex-cell placement, the gating field, and the gating point for a disk stimulus.

Filling-in (pp. 39 to 41). Pooled luminance and contrast signals M_ij (A38) drive the filling-in stage. The text describes two equivalent versions. The first is a long-range diffusion, said to run 100 times faster than nearest-neighbour diffusion, with conductances P_pqij divisively gated by complex cells (A39). The second, which the article says produced its simulations, is a non-diffusive propagation with normalisation (A40 to A44), said to run 1000 times faster than nearest-neighbour diffusion. The normalising constant W_F is set by A42 and A43, and A44 shows that effective conductances sum to W_F. The text says ten iterations of A41 give satisfactory fills, and that normalisation doubles the efficacy of remaining connections when half of them are gated (p. 41).

Lightness Anchoring (pp. 41 to 43). The filled-in activity F_ij is anchored to A_ij by A45, which is multiplied by a tonic gain signal Psi (A46). Psi is driven toward its maximum B_Psi by an excitatory term and cut back by the suppressive signal H (A46). H is driven by the output B_ij of a steep sigmoid (A48, A49) applied to a blurred version of A (A50 to A52). The text says H behaves as a step function (A53) and that A53 replaced A47 to A49 in the simulations. The BHCAW output B_ij is the signal the text ties to the anchoring of blurred "highest luminance" to white (p. 42); B drives H, which suppresses Psi.

Appendix B (p. 43). B1 gives luminance I_ij as reflectance times uniform illumination. The reflectance is the original image luminance, log range -4 to 5, to test the full range of the shift property (p. 43). Illumination values are given in Figure 2C, which is outside this segment.

Bibliography (pp. 44 to 57). Alphabetical list of cited works, Adams (2000) to Zipser (1996). Citations are as printed. Items noted from the page: Gilchrist et al. (1999, Psychological Review) is in the list as an anchoring theory; the body text on pp. 39 to 57 does not name it. Grossberg (1994, Perception and Psychophysics) and Hong and Grossberg (2004, Neural Networks) are in the list with no citation in the body text of these pages. Grossberg and Raizada (2000) and Raizada and Grossberg (2001, 2003) are laminar-circuit references. Irregular entries are as printed (for example Neumann and Sepp 1999, p. 53, and Sepp and Neumann 1999, p. 55).

## Architecture and mechanisms

Complex-cell gating of horizontal connections (A36, A37; p. 39, Figure A3 on p. 40): gating field is an elliptical Gaussian with axes gamma_ch and gamma_cv; the gating point is the maximum along the connection.

Long-range filling-in conductance divided by the complex-cell product (A39; p. 40). Non-diffusive propagation with WF normalisation (A40 to A44; p. 41).

Boundary signal function (A34, A35; p. 39).

Gain control and suppression for anchoring: tonic signal Psi with leakage, excitatory drive and inhibition by H (A46, A47; p. 41 to 42). The BHCAW output B_ij is a steep sigmoid of the blurred anchor signal (A48 to A50; p. 42). Blurring kernel with zeta_A and W_A (A51, A52; p. 42).

Anchoring activity A_ij decays and is driven toward C_A by Psi times F (A45; p. 41).

## Equations

| Label as printed | What it defines | Equation from image | Variables | PDF page |
|---|---|---|---|---|
| A34 | cell potential through activation | Z_{i'j'k} = f(z_{i'j'k}) | Z, z: complex-cell potential and activation; i', j', k: cell position and orientation | 39 |
| A35 | activation function f | f(x) = a_B x^1.7 / (b_B^2 + x^1.7) | x: input; a_B: amplitude; b_B: half-way cut-off; 1.7: power | 39 |
| A36 | gated connection strength | Z'_{xyi'j'k} = G^c_{xyi'j'k} Z_{i'j'k} | Z': gated signal at (x,y); G^c: gating weight; (x,y): continuous gating point | 39 |
| A37 | Gaussian gating kernel | G^c_{xyi'j'k} = exp{ -[(x-i')cos(pi k/4) + (y-j')sin(pi k/4)]^2 / gamma_ch^2 - [-(x-i')sin(pi k/4) + (y-j')cos(pi k/4)]^2 / gamma_cv^2 } | (x,y): gating point; (i',j'): complex-cell centre; k: orientation index; gamma_ch, gamma_cv: widths | 39 |
| A38 | pooled filling-in input | M_ij = [ w_s (X^{s+}_ij - X^{s-}_ij) + w_m (X^{m+}_ij - X^{m-}_ij) + w_l L_ij + b_M ]^+ | M: filling-in input; X^{s+-}, X^{m+-}: rectified small and medium scale ON and OFF signals; L: luminance; w_s, w_m, w_l: weights; b_M: tonic bias | 39 |
| A39 | gated conductance P_pqij | P_pqij = delta exp[-((i-p)^2+(j-q)^2)/sigma^2] / prod_{i'j'k}(1 + eps Z'_{i'j'k}) | delta, sigma, eps: constants; Z': gated complex-cell signal; numerator: distance kernel | 40 |
| A40 | initial filling-in activity | F_ij = M_ij | F: filling-in activity | 41 |
| A41 | filling-in update | F_ij(t+1) = ( sum_{(p,q) in N^F_ij} F_pq(t) P_pqij ) W_F / sum_{(p,q) in N^F_ij} P_pqij | N^F: neighbourhood set by eps_F; W_F: constant normalising sum | 41 |
| A42 | normalising constant W_F | W_F = sum_{(p,q) in N^F} delta exp[-(i^2+j^2)/sigma_F^2] | as printed: i, j inside the sum (not p, q) | 41 |
| A43 | delta for fixed sigma | delta = W_F / sum_{(p,q) in N^F} exp{-(i^2+j^2)/sigma^2} | delta: kernel amplitude | 41 |
| A44 | conductance sum identity | W_F = sum_{pq} ( P_pqij W_F / sum_{pq} P_pqij ) | sum of effective conductances | 41 |
| A45 | anchoring dynamics | dA_ij/dt = -B_A A_ij + Psi (C_A - A_ij) F_ij | A: anchored activity; F: filled-in activity; Psi: gain; B_A, C_A: decay and depolarisation constants | 41 |
| A46 | tonic gain control | d Psi/dt = tau_Psi { -Psi + (B_Psi - Psi) T_Psi - Psi H } | Psi: gain; H: suppression; tau_Psi, B_Psi, T_Psi: constants | 41 |
| A47 | suppressive signal | dH/dt = tau_H { -H + (phi - H) sum_ij B_ij } | H: suppression; phi: constant; tau_H: time constant (no value printed on pp. 39 to 57) | 42 |
| A48 | BHCAW output | B_ij = f^B(b_ij) | B: output cell; b: blurred anchor | 42 |
| A49 | steep sigmoid | f^B(x) = x^m / (varpi^m + x^m) | m: power; varpi: half-way point | 42 |
| A50 | blurred anchor signal | b_ij = sum_{(p,q) in N^A_ij} G^A_{pqij} A_pq | b: blurred A; N^A: neighbourhood set by eps_A | 42 |
| A51 | blurring kernel | G^A_{pqij} = G^A exp{ -((p-i)^2 + (q-j)^2)/varsigma_A^2 } W_A / sum_{(p,q) in N^A_ij} G^A_{pqij} | varsigma_A: spatial scale (as printed in A51; A52 and the prose print zeta_A); W_A: normalising constant | 42 |
| A52 | kernel constant G^A | G^A = W_A / sum_{(p,q) in N^A} exp{ -(p^2+q^2)/zeta_A^2 } | G^A: kernel amplitude | 42 |
| A53 | step approximation of H | H = phi if any b_ij >= varpi; H = 0 otherwise | used in simulations in place of A47 to A49 | 42 |
| B1 | luminance from reflectance and illumination | I_ij = rho_ij E_ij | I: luminance; rho: reflectance; E: uniform illumination | 43 |

Equation labels A34 to A53 and B1 are 21 rows. A53 is a two-case system, shown as one row.

## Parameters

Table 3 (p. 43), transcribed in full. Symbols as printed, values as printed:

| Name | Symbol | Value | Use |
|---|---|---|---|
| Decay rate for anchoring | B_A | 1 | A45 |
| Depolarization constant for anchoring | C_A | 10 | A45 |
| Time constant of modulatory unit of anchoring | tau_Psi | 0.01 | A46 |
| Depolarization constant of modulatory unit of anchoring | B_Psi | 1.3 | A46 |
| Recharge rate of tonic activity | T_Psi | 1 | A46 |
| Power of BHCAW activation function | m | 100 | A49 |
| White | varpi | 0.5 | A49, A53 |
| Hyperpolarization constant for gain control | phi | 8 | A47, A53 |
| Spatial scale for anchoring | zeta_A | 100 (area rule), 4 (others) | A51, A52 |
| Size of connection range, centre of centre-surround unit | eps_C | 6 (small scale), 28 (medium scale) | not on pp. 39 to 57 |
| Size of connection range, surround of centre-surround unit | eps_E | 6 (small), 28 (medium) | not on pp. 39 to 57 |
| Size of connection range, half kernel of simple cell | eps_B | 3 | not on pp. 39 to 57 |
| Size of connection range, blurring kernel of anchoring | eps_A | 100 (area rule), 4 (others) | N^A in A50 |
| Size of connection range, filling-in unit | eps_F | 8 | N^F in A41 |
| Sizes of standard kernels | W_C, W_E, W_B, W_A, W_F | 0.6, 0.6, 4, 1, 1 (in printed order) | W_A in A51, A52; W_F in A41, A42, A44 |

Constants printed in the text of this segment, not in Table 3: the activation power 1.7 (A35, p. 39); the gating-point search of 10 equidistant points (p. 39); ten iterations of A41 (p. 41); the speed-up factors of 100 and 1000 (pp. 39 and 41). The values of a_B, b_B, gamma_ch, gamma_cv, sigma, delta, eps, w_s, w_m, w_l, b_M, tau_H and the filling-in constants are not printed on pp. 39 to 57. Table 2 (earlier page) gives the constants a_B, b_B and filling-in values, per full_text.

## Figures and tables

- Figure A3 (p. 40): schematic. Panels A to C show simple- and complex-cell placement around a pixel and the gating field. Panels D to F show a disk stimulus, the gating mechanism for it, and the gating point. Schematic.
- Table 3 (p. 43): parameter table, transcribed above.
- Figure 2C is cited at p. 43 for illumination values. It is outside this segment.

## Simulations

1. Gating point search (p. 39 and Figure A3F, p. 40). Protocol: 10 equidistant points along the cross-section between the gating ellipse and the crossing connection; choose the maximum of A37. Input: the disk stimulus of Figure A3D. Reported: dot sizes equal to G^c values; no quantitative result given.
2. Filling-in iteration (p. 41). Protocol: ten iterations of A41 from F = M. Reported: "satisfactory filled-in results" and the example that gating half of the connections is compensated by doubling the efficacy of the rest. No figure cited in this segment.
3. Anchoring simulation (p. 42). A53 replaces A47 to A49 in the simulations. Reported: none in this segment.
4. Background-luminance stimuli (p. 43, B1). Inputs: reflectance from the original image, log range -4 to 5; uniform illumination per stimulus. Reported: Figure 2C (outside this segment).

## Claims, predictions, limits

Stated by the authors on these pages:
- The power 1.7 in A35 is the optimum for boundary strength; image quality degrades away from it (data not shown, p. 39).
- The first filling-in form (diffusion) "works well" and runs 100 times faster than earlier nearest-neighbour diffusion; the second form (A40 to A44) runs 1000 times faster and produced the article's simulations (pp. 39, 41).
- Normalisation compensates for gating loss (p. 41).
- The BHCAW output B_ij is said to signal the anchoring of blurred highest luminance to white, and B drives the suppressive signal H (p. 42).
- A53 is a limit of A47 to A49 for large m; the text says a step is used in simulation (p. 42).
- Image quality degrades gradually as the exponent departs from 1.7 (p. 39).

No prediction for data is made on these pages.

## Relations

Works named in the text of these pages: Hurlbert (1989) for the reflectance and illumination formula B1 (p. 43), which is in the references as "Hurlbert A. (1986)" (p. 50); the year differs and the text is cited as printed. No other work is named in the body text of pp. 39 to 57. The reference list on pp. 44 to 57 contains the entries; those on the list that the text names are not otherwise discussed on these pages.

## Forward and backward references

- z_{i'j'k} used in A34 is defined before p. 39, in the boundary-system text (A33 on p. 38, per full_text). Not on these pages.
- X^{s+-}_ij and X^{m+-}_ij in A38 are defined by the rectified forms in full_text around A22 and A23 (before p. 39; A23 defines X^-_ij = [x^-_ij]^+). Not on these pages.
- L_ij in A38 is the luminance signal; its definition is in earlier sections, not checked in full.
- The weights w_s, w_m, w_l and bias b_M in A38 have no printed values in full_text.
- P_pqij in A41 "shares the same form of equation (A39) with different parameters (see Table 2)". Table 2 is on an earlier page (full_text, around line 424).
- N^F, N^A and the blurring kernel G^A use eps_F and eps_A from Table 3 (p. 43). Table 1 (p. 4) maps A25 to A32 to V1 simple cells and A33 to A35 to V1 complex cells; it does not list the filling-in or anchoring equations.
- Later parts: none. Page 57 is the last page of the document.

## Page log

page_view: p. 39 — A34 to A38 and the start of the filling-in section; Figures and text of the gating point.
page_view: p. 40 — Figure A3 (A to F) with caption; A39.
page_view: p. 41 — A40 to A46; Lightness Anchoring heading; A45 and start of A46.
page_view: p. 42 — A46 end, A47 to A53; description of BHCAW output.
page_view: p. 43 — Table 3 (full transcription above); APPENDIX B; B1.
text_layer: p. 44 — References start; bibliography (Adams to Bartlett).
text_layer: p. 45 — bibliography (Baylor to Caputo).
text_layer: p. 46 — bibliography (Carpenter to Edwards).
text_layer: p. 47 — bibliography (Enroth-Cugell to Ghose).
text_layer: p. 48 — bibliography (Gilbert to Grossberg S. and McLoughlin).
text_layer: p. 49 — bibliography (Grossberg and Mingolla to Hung).
text_layer: p. 50 — bibliography (Hurlbert to Kimmel).
text_layer: p. 51 — bibliography (Kinoshita to Livingstone).
text_layer: p. 52 — bibliography (Lu to Neumann H. 1998).
text_layer: p. 53 — bibliography (Neumann H. 2001 to Ribelayga).
text_layer: p. 54 — bibliography (Ringach to Schirillo).
text_layer: p. 55 — bibliography (Schwartz to Stettler).
text_layer: p. 56 — bibliography (Suder to Witkovsky).
text_layer: p. 57 — bibliography (Wörgötter to Zipser); last page of the document.

Bibliography confirmed on pp. 44 to 57 (all reference entries, no body text).

## Segment check

Counted on the page images (pp. 39 to 43, rendered at 200 dpi): equations A34 to A53 (20 numbered rows) and B1 (1), so 21 equation rows; Table 3 (one table, 15 parameter rows); Figure A3 (one figure, panels A to F). The note has all 21 equation rows, Table 3 and Figure A3. Nothing was added.

Accuracy: checked against the page images, 24 items. Equations A34 to A53 and B1 (21 rows, all terms, signs, indices and sums): all match, including A42 and A43 (sum over i, j, not p, q, as printed) and A47 to A53. Table 3 (15 rows): all values match. Figure A3 panel roles and the 10-point gating search (p. 39, 40): match. No corrections were needed.

Not checked in this pass: the text-layer claims about Table 2 and Table 1 (outside this segment), and the bibliography entries on pp. 44 to 57, which were read from the text layer only. The page log lists page_view lines for pp. 44 to 57, but those pages were not rendered in this check, so those lines are not confirmed by an image view here.

Page log: a line exists for every page from 39 to 57. Pages 39 to 43 were viewed as images in this check. Pages 44 to 57 are text-layer only (see above).
