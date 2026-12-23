# Mumford and Shah (1989), segment 4 of 6: PDF pp. 58 to 76 (printed pp. 634 to 652)

## Scope

PDF pages 58 to 76, printed pages 634 to 652. The segment holds the end of the proof of Theorem 6.1, the first-variation result Theorem 6.2 with its proof, Section 7 (the case mu = infinity), and Appendix 1 (boundary behaviour of Neumann solutions in non-smooth domains, subsections A to I).

Section headings as printed on these pages:
- Proof of Theorem 6.1, continued (pp. 634 to 637). The statement of Theorem 6.1 comes before PDF p. 58 (full_text, Section 6); the proof starts before p. 58 and ends on p. 61.
- Unnumbered subsection on the first variation, with THEOREM 6.2 (pp. 637 to 640).
- 7. The Case mu = infinity (pp. 640 to 644).
- Appendix 1, Boundary Behavior of the Solutions of Neumann Problems in Non-smooth Domains (pp. 644 to 652), with subsections A (644 to 645), B (645), C (645), D (645 to 646), E (646 to 647), F (647 to 649), G (649 to 650), H (650 to 652), I (652).

What the part does: it finishes the asymptotic estimate for the Neumann solution f_Gamma as mu goes to infinity, giving E(f,Gamma) = E(g_mu, phi) + (2/mu) E_infinity(Gamma) + O(log mu / mu^2). It then computes the first variation of E_infinity and of E at first order in 1/mu, and reduces the Euler-Lagrange condition for E_infinity to a second-order ODE on the unit tangent bundle (Section 7). Appendix 1 supplies the regularity of the Neumann problem Delta f = mu^2 (f - g) that Sections 6 and 7 use near corners and cusps of the domain.

The text layer of these pages drops most displayed equations. The transcriptions below come from the 200 dpi page images. Where a subscript or an inequality sign was hard to read it is marked.

## Content by section

Proof of Theorem 6.1, continued (PDF 58 to 61, printed 634 to 637). The proof bounds the integrals of grad K0(mu r) g and K0(mu r) grad g over the disc U_d around P, and the same integrals over the complement, by ||g||_{2,inf,R} O(1/mu^3). It then defines a distance d(gamma, gamma*) between curves, and constants depending only on Gamma: Gamma_sing (singular points of Gamma union dR, including crack-tips), Lambda_P (diameter of the largest circle through P in one component of R minus Gamma-bar), gamma_eps and Lambda_eps. It uses Appendix 3 Parts A and B and the constant beta of Lemma 2 there. Crack-tip arcs are extended to Gamma-bar without creating cusps. The estimates for h_Gamma = f_Gamma - g_mu on the curve and on dOmega are assembled with Grisvard's Theorem 2.3.3.6 and the trace formula, and the proof ends with the length-term bound on the integral over Gamma minus gamma of (dg_mu/dn)(h+ - h-) ds, of order ||g||^2_{1,inf,R} O(log mu / mu^2) (p. 637). The displayed identity E(f_Gamma, Gamma) = E(g_mu, phi) + (2/mu) E_infinity + O(log mu / mu^2) is the statement of Theorem 6.1 (full_text line 1730), not a line on these pages.

Theorem 6.2 and its proof (PDF 61 to 64, printed 637 to 640). Theorem 6.2 states, for an oriented C^{2,1} curve gamma in Gamma that avoids the singular points: (i) the first variation of E_infinity along a C^1 normal field X supported in gamma is minus the integral of [D(g) + (1/2) mu nu kappa] (X . n) ds, with D(g) defined on p. 637; (ii) under mu rho_gamma >= 6 log(mu |dR|) >= 1, the jump of the energy density across gamma is (2/mu) D(g) + O(1/mu^2) (part (a)), and delta_X E(f_Gamma, Gamma) = (2/mu) delta_X E_infinity(gamma) + O(1/mu^2) (part (b)). The proof varies gamma by lambda X, expands ds, t and n to first order (p. 638), uses integration by parts with the identity grad^2 g = d^2g/dn^2 + d^2g/ds^2 - kappa dg/dn, and then estimates the jump h+ - h- and h+ + h- on gamma from the expansions of g_mu (p. 639 to 640). The text says the first variation of E_infinity agrees with that of E at first order in 1/mu, provided the singular set is held fixed.

Section 7 (PDF 64 to 68, printed 640 to 644). The authors ask whether minimising E is a sensible limit problem as mu goes to infinity. For nu_infinity fixed and Gamma fixed, they note that case (b) of the limit problem (some P with |grad g(P)|^2 > nu_infinity) has infimum minus infinity, so no minimiser exists (p. 641). They conjecture that minimising E itself is well posed, with minimisers that are nearly parallel curves spaced about c/mu apart (Figure 23, a schematic). They propose a two-step procedure: smooth g at scale c/mu, then find a curve that maximises E_infinity under small deformations. They say it is unclear whether a natural class of g admits such curves. The Euler-Lagrange condition on a smooth Gamma is (*) (p. 641). Because g is given, (*) is an ODE for Gamma: with theta the tangent angle, it becomes a first-order system in (x, y, theta) (p. 642). After reparametrising by tau(theta) it has no singularity where tau vanishes, and the unit tangent bundle splits into a space-like zone (tau < 0) and a time-like zone (tau > 0) (p. 643). Integral curves cross between the zones; the space-like pieces end in cusps and the time-like pieces continue smoothly. The authors state that time-like pieces locally maximise E_infinity and space-like pieces locally minimise it. For nu_infinity = 0 and gradient curves of g (time-like), they give the maximum value 0 of E_infinity = -int (dg/dn)^2 ds. They restate the existence question for closed everywhere-space-like solutions and say the requirement of being everywhere space-like is unstable (p. 643). Figure 24 (p. 644) is the one computed example.

Appendix 1 (PDF 68 to 76, printed 644 to 652).
- A (p. 644 to 645): the Neumann problem Delta f = mu^2 (f - g) in Omega, df/dn = 0 on dOmega, for a bounded open Omega with g continuous on the closure. The authors say the C^{1,1}-boundary case is standard and they need corners, slits and cusps, for which they find no reference.
- B (p. 645): f is the unique minimiser of E(f) = int int |grad f|^2 + mu^2 int int (f - g)^2 on W^1_2(Omega) (Lax-Milgram), with the weak form (**).
- C (p. 645): on Omega, f is C^1 with L_p second derivatives, by comparison with the solution f_R on a larger C^{1,1} domain R (Delta(f - f_R) = mu^2 (f - f_R)).
- D (p. 645 to 646): min g <= f <= max g, by truncation f_2 = min(max(f, min g), max g), with E(f_2) <= E(f) and uniqueness.
- E (p. 646 to 647): at a boundary point where dOmega is C^{1,1}, f is C^1 up to the boundary and df/dn = 0 there. The proof multiplies by a cutoff eta and applies Grisvard's Proposition 2.5.2.3 and a bootstrap.
- F (p. 647 to 649): a C^{1,1} change of coordinates Phi straightens two arcs meeting at a corner, with d Phi = identity at the apex and normals preserved (Phi_1 on p. 647, shear Psi_{h,nu} on p. 648, conjugate Phi_2 = A^{-1} Psi A).
- G (p. 649 to 650): at a convex corner with angle alpha < pi, f is C^1 near P and grad f(P) = 0. The proof uses a Grisvard Section 5.2 argument and the operators B_t on an acute triangle.
- H (p. 650 to 652): for reflex corners pi < alpha <= 2 pi, including cusp-like exterior sectors, f is not generally C^1. It has the form f = c f_sing + f_reg with f_sing = Re[e^{-i theta_1}(z - z(P))]^{pi/alpha} (p. 650). The index-1 claim is checked for f_sing in W^2_p (p. 651).
- I (p. 652): at a cusp arc y = a x^{3/2} + g(x), f = a_0 + a_1 sqrt(r) cos(theta/2) + R with R in O(r^{1 - eps}). The cusp is opened to a C^{1,1} boundary by (u, v) -> (u^2 - v^2, 2uv), after which f-tilde solves Delta f-tilde = 4 mu^2 (u^2 + v^2)(f-tilde - g-tilde) with a Neumann condition.

## Architecture and mechanisms

Not applicable to this part in the sense of the brief. The mechanisms are variational and analytic. The mechanisms that do appear: (1) the reduced energy E(f_Gamma, Gamma) and its large-mu limit E_infinity (p. 637); (2) the jump of the energy density e+ - e- across an edge, expanded in 1/mu (p. 640); (3) the Euler-Lagrange ODE for a curve maximising E_infinity, with its space-like and time-like zones (p. 643); (4) corner and cusp behaviour of the Neumann solution: C^1 at angles below pi, a singular term r^{pi/alpha} cos(pi theta/alpha) at reflex angles (p. 650 to 651), and a cusp expansion with sqrt(r) (p. 652).

## Equations

Columns: label as printed | what it defines | equation transcribed from the image | variables | PDF page. "unl." means displayed without a number. Subscripted norms are written as printed; "O(.)" is the paper's notation.

| # | Label | Defines | Equation | Variables | PDF p. |
|---|---|---|---|---|---|
| 1 | unl. | bound on the disc-U_d integral of grad_Q K0(mu r) g(Q) + K0(mu r) grad g(P) | <= \|\| g \|\|_{2,inf,R} O(1/mu^3) (chain of three estimates) | P, Q, r = \|P-Q\|, U_d, K0, mu | 58 |
| 2 | unl. | bound on the complement of U_d | \|\| g \|\|_{1,inf,R} O(1/mu^3) | K1 | 58 |
| 3 | unl. | distance d(gamma, gamma*) | = inf if gamma* closed; arc length from gamma to endpoints of gamma* if both open; min_i d(gamma_i, gamma_i*) in general | gamma, gamma* | 58 |
| 4 | unl. | Gamma_sing | singular points of Gamma union dR, including crack-tips | Gamma, R | 59 |
| 5 | unl. | Lambda_P | diameter of largest circle through P inside one component of R minus Gamma-bar | P | 59 |
| 6 | unl. | gamma_eps | {P in Gamma : dist(P, Gamma_sing) >= eps} | eps | 59 |
| 7 | unl. | Lambda_eps | min over P in gamma_eps of Lambda_P | eps | 59 |
| 8 | unl. | cusp-free bound | Lambda_eps >= C1 eps | C1 | 59 |
| 9 | unl. | distance bound | dist(gamma_eps, dR) >= C2 eps | C2 | 59 |
| 10 | unl. | length bound | arc length(Gamma - gamma_eps) <= C3 eps | C3 | 59 |
| 11 | unl. | C | C = min{1/32, C1/8, C2/2} | C1, C2 | 59 |
| 12 | unl. | mu_0 | mu_0 = (6 alpha / beta) log(mu \|dR\|) | alpha, beta | 59 |
| 13 | unl. | eps as a function of mu | eps = (6/(mu C)) log(mu \|dR\|); gamma = gamma_eps, gamma* = gamma_{eps/2}; d(gamma, gamma*) >= eps/2 | mu, C | 59 |
| 14 | unl. | delta | delta = min{ beta/alpha, d(gamma,gamma*)/16, Lambda_{eps/2}/4 } | beta, alpha | 59 |
| 15 | unl. | mu delta bound | mu delta >= 6 log(mu \|dR\|) | | 59 |
| 16 | unl. | distance from gamma* to dR | mu dist(gamma*, dR) >= 6 log(mu \|dR\|) | | 59 |
| 17 | unl. | length of Gamma - gamma | arc length(Gamma - gamma) <= (6 C3 / C) log(mu \|dR\|) / mu | C3, C | 59 |
| 18 | unl. | h_Gamma on gamma (Part A) | h_Gamma\|_gamma = (1/mu) dg_mu/dn + \|\| dg_mu/dn \|\|_{1,inf,gamma*} O(1/mu^2) + \|\| h_Gamma \|\|_{0,inf,dOmega} O(1/mu^4) + \|\| dh_Gamma/dn \|\|_{0,1,dOmega} O(1/mu^6) | h_Gamma = f_Gamma - g_mu | 60 |
| 19 | unl. | normal derivative of g_mu | dg_mu/dn = dg/dn + \|\| g \|\|_{2,inf,R} O(1/mu) | | 60 |
| 20 | unl. | sup bound on h_Gamma | \|\| h_Gamma \|\|_{0,inf,dOmega} <= \|\| g_mu \|\|_{0,inf,dOmega} + \|\| f_Gamma \|\|_{0,inf,dOmega} <= 2 \|\| g \|\|_{0,inf,R} | | 60 |
| 21 | unl. | Sobolev bound on h_Gamma | \|\| h_Gamma \|\|_{2,p,R-Gamma} <= \|\| g \|\|_{0,p,R-Gamma} O(mu^2) <= \|\| g \|\|_{0,inf,R} O(mu^2) | p in [1, 4/3) | 60 |
| 22 | unl. | normal derivative of h_Gamma | \|\| dh_Gamma/dn \|\|_{0,1,dOmega} <= \|\| g \|\|_{0,inf,R} O(mu^2) (trace formula) | | 60 |
| 23 | unl. | h_Gamma on gamma | h_Gamma\|_gamma = (1/mu) dg/dn + \|\| g \|\|_{2,inf,R} O(1/mu^2) | | 60 |
| 24 | unl. | integral identity on gamma | int_gamma (dg_mu/dn)(h+ - h-) ds = (2/mu) int_gamma (dg/dn)^2 ds + \|\| g \|\|^2_{2,inf,R} O(1/mu^2) | | 60 |
| 25 | unl. | sup error of g_mu | \|\| g_mu - g \|\|_{0,inf,R} <= \|\| g \|\|_{1,inf,R} O(1/mu) | | 60 |
| 26 | unl. | sup error of f_Gamma | \|\| f_Gamma - g \|\|_{0,inf,R} <= \|\| g \|\|_{1,inf,R} O(1/mu) | | 60 |
| 27 | unl. | sup of h_Gamma on R | \|\| h_Gamma \|\|_{0,inf,R} = \|\| f_Gamma - g_mu \|\| <= \|\| g \|\|_{1,inf,R} O(1/mu) | | 60 |
| 28 | unl. | length term | int_{Gamma - gamma} (dg_mu/dn)(h+ - h-) ds <= \|\| g \|\|^2_{1,inf,R} \|Gamma - gamma\| O(1/mu) <= \|\| g \|\|^2_{1,inf,R} O(log mu / mu^2) | | 61 |
| 29 | unl. | energy of the unperturbed problem | E(g_mu, empty) = E(g, empty) - (1/mu) int_{dR} (dg/dn)^2 ds + \|\| g \|\|^2_{2,inf,R} O(log mu / mu^2) | | 61 |
| 29a | unl., p. 637 | curvature sign convention | dt/ds = kappa n, with t the unit tangent of gamma and n its unit normal | kappa, n, t | 61 |
| 30 | Theorem 6.2 (i) | first variation of E_infinity | delta_X E_infinity(gamma) = - int_gamma [ D(g) + (1/2) mu nu kappa ] (X . n) ds | X, n, kappa, nu | 61 |
| 31 | unl., p. 637 | D(g) | D(g) = 2 ( (dg/dn) lap g + (dg/ds)(d/ds (dg/dn)) ) + kappa (dg/dn)^2 | s, n, kappa | 61 |
| 32 | Theorem 6.2 (ii)(a) | jump in energy density | e+(f_Gamma) - e-(f_Gamma) = (2/mu) D(g) + \|\| g \|\|^2_{3,inf,R} O(1/mu^2), valid for mu rho_gamma >= 6 log(mu \|dR\|) >= 1 | | 61 |
| 33 | Theorem 6.2 (ii)(b) | first variation of E | delta_X E(f_Gamma, Gamma) = (2/mu) delta_X E_infinity(gamma) + \|\| X . n \|\|_{0,inf,gamma} \|\| g \|\|^2_{3,inf,R} O(1/mu^2) | | 61 |
| 34 | unl., p. 638 | deformation of the curve | r_lambda(s) = r(s) + lambda X(s); ds_lambda = (1 - lambda phi kappa) ds; t_lambda = t_0 + lambda (d phi/ds) n_0; n_lambda = n_0 - lambda (d phi/ds) t_0 (phi = X . n) | lambda, phi | 62 |
| 35 | unl., p. 638 | variation of the Dirichlet-type integrand | delta_X[ (dg/dn)^2 ds - (1/2) mu nu ds ] = { 2 (dg/dn) [ (d^2g/dn^2) phi - (dg/ds)(d phi/ds) ] - kappa [ (dg/dn)^2 - (1/2) mu nu ] phi } ds, with the terms (delta grad g . n + grad g . delta n) written out | | 62 |
| 36 | unl., p. 638 | integration by parts | - int_gamma (dg/dn)(dg/ds)(d phi/ds) ds = int_gamma [ (dg/dn)(d^2g/ds^2) + (dg/ds)(d/ds)(dg/dn) ] phi ds | | 62 |
| 37 | unl., p. 638 | identity for the Laplacian | d^2g/dn dn + d^2g/ds^2 = lap g + kappa dg/dn | | 62 |
| 38 | unl., p. 639 | expansion of g_mu | g_mu - g = lap g_mu / mu^2 = lap g / mu^2 + (lap^2 g_mu) / mu^4 | | 63 |
| 39 | unl., p. 639 | expansion of g_mu | g_mu = g + lap g / mu^2 + \|\| g \|\|_{3,inf,R} O(1/mu^3) | | 63 |
| 40 | unl., p. 639 | difference estimate | \|\| g_mu - g \|\|_{k,inf,R_eps} <= \|\| g \|\|_{3,inf,R} O(1/mu^{3-k}), k = 1, 2 | | 63 |
| 41 | (i) p. 639 | uniform bound on g_mu | \|\| g_mu \|\|_{k,inf,R_eps} <= const \|\| g \|\|_{k,inf,R}, 0 <= k <= 3 | | 63 |
| 42 | (ii) p. 639 | fourth derivative bound | \|\| g_mu \|\|_{4,inf,R_eps} <= \|\| g \|\|_{3,inf,R} O(mu) | | 63 |
| 43 | unl., p. 639 | h_Gamma on gamma meets dOmega | h_Gamma\|_{gamma cap dOmega} = (1/mu) dg_mu/dn (1 + kappa/(2mu)) + C_{h,gamma*} O(1/mu^3) | | 63 |
| 44 | unl., p. 639 | derivative of h_Gamma along gamma | dh_Gamma/ds\|_{gamma cap dOmega} = (1/mu) (d/ds)(dg/dn) + C_{h,gamma*} O(1/mu^2) | | 63 |
| 45 | unl., p. 639 | constant C_{h,gamma*} | C_{h,gamma*} = \|\| dg_mu/dn \|\|_{2,inf,gamma*} + \|\| h_Gamma \|\|_{0,inf,dOmega} O(1/mu) + \|\| dh_Gamma/dn \|\|_{0,1,dOmega} O(1/mu^3) | | 63 |
| 46 | unl., p. 639 | normal derivative of g_mu | dg_mu/dn = dg/dn + \|\| g \|\|_{3,inf,R} O(1/mu^2) | | 63 |
| 47 | unl., p. 639 | sup of dg_mu/dn on gamma* | \|\| dg_mu/dn \|\|_{2,inf,gamma*} <= const \|\| g \|\|_{3,inf,R} | | 63 |
| 48 | unl., p. 639 | sup of h_Gamma on dOmega | \|\| h_Gamma \|\|_{0,inf,dOmega} <= 2 \|\| g \|\|_{0,inf,R} | | 63 |
| 49 | unl., p. 639 | normal derivative of h_Gamma | \|\| dh_Gamma/dn \|\|_{0,1,dOmega} = \|\| g \|\|_{0,inf,R} O(mu^2) | | 63 |
| 50 | unl., p. 639 | ρ_gamma | rho_gamma = min{delta, eps} | | 63 |
| 51 | unl., p. 639 | R_eps | R_eps = { P in R : dist(P, dR) >= eps } | | 63 |
| 52 | unl., p. 639 | lower bound on mu | mu >= 3 log(mu \|dR\|) / rho_gamma | | 63 |
| 53 | unl., p. 640 | jump of h across gamma | h+ - h- = (2/mu) dg/dn + \|\| g \|\|_{3,inf,R} O(1/mu^3) | | 64 |
| 54 | unl., p. 640 | sum of h across gamma | h+ + h- = (kappa/mu^2) dg/dn + \|\| g \|\|_{3,inf,R} O(1/mu^3) | | 64 |
| 55 | unl., p. 640 | derivative of h± | dh±/ds = ±(1/mu) (d/ds)(dg/dn) + \|\| g \|\|_{3,inf,R} O(1/mu^2) | | 64 |
| 56 | unl., p. 640 | jump of energy density | e+(f_Gamma) - e-(f_Gamma) = mu^2 [ (f+ - g)^2 - (f- - g)^2 ] + [ (df+/ds)^2 - (df-/ds)^2 ] | | 64 |
| 57 | unl., p. 640 | factorised form | = mu^2 (f+ - f-)(f+ + f- - 2g) + (df+/ds - df-/ds)(df+/ds + df-/ds) | | 64 |
| 58 | unl., p. 640 | in terms of h± | = mu^2 (h+ - h-)(2 g_mu - 2g + h+ + h-) + (dh+/ds - dh-/ds)(2 dg_mu/ds + dh+/ds + dh-/ds) | | 64 |
| 59 | unl., p. 640 | limit functional | E_infinity(Gamma) = int_Gamma ( nu_infinity - (dg/dn)^2 ) dx (as printed) | nu_infinity | 64 |
| 60 | (*) p. 641 | Euler-Lagrange condition for E_infinity | (dg/dn) lap g + (dg/ds)(d/ds (dg/dn)) + (1/2) kappa [ (dg/dn)^2 + nu_infinity ] = 0 along Gamma | | 65 |
| 61 | unl., p. 642 | arc-length derivatives | d/ds = x'(t) d/dx + y'(t) d/dy; d/dn = -y'(t) d/dx + x'(t) d/dy | t, theta | 66 |
| 62 | unl., p. 642 | arc-length tangent and curvature | (x', y') = (cos theta, sin theta); theta' = kappa | theta | 66 |
| 63 | unl., p. 642 | normal and tangential derivatives of g | dg/dn = -sin theta g_x + cos theta g_y; dg/ds = cos theta g_x + sin theta g_y | theta | 66 |
| 64 | unl., p. 642 | normal derivative along Gamma | (d/ds)(dg/dn) = cos theta sin theta (g_yy - g_xx) + (cos^2 theta - sin^2 theta) g_xy - (cos theta g_x + sin theta g_y) kappa | | 66 |
| 65 | (* *) as cited p. 643 | ODE system in (x, y, theta) | x' = cos theta; y' = sin theta; theta' = [ d*(theta) Delta g + d_g(theta) ( (1/2) sin 2 theta (g_yy - g_xx) + cos 2 theta g_xy ) ] / tau(theta) | t | 66 |
| 66 | unl., p. 642 | the three auxiliary functions | d_g(theta) = g_x cos theta + g_y sin theta; d*_g(theta) = -g_x sin theta + g_y cos theta; tau(theta) = d_g(theta)^2 - (1/2) d*_g(theta)^2 - (1/2) nu_infinity | | 66 |
| 67 | unl., p. 643 | reparametrised system (new time) | x' = tau(theta) cos theta; y' = tau(theta) sin theta; theta' = (Delta g) d*(theta) + ( (g_yy - g_xx) (1/2) sin 2 theta + g_xy cos 2 theta ) d_g(theta) | | 67 |
| 68 | unl., p. 643 | the two zones | space-like: tau(theta) < 0; time-like: tau(theta) > 0 (the text layer shows a garbled sign; the image is read here) | | 67 |
| 69 | unl., p. 643 | E_infinity when nu_infinity = 0 | E_infinity = - int (dg/dn)^2 ds | | 67 |
| 70 | unl., p. 645 | Neumann problem (*) | Delta f = mu^2 (f - g) in Omega; (df/dn) = 0 on dOmega | mu, g | 69 |
| 72 | (**) App. 1 B | weak form | int int_Omega (grad phi . grad f) dx dy + mu^2 int int phi f dx dy = mu^2 int int phi g dx dy for all phi in W^1_2(Omega) | phi | 69 |
| 73 | unl., App. 1 B | energy | E(f) = int int \|grad f\|^2 dx dy + mu^2 int int (f - g)^2 dx dy | | 69 |
| 74 | unl., App. 1 D | truncations | f_1 = max(f, min_Omega g); f_2 = min(f_1, max_Omega g) | | 69 |
| 75 | unl., App. 1 D | truncation bounds | \|grad f_2\|^2 <= \|grad f\|^2 a.e.; (f_2 - g)^2 <= (f - g)^2 pointwise; hence E(f_2) <= E(f) | | 70 |
| 76 | unl., App. 1 E | cutoff equation | f-tilde = eta f: Delta f-tilde - mu^2 f-tilde = eta mu^2 g + 2 grad eta . grad f + f Delta eta | eta | 70 |
| 77 | unl., App. 1 E | weak Neumann identity | int int_{U_p} psi Delta f-tilde = int int_{U_p} f-tilde Delta psi, for psi in W^2_2(U_p) with d psi/dv = 0 on dU_p | | 71 |
| 78 | unl., App. 1 E | second cutoff | Delta f-tilde - mu^2 f-tilde = eta^2 mu^2 g + 4 eta (grad eta . grad f) + f Delta(eta^2) in L_p(U_p) | | 71 |
| 79 | unl., App. 1 E | strong Neumann condition at P | df/dn\|_{dOmega}(P) = 0 | | 71 |
| 80 | unl., App. 1 F | straightening map Phi_1 | Phi_1(x,y) = (x,y) if x <= 0; = ( (f(x) - g(x))/(lambda - mu), y + (mu f(x) - lambda g(x))/(lambda - mu) ) if x >= 0 (lambda = f'(0), mu = g'(0)) | lambda, mu | 71 |
| 81 | unl., App. 1 F | shear map Psi_{h,nu} | Psi_{h,nu}(x,y) = ( x + int_{nu x - 2y}^{nu x - y} h(t) dt, y ) | h, nu | 72 |
| 82 | unl., App. 1 F | properties of Psi | Psi(x,0) = (x,0); Psi(x, nu x) = (x, nu x) | | 72 |
| 83 | unl., App. 1 F | derivative of Psi | dPsi_{h,nu}(x,y) = [ [1 + nu(h(nu x - y) - h(nu x - 2y)), 0], [2h(nu x - 2y) - h(nu x - y), 1] ] | | 72 |
| 84 | unl., App. 1 F | derivative on the two rays | dPsi(x, nu x) = I; dPsi(x, 0) = [ [1, 0], [h(nu x), 1] ] | | 72 |
| 85 | unl., App. 1 F | conjugate map | Phi_2 = A^{-1} o Psi_{h,nu} o A, A a rotation or reflection | A | 72 |
| 86 | unl., App. 1 F | Phi_1 for the general case | Phi_1(x,y) = (x,y) if y <= 0; (x, y - f(x) + lambda x) if y > f(x); (x, y - g(x) + lambda x) if y < g(x); with lambda = f'(0) = g'(0), f >= g | | 73 |
| 87 | unl., App. 1 G | transformed equation | A f-tilde = Delta f-tilde + sum b_ij d^2 f-tilde/dx_i dx_j + sum b_i d f-tilde/dx_i - mu^2 f-tilde = g-tilde on Omega-tilde; df-tilde/dn\|_{Gamma_1} = 0; f-tilde\|_{Gamma_2} = 0 | b_ij, b_i, g-tilde | 73 |
| 88 | unl., App. 1 G | family of operators | B_t(f-tilde) = ( ((1-t) A + t Delta) f-tilde, df-tilde/dn\|_{Gamma_1}, f-tilde\|_{Gamma_2} ), B_t: W^2_p(Omega-tilde) -> L_p(Omega-tilde) + W^{1-1/p}_p(Gamma_1) + W^{2-1/p}_p(Gamma_2) | t | 74 |
| 89 | unl., App. 1 G | range of p | 2 < p < min over angles beta of Omega-tilde with beta > pi/2 of (2 beta / (2 beta - pi)) | beta | 74 |
| 90 | unl., App. 1 H | singular expansion at a reflex corner | f_sing(x,y) = Re[ e^{-i theta_1} (z - z(P)) ]^{pi/alpha}, z = x + iy | theta_1, alpha | 74 |
| 91 | unl., App. 1 H | decomposition near P | f = c f_sing + f_reg, f_reg a C^1 function | c | 75 |
| 92 | unl., App. 1 H | polar form on Gamma_1 | f_sing = r^{pi/alpha} cos( (pi/alpha) theta ) | r, theta | 75 |
| 93 | unl., App. 1 H | normal derivative of f_sing on Gamma_1 | df_sing/dn\|_{Gamma_1} = [ (1/r) d/dtheta - r g'(r) d/dr ] ( r^{pi/alpha} cos((pi/alpha) theta) ) evaluated at theta = g(r), which gives -(pi/alpha) sin((pi/alpha) g(r)) r^{pi/alpha - 1} - (pi/alpha) cos((pi/alpha) g(r)) (r g'(r)) r^{pi/alpha - 1} = (C^{0,1} function) r^{pi/alpha - 1} (the middle expression is partly garbled in the image at 200 dpi; the form of the final line is read from the page) | g(r) | 75 |
| 94 | unl., App. 1 H | angle function | g(r) = sin^{-1}( f(r)/r ); r g'(r) = (f'(r) - f(r)/r) / sqrt(1 - (f(r)/r)^2) | f | 75 |
| 95 | unl., App. 1 H | membership of f_sing | (i) (Delta - mu^2) f_sing in L_p(Omega); (ii) df_sing/dn\|_{Gamma_1} in W^{1-1/p}_p(Gamma_1) | p | 75 |
| 96 | unl., App. 1 H | Lemma (a) | g(x) x^k in W^{1-1/p}_p([0,1]) if g in C^{0,1}([0,1]), k >= -1/2 and p < 4 | k, p | 76 |
| 97 | unl., App. 1 H | Lemma (b) | if 1 <= p < 4/3 then f_sing, and hence f, belongs to W^2_p(Omega) | p | 76 |
| 98 | unl., App. 1 I | cusp arc | y = a x^{3/2} + g(x), g in C^{1,1}, g(0) = g'(0) = 0, a != 0 | a | 76 |
| 99 | unl., App. 1 I | solution expansion at a cusp | f = a_0 + a_1 sqrt(r) cos(theta/2) + R(x,y) | a_0, a_1 | 76 |
| 100 | unl., App. 1 I | remainder bounds | R in O(r^{1-eps}); \|grad R\| in O(r^{-eps}) for all eps > 0 | eps | 76 |
| 101 | unl., App. 1 I | cusp-opening map | f-tilde(u, v) = f(u^2 - v^2, 2uv), with x + iy = (u + iv)^2 | u, v | 76 |
| 102 | unl., App. 1 I | equation after opening | Delta f-tilde = 4 mu^2 (u^2 + v^2)(f-tilde - g-tilde); df-tilde/dn\|_{Gamma-tilde} = 0 | | 76 |

## Parameters

Constants and thresholds given a value or a defining formula on these pages. No numerical value is printed for beta, alpha, C1, C2, C3 or nu_infinity.

| Symbol | Value or definition | Units | Page | Used where |
|---|---|---|---|---|
| C | min{1/32, C1/8, C2/2} | none | 59 | eps (p. 59), mu_0 (p. 59), arc-length bound (p. 59) |
| C1, C2, C3 | existence constants for Lambda_eps, dist(gamma_eps, dR), arc length (no values given) | none | 59 | C |
| alpha | max over arcs of the C^2-norm of each arc of Gamma (no value) | none | 59 | mu_0, delta |
| beta | universal constant of Lemma 2, Appendix 3 (no value on these pages) | none | 59 | mu_0, delta, range of p (p. 74) |
| mu_0 | (6 alpha / beta) log(mu \|dR\|) | none | 59 | lower threshold for mu, p. 59 |
| delta | min{beta/alpha, d(gamma, gamma*)/16, Lambda_{eps/2}/4} | length | 59 | mu delta bound; rho_gamma |
| rho_gamma | min{delta, eps} | length | 63 | R_eps; Theorem 6.2 hypothesis |
| condition on mu | mu >= 3 log(mu \|dR\|) / rho_gamma | none | 63 | estimates for g_mu on R_eps |
| Theorem 6.2 hypothesis | mu rho_gamma >= 6 log(mu \|dR\|) >= 1 | none | 61 | Theorem 6.2 (ii) |
| nu_infinity | limit of (1/2) mu nu as mu goes to infinity (no value; zero in the example on p. 67) | energy per length | 61, 65, 67 | E_infinity, tau(theta) |
| p (range) | 1 <= p < 4/3 (p. 60, p. 76); p < 4 with k >= -1/2 (p. 76); 2 < p < min(2 beta / (2 beta - pi)) (p. 74) | none | 60, 74, 76 | Sobolev regularity of h_Gamma and f_sing |
| eta | C-infinity cutoff in \|z\|, equal 1 near 0 and 0 on Gamma_2 | none | 73 | straightening of a corner |
| exponents at a cusp | 3/2 (arc y = a x^{3/2}); sqrt(r) and cos(theta/2) in f; remainder O(r^{1-eps}) | none | 76 | cusp expansion |
| exponent at a reflex corner | pi/alpha, with angle alpha in pi < alpha <= 2 pi | none | 74, 75 | f_sing |

## Figures and tables

- Figure 23 (p. 65, printed 641). A schematic of the conjectured form of Gamma for large mu: nearly parallel level-curve-like arcs in a region where the gradient of g exceeds nu_infinity. Schematic, not data.
- Figure 24 (p. 68, printed 644). A computed integral curve of the ODE with space-like and time-like segments, meeting in cusps. It is the one simulation on these pages (see below). Its vertical and horizontal ticks are at 0.2 to 0.8 and -0.2 to 0.2.
- Figure 25 (p. 70, printed 646). A schematic of a smooth subdomain U_P of Omega with the same boundary as Omega near P. Schematic.
- Figure 26 (p. 73, printed 649). A schematic of the map Phi that straightens a corner of Omega to an acute triangle. Schematic.
- Figure 27 (p. 74, printed 650). A schematic of the sides of Omega at a corner, with theta_1 marked (theta_2 is defined in the text, p. 650, but not labelled in the figure). Schematic.

No tables of data appear on these pages.

## Simulations

One simulation: Figure 24 (p. 68), an integral curve of the reparametrised ODE for g(x, y) = e^y and nu_infinity = 0 (text on p. 643). Inputs: g = e^y, nu_infinity = 0. Parameter changes: none reported. Reported result: space-like segments that end in cusps, where the curve turns into time-like segments. The text adds that for this g all solutions are identical up to translation. No numerical values are printed beyond the axis ticks in the figure.

## Claims, predictions, limits

Claims the authors make on these pages:
- The asymptotic expansion of Theorem 6.1 is complete with the proof on pp. 634 to 637 (p. 637).
- Under mu rho_gamma >= 6 log(mu |dR|) >= 1, the first variation of E at first order in 1/mu is (2/mu) times the first variation of E_infinity, with an O(1/mu^2) error, when the singular set is held fixed (Theorem 6.2, p. 637 and pp. 638 to 640).
- Time-like pieces of an integral curve locally maximise E_infinity and space-like pieces locally minimise it. The text says "it can be shown" and gives no proof here (p. 643).
- For nu_infinity = 0 the gradient curves of g are time-like, and they give the maximum 0 of E_infinity = -int (dg/dn)^2 ds (p. 643). This is stated for that case only.
- Appendix 1: f is C^1 up to the boundary at smooth points and at convex corners (alpha < pi) (pp. 646, 650). At reflex corners and at cusps the solution has the singular forms given in H and I (pp. 650 to 652). The lemma for W^2_p regularity is stated for 1 <= p < 4/3 (p. 76).

Conjectures and open items:
- Minimising E itself is conjectured to be well posed for large mu, with minimisers made of many nearly parallel curves, to be taken as a current (p. 641). The authors say they will return to this in a later paper.
- It is unclear whether a natural class of g admits curves that satisfy (b) (p. 641). Existence of closed everywhere-space-like solutions of the ODE is left as a question; the text calls the everywhere-space-like requirement unstable (p. 643). Existence theory for the ODE is postponed to a later paper (text).

Limits stated: the case mu = infinity has an infimum minus infinity for case (b), so no minimiser (p. 641). Theorem 6.2 holds with Gamma_sing fixed (p. 637).

## Relations

The paper builds on Grisvard, cited as [7] (the reference list is outside this segment): Theorem 2.3.3.6 (applied to g_mu and f_Gamma, p. 60), Section 1.5 (trace formula, p. 60), Proposition 2.5.2.3 (weak existence, p. 71), Section 5.2 and Theorem 4.4.3.7 (corners, pp. 74 to 75). It uses the Lax-Milgram lemma (p. 69), the Lions and Magenes weak Neumann formulation (p. 71), and Sobolev inequalities. It cites Bessel-function results "[14], Ch. 17" for the explicit form of h_Gamma on a circle (text before p. 58, not on these pages). It refers back to Lemma 2 of Appendix 3 (p. 59) and to Parts A and B of the theorem in Appendix 3 (p. 60 and p. 62), to the lemma in the proof of Theorem 4.1 (p. 63), and to Section 2 for singular curves (p. 66 to 67). The text does not name any other paper as a contrast on these pages.

## Forward and backward references

Backward (symbols or results used here and defined earlier):
- E(f, Gamma) and g_mu are not defined on these pages. They come from Section 6 before p. 58 (full_text, near the statement of Theorem 6.1, which is at full_text line 1730).
- beta is the constant of Lemma 2 in Appendix 3 (defined in full_text, Appendix 3 section; used at p. 59).
- The Lemma in Theorem 4.1 gives the estimates on g_mu used on p. 63 (full_text, around the Theorem 4.1 heading).
- Appendix 1 is cited on p. 60 for h_Gamma in W^2_p(R minus Gamma-bar) with 1 <= p < 4/3, so Appendix 1 (pp. 644 to 652) is needed by the Section 6 estimate on p. 60.
- The energy E(f, Gamma) and the notation "Gamma-bar" are introduced earlier (full_text).

Forward (later parts that use results from these pages):
- Section 7 takes the Euler-Lagrange condition (*) for E_infinity from the first-variation argument of Section 4, which the text cites as "As we have seen in Section 4" (p. 641). E_infinity(Gamma) itself is written out on p. 640 (row 59), so the backward line above is not complete without that page.
- The ODE on p. 642 to 643 depends on d_g, d*_g and tau(theta) defined on p. 642, and on the nu_infinity term in tau.
- The discussion of existence "postponed to a later paper" (p. 641 and p. 643) depends on the ODE from p. 642.

## Page log

page_view: p. 58 (printed 634) — end of the Theorem 6.1 estimates: grad K0 integrals on U_d and its complement; start of the constants d(gamma, gamma*) and the sentence beginning "We proceed now with the proof".
page_view: p. 59 (printed 635) — constants Gamma_sing, Lambda_P, gamma_eps, Lambda_eps; C, mu_0, eps, delta and the bounds on mu.
page_view: p. 60 (printed 636) — h_Gamma estimates via Appendix 3 Part A; bounds on g_mu and f_Gamma; Sobolev bound with Appendix 1 cited.
page_view: p. 61 (printed 637) — end of Theorem 6.1 proof; E(g_mu, empty) expansion; statement of Theorem 6.2 with D(g).
page_view: p. 62 (printed 638) — first-variation proof: parametrisation and integration by parts.
page_view: p. 63 (printed 639) — expansions of g_mu; R_eps and rho_gamma; constant C_{h,gamma*}; part (ii) setup with Appendix 3 Part B.
page_view: p. 64 (printed 640) — jump h+ - h- and sum h+ + h-; energy-density jump and its factorised form; proof ends with part (ii); Section 7 heading and E_infinity (row 59).
page_view: p. 65 (printed 641) — Section 7 start; Figure 23 (schematic); E_infinity and Euler-Lagrange condition (*).
page_view: p. 66 (printed 642) — arc-length formulas for the derivatives of g; the first-order ODE system.
page_view: p. 67 (printed 643) — reparametrised system with tau(theta); space-like and time-like zones; example E_infinity = -int (dg/dn)^2 ds.
page_view: p. 68 (printed 644) — Figure 24 (computed ODE solution, g = e^y, nu_infinity = 0); start of Appendix 1.
page_view: p. 69 (printed 645) — Appendix 1 A to D: Neumann problem, Lax-Milgram, regularity in the interior, min/max bound.
page_view: p. 70 (printed 646) — Appendix 1 D to E: truncation argument, cutoff equation, Figure 25 (schematic of U_P).
page_view: p. 71 (printed 647) — Appendix 1 E to F: weak Neumann, strong Neumann at P; Phi_1 straightening map.
page_view: p. 72 (printed 648) — Appendix 1 F: shear map Psi_{h,nu} and its derivative; conjugate Phi_2.
page_view: p. 73 (printed 649) — Appendix 1 F to G: general two-arc straightening map; transformed elliptic equation (row 87); Figure 26 (schematic of the corner map).
page_view: p. 74 (printed 650) — Appendix 1 G to H: operators B_t, range of p, f_sing definition; Figure 27 (schematic of the sides at a corner).
page_view: p. 75 (printed 651) — Appendix 1 H: f = c f_sing + f_reg; normal derivative of f_sing.
page_view: p. 76 (printed 652) — Appendix 1 H lemmas; Appendix 1 I: cusp arc, expansion with sqrt(r), R remainder, cusp-opening map.

Bibliography: none of PDF pp. 58 to 76 is bibliography. The bibliography is at PDF p. 109, outside this segment.

Caveat: text-layer errors on these pages. The text layer drops most displayed equations and garbles a sign (p. 67). The image was used for every equation and for the zone sign.

## Segment check

Counted: every displayed equation on PDF 58 to 76 against the 200 dpi images (pageimg/1.12.565/sv-058.png to sv-076.png), the parameter definitions, the three figures on pp. 65, 68, 73 and the Figure 25 and 27 captions, and the printed section headings. The note had 102 equation rows. One displayed relation on p. 637 (PDF 61) had no row, dt/ds = kappa n; added as row 29a. No heading or figure was missing.

Corrected (old to new):
- Row 59, the E_infinity integral: page 65 to 64. The formula is printed on p. 640 at the start of Section 7, not on p. 641.
- Row 87, transformed elliptic equation: page 74 to 73.
- Figure 25: PDF page 71 to 70 (the printed page 646 was right).
- Figure 27: printed 651 to 650. It is removed from the page 75 log line and added to the page 74 line.
- Appendix 1 subsection H: 650 to 651 to 650 to 652 (the two lemmas are on PDF 76). Subsection I: 651 to 652 to 652.
- Section 7 range: PDF 65 to 68, printed 641 to 644 to PDF 64 to 68, printed 640 to 644.
- Relations: "Lemma 3 of Appendix 3 (p. 60)" removed; p. 60 cites only Part A. Now Lemma 2 (p. 59) and Parts A and B (p. 60, p. 62).

Checked against the image: all 102 equation rows (every term, sign, index and summation range), parameters C, mu_0, delta, rho_gamma and the mu lower bound, and figures 23, 24 (ticks and curve) and 26. Each page 58 to 76 has a Page log line; none is missing.

Not verifiable on these pages, left as written: the Scope sentence "E(f,Gamma) = E(g_mu, phi) + (2/mu) E_infinity(Gamma) + O(log mu / mu^2)" and the proof-summary sentence on p. 637 with the same sum. The Theorem 6.1 statement lies before PDF 58, and the page images print only the E(g_mu, empty) expansion and the length bound.
