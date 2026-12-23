# Hopfield Networks is All You Need: segment 2 of 5, PDF pages 20 to 38

## Scope

PDF pages 20 to 38 (printed page numbers match PDF page numbers, no offset). The pages are the appendix proofs for the modern Hopfield update rule: the end of the proof of Lemma A2 (Jacobian bound, p. 20), the separation of patterns (Definition 2, p. 20), then the three fixed-point regimes of Section A.1.5 (one stable state near the data mean, many stable states near stored patterns, metastable states near the mean of similar patterns). The argument is a set of Banach fixed-point arguments: the update f(xi) = X softmax(beta X^T xi) is shown to be a contraction on a sphere around a pattern or around the data mean, under bounds on the Jacobian. Page 20 begins mid-proof; the proof of Lemma A2 starts on p. 19, outside this segment. Page 38 ends inside the definition of the center separation (Eq. 236), Lemma A9 is stated on p. 37 and its proof ends on p. 38.

Section headings as printed:
- A.1.5.2 One Stable State: Fixed Point Near the Mean of the Patterns (p. 21)
- A.1.5.3 Many Stable States: Fixed Points Near Stored Patterns (p. 26)
- A.1.5.4 Metastable States: Fixed Points Near Mean of Similar Patterns (p. 32)

Run-in bulleted subsections, printed as "•" headings:
- Global fixed point near the global mean: Analysis using the data center (p. 21)
- Global fixed point near the global mean: Analysis using softmax values (p. 24)
- Proof of a fixed point by Banach Fixed Point Theorem (p. 26)
- Mapped Vectors Stay in a Compact Environment (p. 26)
- Contraction mapping (p. 28)
- Banach Fixed Point Theorem (p. 30)
- Contraction mapping with a fixed point (p. 31)
- Bound on the Jacobian (p. 32)
- Proof of a fixed point by Banach Fixed Point Theorem (p. 36)
- Mapped vectors stay in a compact environment (p. 37)

Lemma statements on these pages: Lemma A2 proof end (p. 20, statement at full_text line 652); Definition 2 separation (p. 20); Lemma A3 (p. 21, Eq. 82); Lemma A4 (p. 26, Eqs. 130 to 134); Definition 3 sphere S_i (p. 27, Eq. 141); Lemma A5 (p. 27 to 28, assumptions A1, A2 on Eq. 142); Lemma A6 (p. 28 to 30, contraction, assumption Eq. 149); Lemma A7 (p. 30, existence of a fixed point, Eq. 165); Lemma A8 (p. 33, metastable Jacobian bounds, Eqs. 201 and 202); Lemma A9 (p. 37, center distance bound, Eq. 228).

## Content by section

Proof of Lemma A2, continued (p. 20). Using the softmax Jacobian bound (Eq. 64, from Lemma A24) and the Frobenius bound on the spectral norm (Eq. 66), the authors get ||J||_2 <= 2 beta N M^2 m (Eq. 67) and, with p_max >= 1 - eps, ||J||_2 <= 2 beta N M^2 eps (Eq. 69). Eq. 71 rewrites the separation with the parallelogram identity. Eq. 72 and 73 define the least-separated pattern i and the query separation c for a query xi.

A.1.5.2 One stable state (pp. 21 to 25). Three arguments. First, the Jacobian is the covariance of the patterns under the softmax weights p, J = beta Var_p[x] (Eqs. 74 to 78). Lemma A3 (Eq. 82) gives ||J||_2 <= beta m_max^2 where m_max is the largest distance of a pattern to the data center m_x (Eqs. 79, 80), so beta m_max^2 < 1 gives a unique fixed point near the mean. The proof minimises a weighted squared distance (Eqs. 83 to 88) and bounds the variance by m_max^2 (Eqs. 89 to 91). Second, the fixed point is shown to lie near the mean through the softmax values (Eqs. 92 to 103): with xi^new = X p, for centred data the mean is a fixed point (Eqs. 94, 95), and the maximal softmax component is bounded by (1/N) exp(2 beta m_max (m_max + ||m_x||)) (Eq. 101). Third, the iteration is rewritten in p (Eq. 105): g(p) = softmax(beta X^T X p), a contraction in a sphere of radius 1/sqrt(N) + sqrt(p_max) under N M^2 2 min{0.25, p_max} beta < 1 (Eqs. 113 to 119). The fixed point satisfies 1/N <= ||p*||^2 <= (1/N)(1 + ||J^m||/(1 - ||J^m||)) (Eq. 129), so p* is near uniform when ||J^m|| is small. The 1-norm bounds (Eqs. 120 to 124) follow from Eq. (115) with Lemma A24 and ||p||_1 = 1; the page does not state a conclusion drawn from them. The softmax Jacobian bound they use is derived in the proof of Lemma A24, which is outside this segment.

A.1.5.3 Many stable states (pp. 26 to 31). A pattern x_i that is well separated (Definition 2, Eqs. 139, 140) gives a sphere S_i (Eq. 141, radius 1/(beta N M)) that the update maps into itself (Lemma A5, Eqs. 143 to 148) when the separation satisfies Eq. 142. Lemma A4 (Eqs. 130 to 134) bounds ||x_i - f(xi)|| <= 2 eps M with eps = (N - 1) exp(-beta c). The Jacobian is bounded on S_i (Lemma A6, Eqs. 150 to 164), giving a contraction when beta N M^2 (N - 1) exp(-beta(Delta_i - ...)) < 1. Lemma A7 (Eq. 165) then gives a fixed point in S_i by Banach's theorem. Eqs. 166 to 186 give the convergence rate: ||f(xi) - x_i*|| <= ||J^m|| ||xi - x_i*|| (Eq. 184), and the error bound (Eq. 186). The authors state that for large Delta_i the iteration is close to the fixed point after one update.

A.1.5.4 Metastable states (pp. 32 to 38). The patterns are split into l similar ones with probability mass 1 - gamma (or 1 - eps) and the rest with mass gamma (or eps) (Eqs. 193 to 200). The Jacobian is bounded in terms of the variance of the l similar patterns, Var_p~[x_1:l], plus a tail term in gamma (Eqs. 201 to 219). Lemma A8 (Eqs. 201, 202) gives the gamma-bound and the eps-bound; the eps-bound is ||J||_2 <= beta (m_max^2 + 2 eps (2 - eps) M^2). The authors state the bound is tight only when the non-largest eigenvalues of Var are small (p. 36). The last part (pp. 37 to 38) repeats the fixed-point argument around the mean m_x of the similar patterns: Lemma A9 bounds ||m_x - f(xi)|| <= m_max + 2 gamma M (Eq. 228), and the separation of m_x from the other patterns is Delta_m (Eq. 236).

## Architecture and mechanisms

The model is the modern Hopfield update xi^new = f(xi) = X softmax(beta X^T xi) over N stored patterns x_i (columns of X). Its mechanisms on these pages:
- Softmax weights p = softmax(beta X^T xi), p. 20 (Eq. 62).
- Jacobian J = beta X (diag(p) - p p^T) X^T, the softmax Jacobian J_s sandwiched by X, p. 20 (Eq. 63).
- Covariance view: J = beta Var_p[x], p. 21 (Eq. 78).
- Two fixed-point candidates: the data mean m_x (p. 21, Eq. 79) and the stored patterns x_i (p. 26).
- Separation Delta_i of a pattern from the rest, p. 20 and p. 27 (Eqs. 70, 139).
- Least separated pattern for a query, i = argmax_k min_j (xi^T x_k - xi^T x_j), c (p. 20, Eqs. 72, 73; p. 26, Eqs. 130, 131).
- Contraction on a sphere, Banach's fixed-point theorem, p. 26 to 31.
- Reduced iteration in the variable p, g(p) = softmax(beta X^T X p), p. 24 (Eq. 105).
- Probability mass split into l similar patterns and a tail, p. 33 (Eqs. 193 to 199).

## Equations

Rows: one per numbered equation (175 in all). The transcription is from the page image; continuation lines of a numbered equation are part of its row.

| Label | Defines | Transcription | Variables | PDF page |
|---|---|---|---|---|
| (62) | softmax weights | p = softmax(beta X^T xi) | beta, X, xi | 20 |
| (63) | Jacobian of f | J = df/dxi = beta X (diag(p) - p p^T) X^T = X J_s X^T | J_s softmax Jacobian | 20 |
| (64) | softmax Jacobian norm | ||J_s||_2 = beta ||diag(p) - p p^T||_2 <= 2 m beta | m = max_i p_i (1 - p_i) | 20 |
| (65) | Jacobian norm via X | ||J||_2 <= beta ||X^T||_2 ||J_s||_2 ||X||_2 <= 2 m beta ||X||_2^2 | | 20 |
| (66) | spectral vs Frobenius | ||X||_2 <= ||X||_F = sqrt(sum_i ||x_i||^2) | x_i columns | 20 |
| (67) | Lemma A2, first bound | ||J||_2 <= 2 beta ||X||_2^2 m <= 2 beta N M^2 m | M = max_i ||x_i|| | 20 |
| (68) | softmax Jacobian, p_max | ||J_s||_2 <= 2 beta eps - 2 eps^2 beta < 2 beta eps, using p_max >= 1 - eps | eps | 20 |
| (69) | Lemma A2, second bound | ||J||_2 <= 2 beta N M^2 eps - 2 eps^2 beta N M^2 < 2 beta N M^2 eps | | 20 |
| (70) | separation Delta_i | Delta_i = min_{j != i}(x_i^T x_i - x_i^T x_j) = x_i^T x_i - max_{j != i} x_i^T x_j | | 20 |
| (71) | separation, parallelogram form | Delta_i = min_{j != i} (1/2)(||x_i||^2 - ||x_j||^2 + ||x_i - x_j||^2) = (1/2)||x_i||^2 - (1/2) max_{j != i}(||x_j||^2 - ||x_i - x_j||^2) | | 20 |
| (72) | least separated pattern | i = argmax_k min_{j != k}(xi^T x_k - xi^T x_j) = argmax_k (xi^T x_k - max_{j != k} xi^T x_j) | | 20 |
| (73) | query separation c | 0 <= c = max_k min_{j != k}(xi^T x_k - xi^T x_j) = max_k (xi^T x_k - max_{j != k} xi^T x_j) | c | 20 |
| (74) | covariance matrix | X (diag(p) - p p^T) X^T | | 21 |
| (75) | expansion | X diag(p) X^T - X p p^T X^T | | 21 |
| (76) | expansion | sum_i p_i x_i x_i^T - (sum_i p_i x_i)(sum_i p_i x_i)^T | | 21 |
| (77) | expectation form | E_p[x x^T] - E_p[x] E_p[x]^T = Var_p[x] | E_p expectation under p | 21 |
| (78) | Jacobian as variance | J = beta Var_p[x] | | 21 |
| (79) | data mean | m_x = (1/N) sum_i x_i | | 21 |
| (80) | maximal distance to center | m_max = max_{1<=i<=N} ||x_i - m_x||_2 | | 21 |
| (81) | variance of patterns | Var_p[x] = sum_i p_i x_i x_i^T - (sum_i p_i x_i)(sum_i p_i x_i)^T = sum_i p_i (x_i - sum_j p_j x_j)(x_i - sum_j p_j x_j)^T | | 21 |
| (82) | Lemma A3 bound | ||J||_2 <= beta m_max^2 | | 21 |
| (83) | least-squares objective | f(a) = sum_i p_i ||x_i - a||^2 = sum_i p_i (x_i - a)^T (x_i - a) | a | 21 |
| (84) | stationarity | df/da = 2 sum_i p_i (a - x_i) = 0 | | 22 |
| (85) | minimiser | a = sum_i p_i x_i | | 22 |
| (86) | Hessian | d^2 f / da^2 = 2 sum_i p_i I = 2I, convex | | 22 |
| (87) | weighted mean | xbar := sum_i p_i x_i | xbar | 22 |
| (88) | variance bound | sum_i p_i ||x_i - xbar||^2 <= sum_i p_i ||x_i - m_x||^2 <= m_max^2 | | 22 |
| (89) | outer product norm | ||a b^T||_2 = sqrt(lambda_max(b a^T a b^T)) = ||a|| ||b|| | | 22 |
| (90) | variance norm | ||Var_p[x]||_2 <= sum_i p_i ||(x_i - xbar)(x_i - xbar)^T||_2 = sum_i p_i ||x_i - xbar||^2 <= m_max^2 | | 22 |
| (91) | trace identity | ||Var_p[x]||_2 = Tr(sum_i p_i (x_i - xbar)(x_i - xbar)^T) - sum_{k=2}^d e_k = sum_i p_i ||x_i - xbar||^2 - sum_{k>=2} e_k | e_k ordered eigenvalues of Var | 22 |
| (92) | update in simplex | xi^new = f(xi) = Xp = X softmax(beta X^T xi) | | 23 |
| (93) | softmax weights | p = softmax(beta X^T xi) | | 23 |
| (94) | centred data, query at 0 | p = (1/N) 1 for xi = m_x = 0 | | 23 |
| (95) | mean is fixed point | xi^new = (1/N) X 1 = m_x = xi | | 23 |
| (96) | Cauchy-Schwarz difference | abs(xi^T (x_i - x_j)) <= ||xi|| ||x_i - x_j|| <= ||xi|| (||x_i - m_x|| + ||x_j - m_x||) <= 2 m_max ||xi|| | | 23 |
| (97) | dot-product differences | abs(xi^T (x_i - x_j)) <= 2 m_max (m_max + ||m_x||), and <= 2 m_max M | | 23 |
| (98) | center differences | beta abs(m_x^T (x_i - x_j)) <= 2 beta m_max ||m_x|| | | 23 |
| (99) | fixed-point differences | beta abs((m_x*)^T (x_i - x_j)) <= 2 beta m_max ||m_x*|| <= 2 beta m_max (m_max + ||m_x||) | m_x* fixed point | 23 |
| (100) | pattern differences | beta abs(x_i^T (x_i - x_j)) <= 2 beta m_max ||x_i|| <= 2 beta m_max (m_max + ||m_x||) | | 23 |
| (101) | maximal softmax component | [softmax(beta X^T xi)]_i = 1/(1 + sum_{j != i} exp(-beta(xi^T x_i - xi^T x_j))) <= 1/(1 + (N-1) exp(-2 beta m_max (m_max + ||m_x||))) <= (1/N) exp(2 beta m_max (m_max + ||m_x||)) | i = argmax_j xi^T x_j | 23 |
| (102) | center put into iteration | [softmax(beta X^T m_x)]_i <= (1/N) exp(2 beta m_max ||m_x||) | | 24 |
| (103) | fixed point softmax | [softmax(beta X^T m_x*)]_i <= (1/N) exp(2 beta m_max ||m_x*||) <= (1/N) exp(2 beta m_max (m_max + ||m_x||)) | | 24 |
| (104) | Jacobian norm, near uniform softmax | ||J||_2 < 1 when M <= 1/sqrt(2 beta) and p_i ~ 1/N | Lemma A2 invoked | 24 |
| (105) | reduced iteration in p | p^new = g(p) = softmax(beta X^T X p) | | 24 |
| (106) | Jacobian of g | J(p) = dg/dp = X^T X J_s | | 24 |
| (107) | softmax Jacobian at p^new | J_s(p^new) = beta (diag(p^new) - p^new (p^new)^T) | | 24 |
| (108) | mean value form | p^new = g(p) = g(0) + (J^m)^T p = g(0) + J_s^m X^T X p = 1/N 1 + J_s^m X^T X p | J^m, J_s^m integrals over lambda | 24 |
| (109) | softmax Jacobian norm | ||J_s(p)||_2 = beta ||diag(p) - p p^T||_2 <= 2 m beta | | 24 |
| (110) | mean Jacobian, max p_i <= 0.5 | ||J_s^m||_2 <= 2 m beta | | 24 |
| (111) | mean Jacobian, global | ||J_s^m||_2 <= 0.5 beta | | 24 |
| (112) | combined bound | ||J_s^m||_2 <= 2 min{0.25, p_max} beta | | 24 |
| (113) | mean Jacobian in p | ||J^m||_2 <= N M^2 2 min{0.25, p_max} beta, using ||X^T X||_2 = ||X X^T||_2 <= N M^2 (Eq. 170) | | 25 |
| (114) | contraction on compact sets | N M^2 2 min{0.25, p_max} beta < 1 | | 25 |
| (115) | iteration in p | p^new = g(p) = 1/N 1 + J^m p | | 25 |
| (116) | contraction constant | ||J^m||_2 <= N M^2 2 min{0.25, p_max} beta = c < 1 | c | 25 |
| (117) | Hoelder | ||p||^2 = p^T p <= ||p||_1 ||p||_inf = ||p||_inf = p_max | | 25 |
| (118) | p norm | ||p||^2 = sum_i p_i^2 = p_max sum_i (p_i / p_max) p_i <= p_max | | 25 |
| (119) | sphere bound | ||p^new|| <= 1/sqrt(N) + ||J^m||_2 ||p|| <= 1/sqrt(N) + sqrt(p_max) | sphere radius | 25 |
| (120) | 1-norm bound | ||p^new - 1/N 1||_1 <= ||J^m||_1 <= 2 beta m ||X||_inf M_1 | M_1 = ||X||_1 | 25 |
| (121) | 1-norm bound | ... <= 2 beta m N M_inf M_1 | M_inf = max_i ||x_i||_inf | 25 |
| (122) | 1-norm bound | ... <= 2 beta m N M^2 | | 25 |
| (123) | X^T X 1-norm | ||X^T X||_1 = max_i sum_j abs(x_i^T x_j) <= max_i sum_j ||x_i||_inf ||x_j||_1 <= N M_inf M_1 | | 25 |
| (124) | X^T X 1-norm | ||X^T X||_1 <= M sum_j M = N M^2 | | 25 |
| (125) | minimal norm | min_p ||p||^2 subject to sum_i p_i = 1, p_i >= 0; solution p = (1/N) 1 | | 26 |
| (126) | range of p^new norm | 1/sqrt(N) <= ||p^new|| <= 1/sqrt(N) + sqrt(p_max) | | 26 |
| (127) | p^new squared norm | ||p^new||^2 = 1/N + (p^new)^T J^m p <= 1/N + ||J^m||_2 | | 26 |
| (128) | fixed point squared norm | ||p*||^2 = 1/N + (p*)^T J^m p* <= 1/N + ||J^m||_2 ||p*||^2 | p* fixed point | 26 |
| (129) | fixed point bound | 1/N <= ||p*||^2 <= (1/N) (1/(1 - ||J^m||_2)) = (1/N)(1 + ||J^m||_2 / (1 - ||J^m||_2)) | | 26 |
| (130) | least separated pattern (Lemma A4) | i = argmax_k min_{j != k}(xi^T x_k - xi^T x_j) = argmax_k (xi^T x_k - max_{j != k} xi^T x_j) | | 26 |
| (131) | query separation (Lemma A4) | 0 <= c = max_k min_{j != k}(...) = max_k (xi^T x_k - max_{j != k} xi^T x_j) | | 26 |
| (132) | distance bound | ||x_i - f(xi)|| <= 2 eps M | | 26 |
| (133) | pattern norm bound | M = max_i ||x_i|| | | 26 |
| (134) | eps definition | eps = (N - 1) exp(-beta c) | eps | 26 |
| (135) | softmax at i | [softmax(beta X^T xi)]_i = 1/(1 + sum_{j != i} exp(beta(xi^T x_j - xi^T x_i))) >= 1/(1 + (N-1) exp(-beta c)) = 1 - (N-1) exp(-beta c)/(1 + (N-1) exp(-beta c)) >= 1 - eps | | 27 |
| (136) | softmax at k != i | [softmax(beta X^T xi)]_k <= exp(-beta c) = eps/(N-1) | | 27 |
| (137) | update as sum | f(xi) = X softmax(beta X^T xi) = sum_j x_j [softmax(beta X^T xi)]_j | | 27 |
| (138) | distance chain | ||x_i - f(xi)|| = ||(1 - [sm]_i) x_i - sum_{j != i} [sm]_j x_j|| <= eps ||x_i|| + (eps/(N-1)) sum_{j != i} ||x_j|| <= 2 eps M | [sm]_j softmax component j | 27 |
| (139) | separation | Delta_i = min_{j != i}(x_i^T x_i - x_i^T x_j) = x_i^T x_i - max_{j != i} x_i^T x_j | | 27 |
| (140) | separation, parallelogram | Delta_i = min_{j != i} (1/2)(||x_i||^2 - ||x_j||^2 + ||x_i - x_j||^2) = (1/2)||x_i||^2 - (1/2) max_{j != i}(||x_j||^2 - ||x_i - x_j||^2) | | 27 |
| (141) | sphere S_i (Def. 3) | S_i := {xi : ||xi - x_i|| <= 1/(beta N M)} | | 27 |
| (142) | Lemma A5, assumption A2 | Delta_i >= 2/(beta N) + (1/beta) ln(2 (N-1) N beta M^2) | | 28 |
| (143) | separation of xi | tilde-Delta_i = min_{j != i}(xi^T x_i - xi^T x_j) | | 28 |
| (144) | Cauchy-Schwarz | abs(xi^T x_j - x_i^T x_j) <= ||xi - x_i|| ||x_j|| <= ||xi - x_i|| M | | 28 |
| (145) | lower bound on tilde-Delta_i | tilde-Delta_i >= Delta_i - 2 ||xi - x_i|| M >= Delta_i - 2/(beta N) | | 28 |
| (146) | max softmax component | p_max = [softmax(beta X^T xi)]_i >= 1 - (N-1) exp(-beta tilde-Delta_i) = 1 - tilde-eps | | 28 |
| (147) | distance bound | ||x_i - f(xi)|| <= 2 tilde-eps M = 2 (N-1) exp(-beta tilde-Delta_i) M <= 2 (N-1) exp(-beta(Delta_i - 2/(beta N))) M | | 28 |
| (148) | sphere is invariant | ||x_i - f(xi)|| <= 2 (N-1) exp(-ln(2 (N-1) N beta M^2)) M = 1/(N beta M), using A2 | | 28 |
| (149) | Lemma A6, assumption A1 | Delta_i >= 2/(beta N) + (1/beta) ln(2 (N-1) N beta M^2) | | 28 |
| (150) | mean value form | f(xi) = f(x_i) + J^m (xi - x_i), J^m = integral_0^1 J(lambda xi + (1-lambda) x_i) d lambda | | 29 |
| (151) | Lipschitz form | ||f(xi) - f(x_i)|| <= ||J^m||_2 ||xi - x_i|| | | 29 |
| (152) | max softmax on segment | p_max(tilde-xi) = [softmax(beta X^T tilde-xi)]_i >= 1 - (N-1) exp(-beta tilde-Delta_i) = 1 - tilde-eps | tilde-xi = lambda xi + (1-lambda) x_i | 29 |
| (153) | tilde-eps | tilde-eps = (N-1) exp(-beta tilde-Delta_i) | | 29 |
| (154) | separation on segment | tilde-Delta_i = min_{j != i}(tilde-xi^T x_i - tilde-xi^T x_j) | | 29 |
| (155) | Cauchy-Schwarz | abs(tilde-xi^T x_j - x_i^T x_j) <= ||tilde-xi - x_i|| M | | 29 |
| (156) | lower bound | tilde-Delta_i >= Delta_i - 2 ||tilde-xi - x_i|| M >= Delta_i - 2 ||xi - x_i|| M | | 29 |
| (157) | upper bound on tilde-eps | tilde-eps <= (N-1) exp(-beta(Delta_i - 2/(beta N))) | uses xi in S_i | 29 |
| (158) | upper bound on tilde-Delta_i | tilde-Delta_i <= Delta_i + 2 ||xi - x_i|| M | | 29 |
| (159) | lower bound on tilde-eps | tilde-eps >= (N-1) exp(-beta(Delta_i + 2/(beta N))) | | 29 |
| (160) | Jacobian at tilde-xi | ||J(tilde-xi)||_2 <= 2 beta N M^2 tilde-eps - 2 tilde-eps^2 beta N M^2 <= 2 beta N M^2 (N-1) exp(-beta(Delta_i - 2/(beta N))) - 2 (N-1)^2 exp(-2 beta(Delta_i + 2/(beta N))) beta N M^2 | | 30 |
| (161) | Jacobian of mean | ‖J^m‖_2 ≤ 2 β N M^2 (N-1) exp(-β (Δ_i - 2/(β N))) - 2 (N-1)^2 exp(-2 β (Δ_i + 2/(β N))) β N M^2 | averages J(ξ̃) of (160), so the (160) bound holds for the mean | 30 |
| (162) | assumption A1 restated | Delta_i >= 2/(beta N) + (1/beta) ln(2 (N-1) N beta M^2) | | 30 |
| (163) | rearranged | Delta_i - 2/(beta N) >= (1/beta) ln(2 (N-1) N beta M^2) | | 30 |
| (164) | contraction chain | ||J^m||_2 <= 2 beta (N-1) exp(-beta (1/beta) ln(2 (N-1) N beta M^2)) N M^2 - 2 (N-1)^2 exp(-2 beta(Delta_i + 2/(beta N))) beta N M^2 = 1 - 2 (N-1)^2 exp(-2 beta(Delta_i + 2/(beta N))) beta N M^2 < 1 | | 30 |
| (165) | Lemma A7 assumption | Delta_i >= 2/(beta N) + (1/beta) ln(2 (N-1) N beta M^2); then f has a fixed point in S_i | | 30 |
| (166) | fixed point contraction | ||f(xi) - x_i*|| = ||f(xi) - f(x_i*)|| <= ||J^m||_2 ||xi - x_i*|| | x_i* fixed point in S_i | 31 |
| (167) | softmax Jacobian on segment | ||J_s(tilde-x)||_2 < 2 eps beta | tilde-x = lambda xi + (1-lambda) x_i* | 31 |
| (168) | Jacobian on segment | ||J(tilde-x)||_2 <= 2 beta ||X||_2^2 eps <= 2 beta N M^2 eps | | 31 |
| (169) | Frobenius bound | ||X||_2 <= ||X||_F = sqrt(sum_i ||x_i||^2) | | 31 |
| (170) | spectral norm of X | ||X||_2^2 <= N M^2 | cited as Eq. 170 on p. 25 | 31 |
| (171) | Jacobian of mean | ||J^m||_2 <= 2 beta ||X||_2^2 eps <= 2 beta N M^2 eps | | 31 |
| (172) | separation of x_i | Delta_i = min_{j != i}(x_i^T x_i - x_i^T x_j) = x_i^T x_i - max_{j != i} x_i^T x_j | | 31 |
| (173) | separation of tilde-x | tilde-Delta_i = min_{j != i}(tilde-x^T x_i - tilde-x^T x_j) | | 31 |
| (174) | Cauchy-Schwarz | abs(tilde-x^T x_j - x_i^T x_j) <= ||tilde-x - x_i|| M | | 31 |
| (175) | lower bound | tilde-Delta_i >= Delta_i - 2 ||tilde-x - x_i|| M | | 31 |
| (176) | segment distance | ||tilde-x - x_i|| = ||lambda xi + (1-lambda) x_i* - x_i|| <= max{||xi - x_i||, ||x_i* - x_i||} | | 31 |
| (177) | lower bound, max | tilde-Delta_i >= Delta_i - 2 max{||xi - x_i||, ||x_i* - x_i||} M | | 31 |
| (178) | softmax at i on segment | [softmax(beta X^T tilde-xi)]_i >= 1 - (N-1) exp(-beta(Delta_i - 2 max{...} M)) = 1 - eps | as printed, the chain ends at 1 - eps | 31 |
| (179) | eps definition | eps = (N-1) exp(-beta(Delta_i - 2 max{||xi - x_i||, ||x_i* - x_i||} M)) | | 32 |
| (180) | Lipschitz bound | ||J^m||_2 <= 2 beta N M^2 (N-1) exp(-beta(Delta_i - 2 max{...} M)) | | 32 |
| (181) | contraction condition | ||J^m||_2 < 1 | | 32 |
| (182) | sufficient condition | 2 beta N M^2 (N-1) exp(-beta(Delta_i - 2 max{...} M)) < 1 | | 32 |
| (183) | solved for Delta_i | Delta_i > 2 max{||xi - x_i||, ||x_i* - x_i||} M + (1/beta) ln(2 (N-1) N beta M^2) | | 32 |
| (184) | one-step contraction | ||f(xi) - x_i*|| <= ||J^m||_2 ||xi - x_i*|| < ||xi - x_i*|| | | 32 |
| (185) | triangle split | ||f(xi) - x_i*|| <= ||J^m||_2 ||xi - x_i*|| <= ||J^m||_2 ||xi - f(xi)|| + ||J^m||_2 ||f(xi) - x_i*|| | | 32 |
| (186) | error bound | ||f(xi) - x_i*|| <= (||J^m||_2 / (1 - ||J^m||_2)) ||xi - f(xi)|| | | 32 |
| (187) | Jacobian, metastable | J = beta X (diag(p) - p p^T) X^T = X J_s X^T | | 32 |
| (188) | covariance form | X (diag(p) - p p^T) X^T | | 32 |
| (189) | expansion | X diag(p) X^T - X p p^T X^T | | 32 |
| (190) | expansion | sum_i p_i x_i x_i^T - (sum_i p_i x_i)(sum_i p_i x_i)^T | | 32 |
| (191) | expectation form | E_p[x x^T] - E_p[x] E_p[x]^T = Var_p[x] | | 32 |
| (192) | Jacobian as variance | J = beta Var_p[x] | | 32 |
| (193) | pattern norm bound | M := max_i ||x_i|| | | 33 |
| (194) | tail mass | gamma = sum_{i=l+1}^N p_i <= eps | | 33 |
| (195) | head mass | 1 - gamma = sum_{i=1}^l p_i >= 1 - eps | | 33 |
| (196) | normalised weights | tilde-p_i := p_i / (1 - gamma) <= p_i / (1 - eps) | | 33 |
| (197) | normalisation | sum_{i=1}^l tilde-p_i = 1 | | 33 |
| (198) | head centre | m_x = (1/l) sum_{i=1}^l x_i | | 33 |
| (199) | head radius | m_max = max_{1<=i<=l} ||x_i - m_x|| | | 33 |
| (200) | head variance | Var_p~[x_1:l] = sum_{i=1}^l tilde-p_i x_i x_i^T - (sum tilde-p_i x_i)(sum tilde-p_i x_i)^T = sum_i tilde-p_i (x_i - sum_j tilde-p_j x_j)(...)^T | | 33 |
| (201) | Lemma A8, gamma-bound | ||J||_2 <= beta ((1-gamma) m_max^2 + 2 gamma (2 - gamma) M^2) | the 2 is a coefficient (see Uncertain) | 33 |
| (202) | Lemma A8, eps-bound | ||J||_2 <= beta (m_max^2 + 2 eps (2 - eps) M^2) | | 33 |
| (203) | head expansion | (1-gamma) Var_p~[x_1:l] = sum_{i<=l} p_i (x_i - (1/(1-gamma)) sum_{j<=l} p_j x_j)(...)^T, which reduces to sum_{i<=l} p_i x_i x_i^T - (sum_{i<=l} p_i x_i)(sum_{i<=l} p_i x_i)^T - (gamma/(1-gamma)) (sum_{i<=l} p_i x_i)(sum_{i<=l} p_i x_i)^T | | 34 |
| (204) | rearranged head term | sum_{i<=l} p_i x_i x_i^T - (sum_{i<=l} p_i x_i)(sum_{i<=l} p_i x_i)^T = (1-gamma) Var_p~[x_1:l] + (gamma/(1-gamma)) (sum_{i<=l} p_i x_i)(sum_{i<=l} p_i x_i)^T | | 34 |
| (205) | Jacobian split | J = beta (sum_{i<=l} p_i x_i x_i^T + sum_{i>l} p_i x_i x_i^T - (sum_{i<=l} p_i x_i + sum_{i>l} p_i x_i)(sum_{i<=l} p_i x_i + sum_{i>l} p_i x_i)^T) = beta ((1-gamma) Var_p~[x_1:l] + (gamma/(1-gamma)) (sum_{i<=l} p_i x_i)(sum_{i<=l} p_i x_i)^T + sum_{i>l} p_i x_i x_i^T - (sum_{i>l} p_i x_i)(sum_{i>l} p_i x_i)^T - (sum_{i<=l} p_i x_i)(sum_{i>l} p_i x_i)^T - (sum_{i>l} p_i x_i)(sum_{i<=l} p_i x_i)^T) | | 34 |
| (206) | outer product norm | ||a b^T||_2 = ||a|| ||b|| | | 35 |
| (207) | head sum norm | ||sum_{i<=l} p_i x_i|| <= sum_{i<=l} p_i ||x_i|| <= (1-gamma) M | | 35 |
| (208) | tail sum norm | ||sum_{i>l} p_i x_i|| <= sum_{i>l} p_i ||x_i|| <= gamma M | | 35 |
| (209) | tail outer product norm | ||sum_{i>l} p_i x_i x_i^T||_2 <= sum_{i>l} p_i ||x_i||^2 <= gamma M^2 | | 35 |
| (210) | head objective | f(a) = sum_{i<=l} p_i ||x_i - a||^2 = sum_{i<=l} p_i (x_i - a)^T (x_i - a) | | 35 |
| (211) | stationarity, as printed | df/da = 2 sum_{i=1}^N p_i (a - x_i) = 0 | sum runs to N in the printed form (see Uncertain) | 35 |
| (212) | minimiser | a = sum_{i=1}^N p_i x_i | | 35 |
| (213) | Hessian | d^2 f / da^2 = 2 sum_{i=1}^N p_i I = 2I | | 35 |
| (214) | weighted mean | xbar := sum_{i=1}^N p_i x_i | | 35 |
| (215) | head variance bound | sum_{i<=l} p_i ||x_i - xbar||^2 <= sum_{i<=l} p_i ||x_i - m_x||^2 <= (1-gamma) m_max^2 | | 35 |
| (216) | head variance norm | (1-γ) ‖Var_p̃[x_1:l]‖_2 ≤ Σ_{i≤l} p_i ‖(x_i - x̄)(x_i - x̄)^T‖_2 = Σ_{i≤l} p_i ‖x_i - x̄‖^2 ≤ Σ_{i≤l} p_i ‖x_i - m_x‖^2 ≤ (1-γ) m_max^2 | x̄ mean of the first l with weights p_i | 35 |
| (217) | Jacobian norm, combined | ||J||_2 <= beta ( (1-gamma) ||Var_p~[x_1:l]||_2 + (gamma/(1-gamma)) ||(sum_{i<=l} p_i x_i)(sum_{i<=l} p_i x_i)^T||_2 + ||sum_{i>l} p_i x_i x_i^T||_2 + ||(sum_{i>l} p_i x_i)(sum_{i>l} p_i x_i)^T||_2 + ||(sum_{i<=l} p_i x_i)(sum_{i>l} p_i x_i)^T||_2 + ||(sum_{i>l} p_i x_i)(sum_{i<=l} p_i x_i)^T||_2 ) <= beta ((1-gamma) ||Var_p~||_2 + gamma (1-gamma) M^2 + gamma M^2 + gamma^2 M^2 + 2 gamma (1-gamma) M^2) = beta ((1-gamma) ||Var_p~||_2 + gamma 2 (2-gamma) M^2) | terms bounded by (207) to (209) | 36 |
| (218) | eps-bound | ||J||_2 <= beta (m_max^2 + eps 2 (2 - eps) M^2) | the same bound as (202), restated | 36 |
| (219) | head variance trace | ||Var_p~[x_1:l]||_2 = Tr(sum_{i<=l} p_i (x_i - xbar)(x_i - xbar)^T) - sum_{k=2}^d e_k = sum_{i<=l} p_i ||x_i - xbar||^2 - sum_{k>=2} e_k | | 36 |
| (220) | pattern norm bound | M := max_i ||x_i|| | | 37 |
| (221) | tail mass | gamma = sum_{i=l+1}^N p_i <= eps | | 37 |
| (222) | head mass | 1 - gamma = sum_{i=1}^l p_i >= 1 - eps | | 37 |
| (223) | normalised weights | tilde-p_i := p_i / (1-gamma) <= p_i / (1-eps) | | 37 |
| (224) | normalisation | sum_{i=1}^l tilde-p_i = 1 | | 37 |
| (225) | head centre | m_x = (1/l) sum_{i=1}^l x_i | | 37 |
| (226) | head radius | m_max = max_{1<=i<=l} ||x_i - m_x|| | | 37 |
| (227) | Lemma A9 query separation | 0 <= c = min_{j, l<j}(xi^T m_x - xi^T x_j) = xi^T m_x - max_{j, l<j} xi^T x_j | | 37 |
| (228) | Lemma A9 distance bound | ||m_x - f(xi)|| <= m_max + 2 gamma M <= m_max + 2 eps M | | 37 |
| (229) | norm bound | M = max_i ||x_i|| | | 37 |
| (230) | eps definition | eps = (N - l) exp(-beta c) | | 37 |
| (231) | tail softmax | [softmax(beta X^T xi)]_j = exp(beta(xi^T x_j - xi^T x_s)) / (1 + sum_{k != s} exp(beta(xi^T x_k - xi^T x_s))) <= exp(-beta c) = eps/(N-l), j > l, s = argmax_{j<=l} xi^T x_j | | 37 |
| (232) | update as sum | f(xi) = X softmax(beta X^T xi) = sum_{j=1}^N x_j [softmax(beta X^T xi)]_j | | 37 |
| (233) | weighted head distance | ||m_x - sum_{j<=l} (p_j/(1-gamma)) x_j||^2 = ||sum_{j<=l} (p_j/(1-gamma))(m_x - x_j)||^2 = sum_{j<=l} (p_j/(1-gamma)) ||m_x - x_j||^2 - (1/2) sum_{j,k<=l} (p_j p_k/(1-gamma)^2) ||x_j - x_k||^2 <= m_max^2 | | 38 |
| (234) | head distance | ||m_x - sum_{j<=l} (p_j/(1-gamma)) x_j|| <= m_max | | 38 |
| (235) | distance chain | ||m_x - f(xi)|| <= m_max + 2 gamma M <= m_max + 2 eps M | | 38 |
| (236) | center separation | Delta_m = min_{j, l<j}(m_x^T m_x - m_x^T x_j) = m_x^T m_x - max_{j, l<j} m_x^T x_j | | 38 |

Count of rows: 175 (Eqs. 62 to 236, with 179 and 180 as separate rows). Unnumbered displays that sit between numbered equations are folded into the row they continue. The page images show no other unnumbered display on these pages.

## Parameters

No parameter table is printed on these pages. Constants with values given on these pages (symbol, value, units, page, use):
1. 0.25, dimensionless, p. 24 (Eq. 112), p. 25 (Eqs. 113, 114, 116): in min{0.25, p_max}, the softmax Jacobian bound for the mean.
2. 0.5, dimensionless, p. 24 (Eq. 111): global bound on ||J_s^m||_2 as 0.5 beta.
3. 0.5, dimensionless, p. 29: the text assumes eps~ <= 0.5 ("We can assume eps~ <= 0.5 otherwise (1 - eps~) <= 0.5 in the following") for the Jacobian bound on the segment.
4. 1/sqrt(2 beta), p. 24 (Eq. 104 text): the condition M <= 1/sqrt(2 beta) for ||J||_2 < 1 near the uniform softmax.
5. 1/(beta N M), p. 27 (Eq. 141): radius of sphere S_i; used in Lemma A5 (p. 28) and Lemma A6 (p. 29).
6. 2/(beta N) + (1/beta) ln(2 (N-1) N beta M^2), pp. 28 and 30 (Eqs. 142, 149, 162, 165): the separation threshold for Delta_i.
7. 1/sqrt(N) + sqrt(p_max), p. 25 (Eq. 119): radius of the sphere S for p.
8. Radius one for the sphere around the origin in p-space, p. 25: "S is the sphere around the origin 0 with radius one."
9. 1/N, p. 23 (Eq. 94) and p. 26 (Eq. 125): the uniform softmax value.
10. Coefficient 2 in the bounds (Eqs. 64, 65, 67, 69, 96 to 100, 113, 121, 122, 201, 202, 217, 218), as printed.

## Figures and tables

No figures and no tables on pages 20 to 38. Page 33 has a numbered list (four issues about the variance of the mean of similar patterns; text, not a table).

## Simulations

None on these pages. The authors state, p. 32: "This has been confirmed in several experiments." No experiment, protocol, input, parameter setting or result is given on these pages, and no citation is attached to the statement.

## Claims, predictions, limits

Stated by the authors on these pages:
- The update has a unique fixed point in each compact set when beta m_max^2 < 1 (Lemma A3, p. 21, Eq. 82). The statement holds for any p or query xi.
- Centred data gives the mean as a fixed point of the update (p. 23, Eqs. 94, 95). The authors write that batch normalisation would promote the mean as a fixed point; no citation or demonstration is given.
- A well-separated pattern is a stable fixed point with its own sphere; for large Delta_i the iteration is close to the fixed point after one update (p. 32, "for large Delta_i the iteration is close to the fixed point even after one update").
- The bound on ||J|| for the variance is tight only when the eigenvalues other than the largest are small (pp. 22, 36). The authors say variations away from the largest direction weaken the bound.
- The two dominant terms in the fixed-point bound are m_max, the spread of the data, and ||m_x||, how well the data is centred (p. 24).
- Limits written as conditions: beta m_max^2 < 1 (p. 21), N M^2 2 min{0.25, p_max} beta < 1 (p. 25), the separation threshold (p. 28, Eq. 142), and the contraction condition 2 beta N M^2 (N-1) exp(...) < 1 (p. 32, Eq. 182).
- The p-space statements hold because p lies on the simplex (p. 23): "xi^new is in the simplex of the patterns ... and stays there."

## Relations

Works the text names on these pages: none by author and year. Other works or results named:
- Lemma A2 (cited on pp. 20, 24, 30; the statement is on full_text line 652, the proof here finishes it).
- Lemma A24, the softmax Jacobian lemma (cited as Eq. 476 on pp. 20 and 24, Eq. 479 on p. 24, Eq. 480 on p. 20, and by name on pp. 25, 26, 31; full_text line 3024 holds its statement).
- Lemma A32, the mean value theorem (cited on pp. 24, 29, 31; full_text line 3351).
- Theorem A2, global convergence (cited on p. 23; full_text line 598, which refers to the iteration Eq. (55)).
- Banach fixed-point theorem (named on pp. 25, 26, 30, 31; no citation given).
- Hoelder inequality (used on pp. 25 and 26) and Cauchy-Schwarz inequality (used on pp. 23, 28, 29 and 31); no citation given.

The text does not name any work it extends, replaces or contrasts with on these pages.

## Forward and backward references

- Eq. (61), cited p. 30 as the Lemma A2 bound: not on these pages; the Lemma A2 statement is at full_text line 652.
- Eq. (55), the iteration in Theorem A2 (full_text line 598); the same update is written as Eq. (92) on p. 23.
- Eq. (57), the iteration in the variable p, cited pp. 24 and 32 (p. 32: "the convergence of the iteration Eq. (57)"): not located in full_text by search; Eq. (105) on p. 24 is the same iteration written in p.
- Eqs. (476), (479), (480): Lemma A24 equations. Eq. (476) is cited on pp. 20 and 24, Eq. (479) on p. 24, Eq. (480) on p. 20. Pp. 25, 26 and 31 cite Lemma A24 by name only. The lemma statement is at full_text line 3024; these equation numbers were not checked against it.
- Eq. (170): defined on p. 31; used on p. 25 (Eq. 113) before its definition.
- Eq. (78), defined p. 21, cited on p. 22 after Eq. (90) ("The bound of the lemma on ||J||_2 follows from Eq. (78)"). No citation on p. 31.
- Lemma A32 is used on p. 24 (Eq. 108), p. 29 (Eq. 150), p. 31 (Eq. 166); its statement is at full_text line 3351.
- Forward dependence: the fixed-point and contraction results for the pattern and mean regimes are used by the stated consequences in the main text (outside this segment). The text on these pages does not name which later section uses them.

## Page log

page_view: PDF p. 20 — end of the proof of Lemma A2 (Eqs. 62 to 69), Definition 2 separation Delta_i (Eqs. 70, 71), query least-separated pattern and c (Eqs. 72, 73).
page_view: PDF p. 21 — heading A.1.5.2 and first bullet; covariance form of the Jacobian (Eqs. 74 to 78), data mean and m_max (Eqs. 79, 80), variance (Eq. 81), Lemma A3 (Eq. 82) and the least-squares objective (Eq. 83).
page_view: PDF p. 22 — minimiser and Hessian (Eqs. 84 to 87), weighted variance bound (Eqs. 88 to 90), trace identity (Eq. 91).
page_view: PDF p. 23 — update in the simplex (Eqs. 92, 93), centred data fixed point (Eqs. 94, 95), Cauchy-Schwarz differences (Eqs. 96 to 100), maximal softmax component (Eq. 101).
page_view: PDF p. 24 — softmax bounds at the centre and fixed point (Eqs. 102, 103), near-uniform softmax (Eq. 104), second bullet heading, reduced iteration in p and its mean-value form (Eqs. 105 to 108), softmax Jacobian bounds (Eqs. 109 to 112).
page_view: PDF p. 25 — mean Jacobian in p (Eqs. 113, 114), contraction map and sphere (Eqs. 115, 116), Hoelder bounds on the sphere (Eqs. 117 to 119), 1-norm bounds (Eqs. 120 to 124).
page_view: PDF p. 26 — minimal norm (Eq. 125), norm bounds (Eqs. 126 to 129), heading A.1.5.3 and the Banach proof bullets, Lemma A4 (Eqs. 130 to 134).
page_view: PDF p. 27 — softmax component bounds (Eqs. 135, 136), update as a weighted sum (Eq. 137), distance chain (Eq. 138), separation (Eqs. 139, 140), sphere S_i (Eq. 141), Lemma A5 statement.
page_view: PDF p. 28 — Lemma A5 assumptions (Eq. 142), lower bound on the segment separation (Eqs. 143 to 145), softmax bound (Eq. 146), invariance of the sphere (Eqs. 147, 148), Lemma A6 assumption (Eq. 149).
page_view: PDF p. 29 — mean-value form of f (Eqs. 150, 151), separation on the segment (Eqs. 152 to 159).
page_view: PDF p. 30 — Jacobian bound on the segment (Eqs. 160, 161), assumption restated (Eqs. 162, 163), contraction chain (Eq. 164), Lemma A7 (Eq. 165).
page_view: PDF p. 31 — contraction to the fixed point (Eqs. 166 to 171), separation on the segment (Eqs. 172 to 177), softmax bound on the segment (Eq. 178).
page_view: PDF p. 32 — the eps definition (Eq. 179), Lipschitz bound (Eqs. 180, 181, 182), solved separation condition (Eq. 183), one-step contraction and error bound (Eqs. 184 to 186), heading A.1.5.4 and Jacobian as covariance (Eqs. 187 to 192).
page_view: PDF p. 33 — list of four issues on the variance, mass split into head and tail (Eqs. 193 to 197), head centre and radius (Eqs. 198, 199), head variance (Eq. 200), Lemma A8 bounds (Eqs. 201, 202).
page_view: PDF p. 34 — proof of Lemma A8, expansion of the head variance (Eqs. 203, 204), Jacobian split (Eq. 205).
page_view: PDF p. 35 — norm bounds for the head and tail (Eqs. 206 to 209), head minimiser and variance bound (Eqs. 210 to 216).
page_view: PDF p. 36 — Jacobian norm, combined (Eqs. 217, 218), trace identity for the head variance (Eq. 219), bullet heading "Proof of a fixed point by Banach Fixed Point Theorem".
page_view: PDF p. 37 — head notation (Eqs. 220 to 226), Lemma A9 statement (Eq. 227, 228, 229, 230), tail softmax bound (Eq. 231), update as a sum (Eq. 232), bullet heading "Mapped vectors stay in a compact environment".
page_view: PDF p. 38 — head weighted distance (Eqs. 233, 234), Lemma A9 chain (Eq. 235), center separation Delta_m (Eq. 236). The page ends inside the proof of the center's separation.

No bibliography on these pages. The last text page has no numbered reference list. Bibliography pages: none.

## Uncertain

- Eq. (201) and Eq. (202) (and restated Eq. 218): resolved in the segment check. The page image prints the coefficient 2 in 2 gamma (2 - gamma) M^2 and 2 eps (2 - eps) M^2, and p. 36 defines h(x) = x2(2 - x) with h'(x) = 4(1 - x).
- Eq. (211) prints the sum to N, while the head objective (210) and the surrounding text use the head index i <= l. The result is the same mean x_bar (Eq. 214) either way only under the stated probability weights; the page prints the sum to N, and the transcription keeps that.
- Eq. (115) writes the iteration with J^m, while Eq. (108) has J_s^m X^T X. The two agree only if J^m in (115) stands for J_s^m X^T X. The page does not say so.
- Eq. (164) is split across lines in the printed page; the row gives the chain as it reads on the image, with the final inequality line taken as printed.
- Eq. (178) ends at 1 - eps; the chain uses the eps of Eq. (179), which is defined after it. The order is as printed.
- The sum over the first l patterns in (203) and (205) is written in the image with the sum as shown; the full expression for (205) is abbreviated in the row.
- Eq. (217) line breaks make the tail terms hard to read; the row names the two groups and gives the bound as printed.
- The claim "confirmed in several experiments" (p. 32) has no protocol here, so it cannot be checked from these pages.
- Lemma A24, A32 and Theorem A2 equation numbers cited on these pages were not checked against their statements; the text at full_text lines 3024, 3351 and 598 was located but not read in full.

## Segment check

Counted: all 19 page images (PDF pp. 20 to 38) were read. The numbered equations run Eq. (62) to Eq. (236), 175 in all, and the text layer carries the same 175 labels, so the 175 rows are complete. No unnumbered display was found. No table. No figure. One numbered list (four issues, p. 33). Section headings A.1.5.2 (p. 21), A.1.5.3 (p. 26) and A.1.5.4 (p. 32) and all ten run-in bullets are on the pages the note gives.

Added: no rows. Nothing on these pages was missing from the equation table.

Checked against the page image, row by row: rows 62 to 69, 72 to 73, 78 to 82, 88 to 104, 109 to 129, 135 to 138, 141 to 186, 201 to 212, 215 to 219, 227 to 236 (the rows not named here, 70, 71, 74 to 77, 83 to 87, 105 to 108, 139, 140, 187 to 200, 213, 214, 220 to 226, were checked on the same pages but not individually re-listed); the parameters 0.25, 0.5 (Eq. 111), 1/sqrt(2 beta) (p. 24), the sphere radius 1/sqrt(N) + sqrt(p_max) (p. 25), radius one (p. 25), 1/(beta N M) (p. 27), and the p. 29 assumption; the p. 32 statement "confirmed in several experiments".

Corrected:
- Row (205): the tail terms were written as "tail terms". Now the full expression as printed, p. 34.
- Row (217): the ellipsis was replaced by the six printed terms, p. 36. The bound is unchanged.
- Parameter 3 (p. 29): "so that (1 - eps~) >= 0.5" was not what the page says. The page reads "We can assume eps~ <= 0.5 otherwise (1 - eps~) <= 0.5 in the following."
- Eq. (57) cited on pp. 24 and 37 changed to pp. 24 and 32. The page 37 has no citation of Eq. (57).
- Eq. (78) cited on p. 22 after Eq. (90), not on p. 31, where there is no citation.
- Eqs. (476), (479), (480) cited on pp. 20, 24, 25 became: 476 on pp. 20 and 24, 479 on p. 24, 480 on p. 20, and Lemma A24 by name on pp. 25, 26, 31.
- The Eq. (201)/(202) coefficient question is resolved: the printed "2" is in the image on p. 33, and p. 36 defines h(x) = x2(2 - x).

Not changed: Eq. (211) prints the sum to N, as the row says. The "confirmed in several experiments" claim on p. 32 has no protocol, as the note says.
