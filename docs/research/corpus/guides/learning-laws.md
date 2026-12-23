# Learning laws: family guide

## Scope

The family holds 39 records, dated from 1978 to 2025, with one record (Grossberg, 1.12.390) whose catalog year is empty; its first page prints the 2021 copyright of the book. Several records are one paper filed twice. Grossberg and Schmajuk 1987 is 1.12.369 and 1.12.370. Grossberg and Seitz 2003 is 1.12.441 and 1.12.448. Grossberg and Williamson appear as 1.12.459 (1998), 1.12.458 (2000), 1.12.304 (2001) and 1.12.502 (2001), and these four records describe one model. The family therefore covers about 34 distinct works. Most are by Stephen Grossberg, alone or with a co-author. The others are Carpenter, Cohen, Bullock, Rao and Ballard, Brown, Cano Izquierdo, Andonie and Sasu, Amis and Carpenter, Gorchetchnikov, Pilly, Kazerounian, and Grossberg with Hwang, Mingolla, Seitz, Versace, Williamson and Pilly.

The family is about rules for changing connection weights, and about the circuits that use them. Its papers state learning laws in the shunting and ART vocabulary, then apply them to vision, motor control, conditioning, spatial navigation, and category learning under noise. Collection membership below was checked against the title index.

## How the models developed

The sequence starts with the shunting short-term memory (STM) and long-term memory (LTM) foundation and then divides into three lines that meet again in the 2000s.

Grossberg 1978 (1.12.326) states the shunting on-center off-surround network, its STM and LTM equations, and a signal function that is faster than linear at small values and linear above a transition level (p. 6). It is the source of the shunting form the later papers reuse. It prints 31 numbered equations and no parameter values, and it gives no simulation with a stated numerical protocol.

Grossberg 1980 (1.12.380) adds feedback. A match between F2 expectations and the F1 pattern locks activity into STM as resonance (p. 28). A mismatch quenches F1, releases arousal and resets F2 through an on-cell off-cell dipole (pp. 12 to 19). The paper runs no simulation. Its predictions are stated as untested (pp. 24 to 38). Grossberg 1982 (1.12.366) applies the gated dipole and LTM gating to conditioning and attention, with an orienting subsystem that resets STM on mismatch. It prints no differential equations for STM, transmitter or LTM. Its LTM-gated expectancy is given by Eqs 10 and 11 (p. 12), and the LTM learning rule is stated only as a qualitative condition (p. 23).

Cohen and Grossberg 1987 (1.12.322) adds the masking field, a shunting F2 network behind an adaptive filter from an F1 item field. It groups one F1 pattern into several groupings at once (Figs 6 and 7, p. 8), and with a non-Hebbian LTM law the field sharpens adaptively (Figs 9 and 10, p. 14). It proposes that each masking field be embedded in an ART module (p. 21).

Grossberg and Schmajuk 1987 (1.12.369, also 1.12.370) adds the READ circuit, a recurrent associative gated dipole with habituating transmitters and opposed on and off channels (first at p. 6). Part I simulates conditioning, extinction and partial reinforcement (Figs 13 to 26). Part II adds ART expectation and reset without equations for them.

Grossberg 1987 (1.12.399) applies the masking field and outstar factorization to serial order in speech, language and motor control. It adds a self-similar masking field (pp. 80 to 90) and chunking (pp. 30 to 33), and it reports no simulation of its own.

The adaptive resonance line starts with Grossberg 1987 (1.89.18). It argues from the instability of competitive learning that a vigilance-based match and reset is needed, and it states the 2/3 rule (p. 12). Carpenter and Grossberg 1987 (1.89.21) then formalizes ART 1 as a dimensionless STM and LTM system with seven theorems. Its reset is a vigilance test on the match ratio (p. 16), and its category learning stabilizes after finitely many trials for any list of binary patterns (p. 42). The collection also holds ART 2 under 1.89.25, but the family does not use it.

The motor line starts with Bullock and Grossberg 1988 (1.12.363), the VITE circuit. A difference vector at a match interface is gated by a GO signal and then integrated, which gives bell-shaped velocity profiles and duration invariance without a precomputed trajectory (eq. 3 and Section 17). Grossberg 1988 (1.12.367) reviews nonlinear networks, proves the Cohen-Grossberg Liapunov result, and shows that several earlier models are special cases (p. 9). Bullock and Grossberg 1991 (1.89.34) adds FLETE for muscle factorization and qualifies the Fitts and Woodworth result: VITE's invariance is approximate, and its Fitts errors depend on speed (p. 13). Bullock, Grossberg and Guenther 1992 (1.89.2) applies the same learning to DIRECT, a direction-to-rotation map learned by babbling, and tests it on six simulations (sections 3.3 to 3.8, PDF pp. 28 to 31; Figures 8 to 11 at PDF pp. 74 to 77).

Carpenter 1997 (1.89.23) brings the coding field to distributed codes. Each path carries a rectified dynamic weight, and its threshold grows by distributed instar or outstar laws (pp. 9 to 11). The paper states that dART is computationally equivalent to fuzzy ART (pp. 2 to 3). Carpenter 1999 (1.12.242), a commentary on Page's localist manifesto, names the same dART dynamic weight and distributed instar rule. It states that, with the distributed instar rule, the dynamic weights bound the sum of all LTM changes (p. 2), but it writes neither rule out, and it gives Page's uncommitted-node learning module in words only, defined for binary inputs (p. 4).

The conditioning and basal ganglia line continues with Brown, Bullock and Grossberg 1999 (1.12.412). A striosomal pathway whose calcium spikes have NMDA responses that mGluR1 potentiates learns an adaptively timed inhibition that cancels the dopamine burst (p. 15). The timing borrows the mGluR1 spectrum of Fiala, Grossberg and Bullock 1996 (1.12.409). Dranias, Grossberg and Bullock 2007 (1.12.395, MOTIVATOR, a technical report) builds this timing into a full value circuit. It prints 46 numbered equations, among them dopamine-gated outstar and instar laws (Eqs 8 and 9, p. 53), LTM rules for seven pathways (Eqs 36 to 42, pp. 63 to 65), and the adaptive timing weight Z (Eq 44, p. 65). The general learning rate epsilon of Eqs 6 to 9 and the constants A and B of Eqs 8 and 9 are not printed.

The laminar line starts with Grossberg and Williamson 1998 (1.12.459) and runs through the 2000 and 2001 records (1.12.458, 1.12.304, 1.12.502). Development begins with an axonal growth rule and competition, with instar learning for excitatory weights and outstar learning for inhibitory weights. It runs first on noise and then on rectangles. The developed network reproduces the projection, anisotropy, point spread and illusory contour effects (Figs 3 to 12 of 1.12.459). Balanced excitation and inhibition keeps development stable and gives the bipole property (p. 13). Grossberg 1998 (1.12.439) argues that folded feedback stabilizes this development. The layer 6-to-4 circuits activate layer 4 subliminally, which keeps wrong combinations of layer 4 and layer 2/3 cells from being active together, so incorrect horizontal connections are not learned (p. 19). It also proposes a test in which suprathreshold top-down priming would habituate the layer 6-to-4 synapses (p. 19). Grossberg, Hwang and Mingolla 2002 (1.12.371) applies FACADE-based boundary and surface alignment to the McCollough effect, with adaptive pathways, the first a habituative transmitter gate (eqs 13 and 14, p. 36). Grossberg and Seitz 2003 (1.12.441 and 1.12.448) adds a subplate that teaches orientation and ocular dominance maps to layers 4 and 6 and guides the early clustering of layer 2/3 horizontal connections (p. 2).

The ARTMAP-family line runs alongside. Cano Izquierdo et al. 2001 (1.89.16) proposes FasArt and FasBack, an ART-family neuro-fuzzy identifier with product-of-triangles activation. Andonie and Sasu 2006 (1.89.7) adds a per-pair relevance factor to the Fuzzy ARTMAP map field (FAMR), and Amis and Carpenter 2009 (1.12.375) adds a two-stage self-supervised protocol to distributed ARTMAP.

The 2005 to 2014 papers join the lines. Gorchetchnikov, Versace and Hasselmo 2005 (1.12.262) derives an STDP rule that uses only the signals present at the synapse, with four gated decay forms (eqs 22 to 27, pp. 6 to 8). Gorchetchnikov and Grossberg 2006 (1.12.310) shows dentate granule cells summing several grid-cell periods into place-scale codes, with prewired and then learned weights (p. 10). Grossberg and Versace 2008 (1.12.348) builds the SMART spiking model, which uses the gated STDP rule (pp. 11 and 28). Pilly and Grossberg 2012 (1.12.357) learns grid cells and place cells with the same self-organizing map laws (p. 6). The 2013 and 2014 reviews (1.12.373 and 1.12.290) restate ART. Kazerounian and Grossberg 2014 (1.12.330) adds a learning rule to the Item-and-Order working memory and its masking field (pp. 11 and 12). Cao, Grossberg and Markowitz 2011 (1.12.501) couples fuzzy ART view categories to an outstar law from persistent view integrators to object categories, with a thresholded signal of thresholds 0.1 and 0.9 (eqs 22 to 24, p. 9). An appendix theorem keeps the summed learned weights of a view at most 1 (p. 10), and the outstar rate alpha = 0.0046 is the one value the paper calls fitted to data (p. 9).

The 2021 and 2025 papers (1.12.287, 1.12.308, 1.12.343, 1.12.350, 1.12.368, 1.12.405) and 1.12.390, whose first page prints the 2021 copyright, are book chapters and reviews. They restate the laws and extend them to development, timing, navigation, the spiking form and category learning. The spiking review (1.12.405, 2025) argues that every earlier model that used the shunting equation for its neurons can be translated to a spiking model with at least the same explanatory range; it cites Cao and Grossberg 2012, pp. 14 and 15, for this claim. It prints no constants. Grossberg 2021 (1.12.355), chapter 13 of Conscious MIND Resonant BRAIN, is a model chapter on the gated dipole and the READ circuit. It prints the transmitter law of the habituative gate, dy/dt = A(B - y) - Sy (p. 22), and its equilibrium, y = AB/(A + S) (p. 23), but it gives no values for A, B or the signal function f. The READ learning laws have no printed equations, and the READ simulations on pp. 29 to 30 are described in words.

## Mechanisms and where each is defined

Each mechanism below is listed with its first definition in the family, by tumbler and page.

- Shunting on-center off-surround: Grossberg 1978 (1.12.326), p. 5. It recurs in 1.12.380, 1.12.367, 1.12.350 (p. 25) and 1.12.405 (p. 11).
- Signal function with quenching threshold: Grossberg 1978 (1.12.326), p. 6. It recurs in 1.12.399 (pp. 43 to 48), 1.12.367, 1.12.405 (p. 20) and 1.12.390.
- Outstar and instar learning: Grossberg 1980 (1.12.380), pp. 44 to 45. Outstar factorization is in Grossberg 1987 (1.12.399), pp. 18 to 21. The family also cites Grossberg's 1968 and 1976 laws for these, which the collection does not hold for 1968 (see What the family leans on).
- Gated dipole with habituating transmitter: Grossberg 1980 (1.12.380), pp. 50 to 51. The READ form is Grossberg and Schmajuk 1987 (1.12.369), p. 6.
- Adaptive resonance, reset and vigilance: Grossberg 1980 (1.12.380), p. 28, for resonance and the mismatch reset. Carpenter and Grossberg 1987 (1.89.21), p. 16, for the vigilance reset.
- The 2/3 rule: Grossberg 1987 (1.89.18), p. 12. Carpenter and Grossberg 1987 (1.89.21) states it at p. 12 as well.
- Masking field: Cohen and Grossberg 1987 (1.12.322), p. 3. The self-similar form is in Grossberg 1987 (1.12.399), pp. 80 to 90.
- Distributed dynamic weight: Carpenter 1997 (1.89.23), pp. 9 to 11, with the rectified weight [y_j - tau]^+.
- VITE difference vector and GO gating: Bullock and Grossberg 1988 (1.12.363), eq. 3 and Section 17.
- Habituative transmitter gate: Grossberg 1980 (1.12.380), pp. 50 to 51, under the dipole. The family's in-range form is Grossberg, Hwang and Mingolla 2002 (1.12.371), eqs 13 and 14 at p. 36.
- Instar and outstar laws in a laminar setting: Grossberg and Williamson 2001 (1.12.502), p. 21.
- Layer 6 to layer 4 modulation: Grossberg and Williamson 2001 (1.12.502), p. 3. The 2021 chapter restates it at p. 8 of 1.12.287.
- Bipole grouping: Grossberg and Williamson, p. 13 of 1.12.459 (1998), PDF pp. 38 to 41 of 1.12.458 (2000), and p. 4 of 1.12.304 (2001). The 2001 record 1.12.502 gives p. 8 for the same claim. The pages disagree across records.
- Gated steepest descent LTM law: written in Grossberg 2021 (1.12.343), Figure 15.11 at p. 7, where the text cites Figure 2.11 for the law, and in Grossberg 2025 (1.12.405), p. 12. Gorchetchnikov and Grossberg 2006 (1.12.310), p. 17, cites Grossberg (1974) and Grossberg, Hwang and Mingolla (2002) for gated learning equations of this kind. Grossberg, Hwang and Mingolla 2002 (1.12.371) is not shown to state the law itself.
- Gated STDP: Gorchetchnikov, Versace and Hasselmo 2005 (1.12.262), eqs 22 to 27 at pp. 6 to 8, reused by Grossberg and Versace 2008 (1.12.348), pp. 11 and 28.
- Spectral spacing: Gorchetchnikov and Grossberg 2006 (1.12.310) proposes a model in which dentate granule cells sum several grid-cell periods, so the combined input repeats at their least common multiple. Grossberg 2021 (1.12.368, pp. 17 to 21) adds a different mechanism under the same name, a dorsoventral response-rate gradient that is proposed to raise grid spacing along the medial entorhinal cortex. The two are not the same construction. Whether the second builds on the first is not established.
- ART matching rule: stated in Grossberg 2013 (1.12.373), p. 6, and in Grossberg 2021 (1.12.368), p. 8. The CA1-to-MEC version is at p. 8 of 1.12.368.
- Predictive residual error: Rao and Ballard 1999 (1.12.574), p. 8.
- Undercommitment and the modified signal function: Amis and Carpenter 2009 (1.12.375), pp. 14 to 18 for undercommitment and pp. 20 to 25 for the modified choice and signal functions.

## Port state

Each paper's verdict is taken from its record. "Not-a-model" means the paper prints no model equations to build. "No" means the paper is about a model, but the equations needed to build it are not in this paper. "Partly" means the equations are in the paper, but at least one constant, kernel, input, initial condition or numerical procedure needed for every reported simulation has to be chosen from outside it. "Yes" means that for at least one reported simulation every equation, constant, input and procedure is printed. The table lists the first blocker its record names and where the missing piece is.

| Paper | Verdict | What blocks a port | Where the missing pieces are |
| --- | --- | --- | --- |
| Grossberg 1978 (1.12.326) | partly | No values for A to E, epsilon, alpha, beta, D, M or the threshold variance; no integration method | Signal parameters in Grossberg 1973 (not in collection) |
| Grossberg 1980 (1.12.380) | partly | No equations for the mismatch detector, the arousal source or the F2 to F1 network; no constant has a value | Not stated in the family; the paper gives component equations in its appendices only |
| Grossberg 1982 (1.12.366) | partly | No differential equations for STM, transmitter or LTM are printed; transmitter rate laws are given in words (pp. 9, 35); the LTM trace growth rule is a qualitative condition only (p. 23) | ODE forms and shunting membrane equations as cited to Grossberg 1980 (Appendices C and D), 1981a, 1981b and 1982a |
| Cohen and Grossberg 1987 (1.12.322) | partly | Overlap term in A25 disagrees with A21 and the denominator (p. 24); no integration scheme | Stage 1 and 2 equations absent; growth rules in Cohen and Grossberg 1986 (1.12.303, not settled) |
| Grossberg and Schmajuk 1987 (1.12.369) | partly | Simulation inputs J, S_k, I, initial state, integrator and step absent; Part II ART reset has no equations | Record 370 names the S-D-S feedback equations as missing |
| Grossberg and Schmajuk 1987 (1.12.370) | partly | Signal function g not printed; gain H or L unsettled (Eq. 13); S-D-S feedback and drive gains absent | Grossberg 1972a and 1972b (not in collection) for READ |
| Grossberg 1987, serial order (1.12.399) | partly | No values for named constants; no closed form for h (Eqs 8 and 41); match and reset in words only | Carpenter and Grossberg 1986a,b (not located); Cohen and Grossberg 1986 (1.12.303, in collection) |
| Grossberg 1987, competitive learning (1.89.18) | partly | F1 and F2 circuit equations and match and reset rule absent; f, g and constants unvalued | Grossberg 1976b (one of 1.12.278 and 1.12.286, labels not matched) for the learning equation; Carpenter and Grossberg 1987b (not settled between 1.89.21 and 1.89.25) |
| Carpenter and Grossberg 1987, ART 1 (1.89.21) | partly | K, L, D_1, D_2, A_1, B_1, C_1, epsilon and M unvalued (order or inequality constraints only; N is set per run, 15 F2 nodes in the alphabet run); no integration scheme | Table 1, PDF 36 (order and inequality constraints only) |
| Bullock and Grossberg 1988, VITE (1.12.363) | partly | PUP constants beta, gamma, delta and epsilon in Appendix C unvalued; Fitts constants a and b and VITE+ latency unvalued | Grossberg and Kuperstein 1986 (not in collection) for the readout |
| Grossberg 1988 review (1.12.367) | partly | ART 1 dynamics are described in prose only; muscle plant nonlinearity and numerical method absent | Carpenter and Grossberg 1987a (1.89.21) for ART 1 equations |
| Bullock and Grossberg 1991 (1.89.34) | partly | alpha unvalued; TPM-to-TPC mapping unspecified; mass, damping, learning rate, relaxation and k unvalued | Gaudiano and Grossberg 1990, 1991 (not in collection) |
| Bullock, Grossberg and Guenther 1992 (1.89.2) | partly | Cell window bounds, alpha, beta, zeta, k_i, eye position, psi limits and the distribution of random initial configurations absent | Gaudiano and Grossberg 1991 (not in collection) for AVITE and VAM |
| Carpenter 1997 (1.89.23) | partly (one worked example fully printed) | Not blocked for the before-learning Table 1 runs (p = 1, 2 and 5, PDF p. 18); other runs need the initial threshold distribution, the rate of phi(t), and the time step and tolerance for continuous input; the dARTMAP map field has no equation | Carpenter 1994b and Carpenter and Gjaja 1994 (not located) |
| Carpenter 1999 (1.12.242) | not-a-model | The dynamic weight (p. 2) and the distributed instar rule are named but not written out; Page's learning module is given in words with no displayed equation (p. 3) | Carpenter 1996, Carpenter 1997 and Carpenter, Milenova and Noeske 1998 for the dART equations |
| Brown, Bullock and Grossberg 1999 (1.12.412) | partly | Initial conditions, trial counts, Figure 2 schedules, random seed and tolerance absent; working-memory input printed only as an on/off signal | Fiala et al. 1996 (1.12.409, in collection) for the mGluR1 spectrum; the peak count is unsettled |
| Dranias, Grossberg and Bullock 2007 (1.12.395) | partly | The general learning rate epsilon (Eqs 6 to 9), the generic A and B of Eqs 8 and 9 and the learned RHIN weights W^IR and W^GR are not printed or treated | The paper says RHIN weight learning is not treated (PDF 57 to 58) |
| Rao and Ballard 1999 (1.12.574) | partly | Fig. 6 constants alpha, lambda, k1, k2, sigma, sigma_td unvalued; window width and integrator absent | Olshausen and Field 1996, 1997 (not in collection) for the sparse prior |
| Grossberg and Williamson 1998 (1.12.459) | partly | Time step dt, developmental step and Cmax, Cmin unvalued | Olson and Grossberg 1998 (not in collection) |
| Grossberg 1998 (1.12.439) | not-a-model | No kernel, weight, time constant or signal-function gain is printed; the grouping and developmental simulations are cited, not reproduced | Grossberg, Mingolla and Ross 1997 and Grossberg and Williamson 1997 (simulations); Grossberg 1973, 1980 and Douglas et al. 1995 (membrane equations) |
| Grossberg and Williamson 2000 (1.12.458) | partly | Step size, developmental step, Cmax and Cmin unvalued | Olson and Grossberg 1998 (not in collection) |
| Grossberg and Williamson 2001 (1.12.304) | partly | Cmax and Cmin unvalued, so eq. (1) cannot run in absolute units; RK4 step, grid size beyond N = 30, Gabor parameters | Olson and Grossberg 1998 (not in collection) |
| Grossberg and Williamson 2001 (1.12.502) | partly | Integration step absent; Cmax and Cmin absent; V2 extension in text only | Grossberg and Raizada 2000 (1.12.422, in collection) for the attention case |
| Cano Izquierdo et al. 2001 (1.89.16) | partly | Initial unit values, centre learning rate, stopping rule, presentation order and tie rule unprinted; eq. 10 index mismatch | No cited source supplies these values; Marriott and Harrison 1995 (not in collection) for the imported Fuzzy ARTMAP and PROBART rows |
| Grossberg, Hwang and Mingolla 2002 (1.12.371) | partly | Binocular transmitter constant L_2 or L_1 unsettled (eq. 24); stimulus definitions in figure panels only; no endpoint, filling-in or stopping rule | McLoughlin 1995 data exist only as figure images |
| Grossberg and Seitz 2003 (1.12.441) | partly | Euler step for weight learning, retinal input mean and SD, layer 2/3 transmitter limit absent; equation inconsistencies on PDF pp. 49 and 50 | Grossberg 1968, 1976, 1980 and Carpenter and Grossberg 1987 for the laws (1968 not in collection) |
| Grossberg and Seitz 2003 (1.12.448) | not-a-model | The online Appendix A that the text cites is not in the extracted text; no governing equation is printed | Journal supplement; FACADE equations (Grossberg 1994, 1997) |
| Gorchetchnikov, Versace and Hasselmo 2005 (1.12.262) | partly | gbar_s (eq. 4) and V_theta (eq. 14) not given; Section 8 time constant and spike model absent | Gorchetchnikov and Hasselmo 2005 (cell model; not checked against the index) |
| Gorchetchnikov and Grossberg 2006 (1.12.310) | partly | Eq. 8 read literally leaves both intervals empty; EC grid input in prose only; Now Print signal has no equation | Prewired weights given only as a pattern (0.9 strong, 0.05 the rest; Table 1a), not per cell |
| Andonie and Sasu 2006 (1.89.7) | partly | alpha_a unvalued; q_0 unprinted for classification; S1/S2 relevance assignment differs between text (S1 q = 10) and table captions (S1 q = 1); seeds and tie-break | Carpenter et al. 1992 (1.12.254) for the Fuzzy ARTMAP architecture that FAMR varies |
| Grossberg and Versace 2008 (1.12.348) | partly | Conductances, weights, learning rate, bounds, gbar_AHP, C_M, N_leak, gap-junction strength absent | Hodgkin and Huxley 1952; Traub and Miles 2001 (not in collection); Destexhe 2000; Versace et al. 2007 (KInNeSS, not in collection) |
| Amis and Carpenter 2009 (1.12.375) | partly | Scaling of raw features to 0 to 1 is not printed (p. 6 gives only the range); five blue-related features are named only in words (p. 29); random seed, tie-breaking rule, initial weight variation for uncommitted nodes, and alpha and gamma for the Boston run are not printed | Not stated in the paper |
| Cao, Grossberg and Markowitz 2011 (1.12.501) | partly | The grid size and kernel extent are not printed; the normalizing constant N^v has no value; the continuous outstar rate a in eq 22 is unvalued, and only the discrete alpha = 0.0046 is printed | Fazl, Grossberg and Mingolla 2009 for the shroud dynamics, which this paper replaces with an on-off signal |
| Pilly and Grossberg 2012 (1.12.357) | partly | Random rotation range per trial not printed; top-down ART match described only | Sargolini et al. 2006 (not in collection) for trajectories |
| Grossberg 2013 (1.12.373) | no | No named model has its full equations; constants A to M and rho unvalued | Named model papers (Raizada and Grossberg 2001, Grossberg and Versace 2008, Grossberg and Pearson 2008) |
| Carpenter and Grossberg 2014 (1.12.290) | no | No dynamic equations; dynamic weight in words; vigilance in Boston runs not stated | Carpenter 1997 (1.89.23) and Carpenter 1994 (not located) for equations |
| Kazerounian and Grossberg 2014 (1.12.330) | partly | Constants E, F, L and H in eq. 6 unvalued; input gain 0.01 (eq. 2) versus 0.1 (text p. 10); J = 1 undefined in one formula | Grossberg 1976a (1.12.278 or 1.12.286, in collection) |
| Grossberg 2021, Laminar Computing (1.12.287) | not-a-model | Qualitative wiring only; no strengths, kernels, time scales or growth rules | Instar and outstar developmental equations in Chapter 5 of the book, not in the family |
| Grossberg 2021, A Universal Developmental Code (1.12.308) | partly | Closed forms of f, g and I(w) absent; A_x, A_y, B_x, B_y, D_x, D_y unvalued | Shunting network equations in earlier chapters of the book, which Table 17.1 compares term by term |
| Grossberg 2021, Adaptively Timed Learning (1.12.343) | partly | A, B, n, C, D, E and r_i unvalued; E undefined on the page; SNc learning equations absent | Fiala et al. 1996 (1.12.409); Brown et al. 1999 (1.12.412); Pribe et al. 1997 (1.12.410 and 1.12.411); Gancarz and Grossberg 1998 (not located) |
| Grossberg 2021, How a Brain Makes a Mind (1.12.350) | partly | Named constants A to M, M_k, Gamma_j, mu and nu unvalued; f, g and LTM target h unspecified | Chapters 1 and 5 of the book (masking field, ART matching rule) |
| Grossberg 2021, From Knowing to Feeling (1.12.355) | partly | A, B and C and the signal function f are unvalued; the READ learning laws have no printed equations; the ISI simulation (Figure 13.13) has no parameters | Grossberg and Schmajuk 1987 (READ), Grossberg and Levine 1987 (ISI parameters), Chapter 5 and Figure 5.14 (outstar sampling law), Grossberg 1968d and 1969b (transmitter equations) |
| Grossberg 2021, Learning Maps to Navigate Space (1.12.368) | partly | f and g symbols only; constants A, B, C, gamma, eta_m, lambda, rate spectrum and numerical method absent; spiking model has no parameters | Pilly and Grossberg 2012 to 2014 and Grossberg and Pilly 2012, 2014 (only 1.12.357 in collection) |
| Grossberg 2025, spiking review (1.12.405) | partly | Five rate equations and the membrane equation are printed, but no constant has a value; the signal and conductance functions have no closed form; each reported simulation has its inputs cited, not printed | Cao and Grossberg 2012 (1.12.438, in collection); Grossberg 1968 and 1973 (not in collection) |
| Grossberg 2021, Learning to Attend, Recognize, and Predict the World (1.12.390) | no | No numbered equations; signal functions, shunting constants, M, eps, quenching threshold, vigilance update, arousal constants unprinted | Carpenter and Grossberg 1987a (1.89.21); Carpenter et al. 1992 (1.12.254); Bhatt, Carpenter and Grossberg 2007 (1.12.359, eq. A5 not printed); Zaki et al. 2003 (not in collection) |

## What the family leans on

The works below are the ones the papers cite most often as the source of an equation or value. Collection status was checked against the title index.

Grossberg 1973 (Table I signal-function constants) is cited for equations by 1.12.326, 1.12.380, 1.12.399, 1.12.405, 1.12.308 and 1.12.390. It is not in the collection, and the index has no Grossberg entry between 1964 and 1975.

Grossberg's LTM theorems and associative and outstar and instar laws of 1968 to 1974 are cited by at least a dozen papers, among them 1.12.441, 1.12.304, 1.12.502, 1.12.262 and 1.12.405. None is in the collection. Ellias and Grossberg 1975, Grossberg and Levine 1975 and Grossberg 1969 are likewise absent.

Grossberg 1976a,b (1.12.278 and 1.12.286, titled Adaptive pattern classification and universal recoding, parts I and II) are in the collection. The a and b labels that the citing papers use are not matched to the two titles. Grossberg 1976 is cited for equations by 1.12.326, 1.89.18, 1.12.330, 1.12.441, 1.12.448, 1.12.304, 1.12.262, 1.12.357 and 1.12.308.

Grossberg 1978 (1.12.326) and Grossberg 1980 (1.12.380) are in the collection and are used by several of the 1987 to 1992 papers, among them 1.12.369, 1.12.399, 1.89.18 and 1.12.363.

Carpenter and Grossberg 1987 ART 1 (1.89.21) and ART 2 (1.89.25) are in the collection. The 1986a,b match and reset papers that Grossberg 1987 (1.12.399) cites are not located in the index.

Cohen and Grossberg 1986 is in the collection as 1.12.303, a 1986 speech paper. The masking growth rules that 1.12.399 and 1.12.330 use are not settled against it. Cohen and Grossberg 1983 (1.12.272) is also in the collection.

Carpenter, Grossberg and Rosen 1991 (Fuzzy ART, 1.12.275), Carpenter et al. 1992 (Fuzzy ARTMAP, 1.12.254 and 1.89.35) and Carpenter, Grossberg and Reynolds 1991 (ARTMAP, 1.12.315) are in the collection. So is Carpenter 1997 (distributed ART, 1.89.23). Carpenter 1994 (dOutstar and the rate of phi), Carpenter and Gjaja 1994 (choice-by-difference), and Carpenter, Milenova and Noeske 1998 are not located. Carpenter and Milenova 2000 (1.12.259) is a different paper from Carpenter, Milenova and Noeske 1998.

Gaudiano and Grossberg 1990, 1991 (habituation and AVITE), Grossberg and Kuperstein 1986 and 1989, and Bullock and Grossberg 1987 are not in the collection. Olson and Grossberg 1998, which 1.12.459, 1.12.458, 1.12.502 and 1.12.304 use for simple-cell development, is not in the collection either.

Gove, Grossberg and Mingolla 1995 (1.12.472), Grossberg and Mingolla 1985 (1.12.339), Grossberg and Raizada 2000 (1.12.422), and Raizada and Grossberg 2001 (1.12.354) are in the collection. The index also lists Raizada and Grossberg 2001 as 1.12.456 (2000), which has the same title as 1.12.354, and as 1.12.461, 1.12.500 and 1.12.528, which carry the title Towards a theory of the laminar architecture of cerebral cortex.

Gnadt and Grossberg 2008 (SOVEREIGN, 1.12.328) and Grossberg and Pearson 2008 (1.12.454) are in the collection. Fiala, Grossberg and Bullock 1996 (1.12.409), Brown, Bullock and Grossberg 1999 (1.12.412), Pribe et al. 1997 (1.12.410 and 1.12.411) and Franklin and Grossberg 2017 (1.12.381) are in the collection. Cao and Grossberg 2012 (1.12.438) is in the collection. Its catalog year is 2012; the text gives no year and says in press, after a revision dated October 2011.

Hebb 1949, Oja 1982, Gerstner et al. 1999, Hafting et al. 2005, Sargolini et al. 2006, Mhatre et al. 2010 and 2012, Pilly and Grossberg 2013, Grossberg and Pilly 2012 and 2014, Versace et al. 2007, and Kuperstein are not in the collection. Gorchetchnikov and Grossberg 2007 is held as 1.12.310 (printed 2006, catalogued 2007). Marriott and Harrison 1995 and Verzi et al. 1998 are not in the collection either.

## Corrections and disagreements between papers

The papers disagree with one another on several points. The most consequential are these.

Bullock and Grossberg 1991 (1.89.34, PDF p. 13) qualifies the Fitts and Woodworth claim of Bullock and Grossberg 1988 (1.12.363, p. 33). It says the position-code invariance is only approximate, and that the errors which obey Fitts's and Woodworth's laws depend on the rate α and the GO amplitude G.

The three laminar records disagree on Figure 13. The text of Grossberg and Williamson 1998 (1.12.459, PDF p. 25) says that halving the inhibition can lead to a loss of the bipole property. Its Figure 13 keeps the rule at 50 percent for layer 6 to 4. The 2000 record (1.12.458) gives Figure 13 caption reductions of 40 and 50 percent for W+ and 30, 40 and 50 percent for T+; its legends and text give 50 and 60 percent and 30, 50 and 60 percent.

Grossberg and Williamson 2000 and 2001 (1.12.458 and 1.12.304, pp. 41 and 14) answer the no-strong-loops argument of Crick and Koch 1998, which is not in the collection, with stability theorems.

Brown et al. 1999 (1.12.412, pp. 11 to 12) argue that a temporal-difference model without a separate inhibitory pathway would chain the dopamine burst backward in time. This is the authors' argument against Schultz et al. (1997).

Rao and Ballard 1999 (1.12.574, p. 6) does not rule out recurrent lateral inhibition as the source of some contextual effects. That qualifies its own account and does not correct a Grossberg paper.

Two papers report different results on noisy data. Cano Izquierdo et al. 2001 (1.89.16, p. 14) say Fuzzy ARTMAP overlearns under noise. Andonie and Sasu 2006 (1.89.7, p. 11) say FAMR gives lower RMSE than PROBART on noisy function mapping when the training pairs carry different relevance factors. These are different tasks, and the two papers do not directly contradict each other.

Grossberg and Versace 2008 (1.12.348, eq. 15, p. 29) prints .032 where the Traub and Miles (2001) form it cites, which is not in the collection, has 0.32. Kazerounian and Grossberg 2014 (1.12.330) gives an input gain of 0.01 in eq. 2 and 0.1 in the text on p. 10.

Grossberg 2021 (1.12.343) argues against Clark and Squire 1998 on whether normal humans acquire trace conditioning without intact episodic memory. Grossberg 2021 (1.12.350, p. 13) corrects Hebb 1949 on the Hebb postulate. Gorchetchnikov et al. 2005 (1.12.262) uses the Hebb rule (eq. 1) without correcting it. Kazerounian and Grossberg 2014 (1.12.330, p. 24) argue against TRACE, MERGE and TISK.

Gorchetchnikov, Versace and Hasselmo 2005 (1.12.262, p. 9) says that integrating its rule over a learning period gives the Gerstner rule. The paper states this as a claim. Its analysis (eq. 9) covers only the ungated simplified rule, so the gated equivalence is not shown.

Grossberg and Schmajuk 1987 (1.12.369, Figure 26) has a caption of 10 partial-reinforcement trials and a text of 20. Record 1.12.369 flags the trial count, and 1.12.370 flags the gain of Eq. 13.

Grossberg and Seitz 2003 appears as 1.12.441 and 1.12.448. The first counts 26 equations and gives verdict partly. The second counts none and gives verdict not-a-model, because its text names an Appendix A that is not in the PDF. The two records place the 80, 96 and 93 percent results on different pages.

Grossberg and Williamson 2001 appears as 1.12.304 and 1.12.502. Both have the same title and year. Their training description differs in wording. The first says training runs on Gaussian-filtered noise and then random rectangles. The second says 20,000 unstructured and 30,000 structured images. The records do not settle which is canonical.

The year of Amis and Carpenter 2009 (1.12.375) is 2009, while Carpenter and Grossberg 2014 (1.12.290) cites it as 2010. The year of Gorchetchnikov and Grossberg 2006 (1.12.310) is 2006 in the text and 2007 in the catalog. Pilly and Grossberg 2012 (1.12.357) cites Gorchetchnikov and Grossberg 2007, which is 1.12.310.

Grossberg 2013 (1.12.373) attributes spectral spacing to Grossberg and Pilly (in press). The records do not tie that attribution to the 2006 paper (1.12.310). Grossberg 2021 (1.12.368) gives the spectral spacing model at pp. 17 to 21.

Palma et al. 2012 (1.12.530) is listed in the title index and in its own record as Palma, Grossberg and Versace. The citing records 1.12.390 and 1.12.405 each give both orders, Palma, Versace and Grossberg and Palma, Grossberg and Versace.

Carpenter and Grossberg 2014 (1.12.290) is an encyclopedia review. Its record gives its title and authors as Carpenter and Grossberg, while the catalog entry gives a different title and authors. Whether the attached PDF is this article is not settled.

## Open points

Three pairs of records repeat a paper, and the records do not say which to keep for 1.12.369 and 1.12.370, 1.12.441 and 1.12.448, or 1.12.304 and 1.12.502. The four Grossberg and Williamson records (1.12.459, 1.12.458, 1.12.304, 1.12.502) are treated here as one model, and the records do not say which is the published version.

The catalog year of 1.12.390 is empty, and the extracted text gives no venue. The page-1 text layer names Stephen Grossberg, Oxford University Press, DOI 10.1093/oso/9780190070557.003.0005 and a 2021 copyright line. The rendered running head gives the book title, Conscious MIND Resonant BRAIN.

The year of Grossberg 1987 (1.12.399) is not confirmed by its text. The index gives 1987.

The 1976 papers in the collection, 1.12.278 (Part I) and 1.12.286 (Part II), are not matched to the 1976a and 1976b labels. The text of 1.12.286 cites Part I as 1976a, and its reference list gives it as 1976b.

Whether any simulation in the family reproduces the figure of another paper is not checked in the records.

The page for bipole grouping differs across the laminar records (see Mechanisms). Folded feedback is introduced in 1.12.459 on PDF pp. 11 to 12 (printed pp. 6 to 7).

The records give no parameters for the spiking GridPlaceMap in Grossberg 2021 (1.12.368, Figure 16.34). Grossberg 2025 (1.12.405) cites the spiking model to Pilly and Grossberg 2013 with no figure, prints no parameter values, and that 2013 paper is not in the collection.

Grossberg 2021 (1.12.368) places stripe cells in entorhinal layer III in the text (p. 10), and the box beside Figure 16.7 reads III in the page image and II in the extracted text. Grossberg 2021, Learning to Attend (1.12.390), gives Buschman and Miller as 2009 in the prose and as 2007 in one parenthesis.

Gorchetchnikov, Versace and Hasselmo 2005 (1.12.262) leaves open whether Section 8 uses eq. 5 or eq. 14 for the postsynaptic signal. The text gives A = -0.175, which implies eq. 14.

The coefficient in eq. 15 of 1.12.348 is .032, where the Traub and Miles (2001) form that the paper cites has 0.32.

## Bearing on lamina

The family touches most of lamina's packages through its learning laws, its masking and chunk fields, and its ART match rules.

The kernel package, which holds the shunting rate and the signal functions, is the closest match. Grossberg 1978 (1.12.326, p. 6) gives the signal function with a quenching threshold, Grossberg 1988 (1.12.367, p. 9) gives the Liapunov class that contains the shunting form, and Grossberg 2021 (1.12.350, p. 22) gives the ratio coding that solves the noise-saturation dilemma. Grossberg 2025 (1.12.405, p. 11) gives the shunting STM with automatic gain control.

The pathway package holds the habituative gate, the outstar and instar laws, and the gated decay forms. Their sources are Grossberg, Hwang and Mingolla 2002 (1.12.371, eqs 13 and 14), Grossberg and Williamson 2001 (1.12.502, p. 21), and Gorchetchnikov, Versace and Hasselmo 2005 (1.12.262, eqs 22 to 27). The gated steepest descent LTM law is at 1.12.405 (p. 12). Its sources are not fully in the collection.

The layer package holds the V1 and V2 layer roles. The layer 6 to 4 modulatory on-center and the layer 2/3 bipole are defined in 1.12.502 and 1.12.459. The subplate development in 1.12.441 and 1.12.448 gives the layer 4 and layer 6 maps. The SMART layer 5 burst and layer 6I modulation are in 1.12.348 (pp. 8 and 16).

The cartword and listparse packages hold the masking field and the item-and-list machinery. The masking field is defined in 1.12.322 (p. 2) and generalized in 1.12.399 (pp. 80 to 90). The item-and-order working memory with a learned masking field is in 1.12.330. LIST PARSE constants are unvalued in 1.12.373. In that review, the Figure 13 caption disagrees with the page image on the layer labels.

The kg14 package is the nearest family paper to the chunk field. Kazerounian and Grossberg 2014 (1.12.330) learns sequences into chunks, unsupervised with balanced weights, or supervised with an ART-style reset, and the chunk-length selectivity holds for four to nine items (pp. 13 to 15). Eq. 6 is printed in full, but its constants E, F, L and H have no values.

The laminart package, with its V1 and V2 layers 6, 4 and 2/3, has the most direct family sources. These are 1.12.459, 1.12.458, 1.12.304 and 1.12.502 (the development of horizontal and interlaminar connections, with the bipole property), 1.12.441 and 1.12.448 (subplate development), and 1.12.287 (the LAMINART chapter, qualitative only). The bipole balance is qualitative in the chapter. In the laminar papers it is stated as a rule, and the numbers printed beside it are the inhibition reductions of the Figure 13 tests in 1.12.459 and 1.12.458.

The lightness and fillingin packages are touched by Grossberg, Hwang and Mingolla 2002 (1.12.371). That paper uses boundary cells (BCS, eq. 15, p. 37), a bottom-up FCS pathway, and boundary-surface alignment, The filling-in equations are printed (Eqs 28 and 31 to 33), but the convergence rule for filling-in and the FCS stopping rule are not stated.

The match package holds ART search, vigilance and reset. Carpenter and Grossberg 1987 (1.89.21, p. 16) gives the vigilance reset and the category-learning theorems (p. 42). Grossberg 2025 and 2021 restate the ART matching rule and its match and mismatch signatures (1.12.405 pp. 16 to 17, 1.12.368 pp. 8 and 30 to 31). Grossberg 2021, Learning to Attend (1.12.390, PDF 36 to 38), gives the vigilance gate on the reset. The ARTMAP-family papers (1.89.16, 1.89.7 and 1.12.375) state the Fuzzy ARTMAP choice and map field rules, and 1.12.375 adds the undercommitment rule, which bear on match only where lamina uses those rules.

The learning package holds the record files and the laws. The family gives laws but no record formats, so it bears on the laws in cortical.pathway and on the learning rules that cortical.learning would run. The laws are the gated STDP rule of 1.12.262 (eqs 1 to 15 and 22 to 27), the gated learning law of 1.12.310 (p. 17), the self-supervised protocol of 1.12.375, the distributed weight of 1.89.23, and the relevance-weighted averages of 1.89.7 (eqs 15, 16 and 37).

## Papers in the family, by year

1978 1.12.326 Grossberg, Communication, memory, and development
1980 1.12.380 Grossberg, How does a brain build a cognitive code?
1987 1.12.322 Cohen and Grossberg, Masking fields
1987 1.12.369 Grossberg and Schmajuk, Neural dynamics of attentionally modulated Pavlovian conditioning (record 1)
1987 1.12.370 Grossberg and Schmajuk, the same paper (record 2)
1987 1.12.399 Grossberg, The adaptive self-organization of serial order in behavior
1987 1.89.18 Grossberg, Competitive learning: from interactive activation to adaptive resonance
1987 1.89.21 Carpenter and Grossberg, A massively parallel architecture for a self-organizing neural pattern recognition machine (ART 1)
1988 1.12.363 Bullock and Grossberg, Neural dynamics of planned arm movements
1988 1.12.367 Grossberg, Nonlinear Neural Networks: Principles, Mechanisms, and Architectures
1991 1.89.34 Bullock and Grossberg, Adaptive neural networks for control of movement trajectories
1992 1.89.2 Bullock, Grossberg and Guenther, A self-organizing neural model of motor equivalent reaching and tool use
1997 1.89.23 Carpenter, Distributed learning, recognition, and prediction by ART and ARTMAP
1998 1.12.459 Grossberg and Williamson, A neural model of how horizontal and interlaminar connections of visual cortex develop
1999 1.12.412 Brown, Bullock and Grossberg, How the Basal Ganglia Use Parallel Excitatory and Inhibitory Learning Pathways
1999 1.12.574 Rao and Ballard, Predictive coding in the visual cortex
2000 1.12.458 Grossberg and Williamson, the same model (record 2)
2001 1.12.304 Grossberg and Williamson, the same model (record 3)
2001 1.12.502 Grossberg and Williamson, the same model (record 4)
2001 1.89.16 Cano Izquierdo, Dimitriadis, Gómez Sánchez and López Coronado, Learning from noisy information in FasArt and FasBack
2002 1.12.371 Grossberg, Hwang and Mingolla, Thalamocortical dynamics of the McCollough effect
2003 1.12.441 Grossberg and Seitz, Laminar Development of Receptive Fields, Maps, and Columns in Visual Cortex (record 1)
2003 1.12.448 Grossberg and Seitz, the same paper (record 2)
2005 1.12.262 Gorchetchnikov, Versace and Hasselmo, A model of STDP based on spatially and temporally local information
2006 1.12.310 Gorchetchnikov and Grossberg, Space, Time, and Learning in the Hippocampus
2006 1.89.7 Andonie and Sasu, Fuzzy ARTMAP With Input Relevances
2008 1.12.348 Grossberg and Versace, Spikes, synchrony, and attentive learning by laminar thalamocortical circuits
2009 1.12.375 Amis and Carpenter, Self-Supervised ARTMAP
2012 1.12.357 Pilly and Grossberg, How do spatial learning and memory occur in the brain?
2013 1.12.373 Grossberg, Adaptive Resonance Theory: How a brain learns to consciously attend, learn, and recognize a changing world
2014 1.12.290 Carpenter and Grossberg, Adaptive Resonance Theory (encyclopedia review)
2014 1.12.330 Kazerounian and Grossberg, Real-time learning of predictive recognition categories that chunk sequences
2021 1.12.287 Grossberg, Laminar Computing by Cerebral Cortex
2021 1.12.308 Grossberg, A Universal Developmental Code
2021 1.12.343 Grossberg, Adaptively Timed Learning
2021 1.12.350 Grossberg, How a Brain Makes a Mind
2021 1.12.368 Grossberg, Learning Maps to Navigate Space
2025 1.12.405 Grossberg, Spiking Neural Models of Neurons and Networks for Perception, Learning, Cognition, and Navigation: A Review
2021 1.12.390 Grossberg, Learning to Attend, Recognize, and Predict the World
