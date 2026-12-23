# Segment 2 of 4: PDF pages 18 to 34

## Scope

PDF pages 18 to 34 of "A Survey of Adaptive Resonance Theory Neural Network Models for Engineering Applications" (printed page numbers match PDF page numbers). Page 18 opens inside the ARTtree discussion of Section 2.3.1 and continues to the end of Section 3.1.10 (ARTMAP-IC) on page 34. No bibliography pages are in this segment.

This part of the survey covers the remaining hierarchical and clustering ART variants (Sections 2.3.2 to 2.3.6), the biclustering and data fusion architectures (Section 2.4), a summary table of the unsupervised ART family (Section 2.5), and the supervised ART family built on the ARTMAP architecture (Sections 3 and 3.1). The supervised part reviews ARTMAP, fuzzy ARTMAP, fuzzy min-max, fusion ARTMAP, LAPART, ART-EMAP, fuzzy ARAM, Gaussian ARTMAP, probabilistic fuzzy ARTMAP and ARTMAP-IC, each as a set of activation, match, resonance and learning equations. The text states the equations; it gives no simulation results.

## Content by section

Section 2.3.2, Self-consistent modular ART (p. 18). SMART (Bartfai, 1994) performs hierarchical divisive clustering with several ART 1 modules running in parallel at different vigilance values. The modules are linked by associative connections so that many-to-one mappings from specific to general categories are learned. Concretely, a two-level SMART can be built from an ARTMAP (Sec. 3.1.1) run in auto-associative mode, with rho_A > rho_B so that module B imposes an internal supervision on module A.

Section 2.3.3, ArboART (p. 18). An agglomerative hierarchical method (Ishihara et al., 1995) built from ART 1.5-SSS (Ishihara et al., 1993), a variant of ART 1.5 (Levine and Penz, 1990), itself a variation of ART 2 (Carpenter and Grossberg, 1987b). Prototypes of one layer are the inputs to the next layer, which uses a looser vigilance. Adding a sample needs only partial recomputation, inside the affected clusters.

Section 2.3.4, Joining hierarchical ART, HART-J (pp. 18 to 19). A bottom-up hierarchical method (Bartfai, 1996) in which layer l is an ART 1 network that clusters the prototypes of layer l-1. Eq. (71) gives the layer input as an intersection of the input with the resonant prototypes of the layers below. Eq. (72) gives the effective vigilance of layer l as the product of the layer vigilances, so a hierarchy can form without reducing vigilance at higher layers. Eq. (73) bounds the layer count L_max = floor(n + 1). The text reports (citing Bartfai, 1995) that SMART builds a larger model than HART-J, because SMART's feedback forces extra categories. Sequential learning gives fewer categories; parallel learning trains in fewer epochs.

Section 2.3.5, Hierarchical ART with splitting, HART-S (p. 19). A top-down divisive method (Bartfai and White, 1997b) made of a cascade of ART 1 modules. The fuzzy variant (Bartfai and White, 1997a) clusters the difference between the input and the complement of the resonant prototype of the previous layer, Eqs. (74) and (75). Fuzzy HART-S has two global parameters, a resolution parameter epsilon that controls depth (no split when |x_k| < epsilon S) and a feature threshold. Pruning and prototype rebuilding strategies are in Bartfai and White (1998).

Section 2.3.6, Distributed dual vigilance fuzzy ART, DDVFA (pp. 19 to 21). Brito da Silva et al. (2018). A global ART whose F2 nodes are local fuzzy ART modules. Eqs. (76) to (79) define the global activation and match as HAC-style functions of the local node values. Eqs. (77) and (79) give the local higher-order activation and match with power gamma >= 1 and normalised match exponent gamma*. The dual vigilance test uses rho_LB at the global level and rho_UB at the local level, with 0 <= rho_LB <= rho_UB <= 1. Merge ART (Eqs. (80) and (81), Table 3) is a cascade stage that concatenates the weights of DDVFA modules that pass its match, and then runs an independent fuzzy ART with rho = rho_UB to reduce complexity. Table 2 lists the single, complete, median, average, weighted and centroid forms of f and g for DDVFA. Table 3 lists the same forms for Merge ART.

Section 2.4, Biclustering and data fusion architectures (p. 21). Introductory heading.

Section 2.4.1, Fusion ART (pp. 21 to 22). Tan et al. (2007). K input channels, each with its own F1 layer, share one F2 layer. Eq. (82) is the weighted sum of channel activations with contribution gamma^k in [0,1] and choice alpha^k in (0, infinity). Eq. (83) is the per-channel match, and the global vigilance test requires all channels to pass. Match tracking raises all channel vigilances together. Eq. (84) is the learning rule, with rate beta^k in (0,1]. The text states that fusion ART reduces to ART (1 channel), ARAM (2 channels, samples and labels; Tan, 1995) and FALCON (3 channels: states, actions and rewards; Tan, 2004).

Section 2.4.2, Biclustering ARTMAP, BARTMAP (pp. 22 to 23). Xu and Wunsch II (2011) and Xu et al. (2012), based on fuzzy ARTMAP (Carpenter et al., 1992). ART_b clusters the features, then ART_a clusters the samples using the feature clusters. The correlation of a sample with each bicluster is an average Pearson correlation (Bain and Engelhardt, 1992), Eqs. (85) to (87), tested against a user threshold eta. If no bicluster passes, the ART_a vigilance is raised by match tracking. The text says BARTMAP learns offline, and cites its use on gene expression data (Xu and Wunsch II, 2011) and collaborative filtering (Elnabarawy et al., 2016).

Section 2.4.3, Generalized heterogeneous fusion ART, GHF-ART (pp. 23 to 24). Meng et al. (2014), which extends HF-ART (Meng and Tan, 2012) to multiple channels. Each channel uses a learning rule that matches its data type: Eq. (84) for visual or text features, and the recursive mean update of Eqs. (88) and (89) for meta-information. Channel contributions adapt by Eqs. (90) to (92), using a robustness measure R^k = exp(-mean D^k_j), with incremental updates for D in Eqs. (93) and (94). Eq. (95) gives the contribution update when a new category is created.

Section 2.4.4, Hierarchical biclustering ARTMAP, H-BARTMAP (p. 24). Kim (2016) runs BARTMAP repeatedly to build a tree of biclusters, raising the vigilance and correlation thresholds at each level. The best level is picked with a cluster validity index (Xu and Wunsch II, 2009). No equations are given for this section.

Section 2.5, Summary (p. 24). Refers to Table 4 (p. 25).

Section 3, ART models for supervised learning (p. 24). Introduction. Supervised ART follows the ARTMAP architecture (Fig. 2, p. 26): two elementary ART units joined by a map field. The map field is a critic that engages match tracking when the ART_a prediction is disproved by the ART_b label. Table 5 (p. 25) gives the notation for the rest of the section.

Section 3.1, Architectures for classification (p. 24). Introduction to the ARTMAP family and the baseline vigilance choice. Algorithm 2 (p. 27) gives the training and inference loop for an elementary ARTMAP.

Section 3.1.1, ARTMAP (pp. 26 to 28). Carpenter et al. (1991a). Two binary ART 1 modules joined by the map field F^ab, with a binary weight matrix W^ab initialised to ones. Eq. (96) defines the map field activity in training, prediction and single-module cases. Eq. (97) is the map field match. Eq. (98) is match tracking (MT+): rho_a = M^a_J + epsilon with 0 < epsilon << 1. Eq. (99) is the map field update. Inference, Eqs. (100) and (101), predicts the class with the largest weighted sum. Simple ARTMAP (Serrano-Gotarredona et al., 1998) replaces ART_b with a binary class vector.

Section 3.1.2, Fuzzy ARTMAP (pp. 28 to 29). Carpenter et al. (1992). Fuzzy ART replaces the logical AND with a fuzzy AND. Eq. (102) is the map field activity, Eq. (103) the map field match, Eq. (104) the map field update, and Eq. (105) the slow-learning form (Carpenter et al., 1995). Eq. (106) is the conditional probability estimate. Anagnostopoulos and Georgiopoulos (2003) and Andonie and Sasu (2006) are cited for the claim that leaving match tracking out improves generalisation. Simplified fuzzy ARTMAP (SFAM; Kasuba, 1993) and Vakil-Baghmisheh and Pavesic (2003) are noted.

Section 3.1.3, Fuzzy Min-Max (p. 29). Simpson (1992). A classifier with input, hyperbox and class layers, trained by expansion and contraction of hyperboxes. No equations are given.

Section 3.1.4, Fusion ARTMAP (pp. 29 to 30). Asfour et al. (1993). One ART module per sensor feeds a fuzzy ARTMAP. Parallel match tracking raises each vigilance by Delta rho (Eqs. (107) to (109)), so that the least predictive module is forced to search and the others keep their output. Generalised symmetric fusion ARTMAP replaces the fuzzy ARTMAP with a global ART.

Section 3.1.5, LAPART (p. 30). Healy et al. (1993) for LAPART 1, and Healy and Caudell (1998) for LAPART 2, which adds lateral reset and a rule extraction network. No equations.

Section 3.1.6, ART-EMAP (pp. 30 to 31). Carpenter and Ross (1995). Adds distributed inference by a normalised power rule (Eq. (110), p > 1) and a threshold rule (Eq. (111), threshold T). The map field output is in Eqs. (112) to (115). A decision criterion DC >= 1 and a power rule with q > 1 are in Eqs. (116) and (117). Evidence accumulation in the map evidence field F_E^ab is in Eqs. (118) and (119). A rehearsal stage fine-tunes the weights from F2^a to F_E^ab.

Section 3.1.7, Adaptive resonance associative map, ARAM (pp. 31 to 32). Tan (1995). Two F1 layers share one F2 layer. Eq. (120) is the activation with contribution gamma in [0,1]. Eq. (121) gives the F1 activity, Eq. (122) the F2 activity, and Eq. (123) the per-module match. Resonance requires both matches to pass their vigilances. With gamma = 1, fuzzy ARAM is equivalent to fuzzy ARTMAP (Tan, 1995).

Section 3.1.8, Gaussian ARTMAP, GAM (p. 32). Williamson (1996). Uses Gaussian ART units with ARTMAP training. Inference uses Eqs. (100) and (101) with the Gaussian ART activation, Vigdor and Lerner (2007) for the discriminative framing. No new equations.

Section 3.1.9, Probabilistic fuzzy ARTMAP, PFAM (pp. 32 to 33). Lim and Harrison (1997a, 2000a). Hybrid of fuzzy ARTMAP training and probabilistic neural network inference (Specht, 1990). The map field activity is Eq. (124), its update Eq. (125), and a constraint on rho_a under match tracking is Eq. (126) (Lim and Harrison, 1997b). Centroids are updated by Eq. (127). Inference is MAP or minimum-risk, Eq. (128), with the class prior Eq. (129) and a Parzen-window density with Gaussian kernels, Eqs. (130) to (133). The kernel width uses r, a user overlap parameter, or k nearest neighbours (Duda et al., 2000).

Section 3.1.10, ARTMAP-IC (pp. 33 to 34). Carpenter and Markuzon (1998). Replaces ART_b with a class vector (Eq. (134)), adds a counting field F3 (Eq. (135)), a new match tracking rule MT- (Eq. (139)), and instance counts (Eq. (140)). The map field activity is Eq. (136) and U is Eq. (137). Training match is Eq. (138). Inference uses a Q-max contrast enhancement, Eq. (141), with Q set by the user (Q = 1 gives WTA). The class probability is Eq. (142).

## Architecture and mechanisms

Elements named in this segment, with page:

- Winner-take-all (WTA) competition and category reset with match tracking. Pages 18, 22, 26 to 28.
- Hierarchical cascade of ART 1 modules with a parent-child associative link (SMART, HART-S), and a cascade with no explicit links (HART-J). Pages 18 to 19.
- Dual vigilance (rho_LB global, rho_UB local) in DDVFA. Page 20.
- Merge ART stage that concatenates weight sets of ART modules. Page 20.
- Multi-channel F1 fields with contributions gamma^k and choices alpha^k (fusion ART). Pages 21 to 22.
- Inter-ART regulatory module and correlation test per bicluster (BARTMAP). Page 22.
- Heterogeneous channel learning rules and self-weighting of channels (GHF-ART). Page 23.
- ARTMAP map field F^ab with the match tracking mechanism MT+ (Eq. 98) and the MT- variant (Eq. 139). Pages 26, 28, 34.
- Fuzzy ARTMAP match tracking (MT+, Eq. 98, p. 28) and the PFAM constraint on rho_a under match tracking (Eq. 126, p. 32).
- Fusion ARTMAP parallel match tracking and per-module credit assignment. Page 30.
- LAPART lateral reset. Page 30.
- ART-EMAP power rule, threshold rule, decision criterion, evidence accumulation field F_E^ab, rehearsal. Pages 30 to 31.
- ARAM two-field F1 and common F2. Pages 31 to 32.
- PFAM Parzen-window density over ART_a prototypes. Pages 32 to 33.
- ARTMAP-IC counting field F3 and Q-max contrast enhancement. Pages 33 to 34.

## Equations

Labels as printed. Transcribed from the text layer. Page images were checked for pp. 24, 25, 30 and 34, and the Table 2 centroid cell was read from the p. 21 image; the other pages follow the text layer. "||" marks a norm. Variables are those defined on the same page or in Table 5 (p. 25) where the text links them.

| Label | What it defines | Equation as printed | Variables | PDF page |
|---|---|---|---|---|
| (71) | Layer input, HART-J | x_l = x_1 ∩ (∩_{i=1}^{l-1} w_{i,J}), l = 1..L | L layers, x_1 input, w_{i,J} resonant prototype of layer i | 18 |
| (72) | Effective vigilance of layer l, HART-J | rho_hat_l = ∏_{j=1}^{l} rho_j | rho_j layer vigilances in [0,1] | 18 |
| (73) | Bound on layer count | n > -log K / log rho | K = ||x_l||_1 constant; rho vigilance | 19 |
| (74) | Input to layer l+1, HART-S | x_{l+1} = x_1 ∧ w^c_{l,J} | w^c complement of resonant prototype | 19 |
| (75) | Recursive form of (74) | x_{l+1} = x_1 ∧ (∧_{i=1}^{l} w^c_i) | x_1 = x data sample | 19 |
| (76) | Global DDVFA activation | T^g_i = f(T^i_1, ..., T^i_j, ..., T^i_k) | f HAC function (Table 2) | 19 |
| (77) | Local higher-order activation | T^i_j = (||x ∧ w^i_j||_1 / (alpha + ||w^i_j||_1))^gamma | gamma >= 1 power; alpha choice | 20 |
| (78) | Global DDVFA match | M^g_i = g(M^i_1, ..., M^i_j, ..., M^i_k) | g HAC function (Table 2) | 20 |
| (79) | Normalised local match | M^i_j = (||w^i_j||_1 / ||x||_1)^{gamma*} T^i_j | 0 <= gamma* <= gamma | 20 |
| (80) | Activation matrix, Merge ART | t_{i,j} = (||w^l_j ∧ w^k_i||_1 / (alpha + ||w^k_i||_1))^gamma | w^l_j DDVFA category j; w^k_i Merge ART category i | 20 |
| (81) | Match matrix, Merge ART | m_{i,j} = (||w^k_i||_1 / ||w^l_j||_1)^{gamma*} t_{i,j} | | 20 |
| (82) | Fusion ART activation | T_j = sum_{k=1}^{K} gamma^k ||x^k ∧ w^k_j||_1 / (alpha^k + ||w^k_j||_1) | gamma^k in [0,1]; alpha^k in (0, inf); K channels | 21 |
| (83) | Per-channel match, fusion ART | M^k_J = ||y^{(F1^k)}||_1 / ||x^k||_1 = ||x^k ∧ w^k_J||_1 / ||x^k||_1 | rho^k in [0,1] vigilance | 22 |
| (84) | Fusion ART learning | w^k_J(new) = (1 - beta^k) w^k_J(old) + beta^k (x^k ∧ w^k_J(old)), for all k | beta^k in (0,1] | 22 |
| (85) | Average correlation of sample with ART_a cluster | rbar_{c^a_j, c^b_i}(x_k) = (1/n^a_j) sum_{l: x_l in c^a_j} r_{c^a_j, c^b_i}(x^{c^b_i}_k, x^{c^b_i}_l) | n^a_j samples in cluster j | 23 |
| (86) | Pearson correlation over features | r(x_k, x_l) = sum_t (x_{k,t} - xbar_k)(x_{l,t} - xbar_l) / (sqrt(sum_t (x_{k,t} - xbar_k)^2) sqrt(sum_t (x_{l,t} - xbar_l)^2)) | t indexes n^b_i features of cluster c^b_i | 23 |
| (87) | Feature-cluster mean | xbar^{c^b_i}_m = (1/n^b_i) sum_{t=1}^{n^b_i} x^{c^b_i}_{m,t} | | 23 |
| (88) | Recursive mean update, meta-information channel | w^k_J(new) = (1 - 1/n_J(new)) w^k_J(old) + (1/n_J(new)) x^k | n_J sample count of node J | 23 |
| (89) | Count update | n_J(new) = n_J(old) + 1 | | 23 |
| (90) | Channel contribution | gamma^k(new) = R^k / sum_{k=1}^{K} R^k, for all k | | 23 |
| (91) | Robustness measure | R^k = exp(-(1/N) sum_{j=1}^{N} D^k_j) | N categories | 23 |
| (92) | Intra-cluster scatter | D^k_j = ((1/n_j) sum_{l=1}^{n_j} ||w^k_j - x^k_l||_1) / ||w^k_j||_1 | n_j samples in category j | 23 |
| (93) | Incremental D update, meta-information channel | D^k_J(new) = n_J(old) / (n_J(new) ||w^k_J(new)||_1) [ ||w^k_J(old)||_1 D^k_J(old) - ||w^k_J(new) - (n_J(old)/n_J(new)) w^k_J(old)||_1 + (1/n_J(old)) ||w^k_J(new) - x^k||_1 ] | | 24 |
| (94) | Incremental D update, other channels | D^k_J(new) = n_J(old) / (n_J(new) ||w^k_J(new)||_1) [ ||w^k_J(old)||_1 D^k_J(old) - ||w^k_J(old) - w^k_J(new)||_1 + (1/n_J(old)) ||w^k_J(new) - x^k||_1 ] | | 24 |
| (95) | Contribution update on category creation | gamma^k(new) = (R^k)^{N/(N+1)} / sum_{k=1}^{K} (R^k)^{N/(N+1)} | N categories | 24 |
| (96) | Map field activity, elementary ARTMAP | y^{(F^ab)} = y^{(F2^b)} ∩ w^ab_J if both active; w^ab_J if only ART_a active; y^{(F2^b)} if only ART_b active; 0 otherwise | w^ab_J = (w_{J1}, ..., w_{J N_b}) | 27 |
| (97) | Map field match, ARTMAP | M^ab_J = ||y^{(F^ab)}||_1 / ||y^{(F2^b)}||_1 = ||y^{(F2^b)} ∩ w^ab_J||_1 / ||y^{(F2^b)}||_1 | | 28 |
| (98) | Match tracking MT+ | rho_a = M^a_J + epsilon, 0 < epsilon << 1 | | 28 |
| (99) | Map field weight update, ARTMAP | w^ab_{Jk}(new) = y^{(F2^b)} ∩ w^ab_J(old) = 1 if k = K, 0 otherwise | K class index | 28 |
| (100) | Predicted class | K = argmax_k (sigma_k) | | 28 |
| (101) | Class score | sigma_k = sum_{j=1}^{N_a} w^ab_{jk} y^{(F2^a)}_j | | 28 |
| (102) | Map field activity, fuzzy ARTMAP | as (96) with ∧ in place of ∩ | | 28 |
| (103) | Map field match, fuzzy ARTMAP | M^ab_J = ||y^{(F^ab)}||_1 / ||y^{(F2^b)}||_1 = ||y^{(F2^b)} ∧ w^ab_J||_1 / ||y^{(F2^b)}||_1 | rho_ab in [0,1] | 29 |
| (104) | Map field update, fuzzy ARTMAP | w^ab_{Jk}(new) = y^{(F2^b)} ∧ w^ab_J(old) = 1 if k = K, 0 otherwise | | 29 |
| (105) | Slow-learning map field update | w^ab_J(new) = (1 - beta_ab) w^ab_J(old) + beta_ab [y^{(F2^b)} ∧ w^ab_J(old)] | beta_ab map field learning rate | 29 |
| (106) | Conditional probability estimate | p_hat(c^b_K | c^a_J) = w^ab_{JK} / sum_{i=1}^{N_b} w^ab_{Ji} | | 29 |
| (107) | Parallel match tracking, fusion ARTMAP | rho_k = rhobar_k + Delta rho, for all k | rhobar_k baseline | 30 |
| (108) | Vigilance increment | Delta rho = (M^n_J - rhobar_n) + epsilon | | 30 |
| (109) | Least predictive module | n = argmin_k (M^k_J) | | 30 |
| (110) | Normalised power rule, ART-EMAP | y^{(F2^a)}_j = (T^a_j)^p / sum_{i=1}^{N_a} (T^a_i)^p, p > 1 | T^a activations | 30 |
| (111) | Threshold rule, ART-EMAP | y^{(F2^a)}_j = [T^a_j - T]^+ / sum_{i=1}^{N_a} [T^a_i - T]^+ | T threshold; [xi]^+ = max{0, xi} | 30 |
| (112) | First map field activity, ART-EMAP | y^{(F1^ab)} = S^ab | | 30 |
| (113) | Map field sum | S^ab_k = sum_{j=1}^{N_a} w^ab_{jk} y^{(F2^a)}_j | | 31 |
| (114) | Class prediction, second map field | y^{(F2^ab)}_k = 1 if k = K, 0 otherwise | | 31 |
| (115) | Predicted class, ART-EMAP | K = argmax_k [y^{(F1^ab)}_k] | | 31 |
| (116) | Decision criterion for F2^ab | y^{(F2^ab)}_k = 1 if y^{(F1^ab)}_k > (DC) y^{(F1^ab)}_j for all j != k; 0 otherwise | DC >= 1 | 31 |
| (117) | Power rule on F1^ab | y^{(F1^ab)}_k = (S^ab_k)^q / sum_{i=1}^{N_b} (S^ab_i)^q, q > 1 | q power parameter | 31 |
| (118) | Evidence accumulation | T^ab_k(new) = T^ab_k(old) + y^{(F1^ab)}_k | T^ab initialised to 0 | 31 |
| (119) | F2^ab after accumulation | y^{(F2^ab)}_k = 1 if T_k > (DC) T_j for all j != k; 0 otherwise | | 31 |
| (120) | Fuzzy ARAM activation | T_j = gamma |x^a ∧ w^a_j| / (alpha_a + |w^a_j|) + (1 - gamma) |x^b ∧ w^b_j| / (alpha_b + |w^b_j|) | gamma in [0,1] | 31 |
| (121) | F1 activity, fuzzy ARAM | y^{(F1^m)}_j = x^m if F2^m inactive; x^m ∧ w^m_J otherwise | m in {a, b} | 32 |
| (122) | F2 activity, fuzzy ARAM | y^{(F2)}_j = 1 if j = J, 0 otherwise | | 32 |
| (123) | Per-module match, fuzzy ARAM | M^m_J = ||y^{(F1^m)}||_1 / ||x^m||_1 = ||x^m ∧ w^m_J||_1 / ||x^m||_1 | rho_m in [0,1] | 32 |
| (124) | Map field activity, PFAM | y^{(F^ab)} = y^{(F2^b)} ∧ w^ab_J / ||w^ab_J||_1 | | 32 |
| (125) | Map field update, PFAM | w^ab_J(new) = w^ab_J(old) + y^{(F^ab)} | | 32 |
| (126) | Constraint on rho_a under match tracking | 0 <= rho_a <= min(1, M^a_J + epsilon), 0 < epsilon << 1 | | 32 |
| (127) | Centroid update, PFAM | mu^a_j(new) = mu^a_j(old) + (1/||w^ab_J||_1) (x^a - mu^a_j(old)) | x^a complement coded for w, not for mu | 33 |
| (128) | MAP or minimum-risk estimate | p_hat(c^b_k | x^a) = p_hat(x^a | c^b_k) p_hat(c^b_k) l(c_{jk}) | l(c_{jk}) cost of choosing c^b_k when class is c^b_j | 33 |
| (129) | Class prior, PFAM | p_hat(c^b_k) = (sum_{j=1}^{N_a} w^ab_{jk}) / (sum_{k=1}^{N_b} sum_{j=1}^{N_a} w^ab_{jk}) | | 33 |
| (130) | Parzen-window density, PFAM | p_hat(x^a | c^b_k) = (sum_{j=1}^{N_a} 1_{c^b_k}(mu^a_j) e^{-||x^a - mu^a_j||^2_2 / (2 sigma_j^2)} / (2pi)^{d/2} sigma_j^d) / (sum_{i=1}^{N_a} 1_{c^b_k}(mu^a_i)) | d input dimension; Sigma_j = sigma_j^2 I | 33 |
| (131) | Class indicator | 1_{c^b_k}(mu^a_j) = 1 if mu^a_j in c^b_k, 0 otherwise | | 33 |
| (132) | Kernel width, nearest neighbour form | sigma_j = (1/r) min_i ||mu^a_j - mu^a_i||_2 | r user-defined overlap parameter | 33 |
| (133) | Kernel width, k-nearest neighbours | sigma_j = (1/k) sum_{i=1}^{k} ||mu^a_j - mu^a_i||, 1 <= k <= N_a - 1 | | 33 |
| (134) | Class vector, ARTMAP-IC | y^b_i = 1 if x^a in class i, 0 otherwise | | 33 |
| (135) | Counting field F3 activity | y^{(F3)}_j = y^{(F2^a)}_j in training; c_j y^{(F2^a)}_j / sum_{i=1}^{N_a} c_i y^{(F2^a)}_i in prediction | c_j instance count | 34 |
| (136) | Map field activity, ARTMAP-IC | y^{(F^ab)} = y^b ∧ U in training; U in prediction | | 34 |
| (137) | Map field input component | U_k = sum_{j=1}^{N_a} w^ab_{jk} y^{(F3)}_j, k = 1..N_b | N_b number of classes | 34 |
| (138) | Training match, ARTMAP-IC | M^ab_J = ||y^b ∧ U||_1 / ||y^b||_1 = ||y^b ∧ w^ab_J||_1 | ||y^b||_1 = 1 | 34 |
| (139) | MT- vigilance reset | rho_a(new) = M^a_J + epsilon, epsilon <= 0 and ||epsilon|| small | | 34 |
| (140) | Instance count update | c_j(new) = c_j(old) + y^{(F2^a)}_j, c_j initialised to 0 | | 34 |
| (141) | Q-max contrast enhancement | y^{(F2^a)}_j = T_j / sum_{lambda in Lambda} T_lambda if j in Lambda; 0 otherwise | Lambda = Q largest categories; Q user parameter | 34 |
| (142) | Class probability, ARTMAP-IC | sigma_k = U_k / sum_{l=1}^{N_b} U_l = (sum_{j in Lambda} w^ab_{jk} c_j T_j) / (sum_{l=1}^{N_b} sum_{j in Lambda} w^ab_{jl} c_j T_j) | | 34 |

Tables with equation-like content are transcribed in the Parameters and Figures sections below.

## Parameters

Symbols given a role on these pages. None is given a numerical value in the text; every one is a user-set parameter or a range. Table 5 (p. 25) lists the supervised notation. Table 2 and Table 3 (p. 21) give the HAC forms.

| Symbol | Value or range as printed | Used for | Page |
|---|---|---|---|
| L | integer, number of layers | HART-J, HART-S | 18, 19 |
| rho_l, rho_hat_l | in [0,1] | layer vigilance and effective vigilance | 18 |
| epsilon (HART-S) | resolution parameter; no split when |x_k| < epsilon S | fuzzy HART-S depth | 19 |
| gamma (DDVFA) | gamma >= 1, power parameter (kernel width) | Eq. (77) | 20 |
| gamma* | 0 <= gamma* <= gamma | Eq. (79), (81) | 20 |
| rho_LB, rho_UB | 0 <= rho_LB <= rho_UB <= 1 | DDVFA dual vigilance | 20 |
| alpha (DDVFA, Merge ART) | choice parameter | Eqs. (77), (80) | 20 |
| K (fusion ART) | number of input channels | Eq. (82) | 21 |
| gamma^k | in [0,1], channel contribution | Eq. (82) | 21 |
| alpha^k | in (0, infinity), choice | Eq. (82) | 21 |
| rho^k, rhobar_k | in [0,1]; baseline vigilance | Eq. (83) | 22 |
| beta^k | in (0,1], learning rate | Eq. (84) | 22 |
| eta | user-defined correlation threshold | BARTMAP | 22 |
| R^k, D^k_j, N | robustness, scatter, category count | Eqs. (90) to (95) | 23, 24 |
| Lmax (HART-J) | floor(n+1), bound | Eq. (73) | 19 |
| rho (Merge ART stage) | rho = rho_UB | Merge ART final step | 20 |
| rho_ab | in [0,1] | map field vigilance | 28, 29 |
| beta_ab | map field learning rate | Eq. (105) | 29 |
| epsilon (MT+) | 0 < epsilon << 1 | Eq. (98), (126) | 28, 32 |
| epsilon (MT-) | epsilon <= 0, ||epsilon|| small | Eq. (139) | 34 |
| r | user-defined overlap parameter | Eq. (132) | 33 |
| k | 1 <= k <= N_a - 1 | Eq. (133) | 33 |
| p (ART-EMAP power) | p > 1 | Eq. (110) | 30 |
| T (ART-EMAP threshold) | threshold | Eq. (111) | 30 |
| DC | DC >= 1 decision criterion | Eqs. (116), (119) | 31 |
| q | q > 1 power parameter | Eq. (117) | 31 |
| gamma (ARAM) | in [0,1] contribution | Eq. (120) | 31 |
| alpha_a, alpha_b, alpha_m | choice parameters, > 0 | Eq. (120), text p. 32 | 31, 32 |
| beta_m | in [0,1] | text p. 32 | 32 |
| rho_m | in [0,1] | Eq. (123) | 32 |
| d | input dimension | Eq. (130) | 33 |
| sigma_j | kernel width | Eqs. (130), (132), (133) | 33 |
| Q (ARTMAP-IC) | user-defined count of contrast-enhanced categories | Eq. (141); Q = 1 is WTA | 34 |
| c_j | instance count | Eqs. (135), (140) | 34 |

## Figures and tables

- Figure 2, Elementary ARTMAP model (p. 26). Schematic: ART_a and ART_b with F1 and F2 fields, LTM weights theta^a, theta^b and theta^ab, the map field F^ab, and the map field orienting subsystem with match tracking. Schematic, not data.
- Algorithm 2, Elementary ARTMAP algorithm (p. 27). Pseudocode for training and inference. Not a simulation.
- Table 2, DDVFA's activation and match functions (p. 21). Lists HAC forms for f and g. Schematic of formulas.
- Table 3, Merge ART's activation and match functions (p. 21). Lists HAC forms for Merge ART. Schematic of formulas.
- Table 4, Summary of the code representations used by the unsupervised learning ART models (p. 25). Classifies 24 models as WTA or distributed for activation, match and learning. Review, not data.
- Table 5, Supervised ART models notation (p. 25). Symbol list. Schematic.

## Simulations

None. The pages report no simulation, benchmark or experiment. Papers the text cites for results (Kim and Wunsch II, 2011 on GPU ARTtree; Bartfai, 1995 on SMART vs HART-J; Xu and Wunsch II, 2011 on gene expression; Andonie and Sasu, 2006; Anagnostopoulos and Georgiopoulos, 2003) are reported only as the survey's summary of those results.

## Claims, predictions, limits

Stated by the authors on these pages:

- GPU ARTtree gives a large speed-up for deep trees and is slower for small trees, because of transfer penalties (p. 18, citing Kim and Wunsch II, 2011).
- Parallel HART-J learning needs fewer epochs than sequential learning, but sequential learning gives fewer categories (p. 19).
- SMART builds a larger model than HART-J, because its internal feedback forces categorisation (p. 19, citing Bartfai, 1995).
- ArboART needs only partial recomputation when a sample is added (p. 18).
- DDVFA is designed to improve memory compression and online HAC (p. 19). Merge ART, used in series after DDVFA, mitigates input-order dependence in online learning where input order cannot be handled offline (p. 20).
- BARTMAP learns offline (p. 22).
- Match tracking is an ARTMAP training mechanism that trades generalisation for specificity (p. 26). Omitting it reduces computation and improves generalisation (Anagnostopoulos and Georgiopoulos, 2003; Andonie and Sasu, 2006; p. 29).
- Fusion ARTMAP's parallel match tracking gives credit assignment to individual sensors (p. 30).
- ART-EMAP accuracy improves with larger DC and more samples (p. 31, citing Carpenter and Ross, 1995).
- ARTMAP-IC's MT- reduces model complexity (p. 33).

## Relations

Works the text says it builds on, extends or contrasts with, as printed:

- ART 1 (Carpenter and Grossberg, 1987a) is the base for SMART (p. 18) and HART-J, HART-S (p. 19).
- ART 1.5-SSS (Ishihara et al., 1993), ART 1.5 (Levine and Penz, 1990), ART 2 (Carpenter and Grossberg, 1987b) are the base for ArboART (p. 18).
- Fuzzy ART (Carpenter et al., 1991c) is the base for fuzzy HART-S (Bartfai and White, 1997a) and for the local modules of DDVFA (Brito da Silva et al., 2018). The pages do not name fuzzy ART as the base of fusion ART or GHF-ART.
- HF-ART (Meng and Tan, 2012) is extended to multiple channels by GHF-ART (p. 23).
- Fuzzy ARTMAP (Carpenter et al., 1992) is extended by BARTMAP (p. 22), fusion ARTMAP (p. 29), PFAM (p. 32), ARTMAP-IC (p. 33) and ART-EMAP (p. 30).
- ARTMAP (Carpenter et al., 1991a) is the base for simple ARTMAP (Serrano-Gotarredona et al., 1998) and fuzzy ARTMAP.
- ARAM (Tan, 1995) is contrasted with fuzzy ARTMAP; fuzzy ARAM with gamma = 1 equals fuzzy ARTMAP (p. 32).
- FALCON (Tan, 2004) is a fusion ART instance with 3 channels (p. 22).
- Pearson correlation (Bain and Engelhardt, 1992) is the similarity used by BARTMAP (p. 23).
- Parzen window (Cacoullos, 1966; Parzen, 1962) and PNN (Specht, 1990) are the basis of PFAM (p. 33).
- LAPART 1 (Healy et al., 1993) and LAPART 2 (Healy and Caudell, 1998) (p. 30).
- Simplified fuzzy ARTMAP (SFAM) is Kasuba (1993); Vakil-Baghmisheh and Pavesic (2003) give another simplified design (p. 29).
- Fuzzy min-max (Simpson, 1992) is a supervised hyperbox method, cited as a clustering counterpart in Section 2.1.4 (p. 29).

## Forward and backward references

- Symbols defined in earlier sections, found in full_text: the ART 1 and fuzzy ART dynamics (Sec. 2.1.1, 2.1.3), Gaussian ART (Sec. 2.1.6), the ART 1 weight vectors of Sec. 2.1.1, and the fuzzy ART learning rule Eq. (22) (cited on p. 32). The ARTMAP equations (96) to (101) build on the ART 1 dynamics of Sec. 2.1.1 and the Algorithm 1 cited on p. 27. I did not search full_text for each definition in this pass; these pointers are from the printed cross-references, not from a lookup in full_text.
- Equation (33) is cited on p. 32 as the Gaussian ART activation T^a_j, defined in the Gaussian ART section of the earlier text (Sec. 2.1.6). Not checked in full_text.
- Section 6.1 (offline pre-processing for input order) is cited on p. 20. Defined in a later section of the survey.
- Equation (100) and (101) are used again by Gaussian ARTMAP (p. 32).
- Later parts depend on the notation of Table 5 (p. 25): the map field F^ab, the vigilance rho_l, and the baseline vigilance rhobar (the text on p. 25 defines them and Sections 3.1.1 to 3.1.10 reuse them).

## Uncertain

- The text layer of page 21 and page 25 is correct for table headings but has repeated and fragmented symbols in the Table 2 centroid row (the l component and the exponent gamma* in the Table 2 match cell). I read the cell from the image; the transcription above follows the image.
- Figure 2 (p. 26) and Table 4 (p. 25) are complete as shown. No claims rest on unreadable parts.
- Some printed equations use the notation ||·|| and |·| interchangeably for the 1-norm (for example Eqs. (120), (123)). I transcribed each as printed.
- Equation (100): the printed index is over k, with the class-dependent K = arg max over sigma_k. The image shows this as printed.
- The paper gives no numerical values for any constant; the parameter table records ranges only.
- Algorithm 1 (the generic ART dynamics) is cited on p. 27 but not reproduced in this segment; it sits in the earlier section and was not read here.

## Page log

page_view: PDF p. 18 — ARTtree GPU note, SMART (Sec. 2.3.2), ArboART (Sec. 2.3.3), HART-J start with Eqs. (71) and (72), Eq. (73) begins p. 19.
page_view: PDF p. 19 — Eq. (73), HART-J comparison with SMART, HART-S (Sec. 2.3.5) with Eqs. (74) and (75), DDVFA start (Sec. 2.3.6), Eq. (76).
page_view: PDF p. 20 — DDVFA Eqs. (77) to (81), dual vigilance, Merge ART description, Sec. 2.4 and 2.4.1 heading.
page_view: PDF p. 21 — Table 2 (DDVFA activation and match), Table 3 (Merge ART), Eq. (82) fusion ART activation, start of Sec. 2.4.1 text on p. 22.
page_view: PDF p. 22 — Eq. (83), Eq. (84), fusion ART generalisations, BARTMAP (Sec. 2.4.2) start.
page_view: PDF p. 23 — Eqs. (85) to (87) BARTMAP correlation, GHF-ART (Sec. 2.4.3) with Eqs. (88) to (92).
page_view: PDF p. 24 — Eqs. (93) to (95), H-BARTMAP (Sec. 2.4.4), Sec. 2.5 Summary, Sec. 3 and 3.1 introduction.
page_view: PDF p. 25 — Table 4 (ART code representations), Table 5 (supervised notation).
page_view: PDF p. 26 — Figure 2 (elementary ARTMAP schematic), Sec. 3.1 text, Sec. 3.1.1 start.
page_view: PDF p. 27 — Algorithm 2 (elementary ARTMAP), map field activity Eq. (96).
page_view: PDF p. 28 — Eqs. (97) to (101), simple ARTMAP, Sec. 3.1.2 fuzzy ARTMAP, Eq. (102).
page_view: PDF p. 29 — Eqs. (103) to (106), SFAM, Sec. 3.1.3 fuzzy min-max, Sec. 3.1.4 fusion ARTMAP start.
page_view: PDF p. 30 — Eqs. (107) to (109) parallel match tracking, LAPART (Sec. 3.1.5), ART-EMAP (Sec. 3.1.6) with Eqs. (110), (111), (112).
page_view: PDF p. 31 — Eqs. (113) to (120), ART-EMAP output rules and evidence field, ARAM (Sec. 3.1.7) start.
page_view: PDF p. 32 — Eqs. (121) to (126), ARAM match and resonance, Gaussian ARTMAP (Sec. 3.1.8), PFAM (Sec. 3.1.9) start.
page_view: PDF p. 33 — Eqs. (127) to (134), PFAM inference, ARTMAP-IC (Sec. 3.1.10) start.
page_view: PDF p. 34 — Eqs. (135) to (142), ARTMAP-IC counting field, map field, Q-max inference, class probability.

## Segment check

Counted: all numbered equations (71) to (142) on PDF pp. 18 to 34 against the note's equation table (72 rows, all present). Tables: Table 2 and Table 3 (p. 21), Table 4 (p. 25, 24 model rows), Table 5 (p. 25, 16 symbols). Figure 2 (p. 26), Algorithm 2 (p. 27). No printed section headings missing from the Scope and Content sections. Page images rendered and checked for pp. 24, 25, 30, 34; the text layer for the other pages matches the note.

Added: nothing. Every equation, table and figure on the segment pages already had a row.

Corrected:
- Table 4 count, Figures and tables section: "Classifies 25 models" changed to "Classifies 24 models" (page 25 prints 24 model rows).

Checked against the page image and found correct: Eqs. (93), (95) (exponent N/(N+1)), (107) to (109), (110), (111), (135), (137), (138), (139), (141), (142). Also checked against the printed text layer, with no discrepancy: Eqs. (71) to (84), (85) to (92), (96) to (106), (112) to (134), (136), (140). Parameter values: the paper gives no numerical constants; the Parameters table records ranges, and the ranges for rho_LB/rho_UB, beta^k, gamma^k, Q and DC match the printed text on pp. 20, 22, 31, 34. Figures: Figure 2 and Algorithm 2 descriptions match pp. 26 and 27.
