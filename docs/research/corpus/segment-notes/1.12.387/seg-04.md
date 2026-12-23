# Cao and Grossberg (2004), segment 4 of 4: PDF pages 49 to 63

## Scope

PDF pages 49 to 59 are Appendix A (printed pages 47 to 55) and Appendix B (printed pages 56 to 57); PDF pages 60 to 63 are the References (printed pages 58 to 61). Page 49 opens mid-appendix, at equation A5 of the LGN stage, which begins on PDF page 48 (outside this segment). Page numbers in parentheses below are PDF pages unless marked printed.

Section headings as printed, with PDF page:
- Appendix A, continued: "V1 layer 4 simple cells" (49), "V1 Layer 3B monocular simple cells" (49), "V1 Layer 3B binocular simple cells" (49), table 1 and "The layer 3B inhibitory interneurons" (50), "V1 Layer 2/3 monocular and binocular complex cells" (50), "V2 layer 4" (53), "V2 layer 2/3 complex cells" (54), "V2 thin stripe monocular surface filling-in" (55), "Surface-to-boundary feedback signals" (56), "V4" (57).
- "Appendix B. Obligate Theorem" (58 to 59).
- "References" (60 to 63).

These pages hold the steady-state and differential equations of the V1, V2 and V4 stages, the parameter values for them, the disparity filter table, and the proof statement for the obligate cell theorem. They specify the circuit; no simulations or data are reported here.

## Content by section

- V1 layer 4 simple cells (49): monocular simple cells with dark-light and light-dark polarity, a Gabor receptive-field kernel, and light-dark cells defined as the negative of dark-light cells.
- V1 layer 3B monocular simple cells (49): membrane potential is twice the layer 4 rectified response, the factor 2 offsetting the single eye input.
- V1 layer 3B binocular simple cells (49 to 50): membrane equation for obligate binocular cells, driven by left and right layer 4 inputs at the disparity-dependent shift s, and inhibited by layer 3B interneurons. The text says the exact values of alpha, beta, gamma1 and gamma2 are not critical, and that the steady state was solved with the Obligate Theorem of Appendix B.
- Table 1 (50): allelotropic shift s for five disparities.
- Layer 3B inhibitory interneurons (50): left and right interneuron equations, each driven by layer 4 and inhibited by the other interneurons at the same position and disparity.
- V1 layer 2/3 complex cells (50 to 53): monocular and binocular collinear bipole cells with long-range excitation (A15 to A17), disynaptic inhibition through interneurons (A18 to A21), self-excitation (A13), and inhibition from other orientations (A22) and from other positions within a disparity (A23). The text says a bipole cell fires only when both sides receive excitation, and that in V1 the long-range input is modulatory and needs layer 4 input.
- V2 layer 4 (53 to 54): monocular V1 cells are added to all depth planes along their lines of sight, binocular cells in their own plane (A27). Surface-to-boundary feedback from thin-stripe surfaces modulates the layer 4 cells with an enhancing and a suppressing factor (A28, A29).
- V2 layer 2/3 complex cells (54 to 55): bipole cells with long-range input (A32), interneurons (A33, A34), and the line-of-sight disparity filter G^P (A35) with the coefficients of Table 2. The text says the filter is symmetric about the fixation plane and favours it.
- V2 thin stripe monocular surface filling-in (55 to 56): a boundary-gated diffusion (A36 to A40 to A43), with the steady state (A45) used in the simulations. The lattice of boundaries is offset by half a unit from the lightness lattice and wraps round at its edges.
- Surface-to-boundary feedback (56): oriented filters on the filled-in surfaces, rectified, passed back to V2 layer 4 (A46 to A48).
- V4 (57): binocular lightness input z (A49) filled in by a diffusion solved at steady state (A50).
- Appendix B (58 to 59): obligate theorem, a system of five ODEs (B1 to B5) with rectified thresholds (B6, B7) and an ordering condition (B8). It gives the equilibrium for three cases (B9 to B11) and a non-positive equilibrium otherwise (B12). The proof is said to be similar to Grossberg and Howe (2003) and is omitted.
- References (60 to 63): bibliography. The body text on these pages cites, as printed: Grossberg and Mingolla (1985a, 1985b), Grossberg and Raizada (2000), Grossberg and Swaminathan (2004), Hubel and Livingstone (1987), Grossberg and Williamson (2001), Grossberg and Mingolla (1987), Grossberg and Todorovic (1988), Grossberg and Howe (2003), Poggio (1991), Gillam et al. and others are not cited on these pages.

## Architecture and mechanisms

- LGN output x_ij (A5, on 49, from A3 and A4 on PDF 48).
- V1 layer 4 oriented simple cells, dark-light and light-dark, two orientations (49).
- V1 layer 3B monocular cells, both polarities (49).
- V1 layer 3B binocular obligate cells with positional shift s and a per-cell interneuron pair for each eye (49 to 50).
- V1 layer 2/3 complex cells: monocular and binocular bipole cells, collinear long-range excitation, interneuron inhibition with one interneuron per branch that inhibit each other (51 to 52), self-excitation (51), and two inhibitions, from other orientations (52) and from other positions within a disparity (53).
- V2 layer 4: additive combination of monocular and binocular inputs, with feedback gain and a suppression factor on cells with no surface feedback (53 to 54).
- V2 layer 2/3 bipole cells with long-range excitation (54), interneurons (54), disparity filter by line-of-sight inhibition across depth planes (54 to 55, Table 2).
- V2 thin stripe surfaces: boundary-gated diffusion, gate Phi from neighbouring boundary activity g at half-offset positions (56).
- Surface-to-boundary feedback path: oriented filters on the surfaces, rectification, and summation over both polarities (56).
- V4 binocular surface filling-in (57).

## Equations

Each row gives the label as printed, what it defines, the equation as read from the page image, the variables, and the PDF page.

| Label | Defines | Equation (from image) | Variables | PDF page |
|---|---|---|---|---|
| A5 | LGN steady state, used in simulations | x^{L/R}_ij = beta I^{L/R}_ij / (alpha + sum_pq G_pqij I^{L/R}_pq) | x, I, G, alpha, beta | 49 |
| A6 | Layer 4 dark-light simple cell, steady state | s^{L/R,+}_ijk = sum_pq K_pqk [x^{L/R}_{i+p,j+q}]+ | s, K, x, k orientation | 49 |
| A7 | Gabor kernel of simple cells | K_pqk = phi sin(2 pi (r - 0.5)/tau) exp[-(1/2)((p-0.5)^2/sigma_p^2 + (q-0.5)^2/sigma_q^2)]; r = p for vertical, r = q for horizontal | phi, tau, sigma_p, sigma_q, r | 49 |
| A8 | Light-dark simple cell, inverse of A6 | s^{L/R,-}_ijk = -s^{L/R,+}_ijk = -sum_pq K_pqk [x^{L/R}_{i+p,j+q}]+ | s, K, x | 49 |
| A9 | Layer 3B monocular simple cell | b^{L/R,+/-}_ijk = 2 [s^{L/R,+/-}_ijk]+ | b, s | 49 |
| A10 | Layer 3B binocular simple cell membrane | d/dt b^{B,+/-}_ijkd = -gamma1 b + (1 - b)([s^{L,+/-}_{(i+s)jk} - theta]+ + [s^{R,+/-}_{(i-s)jk} - theta]+) - alpha([q^{L,+/-}_ijkd]+ + [q^{L,-/+}_ijkd]+ + [q^{R,+/-}_ijkd]+ + [q^{R,-/+}_ijkd]+) | b^B, s, q, gamma1, alpha, theta, d disparity, s shift | 49 |
| A11 | Layer 3B left interneuron | d/dt q^{L,+/-}_ijkd = -gamma2 q^{L,+/-} + [s^{L,+/-}_{(i+s)jk} - theta]+ - beta([q^{R,+/-}]+ + [q^{R,-/+}]+ + [q^{L,-/+}]+) | q, gamma2, beta, theta | 50 |
| A12 | Layer 3B right interneuron | d/dt q^{R,+/-}_ijkd = -gamma2 q^{R,+/-} + [s^{R,+/-}_{(i-s)jk} - theta]+ - beta([q^{L,+/-}]+ + [q^{L,-/+}]+ + [q^{R,-/+}]+) | q, gamma2, beta, theta | 50 |
| A13 | Binocular complex (bipole) cell, layer 2/3 | d/dt c_ijkd = -alpha c + (beta - c)(I^c_ijkd (gamma1 + gamma2 [sum_v H^{Ec}_ijkdv - H^{Ic}_ijkd]+) + gamma3 [c - beta_c]+) - (1 + c)(C^P_ijkd + C^S_ijkd) | c, I^c, H^{Ec}, H^{Ic}, C^P, C^S, alpha, beta, gamma1 to gamma3, beta_c | 51 |
| A14 | Input from layer 3B binocular cells | I^c_ijkd = mu([b^{B,+}_ijkd - theta]+ + [b^{B,-}_ijkd - theta]+) | I^c, mu, theta | 51 |
| A15 | Excitatory long-range input, one side v | H^{Ec}_ijkdv = sum_pq W^c_pqijkv [c_pqkd - zeta_c]+ | H^{Ec}, W^c, zeta_c | 51 |
| A16 | Long-range weight, horizontal, branch 1 | W^c_pqij21 = [sign(i-p) exp(-((i-p)^2/sigma_p^2 + (j-q)^2/sigma_q^2))]+ | W, sigma_p, sigma_q | 51 |
| A17 | Long-range weight, horizontal, branch 2 | W^c_pqij22 = [sign(p-i) exp(-((i-p)^2/sigma_p^2 + (j-q)^2/sigma_q^2))]+ | W | 51 |
| A18 | Inhibitory input from interneurons | H^{Ic}_ijkd = sum_v [s^c_ijkdv]+ | H^{Ic}, s^c | 51 |
| A19 | Interneuron dynamics, branch v | d/dt s^c_ijkdv = delta_I(-s^c_ijkdv + H^{Ec}_ijkdv - eta s^c_ijkdv [s^c_ijkdu]+) | s^c, delta_I, eta, u and v branches | 52 |
| A20 | Interneuron steady state, branch v | s^c_ijkdv = (-B_v + sqrt(B_v^2 + 4 eta H^{Ec}_ijkdv))/(2 eta) | B_v | 52 |
| A21 | Interneuron steady state, branch u | s^c_ijkdu = (-B_u + sqrt(B_u^2 + 4 eta H^{Ec}_ijkdu))/(2 eta); printed after A21: B_v = 1 + eta (H^{Ec}_ijkdu - H^{Ec}_ijkdv) and B_u = 1 + eta (H^{Ec}_ijkdv - H^{Ec}_ijkdu) | B_u, B_v | 52 |
| A22 | Inhibition from other orientations, same position and disparity | C^P_ijkd = gamma4 (sum_{r != k} [c_ijrd - beta_c]+) | C^P, gamma4, beta_c | 52 |
| A23 | Spatial competition across position and orientation, within disparity | C^S_ijkd = gamma5 sum_{p != i, q != j, r} W_pqijk [c_pqrd - beta_c]+ | C^S, gamma5, W | 53 |
| A24 | Elliptic kernel, vertical orientation | W_pqij1 = exp(-((i-p)^2/sigma_p^2 + (j-q)^2/sigma_q^2)); sigma_p > sigma_q | W, sigma_p, sigma_q | 53 |
| A25 | Monocular complex cell, same form as A13 | d/dt c^{L/R}_ijk = -alpha c^{L/R} + (beta - c^{L/R})(I^{c,L/R}_ijk (gamma1 + gamma2 [sum_v H^{Ec}_ijkv - H^{Ic}_ijk]+) + gamma3 [c^{L/R} - beta_c]+) - (1 + c^{L/R})(C^P + C^S) | c^{L/R}, I^{c,L/R}, H, C | 53 |
| A26 | Input to monocular complex cell | I^{c,L/R}_ijk = [b^{L/R,+}_ijk - theta]+ + [b^{L/R,-}_ijk - theta]+ | I^{c,L/R}, theta | 53 |
| A27 | V2 layer 4 membrane, initial, binocular and monocular inputs | v_ijkd = alpha h([c_ijkd - theta]+) + beta (h([c^L_{(i+s)jk} - theta_m]+) + h([c^R_{(i-s)jk} - theta_m]+)); h(x) = 1 if x > 0, else 0 | v, alpha, beta, theta, theta_m, s | 53 |
| A28 | V2 layer 4 at steady state with surface-to-boundary feedback | v_ijkd = (alpha h([c_ijkd - theta]+) + beta (h([c^L_{(i+s)jk} - theta_m]+) + h([c^R_{(i-s)jk} - theta_m]+))) (1 + alpha_f f_ijkd)(delta + (1 - delta) h(f_ijkd)) | v, alpha_f, delta, f | 53 |
| A29 | Total surface-to-boundary feedback | f_ijkd = [f^L_ijkd - theta_f]+ + [f^R_ijkd - theta_f]+ | f, f^L, f^R, theta_f | 54 |
| A30 | V2 layer 2/3 bipole cell membrane | d/dt g_ijkd = -alpha g + (beta - g)(gamma1 I^g_ijkd + gamma2 [sum_v H^{Eg}_ijkdv - H^{Ig}_ijkd]+) - (1 + g) G^P_ijkd | g, I^g, H^{Eg}, H^{Ig}, G^P, alpha, beta, gamma1, gamma2 | 54 |
| A31 | Input from V2 layer 4 | I^g_ijkd = [v_ijkd]+ | I^g, v | 54 |
| A32 | Long-range input, V2 bipole, branch v | H^{Eg}_ijkdv = sum_pq W^g_pqijkv [g_pqkd - zeta_g]+ | H^{Eg}, W^g, zeta_g | 54 |
| A33 | Inhibitory input from interneurons, V2 | H^{Ig}_ijkd = sum_v [s^g_ijkdv]+ | H^{Ig}, s^g | 54 |
| A34 | V2 interneuron dynamics, branch v | d/dt s^g_ijkdv = delta_I(-s^g_ijkdv + H^{Eg}_ijkdv - eta s^g_ijkdv [s^g_ijkdu]+) | s^g, delta_I, eta | 54 |
| A35 | Line-of-sight disparity inhibition | G^P_ijkd = gamma3 sum_{d' != d} M_{dd'} ([g_{(i+s'-s)jkd'} - beta_g]+ + [g_{(i+s-s')jkd'} - beta_g]+) | G^P, gamma3, M, beta_g, s, s' | 54 |
| A36 | Monocular surface filling-in, boundary-gated diffusion | epsilon d/dt F^{L/R}_ijd = -alpha F^{L/R}_ijd + sum_{(p,q) in N_ij} (F^{L/R}_pqd - F^{L/R}_ijd) Phi_pqijd + x^{L/R}_ijd | F, epsilon (<< 1), alpha (1.0), Phi, x | 55 |
| A37 | Nearest-neighbour set | N_ij = {(i, j-1), (i-1, j), (i+1, j), (i, j+1)} | N_ij | 55 |
| A38 | Left lightness input | x^L_ijd = [x^L_{(i+s)j}]+ | x^L | 55 |
| A39 | Right lightness input | x^R_ijd = [x^R_{(i-s)j}]+ | x^R | 55 |
| A40 | Diffusion gate, neighbour p = i-1, q = j | Phi_pqijd = delta / (1 + rho (g_{(i-0.5)(j-0.5)d} + g_{(i-0.5)(j+0.5)d})) | Phi, delta, rho, g | 56 |
| A41 | Diffusion gate, p = i+1, q = j | Phi_pqijd = delta / (1 + rho (g_{(i+0.5)(j-0.5)d} + g_{(i+0.5)(j+0.5)d})) | Phi, delta, rho, g | 56 |
| A42 | Diffusion gate, p = i, q = j-1 | Phi_pqijd = delta / (1 + rho (g_{(i-0.5)(j-0.5)d} + g_{(i+0.5)(j-0.5)d})) | Phi, delta, rho, g | 56 |
| A43 | Diffusion gate, p = i, q = j+1 | Phi_pqijd = delta / (1 + rho (g_{(i-0.5)(j+0.5)d} + g_{(i+0.5)(j+0.5)d})) | Phi, delta, rho, g | 56 |
| A44 | Boundary activity summed over orientations | g_ijd = gamma sum_k [g_ijkd - theta_g]+ | g, gamma, theta_g | 56 |
| A45 | Steady state of A36 | F^{L/R}_ijd = (x^{L/R}_ijd + sum_{(p,q) in N_ij} F^{L/R}_pqd Phi_pqijd) / (alpha + sum_{(p,q) in N_ij} Phi_pqijd) | F, x, Phi, alpha | 56 |
| A46 | Oriented filter on filled-in surface, dark-light | f^{L/R,+}_ijkd = sum_pq K_pqk [F^{L/R}_{i+p,j+q,d}]+ | f, K, F | 56 |
| A47 | Oriented filter, light-dark | f^{L/R,-}_ijkd = -f^{L/R,+}_ijkd = -sum_pq K_pqk [F^{L/R}_{i+p,j+q,d}]+ | f, K, F | 56 |
| A48 | Rectified surface-to-boundary signal | f^{L/R}_ijkd = [f^{L/R,+}_ijkd]+ + [f^{L/R,-}_ijkd]+ | f | 56 |
| A49 | V4 binocular lightness input | z_ijd = [x^L_{(i+s)j}]+ + [x^R_{(i-s)j}]+ | z, x, s | 57 |
| A50 | V4 surface filling-in, steady state | w_ijd = (z_ijd + sum_{(p,q) in N_ij} w_pqd Phi_pqijd) / (alpha + sum_{(p,q) in N_ij} Phi_pqijd) | w, z, Phi, alpha (= 1) | 57 |
| B1 | Obligate system, binocular cell b^{B,+} | db^{B,+}_ijkd/dt = -gamma1 b + (1 - b)(S^{L,+}_{(i+s)jk} + S^{R,+}_{(i-s)jk}) - alpha([q^{L,+}]+ + [q^{L,-}]+ + [q^{R,+}]+ + [q^{R,-}]+) | b, S, q, gamma1, alpha | 58 |
| B2 | Obligate system, interneuron q^{L,+} | dq^{L,+}/dt = -gamma2 q^{L,+} + S^{L,+}_{(i+s)jk} - beta([q^{R,+}]+ + [q^{R,-}]+ + [q^{L,-}]+) | q, S, gamma2, beta | 58 |
| B3 | Obligate system, interneuron q^{R,+} | dq^{R,+}/dt = -gamma2 q^{R,+} + S^{R,+}_{(i-s)jk} - beta([q^{L,+}]+ + [q^{L,-}]+ + [q^{R,-}]+) | q, S, gamma2, beta | 58 |
| B4 | Obligate system, interneuron q^{L,-} | dq^{L,-}/dt = -gamma2 q^{L,-} + S^{L,-}_{(i+s)jk} - beta([q^{R,-}]+ + [q^{R,+}]+ + [q^{L,+}]+) | q, S, gamma2, beta | 58 |
| B5 | Obligate system, interneuron q^{R,-} | dq^{R,-}/dt = -gamma2 q^{R,-} + S^{R,-}_{(i-s)jk} - beta([q^{L,-}]+ + [q^{L,+}]+ + [q^{R,+}]+) | q, S, gamma2, beta | 58 |
| B6 | Thresholded left monocular activity | S^{L,+/-}_{(i+s)jk} = [s^{L,+/-}_{(i+s)jk} - theta]+ | S, s, theta | 58 |
| B7 | Thresholded right monocular activity | S^{R,+/-}_{(i-s)jk} = [s^{R,+/-}_{(i-s)jk} - theta]+ | S, s, theta | 58 |
| B8 | Parameter ordering of the theorem | 0 < beta < gamma2 < alpha < gamma2 + beta; with theta >= 0 and gamma1 > 0 stated after B7 | alpha, beta, gamma1, gamma2, theta | 58 |
| B9 | Equilibrium, case (1) | b^{B,+} = (1/Gamma)(1 - alpha/(gamma2 + beta))(S^{L,+} + S^{R,+}); Gamma = gamma1 + S^{L,+} + S^{R,+}; case: 0 < S^{L,+}, S^{R,+} and beta/gamma2 <= S^{L,+}/S^{R,+} <= gamma2/beta | b, Gamma, S | 58 |
| B10 | Equilibrium, case (2) | b^{B,+} = (1/Gamma)(S^{R,+}_{(i-s)jk} + (1 - alpha/gamma2) S^{L,+}_{(i+s)jk}); case: 0 < S^{V,L,+}_{(i+s)j}, S^{V,R,+}_{(i-s)j} and S^{L,+}/S^{R,+} > gamma2/beta_2 (beta_2 as printed) | b, Gamma, S | 58 (condition), 59 (formula) |
| B11 | Equilibrium, case (3) | b^{B,+} = (1/Gamma)(S^{L,+}_{(i+s)jk} + (1 - alpha/gamma2) S^{R,+}_{(i-s)jk}); case: 0 < S^{V,L,+}, S^{V,R,+} and S^{L,+}/S^{R,+} < beta/gamma2 | b, Gamma, S | 59 |
| B12 | All other values | b^{B,+}_ijkd <= 0 at equilibrium | b | 59 |

Table 2 (PDF 55) is a table of line-of-sight coefficients, listed under Parameters; it is not a numbered equation.

## Parameters

Values as printed on these pages, with the equation and PDF page. Table 1 and Table 2 are counted as one entry per printed value.

1. phi = 4.4, A7, p49.
2. tau = 3 pi, A7, p49.
3. sigma_p = 0.6, A7, p49.
4. sigma_q = 0.6, A7, p49.
5. Factor 2 for monocular layer 3B, A9, p49 (structural, not a fitted value).
6. gamma1 = 0.1, A10, p50.
7. alpha = 7.2, A10, p50.
8. theta = 0.4, A10, p50.
9 to 13. Table 1 allelotropic shift s = -8, -4, 0, +4, +8 for very near, near, zero, far, very far disparity, p50. Used in A10, A11, A12, A27, A28, A38, A39, A49.
14. gamma2 = 4.5, A11 and A12, p50.
15. beta = 4, A11 and A12, p50.
16. theta = 0.4, A11 and A12, p50.
17. alpha = 20, A13, p51.
18. beta = 7, A13, p51.
19. gamma1 = 1, A13, p51.
20. gamma2 = 1, A13, p51.
21. gamma3 = 0.5, A13, p51.
22. mu = 20, A14, p51.
23. theta = 0.1, A14, p51.
24. zeta_c = 0, A15, p51.
25. sigma_p = 8, A16, A17, A24, p51 and p53.
26. sigma_q = 0.3, A16, A17, A24, p51 and p53.
27. Connection range (diameter) 3, A16 and A17, p51.
28. eta = 1, A19 (and A34 by reference), p52.
29. gamma4 = 5, A22, p52.
30. beta_c = 0.03, A13 and A22, p52 (A13 threshold is stated on p52 as printed).
31. gamma5 = 1, A23, p53.
32. alpha = 20, A25 (monocular), p53.
33. beta = 8, A25, p53.
34. theta = 0.4, A26, p53.
35. theta = 0.06, A27, p53 (paired with theta_m by printed order only).
36. theta_m = 0.3, A27, p53.
37. alpha = 2.6, A27 (binocular connection strength), p53.
38. beta = 0.8, A27 (monocular connection strength), p53.
39. alpha_f = 1.1, A28, p53.
40. delta = 0.2, A28, p53.
41. theta_f = 0.03, A29, p54.
42. alpha = 30, A30, p54.
43. beta = 10, A30, p54.
44. gamma1 = 1.4, A30, p54.
45. gamma2 = 1, A30, p54.
46. Connection range (diameter) 7, A32, p54.
47. sigma_p = 15, A32, p54.
48. sigma_q = 0.1, A32, p54.
49. zeta_g = 0.03, A32, p54.
50. gamma3 = 5, A35, p55.
51. beta_g = 0.03, A35, p55.
52. Table 2, M_dd' coefficients, 5 by 5 matrix as printed, p55, used in A35.
53. alpha = 1.0, A36, p55.
54. delta = 2000, A40 to A43, p56.
55. rho = 200, A40 to A43, p56.
56. gamma = 10, A44, p56.
57. theta_g = 0.03, A44, p56.
58. alpha = 1, A50, p57.
59. delta = 1000, A50, p57.
60. rho = 400, A50, p57.

Count of entries above: 60 numbered items, with the 5 Table 1 values and the Table 2 matrix each counted in the stated way (items 9 to 13 count as five, item 52 as one). The count stated in the result is 60.

Named but not valued on these pages: delta_I (A19, A34, "a large constant"), epsilon (A36, "much less than 1"), the time step (none), and the constants A, B, C of A2 (not on these pages). The LGN constants of A5 (alpha, beta and G) take their values from PDF page 48, outside this segment. The obligate theorem's ordering (B8) and sign conditions are stated as conditions, not values.

## Figures and tables

- Table 1 (p50): allelotropic shift by disparity. Schematic; values as printed.
- Table 2 (p55): line-of-sight inhibition coefficients M_dd' by disparity pair. Values as printed. Rows are the inhibited plane (PDF 55 caption, and the zero-plane sentence on the same page).

No figures appear on these pages.

## Simulations

None on these pages. The text reports numerical integration only as the steady-state solutions used in simulations (A5, A10, A45, A50). The text states that A10 is solved at equilibrium by the Obligate Theorem to speed up simulation, and that the steady state in A45 is used in the simulations. No simulation protocol, input or result is given here.

## Claims, predictions, limits

- The obligate binocular cells respond only when left and right inputs are roughly equal (50). The text says the Obligate Theorem shows this property holds for layer 3B binocular cells (58).
- In V1 the long-range input to a bipole cell is modulatory and requires layer 4 input to fire (52).
- Surface-to-boundary feedback is applied with a suppression factor on layer 4 cells that receive no feedback (53 to 54).
- The disparity filter is symmetric about the fixation plane and favours it (55).
- The steady-state equations are used in the simulations; no time step is given, and the V2 interneuron equations A34 have no steady state printed (54).
- Appendix B says the system converges exponentially to a unique equilibrium under B8 and constant inputs (58).

## Relations

- Grossberg and Howe (2003): the Obligate Theorem proof is said to be similar to theirs and is omitted (59); the wrap-round lattice technique is attributed to them (56). The layer 3B activation equation (A10) is said to differ from the one in that model (58).
- Grossberg and Swaminathan (2004): cited for the long-range input H^{Ec} term of A13 (51).
- Grossberg and Raizada (2000), Grossberg and Mingolla (1985a, 1985b): bipole property (50).
- Grossberg and Williamson (2001), Grossberg and Mingolla (1987): spatial impenetrability and competition across orientation (52).
- Grossberg and Todorovic (1988): boundary-gated diffusion of A36 (55).
- Poggio (1991): obligate cells (50).
- Hubel and Livingstone (1987): V2 cells binocularly driven (53).

## Forward and backward references

- A5 uses I^{L/R} and G_pqij; I and G are defined on PDF page 48, outside this segment.
- A6 to A8 use x from A5; K_pqk is defined by A7 on this page.
- A10 uses b from A9 and q from A11 and A12; A13 uses b^B from A10 and H from A15, A18 and C from A22, A23.
- A15 uses W from A16 and A17; A18 uses s^c from A19.
- A22 and A23 use c from A13 and A25 (the other orientation and position terms).
- A28 uses f from A29, and A29 uses f^{L,R} from A46 to A48; A28 and A29 are the surface-to-boundary loop.
- A30 uses v from A28 and H^{Eg} from A32; A35 uses g from A30.
- A36 uses Phi from A40 to A43 and x from A38 and A39; A45 uses Phi and x; A50 uses Phi (A40 to A43 with delta = 1000, rho = 400) and z from A49.
- B9 to B12 use S from B6 and B7 and Gamma from B9.
- Later parts are said to depend on this appendix for the layer 3B, 2/3 and V2 and V4 equations used in the simulations (Section 3, outside this segment).

## Page log

page_view: p. 49 — A5 (LGN steady state), A6 to A8 (layer 4 simple cells, Gabor kernel), A9 and the start of A10. Printed p. 47.
page_view: p. 50 — A10 constants (0.1, 7.2, 0.4), Table 1 (shifts -8 to +8), A11 and A12 with constants (4.5, 4, 0.4), obligate-cell sentence and start of the layer 2/3 text. Printed p. 48.
page_view: p. 51 — A13 with constants (20, 7, 1, 1, 0.5), A14 (mu = 20, theta = 0.1), A15 (zeta_c = 0), A16 and A17 kernels (sigma_p = 8, sigma_q = 0.3), A18. Printed p. 49.
page_view: p. 52 — A19 (eta = 1, delta_I unvalued), A20 and A21 steady states, A22 (gamma4 = 5, beta_c = 0.03). Printed p. 50.
page_view: p. 53 — A23 (gamma5 = 1), A24, A25 (alpha = 20, beta = 8) and A26 (theta = 0.4), A27 (theta = 0.06, theta_m = 0.3, alpha = 2.6, beta = 0.8), A28 (alpha_f = 1.1, delta = 0.2). Printed p. 51.
page_view: p. 54 — A29 (theta_f = 0.03), V2 layer 2/3 text, A30 (alpha = 30, beta = 10, gamma1 = 1.4, gamma2 = 1), A31, A32 (diameter 7, sigma_p = 15, sigma_q = 0.1, zeta_g = 0.03), A33, A34 (no steady state), A35 equation. Printed p. 52.
page_view: p. 55 — A35 constants (gamma3 = 5, beta_g = 0.03), Table 2, disparity filter text, A36 (alpha = 1, epsilon << 1), A37 to A39. Printed p. 53.
page_view: p. 56 — A40 to A43 (delta = 2000, rho = 200), A44 (gamma = 10, theta_g = 0.03), A45 steady state, time-step sentence, A46 to A48. Printed p. 54.
page_view: p. 57 — A49, A50 (alpha = 1, delta = 1000, rho = 400), V4 text. Printed p. 55.
page_view: p. 58 — Appendix B heading, the theorem system B1 to B5, B6 and B7 thresholds, B8 ordering and conditions, B9 with the case (1) condition, and the case (2) condition (beta_2 as printed). Printed p. 56.
page_view: p. 59 — B10 (formula for case (2)), B11 (case (3)), B12, proof sentence. Printed p. 57.
page_view: p. 60 — References, Abbott to Grossberg (1999a). Printed p. 58. Bibliography.
page_view: p. 61 — References, Grossberg (1999b) to Grossberg and Yazdanbakhsh (2005). Printed p. 59. Bibliography.
page_view: p. 62 — References, Hodgkin to Pessoa and Neumann (1998). Printed p. 60. Bibliography.
page_view: p. 63 — References, Pessoa to Yazdanbakhsh and Watanabe (2004). Printed p. 61. Bibliography.

## Segment check

Counted on 200 dpi renders of PDF pages 49 to 59 (in the pageimg folder, prefix sv-): equations A5 to A50 (46) and B1 to B12 (12), 58 in all, every one has a row. Parameter tables: Table 1 (p. 50) and Table 2 (p. 55), both present. Figures: none on these pages. Printed section headings on pages 49 to 59 are all in the Scope list. Pages 60 to 63 are bibliography only; their page-log lines were checked against the PDF text layer, not rendered.

Added: nothing. No equation, parameter, table or heading was missing.

Corrected (old to new):
- Page log p. 60: "Abbott to Pessoa and Neumann (1998)" to "Abbott to Grossberg (1999a)". Pessoa and Neumann is on PDF page 62.
- Page log p. 61: "Pessoa, Thompson and Noë to Grossberg and Yazdanbakhsh (2005)" to "Grossberg (1999b) to Grossberg and Yazdanbakhsh (2005)". Pessoa, Thompson and Noë starts PDF page 63.
- Page log p. 62: "Hodgkin to Pessoa and Neumann (1998) (second half)" to "Hodgkin to Pessoa and Neumann (1998)". There is no second half.

Equation, parameter and figure items checked against the page image (no error found): A7 (phi, tau, sigma_p, sigma_q), A10 (gamma1, alpha, theta), A11/A12 (gamma2, beta, theta), A13 (alpha, beta, gamma1 to gamma3), A14 (mu, theta), A15 and A16 and A17 (kernels and sigma values), A20 and A21 (steady states), A22 (gamma4, beta_c), A24 (sigma_p, sigma_q), A27 (theta, theta_m, alpha, beta, alpha_f, delta), A29 (theta_f), A30 (alpha, beta, gamma1, gamma2), A32 (range 7, sigma_p 15, sigma_q 0.1, zeta_g), A35 (gamma3, beta_g), A40 to A43 (delta 2000, rho 200), A44 (gamma, theta_g), A50 (delta 1000, rho 400), B8 to B12 (ordering, cases, B12 sign). Table 1 values (-8, -4, 0, +4, +8) and the Table 2 description (symmetric, favours zero plane) match the page.
