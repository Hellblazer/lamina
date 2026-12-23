# Segment 5 of 6: Mumford and Shah (1989), Optimal Approximations by Piecewise Smooth Functions and Associated Variational Problems. Tumbler 1.12.565

## Scope

PDF pages 77 to 95 (journal pp. 653 to 671). The part is the end of Appendix 1, all of Appendix 2 and most of Appendix 3. No bibliography page is in this segment; the reference list starts on PDF p. 108 (segment 6).

Headings as printed:
- Appendix 1, Section I end and Section J (p. 77, journal 653).
- Appendix 2, "Estimation of Neumann Problems via Brownian Motion" (p. 77). Theorem 1 (p. 78). Brownian motion construction (pp. 78 to 79). Itô's lemma (p. 79). Theorem 2 with its proof, cases (i), (ii), (iii), subcases (iia), (iib), (iiia), (iiib) (pp. 79 to 85). Proof of Theorem 1 (pp. 85 to 86).
- Appendix 3, "Boundary Estimates with μ Large" (p. 86). Setup and definitions (pp. 86 to 87). Theorem with Parts A, B, C (pp. 87 to 88). Proof of Part B, starting with Green's representation (pp. 89 to 90). Lemma 1 with parts I and II (pp. 90 to 93). Lemma 2 (p. 93). Lemma 3 (p. 94). Lemma 4, statement and equation (4.1) (pp. 94 to 95).

This part bounds the Neumann problem Δf_μ = μ²(f_μ − g) on a domain D with ∂f_μ/∂n = 0. The bound is sup|f_μ − g| ≤ C_D sup|∇g|/μ (Theorem 1, p. 78). The proof represents f_μ as the expectation of g along reflected Brownian motion, and it needs an exit estimate for that motion (Theorem 2, p. 79), obtained by splitting the boundary neighbourhoods into cases. Appendix 3 then estimates, for large μ, the solution of (∇² − μ²)v = 0 with Neumann data near a C^{1,1} boundary arc, through Green's formula with the kernel K0(μ|PQ|). Its Parts A and B are the estimates that Section 6 applies (full text, lines near 1860 to 1990). Lemma 4 continues on PDF p. 96 (segment 6).

## Content by section

Appendix 1, Section J (p. 77). The authors say a bound for the Neumann solution inside a cuspidal corner, in the region g(x) < y < f(x) for x > 0, would be nice but they do not prove it, and they do not need it.

Appendix 2 (p. 77 to 78). The domain D is bounded by finitely many C^{1,1} curves that meet at corners of angle α_i or end at crack-tips. Angle α_i = 0 (cusps sticking out) is excluded; α_i = 2π (cusps sticking in) is allowed. The authors give a Brownian-motion proof, saying it is the one they found first and find natural. They note that S.-T. Yau found a second proof by iterating the Sobolev inequality, and that Yau's proof shows the Brownian result can be proved directly (p. 78).

Theorem 1 (p. 78). For g in C^1 of the closure of D and any μ, sup|f_μ − g| on D is at most sup|∇g| times C_D/μ. The constant C_D is defined only on p. 86.

Brownian motion (pp. 78 to 79). Let Φ map D conformally onto the unit disk Δ, extended to the boundary with crack-tip edges counted twice. Reflected Brownian motion on D is the image of reflected Brownian motion on Δ under a time change by the clock τ(t) = ∫|Φ′|² ds. The solution is f(x) = E[∫μ²g(P(t)) exp(−μ²t) dt | P(0) = x] (p. 79). The authors cite [11], Sections 3.9, 4.3, 4.6, and [5], Section 1.6, Section 2.5 Theorem 5.2, for the construction and the formula. Corner points are hit with probability zero (p. 78).

Itô's lemma (p. 79). For a C^{1,1} function f on a subdomain D_0 with zero normal derivative on the boundary part, f(P(t)) = b(∫‖∇f‖² ds) + ∫Δf ds, with b a one-dimensional Brownian motion. Cited to [11] Section 2.9 and [5] p. 96, with the authors noting a misprint in formula C of [5].

Theorem 2 (p. 79). For r ≤ r0, t ≥ 0 and P in D, the probability that the path leaves the ball of radius r about P by time t is at most C1 exp(−r²/1600t). The proof sets coordinates (s_λ, d_λ) near each edge Γ_λ and polar-type coordinates ρ_α = ‖Φ_α‖ near each corner Q_α, with metric comparison constants 1.1 and 1.21 (p. 80). Case (i) is interior (B_{2r/5}(P) in Int D, p. 80). Case (ii) is a neighbourhood of one edge with no corner, split into (iia) d_λ(P) > r/5 (interior, Ito applies, p. 81) and (iib) d_λ(P) ≤ r/5, where d_λ² replaces d_λ so the normal derivative vanishes (pp. 81 to 82). Case (iii) is a neighbourhood of a corner, split into (iiia) Q_α outside B_{2r/5}(P) and (iiib) Q_α inside (p. 82). Corner cases use Φ_α, Figures 29 and 30, and the claim S ⊂ B_r(P) (pp. 83 to 84). The results are bounds of the form const·exp(−r²/400t) and const·exp(−r²/1600t) for the leaving probability (pp. 82, 84, 85).

Proof of Theorem 1 (pp. 85 to 86). Write g(P) as the Brownian expectation, subtract, and bound |f − g| by sup|∇g| times E∫μ²‖P(t) − P(0)‖e^{−μ²t} dt. The expected displacement is bounded with Theorem 2 by 10C1√(πt) + C1 diam(D) exp(−r0²/1600t). Integrating in t gives the bound with C_D = C1(5π + 80 diam D/(r0 e)) (p. 86).

Appendix 3 setup (pp. 86 to 87). Ω is a bounded domain with Lipschitz boundary and no cracks (cracked domains are split). Λ_P is the diameter of the largest circle through P inside one component of R² − ∂Ω, and Λ_γ is its minimum on γ. For a curve γ, d(γ, γ*) is the arc distance to ∂γ* (infinite if γ* is closed). The curvature κ is defined by dn/ds = −κt (p. 87). The constant k_γ is 1/|∂Ω| + Lip_γ(θ) for C^{1,1} curves and 1/|∂Ω| + ‖κ‖ + √Lip_γ(κ) for C^{2,1} curves. The class V_{γ,p,μ} is the set of bounded solutions of (∇² − μ²)v = 0 in H²_p with ∂v/∂r C^{0,1} along γ. Two weighted norms are defined (p. 87).

Appendix 3 Theorem (pp. 87 to 88). For connected C^{1,1} curves γ ⊂ γ* ⊂ ∂Ω with disjoint endpoints, a universal β defines δ = min{β/k_γ*, d(γ,γ*)/16, Λ_γ*/4}. For μδ ≥ 6 log(μ|∂Ω|) ≥ 1 and v in V_{γ*,p,μ}, Part A gives v(o,s) = −(1/μ)∂v/∂r + O(1/μ²) along γ. Part B, for C^{2,1} γ* with ∂v/∂r C^{1,1}, gives v(o,s) with the curvature correction (1 + κ/2μ) and an O(1/μ³) error, and gives ∂v/∂s with an O(1/μ²) error. Part C, for γ* of class C^{3,1} with ∂v/∂r of class C^{1,1} along γ*, gives v(r,s) and its r and s derivatives at distance r < δ, with an exponential factor e^{−μr}. The authors prove only Part B; Part A is said to follow from the same argument with C^{1,1} estimates. Part C is not used in the paper (p. 88).

Proof of Part B (pp. 89 to 90). Green's formula is applied to v with K0(μ|PQ|) (p. 89). Identity (3) (p. 90) gives m_P v(P) as a boundary integral, with m_P = 1 inside and ½ on a C^{1,1} boundary point. The authors then estimate the integrals with Lemmas 1 to 4. The proof continues on pages outside this segment.

Lemma 1 (pp. 90 to 92). Part I bounds the derivatives of R(P,Q) = distance between P and Q. Part II gives expansions of R², R∂R/∂r, R∂R/∂s_P, R∂R/∂s_Q, R∂R/∂n_Q and their derivatives in r, σ = |s_Q − s_P|, and the curvature at P. Proof of Part II (p. 92 to 93): the midpoint m of P and Q is used for the expansions of P0Q, n_Q − n_P and t_Q − t_P.

Lemma 2 (p. 93). A constant β ≤ ½ and δ ≤ β/k_γ give R² bounds r² + 4σ² ≥ R² ≥ r² + ¼σ², and R ≥ 2δ when σ ≥ 4δ or Q is off γ. Figure 31 (p. 94) shows the circle argument.

Lemma 3 (p. 94). Bounds for K0 and its operator L = −(1/z)d/dz: L z² L K0 = K0; z^{1/2}K0 ≤ c e^{−z}; z² LK0 ≤ c max(1, √z) e^{−z}; derivative and integral bounds for z ≥ 1. Proof by the identities dK0/dz = −K1 and d(zK1)/dz = −zK0, with polynomial approximations on [0, 2] and [2, ∞) cited to the Handbook [2], vol. 55.

Lemma 4 (pp. 94 to 95). For a C^{2,1} curve γ and a function Φ on ∂Ω that is C^{j−1,1} on γ, the integral (1/2π)∫_{N_P} K0(μR)Φ ds_Q is approximated by Φ_P e^{−μr}/(2μ√(1 − κ_P r)) with an error of order α(μr) e^{−μr}/μ² (j = 1) or /μ³ (j = 2). The statement continues on PDF p. 96.

Relations: the works cited in this segment are [11] and [5] (Brownian motion and Itô's lemma), [7] (trace theorems), [2] (Handbook of Mathematical Functions, vol. 55, Bessel formulas). The bibliography entries are on pp. 108 onward, in segment 6, and were not checked here. Yau's second proof of Theorem 1 is mentioned on p. 78 and not given. On p. 78 the authors compare their Brownian proof with Yau's: they say Yau's proof shows that Brownian results can generally be done directly, and they give their own proof because it seems natural to them. They name no build-on or contrast with [11], [5], [7] or [2].

## Architecture and mechanisms

No circuit. The mechanisms here are: reflected Brownian motion on D, built from the conformal map Φ and a time change (p. 78); Itô's lemma for the Neumann solution along that motion (p. 79); the exit estimate of Theorem 2 with case split and corner maps Φ_α (pp. 79 to 85); Green's kernel K0(μ|PQ|) with its weak-form identities (1) and (2) (p. 89); the boundary identity (3) with m_P (p. 90); the boundary coordinates (r, s) and the quantity σ (p. 90 to 91); the Bessel operator L (p. 94).

## Equations

| # | Label as printed | What it defines | Equation (as read) | Variables | PDF page |
|---|---|---|---|---|---|
| 1 | unlabelled (App 1, I) | cusp expansion of a transformed solution | f̃ = a0 + a1 u + R̃ | a0, a1, u, R̃ | 77 |
| 2 | unlabelled (App 1, I) | R̃ and its gradient vanish at origin | R̃(0,0) = ‖∇R̃‖(0,0) = 0 | R̃ | 77 |
| 3 | unlabelled (App 1, I) | decay of R̃ | R̃ = O((u² + v²)^{(1+α)/2}), α < 1 | α, u, v | 77 |
| 4 | unlabelled (App 1, I) | decay of ∇R̃ | ‖∇R̃‖ = O((u² + v²)^{α/2}) | α | 77 |
| 5 | unlabelled (App 1, J) | open-problem region and hypotheses | g(x) < y < f(x) for x > 0; f, g ∈ C^{1,1}; f(0) = g(0) = 0; f′(0) = g′(0) | f, g | 77 |
| 6 | Theorem 1 (App 2) | Neumann estimate | sup_{P∈D}\|f_μ(P) − g(P)\| ≤ sup_{P∈D}‖∇g(P)‖ · C_D/μ | C_D, μ, g | 78 |
| 7 | unlabelled (App 2) | Neumann equation | Δf_μ = μ²(f_μ − g) in D | f_μ, g, μ | 78 |
| 8 | unlabelled (App 2) | Neumann boundary condition | ∂f_μ/∂n = 0 on ∂D | n | 78 |
| 9 | unlabelled (App 2) | time change of Brownian motion on D | Φ(P(t)) = P_Δ(τ(t)), τ(t) = ∫_0^t \|Φ′(P(s))\|² ds | Φ, τ | 78 |
| 10 | unlabelled (App 2) | inverse map of the reflected motion | P(τ*(t)) = Φ^{−1}(P_Δ(t)) | Φ^{−1}, τ* | 78 |
| 11 | unlabelled (App 2) | clock of the inverse map | τ*(t) = ∫_0^t \|(Φ^{−1})′(P_Δ(s))\|² ds | τ* | 78 |
| 12 | unlabelled (App 2) | Brownian representation of f | f(x) = E[∫_0^∞ μ²g(P(t)) exp(−μ²t) dt \| P(0) = x] | f, g, μ | 79 |
| 13 | unlabelled (App 2, Itô) | hypothesis of Itô's lemma | f ∈ C^{1,1} on D_0 ⊂ D̄, ∂f/∂n = 0 on D̄_0 ∩ ∂D | f, D_0 | 79 |
| 14 | unlabelled (App 2, Itô) | Itô's lemma along the path | f(P(t)) = b(∫_0^t ‖∇f(P(s))‖² ds) + ∫_0^t Δf(P(s)) ds | b, f | 79 |
| 15 | Theorem 2 (App 2) | exit estimate | P(‖P(s) − P‖ > r for some 0 ≤ s ≤ t \| P(0) = P) ≤ C1 exp(−r²/1600t), for r ≤ r0, t ≥ 0, P ∈ D | r0, C1 | 79 |
| 16 | unlabelled (Thm 2 proof) | metric comparison on U_λ | dx² + dy² ≤ 1.1(ds_λ² + dd_λ²) ≤ 1.21(dx² + dy²) | s_λ, d_λ | 80 |
| 17 | unlabelled (Thm 2 proof) | γ, the derivative bound | γ = max{\|Δs_λ\|, \|Δd_λ\|, \|Δd_λ²\| on U_λ; \|Δρ_α²\| on B_{r1}(Q_α)} | γ | 80 |
| 18 | unlabelled (case i) | small square S about P | x(P) − r/5 ≤ x ≤ x(P) + r/5; y(P) − r/5 ≤ y ≤ y(P) + r/5 | S | 80 |
| 19 | unlabelled (case i) | exit through four sides | P(P(s) ∉ S for some s ≤ t) ≤ 4P(x(P(s)) = x(P) + r/5 for some s) = 8∫_{r/5}^∞ exp(−x²/2t)/√(2πt) dx = 8∫_{r/(5√t)}^∞ exp(−y²/2)/√(2π) dy ≤ 4 exp(−r²/50t) | r, t | 80 |
| 20 | unlabelled (case ii) | tail bound used throughout | ∫_a^∞ exp(−y²/2)/√(2π) dy ≤ ½ exp(−a²/2), a ≥ 0 | a | 81 |
| 21 | unlabelled (case ii) | curvilinear S | s_λ(P) − r/5 ≤ s_λ ≤ s_λ(P) + r/5; max(0, d_λ(P) − r/5) ≤ d_λ ≤ d_λ(P) + r/5 | S | 81 |
| 22 | unlabelled (case iia) | derivative bounds on S | \|Δd_λ\| ≤ γ in S; ‖∇d_λ‖ ≤ 1.1 | γ | 81 |
| 23 | unlabelled (case iia) | excursion of d_λ | P(d_λ(P(s)) = d_λ(P) + r/5 for some s ≤ t \| P(0) = P) ≤ 2∫_{r/5 − γt}^∞ exp(−x²/2.42t) dx / √(2.42πt) | d_λ, γ | 81 |
| 24 | unlabelled (case iia) | exit from S | P(leave S) ≤ 8∫_{r/5−γt}^∞ exp(−x²/2.42t) dx/√(2.42πt) ≤ 8∫_{(r/5 − γt)/(1.1√t)}^∞ exp(−y²/2)/√(2π) dy ≤ 4 exp(−(r − 5γt)²/60.5t) | r, t, γ | 81 |
| 25 | unlabelled (case iia) | split at r = 25γt | r ≥ 25γt gives r − 5γt ≥ 0.8r and P ≤ 4 exp(−r²/100t); r ≤ 25γt gives r²/100t ≤ ¼γr0 | r, γ, r0 | 82 |
| 26 | unlabelled (case iia) | combined bound | P ≤ max(4, exp(¼γr0)) exp(−r²/100t) | r, t | 82 |
| 27 | unlabelled (case iib) | excursion of d_λ² (normal derivative zero) | P(d_λ²(P(s)) = (d_λ(P) + r/5)² for some s ≤ t) ≤ 2∫_{(d_λ(P)+r/5)² − d_λ(P)² − γt}^∞ exp(−x²/[4.84 (d_λ(P) + r/5)² · 2t]) dx / (√(2πt) · 2.2 (d_λ(P) + r/5)) | d_λ | 82 |
| 28 | unlabelled (case iib) | derivative bounds for d_λ² | \|Δ(d_λ²)\| ≤ γ; max_S ‖∇(d_λ²)‖² ≤ 4 (d_λ(P) + r/5)² · 1.21 | γ | 82 |
| 29 | unlabelled (case iib) | Gaussian bound on the exit | P ≤ 2 exp(−[((d_λ(P)+r/5)² − d_λ(P)² − γt)/(d_λ(P)+r/5)]²/9.68t) ≤ 2 exp(−(r/5 − 5γt/r)²/9.68t) | r, t, γ | 82 |
| 30 | unlabelled (case iib, end) | combined bound in cases iia and iib | P ≤ const·exp(−r²/400t), split at r² = 125γt | r, t | 82 |
| 31 | unlabelled (case iii) | corner case split | (iiia) Q_α ∉ B_{2r/5}(P); (iiib) Q_α ∈ B_{2r/5}(P) | Q_α, P | 82 |
| 32 | unlabelled (case iiia) | corner-coordinate slab | ρ_α(P) − r/5 ≤ ρ_α ≤ ρ_α(P) + r/5, with ρ_α = ‖Φ_α‖ | ρ_α | 83 |
| 33 | unlabelled (case iiia) | claim (∗) | S ⊂ B_r(P) | S | 83 |
| 34 | unlabelled (case iiia) | containment in corner coordinates | Φ_α(S) ⊂ B_{4r/5}(Φ_α(P)) | Φ_α | 83 |
| 35 | unlabelled (case iiia) | derivative bounds for ρ_α² | \|Δ(ρ_α²)\| ≤ γ; ‖∇(ρ_α²)‖ = 2ρ_α‖∇ρ_α‖ ≤ 2.2(ρ_α(P) + r/5) | ρ_α | 84 |
| 36 | unlabelled (case iiia) | excursion of ρ_α | P(ρ_α(P(s)) = ρ_α(P) ± r/5 for some s ≤ t) ≤ 2∫_∗^∞ exp(−x²/[9.68(ρ_α(P)+r/5)² t]) dx / (√(9.68πt)(ρ_α(P) + r/5)) | ρ_α, ∗ | 84 |
| 37 | unlabelled (case iiia) | the quantity ∗ at the two boundaries | ∗ = (ρ_α(P)+r/5)² − ρ_α(P)² − γt (outer); ∗ = ρ_α(P)² − (ρ_α(P)−r/5)² − γt (inner) | ∗, γ | 84 |
| 38 | unlabelled (case iiia) | Gaussian bound from ∗ | P ≤ 2 exp(−[∗/(ρ_α(P)+r/5)]²/9.68t) | ∗ | 84 |
| 39 | unlabelled (case iiia) | size of ∗ | ∗/ρ_α(P) ≥ r/5 − 5γt/r for both boundaries; hence P ≤ const·e^{−r²/400t} | r, t | 84 |
| 40 | unlabelled (case iiib) | slab for the near-corner case | ρ_α ≤ ρ_α(P) + r/10 | ρ_α | 84 |
| 41 | unlabelled (case iiib) | containment | ‖P − Q‖ ≤ ‖P − Q_α‖ + ‖Q_α − Q‖ ≤ (2/5 + 1.1(1.1·2/5 + 1/10))r = 0.994r < r, so S ⊂ B_r(P) | P, Q, Q_α | 84 |
| 42 | unlabelled (case iiib) | exit from S, with ρ_α² as in case (iiia) | P(leaving S) ≤ const·exp(−r²/1600t) | r, t | 85 |
| 43 | unlabelled (Thm 2 end) | conclusion of Theorem 2 proof | P(leaving S) ≤ const·exp(−r²/1600t) | r, t | 85 |
| 44 | unlabelled (Thm 1 proof) | Brownian representation of g | g(P) = E_{P(0)=P}[∫_0^∞ μ²g(P(0)) e^{−μ²t} dt] | g, μ | 85 |
| 45 | unlabelled (Thm 1 proof) | difference bound | \|f(P) − g(P)\| ≤ sup ‖∇g(0)‖ · E[∫_0^∞ μ²‖P(t) − P(0)‖ e^{−μ²t} dt] | f, g | 85 |
| 46 | unlabelled (Thm 1 proof) | displacement distribution | h(r) = P[‖P(t) − P(0)‖ ≥ r \| P(0) = P] | h | 85 |
| 47 | unlabelled (Thm 1 proof) | expected displacement | E‖P(t) − P(0)‖ = −∫_0^∞ r dh(r) = ∫_0^∞ h(r) dr ≤ ∫_0^{r0} C1 exp(−r²/1600t) dr + ∫_{r0}^{diam D} C1 exp(−r0²/1600t) dr ≤ 10C1√(πt) + C1 diam(D) exp(−r0²/1600t) (constant 10 flagged, see Notes) | C1, r0, D | 85 |
| 48 | unlabelled (Thm 1 proof) | integrated bound | \|f(P) − g(P)\| ≤ sup‖∇g‖ C1 ∫_0^∞ (10√(πt) + diam(D) exp(−r0²/1600t)) μ² exp(−μ²t) dt | μ, C1 | 86 |
| 49 | unlabelled (Thm 1 proof) | Gamma-type integral | ∫_0^∞ √t μ² exp(−μ²t) dt = (1/μ)∫_0^∞ √s e^{−s} ds = (1/μ)(½√π) | μ | 86 |
| 50 | unlabelled (Thm 1 proof) | two-piece exponential integral | ∫_0^∞ (e^{−a/t} + μ² exp(−μ²t)) dt (printed as a sum; the bound uses the product form, see Notes 3) ≤ ∫_0^{√a/μ} μ²e^{−a/t} dt + ∫_{√a/μ}^∞ μ² exp(−μ²t) dt ≤ ∫_{μ/√a}^∞ a e^{−as} ds + e^{−√a μ} = 2 e^{−√a μ} ≤ 2/(√a e μ) | a, μ | 86 |
| 51 | unlabelled (Thm 1 final) | Theorem 1 constant | \|f(P) − g(P)\| ≤ sup‖∇g‖ C1 (5π + 80 diam(D)/(r0 e)) (1/μ) | C_D, C1, r0 | 86 |
| 52 | unlabelled (App 3, setup) | Λ_P and Λ_γ | Λ_P = diameter of the largest circle through P in one component of R² − ∂Ω; Λ_γ = min_{P∈γ} Λ_P | Λ | 86 |
| 53 | unlabelled (App 3, setup) | arc distance | d(γ, γ*) = ∞ if γ* is closed; arc distance between γ and ∂γ* otherwise | d | 87 |
| 54 | unlabelled (App 3, setup) | curvature convention | dn/ds = −κ t along γ (C²) | κ, n, t | 87 |
| 55 | unlabelled (App 3, setup) | k_γ for C^{1,1} curves | k_γ = 1/|∂Ω| + Lip_γ(θ) | k_γ, θ | 87 |
| 56 | unlabelled (App 3, setup) | k_γ for C^{2,1} curves | k_γ = 1/|∂Ω| + ‖κ‖_{0,∞,γ} + √Lip_γ(κ) | k_γ, κ | 87 |
| 57 | unlabelled (App 3, setup) | class V_{γ,p,μ} | (a) ∇²v − μ²v = 0 in Ω; (b) v bounded on ∂Ω; (c) ∂v/∂r is C^{0,1} along γ | v | 87 |
| 58 | unlabelled (App 3, setup) | norm for C^{1,1} case | ‖v‖_{1,γ} = Lip_γ(∂v/∂r) + k_γ‖∂v/∂r‖_{0,∞,γ} + (k_γ³/μ)‖v‖_{0,∞,∂Ω} + ‖∂v/∂r‖_{0,1,∂Ω}/(μ⁴|∂Ω|⁶) | v | 87 |
| 59 | unlabelled (App 3, setup) | norm for C^{2,1} case | ‖v‖_{2,γ} = Lip_γ(∂_s ∂v/∂r) + k_γ‖∂_s ∂v/∂r‖_{0,∞,γ} + k_γ²‖∂v/∂r‖_{0,∞,γ} + (k_γ⁴/μ)‖v‖_{0,∞,∂Ω} + ‖∂v/∂r‖_{0,1,∂Ω}/(μ³|∂Ω|⁶) | v | 87 |
| 60 | Theorem (App 3) | the radius δ | δ = min{β/k_γ*, (1/16) d(γ,γ*), (1/4) Λ_γ*} | β, k_γ*, Λ_γ* | 87 |
| 61 | Theorem (App 3) | scale condition | μδ ≥ 6 log(μ|∂Ω|) ≥ 1 | μ, δ | 88 |
| 62 | Theorem, Part A | normal-derivative representation, C^{1,1} | v(o,s) = −(1/μ) ∂v/∂r(o,s) + (ε0(s)/μ²)‖v‖_{1,γ*} | ε0 | 88 |
| 63 | Theorem, Part B | curvature-corrected representation, C^{2,1} | v(o,s) = −(1/μ)(1 + κ(s)/(2μ)) ∂v/∂r(o,s) + (ε1(s)/μ³)‖v‖_{2,γ*} | κ, ε1 | 88 |
| 64 | Theorem, Part B | tangential derivative | ∂v/∂s(o,s) = −(1/μ)(∂_s ∂v/∂r)(o,s) + (ε2(s)/μ²)‖v‖_{2,γ*} | ε2 | 88 |
| 65 | Theorem, Part C | interior representation | v(r,s) = −(e^{−μr}/(μ√(1 − κ(s)r)))(1 + κ(s)/(2μ)) ∂v/∂r(o,s) + ε′1(r,s)/μ³ | r, s | 88 |
| 66 | Theorem, Part C | interior normal derivative | ∂v/∂r(r,s) = (e^{−μr}/(μ√(1 − κ(s)r))) ∂v/∂r(o,s) + ε′2(r,s)/μ² (printed with 1/μ; differentiating row 65 gives no 1/μ, see Notes 2) | r, s | 88 |
| 67 | Theorem, Part C | interior tangential derivative | ∂v/∂s(r,s) = −(e^{−μr}/(μ√(1 − κ(s)r)))(∂_s ∂v/∂r)(o,s) + ε′3(r,s)/μ² | r, s | 88 |
| 68 | Theorem, Part C | error bound | \|ε′_i(r,s)\| ≤ A(1 + μr) e^{−μr}(‖∂v/∂r‖_{2,∞,γ*} + (‖v‖_{0,∞,∂Ω} + ‖∂v/∂r‖_{0,1,∂Ω})/μ), i = 1, 2, 3 | A | 88 |
| 69 | unlabelled (Part B proof) | Sobolev and trace regularity | v ∈ H^1_q(Ω), q > 2; ∂v/∂n ∈ L_q(∂Ω) | q | 89 |
| 70 | unlabelled (Part B proof) | weak form | ∫_Ω(∇φ·∇v + μ²φv) + ∫_{∂Ω} φ ∂v/∂n = 0 for all φ ∈ H^1_{q′}(Ω), 1/q + 1/q′ = 1 | φ, q′ | 89 |
| 71 | unlabelled (Part B proof) | kernel | φ = K0(μ|PQ|), K0 the zeroth-order modified Bessel function of the second kind | K0, μ | 89 |
| 72 | identity (1) | Green identity on Ω_Q with K0 | ∫_{Ω_Q}(∇_Q v·∇_Q K0 + μ² v K0) + ∫_{∂Ω_Q} K0 ∂v/∂n_Q = 0 | v, K0 | 89 |
| 73 | unlabelled (Part B proof) | K0 equation | (−∇_Q² + μ²) K0(μ|PQ|) = 2π ω_P (weak sense; ω_P the delta at P) | ω_P | 89 |
| 74 | unlabelled (Part B proof) | weighted form | ∫_{Ω_Q}(−∇_Q² + μ²) K0(μ|PQ|) v(Q) = 2π ∫_{Ω_Q} ω_P v(Q) | v | 89 |
| 75 | identity (2) | Green identity with ∂K0/∂n_Q | ∫_{Ω_Q}(∇_Q v·∇_Q K0 + μ² v_Q K0) + ∫_{∂Ω_Q} (∂K0/∂n_Q) v_Q = 2π ∫_{Ω_Q} ω_P v_Q | v | 89 |
| 76 | unlabelled (Part B proof) | boundary form of the delta integral | ∫ ω_P v_Q = (1/2π) ∫_{∂Ω_Q} (−K0 ∂v/∂n_Q + (∂K0/∂n_Q) v_Q) | v | 90 |
| 77 | unlabelled (Part B proof) | delta moment | ∫ v_Q ω_P = m_P v(P) | m_P | 90 |
| 78 | unlabelled (Part B proof) | m_P | m_P = 1 if P ∈ Ω̄ − ∂Ω; m_P = ½ if P ∈ ∂Ω and ∂Ω is C^{1,1} at P | m_P | 90 |
| 79 | identity (3) | representation at P | m_P v(P) = (1/2π) ∫_{∂Ω_Q} (−K0 ∂v/∂n_Q + (∂K0/∂n_Q) v(Q)) ds_Q, with m_P = ∫ ω_P | v, m_P | 90 |
| 80 | unlabelled (Lemma 1 setup) | R and σ | R(P,Q) = distance from P ∈ Ω to Q ∈ ∂Ω; σ(P,Q) = |s_Q − s_P|; ∂_σ = ∂/∂s_P + ∂/∂s_Q | R, σ | 90 |
| 81 | Lemma 1 I | derivative of R | \|D_{i_P} R\| ≤ 1 (i = 1, 2) | R | 91 |
| 82 | Lemma 1 I | normal derivative of R | \|∂R/∂n_Q\| ≤ 1 | R | 91 |
| 83 | Lemma 1 I | derivative of the normal derivative | \|D_{i_P} ∂R/∂n_Q\| ≤ 1/R | R | 91 |
| 84 | Lemma 1 II (i) | squared distance | R² = r² + σ²(1 − κ_P r) + k_γ²[rO(σ³) + O(σ⁴)], for r, σ ≤ 1/k_γ | R, r, σ | 91 |
| 85 | Lemma 1 II (ii) | r derivative | R ∂R/∂r = r − ½κ_P σ² + k_γ² O(σ³) | R, r | 91 |
| 86 | Lemma 1 II (iii) | s_P derivative | R ∂R/∂s_P = −(1 − κ_P r)(s_Q − s_P) + k_γ² O(σ³) | s_P | 91 |
| 87 | Lemma 1 II (iv) | s_Q derivative | R ∂R/∂s_Q = (1 − κ_P r)(s_Q − s_P) + k_γ²[rO(σ²) + O(σ³)] | s_Q | 91 |
| 88 | Lemma 1 II (v) | σ derivative of R² | ∂_σ R² = k_γ²[rO(σ²) + O(σ³)] | σ | 91 |
| 89 | Lemma 1 II (vi) | normal derivative at Q | R ∂R/∂n_Q = −r − ½κ_P σ²(1 − κ_P r) + k_γ²O(σ³) | n_Q | 91 |
| 90 | Lemma 1 II (vii) | r derivative of the above | ∂_r(R ∂R/∂n_Q) = −1 + ½κ_P²σ² + k_γ²O(σ³) | r | 91 |
| 91 | Lemma 1 II (viii) | s_P derivative of the above | ∂_{s_P}(R ∂R/∂n_Q) = κ_P(1 − κ_P r)(s_Q − s_P) + k_γ²O(σ²) | s_P | 91 |
| 92 | Lemma 1 II (ix) | σ derivative of the above | ∂_σ(R ∂R/∂n_Q) = k_γ²O(σ²) | σ | 91 |
| 93 | Lemma 1 II, Part II estimate | P0Q | P0Q = (s_Q − s_P)[t_m + O_1(σ²)] | t_m | 92 |
| 94 | Lemma 1 II, Part II estimate | normals and tangents, differences | n_Q − n_P = (s_Q − s_P)[−κ_m t_m + O_1(σ)] = (s_Q − s_P)[−κ_P t_P + O_1(σ)] = (s_Q − s_P)[−κ_Q t_Q + O_1(σ)] | κ_m, κ_P, κ_Q | 92 |
| 95 | Lemma 1 II, Part II estimate | tangents, differences | t_Q − t_P = (s_Q − s_P)[κ_m n_m + O_1(σ)] = (s_Q − s_P)[κ_P n_P + O_1(σ)] = (s_Q − s_P)[κ_Q n_Q + O_1(σ)] | κ_m | 92 |
| 96 | Lemma 1 II, Part II estimate | sums | n_Q + n_P = 2n_m + O_1(σ²); t_Q + t_P = 2t_m + O_1(σ²) | n_m, t_m | 92 |
| 97 | Lemma 1 II, Part II dot products | | P0Q·P0Q = σ² + O_1(σ⁴); P0Q·n_P = ½κ_m σ² + O_1(σ³); P0Q·n_Q = −½κ_m σ² + O_1(σ³) | κ_m | 92 |
| 98 | Lemma 1 II, Part II dot products | | P0Q·t_P = (s_Q − s_P) + O_1(σ³); P0Q·t_Q = (s_Q − s_P) + O_1(σ³); P0Q·(t_Q − t_P) = O_1(σ³) | s_P, s_Q | 92 |
| 99 | Lemma 1 II, Part II dot products | | n_P·t_Q = −n_Q·t_P = κ_P(s_Q − s_P) + O_1(σ²) | κ_P | 92 |
| 100 | Lemma 1 II, Part II dot product | | 1 − n_P·n_Q = ½κ_P²σ² + k_γ O_1(σ³) | κ_P | 92 |
| 101 | Lemma 1 II, Part II | R² in terms of P0Q | R² = (−r n_P + P0Q)·(−r n_P + P0Q) | R, r | 93 |
| 102 | Lemma 1 II, Part II | derivative forms | R∂R/∂r = r − P0Q·n_P; R∂R/∂s_P = −(1 − κ_P r) P0Q·t_P; R∂R/∂s_Q = −r n_P·t_Q + P0Q·t_Q; R∂R/∂n_Q = −r n_P·n_Q + P0Q·n_Q | R | 93 |
| 103 | Lemma 1 II, Part II | further derivatives | ∂_r(R∂R/∂n_Q) = −n_P·n_Q; ∂_{s_P}(R∂R/∂n_Q) = −(1 − κ_P r) t_P·n_Q; ∂_{s_Q}(R∂R/∂n_Q) = −κ_Q(−r n_P + P0Q)·t_Q | κ_Q | 93 |
| 104 | Lemma 2 (a) | bounds on R² and R ∂R/∂s_Q | r² + 4σ² ≥ R² ≥ r² + ¼σ²; 2σ ≥ \|R ∂R/∂s_Q\| ≥ ½σ | β | 93 |
| 105 | Lemma 2 (b) | separation from γ | if δ ≤ ¼Λ_γ then R ≥ 2δ whenever σ ≥ 4δ or Q ∉ γ | δ | 93 |
| 106 | Lemma 2 setup | universal constant | β ≤ ½; δ ≤ β/k_γ | β, δ, k_γ | 93 |
| 107 | Lemma 3 (i) | Bessel identity | L z² L K0(z) = K0(z), with L = −(1/z)d/dz | L, z | 94 |
| 108 | Lemma 3 (ii) | bounds on K0 | 0 ≤ z^{1/2} K0(z) ≤ c e^{−z}; 0 ≤ z² LK0(z) ≤ c max(1, √z) e^{−z} | c | 94 |
| 109 | Lemma 3 (iii) | derivative bound (z ≥ 1) | (−1)^n (dⁿ/dzⁿ) K0(z) ≤ c_n z^{−1/2} e^{−z} | c_n | 94 |
| 110 | Lemma 3 (iii) | L^n bound (z ≥ 1) | Lⁿ K0(z) ≤ c_n z^{−n−1/2} e^{−z} | c_n | 94 |
| 111 | Lemma 3 (iii) | integral bound (z ≥ 1) | ∫_z^∞ z^m Lⁿ K0(z) dz ≤ d_{m,n} z^{m−n−1/2} e^{−z} | d_{m,n} | 94 |
| 112 | Lemma 3 proof | K0 derivative | d K0(z)/dz = −K1(z) | K1 | 94 |
| 113 | Lemma 3 proof | zK1 derivative | d(zK1(z))/dz = −zK0(z) | K1 | 94 |
| 114 | Lemma 4 setup | constants of Φ | Φ_P = Φ(s_P); C^Φ_{0,γ} = ‖Φ‖_{0,∞,γ} | Φ | 95 |
| 115 | Lemma 4 setup | constants of Φ (order 1) | C^Φ_{1,γ} = k_γ‖Φ‖_{0,∞,γ} + Lip_γ(Φ) | Φ | 95 |
| 116 | Lemma 4 setup | constants of Φ (order 2) | C^Φ_{2,γ} = k_γ²‖Φ‖_{0,∞,γ} + k_γ‖dΦ/ds‖_{0,∞,γ} + Lip_γ(dΦ/ds) | Φ | 95 |
| 117 | Lemma 4 setup | operator | 𝓛 = −(1/R) d/dR | 𝓛, R | 95 |
| 118 | Lemma 4 (4.1) | leading term of the K0 integral | (1/2π) ∫_{N_P} K0(μR) Φ ds_Q ≈ Φ_P e^{−μr}/(2μ√(1 − κ_P r)) | N_P, Φ_P | 95 |
| 119 | Lemma 4 (4.1) | error | absolute error ≤ C^Φ_{1,γ} α1(μr) e^{−μr}/μ² for j = 1; ≤ C^Φ_{2,γ} α3(μr) e^{−μr}/μ³ for j = 2 | α1, α3, j | 95 |

Rows 1 to 119 are all the numbered or displayed equations on pp. 77 to 95. Equation (4.2) through (4.11) of Lemma 4 is on p. 96 and is not in this segment.

## Parameters

Constants given values or fixed by a formula on these pages:

- μ: the coupling in Δf_μ = μ²(f_μ − g). Positive, no value (p. 78).
- ν is not used here.
- C_D: Theorem 1 constant. Defined on p. 86 as C1(5π + 80 diam(D)/(r0 e)) (used in Theorem 1 and the Section 6 application).
- C1 and r0: Theorem 2 constants (p. 79). C1 has no value; r0 > 0 is chosen (p. 79). Also C1 in the proof of Theorem 1 (p. 85).
- 1600: exponent in the Theorem 2 bound exp(−r²/1600t) (p. 79).
- 1.1 and 1.21: metric comparison constants of the coordinates (p. 80). The constant 1.21 = 1.1² enters the scalings 2.42 = 2·1.21, 4.84 = 4·1.21, 9.68 = 8·1.21, 60.5 = 50·1.21 (pp. 81 to 84). The constant 2.2 = 2·1.1 bounds ‖∇(ρ_α²)‖ (p. 84).
- 1/5 and 1/10: radii fractions in the cases (r/5 and r/10, pp. 80 to 84). 2/5 appears as B_{2r/5} (p. 82). 4/5 appears as B_{4r/5} (p. 83).
- 25 and 125: case splits at r = 25γt (p. 82) and r² = 125γt (p. 82). ¼ in exp(¼γr0) (p. 82).
- 50, 100, 400, 1600: exponents of the four bounds in cases (i), (iia), (iii), and the final estimate (pp. 80, 82, 84, 85).
- 4, 8, 2: prefactors in the tail bounds (pp. 80 to 84). The 8 is 4 sides times 2 sides (p. 80).
- β: universal constant with β ≤ ½ (Lemma 2, p. 93; the theorem on p. 87; Section 6 choice in full text).
- 1/16 and 1/4: in δ = min{β/k_γ*, (1/16) d(γ,γ*), (1/4) Λ_γ*} (p. 87).
- 6: in μδ ≥ 6 log(μ|∂Ω|) ≥ 1 (p. 88) and in Lemma 4 (p. 95).
- 4 in N_P = {Q ∈ ∂Ω : σ < 4δ} (p. 95). 2 in R ≥ 2δ (p. 93).
- Lemma 3 constants c, c_n, d_{m,n}: no values (p. 94).
- Lemma 4 constants C1, C2, C′, C″, α0 and polynomials α1, α3 of degrees 1 and 3 in the variable √(μr): universal, no values (p. 95).
- Part C constant A depends only on δ, |∂Ω| and ‖κ‖_{2,∞,γ*} (p. 88): no value.
- The last-line constants 5π and 80 in C_D = C1(5π + 80 diam D/(r0 e)): explicit (p. 86).
- The divisor 2 in 2/(√a e μ) (p. 86): explicit.

No fitted parameters, no calibration, and no numerical method on these pages.

## Figures and tables

- Figure 28, p. 77 (journal 653): a schematic of smoothing a cuspidal crack by a complex square root, with the domains Ω and Ω̃ and the curves Γ, B and A. Schematic.
- Figure 29, p. 83 (journal 659): neighbourhoods of a point P near a corner, in D and in the image under Φ_α. Schematic.
- Figure 30, p. 83 (journal 659): estimate of certain distances in the sector Φ_α(S), with the labels r/5 and 2.2r/5. Schematic.
- Figure 31, p. 94 (journal 670): definition of Q_1, Q_2, q_1, q_2 and the circle S of radius 2δ about P. Schematic.

No data tables. No parameter tables on these pages.

## Simulations

None. Theorem 1 and Theorem 2 are proofs. The Appendix 3 results are asymptotic statements with universal constants.

## Claims, predictions, limits

Claimed results on these pages:
- Theorem 1 (p. 78): for D of the stated class and any μ, the Neumann solution f_μ differs from g by at most sup|∇g| C_D/μ. C_D is given in closed form, C1(5π + 80 diam D/(r0 e)), with C1 and r0 not given values (p. 86).
- Theorem 2 (p. 79): the exit estimate for reflected Brownian motion, with constants r0 and C1 not given values.
- Appendix 3 Theorem (pp. 87 to 88): Parts A and B as above, with the universal β. Part B is proved on these pages; the Part B proof continues outside this segment.
- Lemma 1 II, Lemma 2, Lemma 3 as stated, with Lemma 3 proved on p. 94.
- Lemma 4 (4.1): the leading term of the K0 integral (p. 95).

Stated limits and open points:
- The authors do not prove a bound for the Neumann solution inside a cuspidal corner (Section J, p. 77). They say they do not need it.
- The class excludes cusps sticking out (angle 0). Cusps sticking in (angle 2π) are allowed (p. 78).
- Appendix 3 requires Ω with no cracks; cracked domains are split along the cracks (p. 86).
- The authors state that Part A follows from Part B's argument with C^{1,1} estimates and that they give only the proof of Part B (p. 88). Part C is not needed in the paper (p. 88).

## Relations

Cited on these pages, as printed: [11] (Brownian motion with reflection, sections 3.9, 4.3, 4.6; Itô's lemma, section 2.9), [5] (section 1.6; section 2.5, Theorem 5.2; p. 96, with a misprint in formula C noted), [7] (trace theorems), [2] (Handbook of Mathematical Functions, vol. 55, Bessel formulas), S.-T. Yau (an alternative proof of Theorem 1, mentioned on p. 78, not given). The authors compare their Brownian proof with Yau's on p. 78 (see the Content section above), and name no build-on or contrast with [11], [5], [7] or [2].

## Forward and backward references

Symbols used here and defined elsewhere:
- μ and g, f_μ: Neumann problem of Section 2 (full text, Section 2 and the Section 6 introduction).
- K0: Green's function of μ² − ∇² (Section 2, p. 14; full text line 330 and line 1737).
- κ (curvature of the boundary): defined here (p. 87); used in Section 6 (full text).
- β: defined in Lemma 2 (p. 93); used in Section 6 constants (full text line 1841).
- Φ (Section 2 coordinate maps and Appendix 1 Φ_1), Φ_α (corner maps, defined in Appendix 1, p. 74 to 75 of this paper, and in Theorem 2, p. 80 here).
- Figure 3 (Section 1): the tubular coordinates referred to on p. 87.

Later parts that depend on this segment:
- Section 6 applies Theorem 1 (full text line 1891: "By the theorem in Appendix 2").
- Section 6 applies Part A of Appendix 3 to h_Γ = f_Γ − g_μ (full text lines 1860 and 1865), and Part B for Theorem 6.2 (full text line 1987).
- Section 6 applies Lemma 3 (full text lines 1769 and 1774) and the constant β of Lemma 2 (full text line 1841).
- Part B's proof on pp. 101 to 107 uses Lemma 4 items (4.1), (4.9) and (4.11) (full text lines around 3305 to 3391).

## Page log

page_view: p. 77 — Figure 28 (cusp smoothing by complex square root); Section J (inside-cusp Neumann estimate left open); Appendix 2 opening and the domain class; expansion f̃ = a0 + a1 u + R̃ with decay of R̃ and ∇R̃.
page_view: p. 78 — Theorem 1 and its displays Δf_μ = μ²(f_μ − g), ∂f_μ/∂n = 0; the conformal map Φ and the clock τ(t); the inverse map τ*(t); start of the Brownian motion construction.
page_view: p. 79 — Brownian representation of f; Itô's lemma and its hypothesis; Theorem 2 statement with C1 exp(−r²/1600t); references [11] and [5].
page_view: p. 80 — proof of Theorem 2: metric comparison (1.1, 1.21); the constant γ; case (i) square S; exit bound 4 exp(−r²/50t).
page_view: p. 81 — simple tail bound ½ exp(−a²/2); case (ii) curvilinear S; case (iia) excursion and exit bound 4 exp(−(r − 5γt)²/60.5t).
page_view: p. 82 — case (iia) split at 25γt and bound max(4, exp(¼γr0)) exp(−r²/100t); case (iib) with d_λ²; bound via 9.68; case (iii) split.
page_view: p. 83 — Figure 29 (neighbourhoods near a corner) and Figure 30 (distances in Φ_α(S)); claim (∗) S ⊂ B_r(P) and Φ_α(S) ⊂ B_{4r/5}(Φ_α(P)).
page_view: p. 84 — derivative bounds on ρ_α² (2.2 factor); excursion of ρ_α; the quantity ∗ at both boundaries; ∗/ρ_α bound giving e^{−r²/400t}; case (iiib) with ρ_α ≤ ρ_α(P) + r/10 and the containment chain.
page_view: p. 85 — conclusion P(leaving S) ≤ const·exp(−r²/1600t); proof of Theorem 1 begins: g(P) = E[...], the difference bound and h(r); the expected displacement bound with constant 10.
page_view: p. 86 — end of the Theorem 1 proof: Gamma-type integral (1/μ)(½√π), two-piece exponential integral, and the final C_D form with 5π and 80 diam(D)/(r0 e); Appendix 3 opening with Λ_P and Λ_γ.
page_view: p. 87 — Appendix 3 setup: d(γ,γ*), curvature convention dn/ds = −κt, k_γ for C^{1,1} and C^{2,1}; V_{γ,p,μ} conditions; norms ‖v‖_{1,γ} and ‖v‖_{2,γ}; the δ choice with 1/16 and 1/4.
page_view: p. 88 — Appendix 3 Theorem: scale condition μδ ≥ 6 log(μ|∂Ω|) ≥ 1; Parts A, B and C displays with error terms ε; Part C bound A(1 + μr) e^{−μr}.
page_view: p. 89 — start of the Part B proof: Sobolev and trace regularity; the weak form with φ ∈ H^1_{q′}; K0 identities (1) and (2); (−∇² + μ²)K0 = 2πω_P.
page_view: p. 90 — Green identity (3) with m_P (1 interior, ½ on C^{1,1} boundary); R and σ defined; Lemma 1 begins.
page_view: p. 91 — Lemma 1 I (three bounds); Lemma 1 II (i) to (ix) expansions of R², R∂R/∂r, R∂R/∂s_P, R∂R/∂s_Q, R∂R/∂n_Q and derivatives.
page_view: p. 92 — Lemma 1 II Part II: P0Q, n_Q − n_P, t_Q − t_P, sums, and the list of dot products.
page_view: p. 93 — Lemma 1 II Part II formulas for R² and its derivatives; Lemma 2 (a) and (b) with β ≤ ½ and δ ≤ β/k_γ.
page_view: p. 94 — Figure 31 (circle S with Q_1, Q_2, q_1, q_2); Lemma 3 (i), (ii), (iii) and the proof identities dK0/dz = −K1 and d(zK1)/dz = −zK0.
page_view: p. 95 — Lemma 4 setup: Φ_P, C^Φ_{0,γ}, C^Φ_{1,γ}, C^Φ_{2,γ}, operator 𝓛; equation (4.1) with the two error orders; the statement continues on p. 96.

No page in 77 to 95 is bibliography. All 19 pages were rendered at 130 dpi and viewed. Equation displays on pp. 80 to 95 were read from these images, and where a digit or exponent was not clear at 130 dpi the row says so.

## Notes on transcription and checks

1. Constant 10 on p. 85 (row 47). The integral ∫_0^∞ exp(−r²/1600t) dr equals 20√(πt), not 10√(πt). The printed bound is therefore off by a factor of 2 unless the authors used a sharper estimate that is not printed. This changes only the value of C_D (a constant factor) and not the form of the result. Worth checking against the source.
2. Part C, row 66 (p. 88). Differentiating the leading term of row 65 with respect to r gives e^{−μr} times ∂v/∂r(o,s) with no 1/μ factor. The printed form of row 66 shows 1/μ. Resolved at 200 dpi: the printed row 66 has μ in the denominator, as row 65 does. Differentiating row 65 in r gives no 1/μ, so the printed factor is a misprint in the paper. Row 66 keeps the printed form.
3. Row 50 (p. 86). The displayed integrand reads as e^{−a/t} + μ²exp(−μ²t), a sum. The bound 2/(√a e μ) follows from the product form μ² e^{−a/t} e^{−μ²t}. The stated constant 80 diam(D)/(r0 e) in row 51 agrees with the product form. At 200 dpi the display still reads as a sum with no μ² on the first term. The bound's first piece is μ²e^{−a/t}, so the sum is a misprint for the product form that row 48 implies.
4. Rows 27, 29, 36, 41, 58, 59, 90, 119. Rows 27, 29, 36, 58, 59, 90 and 119 were re-read at 200 dpi in the segment check below and match the page. Row 41 was corrected there.
5. Row 119 (Lemma 4 (4.1)). The text says polynomials α1(√μr), α3(√μr) in the variable √μr, while the displayed error reads α1(μr), α3(μr). The notation is not uniform in the printed page.
6. Row 13 (Itô's lemma hypothesis). The subdomain is written D̄_0 ∩ ∂D, with D̄_0 the closure in D̄, as printed.
7. Figure 29 is cited on p. 83 as "Neighborhoods of a point P near a corner" and is labelled with D, S, R and Φ_α. Figure 30 (p. 83) is labelled with 2.2r/5, r/5 and Φ_α(Γ_λ), Φ_α(Γ_μ).

## Words

About 7,200 words of note text, including tables (wc -w).

## Segment check

Second check against the 200 dpi renders of pp. 77 to 95 (journal pp. 653 to 671).

Counted. The table's rows 1 to 119 cover every displayed equation I found on these pages. Rows 5, 9, 19, 69 and 102 to 104 each stand for more than one display line, and every line is covered. No equation row was missing. The page log has a line for every page from 77 to 95, so none was added. Figures 28 to 31 are present. The printed headings are in the note: Appendix 2 and Appendix 3, Theorems 1 and 2, Itô's Lemma, Lemmas 1 to 4, cases (i) to (iiib), and Section J. There are no parameter or data tables on these pages.

Checked. All 119 rows, the 19 page-log lines and the four figures were compared with the page images, well above fifteen items across pp. 77 to 95.

Added. No equation rows. One text item: the Part C hypothesis (γ* of class C^{3,1}, ∂v/∂r of class C^{1,1} along γ*), in the Appendix 3 paragraph.

Corrected, old to new:
- Row 41, leading fraction: a (read at 130 dpi) to 2/5. The bound now reads (2/5 + 1.1(1.1·2/5 + 1/10))r = 0.994r < r.
- Row 42, exit bound: const·exp(−r²/400t), p. 84, to const·exp(−r²/1600t), p. 85. The printed line is the case (iiib) estimate; row 43 repeats it.
- Row 44, integrand: g(P(t)) to g(P(0)). The printed integrand does not depend on t.
- Row 50: the printed sum is kept. The bound's first piece is μ²e^{−a/t}, and the truncated integral limits are written out.
- Figure 30 description: the label 4r/5 is not printed on the figure and is removed.
- Reference [14] (Whittaker and Watson) is removed from the lists of works cited on these pages. It is not cited on pp. 77 to 95; [2] is.

Resolved from the Notes: note 2 (row 66: the printed 1/μ is a misprint, since differentiating row 65 gives no 1/μ), note 3 (row 50), and note 4 (the 130 dpi tags are removed from rows 27, 29, 36, 58, 59, 90 and 119, which match at 200 dpi). Note 1 stands: the printed constant 10 in row 47 is as printed, and ∫_0^∞ exp(−r²/1600t) dr = 20√(πt), so the printed constant is half of what that integral gives.
