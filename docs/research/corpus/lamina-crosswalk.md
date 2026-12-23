# Lamina crosswalk: papers in the collection and the lamina packages they bear on

This note maps the papers in the collection to the twelve cortical packages of lamina. For each package it gives the papers lamina cites and their tumblers, what the records say about port state, integration and unprinted constants, the other collection papers that define the same mechanisms, and the places where a record or note disagrees with lamina's code or an RDR. The last section lists published models in the collection that lamina has not ported.

Sources: the package table and the class javadoc of `src/main/java/com/hellblazer/lamina/cortical`, the README, the RDR index, RDRs 093, 094 and 095, read at the lines the code cites or that bear on integration, the title list, the records, and the notes for the papers named below. Page views were not repeated for this note; where a claim rests on a page, the record or note says so. Papers are named by first author and year with the tumbler. Where lamina's javadoc uses a different first author for the same paper (LIST PARSE is "Pearson 2008" in the code, "Grossberg 2008" in the record), both names are given.

## Papers lamina cites

The table lists each cited paper once, with the packages that cite it. The integration and constants columns are the record's statements, not lamina's.

| Cited work (tumbler) | Packages | Port verdict | Integration in the record | Constants the record says are not printed |
|---|---|---|---|---|
| Grossberg 1976, Part I (1.12.278) | pathway (OutstarLaw, eq 6) | partly | none stated; analysis is analytic | A, B, eps, Gamma, alpha, beta; forms of phi, g, f and K beyond the examples |
| Carpenter 1987, ART 1 (1.89.21) | match (Commitment) | partly | none stated | K, L, D1, D2, A1, B1, C1, epsilon, M, P, Q |
| Carpenter 1991, Fuzzy ART (1.12.275) | match (CommitParams, Commitment, MatchReset) | partly | none; algorithm only | gamma (eq 9, only gamma > 0), theta (eq 51), seed |
| Grossberg 1997, ARTPHONE (1.12.311) | match (MatchParams, MatchReset) | partly | fourth-order Runge-Kutta, step 0.1 with no unit (p. 12) | epsilon (eq 10), input amplitude |
| Grossberg 1999 (copies 1.12.460 and 1.12.389), cited as Grossberg and Myers 2000, ARTWORD | match (MatchReset, 1999 preprint pp. 13 to 14); kg14 (Kg14Gates, eq A5) | partly | second-order Runge-Kutta, adaptive step (PDF p. 33 of 1.12.460, printed p. 29) | theta_1 to theta_8 (fitted), Section 6 input magnitudes, step |
| Grossberg 2011, cARTWORD (1.12.302) | kernel (Kernels); cartword (CartwordCircuit, eqs 4 to 20) | partly | "numerical integration" and "time step" named on p. 10; integrator, step and initial state not printed | C_m, E_excit, E_inhib, E_leak, gamma_leak, A, B, C of eq 3, time unit, input height |
| Kazerounian 2014 (1.12.330) | kernel (Kernels, Shunt, RateGate); pathway (RateGate, InstarLaw); kg14 (Kg14Params, Kg14Circuit); match (IdentityTags) | partly | none stated | E, F, L, H of eq 6 |
| Grossberg 2008 (1.12.454), cited as Pearson 2008, LIST PARSE | listparse (ListParse*, PresentPosition); pathway (InstarLaw, OutstarLaw) | partly | fourth-order Runge-Kutta in C++ (p. 97) | C_m, gamma_leak, gamma_excit, gamma_inhib, step, expected Table 3 values; b conflicts (0.7 in eq 3 and A.3, 0.2 in Table 3) |
| Grossberg and Repin 2003, SpaN (1.12.346), cited as Repin 2003 | listparse (RankMap, ListParseRankCircuit) | partly | none stated | integration step; threshold Th and t_fixed differ between captions and Appendix A |
| Hong 2004, BHLAW (1.12.306) | lightness (LightnessParams, BhlawAnchoring, CenterSurroundContrast, PhotoreceptorAdaptation); fillingin (LightnessBoundary, SurfaceLightness) | yes | not printed for the dynamic runs, which the Fig. A1A simulation does not use; iteration count and anchoring stopping rule not printed | step, iteration count, stopping rule |
| Grossberg 2006, surface perception (1.12.383) | lightness (SurfaceLightness); fillingin | partly | not printed; retinal and contrast stages evaluated at equilibrium | tau_H (symbol only, A47); B_s (symbol only) |
| Grossberg 1988, 1-D and 2-D brightness (1.12.469) | fillingin (BoundaryGate) | partly | equilibrium for Levels 2, 3 and 6; no time step; no solver named | time step; solver for eq A25; sums' cut-off in A2 and A3 |
| Fang 2009, stereogram to surface (1.12.437) | fillingin (SurfaceFillIn, eqs 4 and 5, p. 22 of the preprint) | partly | Euler's method for V2 layer 2/3 bipole cells and the filling-in stages (p. 21); step sizes not given | phi_z (only "much less than 1"), phi_p, Euler step, grid dimensions |
| Raizada 2001, LAMINART (1.12.354; copy 1.12.456) | laminart (LaminartCircuit, LaminartFrontEnd, LaminartOrientations); layer; kernel (eqs 19 and 21) | partly | equilibrium for retina (eqs 1 and 2), layer 6 (eq 14, solved to eq 15) and layer 4 (eq 17, solved to eq 18); no method or step for other dynamics | W+, W-, H and V2 H kernels (colour-bar figures only); integrator; time step; run length; attention Gaussian spacing |
| Bhatt 2007 (1.12.359) | laminart (LaminartOrientations, A.28 competition) | partly | equilibrium for most stages; adaptive second and third order Runge-Kutta for A.21, A.31 and A.33 in Matlab | A, B, C of A.2; orientation index R in A.39; right bipole half-kernel of A.23; step |
| Li 1998 (1.12.470) | laminart (LaminartCircuit, A.6 pool) | partly | none stated | integrator; time step; grid spacing; the numerator set S in A.6 (undefined); the denominator set S_i is the points within two grid distances of i |
| Ross 2000 (1.12.440) | laminart (LaminartOrientations) | partly | equilibrium cycle through LGN, layer 6, layer 4, layer 2/3, layer 6; stop when no activation changes by more than 10% | C_m, g_LEAK, reversal potentials; layer 6 threshold and gain; amplitude of G^L |
| Grossberg and Huang 2008, ARTSCENE (1.12.329), cited as Grossberg and Huang 2009 | laminart and fillingin (LaminartFrontEnd, ALONG_RATIO, borrowed from ARTSCENE eq 7) | partly | none named for eqs 2, 6 and 12 | integrator; step; time to steady state; initial conditions; random seed |
| Ramsauer 2021 (1.89.9), cited as Ramsauer 2020 and ICLR 2021 | kg14 (Kg14Selection) | partly | not a time-stepped model | d_r, d_k, d_v in the experiments; chosen beta |

Two works cited in the javadoc are not in the collection: Carandini and Heeger 2011 (softmax normalization in Kg14Selection and SoftmaxMasking) and Krotov and Hopfield 2016 (Kg14Selection). The Rosen 1991 that the match javadoc cites is the Fuzzy ART paper, 1.12.275, by Carpenter, Grossberg and Rosen. The record for 1.12.275 says its neural realization is given in a separate 1991 paper, which is not in the collection either. The Grossberg 2014 and Grossberg 2001 names that a text search turns up are substrings of the Kazerounian 2014 and Raizada 2001 citations, not separate citations.

## Package by package

### cortical.kernel

The kernel package rests on the shunting rate and the signal functions in Kazerounian 2014 (1.12.330, eqs 2 and 3, read through Shunt and RateGate), on Grossberg 2011 (1.12.302) and on Raizada 2001 (1.12.354, eqs 19 and 21). The record for 1.12.330 gives no integration method and names E, F, L and H as unprinted. The record for 1.12.302 says the integrator is not printed. The record for 1.12.354 gives equilibrium statements for three stages (retina, layer 6 and layer 4, covering eqs 1, 2, 14, 15, 17 and 18) and no method or step for its other dynamics.

Other collection papers state the same shunting form without being cited here. Cohen and Grossberg 1983 (1.12.272, partly) gives the general shunting class with no constant values and no simulation; its record gives the kind model with the port verdict partly. Grossberg 1982 (1.12.366, partly) prints the gated-dipole rebound and feedback-expectancy equations, with the sigmoid signal fixed as w^2/(1+w^2); the shunting membrane equations are referred to Grossberg 1980, and the short-term memory dynamics are not printed. Grossberg 1988 (1.12.367) collects shunting, automatic gain and sigmoid forms, with most constants unprinted. Grossberg and Mingolla 1985 (1.12.339 and 1.12.360) and Grossberg and Mingolla 1987 (1.12.483) print boundary-contour forms with constants that have no values. Grossberg and Kelly 1999 (1.12.577, partly) prints a binocular shunting form with alpha1, alpha2 and the kernel widths unprinted. Ivey 2011 (1.12.267, partly) and Silver 2011 (1.12.404, partly) use the same general membrane form, the first with an Euler step of 0.005 ms and the second with fourth-order Runge-Kutta and no step stated.

Points to check: 1, 2, 3 and 11 below bear on this package.

### cortical.pathway

The pathway package has the instar and outstar laws, habituative gates, gated dipoles, off-surrounds, masking and the rate gate. Its citations are Grossberg 1976 Part I (1.12.278, eq 6 for the outstar law), Kazerounian and Grossberg 2014 (1.12.330, eq 12 for the instar law), Grossberg and Pearson 2008 (1.12.454, the LIST PARSE laws) and Grossberg and Kazerounian 2011 (1.12.302, for the masking term). Grossberg 1976 Part I and Grossberg and Pearson 2008 both have records that report constants or integrator details missing. The outstar law in lamina is marked as inferred under RDR-104 (OutstarLaw, Gap 1).

Other collection papers define these terms. Grossberg 1976 Part II (1.12.286, partly) gives a feedback and expectation form with its constants A through eps unvalued. Grossberg 1987 (1.12.399, partly) gives the instar and outstar chain for serial order with its constants unvalued and no integrator named. Grossberg 1984 (1.12.297, not a model) describes a masking field and an adaptive filter in words, without equations. Cohen and Grossberg 1986 (1.12.303, partly) and Cohen and Grossberg 1987 (1.12.322, partly) give the masking field; the 1987 record says A25 and A21 disagree on whether the overlap uses a union or an intersection, and that the integration scheme is singular, with epsilon set to zero until short-term memory is near equilibrium. Grossberg and Stone 1986 (1.12.335, no) prints the LTM learning law as its Equation 1, with the rate alpha unvalued and beta set to 1 for simplicity. Grossberg 2021 (1.12.368, partly) prints the habituative gate and LTM laws in a figure, with constants unvalued. Gorchetchnikov, Versace and Hasselmo 2005 (1.12.262, partly) gives a local spike-timing rule with its gating forms.

Points to check: 4 and 18.

### cortical.layer

The layer package holds the role kernels for layer 6, layer 4 and layers 2/3. It rests on Grossberg and Pearson 2008 (1.12.454, layer 4 and layer 6 working memory), on Raizada 2001 (1.12.354, layers 6, 4 and 2/3 in V1 and V2) and on Ross 2000 (1.12.440, layers 6, 4 and 2/3 in the same LAMINART family).

Other collection papers define the same layer roles without equations. Grossberg 2007 (1.12.344, not a model) and Grossberg 2021 (1.12.287, not a model) give the laminar wiring of layers 6, 4 and 2/3, with the folded feedback loop and the layer 6 to layer 4 on-center off-surround, and print no equations or constants. Grossberg 2021 (1.12.301, not a model) gives the canonical circuit in words. Grossberg 1998 (1.12.439, not a model) and Grossberg 2001 (1.12.481, not a model) state the same roles with no kernel or gain printed. Grossberg and Versace 2008 (1.12.348, partly) puts the laminar roles into a spiking network with no integrator stated. Yazdanbakhsh and Grossberg 2004 (1.12.298, partly) gives a forward Euler integration with dt = 0.0002 s for the whole ring model, with the summation half-width not printed.

Points to check: 11 and 17.

### cortical.module

The module package is the state slab and the projections between areas. The module package's javadoc cites no paper for the state slab or the projections; AlgebraicChain cites Raizada and Grossberg for its layer stage. The collection says nothing about the projection arithmetic. The records for 1.12.344 and 1.12.287, both reviews, describe the feedback and top-down pathways in words, and they give no projection gain.
### cortical.cartword

The cARTWORD assembly rests on Grossberg and Kazerounian 2011 (1.12.302, eqs 4 to 20, cited in CartwordCircuit). The record reports that the integration method, step, initial state and the time unit that maps dimensionless rates to milliseconds are not printed. It also reports that the input pulse height is read from the INPUT axes of Figs. 5 and 6 (page 11) as about 0.1, and that the membrane constants of Eqs (1) to (3), including A, B and C of Eq. (3), are not printed. RDR-093 (OR-4) fixes the integration at explicit Euler with dt 0.0025 and records the earlier dt 0.005 as superseded, and the cartword departures (Departures.java, D1 and D3) change the item term of eq 17 from the printed identity.

Other papers define the same phonemic and word mechanisms. Grossberg and Kazerounian 2016 (1.12.316, not a model) is a reply that restates the cARTWORD macrocircuit, reprinted as its Fig. 1b, with layers and connection types, and gives no rate equations or weights. Grossberg, Boardman and Cohen 1997 (1.12.311, partly) gives ARTPHONE, with a fourth-order Runge-Kutta method and a step of 0.1 that has no unit. Grossberg and Myers 1999 (1.12.460 and 1.12.389, partly) gives ARTWORD, with second-order Runge-Kutta and an adaptive step; the record for 1.12.460 says it is a 1999 technical report. Boardman et al. 1999 (1.12.585, partly) gives PHONET with the integration in closed form and no integrator. Grossberg 2003 (1.12.356) is listed as not a model.

Points to check: 1 and 7.

### cortical.listparse

The LIST PARSE package rests on Grossberg and Pearson 2008 (1.12.454, cited in lamina as Pearson 2008: the masking field, the working memory, the performance and motor circuits, the laws in A.3 and A.7) and on Grossberg and Repin 2003 (1.12.346, cited as Repin 2003: the rank map and the SpaN front end). The 1.12.454 record gives the port verdict as partly, because C_m, gamma_leak, gamma_excit, gamma_inhib and the integration step are not printed. The record gives the Runge-Kutta method, which lamina does not use (point 4).

Other collection papers define the same list and sequence mechanisms. Silver et al. 2011 (1.12.404, partly) is the item-order-rank working memory with lisTELOS; the record gives the integration step, the initial state of the free populations, the noise seed and the trial count as unprinted, and A and B of Equation 1 as unvalued. Bradski et al. 1992 (1.12.256, partly) and Bradski et al. 1994 (1.12.271, partly) give STORE models; 1.12.256 gives the threshold T of its feedforward term A[r - T]+ (Figure 4) no definition or value. Grossberg and Pearson 2006 (1.12.398 and 1.12.455, partly) are two records of the same work as 1.12.454 under the 2006 date. Bullock and Grossberg 1988 (1.12.363, partly) gives VITE and PUP; the PUP constants and the Fitts's law constants are unvalued, and the position integrator in lamina's PresentPosition follows the form that Grossberg and Pearson 2008 (A.7) gives. Ivey et al. 2011 (1.12.267, partly) and Grossberg 2021 (1.12.368, partly) concern sequencing and navigation with no list-chunk constants. Grossberg 2021 (1.12.305, not a model) is the prefrontal chapter, which uses list chunks and masking fields in words and prints no equations or parameter values.

Points to check: 4, 5, 6, 22 and 23.

### cortical.kg14

The KG14 package rests on Kazerounian 2014 (1.12.330, eqs 2, 3, 6 and 7, pp. 9 to 11, Frontiers in Psychology 5:1053), on Grossberg 1999 (1.12.460 and 1.12.389, cited for the ARTWORD gate in Kg14Gates, eq A5), and on Ramsauer 2021 (1.89.9, cited for the modern Hopfield selection rule in Kg14Selection). The 1.12.330 record reports that E, F, L and H are not printed, which is consistent with lamina's comment that they are calibrated on the probe. It also reports a conflict on the input gain (0.01 in eq 2, 0.1 in the text on p. 10). Lamina takes 0.01 and calls the other figure a misprint (points 2 and 3).

Other collection papers define the masking field and the item store. Cohen and Grossberg 1986 (1.12.303) and 1987 (1.12.322) give masking fields with integration not stated. Grossberg 1984 (1.12.297) and Grossberg and Stone 1986 (1.12.335) describe the masking field in words. The STORE records and the item-order-rank record (1.12.404, above) are the other item-store models.

Points to check: 2, 3 and 25.

### cortical.laminart

The LAMINART package rests on Raizada 2001 (1.12.354, the main circuit; the second copy 1.12.456 has the same title under 2000), on Bhatt 2007 (1.12.359, the orientation part and the A.28 competition), on Li 1998 (1.12.470, the A.6 pool), on Ross 2000 (1.12.440, the layer structure) and on Grossberg and Huang 2008 (1.12.329, the long-to-short axis ratio of the oriented kernel in ARTSCENE eq 7, cited as 2009 in the code).

Other collection papers define the same bipole, folded feedback and layer 6 to layer 4 mechanisms without being cited here. Grossberg and Raizada 2000 (1.12.422, partly) gives a fourth-order Runge-Kutta integration to equilibrium, with the kernels W+, W- and H in figures only. Grossberg and Raizada 1999 (1.12.457) is the same work under a different date. Raizada and Grossberg (2001; 1.12.461, 1.12.500 and 1.12.528) are review and theory papers, all three not a model; 1.12.461 records no cell equations. Grossberg and Williamson 2000 and 2001 (1.12.304, 1.12.458, 1.12.502) model how horizontal and interlaminar connections develop, with a fourth-order Runge-Kutta method and no time step printed, and the clarity scale endpoints Cmax and Cmin unvalued. Grossberg 2001 (1.12.481, not a model) gives the matching rule and the folded feedback with no equations. Yazdanbakhsh and Grossberg 2004 (1.12.298) and Léveillé et al. 2010 (1.12.476, partly, with g_K and g_Na unprinted) are spiking or synchronization versions. Grossberg and Howe 2002 (1.12.436, partly) gives the stereo LAMINART with the Euler step for A.15 not printed. Li and Dayan 1998 (1.12.473) and Li 2000 (1.12.471) are partly records on V1 networks: asymmetrical and symmetrical networks, and pre-attentive segmentation. Grossberg and Yazdanbakhsh 2005 (1.12.353, partly) integrates some stages with forward Euler in Matlab and solves the rest at equilibrium.

Points to check: 11 through 17, and 21.

### cortical.lightness

The lightness package rests on Hong 2004 (1.12.306, the retinal and contrast stages, BHLAW, and the anchoring) and on Grossberg and Hong (1.12.383, the anchoring and the surface stages).

Other collection papers define the same lightness mechanisms. Land 1971 (1.12.566, partly) and Gilchrist 1999 (1.12.567, partly) are lightness theories by other authors. Grossberg and Kelly 1999 (1.12.577, partly) gives a binocular brightness form with alpha1 and alpha2 unprinted. Grossberg 1987 gives the brightness stages in words, with no numbered equations: 1.12.337 (Part I, monocular) and 1.12.364 (Part II, binocular), both not a model. Grossberg and Mingolla 1987 (1.12.483, partly) prints the boundary-contour system with 19 named constants unvalued and describes the surface stages in words. Kelly and Grossberg (1.12.334, not a model) describes 3-D surface lightness in words, with no printed model equations. Grossberg 2021 (1.12.352, not a model) covers lightness and filling-in.

Points to check: 9 and 10.

### cortical.fillingin

The filling-in package rests on Fang and Grossberg (1.12.437, the diffusion equations 4 and 5 and the boundary gate), on Grossberg and Todorovic 1988 (1.12.469, cited as the brightness model in BoundaryGate), on Hong 2004 (1.12.306, LightnessBoundary), on Grossberg and Hong (1.12.383, SurfaceLightness) and on Grossberg and Huang 2008 (1.12.329, cited in the laminart package for the ARTSCENE eq 7 axis ratio).

Other collection papers define boundary-gated filling-in. Grossberg 2000 (1.12.493, not a model) gives the boundary-gated filling-in with no equations or parameters. Pinna and Grossberg 2005 (1.12.281, not a model) gives a watercolour account on the FACADE model, in words. Grossberg, Kuhlmann and Mingolla 2007 (1.12.361, partly) gives a FIDO diffusion with the time step and solver not stated. Grossberg and Yazdanbakhsh 2005 (1.12.353, partly) gives filling-in in a C++ MEX file, iterated to equilibrium. Grossberg 2016 (1.12.524, not a model) gives figure-ground separation in words, with no model equations printed; its two disparity constants appear in figure captions only. Mingolla, Ross and Grossberg 1999 (1.12.484, partly) applies boundary and surface enhancement to radar images.

Points to check: 8, 10 and 21.

### cortical.match

The match package rests on Carpenter 1987 (1.89.21, ART 1: the commitment and the search), Carpenter 1991 (1.12.275, Fuzzy ART: the choice, vigilance, reset and learning rules), Grossberg 1997 (1.12.311, ARTPHONE: the match and the reset of MatchParams) and Grossberg 1999 (1.12.460 and 1.12.389, the ARTWORD gate and the nonspecific arousal of the 1999 preprint).

Other collection papers define ART matching. Carpenter 1987 (1.89.25, ART 2) and Carpenter and Grossberg 1990 (1.89.22, ART 3) are the neighbouring search rules. Their records print no value for ART 2's epsilon, A, D or N, or for ART 3's A, B or eps. Carpenter 1991 (1.12.315, ARTMAP) and Carpenter 1992 (1.12.254 and 1.89.35, Fuzzy ARTMAP) are classifier architectures; none of them has a port verdict of "yes": 1.12.315 and 1.89.35 are partly, and 1.12.254 is no. Carpenter and Grossberg 2009 (1.12.312) and 2014 (1.12.290), with 1.12.309, and Grossberg 2013 (1.12.373) are reviews of ART. Grossberg 1976 Part II (1.12.286, partly) gives an arousal and search form that the match package reads as a match-like test, with its constants unvalued. Grossberg 1982 (1.12.366, partly) gives the arousal and reset of the expectation model in words, with the arousal burst amplitude and time course not given.

Points to check: 7, 19, 20 and 24.

### cortical.learning

The learning package holds the record files and the manifest of a learning run. Its citations for the laws are Grossberg 2008 (1.12.454, the instar and outstar laws of LIST PARSE), Grossberg 1976 Part I (1.12.278, eq 6) and Kazerounian 2014 (1.12.330, eq 12 for the instar law and eq 11 for the supervised reset). The learning laws themselves are in the pathway package.

Other collection papers define learning laws without being cited here. Grossberg 1976 Part II (1.12.286, partly) gives feedback learning gated by the V2 short-term memory. Grossberg 1987 (1.12.399) and Grossberg and Stone 1986 (1.12.335) give LTM invariance and an LTM learning rule, with the constants unvalued. Gorchetchnikov et al. 2005 (1.12.262, partly) gives a spike-timing rule. Grossberg 2018 (1.12.379, not a model) is on credit assignment and category learning. Grossberg and Williamson 2001 (1.12.304 and 1.12.502) give the developmental learning of the horizontal connections with the time step unprinted. Franklin and Grossberg 2017 (1.12.381, partly) is on adaptively timed conditioning and consolidation.

Points to check: 4 and 18.

## Points to check on the page

Each item is a place where a record states something different from lamina's code or an RDR. Lamina's choice is given where the code or RDR records it. None of these is judged here; the page decides.

1. cARTWORD (1.12.302): the record says the integrator, step and initial state are not printed and gives no time unit. RDR-093 records explicit Euler at dt 0.0025 (OR-4) and an earlier dt 0.005, and the cartword code's departures (D1 and D3, Departures.java) change the printed identity item term of eq 17. Check eq 17 on the page and the page's time unit.
2. KG14 input gain (1.12.330): the record reports 0.01 in eq 2 and 0.1 on p. 10. Kg14Params (line 20) takes 0.01 and calls the 0.1 a misprint, measure 4. Check both values against the page.
3. KG14 integration (1.12.330): the record reports no integration method or step. Lamina runs explicit Euler at dt 2^-8 chosen by the RDR-094 rule (RDR-094, line 252). Check whether the page says anything about step size that the record missed. The paper counts five simulation time steps after selection (p. 9) and does not equate a step with a time unit.
4. LIST PARSE integration (1.12.454): the record reports a fourth-order Runge-Kutta method implemented in C++, stated on p. 97. The code uses simultaneous explicit Euler at 20,000 steps per unit, dt 5e-5 (ListParseProtocol, marked engineering), as RDR-094 records. Check the p. 97 statement and whether it refers to the authors' simulator rather than the printed model.
5. LIST PARSE b (1.12.454): the record reports b = 0.7 in eq 3 and A.3 and 0.2 in Table 3, and a conflict between b = 2.3 in A.3 and 2 in Section 5.11 for the monkey. Lamina keeps 0.7 for eq 3 and 0.2 for Table 3 (ListParseParams, lines 42 and 43). The monkey value was not checked in lamina.
6. LIST PARSE time unit (1.12.454): the paper sets one simulation unit at 100 ms, and item pulses last one unit (pp. 38, 53, 97). ListParseProtocol's time mapping was not checked against this.
7. ARTPHONE and ARTWORD integration (1.12.311 and 1.12.460): the records give fourth-order Runge-Kutta with step 0.1 (no unit) and second-order adaptive Runge-Kutta. The match package (Commitment, MatchReset) and the Kg14Gates eq A5 use explicit Euler, and the match code describes an exact relaxation for the slow law (Commitment, lines 38 and 39). Check which method and step the cited equations assume.
8. Fang and Grossberg (1.12.437, year not stated in the extracted text): the record says the filling-in stages use Euler's method and gives no step size, and that phi_z is only "much less than 1". Lamina's production step is implicit backward Euler solved by conjugate gradient, with forward Euler kept as the reference (SurfaceFillIn, class note and stepExplicit). The value of phi_z in FillingInParams was not checked.
9. Hong 2004 (1.12.306): the record says the integration method, step, iteration count and anchoring stopping rule are not printed on pp. 13 to 20. Lamina uses forward Euler for the photoreceptor and BHLAW stages and backward Euler pseudo-time for the horizontal cells (HorizontalCellNetwork, departure D2). The record notes a steady-state shortcut on p. 18.
10. Grossberg 2006 (1.12.383): the record says tau_H appears only as a symbol (A47, p. 42), B_s has no number, and A47 to A49 are replaced by A53 in the simulations, so the anchoring path is not settled. Lamina cites this paper in SurfaceLightness. Check which anchoring equations that class implements, and against BhlawAnchoring, which implements the printed system of Hong 2004.
11. Raizada 2001 (1.12.354), layer numbering: the record places the retina at eqs 1 and 2, solved at equilibrium, and calls the layer 4 cells "spiny stellates" (eq 17). The LGN in lamina is eqs 4 to 7 and is an integrated population (LaminartFrontEnd, line 24), and lamina calls the layer 4 cells pyramids (RDR-095, Step 3). Check the equation numbers and the cell names on the page.
12. Raizada 2001 (1.12.354), V2 scaling: the record says the text conflicts (PDF p. 26, printed p. 25, says the V2 equations and parameters are the same as V1's; PDF p. 27, printed p. 26, says V2's T+ is 0.625 times V1's). Lamina uses 0.625 (LaminartCircuit, line 30). Check PDF pp. 26 and 27.
13. Raizada 2001 (1.12.354), kernels: the record says W+, W-, H and V2 H appear only as colour-bar figures. Lamina builds the bipole H from the centre column of the vertical plane in Fig 8 (LaminartOrientations, line 173). The record's reading and the figure reading should be compared directly.
14. Raizada 2001 duplicates: 1.12.354 (2001) and 1.12.456 (catalogued 2000) carry the same title. The code does not say which copy it cites.
15. Bhatt 2007 (1.12.359): the record says the bipole (A.21), filling-in (A.31) and surface attention (A.33) stages were integrated with an adaptive ode23 in Matlab, the rest at equilibrium, and that the right bipole half-kernel of A.23 is not printed (the mirror form is an assumption). Lamina runs one global explicit Euler step for all integrated populations (RDR-095, line 163, dt 0.1). Check which stages of the orientation part lamina uses and the half-kernel form.
16. Li 1998 (1.12.470): the record says the numerator set S in A.6 is not defined, and that the denominator set S_i is the grid points no more than two grid distances from i (A.6, PDF p. 32, printed p. 934). The page image confirms both. Lamina's pool uses a radius of 2 (LaminartCircuit, line 66, marked engineering). Check that line 66 matches the S_i neighbourhood on PDF p. 32.
17. Ross 2000 (1.12.440): the record gives an equilibrium cycle through LGN, layer 6, layer 4 and layer 2/3, stopped when no activation changes by more than 10%, and says layer 6 in its eq 27 has no shunt constants. Lamina's LAMINART stops on a rate tolerance on |dz|/dt (LaminartBoundary) and layer 6 eq 14 has shunt constants (RDR-095). Check whether the two layer 6 forms are the same equation.
18. Grossberg 1976 Part I (1.12.278): the record says A, B, eps, Gamma and alpha have no values on any page. Lamina's OutstarLaw is marked as inferred under RDR-104 (Gap 1). Check which constants the outstar law takes and where they come from.
19. Carpenter 1987 (1.89.21): the record says no value is printed for K, L, D1, D2, A1, B1, C1, epsilon, M or N, and no integration scheme is stated. Commitment cites this paper as the ART 1 commitment, and Carpenter 1987 (1.89.25, ART 2) has the same year. The javadoc does not say which of the two is meant.
20. Carpenter 1991 (1.12.275): the record says the neural realization is in a separate 1991 paper, not in the collection, and gives gamma (eq 9, where only gamma > 0 is printed) and theta (eq 51) with no values. Lamina cites this paper for commitment and reset (CommitParams, Commitment, MatchReset). Check where lamina's constants come from.
21. Grossberg and Huang (1.12.329): the record dates the paper 2008, the text's acceptance year (2 March 2008); the title page prints no year, and the catalog gives 2009, which the code cites for the ratio of eq 7 (ALONG_RATIO = 3, LaminartFrontEnd, line 51). The printed variances of eq 7 (short axis 1/4, 1, 2, 3; long axis 3/4, 3, 6, 9) give a long-to-short ratio of 3, so the constant matches the page. The record gives no integrator for eqs 2, 6 and 12.
22. Grossberg and Repin 2003 (1.12.346): the record says the threshold Th and t_fixed differ between the figure captions and Appendix A, and that the thresholded quantity differs between them. RankMap uses the equilibrium of eq A6, and the RankParams constants are marked engineering. Check A6 and the threshold on the page.
23. Pearson records: 1.12.454 (2008) and 1.12.398 and 1.12.455 (both 2006) have the same title. Lamina cites "Pearson 2008" and does not say which version carries the figures and tables it uses (A.3, A.7, Table 3).
24. Grossberg and Myers (1.12.460 and 1.12.389): 1.12.460 is Boston University technical report CAS/CNS-TR-99-001, dated January 1999 and revised October 1999 (the cover prints CAS/CNS-1999-001, and the title page prints CAS/CNS-TR-99-001 with the revision date). Kg14Gates cites the 2000 journal version and MatchReset cites a 1999 preprint, pages 13 to 14. Check which version the code's citations and page numbers refer to.
25. Ramsauer (1.89.9): the record dates the paper 2021. Kg14Selection cites "Ramsauer 2020" and "ICLR 2021". Check the year of record.

## Published models in the collection that lamina has not ported

The table takes named neural models in the laminar, boundary, list and sequence families, plus the motor and navigation models that the list and laminar packages border on. Classifier variants of ART (ARTMAP, Fuzzy ARTMAP and their descendants) are left out, since no lamina package implements a classifier. The table gives the port verdict in each record and what the record says blocks a port. The last column names the lamina package nearest to the model. None of these models is ported as a whole. Some of their parts are: LIST PARSE (1.12.454), cARTWORD (1.12.302), KG14 (1.12.330), LAMINART (1.12.354), the filling-in stages (1.12.437) and the lightness front end (1.12.306) are ported in part, and RankMap follows Grossberg and Repin 2003 (1.12.346).

| Model (work, tumbler) | Port verdict | What the record says blocks a port | Nearest lamina package |
|---|---|---|---|
| START, Grossberg and Merrill 1992 (1.12.349) | partly | mu in eq 2 is not printed; delta in Fig 9 is ambiguous; the integrator is LSODA | pathway |
| VITE and PUP, Bullock 1988 (1.12.363) | partly | PUP constants and Fitts's law constants are unvalued; simulations name no integrator. The VITE position integrator is partly carried by PresentPosition, which follows Grossberg and Pearson 2008 (1.12.454, A.7) | listparse |
| Item-order-rank working memory and lisTELOS, Silver 2011 (1.12.404) | partly | integration step not stated; many parameters are unprinted; index conflicts in eqs 5, 12, 24, 27 and 39 (sums print i or lack j or k) | listparse |
| Spatial lookahead planning, Ivey 2011 (1.12.267) | partly | grid size and cell scale per task not printed; obstacle layouts given only as images; neighbourhood size unstated | fillingin (boundary-gated diffusion) |
| Masking fields, Cohen 1987 (1.12.322) | partly | integration scheme and step not stated; A21 and A25 disagree on union or intersection; alpha unprinted | kg14 |
| Speech and language coding, Cohen 1986 (1.12.303) | partly | integration not stated; V+ and V- unprinted; the capacitance C of eq 2 unprinted (the appendix C is a different constant) | kg14 |
| STORE 0 to 3, Bradski 1992 and 1994 (1.12.256, 1.12.271) | partly | 1.12.271: no integrator or step; 1.12.256: eq 6 cannot be integrated as printed; in both, the winner-take-all threshold T and the distribution of random strengths are unprinted | kg14 (STORE 2 item store is the 2014 field) |
| ARTSCENE, Grossberg 2008 (1.12.329) | partly | integrator, step, time to steady state and seed unprinted; only eq 7's ratio is borrowed | laminart |
| ARTPHONE, Grossberg 1997 (1.12.311) | partly | epsilon (eq 10) and input amplitude unprinted; the step of 0.1 has no unit | match |
| PHONET, Boardman 1999 (1.12.585) | partly | input map given only at the endpoints of the Schwab series; the sign of eq 12 is printed as a leading minus, which conflicts with a cumulative Gaussian | none |
| SOVEREIGN, Gnadt 2007 (1.12.400) | partly | epsilon in eq 113 unvalued; eq 120 prints no value for A_2 (eq 58 gives A_2 = 1); drive and reward magnitudes not printed | none |
| Synchronization of grouping, Yazdanbakhsh 2004 (1.12.298) | partly | summation half-width M unprinted; eq 5 sum conflicts with the appendix; forward Euler dt 0.0002 s | laminart |
| sLAMINART spiking, Léveillé 2010 (1.12.476) | partly | g_K, g_Na, E_K and E_Na unprinted; integrator not named | laminart |
| Spikes and attentive learning in laminar thalamocortical circuits, Grossberg 2008 (1.12.348) | partly | maximal conductances and projection weights unprinted; no integrator stated | laminart |
| Laminar development of horizontal connections, Grossberg and Williamson 2001 (1.12.502, 1.12.304) | partly | Cmax and Cmin unvalued; Runge-Kutta step not printed | laminart |
| Binocular brightness, Grossberg and Kelly 1999 (1.12.577) | partly | alpha1, alpha2 and Gamma unprinted; integration method not stated | lightness |
| Stereopsis and 3-D surface, Cao 2004 (1.12.387) | partly | delta_I, epsilon and the constants of A2 unvalued; some stages without steady states | laminart and fillingin |
| 3D LAMINART stereo, Grossberg 2002 (1.12.436) | partly | Euler step for A15 unprinted; Y^H and Y^V in A20 to A23 defined nowhere | laminart |
| 3-D shape from texture, Grossberg 2007 (1.12.361) | partly | FIDO time step, solver and edge treatment not stated; tolerance unprinted | fillingin |
| Figure-ground and V2, Grossberg 2016 (1.12.524) | not a model | no model equations are printed; the disparity circuit, surface contour network, bipole grouping, FIDO filling-in and layer 6-to-4 network are described in words, and two parameters appear in figure captions only | laminart |
| BCS and FCS, Grossberg and Mingolla 1985 and 1987 (1.12.339, 1.12.360, 1.12.483) and Grossberg 1987 (1.12.337) | partly for 1.12.339, 1.12.360 and 1.12.483; not a model for 1.12.337 | constants unvalued; no integrator stated; for 1.12.337 the OC filter, push-pull stage and syncytial diffusion have no equations | fillingin |
| Watercolour and FACADE, Pinna 2005 (1.12.281) | not a model | model stated in words only; no equations or parameter set | fillingin |
| Gated dipole and expectation, Grossberg 1982 (1.12.366) | partly | no differential equations for short-term memory, the transmitter or the LTM laws are printed; they are stated in words or referred to earlier papers; A, B, alpha, c and QT have no value, and no numerical method is stated | pathway |
| Serial order, Grossberg 1987 (1.12.399) | partly | constants A, B, C, D and E unvalued; no integrator named | pathway and listparse |
| Unitization and masking, Grossberg 1984 (1.12.297) | not a model | no equations, kernels or constants | kg14 and listparse |
| Word recognition and recall, Grossberg and Stone 1986 (1.12.335) | no | stage equations are described in words and never written as differential equations; alpha, lambda, d and QT are unvalued | match and kg14 |
| Expectation and feedback, Grossberg 1976 Part II (1.12.286) | partly | constants A through eps unvalued; signal functions f, f1, f2 and h3 have no form; h and h1 have only an example | match and pathway |

Five records carry the verdict "yes": Biased ART (1.12.374), a Purkinje cell glutamate receptor model (1.12.409), Hong 2004 (1.12.306), distributed ART learning (1.89.23) and Land's lightness and Retinex theory (1.12.566). None of them is a list or laminar model in this table. LIST PARSE (1.12.454), Self-Supervised ARTMAP (1.12.375) and Fuzzy ARTMAP (1.89.35) are all "partly". The verdicts in the table ("partly", "no" and "not a model") are the records' own labels, and they do not reflect lamina's status.

Scope of this note: the records and notes were read for the papers named above; the RDRs were read at the lines that the code cites or that bear on integration (RDR-093, RDR-094, RDR-095); RDR-099, RDR-100, RDR-102 to RDR-105 were not read in full, so points that rest on them are limited to what the code cites. Page images were checked for the equation and value statements about 1.12.298, 1.12.585, 1.12.349, 1.12.322, 1.12.400, 1.12.303, 1.12.363 and 1.12.311.
