# P3 learning and search

Level 3 part of the modular cortical stack specification. It covers the learning laws, the match and reset laws, the vigilance and match-tracking laws, the commitment and choice laws, and the teacher- and dopamine-gated laws. It is built from the level 2 subsystem documents (`subsystems/S06-object-scene.md` as S06, and so on), with the design of record in `cortical-stack/README.md` (DoR) cited where it bears on a law. Locators name the subsystem document and section, and the paper locator the subsystem gives inside it.

Read in full for this part: S06, S07, S09 and S15. Read for sections 2, 4, 5, 8 and 10: S08, S10, S11. For S12 and S13 the same sections were read except S12 §4.1 to §4.2 and §5.1 to §5.3, and S13 §4.1 to §4.3 and §5.1 to §5.2, which hold the grid rate model and the VITE motor forms and carry no learning or match law. For S14 the sections read were 2, 4.6 to 4.10, 5.5 to 5.6, 8 and 10; S14 §4.1 to §4.5 (the layer 6 to 4 equations) and §5.1 to §5.4 were not read in this pass, and the attentional match they hold is covered through S07 §3 and §4.1. These gaps do not change the laws stated here, but a build that takes its constants from those sections must read them first.

Abbreviations, defined at first use. ART is adaptive resonance theory. ARTMAP and ARTSCAN (and their p- and d- variants) are the supervised map and the attention-shroud forms of it. dART is distributed ART. CBD is choice-by-difference and CAM is the power-law choice rule of dART. STM, MTM and LTM are short-, medium- and long-term memory: the fast activities, the depleting transmitters and the slow weights. KG14 is Kazerounian and Grossberg (2014), the list chunk field that lamina builds. LIST PARSE is the list parsing model of Grossberg and Pearson (2008). START and nSTART are the spectral timing models, and DIRECT is the Bullock, Grossberg and Guenther (1992) outstar model of target-to-motor learning. SMART is the spiking laminar model of Grossberg and Versace (2008). MOTIVATOR and BBG (Brown, Bullock and Grossberg 1999) are the value and dopamine models of S10. ACh is acetylcholine and AHP is the afterhyperpolarization of a layer 5 cell.

Vocabulary for "target". In this part the target of a learning law is the value a weight tracks, the item-side term such as x_i, h(x_i) or p_i, and the gate is the signal that enables learning, such as f(c_j). The DoR glossary and the `InstarLaw` javadoc use "target" for the cell whose incoming weights are updated, chunk j, which here is the gated cell. A sentence that names a target says which use it means: "target value x_i" or "target cell j".

Status vocabulary, applied to every law and stage. A printed law has its equation and constants in a held paper. A printed-in-form law has its equation printed and its constants unprinted or calibrated. An unprinted law is prose only, or not held. For lamina, a stage is built-at-print when its class computes the printed equation with the printed constants, built-with-departures when it computes the printed equation with a named change (the change is given), and not built otherwise.

## 1. Learning laws

### 1.1 The instar family

The instar law is the update of weights into a cell, gated by the cell's own activity and driving each weight toward an input. The kit's form is `InstarLaw` (`pathway/InstarLaw.java`), which computes, for each weight W_ij,

    dW_ij = dt * a * g(C_j) * [ d * x_i * (1 - W_ij) - h * W_ij * (total - x_i) ]

where g is a Hill signal of the rectified chunk activity, g = Hill(rectified(C_j; gamma, lowerBound), n, h2), `total` is the sum of every item in the lower slab, and so `total - x_i` is the sum over k not equal to i (`InstarLaw.java` update method; S15 §4.3, S08 §8). The gate is on the upper, chunk side. The target is the lower item activity x_i. The class rejects a gate whose Hill exponent n is below 1 (`InstarLaw.java:79-80`; S15 §4.3, S12 §8). The printed parameter sets are a = 0.001, d = h = 1 for KG14 eq 12, and a = d = 1, h = 2 for LIST PARSE eq 6 (S15 §4.3; S08 §4.2).

Each printed instar law in the held set, with its status against the kit:

| Law (locator) | Printed form | Gate and target as printed | Kit host | Coefficient mapping |
| --- | --- | --- | --- | --- |
| 1976 Part I eq 6 (1.12.278 eq 6, p.125; S15 §4.3) | dz/dt = (-z + Theta_i) x_2j | gate x_2j, linear; target Theta_i; no competition | not hosted by InstarLaw. Form is gated decay toward a target with a linear gate, which OutstarLaw has with a Hill gate only (§1.2) | none; the kit has the (1 - W) factor and a competition term that this law lacks |
| ART 1 eq 22 (1.89.21 eq 22, p.75; S15 §4.3; S06 §4.6) | dz_ij/dt = K f(x_j) [(1 - z_ij) L h(x_i) - z_ij sum over k not i of h(x_k)], binary h | gate f(x_j) (postsynaptic); target h(x_i); competition over h(x_k) | form only. The competition uses graded x_k, and h is binary in ART 1 | a g = K f / h and L = d / h [inferred from matching the two bracketed terms; S15 §4.3 gives L = d/h]. Asymptote z = L / (L - 1 + |I|) needs L > 1 |
| ART 2 eq 17 (1.89.25 eq 17, S15 §4.3) | dz_ij/dt = g(y_j) [p_i - z_ij], g binary; no competition | gate g(y_j) postsynaptic; target p_i, the normalised F1 value | not InstarLaw, because the target is p_i and InstarLaw's bracket is (1 - W) times x_i, with a competition term. The same right-hand side is hosted in form by OutstarLaw (§1.2) [inferred] | none for InstarLaw |
| KG14 eq 12 (1.12.330 eq 12, p.12; S09 §4.3; S15 §4.3) | dW_ij/dt = alpha f(c_j) [(1 - W_ij) x_i - W_ij sum over k not i of x_k], alpha = 0.001 (printed p.15, sec 7.2) | gate f(c_j) (Hill, eq 9); target x_i | exact. `InstarLaw` with the KG14 constants | a = 0.001, d = h = 1, gate Hill with gamma = 0, lowerBound = 0, n = 2, h2 = F0^2 = 0.5625, F0 = 0.75 (eq 9) |
| LIST PARSE eq 6 (1.12.398 eq 6, p.97; S08 §4.2) | dW_ij/dt = a1 f2(C_j) [(1 - W_ij) d1 X_i - h1 W_ij sum over k not i of X_k], a1 = d1 = 1, h1 = 2 | gate f2(C_j) of [C]+, Hill exponent 3 with half point 1e-5 (eq 7); target X_i | built-with-departures: the gate is of the rectified chunk activity (S08 §8, ListParseKitCircuit.java:170-171; the print is singular below 0) | a = 1, d = 1, h = 2, gate n = 3, h2 = (1e-5)^3 |
| dART eq 48 (1.89.23 eq 48, p.1482; S15 §4.3; S06 §4.6) | d tau_ij/dt = [[y_j - tau_ij]+ - I_i]+ | threshold law on the synaptic threshold tau; no competition | not hosted. New term type (threshold law) | none |
| ARTSCAN eq 46 (1.12.392 §3; S06 §4.3) | dW^VO_ij/dt = 50 [V_i]+ [O_j]+ ([V_i]+ - W^VO_ij) | double gate: presynaptic [V_i]+ and postsynaptic [O_j]+ multiply; target V_i | not hosted. The kit has a single gate | none |
| ARTSCAN eqs 47, 48 (name layer; S06 §4.3) | dW^ON_ij/dt = 50 [Q_i]+ [N_i - 0.5]+ ([Q_i]+ - W^ON_ij); dW^NO_ji/dt = 24 [N_j - 0.5]+ [O_i]+ ([N_j - 0.5]+ - W^NO_ji) | double gates, as eq 46 | not hosted. The index conventions of eqs 43 and 47 disagree (S06 §4.3, §9.1) | none |
| Navigation instar, eqs 8 and 13 (1.12.357 eqs 8, 13; S12 §4.3) | lambda G_js [S (1 - w) - w sum over others S], G = [g - Gamma]+ / (1 - Gamma) | threshold-linear gate with output divisor; no competition beyond the sum over others | form only. InstarLaw has the same bracket with d = h = 1, but its gate must be a Hill of exponent 1 or more (`InstarLaw.java:79-80`), so a threshold-linear gate with n = 0 is rejected. `Kernels.hill` with n = 0 would return u / (h2 + u) (`kernel/Kernels.java:66-75`), but no Signal with n = 0 reaches that path: threshold-linear and identity signals are applied by `Kernels.rectified` (`kernel/Signal.java:5-6`) | a = lambda_w / (1 - Gamma) = 0.0133 is a fold of the divisor into the rate, [inferred from the printed eqs 7 and 8, not run] |
| Grossberg 2013 eq 4 (1.12.373 eq 4, p.3; S10 §4; S08 §4.3) | dz_ij/dt = M f_j(x_j) [h_i(x_i) - z_ij] | gate f_j(x_j) postsynaptic; target h_i; no competition; M unprinted | not InstarLaw (no competition; target not 1). Form in OutstarLaw with a Hill gate [inferred] | none |
| MOTIVATOR eq 7 (1.12.395 eq 7, p.52; S10 §4) | eps dW_jk/dt = T_k (S_j - W_jk) | linear gate T_k; target S_j; no competition | not hosted. Target is S_j, not 1, and there is no competition | none |
| Grossberg 1980 A2 (1.12.380 eq A2, p.43); Grossberg 1978 eq 19 (1.12.326 eq 19, p.208) | dz_ij/dt = (-z_ij + S_i) x_j^(2); dz_ij/dt = (-z_ij + theta_i) x_2j | gate the chosen F(2) or V_2 cell, linear (binary after choice); target S_i or the normalised theta_i; no competition | not InstarLaw: no competitive sum (the 1976 eq 6 shape). Eq 19's theta_i is x_i / sum_k x_k when the field normalises, which is InstarLaw's sampled value in the KG14 form [inferred] (`papers/1.12.380.md §11`; `papers/1.12.326.md §11`) | none |

The competition term and the lower slab sum are the reason InstarLaw is one family. KG14 and LIST PARSE are the same law with h = 1 and h = 2 (S08 §4.3, Table C), and no paper gives a reason for the difference (S08 §10 item 11). The kit's sum is over every item of the slab, which is the printed sum k not equal to i (S15 §4.3; InstarLaw javadoc).

For the ART 1 row, the mapping is the one place where the kit can reach a printed regime it does not yet carry. Matching the excitatory bracket and the competitive bracket of ART 1 eq 22 to the kit gives L = d / h, with the prefactor a g = K f / h. Choosing h = 1 and d > 1 gives L > 1, which is the constraint of 1.89.21 Table 1 (S06 §10 item 12, S15 §4.3). S15 §4.3 says the kit carries no parameter set with L > 1, and that is true of the printed sets (L = 1 for KG14 and L = 1/2 for LIST PARSE, S15 §9 item 18). The kit's parameter space contains L > 1, so the statement is about the parameters carried, not about the class. [inferred]

### 1.2 The outstar family

The outstar law is the update of weights out of a cell, gated by the cell's activity and driving each weight toward a target. The kit's form is `OutstarLaw` (`pathway/OutstarLaw.java`), dM_ji = dt * a2 * g(C_j) * (Y_i - M_ji), with g the same Hill of the rectified chunk activity, and M a dense array indexed by chunk j and item i (`OutstarLaw.java:68-69` for the exponent guard; S15 §4.4, S08 §8). The gate is on the chunk, the target is the lower copy Y_i. The printed outstar laws, with their status:

| Law (locator) | Printed form | Gate and target as printed | Kit host | Coefficient mapping |
| --- | --- | --- | --- | --- |
| 1976 Part II eq (11), second use (1.12.286 eq 11, p.190; S15 §4.4) | dy_ji/dt = {-y_ji + [x_1i]+} x_2j | gate x_2j linear; target [x_1i]+ | form only: gated decay toward a rectified target with a linear gate. OutstarLaw needs a Hill gate of exponent 1 or more | a2 = 1; gate linear, not Hill |
| ART 2 eq 16 (1.89.25 eq 16; S15 §4.4) | dz_ji/dt = g(y_j) [p_i - z_ji] | gate g(y_j) binary, on the chunk; target p_i | form only. Same shape as OutstarLaw with a binary gate. The winner's gate is d (eq 14) | a2 = 1 with Y = p; gate binary, not Hill [inferred] |
| ART 2 eq 17 (1.89.25 eq 17) | dz_ij/dt = g(y_j) [p_i - z_ij] | same right-hand side as eq 16; the index order of z is the bottom-up one | form only, as eq 16 [inferred from identical right-hand sides] | as eq 16 |
| DIRECT eq 14 (1.89.2 eq 14, p.33; S13 §4.4; S15 §4.4) | dz_ki/dt = gamma c_k (-delta z_ki + r_i), gamma = 1, delta = 0.2 | gate c_k linear; target r_i; separate decay delta | form only. Rescaling gives a2 = gamma delta and Y = r / delta [S15 §4.4, inferred from the printed forms]. The gate is linear, so the class rejects it | a2 = 0.2, Y = 5 r with gate c_k |
| DIRECT eq 21 (1.89.2 eq 21, p.36; S13 §4.4) | dZ_ki/dt = eta j_k (-kappa Z_ki + m_i), eta = 1, kappa = 0.2 | gate j_k linear; target m_i; separate decay kappa | form only, as eq 14 | a2 = eta kappa = 0.2, Y = m / kappa |
| pARTSCAN eq 22 (1.12.501 eq 22; S06 §4.2) | dW_ij/dt = a [U_i]+ (f(O_j) - W_ij) | gate U_i presynaptic and linear; target f(O_j) computed from the object activity (eq 23) | not hosted. The gate is on the item side, linear, and the target is a computed slab. Index roles are transposed from OutstarLaw | a = unprinted; discrete alpha = 0.0046 (eq 24) fitted |
| LIST PARSE eq 8 (1.12.398 eq 8, p.98; S08 §4.2) | dM_ji/dt = a2 f2(C_j) [Y_i - M_ji], a2 = 1, M(0) = 0.001 | gate f2(C_j) Hill of [C]+; target Y_i | built-with-departures: the gate is the Hill of the rectified chunk activity (S08 §8, the outstar row) | a2 = 1 |
| nSTART eq 24 (1.12.381 eq 24; S10 §4; S11 §4.3) | dz_ij/dt = 2 g_ij (-z_ij + 2N), gated decay | gate g_ij; target 2N | form OutstarLaw if g is a Hill of a rectified source. The held extracts do not define g [inferred] | a2 = 2, Y = 2N, if g is Hill |
| dART eq 36 (1.89.23 eq 36, p.1481; S15 §4.4) | d tau_ji/dt = [y_j - tau_ji]+ (sigma_i(y) - x_i) | threshold law | not hosted | none |
| Grossberg 2013 eq 3 (1.12.373 eq 3, p.3; S08 §4.3) | dz_ij/dt = M f_i(x_i) [h_j(x_j) - z_ij] | gate f_i(x_i) on the source; target h_j; M unprinted | form only with a Hill gate on the source [inferred] | a2 = M, unprinted |
| MOTIVATOR eq 6 (1.12.395 eq 6, p.52; S10 §4) | eps dW_jk/dt = S_j (T_k - W_jk) | linear gate S_j; target T_k | form only, linear gate | eps as the rate; gate linear |
| READ eqs 14, 15 (1.12.369 eqs 14, 15, p.203; S10 §4) | dz_k7/dt = S_k (-K z_k7 + L [x5]+); dz_k8/dt = S_k (-K z_k8 + L [x6]+), K = 0.025, L = 20 | gate S_k, presynaptic and linear; target (L/K) [x5]+, the dipole's rectified opponent output | OutstarLaw's outer shape after G1 (linear gate) and G12 (target not an item activity). The gate is the sensory signal, not dopamine, so G6 is not needed (`papers/1.12.369.md §10`) | a2 = K, Y = (L/K)[x5]+ [inferred] |
| STDP with gated decay, eq 22 (1.12.262 eq 22, p.463; S07 §10 item 2) | dw/dt = lambda (X_pre X_post (w_high - w_low) + w0 - w) f_G, f_G one of eqs 23 to 27 | gate f_G: a constant, linear in pre (G1), a square of post, a sum, or a pre-post product (G11); target an affine function of X_pre X_post (G12) | OutstarLaw's outer shape only. X_pre and X_post are spike-triggered traces (G8), and the law is per synapse, not per chunk and item pair. The paper's Table 1 names the postsynaptically gated law "outstar" and the presynaptically gated one "instar", the reverse of the kit's names (`papers/1.12.262.md §9 item 1, §11`) | a2 = lambda, Y = X_pre X_post (w_high - w_low) + w0 [inferred] |

ART 2 eqs 16 and 17 have one right-hand side, so the outstar and instar labels differ only by the index order of z (S06 §3.1 and §4.6 list them as top-down and bottom-up). OutstarLaw hosts that right-hand side in form, with the gate on the chunk and the target p. Neither ART 2 law is a kit instar: the kit's instar bracket is (1 - W) times x_i with a competition term, and the ART 2 bracket is p_i - z with neither.

Two rows disagree with the subsystem documents and are settled here by the code or the print. S13 §4.4, §8.2 and §10 item 3 say the kit's outstar lacks a separate decay and matches DIRECT only at decay 1. S15 §4.4 gives the rescaling a2 = gamma delta, Y = r / delta, which is exact algebra. The rescaling is exact, but the gate in DIRECT is linear, and OutstarLaw rejects a gate below exponent 1 (`OutstarLaw.java:68-69`). So DIRECT is not hosted as built, and the separate decay is not the missing part. S15 §4.2 says a Hill exponent of 0 gives the identity. That holds for a Signal with n = 0, which is threshold-linear or identity and goes through `Kernels.rectified` (`kernel/Signal.java:5-6`). `Kernels.hill` with n = 0 returns u / (h2 + u) (`kernel/Kernels.java:66-75`), as S12 §8.1 says, but no Signal reaches that function.

### 1.3 Hosting summary for the instar and outstar families

The kit hosts KG14 eq 12 exactly, in InstarLaw. It hosts LIST PARSE eqs 6 and 8 (InstarLaw and OutstarLaw) with one departure, the rectified chunk activity in the gate (S08 §8). Every gate is a Hill signal of exponent 1 or more. Every other printed law in §1.1 and §1.2 is hosted in form only, not hosted, or hosted only after a gate kind the kit lacks. The gaps are a linear gate (1976 eqs 6 and 11, DIRECT, pARTSCAN eq 22, MOTIVATOR eqs 6 and 7), a threshold-linear gate with a divisor (navigation eqs 8 and 13), a product of a pre and a post gate (ARTSCAN eqs 46 to 48), and a threshold law with a new term type (dART eqs 36 and 48). The learning side of the kit is run through `AreaPair`, which steps a `LearningLaw` on a staged pair. It refuses a law on a staged pair (`AreaPair.java:72-74`) and refuses a law at batch above 1 (`AreaPair.java:76-78`). Per-member weights, which a batch needs, are not built (K4, DoR §2.4 and §5 gap 9). So no current circuit learns at batch above 1 (DoR §5 gap 9).

The list store keeps its outstar as a Kahan-compensated float update at `listparse/ListStore.java:324-327` (DoR §2.4), but its row set is the time mean of Y, not the endpoint of eq 8 at a2 = 1 (S08 §8, RDR-102 erratum). That is a departure in the store, not in the law. The vector-per-item outstar has no kit home, and RDR-102 records no K-record for it (DoR §5 gap 5).

### 1.4 Gating of the fast weights and the habituative gate

The habituative transmitter that multiplies a learned trace is a separate stage from the instar and outstar. It is `Habituated` with `GateSet` (`pathway/GateSet.java:35-43`), which computes dZ = eps (1 - Z) - Z (lambda s + mu s^2) with s the rectified source. The kit form matches KG14 eq 7 (1.12.330 eq 7, p.10), ARTWORD A4 and A5, ARTPHONE eqs 4 to 6, and cARTWORD eq 7 (S15 §4.5; S09 §4.4). A rate that multiplies both terms of a printed rule enters both kit coefficients: with rate r, eps = r eps_printed, lambda = r lambda_printed and mu = r mu_printed (P4, transmitter gates). The hosted motion transients follow that rule: 1.12.382 A4 (eps 0.03, lambda 3 = 0.03 times 100), 1.12.384 A6 (eps 0.01, lambda 0.2 = 0.01 times 20), and 1.12.332 eq 11 (eps 1, lambda 50 = 1 times 50) (P4; S05 sec 8). The printed mass-action form of Grossberg 2013 eq 2, `dy/dt = H (K - y) - L f(x) y` (1.12.373 eq 2, p. 3), has no lambda or mu term, so the kit form does not match it as printed (S10 §4 table, the 2013 review row, which says the mass-action form "may be more complex"). Two readings are recorded here and not resolved. S15 §4.5 reads it under z = y/K as the kit form with eps = H, mu = 0 and lambda s = L f(x) [inferred]. S10 §4 prints the form and gives no match verdict. MOTIVATOR's gate is the same shape with mu = 0 (S10 §4, eq 5). The habituative gate is built-at-print for KG14 eq 7 (S08 §8, S15 §8), and its place in the layers is in S14 §8.

## 2. Teacher-gated and dopamine-gated learning

### 2.1 What is printed

The held papers print four families of gated learning that the kit does not host. The table gives each, with its gate and its status in lamina.

| Family (locator) | Printed form | Gate | Lamina status |
| --- | --- | --- | --- |
| MOTIVATOR outstar and instar with dopamine (1.12.395 eqs 8, 9, p.52) | eps dW_jk/dt = S_k [(A + D1)(T_j - W_jk) - (B + D2) W_jk] (eq 8); eps dW_jk/dt = T_k [(A + D1)(S_j - W_jk) - (B + D2) W_jk] (eq 9) | D1 and D2, the dopamine burst and dip, into the rate | not built (S10 §8) |
| MOTIVATOR amygdala and object LTM (1.12.395 eqs 36, 38, 39, 41, pp.62-63) | (1/5) dW = [X]+ ((D1 + 0.01)([A]+ - W) - D2 2 W) | D1 and D2; the decay on a dip is 2 D2 W, with no base rate B | not built (S10 §8) |
| MOTIVATOR value LTM and Z trace (1.12.395 eqs 42, 44, p.64) | (1/10) dW^OV = V [N1 (2.5 O - W) - 0.2 N2 W]; (1/300) dZ = [G Y - 0.2]+ (N1 - Z N2) | burst N1 and dip N2; the text cites the Z law as eq 43, which is not printed (S10 §4) | not built |
| BBG (1.12.412 eqs 2, 13, pp.13, 15) | (1/tau) dW = S [N+ (W_max - W) - beta N- W] (eq 2); dZ = alpha_z [G Y - Gamma_S]+ (-Z + gamma_S (N+ - N-)) (eq 13) | signed teacher N+ and N- from the dopamine deviation D - Dbar | not built (S10 §8) |
| TELOS (TElencephalic Laminar Objective Selector) eqs 52, 53, 55 (1.12.388, pp.18-25) | dW^PSI/dt, dW^PSD/dt and dW^CG/dt with burst N and dip Nbar of 1.0 each for 100 ms | N and Nbar, the learning signals | not built; eq 53 and eq 55 printed, eq 52 nesting checked on the render only (S10 §4) |
| START learning law, eq 8 (1.12.349 eq 8; S11 §4.1) | dz_ij/dt = alpha_z f(x_ij) Y_ij (-z_ij + N) | gate f(x) Y (the spectral activation and the habituated transmitter); teacher N = [f_C(D) - E - epsilon]+ | not built (S11 §8) |
| striosomal and nSTART learning, eq 24 nSTART (1.12.381 eq 24; S11 §4.3) | 2 g (-z + 2N) | gate g; teacher 2N | not built; see §1.2 |

The teacher in the three value models is a dopamine signal: MOTIVATOR's N1 and N2 (eqs 30, 31), BBG's N+ and N- (eqs 7, 8), and nSTART's Now Print N (eq 25), the teaching signal of the nSTART model, and START's N (eq 9). These are different quantities, and S11 §10 item 5 notes that START drives the Now Print from D and nSTART from A. The choice changes the teaching signal, and no paper settles it for a build that wants both (S11 §10 item 5). 
### 2.2 The decay term conflict in MOTIVATOR

MOTIVATOR's dopamine-gated laws have two decays that its own equations do not agree on. Eqs 8 and 9 decay with (B + D2) W, with a base rate B. Eqs 36 to 41 decay with 2 D2 W, with no B (S10 §4 table; S10 §9). The text does not resolve the two, and B is not printed in any paper (S10 §5, §10 item 2). S10 §4 recommends eq 8 with the (B + D2) decay [inferred], and says the choice needs the companion article (Dranias, Grossberg and Bullock 2008), which is not held (S10 §10 item 2).

### 2.3 Teacher-gated learning in lamina

Lamina's only teacher path is the identity path of the KG14 supervised reset. `IdentityTags` (`match/IdentityTags.java:49`) holds a tag per chunk and a mismatch mu_j for each chunk, and the IDENTITY kind of `MatchReset` (`MatchReset.java:245-256, 285-287`) computes m = 1 - H mu with vigilance 1 (S07 §4.1, §8). `Commitment` completes a chunk's commitment when a trial tags its winner, so the continuous commitment state and the discrete identity record are one state (`match/Commitment.java`, class comment; S07 §8). The identity path is engineered (RDR-100, lamina-63u; S07 §8), and its per-chunk gate follows KG14 eq 11 with the selection signal c^8 / (c^8 + 0.2^8) (S07 §8, exponent 8 engineered). The dopamine-gated laws above have no class in the tree (S10 §8; DoR §4 for the dipole gap).

## 3. Match and choice

### 3.1 Match forms and what lamina computes

Each printed match form, with its lamina counterpart. The norms are L1 sizes as printed.

| Form (locator) | Printed match | Lamina counterpart | Status |
| --- | --- | --- | --- |
| ART 1 eq 47 with the 2/3 rule (1.89.21 eq 47, p.82; 2/3 rule p.64; S07 §4.1) | X = I ^ V(J) when F2 is active, X = I when inactive; m = |X| / |I| | `MatchReset.matchOf` OVERLAP branch, `MatchReset.java:300-310`; `MatchKind` OVERLAP, `MatchKind.java:9-14`, m = sum_i min(xh_i, H V_i + 1 - H) | built-with-departures: the fuzzy AND is in the kit, the template is normalised to sum 1, and the gain 1 - H is engineered (S07 §8; S06 §8.1) |
| ART 2 eqs 6, 9, 20, 21 (1.89.25; S07 §4.1, §9 item 2) | L2 normalisation of u and x; orienting r_i = (u_i + c p_i)/(e + |u| + |cp|); reset when |r| < rho | not built. L1 normalisation at `MatchReset.java:23, 33` (javadoc) | not built. Departure: L1 for L2 (S06 §8.3) |
| ART 3 eqs 44 to 46 (1.89.22 eqs 44 to 46, p.152; S07 §4.1) | r^b_i = (y^a2_i + y^b2_i)/(p^b_3 + |y^a2| + |y^b2|); reset when |r^b| < rho^b | not built | not built (S07 §8) |
| Fuzzy ART eq 6 (1.12.275 eq 6, p.764; S07 §4.1) | |I ^ w_J| / |I| >= rho; reset sets T_J = -1 for the presentation (eq 7) | `MatchKind` OVERLAP with |I| held constant by normalisation (S07 §8) | built-with-departures: T_J = -1 is replaced by a decaying gate that shuts c (S07 §8; MatchParams kg14, lambda = 0, iota = 64) |
| Fuzzy ARTMAP (1.12.254 §3; 1.89.35 eq 35; S07 §4.1) | Fuzzy ART match in each module | not built (no map field) | not built (S07 §8) |
| ARTPHONE eq 12 (1.12.311 eq 12, p.497; S07 §4.1) | m = sqrt(sum_i (I_i + w_i)^2) / (|I| + |w|), Euclidean ratio | not built. SHAPE (`MatchReset.java:302-303`) takes a correlation of deviations, and is engineered (RDR-100) | not built as printed (S07 §8) |
| KG14 eq 11 (1.12.330 eq 11, p.12; S07 §4.1, §9 item 11) | per-chunk reset: R_j = 1 when c_j > 0.2 and c^M_j is empty or J; R_j = 0 when c^M_j is not J; undefined for c_j <= 0.2 with c^M_j = J | IDENTITY kind (`MatchReset.java:245-256`; `IdentityTags.mismatch`); threshold 0.1 is half of 0.2 (`MatchParams.java:49`) | built-with-departures: continuous form m = 1 - H mu; the branch gap is filled by the continuous gate; per-chunk gate (S07 §8) |
| SMART (1.12.348 §2.6 to §2.8, pp.21-22; S07 §4.1, §8) | none printed. Reset is a nonspecific burst to layer 5 and a habituated 6I to 4 transmitter | not built | not built (S14 §8.3) |
| LAMINART layer 4 (1.12.354 eq 18, p.24; S07 §3, §4.1) | y = (C + eta+ x - f(sum W+ m)) / (1 + C + eta+ x + f); no comparison term | `LaminartCircuit` layer wiring, eq 15 as EquilibriumLayer with Shunt(1, 1, 0, 1), eqs 17 and 18 as Shunt(1, 1, 1, 1) with a Hill term (S07 §8) | built-with-departures: `LaminartCore5Cg4.OPTIONS` (wPlusScale 0.5254, cGain 4, lambda 0.9897, tPlusV1Scale 0.7801, gamma 0.2582) is engineered (S14 §8.2; S07 §8) |

The recommended analog match is the fuzzy AND of Fuzzy ART eq 6 with |I| constant, and not the ART 2 norm ratio or the ARTPHONE Euclidean ratio [inferred, S07 §4.1]. The ART 1 form is the fuzzy AND with intersection replaced, and the two coincide for binary input (1.12.275 p.762, S07 §2). The lamina OVERLAP is that form with L1 normalisation (S07 §8). The rho scale of ART 1 (eqs 4, 5 of 1.89.21) stays on [0, 1] in OVERLAP (S07 §4.1).

### 3.2 Choice functions

| Model (locator) | Choice T_j | Winner | Lamina counterpart |
| --- | --- | --- | --- |
| ART 1 eq 13 (1.89.21 eq 13, eqs 16, 24) | T_j = D2 sum_i h(x_i) z_ij, binary h | max over the set J of nodes not yet reset | not built as a choice; F2 choice is the chunk field's winner (S07 §3) |
| ART 2 eqs 12, 13 (1.89.25) | T_j = sum_i p_i z_ij; winner max | max | not built (S06 §3.1) |
| Fuzzy ART eq 2 (1.12.275 eq 2; S07 §4.1) | T_j = |I ^ w_j| / (alpha + |w_j|), alpha > 0 | max, ties to the smallest index (eq 5) | not built as printed; OVERLAP is the match used in chunk selection. `CommitParams.bias` gives a gain 1 + beta k_J on bottom-up input, a different quantity from the learning rate beta (S06 §8.1) |
| Default ARTMAP 2 eq A7 (1.12.329 A7; S06 §4.5) | T_j = |F ^ w_j| + (1 - alpha)(M - |w_j|), alpha = 0.01 | winner-take-all, eq A8 | not built |
| dART eqs 15, 17, 26, 27 (1.89.23; S06 §4.5) | CBD: T_j = S_j + (1 - alpha) Theta_j; Weber: T_j = S_j / (alpha + M y_j - Theta_j); CAM: y_j = f(T_j) / sum f(T_lambda), f = xi^p | CAM sets y | not built |

Choice and match together define the orienting and the commitment. Lamina's commitment is `Commitment` with dk_J/dt = gamma f(c_J) (1 - k_J) and k(0) = 0, a state that never decays (`match/Commitment.java`, class comment, item 1). The match that excites the orienting node is blended, m_eff = (1 - k_J) + k_J m, so an uncommitted chunk is read as matching fully (`Commitment.java:121-124`; S07 §8). The fast-commit learning term is `alpha A (1 - k_J) f(c_J) [...]` as a wrapper on the instar (`Commitment.java` class comment, item 4). S06 §8.1 and DoR §2.4 agree that it is outside `InstarLaw`. The discrete printed rule for an uncommitted node is ART 1's weights of 1 (S07 §8); Fuzzy ART's box size at an uncommitted node is negative under eq 34 (S07 §9 item 16), so the build should not read eq 34 at k = 0. The fast commit is engineered (S07 §8; S06 §8.1).

### 3.3 Search

The search that follows a reset is the chunk field's own: `SearchLearner` (`match/SearchLearner.java`, class comment lines 17 to 26) runs a trial over crossing chunks, and counts them against thresholds SHUT = 0.05 (line 43) and RESET = 0.01 (line 49). Both are counting thresholds that lamina calls engineered (S06 §8.1; S07 §8). The printed search order is not built. ART 1 search order, Theorem 7 (1.89.21 p.101, eqs 102, 103), is proved for ART 1 only (S07 §3, row G). The order of search of 1.12.292 gives a bound at eq 72, Result D, on the order of committed categories as a function of the choice parameter (S06 §7; S07 §2). That bound needs the choice parameter M_u of the view stage, which no held extract prints (S06 §10 item 7).

## 4. Orienting, reset and the choice of reset form

| Model (locator) | Orienting drive | Reset action | Lamina counterpart |
| --- | --- | --- | --- |
| ART 1 eqs 2, 3, 4 (1.89.21 p.69; S07 §4.2) | P|I| > Q|X|; rho = P/Q; reset when rho > |X|/|I| | event: reset of F2 | not built as an event. The graded drive is used |
| ARTPHONE eqs 13, 14 (1.12.311 eqs 13, 14, p.497; S07 §4.2) | a = psi max(0, rho - m); u decays by (delta + a) | decay of the chunk | `MatchReset.java:258` drive psi s max(0, rho - m), where s = total/(total + inputHalf), inputHalf = 0.005; decay by a gate R, c *= 1 - dt iota R (`MatchReset.java:265-266`). Built-with-departures: psi = 1, tauA = 1/32, gate by kappa a h (S07 §8; MatchParams.java:49) |
| Fuzzy ART eq 7 (1.12.275 eq 7, p.764; S07 §4.2) | T_J = -1 for the presentation | suppresses the winner | replaced by the decaying gate (above) |
| ART 3 eqs 44 to 46 (S07 §4.2) | zeroes layers 1 and 3 and the transmitter pool | reset node r^b | not built |
| iSTART (1.12.396; S07 §4.2) | nonspecific arousal burst from mismatch (Fig 2c, p.18, no equation); a mismatch burst above A rebounds a dipole (A29, A30, p.57) | reset of F2 categories | not built |
| SMART (1.12.348; S07 §4.2) | nonspecific burst from mismatch, with no equation or grading | layer 5 burst, then the habituated 6I to 4 transmitter favours weakly active cells (§2.6, §2.7, pp.21-22) | not built; the claim about weakly active cells has no proof in the held text (S07 §9 item 20) |
| KG14 eq 11 (1.12.330 eq 11, p.12) | binary gate R_j | gates off the chunk's bottom-up and self inputs | built-with-departures, §3.1 |

The recommended orienting pair is ARTPHONE eq 13 for the drive and eq 14 for the action, with ART 1's event (eq 4) as the threshold it approximates [inferred, S07 §4.2]. ARTPHONE is the only printed continuous orienting law in the held set. Its eq 13 has no time constant and no input-on factor, so the lamina node adds both, and the build records both as engineered (S07 §4.2, §8). The ARTPHONE psi is 20 with rho = 0.9 in its Fig 18 variant (1.12.311 Fig 18, p.498), and lamina's psi = 1 is engineered, so the difference is a paper-to-code departure (S07 §9 item 14). The KG14 reset that lamina keeps is the chunk-level eq 11, and the orienting node is nonspecific only as ARTPHONE and SMART describe it (S07 §9 item 11).

## 5. Vigilance and match tracking

Vigilance is the threshold of the match. Lamina has a fixed vigilance rho in [0, 1] (`match/MatchParams.java`, lines 5 to 10 and the range check at line 32), which has the printed role (S07 §8, §9). The match-tracking laws, which raise vigilance after a predictive error, are not built, and grep over `cortical/` finds no match-tracking, ARTMAP or map-field code (S07 §8).

| Law (locator) | Printed form | Status in lamina |
| --- | --- | --- |
| ARTMAP eq 36 (1.12.315 eq 36, p.583; S07 §4.3) | trigger when |x^ab| < rho |y^b| | not built |
| ARTMAP eq 39 (1.12.315 eq 39, p.584; S07 §4.3) | r_a = 1 when rho_a |a| - |x^a| > 0 | not built |
| ARTMAP eq 40 (1.12.315 eq 40, p.584; S07 §4.3) | d rho_a/dt = (rho_bar_a - rho_a) + gamma R r^c_a, gamma >> 1; no epsilon printed | not built. gamma has only the bound >> 1; rho_bar_a has values in Table 2 (0 and 0.7, p.572) (S07 §5.1) |
| Fuzzy ARTMAP eq 35 (1.89.35 eq 35, p.704; S07 §4.3) | |x^ab| < rho_ab |y^b| | not built. The IJCNN version (1.12.254) prints the map field in words only (S06 §9.2) |
| Fuzzy ARTMAP eq 36 (1.89.35 eq 36, p.704; S07 §4.3) | rho_a raised to slightly above |A ^ w_J| / |A|; increment epsilon not printed | not built. The check on ARTMAP eq 40 (S07 §4.3) |
| iSTART (1.12.396, Fig 3 p.20, p.18; S07 §5.1) | vigilance fixed high; no numeric value except 0.5 and 0.8 in Fig 3 | not built. A parameter setting of ART, not a reset law (S07 §2) |
| ARTSCAN eq 38 (1.12.392 eq 38; S06 §4.5) | rho = (1 - Psi) 0.85 + Psi (match + 0.0001), with Psi(x) = 1 for x >= 0 as printed | not built. The printed Psi leaves the 0.85 baseline unused at R_WHAT = 0 (S06 §4.5, §9.1) |
| ART 1 vigilance from environmental feedback (1.89.21 §10; S07 §4.3) | discrete raise, no law | not built |

Recommended form [inferred, S07 §4.3]: build match tracking from ARTMAP eq 40, because it is the only printed continuous law. Its gamma has no printed number, and the ARTMAP form is for the map field, not a single category. Fuzzy ARTMAP eq 36 is its discrete limit and the check on it. The vigilance and tracking constants are unprinted (S07 §5.2), and the record of their calibration belongs with the build's RDR (S07 §10 item 5). The Fuzzy ARTMAP results of S07 §7 depend on match tracking, and a build without it cannot reproduce them (S07 §7).

ACh is the one neuromodulator in the match path. In SMART it gates the layer 5 AHP through eq 28 (1.12.348 eq 28, p.30), with tau_r = 5 ms and tau_f = 6 ms, and has no vigilance or match variable (S07 §4.3; S14 §4.9, eq 28). SMART's vigilance appears only in words (1.12.348 §2.8, pp.21-22; S07 §4.3). So ACh is a gain on the AHP in the printed model, not a threshold, and the build should not read it as vigilance (S07 §6).

## 6. Learning and search parts for the build

The parts the build needs, with their status and the locators. The list is the learning and search parts only.

### 6.1 Parts that exist

| Part | Class (file) | Form | Status |
| --- | --- | --- | --- |
| Instar, KG14 eq 12 and LIST PARSE eq 6 | `InstarLaw` (`pathway/InstarLaw.java`) | §1.1 | KG14 eq 12 built-at-print; LIST PARSE eq 6 built-with-departures, the gate of the rectified activity (S08 §8) |
| Outstar, LIST PARSE eq 8 | `OutstarLaw` (`pathway/OutstarLaw.java`) | §1.2 | built-with-departures: the rectified gate (S08 §8) |
| Habituative gate, KG14 eq 7 | `Habituated`, `GateSet` (`pathway/GateSet.java:35-43`), `Kernels.habituativeRate` (`kernel/Kernels.java:46`) | §1.4 | built-at-print |
| Hill signal | `Kernels.hill` (`kernel/Kernels.java:66-75`), `Hill` record (`pathway/Hill.java:19`), requires n >= 1 | S15 §4.2 | built. n = 0 is a threshold-linear or identity Signal (`kernel/Signal.java:5-6`), applied by `Kernels.rectified`; `Kernels.hill` with n = 0 is not reached by any Signal (§1.2) |
| Fuzzy AND overlap match | `MatchKind` OVERLAP (`match/MatchKind.java:9-14`), `MatchReset.matchOf` (`MatchReset.java:300-310`) | §3.1 | built-with-departures |
| Chunk gate and decay | `MatchReset.step` (`MatchReset.java:258, 265-266`) | §4 | built-with-departures; engineered psi, tauA, inputHalf, kappa, lambda, iota (`MatchParams.java:47-50`) |
| Identity match and tags | `IdentityTags` (`match/IdentityTags.java:49`), IDENTITY kind (`MatchReset.java:285-287`) | §2.3 | built-with-departures; engineered (RDR-100) |
| Commitment, fast commit and blend | `Commitment` (`match/Commitment.java`), `CommitParams` (`match/CommitParams.java:12-16`) | §3.2 | built-with-departures; engineered |
| Chunk search | `SearchLearner` (`match/SearchLearner.java`) | §3.3 | built-with-departures; SHUT and RESET counts are engineered |
| Shunt and rectified terms | `Kernels.shuntRate` (`kernel/Kernels.java:29`), `Kernels.rectified` (`kernel/Kernels.java:60`) | S15 §3 | built |
| LAMINART attention path | `LaminartCircuit`, `LaminartCore5Cg4.OPTIONS` | §3.1 | built-with-departures (S07 §8, S14 §8.2) |

### 6.2 Gaps

Each gap names the printed law it would host and the locator. The gaps are the parts a build needs that the kit does not have.

| Gap | Printed law (locator) | Needed part | Note |
| --- | --- | --- | --- |
| Linear gate for outstar and instar | 1976 eqs 6 and 11 (1.12.278 eq 6, 1.12.286 eq 11); DIRECT eqs 14, 21 (1.89.2); MOTIVATOR eqs 6, 7 (1.12.395) | a gate kind that is linear in its source, with no Hill | OutstarLaw and InstarLaw reject n below 1 (`OutstarLaw.java:68-69`, `InstarLaw.java:79-80`) |
| Threshold-linear gate with divisor | navigation eqs 8, 13 (1.12.357 eqs 7, 8, 13; S12 §8.1) | a threshold-linear learning gate with the factor 1/(1 - Gamma) | no kit gate; `Signal.thresholdLinear` has no divisor (S15 §9 item 16) |
| Pre and post product gate | ARTSCAN eqs 46 to 48 (1.12.392 §3; S06 §4.3) | a learning law gated by the product of a presynaptic and a postsynaptic term | not in the kit |
| Target other than the item activity | ART 2 eq 17 (1.89.25); pARTSCAN eq 22 (1.12.501) | an instar with a target p_i, and an outstar with a computed target slab f(O) | S06 §4.2 |
| Threshold laws | dART eqs 36 and 48 (1.89.23 §3; S06 §4.6, S15 §4.3) | a threshold-law term type with the synaptic threshold tau | new term type; S15 §4.3 |
| Dopamine-gated LTM | MOTIVATOR eqs 8, 9, 36 to 42, 44; BBG eqs 2, 13; TELOS eqs 52, 53, 55; nSTART eq 24 (§2.1) | a dopamine-gated outstar or instar with burst and dip | not built (S10 §8) |
| Ca-spike with depletion | MOTIVATOR eqs 25 to 27; BBG eqs 11, 12 (S10 §4, §8) | a state with threshold and depletion | not built (S10 §8) |
| Match tracking | ARTMAP eqs 36 to 40; Fuzzy ARTMAP eqs 35, 36 (§5) | rho_a raised by the map-field reset | not built (S07 §8) |
| Map field and inter-ART reset | Fuzzy ARTMAP eqs 34 to 36 (1.89.35); ARTMAP eq 36 | a second ART module and a map field | not built (S07 §8; S06 §9.2) |
| ART 2 F1 levels and L2 normalisation | ART 2 eqs 4 to 9 (1.89.25; S06 §3.1) | the three-level F1 with L2 norms | not built (S06 §8.2) |
| ART 3 transmitter pools and reset node | ART 3 eqs 1, 2, 9, 30 to 46 (1.89.22; S06 §3.2) | pools with release and inactivation | not built (S06 §8.2) |
| dART choice and dynamic weights | dART eqs 15 to 17, 26, 27, 29 to 35 (1.89.23; S06 §4.5) | CBD and CAM choice, depletion on the search time scale | not built (S06 §8.2) |
| Default ARTMAP 2 choice and match | eqs A7, A8, A10 (1.12.329; S06 §4.5) | the ARTSCENE classifier | not built (S06 §8.2) |
| SMART reset and ACh | SMART eqs 5 to 7, 28 (1.12.348 §4.9, p.28 to 30; S14 §4.9) | a burst reset to layer 5 and a habituated 6I to 4 path | not built (S14 §8.3); the spike-timed window (eq 6) is outside the kit's scope (DoR §5 gap 12). Its derivation is held: SMART eq 6 is 1.12.262 eq 14 with A = -10 per ms and C = -D/25 per ms. The SMART extract's eq 5 has the opposite sign of (w_high - w_low) and swaps the roles of f_G and f_N against 1.12.262 eq 22 [inferred from the SMART extract; the SMART print is not checked] (S07 §10 item 2) |
| ARTSCAN view integrator and shrouds | ARTSCAN eqs 36 to 42; pARTSCAN eqs 17 to 19 (S06 §4.3, §4.2) | the shroud-gated integrator and its reset | not built (S06 §8.2) |

### 6.3 Open choices for the build

Each choice has a recommended form where a subsystem document gives one, and the locator of the constant the choice depends on.

| Choice | Options (locator) | Recommendation and status |
| --- | --- | --- |
| Analog match | Fuzzy ART eq 6 (1.12.275); ARTPHONE eq 12 (1.12.311); SHAPE (engineered) | Fuzzy ART overlap, as built (S07 §4.1, §8) |
| Orienting form | ARTPHONE eqs 13, 14 with engineered s and tauA; ART 1 event eq 4 | ARTPHONE pair, with the time constant and input factor recorded as engineered (S07 §4.2) |
| Match tracking | ARTMAP eq 40 with gamma unprinted; Fuzzy ARTMAP eq 36 with epsilon unprinted | ARTMAP eq 40, calibrated (S07 §4.3, §5.2) |
| Instar competition h | LIST PARSE h1 = 2 (1.12.398 eq 6); KG14 h = 1 (1.12.330 eq 12) | No stated reason in either paper; choose and record (S08 §10 item 11) |
| Outstar for the view layer | pARTSCAN eq 22 (a unprinted; gate [U_i]+ and target f(O_j) printed, eq 23 for f); ARTSCAN eq 46 (double-gated instar) | pARTSCAN outstar, with only the rate a unprinted (1.12.501.md:81); the two forms are not interchangeable (S06 §4.6 recommendation, [inferred]) |
| Dopamine decay | MOTIVATOR eq 8 (B + D2) or eqs 36 to 41 (2 D2) | MOTIVATOR eq 8, with B unprinted (S10 §4, §10 item 2) |
| Teaching signal | START D (1.12.349) or nSTART A (1.12.381) for the Now Print | Choice follows S10 scope (S11 §10 item 5) |
| Instar with a teacher | KG14 supervised reset eq 11 with an identity tag (lamina) or a dopamine teacher (S10) | Lamina chooses the identity path (S07 §8) |
| ART 1 L and the d, h split | any d > h (kit); printed sets give L = 1 or 1/2 | The kit's d and h are free; choose d > h for L > 1 [inferred] (S15 §4.3; S06 §10 item 12) |
| Fuzzy ART slow recode | beta below 1 has no printed bound (1.12.275 §9) | Unprinted; lamina has fast commit engineered (S07 §5.2, §10 item 7) |
| Vigilance | fixed (lamina), tracked by ARTMAP eq 40, or high (iSTART) | Fixed in lamina; tracked is the one printed continuous form (S07 §5.2) |
| Analog norm | L1 (lamina) or L2 (ART 2 eqs 6, 9) | L1, as built; the departure is named (S06 §8.3) |
| Commitment | discrete ART 1 or Fuzzy ART rule; continuous k_J | Continuous k_J, engineered (S07 §8, S06 §8.1) |
| SearchLearner counts | SHUT = 0.05, RESET = 0.01 | Engineered counts with no printed source (S06 §8.1; S07 §8) |

## 7. Conflicts between documents, and with the design of record

Each conflict names both locators, what the held print or the code settles, and what remains for a decision.

| Item | Locators | What the print or code settles | What stays open |
| --- | --- | --- | --- |
| Hill exponent 0 | S15 §4.2 ("a Hill exponent of 0 gives the identity") against S12 §8.1 and `kernel/Kernels.java:66-75` | No conflict. A Signal with n = 0 is threshold-linear or identity (`kernel/Signal.java:5-6`), which is what S15 §4.2 describes. `Kernels.hill` with n = 0 returns u / (h2 + u), as S12 §8.1 says, but no Signal reaches it | The learning laws accept no linear or threshold-linear gate (§6.2) |
| Boardman citation | DoR §2.5 (MatchReset cites Boardman et al. 1997 for eqs 13, 14; the record dates the cited paper to 1999); S07 §9 item 1; S09 §9 item 15; S10 §8 | The eqs 13 and 14 are in Grossberg, Boardman and Cohen 1997 (1.12.311 eqs 13, 14, p.497). The 1999 PHONET paper (Boardman, Grossberg, Myers and Cohen, 1.12.585) has no eqs of that kind | Which paper the DoR's DOI (10.3758/bf03213112) resolves to is not checked here. The comments at `MatchReset.java:37, 47` and `MatchParams.java:6, 10` need the 1997 attribution |
| ART 1 L > 1 | S15 §4.3 and §9 item 18; S06 §10 item 12 ("no printed set reaches L > 1") | Agreed for the printed sets. The mapping L = d/h (S15 §4.3) gives L > 1 in the kit with d > h | Whether the kit should carry such a set (S15 owner) |
| DIRECT decay | S13 §8.2 and §10 item 3 (the kit's outstar lacks a decay); S15 §4.4 (the rescaling a2 = gamma delta, Y = r / delta) | The rescaling is exact. The linear gate is the gap, not the decay (§1.2) | Whether a linear gate kind is added |
| nSTART outstar | S10 §4 (eq 24 as 2 g(-z + 2N)) and S10 §8 (linear sampling gates); S11 §4.3 ("form changed") | The eq 24 form is OutstarLaw's shape if g is a Hill of a rectified source. The extracts do not define g | The definition of g |
| ART 2 eqs 16 and 17 | S06 §3.1 and §4.6 (top-down and bottom-up instar-type); S15 §4.3 and §4.4 (instar and outstar, different laws) | Same right-hand side, so one law with two index orders [inferred] | Whether the build labels them as one law |
| Lamina MatchReset gate | DoR §5 gap 3 (`gate[j] += dt (kappa a h (1 - R) - lambda R)`) and S07 §8 (same gate) | Agree | None |
| InstarLaw citation | InstarLaw.java:10 ("KG14 eq 12, p. 11"); S08 §9; S09 §9 item 14; S15 §9 item 10 | Eq 12 is on p.12. The comment is wrong | Comment fix |
| Shunt D | ART 2 eq 1 (free D on the inhibitory x term) against `Kernels.shuntRate` (D = 1) | The kit hardcodes D = 1 (S15 §9 item 15), and a D above 0 folds by Rule F3 (S15 §4.1) | Whether any circuit needs D = 0 on a `Layer4` or `Layer6` population, where neither Rule F3 nor Rule F1 applies (S15 §8) |
| Commitment placement | DoR §2.4 (commitment is instar-shaped, outside InstarLaw), S06 §8.1 (fast-commit term is instar-type), `Commitment` class comment (a wrapper) | Agree | None |
| Kahan outstar | DoR §2.4 (ListStore outstar is Kahan-compensated), S08 §8 (time mean rule differs from eq 8 endpoint, RDR-102 erratum) | Both true: the arithmetic is compensated and the rule is engineered | None |

Where the design of record (DoR) and the subsystem documents disagree on a fact in this part, the Boardman item is the only one. The DoR's section 2.4 and section 5 gap 9 hold on the code, and the DoR's section 2.5 is the one that needs a comment fix. The DoR is not edited by this part.

## 8. Build needs, in order

The build needs the following learning and search parts. §6.1 lists the ones that exist. Of the rest, four are needed before a build can claim the printed ART 2 or ARTMAP results: the linear gate kind (for the outstar of the view layer, pARTSCAN eq 22, and for DIRECT), match tracking with its map field (for the ARTMAP and Fuzzy ARTMAP results of S07 §7), the ART 2 F1 levels (for the ART 2 results of S06 §7), and the dopamine-gated LTM with the burst and dip (for MOTIVATOR and BBG, S10 §4). The remaining gaps in §6.2 are needed by circuits the build may not reach first (ARTSCAN shrouds, dART, ART 3, ARTSCENE, SMART reset, the Ca spike).

Each open choice in §6.3 needs a recorded decision in the build's RDR before the choice is made in code. Where a choice depends on an unprinted constant (vigilance values, the match-tracking gamma, the dopamine base rate B, the instar h, the pARTSCAN rate a, the nSTART gate g, the START teaching signal), the calibration record is the source, and no held paper supplies it (S06 §5.3, S07 §5.2, S10 §5, S11 §5.4).

The Hill-exponent claim in S15 §4.2 stands. The one document change is the MatchReset attribution in the design record's §2.5. The gap a build must close is the learning gate: the instar and outstar laws accept no linear or threshold-linear gate (§6.2).
