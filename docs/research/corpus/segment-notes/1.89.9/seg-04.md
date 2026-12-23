# Segment 4 of 5: PDF pp. 58-76, "Hopfield Networks is All You Need" (tumbler 1.89.9)

## Scope

PDF pages 58 to 76 (printed pages 58 to 76). This is the back half of the appendix: A.1.7.2 to A.5.1.5. No bibliography appears in these pages. Page 76 carries only Figure A.4 and its printed page number.

Printed headings on these pages:
- A.1.7.2 Learning an Association Matrix, Only One Set is Mapped in an Associative Space (p. 58)
- A.1.7.3 Learning Two Association Mappings, Both Sets are Mapped in an Associative Space (p. 59)
- A.1.8 Infinite Many Patterns and Forgetting Patterns (p. 60); A.1.8.1 Infinite Many Patterns (p. 60); A.1.8.2 Forgetting Patterns (p. 61)
- A.1.9 Number of Spurious States (p. 61)
- A.2 Properties of Softmax, Log-Sum-Exponential, Legendre Transform, Lambert W Function (p. 62)
- A.3 Modern Hopfield Networks: Binary States (Krotov and Hopfield) (p. 70); A.3.1 Modern Hopfield Networks: Introduction (p. 70); A.3.1.1 Additional Memory and Attention for Neural Networks (p. 70); A.3.1.2 Modern Hopfield networks: Overview (p. 71); A.3.2 Energy and Update Rule for Binary Modern Hopfield Networks (p. 71)
- A.4 Hopfield Update Rule is Attention of the Transformer (p. 73)
- A.5 Experiments (p. 73); A.5.1 Experiment 1: Attention in Transformers described by Hopfield dynamics (p. 73); A.5.1.1 Analysis of operating modes of the heads of a pre-trained BERT model (p. 73); A.5.1.2 Experimental Setup (p. 73); A.5.1.3 Hopfield Operating Classes of Transformer and BERT Models (p. 75); A.5.1.4 Learning Dynamics of Transformer and BERT Models (p. 75); A.5.1.5 Attention Heads Replaced by Gaussian Averaging Layers (p. 75)

Lemmas A18 to A32 sit on pp. 62 to 70. Theorem A10 (p. 72) is cited to Demircigil et al. (2017), whose proof is not in this document.

The pages continue the analysis of the modern Hopfield energy. They derive the gradients of the update rule with respect to the association matrices W, W_Q and W_K (A.1.7), extend the energy to infinitely many and forgetting patterns (A.1.8), and count spurious states (A.1.9). A.2 collects the softmax, log-sum-exp, Legendre transform and Lambert W facts used elsewhere. A.3 reviews binary modern Hopfield networks: storage capacity and the Krotov and Hopfield and Demircigil et al. energy functions, ending with the sign update rule in Eq. (546). A.4 identifies the update rule with transformer attention, Eq. (548). A.5 analyses the operating classes of attention heads in a pre-trained BERT-base-cased model (Fig. A.3) and in a BERT-small model trained from scratch (Fig. A.4). It also proposes Gaussian averaging heads in place of softmax attention in lower layers (A.5.1.5). No results are reported for the Gaussian heads on these pages.

## Content by section

**A.1.7.2 (p. 58).** Treats the case where only one of R or Y is mapped into the other set's space. Three cases (a) to (c) share one update rule. Case (a) is worked: xs = W ys, ξn = rn. Single-update simplified rule drops W_V (Eq. 413). Derivatives with respect to W are derived through Eqs. (414) to (420). The result is a term a pᵀYᵀ plus W J(ξᵀa), where J is the Jacobian of the update rule defined in the main text as Eq. (59).

**A.1.7.3 (p. 59).** Both R and Y are mapped to an associative space of dimension d_k by W_Q and W_K. The update rule is W_K Y softmax(β Yᵀ W_Kᵀ W_Q r) (Eq. 423), simplified to Eq. (424). Derivatives with respect to W_Q (Eqs. 425 to 430) and W_K (Eqs. 431 to 437) follow the same pattern.

**A.1.8.1 (p. 60).** Auto-regressive use with infinitely many stored patterns under causal masking. The energy at time t is E_t (Eq. 440 to 441). A padding of −α ξ_t entries with α → ∞ (Eqs. 444 to 448) is the device for causal masking.

**A.1.8.2 (p. 61).** Forgetting. A negative term −γ(t−i) is added inside the log-sum-exp, growing with the age of each pattern (Eqs. 451 to 452). The update rule is unchanged in form (Eqs. 453 to 454).

**A.1.9 (p. 61 to 62).** Spurious states. The energy E for N patterns is written (Eqs. 455 to 456) and rewritten as a Gaussian mixture with weights λ(x_i, β) = exp(½ β x_iᵀx_i) and covariance β⁻¹I (Eqs. 457 to 458). The authors state that Carreira-Perpiñán and Williams (2003) show this mixture can have more than N modes (p. 62). No count is derived here.

**A.2 (pp. 62 to 70).** Definitions and lemmas, each cited to a source printed in the text:
- Definition A1 and A2: softmax and log-sum-exp (Eqs. 459 to 461), with base-a form (Eqs. 462 to 463). Eq. (463) is written with a base-a logarithm.
- Lemma A18 (softmax is the gradient of lse, Eq. 464). Lemma A19 (lse as a maximum over the simplex, Eqs. 465 to 467; proof cites Gao and Pavel 2017, Eqs. 8 and 11). Lemma A20 (softmax Jacobian, Eqs. 468 to 469). Lemma A21 (zero eigenvalue with eigenvector 1, Eq. 470). Lemma A22 (positive semi-definite, Eq. 471, Cauchy-Schwarz). Lemma A23 (monotone, Eqs. 472 to 475). Lemma A24 (norm bounds, Eqs. 476 to 487, with a case for p_max ≥ 1 − ε). Lemma A25 (Lipschitz, Eqs. 488 to 492). Lemma A26 (cocoercivity, Eq. 493, via Baillon-Haddad, cited to Gao and Pavel 2017 Theorem 1).
- Definitions A3 to A5 (convex conjugate, Legendre transform, epi-sum; Eqs. 494 to 497, cited to Bauschke and Combettes 2017 and Boyd and Vandenberghe 2009). Lemma A27 (conjugate rules, Eqs. 498 to 502, proofs given). Lemma A28 (Legendre transform of lse is negative entropy on the simplex and vice versa, Eqs. 503 to 506). Lemma A29 (Legendre transform of lse(β, Xᵀξ), Eqs. 507 to 514, with the domain X*).
- Definition A6 and Lemma A30 (Lambert W identities, Eqs. 515 to 529, citing Olver et al. 2010 (4.13)). Lemma A31 (special values, Eqs. 530 to 539). Lemma A32 (mean value theorem for vector functions, Eqs. 540 to 542).

**A.3 (pp. 70 to 72).** Background and the binary model.
- A.3.1.1 (pp. 70 to 71) reviews memory-augmented networks: NTM (Graves et al. 2014), memory networks (Weston et al. 2014), end-to-end memory networks (Sukhbaatar et al. 2015a;b), linear memory networks (Carta et al. 2020), associative RNN memories (Ba et al. 2016a;b; Zhang and Zhou 2017), LSTM with holographic reduced representations (Danihelka et al. 2016), transformer (Vaswani et al. 2017a;b), MEMO (Banino et al. 2020), BERT (Devlin et al. 2018; 2019).
- A.3.1.2 (p. 71) states storage capacities as printed. Classical Hopfield: C d / ln d with C < 1/2 (fixed stable pattern) or C < 1/4 (all patterns stable), citing McEliece et al. 1987. About 0.138 d with small errors (Crisanti et al. 1986; Hertz et al. 1991; Torres et al. 2002). Up to d if the learning rule is not Hebbian (Abu-Mostafa and StJacques 1985). C d ln d with non-zero diagonal (Folli et al. 2017). Spurious states exponential in d (Tanaka and Edwards 1980; Bruck and Roychowdhury 1990; Wainrib and Touboul 2013). Interaction function F(x) = x^n gives α_n d^{n−1} (Krotov and Hopfield 2016, 2018; Demircigil et al. 2017), and α_n d^{n−1}/(c_n ln d) for c_n > 2(2n−3)!! (Demircigil et al. 2017). F(x) = exp(x) gives 2^{d/2} patterns with vanishing radius of attraction. Barra et al. 2018 reduces spurious-state stability through a relativistic Hopfield Hamiltonian.
- A.3.2 (pp. 71 to 72) binary modern Hopfield: energy E = −Σ F(ξᵀx_i) (Eq. 544), Krotov and Hopfield asynchronous update T_j (Eq. 545). Theorem A10 (Demircigil et al. 2017, F(x) = e^x): for fixed 0 < α < ln(2)/2, N = exp(αd) + 1 random ±1 patterns: for a query at Hamming distance ϱd from a stored pattern, one update recovers each stored pattern with high probability, provided α < I(1 − 2ϱ)/2, where I(a) = ½((1+a)ln(1+a) + (1−a)ln(1−a)) and ϱ ∈ [0, 1/2) is the Hamming radius as a fraction of d. Setting ϱ = 0 gives the fixed-point case, with α → I(1)/2 = ln(2)/2 (p. 72). The proof is not in this document. The text then rewrites T_j via the lse with β = 1 and a mean value point v ∈ [−1, 1] to reach sgn[X p(ξ_j = v)]_j (Eqs. 546 to 547). Eq. (546) is printed as a multi-line block.

**A.4 (p. 73).** The update rule with stored patterns Y and queries R, mapped by W_K and W_Q to dimension d_k, is the transformer attention softmax(1/√d_k Q Kᵀ) V (Eq. 548). Figure A.2 is a schematic of the chain Hopfield energy, new energy, update rule, transformer.

**A.5.1.1 (p. 73).** Pre-trained bert-base-cased (Hugging Face, Wolf et al. 2019) analysed per head. Each head is placed in one of four operating classes by the minimal number k of patterns that sum the softmax to 0.90 (Fig. A.3). Class I (very large metastable state or global fixed point, red) is predominant in layer 1. Class II (large metastable state, orange) is prominent in layers 3 to 5. Class III (medium metastable state, green) is frequent in higher layers. Class IV (small metastable state, blue) is abundant in layers 6 to 8. Median k values per head are printed in each panel. The text calls class I heads candidates for replacement by averaging.

**A.5.1.2 (pp. 73 to 75).** BERT-small setting from ELECTRA (Clark et al. 2020): 12 layers, 4 heads, sequence length 128 (from 512), batch size 128 (from 256), hidden size 256 (from 768), embedding size 128 (from 768). Training for 1.45 million updates takes about four days on one NVIDIA V100. Data are an uncased snapshot of BookCorpus plus English Wikipedia (Devlin et al. 2019; Zhu et al. 2015), because the original BookCorpus is no longer public.

**A.5.1.3 (p. 75).** Final-model counts grouped into four classes (Fig. A.4, right). The thresholds are those of the main paper's Figure 2 divided by 4 for the shorter sequence. The text says class IV heads commit early.

**A.5.1.4 (p. 75).** Ridge plots of count distributions over the first 20,000 steps (Fig. A.5(a), not on these pages). Heads in middle layers often move to class IV around 9,000 to 10,000 steps, at about the time of the second large drop in loss. Frobenius norms of the softmax Jacobian per head show class IV heads keep nearly unchanged gradient flow for the rest of training (Fig. A.5(b), not on these pages).

**A.5.1.5 (p. 75).** Gaussian averaging heads. Softmax is replaced by a discrete Gaussian kernel with learned location μ_i and scale σ_i over N equally spaced supporting points s_j in [−1, 1]. Initialisation: μ uniform in [−1, 1]^N, σ uniform in [0.75, 1.25]^N, or μ_i = s_i (no difference observed). Parameter count 2N per head against the standard head's two projection matrices. The text gives no accuracy or perplexity results on these pages.

## Architecture and mechanisms

- Associative memory update rule ξ_new = X softmax(β Xᵀξ) with stored matrix X, query ξ, inverse temperature β (pp. 58 to 61, 69).
- Causal masking by a padding of −αξ_t entries with α → ∞ (p. 61).
- Forgetting by a negative term −γ(t−i) in the softmax (p. 61).
- Association matrix W, or factorised W_K and W_Q with dimension d_k, as the learned part of the update (pp. 58 to 60).
- Krotov and Hopfield asynchronous binary update with interaction F (p. 72).
- Gaussian averaging head as a replacement for softmax attention (p. 75).
- Transformer attention as the same update, with β = 1/√d_k and W_V (p. 73).

## Equations

Each numbered equation on these pages has a row. Forms are transcribed from the 200 dpi page images. "J" in Eqs. (418), (429), (435) and (437) is the Jacobian of the update rule, defined in the main text as Eq. (59), outside this segment.

| Label | What it defines | Equation as printed | Variables | PDF page |
|---|---|---|---|---|
| (410) | update rule | ξ_new = W Y p | W, Y, p, ξ_new | 58 |
| (411) | softmax weights | p = softmax(β Yᵀ Wᵀ ξ) | β, Y, W, ξ | 58 |
| (412) | full update, expanded | ξ_new = W Y p = W Y softmax(β Yᵀ Wᵀ ξ) | as above | 58 |
| (413) | simplified update, W_V absorbed | ξ_new = Y p = Y softmax(β Yᵀ Wᵀ ξ) | as above | 58 |
| (414) | chain rule for ∂(aᵀξ_new)/∂W | ∂(aᵀξ_new)/∂W = ∂ξ_new/∂W · ∂(aᵀξ_new)/∂ξ_new = ∂ξ_new/∂(Wᵀξ) · ∂(Wᵀξ)/∂W · ∂(aᵀξ_new)/∂ξ_new | a arbitrary vector | 58 |
| (415) | Jacobian of update w.r.t. Wᵀξ | ∂ξ_new/∂(Wᵀξ) = β Y (diag(p) − p pᵀ) Yᵀ | diag(p) − p pᵀ | 58 |
| (416) | gradient of linear term | ∂(aᵀξ_new)/∂ξ_new = a | a | 58 |
| (417) | tensor contraction | ∂(Wᵀξ)/∂W · a = ξᵀa I | I identity | 58 |
| (418) | derivative of simplified rule | ∂(aᵀξ_new)/∂W = β Y(diag(p) − ppᵀ)Yᵀ(ξᵀa) = J(ξᵀa) | J Jacobian of Eq. (59) | 58 |
| (419) | extra term from the full rule | a pᵀYᵀ | | 58 |
| (420) | derivative of full update | ∂(aᵀξ_new)/∂W = a pᵀYᵀ + β W Y(diag(p) − ppᵀ)Yᵀ(ξᵀa) = a pᵀYᵀ + W J(ξᵀa) | W | 58 |
| (421) | update, stored matrix X | ξ_new = X p | X = W_K Y | 59 |
| (422) | softmax weights | p = softmax(β Xᵀξ) | | 59 |
| (423) | update, both maps | ξ_new = W_K Y softmax(β Yᵀ W_Kᵀ W_Q r) | W_K, W_Q, r, Y | 59 |
| (424) | simplified update | ξ_new = Y softmax(β Yᵀ W_Kᵀ W_Q r) | as above | 59 |
| (425) | chain rule for ∂/∂W_Q | ∂(aᵀξ_new)/∂W_Q = ∂ξ_new/∂(W_Q r) · ∂(W_Q r)/∂W_Q · ∂(aᵀξ_new)/∂ξ_new | | 59 |
| (426) | Jacobian w.r.t. W_Q r | ∂ξ_new/∂(W_Q r) = β Y(diag(p) − ppᵀ)YᵀW_Kᵀ | | 59 |
| (427) | gradient of linear term | ∂(aᵀξ_new)/∂ξ_new = a | | 59 |
| (428) | contraction | ∂(W_Q r)/∂W_Q · a = rᵀa I | | 59 |
| (429) | derivative of simplified rule w.r.t. W_Q | ∂(aᵀξ_new)/∂W_Q = J W_Kᵀ(rᵀa) | | 59 |
| (430) | with factor W_K | ∂(aᵀξ_new)/∂W_Q = W_K J W_Kᵀ(rᵀa) (printed as β W_K Y(diag(p) − ppᵀ)YᵀW_Kᵀ(rᵀa)) | | 59 |
| (431) | chain rule for ∂/∂W_K | ∂(aᵀξ_new)/∂W_K = ∂ξ_new/∂(W_Kᵀ W_Q r) · ∂(W_Kᵀ W_Q r)/∂W_K · ∂(aᵀξ_new)/∂ξ_new | | 59 |
| (432) | Jacobian w.r.t. W_Kᵀ W_Q r | ∂ξ_new/∂(W_Kᵀ W_Q r) = β Y(diag(p) − ppᵀ)Yᵀ | | 60 |
| (433) | gradient of linear term | ∂(aᵀξ_new)/∂ξ_new = a | | 60 |
| (434) | contraction | ∂(W_Kᵀ W_Q r)/∂W_K · a = W_Qᵀ rᵀa I | | 60 |
| (435) | derivative of simplified rule w.r.t. W_K | ∂(aᵀξ_new)/∂W_K = J(W_Qᵀ rᵀa) | | 60 |
| (436) | extra term | a pᵀYᵀ | | 60 |
| (437) | derivative of full update w.r.t. W_K | ∂(aᵀξ_new)/∂W_K = a pᵀYᵀ + W_K J(W_Qᵀ rᵀa) | | 60 |
| (438) | infinite pattern matrix | X = (x_1, x_2, ...) | x_i stored patterns | 60 |
| (439) | pattern matrix at time t | X_t = (x_1, ..., x_t) | | 60 |
| (440) | energy at time t | E_t = −lse(β, X_tᵀξ_t) + ½ ξ_tᵀξ_t + β⁻¹ ln t + ½ M_t² | M_t = max_{i≤t} ‖x_i‖ | 60 |
| (441) | energy at time t, expanded | E_t = −β⁻¹ ln(Σ_{i=1}^t exp(β x_iᵀξ_t)) + ½ ξ_tᵀξ_t + β⁻¹ ln t + ½ M_t² | | 60 |
| (442) | update at time t | ξ_t^new = X_t p_t = X_t softmax(β X_tᵀξ_t) | | 60 |
| (443) | softmax weights at time t | p_t = softmax(β X_tᵀξ_t) | | 61 |
| (444) | padded pattern matrix, causal mask | X_t = (x_1, ..., x_t, −αξ_t, −αξ_t, ...) | α → ∞ | 61 |
| (445) | energy with padding | E_t = −lse(β, X_tᵀξ_t) + ½ ξ_tᵀξ_t + β⁻¹ ln t + ½ M_t² | | 61 |
| (446) | energy with padding, expanded | E_t = −β⁻¹ ln(Σ_{i=1}^t exp(β x_iᵀξ_t) + Σ_{i=t+1}^{⌊α⌋} exp(−βα‖ξ_t‖²)) + ½ ξ_tᵀξ_t + β⁻¹ ln t + ½ M_t² | | 61 |
| (447) | limit α → ∞, ‖ξ_t‖ > 0 | E_t = −lse(β, X_t^T ξ_t) + ½ ξ_t^T ξ_t + β^{-1} ln t + ½ M_t^2 | t time index; M_t max norm | 61 |
| (448) | limit energy, expanded | E_t = −β⁻¹ ln(Σ_{i=1}^t exp(β x_iᵀξ_t)) + ½ ξ_tᵀξ_t + β⁻¹ ln t + ½ M_t² | | 61 |
| (449) | infinite pattern matrix, forgetting | X = (x_1, x_2, ...) | | 61 |
| (450) | pattern matrix at time t | X_t = (x_1, ..., x_t) | | 61 |
| (451) | energy with forgetting | E_t = −lse(β, X_tᵀξ_t − γ(t−1, t−2, ..., 0)ᵀ) + ½ ξ_tᵀξ_t + β⁻¹ ln t + ½ M_t² | γ forgetting parameter | 61 |
| (452) | energy with forgetting, expanded | E_t = −β⁻¹ ln(Σ_{i=1}^t exp(β x_iᵀξ_t − γ(t−i))) + ½ ξ_tᵀξ_t + β⁻¹ ln t + ½ M_t² | | 61 |
| (453) | update with forgetting | ξ_t^new = X_t p_t = X_t softmax(β X_tᵀξ_t) | | 61 |
| (454) | softmax weights with forgetting | p_t = softmax(β X_tᵀξ_t) | | 61 |
| (455) | energy for N patterns | E = −lse(β, Xᵀξ) + ½ ξᵀξ + β⁻¹ ln N + ½ M² | | 61 |
| (456) | energy for N patterns, expanded | E = −β⁻¹ ln(Σ_{i=1}^N exp(β x_iᵀξ)) + β⁻¹ ln N + ½ ξᵀξ + ½ M² | | 61 |
| (457) | exp(−E) as a Gaussian mixture | exp(−E) = exp(lse(β, X^T ξ)) exp(−½ ξ^T ξ) C = (Σ_i exp(β x_i^T ξ))^{β^{-1}} exp(−½ ξ^T ξ) C = (Σ_i exp(β(x_i^T ξ − ½ ξ^T ξ)))^{β^{-1}} C = (Σ_i exp(½β x_i^T x_i − ½β(ξ − x_i)^T(ξ − x_i)))^{β^{-1}} C = (Σ_i λ(x_i, β) G(ξ; x_i, β^{-1} I))^{β^{-1}} C | λ(x_i,β) = exp(½β x_i^T x_i); G Gaussian with mean x_i and covariance β^{-1} I; C > 0 constant | 62 |
| (458) | mixture whose maxima are minima of E | Σ_{i=1}^N λ(x_i, β) G(ξ; x_i, β⁻¹ I) | λ(x_i, β) = exp(½β x_iᵀx_i) | 62 |
| (459) | softmax, vector form | p = softmax(βx) | β > 0 | 62 |
| (460) | softmax, component form | p_i = exp(β x_i) / Σ_k exp(β x_k) | | 62 |
| (461) | log-sum-exp | lse(β, x) = β⁻¹ ln Σ_i exp(β x_i) | | 62 |
| (462) | base-a inverse temperature | β_a = β / ln a | a base | 63 |
| (463) | lse in base a | lse(β,x) = β⁻¹ ln Σ exp(β x_i) = (β_a ln a)⁻¹ ln Σ exp(β_a ln a x_i) = (β_a)⁻¹ log_a Σ a^{β_a x_i} | | 63 |
| (464) | softmax is gradient of lse (Lemma A18) | softmax(βx) = ∇_x lse(β, x) | | 63 |
| (465) | objective for the simplex maximum | L := zᵀx − β⁻¹ Σ_i z_i ln z_i | z in simplex D | 63 |
| (466) | lse as maximum on simplex (Lemma A19) | lse(β,x) = max_{z∈D} (zᵀx − β⁻¹ Σ z_i ln z_i) | D = {z : Σ z_i = 1, z_i ≥ 0} | 63 |
| (467) | softmax as argmax | p = softmax(βx) = argmax_{z∈D} (zᵀx − β⁻¹ Σ z_i ln z_i) | | 63 |
| (468) | softmax Jacobian (Lemma A20) | J_s = ∂softmax(βx)/∂x = β(diag(p) − ppᵀ) | J_s | 63 |
| (469) | Jacobian entries | [J_s]_ij = β p_i(1 − p_i) if i = j; −β p_i p_j if i ≠ j | | 63 |
| (470) | zero eigenvalue (Lemma A21) | [J_s 1]_i = β p_i (1 − Σ_j p_j) = 0 | | 64 |
| (471) | positive semi-definiteness (Lemma A22) | zᵀ(diag(p) − ppᵀ)z = Σ p_i z_i² − (Σ p_i z_i)² ≥ 0 | | 64 |
| (472) | monotonicity (Lemma A23) | (softmax(βx) − softmax(βx'))ᵀ(x − x') ≥ 0 | β > 0 | 64 |
| (473) | mean value form | softmax(x) − softmax(x') = J_s^m (x − x'), J_s^m = ∫_0^1 J_s(λx + (1−λ)x') dλ | | 64 |
| (474) | monotonicity via mean Jacobian | (softmax(x) − softmax(x'))ᵀ(x − x') = (x − x')ᵀ J_s^m (x − x') ≥ 0 | | 64 |
| (475) | positivity of the mean Jacobian | xᵀ J_s^m x = ∫_0^1 xᵀ J_s(λx + (1−λ)x') x dλ ≥ 0 | | 64 |
| (476) | spectral norm bound (Lemma A24) | ‖J_s‖_2 ≤ 2mβ, m = max_i p_i(1 − p_i) | | 64 |
| (477) | 1-norm bound | ‖J_s‖_1 ≤ 2mβ | | 64 |
| (478) | infinity-norm bound | ‖J_s‖_∞ ≤ 2mβ | | 64 |
| (479) | global spectral bound | ‖J_s‖_2 ≤ β/2 | | 65 |
| (480) | bound when p_max ≥ 1 − ε ≥ 0.5 | ‖J_s‖_2 ≤ 2εβ − 2ε²β < 2εβ | ε ≤ 0.5 | 65 |
| (481) | max absolute column sum norm | ‖A‖_1 = max_j Σ_i \|a_ij\| | | 65 |
| (482) | max absolute row sum norm | ‖A‖_∞ = max_i Σ_j \|a_ij\| | | 65 |
| (483) | row sums of \|J_s\| | Σ_j \|a_ij\| = 2β p_i(1 − p_i) ≤ 2mβ | A = J_s | 65 |
| (484) | column sums of \|J_s\| | Σ_i \|a_ij\| = 2β p_j(1 − p_j) ≤ 2mβ | | 65 |
| (485) | 1-norm of J_s | ‖J_s‖_1 ≤ 2mβ | | 65 |
| (486) | infinity-norm of J_s | ‖J_s‖_∞ ≤ 2mβ | | 65 |
| (487) | spectral norm by Hölder | ‖J_s‖_2 ≤ sqrt(‖J_s‖_1 ‖J_s‖_∞) ≤ 2mβ | | 65 |
| (488) | mean value form for Lipschitz (Lemma A25) | softmax(x) − softmax(x') = J_s^m (x − x') | | 65 |
| (489) | local Jacobian bound | ‖J_s(x̃)‖_2 ≤ 2 m̃ β, m̃ = max_i p̃_i(1 − p̃_i) | x̃ on the segment | 65 |
| (490) | bound over convex U | ‖J_s(x̃)‖_2 ≤ 2mβ | m = max over U | 66 |
| (491) | bound on the mean Jacobian | ‖J_s^m‖_2 ≤ 2mβ | | 66 |
| (492) | Lipschitz estimate | ‖softmax(x) − softmax(x')‖ ≤ ‖J_s^m‖_2 ‖x − x'‖ ≤ 2mβ ‖x − x'‖ | | 66 |
| (493) | cocoercivity (Lemma A26) | (softmax(x) − softmax(x'))ᵀ(x − x') ≥ (1/(2mβ)) ‖softmax(x) − softmax(x')‖ | | 66 |
| (494) | convex conjugate (Definition A3) | f*(x*) = sup_{x∈X} (xᵀx* − f(x)), x* ∈ X | | 66 |
| (495) | Legendre transform (Definition A4) | f*(x*) = sup_{x∈X} (xᵀx* − f(x)), x* ∈ X* | | 66 |
| (496) | domain of the Legendre transform | X* = {x* ∈ ℝⁿ : sup_{x∈X} (xᵀx* − f(x)) < ∞} | | 66 |
| (497) | infimal convolution (Definition A5) | (f □ g)(x) = inf_{y∈X} (f(y) + g(x − y)) | | 66 |
| (498) | conjugate of half norm squared | (½ ‖·‖²)* = ½ ‖·‖² | | 66 |
| (499) | conjugate of scaled function | (αf)* = α f*(·/α), α > 0 | | 67 |
| (500) | conjugate of shifted function | (f + β)* = f* − β | | 67 |
| (501) | conjugate under affine map | (f(Ax + b))* = f*(A^{−T}x*) − bᵀA^{−T}x* | A non-singular | 67 |
| (502) | conjugate of infimal convolution | (f □ g)* = f* + g* | | 67 |
| (503) | log-sum-exp function (Lemma A28) | f(x) = ln Σ_i exp(x_i) | | 67 |
| (504) | conjugate of log-sum-exp | f*(x*) = Σ_i x_i* ln x_i* for x_i* ≥ 0 and Σ x_i* = 1; ∞ otherwise | | 68 |
| (505) | negative entropy on the simplex | f(x) = Σ_i x_i ln x_i for x_i ≥ 0 and Σ x_i = 1; ∞ otherwise | | 68 |
| (506) | conjugate of negative entropy | f*(x*) = ln Σ_i exp(x_i*) | | 68 |
| (507) | domain set X* for Lemma A29 | X* = {a : 0 ≤ Xᵀ(XXᵀ)⁻¹a, 1ᵀXᵀ(XXᵀ)⁻¹a = 1} | | 68 |
| (508) | image set X^v | X^v = {a : a = Xᵀξ, ξ ∈ X} | | 68 |
| (509) | Legendre transform of lse(β, Xᵀξ) | (lse(β, Xᵀξ))*(ξ*) = (lse(β, v))*(Xᵀ(XXᵀ)⁻¹ξ*) | v ∈ X^v | 68 |
| (510) | biconjugate | (lse(β, Xᵀξ))** = lse(β, Xᵀξ) | | 68 |
| (511) | proof step of Lemma A29 | sup_ξ ξᵀξ* − lse(β, Xᵀξ) = sup_v vᵀv* − lse(β, v) = (lse(β, v))*(v*) | v* = Xᵀ(XXᵀ)⁻¹ξ* | 68 |
| (512) | softmax weights, X form | p = softmax(β Xᵀξ) | | 69 |
| (513) | Hessian of lse | ∂²lse(β, Xᵀξ)/∂ξ² = β X(diag(p) − ppᵀ)Xᵀ | positive semi-definite | 69 |
| (514) | biconjugate, closed convex case | (lse(β, Xᵀξ))** = lse(β, Xᵀξ) | | 69 |
| (515) | Lambert W definition | f(y) = y e^y | W inverse of f | 69 |
| (516) | defining relation | W(x) = y ⇒ y e^y = x | | 69 |
| (517) | identity | W(x) e^{W(x)} = x | | 69 |
| (518) | identity | W(x e^x) = x | | 69 |
| (519) | identity | e^{W(x)} = x / W(x) | | 69 |
| (520) | identity | e^{−W(x)} = W(x) / x | | 69 |
| (521) | identity | e^{nW(x)} = (x / W(x))^n | | 69 |
| (522) | identity on the upper branch | W_0(x ln x) = ln x, for x ≥ 1/e | | 69 |
| (523) | identity on the lower branch | W_{−1}(x ln x) = ln x, for x ≤ 1/e | | 69 |
| (524) | identity | W(x) = ln(x / W(x)), for x ≥ −1/e | | 69 |
| (525) | identity | W(n x^n / W(x)^{n−1}) = n W(x), for n, x > 0 | | 69 |
| (526) | addition identity | W(x) + W(y) = W(x y (1/W(x) + 1/W(y))), for x, y > 0 | | 69 |
| (527) | identity | W_0(−ln x / x) = −ln x, for 0 < x ≤ e | | 69 |
| (528) | identity | W_{−1}(−ln x / x) = −ln x, for x > e | | 69 |
| (529) | identity | e^{−W(−ln x)} = W(−ln x) / (−ln x), for x ≠ 1 | | 69 |
| (530) | special value | W(0) = 0 | | 70 |
| (531) | special value | W(e) = 1 | | 70 |
| (532) | special value | W(−1/e) = −1 | | 70 |
| (533) | special value | W(e^{1+e}) = e | | 70 |
| (534) | special value | W(2 ln 2) = ln 2 | | 70 |
| (535) | special value | W(1) = Ω | Ω Omega constant | 70 |
| (536) | identity at 1 | W(1) = e^{−W(1)} = ln(1/W(1)) = −ln W(1) | | 70 |
| (537) | special value | W(−π/2) = iπ/2 | | 70 |
| (538) | numerical value | W(−1) ≈ −0.31813 + 1.33723 i | | 70 |
| (539) | Omega constant | Ω = (∫_{−∞}^{∞} dt / ((e^t − t)² + π²))^{−1} − 1 ≈ 0.56714329 | Ω | 70 |
| (540) | mean value theorem (Lemma A32) | f(x + h) − f(x) = (∫_0^1 J(x + t h) dt) h | J Jacobian of f | 70 |
| (541) | auxiliary function in the proof | g_i(t) = f_i(x + t h) | | 70 |
| (542) | proof step | f_i(x + h) − f_i(x) = g_i(1) − g_i(0) = ∫_0^1 g_i'(t) dt, and the sum over j exchanges with the integral | | 70 |
| (543) | binary pattern matrix | X = (x_1, ..., x_N) | x_ij ∈ {−1, +1} | 71 |
| (544) | binary energy with interaction F | E = −Σ_{i=1}^N F(ξᵀx_i) | F interaction function | 72 |
| (545) | Krotov-Hopfield asynchronous update | T_j(ξ) := sgn[Σ_{i=1}^N (F(x_ij + Σ_{l≠j} x_il ξ_l) − F(−x_ij + Σ_{l≠j} x_il ξ_l))] | | 72 |
| (546) | sign update as softmax, F = exp, β = 1 | T_j(ξ) = sgn[−E(ξ_j = 1) + E(ξ_j = −1)] = sgn[exp(lse(ξ_j = 1)) − exp(lse(ξ_j = −1))] = sgn[−(2e_j)ᵀ∇E(ξ_j = v)] = sgn[exp(lse(ξ_j = v))(2e_j)ᵀ ∂lse/∂ξ] = sgn[[X p(ξ_j = v)]_j] | v ∈ [−1, 1] | 72 |
| (547) | softmax weights for the binary case | p = softmax(Xᵀξ) | | 73 |
| (548) | transformer attention as the update, β = 1/√d_k | softmax(1/√d_k Q Kᵀ) V = softmax(β R W_Q W_Kᵀ Yᵀ) Y W_K W_V | Q = R W_Q, K = Y W_K, V = Y W_K W_V | 73 |

Equation (546) is a multi-line block. It is recorded as one row. Equations (457) and (546) are each one printed number over several lines.

Displayed but unnumbered equations on the pages: the stored-pattern set X = (x_1..x_N) in A.3.2 (PDF p. 71, inline), the Theorem A10 bound α < I(1 − 2ϱ)/2 with I as stated (p. 72), the Pr(∃i ∃j : T_j(x̃_i) ≠ x_ij) → 0 statements (p. 72), and on p. 75 the Gaussian formulas s_j = ((j−1) − 0.5(N−1)) / (0.5(N−1)), [A]_ij = (1/z_i) exp{−½((s_j − μ_i)/σ_i)²}, and z_i = Σ_j exp{−½((s_j − μ_i)/σ_i)²}. These are not counted in equation_rows.

## Parameters

| Symbol | Value | Units | Page | Used in |
|---|---|---|---|---|
| β | free, β > 0 | none | 58 to 69 | softmax, lse, energy; β = 1/√d_k in (548) |
| β (Krotov section) | 1 | none | 72 | set for simplicity before Eq. (546) |
| β | 1/√d_k | none | 73 | Eq. (548) |
| d_k | free (associative dimension) | dimension | 59, 73 | W_K, W_Q projections |
| α | α → ∞ in causal padding; 0 < α < ln(2)/2 in Theorem A10 | none | 61, 72 | Eqs. (444) to (448); Theorem A10 |
| α | α < I(1 − 2ϱ)/2 | none | 72 | Theorem A10 constraint |
| ϱ | ϱ ∈ [0, 1/2) | fraction of d | 72 | Hamming radius ϱd in Theorem A10 |
| ln(2)/2 | ≈ 0.3466 | none | 72 | limit α → I(1)/2 |
| γ | forgetting parameter, free | none | 61 | Eqs. (451) to (452) |
| ε | ε ≤ 0.5 | none | 64 to 65 | p_max ≥ 1 − ε in Lemma A24 and A25 |
| m | m ≤ 1/4 globally; m ≤ ε(1 − ε) | none | 65 | Lemma A24 bounds |
| C | C < 1/2 (fixed stable pattern), C < 1/4 (all patterns stable) | none | 71 | storage bound, McEliece et al. 1987, cited |
| c_n | c_n > 2(2n − 3)!! | none | 71 | storage capacity for F(x) = x^n, cited |
| Ω | ≈ 0.56714329 | none | 70 | Eq. (539), W(1) = Ω |
| W(−1) | ≈ −0.31813 + 1.33723 i | none | 70 | Eq. (538) |
| n | integer, n = 2 gives classical Hopfield | none | 71 | F(a) = a^n |
| α_n | depends on the allowed error probability | none | 71 | storage capacity |
| N | N = exp(αd) + 1 | patterns | 72 | Theorem A10 |
| μ_i | initialised uniform in [−1, 1]^N, or μ_i = s_i | none | 75 | Gaussian averaging head |
| σ_i | initialised uniform in [0.75, 1.25]^N | none | 75 | Gaussian averaging head |
| Sequence length (BERT-small) | 128 (from 512) | tokens | 73 | A.5.1.2 |
| Batch size (BERT-small) | 128 (from 256) | sequences | 73 | A.5.1.2 |
| Layers, heads (BERT-small) | 12 layers, 4 heads | none | 73 | A.5.1.2 |
| Hidden size (BERT-small) | 256 (from 768) | units | 73 | A.5.1.2 |
| Embedding size (BERT-small) | 128 (from 768) | units | 73 | A.5.1.2 |
| Training length | 1.45 million update steps, about four days on one NVIDIA V100 | steps | 73 | A.5.1.2 |
| k threshold | 0.90 (softmax mass) | none | 74 | Fig. A.3 |
| Class thresholds, BERT-small | main-paper Figure 2 thresholds divided by 4 | none | 75 | A.5.1.3, Fig. A.4 |
| Ridge plot window | first 20,000 steps | steps | 75 | A.5.1.4 |
| Gradient norm | Frobenius norm of softmax Jacobian | none | 75 | A.5.1.4 |

Figures do not have parameter tables on these pages apart from the Fig. A.4 caption, which gives the 1,450,000-step count.

## Figures and tables

- Figure A.2 (p. 73): schematic. Hopfield energy, new energy, update rule and transformer chain. Schematic.
- Figure A.3 (p. 74): violin plots of k per head and layer for pre-trained bert-base-cased, colour-coded into classes I to IV. Data.
- Figure A.4 (p. 76): left, ridge plots of count distributions over training for BERT-small; right, violin plots after 1,450,000 steps for layers 1 to 12, heads 1 to 4. Data (training run).
- Table: none on these pages. Figure A.3 and A.4 carry the per-head median k values in-panel, read as printed.

## Simulations

1. Head operating classes in pre-trained bert-base-cased (A.5.1.1, Fig. A.3). Input: BERT pre-trained weights from Hugging Face (Wolf et al. 2019), per-head softmax distribution of the minimal k reaching 0.90 mass. Reported: median k per head, class assignment. Sequence length of the analysed model is not stated on p. 74.
2. BERT-small training (A.5.1.2, A.5.1.3, Fig. A.4). Setting: ELECTRA BERT-small (Clark et al. 2020), sequence 128, batch 128, 1.45M steps, uncased BookCorpus plus English Wikipedia. Reported: count distributions over steps, class per head after the run.
3. Early learning dynamics (A.5.1.4). Setting: first 20,000 steps, ridge plots of k and Frobenius norms of the softmax Jacobian per head. Reported in the text: heads in middle layers often switch to class IV around steps 9,000 to 10,000, near the second loss drop; the gradient flow of class IV heads is reported as almost unchanged for the rest of training. The ridge figure is not on these pages.
4. Gaussian averaging heads (A.5.1.5). Proposed, not run on these pages. No result is reported here.

Parameter changes: none reported on these pages beyond the BERT-small reductions listed under Parameters.

## Claims, predictions, limits

Stated by the authors on these pages:
- The update rule and its derivatives with respect to W, W_Q and W_K (A.1.7) are equal across cases (a) to (c) (p. 58).
- Causal masking and forgetting are compatible with the modern Hopfield energy (A.1.8, p. 61).
- The softmax is monotone, cocoercive and Lipschitz with constant β/2 globally, and 2mβ on convex sets (A.2).
- Storage capacity of the binary modern model is exponential, N = exp(αd) + 1 with α < ln(2)/2, and one update suffices with high probability (Theorem A10, p. 72, attributed to Demircigil et al. 2017).
- Class IV heads (small metastable state) in BERT-small keep an almost unchanged gradient flow (Frobenius norm of the softmax Jacobian) for the rest of training (A.5.1.4). The text does not say they stay in class IV.
- Class I heads, which average over very many patterns, can potentially be replaced by averaging operations (Fig. A.3 caption; p. 74).
- Gaussian averaging heads have 2N parameters per head against the standard head count (A.5.1.5). The authors say the parameter count falls significantly and that the heads are computationally more efficient.
- A.5.1.5: "In practice no difference to the random initialization was observed."

Limits stated in the text: the spurious-state count is not established (the mixture can have more than N modes, p. 62). Theorem A10's proof is in Demircigil et al. 2017, not here. The BookCorpus snapshot is uncased and not the original dataset (p. 75). The BERT-small comparison uses a shorter sequence (128 vs 512), so thresholds are divided by 4 (p. 75).

## Relations

Works the text says it builds on, extends or contrasts with, as printed:
- Krotov and Hopfield (2016, 2018): interaction functions F(x) = x^n and the energy in Eq. (544), whose update is Eq. (545).
- Demircigil et al. (2017): exponential interaction function, storage capacity, Theorem A10.
- Gao and Pavel (2017): source of Eqs. (466), (467) and the Baillon-Haddad theorem used in Lemma A26.
- Carreira-Perpiñán and Williams (2003): more than N modes in the Gaussian mixture (p. 62).
- McEliece et al. (1987), Crisanti et al. (1986), Hertz et al. (1991), Torres et al. (2002), Abu-Mostafa and StJacques (1985), Folli et al. (2017), Barra et al. (2018), Tanaka and Edwards (1980), Bruck and Roychowdhury (1990), Wainrib and Touboul (2013): storage and spurious-state results cited in A.3.1.2.
- Vaswani et al. (2017a;b), Devlin et al. (2018; 2019), Clark et al. (2020), Wolf et al. (2019): transformer, BERT, ELECTRA and the Hugging Face code base.
- Graves et al. (2014), Weston et al. (2014), Sukhbaatar et al. (2015a;b), Carta et al. (2020), Ba et al. (2016a;b), Zhang and Zhou (2017), Danihelka et al. (2016), Daniluk et al. (2017), Dehghani et al. (2018), Banino et al. (2020): memory and attention alternatives reviewed in A.3.1.1.
- Olver et al. (2010) for the Lambert W identities (Eqs. 515 to 537).
- Bauschke and Combettes (2017), Garling (2017), Boyd and Vandenberghe (2009): convex analysis results used in A.2.
- Toneva and Wehbe (2019a;b), Tay et al. (2020): similar observations of averaging heads in lower layers (p. 73).
- Gaussian averaging heads are compared with the softmax self-attention of Vaswani et al. (2017a) (p. 75).

## Forward and backward references

Symbols and equations used here and defined elsewhere, as far as the printed pages show. I did not search full_text to confirm the locations, so these are marked as printed references.
- J, the Jacobian of the update rule, is defined in the main text as Eq. (59). Used in Eqs. (418), (429), (435), (437), and Eq. (59) is outside this segment.
- Eq. (3), the main-text update rule, referenced in the footnote-like note for Eq. (548). Eq. (548) is printed as "Eq. (3) multiplied by W_V".
- The class thresholds of Figure 2 in the main paper (p. 74 and p. 75).
- The kernel of Eq. (545) and the sign of Eq. (546) rely on β = 1 set on p. 72.
- The Figure A.5 ridge plots and the Figure A.5(b) gradient norms are cited on p. 75 and not on these pages.
- Figure A.6 is cited on p. 75 for the Gaussian initialisation and is not on these pages.

What later parts depend on from these pages, as printed: the appendix A.5 experiments rest on the operating-class definition (k to 0.90 mass) given on p. 73 and p. 74. The Gaussian averaging proposal (p. 75) is not tied to a result here.

## Uncertain

- Eq. (457) is printed as one number over a chain of six lines. I transcribed the final line, with the intermediate lines in words.
- Eq. (546) is printed over four lines with one number. Recorded as one row.
- Eq. (539) is printed with the integral inside a power of −1 and a subtraction of 1. I took the form as printed.
- The text for the BERT-base-cased analysis on p. 73 gives no sequence length for that model, and the BERT-small figures are on a different sequence length.
- Figure A.3 and A.4 panel medians are read from the printed numbers; the violin shapes are not transcribed.

## Page log

page_view: PDF p. 58 — A.1.7.2 text and Eqs. 410 to 420 (update rule and W-derivative chain); page top has a rule and page number 58.
page_view: PDF p. 59 — A.1.7.3 text and Eqs. 421 to 431 (two-map update and W_Q, W_K derivatives).
page_view: PDF p. 60 — Eqs. 432 to 442 (W_K derivative completion; A.1.8.1 infinite patterns, causal energy).
page_view: PDF p. 61 — Eqs. 443 to 456 (causal padding, forgetting, A.1.8.2 and A.1.9 energy for N patterns).
page_view: PDF p. 62 — Eqs. 457 to 461 (Gaussian mixture form of exp(−E), softmax and lse definitions).
page_view: PDF p. 63 — Eqs. 462 to 469 (base-a lse, Lemma A18 to A20, Jacobian entries).
page_view: PDF p. 64 — Eqs. 470 to 478 (zero eigenvalue, positive semi-definiteness, monotonicity, norm bounds).
page_view: PDF p. 65 — Eqs. 479 to 489 (norm bounds by case, Lemma A25 proof start).
page_view: PDF p. 66 — Eqs. 490 to 498 (Lipschitz and cocoercivity; Definitions A3 and A4, conjugate).
page_view: PDF p. 67 — Eqs. 499 to 503 (conjugate rules, Lemma A27 proof, Lemma A28 start).
page_view: PDF p. 68 — Eqs. 504 to 511 (conjugate of lse and negative entropy; Lemma A29).
page_view: PDF p. 69 — Eqs. 512 to 529 (Hessian of lse; Lambert W definition and identities).
page_view: PDF p. 70 — Eqs. 530 to 542 (Lambert W special values, Omega constant, Lemma A32; A.3 and A.3.1 heading, A.3.1.1 start).
page_view: PDF p. 71 — A.3.1.1 text end and A.3.1.2 overview, A.3.2 start; Eq. 543 (binary pattern matrix).
page_view: PDF p. 72 — Eqs. 544 to 546 (binary energy, Krotov-Hopfield update, Theorem A10, sign update).
page_view: PDF p. 73 — Eq. 547 and 548 (softmax of binary case, transformer attention); Figure A.2 schematic; A.4 and A.5.1.1 to A.5.1.2 text.
page_view: PDF p. 74 — Figure A.3 (violin plots of k for BERT-base-cased, 12 layers by 12 heads) with caption.
page_view: PDF p. 75 — A.5.1.2 continuation, A.5.1.3 to A.5.1.5 text; unnumbered Gaussian averaging formulas for s_j, A_ij and z_i.
page_view: PDF p. 76 — Figure A.4 (ridge plots left; violin plots right, BERT-small after 1,450,000 steps) and printed page number.

Bibliography pages: none in this segment.

## Segment check

Counted: the text layer of PDF pp. 58 to 76 carries equation numbers (410) to (548), 139 in all. The equation table has one row for each. Unnumbered displays: the Gaussian formulas on p. 75 and the Theorem A10 probability statements are listed above. Figure A.3 (p. 74) and Figure A.4 (p. 76) were rendered and read. The note records no per-panel medians, so none needed checking against them.

Added: the displayed definitions in A.4 (p. 73), read from the text layer: X^T = K = Y W_K, Ξ^T = Q = R W_Q, and x_i = W_K^T y_i, ξ_i = W_Q^T r_i. The V line of A.4 is garbled in the text layer (a square-root sign and "NX" appear), and the page image of p. 73 reads V = Y W_K W_V = Xᵀ W_V.

Corrected: no equation row, parameter value or figure description was wrong.

Checked against the page image (17 items): Eqs. (457) and (458) on p. 62; (459) to (461) on p. 62; (479) and (480) on p. 65, with the m bound m ≤ ε(1−ε) on p. 65; (483) to (487) on p. 65; (544), (545) and (546) on p. 72; the Theorem A10 constraint α < I(1−2ϱ)/2 with ϱ ∈ [0, 1/2) on p. 72; the parameters ε ≤ 0.5, ln(2)/2 and α → I(1)/2 on p. 72; Figure A.3 class placement (class IV in layers 6 to 8, class II in layers 3 to 5, class I in layer 1) on p. 74; Figure A.4 caption (four classes, 1,450,000 steps) on p. 76.
