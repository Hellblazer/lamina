# P1. The canonical laminar module and its per-area variation

Level 3 part. Built from the level 2 subsystem documents S14, S02, S16 and S15 (read whole), the layer and module sections of S08, S09, S03, S04, S05 and S07, and the design of record `docs/research/cortical-stack/README.md` (DoR), sections 0.1 (first entries), 1.1 to 1.7 and 2.1 to 2.3. Citations take the form (S14 sec 4.1; 1.12.354 eq 17), where 1.12.354 is the paper's tumbler in `papers/`. Three locators were checked directly against extracts because two subsystem documents or the DoR turned on them: 1.12.354 eq 17, 1.12.330 eqs 10 and 11, and 1.12.348 Table 2. Code locators are the ones the subsystem documents read; this part did not re-read the code.

Status words. A population or law is printed when its equation and constants are in a held paper; printed-in-form when the equation is printed and a constant or a part of it is not; unprinted when only prose or a figure gives it. Lamina is built-at-print when the code matches the printed equation and constants, built-with-departures when the code states a departure or an engineered value, and not built otherwise.

Abbreviations. ART is adaptive resonance theory. BCS and FCS are the boundary and feature contour systems. STM and LTM are short- and long-term memory. LGN is the lateral geniculate nucleus, TRN the thalamic reticular nucleus, CT corticothalamic, IT and PT intratelencephalic and pyramidal-tract cells, ACh acetylcholine, AHP afterhyperpolarization, LIF leaky integrate-and-fire, HH Hodgkin-Huxley. Papers: RG01 is Raizada and Grossberg 2001 (1.12.354); YG04 is Yazdanbakhsh and Grossberg 2004 (1.12.298); GR2000 is Grossberg and Raizada 2000 (1.12.422); GW2001 is Grossberg and Williamson 2001 (1.12.304); SMART is Grossberg and Versace 2008 (1.12.348); KG14 is Kazerounian and Grossberg 2014 (1.12.330); cARTWORD is Grossberg and Kazerounian 2011 (1.12.302); LIST PARSE is Grossberg and Pearson 2008 (1.12.398).

## Layers and populations

The table lists each population the held papers draw in the canonical module, its printed role, its equation and constants, and its status in lamina. The layer 6 to layer 4 term has its own section below.

| Population | Printed role | Equation and constants | Status in print | Status in lamina |
| --- | --- | --- | --- | --- |
| LGN relay, V1 loop | Relays retinal drive; core cells drive layer 4 and layer 6I by driving synapses (S14 sec 3.1; 1.12.348 Table 2 p. 8) | RG01 eqs 4 and 5, shunt with delta_v 1.25; gain A and B from V1 layer 6 by eqs 6 and 7, C1 1.5 and C2 0.075 (S02 sec 5.1) | Printed | Built at print as `LaminartFrontEnd.lgnShunt`, LaminartFrontEnd.java:237 to 238 (S02 sec 8.1; S15 sec 8) |
| LGN relay, SMART | Same drive, spiking, with core and matrix cells (S14 sec 3.1) | Spiking, eqs 1 to 27 (S14 sec 4.9) | Printed (spiking) | Not built (S14 sec 8.3) |
| Pulvinar, V2 loop | Second-order relay with core and matrix cells; driven by layer 5 (S14 sec 3.1; 1.12.348 Table 2) | Spiking; T current eqs 21 to 27 (S14 sec 4.9) | Printed (spiking) | Not built |
| TRN | GABAergic off-surround onto relay cells; driven by layer 6II (driving) (S14 sec 3.1; 1.12.348 Table 2 p. 8) | None; SMART gives no TRN-specific equation (S14 sec 3.1, sec 4.9) | Wiring printed; equation unprinted | Not built |
| Nonspecific thalamus | Convergent input, TRN inhibition, diffuse projection to layer 1; burst gives arousal and reset (S14 sec 3.1, sec 6; 1.12.348 sec 1.3.2) | SMART spiking, T current eqs 21 to 27 | Printed (spiking) | Not built |
| Layer 1 | Apical target of layer 5 and of top-down feedback; no cells in SMART (S14 sec 3.1) | None; route only (S14 sec 3.1, sec 8.3) | Unprinted as a population | Not built as a layer; the apical route is not a kit term |
| Layer 2/3 pyramids (z) | Bipole grouping: long-range collinear excitation H F(z) and driving input from layer 4 (S14 sec 3.1; S02 sec 3) | RG01 eq 20, delta_z 0.0125, lambda 1.5, psi 0.5, a_excit 3 (S02 sec 5.1) | Printed | Built at print, Layer23 integrated, LaminartCircuit.java:268 (S02 sec 8.1; S16 sec 8) |
| Layer 2/3 interneurons (s) | Disynaptic inhibition through a second pool fed by F(z) (S02 sec 3) | RG01 eq 21, delta_s 2.5, a_inhib 0.5 (S02 sec 5.1) | Printed | Built at print, LaminartCircuit.java:273 (S02 sec 8.1) |
| Layer 2/3 chunk pool, cARTWORD | Item chunks C^I and list chunks C^L; C^I drives Y, X and F (S09 sec 3.2) | cARTWORD eq 17, C^L field with 70/abs(J) and self-excitation abs(J) f2 (S09 sec 4.2) | Printed | Built with departures: cartword/Departures.java D1 and D3 (S09 sec 8) |
| Layer 2/3 chunk pool, LIST PARSE and KG14 | List chunk C_j (LIST PARSE) and chunk c_j (KG14) (S08 sec 4.2) | LIST PARSE eq 5; KG14 eq 6 with the calibrated gains (S08 sec 4.2, sec 8) | Printed (LIST PARSE); KG14 gains printed-in-form | LIST PARSE built with departures (S08 sec 8); KG14 built at Layer23, Kg14Circuit.java:220 (S08 sec 8) |
| Layer 3B | Binocular obligate cells and layer 3B interneurons in the binocular models; a monocular complex stage in Fang 2009 (S04 sec 3.1, eqs 20 to 23) | Fang 2009 eqs 20 to 23 (S04 sec 3.1); sLAMINART eq 17 (S04 sec 3.2) | Printed in Fang 2009 and sLAMINART; absent from RG01 and SMART | Not built (S04 sec 8.1; S14 sec 8.3) |
| Layer 4 spiny cells (y, E, X, x) | Driven by thalamus in V1 and by V1 layer 2/3 in RG01 V2; carries the layer 6 on-centre (S14 sec 3.1, sec 3.2) | RG01 eqs 17 and 18; cARTWORD eqs 8 and 15; LIST PARSE eq 2; KG14 eq 2 (S14 sec 4.3) | Printed in each model; RG01 has W+ unprinted | RG01 built at print as EquilibriumLayer, LaminartCircuit.java:277 (S14 sec 8.2). cARTWORD built with the Layer4 kernel, CartwordCircuit.java:110, 138; LIST PARSE at ListParseKitCircuit.java:120; KG14 at Kg14Circuit.java:188 (S14 sec 8.1). YG04 eq 4 not built (S14 sec 8.2) |
| Layer 4 interneurons (m) | Off-surround for layer 4; driven by layer 6 through eta- x (RG01) or by gamma X6 (YG04 eq 2) (S14 sec 4.1) | RG01 eq 19, delta_m 0.01875, eta- 1.5 (S02 sec 5.1); YG04 eq 2, gamma 0.6 (S14 sec 5.2) | Printed (RG01); YG04 printed | RG01 built at print, LaminartCircuit.java:264 to 265 (S14 sec 8.2). YG04 eq 2 not built |
| Layer 5 | Pyramids that receive layer 2/3 drive and apical input in layer 1; drive the pulvinar, L6I and L6II; burst reset through L6I in SMART (S14 sec 3.1; 1.12.348 Table 2 p. 8, sec 2.6). In the 2021 text, relay of V2 layer 6 feedback to V1 layer 6 and horizontal projection to layer 6 (S14 sec 3.1; 1.12.301 sec 5.3). IB and RS classes in George and Hawkins 2009 (1.12.520 p. 15). LIST PARSE layer 5 interneurons are in the text and omitted from the simulations (1.12.398 A.5 p. 98) | SMART spiking eqs 1 to 33 (S14 sec 4.9); the other roles are verbal | Printed (SMART, spiking); verbal elsewhere | Not built (S14 sec 8.3; S16 sec 8) |
| Layer 6I (SMART) | Habituative on-centre to layer 4 pyramids, labelled modulatory; off-surround to layer 4 interneurons, labelled driving; driven by relay cells and layer 5 (1.12.348 Table 2 p. 8) | Habituative synapse, eq 3 time course, eq 7 transmitter (S14 sec 4.1) | Printed as wiring and labels; no rate equation | Not built |
| Layer 6II (SMART) | Modulatory to relay cells; driving to TRN; receives layer 2/3 driving input; apical input from V2 layer 6 (1.12.348 Table 2 p. 8) | SMART eqs 5, 6 (dual-AND learning) (S14 sec 4.9) | Printed as wiring; equations spiking | Not built |
| Layer 6 (RG01 V1) | Folded feedback from layer 2/3, LGN gain, attention and V2 feedback drive the layer 6 pyramid (1.12.354 eq 14; S02 sec 3) | RG01 eq 14 with alpha 0.5, phi 2, V21 1, delta_C 0.25; equilibrium eq 15 (S02 sec 5.1) | Printed | Built at print, EquilibriumLayer, LaminartCircuit.java:276 (S14 sec 8.2) |
| Layer 6 (RG01 V2) | As V1, but with V12(6) F(z_V1) in place of alpha C and no V21 term (1.12.354 eq 22) | RG01 eq 22, V12(6) 1 (S02 sec 4.1) | Printed; text claims identity, which the print contradicts (S02 sec 9.1) | Built at print: eq 22 at LaminartCircuit.java:243 and :246 (S14 sec 8.2) |
| Layer 6 (cARTWORD) | Acoustic feature F (lower) and working memory Y (upper) (S09 sec 3.2) | cARTWORD eq 4 (F) and eq 13 (Y); modulatory term eq 13 (S09 sec 4.9; S15 sec 8) | Printed | Built with the Layer6 kernel, CartwordCircuit.java:102, 133 (S14 sec 8.1); D1 and D3 departures (S09 sec 8) |
| Layer 6 (LIST PARSE) | Working memory Y, item gradient (1.12.398 eq 3) | LIST PARSE eq 3 with the top-down sum over chunks (S08 sec 4.2) | Printed | Built with the Layer6 kernel, ListParseKitCircuit.java:127 (S08 sec 8). The top-down term is off in `published()` (ListParseParams.java:16, 58 to 61; S08 sec 8) |
| Layer 6 CT population | Corticothalamic neurons, which receive little local input and send modulatory synapses to thalamus (1.12.542 sec 2, sec 10 c, as S14 sec 3.1 reads it) | None | Printed-in-words | Not built |

Two readings in the table need stating. The Layer6 kernel's modulatory term is used by cARTWORD (eq 13) and by LIST PARSE with an empty list (S16 sec 8; DoR sec 2.2). The Layer4 kernel has no modulatory slot (DoR sec 1.3, sec 2.2; S14 sec 8.1).

The role kernel names do not always match cortical layers. The KG14 Layer6 kernel at Kg14Circuit.java:194 carries KG14 eq 3, which is the working-memory layer 2 of the paper, not the cortical layer 6 (S08 sec 8, reading the call sites). The LAMINART build does not use the Layer4 or Layer6 kernels at all: layers 6 and 4 are EquilibriumLayer objects (LaminartCircuit.java:276-277), and the layer 4 interneuron m and the layer 2/3 cells are Layer23 objects (LaminartCircuit.java:264, 268, 273) (S14 sec 8.1; DoR sec 1.3). The claim that LAMINART uses those kernels, which the round-1 reader made, is wrong (S14 sec 9 item 1; S16 sec 8). So the kernels used by each circuit are these.

| Role kernel | Circuit and call site | Population |
| --- | --- | --- |
| Layer4 | cartword, CartwordCircuit.java:110, 138 | E (lower area), X (upper area) |
| Layer4 | listparse, ListParseKitCircuit.java:120 | X, working-memory item store |
| Layer4 | kg14, Kg14Circuit.java:188 | x, KG14 eq 2 |
| Layer6 | cartword, CartwordCircuit.java:102, 133 | F (eq 4), Y (eq 13) |
| Layer6 | listparse, ListParseKitCircuit.java:127; ListParseRankCircuit.java:87, 90; ListParseMotorCircuit.java:125 | Y, and the rank and motor layers |
| Layer6 | kg14, Kg14Circuit.java:194 | y, KG14 eq 3 (working-memory layer 2) |
| Layer23 | laminart, LaminartCircuit.java:262 to 275, 344 to 346; LaminartFrontEnd.java:252 | m, z and s, and the LGN front end |
| Layer23 | cartword, CartwordCircuit.java:117, 145; listparse, ListParseKitCircuit.java:149; kg14, Kg14Circuit.java:220 | C^I, C^L, C, c |
| EquilibriumLayer | laminart, LaminartCircuit.java:276, 277 | x (layer 6) and y (layer 4) in V1 and V2 |

Layer 5, layer 1, layer 3B, the thalamic relays other than LGN, the TRN, the spiking cell models and the ACh gate are not in the kit (S14 sec 8.3; S04 sec 8.1; grep results in S08 sec 8 and S16 sec 8).

## The layer 6 to layer 4 term

The term has three arms in the printed models, and S14 sec 4.1 states only the first.

The on-centre arm feeds layer 4 pyramids in the excitatory bracket. RG01 eq 17 gives eta+ x, with eta+ 2.1 (1.12.354 eq 17, p. 24; S14 sec 5.1). YG04 eq 4 gives eta+ X6 with eta+ 0.15 (1.12.298 eq 4, p. 15; S14 sec 5.2). cARTWORD eq 8 gives e F Z^FE with e 0.05 (1.12.302 eq 8, p. 453). LIST PARSE eq 2 gives e[Y]+ with e 0.05 for human and 0.2 for monkey, F 1.25 and 15 (1.12.398 eq 2, p. 96; S14 sec 5.4).

The interneuron arm drives layer 4 inhibitory cells. RG01 eq 19 gives eta- x into m, with eta- 1.5 (1.12.354 eq 19, p. 24). YG04 eq 2 gives gamma X6, with gamma 0.6 (1.12.298 eq 2, p. 14; the value is on p. 15 per S14 sec 5.2). SMART gives the 6I to layer 4 interneuron path as driving (1.12.348 Table 2 p. 8). So S14 sec 4.1's first fact ("every printed equation puts the layer 6 term inside the excitatory bracket of the layer 4 population") holds for the pyramid arm only. The interneuron arm is a second, separate drive from layer 6, and it is the one that makes the net sign of the path depend on the balance with the pyramid arm.

The off-surround arm is routed in two ways. In RG01 and YG04, layer 4 cells are inhibited through the interneuron pool m, with the Hill sum f(sum W+ m) in eqs 17 and 18 (1.12.354). In cARTWORD and LIST PARSE, the off-surround is a direct sum over the other channels' layer 6 and input terms: cARTWORD eq 8 sums e(I_k + F_k), with the same coefficient e as the on-centre (S14 sec 4.1); LIST PARSE eq 2 sums I_k + e[Y_k]+ with the off-surround gain F, not e (1.12.398 eq 2, p. 96; ListParseKitCircuit.java:121). The statement in S14 sec 3.1 that "layer 4 interneurons carry the off-surround" is true for RG01 and YG04 and not for cARTWORD or LIST PARSE.

Printed forms, stated roles and sign-setting parameters are these.

| Source | Printed form | Stated role | Sign-setting parameters and status |
| --- | --- | --- | --- |
| RG01 (1.12.354 eqs 17 to 19, pp. 23 to 24) | Driving in form. Eq 17 places eta+ x in the excitatory bracket with C; the off-surround is f(sum W+ m) in the denominator and numerator of eq 18. Eq 19 gives m from eta- x | "Modulatory" by the authors' wording (pp. 10 to 11, p. 21); the on-centre is weak and inhibited (S02 sec 4.1) | W+ and W- are unprinted, shown only as kernels in Figs 7 and 8 (S02 sec 4.3; S14 sec 5.1). The net sign is therefore not fixed by print. Printed-in-form |
| GW2001 (1.12.304 eqs 20, 21) | Same shape as RG01 with eta = 2.0 and a linear W+ m term (S02 sec 4.2) | The discussion says the on-centre is inhibited down until modulatory (DoR sec 1.3, citing GW2001) | S02 sec 6 and sec 8.2: the 2001 paper does not pin the claim numerically. Printed-in-form |
| GR2000 (1.12.422 eqs 17, 18, p. 1428) | Layer 6 to 4 on-centre h+ x in the excitatory bracket, with a W+ off-surround (S14 sec 4.1) | "Modulatory (subthreshold)", because the W+ off-surround cancels the on-centre (1.12.422 sec 10) | h+ 2.1 printed (A.5); W+ is a kernel in Fig 10a with no number. Sign not computed. Printed-in-form |
| YG04 (1.12.298 eqs 2 and 4, pp. 14 to 15) | Eq 4: eta+ X6 in the shunting bracket with the LGN input L; eq 2: gamma X6 drives interneurons, which inhibit layer 4 through W- Y4 | "Modulatory" (pp. 4, 6, 14). Shown by simulation at this operating point (Fig 4, p. 10) | eta+ 0.15, gamma 0.6, W- = 0.67 W, sigma 4 and 6 (S14 sec 5.2). The only printed set with a stated modulatory operating point and a simulated check (S14 sec 4.1). Printed |
| cARTWORD (1.12.302 eqs 8, 15, p. 453 to 454) | On-centre e F Z in the layer 4 bracket; off-surround e sum F_k with the same e (S14 sec 4.1) | Not stated; the paper does not discuss the driving form (S14 sec 4.1; S15 sec 8) | e 0.05; off-surround gain 1.25 on X in eq 15. Net sign not stated. Printed |
| LIST PARSE (1.12.398 eq 2, p. 96) | e[Y]+ in the bracket; the off-surround sum carries gain F on I_k + e[Y_k]+ (ListParseKitCircuit.java:121) | Not stated in the extract (S14 sec 4.1) | e 0.05 human, 0.2 monkey; F 1.25 and 15. e and F were fitted to human serial recall (S14 sec 4.1; S16 sec 2.3). Printed |
| SMART (1.12.348 Table 2 p. 8; sec 4.3 and sec 4.4) | No rate equation. "M On-center to 4", mediated by habituative synapses, with the time course of eq 3 and transmitter of eq 7 | Modulatory by the Table 2 label (S14 sec 4.1) | Synaptic weights and time constants are in Supplementary Table 4, which is not printed. No printed balance (S14 sec 10 item 2). Printed-in-words |
| 2021 review (1.12.301 sec 4.3, sec 4.4) | Verbal: "modulatory on-center off-surround" | Modulatory by statement (S14 sec 4.1) | None printed. Unprinted |
| 2021 chapter (1.12.287 sec 2, 9, 10) | Verbal: the on-centre is "approximately balanced"; the off-surround is "driving" and "not modulatory" (p. 364) (S14 sec 4.1) | Figure 10.8 label: "inhibited down to being modulatory" (S14 sec 4.1) | None printed. Unprinted |
| Douglas and Martin 2004 (1.12.503 sec 7, p. 441) | Wide arbor of layer 6 onto layer 4, combined with thalamic afferents | "Modulatory or driving (not decided by the paper)" (S16 sec 2.2) | None. Not decided |
| Harris and Shepherd 2015 (1.12.542 sec 10 c) | Excitatory layer 6 to layer 4 projection, called weak in rodent | "Modulatory or inhibitory" proposed, citing refs 36 and 40 to 42 (S14 sec 4.1) | None printed. Not decided |

The forms agree on one thing. Every printed on-centre enters layer 4 through a positive term (S16 sec 2.3). They disagree on what the term does at the operating point, and the modulatory claims rest on balance, not on a measured sign.

Physiology bearing on the term is thin. Thomson 2010 (1.12.515 sec 6, lines 679 to 686) gives an EPSP of about 0.2 mV from layer 6 CT or spiny pairs in cat, facilitating, against 0.9 mV for layer 4 to layer 4, and says the input "may mediate, or modulate" later layer 4 responses; the target class is not measured (S16 sec 2.3, sec 7.8). Potjans and Diesmann (1.12.531 sec 3, Table 3, Table 4) print L6e to L4e at 0.045 and L6e to L4i at 0.106 in the integrated map, with target specificity T = -0.4. By the Delta formula the path sends about 37 percent of L6e to layer 4 synapses to interneurons and about 63 percent to excitatory cells [inferred from the formula in S16 sec 2.2]. This model is a LIF network, so it is a structural reference and not a fit to the RG01 term. Bastos 2012 (1.12.504 eq (1)) gives layer 6 a predictive role through subtraction, not a layer 4 modulator. Keller and Mrsic-Flogel 2018 (1.12.548 sec 6) report no layer 6 data (S16 sec 2.2).

Status of the term across the build. The RG01 pyramid and interneuron arms are built at print (S14 sec 8.2; LaminartCircuit.java:232, 264 to 265, 278). The Hill term on the W+ sum is built with its printed mu 2, nu 1.1, n 6 (S02 sec 5.1). The YG04 operating point is not built and no YG04 constant is in the code (S14 sec 8.2). The cARTWORD and LIST PARSE forms are built at print (S14 sec 8.2). Nothing in the code reads a sign for the path, so the modulatory and driving readings are not distinguished by any test in the tree (S14 sec 4.1; DoR sec 1.3).

[inferred] The DoR sign test (DoR sec 1.3) is the one check that the printed equations support. At C = 0 the equilibrium of RG01 eq 18 gives y = (eta+ x - f(S))/(1 + eta+ x + f(S)), with S = sum W+ m. The net sign is the sign of eta+ x - f(S). It needs a sweep over layer 6 and layer 4 states, and the DoR states the start protocol (36 of 41 converged starts off rest, measured, RDR-096). The test has not been run.

## Layer 2/3 to layer 6 wiring

The printed wiring differs between models, and the DoR's two routes (sec 1.4) are two different models rather than two routes in one print.

RG01 has one route, the folded feedback F(z) from layer 2/3 into layer 6 through phi F(z) in eq 14 (1.12.354 eq 14, p. 23; S02 sec 3, sec 6). This route is driving in form, built at print (LaminartCircuit eq 14 drives; S02 sec 8.1).

SMART prints two driving routes out of layer 2/3, one to layer 5 and one to layer 6II (1.12.348 Table 2 p. 8; S14 sec 3.1). Layer 6II then feeds the relay cells as a modulatory input and the TRN as a driving input (S14 sec 6).

The 2021 text prints a topographic excitatory route from layer 2/3 to layer 6 (1.12.301 sec 4.3; S14 sec 3.1) and a horizontal projection from layer 5 to layer 6 (1.12.301 sec 5.3, lines 1099 to 1102; S14 sec 3.1). The layer 5 route in the DoR's C2 is that horizontal projection, not a second route from layer 2/3 (S14 sec 3.1). The DoR cites sec 5.2 for it; S14 cites sec 5.3.

cARTWORD routes layer 2/3 item chunks into layer 6 Y and F and into layer 4 X (S09 sec 3.2, eqs 13 to 15). LIST PARSE routes chunks into layer 6 by the outstar M from layer 2/3, gated by f2(C_j) (1.12.398 eq 8; S08 sec 4.2). KG14 has no layer 6 path (S09 sec 3.1).

So the wiring is not reconciled in print, and the models differ on it. The build chooses one, and the LAMINART build's choice is RG01's single route. Whether the 2021 horizontal 5 to 6 projection belongs in the build is an open choice (below).

## Feedback sign

Top-down and folded feedback are positive in the printed LAMINART family. Attention enters layer 6 with coefficient 1 (RG01 eq 14), layer 2/3 with a(excit) 3 and a(inhib) 0.5 (eqs 20, 21) and V2 layer 6 with coefficient 1 (eq 22), with the attention Gaussian of SD 1.5 (1.12.354 p. 26; S02 sec 5.1). V2 layer 6 feeds V1 layer 6 through V21 1 (eq 14). In SMART, V2 layer 6II feeds V1 layer 1 apical dendrites as a modulatory input (1.12.348 Table 2 p. 8; S14 sec 6). The V1 layer 6 to LGN gain has A positive and B negative (eqs 4 to 7; S02 sec 6). CT neurons send modulatory synapses to thalamus (S14 sec 3.1).

The rival accounts are subtractive. Rao and Ballard 1999 print the top-down term as subtraction from the bottom-up residual (1.12.574 eq 7; S16 sec 4.2, sec 6). Bastos 2012 prints layer 6 expectations sent back through subtraction, eq (1) (1.12.504 eq (1); S16 sec 4.2). Bastos 2012 and Bastos 2020 print inhibitory, subtractive feedback from layers 5 and 6 to superficial layers (S16 sec 6). Keller and Mrsic-Flogel 2018 print a signed error whose sign selects the prediction error type (1.12.548 eqs 1, 2; S16 sec 4.2).

The sign therefore follows the model class, not a parameter. LAMINART has excitatory top-down expectation through layer 6 and subtractive prediction is not built (S16 sec 8). The DoR's C3 is a real contrast between these two classes. Its phrase "top-down matches cause suppression" describes Rao's subtractive term (S16 sec 2.1), and the DoR's note that the Bastos side was not read is out of date: S16 read 1.12.504 (S16 header, list of extracts read).

## Per-area variation

The table gives the parameters that differ by area or by circuit. Where the held papers give one area only, the cell says so.

| Parameter | V1 | V2 | Working-memory and chunk areas |
| --- | --- | --- | --- |
| Driver of layer 4 | LGN core (SMART; RG01 eq 17 term C) (S14 sec 3.2) | RG01: V1 layer 2/3 F(z) through V12(4) = 5 (eq 23). SMART: V1 layer 2/3 plus pulvinar (1.12.348 sec 2 population table, layer 4 row; S14 sec 3.1) | cARTWORD lower E: item input and F; upper X: C^I and Y (eq 15). LIST PARSE X: I and e[Y]+ (eq 2). KG14 x: 0.01 I and y (eq 2) |
| Layer 6 inputs | RG01: alpha C 0.5, phi F 2, V21 x(V2) 1, attention (eq 14). SMART: relay, layer 5 (S14 sec 3.1) | RG01: V12(6) F(z_V1) 1, phi F(z_V2), attention; no alpha C and no V21 (eq 22). SMART: as V1 with V2 layer 6II to V1 layer 1 | cARTWORD F: I, b E, C^I gated (eq 4). Y: 2e C^I Z^IY, d X, eta H(Y) f2 M (eq 13). LIST PARSE Y: I, b[X]+, sum f1(C) M (eq 3) |
| Layer 6 to layer 4 constants | eta+ 2.1, eta- 1.5 (RG01). Or eta+ 0.15, gamma 0.6 (YG04) | Same form in RG01 eq 23 with V12(4) 5 and eta+ x(V2) | e 0.05 (cARTWORD and LIST PARSE human); e 0.2 (LIST PARSE monkey); F 1.25 and 15 (LIST PARSE) |
| Horizontal reach of layer 2/3 | Short (DoR sec 1.7, citing the 2021 encyclopedia entry) | Long (same source; 1.12.301 Fig 5 caption, S14 sec 3.2) | Not applicable; chunk fields have no horizontal reach in the papers (S09 sec 3) |
| Orientation count | K, the number of orientation channels: K = 2 in RG01 (S02 sec 5.1) | K = 2; K = 12 in lamina by RDR-101, not printed (S02 sec 8.2) | Not applicable |
| Layer 5 | SMART: present. RG01: absent (folded feedback enters layer 6 directly) (S14 sec 3.2) | SMART: present with apical relay. RG01: absent (S14 sec 3.2) | LIST PARSE: text only (1.12.398 A.5). cARTWORD: absent (S14 sec 3.2) |
| Layer 3B | Present in Fang 2009 and sLAMINART (S04 sec 3.2); absent in RG01 and SMART (S14 sec 3.2) | Fang 2009 binocular and depth stages per depth (S04 sec 3.1) | Not applicable |
| Chunk inhibition | Not applicable | Not applicable | LIST PARSE f1 cube, half point 1e-6 (eq 4). cARTWORD g, half point 0.2 (eq 20). KG14 g, G0 = 1 (eq 10) (S09 sec 4.2, sec 4.5) |
| Chunk self-excitation | Not applicable | Not applicable | LIST PARSE .001 J f1 (eq 5). KG14 R D abs(J) with D = 30 (eq 6). cARTWORD abs(J) f2 (eq 17) (S09 sec 4.2) |
| Reset | Not applicable | Not applicable | SMART nonspecific burst. KG14 eq 11 with threshold 0.2. cARTWORD none (S14 sec 3.1; S08 sec 4.3) |

Two points follow. The layer 4 driver is the variable that most changes between areas: thalamus in V1, layer 2/3 in RG01's V2, pulvinar in SMART's V2. The DoR's "layer 4 is driven by LGN" holds for V1 only. The horizontal reach, the layer 5 presence and the layer 3B presence also differ between the models, and no single area in the held papers has all three.

Gamma and beta bands differ by source, so the per-area oscillation parameter is not fixed. SMART prints gamma 20 to 70 Hz and beta four ways, 4 to 20, 12 to 30, 8 to 20 and 8 to 10 Hz (S14 sec 3.3). sLAMINART prints gamma coherence 20 to 40 Hz and an LFP peak of 30 to 50 Hz (S14 sec 3.3). Bastos 2020 prints gamma 40 to 90 Hz and high beta 20 to 27 or 22 to 28 Hz (S16 sec 5.1). The band is a measurement choice for the build, not a parameter of the module.

## Where the design of record and the subsystem documents differ

The table lists each place the DoR states something that a subsystem document contradicts or refines. Contradiction means the held print or extract disagrees with the DoR. Refinement means the DoR is right for one model and the subsystem documents show it is not general. Unverified means the DoR cites a source that the held set does not contain. The DoR is not edited here.

| DoR location | DoR says | What the subsystem documents and prints say | Kind |
| --- | --- | --- | --- |
| sec 1.3 displayed eq | "(1/delta) dy/dt = -y + (1 - y)(C + eta+ x) - (y + 1) Sum W+ m" | RG01 eq 17 has f(sum W+ m), with f the Hill of eq 16 (1.12.354 eq 17, p. 24; S02 sec 4.1). The DoR's own sign test and the code (S14 sec 8.2) use f | Contradiction in the displayed equation |
| sec 1.2, pathway labels | Pathway numbers 2, 6, 8, 10, 11, 12 cited as printed | The 2021 review prints no pathway numbers; the numbers are reader labels (S14 sec 9 item 2) | Contradiction (the labels are not printed) |
| sec 1.2, "LGN input acts as a modulator (pathway 2)" | Layer 6 receives LGN input as modulatory | SMART: LGN core drives layer 4 and layer 6I, driving (1.12.348 Table 2 p. 8; S14 sec 3.1). RG01 has no LGN input to layer 6; the LGN receives layer 6 gain (eqs 4 to 7) | Contradiction |
| sec 1.2, "In SMART, layer 6I contrast-normalises layer 4" | Layer 6I contrast-normalises layer 4 | Table 2 gives a habituative modulatory on-centre to layer 4 and a driving off-surround to layer 4 interneurons; no normalisation is printed (1.12.348 Table 2 p. 8; S14 sec 4.1) | Contradiction |
| sec 1.2, "layer 6II sends the top-down match signal" | Layer 6II carries a match signal | Table 2 gives layer 6II modulatory to relay cells and driving to TRN; "match" is not in the row (1.12.348 Table 2 p. 8) | Refinement |
| sec 1.2, "top-down attention comes from layer 6 of the higher area (pathway 10)" | Attention source is V2 layer 6 | RG01 prints attention as a Gaussian input, not layer 6 of a higher area (1.12.354 eq 14; S02 sec 3 says the route is "not explicitly implemented"). SMART prints V2 layer 6II to V1 layer 1 (1.12.348 Table 2) | Refinement |
| sec 1.2, "layer 6 ... outstar read-back (LIST PARSE eq 3)" | Eq 3 is the outstar | Eq 8 is the outstar, M_ji; eq 3 reads it (1.12.398 eqs 3, 8; S08 sec 4.2) | Refinement |
| sec 1.2, layer 5 item 4, "layer 5 interneurons relay from layer 2/3 to layer 6" | LIST PARSE relay | S14 sec 3.1 says the text names layer 5 interneurons and the simulations omit them as a relay (1.12.398 A.5 p. 98). S14 sec 9 item 17 notes the figures label cells "5/6" with no layer 5 population | Refinement |
| sec 1.1, "layer 4 is driven by LGN input" | Fixed across the corpus | Holds for V1. V2 layer 4 is driven by V1 layer 2/3 in RG01 (eq 23) and by pulvinar in SMART (S14 sec 3.1, sec 3.2) | Refinement |
| sec 1.1, "shunting cell dynamics appear in every model with a layer role" | Every layer-role model shunts | SMART is a conductance HH model (S14 sec 4.8, eqs 1 and 2). sLAMINART is spiking (S14 sec 5.6). Potjans and Diesmann is LIF (S16 sec 3) | Contradiction for the spiking models |
| sec 1.1, Raizada and Grossberg 2003 Fig 6 caption | Printed support for the bipole | The 2003 article is not held. 1.12.344, which the catalog files under that title, is Grossberg 2007 (TR CAS/CNS-2006-008, "Towards a unified theory of neocortex"); its Fig 6 caption (p. 19) states the bipole rule in words, reprinted from Grossberg and Raizada 2000, with no equation (`papers/1.12.344.md` §1, §6). 1.12.500 and 1.12.528 are the 2001 technical report with Figs 1 to 4 only (S14 sec 9 item 22, sec 10 item 5; S02 sec 9) | The rule in words is printed in the held set; the 2003 caption itself is unverified (O11) |
| sec 1.2, "Layer 1 is where apical dendrites receive V2 feedback" | Route only | Consistent with S14 sec 3.1 | Agreement |
| sec 1.3, "the on-centre construction was not read" | Open | S14 sec 8.2 reads the on-centre drive at LaminartCircuit.java:232 as Linear(ETA_PLUS, x) | Refinement (open item closed by the subsystem reading) |
| sec 1.4, C2 | Two routes, direct and through layer 5 | One route in RG01. SMART prints two driving routes from layer 2/3 (to layer 5 and layer 6II). The 2021 layer 5 route is the horizontal 5 to 6 projection (1.12.301 sec 5.3), cited as sec 5.2 in the DoR (S14 sec 3.1) | Refinement |
| sec 1.5, C3 | Bastos side "not read in full" | S16 read 1.12.504 and prints its eq (1) (S16 sec 1, sec 4.2) | Refinement |
| sec 1.5, C3 | "Top-down matches cause suppression (Rao and Ballard 1999)" | Rao's top-down term is subtractive and sign-mixed (1.12.574 eq 7; S16 sec 6). The contrast with LAMINART's excitatory layer 6 is a difference in model class (the sign follows the model class, sec 1.5 above); subtractive prediction is not built (S16 sec 8) | Refinement |
| sec 1.7, "Layer 3B ... only in the binocular 3D LAMINART" | Layer 3B only in 3D LAMINART | Fang 2009 has a monocular layer 3B complex stage (eq 20) and binocular obligate cells (eq 21). sLAMINART has layer 3B interneurons (eqs 18 and 19; eq 17 is the obligate cell) (S04 sec 3.1, sec 3.2) | Refinement |
| sec 1.7, "Layer 5 is present in the 2021 model and in SMART; absent in LIST PARSE and in the kit" | Layer 5 presence | RG01 V1 and V2, cARTWORD and sLAMINART have no layer 5 either (S14 sec 3.2 table) | Refinement |
| sec 1.7, chunk inhibition, "half-saturation .2 (cARTWORD eq 20; KG14 eq 6)" | KG14 eq 6 has half-saturation 0.2 | KG14 eq 6 uses g with G0 = 1 (1.12.330 eq 10 p. 11; S09 sec 4.5). The 0.2 is KG14's reset threshold in eq 11 (1.12.330 eq 11 p. 12) | Contradiction for KG14 |
| sec 2.1, habituativeRate "has no caller checked" | No caller | GateSet applies it (S15 sec 4.5, sec 8; pathway/GateSet.java:35 to 43) | Refinement |
| sec 2.3, "printed circuit has layer 6 to LGN (pathway 12)" | Pathway 12 | RG01 prints V1 layer 6 to LGN gains A and B (eqs 4 to 7) (S02 sec 6). The pathway number is a label | Refinement |
| sec 2.2, "Layer6 has ... a Modulatory term" | Layer 6 modulatory term used only by Layer6 | Consistent; the term is used by cARTWORD eq 13 and by LIST PARSE with an empty list (S16 sec 8) | Agreement |

The subsystem documents also disagree with each other on one point. S14 sec 9 item 27 corrects a statement that the rodent layer 4 is absent, which S14's own text does not contain. S16 sec 2.2 attributes the statement to S14 through the round-1 report. Harris and Shepherd (1.12.542 sec 9 item 1, sec 10 a) say spiny stellate cells are absent from rodent V1 and that agranular areas "may nevertheless possess a rudimentary L4". So the held print supports absence of spiny stellate cells in rodent V1, not absence of layer 4. This part leaves the attribution to the level 2 owner.

## The module as a parameterised unit

[inferred] The canonical module is the RG01 V1 and V2 circuit in its printed form, with the population set given above. RG01 is the only held print that gives every population in the module, with equations for layers 6, 4, 2/3 and V2 and printed constants for each (S02 sec 4.1, sec 5.1). The other models are variations, and the table of per-area parameters records where they differ. Its fixed terms are the ones every printed model in the held set shares, or the ones RG01 prints for the circuit lamina builds. Its per-instance parameters are the values that change between areas and models. Its build choices are the points where the print is silent or where models differ.

### Fixed terms

| Term | Form | Locator | Status |
| --- | --- | --- | --- |
| Thalamic drive into layer 4 pyramids | Driving, in the bracket with eta+ x | RG01 eq 17, p. 24; S14 sec 6 (LGN core to layer 4) | Printed; built |
| Layer 4 pyramid shunt with on-centre and Hill off-surround | Shunt with eta+ x and f(sum W+ m) | RG01 eqs 17, 18 | Printed-in-form (W+ unprinted); built |
| Layer 4 interneuron from layer 6 | Additive eta- x with Hill self-term | RG01 eq 19, p. 24 | Printed; built |
| Layer 4 to layer 2/3 drive | Rectified [y]+ with lambda 1.5 | RG01 eq 20, p. 25 | Printed; built |
| Layer 2/3 bipole and disynaptic inhibition | H F(z) and T+ s, with interneurons s | RG01 eqs 20, 21; S02 sec 3 | Printed; built at K = 2 with digitised H, W+ and W- |
| Layer 2/3 to layer 6 | Folded feedback phi F(z) into the layer 6 shunt | RG01 eq 14, p. 23 | Printed; built |
| Layer 6 shunt | Drives alpha C, phi F, V21 x(V2), att; equilibrium x = P/(1+P) | RG01 eqs 14, 15, p. 23 | Printed; built as EquilibriumLayer |
| Layer 6 to LGN gain | A on-centre and B off-surround of the layer 6 state | RG01 eqs 4 to 7, p. 20 to 21 | Printed; built |
| Attention into layers 6, 2/3 and V2 layer 6 | Gaussian input with SD 1.5 | RG01 eqs 14, 20, 21, 22; p. 26 | Printed in form (formula unprinted); built with engineered formula (S02 sec 8.2) |
| Inter-area feedforward and feedback | V1 F(z) into V2 layers 6 and 4 (V12(6) 1, V12(4) 5); V2 layer 6 into V1 layer 6 through V21 1 | RG01 eqs 14, 22, 23, p. 23, 25 | Printed; built |

### Per-instance parameters

| Parameter | Values in print | Locators | Status |
| --- | --- | --- | --- |
| Layer set (layer 5, 3B, 1) | Layer 5 in SMART and the 2021 text; 3B in Fang 2009, sLAMINART and 3D LAMINART; layer 1 a route | S14 sec 3.2, S04 sec 3.2 | Printed per model |
| Layer 6 to layer 4 operating point | RG01 eta+ 2.1, eta- 1.5; YG04 eta+ 0.15, gamma 0.6, W- 0.67 W | RG01 p. 24; YG04 p. 14 to 15 | Printed; W+ and W- unprinted in RG01 |
| Hill on the layer 6 to 4 path | mu 2, nu 1.1, n 6; or linear (GW2001) | RG01 eq 16, p. 23; S02 sec 4.2 | Printed in RG01 |
| Layer 6 and layer 4 time constant | delta_C 0.25 (eq 14, layer 6). For layer 4 (eq 17) the two documents differ: S14 sec 4.1 lists delta_C 0.25 with eq 17, and S02 sec 5.2 says the value is not repeated on p. 24. Both are stated; the layer 4 value is not confirmed in print | RG01 eqs 14, 17, p. 23 to 24 | Printed for layer 6; layer 4 value not confirmed |
| Layer 2/3 constants | delta_z 0.0125, lambda 1.5, psi 0.5, a_excit 3; delta_s 2.5, a_inhib 0.5 | RG01 pp. 25 | Printed |
| Layer 6 constants | alpha 0.5, phi 2, V21 1, V12(6) 1, V12(4) 5 | RG01 pp. 23, 25 | Printed |
| Thresholds | Gamma 0.2 (F threshold) | RG01 eq 13, p. 13, p. 23 | Printed |
| Attention | SD 1.5; peak 0.05 (Fig 2), 0.02 (Figs 4, 5) | RG01 p. 25 to 26 | Printed SD and peak; formula unprinted |
| Orientation count | K = 2 (print); K = 12 (lamina, RDR-101) | S02 sec 5.1, sec 8.2 | Printed at K = 2 only |
| Cell model | Rate (RG01, cARTWORD, LIST PARSE, KG14); spiking (SMART, sLAMINART, Potjans) | S14 sec 8.3; S16 sec 3 | Printed in both forms; kit has rate only |
| Habituative gate on the layer 6 to 4 path | SMART (habituative synapse, Table 2); absent in RG01 | 1.12.348 Table 2; S14 sec 4.1 | Printed-in-words in SMART |
| Reset | SMART burst; KG14 eq 11; cARTWORD none | S14 sec 3.1; 1.12.330 eq 11 | Printed |

### Choices the build must make

1. Form of the layer 6 to layer 4 on-centre. Either the driving form of RG01 eq 17, which is built, or a habituative modulatory synapse as SMART labels it. SMART prints no rate form (S14 sec 4.1), and the Layer4 role kernel has no modulatory slot (DoR sec 2.2).
2. Operating point. RG01 leaves W+ and W- unprinted, so the net sign of the path cannot be computed from print (S02 sec 8.2; S14 sec 4.1). YG04 prints a modulatory point, but its constants belong to YG04's own equations. The build either takes YG04's constants, or uses the W+ and W- kernels already digitised in lamina from RG01 Figs 7 and 8 (S02 sec 4.3) and runs the DoR sign sweep (DoR sec 1.3).
3. Off-surround route. Through layer 4 interneurons (RG01 eqs 17 to 19; YG04), or as a direct sum over other channels' layer 6 with the same coefficient (cARTWORD eq 8; LIST PARSE eq 2). The two give different inhibition sources and the choice changes which population carries the net sign (S14 sec 4.1).
4. Hill on the W+ sum. RG01 eq 16 with mu 2, nu 1.1, n 6, or the linear form of GW2001 eqs 20, 21 (S02 sec 4.2). The Hill is what makes the on-centre subthreshold in RG01's account (S02 sec 8.2).
5. Layer 2/3 to layer 6 route. RG01's single folded route, or additionally the 2021 horizontal 5 to 6 projection (1.12.301 sec 5.3), or the SMART routes to layers 5 and 6II (S14 sec 3.1).
6. Layer 5. Whether the build has it, and if so what drives its apical dendrites: nonspecific thalamus in SMART or V2 layer 6 feedback in the 2021 chapter. Neither paper settles which dominates (S14 sec 10 item 4).
7. V2 layers 6 and 4 at equilibrium or as dynamics. RG01 prints eqs 14, 17 as equilibria and eqs 22, 23 as ODEs; the text does not say whether 22 and 23 are solved at equilibrium (S02 sec 4.1, sec 8.2; 1.12.354 p. 25). Lamina solves them at equilibrium (LaminartCircuit.java:276 to 278).
8. V2 layer 6 equation. Printed eq 22, which has no alpha C term and no V21 term, or the text's "identical to V1" reading (S02 sec 9.1; 1.12.354 sec 9). Lamina follows eq 22 (S14 sec 8.2).
9. Driver of V2 layer 4. V1 layer 2/3 (RG01 eq 23) or pulvinar with V1 layer 2/3 (SMART) (S14 sec 3.2).
10. Feedback sign model. Excitatory top-down expectation (LAMINART) or subtractive prediction (Rao; Bastos 2012 eq (1)). The subtractive class is not built (S16 sec 8).
11. Attention formula and normalisation. Not printed beyond SD and peak; lamina uses an unnormalised Gaussian with 2 sd^2 (S02 sec 5.2, sec 8.2; S14 sec 10 item 7). The 2003 article that would settle it is not held; 1.12.344, catalogued under its title, is Grossberg 2007 and says only that attention is a Gaussian fed back into layer 6 (Fig 3 caption, p. 10) (specification O11).
12. Time step, integrator and stop rule. Not printed; lamina uses dt 0.1 and a rate tolerance of 1e-5, both engineered (S02 sec 8.2; LaminartCore5Cg4.java:39, 42).
13. Cross-orientation H at K = 2. The equation sums over the source orientation; the figures show only same-orientation kernels, and lamina zeroes the cross terms (S02 sec 8.2, sec 10). Settled for the excitatory H (specification O10): the developed orientation bias of Grossberg and Williamson 1998 is about 1.0, so cross-orientation H is close to zero at K = 2 (1.12.459 Fig 4, pp. 12 to 13); the ratio is read from a plot.
14. Cell model. Rate, as built, or spiking as in SMART. The kit has no spiking classes (S14 sec 8.3).
15. Oscillation band for measurement. The papers print different bands (S14 sec 3.3; S16 sec 5.1), so a build chooses the band it tests and cites its source.
