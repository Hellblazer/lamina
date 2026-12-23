## Scope

PDF pages 109 to 126 of "Lifelong Machine Learning With Adaptive Resonance Theory" (printed pages 94 to 111). Printed page numbers are PDF page minus 15 throughout this segment.

The segment holds three parts. The first is the end of an earlier chapter on the DDVFA clustering method: Figure 5, Figure 6, and the "Experimental Details" passage (PDF 109 to 111, printed 94 to 96). The heading of that chapter is not on these pages. The second is the reference list for that earlier chapter (PDF 112 to 117, printed 97 to 102), which ends partway down printed 102. The third is the opening of chapter III, "DeepART: Deep Gradient-Free Local Learning with Adaptive Resonance" by Sasha Petrenko, Leonardo Enzo Brito da Silva and Donald C. Wunsch of the Missouri University of Science and Technology (PDF 118 to 126, printed 103 to 111). The chapter heading and abstract are on PDF 118, and section 2.4 begins at the foot of PDF 126 and continues past the segment.

What this part does: the DeepART abstract and introduction set up the method. The authors argue that backpropagation has three weaknesses (sample efficiency, explainability and catastrophic forgetting) and that the ART family handles forgetting through resonant dynamics but has category proliferation and no deep hierarchical form. DeepART is presented as a way to train deep Hebbian networks with ART dynamics, using layers modified as Fuzzy ART modules and a Fuzzy ARTMAP module for the label mapping. The background section then reviews catastrophic forgetting, deep Hebbian learning, the lifelong learning formalism and ART algorithms, and includes two tables of local learning rules (printed 108). The segment does not say that DeepART generalises them.

## Content by section

Printed 94 to 95, PDF 109 to 110, no heading (end of the earlier chapter's results). Figure 5 is a two-dimensional t-SNE reduction of the deep-extracted feature space for all six contexts (DOTD, DOTM, EMAD, EMAM, PRD, PRM), with the t-SNE reduction done simultaneously on all training and testing data from each context, normalized, and labelled together for visualization. The text says each context except DOTD and DOTM has clear paths of relative continuity between samples of the orbits, which the authors take to explain why DOTD and DOTM need many prototype weights (Figure 6). Overlap between EMAD and EMAM is said to explain the system's confusion between them, because lighting variation in some views of the same EMA assets is not read as a substantive difference. The authors conclude that the feature-space continuity suits incremental clustering such as DDVFA in one-shot continual scenarios, namely the condensed scenarios of Experiments 4.2 and 4.3.

Printed 95, PDF 110, heading "Experimental Details". Three experiments are named as producing statistics of performance and DDVFA prototype parameters: the randomized sampling experiment (Section 4.1), the permuted condensed scenarios experiment (Section 4.3) and the semi-supervised experiment (Section 4.4). Figure 6 is named as the place where these statistics are shown. The authors report that performance and confusions converge whether samples come in random order or sequentially in the condensed scenario, while the category representation is largely bimodal in the condensed scenarios. They attribute this to the observed continuity in the feature space and to the incremental prototype dynamics of ART algorithms such as DDVFA.

Printed 96, PDF 111, Figure 6. A 4 by 3 grid of panels, described under Figures and tables.

Printed 97 to 102, PDF 112 to 117, "References". Bibliography, see the Page log for the page-by-page span.

Printed 103, PDF 118. Chapter III title, three author affiliations, and the abstract. The abstract is continued on PDF 119.

Printed 104, PDF 119. Abstract end and keywords (adaptive resonance theory, deep Hebbian learning, lifelong machine learning, task-incremental learning). Section 1, Introduction, first two paragraphs. The first paragraph lists the three flaws of backpropagation with citations to Kudithipudi et al. (2022) for catastrophic forgetting and Grossberg (2020) for biological implausibility. The second says that these flaws are usually handled by more data, bigger networks, more compute and post hoc probing.

Printed 105, PDF 120. Introduction continued. The authors motivate local Hebbian and competitive learning rules, citing Amato et al. (2019), Bahroun et al. (2017), Halvagal and Zenke (2023), Journe et al. (2023), Lagani (2020), Krotov and Hopfield (2019), Lagani et al. (2022), Alemanno et al. (2023), Cekic et al. (2022) and Miconi (2021). ART is introduced as prototype-based and biologically inspired (Grossberg 1964; Brito da Silva et al. 2019a; Carpenter and Grossberg 1988), with the stated weakness of category proliferation. The paragraph beginning "This article demonstrates" gives the contribution: a local weight update named DeepART for fully connected multilayer perceptrons and convolutional networks, with lifelong meta-metrics for measuring forgetting.

Printed 106, PDF 121. Section 2, Background, and 2.1, Motivation. The stability-plasticity dilemma is set out as the cause of catastrophic forgetting. Limited computation is said to rule out training a separate expert for each task, so shared memory is needed (Kudithipudi et al. 2022). Scalability is framed as the stability-plasticity problem at the extremes of speed and memory.

Printed 107, PDF 122. Section 2.1 continued. Deep learning's shared-memory successes are acknowledged (Demuth et al. 2014; Goodfellow et al. 2016b; Haykin 2009; LeCun et al. 2015), and sharing is said to produce interference and forgetting in task-incremental settings (Ramasesh et al. 2021; French 1999). ART is said to avoid forgetting through resonant dynamics, citing Grossberg (1964) and Stephen Grossberg (2021), and to have complement coding and distributed dual vigilance (Brito da Silva et al. 2019a, 2020, 2019b; Carpenter 1997) as robustness extensions.

Printed 108, PDF 123. Table 1 and Table 2 (see Equations and Figures and tables). Table 1 gives four single-neuron update rules. Table 2 gives the learning-rate modulation for competitive neurons. The caption defines the McCulloch-Pitts neuron model (McCulloch and Pitts 1943) and the discrete update.

Printed 109, PDF 124. Section 2.2, Deep Hebbian Learning. Deep learning is written as function composition, with the loss and backpropagation described (Goodfellow et al. 2016a). Catastrophic forgetting is attributed to non-local gradient learning across tasks. Deep probing (Hendricks and Nematzadeh 2021; Tenney et al. 2019) is said to explain learned rules but not their mechanisms. Adversarial fragility is cited (Krotov and Hopfield 2017). Recent Hebbian and local work is surveyed: Bahroun et al. (2017), Talloen et al. (2020), Amit (2019), and Miconi (2021), Amato et al. (2019), Journe et al. (2023) on convolution.

Printed 110, PDF 125. End of 2.2, which describes Amato et al. (2019) on hybrid Hebbian and gradient networks and Lagani et al. (2020) on PCA-adjusted Hebbian weights. Section 2.3, Lifelong Machine Learning, begins. The L2 problem is defined as covering transfer and continual learning. Brute-force retraining is called intractable, and forgetting is said to appear as a performance drop on earlier tasks (Baker et al. 2023). Two traits of biological learning are named: fast learning from few repetitions and reuse of old learning (Kudithipudi et al. 2022). Meta-metrics are attributed to Chen and Liu (2018) and Chen et al. (2016), and class-incremental and continual learning are placed as subsets (Tian et al. 2024; van de Ven et al. 2022; Zhou et al. 2023). Parisi et al. (2019) is cited for L2 scenarios as hard benchmarks.

Printed 111, PDF 126. Section 2.3 continued. In a condensed L2 scenario, tasks are trained in sequence and tested against all tasks in alternating blocks (New et al. 2022). Meta-metrics are functions of task-specific trendlines. Standard logging tools are cited (Nguyen 2022a,b). Techniques against forgetting are listed with citations: dropout (Goodfellow et al. 2015), generative replay (Shin et al. 2017), elastic-weight consolidation (Kirkpatrick et al. 2017), continual prototype evolution (De Lange and Tuytelaars 2021), multi-head architectures (Li and Hoiem 2018), linear discriminant analysis (Hayes and Kanan 2020), memory-aware synapses (Aljundi et al. 2018), and soft weight sharing with exemplars (Rebuffi et al. 2017). Tools cited are Hsu et al. (2018), Lomonaco et al. (2021) and Parisi et al. (2019). Section 2.4, Adaptive Resonance Theory Algorithms, begins at the foot of the page: ART is described as a neural theory of self-stable competitive representations (Grossberg 1964, 1980, 2013; Hestenes 1987), with the mammalian-brain phenomena of Bhatt et al. (2007), Carpenter and Grossberg (1993) and Grossberg and Kazerounian (2011). The page is cut off mid-sentence and continues outside the segment.

Printed 97 to 102, PDF 112 to 117. Reference list for the earlier chapter (see Relations and Uncertain for points that affect reading).

## Architecture and mechanisms

Nothing in this segment defines a circuit or an architecture in the DeepART sense; the DeepART architecture is introduced later in chapter III. The mechanisms named on these pages are these.

The McCulloch-Pitts neuron, y_ij = sigma(w_ij x_j), with weight vector w_ij for weight vector i at layer j, input x_j and nonlinear transfer function sigma (printed 108, caption to Table 1). Table 1 gives the local rules for one neuron: Hebb's rule, Oja's rule and the instar rule (unsupervised), and the Widrow-Hoff delta rule (supervised). Table 2 gives the competitive rules, in which a best-matching unit J is selected by maximal activation or the ART match rule and receives a learning rate of 1, while the other nodes receive a rule-dependent rate: 0 for winner-take-all, the self-organising map neighbourhood h_Jj, the softmax sigma(y), or minus sigma(y) for contrast learning.

Fuzzy ART with complement coding and soft winner-take-all learning, and a Fuzzy ARTMAP module for feature-to-label mapping, are named in the abstract (printed 103) as the components DeepART combines with deep Hebbian layers. Distributed dual vigilance (Brito da Silva et al. 2020) and complement coding are named as robustness mechanisms (printed 107). The biological model in the background is the stability-plasticity account of ART, which the text gives without a circuit diagram on these pages.

Figure 5 and Figure 6 belong to the earlier chapter and show DDVFA's feature-space behaviour, not a circuit.

## Equations

The table gives every displayed or tabulated equation on these pages. No numbered equations appear on PDF 109 to 126. Rows 1 to 4 transcribe Table 1 and rows 5 to 8 transcribe Table 2, both read from images at 200 dpi. Row 9 is the McCulloch-Pitts model in the Table 1 caption. Row 10 is the discrete update in the same caption. Row 11 is the function-composition form in section 2.2.

| Label as printed | What it defines | Transcription from image | Variables | PDF page |
|---|---|---|---|---|
| Table 1, Hebb's | Unsupervised local rule, weight change | Delta w = eta y x | eta learning rate, y output, x input | 123 (printed 108) |
| Table 1, Oja's | Unsupervised rule with normalising term | Delta w = eta . y (x - y w) | eta, y, x, w weight vector | 123 (printed 108) |
| Table 1, Instar | Unsupervised rule, weight moves toward input | Delta w = eta . y (x - w) | eta, y, x, w | 123 (printed 108) |
| Table 1, Widrow-Hoff | Supervised delta rule | Delta w = eta (t - y) x | eta, t target, y output, x input | 123 (printed 108) |
| Table 2, WTA, j = J | Learning rate of the best-matching unit | beta_j = 1 | beta_j rate for node j, J BMU index | 123 (printed 108) |
| Table 2, WTA, j not J | Learning rate of other nodes | beta_j = 0 | beta_j, J | 123 (printed 108) |
| Table 2, SOM, j not J | Neighbourhood-weighted rate | beta_j = h_Jj (SOM, j = J gives 1) | h_Jj neighbourhood function | 123 (printed 108) |
| Table 2, Softmax and Contrast | Softmax gives sigma(y) for every node; contrast gives 1 for J and minus sigma(y) for others | beta_j = sigma(y) (softmax, both cases); beta_j = 1 (j = J), beta_j = minus sigma(y) (contrast, j not J) | y vector of outputs, sigma logistic function | 123 (printed 108) |
| Caption, Table 1 | McCulloch-Pitts neuron model | y_ij = sigma(w_ij x_j) | y_ij output, sigma transfer function, w_ij weight vector, x_j input at layer j | 123 (printed 108) |
| Caption, Table 1 | Discrete update from step n to n + 1 | Delta w_ij = w_ij(n + 1) minus w_ij(n) | n step index | 123 (printed 108) |
| Section 2.2, composition | Deep learning as nested function composition of a parameterised basis | f*(phi(x, theta)) with f_1(f_2(...f_n(x, theta))) | f* basis function, phi features, x input, theta parameters, f_i layer functions | 124 (printed 109) |

The Table 2 rows are transcribed as the cell contents of a matrix with columns j = J and j not equal to J. The contrast row's second column is written with a leading minus sign in the image.

## Parameters

No numerical constant is given a value on these pages apart from the Monte Carlo, split and 720-permutation settings in the Figure 6 caption (PDF 111, printed 96). Those are listed under Simulations and not repeated here.

Symbols with no value given on these pages: eta, the learning rate in Table 1 (PDF 123, printed 108), used in all four rules; sigma, the logistic function in Table 2 and the McCulloch-Pitts model; h_Jj, the SOM neighbourhood function (Table 2, defined in its caption as monotonically decreasing, after Kohonen 1990). These are symbols only; the segment prints no values for them.

Table of parameters transcribed in full: Tables 1 and 2 are rule tables rather than parameter tables and are transcribed in full under Equations.

## Figures and tables

Figure 5 (PDF 109, printed 94). A two-dimensional t-SNE reduction of the deep-extracted feature space for all six contexts, labelled in a colour-safe palette (Ichihara et al. 2008). Data: the points are the feature vectors of the training and test samples, labelled by context. Not a simulation result.

Figure 6 (PDF 111, printed 96). A 4 by 3 grid of twelve panels, arranged as three columns (shuffled sample presentation, permuted condensed scenarios, semi-supervised experiments) and four rows (performance per class, confusion matrix, F2 count distributions, total weight count distributions). Panels a to c are per-class testing accuracy box plots; panels d to f are mean confusion matrices over contexts; panels g to i are F2 count distributions; panels j to l are total weight count distributions. The middle column is marked as a permutation over all 720 orders of the condensed scenario. This figure is a simulation output, see Simulations for the protocol.

Table 1 (PDF 123, printed 108). Four discrete single-neuron local learning rules. Schematic.

Table 2 (PDF 123, printed 108). Competitive learning-rate rules by node class. Schematic.

Some panel values can be read from the confusion matrix panels at 130 dpi. Panel d (shuffled) shows diagonal values of about 97.49 percent for DOTD, 94.78 percent for DOTM, 63.78 percent for EMAD, 90.91 percent for EMAM, 89.72 percent for PRD and 58.51 percent for PRM. These are read from small type and are approximate; the text layer does not contain them.

## Simulations

Shuffled sample presentation (Figure 6, left column; text at PDF 110 and caption at PDF 111). Protocol: Monte Carlo of n = 1000 iterations of training and testing. Reported: per-class performance, mean confusion matrix, F2 count distributions and total weight count distributions. The shuffled panels show the highest per-class performance for DOTD and the lowest for PRM, with EMAD the widest distribution.

Permuted condensed scenarios (Figure 6, middle column). Protocol: all 720 permutations of the condensed lifelong learning scenario, with a single learning block containing one task of one or more classes (PDF 126 defines the condensed scenario). Reported: the same four quantities. The figure shows one value per context in the permuted panels rather than a distribution, consistent with one observation per permutation for the middle column.

Semi-supervised experiment (Figure 6, right column). Protocol: Monte Carlo of n = 1000 iterations in which 80 percent of samples are provided with labels and the remainder without labels, with final performance tested afterwards. Reported: the same four quantities.

Randomized sampling experiment (Section 4.1), permuted condensed (Section 4.3) and semi-supervised (Section 4.4) are the three experiments the text names as producing the Figure 6 statistics (PDF 110). Experiments 4.2 and 4.3 are named as the condensed scenarios. The text gives no further numbers for them on these pages.

No DeepART simulation is reported in these pages.

## Claims, predictions, limits

The authors claim the following on these pages. DOTD and DOTM lack the clear feature-space continuity of the other contexts, and the authors take this varying granularity to explain the high number of DDVFA prototypes needed for them (PDF 110). Performance converges whether samples are shuffled or presented sequentially in the condensed scenario (PDF 110). Category representations are largely bimodal in the condensed scenarios (PDF 110). Backpropagation has three flaws: sample efficiency, explainability and catastrophic forgetting (PDF 119). ART avoids catastrophic forgetting through resonant dynamics but suffers category proliferation and is not designed for deep hierarchies (PDF 120 and 122). DeepART is a primer on swapping deeper networks for other ART models while keeping ART properties (PDF 119 to 120). The abstract and introduction also claim that DeepART gives a significant performance boost, reduces category proliferation and scales better than comparable ART methods on high-dimensional data (PDF 118, 120); the segment gives no result for these claims.

The authors state the following limits. Overlap between EMAD and EMAM causes confusion, and lighting variation is not separated by the feature extractor (PDF 110). The DOTD and DOTM contexts lack the clear continuity of the other contexts, and the authors attribute their high prototype counts to that (PDF 110). The introduction says the method is evaluated in lifelong settings with lifelong meta-metrics (PDF 120); it gives no result for it on these pages.

No predictions are stated on these pages beyond the DDVFA continuity argument.

## Relations

The text says DeepART builds on or contrasts with the following, cited as printed.

It builds on ART: Grossberg (1964, 1980, 2013), Carpenter and Grossberg (1988, 1993), Brito da Silva et al. (2019a), Petrenko and Wunsch (2022), Carpenter (1997), and the complement-coding and distributed dual vigilance work of Brito da Silva et al. (2019a, 2020, 2019b). The abstract names a Fuzzy ARTMAP module (printed 103); the Carpenter et al. (1992) entry is in the reference list but is not cited in the text on these pages. The segment does not say that DeepART builds on DDVFA, the clustering method of the earlier chapter whose results are reported on PDF 110 to 111; the abstract names Fuzzy ART and Fuzzy ARTMAP modules instead (PDF 118).

It contrasts with gradient-based deep learning: Goodfellow et al. (2016a, b), LeCun et al. (2015), Haykin (2009), Demuth et al. (2014), Werbos (1974, 1994), and the backpropagation critique of Grossberg (2020) and Kudithipudi et al. (2022).

It extends local Hebbian and competitive learning: Amato et al. (2019), Bahroun et al. (2017), Journe et al. (2023), Miconi (2021), Lagani (2020), Lagani et al. (2020, 2022), Krotov and Hopfield (2019), Talloen et al. (2020) and Amit (2019), and the unsupervised Hebb and Oja rules, which Table 1 lists.

It works within lifelong learning: Chen and Liu (2018), Chen et al. (2016), New et al. (2022), Nguyen (2022a,b), Baker et al. (2023), Parisi et al. (2019), and the techniques of Kirkpatrick et al. (2017), Shin et al. (2017), Rebuffi et al. (2017), Li and Hoiem (2018), De Lange and Tuytelaars (2021), Hayes and Kanan (2020), Aljundi et al. (2018), Goodfellow et al. (2015), and Lomonaco et al. (2021).

## Forward and backward references

Symbols defined in these pages and used later: eta (Table 1), sigma (Table 2 and the McCulloch-Pitts model), beta_j and J (Table 2), h_Jj (Table 2), and f* and phi (section 2.2). The abstract says local weight update rules are derived for fully connected and convolutional layers (PDF 118), and the introduction says the method is derived in the space of deep Hebbian learning (PDF 120). The segment does not say which Table 1 or Table 2 rule those derivations start from, so a link between the tables and the later derivations is not established here. The symbols-used-later list is a forward pointer only; the later pages are outside the segment and were not checked.

Symbols used here and defined earlier: the DDVFA prototype and the condensed scenario of Experiments 4.2 and 4.3 are referred to on PDF 110 and 111 and are defined in the earlier chapter. That chapter's pages are not in this segment. The full text was not searched for those definitions.

Backward references from later parts: none found on these pages.

## Page log

page_view: PDF p. 109 — printed 94; Figure 5, t-SNE of deep-extracted features for six contexts; caption at foot; no body text.
page_view: PDF p. 110 — printed 95; two paragraphs on feature-space continuity and DDVFA; then the "Experimental Details" heading and paragraphs on Figure 6.
page_view: PDF p. 111 — printed 96; Figure 6, twelve panels in a 4 by 3 grid with caption.
page_view: PDF p. 112 — printed 97; REFERENCES heading, Baker et al. to Carpenter, Grossberg and Rosen; bibliography.
page_view: PDF p. 113 — printed 98; Chen and Liu to Grossberg (2013); bibliography.
page_view: PDF p. 114 — printed 99; Grossberg and Huang to Li and Hoiem; bibliography.
page_view: PDF p. 115 — printed 100; Lin et al. to Ramasesh et al.; bibliography.
page_view: PDF p. 116 — printed 101; Rebuffi et al. to Wang A.; bibliography.
page_view: PDF p. 117 — printed 102; Wang C.-Y. to Yelugam (2023); bibliography, ends mid-page.
page_view: PDF p. 118 — printed 103; chapter III title, authors, affiliations, start of abstract.
page_view: PDF p. 119 — printed 104; abstract end, keywords, section 1 Introduction first two paragraphs.
page_view: PDF p. 120 — printed 105; introduction continued, DeepART contribution paragraph.
page_view: PDF p. 121 — printed 106; section 2 Background and 2.1 Motivation.
page_view: PDF p. 122 — printed 107; section 2.1 continued.
page_view: PDF p. 123 — printed 108; Table 1 and Table 2 with captions.
page_view: PDF p. 124 — printed 109; section 2.2 Deep Hebbian Learning.
page_view: PDF p. 125 — printed 110; end of 2.2 and start of 2.3 Lifelong Machine Learning.
page_view: PDF p. 126 — printed 111; 2.3 continued and start of 2.4 Adaptive Resonance Theory Algorithms.

## Uncertain

Figure 6 values are approximate; panel text is small at 130 dpi, and the diagonal values listed under Figures and tables were read at that resolution. Panel-level claims about which context is widest or lowest are read from the box plots and may be wrong by one rank.

The page-109 Figure 5 colours map to contexts by the legend (DOTD black, DOTM orange, EMAD light blue, EMAM green, PRD yellow, PRM blue). The Figure 5 caption does not state the colour mapping.

Grossberg (1964), Grossberg (2020) and Stephen Grossberg (2021) are cited in the text on printed 104, 105 and 107, and are not in the reference list on PDF 112 to 117 (the list has Grossberg 1980, Grossberg 2013 and Grossberg and Huang 2009). The citations may be in the earlier chapter's list or missing.

The reference list contains printed errors: Brito da Silva 2019a gives "120(xxxx)"; Brito da Silva 2019b repeats authors; da Silva 2022b gives "pp. 1–0"; Goodfellow 2015b has a stray space before the period; Kurakin et al. gives "(c), pp. 1–14" with no journal; Sodhani et al. gives a Neural Networks DOI for a Machine Learning paper. These are reproduced as printed, not corrected.

The DDVFA method and its experiment sections 4.1 to 4.4 are named but not described on these pages. The Figure 6 caption says the right column uses semi-supervised training with 80 percent of samples labelled; the text on printed 95 names the semi-supervised experiment as Section 4.4 without giving the labelled fraction.

The Table 2 caption defines h_Jj as a monotonically decreasing neighbourhood function, but the table does not give its form.

Bibliography pages: PDF 112 to 117.

## Segment check

Counted: 4 Table 1 rules, 4 Table 2 rows across 2 columns (8 cells), the Table 1 caption model and discrete update, and the section 2.2 composition formula. That is 13 displayed or tabulated expressions, all present in the Equations table. Row 8 covers the Softmax and Contrast rows of Table 2 in one line; both are confirmed on the page image (PDF 123). No numbered equations on PDF 109 to 126. Parameter tables: none beyond Tables 1 and 2. Figures: Figure 5 (PDF 109) and Figure 6 (PDF 111), with 12 panels. Printed section headings: 2.2, 2.3, 2.4 (and the Experimental Details heading on PDF 110), all present.

Added: nothing. Every item counted has a row or a section entry.

Corrected: Shuffled confusion diagonal for EMAD from 61.78 to 63.78 percent, and for PRM from 58.54 to 58.51 percent (PDF 111, panel d). Relations: "It builds on fuzzy ARTMAP through the Carpenter et al. (1992) reference" replaced by a statement that the abstract names a Fuzzy ARTMAP module and that the 1992 entry is not cited in the segment text.

Checked against the page image (about 20 items): Table 1 four rules and caption (PDF 123); Table 2 four rows, both columns, including the minus sign on the contrast row (PDF 123); Figure 6 twelve panels, grid layout and captions, including n = 1000 and 80 percent labelled (PDF 111); the shuffled diagonal values for all six contexts (PDF 111); Figure 5 colour-to-context mapping and 0 to 1 axes (PDF 109); section 2.2 composition formula (PDF 124); the Figure 6 per-class statement that PRM is lowest and EMAD widest (PDF 111, panel a); the permuted panels showing one value per context (PDF 111, panels b, e, h, k).

Not verified: the reference list entries (PDF 112 to 117) were checked only for the Grossberg citations named in Uncertain. The Figure 6 caption and the confusion-matrix values are now read from the image, so they carry the same approximation limit as before at 200 dpi.
