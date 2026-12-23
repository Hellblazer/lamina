# Segment 3 of 3: PDF pages 33-47 (printed pp. 32-46)

## Scope

PDF pages 33-47, printed page numbers 32-46 of "Speaker normalization using cortical strip maps: A neural model for steady state vowel categorization" (catalog title, tumbler 1.12.372).

Sections as printed:
- APPENDIX: FUZZY ARTMAP EQUATIONS, PDF pp. 33-35 (printed pp. 32-34).
- REFERENCES, PDF pp. 36-47 (printed pp. 35-46). Bibliography, confirmed on each page.

This part gives the fuzzy ARTMAP equations the paper uses for its supervised category learning, in the appendix. It defines the two ART modules (ART_a for the acoustic input, ART_b for the category label), the map field F^ab that links them, the choice, match and learning laws, and the match-tracking rule. The rest of the segment is the reference list.

## Content by section

**Appendix: Fuzzy ARTMAP equations (pp. 32-34).** States that ARTMAP learns incrementally from binary input (Carpenter et al., 1991), that fuzzy ARTMAP learns stable categories from binary or analog input (Carpenter et al., 1992), and that learning converges because all adaptive weights increase monotonically. The system has two ART modules joined by a map field. During supervised learning a stream of inputs {a(p)} and labels {b(p)} is presented, with b(p) the correct prediction for a(p). Inputs are complement-coded (A1, A2). Each module has an input field F0, a feature field F1 and a category field F2. Weights start at one, meaning uncommitted, and a category becomes committed once chosen. Only the F2^b field is implemented in these simulations, and its nodes are activated directly by category name labels. Fuzzy ART for ART_a needs three parameters: choice alpha > 0, learning rate beta in [0,1], and vigilance rho in [0,1] (p. 32). The category choice (A3), the fuzzy AND (A4), the norm (A5), the winner-take-all choice (A6), the match and reset test (A7), and the learning law (A8) follow. The map field output x^ab (p. 33) has four cases depending on which of F2^a and F2^b is active. Match tracking raises ART_a's vigilance rho_a when the map field output falls below rho_ab times |y^b| (A9), and this forces a memory search. The text calls the overall rule a minimax learning rule, which minimises predictive error while maximising predictive generalisation (p. 33-34). Fast learning (beta = 1) is the regime used in the simulations of this paper (p. 33). With fast learning, the map field weights w^ab_jk become 1 once category J learns to predict label K (p. 34).

**References (pp. 35-46).** Bibliography in alphabetical order, covering auditory cortex anatomy and tonotopy (Formisano et al., 2003; Hackett et al., 1998; Kaas and Hackett, 2000; Morel et al., 1993), pitch coding (Bendor and Wang, 2005; Cariani and Delgutte, 1996a, b; Cedolin and Delgutte, 2005), speaker normalisation and vowel formant data (Peterson and Barney, 1952; Johnson, 1990, 2005; Syrdal and Gopal, 1986; Lee and Rose, 1998; Turner and Patterson, 2003), and ART and ARTMAP work by Carpenter, Grossberg and co-authors (Carpenter et al., 1991, 1992; Carpenter, 1997; Grossberg, 1976a, b, 1978, 1980; Grossberg and Myers, 2000; Grossberg and Repin, 2003). The list also has auditory filterbank papers (Patterson et al., 1987, 1988; Slaney, 1993) and the earlier Ames and Grossberg abstracts (2006, 2007). The 2007 abstract has a near-identical title that ends in "vowel identification", not "vowel categorization".

## Architecture and mechanisms

- ART_a module (pp. 32-34): input field F0^a, feature field F1^a (complement-coded input A, activity x^a), category field F2^a (choice y^a, weights w^a_j, j = 1..2N_a). Choice is winner-take-all with the smallest index winning ties (p. 33).
- ART_b module (p. 32): F0^b, F1^b (x^b), F2^b (y^b, weights w^b_k, k = 1..2N_b). The F2^b field carries category labels directly.
- Map field F^ab (pp. 33-34): links F2^a and F2^b categories through weights w^ab_J, performs match tracking, and signals predictive mismatch through x^ab = 0.
- Match tracking (p. 33-34): vigilance rho_a rises after a predictive mismatch, so that the search for a better ART_a category is forced.
- Complement coding (p. 32): OFF-cell response a^c = 1 - a prevents category proliferation and keeps the input amplitude.

## Equations

| Label as printed | What it defines | Equation transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| (A1) | Complement code of the ON input | a^c_i = 1 - a_i | a: ON input; a^c: OFF input | 33 |
| (A2) | Complement-coded input vector | A = (a, a^c) = (a_1,...,a_M, a^c_1,...,a^c_M) | A: 2M-dimensional input; M: input size | 33 |
| (A3) | Category choice T_j for ART_a node j | T_j(A) = \|A ∧ w_j\| / (alpha + \|w_j\|) | alpha: choice parameter; w_j: adaptive weight of node j | 33 |
| (A4) | Fuzzy AND | (p ∧ q)_i = min(p_i, q_i) | p, q: M-dimensional vectors | 34 |
| (A5) | L1 norm | \|p\| = sum_{i=1}^{M} \|p_i\| | p: M-dimensional vector | 34 |
| (A6) | Winning category index J | T_J = max{T_j : j = 1,...,N} | N: number of F2^a nodes; ties go to the smallest index | 34 |
| (A7) | Match value tested against vigilance | \|A ∧ w^a_J\| / \|A\| ≥ rho means resonance | rho: vigilance | 34 |
| (A8) | Fast-or-slow learning of the chosen weight | w^a_J(new) = beta(A ∧ w^a_J(old)) + (1 - beta) w^a_J(old) | beta: learning rate; beta = 1 is fast learning | 34 |
| (A9) | Map-field predictive mismatch test | \|x^ab\| < rho_ab \|y^b\| | x^ab: map field output; rho_ab: map-field vigilance; y^b: ART_b category output | 35 |

Note on (A9): the text does not state a value for rho_ab, and the PDF text layer and image agree on the form. The map field output x^ab itself is defined in prose, not as a numbered equation, on p. 33: x^ab = y^b ∧ w^ab_J if F2^a category J and F2^b are both active; x^ab = w^ab_J if only F2^a category J is active; x^ab = y^b if only F2^b is active; x^ab = 0 if neither is active.

No displayed equation on these pages is unnumbered. The map-field output cases (p. 33) and the statement that w^ab_jk = 1 for all time under fast learning (p. 34) are set in running prose, not as displayed equations.

## Parameters

| Symbol | Value | Units | Page | Where used |
|---|---|---|---|---|
| alpha | alpha > 0 (no specific value given) | none | 32 | Choice function (A3) for ART_a |
| beta | beta in [0,1]; beta = 1 for fast learning, the regime used in this paper's simulations | none | 32, 33 | Learning law (A8) |
| rho | rho in [0,1] (no specific value given) | none | 32 | Vigilance test (A7) for ART_a |
| rho_ab | map-field vigilance, no value given | none | 34 | Map-field mismatch test (A9) |
| Initial LTM weight | set to 1 ("initially set to one") | none | 32 | Uncommitted categories, all adaptive weights |
| w^ab_jk | set to 1 for all time when category J learns to predict K under fast learning | none | 34 | Map-field weights |

No table of parameters is printed on these pages.

## Figures and tables

- Page 32 refers to "Figure 6" in the sentence that introduces the map field F^ab ("see Figure 6"). The figure is not on pages 33-47 and is not in this segment, so its content is not checked here.
- No other figures or tables on pages 33-47.

## Simulations

None reported on pages 33-47. The text refers to "the present simulations" (p. 32) and to "the simulations in this paper" with fast learning (p. 33), without a protocol, input set or result here. Details of the simulations are not on pages 33-47 and were not checked for this segment.

## Claims, predictions, limits

Stated by the authors on these pages:
- Learning always converges because all adaptive weights are monotonically increasing (p. 32). This is a property of fuzzy ARTMAP as cited, not a result shown in the paper.
- Smaller rho_a gives broader generalisation and higher code compression (p. 33).
- Match tracking sacrifices the minimum generalisation needed to correct a predictive error (p. 33).
- ARTMAP embodies a minimax learning rule (p. 33-34).
- Only F2^b is implemented in these simulations, with nodes driven by category labels (p. 32). This is a limit on what was simulated.

## Relations

- Builds on: Carpenter et al. (1991, ARTMAP; 1992, Fuzzy ARTMAP), cited on p. 32 as the source of the architecture and learning claims. Carpenter (1997) is also in the references.
- Extends or uses: Grossberg (1976a, b, 1978, 1980) for ART-family dynamics. These are cited in the bibliography, not in the appendix text.
- No text on these pages says the paper replaces or contrasts with any other work.
- Ames and Grossberg (2006, 2007) are cited in the bibliography as abstracts under a title close to this paper's own. Their status relative to this paper is not stated here.

## Forward and backward references

- Map field F^ab and figure 6 are referred to on p. 32. Figure 6 is not in this segment.
- "Speech categories" and "vowel" are not defined on these pages. Their definitions are in the main text, outside this segment.
- The category labels b(p) and the ART_a input a(p) are defined on p. 32 and used in (A1)-(A9).
- Parameters alpha, beta, rho were defined on p. 32 and used through (A3), (A7), (A8).
- Later parts are not referred to from these pages.
- Full text check: the full extraction is at `/private/tmp/claude-501/-Users-hal-hildebrand-git-dyad/bd8b7142-99ce-493a-9bbf-799f22621b7a/scratchpad/corpus/text/1.12.372.md`. Symbols from the main text that these equations depend on are defined in pages outside this segment and were not checked here.

## Bibliography pages

PDF pages 36-47 (printed 35-46). Confirmed bibliography by page image. Page 47 holds the last two entries (Zhan and Waibel, 1997; Zoccolan et al., 2007).

## Page log

- page_view: p. 33 — Appendix start, fuzzy ARTMAP intro, complement coding (A1, A2), F-fields, parameter list, choice (A3); printed p. 32
- page_view: p. 34 — Norm and fuzzy AND (A4, A5), choice maximum (A6), match test (A7), learning law (A8), map field output cases, match tracking; printed p. 33
- page_view: p. 35 — Match tracking end, map-field vigilance test (A9), fast-learning weight value; printed p. 34
- page_view: p. 36 — References start (Ames and Grossberg through Carpenter and Grossberg 1991); bibliography; printed p. 35
- page_view: p. 37 — References continued (Carpenter et al. 1992 through Grossberg 1976b); bibliography; printed p. 36
- page_view: p. 38 — References continued (Grossberg 1978 through Grossberg and Williamson 1999); bibliography; printed p. 37
- page_view: p. 39 — References continued (Grunewald and Grossberg through Hudspeth); bibliography; printed p. 38
- page_view: p. 40 — References continued (Imig through Langner); bibliography; printed p. 39
- page_view: p. 41 — References continued (Lee and Rose through Miller); bibliography; printed p. 40
- page_view: p. 42 — References continued (Moore and Jongman through Penagos); bibliography; printed p. 41
- page_view: p. 43 — References continued (Peterson and Barney through Seldon); bibliography; printed p. 42
- page_view: p. 44 — References continued (Slaney through Traunmuller); bibliography; printed p. 43
- page_view: p. 45 — References continued (Tunturi through Zhan and Westphal); bibliography; printed p. 44
- page_view: p. 46 — References continued (Zhan and Waibel); bibliography; printed p. 45
- page_view: p. 47 — References end (Zoccolan et al.); bibliography; printed p. 46

## Segment check

Checked by a second reader against the page images of PDF pp. 33-35 (rendered at 200 dpi) and the text layer of pp. 36-47.

- Counted: 9 numbered equations, (A1) to (A9), on pp. 33-34. Each has a row. 3 parameter values and the stated ranges (alpha, beta, rho), the initial weight of 1, and the unvalued rho_ab. 1 figure reference (Figure 6, not in segment). No simulations, no printed parameter table, no other figures or tables on these pages.
- Added: nothing. All nine equation rows already existed.
- Corrected: the Equations section said two displayed equations were unnumbered, "the norm of the match" and "w^ab_jk = 1". Old: "Two more displayed equations are unnumbered...". New: "No displayed equation on these pages is unnumbered." The x^ab cases and the w^ab_jk = 1 statement are in prose. The norm of the match is (A7), which is numbered.
- Checked against the image, all matched the note: (A1), (A2), (A3) with alpha + |w_j| in the denominator, (A4), (A5), (A6), (A7), (A8), (A9) with |x^ab| < rho_ab |y^b|. Also the j = 1..2N_a and k = 1..2N_b index ranges on p. 32.
- Page log: lines present for every page from 33 to 47. None missing.
- Bibliography (pp. 36-47): checked against the text layer only, not the images. The page-range entries in the log match the text layer.
