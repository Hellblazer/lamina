# Silver, Grossberg, Bullock, Histed, Miller (2011). Item-Order-Rank WM and SEF saccade selection. Segment 3 of 4: PDF pp. 33 to 48

## Scope

PDF pages 33 to 48, printed pages 33 to 48. Covered: the end of Section 3.4; Section 4 (Mathematical model) with Sections 4.1 to 4.13 in full on pp. 35 to 48, and Section 4.13 continuing onto p. 49 (not in this segment). Figure 17 (cell-type comparisons) sits on p. 34 with its caption on p. 35. Figure 18 (circuit diagrams) sits on p. 39.

Section headings as printed, with pages:
- 3.4 Temporal dynamics of multiple cell types (p. 33)
- 4. Mathematical model (p. 35)
- 4.1 Implementation and shunting equations (p. 35)
- 4.2 Visual inputs (p. 35)
- 4.3 Parietal area 7a (p. 36)
- 4.4 Lateral intraparietal cortex (p. 37)
- 4.5 Counting cells (p. 38)
- 4.6 Rank-sensitive craniotopic spatial working memory (p. 39)
- 4.7 Supplementary eye field cell populations (p. 41)
- 4.8 Supplementary eye field microstimulation (p. 44)
- 4.9 Frontal eye fields (p. 45)
- 4.10 Superior colliculus (p. 47)
- 4.11 Saccade production and remapping (p. 47)
- 4.12 Basal ganglia and gating (p. 47)
- 4.13 Gating readout from working memory (p. 47, continues on p. 48 and p. 49)

No bibliography pages are in this segment. The references begin on p. 56 (segment 4).

This part of the paper gives the model's equations. Section 3.4 says what the model's cell types are and which recorded cell types each one matches. Section 4 then writes each population as a membrane equation: the parietal cues (7a), LIP, the SPL counting cells, the prefrontal working memory (WM), the supplementary eye field (SEF), the frontal eye field (FEF), the superior colliculus (SC), and the three basal ganglia (BG) gate loops. The text is a description of the model as a set of ODEs, integrated by fourth-order Runge-Kutta in MATLAB (p. 35). Nothing here reports a simulation result; Section 4.8 gives the microstimulation protocol used later.

## Content by section

3.4 Temporal dynamics of multiple cell types (p. 33). The section states that model cells behave like electrophysiologically identified types. Four groups are named, with their citations as printed:
- Parietal transient onset cells P^Y, observed in PPC (Bisley et al., 2004). They fire at stimulus onset and then reduce their rate while the cue stays on. The section says cue presentations are detected through these cells.
- LIP movement cells P^L (Andersen, Essick & Siegel, 1987; Brown et al., 2004; Colby, Duhamel & Goldberg, 1996). They drive saccades and take part in gating.
- SEF rank-direction cells S^X_ir (Isoda & Tanji, 2002, 2003). Isoda & Tanji (2002) and Lu et al. (2002) are also cited for direction cells (S^O, not shown) and rank cells. The text says the model does not explicitly reproduce SEF rank cells. It hypothesises a continuum of SEF rank-direction cells, some purely rank-selective, some purely direction-selective, and some with the mixed responses shown.
- FEF presaccadic cells (Schall, 1991; Brown et al., 2004; Bruce & Goldberg, 1985; Hanes et al., 1995; Isoda & Tanji, 2003) against model output cells F^O. The text says presaccadic activity can appear in plan and output layers, and that plan cells can sometimes lead the saccade by a longer interval when other actions are needed first. FEF postsaccadic cells F^X (Bizzi, 1968; Brown et al., 2004; Schall, 1991) are activated by SC feedback and silence FEF excitation.
- Subcortical cells: SNr pausing cells G^N (Brown et al., 2004; Hikosaka & Wurtz, 1989), which release SC bursting cells C_i (Brown et al., 2004; Munoz & Wurtz, 1995). SC fixation cells C_i (Brown et al., 2004; Munoz & Wurtz, 1993) are active during fixation and pause during saccades.

4 and 4.1 (pp. 35). The model is a set of ODEs with shunting (membrane) form, Equation 1, with decay A, excitatory saturation B, and excitatory and inhibitory input terms. The text cites Grossberg (1973) and Hodgkin (1964). Figure 1 (cited, not on these pages) shows each cell type with its membrane variable.

4.2 Visual inputs (p. 35 to 36). The input space is a 9 by 9 grid, 81 positions, with cue indicator I_i (Equation 2). All cues are delayed 50 ms to match PPC visual latency (Bisley, Krishna & Goldberg, 2004). Inputs are allocentric. PPC is retinotopic and gain-modulated, so a shift map W^R (Equation 3) with eye-position index ε (1 to 81) converts input to retinotopic coordinates, and W^C (Equation 4) converts back to craniotopic. Simulations start at ε = 40. ε is updated after each saccade. A saccade occurs when any C_i exceeds θ = 0.3.

4.3 Parietal area 7a (p. 36 to 37). Three populations: input cells P^X (Equation 5), feedforward inhibitory interneurons P^I (Equation 6), and transient onset cells P^Y (Equation 8). The text says the transient comes from a feedforward inhibitory interneuron (Grossberg, 1970). The rectifying signal f1 (Equation 7) is zero below 0.1 and quadratic above it, so P^I stays silent at first and then becomes strongly active. P^Y is driven by f1(P^X) and truncated by a delayed inhibitory term. After the onset response P^Y falls below the level that excites WM cells. The text gives the reason for the transient: if overlapping cues were not separated in time, they would be instated into WM with the same rank. P^Y is the primary driver of WM.

4.4 Lateral intraparietal cortex (p. 37 to 38). LIP cells P^L (Equation 9) keep cue representations while the cue is present. They get three excitatory inputs: a sigmoid of P^Y (f2, Equation 10), FEF output F^O (weight 2), and a recurrent on-centre term f3(P^L) (Equation 11). Competition comes from an off-surround over other LIP positions k ≠ i (100 times the fourth power of the rectified P^L_k), and from 0.3 times F^O_k. The text says LIP and FEF must reach a consistent plan before a BG gate opens. It cites Brown et al. (2004) for the TELOS version of these cells, and Section 2.5 for the discussion of planned and reactive saccades.

4.5 Counting cells (p. 38). SPL counting cells P^C_r code the ordinal rank r of the current item. Only one is active at a time. The text says the counting cells are set algorithmically for simplicity, and cites Grossberg & Repin (2003) for a neural version. Table 1 (Section 2.1, cited, not on these pages) gives the three-node rank code. The section also says 7a, LIP and SPL together form the first stage for visual event sequences (Figure 18A).

4.6 Rank-sensitive craniotopic WM (p. 39 to 41). Two layers: excitatory WM cells M_ir indexed by craniotopic position i and rank r (Equation 12), and inhibitory interneurons M^Q_ir (Equation 16). The primacy gradient comes from the interneurons, and self-excitation holds the order. Input from PPC is 2μ W^P_i P^C_r times the W^C-mapped, thresholded 7a signal f5 (Equations 12, 13, 14, 15). The gate μ is 1 when the task uses WM and 0 otherwise (Equation 13). W^P is zero only at i = 41, so fixation activity does not enter WM (Equation 14). The self-excitatory feedback 0.7 f4(M_ir) υ_ir is thresholded (Equation 17) and carries multiplicative noise υ with mean 1 and standard deviation 1. The text says this noise is needed to reproduce Histed and Miller (2006) ordering effects, with probabilities estimated over several runs. Once an item is selected, the term 1000[S^Y_ir − 0.5]+ from SEF deletes it from WM (Equation 12). The text describes this as an inhibition-of-return mechanism that is rank-sensitive.

4.7 SEF cell populations (p. 41 to 44). Four populations form a habituative recurrent on-centre off-surround that selects plans from WM and excites FEF. S^X (Equation 18) is the input layer. It is driven by f4(M_ir), gated by the rehearsal gate R (cited as Equation 38, on p. 49), by microstimulation ζ_i, and by the ascending habituative gate Z^A. It is inhibited by S^I through f2. S^Y (Equation 22) is the second selection layer. It is driven by ζ_i and by 25 Z^D (S^X)^2, and inhibited by 15 S^Y f2(S^I). The habituative gates are Z^A (Equation 19) and Z^D (Equation 23). Both are habituated by a squared and a fourth-power term. S^I (Equation 20) is the interneuron off-surround. It is driven by ζ_i and by 2 times the sum of f7 over all other positions kq ≠ ir. S^O (Equation 24) is rank-insensitive. It is driven by 10 times the sum over r of f8(S^Y_ir), with a multiplicative FEF term 1 + 1.5 sum_j W^C f3(F^P_i), minus an off-surround. The text says S^O keeps item but not rank. The text also says the habituation gives an autonomous shut-off, because the later stages cannot send a rank-sensitive shut-off signal back to SEF. The model has no direct SPL-to-SEF input.

4.8 SEF microstimulation (p. 44 to 45). Microstimulation is a two-dimensional Gaussian kernel ζ_i (Equation 26), amplitude 0.4, σ = 3, over the 9 by 9 grid, with g_x and g_y converting index i to Cartesian coordinates. On when stimulation is applied, off when it stops. In the Histed and Miller (2006) task the stimulation lasts 900 ms, which the model says habituates the SEF selection system. Habituation is strongest at the stimulated centre and falls off with distance. The impact can outlast the stimulation through feedback and through closure of gates Z^D and Z^A.

4.9 Frontal eye fields (p. 45 to 47). FEF is retinotopic and has four fields: plan layer F^P (Equation 27), interneurons F^I (Equation 28), postsaccadic cells F^X (Equation 29), and output layer F^O (Equation 31). Plan cells are driven by S^O mapped retinotopically through W^R and by P^L. They are inhibited by F^I, by F^X, and by an off-surround from S^O. The text says the plan layer holds one plan at a time. The threshold in Equation 30 is θ = 0.3 and is used by F^X (Equation 29) to make postsaccadic responses uniform. Output cells F^O receive F^P multiplied by T_i, the thalamic output of the FEF BG loop (Equation 43, p. 50), and so stay silent until that loop opens. The SC-to-FEF feedback lacks a thalamic relay, which the text names as a simplification.

4.10 Superior colliculus (p. 47). One population C_i (Equation 32). It is driven by f7(P^L) with weight 50 and by f7(F^O) with weight 40, and inhibited by 800[G^N − 0.3]+ and a constant 10. Under baseline conditions SNr holds SC shut. SC releases only when G^N is inhibited.

4.11 Saccade production and remapping (p. 47). When any C_i passes θ = 0.3, a saccade is triggered and ε is set to the craniotopic location of i. The text says this propagates through W^R and W^C, so cues present now excite new parietal cells.

4.12 Basal ganglia and gating (p. 47). The model has three BG loops, each implemented as in TELOS (Brown et al., 2004). Each loop has direct and indirect striatal pathways, GPe and SNr, and each is a gate held closed by SNr. The direct pathway disinhibits its target, and the indirect pathway strengthens SNr through GPe.

4.13 Gating readout from WM (p. 47 to 48). Gate R controls the release of WM to SEF. Its striatal direct pathway has constant drive (Equation 33). Its indirect pathway is driven by LIP through a filter W^F that passes only the central position i = 41 (Equations 34, 35). The text says the indirect pathway is active only when a cue is being fixated. GPe (Equation 36) is silenced by indirect-pathway input. SNr (Equation 37) is held at high activity by a constant drive of 100 and is pushed down by the direct pathway (54) and by GPe (80).

## Architecture and mechanisms

Each stage below is named with its page.

- 7a input cells P^X, interneurons P^I, transient onset cells P^Y (Equations 5 to 8; p. 36 to 37, Figure 18A).
- LIP cells P^L with recurrent on-centre f3 and an off-surround over other positions (Equations 9 to 11; p. 37 to 38).
- SPL counting cells P^C_r, algorithmic, one active at a time (p. 38).
- Prefrontal WM, craniotopic: excitatory M_ir and interneurons M^Q with primacy gradient; gates μ and W^P; noise υ (Equations 12 to 17; p. 39 to 41; Figure 18B).
- SEF: input S^X, selection S^Y, interneuron S^I, output S^O, with habituative gates Z^A and Z^D (Equations 18 to 25; p. 41 to 44; Figure 18B).
- Microstimulation kernel ζ_i (Equation 26; p. 44).
- FEF: plan F^P, interneuron F^I, postsaccadic F^X, output F^O (Equations 27 to 31; p. 45 to 46; Figure 18C).
- SC: one population C_i with SNr inhibition (Equation 32; p. 47).
- Three BG loops: WM loop (R; Equations 33 to 38, of which 33 to 37 are on these pages), FEF loop (T; Equations 39 to 43, not on these pages), collicular loop (Equations 44 to 48, not on these pages) (p. 47 to 48).
- Coordinate maps: W^R (Equation 3), W^C (Equation 4), gate filter W^F (Equation 35).
- Mechanisms named in the text: shunting membrane dynamics (Eq 1); transient onset via feedforward inhibition (Eq 6 to 8); recurrent on-centre off-surround and primacy gradient (Eq 12, 16); habituative gates (Eq 19, 23); winner-take-all with feedforward and recurrent competition in SEF (Eq 18 to 22); inhibition of return by deletion from WM (Eq 12, term 1000[S^Y − 0.5]+); binary output threshold (Eq 25); Gaussian microstimulation (Eq 26); habituation-driven autonomous shut-off (p. 43).

## Equations

Each numbered equation on pp. 35 to 48 has one row. Transcriptions are from the 200 dpi page images. Variables are listed as they appear in the equation. The printed index is kept, including the index printed as i in Equation 5 (p. 36).

| Label as printed | What it defines | Equation as transcribed | Variables | PDF page |
|---|---|---|---|---|
| (1) | General shunting membrane equation | dx_i/dt = −A x_i + (B − x_i) I^E_i − x_i I^I_i | x_i activity; A decay; B saturation; I^E, I^I excitatory and inhibitory inputs | 35 |
| (2) | Binary cue indicator | I_i = 1 if a cue is present at position i; 0 otherwise | I_i; i in 1 to 81 | 35 |
| (3) | Retinotopic shift map | W^R_ijε = 1 if i + [41 − ε]+ = j + [ε − 41]+; 0 otherwise | i, j, ε (eye position) | 36 |
| (4) | Craniotopic shift map | W^C_ijε = 1 if i + [ε − 41]+ = j + [41 − ε]+; 0 otherwise | i, j, ε | 36 |
| (5) | 7a input cells | (1/10) dP^X_i/dt = −P^X_i + (1 − P^X_i)[sum_j W^R_ijε I_i] | P^X_i; W^R; I (index printed as i) | 36 |
| (6) | 7a feedforward inhibitory interneurons | (1/10) dP^I_i/dt = −P^I_i + (1 − P^I_i) f1(P^X_i) | P^I_i; f1 | 36 |
| (7) | Signal f1 | f1(x) = x^2 for x ≥ 0.1; 0 for x < 0.1 | x | 37 |
| (8) | 7a transient onset cells | (1/10) dP^Y_i/dt = 0.2 P^Y_i + (1 − P^Y_i) 20 f1(P^X_i) − 300 P^Y_i (P^I_i)^2 | P^Y_i; P^X_i; P^I_i. The printed term is +0.2 P^Y (text calls it decay) | 37 |
| (9) | LIP cells | (1/10) dP^L_i/dt = −P^L_i + (1 − P^L_i)[4 f2(P^Y_i) + 2 F^O_i + f3(P^L_i)] − P^L_i[1 + sum_{k≠i}(100([P^L_k]+)^4 + 0.3 F^O_k)] | P^L; F^O; f2; f3 | 37 |
| (10) | Sigmoid f2 | f2(x) = x^2 / (0.2^2 + x^2) | x | 38 |
| (11) | Sigmoid f3 | f3(x) = x^3 / (0.4^3 + x^3) | x | 38 |
| (12) | Prefrontal WM excitatory cells | dM_ir/dt = −0.1 M_ir + (1 − M_ir)[2μ W^P_i P^C_r sum_j W^C_ijε f5(P^Y_i) + 0.7 f4(M_ir) υ_ir] − M_ir[0.4 sum_{kq≠ir} M^Q_kq + 1000[S^Y_ir − 0.5]+] | M_ir; μ; W^P; P^C_r; W^C; f5; f4; υ noise; S^Y | 39 |
| (13) | WM gate μ | μ = 1 if the task uses WM; 0 otherwise | μ | 40 |
| (14) | Fixation weight | W^P_i = 1 for i ≠ 41; 0 for i = 41 | i | 40 |
| (15) | Signal f5 | f5(x) = x for x ≥ 0.4; 0 for x < 0.4 | x | 40 |
| (16) | WM interneurons | dM^Q_ir/dt = −0.1 M^Q_ir + (1 − M^Q_ir) 0.2 M_ir | M^Q; M | 41 |
| (17) | Signal f4 | f4(x) = x for x ≥ 0.05; 0 for x < 0.05 | x | 41 |
| (18) | SEF input layer | dS^X_ir/dt = −2 S^X_ir + (1 − S^X_ir)[ζ_i + 0.9 f4(M_ir) R + 10 Z^A_ir (S^Y_ir)^2] − S^X_ir f2(S^I_ir) | S^X; ζ microstimulation; R rehearsal gate; Z^A; S^I | 41 |
| (19) | Ascending habituative gate | dZ^A_ir/dt = 0.01(1 − Z^A_ir) − Z^A_ir[(S^Y_ir)^2 + 25 (S^Y_ir)^4] | Z^A; S^Y | 42 |
| (20) | SEF interneurons | (1/10) dS^I_ir/dt = −2 S^I_ir + (1 − S^I_ir)[ζ_i + 2 sum_{kq≠ir} f7(S^X_kq)] | S^I; ζ; S^X | 42 |
| (21) | Signal f7 | f7(x) = x^4 / (0.5^4 + x^4) | x | 42 |
| (22) | SEF selection layer | (1/10) dS^Y_ir/dt = −2 S^Y_ir + (1 − S^Y_ir)[ζ_i + 25 Z^D_ir (S^X_ir)^2] − 15 S^Y_ir f2(S^I_ir) | S^Y; ζ; Z^D; S^X; S^I | 42 |
| (23) | Descending habituative gate | dZ^D_ir/dt = 0.1(1 − Z^D_ir) − Z^D_ir[(S^X_ir)^2 + 20 (S^X_ir)^4] | Z^D; S^X | 43 |
| (24) | SEF output cells | (1/10) dS^O_i/dt = −S^O_i + (1 − S^O_i)[(ζ_i + 10 sum_r f8(S^Y_ir))(1 + 1.5 sum_j W^C_ijε f3(F^P_i))] − 0.6 S^O_i [sum_{k≠i} sum_j W^C_kjε f3(F^P_i)] | S^O; ζ; S^Y; f8; F^P; W^C | 44 |
| (25) | Heaviside f8 | f8(x) = 1 for x ≥ 0.5; 0 for x < 0.5 | x | 44 |
| (26) | Microstimulation kernel | ζ_i = 0.4 exp[−((g_x(i) − g_x(i0))^2 + (g_y(i) − g_y(i0))^2) / (2σ^2)] | ζ_i; i0 stimulation site; σ = 3; g_x(i) = floor((i−1)/9) + 1; g_y(i) = mod(i−1, 9) + 1 | 44 |
| (27) | FEF plan layer | (1/10) dF^P_i/dt = −2 F^P_i + (1 − F^P_i)[P^L_i + 20 sum_j W^R_ijε [S^O_i − 0.2]+] − F^P_i[2 F^I_i + 5 F^X_i + sum_{k≠i} sum_j W^R_ijε [S^O_i − 0.2]+] | F^P; P^L; S^O; F^I; F^X; W^R | 45 |
| (28) | FEF interneurons | (1/10) dF^I_i/dt = −0.1 F^I_i + (1 − F^I_i)[sum_{k≠i}(f2(F^P_k) + 0.8 P^L_k)] | F^I; F^P; P^L | 45 |
| (29) | FEF postsaccadic cells | dF^X_i/dt = −2 F^X_i + (1 − F^X_i) 100 f9(C_i) | F^X; C | 46 |
| (30) | Heaviside f9 | f9(x) = 1 for x > θ; 0 for x ≤ θ | x; θ = 0.3 | 46 |
| (31) | FEF output layer | (1/10) dF^O_i/dt = −F^O_i + (1 − F^O_i) 3 F^P_i T_i − 6 F^O_i F^X_i | F^O; F^P; T (thalamic gate, defined Eq 43); F^X | 46 |
| (32) | SC cells | dC_i/dt = (1 − C_i)[50 f7(P^L_i) + 40 f7(F^O_i)] − C_i[800[G^N_i − 0.3]+ + 10] | C; P^L; F^O; G^N (SNr, defined Eq 48) | 47 |
| (33) | WM-loop direct pathway | dM^D/dt = (1 − M^D) 50 − (M^D + 0.58) | M^D | 48 |
| (34) | WM-loop indirect pathway | dM^I/dt = (1 − M^I)[5 sum_i W^F_i [P^L_i − 0.25]+] − (M^I + 0.58) | M^I; W^F; P^L | 48 |
| (35) | Filter W^F | W^F_i = 0 for i ≠ 41; 1 for i = 41 | i | 48 |
| (36) | WM-loop GPe | dM^G/dt = (1 − M^G) 0.5 − (M^G + 1)[0.2 + 0.8 [M^I]+] | M^G; M^I | 48 |
| (37) | WM-loop SNr | dM^N/dt = (1 − M^N) 100 − (M^N + 1)[54 [M^D]+ + 80 [M^G]+] | M^N; M^D; M^G | 48 |

Equations 38 (on p. 49) and later are outside this segment.

## Parameters

Every constant given a value on pp. 33 to 48 is listed. Values are as printed. "Time scale" means the printed prefactor on dx/dt.

- Eq (1): A and B, no values given (p. 35).
- Sec 4.1: fourth-order Runge-Kutta, MATLAB (p. 35). No step size given.
- Sec 4.2: input grid 9 by 9 (81 positions), fixation index 41, initial eye position ε = 40, saccade threshold θ = 0.3, cue delay 50 ms (p. 35 to 36).
- Eq (3), (4): centre index 41 (p. 36).
- Eq (5), (6), (8), (9), (20), (22), (24), (27), (28), (31), time scale 1/10 (pp. 36 to 46).
- Eq (7): threshold 0.1; exponent 2 (p. 37).
- Eq (8): coefficient 0.2 on P^Y (printed +; text says decay); gain 20 on f1(P^X); inhibitory gain 300 on P^Y(P^I)^2 (p. 37).
- Eq (9): gains 4 on f2(P^Y), 2 on F^O, 1 on f3(P^L) and on P^L; off-surround 100 on ([P^L_k]+)^4; 0.3 on F^O_k (p. 37).
- Eq (10): half-saturation 0.2 (p. 38).
- Eq (11): half-saturation 0.4 (p. 38).
- Eq (12): decay 0.1; excitatory gain 2 (times μ); gain 0.7 on f4(M)υ; off-surround 0.4; inhibition 1000; threshold 0.5 on S^Y (p. 39).
- Eq (13), (14): μ ∈ {0, 1}; W^P = 0 at i = 41 (p. 40).
- Eq (15): threshold 0.4 (p. 40).
- Eq (16): decay 0.1; gain 0.2 (p. 41).
- Eq (17): threshold 0.05 (p. 41).
- Eq (18): decay 2; gain 0.9 on f4(M)R; gain 10 on Z^A(S^Y)^2 (p. 41).
- Eq (19): rate 0.01; coefficient 25 on (S^Y)^4 (p. 42).
- Eq (20): decay 2; gain 2 on sum f7 (p. 42).
- Eq (21): half-saturation 0.5; exponent 4 (p. 42).
- Eq (22): decay 2; gain 25 on Z^D(S^X)^2; gain 15 on S^Y f2(S^I) (p. 42).
- Eq (23): rate 0.1; coefficient 20 on (S^X)^4 (p. 43).
- Eq (24): decay 1; gain 10 on the sum of f8; gain 1.5 on the FEF term; 0.6 off-surround (p. 44).
- Eq (25): threshold 0.5 (p. 44).
- Eq (26): amplitude 0.4; σ = 3; 9 by 9 grid (p. 44). Histed & Miller stimulation length 900 ms (p. 45).
- Eq (27): decay 2; gain 20 on P^L-plus-W^R term, with threshold 0.2 on S^O; gain 2 on F^I; gain 5 on F^X (p. 45).
- Eq (28): decay 0.1; coefficient 0.8 on P^L_k (p. 45).
- Eq (29): decay 2; gain 100 (p. 46).
- Eq (30): θ = 0.3 (p. 46).
- Eq (31): decay 1 (implicit); gain 3 on F^P T; coefficient 6 on F^O F^X (p. 46).
- Eq (32): gain 50 on f7(P^L); gain 40 on f7(F^O); threshold 0.3 on G^N; gain 800; constant 10 (p. 47).
- Eq (33): gain 50; constant 0.58 (p. 48).
- Eq (34): gain 5; threshold 0.25; constant 0.58 (p. 48).
- Eq (35): W^F = 1 at i = 41 (p. 48).
- Eq (36): constant 0.5; 0.2; 0.8 (p. 48).
- Eq (37): constants 100, 54, 80 (p. 48).

Noise υ_ir: normally distributed, mean 1, standard deviation 1 (p. 41). Not stated: the noise seed, the sampling method, and the initial states of all cell populations.

## Figures and tables

- Figure 17 (p. 34, caption p. 35). Eight panels A to H. Each pairs a model trace with recorded data from Bisley et al. (2004), Colby et al. (1996), Isoda & Tanji (2002), Schall (1991), Hikosaka & Wurtz (1989), Munoz & Wurtz (1995, 1993). It is a simulation: the model traces are model output. The inputs for this figure are not stated in the text.
- Figure 18 (p. 39). Schematic. Panel A is the PPC circuit (7a, LIP, SPL counting cells). Panel B is the local PFC circuit (WM and SEF, with R gating). Panel C is the FEF circuit (plan and output layers with the BG gate). It is a wiring diagram, not data.
- Table in this segment: none. Table 1 is on p. 7 (outside this segment).

## Simulations

No simulation results are reported on pp. 33 to 48. The one simulation output here is the set of model traces in Figure 17 (p. 34), compared with the recorded data named in the caption. The protocol for it is not stated. Section 4.8 (pp. 44 to 45) states the Histed and Miller (2006) microstimulation settings as model inputs: Gaussian kernel with amplitude 0.4 and σ = 3, applied for 900 ms, and habituation strongest at the centre and decreasing with distance. Those results are reported later in the paper.

## Claims, predictions, limits

Stated in these pages.

- The model cells match the recorded cell types of Section 3.4 (p. 33), and Figure 17 shows the match (p. 34 to 35).
- The text says the transient onset response is needed so overlapping cues are instated with distinct ranks (p. 37).
- The text says the stochastic WM noise is needed for the Histed and Miller (2006) ordering results (p. 41).
- The text says SEF habituation supplies the shut-off, because later stages cannot send a rank-sensitive shut-off back to SEF (p. 43).
- The text says the plan layer holds one plan at a time and that the off-surround from S^O keeps the FEF output focused (p. 45 to 46).
- The text says SC-to-FEF feedback omits a thalamic relay (p. 46).
- The text says the model does not explicitly reproduce SEF rank cells, and hypothesises a continuum of rank-direction cells (p. 33).
- The text says the counting cells are updated algorithmically, not by equations (p. 38).
- The text says the model has no direct SPL-to-SEF input (p. 43).

## Relations

Built on, as cited in these pages:
- Grossberg (1973) and Hodgkin (1964) for shunting equations (p. 35).
- Bisley, Krishna & Goldberg (2004) for the 50 ms PPC latency (p. 36).
- Grossberg (1970) for the feedforward inhibitory interneuron (p. 36).
- Brown et al. (2004) for TELOS BG gating, FEF plan and output layers, and LIP (pp. 37, 45 to 48).
- Grossberg & Repin (2003) for counting cell updates (p. 38).
- Grossberg & Pearson (2008) for the WM two-layer network (p. 39) and for WM storage data (p. 41). The R gate is cited to Huerta & Kaas and Shook et al. below, not to this work.
- Gaudiano & Grossberg (1991) for the habituation law (p. 42).
- Histed & Miller (2006) and Yang et al. (2008) for SEF microstimulation (pp. 41, 42, 45; Yang et al. on p. 42).
- Huerta & Kaas (1990) and Shook, Schlag-Rey & Schlag (1991) for the thalamic gate R (p. 41).
- Hikosaka & Wurtz (1989), Munoz & Wurtz (1993, 1995), Schall (1991) for cell types (p. 33 to 34).

Contrasted or compared, as cited: Isoda & Tanji (2002, 2003) and Lu et al. (2002) for SEF rank-direction cells (p. 33, p. 42), where the text says the model does not reproduce rank cells.

## Forward and backward references

Backward (defined earlier, cited in these pages):
- Figure 1 (membrane variables, cited on p. 35), Figure 4 (BG loops, p. 41), Figure 2 (item, order and rank, p. 39), Table 1 (counting cell ranks, p. 38), Section 2.1 (rank coding), Section 2.2 (μ gate), Section 2.5 (BG and planned saccades, p. 37), Section 2.7 (craniotopic frame, cited in the text).
- The symbols I_i, ε, W^R, W^C, P^X, P^I, P^Y, P^L, P^C, M, M^Q, S^X, S^Y, S^I, S^O, F^P, F^I, F^X, F^O, C, G^N are introduced in this segment. Their earlier use in Figure 1 and Section 2 is not checked in full_text.

Forward (defined later; not on these pages):
- R (rehearsal gate, Equation 38, p. 49). Equation 18 uses R, and Section 4.13 defines the gate loop.
- T_i (FEF thalamic gate, Equation 43, p. 50). Equation 31 uses T_i and the text says T is disinhibited by the FEF BG loop.
- G^N_i in Equation 32 is the SNr of the collicular loop, defined by Equation 48 (p. 52).
- W^F in Equations 34 and 46 is the same filter as in Equation 35 (p. 48).
- Equation 45 (p. 51) defines f10, which is not on these pages.

What later parts depend on from these pages: the FEF and collicular equations (27 to 32) feed the rest of the oculomotor loop, and Sections 4.12 and 4.13 define the three gate loops whose equations (38 to 48) follow.

## Page log

page_view: p. 33 — Section 3.4 text (cell-type comparisons citing Figure 17A to H). No equations.
page_view: p. 34 — Figure 17 panels A to H (PPC onset, LIP movement, SEF rank-direction, FEF presaccadic and postsaccadic, SNr pause, SC burst and fixation), each with model and data traces.
page_view: p. 35 — Figure 17 caption, end of Section 3.4 continuation, Section 4 and 4.1 with Equation 1, Section 4.2 with Equation 2. Bibliography: no.
page_view: p. 36 — Section 4.2 text, Equations 3 to 6, Section 4.3 opening.
page_view: p. 37 — Equations 7 to 9, Section 4.3 and 4.4 text.
page_view: p. 38 — Equations 10 and 11, Section 4.4 and 4.5 text. No parameters beyond those listed.
page_view: p. 39 — Figure 18 panels A, B, C with caption; Section 4.6 opening; Equation 12.
page_view: p. 40 — Equations 13 to 15, Section 4.6 text.
page_view: p. 41 — Equations 16 and 17, Section 4.6 and 4.7 text, Equation 18 start.
page_view: p. 42 — Equations 19 to 22 and Section 4.7 text.
page_view: p. 43 — Equation 23, Section 4.7 text on the winner-take-all circuit.
page_view: p. 44 — Equation 24 (SEF output), Equation 25, Equation 26, Section 4.8 start.
page_view: p. 45 — Section 4.8 end and Section 4.9 start, Equations 27 and 28.
page_view: p. 46 — Equations 29 to 31, Section 4.9 text.
page_view: p. 47 — Equation 32, Sections 4.10 to 4.13 start.
page_view: p. 48 — Equations 33 to 37, Section 4.13 continuation (Equation 38 is on p. 49, outside this segment).

Bibliography pages in this segment: none (references begin p. 56).

## Uncertain

- Equation 5 prints the index of I as i inside a sum over j. The page image shows I_i. A port has to choose the intended index.
- Equation 9 is written with the F^O weight 2 and f3 coefficient 1. The image shows no explicit coefficient on f3(P^L); this note reads it as 1.
- Equation 24 has the inhibitory term with sums over k ≠ i and j, and f3(F^P_i) inside it, as printed. The image shows the summed term as printed. Its index use is as printed.
- Equation 12's term for μ is written 2μ W^P_i P^C_r. The text describes it as one excitatory term. Read as printed.

## Segment check

Counted on pp. 33 to 48: 37 numbered equations (1) to (37), all present; no unnumbered displayed equations; no parameter tables; two figures (17 on p. 34 with caption p. 35, 18 on p. 39); section headings 3.4, 4, 4.1 to 4.13 (all present at the printed pages). Added: nothing. Equation 38 and later are outside this segment.

Checked against the page images (pp. 36, 37, 42, 48): equations (3), (4), (5), (6), (7), (8), (9), (19), (20), (21), (22), (33), (34), (35), (36), (37), with their terms, signs, indices and coefficients, and the parameter values in them. Eq (8) prints +0.2 P^Y and the prose calls it decay, as the note records. No corrections. Figure 17 and 18 descriptions were checked against the page images of pp. 34 and 39 and the caption on p. 35. Equations (24), (26), (27), (28), (30) and (31) were checked against the page images of pp. 44 to 46 in the second verification.

Page log: one line for each of pp. 33 to 48, present. Pages 36, 37, 42 and 48 match their log lines.
