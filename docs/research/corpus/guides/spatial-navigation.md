# Spatial navigation: family guide

## Scope

The family has 15 papers, dated 2000 to 2025. Fourteen have Stephen Grossberg as an author; Wu et al. 2023 (1.12.294) is the exception and uses the name SMART for a different system. By kind, five papers are reviews, four are theory papers with no equations (1.12.323, 1.12.328, 1.12.341, and Grossberg 2021a, 1.12.285), five are models (1.12.310, 1.12.400, 1.12.267, 1.12.357, 1.12.368), and one is a model application (1.12.294). The papers cluster in 2000 to 2008, 2011 to 2014, 2019 to 2021, and then 2023 and 2025.

The subject is how an animal or a simulated agent learns routes and maps: grid and place cells in the hippocampal system, route and plan learning in the SOVEREIGN controller, lookahead planning over a layout, and the visual and motion inputs to heading and steering. Most navigation content is a restatement of circuits defined elsewhere in the Grossberg school (ART, LAMINART, FACADE, VITE, VAM, STORE, masking fields, gated dipoles and CogEM). The family therefore depends heavily on works outside the collection, a point taken up under What the family leans on.

## How the models developed

1. Grossberg 2000 (1.12.323) is a review that frames the field. It states the complementary-streams idea, and names the ventral and dorsal MST pathways, one for tracking and one for navigation (page 14) and the boundary and surface circuits (FACADE, page 6; LAMINART folded feedback, page 10). It prints no equations.
2. Gorchetchnikov and Grossberg 2006 (1.12.310) is the first model in the range. It proposes spectral spacing: dentate granule cells sum several grid periods, so the combined input repeats at their least common multiple (page 7). The learned two-slice simulation uses a postsynaptically gated learning law (page 17) and a position-threshold-slope account of grid periodicity (page 13).
3. Gnadt and Grossberg 2007 (1.12.400) joins published circuits into the SOVEREIGN animat: LAMINART and FORMOTION vision, Fuzzy ART categories, STORE working memory, masking fields, gated multipoles, CogEM and VAM (mechanisms at pages 14 to 51). It adds an exploratory drive (page 70 for the latent-learning claim) and a drive-gated multipole that lets one learned chunk drive different responses (pages 50 to 51).
4. Gnadt and Grossberg 2008 (1.12.328) is a chapter on the same controller and the same motivated choice experiment. It adds visual and motor working memories with list chunking (page 8), an opponent gated dipole and multipole (page 9), CogEM with spectral timing (page 9), and the ERG exploratory drive (page 10). It does not cite the 2007 report in its list of works it builds on, and it names 2005 and 2006 papers as its earlier reports. Beyond the shared experiment, the chapter does not say how it relates to the 2007 report.
5. Ivey, Bullock and Grossberg 2011 (1.12.267) is a model of lookahead planning, which the family has once. A goal-sourced boundary-gated diffusion forms a gradient (page 5), an eligible-continuation map primes next cells (page 5), and a recurrent shunting competition with transient inhibition of return forms a traveling peak whose centroid traces a complete route before movement (page 6). No other paper in the family computes a whole start-to-goal route from a dynamical map before any movement.
6. Pilly and Grossberg 2012 (1.12.357) presents GridPlaceMap, a two-stage hierarchy of self-organizing maps. Stripe cells come from a ring-attractor path integrator (pages 9 and 10) and feed a grid map, and the grid map feeds a place map. Both maps use shunting off-surround competition and competitive instar learning (page 10 to 12). Hexagonal grids appear in the learned simulation, and the developmental comparison is at page 25.
7. Grossberg 2013 (1.12.373) is the first review in the range that states the ART laws as equations (equations 1 to 4, page 3). It maps the circuits to architectures for vision, speech, working memory, timing, emotion and navigation. Its navigation content draws on SMART, GridPlaceMap and Spectral Spacing.
8. Carpenter and Grossberg 2014 (1.12.290) is an encyclopedia entry by Gail Carpenter and Stephen Grossberg. It sets out complement coding, the matching rule with vigilance and reset, and the dInstar and dOutstar laws (page 15), and surveys GridPlaceMap and FACADE without new results.
9. Grossberg 2019 (1.12.341) is a roadmap for SOVEREIGN2. It adds to the SOVEREIGN architecture Fuzzy ART and ARTSCAN Search for recognition, VITE, VAM and DIRECT for movement, CogEM, START and nSTART for cognitive-emotional and timed learning, pART for working memory, masking fields for list chunks, and GridPlaceMap for navigation. It reports no new simulation. The 2008 plus-maze simulation appears as simulation output in Figures 2A and 2B. Figure 2D shows a typical initial exploratory path and Figure 2E an efficient learned path; the caption does not say that either comes from that simulation.
10. Grossberg 2020 (1.12.325) argues for ART over back propagation on 17 listed properties (page 5). It summarizes a VITE simulation set against monkey motor-cortex recordings (Figure 13, page 20) and the SOVEREIGN results, and reports no new simulations.
11. Grossberg 2021a (1.12.285) splits visual motion between tracking and navigation streams. Tracking uses subtractive processing in MT-/MSTv (pages 1 to 2). Navigation uses additive processing in MT+/MSTd, subtracts an efference copy from spiral flow after a log polar map (pages 3 to 4), and recovers heading (pages 3 to 7). It is the only paper in the range that addresses steering toward goals and around obstacles (pages 13 to 14).
12. Grossberg 2021b (1.12.351) is an attention review. It prints the three laws (equations 1 to 3, page 5), restates the matching rule (page 18), and predicts a gamma-beta signature for SMART in V1, frontal eye fields and hippocampus (page 26).
13. Grossberg 2021c (1.12.368) is a chapter from a book. It adds Spectral Spacing, a dorsoventral response-rate gradient that the chapter says produces the grid-spacing increase (pages 17 to 21), and it reports a GRIDSmap learning run in Figures 16.11 to 16.13 (pages 12 to 13). It argues that top-down ART matching from CA1 to MEC stabilizes learning (page 8) and that theta comes from a read-out and read-in dissociation (pages 38 to 40).
14. Wu et al. 2023 (1.12.294) builds a different system, also called SMART, for vision-and-language navigation. Two ART networks, EM-ART and SM-ART, turn exploration into a topological graph (pages 7 and 8). The landmark step uses GPT-3 and CLIP, the segment following uses DD-PPO, and the planner is only called a planning algorithm. It reports SR 31 and SPL 27 on VLN-CE val-unseen against 23 and 19 for CMTP (page 15).
15. Grossberg 2025 (1.12.405) is a review of rate-to-spiking conversion. It walks through the avalanche, the additive and shunting equations, the habituative gate and the gated law, the Hodgkin-Huxley and Carpenter models, and spiking SMART and GridPlaceMap (pages 15 to 17). It asserts that every earlier article that used the shunting equation for its neurons can be translated into a spiking model with at least the same explanatory range (pages 14 and 15).

## Mechanisms and where each is defined

The table gives the first place in the family where the records place each mechanism, then the papers that reuse it. Where a later review states a mechanism that an earlier model had already used, the table gives the review's page, because that is where the review gives the equation or name.

| Mechanism | First defined in the family | Later use |
| --- | --- | --- |
| Shunting on-center off-surround | 1.12.373 p. 3, with equation 1 | 1.12.267 p. 6 (recurrent shunting); 1.12.357 p. 10; 1.12.405 pp. 11 to 12 |
| Habituative transmitter gate and gated steepest-descent law | 1.12.328 p. 9 (habituative gate in the gated dipole); 1.12.373 p. 3 (the gate and the steepest-descent law) | 1.12.310 p. 17; 1.12.285 p. 14; 1.12.351 p. 5; 1.12.405 p. 12; 1.12.368 p. 22 |
| Instar and outstar learning (dInstar, dOutstar) | 1.12.373 p. 3 (the four laws); 1.12.290 p. 3 (dynamic weights) | 1.12.357 p. 11 (competitive instar) |
| ART matching rule, vigilance and reset | 1.12.323 p. 12 (search and reset); 1.12.373 p. 6 (matching rule) | 1.12.290 p. 15; 1.12.285 p. 15; 1.12.351 p. 18; 1.12.294 p. 6 |
| Match tracking | 1.12.373 pp. 10 to 11 (vigilance and match tracking); 1.12.290 p. 4 (named) | 1.12.351 p. 25; 1.12.325 p. 12 |
| Folded feedback, layer 6 to 4 | 1.12.323 p. 10 (LAMINART) | 1.12.373 p. 15 |
| Boundary completion and surface filling-in (FACADE) | 1.12.323 p. 6 | 1.12.341 Sec. 4.13 (PDF page 12); 1.12.373 p. 17 (bipole grouping) |
| Boundary-gated diffusion | 1.12.267 p. 5 | 1.12.325 p. 15 (boundary-gated filling-in, named) |
| Form and motion competition (formotion) | 1.12.328 p. 6 | 1.12.323 (formotion named); 1.12.285 (3D FORMOTION named) |
| Spectral spacing (least common multiple of grid periods) | 1.12.310 p. 7 | 1.12.368 pp. 17 to 21; 1.12.373 (cited as in press) |
| Spectral timing | 1.12.373 pp. 27 to 28 | 1.12.328 p. 9; 1.12.341 |
| Position-threshold-slope map and path-integration reset | 1.12.310 pp. 13 to 14 | none in the family |
| Stripe cells and ring-attractor path integration | 1.12.357 pp. 9 to 10 | 1.12.368 pp. 9 to 11 |
| Competitive instar, stripe to grid, grid to place | 1.12.357 pp. 11 to 12 | 1.12.368 p. 22 (shunting SOM competition) |
| Top-down ART matching from CA1 to MEC | 1.12.368 p. 8 | (the 2012 paper lists it as needed and not simulated) |
| Theta from read-out and read-in | 1.12.368 pp. 38 to 40 | none in the family |
| Visual and motor working memory with list chunks | 1.12.328 p. 8 | 1.12.400 pp. 41 to 45; 1.12.373 p. 31; 1.12.341 |
| Masking field | 1.12.373 p. 37 | 1.12.341 Secs. 6.9 and 6.10 |
| Gated multipole and drive representation | 1.12.400 pp. 50 to 51 | 1.12.328 p. 9 |
| ERG endogenous noise and exploratory drive | 1.12.400 pp. 40 to 41 | 1.12.328 pp. 10 to 11 (reactive exploration; ERG named as an arousal source, its form not printed) |
| Arousal burst and rebound | 1.12.400 p. 51 and pp. 95 to 96 | 1.12.328 p. 9 (arousal burst and OFF-channel rebound) |
| Lookahead centroid and traveling peak | 1.12.267 p. 6 | none in the family |
| Gamma and beta oscillations for match and mismatch in SMART | 1.12.373 p. 19 | 1.12.351 p. 26; 1.12.405 p. 16 |
| Log polar map of optic flow | 1.12.285 pp. 3 to 4 | none in the family |
| Subtractive and additive motion streams | 1.12.285 pp. 1 to 2 and 4 to 5 | none in the family |
| MT-to-MSTv speed weighting, pursuit channels | 1.12.285 pp. 11 to 12 | none in the family |
| Goal attractors and obstacle repellers (steering) | 1.12.285 pp. 13 to 14 | none in the family |
| Fusion ART choice and template learning | 1.12.294 p. 6 | none in the family |
| EM-ART episodes and SM-ART graph | 1.12.294 pp. 7 to 8 | none in the family |
| Stage 2 confidence-scaled memory change | 1.12.290 p. 6 | none in the family |

Two points on the table need care. First, the shunting equation appears with a number in 1.12.373 p. 3, a review that postdates 1.12.267 and 1.12.357. The table gives the review's page as the first numbered statement; whether the two model papers print the same equation in numbered form is not checked here. Second, the 2000 review (1.12.323) names match, reset and orienting search at page 12, and 1.12.373 states the ART Matching Rule at page 6 (section 6 runs to page 7). Neither page is a numbered equation.

## Port state

| Paper | Verdict | What blocks a port | Where the missing pieces are |
| --- | --- | --- | --- |
| Grossberg 2000 (1.12.323) | not-a-model | No equations, parameter values, method or step size; no simulations of its own | FACADE, LAMINART, VITE, ART, formotion and STORE from the cited papers |
| Gorchetchnikov and Grossberg 2006 (1.12.310) | partly | Equation (8) time bounds are empty when read literally (p. 18); EC grid input and Now Print have no equations; CA3 not simulated; prewired weights for 24 of 25 cells not printed; no integrator or step | Gorchetchnikov and Hasselmo 2005 cell model (not in the collection); Ermentrout and Kopell 1986 for the spiking reduction; Grossberg 1974 and Grossberg, Hwang and Mingolla 2002 for the gated law (2002 is 1.12.371) |
| Gnadt and Grossberg 2007 (1.12.400) | partly | Values of epsilon (eq. 113), A_2 (eq. 120), drive and reward magnitudes (eq. 67), the Section 3.1 long-term learning rate, the burst size Phi (eq. 98), the integration step, and the ERG noise amplitude; the Motor Plant, A7 motor map and DODOG transform are heuristic or prose | Grossberg 1973 (membrane), Carpenter et al. 1991 (Fuzzy ART, 1.12.275), Gaudiano and Grossberg 1991 (VAM, not in the collection), Pribe et al. 1997 for ERG and GO gates; the trial curves of Figures 22 to 28 are image-only and are the reproduction target |
| Gnadt and Grossberg 2008 (1.12.328) | not-a-model | No printed equations or parameter values; learning rates, thresholds, time step, the GO and ERG gate forms and the chunk-learning rule are absent | LAMINART and FORMOTION (Raizada and Grossberg 2003 is cited as the Cerebral Cortex paper; the collection holds the 2001 technical report submitted to Cerebral Cortex at 1.12.461, 1.12.500 and 1.12.528, and its text does not show a 2003 publication); Fuzzy ART; STORE (1.12.271); gated dipole and CogEM (Grossberg 1980 is 1.12.380; Grossberg and Merrill 1992 is 1.12.349); spectral timing (Fiala et al. 1996, 1.12.409) |
| Ivey, Bullock and Grossberg 2011 (1.12.267) | partly | Grid size and cell scale given only for the Figure 11 grid; layouts exist only as images; neighbourhood N_ij not stated; initial state of S, L and C absent; release rule for the start input in Eq. 7 not stated; constant 20 in Eq. 12 has no value in Table 1 | Figures 5, 8, 9 and 11 as checks; the Ivey 2008 companion (not in the collection) |
| Pilly and Grossberg 2012 (1.12.357) | partly | Random rotation range per trial not printed on any viewed page; trajectory samples are external; top-down ART match is described but not specified or simulated | Sargolini et al. 2006 trajectories (not in the collection); a rotation range set by the porter or taken from the authors |
| Grossberg 2013 (1.12.373) | no | No named model has its full equations; constants A, B, D, G, H, K, L, M and vigilance rho have no printed value beyond the lesion setting of zero; signal functions general only; no method or step | Raizada and Grossberg 2001 (LAMINART; 1.12.500 and 1.12.528 print no parameters and say the algorithmic details are in companion papers); Grossberg and Versace 2008 (1.12.348, SMART values); Brown et al. 2004 (TELOS rates; catalogued as 2003 at 1.12.388); Grossberg and Pearson 2008 (LIST PARSE constants; 1.12.454); Grossberg and Kazerounian 2011 (cARTWORD masking levels; 1.12.302); Fiala et al. 1996 (1.12.409); Bhatt, Carpenter and Grossberg 2007 (1.12.359) |
| Carpenter and Grossberg 2014 (1.12.290) | no | No dynamic equations for dynamic weights, F2 competition, activity or reset timing; no method or constants; Boston applications described in words | Carpenter 1997 (distributed ART, held as 1.89.23) and Carpenter 1994 (dOutstar, not in the collection) |
| Grossberg 2019 (1.12.341) | not-a-model | Three inline relations only; no constants; no method; no quantitative result for SOVEREIGN2 | Bullock and Grossberg 1988 (1.12.363, also 1.89.1); Gaudiano and Grossberg 1991 and 1992 (not in the collection); Bullock, Grossberg and Guenther (1.89.2, catalogued as 1992); Carpenter et al. 1991 and 1992; Cohen and Grossberg 1986 and 1987 (masking fields, 1.12.322 for 1987); Franklin and Grossberg 2017 (1.12.381); Grossberg and Pilly 2014 (not in the collection) |
| Grossberg 2020 (1.12.325) | no | No ART STM or LTM equations; VITE rate equations and fit constants absent; VAM and DIRECT given as diagrams and prose; no method or step | Membrane and STM equations for ART; LTM laws; VITE rates and the Georgopoulos fit parameters (Bullock and Grossberg 1988, 1.12.363, is the family's VITE source); VAM gains (Gaudiano and Grossberg 1991, not in the collection) |
| Grossberg 2021a (1.12.285) | not-a-model | No equations, kernel values, receptive-field widths beyond MT sigma, gain-field form, or time constants | Cameron, Grossberg and Guenther 1998 (learned heading templates, not in the collection); the heading and pursuit models: Grossberg, Mingolla and Pack 1999 is held as 1.12.340 (printed 2000, catalogued as 2001; 1999 appears only in its report number) |
| Grossberg 2021b (1.12.351) | no | Signal functions f_j, g_j and h_i, coefficients A_i to G_ji, constants H, K, L, M_k, vigilance rho and external inputs have no values | Grossberg 1968, 1969 and 1973 (not in the collection); Carpenter and Grossberg 1987 (1.89.21); Carpenter, Grossberg and Reynolds 1991 (ARTMAP, 1.12.315); Grossberg and Versace 2008 (1.12.348); dARTEX (Bhatt et al. 2007, 1.12.359) |
| Grossberg 2021c (1.12.368) | partly | Forms of f and g are symbols only (p. 22); constants A, B, C, gamma, eta_m and lambda unprinted; rate spectrum mu_m unvalued; habituation rate unprinted; no method or step; ring attractor, head-direction calibration, place-cell equations, phase precession and READ dipole are prose | Pilly and Grossberg 2012, 2013a, 2013b, 2014 and Grossberg and Pilly 2012, 2014 (only 2012, 1.12.357, is in the collection); Mhatre, Gorchetchnikov and Grossberg 2012 (not in the collection); Fortenberry, Gorchetchnikov and Grossberg 2012 (not in the collection); Gnadt and Grossberg 2008 (1.12.328) |
| Wu et al. 2023 (1.12.294) | no | F2 decay rule that orders events and F3 episode law in words only; EM-ART and SM-ART learning equations not printed; the choice value alpha is not printed; the learning values gamma 0.0001 and beta 0.4 are given as settings on page 13 with no stated origin; node-landmark probability and planner undefined; the SM-ART vigilance 0.98 is given only as the reported setting (page 14), with no stated origin | Wang et al. 2012 (EM-ART, 1.89.5, already in the collection); Hu et al. 2021 (SM-ART, not in the collection); the planner and the node-landmark similarity, which the paper does not define; CLIP, GPT-3 and DD-PPO as external pretrained models |
| Grossberg 2025 (1.12.405) | partly | No numeric parameter values; signal functions and conductances named but not given in closed form; H, K and L have no values; network size and integration method absent | Grossberg 1968 and 1973 (not in the collection); Cao and Grossberg 2012 (1.12.438) for the rate-to-spiking method; Palma, Grossberg and Versace 2012 (1.12.530); Grossberg and Versace 2008 (1.12.348) |

## What the family leans on

The works below are the ones the family most often needs for equations or values.

Carpenter and Grossberg 1987 (ART 1 choice and match equations) is used by the 2007 entry, needed by 2021b, and cited by 2014, 2019 and 2023. It is in the collection as 1.89.21.

Grossberg 1968, 1969 and 1973 (membrane equation, signal functions, gated laws) are needed or cited by 2007, 2011, 2021b and 2025. None is in the collection.

Carpenter et al. 1991 (Fuzzy ART) is in the collection as 1.12.275, and Carpenter et al. 1992 (Fuzzy ARTMAP) as 1.12.254 and 1.89.35. Fuzzy ART is built on by the 2007 and 2008 SOVEREIGN papers and by the 2019 roadmap. Fuzzy ARTMAP is cited by all three, but the 2007 report lists only Carpenter et al. 1991 among the works its equations need.

Bradski et al. 1994 (STORE working memory) is in the collection as 1.12.271. Cohen and Grossberg 1987 (masking fields) is in the collection as 1.12.322. The 1986 Cohen and Grossberg citation in the port table has no tumbler here. The 1986 Cohen and Grossberg entry in the collection is 1.12.303, which is titled on speech and language coding and so does not match the masking-field work the port table cites for 1986.

Bullock and Grossberg 1988 (VITE) is in the collection as 1.12.363 and 1.89.1. Bullock and Grossberg 1991 is 1.89.34. Bullock, Grossberg and Guenther 1993 (DIRECT) is held as 1.89.2, the technical-report form dated 1992.

Gaudiano and Grossberg 1991 and 1992 (VAM and DODOG) are cited for equations by 2019 and used by 2020, and 2021b compares them. They are not in the collection.

Fiala et al. 1996 (spectral timing) is in the collection as 1.12.409.

Gnadt and Grossberg 2008 (1.12.328) is in the collection, and the 2005 and 2006 reports cited for the earlier controller are not.

Pribe et al. 1997 (GO and ERG gates) is cited by the 2007 and 2008 SOVEREIGN papers. The collection holds two 1997 interlimb-oscillation papers by these authors, 1.12.410 and 1.12.411. Neither title concerns gating, so the gate forms are not identified with either paper.

Pilly and Grossberg 2012 (1.12.357) is in the collection. Its 2013 and 2014 successors are not, and neither are Grossberg and Pilly 2012 and 2014.

Raizada and Grossberg 2001 (LAMINART, submitted to Cerebral Cortex) is 1.12.461, a technical report dated December 3, 2001, with report number CAS/CNS-01-12. Tumblers 1.12.500 and 1.12.528 are also catalogued under this title, but their text was not compared with 1.12.461, so whether they are the same paper is not established. Under 1.12.354 (2001) and 1.12.456 (2000) the collection holds the Context-Sensitive Binding paper, which shares its title and report number (CAS/CNS TR-2000-008).

Berzhanskaya, Grossberg and Mingolla 2007 (3D FORMOTION) is in the collection as 1.12.384. Grossberg and Merrill 1992 (START) is 1.12.349; the 1996 paper is not in the collection.

Grossberg and Versace 2008 (SMART) is 1.12.348. Grossberg and Pearson 2008 (LIST PARSE) is 1.12.454; the same title also appears as 1.12.398 and 1.12.455, both dated 2006.

Grossberg, Hwang and Mingolla 2002 (the gated law in 1.12.310) is 1.12.371.

Cao and Grossberg 2012 (rate-to-spiking conversion) is 1.12.438. Its catalog year is 2012; the text prints no year and gives only "in press" after a revision dated October 2011. Palma, Grossberg and Versace 2012 is 1.12.530.

Franklin and Grossberg 2017 (START and nSTART) is 1.12.381.

Grossberg 1980 (cognitive code) is 1.12.380.

Other works the family needs and the collection does not hold include Gorchetchnikov and Hasselmo 2005 (the cell model 1.12.310 needs; 1.12.262 is a different 2005 Gorchetchnikov paper on STDP), Sargolini et al. 2006, Mhatre, Gorchetchnikov and Grossberg 2010 and 2012, Fortenberry et al. 2012, Cameron, Grossberg and Guenther 1998, Grossberg, Mingolla and Pack 1999, Glasius et al. and Yang and Meng 2001, Ivey, Bullock and Grossberg 2008, and Schmajuk 1990. The 1997 distributed-ART paper is 1.89.23; no entry matches the 1994 dOutstar paper by authors and title.

## Corrections and disagreements

Several papers disagree with themselves or with another source on values, dates or citations.

The 2007 report gives the Fuzzy ART vigilance as sigma in the text and as rho in its equations (Gnadt and Grossberg 2007, 1.12.400, page 79). The 2007 text also sets the speed-sensitive orienting threshold at 2 (page 21), while the dashed line in its Figure 9 sits at about 1 (page 22, read from the plot).

Pilly and Grossberg 2012 (1.12.357) gives two sets of group counts for the same simulations: 96, 104 and 85 in the text on page 18, and 97, 106 and 85 in the Figure 7 panel titles and in Table 1. The paper does not reconcile them.

Pilly and Grossberg 2012 names grid cells as the target of top-down feedback on page 29, while its Figure 1 draws the feedback as dashed toward deep stripe cells.

The 2006 model (1.12.310) has a text dated November 7, 2006. The title list in the collection gives 2006, and the catalog entry gives 2007. Pilly and Grossberg 2012 cites a Gorchetchnikov and Grossberg 2007 paper; the records do not show whether that citation refers to this paper.

The 2008 chapter (1.12.328) prints its own reference list entry as in press in Neural Networks, and the text does not contain that version.

The 2013 review (1.12.373) gives its LIST PARSE layers as 4 and 6 in the caption and Section 19. The page image labels the layers 4 and 5/6.

Grossberg 2021b (1.12.351) prints equation 1 with the inhibitory term G_ji Y_ij Z_ji on page 5 and G_ji Y_ji Z_ji in the page 6 prose. The paper does not resolve the difference.

Grossberg 2021c (1.12.368) says top-down attentive matching from CA1 to MEC stabilizes the learned grid and place cells (page 8). Pilly and Grossberg 2012 lists the same match as needed and not simulated. The later paper asserts the stabilization that the earlier one left open.

Gorchetchnikov and Grossberg 2006 (1.12.310) prints a time bound in equation (8) that, read literally, makes both intervals empty (page 18).

Across the family, Grossberg 2019 (1.12.341, Section 2) compares back propagation with ART on 17 properties, and Grossberg 2020 (1.12.325) argues that back propagation and Deep Learning cannot give reliable adaptive intelligence and attributes catastrophic forgetting to back propagation (Figures 5 and 6). These are arguments against other models, not corrections of this family's papers.

Ivey, Bullock and Grossberg 2011 (1.12.267) argues against the attractor and repeller models on displaced-obstacle layouts (page 8) against Glasius et al. 1996 for saturation, and against Yang and Meng 2001 for very small activations (page 9). Those arguments rest on a thought experiment and an obstacle-free comparison, with no fit to data.

The SOVEREIGN papers (1.12.400 and 1.12.328) argue that no explicit spatial goal gradient is needed, against Barto and Sutton 1981, Dayan 1987 and Schmajuk 1990 (1.12.400 gives no page for this; 1.12.328, page 21).

Wu et al. 2023 (1.12.294) uses the name SMART for a different system from Grossberg and Versace 2008 (1.12.348). A reader who matches on the name alone will mix them up.

## Open points

Gorchetchnikov and Grossberg 2006 (1.12.310): the integrator and time step are not printed; the Now Print signal has no equation; prewired weights for 24 of 25 cells are not stated; the Gaussian scale-influence simulations behind page 7 are not shown; and the catalog year (2007) differs from the 2006 in the records and on the title page.

Gnadt and Grossberg 2007 (1.12.400): whether the simulated trials in Figures 22 to 28 match the protocols in every detail cannot be checked from the indexed text. The latent-learning claim on page 70 was not checked against the cited literature. The exploratory learning signal U1 is cited to Section A5 in a section heading that was not located. The Motor Plant is said to reduce false alarms (page 82), with no measurement.

Gnadt and Grossberg 2008 (1.12.328): the Motivated Choice chunk contents and trajectories exist only in Figures 7 and 8, which are not indexed as text. The sign of the top-down readout mismatch input is not printed.

Ivey, Bullock and Grossberg 2011 (1.12.267): the neighbourhood size, initial conditions and grid size for Tasks 1a to 1e are absent. Equation 10 prints the summand as g(C_ij) inside a sum over kl not equal to ij, where the index suggests g(C_kl); the paper gives no corrected form. Figure 9a gives 45 ms for Task 1b, and Figure 5 prints no trajectory times to check it against. The companion article's status is not given.

Pilly and Grossberg 2012 (1.12.357): the rotation range per trial is not stated. The Figure 13 to 15 values were read from plots and are approximate. The DOI is 10.1162/jocn_a_00200; volume and pages are not in the extracted text.

Grossberg 2013 (1.12.373): the page leaves the signal functions f_k, g_k, h_i and h_j unspecified, gives no value for A, B, D, G, H, K, L or M, and gives no general value for rho (the medial temporal lesion sets it to zero).
Carpenter and Grossberg 2014 (1.12.290): the catalog entry gives a different title and authors, Lydzba-Kopczynska and Szwabinski 2021. The title list and the record give Carpenter and Grossberg, 2014, an encyclopedia entry, and the indexed text is by Carpenter and Grossberg, dated November 2014.

Grossberg 2019 (1.12.341): the mechanism by which expected disconfirmation is compensated by timed HIPPO input is in prose only. ARTSCENE Search is named on pages 24 and 25, with no reference-list entry.

Grossberg 2020 (1.12.325): the learning rate in the Figure 7 simulations is named high with no number. VITE fit parameters to the Georgopoulos data are not printed on pages 18 to 20.

Grossberg 2021a (1.12.285): the title promises a decision-making section, and the chapter has none. How the VIP region interacts with the amygdala is left open (page 14).

Grossberg 2021b (1.12.351): the reference list (pages 32 to 36) was not viewed.

Grossberg 2021c (1.12.368): the stripe layer is EC layer III in the text (page 10) and II in the extraction of the Figure 16.7 box; the page image reads III. The delta band is printed as 104 Hz on page 5 and is kept as printed. Whether the spiking model in Figure 16.34 uses the rate model's parameters is not settled.

Wu et al. 2023 (1.12.294): the page 14 success-rate sentence is printed as "0.9-0.1" and is read as a value above 0.98; Figure 8 settles the peak at 0.98. Whether the gamma and beta values were fitted or chosen is not stated. The paper says it uses the standard VLN-CE metrics.

Grossberg 2025 (1.12.405): the MTM law's constants H, K and L have no values in the paper. The 1968 membrane equation is cited as equation (12) but is not printed. The Palma citation appears in two forms, and the paper does not say whether these are one work.

## Bearing on lamina

The family touches several lamina packages, most through the laws and circuits it restates rather than through its navigation content.

Kernel: shunting on-center off-surround and the additive and shunting short-term memory equations (1.12.373 p. 3; 1.12.357 p. 10; 1.12.405 pp. 10 to 11). These are the forms behind `cortical.kernel`'s shunting rate.

Pathway: the habituative transmitter gate and the gated steepest-descent long-term memory laws (1.12.373 p. 3, equations 2 to 4), a postsynaptically gated learning law (1.12.310 p. 17), and the instar and outstar laws (1.12.290 p. 15; 1.12.357 p. 11). The habituative gate is also printed in 1.12.351 (p. 5), and 1.12.405 (p. 12) describes it. None of these papers gives every signal function and constant a port would need.

Layer: the layer 6 to 4 folded feedback, the layer role that LAMINART assigns (1.12.323 p. 10; 1.12.373 p. 15), and the FACADE boundary and surface stages (1.12.323 p. 6; 1.12.341 Sec. 4.13).

Module: GridPlaceMap is a two-stage hierarchy in which one map's output feeds the next (1.12.357 pp. 10 to 12). This is the nearest family analogue to a `CorticalModule` joined by a `Projection`, read here as an analogy and not as a claim of the papers.

Cartword: the family names cARTWORD only in the 2013 review (1.12.373, Fig. 17), with masking levels that the review does not print and that the family needs from Grossberg and Kazerounian 2011 (1.12.302).

Listparse: LIST PARSE in the 2013 review (1.12.373, Fig. 13) and list chunks in the SOVEREIGN papers (1.12.400 pp. 41 to 45; 1.12.328 p. 8). The chunk mechanism in the SOVEREIGN papers is described in words, with the chunk-learning rule absent from 1.12.328.

Kg14: the family does not name KG14.

Laminart: LAMINART is the vision front end of SOVEREIGN (the form stream at pages 14 to 18 of 1.12.400; 1.12.328 p. 6) and the source of the folded feedback (1.12.323 p. 10). Its parameters and kernels are not in the collection's copies of Raizada and Grossberg 2001 (1.12.500 and 1.12.528), which print none and point to companion papers for the algorithms.

Lightness: the family uses FACADE's boundary and filling-in stages (1.12.323 p. 6), not the retina-to-lightness solver. No paper in the family prints lightness equations.

Fillingin: boundary-gated diffusion (1.12.267 p. 5) and surface filling-in (1.12.323 p. 6; 1.12.373 p. 14). A port of these stages needs the FACADE papers, which the family cites and does not print.

Match: the ART matching rule, vigilance, reset and match tracking (1.12.373 p. 6; 1.12.290 p. 15; 1.12.351 pp. 18 and 25) and the MSTd-to-MT+ matching for heading (1.12.285 p. 15). This is the package the family bears on most directly, since `cortical.match` holds the search, match and reset cycle.

Learning: the family's learning laws are in `cortical.pathway`, as above. The record files and manifest of `cortical.learning` are not touched.

## Papers in the family, by year

1. Grossberg 2000, 1.12.323
2. Gorchetchnikov and Grossberg 2006, 1.12.310
3. Gnadt and Grossberg 2007, 1.12.400
4. Gnadt and Grossberg 2008, 1.12.328
5. Ivey, Bullock and Grossberg 2011, 1.12.267
6. Pilly and Grossberg 2012, 1.12.357
7. Grossberg 2013, 1.12.373
8. Carpenter and Grossberg 2014, 1.12.290
9. Grossberg 2019, 1.12.341
10. Grossberg 2020, 1.12.325
11. Grossberg 2021a, 1.12.285
12. Grossberg 2021b, 1.12.351
13. Grossberg 2021c, 1.12.368
14. Wu et al. 2023, 1.12.294
15. Grossberg 2025, 1.12.405
