# Art-unsupervised family guide

## Scope

The family holds 104 records, from Grossberg's 1976 Part I (1.12.278) to Grossberg's 2025 review of ChatSOME (1.12.321). Three records give no year: Butz and Ray (1.12.251), the book preface (1.12.282) and Grossberg and Seidman (1.12.396). By decade, the records fall as follows: 15 before 1993, 11 from 1993 to 1999, 29 from 2000 to 2009, 19 from 2010 to 2019, 27 from 2020 to 2025.

The records are of several kinds. The records class 55 as models, 8 as model applications, 11 as reviews, 27 as theory chapters with no equations, 1 as a commentary, 1 as a method paper and 1 as other. Five pairs of records are the same work in more than one catalog entry, or nearly so: Grossberg and Schmajuk 1987 (1.12.369 and 1.12.370), Fuzzy ARTMAP 1992 (1.12.254 and 1.89.35), Fusion ARTMAP 1993 (1.89.27 and 1.89.28, near-identical titles that the technical report does not tie to the conference paper), Grossberg 2020 (1.12.325 and 1.12.327) and Carpenter and Grossberg 2009 (1.12.309 and 1.12.312). The records do not settle whether the two Carpenter and Grossberg 2009 records are one text.

The family covers three things. The first is the ART line: the 1976 and 1980 Grossberg papers, the 1987 to 1993 ART 1, ART 2, ART 3, Fuzzy ART, ARTMAP, Fuzzy ARTMAP and ART-EMAP papers, and the later engineering use of those models. The second is the laminar and cognitive program that the same group built on ART: LAMINART, ARTSCAN, SMART, ARTPHONE, ARTWORD, SOVEREIGN and the 2010s to 2020s reviews. The third is applied ART in other fields, from face recognition and web prefetching to clustering, reinforcement learning and radiotherapy quality assurance.

Verdicts for the port are 63 partly, 25 not-a-model and 16 no. No record in the family gives yes; distributed ART (1.89.23) is partly.

## How the models developed

The development runs in fifteen steps. Each step names what was added and where the family first places it.

1. Grossberg 1976, Part I (1.12.278). A V1 shunting normalizer feeds a recurrent V2 network that holds a choice or a partial contrast in short-term memory. Long-term memory weights change only while V2 holds the population (p. 2 to 5). Theorem 1 gives convergence of a practiced pattern's classifying vector (p. 9), and Theorem 2 gives coding of sparse classes (p. 11).

2. Grossberg 1976, Part II (1.12.286). Trainable feedback runs both ways between V1 and V2. A match sustains resonance and a mismatch resets short-term memory, so the code depends on context (p. 2). A learned expectation compares the coded and test patterns (p. 5). A mismatch releases nonspecific arousal and starts a search (p. 8). A slowly depleting transmitter gives a dipole rebound (p. 12).

3. Grossberg 1980 (1.12.380). Learned expectancies from F(2) to F(1) lock activity into short-term memory as adaptive resonance (p. 28). A mismatch quenches F(1), releases arousal and resets F(2) through an on-cell off-cell dipole with antagonistic rebound (p. 12 to 19). The component circuits are written in appendices A to E, and the assembled network is not.

4. Grossberg and Stone 1986 (1.12.335). Word recognition is resonant equilibration between an adaptive filter and a learned top-down template (p. 7 to 8). The paper separates attentional priming from gain control and states the 2/3 rule (p. 11). A masking field over list representations appears at p. 15.

5. The READ circuit, Grossberg and Schmajuk 1987 (1.12.369 and 1.12.370). A recurrent associative gated dipole with habituating transmitters and opponent on and off channels models excitatory and inhibitory conditioning (p. 6 to 7). Part I simulates the conditioning protocols (Figures 13 to 26). Part II joins the circuit to ART expectation and reset (p. 37 to 39), with the ART part given in words.

6. Competitive learning and the ART 1 architecture, Grossberg 1987 (1.89.18) and Carpenter and Grossberg 1987 (1.89.21). Vigilance-based match and reset, the 2/3 rule (p. 12) and the orienting subsystem (p. 16) are set out. The ART 1 paper proves the search and template-learning theorems (Theorem 1 at p. 31, Theorem 5 at p. 42) and reports the instability, vigilance and alphabet simulations.

7. ART 2, Carpenter and Grossberg 1987 (1.89.25). The input becomes analog. F1 has three internal levels with positive feedback (p. 6 to 7), and F2 resets through a gated dipole field (p. 8). This paper prints the F1 short-term and F2 and long-term equations, which the ART 1 paper does not.

8. ART 3, Carpenter and Grossberg 1990 (1.89.22). The search after a mismatch moves into the synapse, as presynaptic transmitter that the reset inactivates (p. 7). The search runs between fields of a hierarchy (p. 16 to 20).

9. Fuzzy ART, Carpenter, Grossberg and Rosen 1991 (1.12.275). The intersection of ART 1 is replaced by the componentwise minimum. Complement coding and fast learning make each category a hyperrectangle bounded by M(1 minus rho) (p. 6 to 9). The neural realization is in a separate paper that the family cites but does not contain.

10. ARTMAP and Fuzzy ARTMAP, Carpenter, Grossberg and Reynolds 1991 (1.12.315) and Carpenter et al. 1992 (1.12.254 and 1.89.35). Two modules are joined by a map field. Match tracking raises the first module's vigilance after a wrong prediction (1.12.254, p. 3 to 4). Complement coding limits category proliferation (p. 4 to 5), and voting over input orderings is used for the prediction (p. 3 and 7).

11. ART-EMAP and Fusion ARTMAP, Carpenter and Ross 1993 (1.12.362) and Asfour et al. 1993 (1.89.27 and 1.89.28). ART-EMAP adds a decision criterion and a medium-term evidence sum over several views (p. 19 and 24 to 26). Fusion ARTMAP gives each sensor channel its own fuzzy ART module and resets only the poorest channel (p. 2 to 4).

12. Distributed ART, Carpenter 1997 (1.89.23). A dynamic weight with an adaptive threshold lets a field activate many nodes at once (p. 4). With winner-take-all coding it reduces to fuzzy ART and dARTMAP to fuzzy ARTMAP (p. 2 to 3). Grossberg, Carpenter and Ersoy (2005, 1.12.247) apply distributed ARTMAP with self-supervised learning to the 5-4 category structure of Smith and Minda (2000), training on nine labelled items and testing on 32 presentations over 100 runs. Its vigilance grid (0.05 to 1, 20 values) and learning-rate grid (0.025 to 1, 40 values) are given without their spacing (p. 3).

13. The laminar and speech line, from 1999. Grossberg (1999, 1.12.365), citing Grossberg (1998a), describes a folded feedback path from layer 6 to layer 4 that carries top-down attentional priming (p. 24). The same on-center off-surround balance is said to self-stabilize the layer 2/3 horizontal connections. Raizada and Grossberg 2001 (1.12.528) develops that path for V1 and V2 (p. 7 to 9). ARTPHONE (Grossberg, Boardman and Cohen 1997, 1.12.311) and ARTWORD (Grossberg and Myers 1999, 1.12.389) apply the resonance and habituative gate to speech and word perception. Grossberg's 2007 chapter (1.12.344) and his 2021 Chapter 10 (1.12.287) restate the same laminar circuit in words. The 2021 chapter makes the layer 6-to-4 modulatory on-center off-surround a decision stage shared by grouping and attention (p. 12), with connection signs shown by colour in the figures. The 2007 chapter has the same title and report number (TR-2006-008) as 1.12.414, so the two entries appear to be one text, and its LAMINART circuit is Figure 2 (PDF p. 7).

14. The attention and object line, 2008 to 2011. ARTSCAN (Fazl et al. 2008, 1.12.392) puts a surface-based attentional shroud in head-centric space and resets view categories when the shroud collapses (p. 47 to 49). pARTSCAN (Cao et al. 2011, 1.12.501) extends it to position-invariant learning. The SOVEREIGN report of 2007 (1.12.400, Gnadt and Grossberg) joins LAMINART and FORMOTION vision, Fuzzy ART, STORE working memory, masking fields and CogEM into one animat controller. Its equations (1) to (121) are printed, and the numerical method is Runge-Kutta fourth order (p. 73), but no ODE step size is given.

15. Engineering use and the later reviews, 2007 to 2025. Tan and co-authors extend FALCON to reinforcement learning (1.89.26, 1.89.29, 1.89.30). TopoART (1.12.269) and episodic memory (1.89.5, 1.89.6) follow. From 2013 Grossberg's reviews restate the laws and the circuits as one architecture, and from 2021 the chapters on CogEM and navigation (1.12.355, 1.12.368), the overview (1.12.378) and the hearing and speech chapter (1.12.394) reuse them with few or no numbered equations of their own. Grossberg's 2021 Chapter 2 (1.12.350) gives the shunting on-center off-surround equations, the habituative transmitter gate and the gated steepest descent law in the equations of its figures (Figs. 2.9 to 2.11). The only printed values are the membrane case C = 1 and V- = V^p = 0 (p. 26) and a proportionality constant equal to 1 (p. 23). Vigdor and Lerner's Bayesian ARTMAP (1.89.12, 2007) replaces the hyperrectangles of fuzzy ARTMAP with Gaussian categories chosen by maximum a posteriori probability. Its equations (eqs. 5 to 22) are printed, but the match-tracking constant delta is given only as 0 < delta << S_J (p. 4). Sasu and Andonie (2013, 1.89.14) extend it to regression and argue universal approximation by the Stone-Weierstrass theorem (Appendix A, pp. 10 to 13). The constant lambda in eqs. 8 and 10 has no value on any page, and the S_MAX value chosen for each dataset is not reported.

## Mechanisms and where each is defined

The table gives the first place in the family where a record or note defines each mechanism, followed by the records that use it again. Page numbers are those the records give. Where a record gives PDF pages, the entry says so.

| Mechanism | First defined in the family | Reused in |
| --- | --- | --- |
| Shunting on-center off-surround with normalization | Grossberg 1976 Part I (1.12.278), p. 2 | Grossberg 1988 (1.12.367), p. 7 and p. 18; Grossberg 1980 (1.12.380), p. 14 to 15 |
| Gated long-term memory learning | Grossberg 1976 Part I (1.12.278), p. 5 | Carpenter and Grossberg 1987 (1.89.21); Carpenter 1997 (1.89.23) |
| Resonance and reset from reciprocal feedback | Grossberg 1976 Part II (1.12.286), p. 2 | Grossberg 1980 (1.12.380), p. 28; Grossberg and Stone 1986 (1.12.335), p. 7 to 8 |
| Learned expectation | Grossberg 1976 Part II (1.12.286), p. 5 | Grossberg 1980 (1.12.380), p. 7 to 9; Carpenter and Grossberg 1987 (1.89.25), p. 8 |
| Nonspecific arousal and search after mismatch | Grossberg 1976 Part II (1.12.286), p. 8 | Grossberg 1980 (1.12.380), p. 12 to 13; Carpenter and Grossberg 1990 (1.89.22), p. 16 to 20 |
| Habituative transmitter gate and gated dipole with rebound | Grossberg 1976 Part II (1.12.286), p. 12 (as transmitter dipole) | Grossberg 1980 (1.12.380), p. 16 to 19; READ circuit (1.12.369), p. 6 to 7; ARTPHONE (1.12.311), PDF p. 11; ARTWORD (1.12.389), PDF p. 62 |
| 2/3 rule | Carpenter and Grossberg 1987, ART 1 (1.89.21), p. 12 | Grossberg 1987 (1.89.18), p. 12; Grossberg and Stone 1986 (1.12.335), p. 11 |
| Vigilance, match and reset | Carpenter and Grossberg 1987, ART 1 (1.89.21), p. 10 and p. 16 | Grossberg 1987 (1.89.18), p. 7; Carpenter and Grossberg 1990 (1.89.22), p. 16 |
| Masking field of list chunks | Grossberg and Stone 1986 (1.12.335), p. 15 | Grossberg 1988 (1.12.367), p. 12; ARTWORD (1.12.389), p. 61; pART (1.12.379), PDF p. 21 and pp. 32 to 34 |
| Complement coding and hyperrectangle categories | Fuzzy ART (1.12.275), p. 6 and p. 8 | Fuzzy ARTMAP (1.12.254), p. 4 to 5; Carpenter and Grossberg 2009 (1.12.309), p. 15 to 16 |
| Match tracking | Fuzzy ARTMAP (1.12.254), p. 3 to 4; the ARTMAP record (1.12.315), p. 20, describes the same step | Carpenter and Grossberg 2009 (1.12.309), p. 9 to 10 |
| Presynaptic transmitter search | ART 3 (1.89.22), p. 7 | ART 3 (1.89.22), p. 16 to 20; medium-term depletion in Carpenter 1997 (1.89.23), p. 8; Carpenter and Grossberg 2014 (1.12.290), habituation as transmitter depletion (ART 3) |
| Distributed dynamic weight with adaptive threshold | Carpenter 1997 (1.89.23), p. 4 | Carpenter 1999 (1.12.242), p. 2; Carpenter and Milenova 2000 (1.12.259), p. 3 |
| Folded feedback, layer 6 to layer 4 | Grossberg 1999 (1.12.365), p. 24 | Raizada and Grossberg 2001 (1.12.528), PDF p. 7 to 9; Grossberg 2005 (1.12.266), p. 4; Grossberg 2006 (1.12.414), p. 29; Grossberg 2013 (1.12.373), p. 15 |
| ART matching rule | Grossberg 1999 (1.12.365), p. 12 (rule properties) and p. 18 (Fig. 8 circuit) | Raizada and Grossberg 2001 (1.12.528), PDF p. 20; Grossberg 2013 (1.12.373), p. 6; Grossberg 2021 (1.12.351), p. 18 to 25 |
| Surface-shroud resonance and attentional shroud | Fazl et al. 2008 (1.12.392), p. 47 to 49 | Grossberg and Zajac 2017 (1.12.408), p. 32 (stated as a hypothesis); Grossberg 2018 (1.12.406), p. 28 for the claim that all conscious states are resonant (no page for the shroud form); Cao et al. 2011 (1.12.501), p. 9 |
| Gamma and beta oscillation with STDP | Grossberg 2007 (1.12.320), p. 18 | Grossberg 2013 (1.12.373), p. 19; Grossberg 2021 (1.12.351), p. 26 |
| Sigmoid signal function with quenching threshold | Grossberg 1988 (1.12.367), p. 22 | Grossberg (1.12.390, 2021), PDF p. 20 to 21; Grossberg and Seidman (1.12.396) |
| Cognitive-emotional motivational learning (CogEM) | Grossberg 2021 (1.12.355), p. 12 to 14 | Grossberg 2021 Overview (1.12.378), p. 14 to 15; Grossberg 2018 (1.12.379), p. 5 to 6; Grossberg and Seidman (1.12.396), p. 23 |
| Item-and-order working memory and primacy gradient | Grossberg 2021 Overview (1.12.378), p. 9 | Grossberg 2018 (1.12.379), p. 22; Grossberg 2022 (1.12.403), Section 3.2 |
| LTM invariance principle and normalization rule | Grossberg 2021 Chapter 12 (1.12.394), p. 35 (principle) and p. 39 (Figure 12.39 table) | Grossberg 2022 (1.12.403), Sections 3.6 and 3.8 |
| Spectral timing | Franklin and Grossberg 2017 (1.12.381), PDF p. 14 to 15 in prose; the rate and learning equations are on PDF p. 44 | Grossberg and Seidman (1.12.396), p. 42; Grossberg 2019 (1.12.341), Section 6.7 |
| Boundary-gated filling-in | Grossberg 2000 (1.12.284), p. 9 | Grossberg and Zajac 2017 (1.12.408), pp. 6 to 13; Grossberg 2018 (1.12.406) |
| Lightness anchoring (HLAW and BHLAW) | Grossberg 2018 (1.12.406), p. 27 to 28 | Grossberg and Zajac 2017 (1.12.408), p. 64 |

## Port state

The table lists every record in the family, in catalog order. Where the blockers name a source for the missing equations or values, the source is named. A source marked "not in collection" does not appear in the collection's title list when matched by author, year and title. A source marked "in collection" appears in that list but outside this family.

| Paper | Verdict | What blocks a port | Where the missing pieces are |
| --- | --- | --- | --- |
| Grossberg 1976 Part I (1.12.278) | partly | Constants A, B, eps, Gamma, Gamma_ij, alpha, beta have no values on any page; arousal functions phi, phi* and g are not printed; f and K are given only as examples | Grossberg 1967, 1970a, 1971, 1974 and Grossberg and Levine 1975, none in collection, hold the LTM and STM forms; no source for the constants |
| Grossberg 1976 Part II (1.12.286) | partly | Constants A to eps unvalued; signal functions f, f1, f2, h3 have no form; kernels C_ki and E_ki absent | Part I (1.12.278) for equation (I1) and the notation |
| Grossberg 1980 (1.12.380) | partly | No equation for the mismatch detector at F(1), the arousal source, or the F(2) to F(1) expectancy; no constant has a value | Appendices A to E give component circuits only |
| Grossberg and Stone 1986 (1.12.335) | no | Stage equations given in words; alpha, lambda, d and the quenching threshold not printed; macrocircuit has no weights | Grossberg 1978a (not identified in collection) for the masking field |
| Grossberg and Schmajuk 1987 A (1.12.369) | partly | Simulation inputs J, S_k, I and the initial state not printed; no integrator or step size; CS-US intervals not recoverable from Figure 12; Part II reset and drive equations absent | Grossberg 1969a, 1972b, 1975 (none in collection) for the READ laws |
| Grossberg and Schmajuk 1987 B (1.12.370) | partly | As record A, plus the signal function g is not printed on any viewed page; gain of Eq 13 is printed as H on p. 9 and L in the prose on p. 10 | As record A |
| Grossberg 1987, competitive learning (1.89.18) | partly | F1 and F2 circuit equations absent; vigilance rule not printed; g, g1, g_omega, A, eps unvalued | Grossberg 1976b, eq 6 (its learning law is A3's form); Carpenter and Grossberg 1987a, 1987b |
| Carpenter and Grossberg 1987, ART 1 (1.89.21) | partly | K (order only), L, D1, D2, A1, B1, C1 and eps have only order or inequality constraints (Table 1, PDF 36); M and N are set per run and not stated for Figs. 12 and 13; integration not stated; Eq 16 cited but not shown | The Weber law, which the paper says is developed in its reference [33] (PDF 22); the dimensionless form is cited to Lin and Segal 1974 (not in collection) |
| Carpenter and Grossberg 1987, ART 2 (1.89.25) | partly | Input components for Figures 1, 3, 8, 11 not printed; eps, A, D, N not printed; vigilance for Figures 1, 3, 11 not printed | Hodgkin and Huxley 1952 for the membrane form (not in collection) |
| Grossberg 1988 review (1.12.367) | partly | ART 1 gives architecture only, no STM or LTM equations; parameters printed for Figure 7 and Figure 10 only; muscle plant of Figure 12 unstated | Carpenter and Grossberg 1987a (in collection) for ART 1; Bullock and Grossberg 1988 (1.12.363, in collection) for VITE |
| Carpenter and Grossberg 1990, ART 3 (1.89.22) | partly | A, B, eps unvalued; release function f(x) has no threshold or slope; intrafield feedback is a placeholder in Eqs 3, 6, 7 | Simulation release at p5 = 0.1 and p6 = 1.0 (Eqs 38 to 41); Euler step 0.005 stated on p. 21 |
| Fuzzy ART (1.12.275) | partly | No neural realization in this paper; gamma in eq 9 has no printed value; rule for exhausting uncommitted nodes absent; zero-norm input cannot be normalized; theta in Eq 51 not printed | Neural realization in Carpenter, Grossberg and Rosen 1991c (not in collection) |
| ARTMAP (1.12.315) | partly | Right-hand condition of Eq 5 unresolved on the page image; alpha, beta, gamma, rho_b, Map Field rho and threshold, z-bar not printed | Full ART 1 system in Carpenter and Grossberg 1987a (in collection) |
| Fuzzy ARTMAP (1.12.254) | no | Fuzzy ART choice, search and learning equations absent; exact rho_a update not printed; map field learning law absent; vigilance and learning-rate values not printed; the architecture is given in words and one figure, with no numbered equations | Fuzzy ART (1.12.275) and ARTMAP (1.12.315) |
| Fuzzy ARTMAP (1.89.35) | partly | The two-spiral encoding (Eqs. 43-44) prints a_1^(2n-1) in both places, so the odd-indexed point has no second coordinate; the function task has no complement-coded input form (only f(a), Eq. 49, and M_a = M_b = 1); gamma has no value on any page (Eq. 12); the circle run gives alpha only as "alpha ≅ 0" with no value, and does not print the circle's radius and centre | No source given for gamma |
| Vigdor and Lerner 2007, Bayesian ARTMAP (1.89.12) | partly | The match-tracking constant delta is printed only as 0 < delta << S_J (p. 4); the Experiment 3 variance schedule (p. 10) and the Experiment 5 densities (p. 13) are not given; the real-world sigma_init and S_MAX range are not printed (p. 14); the prior of a new category and the tie-breaking rule are absent | Fuzzy ARTMAP (1.12.254), which the paper modifies; Williamson (1996) for the GA comparison |
| Sasu and Andonie 2013, Bayesian ARTMAP for regression (1.89.14) | partly | lambda has no value on any page (eqs. 8 and 10); the S_MAX value chosen for each dataset is not printed, only the search grids; c_i and phi_i in the final sum of eq. 19 are undefined; the S_MAX decrement in Step 4 is described in prose only | Vigdor and Lerner 2007 (1.89.12), which the paper extends; no source is named for lambda or the S_MAX values |
| ART-EMAP (1.12.362) | partly | Choice parameter alpha, circle vigilance rho and map field vigilance rho_ab not printed; Eq 33 is a continuous rate with no integration scheme | Not identified |
| Fusion ARTMAP, technical report (1.89.27) | not-a-model | No model equations on seven pages; no constant values; choice function and minimax rule in words only | Fuzzy ART and fuzzy ARTMAP (1.12.275, 1.12.254); the paper is a classifier and not a circuit |
| Fusion ARTMAP (1.89.28) | no | Fuzzy ART choice and learning equations absent; match-tracking update of rho_a not given; global module dynamics absent | Fuzzy ART (1.12.275), ARTMAP (1.12.315) |
| Georgiopoulos et al. 1996 (1.12.292) | partly | First preprocessing stage given only as an output range; Eq 74 prints M_u^a where M_u^b is implied; alpha_b and M_u^b unprinted; sign of the bound in Eq 53 conflicts with Eqs 48 and 62 | Fuzzy ARTMAP (1.12.254) for the inter-ART module |
| Wang et al. 1997 (1.12.258) | partly | alpha has no value (Eq 3); vigilance not printed (Eq 7); N in Eq 13 not stated; initial weights of new nodes absent | Fuzzy ART (1.12.275) for Eqs 3 to 8; ART 1 base from Carpenter and Grossberg 1988 |
| Grossberg, Boardman and Cohen 1997, ARTPHONE (1.12.311) | partly | eps in Eq 10 and input pulse amplitude unvalued; step size has no unit; gamma, zeta, mu, theta differ across figures | Gaudiano and Grossberg 1991 (not in collection) for the nonmonotonic habituation term; Carpenter and Grossberg 1987b for the orienting subsystem |
| Carpenter 1997, distributed ART (1.89.23) | partly (one worked example fully printed) | Every item for the Table 1 run before learning (p = 1, 2, 5) is printed, so that run is ported as printed; the learning columns need the distribution of initial thresholds eta_ij, the rate of phi(t), the time step, solver and tolerance, none of which is printed; search vigilance of Section 7.2 not stated; dARTMAP map field has no equation; eq. (20) conflicts with the table's tonic value, so the port takes the tonic term from eq. (13) and step (6) | For the learning columns: Carpenter 1994b and Carpenter and Gjaja 1994 (neither in collection) |
| Grossberg, Carpenter and Ersoy 2005, brain categorization (1.12.247) | no | The ART choice function, match and reset inequalities and box learning law are not printed; the distributed-coding step is not printed; baseline vigilance, choice parameter and signal function are not printed; grid spacing and fit criterion are not printed; the separating-plane procedure and the amnesic protocol are absent | Carpenter, Milenova and Noeske 1998 (distributed ARTMAP), which the paper refers the reader to (p. 3) |
| Carpenter 1999 commentary (1.12.242) | not-a-model | Prints no circuit; distributed instar rule and dynamic weight named but not written | Carpenter 1996, 1997 and Carpenter, Milenova and Noeske 1998 for dART; equation (10), section 4.4, presumed to be Page's (the commentary does not say so; Page's article not in collection) |
| Grossberg 1999, LAMINART (1.12.365) | no | No activation, learning, LGN or endstopping equations; no parameter values; ARTPHONE and ARTSTREAM equations absent | Grossberg 1976, 1980; Carpenter and Grossberg 1987a; Gove et al. 1995 (1.12.472, in collection) |
| Grossberg and Myers 1999, ARTWORD (1.12.389) | partly | theta_1 to theta_8 fitted and unprinted, so Figures 15 to 17 need refitting; Section 6 input magnitude unprinted (about 0.05 from the plot); eta for Sections 6.3, 6.4, 7 inferred | Boardman et al. 1999 (1.12.585, in collection) for PHONET; Grossberg, Boardman and Cohen 1997 (1.12.311) for single-item equations |
| Granger et al. 2000 (1.12.250) | partly | alpha, M and the MT- epsilon not printed; MT- step given in words; discrete classifier, no cortical stages | Carpenter and Markuzon 1998 and Carpenter, Rubin and Streilein 1997 (neither in collection) |
| Carpenter and Milenova 2000 (1.12.259) | not-a-model | No equations, activation or signal functions for dART; no vigilance, learning-rate or threshold values; no match-reset equations | Carpenter 1997 (1.89.23) |
| Grossberg 2000 overview (1.12.284) | not-a-model | Eq 3 with a_i, b_i, c given only by weak conditions; LAMINART described in words; Fig. 4 is an empty placeholder in the copy used | Smale 1976 and Grossberg 1982 for the convergence result (neither in collection); Carpenter and Grossberg 1991 for the Fuzzy ART choice and learning rules |
| Caudell and Healy 2000, LAPART-2 (1.12.317) | partly | beta in Eq 3 never defined; Stacknet minimum, maximum and threshold not printed; step sequence in prose only | Healy and Caudell 1998 (the algorithm) and 1993 (Stacknet), neither in collection |
| Grossberg 2000 theory paper (1.12.323) | not-a-model | No equations on any page; no parameters, appendix, numerical method or simulation protocol | FACADE: Grossberg 1994; LAMINART: Grossberg 1999 and Grossberg and Raizada 2000 (in collection); VITE: Bullock, Cisek and Grossberg 1998 |
| Raizada and Grossberg 2001 (1.12.528) | not-a-model | No cell equations, weights, kernel widths or ranges, thresholds or time constants; attention Gaussian width and flanker spacing not given | Raizada and Grossberg 2000 (in collection, 1.12.422 and 1.12.456); Grossberg and Williamson 2001 (in collection); the layer 1 to 2/3 pathway details are in this paper only |
| Grossberg 2003 review (1.12.356) | not-a-model | Review; no numbered equations or parameter values; simulations described in prose with stimulus conditions but no output; data are graphical or in the text | Grossberg, Boardman and Cohen 1997; Grossberg and Myers 1999; Boardman et al. 1999; Cohen, Grossberg and Wyse 1995 (1.12.413, in collection) |
| Grossberg, Govindarajan, Wyse and Cohen 2004, ARTSTREAM (1.12.324) | partly | Phase phi of Eq 2 and sigma_F of Eq 12 unvalued; symbol N in no equation; no integration method for Eqs 7, 17, 18; pitch index range absent; Eq 21 inside and outside conflict with the text | Cohen, Grossberg and Wyse 1995 (1.12.413); de Boer and de Jongh 1978 (source not identified here) |
| Grossberg 2005 chapter (1.12.266) | not-a-model | No equation, parameter, step size or initial condition; Gaussian attention input has no width or amplitude | Grossberg 1980; Grossberg 1999a, 1999b; Raizada and Grossberg 2001; Grossberg and Raizada 2000 |
| Mahyabadi et al. 2006 (1.12.255) | partly | Vigilance given only as a range; bias theta given only as a bound; eta schedule after the first commit absent; PCA dimension and noise levels not printed | The ORL image set (not in collection) is needed to run the protocol; MLP and RBF settings not given |
| Grossberg 2006 chapter (1.12.414) | not-a-model | No displayed equations on non-bibliography pages; no kernel forms, habituation law or integration method | LAMINART (Grossberg 1999a; Raizada and Grossberg 2003, which the records do not tie to the 2001 technical report under 1.12.461, 1.12.500 and 1.12.528); SMART (Grossberg and Versace 2005, 2006); LIST PARSE (Grossberg and Pearson 2005, 2006) |
| Grossberg 2007, unified theory of neocortex, second catalog entry (1.12.344) | not-a-model | Same chapter as 1.12.414 (same title and report TR-2006-008); no numbered or displayed equations on pp. 1 to 25; no parameter values; no numerical method or step size; the simulations of Figs. 3 to 5 are described only through their captions and text, with no values, and are attributed to Grossberg and Raizada (2000); LIST PARSE results are reported in the text, with the simulations cited to Grossberg and Pearson (2005, 2006) | LAMINART (Grossberg 1999a; Raizada and Grossberg 2001, held under 1.12.461, 1.12.500 and 1.12.528, and 2003, which the records do not tie to them); Grossberg and Williamson 2001 |
| Vieira and Lee 2007 (1.12.276) | partly | Engineering network, not a laminar circuit; phi has no formula, slope or saturation limits, and the paper gives no source for them; Q(n) in Eq 36 has no value; control flow for the zero cycle counter is not determined | Carpenter and Grossberg 1987 (1.89.25) for the ART 2 algorithm, used without reproduction |
| Grossberg 2007 theory paper (1.12.320) | not-a-model | No equations or simulations; no network sizes, kernels or protocol; vigilance rho has no value | Raizada and Grossberg 2001; Grossberg and Versace 2007; Versace and Grossberg 2005, 2006; Carpenter and Grossberg 1987, 1993; Gaudiano and Grossberg 1991 |
| Tan 2007, direct code access (1.89.26) | partly | Target-bearing encoding not stated; zero-distance sonar handling not stated; no tie rule for equal maxima | FALCON (Tan 2004, not in collection); Fuzzy ART (1.12.275) |
| Tan, Carpenter and Grossberg 2007, fusion ART (1.89.29) | partly | TD alpha and TD_err in Table 1 undefined; action selection policy not stated; ART constants have no values; baseline vigilance and match-tracking step missing | Carpenter and Grossberg 1987 (1.89.21); Fuzzy ART (1.12.275); Tan 2004 and 2006 (not in collection) |
| Cano-Izquierdo et al. 2008, dFasArt (1.12.261) | partly | Membership function eta has no closed formula (only the Figure 1 triangle); epsilon, B_W, B_V and the Section 4 value of sigma* not printed; A_R is 0.99 in Section 3.1 and 5 in Section 3.2, and the text gives 0.05 in Section 4 where the Figs. 20 and 21 captions give 0.065 | FasArt (Cano et al. 1996) and motor constants (Matko et al. 1992), neither in collection |
| Gnadt and Grossberg 2008, SOVEREIGN (1.12.328) | not-a-model | No numbered equations on 27 pages; no parameter value; no integration method or step size | LAMINART and FORMOTION (Raizada and Grossberg 2003; Berzhanskaya et al. 2007; Cao and Grossberg 2005); Fuzzy ART (1.12.275); STORE (1.12.271, in collection); Gaudiano and Grossberg 1991 (not in collection) |
| Gnadt and Grossberg 2007, SOVEREIGN technical report (1.12.400) | partly | Membrane constants Cm, gamma_leak, A, B and E (eqs. 1 to 4), epsilon (eq. 113), A_2 (eq. 120), drive and reward input magnitudes (eq. 67), Phi (eq. 98), the long-term learning rate and the ODE step size are not printed; the Motor Plant, the A7 map and the A10.1 integrators are given in words | None named; the DODOG vector-to-map transform is named but not specified (p. 45), and the paper does not say which transform its simulations use |
| Fazl et al. 2008, ARTSCAN (1.12.392) | partly | C_m, E_excit, E_inhib not printed, so the shunting form of Eqs 1 to 3 cannot be fixed; gamma_leak unvalued; no numerical scheme; gain-field weights fixed | Log-polar form from Schwartz 1980 (not in collection) |
| Yap et al. 2008, GART (1.89.13) | partly | Constant of proportionality in Eq 4 not printed; rho_b is 0 in Table I but equal to rho_a in the prose; spiral row of Table II matches neither cell of Tables III and IV | Williamson 1996 (not in collection; the nearest record is Williamson 1995, 1.89.11); Specht 1991 |
| Tan, Lu and Xiao 2008 (1.89.30) | partly | Softmax temperature tau has no value; hybrid action policy has no rule or parameter; target-bearing quantization scheme not given | FALCON (Tan 2004, not in collection); Watkins 1989 (not in collection) |
| Carpenter and Grossberg 2009 A (1.12.309) | partly | Gamma has no printed value; rhobar zero by default; choice function T_J in prose only; no F1 or F2 dynamics | Fuzzy ART (1.12.275); fuzzy ARTMAP (1.12.254); Carpenter and Gjaja 1994 (not in collection); LAMINART; SMART (1.12.348, in collection) |
| Carpenter and Grossberg 2009 B (1.12.312) | no | Choice function, search algorithm and circuit strengths not printed; fuzzy ART learning law only for fast learning | Fuzzy ART (1.12.275); Carpenter and Gjaja 1994; Carpenter and Grossberg 1987 (1.89.21) |
| Tscherepanow 2010, TopoART (1.12.269) | partly | Seven rules not printed: counter update, scope of the second-best search, initial weight of a new neuron, removal timing, cluster-label recomputation, output of TopoART b for unreceived inputs, tie-breaking; d and tau values absent | Fuzzy ART (1.12.275) for the base; none for the added rules |
| Cao, Grossberg and Markowitz 2011, pARTSCAN (1.12.501) | partly | Spatial grid size and kernel extent not printed; N^v has no value; continuous outstar rate has no value (only alpha = 0.0046, discrete) | Fazl, Grossberg and Mingolla 2009 as cited in 1.12.501 (the catalog gives 2008 for 1.12.392) for the shroud dynamics; Li and DiCarlo 2008 (not in collection) |
| Tscherepanow 2011 (1.89.15) | partly | alpha, beta, beta_ab named without values; parameters for the UCI runs not printed; no convergence criterion | TopoART (1.12.269); Fuzzy ART (1.12.275) |
| Wang, Subagdja, Tan and Starzyk 2012, EM-ART (1.89.5) | partly | alpha, beta, gamma, tau not printed; F2 to F3 fusion ART parameters absent; no learning rule for an existing episode node when the episode is not novel (Algorithm 2, step 8) | Tan, Carpenter and Grossberg 2007 (1.89.29); Starzyk and He 2009 (not in collection) |
| Grossberg 2013 review (1.12.373) | no | No named model has its full equations printed; constants A, B, D, G, H, K, L, M unvalued; vigilance only the lesion setting; f_k and g_k unspecified | Fiala et al. 1996 (1.12.409, in collection); Bhatt, Carpenter and Grossberg 2007 (1.12.359, in collection); Grossberg and Versace 2008 (1.12.348) |
| Carpenter and Grossberg 2014 (1.12.290) | no | Dynamic weights, F2 competition, activity dynamics, learning rates and reset timing not written; matching rule printed; catalog metadata names a different article | Carpenter 1997 (1.89.23) for dART; Carpenter 1994 for dOutstar (not in collection) |
| Subagdja and Tan 2015 (1.89.6) | partly | Maximum activation I in the activation equation (Eq. 7) not printed; decaying-search iteration count absent; procedural reinforcement rule in prose only; contextualization by merging has no equation; the pair count of the Frank et al. design is unsettled (five-problem design, four pairs listed) | Tan, Carpenter and Grossberg 2007 (1.89.29); Tan 2007 (1.89.26); Carpenter, Grossberg and Rosen 1991 |
| Gracia and Sudha 2016 (1.12.296) | partly | Symbol t in the bottom-up update (B:8) undefined; stop condition of step 10 missing; server data unpublished, so hit rates cannot be reproduced | Laurence 2004 and Hourali and Montazer 2012 for the architecture |
| Mishchenko 2017, FIART (1.12.274) | partly | Association function A_ij has no closed form or constant; phi step, receptive-field size, vigilance and thresholds unprinted | Carpenter and Grossberg 1987a (1.89.21) for ART 1 |
| Franklin and Grossberg 2017, nSTART (1.12.381) | partly | Cortical BDNF B_Ci in Eqs 7 and 13 has no defining equation; step size not printed; spectral gate has three forms; no-stimulus durations of Figure 13 absent | ART, CogEM and START equations from earlier works; Grossberg and Merrill 1992 (1.12.349, in collection) |
| Grossberg and Zajac 2017 (1.12.408) | not-a-model | No equation or parameter value; Figure 20 pathways unsigned | Gove et al. 1995 (1.12.472); Grossberg and Mingolla 1985 (1.12.339); Grossberg and Hong 2006 (1.12.383); Hong and Grossberg 2004 (1.12.306); all in collection |
| Grossberg 2018, pART (1.12.379) | not-a-model | No equation on pp. 1 to 50; rate constants, weights, thresholds, population sizes absent; learning laws for hemidiscs, Masking Field growth, rehearsal wave and TELOS saccade equations missing | lisTELOS (Silver et al. 2011, 1.12.404) and LIST PARSE (Grossberg and Pearson 2008, 1.12.454), both in collection |
| Grossberg 2018 chapter (1.12.406) | not-a-model | No equations for simple, complex or hypercomplex cells, bipole kernel, filling-in or shroud; no parameter values | Grossberg 1987 and 1994 (source not identified here) |
| Gavrilov and Alsova 2019 (1.12.252) | partly | Only the radius test is a threshold, with no F1 or F2 layers, vigilance, match, reset, search or complement coding, so nothing ART-specific to port; the predicted-value update is printed only as pseudo-code, and its denominator is not a running mean as printed; normalisation to [0, 1] has no formula; the sample for the trend fit (744 or 544 observations) is not stated | The cited ART 2 circuit (Grossberg 1976 or Grossberg and Carpenter 1991) is not given in the paper |
| Meng et al. 2019, SA-ART (1.12.295) | partly | rho_0 not printed; epsilon and t_max absent; zero-variance branch of Eq 5 is 0/0 at mu = 1, x = 1 with no guard; Eq 8 has no guard for a zero weighted input; Algorithm 1 line 10 is a bare Return | Carpenter, Grossberg and Rosen 1991 (1.12.275); Welford 1962 |
| Grossberg 2019, SOVEREIGN2 (1.12.341) | not-a-model | Only three inline relations; GO signal G, vigilance gain, spectral-timing rates and VAM gains have no values | Bullock and Grossberg 1988 (1.12.363); Gaudiano and Grossberg 1991, 1992 (not in collection); Bullock et al. 1992 (1.89.2, in collection) |
| Brito da Silva, Elnabarawy and Wunsch 2019, survey (1.12.391) | partly | A survey with no experiment of its own; no numerical method or step size; most constants are ranges or user choices (rho, alpha, beta, p); several models are prose only | The individual models it reviews |
| Brito da Silva, Rayapati and Wunsch 2020, iCVI-ARTMAP (1.12.318) | partly | p_i, Sigma_data and mu_data in Table 1 not defined on any content page; n is named on p. 9 as a cluster's frequency, but the unsubscripted n(t+1) in the first coefficient of Eq 16 is not identified | Moshtaghi et al. 2019 (fuzzy compactness recursion); Carpenter et al. 1992 (1.12.254) |
| Grossberg 2020 review A (1.12.325) | no | ART short-term and long-term memory laws not given; VITE rate equations and parameters absent | Carpenter and Grossberg 1987 (1.89.21); Bullock and Grossberg 1988 (1.12.363) |
| Grossberg 2020 review B (1.12.327) | no | Shunting equations, adaptive-weight laws, ART choice constants and learning rate not printed; VITE rate constants not printed (its outflow product [D]+G is printed inline); VAM, DIRECT, DIVA, FACADE, MOTIVATOR, ARTSTREAM and SOVEREIGN described in words | Carpenter and Grossberg 1987, 1988; Bullock and Grossberg 1988, 1989; Gaudiano and Grossberg 1991, 1992; Bullock et al. 1993; Guenther 1995 |
| Kim et al. 2021, MPART (1.12.293) | partly | Pretrained BYOL and Parametric UMAP weights and the CNN architecture are not in the text; LPART and A-SOINN in prose and constants only; argmax tie-break absent | LPART (Kim et al. 2020); A-SOINN (Shen et al. 2011) |
| Grossberg 2021, canonical laminar circuit (1.12.301) | not-a-model | No equations, constants or step size; figures give wiring and sign conventions only | Cohen and Grossberg 1986, 1987 (masking field); cARTWORD (Grossberg and Kazerounian 2011, 1.12.302, in collection); LIST PARSE (1.12.454) |
| Grossberg 2021, LAMINART chapter (1.12.287) | not-a-model | No equations, rate values, strengths, kernels, step sizes or normalization constants; growth rules and the instar and outstar laws are not in the chapter; orientational tuning of simple cells is deferred to Chapter 11 | Grossberg and Williamson 2001 (developmental simulations) and Raizada and Grossberg 2001 (adult data), both in collection; the 3D account rests on FACADE, which the chapter defers to Chapter 11 |
| Grossberg 2021, conscious seeing (1.12.333) | not-a-model | No rate, shunting or signal equation for any named model; no weights, kernels, sizes or time constants; vigilance values not numeric | Fazl et al. 2008 (1.12.392); Foley et al. 2012 (1.12.499); Cao et al. 2011 (1.12.501); Chang, Grossberg and Cao 2014 (not in collection); Fang and Grossberg 2009 |
| Grossberg 2021, attention (1.12.351) | partly | Signal functions f_j, g_j, h_i unspecified; coefficients and vigilance unvalued; no integration method; inhibitory term of Eq 1 printed two ways | Grossberg 1968, 1969, 1973; Carpenter and Grossberg 1987 (1.89.21); Carpenter, Grossberg and Reynolds 1991 (1.12.315); Grossberg and Versace 2008 (1.12.348); dARTEX Eq A5 (not located) |
| Grossberg 2021, knowing to feeling (1.12.355) | partly | Signal function f has no printed form beyond f(w) = Cw on pp. 26 and 27, with C unvalued; constants A, B, C and values of I, J, delta I absent; READ learning laws in words only | Grossberg 1968d, 1969b (transmitter); Grossberg 1972a, 1972b (dipole); Grossberg and Schmajuk 1987 (1.12.369) |
| Grossberg 2021, learning maps to navigate space (1.12.368) | partly | Forms of f and g are symbols only; constants A, B, C, gamma, eta_m, lambda, mu_m unvalued; numerical method absent | Pilly and Grossberg 2012 (1.12.357, in collection), 2013a, 2013b, 2014 (2014 not in collection); Gnadt and Grossberg 2008 (1.12.328) |
| Grossberg 2021, overview (1.12.378) | not-a-model | No numbered or displayed model equations on 49 pages (two unnumbered signal-shape formulas sit in Figure 1.7, p. 11); no parameter values; no numerical method | Chapters 2 and 13 of the same book; Grossberg and Levine 1976; Carpenter and Grossberg 1987a |
| Grossberg 2021, how a brain makes a mind (1.12.350) | partly | Constants A, B, C, D, E, F, H, K, L, M_k, Gamma_j, mu and nu appear only as symbols, with the few printed values listed in the chapter's parameters; signal functions f_j, g_j and f_k are unspecified; no integration method, step size or initial condition is stated | None named; the chapter does not say how its constants are set |
| Grossberg 2021, Chapter 12 (1.12.394) | partly | The chapter is a survey of cited models and has no single equation set to port; the shunt factor w, attention values u_i and u_inf, decay ratio phi, bound M and shunt sequence theta_k have symbols only, with no values; no numerical method or step size; no parameter values for LIST PARSE, Masking Field, IOR, PHONET, ARTPHONE, ARTWORD, cARTWORD, lisTELOS or TELOS | Grossberg and Pearson 2008 (LIST PARSE, 1.12.454); Silver et al. 2011 (lisTELOS, 1.12.404); Boardman et al. 1999 (PHONET, 1.12.585); Grossberg, Boardman and Cohen 1997 (ARTPHONE, 1.12.311); Kazerounian and Grossberg 2014 (1.12.330, in collection) |
| Masuyama et al. 2022 (1.12.279) | partly | Printed rules conflict on recursion (page 5 stops at K = 2, Algorithm 2 recurses at K >= 2) and on edge-age placement; Gamma before lambda/2 points have arrived not printed | Cirrincione et al. 2020 (GH-EXIN parameters); Yamada et al. 2020 (HFTCA lambda); Henderson and Parmeter 2012 |
| Grossberg 2022, music (1.12.403) | not-a-model | Shunting membrane equations cited but not written; learned-weight laws, Masking Field growth rule, SpaN signal function and polyvalent gating rule have no printed form; no constants | Grossberg 1973, 1978a, 1978b; Cohen and Grossberg 1986, 1987; Grossberg and Pearson 2008 (1.12.454); Fiala et al. 1996 (1.12.409) |
| Zhang et al. 2023, PAN (1.12.277) | partly | Channel counts, pooling and widths of the convolutional network absent; constants a, b, c, e, m, n, beta, eta, M, N unvalued; f and g not formulated; decision thresholds not printed | Carpenter, Grossberg and Rosen 1991 and Carpenter and Grossberg 1987 (1.89.25) for the ART II base; the 1991 record in the collection is Fuzzy ART |
| Dresp-Langley 2023 (1.12.289) | partly | Eq 1 (p. 9) is printed, but a_i, b_i, d_j, c_ij have no functional forms or values, so it cannot run as a specific model; ART matching rules in words; Figure 3 has no weights or signs | Cohen and Grossberg 1983 (1.12.272, in collection) and Cohen 1988, which the paper cites for the equations |
| Wu et al. 2023, SMART navigation (1.12.294) | no | F2 decay rule and F3 episode learning law in words only; EM-ART and SM-ART learning equations not printed; alpha and SM-ART vigilance absent | EM-ART in Wang et al. 2012 (1.89.5); SM-ART in Hu et al. 2021 (not in collection) |
| Petrenko et al. 2024, START (1.12.336) | partly | No neurons or differential equations; rho_lb and rho_ub constrained but not given; bodies of f_T, f_M, f_N, f_L, f_V not written | Supplementary Table S1 for hyperparameters; Brito da Silva et al. 2019 and 2020; Kasuba 1993 (not in collection) |
| Petrenko 2024, dissertation (1.12.402) | partly | START functions named but not written; CMT feature rows not printed; DDVFA match, reset and update rules absent; c = 2.0 in Table 3 gives a range of (0, 2), not the (0, 1) the text states | DDVFA rules in Brito da Silva et al. 2020; Cohen and Grossberg 1983 (1.12.272) for a_i, b_i, d_k; Kohonen 1990 (not in collection) |
| Melton et al. 2025, Deep ARTMAP (1.12.246) | no | ART clustering rule, Simplified ARTMAP learning rule and map field learning rule not printed; bodies of classifyART and trainART missing | Fuzzy ART (1.12.275); Kasuba 1993 and Gotarredona et al. 1998 (not in collection) |
| Zangana, Mustafa and Omar 2025 (1.12.283) | not-a-model | No circuit, equation or parameter; accuracy figures have no protocol, network size or split; Figure 1 shows unnamed baseline bars with no printed values | Carpenter and Grossberg 1998, the ART book (not in collection) |
| Zangana, Mohammed et al. 2025 (1.12.288) | no | ART module given in prose and one inequality; no variant, vigilance, learning rate or choice function; CNN baseline has no source | The dynamics and parameters of the ART variant the module implements, which the paper does not name; a named CNN architecture with its layer parameters |
| Kamran et al. 2025, OART (1.12.300) | partly | Eq 1 as printed has no switch factor, so it updates every memory component; dictionary, clustering and encoder for beam features absent; the sigma behind the headline AUCs is not printed; SVM and autoencoder settings unprinted | Grossberg 1976 (1.12.278, 1.12.286); Brito da Silva et al. 2020; Schoelkopf et al. 2001 and Coates and Ng 2012 (not in collection) |
| Grossberg 2025, ChatSOME (1.12.321) | no | No parameter values; no connection signs or kernels for the ChatSOME stages | Grossberg 2023; Grossberg and Huang 2009 (record 1.12.329, dated 2008 in the title list); Huang and Grossberg 2010 and Grossberg and Pilly 2014 (not in collection) |
| Dekker, Rasilo and de Boer 2025 (1.12.358) | partly | Initial weights of a new category, tie-breaking and the permutation seed absent; effect of the ordered candidate list unverified; Latin vigilance range printed inconsistently | Carpenter and Grossberg 1987 (1.89.21); Brito da Silva et al. 2019 (learning rate above 1); Pellegrini 2020 and Beniamine et al. 2021 |
| Butz and Ray (1.12.251), year not printed | partly | Mapfield vigilances rho^ab and rho^ba only as symbols; size of the temporary vigilance increase absent; beta^ab and beta^ba unvalued; random seed and stopping rule absent | Carpenter, Grossberg and Rosen 1991 (1.12.275); Carpenter et al. 1992 (1.12.254); Tan 1995 (1.12.268, in collection) for the comparison |
| Preface (1.12.282), year not printed | not-a-model | Front matter; no circuit, equation or parameter value | Not applicable |
| Grossberg, learning to attend (1.12.390), 2021 | no | No numbered equations; signal functions, shunting constants and sigmoid parameters not printed; match-tracking vigilance update in words | Carpenter and Grossberg 1987a; Carpenter et al. 1991, 1992; Raizada and Grossberg 2001; Bhatt et al. 2007 (eq A5 not printed); Zaki et al. 2003 (eq 4, not printed) |
| Grossberg and Seidman, autism (1.12.396), year not printed (the text is dated August 2004; the catalog gives 2006) | partly | No iSTART equations; no ART or LAMINART equations printed; CogEM polyvalent constraint in words only | Carpenter and Grossberg 1991 (not in collection); Grossberg 1999b; Raizada and Grossberg 2003 (the records do not tie it to the 2001 technical report under 1.12.461, 1.12.500 and 1.12.528); Appendix B spectral timing equations are printed |
| Haque and Bhuiyan 2013 (1.89.20) | no | Gabor front end partly specified (kernel support, boundary handling, per-channel frequencies absent); binarization algorithm absent from the extracted text; its ten 3 by 3 fonts appear in Fig. 4 and are not transcribed; alpha and beta not given | Daugman 1985 and Buhmann et al. 1989 for the Gabor bank; the ART 1 equations from the literature |

## What the family leans on

The works below are the ones most often named in the builds-on fields of the 93 records of this family, as used or as the source of equations or parameters. Counts are approximate: they are the number of records whose builds-on list names the work in one of those roles.

Carpenter and Grossberg 1987, ART 1 and ART 2 (1.89.21 and 1.89.25), is named in about 45 records. It is in the collection. For the dimensionless form of its equations the paper cites Lin and Segal 1974, which is not in the collection; its STM and LTM equations are printed in the paper itself.

Carpenter, Grossberg and Rosen 1991, Fuzzy ART (1.12.275), is named in about 23 records. In the collection. Its neural realization, Carpenter, Grossberg and Rosen 1991c, is not.

Carpenter, Grossberg and Reynolds 1991, ARTMAP (1.12.315), is named in about 20 records, and Carpenter et al. 1992, fuzzy ARTMAP (1.12.254 and 1.89.35), in about 10. Both in the collection.

Grossberg 1976 (1.12.278 and 1.12.286) is named in about 15 records. In the collection. The 1967 to 1974 papers that the 1976 work builds on, and that the records name as sources of equations, are not.

Grossberg and Levine 1975 and Ellias and Grossberg 1975 are the sources of the STM analysis and the partial contrast in 1976 Part I. Neither is in the collection.

Cohen and Grossberg 1983, 1986 and 1987 (1.12.272, 1.12.303, 1.12.322), named in about 14 records. In the collection. They carry the general short-term memory class. The masking field is in the 1986 and 1987 papers, not in the 1983 paper (1.12.272).

Bullock and Grossberg 1988, VITE (1.12.363), named in about 10 records. In the collection. The later papers also cite the 1989 and 1991 Bullock and Grossberg work and the in-press versions. The 1991 work is in the collection as 1.89.34; the 1989 work and the in-press versions have no record in the collection.

Raizada and Grossberg, LAMINART (1.12.528 for the 2001 paper), named in about 13 records. The 2001 paper is in the collection under several records. Later records cite a 2003 Raizada and Grossberg paper for the LAMINART equations. The collection holds the 2001 technical report of the same title under 1.12.461, 1.12.500 and 1.12.528, which prints no equations; the records do not establish that the 2003 paper is that text.

Grossberg and Versace 2008, SMART (1.12.348), named in about 7 records. In the collection.

Grossberg and Pearson 2008, LIST PARSE (1.12.454), named in 2 records. In the collection.

Grossberg 1973 and 1968 to 1969, the gated dipole and transmitter papers, named in about 9 and 5 records. Neither in the collection.

Carpenter 1997, distributed ART (1.89.23), named in about 6 records. In the collection. Carpenter 1994, Carpenter and Gjaja 1994 and Carpenter and Markuzon 1998 are named in several records and are not in the collection.

Tan 2004, FALCON, named in 2 records. Not in the collection. The Tan 2007 and 2008 papers in the family depend on it for the reinforcement architecture.

Gaudiano and Grossberg 1991 and 1992 (vector associative map, nonmonotonic habituation) are named in about 8 records. Not in the collection.

Grossberg, Boardman and Cohen 1997 (1.12.311) and Grossberg and Myers 1999 (1.12.389), the speech models, are in the collection and are used by several family records.

Kosko 1986, Zadeh 1965, Hodgkin and Huxley 1952, Schwartz 1980, Watkins 1989 and the Repp stimuli are cited for equations or data in the family. None is in the collection.

## Corrections and disagreements between papers

Some of the same work is in the collection under two records that disagree. The Fuzzy ARTMAP records 1.12.254 (no) and 1.89.35 (partly) differ in their blocker lists: 1.12.254 lacks the Fuzzy ART equations and the rho_a update, while 1.89.35 has 49 numbered equations and four blocker groups: gamma, the two-spiral encoding, the function task's input form, and the circle run's alpha and geometry. The Fusion ARTMAP records 1.89.27 (not-a-model) and 1.89.28 (no) differ in the same way: 1.89.27 prints no equation, and 1.89.28 has one. Part II of record 1.12.370 contains no simulations. It prints the gain of Eq 13 as H on p. 9 and uses L in the prose on p. 10 and in Eq 30 on p. 11, and it prints Eq 32 with -Ax1 where its own form suggests -Ax2. The two Grossberg 2020 records (1.12.325 and 1.12.327) have the same title and year and carry the same port verdict, no.

The two Carpenter and Grossberg 2009 records (1.12.309 and 1.12.312) share a title and year. The first gives partly and the second no, and the records do not settle whether one text or two stands behind them.

On Markram and Tsodyks, Carpenter 1997 (1.89.23, p. 2) claims a qualitative resemblance of dART to the redistribution of synaptic efficacy. Carpenter and Milenova 2000 (1.12.259) claims a quantitative match in its abstract, and its body gives only the qualitative pattern. The record reads the abstract claim as unsupported by any figure in that paper.

On reinforcement-learning trial counts, the three Tan papers give different figures for the backpropagation comparator: 50,000 trials in Tan 2007 (1.89.26, p. 5), more than 40,000 in the text of Tan, Carpenter and Grossberg 2007 (1.89.29), while Fig. 2 on p. 8 has the BP-Q learner crossing 90 percent near 32,000, and about 40,000 in Tan, Lu and Xiao 2008 (1.89.30, p. 13). The comparators and criteria differ, and the source does not say whether the 40,000 figure is read from Fig. 2 or comes from a separate run.

On the speech line, Grossberg and Myers 1999 (1.12.389) and the ARTPHONE paper (1.12.311) are the places where the habituative gate and the mismatch reset are applied to speech. Grossberg 2003 (1.12.356) summarizes both. The 2003 review's own figure 7 prints panel (a) only, while the text describes simulations.

On the attention line, Fazl et al. 2008 (1.12.392) names Fuzzy ARTMAP in one section and Fuzzy ART in its appendix, and the equations are Fuzzy ART's. The paper gives a 98.1 percent accuracy in the abstract and 98 percent in the body. Cao et al. 2011 (1.12.501) cites Fazl et al. as 2009, while the catalog has 2008.

On the laminar line, Raizada and Grossberg 2001 (1.12.528) is the 2001 technical report of the laminar theory. Later records cite a 2003 article for LAMINART, which these records do not tie to it. The text is under three records, 1.12.461, 1.12.500 and 1.12.528, all with the same title; 1.12.500 carries the catalog year 2003, while its text is dated December 2001. 
On the 2021 to 2025 reviews, Grossberg 2021 (1.12.351) prints the inhibitory term of its Eq 1 as G_ji Y_ij Z_ji on p. 5 and as G_ji Y_ji Z_ji in the p. 6 prose. Franklin and Grossberg 2017 (1.12.381) gives three forms of the spectral gate. Eq 23 prints g = [fy - 0.03]+ on PDF p. 44. The prose on PDF p. 22 writes g = fz, and the Figure 11 caption and the text on PDF p. 28 write g = fy and h = 8gz; Eq 18 prints h = 8fyz.

On engineering claims, Haque and Bhuiyan 2013 (1.89.20) reports better recognition than four methods without saying whether they were rerun on the same probes. Meng et al. 2019 (1.12.295) gives 20 epochs for EWKM and FGKM during parameter selection (Section 6.5.2) and 100 epochs for the other baselines (Section 6.5.3); the two sections do not conflict. It also gives the DSC-Nets architecture two ways (4096-4096-512 in the Table 2 caption, 4096-4096-2048 with a 512-unit layer in Section 6.5.1). Zangana et al. 2025 (1.12.288) claims accuracy above 95 percent on all data sets, while its Table 1 gives 94.8 on Yale. Its F1 equation (4) has the product of precision and recall in the denominator, which as printed equals 2 for any input. Petrenko 2024 (1.12.402) claims that CNN DeepART beats FuzzyARTMAP in all eight accuracy cells of Table 7, but MLP DeepART is below FuzzyARTMAP in three of those eight cells.

Two records carry catalog metadata that differs from the paper. The catalog lists Carpenter and Grossberg 2014 (1.12.290) with another article's title and author list, and whether the attached PDF is that article is unresolved. The catalog record of Grossberg 1987 (1.89.18) has a user name in the author field and a year of 2003, where the paper's first page gives Stephen Grossberg, 1987.

Year mismatches between the catalog and the paper's own text are recorded for Tan 2007 (1.89.26, catalog 2006, venue 2007), Fazl et al. 2008 (catalog 2008, cited as 2009), Dranias et al. (2007 against 2008), Brown et al. (2003 against 2004), and Grossberg, Srinivasan and Yazdanbakhsh (2014 against 2015).

## Open points

The records do not settle the constants of most papers in the family. In most records the constants are absent from the paper itself, and a port has to take them from the predecessor papers. For the Grossberg 1967 to 1974 papers, Lin and Segal 1974, and Carpenter and Grossberg 1991, the predecessor is not in the collection, so the dimensionless form that the ART 1 paper cites to Lin and Segal has no source in the collection. The ART 1 short-term and long-term equations themselves are printed in 1.89.21.

The mapping between the 1976a and 1976b labels, and between the 1987a and 1987b labels, to specific records in the collection is not settled. Citing papers use the labels inconsistently.

The first definitions of the masking field and of match tracking are settled here only within the family. Earlier papers outside the family may define them before 1976.

The catalog gave 2000 for Carpenter 1999 (1.12.242); its technical report is dated November 1999, the commentary prints no year of its own, and the record now gives 1999. The catalog gives 2000 for Grossberg and Myers 1999 (1.12.389), whose printed year is 1999. The attentional shroud of Fazl et al. 2008 is claimed at pp. 2 to 13 and implemented as a mechanism at pp. 47 to 49. The record lists both authors for Carpenter and Grossberg 2009 (1.12.309). The catalog gives Grossberg and Seidman (1.12.396) the year 2006, and the text is dated August 2004.

The Preface (1.12.282) has no printed book title in running text, no byline and no year. The page 1 heading, "Biological intelligence in sickness, health, and technology", is a candidate title that the text does not confirm. Its chapter plan (laminar design in Chapter 10, 3D LAMINART in 11, cARTWORD and LIST PARSE in 12) is the preface's own list, checked on the page; the chapters are not in the collection.

The vigilance values for the disorder predictions in Grossberg (1.12.390) and Grossberg and Seidman (1.12.396) are not printed, so the accounts of amnesia, autism and Alzheimer's disease in those papers are qualitative.

The numbers that the 2021 to 2025 reviews cite from their predecessors (for example, the ABCAD list results drawn from Carpenter and Grossberg 1987 in Grossberg 2020, and the 16.15 percent error reduction in Grossberg 2025) are taken from earlier work and have not been checked here.

## Bearing on lamina

The table gives, for each package in lamina that the family touches, the family records that bear on it, what a port can take from them, and what blocks it. Where the family does not touch a package, the table says so.

| Package | Family records that bear on it | What a port can take | What blocks it |
| --- | --- | --- | --- |
| kernel | Grossberg 1976 Part I (1.12.278), p. 2; Grossberg 1988 (1.12.367), p. 7 and p. 22; Grossberg 1980 (1.12.380), p. 14 to 15 | The general shunting form and the Cohen-Grossberg system (1.12.367, Eqs 13 and 14, PDF p. 9) | Signal functions f, g are unspecified in most records (1.12.278, 1.12.403); 1.12.355 gives f only as Cw with C unvalued; constants are unvalued in nearly every record |
| pathway | Habituative gate: 1.12.369 p. 6, 1.12.311 PDF p. 11, 1.12.389 PDF p. 62. Gated LTM: 1.12.278 p. 5. Presynaptic gating: 1.12.369 p. 14 | The READ equations as printed in 1.12.369 (53 numbered equations) | The simulation inputs J, S_k, I and the integrator are not printed (1.12.369) |
| layer | Folded feedback: 1.12.528 PDF p. 7 to 9 (no kernels); layer 6 to 4 on-center off-surround: 1.12.365 p. 24, 1.12.301 Sec. 4.3 and 4.4 | The layer roles and their connections as verbal wiring | Raizada and Grossberg 2001 prints no cell equations, weights or kernel widths; the layer equations are cited to Raizada and Grossberg 2003, which the records do not tie to the 2001 technical report under 1.12.461, 1.12.500 and 1.12.528. Raizada and Grossberg 2000 (1.12.456, in collection, outside this family) prints 23 numbered equations for the layer 6, layer 4 and layer 2/3 stages |
| cartword | ARTWORD (Grossberg and Myers 1999, 1.12.389) is the family's word model. cARTWORD (Grossberg and Kazerounian 2011, 1.12.302, in collection) is named by 1.12.301, 1.12.394 and 1.12.403 without the family printing its equations | The ARTWORD structure: item working memory with shunting dynamics, list chunks, habituative gates, resonant transfer (1.12.389, p. 60 to 62) | theta_1 to theta_8 are fitted and unprinted; the eta values for Sections 6.3, 6.4 and 7 are inferred |
| listparse | LIST PARSE is used by 1.12.379 (PDF p. 24 to 26), 1.12.341 (Sections 6.9 and 6.10), 1.12.301 (Sec. 6.1), 1.12.394 and 1.12.403. The primary LIST PARSE paper (1.12.454) is in the collection but outside the family | The item-order-rank structure and masking field as a verbal design | Masking Field growth rule has no printed form (1.12.379, 1.12.403); constants come from Cohen and Grossberg 1986 and 1987 (1.12.303, 1.12.322) |
| kg14 | The family does not name kg14. The closest mechanism is the list-chunk masking field (1.12.335 p. 15; 1.12.389 p. 61; 1.12.379) | Whether the family's masking field is the mechanism behind the kg14 chunk field is for the lamina side to settle. The family does not say | The family gives no equations for the masking field's growth or inhibition beyond the cited Cohen and Grossberg papers |
| laminart | Grossberg 1999 (1.12.365, no); Raizada and Grossberg 2001 (1.12.528, not-a-model); Grossberg 2000 (1.12.284, not-a-model); Grossberg 2013 (1.12.373, no); Grossberg 2005, 2006 and 2021 reviews (not-a-model); Grossberg 2020 reviews (no) | The matching rule and the folded layer 6 to 4 feedback as verbal design, and the Grossberg 2021 (1.12.301) summary of the circuit | No family record prints a LAMINART kernel, weight or cell equation. Raizada and Grossberg 2000 (1.12.456, outside this family) prints the cell equations, but gives its W+, W- and H kernel values only as colour-scale figures; the 2003 article that later records cite is not tied to the 2001 technical report under 1.12.461, 1.12.500 and 1.12.528 |
| lightness | Grossberg 2018 (1.12.406, HLAW and BHLAW at p. 27 to 28); Grossberg and Zajac 2017 (1.12.408, p. 64) | The qualitative rule that the highest-contrast region is read as white, and its BHLAW variant | No equations; the lightness solver is in Hong and Grossberg 2004 (1.12.306, in collection, outside the family), which 1.12.408 names as a source |
| fillingin | Boundary-gated filling-in: 1.12.284 p. 9; 1.12.408 p. 17 (filling-in in FIDOs); 1.12.406 (no equations) | The verbal design: boundary-gated filling-in in FIDOs | No equations in the family; 1.12.333 names Fang and Grossberg 2009 (stereograms, in collection outside the family) as its source |
| match | ART 1 (1.89.21, partly), ART 2 (1.89.25, partly), ART 3 (1.89.22, partly), Fuzzy ART (1.12.275, partly), Fuzzy ARTMAP (1.89.35, partly), fusion ART (1.89.29, partly), dART (1.89.23, partly) | ART 2 prints the F1 short-term equations, the F2 and long-term equations, and the reset condition (1.89.25, p. 7 to 9). Fuzzy ART prints the choice, match and reset and the learning law (1.12.275, p. 6). dART (1.89.23) is partly, with its Section 7.1 worked example fully printed | The ART 1 paper cites Lin and Segal 1974, not in the collection, for the dimensionless form of its STM and LTM equations; the equations are printed in 1.89.21. Vigilance and choice constants are unvalued in most records. Match tracking's rho_a update is not printed in 1.12.254 |
| learning | Gated steepest-descent instar (1.12.390 PDF p. 17 to 18; 1.12.351 p. 5); outstar with sampling signals (1.12.381 PDF p. 43 to 44); distributed instar and outstar with dynamic weight (1.89.23 p. 5 to 10); fast learning (1.12.275 p. 6); map field (1.12.315) | Fuzzy ART's fast-learning update (1.12.275, p. 6) can be taken from the printed law; the minimax rule of fusion ARTMAP is in words only (1.89.27) | The outstar source (Grossberg 1969) is not in the collection. Other reported simulations of the distributed laws are blocked by the eta_ij distribution and the phi(t) rate (1.89.23). The map field law is not printed in 1.12.254 |

## Papers in the family, by year

The list gives first author, year, short title and tumbler. The list gives the printed year for 88 of the 93 records. Four records without a printed year are at the end. Grossberg 2000 (1.12.284) sits in year order with its catalog year and no printed year.

- 1976, Grossberg, Part I, adaptive pattern classification (1.12.278)
- 1976, Grossberg, Part II, feedback and expectation (1.12.286)
- 1980, Grossberg, how does a brain build a cognitive code (1.12.380)
- 1986, Grossberg and Stone, word recognition and recall (1.12.335)
- 1987, Grossberg and Schmajuk, READ circuit, record A (1.12.369)
- 1987, Grossberg and Schmajuk, READ circuit, record B (1.12.370)
- 1987, Grossberg, competitive learning (1.89.18)
- 1987, Carpenter and Grossberg, ART 1 (1.89.21)
- 1987, Carpenter and Grossberg, ART 2 (1.89.25)
- 1988, Grossberg, nonlinear neural networks (1.12.367)
- 1990, Carpenter and Grossberg, ART 3 (1.89.22)
- 1991, Carpenter, Grossberg and Rosen, Fuzzy ART (1.12.275)
- 1991, Carpenter, Grossberg and Reynolds, ARTMAP (1.12.315)
- 1992, Carpenter et al., Fuzzy ARTMAP, record A (1.12.254)
- 1992, Carpenter et al., Fuzzy ARTMAP, record B (1.89.35)
- 1993, Carpenter and Ross, ART-EMAP (1.12.362)
- 1993, Asfour et al., Fusion ARTMAP, technical report (1.89.27)
- 1993, Asfour et al., Fusion ARTMAP, record B (1.89.28)
- 1996, Georgiopoulos et al., order of search in fuzzy ART (1.12.292)
- 1997, Wang et al., wavelet-based ART texture identification (1.12.258)
- 1997, Grossberg, Boardman and Cohen, ARTPHONE (1.12.311)
- 1997, Carpenter, distributed ART (1.89.23)
- 1999, Carpenter, commentary on localist and distributed codes (1.12.242)
- 1999, Grossberg, the link between brain learning, attention and consciousness (1.12.365)
- 1999, Grossberg and Myers, ARTWORD (1.12.389)
- 2000, Granger et al., incomplete data in fuzzy ARTMAP (1.12.250)
- 2000, Carpenter and Milenova, ART for medical data (1.12.259)
- 2000 (catalog year, no year printed), Grossberg, linking mind to brain (1.12.284)
- 2000, Caudell and Healy, LAPART-2 (1.12.317)
- 2000, Grossberg, the complementary brain (1.12.323)
- 2001, Raizada and Grossberg, laminar architecture of cortex (1.12.528)
- 2003, Grossberg, resonant neural dynamics of speech perception (1.12.356)
- 2004, Grossberg et al., ARTSTREAM (1.12.324)
- 2005, Grossberg, linking attention to learning (1.12.266)
- 2006, Mahyabadi et al., facial detection with ART 2A (1.12.255)
- 2006, Grossberg, unified theory of neocortex (1.12.414)
- 2007, Vieira and Lee, ART with recurrent networks (1.12.276)
- 2007, Grossberg, consciousness CLEARS the mind (1.12.320)
- 2007, Tan, direct code access (1.89.26)
- 2007, Tan, Carpenter and Grossberg, intelligence through interaction (1.89.29)
- 2008, Cano-Izquierdo et al., dFasArt (1.12.261)
- 2008, Gnadt and Grossberg, SOVEREIGN (1.12.328)
- 2008, Fazl et al., view-invariant object category learning (1.12.392)
- 2008, Yap et al., hybrid ART-GRNN (1.89.13)
- 2008, Tan, Lu and Xiao, TD-FALCON with delayed feedback (1.89.30)
- 2009, Carpenter and Grossberg, encyclopedia entry A (1.12.309)
- 2009, Carpenter and Grossberg, encyclopedia entry B (1.12.312)
- 2010, Tscherepanow, TopoART (1.12.269)
- 2011, Cao, Grossberg and Markowitz, pARTSCAN (1.12.501)
- 2011, Tscherepanow, extended TopoART (1.89.15)
- 2012, Wang et al., episodic memory (1.89.5)
- 2013, Grossberg, ART review (1.12.373)
- 2013, Haque and Bhuiyan, face recognition with Gabor filters (1.89.20)
- 2014, Carpenter and Grossberg, ART encyclopedia review (1.12.290)
- 2015, Subagdja and Tan, sequential inferences over episodic memory (1.89.6)
- 2016, Gracia and Sudha, ART2 web prefetching (1.12.296)
- 2017, Mishchenko, FIART (1.12.274)
- 2017, Franklin and Grossberg, nSTART (1.12.381)
- 2017, Grossberg and Zajac, how humans consciously see paintings (1.12.408)
- 2018, Grossberg, desirability and credit assignment, pART (1.12.379)
- 2018, Grossberg, how we see art (1.12.406)
- 2019, Gavrilov and Alsova, ART-2 time series (1.12.252)
- 2019, Meng et al., salience-aware ART (1.12.295)
- 2019, Grossberg, embodied brain of SOVEREIGN2 (1.12.341)
- 2019, Brito da Silva, Elnabarawy and Wunsch, ART survey (1.12.391)
- 2020, Brito da Silva, Rayapati and Wunsch, iCVI-ARTMAP (1.12.318)
- 2020, Grossberg, path toward explainable AI, record A (1.12.325)
- 2020, Grossberg, path toward explainable AI, record B (1.12.327)
- 2021, Kim et al., message passing ART (1.12.293)
- 2021, Grossberg, canonical laminar circuit (1.12.301)
- 2021, Grossberg, conscious seeing and invariant recognition (1.12.333)
- 2021, Grossberg, attention: multiple types (1.12.351)
- 2021, Grossberg, from knowing to feeling (1.12.355)
- 2021, Grossberg, learning maps to navigate space (1.12.368)
- 2021, Grossberg, overview of complementary computing (1.12.378)
- 2021, Grossberg, learning to attend, recognize and predict (1.12.390)
- 2021, Grossberg, from seeing and reaching to hearing and speaking (1.12.394)
- 2022, Masuyama et al., divisive hierarchical ART topological clustering (1.12.279)
- 2022, Grossberg, music learning and performance (1.12.403)
- 2023, Zhang et al., PAN, pretrained back-propagation ART (1.12.277)
- 2023, Dresp-Langley, the Grossberg code (1.12.289)
- 2023, Wu et al., self-organizing memory for navigation (1.12.294)
- 2024, Petrenko et al., symbolic tree ART (1.12.336)
- 2024, Petrenko, lifelong learning with ART, dissertation (1.12.402)
- 2025, Melton et al., Deep ARTMAP (1.12.246)
- 2025, Zangana, Mustafa and Omar, ART in image processing (1.12.283)
- 2025, Zangana, Mohammed et al., ART face recognition (1.12.288)
- 2025, Kamran et al., explainable one-class ART (1.12.300)
- 2025, Grossberg, autonomous adaptive intelligence and AGI (1.12.321)
- 2025, Dekker, Rasilo and de Boer, inflection classes with ART (1.12.358)
- No year in the record: Butz and Ray, bidirectional ARTMAP (1.12.251)
- No year in the record: book preface (1.12.282)
- No year printed: Grossberg and Seidman, neural dynamics of autistic behaviors (1.12.396); the text is dated August 2004, and the catalog gives 2006
