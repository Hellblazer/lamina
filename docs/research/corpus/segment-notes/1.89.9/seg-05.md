# Hopfield Networks is All You Need: segment 5 of 5 (PDF pp. 77-94)

## Scope

PDF pages 77 to 94 of 94. Printed page numbers match PDF page numbers. The segment covers the tail of Appendix A.5.1 (Experiment 1, Figure A.5 and the Gaussian averaging head of Figure A.6), Experiments 2 to 4 (A.5.2 to A.5.4), the PyTorch implementation of the Hopfield layers (A.6 to A.6.3, including the Figure A.7 flowchart), and the References on pp. 88 to 94. Pages 88 to 94 are bibliography only: a reference list in the order of author name, with no appendix text. Page 77 holds Figure A.5 only, with no printed heading.

The part sets out how the continuous modern Hopfield update of the main paper is used as a neural network layer in the authors' experiments. It gives the attention-head analysis (A.5.1 tail), the multiple instance learning results on immune repertoire data and on three image-annotation and histopathology benchmarks, a comparison on 75 small UCI datasets, a drug design comparison, and the layer interface with its options. Equations (549) to (555) state the matrix form of the update and its link to transformer attention.

Section headings as printed, with pages:
- A.5.1 (tail, heading on p. 73; no heading on pp. 77 to 78, which continue Experiment 1)
- A.5.2 Experiment 2: Multiple Instance Learning Datasets (p. 78)
- A.5.2.1 Immune Repertoire Classification (p. 78)
- A.5.2.2 Multiple Instance Learning Benchmark Datasets (p. 79)
- A.5.3 Experiment 3: Classification on Small UCI Benchmark Datasets (p. 81)
- A.5.3.1 Motivation (p. 81)
- A.5.3.2 Methods compared (p. 81)
- A.5.3.3 Experimental design and implementation details (p. 81)
- A.5.3.4 Results (p. 82)
- A.5.4 Experiment 4: Drug Design Benchmark Datasets (p. 82)
- A.5.4.1 Experimental design and implementation details (p. 82)
- A.5.4.2 Results (p. 82)
- A.6 PyTorch Implementation of Hopfield Layers (p. 83)
- A.6.1 Introduction (p. 83)
- A.6.2 Functionality (p. 84)
- A.6.3 Usage (p. 86)
- References (p. 88)

## Content by section

Page 77 is Figure A.5, a grid of ridge plots for the count density (a) and the Frobenius norm of the softmax Jacobian (b) during the first 20,000 training steps. The caption refers to Eq. (59), (418), (429) and (435), which are defined earlier in the appendix. The caption describes the plots as the change in count density during training and the corresponding distribution of the Frobenius norm of the softmax Jacobian.

Page 78 gives the parameter comparison for the Gaussian averaging head against the attention mechanism. The authors state that for BERT-base the attention parameters are 95.5 times the Gaussian head's, and that a Random Synthesizer (Tay et al., 2020), which parametrises softmax attention by an N by N matrix, adds 0.5 N parameters over Gaussian averaging. They note that the Gaussian head is less expressive because it does not depend on the input. Figure A.6 plots the attentions of a Gaussian averaging head at initialisation for N = 128. The text then opens A.5.2, where the Hopfield pooling layer is used for multiple instance learning on immune repertoires (DeepRC, Widrich et al., 2020a;b). The immune repertoire experiment uses bags of about 300,000 instances, with simulated sequences and experimentally observed receptors into which motifs of low frequency are implanted (Akbar et al., 2019; Weber et al., 2020). The four dataset categories are simulated, LSTM-generated, real-world with implanted motifs, and real-world with known status (Emerson et al., 2017). Page 79 gives the baselines: a known-motif count, SVMs with MinMax and Jaccard kernels on k-mer counts, k-nearest neighbours, logistic regression on k-mers, the burden test, and logistic multiple instance learning (lMIL). It also gives the CMV result: DeepRC reaches AUC 0.832 plus or minus 0.022, against 0.825 for the MinMax SVM and 0.699 for the burden test. The authors say DeepRC has the best average AUC across all datasets, citing Widrich et al. (p. 79).

Page 79 is Table A.1 (immune repertoire results, reproduced in full below), followed by A.5.2.2, which covers the Elephant, Fox and Tiger image-annotation datasets (Andrews et al., 2003) and the UCSB breast cancer dataset (Kandemir et al., 2014). The layer used is HopfieldPooling with one fixed state (query) pattern Q that averages class-indicative instances.

Page 80 is Table A.2, the hyperparameter search space for the MIL benchmarks, and the training description: 160 epochs with AdamW (Loshchilov and Hutter, 2017), exponential learning-rate decay, 10-fold nested cross-validation repeated five times, and bag dropout as the regularizer because overfitting was quite a problem. The architecture is a linear embedding with ReLU, the HopfieldPooling layer, and ReLU-linear output blocks. The text prints "UCSCB" for UCSB.

Page 81 is A.5.3, the UCI experiment. Its motivation is that small datasets are hard for neural networks, which gradient boosting, random forests and SVMs consistently outperform. The input vector is mapped to R by a self-normalising net (Klambauer et al., 2017a) and W_K is learned; the dimension of W_K (the number of stored fixed patterns) is a hyperparameter. The page does not say that the network output is the query. The 17 method groups are listed (SVM, random forest, MARS, boosting, rule-based, logistic and multinomial regression, discriminant analysis, bagging, nearest neighbour, decision trees, other ensembles, neural networks, Bayesian methods, other methods, GLM, PLSR and stacking). The design uses 75 UCI datasets with fewer than 1,000 samples, grid search per dataset, and early stopping.

Page 82 is Table A.3 (UCI search space) and A.5.3.4, which ranks 25 methods by test accuracy averaged over the 75 datasets, with baseline scores taken from Klambauer et al. (2017a). It then opens A.5.4, Experiment 4: four MoleculeNet classification datasets (Wu et al., 2017), namely HIV (DTP AIDS antiviral screen), BACE, BBBP (Martins et al., 2012) and SIDER (Kuhn et al., 2016, 1427 drugs). The HopfieldLayer takes training inputs as stored patterns, the training labels projected by W_V as values, and the input as the state pattern. Concatenating input and target lets W_K and W_V place the input inside the softmax and the target outside it. Table A.4 gives the grid. Models were selected on separate validation sets, with the best validation AUC over five random splits.

Page 83 is Table A.5 (drug design results, AUC over 50 random splits, with baselines taken from Jiang et al., 2020), the A.5.4.2 result that the Hopfield layer reaches state of the art on SIDER (0.672 plus or minus 0.019) and BACE (0.902 plus or minus 0.023), and the start of A.6. A.6 is the PyTorch implementation, with a list of application areas (MIL, point sets, set-based learning, attention, associative learning, NLP, sequence analysis, memory) and a list of ways the layer can implement memory, pooling, association, credit assignment and attention. The implementation is linked at github.com/ml-jku/hopfield-layers.

Page 84 covers A.6.2 Functionality. The list of non-standard features is association of two sets, multiple updates, variable beta, the dimension of the associative space, static patterns, and pattern normalization. The text gives the raw state patterns R and stored patterns Y, mapped by W_Q and W_K to Q and K, and states the update rule as Eq. (551). Equations (549) and (550) define Q and K.

Page 85 gives the matrix form of multiple updates (Eq. 552 to 555), the variable beta (beta = 1/sqrt(d_k) in transformer attention), the role of d_k in storage capacity (citing Theorem A5), and static patterns. Eq. (555) is the attention form with V = K W_V. Multiple updates are described with a threshold on the norm of the change.

Page 86 covers static patterns (used for fixed pattern search, e.g. the immune repertoire fixed state vector), the three pattern normalisations (default: normalise input patterns; or after mapping into the associative space; or none), and A.6.3 Usage. The usage text says the layer can replace PyTorch's TransformerEncoderLayer and TransformerDecoderLayer one-to-one when the extra functions are off, and lists use as pooling, permutation-equivariant, GRU/LSTM and attention layers.

Page 87 is Figure A.7, the flowchart of the Hopfield layer: optional layer normalisation of R and Y, projection by W_Q, W_K, W_V, a MatMul, scale, mask, softmax, and an optional loop of multiple updates before the final MatMul with V. The caption cites Eq. (423) and (424) for the full and simplified update rules.

Pages 88 to 94 are the References (bibliography only, confirmed). Entries run from Abu-Mostafa and StJacques (1985) to Zhu et al. (2015).

## Architecture and mechanisms

The mechanisms on these pages are the Hopfield layers, all built on the continuous update of Eq. (551) with attention-like matrix products:
- Layer Hopfield (listed in the main text, p. 6; its functions in A.6.2, pp. 84 to 86): sets R and Y, with output Z (Eq. 552 to 555 on p. 85).
- Layer HopfieldPooling (p. 79 and p. 80, A.5.2): a fixed state pattern Q pools the stored set Y into one vector per bag. Used for MIL.
- Layer HopfieldLayer (p. 82, A.5.4): stored patterns from training inputs and values from training labels, used for drug design.
- Static state and static stored patterns (pp. 85 to 86): patterns fixed by bias weights, for fixed-pattern search.
- Pattern normalisation (p. 86): layer normalisation of input or projected patterns (Figure A.7, p. 87).
- Multiple updates (p. 85) and variable beta (p. 85).
- DeepRC (p. 78): a one-dimensional convolutional encoder with position encoding produces keys from immune sequences; the query is static and learned by backpropagation.
- Gaussian averaging head (p. 78): the input-independent alternative to attention, whose kernels are initialised at the supporting points mu_i = s_i.

## Equations

Equations (549) to (555) are the only numbered displays on pp. 77 to 94. The transcriptions below are read from the page images at 130 dpi.

| Label as printed | What it defines | Equation transcribed from image | Variables | PDF page |
| --- | --- | --- | --- | --- |
| (549) | Matrix of state patterns in the associative space | Q = Xi^T = R W_Q | R: S raw state patterns (rows r_s, in R^{d_r}); W_Q in R^{d_r x d_k}; Xi: state patterns, xi_n = W_Q r_n | 84 |
| (550) | Matrix of stored patterns in the associative space | K = X^T = Y W_K | Y: N raw stored patterns (rows y_i, in R^{d_y}); W_K in R^{d_y x d_k}; X: stored patterns, x_i = W_K y_s | 84 |
| (551) | Single-state update rule (the main paper's Eq. 3) | xi^new = f(xi) = X softmax(beta X^T xi) | beta: inverse temperature (beta > 0); X: stored patterns; xi: state | 84 |
| (552) | Update rule for N state patterns | Xi^new = f(Xi) = X softmax(beta X^T Xi) | Xi = (xi_1, ..., xi_N): state matrix; X: stored matrix | 85 |
| (553) | Update in Q and K form | (Q^new)^T = K^T softmax(beta K Q^T) | K: stored matrix; Q: state matrix; beta | 85 |
| (554) | Row-vector form of (553) with beta = 1/sqrt(d_k) | Q^new = softmax(1/sqrt(d_k) Q K^T) K | d_k: associative dimension; softmax row-wise | 85 |
| (555) | Attention form of the update, with values V = K W_V | Z = softmax(1/sqrt(d_k) Q K^T) V | Z = Xi^new W_V; W_V in R^{d_k x d_v} (text, p. 85); V = K W_V | 85 |

Page 85 says that for beta = 1/sqrt(d_k) the softmax is changed to a row vector, which gives (554) and (555); it calls (555) the transformer attention. Equation (552) in the text uses Xi as a matrix of N states in columns, consistent with Q = Xi^T.

## Parameters

Every constant given a value on these pages. "Used" says where it applies.

| Symbol or item | Value | Units | PDF page | Where used |
| --- | --- | --- | --- | --- |
| d_y (embedding dimension, BERT-base example) | 768 | dimensions | 78 | Parameter count of attention versus Gaussian head |
| d_k (projection dimension, BERT-base example) | 64 | dimensions | 78 | Same comparison |
| N (sequence length, BERT-base example) | 512 | tokens | 78 | Same comparison |
| Parameter ratio (2 * 768 * 64) / (2 * 512) | 95.5 as printed (the expression evaluates to 96.0) | ratio | 78 | Printed as a computed value; this note keeps the printed 95.5 |
| Extra parameters of Random Synthesizer over Gaussian head | 0.5 N | parameters | 78 | Comparison text |
| N (sequence length, Figure A.6) | 128 | tokens | 78 | Gaussian averaging head at initialisation |
| Location parameters mu_i at initialisation | s_i (the supporting points) | token index | 78 | Figure A.6 caption |
| Training steps shown, Figure A.5 | first 20,000 | steps | 77 | Ridge plots |
| Instances per immune repertoire (categories a, b, d) | approx. 300,000 | instances | 78 to 79 | DeepRC data |
| Total sequences across experiments | over 30 billion | sequences | 78 to 79 | Stated scale |
| Implanted frequency, real-world data (OM and MM) | 1% and 0.1% | witness rate | 79 | Table A.1 |
| Implanted frequency, LSTM-generated data | 10%, 1%, 0.5%, 0.1%, 0.05% | witness rate | 79 | Table A.1 |
| Simulated immunosequencing datasets | 18 | datasets | 79 | Table A.1 average |
| Cross-validation folds (immune repertoire) | 5 | folds | 79 | Table A.1 |
| Elephant | 1391 instances, 230 features, 100 positive and 100 negative images | | 79 | MIL benchmark |
| Fox | 1320 instances, 230 features | | 79 | MIL benchmark |
| Tiger | 1220 instances, 230 features | | 79 | MIL benchmark |
| UCSB breast cancer | 2002 instances across 58 input objects | | 79 | MIL benchmark |
| Training epochs, MIL | 160 | epochs | 80 | AdamW training |
| Validation, MIL | 10-fold nested cross-validation, repeated 5 times | | 80 | Model selection |
| UCI datasets | 75 with fewer than 1,000 samples | datasets | 81 | Small-dataset experiment |
| Training epochs, UCI | 100 | epochs | 81 | SGD, early stopping |
| Minibatch size, UCI | 4 | samples | 81 | SGD |
| Early-stopping window, UCI | 16 consecutive epochs | epochs | 81 | Model selection |
| Methods compared, UCI | 17 groups; 25 methods ranked | methods | 81 to 82 | Ranking |
| Drug design datasets | HIV, BACE, BBBP, SIDER (1427 drugs) | datasets | 82 | Experiment 4 |
| Training epochs, drug design | 4 | epochs | 82 | Adam, batch size 1 |
| Random splits, drug design | 5 (validation AUC); 50 (Table A.5, from Jiang et al., 2020) | splits | 82 to 83 | Model selection and reporting |

Table A.2 (MIL search space, p. 80), transcribed in full: learning rates {10^-3, 10^-5}; learning-rate decay gamma {0.98, 0.96, 0.94}; embedding layers {1, 2, 3}; layer widths {32, 64, 256, 1024, 2048}; number of heads {8, 12, 16, 32}; head dimensions {16, 32, 64}; scaling factors {0.1, 1.0, 10.0}; hidden dimensions {32, 64, 128}; bag dropout {0.0, 0.75}.

Table A.3 (UCI search space, p. 82), transcribed in full: learning rates {0.05}; embedding layers {0, 1, 7}; hidden units {32, 128, 1024}; heads {1, 32}; beta {1.0, 0.1, 0.001}; number of stored patterns {1, 8} times n_classes.

Table A.4 (drug design search space, p. 82), transcribed in full: beta {0.0001, 0.001, 0.01, 0.1, 0.2, 0.3}; learning rates {0.0002}; heads {1, 32, 128, 512}; dropout {0.0, 0.1, 0.2}; state-pattern bias {0.0, -0.1, -0.125, 0.15, -0.2}; association activation {None, LeakyReLU}; state- and stored-pattern static {False, True}; normalise state- and stored-pattern {False, True}; normalise association projection {False, True}; learnable stored pattern {False, True}.

The text gives beta = 1/sqrt(d_k) (p. 85) as the transformer value, and says the Hopfield layer allows any beta > 0. Apart from the BERT-base example (d_k = 64, p. 78), no numeric values for d_r, d_k or d_v appear on these pages.

## Figures and tables

Figures: three. Tables: five, transcribed above or in the parameter table.

- Figure A.5 (p. 77): ridge plots of count density (a) and softmax Jacobian Frobenius norm (b) over the first 20,000 steps of training. Simulation (training trace). Panels are small and laid out in a grid of 12 rows of 4 on each side (counted on the page image).
- Figure A.6 (p. 78): attention curves of a Gaussian averaging head at initialisation, sequence length 128, one curve per kernel, with attention on the y axis (peak near 0.0115, minimum near 0.0006, read from the plot). Computed plot from analytic kernels, not a training run.
- Figure A.7 (p. 87): flowchart of the Hopfield layer. Schematic.
- Table A.1 (p. 79): immune repertoire AUC, five cross-validation folds for real data and LSTM data, 18 simulated datasets for the average column. Data and simulation. Values: DeepRC CMV 0.832 plus or minus 0.022, OM 1% 1.00, OM 0.1% 0.98 plus or minus 0.01, MM 1% 1.00, MM 0.1% 0.94 plus or minus 0.01, 10% 1.00, 1% 1.00, 0.5% 1.00, 0.1% 1.00, 0.05% 1.00, simulated average 0.846 plus or minus 0.223. The other rows are transcribed in the Segment check section below.
- Table A.2 (p. 80): MIL hyperparameters (transcribed).
- Table A.3 (p. 82): UCI hyperparameters (transcribed).
- Table A.4 (p. 82): drug design hyperparameters (transcribed).
- Table A.5 (p. 83): drug design ROC AUC over 50 random splits (data from Jiang et al., 2020, and Hopfield results). Hopfield (ours): HIV 0.815 plus or minus 0.023, BACE 0.902 plus or minus 0.023, BBBP 0.910 plus or minus 0.026, SIDER 0.672 plus or minus 0.019. Best rows bolded in the image: GCN on HIV (0.834 plus or minus 0.025), XGBoost and RF on BBBP (0.926 and 0.927).

The Table A.1 rows are transcribed in the Segment check section below.

## Simulations

Two simulations appear on these pages.

1. Figure A.5 (p. 77): training trace of attention-head operating classes. Protocol: count density and Jacobian norm recorded over the first 20,000 steps. Inputs and parameter changes are not printed on p. 77; the caption and text on p. 77 do not state them. Reported: the density plots and the Jacobian-norm distributions over training.
2. Table A.1 (p. 79): DeepRC and the baselines on simulated immunosequencing data (18 datasets, implanted motifs at varied difficulties) and LSTM-generated data (implanted at 10%, 1%, 0.5%, 0.1%, 0.05%). Protocol: AUC averaged over 5 cross-validation folds; the simulated column is the mean over 18 datasets with its standard deviation across them. Reported: DeepRC simulated average 0.846 plus or minus 0.223, SVM (MM) 0.827 plus or minus 0.210, burden test 0.549 plus or minus 0.074.

Figure A.6 is an analytic plot and is not counted here.

The experiments on real benchmark data (Experiments 3 and 4) are not simulations and are described under their sections.

## Claims, predictions, limits

The authors claim the following, as stated on these pages:
- Deep learning architectures with modern Hopfield networks outperform all competing methods on the immune repertoire task by average AUC, in all four dataset categories (p. 79, citing Widrich et al. 2020a;b).
- DeepRC outperforms all competing methods by average AUC across datasets (p. 79).
- Pages 79 to 82 describe the MIL image benchmarks, the UCI ranking and the drug design datasets, but state no result for them. The result claims for those benchmarks and for the UCI ranking are in the main text (p. 9 and p. 10), which is outside this segment.
- The Hopfield layer reaches the state of the art on SIDER (0.672 plus or minus 0.019) and BACE (0.902 plus or minus 0.023) (p. 83).
- The Hopfield layer has more functionality than transformer self-attention (p. 84).
- Storage capacity grows exponentially with the associative dimension d_k (p. 85, citing Theorem A5).

Limits stated by the authors on these pages:
- The Gaussian averaging head is less expressive than attention because it does not depend on the input, and for very long sequences its N-dependence may be a disadvantage (p. 78).
- Overfitting was a problem in the MIL experiments, so bag dropout was used (p. 80).
- Choosing beta is described as crucial, because it controls the fixed-point dynamics and the gradient flow to W_Q and W_K (p. 85).
- The dimension of the associative space trades storage capacity against the size of metastable states (p. 85).
- Pattern normalisation changes the size of metastable states (p. 86).
- The Hopfield layer is said to be built so that with all extras off it is a one-to-one plug-in for PyTorch's transformer encoder and decoder layers (p. 86).

## Relations

The text builds on or contrasts with these works, cited as printed on these pages:
- Vaswani et al. (2017a), transformer attention, which Eq. (555) reproduces (pp. 84 and 86).
- Tay et al. (2020), Synthesizer, contrasted with the Gaussian averaging head (p. 78).
- Devlin et al. (2019), BERT-base, used as a parameter example (p. 78).
- Widrich et al. (2020a;b), DeepRC, the immune repertoire model (p. 78 to 79).
- Dietterich et al. (1997), multiple instance learning (p. 78 and p. 83).
- Emerson et al. (2017), immune repertoire data (p. 78 to 79).
- Akbar et al. (2019) and Weber et al. (2020), used to simulate sequences with implanted motifs (p. 78).
- Kandemir et al. (2014), UCSB breast cancer dataset (p. 79).
- Andrews et al. (2003), Elephant, Fox and Tiger (p. 79).
- Ilse et al. (2018) and Ilse et al. (2020), listed among set-based and MIL applications (p. 83).
- Wang et al. (2018) and Ilse et al. (2020), conditional pooling (p. 83).
- Qi et al. (2017a;b), Xu et al. (2018), Guttenberg et al. (2016), Ravanbakhsh et al. (2016), Zaheer et al. (2017), Korshunova et al. (2018) and Zhai et al. (2020), point sets and permutation-invariant learning (p. 83).
- Danihelka et al. (2016) and Ba et al. (2016a), associative memory (p. 83).
- Agrawal et al. (1993), Sutton and Barto (2018) and Bahdanau et al. (2014), association, credit assignment and attention (p. 83).
- Klambauer et al. (2017a), self-normalising nets and the UCI method groups (p. 81 to 82).
- Fernández-Delgado et al. (2014), the UCI method groups (p. 81).
- Wu et al. (2017), MoleculeNet, the source of the drug datasets (p. 82).
- Martins et al. (2012) and Kuhn et al. (2016), dataset sources for BBBP and SIDER (p. 82). The BACE dataset is described on p. 82 without a citation there.
- Cortes and Vapnik (1995), Schölkopf and Smola (2002), Chen and Guestrin (2016), Breiman (2001), LeCun et al. (2015) and Schmidhuber (2015), baselines named in the drug design results (p. 82).
- Jiang et al. (2020), the source of the baseline rows of Table A.5 (p. 83).
- Kipf and Welling (2016), Veličković et al. (2018), Gilmer et al. (2017) and Xiong et al. (2020), graph baselines in Table A.5 (p. 83).
- Paszke et al. (2017, 2019), PyTorch (p. 83).
- Loshchilov and Hutter (2017), AdamW (p. 80).

## Forward and backward references

Backward references from these pages:
- Eq. (3) and Eq. (10) of the main paper are cited on p. 84 and p. 85 (main text, pp. 3 and 5).
- Eq. (59), (418), (429) and (435) are cited in the Figure A.5 caption (p. 77). In full_text they appear near lines 2684 and 2745 (Eq. 59) and near line 3486 (Eq. 418, 429, 435). The text layer does not show their printed pages, so their exact pages are unconfirmed.
- Eq. (423) and (424) are cited in the Figure A.7 caption (p. 87). In full_text they appear near lines 2753 and 3834. The display itself is not on these pages.
- Eq. (102) and (103) are cited on p. 85 and p. 86 (full_text lines 3797 to 3808). They are not on these pages.
- Theorem A5 (storage capacity, random patterns) is cited on p. 85 and p. 86. The appendix list of theorems places it at p. 49. Its statement is not on these pages.
- Lemma A7 is cited on p. 85 and p. 86 for the fixed-point characteristics (beta, M, m_max, ||m_x||) that the text gives there. Its statement is not on these pages.

Forward references: none. The segment is the last content before the bibliography, and nothing later depends on it.

## Uncertain

- Table A.1 is transcribed in full in the Segment check section, at 110 dpi. The smallest cells are the least certain.
- Figure A.5 panel count is approximate.
- The printed text uses "x_i = W_K y_s" and "xi_n = W_Q r_n" (index s versus i, and n versus i), as printed on p. 84. Not corrected.
- The text layer on p. 78 carries rotated figure labels (Figure A.6 axis text), which are figure content, not prose.
- The caption of Figure A.5 refers to Eq. (418), (429), (435) and (59), which are defined outside these pages, so the reading of Figure A.5 depends on pages not in this segment.
- The page images show the Table A.5 bold entries for GCN and RF/XGBoost; the bolding is read from the image.

## Page log

page_view: PDF p. 77 — Figure A.5 (ridge plots of count density and softmax Jacobian norm over 20,000 training steps), caption only; no body text
page_view: PDF p. 78 — end of A.5.1 (Gaussian head parameter comparison, Random Synthesizer), Figure A.6, start of A.5.2 and A.5.2.1 (immune repertoire, DeepRC)
page_view: PDF p. 79 — A.5.2.1 continued (baselines, CMV results), Table A.1, start of A.5.2.2 (MIL benchmarks)
page_view: PDF p. 80 — Table A.2 (MIL hyperparameters) and the end of A.5.2.2 (architecture and training)
page_view: PDF p. 81 — A.5.3 (UCI motivation, 17 method groups, design)
page_view: PDF p. 82 — Table A.3 (UCI hyperparameters), A.5.3.4 results, A.5.4 and A.5.4.1 (drug design), Table A.4
page_view: PDF p. 83 — A.5.4.2 results, Table A.5, A.6 and A.6.1 introduction
page_view: PDF p. 84 — A.6.1 continued, A.6.2 Functionality, Eq. (549) to (551)
page_view: PDF p. 85 — A.6.2 continued, Eq. (552) to (555), multiple updates, variable beta, storage capacity, static patterns start
page_view: PDF p. 86 — A.6.2 static patterns and pattern normalisation, A.6.3 Usage
page_view: PDF p. 87 — Figure A.7 flowchart of the Hopfield layer, caption only
page_view: PDF p. 88 — References (A to C)
page_view: PDF p. 89 — References (C to F)
page_view: PDF p. 90 — References (F to K)
page_view: PDF p. 91 — References (K to P)
page_view: PDF p. 92 — References (P to T)
page_view: PDF p. 93 — References (T to Wu)
page_view: PDF p. 94 — References (Xiong to Zhu)

## Segment check

Counted: seven numbered displays on pp. 77 to 94, Eq. (549) to (555), all on pp. 84 and 85. All seven are in the note. Figures: three (A.5 on p. 77, A.6 on p. 78, A.7 on p. 87), all in the note. Tables: five (A.1 to A.5), all in the note. Printed section headings on pp. 78 to 87, from the page images and the text layer: all in the note.

Added: the full Table A.1 transcription below. It was read from the p. 79 image at 110 dpi.

Corrected:
- Eq. (549) row: R has S raw state patterns, rows r_s, as printed on p. 84. The note said N. Page 85 writes Y with S rows where p. 84 writes N, so the printed indices are inconsistent there.
- Parameter ratio: the page prints 95.5. The expression (2 * 768 * 64) / (2 * 512) evaluates to 96.0 (98,304 / 1,024). The printed value is kept and flagged.
- Figure A.5: the grid is 12 rows of 4 on each side, not "roughly ten" and not 10.
- Section A.5.3: the page says the input is mapped by a self-normalising net and W_K is learned. It does not say the output is the query.
- Table A.1: the gap is closed (below).

Checked without change, 17 items: Eq. (549) to (555), seven rows; BERT-base d_y, d_k and N on p. 78; Table A.2, Table A.3, Table A.4 (beta and heads rows); Table A.5 Hopfield row; Table A.1 DeepRC row; Figure A.5 caption references (grid count corrected above); Figure A.6 (N = 128, token axis 0 to 128, peak near 0.0115); Figure A.7 flow and caption (Eq. (423) and (424)).

Table A.1, AUC, columns in printed order: CMV | OM 1% | OM 0.1% | MM 1% | MM 0.1% | LSTM 10% | 1% | 0.5% | 0.1% | 0.05% | Simulated avg.

| Method | CMV | OM 1% | OM 0.1% | MM 1% | MM 0.1% | 10% | 1% | 0.5% | 0.1% | 0.05% | Sim. avg |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| DeepRC | 0.832 ± 0.022 | 1.00 ± 0.00 | 0.98 ± 0.01 | 1.00 ± 0.00 | 0.94 ± 0.01 | 1.00 ± 0.00 | 1.00 ± 0.00 | 1.00 ± 0.00 | 1.00 ± 0.00 | 1.00 ± 0.00 | 0.846 ± 0.223 |
| SVM (MM) | 0.825 ± 0.022 | 1.00 ± 0.00 | 0.58 ± 0.02 | 1.00 ± 0.00 | 0.53 ± 0.02 | 1.00 ± 0.00 | 1.00 ± 0.00 | 1.00 ± 0.00 | 1.00 ± 0.00 | 0.99 ± 0.01 | 0.827 ± 0.210 |
| SVM (J) | 0.546 ± 0.021 | 0.99 ± 0.00 | 0.53 ± 0.02 | 1.00 ± 0.00 | 0.57 ± 0.02 | 0.98 ± 0.04 | 1.00 ± 0.00 | 1.00 ± 0.00 | 0.90 ± 0.04 | 0.77 ± 0.07 | 0.550 ± 0.080 |
| KNN (MM) | 0.679 ± 0.076 | 0.74 ± 0.24 | 0.49 ± 0.03 | 0.67 ± 0.18 | 0.50 ± 0.02 | 0.70 ± 0.27 | 0.72 ± 0.26 | 0.73 ± 0.26 | 0.54 ± 0.16 | 0.52 ± 0.15 | 0.634 ± 0.129 |
| KNN (J) | 0.534 ± 0.039 | 0.65 ± 0.16 | 0.48 ± 0.03 | 0.70 ± 0.20 | 0.51 ± 0.03 | 0.70 ± 0.29 | 0.61 ± 0.24 | 0.52 ± 0.16 | 0.55 ± 0.19 | 0.54 ± 0.19 | 0.501 ± 0.007 |
| Log. regr. | 0.607 ± 0.058 | 1.00 ± 0.00 | 0.54 ± 0.04 | 0.99 ± 0.00 | 0.51 ± 0.04 | 1.00 ± 0.00 | 1.00 ± 0.00 | 0.93 ± 0.15 | 0.60 ± 0.19 | 0.43 ± 0.16 | 0.826 ± 0.211 |
| Burden test | 0.699 ± 0.041 | 1.00 ± 0.00 | 0.64 ± 0.05 | 1.00 ± 0.00 | 0.89 ± 0.02 | 1.00 ± 0.00 | 1.00 ± 0.00 | 1.00 ± 0.00 | 1.00 ± 0.00 | 0.79 ± 0.28 | 0.549 ± 0.074 |
| Log. MIL (KMER) | 0.582 ± 0.065 | 0.54 ± 0.07 | 0.51 ± 0.03 | 0.99 ± 0.00 | 0.62 ± 0.15 | 1.00 ± 0.00 | 0.72 ± 0.11 | 0.64 ± 0.14 | 0.57 ± 0.15 | 0.53 ± 0.13 | 0.665 ± 0.224 |
| Log. MIL (TCRβ) | 0.515 ± 0.073 | 0.50 ± 0.03 | 0.50 ± 0.02 | 0.99 ± 0.00 | 0.78 ± 0.03 | 0.54 ± 0.09 | 0.57 ± 0.16 | 0.47 ± 0.09 | 0.51 ± 0.07 | 0.50 ± 0.12 | 0.501 ± 0.016 |
| Known motif b. | – | 1.00 ± 0.00 | 0.70 ± 0.03 | 0.99 ± 0.00 | 0.62 ± 0.04 | 1.00 ± 0.00 | 1.00 ± 0.00 | 1.00 ± 0.00 | 1.00 ± 0.00 | 1.00 ± 0.00 | 0.890 ± 0.168 |
| Known motif c. | – | 0.92 ± 0.00 | 0.56 ± 0.03 | 0.65 ± 0.03 | 0.52 ± 0.03 | 1.00 ± 0.00 | 1.00 ± 0.00 | 0.99 ± 0.01 | 0.72 ± 0.09 | 0.63 ± 0.09 | 0.738 ± 0.202 |
