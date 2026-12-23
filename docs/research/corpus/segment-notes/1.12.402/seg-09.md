# Lifelong Machine Learning With Adaptive Resonance Theory: segment 9 of 10 (PDF pp. 145–162)

## Scope

PDF pages 145 to 162 (printed pages 130 to 146, plus the Appendix A divider, which carries no printed number). The segment holds the end of the DeepART article (the last part of section 5.1 and sections 5.2, 5.3 and 6, then its acknowledgements and reference list), the summary and conclusions chapter of the dissertation (section 2 and 2.1), and the divider for Appendix A. The appendix body starts in the next segment.

Headings as printed:

- Text continues from section 5.1 (heading on printed p. 129, before this segment), PDF p. 145, printed p. 130.
- 5.2. FILTERS, PDF p. 146, printed p. 131.
- 5.3. L2 METRICS, PDF pp. 146–149, printed pp. 131–134.
- 6. CONCLUSION, PDF pp. 149–151, printed pp. 134–136.
- ACKNOWLEDGEMENTS, PDF p. 152, printed p. 137.
- REFERENCES, PDF pp. 153–160, printed pp. 138–145.
- SECTION 2. SUMMARY AND CONCLUSIONS, 2.1. CONCLUSION, PDF p. 161, printed p. 146.
- APPENDIX A. ADAPTIVERESONANCE.JL, PDF p. 162 (divider only).

The DeepART part of this segment says what the method is and whether it works. It compares MLP and CNN DeepART against FuzzyARTMAP on MNIST, Fashion-MNIST, USPS and CIFAR-10, in single-task and condensed multi-task lifelong learning runs. The reported gains are in category count (fewer prototypes) and the trade-off is in computation and parameters. The conclusion frames DeepART as a drop-in or augmenting head for FuzzyARTMAP in streaming settings. The dissertation summary then restates the three-article argument for ART in lifelong learning and ends.

## Content by section

**Text on printed pp. 130–131 (before 5.2).** The results discussion. For MLP and CNN DeepART, multi-task training gives a significant reduction in category count against single-task training on the same dataset, with minimal loss of final test performance. The authors read this as DeepART doing better when classes arrive in stable groups than when many classes appear at once, which they call "a reverse of the expected training behavior of deep learning algorithms." On CIFAR-10 single-task, every method shows wide variation in category count, which the authors attribute to sample input order dependence. Where DeepART and FuzzyARTMAP perform alike, DeepART still has fewer categories. Where both perform poorly, category counts are similar. The authors summarise three outcomes: DeepART outperforms FuzzyARTMAP with fewer categories, matches it with the same reduction, or does no better on either accuracy or proliferation. They cite Brito da Silva et al. (2019a) for category proliferation as a central problem in prototype-based learners.

Printed p. 131 also has the computational trade-off. The MLP used on MNIST (784-dimensional input) has 1,466,368 parameters, three orders of magnitude more than the 1,568 × n complement-coded weight matrix of FuzzyARTMAP, where n is the learned category count. FuzzyARTMAP's memory grows with the dataset, with a worst-case O(n log n) sort (Carpenter et al., 1992). DeepART's inference and update are O(1) in dataset size. A crossover exists: small datasets favour FuzzyARTMAP in computation and memory, while large streams favour DeepART.

**5.2. FILTERS (p. 131).** First-layer weights of the MLP and CNN DeepART networks, trained on USPS in a single epoch, are shown in Figures 2 and 3 (p. 132 and p. 133). Both figures are double length in one dimension because they show weights for the complement-coded input. The section cites Krizhevsky et al. (2017) for the point that low-level layers are a first pass at explaining what a network learns.

**5.3. L2 METRICS (pp. 131–134).** Introduces the lifelong learning metrics. Figure 4 (p. 133) shows one condensed task-incremental scenario on Split MNIST (2 classes per task, 5 tasks) with the MLP DeepART algorithm. Learning and evaluation blocks alternate. The text says the scenario shows a degree of performance maintenance on earlier tasks without rehearsal. Many class-to-task binnings are applied to each dataset (Table 6, defined earlier in the article, not on these pages). Each permutation is run with each algorithm from Section 4.1. Logs of testing accuracy, head activation and head match feed the L2 metrics of New et al. (2022) and Nguyen (2022b). The metrics are performance maintenance (PM), forward transfer ratio (FTR) and backward transfer ratio (BTR).

**6. CONCLUSION (pp. 134–136).** States the contribution: DeepART, an unsupervised deep Hebbian training method whose layers are fixed-architecture FuzzyART layers with complement-coded inputs and a Soft WTA scaling of the learning rate on the fuzzy intersection update. Layers are stacked as MLP and deep convolutional layers, with a Simple FuzzyARTMAP head that does supervised feature-category-label mapping while the deep feature maps train. Learning is one-shot and incremental, with no replay, rehearsal or memory regularisation. Results are restated, and the caveats are stated (see Claims).

**Acknowledgements (p. 137).** Army Research Laboratory cooperative agreement W911NF-22-2-0209; Missouri S&T Mary K. Finley Endowment; Kummer Institute for Artificial Intelligence and Autonomous Systems; NSF Award 2420248 (EAGER: Solving Representation Learning and Catastrophic Forgetting with Adaptive Resonance Theory).

**References (pp. 138–145).** Bibliography, not body text. See the Relations section for the entries the text cites from these pages.

**2. SUMMARY AND CONCLUSIONS, 2.1. CONCLUSION (p. 146).** Says the dissertation is publication-option and presents three articles on lifelong machine learning with ART algorithms. Central assertion: ART algorithms and related techniques matter to lifelong learning because they address long-term stability and catastrophic forgetting. Ends with the author's hope that the questions and methods may change how researchers approach AI.

## Architecture and mechanisms

- Layers: fixed-architecture FuzzyART layers with complement-coded inputs (p. 134).
- Learning rule: Soft WTA scaling of the learning rate, applied to the fuzzy intersection update rules of the FuzzyART layers (p. 134).
- Deep component: MLP layers and deep convolutional layers, trained by deep Hebbian-style unsupervised updates (p. 134–136).
- Head: a Simple FuzzyARTMAP module doing feature-category-label mapping during supervised training, concurrently with deep feature-map training (p. 136).
- Winner selection: WTA window-wise competition in the CNN, which the authors say gives Gabor-like, oriented contrast-sensitive and place-sensitive first-layer filters (Figure 3, p. 133).
- Category choice: the BMU is the winning category during inference, by the normal match rule or, on mismatch, as the highest-activated category (Table 9 caption, p. 135).
- Stated absence: no replay, rehearsal or memory regularisation (p. 134).

## Equations

No numbered or displayed equations appear on PDF pp. 145–162. The only mathematics here is inline: O(1), O(n log n), 32 × 32, 1,568 × n, 1,466,368 parameters, and the BMU activation and match terms named in the Table 9 caption. Table of equation rows: none. See Uncertain.

## Parameters

| Symbol or item | Value | Units | Page | Where used |
|---|---|---|---|---|
| MLP DeepART parameter count (MNIST) | 1,466,368 | parameters | p. 131 | Compared with FuzzyARTMAP's weight matrix |
| Input dimensionality, MNIST | 784 | features | p. 130 | Sets the FuzzyARTMAP matrix width (1,568 = 2 × 784, complement coded) |
| FuzzyARTMAP complement-coded weight matrix | 1,568 × n | parameters | p. 131 | Memory cost of FuzzyARTMAP, n = learned category count |
| Input feature dimension, stated for the MLP parameter count | 32 × 32 | not printed | p. 131 | Printed next to the 784-input MNIST sentence; the two statements conflict as printed |
| Training length, USPS filter experiment | single epoch | epochs | p. 131 | First-layer weight visualisations (Figures 2, 3) |

No other constant takes a value on these pages. Table 9 holds results, not parameters; it is transcribed below. Hyperparameters for the DeepART models are in a table the article indexes as "Hyperparameters used for all DeepART models on each dataset" (in the front matter list), not on these pages.

Table 9 as printed (p. 135). Values are mean ± standard deviation. Columns: MNIST / Fashion MNIST / USPS / CIFAR-10.

Performance
- PM: FuzzyART −0.4432 ± 0.6892 / −0.1509 ± 0.3111 / −0.0350 ± 0.2048 / 0.0479 ± 0.1192; MLP DeepART −2.7523 ± 1.7898 / −5.3510 ± 1.1175 / −1.0628 ± 0.6187 / −6.8116 ± 1.1761; CNN DeepART −1.9563 ± 0.5150 / −7.3232 ± 1.8818 / −0.8345 ± 0.6531 / −8.7170 ± 3.1420
- FTR: FuzzyART 0.9917 ± 0.0121 / 0.9940 ± 0.0142 / 1.0003 ± 0.0166 / 0.9831 ± 0.0414; MLP DeepART 0.9585 ± 0.0430 / 0.9770 ± 0.0213 / 0.9894 ± 0.0109 / 0.9513 ± 0.0317; CNN DeepART 0.9710 ± 0.0381 / 0.9731 ± 0.0191 / 0.9932 ± 0.0069 / 0.9410 ± 0.0535
- BTR: FuzzyART 0.9980 ± 0.0031 / 0.9987 ± 0.0021 / 0.9997 ± 0.0012 / 1.0003 ± 0.0005; MLP DeepART 0.9847 ± 0.0097 / 0.9662 ± 0.0072 / 0.9947 ± 0.0034 / 0.9536 ± 0.0137; CNN DeepART 0.9899 ± 0.0029 / 0.9568 ± 0.0124 / 0.9954 ± 0.0041 / 0.9430 ± 0.0227

Activation (FuzzyARTMAP BMU activation)
- PM: FuzzyART 0.0090 ± 0.0331 / 0.0414 ± 0.0572 / 0.0177 ± 0.0349 / −0.0222 ± 0.0241; MLP DeepART −0.4648 ± 0.2341 / −0.4100 ± 0.1811 / −0.4967 ± 0.3253 / −0.1864 ± 0.0961; CNN DeepART −0.2035 ± 0.1232 / −0.5024 ± 0.2700 / −0.4232 ± 0.2996 / −0.2093 ± 0.1111
- FTR: FuzzyART 1.0138 ± 0.0290 / 1.0454 ± 0.0951 / 0.9745 ± 0.0590 / 1.0185 ± 0.0299; MLP DeepART 1.0081 ± 0.0127 / 1.0024 ± 0.0031 / 1.0125 ± 0.0283 / 1.0028 ± 0.0023; CNN DeepART 1.0050 ± 0.0064 / 1.0030 ± 0.0050 / 1.0281 ± 0.0625 / 1.0026 ± 0.0029
- BTR: FuzzyART 1.0000 ± 0.0002 / 1.0003 ± 0.0004 / 1.0001 ± 0.0002 / 0.9999 ± 0.0001; MLP DeepART 0.9974 ± 0.0014 / 0.9978 ± 0.0010 / 0.9973 ± 0.0018 / 0.9990 ± 0.0005; CNN DeepART 0.9989 ± 0.0007 / 0.9976 ± 0.0013 / 0.9977 ± 0.0016 / 0.9989 ± 0.0007

Match (FuzzyARTMAP BMU match)
- PM: FuzzyART −0.0062 ± 0.0276 / −0.0089 ± 0.0437 / 0.0106 ± 0.0295 / −0.0007 ± 0.0124; MLP DeepART −1.6589 ± 0.7405 / −2.4583 ± 0.6602 / −0.7868 ± 0.3771 / −3.0833 ± 1.0827; CNN DeepART −1.2932 ± 0.2725 / −2.5547 ± 0.8380 / −0.6349 ± 0.4541 / −4.5154 ± 1.9863
- FTR: FuzzyART 0.9858 ± 0.0504 / 0.9781 ± 0.0540 / 1.0931 ± 0.1784 / 0.9930 ± 0.0541; MLP DeepART 0.9507 ± 0.0334 / 1.1204 ± 0.3154 / 0.9718 ± 0.0386 / 0.9728 ± 0.0806; CNN DeepART 1.0819 ± 0.2512 / 1.0948 ± 0.2628 / 0.9388 ± 0.1047 / 0.9982 ± 0.1449
- BTR: FuzzyART 0.9996 ± 0.0015 / 0.9992 ± 0.0022 / 1.0004 ± 0.0014 / 0.9999 ± 0.0002; MLP DeepART 0.9275 ± 0.0227 / 0.9531 ± 0.0129 / 0.9715 ± 0.0051 / 0.9367 ± 0.0234; CNN DeepART 0.9332 ± 0.0223 / 0.9564 ± 0.0140 / 0.9625 ± 0.0276 / 0.8979 ± 0.0508

Note on the printed table: the CNN DeepART BTR match value for MNIST reads 0.9332 ± 0.0223 on the page image. The text layer gives the same value.

## Figures and tables

- Figure 2 (p. 132): first-layer weights of an MLP DeepART trained on USPS; a visualisation of trained weights, not a simulation with a reported measure. Caption says templates resemble representative samples.
- Figure 3 (p. 133): first-layer kernel weights of a CNN DeepART trained on USPS; a visualisation. Caption says WTA window-wise competition gives Gabor-like, oriented and place-sensitive filters.
- Figure 4 (p. 133): testing accuracy per task over a condensed Split MNIST scenario (2 classes per task, 5 tasks), MLP DeepART; a simulation. Dotted lines: per-task testing at evaluation blocks; solid lines: validation during learning blocks.
- Table 9 (p. 135): PM, FTR and BTR L2 meta-metrics for FuzzyART, MLP DeepART and CNN DeepART on MNIST, Fashion-MNIST, USPS and CIFAR-10, computed on single-task performance, BMU activation and BMU match; data from simulation runs (transcribed above).

## Simulations

1. Condensed task-incremental lifelong scenario, illustrated in Figure 4 (p. 133). Protocol: alternating learning blocks (two classes presented) and evaluation blocks (test per task), tasks added left to right. Algorithm: MLP DeepART. Data: Split MNIST, 2-class 5-task variant. Parameter changes: none stated for this figure. Reported: per-task testing curves; the text says performance on earlier tasks is largely maintained without rehearsal. Figure 4 caption: single-task testing performance is the mean of per-class testing performance within the task.
2. Permuted condensed scenarios across all four datasets (p. 134, summarised in Table 9). Protocol: many class-to-task binnings per dataset (Table 6, not on these pages), each run with FuzzyART, MLP DeepART and CNN DeepART. Logs of testing accuracy, head activation and head match feed L2 metrics. Reported: Table 9 means and standard deviations. Parameter changes beyond the permutations are not on these pages. The category-count results of Section 5.1 (p. 130) come from the multi-task and single-task comparisons described above.

## Claims, predictions, limits

Claims the authors make on these pages:

- DeepART is viable as a drop-in replacement or augmentation of FuzzyARTMAP in appropriate applications (p. 130 and p. 136).
- DeepART either outperforms FuzzyARTMAP with fewer categories, matches it with the same reduction, or is no better on accuracy or proliferation (p. 130).
- Multi-task training gives a significant reduction in category counts for MLP and CNN DeepART with minimal loss in final test performance (p. 130).
- DeepART is a technique for reducing category proliferation at the FuzzyARTMAP head in online incremental learning without abandoning existing ART modules (p. 130).
- DeepART scales as O(1) per sample in dataset size, FuzzyART as O(n log n) in category count (p. 131, p. 136).
- Streaming and memory-limited settings favour DeepART (p. 136).

Limits the authors state:

- Computation: DeepART has many more parameters and calculations than a standalone FuzzyARTMAP until the FuzzyARTMAP module outgrows the DeepART module; the crossover depends on category proliferation for the dataset (p. 131, p. 136).
- Resource-limited platforms are a caveat (p. 136).
- Order dependence: CIFAR-10 category counts vary widely for every method, so the sample order matters for all three (p. 130).
- Poor-performance cases show similar category counts for both methods (p. 130).
- Table 9 reading: FTR and BTR above one mean lifelong learning traits; below one means forgetting and interference (Table 9 caption, p. 135). The caption also says PM is centred at zero, and positive values mean performance on earlier tasks rose.
- The condensed scenario is presented as an illustration (Figure 4, p. 133).

The text's own numbers do not all favour DeepART. In Table 9, DeepART PM values are negative on every dataset for both DeepART variants, and the largest drops are on CIFAR-10 and Fashion-MNIST. FuzzyART PM is close to zero. The authors' summary does not discuss this gap on these pages.

## Relations

Works the text cites from these pages, as printed:

- Brito da Silva, Elnabarawy and Wunsch (2019a), "A Survey of Adaptive Resonance Theory Neural Network Models for Engineering Applications" (p. 130): category proliferation is a central problem for prototype-based learners.
- Carpenter, Grossberg, Markuzon, Reynolds and Rosen (1992), Fuzzy ARTMAP (p. 131): O(n log n) sort in the memory complexity of FuzzyARTMAP. FuzzyARTMAP is the baseline head and the comparison method throughout.
- Krizhevsky et al. (2017) (p. 131): low-level layers as a first pass at the information processing of a network.
- New et al. (2022), "Lifelong Learning Metrics" (p. 134, p. 135): the L2 metrics.
- Nguyen (2022a), l2logger (p. 134); Nguyen (2022b), l2metrics (p. 134): logging and metric code.
- Fuzzy ART (Carpenter, Grossberg and Rosen, 1991) is the layer type DeepART builds on (conclusion, p. 134). The reference list gives the 1991 entry; the conclusion names FuzzyART layers without a year.
- DeepART is described as a deep Hebbian learning method (p. 134). The text does not name the works it extends in these pages.
- Contrasts: replay and rehearsal methods and memory regularisation are set aside by the no-replay statement (p. 134). No work is named on these pages.

## Forward and backward references

- Table 6 (class-to-task binnings, cited p. 134): defined earlier in the article; not on these pages.
- Section 4.1 (learning algorithms used for each run, cited p. 134): the article's own Section 4.1, which the article's front-matter contents list at printed p. 123. The text is not on these pages.
- Section 4.3 (task-specific testing performance, cited p. 134): the article's Section 4.3, listed at printed p. 126 in the contents. Not on these pages.
- Section 3.1 (BMU activation and match, cited in the Table 9 caption, p. 135): earlier in the article; not on these pages.
- Hyperparameters per dataset: an earlier table in the article, indexed in the front matter; not on these pages.
- Later parts depending on this segment: the dissertation summary (section 2) rests on the DeepART results here and on the other two articles. Appendix A (next segment) is the ADAPTIVERESONANCE.JL software appendix, which the conclusion does not describe.

Full text was checked for the sections above; their bodies sit outside this segment.

## Page log

page_view: PDF p. 145 — printed p. 130: end of results text (5.1 continued), comparison of category counts and accuracy
page_view: PDF p. 146 — printed p. 131: 5.1 end (parameter counts, O(n log n) vs O(1)), 5.2 FILTERS, start of 5.3 L2 METRICS
page_view: PDF p. 147 — printed p. 132: Figure 2 (MLP DeepART first-layer weights, USPS)
page_view: PDF p. 148 — printed p. 133: Figure 3 (CNN DeepART first-layer kernel weights, USPS); Figure 4 (condensed scenario, Split MNIST, MLP DeepART)
page_view: PDF p. 149 — printed p. 134: end of 5.3 text; start of 6. CONCLUSION
page_view: PDF p. 150 — printed p. 135: Table 9 (L2 meta-metrics: PM, FTR, BTR for Performance, Activation and Match), with caption
page_view: PDF p. 151 — printed p. 136: conclusion continued (trade-off, drop-in replacement claim)
page_view: PDF p. 152 — printed p. 137: ACKNOWLEDGEMENTS
page_view: PDF p. 153 — printed p. 138: REFERENCES, first page (Alemanno to Besard)
page_view: PDF p. 154 — printed p. 139: references (Bhatt to Carpenter, Fuzzy ARTMAP 1992)
page_view: PDF p. 155 — printed p. 140: references (Carpenter 1991 to Grossberg 1980)
page_view: PDF p. 156 — printed p. 141: references (Grossberg 2013 to Innes 2018)
page_view: PDF p. 157 — printed p. 142: references (Ioffe to Krizhevsky)
page_view: PDF p. 158 — printed p. 143: references (Lagani to Nguyen 2022a)
page_view: PDF p. 159 — printed p. 144: references (Nguyen 2022b to van de Ven)
page_view: PDF p. 160 — printed p. 145: references (Vigdor to Zhou), end of list
page_view: PDF p. 161 — printed p. 146: 2. SUMMARY AND CONCLUSIONS, 2.1 CONCLUSION
page_view: PDF p. 162 — appendix divider: APPENDIX A. ADAPTIVERESONANCE.JL (no body on this page)

Bibliography pages: PDF 153–160 (printed 138–145). Not body text: PDF 152 (acknowledgements) is not bibliography either.

## Uncertain

- Equation table: the brief asks for one row per numbered or displayed equation. These pages have none, so the table has no rows. The inline expressions are listed under Equations. Nothing was invented.
- Parameter conflict on printed p. 131: the MLP parameter count of 1,466,368 is tied to a 32 × 32 input in one clause and to the 784-dimensional MNIST input in the sentence before. The printed sentence reads "for a 32 × 32 input feature dimension" after "a total input dimensionality of 784". The 784 figure fits the 1,568 complement-coded width, which suggests the 32 × 32 clause describes the CNN or the input image, but the page does not say. Recorded as printed.
- Table 6 and Sections 4.1 and 4.3 are cited but not on these pages. Their contents were not read and are not described.
- Figure 4 gives no numerical values, only curves. The reported figure values are only the caption's description.
- The reference list has entries with repeated author lists: Brito da Silva 2019b and Chen et al. 2016 repeat author names in a run, as printed. Recorded as printed. Nothing was checked against a catalogue.

## Segment check

Counted: numbered or displayed equations on PDF pp. 145 to 162. The text layer has none (grep for numbered display lines and equation markers found only the 1,466,368, 1,568 × n and 32 × 32 expressions, and the section numbers). Page images viewed: PDF pp. 146, 148, 150, 151 and 161 at 200 dpi. The other pages were checked through the text layer only. Parameter tables: one (Table 9), counted, with 12 metric blocks of 4 datasets and 3 methods. Figures: four (Figures 2 to 4 and the Table 9 caption); Figures 2 and 3 are weight visualisations, Figure 4 is a simulation. Section headings: 5.2, 5.3, 6, Acknowledgements, References, 2, 2.1 and Appendix A divider, all present in the note.

Added: nothing. The note has a row for each parameter and each figure described on these pages.

Checked against the page image (about 20 items):
- Parameters: 1,466,368 (p. 131); 32 × 32 as the input clause (p. 131); 1,568 × n (p. 131); single epoch on USPS (p. 131); 784 input dimension from the text layer (p. 130).
- Table 9, eight cells spot-checked against the image: PM FuzzyART MNIST −0.4432 ± 0.6892; PM MLP DeepART CIFAR-10 −6.8116 ± 1.1761; PM CNN DeepART CIFAR-10 −8.7170 ± 3.1420; FTR FuzzyART USPS 1.0003 ± 0.0166; BTR FuzzyART CIFAR-10 1.0003 ± 0.0005; Activation FTR FuzzyART USPS 0.9745 ± 0.0590; Match FTR MLP DeepART Fashion MNIST 1.1204 ± 0.3154; Match BTR CNN DeepART MNIST 0.9332 ± 0.0223 and CIFAR-10 0.8979 ± 0.0508.
- Figure 3 (p. 133): weight visualisation with the caption's Gabor-like, oriented contrast-sensitive and place-sensitive filters, as described.
- Figure 4 (p. 133): Split MNIST, 2-class 5-task, MLP DeepART; dotted lines are per-task testing at evaluation blocks, solid lines are training validation during learning blocks; the note's line convention matches the caption.
- Table 9 caption (p. 135): FTR and BTR above one mean lifelong learning traits, below one mean forgetting; PM centred at zero. The note's paraphrase is close enough to stand.

Corrected: nothing. Every checked value and description agrees with the page image. The one loose phrase is in Uncertain: the 784 figure appears on p. 130 and the 32 × 32 clause on p. 131, so "after" is a page-crossing reference, not a sentence order. Left as written.

Not checked: the Section 4.1, 4.3 and Table 6 references (not on these pages), the reference list (PDF pp. 153 to 160, bibliography only), and the claims on pp. 130, 134 and 136 beyond the Table 9 caption and the parameter sentences.
