# S02 boundary

Level 2 subsystem document, built from the round-1 report `spec-r1-S02-boundary-2026-12-15` (parts 1 and 2), the paper extracts in `papers/` listed in section 10, the round-2 notes for S02, and lamina's code under `src/main/java/com/hellblazer/lamina/cortical/`.

Locators: `papers/<tumbler>.md eq N p. P` is the extract's transcription of the paper's equation N on printed page P. A locator that names only a section or figure of an extract is written `papers/<tumbler>.md §n`. Code locators are `file:line` relative to `src/main/java/com/hellblazer/lamina/cortical/`. [excerpt] marks a claim taken from a search excerpt or a section the extract did not transcribe; [inferred] marks a reading this document draws from the printed form.

## 1. Scope

S02 computes boundaries: oriented, contrast-sensitive, polarity-insensitive contour signals that group collinear inducers and complete across gaps. In the models, the computation runs through the simple and complex cells of V1 layer 4, the layer 2/3 bipole with short-range competition across orientations, and the layer 6 and layer 4 feedback that folds the layer 2/3 output back onto the input. The 1985 and 1997 models add a non-laminar end-cut stage and dipole competition.

The boundary's neighbours are these. The retina and LGN relay (S01) supply the input and receive the layer 6 corticogeniculate gain signal that leaves this subsystem; S02 lists the signal as an interface only, and the gain stages that act on it belong to S01. Boundary gating of surface filling-in is S03. Depth ownership and figure-ground are S04. Top-down attention and learned templates from object recognition enter through the signals in section 6 and belong to S06 and S07.

Lamina's S02 code is the Raizada and Grossberg 2001 V1 and V2 circuit at two orientations (the print) and at twelve (RDR-101), its retina, LGN and simple-cell front end, and the V2 layer 2/3 boundary that the filling-in stage reads (`fillingin/LaminartBoundary.java`).

## 2. Model lineage

| Model (tumbler) | What it added | Status in this stack |
| --- | --- | --- |
| Grossberg and Mingolla 1985, Psychological Review (1.12.360) | BCS: oriented masks, perpendicular dipole competition, long-range cooperation, feedback h(Z), end cutting. No layers, no printed numbers; appendix A1 to A19 (rendered) `papers/1.12.360.md §3, §4`; round-1 part 1 §2 | Source of the non-laminar forms and of qualitative targets. Not built. Its bipole role is taken over by Ross et al. 2000. |
| Grossberg and Mingolla 1985, Perception and Psychophysics (1.12.339) | BC system for textures with twelve orientations; appendix A1 to A28 (rendered where the text layer garbles them; it refines the 1.12.360 stages); the only printed parameter is beta = 0 `papers/1.12.339.md §3, §4` | Lineage. Not built. |
| Gove, Grossberg and Mingolla 1995 (1.12.472) | LGN relay with endstopped corticogeniculate feedback E and M (eqs 8 to 13), Gabor simple cells, twelve orientations; relay constants C = 100, S = 10, W = 0.16 `papers/1.12.472.md §3, §4` | The LGN gain loop lamina builds is Raizada and Grossberg's eqs 4 to 7, not this relay. The relay is not built. |
| Ross, Grossberg and Mingolla 2000 (1.12.440) | First closed-form laminar BCS: layers 4C, 2/3 and 6, disynaptic inhibition D (eq 24), bipole kernel Z (eq 26), layer 6 feedback to layer 4 (eqs 17, 18), Table 4 constants `papers/1.12.440.md §3, §4` | Eq 26 supplies the K = 12 bipole angle and curvature factors. Its layer 2/3 equations (eqs 19 to 25) and Table 4 are not built. |
| Grossberg and Williamson 2001 (1.12.304) | Developmental model: H = UV, T+, T-, W+, W- learned from zero by eqs 29 to 40; activation equations at eqs 3 to 28, adult circuit eqs 20 to 26 with Gamma = 0.1 `papers/1.12.304.md §3` | Provides the origin of the kernels and T matrices that Raizada and Grossberg cite. The learning laws are not built. The 1998 technical report (1.12.459) is the preprint with the same 40 equations and 28 constants; its Fig 4 orientation bias settles the K = 2 cross-orientation H (specification O10). Its adult circuit differs from RG01's: Gamma 0.1 against 0.2, lambda 1.25 against 1.5, eta 2.0 against eta+ 2.1, no Hill on the layer 4 inhibition, m driven by eta^2 x^2, T+ subtracted inside a rectifier in z, and F(z) discontinuous at Gamma (`papers/1.12.459.md` §3, §8, §11). It prints no T+ or T- values. |
| Grossberg and Raizada 2000 (1.12.422) | First V1 and V2 laminar grouping and attention model: eqs 1 to 23 with attention to layer 6 only, no sigmoid on the layer 6 to 4 path `papers/1.12.422.md §2, §3` | Superseded for the circuit by Raizada and Grossberg 2001. Four of its constants differ from the 2001 print (section 5). |
| Raizada and Grossberg 2001 (1.12.354) | Attention added to layer 2/3 (eqs 20, 21), Hill sigmoid on the layer 6 to 4 path (eq 16), V2 layers 6 and 4 (eqs 22, 23), V21 feedback, printed T matrices `papers/1.12.354.md §1, §8` | The circuit lamina builds (`LaminartCircuit`, `LaminartFrontEnd`). Recommended equations of record (section 4). |
| Yazdanbakhsh and Grossberg 2004, technical report (1.12.298) | LAMINART with a 1 ms synaptic and 2 ms per unit axonal delay; eqs 1 to 6 for layers 6, 4 and 2/3 with interneurons; eta+ = 0.15, gamma = 0.6, W- = 0.67 W, C = 1.7, D = 1.2 `papers/1.12.298.md §3, §4` | Gives the 6-to-4 operating point (section 8.2). Its delays and its layer 2/3 interneuron pair are not built. |
| Bhatt, Carpenter and Grossberg 2007 (1.12.359), dARTEX | Boundary stages A.1 to A.40 with an orientation kernel (A.19, omega_v = 0.84), competition (A.28, omega_m = 2.5, A_m = 2.5), a different bipole (A.21 to A.27), dART match and category learning, attention shroud | Lamina borrows the two omegas and A_m for the twelve-orientation circuit only. The dARTEX bipole, dART and shroud are not built. |
| Grossberg 2021 (1.12.301) | Review of the canonical circuit; no equations; pathway names for layers 6, 4, 2/3 and layer 1 `papers/1.12.301.md §2, §3, §8` | Names the layers. Supplies no constants. |
| Grossberg 1987, monocular theory (1.12.337) | BC and FC systems in one monocular architecture; no equations printed, four numbers printed; boundaries gate colour and brightness spread `papers/1.12.337.md §1, §3, §4` | Lineage for S03. Not built. |
| Grossberg 1997 FACADE (1.12.491); Kelly and Grossberg 2000 (1.12.334) | Boundary copies per depth; boundary capture of surfaces; T-junction sensitivity `papers/1.12.491.md §1, §7`; `papers/1.12.334.md §1, §7`; no equations or parameters printed in either (`papers/1.12.491.md §3, §4`) | S04 and S03. The S02 interface is the BCS copy per depth. Not built. |
| Grossberg 2003 (1.12.493) | Filling-in of forms with boundary-gated diffusion; the boundary output pools opposite contrast polarities and so is invisible `papers/1.12.493.md §1, §3` | S03. Not built here. |
| Grossberg 2016 (1.12.524) | V2 border ownership and V1 to V2 disparity; shunting off-surround from V2 layer 6 onto layer 4 turns absolute into relative disparity; no equations printed; D- = 0.2 and sigma_inh = 1.0 printed as the best setting (Figs 12D, 13C) `papers/1.12.524.md §3, §4` | S04. Not built. |
| Zhaoping 2005 (1.12.572) | V2 border ownership from intracortical interactions; principal and interneuron pair per location and direction; eqs 1 and 2, signal functions g_x and g_y, seven-case lateral kernel J, disynaptic W, eqs 3 and 4 (pp. 151 to 152) `papers/1.12.572.md §1, §3, §4` | Separate model for S04. Not built. |

The stack's build of the boundary is the Raizada and Grossberg circuit. The older laminar model (Ross et al. 2000) and the developmental model (Grossberg and Williamson 2001) contribute constants and kernels; they do not contribute a second circuit.

## 3. Circuit

The reference circuit is Raizada and Grossberg 2001. The paper gives layers, not a laminar diagram in the text; its layer assignments are in Table 1 (p. 10) and Fig 6 [excerpt] `papers/1.12.354.md §2`.

| Population | Symbol | Layer (area) | Driven by | Projects to | Equations |
| --- | --- | --- | --- | --- | --- |
| Retinal ON and OFF | u+, u- | retina | image I | LGN | 1, 2 |
| LGN ON and OFF | v+, v- | LGN | [u+]+, [u-]+; layer 6 gain A (on-centre), B (off-surround) | simple cells R, L | 4, 5 |
| Simple cells | R, L | V1 layer 4 precursors | LGN v+, v- through the DOOG kernels D | complex cells | 8, 9 |
| Complex cells, polarity pooled | C | V1 layers 4 and 6 input | S of both polarities | layer 6 x, layer 4 y | 11, 12 |
| Layer 6 pyramids | x | V1 layer 6 | C; F(z) fed back from layer 2/3; V21 x of V2; attention | layer 4 y; LGN through A and B | 6, 7, 14, 15 |
| Layer 4 spiny stellates | y | V1 layer 4 | C; eta+ x (layer 6 on-centre); inhibition f(sum W+ m) | layer 2/3 z through [y]+ | 17, 18 |
| Layer 4 interneurons | m | V1 layer 4 | eta- x; self-inhibition f(sum W- m) | layer 4 y (off-surround) | 19 |
| Layer 2/3 pyramids | z | V1 layer 2/3 | lambda [y]+; H-weighted F(z) of neighbours; attention a_excit; inhibition (z + psi) sum T+ s | F(z) to layer 6 and to V2; s | 13, 20 |
| Layer 2/3 interneurons | s | V1 layer 2/3 | H-weighted F(z); attention a_inhib; inhibition s sum T- s | z (inhibitory) | 21 |
| V2 layer 6 | x (V2) | V2 layer 6 | V12(6) F(z of V1); phi F(z of V2); attention | V1 layer 6 through V21; V2 layer 4 | 22 |
| V2 layer 4 | y (V2) | V2 layer 4 | V12(4) F(z of V1); eta+ x (V2); inhibition f(sum W+ m of V2) | V2 layer 2/3 z | 23 |
| Attention | att | not a population: a Gaussian input | higher areas (not modelled) | layer 6, z, s, V2 layer 6 | 14, 20, 21, 22 |

The paper says the route from layer 1 to layer 6 is "not explicitly implemented" and that attention is given to layer 6 directly `papers/1.12.354.md §2`. The attention term is therefore an input to layer 6 without a layer 1 stage.

Two structural facts about the reference circuit matter for the build. First, the 6-to-4 on-centre enters eq 17 as an ungated driving term, eta+ x, and is made modulatory only by the layer 4 off-surround f(sum W+ m), which appears in the numerator and the denominator of eq 18 `papers/1.12.354.md §3, eq 17, 18`; the 2001 paper never checks the subthreshold claim numerically; Yazdanbakhsh and Grossberg 2004 supports it by simulation only (Fig 4, p. 10; `papers/1.12.298.md §10`). Second, the layer 2/3 output F(z) is the only signal that crosses from V1 to V2 and the only signal that feeds layer 6 back; nothing in the print routes layer 2/3 to LGN except through layer 6.

Lamina's realisation (`LaminartCircuit.java:264` to `:278`). Layer 2/3 z, s and layer 4 m are integrated `Layer23` populations. Layer 6 x and layer 4 y are `EquilibriumLayer`s solved at equilibrium, not the kit's `Layer6` or `Layer4` role kernels. The laminart package builds no `Layer4` or `Layer6` role kernel. Those are built in `listparse/ListParseKitCircuit.java`, `listparse/ListParseRankCircuit.java` (:87, :90), `listparse/ListParseMotorCircuit.java` (:125), `kg14/Kg14Circuit.java`, and `cartword/CartwordCircuit.java` (Layer6 :102, :133; Layer4 :110, :138) [grep].

## 4. Equations of record

### 4.1 Recommended build

The equations of record for the V1 and V2 laminar circuit are the printed equations of Raizada and Grossberg 2001, `papers/1.12.354.md §3`, eqs 1 to 23. The reasons are these. It is the 2001 print with the full population set (layers 6, 4, 2/3, V2). The 2000 print (1.12.422, eqs 1 to 23) has the same V1 and V2 layer set and is superseded for the circuit. Lamina builds it. Its four constants that differ from Grossberg and Raizada 2000 are paper-to-paper differences, and the code follows the 2001 values (section 8). Three of its equations carry printed errors or readings that the build must fix (section 9.1): eq 3, eq 7 and eq 22. [inferred]

Eq 3 is corrected to (q - j)^2 and eq 7 to x_pqk. Eq 22 is built as printed, with no alpha C term and with the attention term present, and not as the text's "identical to V1" claim.

| Eq | Printed form (extract transcription) | Term | Locator |
| --- | --- | --- | --- |
| 1 | u+_ij = I_ij - sum_pq G_pq(i,j,sigma1) I_pq | linear, off-surround | papers/1.12.354.md eq 1 p. 20 |
| 2 | u-_ij = -I_ij + sum_pq G_pq(i,j,sigma1) I_pq | linear | eq 2 p. 20 |
| 3 | G_pq(i,j,sigma) = (1/(2 pi sigma^2)) exp(-(1/(2 sigma^2)) ((p-i)^2 + (q-i)^2)); printed second term is (q - i)^2, read as (q - j)^2 | kernel | eq 3 p. 20 |
| 4 | (1/delta_v) dv+/dt = -v+ + (1 - v+)[u+]+(1 + A) - (1 + v+) B | shunting, gated by A, off-surround by B | eq 4 p. 21 |
| 5 | as eq 4 for v-, u- | shunting | eq 5 p. 21 |
| 6 | A_ij = C1 sum_k x_ijk | weighted sum | eq 6 p. 21 |
| 7 | B_ij = C2 sum_pqk G_pq(i,j,sigma1) x_pqk (printed x_ijk; see section 9.1) | weighted sum, off-surround | eq 7 p. 21 |
| 8 | R_ijk = sum_pq ([v+_pq]+ - [v-_pq]+) [D(k)_pqij]+ | rectified, gated product | eq 8 p. 21 to 22 |
| 9 | L_ijk = sum_pq ([v-_pq]+ - [v+_pq]+) [-D(k)_pqij]+ | rectified, gated product | eq 9 p. 21 |
| 10 | D(k)_pqij = G_pq(i - delta cos th, j - delta sin th, sigma2) - G_pq(i + delta cos th, j + delta sin th, sigma2); delta = sigma2/2; th = pi(k-1)/K, k = 1 to 2K | kernel (difference of offset Gaussians) | eq 10 p. 22 |
| 11 | S_ijk = gamma [R + L - |R - L|]+ | rectified | eq 11 p. 22 |
| 12 | C_ijk = S_ijk + S_ij(k+K), k = 1 to K | weighted sum | eq 12 p. 22 |
| 13 | F(z, Gamma) = max(z - Gamma, 0) | rectified threshold | eq 13 p. 22; Gamma = 0.2 at p. 13 and p. 23 |
| 14 | (1/delta_C) dx/dt = -x + (1 - x)(alpha C + phi F(z, Gamma) + V21 x(V2) + att) | shunting, drives only | eq 14 p. 23 |
| 15 | x = (alpha C + phi F + V21 x(V2) + att)/(1 + alpha C + phi F + V21 x(V2) + att) | equilibrium of eq 14 | eq 15 p. 23 |
| 16 | f(x) = mu x^n/(nu^n + x^n) | Hill | eq 16 p. 23 |
| 17 | (1/delta_C) dy/dt = -y + (1 - y)(C + eta+ x) - (y + 1) f(sum W+ m) | shunting, Hill inhibition | eq 17 p. 24 |
| 18 | y = (C + eta+ x - f(sum W+ m))/(1 + C + eta+ x + f(sum W+ m)) | equilibrium of eq 17 | eq 18 p. 24 |
| 19 | (1/delta_m) dm/dt = -m + eta- x - m f(sum W- m) | additive drive, Hill self-term | eq 19 p. 24 |
| 20 | (1/delta_z) dz/dt = -z + (1 - z)(lambda [y]+ + sum H F(z) + a_excit att) - (z + psi) sum_r T+_rk s_ijr | shunting, with rectified drive | eq 20 p. 25 |
| 21 | (1/delta_s) ds/dt = -s + sum H F(z) + a_inhib att - s sum_r T-_rk s_ijr | additive drive, quadratic self-term | eq 21 p. 25 |
| 22 | (1/delta_C) dx(V2)/dt = -x(V2) + (1 - x(V2))(V12(6) F(z_V1) + phi F(z_V2) + att) | shunting | eq 22 p. 25 |
| 23 | (1/delta_C) dy(V2)/dt = -y(V2) + (1 - y(V2))(V12(4) F(z_V1) + eta+ x(V2)) - (y(V2) + 1) f(sum W+ m(V2)) | shunting, Hill | eq 23 p. 25 |

The index of eq 20 fixes the subscript convention of T+ and T-. The sum in eq 20 runs over the first subscript r of T+_rk, which is the index of s, so the first subscript is the source orientation and the second is the target [inferred from the index]. Eq 21 prints its T- sum without a sum sign; the same reading applies `papers/1.12.354.md §3 eq 21`.

The paper solves eqs 14 and 17 at equilibrium (eqs 15 and 18). Eqs 19 to 23 are printed as ODEs. The paper does not say whether eqs 22 and 23 are solved at equilibrium `papers/1.12.354.md §3, equilibrium status`.

### 4.2 Lineage of each law

Each row gives the form printed by each held paper for one law. The recommended form is the first column. Where a column reads "none", the paper has no such term.

| Law | Raizada and Grossberg 2001 (recommended) | Grossberg and Raizada 2000 | Grossberg and Williamson 2001 | Ross et al. 2000 | Other |
| --- | --- | --- | --- | --- | --- |
| LGN population | eq 4, 5; delta_v = 1.25 | eq 5, 6; d_v = 1.25 | eq 6, 7; delta_C = 0.25; (v + 1) B | eqs 10 to 13: shunting with A = B = C = 1 (Table 2); layer 6 multiplicative term | Gove et al. 1995 eqs 8, 9: relay gated by T(x), E and M feedback |
| Simple cell | eq 8, 9: DOOG difference of offset Gaussians, rectified | eq 9, 10, same form | eqs 10, 11: Gaussian pairs at offset sigma2, sign read at 110 dpi | eqs 14, 15: oriented Gaussian sums, squared; eq 16: polarity pooling | Gove et al. eq 14 to 16: odd Gabor, rotated |
| Simple-cell combination | eq 11: gamma [R + L - |R - L|]+, gamma 10 | eq 12, same | eqs 14 to 17: gamma [S^R - S^L]+ and its mirror, with omega sparse term | eq 16: [E1 - E2]+ + [E2 - E1]+ | Gove et al. eq 19: T(A + B - alpha |A - B|), alpha = 1.3 |
| Threshold F | eq 13: max(z - Gamma, 0), Gamma = 0.2 | eq 14: same, G = 0.2 | eq 23: z above Gamma = 0.1 | eq 22: [V - T]+, T = 1e-5, long-range only | none |
| Layer 6 | eq 14, 15: alpha C + phi F + V21 x(V2) + att; x = P/(1 + P) | eq 15, 16: a C + f F + V21 x(V2), V21 = 1.5; attention replaces x(V2) in V1 layer 6 (A.4) | eq 22, 24: alpha C + phi F; no attention, no V21 | eq 27: E6 = 0.5 E^C + V^3 | none |
| Layer 4 spiny stellate | eq 17, 18: shunting; drives C and eta+ x = 2.1 x; inhibition f(sum W+ m) | eq 17, 18: same form; h+ = 2.1 | eq 20, 21: same form; eta = 2.0 | eqs 17, 18: shunting (eq 2 form, C = 2, Table 3); E4 = E^C + V6 and I4 off-surround | YG2004 eq 4: eta+ = 0.15 inside the shunting bracket with LGN input, W- off-surround (driving form) |
| Layer 4 interneuron | eq 19: additive eta- x = 1.5 x; self-inhibition m f | eq 19: same form; h- = 1.5 | eq 25: eta x^2 (quadratic), recurrent W- | not in the model | YG2004 eq 2: gamma = 0.6 linear drive, then shunting self-inhibition W Y4 |
| Layer 2/3 pyramid | eq 20: shunting; lambda [y]+ with lambda = 1.5; H F(z); a_excit = 3; (z + psi) sum T+ s | eq 20: same form; l = 2.5; d_z = 0.125 | eq 26: (1 - z) shunt on lambda [y]+ plus rectified [sum H F - sum T+ s]+, lambda = 1.25 | eqs 19 to 24: disynaptic D from long-range h^l through Hill f (eq 25) | Bhatt A.21: shunting with beta_z = 7.5 and separate bipole terms |
| Layer 2/3 interneuron | eq 21: additive; sum H F; a_inhib = 0.5 att; s sum T- s | eq 21: same form | eq 28: same form, no attention | none | none |
| V2 layer 6 | eq 22: V12(6) F(z_V1) + phi F(z_V2) + att; no alpha C | eq 22: V12(6) F(z_V1) + f F(z_V2); no attention | not modelled | V2 is V1 with CL and Cw doubled | none |
| V2 layer 4 | eq 23: dynamic; V12(4) = 5 F(z_V1) + eta+ x(V2); Hill | eq 23: same form; V12(4) = 2 | not modelled | V2 is V1 with longer bipole | none |
| Hill f | eq 16: mu = 2, nu = 1.1, n = 6 | not printed; no sigmoid on the 6 to 4 path | none; W+ m enters linearly (eq 20) | eq 25: f(w) = w/(alpha + w), alpha = 1e-7 | Gove et al. eq 31: f = T/(E + T), E = 0.15 |
| Bipole kernel | not printed in the 2001 paper; the kernels H are digitised from Fig 8 (section 4.3) | not printed; Fig 11 | eq 27: H = U V, learned | eq 26: Z = sgn(m) exp(-beta(m^2 + n^2)) exp(-mu(n/m^2)^2) cos^lambda(theta difference - sgn(m) arctan(2n/m)), beta = 0.8, mu = 11, lambda = 90 | Bhatt A.23 to A.27: sigma_z = 100, 200, 300, omega_z = 0.001, psi_z = 0.0001; Gove et al. eq 34: sigma1 = 4.0, sigma2 = 0.3, sigma3 = 0.1 |
| Attention | Gaussian, SD 1.5, peak per simulation, all orientations equal | Gaussian, SD 1.5; peaks 0.4 and 0.17 (A.8) | none | none | Bhatt A.33: shroud from PPC |

Several laws differ between the 2000 and 2001 prints. The 2000 model puts attention into V1 layer 6 only, in place of x(V2) in eq 15, and has no attention term in layer 2/3 or in V2 layer 6 (eq 22) `papers/1.12.422.md §2, §3`. The 2001 paper says it adds the direct path into layer 2/3 `papers/1.12.354.md §8`. The layer 4 interneuron is additive in the two Raizada and Grossberg papers and quadratic in the developmental model `papers/1.12.304.md §3 eq 25`. The build uses the additive form because lamina builds the 2001 print.

### 4.3 The kernels

The paper prints W+, W- and H only as figures (Figs 7 and 8), and the text says the kernels were "self-organized" in the 2000 developmental model (papers/1.12.354.md §4, §8). Lamina digitises them: the colormap is MATLAB gray(64), the V1 H raster is 17 by 17 (header of `h-v1-r1-k1.txt`), the V2 H_V2 raster 21 by 21 (`h-v2-r1-k1.txt`), and W+ and W- 13 by 13 (`w-plus-r1-k1.txt`, `w-minus-r1-k1.txt`), and the file headers give cmin and cmax by tick-label fitting (`src/main/resources/com/hellblazer/lamina/cortical/laminart/kernels/*.txt`). Entries carry an error of d/2 on nonzero cells, where d = (cmax - cmin)/64 (the header of `h-v1-r1-k1.txt`). The digitised files are the only numeric form of W+, W- and H in the stack. Their values are not printed numbers, and the build should record them as digitised.

## 5. Parameters

### 5.1 Printed constants of the recommended model

All constants are from Raizada and Grossberg 2001 (`papers/1.12.354.md §4`, from the equations' parameter sentences checked on the render). The paper gives no status for any of them; the extract's labels are "chosen", and every simulation uses one parameter set (p. 25). The last column gives the value printed by Grossberg and Raizada 2000 (`papers/1.12.422.md §4`) and by Grossberg and Williamson 2001 (`papers/1.12.304.md §4`) where they differ, or "same" where they agree.

| Symbol | Printed value | Locator (RG2001) | Other print |
| --- | --- | --- | --- |
| sigma1 | 1 | eq 3, p. 20 | GR2000 s1 = 1; GW2001 sigma1 = 1.0 |
| delta_v | 1.25 | eq 4, p. 21 | GR2000 1.25 |
| C1 | 1.5 | eq 6, p. 21 | GR2000 1.5; GW2001 1.5 |
| C2 | 0.075 | eq 7, p. 21 | GR2000 0.075; GW2001 0.075 |
| sigma2 | 0.5 | eq 10, p. 22 | GR2000 0.5; GW2001 0.5 |
| K | 2 orientations | eq 10, p. 22 | GR2000 K = 2 |
| gamma | 10 | eq 11, p. 22 | GR2000 10; GW2001 10 |
| Gamma | 0.2 | eq 13, p. 13 and p. 23 | GR2000 G = 0.2; GW2001 Gamma = 0.1 |
| alpha | 0.5 | eq 14, p. 23 | GR2000 0.5; GW2001 0.5 |
| phi | 2.0 | eq 14, p. 23 | GR2000 2.0; GW2001 2.0 |
| V21 | 1 | eq 14, p. 23 | GR2000 1.5 |
| delta_C | 0.25 | eq 14, p. 23 | GR2000 0.25; GW2001 0.25 |
| mu | 2 | eq 16, p. 23 | none |
| nu | 1.1 | eq 16, p. 23 | none |
| n | 6 | eq 16, p. 23 | none |
| eta+ | 2.1 | eq 17, p. 24 | GR2000 h+ = 2.1; GW2001 eta = 2.0; YG2004 eq 4 eta+ = 0.15, p. 15 |
| eta- | 1.5 | eq 19, p. 24 | GR2000 h- = 1.5; YG2004 gamma = 0.6, eq 2 p. 14 with the value at p. 15 (interneuron drive; mapping to eta- [inferred]) |
| delta_m | 0.01875 | eq 19, p. 24 | GR2000 0.01875 |
| delta_z | 0.0125 | eq 20, p. 25 | GR2000 d_z = 0.125 (ten times larger) |
| delta_s | 2.5 | eq 21, p. 25 | GR2000 2.5 |
| lambda | 1.5 | eq 20, p. 25 | GR2000 l = 2.5; GW2001 lambda = 1.25 |
| psi | 0.5 | eq 20, p. 25 | GR2000 p = 0.5 |
| a_excit | 3 | eq 20, p. 25 | none |
| a_inhib | 0.5 | eq 21, p. 25 | none |
| V12(6) | 1 | eq 22, p. 25 | GR2000 1 |
| V12(4) | 5 | eq 23, p. 25 | GR2000 2 |
| T+ (2 by 2) | 0.9032, 0.1282, 0.1384, 0.8443 (T+11, T+12, T+21, T+22) | p. 27 | GR2000 A.9 same |
| T- (2 by 2) | 0.2719, 0.0388, 0.0428, 0.2506 | p. 27 | GR2000 A.9 same values; GR2000 prints T-11 twice |
| V2 T+ scale | 0.625 times V1 | p. 27 | GR2000 0.625 (chosen) |
| attention SD | 1.5 | p. 26 | GR2000 1.5 |
| attention peak | 0.05 (Fig 2); 0.02 (Figs 4, 5) | p. 25 to 26 | GR2000 peaks 0.4 and 0.17 for its own runs |
| raw input I | 0.1 and 0.6 (Fig 1); 0.2 (Fig 3); 0.08 (Fig 4); 0.3 (Fig 5) | p. 25 to 26 | GR2000 I = 0.31 and 0.36 |
| distractor contrast | 20 percent (Fig 2) | p. 25 | none |

Lamina's K = 12 constants and the cross-orientation controls of RDR-101 are not in this table, because the paper prints only K = 2. They are in section 8.

### 5.2 Unprinted quantities

The following are needed by a build and are not printed in the 2001 paper (`papers/1.12.354.md §4, §5, §9`): the attention Gaussian's formula and normalisation (only the SD and the peak are printed); the cut radii and sampling of G, D, H, W+ and W-; the grid size; the spatial extent of the V2 bipole kernel (given only in Fig 8b); the stimulus scale of I against image pixels; the orientation count in the attention term (the text says "equally", p. 22); initial state, time step, integrator, run length and stopping rule; the equilibrium of eq 19 for m; whether eqs 22 and 23 are solved at equilibrium; the W+ and W- scale factor (the text says W- is "a little stronger" than W+, p. 24, with no number); the H values.

The delta_C of layer 4 (eq 17 uses 1/delta_C) is not repeated on p. 24. It affects dynamics only, since the layer 4 equilibrium (eq 18) does not contain it.

## 6. Interfaces

Locators in this table name `papers/1.12.354.md` (RG2001) unless a row names another paper.

| Source | Target | Signal | Sign | Type | Time scale | Locator | S-id |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Retina | LGN ON and OFF | u+, u- (rectified) | + | driving | delta_v = 1.25 | eqs 1, 2, 4, 5 | S01 |
| V1 layer 6 | LGN | A (on-centre), B (off-surround) | + and - | modulatory gain | delta_v | eqs 4 to 7, p. 20 to 21 | S01, S14 |
| Higher areas (not modelled) | V1 layer 6, V1 layer 2/3 (z and s), V2 layer 6 | attention Gaussian | + | modulatory, subthreshold by design | not printed | eqs 14, 20, 21, 22 | S06 or S07 [inferred] |
| V1 layer 2/3 | V1 layer 6 | F(z) | + | folded feedback, driving | delta_C = 0.25 | eq 14, p. 23 | S02 internal |
| V1 layer 2/3 | V2 layers 6 and 4 | F(z) with V12 gains 1 and 5 | + | driving | delta_C | eqs 22, 23 | S02 internal |
| V2 layer 6 | V1 layer 6 | x(V2) through V21 | + | modulatory feedback | delta_C | eq 14 | S02 internal |
| V1 layer 4 | V1 layer 2/3 | [y]+ with lambda | + | driving | delta_z = 0.0125 | eq 20 | S02 internal |
| V1 layer 6 | V1 layer 4 | eta+ x (on-centre), W+ m (off-surround) | + and - | modulatory (on-centre subthreshold by claim) | delta_C | eqs 17, 18 | S14 |
| V1 layer 2/3 | V1 layer 2/3 | H F(z) (bipole) | + | driving, collinear | delta_z | eq 20 | S02 internal |
| V1 layer 2/3 interneurons | V1 layer 2/3 | T+ s | - | inhibitory | delta_z | eq 20 | S02 internal |

The paper prints no signal from S02 to S03 (surface), S04 (depth) or S05 (motion) (papers/1.12.354.md §10 and pp. 18 to 19, which name the blob and motion streams as outside the circuit). The boundary's gating of filling-in is therefore not in the 2001 print. The 1985 model gates diffusion by the boundary (round-1 part 1 §4, p. 180), and the 1997 FACADE and filling-in papers give gating from BCS copies (`papers/1.12.491.md §7`; `papers/1.12.493.md §7`). Lamina's filling-in boundary is an engineered reading (section 8).

Grossberg and Williamson 2001 prints no signal to or from S07; its signals are the learning gates F(z), B(E) and m (eqs 29, 33, 34, 37, 38) `papers/1.12.304.md §7`. The round-2 notes state that the 2001 paper never pins the 6-to-4 "modulatory" claim numerically (section 8.2).

## 7. Results the subsystem must reproduce

Each result is qualitative unless the row states a statistic. The build targets are the figures, and the measure is the one the paper prints. Source labels map to extracts: RG2001 is `papers/1.12.354.md`, RGM2000 `papers/1.12.440.md`, Bhatt et al. 2007 `papers/1.12.359.md`, GW2001 `papers/1.12.304.md`, GR2000 `papers/1.12.422.md`.

| Source | Figure | Data or claim | Printed measure |
| --- | --- | --- | --- |
| RG2001 | Fig 1 (p. 2, 17) | Collinear flankers facilitate a low-contrast target and inhibit a high-contrast one (Kapadia et al. 1998) | qualitative crossover; axes not printed |
| RG2001 | Fig 2 (p. 4, 15) | Attention's effect on behavioural threshold largest at low contrast (De Weerd et al. 1999, Fig 3b) | qualitative shape; no fit statistic |
| RG2001 | Fig 3 (p. 5, 15 to 16) | Iso- and cross-orientation surrounds suppress V1 layer 2/3 (Knierim and Van Essen 1992, Fig 10) | qualitative ordering |
| RG2001 | Figs 4, 5 (pp. 8 to 9, 16) | Attention spreads along real and illusory lines (Roelfsema et al. 1998; Moore et al. 1998) | qualitative |
| RG2001 | §3.4 and Fig 1 (p. 16 to 17) | The crossover is attributed to the sigmoid inhibition of eq 16 at high contrast | qualitative; the paper prints no check |
| RGM2000 | Fig 6A (p. 583) | Contour strength rises with support ratio for a Kanizsa square (Shipley and Kellman 1992) | three points, no axis numbers |
| RGM2000 | Fig 6B (p. 583) | Inverted U in line-end density (Lesher and Mingolla 1993; Soriano et al. 1996) | qualitative |
| RGM2000 | Figs 7, 8 (pp. 584 to 585) | Ambiguous grouping, proximity and good continuation | qualitative |
| RGM2000 | Fig 9A, B, C (pp. 584 to 585) | V1 and V2 illusory contours (Grosof et al. 1993; von der Heydt et al. 1984; Kapadia et al. 1995) | qualitative |
| RGM2000 | Fig 10 (p. 585) | Contours form perpendicular to regular line ends, not pointed ones (Kennedy 1978) | qualitative |
| RGM2000 | Table 4 (p. 582) | The printed constants are the numbers a build can test (`papers/1.12.440.md §4`) | none |
| Bhatt et al. 2007 | Fig 8, p. 3190 | OBTS fit to human data: correlations 0.95, 0.91, 0.77 at Dhwithin 5, 10, 15 degrees | r; the tuned set overlaps the fit set (section 9.1) |
| Bhatt et al. 2007 | p. 3190 | Parallel minus T difference at Dhbetween 45: model 3.1, 1.1, 2.1, 4.5 percent; data 12, 12, 4, 10 percent | sign agrees, magnitude does not |
| GW2001 | Figs 11 to 13, pp. 47 to 49 | Layer 2/3 activity above Gamma = 0.1 for colinear gaps (case 2) and below for a gap beside one edge (case 3); reducing W+ by 50 percent keeps the rule, by 60 percent case 3 becomes suprathreshold; reducing T+ by 30 percent keeps the rule, by 50 percent partly, by 60 percent it is lost | threshold statements; these are the balance tests for lamina's W+ and T+ levers |
| GR2000 | Figs 1, 7; 2, 8; 3, 9 | Polat et al. 1998; Reynolds et al. 1999; Roelfsema et al. 1998 | qualitative; no statistic |
| Gove et al. 1995 (1.12.472) | Glass patterns, p. 1040 (sec. 6) | Quasi-tangent share of nodes: 27.9 percent of complex cells against 50.2 percent of the full BCS output; reverse contrast 13.5 and 4.0 percent | model-internal count (activity above 10 percent of maximum; orientation within pi/8 of the tangent); no data target |
| Kelly and Grossberg 2000 (1.12.334) | Checkerboard X and cross displays, Figs 23a and 23b (sec. 4.6); Benary and Munker-White outputs (secs. 4.3, 4.5) | Gray square 0.45 (X) and 0.55 (cross); Benary white 0.8, gray 0.45 and 0.5; Munker-White top 0.6, bottom 0.4 | model outputs, no statistic; the checkerboard result depends on the boundary end gaps (sec. 4.6) |

The 2001 paper says its simulations "quantitatively" reproduce the data (p. 2), but prints no fit statistic. The only numeric fit statistic in the S02 extracts is the Bhatt correlation, and its tuned set overlaps the test set. The build's acceptance tests for S02 are the constants in section 5 and the qualitative orders in the rows above, not a fit.

## 8. lamina status

### 8.1 Constants

Each constant in the four laminart files and in LaminartBoundary is listed with its value, its locator in the code, the printed value it matches, and its status. "Matches" means the code value equals the print at the stated locator. "Engineered" means no held paper prints the value. "Borrowed" means a held paper prints the value for another purpose.

| Constant | Code value | Code locator | Print that matches | Status |
| --- | --- | --- | --- | --- |
| LaminartFrontEnd.SIGMA1 | 1 | `LaminartFrontEnd.java:38` | RG2001 eq 3 p. 20 | matches |
| G_RADIUS | 4 | `:39` | none | engineered (Gaussian cut at 4 sigma1) |
| DELTA_V | 1.25 | `:41` | RG2001 eq 4 p. 21 | matches |
| C1 | 1.5 | `:42` | RG2001 eq 6 p. 21; GR2000 1.5; GW2001 1.5 | matches. The comment's "page inferred" is stale: the extract read the render at p. 21 |
| C2 | 0.075 | `:43` | RG2001 eq 7 p. 21; GR2000; GW2001 | matches. Same comment fix |
| SIGMA2 | 0.5 | `:45` | RG2001 eq 10 p. 22; GR2000; GW2001 | matches |
| GAMMA | 10 | `:46` | RG2001 eq 11 p. 22; GR2000; GW2001 | matches. Same comment fix |
| D_RADIUS | 3 | `:47` | none | engineered (cut) |
| ALONG_RATIO | 3 | `:49` | none in the held extracts | borrowed from ARTSCENE eq 7 (Grossberg and Huang 2009, not held); engineered at K = 12 |
| D_RADIUS_12 | 5 | `:51` | none | engineered (3 SDs of the long axis) |
| LOBE_SUBSAMPLES | 8 | `:52` | none | engineered |
| S12 constants (SIDE 33, OFFSETS 8, SAMPLES 8, ALONG 6, ACROSS 3.5) | computed | `:106` to `:112` | none | engineered (RDR-101 normalisation of eqs 6 and 7) |
| LaminartCircuit.ALPHA | 0.5 | `LaminartCircuit.java:43` | RG2001 eq 14 p. 23; GR2000; GW2001 | matches |
| PHI | 2 | `:44` | RG2001 eq 14 p. 23; GR2000; GW2001 | matches |
| THETA_F | 0.2 | `:45` | RG2001 eq 13, p. 13 and p. 23; GR2000 G | matches RG2001. GW2001 uses 0.1 |
| V21 | 1 | `:46` | RG2001 p. 23 | matches. GR2000 prints 1.5 |
| MU, NU, NEXP | 2, 1.1, 6 | `:48` to `:50` | RG2001 eq 16 p. 23 | matches |
| ETA_PLUS | 2.1 | `:51` | RG2001 eq 17 p. 24; GR2000 h+ | matches |
| ETA_MINUS | 1.5 | `:52` | RG2001 eq 19 p. 24; GR2000 | matches |
| DELTA_M | 0.01875 | `:53` | RG2001 p. 24; GR2000 | matches |
| DELTA_Z | 0.0125 | `:55` | RG2001 p. 25 | matches RG2001. GR2000 prints 0.125 |
| DELTA_S | 2.5 | `:56` | RG2001 p. 25; GR2000 | matches |
| LAMBDA | 1.5 | `:57` | RG2001 p. 25 | matches. GR2000 prints 2.5, GW2001 1.25 |
| PSI | 0.5 | `:58` | RG2001 p. 25; GR2000 | matches |
| A_EXCIT | 3 | `:59` | RG2001 p. 25 | matches |
| A_INHIB | 0.5 | `:60` | RG2001 p. 25 | matches |
| V12_6 | 1 | `:62` | RG2001 p. 25; GR2000 | matches |
| V12_4 | 5 | `:63` | RG2001 p. 25 | matches. GR2000 prints 2 |
| T_PLUS_V2_SCALE | 0.625 | `:64` | RG2001 p. 27; GR2000 A.9 | matches. The comment's "eq 20 p. 26" should read p. 27 |
| A_M | 2.5 | `:65` | Bhatt et al. 2007 A.28 (status not stated, p. 3191) | borrowed; used only at K = 12 |
| POOL_RADIUS | 2 | `:66` | Li 1998 A.6 (not held) | borrowed; K = 12 fallback only |
| ATT_SD | 1.5 | `:69` | RG2001 p. 26; GR2000 A.8 | matches |
| ATT_TWO_VAR | 2 sd^2 | `:70` | none: RG2001 prints the SD and the peak, not the form | engineered (unnormalised Gaussian exp(-d^2/(2 sd^2))) |
| T_PLUS | 0.9032, 0.1282, 0.1384, 0.8443 | `:72` to `:73` | RG2001 p. 27; GR2000 A.9 | matches, under the subscript reading in section 4.1 |
| T_MINUS | 0.2719, 0.0388, 0.0428, 0.2506 | `:74` to `:75` | RG2001 p. 27; GR2000 A.9 (prints T-11 twice) | matches; the GR2000 duplicate is read as T-12 |
| Options.PRINT | all factors 1; the constants above | `:90` | RG2001 | matches |
| LaminartCore5Cg4 wPlusScale | 0.5254 | `LaminartCore5Cg4.java:29` | RG2001 eq 17 factor 1 | engineered departure |
| cGain | 4 | `:30` | RG2001 eq 12 factor 1 | engineered departure |
| lambda | 0.9897 | `:31` | RG2001 eq 20 lambda = 1.5 | engineered departure |
| tPlusV1Scale | 0.7801 | `:32` | RG2001 p. 27 factor 1 | engineered departure |
| gamma (Gamma) | 0.2582 | `:33` | RG2001 eq 13 Gamma = 0.2 | engineered departure |
| LaminartCore5Cg4.DT | 0.1 | `:39` | none | engineered time step |
| LaminartCore5Cg4.RATE_TOL | 1e-5 | `:42` | none | engineered stop rule |
| kernels (eight files) | digitised: H 17 by 17 (V1), 21 by 21 (V2); W+ and W- 13 by 13 | `LaminartCore5Cg4.java:51` to `:58` and `kernels/*.txt` | RG2001 Figs 7 and 8 (images only) | digitised from the print's figures |
| LaminartOrientations.PRINT_ORIENTATIONS | 2 | `LaminartOrientations.java:40` | RG2001 p. 22 | matches |
| TWELVE_ORIENTATIONS | 12 | `:43` | RGM2000 p. 578; Bhatt A.16, A.19 (O = 12) | borrowed (twelve planes are the other papers' count, not the 2001 print) |
| OMEGA_V | 0.84 | `:56` | Bhatt et al. 2007 A.19, omega_v = 0.84 (Table 1, "fitted" in dARTEX) | borrowed |
| OMEGA_M | 2.5 | `:59` | Bhatt et al. 2007 A.28, omega_m = 2.5 (Table 1, fitted) | borrowed |
| G1_RADIUS | 3 | `:116` | Bhatt A.3 Gaussian of SD 1 | engineered cut |
| crossProfile, competitionProfile normalisation | sum to 1 over planes | `LaminartOrientations.java:66` (crossProfile sums over r != t, `:77`); `:101` (competitionProfile sums over all r, `:110`) | Bhatt A.19 normaliser A_v = ((2 pi)^1/2 omega)^-1 | departure (discrete normalisation) |
| BIPOLE_LAMBDA | 90 | `:183` | RGM2000 eq 26 lambda = 90 (Table 4) | matches RGM; used at K = 12 |
| BIPOLE_MU | 11 | `:186` | RGM2000 eq 26 mu = 11 (Table 4) | matches RGM; used at K = 12 |
| bipole radial factor h(d) | Fig 8 centre column, digitised | `:198` to `:215` | RGM2000 eq 26 uses exp(-beta(m^2 + n^2)) with beta = 0.8 | departure: the radial term is replaced by the 2001 figure |
| BIPOLE_DROP, BIPOLE_SUBSAMPLES | 1e-3; 8 | `:189`, `:255` | none | engineered |
| LaminartBoundary.INPUT_GAIN | 10 | `fillingin/LaminartBoundary.java:35` | none | engineered (held-out squares) |
| LaminartBoundary.OUTPUT_GAIN | 5.6 | `:38` | none | engineered (held-out squares) |
| LaminartBoundary.CAP_T | 10000 | `:41` | none | engineered (stop rule) |

The circuit's time scales match the print under one convention. The `Shunt` record reads timeScale * dx/dt = -decay x + (ceiling - e x) P - (x + floor) Q (`layer/Shunt.java:5`, `:13`). The print writes (1/delta) dx/dt = rhs, so timeScale is 1/delta. The code passes 1/DELTA_M, 1/DELTA_Z, 1/DELTA_S and 1/DELTA_V (`LaminartCircuit.java:264`, `:268`, `:273`; `LaminartFrontEnd.java:237` lgnShunt). This matches eqs 4, 19, 20 and 21 [inferred from the record's definition].

### 8.2 Structural departures and readings

The following are not constants but choices of the code that a reader of the print would not see. Each is marked by the reading it depends on.

H is same-orientation only at K = 2. `LaminartCircuit.java:307` to `:309` keep H only where the source and target planes are equal (r == k), and zero the cross-orientation entries unless K = 12. The print's eq 20 sums H over the source orientation r without such a restriction. The kernel headers name Fig 8a for V1 at r = 1 to k = 1 and r = 2 to k = 2 (`h-v1-r1-k1.txt`; `h-v1-r2-k2.txt`), and Fig 8b for V2 at the same pairs; no cross-orientation panel is named. The code's own statements of the reading are at `LaminartOrientations.java:176`, `:235` and `LaminartCircuit.java:297`, and the K = 12 comment is at `LaminartCircuit.java:308`. A cross-orientation H is therefore absent from the figures, and the code's zero is a reading of the figures, not of the equation [inferred]. The developmental model whose kernels RG01 takes supports the zero: in the Grossberg and Williamson 1998 technical report the cross terms of H are learned, not structurally zero, and the Fig 4 orientation bias (same-orientation over total horizontal strength) rises to about 1.0 after eye opening, so the developed cross-orientation H is close to zero at K = 2 (`papers/1.12.459.md` §6, §10; read from the plot, not printed kernels). Specification O10 is settled for H on this evidence (section 10).

W+ and W- at K = 2 take two digitised kernels, the same-orientation vertical one and a cross-orientation one (`r2k1`), and derive the other two by a 90-degree rotation (`LaminartCore5Cg4.java:60` to `:68`). The code's comment cites the Fig 7 caption for the rotation. The caption is not in the extract, so the rotation is not checked against the print.

The layer 6 and layer 4 populations are solved at equilibrium (`LaminartCircuit.java:276` to `:278`). The print solves eqs 14 and 17 at equilibrium and prints eqs 22 and 23 as ODEs. The code treats eqs 22 and 23 as equilibria, and the print does not settle whether that is correct (section 10).

The T matrices are stored [source][target] (`LaminartCircuit.java:155`). This is the reading that eq 20's index forces (section 4.1).

Attention is the same value in every orientation plane and is unnormalised (`LaminartCircuit.java:376` to `:386`). The print gives its SD and peak only. The buffer is written into the input at offset att and feeds layer 6 (eq 14), layer 2/3 (eqs 20, 21) and V2 layer 6 (eq 22) with the coefficients the print gives.

The retina stores [u+]+ and [u-]+ and computes u+ = I - G*I by the Gaussian of eq 3 cut at radius 4 (`LaminartFrontEnd.java:224`). The kernel is the print's, with the cut as engineering.

At K = 12, eqs 6 and 7 carry a factor 1/S12 (`LaminartFrontEnd.java:256`), and eq 20's inhibition carries an orientation competition m (eq 20 extended by Bhatt A.28) and optionally a pooled fallback (Li 1998 A.6), which is off by default (`LaminartCircuit.java:173`, `:289` to `:296`, `:315` to `:321`). The K = 12 settings are RDR-101 choices. Neither the 2001 print nor any held extract prints them.

The 6-to-4 path is driving in form (eq 17). Whether its net effect is modulatory is not fixed by the 2001 print. The W+ scale 0.5254 is an engineering lever of the core5-cg4 setting (`LaminartCore5Cg4.java:29`); the code does not record what it reproduces. The operating point for the modulatory claim is printed in Yazdanbakhsh and Grossberg 2004 (1.12.298): eta+ = 0.15 on the layer 6 to layer 4 on-centre (eq 4, p. 15), gamma = 0.6 on the layer 6 to layer 4 interneurons (eq 2, p. 14; the value is at p. 15), and W- = 0.67 W (p. 15). The paper prints no net-input value. Its modulatory net effect is a simulation result (Fig 4, p. 10); the text says the layer 6 and interneuron balance "just slightly" raises layer 4 activity without LGN input (p. 15) (`papers/1.12.298.md §3, §6, §10`). Lamina's ETA_PLUS 2.1 and ETA_MINUS 1.5 are the 2001 values, not this operating point. The 2001 print does not fix the net sign of the 6-to-4 path, because that depends on W+ and W-, which the print does not give (`papers/1.12.354.md §10`). Only the 2004 print states a modulatory operating point. The 2004 print also puts the layer 6 input in driving form inside the shunting bracket (eq 4), so the operating point sets the balance of the path, not its form.

### 8.3 Not built

The following are in the held papers for S02 and are not in lamina. Each is named so that a level-3 decision can refer to it.

Non-laminar stages of the 1985 BCS: the oriented mask A1 to A4 with left and right rectangles, the perpendicular dipole competition A5 to A11 (1.12.360 numbering; 1.12.339 repeats the stages as A1 to A28, `papers/1.12.339.md §3`), and the end-cut stage of Section 13 and Fig 17. The 1985 text gives no end-cut equation: the end cut is the output of competition II on the perpendicular orientation (Sec. 20C), and the dipole (A8 to A11) has no transmitter gate (`papers/1.12.360.md §3, §9`). Ross et al. 2000 has no end-cut stage (round-1 part 1 §2).

Layer 2/3 equations of Ross et al. 2000: disynaptic inhibition D (eqs 23, 24), the short- and long-range sums h^s and h^l (eqs 20 to 22), and the layer 6 multiplicative LGN term (eqs 10 to 13). The table constants A = 2000, B = 0.5, C = 1.0, alpha = 1e-7, T = 1e-5, g = 2.0, CL = 10, Cw = 2.0 are not in lamina (`papers/1.12.440.md §4`). The round-2 check found no match in `laminart/` or `fillingin/`.

The learning laws of Grossberg and Williamson 2001 (eqs 29 to 40). Lamina's kernels are fixed data (section 4.3).

A polarity-pooled BCS output as a signal of its own. The 2001 circuit has F(z) from layer 2/3 and the complex cells C. The round-1 report's first build proposes this output (round-1 part 2 §9).

Border ownership and the V2 side signal: Zhaoping 2005 (1.12.572, eqs 1 to 4, not built) and the surface-contour off-surround of Grossberg 2016 (1.12.524, no equations). The binocular boundary (1.12.337 §21, deferred to 1.12.364).

The relay of Gove et al. 1995 (eqs 8 to 13, endstopped E and M feedback, the W threshold 0.16) (`papers/1.12.472.md §3`).

A batch dimension on the boundary and on the FCS path. `LaminartCircuit` takes a batch; the filling-in path does not (round-1 part 2 §9, cortical-stack README gap 4).

## 9. Corrections and inconsistencies

### 9.1 Printed errors and readings in the papers

Raizada and Grossberg 2001: eq 3 prints (q - i)^2 for the second term; it means (q - j)^2 (`papers/1.12.354.md §3 eq 3`; `docs/research/laminart-analysis.md` line 43). Eq 7 says G is "defined by equation (4)" and sums over pqk with x_ijk; the Gaussian is eq 3 and the index is x_pqk (`papers/1.12.354.md §3 eq 7, §9`). Eq 22 does not match the text: the text says the V2 layer 6 equations are "identical to those just given for V1" except the V2 to V1 term (p. 24), and eq 22 replaces the alpha C term with V12(6) F(z_V1) and has no V21 term. The analysis note (`docs/research/laminart-analysis.md` lines 57 to 58) records only the V21 omission (`papers/1.12.354.md §9`). Eq 21 prints the T- sum without a sum sign. Eq 10 says K = 2 is "vertical and horizontal" (p. 22) and has 2K = 4 angles; the convention is inferred from the formula. The T matrix subscript convention is not stated in the text; eq 20's index settles it (section 4.1).

Grossberg and Raizada 2000: eq 8 prints x_ijk under a sum over pq (the sum should be over the source x_pqk) (`papers/1.12.422.md §9`). The A.9 table prints T-11 twice, as 0.2719 and 0.0388; the pattern makes 0.0388 the value of T-12 (`papers/1.12.422.md §9`). The text layer drops the factor f on F(z^V2) in eq 22; the render shows it (`papers/1.12.422.md §9`).

Ross et al. 2000: eq 10 prints V^R+ with no constant before the layer 6 sum, though the text describes a multiplicative amplification (p. 579) and eq 12 prints a 1 (`papers/1.12.440.md §9`). The short-range bipole value when all three neighbours are active is 2.0 at p. 582 and about 1.0 at p. 582 lines 1244 to 1246; the cancellation argument uses 2.0 (`papers/1.12.440.md §9`). Eqs 21 and 22 index Z with 20m/CL, 20n/Cw and 2m/CL, 2n/Cw, which with Table 4 gives non-integer lattice indices whose mapping is not printed (`papers/1.12.440.md §9`).

Grossberg and Williamson 2001: Table 1 (journal p. 38) numbers the learning equations differently from the appendix (`papers/1.12.304.md §9`). Eq 26 writes T+ with two orientation indices and eq 35 with four; the text says the weights have two spatial indices (p. 57). The catalog year field reads 2000 in the extract header and bib_year 2001 in its §9; the printed year is 2001 (`papers/1.12.304.md` header, §9).

Bhatt et al. 2007: eq A.38 prints 1/(98 sqrt(2 pi) sigma_D); the 98 is not a Gaussian normaliser (`papers/1.12.359.md §9` item 4). Eq A.31 prints P_pkijs where A.32 defines P_pqijs (item 5). The fit set of the OBTS model overlaps its test set: the text says parameters were tuned on Dhwithin 5, 15, 25 and fit judged on 10, 20, 30, but Fig 8 reports 5, 10 and 15 (`papers/1.12.359.md §9` item 1). Fig 9 gives 96.3 percent where the text gives 97.6 for the same image (item 3). The OBTS run uses an untrained dART network, so the match of A.13 is not tested by it (item 8).

Grossberg and Mingolla 1985a: the text layer drops overbars and sub-indices. The render shows A12 summing over m not equal to k, while A13 and A16 follow from A14's sum over all m (`papers/1.12.360.md §3, §9`). Zhaoping 2005: eqs 3 and 4 print pi/3.1, probably a misprint for pi/3, and the text gives f1(d) = f2(d) = 0 at d = 0, where both forms equal 1 (`papers/1.12.572.md §9`).

### 9.2 Round-1 report

Round-1 part 1 §3 gives the retina equation of Ross et al. 2000 as V = [(R - C I)/(A + E)]+. The print is V = [(BE - CI)/(A + E + I)]+ (`papers/1.12.440.md §3 eq 3`, p. 578). Round-1 part 2 §12 lists 1.12.572 by its catalog title with authors and year unchecked; the paper is Zhaoping 2005 (`papers/1.12.572.md` header). Round-1 part 1 §5 says the learning laws are in 1.12.304 and were "not read whole"; the extract now transcribes eqs 3 to 40 (section 4 of this document does not use them except for lineage).

### 9.3 Extracts

The 1.12.422 extract §11 reports four lamina constants that do not match its print: V21 1.0, DELTA_Z 0.0125, LAMBDA 1.5 and V12_4 5. The lamina values match Raizada and Grossberg 2001 (1.12.354), which the code cites. These are paper-to-paper differences, not code defects.

The 1.12.304 extract §11 says "no constant in lamina matches this paper's printed values". Seven constants in lamina's table (ALPHA 0.5, PHI 2, C1 1.5, C2 0.075, SIGMA1 1.0, SIGMA2 0.5, GAMMA 10) equal the values printed at `papers/1.12.304.md §4` (p. 56), so the statement is wrong for seven. Section 5.1's GW2001 column has eight agreeing entries; the eighth is delta_C 0.25, which lamina does not list in section 8.1.

The 1.12.440 extract §11 reports lambda and mu as matching RGM eq 26 and the radial profile as taken from Raizada and Grossberg Fig 8. That is the reading in section 8.1, and the extract's statement stands.

### 9.4 Code comments

`LaminartFrontEnd.java:42`, `:43`, `:46` say C1, C2 and gamma are "page inferred; not read on the image". The extract read the render: C1 = 1.5 and C2 = 0.075 are on p. 21, gamma = 10 on p. 22 (`papers/1.12.354.md §4`). Cite the printed pages.

`LaminartCircuit.java:72` to `:75` cite "eq 20 p. 26" and "eq 21 p. 26" for the T matrices. The printed values are on p. 27 (`papers/1.12.354.md §4`). `LaminartCircuit.java:64` cites "eq 20 p. 26" for the V2 scale 0.625; it is on p. 27 in the text under the T table.

`LaminartCircuit.java:69` to `:70` cite "Fig 4 p. 26" for the attention Gaussian's form exp(-d^2/(2 sd^2)). Raizada and Grossberg print the SD (1.5) and the peaks, not the form (`papers/1.12.354.md §4`, unprinted list). The comment should say the form is engineered.

`LaminartOrientations.java` header and `bipoleWeight` javadoc describe H at K = 12 and the RGM angular factor. They do state that the K = 2 H is same-orientation only (`LaminartOrientations.java:176`, `:235`; `LaminartCircuit.java:297`); the K = 12 comment is at `LaminartCircuit.java:308`.

### 9.5 Catalog

1.12.304: the extract header reads the catalog year as 2000; its §9 reads bib_year 2001; the printed year is 2001 (Cerebral Cortex 11(1), DOI 10.1093/cercor/11.1.37). Check which field is wrong.

1.12.422: the catalog author field is empty. The authors are Grossberg and Raizada (`papers/1.12.422.md` header).

1.12.572: the catalog file_path does not exist on disk. The PDF was found in the DEVONthink PDF folder by name. The paper is Zhaoping 2005 (Neuron 47, pp. 143 to 153), not a Grossberg paper; the catalog author field needs checking against it.

1.12.461 resolves to 1.12.500 (Raizada and Grossberg 2003, a merged alias). 1.12.500's file is the 2001 technical report TR-2001-12, while its catalog record gives 2003 (round-2 notes); 1.12.528 is a second copy of that report. 1.12.344 is not a duplicate of 1.12.500: its file is Grossberg 2007, "Towards a unified theory of neocortex: Laminar cortical circuits for vision and cognition" (TR-2006-008, a later revision of 1.12.414), and its catalog title, authors, year and DOI wrongly name Raizada and Grossberg 2003 (`papers/1.12.344.md` header). The 2003 Cerebral Cortex article is not held under any tumbler.

1.12.524 carries no equations. 1.12.572 carries eqs 1 to 4 and the constants of pp. 151 to 152. Neither feeds a lamina constant.

## 10. Open items

Extracts used. Sixteen were read whole: the fifteen S02 tumblers 1.12.354, 1.12.440, 1.12.359, 1.12.422, 1.12.304, 1.12.360, 1.12.472, 1.12.301, 1.12.339, 1.12.337, 1.12.491, 1.12.334, 1.12.493, 1.12.524 and 1.12.572, and 1.12.298 (Yazdanbakhsh and Grossberg 2004), which sets the 6-to-4 operating point in section 8.2.

The unsettled items and the paper that would settle each:

H at K = 2 across orientations. Settled for the excitatory H (specification O10). The print's eq 20 sums over the source orientation; the figures give same-orientation kernels only. The Grossberg and Williamson technical report that the 2001 paper cites for the kernels is held and extracted (1.12.459; RG01 cites its March 2000 revision as Grossberg and Williamson 2000). Its learned H has cross terms, but the Fig 4 orientation bias reaches about 1.0 after eye opening, so the developed cross-orientation H is close to zero, which is lamina's K = 2 reading (`papers/1.12.459.md` §6, §10). The evidence is a ratio read from a plot; no cross-orientation kernel value is printed (Fig 14 shows vertical-to-vertical kernels only, p. 47). The report prints no cross-orientation inhibitory values, so the T+ and T- off-diagonals stay RG01's printed numbers.

Whether eqs 22 and 23 are solved at equilibrium. The 2001 print does not say. A dynamic run of the V2 layers against an equilibrium run on one stimulus would test it; the paper's text is the only other source, and it is silent.

The attention Gaussian's formula and normalisation. Not printed in the 2001 paper. The 2000 paper gives only the peak and SD. Grossberg 2007 (1.12.344) says only that attention was "a Gaussian of activity fed back into layer 6" (Fig 3 caption, p. 10), which confirms the target layer and not the form (`papers/1.12.344.md` §4, §10). The Raizada and Grossberg 2003 article would settle it and is not held (specification O11).

The W+, W- and H values. Figs 7 and 8 are images, digitised here to 17 by 17 with a colormap error of d/2. A raw data source would replace the digitised kernels; none is held.

The K = 12 parameters that are borrowed. ALONG_RATIO = 3 from ARTSCENE (Grossberg and Huang 2009), POOL_RADIUS = 2 from Li 1998 A.6, the omega values and A_m from Bhatt et al. 2007 (fitted in dARTEX, so the transfer to the twelve-orientation circuit is untested), and the RGM radial replacement. None of the sources for ALONG_RATIO and POOL_RADIUS is held; Grossberg and Huang 2009 and Li 1998 would settle their values.

The non-laminar BCS parameters. The 1985 paper prints none beyond beta = 0 (p. 169); the end-cut stage's constants are unprinted, so a build that needs end cutting must calibrate it. The RGM 2000 Table 4 gives the layer 2/3 constants but no non-laminar stage.

Time step and stop rule. Raizada and Grossberg 2001 prints no time step, integrator or stop rule. Lamina uses dt = 0.1 and a per-step rate tolerance of 1e-5 (`LaminartCore5Cg4.java:39`, `:42`), both engineered. A build that needs the printed dynamics must take them from a simulation protocol the paper does not contain.
