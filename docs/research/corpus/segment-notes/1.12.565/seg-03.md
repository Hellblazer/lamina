# Mumford and Shah (1989), segment 3 of 6: PDF pages 39 to 57 (journal pp. 615 to 633)

## Scope

Pages 39 to 57 of the PDF (journal pp. 615 to 633; PDF page = journal page minus 576). No bibliography pages in this segment. Headings as printed:

- p. 39 to 40: no heading; continuation of Section 5 (reduced boundary, De Giorgi's theorem, the Cacciopoli reformulation of E0).
- p. 41: THEOREM 5.2 (existence, regularity and finiteness for the relaxed functional E_n).
- p. 44: LEMMA 5.3. p. 45: LEMMA 5.4. p. 46: LEMMA 5.5. p. 48: LEMMA 5.6. p. 51: LEMMA 5.7, LEMMA 5.8, Proof of Theorem 5.2.
- p. 53: "6. Approximation when μ is Large"; unnumbered LEMMA (edge formula for E(f_Γ,Γ)); proof on p. 54.
- p. 55: THEOREM 6.1 (large-μ limit of E), with the Myers half-line formula for h_Γ.
- p. 56 to 57: Proof of Theorem 6.1 (Bessel representation of g_μ and its estimates).

The segment does two things. It finishes the existence and regularity theory of the relaxed problem: minimizers of E_n exist, their boundaries are unions of C² curves with finitely many singular points, and the number of components of R − Γ is bounded. Then it starts the large-μ theory: for fixed Γ, the minimizing f is written as g_μ plus a boundary-layer function h_Γ, the energy becomes a line integral along Γ, and that integral is shown to converge to (2/μ)E∞(Γ) with an O(log μ/μ²) remainder, under C^{1,1} hypotheses.

## Content by section

p. 39 to 40 (Section 5, preliminaries). Defines the 2-current F⃗ of a Cacciopoli set F and its boundary, then the reduced boundary ∂*F, with De Giorgi's theorem (i) to (iv): ∂*F is 1-rectifiable, μ_F = H¹⌊∂*F, the approximate tangent space at x ∈ ∂*F is {y: y·η_F(x) = 0}, and ∂F⃗ is the oriented current of ∂*F. Reformulates E0 with Cacciopoli sets: each arc of ∂F for a component F of R − Γ bounds F from one side, so length(∂F) = M(∂F) (mass of the current). Summing over components gives 2 length(Γ) + length(∂R) = Σ M(∂F) and length(Γ) = ½ Σ M_R(∂F). Figure 19 shows removable arcs γ1, γ2 surrounded by a single component.

p. 41 (Theorem 5.2). Defines E_n({U_i,a_i}) = Σ[½ν0 M_R(∂U_i) + ∫_{U_i}(g − a_i)² dL²] over n Cacciopoli sets with ΣU_i = R. States: (a) E_n has a minimizer; (b) a minimizer has open U_i with finitely many components and piecewise C² boundary; (c) min E_n is constant for n ≥ n0.

p. 42 (proof of (a)). Compactness for BV functions (cited to [13], Section 6) gives a convergent minimizing sequence; lower semicontinuity of H¹(∂*U_i); the minimizing a_i is the mean of g on U_i, so 0 ≤ a_i ≤ max|g|. Outline of (b) on p. 42: the set Γ* = ∪(R ∩ ∂*U_i) has generalized mean curvature, so by the monotonicity formula Γ* equals its closure a.e. Reflection device on p. 42 to 43: a region R# made of four copies of R around a corner P, with g* the four-case reflection of g. Figure 20 (p. 43) is the schematic. The energy of the reflected segmentation is four times the original (p. 43).

p. 44 to 46 (Lemmas 5.3 to 5.5). Lemma 5.3: for F = F1 ∪ F2 with F⃗ = F⃗1 + F⃗2, ∂*F = ∂*F1 ∪ ∂*F2 minus their intersection, H¹-a.e., proved by a blow-up at each point (two complementary half-planes cannot overlap, so the intersection is empty in ∂*F). Lemma 5.4: for a partition of R, H¹-a.e. point of Γ* lies on exactly two ∂*U_i, so H¹(Γ*) = ½ Σ M_R(∂U_i) (p. 45 to 46). Lemma 5.5 (p. 46 to 47): the first variation of E_n under a C¹ field X tangent to ∂R gives generalized curvature κ = −(1/ν0) Σ (g − a_i)² η_i on Γ* (formula (a), p. 46; derivation p. 47). Also: the density Θ(H¹,Γ*,x) exists, εΘ ≥ 1 with ε = 1, 2, 4 on R, on ∂R off corners, and at corners (p. 46 to 47); Γ = Γ* a.e.; each component of R − Γ carries exactly one U_i, so the U_i can be taken open (p. 47).

p. 48 to 50 (Lemma 5.6, tangent cones). Defines Γ_reg = {εΘ = 1} and Γ_sing = {εΘ > 1} (p. 48). Blow-ups Γ_{x,ρk} converge to a limit N* = ∪∂*V_i, which is stationary (zero first variation). Statements (a) to (e): (a) convergence in measure, (b) stationarity, (c) N is a finite union of rays and each V_i a finite union of sectors, (d) Θ(H¹,Γ,x) ∈ ½Z, (e) the unit tangents t_i along the rays sum to zero (p. 48). Proof: the scaling f_k(y) = ρ_k^{-1}(y − x) (p. 48); the test function φ, slicing at level sets W_α, and the modified decomposition U_i^(k) (p. 49); the energy inequality that forces f_k(Γ) → N* (p. 50, Figure 21).

p. 51 (Lemmas 5.7, 5.8; Theorem 5.2(c)). Lemma 5.7: Γ_sing is finite; a sequence of singular points would blow up to a cone with a point of density 1½ on a ray, contradicting Lemma 5.6 (density 1 on the rays away from the origin). Lemma 5.8: Γ_reg is C¹ by Allard's regularity theorem (Theorem 24.2 in [13]) and C² by elliptic regularity, because the curvature is continuous. The key inequality for (c) is |R ∩ ∂W| ≥ min{πν0/(12|g|²max), width(R)} for each component W of R − Γ.

p. 52 (proof of the key inequality). Figure 22 fixes the exterior-angle sign convention. If a component γ of ∂W lies wholly in R, Gauss–Bonnet gives 2π = Σθ_i + ∫κ·n with θ_i = π/3 at each triple point, which bounds the number of singular points m ≤ 6 + (12/(πν0))|g|²max|γ| < 7. A C²-arc of length at least |γ|/6 then lies on one side; cutting it and moving the enclosed area between two regions lowers E_n by at least (1/6)ν0|γ|[1 − (3|g|²max/(πν0))|γ|] > 0, which contradicts minimality.

p. 53 (count of components). If R ∩ ∂W contains no loop, a component γ meets ∂R twice and cannot meet opposite sides (since |R ∩ ∂W| < width(R)); the reflection construction then gives a loop in ∂W# and the same contradiction. Combining the energy bound E_n ≤ |g|²max area(R) with the lower bound on each component gives [number of components of R − Γ] ≤ (2/ν0)|g|²max area(R) / min{πν/(12|g|²max), width(R)}. Section 6 starts on this page. Its unnumbered Lemma: for g_μ solving ∇²g_μ = μ²(g_μ − g) in R with ∂g_μ/∂n = 0 on ∂R, and f_Γ minimizing E(·,Γ) with Γ fixed, and h_Γ = f_Γ − g_μ, E(f_Γ,Γ) = E(g_μ,∅) − ∫_Γ[∂g_μ/∂n (h+ − h−) − ν] ds.

p. 54 (proof of the Lemma). Expands E(f_Γ,Γ) − E(g_μ,φ) with Green's identity. Using ∂h±/∂n = −∂g_μ/∂n on Γ, minimizing E(f_Γ,Γ) over Γ is equivalent to maximizing ∫_Γ[∂g_μ/∂n (h+ − h−) − ν] ds, where ∇²h = μ²h on R − Γ and ∂h/∂n = −∂g_μ/∂n on Γ ∪ ∂R. The authors state sup_{P∈R}|h_Γ(P)| = O(1/μ) (proved in Appendix 2), with the crack-tip difficulty ("we had to exclude cusps on Γ") and point to Appendices 2 and 3.

p. 55 (Theorem 6.1 and the half-line case). Myers' asymptotic for h_Γ near a smooth point: h_Γ(r,s) = e^{−μr}/(μ√(1 − κ(s)r)) · (1 + κ(s)/(2μ)) ∂g/∂n(0,s) + O(μ^{−3}), with r the distance to Γ and s arc length, under C^{3,1} regularity of Γ (p. 55). For Γ the positive x-axis, Myers' closed form: g(x,y) = e^{−μy}/(μ√π) ∫_{−∞}^{Re[(1+i)√(μz)]} exp(−s²) ds, and h_Γ(x,y) = g(x,y) − g(x,−y), which satisfies conditions (a) to (d) as printed. The authors say a closed form for general crack-tips is not found. Then ν∞ = ½μν, E∞(Γ) = ∫_Γ [ν∞ − (∂g/∂n)²] ds, and Theorem 6.1: for g ∈ C^{1,1}, Γ a finite union of C^{1,1} arcs with Γ ∪ ∂R cusp-free, E(f_Γ,Γ) = E(g_μ,∅) + (2/μ)E∞(Γ) + ‖g‖²_{2,∞,R} O(log μ/μ²).

p. 56 to 57 (proof of Theorem 6.1). Defines g_μ(P) = (μ²/2π) ∬ K0(μ|PQ|) g(Q) dQ with g reflected to R² and K0 the modified Bessel function of the second kind. Lemma (p. 56): for μ dist(P,∂R) ≥ 3 log(μ|∂R|), g_μ = g + O(1/μ²), ∇g_μ = ∇g + O(1/μ), second derivatives of g_μ bounded, and ‖g_μ‖_{1,∞,R} ≤ const‖g‖_{0,∞,R}. Integral bounds for K0 moments and the tail beyond distance d (p. 56, citing Lemma 3 of Appendix 3). p. 57: g_μ − g = O(1/μ⁴) on a disc U_d around P and O(1/μ⁴) away from it; the gradient difference is O(1/μ³) via Green's identity and Lemma 3 of Appendix 3.

## Architecture and mechanisms

No circuit or neural architecture. The objects are: the 2-current F⃗ of a Cacciopoli set and its reduced boundary ∂*F (p. 39); the partition {U_i, a_i} of R with weights ν0 on the boundaries and an L² data term (p. 41); the reflected domain R# built from four copies of R about a corner (p. 43); the reduced boundary blow-up and density Θ (p. 44 to 48); the tangent cone N* and its rays (p. 48 to 50); the energy-line reduction E(f_Γ,Γ) = E(g_μ,∅) − ∫_Γ[...] (p. 53); the boundary-layer function h_Γ with ∇²h = μ²h (p. 54 to 55); the modified Bessel kernel K0(μ|PQ|) as Green's function of μ² − ∇² (p. 56); the reflection of g across edges of R (p. 56 to 57).

## Equations

No equation on pp. 39 to 57 carries a number. Each row is a displayed equation, transcribed from the page image at 200 dpi. Where the page prints a chain of lines as one display, the row gives the chain. Row numbers run in page order. "Text" marks an equation printed in running text.

| # | Label as printed | What it defines | Equation | Variables | PDF page |
|---|---|---|---|---|---|
| 1 | unlabelled | 2-current of F | F⃗(φ) = ∬_F φ, for C∞ 2-forms φ with compact support | F, φ | 39 |
| 2 | unlabelled | current boundary | ∂F⃗(φ) = F⃗(dφ), for C∞ 1-forms φ with compact support | ∂F⃗ | 39 |
| 3 | unlabelled | boundary as η-integral | ∂F⃗(φ) = ∫⟨η_F, φ⟩ dμ_F | η_F, μ_F | 39 |
| 4 | unlabelled | reduced boundary | ∂*F = {x ∈ R²: η_F(x) as defined above exists and has length 1} | ∂*F | 39 |
| 5 | unlabelled | blow-up of a set | S_{x,ρ} = {ρ^{-1}(y − x) : y ∈ S} | S, ρ | 39 |
| 6 | unlabelled | De Giorgi (iii), tangent set, H¹ form | lim_{ρ→0} ∫_{(∂*F)_{x,ρ}} f dH¹ = ∫_{{y: y·η_F(x) = 0}} f dH¹ | f, η_F | 39 |
| 7 | unlabelled | De Giorgi (iii), L² form | lim_{ρ→0} ∫_{F_{x,ρ}} f dL² = ∫_{{y: y·η_F(x) > 0}} f dL², for f ∈ L¹(R²) | f | 40 |
| 8 | unlabelled | De Giorgi (iv), current of ∂*F | ∂(F⃗) = (∂*F)⃗, oriented by t_F = η_F rotated 90°; mass M_U(∂F⃗) = H¹(U ∩ ∂*F) (text) | t_F | 40 |
| 9 | unlabelled | boundary length | length(∂F) = M(∂F) | F | 40 |
| 10 | unlabelled | length identity over components | 2 length(Γ) + length(∂R) = Σ_{F conn. comp. of R−Γ} M(∂F) | Γ, ∂R | 40 |
| 11 | unlabelled | length identity, relative mass | length(Γ) = ½ Σ_{F conn. comp. of R−Γ} M_R(∂F) | M_R | 40 |
| 12 | unlabelled | partition constraint | U_i ⊂ R for 1 ≤ i ≤ n; Σ_{i=1}^n U_i⃗ = R⃗ | U_i | 41 |
| 13 | unlabelled, weak functional E_n | E_n({U_i,a_i}) = Σ_i [½ν0 M_R(∂U_i) + ∫_{U_i}(g − a_i)² dL²] | ν0, a_i, M_R | 41 |
| 14 | unlabelled | monotonicity in n | inf E_{n'} ≤ inf E_n for n' ≥ n | n, n' | 41 |
| 15 | Theorem 5.2(a) | minimum of E_n is attained | E_n takes a minimum value for some {U_i,a_i} (statement) | n | 41 |
| 16 | Theorem 5.2(b) | regularity of minimizers | minimizing U_i are open, with finitely many components and piecewise C² boundary (statement) | U_i | 41 |
| 17 | Theorem 5.2(c) | stabilization in n | min E_n = min E_{n0} for all n ≥ n0; E_n({U_i,a_i}) > min E_{n0} if n > n0 and each U_i nonempty | n0 | 41 |
| 18 | unlabelled (proof of (a)) | limit of minimizing sequence | lim_α E_n({U_i^α,a_i^α}) = inf E_n | α | 42 |
| 19 | unlabelled | lower semicontinuity of boundary measure | H¹(∂*U_i) ≤ liminf_α H¹(∂*U_i^α) | U_i^α | 42 |
| 20 | unlabelled | minimizing a_i | a_i = (1/L²(U_i)) ∫_{U_i} g dL² | a_i | 42 |
| 21 | unlabelled | range of a_i | 0 ≤ a_i^α ≤ max|g| | a_i^α | 42 |
| 22 | unlabelled | chain for minimizer | inf E_n ≤ E_n({U_i,a_i}) ≤ liminf_α E_n({U_i^α,a_i^α}) = inf E_n | — | 42 |
| 23 | unlabelled | partition in the limit | Σ_{i=1}^n U_i^α = R⃗ passes to Σ U_i = R | — | 42 |
| 24 | unlabelled | boundary union | Γ* = ∪_{i=1}^n (R ∩ ∂*U_i) | Γ* | 42 |
| 25 | unlabelled, reflection g* | g* on R# | g*(x,y) = g(x,y) on R1; g(−x,y) on R3; g(x,−y) on R2; g(−x,−y) on R4 | g*, R_α | 42 |
| 26 | unlabelled | mirror union | M_{R#}(∂U_i#) = 4 M_R(∂U_i), with U_i# the union of U_i and its three mirror images | U_i# | 43 |
| 27 | unlabelled | domain decomposition | R# = R1 ∪ R2 ∪ R3 ∪ R4 ∪ Δ | Δ | 43 |
| 28 | unlabelled | mass split | M_{R#}(∂U#) = Σ_{α=1}^4 M_{R_α}(∂U#) + H¹(∂*U# ∩ Δ) | Δ | 43 |
| 29 | unlabelled | boundary sum | ∂*U# = ∂U^(1) + ∂U^(2) + ∂U^(3) + ∂U^(4) | U^(α) | 43 |
| 30 | unlabelled | energy under reflection | E_n({U#_i,a_i}) = 4 E_n({U_i,a_i}) | U# | 43 |
| 31 | unlabelled | minimality chain on R# | E_n({V_i,b_i}) ≥ Σ_α E_n({V_i ∩ R_α, b_i}) ≥ 4E_n({U_i,a_i}) = E_n({U#_i,a_i}) | V_i, b_i | 43 |
| 32 | Lemma 5.3 | boundary of a union | ∂*F = ∂*F1 ∪ ∂*F2 minus ∂*F1 ∩ ∂*F2, H¹-a.e., for F⃗ = F⃗1 + F⃗2 | F1, F2 | 44 |
| 33 | Lemma 5.3, measure form | H¹ split | H¹(U ∩ ∂*F) = [H¹(U ∩ ∂*F1) − H¹(U ∩ ∂*F1 ∩ ∂*F2)] + [H¹(U ∩ ∂*F2) − H¹(U ∩ ∂*F1 ∩ ∂*F2)] | U | 44 |
| 34 | unlabelled (Lemma 5.3 proof) | blow-up sets | (F_i)_{x,ρ} = {ρ^{-1}(y − x): y ∈ F_i}; F_{x,ρ} = {ρ^{-1}(y − x): y ∈ F} | F_i | 44 |
| 35 | unlabelled | blow-up limit | lim_{ρ↓0} (F_i)_{x,ρ} = H_i, an open half-space (De Giorgi) | H_i | 44 |
| 36 | unlabelled | blow-up of union | lim ∫_{F_{x,ρ}} f dL² = lim ∫_{(F1)_{x,ρ}} f dL² + lim ∫_{(F2)_{x,ρ}} f dL² = 2 ∫_{R²} f dL² | f | 44 |
| 37 | unlabelled | contradiction step | ∫_{F_{x,ρ}} f dL² > ∫_{R²} f dL² for some ρ > 0 (absurd) | f | 45 |
| 38 | unlabelled | complementary half-planes | lim_{ρ↓0} F_{x,ρ} = R², so x ∉ ∂*F (De Giorgi) | — | 45 |
| 39 | unlabelled (Lemma 5.3 (ii) and (iii)) | exact set identity | ∂*F ⊂ M − N and M − N ⊂ ∂*F, H¹-a.e., with M = ∂*F1 ∪ ∂*F2, N = ∂*F1 ∩ ∂*F2; H¹(∂*F − M) = 0 | M, N | 45 |
| 40 | unlabelled | η_F as a limit | η_F(x) = lim_{ρ↓0} ∫_{B_ρ(x)} Dχ_F dL² / μ_F(B_ρ(x)) = lim_{ρ↓0} (1/2ρ) ∫_{B_ρ(x)} Dχ_F dL² / Θ(H¹,∂*F,x) | η_F, μ_F | 45 |
| 41 | unlabelled | density of ∂*F | Θ(H¹,∂*F,x) = lim_{ρ↓0} (1/2ρ) μ_F(B_ρ(x)) = 1 | Θ | 45 |
| 42 | unlabelled | Dχ_F splits | lim (1/2ρ) ∫ Dχ_F dL² = lim (1/2ρ) ∫ Dχ_{F1} dL² = η_{F1}(x), using Dχ_F = Dχ_{F1} + Dχ_{F2} | η_{F1} | 45 |
| 43 | Lemma 5.4 | multiplicity and length | for H¹-a.e. x ∈ Γ*, x lies in exactly two ∂*U_i; H¹⌊Γ* = ½ Σ_i H¹⌊(R ∩ ∂*U_i); H¹(Γ*) = ½ Σ_i M_R(∂U_i) | Γ* | 45 |
| 44 | unlabelled (Lemma 5.4 proof) | boundary of complement | R ∩ ∂*U = ∪_{j≠i}(R ∩ ∂*U_j) − {y: y ∈ (∂*U_j) ∩ (∂*U_k) ∩ R, j,k ≠ i} = {y: y ∈ R ∩ ∂*U_j for some unique j ≠ i}, H¹-a.e. | U = ∪_{j≠i} U_j | 46 |
| 45 | unlabelled (Lemma 5.4 proof) | identity used in (a) | R ∩ ∂*U_i = R ∩ ∂*U, H¹-a.e. | — | 46 |
| 46 | unlabelled (Lemma 5.4 (b) proof) | density of the sum | μ = H¹⌊Γ*, μ_i = H¹⌊(R ∩ ∂*U_i); D_μ Σ_i μ_i(x) = lim_{ρ↓0} Σ_i μ_i(B_ρ(x)) / μ(B_ρ(x)) = Σ_i Θ(μ_i,x) / Θ(μ,x) = 2, H¹-a.e. | μ, μ_i | 46 |
| 47 | Lemma 5.5 | generalized inward curvature | κ = −(1/ν0) Σ_{i=1}^n (g − a_i)² η_i, with η_i zero on Γ* − ∂*U_i | κ, η_i | 46 |
| 48 | Lemma 5.5 (a) | first variation identity | ∫_{Γ*} (t′·DX·t) dH¹ = −∫_{Γ*} κ·X dH¹, for C¹ X on R̄ tangent to ∂R along ∂R | X, t | 46 |
| 49 | Lemma 5.5 weight | density weight ε(x) | ε(x) = 1 for x ∈ R; 2 for x ∈ ∂R not a corner; 4 for x a corner of R̄ | ε | 46 |
| 50 | Lemma 5.5 (proof) | energy with Γ* | E_n = ν0 H¹(Γ*) + Σ_i ∫_{U_i}(g − a_i)² dL² | — | 47 |
| 51 | Lemma 5.5 (proof) | standard variation | δ_X H¹(Γ*) = ∫_{Γ*} (t′·DX·t) dH¹ | X | 47 |
| 52 | Lemma 5.5 (proof) | variation of a data term | δ_X ∫_{U_i}(g − a_i)² dL² = ∫_{U_i} div((g − a_i)² X) dL² = −∫_{∂*U_i} (g − a_i)² (η_i · X) dH¹ (De Giorgi) | X | 47 |
| 53 | Lemma 5.5 (proof) | Euler–Lagrange | 0 = ν0 ∫_{Γ*}(t′·DX·t) dH¹ − Σ_i ∫_{∂*U_i} (g − a_i)² (η_i·X) dH¹ = ν0 [∫(t′·DX·t) dH¹ + ∫ κ·X dH¹] | ν0, κ | 47 |
| 54 | Lemma 5.5 (b) | density and semicontinuity | Θ(H¹,Γ*,x) exists for all x ∈ Γ, εΘ ≥ 1, and is upper semicontinuous (text statement) | ε | 47 |
| 55 | Lemma 5.5 (b) proof | reflected density | Θ(H¹,Γ^{#*},x) = ε(x) Θ(H¹,Γ*,x) for x ∈ R# ∩ R̄ (text) | Γ^{#*} | 47 |
| 56 | Lemma 5.5 (c) | Γ = Γ* a.e. | Γ = Γ* H¹-a.e., so ½ Σ_i M_R(∂U_i) = H¹(Γ) | Γ | 47 |
| 57 | Lemma 5.5 (d) | one set per component | V_α = U_{i(α)} ∩ V_α for exactly one i(α) (constancy theorem) (text) | V_α | 47 |
| 58 | unlabelled | regular set | Γ_reg = {x ∈ Γ: εΘ(H¹,Γ,x) = 1} | Γ_reg | 48 |
| 59 | unlabelled | singular set | Γ_sing = {x ∈ Γ: εΘ(H¹,Γ,x) > 1} | Γ_sing | 48 |
| 60 | Lemma 5.6 (proof) | scaling | f_k(y) = ρ_k^{-1}(y − x), so S_{x,ρ_k} = f_k(S) | f_k, ρ_k | 48 |
| 61 | Lemma 5.6 (proof) | compactness | for ρ_k ↓ 0 there are a subsequence ρ_{k(j)} ↓ 0 and Cacciopoli sets V_i with (U_i)_{x,ρ_{k(j)}} → V_i in L¹(R²) (Theorem 6.3 of [13]) | V_i | 48 |
| 62 | Lemma 5.6 (a) | convergence of blow-up curves | ∫_{(Γ_{x,ρ_k})} f dH¹ → ∫_{N*} f dH¹, for f ∈ L¹(R²) with compact support; N* = ∪_i ∂*V_i | N* | 48 |
| 63 | Lemma 5.6 (b) | stationarity | ∫_{N*} (t′_{N*}·DX·t_{N*}) dH¹ = 0 for C¹ X with compact support | N* | 48 |
| 64 | Lemma 5.6 (proof) | two liminf/limsup bounds | (i) H¹(N* ∩ W) ≤ liminf_k H¹(f_k(Γ) ∩ W) for open W; (ii) H¹(N* ∩ K) ≥ limsup_k H¹(f_k(Γ) ∩ K) for compact K | W, K | 48 |
| 65 | Lemma 5.6 (c)–(e) | rays, half-integer density, balance | (c) N a finite union of rays; (d) Θ(H¹,Γ,x) ∈ ½Z; (e) Σ t_i = 0 over unit tangents of the rays pointing away from the origin | t_i | 48 |
| 66 | Lemma 5.6 (boundary case) | reflected statement | for x ∈ Γ ∩ ∂R, ε(x)Θ(H¹,Γ,x) ∈ ½Z, and Σ t_i is normal to the edge (text) | ε | 48 |
| 67 | Lemma 5.6 (proof) | boundary of the blow-up | ∂f_k(U_i) → ∂V_i, and M_W(∂V_i) ≤ liminf_k M_W(f_k(U_i)) for all open W | W | 49 |
| 68 | Lemma 5.6 (proof) | cut-off | φ: R² → [0,1] smooth, φ ≡ 1 on K, supp φ ⊂ {y: dist(y,K) < ε} | φ, K, ε | 49 |
| 69 | Lemma 5.6 (proof) | support in blow-up domain | supp φ ⊂ f_k(R) for k ≥ k0 | k0 | 49 |
| 70 | Lemma 5.6 (proof) | level set and difference current | W_α = {y: φ(y) > α}; P_i^(k) = V_i⃗ − f_k(U_i)⃗ (difference of 2-currents) | W_α, P_i^(k) | 49 |
| 71 | Lemma 5.6 (proof) | vanishing of the difference | M_W(P_i^(k)) → 0 for all open W | P_i^(k) | 49 |
| 72 | Lemma 5.6 (proof) | slicing | ∂(P_i^(k) ⌊ W_α) = (∂P_i^(k)) ⌊ W_α + Q_i^(k), with supp Q_i^(k) ⊂ ∂W_α and lim_k M(Q_i^(k)) = 0 | Q_i^(k) | 49 |
| 73 | Lemma 5.6 (proof) | choice of α | M(∂f_k(U_i) ⌊ ∂W_α) = M(∂V_i ⌊ ∂W_α) = 0 for suitable α | α | 49 |
| 74 | Lemma 5.6 (proof) | modified decomposition | U_i^(k) ∩ f_k^{-1}(W_α) = f_k^{-1}(V_i); U_i^(k) ∩ (R − f_k^{-1}(W_α)) = U_i; equivalently U_i^(k)⃗ = U_i⃗ + f_k^{-1}(P_i^(k) ⌊ W_α) | U_i^(k) | 49 |
| 75 | Lemma 5.6 (proof) | boundary mass change | M(∂U_i^(k)) = M(∂U_i) + ρ_k [M_{W_α}(∂V_i) − M_{W_α}(∂f_k(U_i)) + M(Q_i^(k))] | ρ_k | 50 |
| 76 | Lemma 5.6 (proof) | data weight | ω_{i,k}(y) = (g(f_k^{-1}(y)) − a_i)² dx dy | ω_{i,k} | 50 |
| 77 | Lemma 5.6 (proof) | energy of modified decomposition | E_n({U^(k),a_i}) = E_n({U_i,a_i}) + ½ν0 ρ_k Σ_i [M_{W_α}(∂V_i) − M_{W_α}(∂f_k(U_i)) + M(Q_i^(k))] + ρ_k² Σ_i (P_i^(k) ⌊ W_α)(ω_{i,k}) | ν0, ρ_k | 50 |
| 78 | Lemma 5.6 (proof) | inequality from minimality | 0 ≤ H¹(N* ∩ W_α) − H¹(f_k(Γ) ∩ W_α) + Σ_i [½ M(Q_i^(k)) + (ρ_k/ν0)(P_i^(k) ⌊ W_α)(ω_{i,k})] | — | 50 |
| 79 | Lemma 5.6 (proof) | limit bounds | H¹(N* ∩ W_α) ≥ limsup H¹(f_k(Γ) ∩ W_α); H¹(N* ∩ {dist(y,K) < ε}) ≥ limsup H¹(f_k(Γ) ∩ K); letting ε ↓ 0, H¹(N* ∩ K) ≥ limsup H¹(f_k(Γ) ∩ K); so f_k(Γ) → N* | N* | 50 |
| 80 | Lemma 5.7 | finiteness of Γ_sing | Γ_sing is finite (statement, text) | Γ_sing | 51 |
| 81 | Lemma 5.7 (proof) | blow-up at singular points | ρ_k = |x_k − x|; ξ_k = ρ_k^{-1}(x_k − x) ∈ ∂B_1(0); Θ(H¹,N,ξ) ≥ limsup Θ(H¹,Γ_{x,ρ_k},ξ_k) ≥ 1½ | ξ, ξ_k | 51 |
| 82 | Lemma 5.7 (proof) | contradiction | Θ(H¹,N,y) = 1 for all y ∈ N − {0} (Lemma 5.6), so ξ ∈ N − {0} is impossible | — | 51 |
| 83 | Lemma 5.8 | regularity of the regular set | Γ_reg is C¹ (Allard, Theorem 24.2 of [13]) with curvature κ continuous, hence C² (text) | Γ_reg, κ | 51 |
| 84 | Theorem 5.2(c) key inequality | lower bound on boundary length | |R ∩ ∂W| ≥ min{πν0/(12|g|²max), width(R)} for each component W of R − Γ | W | 51 |
| 85 | Gauss–Bonnet (proof) | turning formula | 2π = Σ_i θ_i + ∫_γ κ·n | θ_i, γ | 51 |
| 86 | unlabelled (proof, text) | singular-point count | m ≤ 6 for the singular points on a component γ of ∂W lying wholly in R | m | 51 |
| 87 | unlabelled (proof, p. 52) | curvature bound | |κ| ≤ 4|g|²max/ν0, with θ_i = π/3 (text in the derivation) | κ | 52 |
| 88 | unlabelled (proof, p. 52) | singular-point bound | m ≤ 6 + (12/(πν0)) |g|²max |γ| < 7 | m, γ | 52 |
| 89 | unlabelled (proof, p. 52) | arc length | γ contains a C²-arc l of length ≥ (1/6)|γ| | l | 52 |
| 90 | unlabelled (proof, p. 52) | segmentation after the move | U_i′ = U_i − W′; U_j′ = U_j + W′; U_k′ = U_k for k ≠ i, j | W′ | 52 |
| 91 | unlabelled (proof, p. 52) | energy change | ΔE_n = E_n({U_i,a_i}) − E_n({U_i′,a_i}) ≥ ν0 l − 2|g|²max · area(W′) | ΔE_n | 52 |
| 92 | unlabelled (proof, p. 52) | isoperimetric step | area(W′) ≤ |γ|²/(4π) | W′ | 52 |
| 93 | unlabelled (proof, p. 52) | final lower bound | ΔE_n ≥ (1/6)ν0|γ| − (|g|²max/(2π))|γ|² ≥ (1/6)ν0|γ| [1 − (3|g|²max/(πν0))|γ|] > (1/6)ν0|γ|(3/4) > 0 | ΔE_n | 52 |
| 94 | Theorem 5.2(c) proof (p. 53) | energy bound | E_n({U,a}) = ½ν0 Σ_{W comp. of R−Γ} |R ∩ ∂W| + Σ_i ∫_{U_i}(g − a_i)² | W | 53 |
| 95 | unlabelled (p. 53) | comparison segmentation | E_n({U,a}) ≤ E_n({V,b}), with V_1 = R, b_1 = 0 and V_i = ∅ for i > 1 | V, b | 53 |
| 96 | unlabelled (p. 53) | energy bound | E_n({V,b}) ≤ |g|²max · area(R) | area(R) | 53 |
| 97 | unlabelled (p. 53) | component count | [number of components of R − Γ] ≤ (2/ν0)|g|²max area(R) / min{πν/(12|g|²max), width(R)} (printed with ν, not ν0, in the denominator) | — | 53 |
| 98 | unlabelled (Section 6 Lemma, hypothesis) | g_μ and h_Γ | ∇²g_μ = μ²(g_μ − g) in R, ∂g_μ/∂n = 0 on ∂R; f_Γ minimizes E(·,Γ); h_Γ = f_Γ − g_μ | g_μ, f_Γ, h_Γ | 53 |
| 99 | Section 6 Lemma | energy as a line integral | E(f_Γ,Γ) = E(g_μ,∅) − ∫_Γ [∂g_μ/∂n (h_Γ^+ − h_Γ^−) − ν] ds | ν, ± | 53 |
| 100 | Lemma proof (p. 54) | energy difference | E(f_Γ,Γ) − E(g_μ,φ) = ∬_{R−Γ}[μ²(f_Γ−g)² + ‖∇f_Γ‖²] + ν|Γ| − ∬_R[μ²(g_μ−g)² + ‖∇g_μ‖²] | — | 54 |
| 101 | Lemma proof (p. 54) | expansion in h | = ∬_{R−Γ}[2{μ²(g_μ−g) h_Γ + ∇g_μ·∇h_Γ} + {μ²h_Γ² + ‖∇h_Γ‖²}] + ν|Γ| | h_Γ | 54 |
| 102 | Lemma proof (p. 54) | Green's identity | = ∬_{R−Γ}[2h_Γ{μ²(g_μ−g) − ∇²g_μ} + h_Γ(μ²h_Γ − ∇²h_Γ)] − ∫_Γ [2 ∂g_μ/∂n (h^+ − h^−) + ∂h^+/∂n h^+ − ∂h^−/∂n h^− − ν] ds | — | 54 |
| 103 | Lemma proof (p. 54) | normal derivatives on Γ | ∂h^+/∂n = ∂h^−/∂n = −∂g_μ/∂n along Γ | — | 54 |
| 104 | Lemma proof (p. 54) | boundary-value problem for h | ∇²h = μ²h on R − Γ; ∂h/∂n = −∂g_μ/∂n along Γ ∪ ∂R. Γ minimizes E(f_Γ,Γ) iff it maximizes ∫_Γ [∂g_μ/∂n (h^+ − h^−) − ν] ds | h | 54 |
| 105 | Section 6 (text, p. 54) | size of h_Γ | sup_{P ∈ R} |h_Γ(P)| = O(1/μ) as μ → ∞ (proved in Appendix 2) | h_Γ | 54 |
| 106 | Myers-type expansion (Section 6, p. 55) | near-Γ asymptotic | h_Γ(r,s) = e^{−μr} / (μ√(1 − κ(s)r)) · (1 + κ(s)/(2μ)) ∂g/∂n(0,s) + O(μ^{−3}), for Γ of class C^{3,1} | r, s, κ | 55 |
| 107 | Myers conditions (p. 55) | properties of h_Γ for Γ the positive x-axis | (a) ∇²h_Γ = μ²h_Γ; (b) ∂h_Γ/∂n = 1 along Γ; (c) h_Γ(x,y) ≈ sgn(y) e^{−μy}/μ for x ≫ 0, |y| ≤ C; (d) h_Γ = O(e^{−μr}) if 0 < θ_0 ≤ θ ≤ 2π − θ_0 (four lines) | — | 55 |
| 108 | Myers formula (p. 55) | error-function closed form | g(x,y) = e^{−μy}/(μ√π) ∫_{−∞}^{Re[(1+i)√(μz)]} exp(−s²) ds | g | 55 |
| 109 | Myers difference (p. 55) | h for the half-line | h_Γ(x,y) = g(x,y) − g(x,−y) | h_Γ | 55 |
| 110 | unlabelled (p. 55) | energy functional at large μ | E∞(Γ) = ∫_Γ [ν∞ − (∂g/∂n)²] ds | ν∞ | 55 |
| 111 | unlabelled (p. 55) | rescaled coefficient | ν∞ = ½ μ ν | ν∞, μ, ν | 55 |
| 112 | Theorem 6.1 | large-μ expansion | as μ → ∞: E(f_Γ,Γ) = E(g_μ,∅) + (2/μ) E∞(Γ) + ‖g‖²_{2,∞,R} O(log μ/μ²), for g ∈ C^{1,1} and Γ a finite union of C^{1,1} arcs with Γ ∪ ∂R cusp-free | — | 55 |
| 113 | unlabelled (proof, p. 56) | Bessel representation | g_μ(P) = (μ²/2π) ∬_{R²} K0(μ|PQ|) g(Q) dQ, for all P ∈ R², with g reflected to R² | g_μ, K0 | 56 |
| 114 | Lemma (p. 56) | estimates on g_μ | for μ dist(P,∂R) ≥ 3 log(μ|∂R|): g_μ(P) = g(P) + ‖g‖O(μ^{−2}); ∇g_μ(P) = ∇g(P) + ‖g‖O(μ^{−1}); |∂²g_μ/∂x_i∂x_j|_P ≤ const ‖g‖_{2,∞,R} (1 ≤ i,j ≤ 2); ‖g_μ‖_{1,∞,R} ≤ const ‖g‖_{0,∞,R} (four lines) | — | 56 |
| 115 | unlabelled (p. 56) | moment bound | ∬_{R²} r^n K_i(μr) = 2π ∫_0^∞ r^{n+1}K_i(μr) dr = (2π/μ^{n+2}) ∫_0^∞ z^{n+1}K_i(z) dz = O(μ^{−(n+2)}), for i = 0, 1 | r, z | 56 |
| 116 | unlabelled (p. 56) | tail bound | ∬_{r ≥ d} K_i(μr) = 2π ∫_d^∞ r K_i(μr) dr = (2π/μ²) ∫_{μd}^∞ z K_i(z) dz ≤ (μd)^{1/2} e^{−μd} O(μ^{−2}) | d | 56 |
| 117 | unlabelled (p. 56) | far-field bound | the tail is O(μ^{−4}) if μd ≥ 3 log(μ|∂R|) (Lemma 3 of Appendix 3) | — | 56 |
| 118 | unlabelled (p. 57) | normalization | (μ²/2π) ∬ K0(μr) = 1 | — | 57 |
| 119 | unlabelled (p. 57) | difference of g_μ and g | g_μ(P) − g(P) = (μ²/2π) ∬ K0(μr) [g(Q) − g(P)] | — | 57 |
| 120 | unlabelled (p. 57) | disc estimate | \|∬_{U_d} K0(μr)[g(Q) − g(P)]\| ≤ \|∬_{U_d} K0(μr)[∂g/∂x|_P x + ∂g/∂y|_P y + ‖g‖O(r²)]\| ≤ ‖g‖_{2,∞,R} O(μ^{−4}) | U_d | 57 |
| 121 | unlabelled (p. 57) | far-field estimate | \|∬_{R²−U_d} K0(μr)[g(Q) − g(P)]\| ≤ ‖g‖_{0,∞,R} O(μ^{−4}) | U_d | 57 |
| 122 | unlabelled (p. 57) | gradient difference | ∇g_μ(P) − ∇g(P) = (μ²/2π) ∬ [∇_P K0(μr) g(Q) − K0(μr) ∇g(P)] = (μ²/2π) ∬ [−∇_Q K0(μr) g(Q) − K0(μr) ∇g(P)] | — | 57 |
| 123 | unlabelled (p. 57) | Green's identity on U_d | \|∫_{U_d}[∇_Q K0(μr) g(Q) + K0(μr) ∇g(Q)]\| ≤ 2π K0(μd) ‖g‖_{0,∞,R} | U_d | 57 |
| 124 | unlabelled (p. 57) | gradient estimate | ≤ const (μd)^{−1/2} e^{−μd} ‖g‖_{0,∞,R} (Lemma 3, Appendix 3) ≤ ‖g‖_{0,∞,R} O(μ^{−3}) | d | 57 |

Equation rows: 124.

## Parameters

Constants given a value, or a structural coefficient, on these pages:

1. ν0 (symbol, no value; used in rows 13, 47, 53, 77, 84, 87, 93, 97). Page 41, 46, 47, 51 to 53.
2. ε(x) = 1, 2, 4 on R, on ∂R off corners, and at corners (row 49). Page 46.
3. ½ in ½ν0 M_R(∂U_i) (row 13). Page 41.
4. ½ in length(Γ) = ½ Σ M_R(∂F) (row 11). Page 40.
5. 2 in 2 length(Γ) + length(∂R) (row 10). Page 40.
6. 4 in M_{R#}(∂U_i#) = 4M_R(∂U_i) and E_n({U#,a}) = 4E_n({U,a}) (rows 26, 30). Page 43.
7. 12 and π in πν0/(12|g|²max) (row 84); 12/(πν0) in row 88. Pages 51, 52.
8. 4 in |κ| ≤ 4|g|²max/ν0 (row 87), with θ_i = π/3 (text, p. 52). Page 52.
9. 6 in m ≤ 6 (row 86) and 6 + ... < 7 (row 88). Pages 51, 52.
10. 1/6 in the C²-arc length fraction (row 89) and the lower bound (1/6)ν0|γ| (row 93). Page 52.
11. 4π in area(W′) ≤ |γ|²/(4π) (row 92). Page 52.
12. 2 in 2|g|²max · area(W′) (row 91). Page 52.
13. 3/4 in the final bracket (row 93), which holds under the assumed bound |γ| < πν0/(12|g|²max). Page 52.
14. 2/ν0 in the component bound (row 97). Page 53.
15. 3 in 3 log(μ|∂R|) (row 114, row 117). Page 56.
16. μ²/(2π) (normalization of K0 in g_μ, rows 113, 118). Page 56 to 57.
17. 1/(μ√π) in Myers' formula (row 108). Page 55.
18. ν∞ = ½μν (row 111), and the factor 2/μ in Theorem 6.1 (row 112). Page 55.

Counted: 18.

## Figures and tables

Figure 19 (p. 40): schematic of removable arcs γ1, γ2 in two regions. Schematic.
Figure 20 (p. 43): schematic of a segmentation reflected about a corner P into four copies R1 to R4 and R#. Schematic.
Figure 21 (p. 50): schematic of a modified decomposition U_i^(k) near a point x of Γ with three regions. Schematic.
Figure 22 (p. 52): schematic of the exterior angle θ_i convention. Schematic.

No table of parameters or data on these pages. Figures: 4. All four are schematics with no data.

## Simulations

None on these pages.

## Claims, predictions, limits

Stated by the authors on these pages:

- Theorem 5.2 (p. 41) with proof: a minimizer of E_n exists (a); minimizers have open U_i with finitely many components and piecewise C² boundary (b); min E_n stabilizes in n (c). Lemmas 5.6 to 5.8 supply the regularity of Γ used in (b) and (c).
- A bound on the number of components of R − Γ for a minimizer (p. 53), in terms of ν0, |g|max and area(R).
- The edge expansion in Theorem 6.1 (p. 55) under the hypotheses given; the O(log μ/μ²) remainder is stated, not derived on these pages.
- sup|h_Γ| = O(1/μ) (p. 54), stated with proof deferred to Appendix 2.
- Myers' closed form for Γ the positive x-axis (p. 55): the authors say it satisfies (a) and (d) for g and (b) and (c) for h_Γ. The text says "one can check" this, and the check is not on these pages.
- "Using this special h_Γ one should be able to construct good asymptotic approximations to the general h_Γ near crack-tips" (p. 55). This is a stated expectation, not a result.
- The authors say the asymptotic near singularities "seems harder" and that they "had to exclude cusps on Γ" (p. 54).

Limits stated: no closed form for h_Γ near a general crack-tip; the proof of the remainder in Theorem 6.1 is in Appendices 2 and 3, not in these pages. No numerical method is given.

## Relations

Works cited on these pages, as printed: [13] (Section 6 and Section 14 for De Giorgi's theorem and compactness; Theorems 4.7, 6.3, 17.8, 19.3, 24.2 and 40.6 of [13]; the existing note identifies [13] with Simon's Lectures on Geometric Measure Theory, 1983, which this segment does not state). [1] Almgren and Allard, the monotonicity formula (p. 47, Lemma 5.5 (b)). [14], Ch. 17 (Bessel functions of the second kind, p. 55). Lemma 3 of Appendix 3 (Bessel bounds, p. 56 to 57). Myers, John, the half-line formula (p. 55, credited to "John Myers" in the text). No contrasts with other works are drawn on these pages.

## Forward and backward references

Backward references from this segment:

- μ_F and η_F as used on p. 39 to 45 are defined in the text before p. 39 (per the existing whole-document note, p. 38). This was not re-checked against full_text, which does not index those symbols with the plain names.
- ν0 = ν/μ² is defined on p. 4 (per the existing note), outside this segment.
- Theorem 5.1 (rectangle, continuous g) is on p. 38, outside this segment; Theorem 5.2 is its relaxed form on p. 41.
- Figure 3 (coordinates r and s along Γ) is in Section 1, cited on p. 631 (PDF 55).
- Appendix 2 and Appendix 3 are cited for the O(1/μ) bound (p. 54) and for the expansion of h_Γ and the Bessel estimates (p. 55 to 57). Lemma 3 of Appendix 3 is cited on p. 56 and 57 and is on PDF page 94 (per the existing note).

Forward references from this segment: Theorem 6.1's expansion, with E∞ and ν∞ = ½μν, is the starting point for Section 6's Theorem 6.2 and Section 7's ODE (p. 61 onward, per the existing note). The text here does not state a further dependence on the regularity from Theorem 5.2 beyond the hypotheses of Theorem 6.1.

## Page log

page_view: p. 39 — PDF p. 39 (journal 615): F⃗(φ) = ∬_F φ, ∂F⃗, ∂F⃗(φ) = ∫⟨η_F,φ⟩dμ_F, ∂*F definition, S_{x,ρ}, De Giorgi (i) to (iii).
page_view: p. 40 — (iii) L² limit; (iv) current ∂(F⃗) = (∂*F)⃗; length(∂F) = M(∂F); length identities; Figure 19 (removable arcs).
page_view: p. 41 — Σ U_i = R; E_n({U_i,a_i}) definition; monotonicity in n; Theorem 5.2 (a), (b), (c).
page_view: p. 42 — proof of (a): limit of minimizing sequence, lower semicontinuity, a_i = mean of g, 0 ≤ a_i ≤ max|g|; Γ* = ∪ R ∩ ∂*U_i; reflection g* (four cases).
page_view: p. 43 — Figure 20 (reflected segmentation about corner P); R# decomposition; M_{R#}(∂U#) = 4M_R(∂U_i); E_n({U#,a}) = 4E_n({U,a}); minimality chain on R#.
page_view: p. 44 — Lemma 5.3 statement and proof start: ∂*F = ∂*F1 ∪ ∂*F2 − intersection; H¹ split; blow-up sets (F_i)_{x,ρ}; half-space limit; limit of union = 2∫f.
page_view: p. 45 — Lemma 5.3 (i) to (iii) completed (absurd inequality, complementary half-planes); η_F as limit of Dχ_F/μ_F; density = 1; Lemma 5.4 statement (a), (b), H¹(Γ*) = ½ Σ M_R(∂U_i).
page_view: p. 46 — Lemma 5.4 proof (R ∩ ∂*U_i = R ∩ ∂*U; unique j); density of Σμ_i = 2; Lemma 5.5 statement with κ = −(1/ν0) Σ(g − a_i)²η_i; (a) identity; ε(x) = 1, 2, 4.
page_view: p. 47 — Lemma 5.5 proof: E_n = ν0 H¹(Γ*) + Σ ∫(g − a_i)²; first variation; Euler–Lagrange identity 0 = ν0[∫(t′·DX·t) + ∫κ·X]; density and upper semicontinuity; reflected density ε Θ; (c), (d).
page_view: p. 48 — Γ_reg and Γ_sing definitions; Theorem 6.3 subsequence; Lemma 5.6 statement (a) to (e) and boundary case; proof start f_k(y) = ρ_k^{-1}(y − x) and bounds (i), (ii).
page_view: p. 49 — Lemma 5.6 proof: ∂f_k(U_i) → ∂V_i; cut-off φ; supp φ ⊂ f_k(R); W_α; P_i^(k); M_W(P) → 0; slicing; choice of α; modified decomposition U_i^(k).
page_view: p. 50 — Lemma 5.6 proof: Figure 21; boundary mass identity; energy identity for U^(k) with ω_{i,k}; minimality inequality; limit bounds; f_k(Γ) → N*.
page_view: p. 51 — Lemma 5.7 (Γ_sing finite, blow-up argument); Lemma 5.8 (C¹ by Allard, C² by elliptic regularity); Theorem 5.2 proof start: key inequality |R ∩ ∂W| ≥ min{πν0/12|g|²max, width(R)}; Gauss–Bonnet 2π = Σθ_i + ∫κ·n; m ≤ 6.
page_view: p. 52 — Figure 22 (exterior angle); |κ| ≤ 4|g|²max/ν0; m ≤ 6 + (12/πν0)|g|²max|γ| < 7; C²-arc of length ≥ |γ|/6; segmentation move U_i′, U_j′; ΔE_n ≥ (1/6)ν0|γ|(3/4) > 0.
page_view: p. 53 — component count (second case: reflection construction, ∂W# contains a loop); E_n bound ≤ |g|²max area(R); the component count bound with min{πν/12|g|²max, width(R)}; Section 6 heading; the Section 6 Lemma (E(f_Γ,Γ) = E(g_μ,∅) − ∫[...]).
page_view: p. 54 — Lemma proof: E(f_Γ,Γ) − E(g_μ,φ) expansion; Green's identity; normal derivatives ∂h±/∂n = −∂g_μ/∂n; maximization statement; h BVP; sup|h_Γ| = O(1/μ) (Appendix 2).
page_view: p. 55 — Myers-type expansion for h_Γ (C^{3,1}); Myers conditions (a) to (d); Myers' error-function formula for g; h_Γ = g(x,y) − g(x,−y); E∞(Γ); ν∞ = ½μν; Theorem 6.1 with hypotheses.
page_view: p. 56 — Proof of Theorem 6.1: g_μ Bessel representation with K0; Lemma with estimates for g_μ, ∇g_μ, second derivatives and the L¹ norm; moment bound for K_i; tail bound for K_i outside a disc of radius d; O(1/μ⁴) for μd ≥ 3 log(μ|∂R|).
page_view: p. 57 — normalization (μ²/2π)∬K0 = 1; g_μ − g on disc U_d and outside; gradient difference via Green's identity on U_d; Lemma 3 of Appendix 3; O(μ^{−3}) bound on the gradient difference.

Bibliography: none on pp. 39 to 57.

## Uncertain

- Row 97 and the p. 53 display print the denominator as πν/(12|g|²max) (with ν). The p. 51 display (row 84) and the text at p. 52 use ν0. Read as printed; the ν in row 97 may be a typesetting slip for ν0.
- Row 93: the bracket factor is read at 200 dpi as "1 − (3|g|²max/(πν0))|γ|". The 3/4 bound follows from the hypothesis |γ| < πν0/(12|g|²max) that the contradiction argument assumes. That the page uses this hypothesis here is inferred from the argument, not printed.
- Row 107 (c): the sign and the e^{−μy} factor are read as printed; the exponent is e^{−μy}/μ with sgn(y) in front.
- Row 108: the upper limit reads Re[(1+i)√(μz)] as on the page; z is not defined on pp. 55 and 56 or on any page of this segment.
- Row 106: the text states the expansion for Γ of class C^{3,1}; the theorem in row 112 needs C^{1,1}. Both hypotheses are as printed.
- The existing whole-document note (page log, p. 50) places the definition f_k(y) = ρ_k^{-1}(y − x) on p. 50. On the page image it is on p. 48 (journal 624). The Lemma 5.6 (i) and (ii) bounds are on p. 48, and the energy inequality that forces f_k(Γ) → N* is on p. 50. This segment's page log uses the image positions. The existing note was not edited.
- Figure 21 is on p. 50 (journal 626), as the existing note states.
- The existing note cites the Myers half-line formula at p. 55 as "John Myers"; the page credits John Myers, as this segment does.

## Segment check

Checked against the 200 dpi page images of PDF pages 39 to 57 by a second reader, who did not write the note.

Counted. Displayed equations per page as the note assigns them: p. 39: 6; p. 40: 5; p. 41: 6; p. 42: 8; p. 43: 6; p. 44: 5; p. 45: 7; p. 46: 6; p. 47: 8; p. 48: 9; p. 49: 8; p. 50: 5; p. 51: 7; p. 52: 7; p. 53: 6; p. 54: 6; p. 55: 7; p. 56: 5; p. 57: 7. Total 124, which matches the 124 rows. Every display on each page is in the table. Four figures (19 to 22). No parameter table, no data table, no simulation. The printed headings (Section 5 continuation, Theorem 5.2, Lemmas 5.3 to 5.8, Section 6, the unnumbered Section 6 lemma, Theorem 6.1) all appear on the stated pages.

Added. Nothing. No equation, figure, parameter or heading was missing.

Corrected. Nothing. Items checked against the image include rows 3, 4, 6 to 11, 13, 25 to 49, 52, 53, 70 to 93, 99 to 104, 106 to 124; parameters ½ (row 13), ε = 1, 2, 4 (row 49), 2/ν0 (row 97), 12/(πν0) (row 88), 1/6 (row 89), 4π (row 92), 3/4 (row 93), 3 log(μ|∂R|) (row 114), μ²/2π (row 113), 1/(μ√π) (row 108), ν∞ = ½μν (row 111); figures 19 (p. 40), 20 (p. 43), 21 (p. 50), 22 (p. 52).

Still open, as the note already says. The denominator in row 97 and the p. 53 display is printed as πν with no visible subscript on the page image, so the ν versus ν0 flag stands. The 3/4 bound in row 93 depends on a hypothesis the page does not print. The existing whole-document note puts the definition of f_k on p. 50; on the page image it is on p. 48, as the page log here says.

Page log. All 19 pages, 39 to 57, have a line. None missing.
