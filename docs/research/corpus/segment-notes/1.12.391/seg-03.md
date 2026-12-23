# Segment 3 of 4, PDF pp. 35 to 51: supervised ART models (3.1.11 to 3.2.6) and ART for reinforcement learning (4 to 4.4)

## Scope

PDF pages 35 to 51 of the survey, covering printed pages 35 to 51. Every page was rendered at 130 dpi and read as an image; the text layer was read alongside. Bibliography: none of pp. 35 to 51 is bibliography. The references start after the last section here.

Section headings as printed:

- 3.1.11 Distributed ARTMAP, p. 35
- 3.1.12 Hypersphere ARTMAP, p. 36
- 3.1.13 Ellipsoid ARTMAP, p. 36
- 3.1.14 µARTMAP, p. 36
- 3.1.15 Default ARTMAPs, p. 38
- 3.1.16 Boosted ARTMAP, p. 39
- 3.1.17 Fuzzy ARTMAP with input relevances, p. 40
- 3.1.18 Bayesian ARTMAP, p. 41
- 3.1.19 Generalized ART, p. 42
- 3.1.20 Self-supervised ARTMAP, p. 43
- 3.1.21 Biased ARTMAP, p. 44
- 3.1.22 TopoART-C, p. 45
- 3.2 Architectures for regression, p. 45
- 3.2.1 PROBART, p. 45
- 3.2.2 FasArt and FasBack, p. 46
- 3.2.3 Fuzzy ARTMAP with input relevances, p. 47
- 3.2.4 Generalized ART, p. 47
- 3.2.5 TopoART-R, p. 47
- 3.2.6 Bayesian ARTMAP for regression, p. 48
- 3.3 Summary, p. 48
- 4 ART models for reinforcement learning, p. 48
- 4.1 Reactive FALCON, p. 48
- 4.2 Temporal difference FALCON, p. 49
- 4.3 Unified ART, p. 50
- 4.4 Extended unified ART, p. 51

Part of the document that continues the survey of supervised ART. The pages describe, for each variant, its training and inference rules. Models for classification come first (3.1), then regression (3.2), then ART used for reinforcement learning (4). Section 3.3 and Table 6 summarise the supervised models by coding (WTA or distributed) and mapping (one-to-one, many-to-one, many-to-many). The authors write each model as a set of equations on the ART modules ART_a and ART_b and the map field W^ab.

## Content by section

3.1.11 Distributed ARTMAP (pp. 35 to 36). Carpenter, Milenova and Noeske (1998) (Distributed ARTMAP). The model aims at compactness and noise robustness, meaning fewer categories, with fast stable learning through distributed codes. Carpenter (2003) is cited for the containment order dARTMAP ⊃ ARTMAP-IC ⊃ default ARTMAP ⊃ fuzzy ARTMAP. For classification, ART_a is a distributed ART module and ART_b is replaced by a binary class-membership vector (Eq. 134 in 3.1.10). A power-law increased-gradient CAM rule with parameter p gives contrast enhancement; as p grows the network approaches WTA. Training alternates between distributed and WTA modes, uses MT- match tracking, and has a counting field F3. Eq. 143 is the distributed choice-by-difference activation, and Eqs. 144 and 145 are the IG CAM steady states. Eqs. 146 to 149 give the counting field and match signals for both modes. A credit-assignment step inhibits nodes tied to the wrong class before learning. Inference runs in distributed mode with learning off.

3.1.12 Hypersphere ARTMAP (p. 36). Anagnostopoulos and Georgiopoulos (2000). Follows fuzzy ARTMAP (3.1.2) but uses hypersphere ART (2.1.7) for both ART_a and ART_b. The text is one paragraph and gives no equations.

3.1.13 Ellipsoid ARTMAP (p. 36). Anagnostopoulos and Georgiopoulos (2001a,b). Follows fuzzy ARTMAP with ellipsoid ART (2.1.8) for both modules. No equations.

3.1.14 µARTMAP (pp. 36 to 38). Gomez-Sanchez et al. (2002) and Sanchez et al. (2000). A fuzzy ARTMAP variant that regulates the conditional entropy H(ART_b|ART_a) between input and output categories to reduce category proliferation from overlapping classes. Map-field probabilities come from an LTM unit modelled on PROBART (3.2.1). Training has two phases. The first is online and uses a map-field vigilance on the per-node entropy h_J with a user threshold h_max (Eqs. 151 to 155). The second is offline and re-estimates probabilities from a co-occurrence matrix V^ab (Eqs. 156 and 157); if the total entropy exceeds H_max, the category with the largest entropy contribution is removed and a baseline vigilance is raised (Eq. 158). Eq. 159 gives the safe-µARTMAP distance criterion (Gomez-Sanchez et al., 2001), which limits the growth of a category per presentation by a parameter δ. Setting δ = 1 removes the constraint. The text says h_max = 0 gives single-class mapping and that large h_max and H_max reduce µARTMAP to PROBART; h_max = 0 with large H_max gives fuzzy ARTMAP.

3.1.15 Default ARTMAPs (pp. 38 to 39). Default ARTMAP 1 (Carpenter, 2003) uses a distributed code for continuous-valued prediction. It has no ART_b, uses choice-by-difference (Eq. 160; Carpenter and Gjaja, 1994) and MT- search (Carpenter and Markuzon, 1998). Inference uses IG CAM (Eqs. 161 and 162). Default ARTMAP 2 (Amis and Carpenter, 2007) adds a distributed-next-input test in training, so that a WTA-correct sample is also correct under the distributed code; if not, match tracking runs.

3.1.16 Boosted ARTMAP (pp. 39 to 40). Verzi et al. (1998), inspired by boosting (Schapire, 1990), related to PROBART (Marriott and Harrison, 1995). Offline learning. Category errors are estimated after a first pass (Eqs. 163 to 166). Vigilances of nodes whose error exceeds ε_max are raised by δ (Eq. 167). Prediction is argmax of the map-field weights (Eq. 168). The text says this first version cannot handle populated exceptions, meaning a class nested inside another class. The second version (Verzi et al., 2006) adds match tracking with an error tolerance ε (Eqs. 169 to 172; ceiling function in Eq. 170). The text states that boosted ART generalises fuzzy ART and that boosted ARTMAP reduces to fuzzy ARTMAP or PROBART for particular parameter values. Verzi et al. (2006, 2002, 2001) add structural risk minimisation with Rademacher penalisation (Koltchinskii, 2001).

3.1.17 Fuzzy ARTMAP with input relevances (pp. 40 to 41). Andonie and Sasu (2003, 2006) and Andonie et al. (2003), FAMR. The map field is updated as a stochastic approximation (Andonie, 1990) with a relevance factor q_t per sample for noisy heterogeneous sources (Eqs. 173 to 177). Resonance uses M_J^ab = N_b w_JK ≥ ρ_ab (Eq. 177).

3.1.18 Bayesian ARTMAP (pp. 41 to 42). Vigdor and Lerner (2007), BAM, a generative model based on Bayes decision theory using Bayesian ART (2.1.10) modules and Gaussian mixtures. The map field is a sample-count matrix N with joint and conditional probability estimates (Eqs. 178 to 185). Match tracking uses the conditional posterior against ρ_ab (Eq. 179) and a temporary vigilance margin δ (Eq. 180). Inference uses a Bayes posterior (Eq. 183). Variants for semi-supervised learning (Nooralishahi et al., 2018; Tang and Han, 2010) and associative memory (Chin et al., 2016) are cited.

3.1.19 Generalized ART (pp. 42 to 43). Yap et al. (2008), GART, a hybrid of a modified Gaussian ART (Williamson, 1996) for clustering and a GRNN (Specht, 1991) for prediction. The mapping is one-to-one. Learning uses an ε-insensitive loss (Eq. 187) that reduces to the Laplacian loss at ε = 0. Centroids and standard deviations are updated (Eqs. 191 to 193). Prediction is a weighted average of the category centroids (Eq. 194). Enhanced GART (EGART, Yap et al., 2010) adds pruning and rule extraction and uses a Laplacian likelihood (Eqs. 195 and 196). IGART (Yap et al., 2011) adds an ordering algorithm (Dagher et al., 1999) and multivariate prediction (Eq. 198).

3.1.20 Self-supervised ARTMAP (pp. 43 to 44). Amis and Carpenter (2010), SSARTMAP. Phase 1 is supervised and only d̄ of the d features are presented; unspecified features get complement value 1 (Eq. 199). Choice uses an undercommitment term (Eqs. 200 and 201) and learning follows Eq. 202. Phase 2 is unsupervised with all features, slow learning, and vigilance zero; it uses the distributed instar law (Eq. 203). Inference matches the unsupervised phase without learning.

3.1.21 Biased ARTMAP (pp. 44 to 45). Carpenter and Gaddam (2010), bARTMAP. Adds a featural bias vector e that shifts attention after a predictive error (Eqs. 204 to 206). The bias update is Eq. 207 with a bias strength λ ≥ 0; λ = 0 gives fuzzy ARTMAP. The model is described as handling ordering effects in fast online learning.

3.1.22 TopoART-C (p. 45). Tscherepanow and Riechers (2012). Classifier built from fuzzy topoART (2.2.2) with a classification layer F3 and, in module B, a mask layer F0 for incomplete data. Training has two layered vigilance tests, the first as in fuzzy ART and the second supervised. Prediction uses topoART B only.

3.2 Architectures for regression (p. 45). The text says ARTMAP variants can be used for regression (Sasu and Andonie, 2013) and that fuzzy ARTMAP is a universal function approximator (Verzi et al., 2003). It also cites Sasu and Andonie (2012) for a comparative study.

3.2.1 PROBART (pp. 45 to 46). Marriott and Harrison (1995). Fuzzy ARTMAP variant for noisy continuous mappings with no match tracking. The map field is a co-occurrence counter (Eqs. 208 and 209). Prediction is an average over ART_b categories weighted by conditional probabilities (Eq. 210). The text says PROBART needs large ART_a vigilance and so produces many categories (Gomez-Sanchez et al., 2002). Modified PROBART (Srinivasa, 1997) replaces the WTA prediction with a distributed one weighted by match values and win frequencies (Eq. 211).

3.2.2 FasArt and FasBack (pp. 46 to 47). Izquierdo et al. (1996, 2001) reinterpret fuzzy ARTMAP as a fuzzy logic system with triangular memberships (Eqs. 212 and 213) and a centroid update (Eq. 214). Defuzzification is Eq. 215; the text says FasArt is a universal function approximator. FasBack (Izquierdo et al., 1997, 2001) adds gradient descent on squared error (Eqs. 216 and 217) after the match-based cycle. Variants cited: recurrent (Palmero et al., 2000), distributed (Parrado-Hernández et al., 2003), dynamic (Izquierdo et al., 2009).

3.2.3 FAMR for regression (p. 47). Uses the PROBART prediction (Eq. 210). PROBART is described as a special case of FAMR with q0 = 0, constant q_t = q, and ρ_ab = 0.

3.2.4 Generalized ART (p. 47). Classification or regression by setting ρ_b = 1 or ρ_b = ρ_a (Yap et al., 2008).

3.2.5 TopoART-R (pp. 47 to 48). Tscherepanow (2011). Regression variant of fuzzy topoART. Module B has an input control layer F0. Inference builds a temporary category from enclosing partial categories or from a weighted average of active nodes; the prediction is the centre of the interval of the missing attribute. No equations on these pages beyond the cited Eq. 70 and Eq. 20 from 2.2.2.

3.2.6 Bayesian ARTMAP for regression (p. 48). Sasu and Andonie (2013), BAR. Prediction is the posterior-weighted sum of ART_b centroids (Eq. 218). The text says BAR is a universal function approximator.

3.3 Summary (p. 48). Table 6 lists each model's training, inference, mapping and references. The text says the table records whether WTA or distributed (D) coding is used and whether the mapping is many-to-one, many-to-many or one-to-one.

4 ART models for reinforcement learning (p. 48). Agents learn in real time from a changing environment. Applications are computer games (da Silva and Goes, 2018; Wang et al., 2009; Wang and Tan, 2015) and situation awareness (Brannon et al., 2006, 2009).

4.1 Reactive FALCON (pp. 48 to 49). Tan (2004), R-FALCON. A fusion ART model (2.4.1) with three F1 channels: sensory, motor and feedback. Prediction sets the inputs to s, all-ones and [1, 0]. The text notes that the feedback field is modelled as [r, 1 − r]. Action choice is argmax over the motor-field activity (Eqs. 219 and 220). Learning uses reward or penalty inputs (complement for penalty). The text says R-FALCON suffers category proliferation, needs pruning, and handles only immediate rewards.

4.2 Temporal difference FALCON (pp. 49 to 50). Tan (2006) and Tan et al. (2008), TD-FALCON. Adds temporal-difference learning from Q-learning (Watkins and Dayan, 1992) and SARSA (Rummery and Niranjan, 1994), citing Sutton and Barto (2018). Q-values are read from the reward channel (Eqs. 221 and 222). Update rules are Eqs. 223 to 227, with a self-scaling form in Eq. 227. The text says TD-FALCON learns faster and yields a larger network than gradient methods, and that the Q range [0, 1] limits the problems it can solve.

4.3 Unified ART (p. 50). Seiffertt and Wunsch II (2010). Fuzzy ART plus a controller matrix V of value estimates. Action choice and controller update depend on the signal type (Eqs. 228 to 230). Supervised signal sets v to v_max for the correct action; reinforcement signal adds α r (Eq. 231); unsupervised signal leaves the controller unchanged. Applications: situation awareness (Brannon et al., 2006, 2009).

4.4 Extended unified ART (p. 51). Seiffertt and Wunsch II (2010). Fuzzy ART with state matrix W, critic matrix V, and actor matrix U. Learning uses one vigilance test in unsupervised mode, a reinforcement vigilance on the TD error in RL mode (Eq. 232 for action choice, Eq. 233 for the actor update with bound u_max), and a supervised vigilance on top in supervised mode. The text is cut at the page foot; the supervised rule continues on the next page of the document, outside this segment.

## Architecture and mechanisms

- Coding modes: WTA (one winner, p. 35 to 36 for distributed ARTMAP's WTA mode; Table 6 lists WTA training for every classification and regression model, with WTA/D training for distributed ARTMAP, Default ARTMAP 2 and self-supervised ARTMAP) and distributed D (IG CAM steady state with exponent p, pp. 35, 38; Default ARTMAP 1 p. 38; SSARTMAP p. 44). Table 6, p. 49, gives the mode of each model.
- Mapping types: one-to-one (GART, p. 42; regression GART p. 47), many-to-one, many-to-many (Table 6 p. 49).
- Map field W^ab: the inter-ART link. In PROBART (p. 46) it is a co-occurrence counter with W = 0 at start; in boosted ARTMAP (p. 39) it holds weights per class, and a node's vigilance is raised by δ when its error exceeds ε_max (Eq. 167); in FAMR (p. 40) it carries relevance-weighted updates; in BAM (p. 41) it is a sample-count matrix N.
- Match tracking: MT- (Carpenter and Markuzon, 1998) used by distributed ARTMAP (p. 35), default ARTMAP 1 (p. 38), and biased ARTMAP (p. 45). A variant for boosted ARTMAP (p. 40) uses an error tolerance ε. BAM (p. 41) lowers vigilance by δ on a mismatch.
- Credit assignment (p. 36): after a resonant distributed-mode event, nodes tied to the wrong class are inhibited and the F2 activity is renormalised.
- Distributed next-input test (p. 39): Default ARTMAP 2 checks a WTA-learned sample under the distributed code; on failure, match tracking reverts to WTA.
- Undercommitment (p. 44): SSARTMAP's choice term reduces with the degree of undercommitment φ_j.
- Bias vector (p. 45): biased ARTMAP's e_i update with strength λ.
- Mechanisms of RL (pp. 48 to 51): action selection by argmax over action-layer activity (R-FALCON), over Q-values (TD-FALCON), over controller values a = y^T V (unified ART), and over actor values U (extended unified ART). TD-FALCON uses Q-learning or SARSA targets.

## Equations

Equation rows for every numbered display on pp. 35 to 51. Labels as printed. The equation column is transcribed from the page images.

| Label | Defines | Equation | Variables | PDF page |
|---|---|---|---|---|
| (143) | dARTMAP distributed choice-by-difference activation | T_j = Σ_{i=1}^{2d} [x_i^a ∧ (1 − τ_i^bu)] + (1 − α) Σ_{i=1}^{2d} τ_i^bu, α ∈ (0,1) | x^a input, τ^bu bottom-up weights, d input dim., α choice | 35 |
| (144) | IG CAM steady state, distributed mode, Λ' nonempty | y_j^(F2a) = 1/∣Λ'∣ for j ∈ Λ'; 0 otherwise | Λ' = {j : T_j = (2−α)d}, cardinality | 35 |
| (145) | IG CAM power rule, distributed mode, Λ' empty | y_j^(F2a) = [1 + Σ_{λ∈Λ, λ≠j} (((2−α)d − T_j)/((2−α)d − T_λ))^p]^(−1) for j ∈ Λ; 0 otherwise | Λ = {j : T_j ≥ T^u}, p power | 35 |
| (146) | counting field F3 activity | y_j^(F3a) = c_j y_j^(F2a) / Σ_{λ=1}^{C} c_λ y_λ^(F2a) | c_j instance count, C committed nodes | 35 |
| (147) | match signal, distributed mode | σ_i = Σ_{j=1}^{C} [y_j^(F3a) − τ_{j,i}^td]^+, i = 1..2d | τ^td top-down thresholds | 36 |
| (148) | counting field activity, WTA mode | y_j^(F3a) = y_j^(F2a) = 1 if j = J; 0 otherwise | J winner | 36 |
| (149) | match signal, WTA mode | σ_i = 1 − τ_{J,i}^td, i = 1..2d | J winner | 36 |
| (150) | conditional entropy of µARTMAP | H(ART_b given ART_a) = Σ_{j=1}^{N_a} h_j | h_j node contribution | 36 |
| (151) | per-node entropy | h_j = −p̂(c_j^a) Σ_{k=1}^{N_b} p̂(c_k^b∣c_j^a) log_2 p̂(c_k^b∣c_j^a) | c_j^a, c_k^b categories | 37 |
| (152) | map-field vigilance, µARTMAP online phase | M_J^ab = h_J | J resonant node of ART_a | 37 |
| (153) | conditional probability estimate | p(c_k^b∣c_j^a) = y_k^(F^ab)/∣∣y^(F^ab)∣∣_1 if j = J; w_jk^ab/∣∣w_j^ab∣∣_1 otherwise | y^(F^ab) map-field activity | 37 |
| (154) | prior on ART_a category | p(c_j^a) = ∣∣y^(F^ab)∣∣_1 / (∣∣y^(F^ab)∣∣_1 + Σ_{i≠J} ∣∣w_i^ab∣∣_1) if j = J; ∣∣w_j^ab∣∣_1 / (same denominator) otherwise | | 37 |
| (155) | uncommitted J | p(c_k^b∣c_J^a) = 1 if k = K; 0 otherwise | so h_J = 0 | 37 |
| (156) | offline conditional probability | p(c_k^b∣c_j^a) = v_jk^ab / ∣∣v_j^ab∣∣_1 | V^ab offline co-occurrence | 37 |
| (157) | offline prior | p(c_j^a) = ∣∣v_j^ab∣∣_1 / Σ_{i=1}^{N_a} ∣∣v_i^ab∣∣_1 | | 37 |
| (158) | baseline vigilance after removing category M | ρ̄_a = ∣∣w_M^a∣∣_1 / ∣∣x^a∣∣_1 + ε | ε small constant, value not given | 37 |
| (159) | safe-µARTMAP distance criterion | M_J^Δw = (∣∣w_J^a∣∣_1 − ∣∣w_J^a ∧ x^a∣∣_1) / ∣∣x^a∣∣_1; learning only if M_J^Δw ≤ δ | δ ∈ (0, 1−ρ) | 38 |
| (160) | default ARTMAP 1 choice-by-difference | T_j = ∣∣x ∧ w_j^a∣∣_1 + (1 − α)(d − ∣∣w_j^a∣∣_1), α ∈ (0,1) | d input dim. | 38 |
| (161) | default ARTMAP 1 IG CAM, Λ' nonempty | y_j = 1/∣Λ'∣ for j ∈ Λ'; 0 otherwise | Λ' = {λ : T_λ = d} | 38 |
| (162) | default ARTMAP 1 IG CAM power rule | y_j = [(1/(d − T_j))^p] / Σ_{λ∈Λ} [1/(d − T_λ)]^p for j ∈ Λ; 0 otherwise | p power | 38 |
| (163) | boosted error of category j | ε_j = p_j e_j = (∣∣w_j^ab∣∣_1 − max_k w_jk^ab) / Σ_{m=1}^{N_a} Σ_{n=1}^{N_b} w_mn^ab | | 39 |
| (164) | selection probability | p_j = ∣∣w_j^ab∣∣_1 / Σ_m Σ_n w_mn^ab | | 39 |
| (165) | error of category j | e_j = 1 − max_k w_jk^ab / ∣∣w_j^ab∣∣_1 | c* true class | 39 |
| (166) | total error | ε_T = Σ_j ε_j = Σ_j [∣∣w_j^ab∣∣_1 − max_k w_jk^ab] / Σ_m Σ_n w_mn^ab | | 39 |
| (167) | vigilance increment | ρ_λ(new) = ρ_λ(old) + δ for λ ∈ Λ, Λ = {λ : ε_λ > ε_max} | δ user-defined | 39 |
| (168) | boosted prediction | K = argmax_k w_Jk^ab | J resonant ART_a node | 39 |
| (169) | boosted ARTMAP map-field match, second version | M_J^ab = (1 − e'_J) ∣∣y^(F2b) ∧ w'_J^ab∣∣_1 / ∣∣y^(F2b)∣∣_1; resonance if M_J > (1 − ε) ρ_ab | ε ∈ [0,1] error tolerance | 40 |
| (170) | temporary weights if J learns | w'_Jl^ab = 1 if l = argmax_k w_Jk^ab; ceil(0 + ε) otherwise | ceil ceiling function | 40 |
| (171) | temporary mismatch | e'_J = 1 − max_k w''_Jk^ab / ∣∣w''_J^ab∣∣_1 | | 40 |
| (172) | temporary weights with K | w''_Jl^ab = w_Jl^ab + 1 if l = K; w_Jl^ab otherwise | | 40 |
| (173) | FAMR stochastic map-field update | w_jk^ab(new) = w_jk^ab(old) if j ≠ J; (1 − A_t) w_jk^ab(old) + A_t if j = J, k = K; (1 − A_t) w_jk^ab(old) if j = J, k ≠ K | A_t learning fraction | 40 |
| (174) | learning fraction | A_t = q_t / Q_J(new) | q_t relevance | 40 |
| (175) | accumulated relevance | Q_J(new) = Q_J(old) + q_t | | 40 |
| (176) | new ART_b category initialisation | w_jk^ab(new) = q_0 / (N_b(new) Q_j) for k = K; w_jk^ab(old) − w_jK^ab(new) / (N_b(new) − 1) for k ≠ K | q_0 ≥ 0 initial relevance, N_b(new) = N_b(old) + 1 | 41 |
| (177) | FAMR map-field vigilance | M_J^ab = N_b w_JK^ab; resonance if M_J^ab ≥ ρ_ab | | 41 |
| (178) | BAM joint probability | p̂(c_k^b, c_j^a) = n_kj / (Σ_{i=1}^{N_b} Σ_{l=1}^{N_a} n_il) | n_kj sample counts | 41 |
| (179) | BAM conditional match | M_J^ab = p̂(c_k^b∣c_J^a) = n_k,J / Σ_{i=1}^{N_b} n_i,J; must be ≥ ρ_ab | | 41 |
| (180) | BAM vigilance on mismatch | ρ_a = M_J^a − δ, 0 ≤ δ ≪ M_J^a | M_J^a from Eq. 59 (not on these pages) | 41 |
| (181) | BAM count update | n_KJ(new) = n_KJ(old) + 1 | | 41 |
| (182) | BAM prediction | K = argmax_k p̂(c_k^b∣x^a) | | 41 |
| (183) | BAM posterior | p̂(c_k^b∣x^a) = Σ_j p̂(c_k^b∣c_j^a) p̂(x^a∣c_j^a) p̂(c_j^a) / Σ_i Σ_l p̂(c_i^b∣c_l^a) p̂(x^a∣c_l^a) p̂(c_l^a) | | 41 |
| (184) | BAM prior on ART_a category | p̂(c_j^a) = Σ_k n_kj / Σ_l Σ_k n_kl | | 42 |
| (185) | BAM conditional on ART_a category | p̂(c_k^b∣c_j^a) = n_kj / Σ_i n_ij | | 42 |
| (186) | GART likelihood | p̂(x^a∣θ_j^a) ∝ exp[−½ λ(δ_j^a(x^a))] | | 42 |
| (187) | ε-insensitive loss | λ(δ_j^a) = 0 if δ_j^a ≤ ε_a; δ_j^a − ε_a otherwise | ε_a ≥ 0 | 42 |
| (188) | scaled L1 distance to a category | δ_j^a(x^a) = Σ_{i=1}^{d} ∣(μ_ji^a − x_i^a)/σ_ji^a∣ | μ centroid, σ sd | 42 |
| (189) | GART match, ART_a | M_J^a = p̂(x^a∣c_j^a) | | 42 |
| (190) | GART match, ART_b | M_J^b = p̂(x^b∣c_j^b); resonance if M_J^m ≥ ρ_m, ρ_m ∈ [0,1] | | 42 |
| (191) | count update | n_J^a(new) = n_J^a(old) + 1 | | 42 |
| (192) | centroid update | μ_J^a(new) = [1 − 1/n_J^a(new)] μ_J^a(old) + (1/n_J^a(new)) x^a | | 42 |
| (193) | sd update (Laplacian) | σ_J^a(new) = [1 − 1/n_J^a(new)] σ_J^a(old) + (1/n_J^a(new)) ∣μ_J^a(new) − x^a∣ | | 42 |
| (194) | GART prediction | f(x^a) = Σ_j [p̂(c_j^a∣x^a) μ_j^b / σ_j^b] / Σ_j [p̂(c_j^a∣x^a) / σ_j^b] | f(x^a) ∈ R^1 | 43 |
| (195) | EGART Laplacian likelihood | p̂(x^a∣c_j^a) = (1/(2^d Π_i σ_ji^a)) exp[−Σ_i (1/σ_ij^a) ∣μ_ij^a − x_i^a∣] | | 43 |
| (196) | EGART match, ART_a | M_J^a = p̂(x^a∣c_j^a) = exp[−Σ_i (1/σ_ij^a) ∣μ_ij^a − x_i^a∣] | | 43 |
| (197) | EGART match, ART_b as printed | M_J^b = p̂(x^a∣c_j^a) = exp[−Σ_i (1/σ_ij^a) ∣μ_ij^a − x_i^a∣] | printed right side uses ART_a terms; see Uncertain | 43 |
| (198) | IGART multivariate prediction | f_l(x^a) = Σ_j [p̂(c_j^a∣x^a) μ_jl^b/σ_jl^b] / Σ_j [p̂(c_j^a∣x^a)/σ_jl^b], l = 1..L | | 43 |
| (199) | SSARTMAP partial complement coding | x_i = x_i for i = 1..d̄; 1 − x_i for i = d+1..d+d̄; 1 otherwise | ∣∣x∣∣_1 = 2d − d̄ | 43 |
| (200) | SSARTMAP choice-by-difference with undercommitment | T_j = [(2d − ∣∣x∣∣_1) − (∣∣w_j∣∣_1 − ∣∣x ∧ w_j^a∣∣_1)] / (1 − γφ_j) − α(d − ∣∣w_j∣∣_1) | γ ∈ (0, 1−α) | 44 |
| (201) | degree of undercommitment | φ_j = (1/d) Σ_i [u_j,i − v_j,i]^+ = (1/d) Σ_i [w_j,i − (1 − w_j,d+i)]^+ | φ_j ∈ [0,1] | 44 |
| (202) | SSARTMAP phase-1 learning | w_J(new) = w_J(old) − β_1 [w_J(old) − x]^+ | β_1 ∈ (0,1] | 44 |
| (203) | SSARTMAP phase-2 distributed instar law | w_j(new) = w_j(old) − β_2 [y_j 1 − (1 − w_j(old)) − x]^+ | β_2 ∈ [0,1], j ∈ Λ | 44 |
| (204) | biased match | M_J = ∣∣ỹ^(F1)∣∣_1 / ∣∣x̃∣∣_1 | | 44 |
| (205) | biased complement-coded input | x̃ = [x − e]^+ | e bias vector | 44 |
| (206) | biased F1 activity | ỹ^(F1) = [y^(F1) − e]^+ | | 44 |
| (207) | bias vector update (three cases) | e_i(new) = e_i(old) if λ{[y_i^(F1) − e_i(old)]^+ − ∣∣y^(F1)∣∣_1/(2d)} ≤ 0; e_i(old) if e_i(old) ≥ λ{[y_i^(F1) − e_i(old)]^+ − ∣∣y^(F1)∣∣_1/(2d)} > 0; (y_i^(F1) − ∣∣y^(F1)∣∣_1/(2d)) / (1 + λ^(−1)) if y_i^(F1) > e_i(old) and λ{y_i^(F1) − e_i(old) − ∣∣y^(F1)∣∣_1/(2d)} > e_i(old) | λ ≥ 0 bias strength | 45 |
| (208) | PROBART map-field activity | y^(F^ab) = w_J^ab + y^(F2b) if both ARTs active; w_J^ab if only ART_a; y^(F2b) if only ART_b; 0 otherwise | | 45 |
| (209) | PROBART learning | w_J^ab(new) = w_J^ab(old) + y^(F^ab) | W^ab initialised to 0 | 46 |
| (210) | PROBART prediction | f̂_l(x^a) = (1/∣∣w_J^ab∣∣_1) Σ_k w_Jk^ab w_kl^b = Σ_k p_Jk w_kl^b, p_Jk = w_Jk^ab/∣∣w_J^ab∣∣_1 | l = 1..d_b | 46 |
| (211) | modified PROBART distributed prediction | f̂'_l(x^a) = Σ_{m∈S} M_m γ_m f̂_m,l(x^a) / Σ_{m∈S} M_m γ_m | S set of resonant ART_a nodes, γ_m win frequency | 46 |
| (212) | FasArt activation as fuzzy product | T_j = Π_{i=1}^{d} T_j,i | | 46 |
| (213) | triangular fuzzy membership | T_j,i = [(γ(x_i − w_j,i) + 1)/(γ(c_j,i − w_j,i) + 1)]^+ if x_i ≤ c_j,i; [(γ(1 − x_i − w_j,d+i) + 1)/(γ(1 − c_j,i − w_j,d+i) + 1)]^+ if x_i > c_j,i | γ fuzzification rate | 46 |
| (214) | centroid update | c_J(new) = (1 − β_c) c_J(old) + β_c x | β_c ∈ (0,1] | 47 |
| (215) | FasArt defuzzified prediction | f̂_m(x^a) = Σ_k Σ_j c_k,m^b w_j,k^ab T_j^a / Σ_k Σ_j w_j,k^ab T_j^a | | 47 |
| (216) | FasBack gradient step | p(new) = p(old) − η ∂E/∂p(old) | p ∈ {c_j^a, c_k^b, w_ij^ab}, η learning rate | 47 |
| (217) | squared error | E = ½ ∣∣f̂(x^a) − d∣∣_2^2 | d desired response | 47 |
| (218) | BAR prediction | f̂(x^a) = Σ_{k=1}^{N_b} p̂(c_k^b∣x^a) μ_k^b | | 48 |
| (219) | R-FALCON action-layer activity | y^(F1a) = x^a ∧ w_J^a = w_J^a | | 48 |
| (220) | R-FALCON action selection | I = argmax_{1≤i≤m} y_i^(F1a) | | 48 |
| (221) | TD-FALCON reward-layer activity | y^(F1r) = x^r ∧ w_J^r = w_J^r | | 49 |
| (222) | Q-value | Q(s,a) = y_1^(F1r) / Σ_{i=1}^{m} y_i^(F1r) | | 50 |
| (223) | Q update | Q(s,a) = Q(s,a) + ΔQ(s,a) | | 50 |
| (224) | Q increment | ΔQ(s,a) = α e_TD | α learning rate | 50 |
| (225) | Q-learning TD error | e_TD = r + γ max_a' Q(s',a') − Q(s,a) | γ ∈ [0,1] discount | 50 |
| (226) | SARSA TD error | e_TD = r + γ Q(s',a') − Q(s,a) | | 50 |
| (227) | self-scaling Q update | ΔQ(s,a) = α e_TD (1 − Q(s,a)) | Q ∈ [0,1] | 50 |
| (228) | unified ART action | I = argmax_{1≤i≤m} (a_i) | | 50 |
| (229) | unified ART action values | a = y^(F2)^T V = [a_1 ... a_m] | V controller matrix | 50 |
| (230) | supervised controller update | v_J,i = v_max if i = I; 0 otherwise | v_max max allowable value | 51 |
| (231) | reinforcement controller update | v_J,I = v_J,I + α r | | 51 |
| (232) | extended unified ART action | I = argmax_{1≤i≤m} (u_J,i) | u_J row of U | 51 |
| (233) | actor update | u_J,I = min(u_J,I + α r, u_max) | u_max upper bound | 51 |

## Parameters

Constants given a value or a range on these pages. No table of parameter values is printed on these pages; Table 6 is a model summary.

| Symbol | Value or range | Units | Page | Used in |
|---|---|---|---|---|
| α (choice) | (0,1) | none | 35, 38, 44 | Eqs. 143, 160, 200: choice term |
| p (power) | (0,∞) | none | 35, 38 | Eqs. 145, 162: IG CAM power |
| τ^bu, τ^td (uncommitted) | 0 | none | 35 | Eq. 143 text: uncommitted node values |
| c_j (uncommitted) | 0 | count | 35 | Eq. 146 text |
| ε_a | ≥ 0 | none | 42 | Eq. 187: ε-insensitive loss |
| δ (safe-µARTMAP) | (0, 1 − ρ); δ = 1 removes the constraint | none | 38 | Eq. 159 |
| δ (boosted increment) | user-defined | none | 39 | Eq. 167 |
| δ (BAM margin) | 0 ≤ δ ≪ M_J^a | none | 41 | Eq. 180 |
| h_max | user-defined; 0 gives single-class mapping | bits | 37 | Eq. 152 and text |
| H_max | user-defined | bits | 37 | Eq. 150 text, offline phase |
| ε (in Eq. 158) | small constant, value not given | none | 37 | Eq. 158 |
| ε (boosted tolerance) | [0,1] | none | 40 | Eq. 169 |
| ε_max | user-defined desired error | none | 39 | Eq. 167 text |
| q_t (relevance) | (0,∞) | none | 40 | Eq. 174 |
| q_0 (initial relevance) | ≥ 0 | none | 41 | Eq. 176 |
| ρ_ab | not given | none | 41 | Eq. 179 threshold |
| γ (undercommitment) | (0, 1 − α) | none | 44 | Eq. 200 |
| β_1 | (0,1] | none | 44 | Eq. 202 |
| β_2 | [0,1] | none | 44 | Eq. 203 |
| λ (bias strength) | ≥ 0; λ = 0 gives fuzzy ARTMAP | none | 45 | Eq. 207 |
| σ_init, γ_a | user-defined | none | 43 | Text: GART initial sd |
| γ (fuzzification) | not given | none | 46 | Eq. 213 |
| β_c | (0,1] | none | 47 | Eq. 214 |
| η (learning rate) | not given | none | 47 | Eq. 216 |
| ρ_m | [0,1] | none | 42 | Eq. 190 |
| W^ab initial | 0 (PROBART) | none | 46 | Eq. 209 text |
| w_jk^ab initial | 1/N_b (FAMR) | none | 41 | Eq. 176 text |
| w_J^ab (uncommitted, boosted) | 1 vector; e'_J = 0 | none | 40 | Eq. 169 text |
| α (learning rate) | not given | none | 50, 51 | Eqs. 224, 231, 233 |
| γ (discount) | [0,1] | none | 49 | Eqs. 225, 226 |
| v_max | user-defined maximum | none | 50 | Eq. 230 |
| u_max | user-defined upper bound | none | 51 | Eq. 233 |
| ρ_RL | ≥ 0 | none | 51 | Text: RL vigilance |
| d̄ (specified features, SSARTMAP) | 1 to d, with d̄ ≤ d | count | 43, 44 | Eq. 199; ‖x‖_1 = 2d − d̄ |

## Figures and tables

- Table 6, p. 49: summary of supervised ART models' key characteristics. It lists 23 classification rows and 7 regression rows with training, inference, mapping and reference. It is a table of models, not data. This is the only table on these pages, and there are no figures.

## Simulations

None on pp. 35 to 51. The segment reports no experiments. Section 3.2 cites comparative studies (Sasu and Andonie, 2012) that are not reported here.

## Claims, predictions, limits

Stated by the authors in these pages:

- Distributed ARTMAP reduces category proliferation and gives fast stable learning, and as p grows it approaches WTA (p. 35).
- µARTMAP controls conditional entropy to reduce category proliferation and generalisation loss; it reduces to PROBART or fuzzy ARTMAP at the stated parameter limits (pp. 36 to 38). Safe-µARTMAP limits large categories (p. 38).
- Boosted ARTMAP (first version) cannot handle populated exceptions without match tracking (p. 39). The second version adds match tracking (p. 40). Boosted ARTMAP is empirical risk minimisation; some variants do structural risk minimisation (p. 40).
- PROBART requires large ART_a vigilance, which generates many categories (p. 46). Modified PROBART addresses its WTA prediction (p. 46).
- TD-FALCON trades faster learning for a larger network; its Q-values in [0,1] limit the problems it can solve (p. 50).
- R-FALCON suffers category proliferation, needs pruning, and handles only immediate rewards (p. 49).
- Fuzzy ARTMAP and FasArt are universal function approximators (pp. 45, 47). BAR is a universal function approximator (p. 48).

No predictions beyond these. The text states no quantitative results on these pages.

## Relations

Built on or extended: ARTMAP-IC (Carpenter and Markuzon, 1998) and default ARTMAP (Carpenter, 2003) for dARTMAP (p. 35); fuzzy ARTMAP (3.1.2) for HAM, EAM, µARTMAP, boosted ARTMAP, FAMR, biased ARTMAP, FasArt; PROBART (Marriott and Harrison, 1995) for boosted ARTMAP (p. 39) and µARTMAP (p. 37); Gaussian ART (Williamson, 1996) and GRNN (Specht, 1991) for GART (p. 42); Bayesian ART (2.1.10) for BAM (p. 41); fuzzy topoART (2.2.2) for TopoART-C and TopoART-R (pp. 45, 47); fusion ART (2.4.1) for R-FALCON and TD-FALCON (pp. 48, 49); Q-learning (Watkins and Dayan, 1992) and SARSA (Rummery and Niranjan, 1994) for TD-FALCON (p. 49); Sutton and Barto (2018) for temporal difference methods (p. 49); Boosting (Schapire, 1990) for boosted ARTMAP (p. 39).

Contrasted: WTA versus distributed coding (throughout; Table 6). Default ARTMAP 1 is described as continuous-valued prediction in contrast with binary and fuzzy ARTMAP (p. 38). Modified PROBART replaces PROBART's WTA prediction (p. 46). Distributed ARTMAP is described as more compact than the models it generalises (p. 35).

Unified ART and extended unified ART are described as mixed-modality (supervised, unsupervised, reinforcement) models that share weights between modalities (p. 50 to 51).

## Forward and backward references

Backward (defined earlier, in the section named):

- Eqs. 23, 26 to 28, 31: distributed ART (2.1.5; full_text line 375 onward).
- Eqs. 16, 18, 19, 22: fuzzy ART (2.1.3) and its activation and learning laws.
- Eq. 134 and Eq. 140: ARTMAP-IC class vector and instance counting (3.1.10; full_text, same section range).
- Eqs. 100, 101: class prediction from the map field (3.1.1).
- Eq. 33 and Eq. 35: Bayes posterior and prior for Gaussian ART (2.1.6) and Bayesian ART (2.1.10).
- Eq. 59: cited for M_J^a in Eq. 180. Not located on these pages; I did not find it in full_text.
- Eq. 20 and Eq. 70: topoART activation and enclosure (2.2.2).
- Eq. 82: fusion ART choice (2.4.1).
- Sec. 3.1.2 fuzzy ARTMAP, MT- match tracking (3.1.10).

Forward (later parts depend on these pages): Table 6 and Sec. 3.3 summarise these models for the rest of the survey. Sec. 4 depends on the fusion ART and fuzzy ART bases given in 2.4.1 and 2.1.3 for its action and Q computations. The unified ART supervised learning rule continues on p. 52, outside this segment.

## Uncertain

- Eq. 197 is labelled M_J^b but its right side is the ART_a expression p̂(x^a|c_j^a) of Eq. 196, as printed. I transcribed it as printed and did not correct it.
- Eq. 170 uses a ceiling function, printed as ⌈0 + ε⌉; the image is the source.
- The symbol δ is used with three different meanings (Eqs. 159, 167, 180). Each is noted in the parameter table.
- The symbol γ is used for the undercommitment factor (Eq. 200), the fuzzification rate (Eq. 213), and the discount factor (Eq. 225). Each is noted in the parameter table.
- Eq. 59 is cited in Eq. 180 and not found in the full text.
- Eq. 158 has an unvalued ε; its value is not printed here.
- The text layer for Eq. 207 is garbled; the three-case form was read from the image only.

## Page log

page_view: PDF p. 35 — Sec. 3.1.11 Distributed ARTMAP text; Eqs. 143 to 146 and two parameter definitions.
page_view: PDF p. 36 — Eqs. 147 to 150; Sec. 3.1.12 HAM and 3.1.13 EAM; start of 3.1.14 µARTMAP.
page_view: PDF p. 37 — Eqs. 151 to 158; µARTMAP training and offline phase.
page_view: PDF p. 38 — Eq. 159 safe-µARTMAP; Sec. 3.1.15 default ARTMAP 1; Eqs. 160 to 162.
page_view: PDF p. 39 — Default ARTMAP 2 text; Sec. 3.1.16 boosted ARTMAP; Eqs. 163 to 168.
page_view: PDF p. 40 — Boosted ARTMAP second version; Eqs. 169 to 172; Sec. 3.1.17 FAMR; Eqs. 173 to 175.
page_view: PDF p. 41 — Eqs. 176 to 183; Sec. 3.1.18 Bayesian ARTMAP.
page_view: PDF p. 42 — Eqs. 184 to 193; Sec. 3.1.19 GART training.
page_view: PDF p. 43 — Eqs. 194 to 199; EGART and IGART; Sec. 3.1.20 SSARTMAP start.
page_view: PDF p. 44 — Eqs. 200 to 206; SSARTMAP; Sec. 3.1.21 biased ARTMAP start.
page_view: PDF p. 45 — Eq. 207 bias update; Eq. 208 PROBART map field; Sec. 3.1.22 TopoART-C; Sec. 3.2 start.
page_view: PDF p. 46 — Eqs. 209 to 213; PROBART and modified PROBART; Sec. 3.2.2 FasArt start.
page_view: PDF p. 47 — Eqs. 214 to 217; FasArt and FasBack; Sec. 3.2.3 FAMR regression; 3.2.4 GART; 3.2.5 TopoART-R start.
page_view: PDF p. 48 — Eq. 218 BAR; Sec. 3.2.6; Sec. 3.3 summary; Sec. 4; Sec. 4.1 R-FALCON; Eqs. 219 and 220.
page_view: PDF p. 49 — Table 6 supervised ART summary; Sec. 4.2 TD-FALCON start; Eq. 221.
page_view: PDF p. 50 — Eqs. 222 to 229; TD-FALCON; Sec. 4.3 unified ART.
page_view: PDF p. 51 — Eqs. 230 to 233; unified ART and extended unified ART; text continues on p. 52.

## Segment check

Counted: 91 numbered displays on pp. 35 to 51 (Eqs. 143 to 233). All 91 had rows; none added. 25 printed section headings (3.1.11 to 4.4); all listed. One printed table (Table 6, p. 49: 23 classification rows, 7 regression rows); the note's count is right. No printed parameter table and no figures on these pages. No simulations.

Added: parameter row d̄ (SSARTMAP specified-feature count, text p. 44: d̄ ≤ d; Eq. 199, p. 43).

Corrected (old to new):
- Eqs. 222 to 227: page 49 to 50 (printed on p. 50).
- Eq. 230: page 50 to 51 (printed on p. 51).
- R-FALCON prediction inputs: [r, 1 − r] to [1, 0] (text: x_r = [1, 0] for prediction; [r, 1 − r] is the feedback model).
- Coding modes: "default for most models" removed; replaced with Table 6 counts (WTA training for all 23 classification and all 7 regression models; WTA/D training for distributed ARTMAP, Default ARTMAP 2 and self-supervised ARTMAP).
- Relations: BAM removed from the fuzzy ARTMAP list (text: BAM is built on Bayesian ART, p. 41); duplicate FAMR removed.
- Heading 3.2.3: "(regression)" removed to match the printed heading.

Checked against page images: Eqs. 162, 176, 194, 195, 197, 198, 199, 200, 201, 202, 203, 207, 222, 230, 232, 233 (every term, sign, index and summation range). Parameter values: α ∈ (0,1), γ ∈ (0, 1 − α), β1 ∈ (0,1], β2 ∈ [0,1] (p. 44), λ ≥ 0 (p. 45). Table 6 rows: µ-ARTMAP (WTA/WTA, many-to-many), Generalized ART (D, one-to-one), Bayesian ARTMAP regression (D, many-to-many). Pages viewed as images: 38, 41, 43, 44, 45, 49, 50, 51. The other pages were read from the text layer, which was clear for every numbered display.
