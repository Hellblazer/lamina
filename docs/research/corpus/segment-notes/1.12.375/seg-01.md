# Self-Supervised ARTMAP: segment 1 of 3 (PDF pp. 1-16)

## Scope

PDF pages 1-16 of 48 (CAS/CNS TR-2009-006, Amis and Carpenter, May 2009, "Neural Networks, in press"). The pages hold the title page (p. 1), abstract and keywords (p. 2), the introduction and a medical-diagnosis illustration (pp. 2-5), the ART and ARTMAP background with the complement-coding, search, choice and geometry material (pp. 5-13), and the start of the SS ARTMAP geometry and undercommitted-node definitions (pp. 12-16). Bibliography: none in this segment; the references begin on PDF p. 37 and are not in pages 1-16.

The part argues for a new learning paradigm, self-supervised learning, in which a network learns from labelled inputs that have only some features (Stage 1) and then from fully featured unlabelled inputs (Stage 2). The network is SS ARTMAP, built on distributed ARTMAP. Pages 1-5 motivate the paradigm and give a worked example. Pages 5-13 set out the ART/ARTMAP machinery the network reuses: complement coding, match tracking, committed and uncommitted nodes, and category-box geometry. Pages 12-16 begin the SS ARTMAP-specific part: the instar and outstar laws in geometric form, and the new "undercommitted" node state for features unspecified in Stage 1.

## Section headings as printed

- Abstract, Keywords (p. 2)
- 1. Supervised, unsupervised, semi-supervised, and self-supervised learning (p. 2)
- 2. A computational example of self-supervised learning (p. 4)
- 3. ART and ARTMAP (p. 4)
- 3.1. Complement coding: Learning both absent and present features (p. 6)
- 3.2. ARTMAP search and match tracking (p. 7)
- 3.3. Committed nodes and uncommitted nodes (p. 9)
- 3.4. ART geometry (p. 11)
- 4. Self-supervised ARTMAP: Geometry (p. 12)
- 4.1. Undercommitted nodes and features (p. 14)

## Content by section

**Abstract and 1 (pp. 2-4).** The abstract names three knowledge sources: a teacher (labelled patterns with some features), the environment (unlabelled patterns with more features), and the network's own activation (self-labelled patterns). It claims SS ARTMAP learns novel features from unlabelled patterns without destroying what labelled patterns taught, that its category selection bases predictions on known features, and that it improves test accuracy on low-dimensional and high-dimensional benchmarks. Section 1 defines the paradigm against supervised, unsupervised and semi-supervised learning. Table 1 (p. 3) sets the four paradigms side by side. Stage 1 has some input features and all output labels; Stage 2 has all input features and no labels. The section cites Krashen (2004, p. 6) for the autonomous-learner idea and Chapelle, Schölkopf and Zien (2006) for semi-supervised systems, both as printed.

**2 (p. 4).** Worked example of a medical diagnosis problem: classes normal, hypothermic and septic, with input features temperature and shock. Stage 1 uses temperature only. Classes overlap on temperature, so optimal test accuracy is 65%. Stage 2 adds shock on unlabelled inputs. After 5,000 Stage 2 samples the test set reaches 100%. Figure 1 (p. 5) shows the data and the test maps; see the Simulations section below.

**3 (pp. 4-5).** Background on ART and ARTMAP. Named variants: fuzzy ARTMAP (Carpenter, Grossberg, Markuzon, Reynolds and Rosen, 1992), ARTMAP-IC (Carpenter and Markuzon, 1998), Gaussian ARTMAP (Williamson, 1998). Winner-take-all coding in early ARTMAP is contrasted with distributed coding.

**3.1 (pp. 6-7).** Complement coding (Carpenter, Grossberg and Rosen, 1991). Each feature a_i in [0,1] is paired with 1 - a_i, so the system input A is 2M-dimensional (Figure 2, p. 7).

**3.2 (pp. 7-9).** Search and match tracking. Vigilance rho has a baseline value that is zero by default and rises only after a predictive error. Match tracking is credited to Carpenter, Grossberg and Reynolds (1991). Figure 3 (p. 8) shows a fuzzy ART search cycle with distributed ART configuration (Carpenter, 1997). The page 8 text gives the orienting-system arithmetic: total excitatory input rho|A| = rho M, total inhibitory input -|x|, reset when the difference is positive. Page 9 states the Next Input Test and says that match tracking alone guarantees it only for winner-take-all networks. Amis and Carpenter (2007) add a training step to default ARTMAP that gives the guarantee for distributed prediction. ART 3 (Carpenter and Grossberg, 1990) is credited with the medium-term memory that biases search.

**3.3 (pp. 9-10).** Committed and uncommitted nodes. A node becomes committed on first activation under fast learning, and its weight converges to A. Uncommitted nodes keep initial weights w_ij = 1 and compete (Figure 4, p. 10).

**3.4 (pp. 11-12).** ART geometry. Category boxes R_J have ON corner u_J and OFF corner v_J (Figure 5, p. 11). Page 11 shows the uncommitted-node no-reset argument: with weights at 1, rho|A| - |x| = (rho - 1)|A| <= 0 when rho <= 1. Page 12 gives the choice function (eq. 1, with its geometric form eq. 2), the box size |R_j| = M - |w_j|, the enlarged-box size, the city-block distance, the reset criterion, and fast learning R_J new = R_J old enlarged to include a.

**4 (pp. 12-14).** SS ARTMAP geometry. Winner-take-all instar learning on bottom-up weights (eq. 3) and outstar learning on top-down weights with fast learning (w_ji = w_ij). Rectified forms give the u_iJ decrease and the v_iJ increase (Figures 6a and 6b, p. 13). Under fast learning both corners go to a and the node is committed. Page 14 says an uncommitted node has an inverted box with |R_J| = -M (Figure 7, p. 14).

**4.1 (pp. 14-16).** Undercommitted nodes and features. Stage 1 specifies features i = 1 to M-bar and leaves i = M-bar+1 to M unspecified. Those features are called uncommitted during Stage 1. At the start of Stage 2, u_iJ = 1 and v_iJ = 0 for them, so the box is inverted there. Undercommitment is defined as Phi_iJ = [u_iJ - v_iJ]+ and averaged over features to give Phi_J (p. 15). Figure 8 (p. 16) shows three rows of Stage 2 cases over before-slow-learning, after-slow-learning and after-fast-learning columns, with M = 2 and M-bar = 1 in row (a). The page 16 caption says slow learning contracts R_J. Page 16 carries no body text beyond the caption. The caption's last sentence is cut off at the page break and continues on p. 17, outside this segment.

## Architecture and mechanisms

- Complement-coded input A = (a | a^c) of dimension 2M, p. 6-7.
- Winner-take-all category layer F2 with a choice function T_j, p. 10 and 12.
- F0 to F2 bottom-up adaptive weights w_ij (instar), decreasing for active node J, p. 12.
- F2 to F0 top-down weights w_ji (outstar), fast learning, p. 13.
- Match field F1 with x = A ∧ w_J, orienting subsystem with vigilance rho, reset r, p. 8.
- Medium-term memory in F0 to F2 for search (ART 3), p. 9.
- Uncommitted nodes that are linked to every output class, p. 10.
- Two-stage learning: Stage 1 with fast learning and winner-take-all coding; Stage 2 with distributed coding and slow learning (stated p. 6; the abstract gives the slow distributed Stage 2 learning).
- Undercommitted feature state between uncommitted and committed (p. 14-15), a new SS ARTMAP node state.

## Equations

The table covers every numbered equation and every displayed equation with a defined role on pp. 6-16. Items marked "p. 10" or "p. 14" are figure insets or display lines. Eq. (4) and later are not in this segment; the text on p. 15 refers to Table 2 without printing it here. No equation (4) appears on pp. 1-16.

| Label as printed | What it defines | Equation transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| (unnumbered, complement coding) | System input from feature vector | A = (a \| a^c), A_i = a_i for i = 1..M, A_{i+M} = 1 - a_i | a: M-dim features in [0,1]; A: 2M-dim input | 6 |
| (unnumbered, Fig. 2) | Complement-coded vector | A = (A_1 ... A_M \| A_{1+M} ... A_{2M}) = (a \| a^c) | A, a, a^c | 7 |
| (unnumbered, search) | Total excitatory input to orienting system | rho\|A\| = rho sum_{i=1}^{2M} A_i = rho M | rho vigilance, A input | 8 |
| (unnumbered, search) | Total inhibitory input from match | -\|x\| = -sum_{i=1}^{2M} x_i | x = A ∧ w_J | 8 |
| (unnumbered, reset test) | Reset condition, search | rho\|A\| - \|x\| <= 0 (resonance), > 0 (reset r = 1) | rho, x, A | 8 |
| (unnumbered, match) | Matched pattern | x = A ∧ w_J | ∧ component-wise minimum | 8 |
| (1) | Fuzzy ART choice-by-difference signal | T_j = \|A ∧ w_j\| + (1 - alpha)(M - \|w_j\|) | T_j choice signal, alpha small, M dim, w_j weight | 12 |
| (unnumbered, geometry) | Box size | \|R_j\| = sum_i (v_ij - u_ij) = M - \|w_j\| | R_j box, u, v corners | 12 |
| (unnumbered, geometry) | Enlarged box size | \|R_j ⊕ a\| = M - \|A ∧ w_j\| | ⊕ smallest enclosing box | 12 |
| (unnumbered, geometry) | City-block distance from box to input | d(R_j, a) = \|R_j ⊕ a\| - \|R_j\| = \|w_j\| - \|A ∧ w_j\| | d L1 distance | 12 |
| (2) | Geometric choice function | T_j = M - d(R_j, a) - alpha \|R_j\| | geometric form of (1), with d(R_j, a) as in the row above | 12 |
| (unnumbered, reset) | Reset criterion | rho\|A\| - \|A ∧ w_J\| = rho M - \|A ∧ w_J\| > 0; equivalently \|R_J ⊕ a\| > M(1 - rho) | J winning node | 12 |
| (unnumbered, vigilance bound) | Box size bound | \|R_J\| <= M(1 - rho) <= M(1 - rho-bar) | rho-bar baseline vigilance | 12 |
| (unnumbered, fast learning) | Box after fast learning | R_J^new = R_J^old ⊕ a | | 12 |
| (unnumbered, uncommitted) | No reset for uncommitted node | rho\|A\| - \|x\| = (rho - 1)\|A\| <= 0 when rho <= 1 | x = A | 11 |
| (3) | Instar learning on bottom-up weights, winner-take-all | d/dt w_iJ = y_J(x_i - w_iJ) = (A_i ∧ w_iJ - w_iJ) = -[w_iJ - A_i]^+ | y_J = 1 for active node; [p]^+ = max(p,0) | 12 |
| (unnumbered, outstar) | Top-down weights, fast learning | w_ji = w_ij | | 13 |
| (unnumbered, u corner) | Decrease of ON-channel corner | d/dt u_iJ = -[u_iJ - a_i]^+ | u_iJ ON corner | 13 |
| (unnumbered, v corner) | Increase of OFF-channel corner | d/dt v_iJ = [a_i - v_iJ]^+ | v_iJ OFF corner (v^c = 1 - v) | 13 |
| (unnumbered, Fig. 4 inset) | Choice signal for uncommitted node | T_j = alpha M | alpha small, M dim | 10 |
| (unnumbered, uncommitted box) | Box of uncommitted node | R_J = sum_i (v_iJ - u_iJ) = M - \|w_J\| = -M | w_iJ = 1, v = 0, u = 1 | 14 |
| (unnumbered, A size) | Stage 1 input size with unspecified features | \|A\| = M-bar + 2(M - M-bar) = 2M - M-bar | M-bar specified features | 15 |
| (unnumbered, Stage 2 init) | Unspecified features at Stage 2 start | A_i = A_{i+M} = 1 for i = M-bar+1..M; u_iJ = 1, v_iJ = 0 | | 15 |
| (unnumbered, undercommitment) | Feature undercommitment | Phi_iJ = [u_iJ - v_iJ]^+ | | 15 |
| (unnumbered, node undercommitment) | Average undercommitment of node | Phi_J = (1/M) sum_{i=1}^{M} Phi_iJ | | 15 |
| (unnumbered, uncommitted-node check) | Fig. 7 inverted box | Inverted when u_iJ > v_iJ for at least one feature i (text, p. 14) | | 14 |

Rows for Fig. 6 and Fig. 5 geometric figures contain no additional equations beyond those listed.

## Parameters

| Symbol | Value | Units | Page | Where used |
|---|---|---|---|---|
| M | feature count; 2M = system input dimension | dimensionless | 6-7 | complement coding, box size |
| M-bar | number of features specified in Stage 1 (Figure 8 uses M = 2, M-bar = 1) | dimensionless | 14-16 | Stage 1 / Stage 2 split |
| rho | vigilance; rises after predictive error | 0 to 1 (constraint rho <= 1 for uncommitted nodes) | 7, 11 | reset test |
| rho-bar | baseline vigilance | 0 (default) | 7 | start of search; bound on box size |
| alpha | choice parameter | "small", no value | 10, 12 | choice function T_j |
| w_ij (initial) | initial weights of uncommitted nodes | 1 (plus small tie-breaking variations, unquantified) | 10-11, 12 | uncommitted nodes |
| Stage 1 training | 50 points (Figure 1a); optimal test accuracy reached after 28 points | count | 5 | Figure 1 simulation |
| Stage 2 samples | 350 points (78%) and 5,000 points (100%) | count | 5 | Figure 1c |
| Stage 1 optimal accuracy | 65% | percent | 4-5 | Figure 1 |

## Figures and tables

- Table 1 (p. 3): Learning paradigms (supervised, semi-supervised, self-supervised, unsupervised) by training features, output labels and test set. Schematic.
- Figure 1 (p. 5): Simplified medical diagnosis example. (a) Stage 1 temperature histogram with three classes. (b) Stage 2 scatter on temperature and shock. (c) Test maps after Stage 1 (65%), during Stage 2 at 350 points (78%), after 5,000 Stage 2 points (100%). Data and simulation.
- Figure 2 (p. 7): Complement coding transform from feature vector to 2M-dim input. Schematic.
- Figure 3 (p. 8): Fuzzy ART search cycle, four panels (a) to (d). Schematic.
- Figure 4 (p. 10): ART choice function over committed and uncommitted F2 nodes. Schematic.
- Figure 5 (p. 11): ART geometry, three panels: category box, box enlargement, box expansion on learning. Schematic.
- Figure 6 (p. 13): Geometry of ART learning; (a) u corner moves toward a, (b) v corner moves toward a. Schematic.
- Figure 7 (p. 14): Uncommitted and undercommitted category boxes. Schematic.
- Figure 8 (p. 16): Stage 2 learning on undercommitted nodes across three columns and three rows (M = 2, M-bar = 1 in row a). Schematic.

## Simulations

Figure 1c (pp. 4-5), the medical diagnosis problem. Protocol: incremental online learning, one case at a time; Stage 1 labels paired with temperature only, Stage 2 unlabelled inputs with temperature and shock. Inputs: a Stage 1 training set of 50 points; Stage 2 samples. Reported results: 65% at Stage 1 optimum after 28 points; 78% after 350 Stage 2 points; 100% after 5,000 Stage 2 points. The text gives no run count, seed or variance. Figure 1 is described as "a typical" trial.

## Claims, predictions, limits

Stated by the authors on these pages:
- The paradigm lets a network learn novel features without degrading Stage 1 knowledge (abstract, p. 2; p. 4).
- A supervised system does not adapt to new information, and an unsupervised-while-testing system risks degrading supervised knowledge (p. 3).
- Match tracking alone guarantees the Next Input Test only for winner-take-all networks, not for distributed prediction (p. 9).
- Uncommitted nodes do not reset when rho <= 1 (p. 11).
- Stage 2 slow learning and distributed coding keep incorrect hypotheses from abruptly overriding Stage 1 learning (p. 6).

No quantitative claim beyond the Figure 1 numbers appears in these pages.

## Relations

- Builds on: fuzzy ARTMAP (Carpenter, Grossberg, Markuzon, Reynolds and Rosen, 1992); ARTMAP-IC (Carpenter and Markuzon, 1998); Gaussian ARTMAP (Williamson, 1998); distributed ARTMAP (Carpenter, 1997; Carpenter, Milenova and Noeske, 1998); ART-EMAP (Carpenter and Ross, 1995); default ARTMAP (Carpenter, 2003; Amis and Carpenter, 2007); ART 1 (Carpenter and Grossberg, 1987); ART 3 (Carpenter and Grossberg, 1990); fuzzy ART (Carpenter, Grossberg and Rosen, 1991); match tracking (Carpenter, Grossberg and Reynolds, 1991); choice function (Carpenter and Gjaja, 1994); complement coding (Carpenter, Grossberg and Rosen, 1991); instar (Grossberg, 1976); outstar (Grossberg, 1968).
- Contrasts with: supervised ARTMAP (p. 4), unsupervised ART (p. 6), semi-supervised learning (Chapelle, Schölkopf and Zien, 2006; p. 2).

## Forward and backward references

- Table 2 (p. 15, "summarizes the definitions of feature commitment levels") is not printed on pp. 1-16. The text is in `full_text` at line 324, outside this segment.
- Page 15 introduces the undercommitment definition with "defined as" and prints no equation number; no equation (4) is cited on pp. 1-16. Equations (5), (6), (7), (8) are cited from later pages and are not in this segment. `full_text` shows equation (7) as the ARTMAP choice function and equation (8) as the Stage 2 SS ARTMAP choice function (near line 402-466 in `full_text`).
- Figure 9 is not in pp. 1-16; `full_text` around lines 406-466 carries it with equations (7) and (8).
- Figure 10 (cited in `full_text` at line 525) is later.
- Later parts are said to depend on this segment's geometry (boxes, undercommitment Phi_J, and the Stage 2 signal function).

## Uncertain

- Equation numbering: the page-15 undercommitment definition is printed without a number, and the page does not cite an equation (4). I transcribe it unnumbered.
- Choice parameter alpha is "small" with no value on these pages.
- The small tie-breaking variations in uncommitted weights are called "small" with no magnitude.
- Figure 8 caption is cut at the page break (last word "R_J") and continues on p. 17, outside this segment.
- Figure 4 and Figure 5 insets are described by their captions; I did not transcribe their per-panel formulas beyond the printed inset text.

## Page log

page_view: PDF p. 1 — title page: "Self-Supervised ARTMAP", authors, technical report number, acknowledgements
page_view: PDF p. 2 — abstract, keywords, section 1 opening on supervised and self-supervised paradigms
page_view: PDF p. 3 — Table 1 learning paradigms; Krashen quote; section 1 end
page_view: PDF p. 4 — section 2 medical example; section 3 ART and ARTMAP opening
page_view: PDF p. 5 — Figure 1 (a) Stage 1, (b) Stage 2, (c) testing maps, with the 65%, 78%, 100% results
page_view: PDF p. 6 — section 3 intro; 3.1 complement coding text
page_view: PDF p. 7 — Figure 2 complement coding diagram; 3.2 search and match tracking opening
page_view: PDF p. 8 — Figure 3 fuzzy ART search cycle, four panels, with orienting-system text
page_view: PDF p. 9 — match tracking, Next Input Test; 3.3 committed and uncommitted nodes opening
page_view: PDF p. 10 — Figure 4 choice function, committed and uncommitted F2 nodes
page_view: PDF p. 11 — uncommitted no-reset argument; 3.4 ART geometry; Figure 5 three panels
page_view: PDF p. 12 — equations (1), (2), (3); section 4 opening
page_view: PDF p. 13 — outstar; u and v corner equations; Figure 6 (a) and (b)
page_view: PDF p. 14 — inverted box for uncommitted nodes; Figure 7; section 4.1 opening
page_view: PDF p. 15 — section 4.1 text, Stage 2 initial values, Phi definitions; no figure
page_view: PDF p. 16 — Figure 8 (three rows by three columns), caption only

## Segment check

Counted on page images for pp. 5, 8, 10, 12, 13, 14, 15 and 16 (rendered at 200 dpi). Pp. 1-4, 6, 7, 9 and 11 were not rendered; their equations and headings were checked against the text layer only.
- Displayed or numbered equations on pp. 6-16: complement coding (unnumbered), eqs (1), (2), (3), the u and v corner equations (p. 13), the inverted-box formula (p. 14), the |A| size, Stage 2 init and Phi_iJ, Phi_J (p. 15). All have rows. No row added.
- Parameter tables and figures: Table 1 (p. 3) and Figures 1-8 all have rows. Figure 8 (p. 16) has a caption only, as the note says.
- Printed headings: the eleven headings in the note match the text layer. Page numbers were confirmed on the rendered pages only.
- Added: nothing from outside the segment.

Checked against the image, 15 or more items: eq (1), eq (2), eq (3), u corner, v corner, |R_j|, |R_j ⊕ a|, Phi_iJ, Phi_J, |A| at Stage 1 (equation rows); T_j = alpha M and w_ij = 1 for uncommitted nodes (p. 10); Figure 1 (a)-(c) with 65% after Stage 1, 78% at 350 points, 100% at 5,000 points (p. 5); the 50 and 28 point Stage 1 figures (p. 5 caption); M = 2, M-bar = 1 in Figure 8 row (a) (p. 16 caption); Figure 3 four panels (p. 8); Figure 6 (a) and (b) (p. 13); Figure 7 (a) and (b) (p. 14).

Corrected (old to new):
- Forward references: "Equation (4) is cited on p. 15 as the undercommitment defining equation" to "Page 15 introduces the undercommitment definition with 'defined as' and prints no equation number; no equation (4) is cited on pp. 1-16."
- Uncertain: "the text cites equation (4) for it" to "the page does not cite an equation (4)."
- Eq (2) row, variable column: "as (1)" to "geometric form of (1), with d(R_j, a) as in the row above."

References begin on PDF p. 37 (checked with pdftotext). Not checked: Figure 2 (p. 7) and Figure 1's Stage 1 histogram details. The forward-reference items that point to later pages and to full_text were not checked against this segment.
