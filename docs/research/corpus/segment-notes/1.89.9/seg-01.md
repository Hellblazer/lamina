# Segment 1 of 5: PDF pages 1 to 19 of "Hopfield Networks is All You Need" (Ramsauer et al., arXiv:2008.02217v3)

## Scope

PDF pages 1 to 19, which hold the abstract, Section 1 (Introduction), Section 2 (Modern Hopfield nets with continuous states), Section 3 (New Hopfield layers for deep learning), Section 4 (Experiments), the Conclusion and Acknowledgments (pages 1 to 10), and the start of Appendix A: its introduction, contents and lists (pages 11 and 12), and Section A.1 up to A.1.5 (pages 13 to 19). No page of this segment is bibliography. The references begin after page 19 and are outside this segment.

This part of the document defines a continuous-state modern Hopfield network with an exponential interaction energy (Eqs. 1 to 3), proves convergence of its update rule and bounds on its storage capacity and retrieval error (Theorems 1 to 5, Appendix A.1), shows that the update rule is the transformer attention mechanism (Eq. 10), and turns the network into three layer types (Hopfield, HopfieldPooling, HopfieldLayer). It then reports four experiments: attention heads of pretrained BERT, multiple instance learning, 75 small UCI datasets, and two drug design sets.

Section headings as printed, with pages:
- Abstract, p. 1
- 1 Introduction, p. 1
- 2 Modern Hopfield Nets with Continuous States, p. 3 (run-in headings: "New energy function for continuous state Hopfield networks", p. 3; "Metastable states and one global fixed point", p. 5; "Hopfield update rule is attention of the transformer", p. 5)
- 3 New Hopfield Layers for Deep Learning, p. 5 (run-in headings: "Types of neural networks", p. 6; "Types of new Hopfield layers", p. 6; "Additional functionality of new Hopfield layers", p. 7)
- 4 Experiments, p. 8 (run-in headings: "Analysis of transformer and BERT models", p. 8; "Multiple Instance Learning Datasets", p. 8; "UCI Benchmark Collection", p. 9; "Drug Design Benchmark Datasets", p. 10)
- Conclusion, p. 10
- Acknowledgments, p. 10
- A Appendix, p. 11 (contents and lists of theorems, definitions, figures and tables, pp. 11 and 12)
- A.1 Continuous State Modern Hopfield Networks (A New Concept), p. 12
- A.1.1 Introduction, p. 12
- A.1.2 New Energy Function, p. 13
- A.1.3 New Update Rule, p. 15
- A.1.4 Global Convergence of the Update Rule, p. 16
- A.1.5 Local Convergence of the Update Rule: Fixed Point Iteration, p. 19 (subsection A.1.5.1 "General Bound on the Jacobian of the Iteration", p. 19)

## Content by section

Abstract (p. 1) and Introduction (pp. 1 to 2). The abstract summarises the whole paper: a modern Hopfield network with continuous states that stores exponentially many patterns, retrieves a pattern in one update, has exponentially small retrieval error, and whose update rule equals transformer attention. The introduction reviews memory networks for recurrent models (linear memory networks of Carta et al. 2020; holographic reduced representations of Danihelka et al. 2016; neural Turing machine of Graves et al. 2014; memory networks of Weston et al. 2014; end-to-end memory networks of Sukhbaatar et al. 2015a;b; transformer of Vaswani et al. 2017a;b; BERT of Devlin et al. 2018; 2019). It states storage bounds for classical Hopfield nets: d uncorrelated patterns, C d / log d random patterns (McEliece et al. 1987), about 0.138 d with small errors (Crisanti et al. 1986; Hertz et al. 1991; Torres et al. 2002). It then cites dense associative memories with F(x) = x^n and capacity d^(n−1) (Krotov & Hopfield 2016; 2018), and exponential-interaction binary models with capacity 2^(d/2) (Demircigil et al. 2017). The contributions are listed on p. 2: the layers, and the energy and update rule. Figure 1 (p. 2) is a schematic chain from the Hopfield energy through the new energy and update rule to the transformer attention.

Section 2, continuous-state modern Hopfield nets (pp. 3 to 5). Defines the lse function (Eq. 1), the energy (Eq. 2), and the update rule (Eq. 3). Theorem 1 (p. 3) states global convergence of the update rule via the concave-convex procedure (Yuille & Rangarajan 2002; 2003; Sriperumbudur & Lanckriet 2009). Theorem 2 (p. 3) strengthens it: energy converges to a stationary point, and if the stationary set is finite the state sequence converges. Definition 1 (p. 4) defines a stored and a retrieved pattern on spheres S_i. Theorem 3 (p. 4) gives a random-pattern storage bound N ≥ √p c^((d−1)/4), with a and b built from K, β, p and d, and c given through the Lambert W function W0 (Olver et al. 2010, eq. 4.13). Two worked settings are given: c ≥ 3.1546 for β = 1, K = 3, d = 20, p = 0.001; and c ≥ 1.3718 for β = 1, K = 1, d = 75, p = 0.001. Equation 5 defines the separation Δ_i. Theorem 4 (p. 4) bounds the distance of one update from the fixed point (Eqs. 6 and 7), and Theorem 5 (p. 4) bounds the retrieval error (Eqs. 8 and 9). Metastable states and a global fixed point (p. 5) are described in prose, with convergence proofs in Lemmas A7 and A12. The Hopfield update is shown to be transformer attention (p. 5): with the scaling β = 1/√d_k and softmax as a row vector, Eq. 10 gives transformer attention (left side) and a Hopfield form with learned W_K W_V (right side).

Section 3, new Hopfield layers (pp. 5 to 8). Lists applications (MIL, point sets, set-based learning, attention, associative memories, NLP, sequence analysis, reference-data storage) and what Hopfield layers can replace (p. 5). Section "Types of neural networks" (p. 6) separates feed-forward networks that propagate one vector (type I) from those that propagate a set (type II). Three layers are defined on pp. 6 and 7. Layer Hopfield (p. 6) realises Eq. 10 with state patterns R and stored patterns Y; Figure 3 (p. 6) shows it. Layer HopfieldPooling (pp. 6 to 7) uses static learned state patterns to pool stored patterns; Figure 4 (p. 7). Layer HopfieldLayer (p. 7) uses static stored patterns, can replace a fully connected layer and gives SVM, k-NN and LVQ-like behaviour; Figure 5 (p. 7). Additional functionality (pp. 7 to 8): multiple updates, variable β, controlled storage capacity through the dimension of the associative space, and pattern normalisation.

Section 4, experiments (pp. 8 to 10). Analysis of transformer and BERT heads (p. 8): four classes of metastable states (I to IV), defined from the median k needed for softmax mass 0.90, with thresholds 1/2N, 1/8N, 1/32N; the pretrained bert-base-cased model (Wolf et al. 2019) is analysed, and Figure A.3 is in the appendix. Multiple instance learning (pp. 8 to 9): immune repertoire classification with DeepRC (Widrich et al. 2020a;b), about 300,000 instances per repertoire; results on simulated and real-world sets. Table 1 (p. 9) gives AUC on Tiger, Fox, Elephant and UCSB. UCI benchmark (pp. 9 to 10): 75 small datasets (fewer than 1,000 samples) out of 121; Table 2 (pp. 9 to 10) gives average rank differences. Drug design (p. 10): HopfieldLayer on HIV, BACE, BBBP and SIDER, with reported state-of-the-art on SIDER (0.672 ± 0.019) and BACE (0.902 ± 0.023). Conclusion (p. 10) restates the claims.

Appendix A (pp. 11 to 19). Page 11 gives the appendix outline (A.1 to A.6) and the lists of theorems, definitions, figures and tables with their page numbers. Page 12 finishes the list of theorems (A1 to A10) and gives the appendix introduction for A.1. Section A.1.2 (pp. 13 to 14) defines the matrix X (Eq. 11) and M (Eq. 12). It states the energy for continuous states (Eqs. 13 to 15) and Lemma A1 (pp. 14 to 15), which gives 0 ≤ E, the upper bounds E ≤ β⁻¹ ln N + M²/2 and E ≤ 2M². Section A.1.3 (p. 15) gives the update rule (Eqs. 28 to 30) and contrasts it with the classical sign update of the binary Hopfield network. Section A.1.4 (pp. 16 to 18) proves global convergence: the update is the concave-convex procedure on E, with E1 convex and E2 = −lse concave (Eqs. 35 to 41). Theorem A1 (p. 16) and Theorem A2 (p. 18) follow, with the strict decrease of E (Eq. 56), and the proof uses Sriperumbudur & Lanckriet (2009) and Zangwill (1969). Section A.1.5 (pp. 19 onward) begins local convergence. Figure A.1 (p. 19) shows the three fixed-point cases. Lemma A2 (p. 19) bounds the Jacobian (Eqs. 60 and 61).

## Architecture and mechanisms

The architecture is a fixed-point map ξ_new = X softmax(β Xᵀ ξ) (Eq. 3, p. 3). The state ξ is a query, the columns of X are stored (key) patterns, and β sets how many stored patterns are averaged. Mechanisms on these pages:

- The energy E (Eq. 2, p. 3) is the negative log-sum-exp of stored patterns, plus a quadratic term in the state. The quadratic term keeps the state bounded (p. 3).
- The update is a concave-convex procedure step (Eqs. 38 to 41, p. 16; Eqs. 42 to 55, p. 17 to 18). The energy decreases strictly along the iterate (Eq. 56, p. 18).
- Fixed-point types (Fig. A.1, p. 19 and Section 4, p. 8): a stored pattern with its own fixed point; a metastable state averaging similar patterns; a global fixed point at the mean of all patterns.
- Transformer correspondence (Eq. 10, p. 5): R = Y for self-attention, with W_K W_V collapsed to W_V.
- Layers (pp. 6 to 7): Hopfield (state set R and stored set Y), HopfieldPooling (static learned state patterns), HopfieldLayer (static stored patterns, usable as a dense layer).
- Pattern normalisation (p. 8): a layernorm-like control of fixed-point dynamics through the norm and shift of patterns.

## Equations

Every numbered equation on pages 1 to 19 is listed below. Transcriptions were checked against the page images at 200 dpi for pages 3, 4, 5 and 13 to 19. Pages 1, 2 and 6 to 12 have no numbered equations other than those in Figure 1 and the appendix contents, so no rows come from them. The label column gives the number as printed. Norms are written as ‖·‖.
| Label | What it defines | Equation (transcribed) | Variables | PDF page |
|---|---|---|---|---|
| (1) | log-sum-exp, lse(β, x) | lse(β, x) = β⁻¹ log Σ_{i=1..N} exp(β x_i) | β > 0; x ∈ ℝ^N | 3 |
| (2) | Energy of the continuous modern Hopfield network | E = −lse(β, Xᵀξ) + ½ ξᵀξ + β⁻¹ log N + ½ M² | X stored patterns; ξ state; M = max_i ‖x_i‖ | 3 |
| (3) | Update rule | ξ_new = f(ξ) = Xp = X softmax(β Xᵀξ) | p = softmax(β Xᵀξ) | 3 |
| (4) | Storage bound for random patterns (Thm. 3) | N ≥ √p · c^((d−1)/4) | p failure probability; c from Lambert W; d dimension | 4 |
| (5) | Separation of pattern i | Δ_i = min_{j≠i}(x_iᵀx_i − x_iᵀx_j) = x_iᵀx_i − max_{j≠i} x_iᵀx_j | Δ_i separation | 4 |
| (6) | One-update distance to fixed point (Thm. 4) | ‖f(ξ) − x*_i‖ ≤ ‖J^m‖₂ ‖ξ − x*_i‖ | J^m Jacobian at a mean-value point; x*_i fixed point | 4 |
| (7) | Jacobian bound | ‖J^m‖₂ ≤ 2β N M² (N−1) exp(−β(Δ_i − 2 max{‖ξ − x_i‖, ‖x*_i − x_i‖} M)) | β; N; M; Δ_i | 4 |
| (8) | Retrieval error bound (Thm. 5) | ‖f(ξ) − x_i‖ ≤ 2 (N−1) exp(−β(Δ_i − 2 max{‖ξ − x_i‖, ‖x*_i − x_i‖} M)) M | as (7) | 4 |
| (9) | Fixed point close to stored pattern | ‖x_i − x*_i‖ ≤ 2e (N−1) M exp(−β Δ_i) | e Euler number; valid when ‖x_i − x*_i‖ and ‖x_i − ξ‖ ≤ 1/(2βM) | 4 |
| (10) | Transformer attention as Hopfield update | Z = softmax(1/√d_k Q Kᵀ) V = softmax(β R W_Q W_Kᵀ Yᵀ) Y W_K W_V | Q = R W_Q, K = Y W_K, V = Y W_K W_V; β = 1/√d_k | 5 |
| (11) | Matrix of stored patterns | X = (x_1, …, x_N) | x_i stored patterns | 13 |
| (12) | Largest pattern norm | M = max_i ‖x_i‖ | M | 13 |
| (13) | Energy in the appendix (restates (2)) | E = −lse(β, Xᵀξ) + ½ ξᵀξ + β⁻¹ ln N + ½ M² | as (2) | 14 |
| (14) | Energy as a single log-sum-exp | E = −β⁻¹ ln(Σ_i exp(β x_iᵀξ)) + β⁻¹ ln N + ½ ξᵀξ + ½ M² | as (2) | 14 |
| (15) | Energy in distance form | E = −β⁻¹ ln((1/N) Σ_i exp(−½β(M² − ‖x_i‖²)) exp(−½β‖x_i − ξ‖²)) | as (2) | 14 |
| (16) | Lower bound | 0 ≤ E | E energy | 14 |
| (17) | Upper bound on the simplex | E ≤ β⁻¹ ln N + ½ M² | ξ in the simplex of patterns | 14 |
| (18) | Upper bound on the simplex | E ≤ 2 M² | as (17) | 14 |
| (19) | Pattern most similar to ξ | x_ξ = x_k, k = argmax_i ξᵀx_i | x_ξ | 14 |
| (20) | Chain giving E ≥ ½‖ξ − x_ξ‖² ≥ 0 | E = −β⁻¹ ln(Σ exp(βx_iᵀξ)) + β⁻¹ ln N + ½ ξᵀξ + ½ M², then bounded below by ½ ‖ξ − x_ξ‖² | proof of (16) | 14 |
| (21) | Simplex of patterns | ξ = Σ_i p_i x_i, Σ_i p_i = 1, p_i ≥ 0 | p_i weights | 14 |
| (22) | First upper bound | E ≤ −Σ_i p_i x_iᵀξ + ½ ξᵀξ + β⁻¹ ln N + ½ M² = −½ ξᵀξ + β⁻¹ ln N + ½ M² ≤ β⁻¹ ln N + ½ M² | p_i from (21) | 14 |
| (23) | Lemma A19 applied to −lse | −lse(β, Xᵀξ) ≤ −Σ_i p_i x_iᵀξ + β⁻¹ Σ_i p_i ln p_i ≤ −Σ_i p_i x_iᵀξ | z = p | 15 |
| (24) | Mean of the patterns | m_x = (1/N) Σ_i x_i | m_x | 15 |
| (25) | Second upper bound | E ≤ −Σ_i (1/N) x_iᵀξ + ½ ξᵀξ + ½ M² = −m_xᵀξ + ½ ξᵀξ + ½ M² ≤ ‖m_x‖‖ξ‖ + ½‖ξ‖² + ½ M² ≤ 2M² | with (27) | 15 |
| (26) | Norm of ξ on the simplex | ‖ξ‖ = ‖Σ_i p_i x_i‖ ≤ Σ_i p_i ‖x_i‖ ≤ Σ_i p_i M = M | | 15 |
| (27) | Norm of the mean | ‖m_x‖ = ‖Σ_i (1/N) x_i‖ ≤ Σ_i (1/N) ‖x_i‖ ≤ M | | 15 |
| (28) | Update rule | ξ_new = Xp = X softmax(β Xᵀξ) | as (3); new state lies in the simplex | 15 |
| (29) | Softmax vector | p = softmax(β Xᵀξ) | | 15 |
| (30) | Classical binary Hopfield synchronous update | ξ_new = sgn(X Xᵀ ξ) | threshold zero | 15 |
| (31) | Update rule for global convergence | ξ_new = f(ξ) = Xp = X softmax(β Xᵀξ) | as (3) | 16 |
| (32) | Softmax vector | p = softmax(β Xᵀξ) | | 16 |
| (33) | Energy definition | E = −lse(β, Xᵀξ) + ½ ξᵀξ + β⁻¹ ln N + ½ M² | as (2) | 16 |
| (34) | Energy in sum form | E = −β⁻¹ ln(Σ_i exp(β x_iᵀξ)) + β⁻¹ ln N + ½ ξᵀξ + ½ M² | as (14) | 16 |
| (35) | Split of energy | E(ξ) = E1(ξ) + E2(ξ) | convex E1, concave E2 | 16 |
| (36) | Convex part | E1(ξ) = ½ ξᵀξ + β⁻¹ ln N + ½ M² = ½ ξᵀξ + C1 | C1 independent of ξ | 16 |
| (37) | Concave part | E2(ξ) = −lse(β, Xᵀξ) | | 16 |
| (38) | CCCP step | ∇_ξ E1(ξ^{t+1}) = −∇_ξ E2(ξ^t) | Concave-convex procedure | 16 |
| (39) | CCCP step expanded | ∇_ξ(½ ξᵀξ + C1)(ξ^{t+1}) = ∇_ξ lse(β, Xᵀξ^t) | | 16 |
| (40) | Resulting iterate | ξ^{t+1} = X p^t = X softmax(β Xᵀξ^t) | | 16 |
| (41) | Softmax at step t | p^t = softmax(β Xᵀξ^t) | | 16 |
| (42) | Constrained CCCP problem (Sriperumbudur & Lanckriet 2009) | min_ξ E1 + E2 subject to c(ξ) ≤ 0, d(ξ) = 0 | c convex componentwise; d affine | 17 |
| (43) | CCCP as minimisation of linearised objective | ξ^{t+1} ∈ argmin_ξ E1(ξ) + ξᵀ∇_ξ E2(ξ^t), subject to c(ξ) ≤ 0, d(ξ) = 0 | | 17 |
| (44) | Upper bound function | E_C(ξ, ξ^t) := E1(ξ) + E2(ξ^t) + (ξ − ξ^t)ᵀ ∇_ξ E2(ξ^t) | | 17 |
| (45) | Upper bound equals energy at ξ^t | E_C(ξ^t, ξ^t) = E1(ξ^t) + E2(ξ^t) = E(ξ^t) | | 17 |
| (46) | Convexity of −E2 | −E2(ξ) ≥ −E2(ξ^t) − (ξ − ξ^t)ᵀ ∇_ξ E2(ξ^t) | first-order characterisation (Boyd & Vandenberghe 2009, eq. 3.2) | 17 |
| (47) | Rearranged (46) | E2(ξ) ≤ E2(ξ^t) + (ξ − ξ^t)ᵀ ∇_ξ E2(ξ^t) | | 17 |
| (48) | Energy bounded by E_C | E(ξ) ≤ E_C(ξ, ξ^t) = E1(ξ) + ξᵀ ∇_ξ E2(ξ^t) + C2 | C2 independent of ξ | 17 |
| (49) | Iterate as minimiser of E_C | ξ^{t+1} ∈ argmin_ξ E_C(ξ, ξ^t) | | 17 |
| (50) | Monotone decrease | E(ξ^{t+1}) ≤ E_C(ξ^{t+1}, ξ^t) ≤ E_C(ξ^t, ξ^t) = E(ξ^t) | | 17 |
| (51) | Function minimised without constraints | E_C(ξ, ξ^t) = E1(ξ) + ξᵀ ∇_ξ E2(ξ^t) + C2 | | 17 |
| (52) | Stationarity condition | ∂E_C(ξ, ξ^t)/∂ξ = ξ + ∇_ξ E2(ξ^t) = ξ − X softmax(β Xᵀξ^t) = 0 | | 17 |
| (53) | Hessian of E_C | ∂²E_C(ξ, ξ^t)/∂ξ² = I | positive definite, so the minimum is unique | 17 |
| (54) | E_C as quadratic form | E_C(ξ, ξ^t) = ½ (ξ + ∇_ξ E2(ξ^t))ᵀ (ξ + ∇_ξ E2(ξ^t)) + C3 | C3 independent of ξ | 18 |
| (55) | Minimiser | ξ^{t+1} = −∇_ξ E2(ξ^t) = X softmax(β Xᵀξ^t) | valid if inside the domain (sphere of radius M) | 18 |
| (56) | Strict decrease (Thm. A2) | E(ξ^{t+1}) ≤ E_C(ξ^{t+1}, ξ^t) < E_C(ξ^t, ξ^t) = E(ξ^t) | strict when ξ^{t+1} ≠ ξ^t | 18 |
| (57) | Iteration studied for local convergence | ξ_new = f(ξ) = Xp = X softmax(β Xᵀξ) | as (3) | 19 |
| (58) | Softmax | p = softmax(β Xᵀξ) | | 19 |
| (59) | Jacobian of the update | J = ∂f(ξ)/∂ξ = β X (diag(p) − p pᵀ) Xᵀ = X J_s Xᵀ | J_s Jacobian of softmax; J symmetric | 19 |
| (60) | Spectral norm bound (Lemma A2) | ‖J‖₂ ≤ 2β ‖X‖₂² m ≤ 2β N M² m, with m = max_i p_i(1 − p_i) | | 19 |
| (61) | Spectral norm when the top softmax weight is near 1 | If p_max ≥ 1 − ε: ‖J‖₂ ≤ 2β N M² ε − 2ε² β N M² < 2β N M² ε | p_max = max_i p_i | 19 |

Row count: 61 rows, one for each equation number from (1) to (61). The text layer shows "(55)" twice on page 18, but the image shows one display, so one row is given.

## Parameters

| Symbol | Value | Units | Page | Where used |
|---|---|---|---|---|
| β | 1 (Thm. 3 examples); 1 and 0.2 (Fig. A.1 panels) | none (inverse temperature, β > 0) | 3, 4, 19 | Eqs. (1) to (3), (6) to (9), (59) |
| K | 3 (first Thm. 3 example); 1 (second example) | none (scale of random patterns) | 4 | Thm. 3 radius M = K√(d−1), b = 2K²β/5 |
| d | 20 (first Thm. 3 example); 75 (second example) | dimension | 4 | Thm. 3, Eq. (4) exponent (d−1)/4 |
| p | 0.001 (both examples); 0 < p ≤ 1 in Thm. 3 | probability (failure) | 4 | Thm. 3, Eq. (4) |
| c | ≥ 3.1546 (first example); ≥ 1.3718 (second example); 1.37 and 3.15 in the text on p. 2 (pointing to Thm. 3) | none (storage base) | 2, 4 | Thm. 3, Eq. (4) |
| a + ln(b) | > 1.27 (first example); < −0.94 (second example) | none | 4 | Thm. 3 validity ranges |
| M | max_i ‖x_i‖; sphere radius K√(d−1) in Thm. 3 | norm | 3, 4 | Eqs. (2), (12), (17) |
| ε | p_max ≥ 1 − ε | none | 19 | Lemma A2, Eq. (61) |
| 0.90 | cumulative softmax mass defining k | none | 8 | metastable-state analysis of BERT heads |
| 1/2N, 1/8N, 1/32N | thresholds on k̄ for classes I to IV | fraction of N tokens | 8 | BERT head classification |
| 1/√d_k | scaling of the transformer attention and β | none | 5 | Eq. (10) |
| Elephant | 1,391 instances; 230 features; 100 positive and 100 negative images | count | 9 | MIL benchmark |
| Fox | 1,320 instances; 230 features; 100 + 100 images | count | 9 | MIL benchmark |
| Tiger | 1,220 instances; 230 features; 100 + 100 images | count | 9 | MIL benchmark |
| UCSB | 2,002 instances across 58 input objects | count | 9 | UCSB breast cancer MIL set |
| immune repertoire | ≈ 300,000 instances per repertoire | count | 8 | DeepRC immune repertoire experiment |
| UCI | 121 datasets; 75 small (< 1,000 samples); 45 large (≥ 1,000) | count | 9 | UCI benchmark |
| SIDER, BACE | 0.672 ± 0.019; 0.902 ± 0.023 | metric not named on the page | 10 | drug design results |

Table 1 (p. 9) and Table 2 (pp. 9 and 10) are transcribed under Figures and tables. The appendix tables A.1 to A.5 are outside this segment.

## Figures and tables

- Figure 1 (p. 2): schematic. Chain from the binary Hopfield energy through the new energy and the update rule to transformer attention.
- Figure 2 (p. 6): schematic. Standard deep network against one with Hopfield layers, with and without sets of vectors.
- Figure 3 (p. 6): schematic. Layer Hopfield as the softmax of β R W_Q (W_K)ᵀ Yᵀ times Y W_V, with the Hopfield memory and output Z.
- Figure 4 (p. 7): schematic. Layer HopfieldPooling with static state patterns Q and stored set Y.
- Figure 5 (p. 7): schematic. Layer HopfieldLayer with state patterns R and learned stored patterns.
- Table 1 (p. 9): data. AUC on MIL datasets for Hopfield (ours) and six baselines, with means and standard deviations (Hopfield: tiger 91.3 ± 0.5, fox 64.05 ± 0.4, elephant 94.9 ± 0.3, UCSB 89.5 ± 0.8). Baseline results are taken from Küçükaşcı & Baydoğan (2018) or Carbonneau et al. (2016) as the footnotes state.
- Table 2 (pp. 9 and 10): data. Average rank difference on 75 small UCI datasets: Hopfield (ours) −3.92; SVM −3.23 (p = 0.15); SNN −2.85 (p = 0.10); RandomForest −2.79 (p = 0.05); Stacking 8.73 (p = 1.2e−11). The table is truncated with "..." on page 9.
- Figure A.1 (p. 19): schematic with contour plots of an energy landscape at β = 1 (two panels) and β = 0.2. It shows stored patterns, a metastable state and a global fixed point. The panels are labelled β = 1, β = 1 and β = 0.2; the page gives no other numerical inputs.

Note on the drug design and MIL results on pages 9 and 10: the text gives DeepRC AUC 0.832 ± 0.022, the SVM with MinMax kernel 0.825 ± 0.022 and the burden test 0.699 ± 0.041 on the real-world immune set (p. 9). The text reports the drug design scores as state of the art without naming the metric.

## Simulations

1. BERT attention analysis (p. 8). Protocol: compute the minimal number k of softmax values summing to 0.90 for each head, across sequences, take the median k̄, and classify the head by the thresholds above. Input: pretrained bert-base-cased from Hugging Face (Wolf et al. 2019); other models in appendix Section A.5.1.4. Reported: heads in middle layers mostly classes II and IV; class I in lower layers; class III in the last layers. Figure A.3 is cited but outside this segment.
2. Multiple instance learning (pp. 8 and 9). Protocol: HopfieldPooling with trainable fixed state pattern Q averaging class-indicative instances per bag; DeepRC (Widrich et al. 2020a;b) on about 300,000 instances per repertoire, against known motif, k-mer SVMs, k-NN, logistic regression, burden test and logistic multiple instance learning. Reported: DeepRC AUC 0.832 ± 0.022 on the real-world set, best on average AUC. Benchmark sets (Elephant, Fox, Tiger, UCSB) with the Table 1 results.
3. UCI small datasets (pp. 9 and 10). Protocol: HopfieldLayer applied after a self-normalising net maps inputs to Y and R, then a softmax output; compared with 121 UCI datasets split into 75 small and 45 large. Reported: average rank difference −3.92 (Table 2), best on 10 datasets, significant against all except the first three runners-up (Wilcoxon signed rank test). Parameters per dataset are in appendix A.5.3.
4. Drug design (p. 10). Protocol: HopfieldLayer with training data as stored patterns Y, input as state R, and the training label projected through Y W_V; four datasets (HIV, BACE, BBBP, SIDER). Reported: SIDER 0.672 ± 0.019 and BACE 0.902 ± 0.023, both stated as state of the art.

No simulation is run on pages 11 to 19; the appendix proofs there are analytic.

## Claims, predictions, limits

Stated by the authors on these pages:
- The new network stores exponentially many random patterns on a sphere in the dimension d, with capacity N ≥ √p c^((d−1)/4) (Thm. 3, p. 4). The statement is proven for the two worked settings given, not in general.
- Retrieval takes one update for well-separated patterns, with error bounded by a term exponentially small in the separation Δ_i (Thms. 4 and 5, p. 4).
- The update rule converges globally to stationary points of E (Thms. 1 and 2, p. 3). The authors say the limit points are stationary (local minima or saddle points), and that the iteration either converges or has a connected compact set of limit points (p. 4).
- The attention heads of BERT are mostly in metastable states (p. 8). The authors present this as an observation on pretrained models.
- Hopfield layers improved state of the art on three of four MIL problems and immune repertoire classification, and on two drug design sets (pp. 9 and 10).
- Limits as written: Theorem 3 holds for randomly chosen patterns on the sphere (p. 4). The retrieval statements need well-separated patterns (p. 5). The authors note the CCCP argument from Yuille & Rangarajan (2002; 2003) was not rigorous, and rely on Sriperumbudur & Lanckriet (2009) (p. 17). Global convergence does not imply convergence to a local minimum (Lipp & Boyd 2016, p. 16). The drug design results are compared with unnamed baselines on pages 9 and 10 and are reported without the metric.

## Relations

- Builds on: Krotov & Hopfield (2016; 2018) for dense associative memory with F(x) = x^n (pp. 2 and 3); Demircigil et al. (2017) for exponential interaction (pp. 2, 3 and 13); Hopfield (1982; 1984) and Koiran (1994) for binary and continuous Hopfield nets (p. 2).
- Equivalent to: transformer attention (Vaswani et al. 2017a;b) and BERT (Devlin et al. 2018; 2019), via Eq. (10) (p. 5), with Figure 1 (p. 2).
- Contrasts with: the classical sign update of Hopfield (Eq. 30, p. 15) and classical capacity bounds (McEliece et al. 1987; Crisanti et al. 1986; Hertz et al. 1991; Torres et al. 2002; Mazza 1997; Abu-Mostafa & StJacques 1985; Folli et al. 2017), all cited on p. 2.
- Uses: concave-convex procedure (Yuille & Rangarajan 2002; 2003), Legendre minimisation (Rangarajan et al. 1996; 1999), Zangwill (1969), Meyer (1976), Wu (1983), Sriperumbudur & Lanckriet (2009) (pp. 3, 16 to 18); Lambert W function (Olver et al. 2010) (p. 4).
- Compares against for MIL: Küçükaşcı & Baydoğan (2018), Carbonneau et al. (2016), Cheplygina et al. (2016), Chen et al. (2006), Dietterich et al. (1997), Wang (2000), Maron & Lozano-Pérez (1998) (Table 1, p. 9). Ilse et al. (2018) for deep MIL.
- Compares against for UCI: Fernández-Delgado et al. (2014), Klambauer et al. (2017a;b), Wu et al. (2018), Wainberg et al. (2016), Khan et al. (2018) (pp. 9 and 10).
- Drug design data: Kuhn et al. (2016) for SIDER, Subramanian et al. (2016) for BACE, Martins et al. (2012) for BBBP (p. 10).

## Forward and backward references

Symbols and equations used on these pages and defined elsewhere, as printed:
- Lemma A22 (Eq. 1 context, p. 3; also p. 16) for convexity of lse and positive semidefiniteness of the softmax Jacobian. Lemma A24 (p. 19) for the softmax Jacobian. Lemma A19 (pp. 15 and 16) for the Gibbs inequality used in Eq. (23).
- Theorems A1 (p. 16), A2 (p. 18), A5 (p. 4), A8 (p. 4), A9 (p. 4), and Lemmas A1 (p. 14) and A7, A12 (p. 5) are proved in appendix pages 13 to 60. Lemma A1 is on page 14 of this segment. Theorems A5, A8, A9 and Lemmas A7, A12 are on later pages.
- Eq. (461) is cited for convexity of lse (p. 3), outside this segment.
- Figure A.3 (p. 8) and Table A.5 (p. 10) are in the appendix, outside this segment.
- Section A.6 (p. 8) gives the PyTorch layer description.
- The text says later parts depend on: the one-update retrieval (Thm. 4) for layer use in deep networks (p. 5); the energy bounds (Lemma A1) for the convergence proof (p. 16); the layer definitions (pp. 6 and 7) for the experiments on pp. 8 to 10.

I did not check each of these locations against the full-text extraction. They are the printed references, and the page numbers come from the table of contents on pages 11 and 12.

## Page log

page_view: PDF p. 1 — title, author list, abstract and start of the introduction; no equations
page_view: PDF p. 2 — rest of the introduction, contributions, Figure 1 (schematic of energy, update rule and transformer)
page_view: PDF p. 3 — Section 2 start, Eqs. (1) to (3), Theorem 1 and its proof, Theorem 2 with the start of its statement
page_view: PDF p. 4 — Definition 1, Theorem 3 with Eq. (4) and two worked settings, Theorem 4 with Eqs. (5) to (7), Theorem 5 with Eqs. (8) and (9)
page_view: PDF p. 5 — metastable states and global fixed point (prose), Eq. (10) transformer correspondence, Section 3 start, list of applications
page_view: PDF p. 6 — types of neural networks, types of Hopfield layers, Figure 2 (schematic), Figure 3 (schematic of layer Hopfield)
page_view: PDF p. 7 — layer HopfieldPooling, Figure 4 (schematic), layer HopfieldLayer, Figure 5 (schematic), additional functionality begins
page_view: PDF p. 8 — additional functionality, Section 4 start, BERT head analysis with classes I to IV, MIL immune repertoire description
page_view: PDF p. 9 — Table 1 (MIL AUC), MIL benchmark sets, UCI benchmark start, Table 2 (truncated)
page_view: PDF p. 10 — UCI and drug design text, Conclusion, Acknowledgments; no equations
page_view: PDF p. 11 — appendix introduction, contents, lists of theorems and definitions (first part)
page_view: PDF p. 12 — list of theorems (rest), list of definitions, list of figures, list of tables; start of A.1.1
page_view: PDF p. 13 — A.1.1 text, A.1.2 start, Eqs. (11) and (12)
page_view: PDF p. 14 — Eqs. (13) to (15), Lemma A1 with Eqs. (16) to (18), proof with Eqs. (19) to (22)
page_view: PDF p. 15 — Eqs. (23) to (27), A.1.3 update rule, Eqs. (28) to (30)
page_view: PDF p. 16 — A.1.4 start, Eqs. (31) to (34), Theorem A1 and its proof with Eqs. (35) to (41)
page_view: PDF p. 17 — proof of global convergence with Eqs. (42) to (53)
page_view: PDF p. 18 — Eqs. (54) to (56), Theorem A2 and its proof, closing of A.1.4
page_view: PDF p. 19 — A.1.5 start, Eqs. (57) to (61), Figure A.1 (schematic), Lemma A2

## Segment check

Counted: the numbered equations on PDF pages 1 to 19 were listed from the text layer, one label per equation: (1) to (3) on p. 3, (4) to (9) on p. 4, (10) on p. 5, (11) and (12) on p. 13, (13) to (22) on p. 14, (23) to (30) on p. 15, (31) to (41) on p. 16, (42) to (53) on p. 17, (54) to (56) on p. 18, (57) to (61) on p. 19. That is 61 labels in all, the same 61 rows the note has. Page 18 gives "(55)" twice in the text layer, and the page image shows one display, as the note says. Parameter tables: Table 1 and Table 2 (p. 9), and the two Theorem 3 settings (p. 4). Figure A.1 (p. 19) was viewed. Figures 1 to 5 were not viewed; the note's schematic descriptions of them are unchecked.

Added: nothing. The page range holds no equation, parameter table or figure that the note lacks.

Checked against the page images: equation rows (1) to (10), (59), (60), (61) and (54) to (56), 16 rows in all, every term, sign and index as printed. Parameter values: c >= 3.1546 and c >= 1.3718, d = 20 and 75, K = 3 and 1, p = 0.001, and a + ln(b) > 1.27 and < -0.94. Table 1 values for the Hopfield row (tiger 91.3 ± 0.5, fox 64.05 ± 0.4, elephant 94.9 ± 0.3, UCSB 89.5 ± 0.8), the six baseline rows, and the MIL dataset counts (Elephant 1,391, Fox 1,320, Tiger 1,220, UCSB 2,002 across 58 objects). Table 2 (-3.92, -3.23 p 0.15, -2.85 p 0.10, -2.79 p 0.05, 8.73 p 1.2e-11). The UCI counts (121, 75 small, 45 large). The DeepRC, SVM and burden AUCs.

Corrected: nothing. Every item checked matched the page image.

Not checked: the BERT head thresholds and the 0.90 mass on p. 8, the section headings as printed, and the claim lists in the Claims and Relations sections.
