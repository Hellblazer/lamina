# Segment 2 of 10: PDF pages 19 to 36 (tumbler 1.12.402)

## Scope

PDF pages 19 to 36, which print as journal pages 4 to 21. The segment is the opening of the chapter "I. Analyzing Biomedical Datasets with Symbolic Tree Adaptive Resonance Theory" (Petrenko, Hier, Bone, Obafemi-Ajayi, Timpson, Marsh, Speight, Wunsch). It covers the title and author block (PDF 19 to 20), the abstract, Section 1 Introduction, Section 2 Background, and Section 3 Method through the start of 3.1.5. The text of Section 3.1.5 runs past PDF 36 into the next segment, and Algorithms 1 and 2 sit after it.

Section headings as printed, with PDF pages:
- ABSTRACT (PDF 20)
- 1. INTRODUCTION (PDF 21 to 23)
- 2. BACKGROUND (PDF 24); 2.1. Adaptive Resonance Theory (PDF 24 to 25); 2.2. Gram-ART (PDF 25 to 26)
- 3. METHOD (PDF 26); 3.1. START: Symbolic Tree Adaptive Resonance Theory (PDF 26)
- 3.1.1. Motivation (PDF 27 to 28)
- 3.1.2. START Algorithm (PDF 29 to 32), with Table 1 (PDF 30), Table 2 (PDF 30), Table 3 (PDF 31), Figure 1 (PDF 32), Listing 1.1 (PDF 33)
- 3.1.3. Derivation of the START Match Rule (PDF 34 to 35)
- 3.1.4. Derivation of the Weight Update (PDF 35 to 36)
- 3.1.5. Dual-Vigilance and Distributed Dual-Vigilance START (starts PDF 36)

The segment sets out the problem and the design of START. Biomedical disease-gene-protein data are categorical and variable in length, and the usual route of recasting them into real-valued spaces (one-hot or ordinal encoding) distorts them. The Introduction states five changes from Gram-ART: a match and an activation function, a compact prototype encoding that stores terminal distributions only at non-terminal positions, a rule for growing prototype trees, dual-vigilance and distributed dual-vigilance variants, and supervised versions of each. Section 3 derives the match rule, the weight update and the prototype instantiation rule. No experiment is reported on these pages.

## Content by section

Title, authors and abstract (PDF 19 to 20). Eight authors from five affiliations, among them Honeywell Federal Manufacturing & Technologies. The abstract proposes START, DV-START and DDV-START for clustering multicategorical symbolic data, and demonstrates it on variants of Charcot-Marie-Tooth disease using genomic, phenotypic and proteomic data. Keywords: adaptive resonance theory, biomedical data, categorical data, ontologies, knowledge graphs.

1. Introduction (PDF 21 to 23). Precision medicine is said to depend on relations among diseases, phenotypes, genes and proteins, citing Carrasco-Ramiro et al. (2017), Collins and Varmus (2015), Ginsburg and Phillips (2018), Phillips (2020), Polster and Cvijovic (2023), Robinson (2012), Sonawane et al. (2019). Ontologies instantiated as knowledge graphs are cited to Healy and Caudell (2006). The text argues that clustering tools need real-valued recasting, because all machine learning modalities assume a metric or similarity measure, and that one-hot encoding gives large sparse vectors while ordinal encoding invents proximities. Meta-metrics of Chidananda Gowda and Diday (1991) and Gowda and Diday (1992) need domain knowledge. The Introduction then names the Gram-ART algorithm of Meuth (2007) as the closest prior work, and lists its shortcomings with large terminal sets. It lists the five contributions and the section plan.

2. Background (PDF 24 to 26). 2.1 describes ART as a neurocognitive theory of self-stable learning, citing Cohen and Grossberg (1983), Grossberg (1980, 1988, 2013, 2019, 2021), Grossberg and Grossberg (1982), Grossberg and Versace (2008), Grossberg (2012). It lists applications (supervised, reinforcement, multimodal, distributed representations, pattern sequences, context, uncertainty, incremental cluster validity indices) and lifelong learning work (Baker et al. 2023; Chen and Liu 2018; Kudithipudi et al. 2022). It states the vigilance parameter rho in (0,1), the match rule of Carpenter (1997), and the F1 and F2 layers. 2.2 describes Gram-ART (Meuth 2007) as ART dynamics over parsed statements of a context-free grammar in Backus-Naur form, with prototypes that hold terminal distributions at each node. Its scaling problem is that the terminal distributions grow with the terminal set.

3. Method (PDF 26 to 36). 3.1 defines START for a context-free grammar CFG(T, N, P, S). Prototypes are rooted trees of learned terminal distributions at non-terminal positions, and statements are parsed into constituency trees. 3.1.1 argues that unordered categorical features have no metric, that variable length defeats convolution and pooling, and that human-annotated medical categories are nested and sparse, with pain as the example. It cites Chomsky (1957, 1961) on grammars, and the Xu and Wunsch (2009) survey. 3.1.2 sets the procedure: a START module is initialized with the grammar, which can be inferred from a dataset. Samples are parsed with an Earley parser (Hester and Shinan 2021; JTC 1996). Each sample either updates a prototype or creates one (Brito da Silva et al. 2019a). Table 1 is the shared notation. Tables 2 and 3 give the TreeNode and ProtoNode state. Figure 1 contrasts the relation parse tree of x + y in START with the dependency tree of Gram-ART. Listing 1.1 gives the CMT grammar. 3.1.3 derives the match rule from ART1 and FuzzyART. The activation is the fuzzy intersection norm and the match divides by the statement length. 3.1.4 gives the weight update of the terminal PMF at each ProtoNode up the winning prototype tree. 3.1.5 introduces DVFA (Brito da Silva et al. 2019b) with lower and upper vigilance bounds, and DDVFA (Brito da Silva et al. 2020) with a global FuzzyART module, and begins the START version of these.

## Architecture and mechanisms

- Input: a symbolic statement parsed into a constituency relation parse tree (TreeNode), with non-terminal symbols at internal nodes and terminal symbols at leaves (3.1.2, PDF 31 to 32; Figure 1, PDF 32; Table 2, PDF 30).
- Prototype: a rooted tree of ProtoNodes (Table 3, PDF 31). Each ProtoNode holds a non-terminal symbol, a distribution over terminal symbols at and below it (Dictionary of terminal to float), instance counts per terminal, and child ProtoNodes. Terminal leaves are not stored (PDF 36).
- Instantiation: a new prototype is a structural clone of the input TreeNode without terminal leaves. The new prototype is then trained on the sample (PDF 36). If a winning prototype lacks a production path present in the input, that path is added to it (PDF 36).
- Activation (PDF 34): T_j, the fuzzy intersection norm of input and weight, computed at each ProtoNode from the aligned leaf up through its terminal descendants (PDF 34 to 35).
- Match (PDF 35): the activation normalized by the length of the unparsed statement. The text chooses this normalization for simplicity and says it discounts longer statements. Other choices (node count, terminals under a node) are named and left aside.
- Competition and vigilance: the unsupervised ART cycle (Algorithm 1, not on these pages). Dual-vigilance variant in 3.1.5 (PDF 36), Algorithm 2 not on these pages.
- Learning: the winning prototype is updated by a count-weighted PMF update at each non-terminal position along its tree, with a Kronecker delta on the observed terminal (PDF 36).
- Grammar: the CMT grammar of Listing 1.1 (PDF 33) is EBNF with a single attribute list, and multi-category attributes (phenotype, biologic process, and others) are regular-expression lists.

## Equations

| Label as printed | What it defines | Transcription from the image | Variables | PDF page |
|---|---|---|---|---|
| (1) | ART activation T_j, the fuzzy or binary intersection norm of sample and weight | T_j = \|\|x ∩ w_j\|\|_1 | x: input sample; w_j: weight of prototype j; T_j: activation; \|\|·\|\|_1: L1 norm | 34 |
| (2) | ART1 match M_j, activation normalized by input size | M_j = \|\|y^(F1)\|\|_1 / \|\|x\|\|_1 = \|\|x ∩ w_j\|\|_1 / \|\|x\|\|_1 | M_j: match of prototype j; y^(F1): input in layer F1; x: input; w_j: weight | 34 |
| (3) | Count-weighted PMF update of the terminal weight at node i | w_i^T = (w_i^T * N + δ_Tx) / (N + 1) | w_i^T: PMF weight at terminal T in node i; N: instance count; δ_Tx: Kronecker delta from (4) | 36 |
| (4) | Kronecker delta between terminal T and observed terminal x | δ_Tx = 1 if T = x; 0 otherwise | T: PMF index terminal; x: observed terminal | 36 |

Notes on the table. Equation (2) is printed as the ART1 case. The START match rule is not given as a numbered equation on these pages; its statement is in prose on PDF 35 (length of the unparsed statement as normalizer). Equation (3) is printed with the product written as an asterisk. Equation (4) is a cases display with its label set to the right of the display. Both are transcribed from the page image at 200 dpi (PDF 34 and 36).

## Parameters

- rho: START vigilance threshold, rho in (0, 1). Table 1, PDF 30. Also stated in Section 2.1 as rho in (0, 1), PDF 25 (background, ART in general).
- rho_lb: dual-vigilance lower-bound threshold, with rho_ub > rho_lb > 0. Table 1, PDF 30. Used in DVFA and DDVFA (3.1.5, PDF 36).
- rho_ub: dual-vigilance upper-bound threshold, with 1 > rho_ub > rho_lb. Table 1, PDF 30.
- n: number of input dataset statements. Table 1, PDF 30. No value given.
- Normalizer for the match: length of the unparsed statement. PDF 35. Not a free constant.
- Grammar terminal set for the CMT phenotype non-terminal (25 terminals), Listing 1.1, PDF 33: ataxia, atrophy, auditory, autonomic, behavior, cognitive, cranial_nerve, deformity, dystonia, gait, hyperkinesia, hyperreflexia, hypertonia, hypertrophy, hyporeflexia, hypotonia, muscle, pain, seizure, sensory, sleep, speech, tremor, visual, weakness.
- Grammar terminal set for the biologic process non-terminal (38 terminals), Listing 1.1, PDF 33: Apoptosis, Mitosis, Lipid_metabolism, Symport, Ubl_conjugation_pathway, Glycolysis, Glucose_metabolism, Ion_transport, Unfolded_protein_response, Cell_division, DNA_repair, Cell_adhesion, Notch_signaling_pathway, Protein_biosynthesis, Stress_response, Endocytosis, Transcription, Sodium_potassium_transport, Transcription_regulation, Fatty_acid_metabolism, Host_virus_interaction, Antiviral_defense, Lipid_degradation, Autophagy, Sodium_transport, Immunity, none, Protein_transport, Nucleotide_biosynthesis, Calcium_transport, Transport, Phagocytosis, Inflammatory_response, DNA_damage, Potassium_transport, Carbohydrate_metabolism, Cell_cycle, Innate_immunity. The listing renders underscores in the text layer as spaces, and the page image shows underscores in the code font; the list is transcribed from the image.

## Figures and tables

- Table 1 (PDF 30): shared START notation, 17 symbols with definitions. Schematic.
- Table 2 (PDF 30): UML of TreeNode, fields Symbol (GrammarSymbol) and Children (Vector of TreeNode). Schematic, from Meuth (2007).
- Table 3 (PDF 31): UML of ProtoNode, fields Symbol (NonTerminalGrammarSymbol), Distribution (Dictionary of terminal to float), InstanceCount (Dictionary of terminal to integer), Children (Vector of ProtoNode). Schematic, from Meuth (2007).
- Figure 1 (PDF 32): (a) START relation parse tree of x + y, with oper, op, arg1, arg2 non-terminals and leaves +, x, y; (b) Gram-ART dependency tree with + as root. Schematic, no data.
- Listing 1.1 (PDF 33): EBNF grammar for the CMT disease-protein flat-file data. Schematic.

No data plot or result table appears on these pages.

## Simulations

None on PDF 19 to 36. The experiments are in Sections 4 and 5, which fall outside this segment.

## Claims, predictions, limits

- Authors state that recasting categorical data into real space is "largely unavoidable" and that one-hot and ordinal encodings each distort the data (PDF 21).
- Authors state that START keeps the unlimited capacity and category proliferation of ART, with search-time cost (PDF 29).
- Authors state that storing terminal distributions only at non-terminal positions reduces prototype size "while still encoding" the terminal occurrences (PDF 32).
- Authors state that structural-clone prototypes avoid the Catalan-number blow-up of production combinations, which could be infinite for recursive grammars (PDF 36).
- Authors state that the length normalization discounts longer statements, and that for equal-length grammars the decision only rescales the vigilance values (PDF 35).
- Limit stated by the authors: the ART match rule is the normalization choice, and the paper makes one choice for simplicity (PDF 35).
- Limit stated by the authors: Gram-ART's terminal distributions grow in space and time with large terminal sets (PDF 26).

## Relations

- Builds on: Gram-ART (Meuth 2007), described in Section 2.2 (PDF 25 to 26), and Table 2 and 3 notation from Meuth (2007).
- Builds on: the ART family, including ART1 (Carpenter and Grossberg 1987 and related), FuzzyART (Brito da Silva et al. 2019a), dual-vigilance FuzzyART DVFA (Brito da Silva et al. 2019b), and distributed dual-vigilance DDVFA (Brito da Silva et al. 2020).
- Contrasts with: one-hot and ordinal encodings used by statistical learners (PDF 21 to 22), and the meta-metric approach of Chidananda Gowda and Diday (1991) and Gowda and Diday (1992).
- Uses: Earley parsing with EBNF (Hester and Shinan 2021; JTC 1996), Chomsky (1957, 1961) grammars, Wolpert and Macready (1997) on the cost of search.
- Cites for ART background: Cohen and Grossberg (1983); Grossberg (1980, 1988, 2013, 2019, 2021); Grossberg and Grossberg (1982); Grossberg and Versace (2008); Grossberg (2012); Carpenter and Grossberg (1988).
- Cites for supervised ART variants: Carpenter et al. (1992); Tan (1995). Reinforcement: Subagdja and Tan (2008, 2012). Multimodal: Kim et al. (2021).

## Forward and backward references

- Backward within the segment: the vigilance rho (Table 1, PDF 30) is used in the match test on PDF 34 to 35. The Kronecker delta of (4) is used in (3) (PDF 36). The PMF and instance count of Table 3 are used in the update on PDF 36.
- Forward, not on these pages: the vigilance test and the unsupervised cycle are in Algorithm 1 (full_text line 616, after the start of 3.1.5, so on the page after PDF 36, outside this segment). Algorithm 2, the dual-vigilance cascade, is at full_text line 650, also outside these pages.
- Forward: the datasets (Section 4), results (Section 5), biological discussion (Section 6) and conclusions (Section 7) rely on the START definitions set out here. The paper states that Section 3 describes the derivation of START and its variants (PDF 23).
- Symbols defined elsewhere: the ICVI and cluster validity indices are introduced in Section 2.1 (PDF 24) and used only in passing. The grammar entry point S and the set N of non-terminal symbols are defined in Section 3.1 (PDF 26) and Table 1 (PDF 30).

## Uncertain

- The START match and activation functions are described in prose on PDF 34 to 35. The page image does not show a numbered START match equation, so none is transcribed beyond the ART1 forms (1) and (2).
- Equations (1) and (2) use ||x||_1 for the normalizer. The text on PDF 35 defines it as the length of the unparsed statement, not as an L1 norm of a vector. The reading in the table follows the text.
- The listing text layer loses the underscores of terminal names; the list above follows the page image.

## Page log

page_view: PDF p. 19 — title page; "PAPER" header, journal page 4, chapter title and first two authors (Petrenko, Hier), plus Bone, Obafemi-Ajayi and Timpson. Not bibliography.
page_view: PDF p. 20 — remaining authors (Marsh, Speight, Wunsch), ABSTRACT and keywords. Not bibliography.
page_view: PDF p. 21 — 1. INTRODUCTION, first two paragraphs on precision medicine and categorical data encodings.
page_view: PDF p. 22 — Introduction continued: encoding consequences, ART as incremental neurogenesis clustering, Gram-ART as prior work.
page_view: PDF p. 23 — Introduction continued: START design and variants; the five-item list of contributions; plan of the sections.
page_view: PDF p. 24 — 2. BACKGROUND, 2.1 Adaptive Resonance Theory, first paragraph.
page_view: PDF p. 25 — 2.1 continued (vigilance rho in (0,1), F1 and F2 layers), and 2.2 Gram-ART begins.
page_view: PDF p. 26 — 2.2 Gram-ART continued; 3. METHOD and 3.1 START heading and opening paragraph.
page_view: PDF p. 27 — 3.1.1 Motivation.
page_view: PDF p. 28 — 3.1.1 continued: nested categorical data, language and parsers, START design challenges.
page_view: PDF p. 29 — 3.1.1 end (ART proliferation), 3.1.2 START Algorithm, parse trees and TreeNode and ProtoNode.
page_view: PDF p. 30 — Table 1 (shared START notation) and Table 2 (TreeNode UML); image at 200 dpi.
page_view: PDF p. 31 — Table 3 (ProtoNode UML) and the START parse-tree paragraph.
page_view: PDF p. 32 — Figure 1 (START and Gram-ART trees for x + y) and the prototype PMF paragraph.
page_view: PDF p. 33 — Listing 1.1, the CMT grammar with the phenotype and biologic process production rules.
page_view: PDF p. 34 — 3.1.3 Derivation of the START Match Rule; equations (1) and (2); FuzzyART paragraph; image at 200 dpi.
page_view: PDF p. 35 — 3.1.3 normalization by unparsed statement length; Algorithm 1 reference; 3.1.4 Weight Update opening.
page_view: PDF p. 36 — equations (3) and (4); prototype instantiation; the vigilance-failure rule; 3.1.5 opening; image at 200 dpi.

## Segment check

Counted on the pages with displays (PDF 30 to 36, rendered at 200 dpi): four numbered equations, (1) to (4), on PDF 34 and 36; no unnumbered display; three tables (Table 1 on PDF 30, Table 2 on PDF 30, Table 3 on PDF 31); Figure 1 (PDF 32); Listing 1.1 (PDF 33). The START match rule is prose on PDF 34 to 35, as the note says. PDF 19 to 29 were not rendered; the note's text for them was not image-checked, and the text layer shows no numbered display there.

Checked against the page image (17 items): equations (1) to (4), every term, sign and index, each matching the transcription; rho, rho_lb, rho_ub and n in Table 1 with their ranges; the 17 symbols of Table 1; the fields of Tables 2 and 3; both panels of Figure 1; the 25 phenotype terminals and 38 biologic-process terminals of Listing 1.1; the normalization text on PDF 35; the instantiation and structural-clone text on PDF 36.

Corrected:
- Listing 1.1 phenotype terminal "cranial nerve" to "cranial_nerve" (the page shows the underscore).
- Listing 1.1 biologic-process terminals were written with spaces; restored to the underscored forms printed on PDF 33 (for example Lipid_metabolism, Ubl_conjugation_pathway).

Added:
- PDF 34 says that a single-node input terminal can be read as a one-hot binary vector at its position, so the fuzzy intersection there is the membership of the sample in the weight. The note does not mention this reading.
