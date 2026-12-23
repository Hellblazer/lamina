---
tumbler: 1.12.402
segment: 1 of 10
title: Lifelong Machine Learning With Adaptive Resonance Theory
---

## Scope

PDF pages 1 to 18 (of 179). Printed pages: the cover and title leaves are unnumbered; the publication option page is iii; the abstract iv; acknowledgments v; table of contents vi to x; lists of illustrations and tables xi to xiv; Section 1 Introduction on printed pages 1 to 3 (PDF pages 16 to 18). No bibliography falls in this segment. The references for the whole dissertation begin on printed page 56 (Paper I), 97 (Paper II), 138 (Paper III) and 161 (back matter), all outside these pages.

Printed section headings on these pages:
- Front matter, unnumbered: Scholars' Mine cover (p. 1), title leaf (p. 2), copyright (p. 3), PUBLICATION DISSERTATION OPTION (iii), ABSTRACT (iv), ACKNOWLEDGMENTS (v), TABLE OF CONTENTS (vi to x), LIST OF ILLUSTRATIONS (xi to xii), LIST OF TABLES (xiii to xiv).
- 1. INTRODUCTION (1), 1.1. SUMMARY (1), 1.2. REPRODUCIBILITY (2 to 3).

The segment is the front matter and the opening of the Introduction. It names the dissertation's three papers and their page ranges, states the lifelong learning and stability-plasticity problem, and says that the software behind the work is public. It contains no model equations, no simulation and no results. Its tables of contents and lists are the only map of the three papers that follow in the rest of the document.

## Content by section

Title leaf and cover (PDF p. 1 to 2). Dissertation by Sasha Alexander Petrenko, Missouri University of Science and Technology, Electrical and Computer Engineering department, Spring 2025 release on Scholars' Mine. Advisor Dr. Donald C. Wunsch II; committee Joe Stanley, Jonathan Kimball, Daryl Beetner, Hank Pernicka. The degree is Doctor of Philosophy in Computer Engineering, 2024.

Publication dissertation option (iii). Three articles. Paper I (pp. 4 to 62) is accepted by MDPI Information in 2024 for the special issue "The Resonant Brain," dedicated to Stephen Grossberg. Paper II (pp. 63 to 102) "will be submitted" to IEEE Transactions on Systems, Man, and Cybernetics: Systems. Paper III (pp. 103 to 145) "has been submitted" to Elsevier's Neural Networks. Note that the page as printed gives Paper II a future-tense status.

Abstract (iv). Frames the work as lifelong learning (L2), which the abstract says encompasses continual and incremental learning. It names catastrophic forgetting and the stability-plasticity dilemma. It says ART algorithms solve the dilemma by assigning learning to categories or creating new ones when input is sufficiently novel. It says deep networks are especially prone to forgetting, given their hierarchical architecture and the training methods used on them. The papers adapt ART from computer vision and biomedical data analysis to deep learning formulations. The abstract has no citations.

Acknowledgments (v). Names the advisor and the committee, the DARPA Lifelong Learning Machines (L2M) program as the source of the research subject, the US Army NVESD, the Leonard Wood Institute and Army Research Labs, Honeywell KCNSC, and NSF Award 2420248 on representation learning and catastrophic forgetting. No technical content.

Table of contents (vi to x) and lists (xi to xiv). These give the section tree of all three papers with printed page numbers. Paper I: START (symbolic tree ART) with its algorithm, match rule, weight update, dual-vigilance and distributed dual-vigilance variants, comparison with existing methods; evaluation on the Charcot-Marie-Tooth (CMT) disease dataset with cluster feature means, heat maps and SHAP values; results on cluster configuration; discussion and limitations. Paper II: deep feature clustering context recognition with ART (method with an AirSim urban environment, a feature extractor, DDVFA, a context recognition algorithm; results on randomized sampling, the condensed lifelong scenario, scenario permutations, and semi-supervised training). Paper III: DeepART, a gradient-free local learning rule with ART (background on Hebbian learning, lifelong learning and ART algorithms; method with the local learning rule, stability and vigilance criterion; experiments with MLP and CNN models on datasets listed in Table 6; results on terminal accuracy, filters and L2 metrics). Back matter lists two Julia packages, AdaptiveResonance.jl (Appendix A) and ClusterValidityIndices.jl (Appendix B).

Lists of illustrations (xi to xii) name 12 figures for Paper I (pp. 17 to 46), 6 for Paper II (pp. 70 to 96), and 4 for Paper III (pp. 113 to 133). Lists of tables (xiii to xiv) name 7 tables for Paper I, 7 for Paper II, and 9 for Paper III. These are catalogue entries only; the items themselves are not on these pages.

Section 1 INTRODUCTION, 1.1 SUMMARY (pp. 1 to 2, PDF p. 16 to 17). Defines machine learning as tuning parametric models on a fixed data set. Lifelong learning removes the assumption that all data is available at once, so the model is tuned as data arrives without full retraining. Catastrophic forgetting is named as the problem the lifelong objective must mitigate; the text says it is measured by meta-metrics over tasks and over time. ART is described as a neurocognitive theory of how real neural systems can stay plastic and stable with shared resources. The section says the dissertation designs several ART architectures for lifelong learning in engineering applications. No citations appear in 1.1.

Section 1.2 REPRODUCIBILITY (pp. 2 to 3, PDF p. 17 to 18). Argues that reproducibility is critical to engineering research and that machine learning is well placed for it, since its theory is mathematics and its practice is software. Each article has a public repository containing the code and data for its figures, cited as Petrenko (2022, 2023, 2024b). The author has written Julia and Python packages: AdaptiveResonance.jl (JOSS article, Appendix A, cited as Petrenko and Wunsch 2022a); ClusterValidityIndices.jl (JOSS article, Appendix B, cited as Petrenko and Wunsch 2022b); a Python package cvi (Petrenko 2024a); Rocketeer.jl for random-basis feature kernels in time-series classification and PyCallJLD2.jl for serializing Python objects with JLD2 (Petrenko 2024c). Julia is cited to Bezanson et al. (2017) and Python to Van Rossum and Drake Jr (1995). A co-authored article on Meta-iCVI, a hybrid clustering validity meta-metric, is cited as Melton et al. (2024) with its Julia package Petrenko (2021). The page says that package is not part of the dissertation. All experiments were run on the Missouri S&T HPC cluster, cited as "Science and Technology (2024)" as printed.

## Architecture and mechanisms

None on these pages. The segment names ART as a family of algorithms and as a neurocognitive theory, and says the papers use ART dynamics. It names no circuit stage, cell type or pathway.

## Equations

No numbered or displayed equations appear on PDF pages 1 to 18. The equation table has zero rows. Pages 16 and 17 contain only prose, with no inline mathematical symbol. The only inline symbols on the segment's pages are x + y and rho in the captions of the list of illustrations on printed page xi.

## Parameters

The only parameter value on these pages is the vigilance rho = 0.6, printed in the captions of Paper I figures 4 and 12 on the list of illustrations, printed page xi (figure 3 names the vigilance parameter without a value). No constants or parameter tables appear. Its definition is on later pages, outside this segment.

## Figures and tables

One line each, all on front matter lists (no figures or tables are drawn on these pages):
- List of illustrations, PDF p. 12 (printed xi): catalogue of 12 Paper I figures (pp. 17 to 46) and Paper II figures 1 to 5 (pp. 70 to 94). Catalogue only.
- List of illustrations, PDF p. 13 (printed xii): catalogue of Paper II figure 6 (p. 96) and Paper III figures 1 to 4 (pp. 113 to 133). Catalogue only.
- List of tables, PDF p. 14 (printed xiii): catalogue of 7 Paper I tables and 7 Paper II tables. Catalogue only.
- List of tables, PDF p. 15 (printed xiv): catalogue of 9 Paper III tables. Catalogue only.

No data, simulation or schematic is shown on pages 1 to 18.

## Simulations

None on these pages. The segment reports no protocol, inputs, parameter changes or results.

## Claims, predictions, limits

Stated by the author on these pages:
- The field is concerned with mitigating catastrophic forgetting, and deep networks are especially subject to it (p. iv).
- ART algorithms address the stability-plasticity dilemma by category assignment or new-category creation on novelty (p. iv).
- The papers adapt ART to deep learning, and the combination is claimed to tackle lifelong learning (p. iv).
- Each article has a public repository with the software and data behind its figures (p. 2).
- The author's open-source packages are offered as part of the reproducibility basis (p. 2 to 3).
- Paper I is described as accepted and Paper II as one that "will be submitted" (p. iii).

No prediction or performance claim is made on these pages.

## Relations

Works the text names:
- Stephen Grossberg (special issue dedication, p. iii); the ART theory is attributed to Grossberg's program by the special issue title, not by a citation in the text.
- Brito da Silva et al. (2020), DDVFA, named in the list of tables (p. xiii, Paper I table 4) as sharing notation with START.
- Meuth (2007), the START tree and proto-node structures, named in the list of tables (p. xiii).
- Bezanson et al. (2017) and Van Rossum and Drake Jr (1995), for Julia and Python (p. 2 to 3).
- Melton et al. (2024), for the Meta-iCVI meta-metric, explicitly not included in the dissertation (p. 3).
- DARPA L2M program, cited as the source of the research subject (p. v).
- The Avalanche continual learning framework is named in the list of tables (p. xiii, Paper II table 6) only.

The text says the dissertation extends ART for deep learning. It does not name a specific prior deep ART model on these pages.

## Forward and backward references

Symbols and terms used here and defined later:
- ART, stability-plasticity, catastrophic forgetting: used on p. iv (all three) and p. 1 (ART, catastrophic forgetting), not defined in these pages. Definitions are not in this segment; the full text of the dissertation defines ART in the Paper I background (printed p. 9) and Paper III background (printed p. 111).
- START, Gram-ART, CMT, DDVFA, DeepART, FuzzyARTMAP: named in the lists (pp. xi to xiv) and in the TOC (pp. vi to x); defined in Papers I to III at the printed page numbers given there.
- Vigilance parameter (rho): named in the list of illustrations (p. xi), not defined on these pages.
- Paper I (pp. 4 to 62), Paper II (pp. 63 to 102), Paper III (pp. 103 to 145): the three-paper structure stated on p. iii; the rest of the document depends on it for all page references in the lists.
- AdaptiveResonance.jl (Appendix A, printed p. 147) and ClusterValidityIndices.jl (Appendix B, printed p. 155): named in Section 1.2 and in the TOC; defined in the appendices.

The introduction says the designs in the dissertation can be used to solve the lifelong learning problems stated in 1.1. Nothing in this segment depends on a symbol defined later.

## Page log

page_view: PDF p. 1 — Scholars' Mine cover sheet with the title, author, department, and recommended citation; a publisher notice and copyright line at the foot.
page_view: PDF p. 2 — Title leaf: author, degree, year 2024, and approval signatures of the advisor and committee.
page_view: PDF p. 3 — Copyright 2024 and author name; otherwise blank.
page_view: PDF p. 4 — Printed page iii, "Publication Dissertation Option": three papers with page ranges and journal status.
page_view: PDF p. 5 — Printed page iv, Abstract, 2 paragraphs of prose.
page_view: PDF p. 6 — Printed page v, Acknowledgments, 4 paragraphs of prose; no citations.
page_view: PDF p. 7 — Printed page vi, Table of contents (top level and Paper I entries through section 3.1.3).
page_view: PDF p. 8 — Printed page vii, Table of contents continued (Paper I sections 3.1.4 to 7 and appendix and references).
page_view: PDF p. 9 — Printed page viii, Table of contents continued (Paper II and the start of Paper III).
page_view: PDF p. 10 — Printed page ix, Table of contents continued (Paper III sections and the start of Section 2).
page_view: PDF p. 11 — Printed page x, Appendices A and B, references and vita entries.
page_view: PDF p. 12 — Printed page xi, List of illustrations for Paper I (12 items) and Paper II (first 5 items).
page_view: PDF p. 13 — Printed page xii, List of illustrations: Paper II item 6 and Paper III items 1 to 4.
page_view: PDF p. 14 — Printed page xiii, List of tables for Paper I (7 items) and Paper II (7 items).
page_view: PDF p. 15 — Printed page xiv, List of tables for Paper III (9 items).
page_view: PDF p. 16 — Printed page 1, Section 1 Introduction, 1.1 Summary: prose only.
page_view: PDF p. 17 — Printed page 2, Section 1.2 Reproducibility, first half: prose, with Julia and Python references.
page_view: PDF p. 18 — Printed page 3, Section 1.2 continued: package list, Meta-iCVI note, HPC acknowledgement.

## Uncertain

- The equation table has no rows because no numbered or displayed equation is printed on these pages. The brief's script may expect rows; there are none in this segment.
- No constant or parameter table is printed. The vigilance value rho = 0.6 appears in two figure captions on printed page xi (figures 4 and 12), and its use is outside these pages.
- The section count in the result (9) counts the six unnumbered front matter headings and the three numbered sections (1, 1.1, 1.2). The printed page iii also lists a "Publication Dissertation Option" heading, counted with the front matter.
- Printed page vi lists "PAPER" and "SECTION" as group labels in the table of contents; they are not counted as sections.
- The Paper II status ("will be submitted") and the Paper I status ("accepted") are as printed on p. iii; the current status is not verified from outside the document.
- Figure, table and simulation counts are catalogue entries from the lists (pages xi to xiv), not figures or tables drawn in this segment. The result reports 0 figures and 0 simulations for these pages. The catalogue itself lists 22 figures (12 + 6 + 4) and 23 tables (7 + 7 + 9).

## Segment check

Counted: 0 numbered or displayed equations on PDF pages 1 to 18. The text layer and page images (sv-017 at 80 dpi, plus pages 16 and 18 by text) show prose only, so the equation table stays at zero rows. 0 parameter tables. 0 drawn figures or tables; the catalogue entries are 22 figures (xi to xii) and 23 tables (xiii to xiv). Printed section headings: 9 front-matter headings and 3 numbered sections, all present in the note.

Added: nothing. No equation, parameter, figure, table or heading was missing.

Checked against the page text (about 16 items, spread over PDF pages 2 to 18): Paper I, II and III acceptance and submission status (p. iii); Paper page ranges 4-62, 63-102, 103-145; the Paper I figure 3 and 4 vigilance captions, rho = 0.6 (xi, fig. 4 and fig. 12); Paper I table 4 naming DDVFA and Paper II table 6 naming Avalanche (xiii); Paper II figure 6 on p. 96 and Paper III figures 1 to 4 on pp. 113 to 133 (xii); Paper I figures on pp. 17 to 46 (xi); reference start pages 56, 97, 138, 161; ART definitions at printed pp. 9 and 111; Appendix A at p. 147 and Appendix B at p. 155; Melton et al. (2024) excluded from the dissertation (p. 3); NSF award 2420248 and L2M contract (p. v); the Julia and Python citations (pp. 2 to 3). All matched the note except the two wording corrections below.

Corrected:
- Claims: "Catastrophic forgetting is the main obstacle" changed to "The field is concerned with mitigating catastrophic forgetting, and deep networks are especially subject to it (p. iv, p. 1)." The abstract does not call it the main obstacle.
- Relations/intro: "the papers' designs are needed to solve the lifelong learning problems" changed to "the designs in the dissertation can be used to solve the lifelong learning problems stated in 1.1." Page 1 says the designs "can be used to solve" the problems; "needed" was not in the text.
