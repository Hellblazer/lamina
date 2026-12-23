# Segment 2 of 3: PDF pages 22 to 42 (printed pages 75 to 95)

## Scope

PDF pages 22 to 42, printed pages 75 to 95 of Carpenter and Grossberg (1987), "A massively parallel architecture for a self-organizing neural pattern recognition machine" (ART 1). Printed headings on these pages, with PDF page:

- Continuation of an unprinted section on competition among bottom-up LTM traces, pages 22 (the text opens mid-argument, after the choice of K2 and E_ji; the section it continues begins before PDF page 22 and is not in this segment).
- C. STM Reset System, page 23.
- 13. Direct access to subset and superset patterns, page 23.
- 14. Weber law rule and associative decay rule for bottom-up LTM traces, page 78 (Associative Decay Rule, Weber Law Rule), continuing to page 80.
- 15. Template learning rule and associative decay rule for top-down LTM traces, page 81.
- Definitions (Coding, Direct access, Fast learning, Asymptotic learning, Perfect learning), pages 82 to 84.
- 16. Direct access to nodes coding perfectly learned patterns, page 84 (Theorem 1), continuing to page 85.
- 17. Initial strengths of LTM traces: A. Direct access inequality, B. Template learning inequality, C. Activity-dependent nonspecific tuning, pages 86 to 88.
- 18. Summary of the model, pages 88 to 89, with Table 1 (parameter constraints) on page 89.
- 19. Order of search and stable choices in short-term memory, pages 90 to 92 (Order Function, Theorems 2 and 3).
- 20. Stable category learning, pages 92 to 95 (Theorem 4 on page 93; Corollaries 1 and 2 and Theorem 5 on pages 94 and 95).

What this part does: it turns the ART 1 model (binary input, F1 and F2 layers, orienting subsystem A, adaptive filter and top-down template) into a set of rules that can be checked analytically. It introduces the Weber law rule and the associative decay rule for bottom-up LTM traces (pages 77 to 80), the template learning rule for top-down traces (page 81), and the t rule that limits which F1 nodes stay active when a template is read out (page 82). It then proves that a perfectly learned F2 node gets direct access to its input (Theorem 1, page 84), states initial-value inequalities for the LTM traces (page 86 to 89), proves that the F2 search order is fixed by an order function (Theorems 2 and 3, pages 91 and 92), and proves that learning on one trial confirms the chosen node (Theorem 4, page 93). Theorem 5 (page 95) states that category learning stabilizes across trials for any binary input list; its proof is continued in the next segment.

PDF page 42 ends partway through the proof of Theorem 5. Its last words are "if an uncommitted". The bibliography is not in this segment.

## Content by section

Pages 75 to 76 (PDF 22 and 23). The text argues that the top-down choice gives K2 = E_ji = 1, and that the bottom-up choice E_ij is more complex, because the Weber law rule should be produced by competition among the bottom-up traces at each F2 node v_j (eq. 21). The authors state that the Weber rule could also be generated at F1 and that this is developed elsewhere, reference 33. They contrast the competition with Malsburg and Willshaw (reference 34), whose conservation of total synaptic strength does not generate the Weber rule. Section C (page 76) states the reset rule (eq. 23) and the F2 choice rule with a reset set J (eq. 24).

Section 13 (page 77, Fig. 10) argues that distinct but otherwise arbitrary patterns, including a subset pattern I(1) and a superset pattern I(2) of it, need to reach different F2 nodes. The text sets the requirement that the node for the subset has larger learned LTM traces than the node for the superset (Weber law), and that the superset's node must be reachable from the superset alone (associative decay). Fig. 10 is a four-panel schematic of learning and direct access.

Section 14 (pages 78 to 80) states two rules in words. The associative decay rule: LTM traces between an inactive F1 node and an active F2 node approach zero, so the learning is non-Hebbian (reference 35 is Hebb's postulate). The Weber law rule: traces on pathways joining active F1 and F2 nodes approach alpha/(beta + |I|). The section derives total inputs T11, T12, T21, T22 (eqs. 29 and 32), shows that the superset's node gets the larger input, and then derives both rules from the LTM equations (eqs. 36, 38 to 41). It also introduces the 2/3 rule, which limits X, the set of active F1 nodes, when F2 feeds back.

Section 15 (page 81) derives the template learning rule for top-down traces z_ji, combining the LTM laws into eq. 45. The text describes the two properties: the template goes to 1 where both nodes are active, and decays where the F2 node is active and the F1 node is not. Page 82 introduces the notation I, V(J), and X, and states the 2/3 rule as eq. 47. Eq. 49 gives the combined LTM law.

Definitions (pages 82 to 84). "Coding" is defined as an active F2 node that is not reset after its template is read out. Three possible reset causes are listed; the text says only the third (mismatch at F1, activating A) is allowed to reset the F2 choice. Inequality 50 is a necessary condition for that. Direct access is defined by the choice inequality 51. Fast learning (eqs. 52 and 53) takes the LTM traces to their asymptotes on each trial. Asymptotic and perfect learning are defined as an F2 node whose traces satisfy eqs. 52 and 53 with X equal to I or I intersected with V(J), and with X equal to I.

Theorem 1 (page 84 to 85). Statement: if L > 1 and initial bottom-up traces satisfy 0 < z_ij(0) < L/(L - 1 + M), then input I has direct access to an F2 node that has perfectly learned I. The proof shows the node is chosen first (eqs. 56 to 64, the key step is the chain of inequalities 61 to 63), keeps its choice after template read-out, avoids reset by the orienting subsystem, and does not learn further. Uncommitted nodes are checked against the same inequality.

Section 17 (pages 86 to 88). A. The direct access inequality: if initial bottom-up traces are above L/(L - 1 + |I|), violation of the inequality forces all uncommitted nodes to learn the same pattern (eq. 66). B. The template learning inequality: initial top-down traces must be above a critical strength z-bar = (B1 - 1)/D1, so that the template contains all of F1 at first (eq. 67 and the displayed inequality on page 87). C. Developmental tuning: an endogenous activity stage drives z_ij(0) toward L/(L - 1 + M) and z_ji(0) toward 1 (eq. 71), which is the largest value consistent with both inequalities.

Section 18 (pages 88 to 89). Lists the model hypotheses: binary input, the automatic bottom-up activation and 2/3 rule, the Weber law and bottom-up associative decay rules, the template learning and top-down associative decay rules, the reset rule, the F2 choice rule (page 88, unnumbered) and the F2 input function (eq. 74), the direct access and template learning inequalities, and fast learning (eq. 53). Table 1 (page 89) is a list of parameter constraints, transcribed in Parameters below.

Section 19 (pages 90 to 92). The text shows that the bottom-up input T_j of each F2 node at the start of a trial, O_j, sets the order in which F2 nodes are searched. Eq. 77 defines O_j, and eq. 80 is the order function: for a previously chosen node it is D2 L |I intersect V(J)| / (L - 1 + |V(J)|), and for an uncommitted node it is D2 times the sum of initial traces. Theorem 2 (page 91) says that reading out a node's template does not change the order of the chosen node's input relative to others (its proof uses eqs. 82 to 86). Theorem 3 (page 92) says the order of search is fixed by the O_j values regardless of the number of resets.

Section 20 (pages 92 to 95). Theorem 4 (page 93) says that learning on one trial only increases the chosen node's input T_J and leaves all others constant, so learning cannot trigger a reset. The proof uses an activity equation for F2 nodes (eq. 89) with a small time constant epsilon, and the monotone trace equations (eqs. 90 to 98). Corollary 1 (page 95, PDF 42) says an active F2 node is reset only by the orienting subsystem. Corollary 2 (page 95) says that a subset recoding leaves the template set as the intersection of I with the old template. Theorem 5 (page 95) states stable category learning. Its proof starts on page 95 and is continued in segment 3.

## Architecture and mechanisms

- F1 layer: M nodes x_i, binary input I, activity X (the set of active nodes). Pages 76 to 82 throughout.
- F2 layer: N nodes v_j, of which M+1 to N are uncommitted at the start of learning (page 76, eq. 24 and the text below it).
- Bottom-up adaptive filter z_ij from F1 node i to F2 node j, with a Weber law normalisation and a lateral competition term (eq. 21, page 75; eqs. 22 and 41 on pages 79 to 81).
- Top-down template z_ji from F2 node j to F1 node i (eqs. 42 to 45, page 81).
- Signal functions f(x_j) for F2 (eq. 24, page 76), and h(x_i) for F1 (page 79, h = 1 if x > 0).
- Orienting subsystem A, driven by an excitatory signal P per active input pathway and an inhibitory signal Q from F1 nodes with x_i > 0 (page 76). It resets F2 when the match ratio falls below rho = P/Q (eq. 23, and the reset rule on page 88).
- The 2/3 rule (page 81 and page 82): the template read-out changes X to I intersect V(J) when F2 is active. It is a mechanism that limits the set of F1 nodes that stay active (page 82, eq. 47).
- Competition: the mass-action term -z_ij h(x_k) K f(x_j) on page 75 and the lateral term in eq. 21 (page 75).
- Mismatch reset is the only reset allowed to change the F2 choice (page 83).

## Equations

Each row has the label as printed where a label appears in the image. Items marked "not labelled in image" were displayed on the page without a visible number; the text cites them by a number, which is given in the label column with that qualifier. n(X) denotes |X|, the number of elements in X, written without pipes. Transcriptions were read from the PDF page images at 200 dpi.

| Label | What it defines | Equation transcribed from image | Variables | PDF page |
| --- | --- | --- | --- | --- |
| (21) | Competition among bottom-up traces at node v_j | E_ij = h(x_i) + L^-1 sum over k not equal to i of h(x_k) | h signal function; L constant | 22 |
| unnumbered | Top-down choice, page 75 | K2 = E_ji = 1 | K2, E_ji | 22 |
| unnumbered | Constant K1 | K1 = KL | K1, K, L | 22 |
| unnumbered | Rewrite of eq. 18 with competition | dz_ij/dt = K f(x_j) [ (1 - z_ij) L h(x_i) - z_ij sum over k not equal to i of h(x_k) ] | z_ij; f, h; K, L | 22 |
| (23) | Reset rule: population A resets F2 | n(X)/n(I) < rho = P/Q | I input; X active F1 set; P, Q | 23 |
| (24) | F2 choice and search | f(x_j) = 1 if T_j = max{T_k : k in J}; 0 otherwise | J set of unreset F2 nodes | 23 |
| (25) | Weber asymptote of a bottom-up trace, page 78 | z_ij -> alpha / (beta + n(I)), alpha and beta positive | alpha, beta, n(I) | 25 |
| unnumbered | Subset/superset input, page 78 | T11 = alpha n(I(1)) / (beta + n(I(1))) | T11, alpha, beta | 25 |
| (29) | Total input to v(2) from subset pattern, page 78 | T12 = alpha n(I(1)) / (beta + n(I(2))) | T12, alpha, beta | 25 |
| (32) | Weber function | W(n(I)) = alpha n(I) / (beta + n(I)) | alpha, beta, n(I) | 26 |
| unnumbered | Total input to v(1) and to v(2), page 79 | T21 = alpha n(I(1)) / (beta + n(I(1))); T22 = alpha n(I(2)) / (beta + n(I(2))) | T21, T22 | 26 |
| unnumbered | Associative decay for inactive F1 node | dz_ij/dt = -K z_ij sum over k not equal to i of h(x_k) | K, z_ij | 27 |
| unnumbered | Sum of F1 signals, page 80 (cited as eq. 34) | sum over k = 1 to M of h(x_k) = n(I) | h, n(I) | 27 |
| (36) | Decay of trace from inactive F1 node | dz_ij/dt = -K z_ij n(X) | K, n(X) | 27 |
| unnumbered | Weber-law trace equation, page 80 (cited as eq. 38) | dz_ij/dt = K [ (1 - z_ij) L - z_ij (n(I) - 1) ] | L, K, n(I) | 27 |
| unnumbered | Equilibrium trace, page 80 (cited as eq. 39) | z_ij = alpha / (beta + n(I)), with alpha = L and beta = L - 1 | alpha, beta, L | 27 |
| unnumbered | Trace equation with feedback set X (cited as eq. 40) | dz_ij/dt = K [ (1 - z_ij) L - z_ij (n(X) - 1) ] | X set of active F1 nodes | 27 |
| (41) | Combined bottom-up LTM law | dz_ij/dt = K [ (1 - z_ij) L - z_ij (n(X) - 1) ] if v_i and v_j active; -K n(X) z_ij if v_i inactive and v_j active; 0 if v_j inactive | as above | 27 |
| (42) | Top-down LTM law from combined rules | dz_ji/dt = f(x_j) [ -z_ji + h(x_i) ] | z_ji, f, h | 28 |
| (43) | Trace decay with v_i inactive, v_j active | dz_ji/dt = -z_ji | z_ji | 28 |
| (44) | Trace growth with both active | dz_ji/dt = -z_ji + 1 | z_ji | 28 |
| (45) | Template learning rule, piecewise | dz_ji/dt = -z_ji + 1 if v_i and v_j active; -z_ji if v_i inactive and v_j active; 0 if v_j inactive | z_ji | 28 |
| (46) | Indicator of the input set I | I_i = 1 if i in I; 0 otherwise | I set of nodes with positive input | 29 |
| (47) | Set X of active F1 nodes under the 2/3 rule (cited as eq. 47; label not in image) | X = I if F2 inactive; X = I intersect V(J) if v_j active | V(J) template index set | 29 |
| (48) | Bottom-up trace law with X (cited as eq. 48; label not in image) | dz_ij/dt = K [ (1 - z_ij) L - z_ij (n(X) - 1) ] if i in X and f(x_j) = 1; -K n(X) z_ij if i not in X and f(x_j) = 1; 0 if f(x_j) = 0 | | 29 |
| (49) | Top-down trace law with X | dz_ji/dt = -z_ji + 1 if i in X and f(x_j) = 1; -z_ji if i not in X and f(x_j) = 1; 0 if f(x_j) = 0 | | 29 |
| unnumbered | Coding definition, page 83 | none (text only) | | 30 |
| (50) | Necessary condition to prevent reset | n(I intersect V(J)) >= rho n(I) | rho, V(J) | 30 |
| (51) | Direct access choice | sum over i in I of z_iJ > sum over i in I of z_ij, for all j not equal to J | I, z_iJ | 30 |
| unnumbered | Fast learning, bottom-up traces of any node active on the trial (cited as eq. 52) | z_iJ = L / (L - 1 + n(X)) if i in X; 0 if i not in X | L, X | 30 |
| (53) | Fast learning, top-down | z_Ji = 1 if i in X; 0 if i not in X | z_Ji, X | 30 |
| unnumbered | Perfectly learned node, page 84 (T_J, cited as eq. 56) | T_J = D2 sum over i in I of z_iJ; T_j = D2 sum over i in I of z_ij | D2 | 31 |
| unnumbered | Trace values of a perfectly learned node | z_iJ = L / (L - 1 + n(I)) if i in I; 0 if i not in I | L | 31 |
| unnumbered | Value of T_J (cited as eq. 57) | T_J = D2 L n(I) / (L - 1 + n(I)) | D2, L | 31 |
| unnumbered | Trace values of a previously committed node, page 85 (cited as eq. 59) | z_ij = L / (L - 1 + n(V(J))) if i in V(J); 0 otherwise | V(J) | 32 |
| unnumbered | Value of T_j (cited as eq. 60) | T_j = D2 L n(I intersect V(J)) / (L - 1 + n(V(J))) | | 32 |
| unnumbered | Inequality chain for T_J > T_j (cited as eqs. 61 to 63) | n(I) / (L - 1 + n(I)) > n(I intersect V(J)) / (L - 1 + n(V(J))) | | 32 |
| unnumbered | Uncommitted node bound (cited as eq. 64) | T_t >= D2 L n(I) / (L - 1 + M) > D2 sum over i in I of z_ij = T_j | M | 32 |
| (66) | Initial traces too large: bound on T_j | T_j = D2 sum over i in I of z_ij(0) > D2 L n(I) / (L - 1 + n(I)) | z_ij(0) | 33 |
| (67) | Full template condition | I intersect V(J)(0) = I for any I | V(J)(0) | 33 |
| unnumbered | 2/3 rule inequalities, page 87 | max{1, D1} < B1 < 1 + D1 | B1, D1 | 34 |
| unnumbered | Critical top-down strength, page 87 | z-bar = (B1 - 1) / D1 | z-bar, B1, D1 | 34 |
| unnumbered | Template learning inequality, page 87 | 1 >= z_ji(0) > z-bar | z_ji(0) | 34 |
| (71) | Developmental initial values | z_ij(0) ≅ L / (L - 1 + M); z_ji(0) ≅ 1 | M, L | 34 |
| unnumbered | Binary input, summary page 88 | I_i = 1 if i in I; 0 otherwise | | 35 |
| unnumbered | Summary model, bottom-up and top-down laws (restated from eqs. 48 and 49) | the same piecewise laws as eqs. 48 and 49 | | 35 |
| unnumbered | Summary reset rule | n(I intersect V(J)) / n(I) < rho = P/Q | | 35 |
| (74) | F2 input function | T_j = D2 sum over i in X of z_ij | D2, X | 35 |
| unnumbered | Direct access inequality, summary page 89 | 0 < z_ij(0) < L / (L - 1 + M) | | 36 |
| unnumbered | Template learning inequality, summary page 89 | 1 >= z_ji(0) > z-bar = (B1 - 1) / D1 | | 36 |
| (53) | Fast learning asymptotes, page 89 | z_ij = L / (L - 1 + n(X)) if i in X; 0 if i not in X; z_ji = 1 if i in X; 0 if i not in X | | 36 |
| (76) | Order of O_j values in search | O_j1 > O_j2 > O_j3 > ... | O_j | 37 |
| (77) | Order function, initial T_j | O_j = D2 sum over i in I of z_ij | | 37 |
| unnumbered | Trace on a previously chosen node (cited as eq. 78) | z_ij = L / (L - 1 + n(V(J))) for i in V(J) | | 37 |
| unnumbered | Order function formula (cited as eq. 79) | O_j = D2 sum over i in I intersect V(J) of z_ij | | 37 |
| (80) | Order function | O_j = D2 L n(I intersect V(J)) / (L - 1 + n(V(J))) if v_j was chosen before; O_j = D2 sum over i in I of z_ij(0) if v_j is uncommitted | | 37 |
| unnumbered | Trace bound from read-out (cited as eq. 81) | T_j = D2 L n(I intersect V(J) intersect V(j)) / (L - 1 + n(V(j))) | | 38 |
| (82) | T_j after template read-out | T_j = D2 sum over i in I intersect V(J) intersect V(j) of z_ij | | 38 |
| unnumbered | Inequality (cited as eq. 83) | T_j = D2 L n(I intersect V(J) intersect V(j)) / (L - 1 + n(V(j))) | | 38 |
| (84) | Bottom-up bound after read-out | T_j <= O_j | | 38 |
| (86) | Value after read-out (cited as eq. 86; label not in image) | T_J = O_J | | 38 |
| unnumbered | Theorem 3 search-order chain | O_j1 > max{ O_j : j not equal to j1 } | | 39 |
| (89) | Activity equation for F2 nodes during learning (cited as eq. 89; label not in image) | epsilon dx_i/dt = -x_i + (1 - A1 x_i)(I_i + D1 z_Ji) - (B1 + C1 x_i) | epsilon, A1, D1, B1, C1 | 40 |
| (90) | Sum for T_J during learning (cited as eq. 90; label not in image) | T_J(t) = D2 sum over i in I intersect V(J)(t0) of z_iJ(t) | | 41 |
| unnumbered | Trace at t0 (cited as eq. 92) | z_iJ(t0) = L / (L - 1 + n(V(J)(t0))) | | 41 |
| (93) | Traces at t0 equal initial traces, uncommitted node | z_iJ(t0) = z_iJ(0), i = 1 to M | | 41 |
| unnumbered | Limit of traces with X fixed (cited as eqs. 94 to 96) | z_iJ(t) approaches L / (L - 1 + n(I)) | | 41 |
| (98) | Reset condition during learning | n(X(t)) = n(X(t0)) >= rho n(I) | | 41 |
| unnumbered | Corollary 1 reset condition | n(I intersect V(J)) < rho n(I) | | 42 |
| unnumbered | Corollary 2 condition for subset recoding | n(I intersect V(J)(t0)) >= rho n(I) | | 42 |
| (101) | Subset recoding property | V(J)(t1) contains V(J)(t2) contains ... contains V(J)(t_r) | V(J)(t) | 42 |
| (102) | Search terminates at first node meeting the bound | n(I intersect V(j)) >= rho n(I) | | 42 |

Variables for the table: I is the input set; X the active F1 set; V(J) the top-down template index set of node J; L, K, alpha, beta, rho, P, Q, D1, D2, B1, C1, A1, epsilon, M as in the Parameters section.

## Parameters

- K: rate constant in the LTM laws, K = O(1), with K1 = KL (page 75; Table 1 page 89).
- L: learning constant, L > 1 (page 80 and Table 1 page 89; the Weber law exponent with alpha = L, beta = L - 1 on page 80).
- alpha and beta: positive constants of the Weber function, page 78 (eq. 25); equilibrium values alpha = L, beta = L - 1, page 80.
- M: number of F1 nodes, page 84 (Theorem 1 and Table 1).
- N: number of F2 nodes, with uncommitted nodes M+1 to N, page 76.
- rho: vigilance, 0 < rho <= 1, page 83 (Table 1 page 89); rho = P/Q, page 88.
- P: excitatory signal per active input pathway to A, page 76.
- Q: inhibitory signal from F1 nodes with x_i > 0 to A, page 76.
- K2 = E_ji = 1: top-down constants, page 75.
- E_ij = 1: bottom-up constant after the Weber rule is moved to F1, page 75 (E_ij is defined by eq. 21 in the competition form).
- D1: top-down scaling constant in the template learning inequality and in the activity equation, page 87 and page 93 (eq. 89).
- D2: scaling of the F2 input T_j, page 84 (eq. 56) onward.
- B1: constant with max{1, D1} < B1 < 1 + D1, page 87 (Table 1, page 89).
- z-bar = (B1 - 1)/D1: critical top-down LTM strength, page 87 (Table 1, page 89).
- A1 >= 0: constant in the activity equation, page 89 (Table 1); used on page 93 (eq. 89).
- C1 >= 0: constant in the activity equation, page 89 (Table 1); used on page 93 (eq. 89).
- epsilon: small time constant, 0 < epsilon << 1, page 89 (Table 1), used on page 93.
- z_ij(0) bound: 0 < z_ij(0) < L / (L - 1 + M), page 89 (Table 1) and page 86.
- z_ji(0) bound: 1 >= z_ji(0) > z-bar, page 89 (Table 1).
- I_i, f, g, h: range 0 <= I_i, f, g, h <= 1, page 89 (Table 1).
- Initial values chosen by the developmental stage: z_ij(0) ≅ L / (L - 1 + M) and z_ji(0) ≅ 1, page 87 (eq. 71).

Table 1 (page 89) is transcribed in full in the list above. Its rows, in the order printed: A1 >= 0; C1 >= 0; max{1, D1} < B1 < 1 + D1; 0 < epsilon << 1; K = O(1); L > 1; 0 < rho <= 1; 0 < z_ij(0) < L / (L - 1 + M); 1 >= z_ji(0) > z-bar = (B1 - 1)/D1; 0 <= I_i, f, g, h <= 1.

## Figures and tables

- Fig. 10 (page 77): schematic, not data. Four panels (a) to (d) of F1 and F2 for learning the subset I(1) and the superset I(2), and direct access to v(1) and v(2). It has no inputs or results beyond the schematic.
- Table 1 (page 89): parameter constraints, a list; transcribed under Parameters.
- No other figure or table is printed on pages 22 to 42. Figs. 1 and 4b are cited (pages 76 and 91) but not on these pages.

## Simulations

No simulation results are reported on pages 22 to 42. Page 76 says that a simple type of mismatch-mediated activation of A and STM reset of F2 "were implemented in the simulations". The text does not give the protocol, inputs or results for them here, and the simulation section is not in this segment.

## Claims, predictions, limits

Stated by the authors on these pages:

- The Weber law rule is essential for direct access to learned categories of arbitrary input patterns (page 75).
- Malsburg and Willshaw's conservation of synaptic strength does not generate the Weber law rule (page 75).
- The associative decay rule makes the learning non-Hebbian (page 78, PDF 25).
- Theorem 1: a perfectly learned node is accessed directly when L > 1 and the initial traces satisfy the direct access inequality (page 84).
- Violating the direct access inequality forces all uncommitted nodes to code one pattern (page 86, eq. 66).
- The template learning inequality is required so that an uncommitted node can encode any input (page 86 to 87).
- Theorem 2: template read-out confirms the F2 choice (page 91). Theorem 3: the order function fixes the search order (page 92). Theorem 4: learning on a trial confirms the choice and does not trigger reset (page 93). Corollary 1: an active F2 node is reset only by the orienting subsystem (page 95).
- Limits stated by the authors: binary input patterns (page 78 onward); fast learning (page 83 onward); the Weber rule at F1 is developed elsewhere (page 75); the theory assumes the model hypotheses of Section 18 (page 88).
- The search-order analysis "does not analyse where the search ends" (page 90): the set of learned filters depends on the vigilance levels.

## Relations

- Malsburg and Willshaw (reference 34): contrasted; their competition keeps total synaptic strength constant and does not give the Weber rule (page 75).
- Hebb's postulate (reference 35): cited on page 77 (PDF 24); contrasted, since the associative decay rule is non-Hebbian (page 78, PDF 25).
- Development of the Weber rule at F1 (reference 33): said to be developed elsewhere (page 75).
- Subset and superset direct access (Section 13, page 77): the authors state it as the motivating property of the rules that follow.
- The orienting subsystem and the reset parameters P and Q are said to be described in Section 10 (page 76); Section 10 is not in this segment.
- Fig. 10 is the authors' own schematic; no prior work is cited for it.

## Forward and backward references

- Backward (defined before these pages): the input pattern I, the F1 and F2 layers, and the choice rule are defined in earlier sections; the text on pages 75 and 76 refers to Section 10 (orienting subsystem) and Section 14 (Weber rule). Not checked in full_text in this pass.
- Backward: eq. 18 (page 75) and eq. 22 are cited but are not on these pages; eq. 18 and eq. 22 are the LTM law and signal rules from the earlier sections. Not checked in full_text in this pass.
- Forward: eqs. 47 to 49 (the 2/3 rule and combined trace laws) are used in Theorems 2 to 5 (pages 91 to 95).
- Forward: eq. 80 (the order function) is used in Theorem 3 and Theorem 5 (pages 92 and 95).
- Forward: eq. 89 (the activity equation) is used in the proof of Theorem 4 (page 93) and is referred to as the basis of the stability proof in segment 3.
- Forward: Theorem 5 (page 95) continues in segment 3, where its proof and the Stable Category Learning results are given.

## Uncertain

- The labels of several displayed equations (eqs. 38 to 40, 47, 48, 52, 56, 57, 59 to 64, 78, 79, 81, 83, 86, 89, 90, 92, 94 to 96) are not visible in the page images. Those rows are marked as cited by the text. Their numbers come from the text's references, not from the printed layout.
- The eq. 52 line is a displayed equation; its printed label is not in the image.
- The "Definitions" block on page 82 to 84 contains text definitions only; no equations there are numbered except 50, 51, 52 and 53.

## Page log

page_view: PDF p. 22 — printed p. 75: continuation of an earlier section; K2 = E_ji = 1; eq. 21 (competition E_ij); eq. 18 rewritten as dz_ij/dt with competition.
page_view: PDF p. 23 — printed p. 76: section C (STM reset system); eq. 23 reset rule; eq. 24 F2 choice; start of section 13 (direct access to subset and superset patterns).
page_view: PDF p. 24 — printed p. 77: Fig. 10 schematic (four panels, learning and direct access for subset and superset patterns); caption.
page_view: PDF p. 25 — printed p. 78: end of section 13; start of section 14; Weber law and associative decay rule text; asymptote alpha/(beta + |I|); eq. 29 (T12) with T11 above.
page_view: PDF p. 26 — printed p. 79: T21 and T22 displayed; Weber function eq. 32; derivation of associative decay from eq. 22 and the h function.
page_view: PDF p. 27 — printed p. 80: eq. 36 (decay of trace from inactive F1 node); Weber trace equation (38); equilibrium value (39); 2/3 rule text; eq. 41 piecewise LTM law.
page_view: PDF p. 28 — printed p. 81: section 15 (template learning rule); eq. 42, 43, 44, 45 (top-down trace laws).
page_view: PDF p. 29 — printed p. 82: definitions of I, V(J), X; 2/3 rule displayed (47); combined LTM law (49); start of Definitions (Coding).
page_view: PDF p. 30 — printed p. 83: reset causes; inequality (50); direct access (51); fast learning text; start of section on fast learning.
page_view: PDF p. 31 — printed p. 84: fast learning traces (52) and (53); asymptotic and perfect learning definitions; section 16; Theorem 1 statement with direct access inequality; start of proof.
page_view: PDF p. 32 — printed p. 85: proof of Theorem 1 (eqs. 58 to 64 and the chain of inequalities for T_J > T_j); uncommitted-node bound.
page_view: PDF p. 33 — printed p. 86: proof property (ii) and (iii); section 17 A (direct access inequality); eq. 66; section 17 B start; eq. 67.
page_view: PDF p. 34 — printed p. 87: section 17 B continued; 2/3 rule inequalities; z-bar; template learning inequality; section 17 C; eq. 71.
page_view: PDF p. 35 — printed p. 88: section 18 (summary of the model); binary input; 2/3 rule displayed; LTM laws restated; reset rule; F2 choice; eq. 74.
page_view: PDF p. 36 — printed p. 89: rest of section 18; direct access and template learning inequalities; fast learning (53); Table 1 (parameter constraints).
page_view: PDF p. 37 — printed p. 90: section 19 (order of search); eqs. 76, 77, 79, 80 (order function).
page_view: PDF p. 38 — printed p. 91: Theorem 2 statement and proof; eqs. 82 to 86; T_J = O_J after read-out.
page_view: PDF p. 39 — printed p. 92: proof of Theorem 2 end; the 2/3 rule's role; proof of Theorem 3; start of section 20.
page_view: PDF p. 40 — printed p. 93: Theorem 4 (learning on a single trial) statement and proof start; activity equation (89).
page_view: PDF p. 41 — printed p. 94: Theorem 4 proof end (eqs. 90 to 98); end of Theorem 4; Corollary text.
page_view: PDF p. 42 — printed p. 95: Corollary 1 and Corollary 2; start of Theorem 5 and its statement with eq. 101; proof begins; eq. 102; text ends mid-sentence at "if an uncommitted".

## Segment check

Checked by a second reader against the page images at 200 dpi (pages 22 to 42 rendered; the segment text layer read in full first).

Viewed as images: pages 22 to 25, 27 to 29, 31, 34, 37, 40, 42. Numbered equations seen on those pages: (21), (23), (24), (25), (29), (36), (41), (42) to (45), (46), (47), (49), (71), (80), (89), (101), (102), plus the displays for eq. (34) on page 27 and eqs. (55) and (57) on page 31. Fig. 10 is on page 24; Table 1 is on page 36, which was not viewed as an image. Pages 26, 30, 32, 33, 35, 36, 38, 39 and 41 were checked against the text layer only, so completeness of their rows is not confirmed by image.

Added: eq. (25), the Weber asymptote on page 25 (missing from the table). Added: the unnumbered sum sum over k of h(x_k) = n(I), cited as eq. (34), on page 27 (missing from the table).

Corrected: eq. (71) row, "=" to "≅" for both z_ij(0) and z_ji(0), per page 34. Otherwise the rows matched.

Checked against the page image (count 20 items): eq. (21) and the rewritten eq. (18) on page 22; K2 = E_ji = 1 and E_ij = 1 (page 22 and text); eq. (23) and (24) on page 23; eq. (29) T11 and T12 on page 25; eq. (36) and (41) on page 27; eq. (42) to (45) on page 28; eq. (46), (47), (49) on page 29; eq. (55) and (57) on page 31; the 2/3 rule inequalities, z-bar, and eq. (71) on page 34; eq. (80) on page 37; eq. (89) on page 40 (the epsilon on the left-hand side); eq. (101) and (102) on page 42; Fig. 10 schematic on page 24 (four panels, no data); the simulation mention on page 23 ("were implemented in the simulations", no protocol). All matched the note apart from the two corrections above.
