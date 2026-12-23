# SOVEREIGN (Gnadt and Grossberg 2007), segment 5 of 6: PDF pp. 77 to 95

## Scope

Pages 77 to 95 of the PDF (printed page numbers match). Covers the end of Appendix A1 (perspective transformation, Fuzzy ART), Appendices A2 to A4 (Magno motion, spatial attention, visual working memory and planning), A4.4 to A4.6 (object list memory, gated multipoles, winner-take-all), A5 (drive representation), A6 (sensory-drive heterarchy), A7 (motor memory, by reference), A8 and A8.1 (sensory-motor top-down readout, arousal). Page 95 ends mid-equation list: eq. 87 is printed, then a dangling "and" that begins a further equation (88 in the printed numbering, not on these pages, in segment 6).

These pages are the mechanism appendix of the report. They give the equations of the controller's modules in enough detail to implement them. No simulations, data or figures are shown here. Section 3 (the simulations) and Appendix A9 onward are in later segments.

Printed section headings with pages:
- 9, 10 (numbered construction steps of the Parvo stream): p. 77
- A1.1 Perspective transformation: p. 77
- A1.2 Fuzzy ART: pp. 77 to 79
- A2 Magno processing: pp. 79 to 80
- A3 Spatial Attention module (with the Motor Plant steps 1 to 6): pp. 81 to 83
- A4 Visual Working Memory and Planning System: p. 83
- A4.1 View-invariant category learning: p. 83
- A4.2 3D Object working memory (STORE 2, list algorithm): pp. 83 to 85
- A4.3 Masking field: pp. 85 to 87
- A4.4 Object list working memory: p. 87
- A4.5 Gated multipoles: pp. 87 to 91
- A4.6 Winner-take-all competition: p. 91
- A5 Drive representation: pp. 91 to 92
- A6 Sensory-drive heterarchy: p. 92
- A7 Motor Working Memory and Planning System: p. 93
- A8 Sensory-Motor Top-Down Readout: pp. 93 to 95
- A8.1 Control signals: p. 95

Pages 77 to 95 contain no bibliography. The reference list starts at p. 105 (segment 6).

## Content by section

**Steps 9 and 10 and A1.1 (p. 77).** The Fuzzy ART input is the 192-element Invariant Visual Target Map (12 by 16), complement-coded to 384 elements. Fuzzy ART categories are the "What" part of the Parvo stream, and the stored Reactive Visual TPV is the "Where" part. A1.1 converts image coordinates to world coordinates for a camera with unknown focal length. It gives the effective focal length from one known target (eq. 8), the target height at any time (eq. 9), and the head-centred and body-centred azimuth (eq. 10). The body-centred distance comes from eq. 30.

**A1.2 Fuzzy ART (pp. 77 to 79).** Fuzzy ART (Carpenter, Grossberg and Rosen 1991) is the category learner for the target map. Complement coding (eqs. 11, 12) lets all-zero inputs be categorized. Category input is the fuzzy-AND match over the learned weight, divided by the choice term (eq. 13). The winner is the maximum (eq. 14). Vigilance is tested with eqs. 17 and 18. Learning is eq. 19. The choice parameter is set to 0 for all simulations. Learning rate 1 means one presentation forms a category. The authors state that high accuracy is needed for long-range discrimination, so vigilance is set high (see Parameters).

**A2 Magno processing (pp. 79 to 80).** Motion is computed from pairs of static snapshots ("doublets") taken during body approach. The first frame of each pair is spaced 2 JND (35 times 2 world units). The second is spaced 35 times beta, where beta = 1, 2 or 3 for slow, normal and motivated approach (eq. 20 to 21 give the undirectional cell). Directional interneurons (eq. 22) and directional transient cells (eq. 23) follow Grossberg, Mingolla and Viswanathan (2001), and are integrated over 0.5 s. Left and right hemifield decisions d^L and d^R are eqs. 24 and 25. The text says only left/right motion is needed, so there are no vertical cells.

**A3 Spatial Attention (pp. 81 to 83).** Three competing cells (left l1, Parvo p1, right r1) take Magno and Parvo inputs (eqs. 26 to 28). The Parvo gain G^P is raised from 0.6 to 1.15 when the drive heterarchy output exceeds 0.5 (eq. 29). Parvo salience is (D_MAX minus P^d) over D_MAX (eq. 30). A second competitive stage (eqs. 31 to 33) gives decision signals after a threshold of 0.12 (eqs. 34 to 36). A heuristic Motor Plant counter P_M (steps 1 to 4 on p. 82) decides when a head-orienting shift starts. Its threshold is 2 at nominal approach speed and 1 at motivated speed. Step 5 loads the Reactive Visual TPV storage and starts approach. Step 6 starts the Endogenous Random Generator (ERG) when no planned or reactive command is present. The authors say the Motor Plant's inertia reduces false alarms from discrete-step noise. This is a stated design choice with no measured comparison.

**A4 and A4.1 (pp. 83).** The Visual Memory System has six components. Its view-invariant learning is algorithmic, not a dynamical model. Several dozen Fuzzy ART categories form during one approach. Each is added to a list mapping it to a view-invariant object category (IC). A new IC is created when the attention shifts away. The authors cite Bradski and Grossberg (1995), Carpenter and Ross (1993) and Fazl, Grossberg and Mingolla (2007) for the dynamics, and say they are not modelled here.

**A4.2 3D Object working memory (pp. 83 to 85).** STORE 2 (Bradski, Carpenter and Grossberg 1992, 1994) stores ordered items as an activity gradient. Eqs. 37 to 41 give the continuous dynamics. Eqs. 42 to 45 give the iterative closed form used in the simulations "for computational simplicity". Output is thresholded and normalized (eqs. 46, 47). Repeats are stored by a list algorithm, not STORE 3 (Bradski, Carpenter and Grossberg 1994): four categories, each repeated at most twice, in an eight-entry list. Later presentations overwrite earlier items. At most three outputs are positive.

**A4.3 Masking field (pp. 85 to 87).** A masking field (Cohen and Grossberg 1986, 1987; Grossberg 1978; Grossberg and Myers 2000) groups one, two or three active working-memory items into one plan cell per permutation. Plan cells of size J = 1, 2, 3 get fixed sampling coefficients z (eq. 49). Learning is the ART 1 rule (Carpenter and Grossberg 1987), gated by a sigmoid (eqs. 50, 51), with steady state eq. 52. The excitatory term uses positive feedback D1 = 50 (eq. 48, 53), so larger cells suppress smaller ones. The text says "the cell with the closest matching bottom-up signals inhibits the activity of other plan cells (Section 2.6.2)", a cross-reference to part 2 of the report.

**A4.4 Object list working memory (p. 87).** Plan categories form a second STORE 2 gradient. Items are stored when the approach volition is released (Section A9.3). The list is reset each trial. Parameters match A4.2.

**A4.5 Gated multipoles (pp. 87 to 91).** Each object list cell has a three-channel gated multipole (one channel per drive: exploratory, hunger, thirst). The network has four layers: first layer p (eq. 54), with habituative transmitter v (eq. 57); second layer q (eq. 58); third layer u, a feedforward choice with a faster-than-linear g (eqs. 59, 60); fourth layer z, scaled by drive incentive (eq. 61). Learning is doubly gated outstar (eqs. 62 to 64) for conditioned reinforcement and instar (eq. 65) for incentive. An arousal burst L = 10 resets active multipoles, so a plan can be relearned under a different drive. The Motivated Choice experiment (Section 3.1, not in this segment) is described on pp. 90 to 91: a triangle cue is conditioned to forward-left under hunger and to forward-right under thirst through a learned feedback loop.

**A4.6 Winner-take-all (p. 91).** A high-gain shunting network (eq. 66) picks the Motivated WHAT and WHERE decision. Parameters were chosen by maximizing the winner's amplitude relative to other cells, varying one parameter at a time over conditions from maze exploration. The method is stated; the search is not reported here.

**A5 Drive representation (pp. 91 to 92).** Drive inputs D_k (exploratory D1 endogenously active; consummatory D2 and D3; all on at the start of a learning trial, p. 92), unconditioned signals U_k, and learned conditioned reinforcer inputs combine into r_k (eq. 67). The exploratory learning signal U1 fires at the offset of the head-orienting GO signal. This is the mechanism for latent learning, which Section 3.4 discusses (not in this segment).

**A6 Sensory-drive heterarchy (p. 92).** A shunting on-center off-surround competition (eqs. 68, 69) over drive representation activities. The winning cell is the motivational state with the most internal and external support. It gates learning and modulates approach speed.

**A7 Motor memory (p. 93).** The motor memory system follows the visual one, except that a heuristic Self-Organizing Map (not specified here) maps approach-orient pairs onto map positions before STORE 2 encoding. No equations are given on these pages.

**A8 and A8.1 Top-down readout and arousal (pp. 93 to 95).** A four-layer opponent network (eqs. 70 to 79) compares the top-down readout with the net movement. Its outputs are Planned DVs u^± (eqs. 78, 79). The learning rule is a VAM-type rule (eqs. 80, 81) that drives the readout weights to match the first-layer activities, gated by the head-orienting GO signal (eq. 82). The mismatch arousal is built from tonic cells (eqs. 83, 84), a sigmoid g (eq. 85), a mismatch cell (eq. 86), and a threshold of 0.15 (eq. 87). Arousal resets the gated multipoles when readout and movement disagree.

## Architecture and mechanisms

- Visual form (Parvo) stream: Fuzzy ART categories (What) plus Reactive Visual TPV (Where) (p. 77). The Invariant Visual Target Map feeds Fuzzy ART as a 192-element vector (p. 77).
- Magno stream: directional transient cells, left/right hemifield decision (pp. 79 to 80).
- Spatial attention competition with Parvo gain modulated by the sensory-drive heterarchy (pp. 81 to 82).
- Motor Plant counter with thresholds (p. 82). ERG disinhibition in step 6 (p. 83).
- Visual memory: view-invariant category list (p. 83), STORE 2 3D-object working memory (pp. 83 to 85), masking field plan cells (pp. 85 to 87), object list working memory (p. 87).
- Gated multipoles: first, second, third (competition) and fourth (incentive) layers, with habituative transmitter (pp. 88 to 89).
- Winner-take-all (p. 91).
- Drive representation r_k and sensory-drive heterarchy t_k (pp. 91 to 92).
- Motor memory (p. 93) and top-down readout with opponent layers (pp. 93 to 94).
- Arousal (mismatch) cell and sensory/motor arousal signals (p. 95). Arousal resets multipoles (p. 88).

## Equations

Labels are as printed. Transcriptions are from the 200 dpi page images. Where the printed page uses J_m (eq. 48) and the text uses I_m (eq. 49), both are noted.

| Label | What it defines | Equation (transcribed from image) | Variables | PDF page |
|---|---|---|---|---|
| (8) | effective focal length | f = z_O x_I / (x_I − x_O) | z_O target distance; x_I target image height; x_O target world height | 77 |
| (9) | world target height | x_O = x_I (f − z_O) / f | as (8) | 77 |
| (10) | head- and body-centred azimuth | α = arctan(x_O/z_O); P^a = α + α_HB | α_HB head-to-body angle | 77 |
| (11) | complement-coded OFF vector | a^c = 1 − a | a ON-cell responses | 78 |
| (12) | total Fuzzy ART input | I = (a, a^c) = (a_1 … a_M, a_1^c … a_M^c); L1 norm M | M dimension | 78 |
| (13) | category input (choice) | T_j(I) = \|I ∧ w_j\| / (α + \|w_j\|) | w_j category weights; α choice | 78 |
| (14) | winning category | T_J = max{T_j : j = 1…N} | N categories | 78 |
| (15) | fuzzy AND | (x ∧ y)_i = min(x_i, y_i) | | 78 |
| (16) | vector norm | \|x\| = Σ_i \|x_i\| | | 78 |
| (17) | resonance test | \|I ∧ w_j\| / \|I\| ≥ ρ | ρ vigilance | 78 |
| (18) | reset test | \|I ∧ w_j\| / \|I\| < ρ | | 79 |
| (19) | Fuzzy ART weight update | w_j(new) = β(I ∧ w_j(old)) + (1 − β) w_j(old) | β learning rate | 79 |
| (20) | undirectional transient cell | b_ij = U[g_ij(t+K) + g_ij(t)] for t < α; U[g_ij(t+K) − g_ij(t)] for t ≥ α | U(x) = 2 for x > 0, else 0; K frame interval; α = 0.2 s | 79 |
| (21) | undirectional input | g_ij(t) = 2 if h_ij(t) > ε, else 0 | h_ij grey value; ε = 0.5 | 79 |
| (22) | directional interneuron | dc^d_ij/dt = −c^d_ij + b_ij − 10[c^D_xy]^+ | d = L or R; D opposite direction, offset one unit | 80 |
| (23) | directional transient cell | de^d_ij/dt = 10(−e^d_ij + b_ij − 10[c^D_xy]^+) | as (22) | 80 |
| (24) | left hemifield decision | d^L = (1/N)(2/M) Σ_{i=1}^{N/4} ( Σ_{j=1}^{M/2} [ [e^L_{4i,j}]^+ − [e^R_{4i,j}]^+ ]^+ ) | N rows, M columns of the Motion Direction Hemifield Map | 80 |
| (25) | right hemifield decision | d^R = (1/N)(2/M) Σ_{i=1}^{N/4} ( Σ_{j=M/2+1}^{M} [ [e^R_{4i,j}]^+ − [e^L_{4i,j}]^+ ]^+ ) | as (24) | 80 |
| (26) | left attention cell | dl_1/dt = −A l_1 + G^L d^L | A = 0.5; G^L = 640 | 81 |
| (27) | Parvo attention cell | dp_1/dt = −A p_1 + G^P d^P | G^P from (29) | 81 |
| (28) | right attention cell | dr_1/dt = −A r_1 + G^R d^R | G^R = 640 | 81 |
| (29) | Parvo gain | G^P = 1.15 if Σ_k [t_k]^+ > Γ_t; 0.6 otherwise | Γ_t = 0.5 | 81 |
| (30) | Parvo salience | d^P = (D_MAX − P^d) / D_MAX | D_MAX = 21,000; P^d target distance | 81 |
| (31) | left competition | dl_2/dt = −A_1 l_2 + (B_1 − l_2) l_1 − (l_2 + E_1)(r_1 + p_1) | A_1 = 0.1; B_1 = 1; E_1 = 0.5 | 82 |
| (32) | Parvo competition | dp_2/dt = −A_1 p_2 + (B_1 − p_2) p_1 − (p_2 + E_1)(l_1 + r_1) | as (31) | 82 |
| (33) | right competition | dr_2/dt = −A_1 r_2 + (B_1 − r_2) r_1 − (r_2 + E_1)(l_1 + p_1) | as (31) | 82 |
| (34) | left decision | l_2^+ = [l_2 − Γ_c]^+ | Γ_c = 0.12 | 82 |
| (35) | Parvo decision | p_2^+ = [p_2 − Γ_c]^+ | as (34) | 82 |
| (36) | right decision | r_2^+ = [r_2 − Γ_c]^+ | as (34) | 82 |
| (37) | input on-off window | I_i(t) = 1 if α_i − t_i < t < t_i; 0 otherwise | α_i presentation duration; t_i offset time | 84 |
| (38) | input cell | dx_i/dt = (A I_i + y_i − x_i x − B x_i) I | x = Σ_k x_k; I = Σ_k I_k | 84 |
| (39) | stored memory cell | dy_i/dt = (x_i − y_i) I^C | I^C = 1 − I | 84 |
| (40) | summed input | dx/dt = (A I + y − x² − B x) I | y = Σ_k y_k | 84 |
| (41) | summed memory | dy/dt = (x − y) I^C | | 84 |
| (42) | steady state at offset | A + S_{i−1} − S_i² − B S_i ≅ 0 | S_i = x(t_i) | 84 |
| (43) | first-interval total | S_1 = 0.5(−B + sqrt(B² + 4A)) | S_0 = 0 | 84 |
| (44) | later-interval total | S_i = 0.5(−B + sqrt(B² + 4(A + S_{i−1}))), i > 1 | | 84 |
| (45) | cell values, closed form | x_1(t_1) = S_1; x_k(t_i) = x_k(t_{i−1}) / (S_i + B); x_k(t_k) = A / (S_i + B) | printed subscript on last term is t_k | 84 |
| (46) | STORE 2 threshold | z(t_i) = x(t_i) if x(t_i) > Γ_W; 0 otherwise | Γ_W = 0.0022 | 85 |
| (47) | normalization | H(t_i) = 1.5 z(t_i) / Σ_k z(t_k) | total activation 1.5 | 85 |
| (48) | plan cell dynamics | dx_i^(J)/dt = −x_i^(J) + (B_1 − x_i^(J)) { (11/(\|J\|+8)) Σ_{m∈J} J_m w_mi^(J) z_mi^(J) + D_1 f(x_i^(J)) } − F_2 (x_i^(J) + E_1) { Σ_{m,K} f(x_m^(K)) \|K\| (1 + \|K∩J\|) / Σ_{m,K} \|K\| (1 + \|K∩J\|) } | J_m printed here; text (eq. 49) writes I_m; B_1 = 1; F_2 = 500; E_1 = 10; D_1 = 50 | 86 |
| (49) | excitatory filter | (11/(\|J\|+8)) Σ_{m∈J} I_m w_mi^(J) z_mi^(J) | \|J\| = 1, 2, 3; z given on p. 86 | 86 |
| (50) | ART 1 weight learning | dw_mi^(J)/dt = f(x_i^(J)) [ (1 − w_mi^(J)) L I_m − K w_mi^(J) Σ_{n≠m} I_n ] | L = 2.0; K = 1.0 | 86 |
| (51) | learning gate | f(x) = ([x]^+)² / (1 + ([x]^+)²) | | 86 |
| (52) | learned weight at steady state | w_mi^(J) = L I_m / ((L − K) I_m + K Σ_{n=1}^{N} I_n) | N = 8 | 87 |
| (53) | inhibitory term | Σ_{m,K} f(x_m^(K)) \|K\| (1 + \|K∩J\|) / Σ_{m,K} \|K\| (1 + \|K∩J\|) | | 87 |
| (54) | gated multipole layer 1 | dp_ij/dt = −A_1 p_ij + (B_1 − p_ij)( C_1 y_i S_j (1 + D_1 f_u(u_ij)) + E_1 Σ_k [t_k]^+ w_kij^(2) + L ) − F_1 p_ij Σ_{k≠j} f_u(u_ik) | A_1 = 1; B_1 = 1; C_1 = 2; S_j = {1/6, 1/3, 1/2}; E_1 = 2; F_1 = 3; L = 10 when on | 88 |
| (55) | object list signal | y_i = ([x_i^(J)]^+)² / (0.1 + ([x_i^(J)]^+)²) | | 88 |
| (56) | feedback sigmoid | f_u(u) = α^N ([u]^+)^N / (α^N + θ([u]^+)^N) | α = 1.7; N = 5; θ = 9.8 | 88 |
| (57) | habituative transmitter | dv_ij/dt = (1 − v_ij) C_2 − F_2 v_ij p_ij | C_2 = 0.5; F_2 = 1.5 | 88 |
| (58) | layer 2 | dq_ij/dt = −A_2 q_ij + C_3 p_ij v_ij | A_2 = 1; C_3 = 1 | 89 |
| (59) | layer 3 choice | du_ij/dt = −A_3 u_ij + (B_2 − u_ij) g(q_ij) − F_3 u_ij Σ_{k≠j} g(q_ik) | A_3 = 7.5; B_2 = 170; F_3 = 0.5 | 89 |
| (60) | faster-than-linear | g(q) = ([q]^+)² | | 89 |
| (61) | layer 4 incentive | dz_ij/dt = −A_4 z_ij + (1 − z_ij) C_4 [u_ij]^+ (ε_1 + D_3 Σ_k [t_k]^+) | A_4 = 1; C_4 = 0.5; ε_1 = 0.1; D_3 = 0.5 | 89 |
| (62) | conditioned reinforcer, outstar | dw_ijk^(1)/dt = η N_ij^(2) p_ij (N_k^(1) r_k − w_ijk^(1)) | η = 1 | 89 |
| (63) | drive gate | N_k^(1) = 1 if t_k > 0; 0 otherwise | | 90 |
| (64) | channel gate | N_ij^(2) = 1 if u_ij > 1; 0 otherwise | | 90 |
| (65) | incentive, instar | dw_kij^(2)/dt = η N_ij^(2) p_ij ([t_k]^+ − w_kij^(2)) | η = 1 | 90 |
| (66) | winner-take-all | T(z_ij) = ([z_ij − Γ_2]^+)^N / (α^N + Σ_m Σ_n ([z_mn − Γ_2]^+)^N) | Γ_2 = 0.1; N = 240; α = 0.05 | 91 |
| (67) | drive representation | dr_k/dt = −A_5 r_k + (B_3 − r_k) [ (ε_2 + D̄_k)(Ū_k + Σ_Jmn p_mn w_kmn^(1)) − Γ_3 ]^+ | A_5 = 1; B_3 = 1.25; ε_2 = 0.01; Γ_3 = 0.025 | 92 |
| (68) | sensory-drive heterarchy | dt_k/dt = −t_k + (1 − t_k) g(r_k) − F_3 Σ_{m≠k} g(r_m) | F_3 = 0.5 | 92 |
| (69) | transfer | g(r_m) = 100 ([r_m]^+)² | | 92 |
| (70) | top-down sensory ON | dp^{s+}_{d/a}/dt = −p^{s+}_{d/a} + f(T) w^{s+}_{d/a} − t^+_{d/a} | T from (66); f from (72) | 93 |
| (71) | top-down sensory OFF | dp^{s−}_{d/a}/dt = −p^{s−}_{d/a} − f(T) w^{s−}_{d/a} + t^−_{d/a} | | 93 |
| (72) | signal function | f(ω) = 1 if ω > 0; 0 otherwise | | 93 |
| (73) | sensory second layer ON | dq^{s+}_{d/a}/dt = −q^{s+}_{d/a} + 2 p^{s+}_{d/a} + T_s | | 94 |
| (74) | sensory second layer OFF | dq^{s−}_{d/a}/dt = −q^{s−}_{d/a} + 2 p^{s−}_{d/a} + T_s | | 94 |
| (75) | tonic cell | T_s = f([p^{s+}_{d/a}]^+ + [p^{s−}_{d/a}]^+) | | 94 |
| (76) | sensory-motor third layer ON | ds^+_{d/a}/dt = −A s^+ + (1 − s^+)(q^{s+} + q^{m+}) − s^+ (q^{s−} + q^{m−}) | A = 0.01 | 94 |
| (77) | sensory-motor third layer OFF | ds^−_{d/a}/dt = −A s^− + (1 − s^−)(r^{s−} + r^{m−}) − s^− (r^{s+} + r^{m+}) | A = 0.01; r terms as printed | 94 |
| (78) | Planned DV ON | du^+_{d/a}/dt = −u^+ + s^+ − s^− | | 94 |
| (79) | Planned DV OFF | du^−_{d/a}/dt = −u^− + s^− − s^+ | | 94 |
| (80) | readout weight ON | dw^{s+}_{d/a}/dt = η f(T) GO‾^p_a (−p^{s+}_{d/a} − w^{s+}_{d/a}) | η = 1 | 94 |
| (81) | readout weight OFF | dw^{s−}_{d/a}/dt = η f(T) GO‾^p_a (−p^{s−}_{d/a} − w^{s−}_{d/a}) | as (80) | 95 |
| (82) | learning gate | GO‾^p_a = 1 − f(GO^p_a) | GO^p_a Parvo GO signal | 95 |
| (83) | sensory tonic cell | T_1 = [2 − g(p_d^{s+}) − g(p_d^{s−}) − g(p_a^{s+}) − g(p_a^{s−})]^+ | | 95 |
| (84) | motor tonic cell | T_2 = [2 − g(p_d^{m+}) − g(p_d^{m−}) − g(p_a^{m+}) − g(p_a^{m−})]^+ | | 95 |
| (85) | sigmoid | g(ω) = ([ω]^+)² / (0.25 + ([ω]^+)²) | 0.25 | 95 |
| (86) | mismatch cell | U_sm = g(t_d^+) + g(t_d^−) + g(t_a^+) + g(t_a^−) | t from (120), not on these pages | 95 |
| (87) | sensory arousal | A_s = 1 if U_sm − T_1 > 0.15; 0 otherwise | threshold 0.15 | 95 |

Count: 80 numbered equations, labels 8 to 87 as printed. The displayed but unnumbered expressions on these pages are the STORE 2 text fragments and the "and" that starts a further equation on p. 95 (not transcribed).

## Parameters

Symbol, value, units (as the text gives them, or "dimensionless"), page, use. Values with no unit are dimensionless.

| Symbol | Value | Units | Page | Used in |
|---|---|---|---|---|
| α (Fuzzy ART choice) | 0 | dimensionless | 78 | eq. 13 |
| ρ / "σ" (vigilance) | 0.995 | dimensionless | 79 | eqs. 17, 18. The text writes "σ = 0.995" for the choice made. The symbol in the equations is ρ. |
| β (learning rate) | 1 | dimensionless | 79 | eq. 19 |
| frame spacing, first | 35 × 2 | world units | 79 | A2 frame spacing |
| intra-doublet spacing | 35 × β, β = 1, 2, 3 | world units | 79 | slow, normal, motivated approach |
| ε (grey threshold) | 0.5 | grey level | 79 | eq. 21 |
| U(x) amplitude | 2 | dimensionless | 79 | eq. 20 |
| α (stimulus duration) | 0.2 | s | 79 | eq. 20 |
| inhibition gain (directional) | 10 | dimensionless | 80 | eqs. 22, 23 |
| integration time | 0.5 | s | 80 | directional response |
| A (spatial attention decay) | 0.5 | 1/time | 81 | eqs. 26 to 28 |
| G^L = G^R | 640 | dimensionless | 81 | eqs. 26, 28 |
| G^P, high | 1.15 | dimensionless | 81 | eq. 29 |
| G^P, low | 0.6 | dimensionless | 81 | eq. 29 |
| Γ_t | 0.5 | dimensionless | 81 | eq. 29 |
| D_MAX | 21,000 | world units | 81 | eq. 30 |
| A_1 | 0.1 | 1/time | 82 | eqs. 31 to 33 |
| B_1 (spatial) | 1 | dimensionless | 82 | eqs. 31 to 33 |
| E_1 (spatial) | 0.5 | dimensionless | 82 | eqs. 31 to 33 |
| Γ_c | 0.12 | dimensionless | 82 | eqs. 34 to 36 |
| Γ_M, nominal speed | 2 | counter units | 82 | Motor Plant step 4 |
| Γ_M, motivated speed | 1 | counter units | 82 | Motor Plant step 4 |
| motivated speed ratio | 2 × nominal | dimensionless | 82 | text |
| A (STORE 2 decay) | 0.01 | dimensionless | 84 | eqs. 38 to 45 |
| B (STORE 2) | 1.45 | dimensionless | 84 | eqs. 38 to 45 |
| Γ_W | 0.0022 | dimensionless | 85 | eq. 46 |
| total normalized activation | 1.5 | dimensionless | 85 | eq. 47 |
| list size | 8 (4 categories × 2 repeats) | items | 83, 85 | A4.2 |
| positive outputs, STORE 2 | 3 | cells | 83, 87 | text |
| B_1 (masking) | 1 | dimensionless | 86 | eq. 48 |
| F_2 (masking inhibition) | 500 | dimensionless | 86 | eq. 48 |
| E_1 (masking) | 10 | dimensionless | 86 | eq. 48 |
| D_1 (masking feedback) | 50 | dimensionless | 87 | eq. 48. Printed in the text after eq. (52) on p. 87, not on p. 86 |
| masking coefficients, \|J\| = 1 | {1.0} | dimensionless | 86 | eq. 49 |
| masking coefficients, \|J\| = 2 | {0.95, 1.05} | dimensionless | 86 | eq. 49 |
| masking coefficients, \|J\| = 3 | {0.95, 1.0, 1.05} | dimensionless | 86 | eq. 49 |
| normalizing term numerator | 11 (with \|J\| + 8) | dimensionless | 86 | eq. 49 |
| L (ART 1) | 2.0 | dimensionless | 86 to 87 | eqs. 50, 52 |
| K (ART 1) | 1.0 | dimensionless | 86 to 87 | eqs. 50, 52 |
| N (ART 1 inputs) | 8 | count | 87 | eq. 52 |
| η (learning rate, gated multipole) | 1 | dimensionless | 89, 90, 94, 95 | eqs. 62, 65, 80, 81 |
| A_1 (multipole) | 1 | dimensionless | 88 | eq. 54 |
| B_1 (multipole) | 1 | dimensionless | 88 | eq. 54 |
| C_1 | 2 | dimensionless | 88 | eq. 54 |
| S_j | {1/6, 1/3, 1/2} | dimensionless | 88 | eq. 54 |
| E_1 (incentive gain, multipole) | 2 | dimensionless | 88 | eq. 54 |
| F_1 | 3 | dimensionless | 88 | eq. 54 |
| L (arousal, on) | 10 | dimensionless | 88 | eq. 54 |
| α (feedback sigmoid) | 1.7 | dimensionless | 88 | eq. 56 |
| N (feedback exponent) | 5 | dimensionless | 88 | eq. 56 |
| θ | 9.8 | dimensionless | 88 | eq. 56 |
| D_1 (feedback gain, multipole) | 18 | dimensionless | 88 | eqs. 54, 56 |
| C_2 | 0.5 | dimensionless | 88 | eq. 57 |
| F_2 (depletion) | 1.5 | dimensionless | 88 | eq. 57 |
| A_2 | 1 | dimensionless | 89 | eq. 58 |
| C_3 | 1 | dimensionless | 89 | eq. 58 |
| A_3 | 7.5 | dimensionless | 89 | eq. 59 |
| B_2 | 170 | dimensionless | 89 | eq. 59 |
| F_3 (layer 3 inhibition) | 0.5 | dimensionless | 89 | eq. 59. Same symbol and value as the heterarchy F_3 in eq. 68, different equation. |
| A_4 | 1 | dimensionless | 89 | eq. 61 |
| C_4 | 0.5 | dimensionless | 89 | eq. 61 |
| ε_1 | 0.1 | dimensionless | 89 | eq. 61 |
| D_3 | 0.5 | dimensionless | 89 | eq. 61 |
| gate thresholds | t_k > 0; u_ij > 1 | dimensionless | 90 | eqs. 63, 64 |
| Γ_2 (winner-take-all) | 0.1 | dimensionless | 91 | eq. 66 |
| N (winner-take-all exponent) | 240 | dimensionless | 91 | eq. 66 |
| α (winner-take-all slope) | 0.05 | dimensionless | 91 | eq. 66 |
| A_5 | 1 | dimensionless | 92 | eq. 67 |
| B_3 | 1.25 | dimensionless | 92 | eq. 67 |
| ε_2 | 0.01 | dimensionless | 92 | eq. 67 |
| Γ_3 | 0.025 | dimensionless | 92 | eq. 67 |
| heterarchy gain | 100 | dimensionless | 92 | eq. 69 |
| F_3 (heterarchy inhibition) | 0.5 | dimensionless | 92 | eq. 68 |
| A (top-down decay) | 0.01 | dimensionless | 94 | eqs. 76, 77 |
| g denominator constant | 0.25 | dimensionless | 95 | eq. 85 |
| arousal threshold | 0.15 | dimensionless | 95 | eq. 87 |

No parameter table is printed on these pages. The table above lists the constants assigned values in the equations and text.

## Figures and tables

No figure or table is printed on pp. 77 to 95. Figures 1a, 2, 5, 7, 10, 14, 15, 17, 18 and 20 are cited in the text. Figure 2 (the Motor Plant) is cited on p. 82. They are on other pages of the report, not in this segment.

## Simulations

None on these pages. Section 3 (motivated choice, shuttling, shortest path, latent learning) is in later segments. The text here describes the Motivated Choice experiment (pp. 90 to 91) as a mechanism example, not a run.

## Claims, predictions, limits

- The authors state that the choice of parameters for eqs. 54 to 56 came from numerical search and simulation, and that "others are possible, owing to the robustness and flexibility of the model" (p. 88).
- Vigilance is set high so that long-range targets are discriminated (p. 79).
- The STORE 2 threshold is set so that no more than three cells are active at once (p. 85). The list algorithm stores at most four items, each repeated at most twice (p. 85).
- The Motor Plant counter is said to reduce false alarms from discrete-step noise (p. 82). No measurement is given here.
- The winner-take-all parameter search maximizes winner amplitude over conditions (p. 91). The search results are not reported on these pages.
- Latent learning from the exploratory signal U1 is stated as a mechanism (pp. 92, 95), with the experimental comparison deferred to Section 3.4.
- The authors say learning goes from reactive to planned responses "after repeated experience with a particular reward" (p. 87). The claim is not tested on these pages.

## Relations

- Builds on, cited as printed: Carpenter, Grossberg and Rosen (1991) (Fuzzy ART); Carpenter and Grossberg (1987) (ART 1 learning law); Zadeh (1965) (fuzzy AND); Schilling (1990) (perspective); Grossberg, Mingolla and Viswanathan (2001) (transient cells); Bradski, Carpenter and Grossberg (1992, 1994) (STORE 2, and STORE 3 for repeats); Cohen and Grossberg (1986, 1987), Grossberg (1978), Grossberg and Myers (2000) (masking fields); Grossberg (1972, 1980, 1984a) (habituative transmitter, gated outstar and instar); Bradski and Grossberg (1995), Carpenter and Ross (1993), Fazl, Grossberg and Mingolla (2007) (view-invariant categories; cited for dynamics, not implemented here).
- Replaces or departs from: STORE 3 is replaced by a simpler list algorithm for repeated items (p. 83). The text says this is "for simplicity".
- Algorithmic simplifications, stated: view-invariant learning is "realized algorithmically" (p. 83); STORE 2 is solved in closed form (p. 84); the Self-Organizing Map used in motor memory is "heuristic" (p. 93).
- Relies on for the summary of the whole model: the Magno stream is for left/right orienting only, so no vertical motion cells are used (p. 80).

## Forward and backward references

- Backward, defined earlier in this document (not in this segment): eq. 30 uses P^d, the distance field of the Reactive Visual TPV module (A1.1, p. 77). Eq. 10 uses α_HB. Section 2.6.2 (masking field, p. 85) and Section 2.6.5 (object list working memory, p. 87) are cross-references to part 2 of the report. I did not check `full_text` for these, so their definitions are not confirmed here.
- Forward, used here and defined later: eq. 101 (Parvo GO signal) and eq. 103 (approach GO signal GO^p_d), at pp. 83 and 95; eq. 105 (ERG), p. 83; eq. 116 (Reactive Visual TPV storage), p. 82; eq. 120 (calibrated NET movement t^±), p. 93 and 95. Section A9.3 (approach speeds and volition), A10 (NET movement) and Section 3 (simulations, including the latent learning Section 3.4) are cross-referenced. Those parts are in later segments. The eq. 86 variable t^± is defined at eq. 120. Eq. 88 is started at the foot of p. 95 and is in segment 6.
- Later parts are said to depend on this segment for: the Motivated WHAT and WHERE decisions T (eq. 66), the planned DVs u^± (eqs. 78, 79), the arousal signals A_s (eq. 87), and the gated multipole channels, which Section 3 simulates.

## Page log

page_view: p. 77 — Steps 9 and 10; A1.1 perspective transformation; eqs. 8 to 10; A1.2 start.
page_view: p. 78 — A1.2 Fuzzy ART; eqs. 11 to 17; complement coding; choice α = 0.
page_view: p. 79 — eqs. 18, 19; vigilance and learning rate; A2 Magno start; eqs. 20, 21 (transient cells, ε, α, U).
page_view: p. 80 — A2 directional interneurons and transient cells; eqs. 22 to 25 (hemifield decisions).
page_view: p. 81 — A2 end; A3 Spatial Attention; eqs. 26 to 30 (attention cells, Parvo gain, D_MAX).
page_view: p. 82 — A3 competition; eqs. 31 to 36; Motor Plant steps 1 to 5.
page_view: p. 83 — A3 step 6 (ERG); A4 Visual Memory System; A4.1 view-invariant learning; A4.2 start.
page_view: p. 84 — A4.2 STORE 2 equations; eqs. 37 to 45.
page_view: p. 85 — A4.2 thresholding and normalization; eqs. 46, 47; list algorithm; A4.3 start.
page_view: p. 86 — A4.3 masking field; eqs. 48 to 51; parameters B_1, F_2, E_1.
page_view: p. 87 — A4.3 steady state and inhibition; eqs. 52, 53; D_1 = 50 in the text after eq. 52; A4.4 object list memory; A4.5 start.
page_view: p. 88 — A4.5 gated multipole layer 1; eqs. 54 to 57.
page_view: p. 89 — A4.5 layers 2, 3, 4; eqs. 58 to 62.
page_view: p. 90 — A4.5 gates and outstar/instar learning; eqs. 63 to 65; Motivated Choice text.
page_view: p. 91 — A4.5 end; A4.6 winner-take-all; eq. 66; A5 start.
page_view: p. 92 — A5 drive representation; eq. 67; A6 sensory-drive heterarchy; eqs. 68, 69.
page_view: p. 93 — A7 motor memory (text only); A8 top-down readout; eqs. 70 to 72.
page_view: p. 94 — A8 opponent layers; eqs. 73 to 80.
page_view: p. 95 — eq. 81; A8 learning gate; A8.1 control signals; eqs. 82 to 87; dangling "and" at foot.

Bibliography pages: none in this segment (references begin p. 105).

## Words

About 3,900 words in this note, including the equation and parameter tables.

## Segment check

Counted: 80 numbered equations on pp. 77 to 95 (labels 8 to 87, each present once in the equation table). No unnumbered displayed equations are on these pages, apart from the dangling "and" at the foot of p. 95, which starts eq. 88 in segment 6. Printed section headings: all 22 listed with matching page ranges. Figures cited on these pages: 1a, 2, 5, 7, 10, 14, 15, 17, 18, 20 (no figure is printed). Page log: a line for every page 77 to 95, none missing.

Added: nothing. Every equation, parameter and heading in the text layer already had a row or entry.

Checked against the document (at least 15 items): eqs. 8, 9, 13, 20, 24, 29, 31, 45, 54, 56, 59, 66, 67, 76, 85, 87; parameters D_MAX = 21,000, Γ_W = 0.0022, B = 1.45, B_3 = 1.25; descriptions of the Motor Plant (p. 82), the Motivated Choice experiment (p. 90) and latent learning (p. 92). Eq. 67 was checked on the page image of p. 92 (the bars over D_k and U_k are printed). The other equations were checked against the text layer, not the page image.

Corrected:
- A4, IC linkage: "Each is linked to a view-invariant object category (IC) when the attention shifts away" changed to "Each is added to a list mapping it to a view-invariant object category (IC). A new IC is created when the attention shifts away." Basis: p. 83, A4.1 steps 2 and 3.
- Figure list: "Figures 5, 7, 10, 14, 15, 17, 18, 20 and Figure 1a" changed to add Figure 2, cited on p. 82 (Motor Plant).
