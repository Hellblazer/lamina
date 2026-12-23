# Biased ART: segment 2 of 3 (PDF pp. 17-32)

Source: Biased ART, Technical Report CAS/CNS TR-2009-003. Page numbers below are the PDF pages, which match the printed page numbers in this report. Notation: abs(v) is the magnitude |v|; the wedge is the component-wise minimum (fuzzy AND); the circled plus is the smallest box enclosing two boxes. Symbols are transcribed from the page images; the text layer garbles most displayed equations.

## Scope

Pages 17 to 32, covering the printed text from the start of Section 4.3 to the start of Section 8.2 (the checkerboard example, continuing on p. 33 outside this segment). Sections on these pages: 4.3 (Biased ART corrects the ART featural attention anomaly), 4.4 (Biased ART geometry), 5 (Biased ARTMAP model, with 5.1 to 5.10), 6 (Biased ARTMAP illustrations, with 6.1, 6.1.1 to 6.1.3, 6.2), 7 (Biased ARTMAP examples analytically computed, with 7.1, 7.2, 7.2.1 to 7.2.5, 7.3), 8 (Two-dimensional simulations of real-time learning, with 8.1 and 8.2 started).

This part gives the full dynamics of biased ARTMAP. A bias vector e, one entry per complement-coded component (2M entries), is raised after a predictive error that also triggers match tracking. The raised entries subtract from the input and the weights during the search for a new category, so the search avoids features that were attended to before the error. Section 4 states the geometry of biased ART; Section 5 gives the model in eight steps (5.3 to 5.10); Section 6 computes the Figure 7 and Figure 8 examples by hand; Section 7 computes the three-point (Figure 9) and binary (Table 3) examples; Section 8 reports the first two simulations (stripes and checkerboard).

## Content by section

**4.3 Biased ART corrects the ART featural attention anomaly (p. 17).** Explains Figure 8, the six-point example run with biased ARTMAP. Until a predictive error, biased and fuzzy ARTMAP search and learn the same way. After the error, the bias runs against the features the matched pattern attended to. For the six-point example, input 6 first chooses node J=1; the bias falls on feature i=2 (temperature) and moves attention to i=1 (age). Node J=2 is then rejected and node J=3 is chosen. The authors state that across computed examples, biased ARTMAP reduces test-set error and category box overlap without a larger memory. The figure caption (p. 17) gives the regimes: for 0 < lambda <= 0.62 the memories equal fuzzy ARTMAP (lambda = 0); for lambda > 18, input 4 resets node J=2 and a new blue box appears.

**4.4 Biased ART geometry (p. 19).** Geometry of biased ART in the unit box with Figure 4b (on an earlier page, not in this segment). Biased input and biased weight vectors are rectified (A minus e) and (w_J minus e). The biased box R-tilde is placed within the unit box; the biased category box R-tilde_J does not extend as far above R_J as R-tilde extends above a. The reset rule and its geometric form are given (Section 5 restates them).

**5 Biased ARTMAP model (pp. 20 to 23).** Lists the variables (5.1), the parameters (5.2), and the steps of the algorithm: new input (5.3), category choice (5.4), match or mismatch (5.5), match tracking (5.6), bias update (5.7), bias model solution with three cases (5.8), ARTMAP learning (5.9), and testing (5.10). Learning and testing are the fuzzy ARTMAP steps; the bias is used only in search and is reset to zero after learning. Testing uses rho = 0 and R = 0, so the bias stays at zero.

**6 Biased ARTMAP illustrations (pp. 23 to 25).** Hand calculation of Figure 7 (search and bias update; Figure 7 itself is on an earlier page) in 6.1.1 to 6.1.3, and of the six-point example (Figure 8) in 6.2. Section 6.2 derives the two thresholds for lambda that select the Figure 8 regimes: lambda-bar-bar = 109/6 = 18.17 (upper bound: input 4 joins node J=2 in Figure 8d) and lambda-bar = 2/3.225 = 0.620 (lower bound, for the reset at node J=2 in Figure 8f). The reasoning at p. 25 gives a minimum ratio abs(x~)/abs(A~) of 0.5 at e2 = 0.4, which is lambda = 5.33.

**7 Biased ARTMAP examples analytically computed (pp. 25 to 31).** 7.1 says the six-point example shows biasing against attended features can add resets. Table 2 (p. 25) lists the three-point training set: (1.0, 0.1) red, (0.0, 1.0) blue, (1.0, 1.0) blue. The bias can also favour features not yet attended (Figure 9, p. 26). 7.2 gives the calculation for Figure 9 (7.2.1 to 7.2.5): fuzzy ARTMAP resets node J=2 when input 3 arrives, creating a third box; biased ARTMAP does not reset node J=2 when lambda is at least 0.335, so R2 expands to include input 3. Figure 9e and 9f compare test responses; the bias toward feature i=2 leads to more blue predictions. 7.3 gives the binary example with six 0/1 inputs (Table 3, pp. 29 to 30) and states results: fuzzy ARTMAP and biased ARTMAP predict different classes on 19 of 64 test inputs, and biased ARTMAP predicts all six training inputs correctly. Section 7.3 continues onto p. 31 with the input-6 search and the bias for lambda > 9.

**8 Two-dimensional simulations of real-time learning (pp. 32 to 33; this segment holds pp. 32).** Setup: points in the unit square labelled red or blue, presented once in random order to a fast-learning winner-take-all network with lambda = 0 (fuzzy ARTMAP), lambda = 10 (default biased ARTMAP), or lambda to infinity (maximum bias). A sparse training set is the start of a dense training set. The category box overlap index is defined as the average number of boxes R_J that contain a test point. 8.1 Stripes (p. 32, Figure 10 on p. 33): six horizontal stripes, 200 sparse and 1,000 dense points; error falls from 11% to 5.7% (sparse) and from 3.2% to 1.7% (dense) at lambda = 10; fuzzy ARTMAP overlap is about 50% higher. 8.2 Checkerboard (p. 32 begins it; continues on p. 33): 6x6 board, 500 sparse and 2,000 dense points. After 500 points fuzzy ARTMAP test accuracy is 53.4% and biased ARTMAP (lambda = 10) is 63.3%. After 1,500 more points fuzzy ARTMAP has 85 committed nodes against 71 for biased ARTMAP and 56% greater overlap.

## Architecture and mechanisms

- Fuzzy ARTMAP base: F0 to F2 choice-by-difference T_j, winner-take-all choice, vigilance rho, match tracking with rate Gamma, weight learning with rate beta (pp. 20 to 23).
- Bias vector e, length 2M, one entry per complement-coded input feature (p. 20). Entries are raised only while R = r = 1 (a predictive error during match tracking, p. 22). Attended features are those whose matched-pattern value is above average, abs(x)/2M.
- Bias update (p. 22): e_i grows toward lambda times (x_i minus e_i) minus abs(x)/2M, with fast time scale Gamma. The authors take the update as having reached equilibrium, which gives the closed-form Cases 1 to 3 (p. 22).
- Biased input A~ = [A - e]+ and biased weight w~_J = [w_J - e]+ (p. 20). The biased matched pattern x~ = [x - e]+ is used only for the reset test, not for learning. Learning uses the unbiased A and w, so the bias affects the choice of the final node but not the learned weights (p. 23).
- Testing (p. 23): rho = 0, no learning, bias stays zero.
- Geometric view (p. 19): the reset condition is a box-size condition, with R-tilde the biased input box and R-tilde_J the biased weight box.

## Equations

Numbered equations on these pages are (1) on p. 27 and (2) on p. 28. All other displayed equations are unnumbered and are listed here with their section, so every displayed equation on these pages has a row.

| Label as printed | What it defines | Equation as transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| unnumbered, 4.4 | biased matched pattern | x~ = [x - e]+, with x~ = A~ wedge w~_J | x: matched pattern; e: bias; A~: biased input; w~_J: biased weight | p. 19 |
| unnumbered, 4.4 | biased input and weight | A~ = [A - e]+ and w~_J = [w_J - e]+ | A: input; w_J: weight; e: bias | p. 19 |
| unnumbered, 4.4 | reset condition | reset of node J if rho abs(A~) - abs(x~) > 0 | rho: vigilance | p. 19 |
| unnumbered, 4.4 | uncommitted node | if J uncommitted, x~ = A~, so rho abs(A~) - abs(A~) <= 0 and J is not reset | none | p. 19 |
| unnumbered, 4.4 | biased box sizes | abs(R~_J plus R~) = M - abs(x~); abs(R~) = M - abs(A~) | M: number of features | p. 19 |
| unnumbered, 4.4 | geometric reset | abs(R~_J plus R~) - abs(R~) > (M - abs(R~))(1 - rho) | R~_J, R~: boxes | p. 19 |
| unnumbered, 4.4 | fuzzy ART limit | reset when abs(R_J plus a) > M(1 - rho) | a: input point | p. 19 |
| unnumbered, 5.1 | bias vector | e = (e_1 ... e_i ... e_2M) | e_i: bias for feature i | p. 20 |
| unnumbered, 5.1 | biased input | A~ = [A - e]+ = (u~ / v~^c) | u~, v~^c: rectified parts of the complement-coded input | p. 20 |
| unnumbered, 5.1 | biased weight | w~_J = [w_J - e]+ = (u~_J / v~^c_J) | w_J: weight of node J | p. 20 |
| unnumbered, 5.1 | biased matched vector | x~ = [x - e]+ = w~_J wedge A~ | x: matched vector | p. 20 |
| unnumbered, 5.1 | mismatch reset indicator | r = 1 if rho abs(A~) - abs(x~) > 0; r = 0 otherwise | r: mismatch reset | p. 20 |
| unnumbered, 5.1 | predictive error indicator | R = 1 when the active node J makes a predictive error; R = 0 otherwise | R: predictive error | p. 20 |
| unnumbered, 5.3 | new input initialisation | e = 0; A~ = A = (a / a^c); rho = rho-bar; r = R = 0 | a: input | p. 21 |
| unnumbered, 5.4 | choice function | T_j = abs(A wedge w_j) + (1 - alpha)(M - abs(w_j)); uncommitted T_j = alpha M | alpha: choice parameter | p. 21 |
| unnumbered, 5.4 | matched pattern | x = A wedge w_J | w_J: chosen weight | p. 21 |
| unnumbered, 5.5 | matching criterion | node J fails if abs(x~)/abs(A~) < rho | rho: vigilance | p. 21 |
| unnumbered, 5.6 | match tracking | d rho / dt = -(rho - rho-bar) + Gamma R r^c | Gamma: rate; c: exponent as printed | p. 21 |
| unnumbered, 5.7 | bias update (full form) | d e_i / dt = -e_i + Gamma R r [lambda [x~_i - abs(x)/2M]+ - e_i]+ | lambda: bias parameter; M: features | p. 22 |
| unnumbered, 5.7 | bias update (while R = r = 1) | (1/Gamma) d e_i / dt approx [lambda [[x_i - e_i]+ - abs(x)/2M]+ - e_i]+ | Gamma large | p. 22 |
| unnumbered, 5.8 | start of solution | e_i = e_i^old; e_i goes to e_i^new for 0 <= lambda <= infinity | none | p. 22 |
| unnumbered, 5.8 | Case 1 | e_i^new = e_i^old if lambda [ [x_i - e_i^old]+ - abs(x)/2M ] <= 0 | none | p. 22 |
| unnumbered, 5.8 | Case 2 | e_i^new = e_i^old if e_i^old >= lambda [ [x_i - e_i^old]+ - abs(x)/2M ] > 0 | none | p. 22 |
| unnumbered, 5.8 | Case 3 | e_i^new = (x_i - abs(x)/2M) / (1 + lambda^-1) if x_i > e_i^old and lambda [x_i - e_i^old] - abs(x)/2M > e_i^old | none | p. 22 |
| unnumbered, 5.8 | biased input after bias update | A~ = [A - e]+; then A chooses another node J | none | p. 22 |
| unnumbered, 5.9 | weight learning | w_J^new = (1 - beta) w_J^old + beta (w_J^old wedge A) | beta: learning rate | p. 23 |
| unnumbered, 5.9 | fast learning | w_J^new = w_J^old wedge A | none | p. 23 |
| unnumbered, 5.10 | testing | rho = 0 (no reset); R = 0; so e = 0 and no learning | none | p. 23 |
| unnumbered, 6.1.1 | Figure 7a values | A = (1, 0.75, 0.5, 0.25, 0 | 0, 0.25, 0.5, 0.75, 1), M = 5; w_J = (1, 0.75, 0, 0, 0 | 0, 0, 0, 0, 0); x = (1, 0.75, 0, 0, 0 | 0, ...); abs(x)/2M = 1.75/10 = 0.175; rho = 1.75/5 = 0.35 | see row | p. 23 |
| unnumbered, 6.1.2 | Figure 7b bias update | e_1 = (x_1 - 0.175)/(1 + lambda^-1) = 0.825/(1 + lambda^-1); e_2 = (x_2 - 0.175)/(1 + lambda^-1) = 0.575/(1 + lambda^-1) | lambda: bias parameter | p. 24 |
| unnumbered, 6.1.2 | Figure 7b at lambda = 3 | e_1 = 0.619, e_2 = 0.431; A~_1 = 0.381; A~_2 = 0.319 | none | p. 24 |
| unnumbered, 6.1.3 | Figure 7c biased search | w_J = (1, 0, 0.5, 0, 0 | 0, ...) = A wedge w_J = x; x~_1 = 0.381; abs(x~)/abs(A~) = (1.5 - e_1)/(5 - e_1 - e_2) = 0.881/3.950 = 0.223 | none | p. 24 |
| unnumbered, 6.2 | lambda thresholds | lambda-bar-bar = 109/6 = 18.17 (Figure 8d); lambda-bar = 2/3.225 = 0.620 (Figure 8f) | none | p. 24 |
| unnumbered, 6.2 | input 4 at node J=2 | e_2 <= 6/11, or lambda <= 109/6 = 18.17; e_2 from 0.575/(1 + lambda^-1) | none | p. 24 |
| unnumbered, 6.2 | input 6 at node J=1 | e_2 = 0.475/(1 + lambda^-1); reset at J=2 requires e_2 > 0.182, i.e. lambda > 2/3.225 = 0.620 | none | p. 25 |
| unnumbered, 6.2 | input 6 at node J=3 | with rho = 0.45 and lambda-bar < lambda <= lambda-bar-bar, minimum abs(x~)/abs(A~) = 0.5 at e_2 = 0.4 (lambda = 5.33) | none | p. 25 |
| (1) | fuzzy ARTMAP reset test | abs(R_J plus a) > M(1 - rho) | R_J: category box; a: input | p. 27 |
| unnumbered, 7.2.2 | Figure 9b rho after input 3 | rho = abs(x)/abs(A) = (M - abs(R_1 plus a))/M = (2 - 0.9)/2 = 0.55 | M = 2 | p. 27 |
| unnumbered, 7.2.2 | fuzzy reset check | abs(R_2 plus a) = 1 > M(1 - rho) approx 0.9 | none | p. 27 |
| unnumbered, 7.2.3 | Figure 9c bias update | (1/Gamma) d e_i/dt = [lambda [x_i - e_i]+ - abs(x)/2M]+ - e_i; abs(x)/2M = 1.1/4 = 0.275 | none | p. 27 |
| unnumbered, 7.2.3 | e_1 after input 3 | e_1 = (1 - 0.275)/(1 + lambda^-1) = 0.725/(1 + lambda^-1); biased input A~ = (1 - e_1, 1 | 0, 0) | none | p. 27 |
| (2) | biased reset test for node J=2 | abs(R~_J plus R~) <= M(1 - rho) + rho abs(R~) | none | p. 28 |
| unnumbered, 7.2.3 | evaluation of (2) | 1 <= 2(1 - 0.55) + 0.55 abs(R~); abs(R~) = e_1 >= 0.1/0.55 approx 0.182; lambda >= 0.182/0.543 = 0.335 | none | p. 28 |
| unnumbered, 7.2.3 | Figure 9c values | lambda = 1.231 and e_1 = 0.4 | none | p. 28 |
| unnumbered, 7.3 | binary feature vector | a = (a_1 ... a_i ... a_M); w_ij, w_(i+M)j select critical features | M = 6 for the example | p. 29 |
| unnumbered, 7.3 | input 6 match | rho = abs(x)/M = 1/3 after match tracking at node J=2 | M = 6 | p. 30 |
| unnumbered, 7.3 | node J=3 match | abs(x)/M = 1/2 > 1/3 = rho; w_3 = x = (111000 | 000000) | M = 6 | p. 30 |
| unnumbered, 7.3 | bias value at input 6 | e = (5/6)/(1 + lambda^-1) | lambda: bias | p. 31 |
| unnumbered, 7.3 | biased ratio at J=3 | abs(x~)/abs(A~) = (3 - 2e)/(6 - 2e); less than rho = 1/3 when e > 3/4, i.e. lambda > 9 | e: bias | p. 31 |
| unnumbered, 7.3 | node J=1 ratio | abs(x~)/abs(A~) = 3/(6 - 2e) > 1/2 > rho | none | p. 31 |

Count: 50 rows (two numbered, 48 unnumbered). Rows for bias update Case 1 to 3 and the 7.3 values are transcribed from the page; where the printed notation is ambiguous (the double-bar lambda symbol on p. 24 to 25, and the superscript c in the match-tracking equation), the row says so in the Uncertain section.

## Parameters

| Symbol | Value | Units | Page | Used in |
|---|---|---|---|---|
| lambda (bias) | default 10 | none | p. 20 | bias update; simulations (p. 32) |
| alpha (choice) | 10^-8 (alpha = 0+) | none | p. 20 | choice function T_j |
| Gamma (fast integration) | Gamma >> 1, value not given | none | p. 20 | match tracking, bias update |
| beta (learning rate) | 1 (fast learning) | none | p. 20 | weight learning |
| rho-bar (baseline vigilance) | 0 | none | p. 20 | match tracking, new input |
| epsilon (MT-) | -10^-5 (epsilon = 0-) | none | p. 20 | match tracking decay |
| w_iJ initial | 1 | none | p. 20 | weight initialisation |
| M (features in Fig. 7a) | 5 | none | p. 23 | Figure 7 example |
| lambda (Fig. 7b) | 3 | none | p. 24 | Figure 7 bias values |
| lambda-bar-bar (Fig. 8d) | 109/6 = 18.17 | none | p. 24 | Figure 8 regime |
| lambda-bar (Fig. 8f) | 2/3.225 = 0.620 | none | p. 24 | Figure 8 regime |
| M (Fig. 9) | 2 | none | p. 27 | three-point example |
| lambda (Fig. 9c) | 1.231 (e_1 = 0.4) | none | p. 28 | three-point example |
| lambda threshold (Fig. 9) | 0.335 | none | p. 28 | three-point example |
| lambda (binary example) | greater than 9 | none | p. 31 | binary example |

Simulation sizes on p. 32: sparse stripes 200 points, dense stripes 1,000 points; sparse checkerboard 500 points, dense checkerboard 2,000 points. These are data sizes, not parameters.

## Figures and tables

- Figure 8 (p. 17 caption, p. 18 figure): six-point example, biased ARTMAP. Titled biased ARTMAP (0.62 < lambda < 18). Panels a and b show training points and test responses; panels c to f show category boxes as the inputs are learned. Computed example (hand calculation, Section 6.2), with a predicted box structure. Schematic-plus-computed; no data.
- Table 2 (p. 25): three-point training set. Training inputs only.
- Figure 9 (p. 26): three-point example, panels a to f. Panel a shows the training points; b, lambda = 0 with boxes R_1, R_2, R_3; c, lambda at or above the threshold, with the biased box R-tilde and e_1 marked; d, the learned boxes at the same lambda; e and f, test responses for lambda = 0 and lambda at or above the threshold. Panel c notes lambda = 1.231 (e_1 = 0.4). The caption says bias parameters from infinity down to 0.335 (e_1 from 0.725 to 0.182) all give the same learned system and test results (f). Computed example.
- Table 3(a) (p. 29): six binary training inputs with fuzzy ARTMAP and biased ARTMAP test predictions on the training inputs.
- Table 3(b) (p. 30): counts of predicted classes for 64 binary test inputs, fuzzy ARTMAP (lambda = 0) and biased ARTMAP (lambda > 9), with per-node counts.

Figure 7 is referenced throughout Sections 4.4 and 6.1 but is on an earlier page, outside this segment. Figures 10 and 11 are referenced in Section 8 and appear after p. 32.

## Simulations

1. Six-point example, analytical (Section 6.2 and Figure 8, pp. 17 to 18, 24 to 25). Protocol: input 4 then input 6 traced by hand at lambda thresholds 18.17 and 0.620; reported result: at 0.62 < lambda < 18 (Figure 8c to f), input 4 joins node J=2 (R_2), input 5 creates a new blue point box R_3, and input 6 chooses J=3 without reset and expands R_3 (p. 25, Figure 8f). At lambda > 18.17, input 4 resets node J=2 and produces a new blue point box (p. 17 caption).
2. Three-point example, analytical (Section 7.2, Figure 9, p. 26 to 28). Inputs: Table 2. Parameter change: lambda from 0 (fuzzy) to 0.335 or larger (Figure 9c uses 1.231). Reported: at lambda at least 0.335 node J=2 does not reset, R_2 expands to include input 3; test responses show more blue predictions.
3. Binary example, analytical (Section 7.3, Table 3, pp. 29 to 31). Inputs: six binary inputs, each over M = 6 features and complement-coded to 12 components. Parameter: lambda > 9. Reported: 19 of 64 test predictions differ; biased ARTMAP predicts all six training inputs correctly; fuzzy ARTMAP gives +/- ties on inputs 2, 4 and 5.
4. Stripes, simulation (Section 8.1, p. 32). Protocol: points in the unit square, six horizontal stripes, random presentation order, one pass, lambda = 0 or 10 or infinity. Reported: test error 11% to 5.7% (sparse, 200 points) and 3.2% to 1.7% (dense, 1,000 points); overlap about 50% greater for fuzzy ARTMAP. The figure of the stripes example is on p. 33 (not in this segment).
5. Checkerboard, simulation (Section 8.2, p. 32, continuing to p. 33). Protocol: 6x6 board, 500 sparse and 2,000 dense points, lambda = 0 or 10. Reported to p. 32: after 500 points, test accuracy 53.4% (fuzzy) and 63.3% (biased); after 2,000 points, 85 committed nodes (fuzzy) against 71 (biased) and 56% greater overlap for fuzzy. The text of Section 8.2 continues on p. 33.

## Claims, predictions, limits

- Stated by the authors: the bias is the only free parameter (p. 20); with lambda = 0 the model reduces to fuzzy ARTMAP (p. 20).
- Stated: biasing during search affects only the choice of final node; learning uses unbiased inputs (p. 23).
- Stated: testing has no bias (p. 23).
- Stated: the bias update is assumed to reach equilibrium before the node shuts off (p. 22, Gamma large).
- Stated: biased ARTMAP reduces test-set error and category-box overlap across examples without more memory (p. 17); all simulations support the category-overlap prediction (p. 32).
- Stated: the redistribution of attention happens during training and no active biasing occurs at test (p. 32).
- Stated limit: the six-point example shows bias can add resets, so it is not only a source of fewer resets (p. 25, Section 7.1).
- Stated limit: on the checkerboard, biased ARTMAP also makes many errors at 500 points (p. 32).

## Relations

- Builds on: fuzzy ARTMAP, as the pages use it (no citation is printed on these pages). The text refers to fuzzy ART geometry (Section 4.4, with Figure 4b) and the fuzzy ARTMAP dynamics of Figure 5; both figures are on earlier pages.
- Contrasts with: higher baseline vigilance, a hypothesis the six-point example suggests, which the three-point example answers by showing that biasing can also give fewer resets (p. 25, Section 7.1).
- Section 4.3 is titled "ART featural attention anomaly"; the anomaly is defined on earlier pages.
- No author-year citations appear on these pages, and no bibliography is in this segment.

## Forward and backward references

- Symbols defined earlier: A (complement-coded input), w_j, x, T_j, rho, M, alpha, Gamma, beta, rho-bar and epsilon: defined on pp. 20 to 21 of this segment (5.1 to 5.4). The original fuzzy ART definitions are on earlier pages and are in `full_text`.
- Equation (1) and (2) are defined here, on pp. 27 and 28. Figure 4b and Figure 7 are on earlier pages.
- Later parts: Section 8 continues on p. 33; the figure of the stripes example (Figure 10) and checkerboard (Figure 11) follow. Sections after 8 are in later segments. These pages depend on the model in Section 5 for every example that follows.

## Uncertain

- The double-bar lambda (lambda with a bar over and under) on pp. 24, 25 and 28 is written as lambda-bar-bar in this note for the 18.17 threshold and as lambda-bar for 0.620 and 0.335. The image shows two different marks; the note follows the page's own labels in the text.
- Superscript c in the match-tracking equation (p. 21) and in the Gamma R r^c term is printed as a small letter c. Its meaning is not given on these pages; it is transcribed as printed.
- Epsilon on p. 20 is printed as minus 10 to the minus 5 (epsilon = 0 minus). The image shows a minus sign before the 10; the text layer drops it.
- The stripes figure (Figure 10) and checkerboard figure (Figure 11) are not in this segment; the stripes and checkerboard numbers are taken from the text on p. 32 only.
- Table 2 on p. 25 has an empty row between the header and the data rows, as printed. No content is missing from the image.
- Section 6.2 on p. 25 states the case lambda-bar < lambda <= lambda-bar-bar as printed; the page has no figure reference for input 6 at node J=3 beyond "Figure 8".

## Page log

text_layer: PDF p. 17 — Section 4.3 text and the caption of Figure 8 (six-point example; regimes for lambda).
page_view: PDF p. 18 — Figure 8, six-point example panels a to f (biased ARTMAP, 0.62 < lambda < 18).
page_view: PDF p. 19 — Section 4.4 biased ART geometry text with rectified boxes and reset inequalities.
page_view: PDF p. 20 — Section 5 and 5.1 variables (bias vector, biased input, biased weight, biased matched vector, r, R) and 5.2 parameters.
page_view: PDF p. 21 — Sections 5.3 to 5.6 (new input, choice function T_j, match or mismatch, match tracking equation).
page_view: PDF p. 22 — Sections 5.7 and 5.8 (bias update equation, approximation while R = r = 1, Cases 1 to 3).
page_view: PDF p. 23 — Sections 5.9 and 5.10 (weight learning, testing) and 6 and 6.1.1 (Figure 7a values).
page_view: PDF p. 24 — Sections 6.1.2, 6.1.3 (Figure 7b and 7c values) and 6.2 (lambda thresholds 18.17 and 0.620).
page_view: PDF p. 25 — Section 6.2 continued (input 6 at J=1, J=2, J=3) and Section 7 and 7.1 with Table 2 (three-point training set).
page_view: PDF p. 26 — Figure 9 panels a to f (three-point example) with caption.
page_view: PDF p. 27 — Sections 7.2 and 7.2.1 to 7.2.3 start (Figure 9a, 9b, 9c calculations; equation (1)).
page_view: PDF p. 28 — Equation (2), Figure 9c values (lambda = 1.231, e_1 = 0.4), Sections 7.2.4, 7.2.5, and 7.3 start (binary weight vectors).
page_view: PDF p. 29 — Binary feature vector description (7.3) and Table 3(a), binary training set with predictions.
page_view: PDF p. 30 — Table 3(b), test-set predicted-class counts, and the input-6 search for fuzzy and biased ARTMAP.
page_view: PDF p. 31 — Biased ARTMAP input-6 bias terms e_1 and e_2 at 5/6 over (1 + lambda^-1), J=3 reset for lambda > 9, J=1 learning, and weight summaries.
text_layer: PDF p. 32 — Section 7.3 end, Section 8 intro, 8.1 stripes results, and 8.2 checkerboard start.

Bibliography pages: none in this segment.

## Segment check

Rendered and read pp. 18 to 31 at 130 dpi. Pp. 17 and 32 were read from the text layer only; the page log's entries for them were not re-checked.

Counted: the displayed equations on pp. 19 to 31 (the two numbered equations and every unnumbered display), the parameter defaults on p. 20 and the values on pp. 23 to 31, Figure 8 (p. 18), Table 2 (p. 25), Figure 9 (p. 26), Table 3(a) (p. 29), Table 3(b) (p. 30), and the printed headings 4.3 to 8.2. The only missing row was the testing rule of 5.10 (p. 23); added.

Checked against the image, no change needed: rows for 4.4 (p. 19), 5.3 to 5.9 (pp. 21 to 23, including the three bias-update cases and the match-tracking equation with its superscript c), 6.1.2 to 6.2 (pp. 24 to 25), equations (1) and (2) and the 7.2.3 values (pp. 27 to 28), and the 7.3 rows (pp. 30 to 31). Parameters checked: lambda default 10, alpha 10^-8, epsilon -10^-5 (the minus sign is on the page), w_iJ 1, Gamma not given. Table 3(a) and 3(b) counts and the Figure 8 title match.

Corrected (old to new):
- Section 6.2 threshold labels: "lambda-bar = 109/6 = 18.17" to "lambda-bar-bar = 109/6 = 18.17"; "lambda-underbar = 0.620" to "lambda-bar = 0.620", matching the parameter table and the Uncertain section.
- Section 5 step count: "10 steps" to "eight steps (5.3 to 5.10)".
- Bias vector length: "one entry per input feature" to "one entry per complement-coded component (2M entries)".
- Figure 8 description: "panels a to f show training points, test responses and category boxes" to a and b for training points and test responses, c to f for category boxes.
- Figure 9 description: added panel content and the caption's range (lambda from 0.335 to infinity, e_1 from 0.182 to 0.725, same result).
- Equation row count: 44 (two numbered, 42 unnumbered) to 50 (two numbered, 48 unnumbered).
