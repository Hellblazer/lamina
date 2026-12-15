# P2. Projections and interfaces across the stack

Level 3 part. Built from sections 3 and 6 of the sixteen subsystem documents S01 to S16, section 4 of each where a projection's term form is printed, section 8 of each for lamina status, the design of record `docs/research/cortical-stack/README.md` (DoR) sections 2.3, 3 and 4, and P1 (`spec-parts/P1-canonical-module.md`) for layer names. No paper extract was opened in the first pass. The repair round of 2026-12-15 opened the extracts that KG01, OS13, WM01, H09, H23 and section 5 items 4, 5, 7 and 11 now cite. Where a subsystem document cites a paper, the paper locator is carried through, for example (S14 sec 4.1; 1.12.354 eq 17). The paper tumbler is the one in `papers/`.

Status words follow P1. A law is printed when its equation and constants are in a held paper, printed-in-form when the equation is printed and a constant is not, and unprinted when only prose or a figure gives it. Lamina's status is built-at-print, built-with-departures (the departure is named), or not built.

Abbreviations, at first use: ART (adaptive resonance theory), BCS and FCS (boundary and feature contour systems), FIDO (filling-in with diffusion, the surface stage of Fang and Grossberg 2009, 1.12.437), STM, MTM and LTM (short-, medium- and long-term memory), LGN (lateral geniculate nucleus), TRN (thalamic reticular nucleus), CT, IT and PT (corticothalamic, intratelencephalic and pyramidal-tract cells), ACh (acetylcholine), AHP (afterhyperpolarization), DOOG (difference of offset Gaussians), RG01 (Raizada and Grossberg 2001, 1.12.354, the LAMINART reference), YG04 (Yazdanbakhsh and Grossberg 2004, 1.12.298), HG04 (Hong and Grossberg 2004, 1.12.306), GR95 (Gove, Grossberg and Mingolla 1995, 1.12.472), GT88 (Grossberg and Todorovic 1988, 1.12.469), SMART (the spiking laminar model of 1.12.348), LP (LIST PARSE, 1.12.398), KG14 (the chunk field of 1.12.330), cARTWORD (1.12.302), VITE (vector integration to endpoint), DIRECT and AVITEWRITE (1.89.2 and 1.12.319), START and nSTART (1.12.349 and 1.12.381), TELOS and lisTELOS (1.12.388 and 1.12.404), BBG (the striosome dopamine timing model of 1.12.412, as S11 names it), MOTIVATOR and CogEM (1.12.395 and 1.12.379).

Term forms are one of: additive (a driving term summed into a bracket), shunting excitatory and shunting inhibitory (the two halves of -decay x + (ceiling - x) P - (x + floor) Q, which is `Kernels.shuntRate`), multiplicative gate (a signal times a gate), and learned adaptive weight (instar or outstar). Signs are excitatory, inhibitory, modulatory (a gain or a bias that does not fire the target alone), or gating (a switch that enables or resets a learning or read-out path).

Kernel widths are the printed ones. Where a width is not printed the cell says so.

## 1. Within-module laminar pathways

These are the projections inside one canonical module (P1). Layer names follow P1. The LAMINART rows are the V1 and V2 path of RG01. The cARTWORD, LIST PARSE and KG14 rows are the list and speech modules. The SMART rows are the thalamocortical loop of S14.

| ID | Source (layer, area) | Target (layer, area) | Sign | Term form | Kernel and widths | Paper, equation | Lamina status |
|---|---|---|---|---|---|---|---|
| Lm01 | layer 6 x, V1 | layer 4 y, V1 | excitatory on-centre, inside the bracket | additive, eta+ x, ungated | none (point) | RG01 eq 17, 18, p. 24 (S14 sec 4.1) | built-at-print, `LaminartCircuit.java:232` (eta+ 2.1, Options.PRINT). Sign not fixed by print: see section 5, item 1 |
| Lm02 | layer 6 x, V1 | layer 4 interneuron m, V1 | excitatory | additive, eta- x | none | RG01 eq 19, p. 24 (S14 sec 4.1) | built-at-print, `LaminartCircuit.java:264-265` (eta- 1.5) |
| Lm03 | layer 4 interneuron m | layer 4 y, V1 | inhibitory off-surround | Hill, f(sum W+ m), mu 2, nu 1.1, n 6 | W+ printed only as Fig 7; digitised 13 by 13 | RG01 eq 16, 17, p. 23 (S02 sec 4.3) | built-with-departures: kernels digitised from figures, rotation of the cross-orientation kernel taken from the Fig 7 caption; `LaminartCore5Cg4` scales W+ by 0.5254 (S02 sec 8.2) |
| Lm04 | layer 4 y, V1 | layer 2/3 z, V1 | excitatory | additive, lambda [y]+ | none | RG01 eq 20, p. 25 (S02 sec 4.1) | built-at-print, `LaminartCircuit.java:268` (lambda 1.5) |
| Lm05 | layer 2/3 z, V1 (collinear) | layer 2/3 z, V1 | excitatory | additive, H F(z), bipole | H digitised 17 by 17 (V1), 21 by 21 (V2); printed only as Fig 8 | RG01 eq 20, Fig 8 (S02 sec 3, 4.3) | built-with-departures: same-orientation H only at K = 2 (`LaminartCircuit.java:307-309`), cross-orientation zeroed; S02 sec 8.2 |
| Lm06 | layer 2/3 interneuron s, V1 | layer 2/3 z, V1 | inhibitory | shunting inhibitory, T- s summed | T- entries printed as values: 0.2719, 0.0388, 0.0428, 0.2506 (RG01 p. 27) | RG01 eq 20, 21, p. 25 (S02 sec 5.1, sec 6) | built-at-print, `LaminartCircuit.java:273` (delta_s 2.5) |
| Lm07 | layer 2/3 z, V1 | layer 2/3 s, V1 | excitatory | additive, H F(z) | as Lm05 | RG01 eq 21, p. 25 (S02 sec 3) | built-at-print |
| Lm08 | layer 2/3 z, V1 (folded feedback F(z)) | layer 6 x, V1 | excitatory | additive, phi F(z), phi 2 | none | RG01 eq 14, 15, p. 23 (S02 sec 3, sec 6) | built-at-print, EquilibriumLayer `LaminartCircuit.java:276` |
| Lm09 | V2 layer 6 x (V2) | layer 6 x, V1 | excitatory, modulatory feedback | additive, V21 x (V2) | none | RG01 eq 14, p. 23 (S02 sec 6) | built-at-print, V21 = 1 |
| Lm10 | layer 2/3 z, V1 | layer 6 x, V2 (via V12(6)) and layer 4 y, V2 (via V12(4)) | excitatory | additive, V12(6) F(z) = 1 and V12(4) F(z) = 5 | none | RG01 eq 22, 23, p. 25 (S02 sec 4.1, sec 6) | built-at-print (eq 22 as printed, no alpha C term, `LaminartCircuit.java:243` and `:246`; eq 23 at `:245` and `:247`); RG01 text claims eq 22 is identical to V1, which the print contradicts (S02 sec 9.1) |
| Lm11 | attention (Gaussian input, not a layer) | layer 6 x, V1 | excitatory | additive, coefficient 1 | SD 1.5 printed (RG01 p. 26); form not printed | RG01 eq 14, p. 23; p. 26 (S02 sec 6, sec 8.1) | built-with-departures: unnormalised Gaussian exp(-d^2 / 2 sd^2) chosen, `ATT_TWO_VAR` engineered; `LaminartCircuit.java:376-386` |
| Lm12 | attention | layer 2/3 z (coefficient 3) and layer 2/3 s (coefficient 0.5), V1; layer 6, V2 | excitatory and inhibitory | additive | as Lm11 | RG01 eq 20, 21, 22, p. 25 (S02 sec 6) | built-at-print for the coefficients (A_EXCIT 3, A_INHIB 0.5) |
| Lm13 | layer 6 x, V1 | LGN relay v+, v-, V1 loop (gain A on-centre, B off-surround) | A excitatory, B inhibitory | multiplicative gain A = C1 sum x on [u]+ (1 + A); additive B = C2 sum G x | Gaussian G, sigma1 = 1, cut at 4 (engineered cut) | RG01 eq 4 to 7, p. 20 to 21 (S01 sec 6; S14 sec 6) | built-at-print: C1 1.5, C2 0.075, delta_v 1.25; cut at 4 engineered (`LaminartFrontEnd.java:38-39`) |
| Lm14 | layer 4 y, V2 | layer 2/3 z, V2 | excitatory | additive, drive from V2 layer 4 with V12(4) F(z) of V1 | V2 bipole H digitised 21 by 21 | RG01 eq 23, p. 25 (S02 sec 3, sec 4.3) | built-with-departures: V2 kernel digitised (S02 sec 4.3) |
| Cw01 | layer 6 F, cARTWORD lower area | layer 4 E | excitatory | additive, e F Z^FE with habituative gate Z^FE (on-centre), minus e sum (I_k + F_k) (off-surround) | none | cARTWORD eq 8 and eq 9, p. 453 (S14 sec 4.1) | built-at-print, `CartwordCircuit.java:110-113` |
| Cw02 | layer 4 E | layer 2/3 C^I | excitatory | gated, 2e E Z^EI | none | 1.12.302 sec 2 (S09 sec 3.2) | built, `CartwordCircuit.java` (Layer23, lines 117, 145) |
| Cw03 | layer 2/3 C^I | layer 6 Y and layer 4 X | excitatory | gated, Z^IY and Z^IX | none | 1.12.302 sec 2 (S09 sec 3.2) | built, `CartwordCircuit.java` |
| Cw04 | layer 2/3 list chunk C^L | layer 6 Y | excitatory, feedback | gated, eta H(Y) f2(C) M, the list read-out | none | cARTWORD eq 13 (S09 sec 3.2, sec 4.9) | built-with-departures: learning off, weights set by hand (S09 sec 3.2; DoR sec 3) |
| LP01 | layer 4 X | layer 2/3 chunk C_j | excitatory, learned | instar, a1 f2(C_j)[(1 - W) d1 X_i - h1 W sum X_k], a1 = d1 = 1, h1 = 2 | none | LP eq 6, p. 97 (S08 sec 4.2) | built-with-departures: f2 rectified, singularity moved to C = -1e-5 (S08 sec 8, `listparse/ListParseKitCircuit.java:170-171`) |
| LP02 | layer 2/3 chunk C_j | layer 6 Y | excitatory, read-out | outstar, a2 f2(C_j)[Y_i - M_ji], a2 = 1 | none | LP eq 8, p. 98 (S08 sec 4.2) | built-with-departures: the gate is f2 on the rectified [C]+, the same gate the instar uses (`listparse/ListParseKitCircuit.java:170-171, 175`; eq 7 as printed is singular below 0, S08 sec 8) |
| LP03 | layer 6 Y | layer 4 X | excitatory | additive, e[Y]+ | none | LP eq 2, p. 96 (S14 sec 4.1) | built-at-print, `ListParseKitCircuit.java:114-127` (e 0.05 human, 0.2 monkey) |
| LP04 | layer 4 X | layer 2/3 C_j | excitatory | additive, 20/(10 + J) sum [X_i]+ W_ij | none | LP eq 5, p. 97 (S14 sec 4.4) | built-at-print, `ListParseKitCircuit.java:141-149` |
| LP05 | chunk C_k | chunk C_j | inhibitory (masking) | shunting inhibitory, 2[1 + C_j] sum f1(C_k) K(1 + K^J) / sum K(1 + K^J) | kernel K over all other chunks | LP eq 5, p. 97 (S08 sec 4.2) | built-with-departures: f1 rectified (`ListParseParams.java:61`) |
| LP06 | chunk C_j, top-down sum f1(C_j) M_ji | layer 6 Y | excitatory, additive in the print | additive | none | LP eq 3, p. 96 (S08 sec 4.2, sec 8) | built with the term switched off: `topDown` false in `published()` (`ListParseParams.java:16, 58-61`). Open (S08 sec 10) |
| KG01 | item activity x_i (the paper's working-memory layer 1, run on the `Layer4` kernel; 1.12.330 extract lines 16-17, 94) | chunk c_j | excitatory | gated bottom-up sum, D abs(J) f(c_j) self term | none | KG14 eq 6, 7, p. 10 (S09 sec 3.1, sec 8) | built-with-departures: self term gated by Z is a departure (`Kg14Circuit.java:75-76`); gates off by default |
| KG02 | chunk c_k (outside J) | chunk c_j | inhibitory | normalised off-surround, weight 1 | all other items | KG14 eq 6 (S09 sec 8, javadoc lines 60-65) | built-with-departures: the print leaves the excluded index free (S09 sec 10) |
| SM01 | LGN core | layer 4 | excitatory | driving, dual-exponential synapse | none | 1.12.348 sec 2.1 (S14 sec 6) | not built (SMART has no class) |
| SM02 | LGN core | layer 6I | excitatory | driving collateral | none | 1.12.348 Table 2, p. 8 | not built |
| SM03 | layer 6I | layer 4 | excitatory on-centre with L4 interneuron off-surround | habituative synapse, eq 3 time course and eq 7 transmitter | none | 1.12.348 Table 2, p. 8; eq 3, 7 | not built. Table 2 labels it modulatory |
| SM04 | layer 6I | layer 4 interneurons | excitatory | off-surround | none | 1.12.348 Table 2 (S14 sec 3.1) | not built |
| SM05 | layer 2/3 | layers 5 and 6II | excitatory | driving | none | 1.12.348 Table 2, p. 8 | not built |
| SM06 | layer 5 | pulvinar, layer 6I, layer 6II | excitatory | driving | none | 1.12.348 Table 2, Fig 3a | not built (no layer 5 population) |
| SM07 | layer 6II | relay cells (LGN core) | excitatory | modulatory | not printed as a rate | 1.12.348 Table 2, p. 8 | not built |
| SM08 | layer 6II | TRN | excitatory | driving | none | 1.12.348 Table 2, p. 8 | not built. The TRN has no equation (S14 sec 3.1) |
| SM09 | TRN | specific thalamus | inhibitory | off-surround | none | 1.12.348 sec 1.3.1 | not built |
| SM10 | TRN | nonspecific thalamus | inhibitory | additive | none | 1.12.348 Table 2 | not built |
| SM11 | nonspecific thalamus | layer 1 apical of layer 5 | excitatory | modulatory; arousal burst | about 50 ms (sec 2.5) | 1.12.348 Table 2, sec 2.5; 1.12.320 p. 18 | not built |
| SM12 | layer 5 burst | layer 6I, then layer 4 | excitatory then inhibitory | reset | not printed as a rate | 1.12.348 sec 2.6, p. 21 | not built |
| SM13 | nucleus basalis ACh | layer 5 AHP | modulatory | gate, g* = 1 - p/(tau_f - tau_r) (exp(-t/tau_f) - exp(-t/tau_r)); tau_r 5, tau_f 6 ms | none | 1.12.348 eq 28, p. 30 (S14 sec 3.1) | not built. Used only in Figs 12 and 19; normaliser p not given |
| SM14 | SMART cells, all layers | SMART cells | excitatory and inhibitory | spiking: membrane, gates, learning (eqs 1 to 27) | none | 1.12.348 eq 1 to 27 (S14 sec 4.9) | not built |
| SM15 | layer 6 (CT) | specific thalamus | excitatory | modulatory synapse | not given | 1.12.542 sec 2, sec 10 (c) (S14 sec 6) | not built. Printed in words only |

Layer 1 has no population in any held model with an equation (S14 sec 3.1). Layer 3B exists only in the binocular models (S04 sec 3.1), and layer 3B interneurons and the binocular obligate cell are in Fang 2009 eqs 21 to 23 (S04 sec 3.1). Both are not built.

## 2. Boundary projections

### 2.1 S01 to S02 and S03

| ID | Source | Target | Sign | Term form | Kernel and widths | Paper, equation | Lamina status |
|---|---|---|---|---|---|---|---|
| B01 | S01 LGN ON and OFF relay (RG01 v+, v-) | S02 V1 simple cells R, L | excitatory | driving, rectified | DOOG with sigma2 = 0.5 and offset delta = sigma2 / 2 (eq 10 of the same kernel family; S02 sec 4.1 gives it for simple cells [inferred]) | RG01 eq 8, 9, p. 22 (S02 sec 3, sec 4.1) | built-with-departures: `LaminartFrontEnd`, SIGMA2 0.5 matches eq 10 (S02 sec 8.1) |
| B02 | S01 retina u+, u- (RG01) | S01 LGN v+, v- | excitatory and inhibitory | additive, [u]+ into eq 4 | Gaussian sigma1 = 1 | RG01 eq 1 to 5, p. 20 to 21 | built-at-print (G cut at radius 4 is engineered) |
| B03 | S01 layer 6 gain A, B (RG01) | S01 LGN | modulatory | gain | as Lm13 | RG01 eq 6, 7 (S01 sec 6) | built-at-print |
| B04 | S01 Gove relay: endstopped feedback E and LGN interneuron M | S01 relay r+, r- | excitatory (E) and inhibitory (M) | threshold T(sum w - W), W = 0.16 | sigma_c 0.58, sigma_s 2.90 (retina); relay C 100, sigma_c 1.0; S 10, sigma_s 3.0 (S01 sec 5.2) | GR95 eq 8 to 11, p. 1047 to 1048 (S01 sec 4.3, sec 6) | not built (S01 sec 8) |
| B05 | S01 Gove retina x+, x- | S03 FIDO input X | excitatory | driving | as B04 | GR95 eq 51, 55, 56, p. 1052 (S01 sec 6) | not built (S03 sec 8) |
| B06 | S01 HG04 pool M (A18) | S03 anchoring cell A | excitatory | additive, rectified, [w_s (X^s + b_S) + w_m (X^m + b_M) + w_l L]+ | Gaussian width alpha 3 (small scale) and 14 (medium scale) in A12 and A13 (S01 sec 5.1, the HG04 column; the 1.12.383 column gives centre alpha 0.2 and surround beta 3 and 14); w_s, w_m, w_l = 0.2, 0.2, 0.6; b_S, b_M = 0.001 | HG04 A18, p. 803 (S01 sec 4.2; S03 sec 6) | built-at-print: `LightnessFrontEnd` lines 93-94, 122-123 (S03 sec 8). The rectifier is present; the S03 extract note that it is absent is wrong (S03 sec 9.2) |
| B07 | S01 luminance L = S | S03 filling-in input M | excitatory | driving | none | 1.12.383 A24, A38 (S01 sec 6) | not built (1.12.383 A38 to A44 are not built, S03 sec 8) |
| B08 | S01 level 2 X (GT88) | S02 level 3 oriented cells and S03 syncytium | excitatory | rectified shunt | log2 power-law kernels, not Gaussian, alpha 0.25 (centre) and beta 2 (surround) in 2-D; read from the figure of GT88 (S01 sec 5.1) | GT88 A4, A5, A10, A22, p. 276 (S01 sec 6) | not built as one circuit (S01 sec 8) |
| B09 | S01 monocular preprocessing MP | S02 BCS simple cells and S03 FCS | excitatory | driving | none | 1.12.487 Fig 11, p. 64 to 65 (S01 sec 6) | not checked against lamina in S01 sec 8 |

S01 sends no signal to S04 or S05. Its layer 6 term in B03 is the only feedback into S01 (S01 sec 3, last paragraph).

### 2.2 S02 and S03

| ID | Source | Target | Sign | Term form | Kernel and widths | Paper, equation | Lamina status |
|---|---|---|---|---|---|---|---|
| BS01 | S02 V2 bipole layer 2/3, boundary Y summed over orientation | S03 boundary gate r on each link | inhibitory on diffusion (r falls as Y rises) | gating, r = mu / (1 + nu (above + below)), mu 1000, nu 10000 | half-offset points of eq 7 (off-canvas point takes the other of the pair, engineered) | FIDO eq 6, 7, p. 23 (S03 sec 4.3, sec 6) | built-with-departures: `fillingin/BoundaryGate.java`, constants match eq 6 (`FillingInParams.java:25-26`); Y from `LaminartBoundary`, gains 10 and 5.6 engineered (S02 sec 8.1; S03 sec 8) |
| BS02 | S03 V1 blob FIDO F1 (eq 31) | S02 V1 layer 2/3 | excitatory, only where boundary input exists | modulatory, one loop per equilibrium | none | FIDO eq 24, 25, p. 26 to 28 (S03 sec 6) | not built as a feedback path. `LaminartBoundary` is one-way (S03 sec 8 lists no S03-to-S02 class) [inferred] |
| BS03 | S02 BCS FIG and FIB | S03 syncytia | inhibitory | gating on diffusion | not printed | 1.12.364 sec 7; 1.12.337 sec 7 (S03 sec 6) | not built |
| BS04 | S03 gain Psi, reset H | S03 anchoring cell A | multiplicative (Psi), inhibitory (H) | gain and reset; tau_Psi = 0.01 | none | HG04 A19 to A21, p. 803 (S03 sec 3, sec 6) | built-at-print with threshold line 72 and page tags wrong (S03 sec 8) |
| BS05 | S15 habituative gate | S03 flash output | multiplicative and subtractive | gating | flash-locked | 1.12.577 eq 9, p. 13 (S03 sec 6) | not built |
| BS06 | S03 surface FIDO (monocular) | S02 V2 layer 4 and bipole | inhibitory (pruning) | modulatory, p at farther depths | none | 1.12.353 eq 19, 20, 35 to 39 (S03 sec 6) | not built |

RG01 prints no signal from S02 to S03 and none from S03 to S02 (S02 sec 6, last paragraphs). The BS01 gate is therefore a 2009 FIDO print, not a 2001 LAMINART print. S02 sec 6 says the 1985 model gates diffusion by the boundary, and it says RG01 prints no gate. S03 sec 4.3 takes the gate from FG09 eq 6 and 7. The two documents differ on the source of the gate, and the FG09 form is the one carried here [inferred from S03 sec 4.3].

### 2.3 S02 and S03 to S04 (depth planes), and inside S04

| ID | Source | Target | Sign | Term form | Kernel and widths | Paper, equation | Lamina status |
|---|---|---|---|---|---|---|---|
| D01 | S02 V1 layer 2/3 complex cells C | S04 V2 layer 4 J, through Gamma | excitatory | driving, interblob input | Gamma lambda 0.21 (eq 33) | FG09 eq 24, 25, 33 (S04 sec 6) | not built (S04 sec 8.1: no depth index) |
| D02 | S04 V1 blob FIDO (monocular) | S02 at its own depth | excitatory | modulatory | none | FG09 eq 24, 25, 32, 33 (S04 sec 6) | not built |
| D03 | S04 V1 layer 3B obligate cell B^B (both monocular inputs at i + e and i - e) | S04 V1 layer 2/3 complex cell | excitatory | driving, inhibited by Q | allelotropic shift e, units unprinted | FG09 eq 21, p. 25 (S04 sec 3.1, sec 8.2) | not built |
| D04 | S04 layer 3B interneurons Q^L, Q^R | B^B | inhibitory, reciprocal | shunting inhibitory | none | FG09 eq 22, 23, p. 26 (S04 sec 3.1) | not built |
| D05 | S04 V2 layer 2/3 bipole T (all depths) | S04 disparity filter Omega | inhibitory across depth | off-surround | kernel per depth pair, Table 2 (eta_2 50) | FG09 eq 43, Table 2 p. 31 (S04 sec 3.1, sec 5.1) | not built |
| D06 | S04 nearer depths | S04 farther depths: layer 4 subtraction | inhibitory | additive | f_3 = 3 | FG09 eq 32 (S04 sec 6) | not built |
| D07 | S04 nearer depths | S04 farther depths: pruning | inhibitory | depth-indexed, tau_1 3 | none | FG09 eq 52 (S04 sec 6, sec 8.2 item 10) | not built |
| D08 | S04 nearer depths | S04 farther depths: enrichment of boundary | excitatory | depth-indexed, tau_2 1 | none | FG09 eq 54 (S04 sec 6) | not built |
| D09 | S04 V4 visible surface Z^{B,on/off,4} | S03 and S06 | excitatory | rectified difference | none | FG09 eq 55, 56, p. 33 (S04 sec 6) | not built |
| D11 | S04 across-depth surface contour | S02 boundary at farther depths | inhibitory, falling with depth difference | off-surround, form unprinted | not printed | 1.12.408 sec 4.9 (pp. 74 to 76, Fig 44, 45); 1.12.524 sec 7 (no equation) (S04 sec 3.3, sec 6) | not built. No held paper prints the form (S04 sec 8.2 item 12) |
| D12 | S04 sLAMINART eq 22 multiplicative gain | S04 V2 layer 4 | excitatory, multiplicative | gain | none | 1.12.438 eq 22 (S04 sec 3.2) | not built (S04 sec 8.2 item 13 keeps it out of the base) |
| D13 | S06 shroud on an attended surface | S04 surface | excitatory, makes it nearer and darker | modulatory | not printed | 1.12.408 Fig 42c (p. 72), sec 4.10 (p. 78) (S04 sec 6) | not built |
| D14 | S03 surface contours, high curvature | S13 attention pointers | excitatory | driving | not printed | 1.12.408 Fig 44 (p. 75), sec 4.9 (p. 76) (S04 sec 6) | not built |
| D15 | S01 layer 6 Gaussian input A (attention) | S04 layer 6 | excitatory | modulatory | sigma unprinted | 1.12.353 eq 6 to 8 (S04 sec 6) | not built |

Depth-plane count, settled per model in S04 sec 2.1: two planes in 1.12.353, three in 1.12.437, five in 1.12.438, 1.12.436 and 1.12.387. The count changes the shape of every depth-indexed state, so D01 to D12 are defined per plane count.

### 2.4 S04 to S05

| ID | Source | Target | Sign | Term form | Kernel and widths | Paper, equation | Lamina status |
|---|---|---|---|---|---|---|---|
| DM01 | S02 V2 boundaries (Z over a radius-5 neighbourhood) | S05 depth ratio alpha, which sets the depth of z~ | gating | algorithmic ratio rule | radius 5 | 1.12.384 A43, p. 46 (S05 sec 3, sec 6) | not built. S04 sec 6 has no row for this join (H07) |
| DM02 | S05 depth scale | S04 depth | inhibitory across scale | gating | not printed | 1.12.384 A21 (C9 term), A43; 1.12.382 A17 (S05 sec 6) | not built |

### 2.5 S02, S03, S04 and S05 to S06 (object-scene), and back

| ID | Source | Target | Sign | Term form | Kernel and widths | Paper, equation | Lamina status |
|---|---|---|---|---|---|---|---|
| OS01 | S02 boundary B = L+ + L- (pARTSCAN) or B from Z and C (ARTSCAN) | S06 view stage | excitatory | driving | not printed | 1.12.501 eq 8 (pARTSCAN); 1.12.392 eq 13 (ARTSCAN) (S06 sec 6) | not built. The two papers define B differently (see section 3, H08) |
| OS02 | S03 filled-in surface S | S06 spatial attention and object shroud | excitatory | driving | not printed | 1.12.392 eq 15, 16, 20, 21; 1.12.499 eq 34 (S06 sec 6) | not built |
| OS03 | S06 surface contour C | S02 boundary | excitatory and inhibitory | modulatory | not printed | 1.12.392 eq 13, 14; 1.12.499 eq 21 to 23 (S06 sec 6) | not built |
| OS04 | S06 object shroud A^O | S03 surface (contrast gain L; habituated feedback y^S) | excitatory | modulatory, slow through the habituative gate | slow | 1.12.499 eq 27, 29 (S06 sec 6) | not built |
| OS05 | S04 binocular boundary B^b and binocular surface S^b (V4) | S06 shroud (3D ARTSCAN) | excitatory | driving | not printed | 1.12.527 eq 33, 41 (S06 sec 6) | not built |
| OS06 | S05 MT (middle temporal area)-like transient cell R, contrast-increment window Q | S06 spatial shroud (dARTSCAN) | excitatory | driving | window 30 steps | 1.12.499 eq 30 to 32, A.6 (S06 sec 6) | not built |
| OS07 | S06 spatial shroud A^S | S06 object shroud A^O, through O and y^A | excitatory | modulatory priming | time constant of eq 38 | 1.12.499 eq 35, 38 (S06 sec 6) | not built |
| OS08 | S07 resonance gate and mismatch reset | S06 category stage | inhibitory on the category; gating of learning | reset and gate | within a presentation | 1.12.392 eq 37, 38, 45; 1.12.501 eq 13, 18 (S06 sec 6) | partly built: `match/MatchReset` (ART form only, S07 sec 8). ARTSCAN laws not built |
| OS09 | S10 basal ganglia | S06 shroud inhibition T, T_C, W, W_C | inhibitory gain | modulatory | momentary to learned | 1.12.499 sec 4, eq 36, 42 (S06 sec 6) | not built |
| OS10 | S13 eye position and corollary discharge (ARTSCAN binary P_ij; 3D ARTSCAN target P, eq 66) | S06 gain fields G^R, G^S, G^C, G^A | excitatory | gain modulation, predictive | before the eyes move | 1.12.392 eq 20 to 24; 1.12.527 eq 28, 42, 48, 56, 66 (S06 sec 6) | not built |
| OS11 | S06 eye map E and surface-contour hotspots | S13 saccade target | excitatory | driving | 0.3 s per hotspot in simulations | 1.12.392 eq 33, 34; sec C7 p. 54 (S06 sec 6) | not built. The remapping is not implemented (1.12.499 sec 7.6) |
| OS12 | S06 V3A feature F and target P | S13 target choice | excitatory | driving | per saccade | 1.12.527 eq 64 to 66 (S06 sec 6) | not built |
| OS13 | S15 habituative gate form | S06 gates y^S, y^O, y^A (dARTSCAN) and y^A, y^C, y^F (3D ARTSCAN) | gating | habituative | printed time constants | 1.12.499 eq 29, 37, 38; 1.12.527 eq 61, 63, 65 (S06 sec 6) | not built as a shroud circuit; the kit form is built-with-departures: `Kernels.habituativeRate` hosts the gate form with saturation 1 where 3D ARTSCAN eqs 61 and 63 saturate at 1.5 (S06 sec 8.1, inferred there). No shroud circuit instantiates the gate |
| OS14 | S06 category layer | name categories N_i, through teaching signal T_i | excitatory | learning signal | per trial | 1.12.392 eq 43, 44 (S06 sec 6) | not built |
| OS15 | S06 category | scene label, weights W_jk | excitatory | readout | per image | 1.12.329 eq A9, A21, 28, 29 (S06 sec 6) | not built |
| OS16 | S10 OFC (orbitofrontal cortex) object-value cells O^L and O^M | S06 object categories | excitatory | modulatory, attention | persistent | 1.12.341 sec 6.5; 1.12.379 sec 2.8 (S10 sec 6) | not built |

### 2.6 S05 internal and S05 to S06, S07, S10, S12, S13

| ID | Source | Target | Sign | Term form | Kernel and widths | Paper, equation | Lamina status |
|---|---|---|---|---|---|---|---|
| MO01 | S01 ON and OFF boundaries (retina, LGN) | S05 transient cells x^p, I^p (V1 layer 4C-alpha) | excitatory | driving | none | 1.12.332 eq 10; 1.12.384 Level 1 p. 37 (S05 sec 6) | not built |
| MO02 | S05 MT directional cell m^ds | S05 MST (medial superior temporal area) winner T^ds and V1 | inhibitory | off-surround, recurrent | none | 1.12.332 eq 23; 1.12.384 A16 (S05 sec 6) | not built |
| MO03 | S05 MT to V1 feedback M^s | S02 V1 complex cells (layer 2/3, apical input in layer 1) | excitatory | modulatory | none | 1.12.384 A29, p. 43 (S05 sec 3, sec 6) | not built |
| MO04 | S05 bipole output z~ (S02) | S05 V1 complex cells | excitatory | modulatory, orientation-specific | not printed | 1.12.384 A28, p. 43 (S05 sec 6) | not built |
| MO05 | S02 V2 formotion selection: modulatory on-centre, off-surround on q (S05 sec 3 row for V2 to MT) | S05 MT input q | excitatory and inhibitory | modulatory | not printed in S05 sec 6; literal provenance per S05 sec 8 | 1.12.384 A14, A15, p. 40 (S05 sec 3, sec 6) | not built |
| MO06 | S06 attention spot | S05 MST attention gain O^ds | excitatory | multiplicative gain on M | attention spot | 1.12.384 A21, A22, p. 42 (S05 sec 6) | not built |
| MO07 | S05 MSTv pursuit command p | S13 oculomotor | output | driving | 1 ms per step (assumed) | 1.12.340 eq 1, pp. 7, 20 (S05 sec 6) | not built |
| MO08 | S13 efference copy of eye velocity | S05 MSTv and MSTd | signed (opposite in the two channels), modulatory | additive | one step | 1.12.340 eq 10, 11, pp. 23 to 24 (S05 sec 6) | not built |
| MO09 | S05 MSTd heading | S12 navigation | driving | driving | not printed | 1.12.285 p. 341, Fig 9.8 (S05 sec 6) | not built |
| MO10 | S13 eye command (corollary discharge for heading) | S05 MSTd heading | inhibitory, subtractive | driving | not printed | 1.12.285 pp. 340 to 341 (S05 sec 6) | not built |
| MO11 | goal and obstacle Gaussians | S12 steering inputs | excitatory and inverted | driving | not printed | 1.12.285 pp. 349 to 350 (S05 sec 6) | not built |
| MO12 | S05 MST pool S_d | S05 LIP (lateral intraparietal area) decision y_d | excitatory | driving | per step | 1.12.332 eq 30 (S05 sec 6) | not built |
| MO13 | S05 LIP decision | S13 saccade command at Gamma2 | output | command | Gamma2 = 70 (RT and FD 2002), 50 (FD 2001) | 1.12.332 p. 1370 to 1371 (S05 sec 6) | not built |
| MO14 | S13 FEF (frontal eye field) post-saccadic inhibition | S05 LIP | inhibitory | reset | on crossing Gamma2 | 1.12.332 eq 29, 34 (S05 sec 6) | not built |
| MO15 | S10 basal ganglia gate g_d to g_BG | S05 LIP self-excitation | gain | gating | RT at Gamma1 = 55; FD at fixation offset | 1.12.332 p. 1350 item 6; p. 1370 to 1371 (text only; S05 sec 3, sec 6) | not built. S13 sec 9 item 11 says eq 34 has no g_BG term; the gate is in text |
| MO16 | S07 ART matching on MST to MT | S05 MT | modulatory on-centre off-surround | modulatory, cycle not printed | not printed | 1.12.382 sec 4.4 (prediction, no equation); 1.12.376 p. 315 (S05 sec 6) | not built |
| MO17 | S14 layer 6 and layer 4 pathway | S05 MT | modulatory | predicted | not printed | 1.12.382 sec 2.5, 4.4 (predictions) (S05 sec 6) | not built |

### 2.7 S06 (object-scene) to S07 (matching) and S07 to S05, S06, S08, S09, S14

| ID | Source | Target | Sign | Term form | Kernel and widths | Paper, equation | Lamina status |
|---|---|---|---|---|---|---|---|
| MA01 | S08 or S09 item activity x_i | S07 match | excitatory | driving, normalised pattern | none | ART 1 eq 47, p. 82; KG14 eq 6 (S07 sec 6) | built: `MatchReset.matchOf`, fuzzy AND, L1-normalised (S07 sec 8) |
| MA02 | S06 winner template V_J (ART 2 eq 4) or W_iJ | S07 match | excitatory, read-only, gated | additive | none | ART 2 eq 4, p. 7; ART 1 eq 47 (S07 sec 6) | built as overlap only; ART 2 L2 forms not built (S07 sec 8) |
| MA03 | S07 winner chunk activity c_J | S07 gain H = h(c_J) | modulatory | gain | none | engineered (`MatchReset.java:264, 284`) (S07 sec 6) | engineered |
| MA04 | vigilance rho (external) | S07 orienting node | threshold | modulatory | none | ART 1 eq 3, p. 69; ARTPHONE eq 13 (S07 sec 6) | built, role only (`MatchParams`) |
| MA05 | S07 orienting node a | S07 reset gates R_j | excitatory charge, then inhibitory | reset | within trial | ARTPHONE eq 13, p. 497; `MatchReset.java:265` (S07 sec 6) | built with engineered time constant tauA |
| MA06 | S07 reset gate R_j | S09 chunk c_j, shunt (1 - dt iota R) | inhibitory | multiplicative reset | event | ARTPHONE eq 14, p. 497; KG14 eq 11, p. 12 (S07 sec 6) | built, `MatchReset.java:266` |
| MA07 | S07 match m | S06 learning gate | gating | learning signal | per step | Fuzzy ART eq 23, p. 766 (S07 sec 6) | built as form (S06 side) |
| MA08 | predictive error on the map field | vigilance rho_a (match tracking) | excitatory | threshold change | within trial | ARTMAP eq 39, 40, p. 584; Fuzzy ARTMAP eq 36, p. 704 (S07 sec 6) | not built |
| MA09 | map-field reset R | rho_a | excitatory | reset driven, gamma R r^c | within trial | ARTMAP eq 40, p. 584 (S07 sec 6) | not built |
| MA10 | teacher identity mu | identity match mu_J | excitatory | teacher signal | per trial | KG14 eq 11, p. 12 (S07 sec 6) | built-with-departures: `IdentityTags`, engineered (S07 sec 8) |
| MA11 | commitment k_J (S06 side) | match m_eff = (1 - k) + k m | modulatory | blend | per step | `Commitment.java:121-124` (S07 sec 6) | built, engineered |
| MA12 | nonspecific burst (S14) | layer 5 apical tufts | modulatory | reset | within trial | SMART Table 2, p. 8; sec 2.6, p. 21 (S07 sec 6) | not built |
| MA13 | ACh (S14, nucleus basalis) | layer 5 AHP gain | modulatory | gate, eq 28 | slow | SMART eq 28, p. 30 (S07 sec 6) | not built |
| MA14 | layer 6 x, V1 (attention enters layer 6 with coefficient 1) | layer 4 y, V1 | excitatory | additive, eta+ x | none | RG01 eq 14, 17, 18 (S07 sec 3, row H) | built (see Lm01). The path carries no reset |

### 2.8 S08 to S09, and S08 internal

| ID | Source | Target | Sign | Term form | Kernel and widths | Paper, equation | Lamina status |
|---|---|---|---|---|---|---|---|
| WM01 | S08 working memory x_i (item layer) | S09 chunk c_j, through the habituative item gate Z_i | excitatory | gated, additive | none | KG14 eq 6, 7, p. 10 (S09 sec 6) | built, `Kg14Circuit.java:208-212`. S08 names the kernel and S09 the paper's layer for one population (section 3, H09) |
| WM02 | S09 chunk field, list read-out eta H(Y) f2 M_ji | S08 item layer | excitatory | modulatory, top-down | none | cARTWORD eq 13, 1.12.302 (S09 sec 6) | not built as KG14 (KG14 prints no masking-to-working-memory signal, S09 sec 3.1). LP top-down term is off (LP06) |
| WM03 | S09 chunk u_j, gated by H(w_i) | S08 item activity w_i | excitatory | gating and top-down, ms | none | 1.12.389 eq A1 (S09 sec 6) | not built (ARTWORD not recommended, S09 sec 4.9) |
| WM04 | S09 chunk self-excitation D abs(J) f(c_j) and off-surround g(c_k) | S09 chunk c_j | excitatory and inhibitory | additive | none | KG14 eq 6 (S09 sec 6) | built (KG02 above) |
| WM05 | S07 reset R_j | S09 chunk input | inhibitory, multiplicative | reset | event | KG14 eq 11 (S09 sec 6) | built (MA06) |
| WM06 | S07 arousal a | S09 ARTPHONE list node u_j | inhibitory | reset | within chunk integration | 1.12.311 eq 12 to 14 (S09 sec 6) | not built (ARTPHONE absent) |
| WM07 | S07 orienting reset wave | S09 F2 | negative | reset | fast | 1.12.322 Fig 17 (no equation) (S09 sec 6) | not built |
| WM08 | S14 laminar sampling signal f(x^(3)) | S09 LTM traces | positive | learning signal | fast feedback, slow learning | 1.12.322 eq 5, Fig 15 (S09 sec 6) | not built |
| WM09 | S08 LIST PARSE layer 6 Y | S08 layer 4 X | excitatory | additive, e[Y]+ | none | LP eq 2 (LP03) | built |
| WM10 | S08 volitional gain F (basal ganglia, proposed) | S08 layer 4 competition | inhibitory, gating | gating, sustained | none | LP eq 2, sec 4.1.3 (S08 sec 3.1) | not built as a signal; `MotorParams` holds the gain as engineering |
| WM11 | S08 GO G | S08 read-out gate 1 - f4(G) on Y through motor plan | inhibitory | gating | none | LP eq 9 (S08 sec 6) | built, `ListParseMotorCircuit.java:89-106` |
| WM12 | S08 motor plan selection S_i | target T_i (VITE) | excitatory | driving, gain 100 | none | LP eq 15 (S08 sec 6) | built |
| WM13 | S08 selected plan through [S - .5]+ 100 | F_i (inhibition of return) | inhibitory | additive | none | LP eq 9 (S08 sec 6) | built, IOR gain engineered (`MotorParams.java:50-60`) |
| WM14 | S13 SEF selection S^Y | lisTELOS working memory M_ir (deletion, 1000 [S^Y - .5]+) | inhibitory | additive | none | 1.12.404 eq 12 (S08 sec 3.3, sec 6) | not built |
| WM15 | S08 parietal onset P^Y and rank count P^C | lisTELOS working memory M_ir | excitatory | driving; rank conjunction | none | 1.12.404 eq 12 (S08 sec 6) | built as rank drive with DRIVE_GAIN 7 (printed 2), `RankParams.java:72` (S08 sec 8) |
| WM16 | S08 STORE F1 activity x_k | S09 competitive chunk layer through an adaptive filter | excitatory | driving | none | 1.12.271 sec 2.1 (S08 sec 6) | not built (no STORE class) |
| WM17 | S08 STORE item STM I_j | F1 or A2 to A3 | excitatory | driving | item duration | 1986 STORE eq 4; 1.12.271 eq 1 (S08 sec 6) | not built |

### 2.9 S10 and S11 gates to S06, S08, S13, and S11 to S09, S10, S13

| ID | Source | Target | Sign | Term form | Kernel and widths | Paper, equation | Lamina status |
|---|---|---|---|---|---|---|---|
| CG01 | S06 object categories I_j (binary C_j) | S10 amygdala A through W^IA | excitatory, adaptive | learned, driving | per trial | 1.12.395 eq 38 (S10 sec 6); 1.12.341 sec 7 | not built (CogEM absent) |
| CG02 | S10 OFC O^L | S13 FEF cells F_j | excitatory | driving | ms | 1.12.395 eq 46 (S10 sec 6) | not built |
| CG03 | S10 dopamine burst and dip, N1 N2 and D1 D2 | value sites in S10, S06, S08 | modulatory | learning signal | per event | 1.12.395 eq 32, 33, 36 to 41; 1.12.379 sec 7 (S10 sec 6) | not built. The dopamine learning law has no equation in 1.12.379 (S08 W19) |
| CG04 | S07 orienting arousal from mismatch | S10 LH arousal alpha1 multiplied by 16 when D2 is below 0.2 | excitatory | reset | fast, per trial | 1.12.366 sec 14, 16, Fig 4; 1.12.395 sec 4.2.4 (S10 sec 6) | not built. `MatchReset` is the ART form only |
| CG05 | S10 limbic motivational input I^M | S08 PFC working memory | driving, 0 or 1 | gating | trial-long | 1.12.388 eq 50 (S10 sec 6) | not built |
| CG06 | S13 (SNr, substantia nigra pars reticulata, basal ganglia) gate | S06 primed ITa cells | disinhibitory | gating | per decision | 1.12.341 sec 7.1 (S10 sec 6) | not built |
| CG07 | S13 (SNr) gate | S08 PFC storage: held open, or reset | disinhibitory | gating and reset | per decision | 1.12.341 sec 7.2 (S10 sec 6) | not built (no lisTELOS class) |
| CG08 | S10 thalamic GO V_k | S13 FEF layer Vb output; S14 | excitatory after disinhibition | gating | per saccade | 1.12.388 eq 38 (S10 sec 6) | not built |
| CG09 | S13 SC corollary discharge | S13 FEF plan and postsaccadic cells | excitatory, reset | driving and reset | ms | 1.12.388 eq 11, 14, 22, 26 (S10 sec 6) | not built |
| CG10 | S10 burst and dip (TELOS N and Nbar) | striatal learning sites | modulatory | learning | 100 ms pulse | 1.12.388 sec 7 (S10 sec 6) | not built |
| CG11 | S10 O_i | S01, S03, S06 sensory cortex S_i | modulatory | attention, gain on excitation | ms | 1.12.381 eq 2 (S11 sec 6) | not built |
| CG13 | S10 BDNF B_H and B_O | S10 OFC weights; S11 | modulatory | learning | s | 1.12.381 eq 12, 27 (S10 sec 6; S11 sec 6) | not built |
| CG14 | S10 pontine output P = A + O_1 | S13 cerebellar read-out | driving | output | ms | 1.12.381 eq 28 (S10 sec 6) | not built |
| CG15 | S10 blood-pressure component B | BPR, outside the stack | excitatory | output | ms | 1.12.395 eq 44, 45 (S10 sec 6) | not built |
| CG16 | S08 conditioned reinforcer and incentive learning | S10 and back | learning and modulatory | learning | per trial | 1.12.341 Fig 1A (S10 sec 6) | not built |
| CG17 | S10 dopamine modulating corticostriatal and corticocortical pathways | S13 | modulatory | learning | per event | 1.12.351 Fig 41 caption (S10 sec 6) | not built |
| CG18 | S11 adaptively timed striosomal inhibition | S10 SNc (substantia nigra pars compacta) | inhibitory | timing | hundreds of ms to 2 s | 1.12.412 eq 5, Fig 5; 1.12.395 eq 23 (S10 sec 6; S11 sec 6) | not built |
| CG19 | S11 hippocampal timed output R, Now Print N, weights z_ij | S10 (nSTART) | excitatory, learning | timing and learning | ms to s | 1.12.381 eq 16 to 25 (S10 sec 6) | not built |
| CG20 | S10 drive D or A | S11 Now Print N (START: from D; nSTART: from A) | excitatory | driving | ms | 1.12.349 eq 9, 10; 1.12.381 eq 25, 26 (S11 sec 6) | not built. The two S11 papers disagree on the source (section 3, H13) |
| CG21 | S10 D | S07 orienting A | inhibitory | gating | unprinted | 1.12.349 sec 1, sec 24 (text only); 1.12.396 Fig 9 (S11 sec 6) | not built |
| TM01 | CS input (S01, S06) | S11 sensory short-term memory S_i | excitatory | driving | 0.05 unit pulse | 1.12.349 eq 1; 1.12.381 eq 2 (S11 sec 6) | not built |
| TM02 | S10 or S16 US through PPTN (pedunculopontine tegmental nucleus) | S11 z_ij and C_0 | excitatory | learning signal | 0.05 unit | 1.12.349 sec 4.2, eq 3; 1.12.343 Fig 15.11 (S11 sec 6) | not built |
| TM03 | S11 Purkinje sum P(t) | S13 or S14 interpositus nucleus | inhibitory, then sign flip | gating | 100 ms to 4 s | 1.12.409 eq 22, p. 3768 to 3769 (S11 sec 6) | not built. The interpositus has no nuclear equation (S11 sec 3.3) |
| TM04 | S01 or S06 CS through parallel fibres | S11 Purkinje cells | excitatory | driving | 50 ms to sustained | 1.12.409 eq 1, p. 3768 (S11 sec 6) | not built |
| TM05 | climbing fibre (US) | S11 Purkinje cells | excitatory | learning signal, cGMP burst | tau_1, tau_2 unprinted | 1.12.409 eq 19 (S11 sec 6) | not built |
| TM06 | S11 striosomal spectrum [G Y - Gamma_S]+ Z | S16 dopamine cells D | inhibitory | driving, timed | about 2 s, from 100 ms after CS | 1.12.412 eq 5, Fig 5 caption (S11 sec 6) | not built. Gamma_S and the spike variable are the BBG constants (S11 sec 5.3) |
| TM07 | S16 SNc N+ and N- | S11 striosome weights Z | signed (+ and -) | learning gate | transient | 1.12.412 eq 13 (S11 sec 6) | not built |
| TM08 | S11 spectrum | S14 or S07 CA3 gated output | excitatory | driving | ms | 1.12.349 sec 21 (S11 sec 6) | not built |
| TM09 | S11 dentate-CA3 timing T | S07 orienting system A | inhibitory | gating | seconds | 1.12.373 sec 48.1; 1.12.343 p. 548 (S11 sec 6) | not built |
| TM10 | S11 spectrum | S10 orbitofrontal categories | modulatory | adaptively timed attention | adaptive | 1.12.343 p. 549 (S11 sec 6) | not built |
| TM11 | S11 AVITEWRITE g_i | S13 cerebellar R (sum h_i) and S08 working memory | excitatory | driving | per trial | 1.12.319 eq 2 to 5 (S11 sec 6) | not built. Eq 2 is a power law; the S11 sec 3.4 form is not given in this part's sources |
| TM12 | S11 spectrum (spectral spacing) | S12 grid-cell spectra | none (structural homology) | none | not stated | 1.12.310 sec 10; 1.12.368 sec 8 (S11 sec 6; S12 sec 6) | not built and not a signal |
| TM14 | S11 timing gate | S09 PHONET integration g(T) | multiplicative | modulatory | vowel scale | 1.12.585 eq 4, 5, 9 (S09 sec 6) | not built |
| TM15 | S11 timing gate | S09 ARTPHONE rate fields g(r) | multiplicative | modulatory | window tau = 350 ms | 1.12.311 eq 2, 9 to 11 (S09 sec 6) | not built |

### 2.10 S12 navigation

| ID | Source | Target | Sign | Term form | Kernel and widths | Paper, equation | Lamina status |
|---|---|---|---|---|---|---|---|
| NV01 | linear velocity along direction d (vestibular or animat) | S12 stripe ring S_dps | excitatory | driving, D_d integrated velocity | per step, 2 ms | 1.12.357 sec 7, eq 1 (S12 sec 6) | not built |
| NV02 | S12 head direction phi (ring attractor, described not simulated) | S12 stripe cells | multiplicative | modulatory cosine gain | moment to moment | 1.12.357 sec 7; 1.12.368 sec 7 row 3 (S12 sec 6) | not built (no ring attractor, S12 sec 8.1) |
| NV03 | angular velocity (vestibular) | S12 head-direction cells | signed | driving | moment to moment | 1.12.368 sec 7 row 1; 1.12.341 sec 7 (S12 sec 6) | not built |
| NV04 | stripe cells S | grid cells G, learned | excitatory | learned adaptive weight, eq 8 with lambda_w G gate | stripe Gaussian sigma 0.07 s (eq 4) | 1.12.357 eq 5, 8 (S12 sec 6) | not built. InstarLaw rejects a threshold-linear gate (S12 sec 8) |
| NV05 | grid cells G | place cells P, learned | excitatory | learned adaptive weight, eq 13 | none | 1.12.357 eq 11, 13 (S12 sec 6) | not built |
| NV06 | grid output G_js (rectified, divided by 1 - Gamma) | gate on eq 8 | gating | multiplicative | Gamma 0.25 | 1.12.357 eq 7, 8 (S12 sec 4.1) | not built |
| NV07 | place output P_k | gate on eq 13 | gating | multiplicative | none | 1.12.357 eq 13 (S12 sec 6) | not built |
| NV08 | other grid cells at scale s; other place cells | grid j; place k | inhibitory | off-surround | beta 30 (grid) | 1.12.357 eq 5, 11 (S12 sec 6, sec 5.1) | not built |
| NV09 | CA1 place cells to deep MEC | grid and stripe cells | modulatory, on-centre off-surround | attentive match (S07) | not simulated | 1.12.357 Fig 1 caption; 1.12.373 sec 40.2 (S12 sec 6) | not built |
| NV10 | visual landmarks (through place-to-grid feedback) | grid cells | excitatory | modulatory | not stated | 1.12.310 sec 1, proposed (S12 sec 6) | not built |
| NV11 | visual context | place cells | excitatory | driving | continuous | 1.12.368 sec 7 row 6 (Chen et al. 2013, p. 575) (S12 sec 6) | not built |
| NV12 | medial septum acetylcholine | grid cells, lowers leak and AHP | modulatory | gain | slow tonic and phasic | 1.12.368 pp. 604 to 606 (S12 sec 6) | not built |
| NV13 | back-propagating action potential | winning cell dendrites | positive | learning signal | per theta cycle | 1.12.368 sec 7 row 9 (S12 sec 6) | not built |
| NV14 | medial septum theta-bound Now Print | granule cells (2007 model) | modulatory | learning gate | transient | 1.12.310 sec 7 row 3 (no equation) (S12 sec 6) | not built |
| NV15 | place cells minus present position | movement difference vector | signed | driving | per movement | 1.12.368 sec 7 row 10; 1.12.341 sec 7 (S12 sec 6) | not built |

### 2.11 S13 eye and motor

| ID | Source | Target | Sign | Term form | Kernel and widths | Paper, equation | Lamina status |
|---|---|---|---|---|---|---|---|
| MT01 | S08 plan selection S | target trace T, through [S - .5]+ 100 | excitatory | driving, multiplicative gate 100 | none | 1.12.398 eq 15 (S13 sec 3) | built, `ListParseMotorCircuit.java:91-92` |
| MT02 | T (target) | difference D, through [T]+ and -P | excitatory and inhibitory | additive | none | 1.12.398 eq 16; 1.12.363 eq 2 (S13 sec 3) | built at rate 1 (`ListParseMotorCircuit.java:99-100`). VITE alpha 30 is not implemented (S13 sec 8) |
| MT03 | D | present position P, through [D]+ G | excitatory | multiplicative gate | none | 1.12.398 eq 17; 1.12.363 eq 3 (S13 sec 3) | built, `PresentPosition.java:46-54` |
| MT04 | volitional V_m (LP) or GO G0 g(t) (VITE) | gate G on the velocity of P, A and B | excitatory | gate, state variable in LP | none | 1.12.398 eq 18; 1.12.363 eq 5, 6 (S13 sec 3, sec 4.3) | built as LP state (`ListParseMotorCircuit.java:102`). VITE GO not implemented (S13 sec 8.2) |
| MT05 | G and sum over items of [D]+ | rate estimators A, B (phi = 3, theta = 1) | B excitatory, A inhibitory | rate, printed decay 0.1 | none | 1.12.398 eq 19, 20 (S13 sec 3, sec 8) | built; decay 1 in `MotorParams.working()` is a departure (`ListParseMotorCircuit.java:104-105`) |
| MT06 | V_m and 10 (B - A) | rehearsal R | excitatory | gating | none | 1.12.398 eq 21 (S13 sec 3) | built (`ListParseMotorCircuit.java:106-109`) |
| MT07 | DIRECT target t_i and motor difference m_i | outstar weights z; motor command r_i | excitatory | learned adaptive weight | none | 1.89.2 eq 9, 13 to 15, 21 (S13 sec 3, sec 6) | not built |
| MT08 | AVITEWRITE g_i, z, G | PPV and outflow | excitatory | driving | none | 1.12.319 eq 2, 3, 7, 8 (S13 sec 3) | not built |
| MT09 | S10 thalamic GO V_k | S13 FEF layer Vb output | excitatory after disinhibition | gating | per saccade | 1.12.388 eq 38 (S10 sec 6) | not built |
| MT10 | S08 volition (basal ganglia, proposed) | G and R | excitatory | gating | rate 1 | 1.12.398 sec 2 (S13 sec 3) | partly built: `setVolition` at `ListParseMotorCircuit.java:139` |
| MT11 | VITE target command T(t) | VITE difference (present position fed back, negative) | driving and inhibitory | additive | none | 1.12.363 sec 7, eq 2 (S13 sec 6) | not built as VITE |
| MT12 | PUP inflow (the PUP circuit of 1.12.363 Appendix C: an outflow-inflow match stage M that updates the present-position command during passive movement; the extract does not expand the acronym) and intermodal learning gate (sec 14, Fig 14) | motor path | excitatory and gating | form not stated in S13 sec 6 | none | 1.12.363 App C, sec 14 (S13 sec 6) | not built |
| MT13 | 3D ARTSCAN target signal P (one-hot, eq 66) | S13 target and gain fields | excitatory | driving, Gaussian gain fields | Gaussian gain fields (eq 28, 42, 48, 56) | 1.12.527 eq 66 (S13 sec 6, excerpt) | not built |
| MT14 | S13 eye command | S12 navigation | none in the held papers | none | none | not printed (S12 sec 6 has no eye row) | not built. Join missing (section 3, H16) |

### 2.12 S14 thalamocortical joins to other subsystems

| ID | Source | Target | Sign | Term form | Kernel and widths | Paper, equation | Lamina status |
|---|---|---|---|---|---|---|---|
| TC01 | LGN core (S01) | layer 4 | excitatory | driving, 1 to 10 ms after the layer 4 spike | none | 1.12.348 sec 2.1 (S14 sec 6) | not built as SMART. The RG01 LGN is `LaminartFrontEnd` (DoR sec 2.3) |
| TC02 | layer 2/3 (S02) | layers 5 and 6II | excitatory | driving | none | 1.12.348 Table 2, p. 8 (S14 sec 6) | not built |
| TC04 | layer 5 IB (S14) | nonspecific thalamus | excitatory | timing burst, reset of cycle | duration | 1.12.520 p. 15, l. 1286 to 1289 (S14 sec 6) | not built |
| TC05 | layer 1 feedback broadcast (S06 side) | layer 2/3 apical | excitatory | driving, top-down | one step | 1.12.520 p. 13, l. 1048 to 1052 (S14 sec 6) | not built |
| TC06 | layer 6 CT | specific thalamus | excitatory | modulatory | not given | 1.12.542 sec 2, sec 10 (c) (S14 sec 6) | not built |
| TC07 | matched thalamic nucleus | gamma, 20 to 70 Hz | excitatory | driving, synchronising | 20 to 70 Hz | 1.12.320 p. 18 (S14 sec 6) | not built |
| TC08 | mismatch | beta, outside the STDP (spike-timing-dependent plasticity) window | inhibitory | gating of learning | 4 to 20, 12 to 30 or 8 to 20 Hz | 1.12.320 p. 18; 1.12.348 sec 1.1, sec 2.10, Fig 14 (S14 sec 6) | not built. Band disagreement, S14 sec 3.3 |
| TC09 | nucleus basalis ACh (S10) | layer 5 | modulatory | gate | ACh 5 and 6 ms; AHP 80 and 100 ms | 1.12.348 eq 28, sec 2.8 (S14 sec 6) | not built |
| TC10 | V2 layer 6 (S06) | V1 layer 1 apical of layer 5 | excitatory | modulatory, top-down attention | not printed as a rate | 1.12.348 Table 2, p. 8; Fig 3b, p. 4 (S14 sec 6) | not built (no layer 1 population) |
| TC11 | matrix thalamus | layer 1 | excitatory | modulatory, priming | not printed | 1.12.320 p. 17 caption (S14 sec 6) | not built |
| TC12 | volitional BG signal (S10) | layer 6 on-centre | disinhibition | gating, converts modulatory to driving | per action | 1.12.301 sec 3.7; 1.12.398 eq 2 (S14 sec 6) | not built |
| TC13 | V1 layer 6 (RG01) | LGN gain A and B | modulatory | gain | fast | RG01 eq 4 to 7 (S14 sec 6) | built-at-print (Lm13) |

### 2.13 S15 and S16

S15 has no projections of its own. Its terms are the kit's shunting, signal, instar, outstar and habituative classes, and its projections are the ones listed above that use those forms (S15 sec 3, sec 6). The table at S15 sec 6 lists the carriers: `Kernels.shuntRate` (`kernel/Kernels.java:29`), `Signal` records, `InstarLaw` and `OutstarLaw` in `pathway/`, and `Habituated` and `GateSet` in `pathway/`.

S16 gives the rival projections. They are listed here as printed, with the subsystems they bear on. None is built.

| ID | Source (model) | Target | Sign | Term form | Kernel and widths | Paper, equation | Lamina status |
|---|---|---|---|---|---|---|---|
| RV01 | thalamus | layer 4 and interneurons | excitatory | driving | Potjans 15 Hz, 10 ms step | 1.12.503 sec 7; 1.12.531 sec 6, Fig 10 (S16 sec 6) | not built |
| RV02 | layer 6 | layer 4 | excitatory | driving or modulatory, not decided | not stated | 1.12.503 sec 7; 1.12.354 eq 17 (S16 sec 6) | built as the RG01 path (Lm01), sign open |
| RV03 | layer 6, modulator class | thalamus | excitatory | modulatory (proposed) | thin axon, small bouton | 1.12.503 sec 3, pp. 426 to 427 (S16 sec 6) | not built |
| RV04 | layer 5, driver class | thalamus | excitatory | driving (proposed) | thick axon, large bouton | 1.12.503 sec 3, pp. 426 to 427 (S16 sec 6) | not built |
| RV05 | layer 2/3 pyramids | other areas, middle layers | excitatory | driving, prediction error or output | gamma 40 to 90 Hz (Bastos 2020) | 1.12.503 sec 7; 1.12.513 sec 7 (S16 sec 6) | not built |
| RV06 | layers 5 and 6 of higher areas | superficial layers of lower areas | inhibitory | subtractive, prediction | alpha and beta 8 to 30 Hz | 1.12.504 sec 7; 1.12.513 sec 7 (S16 sec 6) | not built |
| RV07 | layer 1 inhibitory cells | superficial pyramids | inhibitory | modulatory feedback | not given | 1.12.504 sec 7 (S16 sec 6) | not built |
| RV08 | precision units (layers 2 and 3A) | error units (layer 3B) | multiplicative | gain, gating | not given | 1.12.509 sec 7 (S16 sec 6) | not built |
| RV09 | Rao and Ballard level 2 feedback neurons | estimate units of the level below | sign-mixed | subtractive, top-down prediction | iterations | 1.12.574 sec 7 (S16 sec 6) | not built |
| RV10 | preceding convolutional layer | hGRU (horizontal gated recurrent unit, 1.12.532) | excitatory | driving X | constant in t | 1.12.532 sec 7 (S16 sec 6) | not built |
| RV11 | hGRU H(2) | readout | excitatory | driving | per timestep | 1.12.532 sec 7 (S16 sec 6) | not built |
| RV12 | layer 2/3 output (HTM, the column model of 1.12.518) | adjacent columns and next region | excitatory and modulatory | driving and modulatory | one step | 1.12.518 sec 7 (S16 sec 6) | not built |
| RV13 | location signal (layer 6a) | layer 4 input cells, basal | excitatory | modulatory | must precede sensory input | 1.12.518 sec 7 (S16 sec 6) | not built |

## 3. Handoffs between subsystems

Each row is one handoff named in the brief. The columns give the data passed (shape, units, timing), the place where the subsystem documents disagree, and whether lamina has the join as a Projection or a direct call.

| ID | Handoff | Data passed (shape, units, timing) | Where the documents disagree | Lamina join |
|---|---|---|---|---|
| H01 | S01 to S02: LGN ON and OFF to simple cells | Two arrays r+, r- per image cell, dimensionless, equilibrium per image (S01 sec 6, sec 4.2 to 4.4) | Gove (GR95) gives an endstopped relay with threshold W = 0.16 (S01 sec 4.3). RG01 gives a linear ON and OFF with an additive gate. S01 sec 4.7 says both are printed and the choice is open | Direct: `LaminartFrontEnd.lgnShunt` into `LaminartCircuit`. The GR95 relay is not built |
| H02 | S01 to S03: pool M into the anchoring cell | One rectified array M per image cell, fast, unitless (HG04 A18; S03 sec 6, sec 4.1) | S03 sec 9.2 reports that the extract note says the rectifier is absent. S03 sec 8 says the rectifier is present and the extract note is wrong | Direct array hand-off in the lightness package (`LightnessFrontEnd` into `BhlawAnchoring`). No `Projection` class. [inferred] |
| H03 | S01 to S03: luminance L and LGN X into FIDO | Two arrays, ON and OFF, equilibrium (GR95 eq 51, 55, 56; S01 sec 6) | S03 uses the Gove FIDO inputs with the GR95 gate, S03 sec 5.3. The FIDO ON and OFF channels are not built (S03 sec 8) | Not built |
| H04 | S02 to S03: boundary gate | One scalar Y per link from V2 layer 2/3 summed over orientation, equilibrium per image (FG09 eq 6, 7; S03 sec 6) | RG01 prints no S02 to S03 signal (S02 sec 6). FG09 prints it. The 1985 model gates diffusion by boundary (S02 sec 6) | `LaminartBoundary` to `BoundaryGate`. Engineered gains (S02 sec 8.1). No `Projection` |
| H05 | S03 to S02: surface feedback | Filled-in array F1 at each depth, excitatory where boundary input exists (FG09 eq 24, 25; S03 sec 6) | S02 sec 6 says RG01 prints no S03 to S02 signal. The feedback is in FG09 only | Not built |
| H06 | S02 and S03 to S04: depth planes | Per depth plane: complex-cell C per plane, boundary and surface per plane, each with an allelotropic shift e (FG09 eq 21 to 33; S04 sec 3.1, sec 8.2). Plane count is 2, 3 or 5 by model (S04 sec 2.1) | Plane count differs by model (S04 sec 2.1). Shift units unprinted in all models (S04 sec 8.2 item 2) | Not built. `LaminartLattice` has an orientation index only (`LaminartLattice.java:6`, S04 sec 8.1) |
| H07 | S04 to S05: depth ratio | One scalar alpha per V2 boundary location, algorithmic, over a radius-5 window (1.12.384 A43; S05 sec 3) | S05 sec 6 lists the depth rule in both directions (S05 to S04, and S04 to S05 through z~). S04 sec 6 has no S05 row | Not built |
| H08 | S02 to S06: boundary to categories | One array B per cell, unitless, fast (pARTSCAN eq 8 gives B = L+ + L-; ARTSCAN eq 13 gives B from Z and C) (S06 sec 3.7, sec 6) | Three definitions: S02 bipole output, pARTSCAN L+ + L-, ARTSCAN Z and C. The S06 documents do not reconcile them | Not built |
| H09 | S08 to S09: working memory to masking field | One array x_i per item, unitless, timescale of item pulses (0.75 duration, 0.75 interval, KG14 eq 1) (S09 sec 3.1, sec 6) | None. S09 sec 3.1 uses the paper's name, working-memory layer 1, and S08 sec 8 the code's kernel, `Layer4` (`Kg14Circuit.java:188`); 1.12.330 calls x_i layer 1 and y_i layer 2 (extract lines 16-17, 94), so the two documents describe one population under two names | `Kg14Circuit`: Layer4 X, Layer6 Y, Layer23 C, with `InstarLaw` and `Kg14Selection`. Built-with-departures |
| H10 | S07 to S09: reset gate to chunk | One gate R_j per chunk, shunt (1 - dt iota R), event (ARTPHONE eq 14; KG14 eq 11; S07 sec 6) | ARTPHONE eq 14 decays u by a fixed fraction. KG14 eq 11 gates the chunk's inputs. S07 sec 3 says the continuous form is ARTPHONE's | `MatchReset.java:266` into `Kg14Circuit`. Built with engineered tauA |
| H11 | S10 to S06 and S08: value and motivational gates | OFC object-value cells and I^M, arrays over items, learning-rate timescale for dopamine per event (S10 sec 6) | The dopamine learning law has no equation in 1.12.379 (S08 sec 6 row W19; S10 sec 6). MOTIVATOR gives the law at eq 36 to 41 (S10 sec 8) | Not built |
| H12 | S10 to S13 and S05: basal ganglia gate | SNr and GO gates, a switch on a sustained state (S10 sec 6; S05 sec 3, sec 6) | S05 reads the g_BG switch from the text of 1.12.332 pp. 1370 to 1371; S13 sec 9 item 11 says eq 34 has no g_BG term. The two documents agree that the gate is in text, not in an equation | Not built |
| H13 | S11 to S10: Now Print | START drives N from D, the S10 drive. nSTART drives N from A, the S10 amygdala (S11 sec 6; S11 sec 3.1, 3.2) | Two S11 papers give two sources. S11 sec 6 says the two interfaces change between papers | Not built |
| H14 | S11 to S13 and S08: AVITEWRITE output | Spectral component g_i, sum h_i, per trial (1.12.319 eq 2 to 5; S11 sec 3.4, sec 6) | S13 sec 3 gives AVITEWRITE as PPV and outflow. S11 sec 6 gives sum h_i to working memory in S08 and to R in S13. Eq 2 is a power law in 1.12.319; S11 sec 9 item 8 records a change to the spectral form | Not built |
| H15 | S13 to S06: eye position and corollary discharge | ARTSCAN binary P_ij per gain field (S06 sec 6); 3D ARTSCAN P one-hot, eq 66 (S13 sec 6) | ARTSCAN P_ij is binary and 3D ARTSCAN P is one-hot. They are the same idea at two resolutions. The eye signal's units are not printed | Not built. S13 has no FEF or LIP class (S13 sec 8.2) |
| H16 | S13 to S12: eye position | None in the held papers. S12 sec 6 has no eye row; S12 receives vestibular and animat velocity only | Not a disagreement. A gap: the S12 path integration has no eye input in print | Not built. Join missing |
| H17 | S13 to S05: efference copy and corollary discharge | Signed efference copy of eye velocity to MSTv and MSTd (340 eq 10, 11); corollary discharge for heading, subtractive (285 pp. 340 to 341) (S05 sec 6) | Two signals from two papers. Neither document reconciles them with the other: 340 gives an efference copy with opposite signs in MSTv and MSTd, and 285 gives a subtractive heading term | Not built |
| H18 | S14 to S07 and S08: thalamic burst and ACh | Burst in layer 5 and nonspecific arousal, timing about 50 ms (1.12.348 sec 2.5, 2.6); ACh gate eq 28 (S14 sec 6) | S14 sec 3.1 says layer 1 has no equation and the TRN has no equation. The burst rule for layer 5 is not given (S07 sec 3, final paragraph) | Not built |
| H19 | S14 to S01: LGN feedback | Layer 6 gain A (on-centre) and B (off-surround), fast, equilibrium (RG01 eq 6, 7) | RG01 gives the feedback as multiplicative. GR95 gives it as additive (S01 sec 4.7). The two forms are not merged | Built: `LaminartFrontEnd` with `LaminartCircuit` (Lm13) |
| H20 | S14 to S06 and S07: layer 6 CT and V2 feedback | CT modulatory synapse to thalamus (1.12.542 sec 2, sec 10 c); V2 layer 6 to V1 through layer 1 apical dendrites of layer 5, in the 2021 chapter (S14 sec 3.1, sec 6) | The 2021 chapter routes V2 layer 6 feedback to V1 layer 6 through layer 1 and layer 5. RG01 applies it directly to V1 layer 6 (eq 14, v21 term), and the RG01 text says eq 22 is identical to V1 (S14 sec 4.7) | Not built through layer 1 (no layer 1 population). RG01 path built (Lm09) |
| H21 | S05 to S12: heading | Heading estimate, driving, not printed (285 p. 341, Fig 9.8) (S05 sec 6) | The heading and the corollary discharge have different sources in 285 and 340 (H17) | Not built |
| H22 | S12 to S07: top-down place to grid | On-centre off-surround attentive match, not simulated (S12 sec 6, row 9) | None. The term is described, not simulated | Not built |
| H23 | S16 to S02, S03, S14: rival feedback | Subtractive predictive feedback, layers 5 and 6 to superficial layers, signed inhibitory (S16 sec 6, RV06, RV09) | RG01 and the 2021 review print top-down feedback as modulatory, an excitatory on-centre with an inhibitory off-surround that cannot fire cells alone (1.12.354 extract lines 168, 208; 1.12.301 extract line 48, and line 82 for the balance on the layer 6 to 4 path). Neither says that a top-down match causes suppression; that phrase describes Rao and Ballard's subtractive term (1.12.574 eq 7, extract line 42; P1 "Feedback sign"). The predictive coding family gives subtraction. The two model classes are the open conflict C3 | Not built on the predictive side. The ART side is built (MA01 to MA07) |

## 4. Feedback pathways in one place

Feedback paths are listed by the function they serve. The sign is the sign on the target. Where the sign is open, the row says so.

| Group | Source to target | Sign | Printed form | Locator | Lamina status |
|---|---|---|---|---|---|
| Top-down matching (ART) | S06 or S08 winner template to S07 match | excitatory, read-only, gated | expectation V_J, fuzzy AND | ART 2 eq 4; ART 1 eq 47 (S07 sec 6) | built as overlap (MA02) |
| Top-down matching (ART) | S09 chunk list read-out to S08 items | excitatory, modulatory | eta H(Y) f2(C) M_ji | cARTWORD eq 13 (S09 sec 6) | not built as KG14. cARTWORD built with learning off (Cw04) |
| Top-down matching (ART) | S08 chunk top-down sum into layer 6 Y | excitatory, additive in print | f1(C_j) M_ji | LP eq 3 (S08 sec 6) | built with the term switched off (LP06) |
| Top-down matching (ART) | layer 2/3 F(z) into V1 layer 6 | excitatory | phi F(z), phi 2 | RG01 eq 14 (S02 sec 6) | built-at-print (Lm08) |
| Top-down matching (ART) | S07 reset gate into S09 chunk | inhibitory, multiplicative | shunt 1 - dt iota R | ARTPHONE eq 14; KG14 eq 11 (S07 sec 6) | built (MA06) |
| Top-down matching (ART) | S07 mismatch reset into S06 category | inhibitory on the category, gating of learning | reset and gate | ARTSCAN eq 37, 38, 45 (S06 sec 6) | partly built (OS08) |
| Top-down matching (ART) | S07 match tracking into vigilance | excitatory | rho_a raised by map error | ARTMAP eq 39, 40 (S07 sec 6) | not built (MA08) |
| Attentional priming | attention Gaussian into V1 layer 6 | excitatory | coefficient 1, eq 14 | RG01 eq 14, p. 23 (S02 sec 6) | built with departures (Lm11) |
| Attentional priming | attention Gaussian into V1 layer 2/3 z | excitatory | coefficient 3 (A_EXCIT) | RG01 eq 20 (S02 sec 6) | built-at-print (Lm12) |
| Attentional priming | attention Gaussian into V1 layer 2/3 s | inhibitory | coefficient 0.5 (A_INHIB) | RG01 eq 21 (S02 sec 6) | built-at-print (Lm12) |
| Attentional priming | attention Gaussian into V2 layer 6 | excitatory | additive | RG01 eq 22 (S02 sec 6) | built-at-print |
| Attentional priming | S06 spatial shroud into S06 object shroud | excitatory, priming | O and y^A, time constant eq 38 | dARTSCAN eq 35, 38 (S06 sec 6) | not built (OS07) |
| Attentional priming | S06 object shroud into S03 surface | excitatory, modulatory, slow | gain L and habituated y^S | dARTSCAN eq 27, 29 (S06 sec 6) | not built (OS04) |
| Attentional priming | S06 shroud into S04 surface | excitatory, modulatory | makes nearer and darker | 1.12.408 Fig 42c (S04 sec 6) | not built (D13) |
| Attentional priming | S10 basal ganglia into S06 shroud | inhibitory gain | T, T_C, W, W_C | dARTSCAN sec 4, eq 36, 42 (S06 sec 6) | not built (OS09) |
| Attentional priming | S05 MST attention gain into MST winner | excitatory, multiplicative | attention spot O multiplies M | 1.12.384 A21, A22 (S05 sec 6) | not built (MO06) |
| Attentional priming | S13 eye map and gain fields into S06 | excitatory, predictive gain | Gaussian gain fields | ARTSCAN eq 20 to 24 (S06 sec 6) | not built (OS10) |
| Corticothalamic | layer 6 CT into specific thalamus | excitatory, modulatory | modulatory synapse | 1.12.542 sec 2, sec 10 (c) (S14 sec 6) | not built (SM15) |
| Corticothalamic | layer 6II into relay cells | excitatory, modulatory | modulatory | 1.12.348 Table 2 (S14 sec 6) | not built (SM07) |
| Corticothalamic | layer 6II into TRN | excitatory, driving | driving | 1.12.348 Table 2 (S14 sec 6) | not built (SM08) |
| Corticothalamic | TRN into specific thalamus | inhibitory | off-surround | 1.12.348 sec 1.3.1 (S14 sec 6) | not built (SM09) |
| Corticothalamic | nonspecific thalamus into layers 1 and 5 apical | excitatory, modulatory, reset | arousal, about 50 ms | 1.12.348 sec 2.5, Table 2 (S14 sec 6) | not built (SM11) |
| Corticothalamic | V1 layer 6 into LGN gain A and off-surround B | A excitatory, B inhibitory | multiplicative gain; additive | RG01 eq 6, 7 (S01 sec 6) | built-at-print (B03) |
| Corticothalamic | layer 5 into pulvinar | excitatory, driving | driving | 1.12.348 Table 2, Fig 3a (S14 sec 6) | not built (SM06) |
| Surface and boundary | S03 FIDO F1 into S02 layer 2/3 | excitatory, modulatory, only where boundary input exists | not recorded | FG09 eq 24, 25 (S03 sec 6) | not built (BS02) |
| Surface and boundary | S02 boundary Y into S03 gate | inhibitory on diffusion | not recorded | gate eq 6, 7 (S03 sec 6) | built-with-departures (BS01) |
| Surface and boundary | S04 nearer depths into farther depths | inhibitory (subtraction, pruning), excitatory (enrichment) | not recorded | FG09 eq 32, 52, 54 (S04 sec 6) | not built (D06 to D08) |
| Surface and boundary | S04 across-depth surface contour into S02 boundary at farther depths | inhibitory, falling with depth difference | not recorded | form unprinted (1.12.408 sec 4.9) | not built (D11) |
| Surface and boundary | S06 surface contour C into S02 boundary | excitatory and inhibitory | not recorded | ARTSCAN eq 13, 14 (S06 sec 6) | not built (OS03) |
| Motion | S05 MT to V1 complex cells | excitatory only | M^s through apical dendrites | 1.12.384 A29, p. 43 (S05 sec 6) | not built (MO03) |
| Motion | S05 MST to MT | inhibitory off-surround | eq 23; A16 | 1.12.332 eq 23; 1.12.384 A16 (S05 sec 6) | not built (MO02) |
| Predictive coding (rival) | layers 5 and 6 of higher areas into superficial layers of lower areas | inhibitory, subtractive | prediction subtraction | 1.12.504 sec 7 (S16 sec 6) | not built (RV06). Sign conflicts with the ART side (C3, DoR sec 1.5) |
| Predictive coding (rival) | layer 1 inhibitory cells into superficial pyramids | inhibitory, modulatory | feedback inhibition | 1.12.504 sec 7 (S16 sec 6) | not built (RV07) |
| Predictive coding (rival) | Rao and Ballard level 2 into level below | sign-mixed, subtractive | residual estimate | 1.12.574 sec 7 (S16 sec 6) | not built (RV09) |
| Layer-6-to-layer-4 sign | layer 6 into layer 4, on-centre | driving on the pyramid arm of the shunt-rate models; SMART and the 2021 text label the path modulatory (P1); net sign open | eta+ x, ungated (RG01); habituative 6I to 4 (SMART, labelled modulatory); verbal modulatory (2021) | RG01 eq 17, 18; 1.12.348 Table 2; 1.12.301 sec 4.3 (S14 sec 4.1) | built as driving (Lm01). Net sign open (C1, DoR sec 1.3) |

The sign of the feedback is the open question C3 in the design of record (DoR sec 1.5). The ART side is built as top-down expectation and match (MA01 to MA07). The predictive side has no built path.

## 5. Conflicts for the build to decide

The subsystem documents disagree on the following. Items 5 and 7 were settled from the paper extracts in the 2026-12-15 repair; the others are decisions for the build, with the locators the two sides give.

1. Layer 6 to layer 4 sign. On the pyramid arm of the shunt-rate models the printed forms are driving (RG01 eq 17, 19; 1.12.422 eq 17, 18); SMART and the 2021 text label the path modulatory. YG04 gives the only printed modulatory operating point, by simulation (eta+ 0.15, gamma 0.6, W- = 0.67 W, S14 sec 4.1, sec 8.2). RG01 eta+ 2.1 is printed, but W+ and W- are not printed (S02 sec 8.2; S14 sec 4.1). The design of record calls this contradiction C1 (DoR sec 1.3).
2. V2 layer 6 equation. RG01 text says eq 22 is identical to V1 with the V2-to-V1 term removed. The printed eq 22 has no alpha C term and no V21 term (S02 sec 9.1; S14 sec 4.7). The code follows the print (S14 sec 8.2).
3. Gove feedback against RG01 feedback. GR95 gates the feedback additively, T(x+) times the feedback sum, and RG01 gates it as a multiplier (1 + A) on [u]+ (S01 sec 4.7). Lamina builds RG01.
4. Feedback sign. Predictive coding gives subtractive feedback (1.12.574 eq 7). The ART side gives a modulatory excitatory on-centre with an inhibitory off-surround (1.12.354 extract line 168; 1.12.301 extract line 48, and line 82 for the balance on the layer 6 to 4 path) (DoR sec 1.5, C3; S16 sec 6). Both are printed.
5. Layer 2/3 to layer 6 wiring. The DoR's C2 reads two routes into one model; the prints give them to different models. RG01 has one route, folded feedback through phi F(z) in eq 14. SMART has two, to layer 5 and to layer 6II (1.12.348 Table 2). The 2021 layer 5 route is the horizontal projection from layer 5 to layer 6 (1.12.301 sec 5.3, extract line 84) (P1 "Layer 2/3 to layer 6 wiring"; DoR sec 1.4; S14 sec 3.1). Whether the 2021 projection belongs in the build is O5 of the specification.
6. Boundary definition for S06. pARTSCAN uses B = L+ + L- (eq 8). ARTSCAN uses B from Z and C (eq 13). S02 gives the bipole output (H08).
7. Layer of the KG14 item activity. Withdrawn: S09 gives the paper's name (working-memory layer 1) and S08 the code's kernel (`Layer4`) for one population (H09; specification O24, settled).
8. Source of Now Print. START uses D, nSTART uses A (H13).
9. Motion layer map. 1.12.384 Fig 7 puts the short-range filter in V1 layer 4B. 1.12.376 ch. 8 Figs 8.31 and 8.32 put it in MT (S05 sec 3, final paragraph).
10. Beta band. SMART prints 4 to 20 Hz, 12 to 30 Hz, 8 to 20 Hz and 8 to 10 Hz (S14 sec 3.3).
11. VITE citation. S13 takes the VITE equations (alpha 30, eq 2 to 6) from 1.12.363, and it names 1.89.34 as the VITE and FLETE source, catalogued as Grossberg and Kuperstein 1986 but in fact Bullock and Grossberg 1991 (S13 sec 9 item 3). The DoR cited Grossberg 1988 eq 109 for VITE; since its 2026-12-14 revision (DR24) it names 1.12.363 as the equations of record, and S13 sec 9 item 1 does the same. What remains is the catalog record of 1.89.34.
12. Thalamic reticular and layer 1 populations. S14 sec 3.1 gives no equation for either. P1 treats the TRN as wiring only.
13. LAMINART kernel use. S14 sec 8.1 and S16 sec 8 say LAMINART uses EquilibriumLayer, not the Layer4 and Layer6 kernels. P1 agrees.

## 6. Interfaces the build must define that no paper prints

Each entry names the interface, the paper or document that leaves it open, and the place in the code or the document where it is noted.

| ID | Interface | What is unprinted | Locator |
|---|---|---|---|
| I01 | Depth index on every depth-indexed state | The index layout, and the plane count, which differs by model | S04 sec 2.1, sec 8.2 item 1; `LaminartLattice.java:6` |
| I02 | Allelotropic shift e for left and right inputs | The shift unit (pixel or degree) | FG09 eq 21, 26, 33, 45, 52 (S04 sec 8.2 item 2) |
| I03 | Across-depth off-surround falloff | The function of depth difference; the Table 2 values are fixed per pair, not a function | 1.12.408 sec 4.9, pp. 74 to 76; 1.12.524 lines 309 to 315 (S04 sec 8.2 item 12) |
| I04 | Obligate cell from two monocular inputs | Two papers print obligate constants: FG09 eq 21 and 1.12.527 eq 33. 1.12.527 cites no source for its three. The choice is open (S04 sec 8.2, last paragraph) | FG09 eq 21; 1.12.527 eq 33 |
| I05 | W+ and W- kernels for the RG01 layer 4 off-surround | Printed only as Fig 7 and Fig 8; digitised by lamina | 1.12.354 Fig 7, 8 (S02 sec 4.3); `kernels/*.txt` |
| I06 | Cross-orientation H | Absent from the figures; lamina zeroes it at K = 2 | 1.12.354 Fig 8 (S02 sec 8.2) |
| I07 | Net sign of layer 6 to layer 4 | Needs W+ and W-, both unprinted | 1.12.354 sec 10 (S14 sec 4.1) |
| I08 | Attention Gaussian form | RG01 prints the SD and the peak only; the form is engineered | 1.12.354 p. 26 (S02 sec 6, sec 8.1 `ATT_TWO_VAR`) |
| I09 | SMART learning law constants | lambda, w_breve, w_hat, w_0 and the spike gate f_N (eq 5) are unprinted; f_N is undefined | 1.12.348 eq 5, 29 (S14 sec 4.9) |
| I10 | TRN equation | No TRN-specific equation | 1.12.348 sec 4.6 (S14 sec 3.1) |
| I11 | Layer 1 population equation | No equation for layer 1 in any held model | S14 sec 3.1, sec 8.3 |
| I12 | Layer 5 population equation outside SMART | cARTWORD, RG01 and sLAMINART have no layer 5 population (S14 sec 3.1); SMART has one, spiking | S14 sec 3.1, sec 8.3 |
| I13 | Burst rule for layer 5 | When a layer 5 cell bursts | S07 sec 3, final paragraph (1.12.348 sec 2.6) |
| I14 | Corticothalamic CT synapse | Printed in words only | 1.12.542 sec 2, sec 10 (S14 sec 3.1) |
| I15 | Motion layer map beyond the Fig 7 labels | The 1.12.382 layer statements are predictions; 1.12.376 places the filters differently | S05 sec 3 |
| I16 | Basal ganglia gate on LIP | The gain switch is in text only; eq 34 has no g_BG term | 1.12.332 pp. 1370 to 1371 (S05 sec 3; S13 sec 9 item 11) |
| I17 | VITE GO chain for the saccade generator | Eq 5 and eq 6 are printed but not implemented; the saccade GO is in Kuperstein 1986, not held | 1.12.363 eq 5 to 6, sec 10 (S13 sec 6, sec 8.2) |
| I18 | Eye-position units for S06 gain fields and S12 | ARTSCAN P_ij is binary and unitless; no eye signal for S12 | 1.12.392 eq 20 to 24; S12 sec 6 |
| I19 | KG14 item-to-chunk feedback | KG14 prints no masking-to-working-memory path; the top-down path is in words | 1.12.330 sec 7, sec 8.6 to 8.7 (S09 sec 3.1) |
| I20 | Dopamine learning sites | 1.12.379 has no equation for the burst and dip | 1.12.379 Fig 4a, sec 2.9 (S08 sec 6 row W19) |
| I21 | Teacher signal mu and the identity match | Engineered; the selection exponent 8 and readout threshold 0.1 are not printed | 1.12.330 eq 11 (S07 sec 8) |
| I22 | Reset on the attention path | LAMINART has no reset on layers 6 and 4 | 1.12.354 eq 14 to 18 (S07 sec 3, row H) |
| I23 | AVITEWRITE spectral form | Eq 2 is a power law in 1.12.319; the S11 report used a Gaussian (S11 sec 9 item 8) | 1.12.319 eq 2 |
| I24 | Interpositus gate | The nuclear equation is absent | 1.12.409 eq 22 (S11 sec 3.3) |
| I25 | Heading and corollary discharge in MSTd | Heading estimate not printed; the subtractive term has no unit | 1.12.285 pp. 340 to 341 (S05 sec 6) |
| I26 | Location signal to layer 4 basal | Modulatory strength and timing not printed | 1.12.518 sec 7 (S16 sec 6) |
| I27 | Threshold-linear learning gate for the grid map | InstarLaw rejects it; Eq 8 and Eq 13 need it. If it existed, a = lambda_w / (1 - Gamma) = 0.0133 [inferred] | 1.12.357 eq 7, 8, 13 (S12 sec 8.1) |
| I28 | Dopamine-gated LTM law and Ca spike with threshold | No kit term; the printed law is BBG eq 2, 11, 12, 13 and MOTIVATOR eq 25 to 27 | 1.12.412 eq 2, 11, 12, 13; 1.12.395 eq 25 to 27 (S10 sec 8; S11 sec 8) |
| I29 | Integrate-and-fire readout and quadratic IAF | No kit term | 1.12.412 eq 14; 1.12.310 eq 9 (S11 sec 8) |
| I30 | Habituative gate saturation | 3D ARTSCAN saturates at 1.5, the kit form at 1 | 1.12.527 eq 61, 63 (S06 sec 8.1) |
