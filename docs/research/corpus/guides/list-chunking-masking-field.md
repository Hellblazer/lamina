# List chunking and masking fields: family guide

## Scope

The family holds 33 papers, from Grossberg 1984 (1.12.297) to Grossberg 2025 (1.12.321). Sixteen are kind model and one more (1.12.394) is kind model-application; thirteen are theory chapters without equations, one (1.12.373) is a review, one (1.12.335) is kind other, and one (1.12.316) is a reply, kind model-application. Most are by Stephen Grossberg, with Cohen, Pearson, Myers, Boardman, Kazerounian and Gnadt as co-authors on some. The family covers one idea over four decades: a masking field is a shunting on-center off-surround network that reads a short-term memory pattern and groups items into list chunks, so that a sequence of items is stored and read out in order. The papers differ in what the masking field is attached to: sublists of letters, phonemic items in speech, motor plans, or the prefrontal cortex.

The sixteen papers of kind model are dated 1986 to 2014. The later papers (2013 onward) describe existing circuits, and most print no model equations; the 2021 chapter 1.12.394 reports simulation results, several of them cited from earlier articles, and leaves several constants unvalued. No paper gets a port verdict of yes. Grossberg and Pearson 2008 (1.12.454) gets partly: its equations are printed, but its parameters are unsettled (see Port state).

## How the models developed

The sequence below follows the years of the papers. Each step names the paper, its tumbler, and the page given in the records.

1. Grossberg 1984 (1.12.297) names the masking field (p. 4) and states the LTM Invariance Principle (p. 16) and the Sequence Masking Principle (p. 19). It has no equations. It explains the word length effect as a consequence of unitization (p. 2) and argues that short-term temporal order can come from long-term invariance without a serial buffer.
2. Cohen and Grossberg 1986 (1.12.303) gives the first shunting masking field with developmental growth rules. Longer sublists, up to a maximal length, get stronger prewired masking (p. 3). The masking parameters come from random growth from the item field, self-similar growth and conservation of synaptic sites (p. 8). The rehearsal wave and output gate appear (p. 6). The simulations use two fixed parameter sets, total-choice for Figs. 6 to 13 and partial-choice for Figs. 14 to 16.
3. Grossberg and Stone 1986 (1.12.335) applies adaptive resonance theory to word recognition and recall. Recognition is a resonant match between a bottom-up adaptive filter and a top-down learned template. The paper states the 2/3 Rule (p. 11) and places a masking field over list representations in a macrocircuit (p. 14, Figure 5). It reports no simulations of its own.
4. Cohen and Grossberg 1987 (1.12.322) adds learning to the masking field. The LTM law is non-Hebbian (p. 12). Its sampling signal grows faster than linearly with F2 activity, so learning is faster where activity is large (eq. 4 and Figure 8, p. 12); the simulated sigmoid form is on p. 24. Adaptive sharpening appears (pp. 11, 14). The paper proposes a three-stage structurally stabilized design and says each masking field will be embedded in an ART module.
5. Grossberg 1987 (1.12.399) is a book chapter that derives serial-order behavior from embedding-field equations. It gives the quenching threshold of shunting competition (pp. 43 to 46), outstar factorization (pp. 19 to 21), context-modulated avalanches (pp. 24 to 28), the LTM Invariance Principle (pp. 72 to 76) and a self-similar masking field (pp. 80 to 90). It runs no simulations of its own.
6. Grossberg 1987 (1.89.18) sets out competitive learning and adaptive resonance: an item level and a list level (p. 6), vigilance-based match and reset in prose (p. 9; Figure 1, p. 7), and the 2/3 rule (p. 12). Its one simulation is an alphabet learning run (Figure 6). Grossberg 1988 (1.12.367), a review of nonlinear neural networks, prints the masking field as a multiple-scale, self-similar network whose inhibitory coefficient is |K|(1 + |K ∩ J|) (printed pp. 28 to 29, eqs. 52 to 61). The review attributes the field to Grossberg (1978a) and its simulations to Cohen and Grossberg (1986, 1987).
7. Page 1994 (1.12.468) uses a masking-type F2 field in SONNET 1 for melodic phrases. The paper says the combined masking-field and ART network had reset problems and combinatorial explosion (p. 8), and that SONNET 1 avoids many of those reset problems.
8. Grossberg, Boardman and Cohen 1997 (1.12.311) gives ARTPHONE, a list chunk level joined to an item working memory by habituative transmitter gates (p. 11) and an automatic gain control (pp. 10 to 11). The authors claim mismatch reset sets the cluster boundary and habituative collapse sets the geminate boundary. On PDF p. 15 the 150 ms gap is attributed to the suprathreshold phase of the category node response.
9. Grossberg and Myers 1999 (1.12.389 and 1.12.460, one work recorded twice) gives ARTWORD, a resonant loop between an item working memory and a multiple-scale masking field of list chunks. Habituative transmitter gates end each resonance (p. 16 in 1.12.389; p. 4 in 1.12.460). Resonant transfer across silences is at p. 33 in 1.12.389 and p. 20 in 1.12.460. An eight-parameter fit to the Repp et al. 1978 data gives 91 percent of variance (p. 42 in 1.12.389).
10. Grossberg 2003 (1.12.356) reviews the speech line from ARTPHONE to ARTWORD and adds no model.
11. Grossberg and Pearson 2006 (1.12.398 and 1.12.455, one work recorded twice) gives LIST PARSE in laminar form. Layer 4 and layer 6 hold the order gradient, a layer 2/3 list-chunk masking field feeds expectations back (pp. 41 to 43 in 1.12.398; p. 82 in 1.12.455 for eq. 5), and a volitional GO signal gates output (pp. 38, 45 to 52 in 1.12.398; pp. 37 to 38 in 1.12.455). Grossberg (1.12.414), an invited 2006 chapter, places LIST PARSE in the same laminar design: event lists are stored and chunked in the granular layers of ventrolateral prefrontal cortex, as a laminar form of item-and-order working memory. The chapter gives its serial and free recall results (bowing, error types, list length) in words only (p. 18) and prints no equations.
12. Grossberg 2007 (1.12.344) summarizes LAMINART and presents LIST PARSE as a specialization of the same laminar design. It adds no simulation.
13. Gnadt and Grossberg 2008 (1.12.328) uses visual and motor working memories with list chunking to store routes in the SOVEREIGN animat (p. 8). The text reports no quantitative fit. Gnadt and Grossberg (1.12.400), the 2007 technical report on this system, describes the same model in full: a modified masking field whose F1 inputs are scaled by size and whose F2 list chunks suppress sub-sequences of a longer plan (pp. 45, 86 to 87, eqs. 48 to 53). Its appendix prints those equations with their parameters, but no integration step (p. 73).
14. Grossberg and Pearson 2008 (1.12.454) is the 2008 LIST PARSE record. It uses one parameter set per species to simulate human serial and free recall and monkey copying, and it attributes the difference between recall tasks to rehearsal and selection strategy (Section 8, PDF p. 76).
15. Grossberg and Kazerounian 2011 (1.12.302) gives cARTWORD, a two-area laminar model with a list-chunk gate G^(L) (p. 13), which the paper ties to basal ganglia gating of working memory. It restores a noise-replaced item when a later disambiguating item arrives (Fig. 6, p. 11).
16. Silver et al. 2011 (1.12.404) gives lisTELOS, whose item-order-rank working memory holds conjunctions of position and ordinal rank in a primacy gradient (p. 39). The authors state that it is the first to use rank information quantitatively to simulate rank-order coding in spatial working memory (p. 4).
17. Grossberg 2013 (1.12.373) is a review of ART that places the masking field over item-and-order working memory among its mechanisms (p. 37).
18. Kazerounian and Grossberg 2014 (1.12.330) makes the filter from working memory to the masking field learn in real time, either unsupervised or with an ART-style reset that the paper leaves algorithmic. Chunk-length selectivity holds for four to nine items, with 64 chunks for four items (p. 8) up to 3609 for nine (selectivity runs, Section 7.1, pp. 13 to 15). Five items with sequences up to length four need 205 list chunk cells (counting formula, p. 8), and the unsupervised run cycles those 205 sequences (p. 16).
19. Grossberg and Kazerounian 2016 (1.12.316) replies to Magnuson 2015 (1.89.38). It sets out item-and-order and item-order-rank working memories, list chunks and the ART Matching Rule, and recreates two of Magnuson's TRACE figures (Magnuson's Figs. 4 and 12) as its own Figs. 9 and 10, pp. 17 to 18. It prints no numbered or displayed equations.
20. Grossberg 2018 (1.12.379) assembles a predictive ART architecture (pART) for prefrontal cortex from CogEM, LIST PARSE, item-and-order working memory and masking fields (pp. 2 to 3). Grossberg 2021 (1.12.305) restates the same prefrontal claims as a book chapter.
21. Grossberg 2019 (1.12.341), Grossberg 2021 (1.12.378, 1.12.394), Grossberg 2022 (1.12.403) and Grossberg 2023 (1.12.313) apply the masking field and list chunks to a roadmap for SOVEREIGN2, a survey of audition and speech, a music model, and a model of children's language. Of these, 1.12.394 prints some model equations (VITE and an algebraic working memory) but leaves several constants unvalued; 1.12.313 prints only unnumbered formulas (the G-wave formulas of Figure 4, p. 8) and symbolic definitions on p. 17; 1.12.341 prints three inline symbolic relations and no model equation beyond them; the others print none. Grossberg 2021 (1.12.301) is a review of the canonical laminar circuit behind FACADE, 3D LAMINART, cARTWORD, LIST PARSE and Masking Fields; it prints no numbered equations.
22. Grossberg 2025 (1.12.321) proposes ChatSOME, an architecture assembled from published Grossberg-school models that would learn sentences bound to scenes and emotions. Sentences are stored as list chunks in item-order-rank working memory, read out by a primacy gradient and a rehearsal wave or GO signal, with the IOR version handling repeated items (list chunks at p. 5, Figure 2). The paper prints no numbered model equations and no parameter values, and it reports no implementation of the combined architecture.

Within the family, the masking field goes from a verbal statement (1984) to a fixed-parameter shunting field with growth rules (1986), to a learned field (1987, and again in 2014), to a component in laminar and cognitive architectures (2006 onward). The speech line runs in parallel from 1997 to 2011, and the list-chunk work of Page 1994 is a separate line that uses the same kind of field.

## Mechanisms and where each is defined

| Mechanism | First defined (tumbler, page) | Later uses in the family |
| --- | --- | --- |
| Unitization and the word length effect | Grossberg 1984 (1.12.297, p. 4) | Grossberg and Stone 1986 (1.12.335); Grossberg 1987 (1.89.18, p. 6) |
| Masking field of list chunks | Grossberg 1984 named it (1.12.297, p. 4); Cohen and Grossberg 1986 gave the shunting form (1.12.303, pp. 14 to 15) | Cohen and Grossberg 1987 (1.12.322); Kazerounian and Grossberg 2014 (1.12.330); ARTWORD (1.12.389, p. 10); Grossberg 1988 (1.12.367, printed p. 28) |
| LTM Invariance Principle | Grossberg 1984 (1.12.297, p. 16) | Cohen and Grossberg 1986 (1.12.303, p. 5); Grossberg 1987 (1.12.399, pp. 72 to 77); Grossberg 2007 (1.12.344, p. 25) |
| Sequence Masking Principle | Grossberg 1984 (1.12.297, p. 19) | Cohen and Grossberg 1986 (1.12.303, p. 7); Grossberg 1987 (1.12.399, pp. 80 to 90, self-similar masking field) |
| Self-similar growth and conservation of synaptic sites | Cohen and Grossberg 1986 (1.12.303, p. 8) | Cohen and Grossberg 1987 (1.12.322, pp. 23 to 24) |
| Non-Hebbian LTM law and sigmoid sampling signal | Cohen and Grossberg 1987 (1.12.322, pp. 12, 24) | Kazerounian and Grossberg 2014 (1.12.330) for the learned filter |
| Adaptive sharpening | Cohen and Grossberg 1987 (1.12.322, p. 11) | Claimed at p. 14 of the same paper |
| Quenching threshold | Grossberg 1987 (1.12.399, pp. 43 to 48) | Grossberg and Stone 1986 (1.12.335, p. 12) |
| Rehearsal wave and output gate | Cohen and Grossberg 1986 (1.12.303, p. 6) | Grossberg and Pearson 2006 (1.12.398, pp. 45 to 52); Grossberg 2018 (1.12.379), where its dynamics are not printed |
| ART match and reset, vigilance | Grossberg 1987 (1.89.18, p. 7) | Grossberg 1987 (1.12.399, p. 56 to 58, orienting subsystem); Grossberg, Boardman and Cohen 1997 (1.12.311, p. 17) |
| 2/3 Rule | Grossberg and Stone 1986 (1.12.335, p. 11) | Grossberg 1987 (1.89.18, p. 12) |
| ART Matching Rule | Grossberg 2013 (1.12.373, p. 6) | Grossberg 2003 (1.12.356, p. 4); Grossberg 2007 (1.12.344, names it among its mechanisms; the 6-to-4 path is on p. 7) |
| Habituative transmitter gates | Grossberg, Boardman and Cohen 1997 (1.12.311, p. 11) | Grossberg and Myers 1999 (1.12.389, p. 62; 1.12.460, p. 56) |
| Resonant transfer and competitive teaming | Grossberg and Myers 1999 (1.12.389, pp. 33, 38) | Grossberg and Myers 1999 (1.12.460, p. 21) |
| Item-order-rank coding | Silver et al. 2011 (1.12.404, section 2.2, pp. 7 to 9; rank-sensitive spatial WM, p. 39) | Grossberg 2018 (1.12.379); Grossberg 2022 (1.12.403, p. 16) |
| Volitional GO and gain | Grossberg and Pearson 2006 (1.12.398, pp. 38, 45 to 52) | Grossberg and Pearson 2008 (1.12.454) |
| VITE trajectory generator | Defined outside the family (Bullock and Grossberg 1988, cited) | Grossberg and Pearson 2006 (1.12.398, pp. 48 to 49); Grossberg and Pearson 2006 (1.12.455, p. 85) |

## Port state

The verdict and blockers are taken from each paper's record (the JSON files in records/), and the rows follow year order.

| Paper | Verdict | What blocks a port | Where the missing pieces are |
| --- | --- | --- | --- |
| Grossberg 1984 (1.12.297) | not-a-model | No displayed equations, no constants, no integration method; masking-field connection signs and kernels are not in formula form | Masking-field equations in Grossberg 1978a and Grossberg 1984 |
| Cohen and Grossberg 1986 (1.12.303) | partly | Integrator and step not stated; F2 population count per set J not given; contact probability p has no value; seed, realizations and convergence test absent; Figs. 14 and 15 panel labels do not match text maxima | A chosen integrator, realization and seed; a population count consistent with eq. 19 |
| Grossberg and Stone 1986 (1.12.335) | no | Cooperative-competitive, contrast, masking and template stages given in words only; alpha, lambda, d and quenching threshold unprinted; macrocircuit weights absent; eq. 3 a bare sum | Masking-field interaction in Grossberg 1978a and Cohen and Grossberg (in press); match properties in Carpenter and Grossberg 1985; values for lambda and d |
| Cohen and Grossberg 1987 (1.12.322) | partly | A25 overlap printed as a union in the numerator but as an intersection in A21 and the denominator; integration step absent, and the singular approximation is the only scheme stated; Stage 1 and Stage 2 equations absent; dual-transmitter solution in prose only; alpha of the Weber-law variant unvalued | Integrator and step checked against the figures; sample or seeded draws for p and r; Stage 1 and 2 equations if the three-stage design is wanted |
| Grossberg 1987 (1.12.399) | partly | Named constants (A, B, C, D, E, gamma, epsilon, lambda, p, a, b, n, appendix coefficients) have no general values; h has no closed form; match, reset and orienting gain in words; masking coefficients have growth constraints and qualitative list-length, hierarchy and selectivity constraints, with no form; no integrator; signal function must be chosen | Carpenter and Grossberg 1986a, b (match and reset); Cohen and Grossberg 1986a, b (growth rules, coefficients); Grossberg 1978e; Grossberg 1985 |
| Grossberg 1987 (1.89.18) | partly | F1 and F2 circuit equations absent (circuit only in Figs. 1, 3, 4, 5); vigilance match and reset absent; g, g_1, g_omega, A, epsilon and the forms of f and g absent; Fig. 6 letter vectors and F2 count not printed; no integrator or learning rates | Carpenter and Grossberg 1987b for match and reset; the wiring from the figures; constants from a source the paper does not name |
| Grossberg 1988 (1.12.367) | partly | ART 1 circuit equations absent (cited to Carpenter and Grossberg 1987a); masking-field parameter values unprinted, and the family K and the set size |J| are not chosen by the paper; eq. 53 asymmetric weight not tied to the F1 to F2 traces; the signal function is a class (eq. 107), not one function | Carpenter and Grossberg 1987a (ART 1); Cohen and Grossberg 1986, 1987 (masking-field values and family); Grossberg and Kuperstein 1986 (muscle plant, Figure 12) |
| Page 1994 (1.12.468) | partly | Vigilance rho (eqs. 17, 18) and K16 (eq. 26) unvalued; learning modulator r_ji undefined; chunking window t_c unvalued; initial D_i and integration method absent; role of q = 2 unstated | Beat-tracking mechanism in Page 1993; feedback stability constraints and repeated-item scheme in Nigrin 1990 and 1992 |
| Grossberg, Boardman and Cohen 1997 (1.12.311) | partly | Input threshold epsilon (eq. 10) and pulse amplitude unvalued; step 0.1 has no unit; item threshold is gamma in the formula and alpha in the text; eq. 12 numerator is a norm ratio where the text says normalized dot product; eq. 15 minimum 1/2 printed, 1/sqrt(2) from the formula | Values chosen for epsilon and amplitude; check of output against Figs. 7 and 8 |
| Grossberg and Myers 1999 (1.12.389) | partly | theta_1 to theta_8 not printed, so Figs. 15 to 17 need refitting; Section 6 pulse magnitude unprinted (about 0.05 from plots); eta for Sections 6.3, 6.4 and 7 inferred; Runge-Kutta step and tolerance absent; chunk 2 labelled CHIP in Appendix B but GREAT elsewhere; two forms of the chunk inhibition rule | PHONET (Boardman et al. 1999) for inputs beyond the fixed pulses; Repp et al. 1978 data for the refit |
| Grossberg and Myers 1999 (1.12.460) | partly | Integration step not printed; theta_1 to theta_8 not printed; input magnitudes absent; item index conflict with eqs. A6 to A8; Fig. 11A text and figure disagree; Fig. 17 is not on PDF pages 48 or 49, where the text cites it; mismatch reset in words only | PHONET; ARTPHONE single-item equations; Repp et al. 1978 data |
| Grossberg 2003 (1.12.356) | not-a-model | Review; no numbered equations, parameter values or simulation protocols; data graphical or in text | ARTPHONE, ARTWORD, PHONET, SPINET (Cohen, Grossberg and Wyse 1995) and masking fields (Cohen and Grossberg 1986, 1987) |
| Grossberg and Pearson 2006 (1.12.398) | partly | Human b is 0.7 (eq. 3) or 0.2 (Table 3); monkey b is 2.3 or 2; three noise values; chunk sizes J and K and Fig. 12 subsets unprinted; Section 6 qualitative; C_m and leak unvalued; step not stated | A guessed step; a chosen b and noise; J, K for Fig. 12; the Supplementary Material; the eye-movement system behind the monkey pulses |
| Grossberg and Pearson 2006 (1.12.455) | partly | C_m and leak conductance unvalued; step and initial conditions unprinted; J and K beyond the six Fig. 12 sets unprinted; monkey b 2.3 or 2; noise standard deviation or variance; recall cue timing differs between PDF pp. 49 and 80; IFR rehearsal likelihood only in a plot | A phonological reconstruction stage (Page and Norris 1998; Henson 1998b); the cognitive-to-motor association; the layer 5 relay; the source of the monkey E_k pulse |
| Grossberg 2006 (1.12.414) | not-a-model | Review; no equations, parameter values or numerical method; no weight kernels or habituation law; threshold functions missing; LIST PARSE, ARTSCAN, SMART and LAMINART equations not given | Grossberg and Pearson 2005, 2006 (LIST PARSE); Fazl, Grossberg and Mingolla 2005, 2006 (ARTSCAN); Grossberg and Versace 2005, 2006 (SMART); Grossberg 1999a and Raizada and Grossberg 2003 (LAMINART) |
| Grossberg 2007 (1.12.344) | not-a-model | Review; no equations or parameter values; no kernels, weights or time constants; no numerical method; no layer assignments for the ARTSCAN shroud | Grossberg 1999a and Raizada and Grossberg 2001, 2003 (LAMINART); Fazl et al. 2005 to 2007 (ARTSCAN); Grossberg and Pearson 2005, 2006 (LIST PARSE); Grossberg and Raizada 2000 (Figs. 3 to 5) |
| Gnadt and Grossberg 2007 (1.12.400) | partly | Membrane constants C_m and gamma_leak (eqs. 1 to 4), epsilon in eq. 113 and A_2 in eq. 120 unprinted; drive and reward magnitudes (eq. 67) and Phi (eq. 98) unvalued; integration step not printed; the motor plant, the A7 map and the view-invariant category learning given in words | Predecessor models for the values (LAMINART, FORMOTION, Fuzzy ART, STORE, CogEM); Gaudiano and Grossberg 1991 and Pribe et al. 1997 (ERG); a choice of vector-to-map transform (DODOG or other) |
| Gnadt and Grossberg 2008 (1.12.328) | not-a-model | No numbered equations on the 27 pages viewed; learning rates, thresholds and time step absent; GO and ERG gate forms and the chunk-learning rule not printed | LAMINART and FORMOTION (Raizada and Grossberg 2003; Berzhanskaya et al. 2007; Cao and Grossberg 2005); Fuzzy ART (Carpenter et al. 1991, 1992); STORE and masking-field equations (Bradski et al. 1994; Cohen and Grossberg 1986, 1987); gated dipole and CogEM (Grossberg 1980, 1984a) |
| Grossberg and Pearson 2008 (1.12.454) | partly | Human b (0.7 against 0.2), monkey b, the three noise values, the missing integration step and the rehearsal values in Table 3 remain unsettled | The parameter choices, which the record leaves unsettled |
| Grossberg and Kazerounian 2011 (1.12.302) | partly | Integration method, step and initial state unprinted; time-unit mapping absent; input pulse height about 0.1, read only from figures; noise sequence and seed absent; eq. 14 index and eq. 17 self-excitation form printed two ways | An integrator and time unit chosen by the port; a choice for the eq. 14 index and eq. 17 form |
| Silver et al. 2011 (1.12.404) | partly | Integration step absent; index conflicts in eqs. 5, 12, 24, 27 and 39; eq. 8 prints +0.2 P^Y where the text says decay and (P^I)^2 where the text says (P^X)^2; eq. 43 active below 0.3 against p. 51 prose; counting-cell reset rule absent; stimulation-site values unassigned | TELOS basal ganglia implementation details (Brown, Bullock and Grossberg 2004) |
| Grossberg 2013 (1.12.373) | no | No named model has full equations printed; no integrator; constants A, B, D, G, H, K, L, M and rho unvalued; signal functions unspecified; connection strengths given only as signs; spectral-timing rates absent | Raizada and Grossberg 2001; Brown et al. 2004; Grossberg and Pearson 2008; Grossberg and Kazerounian 2011 |
| Kazerounian and Grossberg 2014 (1.12.330) | partly | Constants E, F, L and H of eq. 6 unvalued, so eq. 6 is incomplete as printed; integration method and step absent; input gain 0.01 in eq. 2 and 0.1 in text p. 10; J = 1 undefined in the p_|J| formula | Values or a fitting procedure for E, F, L, H; an integrator; a dynamic reset (the paper gives only an algorithmic one) |
| Grossberg and Kazerounian 2016 (1.12.316) | not-a-model | cARTWORD given only as a macrocircuit (Fig. 1b); masking-field growth law in words (p. 13); TRACE constants unprinted; no integration method | cARTWORD equations (Grossberg and Kazerounian 2011); masking field (Kazerounian and Grossberg 2014); LIST PARSE (Grossberg and Pearson 2008); lisTELOS (Silver et al. 2011) |
| Grossberg 2018 (1.12.379) | not-a-model | No equation on pp. 1 to 50; no rate constant, weight, threshold or step; learning laws for hemidiscs, masking-field growth, rehearsal wave, SNr gate and TELOS saccades missing | Grossberg, Bullock and Dranias 2008 and Dranias et al. 2008 (CogEM, MOTIVATOR); Brown et al. 1999 (reward filter); Grossberg and Schmajuk 1987 (READ); Silver et al. 2011 and Brown et al. 2004 (lisTELOS, TELOS) |
| Grossberg 2019 (1.12.341) | not-a-model | No equations for named models; no numerical method or initial condition; the GO signal G and vigilance gain rho appear without values | Bullock and Grossberg 1988; Gaudiano and Grossberg 1991, 1992 (not in the collection); Carpenter et al. 1991, 1992; Franklin and Grossberg 2017; Grossberg and Pilly 2014 |
| Grossberg 2021 (1.12.301) | not-a-model | Circuit claims verbal and schematic; kernels, time constants, layer 5-to-6 selectivity rule and self-similar growth constants absent | Growth law in Cohen and Grossberg 1986, 1987 and Grossberg 1987 (1.12.399) |
| Grossberg 2021 (1.12.305) | not-a-model | No equations or numerical values; the sign and kernel of most connections are absent from the text, and the arrows of Figure 14.2 are not indexed in the text | CogEM and MOTIVATOR (Grossberg, Bullock and Dranias 2008; Dranias et al. 2008); nSTART (Franklin and Grossberg 2017); ARTSCENE (Grossberg and Huang 2009; catalog 1.12.329, whose record dates it 2008 (acceptance March 2008) against a catalog year of 2009; Huang and Grossberg 2010, not in the collection by title) |
| Grossberg 2021 (1.12.378) | not-a-model | No numbered equation and no model equation on 49 pages; the two unnumbered formulas in Figure 1.7 (p. 11) are not model equations; no parameter values | Memory equations in Grossberg 1967 to 1968 and in Chapter 2 of the same book; the 1967 to 1968 papers are not in the collection by title |
| Grossberg 2021 (1.12.394) | partly | Specifies no single model; values of w, u_1, u_i, phi, u_inf and M unprinted; theta_k has boundary conditions only (theta_1 = 1, theta_k falling to 0); rehearsal and self-inhibition constants never written | Parameters of LIST PARSE, masking field, PHONET, ARTPHONE, ARTWORD, cARTWORD, lisTELOS in the cited articles |
| Grossberg 2022 (1.12.403) | not-a-model | Shunting membrane equations cited, not written; learned-weight laws, masking-field growth rule, strip-map kernels, SpaN signal functions given without values, polyvalent gating rule unprinted; no step size | Grossberg 1973, 1978a; Cohen and Grossberg 1986, 1987; Grossberg and Pearson 2008; Ames and Grossberg 2008; Grossberg and Repin 2003; Fiala et al. 1996; Bullock and Grossberg 1988 |
| Grossberg 2023 (1.12.313) | no | No adaptive weight form or learning law; activation equations for What and Where categories and the Map Field absent; GO and rehearsal dynamics not printed; unit counts absent | Chang, Grossberg and Cao 2014 (not in the collection by title); Fazl et al. 2009; Franklin and Grossberg 2017; Dranias et al. 2008; Carpenter et al. 1992; Hong and Grossberg 2004; Grossberg and Hong 2006 |
| Grossberg 2025 (1.12.321) | no | A review with no numbered model equations, no parameter values and no new simulations; the connection signs and kernels of the ChatSOME stages are not stated; the article-learning and noun-verb accounts are verbal | Grossberg 2023 (the short-utterance model ChatSOME extends); Grossberg and Huang 2009 and Huang and Grossberg 2010 (ARTSCENE, ARTSCENE Search); Silver et al. 2011 (item-order-rank working memory) |

## What the family leans on

The works below are the ones the family's papers most often name as the source of an equation or a value. Collection status comes from a match of title and year against the collection's catalog. "Title match" means the collection holds a paper with that title and year; the catalog does not show that this paper is the work cited.

| Work | What the family takes from it | In the collection |
| --- | --- | --- |
| Grossberg 1978a, 1978b | LTM invariance, item-and-order working memory, masking-field equations | No. 1.12.326 (1978) has a different title |
| Grossberg 1978e (theory of human memory) | Detail for the equations of 1.12.399 | Not found in the title list |
| Grossberg 1969, 1973 | Equations cited by 1.12.399 and 1.12.335 | Not found in the title list |
| Cohen and Grossberg 1986, 1987 | Masking-field growth rules, coefficients, simulations | Yes, 1.12.303 and 1.12.322 |
| Cohen and Grossberg 1983 | Absolute stability, cited by the masking-field line | Yes, 1.12.272 |
| Carpenter and Grossberg 1985 | Choice and matching properties (1.12.335) | Not in the title list |
| Carpenter and Grossberg 1986a, b | Match and reset equations (1.12.399) | Not in the title list |
| Carpenter and Grossberg 1987 | ART matching rule | Title match, 1.89.21 (ART 1) and 1.89.25 (ART 2) |
| Carpenter et al. 1991, 1992 | Fuzzy ART and Fuzzy ARTMAP | Yes, 1.12.275 and 1.12.254 |
| Bradski et al. 1994 | STORE working memory | Yes, 1.12.271 |
| Gaudiano and Grossberg 1991 | VAM and the nonmonotonic habituation term | No |
| Bullock and Grossberg 1988 | VITE | Title match, 1.12.363; 1.89.1 looks like the same paper |
| Grossberg 1976a, 1976b | Used by 1.12.335 and 1.12.399 | Yes, 1.12.278 and 1.12.286 |
| Grossberg 1980 | Cognitive code | Title match, 1.12.380 (How does a brain build a cognitive code?, 1980) |
| Kazerounian and Grossberg 2014 | Learned masking-field filter | Yes, 1.12.330 |
| Grossberg and Pearson 2008 | LIST PARSE equations | Yes, 1.12.454 |
| Silver et al. 2011 | lisTELOS and item-order-rank coding | Yes, 1.12.404 |
| Grossberg and Kazerounian 2011 | cARTWORD equations | Yes, 1.12.302 |
| Grossberg and Myers (ARTWORD) | ARTWORD equations | Yes, 1.12.389 and 1.12.460 |
| Grossberg, Boardman and Cohen 1997 | ARTPHONE single-item equations | Yes, 1.12.311 |
| Boardman et al. 1999 | PHONET acoustic-phonetic mapping | Yes, 1.12.585 |
| Raizada and Grossberg 2001 | LAMINART | Yes, 1.12.354 (2001); 1.12.456 has the same title with year 2000 |
| Brown, Bullock and Grossberg 1999 | Reward filter | Yes, 1.12.412 |
| Brown et al. 2004 | TELOS | Title match, 1.12.388 (preprint form, printed 2003; Brown, Bullock and Grossberg, on planned and reactive saccades) |
| Dranias et al. 2008 | MOTIVATOR | Yes, 1.12.395 (dated 2007) |
| Franklin and Grossberg 2017 | nSTART | Yes, 1.12.381 |
| Grossberg and Schmajuk 1987 | READ | Title match, 1.12.369 |
| Grossberg and Pilly 2014 | GridPlaceMap | No. 1.12.357 is Pilly and Grossberg 2012 |
| Huang and Grossberg 2010 | ARTSCENE Search | No |
| Chang, Grossberg and Cao 2014 | ARTSCAN Search | No |
| Fazl et al. 2009 | ARTSCAN | Yes, 1.12.392 (dated 2008) |
| Ames and Grossberg 2008 | NormNet | Yes, 1.12.372 |
| Henson et al. 1996; Tan and Ward 2000; Repp et al. 1978 | Henson 1996 data in 1.12.398 and 1.12.455; Repp 1978 data in 1.12.389 and 1.12.460; Tan and Ward 2000 data in 1.12.455 and 1.12.454 | Not found in the title list |
| Averbeck et al. 2002 | Monkey copying data | Title match, 1.89.4 (PNAS 2002, serial movements in prefrontal cortex) |
| Magnuson 2015 | Target of the 2016 reply | Yes, 1.89.38 |

The works most often needed for equations are Cohen and Grossberg 1986 and 1987, Grossberg and Pearson 2008, Kazerounian and Grossberg 2014 and Silver et al. 2011, and all five are in the collection. The works that are not in the collection are the Grossberg 1978 papers, Gaudiano and Grossberg 1991, and the 2010 to 2014 papers on ARTSCENE Search, ARTSCAN Search and GridPlaceMap. Equations that depend on these works cannot be taken from the collection.

## Corrections and disagreements

Papers correct earlier work in these places. Grossberg 1984 (1.12.297) argues against McClelland and Rumelhart 1981, Rumelhart and McClelland 1982, and the Schneider and Shiffrin 1977 and Shiffrin and Schneider 1977 pair. Grossberg and Stone 1986 (1.12.335) corrects Mandler 1980 and compares Mandler et al. 1982; Section 14 places the failure of the Mandler model at limit properties 12 to 15. Grossberg, Boardman and Cohen 1997 (1.12.311) corrects Boardman, Cohen and Grossberg 1993. Grossberg and Kazerounian 2016 (1.12.316) and Kazerounian and Grossberg 2014 (1.12.330) argue against TRACE, and Grossberg and Myers 1999 (1.12.389, p. 46) says TRACE's hand-coded silence feature acts as a fixed competitor.

The papers disagree with each other or with themselves in these places.

- The two LIST PARSE records of 2006 describe the fitting in different terms. Grossberg and Pearson 2006 (1.12.398) says three free parameters were fitted to one task (PDF 40). Grossberg and Pearson 2006 (1.12.455) says the human parameters were fitted by grid search to Henson et al. (1996), and that the list-length and delay data were simulated with the same parameters, not fitted (PDF 54). The 2008 record (1.12.454) has the port verdict partly, and its parameter list is unsettled.
- Grossberg 2021 (1.12.305) attributes the 2017 desirability result to MOTIVATOR in 2008 on p. 4 and to CogEM on p. 6. The text does not reconcile the two.
- Grossberg and Kazerounian 2016 (1.12.316) states a 0.1 maximum for the Fig. 10 trace. The noise-replaced /S/ trace on page 18 reads near 0.12 in the figure, above that maximum; the figure reading is approximate.
- Kazerounian and Grossberg 2014 (1.12.330) gives input gain 0.01 in eq. 2 and 0.1 in the text on p. 10.
- Grossberg 1987 (1.12.399) gives sampled weight with no exponent in eq. 18 (p. 21) and with exponent -1 in eq. 20 (p. 26). The chapter does not say which it uses.
- Cohen and Grossberg 1987 (1.12.322) prints the overlap term as a union in the numerator on p. 24, while A21 and the denominator use an intersection.
- The two records of Grossberg and Myers 1999 (1.12.389 and 1.12.460) differ in Appendix B. The first labels chunk 2 CHIP where the weights and figures make it GREAT. The second numbers the items differently: Appendix B makes item 4 /t/, while Section 7 says items 5 to 7 follow eqs. A6 to A8, which define /t/, /tʃ/ and /ʃ/. Both give the chunk inhibition rule in two forms, |K|(|K intersect J|+1) and |K|(|K intersect J|).
- Grossberg and Myers 1999 (1.12.389) takes the Repp 1978 data as the source. Its Section 7 heading reads Repp et al. (1988) in the print, while the body and references give 1978. 1.12.460 gives 1978 in the same heading.
- Grossberg and Pearson 2006 (1.12.398) gives the monkey b as 2.3 in eq. 3 and 2 in Section 5.11. The Table 3 value for human b is 0.2 against 0.7 in eq. 3.
- The 2008 record (1.12.454) carries the title of 1.12.398 and 1.12.455. The 1.12.398 date is itself unsettled: the text dates it 2006 from the submission date, while the catalog and report number TR-08-002 suggest 2008.
- Catalog years differ from printed years. Grossberg and Myers (1.12.389) prints 1999 and the catalog gives 2000. Grossberg and Kazerounian 2016 (1.12.316) cites the same paper as 2000.
- Grossberg 1984 (1.12.297) has a catalog year of 1991, while the printed year on PDF page 1 is 1984. The record uses 1984.
- The catalog metadata for Grossberg 1987 (1.89.18) is wrong. The author field reads a user name and the year reads 2003; page 1 gives Stephen Grossberg, 1987.

## Open points

- Integration step is unprinted in most records: 1.12.303, 1.12.335, 1.12.322, 1.12.399, 1.89.18, 1.12.468, 1.12.389, 1.12.460, 1.12.398, 1.12.455, 1.12.454, 1.12.404, 1.12.344, 1.12.328, 1.12.302, 1.12.373, 1.12.330, 1.12.316, 1.12.379 and 1.12.341. Six of these name a solver (second- or fourth-order Runge-Kutta, or MATLAB ODE solution) and still give no step: 1.12.389, 1.12.460, 1.12.398, 1.12.455, 1.12.454 and 1.12.404. Initial states are also unprinted in most records.
- Noise values for the LIST PARSE records have three versions (variance .015, standard deviation .015, variance .23). Monkey b has two values in each LIST PARSE record.
- The form of the sum in Grossberg and Stone 1986 (1.12.335) eq. 3 is open: the page shows a sum over k of z_kj with no left-hand side.
- The eq. 14 form in cARTWORD (1.12.302) is unsettled. Eq. 14 has dZ^(I,Y)/dt on the left and Z^(I,X) on the right.
- Whether Cohen and Grossberg's masking-field simulations reproduce Grossberg 1987's figures is not checked.
- Whether the random connection realization of Cohen and Grossberg 1986 is reused across Figs. 14 to 16 is not established.
- Figure 6 values in Grossberg and Stone 1986 (1.12.335) are read from the page image and are approximate.
- The family cites Grossberg's 1978a and 1978b papers for several claims. The collection holds one 1978 Grossberg chapter, "Communication, memory, and development" (1.12.326), and no other 1978 Grossberg paper.
- Silver et al. 2011 (1.12.404) relies on the TELOS basis of Brown et al. 2004. That work is held as 1.12.388, a preprint printed 2003 under the same title.
- Grossberg 2007 (1.12.344) prints no publication year in its text; the catalog gives 2007.

## Bearing on lamina

The family touches these packages in lamina. The mapping is from the papers' equations and the open points listed above, not from lamina's code.

- kg14: the masking field of list chunks is the KG14 chunk field. Kazerounian and Grossberg 2014 (1.12.330, pp. 13 and 15) reports the list-chunk counts 205 (p. 13) and 3609 (p. 15) in its selectivity discussion. Its constants E, F, L and H are the open part.
- listparse: LIST PARSE (Grossberg and Pearson 2006 and 2008, 1.12.398, 1.12.455, 1.12.454) is the nearest published circuit. The open values are the membrane constants C_m and gamma_leak, the integration step, and the J and K chunk sizes for the Fig. 12 runs.
- cartword: cARTWORD (Grossberg and Kazerounian 2011, 1.12.302) is the source for the cartword package. Its integration step, time-unit mapping and input pulse height are open, and the 2016 reply (1.12.316) restates the cARTWORD macrocircuit and adds no new circuit beyond the three-level repeated-word hierarchy of its Fig. 8.
- match: the ART match and reset equation is not printed in 1.89.18. Its printed vigilance values are rho = .5 and rho = .8, in the Figure 6 caption (PDF p. 13). The vigilance rho is unvalued in 1.12.468, whose footnote gives the other constants.
- learning: the learned filter of Kazerounian and Grossberg 2014 (1.12.330) is the real-time learning rule for this family. The non-Hebbian LTM law with a sigmoid sampling signal (1.12.322, pp. 12, 24) and the outstar factorization of 1.12.399 (pp. 19 to 21) are the other learning forms here.
- pathway: habituative transmitter gates (1.12.311, pp. 10 to 11; 1.12.389, PDF p. 62) and resonant transfer (1.12.389, p. 33) are pathway terms. 1.12.311 (p. 11) attributes the habituative law to Grossberg (1968, 1969). Its higher-order inactivation term was first simulated by Gaudiano and Grossberg (1991), which is not in the collection.
- kernel: the shunting on-center off-surround network and the quenching threshold of 1.12.399 (pp. 43 to 46) are kernel-level content. The signal-function choice that the chapter leaves open is a kernel question.
- layer: the laminar layer 4 and layer 6 loop, and the layer 2/3 chunk field, come from 1.12.398 (pp. 38 to 43) and 1.12.344 (p. 7). 1.12.301 gives the canonical six-layer circuit in words.
- laminart: 1.12.344 (p. 7) describes the layer 6 to 4 on-center off-surround path. Its list of shared mechanisms names that folded feedback and the ART matching rule together. The chapter says the layer 6-to-4 path satisfies the predicted properties of ART matching (p. 14) and assures that the matching rule holds at every position along a grouping (p. 17). 1.12.344 gives no LAMINART equations. It cites Raizada and Grossberg (2001, 2003) for the model.
- lightness and fillingin: no paper in this family treats the lightness front end. 1.12.344 names surface filling-in from a top-down spotlight (p. 16) and cites FACADE (Grossberg 1994, 1997; Kelly and Grossberg 2000; p. 21), but gives no filling-in equations.

## Papers in the family, by year

1984: Grossberg (1.12.297)
1986: Cohen and Grossberg (1.12.303); Grossberg and Stone (1.12.335)
1987: Cohen and Grossberg (1.12.322); Grossberg (1.12.399); Grossberg (1.89.18)
1988: Grossberg (1.12.367)
1994: Page (1.12.468)
1997: Grossberg, Boardman and Cohen (1.12.311)
1999: Grossberg and Myers (1.12.389); Grossberg and Myers (1.12.460)
2003: Grossberg (1.12.356)
2006: Grossberg and Pearson (1.12.398); Grossberg and Pearson (1.12.455); Grossberg (1.12.414)
2007: Grossberg (1.12.344); Gnadt and Grossberg (1.12.400)
2008: Gnadt and Grossberg (1.12.328); Grossberg and Pearson (1.12.454)
2011: Grossberg and Kazerounian (1.12.302); Silver et al. (1.12.404)
2013: Grossberg (1.12.373)
2014: Kazerounian and Grossberg (1.12.330)
2016: Grossberg and Kazerounian (1.12.316)
2018: Grossberg (1.12.379)
2019: Grossberg (1.12.341)
2021: Grossberg (1.12.301); Grossberg (1.12.305); Grossberg (1.12.378); Grossberg (1.12.394)
2022: Grossberg (1.12.403)
2023: Grossberg (1.12.313)
2025: Grossberg (1.12.321)
