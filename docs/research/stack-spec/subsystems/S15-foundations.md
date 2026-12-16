# S15 foundations: shunting, signal functions, learning laws, stability

Round 2 subsystem document. Built from the round 1 reader report (`spec-r1-S15-foundations-2026-12-15`, parts 1 and 2, collection art-architecture), the brief in T1 entry 61f90e93, and the paper extracts listed in section 2. Where an extract read the page whole, it outranks the round 1 report. Section 9 lists every round 1 claim that the extracts do not support.

Extracts are cited as `papers/<tumbler>.md §n` or by printed equation and page. Kit code is cited by path under `src/main/java/com/hellblazer/lamina/cortical/`.

## 1. Scope

S15 holds the shared mathematical parts that other subsystems compose: the shunting cell equation, the signal functions that map a cell's activity to its output, the instar and outstar learning laws, the habituative transmitter gate, and the stability results that say when these dynamics settle. It owns no circuit. Circuits in S01 to S14 call these terms.

Terms used below. A shunting cell has an activity bounded between an excitatory ceiling and an inhibitory floor: its excitatory input enters multiplied by the room left (B minus x), and its inhibition multiplied by (x plus floor). An instar is a learning law on the weights into a cell, gated by the source activity and driving each weight toward the input. An outstar is a learning law on the weights out of a cell, gated by the cell's activity and driving each weight toward a target. STM is short-term memory, the fast activity variables; LTM is long-term memory, the slow weight traces. A Hill signal is u^n/(h2 + u^n). A Liapunov function is a quantity that never increases along the trajectories, which shows that the dynamics settle.

S15 does not own the choice of parameters for any one circuit. Constants a circuit tunes (for example the KG14 calibration in S08 or S09) belong to that circuit's subsystem, and this document lists them only where they show a kit class departing from a printed form.

## 2. Model lineage

The table gives each paper that states a form S15 uses, with the tumbler, the equation numbers that carry the form, and whether the extract was read whole.

| Form | Paper (tumbler) | Equations | Read |
| --- | --- | --- | --- |
| Shunting cell, additive and shunting | Grossberg 1988, Neural Networks 1:17 to 61 (1.12.367) | Eqs 9, 44, 92, 93, 107, 108; additive Eq 7 | whole |
| Shunting cell, sign and floor | Grossberg 2013, Neural Networks 37:1 to 47 (1.12.373) | Eq 1 | whole |
| Shunting cell, sign and floor | Grossberg 2021 review, J Integr Neurosci (1.12.351) | Eq (1) | grep and targeted read |
| Shunting cell, feedforward | Grossberg 1976 Part I (1.12.278) | Eqs 7, 11, 12 | whole |
| Shunting cell with inhibitory floor C | Grossberg 1976 Part II (1.12.286) | Eq (1), p.189 | whole |
| Shunting cell, masking field | Cohen and Grossberg 1987, Applied Optics 26:1866 (1.12.322) | Eq (1), p.1867 | whole |
| Shunting cell, cARTWORD | Grossberg and Kazerounian 2011, JASA 130:440 (1.12.302) | Eq 3, p.452 | whole |
| Shunting cell, LAMINART | Raizada and Grossberg 2001 (1.12.354) | Eqs 14, 15, 17, 18 | whole |
| Shunting cell, ART 1 | Carpenter and Grossberg 1987, ART 1 (1.89.21) | Eqs (7), (8) | whole |
| Shunting cell, ART 2 | Carpenter and Grossberg 1987, ART 2 (1.89.25) | Eq (1) | whole |
| Instar, competitive | ART 1 (1.89.21) | Eq (22), with L > 1 | whole |
| Instar, competitive (KG14) | Kazerounian and Grossberg 2014 (1.12.330) | Eq 12, p.12 | whole |
| Instar, ART 2 form | ART 2 (1.89.25) | Eq (17) | whole |
| Instar, distributed (dART) | Carpenter 1997, Neural Networks 10:1473 (1.89.23) | Eqs 48, 49 | whole |
| Instar, 1976 | Grossberg 1976 Part I (1.12.278) | Eq 6, p.125 | whole |
| Outstar, 1976 | Grossberg 1976 Part II (1.12.286) | Eq (11), p.190 | whole |
| Outstar, ART 2 | ART 2 (1.89.25) | Eq (16) | whole |
| Outstar with separate decay (DIRECT) | Bullock, Grossberg and Guenther 1992 TR (1.89.2) | Eqs 14, 21 | whole |
| Outstar, dART | dART (1.89.23) | Eq 36 | whole |
| Outstar, LIST PARSE | Grossberg and Pearson 2008 (1.12.398) | Eq 8, p.98 | targeted read |
| Habituative gate, KG14 | Kazerounian and Grossberg 2014 (1.12.330) | Eq 7, p.10 | whole |
| Habituative gate, ARTWORD | Grossberg and Myers 2000 (1.12.389) | A4, A5, p.60 | whole |
| Habituative gate, ARTPHONE | Grossberg, Boardman and Cohen 1997 (1.12.311) | Eqs 4 to 6 | whole |
| Habituative gate, cARTWORD | Grossberg and Kazerounian 2011 (1.12.302) | Eq 7, pp.452 to 453 | whole |
| Habituative gate, 2013 review | Grossberg 2013 (1.12.373) | Eq 2, p.3 | whole |
| Habituative transmitter, ART 3 | Carpenter and Grossberg 1990 (1.89.22) | Eqs 1, 2, 9, 10, 38, 39 | whole |
| Threshold-linear output, grid cells | Pilly and Grossberg 2012 (1.12.357) | Eq 7 | whole |
| Stability, Cohen-Grossberg | Grossberg 1988 (1.12.367) | Eqs 13 to 18 | whole |
| Stability, Cohen-Grossberg source | Cohen and Grossberg 1983, IEEE SMC 13:815-826 (1.12.272) | Eq (1) p.815; eq (21) p.818; Theorem 1 p.820; eqs (28) to (32) p.819 | whole |
| Shunting cell, recurrent; signal-function table | Grossberg 1978, Communication, memory, and development (1.12.326) | Eqs 3, 5; Table I p.193; eq 19 | whole |
| Shunting cell with floor; gated instar; transmitter gate | Grossberg 1980, How does a brain build a cognitive code? (1.12.380) | A10 to A18; A2; A25 | whole |
| Stability, ART 1 | ART 1 (1.89.21) | Theorem 5, eq (101), p.95 | whole |

The Cohen and Grossberg 1983 paper, which is the source the round 1 report names for the Liapunov function, is held and extracted as 1.12.272 (section 4.9).

## 3. Circuit

S15 has no circuit. Its terms are used as follows in lamina, listed by the kit class that carries each term.

| Term | Kit class (file) | Used by |
| --- | --- | --- |
| Shunt, excitatory (B minus x) and inhibitory (x plus floor) | `Kernels.shuntRate` (kernel/Kernels.java:29), `Shunt` record (layer/Shunt.java) | Layer4, Layer6, Layer23, EquilibriumLayer, every shunt circuit |
| Shunt equilibrium | `Kernels.shuntEquilibrium` (Kernels.java:38) | Tests, equilibrium layers |
| Threshold-linear signal | `Signal.thresholdLinear` (kernel/Signal.java), `Kernels.rectified` (Kernels.java:60) | Kg14Circuit, ListParse, cARTWORD |
| Hill signal | `Signal.hill`, `Kernels.hill` (Kernels.java:66) | Kg14 f and g, LIST PARSE f1 and f2, LAMINART |
| Instar | `InstarLaw` (pathway/InstarLaw.java) | Kg14 chunk weights (Kg14Circuit.java:231), LIST PARSE chunk weights (ListParseKitCircuit.java:172) |
| Outstar | `OutstarLaw` (pathway/OutstarLaw.java) | LIST PARSE top-down (ListParseKitCircuit.java:175) |
| Habituative gate | `Habituated` (pathway/Habituated.java), `GateSet` (pathway/GateSet.java:35 to 43), `Kernels.habituativeRate` (Kernels.java:46) | Kg14, cARTWORD, ListParse rank |

The signal and learning-law classes are pure functions over floats or are records that the circuit classes read. The solver loop is in the circuit classes and in `CorticalModule`; S15 does not describe it.

## 4. Equations of record

Each stage lists the printed form first, then the kit form. A lineage table is given where two papers print different forms. The recommended form is marked [inferred] when it is a choice among printed forms, not a printed equation.

### 4.1 Shunting cell

Recommended form: Grossberg 1988 Eq 9 (1.12.367, p.24) [excerpt], with the notation of cARTWORD Eq 3 (1.12.302, p.452) for the two-sided case:

    dx/dt = -A x + (B - x) P - (x + C) Q

where P is the excitatory drive and Q the inhibitory drive. The excitatory bracket has no coefficient on x beyond the one shown. The inhibitory bracket has coefficient 1 on x in Grossberg 1976 Part II Eq (1), Grossberg 1988 Eqs 9 and 44, and cARTWORD Eq 3; in Grossberg 2013 Eq 1 it has the form (E + F x), where F is a free coefficient.

Lineage of the shunt, by printed form:

| Paper (tumbler) | Excitatory term | Inhibitory term | Inhibitory coefficient on x | Floor |
| --- | --- | --- | --- | --- |
| Grossberg 1976 Part I (1.12.278) | additive, stage C, p.128 | additive | none | none |
| Grossberg 1976 Part II (1.12.286), Eq (1), p.189 | (B - x) | (x + C) | 1 | C > 0 |
| Grossberg 1988 (1.12.367), Eq 9 p.24 | (B - x) | (x + D) | 1 | D |
| Grossberg 1988 (1.12.367), Eq 44 p.27 | (B - x) | (x + C_i) | 1 | C_i |
| Grossberg 1988 (1.12.367), Eq 92 p.34 | (B - x) | x sum I_k, no floor | 1 | none |
| Grossberg 2013 (1.12.373), Eq 1 p.3 | (B - C x) | (E + F x) | F, free | E, free |
| ART 2 (1.89.25), Eq (1) | e dV/dt = -A V + (1 - B V) J+ - (C + D V) J- | (C + D V) | D, free; B also free in the excitatory term | C |
| cARTWORD (1.12.302), Eq 3 p.452 | (B - x) | (x + C) | 1 | C, C^L = 0 or 1 |
| Raizada and Grossberg (1.12.354), Eq 14 p.23 | (1 - x)(alpha C + phi F + ...), so the excitatory drive is shunted | none | none | none |
| Cohen and Grossberg 1987 (1.12.322), Eq (1) p.1867 | (B - x) factor, per the extract's table (line 80) | (x + C) factor, with the off-surround normalised | 1 on x, per the printed factor | C is the capacitance in A1 and the inhibitory floor in Eq (1) (1.12.322 §9 item 6) |

The kit form is Kernels.java:29:

    shuntRate(x, decay, ceiling, floor, e, p, q) = -decay*x + (ceiling - e*x)*p - (x + floor)*q

so the kit inhibitory coefficient on x is fixed at 1 and the excitatory coefficient on x is e in {0, 1}. Kit `Shunt` enforces e in {0, 1}. The kit form is the cARTWORD Eq 3 family with a free floor and a switch on the excitatory x term. It matches Grossberg 1988 Eq 9 when e = 1 and D = floor, and matches cARTWORD Eq 3 when e = 1 and C = floor. It does not match ART 2 Eq (1), which has a free D on the inhibitory x term and a free B on the excitatory one; the kit hardcodes D = 1, which is recorded in section 8. A printed D above 0 is not a kit gap: it folds by Rule F3 below.

The e = 0 case is additive only when the inhibitory drive is empty. With e = 0 and Q = 0 the kit gives -A x + B P, the form of Grossberg 1988 Eq 19 as the LIST PARSE rank circuit uses it for its eq A1 (ListParseRankCircuit.java:35). With Q nonzero the term (x + floor) Q stays multiplicative in x, so the e flag alone does not give the additive network of Grossberg 1988 Eq 7 (1.12.367, p.23), whose inhibition is f_j(x_j) B z+ - g_j C z-. The round 1 claim that the e flag reproduces the additive case (G88 eqs 19 to 24) is therefore only partly supported. Section 9 gives this as a correction. Rule F1 below builds an additive inhibitory term on a `Layer23` or `EquilibriumLayer` population.

Three folding rules write a printed law on the kit form without a kit change (RDR-105). Each states the population it needs.

Rule F1, additive inhibition. In a `Layer23` or `EquilibriumLayer` population with e = 1, ceiling B, floor C and B + C > 0, a printed term -k T, where T does not read the cell's own value, enters the drive set with coefficient -k/(B + C) and the inhibition set with +k/(B + C), on the same source term T. The x terms of the two cancel, so the folded cell has the printed rate in the reals; in float the two kit terms are summed separately and the rate differs by rounding, so a fidelity test compares with the analytical equilibrium at a stated tolerance. In `src/main` each of the two kit terms is on its own line with its own provenance tag. A `Layer4` or `Layer6` population has no arbitrary inhibitory term, so F1 is not available there. A printed -k T on a population with e = 0 needs no fold: it is a drive term of coefficient -k/B in every role kernel. `Layer4` and `Layer6` take inhibition only as a uniform off-surround over their own population (`pathway/OffSurround.java:4-6`), so a spatially weighted inhibitory pool needs `Layer23` or `EquilibriumLayer` whatever its d. The census of the S02 and S04 layer 4 and layer 6 laws (lamina-vk5.8) found no law that needs the case F1 and F3 leave open.

Rule F2, a second floor. A pool with gain k and floor C_k, in a population whose own floor is C, is -k (x + C) Q - k (C_k - C) Q. The first part is an ordinary shunted term and the second is additive and goes through F1, so F2 holds only where F1 does. 1.12.382 eq A10 is the worked case: -10 (h + 0.1) K = -10 h K - K.

Rule F3, an inhibitory x coefficient d above 0. A printed -(d x + C) Q is -(x + C/d)(d Q). Every inhibitory coefficient of the population is multiplied by d and the population's floor is C/d. It holds in every role kernel, through the inhibitory term set or `OffSurround.coef`, provided every inhibitory pool of the population shares the floor C/d. Pools with different floors go through F2, which needs `Layer23` or `EquilibriumLayer`. Pools with different coefficients d_k are pools of gain d_k and floor C_k/d_k and go through F2 the same way. `RateCheck`'s 1.5 per-step bound assumes a floor of at most 1 (`RateCheck.java:13-15`), so a law with C/d above 1 states its step size against that bound. KG14 eq 6 is built this way: `Kg14Circuit.java:220-223` sets the floor to F and scales the inhibitory `Linear` coefficients by E. Rule F3 does not close d = 0, which is the additive case and needs F1.

Shunt equilibrium, printed in Grossberg 1988 as the relative activity theta_i B I / (A + I) (Eq 93, p.34) and as the total activity B I/(A + I) (Eq 96, p.34) [excerpt]. Kit `shuntEquilibrium` (Kernels.java:38) gives (ceiling P - floor Q)/(decay + e P + Q). With P = I and Q = 0 it gives B I/(A + I), the total activity of Eq 96. Eq 93 needs P = I_i and Q = I - I_i, the inhibitory drive being the other inputs.

Two-sided note: the kit's `ceiling - e*x` is the excitatory shunt. The e = 1 case with Q = 0 is the layer 6 equilibrium of Raizada and Grossberg 2001: Eq 15 (p.23) prints x = E/(1 + E), and LaminartCircuit.java:276 builds layer 6 as Shunt(1, 1, 0, 1), which is e = 1. The e = 0 sites are LaminartCircuit.java:264 (Raizada and Grossberg eq 19) and :273 (eq 21), and Kg14Circuit.java:188 and :194 (KG14 eqs 2 and 3 as wired).

### 4.2 Signal functions

Three forms are used in the held papers.

Threshold-linear. Grossberg 1976 Part I Eq 11 (1.12.278) gives K_ij = additive threshold-linear, and Eq 12 gives S* = K - alpha[K - beta]+ [excerpt]. The kit form is `Kernels.rectified(w, gamma, lo)` (Kernels.java:60), which returns [w - gamma]+ with a floor lo.

Threshold-linear with output threshold and divisor. Pilly and Grossberg 2012 Eq 7 (1.12.357, page not given in the extract) prints

    Theta_fb(x, Gamma) = [x - Gamma]+ / (1 - Gamma)

with Gamma = 0.25 in the Simulation Settings [excerpt]. The divisor 1/(1 - Gamma) is the form the brief names. Signal.java has no divisor: `Signal.thresholdLinear(gamma)` is (gamma, 0, 0, true) and gives [x - Gamma]+ only. The divisor would have to be carried by a coefficient on the term, which `Rectified` allows (`coef * [source - gamma]+`, pathway/Rectified.java) but no circuit that is held uses. Whether any circuit in lamina sets that coefficient is not checked here [inferred from the class fields].

Hill. Kernels.java:66 gives hill(u, n, h2) = u^n/(h2 + u^n). The printed forms in use are:

| Paper (tumbler) | Printed form | Kit call | Match |
| --- | --- | --- | --- |
| Kazerounian and Grossberg 2014 (1.12.330), Eq 9 p.11 | f = w^2/(w^2 + 0.75^2) | Kg14Circuit.java:208 `Signal.hill(0, SIGNAL_EXPONENT, F0^2, true)` | Form match; F0 value is a kit constant and the print value is 0.75 |
| Kazerounian and Grossberg 2014, Eq 10 p.11 | g = w^2/(w^2 + 1) | Kg14Circuit.java:209 with G0 | Form match; kit G0 = 1.0 [excerpt, Kg14Params not read this pass] |
| cARTWORD (1.12.302), Eq 12 | f2 = w^2/(1 + w^2) | `Signal.hill` in cartword | Form match |
| cARTWORD (1.12.302), Eq 20 | g = w^2/(0.2^2 + w^2) | cartword gate | Form match |
| Cohen and Grossberg 1987 (1.12.322), Eqs (A22), (A23) p.1889 | Hill exponent 2 with f0, g0 | `Kg14Params` | Form match only: the 1987 values f0 = 1 and g0 = 16 enter as squared half-saturations, so the g half-maximum is 4 [excerpt] |
| Grossberg and Myers 2000 (1.12.389), A3 p.59 | f = x^2/(0.75^2 + x^2), g = x^2/(0.15^2 + x^2) | none | No ARTWORD class; kit g half-max is 1.0, not 0.15 |
| Grossberg and Pearson 2008 (1.12.398), Eq 7 p.97 | f2(Z) = Z^3/((0.00001)^3 + Z^3) | ListParseKitCircuit.java:171 `Signal.hill(0, 3, f2Cube, true)` | Form match, exponent 3 |
| Raizada and Grossberg 2001 (1.12.354), Eq 16 | Hill sigmoid | LaminartCircuit.java:206, NEXP | Form match |

The `Signal` record fields are gamma, n, h2 and rectify (Signal.java). `Hill` (pathway/Hill.java) requires n >= 1. `GateSet` refuses a Hill signal on a gate (GateSet.java, n != 0 throws). A Hill exponent of 0 gives the identity, which the kit uses for linear inputs.

### 4.3 Instar law

The printed forms differ in structure. Form is given per paper.

Lineage table:

| Paper (tumbler) | Equation | Printed form | Competition term | Gate |
| --- | --- | --- | --- | --- |
| Grossberg 1976 Part I (1.12.278), Eq 6 p.125 | dz_ij/dt = (-z_ij + Theta_i) x_2j | gated decay toward Theta_i | none | x_2j, linear |
| ART 1 (1.89.21), Eq (22) p.75 | dz_ij/dt = K f(x_j)[(1 - z_ij) L h(x_i) - z_ij sum_{k != i} h(x_k)] | gated, competitive; L > 1 (Table 1 p.89) | sum over k != i | f(x_j) |
| ART 2 (1.89.25), Eq (17) | dz_ij/dt = g(y_j)[p_i - z_ij] | gated decay toward p_i | none | g(y_j), binary |
| Kazerounian and Grossberg 2014 (1.12.330), Eq 12 p.12 | dW/dt = alpha f(c_j)[(1 - W) x_i - W sum_{k != i} x_k] | competitive, with d = h = 1 implicit | sum over k != i | f(c_j), Hill |
| Grossberg and Kazerounian 2011 (1.12.302), Eq 16 family | learning not simulated (W fixed) | none in the held text | n/a | n/a |
| dART, Carpenter 1997 (1.89.23), Eq 48 p.1482 | d tau_ij/dt = [[y_j - tau_ij]+ - I_i]+ | threshold law | none stated | [y_j - tau]+ |
| dART, Carpenter 1997 (1.89.23), Eq 49 | eta = 0+ initial value | n/a | n/a | n/a |

Kit form: `InstarLaw` (pathway/InstarLaw.java, record K60) implements

    dW_ij = dt * a * g(C_j) * [d x_i (1 - W_ij) - h W_ij (total - x_i)]

with g = Hill(rectified(C_j, gamma, lowerBound), n >= 1, h2). Parameter sets named in its javadoc: eq 12 with a = 0.001, d = h = 1; eq 6 with a = d = 1, h = 2. A Kahan compensated accumulation mode is available (Precision.COMPENSATED) beside PLAIN_FP32.

Matches, stated per law the brief names:

- Against Grossberg 1976 Part I Eq 6: no exact match. The 1976 form is a gated decay toward a target with no (1 - W) factor and no competition. The kit form is the KG14 Eq 12 family, not the 1976 form.
- Against ART 1 Eq (22), L > 1: form match with L = d/h [inferred], because matching the excitatory term d x_i (1 - W) to L h(x_i)(1 - z) gives L = d/h and the competitive term h W(total - x_i) gives h(x_k) with coefficient 1. The KG14 parameter set (d = h = 1) gives L = 1, and the G08 set (d = 1, h = 2) gives L = 1/2. Both violate ART 1 L > 1. The full mapping also needs ART 1's K to equal the kit's a times h, and ART 1's h to be binary; the kit's competitive term takes x_k itself, so the match is in form only. The kit therefore carries no parameter set that satisfies the ART 1 constraint; this is section 10, item 2.
- Against ART 2 Eq (17): not the same law. ART 2 Eq (17) has no competition term and a binary gate. The kit form is not ART 2 Eq (17).
- Against KG14 Eq 12: exact in form. The kit has the 1 - W factor on d x_i and the competition on h W (total - x_i). The kit's `total` is the sum over k of x_k including i, so total - x_i is the sum over k != i, which matches KG14 Eq 12 [excerpt].
- Against dART Eq 48: not the same law; dART is a threshold law with a new term type that the kit does not have.

Citation problem: InstarLaw.java cites KG14 Eq 12 at "p. 11"; the print is on p.12 (section 8 and section 9).

### 4.4 Outstar law

Lineage table:

| Paper (tumbler) | Equation | Printed form | Gate |
| --- | --- | --- | --- |
| Grossberg 1976 Part II (1.12.286), Eq (11) second use, p.190 | dy_ji/dt = {-y_ji + [x_1i]+} x_2j | gated decay toward [x_1i]+ | x_2j, linear |
| ART 2 (1.89.25), Eq (16) | dz_ji/dt = g(y_j)[p_i - z_ji] | gated decay toward p_i | g(y_j), binary |
| DIRECT (1.89.2), Eq (14) p.33 | dz_ki/dt = gamma c_k(-delta z_ki + r_i), gamma = 1, delta = 0.2 | gated decay with separate delta | c_k |
| DIRECT (1.89.2), Eq (21) p.36 | dZ_ki/dt = eta j_k(-kappa Z_ki + m_i), eta = 1, kappa = 0.2 | gated decay with separate kappa | j_k |
| dART (1.89.23), Eq 36 p.1481 | d tau_ji/dt = [y_j - tau_ji]+ (sigma_i(y) - x_i) | threshold law | none stated |
| LIST PARSE (1.12.398), Eq 8 p.98 | dM_ji/dt = a2 f2(C_j)[Y_i - M_ji], a2 = 1, M(0) = 0.001 | gated decay toward Y_i | f2(C_j), Hill |
| Grossberg 2013 (1.12.373), Eq 3 p.3 | dz_ij/dt = M f_i(x_i)[h_j(x_j) - z_ij] | gated decay toward h_j | f_i(x_i), source-side |
| nSTART | not located in any held extract | n/a | n/a |

Kit form: `OutstarLaw` (pathway/OutstarLaw.java, record K60) implements

    dM_ji = dt * a2 * g(C_j) * (Y_i - M_ji)

with g = Hill(rectified(C_j, gamma, lowerBound), n >= 1, h2). The javadoc cites Grossberg and Pearson 2008 Eq 8 (1.12.398, p.98), the LIST PARSE top-down outstar, and sets a2 = 1 (RDR-099 OR-5).

Matches:

- Against 1976 Part II Eq (11): form match at a binary-free gate. The 1976 gate is linear in x_2j; the kit gate is a Hill of the rectified source, so the kit is a form match with a different gate.
- Against ART 2 Eq (16): form match, with the kit's Hill gate in place of ART 2's binary g(y_j) (ART 2 uses g = d for the winner, Eq (14)).
- Against DIRECT Eqs 14 and 21: the kit has no separate decay constant, but DIRECT's forms are the kit form after rescaling. Eq 14 is gamma c (-delta z + r) = (gamma delta) c (-z + r/delta), so a2 = gamma delta and Y = r/delta; with gamma = 1 and delta = 0.2 that is a2 = 0.2 and Y = 5 r. Eq 21 gives a2 = eta kappa and Y = m/kappa in the same way [inferred from the printed forms].
- Against nSTART: no equations held, so no match can be stated. Section 10, item 1.
- Against dART Eq 36: not the same law; threshold law, new term type.

### 4.5 Habituative transmitter gate

Recommended form: Kazerounian and Grossberg 2014 Eq 7 (1.12.330, p.10), rendered from the page [excerpt]:

    dZ/dt = eps (1 - Z) - Z (lambda x + mu x^2)

with eps = 0.01, lambda = 0.1, mu = 3. The kit form is Kernels.java:46:

    habituativeRate(z, s, eps, lambda, mu) = eps (1 - z) - z (lambda s + mu s^2)

and `GateSet` (pathway/GateSet.java:35 to 43) applies it as next[k] = z + dt * habituativeRate(z, s, ...), with s = rectified(source, gamma, lo). The kit form matches the KG14 print term for term.

Lineage table:

| Paper (tumbler) | Equation | Printed form | Constants printed |
| --- | --- | --- | --- |
| KG14 (1.12.330), Eq 7 p.10 | dZ/dt = eps(1 - Z) - Z(lambda x + mu x^2) | matches kit | eps 0.01, lambda 0.1, mu 3 |
| ARTWORD (1.12.389), A4, A5 p.60 | dz/dt = (1 - z) eps - z[lambda w+ + mu (w+)^2], w+ = max(w - 0.12, 0) | matches kit, with the threshold 0.12 | lambda 0.10, mu 3.0, eps 0.01 (Sec 6) or 0.05 (Sec 7) |
| ARTPHONE (1.12.311), Eqs 4 to 6 | dz_jw/dt = zeta(1 - z) - h(w_j+) z; h(x) = lambda x + mu x^2 (Eq 6, p.491) | matches kit term for term | zeta, lambda, mu printed in section 4 of the extract |
| cARTWORD (1.12.302), Eq 7 pp.452 to 453 | dZ/dt = eps(1 - Z) - Z{lambda[Y - gamma_Y]+ + mu([Y - gamma_Y]+)^2} | matches kit with the gate threshold gamma | eps 0.01, lambda 0.1, mu 3 (text p.452) |
| Grossberg 2013 (1.12.373), Eq 2 p.3 | dy_i/dt = H(K - y_i) - L f_k(x_k) y_k | matches with z = y/K, eps = H, mu = 0, lambda s = L f(x) [inferred from the change of variable]; no lambda or mu printed | K, H, L not printed |
| Grossberg 1976 and ART 1 | none; ART 1 uses mass-action decay Eq (36) | n/a | n/a |
| ART 3 (1.89.22), Eqs 1, 2 | transmitter pool with release and inactivation | differs: two pools, a ceiling | p5 = 0.1, p6 = 1.0 (Eq 38) |

Matches:

- Against `Habituated` (pathway/Habituated.java, record Habituated(eps, lambda, mu, gate, source, signal)): the record holds the printed constants and the gate index; the update is in GateSet.
- Against `Kernels.habituativeRate`: exact in form with KG14 Eq 7, ARTWORD A4 and A5, ARTPHONE Eqs 4 to 6, and cARTWORD Eq 7.
- Against the 2013 review's Eq 2: a match under the change of variable z = y/K. Then dz/dt = H(1 - z) - L f(x) z, which is habituativeRate with eps = H, mu = 0 and lambda s = L f(x) [inferred]. The round 1 report's "simpler" form is this one with mu = 0.
- Contradiction (a) in round 1 (kit z(lambda s + mu s^2) against constant lambda in KG14 Eq 7 and the 2014 paper) is closed by KG14 Eq 7 as printed on p.10: the lambda and mu term is multiplied by Z and depends on the source. The round 1 claim that the print has constant lambda is wrong (section 9).

### 4.6 Shunt and signal forms that gate learning

Gated learning appears in three forms in the held papers. Gated shunted learning in Grossberg 1976 Part II (dy/dt with a gate on the source) and in Cohen and Grossberg 1987 (Eq (2), p.1867: dz/dt = eps f(x)(-z + L I)). Kit classes do not implement the Cohen and Grossberg 1987 form; `InstarLaw` and `OutstarLaw` are the nearest and are not a match [inferred].

### 4.7 Cohen-Grossberg form

Grossberg 1988 Eq 13 (1.12.367) prints the Cohen-Grossberg system:

    d/dt x_i = a_i(x_i) [ b_i(x_i) - sum_j c_ij d_j(x_j) ]

with the Liapunov function V of Eq 14, the symmetry and positivity conditions of Eqs 15 and 16, the monotonicity condition of Eq 17, and dV/dt <= 0 in Eq 18 [excerpt]. Eq 22 uses an undefined T_ij [excerpt]; the reader should not use Eq 22 without checking.

Kit: no Cohen-Grossberg class exists. A grep of the cortical package for Liapunov, Lyapunov and cohen returns only a comment in MatchReset.java:37 that cites a 1997 Boardman et al. paper. The shunting cell in section 4.1 is a special case of the system under the change of variables of Cohen and Grossberg 1983 eqs (28) to (32) (x_i = y_i + C_i, a_i(x_i) = x_i), when its excitatory drive is the cell's own input and feedback and its inhibitory drive is a fixed input plus a symmetric, nonnegative sum of nondecreasing signals; a drive that sums other cells in the same layer is the eq (84) case, for which no Liapunov function is known (1.12.272 §11) [inferred].

### 4.8 ART 1 Theorem 5

ART 1 (1.89.21) Theorem 5 is at eq (101), p.95 [excerpt]. It states finite-trial convergence and the Subset Recoding Property. It is not a Liapunov function, and it is not a stability result in the Cohen-Grossberg sense. Corollary 1 (p.95) states the stability-plasticity result. The round 1 report's description of Theorem 5 as a Liapunov result is wrong (section 9).

### 4.9 Cohen-Grossberg 1983 source

The 1983 Cohen and Grossberg paper is held and extracted (1.12.272; IEEE Transactions on Systems, Man, and Cybernetics 13(5):815-826). Eq (1) on p.815 is the system, with C = ||c_ik|| symmetric. Eq (21) on p.818 is the Liapunov function the round 1 report cites, V(x) = -sum_i int_0^{x_i} b_i(xi) d_i'(xi) dxi + 1/2 sum_{j,k} c_jk d_j(x_j) d_k(x_k), and eq (22) is its derivative; the form agrees with 1.12.367 eq 13. Theorem 1 (p.820) needs: C symmetric with c_ij >= 0; a_i continuous and positive for xi > 0, b_i continuous for xi > 0; d_i >= 0, differentiable and nondecreasing; the boundedness condition (33); and positivity by (34), or (35) with (36). Corollary 1 (p.820) gives convergence to equilibria when every d_i is strictly increasing; with a threshold in d_i (eq 48) the conclusion holds for almost every parameter set (Corollary 3, p.822). Eqs (28) to (32) (p.819) print the change of variables that puts the shunting network (27) in the form (1): x_i = y_i + C_i, a_i(x_i) = x_i, c_ik = F_ik, d_k(x_k) = g_k(x_k - C_k), and b_i as printed.

Reach over lamina [inferred from the code; `papers/1.12.272.md` §11]. No class is written as a Cohen-Grossberg system, but three fields meet the hypotheses when everything outside them is frozen. KG14 STORE 2 eq 2 with an item on is the system with c = 1 and d(x) = x, so Corollary 1 applies within each presentation interval. The KG14 chunk field (eq 6) and the LIST PARSE chunk field (eq 5) are the system when the item activities, habituative gates, weights W, reset gates R_J, chunk gates and the `ResonantList` loop are frozen: the pool weight 1 + abs(K cap J) is symmetric, abs(K) goes into d_K and 1/N_J into a_J, and (34) holds because A F > 0. Their d_K has a threshold, so the result is Corollary 3, almost every parameter set. LIST PARSE layers 4 and 6 are the slow-interneuron case (eqs 12 to 14). LAMINART layer 2/3 is outside the theorem: its horizontal H spreads excitation between cells (the eq (84) case) and its T+ matrix is not symmetric. No lamina test checks dV/dt <= 0.

## 5. Parameters

### 5.1 Printed constants

| Constant | Printed value | Form it belongs to | Locator |
| --- | --- | --- | --- |
| A (shunt decay), cARTWORD | 0.1 | Shunt, Eq 3 | 1.12.302 p.452 |
| B (shunt ceiling), cARTWORD | 1 | Shunt, Eq 3 | 1.12.302 p.452 |
| C^L (inhibitory floor), cARTWORD | 0 or 1 | Shunt, Eq 3 | 1.12.302 p.452 |
| f1 Hill constant, cARTWORD | 0.01^2 | Signal, Eq 5 | 1.12.302 p.452 |
| eps, cARTWORD | 0.01 | Habituative gate, Eq 7 | 1.12.302 p.452 |
| lambda, cARTWORD | 0.1 | Habituative gate, Eq 7 | 1.12.302 p.452 |
| mu, cARTWORD | 3 | Habituative gate, Eq 7 | 1.12.302 p.452 |
| g Hill constant, cARTWORD | 0.2^2 | Signal, Eq 20 | 1.12.302 |
| Time constant, cARTWORD list chunk | 0.5 | Eq 17 | 1.12.302 |
| A, KG14 | 0.5 | Shunt, Eq 6 | 1.12.330 p.10 |
| B, KG14 | 3 | Shunt, Eq 6 | 1.12.330 p.10 |
| D, KG14 | 30 | Shunt, Eq 6 | 1.12.330 p.11 |
| Layer 2 rate, KG14 | 5 | Eq 3 | 1.12.330 p.10 |
| f0, KG14 | 0.75 | Signal, Eq 9 | 1.12.330 p.11 |
| g constant, KG14 | 1 | Signal, Eq 10 | 1.12.330 p.11 |
| Reset threshold, KG14 | 0.2 | Eq 11 | 1.12.330 p.12 |
| alpha, KG14 learning rate | 0.001 | Eq 12 | 1.12.330 p.15, §7.2 (not beside Eq 12) |
| eps, KG14 | 0.01 | Habituative gate, Eq 7 | 1.12.330 p.10 |
| lambda, KG14 | 0.1 | Habituative gate, Eq 7 | 1.12.330 p.10 |
| mu, KG14 | 3 | Habituative gate, Eq 7 | 1.12.330 p.10 |
| eps, ARTWORD | 0.01 (Sec 6) or 0.05 (Sec 7) | Habituative gate, A4 | 1.12.389 p.60 |
| lambda, ARTWORD | 0.10 | Habituative gate, A4 | 1.12.389 p.60 |
| mu, ARTWORD | 3.0 | Habituative gate, A4 | 1.12.389 p.60 |
| Threshold w, ARTWORD | 0.12 | Habituative gate, A5 | 1.12.389 p.60 |
| f threshold, ARTWORD | 0.75 | Signal, A3 | 1.12.389 p.59 |
| g threshold, ARTWORD | 0.15 | Signal, A3 | 1.12.389 p.59 |
| a1, a2, s0 | 1.9, 1.25, 256 ms | Gain estimator, Eqs 9 to 11 | 1.12.311 |
| psi, ARTPHONE arousal | 20 | Eq 13 | 1.12.311, Fig 18 |
| rho, ARTPHONE | 0.9 | Eq 13 | 1.12.311, Fig 18 |
| Output threshold Gamma, grid | 0.25 | Eq 7 | 1.12.357, Simulation Settings |
| sigma, grid Gaussian | 0.07 s | Eq 4 | 1.12.357 |
| p, masking field | 1/(10 sqrt 3) | Eq 3 | 1.12.322 |
| f0, g0, 1987 masking | 1, 16 | Signal, A22 and A23 | 1.12.322 p.1889 |
| Learning rate, instar, DIRECT | gamma = 1, delta = 0.2 | Outstar, Eq 14 | 1.89.2 p.33 |
| Learning rate, DIRECT outstar 2 | eta = 1, kappa = 0.2 | Outstar, Eq 21 | 1.89.2 p.36 |
| c, d, a, b, theta, M, rho (ART 2) | 0.1, 0.9, 10, 10, 0.2, 25, 0.95 | ART 2 Eqs (1) to (21) | 1.89.25 Fig 8a |
| p5, p6 (ART 3) | 0.1, 1.0 | Eq 38 | 1.89.22 Table 4 p.151 |
| p3 (ART 3 reset) | 0.0001 | Eqs 33 to 44 | 1.89.22 |
| rho (ART 3) | 0.98, 0.94, 0.9 | Eqs 19 to 22 | 1.89.22 |
| Dt (ART 3) | 0.005 | Eq 23 | 1.89.22 |
| dART tau initial | 0+ | Eq 49 | 1.89.23 p.1482 |
| Grossberg 1976 Part I C in worked case | 1 | Eq (6) decay | 1.12.278 p.124 |

### 5.2 Unprinted quantities

The following are needed by a build and are not printed in the held extracts:

- The shunt constants of 1976 Part I, Part II and of ART 1 (no values printed in the extracts).
- The Cohen-Grossberg a_i, b_i, c_ij and d_j functions for a lamina circuit. 1.12.367 does not print them; 1.12.272 eqs (28) to (32) print them for the shunting network (27) only.
- The ART 1 vigilance rho and L > 1 choice (Table 1 gives the constraint only; 1.89.21 p.89).
- The ART 3 Eq 22 constants beyond Table 4 (1.89.22).
- The KG14 chunk constants E, F, H, L (1.12.330 Eq 6 says "unprinted" in the extract).
- The nSTART constants (not in any held extract).
- The 1973 quenching-threshold constants (the paper is not held).

## 6. Interfaces

| Interface | Direction | Used by | Carried as |
| --- | --- | --- | --- |
| Shunt drive P (excitatory) and Q (inhibitory) | input to a shunt cell | every shunt circuit | `Term` list in the Layer constructor |
| Signal output f(x) | output of a shunt cell | any downstream learning law or gate | `Signal` record |
| Gate source s | input to a habituative gate | `GateSet` | `Source` in `Habituated` |
| Instar source C_j and target x_i | input to `InstarLaw` | Kg14 chunk weights (Kg14Circuit.java:231) and LIST PARSE chunk weights (ListParseKitCircuit.java:172) | `UpperCur`, `LowerCur` arrays and `gateAt` offset |
| Outstar gate C_j and target Y_i | input to `OutstarLaw` | LIST PARSE top-down (ListParseKitCircuit.java:175) | same |
| Habituative state z | state of `GateSet` | Layer4, Layer23 | slab entry in `CorticalModule` |

S15 terms take a `float` state and a time step `dt`; no S15 term allocates in the step. [excerpt: GateSet.java:35 to 43 writes next[k] in place.]

## 7. Results to reproduce

Only results that the held papers print as checkable statements are listed. Each names the figure and the page.

| Result | Printed statement | Locator | Kit test |
| --- | --- | --- | --- |
| Shunt equilibrium | theta_i B I/(A + I) | 1.12.367 Eq 93 p.34 | `shuntEquilibrium` unit check [not read this pass] |
| Threshold-linear output | Theta_fb(x, Gamma) = [x - Gamma]+/(1 - Gamma) | 1.12.357 Eq 7 | none for the divisor |
| Habituative sigmoid signal | derived peak sqrt(zeta/mu) [inferred] | 1.12.311 Eqs 7, 8 | none held |
| Gain estimator | r(s) = a1 exp(-s/s0) + a2 | 1.12.311 Eqs 9 to 11 | not in S15 kit |
| KG14 Eq 7 closed form | z(t) for constant x | 1.12.330 Eq 7 | not checked |
| Cohen-Grossberg Liapunov decrease | dV/dt <= 0 | 1.12.367 Eq 18 | none |

Results not listed because no held extract prints them: the ART 1 Theorem 5 statement as a Liapunov result, the nSTART timing spectrum, and the ART 3 reset behaviour beyond Eq 45.

## 8. lamina status

Each entry gives the kit class, its location, the paper it cites, whether the form matches, and any engineered constant the class carries.

| Kit class (file:line) | Paper cited in code | Form | Match | Engineered constants |
| --- | --- | --- | --- | --- |
| `Kernels.shuntRate` (kernel/Kernels.java:29) | Grossberg and Kazerounian 2011 eq 3 p.452; javadoc at lines 16 to 19 also cites Raizada and Grossberg eqs 19 and 21 and KG14 eqs 2 and 3 for e = 0 | cARTWORD Eq 3 with a free floor and e in {0, 1} | Exact with cARTWORD Eq 3 at e = 1; form match with Grossberg 1988 Eq 9 at e = 1; with e = 0 and Q = 0 it is the additive -A x + B P | D hardcoded to 1 (a D above 0 folds by Rule F3, section 4.1) and B fixed as the ceiling, where ART 2 Eq (1) has both free; the e = 0 citations match the sites in section 4.1 |
| `Kernels.shuntEquilibrium` (Kernels.java:38) | javadoc cites Raizada and Grossberg eqs 15, 18, 22 and 23 (e = 1 cases, Kernels.java:33 to 37); Grossberg 1988 Eq 93 is the printed comparison | (B P - C Q)/(A + e P + Q) | Form match | none |
| `Kernels.rectified` (Kernels.java:60) | n/a | [w - gamma]+ with floor | Form match with 1976 Part I Eq 11 threshold | none |
| `Kernels.hill` (Kernels.java:66) | n/a | u^n/(h2 + u^n) | Form match for every Hill in section 4.2 | exponent and h2 per circuit |
| `Signal` (kernel/Signal.java) | n/a | record (gamma, n, h2, rectify) | Does not carry the 1/(1 - Gamma) divisor of Pilly and Grossberg 2012 Eq 7 | none |
| `InstarLaw` (pathway/InstarLaw.java) | KG14 eq 12 and G08 eq 6 | KG14 Eq 12 family with d, h, a | Exact with KG14 Eq 12 in form; form match with ART 1 Eq (22) only at L = d/h (no set with L > 1); not ART 2 Eq (17) | parameter sets a = 0.001 (eq 12) and a = d = 1, h = 2 (eq 6); Kahan mode |
| `OutstarLaw` (pathway/OutstarLaw.java) | Grossberg and Pearson 2008 Eq 8, p.98 (1.12.398; the javadoc cites it) | gated decay toward Y_i with Hill gate | Form match with LIST PARSE Eq 8, 1976 Part II Eq (11) and ART 2 Eq (16); DIRECT matches with a2 = gamma delta and Y = r/delta (section 4.4) | a2 = 1 (RDR-099 OR-5) |
| `Habituated` (pathway/Habituated.java) | n/a | record (eps, lambda, mu, gate, source, signal) | Holds the KG14 Eq 7 constants | none |
| `GateSet` (pathway/GateSet.java:35 to 43) | KG14 eq 7 | update of z by `habituativeRate` with source rectified | Exact in form with KG14 Eq 7 | none |
| `Kernels.habituativeRate` (Kernels.java:46) | javadoc (Kernels.java:42 to 44) cites cARTWORD eqs 7, 9, 11, pp. 452 to 455 | eps(1 - z) - z(lambda s + mu s^2) | Exact in form with KG14 Eq 7, ARTWORD A4, ARTPHONE Eqs 4 to 6, cARTWORD Eq 7; also the 2013 review Eq 2 with z = y/K, eps = H, mu = 0, lambda s = L f(x) | eps, lambda, mu per circuit |
| `Hill` (pathway/Hill.java) | n/a | coef * Hill(source) | Form match | requires n >= 1 |
| `Rectified` (pathway/Rectified.java) | n/a | coef * [source - gamma]+ | Form match; no 1/(1 - Gamma) | coef |
| `Shunt` (layer/Shunt.java) | Raizada and Grossberg eqs 19, 21 and KG14 eqs 2 and 3 for e = 0 (javadoc) | timeScale * dx/dt = ... with e in {0, 1}; the four-argument constructor sets e = 1 (Shunt.java:25 to 26) | Same as `shuntRate` | timeScale |
| `LaminartFrontEnd.lgnShunt` (laminart/LaminartFrontEnd.java:237 to 238) | Raizada and Grossberg 2001, LGN eqs 4 and 5, p.21 (1.12.354) | Shunt(1, 1, 1, 1/DELTA_V), e = 1 | Form match: P = [u]+ (1 + A), Q = B, with the LGN shunt of eq 4 | DELTA_V |
| `Kg14Circuit` constants (kg14/Kg14Circuit.java:208 to 220) | KG14 | Hill with F0 and G0; Shunt(A, 1, p.f(), TIME_SCALE, 1) | Form match | calibrated per RDR-094: L = 17.7828, F to inhibitory floor 10, H = 562.341, E = 1 [KG14 printed constants: 1.12.330; the calibration comparison: 1.12.322 §11] |

Classes not read in this pass and so not assessed: `Layer6`, `Layer4`, `Layer23`, `EquilibriumLayer`, `RateCheck` (its Euler bound dt lambda >= 2 and shunt step bound 1.5 are from round 1 and are not checked), `Masking`, `Modulatory`, `MatchReset`, `MatchParams`, `Kg14Params`, `Kg14Selection`, `Kg14Gates` and the cartword classes. `Kg14Gates.java:7` cites Gorchetchnikov 2000, which is not held.

## 9. Corrections and inconsistencies

Each line gives the claim, where it is found, and what the extract shows.

1. Round 1 S15: "the kit e flag reproduces the additive case (G88 eqs 19 to 24)". Partly supported: with Q = 0, e = 0 gives -A x + B P, the form of G88 eq 19 (ListParseRankCircuit.java:35). With Q nonzero the inhibitory term stays multiplicative in x (1.12.367 §10; 1.12.373 Eq 1; `Kernels.java:29`).
2. Round 1 S15: the habituative contradiction (a), constant lambda in KG14 Eq 7. Closed: KG14 Eq 7 (1.12.330 p.10) prints lambda x + mu x^2, which matches the kit.
3. Round 1 S15: ARTPHONE "eq A5". Wrong: the printed gate is Eqs 4 to 6 (1.12.311 §9 item 7).
4. Round 1 S15: 1.12.373 is the 2012 book. Wrong: it is the 2013 Neural Networks review (1.12.373 §10).
5. Round 1 S15: Cohen-Grossberg 1983 eq 21 as the Liapunov function. Confirmed: 1.12.272 eq (21), p.818, is the Liapunov function (`papers/1.12.272.md` §10). 1.12.367 Eq 14 restates it.
6. Round 1 S15: ART 1 Theorem 5 as a stability result. Wrong: eq (101), p.95 states finite-trial convergence and the Subset Recoding Property (1.89.21).
7. Round 1 S15: 1.12.278 stage C is shunting. Wrong: stage C is additive (1.12.278 p.128).
8. Round 1 S15: "1.12.286 Part I". Wrong: 1.12.286 is Part II; Part I is 1.12.278.
9. 1.12.286: equation numbers repeat (Eq (11) on p.189 and p.190; Eq (7) twice). The second Eq (11) is the V2 to V1 outstar-type law.
10. InstarLaw.java cites KG14 Eq 12 at "p. 11". The print is on p.12 (1.12.330).
11. Kg14Params "eq 12 p. 011" for LEARNING_RATE. The alpha = 0.001 print is on p.15 §7.2 (1.12.330).
12. MatchReset.java cites "ART 1 eq 6" for the 2/3 rule. The 2/3 rule is ART 1 Eq (47), p.82; Eq (6) is the no-search condition (1.89.21).
13. MatchReset.java cites "ART 2 eq 20" for the u normalisation. The normalisation is ART 2 Eq (6) (1.89.25 §11).
14. The 2014 KG14 paper's Eq 2 prose gives 0.1 where the rendered print gives 0.01 (1.12.330 p.9 and p.10). The rendered form is used here.
15. ART 2 Eq (1) has a free D on the inhibitory x term. Kernels.shuntRate hardcodes D = 1. A D above 0 folds by Rule F3 (section 4.1).
16. Pilly and Grossberg 2012 Eq 7 has the divisor 1/(1 - Gamma). Signal.thresholdLinear gives [x - Gamma]+ only (Signal.java).
17. InstarLaw follows the KG14 Eq 12 family. ART 2 Eq (17) is g(y_j)[p_i - z_ij] with no competition term (1.89.25). The two are not the same law, and the kit's MatchReset comments should not treat them as one.
18. Round 1 and the code both name ART 1 Eq (22) as satisfied by the kit. It is satisfied only at L = d/h, and the printed parameter sets give L = 1 or 1/2, both below the ART 1 constraint L > 1 (1.89.21 Table 1 p.89).
19. 1.12.357 eq 7 and the kit's habituative form are not the same term type; the threshold in Gamma is an output threshold, the habituative threshold in ARTWORD A5 is a source threshold.
20. ART 2 catalog year 2003 is a reprint year; the article is 1987 (1.89.25, 1.89.21). ART 3 catalog year 2002 against printed 1990 (1.89.22). dART catalog year 1998 against printed 1997 (1.89.23). DIRECT (1.89.2) catalog year 0 with no author; the title gives a 1992 TR.
21. 1.12.322 symmetry: the change of variables to make the masking field symmetric is asserted, not printed. Grossberg 1988 Eq 55 is symmetric only in transformed variables (1.12.367 Eq 57).
22. The 2021 review (1.12.351) Eq (1) writes the inhibitory term as Y_ij Z_ji, and its text on p.202 writes Y_ji Z_ji. Transcribed as printed; the subscript order is a typo in one place.
23. ART 3 Table 2 and the text give different uncommitted z^bc values (0.0001 and 0.001) (1.89.22). Fig 28 caption contradicts itself.
24. Grossberg 1988 Eq 49 has a variable and sign suspected to be an error (1.12.367; inferred).
25. Grossberg 1988 Eq 22 uses an undefined T_ij (1.12.367).

## 10. Open items

Each open item names the missing paper or print that would settle it.

1. nSTART equations. Missing: Franklin and Grossberg 2017 (the 2016 online-first article, cited as 1.12.381 or the year may be wrong). Held extracts 1.12.343 (§4(g), Fig 15.2) and 1.12.379 (§2.5) name nSTART and state that no equation is printed there.
2. Whether the ART 1 Eq (22) form can be satisfied with L > 1 in any kit circuit. Needs the matching of d and h to the 1987 print of ART 1 (1.89.21). KG14's L is a different, unprinted symbol. Also needs Kg14Params.java read.
3. Cohen and Grossberg 1983 (the Liapunov paper, eq 21 in round 1). Closed: held and extracted as 1.12.272 (section 4.9).
4. Grossberg 1973 quenching-threshold paper. Missing: the 1973 article.
5. Ellias and Grossberg 1975 and Hirsch 1982, 1985. Missing: those papers.
6. Gaudiano and Grossberg 1991 (habituation mass-action term). Missing: that paper.
7. Gorchetchnikov and Grossberg 2000 (cited in Kg14Gates.java:7). Missing: that paper. The held 1.12.262 is Gorchetchnikov, Versace and Hasselmo 2005, a different paper.
8. Whether any kit circuit sets the 1/(1 - Gamma) coefficient of Pilly and Grossberg Eq 7. Needs `Rectified` call sites read in the grid code (S12).
9. Grossberg and Kazerounian 2011 learning equations: the extract records W fixed and M = W^T; a learning extract would settle the instar form there.
10. Cohen and Grossberg 1987 learning Eq (2) and the change of variables. The masking-field transformation is not printed in 1.12.322. Cohen and Grossberg 1983 prints the change of variables for the shunting network (1.12.272 eqs (28) to (32), p.819), and the masking-field case follows from it with inputs frozen [inferred, section 4.9]. Open for the learning Eq (2) only.
11. The RateCheck Euler bound (round 1 gives dt lambda >= 2 and shunt step bound 1.5). Needs `RateCheck.java` read; not done in this pass.

## Summary of extracts used

Thirteen S15 paper extracts were read whole: 1.12.278, 1.12.286, 1.12.322, 1.12.302, 1.12.311, 1.12.330, 1.12.389, 1.12.354, 1.12.367, 1.12.373, 1.89.21, 1.89.25, 1.89.22. Three more were read whole for the S15 asks: 1.12.357, 1.89.23 and 1.89.2. Targeted reads of 1.12.398 (LIST PARSE), 1.12.351 (2021 review) and 1.12.343, 1.12.379, 1.12.319 and 1.12.349 (nSTART and timing mentions) supplement the lineage. In all, sixteen extracts carry an S15 claim, and five more were checked by grep only. Three were added on 2026-12-15 and read whole: 1.12.272 (Cohen and Grossberg 1983), 1.12.326 (Grossberg 1978, Communication, memory, and development) and 1.12.380 (Grossberg 1980).
