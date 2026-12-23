# Motor control: family guide

## Scope

The guide lists 35 records, from Grossberg 1987 (1.12.399) to Grossberg 2022 (1.12.403). Three more records carry the motor-control family tag (1.12.365, 1.12.373 and 1.89.4) and are not in the list. Ajemian, Bullock and Grossberg (1.12.331) has no printed year; its catalog year is 2000. The records classify most of the 35 as model papers. Most of the others are reviews or book chapters, and one is a target article with peer commentary (Clark 2013, 1.12.393). The years run 1987 to 2022, with most records falling in 1988 to 1997, 2000 to 2008, and 2019 to 2022.

Several records are the same work under more than one tumbler. Bullock and Grossberg 1988 appears as 1.12.363 and as the book form 1.89.1. Grossberg 2020 appears as 1.12.325 and 1.12.327. Grossberg and Pearson appear as 1.12.398 and 1.12.455 under one title. Technical report CAS/CNS TR-08-002 is held as both 1.12.398 and 1.12.454, and 1.12.455 is a separate report, CAS/CNS 2006-002. The count above treats each tumbler as one record, so the number of distinct works is smaller.

## How the models developed

The first step is the serial-order theory of Grossberg 1987 (1.12.399). It defines outstar factorization (PDF pp. 18 to 21), context-modulated avalanches (PDF pp. 24 to 28), hierarchical chunking (PDF p. 30), short-term read-out with long-term order gradients (PDF pp. 34 to 40), shunting competition with a quenching threshold (PDF pp. 43 to 48), the long-term memory invariance principle (PDF pp. 72 to 77), and a self-similar masking field (PDF pp. 80 to 90). It reports no simulations of its own. Its equations are partly unvalued, as the port table below shows.

The second step is the VITE trajectory generator, in Bullock and Grossberg 1988 (1.12.363; book form 1.89.1). A difference vector between target and present position is integrated and gated multiplicatively by a GO signal (1.12.363, PDF p. 22). The paper adds the PUP passive-update circuit, whose constants beta, gamma, delta and epsilon are not valued. Its closed form for a step GO is in Appendix A (PDF p. 39), and its simulations use growing GO signals (Figures 18 to 25). The book form 1.89.1 writes the same model with an explicit DV population (PDF p. 44), a sigmoid GO onset (PDF pp. 50 and 53), and a VITE+ variant that fits the Bizzi et al. peak-acceleration data (PDF p. 64).

The third step is the review Grossberg 1988 (1.12.367). It places binary, linear and continuous networks side by side. It states a Liapunov function for a Cohen-Grossberg class of short-term-memory networks (PDF p. 9), and it calls the rigorous convergence proof a technical matter that it does not carry out there, and it summarises ART 1 (PDF p. 23) and the VITE, PUP and HMI circuits.

The fourth step extends VITE to force and co-contraction. Bullock and Grossberg 1991 (1.89.34) adds the FLETE model, in which Renshaw feedback between opponent channels holds joint angle nearly fixed while force varies (PDF p. 33), and learned cerebellar gains that compensate moment-arm variation (PDF pp. 38 to 42).

The fifth step is the DIRECT model of Bullock, Grossberg and Guenther 1992 (1.89.2). It learns a direction-to-rotation map during random babbling (PDF pp. 22 to 25), using outstar learning, and then reaches without retraining in all six numbered simulations, including a tool, a clamped joint, a blind reach and a visual shift (PDF pp. 28 to 31). The paper gives the integrator as fourth-order Runge-Kutta with dt = 0.4 and 50 steps per training trial (PDF p. 26).

The sixth step is the cerebellar timing model of Fiala, Grossberg and Bullock 1996 (1.12.409). The conditioned eye-blink timing is placed in the Purkinje cell's mGluR1 cascade, which the paper states as a set of ODEs (PDF pp. 4 to 7). Summing 10 to 60 mGluR response sites gives a learned pause timed to the interstimulus interval (Figures 10 and 11). The paper integrates with fourth-order Runge-Kutta at steps of 0.0005 to 0.002 s (PDF p. 8).

Two interlimb-oscillation papers follow. Grossberg, Pribe and Cohen 1997 (1.12.411) builds a two-channel bimanual CPG from shunting equations, and it reproduces four properties of human bimanual tapping (Figures 2 and 3). Pribe, Grossberg and Cohen 1997 (1.12.410) extends that two-channel network to four channels, one for each limb, in the family of oscillators from Ellias and Grossberg 1975. It is a gait model with no afferent feedback (PDF p. 8). Only 1.12.411 names its integrator, LSODA at step 0.001 (PDF p. 3); 1.12.410 names none.

The saccade and pursuit line starts with Pack, Grossberg and Mingolla 2000 (1.12.340). Two opponent MSTv cells drive pursuit, and MSTd and MSTv interact through shunting membrane equations (PDF pp. 21 to 25). It integrates with fourth-order Runge-Kutta at 1 ms per step (PDF p. 26). Brown, Bullock and Grossberg 2003 (1.12.388) then builds TELOS, a laminar model of frontal eye field, basal ganglia and superior colliculus, with 56 numbered equations. Gnadt and Grossberg 2008 (1.12.328) is a chapter on the SOVEREIGN animat, which has no equations. Gnadt and Grossberg 2007 (1.12.400), a technical report on the same animat, prints equations for the motor side: the Motor DV System (Section 2.5.2, p. 37) holds reactive and planned orienting and approach commands, and Sensory-Motor NET Movement (Section 2.5.1, pp. 31 to 36) is a variant of the DIRECT arm-reaching model (p. 32). Its integration step is not printed, and the method is named only on p. 73, so no simulation can be rebuilt with every constant fixed.

Paine, Grossberg and Van Gemmert 2004 (1.12.319) tests AVITEWRITE, a handwriting model, against data from seven adults and 35 subject-letter prototypes. The average total correlation is 0.89 with a variable time shift and 0.80 with zero shift (PDF p. 9).

The LIST PARSE line starts with Grossberg and Pearson 2006 (1.12.398 and 1.12.455). Recurrent layers 4 and 6 hold item order, a layer 2/3 masking field of list chunks learns groupings through instar weights and returns expectations through outstar weights, and a motor plan field with winner-take-all selection feeds a VITE trajectory generator (1.12.454, eqs. 5 to 19, PDF pp. 99 to 103). The 2008 technical report 1.12.454 has the port verdict partly, as the table below gives. Silver et al. 2011 (1.12.404) extends it to lisTELOS, adding an Item-Order-Rank working memory with supplementary eye field selection (PDF pp. 39 and 41).

Two papers on speech and handwriting sit in parallel. Guenther 2006 (1.89.32) describes the DIVA model in words, with no equations, and Guenther and Vladusich 2012 (1.89.37) reviews it. Bohland, Bullock and Guenther 2010 (1.89.3) presents GODIVA, a model of speech production in which two queues, a phonological content layer in the left IFS and a frame layer in the pre-SMA, are gated by a basal ganglia loop and feed a Speech Sound Map (equations 1 to 14, PDF pp. 11 to 16). Its three simulations (Figures 9 to 11, PDF pp. 41 to 43) show performance only, and no decay, bound or threshold constant has a printed value.

Butz and Ray (1.12.251) is an ART model from a group outside Grossberg's. It is a bidirectional ARTMAP, two fuzzy ART modules joined by two mapfields, that learns action-effect links from random actions in a blocks world and is offered as a mirror-neuron model (equations 1 to 12, PDF pp. 2 to 3). The coupling to vector associative maps for motor control is proposed in prose and not simulated, and the paper prints no year.

From 2019 onward the family is mostly surveys. Grossberg 2019 (1.12.341) is a roadmap for SOVEREIGN2. Grossberg 2020 (1.12.325 and 1.12.327) argues that ART-based models can be explained and inspected. Grossberg 2021 has five records: a target-tracking chapter (1.12.285), an adaptive-timing chapter (1.12.343), an attention review (1.12.351), a CogEM theory chapter (1.12.355), and a book chapter on audition, speech and movement (1.12.394). Grossberg 2022 (1.12.403) applies the list-chunk and timing circuits to music. The timing chapter 1.12.343 draws on Fiala et al. 1996 (1.12.409) for its cerebellar section (PDF pp. 12 to 14).

## Mechanisms and where each is defined

The table lists the mechanisms that more than one record traces. The first-defined column gives the earliest record in this family that states the mechanism, with its page where the record gives one.

| Mechanism | First defined in the family | Recurs in |
| --- | --- | --- |
| Shunting on-center off-surround with quenching threshold | Grossberg 1987 (1.12.399), pp. 43 to 48 | Grossberg 1988 (1.12.367, p. 7 for the shunting equation; quenching threshold on p. 22); Pribe et al. 1997 (1.12.410, p. 4, shunting off-surround with no quenching threshold) |
| Outstar factorization and long-term order gradients | Grossberg 1987 (1.12.399), pp. 18 to 21 | Bullock, Grossberg and Guenther 1992 (1.89.2, outstar learning of direction traces, p. 38) |
| Masking field of list chunks | Grossberg 1987 (1.12.399), pp. 80 to 90 | Grossberg and Pearson 2008 (1.12.454, layer 2/3, eq. 5, p. 99); Grossberg 2022 (1.12.403, Figure 4A, level 2) |
| VITE difference vector gated by GO | Bullock and Grossberg 1988 (1.12.363), p. 22 | Bullock and Grossberg 1991 (1.89.34); Grossberg 2000 (1.12.323, p. 11); Grossberg and Pearson 2008 (1.12.454, eqs. 17 to 19, pp. 102 to 103) |
| Opponent agonist and antagonist channels | Bullock and Grossberg 1988 (1.12.363), p. 22 | Bullock and Grossberg 1988 (1.89.1, pp. 42 to 44); Bullock and Grossberg 1991 (1.89.34, p. 12) |
| Item-Order-Rank working memory | Silver et al. 2011 (1.12.404), pp. 7 to 9 (Section 2.2) | Grossberg 2021 (1.12.394, p. 54); Grossberg 2022 (1.12.403, Section 3.14; its Figure 5 shows the Item-and-Order precursor) |
| Gated dipole with habituative transmitter | Grossberg 2021 (1.12.355), pp. 21 to 25 | Grossberg 2021 (1.12.343, p. 6); Grossberg 2021 (1.12.351, p. 6) |
| ART matching rule with reset | Grossberg 1988 (1.12.367), p. 23 | Grossberg 2020 (1.12.325, Secs. 2.4 to 2.13); Grossberg 2021 (1.12.285, p. 15; 1.12.351, p. 18) |
| Long-term memory invariance and normalization rule | Stated in Grossberg 1987 (1.12.399), pp. 72 to 77; detail deferred to Grossberg 1978e, the theory of human memory (not confirmed in the collection) | Grossberg and Pearson 2008 (1.12.454, p. 17); Grossberg 2021 (1.12.394, p. 39) |
| Rehearsal wave with output-contingent inhibition | Grossberg and Pearson 2008 (1.12.454), p. 16 | Grossberg 2022 (1.12.403, Fig. 10); Grossberg 2021 (1.12.394, p. 37) |

The gated dipole in 1.12.355 is presented in full there, 1.12.343 restates it, and 1.12.351 names it. The LTM invariance principle is stated in Grossberg 1987 (pp. 72 to 77), and the family relies on it for the working-memory rules of 1.12.454 and 1.12.394. It is not established whether the 1978 works these papers cite are the same as the sources of the 1987 chapter.

## Port state

The verdict column gives each record's port verdict. "Not-a-model" means the paper prints no model equations to build. "No" means the paper is about a model but the equations needed to build it are not in the paper. "Partly" means the equations are in the paper, but at least one constant, kernel, input, initial condition or numerical procedure needed for every reported simulation must be chosen from outside it. "Yes" means that for at least one reported simulation every equation, constant, input and procedure is printed.

| Paper | Verdict | What blocks a port | Where the missing pieces are |
| --- | --- | --- | --- |
| Grossberg 1987 (1.12.399) | partly | Named constants (A, B, C, D, E, Gamma, epsilon, lambda, p, a, b, n) have no general values; h has no closed form; the match and reset law is in words only | Grossberg 1978 (main source for detail; not confirmed in the collection); Carpenter and Grossberg 1986 (held as 1.89.21, in the collection); Cohen and Grossberg 1986 (masking-field rules) |
| Bullock and Grossberg 1988 (1.12.363) | partly | PUP constants beta, gamma, delta, epsilon are not valued; Fitts's a and b are missing; no integrator or step | Integrator and step chosen by the port; PUP values from a source the record does not name |
| Grossberg 1988 (1.12.367) | partly | ART 1 dynamics are in prose only; muscle nonlinearity of Figure 12 not stated; masking |J| and family K not settled; no step | Carpenter and Grossberg 1987 (1.89.21, in the collection) for ART 1; Grossberg and Kuperstein 1986 (not in the collection) |
| Bullock and Grossberg 1988 (1.89.1) | partly | PUP constants unvalued, and the inflow scale is not printed; antagonist channel only in prose and Figure 13.16; no step | Grossberg and Kuperstein (1986), not in the collection, for the PUP and inflow constants |
| Bullock and Grossberg 1991 (1.89.34) | partly | alpha (its value in Fig. 2), m and n (eqs. 8, 14), epsilon (eq. 20), delta (eq. 2) and k (eq. 26) not printed; TPM-to-TPC mapping not modelled; no integrator | Gaudiano and Grossberg 1990, 1991 (not in the collection); Bullock and Grossberg (in press; transients and tri-phasic bursts) |
| Bullock, Grossberg and Guenther 1992 (1.89.2) | partly | Cell-window bounds, alpha, beta, zeta and eye-position constants not printed; learning-equation discretisation not stated | Gaudiano and Grossberg 1991 for AVITE and VAM (not in the collection) |
| Fiala, Grossberg and Bullock 1996 (1.12.409) | partly (one worked example fully printed) | Holds for Fig. 5B alone, the one curve whose equation and constants are all printed. The time-course runs of Figs. 7 to 14 need rate constants k1 to k11 and k16 to k21 (absolute k12 and k14 missing), scale constants I_max, D_max, G_max and C_max, and tau1 and tau2 as numbers, none printed; the eq. 5 denominator reads 20.0 where K_d = 20 µM with Hill 2 would need 400 | Fagni et al. 1991; De Schutter and Bower 1994a (conductance from granule cells); Bezprozvanny et al. 1991; Thomsen et al. 1993; Meissner et al. 1986; Nishizuka 1988 |
| Pribe, Grossberg and Cohen 1997 (1.12.410) | partly | D_ij h_ij(I) has no continuous form, only the Table 1 bands; integration policy not printed | Continuous form chosen by the port; design rule in Grossberg, Pribe and Cohen 1997 (1.12.411) |
| Grossberg, Pribe and Cohen 1997 (1.12.411) | partly | Pulse on-level for Figures 2 and 3 and phase-detection threshold for Figures 1B and 2 not printed | Chosen by the port; one-channel oscillator in Ellias and Grossberg 1975 (not located) |
| Grossberg 2000 (1.12.323) | not-a-model | No equations, parameter values, appendix, method or simulation of its own | FACADE (Grossberg 1994); LAMINART (Grossberg 1999; Grossberg and Raizada 2000); VITE (Bullock, Cisek and Grossberg 1998, not located); ART (Carpenter and Grossberg 1991); formotion; STORE |
| Pack, Grossberg and Mingolla 2000 (1.12.340) | partly | Object size r not printed; MT cell placement needs a seed; defaults C = 0.05, F = 1.0, J = 20.0, M = 0.5 have no stated provenance | Port chooses the placement; provenance of defaults unknown |
| Ajemian, Bullock and Grossberg 2001 (1.12.273) | partly | xi and tau not printed on any page; ellipse bin count and duration missing; simulation appendix is a web pointer only; population-vector analysis cited but not printed | Web appendix the paper cites (cns.bu.edu/pub/ajemian); Ajemian et al. 2000 (1.12.331) for the framework |
| Brown, Bullock and Grossberg 2003 (1.12.388) | partly | RK4 step size, initial state of every variable, N and N-bar outside the 100 ms pulses, countermanding STOP schedule and the 0.25 release threshold not printed | Integrator step and initial states chosen by the port; the on-line Appendix cited in Figure 2 is not in the paper |
| Paine, Grossberg and Van Gemmert 2004 (1.12.319) | partly | Integration method, power-law constant k, the simulation time base and the attention radius per subject not printed | Grossberg and Paine 2000 (not located) for the full implementation and target selection |
| Grossberg and Pearson 2006 (1.12.398) | partly | Integration step, membrane constants C_m and gamma_leak, chunk sizes J and K for Figure 12 not printed; monkey b and noise conflict across the records | For the step size, the authors' C++ implementation or a later article (A.1, PDF 96); the other values are not stated in the record |
| Grossberg and Pearson 2006 (1.12.455) | partly | Same unset constants as 1.12.398; cue timing after the last item is stated two ways within 1.12.455 (PDF 49 and PDF 80) | Not stated in the record |
| Guenther 2006 (1.89.32) | not-a-model | No equations and no adjustable numerical constants (the cell output rule prints a zero boundary in words); mathematics referred to Guenther, Ghosh and Tourville 2005 | Guenther, Ghosh and Tourville (not in the collection) |
| Gnadt and Grossberg 2007 (1.12.400) | partly | Integration step not printed on any page, and the method is named only on p. 73, so every simulation rests on a step the port picks; membrane constants (eqs 1 to 4), epsilon (eq 113), A_2 (eq 120), drive and reward magnitudes (eq 67) and Phi (eq 98) unvalued; Motor Plant (A3, p. 82) and the motor-memory map (A7, p. 93) given in words; vector-to-map transform named but not specified | Constants from the predecessor models (LAMINART, FORMOTION, Fuzzy ART, STORE, CogEM, DIRECT); ERG noise model from Gaudiano and Grossberg 1991 or Pribe et al. 1997 |
| Gnadt and Grossberg 2008 (1.12.328) | not-a-model | GO and ERG gate forms, chunk-learning rule and thresholds not printed; circuits cited per stage | LAMINART, FORMOTION, Fuzzy ART (1.12.275 in the collection) |
| Grossberg and Pearson 2008 (1.12.454) | partly | Five blockers: human b 0.7 in eq. 3 against 0.2 in Table 3; monkey b 2.3 against 2; three noise values; no integration step; expected rehearsal values in Table 3 missing | Henson et al. 1996 and Tan and Ward 2000 (not in the collection; data only as figure curves). A port must choose one set of values |
| Bohland, Bullock and Guenther 2010 (1.89.3) | partly | No decay, bound, threshold or timing constant has a value on any page; Table 1 (p. 44) is a symbol legend with none; u^p, u^f, the gate alpha and Omega are not given as functions of time; the motor loop has no equations; time step not printed | Values chosen outside the paper; the contents of the 1000-syllable SSM beyond the three demonstration syllables are not given |
| Silver et al. 2011 (1.12.404) | partly | Step size, the initial state of the free populations, the number of trials and runs per figure, and the noise seed and sampling convention are absent; the stimulation site i0 is unassigned; index conflicts in eqs. 5, 12, 24, 27 and 39; eq. 8 prints +0.2 P^Y where the text says decay; eqs. 43 and 44 disagree with the prose; counting-cell reset open | Grossberg and Repin 2003 (1.12.346, in the collection) for counting cells |
| Guenther and Vladusich 2012 (1.89.37) | not-a-model | No equation, gain, time constant, learning rate or numerical method | Guenther, Ghosh and Tourville 2006; Guenther et al. 1998 for the babbling-learned map |
| Clark 2013 (1.12.393) | not-a-model | No equations, layer sizes, learning rule or precision mapping | Friston's free-energy papers (no first-author record in the title list) |
| Grossberg 2019 (1.12.341) | not-a-model | GO signal, vigilance gain and VAM gains carry no values | Gaudiano and Grossberg 1991, 1992 (not in the collection) for the VAM equations |
| Grossberg 2020 (1.12.325) | no | Shunting equations, ART short-term and long-term laws, VITE rate constants and integration method not printed | Carpenter and Grossberg 1987 (1.89.21) |
| Grossberg 2020 (1.12.327) | no | Same article as 1.12.325, with the same verdict; shunting equations, adaptive-weight laws and choice-rule constants not printed | Carpenter and Grossberg 1987 and 1988 (1.89.21, 1.89.25); Bullock and Grossberg 1988 and 1989 (1989 not located); Gaudiano and Grossberg 1991, 1992 (not in the collection); Guenther 1995 (not in the collection) |
| Grossberg 2021 (1.12.285) | not-a-model | No equations, kernel values or time constants | Cameron, Grossberg and Guenther 1998 for the learned heading templates |
| Grossberg 2021 (1.12.343) | partly | Constants A, B, n, C, D, E and r_i unvalued; spectral cell count not given; E in the learning law undefined; SNc weight laws not printed | Grossberg and Schmajuk 1989 for the six-cell settings (the collection holds only the 1987 Psychobiology paper under this author pair, 1.12.369 and 1.12.370) |
| Grossberg 2021 (1.12.351) | partly | Signal functions f_j, g_j, h_i named but not specified; coefficients and vigilance value unvalued; reference list not viewed | Cited works per figure |
| Grossberg 2021 (1.12.355) | partly | Signal function f not given; constants A, B, C and values of I, J and delta I not printed; READ laws in words | Grossberg 1968d, 1969b (transmitter); Grossberg 1972a, 1972b (gated dipole); Grossberg and Schmajuk 1987 (READ); Grossberg and Levine 1987 (protocol) |
| Grossberg 2021 (1.12.394) | partly | A survey; circuit constants referred to the cited articles; no integration method, step or initial condition for any simulation | The articles it cites for each model |
| Grossberg 2022 (1.12.403) | not-a-model | Shunting membrane equations cited, not written; learned-weight laws, Masking Field growth rule and strip-map kernels unprinted, and the SpaN signal functions given without values; NormNet vowel accuracy not given | Supplementary Information the paper cites, not in the indexed text |
| Ajemian, Bullock and Grossberg, year not printed (1.12.331) | partly | Gaussian envelope G(i) has no equation or sampling rule; alpha and beta unvalued; inverse-kinematic formula (A3) has an argument above 1 when k2 is nonzero | Hocherman and Wise 1991 (not in the collection) for the curved-movement data |
| Butz and Ray, year not printed (1.12.251) | partly | The mapfield vigilances rho^ab and rho^ba are printed on no page, and eq. (5) needs rho^ab; the temporary vigilance increase and separate beta^ab and beta^ba are not printed; the ten-stack run has no stated parameters beyond s and b | Taken from outside the paper; the seed and the stopping rule of a run are not printed on any page |

## What the family leans on

The most-cited earlier works are Grossberg 1978a and 1978b. Grossberg 1987 (1.12.399) states the LTM invariance principle itself and defers for its detail to Grossberg 1978e, the theory of human memory. The only 1978 Grossberg title in the collection is 1.12.326, Communication, memory, and development (chapter pp. 184 to 230). Its record does not say whether it is 1978a or 1978b.

The second most-needed work is Carpenter and Grossberg, for the ART match and reset equations. Carpenter and Grossberg 1986 is held as 1.89.21, which was received in March 1986 and prints 1987, and Carpenter and Grossberg 1987 (1.89.25) is also in the collection. Both records print the match and reset equations (1.89.21 eqs. 2 to 5; 1.89.25 eqs. 4, 15 and 21).

The third group is the VAM, VITE-extension and head-to-muscle work of Grossberg and Kuperstein 1986 and 1989, and Gaudiano and Grossberg 1990, 1991, 1992. None of these is in the collection. Gaudiano and Grossberg supply the TPM-to-TPC mapping, the AVITE model and VAM, and Grossberg and Kuperstein supply the head-to-muscle map that the PUP equations are said to reuse. Grossberg and Paine 2000, the full AVITEWRITE implementation, is not located. Bullock, Cisek and Grossberg 1998, which the 2000 review (1.12.323) uses for VITE, is not located either.

For the masking field, Cohen and Grossberg 1983, 1986 and 1987 are in the collection as 1.12.272, 1.12.303 and 1.12.322. Both print growth rules: 1.12.303 has the masking field equation (eq. 10), and 1.12.322 has the random normalized growth rule (eq. A14, p. 23).

Ellias and Grossberg 1975, the family of cpa models that 1.12.410 builds on (p. 4), is not located. Edelman and Flash 1987, Hogan 1984 and Hocherman and Wise 1991 are not in the collection. Henson et al. 1996 and Tan and Ward 2000, which supply the human recall data for 1.12.454, are not in the collection; Henson 1998 is (1.12.498).

The collection has the works the family relies on for less central constants. Averbeck et al. 2002 (1.89.4), Fiala et al. 1996 (1.12.409), Pribe et al. 1997 (1.12.410 and 1.12.411), Brown et al. 1999 (1.12.412), Franklin and Grossberg 2017 (1.12.381), Ames and Grossberg 2008 (1.12.372), Gnadt and Grossberg 2008 (1.12.328) and Rao and Ballard 1999 (1.12.574) are all present. None of the pharmacological sources cited by 1.12.409 (Fagni, Bezprozvanny, Thomsen, Meissner, Nishizuka) has an entry in the collection.

1.12.369 and 1.12.370 are two records with the same title, both giving Psychobiology 15(3), 195-240. The catalog has no year for 1.12.370; its record gives 1987. 1.12.355 cites Grossberg and Schmajuk 1987, and 1.12.343 cites Grossberg and Schmajuk 1989.

## Corrections and disagreements

The two 1988 Bullock and Grossberg records (1.12.363 and 1.89.1) have the same title and different structure. The book form has 62 labelled equations, 12 in the body and 50 in its appendices; the journal article has 12 numbered body equations, and its equation table also runs to 62 rows. The book form adds the DV population, the PPC integrator, a sigmoid GO onset and a VITE+ variant (1.89.1, pp. 44, 50, 53, 64). The book form labels its Fitts's law derivation (A19, Appendix 1) as one case. The journal article gives no values for the Fitts constants a and b (p. 4).

Grossberg 1988 (1.12.367) calls PUP and HMI hypotheses (PDF p. 33). The two Bullock and Grossberg records give PUP equations and treat it as a model. The status of PUP therefore differs between the review and the model papers.

Grossberg 2020 (1.12.325) and Grossberg 2020 (1.12.327) both give the verdict no. The two records cite the same article under the same title.

The 2006 LIST PARSE record 1.12.398 gives conflicting parameter values within itself: monkey b is 2.3 in eq. 3 and 2 in Section 5.11, and the noise is given as a standard deviation of .015, a variance of .015 and a variance of .23. The list-length range in Figure 8a is also stated two ways: the text gives 5 to 10 for the simulation, while the data points run from 4 to 10 and the simulation curve from 1 to 10. Grossberg and Pearson 2008 (1.12.454) adds a human b conflict (0.7 against 0.2). Its verdict is partly, because a port has to choose one set of values for human b, monkey b and the noise, and the paper prints conflicting values for each.

Pribe et al. 1997 (1.12.410) says in Section 6 that the walk and run simulations need no arousal-dependent modulation of the inhibitory coefficients (p. 9). Its Figure 9 uses that modulation, and the paper does not reconcile the two.

Brown et al. 2003 (1.12.388) gives final-test reaction times in Table 3 that the text does not reproduce: overlap 55 against 59 ms, gap 163 against 140 ms, delay 233 against 169 ms. Equation 25 uses (p, q) = (1, 1) where Equation 23 uses the complement, and Equation 33 has coefficient 1.17 where Equation 34 has .17. These are not settled by the text.

Silver et al. 2011 (1.12.404) gives a verdict of partly, and its open points cover eq. 8, whose printed passive term (+0.2 P^Y) conflicts with the text's description of it as decay (p. 37); eqs. 43 and 44, which conflict with the prose on pp. 50 and 51; and the stimulation site i0, which is unassigned (p. 45). Clark 2013 (1.12.393) is a position article, not a model.

Clark and Squire (1998) held that normal humans acquire trace conditioning because they have intact declarative and episodic memory (PDF p. 2). Grossberg 2021 (1.12.343) argues against that, and says a spectral timing circuit may sustain a cognitive-emotional resonance without a mature model of episodic memory. The chapter leaves the episodic-memory question open, and presents its view as a contrast with Clark and Squire. Clark and Squire is not in the collection.

The dates of the DIVA mathematics disagree. Guenther 2006 (1.89.32) places Guenther, Ghosh and Tourville in 2005. Guenther and Vladusich 2012 (1.89.37) cites Guenther et al. (2006) for the full DIVA model and does not name the 2005 paper.

Bullock, Grossberg and Guenther (1.89.2) is dated 1992, as in the catalog and in technical report CAS/CNS-92-025.

The record for Ajemian, Bullock and Grossberg (1.12.331) gives the catalog year as 2000, but the paper prints no year. The 1.12.273 paper prints Cerebral Cortex 11:1124-1135 (Dec 2001) on its first page, so its year is 2001. Its record names Ajemian et al. (2000) as the companion paper.

## Open points

The integration step is unprinted in most records. Bullock and Grossberg 1988 (1.12.363 and 1.89.1), Bullock and Grossberg 1991 (1.89.34), Bullock, Grossberg and Guenther 1992 (1.89.2 gives dt = 0.4, so it is the exception), Grossberg 1988 (1.12.367), and Ajemian et al. 2001 (1.12.273) print no method or step. Brown et al. 2003, Grossberg and Pearson 2006 and 2008, and Silver et al. 2011 name RK4 without a step. Initial conditions are rarely given. The records that state a step are Fiala et al. 1996 (0.0005 to 0.002 s), Pack et al. 2000 (1 ms), Bullock et al. 1992 (dt = 0.4) and Grossberg, Pribe and Cohen 1997 (LSODA with step 0.001).

The following are not settled by the records: which of the two LIST PARSE reports (2006 or 2008) is the version of record; whether the Figure 15 and Figure 19 conditions of Grossberg 1988 (1.12.367) match Grossberg and Kuperstein 1986, which the text cannot settle; whether the blocking figures of Grossberg 2021 (1.12.355, Figs. 13.8, 13.10, 13.12) show simulations, since the text attributes the simulation of the competition in Figure 13.12 to Grossberg and Levine (1987) and prints no quantitative result; and whether the masking-field simulations of Cohen and Grossberg reproduce the figures of Grossberg 1987.

Grossberg 2019 (1.12.341) names ARTSCENE Search without a reference entry, and the Target Tracking chapter (1.12.285) has no decision-making section.

## Bearing on lamina

The family touches several of lamina's packages. Each entry below names the family records that bear on it and what the records give.

Kernel. The shunting on-center off-surround equation with quenching threshold is the common building block of the family. Grossberg 1987 (1.12.399, pp. 43 to 48) defines it, and Grossberg 1988 (1.12.367, p. 7) reuses it, and Pribe et al. 1997 (1.12.410, p. 4) reuses the shunting off-surround without the quenching threshold. The signal-function choice is discussed in 1.12.399 (Figure 6.13; the claim on p. 45), and the family's signal functions are not all specified.

Pathway. The outstar and instar laws, gated and habituative transmitter gates, and the gated dipole are the family's learning and gating terms. Grossberg 1987 (pp. 18 to 21) defines outstar factorization, the gated dipole is in Grossberg 2021 (1.12.355), and the LTM invariance rule is in 1.12.399 (pp. 72 to 77). The learned weight laws of 1.12.403 and the SNc weight laws of 1.12.343 are not printed.

Layer. The LIST PARSE records place order storage in layers 4 and 6, and list chunking in layer 2/3 (1.12.454, eq. 5, p. 99). Brown et al. 2003 (1.12.388, p. 15) drives FEF layer VI arousal from PFC working memory and ITa (Eq 13), and that layer gates the layer Vb output (Eq 21, p. 18). The layer kernels in lamina would be the target for these records.

Listparse. This is the closest family line to lamina's LIST PARSE assembly. Grossberg and Pearson 2006 (1.12.398 and 1.12.455), the 2008 report (1.12.454) and Silver et al. 2011 (1.12.404) describe the circuit. The parameter conflicts above bear directly on a port, and the 2008 record's verdict is partly, because the paper prints conflicting values for human b, monkey b and the noise, and a port must pick one set of values for each.

Cartword. Grossberg 2021 (1.12.394) names ARTWORD and cARTWORD among the models it joins into one architecture, and it prints no constants for them. The speech thread is otherwise described in words (Guenther 2006, 1.89.32; Guenther and Vladusich 2012, 1.89.37).

Kg14. The masking field of list chunks is defined in Grossberg 1987 (pp. 80 to 90) and rebuilt in layer 2/3 in 1.12.454 (eq. 5, printed p. 97). The family gives no growth rule for the masking field beyond what Cohen and Grossberg 1986 and 1987 supply. Whether the KG14 chunk field is the same mechanism is not established by these records.

Laminart. Grossberg 2000 (1.12.323, pp. 6 and 10) describes LAMINART folded feedback and FACADE. The LAMINART diagram (Figure 5, p. 10) prints no weights. Gnadt and Grossberg 2008 (1.12.328) cites LAMINART without equations. The family does not give LAMINART's equations.

Lightness. No family record bears on the retina-to-lightness front end. Grossberg 2000 (1.12.323, p. 14) names color and luminance channels without equations.

Fillingin. FACADE, the boundary-completion and surface-filling-in model, is summarised in Grossberg 2000 (1.12.323, p. 6). Grossberg 2020 (1.12.325 and 1.12.327) describes FACADE in words. Grossberg 2000 cites Grossberg 1994 for FACADE; the family does not supply that work, but the collection holds it as 1.12.487, a 1994 paper on 3-D vision and figure-ground separation.

Match. Grossberg 1988 (1.12.367, PDF p. 23) describes the ART 1 architecture and its orienting reset. The family's ART records restate the ART Matching Rule in prose or figures (1.12.325, Secs. 2.4 to 2.13; 1.12.285, p. 15; 1.12.351, p. 18, Fig. 24) and give the vigilance reset condition (1.12.325 and 1.12.327, Section 2.13, p. 14), but none prints the match or reset equations. Carpenter and Grossberg 1987 (1.89.21) is the source for those.

Learning. Learning laws for LTM and VAM recur through the family. Grossberg 1988 (1.12.367, PDF p. 7, eqs. 10 and 11) gives the LTM learning laws, and Grossberg 2021 (1.12.343, p. 7) a gated steepest-descent law. The lamina learning package would take these; the family's constants for them are unvalued.

## Papers in the family, by year

1987: Grossberg (1.12.399)
1988: Bullock and Grossberg (1.12.363); Bullock and Grossberg (1.89.1); Grossberg (1.12.367)
1991: Bullock and Grossberg (1.89.34)
1992: Bullock, Grossberg and Guenther (1.89.2)
1996: Fiala, Grossberg and Bullock (1.12.409)
1997: Pribe, Grossberg and Cohen (1.12.410); Grossberg, Pribe and Cohen (1.12.411)
2000: Grossberg (1.12.323); Pack, Grossberg and Mingolla (1.12.340)
2001: Ajemian, Bullock and Grossberg (1.12.273)
2003: Brown, Bullock and Grossberg (1.12.388)
2004: Paine, Grossberg and Van Gemmert (1.12.319)
2006: Grossberg and Pearson (1.12.398); Grossberg and Pearson (1.12.455); Guenther (1.89.32)
2007: Gnadt and Grossberg (1.12.400)
2008: Gnadt and Grossberg (1.12.328); Grossberg and Pearson (1.12.454)
2010: Bohland, Bullock and Guenther (1.89.3)
2011: Silver, Grossberg, Bullock, Histed and Miller (1.12.404)
2012: Guenther and Vladusich (1.89.37)
2013: Clark (1.12.393)
2019: Grossberg (1.12.341)
2020: Grossberg (1.12.325); Grossberg (1.12.327)
2021: Grossberg (1.12.285); Grossberg (1.12.343); Grossberg (1.12.351); Grossberg (1.12.355); Grossberg (1.12.394)
2022: Grossberg (1.12.403)
Year not printed: Ajemian, Bullock and Grossberg (1.12.331, catalog year 2000); Butz and Ray (1.12.251, catalog year 2004)
