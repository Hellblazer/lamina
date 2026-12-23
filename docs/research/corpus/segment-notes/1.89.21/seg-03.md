# Carpenter & Grossberg 1987, ART 1: segment 3 of 3 (PDF pp. 43-62, printed pp. 96-115)

## Scope

PDF pages 43 to 62, printed pages 96 to 115 (printed number = PDF page + 53). The segment starts in the middle of the proof of Theorem 5 and ends with the bibliography. Section headings as printed:

- Proof of Theorem 5 (continued), p. 96
- 21. Critical feature patterns and prototypes, p. 97
- 22. Direct access after learning self-stabilizes, p. 97 (Theorem 6, p. 98-100)
- 23. Order of search: mathematical analysis, p. 100 (Theorem 7 and Lemma 1, pp. 100-104)
- 24. Order of search: computer simulations, p. 104 (Figs. 12 and 13, pp. 104-105)
- 25. Biasing the network towards uncommitted nodes, p. 105
- 26. Computer simulation of self-scaling computational units: weighing the evidence, p. 106
- 27. Concluding remarks: self-stabilization and unitization within associative networks, p. 107
- Appendix, pp. 108-114 (constraints for the 2/3 Rule, Table 1 cited, four gain-control designs of Fig. 14)
- Acknowledgments and References 1-17, p. 114; References 18-40, p. 115

What this part does: it finishes the stability proof for category learning (Theorem 5), then proves that after learning has settled every input directly accesses the largest subset template it contains (Theorem 6). It then analyses the order in which F2 nodes are searched as a function of template sizes and the choice parameter L (Theorem 7, Lemma 1), with two worked search simulations (Figs. 12, 13) and a simulation of the self-scaling of the vigilance criterion (ABAB and CDCD sequences). It closes with the bias toward uncommitted nodes at large L and an appendix that shows the 2/3 Rule (attentional gain control at F1) holds under parameter constraints and gives four equivalent circuit realisations.

## Content by section

- Proof of Theorem 5, p. 96 (PDF 43). Completes the monotonicity argument: each LTM trace z_iJ changes only on trials where search ends at node v_J and the template V^(J) contracts; the number of contractions is finite (finitely many F1 nodes); no LTM trace changes after a finite time t = max{t_rj}. Cites the Subset Recoding Property (101), Corollary 2 (Sect. 20), Theorem 4 (earlier sections). Result: all LTM traces approach limits after finitely many trials.
- Section 21, p. 97 (PDF 44). Defines the critical feature pattern (the template V^(j)(t)), the Order Function (108), the Reset Function, and the Direct Access Conditions (110). Defines a prototype I* = V^(j), for which direct access and an optimal match at F1 hold even when the prototype was never presented. Claims Theorem 5 yields stable prototypes for arbitrary lists. Cites human recognition data [20, 22, 23].
- Section 22, p. 97-100 (PDF 44-47). Defines subset, superset and mixed templates (Fig. 11, p. 98). Theorem 6 (p. 98): after recognition learning self-stabilises, each input either has direct access to the node whose template is the largest subset template with respect to I, or I cannot be coded by any F2 node, in which case F2 has no uncommitted nodes. Proof on pp. 98-100 uses the Order Function, Reset Function and an inequality chain (115)-(116). Remark: when a list has more patterns than F2 nodes and rho is near 1, F2 need not code all inputs. Conjecture (p. 100): in fast learning, with n F2 nodes and a cyclic list of n patterns, each member gets direct access after at most n list presentations. Nested-set examples: decreasing size needs n presentations, increasing size needs one. Cites Grossberg and Stone [12] for consistency with priming and lexical decision data.
- Section 23, pp. 100-104 (PDF 47-50). Order Function (108) decomposed into two opposing tendencies (intersection versus template size). Theorem 7 (p. 100-101): under (117) L-1 <= 1/|I| and (118) |I| <= M-1, F2 nodes are searched in this order: subset templates by decreasing size; then, if no uncommitted coding is reached, superset and mixed templates by the conditions (119) and (120); uncommitted nodes code I when no learned template is activated. Lemma 1 (p. 101-102) gives the ordering conditions (121)-(122) and its proof through (123)-(128), using integer arguments. Proof of Theorem 7 (pp. 102-104) bounds O_j for uncommitted nodes with the Direct Access Inequality (54) and |I| <= M. Remark (p. 104): (120) does not follow automatically from (54) because |I∩V| can be much smaller than |I| for a mixed template.
- Section 24, pp. 104-105 (PDF 51-52). Two computer simulations of search order (Figs. 12, 13). Protocol and results in Simulations below.
- Section 25, p. 105-106 (PDF 52-53). Large L biases the network toward uncommitted nodes. Initial weights z_ij(0) = L/(L-1+M) (71). Inequality (142) (printed as an unnumbered display in this segment; cited as (142) in text) shows that as L grows, an uncommitted node is chosen over a coded node for unfamiliar I even at small rho. Weaker scaling and weaker subset-first search follow. Parameter L is the strength of bottom-up competition (Weber Law Rule, Sect. 12B).
- Section 26, pp. 106-107 (PDF 53-54). Explains the self-scaling of the criteria in the Fig. 7 simulation. Pattern A and B are coded in different categories; C and D (built from A and B by adding identical upper halves) are coded together, the difference being deleted as noise. Vigilance rho = 0.8 (p. 107). The mismatch inequality (147) explains why B resets v_M+1 on trial 2 but D does not reset v_M+3 on trial 6.
- Section 27, p. 107-108 (PDF 54-55). Concludes: code learning is progressive refinement of distinctions set by all input patterns; the matching process compares whole patterns; the F2 global choice is a special case of a more general F2 design. Discusses masking fields [9, 11, 12, 24-26, 36] as the generalisation needed for coding multiple groupings in levels F3 to Fn. Lists future generalisations: slow learning, forgetting, continuous inputs, Weber Law through STM competition (Sect. 12B). Points to preprocessing: pre-attentive segmentation [37-40] for vision, temporal-order STM patterns for speech [9, 11-13, 24, 26, 36].
- Appendix, pp. 108-114 (PDF 55-61). Table 1 (constraints on dimensionless parameters for the system of Sect. 18) is cited at p. 108 but is not reproduced on these pages; the full-text extraction places it before the appendix text. Derives the STM equations (A1)-(A3) with epsilon-fast F1 activity; steady states (A4), (A5); the 2/3 Rule as a set-valued function X (47); the constraints (A6)-(A10), summarised as max{1, D1} < B1 < 1 + D1 (p. 110), and the critical top-down strength z-bar = (B1 - 1)/D1 (p. 110). Fig. 14 (p. 111) gives four equivalent gain-control designs (a) to (d), with gain functions G1 to G4 defined on pp. 111-113 and STM equations (A11), (A16), (A21). Each design yields the same asymptote (A5) when F2 is active. Final statement (p. 114): a cell fires only if its active excitatory pathways outnumber its active inhibitory pathways, counting tonic hyperpolarisation as one input pathway.

## Architecture and mechanisms

- F1 STM field: nodes v_i, activity x_i, with bottom-up input I_i, top-down input sum_j f(x_j) z_ji, and shunting terms (1 - A1 x_i) and (B1 + C1 x_i). Epsilon-fast relative to LTM (p. 109).
- F2 choice node v_J: when active, f(x_J) = 1 and only its top-down template acts on F1 (A3, A5). Fig. 11 (p. 98) shows subset, superset and mixed templates relative to input I.
- Orienting subsystem: resets a node whose match R_j < rho (113); a reset resets all nodes with subset templates activated on that trial (Theorem 6 proof, p. 99).
- Attentional gain control (2/3 Rule): gain-control channel driven by F2 (excitatory or inhibitory) and by bottom-up input I (excitatory or inhibitory), with tonic activity (open circles, Fig. 14). Four designs (a) to (d) with polarity of tonic activity described on pp. 111-113.
- Weber Law (cross-referenced, Sect. 12B and 14): absolute bottom-up trace size depends inversely on |V|.
- Uncommitted nodes: initial LTM z_ij(0) = L/(L-1+M) (71), bounded by the Direct Access Inequality (54).

## Equations

Labels as printed (or as cited in text where the display itself carries no number in the image, marked "unnumbered; cited as ..."). Transcriptions are from the 200-dpi page images. "|x|" denotes cardinality; V^(j) is the template of F2 node j; I is the F1 input index set.

| # | Label | What it defines | Equation (transcribed) | Variables | PDF p. |
|---|---|---|---|---|---|
| 1 | (103) | Template learning inequality at the searched node | \|I ∩ V^(Jk)\| = \|I ∩ V^(Jk)(0)\| = \|I\| >= rho\|I\| | V template, rho vigilance, I input set | 43 |
| 2 | unnumbered | Template contraction, LTM increase | L/(L-1+\|V^(J)(t_k)\|) increases to L/(L-1+\|V^(J)(t_{k+1})\|) | L, V template | 43 |
| 3 | unnumbered; cited as Subset Recoding Property (101) | Template sizes decrease with each recoding | \|V^(J)(t_1)\| > \|V^(J)(t_2)\| > ... > \|V^(J)(t_rJ)\| | t_k recoding times | 43 |
| 4 | unnumbered | Time after which no LTM trace changes | t = max{t_rj^(j): j = M+1, M+2, ..., N} | M, N node indices | 43 |
| 5 | (108) | Order Function (as cited in text) | O_j = D2 L \|I ∩ V^(j)\| / (L-1+\|V^(j)\|) | D2, L, I, V | 44 |
| 6 | unnumbered | Reset Function | R_i = \|I ∩ V^(j)\| / \|I\| | R, I, V | 44 |
| 7 | (110) | Direct Access Conditions | O_j1 > max(O_j : j ≠ j1) and R_j1 >= rho | O, R, rho | 44 |
| 8 | (111) | Order Function for subset template (O_j = ... with \|V\|) | O_j = D2 L \|V^(j)\| / (L-1+\|V^(j)\|) | D2, L, V | 46 |
| 9 | unnumbered; cited (112) in text | Reset for subset template | R_j = \|I ∩ V^(j)\|/\|I\| = \|V^(j)\|/\|I\| | R, I, V | 46 |
| 10 | (113) | Reset criterion | R_j < rho | rho | 46 |
| 11 | (114) | Bound for first chosen node | O_j = D2L\|I∩V^(J)\|/(L-1+\|V^(J)\|) <= D2L\|V^(J)\|/(L-1+\|V^(J)\|) | J, j indices | 46 |
| 12 | (115) | Chain of inequalities for reset of non-subset first node | \|V^(J)\|/(L-1+\|V^(J)\|) < \|I∩V^(J)\|/(L-1+\|V^(J)\|) < rho\|I\|/(L-1+\|V^(J)\|) < rho\|I\|/(L-1+\|V^(j)\|) | rho, I | 46 |
| 13 | (116) | Reset of all F2 nodes | \|I ∩ V^(J)\| = \|V^(J)\| < rho\|I\| | J | 47 |
| 14 | unnumbered; in Theorem 7 text as (108) | Order Function display | O_j = D2L\|I∩V^(j)\| / (L-1+\|V^(j)\|) | as row 5 | 47 |
| 15 | (117) | Hypothesis for search order | L-1 <= 1/\|I\| | L, I | 47 |
| 16 | (118) | Hypothesis on input size | \|I\| <= M-1 | M | 48 |
| 17 | (119) | Condition for superset/mixed node to precede node J | \|V^(j)\| < \|V^(J)\| and \|I\|/\|V^(j)\| < \|I∩V^(j)\|/\|V^(j)\| | J, j | 48 |
| 18 | unnumbered; cited (120) in text | Condition for mixed node before uncommitted | L\|I∩V^(j)\|/(L-1+\|V^(j)\|) > sum_{i in I} z_ij(0) | z_ij(0), L | 48 |
| 19 | unnumbered; cited (121) | Lemma 1, first ordering condition | \|I∩V^(J)\|/\|V^(J)\| > \|I∩V^(j)\|/\|V^(j)\| | J, j | 48 |
| 20 | (122) | Lemma 1, second ordering condition | \|I∩V^(J)\|/\|V^(J)\| = \|I∩V^(j)\|/\|V^(j)\| and \|V^(J)\| > \|V^(j)\| | J, j | 48 |
| 21 | (123) | Reduced form of O_J > O_j | \|I∩V^(J)\|·\|V^(j)\| − \|I∩V^(j)\|·\|V^(J)\| + (L-1)[\|I∩V^(J)\| − \|I∩V^(j)\|] > 0 | L | 48 |
| 22 | unnumbered; cited (124) in text | Integer lower bound | \|I∩V^(J)\|·\|V^(j)\| − \|I∩V^(j)\|·\|V^(J)\| >= 1 > (\|I\|−1)/\|I\| | I | 49 |
| 23 | (125) | Integer consequence (text cites as (125)) | (display as row 22, second term) | I | 49 |
| 24 | (126) | Lower bound chain using (117) | ... > (L-1)(\|I\|-1) >= (L-1)[\|I∩V^(J)\| − \|I∩V^(j)\|] | L, I | 49 |
| 25 | (127) | Lemma 1 second case equality | \|I∩V^(J)\|·\|V^(j)\| − \|I∩V^(j)\|·\|V^(J)\| = 0 | J, j | 49 |
| 26 | (128) | Ratio above one | (\|I∩V^(J)\|/\|I∩V^(j)\|) = (\|V^(J)\|/\|V^(j)\|) > 1 | J, j | 49 |
| 27 | unnumbered; cited (131) | Direct access inequality (54) for uncommitted node | O_j < D2 L\|I\| / (L-1+M) | M, I, D2 | 49 |
| 28 | unnumbered | Bound through (117) | D2L\|I\|/(L-1+M) <= D2(\|I\|^{-1}+1)\|I\| = D2(1+\|I\|) | I, L | 49 |
| 29 | unnumbered | Bound using (118) | D2(1+\|I\|)/(\|I\|^{-1}+M) <= D2 M/(\|I\|^{-1}+M) < D2 | I, M | 50 |
| 30 | unnumbered | Lower bound on O_J | O_J >= D2 L·1/(L-1+1) = D2 | J | 50 |
| 31 | (135) (text) / unnumbered display | Order for superset template | O_J = D2 L \|I\| / (L-1+\|V^(J)\|) | J | 50 |
| 32 | (136) | Superset node before uncommitted node | O_J >= D2 L\|I\|/(L-1+M) > D2 sum_i z_ij(0) = O_j | J, j, M | 50 |
| 33 | unnumbered | Activation condition for superset node | \|I∩V^(J)\| = \|I\| >= rho\|I\| | J | 50 |
| 34 | (138) | Ratio comparison under (119) | \|I∩V^(J)\|/\|V^(J)\| = \|I\|/\|V^(J)\| < \|I∩V^(j)\|/\|V^(j)\| | J, j | 50 |
| 35 | unnumbered | Converse direction (O_J > O_j implies (119)) | \|I∩V^(J)\|/(L-1+\|V^(J)\|) > \|I∩V^(j)\|/(L-1+\|V^(j)\|) = \|I\|/(L-1+\|V^(J)\|) | J, j | 50 |
| 36 | (140) | Mixed template bound | \|I∩V^(j)\|·\|V^(j)\| − \|I\|·\|V^(j)\| > (L-1)[\|I\| − \|I∩V^(j)\|] > 0 | j | 51 |
| 37 | (71) | Initial LTM traces | z_ij(0) = L/(L-1+M) | L, M | 52 |
| 38 | unnumbered; cited (142) | Uncommitted node chosen before coded node | \|I∩V^(j)\|/(L-1+\|V^(j)\|) < \|I\|/(L-1+M); equivalently \|I∩V^(j)\|/\|I\| < (L-1+\|V^(j)\|)/(L-1+M); limit (L-1+\|V^(j)\|)/(L-1+M) -> 1 as L grows | L, M, j | 53 |
| 39 | unnumbered | Simulation mismatch equality | \|B\| − \|B∩V^(M+1)\| = 3 = \|D\| − \|D∩V^(M+3)\| | B, D, V | 53 |
| 40 | unnumbered; cited (146) | Overlap ratios | \|B∩V^(M+1)\|/\|B\| = 8/11 | B | 54 |
| 41 | (146) | Overlap ratio for D | \|D∩V^(M+3)\|/\|D\| = 14/17 | D | 54 |
| 42 | (147) | Vigilance bracket | \|B∩V^(M+1)\|/\|B\| < rho < \|D∩V^(M+3)\|/\|D\|, rho = 0.8 | rho, B, D | 54 |
| 43 | unnumbered; cited (A1), (A2) | General STM equation for F1 node i | epsilon dx_i/dt = −x_i + (1 − A1 x_i)(I_i + D1 sum_j f(x_j) z_ji) − (B1 + C1 x_i) sum_j f(x_j) | epsilon, A1, B1, C1, D1, f | 56 |
| 44 | unnumbered; cited (A1) | STM equation when F2 is inactive | dx_i/dt = −x_i + (1 − A1 x_i) I_i | A1 | 56 |
| 45 | (A3) | STM equation when node v_J active (f(x_J) = 1) | epsilon dx_i/dt = −x_i + (1 − A1 x_i)(I_i + D1 z_Ji) − (B1 + C1 x_i) | D1, z_Ji | 56 |
| 46 | (A4) | Steady state, F2 inactive | x_i ≅ I_i / (1 + A1 I_i) | A1 | 56 |
| 47 | (A5) | Steady state, v_J active | x_i ≅ (I_i + D1 z_Ji − B1) / (1 + A1(I_i + D1 z_Ji) + C1) | D1, B1, C1 | 56 |
| 48 | (47) | 2/3 Rule: set of active F1 nodes | X = I if F2 inactive; X = I ∩ V^(J) if v_J active | I, V | 56 |
| 49 | (A6) | Sign condition for x_i | x_i > 0 iff z_Ji > (B1 − I_i)/D1 | I_i, z_Ji | 56 |
| 50 | unnumbered; cited (A7) | Constraint, z_Ji = 1, I_i = 1 | 1 > (B1 − 1)/D1 | B1, D1 | 57 |
| 51 | unnumbered; cited (A8) | Constraint, z_Ji = 0, I_i = 1 | 0 < (B1 − 1)/D1 | B1, D1 | 57 |
| 52 | unnumbered; cited (A9) | Constraint, I_i = 0, z_Ji = 1 | 1 < B1/D1 | B1, D1 | 57 |
| 53 | unnumbered; summary of (A7)-(A9) | 2/3 Rule inequalities | max{1, D1} < B1 < 1 + D1 | B1, D1 | 57 |
| 54 | unnumbered; cited (A10) | Threshold for node v_i inactivity | z_Ji(t) <= (B1 − 1)/D1 | z_Ji | 57 |
| 55 | unnumbered | Critical top-down strength | z-bar = (B1 − 1)/D1 | z-bar | 57 |
| 56 | (A11) | Fig. 14a F1 STM equation | epsilon dx_i/dt = −x_i + (1 − A1 x_i)(I_i + D1 sum_j f(x_j) z_ji) − (B1 + C1 x_i) G1 | G1 | 58 |
| 57 | unnumbered | Fig. 14a gain G1 (cases) | G1 = 0 (I active, F2 inactive); 1 (I inactive, F2 active); 1 (both active); 0 (both inactive) | I, F2 indicators | 58 |
| 58 | unnumbered | Fig. 14b F1 STM equation | epsilon dx_i/dt = −x_i + (1 − A1 x_i)(I_i + D1 sum_j f(x_j) z_ji) − (B1 + C1 x_i) G2 | G2 | 59 |
| 59 | unnumbered | Fig. 14b gain G2 (cases) | G2 = 0 (I active, F2 inactive); 1 (I inactive, F2 active); 1 (both active); unlabelled case (both inactive) | I, F2 | 59 |
| 60 | unnumbered | Equilibrium, Fig. 14b, both inactive | x_i ≅ −B1 / (1 + C1) (negative; no output) | B1, C1 | 59 |
| 61 | (A16) | Fig. 14c F1 STM equation | epsilon dx_i/dt = −x_i + (1 − A1 x_i)(I_i + D1 sum_j f(x_j) z_ji + B1 G3) − (B1 + C1 x_i) | G3 | 59 |
| 62 | unnumbered | Fig. 14c gain G3 (cases) | G3 = 1 (I active, F2 inactive); 0 (I inactive, F2 active); 0 (both active); 1 (both inactive) | I, F2 | 60 |
| 63 | unnumbered | Equilibrium, Fig. 14c, I active, F2 inactive | x_i ≅ I_i / (1 + A1 I_i + A1 B1 + C1) | A1, B1, C1 | 60 |
| 64 | (A19) | Equilibrium, Fig. 14c, both inactive | x_i ≅ (B1 − B1)/(1 + A1 B1 + C1) = 0 | B1, C1 | 60 |
| 65 | (A21) | Fig. 14d F1 STM equation gain G4 | epsilon dx_i/dt = −x_i + (1 − A1 x_i)(I_i + D1 sum_j f(x_j) z_ji + B1 G4) − (B1 + C1 x_i); G4 = 1 (I active, F2 inactive), 0 (I inactive, F2 active), 0 (both active), 0 (both inactive) | G4 | 60 |
| 66 | unnumbered; cited (A18) | Fig. 14d equilibrium, I active, F2 inactive | not transcribed: no display on PDF pp. 60-61; p. 114 states only "(A18) holds" | I, B1, C1 | 61 |

Notes on the table. Rows 2, 3, 4, 6, 9, 14, 27 to 30, 35, 37 to 39 and 43 to 66 are displays printed without a number on these pages. Rows marked "cited" take their label from a citing sentence in the text. Row 66 (the Fig. 14d equilibrium, cited as (A18) on p. 114) has no display on the page images; the formula is not transcribed. Row 23 and row 24 are the same display read in two lines of the proof. Row 40 and row 41 are two ratio displays on p. 107.

## Parameters

- rho (vigilance) = 0.8, simulation of Sect. 26 (p. 107, eq. (147)).
- epsilon: 0 < epsilon << 1, STM time-scale ratio (p. 109). No value given.
- L: "L > 1" in the LTM competition term; Lemma 1 and Theorem 7 require L-1 small (p. 100, (117)). No value given on these pages.
- M, N: number of F1 nodes (M) and total F2 nodes (N); no value stated. The top-down template columns of Figs. 12-13 are numbered 1 to 9; the text does not say that these are the F1 nodes.
- A1, B1, C1, D1, D2: dimensionless model parameters constrained by Table 1 (cited p. 108; Table 1 not reproduced here). Constraints stated on pp. 109-110: max{1, D1} < B1 < 1 + D1; 1 > (B1 − 1)/D1; (B1 − 1)/D1 > 0; B1/D1 > 1; z-bar = (B1 − 1)/D1. Values not given.
- Table 1: not on these pages. Its text layer is garbled in the full extraction.
- Simulation set sizes read from the figures and text: Fig. 12, nine patterns presented once each (trial 9 final pattern); Fig. 13, eight patterns (final pattern coded by uncommitted node v_M+8). Ratios in Fig. 12: 9/10, 14/16 (= 7/8) for v_M+3, v_M+5, v_M+4; |V^(M+5)| = 16 > |V^(M+4)| = 8. The ratios 17/21 for v_M+7 and 14/18 for v_M+6 are printed in the Fig. 12 discussion on p. 105 (PDF 52), not for Fig. 13. Sect. 26: |B| − |B∩V^(M+1)| = 3 = |D| − |D∩V^(M+3)|.

## Figures and tables

- Fig. 11 (p. 98, PDF 45): schematic. Subset (a), superset (b), mixed (c) templates with respect to an input I on F1 and F2. Schematic.
- Fig. 12 (p. 104, PDF 51): computer simulation, nine input patterns, F2 search order and template recoding on trials 1 to 9 across F2 nodes v_M+1 to v_M+8. Simulation (search order and resulting categories). Shows subset templates searched first, then mixed, then superset recoded.
- Fig. 13 (p. 105, PDF 52): computer simulation, eight input patterns, no superset template on trial 8. Simulation. Shows subset search, mixed search, then coding by an uncommitted node. The ratios 17/21 (v_M+7) and 14/18 (v_M+6) belong to the Fig. 12 discussion on p. 105, not to Fig. 13.
- Fig. 14 (p. 111, PDF 58): schematic. Four design variations (a) to (d) for attentional gain control realising the 2/3 Rule at F1, with excitatory and inhibitory connections and tonic and phasic gain-control channels.
- Table 1 is cited (p. 108) and not reproduced in these pages.

## Simulations

1. Fig. 12 (p. 104). Nine patterns, each presented once; F2 nodes v_M+1 to v_M+8. Final input (trial 9): nodes v_M+1, v_M+2 (subset templates) searched first in decreasing size; then v_M+3, v_M+5, v_M+4 (mixed) in the order given by the ratio |I∩V|·|V|^{-1} (values 9/10, 14/16, 7/8); then the smallest superset template recoded. Parameter L small (L-1 small). Reported: the final pattern is coded by recoding the smallest superset template.
2. Fig. 13 (p. 105). Eight patterns. On trial 8 there is no superset template for the input; nodes searched: subset v_M+2, v_M+1; mixed v_M+4, v_M+6, v_M+5, v_M+7 (v_M+3 not searched because (120) fails); then uncommitted v_M+8 learns the input. Reported: an uncommitted node codes the input.
3. Sect. 26 (pp. 106-107). Presentation order ABAB on trials 1-4 (A coded by v_M+1 on trial 3, B by v_M+2 on trial 4); then CDCD on trials 5-8 (C and D coded by v_M+3). rho = 0.8. The difference between C and D is deleted from the template of v_M+3; the A/B difference is kept. Reported: B resets v_M+1 on trial 2 (ratio 8/11 < 0.8) and D does not reset v_M+3 on trial 6 (ratio 14/17 > 0.8). Inputs A, B, C, D are not specified in these pages beyond the construction described. Fig. 7 (earlier segment) is the source simulation referred to.

No simulation is described in Sects. 22, 23 (beyond the figures), 25 or the appendix.

## Claims, predictions, limits

- Theorem 5 (stable category learning, completed here): all LTM traces approach limits after finitely many trials for any finite binary list.
- Theorem 6: after self-stabilisation each input has direct access to its largest subset template node, or cannot be coded (F2 has no uncommitted nodes). Remark: F2 need not code all inputs when rho is near 1.
- Conjecture (p. 100, unproved): in fast learning with n F2 nodes and n cyclically presented patterns, each member gets direct access after at most n list presentations. Authors call n presentations the best possible bound for arbitrary lists; nested decreasing sets achieve n, increasing sets achieve one.
- Theorem 7 and Lemma 1: search order under L-1 <= 1/|I| and |I| <= M-1. The authors say (120) does not follow automatically from (54), so an uncommitted node may code I before a mixed-template node is activated.
- Large L: uncommitted nodes are preferred for unfamiliar inputs even at small rho (eq. 142); weaker automatic scaling and weaker subset-first search.
- Appendix: the 2/3 Rule holds under the Table 1 constraints; the four designs are dynamically equivalent (same asymptote (A5) when F2 active).
- Limits stated by authors: generalisations not treated (slow learning, forgetting, continuous inputs, Weber Law through STM competition) are deferred to future articles. Masking field design for higher F levels is not analysed (p. 108). Preprocessing stages are not characterised (p. 108).

## Relations

- Cited on these pages as the basis of the analysis: Grossberg and Stone 1986 [12] (priming and direct access, p. 97 and p. 100, consistent with lexical decision and recall data); Grossberg 1986 [11] (serial order, p. 108); Grossberg 1984 [36] (unitization and word recognition, pp. 104-108, the "masking field" and speech passages); Cohen and Grossberg 1986 [24-26] (masking fields, p. 108); Grossberg 1978 [9] and 1986 [11] with Grossberg and Stone 1986 [13] (temporal order and STM encoding for speech, p. 108). Carpenter and Grossberg in preparation [33] (Weber Law modulation) is not cited on pp. 96-115.
- Human data cited for prototypes and direct access: Posner 1973 [20]; Posner and Keele 1968, 1970 [22, 23], cited together as [20, 22, 23] on p. 97; Grossberg and Stone [12] on priming (p. 100). Smith and Medin 1981 [21] is in the reference list but is not cited on pp. 96-115.
- Vision preprocessing cited as prior work: Grossberg 1987 [37] and Grossberg and Mingolla 1985, 1987 [38-40] (p. 108).
- Nothing on these pages is said to extend, replace or contrast with works other than those listed. Authors do not discuss [14]-[19] here; these appear only in the reference list on pp. 114-115.

## Forward and backward references

- Model hypotheses, Sect. 18 (summary of the model): cited throughout the theorems here. Located in the full text at the "18. SUMMARY OF THE MODEL" heading (text line 848 of the full extraction). Table 1 is cited in the appendix; the Table 1 text layer is garbled in the full extraction at about line 919.
- Direct Access Inequality (54) and Template Learning Inequality (70): defined earlier in the full text (Sects. 13-20), cited here in Theorem 6 and Theorem 7.
- Subset Recoding Property (101), Corollary 2 (Sect. 20), Theorem 4 (learning on a single trial, full text line ~1024): cited in the Theorem 5 proof and in the monotonicity argument on p. 96.
- Equations (47), (52), (91), (92), (93), (79), (66): used in the proof of Theorem 5 and in the STM analysis; (47) is restated here (row 48).
- Weber Law Rule (Sect. 12B, 14) and automatic scaling (Sect. 2A): cited on pp. 105-107; defined earlier.
- Fig. 7 simulations: source of the ABAB/CDCD protocol (Sect. 26); defined earlier in the full text.
- Later parts depend on this segment for: Theorems 5 to 7 are the basis of the search-order and direct-access claims that the remaining sections of the full text (for example masking-field and generalisation remarks) refer back to; Table 1 and the 2/3 Rule constraints are the basis of the gain-control designs. Symbols D1, B1, C1, A1, D2, L and M are used throughout the appendix and Sect. 25 onwards.

## Page log

page_view: PDF p. 43 — printed p. 96: end of Theorem 5 proof, equations (103) and unnumbered template-contraction and time-bound displays, reference-free text.
page_view: PDF p. 44 — printed p. 97: Sect. 21 definitions, Order Function, Reset Function, Direct Access Conditions (110), prototype text.
page_view: PDF p. 45 — printed p. 98: Fig. 11 schematic of subset, superset and mixed templates; Sect. 22 text; Theorem 6 statement and first part of proof.
page_view: PDF p. 46 — printed p. 99: Theorem 6 proof, Order Function (111), Reset Function, (113), inequality chain (115).
page_view: PDF p. 47 — printed p. 100: end of Theorem 6 proof, (116), Sect. 22 discussion and conjecture, Sect. 23 Order Function (108), Theorem 7 statement with (117).
page_view: PDF p. 48 — printed p. 101: Theorem 7 hypotheses (118), search-order statement, conditions (119), (120), Lemma 1 statement with (121), (122).
page_view: PDF p. 49 — printed p. 102: Lemma 1 proof, (123)-(128), start of Theorem 7 proof, bound on O_j for uncommitted nodes.
page_view: PDF p. 50 — printed p. 103: Theorem 7 proof continued, (131)-(136), (138), superset and mixed comparisons.
page_view: PDF p. 51 — printed p. 104: end of Theorem 7 proof, (139), (140), Sect. 23 remark on (120), Sect. 24 start, Fig. 12 ratio text.
page_view: PDF p. 52 — printed p. 105: Fig. 12 (simulation, nine patterns) and caption; Fig. 13 start: text and (71).
page_view: PDF p. 53 — printed p. 106: Fig. 13 caption, Sect. 25 with (142) condition, Sect. 26 start and mismatch equality.
page_view: PDF p. 54 — printed p. 107: Sect. 26 ratio values (146), vigilance bracket (147), Sect. 27 start.
page_view: PDF p. 55 — printed p. 108: Sect. 27 text, masking fields and preprocessing, start of Appendix; no displayed equations.
page_view: PDF p. 56 — printed p. 109: Appendix STM equations (A1)-(A3), steady states (A4), (A5), 2/3 Rule set (47), (A6).
page_view: PDF p. 57 — printed p. 110: constraints (A7)-(A9), 2/3 Rule inequalities, (A10) threshold, z-bar, Fig. 14 introduction.
page_view: PDF p. 58 — printed p. 111: Fig. 14 four-panel schematic with caption; Fig. 14a equation (A11) and gain G1.
page_view: PDF p. 59 — printed p. 112: Fig. 14b equation and gain G2, equilibria, Fig. 14c start, (A16).
page_view: PDF p. 60 — printed p. 113: gain G3, equilibrium (A19), Fig. 14d, gain G4 and (A21).
page_view: PDF p. 61 — printed p. 114: end of Appendix text, firing rule, Acknowledgments, References 1-17 (bibliography, partial page).
page_view: PDF p. 62 — printed p. 115: References 18-40 (bibliography); no equations.

Bibliography pages: 61 (references 1-17 with the end of the appendix text above them) and 62 (references 18-40). Confirmed from images.

## Uncertain

- Row 66 (Fig. 14d equilibrium, cited as (A18)) and row 63 (Fig. 14c equilibrium) are read from displays where the image is partly degraded; the transcription follows the surrounding text.
- Numbering of some displays: several equations are displayed without a number in the image and their label comes from the text citing them ((112), (121), (124), (125), (131), (135), (139), (142), (A1), (A2), (A7)-(A10), (A11)). They are marked "unnumbered; cited as ..." in the table; the page did not print them.
- The Lemma 1 first condition (121) and the Theorem 7 integer bound (124) are displayed unnumbered on the page.
- The 2/3 Rule symbol is printed as a fraction-like glyph; the text here calls it the 2/3 Rule.
- Table 1 values and definitions of several symbols (A1, B1, C1, D1, D2, epsilon) are not on these pages; the constraints above are the ones the text states.
- Inputs A, B, C, D of Sect. 26 are not given numerically on these pages.

## Segment check

Counted: PDF pp. 43 to 62 rendered at 200 dpi and read, each listed in the Page log. Every displayed or numbered equation on the viewed pages has a row, and the numbered labels match the page. Cited-only items with no display on the viewed pages: (139), a text condition on p. 104 (|I ∩ V(j)| < |I| for a mixed template), and (A15), cited on p. 114 for the Fig. 14d case with I and F2 both inactive. Neither was added as a row.

Corrected: row 37 label from "unnumbered; cited (71)" to "(71)", since the display is numbered (71) on PDF p. 52. Row 66 transcription from "x_i ≅ (A18 form, as cited)" to "not transcribed", because no Fig. 14d equilibrium display appears on PDF pp. 60-61; p. 114 says only "(A18) holds". The note's sentence describing a partly obscured display was replaced to match.

Checked against the page image, 50-plus items: equations (103), the template contraction and Subset Recoding chain, (108), the Reset Function, (110), (111) to (128) including the (124) integer bound, (131) to (136), (138), (142), (146), (147), (71), the mismatch equality, (A3) to (A6), (47), the 2/3 Rule inequalities, (A10), z-bar, (A11) and G1, G2, G3, G4, (A16), (A19), (A21). Parameters: rho = 0.8 (p. 107), 0 < epsilon << 1 (p. 109), L - 1 small (p. 104). Figures: Fig. 11 (p. 98) subset, superset and mixed templates; Fig. 12 (p. 104) ratios 9/10, 14/16 and 7/8 with |V(M+5)| = 16 > 8; Fig. 13 (p. 105) search order and ratios 17/21 and 14/18; Fig. 14 (p. 111) gain cases for G1 to G4. No other changes.
