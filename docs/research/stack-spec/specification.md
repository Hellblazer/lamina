# Level 3 specification of lamina's modular cortical stack

This document specifies the modular cortical stack that lamina models. It says which subsystems exist, what the published models print for each, what lamina builds, and which choices a build still has to take. It is a synthesis of six companion parts in `spec-parts/` (P1 to P6). The parts carry the full tables. This document cites them, and the level 2 subsystem documents (S01 to S16) they rest on. The design of record (DoR) is `docs/research/cortical-stack/README.md`. This document does not edit it; section 9 lists the edits it needs.

Citations take the form (P3 sec 1.2; S07 sec 4.3). Where a subsystem document gives a paper locator, it is carried inside the citation (S14 sec 4.1; 1.12.354 eq 17). P1 and P4 have unnumbered headings, so they are cited by heading (P1 "Choices the build must make", item 2) or by table (P4 Table 2). [inferred] marks an inference. A claim that rests on a search excerpt is marked [excerpt].

Status words are the parts' own. A population or law is printed when its equation and constants are in a held paper. It is printed-in-form when the equation is printed and a constant is not, or is calibrated. It is unprinted when only prose or a figure gives it. Lamina's code is built-at-print when it matches the printed equation and constants, built-with-departures when it states a departure or an engineered value (the departure is named), and not built otherwise.

The DoR uses "C1" to "C3" for three open contradictions (DoR sec 1.3 to 1.5). This document uses the same labels. The gains C1 = 1.5 and C2 = 0.075 of RG01 eqs 6 and 7 are a different thing, and they are always written with their equation.

## 1. What the stack is

### 1.1 The sixteen subsystems

The front end (S01) turns an image into the signals the boundary and surface systems read. It covers the retina, the lateral geniculate nucleus (LGN) relay and the discounting of the illuminant. The base for lightness is Hong and Grossberg 2004 (1.12.306, HG04). The base for the V1 loop is the RG01 LGN equations 4 to 7 (P5 sec 2). Lamina builds the RG01 LGN loop at print, as `LaminartFrontEnd` (P2 sec 2.1, B02 and B03). The lightness solver is built with departures. The Gove et al. 1995 relay (1.12.472) is not built (S01 sec 8).

The boundary system (S02) carries oriented filtering, bipole grouping and the laminar grouping of V1 and V2. Its base is the laminar circuit of Raizada and Grossberg 2001 (1.12.354, RG01, also called LAMINART). Lamina builds RG01's layers 6, 4 and 2/3 at print in form. Five engineered settings differ from print in the `LaminartCore5Cg4` build (DoR sec 3; P3 sec 3.1). The 1985 boundary papers and the 2001 developmental model supply constants and kernels, not a second circuit (P6 sec 5.1).

The surface system (S03) carries filling-in with diffusion (FIDO, filling-in domain) and the boundary-gated diffusion of Fang and Grossberg 2009 (1.12.437). Lamina builds the filling-in gate and the solver with departures. The FIDO ON and OFF channels and the binocular stages are not built (P5 sec 2; P2 sec 2.2).

The depth system (S04) carries stereopsis, three-dimensional surfaces, figure-ground and border ownership. Its recommended base is the 1.12.437 model for the binocular test. The published models use two, three or five depth planes, depending on the paper (P6 sec 5.1). Nothing in S04 is built. Lamina has no depth index (P2 sec 2.3; S04 sec 8.1).

The motion system (S05) carries the middle temporal and medial superior temporal areas (MT and MST), the aperture problem, formotion and heading. The motion-only acceptance set follows 1.12.382, and 3D FORMOTION follows 1.12.384 (P6 sec 5.1). Nothing in S05 is built. Its rates are in model time units, not seconds (P4 Table 2).

The object-scene system (S06) carries adaptive resonance theory (ART) category learning, invariant object learning and the ARTSCAN family of shrouds. Its bases are ART 1 (1.89.21), ART 2 (1.89.25), distributed ART (dART, 1.89.23) and ARTSCAN (1.12.392). Only the reset form and the shroud habituative gate are partly built (P2 sec 2.5, OS08 and OS13).

The matching and search system (S07) carries the ART match rule, vigilance, orienting, reset and memory search. Its overlap match, commitment blend, chunk gate and search counts are built with departures. Match tracking is not built (P3 sec 3 to 6; S07 sec 8). The bases are Fuzzy ART (1.12.275) for the match and ARTPHONE (1.12.311) for orienting.

The working-memory system (S08) carries item, order and rank memory. LIST PARSE (Grossberg and Pearson 2008, 1.12.398, LP) is built with departures, with its motor and rank layers. The KG14 readout (Kazerounian and Grossberg 2014, 1.12.330) is built with calibrated constants. The STORE and lisTELOS working memories are not built (P2 sec 2.8; P5 sec 2).

The chunking and language system (S09) carries masking fields, list chunks and speech and word perception. The cARTWORD model (1.12.302) is built with departures D1 and D3. ARTWORD, PHONET, ARTSTREAM and SPINET are not built (P1 "Layers and populations"; P6 sec 1.3).

The cognitive-emotional system (S10) carries CogEM, the gated dipoles, the value model MOTIVATOR (1.12.395), the basal ganglia model TELOS (1.12.388) and the striosomal model BBG (Brown, Bullock and Grossberg 1999, 1.12.412). Nothing in S10 is built. The kit has only pieces the models use, the habituative gate, the Hill function and the rate gate (P5 sec 2; P2 sec 2.9).

The timing system (S11) carries spectral timing: START (1.12.349), nSTART (1.12.381), BBG and the cerebellar cascades. Nothing in S11 is built (P5 sec 2; P4 Table 1).

The navigation system (S12) carries stripe, grid and place cells, with path integration. Its base is the 2012 rate model of Pilly and Grossberg (1.12.357). Only the habituative gate is in the kit, so nothing in S12 is built (P5 sec 2; P2 sec 2.10).

The eye-motor system (S13) carries saccades, the frontal eye field (FEF), the vector integration to endpoint model (VITE, 1.12.363), the DIRECT reaching model (1.89.2) and the LIST PARSE motor side. VITE and DIRECT are not built. The LIST PARSE motor equations 15 to 21 are built with departures (P2 sec 2.11; P5 sec 2).

The laminar and thalamocortical system (S14) carries the laminar design across areas, SMART (Grossberg and Versace 2008, 1.12.348), the thalamic loops, layers 1 and 5, and the oscillations. The RG01 layers 6, 4 and 2/3 are built at print. SMART, the YG04 operating point (1.12.298), sLAMINART (1.12.438), layer 5, layer 1, the thalamic reticular nucleus (TRN), the pulvinar and all spiking models are not built (P1 sec "Layers and populations"; P2 sec 2.12).

The foundations (S15) carry the shunting networks, signal functions, instar and outstar laws, habituative gates and the Cohen-Grossberg stability results. The kit primitives are built. No Cohen-Grossberg class exists (P3 sec 1; P4 "Stability results").

The physiology and rivals system (S16) carries laminar anatomy, canonical microcircuits, predictive coding, normalization and the rival models. These are the Potjans and Diesmann microcircuit (1.12.531), the predictive coding accounts of Bastos and of Rao and Ballard (1.12.504, 1.12.574), and Heeger's normalization (1.12.556). Nothing in S16 is built. The rival feedback sign is the open conflict C3 (P2 sec 2.13; DoR sec 1.5).

### 1.2 The canonical laminar module

The canonical module is the RG01 V1 and V2 circuit in its printed form. It has an LGN relay whose gain is set by layer 6 (RG01 eqs 4 to 7), layer 6 with folded feedback from layer 2/3, layer 4 pyramids and interneurons, layer 2/3 pyramids and interneurons, and the V2 copies joined to V1 by the inter-area terms. RG01 is the only held print that gives every population of the module with equations and printed constants for each (P1 "The module as a parameterised unit"). Layer 5, layer 1, layer 3B and the thalamic relays other than LGN are not in RG01, and they are not in the kit.

The fixed terms are the ones every printed model in the set shares, or the ones RG01 prints for the circuit lamina builds. The per-instance parameters are the values that change between areas and models. The build choices are the points where the print is silent or where the models differ (P1 "The module as a parameterised unit").

### 1.3 The kit and how a circuit is assembled

The kit is the shared set of parts that lamina's laminar circuits are built from (DoR sec 2.1 to 2.3, read from code). At the bottom, `kernel/Kernels.java` gives the shunting rate of Grossberg and Kazerounian 2011 (`shuntRate`), its equilibrium, the rectifier, the Hill function and the habituative rate. Pathway terms in `pathway/` are typed records (Linear, Gated, Rectified, Hill, GatedHill, HillOfGated, HillTimesGate, Product). Each is flattened into primitive arrays at construction. The learning laws `InstarLaw` and `OutstarLaw`, and the habituative gate (`Habituated`, `GateSet`), sit beside them.

A role kernel gives one population its role from a set of terms. The kit has `Layer4`, `Layer6` and `Layer23`, and `EquilibriumLayer` gives the closed-form steady state of a population that has no time step. A `CorticalModule` holds one area's state in a two-buffer slab. A `Projection` records the terms that carry signal from one module to another. `AreaPair` steps two modules together, and refuses a learning law on a staged pair or at a batch above 1 (K57, K60; DoR sec 2.4). A circuit is an assembly: role kernels given sets of terms, inside modules, joined by projections (DoR sec 2.3).

The role-kernel names do not match cortical layers in every circuit. LAMINART uses `EquilibriumLayer` for its layers 6 and 4 and `Layer23` for its layer 2/3 cells and its layer 4 interneuron. It does not use the `Layer4` and `Layer6` kernels. The kernels of the other circuits are listed in P1 ("Layers and populations", the table of role kernels). The LAMINART reading was checked against `LaminartCircuit.java:276-277` (P5 sec 1).

### 1.4 The subsystems against the kit

| ID | Subsystem | Base model (P5 sec 2) | Lamina status (P5 sec 2) | Companion locators |
| --- | --- | --- | --- | --- |
| S01 | Front end | HG04 (1.12.306); RG01 eqs 4 to 7 | LAMINART retina and LGN built; lightness built with departures; Gove relay not built | S01 sec 8; P2 sec 2.1, sec 3 (H01, H02); P5 sec 2 |
| S02 | Boundary | RG01 (1.12.354) | Built at print in form, with engineered options | S02 sec 8; P1; P2 sec 1, sec 2.2; P4 Table 1 |
| S03 | Surface | Fang and Grossberg 2009 (1.12.437) | Filling-in gate and solver built with departures; FIDO ON and OFF not built | S03 sec 8; P2 sec 2.2; P4 Table 1 |
| S04 | Depth | 1.12.437 for the binocular test; FG09 eqs 20 to 23 for the 3D stage | Not built | S04 sec 8; P2 sec 2.3, sec 2.4 |
| S05 | Motion | 1.12.382 (motion); 1.12.384 (3D FORMOTION) | Not built | S05 sec 8; P2 sec 2.4, sec 2.6; P4 Table 1 |
| S06 | Object and scene | ART 1 (1.89.21), ART 2 (1.89.25), dART (1.89.23), ARTSCAN | Not built, apart from the reset and shroud gates (OS08, OS13) | S06 sec 8; P2 sec 2.5; P3 sec 1, sec 6 |
| S07 | Matching and search | Fuzzy ART (1.12.275); KG14 match; ARTPHONE (1.12.311) | Overlap, commitment, chunk gate and search counts built with departures; match tracking not built | S07 sec 8; P2 sec 2.7; P3 sec 3 to 5 |
| S08 | Working memory | LIST PARSE (1.12.398); KG14 (1.12.330) | LIST PARSE built with departures; KG14 built with calibrated constants; STORE and lisTELOS not built | S08 sec 8; P1 "Layers and populations"; P2 sec 2.8, sec 2.11 |
| S09 | Chunking and language | cARTWORD (1.12.302); KG14 | cARTWORD built with departures D1 and D3 | S09 sec 8; P1 "Layers and populations"; P2 sec 2.8 |
| S10 | Cognitive-emotional | MOTIVATOR (1.12.395); TELOS (1.12.388) | Not built; kit pieces only | S10 sec 8; P2 sec 2.9; P3 sec 2 |
| S11 | Timing | START (1.12.349); nSTART (1.12.381); BBG (1.12.412) | Not built | S11 sec 8; P2 sec 2.9; P4 Table 1, Table 4 |
| S12 | Navigation | Pilly and Grossberg 2012 (1.12.357) | Not built; the habituative gate is the only kit part used | S12 sec 8; P2 sec 2.10; P3 sec 6.2 |
| S13 | Eye-motor | VITE (1.12.363); LIST PARSE motor (1.12.398) | VITE not built; LIST PARSE motor built with departures | S13 sec 8; P2 sec 2.11; P4 Table 1 |
| S14 | Laminar and thalamocortical | RG01 (1.12.354) for the module; SMART (1.12.348) as the rival | RG01 layers built at print; SMART, YG04 operating point, sLAMINART and spiking not built | S14 sec 8; P1; P2 sec 2.12; P4 Table 3 |
| S15 | Foundations | ART 1 and 2; Grossberg 1976 (1.12.278) and 1988 (1.12.367) | Kit primitives built; no Cohen-Grossberg class | S15 sec 8; P3 sec 1, sec 1.4; P4 "Stability results" |
| S16 | Physiology and rivals | Heeger 1992 (1.12.556); Rao and Ballard 1999 (1.12.574); Potjans and Diesmann (1.12.531) | Not built | S16 sec 8; P2 sec 2.13; P5 sec 2 |

## 2. The canonical module

### 2.1 Fixed terms

Each term is in every printed model of the set or in the RG01 circuit lamina builds. The table gives its printed form, its status in print, and its status in lamina (P1 "Fixed terms").

| Term | Form | Printed in | Status |
| --- | --- | --- | --- |
| Thalamic drive to layer 4 pyramids | Driving, inside the bracket with eta+ x | RG01 eq 17, p. 24 | Printed; built |
| Layer 4 pyramid shunt | Shunt with on-centre eta+ x and off-surround f(sum W+ m) | RG01 eqs 17, 18 | Printed-in-form (W+ unprinted); built |
| Layer 4 interneuron from layer 6 | Additive eta- x | RG01 eq 19, p. 24 | Printed; built |
| Layer 4 to layer 2/3 | Rectified [y]+ with lambda 1.5 | RG01 eq 20, p. 25 | Printed; built |
| Layer 2/3 bipole and disynaptic inhibition | H F(z); interneuron s with T- | RG01 eqs 20, 21 | Printed; built at K = 2 with digitised H, W+ and W- |
| Layer 2/3 to layer 6 | Folded feedback phi F(z) | RG01 eq 14, p. 23 | Printed; built |
| Layer 6 shunt | Drives alpha C, phi F, V21 x(V2) and attention; equilibrium x = P/(1 + P) | RG01 eqs 14, 15, p. 23 | Printed; built as `EquilibriumLayer` |
| Layer 6 to LGN gain | A on-centre, B off-surround | RG01 eqs 4 to 7, pp. 20 to 21 | Printed; built |
| Attention into layers 6, 2/3 and V2 layer 6 | Gaussian input, SD 1.5 | RG01 pp. 25 to 26; eqs 14, 20 to 22 | Printed in form (formula unprinted); built with an engineered formula (P2 Lm11) |
| Inter-area feedforward and feedback | V1 F(z) to V2 layer 6 (V12(6) = 1) and layer 4 (V12(4) = 5); V2 layer 6 to V1 layer 6 (V21 = 1) | RG01 eqs 14, 22, 23 | Printed; built |

The constants C1 = 1.5 and C2 = 0.075 in the LGN gain belong to RG01 eqs 6 and 7, as stated above.

### 2.2 Per-instance parameters and per-area variation

The per-instance parameters are the values that change between areas and models (P1 "Per-instance parameters"; P1 "Per-area variation").

| Parameter | Values in print | Status |
| --- | --- | --- |
| Layer set (layers 5, 3B, 1) | Layer 5 in SMART and the 2021 text; layer 3B in Fang 2009, sLAMINART and 3D LAMINART; layer 1 a route only | Printed per model |
| Layer 6 to layer 4 operating point | RG01 eta+ 2.1, eta- 1.5; YG04 eta+ 0.15, gamma 0.6, W- = 0.67 W | Printed; RG01 W+ and W- unprinted |
| Hill on the layer 6 to 4 path | mu 2, nu 1.1, n 6 (RG01 eq 16); linear (GW2001 eqs 20, 21) | Printed in RG01 |
| Layer 6 and layer 4 time constant | delta_C 0.25 for layer 6 (eq 14). For layer 4 (eq 17) S14 sec 4.1 gives 0.25 and S02 sec 5.2 says the value is not repeated on p. 24 | Printed for layer 6; layer 4 value not confirmed |
| Layer 2/3 constants | delta_z 0.0125, lambda 1.5, psi 0.5, a_excit 3; delta_s 2.5, a_inhib 0.5 | Printed |
| Layer 6 constants | alpha 0.5, phi 2, V21 1, V12(6) 1, V12(4) 5 | Printed |
| Attention | SD 1.5; peak 0.05 (Fig 2), 0.02 (Figs 4, 5) | SD and peak printed; formula unprinted |
| Thresholds and Gamma | Gamma 0.2 (the F threshold) | RG01 eq 13, pp. 13 and 23 (P1 per-instance table) | Printed |
| Orientation count K | K = 2 in print; K = 12 in lamina by RDR-101 | Printed at K = 2 only |
| Cell model | Rate (RG01, cARTWORD, LIST PARSE, KG14); spiking (SMART, sLAMINART, Potjans) | Both printed; kit is rate only |
| Habituative gate on the layer 6 to 4 path | SMART habituative synapse (Table 2) | Printed in words; absent in RG01 |
| Reset | SMART nonspecific burst; KG14 eq 11 with threshold 0.2; cARTWORD none | Printed |

The layer 4 driver varies most between areas. It is thalamus in V1, layer 2/3 in RG01's V2 (eq 23) and the pulvinar in SMART's V2 (P1 "Per-area variation"). The horizontal reach of layer 2/3, the presence of layer 5 and the presence of layer 3B also differ between the models. No single held area has all three (P1 "Per-area variation").

The role-kernel use is listed in P1 ("Layers and populations"). The KG14 `Layer6` kernel carries KG14 eq 3, which is the working-memory layer 2 of the paper and not the cortical layer 6 (P1; S08 sec 8).

### 2.3 The layer 6 to layer 4 term

The term has three arms in the printed models. The pyramid arm is the on-centre. It enters layer 4 pyramids inside the excitatory bracket: eta+ x in RG01 eq 17 (1.12.354 eq 17, p. 24), eta+ X6 in YG04 eq 4 (1.12.298 eq 4, p. 15), e F Z in cARTWORD eq 8 (1.12.302 eq 8, p. 453), and e[Y]+ in LIST PARSE eq 2 (1.12.398 eq 2, p. 96). The interneuron arm drives the layer 4 inhibitory cells. It is eta- x into m in RG01 eq 19 (p. 24), and gamma X6 into the interneurons in YG04 eq 2 (1.12.298 eq 2, p. 14). The off-surround arm inhibits layer 4 in one of two ways. It is either the interneuron pool m with the Hill sum f(sum W+ m) (RG01 eqs 17, 18; YG04), or a direct sum over other channels' layer 6 and input terms (cARTWORD eq 8 with the same e; LIST PARSE eq 2 with gain F). S14 sec 4.1 states only the pyramid arm. Its statement that layer 4 interneurons carry the off-surround holds for RG01 and YG04 and not for cARTWORD or LIST PARSE (P1 "The layer 6 to layer 4 term").

| Source | Pyramid arm | Interneuron arm | Off-surround route | Stated role | Status |
| --- | --- | --- | --- | --- | --- |
| RG01 (1.12.354 eqs 17 to 19) | eta+ x, ungated | eta- x into m | Hill of sum W+ m | Modulatory by the authors' wording; the on-centre is weak and inhibited (S02 sec 4.1) | Printed-in-form (W+ and W- unprinted); built |
| GW2001 (1.12.304 eqs 20, 21) | Same shape, eta = 2.0 | Not stated | Linear W+ m | The discussion says the on-centre is inhibited down (DoR sec 1.3) | Printed-in-form; claim not pinned numerically |
| YG04 (1.12.298 eqs 2, 4) | eta+ X6 in the shunting bracket | gamma X6 into interneurons | W- Y4 | Modulatory, shown by simulation at this point (Fig 4, p. 10) | Printed; not built |
| cARTWORD (1.12.302 eqs 8, 15) | e F Z | Not separate | e sum (I_k + F_k), same e | Not stated | Printed; built |
| LIST PARSE (1.12.398 eq 2) | e[Y]+ | Not separate | Gain F on (I_k + e[Y_k]+) | Not stated | Printed; built; e and F fitted to human serial recall (S16 sec 2.3) |
| SMART (1.12.348 Table 2, p. 8) | Habituative modulatory synapse to layer 4 | Driving to layer 4 interneurons | Layer 4 interneurons | Modulatory by label | Printed in words; no rate form; not built |
| 2021 review (1.12.301 secs 4.3, 4.4) | Verbal | Verbal | Verbal | Modulatory by statement | Unprinted |
| Douglas and Martin 2004 (1.12.503 sec 7) | Wide arbor combined with thalamic afferents | Not stated | Not stated | Modulatory or driving, not decided by the paper | Unprinted |
| Harris and Shepherd 2015 (1.12.542 sec 10 c) | Excitatory, called weak in rodent | Not stated | Not stated | Modulatory or inhibitory, proposed | Unprinted |

The forms agree that every printed on-centre enters layer 4 through a positive term (P1 "The layer 6 to layer 4 term"). They disagree on what the term does at the operating point. The modulatory readings rest on balance, not on a measured sign.

Physiology adds little. Thomson 2010 (1.12.515 sec 6) reports an EPSP of about 0.2 mV from layer 6 onto layer 4 in cat, facilitating, against 0.9 mV for layer 4 to layer 4. The target class is not measured. The Potjans and Diesmann LIF network (1.12.531 sec 3, Tables 3 and 4) prints L6e to L4e at 0.045 and L6e to L4i at 0.106. Its target specificity T = -0.4 sends about 37 percent of layer 6 to layer 4 synapses to interneurons [inferred from the formula in S16 sec 2.2]. That network is a structural reference, not a fit to the RG01 term (P1 "The layer 6 to layer 4 term"; P5 sec 6).

What no print settles is this.

1. The net sign. RG01 leaves W+ and W- unprinted, so the sign of the net path cannot be computed from print. At C = 0, the state of RG01 eq 18 gives y(1 + eta+ x + f(S)) = eta+ x - f(S), with S = sum W+ m. So the sign of the net input is the sign of eta+ x minus f(S) [inferred from eq 18; DoR sec 1.3]. Neither term alone decides it. The modulatory reading holds where eta+ x <= f(S), and the driving reading holds where eta+ x > f(S) [inferred]. The test is a sweep over the layer 6 and layer 4 states the circuit reaches, from several starts. It has not been run. In the RG01 build, 36 of 41 converged starts were off rest (RDR-096, measured; DoR sec 1.3).
2. The operating point. YG04 prints the only modulatory point with a simulated check, but its constants belong to its own equations (P1 "Choices the build must make", item 2).
3. The SMART balance. Its synapse weights and time constants are in Supplementary Table 4, which is not printed (P1 "Layers and populations"; S14 sec 10 item 2).
4. The C1 test does not run on Layer4. The LAMINART build runs the 6-to-4 pair on `EquilibriumLayer`. The `Layer4` kernel has no modulatory slot (DoR sec 1.3; `layer/Layer4.java:33`).

## 3. Projections and interfaces

### 3.1 Handoffs between subsystems

Each row is one handoff the subsystems name. The full data columns are in P2 sec 3. The join column says whether lamina has the join as a `Projection`, a direct call, or nothing.

| ID | Handoff | Data passed | Lamina join |
| --- | --- | --- | --- |
| H01 | S01 to S02: LGN ON and OFF to simple cells | Two arrays per image cell, equilibrium | Direct: `LaminartFrontEnd.lgnShunt` into `LaminartCircuit`. GR95 relay not built |
| H02 | S01 to S03: pooled signal M into the anchoring cell | One rectified array per cell | Direct array hand-off in the lightness package; no `Projection` [inferred] |
| H03 | S01 to S03: luminance and LGN X into FIDO | ON and OFF arrays | Not built |
| H04 | S02 to S03: boundary gate Y per link | One scalar per link, summed over orientation | `LaminartBoundary` to `BoundaryGate`; engineered gains |
| H05 | S03 to S02: surface feedback F1 | Filled-in array, excitatory where boundary input exists | Not built |
| H06 | S02 and S03 to S04: depth planes | Per-plane complex-cell, boundary and surface arrays with allelotropic shift | Not built |
| H07 | S04 to S05: depth ratio alpha | One scalar per V2 boundary location | Not built |
| H08 | S02 to S06: boundary to categories | One array B, three definitions | Not built |
| H09 | S08 to S09: working memory to masking field | One array x_i per item | `Kg14Circuit` built with departures; the layer differs between S08 and S09 |
| H10 | S07 to S09: reset gate to chunk | One gate R_j per chunk | `MatchReset` into `Kg14Circuit`, with engineered tauA |
| H11 | S10 to S06 and S08: value and motivational gates | Arrays over items; dopamine per event | Not built |
| H12 | S10 to S13 and S05: basal ganglia gate | Sustained switch on a state | Not built; the gate is in text only |
| H13 | S11 to S10: Now Print | Driven from D in START, from A in nSTART | Not built |
| H14 | S11 to S13 and S08: AVITEWRITE output | Spectral component, sum per trial | Not built |
| H15 | S13 to S06: eye position and corollary discharge | Binary P_ij (ARTSCAN) or one-hot P (3D ARTSCAN) | Not built |
| H16 | S13 to S12: eye position | None in print | Join missing |
| H17 | S13 to S05: efference copy and corollary discharge | Signed copy to MSTv and MSTd; subtractive heading term | Not built; the two papers give different signs |
| H18 | S14 to S07 and S08: thalamic burst and ACh | Burst in layer 5 and nonspecific arousal; ACh gate | Not built |
| H19 | S14 to S01: LGN feedback | Layer 6 gain A and B | Built as the RG01 gain (Lm13) |
| H20 | S14 to S06 and S07: layer 6 CT and V2 feedback | Modulatory CT synapse; V2 layer 6 to V1 | RG01 direct path built; the layer 1 route is not |
| H21 | S05 to S12: heading | Driving estimate, not printed | Not built |
| H22 | S12 to S07: top-down place to grid | On-centre off-surround attentive match | Described, not simulated |
| H23 | S16 to S02, S03 and S14: rival feedback | Subtractive predictive feedback | Not built on the predictive side; the ART side is built (MA01 to MA07) |

The S07 mismatch reset into the S06 category stage (P2 OS08; ARTSCAN eqs 37, 38, 45) is partly built. `match/MatchReset` is built, and the category-side inhibition is not (P2 sec 2.5; S06 sec 6).

### 3.2 Feedback classes

The feedback paths fall into classes, each with a sign and a status (P2 sec 4).

| Class | Paths | Sign | Status |
| --- | --- | --- | --- |
| ART top-down matching | Winner template to match (MA02); list chunk read-out to items (cARTWORD eq 13); list top-down sum into layer 6 Y (LP06); layer 2/3 F(z) into layer 6 (Lm08); reset gate into chunk (MA06); match tracking into vigilance (MA08) | Excitatory, read-only, gated; reset inhibitory | Built, apart from LP06 (switched off), the read-out learning (Cw04) and match tracking |
| Attentional priming | Attention into layers 6 and 2/3 (Lm11, Lm12); shroud into object and surface (OS04, OS07); MST gain (MO06); eye gain fields (OS10) | Excitatory, modulatory | Lm11 and Lm12 built with departures (the attention formula is unprinted, O11); the rest not built |
| Corticothalamic | Layer 6 gain to LGN (Lm13); layer 6II to relay and TRN (SM07, SM08); CT to specific thalamus (SM15); nonspecific thalamus to layer 1 (SM11) | Modulatory or driving | Lm13 built; the rest not built |
| Boundary and surface | Boundary gate (BS01); surface feedback (BS02); depth subtraction, pruning and enrichment (D06 to D08) | Inhibitory on diffusion; excitatory feedback | BS01 built with departures; the rest not built |
| Motion | MT to V1 apical (MO03); MST to MT off-surround (MO02) | Excitatory; inhibitory | Not built |
| Predictive rival | Layers 5 and 6 to superficial layers, subtractive (RV06); layer 1 inhibitory cells (RV07); Rao and Ballard level 2 (RV09) | Inhibitory and sign-mixed | Not built; this is the side of C3 that lamina does not build |
| Layer 6 to layer 4 | Pyramid and interneuron arms (section 2.3) | Driving in form; the net sign is open (C1) | Lm01 built at print; net sign open |

C3 is the feedback-sign question. LAMINART builds excitatory top-down expectation through layer 6, and the subtractive class is not built (P2 sec 5 item 4; S16 sec 8).

### 3.3 Interfaces no paper prints

Some interfaces the build needs are not in any held print. P2 sec 6 gives each one with its locator. They are I01 to I30. They group as follows. The depth index, the plane count and the allelotropic shift are I01 and I02. The across-depth falloff and the obligate constants are I03 and I04. The W+ and W- kernels, the cross-orientation H and the net sign are I05 to I07, and the attention formula is I08. The SMART constants, the TRN equation, the layer 1 equation, the layer 5 population outside SMART, the layer 5 burst rule and the CT synapse are I09 to I14. The motion layer map and the basal ganglia gate on LIP are I15 and I16. The VITE GO chain, the eye-position units, the KG14 top-down path and the dopamine learning sites are I17 to I20. The identity engineering, the attention reset and the AVITEWRITE spectral form are I21 to I23. The interpositus gate, the heading term and the location signal to layer 4 are I24 to I26. The threshold-linear grid gate, the dopamine LTM with its Ca spike, the integrate-and-fire readout and the saturation of the habituative gate are I27 to I30. Several of these are the same missing print seen from two subsystems.

## 4. Learning, matching and search

This section says what the kit hosts exactly, what it hosts in form only, and what it does not host. The printed laws are those of P3 sec 1 to 5, with the kit classes named in P3 sec 6.1.

### 4.1 Hosted exactly

| Law | Lamina class | Status |
| --- | --- | --- |
| KG14 eq 12 instar, alpha = 0.001 | `InstarLaw` with the KG14 constants and Hill gate (gamma 0, n 2, h2 = 0.5625) | Built at print (P3 sec 1.1; `Kg14Circuit.java:190-194`) |
| LIST PARSE eq 6 instar, h1 = 2 | `InstarLaw` with the gate of the rectified chunk activity, n 3, half point 1e-5 | Built with departures: the gate is of the rectified activity (P3 sec 1.1; P2 LP01) |
| LIST PARSE eq 8 outstar | `OutstarLaw` with a Hill gate of [C]+ | Built with departures, as above (P3 sec 1.2; P2 LP02) |
| KG14 eq 7 habituative gate, eps .01, lambda .1, mu 3 | `Habituated`, `GateSet`, `Kernels.habituativeRate` | Built at print (P3 sec 1.4; P4 Table 3) |
| Fuzzy AND overlap match with L1 normalisation (ART 1 eq 47 two-thirds rule; Fuzzy ART eq 6) | `MatchKind` OVERLAP, `MatchReset.matchOf` | Built with departures: normalised template, engineered gain 1 - H (P3 sec 3.1) |
| ARTPHONE eq 14 decay by the reset gate | `MatchReset.java:265-266` | Built with departures: psi = 1, tauA = 1/32 (P3 sec 4) |
| KG14 eq 11 per-chunk reset (identity path) | IDENTITY kind, `IdentityTags` | Built with departures: continuous m = 1 - H mu, engineered exponent 8 (P3 sec 2.3, 3.1) |
| Commitment blend and fast commit | `Commitment`, `CommitParams` | Built with departures, engineered (P3 sec 3.2) |
| Chunk search counts | `SearchLearner`, SHUT 0.05 and RESET 0.01 | Built with departures, engineered (P3 sec 3.3) |

### 4.2 Hosted in form only

A law is hosted in form when the kit term has the same right-hand side with a different constant, a different gate, or a fold of a constant into the rate. The table states what differs.

| Law | Lamina host | What differs |
| --- | --- | --- |
| ART 1 eq 22 instar (1.89.21 eq 22) | `InstarLaw` with L = d/h | Matches at L = d/h. ART 1 needs L > 1 (1.89.21 Table 1 p. 89). The printed sets give L = 1 and 1/2, so the constraint is not met by any printed set (P3 sec 1.1, 1.3) |
| ART 2 eq 16 outstar (1.89.25) | `OutstarLaw` with a binary gate, target p | Same shape. The gate is binary, not Hill |
| ART 2 eq 17 instar (1.89.25) | No instar host; same right-hand side as eq 16 | Index order of z differs; the bracket is p_i - z, not (1 - W) x_i (P3 sec 1.2) |
| 1976 Part II eq 11 outstar (1.12.286) | `OutstarLaw` shape | Linear gate; rejected (section 6, G1) |
| DIRECT eqs 14, 21 (1.89.2) | `OutstarLaw` with a2 = gamma delta, Y = r/delta | Rescaling is exact. The gate is linear and rejected (P3 sec 1.2; P5 G1) |
| Navigation eqs 8, 13 (1.12.357) | `InstarLaw` with a = lambda_w/(1 - Gamma) = 0.0133 | The divisor folds into the rate exactly. The gate is threshold-linear, rejected by the n >= 1 guard (P3 sec 6.2; P5 G2) |
| Grossberg 2013 eqs 3, 4 (1.12.373) | `OutstarLaw` and `InstarLaw` with a Hill gate | M is unprinted; the gate is a Hill [inferred] (P3 sec 1.1, 1.2) |
| nSTART eqs 5, 6, 13, 22 (1.12.381) | `GateSet` with the rate on eps and lambda | Matches with mu = 0; eps 0.5, lambda 2.5 or 10 (P4 Table 3) |
| MOTIVATOR eqs 5, 34, 35 (1.12.395) | `GateSet` | Matches with mu = 0; the rate 1/200 enters eps and lambda (P4 Table 3) |
| Transient habituation (1.12.384 A6; 1.12.382 A4; 1.12.332 eq 11) | `GateSet` with lambda = rate times K2 | Matches with s = x. The three papers print different pairs (open decision O48) |
| lisTELOS transmitter (1.12.404 eqs 19, 23) | `GateSet` with mu | Matches under s = (S)^2 [inferred] (P4 Table 3) |
| sLAMINART contour gate (1.12.438 eq 36) | `GateSet` | Matches with s = G [inferred]; under S04 revision (P4 Table 3) |

### 4.3 Not hosted

These laws have no kit host. The gap that would host each is in section 6.

| Law | Printed form (locator) | Gap |
| --- | --- | --- |
| pARTSCAN eq 22 outstar | dW_ij/dt = a [U_i]+ (f(O_j) - W_ij); gate linear on the item side, target a computed slab (1.12.501 eqs 22, 23) | G1 and G12; rate a unprinted |
| ARTSCAN eqs 46 to 48 | Double-gated instar (1.12.392 sec 3) | G11 |
| dART eqs 36, 48 | Threshold law on tau (1.89.23 sec 3) | G5 |
| ART 2 F1 levels and L2 norms | Eqs 4 to 9 (1.89.25); orienting r eqs 20, 21 | G10 |
| ART 3 pools and reset node | Eqs 1, 2, 9, 30 to 46 (1.89.22) | G10 |
| ARTMAP and Fuzzy ARTMAP | Eqs 36 to 40 (1.12.315); eqs 34 to 36 (1.89.35) | G9 |
| ARTPHONE eq 12 Euclidean ratio | m = sqrt(sum (I_i + w_i)^2) / (|I| + |w|) (1.12.311) | Not built; lamina's SHAPE is engineered |
| START eq 8 | dz/dt = alpha_z f(x) Y (-z + N) (1.12.349) | New law record needed (P4 "Timing decisions", item 6) |
| nSTART eq 24 | dz/dt = 2 g (-z + 2N) (1.12.381) | Needs a definition of g, which the extracts do not give [inferred] (P3 sec 6.3) |
| BBG eqs 2, 13; MOTIVATOR eqs 8, 9, 36 to 42, 44; TELOS eqs 52, 53, 55 | Dopamine-gated outstar and instar, with burst and dip | G6 |
| MOTIVATOR eqs 25 to 27; BBG eqs 11, 12 | Ca2+ spike with threshold and depletion | G7 |
| Grossberg 1976 eq 6 instar | Linear gate with no competition | G1 |
| SMART eq 7 | Spike-triggered depletion; not a rate form (1.12.348 p. 29) | Spiking; out of kit scope by record (DoR sec 5 gap 12) |
| Cohen-Grossberg eqs 13 to 18 (1.12.367) | Liapunov function; no class | No class; section 5.3 |

### 4.4 Match tracking

Match tracking raises vigilance after a predictive error. The one printed continuous form is ARTMAP eq 40, d rho_a/dt = (rho_bar_a - rho_a) + gamma R r^c_a, with gamma much greater than 1 and no printed epsilon (1.12.315 eq 40, p. 584). Its discrete limit is Fuzzy ARTMAP eq 36, which raises rho_a to slightly above the match (1.89.35 eq 36, p. 704). Neither constant is printed (P3 sec 5.2). The map field they need is not built, and grep over `cortical/` finds no match-tracking, ARTMAP or map-field code (P3 sec 5; S07 sec 8). Vigilance in lamina is a fixed rho in [0, 1] (`match/MatchParams.java`). SMART's vigilance appears in words only. Its ACh gate is a gain on the layer 5 AHP through eq 28, with tau_r = 5 ms and tau_f = 6 ms, and it is not a threshold (P3 sec 5; S07 sec 4.3). The S07 results of Fuzzy ARTMAP depend on match tracking, so a build without it cannot reproduce them (P3 sec 5).

### 4.5 Gated learning: teacher and dopamine

Lamina has one teacher path. It is the identity path of KG14's supervised reset. `IdentityTags` holds a tag per chunk, and the IDENTITY kind of `MatchReset` computes the identity match from it. `Commitment` completes a chunk's commitment when a trial tags its winner (P3 sec 2.3; S07 sec 8). The path is engineered (RDR-100, lamina-63u; S07 sec 8). The dopamine-gated laws have no class in the tree (P3 sec 2.1; S10 sec 8).

| Family | Gate | Lamina status |
| --- | --- | --- |
| MOTIVATOR eqs 8, 9 (1.12.395 p. 52) | Burst D1 and dip D2 into the rate, with decay (B + D2) W | Not built |
| MOTIVATOR eqs 36 to 41 (pp. 62 to 63) | D1 and D2; decay 2 D2 W with no base rate | Not built |
| MOTIVATOR eqs 42, 44 (p. 64) | Burst N1 and dip N2 on the value and Z traces | Not built |
| BBG eqs 2, 13 (1.12.412 pp. 13, 15) | Signed teacher N+ and N- from the deviation D - Dbar | Not built |
| TELOS eqs 52, 53, 55 (1.12.388 pp. 18 to 25) | Burst N and dip Nbar | Not built |
| START eq 8 (1.12.349) | Teacher N = [f_C(D) - E - epsilon]+ | Not built |

The dopamine decay conflicts within MOTIVATOR. Eqs 8 and 9 decay with (B + D2) W, and eqs 36 to 41 decay with 2 D2 W (P3 sec 2.2; P4 "Time scales", Table 1). B is printed in no paper, and the companion article that would settle it is not held (P3 sec 2.2; P4 "Timing decisions", item 7). The three value models also name different teaching signals. MOTIVATOR uses N1 and N2, BBG uses N+ and N-, and nSTART uses the Now Print N, which START drives from D and nSTART drives from A (P3 sec 2.1; H13).

### 4.6 Choice and search

The choice functions are not built as printed. Fuzzy ART eq 2 is not built as a choice. The overlap match is used in chunk selection, and the chunk field's winner is the choice (P3 sec 3.2). The commitment k_J starts at zero and never decays, and its match is blended as m_eff = (1 - k_J) + k_J m (`match/Commitment.java:121-124`). The search that follows a reset is the chunk field's own. Its counts are engineered, and the printed search order of ART 1 (Theorem 7) is proved for ART 1 only (P3 sec 3.3). The order-of-search bound of 1.12.292 (eq 72) needs the choice parameter M_u of the view stage, which no held extract prints (P3 sec 3.3).

## 5. Time and stability

### 5.1 Time axes that need a choice

The printed rates and constants do not share one time axis. Table 2 of P4 lists each pair that cannot be put on one axis without a choice. The rows below are the ones that bear on a build.

| Axis | What the prints say | Why a choice is needed | Locator |
| --- | --- | --- | --- |
| Spectral timing | START's spectrum reads in an implied 1000 ms unit; nSTART's rates are in ms | START's fast end is about 17 times nSTART's, and its slow end about 130 times; the two do not share one scale | P4 Table 2; S11 sec 9.1 items 4, 7 |
| LIST PARSE and START | LIST PARSE is 1 unit = 100 ms, printed; START 1000 ms | A stage shared by both needs a conversion. LIST PARSE's inter-onset interval of 500 ms is printed | P4 Table 2 |
| VITE | Alpha 30 with no unit; LIST PARSE motor decays per 100 ms | The lamina motor side runs in LIST PARSE units. No VITE class exists to test the conversion | P4 Table 2; S13 sec 5.2 |
| Motion | 382, 384 and 332 print rates per model time unit; 332 names dt = 0.001 s; pursuit step 1 ms, assumed | A comparison with LIST PARSE or with 332's frame rate needs a conversion; none is printed | P4 Table 2; S05 sec 5.1 |
| Shroud gates | dARTSCAN gates 9e-8 to 2e-6; 3D ARTSCAN gate 1e-5; transient rates 1 and 10 | The gate recovery rates are five to eight orders below the transient rates [inferred from the coefficients]; the unit must be set before the two are coupled | P4 Table 2; P4 "Timing decisions", item 18 |
| ARTPHONE | Gate window tau = 350 ms; integrator clock not printed | The gate is in ms and the integrator is not | P4 Table 2 |
| Grid | Stripe width sigma = 0.07 s; Euler step 2 ms | Width in seconds, step in milliseconds | P4 Table 2 |
| KG14 and LIST PARSE chunk fields | KG14 time scale 4 with no unit; LIST PARSE decay .1 per 100 ms | The two chunk fields do not share a unit | P4 Table 2 |
| pARTSCAN alpha | Integrator alpha about 0 (eq 17); outstar alpha 0.0046 (eq 24); one symbol | A build names them apart; the discrete step has no printed time unit | P4 Table 2; P4 "Timing decisions", item 19 |
| MOTIVATOR | dt 0.00033 with no unit and no integration method; LTM prefactors 1/5, 1/10, 1/300 | Cannot be converted to seconds from the paper | P4 Table 2 (unit); P4 Table 3 (method) |
| RG01 laminar multipliers | delta_z 0.125 in 2000 and 0.0125 in 2001 | A version difference of a factor of ten | P4 "Timing decisions", item 20; S02 sec 4.2 |
| Auditory front end | ARTSTREAM window 5 ms and sample step 0.125 ms; SPINET per-sample constants | Two front ends with two units | P4 Table 2; P4 "Timing decisions", item 21 |
| AVITEWRITE delta t | 0.06, or 0.055 in Table 3 | A spectral delay, not an integrator step | P4 Table 2 |

The transient habituation pairs in the motion papers differ by a factor of 33 in eps, between 1.12.332 and 1.12.382 (P4 "Timing decisions", item 17). A build takes one pair with its model and names it.

### 5.2 Integrators and step bounds

The kit integrates by forward Euler. Each term writes `next = cur + dt f(cur)` in the loop that computes f (P4 "Integrators and step sizes"; P5 sec 7). The guard against an unstable step is `layer/RateCheck.java`. Its Euler limit is 2 (`:22`), its shunt bound is 1.5 (`:21`), and its decay bound is gate times (decay + e P + 2 Q) over the time scale (`:33-34`). The guard is off unless `-Dlamina.cortical.rateCheck=true` (`:20`) (P5 sec 7, verified). The printed methods differ. YG04 uses forward Euler with a step of 0.0002 s, the motion model 332 uses forward Euler with 0.001 s, the grid model uses forward Euler with 2 ms, START uses LSODA, nSTART and the cerebellar model use fourth-order Runge-Kutta, and Potjans and Diesmann step at 0.1 ms. Many papers print no step at all, including SMART, BBG, MOTIVATOR and TELOS (P4 Table 3). A build that uses a printed step checks the guard against its own rates.

### 5.3 Stability results and their reach

| Result | Locator | What it states | Reach over lamina |
| --- | --- | --- | --- |
| Cohen-Grossberg Liapunov function and dV/dt <= 0 | 1.12.367 eqs 13 to 18 (S15 sec 4.7) | Liapunov V (eq 14), symmetry and monotonicity (eqs 15 to 17), dV/dt <= 0 (eq 18). The a, b, c and d functions are not printed in any held paper; eq 22 uses an undefined T_ij; eq 49 has a suspected sign error | Covers no lamina circuit. No class is a Cohen-Grossberg system. The shunt is a special case only under a symmetry the kit does not check [inferred] |
| Cohen-Grossberg 1983 source | Not held (S15 sec 10 item 3) | Its eq 21 cannot be checked | None |
| ART 1 Theorem 5 and Corollary 1 | 1.89.21 eq 101, p. 95 (S15 sec 4.8) | Finite-trial convergence and subset recoding. Not a Liapunov result. The round 1 claim that it is one is wrong (S15 sec 9 item 6) | Applies to the discrete ART 1 algorithm, which no lamina circuit implements |
| ART 1 L > 1 for the instar asymptote | 1.89.21 Table 1 p. 89 (S06 sec 4.6) | z = L/(L - 1 + |I|) needs L > 1 | Not met by the printed kit sets (L = 1 and 1/2). The competitive term takes x_k itself, not h(x_k), so this is not a stability proof for the kit law [inferred] |
| Euler guard | `RateCheck.java:20-22, 33-34` | Stability of an explicit step | Covers only the rates the guard is run on, and only when it is switched on. The YG04 step of 0.0002 s and the motion step of 0.001 s need checks |
| Shunt equilibrium | 1.12.367 eq 93, p. 34 (P5 sec 2) | Steady state of the shunt | Unit check not read. `Kernels.shuntEquilibrium` is the zero of `shuntRate` (DoR sec 2.1); this is a steady state, not a stability result |

No timing circuit (START, nSTART, MOTIVATOR, BBG) has a printed Liapunov function, and none is built (P4 "Stability results"). A build that claims stability for any circuit states the argument itself.

### 5.4 Adaptive timing

The timing models differ in the choices that change behaviour: the spectrum, the learning law, the source of the Now Print, the dip signal and the dopamine gate (P4 Table 4 lists them). START has 80 channels with rate 10.125/(0.0125 + j). nSTART has 20 channels with rate 5.125/(0.0125 + 15(j + 1)) (P4 Table 1). The START endpoint of 0.0025 in the text is not reached with 80 channels; it needs j near 4050 (S11 sec 9.2 item 1). The START half-saturation is 0.0 in the caption, which makes its sigmoid a step (P4 "Timing decisions", item 3). The learning-law decisions are in section 8.2.

## 6. Kit changes, ranked

The table ranks the gaps of P5 sec 1 (G1 to G27). The ranking favours the smallest change that opens the most printed laws, then the subsystems that depend on it. G2 is not a gap. P3 sec 6.2 lists the navigation gate with its divisor as a gap. P5 G2 calls the divisor a parameter note: it is a constant that folds into the learning rate, a = lambda_w/(1 - Gamma) = 0.0133 (P2 I27). P5 line 115 still says "this is a gap" for the same divisor, which disagrees with P5 G2 inside P5 itself; the owner of P5 should correct that line. This document follows P5 G2. The table marks whether a K-numbered record is needed. Under CLAUDE.md ("Kit changes"), a change to a kernel, term or layer needs a K-numbered record in its RDR, and it must leave existing circuits bit-identical. DoR sec 6 rule 16 extends this to a learning law, a batch above 1 or a staged step.

| Rank | Gap (P5 sec 1) | Smallest change | Subsystems unblocked | K-record |
| --- | --- | --- | --- | --- |
| 1 | G1 linear gate for outstar and instar | Admit n = 0 in the guards of `InstarLaw` (line 79) and `OutstarLaw` (line 68), and call `Kernels.rectified` when n = 0 (lines 118 and 99). Relaxing the guard alone gives wrong values | S06 pARTSCAN outstar (with G12); S13 DIRECT; S10 MOTIVATOR eqs 6, 7; S12 navigation (with G2 folded); 1976 eqs 6, 11 | Yes |
| 2 | G3 inhibitory coefficient on the shunt | Overload `Kernels.shuntRate` with the inhibitory x coefficient; the seven-argument form delegates with 1 | S01 and S05 (motion inhibition); S09; S10 (KG14 E) | Yes |
| 3 | G4 two inhibitory floors | Covered by G3 if the inhibitory term takes a list of floors | S05 (382 A16, 384 A21, 382 A10, 382 A17) | Yes, with G3 |
| 4 | G16 layer 4 modulatory slot | Add a modulatory argument to `Layer4`, as `Layer6` has. Needed only if the C1 sweep favours a modulatory reading | S14 layer 6 to 4 term, all three arms | Yes; conditional on C1 |
| 5 | G12 target-source argument | Add a target-source argument to the instar and outstar records | S06 ART 2 eq 17 instar; pARTSCAN eq 22 target | Yes |
| 6 | G14 gate on activity | A gate-on-activity term that the match and reset code can call, in place of the hand-written gate at `MatchReset.java:246-266` | S07 (SMART reset, ARTPHONE reset); DoR gap 3 | Yes; form decided first (ROADMAP item 6) |
| 7 | G13 shroud-gated integrator | A shroud-gated integrator and its reset | S06 (ARTSCAN view, pARTSCAN); S05 full build | Yes; unit decided first (P4 Timing decision 18) |
| 8 | G26 batched lattice filling-in | A gated-Laplacian pathway term, or a batched `SurfaceFillIn`. A batch-1 run does not need it [inferred] | S01 and S03 | Yes |
| 9 | G15 gated dipole | A dipole term with the gate chosen by ROADMAP item 6 | S10 (CogEM, MOTIVATOR, TELOS); S03 shroud | Yes |
| 10 | G27 commitment law outside `InstarLaw` | Keep the wrapper and name it a departure. Folding it into `InstarLaw` is the larger change | S07; S09 | No, if named as a departure |
| 11 | G5 threshold law (dART) | A threshold term type with its tau. The L bound is a parameter-set check (O33), not a new term | S06; S07 | Yes |
| 12 | G9 match tracking and map field | A vigilance state raised by the map-field reset, with the map field as a second module | S07 (Fuzzy ARTMAP, ARTMAP) | Yes |
| 13 | G21 delay term | A delay buffer on the `Projection` | S14 (YG04 and sLAMINART delays) | Yes |
| 14 | G18 subtractive top-down term and error units | A subtractive top-down term and an error population. Needs the C3 decision first | S16 rival accounts | Yes |
| 15 | G19 divisive normalization feedback | A feedback term over a pool. The steady state exists in `Kernels.shuntEquilibrium` | S16 (Heeger 1992) | Yes, for the network term |
| 16 | G6 dopamine-gated LTM | A dopamine-gated outstar or instar term with its own rate, after G1 | S10; S11 (nSTART eq 24, BBG eq 13) | Yes |
| 17 | G7 Ca2+ spike with threshold and depletion | A stateful term with threshold and depletion; MOTIVATOR's form is recommended | S10; S11 | Yes |
| 18 | G10 ART 2 F1 levels and ART 3 pools | Two term types for the F1 levels and the transmitter pool. The L1 choice stays a named departure | S06 | Yes |
| 19 | G11 pre and post product gate | A learning term gated by a product of pre and post signals | S06 (ARTSCAN eqs 46 to 48) | Yes |
| 20 | G17 layer 5 role | A role kernel for layer 5, after the DoR's layer 5 record (ROADMAP item 14) | S14; S04 (layer 3B is separate) | Yes, after DoR decision |
| 21 | G23 VITE circuit with GO function | A VITE circuit with the GO function as a term; the closed forms are the acceptance tests | S13 | Yes |
| 22 | G24 grid, place, stripe and ring parts | A stripe Gaussian term, a ring attractor and a path-integration input | S12 | Yes |
| 23 | G20 learned horizontal gate (hGRU) | A learned-gate term the kit does not have | S16; not a priority | Yes |
| 24 | G22 oscillation and coherence | A measurement module; the rate kernels carry no oscillatory state | S14; S16 | No; a measurement, not a kit term |
| 25 | G8 integrate-and-fire and spiking | Out of kit scope by record (DoR gap 12); a spiking layer would be a new module | S11 (BBG eq 14); S12 | Decision by record |
| 26 | G25 per-member weights (K4) | Deferred by record (DoR gap 9). No current circuit learns at batch above 1 | Learning circuits at batch above 1 | Deferred by record |

Of the 26 entries, 21 need a K-numbered record before code changes. G8 needs a record decision, and G17 needs the DoR's layer 5 decision first. G22 and G27 need no record when done as stated. G25 is deferred.

The engineering debt that is not a gap in the law sense is listed in P5 sec 1 and DoR sec 5: the shunt step body is duplicated across `Layer4`, `Layer23` and `Layer6` (DoR gap 6), and the Gaussian and bipole kernels are built in four places (DoR gap 7). Neither blocks a subsystem.

## 7. Build order

The order follows the handoffs of each subsystem and the dependencies in P5 sec 1. P5 sec 4 gives the table for each step: the handoffs it needs (H ids, section 3.1), the unprinted interfaces it must define (I ids, section 3.3), the kit prerequisites (G ids, section 6), the acceptance figure, and the design-of-record or ROADMAP item it agrees or disagrees with. A step is accepted when its figure is reproduced at its printed setting, or when the departure is recorded (P5 sec 4).

| Order | Step | Handoffs (H ids) | Interfaces to define (I ids) | Kit prerequisites (G ids) | Acceptance figures | Design of record and ROADMAP |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | S01 front end, BHLAW lightness and LAMINART retina, against 306 | H01 (LGN into S02, built); H02 (M into anchoring, direct array); H03 (FIDO inputs, not built, deferred); H19 (LGN feedback, built) | I30 not needed; the GR95 relay against the RG01 linear choice (H01) is a decision | G26 for batched lattice filling-in | 306 Fig 7 ratio 0.94 against 0.67; 306 Fig 9 about 1.7 log units | ROADMAP item 15 (lightness as layers, deferred) agrees |
| 2 | S02 boundary, RG01 at print, with the layer 6 to 4 sign sweep | H19; H20 (direct path built, layer 1 route not); H23 (rival sign, not built on the predictive side) | I05 (W+ and W- kernels from Figs 7 and 8); I06 (cross-orientation H at K = 2); I07 (net sign, needs I05); I08 (attention form) | G3 if the sweep needs an inhibitory coefficient other than 1; I05 kernels | RG01 Figs 1 to 4 (qualitative); the sign sweep of DoR sec 1.3 | ROADMAP item 1 (C1 sweep) is this step; item 4 (layer 4 modulatory term) depends on it; DoR sec 1.3 displayed equation disagrees with the print (P1 table) |
| 3 | S03 surface, 437 filling-in against the step 2 boundary | H04 (boundary gate, built with departures); H05 (surface feedback, not built); H03 (FIDO, not built) | I01 (depth index, shared with S04) only if the depth stage is joined | G26 (batched); G15 for the shroud | 437 targets (S03 sec 7) | ROADMAP item 12 (batched filling-in) and item 17 (shroud, G13) agree |
| 4 | S04 depth, binocular test on the 437 base | H06 (depth planes, not built); H07 (depth ratio, not built) | I01 (depth index and plane count); I02 (allelotropic shift unit); I03 (across-depth falloff, unprinted); I04 (obligate constants: FG09 eq 21 and 1.12.527 eq 33 disagree in source) | G3; G15 | Disparity filter eq 43 (S04 sec 8.2); the Smallman and McKee slope of about 1, data not held | Not in the ROADMAP; a new item would be needed |
| 5 | S08 working memory: LIST PARSE constants and the KG14 readout | H09 (KG14 item activity into masking field, built; layer differs from S09, see section 8.2 O24); H10 (reset gate to chunk, built with engineered tauA) | I19 (KG14 top-down path, printed only in words); I21 (selection exponent 8 and readout threshold 0.1, engineered) | G1 (outstar gate) for the LIST PARSE linear outstar | LIST PARSE Fig 15 intervals 4.1 to 4.4 against 6.7 to 9.4 (the printed decay .1 does not reproduce); KG14 readout costs at 205, 1,099 and 3,609 chunks | ROADMAP item 2 (done) and item 3 (next); DoR gap 5 records the FP32 change |
| 6 | S09 chunking and language, cARTWORD at print | H09; H10 | I19 | None beyond built pieces | cARTWORD resonant wave order, Figs 3, 5, 6, 7 (qualitative) | ROADMAP item 3 (laminar resonance) is this step's subject |
| 7 | S05 motion, minimal build (barber pole, then motion capture) | H17 (efference copy to MSTv and MSTd; signs disagree between 1.12.340 and 1.12.285); H21 (heading, not built) | I15 (motion layer map beyond the Fig 7 labels); I16 (g_BG gain switch, text only); I25 (heading and corollary discharge) | G3 or G4; G13 for the view integrator if the full build is wanted | 382 Figs 10 and 11 (barber pole, motion capture) | Not in the ROADMAP; P4 Table 2 and decision 18 set the shroud rate unit first |
| 8 | S07 match: match tracking and map field | H10 (built); H08 (boundary to categories, not built, needed by S06) | I21; I22 (no reset on layers 6 and 4 in LAMINART) | G9; G14 for the reset gate | S07 sec 7 figures; ARTMAP eq 40 with gamma unprinted, so the first build records a calibration | ROADMAP item 6 (gate-form decision) and item 8 (gate-on-activity reset) are this step's decisions |
| 9 | S06 object and scene: ART 2 F1 and ARTSCAN view gates | H08 (three boundary definitions, see section 8.2 O20); H15 (eye position as binary P_ij, not built) | I18 (eye-position units); I30 (3D ARTSCAN saturation 1.5 against the kit's 1) | G5, G10, G11, G12, G13 | ART 1 eq 101 p. 95 for finite-trial convergence (a convergence test, not a stability test) | Not in the ROADMAP |
| 10 | S13 eye-motor: VITE at alpha 30 with the GO function, then the LIST PARSE motor | H14 (AVITEWRITE output, not built); H15 (eye signal, not built) | I17 (VITE GO chain, eqs 5 and 6 unimplemented; saccade GO in Kuperstein 1986, not held); I23 (AVITEWRITE power law, not Gaussian) | G1; G23 (VITE circuit itself); ROADMAP item 5 (shared step body) as a prerequisite | 560 ms, rescaled profiles (1.12.363 Fig 19); closed forms A11 to A19; duration identity B15 | ROADMAP item 10 (VITE and DIRECT) agrees on the order and does not mention the outstar gate (G1); see the VITE citation in section 9 (DR24) |
| 11 | S10 cognitive-emotional: dopamine-gated LTM, Ca2+ spike, gated dipole | H11 (value and motivation gates, not built); H12 (basal ganglia gate, not built) | I20 (dopamine learning sites, no equation in 1.12.379); I28 (dopamine LTM and Ca spike, no kit term) | G6, G7, G15 | TELOS Table 3 p. 49 (saccade 79 ms and the four other latencies); qualitative for MOTIVATOR | ROADMAP item 7 (gated dipole) and item 16 (CogEM, then one circuit) agree |
| 12 | S11 timing: spectral timing (START, nSTART) | H13 (Now Print, two sources, see section 8.2 O32); H14 (AVITEWRITE, not built) | I24 (interpositus gate, nuclear equation absent); I29 (integrate-and-fire readout, no kit term) | G6, G7, G8; the unit and channel choices of P4 Table 2 and decisions 1 and 2; the step choice of P4 decision 11 | START spectrum (S11 sec 7); the rate endpoint 0.0025 is unresolved | ROADMAP item 11 (spectral timing) agrees on the order. No ROADMAP item places the rest of S11 (P5 sec 5) |
| 13 | S12 navigation: threshold-linear grid and place weights | H22 (top-down place to grid, described not simulated); H16 (eye input to path integration, a join missing) | I27 (threshold-linear learning gate with the 1/(1 - Gamma) divisor) | G24; G8 for the spiking variant (not required for the rate build; G2 is a parameter note, section 6) | Grid score 1.41 at 35 cm (1.12.357 Fig 5a); 2007 targets 10 of 25 and 25 of 25 at 40 to 52 cm (1.12.310 sec 6) | Not in the ROADMAP (P5 sec 5) |
| 14 | S14 and S16 rival accounts; layer 5 and the layer 1 and TRN populations | H18 (burst and ACh, not built); H20 (layer 1 route of layer 6 CT and V2 feedback, not built); H23 (predictive side, not built) | I10 (TRN equation); I11 (layer 1 equation); I12 (layer 5 outside SMART); I13 (layer 5 burst rule); I14 (CT synapse, words only); I26 (location signal to layer 4 basal) | G16 (layer 4 modulatory slot); G17 after the layer 5 record; G18 and G21 for the rivals | Potjans and Diesmann rates (Table 5 p. 24); Bastos 2020 accuracy (Fig 1B); MMN at 30 to 80 and 135 to 170 ms (SMART Fig 9c, data) | ROADMAP items 4 and 14 agree in part. DoR C2 is not the route the printed RG01 model has (P1 table). S16 is not placed in the ROADMAP (P5 sec 5) |

Steps 1 and 2 are the earliest the stack can be checked against printed figures, and each names a gap above. Step 1 needs G26 for batched runs; a batch-1 run does not need it [inferred]. Step 2 needs G3 only if the sweep uses an inhibitory coefficient other than 1. Step 5 needs G1 for the LIST PARSE linear outstar. Step 6 is the only step whose kit prerequisites are all built. Steps 9 to 14 each need a new term type from section 6.

The ROADMAP has 17 items. P5 sec 5 says the ROADMAP does not place S04, S05, S06, S11 beyond item 11, S12 or S16. Those steps are placed here and marked as not in the ROADMAP. P5 records step 1 as agreeing with ROADMAP item 15. That agreement holds only if item 15 defers the layer form of lightness and not the solver test that step 1 runs against 306 Fig 7 and Fig 9. The DoR does not say which (section 9).

Comparison with P2 (P5 sec 4). P2 has no build order of its own, so P5 compares the handoffs and conflicts. Agreements: items 4, 6, 7, 8, 10 and 11. Disagreements, each recorded with both locators and none settled by a paper extract:
1. The KG14 item layer, S09 against S08 (P2 H09; section 8.2 O24). Step 5 follows the code.
2. The motion layer map, 1.12.384 Fig 7 against 1.12.376 ch. 8 (P2 section 5 item 9; section 8.2 O22). Step 7 uses I15.
3. The VITE citation and the DIRECT year (P2 section 5 item 11; DR23, DR24). Step 10 cites 1.12.363 for constants.
4. The boundary definition for S06 (P2 H08; section 8.2 O20). Step 9 takes the S06 document's view.
5. The feedback sign (P2 H23 and section 5 item 4; C3). Step 14 builds only the ART side.

P5 also records dependencies that P2 gives and section 6 does not carry as gaps: I01 (depth index, steps 3 and 4), I18 (eye units, step 9), I24 (interpositus gate, step 12) and I30 (saturation, step 9). These are interfaces, not terms, so they are listed in the table rather than as G entries.

## 8. Decisions

### 8.1 Decisions of record

These are taken, in the subsystem documents, the DoR, the code or the parts. Each locator says where.

1. The boundary build is the RG01 circuit. The 1985 BCS, Ross et al. 2000 and the 2001 developmental model supply constants and kernels, not a second circuit (P6 sec 5.1; S02 sec 2).
2. LAMINART's layers 6 and 4 are `EquilibriumLayer` objects, and its layer 2/3 cells and layer 4 interneuron are `Layer23` objects. The `Layer4` and `Layer6` kernels are not used by LAMINART (P1 "Layers and populations"; P5 sec 1; `LaminartCircuit.java:276-277`).
3. V2 layer 6 follows printed eq 22, which has no alpha C and no V21 term, not the text's "identical to V1" (P1 "Choices the build must make", item 8; S14 sec 8.2).
4. LAMINART builds the single folded route from layer 2/3 to layer 6 (RG01 eq 14), and excitatory top-down expectation. The subtractive predictive class is not built (P1 "Layer 2/3 to layer 6 wiring"; P2 sec 5 item 4; S16 sec 8).
5. The RG01 pyramid and interneuron arms of the layer 6 to 4 term are built at print, with eta+ 2.1 and eta- 1.5. Their net sign is not decided (P1 "Fixed terms"; S14 sec 8.2; section 8.2, O1 and O2).
6. Instar and outstar gates are Hill signals of exponent at least 1. A Signal with n = 0 is threshold-linear, and the laws reject n below 1 (`kernel/Signal.java:5-6, 30` for the threshold-linear n = 0 form; the n < 1 rejections are at `pathway/Hill.java:19`, `pathway/GatedHill.java:13`, `pathway/HillOfGated.java:13`, `pathway/HillTimesGate.java:14`, `pathway/InstarLaw.java:79` and `pathway/OutstarLaw.java:68`; P3 sec 1.1, sec 7; P5 G1).
7. The Fang and Grossberg 2009 gate, eq 6 of 1.12.437, is the depth and filling-in gate. The 1988 gate A23 is not built (P6 sec 5.1; S03 sec 4.5).
8. Lightness constants follow HG04 (2004) Table 1, not the 2006 technical report (P6 sec 5.1).
9. Match, vigilance, reset and orienting belong to S07. Category choice, templates and weight learning belong to S06. The generic shunting, habituative, instar, outstar and signal forms belong to S15 (P6 sec 5.1; S07 sec 1).
10. The shunt kernel fixes D = 1. ART 2's free D is not built (P6 sec 5.1; P5 G3; `Kernels.java:29`).
11. LIST PARSE's reference version is TR 2008 (1.12.398), and the code follows its numbering (P6 sec 5.1; S08 sec 2).
12. VITE's equation of record is 1.12.363, with alpha 30 and n 1.4 taken from its figure captions (P6 sec 5.1; S13 sec 9 item 1).
13. START (1.12.349) is the reference version for this build, and nSTART (1.12.381) is a separate variant (P6 sec 5.1; S11 sec 2 row 2).
14. The grid build is 1.12.357, the 2012 rate model without a habituative gate (P6 sec 5.1; S12 sec 4).
15. KG14's chunk learning uses its gains as calibrated in `Kg14Params.CHOSEN`, and labels them calibrated (P6 sec 5.1; S08 sec 10 item 10).
16. KG14's reset is per chunk, and each gate is charged by its own signal h(c_j) (P6 sec 5.1; S07 sec 9 item 11).
17. Teacher-gated chunk learning uses the identity path. The dopamine-gated laws are not built (P3 sec 2.3, 6.3; S07 sec 8).
18. The overlap match is the fuzzy AND with L1 normalisation, and the normalised template has a sum of 1 (P3 sec 3.1; S07 sec 8).
19. Commitment is a continuous k_J with a fast-commit term and a blend. All three are engineered (P3 sec 3.2; S06 sec 8.1).
20. Engineered constants are recorded as departures: dt = 0.1 and tolerance 1e-5, the attention Gaussian ATT_TWO_VAR = 2 sd^2, phi_z = 0.001, and the search counts SHUT 0.05 and RESET 0.01 (P6 sec 5.1; P5 sec 6; P3 sec 3.3; `LaminartCore5Cg4.java:39, 42`).
21. The kit integrates by forward Euler, and the stability guard is off unless switched on (P4 "Integrators and step sizes"; P5 sec 7).
22. Cells are rate-coded. Spiking is out of kit scope by record (DoR sec 5 gap 12; P5 G8).
23. Per-member weights (K4) are not built. A learning law at batch above 1 is refused (DoR sec 5 gap 9; `AreaPair.java:76-78`).
24. HG04 is 1.12.306. The code's citation to 1.12.462 is wrong and is to be corrected (P6 sec 5.1; `lightness/package-info.java:4`).
25. The layer 5 role is not assigned in the kit until the DoR records it (DoR sec 5 gap 13; ROADMAP item 14).
26. Anchoring A19 to A31 belongs to S03. S01 hands the pooled signal M (HG04 A18) to S03. Lamina's composition of anchoring on the filled-in surface stays open (O19) (P6 sec 5.1; S01 sec 10 item 4; S03 sec 1).
27. Plane counts: 1.12.353 has two depth planes, 1.12.437 has three, and 1.12.438, 1.12.436 and 1.12.387 have five (P6 sec 5.1; S04 sec 2.1).
28. The motion-only acceptance set uses the 1.12.382 figure cases, and the build follows 1.12.384 for 3D FORMOTION (P6 sec 5.1; S05 sec 7.1, sec 10 item 11).
29. The reset enters S14 as an input, and S14 does not compute it (P6 sec 5.1; S14 sec 1; S07 sec 2 row 18).
30. LIST PARSE code locators use the article pages 096 to 098, and TR 2008 places eqs 6 and 7 on p. 97 (P6 sec 5.1; S08 sec 10 item 1; `ListParseParams.java:50-54`).
31. 3D ARTSCAN runs one depth plane per run (P6 sec 5.1; S04 sec 2.1; 1.12.527 sec 4 p. 12).

### 8.2 Open decisions for the build

These are deduplicated across P1 to P6. Each row names the options, the evidence on each side and what would settle it. "Print" means a held paper. Where a figure or a paper is not held, the row names it.

| ID | Decision | Options and evidence | What would settle it |
| --- | --- | --- | --- |
| O1 | Form of the layer 6 to 4 on-centre | Driving (RG01 eq 17, built) or habituative modulatory synapse (SMART Table 2). SMART has no rate form. The Layer4 kernel has no modulatory slot | The C1 sweep (DoR sec 1.3); a rate form for SMART's 6I to 4 synapse (P1 "Choices" item 1; P2 sec 5 item 1) |
| O2 | Operating point of the layer 6 to 4 path | YG04 constants (eta+ 0.15, gamma 0.6, W- = 0.67 W) against RG01 eta+ 2.1 with W+ and W- from digitised Figs 7 and 8. W+ and W- are unprinted in RG01 | The sign sweep from several starts (DoR sec 1.3). The RG01 raw kernels, which are not held (P6 sec 4) |
| O3 | Off-surround route | Through the interneuron pool m (RG01 eqs 17 to 19; YG04), or a direct sum over other channels' layer 6 with the same coefficient (cARTWORD eq 8; LIST PARSE eq 2). Each gives a different population for the net sign | A figure test of which route the printed model needs (P1 "Choices" item 3) |
| O4 | Hill on the W+ sum | RG01 eq 16 with mu 2, nu 1.1, n 6 (built), or the linear form of GW2001 eqs 20, 21. The Hill is what makes the on-centre subthreshold in RG01's account, and that account is not numeric | A figure-level test of the subthreshold claim (P1 "Choices" item 4; S02 sec 8.2) |
| O5 | Layer 2/3 to layer 6 routes | RG01's folded route (built); the 2021 horizontal layer 5 to 6 projection (1.12.301 sec 5.3); the SMART routes to layers 5 and 6II. The DoR's C2 is this choice | The 2021 chapter's data or figure (P6 sec 5.2; DoR sec 1.4) |
| O6 | Layer 5: presence and apical driver | Nonspecific thalamus (SMART) or V2 layer 6 feedback (2021 review) | A test on the 2021 chapter's data or a simulation (P6 sec 4; S14 sec 10 item 4) |
| O7 | V2 layers 6 and 4: equilibrium or dynamics | RG01 eqs 14 and 17 are equilibria; eqs 22 and 23 are printed as ODEs, and the text does not say whether they are solved at equilibrium. Lamina solves them at equilibrium (`LaminartCircuit.java:276-278`) | RG01 p. 25 read against a dynamic solve of eqs 22 and 23 [inferred] |
| O8 | Driver of V2 layer 4 | V1 layer 2/3 (RG01 eq 23, built) or the pulvinar with V1 layer 2/3 (SMART) | The pulvinar's role in SMART's V2 (P1 "Choices" item 9) |
| O9 | Feedback sign model | Excitatory top-down expectation (LAMINART, built), or subtractive prediction (Rao and Ballard 1999 eq 7; Bastos 2012 eq (1)). Both are printed. The DoR calls this C3 | A decision of model class, or a build test that discriminates the two; no held figure does (P2 sec 5 item 4; DoR sec 1.5) |
| O10 | Cross-orientation H at K = 2 | Equation sums over the source orientation; the figures show same-orientation kernels; lamina zeroes the cross terms | Fig 8 of RG01 at the cross orientations, or a held text giving them (P1 "Choices" item 13; I06) |
| O11 | Attention formula and normalisation | Only SD and peak are printed. Lamina uses an unnormalised Gaussian with 2 sd^2 (engineered) | Raizada and Grossberg 2003 (1.12.344), not held (P1 "Choices" item 11; S02 sec 8.2) |
| O12 | Cell model | Rate (built) or spiking (SMART, sLAMINART). The kit has no spiking classes | A decision of scope; spiking is outside the kit by record (P1 "Choices" item 14) |
| O13 | Gove against RG01 feedback gain | Additive GR95 gate (T(x+) times the feedback sum) or RG01's multiplier (1 + A) on [u]+. Lamina builds RG01 | A decision; the GR95 gate is not built (P2 sec 5 item 3; S01 sec 4.7) |
| O14 | Corticogeniculate feedback sign and source | Gove's endstopped competition output (excitatory streams, p. 1031) against RG01's layer 6 gain | Sillito et al. 1994 (not held, no open copy) and Montero 1990 (P6 sec 4; S01 sec 10 item 2) |
| O15 | Retina and LGN front end | HG04 (ON only, photoreceptor and horizontal cells) or Gove et al. 1995 (ON and OFF, no gain control). No paper maps one onto the other | A figure test of both on one stimulus (P6 sec 5.2; S01 sec 10 item 1) |
| O16 | Owner of the LGN layer 6 gain | S14 (per S01 sec 1) or S02 (per S02 sec 1). The two documents disagree; S14 owns layer 6 | An assignment (P6 sec 3, row 1; P6 sec 5.2) |
| O17 | Pixel-to-visual-angle scale | Unprinted in every front-end paper | Calibration (P6 sec 5.2; S01 sec 10 item 3) |
| O18 | Filling-in integration method and phi_z | Euler or steady state; phi_z = 0.001 is engineered | The 2009 print of 1.12.437; the held copy is the 2007 preprint (P6 sec 4; S03 sec 10 items 1, 2) |
| O19 | Composition of anchoring on the filled-in surface | Apply A to F (lamina, `SurfaceLightness.java:100-108`, undocumented in print) or BHCAW on F (A45) | The 2006 journal print of 1.12.383, not held (P6 sec 4; S03 sec 10 item 4) |
| O20 | Boundary definition for the object-scene stage | pARTSCAN B = L+ + L- (eq 8); ARTSCAN B from Z and C (eq 13); S02's bipole output | A decision of definition; the S06 documents do not reconcile them (P2 H08; P2 sec 5 item 6) |
| O21 | Motion law form | 1.12.384 eqs A16 and A21 against 1.12.332 eqs 23 and 28, and the 1.12.382 forms | The 2021 laminar MT and MST series, not held; or a figure test on 382 Figs 10 and 11 (P6 sec 4; S05 sec 10 item 9) |
| O22 | Motion layer map | Short-range filter in V1 layer 4B (1.12.384 Fig 7) or in MT (1.12.376 Figs 8.31, 8.32) | The 2021 laminar MT and MST series, not held; 1.12.376 ch. 8 read in full (P2 sec 5 item 9; I15) |
| O23 | Efference copy and heading term in MSTv and MSTd | Opposite signs in the two channels (1.12.340 eqs 10, 11) against a subtractive heading term (1.12.285 pp. 340 to 341) | A figure or text in one held paper that reconciles them (P2 H17; I25) |
| O24 | Layer of the KG14 item activity | Working-memory layer 1 (S09 sec 3.1) or layer 4 X (S08 sec 8, `Kg14Circuit.java:188`). Lamina follows S08 | The layer assignment in 1.12.330 sec 7 and 8, read against both documents (P2 H09; P2 sec 5 item 7) |
| O25 | TRN and layer 1 populations | Build without them (wiring only, no equation) or add them with an equation the papers do not print | A paper that prints the TRN or layer 1 equation (I10, I11; P2 sec 5 item 12) |
| O26 | Analog match | Fuzzy AND overlap (built, recommended) against ARTPHONE eq 12 (Euclidean ratio) or the ART 2 norm. Lamina's SHAPE is engineered | A discriminating test on the data the build uses (P3 sec 4.1, 6.3) |
| O27 | Orienting form | ARTPHONE eqs 13, 14 with engineered s and tauA (built), or ART 1's event (eq 4). ARTPHONE's Fig 18 variant uses psi = 20 and rho = 0.9; lamina uses psi = 1 | The Fig 18 variant as the test case; the choice is recorded as a departure (P3 sec 4) |
| O28 | Match tracking | ARTMAP eq 40 with gamma unprinted (bound >> 1), or Fuzzy ARTMAP eq 36 with epsilon unprinted. Not built | The calibration record of the build's RDR; the S07 sec 7 Fuzzy ARTMAP results (P3 sec 5.2) |
| O29 | Instar competition h | LIST PARSE h1 = 2 (eq 6) against KG14 h = 1 (eq 12). Neither paper gives a reason | A reason in either paper; none is held. Choose and record (P3 sec 1.1, 6.3; S08 sec 10 item 11) |
| O30 | Outstar for the view stage | pARTSCAN eq 22 (rate a unprinted) or ARTSCAN eq 46 (double-gated instar). The two are not interchangeable | The view-stage model choice; G1 and G12 are needed for pARTSCAN (P3 sec 6.3) |
| O31 | Dopamine decay in MOTIVATOR | Eq 8 decays with (B + D2) W; eqs 36 to 41 decay with 2 D2 W. B is unprinted | Dranias, Grossberg and Bullock 2008, not held (P3 sec 2.2, 6.3; P4 "Timing decisions", item 7) |
| O32 | Source of the Now Print | START drives N from D (eq 9); nSTART drives it from A (eq 25). The choice changes the teaching signal | One driver per build; no paper settles it for a build that uses both (P4 "Timing decisions", item 5; H13) |
| O33 | ART 1 L > 1 and the d and h split | The kit's d and h are free. The printed sets give L = 1 or 1/2, and ART 1 needs L > 1 | A choice of d > h with a recorded departure, or a changed parameter set (P3 sec 6.3; P5 G5) |
| O34 | Slow recode in Fuzzy ART | beta below 1 has no printed bound. Lamina uses fast commit, engineered | A bound from a source not held (P3 sec 6.3; S07 sec 5.2) |
| O35 | Vigilance | Fixed (lamina), tracked by ARTMAP eq 40, or high (iSTART) | Follows O28 (P3 sec 5, 6.3) |
| O36 | Analog norm | L1 (built) or L2 (ART 2 eqs 6, 9). L2 is needed for the printed ART 2 results | The ART 2 results of S06 sec 7, which need L2 (P3 sec 3.1; S06 sec 8.3) |
| O37 | Time unit for spectra and rates | START 1000 ms (implied) against nSTART in ms and LIST PARSE in 100 ms | Choose one unit and convert each model's rate formula (P4 "Timing decisions", item 1; S11 sec 9.1 item 7) |
| O38 | START channel count, and which rate formula governs | 80 channels (1.12.349) or 20 (1.12.381, nSTART) | Grossberg and Schmajuk 1989, not held, or a calibration decision (P4 "Timing decisions", item 2; P6 sec 5.2) |
| O39 | START half-saturation and the threshold of f_S | Delta is 0.0 in the caption, which makes eq 6 a step. The threshold m is printed nowhere, and f_x is the eq 6 sigmoid in the text but not in eq 5. The endpoint 0.0025 is not reached with 80 channels | Grossberg and Schmajuk 1989, or a fit to Fig 1 (P4 "Timing decisions", items 3, 4) |
| O40 | Learning law for the spectral weights | START eq 8, nSTART eq 24, BBG eq 13 and MOTIVATOR eq 44 differ in form. The kit has none of them | A new law record (DoR sec 6 rule 16) (P4 "Timing decisions", item 6) |
| O41 | Dip signal for the Now Print | MOTIVATOR uses the slow mean S2 against S1; BBG uses Dbar against D; nSTART has no dip output | One choice per build (P4 Table 1, "Timing decisions", item 8) |
| O42 | Ca2+ spike gate | MOTIVATOR eqs 25 to 27 (step h at B = 0.2, driven by the delay cell) or BBG eqs 11, 12 (driven by a spectrum variable). S10 recommends MOTIVATOR's form [inferred] | A choice; neither is built (P4 "Timing decisions", item 9) |
| O43 | Sign of the striosome teaching term | BBG eq 13 has gamma_S (N+ - N-), so Z falls on a dip. The text describes only LTP | The BBG full text, which the subsystem reads as silent (S10 sec 9 item 12) |
| O44 | Integrator and step for the timing and motion runs | Printed: LSODA, RK4, forward Euler, and unnamed. Kit: forward Euler. Many steps unprinted | A chosen step, checked against the guard for its own rates (P4 "Timing decisions", item 11) |
| O45 | VITE at alpha 30 with the eq 6 GO function, or deferred | No VITE class exists. The printed condition 4 G0 > alpha gives overshoot for the printed G0 values [inferred] | The VITE closed forms and the duration identity as acceptance tests (P4 "Timing decisions", item 12; P6 sec 5.2) |
| O46 | Beta band for a test | SMART prints 4 to 20, 12 to 30, 8 to 20 and 8 to 10 Hz; Bastos 2020 prints high beta 20 to 27 or 22 to 28 Hz | The test names the band it uses and cites its source (P4 Table 5; P1 "Choices" item 15; P2 sec 5 item 10) |
| O47 | Mu term of the transmitter gate | MOTIVATOR eq 5 has mu = 0; KG14 eq 7 has mu = 3 | A build choice of gate form, with the constants kept to print (P4 "Timing decisions", item 14) |
| O48 | Transient habituation pair | 1.12.384 (eps 0.01, lambda 0.2); 1.12.382 (0.03, 3); 1.12.332 (1, 50). Eps differs by a factor of 33 between 332 and 382 | One pair with its model, named (P4 "Timing decisions", item 17; S05 sec 4.1, 5.1) |
| O49 | Shroud gate rates against the motion unit | Gate rates 9e-8 to 2e-6 and 1e-5 against transient rates 1 and 10 | One unit set for the shroud and the motion stream before coupling (P4 "Timing decisions", item 18) |
| O50 | pARTSCAN outstar rate and the shared alpha | Rate a unprinted; discrete alpha 0.0046 (eq 24) and integrator alpha about 0 share one symbol | Set a and give the discrete step a time unit (P4 "Timing decisions", item 19; S06 sec 5.3) |
| O51 | Laminar multiplier delta_z | 0.125 (2000) against 0.0125 (2001) | Take the 2001 set and name the choice (P4 "Timing decisions", item 20; S02 sec 4.2) |
| O52 | Auditory front end | SPINET or ARTSTREAM; not interchangeable | A choice, named (P4 "Timing decisions", item 21; S09 sec 4.8) |
| O53 | LIST PARSE top-down term | Eq 3 has the top-down sum over chunks; the code turns it off in `published()` in every simulation (`ListParseParams.java:16, 58-61`) | Check the TR 2008 simulation descriptions (P6 sec 5.2; S08 sec 10 item 3; P2 LP06) |
| O54 | Table 2 index convention | S02 and S04 read the index convention of Table 2 differently | One convention, recorded (P5 sec 6; S02 sec 9; S04 sec 8) |
| O55 | Owner of the LIST PARSE motor side | S08 (sec 1, eqs 9 to 21 as S08 reads them) or S13 (eqs 15 to 21, TR 2008) | An assignment (P6 sec 3, row 3; P6 sec 5.2) |
| O56 | Owner of the dopamine SNc signal and the Now Print | S10 (by its scope) or S16, as S11 names it. S16 claims no dopamine content | An assignment, S10 by its scope (P6 sec 3, row 2; P6 sec 5.2) |
| O57 | Owner of medial septum and nucleus basalis ACh | S10, S14, or neither. S10 sec 2 does not list ACh | An assignment (P6 sec 3, row 4; S12 sec 10 item 12) |
| O58 | Place-cell area | CA1, CA3 or DG/CA3 | Figures from 2012 and the Introduction of 1.12.357 (S12 sec 10 item 1) |
| O59 | Habituative gate in spectral spacing | Present in 1.12.368 (Fig 16.25), absent in 1.12.357 | Include or remove, named (S12 sec 10 item 2; P6 sec 5.2) |
| O60 | Chunk gate form for the dipole | Habituation of GK11 eqs 18, 19 or the match gate | ROADMAP item 6 decides (DoR sec 5 gap 3) |
| O61 | Slow-tag fidelity test and the rate ablation | P4 decision 15: a timing circuit's fidelity test is slow, so it is tagged and its run is named in its RDR (DoR sec 6 rule 17). A rate that multiplies both terms of a gate is ablated with the rate held fixed (DoR sec 6 rule 14) | The RDR for each timing build names the slow run that protects it and runs the ablation with the rate held fixed (P4 "Timing decisions", item 15) |
| O62 | Cost of the spectrum loop | P4 decision 16: per-kind term dispatch measured 40 percent above baseline in the RDR-093 Phase B refactor, with 0.4 to 0.7 ns per loop (DoR sec 2.6). A START spectrum of 80 channels with one gate per channel should run as one fused loop [inferred] | A JMH measurement of the spectrum loop before the timing RDR is accepted (P4 "Timing decisions", item 16) |

The table has 62 rows. O1 and O2 are two rows for one C1 question (the form and the operating point), so merging them gives 61 rows for 60 distinct decisions if only that pair is joined. O5 is C2 and O9 is C3, each a single row. O31 and O41 both come from MOTIVATOR but ask different things (the dopamine decay and the dip signal), so they stay separate.

## 9. Revisions the design of record needs

The DoR is not edited here. These are the edits it needs, merged from P1 "Where the design of record and the subsystem documents differ" (22 rows, of which 2 agree with the DoR), P5 sec 5, P6 sec 3 and the remaining sources. Rows are numbered DR1 to DR39. The "What the evidence says" column gives the held print or code, and the locator follows it.

| ID | DoR section | What the DoR says | What the evidence says | Locator |
| --- | --- | --- | --- | --- |
| DR1 | 1.3, displayed equation | (1/delta) dy/dt = -y + (1 - y)(C + eta+ x) - (y + 1) Sum W+ m | RG01 eq 17 has f(Sum W+ m), with f the Hill of eq 16. The DoR's own sign test and the code use f | P1 table row 1; 1.12.354 eq 17, p. 24; S02 sec 4.1; P5 sec 5 |
| DR2 | 1.2, pathway labels | Pathways 2, 6, 8, 10, 11 and 12 are cited as printed | The 2021 review prints no pathway numbers; they are reader labels | P1 row 2; S14 sec 9 item 2 |
| DR3 | 1.2, LGN input | LGN input acts as a modulator of layer 6 (pathway 2) | SMART prints the LGN core as driving layer 4 and 6I. RG01 gives layer 6 gain over LGN, not LGN input to layer 6 | P1 row 3; 1.12.348 Table 2, p. 8; RG01 eqs 4 to 7; P5 sec 5 |
| DR4 | 1.2, SMART layer 6I | Layer 6I contrast-normalises layer 4 | Table 2 gives a habituative modulatory on-centre and a driving off-surround. No normalisation is printed | P1 row 4; 1.12.348 Table 2; S14 sec 4.1; P5 sec 5 |
| DR5 | 1.2, SMART layer 6II | Layer 6II sends the top-down match signal | Table 2 gives modulatory to relay cells and driving to TRN. "Match" is not in the row. Refinement | P1 row 5; 1.12.348 Table 2 |
| DR6 | 1.2, attention source | Top-down attention comes from layer 6 of the higher area (pathway 10) | RG01 prints attention as a Gaussian input, not a higher layer 6 (S02 sec 3: "not explicitly implemented"). SMART prints V2 layer 6II to V1 layer 1 | P1 row 6; RG01 eq 14; 1.12.348 Table 2 |
| DR7 | 1.2, LIST PARSE | Layer 6 is the outstar read-back (LIST PARSE eq 3) | Eq 8 is the outstar, M_ji. Eq 3 reads it | P1 row 7; 1.12.398 eqs 3, 8 |
| DR8 | 1.2, layer 5 role 4 | Layer 5 interneurons relay from layer 2/3 to layer 6 in LIST PARSE | The text names the interneurons and the simulations omit them (A.5, p. 98). The figures label cells "5/6" with no layer 5 population | P1 row 8; 1.12.398 A.5 p. 98; S14 sec 9 item 17 |
| DR9 | 1.1, layer 4 drive | Layer 4 is driven by LGN input, fixed across the corpus | Holds for V1 only. V2 layer 4 is driven by V1 layer 2/3 (RG01 eq 23) or by the pulvinar (SMART) | P1 row 9; S14 sec 3.1, 3.2 |
| DR10 | 1.1, shunting | Shunting dynamics appear in every model with a layer role | SMART is a conductance Hodgkin-Huxley model; sLAMINART is spiking; Potjans and Diesmann is LIF | P1 row 10; S14 sec 4.8, sec 5.6; S16 sec 3 |
| DR11 | 1.1, Raizada and Grossberg 2003 Fig 6 | Printed support for the bipole | 1.12.344 has no extract. 1.12.500, the 2001 technical report, has Figs 1 to 4 only | P1 row 11; S14 sec 9 item 11; S02 sec 9.5; P6 sec 2.1 |
| DR12 | 1.3, on-centre construction | Not read | Read: `LaminartCircuit.java:232` is `Linear(ETA_PLUS, x)`. The open item is closed | P1 row 13; S14 sec 8.2 |
| DR13 | 1.4, C2 | Two routes from layer 2/3 to layer 6, direct and through layer 5 | RG01 has one route. SMART has two (to layer 5 and to layer 6II). The 2021 layer 5 route is the horizontal projection (1.12.301 sec 5.3), which the DoR cites as sec 5.2 | P1 row 14; S14 sec 3.1 |
| DR14 | 1.5 and 0.1, known gaps | The Bastos 2012 and Douglas and Martin 2004 full texts were not read | Both extracts are held (1.12.504, 1.12.503). S16 read 1.12.504 and prints its eq (1) | P1 row 15; S16 sec 1, sec 4.2; P6 sec 3 |
| DR15 | 1.5, C3 | Top-down matches cause suppression (Rao and Ballard 1999) | Rao's top-down term is subtractive and sign-mixed (1.12.574 eq 7). The contrast with LAMINART is one of model class | P1 row 16; S16 sec 6, sec 8 |
| DR16 | 1.7, layer 3B | Layer 3B is only in the binocular 3D LAMINART | Fang 2009 has a monocular 3B stage (eq 20) and binocular obligate cells (eq 21). sLAMINART has 3B interneurons (eqs 18 and 19); its eq 17 is the obligate cell | P1 row 17; S04 sec 3.1, 3.2 |
| DR17 | 1.7, layer 5 | Present in the 2021 model and in SMART; absent in LIST PARSE and the kit | RG01 V1 and V2, cARTWORD and sLAMINART have no layer 5 either | P1 row 18; S14 sec 3.2 |
| DR18 | 1.7, KG14 chunk inhibition | Half-saturation 0.2 (cARTWORD eq 20; KG14 eq 6) | KG14 eq 6 uses G0 = 1. The 0.2 is the reset threshold of eq 11 (p. 12) | P1 row 19; 1.12.330 eq 10 p. 11, eq 11 p. 12; P5 sec 5 |
| DR19 | 2.1, habituativeRate | "Has no caller checked" | `GateSet.java:35-43` calls it | P1 row 20; S15 sec 4.5; P5 sec 5 |
| DR20 | 1.2 and 2.3, pathway 12 | Printed circuit has layer 6 to LGN (pathway 12) | The number is a label. RG01 prints the layer 6 gains A and B (eqs 4 to 7) | P1 row 21; RG01 eqs 4 to 7 |
| DR21 | 2.4 and gap 8 (section 5) | Commitment law at `Commitment.java:19-45` | The learn law is at lines 149 to 179 and the blend at 121 to 124. The class javadoc (10 to 54) is not the law. ROADMAP item 13 cites line 30 | P5 sec 5; P5 sec 1 G27; P3 sec 3.2 |
| DR22 | 2.5, Boardman citation | MatchReset eqs 13, 14 cite Boardman et al. 1997; the record dates the paper to 1999 | The eqs are in 1.12.311 (Grossberg, Boardman and Cohen 1997, p. 497). The 1999 PHONET paper (1.12.585, Boardman, Grossberg, Myers and Cohen) has none. The DOI MatchReset cites, 10.3758/BF03213112, is the 1999 paper's, not the 1997 paper's | P3 sec 7 row 2; 1.12.311 eqs 13, 14; 1.12.585; DoR sec 1.7 |
| DR23 | 0.1 and 3, DIRECT | "Bullock, Grossberg and Guenther 1993; T3 holds the 1992 technical report" | The 1.89.2 header is 1992. The published year is not checked. ROADMAP item 10 also gives 1993 | P6 sec 3 (DIRECT row); P5 sec 5; 1.89.2 |
| DR24 | 3, VITE | Printed VITE dV/dt = alpha(-V + T - P) (Grossberg 1988, eq 109) | 1.12.367 gives VITE in prose at eqs 109 and 110 and prints neither alpha nor G(t). The equation of record is 1.12.363. ROADMAP item 10 repeats the citation | S13 sec 2 row 2; S13 sec 9 item 1; P5 sec 5; P6 sec 5.1 |
| DR25 | 3, AVITEWRITE author list | Paine, Grossberg and Van Gemmert 2004 | Confirmed. The 1.12.319 full reference gives the three authors; its title line abbreviates them to Paine 2004. No change to the DoR | P6 sec 1.5; 1.12.319 |
| DR26 | 0.1, VITE | "Grossberg 1988 and related T3 papers" | The 1.12.363 header gives Bullock and Grossberg 1988 | P6 sec 3 (VITE row) |
| DR27 | 0.1, LISTELOS | "(T3, Grossberg 2012)" | The 1.12.404 header gives Silver, Grossberg, Bullock, Histed and Miller 2011 | P6 sec 3 (LISTELOS row) |
| DR28 | 0.1, MOTIVATOR | "(T3, Grossberg 2012)" | The 1.12.395 header gives Dranias, Grossberg and Bullock 2007. The PDF title differs from the catalog's (S10 sec 9 item 3) | P6 sec 3 (MOTIVATOR row) |
| DR29 | 0.1, TELOS | "Fig 41 of Grossberg 2021; its role in saccade target selection is inferred from T3 snippets" | 1.12.388 is held and read in full (Brown, Bullock and Grossberg 2003) | P6 sec 3 (TELOS row); S10 sec 2 row 4; S13 sec 5.5 |
| DR30 | 0.1, cARTWORD | "Grossberg and Kazerounian 2011" | Confirmed. The 1.12.302 full reference gives Grossberg and Kazerounian 2011; its title line abbreviates to Grossberg 2011. No change to the DoR | P6 sec 3 (cARTWORD row) |
| DR31 | 0.1, ARTSCAN | "The 2002 laminar architecture paper" | 1.12.392 is Fazl 2009. No 2002 paper is held | P6 sec 3 (ARTSCAN row); 1.12.392 |
| DR32 | 0.1, GK11 chunk gate | "Grossberg and Kazerounian 2011, the source of the chunk gate equations" | The KG14 gate is eq 7 of 1.12.330. The cARTWORD gate is in 1.12.302. Which one the DoR means is unsettled | P6 sec 3 (chunk gate row); S09 sec 2 row 8 |
| DR33 | 0.1, ART 3 | "(inferred)" | 1.89.22 is held and read | P6 sec 3 (ART 3 row); S06 sec 2 row 3 |
| DR34 | 1.1 and 1.2, Layer 2/3 bipole source and Grossberg and Raizada 2000 | Raizada and Grossberg 2003 as the printed source; Grossberg and Raizada 2000 for layers 5 and 1 | 1.12.344 is absent, so the source is not in the store. The full reference of 1.12.422 gives Grossberg and Raizada 2000, which matches the DoR; its title line abbreviates to Grossberg 2000 | P6 sec 3 (two rows); S02 sec 10 |
| DR35 | 1.7, planes per simulation | "The number of planes per simulation is not printed" | S04 sec 2.1 reads a count per paper from the prints: two in 1.12.353, three in 1.12.437, five in 1.12.438, 1.12.436 and 1.12.387 | P6 sec 3 (planes row); S04 sec 2.1 |
| DR36 | 1.7, timescale | Grossberg and Myers 2000, Figure 11A, for the 100 to 200 ms scale | The 1.12.389 header gives the year. The figure is not checked; only the technical report is held | P6 sec 3 (Myers row); S09 sec 10 item 12 |
| DR37 | 1.6, C5 | LIST PARSE b is .7 (appendix A.3) or .2 (Table 3, flagged suspect) | S16 sec 2.3 gives the LIST PARSE e as 0.05 human and 0.2 monkey, a different parameter. Unsettled; not revised here | P6 sec 3 (C5 row); 1.12.398 A.3, Table 3 |
| DR38 | 1.7, Grossberg, Boardman and Cohen 1997 | Cited for the chunk-against-item timescale, with an APA doi | Confirmed. The 1.12.311 full reference gives Grossberg, Boardman and Cohen 1997 with DOI 10.1037/0096-1523.23.2.481, which matches the DoR's citation; the title line abbreviates to Grossberg 1997. No change to the DoR | P6 sec 3 (Boardman row); 1.12.311 |
| DR39 | Timing (no section) | The design record is silent on timing | Section 5 and section 8.2 of this specification carry the 21 timing decisions of P4 (P4 "Timing decisions", items 1 to 21) with no record. An addition, not a revision | P4 "Conflicts between subsystem documents" |

The ROADMAP.md item 10 repeats DR23 and DR24. It is not a DoR section, but its edits follow the same evidence.

## 10. Papers needed

The list merges P6 sec 4 with the paper needs that P1, P2, P4 and P5 name. Papers are grouped where one decision needs them together. The decision column names the open decision (section 8.2, O-numbers) where one exists. Papers that settle no decision are listed in the last row.

| Paper or group | Status | Decision it would settle | Locator |
| --- | --- | --- | --- |
| Sillito, Jones, Gerstein and West 1994 (Nature 369); Montero 1990 | No open copy; not checked | Sign and layer of corticogeniculate feedback (O14) | P6 sec 4; S01 sec 10 item 2 |
| Cohen and Grossberg 1984 (Percept Psychophys 36); 1984a tumbler | Not held; tumbler unresolved | Chromatic FIDO equation; origin of feature contour and diffusion filling-in | P6 sec 4; S03 sec 10 item 5 |
| Cohen and Grossberg 1983 (1.12.272) | Not held | Liapunov function for the masking field; a check on section 5.3 | P6 sec 4; S15 sec 10 item 3 |
| Grossberg and McLoughlin 1997; Francis and Grossberg 1996 | Not held | FACADE mathematics; depth-indexed equations of 1.12.491 | P6 sec 4; S03 sec 10 item 9; S05 sec 10 item 3 |
| Grossberg and Hong 2006, journal print of 1.12.383 | Not held | Anchoring composition on F (O19); tau_H and phi_z | P6 sec 4; S01 sec 10 item 5; S03 sec 10 items 1, 3 |
| Fang and Grossberg 2009, print of 1.12.437 | Only the 2007 preprint is held | Filling-in integration and phi_z (O18); time scale | P6 sec 4; S03 sec 10 items 1, 2, 7; S04 sec 10 item 5 |
| Kelly and Grossberg 2000 appendix | Web address; not in the PDF | Benary and checkerboard numbers, as acceptance targets | P6 sec 4; S03 sec 10 item 8 |
| Grossberg and Kelly 1999 appendix (technical report) | Missing | alpha_2 and Gamma of eqs 5, 6; sign question | P6 sec 4; S03 sec 10 item 10 |
| Grossberg 1987 binocular equations (1.12.364 prints none) | No held print | Binocular syncytium constants for the binocular stage | P6 sec 4; S03 sec 10 item 12; S04 sec 10 item 2 |
| Grossberg, Srinivasan and Yazdanbakhsh 2011 | No tumbler | Side signal of the 3D LAMINART ownership account | P6 sec 4; S04 sec 10 item 4 |
| Smallman and McKee 1995; Thomas et al. 2002; Zhou et al. 2000; Ohzawa, DeAngelis and Freeman 1990; Poggio and Fischer 1977; Fleet, Wagner and Heeger 1996 | Not held | Acceptance targets for the first depth build (step 4) and for border ownership and disparity | P6 sec 4; S04 sec 10 items 9, 10 |
| Raizada and Grossberg 2003, Cerebral Cortex 13 (1.12.344) | Catalog copy only; no extract | Attention Gaussian formula and normalisation (O11); Fig 6 data; V2 layer 2/3 equations | P6 sec 4; S02 sec 10 item 3; S14 sec 10 items 5, 7 |
| Grossberg and Williamson 1998 technical report | Not held | H at K = 2 and cross-orientation kernels (O10) | P6 sec 4; S02 sec 10 item 1 |
| Grossberg and Huang 2009; Li 1998 | Not held | ALONG_RATIO = 3 and POOL_RADIUS = 2 (engineered in lamina) | P6 sec 4; S02 sec 10 item 5 |
| RG01 raw kernels, or digitised data for Figs 7 and 8 | Images only | W+, W- and H values; the sign of the net path (O2) | P6 sec 4; S02 sec 10 item 4; S14 sec 10 item 1 |
| Chey, Grossberg and Mingolla 1997 and 1998 | Not held | Transient stage; multi-scale short-range threshold; speed tuning (O21) | P6 sec 4; S05 sec 10 item 2 |
| Baloch and Grossberg 1997; Baloch et al. 1998 (JOSA A 16); Grossberg and Rudd 1989, 1992 | Not held | Whether the transient stage splits ON and OFF; whether the first long-range filter is squared | P6 sec 4; S05 sec 10 item 3 |
| Browning, Grossberg and Mingolla 2009 (ViSTARS) | Not held | Interface from 3D FORMOTION to STARS | P6 sec 4; S05 sec 10 item 4; S12 sec 1 |
| Laminar MT and MST paper (2021 series) | Not held | Layer assignment of the 2008 laws (O21); placement of the short-range filter (O22) | P6 sec 4; S05 sec 10 items 5, 11 |
| Roitman and Shadlen 2002; Shadlen and Newsome 2001; Mazurek et al. 2003; Gold and Shadlen 2003; Palmer, Huk and Shadlen 2005 | Not held | Data targets for the 1.12.332 decision model | P6 sec 4; S05 sec 10 item 8 |
| Amis and Carpenter 2007 (Default ARTMAP 2) | Not held as a document | ARTSCENE classifier; the journal version | P6 sec 4; S06 sec 10 item 4 |
| Chang, Grossberg and Cao 2014; Huang and Grossberg 2010; Brown and Denney 2007 | Not held | ARTSCENE Search; reaction-time data behind the ARTSCAN family | P6 sec 4; S06 sec 10 item 5 |
| Carpenter, Milenova and Noeske 1998 (dARTMAP); Carpenter 1994a, 1994b | Not held | dARTMAP map-field parameters; distributed instar and outstar laws of dART | P6 sec 4; S06 sec 10 item 3; S15 sec 2 |
| Grossberg 1980, Psych Review 87 | Not held | The ART lineage claim SMART cites | P6 sec 4; S06 sec 10 item 1; S07 sec 10 item 1 |
| Gorchetnikov, Versace and Hasselmo 2005a | Not held | STDP window of SMART eq 6 | P6 sec 4; S07 sec 10 item 2 |
| Grossberg and Stone 1986; Carpenter and Grossberg 1991, 1993; Carpenter et al. 1992; Banquet and Grossberg 1987 | Not held | Match tracking and the ART lineage (O28) | P6 sec 4; S07 sec 10 item 3 |
| Proof that layer 4 reset favours weakly active cells (cited to Grossberg and Seidman 2006) | Not in either held text | Whether SMART's selective reset has a proof | P6 sec 4; S07 sec 9 item 20 |
| Grossberg and Repin 2003 (SpaN) | No tumbler | Onset and count equations A1 to A6 of RankMap and lisTELOS counting | P6 sec 4; S08 sec 10 item 7; S12 sec 1 |
| Grossberg 1978a, 1978b; Bradski, Carpenter and Grossberg 1992 (STORE 1) | Not held | Item-level STM dynamics; the LTM invariance principle | P6 sec 4; S08 sec 10 item 8 |
| Grossberg 2022 music chunk (chunk dabc72b0) | No tumbler in S08; 1.12.403 is held | Whether 1.12.403 is the same chunk [inferred] | P6 sec 4; S08 sec 10 item 14 |
| Averbeck et al. 2002, 2003a, 2003b; Histed and Miller 2006; Henson et al. 1996; Tan and Ward 2000; Murdock 1961, 1962; Page and Norris 1998; Cowan 1999 | Not held | Data behind LIST PARSE Figs 6 to 10 and Silver Figs 12 to 16 | P6 sec 4; S08 sec 10 item 17 |
| Grossberg and Pearson 2008, the published Psych Review article | Not held; TR 2008 is held | Journal pagination; the human and monkey b; the noise reading (O53 context) | P6 sec 4; S08 sec 10 items 1, 2; S14 sec 10 item 12 |
| Magnuson 2015 (JASA 137); Grossberg and Kazerounian 2016 (1.12.316) | Not held | KG14's section 8.13 answer to TRACE | P6 sec 4; S09 sec 10 item 15 |
| KG14 supplement or the RDR-094 calibration record | Not held | E, F, H and L of KG14 (calibrated in `Kg14Params.CHOSEN`) | P6 sec 4; S08 sec 10 item 10; S09 sec 10 item 1 |
| KG14 authors' code | Not held | Eq 8 at abs(J) = 1; the eq 11 branch for c_j <= 0.2 with commitment to J; the feedforward off-surround | P6 sec 4; S08 sec 9 items 17, 18; S09 sec 10 items 2, 3 |
| cARTWORD authors' code | Not held | Placement of the self-excitation gate in eqs 14 and 17; input amplitude (0.1 or 0.05) | P6 sec 4; S09 sec 10 items 6 to 8 |
| Repp 1978, 1980; Miller and Liberman 1979; Schwab et al. 1981 | Not held | Data behind the PHONET, ARTPHONE and ARTWORD fits | P6 sec 4; S09 sec 10 item 19 |
| Grossberg and Myers 2000, journal ARTWORD | Only the 1999 technical report is held | theta_1 to theta_8 of the response map; the Fig 11A timescale (DR36) | P6 sec 4; S09 sec 10 item 12 |
| Grossberg 1973; Ellias and Grossberg 1975; Hirsch 1982, 1985 | Not held | Stability and instar derivations | P6 sec 4; S15 sec 10 items 4, 5 |
| Gaudiano and Grossberg 1991, 1992 | Not held | Mass-action transmitter term; whether mu s^2 or a more complex term is printed (O47) | P6 sec 4; S10 sec 10 item 4; S15 sec 10 item 6 |
| Gorchetnikov 2000 (eq A5, cited by `kg14/Kg14Gates.java:7`) | Not held; 1.12.310 is the 2007 paper | The habituative gate citation in code | P6 sec 4; S11 sec 9.3 item 1; S12 sec 9 item 21 |
| CogEM originals: Grossberg 1971, 1972a, 1972b, 1975; Grossberg and Schmajuk 1987; Grossberg and Levine 1987 | Not held | Gated dipole transmitter form cited by MOTIVATOR | P6 sec 4; S10 sec 10 item 1 |
| Dranias, Grossberg and Bullock 2008 (companion to MOTIVATOR) | Not held | Base rate B and the decay conflict (O31) | P6 sec 4; S10 sec 10 item 2; S10 sec 9 item 5 |
| TELOS on-line appendix (1.12.388 pp. 43 to 45); Brown, Bullock and Grossberg 2000 (short TELOS); TR 2000-023 | Not held | Integration step, normalising constant n, learning rate | P6 sec 4; S10 sec 10 items 3, 8 |
| Grossberg and Schmajuk 1989 | Not in T3 | START channel count, time unit and half-saturation (O38, O39, O37) | P6 sec 4; S11 sec 10 items 1, 3; S10 sec 10 item 5 |
| Grossberg and Merrill 1996 (cerebellar START readout, Fig 16a) | Not in T3 | Cerebellar readout interface to S13; cerebellar constants | P6 sec 4; S11 sec 10 item 7 |
| MacDonald et al. 2011 (time-cell onset and spread) | Not in T3 | Numerical time-cell target (Weber property) | P6 sec 4; S11 sec 10 item 8 |
| Gibbon 1977; Smith 1968 | Not in T3 | Weber fraction; eyeblink data of Fig 1 of GM1992 | P6 sec 4; S11 sec 10 item 9 |
| Grossberg and Paine 2000 (AVITEWRITE base model) | Not in T3 | Whether eq 2 of 1.12.319 is a START form; second source of the gain | P6 sec 4; S11 sec 10 item 10; S13 sec 10 item 5 |
| Grossberg and Pilly (in press), chapter 16 source | Not held | Constants A, B, C, gamma, eta_m, lambda and mu_m of Fig 16.25; the functions f and g | P6 sec 4; S11 sec 10 item 12; S12 sec 10 items 3, 10 |
| Pilly and Grossberg 2013 (spiking GridPlaceMap); Grossberg and Pilly 2012 (PLoS Comput Biol) | Not held | Place-cell area (O58); habituative gate in the population dynamics; dorsoventral gradient | P6 sec 4; S12 sec 10 items 1, 2, 3 |
| Mhatre, Gorchetnikov and Grossberg (GRIDSmap) | Not held | Its equations; its year | P6 sec 4; S12 sec 10 item 7 |
| Sargolini et al. 2006; Skaggs et al. 1993, 1996; Langston and Wills supplements; Hafting et al. 2005; Langston et al. 2010; Wills et al. 2010; Barry et al. 2007 | Not held | Gridness, spatial information and autocorrelation definitions | P6 sec 4; S12 sec 10 items 5, 13 |
| ModelDB 148035 (authors' code mirror) | Not in T3 | Units and constants A, alpha, beta and lambda_w of 1.12.357 | P6 sec 4; S12 sec 10 item 4 |
| Kuperstein 1986 | Not held | Saccade generator, SC and FEF equations; no held source has them | P6 sec 4; S13 sec 10 item 1 |
| SACCART source | Prose only in 1.12.368 p. 605 and 1.12.351 sec 4.4 | Whether SACCART has equations | P6 sec 4; S13 sec 10 item 2 |
| Mély, Linsley and Serre 2018 (Psych Review 125) | Open copy blocked by a bot check | Continuous-model constants of hGRU eq 1 | P6 sec 4; S16 sec 10 item 12 |
| Carandini and Heeger 2012; Reynolds and Heeger 2009 | Excerpts only | Normalisation form each prints; Heeger eq 4 lineage | P6 sec 4; S16 sec 10 item 9 |
| Kanai et al. 2015, eq A3 | Not held | Dynamics of the predictive template in Shipp's Fig 1 | P6 sec 4; S16 sec 10 item 10 |
| Felleman and Van Essen 1991 | Not held | Hierarchy order for feedforward and feedback labels | P6 sec 4; S16 sec 10 item 13 |
| Douglas, Martin and Whitteridge 1989 (Neural Computation 1); Douglas and Martin layer 6 subtypes | Not held beyond 1.12.503 sec 6 | Canonical microcircuit reading of layer 6; layer 6 cell classes | P6 sec 4; S14 sec 10 items 10; S16 sec 10 item 4 |
| Binzegger, Douglas and Martin 2004 (J Neurosci 24) | Capture failed | Anatomical counts behind the Potjans and Diesmann N and C_a | P6 sec 4; S14 sec 10 item 9; S16 sec 10 item 3 |
| McGuire et al. 1984; Ahmed et al. 1994 | Not held | Target type of layer 6 to 4 synapses (the 37 percent interneuron share; O1) | P6 sec 4; S16 sec 10 item 1 |
| Rao and Ballard 1999, ref 26 (Fig 6 parameters) | Not in the extract | Fig 6 parameters and the Fig 5b count | P6 sec 4; S16 sec 10 item 5 |
| Olsen 2012 | Excerpt only | The 81 to 84 percent suppression figure | P6 sec 4; S16 sec 9 item 4 |
| Potjans and Diesmann 2014 article | Only the 2011 arXiv v1 is held | Table 3 and Table 4 of the 2014 text; page-level claims | P6 sec 4; S16 sec 10 item 2 |
| Bastos et al. 2020, per-monkey and per-layer data | Not in the text | Sample sizes for coherence and Granger causality | P6 sec 4; S16 sec 10 item 11 |
| Hawkins and Ahmad 2016, S1 Text (Tables A to C) | Not in the PDF | Error rates behind the permanence and NMDA thresholds | P6 sec 4; S16 sec 10 item 14 |
| Callaway and Wiser 1996 | Not held | Layer 5 to 6 horizontal contacts | P6 sec 4; S14 sec 10 item 6 |
| SMART supplementary Table 4 | Not in the print | The 6I to layer 4 weight; the balance of the path (O1) | P6 sec 4; S14 sec 10 item 2 |
| Grossberg 2017 (Neural Networks 87) | No catalog record; no open copy | Resonance survey; settles no parameter | P6 sec 4; S14 sec 10 item 9 |
| Missing-papers items named by no subsystem section 10 (Stratford et al. 1996; Thomson and Bannister 2003; Palma, Grossberg and Versace 2011; Hupé et al. 1998; Lamme and Roelfsema 2000; Self et al. 2013; Neumann and Sepp 1999; Li 1999; Yen et al. 1999; Carpenter 2001; Markov et al. 2014; Stettler et al. 2002; Angelucci et al. 2002; Li, Piëch and Gilbert 2006; Lee et al. 1998; De Weerd et al. 1998; Kok et al. 2016; Roelfsema 2006; von der Heydt et al. 1984; Briggs and Usrey 2009) | See missing-papers §1 and §2a | None named in a subsystem section 10 | P6 sec 4 (last row); nearest users S14 and S16 physiology rows |

Section 10 has 72 rows. Counted as the semicolon-separated entries in the first column, they name about 139 works. That is a count of entries, not of distinct documents: some entries are short lists of their own (for example "Carpenter 1994a, 1994b"). The rows naming a single decision are the ones a build needs before the decision in section 8.2 can be taken. The Grossberg 2017 row and the missing-papers row settle no decision and are not on the critical path.
