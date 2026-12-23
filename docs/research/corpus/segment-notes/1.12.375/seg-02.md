# Self-Supervised ARTMAP (CAS/CNS TR-2009-006): segment 2 of 3, PDF pp. 17-32

## Scope

PDF pages 17 to 32 (printed pages 17 to 32). Page 17 opens partway through the Section 4 commitment discussion, with Table 2 at its foot. Pages 17 to 32 contain no bibliography; the reference list falls in a later segment.

Printed headings on these pages:

- Table 2, Commitment definitions (p. 17)
- 5. Distributed Stage 2 learning (p. 18)
- 5.1. Distributed ART learning (p. 18)
- 5.2. Distributed activation patterns (p. 20)
- 6. Modifying the choice function for undercommitted coding nodes (p. 20)
- 6.1. Balancing committed and undercommitted nodes during Stage 2 learning (p. 20)
- 6.2. Balancing committed and uncommitted features during Stage 1 learning (p. 24)
- 6.3. The self-supervised ARTMAP signal function (p. 25)
- 7. Self-supervised learning in the medical diagnosis example (p. 25)
- 8. The Boston satellite imagery testbed (p. 29)
- 8.1. Boston benchmark self-supervised learning (p. 29)

This part of the paper fixes the Stage 2 learning rule and the choice function that Stage 2 needs. Stage 2 is distributed: the F2 code is a contrast-enhanced, normalised pattern, and learning updates every active node in proportion to its activation. Section 5 takes the distributed instar and outstar laws from distributed ART and states the slow-learning solution used in the simulations. Section 5.2 sets the IG CAM activation rule with contrast p = 2. Section 6 replaces the ART choice function with a signal function that lets less committed nodes compete with more committed ones. Sections 6.2 and 6.3 extend that signal function to Stage 1 with the feature-count term M-bar, and give the combined function (11). Sections 7 and 8 test the method on a two-feature medical example and on the Boston satellite benchmark.

## Content by section

Section 4 end and Table 2 (p. 17). Table 2 defines three feature commitment levels for one feature i of node J, using the corners u_iJ and v_iJ of the interval. Uncommitted: u = 1, v = 0, w_iJ + w_{i+M,J} = 2. Undercommitted: 1 >= u > v >= 0, with 2 >= w_iJ + w_{i+M,J} > 1. Committed: u <= v, with 0 <= w_iJ + w_{i+M,J} <= 1. Node commitment Phi_J is 1 for an uncommitted node, 0 < Phi_J <= 1 for an undercommitted node, and 0 for a committed node. The figure beside the table shows each case as a line segment on [0, 1]. The top of p. 17 carries the end of the Figure 8 caption, which describes how a box expands and contracts under slow and fast learning; the figure itself is on p. 16, outside this segment.

Section 5 (p. 18). States that Stage 2 uses the learning laws of distributed ART (Carpenter, 1997). Eq. (5) and eq. (6) are the distributed instar (dInstar) and distributed outstar (dOutstar) laws. The dynamic weight [y_j - tau_ij]^+ is the degree to which coding node j exceeds an adaptive threshold. The text says dInstar depends only on the activity of its target node, while dOutstar depends on the whole active pattern through sigma_i. The paper writes w_ij = 1 - tau_ij and w_ji = 1 - tau_ji.

Section 5.1 (pp. 18-19). Rewrites both laws in weight form. With winner-take-all coding the dynamic weight is w_iJ for the winner and zero otherwise, so fast learning makes bottom-up and top-down weights equal and reduces both laws to the instar law (eq. 3, defined before this segment). The text states that top-down weights are not computed in SS ARTMAP because they will not be used again (p. 19). It names two extensions that would need distributed outstar learning during Stage 2: alternating Stage 1 and Stage 2, and computing the bottom-up/top-down match in testing. The slow-learning solution used in the simulations is given at p. 19, with beta-bar in (0, 1], fast learning beta-bar = 1, and beta-bar = 0.01 for Stage 2 slow learning.

Section 5.2 (p. 20). Distributed F2 activation y is a contrast-enhanced, normalised version of the signal T. The IG CAM rule (Carpenter et al., 1998) gives the steady state. The contrast parameter p sets sharpness: p -> infinity gives winner-take-all, and SS ARTMAP uses p = 2 in Stage 2 and testing. The text says Stage 1 winner-take-all activation corresponds to high confidence and a large p. If a is inside one or more category boxes, activation is shared among them, largest where the containing box is smallest. If a is outside all boxes, activation falls with the distance d(R_j, a).

Section 6 and 6.1 (p. 20-24). The ART choice function favours committed nodes, so early-active nodes block learning elsewhere in Stage 2. Eq. (7) is the choice-by-difference function with alpha set to 0. Figure 9 is a two-node example with node 1 committed (Phi_1 = 0) and node 2 undercommitted in feature 2 (Phi_2 = 0.5). Three candidate signal functions are compared (Figure 9a, 9b, 9c). The paper adopts the third, eq. (9) in Stage 2 form, which divides the distance by (1 - Phi_j) and so balances committed and undercommitted nodes. Eq. (8) expands d(R_j, a) at the start of Stage 2 into the committed distance delta_j plus M Phi_j.

Section 6.2 (p. 24). For Stage 1 only M-bar of the M features are specified. Uncommitted nodes have d = M-bar at this stage, and the numerator of (9) must vanish for uncommitted nodes, which gives eq. (10). The text defines A_i piecewise for Stage 1: a_i for the specified features, 1 - a_i for their complement, and 1 for the unspecified features.

Section 6.3 (p. 25). Eq. (11) is the combined SS ARTMAP signal function, with (2M - |A|) in the numerator so that one function serves both stages. Eq. (12) is Stage 1 and eq. (13) is Stage 2. The denominator mu is constant during Stage 1. Testing uses the same function as Stage 2. An uncommitted node has T_j = alpha M throughout Stage 1, Stage 2 and testing.

Section 7 (pp. 25-28). Medical diagnosis example from Figure 1 (not on these pages). Stage 1 uses only temperature (feature 1) with labels for normal, hypothermic and septic classes. Figure 10 shows five category boxes after the first 28 Stage 1 inputs, with test accuracy near 65%. Figure 10b shows a Stage 2 input at (0.12, 0.75) that lies in one box only, so distributed activation reduces to winner-take-all learning on that box. Figure 10c shows an ambiguous input at (0.28, 0.25) that lies in boxes R1 and R5, which split activation about equally (y ~ 0.5) and so receive small updates. The text says the distributed instar and outstar laws prevent strong learning on weak predictions. Figure 11 shows the result after 10,000 Stage 2 points with slow learning: test accuracy 100%, boxes that do not expand as much as under winner-take-all, and undercommitment falling to 0.

Section 8 and 8.1 (pp. 29-32). Boston satellite imagery testbed (Carpenter, Martens and Ogas, 2005). Seven classes: beach, ocean, ice, river, park, residential, industrial. The image is split into four vertical strips. Stage 1 uses M-bar = 5 blue-channel features on three strips. Stage 2 uses all M = 38 features on the remaining strip, with no labels. Up to 250 labelled pixels per class are drawn at random for Stage 1. The class-averaged accuracy on the test strip is the measure, and the result is averaged over four strip folds (Parsons and Carpenter, 2003), repeated 500 times with different random draws. The text argues that unlabelled Stage 2 pixels are mixtures (15 m resolution), so winner-take-all ARTMAP would overpredict residential by an order of magnitude; that comparison is not shown on these pages. Results (Figure 13a): Stage 1 accuracy 50 to 58 percent, mean 52 percent; Stage 2 above 70 percent on every trial, mean 90 percent. Figure 13b shows one trial by class: ice rises from 0 to 99 percent, and residential and industrial fall, the only two classes that declined. Figure 14 shows confusion matrices for one run: Stage 1 class-based accuracy 35.7 percent, Stage 2 91.7 percent. All beach and ice pixels were predicted industrial after Stage 1, and nearly all of those errors are corrected in Stage 2.

## Architecture and mechanisms

Stage 1: winner-take-all fast learning, with M-bar specified features and the rest uncommitted (p. 25, eq. 12). The committed nodes are the C nodes chosen during Stage 1 (p. 25), which is far fewer than the inputs: the medical example forms five boxes from the first 28 labelled inputs (p. 26). Stage 2: distributed F2 activation under the IG CAM rule with p = 2 (p. 20), distributed instar learning on the active code (eq. 5 and p. 19 solution), and no top-down weight update (p. 19). Choice: the signal function T_j of eq. (9) for Stage 2 and eq. (10) for Stage 1, unified as eq. (11) (pp. 24-25). Node commitment: the degree of undercommitment Phi_J, with Phi_iJ = [u_iJ - v_iJ]^+ averaged over features (p. 23). Input coding: complement coding, with A = (a | a^c) in Stage 1 for specified features and A_i = 1 for unspecified ones (p. 24). Activation sharing: distributed code split among overlapping boxes (p. 20, Figure 10c).

## Equations

Rows follow the printed numbering. Unnumbered displayed equations on these pages are included, since the brief asks for every displayed equation.

| Label as printed | What it defines | Equation transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| (4) | Degree of undercommitment of node J, average over features | Phi_J = (1/M) sum_{i=1..M} [w_iJ - w^c_{i+M,J}]^+ = (1/M) sum_{i=1..M} [w_iJ + w_{i+M,J} - 1]^+ | w_J = (u_J, v^c_J); M features | 18 |
| unnumbered | Undercommitment after Stage 1 activation of a node | Phi_J = (M - Mbar)/M | Mbar specified features | 18 |
| unnumbered | Recall of weight vector | w_J = (u_J, v^c_J), with v^c = 1 - v | u_J, v_J corners of R_J | 18 |
| (5) | dInstar, bottom-up dynamic weight rate | d/dt tau_ij = [ [y_j - tau_ij]^+ - A_i ]^+ = [y_j - tau_ij - A_i]^+ | tau_ij threshold; y_j coding; A_i input | 18 |
| (6) | dOutstar, top-down dynamic weight rate | d/dt tau_ji = [y_j - tau_ji]^+ (sigma_i - x_i), sigma_i = sum_lambda [y_lambda - tau_lambda i]^+ | x_i F1 activity; sigma_i top-down input | 18 |
| unnumbered | Weight definitions | w_ij = 1 - tau_ij; w_ji = 1 - tau_ji | | 18 |
| unnumbered | dInstar in weight form | d/dt w_ij = -[y_j - (1 - w_ij) - A_i]^+ | | 19 |
| unnumbered | dOutstar in weight form | d/dt w_ji = -[y_j - (1 - w_ji)]^+ (sigma_i - x_i), sigma_i = sum_lambda [y_lambda - (1 - w_lambda i)]^+ | | 19 |
| unnumbered | WTA dynamic weight | [y_j - tau_ij]^+ = (1 - tau_iJ) if j = J, else 0 = w_iJ if j = J, else 0 | J winner | 19 |
| unnumbered | dInstar slow-learning solution | w_ij = w_ij^old - beta-bar [y_j - (1 - w_ij^old) - A_i]^+, 0 < beta-bar <= 1 | beta-bar learning rate | 19 |
| (7) | Choice-by-difference with alpha set to 0 | T_j ~= M - d(R_j, a) | d distance from a to R_j | 21 |
| unnumbered | ART choice function, geometric form | T_j = M - (|w_j| - |A wedge w_j|) - alpha (M - |w_j|) = M - d(R_j, a) - alpha |R_j| | alpha small, positive | 21 |
| (8) | Expansion of d(R_j, a) at the start of Stage 2 | d(R_j, a) = |w_j| - |A wedge w_j| = sum_{i=1..2M} [w_ij - A_i]^+ = sum_{i=1..Mbar} ([w_ij - a_i]^+ + [w_{i+M,j} - (1 - a_i)]^+) + sum_{i=Mbar+1..M} ((1 - a_i) + (1 - (1 - a_i))) = ... + M - Mbar = ... + M Phi_j (the page prints this chain; each feature sums to 1) | Mbar, M, Phi_j | 21 |
| 9a (Fig. 9a) | Committed-favouring signal | T_j ~= M - d(R_j, a) = M(1 - Phi_j) - delta_j | delta_j committed distance | 22 |
| 9b (Fig. 9b) | Undercommitted-favouring signal | T_j ~= M(1 + Phi_j) - d(R_j, a) = M - delta_j | | 22, 23 |
| 9c (Fig. 9c) | Balanced signal | T_j ~= (M - d(R_j, a))/(1 - Phi_j) = M - delta_j/(1 - Phi_j) | | 22, 24 |
| unnumbered | Feature undercommitment | Phi_iJ = [u_iJ - v_iJ]^+ | | 23 |
| unnumbered | Node undercommitment, average | Phi_J = (1/M) sum_{i=1..M} Phi_iJ | | 23 |
| unnumbered | Committed distance | delta_j = sum_{i=1..Mbar} ([w_ij - a_i]^+ + [w_{i+M,j} - (1 - a_i)]^+) | committed features only | 23 |
| unnumbered | Balanced signal, stated with the M Phi term | T_j ≅ (M - d(R_j, a))/(1 - Phi_j) = (M - (delta_j + M Phi_j))/(1 - Phi_j) = M - delta_j/(1 - Phi_j) (the page prints the bracket around delta_j + M Phi_j; p. 24 image) | | 24 |
| unnumbered | Worked values at a = (0.8, 0.8) | T_1 = 2 - delta_1; T_2 = 2 - 2 delta_1 (as printed in the Figure 9c text) | delta_1 = 0.6, delta_2 = 0.5 | 23, 24 |
| (9) | Stage 2 signal function with winner damping | T_j = (M - (|w_j| - |A wedge w_j|))/(1 - gamma Phi_j) - alpha (M - |w_j|) = (M - d(R_j, a))/(1 - gamma Phi_j) - alpha |R_j|, 0 < gamma < 1 | gamma damping constant | 24 |
| unnumbered | Input coding in Stage 1 | A_i = a_i for i = 1..Mbar; (1 - a_i) for i = (1 + M)..(Mbar + M); 1 otherwise | | 24 |
| (10) | Stage 1 signal function, numerator uses Mbar | T_j = (Mbar - (|w_j| - |A wedge w_j|))/(1 - gamma Phi_j) - alpha (M - |w_j|) = (Mbar - d(R_j, A))/(1 - gamma Phi_j) - alpha |R_j| | | 24 |
| unnumbered | Phi of nodes chosen in Stage 1 | Phi_j = 1 - Mbar/M | | 25 |
| unnumbered | Reconciliation of Stage 1 and Stage 2 | 2M - |A| = Mbar (Stage 1); M (Stage 2) | |A| = 2M - Mbar in Stage 1 | 25 |
| (11) | Combined SS ARTMAP signal function | T_j = ((2M - |A|) - (|w_j| - |A wedge w_j|))/(1 - gamma Phi_j) - alpha (M - |w_j|), 0 < gamma < 1, alpha > 0 | |A| = 2M - Mbar (Stage 1) or M (Stage 2) | 25 |
| (12) | Stage 1 form | T_j = (Mbar - (|w_j| - |A wedge w_j|))/mu - alpha (M - |w_j|) = (Mbar - d(R_j, a))/mu - alpha |R_j| | | 25 |
| (13) | Stage 2 and testing form | T_j = (M - (|w_j| - |A wedge w_j|))/(1 - gamma Phi_j) - alpha (M - |w_j|) = (M - d(R_j, a))/(1 - gamma Phi_j) - alpha |R_j| | | 25 |
| unnumbered | Denominator constant over Stage 1 | mu = 1 - gamma (1 - Mbar/M) | | 25 |

Eq. (1), the ART choice function, and eq. (3), the instar law, are defined before this segment. In full_text, eq. (1) appears at about line 167 (T_j = |A wedge w_j| + (1 - alpha)(M - |w_j|)), and eq. (3) at about line 213. Eq. (2) at full_text line 187 gives the geometric form of the same function.

Note on the |R_j| term: with |w_j| = 2M for an uncommitted node, |R_j| = M - |w_j| = -M, so -alpha |R_j| = alpha M. This is why T_j = alpha M for an uncommitted node in eqs. (10) to (13) (p. 25). The text states this result without showing the substitution.

## Parameters

| Symbol | Value | Units | Page | Where used |
|---|---|---|---|---|
| M | 38 (Boston, Stage 2 and testing) | features | 29 | Eqs. (8), (11) to (13); Figures 13 and 14 |
| M | 2 (medical example; stated in the Figure 8 caption, p. 16: "With M = 2 and M-bar = 1") | features | 16, 23 | Figure 8 caption; Figure 9 and Section 7 |
| Mbar (M-bar) | 5 (Boston, Stage 1, blue features) | features | 29 | Eqs. (10), (12) |
| Mbar | 1 (medical example; stated in the Figure 8 caption, p. 16, and temperature only in Stage 1 per the Figure 1 caption, p. 5) | features | 5, 16, 25-26 | Figure 1, Figure 8, Section 7 |
| beta-bar | 1 (fast learning) | rate | 19 | Eq. (dInstar solution) |
| beta-bar | 0.01 (Stage 2 slow learning in the Section 5 computations, and Figure 11; the rate used for the Boston simulations is not stated on pp. 17-32) | rate | 19, 28 | Section 5 solution; Figure 11 |
| beta-bar | 0.5 (Figure 10 only, chosen to make changes visible; stated as uncharacteristically high) | rate | 28 | Figure 10b, 10c |
| p (IG CAM contrast) | 2 (Stage 2 and testing) | dimensionless | 20 | Section 5.2 |
| gamma | 0 < gamma < 1, no value given on these pages | dimensionless | 24-25 | Eqs. (9), (11) to (13) |
| alpha | alpha > 0, small; no value on these pages | dimensionless | 21, 25 | Eqs. (7), (11) |
| Phi_1 (Fig. 9) | 0 (committed) | dimensionless | 22 | Figure 9 example |
| Phi_2 (Fig. 9) | 0.5 | dimensionless | 22 | Figure 9 example |
| w_1 (Fig. 9) | (0.5, 0.5 | 0.5, 0.5) | weights | 22 | Figure 9 example |
| w_2 (Fig. 9) | (0.3, 1 | 0.7, 1) | weights | 22-23 | Figure 9 example |
| a (Fig. 9) | (0.8, 0.8) | input | 23 | delta_1 = 0.6, delta_2 = 0.5 |
| Stage 1 sample size, medical | first 28 inputs | inputs | 26 | Figure 10a |
| Stage 2 sample size, medical | 10,000 points | inputs | 28 | Figure 11 |
| Test accuracy, medical, Stage 1 | about 65 percent (near-optimal, stated) | percent | 26 | Figure 10a |
| Test accuracy, medical, Stage 2 | 100 percent (stated) | percent | 28 | Figure 11 |
| Boston labelled pixels | up to 250 per class at random | pixels | 29 | Stage 1 sample |
| Boston repetitions | 500 | trials | 29 | Figure 13a |
| Boston strips | 4 vertical strips (cross-validation) | strips | 29-30 | Figure 12a |
| Boston pixels | 216,000 total; 28,735 labelled; 6,634 non-ocean labelled | pixels | 30 | Figure 12 caption |
| Boston pixel resolution | 15 m | metres | 29 | Text, p. 29 |

Table 2 gives the commitment conditions (paper values, not a numerical table): uncommitted u_iJ = 1, v_iJ = 0; undercommitted 1 >= u > v >= 0; committed u <= v (p. 17).

## Figures and tables

Table 2, p. 17: definitions of feature and node commitment levels. Schematic.

Figure 9, pp. 22-23: a schematic of a two-node example, showing which points a favour node 1 under three signal functions (9a, 9b, 9c). Schematic, analytic geometry, not data. Inputs: the weight vectors and Phi values given in the caption.

Figure 10, pp. 27-28: category boxes on the medical example, (a) after 28 Stage 1 inputs, (b) and (c) after Stage 2 inputs at (0.12, 0.75) and (0.28, 0.25). Simulation output. Beta-bar = 0.5 in this illustration (p. 28).

Figure 11, p. 28: category boxes after 10,000 Stage 2 points with beta-bar = 0.01 on the medical example. Simulation output; test accuracy 100 percent.

Figure 12, p. 30: satellite image (a) and labelled ground truth (b) of the Boston testbed with the four strips. Data.

Figure 13, p. 31: (a) test accuracy histograms over 500 trials, Stage 1 and Stage 2; (b) per-class accuracy for one trial. Simulation output. Stage 2 uses all 38 features with no labels. No winner-take-all comparison is shown on these pages.

Figure 14, p. 32: confusion matrices for one Boston run, Stage 1 (35.7 percent) and Stage 2 (91.7 percent). Simulation output.

Count on these pages: 1 table (Table 2) and 6 figures (9 to 14).

## Simulations

Simulation 1, Figure 10 (medical, pp. 26-28). Protocol: 28 Stage 1 inputs in temperature (feature 1) with labels; Stage 2 presents unlabelled inputs with shock; beta-bar = 0.5. Reported: boxes after Stage 1 (Figure 10a) and after the two example Stage 2 inputs (Figure 10b, 10c). Text reports weight changes only at the single-box input and the small update at the ambiguous input.

Simulation 2, Figure 11 (medical, p. 28). Protocol: start from Figure 10a boxes; 10,000 Stage 2 points, beta-bar = 0.01. Reported: test accuracy 100 percent; coding nodes 1 to 5 almost fully committed; boxes do not expand as much as under winner-take-all.

Simulation 3, Figures 13 and 14 (Boston, pp. 29-32). Protocol: Stage 1 with up to 250 labelled pixels per class on five blue features in three strips; Stage 2 with all 38 features and no labels in the fourth strip; testing on the fourth strip; class-averaged accuracy; four strip folds, repeated 500 times. Reported: Stage 1 accuracy 50 to 58 percent, mean 52 percent; Stage 2 above 70 percent on every trial, mean 90 percent; ice 0 to 99 percent in one trial; per-class declines in residential and industrial only (Figure 13 caption); confusion matrices for one run, Stage 1 35.7 percent and Stage 2 91.7 percent (Figure 14). The text reports a winner-take-all overprediction of residential by an order of magnitude without showing its data.

The Boston text gives 500 simulations and a mean of 90 percent for Stage 2. Figure 13a shows a Stage 2 mean near 90 percent, which agrees with the text.

## Claims, predictions, limits

The authors claim that distributed Stage 2 activation focuses learning on confident predictions, and that ambiguous unlabelled points produce little weight change however often they are presented (pp. 26, 30 and 32).

The authors claim that the signal function in eq. (11) lets undercommitted nodes compete without letting uncommitted nodes overwhelm the code (pp. 21-25). The argument is analytic; the simulations do not test it on its own.

The authors state that winner-take-all ARTMAP would overpredict residential by an order of magnitude on the Boston benchmark (p. 29). This comparison is stated, not shown, on these pages.

The authors say that the top-down weights are not computed in the current SS ARTMAP algorithm, and that extensions which alternate Stage 1 and Stage 2, or which need bottom-up/top-down matching in Stage 2 or testing, would need distributed outstar learning (p. 19).

The authors say that Stage 1 winner-take-all activation corresponds to a high-confidence contrast parameter p (p. 20). This is a hypothesis, not a tested result, on these pages.

The Figure 10 illustration uses beta-bar = 0.5 on purpose and is said to be unrepresentative of the slow rule (p. 28).

## Relations

The paper builds on distributed ART (Carpenter, 1997), distributed ARTMAP (Carpenter et al., 1998), fuzzy ART and ARTMAP choice-by-difference (eq. 7, p. 21), complement coding (Carpenter, Grossberg and Rosen, 1991, as cited earlier), and the instar and outstar laws (Grossberg, 1976 and 1968, cited for eq. 3 before this segment). The text says it replaces the ART choice function T_j with the Stage 2 signal of eq. (9) and the Stage 1 signal of eq. (10). It contrasts itself with self-training (Chapelle et al., 2006, p. 3, cited at p. 32), where the system learns from its own winner-take-all predictions. The Boston benchmark follows the protocol of Parsons and Carpenter (2003) and the testbed of Carpenter, Martens and Ogas (2005). The text on p. 18 cites Carpenter (1994) for the dOutstar total input sigma_i.

## Forward and backward references

Symbols defined before this segment:

- A (complement-coded input vector, A = (a | a^c)), defined in the complement coding passage at full_text lines 92-96.
- Choice function T_j, eq. (1), at full_text line 167 (and eq. (2) at line 187).
- Instar law, eq. (3), at full_text line 213.
- Weight vector w_J = (u_J | v^c_J), full_text line 144.
- Undercommitment and Table 2 defined on p. 17 (this segment), using u_iJ and v_iJ from the earlier sections.
- |A| = 2M - Mbar in Stage 1, full_text line 262.

Symbols and results used here that are defined or set elsewhere:

- Table 5 default parameter values (full_text line 710), at a later point in the paper. Table 5 is cited on p. 28 for the Figure 10 illustration.
- Figure 1 (medical example) and Table 1 (learning paradigms) are earlier in the paper (full_text lines 37-55).
- Parameters alpha and gamma are given no numeric value on these pages. Table 5 is the place to look for them.

What later parts depend on from here: the Stage 2 learning rule (eq. 5 and the beta-bar solution) and the signal functions (eqs. 9 to 13). The text on p. 19 says extensions that alternate stages would need distributed outstar learning in Stage 2; this segment does not say where those extensions are treated.

## Page log

page_view: PDF p. 17 — Table 2 (commitment definitions with interval diagrams and conditions) and the end of the Section 4 text, with the Figure 8 caption fragment at the top.
page_view: PDF p. 18 — Recall w_J; eq. (4); Section 5 and 5.1 start; eqs. (5) and (6); the weight definitions w_ij = 1 - tau_ij and w_ji = 1 - tau_ji.
page_view: PDF p. 19 — Weight-form dInstar and dOutstar; the winner-take-all dynamic weight; the top-down weights not computed in SS ARTMAP; the dInstar slow solution with beta-bar.
page_view: PDF p. 20 — Section 5.2 (distributed activation patterns, IG CAM rule with p = 2); Section 6 and 6.1 opening.
page_view: PDF p. 21 — Eq. (7) (choice-by-difference with alpha = 0), the unnumbered T_j expression with alpha, and eq. (8) expansion of d(R_j, a).
page_view: PDF p. 22 — Figure 9 (three panels a, b, c) with the caption opening: schematic, two-node example.
page_view: PDF p. 23 — Figure 9 caption continuation; Table 2 and Phi definitions; delta_j; the T_j = M - delta_j form (Figure 9b).
page_view: PDF p. 24 — Figure 9c formulas; Section 6.2; eq. (9); A_i piecewise definition; eq. (10).
page_view: PDF p. 25 — Phi_j = 1 - Mbar/M; reconciliation 2M - |A|; Section 6.3; eqs. (11), (12), (13); mu definition; Section 7 start.
page_view: PDF p. 26 — Section 7 medical example text on Figure 10a, 10b, 10c. No figure on this page.
page_view: PDF p. 27 — Figure 10 (a) Stage 1 boxes; (b) and (c) Stage 2 boxes for the medical example, with caption opening.
page_view: PDF p. 28 — Figure 10 caption continuation; Figure 11 text and caption; Figure 11 box diagram.
page_view: PDF p. 29 — Section 8 and 8.1, Boston testbed text and benchmark protocol; M-bar = 5, M = 38.
page_view: PDF p. 30 — Boston results text (Stage 1 50 to 58 percent, Stage 2 mean 90 percent); Figure 12 (satellite image and ground truth, four strips).
page_view: PDF p. 31 — Figure 13 (a) histograms of test accuracy over 500 trials; (b) per-class accuracy for one trial.
page_view: PDF p. 32 — Confusion matrices, Figure 14 (a) Stage 1 35.7 percent; (b) Stage 2 91.7 percent; text on self-training (Chapelle et al., 2006).

## Uncertain

- The text states that winner-take-all ARTMAP overpredicts residential by an order of magnitude on the Boston benchmark (p. 29). No winner-take-all result appears on pp. 17-32, so this claim is not checked here.
- The alpha and gamma values are not given on these pages. Table 5 (later in the paper) is the likely source.
- M = 2 and Mbar = 1 for the medical example are stated in the Figure 8 caption (p. 16), "With M = 2 and M-bar = 1". No inference is needed.
- The Figure 9c text prints T_1 = 2 - delta_1 and T_2 = 2 - 2 delta_1 at a = (0.8, 0.8), with subscript 1 on delta in the T_2 line (p. 24 image). T_1 follows from the printed M - delta_j/(1 - Phi_j) with delta_1 = 0.6 (T_1 = 1.4). T_2 does not: with delta_2 = 0.5 and Phi_2 = 0.5 the same expression gives 1.0, while 2 - 2 delta_1 gives 0.8. The subscript may be a typo for delta_2; the value is kept as printed.
- The Figure 9 text says Phi_2 = 0.5 is the average over two features with feature 2 uncommitted. I checked delta_1 = 0.6 and delta_2 = 0.5 from the printed weights, and both agree with the text.
- Eq. (8) uses a_i (fully featured Stage 2 input). The Stage 1 form A_i = 1 for unspecified features is given separately on p. 24. I did not find a conflict, but the two conventions are easy to confuse.
- Bibliography: none of pp. 17-32 is bibliography (bibliography_pages empty).

## Segment check

Checked against the page images (rendered at 200 dpi) for PDF pp. 18, 19, 20, 21, 22, 23, 24, 25, 28, 29, 31. Pages 17, 26, 27, 30 and 32 were not rendered in this check; their content is the text layer already in the note.

Counted: displayed equations on pp. 17-32 are eqs. (4) to (13), plus the unnumbered displays on pp. 18 (recall of w_J, the Phi_J = (M - Mbar)/M result), 19 (weight-form dInstar and dOutstar, the winner-take-all dynamic weight, the beta-bar solution), 21 (the geometric choice function), 22 to 23 (the Figure 9 panel formulas, Phi_iJ, the average Phi_J, delta_j, T_j = M - delta_j), 24 (the balanced form, A_i piecewise) and 25 (Phi_j = 1 - Mbar/M, the 2M - |A| reconciliation, mu). Every one has a row in the table. Page 20 has no displayed equation. Table 2 (p. 17) is in the note. Printed headings on pp. 17-32 (Table 2; 5, 5.1, 5.2; 6, 6.1, 6.2, 6.3; 7; 8, 8.1) are all covered.

Added: nothing. No equation, table, or heading was missing from the segment's rendered pages.

Accuracy checked (19 items): equation rows (4), (5), (6), (7), (8), (9), (10), (11) to (13); parameters beta-bar = 0.01 and 0.5 (Figure 10), p = 2, M = 38 with Mbar = 5, and 250 pixels with 500 trials; figure descriptions of Figure 9b and 9c, Figure 11, and Figure 13 (a) and (b). All agree with the page image, including delta_1 = 0.6, delta_2 = 0.5, the 9c form, and the 13b per-class decline in residential and industrial only.

Checked on the p. 30 text layer: it prints "between 50% and 58%" across the 500 simulations, so the 50 to 58 range stays as written above. The lowest Figure 13a bar starts just under 50 percent; that is a figure reading the text does not state.

Not verified in this check: the Figure 10 and Figure 14 image content (p. 27, p. 32) and the p. 30 text and Figure 12.
