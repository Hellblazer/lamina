# S03 surface: subsystem specification

Level 2 document for subsystem S03 (surface): lightness, anchoring, boundary-gated filling-in, brightness and colour. It is built from the paper extracts in `papers/`, the round-1 reports for S03 in T3 (collection art-architecture, `spec-r1-S03-surface-2026-12-15`, parts 1 and 2), the round-2 notes, and lamina's code in `src/main/java/com/hellblazer/lamina/cortical/lightness/` and `fillingin/`. Fourteen extracts were read: the thirteen on the S03 list (1.12.306, 337, 334, 364, 353, 383, 469, 472, 491, 493, 567, 577, 281), plus 1.12.437, which the filling-in code cites and which the brief names. Each extract is a whole reading.

Conventions. `306 A2 p.801` names `papers/1.12.306.md`, equation A2, printed page 801. `eq 6 p.23` with no paper prefix refers to the paper of the section. `[inferred]` marks a judgement the extracts do not state. (round-1 report, not re-read) marks a claim taken from the round-1 report that no extract checks. Constants are copied as printed.

## 1. Scope

S03 computes the lightness and brightness of a surface. It takes the illuminant-discounted retinal signal from S01, anchors its scale so that the brightest blurred signal reads as white, and fills in activity inside the closed boundaries that S02 supplies. The spread stops at those boundaries. Colour spreading (neon colour, watercolour) is also a surface result, but none of the held papers gives chromatic filling-in dynamics as equations.

The neighbours are these. S01 owns the photoreceptor, horizontal-cell and centre-surround stages (306 A1 to A16), which lamina's lightness package also builds, and hands the pooled signal M (306 A18) to this subsystem. This subsystem owns the anchoring stage (306 A19 to A31) that M feeds. Lamina composes that stage on the filled-in surface F, after filling-in (SurfaceLightness.java:100 to 108). S02 supplies the gate Y and receives the surface-to-boundary feedback. S04 owns the binocular and depth-indexed fill-in (437 eqs 26 to 31 and 45 to 56; 353 eqs 35 to 44). S06 receives the surface output for recognition. S15 supplies the habituative transmitter used for the flash effect (577 eq 9).

## 2. Model lineage

| Tumbler | Paper (venue, year) | What it adds | Later form, or what replaces it | Read |
| --- | --- | --- | --- | --- |
| 1.12.337 | Grossberg, monocular theory (Percept Psychophys 41, 87-116, 1987) | BC and FC systems; FC spreads by electrotonic diffusion inside syncytia; BC signals raise membrane resistance | Binocular stages in 1.12.364; diffusion form in words only | Whole, no equations |
| 1.12.364 | Grossberg, binocular theory (Percept Psychophys 41, 117-158, 1987) | Binocular syncytium per BC scale; FIG and FIB gates | Successor is 1.12.577 for binocular brightness; no equations | Whole, no equations |
| 1.12.469 | Grossberg and Todorovic, 1-D and 2-D brightness (Percept Psychophys 43, 241-277, 1988) | Boundary-gated syncytium with gate A23, delta/(1 + eps(Z + Z)) | Gate form changed in 1.12.437 eq 6 (round-1 report, not re-read) | Whole |
| 1.12.472 | Gove, Grossberg and Mingolla, corticogeniculate brightness (Vis Neurosci 12, 1027-1052, 1995) | Syncytium eq 51 with gate eq 53; LGN relay with corticogeniculate feedback | Not built | Whole |
| 1.12.353 | Grossberg and Yazdanbakhsh, 3D LAMINART with FIDOs (Vision Res, 2005) | Monocular FIDO gate eq 30; binocular FIDO eqs 40 to 44; pruning | The surface stages are achromatic | Whole |
| 1.12.577 | Grossberg and Kelly, binocular brightness (BU TR CAS/CNS 98-019, 1999) | Combination law eqs 1 to 7; flash gate eq 9 | Diffusion not printed | Whole |
| 1.12.491 | Grossberg, FACADE figure-ground (Psychol Rev 104, 618-658, 1997) | FACADE stages with depth copies and feedback | Equations deferred to Grossberg and McLoughlin (in press); none printed | Whole |
| 1.12.334 | Kelly and Grossberg, FACADE figure-ground and lightness (Percept Psychophys, 2000; TR 98-026) | Benary, Munker-White and checkerboard outputs | Appendix at a web address, not in the PDF; none printed | Whole |
| 1.12.493 | Grossberg, Filling-in the forms (BU TR CAS/CNS-TR-2000-018; catalog year 2003) | Review of filling-in with boundary gating | No equations | Whole |
| 1.12.306 | Hong and Grossberg, BHLAW lightness (Neural Networks 17, 787-808, 2004) | Retina to BHLAW anchoring; colour algebra A32 to A47 | 1.12.383 is the biologically fuller version this paper simplifies (306 section 8, p.797) | Whole, with render of p.800 to 806 |
| 1.12.383 | Grossberg and Hong, BHCAW and aFILM (Spatial Vision, 2006; the copy is TR CAS/CNS-TR-2003-16, submitted October 2004) | Long-range gated propagation A38 to A44; BHCAW anchoring A45 to A53 | Not built except the step form A53 | Whole, with render of p.31 to 42 |
| 1.12.437 | Fang and Grossberg, from stereogram to surface (Spatial Vision, preprint submitted April 2007) | Gate eq 6 with mu and nu; four-neighbour filling-in eqs 4 and 5; V1 blob, V2 thin stripe and V4 FIDOs | Binocular and depth stages (S04) | Whole, with render of p.21 to 33 |
| 1.12.567 | Gilchrist et al., anchoring theory (Psychol Rev 106, 795-834, 1999) | Area rule (eq 2) and local-global weights (eq 3) | A rival account of anchoring; no neural model | Whole |
| 1.12.281 | Pinna and Grossberg, watercolour and neon colour (JOSA A 22, 2005) | Two-dot limiting case; Figure 11 rating means | Rival to chromatic assimilation; no equations | Whole |

Not held: Cohen and Grossberg 1984 (Percept Psychophys 36, 428-456), the source of the feature contour system and of diffusion filling-in. No extract is a standalone copy; the 337 extract and the round-2 notes say it is not held. Grossberg and Mingolla 1985 (1.12.360 for the neon case, 1.12.339 for textures) is cited by the S03 report only (round-1 report, not re-read).

Direction of the anchoring lineage. 306 section 8 says its BHLAW model simplifies "a biological BHLAW model" reported as Grossberg and Hong (submitted), which is 1.12.383. The TR copy of 1.12.383 was submitted in October 2004, the same year as 306. The 2006 journal version is later in print. The round-1 report read 1.12.383 as the later rule that replaces 2004 (round-1 report, not re-read). This document follows 306: the 2004 model is the simplification, and 1.12.383 is the fuller model.

Gate law and anchoring law are compared in section 4.5 and 4.6.

## 3. Circuit

The populations below are the ones the papers print. No held paper assigns layers to the lightness stages. The filling-in stages carry area assignments but not layers.

| Stage | Population and symbol | Area as printed | Drive | Output | Equations |
| --- | --- | --- | --- | --- | --- |
| Photoreceptor gain | outer segment s, gain z | retina (306 section 2) | I, mean input Ibar | s to horizontal-cell stage | 306 A1 to A3 (S01) |
| Horizontal-cell feedback | inner segment S; syncytium h; output H | retina, gap-junction syncytium | s, with permeability P | S, divisively | 306 A4 to A8 (S01) |
| Contrast cells | small and medium X; luminance L = S | retina, lumped; 306 has no LGN stage | S through centre and surround kernels | pool M | 306 A9 to A17 (S01) |
| Pool, S01 output | M | none | X^s, X^m, L with tonic biases | anchoring cell A (S03) | 306 A18 (S01 output, S03 input) |
| Anchoring cell | A | none (306) | M, gain Psi | lightness output; blurred b | 306 A19 to A31 |
| Gain and suppression | Psi; H | none | tonic T_Psi; H | Psi scales A | 306 A20, A21 |
| Filling-in cell | F or z | V1 blob, V2 thin stripe, V4 surface (437 section 2; 353 section 2; 491 section 2); no layer assigned | input X or M; gate | filled-in activity | 437 eqs 4, 5, 8; 383 A40 |
| Boundary gate | r per link | boundary lattice offset by half a cell | Y, from V2 layer 2/3 summed over orientation | multiplies conductance | 437 eqs 6, 7 |
| Long-range propagation | P, F | none printed | M, complex-cell gate | F (not built) | 383 A38 to A44 |
| Colour algebra | r^AS, r^AC, r^AL, (R, G, B) | none | I, S, A* | colour output | 306 A32 to A47 |

Dynamics. 437 writes phi_z dz/dt with phi_z much less than 1 (437 eq 4 text, p.23, per the 437 parameter table), so the filling-in is fast. 306 A20 gives tau_Psi = 0.01. 383 A47 gives tau_H, which is not printed.

Colour. 306 states that it does not process chromatic inputs through opponent or double-opponent mechanisms (306 section 4.4; the page is discussed in section 9.2). The colour algebra A32 to A47 is a conversion and a proof, with no dynamics (306 A32 to A47). The double-opponent outputs 353 eqs 34 and 44 are achromatic. The chromatic surface stages of 337 and 364 are described in words.

## 4. Equations of record

Equations are transcribed as printed in each extract. Equation numbers are the paper's own.

### 4.1 Pooled input to the anchoring stage (306, S01 interface)

- 306 A17, p.803: L_ij = S_ij.
- 306 A18, p.803: M_ij = [ w_s (X^s_ij + b_S) + w_m (X^m_ij + b_M) + w_l L_ij ]_+.

The rectifier [ ]_+ is printed in A18 (306 section 9 item 5 notes that the text never mentions it).

### 4.2 Anchoring, BHLAW (306, recommended)

- A19, p.803: dA_ij/dt = -B_A A_ij + Psi (C_A - A_ij) M_ij.
- A20, p.803: dPsi/dt = tau_Psi { -Psi + (B_Psi - Psi) T_Psi - Psi H }.
- A21, p.803: H = varphi if any b_ij >= varpi; H = 0 otherwise.
- A22, p.803: b_ij = sum over (p,q) in N^A_ij of G^A_pqij A_pq.
- A23, p.804: G^A_pqij = G^A exp(-((p-i)^2 + (q-j)^2)/zeta_A^2) W_A / sum over N^A_ij of G^A_pqij. The normalising sum in A23 runs over the same kernel, so the printed form reads as a self-reference. [inferred] The code and the extract both read it as W_A times the Gaussian-weighted mean over the cut disc.
- A24, p.804: G^A = W_A / sum over (p,q) in N^A of exp(-(p^2 + q^2)/zeta_A^2).
- A25, A26, p.804: N^A_ij is the disc of radius eps_A, cut at the grid edge (A25) and uncut (A26).
- A27, p.804: varpi = C_A Psi' max(sum G M) / (B_A + Psi' max(sum G M)).
- A28, p.804: A_ij = C_A Psi M_ij / (B_A + Psi M_ij).
- A29, p.804: Psi' = B_A varpi / [ max(sum G M) (C_A - varpi) ].
- A30, p.804: A'_ij = C_A Psi' M_ij / (B_A + Psi' M_ij).
- A31, p.804: A_ij = A'_ij varpi / max(sum G A').

A27 to A31 are the shortcut. 306 states that it runs "at least 100 times faster" than A19 to A26 (p.804). After A31 the blurred maximum equals varpi.

### 4.3 Boundary-gated filling-in (437, recommended)

- Eq 4, p.22: phi_z dz^on/off_ijd/dt = -z_ijd + sum over (p,q) in n(i,j) of (z_pqd - z_ijd) r_pqijd + X^on/off_ij.
- Eq 5, p.22: n(i,j) = { (i-1,j), (i+1,j), (i,j-1), (i,j+1) }.
- Eq 6, p.23: r_pqijd = mu / (1 + nu sum over (l,m) in omega(p,q,i,j) of sum over k of Y_lmkd), with mu = 1000 and nu = 10000.
- Eq 7, p.23: omega for (p,q) = (i-1,j) is { (i-0.5,j-0.5), (i-0.5,j+0.5) }; for (i+1,j) it is { (i+0.5,j-0.5), (i+0.5,j+0.5) }; for (i,j-1) it is { (i-0.5,j-0.5), (i+0.5,j-0.5) }; for (i,j+1) it is { (i-0.5,j+0.5), (i+0.5,j+0.5) }.
- Eq 8, p.23: z_ijd = (X_ij + sum z_pqd r_pqijd) / (1 + sum r_pqijd), the steady state of eq 4, iterated.

Eq 8 is equivalent to (I + L) z = X, with L the weighted graph Laplacian of the four-neighbour lattice [inferred, from eqs 4, 5 and 8]. The steady state is the object of the stage. phi_z is not printed (437 section 4).

### 4.4 Surface-to-boundary feedback (437, S02 interface)

- Eq 24, p.26: C^L/R_ijk = ([B^L+]+ + [B^L-]+)(1 + f_1 sum over d of F^L/R,1_(i-/+e)jkd), with f_1 = 0.5.
- Eq 25, p.26: C^B_ijkd = ([B^B+]+ + [B^B-]+)(1 + f_1 (F^L,1_ijkd + F^R,1_ijkd)).

These belong to S02's boundary stage. They are listed here because they are the only path from the surface into the boundary.

### 4.5 Lineage of the gate law

| Paper | Gate | Stencil | Boundary source | Constants printed | Locator |
| --- | --- | --- | --- | --- | --- |
| 469, 1988 | P = delta / (1 + eps (Z_pq + Z_ij)), symmetric in the two cells, Z from the thresholded orientation sum | four nearest neighbours (A24) | Z_ij = sum over k of Z_ijk, threshold L (A20, A21) | 2-D 40 by 40: delta 300, E 0.5, beta 3, L 10; eps 1 for the shared 2-D set | A23, p.277 |
| 472, 1995 | P = delta / (1 + eps (Y_pq + Y_ij)) | four nearest neighbours (eq 52) | Y = sum over k of T(y_ijk) (eq 54) | delta 1000, epsilon printed as gamma 10000, decay D 0.001 | eq 53, p.1052 |
| 353, 2005 | P = delta / (1 + eps (Z_pqd + Z_ijd)) | neighbourhood N_ij (eq 29; the extract does not restate its size) | Z summed over orientation (eq 28) | delta 10, eps 1,000,000, m 1 | eq 30, p.30 |
| 437, 2009 | r = mu / (1 + nu sum of Y over omega) | four nearest neighbours (eq 5) on the half-offset boundary lattice (eq 7) | Y summed over orientation; off-canvas point takes the other point of the pair (engineering) | mu 1000, nu 10000 | eq 6, p.23 |
| 383, 2006 | A39: conductance delta exp(-dist^2/sigma^2) divided by the product over the path of (1 + eps Z) | long-range, with propagation A41 | complex-cell activation Z along the path (A33 to A37) | sigma 11.2 and eps 200 (long-range); sigma 30 and eps 100 (non-diffusive); delta 0.6 | A39, p.40; Table 2, p.31 |

The first four rows are one family: a pairwise conductance that falls as the boundary grows, with the boundary evaluated at the two ends of the link. They differ in the constants, in whether the boundary sits on the cell lattice or on a half-offset lattice, and in whether the boundary is a sum over orientation. The fifth row is a different law: a path-integrated divisive gate with a Gaussian conductance. [inferred] The recommended form is 437 eqs 6 and 7. It is the only one of the five that is read whole, has printed mu and nu, and matches the four-neighbour solver lamina uses.

### 4.6 Lineage of the anchoring law

| Paper | Law | Drive | Gain and suppression | Locator | Status in lamina |
| --- | --- | --- | --- | --- | --- |
| 306, 2004 | BHLAW: dA = -B_A A + Psi (C_A - A) M; threshold H at varpi | pooled M, before filling-in | Psi with tonic T_Psi; H = varphi when blurred A reaches varpi | A19 to A21, p.803 | Built (BhlawAnchoring) |
| 306, 2004 | Shortcut: A27 to A31 | M | Psi' from the blurred maximum | A27 to A31, p.804 | Built |
| 383, 2006 | BHCAW: dA = -B_A A + Psi (C_A - A) F; H leaky, dH/dt = tau_H {-H + (phi - H) sum B}; B = x^m / (varpi^m + x^m), m = 100 | filled-in F | Psi as in 306; H leaky with tau_H unprinted | A45 to A49, p.41 to 42 | Not built |
| 383, 2006 | Simulated form: H = phi if any b >= varpi; H = 0 otherwise | filled-in F | step | A53, p.42 | Not built |
| 567, 1999 | Anchoring by ratio: PR = (L_t / L_h) x 90%; area rule eq 2; weighted local-global eq 3 | luminance | none | Eqs 1 to 3, p.803 to 805 | Not built |

383 states that it simulated the step form A53 "in place of" A47 to A49 (383 section 3, p.42). The leaky H of A47 is what the paper describes in its text ("lowers but does not completely shut off", p.19), so the simulated form and the described form differ. 383 section 9 item 5 states this.

Recommended form: 306 A19 to A31 for the front end and the anchoring constants. [inferred] The lamina composition in SurfaceLightness, which anchors the filled-in F with the 306 shortcut, is not printed in any held paper (section 8).

### 4.7 Binocular combination (not built)

577 prints one combination law. Eq 1, p.10: dy_i/dt = -alpha_1 y_i + (B + y_i) sum_k C_ki x_k+ - (y_i + D) sum_k E_ki x_k-. Eq 4 substitutes the binocular sums (f and g from eqs 2 and 3). Eq 7, p.11, gives y_i = [B sum C (f) - D sum E (g)] / [alpha_2 + sum C (f) + sum E (g)], the equilibrium. The printed signs of eqs 1 and 4 do not give eq 7; the sign of y_i in the excitatory term is an error in print [inferred] (577 section 9). The filling-in step after the combination is not printed in 577. 364 and 353 print no binocular combination equation. 353 eqs 40 to 44 are the binocular FIDO and its gate; they belong to S04.

### 4.8 Colour

306 A32 to A47 is a luminance conversion and a proof. Eq A33, p.804, is r^SI = S / I. Eq A37, p.805, is r^AC = Omega {2/(1 + exp[-(2 r^AS/Omega)]) - 1}, with Omega = 2. No held paper prints a chromatic filling-in equation. The colour stage is not a recommended build element.

## 5. Parameters

### 5.1 Lightness front end and BHLAW anchoring (306, Table 1, p.800)

Every row of Table 1 is printed with its equation use. Symbol, printed value and equation:

| Symbol | Printed value | Used in | Status |
| --- | --- | --- | --- |
| B_z | 500 | A2, A3 | printed |
| C_I | 200 | A2, A3, B_s | printed |
| C_Ibar | 600 | A2, A3 | printed |
| B_h | 0.05 | A4 | printed |
| B_s | B_z / C_I (printed as formula) | A4 | derived |
| a_H | 6 | A5 | printed |
| b_H | 0.1 | A5 | printed |
| beta_p | 0.08 | A7 | printed |
| lambda_p | 0.01 | A7 | printed |
| eps_H | 13 | A8 | printed |
| alpha, small and medium | 3 and 14 | A12, A13 | printed |
| eps_E, small and medium | 6 and 28 | A14 | printed |
| A | 0.5 | A9, A16 | printed |
| B | 1 | A9, A16 | printed |
| D | 1 | A9, A16 | printed |
| W_E | 0.6 | A10, A13, A23, A24 | printed |
| w_s, w_m, w_l | 0.2, 0.2, 0.6 | A18 | printed |
| b_S, b_M | 0.001, 0.001 | A18 | printed |
| B_A | 1 | A19, A29, A30 | printed |
| C_A | 10 | A19, A27 to A30 | printed |
| tau_Psi | 0.01 | A20 | printed |
| B_Psi | 1.3 | A20 | printed |
| T_Psi | 1 | A20 | printed |
| varphi | 8 | A21 | printed |
| varpi (white) | 0.5 | A21, A27 to A35 | printed |
| zeta_A, area rule / others | 100 / 4 | A23, A24 | printed |
| eps_A, area rule / others | 100 / 4 | A25, A26 | printed |
| W_A | 1 | A23, A24 | printed |
| Omega | 2 | A37 (colour) | printed; not built |

Table 1 is on p.800 (render checked, 306 section 4). Its entries match 1.12.383 in the rows both papers print (C_I, C_Ibar, B_z, a_H, b_H, A, B, D, C_A, B_A, tau_Psi, B_Psi, T_Psi, phi, varpi, zeta_A, eps_A), and in beta_p 0.08 and lambda_p 0.01 (383 Table 2, p.31) and W_E 0.6, eps_E 6 and 28, W_A 1 (383 Table 3, p.43). Where they differ, they are two versions: 383 Table 2 (p.31) gives B_h 0.04, eps_H 8, w_s, w_m, w_l 0.25, 0.25, 0.5, b_M 0.01, alpha (centre) 0.2, and Table 3 (p.43) gives m 100, eps_C, eps_E 6 and 28, eps_B 3, eps_F 8 (383 section 4).

### 5.2 Filling-in (437, recommended)

| Symbol | Printed value | Locator | Status |
| --- | --- | --- | --- |
| phi_z | not printed; "much less than 1" | eq 4 text, p.23 (437 parameter table) | unprinted number |
| mu | 1000 | eq 6, p.23 | chosen, as printed |
| nu | 10000 | eq 6, p.23 | chosen, as printed |
| eps (LGN membrane) | 1e-5 | p.21, after eq 2 | S01 input |
| alpha (LGN membrane) | 10 | p.21, after eq 2 | S01 input |
| phi_g, sigma_g (LGN off-surround) | 0.076, 1.5 | eq 14, p.24 | S01 input |
| f_1 (surface-to-boundary feedback) | 0.5 | after eq 24, p.26 | S02 and S03 interface |
| number of depth planes | 3 (near, fixation, far) | p.22 | S04 |

The other 437 constants (theta, f_2, f_3, lambda, eta, tau_1, tau_2, the Table 2 coefficients, the Gabor sets) belong to S02 and S04. Their locators are in 437 section 4.

### 5.3 Filling-in with the boundary law of 1.12.472 and 1.12.469

472 prints delta 1000 and eps 10000 (eq 53, p.1052) and decay D 0.001 (eq 51, p.1052). 469 prints delta 300 at 40 by 40 and eps 1 for the shared 2-D set (A23, p.277), with eps 1000 for Figs 16c and 16d (p.277; 469 section 9 item 5). These numbers are not the 437 values, and the forms differ (section 4.5).

### 5.4 Unprinted quantities a build needs

- 306: time step and integrator for A2, A6, A9, A19, A20; initial values of z, h, X, A and Psi; the value of Ibar on the grid (A2); the luminance and reflectance behind each figure but Fig 2B and the Fig 7 stimulus; the scale and input level of the natural images.
- 437: phi_z; phi_p; the stimulus lattice size and the unit of the shift e; the Euler step (437 section 9 item 1); initial conditions; the stimulus contrast and dot density.
- 383: tau_H (A47); dt and integrator for every stage; the initial state; the spatial unit of the 200 by 200 grid; the duration of a run; the non-diffusive delta, which A43 defines only through W_F.
- 472 and 469: time constants (the equilibrium is used throughout); the stopping rule of the CC loop (472).

## 6. Interfaces

| Source | Target | Signal | Sign | Type | Time scale | Locator |
| --- | --- | --- | --- | --- | --- | --- |
| S01 contrast and pool (306 has no LGN stage) | S03 anchoring input | M (or S and L) | excitatory | driving | fast | 306 A17, A18 |
| S01 LGN ON and OFF | S03 filling-in input X | ON and OFF surface signals | excitatory | driving | equilibrium | 437 eqs 13 to 17, p.24 |
| S02 V2 bipole, layer 2/3 | S03 gate r | boundary Y summed over orientation | inhibitory on diffusion (r falls as Y rises) | gating | fast | 437 eqs 6, 7; 28, 47, 53 |
| S03 V1 blob FIDO (eq 31) | S02 V1 layer 2/3 | surface-to-boundary feedback | excitatory, only where boundary input exists | modulatory | medium; one loop per equilibrium | 437 eqs 24, 25, pp.26 to 28; 437 section 7 |
| S03 monocular FIDO output R (353 eq 34) | S02 V2 layer 4 and bipole (353 eqs 19, 20) | pruning signal p at farther depths (353 eqs 35 to 39) | inhibitory | modulatory | fast | 353 eqs 19, 20, 35 to 39; 437 eq 52 is the S04 pruning of V4 |
| S06 ORS | S03 surface and S02 | top-down expectation or attention | excitatory | modulatory | not printed | 491 section 7; 334 section 7 |
| S03 gain Psi and H | S03 anchoring A | Psi scales the drive; H inhibits Psi | multiplicative; inhibitory | gain and reset | tau_Psi = 0.01 (306 A20); tau_H not printed | 306 A19 to A21; 383 A46 to A47 |
| S02 BCS FIG and FIB | S03 syncytia | gate on diffusion | inhibitory | gating | not printed | 364 section 7; 337 section 7 |
| S15 habituative gate | S03 flash output | Before and After brightness | multiplicative and subtractive | gating | flash-locked | 577 eq 9, p.13 (not built) |

The S03 output that S04 and S06 read is the filled-in activity F (437 eq 8) or the anchored lightness A (306 A31).

## 7. Results the subsystem must reproduce

Quantitative targets. Values are copied from the extracts. "Model" marks a model output; "data" marks a value from the cited psychophysics that the paper reproduces or compares against.

| Result | Printed value | Locator | Kind |
| --- | --- | --- | --- |
| Articulation, two-Mondrian black patch | about 1.7 log reflectance (data) | 306 section 6, p.794 | data; the model curves (Fig 9B) are qualitative |
| Articulation, five-Mondrian black patch | about 1.3 log reflectance (data) | 306 p.794 | data |
| Configuration, ten-staircase black patch | about 1.4 log (data) | 306 p.795 | data |
| Configuration, ten-Mondrian black patch | about 0.9 log (data) | 306 p.795 | data |
| Insulation, five-staircase black patch | about 1.4 log (data) | 306 p.796 | data |
| Insulation, under white surround | about 0.8 log (data) | 306 p.796 | data |
| Area effect | "closely fits"; no number | 306 p.797 (Fig 12) | qualitative |
| Illuminant discounting, two patches | output ratio 0.94 against input 0.67 | 306 p.793 (Fig 7B) | model |
| Diffusion speed | about 10,000 iterations (nearest neighbours) against about 100 (eps_H = 13) | 306 p.798, Fig 15B | model |
| Filling-in cost, Craik-O'Brien-Cornsweet | 10 iterations of A41 (long-range) against 100 and 10,000 | 383 section 4.4, p.30 | model, simulation count |
| Benary cross | white 0.8; grey on white 0.45; grey on black 0.5 | 334 section 4.3, p.17 | model |
| Munker-White | top grey bars 0.6; bottom grey bars 0.4 | 334 section 4.5, p.17 | model |
| Checkerboard | X display 0.45; cross display 0.55 | 334 section 4.6, p.25 | model |
| Simultaneous contrast, Gilchrist display | on black +0.09 (1.39); on white -0.03 (1.27), CRT stimulus; veridical 1.30 | 567 Fig 19, p.815 | data, printed in the bars |
| Dome area effect | darker region rises from 4.5/ to 7.8/ | 567 p.800 to 801 (Fig 3) | data |
| Watercolour and neon ratings, two-dot case | about 6.6, 6.4, 5.8, 5.9, 6.3, 6.6 (stimuli 1 to 6) | 281 Fig 11, p.9 (read off chart) | data |
| Assimilation, purple removed | about 2.7 (orange arcs) and 1.1 (dashes) | 281 Fig 11, p.9 | data |
| Cogan 1982 flash sensitivity | subjects about 27, 19.5, 17.5, 17.5, 13.5; model about 0.58, 0.41, 0.40, 0.32, 0.46 (read from bars; not printed) | 577 section 6, p.35 | data and model; alpha 0.001 and Gamma 0.5 fitted (p.13) |

Qualitative targets. Figure 1 and 2 isobrightness of 577 (p.30 to 31); the Ehrenstein brightness of 472 (Fig 9, p.1034 to 1036); the Kanizsa and Glass percepts of 472 (Figs 11 to 14); the stratification and transparency of 353 (Figs 12 to 18); the Kanizsa figure-ground and lightness of 491 (Figs 2 to 8); the Craik-O'Brien-Cornsweet effect of 469 (Figs 14 and 18, p.261); the Figure 10 constancy ratio 1 to 3 of 469 (p.251).

Lamina status for the lightness targets (round-1 report, not re-read): met are L1, L2, L2b, L3 in part, and L4; not met are the top patch under articulation (0.781 against 0.8) and the area-effect end (0.796 against 0.9). Filling-in, from the same report: F1 at 24 of 24 with the LAMINART boundary and 21 of 24 with the lightness boundary; F3a at 121 of 138.

## 8. lamina status

| Class (file, line) | Paper locator | Match | Departure or note |
| --- | --- | --- | --- |
| LightnessParams.paper() (lightness/LightnessParams.java, lines 54 to 72) | 306 Table 1, p.800; A2 to A23 | Every value matches Table 1 (checked field by field, section 9.3) | Page tags wrong; see section 9.3 |
| LightnessParams.areaRule() (lines 76 to 80) | 306 Table 1, area row | zeta_A = eps_A = 100 match | The area-rule label collides with 567 eq 2 (section 9.3) |
| HorizontalCellNetwork (lightness/HorizontalCellNetwork.java, lines 85, 151, 155) | 306 A8, A5, A4 | Neighbourhood excludes the centre (A8); sigmoid aH h^2 / (bH^2 + h^2) via Kernels.hill with h2 = bH^2 (A5); f(H) = B_h exp(H) (A4) | Page tags wrong |
| PhotoreceptorAdaptation (lightness/PhotoreceptorAdaptation.java) | 306 A1 to A3 | Javadoc form matches; body not read for this document | Forward Euler step is engineering, with a stability bound in the javadoc (lines 15 to 19) [inferred] |
| CenterSurroundContrast (lightness/CenterSurroundContrast.java) | 306 A9 to A16 | Javadoc gives A9 as Kernels.shuntRate with decay A, ceiling B, floor D, drive C, inhibition E; body not read | [inferred] |
| BorderNormalizedGaussian (lightness/BorderNormalizedGaussian.java, line 43) | 306 A12, A22 to A26 | Tap exp(-(dr^2 + dc^2)/alpha^2) matches A12; normalisation per class javadoc lines 11 to 14 | Page tag wrong |
| LightnessFrontEnd (lightness/LightnessFrontEnd.java, lines 93 to 95 and 122 to 124) | 306 A17, A18 | M = [w_s (X^s + b_S) + w_m (X^m + b_M) + w_l L]_+ with Math.max(v, 0), i.e. the rectifier is present | Page tag wrong (cites p.805, print p.803). The 306 extract's note that the rectifier is absent is wrong (section 9.2) |
| BhlawAnchoring.integrate (lightness/BhlawAnchoring.java, lines 66 to 77) | 306 A19, A20 | A19 is Kernels.shuntRate(a, B_A, C_A, 0, 1, Psi M, 0) = -B_A a + (C_A - a) Psi M; A20 is shuntRate(Psi, 1, B_psi, 0, 1, T_psi, H) times tau_Psi, which gives -Psi + (B_psi - Psi) T_psi - Psi H; both match | Forward Euler (engineering) |
| BhlawAnchoring threshold (line 72) | 306 A21 | H = phi when the blurred maximum reaches varpi, else 0 | Page tag cites p.805; print p.803 |
| BhlawAnchoring shortcut (lines 90 to 101) | 306 A29 to A31 | Lines 92, 94 and 96 match A29, A30 and A31 | Page tags cite p.805; print p.804. The code uses A29 directly; A27 is its defining equation [inferred equivalent] |
| SurfaceFillIn (fillingin/SurfaceFillIn.java, header lines 5 to 23) | 437 eqs 4, 5, 8 | Four-neighbour stencil (eq 5) and steady state (I + L) z = X, equal to eq 8 | Backward Euler and conjugate gradient for the time stepping, tolerance 1e-5 and cap 4000 (engineering). phi_z enters only the time scale (javadoc) |
| BoundaryGate (fillingin/BoundaryGate.java, lines 59 to 77) | 437 eqs 6, 7 | r = mu / (1 + nu (above + below)) with the half-offset points of eq 7 | Off-canvas point takes the other point of the pair (engineering; 437 section 11 says the paper does not state this rule) |
| FillingInParams (fillingin/FillingInParams.java, lines 24 to 26) | 437 eq 6; phi_z not printed | mu 1000 and nu 10000 match eq 6 | phi_z 0.001 is engineering. The page tag "p. 56" is wrong; print p.23 (section 9.3) |
| SurfaceLightness (fillingin/SurfaceLightness.java, lines 9 to 12, 100 to 107) | none; 306 A31 on F | Composition: 437 filling-in with X = M, then 306 shortcut on F | No held paper prints this composition. 383 anchors F with BHCAW A45 and its own H. The class javadoc cites 2006 for M (A18); A18 is 306's (383's pool is A38) [inferred departure] |
| LaminartBoundary (fillingin/LaminartBoundary.java) | 437 eq 6 Y | Y from V2 layer 2/3 summed over orientation | Gains, the 2 by 2 average and the cap are engineered (javadoc; no printed value) |
| LightnessBoundary (fillingin/LightnessBoundary.java) | 437 eq 6 Y | Y from the lightness contrast | Engineered option, not read here |
| fillingin/package-info.java lines 18 to 19 | 437 section 11 | Says the ON and OFF channels, binocular and depth stages, and spiking forms are not built | Consistent with the code |

Not built, with the paper that prints each: the ON and OFF FIDO channels (437 eqs 13 to 17, 29 to 33; 353 eqs 29 to 34); the binocular and depth FIDOs (437 eqs 26 to 31, 45 to 56; 353 eqs 35 to 44); the long-range propagation and complex-cell gate (383 A33 to A44); the BHCAW anchoring (383 A45 to A49, A53 except as in section 4.6); the Grossberg and Todorovic gate (469 A23) and the 1995 gate (472 eq 53); the chromatic stage (306 A32 to A47; Omega = 2 is in the table but no field uses it, LightnessParams line 52 onward); the binocular combination (577 eqs 1 to 7; 364); the neon and watercolour mechanisms (281; 337 section 6); the flash transmitter (577 eq 9). The filling-in and lightness constants lamina uses for these stages are the ones in section 5.

## 9. Corrections and inconsistencies

### 9.1 The round-1 report

1. Report: Table 1 of 306 on p.797. Print: p.800 (306 Table 1 heading; render checked in 306 section 4).
2. Report: eq 4 of 306 on p.804, and the parameter table at p.797. Print: A4 on p.801.
3. Report: the white value is "0.5, unclear" and the report gives "4" in places. Print: varpi = 0.5 in Table 1 (p.800), with the varpi glyph in A21 and A27 to A35. The "4" is a text-layer misreading and a figure label (306 section 9 item 2).
4. Report: the gain of the anchoring stage is C with dC/dt = t_C{-C + (B_C - C) T_C - C H}. Print: Psi, with tau_Psi, B_Psi and T_Psi (306 A20, p.803).
5. Report: 1.12.383 is the later rule that replaces 2004. Extract: the copy is TR CAS/CNS-TR-2003-16, submitted October 2004, and 306 section 8 names the submitted paper as the fuller model that 2004 simplifies (section 2 of this document).
6. Report: Table 2 of 1.12.383 on pp.30 to 31. Print: Table 2 on p.31; Table 3 on p.43 (383 section 4).
7. Report: the large-scale Gabor set (0.01, 120, 48, 48) at "eq 18 kernel block, pp.23 to 24". Print: after eq 12, p.23 (437 section 4). The second set (0.1, 30, 12, 12) is after eq 19, p.25. Both are S02 and S04 constants, but the report's locator is wrong.
8. Report: "theta_s = 0.1, theta_l = 7 at eq 11". Print: theta_f = (0.1, 7) after eq 11 (p.24); theta_s = (7, 1) after eq 19 (p.25) (437 section 4 and item 5).
9. Report: 1.12.353 gives "neon colour spreading and colour filling-in". Print: 353 has no chromatic equation; its neon case is luminance contrast (353 section 10).
10. Report: 1.12.577 gives "binocular filling-in equations". Print: 577 writes the combination in eqs 1 to 7 and the spread in words, with no diffusion equation (577 section 10).
11. Report: 1.12.437 p.22 says its gate follows Grossberg and Todorovic 1988. The 437 extract has no such sentence in its lineage (437 section 8). (round-1 report, not re-read) claim not confirmed.

### 9.2 Inside the extracts

1. 306 section 11 (extract) says LightnessFrontEnd omits the rectifier in A18. The code has Math.max(v, 0) at lines 94 and 123 (section 8). Corrected in this document.
2. 306 section 4.4 is given as p.801 in the extract (section 10) and as p.807 in the round-1 report. Not settled; see section 10.
3. 306 Appendix C says eps_H is defined in "Eq. (A9)". It is A8, p.803 (306 section 9 item 1).
4. 383 section 9 item 5: the text says H "lowers but does not completely shut off" Psi, but the simulated form A53 sets H to phi with no leak. A47 is leaky and A53 is a step.
5. 383 section 9 items 1 to 4: Figure 9 and 10 mismatch (A4); "Table 2" for anchoring kernel sizes is Table 3; Figure 19 uses eps = 20 against Table 2's 100 and 200; the speed claim is 100 times (A38) and 1000 times (A40, section 4.4).
6. 437 section 9 item 1: p.21 says Euler for the filling-in; eq 8 (p.23) iterates the steady state. The integration method is not settled by the paper.
7. 437 section 9 item 11: the year is 2009 in the catalog; the title block gives April 2007 submission, August 2007 revision.
8. 577 section 9: the sign of y_i in eqs 1 and 4 is incompatible with eq 7 (the printed excitatory term is B + y_i, eq 7 needs B - y_i); alpha_1 and alpha_2 are used inconsistently; the appendix is missing; pages 1 to 44 are printed twice in the PDF (577 section 1, section 9).
9. 472 section 9: eq 24 and eq 50 are absent; the symbol p is both a coordinate and the optimal distance; the epsilon of eq 53 is printed as gamma in the parameter list.
10. 469 section 9 item 1: A4 and A5 are log-power kernels, not the Gaussians the text calls them. The self-term is undefined.
11. 281 section 9: the text gives "drop to 2.7 and 1.1"; Figure 11 gives the values as means. F(2,39) has unexplained error degrees of freedom.
12. 567 section 9: the surround rule (p.800 to 801) is replaced by the area rule without reconciliation in print.

### 9.3 lamina code locators

The constants in LightnessParams.paper() and FillingInParams.printed() match their printed sources (section 8). The defects are in the page tags. Equation numbers in the tags are right.

1. lightness/LightnessParams.java, lines 54 to 72: each tag says p.804 or p.805. Table 1 is on p.800. A2, A4 and A5 are on p.801; A7 on p.802; A8, A9, A10, A12, A14, A18 to A21 on p.803; A23 to A24 on p.804.
2. lightness/LightnessParams.java, line 75: the comment calls the blur "the area rule". 567 eq 2 is a different effect, a relative-area rule with no blur. Rename the comment.
3. lightness/package-info.java, line 4: catalog 1.12.462 should be 1.12.306.
4. lightness/HorizontalCellNetwork.java, lines 85, 151, 155: eq 8 cites p.804 (print p.803); eq 5 and eq 4 cite p.804 (print p.801).
5. lightness/BorderNormalizedGaussian.java, line 43: eq 12 cites p.805 (print p.803).
6. lightness/LightnessFrontEnd.java, lines 93 and 122: eq 18 cites p.805 (print p.803).
7. lightness/BhlawAnchoring.java, line 72: eq 21 cites p.805 (print p.803); lines 92, 94, 96: eqs 29 to 31 cite p.805 (print p.804).
8. fillingin/FillingInParams.java, lines 25 and 26: "eq 6 p. 56" should read eq 6, p.23 (437 eq 6 is on p.23 of 36 printed pages).
9. fillingin/LaminartBoundary.java, line 16: "eq 6 p. 56" should read p.23.
10. fillingin/package-info.java, lines 5 to 7: "Grossberg and Hong (2006) use the stage on the multiple-scale output". 383 has its own filling-in stage (A38 to A44) with a complex-cell gate, not the 437 eq 4 stage. Remove the attribution.
11. fillingin/SurfaceLightness.java, lines 9 to 10: the cite to 2006 for M (A18) should be 306 A18; 383's pool is A38.
12. fillingin/BoundaryGate.java, lines 5 to 6: the javadoc names Grossberg and Todorovic 1988 as the origin of the eqs 6 and 7 stage. The 1988 gate is A23, P = delta / (1 + eps (Z + Z)) (1.12.469 A23, p.277), and 1.12.469 section 11 says lamina does not implement it. The lamina gate is the 437 form, so the attribution should be to Fang and Grossberg 2009 alone. fillingin/SurfaceFillIn.java line 5 carries the same attribution.

### 9.4 Catalog

1. 1.12.383: catalog year 2006; the copy is TR CAS/CNS-TR-2003-16, submitted October 2004, revised May 2005. Cite the copy.
2. 1.12.437: catalog year 2009; the copy is a preprint submitted April 2007, revised August 2007.
3. 1.12.493: catalog year 2003; the text is dated 2000 (TR CAS/CNS-TR-2000-018).
4. 1.12.577: catalog year 1999; the paper's own Table 1 cites 1998 (577 section 9).
5. 1.12.469: the catalog file_path does not exist on disk; the PDF was exported from DEVONthink.
6. 1.12.339 extract attributes Cohen and Grossberg 1984a to 1.12.306. 1.12.306 is Hong and Grossberg 2004. Cohen and Grossberg 1984 is not held (round-2 notes).
7. 1.12.334: the T3 copy is TR CAS/CNS-TR-98-026, marked "in press" (334 header).

### 9.5 Round-2 notes resolved here

1. LightnessParams.paper() against the 2006 surround weights (0.2, 0.2, 0.6 against 0.25, 0.25, 0.5; b_M 0.001 against 0.01): the code takes the 2004 values, and 306 Table 1 prints them. No defect.
2. LightnessParams line 75 name collision: confirmed (section 9.3 item 2).
3. FillingInParams page tag: confirmed (section 9.3 item 8).
4. 437 eq 6 gate constants: match eq 6. The 472 values delta 1000 and eps 10000 are the same numbers in eq 53, a different law (section 4.5).

## 10. Open items

1. phi_z. No held paper prints a value. The code's 0.001 is engineering. A missing paper would settle it only if it prints the time scale: the Fang and Grossberg print (not the 2007 preprint) or Grossberg and Hong 2006 (journal print).
2. Integration method for the filling-in (437 section 9 item 1). The Euler and steady-state statements conflict. Settled only by the Fang and Grossberg print.
3. tau_H (383 A47), and the layout of A27 to A32 (383 section 3, garbled). Needed for BHCAW. The journal print of Grossberg and Hong 2006 would settle both.
4. The anchoring of the filled-in surface. No held paper prints A applied to F with the BHLAW shortcut, which is what SurfaceLightness does. 383 prints A45 with BHCAW. Either the 2006 journal print or a decision in lamina settles it.
5. Chromatic filling-in. No held paper prints a chromatic FIDO equation. Cohen and Grossberg 1984 (the feature contour and colour spread) and Grossberg and Mingolla 1985 (1.12.360) would settle it. Cohen and Grossberg 1984 is not held; it belongs in missing-papers.
6. 306 section 4.4 page: p.801 in the extract, p.807 in the round-1 report. The printed page decides whether the colour section is in the front end or after it.
7. The 2007 preprint of 437 against the Spatial Vision print. Its constants are used here as printed in the preprint.
8. Kelly and Grossberg 2000: the appendix at a web address is not in the PDF (334 section 3). Needed to check the Benary and checkerboard numbers.
9. Grossberg and McLoughlin (in press) and Francis and Grossberg 1996, cited by 491 and 334 for the mathematics of FACADE, are not among the extracts. Check the store.
10. Grossberg and Kelly 1999: the appendix that defines alpha_2 and Gamma of eqs 5 and 6 is missing from the TR (577 section 9). The sign question in section 4.7 depends on it.
11. Pinna and Grossberg 2005 (281): the test of F(2,39) and its degrees of freedom are unexplained (281 section 9).
12. Binocular syncytium constants. 364 prints none. A build of S03's binocular stage needs the Grossberg 1987 binocular equations, which are not printed in any held paper.
13. Round-1 report claims not checked here: the lamina status of section 7 (docs/lightness/README.md, docs/fillingin/README.md) and the lamina tests behind it.
