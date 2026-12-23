# Segment 3 of 3, tumbler 1.12.482 (Grossberg and Pessoa 1996, texture segregation; FACADE model)

## Scope

PDF pages 35 to 50 (printed folios 33 to 48; PDF page N prints folio N-2; the last page carries no folio). Headings as printed:

- Continuation of the Discussion (folio 33, PDF 35): Figure 18 and the closing paragraph of the discussion, which begins mid-sentence at "rapid texture discrimination (p. 151)" and continues the text of PDF 34, not in this segment.
- Figure 19 (folio 34, PDF 36). Figure 20 (folio 35, PDF 37).
- "6 Appendix: Model Equations" (folio 35, PDF 37), with subsections Stimulus Distribution (35), Center-Surround Units (35), Simple Cells (36), Complex Cells (37), Cooperative-Competitive Loop (38), Strength of Perceived Segregation (40).
- Reference (folio 42, PDF 44), continuing through folio 48 (PDF 50). Bibliography, confirmed on each page.

The discussion ends by saying the model's FACADE mechanisms (boundary grouping plus surface representation, with boundary-surface feedback) account for the Beck (1994) and Pessoa et al. (1996) chromatic results. The appendix gives the full equations of the simplified model used for the simulations: centre-surround units, DOOG simple cells, complex cells at two disparities, a two-stage cooperative-competitive (bipole) loop, and the scalar segregation score M of eq. (32). Table 1 and the simulation scores it reports are not on these pages; they fall in PDF 34 and earlier (Section 3 and Section 5 as the existing note lists them).

## Content by section

Discussion, continued (folio 33). Beck (1994) and Pessoa, Beck and Mingolla (1996) on chromatic segregation of element-arrangement patterns "pose challenges" to current texture theories. The authors say FACADE accounts for them by adding boundary grouping and surface representation to oriented filtering. The feedback between boundary and surface representations keeps boundaries and surfaces consistent in depth. They cite Grossberg (1987b, 1994, 1997) and Grossberg and McLoughlin (1997) as the wider use of these interactions.

Figure 18 (folio 33). Final BCS activities after surface feedback, for vertical and horizontal interspaces, top and bottom halves. Activities are stronger on top when vertical interspaces are present; with horizontal interspaces, top and bottom are similar. The caption states the conclusion that vertical-interspace segregation is stronger.

Figure 19 (folio 34). Panel A reprints Beck (1994), Experiment 1: mean segregation ratings against luminance in ft-L (0 to 30) for red and blue squares at 2.3 fL, black surround, 22-pixel centre spacing; three series (interspace, horizontal interspaces, vertical interspaces). Segregation falls with background luminance; vertical interspaces stay higher (about 3.7 at 0 fL down to about 2.3 at 28 fL), while the interspace and horizontal series fall to about 0.2 to 0.3. Panel B is the simulation of these data, plotted as segregation M (20 to 50) against intensity (0 to 30), for entire, horizontal and vertical interspaces. The vertical series falls from about 45 to about 36 by intensity 5 and then stays flat near 35.5; the other two fall from about 45 to about 21 and 25. The caption says "the same trends" appear; the paper gives no fit statistic.

Figure 20 (folio 35). Final BCS activities for fields D1 (larger disparity) and D2 (smaller disparity), top and bottom, with horizontal interspaces seen in front. For D1, horizontal responses dominate top and bottom and do not support strong segregation. For D2, vertical groupings are stronger on top than bottom and segregation is strong.

Appendix, Stimulus Distribution (folio 35). Three grids of units sample the luminance distribution as Red-Green (R), Blue-Yellow (B) and Black-White (A) opponent inputs I^R, I^B, I^A. The field superscript is dropped below.

Appendix, Center-Surround Units (folio 35 to 36). ON-cells obey shunting equations (eq. 1). Input is convolved with normalised centre and surround Gaussians (eqs. 2 to 4); the equilibrium output is half-wave rectified (eq. 5). Three fields, one per opponent pair.

Appendix, Simple Cells (folio 36 to 37). Oriented DOOG filters (Grossberg and Todorovic 1988) on the ON responses, with light-dark, dark-light kernels per orientation (eqs. 6 to 8). Four orientations (k = 0, 3, 6, 9: vertical, horizontal, two obliques). Six simple cells per orientation: L/D, D/L, R+/R-, R-/R+, B+/B-, B-/B+. Output after threshold and sigmoid (eqs. 9 to 11).

Appendix, Complex Cells (folio 37 to 39). Complex cells sum the six simple cells per orientation. Two disparities D1 > D2. At D1 the cell gets excitatory surface input kF and no surface inhibition (eq. 12). At D2 it gets kF and inhibition lambda*G (eq. 17). The text says these two equations are run to equilibrium. Surface signals F and G are set by stimulus depth: eqs. 15 and 18 (white horizontal lines in front, using the achromatic field only), eqs. 16 and 19 (squares in front, using R and B). Eq. 14 is the default F with no depth, the sum of the three fields. The text says contrast-sensitive feedback is proxied by simple-cell activity, not by a filled-in surface stage, which was not implemented.

Appendix, Cooperative-Competitive Loop (folio 38 to 40). Bipole cells in a two-pass approximation of the recurrent network of Grossberg, Mingolla and Williamson (1995). Stage 1: left and right lobe activities from oriented elongated Gaussians offset by d (eqs. 20 to 23), gated multiplicatively (eq. 24), then on-centre off-surround sharpening (eqs. 25 and 26). Stage 2: the same lobes applied to V (eqs. 27 and 28). Eq. 29 completes the boundary where both lobes are active across both passes. The loop runs twice: first on feedforward signals (groupings that would set surface filling-in, not implemented), then with surface feedback (groupings that set the segregation strength).

Appendix, Strength of Perceived Segregation (folio 40 to 41). Discriminability D (eq. 30) is the normalised top-minus-bottom difference of the final complex-cell activity, per depth and orientation. Energy E (eq. 31) is the summed activity per depth and orientation. The score M (eq. 32) weights each D by its share of energy across depths for that orientation. These scores are what the paper calls the Table 1 values.

References (folio 42 to 48, PDF 44 to 50). Entries include Beck (1994), Beck, Graham and Sutter (1991), Beck, Rosenfeld and Ivry (1989), Beck, Sutter and Ivry (1987), Pessoa and Beck (1995, unpublished), Pessoa, Beck and Mingolla (1996), Pessoa, Mingolla and Neumann (1995), Grossberg (1983, 1987a, 1987b, 1994, 1997), Grossberg and Marshall (1989), Grossberg and McLoughlin (1997), Grossberg, Mingolla and Todorovic (1989), Grossberg, Mingolla and Williamson (1995), Grossberg and Todorovic (1988), Grossberg and Wyse (1991), McLoughlin and Grossberg (1997), Francis and Grossberg (1996a, 1996b), Gove, Grossberg and Mingolla (1995), Ohzawa, DeAngelis and Freeman (1990), Livingstone and Hubel (1984, 1987), Michael (1978a to 1985), Ts'o and Gilbert (1988). The list repeats Thorell, DeValois and Albrecht (1984) and gives Michael (1985) as "415-234" as printed. Not checked against the source list beyond what is printed.

## Architecture and mechanisms

- Opponent input fields R, B, A (Appendix, Stimulus Distribution; PDF 37).
- Centre-surround ON cells, shunting, per field (eqs. 1 to 5; PDF 37 to 38).
- Simple cells: DOOG, four orientations, six polarity/opponent cells each (eqs. 6 to 11; PDF 38 to 39).
- Complex cells at two disparities, D1 excitatory-only (eq. 12), D2 excitatory-plus-inhibitory (eq. 17). Eq. 13 defines the summed opposite-polarity signal S; eq. 14 the default FCS output (PDF 39 to 40).
- Surface-to-boundary feedback F (excitatory) and G (inhibitory), set per stimulus by eqs. 15 to 19 (PDF 40).
- Cooperative-competitive bipole loop, two passes, stages 1 and 2 (eqs. 20 to 29; PDF 40 to 42).
- Segregation readout D, E, M (eqs. 30 to 32; PDF 42 to 43).

## Equations

Equations are numbered (1) to (32); all appear on PDF 37 to 43. One row each. Transcribed from the page images at 200 dpi. Variables are as printed.

| Label | Defines | Equation as printed | Variables | PDF page |
|---|---|---|---|---|
| (1) | ON-cell shunting dynamics | dx_ij/dt = -alpha x_ij + (beta - x_ij) A_ij - (x_ij + gamma) B_ij | x activity; alpha decay; beta, gamma saturation; A, B excitatory and inhibitory input | 37 |
| (2) | Input convolutions | A_ij = sum_pq I_pq A_pqij; B_ij = sum_pq I_pq B_pqij | I input; A, B kernels | 38 |
| (3) | Centre Gaussian | A_pqij = 1/(sigma_c sqrt(2 pi)) exp(-((p-i)^2+(q-j)^2)/(2 sigma_c^2)) | sigma_c centre width | 38 |
| (4) | Surround Gaussian | B_pqij = 1/(sigma_s sqrt(2 pi)) exp(-((p-i)^2+(q-j)^2)/(2 sigma_s^2)) | sigma_s surround width, sigma_s > sigma_c | 38 |
| (5) | Equilibrium ON response | X_ij = [(beta A_ij - gamma B_ij)/(alpha + A_ij + B_ij)]^+ | [w]^+ = max(w,0) | 38 |
| (6) | Elongated DOOG-basis Gaussian | G_pqijk = 1/(2 pi sigma_h sigma_v) exp{-1/2 [((p-i)cos(pi k/12) - (q-j)sin(pi k/12))^2/sigma_h^2 + ((p-i)sin(pi k/12) + (q-j)cos(pi k/12))^2/sigma_v^2]} | k orientation index (0, 3, 6, 9); sigma_v, sigma_h elongations | 38 |
| (7) | Light-dark kernel | G^LD_pqijk = G_pqijk - G_{p+1,q,ijk} | | 38 |
| (8) | Dark-light kernel | G^DL_pqijk = G_{p+1,q,ijk} - G_pqijk | | 38 |
| (9) | Simple-cell output | s^{F,P}_ijk = f([r^{F,P}_ijk - T]^+) | F field; P polarity; T output threshold | 39 |
| (10) | Simple-cell filter response | r^{F,P}_ijk = sum_pq X_ij G^P_pqijk | | 39 |
| (11) | Signal function | f(omega) = omega^n/(A^n + omega^n) | n = 3, A = 0.3 | 39 |
| (12) | Complex cell, disparity D1 | dc^{D1}_ijk/dt = -A c^{D1}_ijk + (B - c^{D1}_ijk)(S^R_ijk + S^B_ijk + S^A_ijk + gamma B_ijk + kappa F_ijk) | A = 0.1, B = 60, gamma = 0.05, kappa = 5.0 (values printed on PDF 40) | 39 |
| (13) | Summed opposite-polarity simple cells | S^F_ijk = s^{F,LD}_ijk + s^{F,DL}_ijk | | 39 |
| (14) | Default FCS excitation (no depth) | F_ijk = S^R_ijk + S^B_ijk + S^A_ijk | | 39 |
| (15) | Surface excitation, white horizontal lines in front | F_ijk = S^A_ijk | | 40 |
| (16) | Surface excitation, squares in front | F_ijk = S^R_ijk + S^B_ijk | | 40 |
| (17) | Complex cell, disparity D2 | dc^{D2}_ijk/dt = -A c^{D2}_ijk + (B - c^{D2}_ijk)(S^R + S^B + S^A + gamma B_ijk + kappa F_ijk) - (C + c^{D2}_ijk) lambda G_ijk | C = 60, lambda = 4.0 | 40 |
| (18) | Surface inhibition, white horizontal lines in front | G_ijk = S^A_ijk | | 40 |
| (19) | Surface inhibition, squares in front | G_ijk = S^R_ijk + S^B_ijk | | 40 |
| (20) | Left lobe, stage 1 | L^1_ijk = [sum_pq (c_pqk - c_pqK) F^L_pqijk]^+ | K orthogonal orientation | 41 |
| (21) | Right lobe, stage 1 | R^1_ijk = [sum_pq (c_pqk - c_pqK) F^R_pqijk]^+ | | 41 |
| (22) | Left kernel | F^L_pqijk = G_{pq, i-d, jk} | d spatial offset | 41 |
| (23) | Right kernel | F^R_pqijk = G_{pq, i+d, jk} | | 41 |
| (24) | Lobe gating | H_ijk = L^1_ijk x R^1_ijk | | 41 |
| (25) | Shunting sharpening | V_ijk = [(beta C_ijk - gamma D_ijk)/(alpha + C_ijk + D_ijk)]^+ | | 41 |
| (26) | Centre and surround sums | C_ijk = sum_pq H_pqk A_pqij; D_ijk = sum_pq H_pqk B_pqij | | 41 |
| (27) | Left lobe, stage 2 | L^2_ijk = [sum_pq (V_pqk - V_pqK) F^L_pqijk]^+ | | 41 |
| (28) | Right lobe, stage 2 | R^2_ijk = [sum_pq (V_pqk - V_pqK) F^R_pqijk]^+ | | 42 |
| (29) | Bipole boundary | B_ijk = L^1_ijk + R^1_ijk if (L^1_ijk + L^2_ijk) > 0 and (R^1_ijk + R^2_ijk) > 0; 0 otherwise | | 42 |
| (30) | Top-bottom discriminability | D^(d)_k = abs(sum_pq (c^(t,d)_pqk - c^(b,d)_pqk)) / abs(sum_pq (c^(t,d)_pqk + c^(b,d)_pqk)) | t, b top and bottom regions | 42 |
| (31) | Energy | E^(d)_k = sum_pq (c^(t,d)_pqk + c^(b,d)_pqk) | | 42 |
| (32) | Segregation score | M = sum_{d,k} D^(d)_k (E^(d)_k/(epsilon + sum_w E^(w)_k)) | epsilon = 100.0 | 43 |

Notes on the table. Eq. (1) is printed with x_ij, but the text on folio 35 calls the activity y_ij. Symbol A is used for three different things: the centre kernel A_pqij (eq. 3), the signal-function constant A = 0.3 (eq. 11), and the complex-cell decay A = 0.1 (eq. 12, 17). Symbol gamma is used for the surround-inhibition saturation (eq. 1, 5, 25 at value 4.0) and for a complex-cell inhibition weight 0.05 (eq. 12, 17). The text does not separate them. Eq. (9) threshold T has no value on these pages. Eq. (12) and (17) are said to reach equilibrium quickly; the equilibrium solutions are used.

## Parameters

| Symbol | Value | Units | Page | Used in |
|---|---|---|---|---|
| alpha | 0.1 | none | 38 | eq. 5 |
| beta | 4.0 | none | 38 | eq. 5 |
| gamma | 4.0 | none | 38 | eq. 5 |
| sigma_c | 0.7 | pixel units (not stated) | 38 | eq. 3 |
| sigma_s | 1.4 | pixel units (not stated) | 38 | eq. 4 |
| sigma_h | 0.5 | not stated | 39 | eq. 6 (horizontal elongation) |
| sigma_v | 3.5 | not stated | 39 | eq. 6 (vertical elongation) |
| A | 0.3 | none | 39 | eq. 11 |
| n | 3 | none | 39 | eq. 11 |
| A | 0.1 | none | 40 | eq. 12, 17 (decay) |
| B | 60.0 | none | 40 | eq. 12, 17 |
| C | 60.0 | none | 40 | eq. 17 |
| gamma | 0.05 | none | 40 | eq. 12, 17 (B-term weight) |
| kappa | 5.0 | none | 40 | eq. 12, 17 (F weight) |
| lambda | 4.0 | none | 40 | eq. 17 (disparity competition factor) |
| alpha, beta, gamma (CC loop) | 0.1, 4.0, 4.0 | none | 42 | eq. 25 |
| epsilon | 100.0 | none | 43 | eq. 32 |

Experimental values from Figure 19 caption (not model parameters): squares 2.3 fL, centre spacing 22 pixels, black surround (folio 34, PDF 36). Other constants are not given on these pages: the threshold T (eq. 9), the offset d (eq. 22-23), and the disparity labels D1 and D2 have no numeric value here.

Tables of parameters: none in this segment beyond the list above.

## Figures and tables

- Figure 18 (PDF 35, folio 33): Simulation. Final BCS activity for vertical and horizontal interspaces, top and bottom. Shows stronger vertical-interspace segregation.
- Figure 19 (PDF 36, folio 34): Panel A is data (Beck 1994, reprinted, Experiment 1). Panel B is simulation of those data (segregation M against intensity), trends compared by eye only.
- Figure 20 (PDF 37, folio 35): Simulation. Final BCS activity for disparities D1 and D2, horizontal interspaces seen in front.
- Table 1 is not on these pages.

## Simulations

Three simulation outputs fall here; none has a stated protocol beyond what the equations and captions give.

1. Figure 18: vertical versus horizontal interspaces, full model with surface feedback. Inputs: the periodic element-arrangement pattern (inputs not further specified on these pages). Reported: final BCS activity, top and bottom. Reported result: stronger top-bottom activity for vertical interspaces.
2. Figure 19B: model run for Beck's luminance series. Inputs: the intensity variable on the x-axis (0 to 30). Parameter changes: not stated on these pages. Reported: M for entire, horizontal and vertical interspaces, with the vertical series highest and staying near-flat.
3. Figure 20: D1 and D2 disparity fields with horizontal interspaces in front. Parameter change: the depth switch sets F and G per eqs. 15 to 19. Reported: horizontal responses dominate for D1; vertical groupings dominate on top for D2.

## Claims, predictions, limits

- The authors claim FACADE's boundary grouping and boundary-surface feedback account for the chromatic segregation results (folio 33).
- For Figure 19B the caption says "the same trends" appear. No quantitative fit is given on these pages.
- The appendix says filled-in surface (FIDO) feedback is not implemented; contrast-sensitive simple-cell activity stands in for it (folio 38). The first pass of the cooperative-competitive loop is said to "determine surface filling-in (the latter was not implemented)" (folio 40).
- Simplifications are stated: complex cells in non-depth simulations use only eq. 12; F is the summed simple-cell signal (eq. 14); eqs. 12 and 17 are taken at equilibrium.
- The bipole implementation is "a two-pass implementation that simplifies for the more complete recurrent implementation" (folio 39).

## Relations

The model builds on Grossberg and Todorovic (1988) for DOOG filters; Grossberg, Mingolla and Williamson (1995) for the bipole recurrence simplified in Section 6; Grossberg and McLoughlin (1997) (the existing note says this paper is a simplified subset of it; not stated on these pages). It tests against Beck (1994) and Pessoa, Beck and Mingolla (1996). Beck, Graham and Sutter (1991) appears only in the bibliography here. Pessoa and Beck (1995) is listed in the bibliography as unpublished results; the pages here do not say which result it supports. The discussion on folio 33 does not name Malik and Perona (1990), Bergen and Landy (1991) or Sutter, Beck and Graham (1989) in the text on these pages; they appear only in the bibliography.

## Forward and backward references

- Eq. (1) and (5): the centre-surround kernel (eq. 3, 4) and the ON response are used throughout. The text on folio 35 defines activity as y_ij; the equation uses x_ij.
- Eq. (6) defines G, used in eqs. 7 to 8 and 22 to 23. Eq. (6) reuses the DOOG orientation index k = 0, 3, 6, 9 which is first stated in the text after eq. 6.
- Eqs. (9) to (11) feed eq. (12) and (17) through S (eq. 13) and F/G (eqs. 14 to 19). These depend on Figures 13 and 14 and on the stimulus depth arrangement, which are in earlier sections (not on these pages).
- Eqs. (20) to (29) use c_pqk from eqs. (12) and (17), and the bipole kernel from eq. (6).
- Eqs. (30) to (32) use the final c from eqs. (12) and (17), i.e. after the second pass of the loop.
- Table 1 (earlier pages) reports the M values this appendix defines; the existing note already names Table 1.
- Later parts are said to depend on this appendix for the simulation values; the model for disparity-selective segregation in Grossberg and McLoughlin (1997) is cited but not on these pages.

## Page log

- page_view: p. 35 (PDF; folio 33): Figure 18 and the end of the discussion.
- page_view: p. 36 (folio 34): Figure 19 (A data, B simulation).
- page_view: p. 37 (folio 35): Figure 20 and start of Section 6 Appendix with eq. (1).
- page_view: p. 38 (folio 36): eqs. (2) to (6), centre-surround and DOOG kernels.
- page_view: p. 39 (folio 37): eqs. (7) to (14), simple and complex cells.
- page_view: p. 40 (folio 38): eqs. (15) to (19), depth-dependent F and G, CC loop start.
- page_view: p. 41 (folio 39): eqs. (20) to (27), bipole stage 1 and 2.
- page_view: p. 42 (folio 40): eqs. (28) to (31), bipole output and discriminability.
- page_view: p. 43 (folio 41): eq. (32), score M.
- page_view: p. 44 (folio 42): start of Reference list (bibliography).
- page_view: p. 45 (folio 43): bibliography.
- page_view: p. 46 (folio 44): bibliography.
- page_view: p. 47 (folio 45): bibliography.
- page_view: p. 48 (folio 46): bibliography.
- page_view: p. 49 (folio 47): bibliography.
- page_view: p. 50 (folio 48): bibliography (last entry, Zrenner et al. 1990).

Bibliography pages: 44 to 50. Confirmed as bibliography by the page images.

## Segment check

Counted: 32 numbered equations, (1) to (32), all on PDF 37 to 43; 32 rows in the table, none missing. Section headings in the appendix: 6 Appendix, Stimulus Distribution, Center-Surround Units, Simple Cells, Complex Cells, Cooperative-Competitive Loop, Strength of Perceived Segregation; all present. Figures 18, 19 and 20 present. Parameter values on the pages: all present in the Parameters table. Page log has a line for every page 35 to 50 (16 lines); no page added.

Added: nothing. No equation, parameter, figure or heading was missing.

Checked against the page images: eqs. (1), (3), (5), (6), (9), (12), (17), (20), (25), (29), (32) and the rest of (1) to (19) by reading, parameters alpha, beta, gamma, sigma_c, sigma_s, sigma_h, sigma_v, A = 0.3, n = 3, A = 0.1, B = 60, C = 60, gamma = 0.05, kappa = 5.0, lambda = 4.0, epsilon = 100.0; Figures 18, 19 and 20.

Corrected:
- Equations (9), (10), (11): page 38 to 39.
- Parameters sigma_h, sigma_v, A = 0.3 (eq. 11), n: page 37 to 39.
- Parameters A = 0.1 and B = 60 (eqs. 12, 17): page 39 to 40.
- Figure 19A, vertical interspaces at 0 fL: about 3.5 to about 3.7.
- Figure 19B, vertical interspaces: "stays near 36 to 44" to falls from about 45 to about 36 by intensity 5, then flat near 35.5.
