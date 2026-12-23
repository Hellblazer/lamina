# Mumford and Shah (1989), segment 1 of 6: PDF pages 1 to 19 (paper pp. 577 to 595)

tumbler: 1.12.565, segment 1 of 6. Read from the 130 dpi page renders of every page, and from 200 dpi renders of pp. 580, 582, 584, 586, 587, 588, 589, 590, 592, 593, 594 and 595 where the displays are dense. Equations are transcribed from the images because the text layer of these pages is garbled.

## Scope

PDF pages 1 to 19, paper pages 577 to 595. The section headings printed on these pages are "1. Introduction and Outline" (p. 577) and "2. The First Variation" (p. 588). Sections 3 to 7 are announced in the introduction (pp. 582 to 583 and 588) but have no printed headings on these pages; their text begins at p. 584 (Sections 3 and 4), p. 586 (Sections 5 and 6) and p. 588 (Section 7 is named at the end of p. 588). Section 2 continues past p. 595.

The part is the opening of a paper that introduces three variational problems for segmenting an image g(x, y) on a planar domain R into smooth regions separated by edges Γ. Pages 577 to 579 motivate the segmentation problem from computer vision and define the functional E(f, Γ) with weights μ and ν. Pages 579 to 583 define the two limit functionals E0 (μ to 0) and E∞ (μ to ∞), state the outline of results, and begin the first variation of E in f and Γ. Pages 588 to 595 derive the Euler-Lagrange equations for f in the regions and for the edge curve, and begin the analysis of corners and crack-tips with the elliptic corner expansion of Kondratiev.

## Content by section

Introduction and Outline (pp. 577 to 584). The paper says it studies three functionals (p. 579). The general functional E(f, Γ) (p. 579) is a fidelity term μ² ∫∫(f − g)², a smoothness term ∫∫ |∇f|² over R − Γ, and an edge-length term ν|Γ|. The authors show that dropping any one term makes the infimum zero (p. 579), which is their argument that the three terms each matter. They interpret (f, Γ) as a cartoon of the image (pp. 579 to 580). They conjecture that E has a minimum over pairs (f, Γ) for all continuous g, with f differentiable on each region and Γ a finite set of C1 arcs (p. 580). They note the lattice version of the functional due to D. and S. Geman [6], studied by Blake and Zisserman [4] and J. Marroquin [10], and a link to a model of Gurtin [8] for freezing and melting contours (p. 580).

E0 (pp. 580 to 581). Restricting f to piecewise constants a_i and minimising over a_i gives a_i equal to the mean of g on R_i (p. 580). The resulting functional E0(Γ) is a Plateau-type length functional with an external pressure term that keeps regions from collapsing, which the authors liken to soap bubbles (p. 580). Using geometric measure theory, they state that for continuous g a minimiser of E0 exists among Γ made of finitely many singular points joined by finitely many C2 arcs (p. 580). On p. 581 the lattice case with f = ±1 reduces E0 to the Ising energy E0*(f) (p. 581).

E∞ (pp. 581 to 582). E∞(Γ) is a length functional with the normal derivative of g as weight, written as a Finsler-type metric ρ(dx, dy, x, y) on Γ (p. 581). The authors describe minimising E∞ as a generalised geodesic problem: short paths that cling to the steep parts of the graph of g, the way mountain goats do (p. 582). The expansion E(f, Γ) − E(g, φ) = 2εE∞(Γ) + O(ε²) with μ = 1/ε and ν = 2εν∞ (p. 582) is the basis for calling E∞ the natural limit of E as μ → ∞. They say minimising E∞ over all Γ is not well posed when |∇g|² > ν∞ on an open set, because E∞ tends to −∞ on level-curve families (p. 582). The restriction to a suitable class of Γ is expected to be well posed.

Section 2, The First Variation (pp. 588 to 595, on these pages). Fixing Γ, the minimiser f_Γ of E solves Δf = μ²(f − g) in each R_i with zero normal derivative on ∂R and on both sides of Γ (p. 583). The first variation of E with respect to a normal displacement a(x, y) of Γ is ∫_Γ a(e+ − e− + ν curv(Γ)) ds, so a minimising Γ satisfies e+ − e− + ν curv(Γ) = 0 (p. 583). The authors bound f_Γ between min g and max g (p. 583). At singular points they expect only triple points with 120° angles, crack-tips, and boundary points (p. 584, stated as a consequence of the bounds of Kondratiev and elementary comparison arguments). They note a difficulty: the minimiser might have nastier singular points than C2 arcs (p. 584).

Section 3, crack-tips and cusps (p. 584, the beginning). The authors compute the first variation at a C2 crack-tip under extension or truncation of Γ and say it gives an analogue of Griffiths' law of cracks in solid mechanics (p. 584). They then propose the cusp y = αx^{3/2} + φ(x), x ≥ 0, φ a C2 function, and give plausibility arguments that cusps occur at ends of minimising Γ (p. 584). They illustrate cusp-like sand spits with a satellite image of Cape Cod and Monomoy Island (Figure 4, p. 585).

Section 4, small μ (pp. 584 to 586). The isoperimetric constant λ_Γ is small only if a component W of R − Γ has a narrow neck (p. 584, Figure 5). The authors prove the two-sided bound μ²{E0(Γ) − (4μ²/(λ_Γ² + 4μ²)) ∫∫g²} ≤ E(f_Γ, Γ) ≤ μ²E0(Γ) (p. 584). They then compute the first variation of E0 and get the second-order equation (ḡ+ − ḡ−)(ḡ+ + ḡ− − 2g) + ν0 curv(Γ) = 0, where ḡ± are the means of g on the two sides of Γ (pp. 584 and 586).

Section 5, existence for E0 (p. 586). The authors state that min E0(Γ) exists for Γ a finite union of C2 arcs joining triple points or border points. Their method is to enlarge the class of admissible Γ until the compactness theorems of geometric measure theory apply (citing Simon [13]). The minimisation is moved to decompositions R = R1 ∪ ... ∪ Rn into Caccioppoli sets with the functional E_n({R_i}) (p. 586). They say that E_n attains its minimum, that at the minimum the R_i are open with piecewise C2 boundaries, and that as n increases the minimum eventually increases when all R_i have positive measure (p. 586). Caccioppoli boundaries are not fractals; their Hausdorff dimension is 1 (p. 586). They compare this with coastlines in Figure 6 (p. 587).

Section 6, large μ (pp. 586 to 588). Green's theorem lets E be written as an integral over Γ only, using g_μ and f_Γ, the solutions of Δg_μ = μ²(g_μ − g) with Neumann condition on ∂R and Δf_Γ = μ²(f_Γ − g) with Neumann condition on Γ ∪ ∂R (p. 586). For 1/μ small the authors prove the jump f+ − f− = (2/μ)∂g_μ/∂n + O(1/μ²), that f_Γ − g = O(1/μ) uniformly, and E(f_Γ, Γ) = E(g_μ, φ) + (2/μ)E∞(Γ) + O(log μ/μ²) (p. 587). The first variation of E∞ has the form in (p. 588) with ν∞ = ½μν. The equation involves ∇g, Δg and the Hessian H_g of g, and the unit tangent and normal of Γ. It is a second-order equation for Γ (p. 588). The author-stated treatment of its existence is deferred to a later paper (p. 588).

Section 7, the E∞ equation (p. 588). The equation resembles geodesics in a Lorentz metric. It has space-like solutions, which locally minimise E∞, and time-like solutions, which locally maximise E∞. General solutions switch between the two types, with cusps at the switch points (p. 588). Existence theorems are postponed (p. 588).

Notation (p. 588). The standard Sobolev-type norm ‖f‖_{k,p,D} and the classes C^k and C^{k,1} are defined (p. 588).

Appendix 1 (not in this segment) holds the regularity of f near Γ and at corners. The later pages of this part use it for C1 behaviour at simple boundary points (pp. 589, 592 and 594).

First variation in f (pp. 589 to 590). Integration by parts and Green's theorem give δE/δf = 2[μ² ∫∫ δf (f − g) + ∫∫ ∇δf · ∇f] and then ∫∫ δf (∇²f − μ²(f − g)) + ∫_B δf ∂f/∂n ds, where B is the whole boundary of R − Γ (pp. 589 to 590). Test functions give ∇²f = μ²(f − g) on R − Γ, and the normal derivative vanishes on ∂R and on both sides of each Γ arc (p. 590). The Green's function K(x, y; u, v) is C∞ off the diagonal and has the logarithmic singularity −(1/2π) log(μ√((x−u)² + (y−v)²)) (p. 590). For the whole plane K = (1/2π)K0(μ√((x−a)² + (y−v)²)), with K0 the modified Bessel function of the second kind (Whittaker and Watson [14], Section 17.71, pp. 373 to 374). K0 behaves like log(1/r) for small r and like √(π/2r)e^{−r} for large r (p. 590). Figure 7 plots K0 with its asymptotes (p. 591). Its Fourier transform is 1/(μ² + ξ² + η²) (p. 591).

First variation in Γ (pp. 591 to 594). A normal deformation y = h(x) + t·δh(x) of a simple point of Γ gives the change in E as a boundary integral with the jump of the energy density across Γ (pp. 591 to 593). The energy density is e(f; x, y) = μ²(f − g)² + |∇f|² (p. 593). The stationarity condition at a point of Γ is (***) e(f+) − e(f−) + ν curv(γα) = 0 (p. 593), with curvature curv(γα) = h''/(1 + h'²)^{3/2} (p. 593). The text notes that with f+ and f− fixed this is a second-order ODE for γα (p. 594).

Special points (p. 594 to 595). Four kinds are listed: points where Γ meets ∂R, corners, vertices with three or more arcs, and crack-tips (p. 594). At a corner of angle α the authors use the conformal map w = z^{π/α} to show f = r^{π/α} sin((π/α)θ) (p. 594). Its radial derivative blows up as r → 0 when α > π (p. 595). Kondratiev's result (p. 595, Appendix 1) gives f bounded everywhere, C1 at corners with 0 < α < π, and f = c r^{π/α} sin((π/α)(θ − θ0)) + f̃ with f̃ C1 for π < α ≤ 2π. The authors use this to begin a proof that a minimiser has no kinks, meaning no corners of angle other than π (p. 595, Figure 10). The argument is cut off at the end of this segment.

Bibliography. None of pages 1 to 19 is bibliography. The references are on p. 109 and are not in this segment.

## Architecture and mechanisms

This part introduces no circuit, cell or neural mechanism. The mechanisms are variational ones. The fidelity-smoothness-length functional E (p. 579) is weighted by μ and ν. Its two limits are E0 (p. 580) and E∞ (p. 581). A minimising Γ is characterised by a balance of energy densities across the edge plus curvature (p. 593). Corners are handled through the Kondratiev expansion (p. 595), and the lattice reduction gives the Ising energy (p. 581).

## Equations

Each row lists the label as printed (or "unlabelled" when the display has no label), what it defines, the transcription from the image, the variables, and the PDF page. The page is the PDF page, which is the paper page minus 576.

| # | Label | What it defines | Equation (from image) | Variables | PDF page |
|---|---|---|---|---|---|
| 0 | unlabelled | segmentation decomposition | R = R1 ∪ ··· ∪ Rn | R_i open regions covering R | 2 |
| 1 | unlabelled | functional E(f, Γ) | E(f,Γ) = μ² ∫∫_R (f−g)² dxdy + ∫∫_{R−Γ} ‖∇f‖² dxdy + ν\|Γ\| | μ, ν, f, g, Γ | 3 |
| 2 | unlabelled | decomposition of R | R = R1 ∪ ... ∪ Rn ∪ Γ | R_i disjoint open connected | 3 |
| 3 | unlabelled | E0 scaled | μ^{-2} E(f,Γ) = Σ_i ∫∫_{R_i} (g − a_i)² dxdy + ν0\|Γ\|, ν0 = ν/μ² | a_i constants | 4 |
| 4 | unlabelled | minimising constant | a_i = mean_{R_i}(g) = ∫∫_{R_i} g dxdy / area(R_i) | R_i | 4 |
| 5 | unlabelled | E0(Γ) | E0(Γ) = Σ_i ∫∫_{R_i} (g − mean_{R_i} g)² dxdy + ν0\|Γ\| | Γ | 4 |
| 6 | unlabelled | Ising energy | E0*(f) = Σ_{lattice (i,j)} (f(i,j) − g(i,j))² + ν0 Σ_{adjacent pairs} (f(i,j) − f(i',j'))² | f = ±1 on lattice | 5 |
| 7 | unlabelled | E∞(Γ) | E∞(Γ) = ∫_Γ [ν∞ − (∂g/∂n)²] ds | ν∞, ∂/∂n unit normal | 5 |
| 8 | unlabelled | E∞ as Finsler integral | E∞(Γ) = ∫_Γ ρ(dx, dy, x, y) | ρ 1-homogeneous | 5 |
| 9 | unlabelled | Finsler metric | ρ(dx,dy,x,y) = [ν∞(dx² + dy²) − (g_x dy − g_y dx)²] / √(dx² + dy²) | g_x, g_y partial derivatives | 5 |
| 10 | unlabelled | edge-adapted f near Γ | f(r,s) = g(r,s) + ε sgn(r) e^{−\|r\|/ε} (∂g/∂r)(0,s) | r, s curvilinear, ε infinitesimal | 6 |
| 11 | unlabelled | ε-expansion | E(f,Γ) − E(g,φ) = 2ε E∞(Γ) + O(ε²), with μ = 1/ε, ν = 2ε ν∞ | ε | 6 |
| 12 | unlabelled (two lines) | minimising f_Γ | Δf = μ²(f − g) in each R_i; ∂f/∂n = 0 on ∂R_i | f, g, R_i | 7 |
| 13 | unlabelled | reduced energy | E(f_Γ, Γ), the energy with f = f_Γ | f_Γ | 7 |
| 14 | unlabelled | first variation in Γ | δE/δX = ∫_Γ a (e+ − e− + ν curv(Γ)) ds | a normal speed | 7 |
| 15 | unlabelled | edge energy density | e± = μ²(f±_Γ − g)² + (df±_Γ/ds)² | f±_Γ boundary values | 7 |
| 16 | (*) | Euler-Lagrange in Γ | e+ − e− + ν curv(Γ) ≡ 0 | Γ | 7 |
| 17 | unlabelled | bound on f_Γ | min g ≤ f_Γ(P) ≤ max g | P in R | 7 |
| 18 | unlabelled | two-sided bound for small μ | μ²{E0(Γ) − (4μ²/(λ_Γ² + 4μ²)) ∫∫ g²} ≤ E(f_Γ, Γ) ≤ μ² E0(Γ) | λ_Γ isoperimetric | 8 |
| 19 | unlabelled | E0 variational equation | (ḡ+ − ḡ−)·(ḡ+ + ḡ− − 2g) + ν0 curv(Γ) ≡ 0 | ḡ± means on sides of Γ | 8 |
| 20 | unlabelled | cusp form | y = α x^{3/2} + φ(x), x ≥ 0 | α, φ C2 | 8 |
| 21 | unlabelled | E_n on decompositions | E_n({R_i}) = Σ_i ( ∫∫_{R_i} (g − mean g)² dxdy + ½ ν0 \|∂R_i\| ) | R_i Caccioppoli | 10 |
| 22 | unlabelled (four lines) | auxiliary solutions | Δg_μ = μ²(g_μ − g), ∂g_μ/∂n = 0 on ∂R; Δf_Γ = μ²(f_Γ − g), ∂f_Γ/∂n = 0 on Γ ∪ ∂R | g_μ, f_Γ | 10 |
| 23 | unlabelled | E on Γ only | E(f_Γ, Γ) = E(g_μ, φ) + ∫_Γ [ν − (∂g_μ/∂n)(f+_Γ − f−_Γ)] ds | ∂/∂n from − side to + side | 10 |
| 24 | unlabelled | jump across Γ | f+_Γ − f−_Γ = (2/μ) ∂g_μ/∂n + O(1/μ²) | μ large | 11 |
| 25 | unlabelled | uniform estimate | f_Γ − g = O(1/μ) on R | | 11 |
| 26 | unlabelled | E expansion for large μ | E(f_Γ, Γ) = E(g_μ, φ) + (2/μ) E∞(Γ) + O(log μ / μ²) | | 11 |
| 27 | unlabelled | first variation of E∞ | (n_Γ·∇g)·Δg + (t_Γ·∇g)·(t_Γ·H_g·n_Γ) + curv(Γ)·[½ν∞ + ½(n_Γ·∇g)² − (t_Γ·∇g)²] = 0 | H_g Hessian of g, t_Γ, n_Γ tangent and normal | 12 |
| 28 | unlabelled | Sobolev-type norm | ‖f‖_{k,p,D} = [Σ_{α,β≥0, α+β≤k} ∫∫_D |∂^{α+β}f/∂x^α∂y^β|^p dxdy]^{1/p} | k, p, D | 12 |
| 29 | unlabelled | E restated | E(f,Γ) = μ² ∫∫_R (f−g)² + ∫∫_{R−Γ} ‖∇f‖² + ν\|Γ\| | | 13 |
| 30 | unlabelled | expansion in f | E(f+tδf, Γ) − E(f,Γ) = t[μ² ∫∫ 2δf(f−g) + ∫∫ 2∇δf·∇f] + t²[μ² ∫∫ δf² + ∫∫ ‖∇δf‖²] | t small | 13 |
| 31 | unlabelled | first variation in f | δE/δf = 2[μ² ∫∫ δf (f − g) + ∫∫ ∇δf·∇f] | | 13 |
| 32 | unlabelled | integrated by parts | ½ δE/δf = μ² ∫∫ δf (f − g) − ∫∫ δf ∇²f + ∫_B δf (∂f/∂n) ds | B = ∂(R − Γ) | 13 |
| 33 | unlabelled | collected | ½ δE/δf = ∫∫ δf (∇²f − μ²(f − g)) + ∫_B δf (∂f/∂n) ds | | 13 |
| 34 | (*) | interior equation | ∇²f = μ²(f − g) on R − Γ | | 14 |
| 35 | (**) | boundary condition | ∂f/∂n = 0 on ∂R and on both sides γα± of each γα | | 14 |
| 36 | unlabelled | Green's function singularity | −(1/2π) log(μ√((x−u)² + (y−v)²)) | K(x,y;u,v) | 14 |
| 37 | unlabelled | solution by Green's function | f(x,y) = μ² ∫∫_{(u,v)∈R_i} K(x,y;u,v) g(u,v) du dv | R_i | 14 |
| 38 | unlabelled | free-space Green's function | K(x,y;u,v) = (1/2π) K0(μ√((x−a)² + (y−v)²)) | printed as "(x−a)" | 14 |
| 39 | unlabelled | ODE for K0 | K0'' + (1/r) K0' − K0 = 0 | r > 0 | 14 |
| 40 | unlabelled (two lines) | asymptotics of K0 | K0(r) ~ log(1/r) for r small; K0(r) ~ √(π/2r) e^{−r} for r large | | 14 |
| 41 | unlabelled | Fourier symbol | L(ξ, η) = 1/(μ² + ξ² + η²) | | 15 |
| 42 | unlabelled | deformed edge | y = h(x) + t·δh(x) | δh zero outside a neighbourhood | 15 |
| 43 | unlabelled | deformed Γ | Γ(t) = γα(t) ∪ ∪_{β≠α} γβ | | 15 |
| 44 | unlabelled | half-neighbourhoods | U+ = {(x,y) : y > h(x)} ∩ U; U− = {(x,y) : y < h(x)} ∩ U | | 15 |
| 45 | unlabelled | extended test function | f'(P) = f(P) if P ∉ U; extension of f+ if P ∈ U above γα(t); extension of f− if P ∈ U below γα(t) | | 16 |
| 46 | unlabelled (multi-line) | change in E under deformation | E(f', Γ(t)) − E(f, Γ) = μ² ∫∫_U [(f'−g)² − (f−g)²] + ∫∫_{U−Γ(t)} ‖∇f'‖² − ∫∫_{U−Γ} ‖∇f‖² + ν(\|γα(t)\| − \|γα\|), which becomes μ² ∫ (∫_{h}^{h+tδh} [(f−−g)² − (f+−g)²] dy) dx + ∫ (∫ [‖∇f−‖² − ‖∇f+‖²] dy) dx + ν ∫ [√(1+(h+tδh)'²) − √(1+h'²)] dx | | 16 |
| 47 | unlabelled | first variation in h | δE/δγ = μ² ∫[(f−−g)² − (f+−g)²]|_{y=h} δh dx + ∫[‖∇f−‖² − ‖∇f+‖²]|_{y=h} δh dx + ν ∫ h'/√(1+h'²) (δh)' dx | | 17 |
| 48 | unlabelled | curvature | curv(γα) at (x, h(x)) = h''(x)/(1 + h'(x)²)^{3/2} | curv > 0 convex upward | 17 |
| 49 | unlabelled | integrated form | δE/δγ = ∫_{γα} [(μ²(f−−g)² + ‖∇f−‖²) − (μ²(f+−g)² + ‖∇f+‖²)] δh/√(1+h'²) ds − ν curv(γα) | ds arc length | 17 |
| 50 | (***) | edge equilibrium | [μ²(f+−g)² + ‖∇f+‖²] − [μ²(f−−g)² + ‖∇f−‖²] + ν curv(γα) = 0 | along each γα | 17 |
| 51 | unlabelled | energy density | e(f; x, y) = μ²(f(x,y) − g(x,y))² + ‖∇f(x,y)‖² | | 17 |
| 52 | (***') | edge equilibrium in e | e(f+) − e(f−) + ν curv(γα) = 0 on γα | | 17 |
| 53 | unlabelled | corner solution | f(z) = Im(w) = r^{π/α} sin((π/α)θ), with w = z^{π/α} | z = r e^{iθ} | 18 |
| 53a | unlabelled (two lines) | harmonic condition on the corner model | ∇²f = 0 on R_1; ∂f/∂n = 0 on ∂R_1 | f real-valued on R_1 | 18 |
| 54 | unlabelled | radial derivative at corner | ∂f/∂r = (π/α) r^{π/α − 1} sin((π/α)θ) | | 19 |
| 55 | unlabelled | Kondratiev form | f = c r^{π/α} sin((π/α)(θ − θ0)) + f̃ | f̃ C1, c and θ0 constants | 19 |

Rows 12, 22, 28, 40 and 46 each stand for two or more lines of one printed display or one display with a defining clause.

## Parameters

Each row gives the symbol, its value or form as printed, the page, and where it is used.

1. μ (fidelity weight, scale parameter): no value given. Used in E (p. 579), in E0 (p. 580, μ → 0), in the large-μ expansion (pp. 582, 586 to 588).
2. ν (edge-length weight): no value given. Used in E (p. 579) and E∞ (p. 582).
3. ν0 = ν/μ²: definition (p. 580). Used in E0 and E_n (pp. 580, 586).
4. ν∞ = ½μν: definition (p. 588, after E∞ is introduced on p. 581). Used in E∞ (p. 581) and its equation (p. 588).
5. ε = 1/μ, with ν = 2εν∞ (p. 582). Used in the edge-adapted f (p. 582).
6. Triple-point angle 120° (p. 584, item (i)).
7. Cusp exponent 3/2 in y = αx^{3/2} + φ(x) (p. 584). α is a constant with no value given.
8. λ_Γ, isoperimetric constant, defined as the minimum of δ/min(A1, A2) over diagrams as in Figure 5 (p. 584). No value.
9. Green's function normalisation 1/(2π) (p. 590, two displays).
10. K0 asymptotics: log(1/r) for small r, √(π/2r) e^{−r} for large r (p. 590).
11. Corner angle α, with 0 < α < π (C1 corners, p. 595) and π < α ≤ 2π (singular corners, p. 595). The exponent π/α appears on pp. 594 and 595.
12. Kondratiev constants c and θ0 (p. 595). No values.
13. Fourier symbol 1/(μ² + ξ² + η²) (p. 591).
14. Norm index k ≥ 0, 1 ≤ p ≤ ∞, domain D (p. 588). Definition only.
15. The factor ½ in E_n, ½ν0|∂R_i| (p. 586), and the constants 2 in the expansions of pp. 582, 587 (2ε E∞ and (2/μ) E∞). Used in the energy expansions.

## Figures and tables

Figure 1 (p. 578): schematic of a 3D scene (pyramid O1 and box O2) and its image on a plane. Schematic.
Figure 2 (p. 581): continuous segmentation with boundary Γ and a lattice segmentation with f = ±1. Schematic.
Figure 3 (p. 582): curvilinear coordinates r and s along a curve. Schematic.
Figure 4 (p. 585): satellite image of Cape Cod and Monomoy Island with a coordinate grid. A photograph of real data, not a simulation.
Figure 5 (p. 585): two regions A1 and A2 with a neck of width δ, defining the isoperimetric constant. Schematic.
Figure 6 (p. 587): satellite image of a coastline with a coordinate grid. A photograph of real data, not a simulation.
Figure 7 (p. 591): graph of K0 and its asymptotes, axes marked 1, 2, 3. An analytic plot of a known function.
Figure 8 (p. 592): deformation of Γ, showing y = h + tδh and the neighbourhood U. Schematic.
Figure 9 (p. 594): straightening of a corner by the conformal map w = z^{π/α}. Schematic.
Figure 10 (p. 595): a corner in Γ with sectors U−, U+ and the arcs γi and γj. Schematic.

Tables: none on these pages.

Simulations: none on these pages. The paper reports no numerical experiments here.

## Claims, predictions, limits

The authors conjecture that E has a minimum over all pairs (f, Γ) for all continuous g (p. 580). They prove that E0 has a minimum for finite unions of C2 arcs under the geometric measure theory argument, which is given as a sketch in the outline and carried out in Section 5 (p. 586). They say that E∞ minimisation over all Γ is ill posed when |∇g|² > ν∞ on an open set (p. 582). The singularity classification of p. 584 holds only under the assumption that the minimiser's singular set is made of C2 arcs, and the authors say that this is unclear (p. 584). They argue that cusps occur at crack-tips of minimisers, but they give only plausibility arguments (p. 584). They say existence for the E∞ equation is left to a later paper (p. 588). The authors state that the Kondratiev expansion yields that f is bounded and C1 at corners with 0 < α < π (p. 595). The proof that minimisers have no kinks is started on p. 595 and not finished in this segment.

## Relations

The paper builds on the lattice functional of D. and S. Geman [6], studied by Blake and Zisserman [4] and J. Marroquin [10] (p. 580), and extends it to the continuum. It links to the freezing/melting contour model of M. Gurtin [8] (p. 580). E0 is a modification of the Plateau-problem functional length(Γ), with a pressure term added; the authors cite Allard and Almgren [1] for the uninteresting extrema of the unmodified problem (p. 580). The Ising model is linked to E0* (p. 581). The arguments use geometric measure theory from Simon [13] (p. 586) and Kondratiev's corner analysis [9] (pp. 583, 595). Grisvard [7] is cited for the corner theory (p. 583). The Green's function calculation follows Whittaker and Watson [14], Section 17.71, pp. 373 to 374 (p. 590). Griffiths' law of cracks, from solid mechanics, is named on p. 584 without a citation. Richardson's coastline data and Mandelbrot's fractals are named on p. 586 without citations. A preliminary version was submitted by invitation in 1986 to "Computer Vision 1988" (L. Erlbaum Press) and did not appear (footnote 1, p. 577). The Lorentz-metric geodesic analogy is stated on p. 588 without a citation.

## Forward and backward references

The symbols f, g, R, Γ, μ, ν and E are defined on pp. 578 to 579. The functional E is restated on p. 589 for the first-variation argument.

Appendix 1 is the regularity theory for f near Γ and at corners. The text uses it at pp. 583, 589 (footnotes 2 and 3), 590, 592, 593, 594 and 595. In full_text it appears at lines 328, 388, 440 and 469 of the text file (1.12.565.md), and the appendix itself is further down that file. Appendices 2 and 3, on the large-μ asymptotics, are referred to later in full_text (line 1686 onwards), and the section 6 argument of pp. 586 to 588 depends on them.

Sections 2 to 7 of the paper, and the later parts, depend on the equations set up here: the Euler-Lagrange equation for f (row 34 and 35), the edge equation (row 16 and 50) and the energy bounds of rows 18 and 26. Section 3 (crack-tips, cusps) uses the corner solution (rows 53 to 55) and the edge equation. Section 6 uses the Green's function (rows 36 to 37) and the auxiliary solutions g_μ and f_Γ (row 22). Section 7 uses the first-variation equation for E∞ (row 27).

## Page log

page_view: p. 1 (PDF 1). Title, authors, abstract-free opening of Section 1 and the start of the computer vision motivation, with the footnote on the 1986 submission.
page_view: p. 2 (PDF 2). Figure 1, the image of a 3D scene (schematic), and the segmentation problem statement.
page_view: p. 3 (PDF 3). Scope of segmentation applications, definition of the functional E(f, Γ) with its three terms, and the remarks about dropping terms.
page_view: p. 4 (PDF 4). Cartoon interpretation, conjecture on minimisers, lattice functional lineage, and the E0 definition with the mean minimiser.
page_view: p. 5 (PDF 5). Figure 2 (continuous vs discrete segmentation), E0* Ising form, and the E∞ definition with its Finsler metric.
page_view: p. 6 (PDF 6). Figure 3 (curvilinear coordinates), the generalised geodesic description of E∞, and the ε-expansion of E around g.
page_view: p. 7 (PDF 7). Minimising f_Γ equation, the first variation in Γ, the bound min g ≤ f_Γ ≤ max g, and the start of singular points.
page_view: p. 8 (PDF 8). The allowed singular points, the crack-tip and cusp discussion, Figure 4 reference, and the small-μ bound with the Ising and E0 variational equation.
page_view: p. 9 (PDF 9). Figure 4 (satellite image, Cape Cod) and Figure 5 (isoperimetric constant).
page_view: p. 10 (PDF 10). Caccioppoli decomposition E_n, the Section 5 and 6 outlines, and the large-μ reduction to Γ.
page_view: p. 11 (PDF 11). Figure 6 (coastline image) and the large-μ jump and expansion results.
page_view: p. 12 (PDF 12). First variation of E∞ with the Hessian equation, the Section 7 summary, the standard notation, and the start of Section 2.
page_view: p. 13 (PDF 13). Section 2 text, the first variation in f, and footnotes 2 and 3.
page_view: p. 14 (PDF 14). The Euler-Lagrange equation for f with boundary conditions, the Green's function, and the K0 formula with asymptotics.
page_view: p. 15 (PDF 15). Figure 7 (graph of K0), the Fourier representation, and the start of the variation in Γ with the deformation y = h + tδh.
page_view: p. 16 (PDF 16). Figure 8 (deformation of Γ), the extension f' of f across Γ, and the change in E under deformation.
page_view: p. 17 (PDF 17). The first variation in h, the curvature formula, and the edge equilibrium (***) with the energy density e.
page_view: p. 18 (PDF 18). Corners: the four special point types, the conformal map w = z^{π/α} and Figure 9.
page_view: p. 19 (PDF 19). The corner radial derivative, Kondratiev's expansion, the C1 and singular corner cases, and the start of the no-kinks argument with Figure 10.

Bibliography: none of PDF pp. 1 to 19 is bibliography. The bibliography is on PDF p. 109, outside this segment.

## Segment check

Counted: 57 displayed equations on PDF pp. 1 to 19, which is the 57 rows of the table above, rows 0 and 53a among them. Rows 0 and 53a are the displays the first pass left out: the segmentation decomposition R = R1 ∪ ··· ∪ Rn on p. 578 (PDF 2), and the harmonic corner model ∇²f = 0, ∂f/∂n = 0 on ∂R_1 on p. 594 (PDF 18). Both are added to the Equations table; the numbers 0 and 53a are kept so existing row references still resolve. Printed tables: none. Printed figures: Figures 1 to 10, all listed. Printed section headings: "1. Introduction and Outline" and "2. The First Variation", both listed.

Checked against the page images, 19 items: equation rows 0 to 5, 6, 7, 9, 10, 11, 14, 15, 17 to 28, 29 to 33, 34 to 41, 45 to 55 (more than eight, each term and sign read from the image). Parameters: 120° at triple points (p. 584), cusp exponent 3/2 (p. 584), ν0 = ν/μ² (p. 580), ν∞ = ½μν (p. 588), ε = 1/μ with ν = 2εν∞ (p. 582), Green's normalisation 1/(2π) (p. 590). Figures: 1 (schematic of pyramid and box), 4 (photograph with lettered and numbered grid, cusp-like spits), 5 (two regions with a neck), 6 (coastline photograph with grid), 7 (curve with asymptotes and axes 1, 2, 3), 9 (conformal straightening of a corner).

Corrected: nothing in the transcriptions. Added: rows 0 and 53a. The Figure 7 entry reads "graph of K0"; the printed caption reads "Graph of the Green's function and its asymptotes". The plotted curve matches K0 at unit μ, so the entry stands.

Page log: lines for PDF pages 1 to 19 are all present. All 19 page images were viewed in the check; page 1 has no displays or figures, and its log line matches it. The log lines describe the pages accurately.
