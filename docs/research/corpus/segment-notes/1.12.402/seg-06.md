# Lifelong Machine Learning With Adaptive Resonance Theory: segment 6 of 10 (PDF pp. 91 to 108)

## Scope

PDF pages 91 to 108, printed pages 76 to 93. Printed page = PDF page minus 15.

Sections on these pages, as printed:
- 3.4 (text only, continued from p. 75; heading on earlier page)
- 3.5. REPRODUCIBILITY (p. 77)
- 4. RESULTS (p. 78)
- 4.1. RANDOMIZED SAMPLING (p. 79)
- 4.2. LIFELONG LEARNING CONDENSED SCENARIO (p. 80)
- 4.3. LIFELONG LEARNING SCENARIO PERMUTATIONS (p. 84)
- 4.4. SEMI-SUPERVISED TRAINING (p. 85)
- 5. CONCLUSION (p. 87)
- 6. ACKNOWLEDGEMENTS (p. 88)
- APPENDIX: COMPARISON WITH EXISTING METHODS (p. 89)
- DATA BALANCE (p. 92)
- FEATURE SPACE (p. 93)

Bibliography: none of these pages. The references begin after this segment (the appendix ends on p. 93 with a Figure 5 mention and no figure on the page).

This part gives the deep-feature context recognition method (a pretrained YOLOv10 feature extractor, Z-score and sigmoid preprocessing, then DDVFA clustering), the hyperparameter choice, and four experiments on a six-context dataset: shuffled samples, a condensed lifelong scenario, all 720 context permutations of that scenario, and semi-supervised training. It reports L2 metrics (PM, FTR, BTR) for each, a class-balance check (Shannon equitability), and an appendix comparison of the method, adapted as DFCCR with a ResNet-18 extractor, against continual learning baselines on Split MNIST.

## Content by section

**3.4 end and 3.5 Reproducibility (pp. 76 to 77).** Features come from YOLOv10 (COCO-pretrained, cited Lin et al. 2014) at layer 103, giving a 128-dimensional vector per image after spatial averaging. Z-score statistics come from training data only. Eq. 1 applies a sigmoid limiter with scale c. Supervised labels are mapped onto F2 nodes in the manner of Simplified Fuzzy ARTMAP (Brito da Silva et al. 2019a; Carpenter et al. 1992), with match tracking on label mismatch. Without labels, new F2 nodes are new categories. At evaluation, the best-matching unit is reported when no node matches. Hyperparameters came from a coarse sweep over DDVFA vigilance, gamma-normalized FuzzyART kernel width, linkage, sigmoid scale and feature layer (Table 3). The text says the whole algorithm is O(n log n) in the number of weights n, and cites Brito da Silva et al. (2020) for node-proliferation trade-offs. Experiments run in the AdaptiveResonance.jl Julia package (Petrenko and Wunsch 2022a) with L2 metrics from the l2logger and l2metrics Python packages (Nguyen 2022a,b). The text cites "Table 5" for the hyperparameter summary, but the table that holds them is Table 3 on p. 77.

**4 Results (p. 78).** Lists four configurations: randomized sampling (4.1), condensed lifelong scenario (4.2), permuted lifelong scenarios (4.3), semi-supervised training (4.4). Figure 2 shows box-and-violin test distributions for experiments 1, 3 and 4. Figure 6 in the appendix (not on these pages) holds per-class detail.

**4.1 Randomized sampling (pp. 79 to 80).** Shuffled single-pass training, Monte Carlo n = 1000 (Figure 2a). Reports per-context accuracy, F2 node counts and total weight counts (Figure 6a, 6g, 6j, which are not on these pages). DOTD and DOTM are recognized well but use more weights. EMAD and EMAM are mutually confused, EMAD most. PRD is confused with PRM, not the reverse. The text reads PRD and PRM as having an inverse relation between weight density and performance.

**4.2 Lifelong learning condensed scenario (pp. 80 to 83).** Each context's samples are presented in recorded order as one learning block, with evaluation blocks between (Figure 3). Near one-shot learning of EMAD is reported. Introducing EMAM sharply reduces EMAD accuracy. Forward and backward ratios come from the L2 tools in New et al. (2022) and Nguyen (2022a,b). Table 4 gives the final values: performance PM -0.927, FTR 1.000, BTR 0.989; activation PM 0.819, FTR 1.657, BTR 1.006; match PM 0.692, FTR 1.542, BTR 1.006. The text says the ratios are generally positive, and that ART dynamics guarantee increased recognition of prior classes when separated categories are learned (citing Brito da Silva et al. 2019a). The text calls the performance PM the one exception.

**4.3 Permutations (pp. 83 to 85).** All 720 orderings of six contexts. The authors report less variation than random order, bimodal representation volumes for the EMAD and EMAM pair, and order-invariant performance. Table 5 gives mean ± variance over permutations: performance PM -0.552 ± 0.063, FTR 1.000 ± 0.000, BTR 0.993 ± 0.000; activation PM 0.857 ± 0.328, FTR 1.390 ± 0.034, BTR 1.008 ± 0.000; match PM 0.866 ± 0.449, FTR 1.355 ± 0.018, BTR 1.009 ± 0.000.

**4.4 Semi-supervised (pp. 85 to 87).** Supervised training on a random 80% of the training split, single pass, then unsupervised training on the other 20%. New categories created during unsupervised learning are scored as errors. Figure 4 shows per-context accuracy change. DOTD and DOTM change least. Losses are attributed to sparse representations splitting unlabeled samples into new categories. The text says categories only gain from more confidently assigned samples.

**5 Conclusion (pp. 87 to 88).** Restates that context recognition must itself have L2 properties; that the method is viable on deep features; that it is robust to order; that complexity is O(n log n) in DDVFA weights, with edge computing as the stated target.

**6 Acknowledgements (p. 88).** AFRL and DARPA/MTO (Contract FA8650-18-C-7831), Army Research Laboratory (W911NF-22-2-0209), Missouri S&T Finley Endowment and Kummer Institute, NSF Award 2420248 (EAGER).

**Appendix: Comparison with existing methods (pp. 89 to 91).** Argues that direct comparison is ill-posed and adapts the method as DFCCR: a frozen ResNet-18 (He et al. 2015) feature extractor, the same averaging, Z-score and sigmoid stages, and DDVFA, run in the Avalanche framework (Lomonaco et al. 2021) as a streaming learner without replay. Table 6 (p. 90) gives class-incremental Split MNIST top-1 results: DFCCR 0.74 (single run), iCaRL 0.84 (Rebuffi et al. 2017), GR 0.75 (Shin et al. 2017), LwF 0.23 (Li and Hoiem 2018), CoPE 0.94 (De Lange and Tuytelaars 2021). Caveats on p. 91 cover ordering schemes, the class-incremental label being insufficient, and unreported Avalanche metrics. The text contrasts DFCCR with de-novo deep methods, and names DSLDA (not cited on these pages) and CoPE as parallel approaches.

**Data balance (p. 92).** Shannon Diversity Index H (Eq. 2) and Shannon Equitability Index E_H (Eqs. 3, 4), cited to Pielou (1966), as a balance measure for the dataset. Table 7 (p. 93) gives train H = 1.786893, E_H = 0.997284; test H = 1.788091, E_H = 0.997952.

**Feature space (p. 93).** States that Figure 5 (t-SNE of the feature-averaged representation) is the viability check for online clustering. The figure is not on these pages; the page text only names it.

## Architecture and mechanisms

- YOLOv10 feature extractor, layer 103, 128 channels, spatially averaged per image (p. 76, PDF 91).
- Z-score preprocessing with training-set statistics only (p. 76).
- Sigmoid limiter s(x) = c / (1 + e^-x) before complement coding (p. 76, Eq. 1).
- DDVFA clustering, with a lower-bound and an upper-bound vigilance (rho_lb, rho_ub), a gamma-normalized FuzzyART kernel width, and a match/activation linkage method (p. 77, Table 3). The text does not define DDVFA on these pages.
- Simplified Fuzzy ARTMAP label mapping onto F2 nodes, with match tracking on label mismatch (p. 76).
- Unlabeled operation: new F2 nodes start as new categories (p. 76).
- Winner-take-all selection, with best-matching-unit output on complete mismatch (p. 76, p. 82).
- Hierarchical and multimodal ART module (named in the conclusion, p. 87).
- Frozen ResNet-18 extractor in the appendix comparison (p. 89).

## Equations

| Label as printed | What it defines | Transcribed from image | Variables | PDF page |
|---|---|---|---|---|
| (1) | Sigmoid limiter for complement-coding input | s(x) = c (1 / (1 + e^(-x))) | s: limited feature; x: z-scored feature; c: scale (2.0 in Table 3) | 91 |
| (2) | Shannon Diversity Index H of the sample counts | H = [n log(n) - sum_{i=1}^{k} f_i log f_i] / n | n: total samples; k: categories; f_i: count of category i | 107 |
| (3) | Shannon Equitability Index E_H from H | E_H = H / log k | H: Eq. 2; k: categories | 107 |
| (4) | Shannon Equitability Index as entropy of frequencies | E_H = - [sum_{i=1}^{k} p(x_i) log p(x_i)] / log(k) | p(x_i): sample proportion of category i; k: categories | 108 |

Eq. 4 is the same quantity as Eq. 2 and 3 with p_i = f_i / n. The text does not show that step.

## Parameters

| Symbol | Value | Units | Page (printed) | Where used |
|---|---|---|---|---|
| Feature dimension | 128 | channels | 76 | Averaged YOLOv10 layer 103 output (Sec. 3.4) |
| Feature layer | 103 | layer index | 76, 77 | YOLOv10 extraction (Table 3) |
| c | 2.0 | none | 77 | Sigmoid scale, Eq. 1 (Table 3) |
| rho_lb | 0.45 | none | 77 | DDVFA lower-bound vigilance (Table 3) |
| rho_ub | 0.7 | none | 77 | DDVFA upper-bound vigilance (Table 3) |
| gamma | 5.0 | none | 77 | DDVFA kernel width (Table 3) |
| Linkage method | single | none | 77 | DDVFA match/activation linkage (Table 3) |
| Training split for supervised stage | 80 | % | 79, 85 | Exp. 4.4 supervised portion |
| Unsupervised split | 20 | % | 79, 85 | Exp. 4.4 remainder |
| Monte Carlo iterations | 1000 | runs | 78 | Exp. 4.1, Figure 2a |
| Context permutations | 6! = 720 | orderings | 78, 84 | Exp. 4.3 |
| Number of contexts | 6 | categories | 84 | Exp. 4.3 "all six contexts" (DOTD, DOTM, EMAD, EMAM, PRD, PRM, per Figs. 2 to 4) |
| Shannon Diversity Index, train | 1.786893 | nats | 93 | Table 7 |
| Shannon Diversity Index, test | 1.788091 | nats | 93 | Table 7 |
| Shannon Equitability Index, train | 0.997284 | none | 93 | Table 7 |
| Shannon Equitability Index, test | 0.997952 | none | 93 | Table 7 |
| Exp. 4.2 metrics | PM -0.927, FTR 1.000, BTR 0.989 (performance) | ratios | 83 | Table 4 |
| Exp. 4.2 activation | PM 0.819, FTR 1.657, BTR 1.006 | ratios | 83 | Table 4 |
| Exp. 4.2 match | PM 0.692, FTR 1.542, BTR 1.006 | ratios | 83 | Table 4 |
| Exp. 4.3 performance | PM -0.552 ± 0.063, FTR 1.000 ± 0.000, BTR 0.993 ± 0.000 | ratios | 85 | Table 5 |
| Exp. 4.3 activation | PM 0.857 ± 0.328, FTR 1.390 ± 0.034, BTR 1.008 ± 0.000 | ratios | 85 | Table 5 |
| Exp. 4.3 match | PM 0.866 ± 0.449, FTR 1.355 ± 0.018, BTR 1.009 ± 0.000 | ratios | 85 | Table 5 |
| DFCCR, Split MNIST | Class-incremental top-1: DFCCR 0.74, iCaRL 0.84, GR 0.75, LwF 0.23, CoPE 0.94 | accuracy | 90 | Table 6 |
| Feature extractor, appendix | ResNet-18, ImageNet-1K | none | 89, 91 | DFCCR comparison |
| Complexity | O(n log n) | none | 77, 88 | n = number of weights |

Table 3 values are transcribed in full above. Table 4, 5, 6 and 7 values are transcribed in full above.

## Figures and tables

- Table 3 (p. 77): DDVFA, sigmoid and YOLOv10 hyperparameter choice (values above).
- Figure 2 (p. 78): three box-and-violin plots of testing accuracy per context. (a) shuffled, n = 1000 runs; (b) permuted contexts, 720 orders; (c) semi-supervised after 80% supervised training and 20% unsupervised training. Data from simulation.
- Figure 3 (p. 81): one condensed lifelong learning scenario, testing accuracy per context across learning and evaluation blocks. Simulation, one run.
- Table 4 (p. 83): final L2 metrics for the condensed scenario. Simulation output.
- Table 5 (p. 85): mean ± variance of L2 metrics across 720 permutations. Simulation output.
- Figure 4 (p. 86): difference box and violin plot of accuracy before and after unsupervised training, per context. Simulation, semi-supervised.
- Table 6 (p. 90): Split MNIST class-incremental results, with the DFCCR row from one run. The text does not say where the baseline values come from.
- Table 7 (p. 93): Shannon indices for the train and test splits. Data.
- Figure 5 is named on p. 93 (t-SNE of feature-averaged representation) but not on these pages.
- Figure 6 is named on pp. 79, 84, 80 and the appendix, but not on these pages.

## Simulations

1. Randomized sampling (4.1, pp. 79 to 80). Protocol: per-sample single pass, shuffled order, Monte Carlo n = 1000. Reports final per-context accuracy and F2 count and weight count distributions. The figures for weights and F2 counts are in Figure 6 (not on these pages). Numerical values are not given in the text.
2. Condensed lifelong scenario (4.2, pp. 80 to 83). Protocol: contexts presented one at a time as learning blocks, with evaluation blocks between. Reports PM/FTR/BTR in Table 4, plus the curves in Figure 3.
3. Permuted scenarios (4.3, pp. 83 to 85). Protocol: all 720 orders of the 4.2 scenario. Reports Table 5 mean ± variance, and the distributions in Figure 6 (not on these pages).
4. Semi-supervised (4.4, pp. 85 to 87). Protocol: 80% supervised single pass, then 20% unsupervised. Accuracy change reported in Figure 4. New categories count as errors.
5. Appendix DFCCR benchmark (pp. 89 to 91). Protocol: DFCCR in Avalanche, class-incremental Split MNIST, one run, ResNet-18 extractor. Top-1 in Table 6.

## Claims, predictions, limits

Stated by the authors on these pages:
- Context recognition is needed as a modulatory signal in a lifelong learner, and must itself have L2 properties (p. 87).
- The method learns sequential contexts without catastrophic forgetting, and is robust to context order (pp. 84, 87 to 88).
- Performance maintenance for classification is negative (-0.927 and -0.552), which the authors tie to EMAD and EMAM confusion (pp. 83 to 84). Other L2 metrics are positive.
- Complexity O(n log n) in weights makes embedded and edge deployment plausible (p. 88).
- The authors report the dataset as balanced (SEI 0.997) and say this gives confidence in using it for the multi-classification experiments (p. 93). They do not tie it to the results.
- Limits stated: no direct comparison to existing methods; the DFCCR adaptation differs in extractor and scenario; L2 metrics are not standardized across the compared methods; single-object classification does not test the multi-object design (pp. 89 to 91).
- Limits stated for the 4.4 result: new categories created in unsupervised mode can lower accuracy on sparse classes (p. 87).

## Relations

- Simplified Fuzzy ARTMAP (Brito da Silva et al. 2019a; Carpenter et al. 1992): label mapping.
- DDVFA and FuzzyART (Brito da Silva et al. 2019a, 2020): the clustering module, with the node-proliferation trade-off cited to Brito da Silva et al. (2020).
- AdaptiveResonance.jl (Petrenko and Wunsch 2022a; Petrenko 2023): implementation.
- L2 logger and metrics (Nguyen 2022a,b; New et al. 2022; Lomonaco et al. 2021): metric tools.
- YOLOv10 on COCO (Lin et al. 2014): feature extractor.
- Appendix: ResNet-18 (He et al. 2015); Avalanche (Lomonaco et al. 2021); DFCCR is the method of this paper, adapted. Baselines iCaRL (Rebuffi et al. 2017), GR (Shin et al. 2017), LwF (Li and Hoiem 2018), CoPE (De Lange and Tuytelaars 2021). DSLDA is named without a citation on these pages.
- Shannon indices (Pielou 1966).
- Text contrasts DFCCR with de-novo deep learning and with weight-regularization methods (p. 92).

## Forward and backward references

- Eq. 1 uses c, set to 2.0 in Table 3 (p. 77). The text describes limiting to (0, 1). With c = 2.0 the output range is (0, 2). See Uncertain.
- "Table 5" cited on p. 77 for the hyperparameters. The hyperparameter table is Table 3 on p. 77; Table 5 on p. 85 is the permutation statistics. Likely a cross-reference error in the printed text.
- Figure 6 is cited on pp. 79 and 84 and holds per-class performance, confusion, F2 and weight distributions. It is in the appendix portion not on these pages (location not found in the segment text; the full text at 1.12.402.md would hold it).
- Section 3.4 (the context recognition algorithm and its hyperparameter sweep) is cited on p. 90 for "as outlined in Section 3.4". Its heading is on a page before this segment.
- Eq. 1 is the input stage of the method; the experiments on pp. 79 to 87 all use the features it limits. The text does not name a later part that depends on this segment.
- The L2 metrics (PM, FTR, BTR) are defined on pp. 82 to 83 by reference to New et al. (2022) and Nguyen (2022a,b); details are in those citations.

## Page log

page_view: PDF p. 91 — printed p. 76: end of 3.4 text, Eq. 1 sigmoid limiter, supervised label mapping, hyperparameter sweep text, O(n log n) claim
page_view: PDF p. 92 — printed p. 77: Table 3 (DDVFA, sigmoid, YOLOv10 hyperparameters), 3.5 Reproducibility
page_view: PDF p. 93 — printed p. 78: Figure 2 (a) shuffled, (b) permuted, (c) semi-supervised box and violin plots; Section 4 Results overview
page_view: PDF p. 94 — printed p. 79: Results list of four experiments; 4.1 Randomized Sampling opening
page_view: PDF p. 95 — printed p. 80: 4.1 weights and F2 discussion; 4.2 Lifelong Learning Condensed Scenario opening
page_view: PDF p. 96 — printed p. 81: Figure 3 (single lifelong learning scenario plot, six contexts); 4.2 text
page_view: PDF p. 97 — printed p. 82: 4.2 continued, EMAD/EMAM confusion and PRD/PRM; L2 metric definitions
page_view: PDF p. 98 — printed p. 83: Table 4 (final L2 metrics, condensed scenario); 4.2 interpretation
page_view: PDF p. 99 — printed p. 84: 4.2 conclusion; 4.3 Permutations opening
page_view: PDF p. 100 — printed p. 85: Table 5 (L2 mean ± variance over permutations); 4.4 Semi-Supervised opening
page_view: PDF p. 101 — printed p. 86: Figure 4 (difference box and violin plot before and after unsupervised learning)
page_view: PDF p. 102 — printed p. 87: 4.4 discussion; 5 Conclusion opening
page_view: PDF p. 103 — printed p. 88: Conclusion continued; 6 Acknowledgements
page_view: PDF p. 104 — printed p. 89: Appendix heading, Comparison with Existing Methods (DFCCR setup)
page_view: PDF p. 105 — printed p. 90: Table 6 (Split MNIST class-incremental benchmark comparison); appendix text
page_view: PDF p. 106 — printed p. 91: appendix caveats on reproducibility and DFCCR results
page_view: PDF p. 107 — printed p. 92: end of appendix text; Data Balance; Eq. 2 and Eq. 3
page_view: PDF p. 108 — printed p. 93: Table 7 (Shannon indices, train and test), Eq. 4, Feature Space opening

## Uncertain

- Eq. 1 scale. The text says the limiter confines features to (0, 1), but the equation with c = 2.0 maps to (0, 2). Either c or the stated range is wrong in print. The note records both and does not choose.
- BTR sign. On p. 82 the text says "a BTR > 0 indicates a relative improvement" and then "whereas a BTR > 0 indicates a relative penalty". The second should be BTR < 0. Printed as is.
- Table 4 BTR for performance is 0.989, below 1, while the text calls the BTR ratios positive. Read as printed; the sign convention used by Nguyen (2022a,b) is not on these pages.
- p. 82 repeats the sentence about EMAM suffering after EMAD and the PRD/PRM inverse twice in consecutive lines. Printed twice.
- Section 4.2 says "these results hold true for every L2 metric aside from" the performance PM. Table 4 shows PM -0.927 for performance, consistent with that.
- Figure 5 (t-SNE) and Figure 6 (appendix detail) are referenced but not on these pages. Not described from this segment.
- Hyperparameter cross-reference: "Table 5" on p. 77 points to the permutation table, not the hyperparameter table (Table 3). Printed as is.
- Equation 4 is written as a restatement of Eq. 2 and 3 with p_i. The text does not give the substitution. Not verified against an extra equation on the page.
- "Two further confounding cases" on p. 82 appear as one sentence stated twice.
- Bibliography: no references on these pages. The `bibliography_pages` field is empty for this segment.

## Segment check

Counted on the page images (PDF pp. 91 to 108). Equations: four numbered, (1) on p. 76, (2) and (3) on p. 92, (4) on p. 93; all four have rows. Parameter tables: Tables 3 to 7 on pp. 77, 83, 85, 90 and 93; all have rows. Figures on these pages: Figures 2, 3 and 4 on pp. 78, 81 and 86; all described. Figure 5 and Figure 6 are named but not printed here. Printed section headings: 3.5, 4, 4.1 to 4.4, 5, 6, Appendix, Data Balance and Feature Space; all in the scope list. Added nothing: the segment had no equation, table or figure without a row.

Checked against the page images: Eq. 1, Eqs. 2 to 4 (every term, sign, index and the log base), Table 3 (rho_lb 0.45, rho_ub 0.7, gamma 5.0, single linkage, c 2.0, layer 103), Table 4 (nine values), Table 5 (nine mean ± variance values), Table 6 (five benchmark values), Table 7 (four index values), Figure 2 (three panels), Figure 3 (six classes in the legend), and Figure 4. That is more than fifteen items. The O(n log n) claim and the 80/20 split were read from the text layer, not the image.

Corrected (old to new):
- Scope list, 4.3 heading page: p. 83 to p. 84 (the heading sits on printed p. 84, PDF p. 99).
- Parameters table, complexity page: 77, 87 to 77, 88 (the conclusion sentence is on printed p. 88, PDF p. 103).
- Figure 4 description: "difference and violin plot" to "difference box and violin plot" (the figure draws a box inside each violin).

Not verified by image: the page log entries for PDF pp. 94, 95, 97, 99, 102, 104 and 106, which were not rendered in this check. The "Uncertain" items (Eq. 1 scale against the stated (0, 1) range, the BTR sign on p. 82, the repeated sentences on p. 82) are printed text and were confirmed in the text layer, not in the image.
