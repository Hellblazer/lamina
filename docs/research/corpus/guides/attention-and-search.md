# Attention and search: a family guide

## Scope

The family holds 58 papers, from Grossberg 1982 (1.12.366) to Grossberg 2025 (1.12.321). One entry has no year: Grossberg (1.89.17, a theory chapter from the book Attention, Reinforcement and Discrimination). Most papers are by Stephen Grossberg, alone or with coauthors such as Raizada, Bullock, Mingolla, Carpenter, Versace and Pilly. Some papers come from outside the Grossberg school and are kept for comparison: Desimone and Duncan 1995 (1.12.573), Roelfsema, Lamme and Spekreijse 1998 (1.12.444, and the same letter again in the three-letter PDF 1.12.557), Li 2000 (1.12.471), Lee and Maunsell 2009 (1.12.510), Clark 2013 (1.12.393), Roelfsema and de Lange 2016 (1.12.570), Mishchenko 2017 (1.12.274) and van Kerkoerle, Self and Roelfsema 2017 (1.12.514). Dresp and Grossberg 1999 (1.12.485) is an experiment on spatial facilitation, not a model. Mundhenk and Itti 2005 (1.12.488) fits a contour-integration saliency model, CINNIC, to one observer's flanker data from Polat and Sagi, and reports that the top five salient points of Make Snake images lie on the embedded contour far more often than chance (pp. 13 and 16). Piëch et al. 2013 (1.12.489) models V1 as excitatory-inhibitory node pairs whose long-range contextual interaction is changed by a top-down feedback gain under an attentional envelope (pp. 4 and 7). Van Bergen and Kriegeskorte 2020 (1.12.534) is a review that argues recurrence is central to visual inference and cites top-down attention and expectation as feedback effects (p. 5); it prints no model equations and carries the verdict not-a-model.

The topics are visual attention and perceptual grouping in V1 and V2 (1998 to 2001), the attentional and resonance theory of ART as a theory of conscious states (1999 onward), the ARTSCAN family of object and scene search (2008 to 2021), and several architectures beyond vision: TELOS for saccades (Brown, Bullock and Grossberg 2003, 1.12.388), MOTIVATOR for cognitive-emotional learning (Dranias, Grossberg and Bullock 2007, 1.12.395), SOVEREIGN for embodied navigation (Gnadt and Grossberg 2007, 1.12.400), and pART for prefrontal cortex (Grossberg 2018, 1.12.379). The years run from 1982 to 2025.

The port verdicts are 26 partly, 6 no and 26 not-a-model. The partly verdicts are listed with their blockers below.

## How the models developed

The sequence below runs roughly in order of publication. Each step names what was added and where it is first stated.

1. Grossberg 1982 (1.12.366) splits short-term from long-term memory into an attentional subsystem and an orienting subsystem. It has no simulation, and its dynamic equations are referred to Grossberg 1980, 1981b and 1982a.
2. Grossberg 1984 (1.12.297) adds unitization and a masking field over sublist representations to explain the word length effect, which Grossberg 1978a had predicted (the word length effect is on pp. 1 to 2 and 18 to 19; the masking field on pp. 3 to 4). It has no numbered model equations.
3. Grossberg 1994 (1.12.487) gives FACADE, a qualitative account of 3-D vision and figure-ground separation. It prints no equations.
4. Grossberg 1998 (1.12.439) is the first statement of folded feedback: layer 2/3 activity returns to layer 6 and then to layer 4 through an on-center off-surround, so grouping can prime its own attention (p. 19). It prints no kernel or constant, and its verdict is not-a-model.
5. Grossberg 1999 (1.12.365) restates ART as an account of stable learning and conscious states (p. 3) and proposes a layer 6 to layer 4 matching circuit in V1 and V2 (p. 24). It prints no rate or learning equations; its only expressions are two inline conditions, the resonance inequality and the reset condition (p. 30). Its verdict is no.
6. Grossberg and Raizada 1999 (1.12.457) is the first formal laminar V1 and V2 model in the family. It gives the attention route as a subthreshold on-center with a divisive off-surround (p. 5), a layer 2/3 collinear grouping threshold of 0.2, and an integration by fourth-order Runge-Kutta (p. 16). Three simulations are shown: Reynolds et al. 1999 (p. 6), Roelfsema et al. 1998 (p. 14) and Polat et al. 1998 (Figure 1c).
7. Grossberg and Raizada 2000 (1.12.422) is the published form of 1.12.457. It gives 23 numbered equations, and it simulates Polat et al. 1998, which the paper calls the only run with the full V1 and V2 network (Figs 1c and 7).
8. Raizada and Grossberg 2000 (1.12.456) and Raizada and Grossberg 2001 (1.12.354) are the same LAMINART model in two catalog entries with the same title. They add attention on layer 6 and a second attentional input on layer 2/3 through layer 1 (1.12.354). The LAMINART equations for retina, layer 6 and layer 4 are solved at equilibrium (1.12.354). Five published effects are simulated, and the blob-stream filling-in of surface brightness and colour is stated as not simulated.
9. Raizada and Grossberg 2001 (1.12.461 and 1.12.500) and Grossberg 2001 (1.12.481) are theory and review papers. They propose that folded feedback may generalize to other cortical areas, and they give no cell equations.
10. Brown, Bullock and Grossberg 2003 (1.12.388) moves the laminar method to saccades. TELOS has 56 numbered equations and is integrated by RK4 (p. 26). It is not a visual attention model.
11. Grossberg 2003 (1.12.477) adds a 3D stage to LAMINART: layer 3B binocular balance, a V2 disparity filter and V4 filling-in (PDF pp. 31 to 37). It proposes outward layer 5-to-6 connections (PDF pp. 47 to 48), which are not simulated.
12. The 2005 to 2007 papers restate the same circuit and add other models. Grossberg 2005 (1.12.266) restates the ART Matching Rule and its top-down on-center off-surround circuit, citing LAMINART and SOS, and Grossberg 2006 (1.12.414) reviews LAMINART with ARTSCAN, SMART and LIST PARSE. Grossberg and Mingolla 2005 (1.12.401) is a tutorial deck with shunting, bipole and LAMINART equations whose constants are not given. Grossberg 2007 (1.12.320) covers ART, LAMINART and SMART in prose with no equations, and Grossberg 2007 (1.12.344) reviews ART, LAMINART and SMART and adds 3D LAMINART and LIST PARSE.
13. Bhatt, Carpenter and Grossberg 2007 (1.12.359) gives dARTEX, which extends ARTEX with distributed ART and a layer 6 attentional gain in V1 (p. 29). It has 55 numbered equations.
14. Dranias, Grossberg and Bullock 2007 (1.12.395) gives MOTIVATOR with 46 equations. Gnadt and Grossberg 2007 (1.12.400) joins published circuits into SOVEREIGN. MOTIVATOR's arousal burst follows a dopamine dip, and SOVEREIGN reuses the arousal burst (see the mechanism table).
15. Grossberg and Pilly 2008 (1.12.332) gives MODE, a motion and LIP decision network with Euler integration at 0.001 s (p. 24). Grossberg and Versace 2008 (1.12.348) gives SMART, a spiking thalamocortical model with 33 printed cell equations. Fazl, Grossberg and Mingolla 2008 (1.12.392) gives ARTSCAN, with a surface-based attentional shroud and 48 printed equations.
16. Lee and Maunsell 2009 (1.12.510) gives a normalization account of attention that is not Grossberg's. It says the biased-competition model cannot explain its correlation data (page 9), and it contrasts its account with the specific biased-competition model of Reynolds and Chelazzi 2004, which shares divisive normalization but does not treat sensory normalization as central.
17. Cao, Grossberg and Markowitz 2011 (1.12.501) extends ARTSCAN to position invariance as pARTSCAN. Foley, Grossberg and Mingolla 2012 (1.12.499) gives dARTSCAN for multifocal attention, with 42 numbered equations.
18. Grossberg 2013 (1.12.373) reviews ART across modal architectures and lists four general laws (Eqs. 1 to 4). Clark 2013 (1.12.393) is a predictive-processing target article with no equations, and Carpenter and Grossberg 2014 (1.12.290) is an encyclopedia entry on ART.
19. From 2015 the family moves to 3D ARTSCAN (Grossberg et al. 2015, 1.12.527), to the pART architecture for prefrontal cortex (Grossberg 2018, 1.12.379; Grossberg 2021, 1.12.305), to SOVEREIGN2 (Grossberg 2019, 1.12.341), and to a set of 2021 papers that restate LAMINART and ARTSCAN (1.12.287, 1.12.301, 1.12.333, 1.12.351, 1.12.376). Grossberg 2025 (1.12.321) closes the family.

## Mechanisms and where each is defined

Folded feedback from layer 6 to layer 4 through a subthreshold on-center off-surround. It is first stated in outline in Grossberg 1998 (1.12.439, pp. 12 and 19). Grossberg and Raizada 1999 (1.12.457, p. 5) give it its laminar role, and Raizada and Grossberg 2000 (1.12.456, Eqs. 15 and 18) give its equilibria. Later papers use it without redefining it.

Layer 2/3 bipole grouping. First in Grossberg 1998 (1.12.439, p. 10). The threshold of 0.2 is in Grossberg and Raizada 1999 (1.12.457).

ART matching rule. First named in this family in Grossberg 1998 (1.12.439, p. 7) and given a fuller statement in Grossberg 1999 (1.12.365, p. 18). The original ART definition, Carpenter and Grossberg 1987a, is in the collection as 1.89.21 but outside this family. Carpenter and Grossberg 1990 (1.89.22, pp. 5 and 7) moves the search after a mismatch into the synapse: bound transmitter is inactivated by a nonspecific reset, so the reset acts between fields rather than shutting off the active category at F2.

Attentional shroud and surface-shroud resonance. Grossberg et al. 2015 (1.12.527, pp. 30 to 31) first uses it as a model term, to pick the next saccade target. Grossberg and Zajac 2017 (1.12.408, p. 32) state it as a hypothesis for conscious seeing. The shroud is defined in equations in Fazl et al. 2008 (1.12.392). Its earlier statement is outside the family. Grossberg 2023 (1.12.313, p. 5) uses the same shroud, carried from PPC through V4, to keep ITa active while view-specific categories are learned.

Habituative transmitter gate and gated dipole. Grossberg et al. 2015 (1.12.527, p. 31) uses the habituative gate. The gated dipole with antagonistic rebound is in Grossberg 2018 (1.12.379, pp. 14 to 15), Grossberg 2021 (1.12.305, p. 11), Grossberg 2021 (1.12.376, p. 4) and Grossberg (1.89.17, p. 9). Grossberg 2021 (1.12.355, pp. 21 to 25) gives the habituative gate in equations, T = Sy with dy/dt = A(B - y) - Sy (Fig. 13.26, p. 22), and the ON and OFF responses of the dipole (Figs. 13.29 and 13.30, pp. 24 and 25).

Gamma and beta oscillations with gated STDP. Grossberg and Versace 2008 (1.12.348, pp. 2 and 20) defines them. Grossberg 2007 (1.12.320, p. 18) and Grossberg 2013 (1.12.373, p. 19) cite them.

Arousal burst after a dopamine dip. MOTIVATOR defines it: a dopamine dip below 0.2 triggers a sixteen-fold arousal burst (Dranias et al. 2007, 1.12.395, p. 54). SOVEREIGN reuses the arousal burst (Gnadt and Grossberg 2007, 1.12.400, pp. 95 and 96), where the arousal thresholds of Eqs. 87 and 88 trigger it. The record for 1.12.400 mentions no dopamine dip. It names CogEM and does not cite 1.12.395, so the link rests on the mechanism name alone.

Masking field and LIST PARSE. The masking field is applied over sublist representations in Grossberg 1984 (1.12.297, pp. 3 to 4), which builds on the masking-field work of Grossberg and Levine 1975 and Grossberg 1978a. Its growth equations are in Cohen and Grossberg 1986 and 1987 (1.12.303 and 1.12.322), which are in the collection, and in Grossberg 1978a, which is not in this family. LIST PARSE appears in Grossberg 2007 (1.12.344, p. 24) and in the pART papers (1.12.379, p. 25).

Shunting on-center off-surround. Grossberg and Mingolla 2005 (1.12.401) gives the shunting equation for one cell on p. 19 and the distance-dependent network equations on p. 24. The shunting and signal forms come from Grossberg 1973 and 1980. The collection has no 1973 entry; its 1980 entry is 1.12.380 (see below).

## Port state

The table lists the 32 papers whose verdict is partly or no. The other 26 carry the verdict not-a-model and are not tabled, because they print no model equations to build. They are Grossberg 1984 (1.12.297), Grossberg 1994 (1.12.487), Grossberg 1998 (1.12.439), Desimone and Duncan 1995 (1.12.573), Roelfsema et al. 1998 (1.12.444 and 1.12.557), Dresp and Grossberg 1999 (1.12.485), Grossberg 2001 (1.12.481), Raizada and Grossberg 2001 (1.12.461 and 1.12.500), Grossberg 2003 (1.12.477), Grossberg 2005 (1.12.266), Grossberg 2006 (1.12.414), Grossberg 2007 (1.12.320 and 1.12.344), Grossberg 2018 (1.12.379), Grossberg 2019 (1.12.341), Grossberg 2021 (1.12.287, 1.12.301, 1.12.305 and 1.12.333), Grossberg and Zajac 2017 (1.12.408), van Kerkoerle et al. 2017 (1.12.514), Roelfsema and de Lange 2016 (1.12.570), Clark 2013 (1.12.393) and Van Bergen and Kriegeskorte 2020 (1.12.534).

| Paper | Verdict | What blocks a port | Where the missing pieces are |
|---|---|---|---|
| Grossberg 1982 (1.12.366) | partly | STM, transmitter and LTM dynamics stated in words or referred to other papers; no quantitative LTM growth rule; values of A, B, alpha, c and the quenching threshold QT unprinted; no numerical method | Grossberg 1980 (1.12.380), 1981a |
| Carpenter and Grossberg 1990 (1.89.22) | partly | A, B and epsilon have no values on any page; the release function f has no printed threshold or slope; the intrafield feedback term is a bracketed placeholder with no formula; Table 2 gives 0.0001 for uncommitted weights and the text gives 0.001 (p. 22) | Values for A, B and epsilon, and a release-function threshold and slope, from outside the paper; Carpenter and Grossberg 1987b (ART 2), whose STM equations the simulations resemble except during reset (p. 22) |
| Grossberg 1999 (1.12.365) | no | no activation, learning or LGN equations; circuits qualitative | Grossberg 1976a, b (1.12.278 and 1.12.286); Carpenter and Grossberg 1987a (1.89.21); Grossberg 1998a (1.12.439) |
| Grossberg and Raizada 1999 (1.12.457) | partly | conductance inputs gamma_excit and gamma_inhib defined only as totals; reversal potentials; membrane constants; kernel strengths; cell counts | the 2000 form (1.12.422); Grossberg and Williamson 1998 (1.12.459) for kernels |
| Grossberg and Raizada 2000 (1.12.422) | partly | step, membrane capacitance and leak, kernel scale factors, grid unprinted; layer 1 to 2/3 route not implemented | Grossberg and Williamson 1998 (1.12.459); Raizada and Grossberg 1999a |
| Raizada and Grossberg 2000 (1.12.456) | partly | W+, W- and H values only as colour-bar ranges (Figs 7, 8); layer 4 delta_C not printed | Grossberg and Williamson (kernels) |
| Li 2000 (1.12.471) | partly | forms of g_x and g_y; alpha_x and alpha_y; kernel forms; integration step | Li 1998a for the full parameter set |
| Raizada and Grossberg 2001 (1.12.354) | partly | W+, W-, H and V2 H values only as colour bars; no integrator or step for the rest; V2 text contradicts itself (pp. 26 and 27) | Grossberg and Williamson (kernels); Raizada and Grossberg 1999a |
| Brown, Bullock and Grossberg 2003 (1.12.388) | partly | RK4 step; initial values of all states and traces; countermanding stop schedule; N and N-bar | not stated in the records |
| Grossberg and Mingolla 2005 (1.12.401) | partly | no constant has a value; sigmoid signal drawn but not written; row 20 prints both terms of the cross-orientation output with the same lower-case index k; spatial kernel of within-orientation competition unstated; image-only runs have no input detail | Grossberg and Howe 2002 (1.12.436); Cao and Grossberg 2005 (1.12.387); Fang and Grossberg 2004, 2005 |
| Mundhenk and Itti 2005 (1.12.488) | partly | Normalisers l_fe and l_fs have no formula, and the sigmoid gain beta (Eq. 12) has no value; the time step and iteration count are not printed; the Eq. 5 sign conflicts with the text, and Eqs. 11a and 11b give a block of width m/4 against the text's one-eighth side | Values for l_fe, l_fs and beta, and a time step and iteration count, chosen from outside the paper; Gabor filter bank parameters and kernel slice weights, which Fig. 5 shows only as drawings |
| Bhatt, Carpenter and Grossberg 2007 (1.12.359) | partly | right bipole half-kernel of A.23; orientation index R in A.39; constant 98 in A.38; A.6 and A.8 do not reconcile | Ross, Grossberg and Mingolla 2000 (1.12.440); Grossberg and Swaminathan 2004 (1.12.397); Gove et al. 1995 (1.12.472) |
| Dranias, Grossberg and Bullock 2007 (1.12.395) | partly | the coefficient of Y in Eq. 16 differs from the text (5 against 4Y); learning rate epsilon, E_inhibit, C_m, g_leak and RHIN weights unprinted; RHIN rule not treated | Carpenter and Grossberg 1991; Brown et al. (1.12.388, year unsettled) |
| Gnadt and Grossberg 2007 (1.12.400) | partly | epsilon in Eq. 113; A_2 in Eq. 120; drive and reward magnitudes; slow LTM rate; burst size Phi; integration step; ERG noise; motor plant heuristic | Gaudiano and Grossberg 1991; Pribe et al. 1997 (1.12.410); Berzhanskaya et al. 2007 (1.12.384) |
| Grossberg and Pilly 2008 (1.12.332) | partly | stimulus generator (dot count, collisions, frames); boundary handling; alpha, beta, gamma, delta in Eq. 8; sigma and theta of the 2002 task | Berzhanskaya et al. 2007 (1.12.384); Chey et al. 1997; Brown et al. (year unsettled) |
| Grossberg and Versace 2008 (1.12.348) | partly | maximal conductances; connection weights; learning rate; Supplementary Table 4; reversal potential (Eq. 20 sets 0 against -49 to -72 mV in text); gating form stated two ways | Supplementary Table 4 (outside the extraction); Hodgkin and Huxley 1952; Traub and Miles 2001; Destexhe 2000 |
| Fazl, Grossberg and Mingolla 2008 (1.12.392) | partly | no integration scheme or step; C_m, E_excit, E_inhib, gamma_leak; gain-field training not described; W^ON index conflict (Eq. 43 against Eq. 47) | Schwartz 1980 for the log-polar form (b = 7, a = 0.3) |
| Lee and Maunsell 2009 (1.12.510) | partly | per-cell u, s, alpha, beta untabulated; spiking threshold unwritten; constant k; optimizer unnamed | Carandini et al. 1997; Britten and Heuer 1999; Heuer and Britten 2002; Albrecht and Hamilton 1982 |
| Cao, Grossberg and Markowitz 2011 (1.12.501) | partly | grid size and kernel extent; normalizing constant N^v; continuous outstar rate a | Fazl, Grossberg and Mingolla 2009 (shroud dynamics; held as 1.12.392) |
| Foley, Grossberg and Mingolla 2012 (1.12.499) | partly | no scheme or step; C_m, gamma_leak, Gaussian widths; Q+ = 5 and Q- = 1 against the text's Q- > Q+ (p. 30); the VGP UFOV value of W is .004 in the text after Eq. 42 (p. 34), where Eq. 42 itself gives W only as a symbol, and .04 in the Fig. 7 caption (p. 20) | Fazl et al. 2009 (1.12.392); Roggeveen et al. 2009 data; Brown and Denney 2007 stimuli |
| Grossberg 2013 (1.12.373) | no | no named model has full equations; constants A, B, D, G, H, K, L, M; vigilance rho; signal functions f_k and g_k | Raizada and Grossberg 2001 (1.12.354); Grossberg and Versace 2008 (1.12.348); Grossberg and Pearson 2008 (1.12.454) |
| Piëch et al. 2013 (1.12.489) | partly | k(g_e) is defined on no page, so the conductance-form feedback relations cannot be implemented as printed; the integrator and step size of the full-network runs are not printed; the set-point matching mechanism is unspecified (p. 7); the stability analysis of the current-based models is in SI Text, not in the paper | A value and definition of k(g_e), and the full-network integrator and step size, from outside the paper; the SI Text stability analysis; an implementation of the set-point rule for Fig. 3D |
| Grossberg et al. 2015 (1.12.527) | partly | delta in the DOOG offset (Eq. 20) not printed; no integration method or step; gain-field weights given only as a learning product | Grossberg and Hong (1.12.383, year not stated in the text; catalog 2006); Raizada and Grossberg 2003 (the Cerebral Cortex paper, held as the 2001 technical-report form in 1.12.461, 1.12.500 and 1.12.528); Cao and Grossberg 2005 (1.12.387) and Cao and Grossberg (1.12.438, year not stated in the text; catalog 2012); Chang et al. 2014 (not in title list); Pouget and Snyder 2000 (not in title list) |
| Mishchenko 2017 (1.12.274) | partly | A_ij has no closed form, so delta E cannot be computed; receptive-field size, phi step, vigilance and thresholds unprinted | Carpenter and Grossberg 1987a (held as 1.89.21, the ART 1 architecture paper) |
| Grossberg 2021 (1.12.355) | partly | no numeric value is printed for the signal function f, the constants A, B and C, or the inputs I, J and Delta I on any of the 37 pages, and f appears only in the linear form f(w) = Cw with C unvalued (pp. 26 and 27); the READ learning laws are stated in words only (pp. 29 to 31); the printed OFF line of Figure 13.33 does not follow from its own setup (p. 26) | Grossberg and Levine 1987 (parameters of the blocking and ISI simulations); Grossberg and Schmajuk 1987 (READ equations and protocol); Grossberg 1968d and 1969b (transmitter equations); Chapter 5, Figure 5.14 (outstar law) |
| Grossberg 2021 (1.12.376) | partly | no equations for cell dynamics, directional competition, MT-MSTv feedback or MODE; constants A, I, T; K; step; seeds; Theorem 2 proof not printed | Grossberg and Rudd 1989, 1992 (not in title list); Chey et al. 1997; Grossberg and Pilly 2008 (1.12.332); Francis and Grossberg 1996 |
| Grossberg 2023 (1.12.313) | no | no adaptive weight, learning law or activation equation is printed, and no parameter value or integration method; the only printed formulas are the unnumbered long-range interaction, sharp-motion rule and input of Figure 4 (p. 8); the macrocircuit is region-level only (Figure 11), with no unit counts or unit-level connectivity; GO and rehearsal-wave dynamics and the reset and shroud rules are not given as functions | Equations and parameters from MODE (Grossberg and Pilly 2008), ARTSCAN Search (Chang, Grossberg and Cao 2014), Item-and-Order working memory (Grossberg and Pearson 2008; Silver et al. 2011) and Fuzzy ARTMAP (Carpenter et al. 1992) |
| Grossberg (1.89.17, undated) | partly | signal function not fixed (p. 13 gives growth conditions only); constants and delays tau, sigma unprinted | not located in any cited work |
| Carpenter and Grossberg 2014 (1.12.290) | no | no dynamic equations for dynamic weights, F2 competition, activity, learning rates or reset timing; no integration method, step size or numerical constants; biased ART and knowledge-discovery modifications described in words only | Carpenter 1997 and 1994 (distributed ART equations, not in this text); Carpenter and Gaddam 2010 (biased ART constants); Amis and Carpenter 2010 (self-supervised ART) |
| Grossberg 2025 (1.12.321) | no | a theory synthesis with no numbered equations, parameter values or simulation protocols; no connection signs or kernels for the ChatSOME stages; no implementation or test on language data | ART and ARTMAP equations (Grossberg 1976a,b, 1978a, 1980, 1987, 1988; Carpenter et al. 1991, 1992); Grossberg 2023 (1.12.313) for the short-utterance model that ChatSOME extends |
| Grossberg (1.12.390, 2021) | no | an expository chapter; the ART matching rule is verbal, with no equation for top-down expectation or mismatch; constants M, eps, shunting constants, signal-function and quenching-threshold values unprinted; no numerical method or step size | Carpenter and Grossberg 1987a (1.89.21, ART 1 equations); Carpenter et al. 1992 (fuzzy ARTMAP); Grossberg and Versace 2008 (1.12.348); Raizada and Grossberg 2001 (1.12.354) |
| Grossberg 2021 (1.12.351) | partly | a review that prints three building-block equations without signal functions f_j, g_j, h_i, connection sets or initial state; no value for any constant; Y and Z not defined separately; external inputs I_i and J_i have no values; vigilance rho has no value | Shunting and LTM equations from Grossberg 1968, 1969 and Carpenter and Grossberg 1987, 1988, 1990 (1.89.21, 1.89.22); dARTEX (1.12.359); Grossberg and Versace 2008 (1.12.348); Fazl, Grossberg and Mingolla 2009 (held as 1.12.392) |

## What the family leans on

Four earlier works are needed most often for equations or values.

Grossberg 1973 and 1980 supply the shunting and signal-function forms used in 1.12.366, 1.12.422, 1.12.354 and 1.12.439. Grossberg 1973 has no entry in the collection. Grossberg 1980 is held as 1.12.380, "How does a brain build a cognitive code?" (Psychological Review, 1980). Author and year match; the citations give no title, so the match rests on those two fields.

Carpenter and Grossberg 1987a supplies the ART match and reset dynamics that 1.12.365, 1.12.274, 1.12.351, 1.12.390 and 1.12.301 rely on. The collection holds it as 1.89.21, under the ART 1 architecture title; 1.89.25 is the ART 2 paper of 1987. The collection holds later ART overviews (1.12.290, 1.12.309, 1.12.312, 1.12.373) and the ARTMAP papers of 1991 and 1992 (1.12.315 and 1.12.254).

Grossberg and Williamson supply the self-organized W+, W-, H and T kernels in 1.12.422, 1.12.456 and 1.12.354. The family cites that paper under four years (1997 in 1.12.439, 1998 in 1.12.422, 2000 in 1.12.456 and 1.12.354, and 2001 in 1.12.461). The collection holds it under 1998 (1.12.459), 2000 (1.12.458) and 2001 (1.12.502 and 1.12.304). The year is not settled, so a kernel cannot yet be traced to one collection entry.

Raizada and Grossberg 2001 (1.12.354) and Grossberg and Raizada 2000 (1.12.422) are in the collection. They are cited for LAMINART in Grossberg 2003 (1.12.477), 2007 (1.12.344) and 2013 (1.12.373).

The collection has no Grossberg and Versace or Fazl entry for 2005 or 2006. Its one Grossberg and Versace entry is 1.12.348 (dated 2008; see open point 4), and its one Fazl entry is 1.12.392 (printed 2007, catalog 2008), the technical-report form of the shroud paper cited as 2008 and 2009 (open point 1). Heeger 1992 (1.12.556), Gove, Grossberg and Mingolla 1995 (1.12.472), Grossberg and Mingolla 1985 (1.12.339 and 1.12.360), Polat et al. 1998 (1.12.443), Roelfsema et al. 1998 (1.12.444), Desimone and Duncan 1995 (1.12.573), Lee and Maunsell 2009 (1.12.510), Cao et al. 2011 (1.12.501), Foley et al. 2012 (1.12.499), Fang and Grossberg (1.12.437, year not stated in the text), Gnadt and Grossberg 2008 (1.12.328), Silver et al. 2011 (1.12.404) and Brown et al. 1999 (1.12.412) are in the collection.

Hodgkin and Huxley 1952, Chang et al. 2014, Pouget and Snyder 2000, Brown and Denney 2007, Chey et al. 1997, Traub and Miles 2001, Schwartz 1980, Heuer and Britten 2002, Roitman and Shadlen 2002, Reynolds and Heeger 2009, Grossberg and Rudd 1989 and 1992, Wimmer et al. 2015 and Lorteije et al. 2015 have no entry in the collection that matches by authors and title. A title search can miss an entry, so this is absence from the title list, not proof of absence from the collection.

## Corrections and disagreements between papers

Lee and Maunsell 2009 (1.12.510) says its attention-modulation correlation (rho = 0.76 over 25 MT neurons, p. 8) is a result that the specific biased-competition model of Reynolds and Chelazzi 2004 cannot explain. Grossberg 2003 (1.12.477) says biased competition lacks a precise anatomical realization. These are different claims, one about explaining a correlation and one about anatomy, and no reply by either author is recorded.

Clark 2013 (1.12.393) argues for Bayesian encoding. Grossberg 2013 (1.12.373, p. 4) argues that the Bayesian-looking properties of ART come from non-Bayesian mechanisms. No reply is recorded.

Grossberg 2003 (1.12.477) contrasts its model with the disparity energy model of Ohzawa, DeAngelis and Freeman 1990 (PDF pp. 30 and 37).

Lee and Maunsell 2009 (1.12.510) replaces the normalization model of Heuer and Britten 2002.

The curve-tracing latency is 235 ms in Roelfsema et al. 1998 (1.12.444, p. 2). Grossberg and Raizada 1999 (1.12.457, p. 14) and Raizada and Grossberg 2001 (1.12.461, p. 11) put the delay at about 200 ms. The Figure 4e labels in Roelfsema et al. (0.35 without an intersection, 0.18 with) disagree with the text on PDF p. 4 (1.12.444 and 1.12.557). The paper does not settle which is right.

Raizada and Grossberg 2001 (1.12.354, pp. 26 and 27) contradicts itself on the V2 parameters: p. 26 says V2 equations are those of V1, and p. 27 says V2 T+ is 0.625 times V1 T+.

Within the 2003 to 2014 papers: Dranias et al. 2007 (1.12.395) prints constants in Eqs. 16, 18, 19 and 30 to 31 that differ from its text. Foley et al. 2012 (1.12.499) gives Q+ = 5 and Q- = 1 against its own statement that Q- > Q+ (p. 30). Fazl et al. 2008 (1.12.392) gives 98.1 per cent in its abstract and 98 per cent in its body. Grossberg and Versace 2008 (1.12.348) gives four different gamma and beta bands (4 to 20 Hz in the introduction, 12 to 30 Hz in Section 2.10, 8 to 20 Hz in the Figure 14 caption, and a different range in Section 4.10).

Grossberg 2007 (1.12.344), issued as technical report TR-2006-008, reports the ARTSCAN 98.1 per cent figure and a compression factor of 430. Those figures appear earlier than in the model paper that carries them (Fazl et al. 2008, 1.12.392). The text cites Fazl et al. for them without saying which article. Grossberg 2006 (1.12.414) gives the same two figures on page 13.

Grossberg et al. 2015 (1.12.527, p. 21) simulates reaction times 300 ms short of the Brown and Denney 2007 data. The paper says its within-object shifts are faster than between-object shifts, in the direction of Brown and Denney.

The 2021 chapter on the motion model says a larger K gives a narrower Gaussian, while its kernel gives a wider one (1.12.376, PDF 14). The records count this width contradiction on PDF 14 but do not discuss it.

The 2021 prefrontal chapter says MOTIVATOR predicted the 2017 desirability result of Rudebeck et al. in 2008 (1.12.305, p. 4), and says CogEM predicted and simulated it in 2008 (p. 6). The text does not reconcile the two.

Grossberg 2025 (1.12.321) is offered as an alternative to large language models. Its claims about LLMs are the author's and are not tested in the paper.

Two catalog entries share each of two titles. "Context-Sensitive Binding" is 1.12.456 (year 2000) and 1.12.354 (year 2001). "Towards a theory of the laminar architecture" is 1.12.461 and 1.12.500, both 2001. Grossberg and Raizada 1999 (1.12.457) is a 1999 technical report (CAS/CNS TR-99-008) with the same title as the 2000 Vision Research paper (1.12.422). A port should cite the tumbler it means.

At audit, the catalog gave Carpenter and Grossberg 2014 (1.12.290) a different title and authors (Lydzba-Kopczynska and Szwabinski 2021). The record now carries the title and authors printed in the PDF.

## Open points

Years that the records do not settle, or that disagree between the records and the citing text:

1. Fazl et al. (1.12.392). The collection record dates it 2008. Citing text in 1.12.527 gives "Fazl et al. 2009". The 2009 shroud paper has no separate record: the collection holds it as 1.12.392, the technical-report form (printed 2007, catalog 2008).
2. Brown, Bullock and Grossberg (1.12.388). The collection record dates it 2003. Citing text in 1.12.332 and 1.12.373 gives "Brown et al. 2004". The collection holds two entries by these authors: 1.12.388 (2003) and 1.12.412 (1999). The 2004 citation is one year from 1.12.388, but the records do not settle that it means that paper.
3. MOTIVATOR (1.12.395). The collection record dates it 2007. Citing text in 1.12.379 gives Dranias et al. 2008 for MOTIVATOR.
4. Grossberg and Versace SMART (2005 to 2007). The citing papers give 2007 (1.12.320). The catalog gives 1.12.348 the year 2008.
5. Grossberg and Williamson kernels. The collection holds 1998, 2000 and 2001 entries (see What the family leans on).
6. Gnadt and Grossberg 2007 (1.12.400) and Gnadt and Grossberg 2008 (1.12.328) carry different titles, so they are two works.
7. Cao and Grossberg stereopsis. Cao and Grossberg 2005, cited in 1.12.401, 1.12.376 and 1.12.527, is held as the technical-report form 1.12.387 (printed 2004, catalog 2005).
8. Kapadia et al. is cited as 1998 in 1.12.456, and the collection entry (1.12.446) is dated 1995. Sillito and colleagues are cited as 1994 in 1.12.439, 1.12.457 and 1.12.365, and the collection holds a Sillito 1995 paper (1.12.449).
9. Grossberg 2006 (1.12.414) is an invited chapter whose record gives 2006 (catalog 2007). Carpenter and Grossberg 2014 (1.12.290) is an encyclopedia entry whose record gives 2014, while the catalog gives 2021 (see the metadata note above).
10. Grossberg (1.89.17) has no year in its record. The author of 1.89.17 is taken from the file, since the catalog author field is not a name. Its catalog year (2003) and file-name year (1975) disagree, and the text gives neither.
11. The Pribe, Grossberg and Cohen 1997 citation (ERG and GO gating) matches 1.12.410 in author order (Pribe, Grossberg, Cohen), and that record names the GO gait generator. 1.12.411 lists Grossberg first.
12. The masking field in Grossberg 1984 (1.12.297) and in 1.12.373 (p. 37) has no kg14 content: the kg14 field reads none in both records.
13. The vigilance parameter rho has no value in any paper of the family, except the lesion setting of zero in 1.12.373. The vigilance behavior of the ART models here cannot be reproduced from the papers alone.
14. The Brown and Denney 2007 stimuli for the cueing runs appear only in figures (1.12.392, 1.12.499).
15. The Roelfsema et al. Figure 4e labels (above) are unresolved.
16. The Fig 5.40 caption in 1.12.390 names panels that do not match the printed panels, which are (a) feedback, (b) match gamma and (c) mismatch beta (PDF 49).
17. The Supplementary Information of 1.12.514 is not printed, so its cluster statistics are unchecked.
18. The Figure 8.22b curve labels in 1.12.376 (10, 45 and 90) are not explained by the text.

## Bearing on lamina

Kernel: the shunting on-center off-surround appears in Grossberg and Mingolla 2005 (1.12.401), which names habituation only as a style of explanation (p. 3) and prints no habituative gate. The shunting on-center off-surround and the habituative gate appear in Grossberg 2013 (1.12.373), Foley et al. 2012 (1.12.499), Dranias et al. 2007 (1.12.395), and Grossberg 2021 (1.12.351, p. 5).

Pathway: the top-down modulatory on-center off-surround pathways of Grossberg 2003 (1.12.477) and Grossberg 2005 (1.12.266), and the gated dipoles of 1.12.379 and 1.12.376.

Layer: the layer 6-to-4 folded feedback and the layer 2/3 bipole, in 1.12.439, 1.12.456, 1.12.287 and 1.12.301, and the laminar data of 1.12.514.

Cartword: Grossberg 2013 (1.12.373) lists cARTWORD among its named models.

Listparse: LIST PARSE is named in 1.12.344 (p. 24), 1.12.414 and 1.12.373, and in 1.12.379 (p. 25), 1.12.305 and 1.12.301.

Kg14: the records of 1.12.297 and 1.12.373 give no kg14 content. The masking field of both is the nearest point of contact, and this guide draws no link to kg14.

Laminart: the name LAMINART appears among the named models of 22 of the 58 papers that carry the attention-and-search family. The laminar V1 and V2 circuit that the name covers is described most fully in 1.12.354, 1.12.456 and 1.12.422, which do not use the name.

Lightness: lightness anchoring with a blurred highest-contrast-as-white rule is applied in Grossberg and Zajac 2017 (1.12.408, p. 64).

Fillingin: boundary-gated filling-in in Grossberg and Mingolla 2005 (1.12.401), Bhatt et al. 2007 (1.12.359), Grossberg et al. 2015 (1.12.527, p. 29) and Grossberg and Zajac 2017 (1.12.408, pp. 6 to 13).

Match: the ART matching rule and the match-and-reset cycle, in 1.12.439 (p. 7), 1.12.477 (PDF pp. 21 to 23), 1.12.320 (p. 11), 1.12.373 (p. 6), 1.12.351 (p. 18) and 1.12.290 (p. 15). Mishchenko 2017 (1.12.274) uses ART1 match and reset as its base.

Learning: the instar laws in Fazl et al. 2008 (1.12.392), Grossberg 2013 (1.12.373) and 1.12.390 (PDF pp. 16 to 18). Cao et al. 2011 (1.12.501) uses an outstar law (Eqs. 22 and 24) and names instar learning only as a contrast. The learning-law forms of MOTIVATOR (1.12.395) and the ART search of 1.12.390 are also learning content.

Kernel, pathway, layer, match, learning, laminart, listparse and fillingin all have content in this family. Cartword appears in four family papers (1.12.373, 1.12.287, 1.12.301 and 1.12.390), and lightness in five (1.12.376, 1.12.390, 1.12.401, 1.12.499 and 1.12.527).

## Papers in the family, by year

1982. Grossberg (1.12.366)
1984. Grossberg (1.12.297)
1990. Carpenter and Grossberg (1.89.22)
1994. Grossberg (1.12.487)
1995. Desimone and Duncan (1.12.573)
1998. Grossberg (1.12.439)
1998. Roelfsema, Lamme and Spekreijse (1.12.444)
1998. Three Nature letters, one of them by Roelfsema, Lamme and Spekreijse (1.12.557)
1999. Grossberg (1.12.365)
1999. Grossberg and Raizada (1.12.457)
1999. Dresp and Grossberg (1.12.485)
2000. Grossberg and Raizada (1.12.422)
2000. Raizada and Grossberg (1.12.456)
2000. Li (1.12.471)
2001. Raizada and Grossberg (1.12.354)
2001. Raizada and Grossberg (1.12.461)
2001. Grossberg (1.12.481)
2001. Raizada and Grossberg (1.12.500)
2003. Brown, Bullock and Grossberg (1.12.388)
2003. Grossberg (1.12.477)
2005. Grossberg (1.12.266)
2005. Grossberg and Mingolla (1.12.401)
2005. Mundhenk and Itti (1.12.488)
2006. Grossberg (1.12.414)
2007. Grossberg (1.12.320)
2007. Grossberg (1.12.344)
2007. Bhatt, Carpenter and Grossberg (1.12.359)
2007. Dranias, Grossberg and Bullock (1.12.395)
2007. Gnadt and Grossberg (1.12.400)
2008. Grossberg and Pilly (1.12.332)
2008. Grossberg and Versace (1.12.348)
2008. Fazl, Grossberg and Mingolla (1.12.392)
2009. Lee and Maunsell (1.12.510)
2011. Cao, Grossberg and Markowitz (1.12.501)
2012. Foley, Grossberg and Mingolla (1.12.499)
2013. Grossberg (1.12.373)
2013. Clark (1.12.393)
2013. Piëch et al. (1.12.489)
2014. Carpenter and Grossberg (1.12.290)
2015. Grossberg et al. (1.12.527)
2016. Roelfsema and de Lange (1.12.570)
2017. Mishchenko (1.12.274)
2017. Grossberg and Zajac (1.12.408)
2017. van Kerkoerle, Self and Roelfsema (1.12.514)
2018. Grossberg (1.12.379)
2019. Grossberg (1.12.341)
2020. Van Bergen and Kriegeskorte (1.12.534)
2021. Grossberg (1.12.287)
2021. Grossberg (1.12.301)
2021. Grossberg (1.12.305)
2021. Grossberg (1.12.333)
2021. Grossberg (1.12.351)
2021. Grossberg (1.12.355)
2021. Grossberg (1.12.376)
2021. Grossberg (1.12.390)
2023. Grossberg (1.12.313)
2025. Grossberg (1.12.321)
Undated. Grossberg (1.89.17)
