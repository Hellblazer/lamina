# Lifelong Machine Learning With Adaptive Resonance Theory: segment 8 of 10 (PDF pp. 127-144)

## Scope

PDF pages 127 to 144 (printed pages 112 to 129). The pages carry the end of the related-work section, the DeepART method (Section 3), the experimental setup (Section 4), and the start of the results (Section 5). The article here is the DeepART paper. The method replaces FuzzyART's recursive vigilance search with a fixed-architecture winner-take-all rule applied layer by layer to a deep network, and puts a FuzzyARTMAP head on top for label mapping. The experiments compare FuzzyARTMAP with MLP and CNN DeepART on four image datasets, under single-task and multi-task condensed lifelong schedules.

No bibliography page falls in this segment.

Section headings as printed:
- Page 127 (112): unheaded text, end of the related-work discussion (ART and FuzzyART background, Vision 1997, Brown et al. 2022, Grossberg and Huang 2009).
- 3. Method (p. 128, printed 113), with Figure 1 on that page.
- 3.1. Preliminaries on local learning rules (p. 128).
- 3.2. DeepART learning rule (p. 131, printed 116).
- 3.2.1. Convolutions and batches (p. 133).
- 3.2.2. Supervised modification (p. 133).
- 3.3. Stability (p. 134).
- Algorithm 5, DeepART (p. 135).
- 3.4. Vigilance criterion (p. 137).
- 3.5. Related methods (p. 137).
- 4. Experimental setup (p. 138).
- 4.1. Models (p. 138).
- 4.2. Learning scenarios (p. 140).
- 4.3. Learning constraints (p. 141).
- 4.4. Datasets (p. 141).
- 4.5. Reproducibility (p. 142).
- 5. Results (p. 143).
- 5.1. Terminal testing accuracy (p. 143).

## Content by section

Related work tail (p. 127). FuzzyART is described as a real-valued ART1 variant with linear normalization and complement coding. Fuzzy ARTMAP is the supervised form, here the Kasuba (1993) integer-label variant. The page cites Vision (1997) for FuzzyART against deep networks on sparse high-dimensional data, and Brown et al. (2022) and Grossberg and Huang (2009) for biologically plausible plus deep-extracted filters feeding an ART top layer.

3 Method (p. 128). Says the article proposes DeepART, with three parts: an unsupervised local weight update, the architectural change that update needs, and a FuzzyART-based head (FuzzyARTMAP) for feature-category and category-label mapping.

3.1 Preliminaries (pp. 128-131). Derives the Hebbian rule with decay from the perceptron (Eqs. 2-5), states that the instar form (Eq. 5) matches Grossberg (1976) instar and the SOM rule with identity neighbourhood, then sets up FuzzyART: complement coding (Eq. 6), choice function (Eq. 7), match (Eq. 8), and fast-learning update (Eq. 9). New nodes are either set to the input or set to the uncommitted vector of ones (p. 131).

3.2 DeepART learning rule (pp. 131-133). Each layer computes a simplified FuzzyART match (Eqs. 10-12). The author argues that dropping the normalizing term and the vigilance search gives a single fuzzy intersection per layer and a winner-take-all step, with sigmoid transfer (Eq. 13) chosen for its (0,1) bounds. Learning rate per layer is scaled by sqrt(n_i) (Eq. 14).

3.2.1 (p. 133). Convolutional version (Eq. 15) uses a fuzzy convolution in place of the inner product. Complement coding runs along the channel dimension, so kernels have channel dimension 2c. Learning is per convolution window, and there is no batching: each sample updates the model at once.

3.2.2 (p. 133). Supervised modification: a leader-neuron indicator (Eq. 16) from Amato et al. (2019). The Widrow-Hoff rule (Eq. 17) is noted as an option, with the stated limits (separable inputs only; no protection against forgetting). The article uses SFAM (FuzzyARTMAP with integer labels) at the top.

3.3 Stability (pp. 134-136). Cites Carpenter and Grossberg (1987) and the Cohen-Grossberg theorem (1983). Eq. 18 is the shunting competitive system. The text lists global pattern formation, absolute stability and global Lyapunov stability as inherited properties. The argument is by inheritance from ART dynamics; no proof for DeepART appears here.

Algorithm 5 (p. 135). Ten-line procedure: per sample, per layer, compute the match, take the argmax winner, apply the scaled update, then propagate phi(LN(M_i)). The head is trained last on the final layer output.

3.4 Vigilance criterion (p. 137). States that the vigilance test is dropped, with three claimed benefits: constant-time inference, a single parallel intersection per layer, and the constant 1-norm of complement-coded inputs (2m). The text names the cost: no guarantee that every sample gets a node meeting vigilance.

3.5 Related methods (pp. 137-138). Places DeepART among deep competitive networks with WTA Hebbian updates. Compares with Distributed ART (Carpenter 1997), SoftHebb (Journe et al. 2023) and UFLA (Lam et al. 2015). The difference claimed for UFLA is offline training of one FuzzyART module, against DeepART's online use of arbitrary depth.

4 Experimental setup (p. 138). Each dataset and scenario gets three models: a FuzzyARTMAP baseline on the raw input, an MLP DeepART, and a CNN DeepART. Shallow networks are chosen, citing Amato et al. (2019), Halvagal and Zenke (2023) and Miconi (2021) for Hebbian degradation in deeper nets.

4.1 Models (p. 138). Table 3 (MLP, p. 139) and Table 4 (CNN, p. 139) list the architectures. Table 5 (p. 140) gives hyperparameters.

4.2 Learning scenarios (p. 140). Single-task (one training block, all classes present) and incremental multi-task condensed lifelong learning (alternating blocks, one task at a time).

4.3 Learning constraints (p. 141). FuzzyARTMAP trains for one epoch with batch size 1, no replay, no storage of samples or weights. Condensed scenarios use individual class labels as targets, not task labels. Classification accuracy is binary per correct class. Activation and match signals are used only for the L2 metrics referred to as Section 5.3, which is not in this segment.

4.4 Datasets (p. 141-142). Table 6 (p. 142): MNIST, Fashion MNIST, CIFAR-10 and USPS, split into 5 tasks of 2 classes. Random class permutations are used for task-incremental runs. USPS is bilinearly upsampled from 16x16 to 32x32 for CNN runs only.

4.5 Reproducibility (p. 142). Code and experiments in a Zenodo archive (Petrenko 2024). Implemented in AdaptiveResonance.jl (Petrenko and Wunsch 2022), with L2 metrics from l2logger and l2metrics (Nguyen 2022a,b), CUDA via Julia (Besard et al.) and Flux.jl (Innes et al.). Compute from the Missouri S&T Mill cluster.

5 Results, 5.1 Terminal testing accuracy (pp. 143-144). Tables 7 and 8 report final accuracy and final head category counts. The text says DeepART beats FuzzyARTMAP "in each benchmark and learning scenario on average", and that the category counts are far lower for DeepART where it wins. The sentence is cut at the page end and continues on p. 144.

## Architecture and mechanisms

- Complement coding CC (Eq. 6), p. 129-130. Doubles the input dimension to 2m.
- FuzzyART choice T_j (Eq. 7), match M_J (Eq. 8), fast update (Eq. 9), p. 130.
- DeepART layer map x_{i+1} = CC(phi(LN(M(W_i, x_i)))) (Eq. 10), p. 131. The simplified match is a sum of fuzzy intersections (Eqs. 11-12).
- Sigmoid transfer phi (Eq. 13), p. 132. LayerNorm before complement coding.
- Per-layer learning rate beta_d scaled by sqrt(n_i) (Eq. 14), p. 132.
- Fuzzy convolution for CNN layers (Eq. 15), p. 133.
- Leader-neuron supervised indicator (Eq. 16) and Widrow-Hoff rule (Eq. 17), p. 134.
- Head: FuzzyARTMAP (SFAM variant) with vigilance rho, learning rate beta_h, choice alpha, and match-tracking epsilon (Algorithm 5 hyperparameters, p. 135).
- Competitive WTA: winner J = argmax(T), p. 128 (Figure 1) and p. 135 (Algorithm 5).

## Equations

Equation rows for every numbered equation on these pages. Transcriptions read from the page images at 200 dpi.

| Label as printed | What it defines | Equation as printed | Variables | PDF page |
|---|---|---|---|---|
| (1) | Generic weight update | w <- w + Delta w | w weight; Delta w update | 128 |
| (2) | Hebbian increment, McCulloch-Pitts | Delta w = eta y x | eta learning rate; y output; x input | 129 |
| (3) | Matrix Hebbian update | Delta W = eta y x^T | W weight matrix; y, x vectors | 129 |
| (4) | Hebbian with decay gamma | Delta w = eta y x - gamma | gamma decay term | 129 |
| (5) | Decay set to gamma = eta y w (instar form) | Delta w = eta y (x - w) | instar / SOM rule | 129 |
| (6) | Complement coding | CC(x) = [x, 1-x] (1 is the all-ones vector) | x in [0,1]^m, x, w in R^2m | 130 |
| (7) | FuzzyART choice | T_j = ||x ^ w_j||_1 / (alpha + ||w_j||_1) | alpha > 0 choice; ^ fuzzy AND | 130 |
| (8) | FuzzyART match | M_J = ||y^(F1)||_1 / ||x||_1 = ||x ^ w_J||_1 / ||x||_1 | rho vigilance test M_J >= rho | 130 |
| (9) | Fast-learning update of winner | w_J <- beta (x ^ w_J) + (1 - beta) w_J | beta in (0,1] | 130 |
| (10) | DeepART layer map | x_{i+1} = CC(y_i) = CC(phi(LN(M(W_i, x_i)))) | phi nonlinearity; LN LayerNorm | 131 |
| (11) | Simplified match, layer i | M(W_i, x_i) = ||x_i ^ W_i||_1 | W_i weight matrix of layer i | 131 |
| (12) | Per-neuron match | = ||x_i ^ w_{i,j}||_1, j = 1..n | n neurons in layer | 131 |
| (13) | Sigmoid transfer | phi(z) = 1 / (1 + e^(-z)) | z pre-activation | 132 |
| (14) | Layer-scaled backbone rate | beta_{d_i} <- beta_d sqrt(n_i) | n_i neurons in layer i | 132 |
| (15) | Convolutional DeepART layer | x_{i+1} = CC(phi(LN(M(W_i nabla x_i)))) | nabla fuzzy convolution | 133 |
| (16) | Leader-neuron supervised indicator | 1_omega(j) = 1 if y_{L,j} = omega; 0 if y_{L,j} != omega | L final layer; omega label; Omega label set, |Omega| >= K_L | 134 |
| (17) | Widrow-Hoff supervised rule | Delta w = eta (t - y) x | t target; eta rate | 134 |
| (18) | Shunting competitive system (Cohen-Grossberg form) | x_i dot = a_i(x_i) [ b_i(x_i) - sum_{k=1..n} c_ik d_k(x_k) ] | a_i, b_i, d_k functions; c_ik symmetric coefficients | 136 |

Algorithm 5 (p. 135) is a procedure, not a numbered equation; its lines 5, 8 and 9 restate Eqs. 11, 9 and 10 with the layer index and beta_{d_i}.

Notes on the transcriptions. Eq. (9) has a plus sign between the two terms. Algorithm 5 line 8 and Figure 1 (p. 128) have a minus sign, w_{i,J} <- beta_{d_i}(x ^ w_{i,J}) - (1 - beta_{d_i}) w_{i,J}. Eq. (10) applies CC to y_i. Algorithm 5 line 9 sets x_{i+1} <- phi(LN(M_i)) with no CC. Eq. (18) writes the coefficient as c_ik while the text below it says ||c_ij||. Eq. (14) multiplies beta_d by sqrt(n_i); the text says the scaling mitigates excessive learning in lower layers, and the page does not explain why a larger layer should get a larger rate.

## Parameters

Constants given values on these pages:

| Symbol | Value | Units | Page | Used in |
|---|---|---|---|---|
| rho | 0.6 | none | 140 (Table 5) | FuzzyARTMAP head vigilance (Alg. 5 line 2) |
| beta_s (text: beta_h) | 0.1 | none | 140 (Table 5) | FuzzyARTMAP head learning rate |
| beta_d | 0.001 | none | 140 (Table 5) | Backbone learning rate, scaled by sqrt(n_i) (Eq. 14) |
| alpha | 1 x 10^-7 | none | 140 (Table 5) | FuzzyARTMAP choice parameter (Eq. 7) |
| FuzzyARTMAP dimension | m | input dimension | 140 (Table 5) | Head input dimension, equal to the dataset input dimension |
| MLP dense widths | 512, 256, 784 | units | 139 (Table 3) | MLP DeepART layers |
| MLP input | \|x_0\| (input size, not given numerically) | units | 139 (Table 3) | First CC layer |
| CNN conv 1 | 3x3x2x8 kernel; 2x2 max-pool | | 139 (Table 4) | CNN DeepART first block |
| CNN conv 2 | 5x5x2x16 kernel; 4x4 max-pool | | 139 (Table 4) | CNN DeepART second block |
| CNN dense width | 784 | units | 139 (Table 4) | CNN DeepART output layer |
| sigmoid bounds | (0,1) | | 132 | Eq. 13 |
| USPS upsample | 16x16 to 32x32 | pixels | 142 (Table 6 text) | CNN runs on USPS |

Epsilon (match tracking, Alg. 5) and the learning rate eta have no values on these pages. Table 5 lists beta_s, where the text and Algorithm 5 use beta_h; I took them to be the same parameter.

Table 6 dataset sizes are in the Figures and tables section, not here.

## Figures and tables

- Figure 1, p. 128: schematic of one DeepART layer (CC, fuzzy match, LayerNorm, phi, WTA). Schematic.
- Table 3, p. 139: MLP architecture. Schematic.
- Table 4, p. 139: CNN architecture. Schematic.
- Table 5, p. 140: hyperparameter values. Parameter table, transcribed above.
- Table 6, p. 142: datasets with feature dimension, train, test and total counts, classes, task split. Data. MNIST 60,000 / 10,000; Fashion MNIST 60,000 / 10,000; CIFAR-10 50,000 / 10,000 (total 70,000 as printed, a 10,000 mismatch with 50,000 + 10,000 = 60,000); USPS 7,281 / 2,007 (total 9,298 as printed; 7,281 + 2,007 = 9,288).
- Table 7, p. 143: final testing accuracy, mean and SD, ST and MT, four datasets, FuzzyARTMAP / MLP DeepART / CNN DeepART. Data from simulation runs. The caption ends mid-sentence ("Lower testing accuricies").
- Table 8, p. 144: final head category counts, same grid. Data from simulation runs.

## Simulations

Two learning scenarios, each run on four datasets with three models (FuzzyARTMAP baseline, MLP DeepART, CNN DeepART).

- Single-task (ST): every class present, one training block, one epoch, batch size 1, no replay. Reported in Table 7 (accuracy) and Table 8 (category count).
- Incremental multi-task (MT): five tasks of two classes each, alternating train and test blocks, random class permutations. Reported in Tables 7 and 8. MT accuracies (Table 7): MNIST FuzzyARTMAP 0.6886, MLP DeepART 0.5650, CNN DeepART 0.7309; Fashion MNIST 0.5751, 0.5399, 0.6082; USPS 0.6648, 0.8244, 0.8405; CIFAR-10 0.1767, 0.2138, 0.2066. MT category counts (Table 8): MNIST 972.8, 27.0, 38.8; Fashion MNIST 2724.7, 35.6, 48.5; USPS 829.4, 23.4, 30.8; CIFAR-10 884.3, 254.0, 248.4.

Reported results (Table 7, mean ± SD): MNIST FuzzyARTMAP ST 0.7239, MLP DeepART ST 0.7027, CNN DeepART ST 0.7529; Fashion MNIST FAM ST 0.6109, MLP 0.6434, CNN 0.6616; USPS FAM ST 0.7010, MLP 0.8292, CNN 0.8545; CIFAR-10 FAM ST 0.1891, MLP 0.2196, CNN 0.2192. MT values are in the table. Category counts (Table 8) for MNIST FAM ST 841.4 against MLP DeepART ST 118.8 and CNN DeepART ST 106.4.

## Claims, predictions, limits

Stated by the authors on these pages:
- DeepART is an unsupervised local learning rule for fixed deep architectures, with online learning and no vigilance search (pp. 129-137).
- Inference is constant-time and parallel per layer (p. 137).
- Each DeepART variant outperforms FuzzyARTMAP in each benchmark and scenario on average (p. 143). Table 7 does not fully support this as printed. MLP DeepART is below FuzzyARTMAP on MNIST ST (0.7027 against 0.7239), MNIST MT (0.5650 against 0.6886) and Fashion MNIST MT (0.5399 against 0.5751). CNN DeepART is above FuzzyARTMAP in all eight cells. The three MLP cells above are the exceptions.
- Category proliferation is much lower for DeepART where it wins (p. 144). Table 8 supports this for MNIST and Fashion MNIST ST and for USPS. CIFAR-10 MT FuzzyARTMAP is 884.3 against 254.0 for MLP and 248.4 for CNN, consistent with the claim. CIFAR-10 ST DeepART counts (1613.7, 2182.4) exceed FuzzyARTMAP (1575.5).
- The article says the MT result is "the most significant result towards the validation of the DeepART local learning rule" (p. 144), where DeepART backbones keep average accuracy across ST and MT.

Limits stated on the pages:
- Relatively shallow architectures were chosen, because Hebbian networks degrade in larger networks (p. 140).
- Widrow-Hoff rule does not mitigate forgetting (p. 134).
- Vigilance dropped: some samples get no node that meets vigilance (p. 137).
- Dataset USPS is upsampled for CNN runs (p. 142).

## Relations

- Builds on FuzzyART (Carpenter et al. 1991) and Fuzzy ARTMAP (Carpenter et al. 1992; Kasuba 1993, SFAM), pp. 127, 130-131.
- Builds on the Grossberg instar rule (1976) and the SOM rule (Kohonen 1990, 2013), p. 129.
- Builds on the Cohen-Grossberg theorem (1983) and Cohen-Grossberg (1983) for Eq. 18, pp. 134-136.
- Local rule related to Amato et al. (2019) (leader neuron) and Miconi (2021) (surrogate-gradient alternative), pp. 133-138.
- Contrasts with Distributed ART (Carpenter 1997), SoftHebb (Journe et al. 2023) and UFLA (Lam et al. 2015), p. 137-138.
- Experiments use the ART library and L2 metrics of Petrenko and Wunsch (2022) and Nguyen (2022a,b), p. 142.
- Scenarios follow van de Ven et al. (2022), p. 141.
- Datasets: LeCun et al. (2010), Xiao et al. (2017), Krizhevsky (2009), Hull (1994), p. 142.

## Forward and backward references

- Table 1 (referred to on p. 134 for the Widrow-Hoff rule). In full_text the matching caption, "Unsupervised and supervised discrete weight update local learning rules for a single neuron w", is at line 1855. That line is not tied to a page of this article here, so the location is unconfirmed.
- Section 5.3 (L2 metrics, p. 141; referred to as "Section 5.3" for the computation of L2 metrics). The heading "5.3. L2 metrics" is in the full text at line 2186 and the table of contents at line 205. Its content is outside this segment.
- Equation 6 is referred to in the text after Eq. 10 (p. 131), backward within this segment.
- Equation 8 is referred to from Section 3.4 (p. 137), backward within this segment.
- Section 3.2.1 (convolution) is referred to from Figure 1 on p. 128, backward within this segment.
- Sections 4.4 and Table 6 are referred to from Table 7 (p. 143). Within this segment.

What later parts of the document depend on from here: the L2 metric definitions (Section 5.3) and the rest of the results in Section 5 use the category counts and accuracies defined above. Later sections are said to depend on the complement coding (Eq. 6) and the match (Eq. 8).

## Uncertain

- The sign of the update in Eq. (9) differs from Algorithm 5 line 8 and Figure 1. The page is not explicit about which one the experiments used.
- Eq. (10) applies CC after phi, LN; Algorithm 5 line 9 does not. Which one the code used is not on these pages.
- Eq. (14) and the stated purpose of sqrt(n_i) scaling run in opposite directions in the text; I report what is printed.
- Table 5's beta_s and the text's beta_h are read as one parameter.
- Table 7 caption is truncated ("Lower testing accuricies") at p. 143, and the sentence continues outside these pages.
- No bibliography page in this segment, so bibliography_pages is empty.
- The Table 6 CIFAR-10 total (70,000) does not equal 50,000 + 10,000 as printed.
- The Table 6 USPS total (9,298) does not equal 7,281 + 2,007 = 9,288 as printed.
- Figures counted: 1 (Figure 1). Tables 3-8 are listed above and not counted as figures.

## Page log

page_view: PDF p. 127 — printed p. 112, end of related-work text (FuzzyART, FuzzyARTMAP, Vision 1997, Brown et al. 2022, Grossberg and Huang 2009); text only
page_view: PDF p. 128 — printed p. 113, Figure 1 (DeepART layer schematic), section 3 Method intro, 3.1 heading, Eq. (1)
page_view: PDF p. 129 — printed p. 114, Eqs. (2)-(5), Hebbian and instar derivation
page_view: PDF p. 130 — printed p. 115, Eqs. (6)-(9), complement coding and FuzzyART choice, match, update
page_view: PDF p. 131 — printed p. 116, Eqs. (10)-(12), DeepART layer map and simplified match; heading 3.2
page_view: PDF p. 132 — printed p. 117, Eqs. (13)-(14), sigmoid transfer and sqrt(n_i) scaling
page_view: PDF p. 133 — printed p. 118, Eq. (15), sections 3.2.1 and 3.2.2
page_view: PDF p. 134 — printed p. 119, Eqs. (16)-(17), leader-neuron indicator and Widrow-Hoff rule; heading 3.3 start
page_view: PDF p. 135 — printed p. 120, Algorithm 5 (DeepART)
page_view: PDF p. 136 — printed p. 121, Eq. (18), Cohen-Grossberg shunting system, stability properties
page_view: PDF p. 137 — printed p. 122, section 3.4 Vigilance criterion, section 3.5 heading and start
page_view: PDF p. 138 — printed p. 123, section 3.5 remainder, section 4 Experimental setup, 4.1 Models start
page_view: PDF p. 139 — printed p. 124, Tables 3 and 4 (MLP and CNN architectures), section 4.2 start in text on p. 140
page_view: PDF p. 140 — printed p. 125, Table 5 (hyperparameters), section 4.1 text, 4.2 Learning scenarios
page_view: PDF p. 141 — printed p. 126, sections 4.3 Learning constraints and 4.4 Datasets start
page_view: PDF p. 142 — printed p. 127, Table 6 (datasets), section 4.4 remainder, 4.5 Reproducibility
page_view: PDF p. 143 — printed p. 128, Table 7 (final testing accuracy), section 5 Results and 5.1 start
page_view: PDF p. 144 — printed p. 129, Table 8 (category counts), section 5.1 continuation

## Segment check

Counted: 18 numbered equations (1 to 18), Algorithm 5 (10 lines), Tables 3 to 8, Figure 1, and the printed headings from 3 through 5.1. The note has a row for each equation and an entry for each table, figure and heading.

Viewed at 200 dpi in this check: PDF pages 129 to 136, 139, 140, 142, 143 and 144. Not viewed: pages 127, 128, 137, 138 and 141. The Eq. (1) and Figure 1 rows, and the page-log entries for those five pages, rest on the text layer and the earlier pass. Eq. (1) and Figure 1 are on page 128.

Checked against the page images, 17 equation rows (Eqs. 2 to 18), including every term, sign and summation range in Eqs. 9, 10, 11, 14, 16 and 18. Also checked: the four parameter values in Table 5, the MLP and CNN architectures in Tables 3 and 4, Algorithm 5 lines 5 to 9, and the Table 7 and Table 8 values. All matched except as recorded below.

Added: the MT accuracies and MT category counts from Tables 7 and 8 (Simulations section). Nothing was missing as an equation row or as a table or figure entry.

Corrected:
- Printed heading 4.2 is on PDF page 140, not 139 (section list). The page-log entry already said 140.
- Table 6 USPS total: printed 9,298, but 7,281 + 2,007 = 9,288. Added to the Figures section and to Uncertain.
