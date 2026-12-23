# Segment 3 of 3, tumbler 1.12.436: PDF pages 37 to 52

Page numbers below are PDF pages. The printed folio is one less (PDF 37 prints "36").

## Scope

PDF pages 37 to 52. Pages 37 to 48 are Appendix A (LGN, V1 layers 4, 3B and 2/3A, V2 layers 4, 3B and 2/3A, V4), the start of Appendix B (the obligate theorem and its proof, cases 1 to 9), and the Figure 19 and Figure 20 pages. Pages 49 to 52 are the reference list, confirmed by page view as bibliography.

Section headings as printed:
- Appendix A (PDF 37, first part): unheaded text, then "LGN" (37), "V1 layer 4 simple cells" (37).
- PDF 38: "Layer 3B monocular simple cells", "Layer 3B inhibitory cells", "Layer 3B binocular cells" (heading begins on 38).
- PDF 39: Figure 19 with caption; "Layer 2/3A monocular and binocular complex cells"; "V2 layer 4".
- PDF 40: Table 1 (allelotropic shifts); "V2 layer 3B"; Table 2 (inhibition coefficients m_dd').
- PDF 41: unheaded robustness paragraph; "V2 layer 2/3A complex cells"; "V4" (begins 41 and continues on 42).
- PDF 42: "Appendix B: Proof of the Obligate theorem"; "Obligate Theorem" (B1 to B5, B6 to B10 begin here and on 43).
- PDF 43: parameter ordering (B6) and cases (1) to (4) (B7 to B10); Figure 18 cross-reference sentence.
- PDF 44: Figure 20 (phase plots); "Proof"; Case 1 (B11 to B13).
- PDF 45 to 48: Proof continued (cases 1 to 9).
- PDF 49 to 52: "References".

What this part does. It gives the printed equations and constants of the model circuit term by term: an LGN shunting stage, monocular simple cells in V1 layer 4, the layer 3B monocular and binocular cells with their inhibitory interneurons, V1 layer 2/3A complex cells, V2 layer 4 (binocular sum along lines of sight), the V2 disparity filter in layer 3B, V2 layer 2/3A scaling, and V4 boundary-gated diffusion of lightness. Appendix B proves that the layer 3B binocular cell is "obligate": it is active only when its two monocular inputs are of comparable size. The proof works through nine sign cases and finds the equilibrium of each. Nothing here is a simulation result except Figure 19 (a simulated versus calculated check of one cell).

## Content by section

- LGN (p37, A1 to A3). Shunting on-centre off-surround membrane equation, Gaussian off-surround kernel, and the steady state used in the simulations. The authors say the network discounts the illuminant and normalises contrast, citing Grossberg and Todorovic (1988).
- V1 layer 4 simple cells (p37 to p38, A4 to A6). Monocular Gabor simple cells, one contrast polarity each. The light-dark cells are the negative of the dark-light cells. The Gabor kernel has r = p for vertical boundaries and r = q for horizontal boundaries.
- Layer 3B monocular simple cells (p38, A7). Half-wave rectified layer 4 output doubled to compensate for having one eye.
- Layer 3B inhibitory cells (p38, A8, A9). Vertical-only interneurons, one per eye and polarity, driven by layer 4 at the matching position and disparity. They inhibit each other and the binocular cells. Constants gamma_2 and beta are given (4.5 and 4).
- Layer 3B binocular cells (p38, A10). Vertical binocular cells, summed left and right input less inhibition from the interneurons. The authors say (text after A10) the exact values of alpha and gamma_1 are not critical; Appendix B proves this under constraints. They state the cells act as Poggio's obligate cells. A10 was solved at equilibrium using the Appendix B theorem to speed simulation.
- Figure 19 (p39). Simulated versus calculated output of one layer 3B binocular cell. The two surfaces have the same shape.
- Layer 2/3A complex cells (p39, A11). Sum of rectified both-polarity layer 3B output, monocular or binocular.
- V2 layer 4 (p39, A12, A13). Horizontal cells sum left and right monocular inputs displaced by the allelotropic shift s, each rectified above threshold theta. Vertical cells combine the binocular input with monocular input weighted by beta. The authors say (text) that V2 layer 4 combines the two eyes, citing Hubel and Livingstone (1987).
- Table 1 (p40). Allelotropic shift s by disparity: very near -8, near -4, zero 0, far +4, very far +8. Text: a left monocular contour must shift further right for a far match, and a right contour in the opposite direction.
- V2 layer 3B (p40, A14, A15). Horizontal cells are rectified layer 4 output (A14). Vertical cells form the disparity filter (A15): each cell is inhibited by the cells that share one of its monocular lines of sight, weighted by m_dd' (Table 2), and by the same 2D position at every other disparity, weighted by mu. The authors say (text on p41) the filter is symmetric about the fixation plane and favours zero disparity, and is robust to parameter choice.
- Table 2 (p40). Inhibition coefficients m_dd' across V. Near, Near, Zero, Far, V. Far (see Parameters).
- V2 layer 2/3A complex cells (p41, A16). Scaling by 50, so V2 plots match V1 scale.
- V4 (p41 to p42, A17 to A23). Lightness input from the LGN via the blob and thin stripe streams, summed across the two eyes displaced by s (A17). Diffusion to nearest neighbours (A19), solved iteratively to equilibrium (A18). The gating coefficients P (A20 to A23) fall off with boundary signals T (from V1 and V2) and Y (other lattice terms). The boundary lattice is offset by [0.5, 0.5] from the lightness lattice. Wrap-round at edges. The authors say (text, p41) that lightness fills in with a lateral spread gated and contained by boundary signals, following Grossberg and Todorovic (1988).
- Appendix B, obligate theorem (p42 to p48). System (B1) to (B5) for the dark-light binocular cell and its four interneuron pairs. Parameter condition (B6). Equilibria for four case groups (B7 to B10), then a proof by nine cases (cases 1 to 9, B11 to B63). The authors say the proof is by phase-plane analysis (Figure 20) and that activities converge exponentially to unique equilibria for constant inputs. Case 1 uses a linear Jacobian with eigenvalues -gamma_2 plus or minus beta (B18); case 2 has one eigenvalue -gamma_2 (B28).
- Figure 20 (p44). Phase plots for case 1 (a) and case 2 (b). Nullcline intercepts are S/gamma_2 and S/beta.
- References (p49 to p52). Bibliography only. Some entries in the printed list are duplicated or spliced in the text layer; the page is the reference.

## Architecture and mechanisms

- LGN shunting on-centre off-surround, discounting the illuminant (A1 to A3), p37.
- V1 layer 4 monocular simple cells with Gabor kernel and half-wave rectification, dark-light and light-dark polarity (A4 to A6), p37 to p38.
- Layer 3B monocular simple cells, rectified and doubled (A7), p38.
- Layer 3B vertical inhibitory interneurons, one per eye and polarity, mutually inhibitory and inhibiting the binocular cells (A8, A9), p38.
- Layer 3B vertical binocular cells, obligate in the Poggio (1991) sense (A10, Appendix B), p38 and p42 to p48.
- Layer 2/3A complex cells pool both polarities (A11), p39.
- V2 layer 4: horizontal binocular sum along lines of sight with threshold theta (A12), vertical binocular plus monocular terms with beta (A13), p39.
- V2 layer 3B disparity filter with line-of-sight and depth inhibition (A15, Table 2), p40.
- V2 layer 2/3A scaling (A16), p41.
- V4 boundary-gated diffusion on an offset lattice (A17 to A23), p41 to p42.

## Equations

Rows follow the printed order. Transcriptions are read from the page image. "Page view" is the PDF page.

| Label as printed | What it defines | Equation as printed (transcribed from image) | Variables | PDF page |
|---|---|---|---|---|
| A1 | LGN membrane equation | dX^{L/R}_ij/dt = -eps X^{L/R}_ij + (a - X^{L/R}_ij) I^{L/R}_ij - X^{L/R}_ij sum_{p≠i, q≠j} g_pqij I^{L/R}_pq | X, I, a, eps, g | 37 |
| A2 | Gaussian off-surround | g_pqij = exp(-((p-i)^2+(q-j)^2)/(2 sigma^2)) | g, sigma | 37 |
| A3 | LGN steady state | X^{L/R}_ij = a I^{L/R}_ij / (eps + sum_{p,q} g_pqij I^{L/R}_ij) | X, a, eps | 37 |
| A4 | Monocular simple cell, dark-light | S^{H/V,L/R,+}_ij = sum_{p,q} k^{H/V}_pq [X^{L/R}_{i+p, j+q}]^+ | S, k, X | 37 |
| A5 | Gabor kernel | k^{H/V}_pq = phi sin(2 pi r / tau) exp(-(1/2)(p^2/sigma_p^2 + q^2/sigma_q^2)) | phi, tau, sigma_p, sigma_q, r | 38 |
| A6 | Simple cell, light-dark | S^{H/V,L/R,-}_ij = -S^{H/V,L/R,+}_ij = -sum_{p,q} k^{H/V}_pq [X^{L/R}_{i+p,j+q}]^+ | S, k | 38 |
| A7 | Layer 3B monocular cell | B^{H/V,L/R,+/-}_ij = 2 [S^{H/V,L/R,+/-}_ij]^+ | B, S | 38 |
| A8 | Inhibitory interneuron, left eye | Q^{V,L,+/-}_ijd = (1/gamma_2)([S^{V,L,+/-}_{(i+s)j}]^+ - beta([Q^{V,R,+/-}_ijd]^+ + [Q^{V,R,-/+}_ijd]^+ + [Q^{V,L,-/+}_ijd]^+)) | Q, S, gamma_2, beta, s | 38 |
| A9 | Inhibitory interneuron, right eye | Q^{V,R,+/-}_ijd = (1/gamma_2)([S^{V,R,+/-}_{(i-s)j}]^+ - beta([Q^{V,L,+/-}_ijd]^+ + [Q^{V,L,-/+}_ijd]^+ + [Q^{V,R,-/+}_ijd]^+)) | Q, S, gamma_2, beta, s | 38 |
| A10 | Binocular cell at equilibrium | B^{V,B,+/-}_ijd = (1/gamma_1)([S^{V,L,+/-}_{(i+s)j}]^+ + [S^{V,R,+/-}_{(i-s)j}]^+ - alpha([Q^{V,L,+/-}_ijd]^+ + [Q^{V,L,-/+}_ijd]^+ + [Q^{V,R,+/-}_ijd]^+ + [Q^{V,R,-/+}_ijd]^+)) | B, gamma_1, alpha | 38 |
| A11 | Layer 2/3A complex cell | C^{H/V,L/R/B}_ijd = [B^{H/V,L/R/B,+}_ijd]^+ + [B^{H/V,L/R/B,-}_ijd]^+ | C, B | 39 |
| A12 | V2 layer 4 horizontal | J^H_ijd = [C^{H,L}_{(i+s)j} - theta]^+ + [C^{H,R}_{(i-s)j} - theta]^+ | J, C, theta, s | 39 |
| A13 | V2 layer 4 vertical | J^V_ijd = [C^{V,B}_ijd - theta]^+ + beta([C^{V,L}_{(i+s)j} - theta]^+ + [C^{V,R}_{(i-s)j} - theta]^+) | J, beta | 39 |
| A14 | V2 layer 3B horizontal | N^H_ijd = [J^H_ijd]^+ | N, J | 40 |
| A15 | V2 disparity filter, vertical, dynamic | dN^V_ijd/dt = -N^V_ijd + [J^V_ijd - delta^V]^+ - eta sum_{d'≠d} ( m_dd' [N^V_{(i+s'-s) j d'}]^+ + m_dd' [N^V_{(i+s-s') j d'}]^+ + mu [N^V_{ijd'}]^+ ) | N, J, delta^V, eta, m_dd', mu, s, s' | 40 |
| A16 | V2 layer 2/3A scaling | T^{H/V}_ijd = 50 [N^{H/V}_ijd]^+ | T, N | 41 |
| A17 | V4 lightness input | Z_ijd = [X^L_{(i+s)j}]^+ + [X^R_{(i-s)j}]^+ | Z, X, s | 41 |
| A18 | V4 diffusion, steady state, iterated | W_ijd = (Z_ijd + sum_{p,q in n_ij} W_pqd P_pqijd) / (1 + sum_{p,q in n_ij} P_pqijd) | W, Z, P | 41 |
| A19 | Nearest-neighbour set | n_ij = {(i,j-1), (i-1,j), (i+1,j), (i,j+1)} | n_ij | 41 |
| A20 | Gating P, neighbour (i-1,j) | P_pqijd = f / (1 + h(T^H_{(i-0.5)(j+0.5)d} + T^V_{(i-0.5)(j+0.5)d} + Y^H_{(i-0.5)(j-0.5)d} + Y^V_{(i-0.5)(j-0.5)d})), p = i-1, q = j | P, f, h, T, Y | 41 |
| A21 | Gating P, neighbour (i+1,j) | P_pqijd = f / (1 + h(T^H_{(i+0.5)(j+0.5)d} + T^V_{(i+0.5)(j+0.5)d} + Y^H_{(i+0.5)(j-0.5)d} + Y^V_{(i+0.5)(j-0.5)d})), p = i+1, q = j | P, f, h | 41 |
| A22 | Gating P, neighbour (i,j-1) | P_pqijd = f / (1 + h(T^H_{(i-0.5)(j-0.5)d} + T^V_{(i-0.5)(j-0.5)d} + Y^H_{(i+0.5)(j-0.5)d} + Y^V_{(i+0.5)(j-0.5)d})), p = i, q = j-1 | P, f, h | 42 |
| A23 | Gating P, neighbour (i,j+1) | P_pqijd = f / (1 + h(T^H_{(i-0.5)(j+0.5)d} + T^V_{(i-0.5)(j+0.5)d} + Y^H_{(i+0.5)(j+0.5)d} + Y^V_{(i+0.5)(j+0.5)d})), p = i, q = j+1 | P, f, h | 42 |
| B1 | Obligate system, binocular cell, dark-light | dB^{V,B,+}_ijd/dt = -gamma_1 B^{V,B,+}_ijd + ([S^{V,L,+}_{(i+s)j}]^+ + [S^{V,R,+}_{(i-s)j}]^+) - alpha([Q^{V,L,+}]^+ + [Q^{V,L,-}]^+ + [Q^{V,R,+}]^+ + [Q^{V,R,-}]^+) | B, S, Q | 42 |
| B2 | Interneuron, left, dark-light | dQ^{V,L,+}_ijd/dt = -gamma_2 Q^{V,L,+} + [S^{V,L,+}_{(i+s)j}]^+ - beta([Q^{V,R,+}]^+ + [Q^{V,R,-}]^+ + [Q^{V,L,-}]^+) | Q, S | 42 |
| B3 | Interneuron, right, dark-light | dQ^{V,R,+}_ijd/dt = -gamma_2 Q^{V,R,+} + [S^{V,R,+}_{(i-s)j}]^+ - beta([Q^{V,L,+}]^+ + [Q^{V,L,-}]^+ + [Q^{V,R,-}]^+) | Q, S | 42 |
| B4 | Interneuron, left, light-dark | dQ^{V,L,-}_ijd/dt = -gamma_2 Q^{V,L,-} + [S^{V,L,-}_{(i+s)j}]^+ - beta([Q^{V,R,-}]^+ + [Q^{V,R,+}]^+ + [Q^{V,L,+}]^+) | Q, S | 42 |
| B5 | Interneuron, right, light-dark | dQ^{V,R,-}_ijd/dt = -gamma_2 Q^{V,R,-} + [S^{V,R,-}_{(i-s)j}]^+ - beta([Q^{V,L,-}]^+ + [Q^{V,L,+}]^+ + [Q^{V,R,+}]^+) | Q, S | 42 |
| B6 | Parameter ordering | 0 < beta < gamma_2 < alpha < gamma_2 + beta; gamma_1 > 0 | constants | 43 |
| B7 | Case (1) equilibrium | B^{V,B,+}_ijd = (1/gamma_1)(1 - alpha/(gamma_2+beta))(S^{V,L,+}_{(i+s)j} + S^{V,R,+}_{(i-s)j}); conditions 0 < S^{V,L,+}, S^{V,R,+}; S^{V,L,-}, S^{V,R,-} < 0; beta/gamma_2 <= S^{L,+}/S^{R,+} and beta/gamma_2 <= S^{R,+}/S^{L,+} | B, S | 43 |
| B8 | Case (2) equilibrium | B^{V,B,+}_ijd = (1/gamma_1)(S^{V,R,+}_{(i-s)j} + (1 - alpha/gamma_2) S^{V,L,+}_{(i+s)j}); condition S^{V,R,+}/S^{V,L,+} < beta/gamma_2 | B, S | 43 |
| B9 | Case (3) equilibrium | B^{V,B,+}_ijd = (1/gamma_1)(S^{V,L,+}_{(i+s)j} + (1 - alpha/gamma_2) S^{V,R,+}_{(i-s)j}); condition S^{V,L,+}/S^{V,R,+} < beta/gamma_2 | B, S | 43 |
| B10 | All other values (case 4) | B^{V,B,+}_ijd <= 0 | B | 43 |
| B11 | Case 1 conditions | 0 < S^{V,L,+}_{(i+s)j}, S^{V,R,+}_{(i-s)j}; S^{V,L,-}, S^{V,R,-} < 0; beta/gamma_2 <= S^{V,L,+}/S^{V,R,+} and beta/gamma_2 <= S^{V,R,+}/S^{V,L,+} | S | 44 |
| B12 | Q^{L,-}, Q^{R,-} at large times | Q^{V,L,-}_ijd, Q^{V,R,-}_ijd <= 0 | Q | 44 |
| B13 | Approximate Q^{L,+}, case 1 | dQ^{V,L,+}_ijd/dt = -gamma_2 Q^{V,L,+} + S^{V,L,+}_{(i+s)j} - beta [Q^{V,R,+}]^+ | Q, S | 44 |
| B14 | Approximate Q^{R,+}, case 1 | dQ^{V,R,+}_ijd/dt = -gamma_2 Q^{V,R,+} + S^{V,R,+}_{(i-s)j} - beta [Q^{V,L,+}]^+ | Q, S | 45 |
| B15 | Inequality, S^{R,+} against S^{L,+} | 0 < S^{V,R,+}_{(i-s)j}/gamma_2 <= S^{V,L,+}_{(i+s)j}/beta | S | 45 |
| B16 | Inequality, S^{L,+} against S^{R,+} | 0 < S^{V,L,+}_{(i+s)j}/gamma_2 <= S^{V,R,+}_{(i-s)j}/beta | S | 45 |
| B17 | Nonnegative Q at crossing | 0 <= Q^{V,L,+}_ijd, Q^{V,R,+}_ijd | Q | 45 |
| B18 | Linear Jacobian, case 1 | J = [[-gamma_2, -beta], [-beta, -gamma_2]]; eigenvalues -gamma_2 +/- beta | J | 45 |
| B19 | Sum of Q, dynamics | d/dt(Q^{V,L,+} + Q^{V,R,+}) = -(gamma_2+beta)(Q^{V,L,+} + Q^{V,R,+}) + (S^{V,L,+} + S^{V,R,+}) | Q, S | 45 |
| B20 | Equilibrium sum of Q | Q^{V,L,+} + Q^{V,R,+} = (S^{V,L,+}_{(i+s)j} + S^{V,R,+}_{(i-s)j})/(gamma_2+beta) | Q, S | 45 |
| B21 | Approximate B, case 1 | dB^{V,B,+}_ijd/dt = -gamma_1 B + (1 - alpha/(gamma_2+beta))(S^{V,L,+}_{(i+s)j} + S^{V,R,+}_{(i-s)j}) | B, S | 45 |
| B22 | Equilibrium of B21 | B^{V,B,+}_ijd = (1/gamma_1)(1 - alpha/(gamma_2+beta))(S^{V,L,+}_{(i+s)j} + S^{V,R,+}_{(i-s)j}) | B, S | 45 |
| B23 | Case 2 conditions | 0 < S^{V,L,+}, S^{V,R,+}; S^{V,L,-}, S^{V,R,-} < 0; S^{V,R,+}_{(i-s)j}/S^{V,L,+}_{(i+s)j} < beta/gamma_2 | S | 45 |
| B24 | Case 2 sign of Q^{R,+} | Q^{V,R,+}_ijd < 0 | Q | 45 |
| B25 | Case 2 sign of Q^{L,+} | Q^{V,L,+}_ijd > 0 | Q | 45 |
| B26 | Case 2 Q^{L,+} equation | dQ^{V,L,+}_ijd/dt = -gamma_2 Q^{V,L,+} + S^{V,L,+}_{(i+s)j} | Q, S | 46 |
| B27 | Case 2 Q^{R,+} equation | dQ^{V,R,+}_ijd/dt = -gamma_2 Q^{V,R,+} + S^{V,R,+}_{(i-s)j} - beta Q^{V,L,+} | Q, S | 46 |
| B28 | Case 2 Jacobian | J = [[-gamma_2, 0], [-beta, -gamma_2]]; one eigenvalue -gamma_2 | J | 46 |
| B29 | Q^{L,+} equilibrium, case 2 | Q^{V,L,+}_ijd = S^{V,L,+}_{(i+s)j}/gamma_2 | Q, S | 46 |
| B30 | Approximate B, case 2 | dB^{V,B,+}_ijd/dt = -gamma_1 B + (1 - alpha/gamma_2) S^{V,L,+}_{(i+s)j} + S^{V,R,+}_{(i-s)j} | B, S | 46 |
| B31 | Equilibrium of B30 | B^{V,B,+}_ijd = (1/gamma_1)((1 - alpha/gamma_2) S^{V,L,+}_{(i+s)j} + S^{V,R,+}_{(i-s)j}) | B, S | 46 |
| B32 | Case 3 conditions | 0 < S^{V,L,+}, S^{V,R,+}; 0 < S^{V,L,-}, S^{V,R,-}; S^{V,L,+}_{(i+s)j}/S^{V,R,+}_{(i-s)j} < beta/gamma_2 | S | 46 |
| B33 | Case 3 equilibrium, by symmetry with case 2 | B^{V,B,+}_ijd = (1/gamma_1)(S^{V,L,+}_{(i+s)j} + (1 - alpha/gamma_2) S^{V,R,+}_{(i-s)j}) | B, S | 46 |
| B34 | Case 4 conditions | S^{V,L,+}, S^{V,R,+} < 0 and S^{V,L,-}, S^{V,R,-} < 0 | S | 46 |
| B35 | Case 4 result | B^{V,B,+}_ijd <= 0 | B | 46 |
| B36 | Case 5 conditions | 0 < S^{V,L,+}, S^{V,R,-}; S^{V,L,-}, S^{V,R,+} < 0; beta/gamma_2 <= S^{V,L,+}/S^{V,R,-} and beta/gamma_2 <= S^{V,R,-}/S^{V,L,+} | S | 46 |
| B37 | Case 5 Q signs | Q^{V,L,-}_ijd, Q^{V,R,+}_ijd <= 0 | Q | 46 |
| B38 | Case 5 Q sum | Q^{V,L,+}_ijd + Q^{V,R,-}_ijd = (S^{V,L,+}_{(i+s)j} + S^{V,R,-}_{(i-s)j})/(gamma_2+beta) | Q, S | 46 |
| B39 | Case 5 approximate B | dB^{V,B,+}_ijd/dt = -gamma_1 B + S^{V,L,+}_{(i+s)j} - (alpha/(gamma_2+beta))(S^{V,L,+}_{(i+s)j} + S^{V,R,-}_{(i-s)j}) | B, S | 47 |
| B40 | Case 5 equilibrium | B^{V,B,+}_ijd = (1/gamma_1)((1 - alpha/(gamma_2+beta)) S^{V,L,+}_{(i+s)j} - (alpha/(gamma_2+beta)) S^{V,R,-}_{(i-s)j}) | B, S | 47 |
| B41 | Case 5 inequality | B^{V,B,+}_ijd <= (1/gamma_1)((1 - alpha/(gamma_2+beta)) S^{V,L,+}_{(i+s)j} - (alpha/(gamma_2+beta))(beta/gamma_2) S^{V,L,+}_{(i+s)j}) | B, S | 47 |
| B42 | Case 5, gamma_2 < alpha substituted | B^{V,B,+}_ijd < (1/gamma_1)((1 - gamma_2/(gamma_2+beta)) S^{V,L,+} - (gamma_2/(gamma_2+beta))(beta/gamma_2) S^{V,L,+}) | B, S | 47 |
| B43 | Case 5 sign | B^{V,B,+}_ijd < 0 | B | 47 |
| B44 | Case 6 conditions | 0 < S^{V,L,+}, S^{V,R,-}; S^{V,L,-}, S^{V,R,+} < 0; S^{V,R,-}_{(i-s)j}/S^{V,L,+}_{(i+s)j} < beta/gamma_2 | S | 47 |
| B45 | Case 6 Q signs | Q^{V,L,-}, Q^{V,R,+} <= 0 | Q | 47 |
| B46 | Case 6 Q^{R,-} sign | Q^{V,R,-}_ijd < 0 | Q | 47 |
| B47 | Case 6 Q^{L,+} equilibrium | Q^{V,L,+}_ijd = S^{V,L,+}_{(i+s)j}/gamma_2 | Q, S | 47 |
| B48 | Case 6 approximate B | dB^{V,B,+}_ijd/dt = -gamma_1 B + S^{V,L,+}_{(i+s)j} - (alpha/gamma_2) S^{V,L,+}_{(i+s)j} | B, S | 47 |
| B49 | Case 6 equilibrium | B^{V,B,+}_ijd = (1/gamma_1)(1 - alpha/gamma_2) S^{V,L,+}_{(i+s)j} | B, S | 47 |
| B50 | Case 6 sign | B^{V,B,+}_ijd < 0 (from B49 and gamma_2 < alpha) | B | 47 |
| B51 | Case 7 conditions | 0 < S^{V,L,+}, S^{V,R,-}; S^{V,L,-}, S^{V,R,+} < 0; S^{V,L,+}_{(i+s)j}/S^{V,R,-}_{(i-s)j} < beta/gamma_2 | S | 47 |
| B52 | Case 7 Q signs | Q^{V,L,-}, Q^{V,R,+} <= 0 | Q | 47 |
| B53 | Case 7 Q^{L,+} sign | Q^{V,L,+}_ijd < 0 | Q | 47 |
| B54 | Case 7 Q^{R,-} equilibrium | Q^{V,R,-}_ijd = S^{V,R,-}_{(i-s)j}/gamma_2 | Q, S | 48 |
| B55 | Case 7 approximate B | dB^{V,B,+}_ijd/dt = -gamma_1 B + S^{V,L,+}_{(i+s)j} - (alpha/gamma_2) S^{V,R,-}_{(i-s)j} | B, S | 48 |
| B56 | Case 7 equilibrium | B^{V,B,+}_ijd = (1/gamma_1)(S^{V,L,+}_{(i+s)j} - (alpha/gamma_2) S^{V,R,-}_{(i-s)j}) | B, S | 48 |
| B57 | Case 7 inequality | B^{V,B,+}_ijd < (1/gamma_1)(1 - alpha/beta) S^{V,L,+}_{(i+s)j} | B, S | 48 |
| B58 | Case 7 sign | B^{V,B,+}_ijd < 0 (beta < alpha, B6) | B | 48 |
| B59 | Case 8 conditions | S^{V,L,+}, S^{V,R,-} < 0; 0 < S^{V,L,-}, S^{V,R,+} | S | 48 |
| B60 | Case 8 sign, by analogy with cases 5 to 7 | B^{V,B,+}_ijd < 0 | B | 48 |
| B61 | Case 9 conditions | S^{V,L,+}, S^{V,R,+}, S^{V,L,-}, S^{V,R,-} = 0 | S | 48 |
| B62 | Case 9 Q equilibria | Q^{V,L,+}, Q^{V,R,+}, Q^{V,L,-}, Q^{V,R,-} = 0 | Q | 48 |
| B63 | Case 9 B equilibrium | B^{V,B,+}_ijd = 0 | B | 48 |

Count: 86 equation rows (A1 to A23 and B1 to B63), one per printed label. Rows B41 and B42 are two lines of one displayed inequality chain, each with its own label on the page. Rows B12, B17, B19, B20 and B29 are short statements in the text that carry their own labels.

Note on B57. The page prints (1/gamma_1)(1 - alpha/beta) S^{V,L,+}, with the bracket closing before the S. The earlier doubt about the bracket is resolved by the page.

## Parameters

Each constant given a value on these pages, with page and use:

- epsilon = 10^-5, LGN membrane decay (A1, p37).
- a = 9.9, LGN maximum potential (A1, p37).
- sigma = 1.5, Gaussian off-surround kernel size (A2, p37).
- Luminances (p37): white 2; light grey 0.85 (Figs 5 to 9, 11, 12, 15); dark grey 0.68; medium grey 0.75 (Figs 13, 14); black 0.3; Craik-O'Brien-Cornsweet cusp 0.4 to 0.9 (Fig 16). Units arbitrary.
- Grids (p37): Figs 11 and 12 on 55 by 126; Fig 14b on 55 by 85 (the other grids are on p36 and not in this segment).
- phi = 4.4, amplitude of the Gabor kernel (A5, p38).
- tau = 3 pi (printed "3Π"), Gabor period (A5, p38).
- sigma_p = 0.6, sigma_q = 0.6, Gabor dimensions (A5, p38).
- Factor 2 in A7 (p38): compensates for one eye.
- gamma_2 = 4.5, decay rate of interneurons (A8, A9, p38).
- beta = 4, interneuron inhibition strength (A8, A9, p38). The symbol beta is also used for 0.21 in A13.
- gamma_1 = 0.29, decay rate of binocular cells (A10, p38).
- alpha = 6, binocular inhibition strength (A10, p38).
- beta = 0.21, strength of monocular connections into V2 layer 4 (A13, p39).
- theta = 1.42, threshold of V1 layer 2/3A cells (A12, A13, p39).
- Table 1, allelotropic shift s: -8, -4, 0, +4, +8 for V. Near, Near, Zero, Far, V. Far (A12 to A15, p40).
- delta^V = 0.15, threshold of a vertically oriented layer 4 cell (A15, p40).
- eta = 0.38, scale of total inhibition (A15, p40).
- mu = 0.1, boundary term inside the eta sum over d' ≠ d (A15, p40).
- Table 2, m_dd' (p40), rows = inhibited disparity, columns = inhibiting disparity, in order V. Near, Near, Zero, Far, V. Far:
  - V. Near: -, 3, 5, 3, 2
  - Near: 0.4, -, 2.8, 1.5, 0.4
  - Zero: 0.2, 1.3, -, 1.3, 0.2
  - Far: 0.4, 1.5, 2.8, -, 0.4
  - V. Far: 2, 3, 5, 3, -
  The diagonal is printed as "-" (not applicable).
- Factor 50 in A16 (p41): plot-scale multiplier for V2.
- f = 1000, diffusion rate (A20 to A23, p42).
- h = 10000, gating strength (A20 to A23, p42).
- Lattice: boundary lattice offset [0.5, 0.5] from lightness lattice (p42). Wrap-round edges (p42).
- Obligate theorem constraint (B6, p43): 0 < beta < gamma_2 < alpha < gamma_2 + beta, gamma_1 > 0.
- Numerical method (p37): analytic equilibria for all equations except A15 and A18, which were solved by Euler's method and re-solved with a different step size. A15 was checked again on p41. A18 was iterated to equilibrium (p41). Simulations in MATLAB (p37). The Euler step size and the A18 stopping rule are not printed.

Table of parameters transcribed: Table 1 and Table 2 are both transcribed above.

## Figures and tables

- Figure 19 (p39, printed 38): simulated (a) and calculated (b) output of a V1 layer 3B binocular simple cell under A10, on left and right input axes 0 to 30. The shapes match. This shows the calculated shortcut agrees with simulation; no numeric values are printed.
- Table 1 (p40): allelotropic shifts (data for the model's disparity planes, not an experiment).
- Table 2 (p40): disparity inhibition coefficients (model parameters).
- Figure 20 (p44): phase plots. (a) Case 1 and (b) Case 2 in the (Q^L, Q^R) plane, with nullclines Q^R-dot = 0 and Q^L-dot = 0 crossing the axes at S^R/gamma_2 and S^R/beta (ordinate and abscissa for the Q^R nullcline) and S^L/beta and S^L/gamma_2 (for the Q^L nullcline). Schematic of an analytic argument, not data.

Simulations: one, Figure 19 (A10 simulated and calculated). Section simulations are given by the text only; the other simulation figures lie outside this segment.

## Simulations

- Figure 19 (p39): protocol: simulate the layer 3B binocular cell with the Appendix A parameters over a 2D input grid of left and right inputs; compare with the calculation via the Appendix B theorem. Reported result: the two surfaces are essentially identical. No numeric error is given.
- No other simulation is reported in these pages.

## Claims, predictions, limits

- The authors claim the binocular cell is obligate: it responds only when the two monocular inputs are of similar magnitude (text after A10; Appendix B).
- The authors state that the exact values of alpha and gamma_1 do not matter under mild constraints (text after A10; Appendix B).
- The authors state the V2 disparity filter is symmetric about the fixation plane and favours zero disparity, and that it is robust to parameter values (p40 to p41).
- The authors state that the activities converge exponentially to unique equilibria for constant inputs (Appendix B, p42).
- The authors state that V4 lightness spreads gated and contained by boundary signals (p41).
- Limits: the Euler step size and the A18 stopping rule are not printed. The text says A15 and A18 both needed a second step-size check (p37).

## Relations

- Grossberg and Todorovic (1988): LGN discounting and filling-in (p37, p41).
- Poggio (1991): obligate cells (p38, p42).
- Hubel and Livingstone (1987): V2 binocular driving (p39).
- Grossberg (1999): V2 layer 2/3A function in grouping (p41).
- Read et al. (2002), Cumming (2002): cited in the text for rectification before binocular combination (not on these pages).
- Howe and Watanabe (2002): not cited on these pages.

## Forward and backward references

- A10 and the parameter alpha and gamma_1 are said (text after A10) to be shown uncritical by the Appendix B theorem. The theorem is on pp42 to 48 of this segment.
- Figure 19 (p39) checks the Appendix B calculation of A10 against simulation.
- Table 1 is referred to at A8, A9, A12, A15 and A17, and the text on p40 explains its meaning; it is on p40.
- Table 2 and the disparity filter are referred to from A15 and the text on p40.
- Figure 18 is cited at the end of the Appendix B statements (p43, "Figures 18a and 18b show the simulated and calculated outputs"). Figure 18 is the 3D circuit (printed p35 to 36, outside this segment); the output plots are Figure 19 (PDF p39). The cross-reference is left as printed.
- The symbols S, B, Q, N, J, C, T, W, P, X and I are defined on pages 37 to 42 of this segment, or in segment 1 and 2 (the earlier appendix A lines).
- Later parts: the note from segment 1 and 2 (pages 1 to 36) carries the figures and the main text. This segment adds the printed equations on which those depend.

## Page log

page_view: p. 37 — A1 to A4; the LGN steady state; epsilon 10^-5, a 9.9, sigma 1.5; the luminance values; Euler and re-solve statement for A15 and A18; MATLAB.
page_view: p. 38 — A5 to A10; phi 4.4, tau 3 pi, sigma_p and sigma_q 0.6; factor 2 in A7; gamma_2 4.5, beta 4, gamma_1 0.29, alpha 6; text on the obligate cells.
page_view: p. 39 — Figure 19 (simulated and calculated binocular cell output); A11 to A13; theta 1.42; beta 0.21.
page_view: p. 40 — Table 1 (s = -8, -4, 0, +4, +8); A14; A15 with delta^V 0.15, eta 0.38, mu 0.1; Table 2 with "-" on the diagonal.
page_view: p. 41 — robustness and symmetry paragraph; A16 (factor 50); V4 heading; A17; A18 with iteration; A19; A20 and A21 numerator f.
page_view: p. 42 — A22 and A23; lattice offset [0.5 0.5]; f 1000 and h 10000; wrap-round; Appendix B heading and obligate-theorem system B1 to B5; B6 ordering on p43.
page_view: p. 43 — B6 ordering; B7 to B10 with conditions; Figure 18 cross-reference sentence.
page_view: p. 44 — Figure 20 (phase plots case 1 and case 2); Proof heading; B11 to B13.
page_view: p. 45 — B14 to B25.
page_view: p. 46 — B26 to B38.
page_view: p. 47 — B39 to B53.
page_view: p. 48 — B54 to B63; "As we have now considered all possible cases, the theorem is proved."
page_view: p. 49 — "References" heading; Anzai to Grossberg and McLoughlin (1997) (bibliography).
page_view: p. 50 — Grossberg and Mingolla (1985) to Nakamura K. and Colby C. L. (2000a) (bibliography).
page_view: p. 51 — Nakamura K. and Colby (2000b) to Schiller, Logothetis and Charles (1990b) (bibliography).
page_view: p. 52 — Schiller and Malpeli (1978) to Xiao, Zych and Felleman (1999); end of the list (bibliography). Bibliography pages: 49 to 52.

## Segment check

Counted from the page images of PDF 37 to 48: 86 numbered equations (A1 to A23 and B1 to B63). The note has 86 rows, one per label, so no equation is missing. Also present on these pages and in the note: Table 1 (PDF 40), Table 2 (PDF 40), Figure 19 (PDF 39), Figure 20 (PDF 44), and every printed section heading listed in Scope. Figure 18 is cited on PDF 43 and is not printed on these pages.

Checked against the page images: every row A1 to A23 and B1 to B63 (terms, signs, indices, summation ranges, case conditions); parameters a, epsilon, sigma, phi, tau, sigma_p, sigma_q, gamma_2, beta, gamma_1, alpha, theta, delta^V, eta, mu, f, h, and the lattice offset; Table 1 and Table 2 entries; the Figure 19 and Figure 20 descriptions. PDF 49 to 52 (references) were not viewed in this check; the page log entries for them stand as written.

Added: nothing. Corrected: nothing. No discrepancy between the note and the page images was found.
