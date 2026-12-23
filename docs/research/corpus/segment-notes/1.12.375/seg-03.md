# Self-Supervised ARTMAP, segment 3 of 3 (PDF pp. 33–48)

## Scope

PDF pages 33 to 48 of the 48-page CAS/CNS TR-2009-006 report. Printed page numbers match the PDF page numbers. Content, as printed:

- p. 33 (continued text from the Boston benchmark section, whose heading is on an earlier page): Table 3 and the Stage 1 feature-subset results.
- p. 34: Figure 15 and section 9, "Experimental studies of self-supervised learning".
- p. 35: section 9 (continued) and section 10, "Related models of self-supervised learning".
- p. 36: section 10 (continued), section 11 "Conclusion", and "Acknowledgements".
- pp. 37–39: "References" (bibliography, pages 37, 38, 39).
- p. 40: "Appendix A, Self-supervised ARTMAP algorithm", with Figure 16 (network schematic).
- pp. 41–42: Table 4 (notation) and its continuation.
- p. 43: Table 5 (parameters).
- pp. 44–48: Appendix sections A.1 "Self-supervised learning – Stage 1" (A.1.1 Initialize the system, A.1.2 Stage 1 learning), A.2 "Self-supervised learning – Stage 2", A.3 "Testing", A.4 "Voting", A.5 "Cross-validation of image dataset (Boston testbed)" (A.5.1 Stage 1 training, A.5.2 Stage 2 training, A.5.3 Testing).

This part of the document argues that self-supervised ARTMAP (SS ARTMAP) is a learning protocol in which a system trained on labeled data with a limited feature set (Stage 1) continues learning, without labels, on an expanded feature set (Stage 2). It gives the Boston benchmark results for different Stage 1 feature subsets, a short review of human and neural evidence and of related semi-supervised and missing-feature models, and the full algorithm: Stage 1 and Stage 2 learning, testing, voting, and the cross-validation protocol.

## Content by section

- Table 3 and Figure 15 (p. 33–34): SS ARTMAP on the Boston benchmark for seven Stage 1 feature subsets. The Full (38 features) and Visible (26) subsets give near-perfect Stage 1 test accuracy, unchanged or slightly harmed by Stage 2. The Raw (9), Blue (5) and Red-Green (7) subsets give about 50% at Stage 1 and about 80–90% after Stage 2. Raw blue (1) and Raw red-green (2) give Stage 1 performance similar to the others, but Stage 2 does not improve it much. The text says Stage 1 learning did not give a sufficient foundation for Stage 2 in those last two cases. The Blue subset is the one used in the authors' Figures 13 and 14, which are not on these pages.
- Section 9, "Experimental studies of self-supervised learning" (pp. 34–35): an argument from aging research. Healey, Campbell and Hasher (2008) are cited for the claim that humans attend to more input features over their lifetimes. Kim, Hasher and Zacks (2007) are cited for older subjects using contextual information better when relevance is not specified in advance. The text reads the aging literature as supporting the SS ARTMAP hypothesis. A second paragraph cites Li and DiCarlo (2008) for inferotemporal neurons showing self-supervised increases in selectivity and tolerance. A third paragraph cites Smith and Minda (2000) on unlearning in human categorization, and Amis, Carpenter, Ersoy and Grossberg (2009) for ARTMAP simulations of forgetting. The authors say the noise hypothesis (b) fits the data better and is consistent with the SS ARTMAP mechanism. The unsupervised hypothesis (a) is described as Stage 2 learning with no novel features specified, which the text says does not give enough learning to model the data.
- Section 10, "Related models" (pp. 35–36): SS ARTMAP is said to introduce a new paradigm, with no prior work addressing it directly. Semi-supervised learning is contrasted with it: all inputs there have the same features, and the review of Chapelle, Schölkopf and Zien (2006) and Zhu (2005) is cited for sensitivity to data distribution. Missing-feature methods are discussed next: imputation (Little and Rubin, 2002; Lim, Leong and Kuan, 2005 for fuzzy ARTMAP; Tresp, Neuneier and Ahmad, 1995 for multilayer perceptrons), structural missing features (Chechik et al., 2008, a margin-based SVM; Ishibuchi et al., 1993, interval-valued hidden nodes).
- Section 11, "Conclusion" (p. 36): SS ARTMAP is described as defining a novel problem space that may be tested on almost any existing dataset designed for supervised learning. The learning sequence is a supervised "textbook" phase followed by an unsupervised "real world" phase. The example given is an image recognition task where sensor data is later augmented with unlabeled data from a new sensor.
- Acknowledgements (p. 36): SyNAPSE program funding (DARPA prime contracts HR0011-09-3-0001 and HR0011-09-C-0001, with the Hewlett-Packard and HRL subcontracts) and CELEST, NSF SBE-0354378.
- References (pp. 37–39): bibliography. Not an equation or figure page. The text of pp. 33–48 cites only Healey et al. 2008, Kim et al. 2007, Li and DiCarlo 2008, Smith and Minda 2000, Amis et al. 2009, Chapelle et al. 2006, Zhu 2005, Little and Rubin 2002, Lim et al. 2005, Tresp et al. 1995, Chechik et al. 2008 and Ishibuchi et al. 1993. Every other entry, including the Carpenter-family works, Grossberg 1968 and 1976, Parsons and Carpenter 2003 and Williamson 1996, is listed but not cited on these pages. Krashen (2004) is listed but not cited on these pages. Each entry carries a URL as printed; these are not reproduced here.
- Appendix A intro (p. 40): says Figure 16 and Table 4 give notation and Table 5 gives default parameter values.
- Table 4 (pp. 41–42): notation. Symbols include M and M̄ (features specified in Stage 2 and in Stage 1, M̄ ≤ M), a, A (complement-coded input, |A| = 2M̄ or 2M), K and K′, J, C, Λ and Λ′, T_j, y, σ_i, σ_k, w_ij (F0→F2), w_ji (F2→F1), Φ_j, κ_j, ρ, the fuzzy min ∧ and max ∨, the L1 norm |·|, and rectification [·]+.
- Table 5 (p. 43): default and Boston-benchmark values for the parameters (see Parameters below).
- A.1 Stage 1 (pp. 44–45): winner-take-all supervised learning. Initialization sets C = 0, w_ij = 1, T_j = αM and Φ_j = 1. Each training pair a → K is complement-coded with M̄ features. Coding signals T_j are computed, candidate nodes Λ are those above αM, and the winner J is the argmax of T_j over Λ. A vigilance test (|A∧w_J|/|A| < ρ) resets J. If J predicts K, weights are updated by the A.1.2 step 7 bottom-up and top-down rule (fast learning β̄ = 1 in the Boston run). If J predicts the wrong class, match tracking sets ρ = |A∧w_J|/|A| + ε, and J is reset. If no candidate passes, a new node is committed with w_iC = A_i and κ_C = K. The undercommitment Φ_J is updated from the weights.
- A.2 Stage 2 (pp. 45–46): unsupervised distributed learning. All M features are specified, output classes are not used, and vigilance is ρ = 0. Coding activity is distributed over the nodes in Λ. Nodes whose point boxes equal the input (Λ′) take equal activation. Otherwise activation follows a power rule with p. Learning is slow (β̿ = 0.01 in the Boston run): each weight decreases by β̿ times the rectified term y_j − (1 − w_ij) − A_i (A.2 step 8, p. 46).
- A.3 Testing (pp. 46–47): the same T_j, Λ and Λ′ computation and the same distributed activation as Stage 2, with no learning. The mapping field σ_k sums y_j over the nodes in Λ with κ_j = k, and K′ is the argmax of σ_k.
- A.4 Voting (p. 47): V systems trained with different sampling or ordering. Predictions are by majority vote.
- A.5 Cross-validation on the Boston testbed (pp. 47–48): the data is divided into F strips. For each strip f, Stage 1 trains on the labeled inputs of the other F−1 strips, with a fixed Stage 1 feature subset and at most P inputs per class. Stage 2 trains on all fully featured inputs in strip f, labeled and unlabeled. Testing reports per-class and average class accuracy on the labeled inputs in f.

## Architecture and mechanisms

- Input field F0 (complement-coded input A, Fig. 16 p. 40), coding field F2 (winner-take-all in Stage 1, distributed in Stage 2 and testing, Table 4 p. 41 and A.1–A.3), match field F1 (top-down weights w_ji, tested against vigilance ρ), and mapping field F^ab with output node z_k (Fig. 16, p. 40).
- Stage 1: supervised, fast-learning ART-style coding (β̄ = 1) with match tracking (ε = −0.01) and an undercommitment factor Φ_j that limits the signal rule (A.1, pp. 44–45).
- Stage 2: unsupervised instar learning on the distributed code, slow (β̿ = 0.01), with ρ = 0 (A.2, pp. 45–46). The algorithm states that top-down weight updates are not computed when ρ = 0 (p. 45).
- Signal rule: T_j = [(2M − |A|) − (|w_j| − |A∧w_j|)]/(1 − γΦ_j) − α(M − |w_j|), with γ ≤ 1 − α so that T_j ≤ M (Table 5, p. 43). Table 5 calls the rule the "IG CAM Rule"; the expansion of IG is not printed on these pages.
- Distributed code: the CAM rule with power p. The text says the code becomes winner-take-all as p → ∞ (Table 5 p. 43).

## Equations

Equations are unnumbered in the print. Each displayed equation is listed by its location in the appendix. Symbols as printed, pages in the PDF.

| Label as printed | What it defines | Equation transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| A.1.1 step 2 (unnumbered) | Initial weights | w_ij = 1 | w_ij bottom-up weight | p. 44 |
| A.1.1 step 3 (unnumbered) | Initial coding signal | T_j = αM | α signal rule parameter; M features | p. 44 |
| A.1.1 step 4 (unnumbered) | Initial undercommitment | Φ_j = 1 | Φ_j undercommitment | p. 44 |
| A.1.2 step 3 (unnumbered) | Complement coding, Stage 1 | A_i = a_i, A_{i+M̄} = 1 − a_i for i = 1…M̄; A_i = A_{i+M} = 1 for i = M̄+1…M; \|A\| = 2M − M̄ | a feature vector; A complement-coded input | p. 44 |
| A.1.2 step 4 (unnumbered) | Coding field signal T_j, Stage 1 | T_j = [(2M − \|A\|) − (\|w_j\| − \|A∧w_j\|)] / (1 − γΦ_j) − α(M − \|w_j\|), j = 1…C | γ undercommitment factor; Φ_j; w_j | p. 44 |
| A.1.2 step 5 (unnumbered) | Candidate set Λ | Λ = {j : T_j > αM} ⊆ {1,…,C} | Λ candidate nodes | p. 44 |
| A.1.2 step 7 (unnumbered) | Winner | J = argmax_{j∈Λ} T_j, ties broken randomly; y_J = 1, other y_j = 0 | J chosen node; y coding activation | p. 44 |
| A.1.2 step 7 (unnumbered) | Matching criterion | \|A∧w_J\| / \|A\| < ρ, then J is reset and removed from Λ | ρ vigilance | p. 44 |
| A.1.2 step 7 (unnumbered) | Top-down and bottom-up update, correct class | w_iJ = w_Ji = w_iJ^old − β̄[w_iJ^old − A_i]+ for i = 1…2M; fast learning β̄ = 1 gives w_iJ = w_Ji = A_i ∧ w_iJ^old | β̄ Stage 1 learning fraction; [·]+ rectification | pp. 44–45 |
| A.1.2 step 7 (unnumbered) | Undercommitment update, Stage 1 | Φ_J = (1/M) Σ_{i=1}^{M} [w_iJ − (1 − w_{i+M,J})]+ | M features; Φ_J | p. 45 |
| A.1.2 step 7 (unnumbered) | Match tracking, wrong class | ρ = \|A∧w_J\| / \|A\| + ε | ε match tracking parameter (−0.01) | p. 45 |
| A.1.2 step 8 (unnumbered) | New node commitment | w_iC = A_i (i = 1…2M), κ_C = K; C ← C + 1 | C count of activated nodes; κ_C class | p. 45 |
| A.2 intro (unnumbered) | Stage 2 vigilance | ρ = 0 during Stage 2 and testing | ρ | p. 45 |
| A.2 step 3 (unnumbered) | Complement coding, Stage 2 | A_i = a_i, A_{i+M} = 1 − a_i (i = 1…M); \|A\| = M | a, A, M | p. 45 |
| A.2 step 4 (unnumbered) | Coding field input T_j, Stage 2 | T_j = [(2M − \|A\|) − (\|w_j\| − \|A∧w_j\|)] / (1 − γΦ_j) − α(M − \|w_j\|), j = 1…C | M (not M̄) | p. 45 |
| A.2 step 5 (unnumbered) | Candidate set, Stage 2 | Λ = {j : T_j > αM} | Λ | p. 45 |
| A.2 step 5 (unnumbered) | Point-box set | Λ′ = {j : w_j = A} | Λ′ nodes whose box equals the input | p. 45 |
| A.2 step 7 (unnumbered) | Distributed activation, point box | y_j = 1/\|Λ′\| for j ∈ Λ′; 0 otherwise | Λ′ | p. 46 |
| A.2 step 7 (unnumbered) | Distributed activation, no point box | y_j = [M − T_j]^{−p} / Σ_{λ∈Λ} [M − T_λ]^{−p} for j ∈ Λ; 0 otherwise | p CAM rule power | p. 46 |
| A.2 step 8 (unnumbered) | Stage 2 distributed instar learning | w_ij = w_ij^old − β̿[y_j − (1 − w_ij^old) − A_i]+ for i = 1…2M, j ∈ Λ | β̿ Stage 2 learning fraction | p. 46 |
| A.2 step 9 (unnumbered) | Undercommitment update, Stage 2 | Φ_j = (1/M) Σ_{i=1}^{M} [w_ij − (1 − w_{i+M,j})]+ for j ∈ Λ | Φ_j | p. 46 |
| A.3 step 2 (unnumbered) | Complement coding, testing | A_i = a_i, A_{i+M} = 1 − a_i (i = 1…M); \|A\| = M | a test input | p. 46 |
| A.3 step 4 (unnumbered) | Coding field input, testing | same form as the Stage 2 T_j | | p. 46 |
| A.3 step 5 (unnumbered) | Candidate set, testing | Λ = {j : T_j > αM} | | p. 46 |
| A.3 step 5 (unnumbered) | Point-box set, testing | Λ′ = {j : w_j = A} | | p. 47 |
| A.3 step 7 (unnumbered) | Distributed activation, testing, point box | y_j = 1/\|Λ′\| for j ∈ Λ′; 0 otherwise | | p. 47 |
| A.3 step 7 (unnumbered) | Distributed activation, testing, no point box | y_j = [M − T_j]^{−p} / Σ_{λ∈Λ} [M − T_λ]^{−p} for j ∈ Λ; 0 otherwise | | p. 47 |
| A.3 step 8 (unnumbered) | Mapping field | σ_k = Σ_{j∈Λ: κ_j = k} y_j | σ_k signal to output node k; κ_j class of node j | p. 47 |
| A.3 step 9 (unnumbered) | Prediction | K′ = argmax_k {σ_k}, ties broken randomly | K′ predicted class | p. 47 |

Equation rows: 29, one for each displayed equation or update rule on pages 44–47 (the table above lists each). The Stage 1 displayed relation for ρ (match tracking, step 7 of A.1.2) appears on p. 45. The "distance d(R_j, a)" used when a is in no box (A.2 step 7, p. 46) is stated in words; no formula is printed. Equations on pp. 33–43 and 48: none, other than the Table 5 entries and the symbol definitions of Table 4, which are not equations.

## Parameters

Table 5 (p. 43), each with its range, default, and Boston-benchmark value:

- α, signal rule parameter: range (0,1), default 0.01, Boston 0.01. Notes: α → 0+ maximizes code compression. Used in T_j (A.1.2, A.2, A.3) and Λ.
- β̄, Stage 1 learning fraction: range (0,1], default 1.0, Boston 1.0. β̄ = 1 implements fast learning. Used in A.1.2 step 7.
- β̿, Stage 2 learning fraction: range [0,1], default 0.01, Boston 0.01. Used in A.2 step 8.
- γ, signal rule undercommitment factor: range (0, 1 − α], default 1 − α, Boston 1 − α. Setting γ ≤ 1 − α ensures T_j ≤ M for the IG CAM Rule. Used in T_j.
- ε, match tracking parameter: range (−1,1), default −0.01, Boston −0.01. ε < 0 (MT−) codes inconsistent cases. Used in A.1.2 step 7.
- ρ̄, baseline vigilance: range [0,1], default 0.0, Boston 0.0. ρ̄ = 0 maximizes code compression. Used in A.1.2 step 2.
- p, CAM rule power (Stage 2 and testing): range (0,∞), default 2, Boston 2. The IG CAM Rule converges to winner-take-all as p → ∞. Used in A.2 step 7, A.3 step 7.
- Ē, Stage 1 training epochs: range ≥ 1, default 1, Boston 1. Ē = 1 simulates on-line learning. Used in A.1.2 step 1 (loop count).
- Ē̿, Stage 2 training epochs: range ≥ 1, default 1, Boston 2. Used in A.2 loop count.
- V, number of voting systems: range ≥ 1, default 5, Boston 5. Used in A.4.
- F, number of cross-validation strips: range ≥ 1, default 4, Boston 4. Used in A.5.
- P, maximum number of Stage 1 training points per class: range ≥ 1, default 250, Boston 250. Used in A.5.1.

Table 3 (p. 33), feature subsets and number of features M̄ specified in Stage 1 training, Boston benchmark: Full 38 (all features); Visible 26 (all except infrared and panchromatic bands); Raw 9 (unprocessed features); Blue 5 (features related to blue); Red-green 7 (features related to red or green); Raw blue 1 (blue); Raw red-green 2 (green, red). These are subset sizes, the M̄ value for each Stage 1 run.

Constants given in the text on these pages: 50 random training sets (Figure 15, p. 34); the stage 1 test accuracy of about 50% and Stage 2 of about 80–90% (p. 33); ρ = 0 during Stage 2 and testing (p. 45); the match-tracking sign convention ε < 0 (Table 5). Parameter total: 12 rows of Table 5 and 7 subset rows of Table 3, 19 in all.

## Figures and tables

- Table 3 (p. 33): Boston benchmark feature subsets for Stage 1 training. Specification of inputs, not data.
- Figure 15 (p. 34): data, not a schematic. Boston benchmark class-based accuracy after SS ARTMAP Stage 1 (dark bars) and Stage 2 (light bars), across 50 randomly chosen training sets, by Stage 1 feature subset. Values read from the bar chart, approximate: Full, Stage 1 ~98, Stage 2 ~98. Visible, ~98 and ~94. Raw, ~50 and ~86. Blue, ~52 and ~90. RG, ~53 and ~84. Raw B, ~49 and ~44. Raw RG, ~64 and ~56. Error bars are given for Stage 2 and some Stage 1 bars.
- Figure 16 (p. 40): schematic of the SS ARTMAP network. Feature vector (a_1…a_M) to input field F0 (A_i), F0 to coding field F2 (y_j) by w_ij, F2 to match field F1 (x_i) by w_ji with signal σ_i, reset node ρ with "y reset if ρ|A| − |x| > 0", and a mapping field F^ab with output z_k giving actual output class k = K.
- Table 4 (pp. 41–42): notation. Not data.
- Table 5 (p. 43): parameters. Not data.

## Simulations

Boston benchmark, feature-subset study (pp. 33–34). Protocol per the text and Figure 15: a Stage 1 run with one feature subset from Table 3, then Stage 2 self-supervised learning on the full feature set with all inputs, labeled and unlabeled. Results are over 50 randomly chosen training sets. Inputs: the Boston benchmark with 38 features. Reported: Stage 1 and Stage 2 class-based accuracy by subset (values in Figure 15 above). The text reports that Full and Visible subsets are near-perfect at Stage 1 and not improved by Stage 2 (Visible is slightly harmed), that Raw, Blue and RG subsets go from about 50% to about 80–90%, and that Raw B and Raw RG do not improve enough. No parameter changes beyond the subset choice are described on these pages. Stage 2 epochs for the Boston run are 2 (Table 5). The Blue subset is the one used in the authors' Figures 13 and 14, which are not on these pages.

No other simulation is described on pp. 33–48. The aging and concept-learning experiments in section 9 are cited from other work and are not run here.

## Claims, predictions, limits

- SS ARTMAP defines a new learning problem, distinct from semi-supervised and missing-feature learning (p. 35, section 10).
- The noise hypothesis (b) of Amis et al. (2009) fits the data better and is "consistent with the mechanisms" of SS ARTMAP, in which Stage 2 focuses long-term memory adaptation on features unspecified in Stage 1 (p. 35).
- Accuracy "may improve dramatically" compared with the initial trained system, without deterioration from unlabeled data (p. 36, section 11). This is stated as a general claim about the protocol. The conclusion frames the protocol for almost any supervised dataset and for new domains such as sensor augmentation, but the only results on pp. 33–36 are on the Boston benchmark.
- Limit stated: Stage 1 learning with too few features "did not provide a sufficient foundation" for Stage 2 to build on (p. 33, Raw blue and Raw red-green).
- The aging and concept-learning sections are presented as support for the hypothesis. The text does not give a test of the human or neural claims.
- Stage 2 with ρ = 0 has no top-down update (p. 45). This is a stated limit of the algorithm, not a result.

## Relations

- The Carpenter-family works in the references on pp. 37–39 are not cited on pp. 33–48: Carpenter et al. (1992, Fuzzy ARTMAP), Carpenter and Grossberg (1987, ART; 1990, ART 3), Carpenter (1997, dART), Carpenter (1994, dOutstar), Carpenter (2003, Default ARTMAP), Amis and Carpenter (2007, Default ARTMAP 2), Carpenter and Markuzon (1998, ARTMAP-IC). The pages of this segment do not attribute the Stage 2 instar rule or the CAM rule to any of them; that attribution, if made, is on earlier pages.
- Contrasted with semi-supervised learning (Chapelle, Schölkopf and Zien 2006; Zhu 2005), with missing-feature imputation (Little and Rubin 2002; Lim, Leong and Kuan 2005; Tresp, Neuneier and Ahmad 1995), and with structural missing-feature models (Chechik et al. 2008; Ishibuchi et al. 1993).
- Human and neural work cited to support the hypothesis: Healey, Campbell and Hasher (2008); Kim, Hasher and Zacks (2007); Li and DiCarlo (2008); Smith and Minda (2000); Amis, Carpenter, Ersoy and Grossberg (2009).
- Parsons and Carpenter (2003), in the bibliography, is not cited in the text of pp. 33–48.

## Forward and backward references

- M, M̄, A, a, T_j, Λ, Λ′, ρ, γ and α are defined in Table 4 (p. 41) and Table 5 (p. 43) on these pages; the definitions are used in A.1–A.5 (pp. 44–48).
- Fig. 16 (p. 40) and the notation (Table 4) are introduced at the head of Appendix A (p. 40).
- The Boston benchmark feature-subset results (Table 3, Figure 15) refer back to "Figures 13 and 14" for the Blue subset (p. 33). Those figures are on earlier pages and are not in this segment; full_text was not searched for them.
- The main-body definitions of the Boston benchmark, the Stage 1 and Stage 2 protocol, and the IG CAM Rule name are on earlier pages of the paper, not in this segment; the appendix uses them without definition on p. 44.
- Later parts of the paper are not in this segment: nothing on these pages points forward to a section beyond the appendix.

## Uncertain

- Equation numbers: none are printed. Rows above are labeled by the appendix step where each equation appears. The brief expects "numbered or displayed" equations; every displayed one is included.
- Overline on M in the Stage 2 threshold Λ = {j : T_j > αM} (p. 45) and in the testing copy (p. 46): at 200 dpi the bar could not be confirmed on the Stage 2 and testing copies. Resolved on the page images (pp. 44 to 47): there is no overline on M in any threshold (Stage 1 step 5 and the initial signal, Stage 2 step 5, testing step 5). The bar appears only on M̄ in Stage 1 and on the epoch counts Ē and Ē̿.
- Figure 15 values are read by eye from the bar chart and are approximate; error bar sizes are not read.
- The power-rule distributed activation written in A.2 step 7 and A.3 step 7 is transcribed as the image shows, with the bracket notation [·]^{−p}; the printed bracket is a rectified form in the table (Table 4 gives [·]+), the page image shows plain brackets with no + superscript, so the power rule is not rectified.
- The distance d(R_j, a) used when a lies in no point box (p. 46) is named but not defined on these pages.
- The name "IG CAM Rule" is printed in Table 5 notes; its expansion is not given on these pages.
- The bibliography (pp. 37–39) was viewed and confirmed as bibliography. Its URLs are not transcribed.

## Page log

page_view: PDF p. 33 — Text continuing the Boston results, Table 3 (feature subsets and M̄ values).
page_view: PDF p. 34 — Figure 15 bar chart, and section 9 opening (aging, inferotemporal cortex).
page_view: PDF p. 35 — Section 9 end (Smith and Minda; Amis et al.) and section 10 opening (semi-supervised learning).
page_view: PDF p. 36 — Section 10 end (missing features), section 11 Conclusion, Acknowledgements.
page_view: PDF p. 37 — References (bibliography, first part).
page_view: PDF p. 38 — References (bibliography, second part).
page_view: PDF p. 39 — References (bibliography, third part).
page_view: PDF p. 40 — Appendix A heading and Figure 16 network schematic.
page_view: PDF p. 41 — Table 4 notation (first part).
page_view: PDF p. 42 — Table 4 notation (continuation: Φ, κ, ρ, fuzzy operators, norm, rectification).
page_view: PDF p. 43 — Table 5 parameters.
page_view: PDF p. 44 — A.1 Stage 1: initialization, Stage 1 learning steps 1–7.
page_view: PDF p. 45 — A.1 Stage 1 steps 7–8 (top-down, match tracking, new node); A.2 Stage 2 steps 1–6.
page_view: PDF p. 46 — A.2 Stage 2 steps 7–10 (distributed activation, instar learning, undercommitment); A.3 Testing steps 1–5.
page_view: PDF p. 47 — A.3 Testing steps 5–9 (mapping field, prediction); A.4 Voting; A.5 start.
page_view: PDF p. 48 — A.5.2 Stage 2 training, A.5.3 Testing.

## Segment check

Counted: displayed equations and update rules on pp. 44 to 47 are the 29 rows above. Checked against the page images for pp. 34, 43, 44, 45, 46 and 47. Pp. 40 to 42 and 33, 35 to 39, 48 are checked against the text layer only; I rendered p. 40 and 41 but did not view them. Table 3 values come from the text layer. Nothing added from outside the document.

Added: none. All displayed equations on pp. 44 to 47 already had rows.

Corrected (old to new):
1. A.1.1 step 3, initial coding signal: T_j = αM̄ to T_j = αM (no bar on M; the step-3 complement code and E̅ loop keep their bars).
2. A.1.2 step 4, T_j, last term: α(M̄ − |w_j|) to α(M − |w_j|).
3. A.1.2 step 5, candidate set: Λ = {j : T_j > αM̄} to Λ = {j : T_j > αM}.
4. Architecture bullet, signal rule: α(M̄ or M − |w_j|) to α(M − |w_j|).
5. Φ_J update row, variable column: "M features in Stage 2" to "M".
6. Uncertain section: the overline question on Stage 2 and testing thresholds is resolved (no bar); the note's statement that Stage 1 uses αM̄ is withdrawn.
7. Uncertain section: the power-rule bracket is plain, not rectified.

Equation rows verified against the image (11): A.1.1 step 3; A.1.2 step 3 complement coding; A.1.2 step 4 T_j; A.1.2 step 5 Λ; A.1.2 step 7 top-down update with β̄ = 1, Φ_J update and match tracking; A.2 step 4 T_j; A.2 step 7 power rule; A.2 step 8 instar update; A.2 step 9 Φ update; A.3 step 8 σ_k; A.3 step 9 K'. All other rows match the image apart from the corrections above.

Parameters verified against the Table 5 image (p. 43): all twelve rows, including Boston value 2 for Ē̿. No change.

Figure 15 verified against the p. 34 image: seven subsets, Stage 1 and Stage 2 readings within about 2 points of the note's approximate values. No change. The text description of the Table 3 subsets (p. 33) and the aging and ITC summaries on p. 34 match the page.
