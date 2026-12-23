# Hopfield Networks is All You Need: segment 3 (PDF pages 39 to 57)

## Scope

PDF pages 39 to 57 of 94, the middle of appendix A.1 (the proofs of the modern Hopfield network's storage and retrieval results). Lemma A10 is stated on page 39; page 38 ends before it, with Eq. (236). Page 57 ends in A.1.7 (Learning Associations). No bibliography pages in this segment. Printed headings with their pages:

- Lemma A10 (sphere S_m, one-step map into S_m), pp. 39 to 40
- Lemma A11 (contraction mapping in S_m), pp. 40 to 43
- Lemma A12 (Banach fixed point theorem in S_m), p. 43
- Contraction mapping with a fixed point, pp. 43 to 44
- A.1.6 Properties of fixed points near stored pattern, p. 44
- A.1.6.1 Exponentially many patterns can be stored, pp. 45 to 55 (contains the Theorem A3 to A7 subsections)
- Patterns on a sphere, p. 46
- Theorem A3 (storage capacity, M=2, placed patterns), pp. 46 to 47
- Theorem A4 (storage capacity, M=5, placed patterns), p. 47
- Storage capacity for random patterns on the sphere, pp. 47 to 55
- Lemma A13 (tail bound on alpha_min, from Brauchart et al.), p. 48
- Lemma A14 (bounds on kappa_d), p. 48
- Lemma A15 (cos upper bound), p. 49
- Theorem A5 (storage capacity, main, random patterns), pp. 49 to 51
- Corollary A1 (explicit lower bound on c), pp. 51 to 52
- Theorem A6 (storage capacity, d computed), pp. 52 to 54
- Corollary A2 (explicit bound on d), p. 54
- Lemma A16 (lower bound on E[alpha_min], Prop. 3.6 of Brauchart et al.), p. 54
- Lemma A17 (asymptotics of C_d), p. 55
- Theorem A7 (storage capacity, expected separation), p. 55
- A.1.6.2 Retrieval of patterns with one update and small retrieval error, p. 56
- Theorem A8 (pattern retrieval with one update), p. 56
- Theorem A9 (exponentially small retrieval error), p. 57
- A.1.7 Learning associations, p. 57 (A.1.7.1 is complete on p. 57; A.1.7.2 begins on p. 58, past this segment)

The segment is the analytic core of the storage-capacity argument. It states when the update rule f(xi) = X softmax(beta X^T xi) has a fixed point in a sphere around the centre of a cluster of patterns (Lemmas A10 to A12), how fast the iteration converges, and how many patterns with separation Delta_i can be stored: the placed-pattern bounds (Theorems A3, A4), the random-pattern bounds with a failure probability p (Theorems A5, A6, Corollaries A1, A2), and the expected-separation bound (Theorem A7). It then gives the one-update retrieval bounds (Theorems A8, A9) and opens the learning-associations derivatives (A.1.7.1, Eqs. 406 to 409). Everything is analytic: no simulations, figures or data appear on these pages.

## Content by section

**Lemma A10 (pp. 39 to 40).** Defines the separation Delta_m of the centre m_x from the other data x_j (j > l) (Eqs. 237, 241) and the sphere S_m of radius 1/(beta m_max) around m_x (Def. 4, Eq. 238). It assumes three conditions, A1 (xi in S_m), A2 (a separation bound, Eq. 239) and A3 (beta m_max^2 <= 1, Eq. 240), and proves that the update f(xi) lands in S_m. The proof bounds the separation of xi from the rest by Cauchy-Schwarz (Eqs. 242 to 245), then bounds ||m_x - f(xi)|| by m_max plus a term in (N-l) exp(-beta(Delta_m - 2M/(beta m_max))) (Eqs. 246 to 247). Eq. 248 to 253 bound m_max <= 2M for the first l patterns.

**Lemma A11 (pp. 40 to 43).** Shows f is a contraction on S_m under A1 (Eq. 254, the same separation bound) and A2 (Eq. 255). The mean value theorem (Lemma A32 cited) gives f(xi) = f(m_x) + J^m (xi - m_x) (Eq. 256) and ||f(xi) - f(m_x)|| <= ||J^m||_2 ||xi - m_x|| (Eq. 257). The proof bounds ||J^m||_2 through Lemma A8, using the bounds Eqs. 264 to 272 and then the chain of Eqs. 273 to 275 that ends in 1 - beta 2 (N-l)^2 exp(-2 beta (Delta_m + 2M/(beta m_max))) M^2 < 1.

**Lemma A12 (p. 43).** Banach fixed point theorem: f has a fixed point in S_m under the same two assumptions (Eqs. 276, 277). Proof is by Lemmas A10 and A11.

**Contraction mapping with a fixed point (pp. 43 to 44).** The first l patterns are taken as the more probable cluster. Definitions: M = max ||x_i|| (Eq. 278), gamma = sum over i > l of p_i <= epsilon (279), 1 - gamma (280), normalised p~_i (281 to 282), centre m_x (283), m_max (284), and the weighted variance of the cluster (285). Eqs. 286 to 289 bound the convergence to the fixed point m*_x using ||J||_2 bounds in gamma and epsilon (Eqs. 287, 288). Eqs. 290 to 296 give the separation of the centre from the data and the bound epsilon = (N-l) exp(-beta(Delta_m - 2 max{||xi - m_x||, ||m*_x - m_x||} M)) (Eq. 296).

**A.1.6 and A.1.6.1 (pp. 44 to 55).** A.1.6 states the trade-off the authors draw from classical Hopfield networks and modern ones: small separation gives high storage capacity but slow convergence and higher retrieval error; large separation gives one-step retrieval with exponentially low error (p. 44). A.1.6.1 defines the pattern separation Delta_i (Eqs. 297, 298), the sphere S_i of radius 1/(beta N M) (Eq. 299), and "stored" and "retrieved" (Definition 5, p. 45). The storage condition is Eq. 300, its master form Eq. 302, the non-intersection condition Eq. 305, and Delta_min (Eqs. 306, 307).

**Theorem A3 (pp. 46 to 47).** For beta = 1, patterns on a sphere of radius M = 2 sqrt(d-1) with d >= 4, or M = 1.7 sqrt(d-1) with d >= 50, at least N = 2^{2(d-1)} patterns can be stored (Eq. 312). Proof: patterns equally spaced on the sphere with angle alpha_min (Eqs. 314 to 316), the largest N that satisfies the master inequality (Eq. 317), then a check at N = 2^{2(d-1)} (Eqs. 318, 319) with numerical verification of the sign of the difference for d = 4, K = 2 and d = 50, K = 1.7 (p. 47).

**Theorem A4 (p. 47).** For beta = 1 and M = 5 sqrt(d-1) with d >= 3, or M = 4 sqrt(d-1) with d >= 13, at least N = 2^{3(d-1)} patterns can be stored (Eq. 320). Proof by the same method with pi/4 in place of pi/2 (Eqs. 321, 322); numerical checks at d = 13, K = 4 and d = 3, K = 5.

**Storage capacity for random patterns (pp. 47 to 55).**

- Lemma A13 (p. 48, Eqs. 323, 324). Tail bound on alpha_min for random points on the sphere, cited as Proposition 3.5 of Brauchart et al. (2018).
- Lemma A14 (p. 48, Eqs. 325 to 328). Stirling-type bounds on kappa_d: 1/(exp(1/6) sqrt(e pi d)) <= kappa_d <= exp(1/12)/sqrt(2 pi d) < 1. Proof uses Eq. 326, the Stirling-type bound on Gamma, cited as Olver et al. (2010) (5.6.1).
- Lemma A15 (p. 49, Eqs. 329 to 332). cos(x) <= 1 - x^2/5 for 0 <= x <= pi, from the infinite product for cos (Olver et al. (2010) 4.22.2).
- Theorem A5 (pp. 49 to 50, Eqs. 333 to 336, main result). With failure probability 0 < p <= 1 and M = K sqrt(d-1), define a, b, c (Eq. 333; c uses the upper branch of the Lambert W function), require c >= (2/sqrt(p))^{4/(d-1)} (Eq. 334). Then with probability 1 - p, N >= sqrt(p) c^{(d-1)/4} (Eq. 335). The printed examples are c >= 3.1546 for beta = 1, K = 3, d = 20, p = 0.001, and c >= 1.3718 for beta = 1, K = 1, d = 75, p = 0.001. Proof: Eqs. 337 to 346 reduce the probability bound to a c + c ln c - b <= 0, solved by c-hat = b / W0(exp(a + ln b)) (Eq. 347).
- Corollary A1 (pp. 51 to 52, Eqs. 349 to 358). Explicit lower bound on c without the Lambert function, using the omega constant Omega = 0.56714329 and the bounds of Hoorfar and Hassani (2008) (Eqs. 352, 357). Printed examples: c >= 3.1444 (K = 3, d = 20, p = 0.001) and c >= 1.2585 (K = 1, d = 75, p = 0.001).
- Theorem A6 (pp. 52 to 54, Eqs. 359 to 376). Solves for the dimension d instead of the base: a, b defined by Eq. 359, d = 1 + W(a exp(-b))/a for a != 0 and d = 1 + exp(-b) for a = 0, with the condition in Eq. 360. Proof: Eqs. 362 to 375. The printed N bound at Eq. 376 is written with c-hat; see Uncertain.
- Corollary A2 (p. 54, Eqs. 377 to 382). Explicit d for a < 0 using the lower branch W_{-1} and the Alzahrani and Salem (2018) bound (Eq. 381). Printed: setting beta = 1, K = 3, c = 2, p = 0.001 gives d < 24.
- Lemma A16 (p. 54, Eq. 383). Lower bound on E[N^{2/(d-1)} alpha_min], cited as Proposition 3.6 of Brauchart et al. (2018). Constant C_{d-1}.
- Lemma A17 (p. 55, Eqs. 384 to 386). C_d >= 1 - ln(d+1)/d for d >= 2, from the Gamma recursion (Eq. 385).
- Theorem A7 (p. 55, Eqs. 387 to 392). Storage for the expected minimal separation: if inequality 387 holds for c >= 1, then N = c^{(d-1)/4} patterns are stored in expectation. Printed example: beta = 1, K = 3, c = 2 and d >= 17. Proof uses Jensen's inequality (Eq. 391) and Lemma A16 (Eq. 392).

**A.1.6.2 (pp. 56 to 57).** Retrieval with one update. Theorem A8 (p. 56, Eqs. 393 to 400) bounds ||f(xi) - x*_i|| by ||J^m||_2 ||xi - x*_i|| with an exponentially decaying J^m in Delta_i. The expected separation of two Gaussian random vectors is d and its variance 3d (Eqs. 398, 399, p. 56), so for random patterns with M = 2 sqrt(d-1) the Jacobian bound decays with d (Eq. 400). Theorem A9 (p. 57, Eqs. 401 to 405) gives the retrieval error ||f(xi) - x_i|| <= 2(N-1) exp(-beta(Delta_i - 2 max{...} M)) M and, under ||x_i - x*_i|| <= 1/(2 beta M) and ||x_i - xi|| <= 1/(2 beta M), the bound 2e(N-1) M exp(-beta Delta_i) (Eq. 402).

**A.1.7 (p. 57).** Three cases of associating sets: raw patterns with no associative mapping, one set mapped to the other or an association matrix W, and both sets mapped to a common space with W_Q and W_K. Case A.1.7.1 gives the update xi_new = X p with p = softmax(beta X^T xi) (Eqs. 406, 407) and its derivatives with respect to xi (Eq. 408) and to X (Eq. 409), which the text says allow the chain rule when a Hopfield layer is inside a deep network.

## Architecture and mechanisms

The only mechanism is the modern Hopfield update xi_new = X softmax(beta X^T xi) (Eqs. 406, 407, p. 57; the update rule itself is Eq. 92 in the main text, p. 45 cites it as "iteration (update rule) Eq. (92)"). Its pieces, as used on these pages:

- Softmax weights p_i over stored patterns, split into the first l (the cluster) and the rest (pp. 43 to 44, Eqs. 279 to 282).
- Pattern separation Delta_i or Delta_m: the gap between the self inner product x_i^T x_i and the largest inner product with another pattern, max_{j != i} x_i^T x_j (pp. 44, 45, Eqs. 290, 297).
- The sphere S_m of radius 1/(beta m_max) is invariant under f (Lemma A10, p. 39). S_i of radius 1/(beta N M) (Eq. 299, p. 45) is the neighbourhood of pattern x_i in which Definition 5 requires convergence; the text does not state that f maps S_i into itself.
- Jacobian J of f, its mean J^m, and its spectral-norm bound in gamma and epsilon (pp. 40 to 44, Eqs. 256, 271, 287, 288).
- Random patterns with norm M (or fixed norm on a sphere), with alpha_min the minimal angle (pp. 46 to 55).

## Equations

One row for every numbered equation on pp. 39 to 57, 173 rows. "Transcribed" gives the printed form in plain notation: sums, products and fractions are written inline; long chains are given in their first and last lines with the intermediate steps summarised in "Defines".

| Label as printed | What it defines | Equation transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| (237) | Separation Delta_m of centre from data x_j | Delta_m = min_{j,l<j} (1/2)(\|m_x\|^2 - \|x_j\|^2 + \|m_x - x_j\|^2) = (1/2)\|m_x\|^2 - (1/2) max_{j,l<j}(\|x_j\|^2 - \|m_x - x_j\|^2) | m_x centre, x_j data, l, Delta_m | 39 |
| (238) | Sphere S_m (Def. 4) | S_m := {xi : \|xi - m_x\| <= 1/(beta m_max)} | xi, m_x, beta, m_max | 39 |
| (239) | Separation condition A2 of Lemma A10 | Delta_m >= 2M/(beta m_max) - (1/beta) ln[(1 - beta m_max^2)/(2 beta (N-l) M max{m_max, 2M})] | M, N, l, m_max | 39 |
| (240) | Condition A3 | beta m_max^2 <= 1 | beta, m_max | 39 |
| (241) | Separation of xi from rest | tilde-Delta_m = min_{j,l<j}(xi^T m_x - xi^T x_j) | xi, x_j | 39 |
| (242) | Cauchy-Schwarz bound | \|xi^T x_j - m_x^T x_j\| <= \|xi - m_x\| \|x_j\| <= \|xi - m_x\| M | M | 39 |
| (243) | Lower bound on tilde-Delta_m | tilde-Delta_m >= Delta_m - 2\|xi - m_x\| M >= Delta_m - 2M/(beta m_max) (chain with min over j,l<j) | Delta_m, M | 39 |
| (244) | Mass of first l patterns | sum_{i<=l} p_i >= 1 - (N-l) exp(-beta tilde-Delta_m) = 1 - tilde-epsilon | p_i, N, l | 39 |
| (245) | Mass of patterns after l | sum_{i=l+1}^{N} p_i <= (N-l) exp(-beta tilde-Delta_m) = tilde-epsilon | p_i | 39 |
| (246) | Distance of f(xi) from centre | \|m_x - f(xi)\| <= m_max + 2 tilde-epsilon M <= m_max + 2(N-l) exp(-beta(Delta_m - 2M/(beta m_max))) M | tilde-epsilon, f | 39 |
| (247) | Chain to the sphere bound (Lemma A10) | \|m_x - f(xi)\| <= m_max + 2(N-l) exp(-beta(Delta_m - 2M/(beta m_max))) M, expanded with (239) to m_max + (1 - beta m_max^2)/(beta m_max) = 1/(beta m_max) | m_max, N, l | 40 |
| (248) | Definition of m_max | m_max = max_{1<=i<=l} \|x_i - m_x\| | x_i, m_x | 40 |
| (249) | m_max with centre written out | m_max = max_i \|x_i - (1/l) sum_{j=1}^{l} x_j\| | l | 40 |
| (250) | Centre differences | m_max = max_i \|(1/l) sum_{j=1}^{l} (x_i - x_j)\| | l | 40 |
| (251) | Pairwise bound | m_max <= max_{1<=i,j<=l} \|x_i - x_j\| | x_i, x_j | 40 |
| (252) | Triangle bound | m_max <= max_i \|x_i\| + max_j \|x_i\| | x_i | 40 |
| (253) | Norm bound | m_max <= 2M | M | 40 |
| (254) | Lemma A11 condition A1 | Delta_m >= 2M/(beta m_max) - (1/beta) ln[(1 - beta m_max^2)/(2 beta (N-l) M max{m_max, 2M})] | as (239) | 40 |
| (255) | Lemma A11 condition A2 | beta m_max^2 <= 1 | beta, m_max | 40 |
| (256) | Mean value theorem for f | f(xi) = f(m_x) + J^m (xi - m_x), J^m = integral_0^1 J(lambda xi + (1-lambda) m_x) d lambda | J, J^m | 40 |
| (257) | Contraction inequality | \|f(xi) - f(m_x)\| <= \|J^m\|_2 \|xi - m_x\| | J^m | 40 |
| (258) | Separation of tilde-xi | tilde-Delta_m = min_{j,l<j}(tilde-xi^T m_x - tilde-xi^T x_j), tilde-xi = lambda xi + (1-lambda) m_x, lambda in [0,1] | lambda, tilde-xi | 41 |
| (259) | Definition of tilde-epsilon | tilde-epsilon = (N-l) exp(-beta tilde-Delta_m) | tilde-epsilon | 41 |
| (260) | Mass of first l patterns at tilde-xi | sum_{i<=l} p_i(tilde-xi) >= 1 - (N-l) exp(-beta tilde-Delta_m) = 1 - tilde-epsilon | p_i | 41 |
| (261) | Mass of patterns after l at tilde-xi | sum_{i=l+1}^{N} p_i(tilde-xi) <= (N-l) exp(-beta tilde-Delta_m) = tilde-epsilon | p_i | 41 |
| (262) | Cauchy-Schwarz for tilde-xi | \|tilde-xi^T x_j - m_x^T x_j\| <= \|tilde-xi - m_x\| M | tilde-xi | 41 |
| (263) | Lower bound on tilde-Delta_m | tilde-Delta_m >= Delta_m - 2\|tilde-xi - m_x\| M | Delta_m | 41 |
| (264) | Upper bound on tilde-epsilon | tilde-epsilon <= (N-l) exp(-beta(Delta_m - 2\|xi - m_x\| M)) <= (N-l) exp(-beta(Delta_m - 2M/(beta m_max))) | xi | 41 |
| (265) | Sphere S_i bound used in (264) | \|xi - m_x\| <= 1/(beta m_max) | xi | 41 |
| (266) | Product of (265) | 2\|xi - m_x\| M <= 2M/(beta m_max) | M | 41 |
| (267) | Upper bound on tilde-Delta_m (opposite sign) | tilde-Delta_m >= Delta_m + 2\|tilde-xi - m_x\| M >= Delta_m + 2\|xi - m_x\| M | Delta_m | 41 |
| (268) | Lower bound on tilde-epsilon | tilde-epsilon >= (N-l) exp(-beta(Delta_m + 2M/(beta m_max))) | Delta_m | 41 |
| (269) | Sphere bound used in (268) | \|xi - m_x\| <= 1/(beta m_max) | xi | 41 |
| (270) | Product of (269) | 2\|xi - m_x\| M <= 2M/(beta m_max) | M | 42 |
| (271) | Jacobian bound (Lemma A8) | \|J(tilde-xi)\|_2 <= beta(m_max^2 + tilde-epsilon 2(2 - tilde-epsilon) M^2) = beta(m_max^2 + 4 tilde-epsilon M^2 - 2 tilde-epsilon^2 M^2), then bounded by beta(m_max^2 + (N-l) exp(-beta(Delta_m - 2M/(beta m_max))) 4M^2 - 2(N-l)^2 exp(-2beta(Delta_m + 2M/(beta m_max))) M^2) | J, tilde-epsilon | 42 |
| (272) | Mean Jacobian bound | \|J^m\|_2 <= beta(m_max^2 + (N-l) exp(-beta(Delta_m - 2M/(beta m_max))) 4M^2 - 2(N-l)^2 exp(-2beta(Delta_m + 2M/(beta m_max))) M^2) | J^m | 42 |
| (273) | Assumption restated | Delta_m >= 2M/(beta m_max) - (1/beta) ln[(1 - beta m_max^2)/(2 beta (N-l) M max{m_max, 2M})] | as (239) | 42 |
| (274) | Rearranged (273) | Delta_m - 2M/(beta m_max) >= -(1/beta) ln[(1 - beta m_max^2)/(2 beta (N-l) M max{m_max, 2M})] | Delta_m | 42 |
| (275) | Spectral-norm bound, chain to < 1 | \|J^m\|_2 <= beta m_max^2 + 1 - beta m_max^2 - beta 2(N-l)^2 exp(-2beta(Delta_m + 2M/(beta m_max))) M^2 = 1 - beta 2(N-l)^2 exp(-2beta(Delta_m + 2M/(beta m_max))) M^2 < 1 | J^m | 42 |
| (276) | Lemma A12 condition A1 | Δ_m ≥ 2M/(β m_max) − (1/β) ln( (1 − β m_max^2) / (2 β (N−l) M max{m_max, 2M}) ) | Δ_m | 43 |
| (277) | Lemma A12 condition A2 | beta m_max^2 <= 1 | beta, m_max | 43 |
| (278) | Radius bound M | M := max_i \|x_i\| | M | 43 |
| (279) | Probability of patterns after l | gamma = sum_{i=l+1}^{N} p_i <= epsilon | gamma, epsilon | 43 |
| (280) | Probability of first l patterns | 1 - gamma = sum_{i=1}^{l} p_i >= 1 - epsilon | gamma | 43 |
| (281) | Normalised probabilities | tilde-p_i := p_i/(1 - gamma) <= p_i/(1 - epsilon) | tilde-p_i | 43 |
| (282) | Normalisation | sum_{i=1}^{l} tilde-p_i = 1 | tilde-p_i | 43 |
| (283) | Centre of first l patterns | m_x = (1/l) sum_{i=1}^{l} x_i | m_x | 43 |
| (284) | Maximal distance to centre | m_max = max_{1<=i<=l} \|x_i - m_x\| | m_max | 43 |
| (285) | Weighted variance of first l patterns | Var_{tilde-p}[x_{1:l}] = sum_i tilde-p_i x_i x_i^T - (sum_i tilde-p_i x_i)(sum_i tilde-p_i x_i)^T = sum_i tilde-p_i (x_i - sum_j tilde-p_j x_j)(x_i - sum_j tilde-p_j x_j)^T | tilde-p_i, x_i | 43 |
| (286) | Distance to fixed point | \|f(xi) - m*_x\| = \|f(xi) - f(m*_x)\| <= \|J^m\|_2 \|xi - m*_x\| | m*_x | 44 |
| (287) | gamma-bound on J | \|J\|_2 <= beta((1 - gamma) m_max^2 + gamma 2(2 - gamma) M^2) | gamma | 44 |
| (288) | epsilon-bound on J | \|J\|_2 <= beta(m_max^2 + epsilon 2(2 - epsilon) M^2) | epsilon | 44 |
| (289) | Contraction condition | beta m_max^2 < 1 | beta, m_max | 44 |
| (290) | Separation of centre from data | Delta_m = min_{j,l<j}(m_x^T m_x - m_x^T x_j) = m_x^T m_x - max_{j,l<j} m_x^T x_j | m_x, x_j | 44 |
| (291) | Separation of tilde-x | tilde-Delta_m = min_{j,l<j}(tilde-x^T m_x - tilde-x^T x_j), tilde-x = lambda xi + (1-lambda) m*_x | tilde-x | 44 |
| (292) | Cauchy-Schwarz for tilde-x | \|tilde-x^T x_j - m_x^T x_j\| <= \|tilde-x - m_x\| \|x_j\| <= \|tilde-x - m_x\| M | tilde-x | 44 |
| (293) | Lower bound on tilde-Delta_m | tilde-Delta_m >= Delta_m - 2\|tilde-x - m_x\| M | Delta_m | 44 |
| (294) | Distance of tilde-x from centre | \|tilde-x - m_x\| = \|lambda xi + (1-lambda) m*_x - m_x\| <= lambda\|xi - m_x\| + (1-lambda)\|m*_x - m_x\| <= max{\|xi - m_x\|, \|m*_x - m_x\|} | m*_x | 44 |
| (295) | Separation with the max | tilde-Delta_m >= Delta_m - 2 max{\|xi - m_x\|, \|m*_x - m_x\|} M | Delta_m | 44 |
| (296) | epsilon for the fixed-point convergence | epsilon = (N-l) exp(-beta(Delta_m - 2 max{\|xi - m_x\|, \|m*_x - m_x\|} M)) | epsilon, N, l | 44 |
| (297) | Separation of pattern x_i | Delta_i = min_{j,j!=i}(x_i^T x_i - x_i^T x_j) = x_i^T x_i - max_{j,j!=i} x_i^T x_j | x_i | 45 |
| (298) | Half-squared-norm form | Delta_i = min_{j,j!=i} (1/2)(\|x_i\|^2 - \|x_j\|^2 + \|x_i - x_j\|^2) = (1/2)\|x_i\|^2 - (1/2) max_{j,j!=i}(\|x_j\|^2 - \|x_i - x_j\|^2) | x_i, x_j | 45 |
| (299) | Sphere S_i (Def. 5 context) | S_i = {xi : \|xi - x_i\| <= 1/(beta N M)} | N, M | 45 |
| (300) | Storage (Banach) condition | Delta_i >= 2/(beta N) + (1/beta) ln(2(N-1) N beta M^2) | N, beta, M | 45 |
| (301) | Replacing (N-1)N by N^2 | 2/(beta N) + (1/beta) ln(2 N^2 beta M^2) > 2/(beta N) + (1/beta) ln(2(N-1) N beta M^2) | N | 45 |
| (302) | Master inequality | Delta_i >= 2/(beta N) + (1/beta) ln(2 N^2 beta M^2) | N, beta, M | 45 |
| (303) | Sphere overlap bound | \|x_i - x_j\| <= 2/(beta N M) | N, M | 45 |
| (304) | Cauchy-Schwarz bound on Delta_i | Delta_i <= x_i^T (x_i - x_j) <= \|x_i\| \|x_i - x_j\| <= M 2/(beta N M) = 2/(beta N) | M | 45 |
| (305) | Non-intersection condition | 1 < 2(N-1) N beta M^2 | N, beta, M | 45 |
| (306) | Minimum separation | Delta_min = min_{1<=i<=N} Delta_i | Delta_min | 45 |
| (307) | Master inequality for Delta_min | Delta_min >= 2/(beta N) + (1/beta) ln(2 N^2 beta M^2) | Delta_min | 46 |
| (308) | Patterns on a sphere | for all i: \|x_i\| = M | M | 46 |
| (309) | Minimal angle | alpha_min = min_{1<=i<j<=N} alpha_ij | alpha_ij | 46 |
| (310) | Delta_min on the sphere | Delta_min = min_{i<j} M^2(1 - cos(alpha_ij)) = M^2(1 - cos(alpha_min)) | alpha_ij | 46 |
| (311) | Master inequality on the sphere | M^2(1 - cos(alpha_min)) >= 2/(beta N) + (1/beta) ln(2 N^2 beta M^2) | alpha_min | 46 |
| (312) | Theorem A3 capacity (placed patterns) | N = 2^{2(d-1)} | d | 46 |
| (313) | Proof: master inequality for random patterns | M^2(1 - cos(alpha_min)) >= 2/(beta N) + (1/beta) ln(2 N^2 beta M^2) | alpha_min | 46 |
| (314) | Equidistant placement | for all i: min_{j,j!=i} alpha_ij = alpha_min | alpha_min | 46 |
| (315) | Number of points on the sphere | N = (2 pi / alpha_min)^{d-1} | d | 46 |
| (316) | Angle from N | alpha_min = 2 pi / N^{1/(d-1)} | N, d | 46 |
| (317) | Largest N for placed patterns | M^2(1 - cos(2 pi / N^{1/(d-1)})) >= 2/(beta N) + (1/beta) ln(2 N^2 beta M^2) | N, d, M | 47 |
| (318) | At N = 2^{2(d-1)} | M^2(1 - cos(pi/2)) >= 2/(beta 2^{3(d-1)}) + (1/beta) ln(2 beta M^2) + (1/beta) 4(d-1) ln 2 | d, M | 47 |
| (319) | Equivalent form | beta M^2 >= 1/(2^{2(d-1)-1}) + ln(2 beta M^2) + 4(d-1) ln 2 | d, M | 47 |
| (320) | Theorem A4 capacity | N = 2^{3(d-1)} | d | 47 |
| (321) | At N = 2^{3(d-1)} | M^2(1 - cos(pi/4)) >= 2/(beta 2^{3(d-1)}) + (1/beta) ln(2 beta M^2) + (1/beta) 6(d-1) ln 2 | d, M | 47 |
| (322) | Equivalent form | beta M^2 (1 - sqrt(2)/2) >= 1/(2^{3(d-1)-1}) + ln(2 beta M^2) + 6(d-1) ln 2 | d, M | 47 |
| (323) | kappa_d (Lemma A13) | kappa_d := (1/(d sqrt(pi))) Gamma((d+1)/2)/Gamma(d/2) | d | 48 |
| (324) | Tail bound on alpha_min (Brauchart et al.) | Pr(N^{2/(d-1)} alpha_min >= delta) >= 1 - (kappa_{d-1}/2) delta^{d-1}, given (kappa_{d-1}/2) delta^{d-1} <= 1 | delta, d | 48 |
| (325) | Bounds on kappa_d (Lemma A14) | 1/(exp(1/6) sqrt(e pi d)) <= kappa_d <= exp(1/12)/sqrt(2 pi d) < 1 | d | 48 |
| (326) | Stirling-type bound on Gamma | 1 < Gamma(x) (2 pi)^{-1/2} x^{1/2 - x} exp(x) < exp(1/(12x)), x > 0 | x | 48 |
| (327) | Upper bound on kappa_d | kappa_d < (1/(d sqrt(pi))) [exp(1/(6(d+1))) exp(-(d+1)/2) ((d+1)/2)^{(d+1)/2}] / [exp(-d/2) (d/2)^{d/2 - 1/2}] = (1/(d sqrt(pi e))) exp(1/(6(d+1))) (1 + 1/d)^{d/2} sqrt(d/2) <= exp(1/12)/(sqrt(2 pi) sqrt(d)) | d | 48 |
| (328) | Lower bound on kappa_d | kappa_d > (1/(d sqrt(pi))) exp(-(d+1)/2) ((d+1)/2)^{(d+1)/2} / [exp(1/6d) exp(-d/2) (d/2)^{d/2 - 1/2}] = (1/(d sqrt(pi e))) exp(-1/(6d)) (1 + 1/d)^{d/2} sqrt(d/2) >= 1/(exp(1/6) sqrt(e pi d)) | d | 48 |
| (329) | Cosine bound (Lemma A15) | cos(x) <= 1 - x^2/5, 0 <= x <= pi | x | 49 |
| (330) | Infinite product for cos | cos(x) = prod_{n=1}^{inf} (1 - 4x^2/((2n-1)^2 pi^2)) | x, n | 49 |
| (331) | Factor bound | 1 - 4x^2/((2n-1)^2 pi^2) <= 1 for \|x\| <= pi, n >= 2 | x, n | 49 |
| (332) | Chain to the cosine bound | cos(x) <= (1 - 4x^2/pi^2)(1 - 4x^2/(9 pi^2)) = 1 - 40x^2/(9 pi^2) + 16x^4/(9 pi^4) <= 1 - 24x^2/(9 pi^2) <= 1 - x^2/5 | x | 49 |
| (333) | Theorem A5 definitions of a, b, c | a := (2/(d-1))(1 + ln(2 beta K^2 p (d-1))), b := 2 K^2 beta/5, c := b / W_0(exp(a + ln b)); M := K sqrt(d-1) | a, b, c, K, beta, p, d | 49 |
| (334) | Condition on c (Theorem A5) | c >= (2/sqrt(p))^{4/(d-1)} | c, p, d | 49 |
| (335) | Stored count (Theorem A5) | N >= sqrt(p) c^{(d-1)/4} | N, p, c | 49 |
| (336) | Probability statement (Theorem A5 proof) | Pr(M^2(1 - cos(alpha_min)) >= 2/(beta N) + (1/beta) ln(2 N^2 beta M^2)) >= 1 - p | p | 49 |
| (337) | Cosine bound applied | 1 - cos(alpha_min) >= (1/5) alpha_min^2 | alpha_min | 50 |
| (338) | Probability statement with alpha^2 | Pr(M^2 alpha_min^2/5 >= 2/(beta N) + (1/beta) ln(2 N^2 beta M^2)) >= 1 - p | M, N | 50 |
| (339) | Equivalent form | Pr(N^{2/(d-1)} alpha_min >= sqrt(5) N^{2/(d-1)}/M (2/(beta N) + (1/beta) ln(2 N^2 beta M^2))^{1/2}) >= 1 - p | N, M | 50 |
| (340) | Tail bound (324) applied | Pr(...) >= 1 - (kappa_{d-1}/2) 5^{(d-1)/2} N^2 M^{-(d-1)} (2/(beta N) + (1/beta) ln(2 N^2 beta M^2))^{(d-1)/2} | kappa_{d-1} | 50 |
| (341) | Sufficient condition | (kappa_{d-1}/2) 5^{(d-1)/2} N^2 M^{-(d-1)} (2/(beta N) + (1/beta) ln(2 N^2 beta M^2))^{(d-1)/2} - p <= 0 | N, M, p | 50 |
| (342) | Inserting N = sqrt(p) c^{(d-1)/4} | 5^{(d-1)/2} p c^{(d-1)/2} M^{-(d-1)} (1/beta + (1/beta) ln(2 p c^{(d-1)/2} beta M^2))^{(d-1)/2} <= p | c, p | 50 |
| (343) | Divided by p, M = K sqrt(d-1) | (5c)/(K^2 (d-1)) (1/beta + (1/beta) ln(2 beta c^{(d-1)/2} p K^2 (d-1))) - 1 <= 0 | c, K | 50 |
| (344) | Simplified inequality | a c + c ln(c) - b <= 0 | a, b, c | 50 |
| (345) | Root equation | a c-hat + c-hat ln(c-hat) - b = 0 | c-hat | 50 |
| (346) | Lambert W solution chain | a + ln(c-hat) = b/c-hat, then b/c-hat exp(b/c-hat) = exp(a + ln b), so b/c-hat = W_0(exp(a + ln b)) | c-hat | 50 |
| (347) | Solution for c-hat | c-hat = b / W_0(exp(a + ln b)) | b | 51 |
| (348) | Storage bound from c-hat | N >= sqrt(p) c-hat^{(d-1)/4} | p, c-hat | 51 |
| (349) | Corollary A1 explicit c | c = b ln[(Omega exp(a + ln b) + 1)/(Omega(1 + Omega))]^{-1} for a + ln b <= 0; c = b (a + ln b)^{-(a + ln b)/(a + ln b + 1)} for a + ln b > 0 | Omega, a, b | 51 |
| (350) | Condition on c (Cor. A1) | c >= (2/sqrt(p))^{4/(d-1)} | c, p | 51 |
| (351) | Stored count (Cor. A1) | N >= sqrt(p) c^{(d-1)/4} | N, p | 51 |
| (352) | Hoorfar and Hassani bound (Thm 2.3) | W_0(exp(u)) <= ln((exp(u) + y)/(1 + ln y)), for real u and y > 1/e | u, y | 51 |
| (353) | Choice of y | y = 1/W_0(1) = 1/Omega = exp(Omega) = -1/ln(Omega) approx 1.76322 | y, Omega | 51 |
| (354) | Omega constant | Omega = (integral_{-inf}^{inf} dt/((e^t - t)^2 + pi^2))^{-1} - 1 approx 0.56714329 | Omega | 51 |
| (355) | Upper bound on W_0 on [0,1] | W_0(exp(u)) <= ln((exp(u) + 1/Omega)/(1 + ln(1/Omega))) = ln((Omega exp(u) + 1)/(Omega(1 + Omega))) | u | 51 |
| (356) | Tightness at u = 0 | ln((Omega + 1)/(Omega(1 + Omega))) = ln(1/Omega) = -ln(Omega) = Omega = W_0(1) | Omega | 52 |
| (357) | Hoorfar and Hassani Cor. 2.6 | W_0(exp(u)) <= u^{u/(1+u)} for u > 0 | u | 52 |
| (358) | W_0 bound used for Cor. A1 | W_0(exp(a + ln b)) <= {ln[(Omega exp(a + ln b) + 1)/(Omega(1 + Omega))]^{-1} for a + ln b <= 0; (a + ln b)^{-(a + ln b)/(a + ln b + 1)} for a + ln b > 0} | a, b | 52 |
| (359) | Theorem A6 definitions and d | a := ln(c)/2 - K^2 beta/(5c), b := 1 + ln(2 p beta K^2), d = 1 + (1/a) W(a exp(-b)) for a != 0; d = 1 + exp(-b) for a = 0 | a, b, d, c | 52 |
| (360) | Conditions (Theorem A6) | c >= (2/sqrt(p))^{4/(d-1)}, and -1/e <= a exp(-b) | c, p, a, b | 52 |
| (361) | Stored count (Theorem A6) | N >= sqrt(p) c^{(d-1)/4} | N, p | 52 |
| (362) | Master inequality probability (Thm A6 proof) | Pr(M^2(1 - cos(alpha_min)) >= 2/(beta N) + (1/beta) ln(2 N^2 beta M^2)) >= 1 - p | p | 52 |
| (363) | Cosine bound | 1 - cos(alpha_min) >= (1/5) alpha_min^2 | alpha_min | 52 |
| (364) | Probability statement with alpha^2 | Pr(M^2 alpha_min^2/5 >= 2/(beta N) + (1/beta) ln(2 N^2 beta M^2)) >= 1 - p | M, N | 52 |
| (365) | Equivalent form | Pr(N^{2/(d-1)} alpha_min >= sqrt(5) N^{2/(d-1)}/M (2/(beta N) + (1/beta) ln(2 N^2 beta M^2))^{1/2}) >= 1 - p | N, M | 53 |
| (366) | Tail bound (324) applied | Pr(...) >= 1 - (kappa_{d-1}/2) 5^{(d-1)/2} N^2 M^{-(d-1)} (2/(beta N) + (1/beta) ln(2 N^2 beta M^2))^{(d-1)/2} | kappa_{d-1} | 53 |
| (367) | Sufficient condition | (kappa_{d-1}/2) 5^{(d-1)/2} N^2 M^{-(d-1)} (...)^{(d-1)/2} - p <= 0 | N, M, p | 53 |
| (368) | Inserting N = sqrt(p) c^{(d-1)/4} | 5^{(d-1)/2} p c^{(d-1)/2} M^{-(d-1)} (1/beta + (1/beta) ln(2 p c^{(d-1)/2} beta M^2))^{(d-1)/2} <= p | c, p | 53 |
| (369) | Divided by p, M = K sqrt(d-1) | (5c)/(K^2 (d-1)) (1/beta + (1/beta) ln(2 beta c^{(d-1)/2} p K^2 (d-1))) - 1 <= 0 | c, K | 53 |
| (370) | Reformulated | 1 + ln(2 p beta c^{(d-1)/2} K^2 (d-1)) - (d-1) K^2 beta/(5c) <= 0 | d, c | 53 |
| (371) | Theorem A6 a and b | a := ln(c)/2 - K^2 beta/(5c), b := 1 + ln(2 p beta K^2) | a, b | 53 |
| (372) | Inequality in d | ln(d-1) + a(d-1) + b <= 0 | d, a, b | 53 |
| (373) | Root equation in d | ln(d-hat - 1) + a(d-hat - 1) + b = 0 | d-hat | 53 |
| (374) | Solve for a != 0 | a(d-hat - 1) + ln(d-hat - 1) = -b, so (d-hat - 1) exp(a(d-hat - 1)) = exp(-b), so a(d-hat - 1) exp(a(d-hat - 1)) = a exp(-b), so d-hat - 1 = (1/a) W(a exp(-b)), so d-hat = 1 + (1/a) W(a exp(-b)) | d-hat | 53 |
| (375) | Solution for d-hat | d-hat = 1 + (1/a) W(a exp(-b)) | a, b | 54 |
| (376) | Storage bound from d-hat (as printed) | N >= sqrt(p) c-hat^{(d-1)/4} | p, c-hat | 54 |
| (377) | Corollary A2 explicit d (a < 0) | d = 1 + (1/a)(-ln(-a) + b) | a, b | 54 |
| (378) | Conditions (Cor. A2) | c >= (2/sqrt(p))^{4/(d-1)}, -1/e <= a exp(-b), a < 0 | c, p, a, b | 54 |
| (379) | Stored count (Cor. A2) | N >= sqrt(p) c^{(d-1)/4} | N, p | 54 |
| (380) | Lower branch form | d = 1 + W_{-1}(a exp(-b))/a = 1 + W_{-1}(-exp(-(-ln(-a) + b - 1) - 1))/a | a, b | 54 |
| (381) | Alzahrani and Salem bound (Thm 3.1) | -(e/(e-1))(u + 1) < W_{-1}(-exp(-u - 1)) < -(u + 1), for u > 0 | u | 54 |
| (382) | Lower bound on d | d > 1 + (-ln(-a) + b)/a | a, b | 54 |
| (383) | Lemma A16 expectation bound (Prop. 3.6) | E[N^{2/(d-1)} alpha_min] >= (Gamma(d/2)/(2(d-1) sqrt(pi) Gamma((d-1)/2)))^{-1/(d-1)} Gamma(1 + 1/(d-1)) d^{-1/(d-1)}/Gamma(2 + 1/(d-1)) := C_{d-1}; valid for N >= 2, d >= 2 | d, N | 54 |
| (384) | Lemma A17 | C_d >= 1 - ln(d+1)/d, d >= 2 | d | 55 |
| (385) | Gamma recursion | Gamma(x + 1) = x Gamma(x) | x | 55 |
| (386) | Chain for C_d | C_d >= (2 sqrt(d))^{1/d} Gamma(1 + 1/d) (d+1)^{-1/d}/Gamma(2 + 1/d) = (2 sqrt(d))^{1/d} (d+1)^{-1/d}/(1 - 1/d) > (d+1)^{1/d} = exp(-(1/d) ln(d+1)) >= 1 - (1/d) ln(d+1) | d | 55 |
| (387) | Theorem A7 condition | (1/5)(d-1) K^2 c^{-1} (1 - ln(d-1)/(d-1))^2 >= 2/(beta c^{(d-1)/4}) + (1/beta) ln(2 c^{(d-1)/2} beta (d-1) K^2) | c, K, d, beta | 55 |
| (388) | Stored count (Thm A7) | N = c^{(d-1)/4} | N, c | 55 |
| (389) | Expected minimal distance | E[Delta_min] = E[M^2(1 - cos(alpha_min))] = M^2(1 - E[cos(alpha_min)]) | Delta_min | 55 |
| (390) | Expected master inequality | M^2(1 - E[cos(alpha_min)]) >= 2/(beta N) + (1/beta) ln(2 N^2 beta M^2) | N | 55 |
| (391) | Jensen bound | 1 - E[cos(alpha_min)] >= (1/5) E[alpha_min^2] >= (1/5) E[alpha_min]^2 | alpha_min | 55 |
| (392) | Lower bound on E[alpha_min]^2 | E[alpha_min]^2 >= N^{-4/(d-1)} E[N^{2/(d-1)} alpha_min]^2 >= N^{-4/(d-1)} C_{d-1}^2 >= N^{-4/(d-1)} (1 - ln(d-1)/(d-1))^2, for large d | N, d | 55 |
| (393) | Retrieval distance (Thm A8) | \|f(xi) - x*_i\| <= \|J^m\|_2 \|xi - x*_i\| | x*_i, xi | 56 |
| (394) | Jacobian bound (Thm A8) | \|J^m\|_2 <= 2 beta N M^2 (N-1) exp(-beta(Delta_i - 2 max{\|xi - x_i\|, \|x*_i - x_i\|} M)) | Delta_i, N, M | 56 |
| (395) | Same bound from Eq. (180) (proof) | \|J^m\|_2 <= 2 beta N M^2 (N-1) exp(-beta(Delta_i - 2 max{\|xi - x_i\|, \|x*_i - x_i\|} M)) | as (394) | 56 |
| (396) | Iterate closer to fixed point | \|f(xi) - x*_i\| <= \|J^m\|_2 \|xi - x*_i\| | x*_i | 56 |
| (397) | Separation of x_i | Delta_i = min_{j,j!=i}(x_i^T x_i - x_i^T x_j) = x_i^T x_i - max_{j,j!=i} x_i^T x_j | x_i | 56 |
| (398) | Expected separation of Gaussian vectors | E[x^T x - x^T y] = sum_j E[x_j^2] + sum_j E[x_j] sum_j E[y_j] = d | x, y, d | 56 |
| (399) | Variance of the separation | Var[x^T x - x^T y] = E[(x^T x - x^T y)^2] - d^2 = (terms in E[x_j^4], E[x_j^2]E[x_k^2], E[x_j^3]E[y_j], E[x_j^2]E[y_j^2], ...) = 3d + d(d-1) + d - d^2 = 3d | x, y | 56 |
| (400) | Jacobian bound with expected separation | \|J^m\|_2 <= 2 beta N M^2 (N-1) exp(-beta(d - 2 max{\|xi - x_i\|, \|x*_i - x_i\|} M)) | d, N, M | 56 |
| (401) | Retrieval error (Thm A9) | \|f(xi) - x_i\| <= 2(N-1) exp(-beta(Delta_i - 2 max{\|xi - x_i\|, \|x*_i - x_i\|} M)) M | Delta_i, N | 57 |
| (402) | Retrieval error under closeness | \|x_i - x*_i\| <= 2e(N-1) M exp(-beta Delta_i), given \|x_i - x*_i\| <= 1/(2 beta M) and \|x_i - xi\| <= 1/(2 beta M) | Delta_i, N, M | 57 |
| (403) | Lemma A4 bound | \|x_i - f(xi)\| <= 2 epsilon M | epsilon, M | 57 |
| (404) | epsilon for retrieval error | epsilon = (N-1) exp(-beta(Delta_i - 2 max{\|xi - x_i\|, \|x*_i - x_i\|} M)) | epsilon, N | 57 |
| (405) | Closeness case | epsilon <= e(N-1) M exp(-beta Delta_i) | epsilon | 57 |
| (406) | Update rule, no associative mapping | xi_new = X p | X, p | 57 |
| (407) | Softmax weights | p = softmax(beta X^T xi) | beta, X, xi | 57 |
| (408) | Derivative w.r.t. xi | d xi_new / d xi = beta X (diag(p) - p p^T) X^T | X, p | 57 |
| (409) | Derivative w.r.t. X | d(a^T xi_new)/dX = a p^T + beta X (diag(p) - p p^T)(xi^T a) | a, X, p | 57 |

## Parameters

No constant is given a value in the general statements. The numerical values that appear are the examples inside the theorems and their proofs. Each is listed once, with the place it is used.

- beta: inverse temperature of the update; general positive parameter. Set to 1 in Theorems A3 to A7 examples (pp. 47, 49, 50, 55).
- M: radius of the stored patterns, M = max_i ||x_i||; M = K sqrt(d-1) in Theorems A5 to A7 (p. 49 onward); M = 2 sqrt(d-1) in Theorem A3 and in the text before Theorem A8 (pp. 46, 56); M = 1.7 sqrt(d-1) (Thm A3, d >= 50); M = 5 sqrt(d-1) and M = 4 sqrt(d-1) (Thm A4). Used throughout.
- K: M = K sqrt(d-1) proportionality constant. Example values: K = 2 (d = 4, p. 47), K = 1.7 (d = 50, p. 47), K = 4 (d = 13, p. 47), K = 5 (d = 3, p. 47), K = 3 (d = 20, p. 49; Cor. A2 with c = 2, p. 54), K = 1 (d = 75, p. 49).
- d: dimension of the pattern space; example d = 4, 50, 13, 3, 20, 75, 17 (pp. 47, 49, 55).
- p: failure probability, 0 < p <= 1; example p = 0.001 (pp. 49, 51, 54).
- c: base of the exponential storage; examples c = 2 (p. 55, p. 54) and the lower bounds c >= 3.1546 (K = 3, d = 20, p. 49), c >= 1.3718 (K = 1, d = 75, p. 49), c >= 3.1444 (Cor. A1, p. 51), c >= 1.2585 (Cor. A1, p. 51).
- N: number of stored patterns; N = 2^{2(d-1)} (Thm A3, p. 46), N = 2^{3(d-1)} (Thm A4, p. 47), N = c^{(d-1)/4} (Thm A7, p. 55).
- Omega: omega constant, 0.56714329 (Eq. 354, p. 51). y = 1/Omega approx 1.76322 (Eq. 353, p. 51).
- kappa_d: defined in Eq. 323; bounds in Eq. 325 (p. 48). Used in Eqs. 324, 340, 366.
- epsilon, gamma, lambda, tilde-epsilon: smoothing quantities in [0,1] (pp. 39 to 44, 57).
- Constants in the cosine bound: 1/5 in Eq. 329 (p. 49), 2 in Eqs. 271 to 296 (from Lemma A8 and the Cauchy-Schwarz steps).
- Constants in Eq. 318 to 322: 2^{2(d-1)}, 2^{3(d-1)}, 4(d-1) ln 2, 6(d-1) ln 2 (pp. 47).

## Figures and tables

No figure appears on pp. 39 to 57. The page images show only typeset equations, theorem statements and proofs. The one table-like structure is the set of equations in this note.

## Simulations

None on these pages. The segment is entirely analytic. The numerical checks in the proofs of Theorems A3 and A4 (p. 47) are sign checks on closed-form expressions at chosen values of d, K and beta. They are not simulations and report only that the inequality holds.

## Claims, predictions, limits

Claims the authors make on these pages, as printed:

- The update f maps S_m into itself under conditions A2 and A3 of Lemma A10, and is a contraction on S_m under Lemma A11 (pp. 39 to 43). Banach's theorem then gives a fixed point in S_m (Lemma A12, p. 43).
- Under the separation condition (239) and beta m_max^2 < 1 (Eq. 289, p. 44), the iteration is a contraction and the fixed point of the cluster is reached geometrically (p. 44).
- Exponentially many patterns can be stored: placed patterns on a sphere of radius M = 2 sqrt(d-1) store N = 2^{2(d-1)} (Thm A3); with M = 5 sqrt(d-1), N = 2^{3(d-1)} (Thm A4).
- For random patterns on the sphere, N >= sqrt(p) c^{(d-1)/4} with probability 1 - p (Thms A5, A6; Cors A1, A2). The dimension d must be large enough for the stated c, and the authors give the example d < 24 for c = 2, K = 3, p = 0.001 (Cor A2).
- The expected minimal separation allows N = c^{(d-1)/4} patterns (Thm A7).
- Retrieval with one update and exponentially small error once Delta_i is large (p. 44 and Thms A8, A9, pp. 56 to 57).
- The Jacobian of the update decays exponentially with d when M = 2 sqrt(d-1) (p. 56, Eq. 400). The authors call this a Lipschitz constant that "decreases exponentially with the dimension" (p. 56).

Limits the authors state or the statements imply:

- The trade-off on p. 44: small separation gives high storage but slower convergence and higher retrieval error.
- Theorems A3 and A4 are for beta = 1 and patterns on a sphere. Theorems A5 to A7 are for random patterns on a sphere with a failure probability p.
- The retrieval bounds need Delta_i large and assume the closeness conditions in Eq. 402.
- Lemma A13 (p. 48) and Lemma A16 (p. 54) are cited from Brauchart et al. (2018); their proofs are not in this segment.
- Patterns are assumed to lie on a sphere of radius M for the storage counts (Eq. 308, p. 46).

## Relations

Works the text says it builds on, cited as printed:

- Brauchart et al. (2018): Proposition 3.5 (tail bound, Lemma A13, Eqs. 323, 324, p. 48), Proposition 3.6 (expectation of alpha_min, Lemma A16, Eq. 383, p. 54), and Eqs. 3-6 of Proposition 3.5 used as the proof of Lemma A13 (p. 48).
- Cai et al. (2013): Theorem 2, the distribution of the minimal angle for random patterns on the unit sphere (p. 48).
- Olver et al. (2010): (4.13) Lambert W function (pp. 49 to 54); (4.22.2) infinite product for cos (p. 49); (5.6.1) Stirling bound on Gamma (p. 48); (5.5.1) Gamma recursion (p. 55).
- Hoorfar and Hassani (2008): Theorem 2.3 (Eq. 352, p. 51) and Corollary 2.6 (Eq. 357, p. 52).
- Alzahrani and Salem (2018): Theorem 3.1, the bound on W_{-1} (Eq. 381, p. 54).
- Lemma A8 (Jacobian bound, used at Eqs. 271, 287, 288), Lemma A9 (retrieval bound, used at Eq. 246), Lemma A4 (Eq. 403, p. 57), Lemmas A6 and A7 are cited within this segment; they lie outside it.
- Banach fixed point theorem (Lemma A12, p. 43), and the mean value theorem (Lemma A32, cited p. 40 and p. 44).
- Classical Hopfield networks: named on p. 44 as the setting of the trade-off, and on p. 46 as the reason for the sphere assumption (Eq. 308).
- Definitions cited in-text: Definition 3 (sphere, p. 45), Definition 5 (pattern stored and retrieved, p. 45), Definition A6 (Lambert W, p. 51).

## Forward and backward references

Backward (symbols or equations used here and defined elsewhere):

- Update rule Eq. (92) (p. 45, "iteration (update rule) Eq. (92)"; the main-text equation).
- Eqs. (140), (158), (179), (180) (pp. 39, 41, 45, 56): proofs earlier in the appendix that these equations are "the same arguments as". Their statements lie in earlier pages of the appendix, outside this segment.
- Lemmas A4, A6, A7, A8, A9 (pp. 40, 41, 45, 56, 57): cited for bounds used here; defined earlier in appendix A.1.
- Lemmas A31 and A32 (pp. 40, 44, 51): the Lambert W special values and the mean value theorem, cited.
- Definition 3 (sphere) and Definition 5 (stored/retrieved, p. 45, defined on this segment).

Forward (what later parts depend on from here): the segment supplies the storage (Thms A3 to A7) and retrieval (Thms A8, A9) results and the learning-associations derivatives at Eqs. 406 to 409, which the text says make a Hopfield layer usable inside a deep network via the chain rule (p. 57). The remainder of A.1.7 continues on the next pages.

## Page log

page_view: PDF p. 39 — Lemma A10 proof start: separation Delta_m (Eqs. 237 to 241), Cauchy-Schwarz bounds (242), the lower bounds (243) to (246). Text layer present, equations typeset, no bibliography.
page_view: PDF p. 40 — Eqs. 247 to 257: m_max chain (248 to 253), Lemma A11 statement and its mean value proof start (256, 257). Text layer present.
page_view: PDF p. 41 — Eqs. 258 to 269: tilde-xi separation and sums, epsilon bounds (264), sphere bounds (265 to 269). Text layer present.
page_view: PDF p. 42 — Eqs. 270 to 275: Jacobian bounds (271, 272), the assumption (273, 274), the chain to < 1 (275). Text layer present.
page_view: PDF p. 43 — Eqs. 276 to 285: Lemma A12, contraction with a fixed point, the normalised probabilities and centre (278 to 285). Text layer present.
page_view: PDF p. 44 — Eqs. 286 to 296: fixed-point convergence bounds, separation of the centre and of tilde-x. Trade-off paragraph on A.1.6. Text layer present.
page_view: PDF p. 45 — Eqs. 297 to 306: A.1.6.1 separation Delta_i, sphere S_i (299), Definition 5, storage condition (300) and master inequality (302). Text layer present.
page_view: PDF p. 46 — Eqs. 307 to 316: master inequality on Delta_min and the sphere, Theorem A3 statement (312) and the placed-pattern counting (315, 316). Text layer present.
page_view: PDF p. 47 — Eqs. 317 to 322: Theorem A3 and A4 proofs, numerical checks for d = 4, 50, 13, 3. Text layer present.
page_view: PDF p. 48 — Eqs. 323 to 328: Lemma A13 (Brauchart), Lemma A14 (kappa_d bounds) with the Stirling chain. Text layer present.
page_view: PDF p. 49 — Eqs. 329 to 336: Lemma A15 (cos bound), Theorem A5 definitions (333) and statement (334, 335), proof start (336). Text layer present.
page_view: PDF p. 50 — Eqs. 337 to 346: cosine step, probability rewriting, the sufficient condition (341) and the reduction to a c + c ln c - b <= 0 (344), Lambert W solution (346). Text layer present.
page_view: PDF p. 51 — Eqs. 347 to 355: c-hat (347), Corollary A1 statement (349) and the Omega constant (354), Hoorfar and Hassani bound (352, 355). Text layer present.
page_view: PDF p. 52 — Eqs. 356 to 364: tightness at u = 0, Corollary A1 upper bounds (357, 358), Theorem A6 definitions (359, 360), proof start (362 to 364). Text layer present.
page_view: PDF p. 53 — Eqs. 365 to 374: Theorem A6 proof, sufficient condition (367), reduction to d (369 to 372), Lambert W solution for a != 0 (374). Text layer present.
page_view: PDF p. 54 — Eqs. 375 to 383: d-hat (375), Corollary A2 (377 to 382), Lemma A16 (383). Text layer present.
page_view: PDF p. 55 — Eqs. 384 to 392: Lemma A17, Gamma recursion, Theorem A7 statement (387, 388), expected-separation proof (389 to 392). Text layer present.
page_view: PDF p. 56 — Eqs. 393 to 400: A.1.6.2 heading, Theorem A8 statement and Jacobian bound (393, 394), Gaussian expected separation and variance (397 to 399), bound (400). Text layer present.
page_view: PDF p. 57 — Eqs. 401 to 409: Theorem A9 (401, 402), Lemma A4 and epsilon bounds (403 to 405), A.1.7 learning associations, update rule (406, 407) and derivatives (408, 409). Text layer present.

## Uncertain

- Eq. (376) in the proof of Theorem A6 writes the storage bound with c-hat, while the surrounding argument defines d-hat (Eq. 375). The printed text is transcribed as printed; the reading that d-hat is intended is an inference from the context and is not confirmed by the page.
- Eq. (343) and (369) differ in how the logarithm is written (c^{(d-1)/2} p K^2 (d-1)), but both are transcribed as printed.
- The printed examples disagree: Theorem A5 gives c >= 3.1546 and c >= 1.3718 (p. 49), while Corollary A1 gives c >= 3.1444 and c >= 1.2585 (p. 51). Both are transcribed as printed; the difference is the bound used (exact W_0 versus its upper bound).
- Eq. (327) and (328): the printed intermediate forms have a factor exp(1/(6(d+1))) and exp(-1/(6d)) respectively; these were transcribed as printed. The final bounds of Eq. 325 were not re-derived.
- The text at p. 44 reads "fist subsection" and p. 42 has the printed line "Since ... for kJk2 ...". Typos are kept out of the transcriptions.
- The segment text layer has equations with OCR-like damage (for example, the "Delta_i" and "epsilon" subscripts). Every equation row was transcribed from the 200 dpi page image, not from the text layer.
- The numbering of the Lemma A11 condition (254) in the printed proof has the same display as (239); both are printed separately and are transcribed separately.
- Eq. (383): the printed Gamma arguments are as shown in the image; the exponent -1/(d-1) on the leading Gamma ratio is read from the image and not checked against Brauchart et al. (2018), which is not in this segment.
- Eq. (392) last step (1 - ln(d-1)/(d-1))^2: read from the image and printed as such.
- The bibliography flag: no page in 39 to 57 is a reference list. No pages are classed as bibliography.

## Segment check

Counted: the numbered equations on pp. 39 to 57 run (237) to (409) with no gaps, 173 numbers in all. The note has one row for each, so nothing was missing. No unnumbered displayed equation appears on the four pages viewed as images (47, 50, 54, 57). No parameter table or figure is on these pages.

Added: nothing.

Corrected: the equation header said 174 rows; the count is 173.

Checked against the page images (pp. 47, 50, 54, 57):
- Rows (317), (318), (319), (321), (322), p. 47: match. (322) carries the factor (1 - sqrt(2)/2) as printed.
- Rows (337) to (347), p. 50: match, including the exponents and summation terms in (340) to (343) and the Lambert W chain (346) to (347).
- Rows (375) to (383), p. 54: match. Eq. (376) is printed with c-hat, as the note has it. The exponent -1/(d-1) on the leading Gamma ratio in (383) is confirmed from the image, which resolves that Uncertain item.
- Rows (401) to (409), p. 57: match, including the (xi^T a) term in (409).
- Parameters, p. 47: K = 2 with d = 4; K = 1.7 with d = 50; K = 4 with d = 13; K = 5 with d = 3; beta = 1. Parameters, p. 54: K = 3, c = 2, p = 0.001 giving d < 24. All match.
- Figures and simulations: none on pp. 47, 50, 54, 57. The numerical checks on p. 47 are sign checks on closed-form expressions, as the note says.

Not re-viewed as images in this check: pp. 39 to 46, 48, 49, 51 to 53, 55, 56. The page-log entries for those pages come from the first pass and are not confirmed here.
