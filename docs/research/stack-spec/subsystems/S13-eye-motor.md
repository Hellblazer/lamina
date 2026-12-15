# S13 eye-motor: VITE, LIST PARSE motor side, DIRECT and AVITEWRITE

Round 2 subsystem document. Built from the round 1 reader report (`spec-r1-S13-eye-motor-2026-12-15`, parts 1 to 3, and its erratum, collection art-architecture) and the paper extracts in `papers/`, each read whole: `papers/1.12.367.md`, `papers/1.89.34.md`, `papers/1.12.327.md`, `papers/1.12.394.md`, `papers/1.12.455.md`, `papers/1.12.398.md`, `papers/1.89.2.md`, `papers/1.12.319.md`, `papers/1.12.368.md`, `papers/1.12.404.md`, `papers/1.12.332.md`, `papers/1.12.373.md`, `papers/1.12.351.md`, `papers/1.12.341.md`, `papers/1.12.527.md`, `papers/1.12.379.md`, `papers/1.12.499.md` (17 extracts). `papers/1.12.388.md` (TELOS) was read whole, eqs 1 to 56 from the renders. Locators of the form `papers/<tumbler>.md §n` point to an extract's section; printed page and equation numbers are the paper's own. Claims marked [inferred] are the writer's reading, not a printed statement. Claims marked [excerpt] rest on a figure axis or a caption read from the extract.

## 1. Scope

S13 covers how a movement is generated and carried out. Three model families are in scope: the Vector Integration To Endpoint (VITE) trajectory generator and its descendants (`papers/1.12.363.md` eqs 2 to 9, the equation of record; `papers/1.12.367.md` eqs 109 to 110; `papers/1.89.34.md` Fig 2); the LIST PARSE motor side, which uses the same present-position integrator inside a sequence model (`papers/1.12.455.md` eqs 16 to 22; `papers/1.12.398.md` eqs 15 to 21); and DIRECT and AVITEWRITE, which learn the mapping from target to motor command (`papers/1.89.2.md` eqs 9 to 21; `papers/1.12.319.md` eqs 1 to 8). The saccade generator, the superior colliculus and the frontal eye field (SC and FEF) are also in S13's brief. No held extract prints their equations under a source that can carry them: the saccade-generator content that the brief attributes to Kuperstein 1986 rests on a paper that is not held (section 10).

Cerebellar learning and the fixation and reaching models in the scope line are not treated here beyond the DIRECT and AVITEWRITE equations above.

Boundaries: the list parse plan selection and working memory belong to the list parse subsystem; the spectral grid and place code that the reaching target feeds is S12 (`papers/1.12.341.md §5.2`); the remapping of retinal targets in 3D ARTSCAN is in `papers/1.12.527.md` and is cited only for its target signal.

## 2. Model lineage

| Order | Model (paper, tumbler) | What it adds | Status in this stack |
| --- | --- | --- | --- |
| 1 | Bullock and Grossberg 1988, Psychological Review 95(1), 49-90 (VITE and PUP; 1.12.363) | The VITE trajectory generator with the GO function g(t) = t^n / (beta^n + gamma t^n) (eq 6), the closed-form solutions of Appendix A, the duration-invariance identity (Appendix B), the PUP circuit (Appendix C), and the fits of Tables 1 to 3. | Held. The equation of record for VITE (section 4.2). Printed alpha = 30, n = 1.4, beta = 1, gamma = 0 in the Figure 18 to 25 captions. |
| 2 | Grossberg 1988, Nonlinear Neural Networks, Neural Networks 1(1) (1.12.367) | A survey. VITE in its eqs 109 to 110 (p.46), with the 560 ms movement caption on Figure 10, p.47. The 1988 Neural Networks paper is not the VITE paper. | Held. Prints neither alpha nor G(t); cited only as a second statement of the same two laws. |
| 3 | Bullock and Grossberg 1991, Human Movement Science 10, 3 to 53 (VITE and FLETE; catalog 1.89.34, titled "Grossberg and Kuperstein 1986") | VITE in Figure 2 (p.13): dV_i/dt = alpha(-V_i + T_i - P_i), dP_i/dt = [V_i]+ G. FLETE, the force-length-tension equivalent, in eqs 1 to 27. | Held as scanned OCR. Cited for VITE and FLETE only. Its catalog title is wrong; see section 9. |
| 4 | Grossberg 2020, Frontiers in Neurorobotics 14:36 (1.12.327) | VITE in prose: D = T - P, [D]+ thresholded, P integrated by [D]+ G "until P equals T" (p.18); simulation in Fig 13 (p.20). | Held. No equations or constants for VITE. |
| 5 | Grossberg 2021, Conscious MIND Resonant BRAIN, chapter 12 (1.12.394) | VITE in prose with [D]+ = max(D, 0) (p.408). Fig 12.5 gives G and dP/dt traces. | Held. No VITE equation printed; the Fig 12.5 readings are [excerpt]. |
| 6 | Grossberg and Pearson 2006, TR-06-002, LIST PARSE (1.12.455) | The VITE present-position integrator inside LIST PARSE, with a linear difference stage D. The motor equations are numbered 16 to 22 in print (target T at 16, rehearsal R at 22). TR-08-002 (1.12.398) numbers the same equations 15 to 21. Rate estimators A and B and the rehearsal stage R. | Held. Printed constants. |
| 7 | Grossberg and Pearson 2008, TR-08-002, LIST PARSE (1.12.398) | The same motor equations, numbered 15 to 21. Its catalog entry names Psychological Review 2008. | Held. Printed constants. The text matches 1.12.455 except for numbering. Recommended for citation of the motor side (section 4). |
| 8 | Bullock, Grossberg and Guenther 1992, DIRECT (TR CAS/CNS-92-025; 1.89.2) | Target-to-motor learning by outstars, with the GO signal proposed but not modelled (p.13, Fig 2b). | Held. Catalog year 0 and no author; the author line comes from the extract. |
| 9 | Paine, Grossberg and Van Gemmert 2004, AVITEWRITE (1.12.319) | Handwriting trajectory generation with a learned spectral gain and a GO signal. | Held. Grossberg and Paine 2000 is not held. |

The round 1 report's a = 30, n = 1.4 and the 560 ms Figure 19 are in the Bullock and Grossberg 1988 paper (item 1): the Figure 19 caption, p.73, prints both (`papers/1.12.363.md` §4 and §6). The held 1991 print (item 3) has neither constant. The 1988 Neural Networks survey (item 2) prints the 560 ms movement only, as Figure 10, p.47.

## 3. Circuit

VITE has four variables: the target T, the difference vector V, the present position P and the GO signal G. The difference vector drives P through the gate [V]+ and G. In LIST PARSE the same roles are held by the target trace T (eq 15), the difference D (eq 16), the present position P (eq 17) and a gate G (eq 18). In the LIST PARSE form G is a state variable driven by a volitional signal V_m, not an external GO(t) as in VITE (`papers/1.12.455.md` eqs 18 to 19; `papers/1.12.398.md` eq 18).

| Population | Symbol (LIST PARSE) | Symbol (VITE) | Driven by | Projects to | Equation |
| --- | --- | --- | --- | --- | --- |
| Target trace | T | T | Plan selection S through [S - .5]+ | D | 15 (1.12.398) |
| Difference | D | V | [T]+ and -P | P through [D]+ | 16 (1.12.398); eq 2 (1.12.363) |
| Present position | P | P | [D]+ times G | Read out as the movement | 17 (1.12.398); eq 3 (1.12.363) |
| Gate | G | G(t) = G0 g(t) | V_m (LIST PARSE); GO chain eqs 7 to 9 (VITE) | Scales the velocity of P, A and B | 18 (1.12.398); eqs 5 to 6 (1.12.363) |
| Rate estimators | A, B | none | G sum over items of [D]+ | R | 19, 20 (1.12.398) |
| Rehearsal | R | none | V_m and 10(B - A) | Not modelled further | 21 (1.12.398) |
| DIRECT target-motor | t_i, m_i, r_i, z, a | none | Target and motor difference | Outstar weights z | 9, 13 to 15, 21 (1.89.2) |
| AVITEWRITE spectral gain | g_i, z, G | none | Velocity and gain terms | PPV and the outflow | 2, 3, 7, 8 (1.12.319) |

## 4. Equations of record

### 4.1 Recommended form for the motor side

The LIST PARSE motor side in TR-08-002 is the recommended form for citation, because it prints every constant that lamina uses and the extract confirms the equations match the TR-06-002 print (`papers/1.12.398.md`; `papers/1.12.455.md` §11). The form is written here with the TR-08-002 numbers.

| Eq | As printed (1.12.398) | Note |
| --- | --- | --- |
| 15 | dT_i/dt = -.5 T_i + (1 - T_i) 100 [S_i - .5]+ | Shunting, decay .5, drive 100, threshold .5. |
| 16 | dD_i/dt = -D_i + [T_i]+ - P_i | Linear in D. The TR-06-002 print gives this as eq 17. |
| 17 | dP_i/dt = [D_i]+ G | No decay and no saturation. The TR-06-002 print gives this as eq 18. |
| 18 | dG/dt = -G + V_m | Gate driven by the volitional signal. |
| 19 | dA/dt = phi [-.1 A + G sum_i [D_i]+], phi = 3 | Rate estimator. |
| 20 | dB/dt = theta [-.1 B + G sum_i [D_i]+], theta = 1 | Rate estimator. |
| 21 | dR/dt = -R + V_m + 10 (B - A) | Rehearsal. |

The equation of record for VITE is Bullock and Grossberg 1988 (`papers/1.12.363.md`): eq 2 dV/dt = alpha(-V + T - P) (p.70); eq 3 dP/dt = G(t)[V]+ (p.70); eq 4 [V]+ = max(V, 0); eq 5 G(t) = G0 g(t) (p.70); eq 6 g(t) = t^n / (beta^n + gamma t^n) for t >= 0 and 0 for t < 0 (p.71); eqs 7 to 9 the GO chain G0(t) step, dG1/dt = -A G1 + (B - G1) G0(t), dG2/dt = -A G2 + (B - G2) G1 (p.74). The 1988 Nonlinear Neural Networks survey (1.12.367 eqs 109 to 110, p.46) and the 1991 Figure 2 form (`papers/1.89.34.md` p.13) state the same two laws and differ only in how G is written. [inferred]

### 4.2 Lineage table: the VITE difference and present-position laws

| Source | Difference law | Present-position law | Constants printed |
| --- | --- | --- | --- |
| 1.12.363 eqs 2 to 3, p.70 (1988, equation of record) | dV/dt = alpha(-V + T - P) | dP/dt = G(t)[V]+, G(t) = G0 g(t) (eqs 5 to 6) | alpha = 30, n = 1.4, beta = 1, gamma = 0 in the captions (section 5.2) |
| 1.12.367 eqs 109 to 110, p.46 (1988 survey) | d/dt V_i = alpha(-V_i + T_i - P_i) | d/dt P_i = G[V_i]+ | alpha not printed; G(t) not printed |
| 1.89.34 Fig 2, p.13 (1991) | dV_i/dt = alpha(-V_i + T_i - P_i) | dP_i/dt = [V_i]+ G | alpha not printed in the OCR text |
| 1.12.327 p.18 (2020) | D = T - P (prose) | dP/dt = [D]+ G, integrated until P equals T (prose) | none |
| 1.12.394 p.408 (2021) | [D]+ = max(D, 0) (prose) | integrated by P until P equals T (prose) | none; Fig 12.5 readings [excerpt] |
| 1.12.398 eqs 16, 17 (2008) | dD/dt = -D + [T]+ - P | dP/dt = [D]+ G | Not applicable: LIST PARSE gives its own constants (section 5) |

The 1988, 1991 and 1988-survey difference laws are identical in form. The LIST PARSE difference law (eq 16) has coefficient 1 on D and on P, so it is the VITE law with alpha = 1 and a different drive (T rectified, with no G-scaled gate on the input). Lamina implements that LIST PARSE law (section 8), not the VITE law with alpha = 30. Overshoot in VITE is set by the ratio 4 G0 / alpha (section 4.5).

### 4.3 Lineage table: the GO signal

| Source | Form of G | Printed time course |
| --- | --- | --- |
| 1.12.363 eqs 5 to 6 (1988, equation of record) | G(t) = G0 g(t), g(t) = t^n / (beta^n + gamma t^n); G0 in {10, 20, 40, 80} for the staggered-onset runs (p.76) | Figure 19 caption (p.73) prints 560 ms for 20- and 60-unit movements with equal GO; Figure 18 movement is 1100 ms |
| 1.12.367 eq 110 and Fig 9b (1988 survey) | G(t), not printed | Figure 10 caption (p.47): 560 ms, as a caption |
| 1.89.34 Fig 2 (1991) | G, not printed | none |
| 1.12.398 eq 18 (2008) | dG/dt = -G + V_m | Driven by volition, time course set by the decay of eq 18 |

### 4.4 DIRECT and AVITEWRITE

DIRECT (`papers/1.89.2.md`): eq 9 is d_i = t_i - m_i, the target minus the motor difference (DV_s). Eq 13 is r_i = x_i + sum_k c_k z_ki. Eq 14 is dz/dt = gamma c_k (-delta z + r), with gamma = 1 and delta = 0.2. Eq 15 is da/dt = epsilon (r^E - r^I), epsilon = 0.25. Eq 21 is dZ/dt = eta j_k (-kappa Z + m), eta = 1 and kappa = 0.2. The GO signal is proposed in the text (p.13, Fig 2b) and not modelled. Eqs 14 and 21 are outstars with a decay term of their own. [inferred] The lamina outstar law has no separate decay, so it matches these only at decay 1 (section 8).

AVITEWRITE (`papers/1.12.319.md`): eq 1 is DV_vis with mu1 = 1, mu2 = 0.25, eps = 0.001. Eq 2 is a power-law spectral gain g_i = gamma (t - (i - 1) dt)^2 (B - (...)^2.9) with gamma = 0.0136, B = 25 and dt = 0.06; Table 3 gives dt = 0.055. The gain is a power law, not a Gaussian (see section 9). Eq 3 is dz/dt with alpha_z = 0.3 and alpha = 0.08 printed. Eq 6 sets S = 0.3. Eq 7 is dPPV/dt = DV_S times GO. Eq 8 is dG/dt = gamma1 (-G + J) with J = 20 and gamma1 = 8.

### 4.5 Closed forms and overshoot (1.12.363 Appendix A)

With V(0) = 0 and T, P(0) fixed, the paper gives the GO-gated velocity g(t) of P as eqs A8 to A10 (p.87). Overshoot direction is settled by the closed forms: A11 (p.87) gives monotone approach when alpha > 4G; A13 gives the critical case alpha = 4G; A14 (p.88) gives an oscillatory, overshooting g when alpha < 4G, so that P passes T and then stops (A15 gives the movement time 2 pi / sqrt(4 alpha G - alpha^2)). Eq 12 states the same condition: "valid when 4 G0 > alpha" (p.81), with the overshoot E = (T(0) - P(0)) exp(-alpha MT / 2). Overshoot occurs when 4 G0 > alpha. [excerpt] This settles the round 1 erratum item that left the direction unverified.

## 5. Parameters

### 5.1 Printed constants of the LIST PARSE motor side (1.12.398, with 1.12.455 for the TR-06-002 numbering)

| Constant | Printed value | Equation | Locator |
| --- | --- | --- | --- |
| T decay | .5 | 15 | `papers/1.12.398.md` eq 15 |
| T drive | 100 | 15 | same |
| T threshold | .5 | 15 | same |
| D decay | 1 (the -D term) | 16 | same |
| P decay | 0 (no decay) | 17 | same |
| G decay | 1 (the -G term) | 18 | same |
| phi (A rate) | 3 | 19 | same |
| theta (B rate) | 1 | 20 | same |
| Rate estimator decay | .1 | 19, 20 | same |
| Rehearsal gain | 10 | 21 | same |

The TR-06-002 print of eqs 16 to 22 has the same values (`papers/1.12.455.md` eqs 16 to 22, PDF pages 80 to 86, printed pages 78 to 84).

### 5.2 VITE constants

The equation of record's constants are printed in the figure captions of `papers/1.12.363.md` §4 (the printed table there gives the locators): alpha = 30 and n = 1.4 in the Figure 18, 19, 20, 23 and 25 captions (pp.72 to 81); beta = 1 and gamma = 0 in the same captions; gamma = 1 with beta = 1 and n = 1 for the slower-than-linear case of Figure 21 (p.75). G0 takes the values 10, 20, 40 and 80 in the staggered-onset runs (p.76). The paper's chosen values, not fitted values, except the Table 3 best fit (p.82, "searched for values of T(0) - P(0)"). The 1991 and 1988-survey prints do not carry these constants; 1.12.327 and 1.12.394 give no VITE constants. The printed time values are 1100 ms (Figure 18), 560 ms for 20- and 60-unit movements (Figure 19, p.73), and the Table 3 durations .554 and .692 s (p.82).

### 5.3 DIRECT and AVITEWRITE constants

DIRECT: gamma = 1, delta = 0.2, epsilon = 0.25, eta = 1, kappa = 0.2 (`papers/1.89.2.md` eqs 14, 15, 21). AVITEWRITE: mu1 = 1, mu2 = 0.25, eps = 0.001, gamma = 0.0136, B = 25, dt = 0.06, alpha_z = 0.3, alpha = 0.08, S = 0.3, gamma1 = 8, J = 20 (`papers/1.12.319.md` eqs 1 to 8).

### 5.4 Unprinted quantities a build would need

The time step and integrator of the 1988 simulations; the GO amplitude for Table 1, alpha for Table 2, G0 and T(0) - P(0) for Table 3 (all unprinted, section 9 of 1.12.363); the readout interval of VITE+; the FLETE gain learning rate epsilon of 1.89.34 eq 20 (unprinted in the OCR text); the DIRECT GO signal; and the AVITEWRITE value of dt in the text versus Table 3 (0.06 and 0.055).

### 5.5 Saccade thresholds in TELOS and lisTELOS

TELOS (1.12.388, read whole) prints 0.6 as the threshold on the SC burst variable S_xy in the postsaccadic cell, eq 26 (p.26; table row p.26 and p.18). The same 0.6 appears as the threshold on layer Vb output in the inhibition of eqs 18 and 25. TELOS prints 0.25 as the SC-to-FEF threshold (eq 15, p.26) and 0.4 as the SC corollary threshold in eq 22 (p.17). Its 0.3 is the visual onset threshold of t^on (eq 2 text, p.12) and the SNr threshold in the SC burst cell (eq 11). lisTELOS (1.12.404) prints a saccade threshold of 0.3 (eqs 32 and 48; §2.6 p.15, §4.2 p.36, §4.11 p.47). These are different quantities in different models, and no held paper reconciles them. A lisTELOS build takes 0.3 from 1.12.404, not from TELOS.

## 6. Interfaces

The LIST PARSE motor side takes two inputs: the plan selection S, which sets the target trace T through eq 15, and the volitional signal V_m, which drives G (eq 18) and R (eq 21). The lamina input is the volition write `setVolition` (`src/main/java/com/hellblazer/lamina/cortical/listparse/ListParseMotorCircuit.java:139`). Its outputs are P (the movement) and the rehearsal R.

The VITE interface (`papers/1.12.363.md` §7) is the target-position command T(t) (eq 2, driving), the present-position command P(t) fed back with a negative sign (eq 2), and the GO signal G(t) multiplying [V]+ (eqs 3 and 5). G is built in the chain of eqs 7 to 9 or from eq 6. The paper also gives the PUP inflow path (Appendix C) and the intermodal learning gate (section 14, Figure 14). The saccade-generator GO signal is the Kuperstein 1986 content of section 10.

DIRECT takes the target t_i and the motor difference m_i and writes the outstar weights z; its output is the motor command r_i (eq 13). The GO signal is not modelled.

The 3D ARTSCAN target signal P is one-hot in eq 66 (`papers/1.12.527.md` eq 66). Its remapping gain fields (eqs 28, 42, 48, 56) use Gaussian kernels; no FEF or LIP receptive field is modelled. [excerpt]

## 7. Results as acceptance targets

| Result | Source and locator | Use |
| --- | --- | --- |
| 20 and 60 unit movements with equal GO signals take 560 ms, with velocity profiles rescaled after rescaling | `papers/1.12.367.md` Figure 10, p.47 (caption) | Acceptance target for a VITE duration-invariance test. The caption is the only printed time. |
| Saccadic error correction over 100 trials before and after learning; linear learning function | `papers/1.12.367.md` Figure 15, p.52 | Acceptance target for the learned gain. Not reproduced in any held extract's numbers. |
| List intervals of 4.1 to 4.4 units against the printed form's 6.7 to 9.4 | `src/main/java/com/hellblazer/lamina/cortical/listparse/MotorParams.java:15` to `:21` cites Figure 15 of the list parse paper | Target for the engineered rate decay. Lamina reads it from the code comment, not from the extract. |
| Saccade latencies: gap 500 ms 64 ms, gap 0 137 ms, overlap 137 ms, memory-guided 256 ms | `papers/1.12.379.md` Figure 13 (reprinted from Silver et al. 2011, p.30) | Target for the lisTELOS timing. Not a VITE result. |
| 20 and 60 unit movements of 560 ms with equal GO and superimposable profiles after rescaling | `papers/1.12.363.md` Figure 19, p.73 (caption) | Acceptance target for the VITE duration-invariance test. Appendix B eq B15 is the analytic counterpart. |
| Woodworth's law, Table 1 (fixed MT .56; errors .084, .170, .349, .700 at distances 10, 20, 40, 80) | `papers/1.12.363.md` Table 1, p.81 | Acceptance target; the GO amplitude is unprinted. |
| Fitts's law, Table 2 (error .057 to .059 as distance doubles from 2 to 64; MT .39 to .91) | `papers/1.12.363.md` Table 2, p.81 | Acceptance target; alpha is unprinted. |
| Velocity symmetry ratio .40, .45, .49 for slow, medium, fast 20-unit movements (Figure 20C); .44 to .50 for the sigmoid GO series | `papers/1.12.363.md` Figure 20, p.74; text p.74 | Acceptance target. |
| Target switch peak velocity 235 against 102 when G has grown 300 ms before the switch (ratio 2.3); the text says "up to a factor of 3" | `papers/1.12.363.md` Figure 23, p.77 | The printed pair gives 2.3, not 3. |
| Peak acceleration (degrees per s^2) for 20 and 60 degree movements: minimum-jerk 376 and 722; VITE 394 and 854 | `papers/1.12.363.md` Table 3, p.82 | Acceptance target. The Bizzi et al. column is blank in the render. |
| 369 plus or minus 10 ms and 376 plus or minus 9 ms | `papers/1.12.351.md` §2.13, p.211 | Mapping to a task is ambiguous (section 9). |

The round 1 report's Table 1 and Table 2 (Woodworth and Fitts) values were checked against 1.12.363 and match the print. The TELOS reaction-time Table 3 is printed in 1.12.388 itself (p.49: saccade 79, overlap 55, gap 163, delay 233, choice 210 ms). The prose timings differ (1.12.388 section 10, question 3). It is not a VITE result and is not compared here.

## 8. lamina status

The source files named below were read in this pass. The line numbers are from those reads.

| Model term | lamina location | Match or departure |
| --- | --- | --- |
| P: dP_i/dt = [D_i]+ G | `listparse/PresentPosition.java:46` to `:54`; step is `next = cur + dt * (Kernels.rectified(cur[dAt+base], 0, 0) * cur[gAt+b])` | Form matches eq 17 of 1.12.398. Rectification is max(x, 0) (`kernel/Kernels.java:60`). G is read per batch member, as a scalar. No decay, as printed. Javadoc cites Grossberg and Pearson 2008, A.7, eq 17. |
| D: dD_i/dt = -D_i + [T_i]+ - P_i | `ListParseMotorCircuit.java:99` to `:100`: `leaky` with decay 1, ceiling 1, timeScale 1, e = 0, drives `Rectified(1, T, 0)` and `Linear(-1, P)` | Matches eq 16. The e = 0 form is additive (`layer/Shunt.java:5` to `:12`). |
| T: dT_i/dt = -.5 T + (1 - T) 100 [S - .5]+ | `ListParseMotorCircuit.java:91` to `:92`: `leaky` with decay T_DECAY = .5, e = 1, drive `Rectified(T_DRIVE = 100, S, S_THRESHOLD = .5)` | Matches eq 15 at the printed constants. |
| G: dG/dt = -G + V_m | `ListParseMotorCircuit.java:102` | Matches eq 18. G is a state variable, as in LIST PARSE, not an external GO(t) as in VITE. |
| A, B: rate estimators with phi = 3, theta = 1 | `ListParseMotorCircuit.java:104` to `:105`: timeScale 1/PHI and 1/THETA, decay `params.rateDecay()` | Matches eqs 19 and 20 at the printed decay .1. Under `MotorParams.working()` the decay is 1 (departure, section 8.1). |
| R: dR/dt = -R + V_m + 10 (B - A) | `ListParseMotorCircuit.java:106` to `:109` | Matches eq 21. |
| Shunting form | `kernel/Kernels.java:29` to `:31`: `-decay x + (ceiling - e x) p - (x + floor) q` | Matches the shunting form of eq 15. |
| VITE alpha = 30 (eq 2 of 1.12.363) | No VITE class. The D stage runs at rate 1 (decay 1, ceiling 1, timeScale 1, `ListParseMotorCircuit.java:99`) | Departure. Lamina's D stage follows LIST PARSE (1.12.398 eq 16), which has coefficient 1, not the VITE alpha of 30. The VITE law at alpha = 30 is not implemented. |
| VITE G(t) = G0 g(t) (eqs 5 to 6, 1.12.363) | Not implemented. G is the LIST PARSE state (`ListParseMotorCircuit.java:102`), driven by V_m | Departure. No code path implements eq 5 or eq 6. |
| Printed constants | `MotorParams.java:49` to `:95`: T_DECAY .5, T_DRIVE 100, PHI 3, THETA 1, REHEARSAL_GAIN 10, S_THRESHOLD .5, S_INHIBITION 20, F_DECAY .1, F3_EXPONENT 1.2, F3_HALF .8, F4_HALF .02, F5_THRESHOLD .165 | Each matches its printed value in 1.12.398 (the constants of eqs 9 to 21). Each is marked `engineering: printed value` in the code. |
| Printed record | `MotorParams.printed()` (`MotorParams.java:106` to `:108`): rate decay .1, gate exponent 2, IOR gain 100, trace gain 0, floor .5 | The printed circuit. |

### 8.1 Engineered departures

`MotorParams.engineered()` (`MotorParams.java:111` to `:113`) sets gate exponent 8 (`ENGINEERED_GATE_EXPONENT`, line 56), IOR trace gain 20 (line 58) and competition floor .4 (line 60). `MotorParams.working()` (`MotorParams.java:116` to `:118`) also sets rate decay 1 (line 50) in place of the printed .1. The code comments name each as an engineered departure with its reason. PERFORMANCE_LEVEL = .45 (line 84) is engineered and is not in the print. These are LIST PARSE departures, not VITE departures. They are listed here because the motor side is the VITE lineage's only executable form.

### 8.2 Missing terms

No VITE class, no PUP or HMI stage, no DIRECT, no AVITEWRITE, no FLETE, no SC or FEF, no LIP and no Renshaw stage exist under `src/main/java`. A case-sensitive search for `VITE` and for `vite` in the cortical package returned no Java match in this pass. The DIRECT outstar decay of eqs 14 and 21 has no lamina term; `OutstarLaw` lacks a separate decay [inferred from the class javadoc, body not read].

Lamina's rank drive gain is 7 against the printed 2 (`papers/1.12.404.md` §11). The code is `DRIVE_GAIN = 7f` at `src/main/java/com/hellblazer/lamina/cortical/listparse/RankParams.java:72`, marked engineering. That departure is in the rank stage, outside S13, and is recorded here only because it was seen in the extract.

## 9. Corrections and inconsistencies

1. The round 1 report's a = 30, n = 1.4 and 560 ms Figure 19 are correct for Bullock and Grossberg 1988 (`papers/1.12.363.md`, Figure 19 caption, p.73). The 1.12.367 survey carries the 560 ms movement only as Figure 10, p.47, and prints neither constant.
2. The round 1 erratum left the overshoot direction unverified. `papers/1.12.363.md` settles it: overshoot when 4 G0 > alpha (eq 12, p.81; A14, p.88).
3. `papers/1.89.34.md` is catalogued as "Grossberg and Kuperstein 1986". The PDF is Bullock and Grossberg 1991 (VITE and FLETE, Human Movement Science 10). The extract cites it only for VITE (Fig 2, p.13) and FLETE (eqs 1 to 27). Kuperstein 1986 is not held.
4. `papers/1.12.398.md` is catalogued as Psychological Review 2008. The PDF is TR-08-002. The TR-06-002 print (`papers/1.12.455.md`) has the same equations one number higher from eq 6 on. The code comments in `MotorParams.java` and `PresentPosition.java` use the TR-08-002 numbers.
5. `papers/1.12.394.md` gives switch timing of 100 and 30 ms in the text and 50 and 100 ms in the caption. [excerpt] The timing is unresolved.
6. `papers/1.12.367.md` §9 eq 49: the sign appears wrong. [inferred]
7. `papers/1.12.319.md` erratum: the printed alpha is 0.08 (eq 3), gamma is 0.0136 and B is 25. The round 1 erratum's statement about gamma and beta at 0.08 is wrong.
8. `papers/1.12.319.md` eq 2 is a power law, not a Gaussian. The S11 report's spectral form is wrong on this point.
9. `papers/1.89.2.md` has catalog year 0 and no author. The DIRECT constants are taken from the extract.
10. `papers/1.12.373.md` is the 2013 Neural Networks ART review, not the 2012 book.
11. `papers/1.12.332.md` eq 34 has no g_BG term. The gain switch is in the text, pp.1370 to 1371. The premise of the S13 question was wrong.
12. `papers/1.12.404.md` eq 12 upsilon has mean 1 and standard deviation 1, unclipped. The text does not clip it.
13. `papers/1.12.499.md` eq 42 gives W = .005 for the base value; the Figure 7 caption gives .04.
14. `papers/1.12.351.md` §2.13, p.211: the pair 369 plus or minus 10 ms and 376 plus or minus 9 ms does not map unambiguously to a task.

## 10. Open items

1. Kuperstein 1986 is not held. The saccade-generator, SC and FEF content that the brief attributes to it has no held source with equations. Its catalog entry should be added to the missing-papers list. Until it is found, no saccade-generator equation is recorded here.
2. SACCART has no printed equations in any held extract. `papers/1.12.368.md` p.605 and `papers/1.12.351.md` §4.4 state it in prose only.
3. The DIRECT outstar decay (eqs 14 and 21) has no lamina term. Whether `OutstarLaw` can take the decay is for the kit owner; the body of `OutstarLaw` was not read.
4. FLETE eq 20 leaves epsilon unprinted in the OCR text of `papers/1.89.34.md`.
5. Grossberg and Paine 2000 is not held, so the AVITEWRITE gain eq 2 has no second source.
6. A lamina VITE implementation at alpha = 30 with the eq 6 GO function is not in the code. Whether to build it is a decision for the owner of the lamina backlog; the closed forms (A11 to A19) and the duration identity (B15) are the acceptance tests.
7. The round 1 report's Tables 1 to 3 match the print: checked against 1.12.363 pp.81 to 82 (section 7).
8. The 1.12.332 gain switch (section 9, item 11) is in the motion subsystem's text and is recorded here only as a corrected premise.
