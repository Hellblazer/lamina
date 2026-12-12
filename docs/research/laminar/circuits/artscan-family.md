Status: equations printed in T3 for ARTSCAN (Fazl et al.), dARTSCAN (Foley et al.) and pARTSCAN (Cao et al.); not checked for the Grossberg 2021 review. lamina: not built. None of the three is laminar in the sense of cortical layers 6, 4, 2/3 and 5; their model stages are named maps and shrouds.

## Papers and tumblers

Fazl, Grossberg and Mingolla, "View-Invariant Object Category Learning, Recognition, and Search: How Spatial and Object Attention are Coordinated Using Surface-Based Attentional Shrouds", Cognitive Psychology, doi [10.1016/j.cogpsych.2008.05.001](https://doi.org/10.1016/j.cogpsych.2008.05.001). The catalog's bib_year is 2008 and the [survey](../README.md) writes 2009. T3 does not settle the issue year, so the citation needs the printed article. Indexed in knowledge__art-papers, 174 chunks, indexed 2026-10-26. The model appendix is "Appendix 1: Model Equations", equations 1 to 48.

Foley, Grossberg and Mingolla 2012, "Neural dynamics of object-based multifocal visual spatial attention and priming (dARTSCAN)", Cognitive Psychology, doi [10.1016/j.cogpsych.2012.02.001](https://doi.org/10.1016/j.cogpsych.2012.02.001). The catalog entry is confirmed, and the survey gave the same one. Indexed 2026-12-12, 147 chunks. The model appendix is "Appendix A. Model equations", equations 1 to 42.

Cao, Grossberg and Markowitz 2011, "How does the brain rapidly learn and reorganize view-invariant and position-invariant object representations in the inferotemporal cortex?", Neural Networks (received 16 December 2010, accepted 12 April 2011; the journal volume is the survey's 24(10), not checked in T3), doi [10.1016/j.neunet.2011.04.004](https://doi.org/10.1016/j.neunet.2011.04.004). Indexed 2026-12-12, 66 chunks. The catalog's bibliographic fields are empty (bib_year 0), so the year is from the text. This paper was missing from T3 when the survey was written, and it is now indexed. The survey row is out of date on this point.

Grossberg 2021, "Attention: Multiple types, brain resonances, psychological functions, and conscious states", Journal of Integrative Neuroscience, doi [10.31083/j.jin.2021.01.406](https://doi.org/10.31083/j.jin.2021.01.406). 162 chunks, indexed 2026-10-27. This is the review that the survey calls the Grossberg 2021 review. Its Fig. 21 describes dARTSCAN in prose, and it is the source for the dARTSCAN summary below. A second 2021 Grossberg paper (the Frontiers canonical circuit) is a different document and is covered in its own file.

Other documents that cite the family are in T3 and were seen in search output: Grossberg 2012 (Neural Networks, ART review), Grossberg and Zajac 2017 (paintings), [Grossberg 2018 (desirability and credit assignment)](https://doi.org/10.1177/2398212818772179), and Grossberg 2025 (the spiking review). They were not read in full here.

## Capability

ARTSCAN is a model of how the brain learns view-invariant object categories while it moves its eyes. The model learns a category for each view of an object. A spatial attention shroud (a surface-shaped region of attention that gates learning and resets categories) holds on the object while the eyes scan it. When the eyes move to a new object, the shroud shifts, the current category is reset, and the next object is learned. The 2008 paper states the claim as the coordination of spatial attention (in the parietal "Where" stream) and object attention (in the "What" stream) through the shroud.

dARTSCAN ([Foley et al. 2012](https://doi.org/10.1016/j.cogpsych.2012.02.001)) adds several attention shrouds at once, so that more than one object can be attended and primed (held active) across eye movements. The paper's terms are "multifocal" attention and "priming". It models the same learning as ARTSCAN, with an added prefrontal shroud that holds spatial attention for each object. The simulations that test it were not read in this pass.

pARTSCAN ([Cao et al. 2011](https://doi.org/10.1016/j.neunet.2011.04.004)) adds position invariance. Its view category neurons learn views at several positions, and a view-integrator stage (called U in the equations) sums view activities across eye movements, so that an object category learns across positions. The paper's simulations reproduce the swap experiment of [Li and DiCarlo (2008)](https://doi.org/10.1126/science.1160028): the response of an object category to two objects reverses after about 600 swap exposures in the best-fit parameter set (eq 24 learning rate 0.0046 in the text; Fig. 7 gives other rates).

The [Grossberg 2021 review](https://doi.org/10.31083/j.jin.2021.01.406) summarizes this family in prose and figures. Its figure captions are indexed, and its figures are not. Measured or simulated numbers in the review were not checked.

Measured: the papers' own simulations, from the printed equations. Not measured in this pass.

## Layer and pathway structure

The ARTSCAN family is written as stages and maps, not as cortical layers. The indexed text says "layer" for these stages. In ARTSCAN the stages are "retina and primary visual cortex processes" (Appendix A), the "WHERE stream" (Appendix B, spatial attention map and spatial shroud neurons) and the "WHAT stream" (Appendix C, object boundary, view category, object shroud and name category neurons). The dARTSCAN text uses "layer" 106 times, mostly for "object shroud layer" and "spatial shroud layer" in prefrontal and parietal areas. The pARTSCAN text uses "layer" 3 times and "laminar" 9 times, and the laminar uses are citations to other papers.

Stages named in the appendices. ARTSCAN: retina (log-polar map, Voronoi receptive fields), V1 (on and off cells, boundary map B), spatial attention map (A^I, A, y^A, E, C), WHAT stream (view category, object category, name category, reset), WHERE stream (object shroud O, spatial shroud, reset R_WHERE). dARTSCAN: boundary (X, Z, B), surface (S, C), attention (A^o, V, O, T for object shroud; A^s, G, U, W for spatial shroud), and priming signals (R and Q, for the time a location stays cued). pARTSCAN: retina and LGN (contrast normalization), log-polar cortical map, object boundary B, complement-coded boundary E, view category neurons V_j, view integrators U_i, object category neurons O_j.

Pathways in the paper's terms. A view category receives the boundary from the object boundary stage and learns it (ART learning, eqs 9 to 16 of pARTSCAN). A view integrator sums the view categories over time (eq 17 in pARTSCAN, eq 19 is its discrete form). An object category receives the view integrators with weights W^{UO}, and learns them with an outstar rule (eqs 20 to 24 of pARTSCAN). In ARTSCAN, the shroud gates the reset of the view category and the learning of its link to the name category.

## Equations

Source: the indexed text of each paper, read from store_get (saved locally). Equation numbers are the paper's.

ARTSCAN ([Fazl et al. 2008](https://doi.org/10.1016/j.cogpsych.2008.05.001), Appendix 1). Eq 1 is the membrane equation C_m dV/dt = -(V - E_leak) g_leak - (V - E_excit) g_excit - (V - E_inhib) g_inhib (the paper's form), with the equilibrium of eq 2 and the shunting form of eq 3 (dX/dt = -A_X X + (B_X - X) g_excit - (C_X + X) g_inhib). Eq 4 is the log-polar map W = b log(Z + a), with b = 7 and a = 0.3. Eq 5 is the receptive-field index of a ganglion cell, eq 6 its response R, and eqs 7 and 10 the on and off inputs X^+ and X^-. Eqs 8 and 9 are the Gaussian kernels D^+ (width 0.2) and D^- (width 1.5, with the constant 14.13). Eq 11 gives the rectified boundary z, and eq 12 Z = [z - 0.2]^+. Eq 13 is the boundary B and eq 14 the kernel F^+. Eq 15 is the surface shunting equation dS/dt and eq 16 its weights P. Eq 17 gives the surface contour from S, and eqs 18 and 19 are the kernels K^+ and K^-. Eq 20 is the input layer I, and eqs 21 to 23 are its weights. Eq 24 is the eye-position indicator P. Eqs 25 and 26 are the spatial attention interneurons A^I, eq 27 the rectified input h = [a - .2]^+, eq 28 a sigmoid f(a) = 4/(1 + exp(-50a + 8)), eq 29 the spatial attention cell A, eqs 30 and 31 the gating kernels C and E, and eq 32 the attention transmitter y^A. Eqs 33 and 34 are the E stage and its transmitter. Eq 35 is the Where-stream reset R_WHERE = 1000 [50 - sum f(A)]^+. Eqs 36 to 39 are the view category match V_i, the match criterion (eq 37), and the learning rule (eqs 38 and 39). Eqs 41 to 45 are the What stream (the object shroud Q with its transmitter y^o in eq 42, the name category N in eq 43, the name indicator T_i in eq 44, and the reset R_WHAT in eq 45). Eqs 46 to 48 are the learned weights between V and O, N and Q, and N and O.

Eq 40 has no tag in the extraction, and the text shows no stray copy of it. Eqs 5, 11 and 17 have a duplicated or partly garbled fragment after the display.

dARTSCAN ([Foley et al. 2012](https://doi.org/10.1016/j.cogpsych.2012.02.001), Appendix A). Equations 1 to 42, all tagged in the extraction, with the tag written as a numbered label. Eqs 1 to 4 are the membrane equation (eq 1), its equilibrium (eq 2), the shunting form (eq 3) and the rectifier (eq 4). Eqs 5 to 13 are the log-polar map, the receptive-field and convolution operations (eq 5 is the weighted Gaussian average T; eqs 6 and 7 are the kernels; eq 9 is the neighbourhood N), and the stage functions (eqs 10 to 13, with the chi-function that merges the left, right and centre inputs). Eq 13 defines the function chi, which the later eqs call. Eqs 14 to 20 give the boundary stage (x^+ and x^-, eqs 14 and 15; E and D, eqs 16 and 17; X^+ and X^-, eqs 18 and 19; Z, eq 20). Eq 21 is the boundary B. Eq 22 is the function F^+. Eqs 23 to 25 are the surface contour C and its kernels K^+ and K^-. Eq 26 is the filled-in surface S. Eq 27 is the surface-to-attention gain L. Eq 28 is the gating P between boundaries and surfaces. Eqs 29 and 30 are the surface-attention transmitter y^S and the priming signal R. Eq 31 is the priming contrast C(t0, t1). Eq 32 is the exposure window Q. Eqs 33 to 36 are the object attention stage (A^o, V, O, T). Eqs 37 and 38 are the transmitters y^o and y^A. Eqs 39 to 42 are the spatial shroud stage (A^s, G, U, W).

pARTSCAN ([Cao et al. 2011](https://doi.org/10.1016/j.neunet.2011.04.004), Methods 5.1 and Appendix A). Equations 1 to 24, plus the Appendix eq A.1. Eqs 1 and 2 are the rectified on and off signals X^+ and X^-. Eq 3 is the contrast-normalized X. Eq 4 and 5 are the Gaussian on-centre and off-surround inputs C and S. Eq 6 is the Gaussian kernel G^v (sigma_c = 0.3, sigma_s = 2). Eq 7 is the log-polar map M = 7 log(Z + 0.3). Eq 8 is the object boundary B = L^+ + L^-. Eq 9 is the complement code E. Eq 10 is the sigmoid g(x) = x^2/(0.25 + x^2). Eq 11 is the view category activity V_j (fuzzy AND over L1 norm). Eq 12 is the choice V_J = max. Eq 13 is the match rule |E and W_J| / |E| >= rho. Eq 14 is the fuzzy ART learning rule with rate beta. Eq 15 is the first-learning rule W_J = E. Eq 16 is the output of the winning view category. Eq 17 is the integrator dU_i/dt = -alpha U_i + [V_i]^+ - U_i R, eq 18 is the reset R (zero while the shroud is on, R* while it is off), and eq 19 is the discrete form U_new = U_old + tau [V_i]^+. Eq 20 is the object category input O-hat_j = sum_i lambda_i W^{UO}_{ij} [U_i]^+. Eq 21 is the normalized O_j. Eqs 22 to 24 are the outstar learning rule (eq 22), the sigmoid f (eq 23, zero below 0.1, one above 0.9) and its discrete form (eq 24). Eq A.1 is the sum of the weights in the Ambiguous View Learning Theorem.

Printed set. All three papers print their equations as numbered display equations in the indexed text. The dARTSCAN and pARTSCAN extractions had no garbled tags, and the ARTSCAN extraction has one missing number (40). The equations for the [Grossberg 2021 review](https://doi.org/10.31083/j.jin.2021.01.406) were not checked, because the review is prose.

## Parameters

pARTSCAN gives its printed values in the text. sigma_c = 0.3 and sigma_s = 2 (eq 6). The log-polar constants are b = 7 and a = 0.3 (eq 7). The fovea bias lambda is 10 in the simulation (text after eq 20). The outstar learning rate alpha is 0.0046, which the text says best fits the Li and DiCarlo swap data; other rates are shown in Fig. 7 (0.006 and a lower one). The integrator step tau is 1 when the object is at the fovea and 0.5 when it is extra-foveal. The sigmoid f in eq 23 has thresholds 0.1 and 0.9.

ARTSCAN and dARTSCAN give printed numeric constants inside the equations (for example the kernel widths 0.2, 1.5, 2.5 and 3 in the ARTSCAN retinal and attention kernels, the coefficients 40 and 150 in dARTSCAN eq 28, and the time constants 9e-8, 9e-7 and 2e-6 in dARTSCAN eqs 29, 37 and 38). The values in each equation are as printed. Their derivation (the choice of each constant) is in the papers' text and is not summarized here.

Not in T3: numeric parameter tables for the [Grossberg 2021 review](https://doi.org/10.31083/j.jin.2021.01.406) (it gives none in prose).

## Authors' code

None in the [lab's local code mirror](https://sites.bu.edu/steveg/software). The mirror holds telos and hong-grossberg-2004-lightness only (measured with ls).

## lamina status and records

Not built. A search of docs and src outside docs/research for ARTSCAN, dARTSCAN, pARTSCAN, Fazl, Foley, Berzhanskaya and Pilly returned no hits (measured, grep on the dyad repository). No RDR mentions ARTSCAN. The attention and shroud stages are not in the laminar kit. The kit has the layer 2/3 boundary and filling-in (fillingin and lightness packages), which are the nearest pieces: dARTSCAN's boundary stage (eqs 14 to 22) and surface stage (eqs 23 to 26) are the same kind of computation as the kit's boundary and surface front ends, but nothing in lamina implements the attention shrouds.

## Open questions

Whether ARTSCAN's What and Where stages have a laminar reading in the authors' later work is not in these texts. The 2008 paper and the 2012 paper describe the stages as areas. A laminar account would need the Grossberg 2021 canonical circuit (its own file, [canonical-laminar-circuit.md](canonical-laminar-circuit.md)).

The Grossberg 2021 review's equations (if any beyond dARTSCAN's) were not checked.

The survey's year for [Fazl et al. (2009)](https://doi.org/10.1016/j.cogpsych.2008.05.001) differs from T3 (2008). The T3 year is the one used here; the journal issue year should be checked against the printed article before any citation.

pARTSCAN's journal volume and pages (Neural Networks 24(10)) are from the survey and are not confirmed by T3, whose bibliographic fields are empty.
