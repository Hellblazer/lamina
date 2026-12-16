# P6. Lineage, traceability, conflicts, missing papers and decisions of record

This part is built from sections 1, 2, 9 and 10 of the sixteen subsystem documents (S01 to S16), the stack README, `corpus-map.tsv` (catalog title, year and first author for each tumbler), the first heading line of each of the 127 extracts in `papers/`, and `docs/research/missing-papers.md`. Citations take the form subsystem, section, locator: (S14 §4.1; 1.12.354 eq 17). "S01 §2" means `subsystems/S01-front-end.md`, section 2. Where a subsystem document or an extract settles a conflict, the part says which one. Where none does, the conflict is listed in section 3 or section 5.2 with both locators.

Not read for this part: the design of record `docs/research/cortical-stack/README.md`. Sections 3 to 8 of the subsystem documents are cited for some locators (S10 sec 4, S03 sec 4.5 and S12 sec 4.4, among others) but were not read through for this part. Those locators are taken from the citing sections and are not checked here. The check that the design of record agrees with these lineage statements is still to be run.

Abbreviations. BCS and FCS are the boundary and feature contour systems. FIDO is a filling-in domain. ART is adaptive resonance theory. STM, MTM and LTM are short-, medium- and long-term memory. LGN is the lateral geniculate nucleus, TRN the thalamic reticular nucleus, MT and MST the middle temporal and medial superior temporal areas, LIP the lateral intraparietal area, FEF the frontal eye field, SC the superior colliculus, SNc the substantia nigra pars compacta, PPTN the pedunculopontine nucleus, ACh acetylcholine, AHP afterhyperpolarization. RG01 is Raizada and Grossberg 2001, LAMINART (1.12.354). YG04 is Yazdanbakhsh and Grossberg 2004 (1.12.298). HG04 is Hong and Grossberg 2004 (1.12.306). FG09 is Fang and Grossberg, filed as 1.12.437. KG14 is Kazerounian and Grossberg 2014 (1.12.330). SMART is Grossberg and Versace 2008 (1.12.348). VITE is the vector integration to endpoint model (1.12.363). DIRECT is Bullock, Grossberg and Guenther 1992 (1.89.2). lisTELOS is Silver et al. 2011 (1.12.404). TELOS is Brown, Bullock and Grossberg, saccade gating (1.12.388). START is the spectral timing model (1.12.349), and nSTART its 2017 extension (1.12.381). CogEM is the cognitive-emotional model. MOTIVATOR is Dranias et al. 2007 (1.12.395). BHLAW is the Hong and Grossberg 2004 lightness and anchoring law (HG04, 1.12.306, A19 to A31); BHCAW is the 2006 anchoring stage (1.12.383, A45 to A53). GS1989 is Grossberg and Schmajuk 1989, not held. GK11 is Grossberg and Kazerounian 2011 (cARTWORD). CLEARS is Grossberg 2007 (1.12.320). FLETE is the Bullock and Grossberg 1991 force-and-speed model (1.89.34). ViSTARS is Browning, Grossberg and Mingolla 2009. LTP and LTD are long-term potentiation and depression; NMDA is the N-methyl-D-aspartate receptor; STDP is spike-timing dependent plasticity; OFC is orbitofrontal cortex; SEF is the supplementary eye field; SPN is spiny projection neuron; BDNF is brain-derived neurotrophic factor; CA1 and CA3 are hippocampal fields; NET is the algorithmic grid and place model that SOVEREIGN2 replaces; TRACE is the speech model that Grossberg and Kazerounian 2016 (1.12.316) answer.

Status words. Each law is printed (equation and constants in a held paper), printed-in-form (equation printed, a constant unprinted or calibrated), or unprinted. Lamina status is built-at-print, built-with-departures, or not built. Lineage rows give lamina status only where a subsystem section 2 states it; otherwise the row points to that document's section 8.

## 1. Model lineage by family

Each table is in publication order within its family. "Change from predecessor" states what the later model altered, as the subsystem document reports it.

### 1.1 Vision: boundary, surface, depth and motion

The spine runs from the boundary contour and feature contour systems to FACADE, to LAMINART, to 3D LAMINART, and to 3D FORMOTION. The other rows are the models on that line that the subsystem documents also use.

| Model | Year | Tumbler | What it added | Change from predecessor | Lamina | Document |
| --- | --- | --- | --- | --- | --- | --- |
| Grossberg and Mingolla, boundary completion | 1985 | 1.12.360 | Oriented masks, perpendicular dipole competition, long-range cooperation, feedback h(Z), end cutting; appendix A1 to A19 | First non-laminar BCS in the set; the paper prints no number beyond beta = 0 (S02 §10) | Not built | S02 §2 row 1 |
| Grossberg and Mingolla, textures and segmentation | 1985 | 1.12.339 | BC system for twelve orientations; appendix A1 to A28 | Refines the stages of 1.12.360 (S02 §2 row 2) | Not built | S02 §2 row 2 |
| Grossberg, monocular theory (BC and FC) | 1987 | 1.12.337 | BC and FC systems in one monocular architecture; FC spreads by electrotonic diffusion | Binocular stage deferred to 1.12.364; no equations printed (S03 §2 row 1) | Not built | S03 §2 row 1; S02 §2 row 23 |
| Grossberg, binocular theory | 1987 | 1.12.364 | Binocular syncytium per BC scale; FIG and FIB gates, in words | Prints no equations, constants or depth count (S04 §10 item 2) | Not built | S03 §2 row 2; S04 §10 item 2 |
| Grossberg and Todorovic, 1-D and 2-D brightness | 1988 | 1.12.469 | Level 2 on- and off-cells as log2 power-law kernels (A4, A5); boundary-gated syncytium gate A23 | Kernels are log2, not Gaussian (S01 §9 item 9) | Gate not built (S03 §9.3 item 12) | S01 §2 row 3; S03 §2 row 3 |
| Grossberg, FACADE review | 1994 | 1.12.487 | Monocular preprocessing MP; per-depth BCS copies and FIDOs, in words | No equations; succeeded by 1997 (S04 §2.2) | Not built | S04 §2.2; S01 §2 row 4 |
| Gove, Grossberg and Mingolla, corticogeniculate brightness | 1995 | 1.12.472 | ON and OFF retina with Gaussian kernels (eqs 1 to 7); LGN relay with endstopped corticogeniculate feedback (eqs 8 to 13); syncytium eq 51 with gate eq 53 | Adds LGN feedback; its relay is not built, and lamina builds the RG01 LGN loop instead (S02 §2 row 15) | Relay not built | S01 §2 row 5; S02 §2 row 15; S03 §2 row 14 |
| Grossberg, neural dynamics of binocular brightness perception | 1999 | 1.12.577 | Combination law eqs 1 to 7; flash gate eq 9; one depth plane | No diffusion equation printed (S03 §9.2 item 10) | Not built | S03 §2 row 16; S04 §2.1 |
| Grossberg, filling-in review | 2003 (text 2000) | 1.12.493 | Filling-in of forms with boundary gating; the boundary output pools opposite polarities | Words only | Not built | S02 §2 row 25; S03 §2 row 19 |
| Ross, visual cortical mechanisms of perceptual grouping (laminar BCS) | 2000 | 1.12.440 | First closed-form laminar BCS: layers 4C, 2/3 and 6; disynaptic inhibition D (eq 24); bipole kernel Z (eq 26) | Layer 6 feedback to layer 4 (eqs 17, 18); replaces the non-laminar stage | Eq 26 angle and curvature factors used; layer 2/3 eqs 19 to 25 and Table 4 not built (S02 §2 row 16) | S02 §2 row 16 |
| Grossberg, contrast-sensitive grouping and object-based attention in V1 | 2000 | 1.12.422 | Layer 6 to 4 on-centre with a W+ off-surround; attention to layer 6 only; no sigmoid on the 6-to-4 path | Superseded for the circuit by RG01; four constants differ from the 2001 print (S02 §9.3) | Not the circuit built | S02 §2 row 18; S14 §2 row 15 |
| Grossberg and Williamson, developmental model (TR 1998, 1.12.459; article 2001, 1.12.304) | 2001 | 1.12.304 | H, T+, T-, W+, W- learned from zero (eqs 29 to 40); adult circuit eqs 20 to 26, Gamma 0.1 | Source of the kernels and T matrices that RG01 cites (S02 §2 row 17) | Learning laws not built | S02 §2 row 17 |
| Raizada and Grossberg, LAMINART | 2001 | 1.12.354 | Attention to layer 2/3 (eqs 20, 21); Hill sigmoid on the layer 6 to 4 path (eq 16); V2 layers 6 and 4 (eqs 22, 23); printed T matrices | Adds attention and the sigmoid to 1.12.422; eq 22 replaces the alpha C term that the text calls "identical" (S02 §9.1; S14 §9 item 5) | Circuit built; V2 layer 2/3 not built (S02 §2 row 19; S14 §10 item 8) | S01 §2 row 6; S02 §2 row 19; S14 §2 row 16 |
| Yazdanbakhsh and Grossberg, LAMINART with delays | 2004 | 1.12.298 | Synaptic delay 1 ms and axonal 2 ms per unit; eqs 1 to 6 with interneurons; eta+ 0.15, gamma 0.6 | Places layer 6 behind layer 4 interneurons, so the term acts modulatorily (S14 §2 row 18) | Delays and the layer 2/3 interneuron pair not built (S02 §2 row 20) | S02 §2 row 20; S14 §2 row 18 |
| Hong and Grossberg, BHLAW lightness front end | 2004 | 1.12.306 | Photoreceptor gain A1 to A3; horizontal cells A4 to A8; two-scale contrast A9 to A18; BHLAW anchoring A19 to A31; ON channel only | Simplifies 1.12.383 (S03 §2, paragraph "Direction"); no OFF channel and no LGN stage (S01 §2 row 7) | Lightness package, constants match print (S03 §9.3) | S01 §2 row 7; S03 §2 row 4 |
| Grossberg 2006, surface lightness, anchoring and filling-in (TR 2004 and 2005 per S01 and S03) | 2004 to 2006 | 1.12.383 | Retina and LGN lumped; long-range filling-in A38 to A44; BHCAW anchoring A45 to A53 | Changed constants (S01 §2 row 8); the simulated H is the step form A53, not the leaky A47 (S01 §9 item 5) | Step form only (S03 §2 row 21) | S01 §2 row 8; S03 §2 row 21 |
| Fang, From stereogram to surface | 2009 (preprint 2007) | 1.12.437 | Gate eq 6 with mu and nu; four-neighbour filling-in eqs 4, 5; three depth planes; capture eqs 26 to 31, 45 to 56 | Gate differs from 1.12.469 A23 (S03 §2 row 13; §4.5) | Recommended base for depth (S04 §4.1); filling-in gate built (S03 §9.5 item 4) | S03 §4.3; S04 §4.1 |
| Grossberg and Howe, first laminar 3D LAMINART (store copy TR CAS/CNS-2002-002; Vision Research 2003) | 2003 | 1.12.436 | Five depth planes at shifts -8, -4, 0, 4, 8; disparity filter on V2 layer 3B (A15); unfused boundaries in every plane | Predecessor is McLoughlin and Grossberg (cited as 1998; held as 1996 TR 1.12.589) (S04 §2.2) | See S04 §8 | S04 §2.2 |
| Grossberg and Swaminathan, 3-D bipoles | 2004 | 1.12.397 | Angle and disparity-gradient kernels; three planes in the simulations | None in the store (S04 §2.2) | See S04 §8 | S04 §2.1 |
| Grossberg and Yazdanbakhsh, 3D LAMINART with like-polarity competition | 2005 | 1.12.353 | Two planes (shifts 0 and 3); layer 6 attention; pruning; cross-depth inhibition (eq 27, vertical only) | 1.12.437 uses the same pruning and enrichment structure (S04 §2.2) | See S04 §8 | S04 §2.1; S04 §9 item 22 |
| Cao, closure and da Vinci stereopsis (the 3D LAMINART variant S04 §2.2 calls enhanced) | 2005 | 1.12.387 | Five planes; surface feedback into V2 layer 4 (A28); disparity filter inside the layer 2/3 bipole (A35); cyclopean inhibition dropped | Cao and Grossberg 2012 converts rate to spiking (S04 §2.2) | See S04 §8 | S04 §2.2 |
| Cao and Grossberg, spiking 3D LAMINART (sLAMINART) | 2012 | 1.12.438 | Spiking cells; habituative gate per depth plane; five planes | Rate to spiking conversion of 1.12.387 (S04 §2.2) | See S04 §8 | S04 §2.2; S14 §2 row 20 |
| Léveillé, Versace and Grossberg, spiking laminar bipole | 2010 | 1.12.476 | Spiking layer 2/3 bipole with Hodgkin-Huxley somata | Ported from SMART (S14 §2 row 20) | Not built (S14 §8.3) | S14 §2 row 20 |
| Grossberg, binocular fusion and predictive remapping (3D ARTSCAN) | 2015 | 1.12.527 | Binocular fusion before shroud formation; predictive remapping; one depth plane per run | Reuses the obligate constants of 1.12.387 according to S04 §2.2; S04 §9 item 9 says it cites no such source (unresolved) | See S06 §8 | S06 §2 row 15; S04 §2.2 |
| Grossberg, V2 border ownership and relative disparity | 2016 | 1.12.524 | Shunting off-surround from V2 layer 6 onto layer 4; D- 0.2 and sigma_inh 1.0 printed as best setting | Figures and words only; no falloff equation (S04 §10 item 3) | See S04 §8 | S02 §2 row 26; S04 §2.2 |
| Motion BCS and formotion precursors (Grossberg and Rudd 1989, 1992; Francis and Grossberg 1996; Baloch and Grossberg 1997; Chey, Grossberg and Mingolla 1997, 1998) | 1989 to 1998 | not held | Motion BCS, long-range apparent motion; first formotion joined to FACADE; transient cells, multi-scale threshold, speed tuning | Restated in 1.12.382 (S05 §2 rows 1 to 4) | Not in store | S05 §2; S05 §10 items 2 and 3 |
| Grossberg, Mingolla and Viswanathan, motion-only formotion | 2001 | 1.12.382 | Transient cells with habituative gate; directional interneurons; short-range filter; competition; squared long-range filter; MT and MST loop with top-down suppression (A1 to A20) | Restatement of the precursors; 1.12.384 adds the form system and changes constants (S05 §2 row 22) | Motion-only acceptance cases (S05 §7.1) | S05 §2 row 22; S05 §9 items 10 to 16 |
| Pack, MST pursuit | 2001 | 1.12.340 | MT+ and MT- split; MSTv and MSTd opponent pursuit cells; efference copy (eqs 1 to 14) | No successor named (S05 §2 row 23) | Pursuit command goes to S13 | S05 §2 row 23 |
| Berzhanskaya, 3D FORMOTION | 2007 | 1.12.384 | Form system from V1 to V2; V2 to MT formotion selection; MT to V1 apical feedback; depth ratio rule (A1 to A43) | Adds the form system to 1.12.382 and changes its constants; the build target (S05 §10 item 11) | See S05 §8 | S05 §2 row 24 |
| Grossberg and Pilly, MODE (LIP decision) | 2008 | 1.12.332 | LIP recurrent competitive decision with basal ganglia gate, Brownian noise, Weibull fit (eqs 8 to 35) | Its MT and MST laws are a third form of the 2001 and 2007 laws (S05 §2 row 25) | See S05 §8 | S05 §2 row 25 |

### 1.2 Learning and categorization

The instar and outstar laws come from 1.12.278 and 1.12.286. The ART family follows from ART 1, through fuzzy ART and ARTMAP, to the ARTSCAN family and to SMART. The generic forms are S15's (S15 §1). The match, reset and vigilance laws are S07's, and the category choice and weight learning are S06's (S06 §1; S07 §1).

| Model | Year | Tumbler | What it added | Change from predecessor | Lamina | Document |
| --- | --- | --- | --- | --- | --- | --- |
| Grossberg, adaptive pattern classification I | 1976 | 1.12.278 | Instar law eq 6; shunting normalisation eqs 1, 2; additive threshold-linear stage C (eqs 11, 12) | Instar replaced in lamina by the KG14 form (S14 §2 row 1; S15 §2) | Instar: KG14 form | S15 §2; S01 §2 row 1 |
| Grossberg, adaptive pattern classification II | 1976 | 1.12.286 | Outstar law eq (11); eq numbers repeat (S15 §9 item 9) | Part I is 1.12.278, not 1.12.286 (S15 §9 item 8) | Not in lamina | S15 §2 |
| Carpenter and Grossberg, ART 1 | 1987 | 1.89.21 | Binary F1 with the 2/3 rule (eq 47); orienting node A; vigilance rho = P/Q; reset when the ratio falls (eq 23); instar eq 22 with L > 1 | Fuzzy ART replaces the binary choice for analog input (S06 §2 row 1; S07 §2 row 1) | Eq 22 satisfied only at L = d/h, below L > 1 (S15 §9 item 18) | S06 §2; S07 §2; S15 §2 |
| Carpenter and Grossberg, ART 2 | 1987 | 1.89.25 | Analog F1 with three L2 normalisations (eqs 5, 6, 9); analog match r (eq 20); orienting reset (eq 21); outstar eq 16; instar eq 17 | STM equations reused by ART 3 (S07 §2 row 2) | Normalisation mis-cited in lamina (S07 §9 item 2) | S06 §2 row 2; S07 §2 row 2 |
| Carpenter and Grossberg, ART 3 | 1990 | 1.89.22 | Chemical transmitter search; homologous fields; one reset node r^b (eq 44) | No successor in the set (S06 §2 row 3; S07 §2 row 3 says none in store) | Not in lamina | S06 §2 row 3; S07 §2 row 3 |
| Carpenter, Grossberg and Rosen, fuzzy ART | 1991 | 1.12.275 | MIN replaces intersection; complement coding; box size bound (eq 36) | Identical to ART 1 for binary inputs with fast learning (S07 §2 row 4) | Fuzzy ART match: see S07 §8 | S06 §2 row 4; S07 §2 row 4 |
| Carpenter, ARTMAP | 1991 | 1.12.315 | Two ART 1 modules joined by a map field; inter-ART reset (eq 36); match tracking (eqs 37 to 40) | Fuzzy ARTMAP (S06 §2 row 5) | Not built | S06 §2 row 5; S07 §2 row 5 |
| Carpenter et al., fuzzy ARTMAP (journal 1.89.35; IJCNN 1.12.254, header Carpenter 1992) | 1992 | 1.89.35 (journal); 1.12.254 (IJCNN) | Fuzzy ART modules joined by a map field; match tracking raises rho_a to slightly above the match (eq 36, p. 704); Minimax rule | IJCNN version prints map field and match tracking in words only; journal eqs 34 to 39 (S06 §2 row 6) | Not built | S06 §2 row 6; S07 §2 |
| Georgiopoulos, Fernlund, Bebis and Heileman, order of search | 1996 | 1.12.292 | Search order among committed categories; Result D bound (eq 72) | An analysis of fuzzy ART and fuzzy ARTMAP, not a model (S06 §2 row 7) | Not in lamina | S06 §2 row 7 |
| Carpenter, distributed ART (dART) | 1997 | 1.89.23 | Distributed code; dynamic weights [y_j - tau_ji]+; threshold laws (eqs 36, 48); dARTMAP extension (§8) | Reduces to fuzzy ART when the coding is winner-take-all (S06 §2 row 8) | Not in lamina | S06 §2 row 8; S15 §2 |
| Grossberg, neural dynamics of variable-rate speech categorization (ARTPHONE) | 1997 | 1.12.311 | Continuous orienting node m (eq 12), a = psi max(0, rho - m) (eq 13), decay by a (eq 14); habituative gate eqs 4 to 6 | Only continuous orienting law in the store (S07 §2 row 17) | ARTPHONE gate carried into ARTWORD and cARTWORD (S09 §2 row 4) | S07 §2 row 17; S09 §2; S15 §2 |
| Grossberg and Versace, SMART | 2008 | 1.12.348 | Spiking thalamocortical match and reset: nonspecific burst to layer 5, and through habituating layer 6I to layer 4; ACh gates the layer 5 AHP (eq 28) | No match, vigilance or orienting equation (S07 §2 row 18; S07 §8) | Spiking model ported to sLAMINART (S14 §2 row 19) | S07 §2 row 18; S14 §2 row 19 |
| Grossberg and Seidman, iSTART | 2006 | 1.12.396 | Vigilance fixed high; mismatch bursts rebound a dipole above A (A29, A30) | A parameter setting of ART, not a new reset law (S07 §2 row 19) | Not in lamina | S07 §2 row 19 |
| Fazl, ARTSCAN | 2009 | 1.12.392 | Attentional shroud fed by surfaces gates the learning and the reset of view-invariant object categories | pARTSCAN, dARTSCAN and 3D ARTSCAN extend it (S06 §2 row 11) | See S06 §8 | S06 §2 row 11 |
| Grossberg, ARTSCENE | 2009 (TR 2007, rev. 2008) | 1.12.329 | Gist and texture categories; three texture ranks; the Default ARTMAP 2 classifier | Journal version not held (S06 §10 item 11) | See S06 §8 | S06 §2 row 12 |
| Amis and Carpenter, Default ARTMAP 2 | 2007 | not held | One module for gist and one per texture rank; appendix A1 to A21 | Printed in the 1.12.329 technical report copy [excerpt] (S06 §2 row 10) | See S06 §8 | S06 §2 row 10 |
| Cao, pARTSCAN | 2011 | 1.12.501 | Persistent view integrators; outstar from the integrator to an object category (position invariance) | Not replaced in the set (S06 §2 row 13) | See S06 §8 | S06 §2 row 13 |
| Foley, Grossberg and Mingolla, dARTSCAN | 2012 | 1.12.499 | Several object shrouds at once; prefrontal spatial shroud; transient cells; basal ganglia gain on inhibition | Names ARTSCAN as its base (S06 §2 row 14) | See S06 §8 | S06 §2 row 14 |
| Grossberg, binocular fusion and predictive remapping (3D ARTSCAN) | 2015 | 1.12.527 | Binocular fusion; eye-position gain fields; one depth plane per run | 1.12.351 Table 6 says no 3D ARTSCAN Search has been developed (S06 §2 row 15) | See S06 §8 | S06 §2 row 15 |
| Melton et al., Deep ARTMAP | 2025 | 1.12.246 | Stacked ART modules, each fed a transform of the input; SMART and ARTMAP as special cases | Its equation (1) and Algorithm 1 disagree (S06 §9.1) | Not in lamina | S06 §2 row 17 |
| Kazerounian and Grossberg, KG14 | 2014 | 1.12.330 | Real-time chunk learning: chunk field eq 6, habituative gate eq 7, instar eq 12, supervised reset eq 11 | Keeps the masking kernel and growth rule of the 1987 field; changes gains and learning law (S09 §2 row 1 to 2) | Built as Kg14Circuit (S08 §8) | S08 §2 row 8; S09 §2; S07 §2 row 21 |

### 1.3 Sequence, chunking and working memory

| Model | Year | Tumbler | What it added | Change from predecessor | Lamina | Document |
| --- | --- | --- | --- | --- | --- | --- |
| Cohen and Grossberg, masking field | 1986 | 1.12.303 | Poisson random growth from item set to chunk (eq 1); self-similar growth with conservation of sites (eqs 12, 13); masking field eq 10; g0 = 0.16 | First form of the masking field (S09 §2 row 1) | Not in lamina as such | S09 §2 row 1; S08 §2 row 2 |
| Cohen, masking fields (appendix form) | 1987 | 1.12.322 | Mass-action appendix A2 to A25; LTM adaptive sharpening (eq 2); structurally stabilized design (figs 14 to 16, no analysis) | g0 = 16 here, against 0.16 in 1986 (S08 §9 item 14); KG14 keeps the growth rule (S09 §2 row 2) | See S09 §8 | S09 §2 row 2; S08 §2 row 4 |
| Bradski, Carpenter and Grossberg, STORE with decay and repeats (IJCNN) | 1992 | 1.12.256 | STORE with decay B (eq 1); closed-form stored totals and invariance (eqs 3 to 5); WTA repeat selector (eq 6, alpha .01, beta 2.0, gamma 10, theta 50); A = .01 and B = .7 printed together (Fig 5 caption p. 5; sec 4 p. 6) | Eq 1 is the 1994 STORE 2 eq 7; the 1994 paper replaces eq 6 by its eq 24 (S08 §2 row 2a) | Eqs 3 to 5 are a test target for `Kg14Circuit`'s x layer [inferred] (S08 §10 item 8) | S08 §2 row 2a; S09 §10 item 18 |
| Bradski, Carpenter and Grossberg, STORE | 1994 | 1.12.271 | STORE 0 and 1 (eqs 2, 4, 6); STORE 2 with decay B (eq 7); STORE 3 repeats by winner-take-all (eqs 24 to 26) or position gradient shift (eqs 27 to 32) | STORE 2 is the working memory under KG14 (S08 §2 row 3; S09 §2) | Item store of LIST PARSE; STORE 2 not read (S09 §10 item 18) | S08 §2 row 3; S09 §2 |
| Grossberg and Pearson, LIST PARSE (TR 2006) | 2006 | 1.12.455 | First full report; motor equations 16 to 22; prints f1 twice (eqs 4, 6) | Numbering runs one higher from eq 6 on than TR 2008 (S08 §9 item 9; S13 §2 row 6) | See S08 §8 | S08 §2 row 5; S13 §2 row 6 |
| Grossberg and Pearson, LIST PARSE (TR 2008) | 2008 (manuscript; catalog Psych Rev) | 1.12.398 | 21 equations with Table 3; cognitive side eqs 1 to 14; motor equations 15 to 21 (S13) | The reference version for the code (S08 §2 para. after table; S13 §2 row 7) | Built with departures (S08 §8) | S08 §2; S13 §2 row 7 |
| Silver, Grossberg, Bullock, Histed and Miller, lisTELOS | 2011 | 1.12.404 | Rank-selective working memory with counting cells (Table 1); SEF selection; three basal ganglia loops | Reference for rank and the selection stage (S08 §2 row 7) | Rank kit uses analog SpaN counts (S08 §10 item 16) | S08 §2 row 7 |
| Grossberg, cARTWORD | 2011 | 1.12.302 | Two-area laminar phonemic restoration: feature and item chunks (lower), working memory and list chunks (upper); layers 6 (F, Y), 4 (E, X), 2/3 (C^I, C^L); G^L gate (eq 6) | Gate form from ARTPHONE and ARTWORD (S09 §2 row 8) | See S09 §8 | S09 §2; S14 §2 row 21 |
| Grossberg and Myers, ARTWORD | 2000 (header; S09 gives 1999 and 2000) | 1.12.389 | Multi-item list chunks of differing length; chunk normalisation and masking psi_kj (A2); top-down gate H(w) (A1); fricative and silence durations (A6 to A8) | Its list field is carried by no other held model (S09 §2 row 6) | Not in lamina | S09 §2 row 6; S07 §2 row 22 |
| Cohen, Grossberg and Wyse, SPINET | 1995 | 1.12.413 | Gammatone bank; energy stage; on-centre off-surround; harmonic sieve h(m) (eqs 1 to 9) | Front end of ARTSTREAM (S09 §2 row 5) | Not in lamina | S09 §2 row 5 |
| Grossberg, Govindarajan, Wyse and Cohen, ARTSTREAM | 2004 (cat. 2003) | 1.12.324 | Spectral and pitch stream layers per stream; cross-stream competition; top-down harmonic sieve (eqs 7 to 21) | No later held model (S09 §2 row 4) | Not in lamina | S09 §2 row 4 |
| Boardman, PHONET | 1999 | 1.12.585 | Transient and sustained channels with cross-channel gain g(T); ratio S/T through a probit (eqs 1 to 12) | Supplies the rate-invariant input to ARTWORD; no later held model changes it (S09 §2 row 3) | Not in lamina | S09 §2 row 3; S07 §2 row 23 |

### 1.4 Cognitive-emotional and timing

| Model | Year | Tumbler | What it added | Change from predecessor | Lamina | Document |
| --- | --- | --- | --- | --- | --- | --- |
| Grossberg, processing of expected and unexpected events | 1982 | 1.12.366 | Gated dipole with transmitter gates; expectation E = S Z; rebound threshold; drive representation; sigmoid signal | Its transmitter gate is in words only; later printed gates replace it (S10 §2 row 2) | Not built | S10 §2 row 2 |
| CogEM originals (Grossberg 1971 to 1975; Grossberg and Levine 1987) | 1971 to 1987 | not held | Conditioned reinforcer; incentive; gated dipole | Basis of 1.12.366 and 1.12.395 (S10 §2 row 1) | Not in store | S10 §2 row 1; S10 §10 item 1 |
| Grossberg and Schmajuk, the READ circuit | 1987 | 1.12.369 (1.12.370 a second scan) | Recurrent gated dipole with printed constants (eqs 4 to 17); transmitter dy/dt = B(1 - y) - C S y, mu = 0 (eq 2); conditioned reinforcer LTM gated by S_k (eqs 14, 15) | The dipole and transmitter forms that 1.12.366 and 1.12.395 restate | Not built; every term is a kit term, the assembly is G15 | S10 §2 row 1a; S10 §10 item 1 |
| Brown, Bullock and Grossberg, basal ganglia and unexpected rewarding cues | 1999 | 1.12.412 | Striosomal spectral timing with D and D-bar; N+ and N- as reward signals; PPTN and SNc | Incorporated in words into MOTIVATOR (S10 §2 row 3); eq 13 gives LTP and LTD, not LTP alone (S11 §9.2 item 13) | Not built | S10 §2 row 3; S11 §2 row 5 |
| Brown, Bullock and Grossberg, TELOS | 2003 (title page); 2004 in other extracts | 1.12.388 | Direct and indirect SPN gating of the FEF plan layer and the thalamus; N and N-bar; learning rules eqs 52 to 56 | Revision of TR 2000-023 with a short version (S10 §2 row 4) | Not built | S10 §2 row 4; S13 §5.5 |
| Dranias, Grossberg and Bullock, MOTIVATOR | 2007 | 1.12.395 | Habituative transmitters; D1 and D2 gated LTM; PPTN and SNc; adaptively timed SD cells; LH gated dipole; FEF race | No held paper replaces it; the companion article of 2008 is not held (S10 §10 item 2) | Not built | S10 §2 row 5 |
| Grossberg, pART | 2018 | 1.12.379 | Unified prefrontal macrocircuit with the Reward Expectation Filter; no equations | Builds on MOTIVATOR, BBG and nSTART (S10 §2 row 8) | Not built | S10 §2 row 8 |
| Grossberg, SOVEREIGN2 | 2019 | 1.12.341 | CogEM macrocircuit as a wiring diagram (Fig 11A) | Replaces the algorithmic NET with learned grid and place cells (S12 §2 row 8) | Not built | S10 §2 row 9; S12 §2 row 8 |
| Grossberg and Merrill, START | 1992 | 1.12.349 | Spectral timing with ART-style reset; drive D; orienting A; Now Print N; 80 channels (sec 9, p. 16) | Reference version for this build (S11 §2 row 2) | See S11 §8 | S11 §2 row 2; S11 §4.1 |
| Grossberg and Seidman, iSTART | 2006 | 1.12.396 | Imbalanced START; appendix B restates START as eqs B1 to B11 | No changed value printed (S11 §2 row 6) | Not built | S11 §2 row 6 |
| Fiala, Grossberg and Bullock, cerebellar timing | 1996 | 1.12.409 | mGluR1 to phosphoinositide cascade; population of 60 cascades differing in B_max | Biochemical source of the spectrum (S11 §2 row 4) | Not built | S11 §2 row 4 |
| Franklin and Grossberg, nSTART | 2016 online, 2017 print | 1.12.381 | 20 channels with a new rate formula; sensory and OFC habituative gates; OFC and BDNF terms; Now Print driven by amygdala A | Refines START (S10 §2 row 7); Now Print driver changes from D to A (S11 §2 row 7) | Variant only (S11 §5.2) | S10 §2 row 7; S11 §2 row 7 |

### 1.5 Motor

| Model | Year | Tumbler | What it added | Change from predecessor | Lamina | Document |
| --- | --- | --- | --- | --- | --- | --- |
| Bullock and Grossberg, VITE and PUP | 1988 | 1.12.363 | VITE; GO function g(t) = t^n / (beta^n + gamma t^n) (eq 6); closed forms (App. A); duration invariance (App. B); alpha 30, n 1.4 in the figure captions | Equation of record for VITE (S13 §2 row 1; §4.2) | VITE not built (S13 §10 item 6) | S13 §2 row 1 |
| Grossberg, nonlinear neural networks survey | 1988 | 1.12.367 | VITE in eqs 109 to 110 (p. 46); 560 ms movement on Fig 10 | Prints neither alpha nor G(t) (S13 §2 row 2) | Not in lamina | S13 §2 row 2; S15 §2 |
| Bullock and Grossberg, VITE and FLETE | 1991 | 1.89.34 | VITE in Fig 2 (p. 13): dV = alpha(-V + T - P), dP = [V]+ G; FLETE in eqs 1 to 27 | Catalog title is wrong: it reads "Grossberg and Kuperstein 1986" (S13 §9 item 3) | Not in lamina | S13 §2 row 3 |
| Grossberg, 2020 (Frontiers in Neurorobotics) | 2020 | 1.12.327 | VITE in prose: D = T - P, P integrated by [D]+ G (p. 18) | No equations or constants (S13 §2 row 4) | Not in lamina | S13 §2 row 4 |
| Grossberg, chapter 12 | 2021 | 1.12.394 | VITE in prose with [D]+ = max(D, 0); Fig 12.5 traces [excerpt] | No VITE equation printed (S13 §2 row 5) | Not in lamina | S13 §2 row 5 |
| Bullock, Grossberg and Guenther, DIRECT | 1992 | 1.89.2 | Target-to-motor learning by outstars; GO signal proposed, not modelled | Outstar with separate decay (eqs 14, 21) (S15 §2) | No decay term in lamina (S13 §10 item 3) | S13 §2 row 8; S15 §2 |
| Paine, Grossberg and Van Gemmert, AVITEWRITE | 2004 | 1.12.319 | Handwriting trajectories with spectral gain g_i = gamma tau^2 (B - tau^2.9) (eq 2); GO signal; alpha 0.08 (eq 3) | Base model Grossberg and Paine 2000 not held (S13 §2 row 9); eq 2 is a power law, not Gaussian (S13 §9 item 8) | Not in lamina | S13 §2 row 9; S11 §2 row 9 |
| Saccade generator, SC and FEF (Kuperstein 1986 as cited) | 1986 | not held | Saccade generator and FEF output layers | No held extract prints its equations; SACCART is in prose only (S13 §10 items 1 and 2) | Not in lamina | S13 §10 items 1, 2 |

The LIST PARSE motor side (TR 2008, eqs 15 to 21) is in section 1.3, and lisTELOS is there too. Its boundary with S13 is in section 3.

### 1.6 Navigation

| Model | Year | Tumbler | What it added | Change from predecessor | Lamina | Document |
| --- | --- | --- | --- | --- | --- | --- |
| Gorchetchnikov and Grossberg, spiking dentate model | 2007 (held TR 2006) | 1.12.310 | One-dimensional spiking dentate model; place fields from grid inputs whose scales combine by least common multiple | Superseded for the rate build by 1.12.357 (S12 §2 row 2) | Out of the recommended build (S12 §9 item 11) | S12 §2 row 2; S11 §2 row 8 |
| Mhatre, Gorchetchnikov and Grossberg, GRIDSmap | 2010 or 2012 (disputed) | not held | Stripe-to-grid learning with recurrent on-centre; habituative gate; five map cells per scale; weight sum 2 | Its on-centre and habituative gate are removed in 1.12.357 (S12 §2 row 3) | Not in store | S12 §2 row 3; S12 §9 item 14 |
| Pilly and Grossberg, GridPlaceMap rate model | 2012 | 1.12.357 | Rate shunting map cells; competitive instar on every weight; 200 grid cells per scale; 101 place cells; eqs 1 to 13 | Removes the on-centre and habituative gate of GRIDSmap (S12 §2 row 4) | Recommended build (S12 §4) | S12 §2 row 4 |
| Pilly and Grossberg, spiking GridPlaceMap | 2013 | not held | Spiking translation with theta-band modulation | Stated in words only in the 2025 review (S12 §10 item 6) | Not in store | S12 §2 row 5 |
| Grossberg and Pilly, dorsoventral gradient | 2012 | not held | Gradient of grid spacings from a gradient of response rates | Known only as printed in 1.12.368 (S12 §2 row 6) | Not in store | S12 §2 row 6; S12 §10 item 3 |
| Grossberg and Pilly, spectral spacing (cited in press) | 2014 (credited in 1.12.341) | printed in 1.12.368, Figs 16.24 and 16.25 | Ten response rates from 1 to 0.1; one habituation rate; STM, MTM and LTM laws with a habituative gate | Gate absent from 1.12.357 (S12 §10 item 2) | Not built | S12 §2 row 7; S12 §10 item 3 |
| Grossberg, chapter 16 (Learning Maps to Navigate Space) | 2021 | 1.12.368 | Spectral spacing for grid scale; the 2021 STM, MTM and LTM laws | Different parameter set from 1.12.357 (S12 §9 item 18) | Not in lamina | S12 §2 row 8; S11 §2 row 12 |

## 2. Traceability index

### 2.1 Counts

There are 127 extracts in `papers/`: the 116 of the first pass and eleven added on 2026-12-15 (1.12.256, 1.12.262, 1.12.272, 1.12.316, 1.12.326, 1.12.344, 1.12.369, 1.12.380, 1.12.459, 1.89.4, 1.89.38). Each one is cited by at least one subsystem document. Each of the first 116 is cited in sections 1 to 8 of at least one document; three of the eleven are cited only from sections 9 and 10, because they answer open items and add no model to a lineage: 1.12.262 (S07 §10 item 2, S12 §10 item 11, S15 §10 item 7), 1.12.316 and 1.89.38 (S09 §10 item 15). The count is the number of lines of the document that contain the tumbler string (grep -c), including the lineage tables and the correction lists. A line with two occurrences counts once: for 1.12.398 in S14 there are 15 such lines and 17 occurrences. The subsystem list for each extract is in section 2.2.

Forty-eight extracts are cited by one subsystem document only. They are 1.12.244, 1.12.246, 1.12.254, 1.12.281, 1.12.285, 1.12.286, 1.12.287, 1.12.292, 1.12.304, 1.12.316, 1.12.320, 1.12.324, 1.12.327, 1.12.329, 1.12.340, 1.12.359, 1.12.363, 1.12.366, 1.12.371, 1.12.376, 1.12.382, 1.12.384, 1.12.387, 1.12.392, 1.12.397, 1.12.403, 1.12.408, 1.12.413, 1.12.436, 1.12.438, 1.12.440, 1.12.476, 1.12.501, 1.12.509, 1.12.513, 1.12.515, 1.12.516, 1.12.518, 1.12.520, 1.12.531, 1.12.532, 1.12.548, 1.12.556, 1.12.571, 1.12.574, 1.12.589, 1.89.34 and 1.89.38. Forty-five are cited by two documents, 18 by three, and the remaining 16 by four or more. The counts were regenerated on 2026-12-15 with the same line count, which reproduces the first pass's 47, 36 and 18 on the committed subsystem documents.

Tumblers that the subsystem documents cite but that have no extract in `papers/`:

| Tumbler | Cited in | What the documents say |
| --- | --- | --- |
| 1.12.297 | S08 §9 item 15 | Cohen and Grossberg 1984a, as given by 1.12.303 §8; not held, tumbler unresolved |
| 1.12.370 | S10 §2 row 1a, §10 item 1 | A second scan of Grossberg and Schmajuk 1987, held as 1.12.369 (`papers/1.12.369.md` §9) |
| 1.12.372 | S14 §9 item 22 | Ames and Grossberg 2008, speaker normalisation; not relevant to the stack |
| 1.12.461 | S02 §9.5; S14 §9 item 10 | Alias of 1.12.500 |
| 1.12.462 | S01 §9 item 28; S03 §9.3 item 3 | Wrong tumbler for HG04; correct is 1.12.306 |
| 1.12.528 | S02 §9; S14 §2 (Raizada and Grossberg 2003 row) | A second copy of the 2001 technical report held as 1.12.500 |

### 2.2 Extract index

Every extract in `papers/`, sorted by tumbler, with the subsystem documents that cite it and the citation count. Extracts cited by none: none.

| 1.12.244 | Carpenter 2003, Distributed Prediction and Hierarchical Knowledge Discovery by A... | S06 (5) |
| 1.12.246 | Melton, Brito da Silva, Petrenko and Wunsch 2025, Deep ARTMAP | S06 (3) |
| 1.12.254 | Carpenter 1992, Fuzzy ARTMAP for incremental learning of analog maps | S06 (13) |
| 1.12.256 | Bradski, Carpenter and Grossberg 1992, Working memories for storage and recall of arbitrary temporal sequences (IJCNN; STORE with decay and repeats) | S08 (3), S09 (1) |
| 1.12.262 | Gorchetchnikov, Versace and Hasselmo 2005, a model of STDP based on spatially and temporally local information | S07 (2), S12 (1), S15 (1) |
| 1.12.271 | G. Bradski, G. A. Carpenter, S. Grossberg 1994, STORE working memory networks | S08 (19), S09 (2) |
| 1.12.272 | Cohen and Grossberg 1983, Absolute stability of global pattern formation and parallel memory storage by competitive neural networks | S09 (2), S15 (10) |
| 1.12.275 | Carpenter, Grossberg and Rosen 1991, Fuzzy ART | S06 (15), S07 (7) |
| 1.12.278 | Grossberg 1976, adaptive pattern classification and universal recoding I | S01 (6), S08 (2), S09 (1), S10 (1), S14 (1), S15 (9) |
| 1.12.281 | Pinna and Grossberg 2005, watercolor illusion and neon color spreading | S03 (1) |
| 1.12.285 | Grossberg 2021, Target Tracking, Navigation, Decision-Making | S05 (8) |
| 1.12.286 | S. Grossberg 1976, Adaptive pattern classification and universal recoding II | S15 (7) |
| 1.12.287 | Grossberg 2021, Laminar Computing by Cerebral Cortex | S14 (11) |
| 1.12.292 | Georgiopoulos, Fernlund, Bebis, Heileman 1996, Order of Search in Fuzzy ART and ... | S06 (4) |
| 1.12.298 | Yazdanbakhsh and Grossberg 2004, Fast synchronization of perceptual grouping in ... | S02 (4), S14 (16), S16 (1) |
| 1.12.301 | Grossberg 2021, a canonical laminar neocortical circuit | S01 (5), S02 (2), S05 (6), S14 (19) |
| 1.12.302 | Grossberg and Kazerounian 2011, cARTWORD | S08 (5), S09 (24), S14 (19), S15 (18), S16 (2) |
| 1.12.303 | Cohen & Grossberg 1986, speech and language coding (masking field precursor) | S08 (16), S09 (12) |
| 1.12.304 | Grossberg and Williamson 2001, horizontal and interlaminar development | S02 (10) |
| 1.12.306 | Hong and Grossberg 2004, achromatic and chromatic surface representation | S01 (46), S03 (5), S08 (1) |
| 1.12.310 | Gorchetchnikov and Grossberg 2007, Space, time and learning in the hippocampus | S11 (7), S12 (19) |
| 1.12.311 | Grossberg, Boardman and Cohen 1997, Neural dynamics of variable-rate speech categorization | S06 (2), S07 (6), S09 (17), S10 (2), S15 (9) |
| 1.12.315 | Carpenter 1991, ARTMAP | S06 (2), S07 (5) |
| 1.12.316 | Grossberg and Kazerounian 2016, Phoneme restoration and empirical coverage of IA and ART models (reply to Magnuson) | S09 (1) |
| 1.12.319 | Paine, Grossberg and Van Gemmert 2004, AVITEWRITE quantitative evaluation | S11 (12), S13 (8), S15 (1) |
| 1.12.320 | Grossberg 2007, Consciousness CLEARS the Mind | S14 (14) |
| 1.12.322 | Cohen 1987, Masking fields | S08 (7), S09 (23), S15 (9) |
| 1.12.324 | Grossberg, Govindarajan, Wyse and Cohen 2004, ARTSTREAM | S09 (11) |
| 1.12.326 | Grossberg 1978, Communication, memory, and development | S08 (2), S15 (2) |
| 1.12.327 | Grossberg 2020, A Path Toward Explainable AI | S13 (4) |
| 1.12.329 | Grossberg 2009, ARTSCENE natural scene classification | S06 (19) |
| 1.12.330 | Kazerounian & Grossberg 2014, real-time learning of list chunks | S07 (6), S08 (30), S09 (32), S10 (1), S14 (2), S15 (25) |
| 1.12.332 | Grossberg and Pilly 2008, temporal dynamics of decision-making in motion percept... | S05 (41), S13 (3) |
| 1.12.334 | Kelly and Grossberg 2000, FACADE figure-ground and lightness | S02 (3), S03 (2), S04 (3) |
| 1.12.337 | Grossberg 1987, Cortical dynamics of 3-D form, colour and brightness I (monocula... | S01 (3), S02 (3), S03 (1), S04 (4) |
| 1.12.339 | Grossberg and Mingolla 1985, textures, boundaries and emergent segmentations | S01 (1), S02 (3), S03 (2), S08 (1) |
| 1.12.340 | Pack 2001, smooth pursuit and motion perception in MST | S05 (14) |
| 1.12.341 | Grossberg 2019, The Embodied Brain of SOVEREIGN2 | S10 (9), S12 (11), S13 (2) |
| 1.12.343 | Grossberg 2021, Adaptively Timed Learning | S11 (14), S15 (2) |
| 1.12.344 | Grossberg 2007, Towards a unified theory of neocortex (TR CAS/CNS-2006-008; catalogued as Raizada and Grossberg 2003) | S02 (2), S14 (7) |
| 1.12.348 | Grossberg and Versace 2008, SMART | S07 (9), S10 (1), S14 (45), S16 (1) |
| 1.12.349 | Grossberg and Merrill 1992, adaptively timed reinforcement learning | S10 (1), S11 (49), S12 (1), S15 (1) |
| 1.12.351 | Grossberg 2021, Attention: multiple types, brain resonances, psychological funct... | S06 (9), S09 (1), S10 (10), S13 (4), S14 (8), S15 (3), S16 (1) |
| 1.12.353 | Grossberg, Yazdanbakhsh 2005, laminar cortical dynamics of 3D surface perception | S03 (2), S04 (12) |
| 1.12.354 | Raizada and Grossberg 2001, context-sensitive binding by the laminar circuits of... | S01 (18), S02 (22), S07 (10), S14 (30), S15 (5), S16 (9) |
| 1.12.357 | Pilly and Grossberg 2012, Coordinated learning of entorhinal grid cells and hipp... | S12 (38), S15 (7) |
| 1.12.359 | Bhatt 2007, texture segregation (dARTEX) | S02 (4) |
| 1.12.360 | Grossberg and Mingolla 1985, boundary completion and neon colour spreading | S02 (5), S03 (2) |
| 1.12.363 | Bullock and Grossberg 1988, VITE | S13 (25) |
| 1.12.364 | Grossberg 1987, Binocular theory of 3-D form, color and brightness | S02 (1), S03 (2), S04 (4) |
| 1.12.366 | Grossberg 1982, Processing of expected and unexpected events during conditioning... | S10 (9) |
| 1.12.367 | Grossberg 1988, Nonlinear Neural Networks | S13 (10), S15 (18) |
| 1.12.368 | Grossberg 2021, Learning Maps to Navigate Space | S11 (7), S12 (31), S13 (2) |
| 1.12.369 | Grossberg and Schmajuk 1987, Neural dynamics of attentionally modulated Pavlovian conditioning (READ; catalogued as Grossberg and Levine) | S10 (5), S11 (1) |
| 1.12.371 | Grossberg 2002, Thalamocortical dynamics of the McCollough effect | S14 (2) |
| 1.12.373 | Grossberg 2013, Adaptive Resonance Theory | S01 (4), S08 (13), S09 (1), S10 (16), S11 (8), S12 (15), S13 (2), S14 (12), S15 (8), S16 (1) |
| 1.12.376 | Grossberg 2021, How We See and Recognize Object Motion | S05 (14) |
| 1.12.379 | Grossberg 2018, desirability, availability, credit assignment, category learning... | S08 (7), S10 (12), S13 (2), S15 (2) |
| 1.12.380 | Grossberg 1980, How does a brain build a cognitive code? | S07 (4), S15 (2) |
| 1.12.381 | Franklin and Grossberg 2017, nSTART | S10 (12), S11 (34), S15 (1) |
| 1.12.382 | Grossberg, Mingolla and Viswanathan 2001, motion integration and segmentation wi... | S05 (52) |
| 1.12.383 | Grossberg 2006, surface lightness, anchoring and filling-in | S01 (20), S03 (7) |
| 1.12.384 | Berzhanskaya 2007, 3D FORMOTION laminar form and motion | S05 (62) |
| 1.12.387 | Cao 2005, closure and da Vinci stereopsis | S04 (9) |
| 1.12.388 | Brown, Bullock and Grossberg 2003, TELOS laminar frontal cortex and basal gangli... | S10 (13), S13 (3) |
| 1.12.389 | Grossberg and Myers 2000, ARTWORD | S07 (3), S09 (17), S15 (10) |
| 1.12.392 | Fazl 2009, ARTSCAN, view-invariant object category learning with attentional shr... | S06 (21) |
| 1.12.394 | Grossberg 2021, From Seeing and Reaching to Hearing and Speaking | S08 (5), S13 (5) |
| 1.12.395 | Dranias, Grossberg and Bullock 2007, MOTIVATOR value systems | S08 (1), S10 (21) |
| 1.12.396 | Grossberg and Seidman 2006, Neural dynamics of autistic behaviors | S07 (8), S11 (10) |
| 1.12.397 | Grossberg, Swaminathan 2004, slanted and curved 3D surfaces and 2D images | S04 (8) |
| 1.12.398 | Grossberg and Pearson 2008, LIST PARSE | S08 (51), S13 (21), S14 (15), S15 (6), S16 (1) |
| 1.12.403 | Grossberg 2022, Brain Dynamics of Music | S11 (4) |
| 1.12.404 | Silver, Grossberg, Bullock, Histed and Miller 2011, lisTELOS | S08 (23), S10 (1), S13 (4) |
| 1.12.405 | Grossberg 2025, spiking neural models review | S12 (8), S14 (6) |
| 1.12.408 | Grossberg and Zajac 2017, How humans consciously see paintings | S04 (10) |
| 1.12.409 | Fiala, Grossberg and Bullock 1996, mGluR timing in Purkinje cells | S11 (19), S12 (1) |
| 1.12.412 | Brown, Bullock and Grossberg 1999, basal ganglia and unexpected rewarding cues | S08 (1), S10 (8), S11 (15) |
| 1.12.413 | Cohen, Grossberg and Wyse 1995, SPINET pitch | S09 (12) |
| 1.12.414 | Grossberg 2007, Towards a unified theory of neocortex | S02 (1), S14 (13) |
| 1.12.422 | Grossberg and Raizada 2000, contrast-sensitive grouping and object-based attention in V1 | S02 (9), S14 (4) |
| 1.12.436 | Grossberg, Howe 2003, A laminar cortical model of stereopsis and three-dimension... | S04 (8) |
| 1.12.437 | Fang 2009, From stereogram to surface | S03 (5), S04 (24) |
| 1.12.438 | Cao and Grossberg 2012, spiking 3D LAMINART (sLAMINART) | S04 (10) |
| 1.12.440 | Ross 2000, Visual cortical mechanisms of perceptual grouping | S02 (8) |
| 1.12.455 | Grossberg and Pearson 2006, LIST PARSE laminar working memory and motor sequenci... | S08 (14), S13 (9) |
| 1.12.459 | Grossberg and Williamson 1998, horizontal and interlaminar development (technical report) | S02 (3), S14 (1) |
| 1.12.469 | Grossberg and Todorovic 1988, 1-D and 2-D brightness | S01 (16), S03 (4) |
| 1.12.472 | Gove, Grossberg & Mingolla 1995, Brightness perception, illusory contours and co... | S01 (28), S02 (4), S03 (2) |
| 1.12.476 | Léveillé, Versace and Grossberg 2010, spiking laminar bipole grouping | S14 (13) |
| 1.12.487 | S. Grossberg 1994, 3-D vision and figure-ground separation | S01 (3), S04 (4) |
| 1.12.491 | Grossberg 1997, Cortical dynamics of 3-D figure-ground perception | S02 (3), S03 (1), S04 (8) |
| 1.12.493 | Grossberg 2003, Filling-in the forms | S02 (3), S03 (2) |
| 1.12.499 | Foley, Grossberg, Mingolla 2012, dARTSCAN | S06 (15), S13 (2) |
| 1.12.500 | Raizada and Grossberg 2001 (TR-2001-12, submitted to Cerebral Cortex), laminar a... | S02 (1), S14 (8) |
| 1.12.501 | Cao 2011, pARTSCAN position-invariant object learning | S06 (14) |
| 1.12.503 | Douglas and Martin 2004, Neuronal circuits of the neocortex | S14 (5), S16 (14) |
| 1.12.504 | Bastos 2012, Canonical microcircuits for predictive coding | S14 (3), S16 (18) |
| 1.12.509 | Shipp 2016, Neural Elements for Predictive Coding | S16 (12) |
| 1.12.513 | Bastos 2020, Layer and rhythm specificity for predictive routing | S16 (34) |
| 1.12.515 | Thomson 2010, Neocortical layer 6, a review | S16 (4) |
| 1.12.516 | Hawkins and Ahmad 2016, Why Neurons Have Thousands of Synapses | S16 (17) |
| 1.12.518 | Hawkins, Ahmad and Cui 2017, columns learn the structure of the world | S16 (23) |
| 1.12.520 | George 2009, Towards a Mathematical Theory of Cortical Micro-circuits | S14 (8) |
| 1.12.524 | Grossberg 2016, figure-ground separation and V2 border ownership | S02 (4), S04 (12) |
| 1.12.527 | Grossberg 2015, binocular fusion and predictive remapping (3D ARTSCAN) | S04 (7), S06 (27), S13 (3) |
| 1.12.531 | Potjans and Diesmann 2014, cell-type specific cortical microcircuit | S16 (50) |
| 1.12.532 | Linsley et al. 2018, horizontal gated recurrent units | S16 (24) |
| 1.12.542 | Harris and Shepherd 2015, The neocortical circuit: themes and variations | S14 (9), S16 (8) |
| 1.12.548 | Keller and Mrsic-Flogel 2018, Predictive processing: a canonical cortical comput... | S16 (4) |
| 1.12.556 | Heeger 1992, Normalization of cell responses in cat striate cortex | S16 (16) |
| 1.12.567 | Gilchrist et al. 1999, An anchoring theory of lightness perception | S01 (1), S03 (1) |
| 1.12.571 | E. Craft et al. 2007, A neural model of figure-ground organization | S04 (5) |
| 1.12.572 | Li Zhaoping 2005, border ownership in V2 | S02 (7), S04 (4) |
| 1.12.574 | Rao 1999, Predictive coding in the visual cortex | S16 (27) |
| 1.12.577 | Grossberg 1999, Neural dynamics of binocular brightness perception | S03 (4), S04 (4) |
| 1.12.585 | Boardman 1999, PHONET | S06 (1), S07 (5), S09 (13), S10 (1) |
| 1.12.589 | McLoughlin and Grossberg 1996, Cortical computation of stereo disparity | S04 (6) |
| 1.89.2 | Bullock, Grossberg and Guenther 1992, DIRECT | S13 (7), S15 (7) |
| 1.89.4 | Averbeck, Chafee, Crowe and Georgopoulos 2002, Parallel processing of serial movements in prefrontal cortex | S08 (2), S10 (1) |
| 1.89.21 | Carpenter and Grossberg 1987, ART 1 | S06 (10), S07 (12), S15 (12) |
| 1.89.22 | Carpenter and Grossberg 1990, ART 3 hierarchical search | S06 (13), S07 (7), S15 (10) |
| 1.89.23 | Carpenter 1997, distributed ART (dART) | S06 (17), S15 (8) |
| 1.89.25 | Carpenter and Grossberg 1987, ART 2 | S06 (17), S07 (5), S09 (3), S15 (11) |
| 1.89.34 | Bullock and Grossberg 1991, FLETE and VITE, speed and force rescaling | S13 (9) |
| 1.89.35 | Carpenter, Grossberg, Markuzon, Reynolds, Rosen 1992, Fuzzy ARTMAP | S06 (7), S07 (5) |
| 1.89.38 | Magnuson 2015, Phoneme restoration and empirical coverage of interactive activation and adaptive resonance models | S09 (1) |

## 3. Lineage statements that differ between subsystem documents

Each row gives the two statements, with locators, and whether an extract settles it. A row marked "stale" is an open item or correction in one document that another document's extract already resolves.

| Topic | Statement one | Statement two | Status |
| --- | --- | --- | --- |
| Source of the LGN layer 6 gain | S01 §1 para. 3: the layer 6 signal that gates LGN comes from S14. | S02 §1 para. 1: the layer 6 gain "is listed here as an interface"; S02 drives it. | Unsettled ownership. S14 owns layer 6, so the statement in S02 is the outlier. |
| Dopamine and the SNc signal | S10 §1 and S10 §2 rows 3, 5: dopamine from the PPTN and SNc gates learning and is S10's. | S11 §1 and S11 §5 table row "SNc dopamine N+ and N-": the dopamine signal is "S16". S16 §1 lists no dopamine content. | Unsettled. S11 names an owner that does not claim the signal. |
| LIST PARSE motor side: which subsystem and which equations | S08 §1 lists "LIST PARSE motor side, with VITE" as S08's behaviour; S08 §2 row 6 gives the motor side as eqs 9 to 21. | S13 §1 says the LIST PARSE motor side is in S13; S13 §2 rows 6 and 7 give the motor equations as 15 to 21 (TR 2008) and 16 to 22 (TR 2006). | Unsettled owner and boundary. The numbering is settled by S13 §2 row 6 and S08 §9 item 9. |
| Acetylcholine (ACh) owner | S14 §1: the ACh gate on layer 5 is in S10, and S14 covers it as its own material. S14 §5 table: nucleus basalis ACh owned by S10. | S12 §10 item 12: medial septum ACh has no stack-level owner. S07 §2 row 18 covers SMART's ACh gate (eq 28) as part of the match and reset account. | Unowned or split. S10 §2 does not list ACh. |
| Layer 4 in rodent V1 | S16 §2.2 (Harris and Shepherd row) says the S14 statement is that layer 4 is absent from rodent V1, quoting the round 1 report. | S14 §9 item 27 says that reading is wrong; Harris and Shepherd withdraw the layer statement and keep the spiny-cell statement only. | Stale in S16 §2.2. |
| Gilchrist et al. 1999 (1.12.567) | S01 §10 item 8: the paper "was not read for this document". | S03 §1 and §2 row 23: read whole. The extract is held (missing-papers §5). | Stale in S01. |
| nSTART extract | S15 §10 item 1: the nSTART equations are missing; only 1.12.343 and 1.12.379 name nSTART, and neither prints an equation. | 1.12.381 is held and read by S10 §2 row 7 and S11 §2 row 7 (eqs 2 to 26 transcribed). | Stale in S15. |
| Fang and Grossberg 2009: year and copy | S04 §2.1 and §2.2 cite "Fang and Grossberg 2009" as in the store, with 2009 and eqs 43 and 26 to 56. | S03 §2 row 13 and §9.4 item 2: the held copy is a preprint submitted April 2007; S03 §10 item 7 asks for the print. | The held copy is the 2007 preprint; the 2009 print is not held. Both documents use the same constants. |
| 1.12.383 and 1.12.306: which is the simplification | S01 §2 closing para.: the publication order and the dependence order differ; HG04 is the simpler model. | S03 §2 para. "Direction": 306 simplifies 383. S03 §9.1 item 5 notes that round 1 read it the other way. | Settled: HG04 simplifies the fuller 1.12.383 (1.12.306 §8, p. 797). |
| Gate lineage from 1.12.469 to 1.12.383 and 1.12.437 | S01 §2 row 3: 1.12.383 "generalises" the 1.12.469 boundary-gated diffusion. | S03 §9.3 item 10: 1.12.383 has its own long-range filling-in stage (A38 to A44), not the 1.12.437 eq 4 stage; S03 §9.3 item 12: lamina's gate is the 1.12.437 form, and the 1988 gate A23 is not built. | Two claims about the same gate; the extracts support S03 on the lamina gate. |
| Anchoring on the filled-in surface | S01 §10 item 4: "Closed": anchoring is S03's. | S03 §10 item 4: the composition of anchoring on F, which lamina runs (SurfaceLightness.java:100 to 108), is open. | S01 closes the ownership question only. S03 holds the composition open. |
| Reaction times for ARTSCAN (369 and 376 ms) | S06 §9 item R1-1 and S06 §2 row 15: 1.12.392 §6 prints inter-object 369 ms and object-to-location 376 ms; 1.12.351 §2.13 agrees. | S10 §9 item 29 and S13 §9 item 14: 1.12.351 §2.13 does not map the pair to a task. | Unsettled for 1.12.351. The 1.12.392 extract settles the value. |
| ARTSCAN year | S06 §2 row 15 and §10 item 6: 3D ARTSCAN 2015 (Frontiers) in the paper. | S06 §9.1 and §10 item 6: 1.12.351 Table 6 gives 2014 and cites a 2011 paper as [35]. | Settled for the paper: 2015 (its own reference list). |
| Year of Grossberg 2013 review (1.12.373) | Catalog 2012 (the online date). | Journal Neural Networks 37, 2013, in S08 §9 item 7, S10 §9 item 1, S11 §9.3 item 5, S12 §9 item 6, S13 §9 item 10, S14 §9 item 13, S15 §9 item 4, and S09 §9 item 7. | Settled: 2013. The 2012 "book" in the round 1 report is withdrawn in all eight. |
| TELOS year | S10 §2 row 4 and §9 item 15: 2003 (title page, revision 14 August 2003). | 1.12.351 and 1.12.379 cite it as 2004 (S10 §9 item 15). | Settled for the extract: the 1.12.388 title page gives submission to Neural Networks with final revision 14 August 2003, and the header gives no journal year. The 2004 is a citing document's claim, not checked against the journal. |
| GRIDSmap year | S12 §2 row 3: 2010. | S12 §9 item 14: 1.12.368 cites 2012 at pp. 580 and 583. | Open. No GRIDSmap extract exists, so no header settles it; the two years are citing-document claims only. |
| nSTART: a refinement of START or a new model | S10 §2 row 7: "refines START and adds BDNF". | S11 §2 row 7: 20 channels, a new rate formula, and Now Print from A instead of D. | Both are correct; S11 gives the changes, S10 the summary. |
| Motor side and the TR 2006 numbering | S08 §2 row 5: TR 2006 "runs one higher from eq 4 on" in an earlier draft. | S08 §9 item 9: it runs one higher from eq 6 on. | Settled by S08 §9 item 9 (1.12.455 eqs 4, 6). |
| Layer 6 to layer 4 form in YG04 and RG01 | S14 §9 item 12: YG04 puts the layer 6 term inside the layer 4 bracket with the LGN term; RG01 puts it in a bracket with C and uses the m path as inhibition. | S16 §2.3 table: both are "modulatory by statement"; RG01's regime rests on unprinted off-surround values. | Both claims hold for their own papers; the two forms are not the same term. |
| 3D ARTSCAN obligate constants | S04 §2.2 row 22: 1.12.527 reuses the obligate constants of 1.12.387. | S04 §9 item 9: 1.12.527 eq 33 prints its own constants and does not cite 1.12.387. | Internal to S04. The printed values agree; the citation does not. |
| Cohen and Grossberg 1984a tumbler | S08 §9 item 15: the tumbler is 1.12.297, as 1.12.303 §8 gives it. | S01 §9 item 36 and S03 §9.4 item 6: the 1.12.339 extract names 1.12.306, which is HG04. | 1.12.297 is the only candidate that is not HG04; 1.12.306 is wrong. Not held. |
| Identity of 1.12.344 | S02 §9.5: possibly a second copy of the 1.12.500 title. | S14 §2 row 17 and §9 item 22: the catalog copy of the Raizada and Grossberg 2003 article. | Settled by the extract: 1.12.344 is Grossberg 2007, "Towards a unified theory of neocortex" (TR CAS/CNS-2006-008), a revision of 1.12.414; the catalog title is wrong and the 2003 article is not held (`papers/1.12.344.md` §1; S02 §9; S14 §9 item 22). |
| Catalog title of 1.89.34 | S13 §2 row 3 and §9 item 3: the PDF is Bullock and Grossberg 1991. | Catalog title "Grossberg and Kuperstein 1986". | Catalog error; the PDF governs. |
| Corticogeniculate feedback sign | S01 §10 item 2: Gove et al. call the streams excitatory (p. 1031); RG01 has an excitatory on-centre and an inhibitory off-surround. | Sillito et al. 1994 is the held-out data source. | Open. S01 §10 item 2 records the sign as unsettled. |
| Pooled signal M and the rectifier | S01 §9 item 16: the rectifier in HG04 A18 is present in LightnessFrontEnd. | S03 §9.2 item 1: the code has Math.max at lines 94 and 123. | Settled in favour of the code. |
| Range of the front-end equations | S03 §1: S01 owns 306 A1 to A16. | S01 §2 row 7: S01 covers the two-scale contrast A9 to A18. | A17 and A18 are claimed by neither document cleanly; M is A18, so the handover sits at A18. |
| Potjans and Diesmann year and copy | S16 §9 items 7 and 8: the file is the 2011 arXiv v1 preprint; the catalog gives 2014. | S16 §9 item 8: the round 1 report gave 2021. | Settled: the extract is the 2011 preprint; the 2014 text is not held. |
| VITE author | README §0.1: "Grossberg 1988 and related T3 papers". | 1.12.363 header: Bullock and Grossberg 1988, VITE. | Settled by the extract header. |
| LISTELOS author and year | README §0.1: "(T3, Grossberg 2012)". | 1.12.404 header: Silver, Grossberg, Bullock, Histed and Miller 2011, lisTELOS. | Settled by the extract header. |
| MOTIVATOR author and year | README §0.1: "(T3, Grossberg 2012)". | 1.12.395 header: Dranias, Grossberg and Bullock 2007. S10 §9 item 3 says the PDF title is "Dopaminergic and Non-Dopaminergic Value Systems", not the catalog's. | Settled by the header for authors and year; the title conflict is S10's. |
| TELOS source | README §0.1: "Fig 41 of Grossberg 2021; its role in saccade selection is inferred from T3 snippets". | 1.12.388 header: Brown, Bullock and Grossberg 2003, TELOS, read in full (S10 §2 row 4; S13 §5.5). | The README reads TELOS second-hand; the stack holds the paper. |
| DIRECT year | README §0.1: "Bullock, Grossberg and Guenther 1993; T3 holds the 1992 technical report". | 1.89.2 header: Bullock, Grossberg and Guenther 1992, DIRECT. | Settled for the extract as 1992. The 1993 published year is not checked. |
| cARTWORD authors | README §0.1: "Grossberg and Kazerounian 2011". | 1.12.302 full reference: Grossberg and Kazerounian 2011, cARTWORD (the title line reads Grossberg 2011). | Settled by the full reference: the README's two authors are right. |
| ARTSCAN source | README §0.1: "the 2002 laminar architecture paper". | 1.12.392 header: Fazl 2009, ARTSCAN; no 2002 extract is held. | Unsettled: the stack's ARTSCAN paper is 2009 and the README's 2002 paper is not in the store. |
| Chunk gate source | README §0.1 (GK11): "Grossberg and Kazerounian 2011, the source of the chunk gate equations". | 1.12.330 (KG14, 2014) eq 7 holds the habituative gate Z_i (S07 §2 row 21; S09 §2). 1.12.302 (2011) holds the cARTWORD gate (S09 §2 row 8). | Unsettled which paper the README means. |
| ART 3 status | README §0.1: ART 3 "(inferred)". | 1.89.22 is held: Carpenter and Grossberg 1990, ART 3 hierarchical search (the title line reads Carpenter 1990). | Settled: held and read (S06 §2 row 3). |
| Bastos 2012 and Douglas and Martin 2004 | README known gaps: "not read". | Extracts 1.12.504 and 1.12.503 are held; S14 and S16 cite them. | Settled that extracts exist; whether they were read in full is not checked here. |
| Layer 2/3 bipole source | README §1.1 cites "Raizada and Grossberg 2003" as a printed source. | The 2003 article is not held. 1.12.344 (Grossberg 2007) Fig 6 caption, p. 19, states the bipole rule in words, reprinted from Grossberg and Raizada 2000, with no equation (`papers/1.12.344.md` §6). | Partly settled: the rule in words is printed in the held set; the 2003 caption the README cites is unchecked (O11). |
| Planes per simulation | README §1.7: "The number of planes per simulation is not printed". | S04 §2.1 reads the plane counts from the prints: 1.12.353 two, 1.12.437 three, 1.12.438 five. | Conflicting: the README says not printed; the stack reads a count per paper. |
| Grossberg and Raizada 2000 | README §1.2 and §1.1 cite "Grossberg and Raizada 2000" for layers 5 and 1. | 1.12.422 full reference: Grossberg and Raizada 2000, contrast-sensitive grouping (the title line reads Grossberg 2000). The 1999 technical report is not held. | Settled by the full reference: the README's two authors are right. |
| Grossberg and Myers 2000 | README §1.7 cites Figure 11A of Grossberg and Myers 2000 for the 100 to 200 ms timescale. | 1.12.389 header: Grossberg and Myers 2000, ARTWORD; S09 §10 item 12 says only the technical report is held. | Header gives the year; the timescale figure is not checked. |
| Grossberg, Boardman and Cohen 1997 | README §1.7 cites this with an APA doi for the chunk-versus-item timescale. | 1.12.311 full reference: Grossberg, Boardman and Cohen 1997, variable-rate speech categorization (DOI 10.1037/0096-1523.23.2.481); the title line reads Grossberg 1997. | Settled by the full reference: the three authors and the README's DOI match. |
| LIST PARSE gain | README C5: "b .7 or .2". | S16 §2.3 table: LIST PARSE eq 2 gives "e" as 0.05 human and 0.2 monkey. | Unsettled: the two documents name different parameters; not checked against the print. |

## 4. Papers the specification needs and does not hold

Each row lists one paper (deduplicated across the subsystem section 10 lists and missing-papers.md), the subsystems that name it, and the decision it would settle. Entries that appear only in missing-papers.md and no subsystem document are in the last row.

| Paper | Tumbler or status | Subsystems | Decision it would settle | Locator |
| --- | --- | --- | --- | --- |
| Sillito, Jones, Gerstein and West 1994, Nature 369 | No open copy (missing-papers §1) | S01, S14 | Sign and layer of corticogeniculate feedback; S01 decision 2 | S01 §10 item 2; S14 §10 item 9 |
| Montero 1990 | No T3 presence check | S01 | Excitatory sign of the corticogeniculate feedback | S01 §10 item 9 |
| Cohen and Grossberg 1984 (Percept Psychophys 36) | Not held; tumbler unresolved | S03, S01, S08 | Chromatic FIDO equation; origin of the feature contour and diffusion filling-in; 1984a tumbler | S03 §10 item 5; S01 §10 item 9; S08 §9 item 15 |
| Grossberg and McLoughlin 1997 (in press) and Francis and Grossberg 1996 | Not held; Grossberg and McLoughlin is "not recorded" in missing-papers §1 | S03, S04, S05 | FACADE mathematics; the depth-indexed equations of 1.12.491 | S03 §10 item 9; S05 §10 item 3 |
| Grossberg and Hong 2006 journal print of 1.12.383 | Not held | S01, S03 | tau_H (A47); phi_z; A27 to A32 layout; BHCAW anchoring | S01 §10 item 5; S03 §10 items 1 and 3 |
| Fang and Grossberg 2009 print of 1.12.437 | Only the 2007 preprint is held | S03, S04 | phi_z; integration method (Euler against steady state); the time scale | S03 §10 items 1, 2, 7; S04 §10 item 5 |
| Kelly and Grossberg 2000 appendix | Web address; not in the PDF | S03 | Benary and checkerboard numbers | S03 §10 item 8 |
| Grossberg and Kelly 1999 appendix | Missing from the TR | S03 | alpha_2 and Gamma of eqs 5, 6; the sign question in S03 §4.7 | S03 §10 item 10 |
| Grossberg 1987 binocular equations | No held paper prints them; 1.12.364 prints none | S03, S04 | Binocular syncytium constants for the binocular stage | S03 §10 item 12; S04 §10 item 2 |
| Grossberg, Srinivasan and Yazdanbakhsh 2011, V1 to V2 absolute-to-relative transform | No tumbler; not in the store as far as checked | S04 | The side signal of the 3D LAMINART ownership account | S04 §10 item 4 |
| Smallman and McKee 1995 | Not held | S04 | Acceptance target for the first build test | S04 §10 items 9, 10 |
| Thomas et al. 2002; Zhou et al. 2000; Ohzawa, DeAngelis and Freeman 1990; Poggio and Fischer 1977; Fleet, Wagner and Heeger 1996 | Not held | S04 | Acceptance targets for border ownership and disparity tuning | S04 §10 item 9 |
| Raizada and Grossberg 2003 (Cerebral Cortex 13) | Not held; 1.12.344, catalogued under this title, is Grossberg 2007 | S02, S14 | Attention Gaussian formula and normalisation; Fig 6 data; V2 layer 2/3 equations | S02 §10 item 3 (attention); S14 §10 items 5, 7 |
| Grossberg and Huang 2009 and Li 1998 | Not held; 1.12.329 (ARTSCENE, Journal of Vision 2009) may be the Grossberg and Huang paper [inferred] | S02 | ALONG_RATIO = 3 and POOL_RADIUS = 2 | S02 §10 item 5 |
| Raw kernel or digitised data for RG01 Figs 7 and 8 | Images only | S02, S14 | W+, W- and H values; sign of the layer 6 to 4 net | S02 §10 item 4; S14 §10 item 1 |
| Chey, Grossberg and Mingolla 1997 and 1998 | Not held; 1.12.384 and 1.12.382 cite them | S05 | Transient stage; multi-scale short-range threshold; speed tuning | S05 §10 item 2 |
| Baloch and Grossberg 1997; Baloch, Grossberg, Mingolla and Nogueira 1998 (JOSA A 16) | Not held | S05 | Whether the transient stage splits ON and OFF; whether the first long-range filter is squared (law E) | S05 §10 item 3 |
| Grossberg and Rudd 1989, 1992 | Not held | S05 | As for Baloch | S05 §10 item 3 |
| Browning, Grossberg and Mingolla 2009 (ViSTARS) | Not held | S05, S12 | The 3D FORMOTION to STARS interface | S05 §10 item 4; S12 §1 |
| Laminar MT and MST paper (2021 series) | Not held | S05 | Layer assignment of the 2008 laws; the placement of the short-range filter and competition | S05 §10 items 5, 11 |
| Roitman and Shadlen 2002; Shadlen and Newsome 2001; Mazurek et al. 2003; Gold and Shadlen 2003; Palmer, Huk and Shadlen 2005 | Not held | S05 | Data targets for the 1.12.332 decision model | S05 §10 item 8 |
| Amis and Carpenter 2007 (Default ARTMAP 2) | Not held as a document | S06 | ARTSCENE classifier; journal version may differ | S06 §10 item 4 |
| Chang, Grossberg and Cao 2014 (ARTSCENE Search); Huang and Grossberg 2010; Brown and Denney 2007 | Not held | S06 | ARTSCENE Search; reaction-time data behind the ARTSCAN family | S06 §10 item 5 |
| Carpenter, Milenova and Noeske 1998 (dARTMAP); Carpenter 1994a, 1994b | Not held | S06 | dARTMAP map-field parameters; distributed instar and outstar laws of dART | S06 §10 item 3; S15 §2 |
| Grossberg and Stone 1986; Carpenter and Grossberg 1991, 1993; Carpenter et al. 1992; Banquet and Grossberg 1987 | Not held | S07 | Match tracking and the ART lineage in S07 | S07 §10 item 3 |
| Proof that layer 4 reset favours weakly active cells (cited to Grossberg and Seidman 2006) | Not in either held text | S07 | Whether SMART's selective reset has a proof | S07 §9 item 20 |
| Grossberg and Repin 2003 (SpaN) | No tumbler | S08, S12 | Onset and count equations (A1 to A6) of RankMap and lisTELOS counting | S08 §2 row 12; S08 §10 item 7; S12 §1 |
| Grossberg 1978, "A theory of human memory" (Progress in Theoretical Biology 5:233-374), and the other 1978 item-and-order work cited with it (title not recorded in the held extracts) | Not held. 1.12.326, catalogued under the first title, is the companion chapter "Communication, memory, and development" | S08 | Item-level STM dynamics and the LTM invariance principle | S08 §10 item 8 |
| Bradski, Carpenter and Grossberg 1992 (STORE 1, Neural Computation 4:270-286) | Not held. 1.12.256 is the authors' 1992 IJCNN paper (STORE 2 with a repeat selector), not STORE 1 | S08 | STORE 1 item dynamics | S08 §10 item 8 |
| Grossberg 2022 music chunk (chunk dabc72b0) | No tumbler in S08; 1.12.403 is held and extracted by S11 | S08 | Sequence statements; whether 1.12.403 is the same chunk [inferred] | S08 §2 row 13; S08 §10 item 14; S11 §2 row 13 |
| Averbeck et al. 2003a, 2003b; Histed and Miller 2006; Henson et al. 1996; Tan and Ward 2000; Murdock 1961, 1962; Page and Norris 1998; Cowan 1999 | Not held | S08 | Data behind LIST PARSE Figs 6 to 9 and the Silver Figs 12 to 16 (Averbeck et al. 2002, behind Fig 10, is held as 1.89.4) | S08 §10 item 17 |
| Grossberg and Pearson 2008, the published Psych Review article | Not held; TR 2008 is held | S08, S14 | Journal pagination (code cites pages 096 to 098); the human and monkey b and the noise reading | S08 §10 items 1, 2; S14 §10 item 12 |
| KG14 supplement or the RDR-094 calibration record | Not held | S08, S09 | E, F, H and L of KG14 (calibrated in Kg14Params.CHOSEN) | S08 §10 item 10; S09 §10 item 1 |
| KG14 authors' code | Not held | S08, S09 | Eq 8 at abs(J) = 1; the eq 11 branch for c_j <= 0.2 with commitment to J; the feedforward off-surround | S08 §9 items 17 to 18; S09 §10 items 2, 3 |
| cARTWORD authors' code | Not held | S09 | Eq 14 and eq 17 placement of the self-excitation gate; the input amplitude (0.1 or 0.05) | S09 §10 items 6 to 8 |
| Repp 1978, 1980; Miller and Liberman 1979; Schwab et al. 1981 | Not held | S09 | Data behind the PHONET, ARTPHONE and ARTWORD fits | S09 §10 item 19 |
| Grossberg and Myers 2000 (ARTWORD, journal) | Only the 1999 TR is held (1.12.389) | S09 | theta_1 to theta_8 of the response map | S09 §10 item 12 |
| Grossberg 1973 (quenching threshold); Ellias and Grossberg 1975; Hirsch 1982, 1985 | Not held | S15 | Stability and instar derivations | S15 §10 items 4, 5 |
| Gaudiano and Grossberg 1991, 1992 | Not held | S10, S15 | Mass-action transmitter term of the gate; whether mu s^2 or a more complex term is printed | S10 §10 item 4; S15 §10 item 6 |
| Gorchetchnikov 2000 (eq A5 cited by kg14/Kg14Gates.java:7) | Not held; 1.12.310 is the 2007 paper | S11, S12, S15 | The habituative gate citation in code | S11 §9.3 item 1; S12 §9 item 21; S15 §10 item 7 |
| CogEM originals: Grossberg 1968, 1971, 1972a, 1972b, 1975; Grossberg and Levine 1987 (Grossberg and Schmajuk 1987 is held as 1.12.369) | Not held | S10 | Gated dipole transmitter form cited by MOTIVATOR; origin of the habituative law | S10 §10 item 1 |
| Dranias, Grossberg and Bullock 2008 (companion to MOTIVATOR) | Not held | S10 | Base rate B and the decay conflict of MOTIVATOR eqs 8, 9 against 36 to 41 | S10 §10 item 2; S10 §9 item 5 |
| TELOS on-line appendix (1.12.388, pp. 43 to 45); Brown, Bullock and Grossberg 2000 (short TELOS) and TR 2000-023 | Not held | S10 | Integration step, normalising constant n, learning rate | S10 §10 items 3, 8 |
| Grossberg and Schmajuk 1989 | Not in T3 (round 1) | S10, S11 | START channel count (80 or 20), unit of time, half-saturation of f(x) | S11 §10 items 1, 3; S10 §10 item 5 |
| Grossberg and Merrill 1996 (cerebellar START readout, Fig 16a) | Not in T3 | S11, S13 | Cerebellar readout interface to S13; cerebellar constants | S11 §10 item 7 |
| MacDonald et al. 2011 (time-cell onset and spread) | Not in T3 | S11 | Numerical time-cell target (Weber property) | S11 §10 item 8 |
| Gibbon 1977; Smith 1968 | Not in T3 | S11 | Weber fraction; eyeblink data of GM1992 Fig 1 | S11 §10 item 9 |
| Grossberg and Paine 2000 (AVITEWRITE base model) | Not in T3 | S11, S13 | Whether eq 2 of 1.12.319 is a START form; second source of the gain | S11 §10 item 10; S13 §10 item 5 |
| Grossberg and Pilly (in press), chapter 16 source | Not held | S11, S12 | Constants A, B, C, gamma, eta_m, lambda, mu_m of Fig 16.25; f and g | S11 §10 item 12; S12 §10 items 3, 10 |
| Pilly and Grossberg 2013 (spiking GridPlaceMap); Grossberg and Pilly 2012 (PLoS Comput Biol) | Not held | S12 | Place-cell area (CA1 or CA3); habituative gate in the population dynamics; dorsoventral gradient | S12 §10 items 1, 2, 3 |
| Mhatre, Gorchetchnikov and Grossberg (GRIDSmap) | Not held | S12 | Its equations; its year | S12 §10 item 7 |
| Sargolini et al. 2006; Skaggs et al. 1993, 1996; Langston and Wills supplements; Hafting et al. 2005; Langston et al. 2010; Wills et al. 2010; Barry et al. 2007 | Not held | S12 | Gridness, spatial-information and autocorrelation definitions; rat trajectories | S12 §10 items 5, 13 |
| ModelDB 148035 (authors' code mirror cited in the design of record) | Not in T3 | S12 | Units and constants A, alpha, beta, lambda_w of 1.12.357 | S12 §10 item 4 |
| Data mining with ART (2021) | No tumbler; no extract | S12 | Not in this subsystem's list | S12 §10 item 11 |
| Kuperstein 1986 | Not held; not in missing-papers | S13 | Saccade generator, SC and FEF equations (no held source with equations) | S13 §10 item 1 |
| SACCART source | Prose only in 1.12.368 p. 605 and 1.12.351 §4.4 | S13 | Whether SACCART has equations | S13 §10 item 2 |
| Mély, Linsley and Serre 2018 (Psych Review 125) | Open copy blocked by bot check (missing-papers §2a) | S16 | Continuous-model constants of hGRU eq 1 | S16 §10 item 12 |
| Carandini and Heeger 2012; Reynolds and Heeger 2009 | Excerpts only | S16 | Normalisation form each prints; the Heeger eq 4 lineage | S16 §10 item 9 |
| Kanai et al. 2015, eq A3 | Not held | S16 | Dynamics of the predictive template in Shipp's Fig 1 | S16 §10 item 10 |
| Felleman and Van Essen 1991 | Not held | S16 | Hierarchy order used to label feedforward and feedback | S16 §10 item 13 |
| Douglas, Martin and Whitteridge 1989 (Neural Computation 1) | Not held; missing-papers §1 | S14, S16 | Canonical microcircuit reading of layer 6 | S14 §10 item 10 (layer 6 subtypes); S16 §10 item 4 |
| Binzegger, Douglas and Martin 2004 (J Neurosci 24) | Capture failed (missing-papers §2a) | S14, S16 | Anatomical counts behind the Potjans and Diesmann N and C_a | S14 §10 item 9; S16 §10 item 3 |
| McGuire et al. 1984 (J Neurosci 4); Ahmed et al. 1994 (J Comp Neurol 341) | Not held | S16 | Target type of layer 6 to layer 4 synapses (the 37 percent interneuron question) | S16 §10 item 1 |
| Rao and Ballard 1999, ref 26 (Fig 6 parameters) | Not in the extract | S16 | Fig 6 parameters and the Fig 5b count | S16 §10 item 5 |
| Olsen 2012 | Excerpt only | S16 | The 81 to 84 percent suppression figure | S16 §9 item 4 |
| Potjans and Diesmann 2014 article | Only the 2011 arXiv v1 is held | S16 | Table 3 and Table 4 of the 2014 text; page-level claims | S16 §10 item 2 |
| Bastos et al. 2020, per-monkey and per-layer data | Not in the text | S16 | Sample sizes for coherence and Granger causality | S16 §10 item 11 |
| Hawkins and Ahmad 2016, S1 Text (Tables A to C) | Not in the PDF | S16 | Error rates behind the permanence and NMDA thresholds | S16 §10 item 14 |
| Grossberg 2017 (hard problem, Neural Networks 87) | No catalog record; no open copy (missing-papers §1) | S14 | Resonance survey; not a parameter source | S14 §10 item 9 |
| Callaway and Wiser 1996 | Not held | S14 | Layer 5 to 6 horizontal contacts | S14 §10 item 6 |
| SMART supplementary Table 4 (synapse weights, conductances, delays) | Not in the print | S14 | The 6I to layer 4 weight | S14 §10 item 2 |
| Layer 5 apical driver (SMART thalamic against V2 layer 6 feedback) | Needs a simulation or the 2021 chapter's data | S14 | Which input dominates layer 5 | S14 §10 item 4 |
| Douglas and Martin layer 6 subtypes (eight in area 17) | Not in the held extracts beyond 1.12.503 §6 | S14 | Layer 6 cell classes | S14 §10 item 10 |
| Missing-papers.md items named by no subsystem section 10 | See missing-papers.md §1 and §2a | none | Stratford et al. 1996; Thomson and Bannister 2003; Palma, Grossberg and Versace 2011; Hupé et al. 1998; Lamme and Roelfsema 2000; Self et al. 2013; Neumann and Sepp 1999; Li 1999; Yen et al. 1999; Carpenter 2001; Markov et al. 2014; Stettler et al. 2002; Angelucci et al. 2002; Li, Piëch and Gilbert 2006; Lee et al. 1998; De Weerd et al. 1998; Kok et al. 2016; Roelfsema 2006; von der Heydt et al. 1984; Briggs and Usrey 2009 (also S01 §9 item 9) | Settles no decision named in a subsystem document; the physiology rows in S14 and S16 are the nearest users |

Eight rows left this table on 2026-12-15 because their papers are now held and extracted. Cohen and Grossberg 1983 is `papers/1.12.272.md` (eq 21 on p. 818 is the Liapunov function; S15 §4.9). The Grossberg and Williamson 1998 technical report is `papers/1.12.459.md` (Fig 4 settles H at K = 2; S02 §10). Grossberg 1980, "How does a brain build a cognitive code?", is `papers/1.12.380.md` (S07 §10 item 1; the earlier locator to S06 §10 item 1 was wrong, since S06 lists no such item). Gorchetchnikov, Versace and Hasselmo 2005 is `papers/1.12.262.md` (S07 §10 item 2). Magnuson 2015 is `papers/1.89.38.md` and Grossberg and Kazerounian 2016 is `papers/1.12.316.md` (S09 §10 item 15). Averbeck et al. 2002 is `papers/1.89.4.md` (S08 §10 item 17). Grossberg and Schmajuk 1987 is `papers/1.12.369.md` (S10 §10 item 1). Three rows stay with a corrected identity: Grossberg 1978 "A theory of human memory" (1.12.326 is the companion chapter), STORE 1 in Neural Computation (1.12.256 is the IJCNN paper) and Raizada and Grossberg 2003 (1.12.344 is Grossberg 2007).

Missing-papers also records that Kuperstein 1986 and Raizada and Grossberg 2003 need entries; neither is in the inventory now. The 2003 entry named 1.12.344, which is Grossberg 2007 (`papers/1.12.344.md` §1). S13 §10 item 1 asks for the first. S14 §10 item 5 asks for the second to be acquired.

## 5. Decisions of record

### 5.1 Decisions the subsystem documents already take

| Decision | Recorded in | Locator |
| --- | --- | --- |
| Anchoring A19 to A31 belongs to S03. S01 hands the pooled signal M (HG04 A18) to S03. | S01 §1 para. 2; S03 §1 | S01 §10 item 4 |
| Lamina's composition of anchoring on the filled-in surface is lamina's, not a held paper's; it stays an open decision. | S03 §1; S03 §10 item 4 | SurfaceLightness.java:100 to 108 |
| The boundary build is the RG01 circuit. The 1985 BCS, Ross et al. 2000 and the 2001 developmental model supply constants and kernels, not a second circuit. | S02 §2 closing para. | S02 §2 row 19 |
| Depth and binocular base: Fang and Grossberg 2009 (1.12.437) is the recommended base; the lamina gate is the 1.12.437 eq 6 form. | S04 §4.1; S03 §4.3 | S03 §4.5 |
| Plane counts: 1.12.353 has two planes; 1.12.437 has three; 1.12.438, 1.12.436 and 1.12.387 have five. | S04 §2.1 (plane-count table) | S04 §2.1 |
| The depth-stage gate is attributed to Fang and Grossberg alone; the 1988 gate A23 is not implemented. | S03 §4.5 (gate lineage); S03 §2 row 3 | S03 §9.5 item 4 (constants match 1.12.437 eq 6) |
| Lightness constants follow HG04 (2004) Table 1, not the 2006 technical report. | S03 §9.5 item 1 | LightnessParams.paper() |
| The motion-only acceptance set is the 1.12.382 figure cases; the build follows 1.12.384 for 3D FORMOTION. | S05 §7.1; S05 §10 item 11 | S05 §7.1 |
| Match, vigilance, reset and orienting laws belong to S07. Category choice, templates and weight learning belong to S06. Generic shunting, habituative, instar, outstar and signal forms belong to S15. | S06 §1; S07 §1; S15 §1 | S07 §1 |
| The reset enters S14 as an input; S14 does not compute it. | S14 §1 | S07 §2 row 18 |
| The shunting kernel fixes D = 1 in Kernels.shuntRate; ART 2's free D is not built as a kernel slot, and a D above 0 folds by Rule F3 (S15 §4.1). | S15 §9 item 15; S10 §9 item 33 | Kernels.java:29 |
| LIST PARSE: TR 2008 (1.12.398) is the reference version and its numbering is the code's. | S08 §2 (paragraph after table); S13 §2 row 7 | S08 §2 |
| VITE: 1.12.363 is the equation of record; alpha 30 and n 1.4 come from its figure captions. | S13 §1; S13 §2 row 1; S13 §9 item 1 | 1.12.363 Fig 19 p. 73 |
| START: 1.12.349 is the reference version for this build, with 1.12.381 as a separate variant. | S11 §2 row 2; S11 §5.2 | S11 §4.1 |
| Grid: 1.12.357 (2012 rate model, no habituative gate) is the recommended build. | S12 §2 row 4; S12 §4 | S12 §10 item 2 |
| Chunk learning: KG14 with its gains and E, F, H, L as calibrated in Kg14Params.CHOSEN, not printed. | S08 §10 item 10; S09 §10 item 1 | Kg14Params.CHOSEN |
| KG14 reset is per chunk: each gate is charged by its own signal h(c_j). | S07 §9 item 11 | MatchReset comment item 5 |
| 3D ARTSCAN runs one depth plane per run. | S04 §2.1 row for 1.12.527; S06 §2 row 15 | 1.12.527 sec 4 p. 12 |
| Lamina's constants with no printed source are engineered and recorded as such: dt = 0.1 and tolerance 1e-5; the attention Gaussian ATT_TWO_VAR = 2 sd^2; phi_z = 0.001. | S02 §10 (time step and stop rule paragraph); S14 §10 item 7; S03 §10 item 1 | LaminartCore5Cg4.java:39, :42 |
| HG04 is the tumbler 1.12.306. The code's 1.12.462 is wrong and is to be corrected. | S01 §9 item 28 | lightness/package-info.java:4 |
| LIST PARSE code locators use the article pages 096 to 098; TR 2008 places eqs 6 and 7 on p. 97. | S08 §10 item 1 | ListParseParams.java:50 to 54 |

### 5.2 Open decisions the build must still take

Specification sec 8.2 carries the current status of each row below. Since the repair round of 2026-12-15 several are settled or adopted there: the LGN gain owner (O16), the LIST PARSE motor side (O55), the dopamine owner (O56), ACh (O57, adopted), the place-cell area (O58), the spectral-spacing gate (O59) and the LIST PARSE top-down term (O53).

| Decision | Options named | Locator |
| --- | --- | --- |
| Retina front end: HG04 (photoreceptor and horizontal cells, ON only) or Gove et al. 1995 (ON and OFF, no gain control). No held paper maps one onto the other. | Pick one, or build both as separate stages | S01 §10 item 1 |
| Corticogeniculate feedback: endstopped Competition 1 output (Gove) or V1 layer 6 gain (RG01). | Sign and source | S01 §10 item 2 |
| Owner of the LGN layer 6 gain: S14 (S01) or S02 (S02). | Assign one | S01 §1; S02 §1 |
| Pixel-to-visual-angle scale, unprinted in every front-end paper. | Fix by calibration | S01 §10 item 3 |
| Integration method and phi_z for the filling-in. | Euler or steady state | S03 §10 items 1, 2 |
| Composition of anchoring on F. | Apply A to F (lamina) or BHCAW on F (A45) | S03 §10 item 4 |
| Layer 6 to layer 4 term: independent drive, gain, or interneuron-mediated inhibition. The rival sources do not decide it. | One term | S16 §2.3 final para. |
| MT and MST law: 1.12.384 eqs A16 and A21, against 1.12.332 eqs 23 and 28, and the 1.12.382 forms. | Name the choice | S05 §10 item 9 |
| LIST PARSE top-down term (eq 3): the code omits it in every simulation; the printed eq 3 has it. | Check TR 2008 simulation descriptions | S08 §10 item 3 |
| START Now Print driver: D (START) or A (nSTART). | One driver, or both | S11 §10 item 5 |
| START channel count: 80 (GM1992) or 20 (nSTART). | Needs GS1989 or a calibration | S11 §10 item 1 |
| START time unit: 1 unit = 1000 ms (implied by GM1992); nSTART rates are in ms. | Settle the unit | S11 §9.1 item 7; S11 §10 item 2 |
| ART 1 needs L > 1; the kit's instar sets give L = 1 or 1/2. | Change the kit's parameters or accept the departure | S15 §10 item 2; S06 §10 item 12 |
| Place-cell area: CA1, CA3 or DG/CA3. | Settle from 2012 figures and Introduction | S12 §10 item 1 |
| Habituative gate in the spectral spacing population (present in 1.12.368, absent in 1.12.357). | Include or remove | S12 §10 item 2 |
| Owner of LIST PARSE motor side (S08 or S13). | Assign one | S08 §1; S13 §1 |
| Owner of the dopamine SNc signal and Now Print (S10 or S16 as named in S11). | Assign one (S10 by its scope) | S10 §1; S11 §1 |
| Owner of medial septum and nucleus basalis ACh (S10, S14, or none). | Assign one | S12 §10 item 12; S14 §1 |
| Layer 5 apical driver: nonspecific thalamus (SMART) or V2 layer 6 (2021 review). | Test on the 2021 chapter's data | S14 §10 item 4 |
| Motor-side equations and the VITE build: lamina has no VITE implementation. | Build at alpha = 30 with eq 6 GO, or defer | S13 §10 item 6 |
| Which of the 1.12.349 and 1.12.381 forms governs the channel rate formula. | Choose one per build | S11 §10 items 1, 2 |

### 5.3 Stale statements to correct in the subsystem documents

Each of these is already resolved by an extract or by another document. The fix is a text edit in the document named, not a new decision.

| Document | Stale statement | Resolved by |
| --- | --- | --- |
| S01 §10 item 8 | Gilchrist 1999 (1.12.567) not read | S03 §1, §2 row 23 (read whole) |
| S15 §10 item 1 | nSTART equations missing | 1.12.381 is held; S10 §2 row 7 and S11 §2 row 7 |
| S16 §2.2 Harris and Shepherd row | S14 says layer 4 absent from rodent V1 | S14 §9 item 27 withdraws it |
| S04 §2.2 row for 1.12.527 | 1.12.527 reuses 1.12.387 constants | S04 §9 item 9 (it prints its own) |
| S11 §1 | SNc dopamine is S16's | S10 §1 and §2 rows 3 and 5 |
