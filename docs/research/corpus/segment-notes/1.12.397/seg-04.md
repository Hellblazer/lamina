# Segment 4 of 5 (PDF pp. 58-76, printed pp. 56-74): tail of Section 2.2 and Appendix A, Appendix B

## Scope

PDF pages 58 to 76 (printed pages 56 to 74). No bibliography is in this segment; the references are cited inline and the reference list lies outside these pages. The segment begins partway through Section 2.2 (the developmental model, continued from printed p. 55) and continues through Appendix A (A.1 is headed before this segment; A.2 and A.3 are here) into Appendix B (B to B.4.1). It ends at equation (49), partway through B.4.1, on printed p. 74.

Printed headings on these pages, with printed page:
- Section 2.2 text, continued (p. 56)
- A.2 Habituative transmitter gates (p. 58)
- A.3 Learning of adaptive weights (p. 60)
- B Dynamics of 3D Necker cube Bistability (p. 61)
- B.1 V1 colinear bipole cell activation equations (p. 62)
- B.2 V1 angle cell activation equations (p. 66)
- B.3 V2 angle cells (p. 68); B.3.1 Activation equations (p. 68); B.3.2 Habituation of excitatory input (p. 71); B.3.3 Habituation of inhibitory input from V2 angle cells (p. 71); B.3.4 Habituation of inhibitory input from V2 disparity-gradient cells (p. 72)
- B.4 V2 disparity-gradient cells (p. 72); B.4.1 Activation Equations (p. 72)

The part of the document it covers: the layer 2/3A developmental model of V1 (the appendix gives the equations behind the self-organised colinear and non-colinear bipole cells of the developmental simulation, Figure 8), then the stereo-based Necker cube model of V1 and V2 layer 2/3A (colinear bipole cells, angle cells, disparity-gradient cells, and the habituative transmitters that let the network switch interpretations). The 3D model's bistability depends on the habituation terms in B.3.2 to B.3.4.

## Content by section

Section 2.2 continued (p. 56). Excitatory layer 2/3A cells (sixteen per position: eight cells for each of two orientations, horizontal and vertical) are given their long-range excitatory input from neighbouring positions and orientations, a bottom-up input I that is set by hand to match earlier simulations (Grossberg and Williamson 2001; Grossberg and Howe 2003; Grossberg and Raizada 2000; Figure 8c), and a bank of inhibitory interneurons, one per side (left, right, top, bottom).

A.1 (its heading is before this segment; the body begins on p. 57). Continues the description of the interneuron pool per excitatory cell. In the developmental runs each excitatory cell has four interneurons; in the Necker cube runs two or three.

A.2 Habituative transmitter gates (pp. 58-59). Defines the total input J (eq. 6) that gates each excitatory cell through a habituating transmitter h (eq. 7), with fast recovery below threshold epsilon and slower recovery above it. The habituation rate is set by B_h, the recovery rate by A_h. Explains why a cell that wins and habituates recovers before the competing interpretation habituates again.

Interneuron activity and its long-range drive are defined in eqs. (8) to (12): one interneuron per side receives the horizontal excitation from its own angular sector (L, R, T, B sectors, with theta(x,y) = tan(y/x)) and inhibits the others among its group.

A.3 Learning of adaptive weights (pp. 60-61). The long-range excitatory weights W develop by an instar law (eq. 13), so that each weight tracks the expected value of the presynaptic signal while the postsynaptic cell is active. The short-range inhibitory weights B+ (eq. 14) and B- (eq. 15) develop by outstar laws, so that inhibition tracks the excitation it is paired with. To save computation the weights are learned at one position and reused at all positions, justified by the claim that image statistics are the same across position. All weights start at zero. The developmental result is in Figure 8d (not in this segment's pages; see figures).

B (p. 61). Sets up the Necker cube simulations on the laminar circuit of Figure 2b, V1 and V2 layer 2/3A. Cell types: V1 colinear bipole cells (c), V1 non-colinear bipole or angle cells (n), V2 angle cells (a), V2 disparity-gradient cells (g). Indices: four orientations (vertical k=1, 45 degrees k=2, horizontal k=3, 135 degrees k=4), eight angles for the eight corners of the cube (l=1..8), three disparities (D1, D2, D3), three disparity gradients (m=0 positive, m=1 zero, m=2 negative). Habituation is on in V2 (excitatory and inhibitory transmitters), off in V1 layer 2/3A, because V1 has no competing interpretations to switch between.

B.1 V1 colinear bipole cells (pp. 62-66). Activation equation (16) for colinear cells c_ijkd with four inputs: long-range input from colinear neighbours on two sides (eqs. 17 to 19, with sign kernels), bottom-up input I_ijkd from layer 3B, inhibitory interneurons H^Ic (eq. 20), self-excitation (gamma3 term) and feedback from V2 disparity-gradient cells (gamma3 sum over o), and two inhibitory competitions: C^P from other colinear and angle cells at the same position and disparity (eq. 21), and C^S from perpendicular orientations at other positions (eqs. 22 and 23, the T-junction mechanism). The interneuron equation is eq. (24).

B.2 V1 angle cells (pp. 66-68). Angle cell n_ijld for eight corner types (Figure 9). Eq. (25) has long-range input from colinear bipole cells (eq. 26; weight kernel eq. 27, branch 1 of angle type 1 shown), bottom-up input summed over orientation (I^N), interneuron inhibition (eq. 28), self-feedback and feedback from V2 angle cells, and an inhibitory competition N^P from other angle and colinear cells across angles and orientations (eq. 29). Interneurons: eq. (30).

B.3 V2 angle cells (pp. 68-72). Activation a_ijld (eq. 31) with long-range input from V2 disparity-gradient cells (eq. 32, kernel eq. 33), bottom-up input I = [n - beta_n]+ from V1 angle cells, interneuron inhibition (eq. 34), and an inhibitory competition A^P (eq. 35) from other angle cells and disparity-gradient cells across disparity and angle, gated by inhibitory habituative transmitters. Interneurons: eq. (36). Habituation: excitatory total input J^a (eq. 37) gates h^aE (eq. 38); inhibitory transmitter for V2 angle cells h^aI (eq. 39) gates the inhibition from other angle cells; inhibitory transmitter for disparity-gradient cells h^gI (eq. 40) gates the inhibition from disparity-gradient cells. Habituation rate depends on the signal above threshold, so the inhibitory transmitters switch the network to the alternative interpretation before the current one falls below threshold.

B.4 V2 disparity-gradient cells (pp. 72-74, B.4.1 partly). Activation g_ijkdm for three disparity-gradient types (m) (eq. 41). Long-range input from other disparity-gradient cells at nearby positions and disparities (eq. 42; kernel described in B.4.4, outside this segment). Input I^g (eq. 43) combines the V1 colinear bipole signal (gamma2 term) with the V2 angle cell signal through a weight from angle type t=1 to horizontally oriented zero-gradient cells (eq. 44, sign kernel). Inhibitory input from interneurons H^Ig (eq. 45). Inhibitory input G^P (eq. 46) from V2 angle cells and disparity-gradient cells of other disparity and gradient, and G^S (eq. 47) from spatial and orientational competition (kernel eq. 48). Interneurons: eq. (49). B.4.1 ends on p. 74 with eq. (49) and the remaining paragraphs are not in this segment.

## Architecture and mechanisms

- Layer 2/3A excitatory cells, 16 per position (two orientations, eight cells each), p. 56, eq. 3.
- Habituative transmitter h gating the excitatory total input (developmental cells, eq. 7, p. 58; V2 angle cells eq. 38 and 39, p. 71; V2 disparity-gradient cells eq. 40, p. 72). Excitatory transmitters on V2 angle and disparity-gradient cells; inhibitory transmitters on V2 angle cells (p. 71) and disparity-gradient cells (p. 72). V1 layer 2/3A has no habituation (p. 62).
- Inhibitory interneurons, four per developmental cell (L, R, T, B) (p. 57, eqs. 5, 8 to 12, p. 59); two or three per cell in the Necker cube runs (PDF 60; printed 58).
- Instar learning of long-range excitatory weights (eq. 13, p. 60); outstar learning of short-range inhibitory weights (eqs. 14, 15, p. 60-61).
- Spatial and orientational competition producing T-junction sensitivity without T-junction operators (eqs. 22, 23, p. 65; eq. 47-48, p. 74), citing Grossberg 1994 and Kelly and Grossberg 2000.
- Bipole grouping: inhibition from interneurons normalises the total inhibition so a cell fires only with excitation from both sides (p. 57, p. 60).
- Colinear versus angle disambiguation through the C^P and N^P inhibitions (eqs. 21, 29, p. 65 and p. 67).
- Bottom-up input added to the long-range input, so a cell with bottom-up input can be modulated from one side (p. 57, p. 64, p. 67).

## Equations

Each numbered equation on these pages. Transcription is from the 200 dpi page images; "gamma" and "tau" are as printed. Labels are as printed.

| Label | Defines | Equation (transcribed) | Variables | PDF page |
|---|---|---|---|---|
| (3) | excitatory layer 2/3A activity z_ijkl | d/dt z_ijkl = -alpha z_ijkl + (1 - z_ijkl) h_ijkl (gamma1 [z_ijkl - tau1]+ + [H^E_ijkl + gamma2 I_ijkl - H^I_ijkl]+) - (1 + z_ijkl) sum over r != k, t != l [z_ijrt - tau2]+ | z activity; h habituative transmitter; I bottom-up; H^E, H^I; alpha, gamma1, gamma2, tau1, tau2 | 58 |
| (4) | long-range excitatory input H^E | H^E_ijkl = sum over pqr of W_pqrijkl exp(-((i-p)^2 + (j-q)^2)/sigma^2) (1/N) sum_t [z_pqrt - tau3]+ | W adaptive weight; sigma; N cell count; tau3 | 58 |
| (5) | inhibitory input H^I from interneurons | H^I_ijkl = sum over rfg of B+_ijrfgkl [s_ijrfg]+ | s interneuron activity; B+ outstar weight | 59 |
| (6) | total input J gating the transmitter | J_ijkl = gamma1 [z_ijkl - tau1]+ + [H^E_ijkl + gamma2 I_ijkl - H^I_ijkl]+ | J total input | 60 |
| (7) | habituative transmitter h | (1/delta) d/dt h_ijkl = (A_h + 1/(1 + theta [J_ijkl - epsilon]+)) (1 - h_ijkl) - B_h h_ijkl [J_ijkl - epsilon]+ | h transmitter; delta; A_h, B_h recovery and habituation rates; theta; epsilon threshold | 60 |
| (8) | interneuron activity s_ijklm | d/dt s_ijklm = -s_ijklm + H^Em_ijkl - s_ijklm sum over rfg of B-_ijrfgklm [s_ijrfg]+ | s; H^Em side input; B- inhibitory weight among interneurons | 61 |
| (9) | left-side long-range input H^EL | H^EL_ijkl = sum over pi*3/4 < theta(p-i,q-j) < pi*5/4, r of W_pqrijkl exp(-(...)/sigma) (1/N) sum_t [z_pqrt - tau3]+ | theta(x,y) = tan(y/x); sector L | 61 |
| (10) | right-side input H^ER | as (9), sector 7pi/4 < theta(p-i,q-j) < pi/4 (wrapping), r | sector R | 61 |
| (11) | top-side input H^ET | as (9), sector pi/4 < theta(p-i,q-j) < 3pi/4, r | sector T | 61 |
| (12) | bottom-side input H^EB | as (9), sector 5pi/4 < theta(p-i,q-j) < 7pi/4, r | sector B | 61 |
| (13) | instar learning of W | d/dt W_pqrijkl = [z_ijkl - tau4]+ ( (1/N) sum_t [z_pqrt - tau4] - W_pqrijkl ) | W; tau4 | 62 |
| (14) | outstar learning of B+ | d/dt B+_ijrfgkl = [s_ijrfg]+ (H^Eg_ijkl - B+_ijrfgkl) | B+; H^Eg | 62 |
| (15) | outstar learning of B- | d/dt B-_ijrfgklm = [s_ijrfg]+ ([s_ijklm]+ - B-_ijrfgklm) | B- | 63 |
| (16) | V1 colinear bipole activity c_ijkd | d/dt c_ijkd = -alpha_c c_ijkd + (1 - c_ijkd)(gamma1 [sum_v H^Ec_ijkdv + gamma2 I_ijkd - H^Ic_ijkd]+ + gamma3 [c_ijkd - beta_c]+ + gamma3 sum_o [g_ijkdo - beta_g]+) - (1 + c_ijkd)(C^P_ijkd + C^S_ijkd) | c colinear activity; d disparity; alpha_c; gamma1-3; beta_c; beta_g; I bottom-up | 64 |
| (17) | colinear long-range input H^Ec_ijkdv | H^Ec_ijkdv = sum over pq of W^c_pqijkv [c_pqkd - zeta_c]+ | v side (o left, 1 right); zeta_c | 66 |
| (18) | colinear kernel, side 1 (horizontal k=3) | W^c_pqij31 = [sign(i-p) exp(-((i-p)^2/sigma_p^2 + (j-q)^2/sigma_q^2))]+ | sigma_p, sigma_q | 66 |
| (19) | colinear kernel, side 2 | W^c_pqij32 = [sign(p-i) exp(-((i-p)^2/sigma_p^2 + (j-q)^2/sigma_q^2))]+ | as (18) | 66 |
| (20) | interneuron inhibition H^Ic_ijkd | H^Ic_ijkd = sum over rv of B^cc+_kr [s^c_ijrdv]+ + sum over tv of B^nc+_ktv [s^n_ijtdv]+ | s^c colinear interneurons; s^n angle interneurons | 66 |
| (21) | inhibition from other angle and colinear cells C^P | C^P_ijkd = gamma4 ( sum over r != k of [c_ijrd - beta_c]+ + sum over t of [n_ijtd - beta_n]+ ) | n angle activity | 67 |
| (22) | spatial/orientational competition C^S | C^S_ijkd = sum over r of Y_ijrd K(r - k) | K = 1 if |x| = 2, else 0 | 67 |
| (23) | spatial competition Y_ijrd | Y_ijrd = sum over pq of [c_pqrd - beta_c]+ exp(-((i-p)^2 + (j-q)^2)) | | 67 |
| (24) | colinear interneuron activity s^c_ijkdu | d/dt s^c_ijkdu = delta_I [ -s^c_ijkdu + H^Ec_ijkdu - s^c_ijkdu ( sum over rv of B^cc- [s^c_ijrdv]+ + sum over tv of B^nc- [s^n_ijtdv]+ ) ] | delta_I | 67 |
| (25) | V1 angle cell activity n_ijld | d/dt n_ijld = -alpha_n n_ijld + (1 - n_ijld)( gamma1 [sum_v H^En_ijldv + gamma2 I^N_ijd - H^In_ijld]+ + gamma3 [n_ijld - beta_n]+ + gamma3 [a_ijld - beta_a]+ ) - (1 - n_ijld) N^P_ijld | n angle activity; I^N; a V2 angle activity | 68 |
| (26) | angle long-range input H^En_ijldv | H^En_ijldv = sum over pqr of W^n_pqrijlv [c_pqrd - zeta_c]+ | | 68 |
| (27) | angle kernel, branch 1, type 1, horizontal | W^n_pq3ij11 = [sign(i-p) exp(-((i-p)^2/sigma_p^2 + (j-q)^2/sigma_p^2))]+ | sigma_p (used with sigma_p=4 in B.2 values) | 69 |
| (28) | angle interneuron inhibition H^In_ijld | H^In_ijld = sum over tv of B^nn+_ltv [s^n_ijtdv]+ + sum over rv of B^cn+_lrv [s^c_ijrdv]+ | | 69 |
| (29) | inhibition across angles and orientations N^P_ijld | N^P_ijld = gamma4 ( sum over t != l of [n_ijtd - beta_n]+ + sum over r of [c_ijrd - beta_c]+ ) | | 70 |
| (30) | angle interneuron activity s^n_ijldu | d/dt s^n_ijldu = delta_I [ -s^n_ijldu + H^En_ijldu - s^n_ijldu ( sum over tv of B^nn- [s^n_ijtdv]+ + sum over rv of B^cn- [s^c_ijrdv]+ ) ] | | 70 |
| (31) | V2 angle cell activity a_ijld | d/dt a_ijld = delta_E ( -alpha_a a_ijld + (1 - a_ijld) h^aE_ijld [ sum_v H^Ea_ijldv + gamma1 I_ijld - H^Ia_ijld ]+ - (1 + a_ijld) A^P_ijld ) | delta_E; alpha_a; h^aE excitatory transmitter; I_ijld = [n_ijld - beta_n]+ | 71 |
| (32) | V2 angle long-range input H^Ea_ijldv | H^Ea_ijldv = sum over pqr of W^a_pqrijlv sum over o of [g_pqrdo - zeta_g]+ | | 71 |
| (33) | V2 angle kernel, branch 1, type 1, horizontal | W^a_pq3ij11 = [sign(i-p) exp(-((i-p)^2/sigma_p^2 + (j-q)^2/sigma_p^2))]+ | | 71 |
| (34) | V2 angle inhibition H^Ia_ijld | H^Ia_ijld = sum over tv of B^aa+_ltv [s^a_ijtdv]+ + sum over rv of B^ga+_lrv sum over o of [s^g_ijrdov]+ | | 72 |
| (35) | inhibition from other V2 angle and disparity-gradient cells A^P_ijld | A^P_ijld = gamma3 ( sum over t != l, e != d of h^aI_ijte [a_ijte - beta_a]+ + sum over reo of h^gI_ijreo [g_ijreo - beta_g]+ ) | h^aI, h^gI inhibitory transmitters | 72 |
| (36) | V2 angle interneuron activity s^a_ijldu | d/dt s^a_ijldu = delta_I [ -s^a_ijldu + H^Ea_ijldu - s^a_ijldu ( sum over tv of B^aa- [s^a_ijtdv]+ + sum over rv of B^ga- sum over o of [s^g_ijrdov]+ ) ] | | 73 |
| (37) | total input to V2 angle cell J^a_ijld | J^a_ijld = [ sum over v of H^Ea_ijldv + gamma1 I_ijld - H^Ia_ijld ]+ | | 73 |
| (38) | excitatory transmitter h^aE | d/dt h^aE_ijld = (A_h + 1/(1 + theta [J^a_ijld - epsilon]+)) (1 - h^aE_ijld) - B_h h^aE_ijld [J^a_ijld - epsilon]+ | A_h = 0.0065, B_h = 0.0585, theta = 1000, epsilon = 0.3697 | 73 |
| (39) | inhibitory transmitter h^aI for V2 angle cells | d/dt h^aI_ijld = (A_h + 1/(1 + theta [a_ijld - beta_a]+)) (1 - h^aI_ijld) - B_h h^aI_ijld [a_ijld - beta_a]+ | no values printed beside eq. (39); the p. 72 text gives "A_h = 0.005, A_h = 0.03, theta = 1000, beta_a = 0.25", with the second value labelled A_h and no statement of which term it sets (see Parameters) | 73 |
| (40) | inhibitory transmitter h^gI for disparity-gradient cells | d/dt h^gI_ijkdm = (A_h + 1/(1 + theta [g_ijkdm - beta_g]+)) (1 - h^gI_ijkdm) - B_h h^gI_ijkdm [g_ijkdm - beta_g]+ | A_h = 0.005, B_h = 0.045, theta = 1000 | 74 |
| (41) | V2 disparity-gradient activity g_ijkdm | d/dt g_ijkdm = delta_E ( -alpha_g g_ijkdm + (1 - g_ijkdm) h^gE_ijkdm [ sum_v H^Eg_ijkdmv + gamma1 I^g_ijkdm - H^Ig_ijkdm ]+ - (1 + g_ijkdm)(G^P_ijkdm + G^S_ijkdm) ) | h^gE excitatory transmitter, eq. (51) (outside segment); alpha_g | 74 |
| (42) | disparity-gradient long-range input H^Eg_ijkdmv | H^Eg_ijkdmv = sum over pqe of W^g_pqeijkdmv [g_pqkem - zeta_g]+ | W^g kernel described in B.4.4 (outside segment) | 74 |
| (43) | disparity-gradient input I^g_ijkdm | I^g_ijkdm = gamma2 [c_ijkd - beta_c]+ + gamma3 sum over pqt of W^ga_pqtijkm [a_pqtd - zeta_a]+ | gamma2, gamma3 binocular and monocular weights (Section 5.4) | 75 |
| (44) | angle-to-gradient kernel, t=1, k=3, m=1 | W^ga_pq1ij31 = [sign(i-p) exp(-((i-p)^2/sigma_p^2 + (j-q)^2/sigma_p^2))]+ | | 75 |
| (45) | disparity-gradient inhibition H^Ig_ijkdm | H^Ig_ijkdm = sum over rov of B^gg+_krmo [s^g_ijrdov]+ + sum over tv of B^ag+_ktv [s^a_ijtdv]+ | | 75 |
| (46) | inhibition G^P_ijkdm | G^P_ijkdm = gamma4 ( sum over te of h^aI_ijte [a_ijte - beta_a]+ + sum over e != d, o != m of h^gI_ijkeo [g_ijkeo - beta_g]+ ) | | 76 |
| (47) | spatial/orientational competition G^S_ijkdm | G^S_ijkdm = sum over r of Y_ijrdm K(r - k) | | 76 |
| (48) | competition kernel Y_ijrdm | Y_ijrdm = sum over pq sum over o of h^gI_pqrdo [g_pqrdo - theta_g]+ exp(-((i-p)^2 + (j-q)^2)) | theta_g (distinct from theta in (7)) | 76 |
| (49) | disparity-gradient interneuron activity s^g_ijkdmu | d/dt s^g_ijkdmu = delta_I [ -s^g_ijkdmu + H^Ed_ijkdmu - s^g_ijkdmu ( sum over rov of B^gg- [s^g_ijrdov]+ + sum over tv of B^ag- [s^a_ijtdv]+ ) ] | | 76 |

Notes on the table. The printed text in (4) and (9) to (12) has the sector bounds as printed; the pi/4 and 7pi/4 bounds on (10) are printed as "7 pi/4 < theta < pi/4", so the wrap is implied. The "i-p" and "j-q" terms in the exponentials of (18), (19), (27), (33), (44) are shown as printed with separate sigma terms. Equation (41) is the disparity-gradient cell activity; its transmitter gate h^gE is defined in eq. (51), which lies outside this segment. Equation (42) uses a kernel defined in B.4.4, outside this segment.

## Parameters

Developmental model, p. 61 (eq. 3 to 15), values as printed: alpha = 0.5; gamma1 = 5; gamma2 = 0.1; epsilon = 0.1; sigma = 7; tau1 = 0.35; tau2 = 0.15; tau3 = 0.03; tau4 = 0.2; delta = 0.1; theta = 1000; A_h = 0.1; B_h = 1.0. Initial conditions W(0) = B+(0) = B-(0) = 0. Bottom-up input perturbation range plus or minus 0.002 (p. 57, uniform per cell, fixed across iterations). Interneurons per developmental cell: four (p. 57, p. 60).

V1 colinear cells, p. 66 (values printed on p. 66 following eq. 24): alpha_c = 0.6; gamma1 = 0.6; gamma2 = 1.67; gamma3 = 0.15; gamma4 = 5; beta_g = 0.3; zeta_c = 0.02; sigma_p = 3; sigma_q = 0.3; beta_c = 0.3; beta_n = 0.3; delta_I = 3. Interneuron weights: B^cc+_kr = 0.33 if k = r, else 0.01; B^nc+_ktv = 0.33 if the arm v of angle t is k, else 0.01; B^cc- = 0.33; B^nc- = 0.33.

V1 angle cells, p. 68 (printed after eq. 30): alpha_n = 0.6; gamma1 = 0.6; gamma2 = 1.67; gamma3 = 0.15; gamma4 = 5; beta_a = 0.3; zeta_c = 0.02; sigma_p = 4; sigma_q = 0.3; beta_n = 0.3; beta_c = 0.3; delta_I = 3. Interneuron weights: B^nn+_ltv = 0.33 if l and t share the branch of interneuron v, else 0.01; B^cn+_lrv = 0.33 if arm v of l is r, else 0.01; B^nn- = 0.33; B^cn- = 0.33.

V2 angle cells, p. 71 (printed after eq. 36): delta_E = 0.5; alpha_a = 0.8; gamma1 = 1.2; gamma2 = 0.7; gamma3 = 2.0; beta_n = 0.2; zeta_g = 0.1; sigma_p = 15; sigma_q = 0.1; beta_a = 0.25; beta_g = 0.1; delta_I = 3. Interneuron weights: B^aa+_ltv = 0.4 if same branch, else 0.01; B^ga+_lrv = 0.4 if arm v is r, else 0.01; B^aa- = 0.4; B^ga- = 0.4.

Habituation of excitatory input to V2 angle cells, p. 71: A_h = 0.0065; B_h = 0.0585; theta = 1000; epsilon = 0.3697.

Habituation of inhibitory input from V2 angle cells, p. 72: printed "A_h = 0.005, A_h = 0.03, theta = 1000, beta_a = 0.25". The second A_h is printed as such; the page labels both values A_h and does not say which term the second value sets, so it is recorded as printed.

Habituation of inhibitory input from V2 disparity-gradient cells, p. 72: A_h = 0.005; B_h = 0.045; theta = 1000.

Counts: 73 value-bearing parameter entries across Sections, counting a symbol once per section where it is given its own value. Necker cube index counts: four orientations, eight angles, three disparities, three disparity gradients (p. 61).

Parameters of V2 disparity-gradient cells (delta_E, alpha_g, gamma, theta_g, zeta_g, beta_g used in (41) to (49)) that are not given a value on these pages are, in the printed text, given on pages after this segment (B.4.2 and later, not in these pages).

## Figures and tables

- Figure 25 (printed p. 63; PDF p. 65): kernels. (a) V1 colinear bipole kernels for vertical, horizontal, and two oblique orientations; schematic plus kernel plots. (b) Disparity-gradient kernels across depth for positive, zero and negative gradients; schematic. (c) V1 angle kernels for eight angles, summed over orientation; schematic. (d) V2 angle kernels, slightly longer; schematic. (e) Activation of 75 disparity-gradient cells by each of eight angle cells; a computed activation pattern from the model's kernels, not data.
- Figure 8 (printed p. 56-57), referenced in this segment's text, lies outside this segment. Figure 8c is the bottom-up input (schematic input set), Figure 8d the developmental weights.
- Figure 9 (outside segment): the eight Necker cube corner types for the angle cells.
- Figure 2b (outside segment): the laminar circuit used for the Necker cube simulations.

No data plots, no experimental data in these pages.

## Simulations

1. Developmental self-organisation of layer 2/3A long-range and interneuron weights (Figure 8, p. 61). Protocol: weights are shown for cells at positions (p,q) in an 11x11 neighbourhood (p. 63), sixteen cells per position, bottom-up inputs from Figure 8c (outside these pages; the number of inputs is not stated on these pages), learning by eqs. 13 to 15 with the parameters above, weights start at zero, learned at one position and reused. Reported: weight kernels for each of the sixteen cells, shown in Figure 8d (not in these pages); the text says the simulation produces colinear bipole and non-colinear (angle) bipole cells. No quantitative result is given on these pages.
2. Necker cube bistability (Section B, parameters p. 61 onward). Protocol: laminar circuit of Figure 2b with V1 and V2 layer 2/3A; bottom-up inputs for three depths (D1 to D3) and eight corners; habituation on in V2 only; the eq. 7 transmitter recovery makes the network switch between interpretations. The results are not on these pages (Section 5 and beyond, outside this segment); what is on these pages is the parameter and equation specification.

## Claims, predictions, limits

- Claim (p. 56-57): the bottom-up input can modulate a layer 2/3A cell from one side because it is added to the long-range input.
- Claim (p. 60-61): the developmental weights generalise across position because image statistics are the same across position (stated as a hypothesis).
- Claim (p. 62): habituation is left out of V1 layer 2/3A because V1 has no competing interpretations to switch between; the paper says the V1 network would reach an equilibrium and stay there even if habituation were used.
- Claim (p. 62-63): habituation at different rates for recovery above and below threshold enables faster switching to the alternative Necker cube interpretation (B.3, p. 70-71 wording "helps the network to switch").
- Limit (p. 56): the bottom-up inputs I are generated by hand, not from images. The text says they are "generated by hand to be consistent with previous model simulation outputs."
- Limit (p. 62): the Necker simulations assume the selective horizontal connections have already developed, so only two or three interneurons per cell are used rather than four.
- Limit (p. 62): only eight angle types are included "to simplify the simulations".
- Limit (p. 56): the input perturbation is fixed per cell over all iterations.

## Relations

Builds on: Grossberg and Williamson 2001 (horizontal cell development; instar and outstar scheme, interneuron scheme), Grossberg and Howe 2003, Grossberg and Raizada 2000 (bottom-up input sources), Kelly and Grossberg 2000 (T-junction and depth-related inputs; the Necker input in Figure 9), Abbott et al. 1997, Tsodyks et al. 1998 (habituative transmitter), Grossberg 1969, 1976b, 1980 (habituative transmitter and outstar), Grossberg and Rudd 1992 (motion, recovery from habituation), Carpenter and Grossberg 1981 (photoreceptor adaptation). Kohonen 1989 and Grossberg 1976a, 1980 are cited for the instar law as the standard self-organising-map law. Callaway and Wiser 1996 is cited for layer 3B to layer 2/3A orientation specificity. Grossberg 1968, 1980 for the outstar. Grossberg 1994 and Kelly and Grossberg 2000 for the T-junction mechanism.

## Forward and backward references

- Eq. (3) refers back to eq. (7) (habituative transmitter, p. 58) and to Section 2.2.
- Eq. (5) and (8) refer to the interneuron equations of this segment; eq. (8) and eq. (4) refer to the same H^E definition.
- Eq. (31) refers to eq. (38) for the transmitter; eq. (41) refers to eq. (51) (outside this segment).
- B.4.4 (kernels for disparity-gradient cells, eq. 42): full text line 1010, outside this segment.
- A.1 body (p. 57): begins the interneuron description; its heading is before this segment, in full text line 666.
- Section 2.2 (developmental overview, p. 56 and 57): full text line 256 Figure 8 caption; Section 2.2 body is before this segment.
- Section 4.2 and 4.2.1 (bottom-up input for Necker cube, p. 62, p. 64): in the body of the paper, not in this segment (not located in full_text in this check).
- Section 3 (V2 angle cells selectively activate disparity-gradient cells, p. 73) and Section 5.4 (binocular and monocular weights gamma2, gamma3, p. 73): not in this segment; not located in full_text in this check.
- Figure 2b, Figure 9: see figures above.
- Later parts depend on this segment's equations for: the V2 disparity-gradient cell kernels (B.4.4), the disparity-gradient transmitter eq. (51), and the Necker cube simulation results of Section 5.

## Page log

- page_view: p. 58 (printed 56) — end of Section 2.2 text; eq. (3) excitatory activity; eq. (4) long-range input H^E.
- page_view: p. 59 (printed 57) — bottom-up input I; eq. (5) inhibitory input from interneurons; text on input perturbation.
- page_view: p. 60 (printed 58) — A.1 text continued; A.2 heading; eq. (6) total input J; eq. (7) habituative transmitter.
- page_view: p. 61 (printed 59) — interneuron pool text; eqs. (8) to (12) interneuron activity and side inputs.
- page_view: p. 62 (printed 60) — A.3 heading; eq. (13) instar; eq. (14) outstar B+.
- page_view: p. 63 (printed 61) — eq. (15) outstar B-; developmental parameter list; B heading; Necker setup text.
- page_view: p. 64 (printed 62) — B.1 heading; eq. (16) V1 colinear activity.
- page_view: p. 65 (printed 63) — Figure 25 (a) to (e), kernel schematics and plots; caption. Figure, no equations.
- page_view: p. 66 (printed 64) — eqs. (17), (18), (19) colinear long-range input and kernels; eq. (20) inhibition.
- page_view: p. 67 (printed 65) — eqs. (21), (22), (23) C^P, C^S, Y; eq. (24) interneurons.
- page_view: p. 68 (printed 66) — eqs. (25), (26); B.1 parameter values; B.2 heading.
- page_view: p. 69 (printed 67) — eq. (27) angle kernel; eq. (28) angle interneuron inhibition.
- page_view: p. 70 (printed 68) — eqs. (29), (30); B.2 values; B.3 and B.3.1 headings.
- page_view: p. 71 (printed 69) — eqs. (31), (32), (33).
- page_view: p. 72 (printed 70) — eqs. (34), (35).
- page_view: p. 73 (printed 71) — eqs. (36), (37), (38), (39); B.3.1, B.3.2 values; B.3.3 heading.
- page_view: p. 74 (printed 72) — B.3.3 and B.3.4 text and parameter values; eq. (40); B.4 and B.4.1 headings; eqs. (41), (42).
- page_view: p. 75 (printed 73) — eqs. (43), (44), (45); text on W^ga and gamma2, gamma3.
- page_view: p. 76 (printed 74) — eqs. (46), (47), (48), (49); segment ends at eq. (49).

## Segment check

Counted on the page images (PDF pp. 58 to 76): numbered equations (3) to (49), 47 in all, each with a row in the Equations table; none missing. Parameter tables on pp. 61, 66, 68, 71 and 72 are all present in Parameters. Figure 25 (PDF p. 65, printed p. 63) is the only figure on these pages and its five panels (a) to (e) are described. Printed section headings (A.2, A.3, B, B.1 to B.4.1, B.3.2 to B.3.4) are all present. The Page log has a line for every page from 58 to 76; no page was missing.

Checked against the page images: eqs (3), (4), (31), (32), (33), (34), (35), (36), (37), (38), (39), (40), (41), (42) (14 equations, every term and sign), parameter sets for V2 angle cells (p. 71, 12 values), the p. 71 habituation values A_h 0.0065, B_h 0.0585, theta 1000, epsilon 0.3697, and the p. 72 disparity-gradient habituation values A_h 0.005, B_h 0.045, theta 1000, plus Figure 25 (a) to (e). All match the note.

Corrected: the eq (39) row said the printed values were "A_h = 0.005, 'A_h = 0.03' (second value is almost certainly B_h ...)". Eq (39) itself has no printed values. The pair "A_h = 0.005, A_h = 0.03, theta = 1000, beta_a = 0.25" is printed in the B.3.3 text on p. 72, which the Parameters section already gives. The note's reading of the second A_h as a probable typo for B_h is a guess; the page prints A_h both times. Old: eq (39) row carries the 0.03 value. New: the 0.03 value belongs to the p. 72 text and is printed as A_h; the reading as B_h is unverified.

Not checked: the habituation prose on A.2 (p. 58 to 59, eq 7 threshold behaviour), the Claims and Limits paragraphs, and the Forward and backward references. Those rest on the note's own reading.
