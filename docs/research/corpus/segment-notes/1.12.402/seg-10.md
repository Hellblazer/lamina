# Segment 10 of 10: PDF pp. 163 to 179 (printed pp. 148 to 164)

## Scope

PDF pages 163 to 179 of the dissertation "Lifelong Machine Learning With Adaptive Resonance Theory" (Petrenko, Missouri S&T, Ph.D. 2024). The segment holds the two appendices that reproduce JOSS software papers, the reference list for those appendices, and the author's vita. Appendix A (PDF 163 to 169, printed 148 to 154) reproduces "AdaptiveResonance.jl: A Julia Implementation of Adaptive Resonance Theory (ART) Algorithms" (Petrenko and Wunsch 2022a). PDF 170 is the Appendix B divider. Appendix B (PDF 171 to 175, printed 156 to 160) reproduces "ClusterValidityIndices.jl: Batch and Incremental Metrics for Unsupervised Learning" (Petrenko and Wunsch 2022b). PDF 176 to 178 (printed 161 to 163) are the references for both appendices, and PDF 179 (printed 164) is the vita. The segment describes software and an overview of ART (its training and inference modes, its batch and incremental forms, and its match and mismatch rules). It contains no equations, no parameter values, no figures, no tables and no simulations.

## Content by section

Appendix A, AdaptiveResonance.jl (PDF 163 to 169):

- 1 Introduction (p. 148, PDF 163): states that the appendix reproduces the JOSS paper.
- 2 Summary (p. 148, PDF 163): describes AdaptiveResonance.jl as a Julia package of ART algorithms. It gives ART as a theory of competitive cellular networks that learn distributed patterns without supervision through recurrent field connections (Grossberg 1980, 2013). It classes engineering ART algorithms as competitive, incremental, single-layer, neurogenesis clustering algorithms.
- 3 Statement of need (p. 148, PDF 163): argues that many ART variants share requirements but no unified Julia repository exists.
- 3.1 Target audience (p. 149, PDF 164): researchers who develop ART algorithms, and production users. Julia is claimed to give C-like speed with MATLAB-like transparency.
- 3.2 Comparison to existing implementations (pp. 149 to 150, PDF 164 to 165): surveys BU CNS repository (Cognitive and Lab 2009; MATLAB and C++), the Missouri S&T ACIL GitHub group (Science and Laboratory 2022; MATLAB and Python), NuART-Py (Elnabarawy 2019; Python), a Java repository (Chen 2018), and a new R package (Steinmeister and Wunsch 2021). It argues that these lack cohesion in language and usage, and that MATLAB requires a licence.
- 4 Adaptive resonance theory (p. 150, PDF 165): one paragraph saying ART is a theory of unsupervised stable representations in competitive fields, and that the algorithms take it as biological inspiration.
- 4.1 Theory (p. 151, PDF 166): cites the neural field differential equations and the stability result of Cohen and Grossberg (1983), the visual system work of Grossberg and Huang (2009), and the consciousness work of Grossberg (2017, 2021). Hestenes (1987) is cited for the neuron-to-network scope.
- 4.2 Algorithms (pp. 151 to 152, PDF 166 to 167): lists four behavioural traits (unsupervised at core, with ARTMAP (Carpenter et al. 1992, 1991) and FALCON (Tan et al. 2019) as supervised and reinforcement extensions; incremental; neurogenesis; competitive). It then lists seven generic steps: F1 and F2 fields; F1 as the feature field; F2 as the category field with prototype weights; activation order; match function; vigilance test (rho) gating the learning rule; and new-category creation on complete mismatch.
- 5 Implementation (p. 152, PDF 167): frames the package around four distinctions (training vs inference, batch vs incremental, supervised vs unsupervised, match vs mismatch).
- 5.1 Training vs inference (p. 153, PDF 168): modules are stateful. `train!` may mutate parameters and `classify` does not. The Julia `!` convention is used.
- 5.2 Batch vs incremental learning (p. 153, PDF 168): batch input is handled by multiple dispatch on the input dimension. A vector is one sample and a matrix is a set of samples.
- 5.3 Supervised vs unsupervised learning (pp. 153 to 154, PDF 168 to 169): ART modules take optional labels in `train!`. ARTMAP modules require labels as a positional argument in `train!`.
- 5.4 Match vs mismatch (p. 154, PDF 169): mismatch against all categories creates a new category during learning. During inference it returns an unknown-category signal. Modules can optionally report the best matching unit instead.
- 6 Acknowledgements (p. 154, PDF 169): ACIL sponsorship; grants from ARL NVESD, DARPA L2M, Teledyne and NSF.

Appendix B, ClusterValidityIndices.jl (PDF 171 to 175):

- 1 Introduction (p. 156, PDF 171): states that the appendix reproduces the JOSS paper.
- 2 Summary (p. 156, PDF 171): describes ClusterValidityIndices.jl as a Julia package of cluster validity indices (CVI) that score a clustering using only the data and its labels. It notes that incremental CVIs (ICVI) stream alongside a clusterer and give the same results as their batch forms.
- 3 Statement of need (pp. 156 to 157, PDF 171 to 172): cites Arbelaitz et al. (2013) for CVIs as one of the only methods of judging a clustering without explicit labels, and Brito Da Silva et al. (2020) for ICVIs. It argues that no unified Julia repository of CVIs exists.
- 3.1 Target audience (p. 157, PDF 172): researchers in clustering and time-series analysis, and production users.
- 3.2 Comparison to existing implementations (pp. 157 to 158, PDF 172 to 173): the CRIStAL (Lille) MATLAB toolbox (José-García 2021; José-García and Gómez-Flores 2021), which lacks incremental variants; an R time-series package (Sarda-Espinosa 2022), in which the CVIs are a submodule and incremental variants are absent; and the MATLAB-versus-R language trade-off.
- 4 Cluster validity indices (p. 159, PDF 174): CVIs measure over- or under-partitioning, compactness and connectedness. Their criterion values are generally positive reals that often have no upper bound, and their trendlines are the main signal. ICVIs are proven equal to batch CVIs (Brito Da Silva et al. 2020).
- 5 Acknowledgements (p. 160, PDF 175): ACIL sponsorship; DARPA L2M under Contract FA8650-18-C-7831; ARL cooperative agreement W911NF-22-2-0209; Teledyne; NSF.

References (pp. 161 to 163, PDF 176 to 178): one bibliography list for both appendices, reproduced from the JOSS papers. Entries not cited in the text on these pages: Bezanson et al. (2017), Van Rossum and Drake Jr (1995), Ichihara et al. (2008), Melton, Petrenko and Wunsch (2024) meta-ICVI, and the Petrenko software records (2021, 2022, 2023, 2024a, 2024b, 2024c). These appear in the body of the dissertation, as `full_text` shows for Bezanson and Van Rossum (cited around line 389).

Vita (p. 164, PDF 179): the author's biography. It records a B.S. and M.S. in Aerospace Engineering from Missouri S&T, and a Ph.D. in Computer Engineering in December 2024 with ACIL.

## Architecture and mechanisms

No circuit or neural architecture is drawn on these pages. The mechanisms named in text are the generic ART cycle of Section 4.2 (PDF 166 to 167): F1 input field, F2 category field with prototype weights, activation ordering, match function, vigilance gate (rho), learning rule on match, and new-category instantiation on complete mismatch. Section 5 (PDF 167 to 169) adds the module interface: stateful modules, `train!` and `classify` operations, optional labels for ART modules, a required label argument for ARTMAP modules, and an optional best-matching-unit report on mismatch.

## Equations

None on PDF pages 163 to 179. The pages contain no numbered or displayed equations. Symbols and the vigilance parameter rho appear in running text only (PDF 167, item 6: "the vigilance parameter (rho)"). The equation table therefore has no rows. The brief expected equation rows, and these pages do not print any.

## Parameters

No constant is given a numeric value on these pages. The vigilance parameter rho is named (PDF 167) but not valued.

## Figures and tables

None. No figure or table appears on these pages.

## Simulations

None. The appendices describe software and do not report any run, benchmark or result.

## Claims, predictions, limits

Stated by the authors in these pages: the package is meant to be a unified framework and repository of ART algorithms (PDF 163), and both a research tool and a production library (PDF 164). Julia gives comparable speed to C with more readable code (PDF 164, 172). Incremental CVIs give the same values as batch CVIs (PDF 174). ARTMAP modules are supervised by design (PDF 168 to 169). Section 4.2 presents the four traits and seven steps as typical of ART algorithms ("generally characterized", "generally structured"), not as universal. Section 5.2 says batch learning is done incrementally over the provided samples.

## Relations

- Builds on: Grossberg (1980, 2013), Cohen and Grossberg (1983), Grossberg and Huang (2009), Grossberg (2017, 2021), Hestenes (1987) for ART theory (PDF 165 to 166).
- Extends: Carpenter et al. (1991, 1992), ARTMAP and FuzzyARTMAP, which the package treats as supervised ART (PDF 166, 168). Tan et al. (2019), cited as FALCON for reinforcement learning (PDF 166).
- Surveyed alongside: Brito da Silva, Elnabarawy and Wunsch (2019) on ART models for engineering (PDF 163); Cognitive and Lab (2009) BU CNS repository; Science and Laboratory (2022) ACIL repository; Elnabarawy (2019) NuART-Py; Chen (2018) Java ART; Steinmeister and Wunsch (2021) R FuzzyART. These are contrasted, not built on (PDF 164 to 165).
- CVI work: Arbelaitz et al. (2013) (PDF 171 to 172); Brito Da Silva, Melton and Wunsch (2020) for ICVIs (PDF 172, 174); José-García (2021) and José-García and Gómez-Flores (2021) for the MATLAB CVI toolbox; Sarda-Espinosa (2022) for the R package (PDF 173). These are contrasted.
- Named in the text as the author's own work: AdaptiveResonance.jl, Petrenko and Wunsch (2022a) (PDF 163); ClusterValidityIndices.jl, Petrenko and Wunsch (2022b) (PDF 171).

## Forward and backward references

- The symbol rho appears on PDF 167 only (item 6). PDF 169 (Section 5.4) gives the same threshold as "vigilance threshold" without the symbol. The dissertation's main body also defines a vigilance threshold for its START formulation (full_text, around the START methods section, lines 469 and 504 to 524). I did not confirm where the general ART vigilance is first defined in the main body.
- Appendix A and Appendix B are introduced in the dissertation's front matter (full_text, lines 389 to 391). They are described as the JOSS articles added to the dissertation.
- Later parts of the dissertation are said to rely on the AdaptiveResonance.jl package for the experiments (full_text, lines 811 and 1414), and on the CVIs for analysis. Those uses are in other segments.

## Uncertain

- The brief asks for one equation row per numbered or displayed equation. These pages have none, so the table is empty by design.
- Two references in the list (Ichihara et al. 2008 on colour, and Melton et al. 2024) do not appear in the text on these pages. They may be cited in the dissertation's main body. I did not check that.
- Printed page 163 (PDF 178) is the last page of the references, so the bibliography runs across PDF 176 to 178.

## Page log

page_view: PDF p. 163 — printed p. 148. Appendix A title block, 1 Introduction, 2 Summary, 3 Statement of need. Text only.
page_view: PDF p. 164 — printed p. 149. 3.1 Target audience, 3.2 Comparison (first part). Text only.
page_view: PDF p. 165 — printed p. 150. Rest of 3.2, section 4 Adaptive resonance theory intro. Text only.
page_view: PDF p. 166 — printed p. 151. 4.1 Theory, 4.2 Algorithms (opening list). Text only.
page_view: PDF p. 167 — printed p. 152. 4.2 items 2 to 7, section 5 Implementation intro. Text only.
page_view: PDF p. 168 — printed p. 153. 5.1 Training vs inference, 5.2 Batch vs incremental, 5.3 start. Text only.
page_view: PDF p. 169 — printed p. 154. 5.3 end, 5.4 Match vs mismatch, 6 Acknowledgements. Text only.
page_view: PDF p. 170 — Appendix B divider page, title only.
page_view: PDF p. 171 — printed p. 156. Appendix B 1 Introduction, 2 Summary, 3 Statement of need start. Text only.
page_view: PDF p. 172 — printed p. 157. 3 Statement of need end, 3.1 Target audience, 3.2 Comparison (start). Text only.
page_view: PDF p. 173 — printed p. 158. 3.2 Comparison (end). Text only.
page_view: PDF p. 174 — printed p. 159. 4 Cluster validity indices. Text only.
page_view: PDF p. 175 — printed p. 160. 5 Acknowledgements. Text only.
page_view: PDF p. 176 — printed p. 161. References, first page (bibliography).
page_view: PDF p. 177 — printed p. 162. References, continued (bibliography).
page_view: PDF p. 178 — printed p. 163. References, last page (bibliography).
page_view: PDF p. 179 — printed p. 164. Vita. Not bibliography.

## Segment check

Counted. Equations: 0 on PDF 163 to 179. Parameter tables: 0. Figures and tables: 0. Simulations: 0. Printed section headings: 21 (Appendix A: 1, 2, 3, 3.1, 3.2, 4, 4.1, 4.2, 5, 5.1, 5.2, 5.3, 5.4, 6; Appendix B: 1, 2, 3, 3.1, 3.2, 4, 5). The note covers all 21.

Viewed as page images: PDF 166, 167, 168, 172, 174, 176. The other pages were checked on the text layer, which is clean for them.

Added: nothing. No equation, parameter, figure or heading row was missing.

Corrected in the verification pass (verifyseg/1.12.402-10.md): the Appendix B "only label-free measure" and "unbounded" wordings, the "ART is a unified framework" attribution, and the rho page reference. Checked items, all matching the page image: 4.2 traits (PDF 166) and the seven steps (PDF 167, item 6 rho); the 4.1 citations to Cohen and Grossberg (1983), Grossberg and Huang (2009) and Grossberg (2017, 2021) (PDF 166); the 4.2 ARTMAP and FALCON citations (PDF 166); the 5.1 train and classify operations (PDF 168); the 5.2 vector and matrix inputs (PDF 168); the 3.1 Julia speed claim (PDF 172); the ICVI equivalence claim (PDF 174); the reference entries for Arbelaitz 2013, Carpenter 1992, Chen 2018 and Cohen and Grossberg 1983 (PDF 176); and the references running PDF 176 to 178 with the vita on PDF 179.
