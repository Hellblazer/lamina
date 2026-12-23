# 1.12.399 segment 5: PDF pages 73 to 90 (printed pp. 259 to 276)

## Scope

PDF pages 73 to 90, printed pages 259 to 276 (PDF 75 and 77 carry no printed page number; 75 is p. 261 and 77 is p. 263 by sequence). Pages 73 to 90 are all content pages; none is bibliography.

Section headings as printed, with PDF page:
- Continuation of Section XXXIV, the LTM invariance principle (p. 73 to 76, starting with the text "primacy effect in STM", p. 259).
- XXXV. Transient memory span, grouping, and intensity-time tradeoffs (p. 77, PDF 77).
- XXXVI. Backward effects and effects of rate on recall order (p. 78, PDF 78).
- XXXVII. Seeking the most predictive representation: all letters and words are lists (p. 78 to 79, PDF 78 to 79).
- XXXVIII. Spatial frequency analysis of temporal patterns by a masking field: word length and superiority (p. 80, PDF 80).
- XXXIX. The temporal chunking problem (p. 80 to 81, PDF 80 to 81).
- XL. The masking field: joining temporal order to differential masking via an adaptive filter (p. 82, PDF 82).
- XLI. The principle of self-similarity and the magic number 7 (p. 83 to 84, PDF 83 to 84).
- XLII. Developmental equilibration of the adaptive filter and its target masking field (p. 85 to 86, PDF 85 to 86).
- XLIII. The self-similar growth rule and the opposites attract rule (p. 86 to 88, PDF 86 to 88).
- XLIV. Automatic parsing, learned superiority effects, and serial position effects during pattern completion (p. 88 to 90, PDF 88 to 90).

The segment is the middle of the theory chapter. It builds the STM order pattern that the LTM invariance principle gives across F(3), states how that pattern depends on attention and load, and then moves to the masking field F(4) that parses lists into chunks. Figure 6.19 (p. 73) is the chapter's macrocircuit for recognition and recall.

## Content by section

Continuation of XXXIV (PDF 73 to 76). The item field F(3) must store order information in STM in a way that is stable for the LTM filter from F(3) to F(4). Two considerations motivate the design. New items may change the STM pattern, but they must not recode LTM for past order information. The LTM invariance principle (Equation 47, p. 74) requires that all dot products between the STM pattern and an LTM vector be scaled by one factor omega_{i+1} when a new item arrives. Table 6.1 (p. 75) gives the resulting STM values for four item nodes over three times. The normalization rule (Equation 49, p. 75) sets the total STM across F(3) after i items. Equations 50 to 53 (p. 76) turn that rule into closed-form shunting weights and then into a probability form. The chapter says the resulting STM patterns give a primacy effect for short sublists and an STM bow for long lists, and multimodal bows can appear (p. 76). It cites Grossberg (1978a, 1978e, Section 26) for the cases.

XXXV (p. 77). The transient memory span (TMS) K is the longest sublist read out of STM in correct order. Under weak conditions, TMS is shorter than the immediate memory span (IMS), which also benefits from LTM read-out. The text gives TMS ≅ 4 and IMS ≅ 7 as a typical choice, citing Miller (1956). Rehearsing in groups no longer than TMS avoids template feedback from LTM. When presentation is rapid, the weights are partial, mu_i* = mu_i (1 - exp(-lambda_i T_i)) with T_i = t_i - t_{i-1} (Equation 54), and the STM traces follow (Equations 55 and 56). This gives an intensity-time tradeoff (Bloch's law, Repp 1979), which can leave some items out of STM entirely.

XXXVI (p. 78). A change in relative item durations changes the STM pattern across F(3), and through the filter the pattern across F(4). The text says this can change perception: a longer later vowel can alter the perceived prior consonant (Miller and Liberman, 1979; Schwab et al., 1981). A uniform fast rate can make an STM bow (Grossberg, 1978a). If attention must be switched to the items as they are presented, the items near the list beginning and end may be recalled worst (Grossberg and Stone, 1986b; Reeves and Sperling, 1986; Sperling and Reeves, 1980). The section has no displays.

XXXVII (p. 78 to 79). The LTM invariance principle gives order in STM without destabilizing the filters. The question is how F(4) chooses which filtered sublist codes predict the future, and how it groups the event list into sublists. The answer is a set of design claims. Predictive chunks get the largest STM activity. Less predictive chunks are masked by more predictive ones, but they stay uncommitted by learning. The masking compresses the LTM code, yields a magic number 7 (Miller 1956), and sets the STM reset time scale for the unmasked subfield. Predictive recognition chunks stay uninhibited by rehearsal. Only other predictive chunks, or nonspecific gain changes from attention shifts, can inhibit them. The central claim is that "all letters and words are lists," so no common verbal unit such as phoneme, syllable, letter or word has a privileged existence in F(4). The section says this does not deny top-down expectancies that make a subject respond to letters rather than words (p. 79).

XXXVIII (p. 80). The masking field F(4) amplifies the STM of chunks representing longer sublists, at the expense of shorter ones, up to an optimal length. The same mechanism can serve spatial vision (Ganz 1975; Robson 1975). The text cites Samuel et al. (1982, 1983) on the word length effect in word superiority, and quotes Samuel et al. (1983, p. 322) on evidence supporting longer words. It says the predictions of Grossberg (1978e) are not yet tested, some concerning neuronal development of the masking field.

XXXIX (p. 80 to 81). The temporal chunking problem: a novel list of familiar items is processed item by item before the list is fully presented, so item familiarity could block chunking. The text reviews earlier masking models: Weisstein (1968, 1972), Ganz (1975, a special case of Equation 6), Grossberg (1969c), and Grossberg and Levine (1975). Their masking runs by subfields with different numbers of sites, spatial interaction strengths, or shunting signals. A linear signal function lets structural biases win over intensity; a sigmoid signal function lets large initial activities win, so structure and stimulus factors compete (p. 82, text of XXXIX). The sequence masking principle (p. 83) requires that broader regions of F(3) selectively excite F(4) nodes with larger parameters (Figure 6.20).

XL (p. 82). Equation 57, a special case of Equation 34, is the masking-field competitive form. A node with more coding sites B_i, a larger shunting signal F_i, or larger spatial frequencies C_ik and E_ik can mask nodes with smaller parameters. Masking by these parameters is not contrast enhancement, which the text says is set by the signal function f(w) (Grossberg 1973). The text says a sigmoid f lets nodes with large initial activities mask nodes with larger parameters, and a linear f cannot. Masking occurs between subfields, and nodes within a subfield share parameters.

XLI (p. 83 to 84). Figure 6.20 (p. 83) is a schematic of the masking field, adaptive filter and item field. Section XLI states the self-consistency constraint: a node with more sites B_i must not cancel the masking effect of its smaller spatial frequency E_ik. Nodes with more sites need broader interactions. This is a case of the principle of self-similarity (Grossberg 1969e, 1982d). Nodes with larger parameters are excited only by longer sublists and are inhibited only by other long-list nodes, so they remain active long enough to sample more future events. The text ties self-similarity to Miller's magic number seven (1956): the total length of lists a subfield can code grows with the sublist length its nodes can chunk. It cites Grossberg (1978e) for word recognition, code compression, recall clustering, and planned motor commands.

XLII (p. 85 to 86). The conditionable pathways from F(3) to F(4) must come from growth rules simple enough for development. Four properties are stated: (1) list representation, the unordered sets of items up to a maximal list length are initially represented; (2) masking parameters increase with list length up to an optimal length; (3) masking hierarchy, a node can mask nodes for its sublists; (4) list selectivity, a node tuned to an n-item list is not supraliminally activated by much shorter lists. Random growth gives the first three. Each item node sends many randomly distributed pathways to F(4) list nodes, each with small contact probability p. The number of contacts per list node is Poisson (Equation 58, p. 86). With K < lambda < K + 1, P_k rises for 1 <= k <= K and falls for k >= K, so lists up to length K are represented and nearby nodes cluster around their sublists. The hypergeometric distribution is said to work similarly (p. 86).

XLIII (p. 86 to 88). Property 4 comes from cell size. A list node is a population of neurons with many sites, and each neuron with more pathways needs larger cell volume to dilute input from each pathway, so most of the k pathways must be active to fire. Larger volumes carry more surface for pathways and longer interactions. Two growth routes keep cells from being overloaded. (1) A developmental spectrum of cell sizes, each cell with membrane organelles that migrate and differentiate into receptors, regulated to keep the internal Na+/K+ ratio low (Patterson and Purves 1982). (2) Random pathway growth, followed by a self-similar use-and-disuse rule: cells contacted by more pathways get abnormal internal milieu and grow until the signal returns to normal (Grossberg 1969e). The text favors route (2). The growth rule means only item lists that occur during the critical growth period are well chunked, which the text says may be relevant to second language learning (p. 87). The "opposites attract" rule (Grossberg 1978e, Section 45) says excitatory sites attract inhibitory pathways and inhibitory sites attract excitatory pathways, so balanced on-center off-surround pathways result (p. 88). Equation 59 (p. 88) is the masking-field STM equation, with coefficients D_|J|, F_|J|, G_|K|, H_|K cap J| and connection weights p_ji^(J), and two growth constraints. The text says Cohen and Grossberg (1986a, b) simulated these properties, and does not report them here.

XLIV (p. 88 to 90). The masking field parses a list into the sublist grouping that best survives mutual masking. Learned LTM traces favor whole familiar lists, which can make a sufficiently large sublist activate the whole-list code (pattern completion). Sublists at the beginning and end of a list tend to activate the whole-list code, because the STM order pattern has primacy and recency (Section XXXIV). Rumelhart and McClelland (1982) report serial bowing in word recognition, which the text says their model does not explain without auxiliary hypotheses (Lawry and LaBerge 1981 for related data). Different parsings follow from different practiced sublists. Once a parsing is active it feeds template feedback to F(3). Word superiority (Johnston and McClelland 1974) is attributed to long-list parameters, with a trade-off between reaction time to activate the list code and its feedback strength. Samuel et al. (1982, 1983) support the list-length prediction. The text compares its theory with Rumelhart and McClelland (1982): item and list levels replace letter and word levels; the theories differ in levels and in the parametric biases used for sublists. The section ends with attention as a modulator of the word superiority effect (p. 90, text cut at the page foot).

## Architecture and mechanisms

Item field F(3) (p. 74, 76): shunting competitive network with STM traces x_i^(3) and normalization by total capacity M (Equation 49). Its STM pattern across items is the input to the adaptive filter (Equation 46, P_i).
Adaptive filter F(3) to F(4) (p. 74): LTM vectors z_j, sampled through linear feedforward signals (Equation 47).
Masking field F(4) (p. 82 to 88): nodes with parameters B_i, F_i, C_ik, E_ik, D, and a list-length rule (Equations 57, 58, 59). Masking uses signal functions f (p. 82, 88). Lists of length k are chunked by random Poisson pathways with mean lambda (p. 86).
Growth mechanisms (p. 87): cell volume set by a developmental spectrum or by a self-similar use-and-disuse growth rule that acts on internal Na+/K+ concentration. The text names Patterson and Purves (1982) and Grossberg (1969e).
Rate-dependent partial activation (p. 77): mu_i* = mu_i(1 - exp(-lambda_i T_i)), a Bloch's-law tradeoff.
Figure 6.19 (p. 73): macrocircuit of semantic network, list parsing in STM (masking field), item and order in sensory and motor STM, iconic features, visual object recognition, self-generated auditory feedback, inputs and outputs. The stages are F_S(5), F_S(4), F_S(3), F_S(2), F_S(1), F_M(3), F_M(2), F_M(1), V*.
Sequence masking principle (p. 83), self-similarity (p. 84, 86), opposites attract (p. 88), and the use-and-disuse growth rule (p. 87) are the constraints that the chapter sets on F(4).

## Equations

Labels as printed. "untagged" means the display carries no printed number. The chapter's text names some of these by number (noted in the last column of the row).

| Label as printed | What it defines | Equation as transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| (46) | STM pattern across F(3) after time t_i | P_i = (x_1^(3), x_2^(3), ..., x_i^(3)) | P_i, x_j^(3) | 74 |
| (47) | LTM invariance: relative dot products unchanged by a new item | P_i(t_{i+1}) . z_j(t_i) = omega_{i+1} P_i(t_i) . z_j(t_i) | omega_{i+1}, P_i, z_j | 74 |
| untagged (named as Equation 48 in text, p. 76) | STM after items r_1 to r_j | x_i^(3)(t_j) = mu_i prod_{k=i+1}^{j} omega_k | mu_i, omega_k | 75 |
| (49) | Total STM after i items | S_i = mu_1 phi_i + M(1 - phi_i) | S_i, mu_1, phi_i, M | 75 |
| untagged (named as Equation 50 in text, p. 76) | Total STM as sum over items | S_i = sum_{j=1}^{i} mu_j prod_{k=j+1}^{i} omega_k | S_i, mu_j, omega_k | 76 |
| untagged (named as Equation 51 in text, p. 77) | Shunting weight omega_k | omega_k = (S_k - mu_k)/S_{k-1} = (mu_1 phi_k + M(1 - phi_k) - mu_k)/(mu_1 phi_{k-1} + M(1 - phi_{k-1})) | omega_k, S_k, mu_k, phi_k, M | 76 |
| untagged (named as Equation 52 in text, p. 76) | Closed form of STM across F(3) for all time | x_i^(3)(t_j) = mu_i prod_{k=i+1}^{j} [ (mu_1 phi_k + M(1 - phi_k) - mu_k) / (mu_1 phi_{k-1} + M(1 - phi_{k-1})) ] | mu_i, phi_k, M | 76 |
| (53) | Probability form | P_i(t_j) = p_i prod_{k=i+1}^{j} (1 - p_k), with P_i(t_j) = x_i^(3)(t_j) S_j^{-1} and p_i = mu_i S_i^{-1} | P_i, p_i, p_k, S_j | 76 |
| untagged (named as Equation 54 in text, p. 77) | Partial activation under rapid presentation | mu_i* = mu_i (1 - exp(-lambda_i T_i)), T_i = t_i - t_{i-1} | mu_i*, lambda_i, T_i | 77 |
| untagged (named as Equation 55 in text, p. 77) | STM with partial weights | x_i^(3)(t_j) = mu_i* prod_{k=i+1}^{j} omega_k* | mu_i*, omega_k* | 77 |
| untagged (named as Equation 56 in text, p. 77) | Partial-weight omega_k* | omega_k* = (mu_1* phi_k + M(1 - phi_k) - mu_k*)/(mu_1* phi_{k-1} + M(1 - phi_{k-1})) | omega_k*, mu_k*, phi_k, M | 77 |
| (57) | Masking-field competitive form, special case of Equation 34 | dx_i/dt = -A x_i + (B_i - x_i)[I_i + sum_k f_k(x_k) C_ki] - (x_i + D)[J_i + sum_k f_k(x_k) E_ki], i = 1..n | x_i, A, B_i, C_ki, D, E_ki, I_i, J_i, f | 82 |
| (58) | Poisson number of pathway contacts per list node, with K < lambda < K + 1 | P_k = lambda^k e^{-lambda} / k! | P_k, lambda, K | 86 |
| untagged (named Equation 59 in text, p. 88) | Masking-field STM | d/dt x_i^(J) = -A x_i^(J) + (B - x_i^(J))[sum_{j in J} I_j p_ji^(J) + D_{|J|} f(x_i^(J))] - (x_i^(J) + C) sum_{m,K} g(x_m^(K)) F_{|J|} G_{|K|} H_{|K cap J|} | x_i^(J), A, B, C, I_j, p_ji^(J), D, f, g, F, G, H | 88 |
| untagged (growth constraints of Equation 59, text p. 88) | Constraints on coefficients | sum_{j in J} p_ji^(J) = constant; sum_{m,K} F_{|J|} G_{|K|} H_{|K cap J|} = constant | p_ji^(J), F, G, H | 88 |

Page 75 carries the untagged STM expression (Equation 48) and Equation 49.

On the p. 76 image, the first fraction of Equation 51 has S_{k-1} in its denominator, and the row above follows the image.

## Parameters

Values printed on these pages:
- phi_0 = 1 (p. 75), the load parameter at zero items. Stated as positive, decreasing, and tending to 0 as i grows.
- TMS ≅ 4 and IMS ≅ 7 (p. 77), as a typical choice, citing Miller (1956).
- M >= mu_1 (p. 75), stated as an inequality. No value.

Symbolic constants with no value on these pages:
- M (STM capacity of F(3)), mu_i (attention at storage), mu_1 (first-item attention), phi_i (load parameter; the homogeneous case phi_i = theta^i with 0 < theta < 1 on p. 75, no value of theta), omega_k (shunting weight), lambda_i (rate of activation, p. 77), T_i (inter-presentation time, p. 77), lambda (mean pathway contacts, p. 86), K (optimal chunk length, p. 86, the integer with K < lambda < K + 1), p (small contact probability, p. 86), A, B, C, D, E_ik, F_i, G, H, I_j, J_i, p_ji^(J), f, g (p. 82, 88), A_i, B_i, C_ki, D_|J|, and the appendix-free forms above. None has a value on pp. 73 to 90.

Table 6.1 (p. 75) lists the STM values symbolically: x_1 = mu_1 at t_1; at t_2, x_1 = mu_1 omega_2 and x_2 = mu_2; at t_3, x_1 = mu_1 omega_2 omega_3, x_2 = mu_2 omega_3 and x_3 = mu_3. Four columns, three rows, with zeros where a node has not yet been activated.

## Figures and tables

- Figure 6.19 (p. 73): macrocircuit schematic, no data.
- Table 6.1 (p. 75): symbolic STM values under the LTM invariance principle, not data.
- Figure 6.20 (p. 83): schematic of item field, masking field and adaptive filter, no data.

## Simulations

None in these pages. Section XLIII (p. 88) cites Cohen and Grossberg (1986a, b) for computer simulations of the masking field, and says they demonstrate the desired properties. The simulations are not reported in these pages.

## Claims, predictions, limits

Stated by the authors in these pages:
- Attention to items at storage (mu_i) and load (phi_i) fix the STM order pattern (p. 75 to 76). Rapid presentation gives an intensity-time tradeoff (Bloch's law) that can leave items out of STM (p. 77).
- The TMS is shorter than the IMS, and rehearsal in groups no longer than TMS avoids template feedback (p. 77).
- The STM pattern gives a primacy effect for short sublists and an STM bow for long lists (p. 76).
- A change in rates can change perception contextually (p. 78).
- All letters and words are lists, and no common verbal unit has a privileged existence in F(4) (p. 79).
- Word-length effect predicted, with Samuel et al. (1982, 1983) cited as supporting data (p. 80 and p. 90).
- Masking-field self-similarity gives the magic number 7 (p. 84).
- Cell growth tuned to pathway number, and the opposites-attract rule for inhibitory pathways (p. 87 to 88), are stated as predictions about development.
- Pattern completion from whole-list codes and the sublist parse depend on learned LTM (p. 89).
- The text says "several other predictions" in Grossberg (1978e) are not yet tested (p. 80).

Limits stated in these pages: the masking-field connection rules are predictions about development (p. 85 and p. 88). The text says the simulations of Cohen and Grossberg are cited, not reported (p. 88). The text says the Rumelhart and McClelland model does not explain serial bowing without auxiliary hypotheses (p. 89).

## Relations

Builds on or extends (cited as printed in these pages): Grossberg 1969c (masking and speed-up), Grossberg 1969e (self-similarity and cell homeostasis), Grossberg 1973 (contrast enhancement and signal functions), Grossberg 1978a, 1978e (STM bows; theory of human memory, Section 26 and Section 45), Grossberg 1982d (self-similarity), Grossberg and Levine 1975 (masking model), Levine and Grossberg 1976 (neutralization), Grossberg and Stone 1986b (attention-switch bows), Cohen and Grossberg 1986a, b (masking-field simulations).

Contrasted with (as printed): Rumelhart and McClelland (1982) and McClelland and Rumelhart (1981) on letter and word levels and word-length; Lawry and LaBerge (1981); Johnston and McClelland (1974) for word superiority; Ganz (1975) and Weisstein (1968, 1972) for masking; Samuel et al. (1982, 1983) for the word-length effect.

Cited as related: Miller (1956) for TMS and IMS and the magic number; Repp (1979) for Bloch's law; Miller and Liberman (1979), Schwab et al. (1981) for vowel-consonant perception; Reeves and Sperling (1986), Sperling and Reeves (1980) for attention-switch bows; Robson (1975) for spatial frequency; Patterson and Purves (1982) for membrane organelles.

## Forward and backward references

Backward, defined elsewhere (location from the whole-document note's Equations section, not from a fresh search of full_text): Equation 6 and 7 (STM and LTM equations, p. 13); Equation 9 and 10 (signal functions, p. 14); Equation 22 and 23 (shunted activation and reaction time, p. 29); Equation 29 to 34 (competitive forms, p. 43 to 47); the signal-function forms f(w) and g(w) (Figure 6.13, p. 45). The text on p. 75 calls phi_i the load parameter introduced at Equation 49 (defined on this segment). Equation 44 (the learned map, untagged display p. 69) is named again on p. 70.

Forward, used here and needed by later parts: Section XLVI and XLVII (rhythm, amnesia) follow after p. 90 and are not in this segment. Section XLIV depends on Equations 57 and 59 and on the STM order pattern from Equations 48 to 53. The chapter says that the summary of temporal coding is incomplete and that motor-command chunking is not yet built (the limit sentence in Section XLVI, outside this segment).

## Page log

page_view: p. 73 — Figure 6.19 macrocircuit (PDF 73), continuation of Section XXXIV text. No displays other than the figure.
page_view: p. 74 — Equations 46 and 47, LTM invariance principle, with the text "primacy effect in STM" continuing from p. 73.
page_view: p. 75 — Equation 48 (untagged), Equation 49, Table 6.1 with its caption. Text on phi_i and the homogeneous field.
page_view: p. 76 — Equation 50 (untagged), Equation 51 (untagged; denominator S_{k-1}), Equation 52 (untagged), Equation 53, and the text on primacy and bows.
page_view: p. 77 — Section XXXV heading and text; TMS and IMS values; Equations 54 to 56 (untagged partial-activation displays) and Bloch's law.
page_view: p. 78 — Section XXXVI text (rate and recall order) and the start of Section XXXVII heading.
page_view: p. 79 — Section XXXVII text (all letters and words are lists). No displays.
page_view: p. 80 — Section XXXVIII heading and text (word-length effect); Section XXXIX heading. No displays.
page_view: p. 81 — Section XXXIX text (temporal chunking problem). No displays.
page_view: p. 82 — Section XL heading and text; Equation 57 with its tag.
page_view: p. 83 — Figure 6.20 (schematic) and the start of Section XLI heading. No equations.
page_view: p. 84 — Section XLI text (self-similarity, magic number 7). No displays.
page_view: p. 85 — Section XLII heading and the four properties of the growth rules. No displays.
page_view: p. 86 — Section XLII text (Poisson pathways); Equation 58 with its K criterion; Section XLIII heading.
page_view: p. 87 — Section XLIII text (cell growth, self-similar use-and-disuse rule). No displays.
page_view: p. 88 — Section XLIII text (opposites attract); Equation 59 (untagged) and the growth-constraint displays; Section XLIV heading.
page_view: p. 89 — Section XLIV text (pattern completion, serial bowing). No displays.
page_view: p. 90 — Section XLIV text (word superiority, comparison with Rumelhart and McClelland). No displays.

All pages 73 to 90 viewed. Pages 73 and 90 were viewed at 130 dpi; pages 74 to 77, 82, 86 and 88 were viewed at 200 dpi for the displays.

## Segment check

Counted on pp. 73 to 90: 14 displayed equations (Equations 46, 47, 49, 53, 57, 58 with tags; untagged displays 48, 50, 51, 52, 54, 55, 56, and 59 with its two growth constraints), Table 6.1 (p. 75), Figure 6.19 (p. 73), Figure 6.20 (p. 83). Every one has a row or a section entry in the note. Printed headings XXXV to XLIV are all present in the note; the image check covered XXXV (p. 77), XL (p. 82), XLI (p. 83), XLIII (p. 86) and XLIV (p. 88).

Added: nothing. Every counted item was already in the note.

Checked against the page image: Equations 46, 47, 49, 50, 51, 52, 53, 54, 55, 56, 57, 58, 59 and its growth constraints (every term, sign, index and the Equation 58 criterion K < lambda < K + 1); parameters phi_0 = 1, TMS about 4, IMS about 7, M >= mu_1; Figure 6.19 stage labels and caption; Figure 6.20 schematic; the simulation statement on p. 88 (cited, not reported).

Corrected:
- Page 75 sentence: "Page 75 carries no displayed equation other than the untagged STM expression above, and the display is at p. 75 as printed." changed to "Page 75 carries the untagged STM expression (Equation 48) and Equation 49." Equation 49 is on p. 75, as the equation table already said.
- Equation 57 gloss: "a special case of Equation 34 with g equal to f" changed to "a special case of Equation 34." The page does not state g = f.

Page log: a line exists for every page from 73 to 90. No page was missing.
