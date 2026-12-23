# Lifelong Machine Learning With Adaptive Resonance Theory: segment 4 of 10 (PDF pp. 55-72)

## Scope

PDF pages 55 to 72 (printed pages 40 to 57). The pages carry the back half of the START article as it is printed inside the dissertation: the Discussion, the figures of the Charcot–Marie–Tooth (CMT) clustering run, the Appendix, the abbreviation list, and the start of the reference list. The article's supplementary materials URL is printed on p. 52 (https://www.mdpi.com/2078-2489/15/3/125), which places the article in the journal Information, volume 15, issue 3, article 125. Figures 5 to 12 fall on PDF pp. 55 to 61. The Discussion and Conclusions argue that START can cluster symbolic, multi-categorical data without a feature encoding, and they present a single clustering of 81 CMT variants as the demonstration.

Section headings as printed, with PDF and printed pages:

- 6. Discussion (PDF 62, p. 47)
- 6.1 Feasibility of clustering multi-categorical biomedical data with START (PDF 62, p. 47)
- 6.2 Biological interest and plausibility of derived clusters (PDF 63, p. 48)
- 6.3 Limitations (PDF 64 to 66, pp. 49 to 51)
- 6.4 Future work (PDF 66, p. 51)
- 7. Conclusions (PDF 66 to 67, pp. 51 to 52)
- Supplementary (PDF 67, p. 52)
- Author contributions (PDF 67, p. 52)
- Funding; Institutional review; Informed consent; Data availability; Conflicts of interest (PDF 68, p. 53)
- Abbreviations (PDF 68 to 69, pp. 53 to 54)
- Appendix (PDF 69, p. 54)
- Charcot–Marie–Tooth Dataset Grammar (PDF 69 to 70, pp. 54 to 55)
- References (PDF 71 to 72, pp. 56 to 57; continues past this segment)

Seventeen headings in all, six numbered and eleven unnumbered.

## Content by section

Figures 5 to 12 and their captions are discussed under Figures and tables. The text at 6 and 6.1 (PDF 62, pp. 47) claims three features of START for multi-categorical data. It represents categorical values directly as prototype parse trees, with no distance metric or fuzzy membership imposed on the categories. It handles missing fields as unused non-terminal positions, which lowers the match of samples with missing features to prototypes without excluding them. It handles statements of varying length under a grammar, and the paper states that this study covers depth 2 only, because of the data.

6.2 (PDF 63, p. 48) reports the clusters from the run at vigilance ρ = 0.6: nine clusters, cluster 4 the largest with 53 members, clusters 6 and 9 singletons. The authors relate the clusters to the expected CMT phenotypes and inheritance patterns. They say the clusters do not offer a path from protein function, location or process to the neurological phenotype. The SHAP plots (Figure 12) are presented as the explainable-AI account of which features drove cluster formation (Gunning et al. 2019).

6.3 (PDF 64 to 66, pp. 49 to 51) lists limits. (a) The dataset has no ground-truth cluster labels, so the authors cannot measure cluster accuracy on it; they point to the Supplementary Materials for benchmark studies on other datasets, including real-valued data. (b) All features are used as inputs; withholding some as meta-features is left to a separate study. (c) Generalizability is limited by the data format and by the START method. The authors note that clustering models rarely generalize across domains, citing New et al. (2022) on lifelong learning. (d) The choice of ontological granularity, for example for pain, changes what counts as the same phenotype (Raja et al. 2020 on definitions of pain). (e) START clusters symbols directly and has no intermediate feature representation, so datasets with no shared symbols are treated as having no shared features.

6.4 (PDF 66, p. 51) lists future work: clustering triplets derived from knowledge graphs and ontologies; evaluation on large multi-categorical datasets with ground truth; and experiments with features withheld from input and kept as meta-features.

7 (PDF 66 to 67, pp. 51 to 52) introduces START for symbolic data with arbitrary-length statements. It also introduces dual-vigilance and distributed dual-vigilance variants of START, each with a supervised modification. The CMT data demonstrate multi-categorical clustering. The authors describe START as a tool for studying structural relationships between disease variants and for guiding clinical research and drug research.

Supplementary, Author contributions, Funding, Institutional review, Informed consent, Data availability and Conflicts of interest (PDF 67 to 68, pp. 52 to 53) are administrative. Printed statements: funding from the Department of Energy's Kansas City National Security Campus, contract DE-NA0002839; institutional review and informed consent not applicable; OMIM (Hamosh et al. 2005) as the data source; code and data in a version-archived repository, Petrenko (2023); no conflicts of interest. The supplementary items named are Listing S1 (discretized Iris dataset grammar, symbolic binning for START and Gram-ART), Table S1 (hyperparameters per START variant in supervised evaluation) and Table S2 (supervised performance statistics on benchmark datasets). None of the supplementary items are in this segment.

Abbreviations (PDF 68 to 69, pp. 53 to 54) list 17 terms, among them START (symbolic tree ART), DV-START, DDV-START, DVFA, DDVFA, F1 and F2 (the ART input and category layers), BNF, EBNF, CFG, CMT, HAC, L2 and WTA.

Appendix: Charcot–Marie–Tooth Dataset Grammar (PDF 69 to 70, pp. 54 to 55). The appendix says that the CMT table is interpreted as statements from a context-free grammar in EBNF, given as Grammar Listing 1.1. The gene–protein data cover 81 variants with categorical attributes (Table 6). Hierarchically related categories are subsumed; for example, variants of pain symptomology become one phenotype feature. The result is an 81-row flat file with piped multi-valued entries and missing entries. Grammar Listing 1.1 itself is not on these pages; its caption is in section 3 of the full text (text/1.12.402.md, line 546).

References (PDF 71 to 72, pp. 56 to 57). Alphabetical list from Aguilar-Simon et al. (2022) through Carrasco-Ramiro et al. (2017). It includes the ART and ARTMAP line (Carpenter and Grossberg 1987, 1988, 1991; Carpenter et al. 1991a,b, 1992, 1998; Carpenter 1997), the dual-vigilance and distributed dual-vigilance fuzzy ART papers of Brito da Silva et al. (2019b, 2020), the ART survey of Brito da Silva et al. (2019a), and the incremental validity-index papers Brito da Silva et al. (2022a,b). Bibliography pages: 71 and 72.

## Architecture and mechanisms

START, the symbolic tree ART model introduced in this article. Its prototypes are rooted trees whose nodes are non-terminal positions of the grammar; each node holds a probability mass function over the terminal symbols seen at and below that position. That design is stated in section 3 of the article (full_text line 545), not on these pages. ART match and learning rules operate on these trees. Dual-vigilance and distributed dual-vigilance variants and a supervised modification are introduced (PDF 66, p. 51). The vigilance parameter ρ is the ART match threshold (named in §6.2).

No circuit-level architecture is described on these pages. Mechanisms named here are the ART match and learning rules (as applied to prototype trees), missing-field handling by unused non-terminal positions, and grammar-based parsing of statements.

## Equations

No numbered or displayed equations on PDF pp. 55 to 72. The only mathematical notation on these pages is the inline vigilance symbol ρ, with its value (see Parameters), and inline references to Figures 5 to 12. The equation table is therefore empty for this segment. The equations of the START algorithm are in the earlier part of the article, outside these pages.

| Label as printed | What it defines | Equation from image | Variables | PDF page |
|---|---|---|---|---|
| none on these pages | | | | |

## Parameters

| Symbol | Value | Units | Page | Where used |
|---|---|---|---|---|
| ρ (vigilance) | 0.6 | dimensionless | PDF 63 (p. 48); also the Figure 12 caption, PDF 61 (p. 46) | The clustering run that gives nine clusters (Table 7, not on these pages); the SHAP analysis of that run |

The admissible range of ρ, given as (0,1) in the full text, is stated in section 2 of the article (full_text line 469), not on these pages.

Data sizes that are not parameters: 81 CMT variants; 81-row flat file; cluster sizes of 53 (cluster 4), 3 (cluster 2), and one case each for clusters 6 and 9 (PDF 59 caption, PDF 63 text).

## Figures and tables

- Figure 5 (PDF 55, p. 40): heat map of molecular function for proteins by CMT cluster, 9 clusters by 21 functions. Data. Caption: kinase in cluster 9, hydrolase in clusters 1 and 8, DNA binding and activator in cluster 7, transferase in cluster 9.
- Figure 6 (PDF 56, p. 41): heat map of biological process by CMT cluster. Data. Caption: cluster 1 apoptosis, cluster 8 autophagy and apoptosis, cluster 3 protein synthesis, cluster 6 transcription and immunity, cluster 7 UBL conjugation and transcription.
- Figure 7 (PDF 57, p. 42): heat map of protein location by cluster. Data. Caption: cluster 2 cytoplasm, clusters 5, 6, 7 plasma membrane, cluster 8 nucleus, cluster 9 mitochondrion.
- Figure 8 (PDF 57, p. 42): heat map of motifs and domains by cluster, with a red arrow on the TM column. Data. Caption: TM over-represented in clusters 5, 6, 9; CC motif present in most proteins except cluster 7.
- Figure 9 (PDF 58, p. 43): heat map of molecular weight and amino acid chain length by cluster. Data. Cluster 5 is highest on both; cluster 9 lowest on molecular weight.
- Figure 10 (PDF 59, p. 44): phenotype scores for the nine clusters across the 81 variants, normalized to [0, 1]. Data. Red bracket drawn over atrophy, deformity, hyporeflexia, weakness and sensory loss; the caption's list also names gait, which the bracket does not cover. Caption: cluster 6 (one case) lacks weakness and atrophy; cluster 2 (three cases) has hypertonia; cluster 4 (53 cases) is the typical CMT pattern.
- Figure 11 (PDF 60, p. 45): heat map of inheritance mode (autosomal dominant and recessive, X-linked dominant and recessive) by cluster. Data. Caption: cluster 8 largely autosomal recessive; cluster 9 X-linked recessive; clusters 5, 6, 7 autosomal dominant.
- Figure 12 (PDF 61, p. 46): SHAP cluster summary plot, mean(|SHAP value|) per feature, stacked by cluster, for the 9 clusters at ρ = 0.6. Simulation output (a model explanation), not data. Features shown, top to bottom: protein length (the longest bar, about 12.8 on the axis), protein motif (about 7.7), chromosome, protein domain, molecular function, autosomal recessive, autosomal dominant, cytoplasm, plasma membrane, hypertonia, auditory, cognitive (about 0.9). The caption calls the important features protein length, chromosome, inheritance (autosomal dominant and recessive), protein location (cytoplasm and plasma membrane) and phenotypes (auditory, cognitive, hypertonia), rated highly biologically plausible by a domain expert. SHAP method: Lundberg et al. (2020). Bar lengths are read by eye from the image; the values are approximate.

Table 6 (the CMT dataset, referenced PDF 69) and Table 7 (clusters and inheritance, referenced PDF 63) are not on these pages. Table 6 is in the earlier part of the appendix; Table 7 is not in this segment's text.

## Simulations

One clustering run on the CMT dataset (81 variants, categorical attributes, every feature used as input), with START at vigilance ρ = 0.6. Reported results: nine clusters; cluster 4 the largest (53 members); clusters 6 and 9 singletons; per-cluster function, location, process, motif, molecular weight, phenotype and inheritance profiles (Figures 5 to 11); SHAP feature attributions (Figure 12). No parameter changes on these pages. The supplementary benchmark runs and the vigilance sweep are not on these pages; Figure 3 of the article is cited at PDF 63 as the figure at which ρ was set to 0.6; the pages describe no sweep.

## Claims, predictions, limits

Claims stated on these pages:
- START handles categorical and multi-categorical data without an encoding step, handles missing fields, and handles statements of varying length (PDF 62).
- The clusters are biologically plausible and consistent with clinical observation (PDF 63).
- The SHAP explanations are biologically plausible (PDF 63, Figure 12 caption).

Limits stated by the authors (PDF 63 to 66): no ground truth for the CMT dataset; all features used as inputs; limited generalizability; ontological granularity chosen by the researcher; no intermediate feature representation, so unrelated datasets share no features; the clusters do not explain the neurological phenotype.

Predictions and future work (PDF 66): clustering knowledge-graph triplets; large multi-categorical datasets with known ground truth; meta-feature experiments.

## Relations

- Gram-ART (Meuth 2007): START builds on it and replaces its terminal-symbol leaves with non-terminal positions and PMFs. The contrast is set out in §3, not on these pages. On these pages Gram-ART is named only in the Supplementary paragraph (PDF 67), where Listing S1 uses it with START; the Discussion and Conclusions do not name it.
- Dual-vigilance fuzzy ART and distributed dual-vigilance fuzzy ART (Brito da Silva et al. 2019b, 2020): the dual-vigilance and distributed variants of START extend them (PDF 66, §7).
- New et al. (2022) on lifelong learning and generalization (PDF 64).
- Rossor et al. (2013) on core CMT symptoms (PDF 63).
- Gunning et al. (2019) on explainable AI; Lundberg et al. (2020) on the SHAP method (PDF 63, PDF 61).
- Raja et al. (2020) on definitions of pain (PDF 65).
- Hamosh et al. (2005) on OMIM as the data source (PDF 68); Amberger et al. (2019) appears in the references (PDF 71), and Petrenko (2023) in the data availability statement (PDF 68).

## Forward and backward references

- ρ (vigilance): defined in section 2 of the article (full_text line 469); the ρ = 0.6 setting used here is referred to Figure 3 (PDF 63), which is in the earlier part of the article.
- Grammar Listing 1.1 (PDF 69 and 70 text): defined in section 3 (full_text line 546).
- Table 6 (CMT dataset, PDF 69) and Table 7 (clusters and inheritance, PDF 63): in the earlier part of the appendix and the article body respectively; not on these pages.
- Figure 1 and the PMF prototype description (not on these pages): earlier in the article, around full_text line 543 to 545.
- Later parts: the Discussion and Conclusions depend on the nine-cluster result at ρ = 0.6 and on the SHAP attributions from this segment. The supplementary tables S1 and S2 (PDF 67) are cited as the source of benchmark results, but they are not in the document text on these pages.

## Uncertain

- No equation rows. The pages carry no numbered or displayed equations, so the table above is empty. Equations of the START algorithm are not in this segment.
- Figure 12 values are read by eye from the bars; the axis numbers are approximate.
- Table 7 is cited at PDF 63 for the cluster composition and inheritance, but it is not on any page of this segment; no cluster-size or inheritance numbers beyond those printed in the captions and text are recorded here.
- The reference list runs past PDF 72; the last printed entry, Carrasco-Ramiro et al. (2017), is on PDF 72 and the list continues into the next segment.

## Page log

page_view: PDF p. 55 — Figure 5, heat map of molecular function by CMT cluster (printed p. 40)
page_view: PDF p. 56 — Figure 6, heat map of biological process by CMT cluster (printed p. 41)
page_view: PDF p. 57 — Figures 7 and 8, heat maps of protein location and motifs and domains by CMT cluster (printed p. 42)
page_view: PDF p. 58 — Figure 9, heat map of molecular weight and chain length by cluster (printed p. 43)
page_view: PDF p. 59 — Figure 10, phenotype scores for the nine clusters across 81 variants (printed p. 44)
page_view: PDF p. 60 — Figure 11, inheritance modes by cluster (printed p. 45)
page_view: PDF p. 61 — Figure 12, SHAP cluster summary plot at rho = 0.6 (printed p. 46)
page_view: PDF p. 62 — Section 6 Discussion and 6.1 feasibility text (printed p. 47)
page_view: PDF p. 63 — Section 6.2 biological plausibility of clusters, rho = 0.6 (printed p. 48)
page_view: PDF p. 64 — Section 6.3 Limitations, first part (printed p. 49)
page_view: PDF p. 65 — Section 6.3 Limitations, continued (ontological granularity, shared symbols) (printed p. 50)
page_view: PDF p. 66 — Section 6.3 end, 6.4 Future work, Section 7 Conclusions start (printed p. 51)
page_view: PDF p. 67 — Section 7 conclusion end, Supplementary, Author contributions (printed p. 52)
page_view: PDF p. 68 — Funding, Institutional review, Informed consent, Data availability, Conflicts of interest, Abbreviations heading (printed p. 53)
page_view: PDF p. 69 — Abbreviations list (START, DDV-START, DVFA, and others), Appendix heading (printed p. 54)
page_view: PDF p. 70 — Appendix, CMT Dataset Grammar text, 81-row flat file (printed p. 55)
page_view: PDF p. 71 — References, bibliography page 1 (printed p. 56)
page_view: PDF p. 72 — References, bibliography page 2 (printed p. 57)

## Segment check

Counted: numbered or displayed equations on PDF pp. 55 to 72: none. The text layer of pp. 62 to 69 and 71 to 72 has no math beyond the inline ρ, and the page images I viewed (PDF pp. 55 and 70) have none either. Pages 62 to 69 and 71 to 72 were not rendered, so the zero count for those pages rests on the text layer. Parameter values printed: ρ = 0.6 (Figure 12 caption, PDF 61; text, PDF 63), cluster 4 at 53 cases, cluster 2 at 3 cases. Figures: Figures 7, 8, 9, 10, 11 and 12 on PDF 57 to 61, each with its caption. Table 6 and Table 7 are not on these pages, and the note already says so.

Added: nothing. No equation rows exist for this segment, and no figure or table was missing from the note.

Corrected:
- Figure 12, cognitive bar: about 0.9 changed to about 0.6 (bar ends near 0.6 on the mean(|SHAP value|) axis, 56 px per unit, read on the PDF 61 image). Protein length (about 12.8) and protein motif (about 7.7) were confirmed on the same image.

Merge check (PDF 61): the Figure 12 caption reads "rated these features as highly biologically plausible"; the entry above now says "highly".

Checked against the page image, no change needed: Figure 7 caption and cluster map (cluster 8 nucleus, cluster 9 mitochondrion, clusters 5 to 7 plasma membrane); Figure 8 red arrow on the TM column and TM high in clusters 5, 6 and 9; Figure 9 cluster 5 highest on both measures, cluster 9 lowest on molecular weight; Figure 10 red bracket over atrophy through sensory and the cluster 6 and cluster 2 captions; Figure 11 four inheritance columns and cluster 8, 9, 5 to 7 captions; ρ = 0.6 on Figure 12.

Not checked against the image: Figure 5 (PDF 55) and Figure 6 (PDF 56), including the note's "9 clusters by 21 functions" wording.
