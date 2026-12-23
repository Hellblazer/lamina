# Segment 1 of 4: PDF pages 1-17 of "A Survey of Adaptive Resonance Theory Neural Network Models for Engineering Applications" (Brito da Silva, Elnabarawy, Wunsch II; arXiv:1905.11437v1, May 2019)

## Scope

PDF pages 1-17: front matter (abstract, contents), Section 1 (Introduction), and Section 2 (ART models for unsupervised learning) through Section 2.3.1. Sections 2.1.1 to 2.1.13 are the elementary architectures; 2.2 and 2.2.1 to 2.2.2 are topological; 2.3 and 2.3.1 begin the hierarchical architectures. The bibliography is not in this segment.

Printed section headings with pages:
- Abstract (p. 1); Contents (pp. 1-3)
- 1 Introduction (p. 3)
- 2 ART models for unsupervised learning (p. 4); 2.1 Elementary architectures (p. 4)
- 2.1.1 ART 1 (p. 6); 2.1.2 ART 2 (p. 7); 2.1.3 Fuzzy ART (p. 8); 2.1.4 Fuzzy Min-Max (p. 9); 2.1.5 Distributed ART (p. 9); 2.1.6 Gaussian ART (p. 11); 2.1.7 Hypersphere ART (p. 11); 2.1.8 Ellipsoid ART (p. 12); 2.1.9 Quadratic neuron ART (p. 13); 2.1.10 Bayesian ART (p. 14); 2.1.11 Grammatical ART (p. 14); 2.1.12 Validity index-based vigilance fuzzy ART (p. 15); 2.1.13 Dual vigilance fuzzy ART (p. 15)
- 2.2 Topological architectures (p. 16); 2.2.1 Fuzzy ART-GL (p. 16); 2.2.2 TopoART (p. 16)
- 2.3 Hierarchical architectures (p. 17); 2.3.1 ARTtree (p. 17)

The segment is a survey. It samples ART models, describes each model's category representation (LTM), activation function, match and vigilance test, and learning law, and gives Table 1 (notation) and Algorithm 1 (the elementary ART cycle). It is not a comparison: the authors say so on p. 3 ("not meant as a comparative assessment"). The segment's overall role is the common ART vocabulary (F1, F2, STM, LTM, vigilance) that the later families reuse.

## Content by section

- Abstract and Introduction (pp. 1, 3). ART is described as a biologically motivated theory of stable, fast, incremental learning. It addresses the stability-plasticity dilemma (Carpenter & Grossberg 1987a; Grossberg 1980). The introduction cites earlier ART surveys (Amorim et al. 2011; Du 2010; Jain et al. 2014; RamaKrishna et al. 2014) and sets out the section plan.
- 2 and 2.1 (p. 4). An elementary ART model has two layers, F1 (comparison, input) and F2 (recognition, competitive), joined by bottom-up and top-down LTMs, plus an orienting subsystem that resets or allows resonance. The authors assume inputs are already preprocessed (no F0). Figure 1 is a schematic.
- Dynamics (p. 5). A winner-take-all choice of category J (Eq. 1), a vigilance test that defines a vigilance region VR_j (Eqs. 2-3), and the statement that lower vigilance gives more generalization (citing Vigdor & Lerner 2007). The authors note that vigilance selection trades the number-of-clusters problem for a vigilance-value problem.
- Algorithm 1 (p. 6). The generic elementary ART loop: activation, WTA over the set Lambda of active nodes, match, vigilance test, learn or deactivate and search again, or create a new node. Parameter groups are alpha, beta, gamma, rho, lambda. This is pseudocode, not an equation.
- 2.1.1 ART 1 (pp. 6-7). Binary inputs, Hamming-type choice by the AND of input and top-down weights (Carpenter & Grossberg 1987a; Serrano-Gotarredona et al. 1998). Learning sets the top-down weights to the intersection with the input and derives bottom-up weights by normalization. The authors quote the properties listed in Serrano-Gotarredona et al. 1998 (vigilance as variable coarseness, self-scaling, self-stabilization, and others).
- 2.1.2 ART 2 and ART 2-A (pp. 7-8). The real-valued extension of ART 1 (Carpenter & Grossberg 1987b; Carpenter et al. 1991b). Supplanted by Fuzzy ART. The authors list ART 3 (Carpenter & Grossberg 1990), Exact ART (Raijmakers & Molenaar 1997), and correlation-based ART (Yavas & Alpaslan 2009, 2012). Activation for an uncommitted node is alpha times the sum of inputs; for a committed node it is the dot product of input and weight. Match is the activation itself. Learning is a convex combination with rate beta.
- 2.1.3 Fuzzy ART (pp. 8-9). Described as the most widely used ART model (Carpenter et al. 1991c). Complement coding doubles the dimension and fixes the L1 norm at d (Eq. 15). The category is a hyperbox [u, v^c]. Activation is the fuzzy-min overlap over (alpha + size) (Weber law). Match is the normalized overlap (Eq. 19), and vigilance bounds category size (Eq. 20-21). Learning is a convex update toward the fuzzy intersection (Eq. 22). The authors note that the weight norm can only fall during learning, so categories only expand.
- 2.1.4 Fuzzy Min-Max (p. 9). Simpson 1993. Hyperbox clusters with expansion and contraction. No equations on the segment's pages.
- 2.1.5 Distributed ART (pp. 9-10). Carpenter 1996a,b, 1997. Distributed code over F2 activities (Eqs. 25-30), with depletion parameters Delta and delta (MTM) and adaptive thresholds tau^bu and tau^td. Two activation forms: choice-by-difference (Eq. 23, Carpenter & Gjaja 1994) and Weber law (Eq. 24, Carpenter & Grossberg 1987a). Learning uses distributed outstar (Eq. 31, Carpenter 1994) and instar (Eq. 32, Carpenter 1997) laws. In WTA mode it reduces to fuzzy ART.
- 2.1.6 Gaussian ART (pp. 11). Williamson 1996. Each category is a diagonal Gaussian (mean, standard deviation, count). Activation is the posterior (Bayes; Eqs. 33-36) with MAP choice. Match is an exponential Mahalanobis-type quantity (Eq. 37). Learning updates count, mean and variance (Eqs. 38-40). The initial standard deviation sigma_init controls how many categories are created.
- 2.1.7 Hypersphere ART (pp. 11-12). Anagnostopoulos & Georgiopoulos 2000. Categories are hyperspheres with centroid m and radius R (Eqs. 41-45). R_max is half the largest pairwise distance (Eq. 42). Activation and match are written with the radial extent parameter R-bar.
- 2.1.8 Ellipsoid ART (pp. 12-13). Anagnostopoulos & Georgiopoulos 2001a,b. A generalization of hypersphere ART to hyperellipses with fixed axis ratio mu and a fixed major-axis direction d_j, which is set from a second sample (Eq. 51). Distance (Eq. 46), activation (Eq. 47), match (Eq. 48), learning (Eqs. 49-51). The authors say the fixed-ratio and fixed-direction constraints make results order-dependent.
- 2.1.9 Quadratic neuron ART (pp. 13). Su & Liu 2002, 2005; DeClaris & Su 1991, 1992; Su et al. 1997; Su & Liu 2001. A quadratic neuron with shape s_j, matrix W_j and centre b_j (Eqs. 52-53). Activation is a Gaussian-like function of the transformed input. Learning is gradient ascent on the activation (Eqs. 54-57), with rates eta_b, eta_w, eta_s.
- 2.1.10 Bayesian ART (p. 14). Vigdor & Lerner 2007. Full-covariance Gaussians. Activation is the posterior (Eq. 58), MAP choice (Eq. 36), match is the determinant of Sigma (Eq. 59), so vigilance bounds hyper-volume. Covariance update (Eq. 60). The authors say categories can both grow and shrink.
- 2.1.11 Grammatical ART (pp. 14-15). Meuth 2009; Knuth 1964 for Backus-Naur grammars. Categories are trees of grammar symbols. Relation R (Eq. 61), activation (Eqs. 62-63), match (Eq. 64), learning (Eqs. 65-66). Weights are updated recursively down the tree.
- 2.1.12 Validity index-based vigilance fuzzy ART (p. 15). Brito da Silva & Wunsch II 2017; Xu & Wunsch II 2009. Adds a second vigilance on the change in a cluster validity index f (Eq. 67). Offline, since the whole data set is needed. The authors say it is greedy and biased toward the index's preferred structures.
- 2.1.13 Dual vigilance fuzzy ART (pp. 15-16). Brito da Silva et al. 2019. Two vigilances, rho_UB (quantization) and rho_LB (cluster similarity), with rho_LB <= rho_UB. A new category is mapped to an existing cluster through a many-to-one matrix M_map, which expands by Eq. 68.
- 2.2 and 2.2.1 Fuzzy ART-GL (p. 16). Isawa et al. 2007, with neural-gas topology (Martinetz & Schulten 1994; Martinetz & Shulten 1991 as printed). An adjacency matrix and an age matrix create and prune connections between the first and second resonating categories. The C-fuzzy ART variant (Isawa et al. 2008a) and a further variant with adaptive vigilance (Isawa et al. 2008b, 2009) are described in prose. No equations are given for the variants.
- 2.2.2 TopoART (pp. 16-17). Tscherepanow 2010, with self-organizing incremental networks (Furao & Hasegawa 2006). Two fuzzy-ART modules A and B. Categories with counts below phi are removed after every tau cycles; "permanent" categories are kept. Module B's vigilance rho_b = (rho_a + 1)/2 (Eq. 69). Second-winner learning with beta_J2 < beta_J1 = 1, and lateral links between the two winners. Prediction-mode activation (Eq. 70). Variants: hypersphere topoART (Tscherepanow 2012), episodic topoART (Tscherepanow et al. 2012), topoART-AM (Tscherepanow et al. 2011).
- 2.3 and 2.3.1 ARTtree (p. 17). Hierarchical designs: cascade or parallel modules (Massey 2009). ARTtree (Wunsch II et al. 1993) sends each input to every module, but only the child of the winning parent may resonate and learn, so learning follows one path. The authors say this acts like varying-k-means clustering.

## Architecture and mechanisms

- F1 (comparison field): STM y^(F1), bottom-up LTM theta^bu, top-down LTM theta^td. Pp. 4-5.
- F2 (category field): STM y^(F2), WTA over categories, LTM theta_j = {theta_j^bu, theta_j^td}. Pp. 4-5.
- Orienting subsystem: vigilance test rho and reset; an unmatched winner is inhibited and the search resumes (Algorithm 1 steps 5-16, p. 6). Pp. 4-6.
- Uncommitted node: each model creates a new category when all candidates fail the vigilance test. Pp. 6-15.
- Complement coding (Fuzzy ART, p. 8). Doubles the input to [x, 1-x].
- Distributed F2 activity and depletion (distributed ART, pp. 9-10).
- Second winner learning and lateral links (TopoART, p. 17).
- Cluster-validity second vigilance (p. 15); dual vigilance with a cluster mapping matrix (p. 15-16).

## Equations

Transcriptions are from the 200 dpi page images (pp. 5-17). "Defines" is the paper's role for the equation, in short form.

| Label | Defines | Transcription | Variables | PDF page |
|---|---|---|---|---|
| (1) | WTA choice of category | J = argmax_j T_j | T_j activation; J winner | 5 |
| (2) | Vigilance region of category j | VR_j = {x : M_j(x) satisfies the resonance constraint} | M_j match function | 5 |
| (3) | Indicator of vigilance test | 1_{VR_j}(x) = 1 if x in VR_j, 0 otherwise | indicator | 5 |
| (4) | ART 1 activation | T_j = ||x ∩ w_j^bu||_1 = <w_j^bu, x> = sum_i x_i w_ji^bu | x binary input; w^bu bottom-up weights | 6 |
| (5) | F2 output for ART 1 | y_j^(F2) = 1 if j = J, 0 otherwise | y^(F2) F2 STM | 7 |
| (6) | F1 output for ART 1 | y^(F1) = x if F2 inactive; x ∩ w_J^td otherwise | w^td top-down weights | 7 |
| (7) | ART 1 match | M_J = ||y^(F1)||_1 / ||x||_1 = ||x ∩ w_J^td||_1 / ||x||_1; VR_J = {x : M_J(x) >= rho}, rho in [0,1] | rho vigilance | 7 |
| (8) | ART 1 top-down learning | w_J^td(new) = x ∩ w_J^td(old) | | 7 |
| (9) | ART 1 bottom-up learning | w_J^bu(new) = L / (L - 1 + ||w_J^td(new)||_1) * w_J^td(new) | L > 1 | 7 |
| (10) | New node top-down initial | w^td = 1-vector | | 7 |
| (11) | New node bottom-up initial | w^bu = L / (L - 1 + d) * w^td | d input dimension | 7 |
| (12) | ART 2-A activation | T_j = alpha * sum_i x_i if j uncommitted; x w_j if committed | alpha <= 1/sqrt(d) choice | 7 |
| (13) | ART 2-A match | M_J = T_J; vigilance M_J >= rho, 0 <= rho <= 1 | | 8 |
| (14) | ART 2-A learning | w_J(new) = x if J uncommitted; beta x + (1-beta) w_J(old) if committed | 0 < beta <= 1 | 8 |
| (15) | Complement coding norm | ||x||_1 = sum_{i=1}^{2d} x_i = sum x_i + sum (1-x_i) = d | x <- [x, 1-x] | 8 |
| (16) | Fuzzy ART activation (Weber law) | T_j = ||x ∧ w_j||_1 / (alpha + ||w_j||_1) | alpha > 0 choice | 8 |
| (17) | Fuzzy ART F1 output | y^(F1) = x if F2 inactive; x ∧ w_J otherwise | ∧ fuzzy AND (min) | 8 |
| (18) | Fuzzy ART F2 output | y_j^(F2) = 1 if j = J, 0 otherwise | | 8 |
| (19) | Fuzzy ART match | M_J = ||y^(F1)||_1 / ||x||_1 = ||x ∧ w_J||_1 / ||x||_1; VR_J = {x : M_J >= rho} | rho in [0,1] | 8 |
| (20) | Category size | R_j = ||v_j - u_j||_1 = sum_i [(1 - w_{j,d+i}) - w_{j,i}] = d - ||w_j||_1; -d <= R_j <= d; uncommitted R_j = -d | u lower corner, v upper corner | 9 |
| (21) | Size bound from vigilance | R_J ⊕ x = d - ||x ∧ w_j||_1 <= d(1 - rho) | ⊕ smallest enclosing box | 9 |
| (22) | Fuzzy ART learning | w_J(new) = (1-beta) w_J(old) + beta (x ∧ w_J(old)) | beta in (0,1] | 9 |
| (23) | Distributed ART activation, choice-by-difference | T_j = ||[x ∧ (1 - tau_j^bu) - Delta_j]^+||_1 + (1 - alpha) ||[tau_j^bu - delta_j]^+||_1; 0 < alpha < 1 | Delta, delta MTM depletion; [.]^+ rectifier | 9 |
| (24) | Distributed ART activation, Weber law | T_j = ||[x ∧ (1 - tau_j^bu) - Delta_j]^+||_1 / (alpha + d - ||[tau_j^bu - delta_j]^+||_1); alpha > 0 | | 10 |
| (25) | Distributed F2 activity (IG CAM) | y_j^(F2) = (T_j)^p / sum_{lambda in Lambda} (T_lambda)^p if j in Lambda; 0 otherwise; p > 0 | Lambda active set; p power | 10 |
| (26) | Distributed match | M = ||y^(F1)||_1 / ||x||_1 | | 10 |
| (27) | Distributed F1 activity | y^(F1) = x ∧ sigma | | 10 |
| (28) | Top-down sum | sigma_i = sum_j [y_j^(F2) - tau_ji^td]^+, sigma_i in [0,1] | | 10 |
| (29) | Depletion update | Delta_ji(new) = Delta_ji(old) ∨ (x_i ∧ [y_j - tau_ji^bu]^+) | ∨ max | 10 |
| (30) | Depletion update | delta_ji(new) = delta_ji(old) ∨ (y_j ∧ tau_ji^bu) | | 10 |
| (31) | Top-down distributed outstar learning | tau_ji^td(new) = tau_ji^td(old) + beta ([sigma_i - x_i]^+ / sigma_i) [y_j^(F2) - tau_ji^td(old)]^+ | beta in [0,1] | 10 |
| (32) | Bottom-up distributed instar learning | tau_ji^bu(new) = tau_ji^bu(old) + beta [y_j^(F2) - tau_ji^bu(old) - x_i]^+ | beta in [0,1] | 10 |
| (33) | Gaussian ART posterior | T_j = p̂(c_j | x) = p̂(x | c_j) p̂(c_j) / p̂(x) | | 11 |
| (34) | Gaussian likelihood | p̂(x | c_j) = exp[-1/2 (mu_j - x)^T Sigma_j^{-1} (mu_j - x)] / sqrt((2 pi)^d det(Sigma_j)) | Sigma_j diagonal | 11 |
| (35) | Prior | p̂(c_j) = n_j / sum_i n_i | n_j count | 11 |
| (36) | MAP choice | J = argmax_j T_j = argmax_j [p̂(c_j | x)] | | 11 |
| (37) | Gaussian match | M_J = exp[-1/2 (mu_J - x)^T Sigma_J^{-1} (mu_J - x)]; compared with rho in (0,1] | | 11 |
| (38) | Count update | n_J(new) = n_J(old) + 1 | | 11 |
| (39) | Mean update | mu_J(new) = (1 - 1/n_J(new)) mu_J(old) + (1/n_J(new)) x | | 11 |
| (40) | Variance update | sigma_{J,i}^2(new) = (1 - 1/n_J(new)) sigma_{J,i}^2(old) + (1/n_J(new)) (mu_{J,i}(new) - x_i)^2 | | 11 |
| (41) | Hypersphere activation | T_j = (R-bar - max(R_j, ||x - m_j||_2)) / (R-bar - R_j + alpha) | alpha in (0, inf); R-bar >= R_max | 12 |
| (42) | Lower bound on radial extent | R_max = (1/2) max_{i,j} ||x_i - x_j||_2 | | 12 |
| (43) | Hypersphere match | M_J = 1 - max(R_J, ||x - m_J||_2) / R-bar; M_J >= rho | | 12 |
| (44) | Radius update | R_J(new) = R_J(old) + (beta/2)[max(R_J(old), ||x - m_J(old)||_2) - R_J(old)] | beta in (0,1] | 12 |
| (45) | Centroid update | m_J(new) = m_J(old) + (beta/2)(x - m_J(old)) [1 - min(R_J(old), ||x - m_J(old)||_2) / ||x - m_J(old)||_2] | | 12 |
| (46) | Ellipsoid distance | dis(x, m_j) = (1/mu) sqrt(||x - m_j||_2^2 - (1 - mu^2) [d_j^T (x - m_j)]^2) if d_j ≠ 0; ||x - m_j||_2 if d_j = 0 | mu in (0,1] axis ratio | 12 |
| (47) | Ellipsoid activation | T_j = (R-bar - R_j - max{R_j, dis(x, m_j)}) / (R-bar - 2 R_j + alpha) | alpha in (0, inf); R-bar >= (1/mu) max ||x_p - x_q||_2 | 12 |
| (48) | Ellipsoid match | M_J = 1 - (R_J + max{R_J, dis(x, m_J)}) / R-bar; rho in (0,1] | | 13 |
| (49) | Ellipsoid radius update | R_J(new) = R_J(old) + (beta/2)[max{R_J(old), dis(x, m_J(old))} - R_J(old)] | | 13 |
| (50) | Ellipsoid centroid update | m_J(new) = m_J(old) + (beta/2)(x - m_J(old)) [1 - min{R_J(old), dis(x, m_J(old))} / dis(x, m_J(old))] | | 13 |
| (51) | Major-axis direction | d_j = (x_(2) - m_J) / ||x_(2) - m_J||_2 | x_(2) second sample of category | 13 |
| (52) | Quadratic neuron activation | T_j = exp(-s_j^2 ||z_j - b_j||_2^2) | | 13 |
| (53) | Linear transform | z_j = W_j x | | 13 |
| (54) | Gradient-ascent update | p(new) = p(old) + eta dT_J / dp(old), p in {s_j, W_j, b_j} | eta learning rate | 13 |
| (55) | Centre update | b_{J,i}(new) = b_{J,i}(old) + eta_b [2 s_J^2 T_J (z_{J,i} - b_{J,i})] | eta_b | 13 |
| (56) | Weight update | w_{k,i}^(J)(new) = w_{k,i}^(J)(old) + eta_w [-2 s_J^2 T_J (z_{J,k} - b_{J,k}) x_i] | eta_w | 13 |
| (57) | Shape update | s_J(new) = s_J(old) + eta_s (-2 s_J T_J ||z_J - b_J||_2^2) | eta_s | 13 |
| (58) | Bayesian ART posterior | T_j = p̂(x | c_j) p̂(c_j) / sum_{l=1}^N p̂(x | c_l) p̂(c_l) | full covariance | 14 |
| (59) | Bayesian match | M_J = det(Sigma_J); vigilance M_J <= rho | rho maximum hyper-volume | 14 |
| (60) | Covariance update | Sigma_J(new) = (n_J(old)/n_J(new)) Sigma_J(old) + (1/n_J(new)) (x - mu_J(new))(x - mu_J(new))^T ⊙ I | ⊙ Hadamard for diagonal case | 14 |
| (61) | Tree relation | R(x, y) = 0 if y not a successor of x; > 0 if successor | R binary relation on tree | 14 |
| (62) | GramART activation | T_j = |x ∩ w_j| / ||w_j|| | ||w_j|| node count | 14 |
| (63) | GramART intersection | |x ∩ w_j| = sum_{i=0}^{r} w_j[i, x_i] | | 14 |
| (64) | GramART match | M_J = |x ∩ w_J| / ||x||; M_J > rho | | 15 |
| (65) | GramART learning | w_j[i] = (w_j[i] * N + delta_j) / (N + 1) | N count | 15 |
| (66) | Symbol indicator | delta_j = 1 if x_i = j; 0 otherwise | | 15 |
| (67) | Second vigilance | M_J^2 = Delta f = f(Omega-hat) - f(Omega); VR_J^2 = {x : M_J^2(x) >= rho_2}, rho_2 in R | f cluster validity index | 15 |
| (68) | Mapping matrix expansion | m_{r,c} = 1 if r = N+1 and c = K+1; 0 if r = N+1 and c ≠ K+1; 0 if r ≠ N+1 and c = K+1; m_{r,c} otherwise | M_map N x K | 16 |
| (69) | TopoART vigilance relation | rho_b = (1/2)(rho_a + 1) | rho_a, rho_b module A and B | 17 |
| (70) | TopoART prediction activation | T_j = 1 - ||(x ∧ w_j) - w_j||_1 / ||x||_1 | size-independent | 17 |

Equation count: 70 rows, labels (1) to (70), all on pp. 5-17. Page 4 has no numbered equation. Eq. (16) text on p. 8 uses ∧ as component-wise min.

## Parameters

Constants given a value, range or rule on these pages. None has a single fixed numeric value; each is a range or a user choice.

| Symbol | Value or rule | Units | Page | Used in |
|---|---|---|---|---|
| rho (ART 1, match) | [0, 1] | dimensionless | 7 | Eq. 7 vigilance |
| L (ART 1) | L > 1 | dimensionless | 7 | Eq. 9, 11 |
| alpha (ART 2-A) | alpha <= 1/sqrt(d) | dimensionless | 7 | Eq. 12 choice |
| rho (ART 2-A) | 0 <= rho <= 1 | dimensionless | 8 | Eq. 13 |
| beta (ART 2-A) | 0 < beta <= 1 | dimensionless | 8 | Eq. 14 learning rate |
| alpha (Fuzzy ART) | alpha > 0 | dimensionless | 8 | Eq. 16 choice |
| rho (Fuzzy ART) | [0, 1] | dimensionless | 8 | Eq. 19 |
| beta (Fuzzy ART) | (0, 1] | dimensionless | 9 | Eq. 22 |
| alpha (distributed ART, choice-by-difference) | 0 < alpha < 1 | dimensionless | 9 | Eq. 23 |
| alpha (distributed ART, Weber) | alpha > 0 | dimensionless | 10 | Eq. 24 |
| p (IG CAM power) | p > 0 | dimensionless | 10 | Eq. 25 |
| beta (distributed ART) | [0, 1] | dimensionless | 10 | Eq. 31, 32 |
| alpha (hypersphere ART) | (0, inf) | dimensionless | 12 | Eq. 41 |
| R-bar (hypersphere) | R-bar >= R_max | length | 12 | Eq. 41, 43 |
| beta (hypersphere) | (0, 1] | dimensionless | 12 | Eq. 44, 45 |
| mu (ellipsoid axis ratio) | (0, 1] | dimensionless | 12 | Eq. 46 |
| alpha (ellipsoid) | (0, inf) | dimensionless | 12 | Eq. 47 |
| R-bar (ellipsoid) | R-bar >= (1/mu) max ||x_p - x_q||_2 | length | 13 | Eq. 47, 48 |
| rho (ellipsoid) | (0, 1] | dimensionless | 13 | Eq. 48 |
| rho (Bayesian ART) | maximum hyper-volume, sigma_init^2 << rho^(1/d) | volume | 14 | Eq. 59, text |
| rho_UB, rho_LB (dual vigilance) | 0 <= rho_LB <= rho_UB <= 1 | dimensionless | 15 | Section 2.1.13 text |
| rho_2 (validity vigilance) | rho_2 in R | index units | 15 | Eq. 67 |
| rho_b (TopoART module B) | (rho_a + 1)/2 | dimensionless | 17 | Eq. 69 |
| beta_J2 (TopoART second winner) | beta_J2 < beta_J1 = 1 | dimensionless | 17 | Text, p. 17 |

Symbols given no value in the segment: sigma_init (Gaussian ART, p. 11), s_init (quadratic neuron, p. 13), eta_b, eta_w, eta_s, eta (p. 13), tau (TopoART cycle period), phi (TopoART minimum count, p. 17), lambda (initialization, Algorithm 1, p. 6), and gamma (match parameters, p. 6). None is given a number here.

Parameter tables transcribed in full: none. The paper prints no parameter table in these pages (Table 1 is a notation table, transcribed in the Figures and tables section).

## Figures and tables

- Figure 1 (p. 4). Schematic of the elementary ART model: F2, F1, LTMs theta^bu and theta^td, orienting subsystem, reset and resonance, vigilance rho. Schematic.
- Table 1 (p. 5). Unsupervised ART notation: x, d, F1, F2, N, y^(F1), y^(F2), c, theta, T, M, J, rho, VR. Notation, not data.
- Algorithm 1 (p. 6). Elementary ART loop, 17 steps. Pseudocode.

## Simulations

None on these pages. The authors report no experiments, results or protocols in this segment.

## Claims, predictions, limits

Stated by the authors on these pages:
- ART addresses the stability-plasticity dilemma (p. 3).
- Fast learning means weights converge directly on each presentation (p. 3).
- Lower vigilance encourages generalization; choosing rho trades cluster count for vigilance value (p. 5).
- Fuzzy ART is biased toward smaller categories and its norm can only decrease during learning (pp. 8-9).
- Gaussian ART with diagonal covariance cannot capture correlated features (p. 11).
- Ellipsoid ART results depend on presentation order (p. 12).
- Validity-index vigilance is offline and biased toward the index's preferred structures (p. 15).
- ARTtree learning follows one path and acts like varying-k-means (p. 17).
- The survey is a roadmap, not a comparative assessment (p. 3).

## Relations

Works the text says ART builds on, extends, replaces or contrasts with, as printed:
- ART 2 and 2-A: "extending ART 1 ... to real valued data" (Carpenter & Grossberg 1987b; Carpenter et al. 1991b), p. 7.
- Fuzzy ART "supplanted" ART 2 (p. 7).
- Fuzzy ART extends ART 1 with fuzzy operators (Carpenter et al. 1991c; Zadeh 1965), p. 8.
- Distributed ART reduces to fuzzy ART in WTA mode (Carpenter 1996a,b, 1997), p. 9-10.
- Hypersphere ART is "a successor for Fuzzy ART" (Anagnostopoulos & Georgiopoulos 2000), p. 11.
- Ellipsoid ART generalizes hypersphere ART (Anagnostopoulos & Georgiopoulos 2001a,b), p. 12.
- Fuzzy ART-GL, C-fuzzy ART (Isawa et al. 2007, 2008a, 2008b, 2009), p. 16.
- TopoART combines fuzzy ART with self-organizing incremental networks (Tscherepanow 2010; Furao & Hasegawa 2006), p. 16.
- Dual vigilance fuzzy ART (Brito da Silva et al. 2019) builds on fuzzy ART, p. 15.
- Validity-index vigilance builds on fuzzy ART with cluster indices (Brito da Silva & Wunsch II 2017; Xu & Wunsch II 2009), p. 15.
- Bayesian ART and Gaussian ART both use Bayes decision theory (Vigdor & Lerner 2007; Williamson 1996), pp. 11, 14.
- ARTtree builds a hierarchy of ART modules, each child connected to one of its parent's F2 categories (Wunsch II et al. 1993), p. 17.
- Survey predecessors: Amorim et al. 2011; Du 2010; Jain et al. 2014; RamaKrishna et al. 2014 (p. 3).

## Forward and backward references

Backward (defined earlier in this segment, cited within it):
- Eq. (1)-(3) and Algorithm 1 give the elementary dynamics (pp. 5-6). P. 5 says distinct models have their own LTM units, activation and match functions, vigilance criteria and learning laws, so the later models in Section 2 are not all stated as using Algorithm 1 unchanged.
- Eq. (16) (Fuzzy ART activation, p. 8) is reused in 2.1.12 (Eq. 19 match, Eq. 16 activation) and 2.1.13 (p. 15-16).
- Eq. (19) (Fuzzy ART match, p. 8) is reused as M^1 in 2.1.12 and as rho_UB and rho_LB in 2.1.13.
- Eq. (22) (Fuzzy ART learning, p. 9) is reused in 2.1.13 learning (p. 16).
- Eq. (34)-(36) (Gaussian ART, p. 11) are reused by Bayesian ART Eqs. (58) and (36), with Eqs. (38)-(39) for count and mean (p. 14).
- Eq. (37) (Gaussian match, p. 11) and Bayesian ART's Eq. (59) (p. 14) are both match functions; the page does not cite one from the other.
- Sec. 2.1.3 (Fuzzy ART) is cited from 2.1.2, 2.1.5, 2.1.7, 2.1.11, 2.1.12, 2.1.13, 2.2.1, 2.2.2.
- Sec. 2.1.6 (Gaussian ART) is cited from 2.1.10.
- Sec. 2.1.7 (Hypersphere ART) is cited from 2.2.2 (p. 17).
- Sec. 2.1.1 (ART 1) is cited from 2.1.2 and 2.1.3.

Forward (defined or used later, cited in this segment):
- Sec. 3.1.10 (Q-max rule) is cited on p. 10 in Eq. (25) for the IG CAM lambda set. Section 3.1.10 is outside this segment; I did not confirm its content in full_text.
- Sec. 3.1.10 and Table 1 notation are the only pointers forward. The rest of the document (Section 3 onward) is not referenced from this segment's equations.

Dependency on later parts: this segment does not say what later parts depend on from it beyond the general ART framework.

## Uncertain

- Equation (60) (Bayesian covariance update, p. 14): the Hadamard product symbol is printed as a circled dot before I, which I read as the Hadamard product with the identity. The paper's own text says the product "is used when a diagonal covariance matrix is desired", so the literal form is not fully clear from the page.
- Equation (61) (GramART relation): the page prints "> 0" for successor. The positive value is not defined beyond that.
- Equation (67) and the note on validity-index direction: the text says the inequality reverses for minimization. I transcribed the maximization form.
- Equation (68): the printed form has four cases. I transcribed them as printed.
- Sec. 2.2.1 Martinetz & Shulten 1991 is printed with "Shulten" (the spelling as printed); I kept it.
- The paper prints "Yavas" and "Yavaş" for the same author in different places; I kept the printed forms.
- Eq. (23) (choice-by-difference, p. 9) is additive, with a (1 - alpha) second term; Eq. (24) (Weber law, p. 10) is a ratio with denominator alpha + d - ||[tau^bu - delta]^+||_1. Both kept as printed.
- Sec. 2.1.13 mentions rho_LB <= rho_UB but the printed inequality on p. 15 reads "0 <= rho_LB <= rho_UB <= 1"; transcribed as printed.
- No bibliography pages are in this segment, so the references cited here (for example Carpenter & Grossberg 1987a) are not resolved on these pages.

## Page log

page_view: PDF p. 1 — Title, authors, abstract, keywords, start of contents (sections 1-2 to 2.1.2)
page_view: PDF p. 2 — Contents continued (2.1.3 to 4.4)
page_view: PDF p. 3 — Contents continued (5 to 8), Section 1 Introduction
page_view: PDF p. 4 — Section 2 and 2.1 Elementary architectures; Figure 1 schematic (ART model)
page_view: PDF p. 5 — Eq. (1)-(3), Section 2.1 dynamics, Table 1 notation
page_view: PDF p. 6 — Algorithm 1 (elementary ART), Eq. (4), Section 2.1.1 ART 1 start
page_view: PDF p. 7 — Eq. (5)-(12), Section 2.1.1 end and 2.1.2 ART 2
page_view: PDF p. 8 — Eq. (13)-(19), Section 2.1.2 end and 2.1.3 Fuzzy ART start
page_view: PDF p. 9 — Eq. (20)-(23), Sections 2.1.3 end, 2.1.4 Fuzzy Min-Max, 2.1.5 Distributed ART start
page_view: PDF p. 10 — Eq. (24)-(32), Distributed ART equations and learning
page_view: PDF p. 11 — Eq. (33)-(40), Section 2.1.6 Gaussian ART, 2.1.7 start
page_view: PDF p. 12 — Eq. (41)-(47), Section 2.1.7 Hypersphere ART, 2.1.8 Ellipsoid ART start
page_view: PDF p. 13 — Eq. (48)-(57), Section 2.1.8 end, 2.1.9 Quadratic neuron ART
page_view: PDF p. 14 — Eq. (58)-(63), Section 2.1.10 Bayesian ART, 2.1.11 Grammatical ART start
page_view: PDF p. 15 — Eq. (64)-(67), Section 2.1.11 end, 2.1.12 validity-index vigilance, 2.1.13 start
page_view: PDF p. 16 — Eq. (68), Section 2.1.13 end, Section 2.2 and 2.2.1 Fuzzy ART-GL, 2.2.2 TopoART start
page_view: PDF p. 17 — Eq. (69)-(70), Section 2.2.2 end, Section 2.3 Hierarchical architectures, 2.3.1 ARTtree

## Segment check

Counted: 70 numbered equations, (1) to (70), on PDF pp. 5-17, all with rows; none missing and none extra. Page 4 has no numbered equation. Printed tables: Table 1 (p. 5, notation); no parameter table. Figures: Figure 1 (p. 4), Algorithm 1 (p. 6, pseudocode). Printed section headings for pp. 4-17 match the Scope list. No simulations on these pages.

Checked against page images: Eq. (1)-(12), (13)-(19), (20)-(32), (33)-(40), (41)-(47), (48)-(57), (58)-(63), (64)-(68), (69)-(70), each page rendered at 200 dpi (pp. 5-17), plus Algorithm 1 and Figure 1. Equation rows were compared term by term, and 70 of 70 rows matched in form apart from the items corrected below.

Corrections:
- Uncertain, Eq. (23)/(24): "differ only in the denominator" to "Eq. (23) is additive with a (1 - alpha) second term; Eq. (24) is a ratio". The numerators are the same, but the forms are not.
- Backward references: Sec. 2.1.3 is cited from 2.1.11 (GramART, p. 14), not 2.1.10. Corrected in the list.
- Eq. (37) relation: "is the basis of ... Bayesian ART's Eq. (59)" to a statement that both are match functions with no citation between them. The page does not link them.

Not verified: pp. 1-3 (abstract, contents, Introduction). I did not render them, so the page-log entries for pp. 1-3 and the Scope heading pages for Abstract, Contents and Introduction (pp. 1-3) rest on the text layer. Claims bullets citing p. 3 are unverified for the same reason.

Nothing added from outside the document.
