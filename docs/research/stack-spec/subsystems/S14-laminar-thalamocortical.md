# S14 laminar-thalamocortical

Level 2 document for subsystem S14, built from the round-1 reader reports (R1), the paper extracts in `../papers/`, and lamina's code under `src/main/java/com/hellblazer/lamina/cortical/`. Locators in brackets name the extract and the printed equation, section, page or figure. "R1 part 1" and "R1 part 2" are the two parts of the round-1 report `spec-r1-S14-laminar-thalamocortical-2026-12-15` in T3 (collection `art-architecture`). [excerpt] marks a claim that rests on a search passage. [inferred] marks a judgement of this writer.

Short names used below: RG01 is Raizada and Grossberg 2001 (1.12.354); YG04 is Yazdanbakhsh and Grossberg 2004 (1.12.298); KG14 is Kazerounian and Grossberg 2014 (1.12.330); SMART is Grossberg and Versace 2008 (1.12.348); STDP is spike-timing-dependent plasticity; TRN is the thalamic reticular nucleus; CT is corticothalamic; IT and PT are intratelencephalic and pyramidal-tract cells.

## 1. Scope

S14 covers the laminar design of a cortical area (layers 1, 2/3, 3B, 4, 5 and 6), the thalamic loops that join an area to the LGN, pulvinar and thalamic reticular nucleus, and the oscillation bands the models assign to match and mismatch. It computes how a bottom-up thalamic input, a layer 6 expectation and a reset signal combine into a layer 4 and layer 2/3 response, and how that response feeds back to layer 6 and to the thalamus.

The boundary with neighbours: the LGN front end and its retinal input belong to S01, so S14 takes the LGN drive as given. Bipole grouping and boundary completion within layer 2/3 belong to S02. The match and reset rule (ART matching, vigilance, orienting) belongs to S07, and S14 receives the reset as an input. The ACh gate on layer 5 and the spiking cell model are in S10 and S14 respectively; this document covers them as S14 material because the round-1 reader placed them here. The working-memory store (STORE, LIST PARSE) is S08. The masking field of list chunks is S09.

## 2. Model lineage

The table lists the models that carry the laminar design, in order of publication, with the tumbler, what each adds, and what later work replaces or summarises. "Cited" means the paper is named in a held extract but not itself read.

| Model and paper | Tumbler | Adds | Later work that changes or summarises it |
| --- | --- | --- | --- |
| Grossberg 1976, Part I, parallel development of feature detectors | 1.12.278 | The instar ancestor of the later instar laws. Catalog title and year checked; the equation form is not re-checked in this revision. | Replaced in lamina by the KG14 instar form (see section 4.10). |
| Grossberg 1999 LAMINART, folded feedback | cited, not held | The layer 6 to 4 on-centre off-surround as a mechanism. [1.12.500 p. 5; 1.12.287 §8] | Formalised in Raizada and Grossberg 2001. |
| Grossberg and Raizada 2000, contrast-sensitive grouping and object-based attention in V1 | 1.12.422 | Laminar V1 and V2 network: layer 6 to 4 on-centre (h+) with a W+ off-surround, layer 2/3 bipole, attention as a Gaussian into layer 6. Eqs 17 and 18 print h+ 2.1, with V21 1.5 and V12^4 2 (A.4, A.5, A.7). [extract 1.12.422 §3, §4] | Not superseded in the held set. |
| Raizada and Grossberg 2001, Visual Cognition | 1.12.354 | V1 and V2 rate equations (eqs 1 to 23): layer 6, layer 4, layer 2/3, V2 layers, the attention Gaussian. [extract] | Its equations are reused in 1.12.301 (no equations of its own), 1.12.414 and 1.12.287. The TR copy is 1.12.500 (see section 9). |
| Raizada and Grossberg 2003, Cerebral Cortex 13:100 | not held; 1.12.500 and 1.12.528 are the 2001 TR | The catalog record of 1.12.344 carries this article's title, authors and DOI, but its file is Grossberg 2007 (row below; `papers/1.12.344.md` header). No held file is the 2003 article, so its data summary is unread. 1.12.500 holds TR-2001-12 with no equations beyond the text [1.12.500 §9]. The 2001 TR is cited in 1.12.301 §4.6 as "support[s] every cell and pathway". | Cited in 1.12.301 §4.6. |
| Yazdanbakhsh and Grossberg 2004, TR 2004-005 | 1.12.298 | Synaptic and axonal delays (1 ms; 2 ms per unit) in a LAMINART bipole layer 2/3 ring. Layer 6 input placed behind layer 4 interneurons so that it acts modulatorily (p. 6 to 8). [extract] | No later model in the held set changes the layer 6 to 4 form. Cited by 1.12.320, 1.12.414 and 1.12.476. |
| Grossberg and Versace 2008, SMART | 1.12.348 (extract read in full) | Spiking multi-compartment Hodgkin-Huxley model with no rate equations: two thalamocortical loops (LGN and V1; pulvinar and V2), each a 1.2 mm six-layer module of 9 by 9 sheets with core and matrix thalamus, a TRN and, in the primary loop, a nonspecific nucleus. 732 neurons and 17,415 ODEs per loop (§4.2, p. 26). Eqs 1 to 33 in section 4.9. [extract 1.12.348 §1, §4] | Summarised in 1.12.301, 1.12.351, 1.12.320 and 1.12.405. Its spiking cell model is ported to sLAMINART (1.12.476). The extract does not say what those later papers change. |
| Léveillé, Versace and Grossberg 2010, sLAMINART | 1.12.476 | Spiking layer 2/3 bipole network (Hodgkin-Huxley somata, passive dendrites) fed by a layer 4 input. The layer 6 and thalamic parts are not in it. [extract] | Summarised in 1.12.405 §12. |
| Grossberg and Kazerounian 2011, cARTWORD | 1.12.302 | Laminar speech model: layers 6 (F, Y), 4 (E, X), 2/3 (C^I, C^L) with habituative gates, layer 6 top-down gated by a list-chunk Heaviside. [extract] | Extended by Kazerounian and Grossberg 2014 (KG14, 1.12.330). This document does not tabulate KG14 constants. |
| Grossberg and Pearson 2008, LIST PARSE | 1.12.398 (TR-08-002) | Layer 4 item store, layer 6 store with outstar from layer 2/3 chunks, motor plan field with volitional gain. [extract] | Summarised in 1.12.373 §8 and 1.12.351 §8. |
| Grossberg 2007, CLEARS the Mind | 1.12.320 | Review of SMART for gamma and beta and the resonance claims. No new model. [extract] | Not superseded. |
| Grossberg 2007, Towards a unified theory of neocortex | 1.12.414 (text is TR 2006-008); 1.12.344 is a later revision (33 pages, 2007 references, longer SMART, ARTSCAN and LIST PARSE passages) | Review of LAMINART, 3D LAMINART and LIST PARSE as one design. No equations and no parameters in either copy. 1.12.344 states the laminar rules in words with figure-caption locators (Fig 2 captions, pp. 6 to 7; Fig 6 caption, p. 19; pp. 4 to 24). [extracts 1.12.414; 1.12.344 §2, §3] | Not superseded. |
| Grossberg 2013, ART review (Neural Networks 37) | 1.12.373 | Review of the ART family including SMART summary, gamma and beta data, habituative gates. Prints four equations (Eqs 1 to 4). [extract] | The catalog year is 2012; the journal year is 2013 (see section 9). |
| Grossberg 2021, canonical laminar circuit (Frontiers) | 1.12.301 | Synthesis of LAMINART, 3D LAMINART, cARTWORD, LIST PARSE and pART. Gives the four shared processes, layer and pathway descriptions, the ART Matching Rule as a layer 6 to 4 balance. No equations. [extract] | None. |
| Grossberg 2021, Attention: multiple types (J. Integr. Neurosci.) | 1.12.351 | Review with three equations (Eqs 1 to 3) in the shunting and habituative form, plus SMART summary and ARTSCAN family. [extract] | Not superseded. |
| Grossberg 2021, Laminar Computing by Cerebral Cortex (ch. 10) | 1.12.287 | Chapter on the layer 6 to 4 folded feedback as the ART Matching Rule. No equations. [extract] | Not superseded. |
| Grossberg 2025, spiking neural models review (Brain Sciences) | 1.12.405 | Review of the rate-to-spiking conversion (Cao and Grossberg 2012) and of SMART. Reprints the SMART figure (Figure 11). No equations of its own beyond Figures 6 to 8. [extract] | Not superseded. |
| Harris and Shepherd 2015, The neocortical circuit: themes and variations | 1.12.542 | Review of cell classes (IT, PT, CT, Pvalb, Sst, Htr3a) and their connections. No model and no equations. Gives area-specific layer 4 (core-type thalamus in primary sensory cortex, matrix-type in higher areas) and the layer 6 to 4 projection as weak, with modulatory or inhibitory function proposed. [extract 1.12.542 §10 (a), (c)] | Not superseded. |
| George and Hawkins 2009, Towards a mathematical theory of cortical micro-circuits | 1.12.520 | Derives a laminar mapping of Hierarchical Temporal Memory belief propagation (eqs 1 to 10). Gives layer 5 regular-spiking and intrinsically bursting classes, and layer 1 as the feedback and timing broadcast layer. No parameters and no circuit-level fit. [extract 1.12.520 §2, §3, §10] | Not superseded. |
| Douglas and Martin 2004 | 1.12.503 | Anatomical canonical microcircuit. No equations. Layer 6 to 4 is "modulatory or driving (not decided by the paper)" (§7). [extract] | Not a model. |
| Bastos et al. 2012, canonical microcircuits for predictive coding | 1.12.504 | Mapping of predictive-coding populations to layers, with Figure 5 connection strengths from Thomson et al. 2002 and Haeusler and Maass 2007. [extract] | Not a model in lamina. |
| Grossberg, Hwang and Mingolla 2002, McCollough effect | 1.12.371 | FACADE boundary-surface model with a corticogeniculate gate on LGN. Single V1 population, no layer split, no TRN. [extract] | Not laminar; included for the LGN feedback form. |

## 3. Circuit

### 3.1 The populations and what drives them

The canonical S14 module, as the papers draw it, has these populations. The layer 6 to 4 pathway is treated in section 4.1.

Specific thalamus (first order, LGN; second order, pulvinar). Core cells project to layer 4 (driving) and to layer 6I by collateral (driving) [1.12.348 Table 2, p. 8]. Matrix cells prime layer 1 (1.12.348 p. 4, Fig 3c caption). Layer 6II feeds back to the relay cells as a modulatory input (1.12.348 Table 2, p. 8). The LGN feedback in RG01 is the layer 6 on-centre off-surround A and B of eqs 6 and 7 [1.12.354 eqs 4 to 7, p. 20 to 21], and in 1.12.371 a multiplicative gate on LGN output [1.12.371 eqs 16 to 17].

Thalamic reticular nucleus. GABAergic, electrically coupled, off-surround onto the specific thalamus and inhibitory onto the nonspecific nuclei [1.12.348 §1, Table 2]. Layer 6II drives it (1.12.348 Table 2, p. 8, driving). The paper gives no TRN-specific equation (1.12.348 §4.6). No other held paper models it. 1.12.320 §2 and 1.12.373 §2 name it only in words.

Nonspecific thalamus. Convergent input and TRN inhibition, projecting diffusely to layer 1 [1.12.348 §1.3.2; 1.12.320 p. 18 l. 707 to 708]. Its burst is the arousal that orients a reset [1.12.320 p. 18 l. 708 to 709]. It projects to layer 5 apical dendrites through layer 1 with modulatory effect [1.12.348 Table 2].

Layer 1. Apical target of layer 5 cells and of top-down feedback. In SMART layer 1 has no cells, only dendrites; it receives the matrix priming (1.12.348 p. 4, Fig 3c caption) and the nonspecific arousal (1.12.320 p. 17 caption). In 2021 it receives V2 layer 6 feedback [1.12.301 §2, pathway 11 as the R1 reader labels it; see section 9]. No layer 1 population has its own equation in any held paper. George and Hawkins 2009 call layer 1 the broadcast layer for feedback from higher cortex and for the timing signal from non-specific thalamus (1.12.520 p. 13, lines 1041 to 1055); layer 2/3 cells take feedback through their layer 1 apical dendrites (p. 14). Harris and Shepherd 2015 report that matrix-type thalamus projects to layer 1 and avoids layer 4 (1.12.542 §10 (b)).

Layer 2/3. Bipole cells with long-range horizontal axons, V2 reach longer than V1 [1.12.301 Fig 5 caption, §2.2]. Receives layer 4 driving input [1.12.354 eq 20; 1.12.298 eq 5]. Sends a driving route to layer 5 and to layer 6II, both printed in SMART Table 2 [1.12.348 Table 2, p. 8]. Sends an excitatory topographic route to layer 6 in 2021 [1.12.301 §4.3]. Layer 2/3 interneurons provide inhibition with the disynaptic form of RG01 eq 21 [1.12.354].

Layer 3B. Binocular disparity cells between layer 4 and layer 2/3A in V1 only, in the 3D model [1.12.301 §5.2; 1.12.414 §2, p. 13]. Absent from SMART (1.12.348 §4.2, the populations simulated).

Layer 4. Spiny stellate excitatory cells driven by the LGN (V1) or by V1 layer 2/3 with the pulvinar (V2) (1.12.348 §1.3.1, p. 10). Harris and Shepherd 2015 say the thalamic input differs by area. Core-type thalamus drives primary sensory layer 4 with little other input; matrix-type thalamus in secondary somatosensory and auditory cortex terminates heavily in layer 4 (1.12.542 §10 (a), (c)). The same review places the greatest differences between areas and species in layer 4 (1.12.542 §1). Layer 4 interneurons carry the off-surround. In cARTWORD the layer 4 populations are E (lower) and X (upper) [1.12.302 eq 8, eq 15].

Layer 5. In SMART, layer 5 pyramids receive layer 2/3 driving input and a modulatory nonspecific input in layer 1 through their apical dendrites, and they drive the pulvinar, L6I and L6II (1.12.348 Table 2, p. 8; Fig 3a). The arousal burst resets through layer 6I (§2.6, p. 21). The 2021 chapter gives it the role of relaying V2 layer 6 feedback to V1 layer 6 through layer 1 apical dendrites [1.12.287 p. 363 l. 880 to 885; 1.12.301 §4.3]. The 2021 review adds horizontal axons from layer 5 to layer 6 [1.12.301 §5.3, lines 1099 to 1102]. Layer 5 interneurons are in the LIST PARSE text but omitted from its simulations as a relay [1.12.398 A.5, p. 98]. George and Hawkins 2009 give two layer 5 pyramidal classes: regular-spiking (RS), with apical dendrites mostly in superficial layer 4, and intrinsically bursting (IB), with apical dendrites into layer 1, where the IB cells take the timing signal (1.12.520 p. 15, lines 1285 to 1312). The authors do not know the inputs to RS cells (p. 15, lines 1319 to 1320). Harris and Shepherd 2015 describe L5A and L5B IT cells and L5B PT cells, which core-type thalamus can drive alone (1.12.542 §2, §10 (b)). No layer 5 population exists in the cARTWORD, RG01, sLAMINART or lamina code.

Layer 6. SMART splits layer 6 into 6I, which sends a habituative on-centre to layer 4 that Table 2 labels modulatory, and an off-surround that drives layer 4 interneurons, and 6II, which feeds the TRN (driving) and the relay cells (modulatory) (1.12.348 Table 2, p. 8). The 2021 review, RG01, 1.12.414 and cARTWORD use one layer 6 population [1.12.301 §2; 1.12.414 §10; 1.12.302 §2]. Harris and Shepherd 2015 separate CT neurons, which receive little thalamic or local input and send modulatory synapses to thalamus, from IT cells in layer 6 (1.12.542 §2). George and Hawkins 2009 place the feedback message cells in layer 6 (1.12.520 p. 16).

Acetylcholine. Nucleus basalis releases ACh in layer 5 and reduces its afterhyperpolarization, with time constants 80 and 100 ms for AHP and 5 and 6 ms for the ACh gate, eq 28 [1.12.348 §4.7, §2.8, p. 30]. The ACh gate (eq 28) is used only in Figures 12 and 19 (1.12.348 §4.2, p. 27).

### 3.2 Per-area variation

The table gives the layers and pathways each modelled area has. "Absent" means the paper's model has no population or route there. The 2021 review, 1.12.287 and 1.12.414 describe the same design for V1 and V2 with the differences stated in the text.

| Layer or element | SMART 2008, V1 | SMART 2008, V2 | 2021 review, V1 and V2 | RG01 LAMINART, V1 | RG01 LAMINART, V2 | 3D LAMINART (1.12.414) | sLAMINART (1.12.476) | cARTWORD (1.12.302) | LIST PARSE (1.12.398) |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Thalamus driving layer 4 | LGN, core | Pulvinar (second order), with core and matrix | LGN only; no thalamic loop beyond LGN [1.12.301 §10] | LGN (eq 4) | None; V2 layer 4 from V1 layer 2/3 (eq 23) | LGN | Not modelled; layer 4 current X_i [1.12.476 eq 11] | Item input I (not a thalamus) | Item input I, pulse [1.12.398 §4.1.1] |
| Thalamic reticular nucleus | Present | Present | Not in model | Absent | Absent | Absent | Absent | Absent | Absent |
| Nonspecific thalamus | Present, to layer 1 | Absent (one nonspecific nucleus, in the primary loop only, §4.1 p. 25) | Absent | Absent | Absent | Absent | Absent | Absent | Absent |
| Layer 1 | Apical target; arousal from nonspecific thalamus | Same | Apical target of V2 layer 6 feedback | Target of V2 layer 6 feedback (eq 14 v21 term, applied directly to layer 6; no layer 1 population) | Same | Apical target | Absent | Absent | Absent |
| Layer 2/3 | Bipole, drives layers 5 and 6II | Same | Bipole, long-range horizontal, longer in V2 | z and s populations (eqs 20 and 21) | Not in the equation set; layer 6 and layer 4 only (eqs 22, 23) | Bipole | Bipole, spiking (eqs 11 to 17) | Upper item chunks C^I, lower list chunks C^L | Chunks C_j, masking field (eq 5) |
| Layer 3B | Absent | Absent | V1 only, binocular | Absent | Absent | V1 only | Absent | Absent | Absent |
| Layer 4 | LGN-driven, with 6I modulatory on-centre | V1 layer 2/3 plus pulvinar | Present in both; LGN drives V1 | y, Hill off-surround (eq 18) | y, V12(4) = 5 from V1 F(z) (eq 23) | Present | Present, one soma per cell (eq 11) | E, X (eqs 8, 15) | X (eq 2) |
| Layer 5 | Pulvinar driver; burst; apical modulatory | Same | Apical relay of V2 layer 6 feedback; horizontal to layer 6 | Absent (folded feedback enters layer 6 directly through v21 and F(z)) | Same | Apical; horizontal to layer 6 (§2) | Absent | Absent | Relay in text only (A.5) |
| Layer 6 | 6I (habituative on-centre to layer 4, modulatory by Table 2 label) and 6II (to relay cells modulatory, to TRN driving) | Same | One population, four inputs [1.12.301 §10] | x, equilibrium, drives alpha C, phi F(z), att, V21 (eq 14/15) | x, drives V12(6) F(z), phi F(z), att (eq 22) | One population | Absent | F (lower), Y (upper) | Y (eq 3) |
| Acetylcholine | Layer 5 excitability | Same | Not in the text read | Absent | Absent | Absent | Absent | Absent | Absent |
| Gamma band | 20 to 70 Hz | 20 to 70 Hz | Not printed | Not printed | Not printed | Not printed | 20 to 40 Hz coherence; LFP peak 30 to 50 Hz | Not printed | Not printed |
| Beta band | 4 to 20 Hz (p. 2, §1.1); 12 to 30 Hz (p. 23, §2.10); 8 to 20 Hz (Fig 14, p. 20); 8 to 10 Hz (§4.10, p. 31) | Same | Not printed | Not printed | Not printed | Not printed | Not simulated | Not printed | Not printed |

The table answers the per-area question for the eight areas the papers model. The layers present in each area are those the papers draw, and the absence of a row means the paper does not draw it.

### 3.3 Oscillation bands

| Source | Gamma | Beta | Other printed values | Locator |
| --- | --- | --- | --- | --- |
| SMART (1.12.348) | 20 to 70 Hz (pp. 2, 20, 23, 31) | 4 to 20 Hz (p. 2, §1.1); 12 to 30 Hz (p. 23, §2.10) | Fig 14 caption (p. 20) "alpha and beta, 8 to 20 Hz"; §4.10 (p. 31) "8 to 10 (alpha and beta)", printed in the rendered page | 1.12.348 §9 item 1 |
| CLEARS (1.12.320) | 20 to 70 Hz | 4 to 20 Hz | none | p. 18 l. 677 and 683 |
| ART review (1.12.373) | 20 to 70 Hz | 4 to 20 Hz | Berke et al. 2008 reference titled "23 to 30 Hz" sits outside its own beta range (§9) | sec 32, p. 19 to 20; sec 38.1, p. 21 and reference p. 41 |
| 2021 attention review (1.12.351) | not printed ("fast gamma") | not printed ("slower beta") | none | sec 4.2 |
| 2025 spiking review (1.12.405) | not printed | not printed | alpha 6 to 16 Hz quoted from Buffalo et al. | lines 584 to 594 |
| 2007 chapter (1.12.414) | not printed | not printed | none | p. 14 |
| sLAMINART (1.12.476) | 20 to 40 Hz coherence (p. 21 l. 739); above 20 Hz (p. 21 l. 718) | not simulated | LFP peak "upper 30 Hz to 50 Hz" (p. 35) | Figs 11, 12 |
| Bastos et al. 2012 (1.12.504) | not printed | not printed | superficial gamma, deep alpha or beta, cited to Buffalo 2011 and others | PDF p. 2, 16 |

SMART prints beta four ways: 4 to 20 Hz (p. 2), 12 to 30 Hz (p. 23), 8 to 20 Hz (Fig 14 caption, p. 20, alpha and beta together) and 8 to 10 Hz (§4.10, p. 31, on the rendered page). The 2007 and 2013 reviews give 4 to 20 Hz. The band question is open (section 10).

## 4. Equations of record

### 4.1 The layer 6 to layer 4 pathway

This is the central question of S14. The pathway is printed in five forms across the modelling papers, and the 2021 summaries give a sixth, verbal form. The table records each form, its stated role in the paper's own words, and the parameters that set its sign.

| Paper (locator) | Printed form of the layer 6 to 4 term | Stated role | Printed parameters | Net sign |
| --- | --- | --- | --- | --- |
| RG01 (1.12.354, eqs 17 to 19, pp. 23 to 24) | Eq 17: (1/delta_C) dy/dt = -y + (1 - y)(C + eta+ x) - (y + 1) f(sum W+ m). The term eta+ x sits in the excitatory bracket with no gate. Eq 19: (1/delta_m) dm/dt = -m + eta- x - m f(sum W- m). Eq 18 is the equilibrium of eq 17: y = (C + eta+ x - f(sum W+ m)) / (1 + C + eta+ x + f(sum W+ m)). | "Modulatory" in the authors' summary of pp. 10 to 11 and p. 21; the text says the on-centre is weak and inhibited into being modulatory. | eta+ 2.1, eta- 1.5 (p. 24); mu 2, nu 1.1, n 6 (p. 23) for f; delta_C 0.25; delta_m 0.01875. W+ and W- are unprinted (kernels in Figs 7, 8 only). | Not fixed by print. The direct path is excitatory and the path through m is inhibitory; their balance needs W+ and W-, which are not printed. [354 §10] |
| Yazdanbakhsh and Grossberg 2004 (1.12.298, eqs 2 and 4, pp. 6, 14 to 15) | Eq 4: dX4/dt = -X4 + (B - X4)(L + eta+ X6(t - dSy)) - X4 sum W-_j Y4(t - ...). Eq 2: dY4/dt = -Y4 + gamma X6(t - dSy) - Y4 sum W_j Y4. The layer 6 term sits in the same shunting bracket as the LGN term L. | "The excitatory effect of layer 6 on 4 is modulatory" (p. 6). "Can provide excitatory modulation of cell activities in layer 4, but not fire them fully" (p. 4). "The inhibition ensures that excitation from layer 6 to 4 has a modulatory effect" (p. 14). | eta+ 0.15 (p. 15); gamma 0.6 (p. 15); W- = 0.67 W (p. 15); interneuron kernel sigma 4, half-bipole sigma 6 (p. 15). | Stated modulatory. The text says the layer 6 excitation with interneuron inhibition raises layer 4 "just slightly" when L is removed (p. 15). Shown by simulation (Fig 4, p. 10). [298 §10] |
| cARTWORD (1.12.302, eq 8 and eq 15) | Eq 8 (layer 4, lower area): dE/dt = -0.1 E + (1 - E)(e I + e F Z^FE) - e E sum_{k != i}(I_k + F_k). Eq 15 (layer 4, upper area): dX/dt = -0.1 X + (1 - X)(2e C^I Z^IX + e Y) - 1.25 X sum_{k != i}(2e C^I_k Z^IX_k + e Y_k). The F term is gated by the habituative transmitter Z^FE (eq 9). | Not stated in the paper. §9 notes the paper does not discuss the choice of the driving form. | e 0.05 (p. 453); off-surround gain 1.25 on X (p. 454); gamma_F 0.65, epsilon 0.01, lambda 0.1, mu 3 for the gate (p. 452 to 453). | Not stated. The on-centre (e F Z) and the off-surround (e sum F_k) carry the same coefficient e. [302 §3, §9] |
| LIST PARSE (1.12.398, eq 2, p. 96) | dX/dt = -0.1 X + (1 - X)(I + e[Y]+) - F X sum_{k != i}(I_k + e[Y_k]+). The layer 6 to 4 term enters the excitatory bracket and the off-surround sum with the same e. | Not stated in the extract. | e 0.05 human, 0.2 monkey (eq 2, A.3, Table 3); F 1.25 human, 15 monkey. | Not stated; e and F were fitted to human serial recall (§5.1). [398 §4] |
| SMART 2008 (1.12.348, Table 2 p. 8, §2.2, read in full) | No rate equation. Table 2 gives the 6I to layer 4 path as "M On-center to 4", mediated by habituative synapses. The synapse has the dual-exponential time course of eq 3 and the transmitter law of eq 7. | Table 2 labels the on-centre modulatory. The phrase "subliminal priming" is in Table 2 for the chain of layer 6II cells onto layer 5, V1 layer 6I and layer 4 (p. 8). | Synaptic weight, conductance and time constants are in Supplementary Table 4, not printed. | Modulatory by Table 2 label. No printed balance and no net sign. |
| 2021 review (1.12.301 §4.3, §4.4) | Verbal only: "modulatory on-center off-surround" from layer 6 to layer 4, with the net "modulatory" (§4.3, lines 669 to 679). | Modulatory (§4.4, paraphrase; the review's wording is not quoted here). | none printed | Modulatory by statement. |
| 2021 chapter (1.12.287 §2, §9, §10) | Verbal. On-centre "approximately balanced" between excitation and inhibition (p. 363 l. 904 to 909); off-surround "driving" and "not modulatory" (p. 364 l. 950 to 961). | On-centre modulatory; Figure 10.8 label "inhibited down to being modulatory (priming, subthreshold)". | none printed | Modulatory by statement; the chapter gives no net sign. |
| 1.12.320, 1.12.373, 1.12.414 | Verbal. | Modulatory. | none | Modulatory by statement. |
| Grossberg and Raizada 2000 (1.12.422, eqs 17 and 18, p. 1428) | Layer 6 to layer 4 on-centre h+ x in the excitatory bracket of eq 17, with a W+ off-surround of layer 4 interneurons m; equilibrium in eq 18 | "modulatory (subthreshold)": the overlapping off-surround W+ cancels the on-centre (1.12.422 §10, p. 1428) | h+ 2.1 (A.5); W+ shown only as a kernel in Fig 10a, self-organized and scaled linearly | Modulatory by the authors' statement; no numeric W+ in print, so the sign is not computed. |
| Harris and Shepherd 2015 (1.12.542 §10 (c)) | Excitatory layer 6 to layer 4 projection, called weak in rodent ("weak compared to other interlaminar projections") | "proposed to have modulatory or inhibitory functions" (citing refs 36, 40 to 42) | none printed | Not decided; the review offers modulatory or inhibitory as the proposed functions. |
| Douglas and Martin 2004 (1.12.503 §7, p. 441) | Wide arbor of layer 6 onto layer 4 combined with thalamic afferents. | "Modulatory or driving (not decided by the paper)." | none | Not decided. |

Three facts follow from the table. Every printed equation puts the layer 6 to 4 term inside the excitatory bracket of the layer 4 population, so the form is driving. Each paper that calls the path modulatory gives the balance as the reason: the on-centre excitation and the off-surround inhibition are of similar size (1.12.287 p. 363; 1.12.301 §4.3). YG04 is the only printed set that states its own modulatory operating point with a simulated check on layer 6 alone (Fig 4, p. 10). RG01 and Grossberg and Raizada 2000 (1.12.422, p. 1428) say the on-centre is subthreshold because the overlapping W+ off-surround cancels it, but their W+ values are kernels in figures, so the sign is not computed from print.

[inferred] The build should use the driving form of RG01 eqs 17 and 19 and 1.12.422 eqs 17 and 18, because these are printed in full and lamina already implements the driving form (section 8). The net sign of the path is not fixed by print: it depends on W+ and W-, which are unprinted in RG01 (1.12.354 §4 p. 24; section 5.1). The modulatory regime should therefore come from YG04's printed operating point (eta+ 0.15, gamma 0.6, W- = 0.67 W), and RG01's eta+ 2.1 with eta- 1.5 should be treated as a calibration whose sign is open. The ratio eta+/gamma is 0.25 in YG04 and 1.4 in RG01 (eta+/eta- = 2.1/1.5). A falsifier: if a build with RG01's constants and W+ chosen so that f(sum W+ m) is weak drives layer 4 above threshold from layer 6 alone, that build is driving, not modulatory. The check is the YG04 Fig 4 setting (L removed, layer 6 input alone). The test is not run here.

### 4.2 Layer 6 shunt

RG01 eq 14: (1/delta_C) dx/dt = -x + (1 - x)(alpha C + phi F(z) + V21 x_V2 + att), alpha 0.5, phi 2, V21 1, delta_C 0.25 [1.12.354 eq 14, p. 23]. The equilibrium is x = P/(1 + P) with P the sum of the excitatory drives (eq 15). Kit form: shunt with no inhibitory coefficient, the e = 0 case.

cARTWORD F (layer 6, lower area), eq 4: dF/dt = -0.1 F + (1 - F){I + b E + [C^I - gamma_I]+ + 3 G f1([Y - gamma_Y]+) Z^YF} - 4 F sum_{k != i}[C^I_k - gamma_I]+ [1.12.302 eq 4, p. 452]. Here layer 6 receives layer 2/3 item feedback and a gated top-down term.

### 4.3 Layer 4 shunt

RG01 eq 17 and 18, as in section 4.1 [1.12.354 eqs 17, 18, pp. 24].

YG04 eq 4: as in section 4.1 [1.12.298 eq 4, p. 15].

cARTWORD E, eq 8 and X, eq 15 (section 4.1) [1.12.302 p. 453 to 454].

LIST PARSE eq 2 (section 4.1) [1.12.398 eq 2, p. 96].

### 4.4 Layer 2/3

RG01 eq 20, pyramids: (1/delta_z) dz/dt = -z + (1 - z)(lambda [y]+ + sum H F(z) + a(excit) att) - (z + psi) sum_r T+_rk s_r, with lambda 1.5, a(excit) 3, psi 0.5, delta_z 0.0125 [1.12.354 eq 20, p. 25].

RG01 eq 21, interneurons: (1/delta_s) ds/dt = -s + sum H F(z) + a(inhib) att - s sum_r T-_rk s_r, delta_s 2.5, a(inhib) 0.5 [1.12.354 eq 21, p. 25]. The inhibitory sum is printed without its summation sign and is read as a sum over r [1.12.354 §9].

YG04 eq 5, layer 2/3 excitatory: a rectified layer 4 drive and half-Gaussian bipole kernels, with shunting inhibition C = 1.7 from interneurons Y(2/3,L/R); eq 6 interneurons with D = 1.2 [1.12.298 eq 5, eq 6, p. 15 to 16].

LIST PARSE chunk eq 5: dC_j/dt = -0.1 C_j + (1 - C_j)[20/(10 + J) sum_i [X_i]+ W_ij + 0.001 J f1(C_j)] - 2[1 + C_j] sum_k f1(C_k) K(1 + K^J)/sum_k K(1 + K^J) [1.12.398 eq 5, p. 97].

cARTWORD C^L, eq 17 [1.12.302 p. 454 to 455]. Covered by S09.

### 4.5 Layer 4 interneuron

RG01 eq 19 (section 4.1 of this document) [1.12.354 p. 24]. YG04 eq 2 [1.12.298 p. 14].

### 4.6 Habituative transmitter gates

cARTWORD gates: eq 7 (Y to F), eq 9 (F to E), eq 11 (E to C^I), eq 14 (C^I to Y), eq 16 (C^I to X), eq 18 (X to C^L), eq 19 (self-excitation). All have the form dZ/dt = epsilon (1 - Z) - Z (lambda s + mu s^2), with epsilon 0.01, lambda 0.1, mu 3 (p. 452). [1.12.302 eq 7 to 19]

SMART eq 7: dz/dt = (B - z)/tau - epsilon delta(t) z, with B = 1, 0 < epsilon < 1, 0.1 < tau < 500 ms (1.12.348 eq 7, p. 29, §4.4). This is a spike-triggered depletion, not the cARTWORD form.

Grossberg 2013 eq 2 and 2021 eq 2: dy/dt = H (K - y) - L f(x) y, the mass-action form, with no lambda or mu term [1.12.373 eq 2, p. 3; 1.12.351 eq 2, p. 201].

### 4.7 Layer 6 to layer 4 in layer 6 to layer 6 and V2

RG01 eq 22, V2 layer 6: (1/delta_C) dx_V2/dt = -x_V2 + (1 - x_V2)(V12(6) F(z_V1) + phi F(z_V2) + att), with V12(6) = 1 [1.12.354 eq 22, p. 25]. This is not the V1 equation with a term removed. The V1 alpha C term is replaced by V12(6) F(z_V1), and the V21 term is absent. The text on p. 24 and p. 25 says the V2 equations are "identical to those just given for V1" with the V2 to V1 term removed [1.12.354 §9]. The printed equation contradicts the text.

### 4.8 Shunting population law

The rate form used throughout the 2021 literature is dx_i/dt = -A x_i + (B - x_i) P_i - (x_i + C) Q_i, with P and Q the total excitation and inhibition. It is the cARTWORD eq 3 form (1.12.302 p. 452). 1.12.351 eq 1 (p. 201) and 1.12.373 eq 1 (p. 3) are related but differ: 1.12.373 eq 1 has (B − Cx) and (E + Fx) factors, and 1.12.351 eq 1 has (E x + F). The 2021 review's phrase "shunting laws" (1.12.301 §4.4, lines 784 to 800) refers to this form. SMART does not use it. SMART's membrane equations are conductance equations (eq 1: C_M dV/dt = sum I_i; eq 2: I_i = g (V_EQ - V)) (1.12.348 eqs 1 and 2, p. 26). The round-1 claim that SMART contradicts the 2021 "shunting" wording is a naming difference between a conductance form and a rate form, not a conflict in the printed equations [inferred].

### 4.9 SMART spiking equations (1.12.348, read in full)

Equations as printed in 1.12.348, transcribed from the rendered pages (pp. 26 to 31). None is a rate equation. The extract reads eq 5 with f_N undefined, and eq 15 may carry a typo (section 9 of this document).

| Eq | Printed form (page) | Note |
|---|---|---|
| 1 | C_M dV/dt = sum over i of I_i (p. 26) | Membrane per compartment; C_M not printed. |
| 2 | I_i = g_Ch (V_EQ − V) (p. 26) | Conductance; for an intercompartmental current g_Ch = g_ml D/(4 L^2). |
| 3 | AHP conductance g(t) = p/(τ_f − τ_r) (exp(−t/τ_f) − exp(−t/τ_r)) (p. 27) | Dual exponential, τ_r 80 ms, τ_f 100 ms (§4.7). Same form as the synaptic g(t). |
| 4 | max over t of the eq 3 form = 1 (p. 27) | Fixes the normaliser p. |
| 5 | dw_jk/dt = λ f_G(V_k, g_jk)(g_jk f_N(V_k)(w̆ − ŵ) + w_0 − w_jk) (p. 28) | Gated learning law. λ, w̆, ŵ and w_0 not printed; f_N undefined. |
| 6 | f_G: D + 1 at or above threshold; a slope of −10 over 0.1 ms; a slope of −D/25 over 25 ms; 0 otherwise (p. 28) | Spike-timed STDP window, continuous at both joins. D = (w̆ − w_0)/(ŵ − w̆) (p. 29). |
| 7 | dz/dt = (B − z)/τ − ε δ(t) z (p. 29) | Transmitter, B = 1, 0 < ε < 1, 0.1 < τ < 500 ms. Spike-triggered depletion. |
| 8 | δ(t) = 1 if V(t) < 0 and V(t − Δt) > V_θ (p. 29) | Spike detector: falling crossing of 0 mV from above V_θ = 30 mV. |
| 9 | I_K = ḡ_K n^4 (E_K − V) (p. 29) | Potassium current. |
| 10 | dn/dt = α_n(1 − n) − β_n n (p. 29) | Gate. |
| 11 to 12 | α_n = .032(15 − V)/(exp((15 − V)/5) − 1); β_n = .5 exp((10 − V)/40) (p. 29) | Rate functions. |
| 13 | I_Na = m^3 h ḡ_Na (E_Na − V) (p. 29) | Sodium current. |
| 14 to 19 | dm/dt; α_m = .032(13 − V)/(exp((13 − V)/4) − 1); β_m = −.28(40 − V)/(exp((40 − V)/5) − 1); dh/dt; α_h = .128 exp((27 − V)/18); β_h = 4/(exp((40 − V)/5) + 1) (p. 29) | Gate rate functions. α_m as printed (§9 item 9). |
| 20 | I_leak = −(g_leak N_leak/(πDL)) V, E_leak = 0 mV (p. 29) | Conflicts with the Table 3 E_L values (§9 item 7). |
| 21 | I_Ca = ḡ_Ca m^3 h (E_Ca − V) (p. 29) | T current, thalamic cells and nonspecific nucleus (§4.6). |
| 22 to 27 | dm/dt = (m∞ − m)/τ_m; τ_m = 1/(exp(−(63 − V)/7.8) + 1); m∞ = 2.44 + 2.506×10^−2 exp(−9.84×10^−2 V); dh/dt = (h∞ − h)/τ_h; τ_h = 1/(exp(−(83 − V)/6.3) + 1); h∞ = 19.5 + 7.171×10^−2 exp(−10.54×10^−2 V) (p. 29) | Printed with no fraction bar. At −60 mV, m∞ ≈ 11.6 and h∞ ≈ 59, which are not gating variables (§9 item 8). |
| 28 | g* = 1 − p/(τ_f − τ_r)(exp(−t/τ_f) − exp(−t/τ_r)) (p. 30) | ACh gate on the AHP conductance; τ_r 5 ms, τ_f 6 ms. Used only in Figs 12 and 19. Normaliser p not given. |
| 29 | w_ij = Gaussian kernel, mean μ, s.d. σ (p. 30) | Values not printed. |
| 30 to 33 | V_e = (1/(4πσ))(I/r terms); CSD = (V_e+1 + V_e−1 − 2V_e)/Δx (p. 31) | Analysis only; σ = 15 mS/cm. |

### 4.10 Instar and outstar laws

The layer-level learning laws in the S14 papers are these.

LIST PARSE eq 6, layer 4 to layer 2/3 instar: dW_ij/dt = a1 f2(C_j)[(1 - W_ij) d1 X_i - h1 W_ij sum_{k != i} X_k], a1 = d1 = 1, h1 = 2 [1.12.398 eq 6, p. 97].

LIST PARSE eq 8, layer 2/3 to layer 6 outstar: dM_ji/dt = a2 f2(C_j)[Y_i - M_ji], a2 = 1 [1.12.398 eq 8, p. 98].

2013 review eq 3 and eq 4: outstar dz_ij/dt = M f_i(x_i)[h_j(x_j) - z_ij] and instar dz_ij/dt = M f_j(x_j)[h_i(x_i) - z_ij] [1.12.373 eq 3, 4, p. 3].

cARTWORD eq 17 is the activity equation of the list-chunk field C^L (1.12.302 p. 454 to 455), not an instar with a learning law. Learning is not simulated; W is set by hand (1.12.302 §10).

Lamina's InstarLaw follows the KG14 form, not 1.12.373 eq 4 or the 1976 eq 6 (section 8 and section 9 in the S15 treatment) [inferred from 1.12.302 and r2 notes].

## 5. Parameters

Printed values for the models this document recommends or compares. Locator is the extract and printed page or equation. "Printed" means the paper prints the value. Engineered or fitted status follows each paper.

### 5.1 RG01 (1.12.354), V1 and V2

| Symbol | Value | Locator | Status in paper |
| --- | --- | --- | --- |
| alpha | 0.5 | p. 23, after eq 15 | chosen |
| phi | 2.0 | p. 23 | chosen |
| Gamma (threshold of F, eq 13) | 0.2 | p. 13 and p. 23 | chosen |
| V21 | 1 | p. 23 | chosen |
| delta_C | 0.25 | p. 23 | chosen |
| mu, nu, n (eq 16) | 2, 1.1, 6 | p. 23 | chosen |
| eta+ | 2.1 | p. 24 | chosen |
| eta- | 1.5 | p. 24 | chosen |
| delta_m | 0.01875 | p. 24 | chosen |
| delta_z, delta_s | 0.0125, 2.5 | p. 25 | chosen |
| lambda | 1.5 | p. 25 | chosen |
| psi | 0.5 | p. 25 | chosen |
| a(excit), a(inhib) | 3, 0.5 | p. 25 | chosen |
| V12(6), V12(4) | 1, 5 | p. 25 | chosen |
| V2 T+ scale | 0.625 | p. 27 | derivation not stated in the paper |
| T+ (V1, 2 by 2) | 0.9032, 0.1384, 0.1282, 0.8443 | p. 27 | RG01 calls them self-organised (Grossberg and Williamson 2000); the developmental report prints no T values, so their provenance stops at RG01 [1.12.459 §10] |
| T- (V1, 2 by 2) | 0.2719, 0.0428, 0.0388, 0.2506 | p. 27 | self-organised |
| attention SD | 1.5 | p. 26 | chosen |
| sigma1, sigma2 (front end) | 1, 0.5 | p. 20, 22 | chosen |

Unprinted: W+, W- (images only, Figs 7 and 8), the attention Gaussian formula, the time step, the integrator, the initial state and the stopping rule. The engineered options in `LaminartCore5Cg4` are not printed (section 8).

### 5.2 YG04 (1.12.298)

| Symbol | Value | Locator | Status |
| --- | --- | --- | --- |
| B | 1 | eq 1, p. 14 | chosen |
| L_i | 5 | p. 14 | chosen; swept 2 to 5 in Fig 7 |
| alpha | 0 (Fig 3), 7 (Fig 6) | p. 14 | chosen |
| d_Sy | 1 ms | p. 14 | literature (Kandel et al. 1985) |
| d_Ax | 2 ms per unit | p. 15 | derived from conduction speed |
| gamma | 0.6 | p. 15 | chosen; no rule printed |
| eta+ | 0.15 | p. 15 | chosen; no rule printed |
| W- | 0.67 W | p. 15 | chosen |
| sigma (interneuron kernel) | 4 | p. 15 | chosen |
| sigma (half-bipole kernel) | 6, extent 9 each side | p. 15 to 16 | derived from a 4.4 degree gap |
| C, D | 1.7, 1.2 | p. 16 | chosen |
| dt | 0.0002 s, forward Euler | p. 16 | numerical |

Unprinted: M (the sum bound in eqs 2, 4 and 6), the extent of W, the amplitude measure of Fig 7 (read from the plot), and the initial activity range (only the Fig 3 caption gives 0.2 to 0.8).

### 5.3 cARTWORD (1.12.302)

| Symbol | Value | Locator |
| --- | --- | --- |
| epsilon, lambda, mu (gates) | 0.01, 0.1, 3 | p. 452 text |
| b | 0.2 | p. 452, eq 4 |
| e | 0.05 | p. 453, eq 8 |
| top-down gain, off-surround on F | 3, 4 | eq 4 |
| off-surround on X | 1.25 | eq 15 |
| gamma_I, gamma_Y, gamma_F, gamma_L | 0.5, 0.5, 0.65, 0.2 | p. 452 to 453 |
| psi | 0.125 | p. 453, eq 10 |
| d, eta | 0.7, 8 | p. 454, eq 13 |
| chunk gain, time constant | 70 over |J|, 0.5 | eq 17 |
| f1, f2, g half-saturation (squared) | 0.01, 1, 0.2 | eqs 5, 12, 20 |

Unprinted: dt and the integrator (p. 449), the initial gate values, the noise generator.

### 5.4 LIST PARSE (1.12.398)

| Symbol | Value | Locator |
| --- | --- | --- |
| decay | 0.1 | eqs 2, 3, 5 |
| e (layer 6 to 4) | 0.05 human, 0.2 monkey | eq 2, A.3, Table 3 |
| F (volitional gain) | 1.25 human, 15 monkey | eq 2, A.3, Table 3 |
| b (layer 4 to 6) | 0.7 (A.3) or 0.2 (Table 3) for human; 2.3 (A.3) or 2 (§5.11) for monkey | A.3, Table 3, §5.11 |
| a1, d1, h1, a2 | 1, 1, 2, 1 | A.5 |
| noise SD | 0.015 (A.2); variance 0.015 (§5.1); variance 0.23 (Table 3) | A.2, §5.1, Table 3 |

The b and noise values conflict across the paper's own text (section 9).

### 5.5 SMART (1.12.348)

Sheet 1.2 mm thick, 9 by 9 neural sheets (§4.1, p. 25). Spike threshold 30 mV (eq 8). E_K −90 mV and E_Na 50 mV for all neurons, E_leak 0 mV (§4.5, p. 29), which conflicts with Table 3 (§9 item 7). g_Ca 250 mS/cm^2 and E_Ca 180 mV (§4.6, p. 30), which conflicts with the 10 mS/cm^2 Table 3 prints for relay, matrix and TRN dendrites (§9 item 6). AHP τ_r 80 and τ_f 100 ms; ACh gate τ_r 5 and τ_f 6 ms (§4.7, p. 30). Stimulus: 40 Hz on five relay cells (§4.9). Unprinted: λ, the weight bounds, the synapse and delay constants (Supplementary Table 4), C_M, the gap-junction conductance and the integrator.

### 5.6 sLAMINART (1.12.476)

Membrane C_M 1 uF/cm^2. Layer 4 to layer 2/3 AMPA g_max 0.049 mS/cm^2, tau_r 2 ms and tau_f 4 ms, delta 3 ms (Table 3, p. 16). Interneuron to pyramid GABA g_max 1.8 mS/cm^2 with E -60 mV, tau 2 and 7 ms (Table 3). Integration step 0.05, 0.02 or 0.01 ms, chosen by accuracy (p. 33). These are engineering-grade constants; the paper marks them chosen.

## 6. Interfaces

Signals into and out of S14. Sign is the sign on the target. Time scale is the printed one where the paper gives it.

| Source to target | Signal | Sign | Type | Time scale | S-id | Locator |
| --- | --- | --- | --- | --- | --- | --- |
| LGN core to layer 4 | Bottom-up drive L | excitatory | driving | 1 to 10 ms after the layer 4 spike | S01 | 1.12.348 §2.1 |
| LGN core to layer 6I | Collateral drive | excitatory | driving | fast | S01 | 1.12.348 Table 2, p. 8 |
| Layer 6I to layer 4 | On-centre off-surround | excitatory on-centre, inhibitory surround | modulatory (Table 2 label, SMART; by balance, RG01) | gamma cycle | S02, S03 | 1.12.348 Table 2, p. 8; 1.12.354 eqs 17 to 19 |
| Layer 4 interneurons to layer 4 | Off-surround | inhibitory | shunting | fast | within S14 | 1.12.298 eq 4 |
| Layer 2/3 to layers 5 and 6II | Feedforward | excitatory | driving | fast | S02 | 1.12.348 Table 2 |
| Layer 2/3 to layer 6 (topographic) | Horizontal groupings | excitatory | driving | fast | S02 | 1.12.301 §4.3 |
| Layer 5 to pulvinar | Driver | excitatory | driving | fast | S06 | 1.12.348 Table 2, Fig 3a |
| Layer 6 CT to specific thalamus | Modulatory synapse | excitatory | modulatory | not given | S07 | 1.12.542 §2 (CT row), §10 (c) |
| Layer 5 IB to non-specific thalamus | Belief-timing burst | excitatory | timing (reset of cycle) | duration | S07, S08 | 1.12.520 p. 15, lines 1286 to 1289 |
| Layer 1 feedback broadcast to layer 2/3 apical | Feedback P(G given e-plus) | excitatory | driving (top-down) | one step | S06 | 1.12.520 p. 13, lines 1048 to 1052 |
| Layer 6II to relay cells | Top-down modulatory input | excitatory | modulatory | not printed as a rate | S07 | 1.12.348 Table 2, p. 8 |
| Layer 6II to TRN | Top-down | excitatory | driving | fast | S07 | 1.12.348 Table 2, p. 8 |
| TRN to specific thalamus | Off-surround | inhibitory | inhibitory | fast | S07 | 1.12.348 §1.3.1 |
| TRN to nonspecific thalamus | Inhibition | inhibitory | inhibitory | fast | S08 | 1.12.348 Table 2 |
| TRN to TRN | Gap junction | synchronising | coupling | fast | within TRN | 1.12.348 Table 2 |
| Nonspecific thalamus to layers 1 and 5 apical | Arousal | excitatory | modulatory; reset | about 50 ms (§2.5, pp. 19 to 20) | S07, S08 | 1.12.348 Table 2, p. 8; §2.5; 1.12.320 p. 18 |
| Layer 5 burst to layer 6I to layer 4 | Reset | excitatory, then inhibitory | reset | not printed as a rate | S07 | 1.12.348 §2.6, p. 21 |
| Nucleus basalis ACh to layer 5 | Vigilance, AHP reduction | modulatory | gate | ACh 5 and 6 ms; AHP 80 and 100 ms | S10 | 1.12.348 eq 28, §2.8 |
| Layer 6 of V2 to layer 1 apical of V1 layer 5 | Top-down attention | excitatory | modulatory | not printed as a rate | S06, S07 | 1.12.348 Table 2, p. 8; Fig 3b, p. 4 |
| V2 layer 6 to V1 layer 6 (RG01) | v21 term | excitatory | modulatory feedback | fast | S06 | 1.12.354 eq 14 |
| V1 layer 6 to LGN | A and B | modulatory | gain | fast | S01 | 1.12.354 eqs 4 to 7 |
| Attention Gaussian to layer 6 | att | excitatory | modulatory | fast | S06 (not modelled) | 1.12.354 eq 14, §2 |
| Matrix thalamus to layer 1 | Priming | excitatory | modulatory | not printed | S14 | 1.12.320 p. 17 caption |
| Volitional BG signal to layer 6 on-centre | Converts modulatory to driving | disinhibition | gating | per action | S10 | 1.12.301 §3.7; 1.12.398 eq 2 |
| Match at thalamic nucleus | Gamma | synchronising | driving | 20 to 70 Hz | S07 | 1.12.320 p. 18 |
| Mismatch | Beta; outside the STDP window | desynchronising | gating of learning | 4 to 20, 12 to 30 or 8 to 20 Hz (section 3.3) | S07 | 1.12.320 p. 18; 1.12.348 §1.1, §2.10, Fig 14 |

## 7. Results the subsystem must reproduce

These are the printed targets a build is held to. No paper in the held set prints a fit statistic for an S14 result. 1.12.476 (sLAMINART, sec 6) and 1.12.398 (LIST PARSE, sec 6) print none either: their comparisons are qualitative or curve-level.

| Result | Measure | Source | Locator |
| --- | --- | --- | --- |
| Gamma during match, drastically reduced in mismatch in favour of lower frequencies | Qualitative; no peak frequency printed | SMART | 1.12.348 Fig 14 caption, p. 20 |
| STDP window | Spikes within 10 to 20 ms | SMART, quoted from experiment, not computed | 1.12.348 p. 2, §1.1; p. 24, §3; 1.12.320 p. 18 |
| Mismatch negativity in nonspecific nucleus | Data: deflections at 30 to 80 ms and 135 to 170 ms in MGcm, none in MGv. Model: first increase near 50 ms, second near 150 ms | Kraus et al. 1994 data, 1.12.348 Fig 9c caption, p. 15; §2.5, pp. 19 to 20 |
| TRN competition | Stimulation of one nonspecific nucleus stops tonic firing in another | 1.12.348 Fig 13a (data), Fig 13e (simulation), p. 19 |
| Model tonic firing of nonspecific cells | 187 Hz (simulation) | 1.12.348 Fig 13c caption, p. 19 |
| Cross-correlation peak between adjacent V1 cells | Near 50 Hz (Friedman-Hill et al. 2000 data); model layer 4 pair shows a similar spectrum | 1.12.348 Fig 15, §2.10 |
| Synchrony at distance | Distant areas synchronise at lower frequencies, local areas at gamma (von Stein et al. 2000 data) | 1.12.348 Fig 16 caption, p. 22 (bins 2 to 4, 4 to 8, 8 to 12, 12 to 20, 20 to 100 Hz); §2.10, p. 23 |
| Layer 6 stimulation evokes weaker layer 4 EPSPs than LGN | Qualitative | 1.12.348 §2.2, p. 18 (Stratford et al. 1996, cited as data); 1.12.287 Fig 10.8, p. 360 with p. 359 | |
| ACh reduces firing adaptation in layer 5 | Qualitative | 1.12.348 Fig 12a, p. 18 (Saar et al. 2001) |
| Synchrony by phase: phase s.d. about 1 ms after fast synchronisation, rising to about 2 ms | Quantitative, from the text | YG04 Fig 3 caption, p. 8, p. 9 | 1.12.298 §6 |
| Layer 6 alone cannot fire layer 4 strongly | Qualitative | YG04 Fig 4, p. 10 | 1.12.298 §6 |
| Oscillation amplitude rises with LGN input | Real contour about 0.25 at input 2 to 0.41 at input 5; illusory 0.20 to 0.37 (read off the plot) | YG04 Fig 7b, p. 13 | 1.12.298 §6 [approximate] |
| Resynchronisation of bursts | About 100 ms after a real contour, about 300 ms after an illusory contour | sLAMINART Fig 10, p. 20 to 21 | 1.12.476 §6 |
| Gamma coherence band | 20 to 40 Hz | sLAMINART Fig 11, p. 21 | 1.12.476 §6 |
| LFP low-gamma peak | Upper 30 Hz to 50 Hz (p. 35); differs from the Fig 11 band | sLAMINART Fig 12, p. 22 to 23 | 1.12.476 §6, §9 |
| First spike later for illusory than real contour | More than 50 ms at all tested inputs | sLAMINART Fig 3D, p. 11 | 1.12.476 §6 |
| Layer 4 activity versus target contrast | Facilitation at low, suppression at high contrast; qualitative | RG01 Figs 1 to 4; 1.12.301 §6 | 1.12.354 §6 |
| Attention effect larger at low contrast | Qualitative | RG01 Fig 2 (De Weerd et al. 1999) | 1.12.354 §6 |
| Orientation-contrast suppression | Qualitative | RG01 Fig 3 (Knierim and Van Essen 1992) | 1.12.354 §6 |
| Attention spread along contours after about 200 ms | Qualitative | 1.12.500 Fig 2 (Roelfsema et al. 1998) | 1.12.500 §6 |
| cARTWORD resonant wave order and list chunk win | Qualitative | cARTWORD Figs 3, 5, 6, 7 | 1.12.302 §6 |

Figures that are qualitative in the papers are marked as such. The 2021 review and the 2007 chapter give no numbers.

## 8. lamina status

### 8.1 Which lamina class builds which layer role

Verified by reading the call sites in the code.

| Class | Used by | Lines | Layer role |
| --- | --- | --- | --- |
| `layer/Layer23` | `laminart/LaminartCircuit` (layers m, z, s through `integrated`); `laminart/LaminartFrontEnd` (LGN front end) | LaminartCircuit.java 262 to 275, 344 to 346; LaminartFrontEnd.java 252 | Integrated populations: layer 4 interneuron m, layer 2/3 z and s, LGN front end |
| `layer/EquilibriumLayer` | `laminart/LaminartCircuit` | LaminartCircuit.java 276 (layer 6 x, Shunt(1,1,0,1)); 277 (layer 4 y, Shunt(1,1,1,1) with Hill) | Equilibrium layer 6 and layer 4 in V1 and V2 |
| `layer/Layer4` | `cartword/CartwordCircuit` (lower E, upper X); `listparse/ListParseKitCircuit` (X); `kg14/Kg14Circuit` (x) | CartwordCircuit.java 110, 138; ListParseKitCircuit.java 120; Kg14Circuit.java 188 | Layer 4 role with on-centre drives and an off-surround |
| `layer/Layer6` | `cartword/CartwordCircuit` (F, Y); `listparse/ListParseKitCircuit` (Y); `listparse/ListParseRankCircuit` (87, 90); `listparse/ListParseMotorCircuit` (125); `kg14/Kg14Circuit` (194) | CartwordCircuit.java 102, 133; ListParseKitCircuit.java 127; ListParseRankCircuit.java 87, 90; ListParseMotorCircuit.java 125; Kg14Circuit.java 194 | Layer 6 role with modulatory terms and a rate gate |
| `layer/Layer23` (cARTWORD and KG14) | `cartword/CartwordCircuit` (CI, CL, lines 117, 145); `listparse/ListParseKitCircuit` (C, line 149); `kg14/Kg14Circuit` (220) | as listed | Layer 2/3 role with inhibition against a floor |

The brief's statement that the Layer4 and Layer6 kernels are used only in listparse and kg14 needs one addition. The cartword package also builds both kernels (section 9, item 1).

### 8.2 Constants against print

| Parameter group | Print | Code | Match |
| --- | --- | --- | --- |
| RG01 eq 14 to 23 constants | section 5.1 | `LaminartCircuit.java` 43 to 74: ALPHA .5, PHI 2, THETA_F .2, V21 1, MU 2, NU 1.1, NEXP 6, ETA_PLUS 2.1, ETA_MINUS 1.5, DELTA_M .01875, DELTA_Z .0125, DELTA_S 2.5, LAMBDA 1.5, PSI .5, A_EXCIT 3, A_INHIB .5, V12_6 1, V12_4 5, T_PLUS_V2_SCALE .625, ATT_SD 1.5 | Match with the print on the Options.PRINT setting (1.12.354 §11) |
| T+ and T- matrices | section 5.1 | `T_PLUS`, `T_MINUS` (LaminartCircuit.java 72 to 74), stored [source][target] | Values match; subscript convention is the code's reading |
| Eq 17 eta+ x in the excitatory bracket | driving | LaminartCircuit.java 232 (`y1Drives = {Linear(1, cur(c)), Linear(ETA_PLUS, cur(one.x()))}`) | Form matches eq 17 and 18 |
| Eq 19 eta- x into m | driving | LaminartCircuit.java 264 to 265 (`Linear(ETA_MINUS, cur(ar.x()))`) | Form matches |
| Eq 22 V2 layer 6 | printed form, no alpha C, no V21 | LaminartCircuit.java 246 to 247 (`x2Drives = {v12x, phi F(z), att}`) | Matches the printed eq 22, not the text's "identical" claim |
| YG04 eta+ 0.15, gamma 0.6, W- 0.67 W, sigma 4 and 6, C 1.7, D 1.2 | section 5.2 | None. `grep` finds no 0.15 or 0.6 constant in `laminart/` or `layer/` | Not built |
| cARTWORD eq 8 e F Z^FE in the excitatory bracket, e sum (I_k + F_k) off-surround | section 4.1 | `cartword/CartwordCircuit.java` 110 to 113 (`Gated(lp.e(), cur(F*B), ZFE*B)`, `OffSurround(lp.e(), ..., eSurTerms)`) | Form matches |
| LAMINART engineered options | not printed | `laminart/LaminartCore5Cg4.java` 28 to 33: wPlusScale .5254, cGain 4, lambda .9897, tPlusV1Scale .7801, gamma .2582, each marked "engineering" | Departures from print, labelled |
| LAMINART step | not printed | `LaminartCore5Cg4.java` 39: DT .1 "engineering" | Departure, labelled |

### 8.3 What is not built

The lamina code has no class for layer 5, layer 1, layer 3B, the nonspecific thalamus, the TRN, the pulvinar, spiking cells, SMART, the ACh gate or the burst term (grep of `src/main/java/com/hellblazer/lamina/cortical` for these terms returns only comments). The `Habituated` gate exists in `pathway/` and is used by cartword and kg14. The delay term of YG04 and sLAMINART has no counterpart in `laminart/`, `layer/` or `kernel/` (grep "delay" returns nothing, 1.12.298 §11).

## 9. Corrections and inconsistencies

Each line names what was said, what the print says, and where.

1. R1 part 2 §10 and the brief for this document say the Layer4, Layer6 and Layer23 kernels are used by `LaminartCircuit.layers` at lines 262 to 279. The print has no Layer4 or Layer6 there. Lines 262 to 279 build Layer23 (m, z, s) through `integrated` and EquilibriumLayer (x, y). The Layer4 and Layer6 kernels are used in listparse, kg14 and cartword (section 8.1). [1.12.298 §11, 1.12.503 §11, 1.12.287 §11]
2. R1 part 2 §7 C2 and R1 part 1 §3 give 2021 pathway numbers (2, 7, 8, 10, 11, 12). The 2021 review prints no pathway numbers, and the figures show none. The numbers are the reader's labels. [1.12.301 §9]
3. R1 part 2 §7 C5 says the "shunting" wording of 2021 and the conductance form of SMART conflict. The rate form of 1.12.302 eq 3 is the one the 2021 wording refers to; 1.12.351 eq 1 and 1.12.373 eq 1 are related but not the same form. SMART uses conductances. This is a naming difference between two forms. [section 4.8]
4. R1 part 2 C1 transcribes RG01 eq 17 without the Hill function. The print is f(sum W+ m) in eq 17 and in eq 18. [1.12.354 eqs 17, 18]
5. R1 part 2 §12 and §10 treat RG01 eq 15 as "layer 6 of V2 identical to V1". The print of eq 22 replaces alpha C with V12(6) F(z_V1) and drops V21. The text says "identical" (p. 24 to 25). [1.12.354 §9]
6. The analysis note `docs/research/laminart-analysis.md` lines 63 to 64 records the V2 layer 6 difference as a V21 omission and omits the alpha C replacement. [1.12.354 §9]
7. RG01 eq 3 prints (q - i)^2 where (q - j)^2 is meant. The analysis note line 43 says the same. Eq 7 says G is "defined by equation (4)"; it is eq 3. [1.12.354 §3, §9]
8. `laminart/LaminartFrontEnd.java` lines 42, 43 and 46 say C1, C2 and gamma are "page inferred; not read on the image". The printed pages are 21 and 22. [1.12.354 §11]
9. `laminart/LaminartCircuit.java` lines 43 to 46 cite equation numbers for constants that the print gives on pages 23 and 24. The pages are correct; the equation numbers are the print's. No defect. [1.12.354 §11]
10. R1 part 2 §12 cites 1.12.461 as a TR-2001 copy distinct from 1.12.500. The catalog resolves 1.12.461 to 1.12.500, and the file is TR-2001-12, not the 2003 Cerebral Cortex article. The catalog year and DOI for 1.12.500 are wrong for the file held. [1.12.500 §9; r2 notes]
11. R1 part 2 §12 asks 1.12.500 for the Fig 6 caption of the 2003 article. The file has Figures 1 to 4 only. [1.12.500 §10]
12. R1 part 2 C1 and R1 part 1 §2 treat YG04 and 2021 as using the same layer 6 to 4 form. YG04 puts the layer 6 term in the same bracket as the LGN term; RG01 puts it in a bracket with C and uses the m path as the inhibition. Their inhibitory paths differ in form (W- Y4 in YG04, f(sum W+ m) in RG01). [1.12.298 eq 4; 1.12.354 eq 17]
13. R1 part 1 §2 gives 1.12.373 as the "2012 book". The tumbler is the Neural Networks article of 2013 (volume 37). Catalog year 2012 is the online date. [1.12.373 §1; 1.12.351 §9]
14. SMART prints beta four ways (1.12.348 p. 2, p. 20, p. 23, p. 31). The 4 to 20 and 12 to 30 Hz statements conflict, and the paper does not settle which is its beta (section 3.3). [1.12.348 §9 item 1]
15. Berke et al. 2008 is cited in 1.12.373 §38.1 for beta, and its reference title is "23 to 30 Hz". The band sits outside the paper's own beta range. The 1.12.405 review gives the same citation as "rats" in one place and "mouse" in another. [1.12.373 §9; 1.12.405 §9]
16. 1.12.302 §9 says F and Y are layer 6 by text and "5/6" by Fig 1. The off-surround of eq 8 is called "layer 5/6 feature cells" in the text. The equation uses F_k, which is layer 6. [1.12.302 §9]
17. 1.12.398 A.5 says layer 5 interneurons "form part of the feedback pathway" and Figures 2 and 11 label the cells "5/6" with no layer 5 population. The simulations omit layer 5. [1.12.398 §2, §9]
18. The lamina code's `ListParseKitCircuit` gates the LIST PARSE outstar with f2 on [C]+. The print writes f2(C_j) with no rectifier. [1.12.398 eq 8; §11]
19. 1.12.476 eq 13 prints a positive exponent in the horizontal weight, e^{(m-i)^2/sigma^2}. A Gaussian needs the negative exponent. The text says Gaussian. [1.12.476 §9]
20. `layer/Layer4.java` javadoc says "No modulatory term: layer 4 is driven, not primed". This is true of the cARTWORD layer 4 (eq 8, eq 15), which the class documents. It is not a defect against LAMINART, which does not use the class. [1.12.287 §11; 1.12.302 eq 8]
21. Venue or year mismatches in the catalog: 1.12.298 (catalog: Neural Networks; file: TR 2004-005); 1.12.320 (catalog: Neural Networks; file: TR-07-013); 1.12.398 (catalog: Psychological Review 2008; file: TR-08-002, 2006); 1.12.414 (catalog: Progress in Brain Research; file: TR 2006-008); 1.12.405 (catalog: no author, year 0). [1.12.298 §9 item 4; 1.12.320 §9; 1.12.398 §9; 1.12.414 §1; 1.12.405 §1]
22. The earlier note that 1.12.372 might duplicate 1.12.500 or 1.12.354 was wrong: 1.12.372 is Ames and Grossberg 2008 on speaker normalization. 1.12.344 carries the catalog record of the Raizada and Grossberg laminar-architecture article, but its file is Grossberg 2007, a later revision of 1.12.414; the 2003 article is not held. [1.12.344 header]
23. 1.12.302 says the cARTWORD eq 14 right side uses Z^IX where the left side is Z^IY. The code reads its own gate. This is an S09 matter, recorded here because the S14 layer 6 Y population depends on it. [1.12.302 §9]
24. The round-1 claim that the 2021 review "states the layer 4 universality ... in all perceptual and cognitive neocortical areas" (R1 part 2 C4) is confirmed at §4.6 lines 854 to 856. The Fig 5 caption quote in R1 part 2 C4 is not in the extract and is not checked here. [1.12.301 §4.6]
25. 1.12.414 does not state the universality claim R1 part 2 §10 attributes to it. Its "long-term goal" wording is at p. 3. [1.12.414 §10]
26. Douglas and Martin 1989 is cited in 1.12.503 and 1.12.504 as "Douglas, Martin and Whitteridge". The 1.12.503 reference has "Witteridge". [1.12.503 §9]

27. Harris and Shepherd 2015 do not say layer 4 is absent from rodent V1. They say spiny stellate cells are found in V1 of cat and monkey but not rodent, and that agranular areas "may nevertheless possess a rudimentary L4" (1.12.542 §10 (a), §9 item 1). The S14 statement that layer 4 is absent from rodent V1 reads a spiny-cell statement as a layer statement.
28. George and Hawkins 2009 Table 3 row 4 places layer 5 RS apical dendrites in "superficial layer 4 and bottom of layer 3" (p. 17); the text on p. 15 says "mostly in superficial layer 4" (1.12.520 §9).
29. George and Hawkins 2009 says the belief equations differ from the forward equation by a top-down factor P(g_k given e-plus_0) (p. 7, lines 615 to 618). Eq 7 has no such factor (1.12.520 §9).
30. The Harris and Shepherd Table 1 header spans two cells in the markdown copy, so the IT column labels sit in the wrong cells; references 30 and 34 lack volume and pages (1.12.542 §9 items 3, 4). Neither changes a claim.

## 10. Open items

1. The layer 6 to 4 net sign under the RG01 operating point. The sign depends on W+ and W-, which are printed only as images (RG01 Figs 7 and 8). The settling check is the RG01 image or the 2003 journal article, followed by the YG04 Fig 4 setting in a build. (section 4.1)
2. Supplementary Table 4 of SMART (synapse weights, conductances, rise and fall times, axonal delays) is not in the print. The 6I to layer 4 weight cannot be set from the held set. [1.12.348 §4.8, p. 26]
3. SMART's beta band is printed four ways (section 3.3). The paper does not say which one it means; settling it needs the published text outside this print.
4. The layer 5 apical driver (C3): SMART places it in the nonspecific thalamus, 2021 in V2 layer 6 feedback. Neither paper states which input dominates. Grossberg 2007 states the folded-feedback route from higher-area layer 6 through layer 1 to the layer 5 apical dendrites in words only (1.12.344 Fig 2b caption, p. 6). Needs a simulation or a test in the 2021 chapter's data (1.12.287 Fig 10.13 to 10.14), not a print.
5. The Raizada and Grossberg 2003 Cerebral Cortex article is not held. 1.12.344, which the catalog files under its title, is Grossberg 2007 (1.12.344 header). The 2003 data summary and its Fig 6 caption that R1 asked for (C4, C1 data) are unread. The 2007 chapter's own Fig 6 caption (p. 19, reprinted from Grossberg and Raizada 2000) gives the bipole rule in words, one-against-one and two-against-one with mutually inhibiting interneurons, with no data values (1.12.344 §10). 1.12.500 holds the 2001 TR only.
6. Callaway and Wiser 1996 (cited for layer 5 to 6 horizontal contacts, 1.12.414 §9) is not held. The claim that it supports layer 5 to 6 horizontal connections is unchecked.
7. The attention Gaussian of RG01 (formula and normalisation) is not printed. The lamina code fixes it as ATT_TWO_VAR = 2 sd^2 (LaminartCircuit.java; 1.12.354 §11). Grossberg 2007 describes it only as a Gaussian of activity fed back into layer 6 (1.12.344 Fig 3 caption, p. 10). Settling it needs the Raizada and Grossberg 2003 article, which is not held (specification O11).
8. The V2 layer 2/3 equations of RG01 are not in the printed set (eqs 22 and 23 cover layers 6 and 4). Whether V2 has a layer 2/3 population is not settled by any extract; Grossberg 2007 says V2 repeats the V1 laminar design at a larger scale, which implies one, and prints no equation (1.12.344 Fig 2e caption, p. 7). The lamina code builds V2 layers 6 and 4 only.
9. The TRN and nonspecific thalamus have no extract in the held set beyond SMART (now read in full) and the 2021 review. Grossberg 2017 (hard problem survey, Neural Networks 87) is not in the catalog; Sillito et al. 1994 has no open copy; Binzegger, Douglas and Martin 2004 capture failed (`docs/research/missing-papers.md`, R1 part 2 §11).
10. The cellular laminar layer-level results of Douglas and Martin (layer 6 subtypes, eight in area 17) are not in any held S14 extract beyond 1.12.503 §6.
11. The gamma band for the layer 2/3 spiking model: 20 to 40 Hz in coherence (sLAMINART Fig 11) against 30 to 50 Hz for the LFP peak (Fig 12, p. 35). The paper does not say whether these are one quantity.
12. The noise definitions and b values of LIST PARSE conflict in the paper's own text (section 5.4). Settling them needs the published Psychological Review version; the held file is TR-08-002.
13. The cARTWORD integration step and method (1.12.302 OR-4 in lamina) are not printed. Any build of cARTWORD's chunk field needs a choice that the paper does not supply.
