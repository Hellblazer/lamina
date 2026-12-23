# Segment 3 of 10: PDF pages 37 to 54 (printed pp. 22 to 39)

Tumbler 1.12.402. Source: Petrenko, "Lifelong Machine Learning With Adaptive Resonance Theory" (Missouri S&T dissertation, 2024/2025 spring release). The printed page is PDF page minus 15.

## Scope

PDF pp. 37 to 54, printed pp. 22 to 39. Section headings as printed:

- 3.1.5 Dual-Vigilance and Distributed Dual-Vigilance START (continued from p. 23): PDF 39 to 41.
- 3.1.6 Supervised Variants: PDF 40.
- 3.1.7 Summary of START Variants: PDF 40 to 41.
- 3.1.8 Comparison of START Variants: PDF 42.
- 3.1.9 Comparison with Existing Methods: PDF 45.
- 4 Evaluation: PDF 45.
- 4.1 Software Implementation: PDF 45 to 46.
- 4.2 Benchmark Datasets: PDF 46 to 47.
- 4.3 Charcot-Marie-Tooth Disease Dataset: PDF 47 to 49.
- 4.4 Cluster Feature Means and Heat Maps: PDF 49.
- 4.5 SHAP Values: PDF 51.
- 5 Results: PDF 51.
- 5.1 Selection of Cluster Configuration for the CMT Dataset: PDF 51 to 52.
- 5.2 Cluster Characterization by Feature Composition Analysis: PDF 51 to 52.
- 5.3 Identifying Features that Contributed the Most to Cluster Configuration: PDF 52.

Algorithms 1 (PDF 37), 2 (PDF 38) and 3 (PDF 43) are set as float blocks and counted as sections only where they introduce content. Bibliography: none of these 18 pages is bibliography. The references begin after the appendices, outside this segment.

This part introduces the variants of the START algorithm for clustering symbolic data with a context-free grammar: the core START rule, dual-vigilance DV-START, distributed dual-vigilance DDV-START, and their supervised Simplified STARTMAP forms. It then compares them with Gram-ART and Cascade ARTMAP, describes the software and benchmark datasets, and reports a single-pass clustering of a constructed Charcot-Marie-Tooth (CMT) dataset with a vigilance sweep (Section 5.1) and a SHAP analysis (Section 5.3).

## Content by section

- 3.1.5 (PDF 39 to 41). Dual vigilance has two thresholds, rho_ub and rho_lb, following DVFA (Brito da Silva et al. 2019b). The text states three cases: M_J above rho_ub updates the winning category; rho_ub above M_J above rho_lb creates a new category in the same cluster; M_J below rho_lb starts a new cluster. DDV-START extends this to global nodes that are themselves START modules and local nodes that are ProtoNode prototypes, compared by HAC linkage functions (Table 4, PDF 41). The text notes the centroid linkage of DDVFA is excluded.
- 3.1.6 Supervised Variants (PDF 40). ARTMAP and a simplified FuzzyARTMAP (Kasuba 1993) are used to map internal category labels to supervised labels, giving Simplified STARTMAP names. Algorithm 3 (PDF 43) gives the procedure. The text says START is unsupervised but uses these modifications for the supervised benchmarks of Section 4.2.
- 3.1.7 Summary (PDF 40 to 41). Lists the three unsupervised variants START, DV-START, DDV-START. Table 5 (PDF 44) gives the six variants, three unsupervised and three supervised.
- 3.1.8 Comparison (PDF 42 to 43, text on PDF 42 and 44). Each variant trades off granularity against computational and memory cost. Dual-vigilance has two hyperparameters where START has one. DDV-START can capture arbitrary cluster shapes but risks prototype proliferation. START suits globular clusters. Variant choice depends on whether supervised labels exist and on prior knowledge of the data statistics.
- 3.1.9 Comparison with Existing Methods (PDF 45). Gram-ART is the nearest precursor: the text calls it the first and only ART-based categorical clustering algorithm before START; the design differences are in the Supplementary Material. Cascade ARTMAP (Tan 1997) handles symbolic if-then rules rather than variable-length categorical statements.
- 4.1 Software (PDF 45 to 46). START is implemented in Julia (Bezanson et al. 2017), with Lerche.jl parsers (Hester and Shinan 2021), AdaptiveResonance.jl (Petrenko and Wunsch 2022a), the Python SHAP library (Lundberg et al. 2020), Orange (Demsar et al. 2013) and IBM SPSS. Each experiment runs serially on a Ryzen 9 3950X; the hyperparameter sweeps ran in parallel on a university computing cluster. Small vigilance values take minutes, large ones seconds.
- 4.2 Benchmarks (PDF 46 to 47). Gram-ART was verified on a discretized UCI Iris, UCI Mushroom and UCI Unix User dataset (Fisher 1988; Lane; Meuth 2007). START is evaluated on real-valued clustering benchmarks (Franti and Sieranoja 2018; Ilc 2013), the categorical UCI Mushroom dataset, and a categorical lung cancer dataset (Ahmad and Mayya 2020). Real-valued features are range-normalized and binned into terminal symbols. Results are in the Supplementary Material, not on these pages.
- 4.3 CMT dataset (PDF 47 to 49). CMT is described as one of the most common neurogenetic diseases, prevalence 1 in 2500 (Rossor et al. 2013). The authors started from 81 OMIM variants, drew on OMIM (Amberger et al. 2019), HPO (Robinson 2012; Robinson et al. 2015), UniProtKB (The UniProt Consortium 2023) and HPRD (Keshava Prasad et al. 2009; Kohler et al. 2021), and built a flat file of 81 rows and 17 columns. Table 6 (PDF 48) gives each feature's type, format, length and multi-category flag. Each row is read as a variable-length statement and parsed into a tree whose grammar is inferred from the data. Example productions are in Appendix 7.
- 4.4 Heat maps (PDF 49). Cluster membership (1 to 9) is one-hot encoded for multi-category fields. SPSS AGGREGATE gives cluster means. Categorical features are shown as raw means and numerical features as means normalized to [0, 1].
- 4.5 SHAP (PDF 51). A HistGradientBoostingClassifier (scikit-learn) is fitted to the cluster labels on the flattened feature array, and shap.TreeExplainer with shap.summary_plot gives the SHAP summary (Figure 12, not on these pages).
- 5.1 Cluster selection (PDF 51 to 52). The vigilance rho is swept from 0.0 to 1.0 over shuffled presentation orders (Figure 3). rho = 0.6 is chosen to minimize the largest cluster and the number of singleton clusters, giving nine clusters (Figure 4).
- 5.2 Feature composition (PDF 51 to 52). Heat maps (Figures 5 to 12, not on these pages) show the clusters differ in inheritance, protein localization, biological process, protein length, molecular weight, domains, phenotype and molecular function. Table 7 (PDF 54) gives a narrative summary per cluster.
- 5.3 SHAP feature ranking (PDF 52). Protein length, chromosome (autosomes 1 to 22, X, Y), mode of inheritance (AR, AD), cell localization (cytoplasm, plasma membrane) and phenotype (hypertonia, auditory, cognitive) contribute most to cluster formation.

## Architecture and mechanisms

- Dual-vigilance START (DV-START): two vigilance thresholds rho_ub and rho_lb, with an internal category-to-cluster map (PDF 39, Algorithm 2 on PDF 38).
- Distributed dual-vigilance START (DDV-START): global nodes are START modules, local nodes are ProtoNode trees; the global match uses a HAC linkage function (PDF 40 to 41).
- Parser and grammar: a context-free grammar with production rules is inferred from the data and seeds a parser, producing a relation parse tree per statement (PDF 49 and Figure 2, PDF 50).
- ProtoNode prototype: a rooted tree; each node holds a PMF over terminal symbols generated by that non-terminal and its descendants (Figure 2a, PDF 50).
- Weight update (defined in Section 3.1.4 at printed p. 20, not on these pages): the PMF at each non-terminal is updated along the tree, weighted by instance count (Figure 2c, PDF 50).
- Supervised label map: many-to-one when labels exist, one-to-one (equivalent to unsupervised) when they do not (PDF 42 to 43).

## Equations

Displayed formulae and pseudocode lines on these pages. No equation on these pages carries a printed number. The printed "Equations (3) and (4)" in the Figure 2 caption refer to the weight update defined on printed p. 20 (PDF 35), outside this segment. The Algorithm lines are pseudocode, listed here because they are the displayed rules of the variants.

| Label as printed | What it defines | Transcription from image | Variables | PDF page |
|---|---|---|---|---|
| Table 4, Single | HAC single linkage, global match/activation | h_i^g = max_j f_j^i | f_j^i: local node match; i global index; j local index | 41 |
| Table 4, Complete | HAC complete linkage | h_i^g = min_j f_j^i | as above | 41 |
| Table 4, Median | HAC median linkage | h_i^g = median_j f_j^i | as above | 41 |
| Table 4, Average | HAC average linkage | h_i^g = (1/k_i) sum_{j=1..k_i} f_j^i | k_i: number of F2 nodes in local module i | 41 |
| Table 4, Weighted | HAC weighted linkage | h_i^g = sum_{j=1..k_i} p_j f_j^i | p_j: sample fraction, see footnote | 41 |
| Table 4 footnote | sample weight | p_j = n_j^i / n_i^g; n_i^g = sum_j n_j^i | n_j^i: instance count of local node j in module i | 41 |
| Alg. 1 line 3 | category activation | T_j <- f_T(x, R_j), for all j in C | x: parsed statement; R_j: prototype; C: categories | 37 |
| Alg. 1 line 4 | winner-take-all choice | J <- argmax_{j in Lambda} T_j | Lambda: active set | 37 |
| Alg. 1 line 5 | match of winner | M <- f_M(x, R_J) | M: match value | 37 |
| Alg. 1 line 6 | vigilance test | if M > rho then update | rho: vigilance | 37 |
| Alg. 1 line 7 | prototype update | R_J <- f_L(x, R_J) | f_L: START update | 37 |
| Alg. 1 lines 9 to 14 | deactivate, continue, or create | Lambda <- Lambda minus {J}; K <- ||C||_1 + 1; R_K <- f_N(x, G) | f_N: new prototype from x and G | 37 |
| Alg. 2 lines 3 to 5 | activation and match, as Alg. 1 | T_j <- f_T(x, R_j); J <- argmax T_j; M <- f_M(x, R_J) | as Alg. 1 | 38 |
| Alg. 2 line 6 | upper vigilance test | if M > rho_ub: update | rho_ub: upper bound | 38 |
| Alg. 2 line 7 | update of winning category | R_J <- f_L(x, R_J) | | 38 |
| Alg. 2 line 8 | lower vigilance test | else if M > rho_lb | rho_lb: lower bound | 38 |
| Alg. 2 lines 9 to 11 | new category in same cluster | K <- ||C||_1 + 1; L_K <- L_J; R_K <- f_N(x, G) | L: cluster labels | 38 |
| Alg. 2 lines 13 to 15 | deactivate and continue search | Lambda <- Lambda minus {J}; goto line 4 if Lambda nonempty | | 38 |
| Alg. 2 lines 17 to 19 | new cluster | K <- ||C||_1 + 1; L_K <- max(L) + 1; R_K <- f_N(x, G) | | 38 |
| DV-START case 1 (Sec. 3.1.5 list item 1) | upper test | M_J > rho_ub: winner updated by START rule | | 39 |
| DV-START case 2 | intermediate test | rho_ub > M_J > rho_lb: new prototype in same cluster | | 39 |
| DV-START case 3 | lower test | rho_lb > M_J: new cluster | | 39 |
| Alg. 3 line 2 | new supervised category index | K <- ||C||_1 + 1 | | 43 |
| Alg. 3 line 3 | new prototype | R_K <- f_N(x, G) | | 43 |
| Alg. 3 line 4 | label map | U_K <- omega | U: label map; omega: supervised label | 43 |
| Alg. 3 line 10 | variant vigilance | V_J = f_V(R, x) | f_V: variant-specific vigilance function | 43 |
| Alg. 3 line 11 | correct-label test | if V_J and (omega in U) then update | | 43 |
| Alg. 3 line 12 | update | f_L(R_J, x) | | 43 |
| Figure 2 caption | PMF shorthand | p(x_1..x_n) = {P(X = x) : x in S} | S: outcome set | 50 |

Equation rows: 29 (6 from Table 4 and its footnote, 6 from Algorithm 1, 7 from Algorithm 2, 3 from the DV-START case list, 6 from Algorithm 3, 1 from the Figure 2 caption).

## Parameters

| Symbol | Value | Units | Page (PDF) | Where used |
|---|---|---|---|---|
| rho (vigilance) | swept 0.0 to 1.0; selected 0.6 | none | 52 (sweep in Fig. 3), 51 (selection text) | CMT clustering, Section 5.1 |
| Clusters in CMT result | 9 | count | 53 (Fig. 4 caption), 51 | Section 5.1 |
| Largest cluster | 4, with 53 members | count | 53 | Figure 4, Table 7 |
| Singleton clusters at rho=0.6 | 2 (clusters 9 and 6) | count | 53 (Fig. 4), 52 (Fig. 3 caption) | Section 5.1 |
| CMT variants (rows) | 81 | count | 47 | Table 6 flat file |
| CMT features (columns) | 17 (7 multi-category) | count | 47 | Table 6 |
| CMT prevalence | 1 in 2500 | population | 47 | Section 4.3 |
| Clustering CPU | Ryzen 9 3950X, single thread | hardware | 46 | Section 4.1 |
| Heat-map normalization | [0, 1] | interval | 49 | Section 4.4 |
| Cluster order on heat map | 7, 9, 8, 2, 1, 6, 5, 3, 4 | ordering | 53 (Fig. 4 caption) | Figure 4 |

Table 6 (PDF 48) lists 18 feature rows in the page image (the text says 17 columns; the table's own rows are features, with the multi-category flag as the last column). Its full row-by-row content is in the page image at PDF 48; the Figures and tables section above gives only its description.

## Figures and tables

- Figure 2 (PDF 50): schematic of a START prototype before and after update on x + y, with the parse tree of x + m * n. Schematic.
- Figure 3 (PDF 52): effect of vigilance rho on number of clusters, maximum cluster size and singletons, 1-sigma bands over Monte Carlo shuffles. Simulation.
- Figure 4 (PDF 53): heat map and dendrogram of the nine CMT clusters at rho=0.6, with variant names. Simulation result.
- Table 4 (PDF 41): HAC linkage functions for distributed dual-vigilance. Schematic.
- Table 5 (PDF 44): six START variants by vigilance formulation and supervision. Schematic.
- Table 6 (PDF 48): CMT flat-file features. Data description.
- Table 7 (PDF 54): cluster summary, process, function, location, domain, inheritance, phenotype plus, for clusters 1 to 9. Data result of the heat maps.
- Algorithms 1 to 3 (PDF 37, 38, 43): listed under equations; they are displayed pseudocode, not figures.

Figures 5 to 12 and Figure 1, Table 1, Table 2, Table 3 are not on these pages.

## Simulations

1. Vigilance sweep (PDF 52, Figure 3). Protocol: CMT dataset, rho varied from 0.0 to 1.0, Monte Carlo over shuffled sample presentation order, 1-sigma bands. Reported: number of clusters rises from about 1 to about 55, maximum cluster size falls from about 81 to about 20, singleton count rises. Choice rho=0.6 gives 9 clusters with 2 singletons.
2. CMT clustering at rho=0.6 (PDF 53, Figure 4 and Table 7). Protocol: single pass, START unsupervised, one-hot features for multi-category fields. Reported: 9 clusters, largest 53 members (cluster 4), singletons 9 and 6.
3. SHAP analysis (PDF 51 to 52, Section 4.5 and 5.3). Protocol: HistGradientBoostingClassifier fitted to cluster labels on the flattened features; shap.TreeExplainer. Reported in text: protein length, chromosome, mode of inheritance, cell localization and phenotype contribute most. The summary plot itself (Figure 12) is not on these pages.

Software runtime (Section 4.1, PDF 46): seconds at large rho, minutes at small rho; not a simulation in the sense above.

## Claims, predictions, limits

- Claims that START handles variable-length categorical statements without a fixed feature count (PDF 42, 45).
- Claims DDV-START captures arbitrary cluster shapes at the cost of prototype proliferation and HAC overhead (PDF 44).
- Claims START is suited to globular clusters with fewer computations (PDF 44).
- Claims the supervised variants are exterior to the weight update and instantiation (PDF 42).
- Stated limits: START is not designed for real-valued data without modification (PDF 46); purely categorical benchmarks are scarce, so evaluation uses caveated mixes (PDF 46).
- Stated limit on the CMT result: 2 singletons at rho=0.6; larger rho gives too many singletons, smaller rho puts too many cases in one cluster (PDF 52, Figure 3 caption).
- The authors state no prediction beyond these pages.

## Relations

- Builds on: Gram-ART (the first ART categorical clustering algorithm before START, PDF 45, with design differences in the Supplementary Material); FuzzyART, DVFA (Brito da Silva et al. 2019b) and DDVFA (Brito da Silva et al. 2020) for dual-vigilance and distributed structure (PDF 39 to 41); the elementary ART algorithm (Brito da Silva et al. 2019a); Simplified FuzzyARTMAP (Kasuba 1993) for the supervised variants (PDF 40, 43).
- Contrasts with: Cascade ARTMAP (Tan 1997), which handles if-then rule knowledge rather than variable-length categorical data (PDF 45).
- Uses in evaluation: Ahmad and Mayya (2020) lung cancer dataset; Fisher (1988), Lane, Meuth (2007) and UCI sets for Gram-ART; Franti and Sieranoja (2018) and Ilc (2013) for real-valued sets (PDF 46 to 47).
- Data sources for CMT: OMIM, HPO, UniProtKB, HPRD (PDF 47).
- Software: Bezanson et al. (2017) Julia; Hester and Shinan (2021) Lerche.jl; Petrenko and Wunsch (2022a) AdaptiveResonance.jl; Lundberg et al. (2020) SHAP; Demsar et al. (2013) Orange (PDF 45 to 46).

## Forward and backward references

- Equations (3) and (4), the START weight update, are defined on printed p. 20 (PDF 35). Full text line 606 to 611 of /private/tmp/claude-501/-Users-hal-hildebrand-git-dyad/bd8b7142-99ce-493a-9bbf-799f22621b7a/scratchpad/corpus/text/1.12.402.md.
- Table 1 (shared START notation, including rho_lb, rho_ub and the weight update function) appears before this segment; the page is not on these pages.
- Section 3.1.3 (START match rule, printed p. 19) and Section 3.1.4 (printed p. 20) define the activation and match functions f_T and f_M used in Algorithm 1 and Algorithm 2; they are not on these pages.
- Figure 2 and Figure 12 and Figures 5 to 12 are cited here and appear in later parts (the figures for clusters and SHAP are referenced in Section 5.2 and 5.3).
- Appendix 7 (example production rules for CMT) is cited at PDF 47; it is in a later segment.
- Later parts are said to depend on this part's clustering and variant choice (Sections 4 and 5, the CMT analysis).

## Page log

page_view: PDF p. 37 — Algorithm 1, START algorithm (printed 22), pseudocode rows 1 to 14.
page_view: PDF p. 38 — Algorithm 2, Dual-Vigilance START, rows 1 to 19 (printed 23).
page_view: PDF p. 39 — DV-START text, three-case vigilance list, start of DDV-START (printed 24).
page_view: PDF p. 40 — text on DDV-START, Section 3.1.6 Supervised Variants (printed 25).
page_view: PDF p. 41 — Table 4, distributed dual-vigilance HAC linkage functions with footnote (printed 26).
page_view: PDF p. 42 — Section 3.1.7 end, Section 3.1.8 Comparison of START Variants (printed 27).
page_view: PDF p. 43 — Algorithm 3, Simplified supervised modification (printed 28).
page_view: PDF p. 44 — Table 5, six START variants; text on mapping and dual-vigilance trade-offs (printed 29).
page_view: PDF p. 45 — Section 3.1.9 and Section 4 Evaluation opening (printed 30).
page_view: PDF p. 46 — Section 4.1 Software Implementation, end of text (printed 31).
page_view: PDF p. 47 — Section 4.2 Benchmark Datasets and Section 4.3 CMT opening (printed 32).
page_view: PDF p. 48 — Table 6, features of the CMT flat file (printed 33).
page_view: PDF p. 49 — Section 4.3 end, Section 4.4 Cluster feature means (printed 34).
page_view: PDF p. 50 — Figure 2, START prototype before and after update, parse tree (printed 35).
page_view: PDF p. 51 — Section 4.5 SHAP values, Section 5 Results, Section 5.1 (printed 36).
page_view: PDF p. 52 — Figure 3, vigilance effect on cluster count; Section 5.3 text (printed 37).
page_view: PDF p. 53 — Figure 4, nine-cluster heat map with variant names (printed 38).
page_view: PDF p. 54 — Table 7, cluster summary (printed 39).

## Uncertain

- The printed page numbers in the page log follow PDF minus 15, checked on each page image.
- Algorithm 2 lines 9 to 11 and 17 to 19 are read from the image; the subscript on L_K and the max operator were legible at 130 dpi and were not re-rendered at 200 dpi.
- The Table 4 footnote and the Figure 2 caption PMF formula were rendered at 200 dpi and read directly.
- Table 6 is described, not transcribed row by row; the page image holds the full table.
- Printed page numbers beyond this segment (Table 1 page, Sections 3.1.3 and 3.1.4) are cited from the text on those pages, not from images read here.

## Segment check

Counted on the page images at 200 dpi: PDF 41 (Table 4), 43 (Algorithm 3), 48 (Table 6), 52 (Figure 3), 53 (Figure 4). Pages 37, 38 and the rest of the segment were checked against the text layer only in this pass; the page log's entries for them stand as the original author's, not as re-checked here.

Equations: 12 rows checked against the image (Table 4 Single, Complete, Median, Average, Weighted and footnote; Algorithm 3 lines 2, 3, 4, 10, 11, 12). All match the note. The note's count of 29 equation rows matches the segment (6 + 6 + 7 + 3 + 6 + 1).

Parameters: 4 checked (rho = 0.6 selection, 9 clusters, largest cluster 53 members, cluster order 7, 9, 8, 2, 1, 6, 5, 3, 4). All match. Singletons at rho = 0.6 are clusters 9 and 6, per the Figure 4 caption, and match.

Figures and tables: Figure 3 (PDF 52) matches: cluster count rises from about 1 to about 55, maximum cluster size falls from about 81 to about 19 at rho 0.94, and the rho = 0.6 line is marked. Figure 4 (PDF 53) matches: nine clusters, cluster 4 the largest, singletons 9 and 6, and the Dejerine-Sottas note. Table 6 (PDF 48) matches: 18 feature rows and 7 multi-category rows, as the note says. The row list is: variant name, variant number, gene name, gene number, protein name, protein number, protein length, protein weight, protein location, protein molecular function, protein biological process, protein class, mode of inheritance, phenotype, phenotype number, chromosome, chromosome location, chromosome location (the table prints this label twice). Multi-category: protein location, molecular function, biological process, protein class, mode of inheritance, phenotype, phenotype number.

Corrections:
- 3.1.9 Comparison with Existing Methods: "Gram-ART (Fisher-style prior ART categorical clustering, ...)" changed to the text's own statement that Gram-ART is the first and only ART-based categorical clustering algorithm before START. "Fisher-style" was not in the document; Fisher (1988) is cited in Section 4.2 for the Iris data only.
- Section 4.3 Table 6 note: "described, not transcribed row by row" is superseded by the row list above.

Added: none beyond the Table 6 row list.
