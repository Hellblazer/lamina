# S05 motion

Built from the paper extracts for 1.12.301, 1.12.332, 1.12.340, 1.12.376, 1.12.285, 1.12.382 and 1.12.384, each read whole in its extract. Locators are `papers/<tumbler>.md` section and equation, with printed page where the extract gives one. The round 1 reader report (`spec-r1-S05-motion-2026-12-15`) is cited only in section 9, where its claims are corrected. Code was checked directly for the kit terms named in section 8.

## 1. Scope

Terms used here. MT is the middle temporal area and MST the medial superior temporal area, both motion areas of primate cortex; V1 and V2 are the first and second visual areas; LIP is the lateral intraparietal area, where the decision stage of 1.12.332 sits. The aperture problem is that a local detector sees only the motion component perpendicular to an edge, so the true direction has to be pooled across space. Motion capture is the effect in which flickering dots take the direction of a grating seen through an aperture. FACADE is Grossberg's boundary and surface model of form perception; the form stream of 1.12.384 uses its depth-separated boundaries. ART (adaptive resonance theory) is Grossberg's model of matching learned templates against input; its feedback to MT is a prediction here. A shunting equation has the form dx/dt = -A x + (B - x) E - (C + x) F, so inputs act multiplicatively on the cell's range. A habituative gate is a transmitter z that depletes with use and recovers toward 1. The kit is lamina's cortical code in src/main/java/com/hellblazer/lamina/cortical.

This subsystem computes the direction and speed of image motion at each position and depth scale. Luminance transients drive directional cells; a short-range filter and a long-range filter pool them into MT directional cells; an MT and MST loop picks a winning direction, and the MST winner feeds back to MT as suppression of every other direction. The authors say this loop produces motion capture and resolves the aperture problem (1.12.382 s.1, p.13). The form stream adds depth-separated V2 boundaries to MT (1.12.384 eqs A14 and A15).

The subsystem also holds two stages that the README places beside it. The MST pursuit cells of 1.12.340 are kept here because they share the MT and MST populations; their pursuit command goes to S13. The LIP decision stage of 1.12.332 is kept here because it is the decision model for this motion stream; its saccade output goes to S13 and its gate comes from S10.

Neighbouring subsystems: input transients from S01; V2 boundary groupings from S02; depth scale as the output dimension to S04; attention as a gain from S06; the ART matching role of MST to MT feedback to S07, which is a prediction only; heading and optic flow to S12; pursuit and saccade commands to S13; laminar layer assignments from S14.

## 2. Model lineage

Order of publication. The rows marked "not held" are cited by held papers and have no document in the store; their content comes from the citing paper.

| Model | Tumbler | Year | What it added | Replaced or absorbed by |
| --- | --- | --- | --- | --- |
| Grossberg and Rudd, Motion BCS | not held | 1989, 1992 | Motion BCS and long-range apparent motion (1.12.376 p.301, p.305) | Stages restated in 1.12.382 (s.8, p.32 to p.33) |
| Francis and Grossberg; Baloch and Grossberg | not held | 1996, 1997 | First Formotion BCS, joined to FACADE boundaries; no feature tracking, no aperture problem (1.12.382 s.8) | 1.12.382 |
| Chey, Grossberg, Mingolla | not held | 1997 and 1998 (1.12.384 lists both with the same title and pages, Vision Research 38:2769 to 2786) | Transient cells, multi-scale self-similar threshold, speed tuning, plaids and the barber pole (1.12.382 s.8) | Stages in 1.12.382 and 1.12.384; not in the store |
| Baloch et al. | not held | 1998 (listed in 1.12.384; its text cites 1997) | ON and OFF cells in the input (1.12.382 s.8; 1.12.384 p.37, p.29) | Input of 1.12.384 |
| Viswanathan, Grossberg, Mingolla | not held | 1999 | Earlier version of 1.12.382 (1.12.382 p.3) | 1.12.382 |
| 1.12.382, Grossberg, Mingolla, Viswanathan | 1.12.382 | 2001 | Motion-only Formotion BCS: transient cells with habituative gate, directional interneurons, short-range filter, competition, squared long-range filter, MT and MST loop with top-down suppression (eqs A1 to A20). Store document is TR CAS/CNS-2000-004 | 1.12.384 adds the form system and changes constants; 1.12.332 uses the stages with other forms |
| 1.12.340, Pack, Grossberg, Mingolla | 1.12.340 | 2001 (front matter: April 2000, in press) | MT+ and MT- split, MSTv and MSTd opponent pursuit cells, efference copy (eqs 1 to 14) | No successor named (1.12.340 s.8) |
| 1.12.384, Berzhanskaya, Grossberg, Mingolla | 1.12.384 | 2007 | 3D FORMOTION: form system from V1 to V2, V2 to MT formotion selection, MT to V1 apical feedback, depth ratio rule (eqs A1 to A43); layers given in its text and Fig 7 | Cited as the 3D FORMOTION model by 1.12.332 and 1.12.376; no later version in the store |
| 1.12.332, Grossberg and Pilly, MODE | 1.12.332 | 2008 | LIP recurrent competitive decision stage with basal ganglia gate, Brownian noise, Weibull fit (eqs 8 to 35) | Its MT and MST laws (eqs 23, 28) are a third form of the 2001 and 2007 laws; section 4.2 |
| 1.12.301, Grossberg, canonical laminar circuit | 1.12.301 | 2021 | Review, no equations | Summarises earlier work; gives no MT or MST layer map |
| 1.12.376, Grossberg, ch. 8 | 1.12.376 | 2021 | Review of Motion BCS, 3D FORMOTION and MODE, with the G-wave theorems | Summarises earlier work with no new numbers |
| 1.12.285, Grossberg, ch. 9 | 1.12.285 | 2021 | MSTd heading, ViSTARS and navigation summary | Summarises earlier work; navigation is S12 |

## 3. Circuit

The stage table follows the 1.12.384 build, the reference for the full motion stream, with the 1.12.382 and 1.12.332 counterparts named in section 4. Layers are given only where the paper prints them in its text or its Fig 7 labels; the source is named in each row.

| Stage | Population and symbol | Area and layer | Driven by | Output to | Equations |
| --- | --- | --- | --- | --- | --- |
| Input (384 Level 1) | ON and OFF two-cell boundaries, x^p and I^p, p = 1 ON, 2 OFF (motion) | V1 layer 4C-alpha (p.37) | Scene | Transient cells | 384 Level 1, p.37; Table 2 of 382 |
| Transient cells | x^p (simple), z^p (habituative transmitter), b (sum over p of x z) | V1 layer 4C-alpha (p.37; Table 1, p.28) | Input and change | Interneurons, directional transients | 384 A4 to A6 |
| Directional interneurons | c^d | V1; layer not printed | b; veto from c at the opposite direction | Directional transients | 384 A7 |
| Directional transients | e^d | V1; layer 4C per the Fig 7 row label (not in text) | b; veto from c | Short-range filter | 384 A8 |
| Short-range filter | f^ds, F^ds | V1 (p.20, "short-range motion filters of V1"; Fig 7 V1 column) | E^d through an oriented Gaussian | Competition | 384 A9, A10 |
| Spatial and opponent competition | h^ds, H^ds | V1 layer 4B (p.13; Fig 7 "4B") | F^ds through J and K; F^Ds | MT input | 384 A11 to A13 |
| MT input | q^ds | MT layers 4 and 6 (p.40); layer 4 in the text at p.14 | H^ds (V1); z~ (V2, modulatory) | Long-range filter | 384 A14, A15 |
| Long-range filter | N^ds | MT layer 2/3 (p.14, p.15) | Squared, rectified q through an anisotropic kernel | MT membrane | 384 A17, A18 |
| MT directional cell | m^ds, M^ds | MT layer 2/3 (p.40) | N (excitation); MST feedback (inhibition) | MST; V1 feedback | 384 A16 |
| MST winner cell | T^ds | MSTv; layer not printed (p.15) | M^ds (1 + O); recurrent inhibition; near-to-far inhibition | MT feedback; LIP through S_d | 384 A21 |
| Attention gain | O^ds | Locus in MST (p.42) | Attention spot | Multiplies M in A21 | 384 A22 |
| Simple cells | S | V1 layer 4C (Fig 7 only; not in text) | ON and OFF boundaries | Complex cells | 384 A23 to A26 |
| Complex cells | c^rs | V1 layer 2/3 (Fig 7 only; not in text) | G^rs; M^s (MT feedback); z~ (V2) | Hypercomplex cells | 384 A27 to A29 |
| MT to V1 feedback | M^s | V1 complex cells, layer 2/3, via apical dendrites in layer 1 (p.43) | Sum over d of M minus theta_MT | Complex cells, excitatory modulation | 384 A29 |
| Hypercomplex, orientation, bipole | y, n, z | V2 (Fig 7 "V2" box); layer not printed | Complex cells; bipole feedback | Bipole output to MT and V1 | 384 A30 to A42 |
| Depth ratio | alpha | Algorithmic, on V2 boundaries (p.46) | Z over a radius-5 neighbourhood | Sets depth of z~ | 384 A43 |
| V2 to MT formotion selection | Modulatory on-centre, off-surround on q | V2 to MT layers 4 and 6 (p.40) | Bipole output z~ | MT input q | 384 A14, A15 |
| LIP decision | y_d | LIP (p.1350); layer not stated | S_d from MST; T_C; G_d (RT only); gate g_d; post-saccadic G_I; noise | Saccade command at Gamma2 | 1.12.332 eqs 29, 31, 34 |
| Basal ganglia gate | Switch of g_d to g_BG | Outside the circuit (S10) | Threshold crossing (RT) or fixation offset (FD) | LIP self-excitation | 1.12.332 p.1350 item 6, p.1370 to p.1371 |
| Pursuit (1.12.340) | MT+ beta+ and MT- beta-; MSTd x1, x2; MSTv x3, x4; pursuit p | Areas only; no layers | Retinal velocity; efference copy | Pursuit command p to S13 | 1.12.340 eqs 1, 8 to 11 |

Layers. The 1.12.384 text and Fig 7 are the only held source for a motion layer map, and the table above takes them from there. The 1.12.382 paper prints no layer for any stage. Its layer statements (s.2.5, p.14; s.4.4, p.40) are predictions with no equation, so S05 takes no layer from 1.12.382. The 1.12.301 review gives V1 layer roles and no MT map; it is not a source for S05 layers. The 1.12.376 ch. 8 Figs 8.31 and 8.32 place the short-range directional filter and the directional competition in MT (pp.311 to 312), where 1.12.384 places them in V1 and V1 layer 4B. S05 follows 1.12.384 and records the 1.12.376 placement as an open conflict (section 10 item 11).

## 4. Equations of record

### 4.1 Which model to build from [inferred]

The 1.12.384 forms are the build. That paper prints every stage of the motion stream with an equation number, and it adds the form-to-motion interfaces. Its constants, with the Table A1 axes resolved to the text (section 9 item 18), are the build's constants. The first build is the motion-only subset of those forms: transient cells through MST. The subset omits the form system (A23 to A43), the V2 selection (A14, A15) and the MT to V1 feedback (A28, A29). With z~ = 0 and the attention gain O = 0, A14 reduces to dq/dt = A7(-q + (1 - q) Ke H), a single shunt of Ke H, and (1 + O) = 1 in A21; the subset runs with those terms removed, not with changed equations. Input: a 1.12.382 frame is the one-cell drive I of A3 (p.42), while 1.12.384 takes the two-cell ON and OFF pair I^p (p.37, section 9 item 23). The subset takes each 382 frame as I^1 and its complement as I^2 [inferred]; 1.12.382 prints no ON and OFF split, so this is a build choice to be named. Acceptance targets are the 1.12.382 figure cases in section 7.1, because 1.12.382 is the paper that states them for a motion-only stack, and 1.12.384 states its own figure outcomes in section 7.2. Transparency (382 s.3.7, Fig 21), two-depth chopsticks (382 s.3.8) and the 1.12.384 Fig 19 lesion (section 7.2) depend on depth separation through the depth ratio (384 A43) and the form system, which the subset leaves out; whether 1.12.382's two-scale terms (A17 to A19) carry them is not settled, so these cases may not reproduce in the subset. The 1.12.382 forms are not used in the build, except where they are the only printed form, which is not the case for any stage of the subset.

The LIP decision stage of 1.12.332 is a separate stage with printed equations. It is built from that paper alone. The 1.12.332 MT and MST laws (eqs 23 and 28) differ from 1.12.384 and 1.12.382 in floors and rates, so one MT and MST law is chosen per build and the choice is named. Mixing them is the risk.

### 4.2 Lineage of each law

Each law is set out with the form per paper. The recommended form is marked [inferred]. Constants are in section 5.

Law A, transient cell and habituative transmitter.

| Paper | Form | Locator |
| --- | --- | --- |
| 1.12.382 | x: dx/dt = 10[-x + (2 - x) I], bound 2. z: dz/dt = 0.03[1 - z - 100 x z]. b = x z | A3, A4, A2; pp.41 to 42 (render) |
| 1.12.384 | x^p: dx/dt = A1(-B1 x + (C1 - x) I^p), A1 = 10, B1 = 3, C1 = 1. z^p: dz/dt = A2(1 - z - K2 x z), A2 = 0.01, K2 = 20. b = sum over p of x z | A5, A6, A4; p.37 |
| 1.12.332 | b = [x z - theta_b]+; dx/dt = A1(-B1 x + (1 - x) I); dz/dt = A2(1 - z - K2 x z), A2 = 1, K2 = 50 | eqs 9 to 11, p.1367 |

Recommendation [inferred]: 1.12.384. It has the ON and OFF input of the motion stream, and its ceiling and decay map to shuntRate. The habituation rate differs by paper: 0.03 times 100 in 1.12.382, 0.01 times 20 in 1.12.384, and 1 times 50 in 1.12.332. The 1.12.332 gate has no threshold in the same sense as the others; its theta_b (eq 9) is outside the 1.12.384 form.

Law B, directional interneuron and directional transient.

| Paper | Form | Locator |
| --- | --- | --- |
| 1.12.382 | dc/dt = -c + b - 10[c^DO]+; de/dt = 10(-e + b - 10[c^DO]+) | A5, A6; p.42 |
| 1.12.384 | dc/dt = A3(-B3 c + C3 b - K3 [c^D]+); de/dt = A4(-B4 e + C4 b - K4 [c^D]+). Text gives K3 = 20 where A8 prints K4 | A7, A8; p.38 |
| 1.12.332 | dc/dt = A3(-c + C3 b - K3 [c^D]+); de/dt = A4(-e + C4 b - K4 [c^D]+); E = [e - theta_e]+ | eqs 12 to 14, p.1368 |

Recommendation [inferred]: 1.12.384. The inhibition is rectified and subtractive in all three papers, so the form is linear with a rectified veto. The kit runs additive populations: ListParseMotorCircuit.java lines 100 and 109 use leaky() (lines 121 to 125) with e = 0, and eq 16 there takes a Rectified and a negative Linear term. So 384 A7 and A8 map as e = 0, decay B3 (B4 for A8), timeScale 1/A3 (1/A4), Linear(C3, b) and Rectified(-K3, c^D, 0). The 1.12.382 A5 and A6 map the same way with decay 1 and 10, timeScale 1 and 1/10, and Rectified(-10, c^DO, 0). Two things remain open: these terms read c at a one-cell offset, while the kit reads terms at the target index (Term.java), so a source shift is needed; and a negative Rectified coefficient is not yet exercised.

Law C, short-range filter.

| Paper | Form | Locator |
| --- | --- | --- |
| 1.12.382 | df/dt = 4[-f + sum E G]; sigma_GX = 0.5, sigma_GY = s + 0.5, unnormalised; F = [f - s/4]+ | A7 to A9, p.43 (render) |
| 1.12.384 | df/dt = A5(-f + sum E G), A5 = 50; G = 0.15 exp(...) with sigma_x 1.5, sigma_y 0.5 (s = 1) and 2.5, 0.5 (s = 2); F = [f - theta_s]+, theta = 0.04 (s = 1), 0.08 (s = 2) | A9, A10; p.38 |
| 1.12.332 | df/dt = A5(-f + sum E G), A5 = 0.5; G = 100, sigma_x 2, sigma_y 0.5; F = [f - theta_f]+, theta_f = 0.5 | eqs 15 to 17, p.1369 |

Recommendation [inferred]: 1.12.384 form and constants. The 1.12.382 threshold is s/4 (0.25 and 0.5), and the 1.12.384 threshold is 0.04 and 0.08, a ratio of 6.25 at both scales (0.25 to 0.04, and 0.5 to 0.08). The 1.12.384 text axes are used (section 9 item 18).

Law D, spatial competition with opponent inhibition.

| Paper | Form | Locator |
| --- | --- | --- |
| 1.12.382 | dh/dt = 20[-h + (1 - h) sum F J - 10(h + 0.1) sum F K - 50 h F^DO]. J sigma 0.5 by 2.5 (normalised); K sigma 4, centre one unit against the preferred direction (normalised) | A10 to A12, p.43 to p.44 (render) |
| 1.12.384 | dh/dt = A6(-h + (1 - h) sum F J - (0.1 + h)[C6 sum F K + D6 F^Ds]), A6 = 50, C6 = 5, D6 = 100. J amplitude 2, sigma_x 2.5, sigma_y 0.5; K amplitude 2, sigma 4 | A11 to A13, p.39 |
| 1.12.332 | dh/dt = A6(-h + (1 - h) sum F J - (h + 0.5)[sum F K + K6 F^D]); J sigma_x 3, sigma_y 1 | eqs 18 to 20, p.1369 |

Recommendation [inferred]: 1.12.384. Its inhibition has one floor, 0.1, on both inhibitory terms, and that maps to one shuntRate call. The 1.12.382 form has two inhibitory terms with different floors (section 8). Rule F2 writes the second floor on a Layer23 or EquilibriumLayer population (S15 sec 4.1), so the floors are no reason against it, and the recommendation rests on the one-call map alone. The 1.12.332 J kernel is also x-elongated, with sigma_x 3 and sigma_y 1 against 2.5 and 0.5 in 1.12.384; the ratio differs, and the choice must be named before either is built.

Law E, long-range filter.

| Paper | Form | Locator |
| --- | --- | --- |
| 1.12.382 | N = sum over XY of (H)^2 L, with no threshold and no rectification of N; L isotropic, sigma 20, unnormalised | A13, A14, p.44 |
| 1.12.384 | N = [sum of (Q)^2 L - theta_n]+, Q = [q]+, theta_n = 0.03, L = 20 with sigma_x 10, sigma_y 4 (text) | A17, A18, p.41 |
| 1.12.332 | H = [h]+, N = sum H L. No squaring is printed. L: 10, sigma_x 10, sigma_y 3 | eqs 21, 22, p.1369 |

Recommendation [inferred]: 1.12.384. Squaring is the winner-take-all mechanism that 1.12.382 (s.8) and 1.12.384 cite (the 1.12.382 A13 note, papers/1.12.382.md line 58, says the square is printed only as the square), and 1.12.384 adds the threshold. The 1.12.332 form has no squaring; its winner selection is the LIP field. The choice changes where selection happens and must be named.

Law F, MT directional cell.

| Paper | Form | Locator |
| --- | --- | --- |
| 1.12.382 | dm/dt = -m + (1 - m) N - (1 + m) sum over D not d of [n^D]+. Floor 1 on the inhibition; negative sign; no term for the winner's own direction. Rate 1 | A15, p.44 (render) |
| 1.12.384 | dm/dt = A8[-m + (1 - m) N - D8 (1 + m) sum over e, XY of w^de [T^e]+ P]. A8 = 200, D8 = 5, floor 1 | A16, p.41 |
| 1.12.332 | dm/dt = A7(-m + (1 - m) N - (m + 0.5) sum w^de [T^e]+ P) + sigma0 dW0/dt. A7 = 10; floor 0.5; noise | eq 23, p.1369 |

The weights w^de agree in 1.12.332 (eq 26) and 1.12.384 (A20): 0 for e = d, 1 for e neither d nor D, 2 for e = D. The kernel P is a Gaussian with sigma 8 in 1.12.332 (eq 25) and 1.12.384 (A19). The 1.12.382 P kernel has sigma 20 (A18), which is not the same kernel.

Recommendation [inferred]: 1.12.384. Its floor of 1 on the inhibition agrees with 1.12.382 A15. Eq 23 of 1.12.332 has floor 0.5 and a noise term; a build that uses it sets floor 0.5 and adds noise, and names the choice.

Law G, MST winner cell.

| Paper | Form | Locator |
| --- | --- | --- |
| 1.12.382 | dn/dt = -n + (1 - n) M - 5 sum over D not d of [n^D]+. The 5 is an additive inhibition coefficient, not a rate and not a gain on M. Rate 1 | A16, p.45 (render) |
| 1.12.384 | dT/dt = A9(-T + (1 - T) M (1 + O) - D9 sum over D, XY of w^dD [T^e]+ P - C9 sum over s < S of T). A9 = 400, D9 = 10, C9 = 1. No floor; inhibition additive | A21, p.42 |
| 1.12.332 | dT/dt = A8(-T + (1 - T) C8 M - (T + 0.5) sum w^de [T^e]+ P) + sigma0 dW0/dt. A8 = 10, C8 = 10 | eq 28, p.1370 |

Recommendation [inferred]: 1.12.384. Its excitation carries the attention gain as (1 + O) on M and its two inhibitory terms are additive, as in 1.12.382. The 1.12.332 form is a shunted winner-take-all with a different rate and floor. The 1.12.384 rate 400 and the 1.12.382 coefficient 5 are not the same quantity, and the comparison in section 9 item 16 is withdrawn for that reason.

Law H, LIP decision, printed only in 1.12.332.

The RT form is dy/dt = -A9 y + (B9 - y)[lambda S + T_C + g_d f(y) + G_d] - y[g2 h(y_D) + G_I] + sigma dW/dt (eq 29, p.1370). The FD form is eq 34 with G_d removed (p.1370). Eq 34 has no g_BG term; the gain switch to g_BG is a text rule (1.12.332 section 9). Hill functions f(x) = x^n/(mu^n + x^n) and h(x) = x^m/(mu^m + x^m) (eqs 32, 33). Pre-motion level T_C = theta[A9 + g2 h(theta)]/(B9 - theta) - g_d f(theta) (eq 31). MST pool S_d = sum over XY of [T^d]+ (eq 30).

Law I, form-to-motion selection and feedback (1.12.384 only).

V2 to MT (eq A14): dq/dt = A7(-q + (1 - q)H(Ke + Kz z~) - Kb(1 + q) sum over XY of z~ I). The V2 centre enters with plus Kz and the surround with the minus before Kb. A7 = 100, Ke = 1, Kz = 10, Kb = 0.12. The kernel I (eq A15) is printed positive: I/(2 pi sigma^2) exp(...), with sigma 6 and I = 0.1. The text says Ke is much smaller than Kz (p.40).

MT to V1 feedback (eq A29): M^s = sum over d of [M^ds - theta_MT]+, theta_MT = 0.15, excitatory, scale and depth specific, not orientation or direction specific (p.43 to p.44). Complex cells (A28): dc/dt = A2(-c + B2(1 - c) G (1 + k_ex M^s + k_v2 z~) - D2(1 + c) sum over S not s of c), with A2 = 2, B2 = 1, k_ex = 25, D2 = 10. The coefficient k_v2 is not printed.

Depth ratio (eq A43): a boundary wins in depth s when alpha = (sum of Z^rs) / (sum of Z^Rs) >= T, over a circular neighbourhood of radius 5. T is not printed.

Law J, pursuit (1.12.340, printed in the extract).

Eq 1: dp/dt = -p + S(x4 - x3), with S = 1 for pursuit and 0 for fixation (p.20). Eqs 10 and 11 are the MSTd and MSTv pairs in shunting form:

dx1/dt = -x1 + (1 - x1)[x3 + C sum beta+ - p] - F x1 x2, and dx2/dt = -x2 + (1 - x2)[x4 + C sum beta+ + p] - F x1 x2 (eq 10, p.23).

dx3/dt = -x3 + (1 - x3)[x1 + M sum s beta- - p] - J x3 x4, and dx4/dt = -x4 + (1 - x4)[x2 + M sum s beta- + p] - J x3 x4 (eq 11, p.24).

Eq 11 is printed with x1, x2 as its inputs and eq 10 with x3, x4. The text on p.24 describes the reverse, and the printed equations govern (section 9). Kit form: shunting with decay 1, ceiling 1, e 1 and floor 0 (section 8).

## 5. Parameters

Status "printed" means the paper prints the value in an equation, table or text. Where the text and Table A1 of 1.12.384 disagree, the text value is used and the disagreement is recorded in section 9 item 18; the Table A1 values for the transient gate agree with the text.

### 5.1 Printed constants for the recommended forms

| Stage | Symbol and value | Paper and locator | Status |
| --- | --- | --- | --- |
| Transient (384) | A1 = 10, B1 = 3, C1 = 1; A2 = 0.01, K2 = 20 | 384 A5, A6, p.37; Table A1 eqs 5, 6 | printed; text and Table agree |
| Interneuron (384) | A3 = 5, B3 = 2, C3 = 0.5, K3 = 20 | 384 A7, p.38 | printed |
| Directional transient (384) | A4 = 30, B4 = 1, C4 = 0.5, K4 = 20 | 384 A8, p.38 | printed (text gives K3 = 20; see section 9 item 39) |
| Short-range filter (384) | A5 = 50 (rate, A9); G = 0.15 (A10); sigma_x 1.5, sigma_y 0.5 (s = 1), sigma_x 2.5, sigma_y 0.5 (s = 2); threshold 0.04 (s = 1), 0.08 (s = 2) | 384 A9, A10, p.38 | printed in text; Table A1 reverses the axes |
| Competition (384) | A6 = 50 (rate), C6 = 5, D6 = 100; floor 0.1 (A11); J = 2, sigma_x 2.5, sigma_y 0.5 (text); K = 2, sigma 4, offset one cell | 384 A11 to A13, p.39 | printed in text; Table A1 reverses the J axes |
| Long-range (384) | theta_n = 0.03 (on N, A17); L = 20; sigma_x 10, sigma_y 4 | 384 A17, A18, p.41 | printed in text; Table A1 eq 18 reverses the axes |
| MT (384) | A8 = 200, D8 = 5, floor 1 (A16); sigma 8 for P (A19); w^de = 0, 1, 2 (A20) | 384 A16, A19, A20, p.41 | printed |
| MST (384) | A9 = 400, D9 = 10, C9 = 1; no floor; additive (A21) | 384 A21, p.42 | printed |
| Attention (384) | A = 0.05, sigma = 2 (A22); multiplicative on M (A21) | 384 A22, p.42 | printed |
| V2 to MT (384) | A7 = 100; Ke = 1, Kz = 10, Kb = 0.12; I = 0.1; sigma = 6 (kernel I) | 384 A14, A15, p.40; Table A1 eqs 14, 15 | printed |
| Complex cells (384) | A2(cx) = 2, B2 = 1, k_ex = 25, D2 = 10; theta_MT = 0.15 (A29) | 384 A28, A29, p.43 to p.44; Table A2 eq 28 | printed; k_v2 not printed |
| Simple cells (384) | sigma_x 0.75, sigma_y 1 (s = 1); sigma_x 0.75, sigma_y 2.5 (s = 2); h = 1, k1 = 1.6, k2 = 0.8 | 384 A23 to A26, p.43 | printed |
| Hypercomplex (384) | A3(hx) = 50; C = 1, E = 1; sigma_c = 0.5, sigma_s = 1; k_ex = 0.02, k_inh = 0.2; decay 0.1 | 384 A30 to A34, p.44 to p.45 | printed |
| Orientation competition (384) | A4(oc) = 100; c = 0.5, sigma_c = 0.5; s = 0.75, sigma_s = 0.75 | 384 A35 to A37, p.45 | printed |
| Bipole (384) | A5(bp) = 50; D = 0.2; theta1 = 0.5, theta2 = 0.3; k_N = 1.5; sigma_x = 1, sigma_y = 2, h = 5 (A41, A42) | 384 A38 to A42, p.45 to p.46 | printed |
| Depth ratio (384) | radius 5 | 384 A43, p.46 | printed; T not printed |
| MT and MST (382) | MT: decay 1, ceiling 1, rate 1, floor 1 (A15). MST: excitation 1, rate 1, inhibition 5, additive (A16) | 382 A15, A16, p.44 to p.45 | printed (render) |
| Transient (382) | rate 10, bound 2 (A3); recovery 0.03, habituation 100 (A4); interneuron inhibition 10, rate 1 (A5); directional transient rate 10 (A6) | 382 A2 to A6, pp.41 to 42 | printed (render) |
| Short-range (382) | rate 4 (A7); sigma_GX = 0.5, sigma_GY = s + 0.5 (A8); threshold s/4 (A9) | 382 A7 to A9, p.43 | printed (render) |
| Competition (382) | rate 20 (A10); sigma_J (0.5, 2.5) normalised (A11); sigma_K 4, offset one unit, normalised (A12); inhibition 10 with floor 0.1; opponent 50 | 382 A10 to A12, pp.43 to 44 | printed (render) |
| Long-range (382) | sigma 20 isotropic, unnormalised (A14) | 382 A13, A14, p.44 | printed (render) |
| Two scales (382) | weight 0.01; P sigma 20 (A17, A18); Z = 2 opposite, 1 other (A19) | 382 A17 to A19, p.45 | printed (render) |
| Attention (382) | amplitude 0.01 in a locus of R = 5 cells; scale S = 1 (A20) | 382 A20, pp.45 to 46 | printed (render) |
| LIP RT set (332) | A9 = 1, B9 = 80, lambda = 5/3600, g_d = 2, g2 = 5, g_BG = 10, mu = 50, n = 5, m = 10, sigma = 5, theta = 35, Gamma1 = 55, Gamma2 = 70; G_d to 2 g_d at 1000 to 1100 ms | 332 eq 29, p.1370 | printed |
| LIP FD 2002 (332) | A9 = 4.5, g_delay = 9, g_BG = 35, delay 500 to 1500 ms; other constants as RT | 332 p.1370 | printed; other constants inferred |
| LIP FD 2001 (332) | A9 = 5, B9 = 60, lambda = 3/3600, g_d = 2, g_delay = 5.5, g_BG = 25, g2 = 7.5, mu = 25, n = 5, m = 10, sigma = 5, theta = 15, Gamma2 = 50, delay 200 to 2000 ms | 332 p.1371 | printed |
| MT and MST (332) | A7 = 10 (eq 23); A8 = 10, C8 = 10 (eq 28); floor 0.5; P = 1, sigma 8; w^de as above; sigma0 = 0 for Figs 5 to 14, 0.1 and 0.5 for Fig 15 | 332 eqs 23, 25, 26, 28; p.1369 to p.1370; Fig 15, p.1363 | printed |
| Transient, short-range, competition (332) | A1 = 1, B1 = 10; A2 = 1, K2 = 50; theta_b = 0.1; A3 = 5, C3 = 5, K3 = 20; A4 = 50, C4 = 5, K4 = 20, theta_e = 0.2; A5 = 0.5; G = 100, sigma_x 2, sigma_y 0.5, theta_f = 0.5; A6 = 5, K6 = 1, J = 75, K = 75 | 332 eqs 9 to 20, pp.1367 to 1369 | printed, chosen |
| Psychometric fit (332) | RT alpha 6.5746, beta 1.3466; FD alpha 9.5544, beta 1.2379 | 332 Fig 6 caption, p.1353 | fitted, maximum likelihood |
| Integration (332) | dt = 0.001 s, forward Euler; 60 by 60 grid; 100 dots; 500 trials per coherence | 332 pp.1367 to 1368, p.1371 | printed |
| Pursuit (340) | C = 0.05, F = 1.0, J = 20.0, M = 0.5 (default); C = 0.02, F = 5.0, J = 40.0, M = 0.15 (Fig 11) | 340 p.25; p.15 | chosen |
| Pursuit (340) | G = 0.1; H = 25; P = 9.0; Q = 10; 200 MT cells; surround to centre ratio 5 | 340 pp.22 to 23 | chosen or from cited data |
| Pursuit (340) | Fourth-order Runge-Kutta; one step equals 1 ms | 340 p.25 | Runge-Kutta printed; 1 ms step assumed |

### 5.2 Unprinted quantities

These need calibration or a decision before a build.

For 1.12.384: k_v2 (eq A28, no value in the text or either table); the depth ratio threshold T (eq A43); the integration step of the fourth-order Runge-Kutta scheme (p.36, "fixed integration step"); initial conditions; simulation durations and time per frame; the mapping of direction indices d = 1 to 8 to angles (only d = 5 rightward and the 45 and 135 degree pair are given); and the attention spot (x0, y0) for the chopsticks run.

For 1.12.382: the integration scheme and step, grid spacing and boundary handling for the sums over X and Y, and initial conditions. The normalisation of L, P and G is printed by form: the 1.12.382 kernels A8, A14 and A18 are unnormalised exponentials, and A11 and A12 carry 1 over 2 pi sigma sigma.

For 1.12.332: the post-saccadic inhibition window (G_I is set to 30 at Gamma2 with no end time, p.1370 to p.1371); the grid over which the sum in eq 30 runs (lambda is printed as 5/3600, and the 60 by 60 grid is inferred); the generic cell constants alpha, beta, gamma and delta of eq 8; and the derived T_C = 0.597 for the RT set, computed by the 1.12.332 extractor from eq 31 with f(theta) = 0.144 and h(theta) = 0.0275 and not printed.

For 1.12.340: the random draws and seeds of the MT cell positions and speed preferences (the distributions are printed, the seed is not), the initial conditions of x1 to x4 and p, and the target speeds of its Fig 4.

## 6. Interfaces

Sign and time scale are from the printed equations. Time scale is in model units unless stated. Subsystem numbers are from the README.

| Signal | Source to target | Sign | Type | Time scale | Locator |
| --- | --- | --- | --- | --- | --- |
| Luminance increment or ON and OFF boundaries | S01 (retina, LGN) to transient cells | excitatory | driving | input at 60 Hz, dt 0.001 s | 332 eq 10; 384 Level 1, p.37 |
| Depth-separated boundaries | S02 (V2 boundaries, FACADE) to transient cells (382) and to MT (384) | excitatory (input); selective and modulatory on q (384) | driving, modulatory | per frame | 382 A3, Table 2; 384 A14, A15, p.40 |
| Bipole output z~ to complex cells | S02 to S05 V1 complex cells | excitatory | modulatory, orientation-specific | not printed | 384 A28, p.43 |
| MT and MST interaction | S05 MST to MT | inhibitory off-surround | modulatory feedback | per step | 332 eq 23; 384 A16, A19, A20; 382 A15 |
| MT to V1 feedback | S05 MT to V1 complex cells | excitatory only | modulatory | per step | 384 A29, p.43 |
| Depth scale and ratio rule | S05 to S04 (depth); S04 to S05 via z~ | inhibitory across scale | gating | not printed | 384 A21 (C9 term), A43; 382 A17 |
| Attention | S06 to MST | multiplicative gain on M | modulatory | not printed | 384 A21, A22; 382 A20 |
| ART matching on MST to MT | S07 to MT | modulatory on-centre off-surround | modulatory | cycle time not printed | 382 s.4.4 (prediction, no equation); 376 p.315 |
| Layer 6 and layer 4 pathway | S14 to MT | predicted | modulatory | not printed | 382 s.2.5, s.4.4 (predictions) |
| Basal ganglia gate | S10 to LIP (g_d to g_BG) | gain | gating | RT: at Gamma1 = 55; FD: at fixation offset | 332 p.1350 item 6, p.1370 to p.1371 |
| Post-saccadic inhibition | S13 (FEF) to LIP | inhibitory | reset-like | on crossing Gamma2 | 332 eqs 29, 34; p.1370 to p.1371 |
| Saccade command | LIP to S13 saccade generator | output | command | at Gamma2 = 70 (RT and FD 2002), 50 (FD 2001) | 332 p.1370 to p.1371 |
| MST pool to LIP | S_d to LIP | excitatory | driving | per step | 332 eq 30 |
| Pre-motion target input | Form stream to LIP (T_C) | excitatory | driving | steady before dots | 332 eq 31, Fig 4 |
| Volitional forced choice | Top-down to LIP (G_d, RT only) | excitatory | driving | 1000 to 1100 ms | 332 p.1370 |
| Pursuit command | S05 MSTv to S13 oculomotor | output | driving | 1 ms per step (assumed) | 340 eq 1, pp.7, 20 |
| Efference copy of eye velocity | S13 pursuit command to MSTv and MSTd | signed (opposite in the two channels) | modulatory | one step | 340 eqs 10, 11, pp.23 to 24 |
| Heading estimate | S05 MSTd to S12 navigation | driving | driving | not printed | 285 p.341, Fig 9.8 |
| Corollary discharge for heading | S13 eye command to MSTd heading (subtractive) | inhibitory | driving | not printed | 285 pp.340 to 341 |
| Goal and obstacle Gaussians | S12 steering inputs | excitatory and inverted | driving | not printed | 285 pp.349 to 350 |
| Noise | Brownian term W0 to MT and MST; W to LIP | not applicable | noise | per step | 332 eqs 23, 28, 29, 34 |

Three interfaces cannot be sourced to a named subsystem from the held papers. The 1.12.332 priming from DLPFC (p.1360, Fig 1) and the top-down source of G_d are named only in prose. The 1.12.376 ViSTARS signal to S12 is verbal.

## 7. Results the subsystem must reproduce

Every result in the motion papers is a figure outcome or a qualitative statement, except the 1.12.332 and 1.12.285 numbers listed in 7.3 and 7.6.

### 7.1 Motion-only build: 1.12.382 figure cases (acceptance)

From 1.12.382 section 6. No simulation reports a number to match. The acceptance check is the figure outcome:

Classic barber pole (s.3.1, p.14 to p.15; Figs 10A to B, 11A): rightward motion for a horizontal aperture, from more rightward line terminators. Motion capture (s.3.2, Figs 10C to D, 11B): flickering dots take the grating's direction. Spotted barber pole (s.3.3, Figs 10E to F, 11C): downward motion of grating and dots. Line capture (s.3.4, Fig 13): a partly occluded line moves with its flanking lines. Triple barber pole (s.3.5, Figs 14, 15A to B): downward with visible occluders, rightward with invisible occluders. Translating square (s.3.6, Figs 16 to 18): southwest motion as one object with visible occluders; two independent lines with invisible rectangular occluders; grouping again with invisible jagged occluders. Motion transparency (s.3.7, Fig 21): two directions at two depths, one winner per scale. Chopsticks (s.3.8, Figs 22, 23A to C): coherent downward motion with visible occluders; two horizontal incoherent lines at two depths with invisible occluders.

Illusory contours (s.3.9) and plaid adaptation (s.3.10) are explanations with no simulation.

The invisible-occluder cases need the form system, so they fall outside the motion-only build.

### 7.2 1.12.384 figure outcomes

From 1.12.384 section 6. No simulation reports a number. Each result is qualitative and carries its figure.

Diamond with visible occluders (Figs 9, 10, pp.16 to 18): MT output in depth D2 across four frames follows coherent rotation of one shape. Arrow with invisible occluders (Fig 11, p.19): MT output in depth D1 shows translation of two shapes. Chopsticks with invisible occluders (Figs 12, 13, pp.21 to 23): rightward motion of one chopstick in D1 and leftward in D2; the bipole output completes one boundary in D1 with the attentional bias. Chopsticks with visible occluders (Fig 14, p.23): no significant D1 motion, and a coherent vertical motion of the intersection in D2. Rotating ellipses (Figs 15, 16, pp.25 to 26): the thick ellipse gives stretching, the thin one rotation. Lesions (Figs 17 to 19, pp.30 to 32): without MT to V1 feedback neither chopstick boundary wins the near depth; without MST feedback MT motion remains incomplete; without V2 to MT selection unwanted signals appear at D1.

### 7.3 Quantitative results from 1.12.332 (LIP decision and MODE)

Fig 6 fits: RT alpha 6.5746, beta 1.3466; FD alpha 9.5544, beta 1.2379 (Weibull, maximum likelihood on 500 trials per coherence; p.1353, p.1371). The caption gives alpha_RT / alpha_FD = 0.688 and states it is below 1.

Fig 15 threshold ratio: alpha_RT(0.1) / alpha_RT(0.5) = 0.893 (p.1362, section 4.1).

Fig 12 counts: correct trials 324 of 500 at 3.2 percent coherence, 412 at 6.4, 475 at 12.8, 500 at 25.6 and 51.2; error trials 176, 86, 25, none, none (p.1359).

Fig 11 quadratic to linear coefficient ratios 0.0211, 0.0839, 0.022, 0.0517 (panel assignment not clear, p.1358).

All other 1.12.332 results are qualitative: LIP build-up for correct and error trials (Figs 5, 8, 9, 14), RT against coherence (Fig 6c, 6d), accuracy against viewing duration (Fig 7), the slope and RT correlation (Fig 10), the pre-saccadic enhancement of about 100 ms (p.1351, p.1370), and the RT tail of the no-forced-choice case (Fig 13).

### 7.4 Results from 1.12.340 (MST pursuit)

Qualitative only. Pursuit speed on a textured background is lower than in the dark (Fig 7, p.10). Microstimulation of the leftward channel slows rightward pursuit, and the rightward channel slightly increases it (Simulation 3, Figs 8 to 10, pp.11 to 14). Direction selectivity reverses with stimulus size as MST data do (Fig 11, p.15, "a good qualitative fit"). No fit statistic is given.

### 7.5 Results from 1.12.376 (ch. 8)

Theorem 1: long-range apparent motion occurs only when L < 2K (Fig 8.18, pp.302 to 303; grid of Fig 8.19 with K = 3, 7, 11, 15 and L = 5 to 25). Theorem 2: the midpoint time is independent of L and K (Figs 8.20, 8.21). Time scale: a simulated time converted to about 170 ms, against the Castet display of 167 ms (p.319, Fig 8.38), and the Pack and Born MT direction shift over about 170 ms (p.319). Korte's laws: maximum ISI about half a second for small separations (p.303). Each is stated with no fit statistic.

### 7.6 Results from 1.12.285 (ch. 9)

Fig 9.14 (p.344): MT sigma 38 degrees gives an MSTd spiral tuning width of about 61 degrees (the text value; the plot reads about 60) and maximal position invariance near sigma 38. Heading sensitivity lies between about 1.5 and 2.1 across sigma (units not printed). Fig 9.11 (p.342): model and data percent correct against heading angle, read from the plot (data near 56 percent at 0.5 degrees rising to 94 at 3 degrees with real rotation). The 57 spiral-tuned MSTd cells are in the text (p.341), with Graziano et al. (1994) as the source.

## 8. lamina status

No motion stage exists in the cortical code. A grep of src/main/java/com/hellblazer/lamina/cortical for MT, MST, formotion, directional, transient and motion finds hits only in listparse (RankMap, ListParseRankCircuit, RankParams) and lightness (PhotoreceptorAdaptation), none of them motion. Nothing implements the directional interneurons, directional transients, short-range or long-range filters, the MT or MST stages, the form system, the LIP field, the Brownian noise, the Weibull fit, the basal ganglia gate, pursuit or heading.

The kit terms that the stages need, read from the code:

Kernels.shuntRate (src/main/java/com/hellblazer/lamina/cortical/kernel/Kernels.java:29) is -decay x + (ceiling - e x) P - (x + floor) Q. The class says it is the only owner of the shunting equation in the package, so any shunting stage must go through it (CLAUDE.md, CorticalStructureTest). Kernels.shuntEquilibrium (line 38) is its zero. Kernels.habituativeRate (line 46) is eps (1 - z) - z (lambda s + mu s^2). pathway/GateSet.java:41 uses it, and the gate record is pathway/Habituated.java:12. pathway/WeightedSum.java:14 is a phase-A reduction: a sparse weighted sum over a term's targets, with the sign taken from the reading term's coefficient.

Mappings that fit the printed forms [inferred; no code uses them yet]:

382 A3 maps to shuntRate with decay 1, ceiling 2, floor 0, e = 1, P = I, Q = 0, with the rate 10 supplied by timeScale 0.1 (dx/dt is ten times the bracket). P = 10 I is not equivalent, since it scales the ceiling term and leaves the decay at 1. 382 A4 maps to habituativeRate with eps = 0.03, lambda = 3, mu = 0, s = x (0.03 times 100 x z is 3 x z). 382 A15 maps exactly to shuntRate with decay 1, ceiling 1, floor 1, e = 1, P = N, Q = sum over D not d of [n]+. 384 A5 maps to shuntRate with decay B1, ceiling C1, floor 0, e = 1, P = I, with rate A1 as timeScale 1/A1. 384 A6 maps to habituativeRate with eps = A2, lambda = A2 times K2, mu = 0, s = x; for 384 this is lambda = 0.2. 384 A11 maps to shuntRate with decay 1, ceiling 1, floor 0.1, e = 1, P = sum F J, Q = C6 sum F K + D6 F^Ds, times A6. 384 A16 maps to shuntRate with decay 1, ceiling 1, floor 1, P = N, Q = D8 sum w [T]+ P, times A8. 384 A30 maps to shuntRate with decay 0.1, ceiling 1, floor 1, times A3. 384 A35 maps to shuntRate with decay 1, ceiling 1, floor 1, times A4. 1.12.332 eq 29 maps to shuntRate with e = 1, floor 0, decay A9, ceiling B9, P = lambda S + T_C + g_d f(y) + G_d, Q = g2 h(y_D) + G_I, with the noise outside. 1.12.332 eq 23 maps to shuntRate with decay 1, ceiling 1, floor 0.5, e = 1, P = N, Q = sum w [T]+ P, with rate A7 as timeScale 1/A7 and the noise outside.

The former kit gap. One shuntRate call cannot carry additive inhibition on a shunted cell or two inhibitory terms with different floors, and the fold rules of S15 sec 4.1 write both on the kit without a change (RDR-105). Four equations need this:

1.12.382 A16 subtracts 5 times the sum of rectified other-direction n, with no shunting. 1.12.384 A21 subtracts D9 times a sum over w and P, and C9 times the nearer-scale sum, both additive. 1.12.382 A10 has two inhibitory pools with floors 0.1 (on K) and 0 (on the opponent term), and one shuntRate call takes one Q with one floor. Kernels.java:29 is additive in P only when e = 0, and it has no additive Q. 1.12.382 A17 subtracts a 0.01-weighted opponent term across space and the smaller-scale MST cells, also additive on a shunted cell. The kit does run additive drives in leaky() layers (ListParseMotorCircuit.java lines 100 and 109), so the subtractive term is available in a separate population, not inside the shunted cell [inferred, from Kernels.java lines 29 to 31]. On a Layer23 or EquilibriumLayer population no kit decision is needed. Rule F1 writes each additive term as a signed drive and an equal shunted inhibition on the same source term, and Rule F2 writes the second floor of A10 (-10 (h + 0.1) K = -10 h K - K, then Rule F1). For A17 and A21 a WeightedSum carries the cross-direction and smaller-scale sums on a Layer23 population, tested against the printed equations in `FoldedMotionCompetitionTest`; the S05 circuit itself is not built. The gap stays open for a Layer4 or Layer6 population that needs an additive term.

The 1.12.384 A38 bipole maps to shuntRate with e = 0 and floor 1, which gives an additive drive H with shunted inhibition from H^R. [inferred]

Gaussian kernels (382 A8, A11, A12, A14, A18; 384 A10, A12, A13, A15, A18, A19, A25, A26, A31, A32, A36, A37, A41, A42) are not kit term types. The squaring in 382 A13 and 384 A17 has no kit term type.

Constants. No engineered constant exists in S05 code, because none is built. Any build must carry a provenance comment on each numeric literal of eqs A1 to A43 in 1.12.384 and A1 to A20 in 1.12.382 ("// eq N p. NN" or "// Fig N p. NN"), per CorticalStructureTest (CLAUDE.md). Literals the test would flag include 0.1 (384 A11, A30), 0.5 (384 A10, A12, A13), and 2 pi.

Departures. None, since nothing is built.

The 3D FORMOTION circuit note at docs/research/laminar/circuits/3d-formotion.md is the only in-repo description of this stage. It has four errors against the printed equations (section 9 item 47).

## 9. Corrections and inconsistencies

Round 1 report against the extracts. The extract governs in each case. Report citations below name the round 1 reader's parts; they are the only places this document cites the report.

1. Read status. Report 1/4 s.1 and 4/4 s.10 read 1.12.332 in part and 1.12.285 and 1.12.376 as excerpts, and report 1/4 s.2 did not read 1.12.301. The extracts read all of them whole. The report's 1.12.382 and 1.12.384 reads are confirmed by the extracts, which rendered the appendix of each.
2. Basal ganglia gain. Report 3/4 s.4 and 4/4 s.8 attribute a g_BG term to eq 29 and to the FD eq 34. Eq 29 contains g_d, not g_BG, and eq 34 has no g_BG term. The gain switch is a text rule at p.1370 to p.1371 (1.12.332 section 9).
3. Threshold citation. Report 3/4 s.4 and 4/4 s.8 cite eq 29 for the saccade threshold T2. The threshold is Gamma2 = 70 in the text at p.1370, and eq 29 holds only the post-saccadic term G_I (1.12.332 section 10, Q5).
4. RT set. Report 4/4 s.8 gives "r = 5" for the RT noise. The paper prints sigma = 5 at p.1370.
5. Browning 2009. Report 4/4 s.11 says 1.12.376 cites Browning et al. 2009. It does not; 1.12.285 does (p.344 to p.345), and 1.12.376 names ViSTARS only in the Fig 8.34 caption and in text that defers to ch. 9 (1.12.376 section 10 (c)).
6. Pack 2001 winner-take-all. Report 4/4 s.12 asks whether the MST cells in 1.12.340 are the winner-take-all cells of 1.12.382 eq A16. They are not: 1.12.340 has no winner-take-all stage and each MST pair competes only with its partner (1.12.340 section 10).
7. Layer map. Report 4/4 s.12 asks 1.12.301 for MT layer 2/3 assignments and the 2021 map of MST to MT feedback. The paper has no MT or MST content (1.12.301 section 2).
8. ViSTARS equations. Report 4/4 s.12 asks 1.12.376 for any ViSTARS equation. The chapter prints none (1.12.376 section 10 (c)).
9. Retracted claim. Report 3/4 s.6 gave "a few hundred cell steps" for the Fig 9 and Fig 11 runs. The report withdraws it in its 4/4 head, and it has no source. It is not used here.

Round 1 report on 1.12.382 and 1.12.384, corrected by the extracts.

10. 1.12.382 A15, the MT winner term. The report (3/4 s.7 C5) left the sign unrecovered. The render gives a negative sign: -(1 + m) times the sum over D not d of [n]+, with floor 1. The text's excitatory winner effect (p.13) is not in the printed equation.
11. 1.12.382 has no Table A1 or A2. Its tables are Table 1 (model comparison, p.36) and Table 2 (input dimensions, p.41). The report and this document previously assumed Table A1 and A2 for 1.12.382.
12. 1.12.382 A10 is 20[-h + (1 - h) sum F J - 10(h + 0.1) sum F K - 50 h F^DO]. The round 1 report and the earlier S05 text gave -20h + ... - (10 + 0.1h) ... - 50hF. The rate 20 multiplies every term, the K term is 10(h + 0.1), and the opponent term uses the opposite direction's F.
13. 1.12.382 A16 MST. The inhibition is additive, -5 sum of [n]+, with no floor, and the coefficient 5 is not a gain on M and not a rate. The report's "5 M" reading and its "MST coefficient 5" row are wrong.
14. 1.12.382 A13 long-range. The input is squared and summed; no threshold and no rectification of N. The report's "rectified after threshold" is wrong; the rectification is on H.
15. 1.12.382 layers. No stage has a printed layer. The layer statements are predictions (s.2.5, p.14; s.4.4, p.40). The report and the earlier S05 document took them as assignments.
16. 1.12.382 two-scale P kernel: sigma 20 (A18). The round 1 report (3/4 s.7 item f) compares the 1.12.382 MST coefficient 5 with the 1.12.384 rate A9 = 400. The first is an inhibition coefficient and the second a rate constant, so the comparison is withdrawn.
17. 1.12.384 A15 is printed positive. The inhibitory sign is the minus before Kb in A14 (p.40). The V2 centre enters A14 as plus Kz z~ inside the H term; Ke is much smaller than Kz (p.40).
18. 1.12.384 long-range axes: the text gives sigma_x = 10, sigma_y = 4 (p.41) and Table A1 eq 18 gives the reverse. The same reversal holds for the short-range filter (text 1.5 by 0.5, table 0.5 by 1.5) and the J kernel (text 2.5 by 0.5, table 0.5 by 2.5). The text governs by its elongation rule (p.14, p.38, p.41), an inference marked [inferred]. The report's C1 is settled this way.
19. 1.12.384 MT: floor 1 in (1 + m), rate A8 = 200, gain D8 = 5 (A16). The theta_n = 0.03 acts on N (A17), not on the MT inhibition.
20. 1.12.384 MST: no floor. Rate A9 = 400; gains D9 = 10 and C9 = 1; additive (A21). The report did not state the additive form.
21. 1.12.384 attention: a multiplicative gain on M in A21, (1 + O), not a DC term. The report's "DC term" is wrong.
22. 1.12.384 eq A19 prints the P amplitude, 1/(2 pi sigma^2) with sigma 8. The report listed it as unprinted.
23. 1.12.384 motion input is two-cell wide (p.12, p.37), not one-cell. One-cell boundaries are the form input (p.42).
24. 1.12.384 layers, from the text and Fig 7: transients in V1 layer 4C-alpha (p.37), short-range filter in V1, competition in V1 layer 4B (p.13), MT input in MT layers 4 and 6 (p.40), long-range filter and MT membrane in MT layer 2/3 (p.14, p.15, p.40), MT to V1 feedback in V1 layer 2/3 via layer 1 apical dendrites (p.43). The earlier S05 layer column had MT for the short-range filter and V1 layer 4 or MT layer 4 for competition; those are corrected here.
25. 1.12.384 text cites A16 as the long-range filter (p.14). A16 is the MT membrane; the filter is A17 and A18. The same text cites A17 for the motion grouping filter on p.34. The circuit note repeats the error (item 23).

Papers: print against text, and printed symbols.

26. 1.12.332 symbols. The text layer shows r for the LIP noise (print: sigma), lambda as k, mu as l, Gamma1 and Gamma2 as C1 and C2, and theta as h. The render governs (1.12.332 section 9).
27. 1.12.332 eq 33. The text layer shows a separate mu_m. The render shows the same mu as eq 32; this document uses that reading.
28. 1.12.332 eq 25. The text layer gives the P width as r; the render gives sigma.
29. 1.12.332 p.1369 sigma0 scaling for Fig 15. The reading 5 (1 - (-0.5)) over 80 gives 0.0938 as printed in the text layer. It is not confirmed on the render.
30. 1.12.340 eq 11. The text on p.24 says x1 and x2 are replaced by x3 and x4. The printed eq 11 keeps x1 and x2 as inputs. The printed equations govern.
31. 1.12.340 symbol S. S is the pursuit switch in eq 1 and the microstimulation amplitude in eq 14.
32. 1.12.340 Figure 11 set. The text calls the set "slightly different", but C changes by 2.5 times, F by 5, J by 2 and M by 3.3 (p.15).
33. 1.12.340 Erickson and Thier: 1992 on p.17, 1991 in the references on p.27.
34. 1.12.376 Fig 8.20. The symbol t is undefined, and I and T are not defined in the figure or text (p.302). Theorem 1 gives the strict L < 2K where the text calls 2K the maximum spacing (1.12.376 section 9 items 2, 3).
35. 1.12.376 typos: "3D FORMATION" for 3D FORMOTION (p.331); "consist motion" (p.315).
36. 1.12.285 Fig 9.14 caption refers to Figure 9.16 (p.344). The text spells "Warren and Hanson" where the figure says "Warren and Hannon" (p.342).
37. 1.12.384 A23, A24 and A40 print outer bracket glyphs that did not resolve on a crop. They are read as rectification following the paper's convention (p.36); not confirmed.
38. 1.12.384 symbol reuse: k_ex = 25 in A28 and 0.02 in A33; D2 = 10 (complex) and D = 0.2 (bipole, printed D2 in A40); A3 is the interneuron constant (5) and the hypercomplex constant (50). Tables separate them by level.
39. 1.12.384 Table A1 and text: K3 = 20 in the text for A8, where A8 prints K4 (p.38).
40. 1.12.384 A10 and A18 both print (Y - i) in the second squared term; A12 and A13 print (Y - j). Typographic, in the printed equations.
41. 1.12.384 p.29 cites "Table 2 of Appendix A"; the printed tables are Table A1 and A2. The kernel sizes are cited to "Equation A16" (p.29) where they are in A18.
42. 1.12.382 Table 2 and captions disagree on grids: Figure 13(a) uses 31 by 31, not in Table 2; Figure 23 uses 57 by 33 where Table 2 gives 57 by 35; Figure 9 uses 30 by 17, not in Table 2.
43. 1.12.382 attention coverage: section 3.7 (p.26) says the locus covers 6.25 percent of the display. A20 with R = 5 covers 11 by 11 cells, about 30 percent of a 20 by 20 display. A half-width of 2 gives 6.25 percent. The equation is used here.
44. 1.12.382 normalisation: A11 and A12 carry 1 over 2 pi sigma sigma; A8, A14 and A18 do not.
45. 1.12.384 lists Chey 1997 and 1998 with the same title and pages (Vision Research 38:2769 to 2786). Neither paper's journal is printed in the 1.12.382 extract.
46. 1.12.384 cites "Baloch et al. (1997)" for the ON and OFF input (p.37, twice), which is not in its reference list. Its list has Baloch and Grossberg (1997) and Baloch, Grossberg, Mingolla, Nogueira (1998, JOSA A 16, 953 to 978). The S05 earlier text gave 1999 for the same volume.

Lamina code and notes.

47. docs/research/laminar/circuits/3d-formotion.md has four errors against the printed equations. It says eq A16 of 1.12.384 is missing (it is printed, as the MT membrane). It says eq 29 of 1.12.332 is missing (it is printed, as the LIP field). It says eq A10 of 1.12.382 is missing (it is printed, as the competition). It says the long-range filter is A16 (it is A17 and A18). This document does not edit the note.
48. Archive. docs/research/cortical-stack/README.md line 623 names a 3D FORMOTION Layer.cpp in the BU software archive. The archive is not in the lab mirror; no code is checked here.

Catalog.

49. 1.12.376. The catalog year is 0 and the title is "10_Ch08_How_We_See_and_Recognize_Object_Motion" (extract header).
50. 1.12.285. The catalog author and year fields are empty; title "11_Ch09_Target_Tracking_Navigation_Decision_Making" (extract header).
51. 1.12.384. The catalog byline order is Berzhanskaya, Mingolla, Grossberg. The printed byline is Berzhanskaya, Grossberg, Mingolla. The source is a BU technical report (BerGroMinTechRep011507.pdf) (1.12.384 header).
52. 1.12.382. The store document is TR CAS/CNS-2000-004 (revised March 2001). The catalog gives Vision Research 2001 with a DOI; volume and pages are not checked (1.12.382 header).
53. 1.12.340. The catalog year is 2001. The front matter says April 2000, in press (1.12.340 header).

## 10. Open items

1. Settled by the renders: the 1.12.382 appendix (A3 to A20) and the 1.12.384 appendix (A1 to A43, Tables A1, A2). Still open: the bracket glyphs of 1.12.384 A23, A24 and A40 (section 9 item 37), and whether 1.12.384 A7 and A8 carry rectification as printed.
2. Chey, Grossberg and Mingolla 1997 and 1998 are not held. They are the primary sources for the transient stage, the multi-scale short-range filter with self-similar threshold, speed tuning, and plaid coherence. The short-range threshold choices rest on 1.12.382 and 1.12.384 alone until they are held.
3. Baloch and Grossberg 1997, Baloch et al. 1998 (JOSA A 16, 953 to 978, as listed in 1.12.384), Francis and Grossberg 1996, and Grossberg and Rudd 1989 and 1992 are not held. They settle whether the transient stage splits into ON and OFF cells, and whether the first long-range filter was squared. Law E turns on that.
4. Browning, Grossberg and Mingolla 2009 (ViSTARS) is not held. It is the paper for the 3D FORMOTION to STARS interface that S12 depends on.
5. No held paper prints an MT or MST layer map beyond the 1.12.384 text and Fig 7. A laminar MT and MST paper from the 2021 series is needed for the S14 layer assignment of the 2008 laws. 1.12.301 does not cover MT.
6. 1.12.384 gives no numeric figure target. A build against it accepts the figure outcomes in section 7.2 only.
7. The 1.12.340 figures 4 to 10 were not rendered. The curves behind figures 7, 9 and 10 are unread.
8. The 1.12.332 open numbers: the post-saccadic inhibition window, the sigma0 scaling of Fig 15 (section 9 item 29), the derived T_C of 0.597 (not printed), and the generic cell constants of eq 8. The data sources cited for the 1.12.332 targets (Roitman and Shadlen 2002, Shadlen and Newsome 2001, Mazurek et al. 2003, Gold and Shadlen 2003, Palmer, Huk and Shadlen 2005) are not in the store, and no held paper settles their figures.
9. The choice of MT and MST law (1.12.384 eqs A16 and A21 against 1.12.332 eqs 23 and 28, and the 1.12.382 forms) is a design decision for the build. Its consequences for floor, rate and noise are in section 4.2, and the build must name the choice.
10. The kit gap in section 8 (additive inhibition and two inhibitory floors in one stage) is closed by Rules F1 and F2 for a Layer23 or EquilibriumLayer population (S15 sec 4.1). The MST stage and the 1.12.382 competition can be built on such a population; the RateCheck bound is not conservative for their unrectified negative smaller-scale sums, so a build states its step against a lambda taken from |P| and |Q|, as `FoldedMotionCompetitionTest` does; a Layer4 or Layer6 population takes inhibition only as a uniform off-surround, so these spatially weighted pools never sit there (census lamina-vk5.8, S15 sec 4.1).
11. The 1.12.376 placement of the short-range directional filter and the directional competition in MT (Figs 8.31 and 8.32, pp.311 to 312) against the 1.12.384 placement in V1 and V1 layer 4B. S05 follows 1.12.384 for the build; a laminar MT source is needed to settle it.
