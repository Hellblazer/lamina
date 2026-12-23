# The ARTMAP supervised family

## Scope

The family holds 59 papers in the corpus, from Carpenter et al. 1991 (1.12.315) to Melton et al. 2025 (1.12.246). Fifty-four carry a year in the records, and five have none: Carpenter and Govindarajan (1.12.248), Carpenter and Wilson (1.12.249), Butz and Ray (1.12.251), Carpenter and Ravindran (1.12.257) and Carpenter et al. on land use (1.12.270). Of the dated papers, 12 fall in the 1990s, 25 in 2000 to 2009, 9 in 2010 to 2019 and 8 from 2020. The family's core is the ARTMAP line: a supervised network that pairs an ART module for inputs with one for labels, joined by a map field, and its descendants. A second group consists of application papers that test those models on remote sensing, speech, radar, medicine and buildings. A third group is review and encyclopedia material by the same authors, most of it from Grossberg, which restates ART and its laminar extensions without new results.

The port verdicts in the records class no paper as yes for a lamina port, 39 as partly, 13 as no and 7 as not-a-model. Of the two records of Asfour et al. 1993, 1.89.28 is marked no and 1.89.27 is not-a-model. The verdicts are those in the records, and two records of the same paper disagree in several places (see Corrections).

## How the models developed

The sequence below follows the years in the records and the papers' own lineage. Each step names what it added and where.

1. ARTMAP, Carpenter et al. 1991 (1.12.315). Two ART 1 modules, ART_a and ART_b, are joined by a map field. Match tracking raises the ART_a vigilance after a wrong prediction (mechanism p. 20), and the map field is defined at p. 18. The record counts 65 numbered equations. The paper tests on the UCI mushroom database.

2. Fuzzy ARTMAP, Carpenter et al. 1992 (1.12.254; the same paper again as 1.89.35). The ART 1 modules become fuzzy ART modules (Carpenter et al. 1991, Fuzzy ART, 1.12.275, in the collection). Complement coding (p. 4 to 5 of 1.12.254) and hyperrectangle categories come with this step. Voting over several input orderings is introduced at p. 3 of 1.12.254. The 1.89.35 record adds a bounded-category result and the letter benchmarks, and the records give it 49 numbered equations against none for 1.12.254.

3. Sequence memories, Bradski et al. 1992 and 1994 (1.12.256 and 1.12.271). STORE 1 to STORE 3 keep the order of a sequence as relative activation levels. The invariance principle and the normalization rule are stated in 1.12.271 (the invariance principle and the normalization rule are both at p. 3). ARTSTORE, the architecture that combines ART with STORE, is named with a citation to Bradski et al. 1992; no ARTMAP experiment is reported.

4. ART-EMAP, Carpenter and Ross (1.12.362). The network gains a power-rule contrast enhancement (p. 15), a decision criterion that withholds a prediction until one class leads by a set ratio (p. 19), a medium-term accumulation under a decreasing criterion (pp. 24 and 26) and rehearsal learning (p. 29). These are multi-view and evidence-accumulation steps.

5. Fusion ARTMAP, Asfour et al. 1993 (1.89.27 and 1.89.28). Each sensor channel has its own fuzzy ART module, and the channel codes feed a global module. Parallel match tracking raises every channel vigilance, and selective reset resets only the poorest-matching channel (PDF pp. 2 and 4 of 1.89.27). The 1.89.28 record also describes a gain control that gives each channel a data or a teaching role, and a nonspecific feedback signal to the channel modules (Figure 2a, p. 8 of 1.89.28).

6. Gaussian ARTMAP, Williamson 1995 (1.89.11). Fuzzy ARTMAP's hyperrectangles are replaced by separable Gaussians, each with a mean, a per-dimension variance and a count (mechanism p. 10). Choice and match both use a Gaussian discriminant (pp. 10 and 12).

7. Distributed ART and dARTMAP, Carpenter 1997 (1.89.23). The coding field may activate many nodes at once. Each path carries a rectified dynamic weight whose adaptive threshold moves under distributed instar or outstar laws (pp. 5 to 11). The paper states that dART is computationally equivalent to fuzzy ART, and dARTMAP to fuzzy ARTMAP (Sections 1.1 and 2.1). Its record counts 85 numbered equations.

8. Negative match tracking and learning of unfamiliar classes, Granger et al. 2000 (1.12.250 and 1.12.347). MT- is the variant that raises vigilance after an incorrect prediction (p. 2 of 1.12.250; p. 16 of 1.12.347). ARTMAP-FD and learning of unfamiliar classes are at p. 5 of 1.12.250 (results on p. 6) and in Sections 5.6 to 5.8 of 1.12.347. The two records treat one radar data set. Carpenter and Markuzon 1998 is the source the papers cite for MT-, and it is not in the collection.

9. Default ARTMAP, Carpenter 2003 (1.89.24). This is a fixed parameter set and procedure for the family: complement coding, a coding field of committed nodes, winner-take-all training with fast learning in one epoch, distributed testing through the increased-gradient CAM rule, and five voting networks. The paper prints Table II with eight default values. Carpenter 2003 (1.12.244) argues for distributed output coding over winner-take-all coding, and it names default ARTMAP as the network it uses.

10. Rule extraction from trained ARTMAP, Carpenter et al. 2004 and 2005 (1.12.253, 1.12.245, 1.12.263). A post-training step counts co-predictions, forms implication rules with confidence, merges mutually implying classes and assigns levels. The mechanisms sit at pp. 3 to 5 of 1.12.245. Carpenter et al. 2004 (1.12.253) describes the rule step in prose only, with no rule list, confidence values or count printed. Carpenter, Martens and Ogas 2005 (1.12.263) applies the same kind of procedure to Monterey and Boston remote-sensing imagery; the Boston scene is Landsat 7 TM.

11. Bayesian ARTMAP, Vigdor and Lerner 2007 (1.89.12). Hyperrectangles become multidimensional Gaussians. The winner is the maximum a posteriori category (p. 3), and a hypervolume bound limits growth (p. 3).

12. Relevance weights, Andonie and Sasu 2006 (1.89.7). Each map-field weight becomes a relevance-weighted running average (eq 37, p. 6). The paper extends Carpenter et al. 1992 and compares its simulated results with those of fuzzy ARTMAP and PROBART (Marriott and Harrison 1995).

13. Fusion ART, Tan et al. 2007 (1.89.29). K pattern channels share one category field, each with its own choice, learning rate, contribution and vigilance. One channel reduces to ART and two to ARAM (Tan 1995, 1.12.268).

14. Laminar and cortical applications, Bhatt et al. 2007 (1.12.359), Grossberg and Huang 2008 (1.12.329), Ames and Grossberg 2008 (1.12.372) and Fazl et al. 2008 (1.12.392). The first links distributed ART to a laminar model of LGN, V1 and V2 (dARTEX). The later three use ART modules for scene classification (ARTSCENE, with Default ARTMAP classifiers), speaker normalization (NormNet, with fuzzy ARTMAP) and object learning (ARTSCAN, with Fuzzy ART view categories). Form-fitting surface shrouds as attention are set out in full in 1.12.359.

15. Biased ART and self-supervised ARTMAP, Carpenter and Gaddam 2009 (1.12.374) and Amis and Carpenter 2009 (1.12.375). Biased ART adds a featural bias that grows on the features of a wrongly predicted category and acts only during search (bias vector pp. 20 and 22). Self-supervised ARTMAP is a two-stage protocol on distributed ARTMAP. Stage 1 learns from partly specified labelled inputs with winner-take-all coding; Stage 2 learns from fully specified unlabelled inputs with distributed coding and an undercommitment term (pp. 15, 17 and 18; Stage 2 at pp. 20 and 46 to 47).

16. Later applications and models, 2011 to 2025. The GPU port of fuzzy ARTMAP and SOON (1.12.265), TopoART-R for regression (1.89.15), the boiler controller (1.12.291), Bayesian ARTMAP for regression (1.89.14), START for symbolic trees (1.12.336 and 1.12.402), DeepART (1.12.402, Paper III) and Deep ARTMAP (1.12.246) all build on ART matching, and several use the ARTMAP map field. Face recognition with Gabor features (1.12.260) applies an ARTMAP classifier, and the paper does not say that it builds on any earlier work.

17. Reviews and surveys. Carpenter and Grossberg 2009 (1.12.309 and 1.12.312), Carpenter and Grossberg 2014 (1.12.290), Brito da Silva et al. 2019 (1.12.391) and Grossberg's reviews and essays from 2013 to 2023 (1.12.373, 1.12.341, 1.12.325, 1.12.327, 1.12.351, 1.12.313, 1.12.390) summarize the family. The survey of Brito da Silva et al. gives printed update rules for many ART-family models, and prose only for some (Fuzzy Min-Max, LAPART and SMART among them), across unsupervised, classification, regression and reinforcement learning.

Cano-Izquierdo et al. 2008 (1.12.261) extends FasArt, a fuzzy ARTMAP-style architecture, into dFasArt, with the unit activation, RESET level and committed-unit weights as leaky integrators (eqs 11 to 13, p. 3). These reduce to static FasArt for constant input and matched decay and gain constants (p. 3). The evidence is qualitative and compares only with static FasArt (Figs. 22 and 23, pp. 8 to 9); Fuzzy ARTMAP is discussed on p. 7 but not simulated.

## Mechanisms and where each is defined

The table gives the first place in this family where a mechanism appears, by tumbler and page where the records give one. Where the mechanism is older than the family, the earlier paper is named and marked as in or out of the collection.

Complement coding enters this family in Carpenter et al. 1991 (1.12.315, p. 18), which credits the step to Fuzzy ART (Carpenter et al. 1991, 1.12.275) and to Grossberg (1982, 1984). It is restated for fuzzy ART in Carpenter et al. 1992 (1.89.35, p. 4). Fuzzy ART's complement-coded input is in Carpenter et al. 1991 (1.12.275, in the collection).

Match tracking is defined in Carpenter et al. 1991 (1.12.315, p. 20). Fuzzy ARTMAP restates it (1.12.254, pp. 3 to 4), Fusion ARTMAP makes it parallel across channels (1.89.27, PDF pp. 3 to 4 and 7), and Tan (1995, 1.12.268) gives a match-tracking step in words, with no increment printed on any page.

The MT- variant appears in Granger et al. 2000 (1.12.250, p. 2), which does not use the phrase match tracking, and again in 1.12.347 (p. 16). The papers cite Carpenter and Markuzon 1998 for it, and that paper is not in the collection.

The map field is defined in Carpenter et al. 1991 (1.12.315, p. 18), with the inter-ART reset at p. 19 of the same paper.

The orienting reset and vigilance are at p. 16 of 1.12.315. The F2 choice function is at p. 14 and fast top-down learning at p. 15. The ART 1 search cycle itself is in Carpenter and Grossberg 1987 (1.89.21, in the collection).

Voting over input orderings is introduced in Carpenter et al. 1992 (1.12.254, p. 3) and worked in 1.89.35 (p. 9). Voting over several networks, as in default ARTMAP, is in Carpenter 2003 (1.89.24).

The hyperrectangle category is set out in Carpenter et al. 1992 (1.89.35, pp. 5 to 6) and analysed for choice order in Georgiopoulos et al. 1996 (1.12.292, Results A to D at pp. 9 and 14).

Selective reset, the credit-assignment step of Fusion ARTMAP, is in Asfour et al. 1993 (1.89.27, PDF pp. 2 and 4; 1.89.28, p. 4).

The decision criterion and medium-term accumulation are in Carpenter and Ross (1.12.362, pp. 19 and 24). Rehearsal learning is in the same paper, with its equations at p. 29.

The separable Gaussian category is in Williamson 1995 (1.89.11, p. 10). The indicator vector for missing components is in Granger et al. 2000 (1.12.250, p. 3), and learning of unfamiliar classes in the same paper at p. 5 and in 1.12.347 in Section 5.7, with results in Section 5.8. Familiarity discrimination is at p. 5 of 1.12.250 and p. 20 of 1.12.347.

Distributed coding with dynamic weights is defined in Carpenter 1997 (1.89.23, pp. 5 to 7). The choice-by-difference and Weber-law signal rules are at pp. 5 to 6 of the same paper. The CAM rule with power law and Q-max is at p. 7, and the increased-gradient CAM rule that Carpenter 2003 uses for distributed testing is at p. 5 of 1.89.24.

The shunting on-center off-surround competition appears in the laminar and scene papers (1.12.359, 1.12.329) and in the review 1.12.320, and its foundation is Cohen and Grossberg 1983 (1.12.272, in the collection).

The surface shroud as attention is in Bhatt et al. 2007 (1.12.359; the V1 attentional gain at p. 29). Fazl et al. 2008 (1.12.392, p. 23 and pp. 45 to 47) uses it in head-centred space.

Bias on search is in Carpenter and Gaddam 2009 (1.12.374, bias vector at pp. 20 and 22; bias update at pp. 15 and 22).

The undercommitment term and the Stage 1 and Stage 2 learning of self-supervised ARTMAP are in Amis and Carpenter 2009 (1.12.375, undercommitment at pp. 15 and 17 to 18; Stage 2 coding at p. 20 and its testing at pp. 46 to 47).

Probabilistic class inference with posterior weights is in Vigdor and Lerner 2007 (1.89.12, p. 3 for the maximum a posteriori choice and hypervolume vigilance) and in Sasu et al. 2013 (1.89.14, p. 4 for the Gaussian categories and the map field).

Relevance-weighted map-field updates are in Andonie and Sasu 2006 (1.89.7, eqs 15, 16, 37 and 38).

Dual vigilance and distributed dual vigilance are in Petrenko et al. 2024 (1.12.336, pp. 11 and 12) and in Petrenko 2024 (1.12.402).

The inter-ART map field of layered networks is in Melton et al. 2025 (1.12.246, pp. 3 and 4).

## Port state

The table lists each paper's verdict and the main blockers. Where a source is named for the missing pieces, it is given. Tumblers are the corpus's own. A source marked "not in collection" was not found in the title list by author or title.

| Paper | Verdict | What blocks a port | Where the missing pieces are |
| --- | --- | --- | --- |
| Carpenter et al. 1991 (1.12.315) | partly | Values of alpha, beta, gamma, rho_b, the map-field vigilance and threshold, and the F1 threshold are not printed; the tie rule in Section 4.2 conflicts with Appendix A1.1; eq 5 has a right-hand condition that is unresolved on the page images | Full ART 1 system in Carpenter and Grossberg 1987 (1.89.21, in collection) |
| Carpenter et al. 1992 (1.12.254) | no | Fuzzy ART choice, search and learning equations are not printed; the exact match-tracking update of rho_a and the map-field learning law are not printed; vigilance and learning-rate values are not printed; the architecture is given in words and one figure, with no numbered equations | Carpenter et al. 1991 (1.12.275, in collection) |
| Carpenter et al. 1992 (1.89.35) | partly | Input normalization gamma not printed; no complement-coded input for the function task; eqs 43 and 44 give the same index for the two-spiral task; for the circle run, alpha and the circle geometry are not printed | None named; the letter data are the public Frey and Slate set, which is not in the collection |
| Carpenter and Govindarajan 1993 (1.12.243) | no | Fuzzy ARTMAP choice, match, learning and map-field rules not printed; LT coefficients not given; LMS learning rate, iteration count, stopping rule and initialization not given | Carpenter et al. 1992 (in collection); Watrous 1993 (not in collection) |
| Carpenter and Ross (1.12.362) | partly | Alpha, the circle vigilances and the threshold T are not printed; eq 33 has no integration scheme; rehearsal stop rule is stated in words only | None named. The citation Carpenter and Ross 1995 is this paper, held as 1.12.362 in its 1993 technical-report form; see Corrections |
| Asfour et al. 1993 (1.89.27) | not-a-model | No equations or constants printed; choice and minimax rules in words only | Carpenter et al. 1991 and 1992 (in collection) |
| Asfour et al. 1993 (1.89.28) | no | Fuzzy ART choice and learning absent; match-tracking update, global module dynamics, role rule and parallel feedback form all missing | Gaussian attribute parameters from Ginnari 1992 (not in collection) |
| Bradski et al. 1994 (1.12.271) | partly | No integrator, step size or tolerance; WTA threshold and random strengths unvalued; reset rule for the integrator missing; eq 26 sign conflicts with eqs 3 and 14 | Bradski et al. 1992 (1.12.256, in collection) and Grossberg 1978 (1.12.326, title unclear) |
| Tan 1995 (1.12.268) | partly | No integration method; increment of rho_a after reset not printed; recall readout beyond the x^a and x^b rules not printed; no procedure when no F2 node resonates | Hecht-Nielsen 1987 and 1988 (not in collection) |
| Williamson 1995 (1.89.11) | partly | Slow-learning value not printed; gamma has no selection rule; choice tie rule unstated | Carpenter et al. 1993 (the source of the noise-variant settings; not in the title list under that author and year); Carpenter et al. 1991 and 1992 (in collection) |
| Georgiopoulos et al. 1996 (1.12.292) | partly | First preprocessing stage specified only by output range; eq 74 index conflict; inter-ART module in words; eq 53 prints a negative bound on a positive g(alpha_a), and eq 62 prints the limit of alpha_a as 0 where eq 48 needs infinity | Fuzzy ARTMAP inter-ART rules in Carpenter et al. 1992 (in collection) |
| Carpenter 1997 (1.89.23) | partly (one worked example fully printed) | The Section 7.1 worked example prints what it needs. The learning runs also need the distribution of random initial thresholds, the rate of the phi(t) function, the time step and solver for continuous input, and the dARTMAP map field, which is given in words only | Carpenter 1994 (phi rate, not in collection); Carpenter and Gjaja 1994 (not in collection) |
| Granger et al. 2000 (1.12.250) | partly | Values of alpha and M not printed; MT- step in words only; MT- epsilon unvalued; rescaling method unstated; numerical method not printed | Carpenter and Markuzon 1998 (not in collection); Carpenter et al. 1997 (ARTMAP-FD threshold, not in collection) |
| Carpenter and Milenova 2000 (1.12.259) | not-a-model | No dART equations, activation or signal function; no vigilance, learning-rate or threshold values | Carpenter 1997 (1.89.23, in collection) |
| Caudell and Healy 2000 (1.12.317) | partly | The value of beta in eq 3 is not printed; Stacknet minimum, maximum and threshold unstated; step sequence in prose only; theorem proofs not in the text | Healy and Caudell 1998 (not in collection); reference [11] in the paper |
| Granger et al. 2000 (1.12.347) | partly | Kalman noise values and state model not printed; Where resolution sigma not printed; radar data not shared; rho_m in Table 5 conflicts with eq 2 | Carpenter et al. 1997a and 1997b and Carpenter and Markuzon 1998 (not in collection); Williamson 1996 (1.89.11, dated 1995; in collection) |
| Cano-Izquierdo et al. 2001 (1.89.16) | partly | Initial values of new units not printed; centre learning rate not given; no stopping rule, pass count or tie rule; eq 10 writes e where Table 7 writes c | Marriott and Harrison 1995 (not in collection); Fuzzy ART and Fuzzy ARTMAP rules in collection |
| Carpenter 2003 (1.12.244) | not-a-model | No circuit, equations, constants or simulation protocol | Default ARTMAP from Parsons and Carpenter 2003 (not in collection); the default ARTMAP paper itself is 1.89.24, in collection |
| Carpenter 2003 (1.89.24) | partly | No tie rule for equal T_j in step B.8; no output when the eligible set and the exact-match set are both empty (C.5, C.6.b); steepest-descent weighting in words only; upper bounds of alpha and p ranges unrendered | Carpenter and Grossberg 1987 for the matching rule (in collection); tie rule not in collection |
| Carpenter et al. 2004 (1.12.253) | not-a-model | No BCS, FCS or ARTMAP equation, constant or step size; fusion rule list and accuracy absent | Grossberg and Mingolla 1985 (1.12.339 and 1.12.360, in collection; 1.12.360 prints the BCS equations, A1 to A19 except A9, but not the FCS equations or any constant); Parsons and Carpenter 2003 (not in collection) |
| Carpenter and Martens 2005 (1.12.245) | partly | Match condition only in Fig. 2; validation procedure for e and c unspecified; prose and Step 3 disagree on which class to drop | Carpenter 2003 (1.89.24, in collection); Parsons and Carpenter 2003 (not in collection) |
| Grossberg et al. 2005 (1.12.247) | no | Choice function, match and reset inequalities and box learning law not printed; distributed-coding step not printed; baseline vigilance, choice parameter and signal function not printed; grid spacing and fit criterion not printed; no procedure for the separating plane | Carpenter, Milenova and Noeske 1998 (not in collection) |
| Carpenter, Martens and Ogas 2005 (1.12.263) | no | ARTMAP choice and learning equations absent; fast-learning rate absent; per-pixel cut has no tie rule | Carpenter 2003 (1.89.24, in collection); Parsons and Carpenter 2003 (not in collection) |
| Chelian and Carpenter 2005 (1.89.19) | partly | Double-opponent II gain K has a range only; passive decay B not printed; no integrator or time step named for eq 1, and the paper does not say whether the simulations evaluate eq 2 directly | Benchmark pixel data not supplied; classifier from Carpenter 2003 (in collection) |
| Andonie and Sasu 2006 (1.89.7) | partly | Alpha_a is not printed on any page; q_0 for the classification runs is not printed; relevance assignment conflicts between text and table captions | Carpenter et al. 1992 (in collection) |
| Grossberg 2007 (1.12.320) | not-a-model | No equations of its own, no simulation output of its own, and no network sizes; vigilance has no value | Raizada and Grossberg 2001 (in collection, several rows); Grossberg and Versace 2008 (1.12.348, in collection) |
| Bhatt et al. 2007 (1.12.359) | partly | Right half-kernel of the bipole not printed; orientation index R unvalued; constant 98 unexplained; constants A, B, C of the membrane equation missing; A.6 and A.8 do not reconcile | Ross et al. 2000 and Grossberg and Swaminathan 2003 (1.12.397, in collection) for bipole and simple-cell forms |
| Bayesian ARTMAP, Vigdor and Lerner 2007 (1.89.12) | partly | Delta in eq 13 not printed; real-world sigma_init and S_MAX search range absent; prior for a new category absent; tie rule unstated | Williamson 1996 (1.89.11, in collection) and Carpenter and Markuzon 1998 (not in collection) |
| Tan et al. 2007 (1.89.29) | partly | TD alpha and TD_err undefined; action selection policy unstated; ART constants unvalued; baseline vigilance and match-tracking step not printed | Tan 1995 (1.12.268, in collection) for part of the ART rules |
| Cano-Izquierdo et al. 2008 (1.12.261) | partly | No closed formula for the membership function eta_ji, only the Fig. 1 triangle; epsilon is unvalued; B_W, B_V and sigma* for Section 4 are not printed; integration method, step and initial T_j and R_J are absent | The closed form of eta_ji and the static FasArt model of Cano et al. 1996 (the records do not say whether either is in the collection) |
| Grossberg and Huang 2008 (1.12.329) | partly | No integrator, step, initial condition or seed for the shunting equations; eq 27 uses an undefined index; eq 19 sums over pi while its region is delta, and the note cannot settle which is meant; fourth surround scale printed as sigma_s2, so sigma_s4 is uncertain | Carpenter, Milenova and Noeske 1998 for the IG CAM rule (not in collection) |
| Ames and Grossberg 2008 (1.12.372) | partly | rho_a, rho_ab and alpha not printed; F0 injection amount and grid size missing; no integration method for the Anchor Map ODEs | Carpenter et al. 1992 defaults (in collection); Glasberg and Moore 1990 and Cohen, Grossberg and Wyse 1995 (1.12.413, in collection) for the front end |
| Fazl et al. 2008 (1.12.392) | partly | No integration scheme; C_m, E_excit, E_inhib and gamma_leak unvalued; gain-field weights assumed from training not described; index convention conflicts between eqs 43 and 47 | Schwartz 1980 for the log-polar form (not in collection) |
| Carpenter 2009 (1.12.309) | partly | No F1 or F2 dynamics; gamma unvalued; choice function in prose only; no LAMINART or SMART rates | Carpenter and Gjaja 1994 (not in collection); Raizada and Grossberg 2000, "Context-Sensitive Binding" (1.12.456, in collection; 23 numbered LAMINART equations, kernel values only in figures; the "Towards a theory" rows 1.12.461, 1.12.500 and 1.12.528 print no equations) |
| Carpenter and Grossberg 2009 (1.12.312) | no | Choice function T_J not printed; non-fast fuzzy ART learning rate and signal constants absent; ART 1 search only in prose | Same as 1.12.309; the cover sheet of 1.12.312 gives CAS/CNS Technical Report 2009-008, and whether 1.12.309 is the same text is open |
| Carpenter and Gaddam 2009 (1.12.374) | partly (one worked example fully printed) | Gamma is not printed, so the time-domain bias update cannot be set; the 2D, Boston and Netflix runs need unprinted data or run choices, while the six-point lambda = 0 trace (Table 1, p. 11) is port-ready | Not settled from the text |
| Amis and Carpenter 2009 (1.12.375) | partly | The random seed is not printed; phi_C for a newly committed node and the top-down assignment for new nodes are left open in step A.1.2; the ensemble tie rule (A.4, p. 47) is not given; the Boston scaling to 0 to 1 is not printed | Carpenter, Milenova and Noeske 1998 (not in collection); Carpenter 1997 (in collection) |
| Martinez-Zarzuela et al. 2011 (1.12.265) | partly | Alpha, beta and epsilon unprinted; number of orientations not given; rotation operator in words; GPU kernel steps only in figures | Antón-Rodríguez et al. 2009 (not in collection); Carpenter et al. 1992 (in collection) |
| Tscherepanow 2011 (1.89.15) | partly | Alpha, beta and beta_ab named without values; parameters of the UCI runs not printed (the printed values belong to the toy run); no convergence criterion | TopoART (1.12.269, in collection) for the base rules |
| Mokhtar and Howe 2013 (1.12.291) | partly | Alpha, beta and gamma unvalued; input dimension unstated; eq 4 appears in two forms; building simulation equations not printed | Williamson 1995 (1.89.11, in collection) |
| Grossberg 2013 (1.12.373) | no | Constants A, B, D, G, H, K, L and M unvalued; vigilance has no value beyond the lesion setting; signal functions f_k and g_k unspecified | Fiala et al. 1996 (1.12.409, in collection) and Bhatt et al. 2007 (eq A5) |
| Sasu et al. 2013 (1.89.14) | partly | Lambda unvalued in eqs 8 and 10; chosen S_MAX per dataset not printed; c_i and phi_i in eq 19 undefined; S_MAX decrease not printed | Lerner and Guterman 2008 (not in collection) for the reading of eq 16 |
| Carpenter and Grossberg 2014 (1.12.290) | no | No dynamic equations for dynamic weights; no time step, numerical constants or learning rates; larger systems surveyed without equations | Carpenter 1997 and Carpenter 1994 (1.89.23 in collection; 1994 not found) |
| Dabhade 2019 (1.12.260) | partly | Which Gabor output forms the input not stated; n, alpha, beta, rho values absent; eqs 6.5.1, 6.5.2 and 6.5.4 cited but not present | None named in the paper; the ARTb choice and the map-field learning equations are not printed |
| Grossberg 2019 (1.12.341) | not-a-model | Only three inline relations; no constants or numerical method; no quantitative results for SOVEREIGN2 | Bullock and Grossberg 1988 (1.12.363, in collection); Gaudiano and Grossberg 1991 and 1992 (not found in collection) |
| Brito da Silva et al. 2019 (1.12.391) | partly | A survey with no single circuit; most constants are ranges or user choices, with beta_J1 = 1 and Q = 1 the printed exceptions | The chosen source model for any port |
| Grossberg 2020 (1.12.325) | no | ART short-term and long-term equations not given; VITE rate equations and constants absent; VAM and DIVA in block diagrams | Carpenter and Grossberg 1987 (in collection); VITE constants in Bullock and Grossberg 1988 (in collection) |
| Grossberg 2020 (1.12.327) | no | Shunting equations and adaptive-weight laws not printed; choice constants and learning rate absent; no integration method | Carpenter and Grossberg 1987 (in collection; 1988 not found); Bullock and Grossberg 1988 (in collection; 1989 not found); Gaudiano and Grossberg 1991, 1992 (not found) |
| Grossberg 2021 (1.12.351) | partly | Signal functions and coefficients A_i to G_ji unvalued; vigilance value not printed; eq 1 printed in two forms | Grossberg 1968, 1969 and 1973; Carpenter and Grossberg 1987; Grossberg and Versace 2008 (1.12.348, in collection) |
| Grossberg 2023 (1.12.313) | no | No adaptive-weight forms or learning rates; activation equations for What and Where categories absent; GO signal and rehearsal wave not printed | Grossberg 1988; Grossberg and Pilly 2008 (in collection as 1.12.332) for MODE |
| Petrenko et al. 2024 (1.12.336) | partly | No neurons or differential equations; rho_lb and rho_ub constrained but not given; bodies of f_T, f_M, f_N, f_L and f_V absent | Supplementary Table S1 (not in the corpus); Meuth 2007 and Kasuba 1993 (not in collection) |
| Petrenko 2024 (1.12.402) | partly | f_T, f_M, f_L, f_N and f_V named but not written; CMT rows not printed; DDVFA match, reset and update absent; epsilon and eta unvalued | Brito da Silva et al. 2020 (not in collection; the 2020 record there is 1.12.318); Cohen and Grossberg 1983 (1.12.272, in collection) |
| Melton et al. 2025 (1.12.246) | no | ART clustering rule and map-field learning rule not printed; bodies of classifyART and trainART absent; no hyperparameters; transforms f_k unspecified | Kasuba 1993 and Gotarredona et al. 1998 (not in collection) for Simplified ARTMAP |
| Carpenter and Govindarajan (1.12.248) | partly | Fuzzy ARTMAP equations not in this paper; LT matrix, LMS step and stopping rule absent; rho-bar_a printed as 0.0 and not defined | Carpenter et al. 1992 (in collection); Widrow and Stearns 1985 (not in collection) |
| Carpenter and Wilson (1.12.249) | partly | Baseline vigilance, match-tracking increment, input size and F2 count absent; clear-winner loop has no iteration limit | Carpenter et al. 1992 map field and learning (in collection) |
| Butz and Ray (1.12.251) | partly | rho^ab and rho^ba printed only as symbols; temporary vigilance increase absent; separate beta^ab and beta^ba unvalued; random seed not printed | Butz 2002 and the book on anticipatory classifier systems (not in collection) for the blocks-world definition |
| Carpenter and Ravindran (1.12.257) | partly | Choice, search and learning of default ARTMAP not printed; feature dimension M absent; voter aggregation and cross-validation combination rule unstated | Amis and Carpenter 2007 and Carpenter et al. 1998 (not in collection) |
| Carpenter et al. (1.12.270) | not-a-model | No circuit or numbered equations; ARTMAP match and learning absent; sigma_k has a name and no formula | ARTMAP equations in the cited ARTMAP papers (in collection); sigma_k not located |
| Grossberg (1.12.390) | no | Expository; no numbered equations; signal-function and shunting constants not printed; match-tracking update in words only; numerical method absent | Carpenter and Grossberg 1987 (in collection); Carpenter et al. 1992 (in collection); Raizada and Grossberg 2001 (in collection); Zaki et al. 2003 (not in collection) |

## What the family leans on

Five works supply most of the equations and values the family needs. Each is in the collection, and each is named below with its tumbler.

Carpenter and Grossberg 1987 (ART 1, 1.89.21) is cited for the matching rule and the search cycle in 30 of the 59 family records. Carpenter, Grossberg and Rosen 1991 (Fuzzy ART, 1.12.275) supplies the choice and learning rules that the fuzzy ARTMAP papers take as given. Carpenter et al. 1992 (Fuzzy ARTMAP, 1.12.254 and 1.89.35) supplies the match and map-field rules; the fuzzy ARTMAP equations are the ones most often cited as "in" the collection. Carpenter 2003 (default ARTMAP, 1.89.24) is the nearest in-collection source for the choice and learning law of ARTMAP, and 13 other family records cite it. Carpenter 1997 (distributed ART, 1.89.23) supplies the distributed laws.

Several works the family needs are not in the collection. Carpenter, Milenova and Noeske 1998 (distributed ARTMAP and the IG CAM rule) is the most needed. Its equations are missing from several papers, among them 1.12.247, 1.12.257, 1.12.329 and 1.12.375. Parsons and Carpenter 2003 supplies the data and the protocol for default ARTMAP and is needed by 1.12.244, 1.12.245, 1.12.263 and 1.12.253. Carpenter and Gjaja 1994 is the source of the choice-by-difference function and is cited by, among others, 1.12.309, 1.89.23 and 1.89.24. Carpenter and Markuzon 1998 supplies MT- and ARTMAP-IC and is cited by, among others, 1.12.250, 1.12.259, 1.12.347 and 1.89.12. Williamson 1996 is cited by 1.12.291, 1.12.347, 1.12.391 and 1.89.14 as the source of Gaussian ARTMAP; the collection holds that work as 1.89.11, dated 1995. Hecht-Nielsen 1987 and 1988 are needed for the counterpropagation comparison in Tan 1995. Frey and Slate 1991 supplies the letter data for 1.12.254, 1.89.35 and 1.89.11. Marriott and Harrison 1995 supplies the benchmark values for 1.89.16.

Several works are in the collection but under a different title or date. Raizada and Grossberg have five rows in the title list (1.12.354, 1.12.456, 1.12.461, 1.12.500 and 1.12.528). The title list dates the "Context-Sensitive Binding" rows 2001 (1.12.354) and 2000 (1.12.456), and the three "Towards a theory of the laminar architecture" rows 2001 (1.12.461, 1.12.500 and 1.12.528). The catalog dates 1.12.500 to 2003. Grossberg and Versace 2008 (1.12.348) is indexed under the title "Spikes, synchrony, and attentive learning by laminar thalamocortical circuits". The needs lists in the records call it SMART, that identification is not checked here. Bullock and Grossberg 1988 (1.12.363) is the VITE source. The title list holds Bullock, Grossberg and Guenther 1992 (1.89.2) on motor-equivalent reaching. That is the 1993 DIRECT paper in its technical-report form, so the title list has no separate 1993 record. Guenther's DIVA source of 1995 is not in the title list; the record at 1.89.32 gives no year in its text (the paper says in press), and the catalog dates it 2006.

Grossberg's own earlier papers are only partly in the collection. Grossberg 1978 (1.12.326) has a title that does not show whether it is one of the two papers cited for the invariance principle. Grossberg 1980 (1.12.380) is in the collection. Cohen and Grossberg 1983 (1.12.272) and Cohen and Grossberg 1987 on masking fields (1.12.322) are in it.

## Corrections and disagreements

The two records of Carpenter et al. 1992 disagree. Record 1.12.254 has verdict no and no numbered equations; record 1.89.35 has verdict partly and 49 numbered equations. The records do not settle whether they are one paper in two versions.

The two records of Asfour et al. 1993 disagree too. Record 1.89.27 has verdict not-a-model and no numbered equations. Record 1.89.28 has verdict no and one numbered equation, and it adds the Circle-in-the-Square run and the per-module baseline criterion of Figure 2b. Both records print the unsupervised run and the gain control.

The two Grossberg records dated 2020, 1.12.325 and 1.12.327, share a title, an author and a year. Both records have verdict no. Their summaries and their needs are nearly the same. Neither record explains the duplication.

Carpenter and Govindarajan 1993 (1.12.243) and the undated record of the same authors (1.12.248) report the same results: fuzzy ARTMAP at 83.1 percent on the intrinsic test set, 22 to 135 F2 nodes against 480 stored training vectors, and K-NN a few percent better. The records do not say whether 1.12.248 reports the same study or a separate one. Its abstract gives a memory figure that the body's compression range does not match.

The two Granger et al. 2000 records (1.12.250 and 1.12.347) use one radar data set. Both report 91.4 percent accuracy at 0.5 percent of the training data (the result is in Section 3 of 1.12.250, on pages 2 and 3; the record of 1.12.347 is unsure whether its Section 5.5 runs match Table 2). The records do not settle whether they are the same runs.

ART-EMAP is held as 1.12.362, the technical-report form. The text gives 1993 (the technical report is dated February 1993, revised October 1993; the cover sheet reads 1993-10), and the catalog gives 1995 with the author as W.D. Ross. The family cites a "Carpenter and Ross 1995" as a missing source; Carpenter 2003 (1.12.244) gives that reference in its builds-on list. That citation is this paper, held as the 1993 report 1.12.362, so the work is in the collection.

Gaussian ARTMAP is held as 1.89.11, dated 1995 in the title list and in the paper. Granger et al. 2000 (1.12.347) cites the same model as Williamson 1996.

LAPART-2 (1.12.317) is dated 2000, from the copyright line printed on every page. The catalog index gives 2018.

The Tscherepanow regression paper (1.89.15) is dated 2011, from its ICONIP 2011 footer and Springer line. The catalog index gives 2012. The year list below uses 2011.

Fuzzy ARTMAP is described as overlearning under noise in 1.89.16 (pp. 13 to 14), and as needing more categories than Gaussian ARTMAP on noisy two-dimensional tasks in 1.89.11 (pp. 19 to 21 and 25). The two claims agree in direction, but they use different settings.

Tan states that ARAM emulates ARTMAP's search and test dynamics when match tracking is on and gamma equals 1 (1.12.268).

The Carpenter and Martens 2005 paper (1.12.245) disagrees with itself: the prose says to ignore the class predicted by fewer pixels, while Step 3 removes every pair that includes the class with the larger count. The records flag this as a conflict and do not resolve it.

Carpenter and Martens 2005 (1.12.245) and Carpenter, Martens and Ogas 2005 (1.12.263) both report recovered rules on Boston. Both give e = 90 percent and c = 50 percent (1.12.245 at PDF p. 4; 1.12.263 at Sec. 4.3, p. 6), and 1.12.263 finds no equivalence on Boston at e = 90 percent.

Printed errors in individual papers are recorded in the records. Carpenter and Gaddam 2009 (1.12.374, p. 24) prints a bound on lambda that does not follow from its own condition; solving the printed condition gives 240/13, where the printed bound is 109/6. Amis and Carpenter 2009 (1.12.375, Figure 9c) prints T_2 = 2 - 2 delta_1, which does not follow from the printed T_j. Bhatt et al. 2007 (1.12.359) has (1 - p) in the inhibitory term of A.6 (p. 28), where the equilibrium A.8 needs (1 + p).

Within other papers, Dabhade (1.12.260) gives Gabor-with-ARTMAP accuracy ranges that disagree with some bars (p. 7). Mokhtar and Howe (1.12.291) report the same switching frequency at three rho values in Table 1 and a different value at rho 0.90, against the text's claim that switching rises with rho. Sasu et al. (1.89.14) show RBF tying BAR on one data set where the text names MLP. Petrenko (1.12.402) gives a feature range in the text that Table 3's constant does not match, and its winner-update sign differs between eq III (9) and Algorithm 5. Grossberg 2021 (1.12.351) prints the subscript order of Y in the inhibitory term of eq 1 differently on p. 5 and p. 6.

Petrenko et al. 2024 (1.12.336) and Petrenko 2024 (1.12.402, Paper I) report the same Charcot-Marie-Tooth clustering result. They are one result, not two.

The Carpenter and Grossberg 2009 encyclopedia entries (1.12.309 and 1.12.312) share a title and authors. The two records give different verdicts (partly for 1.12.309, no for 1.12.312) and do not say whether they are one text.

Amis and Carpenter 2009 (1.12.375) carries verdict partly. Its activation form is printed in steps A.2 and A.3, but the IG CAM expression it relies on is not printed and is cited to Carpenter, Milenova and Noeske 1998. The Boston run also needs values the paper does not print: the feature scaling map, the list of blue-related features, the strip cut positions and a tie rule for the ensemble vote.

## Open points

The map field equations of ARTMAP are printed in 1.12.315 (eqs 28 to 35, PDF pp. 18 and 19; learning, activation and match tracking in A1.2, PDF p. 23), but most other records describe the fuzzy ARTMAP map field only in words. Within 1.12.315, eq A7 (p. 23) breaks choice ties at random. The alpha, beta and vigilance values are unprinted in almost every paper, so a port of the match rules takes its values from Carpenter et al. 1992 or from the source of each model.

The increased-gradient CAM rule and the IG CAM expression depend on Carpenter, Milenova and Noeske 1998, which is not in the collection. Several records rely on it. Whether the activation form in 1.12.375 agrees with it is open.

The random seeds and run counts behind most simulations are not printed, so their tables cannot be reproduced exactly.

The relation between the 2005 self-supervised rule of Grossberg, Carpenter and Ersoy (1.12.247) and the 2009 protocol of Amis and Carpenter (1.12.375) is not settled.

The choice function for fuzzy ART in the encyclopedia entries (1.12.309 and 1.12.312) and the value of Gamma in any entry are not settled from the text.

Carpenter and Ross 1995 is held as 1.12.362, the 1993 technical report; the catalog gives 1995. The Carpenter and Wilson year (1.12.249, catalog 1997; the text prints no year) cannot be settled from the text.

The DeepART sign and range conflicts in 1.12.402 are unresolved. The Brito da Silva et al. 2020 DDVFA rules needed by 1.12.402 are not in the collection: the 2020 record in the collection, 1.12.318, is a different paper, iCVI-ARTMAP.

## Bearing on lamina

The match package is touched most directly. Fuzzy ARTMAP's match tracking, vigilance and map field appear in 1.12.254, 1.89.35, 1.12.362, 1.89.27, 1.89.28, 1.12.250, 1.12.347, 1.12.265, 1.12.251, 1.89.23 and 1.89.24. The indicator vector appears in 1.12.250 and 1.12.347.

The learning package covers the distributed instar and outstar laws of 1.89.23 and the self-supervised undercommitment of 1.12.375, and the Gaussian category learning of 1.89.11 and 1.89.12.

The pathway package covers the habituative transmitter gate and the instar and outstar laws, stated in 1.12.373 (Eqs 2 to 4). The transmitter gate and a gated steepest-descent LTM law are Eqs 2 and 3 of 1.12.351. The 1.12.351 record carries the subscript-order conflict in eq 1 noted under Corrections.

The kernel package covers the shunting on-center off-surround form. In the review and theory papers it appears with constants that are not printed (1.12.341, 1.12.325, 1.12.351, 1.12.313). The shunting foundations are in Cohen and Grossberg 1983 (1.12.272, in the collection), and the masking-field form is in Cohen and Grossberg 1987 (1.12.322).

The layer package is touched by the laminar papers: dARTEX in 1.12.359 (LGN, V1 layers 6, 4 and 2/3, V2), ARTSCENE's simple-cell layer in 1.12.329, and the layer 6 to layer 4 feedback in the LAMINART and SMART summaries (1.12.320, 1.12.390). Only 1.12.359 prints layer constants, in its appendix (A.4 to A.34); the feedback in 1.12.320 and 1.12.390 has no values.

The laminart package appears in 1.12.359, 1.12.320 and 1.12.390, and in 1.12.309, 1.12.312, 1.12.351, 1.12.354 and 1.12.373 in words or diagrams. Raizada and Grossberg 2001 (1.12.354 and related rows) is the in-collection source for LAMINART that these papers cite, and of the rows the records check, 1.12.456 (dated 2000) carries the 23 numbered LAMINART equations (pp. 23 to 29), while 1.12.461, 1.12.500 and 1.12.528 carry none.

The fillingin package is touched by 1.12.359, where the filling-in stage (A.31) is integrated, and by 1.12.392, where boundary and surface stages are at pp. 43 to 45. Other papers touch it without equations, among them 1.12.253, 1.12.313 and 1.12.325.

The listparse and kg14 packages touch the item-and-order working memory in 1.12.341 and 1.12.313, and the masking field in 1.12.341. Neither gives a value a port could use. The masking field itself is in Cohen and Grossberg 1987 (1.12.322, in the collection).

The cartword package is touched only by 1.12.373, which describes cARTWORD's laminar stages (Section 55, pp. 34 to 37). The lightness package is touched in passing: 1.12.313 names illuminant discounting (Section 7, no equation), and 1.12.390 gives the Ehrenstein brightness example (Fig. 5.9), which is not the Hong and Grossberg front end.

Only 1.12.359 is a laminar circuit with most of its constants printed, in its appendix; its reversal potentials B and C, the leakage A and the orientation index R are not printed. Several other records are marked not-a-model for lack of printed parameters, and 1.12.392 states its constants only partly.

## Papers in the family, by year

1991, Carpenter et al., 1.12.315
1992, Carpenter et al., 1.12.254
1992, Carpenter et al., 1.89.35
1993, Carpenter and Govindarajan, 1.12.243
1993, Carpenter and Ross, 1.12.362
1993, Asfour et al., 1.89.27
1993, Asfour et al., 1.89.28
1994, Bradski et al., 1.12.271
1995, Tan, 1.12.268
1995, Williamson, 1.89.11
1996, Georgiopoulos et al., 1.12.292
1997, Carpenter, 1.89.23
2000, Granger et al., 1.12.250
2000, Carpenter and Milenova, 1.12.259
2000, Caudell and Healy, 1.12.317
2000, Granger et al., 1.12.347
2001, Cano-Izquierdo et al., 1.89.16
2003, Carpenter, 1.12.244
2003, Carpenter, 1.89.24
2004, Carpenter et al., 1.12.253
2005, Carpenter and Martens, 1.12.245
2005, Grossberg et al., 1.12.247
2005, Carpenter et al., 1.12.263
2005, Chelian and Carpenter, 1.89.19
2006, Andonie and Sasu, 1.89.7
2007, Grossberg, 1.12.320
2007, Bhatt et al., 1.12.359
2007, Vigdor and Lerner, 1.89.12
2007, Tan et al., 1.89.29
2008, Grossberg and Huang, 1.12.329
2008, Ames and Grossberg, 1.12.372
2008, Fazl et al., 1.12.392
2008, Cano-Izquierdo et al., 1.12.261
2009, Carpenter and Grossberg, 1.12.309
2009, Carpenter and Grossberg, 1.12.312
2009, Carpenter and Gaddam, 1.12.374
2009, Amis and Carpenter, 1.12.375
2011, Martinez-Zarzuela et al., 1.12.265
2011, Tscherepanow, 1.89.15
2013, Mokhtar and Howe, 1.12.291
2013, Grossberg, 1.12.373
2013, Sasu and Andonie, 1.89.14
2014, Carpenter and Grossberg, 1.12.290
2019, Dabhade, 1.12.260
2019, Grossberg, 1.12.341
2019, Brito da Silva et al., 1.12.391
2020, Grossberg, 1.12.325
2020, Grossberg, 1.12.327
2021, Grossberg, 1.12.351
2021, Grossberg, 1.12.390
2023, Grossberg, 1.12.313
2024, Petrenko et al., 1.12.336
2024, Petrenko, 1.12.402
2025, Melton et al., 1.12.246
undated, Carpenter and Govindarajan, 1.12.248
undated, Carpenter and Wilson, 1.12.249
undated, Butz and Ray, 1.12.251
undated, Carpenter and Ravindran, 1.12.257
undated, Carpenter et al., 1.12.270
