# Segment 2 of 6 (PDF pp. 20 to 38), Mumford and Shah 1989, tumbler 1.12.565

## Scope

PDF pages 20 to 38 (journal pp. 596 to 614). Section 5 begins on p. 37; no bibliography falls in this segment. Printed headings in range: the unnumbered continuation of Section 1 (corner cutting, p. 20 to 22), Theorem 2.1 (p. 23), "3. Cuspidal Crack Tips" (p. 24), "4. Approximation when μ is Small" (p. 33), "5. Existence of Solutions when μ = 0" (p. 37, first paragraph on p. 38).

This part of the paper proves the local vertex structure of a minimizing edge set Γ (corners, triple points, crack-tips and boundary contacts, pp. 20 to 23). It then argues that crack-tips should be cusped and checks by explicit construction that a cusped crack-tip is consistent with the edge equations (pp. 24 to 32), derives the crack-tip variation (Griffiths-type law), gives two-sided energy bounds for small μ (pp. 33 to 36), and opens the existence proof for the μ = 0 functional on a rectangle (pp. 37 to 38).

## Content by section

**Section 1, continued: corners, boundary contacts and triple points (pp. 20 to 22).** Corner cutting (p. 20): η is 0 on x²+y² ≤ ½ and 1 on x²+y² ≥ 1, and η_U is η adapted to a disc U of radius ε at P. The cut shrinks U+ and expands U− and changes E by at most c1 ε² (p. 20). Figure 11 (p. 21) shows the isosceles-triangle replacement at the apex: the length term drops by order ε while terms 1 and 2 rise by ε² and ε^{2π/α−}; the authors conclude E decreases for small ε. Boundary contact (p. 21, Figure 12): at a minimum, an arc meeting ∂R meets it perpendicularly, by the same cutting argument applied in the half-disc. Triple points (p. 21 to 22, Figure 13): at a minimum the three angles are 2π/3; a non-120° triple point is replaced by three straight segments of total length 2 sin(½α_jk + π/6)·ε, which is less than 2ε when α_jk < 2π/3. Four-fold points are split into two triple points (p. 22, Figure 14, p. 23). Cuspidal corners (arcs tangent at a point) are excluded by a separate argument (p. 22 to 23, Figure 15): one arc is cut off at its nearest point to the other, leaving a crack-tip, and the length decreases by order ε while terms 1 and 2 rise by c1 ε².

**Theorem 2.1 (p. 23).** If (f, Γ) minimizes E and Γ is a finite union of simple C^{1,1} curves meeting ∂R and each other only at endpoints, then the only vertices of Γ are (a) boundary points where one arc meets ∂R perpendicularly, (b) triple points with angles 2π/3, and (c) crack-tips where an arc ends and meets nothing (p. 24, list at top of page).

**Section 3, Cuspidal crack tips (pp. 24 to 33).** Heuristics (p. 24, Figure 16): for a g that has a large gradient in strip A and small gradient in strips B and C (g = 0, 1/2, 1 regions), the minimizing Γ runs along A and ends at a crack-tip; if ‖∇g‖ is larger in B than C, the tip bends into B. The edge balance (*) is printed on p. 24 as [(f+ − g)² + ‖∇f+‖²] − [μ²(f− − g)² + ‖∇f−‖²] = ν·curv(Γ). Near a crack-tip ‖∇f±‖² grows like 1/r and f± = ±c Re√z + b·x + ... (p. 25), so the balance forces curv(Γ) to blow up like r^{-1/2} unless the arc is cusped, y = c x^{3/2} + ..., with curv(Γ) = 3c/(4√x) + ... (p. 25). Section 3 then works backwards (pp. 25 to 27): start from Γ: y = x^{3/2} + λ1 x² + λ2 x^{5/2}, x ≥ 0 (p. 25, step i); choose f = f_sing + f_smooth with f_sing given by the formula in Equations below (p. 25, step ii); choose g = f_smooth − μ^{-2}∇²f_smooth so that Δf = μ²(f − g) (p. 26, step iii); require ∂f/∂n|Γ = 0 and the balance (b′) (p. 26). The cusp coefficients are fixed by the requirement that the √x terms cancel: λ1 = 3/π, α = 3(1 + π²/16)π^{3/2}/μ (p. 27). The leading term of f_smooth is 3√(πν)/16 · x + √(μν/π) · y (p. 27), and the text says the remaining constants are messy and not written out (p. 26). The construction solves a system of PDEs for f_smooth by power-series in x and y, with f_smooth^(0) extended by (y² − x³)·(f1 + y f2) + (y² − x³)²·(f3 + y f4) (p. 27). The authors state that a Griffiths-type crack-tip condition is the analogue of Griffith's law of cracks, with equality rather than inequality because cracks can be sewn back (p. 27 to 28).

**Theorem 3.1 (p. 28).** Let (f, Γ) be a critical point of E and let Γ include an arc ending at P of the form y = a x^{3/2} + g(x), g ∈ C², g(0) = g′(0) = 0. If near P f(x, y) = a0 + a1 Re√(x + iy) + ..., then π a1² = 2ν.

**Crack-tip first variation (pp. 28 to 33).** The first variation uses a C^∞ vector field X on R tangent to ∂R and its flow Φ_t. The authors write δ_X E = μ² ∫∫ Xf·(f − g) lim ... with three terms T1, T2, T3 (pp. 28 to 29). Lemma 3.2 (p. 29): near a crack-tip, |h_t(x, y)| ≤ C/√d, with d the distance to the line {Φ_t(P)}. The T1 limit is ∫∫ Xf·(2f − 2g) (p. 29), and T1 equals ∫_Γ (f+ − f−)(f+ + f− − 2g) ds (p. 30). For T2 (p. 31) the crack-tip term reduces to ∫_{∂D_P} ‖∇f‖² cos(θ − θ0) r dθ with ‖∇f‖² = ¼ c_P²/r + o(r^{-1/2−ε}) (p. 31). With f = c_P Re√z + S_P, the crack-tip variation is δ_X E = Σ 2 lim ∫_{∂D_P(δ)} X(f) ∂f/∂n ds + ν(X_P · t_P) (p. 32). With X = α ∂/∂x + β ∂/∂y and X(f) = (c_P/2√r)(α cos(θ/2) + β sin(θ/2)) + o(r^{-ε}), the limit is lim ∫ X(f) ∂f/∂n ds = ¼ π c_P² α (p. 33). The variation sums to zero at all other singular points by the 120° balance (p. 32).

**Section 4, Approximation when μ is small (pp. 33 to 37).** For fixed Γ with components R_i of R − Γ, the authors define ḡ_Γ as the piecewise-constant mean of g and the isoperimetric constant h(W) = inf |γ| / min(|W1|, |W2|) (p. 33, Figure 18 shows a domain with zero isoperimetric constant on p. 34). λ_Γ = min_i h(R_i). Theorem 4.1 (p. 34): μ²{E0(Γ) − 4μ²/(λ_Γ² + 4μ²) ‖g‖²_{0,2,R}} ≤ E(f_Γ, Γ) ≤ μ² E0(Γ). The proof (pp. 34 to 35) uses Green's identity on each component W, Cheeger's inequality ‖∇u‖² ≥ ¼ h²(W)‖u‖² for mean-zero u (p. 34), and gives ‖f1‖ ≤ 4μ²/(λ² + 4μ²) ‖g1‖ and ‖∇f1‖ ≤ 2μ²/√(λ² + 4μ²) ‖g1‖ (p. 35). Theorem 4.2 (p. 36): (i) dE0(Γ_τφ)/dτ at τ = 0 equals ∫_Γ (ψ0 + ν0 κ) φ ds with ψ0 = (ḡ+ − ḡ−)(ḡ+ + ḡ− − 2g); (ii) |dE/dτ − μ² dE0/dτ| ≤ C_Γ μ⁴ ‖φ‖ ‖g‖². The proof of (ii) (pp. 36 to 37) needs W²_p regularity of the Neumann problem on R − Γ for 1 ≤ p < 4/3 (no cusps; Appendix 1), with constants C1, C2, C3 printed here but without values (p. 37); the energy-density bound is ∫_{∂W} |e1| ds ≤ C_Γ μ⁴ ‖g‖²_{0,∞,R}.

**Section 5, Existence when μ = 0 (pp. 37 to 38).** The authors set up the free-boundary problem as minimal or singular-soap-bubble type. The relaxed setting (p. 38): segmentations by Cacciopoli sets F with generalized boundary measure μ_F and generalized inward normal η_F. Theorem 5.1 (p. 38): for R an open rectangle, g continuous on R ∪ ∂R, and Γ ∪ ∂R a finite union of C^{1,1} arcs meeting only at endpoints, there exist f and Γ minimizing E0(f, Γ) = ∫∫_R (f − g)² + ν0·length(Γ). The text notes that the rectangle restriction is inessential (footnote 4). The proof strategy is to embed the problem in a larger class of Cacciopoli segmentations, show that a weak solution exists there, and argue that any weak solution must be of the restricted type of the original formulation.

## Architecture and mechanisms

No circuit or neural architecture. Mechanisms: the piecewise-smooth segmentation functional E(f, Γ); the edge balance and its μ-dependent variant; crack-tips as vertices with a Griffiths-type law; cusp ansatz built from hyperbolic terms sinh(μr), cosh(μr) (p. 25); corner cut-off η_U (p. 20); the Cheeger isoperimetric constant (p. 34); De Giorgi reduced boundary and Cacciopoli sets (p. 38).

## Equations

Rows give the equation as printed (transcribed from the image), and the page.

| Label as printed | What it defines | Equation transcribed | Variables | PDF page |
|---|---|---|---|---|
| unlabelled (Section 1, corner cut-off) | cut-off function on R² | η(x, y) = 1 if x² + y² ≥ 1; 0 if x² + y² ≤ ½ | x, y | 20 |
| unlabelled (Section 1, adapted cut-off) | η_U adapted to disc at P | η_U(x, y) = η((x − x(P))/ε, (y − y(P))/ε) | ε, P | 20 |
| unlabelled (Section 1, cut change, term 1) | change of first term under corner cut | ∫∫_{U−}(η_U f− − g)² − ∫∫_{U−}(f− − g)² ≤ c1 ε² | f−, g, ε | 20 |
| unlabelled (Section 1, cut change, term 2) | change of gradient term | ∫∫_{U−}‖∇(η_U f−)‖² − ∫∫_{U−}‖∇f−‖² = ∫∫_{U−} (f−)² ‖∇η_U‖² + 2η_U f− (∇η_U · ∇f−) | η_U, f− | 20 |
| unlabelled (Section 1, corner estimate) | corner behaviour used in cut | f− = O(r^{π/α−}), ‖∇f−‖ = O(r^{(π/α−) − 1}) | α−, r | 20 |
| unlabelled (Section 1, cut total) | bound on cut total | ≤ c3 ε^{2π/α−} | α− | 21 |
| unlabelled (Section 1, triple point replacement) | total length of three straight segments | 2 sin(½α_jk + π/6) · ε | α_jk, ε | 22 |
| unlabelled (Section 1, cusp-tip change) | change of length term when cusp is cut (Figure 15) | length decreases by order ε; estimate ∫∫ ... ≤ c1 ε² | ε | 23 |
| Theorem 2.1 (statement) | vertices of a minimizing Γ | (a) boundary perpendicular contacts; (b) triple points with angles 2π/3; (c) crack-tips | Γ, R | 23 (statement), 24 (list) |
| unlabelled (Section 2, corner estimate) | crack-tip estimates on f− | f− = f^{−1}(0) + O(√r) as printed (the value of f− at P; the superscript −1 is a misprint for −), ‖∇f−‖ = O(1/√r) | r | 23 |
| (*) (Section 3, first occurrence) | edge balance for crack-tip heuristic | [(f+ − g)² + ‖∇f+‖²] − [μ²(f− − g)² + ‖∇f−‖²] = ν·curv(Γ) | f±, g, μ, ν | 24 |
| unlabelled (Section 3, crack-tip expansion) | f near crack-tip | f± = ±c Re√z + b·x + ... | c, b, z | 25 |
| unlabelled (Section 3, gradient difference) | gradient difference near tip | ‖∇f+‖² − ‖∇f−‖² = 2bc/√r + ... | b, c, r | 25 |
| unlabelled (Section 3, cusp curve) | cusped crack-tip Γ | y = c x^{3/2} + ..., x ≥ 0 | c, x | 25 |
| unlabelled (Section 3, curvature) | curvature of cusp | curv(Γ) = y″/(1 + y′²)^{3/2} = 3c/(4√x) + ... | y, c, x | 25 |
| unlabelled (Section 3, Γ start) | start of construction | y = x^{3/2} + λ1 x² + λ2 x^{5/2}, x ≥ 0 | λ1, λ2 | 25 |
| unlabelled (Section 3, cusp ansatz) | f_sing | f_sing = 2√ν · sinh(μr)/(μ√(rπ)) · cos(½θ) + α√ν · [3μr cosh(μr) − 3 sinh(μr)]/(μ² r^{3/2}) · sin(3θ/2); ∇²f_sing = μ² f_sing | α, ν, μ, r, θ | 25 |
| unlabelled (Section 3, smooth part choice) | g in terms of f_smooth | g = f_smooth − μ^{-2} ∇² f_smooth; Δf = μ²(f − g) | f_smooth, g, μ | 26 |
| unlabelled (Section 3, leading term) | leading term of f | (2√ν/√π) √r cos(½θ) | ν, r, θ | 26 |
| (b′) (Section 3) | edge balance after substitution | 4μ^{-2} ∇²f_smooth · f_sing + 4 (∂f_smooth/∂t)(∂f_sing/∂t) = ν·curv(Γ) | f_smooth, f_sing, t, μ, ν | 26 |
| (a) (Section 3) | normal derivative condition | ∂f/∂n|Γ = 0 | f, n | 26 |
| unlabelled (Section 3, derivative expansions) | expansions along Γ | (1/√ν)(∂/∂n) f_sing = −√(1/π) − (3/2) λ1 √(x/π) + ... ; (1/√ν)(∂/∂t) f_sing = √(1/(πx)) − (3/4)√(x/π) + ... ; curv(Γ) = 3/(4√x) + 2λ1 + (15/4 λ2 − 81/32)√x + ... | λ1, λ2, x | 26 |
| unlabelled (Section 3, f_smooth derivative system) | the two PDEs to solve | (1/√ν) ∂f_smooth/∂n = √(1/π) + (3/2) λ1 √(x/π) + ... ; (4μ^{-2}/ν) ∇²f_smooth (2√ν x/√π + ...) + (4/ν) ∂f_smooth/∂t (√(ν/π) + ...) = 3/4 + 2λ1 √x + ... | λ1, x, μ, ν | 27 |
| unlabelled (Section 3, leading f_smooth) | leading terms | f_smooth = (3√(πν)/16) x + √(μν/π) y + higher order | x, y, μ, ν | 27 |
| unlabelled (Section 3, cusp constants) | constants fixed by cancellation of √x terms | λ1 = 3/π; α = 3(1 + π²/16)/μ · π^{3/2} | λ1, α, μ | 27 |
| unlabelled (Section 3, f_smooth factorisation) | iterative form | f_smooth = f^(0)_smooth + (y² − x³)(f1(x) + y f2(x)) + (y² − x³)²(f3(x) + y f4(x)) | f_i | 27 |
| unlabelled (Section 3, f1, f2 division) | solve for f1, f2 | f1(x) + (x^{3/2} + λ1 x² + λ2 x^{5/2}) f2(x) = [√(1/π) + ... − (∂/∂n) f^(0)_smooth] / (∂/∂n)(y² − x³)|Γ | f1, f2 | 27 |
| Theorem 3.1 (statement and conclusion) | crack-tip law | f = a0 + a1 Re√(x + iy) + ... ⇒ π a1² = 2ν | a0, a1, ν | 28 |
| unlabelled (Section 3, first variation setup) | variation of E along X | δ_X E(f, Γ) = lim (1/t)[E(f∘Φ_t, Φ_t^{-1}(Γ)) − E(f, Γ)] | X, Φ_t | 28 |
| unlabelled (Section 3, T1 decomposition) | variation split into T1, T2, T3 | δ_X E = μ² lim ∫∫ ((f∘Φ_t − f)/t)(f∘Φ_t + f − 2g) + lim (1/t)[∫∫_{R−Φ_t^{-1}(Γ)} ‖∇(f∘Φ_t)‖² − ∫∫_{R−Γ} ‖∇f‖²] + ν lim (length Φ_t^{-1}Γ − length Γ)/t | X, Φ_t, μ, ν | 28 |
| unlabelled (Section 3, h_t) | band function | h_t = (f∘Φ_t − f)/t outside B_t; 0 inside | B_t | 29 |
| unlabelled (Lemma 3.2 bound) | h_t bound near crack-tip | \|h_t(x, y)\| ≤ C/√d, d = dist((x,y), {Φ_t(P)}) | d, C | 29 |
| unlabelled (Section 3, T1 limit) | limit of h_t against f∘Φ_t + f − 2g | lim ∫∫ h_t (f∘Φ_t + f − 2g) = ∫∫ Xf·(2f − 2g) | X, f, g | 29 |
| unlabelled (Section 3, T1 on Γ) | jump form | lim (1/t) ∫∫_{B_t} (f∘Φ_t − f)(f∘Φ_t + f − 2g) = ∫_Γ (f+ − f−)(f+ + f− − 2g) ds | f±, g | 30 |
| unlabelled (Section 3, h_t term in T2) | band term for gradient part | h_t(x, y) = (1/t)(‖∇f∘Φ_t‖² − ‖∇f‖²) outside D ∪ B_t; 0 inside | D, B_t | 31 |
| unlabelled (Section 3, T2 limit) | gradient limit | lim ∫∫ h_t = 2∫_{∂D} Xf (∂f/∂n) ds − 2∫∫_{R−D} Xf · Δf; lim (1/t)∫∫_{B_t − B_t∩D}(…) = ∫_{Γ−Γ∩D} (‖∇f+‖² − ‖∇f−‖²) ds | X, D | 31 |
| unlabelled (Section 3, crack-tip gradient expansion) | gradient near tip | ‖∇f‖² = ¼ c_P² (1/r) + S′_P, S′_P ∈ o(r^{−1/2−ε}) | c_P, r | 31 |
| unlabelled (Section 3, crack-tip variation) | δ_X E at crack-tips | δ_X E = Σ_P 2 lim_{δ→0} ∫_{∂D_P(δ)} X(f) (∂f/∂n) ds + ν(X_P · t_P) | X, c_P, t_P | 32 |
| unlabelled (Section 3, sum of singular terms) | balance at triple points and boundary contacts | Σ_β t_β = 0 at triple point with 120° angles; (X_Q · t_β) = 0 at boundary contact | t_β, X_Q | 32 |
| unlabelled (Section 3, X expansion) | local form of X(f) | X(f) = α (c_P/(2√r)) cos(½θ) + β (c_P/(2√r)) sin(½θ) + o(r^{−ε}); ∂f/∂n = (c_P/(2√r)) cos(½θ) + o(r^{−ε}) | α, β, c_P | 33 |
| unlabelled (Section 3, crack-tip limit) | value of the crack-tip integral | lim_{δ→0} ∫_{∂D_P} X(f) (∂f/∂n) ds = ¼ π c_P² α | c_P, α | 33 |
| unlabelled (Section 4, isoperimetric constant) | h(W) | h(W) = inf_γ |γ| / min(|W1|, |W2|) | γ, W1, W2 | 33 |
| unlabelled (Section 4, λ_Γ) | smallest isoperimetric constant | λ_Γ = min_i h(R_i) | R_i | 33 |
| unlabelled (Section 4, E0 and ν0) | piecewise-constant energy | E0(Γ) = ∫∫_R (g − ḡ_Γ)² dx dy + ν0 |Γ|, ν0 = ν/μ² | ḡ_Γ, ν0 | 34 |
| Theorem 4.1 | two-sided energy bound for small μ | μ² {E0(Γ) − 4μ²/(λ_Γ² + 4μ²) ‖g‖²_{0,2,R}} ≤ E(f_Γ, Γ) ≤ μ² E0(Γ) | λ_Γ, μ, ν0 | 34 |
| unlabelled (Section 4, Cheeger) | Cheeger lower bound | inf_{u≠0, ∫_W u = 0} ‖∇u‖²_{0,2,W}/‖u‖²_{0,2,W} ≥ ¼ h²(W) | h(W) | 34 |
| unlabelled (Section 4, (a)) | Green identity estimate | ‖∇f1‖²_{0,2,W} + μ² ‖f1‖²_{0,2,W} = μ² ∫_W f1 g1 ≤ μ² ‖f1‖ ‖g1‖ | f1, g1 | 34 |
| unlabelled (Section 4, (b)) | Cheeger consequence | ‖∇f1‖²_{0,2,W} ≥ ¼ h²(W) ‖f1‖² ≥ ¼ λ_Γ² ‖f1‖² ; ∫_W f1 = 0 | f1, λ_Γ | 35 |
| unlabelled (Section 4, f1 bounds) | sup bounds | ‖f1‖ ≤ 4μ²/(λ_Γ² + 4μ²) ‖g1‖; ‖∇f1‖ ≤ 2μ²/√(λ_Γ² + 4μ²) ‖g1‖ | f1, g1, λ_Γ, μ | 35 |
| unlabelled (Section 4, comparison) | energy of mean function | E(ḡ_Γ, Γ) − E(f_Γ, Γ) ≤ 4μ⁴ ‖g‖²_{0,2,R}/(λ_Γ² + 4μ²) | ḡ_Γ, f_Γ | 35 |
| Theorem 4.2 (i) | first variation of E0 | dE0(Γ_τφ)/dτ |_{τ=0} = ∫_Γ (ψ0 + ν0 κ) φ ds, ψ0 = (ḡ+ − ḡ−)(ḡ+ + ḡ− − 2g) | φ, κ, ḡ± | 36 |
| Theorem 4.2 (ii) | error of first variation | |dE(f_{Γ_τφ}, Γ_τφ)/dτ − μ² dE0(Γ_τφ)/dτ| ≤ C_Γ μ⁴ ‖φ‖_{0,∞,Γ} ‖g‖²_{0,∞,R} | C_Γ | 36 |
| unlabelled (Section 4, e1) | energy density difference | e1(Γ) = e(f_Γ) − e(ḡ_Γ) = μ²(f1² − 2 f1 g1) + ‖∇f1‖² | f1, g1 | 36 |
| unlabelled (Section 4, regularity) | W²_p estimate | ‖u‖_{2,p,R−Γ} ≤ C1 ‖v‖_{0,p,R−Γ}, 1 ≤ p < 4/3; ‖f1‖_{2,p,W} ≤ μ² C2 ‖g1‖_{0,2,W}; ‖f1‖_{1,2,∂W} ≤ C3 μ² ‖g1‖ | C1, C2, C3 | 37 |
| unlabelled (Section 4, energy-density bound) | bound on boundary integral | ∫_{∂W} |e1(Γ)| ds ≤ C_Γ μ⁴ ‖g‖²_{0,∞,R} | C_Γ | 37 |
| Theorem 5.1 functional | energy on rectangle | E0(f, Γ) = ∫∫_R (f − g)² dx dy + ν0 · length(Γ) | f, g, Γ, ν0 | 38 |

## Parameters

Printed values on pp. 20 to 38:
- λ1 = 3/π (p. 27; used in the √x cancellation for the cusp, where λ1 is the coefficient in Γ).
- α = 3(1 + π²/16)π^{3/2}/μ (p. 27; the cusp amplitude in f_sing, its formula on p. 25).
- Leading coefficient of f_smooth in x: 3√(πν)/16; in y: √(μν/π) (p. 27).
- Triple-point angle 2π/3 (pp. 22, 24, 32).
- Constant 1/16 in the cusp data (p. 27, inside α).
- Corner cut-off radii ½ and 1 (p. 20).
- Replacement factor π/6 in the triple-point length 2 sin(½α_jk + π/6)·ε (p. 22).
- Theorem 4.1 constant 4μ²/(λ_Γ² + 4μ²) and f1 bounds with 4μ² and 2μ² (pp. 34 to 35).
- Cheeger constant ¼ in ‖∇u‖² ≥ ¼ h²(W)‖u‖² (p. 34).
- Unvalued constants: c1, c2, c3, C_Γ, C1, C2, C3 (pp. 20 to 37, no values printed).

## Figures and tables

- Figure 11 (p. 21): isosceles-triangle corner cut, schematic.
- Figure 12 (p. 22): Γ meets ∂R at a perpendicular contact, schematic.
- Figure 13 (p. 22): triple-point modification, schematic.
- Figure 14 (p. 23): splitting a four-fold point into two triple points, schematic.
- Figure 15 (p. 23): eliminating a cuspidal corner by a crack-tip, schematic.
- Figure 16 (p. 24): image with g = 0, 1/2, 1 regions and strips A, B, C leading to a crack, schematic.
- Figure 17 (p. 30): the angle function θ1 − θ2 used in Lemma 3.2, schematic.
- Figure 18 (p. 34): a domain with zero isoperimetric constant, schematic.

No data, no simulations. No parameter table printed in this segment.

## Simulations

None in this segment.

## Claims, predictions, limits

Claimed: Theorem 2.1 (vertex classification); the edge balance (*) and its form (*)/(b′) with μ² on the f− term (p. 24, 26); crack-tip consistency of a cusped arc, by explicit construction (pp. 25 to 27), not a proof that minimizers have cusps; Theorem 3.1 (crack-tip law π a1² = 2ν, p. 28); the crack-tip first variation formula (p. 32 to 33); Theorem 4.1 two-sided energy bounds (p. 34); Theorem 4.2 first-variation bounds (p. 36); Theorem 5.1 existence of a minimizing pair for E0 on a rectangle (p. 38).

Stated limits: the cusp constants beyond λ1 and α are messy and not written out (p. 26); the existence proof for E0 uses Cacciopoli sets and the rectangle is a convenience (footnote 4, p. 38); Cuspidal corners are excluded by a separate argument whose details are not in this segment.

## Relations

Cited as printed within this segment: Griffith's law of cracks (cited as [12], p. 27, not in this segment); Simon's geometric measure theory book, with its section on Cacciopoli sets (cited as [13], p. 38); Cheeger's inequality (cited as [3], p. 34); the trace theorem (cited as [7], p. 37). Mentioned without citation: Plateau-type and singular soap bubble problems (p. 37 to 38).

## Forward and backward references

Forward: Theorem 3.1 and the crack-tip law are used in Section 3 onward; the cusp consistency conditions (*) and (b′) are restated later (full_text). Theorem 4.1 is used to bound E for small μ. The Appendix 1 regularity constants C1, C2, C3 are used in the proof of Theorem 4.2 (p. 37) and are cited as Appendix 1 H (full_text, Appendix 1). The Section 5 functional E0 is the μ = 0 limit of E (full_text). Backward: the corner expansion f = c r^{π/α} sin(π/α(θ − θ0)) + f̃ is taken from Kondratiev (Section 2, earlier pages, p. 19, outside this segment).

## Page log

page_view: p. 20 — η cut-off (0 on x²+y² ≤ ½, 1 on x²+y² ≥ 1); η_U adapted to disc of radius ε at P; first and second term change estimates with c1 ε².
page_view: p. 21 — Figure 11 (corner cut triangle); c2, c3 bounds; boundary perpendicular contact at minimum (Figure 12 reference).
page_view: p. 22 — Figure 12 (Γ meets ∂R); Figure 13 (triple point); replacement length 2 sin(½α_jk + π/6) ε; four-fold point splitting argument begins.
page_view: p. 23 — Figure 14 (four-fold point split); cuspidal corners excluded (Figure 15); Theorem 2.1 statement; f− = f−(0) + O(√r), ‖∇f−‖ = O(1/√r).
page_view: p. 24 — Figure 16 (image leading to crack, schematic); Theorem 2.1 list (a), (b), (c); Section 3 heuristics; edge balance (*) with μ² on f− term only; crack-tip expansion starts.
page_view: p. 25 — crack-tip expansion f± = ±c Re√z + b·x; curv(Γ) = y″/(1+y′²)^{3/2} = 3c/(4√x) + ...; cusp y = c x^{3/2}; Γ start y = x^{3/2} + λ1 x² + λ2 x^{5/2}; f_sing with cos(½θ) and sin(3θ/2) at 400 dpi crop.
page_view: p. 26 — choice g = f_smooth − μ^{-2}∇²f_smooth; Δf = μ²(f − g); leading term 2√ν/√π √r cos(½θ); (b′) balance; expansions of ∂f_sing/∂n, ∂f_sing/∂t, curv(Γ).
page_view: p. 27 — (a) and (b′) derivative systems; λ1 = 3/π; α = 3(1 + π²/16)/μ · π^{3/2}; leading f_smooth coefficients; f_smooth factorisation with f1 to f4; Griffith's law mention.
page_view: p. 28 — Theorem 3.1 statement and conclusion π a1² = 2ν; first variation setup with X and Φ_t.
page_view: p. 29 — T1 decomposition; h_t definition; Lemma 3.2 statement |h_t| ≤ C/√d and proof start; T1 limit ∫∫ Xf·(2f − 2g).
page_view: p. 30 — Figure 17 (θ1 − θ2); remainder S, ‖∇S‖ ∈ o(r^{−ε}); T1 on Γ: ∫_Γ (f+ − f−)(f+ + f− − 2g) ds.
page_view: p. 31 — h_t for T2; lim ∫∫ h_t = 2∫ Xf ∂f/∂n ds − 2∫∫ Xf Δf; gradient expansion ‖∇f‖² = ¼ c_P²/r + S′_P.
page_view: p. 32 — T3 term; δ_X E identity with crack-tip sum and ν(X_P · t_P); 120° triple point balance; boundary-contact vanishing.
page_view: p. 33 — X = α ∂/∂x + β ∂/∂y expansions; lim ∫ X(f) ∂f/∂n ds = ¼ π c_P² α; Section 4 heading; isoperimetric constant h(W); λ_Γ = min h(R_i).
page_view: p. 34 — Figure 18 (zero isoperimetric constant domain); E0 with ν0 = ν/μ²; Theorem 4.1 statement; proof start with Green identity and Cheeger inequality.
page_view: p. 35 — f1 bounds with 4μ²/(λ² + 4μ²) and 2μ²/√(λ² + 4μ²); ∫ f1 = 0; E(ḡ,Γ) − E(f_Γ,Γ) bound.
page_view: p. 36 — Theorem 4.2 (i) with ψ0 and κ; (ii) bound with C_Γ; e1 density; W¹ and Neumann problem setup.
page_view: p. 37 — W²_p regularity for 1 ≤ p < 4/3 with C1; C2, C3 bounds; energy-density bound ∫_{∂W}|e1| ≤ C_Γ μ⁴ ‖g‖²; Section 5 heading.
page_view: p. 38 — Theorem 5.1 statement with E0(f, Γ) and footnote 4; Cacciopoli set definitions; μ_F and η_F formulas.

Bibliography pages in this segment: none.

## Segment check

Counted on pp. 20 to 38: display equations in the image (about 45 numbered or displayed formulas, including the unlabelled ones in Sections 1, 3 and 4), Theorems 2.1, 3.1, 4.1, 4.2 and 5.1, and Lemma 3.2. Parameter values: λ1, α, the two leading coefficients of f_smooth, the 2π/3 triple-point angle, the Theorem 4.1 constant. Figures 11 to 18 (schematic, no data). The note's table already had a row for every formula I found; I did not find a missing equation, parameter, figure or heading.

Image-checked against the page: pp. 22 (triple-point length), 24 (balance (*), Figure 16, triple angle), 25 (curv(Γ), Γ start, f_sing), 26 (g choice, Δf, leading term, (b')), 27 (derivative expansions, λ1, α, leading f_smooth coefficients, f_smooth factorisation, f1 division), 28 (Theorem 3.1), 33 (X(f) expansion, crack-tip limit ¼πc_P²α, isoperimetric constant, λ_Γ), 34 (Figure 18, E0, Theorem 4.1, Green identity, Cheeger), 35 (f1 bounds, comparison), 36 (Theorem 4.2), 37 (regularity constants, energy-density bound, p < 4/3). Pages 20, 21, 23, 29, 30, 31, 32 and 38 were logged in the Page log but their display equations were checked against the text layer only; the T1 expression on p. 28 was the one checked there.

Corrected (old to new):
1. Section 3 f1 division row: numerator "√(1/(πx)) ..." to "√(1/π) + ...". The page prints no x under the root.
2. Section 3 first-variation row (p. 28): the gradient term carries its domain, "(1/t)[∫∫ ‖∇f∘Φ_t‖² − ∫∫ ‖∇f‖²]" to "(1/t)[∫∫_{R−Φ_t^{-1}(Γ)} ‖∇(f∘Φ_t)‖² − ∫∫_{R−Γ} ‖∇f‖²]".

Page log: a line exists for every page 20 to 38. No page was missing.

