# Segment 4 of 4: PDF pages 52 to 66

## Scope

PDF pages 52 to 66 of "A Survey of Adaptive Resonance Theory Neural Network Models for Engineering Applications" (tumbler 1.12.391). Printed page numbers match the PDF numbers. Page 52 opens mid-paragraph, inside the discussion of the default ARTMAP actor update that begins on an earlier page. Pages 52 to 55 are the survey's closing body text: advantages of ART (Sec. 5), open problems (Sec. 6), code repositories (Sec. 7), and the conclusions (Sec. 8). Pages 55 to 66 are the reference list. Page 55 holds the end of the conclusions, the acknowledgment, and the first references.

Section headings as printed:

- 5. Advantages of ART (p. 52): 5.1 Speed (p. 52); 5.2 Configurability (p. 52); 5.3 Explainability (p. 52); 5.4 Parallelization and hardware implementation (p. 53)
- 6. ART challenges and open problems (p. 53): 6.1 Input order dependency (p. 53); 6.2 Vigilance parameter adaptation (p. 53); 6.3 New metrics (p. 53); 6.4 Distributed representations (p. 54); 6.5 Dichotomy of match- and error-based learning (p. 54)
- 7. Code repositories (p. 54)
- 8. Conclusions (p. 55); Acknowledgment (p. 55); References (p. 55 to 66)

The part of the survey on these pages is a retrospective. It argues that ART's strengths are speed, configurability through vigilance, explainable templates and parallel hardware, and it lists the unsolved problems: order dependence, vigilance adaptation, new metrics, distributed codes, and the match versus error learning dichotomy.

## Content by section

- p. 52, the opening lines: a continuation of the default ARTMAP discussion. The affirmative case updates only the actor, by eq. (234). In the negative case a match tracking procedure, MT- (Carpenter & Markuzon, 1998), lowers fuzzy ART's baseline vigilance slightly for that input presentation and the search restarts. Learning in every mode follows fuzzy ART's dynamics (Sec. 2.1.3). The text does not define u_max, I, J or i on these pages.
- 5.1 Speed (p. 52): ART 1 and fuzzy ART need work linear in the number of samples N per epoch and in the feature count d and category count k per presentation, giving O(Ndk). The worst case, one category per sample, is O(N^2 d). Cited to Granger et al. (1998), and summarised in Majeed et al. (2018) and Meng et al. (2014, 2016). Online operation is stated as the reason ART suits streaming data. These are complexity statements in prose, not numbered equations.
- 5.2 Configurability (p. 52): the vigilance rho is named as the most influential parameter, controlling resonance and whether a category may learn. The number of clusters need not be fixed in advance. Cited to Wunsch II (2009).
- 5.3 Explainability (p. 52): templates can be read and their category boundaries plotted. Cited to Carpenter & Tan (1995), Healy & Caudell (2006) and Tan (1997). The text contrasts this with black-box networks.
- 5.4 Parallelization and hardware (p. 53): optoelectronic, analog, VLSI and memristive implementations are listed with their citations (Blume & Esener 1995; Caudell 1992; Wunsch II 1991; Wunsch II et al. 1993; Ho et al. 1994; Serrano-Gotarredona & Linares-Barranco 1996; Serrano-Gotarredona et al. 1998; Tsay & Newcomb 1991; Versace et al. 2012). GPU work is cited as Martinez-Zarzuela et al. (2007, 2009, 2011) and Kim & Wunsch II (2011). The text says the match and activation calculation per category parallelises, although the algorithm is incremental.
- 6.1 Input order dependency (p. 53): order dependence is an open problem for incremental and agglomerative methods. Mitigations are listed by family: pre- and post-processing, max-min clustering (Tou & Gonzalez 1974; Dagher et al. 1998, 1999), genetic algorithms, feature-based ordering, featural biasing, voting (Amis & Carpenter; Carpenter & Markuzon 1998; Lim & Harrison), split/merge/delete (Lughofer 2008), merging heuristics (Isawa et al. 2008a,b, 2009), validity-index vigilance tests (Brito da Silva & Wunsch II 2017), and VAT ordering (Bezdek & Hathaway 2002; Brito da Silva & Wunsch II 2018). The authors say the order problem stays open, most of all for random order.
- 6.2 Vigilance parameter adaptation (p. 53): vigilance is called the most important parameter and is often set ad hoc. Adaptation schemes listed: activation maximization, confliction minimization and hybrid rules (Meng et al. 2013, 2016); particle swarm with validity indices (Smith & Wunsch II 2015; Kennedy & Eberhart 1995; Xu & Wunsch II 2009); vigilance as a function of category size (Isawa et al. 2008b, 2009); fuzzy membership (Majeed et al. 2018).
- 6.3 New metrics (p. 53): non-binary, non-continuous and categorical data need new metrics or representations. Grammar inference and NLP are cited (Meuth 2009). Mixed-type data is addressed by Lam et al. (2015). Lavoie (1999), on p. 54, is cited for varying the activation function with vigilance or time, which changes the search order but not the model dynamics.
- 6.4 Distributed representations (p. 54): winner-take-all selection causes category proliferation and limits capacity (Parrado-Hernandez et al. 2003; Wunsch II 2009). The text points to distributed architectures in Tables 4 and 6, which are not on these pages.
- 6.5 Dichotomy of match- and error-based learning (p. 54): Wunsch II (2009) conjectures that match-based learning (Hebbian and ART) and error-based learning (backpropagation) are a false dichotomy. Hybrids are cited: Izquierdo et al. (2001), Su & Liu (2002, 2005), using gradients on ART parameters. The text calls a system doing both a remaining challenge.
- 7. Code repositories (p. 54): six sources, listed as printed: github.com/ACIL-Group; techlab.bu.edu/main/article/software; ntu.edu.sg/home/asahtan/downloads.htm; http://www2.imse-cnm.csic.es/~bernabe; ee.bgu.ac.il/~boaz/software.html; libtopoart.eu. No code was checked.
- 8. Conclusions (p. 55): the survey covers ART for clustering, classification, regression and reinforcement learning. It describes each model's motivation, dynamics, code representation and long-term memory. It states that the field is mature and still has room to grow.
- Acknowledgment (p. 55): funding from the Missouri S&T Mary K. Finley Endowment and Intelligent Systems Center, CAPES (BEX 13494/13-9), the Army Research Laboratory, the DARPA Lifelong Learning Machines program, and Cooperative Agreement W911NF-18-2-0260.
- References (p. 55 to 66): bibliography, alphabetical, Amis to Zadeh. Cited works on these pages include the ART and ARTMAP family (Carpenter and Grossberg 1987a,b, 1990; Carpenter et al. 1991a,b,c, 1992, 1995, 1998; Carpenter 2003 on default ARTMAP; Carpenter & Markuzon 1998 on ARTMAP-IC), Grossberg's foundational papers (1976a,b, 1980, 2013), and the GPU, hardware and hierarchical ART works. The bibliography is not summarised further.

## Architecture and mechanisms

- Actor update of the default ARTMAP type (p. 52, eq. 234): only the actor is updated on a correct action, and a match tracking procedure, MT-, runs on an incorrect one. MT- slightly decreases the baseline vigilance for the presentation and restarts the search.
- Fuzzy ART learning dynamics (Sec. 2.1.3) are reused for every learning mode (p. 52).
- No new circuit stage, cell type or pathway is introduced on these pages.

## Equations

| Label as printed | What it defines | Equation transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| (234) | Actor update in the affirmative case of the default ARTMAP type: the actor entry u_{J,i} is u_max when i = I and 0 otherwise. The page does not say what J and i index. | u_{J,i} = u_max if i = I; u_{J,i} = 0 otherwise | u_{J,i}: actor entry; u_max: value named in the equation, not defined on pp. 52 to 66; I, J, i: not defined on pp. 52 to 66 | 52 |

Only one numbered equation is on these pages. The page also has complexity expressions, O(Ndk) and O(N^2 d), in running text. They are not numbered and are listed under Content by section. Section 5.1 defines N, d and k in prose.

## Parameters

None. These pages give no numerical constant with a value. The vigilance parameter is named in 5.2 and 6.2 without a value; the symbol rho appears only in 5.2. u_max is named in eq. (234) without a value.

## Figures and tables

None on pages 52 to 66. The text cites Tables 4 and 6 (p. 54), which are outside this segment. The text also cites Sec. 2.1.3, 3.1.15 and 6.1 by number.

## Simulations

None. The pages report no experiments, protocols or results.

## Claims, predictions, limits

- Authors' claims: ART is fast, linear in N per epoch and in d and k per presentation (O(Ndk)); configurable through vigilance; explainable through templates; parallelisable; and suited to online and streaming data (5.1 to 5.4).
- Authors' stated limits: order dependence is open (6.1); vigilance adaptation is open, especially online (6.2); new metrics are needed for non-vector data (6.3); winner-take-all limits capacity and drives category proliferation (6.4); the match versus error learning question is unresolved (6.5).
- The authors conclude that, although the field is mature, it has room to grow (p. 55).

## Relations

Works the text names as building on, extending or contrasting with the ART family (as printed):

- Carpenter & Markuzon (1998): MT- match tracking, used in the actor update on p. 52.
- Granger et al. (1998): the complexity analysis that 5.1 summarises.
- Wunsch II (2009): the configurability, explainability and hardware theme, and the match versus error conjecture of 6.5.
- Brito da Silva & Wunsch II (2017, 2018), Meng et al. (2013, 2016) and Isawa et al. (2008b, 2009): the vigilance and ordering methods surveyed in 6.1 and 6.2.
- Izquierdo et al. (2001) and Su & Liu (2002, 2005): the match- and error-based hybrids in 6.5.
- Martinez-Zarzuela et al. (2007, 2009, 2011), Kim & Wunsch II (2011): GPU ART implementations (5.4).

## Forward and backward references

- Eq. (234) is numbered in the survey's sequence, so the actor model it belongs to is introduced before p. 52. The symbols u_max, I, J, i and u_{J,i} are not defined on pages 52 to 66. A search of full_text for "u_{max}", "u_max" and "umax" found no definition. The definition is probably on p. 51 or earlier, in segment 3. I did not confirm that on the page.
- Sec. 2.1.3 (fuzzy ART learning dynamics) and Sec. 3.1.15 (default ARTMAP) are cited on p. 52. Sec. 6.1 is cited on p. 53, in 5.4. All three are defined earlier in the survey.
- Tables 4 and 6 (p. 54) are referenced for distributed architectures. They are outside this segment.
- Later parts are not on these pages. The survey ends on p. 66.

## Uncertain

- Eq. (234) is the only numbered equation here. The meaning of u_max, I and the surrounding actor model comes from the text before p. 52, which I did not read in this segment. The note states only what the printed equation says.
- The bibliography entries are listed by page. I did not check each DOI.
- The gate counts 6 line-end "(N)" labels in the segment text layer against 1 equation row. Five of the six are the closing numbers of DOI or volume strings in the reference list (for example "(90)", "(68)", "(96)", "(65)", "(91)"), not equation labels. The only numbered equation on pages 52 to 66 is eq. (234). The brief says not to invent rows, so the table has one row. The gate's equation-row check will still fail on this segment for that reason.

## Page log

page_view: PDF p. 52 — end of the default ARTMAP actor update with eq. (234), MT- sentence, Sec. 5 (5.1 to 5.3)
page_view: PDF p. 53 — Sec. 5.4 hardware and GPU, Sec. 6 (6.1 to 6.3)
page_view: PDF p. 54 — Sec. 6.3 end, 6.4, 6.5, Sec. 7 code repositories
page_view: PDF p. 55 — Sec. 8 conclusions, acknowledgment, start of references (Amis to Andonie); bibliography from here
page_view: PDF p. 56 — references, Andonie to Brannon (bibliography)
page_view: PDF p. 57 — references, Brito da Silva to Carpenter (bibliography)
page_view: PDF p. 58 — references, Carpenter to Eiben (bibliography)
page_view: PDF p. 59 — references, Elnabarawy to Healy (bibliography)
page_view: PDF p. 60 — references, Ho to Knuth (bibliography)
page_view: PDF p. 61 — references, Koltchinskii to Martinez-Zarzuela (bibliography)
page_view: PDF p. 62 — references, Martinez-Zarzuela to Rummery (bibliography)
page_view: PDF p. 63 — references, Sanchez to Tan (bibliography)
page_view: PDF p. 64 — references, Tan to Versace (bibliography)
page_view: PDF p. 65 — references, Verzi to Yap (bibliography)
page_view: PDF p. 66 — references, Yap to Zadeh (bibliography; last page of the document)

## Segment check

Counted: numbered equations on pages 52 to 66, read from the page image of p. 52 and the text layer of the rest. One numbered equation, (234). The DOI and volume numbers in the reference list that the gate counts as "(N)" are not equations. Added: nothing. The equation table already had the one row.

Image checks, against a 200 dpi render of p. 52 and p. 54:
- Eq. (234): piecewise form confirmed. u_{J,i} = u_max if i = I; 0 otherwise. Matches the row.
- O(Ndk), O(N^2 d) and k = N in 5.1: confirmed in the image, unnumbered running text. Matches.
- 5.2 vigilance rho and 5.3 cited authors: confirmed in the image. Matches.
- 6.3 Lavoie (1999) and the activation-function passage: confirmed. Matches.
- 6.4: Parrado-Hernández et al. (2003) and Wunsch II (2009); Tables 4 and 6 referenced. Confirmed. Matches.
- 6.5: Wunsch II (2009) conjecture; Izquierdo et al. (2001); Su & Liu (2002, 2005). Confirmed. Matches.
- 7 Code repositories: six entries, as printed, confirmed. Matches.

Not image-checked: the remaining prose and the bibliography entries on pp. 55 to 66, which I checked against the text layer only. Parameters and figures: none on these pages, confirmed by the text layer of pp. 52 to 66.

Corrected by the second verification (report at /private/tmp/claude-501/-Users-hal-hildebrand-git-dyad/bd8b7142-99ce-493a-9bbf-799f22621b7a/scratchpad/corpus/verifyseg/1.12.391-04.md): the eq. (234) variable glosses, the Sec. 6.1 page reference (p. 53, not p. 52), and the rho note in Parameters. The image checks above were of the equation and the 5.1 to 5.3 passages only; the rest of the claims were checked against the text layer.
