# Reinforcement and cognitive-emotional models: family guide

## Scope

The family holds 28 papers from the 318 in the collection. The settled years run from Grossberg 1980 (1.12.380) to Grossberg 2025 (1.12.321). Two papers have no settled year. Grossberg (1.89.17) has catalog year 2003 and a file name that gives 1975. Grossberg and Seidman (1.12.396) prints no year line; its text reads "Submitted: August 2004" and the catalog gives 2006. Grossberg is an author on 24 of the 28. The four that are not are Tan (1.89.26), Tan, Lu and Xiao (1.89.30), Subagdja and Tan (1.89.6), and Brito da Silva, Elnabarawy and Wunsch (1.12.391).

Of the 28, 18 get a port verdict of partly, 6 get not-a-model (including Gnadt and Grossberg 2008, 1.12.328), and 4 get no (Grossberg 2013, 1.12.373; Grossberg 2020, 1.12.325; Grossberg 2023, 1.12.313; Grossberg 2025, 1.12.321). The numbered-equation counts run from none to 234. The most equations are in Brito da Silva et al. (1.12.391, 234), Gnadt and Grossberg 2007 (1.12.400, 121) and Grossberg and Seidman (1.12.396, 60). Brown, Bullock and Grossberg 2003 (1.12.388) has 56. Eleven papers print no numbered equations: 1.12.323, 1.12.328, 1.12.341, 1.12.343, 1.12.305, 1.12.313, 1.12.325, 1.12.355, 1.12.378, 1.12.379 and 1.12.321. The last is checked only on pp. 1 to 22.

The family covers three lines. The first is the reinforcement and conditioning line, built on the gated dipole, the habituative transmitter gate and the CogEM circuit. The second is value learning in the Tan papers, which extends the ART family to Q-learning. The third is the review and synthesis sequence from 2013 to 2025, which restates the earlier circuits for other readers and adds a few claims.

## How the models developed

Grossberg 1980 (1.12.380) is the starting point. It proposes that learned expectancies from F(2) reach F(1), that a match locks activity in both fields into short-term memory as adaptive resonance (p. 28), and that a mismatch quenches F(1), releases nonspecific arousal and resets F(2) through an on-cell off-cell dipole (pp. 12 to 13, 16 to 19). Its component circuits appear as term-by-term equations in Appendices A to E, with 37 numbered equations. The network is never assembled in print, and the paper runs no simulation.

Grossberg 1982 (1.12.366) recasts the same ideas as a theory of conditioning and attention. It divides the model into an attentional subsystem and an orienting subsystem, which a mismatch disinhibits and which resets STM (p. 13). It names the gated dipole (p. 10), the LTM-gated expectancy (p. 12), the off-rebound after an arousal increment (p. 11) and the quenching threshold (p. 20). It adds the conditioning cases of overshadowing, blocking, latent inhibition, extinction and the inverted U, and it proposes heterarchical masking without equations (p. 38). It has 14 numbered equations and no simulation.

Grossberg and Schmajuk 1987 (1.12.369) is the first paper in the family to simulate conditioning. It writes the READ circuit, a recurrent associative gated dipole with habituating transmitters and opponent on and off channels, as 53 coupled numbered equations, some of them algebraic read-out and read-in laws. Part I simulates primary excitation and extinction (Fig. 13), backward inhibition (Fig. 14), secondary excitation and inhibition (Figs. 15 and 16), partial reinforcement (Fig. 17) and small-feedback cases (Figs. 22 to 26), at PDF pp. 15 to 32 (Fig. 13 on PDF 18, Figs. 22 to 26 on PDF 28 to 32). No data set is fitted. Part II adds ART expectation and reset in prose (p. 38), and it treats conditioned inhibition as a slave process to excitation (p. 39). The paper says its Part I simulations are necessary but not sufficient.

Grossberg and Merrill 1992 (1.12.349) adds START, a spectral timing circuit, to the Grossberg and Schmajuk (1989) network. Each rate-tuned channel is gated by a habituating transmitter and a learned weight (pp. 9 to 12). A transient Now Print signal keeps a conditioned reinforcer from self-printing, which lets secondary conditioning be modelled (p. 13). One parameter set reproduces the Weber law and the inverted U of output against ISI (p. 16), and further simulations cover double-peak responding, ISI shifts, partial reinforcement and time averaging (Figs. 19, 21, 23, 24). The integrator is LSODA (p. 36). Part II (Sections 23 to 31) argues from data in prose only.

Brown, Bullock and Grossberg 1999 (1.12.412) models the substantia nigra pars compacta dopamine responses to reward and to predictive cues. A fast excitatory pathway through ventral striatum, ventral pallidum and PPTN gives the burst. A striosomal pathway with mGluR1-driven calcium spikes learns a timed inhibition that cancels the burst (p. 15). Its timing spectrum is a simplified version of the Fiala, Grossberg and Bullock (1996, 1.12.409) cerebellar spectrum. The paper has 14 numbered equations, claims to explain more of the listed data than the temporal-difference models, and argues that without a separate inhibitory pathway a TD model would chain the burst backward in time (p. 12).

Brown, Bullock and Grossberg 2003 (1.12.388) presents TELOS, a laminar model of frontal eye field, basal ganglia, thalamus, superior colliculus and parietal cortex. It has 56 numbered equations. It claims to learn five oculomotor tasks and to perform seven with one parameter set and no forgetting (PDF p. 33). The five learned are the tasks of its Figure 1; the discrimination and countermanding (STOP) tasks are the two performed beyond them. Hypothesis 12 says dopamine bursts and dips act oppositely on direct and indirect pathway learning (p. 11).

Dranias, Grossberg and Bullock 2007 (1.12.395) presents MOTIVATOR, which links sensory cortex to an evaluative neuraxis of lateral hypothalamus, amygdala and basal ganglia, with an adaptively timed dopamine dip and burst. It has 46 numbered equations, integrated by MATLAB fourth-order Runge-Kutta at a step of 0.00033 (PDF p. 51). Its three task families (Sections 2.3.1 to 2.3.3) are US devaluation, Pavlovian conditioning and extinction, and simultaneous visual discrimination, the last including reversal and a food-specific satiety variant.

Gnadt and Grossberg 2007 (1.12.400) is a technical report on SOVEREIGN, a self-organizing controller for a simulated animat that joins LAMINART, FORMOTION, Fuzzy ART, STORE, masking fields, gated multipoles, CogEM and VAM into one navigation system. It has 121 numbered equations and an appendix. The exploratory drive is said to account for latent learning in the first two of three paradigms (pp. 70 to 71). Gnadt and Grossberg 2008 (1.12.328) is a chapter on the same architecture. It prints no equations and no parameter values, and its main result is a behavioral route learned under two drives (pp. 17 to 20).

The Tan papers form the value-learning line. Tan 2007 (1.89.26) replaces action enumeration with direct code access in a three-channel fuzzy ART network (p. 3). Tan, Carpenter and Grossberg 2007 (1.89.29) proposes fusion ART, a multi-channel ART in which one category field receives several pattern channels, and shows that one, two and three channels give ART, ARAM and FALCON. Tan, Lu and Xiao 2008 (1.89.30) puts TD-FALCON in full form and adds a bounded Q-learning lemma, whose hypotheses are rewards in [0, 1], alpha at most 1/2, gamma at most 1 and an initial Q in [0, 1] (p. 7). Subagdja and Tan 2015 (1.89.6) uses two fusion ART layers for episodic memory, with a decaying activation profile that encodes order (p. 7).

Grossberg 2013 (1.12.373) reviews ART. It restates four general laws (Eqs. 1 to 4, p. 3) and names the ART matching rule (p. 6), mismatch-activated arousal and reset (p. 9), layer 6 to 4 folded feedback (p. 15) and gamma and beta oscillations (p. 9). It reports no new results. Franklin and Grossberg 2017 (1.12.381) joins ART, CogEM and START into nSTART. It proposes that the hippocampus bridges the trace gap with spectrally timed signals and that BDNF time-averages that activity (PDF pp. 7, 16, 18). It has 28 numbered equations, integrated by Runge-Kutta 4 (PDF p. 40).

Grossberg 2018 (1.12.379) assembles predictive ART (pART) for orbitofrontal, ventrolateral and dorsolateral prefrontal cortex. It prints no numbered equation and reproduces figures from earlier work, including the dopamine burst and dip against Schultz et al. data (Fig. 4b and 4c, p. 10). Grossberg 2019 (1.12.341) is a roadmap for SOVEREIGN2 that ties design themes to published circuits. It reports no new results.

The 2019 to 2025 papers are mostly syntheses. Brito da Silva, Elnabarawy and Wunsch (1.12.391) surveys ART networks, including four reinforcement models (R-FALCON, TD-FALCON, unified ART and extended unified ART). Grossberg 2020 (1.12.325) argues that ART is explainable where back propagation is not. Three 2021 chapters restate the reinforcement circuits. Grossberg 2021 (1.12.305, "How Prefrontal Cortex Works") adds the pART macrocircuit. Grossberg 2021 (1.12.343, "Adaptively Timed Learning") applies the START timing spectrum to the cerebellum, the basal ganglia, autism and imitation. Grossberg 2021 (1.12.355, "From Knowing to Feeling") derives CogEM from two hypotheses, (3) that the CS-US interval varies from trial to trial and (4) that learning is possible, together with two stated properties of outstar learning. Grossberg 2021 (1.12.378) is an overview chapter with no equations. Grossberg 2023 (1.12.313) names a language architecture ChatSOME and sets it against large language models. Grossberg 2025 (1.12.321) extends that model, under the same name, to large sets of utterances bound to scenes and emotions, and sets it against large language models. Grossberg and Seidman (1.12.396) applies START to autism as iSTART, with three imbalances in the START model (PDF p. 44). The undated Grossberg paper (1.89.17) is Chapter 6 of a book on attention, reinforcement and discrimination, and it gives a six-cell circuit with gated transmitters (p. 9).

## Mechanisms and where each is defined

| Mechanism | First defined in the family | Where it recurs |
| --- | --- | --- |
| Gated dipole with antagonistic rebound | Grossberg 1980 (1.12.380), pp. 16 to 19; named in Grossberg 1982 (1.12.366), p. 10 | Grossberg and Schmajuk 1987 (1.12.369); Grossberg 2021 (1.12.355), pp. 21 to 25; Grossberg 2018 (1.12.379), pp. 14 to 15 |
| Habituative transmitter gate | Grossberg 1980 (1.12.380), pp. 50 to 51, as the depletable transmitter gate | Grossberg and Schmajuk 1987 (p. 6); Grossberg and Merrill 1992 (p. 9); Grossberg 2021 (1.12.343), p. 6 |
| Mismatch arousal and reset | Grossberg 1980 (1.12.380), pp. 12 to 13 and 19 | Grossberg 1982 (p. 13); Grossberg 2013 (1.12.373), p. 9; Grossberg 2021 (1.12.378), p. 16 |
| LTM-gated expectancy | Grossberg 1980 (1.12.380), pp. 7 to 9 | Grossberg 1982 (1.12.366), p. 12 |
| Spectral timing and Now Print | Grossberg and Merrill 1992 (1.12.349), pp. 9 to 13 | Brown et al. 1999 (p. 15); Franklin and Grossberg 2017 (PDF pp. 44 to 45); Grossberg 2018 (pp. 10 to 11) |
| Outstar learning | Grossberg 1980 (1.12.380), pp. 44 to 45 | Grossberg 2021 (1.12.355), pp. 12 and 17 |
| CogEM conditioned reinforcer and incentive pathway | Grossberg 1980 (1.12.380), pp. 30 to 32 | Dranias et al. 2007 (1.12.395); Franklin and Grossberg 2017; Grossberg 2018 and 2021 (1.12.355) |
| ART matching rule | Grossberg 2013 (1.12.373), p. 6; Grossberg 2020 (1.12.325), p. 7 | Grossberg 2021 (1.12.378), p. 38; Grossberg and Seidman (1.12.396), p. 15 |
| Gated steepest descent learning | Grossberg 2021 (1.12.343), pp. 6 to 7 | Franklin and Grossberg 2017 (spectral trace) |
| Layer 6 to 4 folded feedback | Grossberg 2013 (1.12.373), p. 15; Grossberg 2000 (1.12.323), p. 10 | Grossberg 2021 (1.12.305), p. 21; Grossberg 2018 (p. 42) |
| Bounded Q-learning | Tan, Lu and Xiao 2008 (1.89.30), p. 7 | Brito da Silva et al. 2019 (1.12.391), temporal-difference update, p. 50 |
| Direct code access | Tan 2007 (1.89.26), p. 3 | Subagdja and Tan 2015 (1.89.6), pp. 10 to 11 |

## Port state

| Paper | Verdict | What blocks a port | Where the missing pieces are |
| --- | --- | --- | --- |
| Grossberg 1980 (1.12.380) | partly | No match or mismatch detector, no arousal source equations, no network-level feedback expectancy, E, F and G in A6 and A7 not printed (p. 45); no constant printed | E, F and G can be derived from A4, A5, A8 and A9; the network itself is never assembled |
| Grossberg 1982 (1.12.366) | partly | STM differential equations and transmitter laws given in words (pp. 9, 35); arousal amplitude missing; QT and A, B, alpha and c unvalued; no numerical method | Grossberg 1980 Appendices C and D; Grossberg 1981a (shunting field equations; no entry in the collection) |
| Grossberg and Schmajuk 1987 (1.12.369) | partly | J, S_k, I and initial state not printed; no integrator or step; CS-US intervals not recoverable from Fig. 12; Part II has no dynamic equations, only the constraints of eqs. 49 to 54 | The porter chooses inputs and step; Grossberg 1972b and 1975 for READ |
| Grossberg and Merrill 1992 (1.12.349) | partly | mu in eq. 2 printed nowhere; the rate formula gives about 0.127 at j = 80, not the stated 0.0025 minimum; 80 or 81 populations; delta in eq. 6; Part II has no equations | mu from outside the paper; Grossberg and Schmajuk 1989 (not in collection); Grossberg 1968 and 1969 |
| Brown, Bullock and Grossberg 1999 (1.12.412) | partly | Initial conditions, trial counts per condition, Fig. 2 schedules, spike-train seed and integration tolerance not printed | The porter would guess the values; the spectrum comes from Fiala et al. 1996 (1.12.409) |
| Grossberg 2000 (1.12.323) | not-a-model | No equations, parameters, numerical method or simulations of its own | The equations of FACADE, LAMINART, VITE, ART, formotion and the speech model sit in cited papers |
| Brown, Bullock and Grossberg 2003 (1.12.388) | partly | RK4 step size, initial state of every variable, N and N-bar outside the pulses, STOP schedule, basis of the 0.25 threshold; eq. 25 uses (1, 1) where eq. 23 uses the complement; eq. 33 has 1.17 where eq. 34 has .17 | The porter would choose step and initial values; the Appendix cited in Fig. 2 is not in the paper |
| Dranias, Grossberg and Bullock 2007 (1.12.395) | partly | Equations and text disagree: eq. 16 coefficient (5 against 4), eq. 19 (6 against 4), eqs. 30 to 31 threshold (0.02 against 0.0175), eq. 18 coefficients; eq. 22 rate not printed; eqs. 43 and 47 cited but not printed; epsilon, A, B, E_inhibit, C_m, g_leak, W^IR, W^GR, W^GH unprinted | The learned RHIN weights are said to be not treated in the paper (Sec. 4.3.7, PDF 57 to 58) |
| Gnadt and Grossberg 2007 (1.12.400) | partly | epsilon in eq. 113 and A_2 in eq. 120 unvalued; drive and reward magnitudes in eq. 67; slow LTM rate; burst size Phi (only "much greater than 1"); ODE step; ERG noise amplitude; Motor Plant heuristic | The trial curves of Figs. 22 to 28 are image-only and are the reproduction target |
| Tan 2007 (1.89.26) | partly | Target-bearing encoding, zero-distance sonar, tie rule, activation of an uncommitted node, the maximum under direct access (Section 3.2, eqs. 1 and 2); the BP comparator has no equations | Fuzzy ART from Carpenter et al. 1991 (1.12.275, in collection); FALCON from Tan 2004, not in collection |
| Tan, Carpenter and Grossberg 2007 (1.89.29) | partly | TD alpha and TD_err undefined in Table 1; action selection policy; ART constants outside rule insertion; baseline vigilance; discount factor; BP-Q rates; pathway signs | The porter chooses ART constants; Tan 2004 and Tan and Xiao 2005 are not in the collection |
| Gnadt and Grossberg 2008 (1.12.328) | not-a-model | No equations, no parameter values, no time step, no GO or ERG gate forms, no chunk-learning rule; per-stage circuits deferred to cited papers | LAMINART and FORMOTION (Raizada and Grossberg 2003; Berzhanskaya et al. 2007); Fuzzy ART (Carpenter et al. 1991, 1992) |
| Tan, Lu and Xiao 2008 (1.89.30) | partly | Softmax temperature tau has no value; the hybrid policy on p. 3 has no rule; target-bearing quantization and tie-breaking not given; direct NDP has no update rules; units of rd in eq. 19 | Tau, the quantization scheme and the tie rule are the porter's choice |
| Grossberg 2013 (1.12.373) | no | No named model has its full equations printed; constants A, B, D, G, H, K, L, M and rho unvalued; signal functions f_k and g_k unspecified; kernels and weights absent | LAMINART (Raizada and Grossberg 2001); TELOS (Brown et al. 2004); LIST PARSE (Grossberg and Pearson 2008); cARTWORD (Grossberg and Kazerounian 2011); ARTSCENE Search (Huang and Grossberg 2010) |
| Subagdja and Tan 2015 (1.89.6) | partly | Maximum activation level I in eq. 7 not printed; decaying-search iteration count not printed; procedural reinforcement rule in prose only; contextualization by merging has no equation | Tan 2007 for the direct-access reinforcement; Tan, Carpenter and Grossberg 2007 for fusion ART |
| Franklin and Grossberg 2017 (1.12.381) | partly | Cortical BDNF B_Ci in eqs. 7 and 13 has no defining equation; spectral gate given in conflicting forms (eq. 23, eq. 18, Fig. 11 caption, PDF p. 28, PDF p. 22); factor 8 in eq. 18 unexplained; RK4 step not printed | ART (Carpenter and Grossberg 1987, 1991, 1993); START (Grossberg and Merrill 1992, 1996); MOTIVATOR (Dranias et al. 2008) |
| Grossberg 2018 (1.12.379) | not-a-model | No equation on pp. 1 to 50; no rate, weight, threshold, population size or step; learning laws for hemidiscs, Masking Field growth, rehearsal wave, SNr gate and TELOS saccades missing | CogEM and MOTIVATOR (Grossberg et al. 2008; Dranias et al. 2008); READ (Grossberg and Schmajuk 1987); LIST PARSE (Grossberg and Pearson 2008) |
| Grossberg 2019 (1.12.341) | not-a-model | Three inline relations only; no constant, no integration method; no SOVEREIGN2 results | VITE, VAM, DIRECT (Bullock and Grossberg 1988; Gaudiano and Grossberg 1991; Bullock et al. 1993); Masking Field (Cohen and Grossberg 1986, 1987) |
| Brito da Silva et al. 2019 (1.12.391) | partly | A survey with no simulation of its own; no numerical method or step size; most constants are ranges or user choices with no printed value | A chosen model and its source paper; several models (Fuzzy Min-Max, ArboART, SMART, LAPART, Hypersphere and Ellipsoid ARTMAP) are prose only |
| Grossberg 2020 (1.12.325) | no | ART STM equations and LTM laws not printed; fuzzy ARTMAP algebra not reviewed (p. 14); no VITE rate equations or fit constants; no VAM gains or step | ART from Carpenter and Grossberg 1987 (1.89.21); VITE from its source papers |
| Grossberg 2021 (1.12.305) | not-a-model | No equations; no parameter values; sign and kernel of most connections missing; time constants and gains missing; VPA-to-FEF learning rule not specified | MOTIVATOR (Grossberg et al. 2008; Dranias et al. 2008); nSTART (Franklin and Grossberg 2017, 1.12.381); LIST PARSE (Grossberg and Pearson 2008) |
| Grossberg 2021 (1.12.343) | partly | A, B, n, C, D, E and r_i unprinted; E undefined in the learning law; number of spectral cells not given; no integration method; circuits in words | Grossberg and Schmajuk 1989 for the six-cell settings (not in collection); Fiala et al. 1996 (1.12.409); Brown et al. 1999 (1.12.412); Franklin and Grossberg 2017 |
| Grossberg 2021 (1.12.355) | partly | Signal function f has no specific printed form in the equations, and its only explicit form is the linear case f(w) = Cw (Figure 13.34, p. 27); A, B, C unvalued; I, J and delta I unvalued; READ learning laws in words only; Fig. 13.33 OFF line as printed swaps the signal factors | Transmitter laws (Grossberg 1968, 1969) and dipole (Grossberg 1972a, 1972b), not in collection; READ laws in Grossberg and Schmajuk 1987 (1.12.369) |
| Grossberg 2021 (1.12.378) | not-a-model | No equations, no parameter value, no step; wiring in words and schematics | Grossberg 1967 to 1968 memory equations; CogEM algebra in Chapter 13 (1.12.355); Carpenter and Grossberg 1987a |
| Grossberg 2023 (1.12.313) | no | Every adaptive weight and its learning law missing; What, Where and Map Field activation equations missing; unit counts absent; reset and shroud rules not given as functions | MODE (Grossberg and Pilly 2008, 1.12.332); ARTSCAN Search (Chang et al. 2014, not in the title list); Fuzzy ARTMAP (Carpenter et al. 1992, 1.12.254); Hong and Grossberg 2004 (1.12.306) |
| Grossberg 2025 (1.12.321) | no | No connection signs or kernels for the ChatSOME stages; no parameter value for any model; architecture not implemented or tested as a whole | ChatSOME (Grossberg 2023, 1.12.313); ARTSCENE (Grossberg and Huang 2008, 1.12.329) |
| Grossberg and Seidman (1.12.396) | partly | No iSTART, ART or LAMINART equation; ART deferred to Carpenter and Grossberg 1991 and Grossberg 1999b; polyvalent constraint and cerebellar LTD law in words; no orienting-system law; A, B, C, mu, delta, alpha, beta, eps unvalued; input waveforms and initial conditions absent (p. 64) | Fiala et al. 1996 and Grossberg and Merrill 1992 (both in collection); the 2001 technical report of Raizada and Grossberg (1.12.461) for LAMINART |
| Grossberg (1.89.17) | partly | Signal function not fixed (threshold form Gamma on p. 11, cited there to Grossberg 1972c, and f(w) = max(0, w - Gamma) on p. 33, cited there to Grossberg 1974); no constant printed; delays tau and sigma unvalued; no integrator or step | Grossberg 1972a, 1972c, 1973, 1974 and 1970, none in the title list |

## What the family leans on

These are the earlier works that the papers in the family cite most often for equations or values. The collection status comes from the titles of the 318 papers.

| Earlier work | Cited by (tumbler) | In the collection |
| --- | --- | --- |
| Grossberg 1968, 1969 (transmitter laws; gated learning law) | 1.12.349, 1.12.355, 1.12.396 | No entry for 1968 or 1969 |
| Grossberg 1972a, 1972b (gated dipole; READ derivation) | 1.12.366, 1.12.369, 1.12.355, 1.12.379, 1.12.396, 1.89.17 | No entry for 1972 |
| Grossberg 1973, 1974 (noise-saturation proof; threshold form) | 1.12.366, 1.12.369, 1.12.388, 1.89.17 | No entry for 1972 to 1974 |
| Grossberg 1981a (shunting field equations) | 1.12.366 | No |
| Grossberg and Schmajuk 1987 (READ) | 1.12.355, 1.12.378, 1.12.379 | Yes, 1.12.369 |
| Grossberg and Schmajuk 1989 (six-cell settings; START parent) | 1.12.349, 1.12.343, 1.12.381 | No; the 1987 paper matches the surname only |
| Grossberg and Merrill 1992 (START) | 1.12.343, 1.12.396, 1.12.381 | Yes, 1.12.349 |
| Grossberg and Merrill 1996 (START cerebellar circuit) | 1.12.373, 1.12.381, 1.12.400 | No |
| Carpenter and Grossberg 1987 (ART 1) | 1.12.325, 1.12.378, 1.12.381, 1.12.396 | Yes, 1.89.21 |
| Carpenter et al. 1991, 1992 (Fuzzy ART; Fuzzy ARTMAP) | 1.12.313, 1.12.321, 1.89.26 | Yes, 1.12.275 and 1.12.254 |
| Carpenter and Grossberg 1991 (ART book) | 1.12.373, 1.12.395, 1.12.396 | Not matched by title |
| Raizada and Grossberg 2001 (LAMINART) | 1.12.373, 1.12.379 | Yes, at 1.12.354 (dated 2001); 1.12.456 is a 2000 paper with another title (Context-Sensitive Binding by the Laminar Circuits of V1 and V2) |
| Raizada and Grossberg 2003 (LAMINART) | 1.12.396, 1.12.400 | Yes, as the 2001 technical report submitted to Cerebral Cortex, at 1.12.461, 1.12.500 and 1.12.528 (same title; the texts do not show a journal publication) |
| Fiala, Grossberg and Bullock 1996 (mGluR timing) | 1.12.343, 1.12.396, 1.12.381 | Yes, 1.12.409 |
| Brown, Bullock and Grossberg 1999 (SNc filter) | 1.12.305, 1.12.343, 1.12.379 | Yes, 1.12.412 |
| Cohen and Grossberg 1986, 1987 (masking fields) | 1.12.379, 1.12.400 | 1987 yes (1.12.322); the 1986 paper cited is not matched by title (1.12.303 is a 1986 Cohen and Grossberg paper with another title) |
| Gaudiano and Grossberg 1991 (VAM, DODOG, ERG) | 1.12.325, 1.12.341, 1.12.400 | Not in the title list |
| Bullock and Grossberg 1988 (planned arm movements) | 1.12.325, 1.12.341 | Yes, 1.12.363 and 1.89.1 |
| Grossberg and Pearson 2008 (LIST PARSE) | 1.12.305, 1.12.313, 1.12.379 | Yes, 1.12.454 (and 1.12.398 and 1.12.455 under 2006) |
| Huang and Grossberg 2010 (ARTSCENE Search) | 1.12.305, 1.12.321 | Not in the title list |
| Chang, Grossberg and Cao 2014 (ARTSCAN Search) | 1.12.313, 1.12.321 | Not in the title list |
| Grossberg and Pilly 2008; Pilly and Grossberg 2012, 2014 | 1.12.313, 1.12.321, 1.12.381 | 2008 at 1.12.332 and 2012 at 1.12.357; 2014 not in the title list |
| Tan 2004 (FALCON); Tan and Xiao 2005 (TD-FALCON); Watkins 1989 | 1.89.26, 1.89.29, 1.89.30 | Not in the collection; Tan 1995 (ARAM, 1.12.268) is |
| Gancarz and Grossberg 1998; Grossberg and Vladusich 2010 | 1.12.343 (both); 1.12.341 (Vladusich only) | Not in the title list |

## Corrections and disagreements

The Dranias et al. record (1.12.395) is dated 2007 in the catalog, but Grossberg 2021 (1.12.305) cites it as 2008. The Brown et al. TELOS record (1.12.388) is dated 2003. Brown, Bullock and Grossberg is cited as 1999 and 2004 in Dranias et al. (1.12.395), and as 2004 in the 2013 and 2018 reviews (1.12.373, 1.12.379), which also cites the 1999 paper at p. 10. The 2013 review's 2004 date for TELOS is the date of 1.12.388, which is printed and catalogued 2003: the title matches and the years differ by one.

The BP-Q trial count differs between the two Tan papers. Tan, Carpenter and Grossberg (1.89.29) gives more than 40,000 trials for BP-Q, and its Fig. 2b crosses 90 percent near 32,000. Tan, Lu and Xiao (1.89.30) gives about 40,000 for BP-Q and about 30,000 for direct NDP. Tan, Carpenter and Grossberg (1.89.29) also puts TD-FALCON at 90 percent within 1000 trials.

The papers treat Rescorla-Wagner differently. Dranias et al. (1.12.395, PDF p. 46) say the discrete-time model behaves like Rescorla-Wagner and also produces overshadowing and interstimulus-interval effects that Rescorla-Wagner cannot produce. Grossberg 2018 (1.12.379, p. 18) says Rescorla-Wagner cannot explain why conditioned excitors extinguish and conditioned inhibitors do not, which CogEM explains. Grossberg and Schmajuk 1987 (1.12.369, PDF p. 4) say one READ circuit explains both extinction of an excitor and non-extinction of an inhibitor. These are different claims about one rival model.

Grossberg 2021 (1.12.305) names two models for the desirability results of Rudebeck et al. (2017). Page 4 credits MOTIVATOR with the prediction; page 6 says the CogEM model predicted the results in 2008. Page 7 introduces MOTIVATOR without the prediction.

The Grossberg 2021 chapter on timing (1.12.343) argues against Clark and Squire (1998), who held that normal humans acquire trace conditioning through intact declarative and episodic memory. The chapter says a spectral timing circuit may sustain a cognitive-emotional resonance without a mature model of episodic memory. This is a stated disagreement, not a correction of a number.

Internal conflicts within single papers: Franklin and Grossberg (1.12.381) give the spectral gate in several forms. Brown et al. 2003 (1.12.388) give Table 3 reaction times for overlap, gap and delay (55, 163 and 233 ms) that differ from the reaction times implied by the event times in the text (59, 140 and 169 ms). Gnadt and Grossberg 2007 (1.12.400, p. 79) write vigilance as sigma in the text and rho in the equations. Dranias et al. (1.12.395) disagree with their own text in four equations, as the port table shows.

Year and citation conflicts in the collection: the ARTSCENE model is cited as Grossberg and Huang 2009, but the title list dates 1.12.329 to 2008. Fazl, Grossberg and Mingolla are cited as 2009, and 1.12.392 is dated 2008. Hollerman and Schultz is 1995 at p. 10 of 1.12.412 and 1998 in its captions and references. Pribe et al. 1997 appears twice (1.12.410, part II, and 1.12.411, part I), and a citation to it does not show which one is meant.

Duplicate records: the Grossberg and Schmajuk 1987 paper is held at 1.12.369 and 1.12.370, which are one work. Bullock and Grossberg 1988 is at 1.12.363 and 1.89.1. The Raizada and Grossberg 2001 technical report, submitted to Cerebral Cortex, is held at 1.12.461, 1.12.500 and 1.12.528. The notes record 1.12.528 as byte-identical in text to 1.12.461, and the texts do not show a journal publication.

## Open points

Values that most papers do not print: the integration step, the initial state, and the constants of the circuit. A numerical step is printed in only two papers: 0.00033 in Dranias et al. (1.12.395, p. 51) and 0.001 s for the spiking model of Brown et al. (1.12.412, p. 16). Any port of a circuit in this family has to choose the other values.

The specific unresolved values are mu in 1.12.349 eq. 2, the epsilon and A_2 of 1.12.400, the tau of 1.89.30, the maximum activation I of 1.89.6, and the B_Ci of 1.12.381. The original 1980 network has no assembled form, so a port of the full F(1)-F(2)-arousal loop has to be written from the appendices.

The Figure 13.33 OFF line of 1.12.355 is printed as OFF = f(I*+J) y2 - f(I*) y1, beside a setup with S1 = f(I+J) and S2 = f(I) at equilibrium, after which the arousal I is raised to I*. Against that setup, the two signal terms appear swapped. A port should confirm the swap against the paper's derivation before it uses the line.

The 1.12.343 timing chapter prints no value for the spectral parameters A, B, n, C, D, E and r_i. The CS-US timing of 1.12.369 is not recoverable from its Figure 12.

Brito da Silva et al. (1.12.391) use the symbols I, J and u_max in eqs. 230 to 234. u_max appears beside Eq. 233 on p. 51 with no value; I is the argmax of Eq. 232 on p. 51; J is the category index, the row of U in Eqs. 232 and 233, and Eq. 234 on p. 52 names it as the category.

The year of Grossberg (1.89.17) is open between 2003 (catalog) and 1975 (file name). Grossberg and Seidman (1.12.396) is held as the 2004 version of the paper cited as 2006. The passages of 1.12.321 on Hopfield (1984) and Liapunov functions are not checked against the papers they cite.

## Bearing on lamina

kernel: The shunting on-center off-surround form appears in Grossberg 1980 (1.12.380), in Grossberg and Merrill 1992 (1.12.349, p. 8) and as Eq. 1 of Grossberg 2013 (1.12.373, p. 3). Grossberg 2021 (1.12.378, pp. 7 to 9) describes the same network in words, with no equation. The membrane form with C, V+ and V- of Franklin and Grossberg 2017 (1.12.381) is the same family, and its constants are unprinted.

pathway: The gated dipole with habituative transmitter gates, the antagonistic rebound and the opponent on and off channels (1.12.380, 1.12.369, 1.12.355) are pathway terms. The READ circuit of Grossberg and Schmajuk 1987 (1.12.369) is a full coupled assembly of 53 printed equation rows, some of them algebraic, and it is the closest match to a lamina pathway composition. Its inputs and initial state are unprinted.

layer: Layer 6 to 4 folded feedback (Grossberg 2013, 1.12.373, p. 15; Grossberg 2018, 1.12.379, p. 42) is the layer-role relation. No paper in the family writes the folded feedback as an equation.

laminart: LAMINART folded feedback appears in Grossberg 2000 (1.12.323, p. 10) and in the reviews that cite Raizada and Grossberg 2001. Gnadt and Grossberg 2007 (1.12.400) uses LAMINART as a block. The LAMINART parameters are not printed in this family, so the laminart package cannot be checked against this family's numbers.

listparse: LIST PARSE appears in Grossberg 2018 (1.12.379, p. 25, with the primacy and bowed gradients of Fig. 11 at p. 26) and in Grossberg 2021 (1.12.305). The layer labels for LIST PARSE in Grossberg 2013 (1.12.373, Fig. 13) disagree: the caption gives layers 4 and 6, and the page image of p. 32 labels X at layer 4 and Y at layers 5 and 6. The family does not settle the labels. The Grossberg and Pearson 2008 record (1.12.454) is the place to check them.

match: The ART search cycle, vigilance and match tracking (Grossberg 2013, 1.12.373, p. 8; Grossberg 2020, 1.12.325, pp. 12 and 14; the survey 1.12.391) are the match package's concern. The Tan papers (1.89.26, 1.89.29, 1.89.30) give choice, vigilance and template learning in the fuzzy ART form. Those papers are the nearest equation source for cortical.match in this family.

learning: The Gated Steepest Descent law (Grossberg 2021, 1.12.343, pp. 6 to 7), the spectral learning law with its Now Print gate (1.12.349, p. 10) and the associative learning law of Grossberg 1969a (cited by 1.12.369) are learning-law candidates. The 1.12.349 law states its Now Print gate in print, and the 1.12.343 law states its sampling-signal gate (p. 7).

fillingin: Boundary-gated surface filling-in appears in Grossberg 2000 (1.12.323, FACADE, p. 6), Grossberg 2013 (1.12.373, pp. 14 and 15) and Grossberg 2019 (1.12.341, Sec. 4.13, Fig. 6). The family gives no filling-in equation, so the fillingin package has no number to check against here.

cartword: cARTWORD is named in Grossberg 2013 (1.12.373, Fig. 17, which cites Grossberg and Kazerounian 2011) and in Grossberg 2021 (1.12.378). The family prints no cARTWORD equation.

kg14: The family touches the KG14 chunk field only through the Masking Field and list chunks (Grossberg 2018, 1.12.379, pp. 21 and 32 to 34; Grossberg 2013, 1.12.373, p. 37). No paper in the family writes the masking field as equations.

lightness: no paper in this family covers the retina-to-lightness front end.

## Papers in the family, by year

1980: Grossberg, "How does a brain build a cognitive code?" (1.12.380)
1982: Grossberg, "Processing of expected and unexpected events during conditioning and attention" (1.12.366)
1987: Grossberg and Schmajuk, "Neural dynamics of attentionally modulated Pavlovian conditioning" (1.12.369)
1992: Grossberg and Merrill, "A neural network model of adaptively timed reinforcement learning and hippocampal dynamics" (1.12.349)
1999: Brown, Bullock and Grossberg, "How the basal ganglia use parallel excitatory and inhibitory learning pathways" (1.12.412)
2000: Grossberg, "The complementary brain" (1.12.323)
2003: Brown, Bullock and Grossberg, "How laminar frontal cortex and basal ganglia circuits interact to control planned and reactive saccades" (1.12.388)
2007: Dranias, Grossberg and Bullock, "Dopaminergic and non-dopaminergic value systems in conditioning and outcome-specific revaluation" (1.12.395)
2007: Gnadt and Grossberg, "SOVEREIGN: an autonomous neural system for incrementally learning planned action sequences" (1.12.400)
2007: Tan, "Direct code access in self-organizing neural networks for reinforcement learning" (1.89.26; catalog 2006)
2007: Tan, Carpenter and Grossberg, "Intelligence through interaction" (1.89.29)
2008: Gnadt and Grossberg, "SOVEREIGN: an autonomous neural system for incrementally learning to navigate towards a rewarded goal" (1.12.328)
2008: Tan, Lu and Xiao, "Integrating temporal difference methods and self-organizing neural networks" (1.89.30)
2013: Grossberg, "Adaptive Resonance Theory" (1.12.373)
2015: Subagdja and Tan, "Neural modeling of sequential inferences and learning over episodic memory" (1.89.6)
2017: Franklin and Grossberg, "A neural model of normal and abnormal learning and memory consolidation" (1.12.381)
2018: Grossberg, "Desirability, availability, credit assignment, category learning, and attention" (1.12.379)
2019: Grossberg, "The Embodied Brain of SOVEREIGN2" (1.12.341)
2019: Brito da Silva, Elnabarawy and Wunsch, "A Survey of Adaptive Resonance Theory Neural Network Models for Engineering Applications" (1.12.391)
2020: Grossberg, "A Path Toward Explainable AI and Autonomous Adaptive Intelligence" (1.12.325)
2021: Grossberg, "How Prefrontal Cortex Works" (1.12.305)
2021: Grossberg, "Adaptively Timed Learning" (1.12.343)
2021: Grossberg, "From Knowing to Feeling" (1.12.355)
2021: Grossberg, "Overview: From Complementary Computing and Adaptive Resonance to conscious awareness" (1.12.378)
2023: Grossberg, "How children learn to understand language meanings" (1.12.313)
2025: Grossberg, "Neural network models of autonomous adaptive intelligence and artificial general intelligence" (1.12.321)
Undated in print: Grossberg and Seidman, "Neural dynamics of autistic behaviors: Cognitive, emotional, and timing substrates" (1.12.396; the iSTART model; catalog 2006, submitted August 2004 per the title page)
Undated: Grossberg, Chapter 6 of Attention, Reinforcement and Discrimination (1.89.17; catalog 2003, file name 1975)
