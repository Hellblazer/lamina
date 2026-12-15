# S12 navigation: stripe, grid and place cells

Round 2 subsystem document. Built from the round 1 reader report (`spec-r1-S12-navigation-2026-12-15`, parts 1 to 3, collection art-architecture) and six paper extracts, each read whole: `papers/1.12.357.md`, `papers/1.12.310.md`, `papers/1.12.368.md`, `papers/1.12.373.md`, `papers/1.12.405.md`, `papers/1.12.341.md`. Locators of the form `papers/<tumbler>.md §n` point to the extract's section n. Printed page numbers and equation numbers are the paper's own. Claims marked [inferred] are the writer's reading and are not printed.

## 1. Scope

S12 computes two population codes for position from path-integration input. Stripe cells integrate velocity into a periodic phase on several spatial scales. Grid cells and then place cells learn from them by competitive instar and shunting map dynamics, so that grid cells fire on hexagonal lattices and place cells fire in single fields over larger spaces (`papers/1.12.357.md §1`).

The boundary with neighbours is as follows. Velocity and head direction enter as stated inputs (S05 for motion; the vestibular source is not assigned to a subsystem). The top-down attentive match from hippocampus to entorhinal cortex is the S07 matching mechanism applied to these maps (`papers/1.12.357.md §7`, `papers/1.12.373.md §40.2`). The spectral-spacing homology with spectral timing is S11. Place cells as the target vector for a movement difference vector belong to S13 (`papers/1.12.368.md §7` row 10; `papers/1.12.341.md §5.2`). Medial septum acetylcholine acts on grid cells in the 2021 chapter (`papers/1.12.368.md §2`, §7); no stack-level owner is assigned for it yet (section 10).

## 2. Model lineage

| Order | Model (paper, tumbler) | What it adds | Status in this stack |
| --- | --- | --- | --- |
| 1 | Spectral timing: Grossberg and Merrill 1992 (1.12.349); Fiala, Grossberg and Bullock 1996 (1.12.409) | Rate spectrum of timing cells and its mGluR realisation. Cited as the predecessor of the spatial model (`papers/1.12.310.md §8`). | Not extracted here; S11 owns it. |
| 2 | Gorchetchnikov and Grossberg 2007, Neural Networks (1.12.310) | One-dimensional spiking dentate model. Place fields from grid inputs whose scales combine by least common multiple (LCM). | Reference for the LCM rule and the spiking precursor. Superseded for the rate build by item 4. |
| 3 | GRIDSmap, Mhatre, Gorchetchnikov and Grossberg (not in T3) | Stripe-to-grid learning with a recurrent on-centre, a habituative gate, five map cells per scale, and a weight sum of 2 (`papers/1.12.357.md §8`). | Not held. Its equations are known only from the description in item 4. Year is 2010 in `papers/1.12.357.md §8` and 2012 in `papers/1.12.368.md §8`; not settled. |
| 4 | GridPlaceMap rate model, Pilly and Grossberg 2012, JOCN (1.12.357) | Removes the on-centre and the habituative gate. Rate shunting map cells, competitive instar on every weight, 200 grid cells per scale, 101 place cells. Equations 1 to 13 and parameters printed. | Reference for the recommended build (section 4). |
| 5 | Spiking GridPlaceMap, Pilly and Grossberg 2013 (2013a, b; not in T3) | Spiking translation with theta-band modulation (`papers/1.12.405.md §1`, §10; `papers/1.12.368.md §8`). | Not held. The 2025 review quotes its abstract and prints no equation. |
| 6 | Dorsoventral gradient, Grossberg and Pilly 2012, PLoS Computational Biology (not in T3; "in submission" in `papers/1.12.357.md §8`) | Gradient of grid spacings from a gradient of response rates. | Not held. Its content is known only as printed in item 7. |
| 7 | Spectral spacing, Grossberg and Pilly (cited "in press" in `papers/1.12.373.md §8`; credited 2014 for Fig 14B in `papers/1.12.341.md §9`) | Response-rate gradient of ten rates from 1 to 0.1, one habituation rate, and the STM, MTM and LTM laws in Figure 16.25. | Printed only in `papers/1.12.368.md` (Figs 16.24, 16.25). The source paper is not held. |
| 8 | Reviews and architectures: Grossberg 2013 ART review (1.12.373); SOVEREIGN2 2019 (1.12.341); chapter 16 of Grossberg 2021, Conscious Mind, Resonant Brain (1.12.368); spiking review 2025, Brain Sciences 15:870 (1.12.405) | Restate items 4 to 7. SOVEREIGN2 replaces the algorithmic NET with learned grid and place cells (`papers/1.12.341.md §8`). | Not models. Used for lineage and for the places where the later text differs from item 4. |

Item 4 is the only held print with the full equation set and its parameters, and the only one in which the grid and place stages are each stated as a closed rate system. [inferred from the extracts' statements of what each paper prints.]

## 3. Circuit

The reference model has three populations and a head-direction input. The table gives each as printed in `papers/1.12.357.md §2` unless another extract is named.

| Population | Symbol | Area and layer as printed | Driven by | Projects to | Equation |
| --- | --- | --- | --- | --- | --- |
| Head direction | phi(t) | Ring attractor, parahippocampal, described not simulated (`papers/1.12.368.md §2`) | Angular velocity | Stripe cells, as a cosine gain on linear velocity | Eq 1 uses the true heading |
| Stripe cell | S_dps, index d (direction), p (phase), s (scale) | Deeper MEC layers (`papers/1.12.357.md` Figs 1, 3); EC III (`papers/1.12.368.md §2`) | Displacement D_d (integrated velocity), reduced modulo s | Grid cells through w^g | Eqs 1 to 4 |
| Grid cell | g_js, G_js, index j within scale s | MEC layer II (`papers/1.12.357.md` Figs 1, 3; `papers/1.12.368.md §2`) | Stripe cells; lateral inhibition from other grid cells at scale s | Place cells through w^p; its own stripe weights through Eq 8 | Eqs 5 to 7 |
| Place cell | p_k, P_k, index k | Hippocampal area; CA3 in the captions, CA1 in the Introduction (section 9) | Grid outputs G_js, all scales | Not modelled further | Eqs 11, 12 |
| Top-down feedback, place to MEC | none | CA1 to deep MEC (`papers/1.12.357.md` Fig 1 caption) | Place cells | Grid and stripe cells | Not simulated; described as an on-centre off-surround attentive match |
| Medial septum, acetylcholine | none | Basal forebrain | Septal input | Grid cells: lower leak and AHP conductances (`papers/1.12.368.md` pp. 604 to 606) | None printed |

The stripe stage is an algorithmic ring attractor and not a dynamical circuit (`papers/1.12.357.md §2`, citing "simple algorithmic realization" in Methods). The grid and place stages are each a single shunting population with threshold output. The reference model prints no cortical layer 6, 4 or 2/3 role for any of its populations. In the 2021 chapter the spectral-spacing form adds a habituative transmitter z to the STM equation of each population (section 4, Table B), so the chapter's grid cells carry a gate the 2012 model does not.

The 2007 precursor differs. Its learning cells are dentate granule cells, a compartmental spiking neuron with a dendrite and a soma, an interneuron, and no cortical layer (`papers/1.12.310.md §2`).

## 4. Equations of record

### 4.1 Recommended build: the 2012 rate model

Transcribed from `papers/1.12.357.md §3`, each checked against the rendered pages 8 to 11 of the paper.

| Eq | As printed | Kit term (lamina) |
| --- | --- | --- |
| 1 | v_d(t) = cos(d - phi(t)) v(t) | None; fixed input. |
| 2 | D_d(t) = integral from 0 to t of v_d(tau) d tau | None; scalar integration. |
| 3 | omega_dps(t) = (D_d(t) - p) modulo s | None; the periodic reset. |
| 4 | S_dps(t) = exp( - [min(omega_dps, s - omega_dps)]^2 / (2 sigma^2) ), sigma = 0.07 s | None; Gaussian of a periodic distance. |
| 5 | dg_js/dt = -A g_js + (1 - g_js) [ alpha sum over d,p of S_dps w^g_dpsj ] - g_js [ beta sum over j' not j of G_j's ] | `Kernels.shuntRate` (Kernels.java:29) with decay A, ceiling 1, floor 0, e 1, p = alpha times the feedforward sum, q = beta times the lateral sum. Form match confirmed by reading the function. |
| 6 | G_js = Theta(g_js, Gamma) | `Signal` with threshold Gamma. |
| 7 | Theta(x, Gamma) = [x - Gamma]+ / (1 - Gamma) | `Signal.thresholdLinear` (Signal.java:29) gives [x - Gamma]+ only. The 1/(1 - Gamma) factor is absent (section 8). |
| 8 | dw^g_dpsj/dt = lambda_w G_js [ S_dps (1 - w^g_dpsj) - w^g_dpsj sum over (d',p') not (d,p) of S_d'p's ] | `InstarLaw` (InstarLaw.java:39) matches the form with d = 1, h = 1, a = lambda_w ([inferred] from the class javadoc, lines 10 to 22, and the two equations). The gate does not match: `InstarLaw` requires a Hill gate of exponent 1 or more (InstarLaw.java:79-80) and applies `Kernels.hill` (line 118). Eq 8's gate G is threshold-linear (Eq 7), so a threshold-linear learning gate is a kit gap (section 8.1). |
| 9 | dw^g_dpsj/dt = lambda_w G_js [ S_dps - w^g_dpsj S_s ] | Eq 8 rewritten. |
| 10 | S_s = sum over d',p' of S_d'p's | Defines the total stripe input at scale s. |
| 11 | dp_k/dt = -A p_k + (1 - p_k) [ alpha sum over j,s of G_js w^p_jsk ] - p_k [ beta sum over k' not k of P_k' ] | As Eq 5. |
| 12 | P_k = Theta(p_k, Gamma) | As Eq 6. |
| 13 | dw^p_jsk/dt = lambda_w P_k [ G_js (1 - w^p_jsk) - w^p_jsk sum over (j',s') not (j,s) of G_j's' ] | As Eq 8, gate P_k, with the same gate gap. |

Eq 9 follows from Eq 8 because the two sums collapse into S_s. Eq 5 and Eq 11 also fit Eq 1 of `papers/1.12.373.md §3` with B = 1, C = 1, E = 0, F = 1 and no external input [inferred from comparing the forms].

Recommended: build from Eqs 1 to 13 with the printed constants (section 5). The reason is that item 4 is the only held print with the complete set. The rate form matches Eqs 5 and 11 in the 2021 chapter's STM equation, minus the habituative term, so the build can adopt the chapter's extension later without changing the core [inferred].

### 4.2 Lineage table: the population dynamics (shunting map)

| Paper | Form as printed | Difference from Eq 5 |
| --- | --- | --- |
| 1.12.357, Eqs 5, 11 (`papers/1.12.357.md §3`) | -A x + (1 - x) alpha(excitatory sum) - x beta(lateral sum) | Reference. |
| 1.12.368, Fig 16.25 STM (`papers/1.12.368.md §3`) | mu_m [ -A V + (B - V)( sum w x + f(V) z ) - (C + V) sum over k not j of g(V_k) ] | Adds a gated term f(V) z (the habituative transmitter), constants B and C, and a rate spectrum mu_m. f and g are not defined. |
| 1.12.373, Eq 1 (`papers/1.12.373.md §3`) | -A x + (B - C x)[I + sum f y D z] - (E + F x)[J + sum g Y G Z] | General form. Eq 5 is a special case (section 4.1). |
| 1.12.310, Eq 1 (spiking, `papers/1.12.310.md §3`) | Conductance-based membrane equation for V^S and V^D | Not comparable at the rate level. |

### 4.3 Lineage table: the learning law (instar)

| Paper | Form as printed | Note |
| --- | --- | --- |
| 1.12.357, Eqs 8, 13 | lambda G [ S (1 - w) - w sum over others S ] | Competitive instar with a threshold-linear gate. Initial weights U[0, 0.1], lambda 0.01. |
| 1.12.368, Fig 16.25 LTM (`papers/1.12.368.md §3`) | lambda g(V) [ (1 - w) x - w sum over others x ] | Same form. The gate is g(V), not specified. Rate lambda not printed. |
| 1.12.373, Eq 4 (`papers/1.12.373.md §3`) | M f_j(x_j) [ h_i(x_i) - z_ij ] | Instar with no competition term. |
| 1.12.310, Eq 6 (spiking, `papers/1.12.310.md §3`) | lambda f_G(V) ( g f_N(V) (w_hat - w_check) + w0 - w ) | Gated decay toward w0 with no sum over items. Table A1 gives lambda 0.1, w_hat 1.1, w_check 0, w0 0.05. |
| lamina `InstarLaw` (K60) | a g(C_j) [ (1 - W) d x_i - h W sum over k not i of x_k ] | Equals Eqs 8 and 13 in form with d = h = 1; the gate differs (section 8.1). Its javadoc gives a = .001 for KG14 eq 12 (InstarLaw.java lines 10 to 22); Eq 8 uses lambda_w = 0.01. |

Recommended: Eqs 8 and 13 of 1.12.357. The 2021 chapter prints the same form with an unspecified gate, so the two agree on the form and differ only on the gate. The spiking law of 1.12.310 is not used at the rate level.

### 4.4 Lineage table: the habituative transmitter

| Paper | Form as printed | Note |
| --- | --- | --- |
| 1.12.357 | None. The Discussion removes the GRIDSmap habituation (`papers/1.12.357.md §8`). | The extract gives no reason for the removal. |
| 1.12.368, Fig 16.25 MTM | eta [ (1 - z) - gamma z f(V)^2 ] | Recovery toward 1, depletion by the squared signal. Has no lambda s term. |
| 1.12.373, Eq 2 (`papers/1.12.373.md §3`) | dy/dt = H (K - y) - L f_k(x_k) y_k | Mass-action depletion. The paper says the mass-action term "may be more complex" and has no lambda or mu term. |
| lamina `Kernels.habituativeRate` (Kernels.java:46) | eps (1 - z) - z (lambda s + mu s^2) | Matches the chapter's MTM with eps = eta, lambda = 0, mu = eta * gamma and s = f(V) (eta multiplies both terms) (`papers/1.12.368.md §3`, Fig 16.25 MTM). Does not match Eq 2 of 1.12.373. |

The 2012 model and the 2021 chapter disagree on whether the gate is present. The disagreement is recorded, not resolved (section 10).

### 4.5 Output signal

Eq 7 of 1.12.357 is the only printed output signal for the grid and place stages. The chapter's f and g are unprinted. The 2007 model uses f_G(V) = V^2 (`papers/1.12.310.md` Eq 7), which belongs to the spiking precursor. lamina's `Signal` with `rectify = true` gives [x - gamma]+; the 1/(1 - Gamma) of Eq 7 must be carried by a coefficient.

## 5. Parameters

### 5.1 Printed constants for the recommended build (1.12.357)

| Symbol or item | Printed value | Locator |
| --- | --- | --- |
| A (passive decay) | 10 | `papers/1.12.357.md §4`; Simulation Settings |
| alpha (feedforward gain) | 100 | same |
| beta (lateral inhibition gain) | 30 | same |
| Gamma (output threshold) | 0.25 | same; Eq 7 |
| lambda_w (learning rate) | 0.01 | same; Eqs 8, 13 |
| sigma (stripe tuning width) | 0.07 s | same; Eq 4 |
| Stripe spacings s | 20, 35, 50 cm | same |
| Stripe directions | 18, every 10 degrees | same |
| Phases per direction | p = 0, s/5, 2s/5, 3s/5, 4s/5 | same |
| Grid cells per scale | 200 | same |
| Place cells | 101 | same |
| Initial weights | uniform on [0, 0.1] | text after Eq 9; Eq 13 text |
| Initial state | D_d = 0; g and p = 0 | `papers/1.12.357.md §4` |
| Time step | 2 ms, Euler forward | Simulation Settings; Appendix |
| Trials | 30; each a rotation of the 9.93 min trajectory | Results; §5 |
| Trajectory | 100 by 100 cm, Sargolini et al. 2006, interpolated 20 ms to 2 ms | §5 |
| Prefix path | straight, 30 cm/s, to the start | §4, §5 |
| Occupancy bin; output smoothing | 2.5 cm; 5 by 5 Gaussian, sd 1 | §5 |
| Grid cell criterion | grid score above 0.3 | §4 (from Langston et al. 2010) |
| Place cell criterion | spatial information above 0.5 | §4 (from Langston et al. 2010; Wills et al. 2010) |
| Grid group criterion | r at least 0.7, orientation difference below 5 degrees | §4, Fig 7 text |
| Weight-share peak threshold | 0.0225 | §4, Fig 10 text |

### 5.2 Printed constants of the 2021 chapter (1.12.368)

Nine stripe directions at 20 degree steps; four phases; stripe scales 20 and 35 cm; ten response rates from 1 to 0.1 along the dorsoventral axis, 25 grid cells per rate; 40 learning trials; a real rat trajectory of about 10 minutes in 100 by 100 cm (`papers/1.12.368.md §4`, Fig 16.24). The chapter's stripe set differs from the 2012 model's (18 directions, five phases, three scales). Its orientation separations for hexagonal grids are 7, 10, 15 and 20 degrees and random (Fig 16.13).

### 5.3 Printed constants of the 2007 precursor (1.12.310), for reference only

Learning law: lambda 0.1, w_hat 1.1, w_check 0, w0 0.05, initial weights uniform on [0, 1.1] in the third simulation (Table A1, p. 19; p. 17 l. 829 to 830). Synaptic and neuron constants: w_exc 3, w_inh 1, C_M 1 uF/cm^2, E^E +60 mV, E^I -10 mV, E_A -30 mV, R_A 25 kOhm cm, V^theta 30 mV (granule) and 20 mV (interneuron), s_i 0.03 and s_q 0.06 mS/(mV cm^2), and the conductance time constants of Table A2 (pp. 19 to 20). The spiking constants are not used by the recommended build.

### 5.4 Unprinted quantities a build would need

For the 2012 model: the units of A, alpha, beta and lambda_w (`papers/1.12.357.md §4`); the unit of sigma (cm assumed); the grid score, grid spacing and spatial information formulae (defined in Sargolini et al. 2006, Skaggs et al. 1993, 1996, not held); the head-direction or stripe modulation law beyond the cosine gain; the spacing schedule along the dorsoventral axis (the Discussion gives it in words; the 2012 model fixes three values).

For the 2021 chapter: A, B, C, gamma, eta_m, lambda, mu_m, and the forms of f and g (Fig 16.25); the habituation rate ("fixed", value not printed, Fig 16.24); the mapping from mu_m to the response-rate list; the integrator and time step; the initial conditions; the gridness definition; the spiking constants (`papers/1.12.368.md §4`).

## 6. Interfaces

| Signal | Source to target | Sign | Type | Time scale | Locator |
| --- | --- | --- | --- | --- | --- |
| Linear velocity along direction d | Vestibular or animat velocity to stripe ring | Excitatory | Driving | Per step (2 ms in the model) | `papers/1.12.357.md §7`; Eq 1 |
| Heading as cosine gain on velocity | Head direction to stripe cells | Multiplicative, modulatory | Modulatory | Moment to moment | `papers/1.12.357.md §7`; `papers/1.12.368.md §7` row 3. Only the true heading is simulated. |
| Angular velocity | Vestibular to head-direction cells | Signed | Driving | Moment to moment | `papers/1.12.368.md §7` row 1; `papers/1.12.341.md §7` |
| Stripe activity | Stripe cells S to grid cells g | Excitatory, learned | Driving and learning | 2 ms | Eqs 5, 8 |
| Grid output | Grid cells G to place cells p | Excitatory, learned | Driving and learning | 2 ms | Eqs 11, 13 |
| Grid output as gate | G_js gates Eq 8 | Gate | Learning gate | 2 ms | Eq 8 |
| Place output as gate | P_k gates Eq 13 | Gate | Learning gate | 2 ms | Eq 13 |
| Lateral inhibition | Other grid cells of scale s to grid cell j; other place cells to place cell k | Inhibitory | Off-surround | 2 ms | Eqs 5, 11 |
| Top-down place to grid | CA1 place cells to MEC | Modulatory, on-centre off-surround | Attentive match (S07) | Not simulated | `papers/1.12.357.md` Fig 1 caption; `papers/1.12.373.md §40.2` |
| Visual landmarks | Place-to-grid feedback carries landmark information | Excitatory | Modulatory | Not stated | `papers/1.12.310.md §1` (proposed, not simulated) |
| Visual context | Visual context to place cells | Excitatory | Driving | Continuous | `papers/1.12.368.md §7` row 6 (Chen et al. 2013, p. 575) |
| Medial septum acetylcholine | Septum to grid cells, lowers leak and AHP | Modulatory | Modulatory | Slow tonic and phasic | `papers/1.12.368.md` pp. 604 to 606 |
| Back-propagating action potential | Postsynaptic spike to dendrites of winning cells | Positive | Learning signal | Per theta cycle | `papers/1.12.368.md §7` row 9 |
| Theta-bound Now Print | Medial septum to granule cells (2007 model) | Modulatory, learning | Learning gate | Transient, theta-bound | `papers/1.12.310.md §7` row 3 (no equation) |
| Place cells to movement difference vector | Place cells, minus present position, to difference vector | Signed | Driving | Per movement | `papers/1.12.368.md §7` row 10; `papers/1.12.341.md §7` |

Exchanges with S11 are homology, not a shared signal. The rate gradient of grid learning is called computationally homologous to the spectral-timing rate gradient (`papers/1.12.368.md §7`; p. 589). The 2012 paper calls the temporal and spatial scales a prediction, not a fit (`papers/1.12.357.md §7`, Discussion). The 2007 model's homology is stated in words only, and no shared equation is printed (`papers/1.12.310.md §10`).

## 7. Results the subsystem must reproduce

The rate model's printed targets are in Table 1 and the Results of `papers/1.12.357.md §6`. The table gives the same trajectory each trial against a novel trajectory each trial.

| Measure | Same trajectory each trial | Novel trajectory each trial | Printed measure |
| --- | --- | --- | --- |
| Grid cells with grid score above 0.3, at 20 cm | 39 of 200 (19.5 percent) | 131 (65.5 percent) | Count, Table 1 |
| Grid cells, 35 cm | 85 (42.5 percent) | 146 (73 percent) | Same |
| Grid cells, 50 cm | 137 (68.5 percent) | 176 (88 percent) | Same |
| Unique grid groups, 20, 35, 50 cm | 22, 32, 48 | 97, 106, 85 | Count, Table 1 |
| Average grid group size | 1.77, 2.13, 2.85 | 1.35, 1.38, 2.07 | Table 1 |
| Place cells | 101 (100 percent) | 101 (100 percent) | Table 1 |
| Unique place groups; average size | 70; 1.44 | 91; 1.11 | Table 1 |

Other targets from `papers/1.12.357.md §6`. The grid orientation test has chi-square values of 11.93 (df 7, N 97), 8.41 (df 7, N 106) and 6.05 (df 7, N 85) at 20, 35 and 50 cm, with p of 0.10, 0.3 and 0.53. The place-ensemble correlation with occupancy is r(1598) = 0.88, p < 0.001 (Fig 12). With peak-normalised rates r = 0.77; with mean-normalised rates r = 0.78. Pairwise correlations: grid cells at 20 cm, mean -0.0084 (Fig 6e); place cells, mean -0.13 (Fig 6f). One example grid score is 1.41 at 35 cm (Fig 5a). Grid spacing equals stripe spacing divided by cos 30 degrees (Fig 13 caption), which gives 23.1, 40.4 and 57.7 cm [inferred: 20, 35 and 50 divided by cos 30 degrees, which is 0.866, rounded to one decimal].

Development (Figs 13, 14): the grid score rises with experience in data and model; grid spacing does not change; place spatial information rises; grid spatial information stays lower and flat; place stability rises slightly. These are qualitative. No fit statistic is printed for any of them (`papers/1.12.357.md §6`).

The 2007 precursor's targets (`papers/1.12.310.md §6`): 10 of 25 granule cells with place fields at 40 and 50 cm (Sim 1); 25 of 25 at 44 and 52 cm (Sim 2); 21 of 25 prewired fields reproduced after learning (Sim 3). Spatial information per spike 4.04 (+/- 0.65) in run 1 of Sim 3. Field length 2.23 bins (11.15 cm) in the model against 2.8 bins (14.7 cm) in data; fields per cell 1.41 (+/- 0.64) against 1.79 (+/- 1.4) in data; information per spike 4.04 (+/- 0.55) against 2.36 (+/- 1.17). LCM arithmetic: 6 m for 40, 50, 60 cm; 21 m for 50, 60, 70 cm; 42 m for all four (exact).

The 2021 chapter's targets (`papers/1.12.368.md §6`). LCM: 6 m, 21 m, and 1.282 km for 41, 53, 59 cm, all checked by arithmetic. Simulated LCMs in the same inset: 2 m for 40 and 50 cm, 5.72 m for 44 and 52 cm. Hippocampal inactivation (Fig 16.38, read from the render): data gridness 1.12 before muscimol and 0.09 after; model with noise-free path integration gridness 1.41 (spatial) and 0.6 (dynamic); model with noisy path integration 0.05 and 0.047. The definition of gridness is not printed. Modules (Fig 16.35, text layer): gridness 1.07, 0.5 and 0.67 with spacings 23.58, 41 and 63.64 cm. Coactivation counts: 25 points times 2 inputs against 23 points times 3, giving 50 against 69 (`papers/1.12.368.md §6`). Grid spacing along the dorsoventral axis rises as response rate falls (Fig 16.26); qualitative.

The 2025 review and the 2019 architecture print no numerical target for these subsystems (`papers/1.12.405.md §6`; `papers/1.12.341.md §6`).

## 8. lamina status

No class in `src/main/java/com/hellblazer/lamina/cortical` implements stripe, grid, place, head-direction or path-integration cells, or a spiking hippocampal model. A case-insensitive search of that tree for grid cell, place cell, stripe, entorhinal, path integration, ring attractor, GridPlace and head direction returns no file. The round 1 search of docs/rdr returned nothing for these terms, and the same result is recorded in each extract's §11.

The kit terms that S12 would use are these.

| Kit term | Location | Matches | Departure or gap |
| --- | --- | --- | --- |
| `Kernels.shuntRate` | kernel/Kernels.java:29 | Eqs 5 and 11, with decay A, ceiling 1, floor 0, e 1, p and q as in section 4.1 | None in form. Constants absent. The shunting inhibitory gain is fixed at 1 (`papers/1.12.373.md §11`). |
| `InstarLaw` (K60) | pathway/InstarLaw.java:39 (class); javadoc lines 10 to 22 | Eqs 8 and 13 with d = h = 1 and the sum over other items of the lower slab | The javadoc's constant a = .001 belongs to KG14 eq 12. Eq 8 uses lambda_w = 0.01. The gate must be a Hill signal of exponent 1 or more (InstarLaw.java:79-80; applied at line 118 through `Kernels.hill`). Eqs 8 and 13 need a threshold-linear gate, which the class rejects (section 8.1). |
| `Signal.thresholdLinear` | kernel/Signal.java:29 | [x - gamma]+ with n = 0 | No 1/(1 - gamma) factor. `InstarLaw` rejects it as a gate (InstarLaw.java:79-80), so it cannot serve Eqs 8 and 13 (section 8.1). |
| `Rectified` | pathway/Rectified.java:5 | coef times [source - gamma]+ | A pathway term that feeds a shunt, not a learning gate. A coefficient of 1/(1 - Gamma) supplies Eq 7 for the output G_js and P_k. |
| `Kernels.habituativeRate` | kernel/Kernels.java:46 | The chapter's MTM with eps = eta, lambda = 0, mu = eta * gamma, s = f(V) | Does not match 1.12.373 Eq 2. Not needed for the recommended build. |
| `Habituated` | pathway/Habituated.java:12 | eps, lambda, mu, gate, source, signal | As above. |
| `Gated` | pathway/Gated.java:5 | A coefficient, a source and a gate index | Does not serve Eqs 8 and 13. Gated is `coef * source * Z` with Z a habituative transmitter; G_js is an output signal, not a transmitter. |
| `Modulatory` | pathway/Modulatory.java:12 | A coefficient and a source | Usable for the top-down place-to-grid term, which is not simulated in the 2012 model. |
| `OutstarLaw` | pathway/OutstarLaw.java | Not relevant to Eqs 1 to 13 | No S12 use in the recommended build. |

`InstarLaw` sums over every item of its lower slab once per step (InstarLaw.java:113-116). Eq 8 sums only over (d', p') at the same scale s, so each scale needs its own lower slab of stripe cells. Eq 13 sums over (j', s') across all scales, so one slab of grid cells serves it.

### 8.1 Gaps and the one exactness issue

Not built: a threshold-linear learning gate for Eqs 8 and 13; the stripe Gaussian of Eq 4; the ring attractor of Eqs 1 to 3 (the periodic reset and the head-direction cosine gain); the stripe population with 18 directions and five phases; the place and grid populations of Eqs 5 to 13 as a unit; the input generator for path integration from a trajectory; the grid-score, spatial-information and autocorrelation measures; the spiking dentate model of the 2007 precursor (conductances, dual exponential, quadratic integrate-and-fire, the spike-timing learning window).

Exactness. Eq 8 uses lambda_w G_js with G = [g - Gamma]+ / (1 - Gamma). If a threshold-linear gate existed, its 1/(1 - Gamma) could be folded into the rate as a = lambda_w / (1 - Gamma) = 0.0133 [inferred from the printed Eqs 7 and 8; not run]. No such gate exists in the kit. `InstarLaw` rejects a gate with exponent below 1 (InstarLaw.java:79-80). A Signal with n = 0 is threshold-linear or identity (kernel/Signal.java:5-6) and is applied by `Kernels.rectified`; every Hill path rejects n below 1, so `Kernels.hill` with n = 0, which returns u / (h2 + u), is not reachable from a Signal. The learning laws therefore have no linear or threshold-linear gate. A build needs one, and it must state the value of a it uses.

Engineered constants. None yet exist in S12.

## 9. Corrections and inconsistencies

Against the round 1 report:

1. Eq 4 of 1.12.357. Round 1 part 1 §3 transcribed the stripe tuning as exp(-min(omega, s - omega) / (2 sigma^2)). The rendered print is exp(-[min(omega, s - omega)]^2 / (2 sigma^2)), with the square on the min term (`papers/1.12.357.md §3`, Eq 4). Round 1 part 2 §7(b) left the square unresolved; it is resolved.
2. Grid orientation test. Round 1 part 2 §7(e) read the 20 cm p value as garbled. The rendered page 17 gives chi-square 11.93, p = 0.10 at 20 cm. The text's "significant results for all spatial scales" conflicts with the three p values, all above 0.05 (`papers/1.12.357.md §6, §9(a)`). The chi-square sample sizes match the novel-trajectory column of Table 1, while the text gives 96, 104 and 85 groups.
3. Place-ensemble significance. Round 1 part 2 §8 gives p = 0. The extract prints p < 0.001 (`papers/1.12.357.md §6`).
4. The 2007 Appendix. Round 1 part 1 §10 states the Appendix was not read. It was read whole (`papers/1.12.310.md §3, §4`).
5. Place cells of the 2007 model. Round 1 part 1 §2 says the place cells are in dentate gyrus and CA3 and learn from grid inputs. The simulated cells are dentate granule cells. CA3 convergence is described and not simulated (`papers/1.12.310.md §2`, §5, p. 5 l. 156 to 161).
6. 1.12.373. Round 1 labels it "Grossberg 2012" and says it was read by snippets only. It was read whole. It is Neural Networks 37:1 to 47, 2013; catalog year 2012 is the online date (`papers/1.12.373.md` header). Round 1 part 3 correction (i), that the S07 top-down match sits in the review's section 3, is not confirmed. The match passage is paper section 40.2, p. 22, in words, with no equation (`papers/1.12.373.md §10`, S12 answer).
7. 1.12.368. Round 1 says the chapter title is not in the indexed text and the chapter is read by snippets. The extract gives Conscious Mind, Resonant Brain (Oxford University Press, 2021), chapter 16, pp. 572 to 617, DOI 10.1093/oso/9780190070557.003.0016 (`papers/1.12.368.md` header). It was read whole, with pages 576, 580, 581, 583, 586, 592, 593 and 603 rendered.
8. 1.12.405 and 1.12.341. Round 1 part 3 §12 lists both tumblers as unresolved. They are the 2025 spiking review (Brain Sciences 15:870) and SOVEREIGN2 2019 (Front Comput Neurosci 13:36) respectively (`papers/1.12.405.md` and `papers/1.12.341.md` headers).

Within the papers and the code:

9. Place-cell area, unresolved across three papers. 1.12.357: CA3 in Figs 1 and 3 captions, CA1 in the Introduction (p. 5) (`papers/1.12.357.md §9(b)`). 1.12.368: Fig 16.10 labels the cells "dentate/CA3", while the text puts the top-down match at CA1 (`papers/1.12.368.md §9`). 1.12.341: CA3 in the Fig 14A caption, DG/CA3 and CA1 in Fig 14B labels (`papers/1.12.341.md §2`).
10. Head direction. Methods say cosine modulation of velocity; Eq 1 uses the true heading. The head-direction circuit is not simulated (`papers/1.12.357.md §9(c)`).
11. Eq 8 window of 1.12.310. The printed boundaries "s < t < s - 0.1 ms" and "s - 0.1 ms <= t < s - 25.1 ms" read as empty or reversed intervals. The offsets suggest plus signs (`papers/1.12.310.md §9`). The source of the window settles it: in Gorchetchnikov, Versace and Hasselmo 2005 (1.12.262) eq 14 with A = -10 per ms the intervals are s < t < s + 0.1 ms and the recovery runs to s + 25.1 ms, so 1.12.310's print carries A's sign into the boundaries and not into the slope [computed and inferred in `papers/1.12.262.md §10`]. The 2007 model is out of the recommended build.
12. Eq 3 of 1.12.310 uses d_z to the first power and l_z to the second. Cable theory gives d_z squared over l_z [inferred] (`papers/1.12.310.md §9`).
13. The printed 14.7 cm is in the Jung and McNaughton (1993) comparison row, p. 12, l. 443-444, which gives the data field length as 2.8 bins (14.7 cm). It is not a Sim 2 result. The extract's §9 attributes it to Sim 2 (`papers/1.12.310.md` table row and §9). 2.8 bins of 5 cm is 14.0 cm, so the row's bin and centimetre values disagree.
14. Mhatre year. 1.12.357 cites GRIDSmap as 2010 (Hippocampus). 1.12.368 cites it as 2012 at pp. 580 and 583 and gives the author order two ways. Not settled; the paper is not held.
15. Spectral spacing credit. 1.12.341 credits Fig 14B to Grossberg and Pilly (2014) in the text and Fig 14A to Pilly and Grossberg (2012) in the caption (`papers/1.12.341.md §9`).
16. Fig 14B bypass. 1.12.341 §9 states a direct EC to CA1 path bypassing grid cells; Fig 14B draws no separate arrow (`papers/1.12.341.md §9`).
17. Berke et al. 2008, the beta inverted U. 1.12.373 paper sec. 32 defines beta as 4 to 20 Hz and cites Berke 2008 with a reference title about 23 to 30 Hz oscillations in mouse hippocampus (`papers/1.12.373.md §9`). 1.12.405 says "rats" at line 603 and "a mouse" at line 615 (`papers/1.12.405.md §9`, item 1). The inverted U itself is qualitative in every paper that cites it (`papers/1.12.368.md §6`; `papers/1.12.373.md §6`).
18. The 2021 chapter's stripe set (9 directions, 4 phases, scales 20 and 35 cm) differs from the 2012 model's (18, five, 20, 35, 50). This is a different parameter set, not an error. The chapter does not say which set its grid results use.
19. Mechanism of the 2021 gate. The chapter's STM and MTM (Fig 16.25) contain a habituative gate that 1.12.357 removes. The chapter does not reconcile the two (section 4.4).
20. Buschman and Miller year. 1.12.405 gives 2009 at line 595 and cites reference 56 as Science 2007 (`papers/1.12.405.md §9`, item 3). The reference year is the one to trust, [inferred].
21. Code citation. `kg14/Kg14Gates.java:7` cites "Gorchetchnikov and Grossberg 2000, eq A5" for the habituative gate. The paper in the store is the 2007 Neural Networks article (1.12.310), and the 2000 article is not held. The citation in code is not checked against any paper (`papers/1.12.310.md §11`). A locator fix is needed.

## 10. Open items

1. Place-cell area: CA1 or CA3 or DG/CA3. Settling paper: Pilly and Grossberg 2013 (not held), or a direct reading of the 2012 Figs 1 and 3 captions against the Introduction. The three extracts disagree.
2. Habituative gate in the population dynamics: present in the 2021 chapter's spectral-spacing STM and MTM, absent in 1.12.357. Settling papers: Pilly and Grossberg 2013 (not held) and Grossberg and Pilly 2012 (not held). The extract gives no reason for the removal (`papers/1.12.357.md §8`).
3. The dorsoventral rate gradient. Only 1.12.368 prints it, with mu_m unmapped to the response rates and the habituation rate unprinted. Settling paper: Grossberg and Pilly 2012 (PLoS Comput Biol, not held), and the spectral-spacing paper (in press, not held).
4. Units and constants of 1.12.357: A, alpha, beta and lambda_w have no units. Settling source: the authors' code mirror (ModelDB 148035, cited in the cortical-stack README), not in T3 and not checked.
5. The gridness, spatial-information and autocorrelation definitions are in Sargolini 2006, Skaggs 1993 and 1996, and the Langston and Wills supplements. None is held. Settling by these papers; the Sargolini 2006 trajectory is also not in T3, so a 2-D build uses a synthetic walk [inferred].
6. The 2013 spiking model's changes: not held. The 2025 review states them in words only (`papers/1.12.405.md §10`).
7. Mhatre, Gorchetchnikov and Grossberg (GRIDSmap, Hippocampus, year disputed). Not held. Settling paper: the paper itself.
8. The chapter's data panels (Figs 16.11 to 16.14, 16.17 to 16.23, 16.26 to 16.37, 16.39 to 16.50) were not rendered. Any target that needs a panel value stays open until these are read. The 1.12.357 figures were read as captions only, beyond the printed numbers.
9. The grid orientation test. The text says "significant" and the p values say otherwise. The intended claim is not recoverable from the extract. Settling source: the published version, not checked.
10. The 2021 chapter's Fig 16.25 functions f and g and the constants A, B, C, gamma, eta_m, lambda and mu_m are unprinted.
11. Data mining with ART (2021): round 1 names it, the tumbler is unresolved, and no extract exists. Not in this subsystem's paper list. Settling by an extract.
12. The stack owner of medial-septum acetylcholine (1.12.368 pp. 604 to 606; 1.12.373 paper sec. 36 for nucleus basalis). Not assigned in the README table. Level 3 should decide.
13. The data sources for the rat measures (Hafting et al. 2005; Langston et al. 2010; Wills et al. 2010; Barry et al. 2007; Sargolini et al. 2006) are cited for their values. None is held, so their values are taken from the citing papers.
