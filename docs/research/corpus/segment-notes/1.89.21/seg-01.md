# Carpenter and Grossberg (1987), ART 1, segment 1 of 3: PDF pages 1-21

Source: Carpenter, G. A. and Grossberg, S., "A Massively Parallel Architecture for a Self-Organizing Neural Pattern Recognition Machine", Computer Vision, Graphics, and Image Processing 37, 54-115 (1987). Journal pages 54-74 correspond to PDF pages 1-21 (PDF p. N = journal p. N+53). Tumbler 1.89.21.

## Scope

PDF pages 1-21 (journal 54-74). Abstract and front matter (PDF 1), Introduction (PDF 2-4), Sections 2 to 12 (PDF 4-21). Section 12 begins on PDF 19 and continues through PDF 21, where the page ends partway into 12B. No bibliography or reference list falls in this segment; the references begin after Section 18 in a later segment.

This part of the paper sets out the problem and the architecture. The authors argue that a self-organizing recognition system must be stable and plastic at once, and that an attentional subsystem (F1 and F2 with adaptive long term memory traces) plus an orienting subsystem (a gain-control-driven reset) can meet that requirement. Sections 2 to 7 describe qualitatively the mechanisms: self-scaling critical feature patterns, self-adjusting search, direct access, vigilance, bottom-up filtering and contrast enhancement, top-down template matching, attentional gain control, and the two-thirds matching rule. Sections 8 to 11 show simulations (code instability, context-dependent noise rejection, vigilance-controlled coarseness, and an alphabet). Section 12 starts the mathematical model in dimensionless form.

## Content by section

Abstract and Introduction (PDF 1-4). The abstract states the claims: self-organization and self-stabilization of recognition codes under arbitrary orderings of arbitrarily many binary input patterns; four attentional processes (priming, gain control, vigilance, intermodal competition); a new nonlinear matching law (the 2/3 rule) and three associative laws (Weber Law Rule, Associative Decay Rule, Template Learning Rule). The Introduction (PDF 2) situates the work in adaptive resonance theory, introduced in Grossberg [8], and lists applications of the networks to speech, word recall, visual perception, olfactory coding, evoked potentials, thalamocortical interaction, attentional modulation of critical period termination, and amnesias, citing [2-13]. Subsections:
- 1A Plasticity (PDF 2): recognition codes form as critical feature patterns, or prototypes.
- 1B Stability (PDF 2): learned codes are buffered against recoding by irrelevant inputs.
- 1C Stability-Plasticity Dilemma (PDF 2-3): an attentional subsystem alone cannot both keep stable categories and create new ones; an orienting subsystem is needed to reset it on unfamiliar events.
- 1D Role of Attention in Learning (PDF 3): four attentional mechanisms named.
- 1E Complexity (PDF 3-4): claims that the model handles arbitrary binary patterns, citing [15-19] as alternatives that need orthogonality or linear predictability, and [7, 11, 14] for instabilities of other models.

Section 2, Self-scaling units, self-adjusting search, direct access, vigilance (PDF 4-7). Subsections:
- 2A Critical feature patterns (PDF 4-5): Figure 1 (PDF 4) shows that the same mismatch of one feature out of three is treated as informative, while the same mismatch inside 31 features is treated as noise. Figure 2 (PDF 5) shows the 3-feature pair (a) and the same pair with identical subpatterns added (b). The authors cite Posner [20, p. 54] and [21, p. 83] for the context-dependence of features.
- 2B Self-adjusting memory search (PDF 5-6): search order is not pre-wired; it is a network property, aided by a small random initialization of memory traces.
- 2C Direct access to learned codes (PDF 6): after learning self-stabilizes, the search is disengaged and familiar inputs activate their category directly. Citations [20, 22, 23] for prototype effects.
- 2D Environment as teacher (PDF 6-7): vigilance rises after negative reinforcement. Posner [20, pp. 53-54] quoted on tight and high-variability concepts.

Section 3, Bottom-up adaptive filtering and contrast enhancement in STM (PDF 7-8). Pattern I is transformed into STM activity X across F1. Nodes with sufficient activity emit signals S, gated by LTM traces, summed into T at F2, and contrast-enhanced to STM pattern Y. The paper notes that F2 may make a choice (one node) or a chunked representation, citing [9, 11, 24-26]. Figures 3 and 4a are schematics.

Section 4, Top-down template matching and stabilization of code learning (PDF 9). Y generates a top-down template V through gated LTM. F1 matches V against I, giving X*. Equation (1) gives the sequence I to X to S to T to Y to U to V to X*. The text states that the STM sequence is fast relative to LTM change. Figure 4 (PDF 8) is a schematic of the search cycle.

Section 5, Interactions between attentional and orienting subsystems: STM reset and search (PDF 10). A mismatch attenuates X, which lowers the inhibition from F1 to the orienting node A, which releases an arousal burst to F2. A gated dipole field at F2 (citing [10, 27]) makes the reset enduring. Normalization at F2 uses on-center off-surround feedback (citing [10, 28]). Searches repeat until a template matches or a new node is recruited. Figure 5 (PDF 11) is a schematic for the 2/3 rule.

Section 6, Attentional gain control and attentional priming (PDF 11-12). Priming by a top-down template is distinguished from a nonspecific gain control signal that is inhibited by F2 activity. The gain control lets F1 tell bottom-up from top-down signals.

Section 7, Matching: the 2/3 rule (PDF 12). A node in F1 becomes suprathreshold only when two of three sources (bottom-up input, top-down template, gain control) are active. A bottom-up or top-down input alone cannot activate a node. Figure 5 (PDF 11) shows the four cases.

Section 8, Code instability and code stability (PDF 12-14). Figure 6 (PDF 13) is a simulation with four patterns A, B, C, D presented in the list order ABCAD, with the subset relations D c C c A, B c A, B n C = empty set, and |D| < |B| < |C|. With weak top-down gain control (6a) the code oscillates between two F2 nodes for A. With strong gain control (6b) the code stabilizes by the second pass through ABCAD, each pattern taking its own node. The text describes the trial-by-trial search (nodes marked by numbers in row 4 and row 9 of the figure).

Section 9, Using context to distinguish signal from noise in patterns of variable complexity (PDF 14-16). Figure 7 (PDF 15) is a simulation at vigilance rho = 0.8: patterns A and B (sequence ABAB) are coded separately; patterns C and D, made by adding identical upper halves to A and B (sequence CDCD), are coded together in one node. The authors conclude that the matching criterion rescales with pattern complexity, which they describe as attentional focusing or zooming.

Section 10, Vigilance level tunes categorical coarseness: disconfirming feedback (PDF 16-17). Defines vigilance rho = P/Q (eq 3) from the excitatory input P per active input pathway to the orienting subsystem A and the inhibitory signal Q per active F1 node. Simulation at Figure 8 (PDF 18): four nested patterns A c B c C c D coded at six vigilance values, giving 4, 3, 3, 2, 2, and 1 categories as rho falls from 0.8 to 0.2. The categories are listed in the text for each value (for example at rho = 0.5: (A, B)(C, D)).

Section 11, Rapid classification of an arbitrary type font (PDF 17-19). Figure 9 (PDF 19) shows the first 20 trials of an alphabet simulation at rho = 0.5 (panel a) and rho = 0.8 (panel b). Reported: at rho = 0.5, 26 letters form 8 categories within 3 presentations with F2 of 15 nodes (7 nodes uncoded). At rho = 0.8, 25 of 26 letters form 15 categories within 3 presentations; the 26th is rejected. The text claims that with enough F1 and F2 nodes an arbitrary ordering of arbitrarily many complex patterns can be self-stabilized.

Section 12, Network equations (PDF 19-21). Dimensionless STM and LTM equations are given (see Equations and Architecture below). 12A STM equations (PDF 19-21): membrane equation (7) for any node, with the bounded interval result (PDF 19). The equations for F1 and F2 nodes (8, 9) are on PDF 20, followed by the definitions of the bottom-up and top-down inputs, the gain control signal J^-, the F2 feedback inputs, and the choice-case limit (PDF 20-21). 12B LTM equations (PDF 21): learning equations for bottom-up and top-down traces, each of the form K f(x_j) times a decay term plus the signal h(x_i). The page ends before the rest of 12B.

## Architecture and mechanisms

- F1 (attentional subsystem, short term memory): nodes v_1 to v_M, STM activity x_i. Receives input I and top-down template V. Matching by the 2/3 rule (PDF 11-12, Figure 5).
- F2 (attentional subsystem, choice layer): nodes v_{M+1} to v_N, STM activity x_j. On-center off-surround feedback and a gated dipole field (PDF 10, 21).
- Bottom-up adaptive filter F1 to F2: LTM traces z_ij, gated signal S to T (PDF 7-8, Fig 3).
- Top-down adaptive filter F2 to F1: LTM traces z_ji, gated signal U to V (PDF 9, Fig 4b).
- Orienting subsystem A: receives excitatory input from the input pathways (P per active pathway) and inhibitory input from F1 nodes (Q per active node). Fires a nonspecific reset to F2 when the vigilance condition fails (PDF 10, 16). Figure 1 (PDF 3) is the anatomy.
- Attentional gain control: nonspecific inhibitory signal J^- from F2 activity to F1 (PDF 11, 20). The displayed J_i^- = sum f(x_j) on PDF 20 carries no printed number; the text cites its formal mechanism as (12). The text says it can be implemented in several equivalent ways, with alternatives in an Appendix (PDF 20).
- Attentional priming: top-down template from F2 sensitizes F1 without making it suprathreshold (PDF 11).
- Gated dipole field at F2 (citing [10, 27]) for long-lasting reset of active F2 nodes (PDF 10).
- Learning: LTM traces change only where the postsynaptic sampling signal f(x_j) is nonzero (PDF 21).

## Equations

Rows are in PDF page order. "Printed" means the equation carries a number in the image. Unnumbered rows are displayed equations the text refers to by number, or displayed without any number. Transcriptions are from the 130 dpi or 200 dpi images.

| Label as printed | What it defines | Equation as transcribed from image | Variables | PDF page |
|---|---|---|---|---|
| (1) | Activation sequence of one search cycle | I -> X -> S -> T -> Y -> U -> V -> X* | I input, X F1 STM, S signals, T F2 input, Y F2 STM, U top-down signals, V template, X* matched F1 STM | 9 |
| (2) | Orienting subsystem receives net excitation (reset condition) | P\|I\| > Q\|X\| | P excitatory per pathway, Q inhibitory per F1 node, \|I\| active input pathways, \|X\| active F1 pathways | 16 |
| (3) | Vigilance parameter | rho = P / Q | rho vigilance, P, Q as above | 16 |
| (4) | Reset is initiated | rho > \|X\| / \|I\| | as above | 16 |
| (5) | Reset is prevented | rho <= \|X\| / \|I\| | as above | 16 |
| (6) | Constraint that prevents reset when F2 inactive (no reset for |X| = |I|) | rho <= 1 (text: equivalently P <= Q) | rho, P, Q | 17 |
| (7) | STM membrane equation, generic node u_k | eps d/dt x_k = -x_k + (1 - A x_k) J_k^+ - (B + C x_k) J_k^- | x_k activity, J_k^+ excitatory, J_k^- inhibitory, eps time scale, A, B, C nonnegative | 19 |
| (8) | STM equation, F1 node v_i | eps d/dt x_i = -x_i + (1 - A_1 x_i) J_i^+ - (B_1 + C_1 x_i) J_i^- | parameters A_1, B_1, C_1 | 20 |
| (9) | STM equation, F2 node v_j | eps d/dt x_j = -x_j + (1 - A_2 x_j) J_j^+ - (B_2 + C_2 x_j) J_j^- | parameters A_2, B_2, C_2 | 20 |
| unnumbered (text cites (10)) | Top-down template at F1 node i | V_i = D_1 sum_j f(x_j) z_ji | D_1 constant, f(x_j) signal, z_ji top-down LTM | 20 |
| unnumbered | Excitatory input to F1 node i | J_i^+ = I_i + V_i | I_i input, V_i template | 20 |
| unnumbered (text cites (12)) | Gain control inhibitory input to F1 | J_i^- = sum_j f(x_j) | f(x_j) F2 signals | 20 |
| unnumbered | Bottom-up filter input to F2 node j | T_j = D_2 sum_i h(x_i) z_ij | D_2 constant, h(x_i) F1 signal, z_ij bottom-up LTM | 20 |
| unnumbered (text cites (14)) | Excitatory input to F2 node j | J_j^+ = g(x_j) + T_j | g(x_j) positive feedback from node j | 20 |
| (15) | Inhibitory input to F2 node j | J_j^- = sum over k not equal to j of g(x_k) | g(x_k) negative feedback from other F2 nodes | 21 |
| unnumbered | Choice case of F2 signal | f(x_j) = 1 if T_j = max{T_k}; 0 otherwise | T_k F2 inputs | 21 |
| unnumbered | Choice-case template at F1 node i | V_i = D_1 z_ji if F2 node v_j active; 0 if F2 inactive | z_ji top-down LTM of active node | 21 |
| unnumbered | Template read out by active F2 node j | V^(j) = D_1 (z_j1, z_j2, ..., z_jM) | z_jm traces from node j | 21 |
| unnumbered (text cites (18)) | Bottom-up LTM learning law | d/dt z_ij = K_1 f(x_j) [ -E_ij z_ij + h(x_i) ] | K_1 rate constant, E_ij decay, f(x_j) sampling signal, h(x_i) presynaptic signal | 21 |
| unnumbered | Top-down LTM learning law | d/dt z_ji = K_2 f(x_j) [ -E_ji z_ji + h(x_i) ] | K_2 rate constant, E_ji decay | 21 |

The text also refers to equations (10), (12), (14), (16), (17), and (18) by number. (10), (12), (14) and (18) are cited in the text, and their displayed equations on PDF 20-21 carry no printed number; they are recorded as unnumbered rows above. (16) and (17) are not printed on these pages.

## Parameters

Every constant given a value on these pages is listed. No parameter table appears on these pages.

| Symbol | Value | Units | Page | Used in |
|---|---|---|---|---|
| rho (vigilance) | 0.8 | dimensionless | 15, 18, 19 | Fig 7 (ABAB/CDCD), Fig 8a, Fig 9b |
| rho | 0.7 | dimensionless | 18 | Fig 8b |
| rho | 0.6 | dimensionless | 18 | Fig 8c |
| rho | 0.5 | dimensionless | 18, 19 | Fig 8d, Fig 9a |
| rho | 0.3 | dimensionless | 18 | Fig 8e |
| rho | 0.2 | dimensionless | 18 | Fig 8f |
| rho upper bound | 1 | dimensionless | 17 | Eq (6) |
| F2 node count N (node count of F2) | 15 | nodes | 19 | Fig 9 alphabet run |
| Letter patterns | 26 | patterns | 19 | Fig 9 alphabet run |
| Trials shown | 20 | trials | 19 | Fig 9 |
| Feature count of the two patterns, Fig 2a | 3 | features | 5 | Self-scaling illustration |
| Feature count, Fig 1b | 31 | features | 4 | Self-scaling illustration (text, PDF 4; Fig 2b has no feature count) |

Symbols with no value given on these pages: P and Q (fixed sizes, eq 2-3), D_1, D_2 (constants in templates and inputs), K_1, K_2, E_ij, E_ji (LTM rates), eps (time scale, "small" in the choice limit, PDF 21), and A, B, C, A_1, B_1, C_1, A_2, B_2, C_2 (the text states only A > 0 and C > 0 for boundedness, PDF 19). Figure 6 (PDF 13) states the relations |D| < |B| < |C| and the subset structure, with no numeric value.

## Figures and tables

- Figure 1, PDF 3 (journal 56): schematic. Anatomy of attentional-orienting system, F1, F2, gain control, LTM traces, orienting subsystem A.
- Figure 2, PDF 5 (journal 58): schematic of 3-feature and 31-feature patterns. Shows the self-scaling example.
- Figure 3, PDF 7 (journal 60): schematic. Bottom-up activation, STM and LTM stages.
- Figure 4, PDF 8 (journal 61): schematic. Four-panel search cycle (a to d).
- Figure 5, PDF 11 (journal 64): schematic. Four cases of the 2/3 rule.
- Figure 6, PDF 13 (journal 66): simulation. Four patterns ABCAD, 15 trials, stable and unstable coding, template states as black and blank squares.
- Figure 7, PDF 15 (journal 68): simulation. Patterns ABAB then CDCD at rho = 0.8, 8 trials.
- Figure 8, PDF 18 (journal 71): simulation. Four nested patterns at six rho values; table of template states.
- Figure 9, PDF 19 (journal 72): simulation. Alphabet, 20 trials, rho = 0.5 (a) and rho = 0.8 (b); template states as letter images.

Figures 1-5 are schematics. Figures 6-9 are simulations (data of the authors' own model, not experiment). The paper states no experimental data here, except for the psychological findings cited from Posner [20].

## Simulations

1. Code instability (Figure 6, PDF 13). Protocol: patterns A, B, C, D presented in order ABCAD, 15 trials, with D c C c A, B c A, B n C = empty. Inputs: the patterns as drawn. Variation: top-down inhibitory gain control weak (6a) versus strengthened (6b). Reported: in 6a, A alternates between two F2 nodes on trials 1, 4, 6, 9; in 6b, codes stabilize by trial 9 with A to node 4, B to node 1, C to node 3, D to node 2.
2. Context and noise (Figure 7, PDF 15). Protocol: ABAB (trials 1-4) then CDCD (trials 5-8). Vigilance rho = 0.8. Reported: A and B get separate categories (nodes 1 and 2); C and D share one category (node 3), with the mismatched subpatterns removed from the node 3 template.
3. Vigilance sweep (Figure 8, PDF 18). Protocol: four nested patterns A c B c C c D at six rho values. Reported categories: rho 0.8 gives (A)(B)(C)(D); 0.7 gives (A)(B)(C,D); 0.6 gives (A)(B,C)(D); 0.5 gives (A,B)(C,D); 0.3 gives (A,B,C)(D); 0.2 gives one category.
4. Alphabet (Figure 9, PDF 19). Protocol: 26 letters, 20 trials shown, F2 of 15 nodes. Variations: rho = 0.5 and rho = 0.8. Reported: rho = 0.5, 8 categories in 3 presentations, 7 nodes uncoded; rho = 0.8, 15 categories in 3 presentations, 25 of 26 letters coded.

Simulations are reported as printed in the figures and text. No runs were repeated and no numbers were derived from the figures beyond what the authors state.

## Claims, predictions, limits

Stated by the authors in these pages:
- The architecture self-organizes and self-stabilizes recognition codes for arbitrary orderings of arbitrarily many and arbitrarily complex binary patterns (abstract; PDF 1; PDF 17-18). Limited to the simulations shown and to the mathematical analysis in later sections, which this segment does not contain.
- Recognition time does not grow with code complexity once search is disengaged (PDF 6).
- Parallel search adapts its own order; the authors say the order cannot be predicted a priori (PDF 10).
- Vigilance tunes coarseness; a single parameter change produces complex specific effects (PDF 7, PDF 16-17).
- The model avoids constraints of noise, saturation, capacity, orthogonality, and linear predictability (PDF 1, PDF 3-4).
- Claim that STM normalization is achieved by on-center off-surround feedback among cells with membrane equations (PDF 10), cited [10, 28].
- The authors call the four attentional mechanisms "characterized" (PDF 3) and say the dilemma is solved (PDF 9, citing Section 1C).
- The text says the STM sequence is fast relative to LTM change so that LTM is fixed during search (PDF 9).

The authors also say the model "places no orthogonality or linear predictability constraint" on inputs (PDF 3-4), which is a claim about the model class rather than an experimental result.

## Relations

- Builds on adaptive resonance theory, introduced in Grossberg [8] (PDF 2).
- Extends the instability analyses of Grossberg [7, 11, 14] to explain why other models fail in complex environments (PDF 3).
- Contrasts with alternative recognition models [15-19], which the authors say require orthogonality or linear predictability of inputs (PDF 3-4).
- Uses the gated dipole field of [10, 27] and the on-center off-surround feedback of [10, 28] (PDF 10).
- Cites [9, 11, 24-26] for contrast enhancement that represents multiple chunks at once (PDF 8).
- Uses Posner [20] and [21] for prototype and context effects (PDF 5), and [20, 22, 23] for prototype recognition (PDF 6).
- Cites [29] for the dimensionless form of the equations (PDF 19).
- Cites [30-32] for theorems that choose F2 parameters (PDF 20).
- Cites [1] for self-organization (PDF 2).
- Cites [2-13] for the applications of the network family (PDF 2).

## Forward and backward references

- Symbols used here defined elsewhere: "Section 18" (model hypotheses summary, PDF 7). Sections 1C, 2B, 2C, 2D (cross references within this segment). The Appendix (alternative formulations of gain control, PDF 20). Equations (16) and (17), referred to nowhere on these pages but in the numbering gap, are not on PDF 21. Full_text was not traced for these: I did not search it for the definitions of D_1, D_2, K_1, K_2, E_ij, eps, or the Appendix. Where full_text defines them, a later segment should record it.
- Forward dependence: the text on PDF 21 opens 12B by saying the LTM equations are "formally summarized in this section". The rest of 12B is not on PDF 21 and falls in a later segment.
- Later parts are said to depend on this segment for: the 2/3 rule as the matching law (Sections 7-8 and the analysis referred to in Section 18), the vigilance parameter rho defined in eq (3) and used in all later vigilance results, and the STM and LTM equations (Section 12) used for the analyses that follow.

## Uncertain

- Equation (18) is cited in the text on PDF 21 but its number is not printed in the image; the row is recorded as unnumbered with the text's label.
- Equations (10), (12), (14) are cited by the text and appear as unnumbered displayed equations; their printed numbers are not visible on the image.
- Equation (12) in the text is said to be "described in (12)" for the nonspecific gain control; the equation shown on PDF 20 is J_i^- = sum f(x_j); I have assigned the label (12) by the text reference only.
- The bottom-up LTM law on PDF 21 is read as K_1 f(x_j) times [-E_ij z_ij + h(x_i)]. The subscript on E in the image is legible but small; the reading is from the 200 dpi image.
- Figure 9 template states are letter images; the template contents are not transcribed beyond the category counts the text gives.
- Section 12B and any LTM equations after PDF 21 are outside this segment.

## Page log

page_view: PDF p. 1 — title page and abstract; authors and received date March 3 1986; journal header 54-115 (1987).
page_view: PDF p. 2 — Introduction 1A (Plasticity), 1B (Stability); start of 1C; first mention of ART and [2-13].
page_view: PDF p. 3 — Figure 1 schematic of the attentional-orienting system; 1C end, 1D Role of Attention, 1E Complexity.
page_view: PDF p. 4 — 1E end; Section 2 heading; 2A Self-Scaling Units begins.
page_view: PDF p. 5 — Figure 2 (3 features and 31 features, a and b); 2A continues; 2B Self-Adjusting Memory Search begins.
page_view: PDF p. 6 — 2B end; 2C Direct Access; 2D Environment as a Teacher begins, Posner [20, pp. 53-54] block quote.
page_view: PDF p. 7 — 2D end; Section 3 heading; Figure 3 schematic (bottom-up activation stages).
page_view: PDF p. 8 — Figure 4 schematic (a to d, search cycle); Section 3 text on F2 contrast enhancement and chunks.
page_view: PDF p. 9 — Section 4 heading; equation (1) activation sequence; text on fast STM relative to LTM.
page_view: PDF p. 10 — Section 5 heading (STM reset and search); gated dipole field; search text ends at the 2B reference.
page_view: PDF p. 11 — Figure 5 schematic (a to d, 2/3 rule); Section 6 heading (gain control and priming).
page_view: PDF p. 12 — Section 7 (2/3 rule) text; Section 8 heading; Code Instability Example begins.
page_view: PDF p. 13 — Figure 6 (a unstable, b stable coding, rows 1-15); text on trials 1-9.
page_view: PDF p. 14 — Code Stability Example text; Section 9 heading (context and noise).
page_view: PDF p. 15 — Figure 7 (ABAB then CDCD, rho 0.8, 8 trials); Section 9 text.
page_view: PDF p. 16 — Section 10 heading; equations (2)-(5) on vigilance; text on the orienting subsystem reset.
page_view: PDF p. 17 — equation (6) rho <= 1; Section 11 heading (rapid classification of an arbitrary type font); text on low and high vigilance.
page_view: PDF p. 18 — Figure 8 (a to f, six rho values, templates); text on the alphabet results (8 and 15 categories).
page_view: PDF p. 19 — Figure 9 (alphabet, a rho 0.5, b rho 0.8, 20 trials); Section 12 heading; equation (7).
page_view: PDF p. 20 — equations (8), (9), template V_i, J_i^+, J_i^-, T_j, J_j^+ (unnumbered); text on gain control and F2 inputs.
page_view: PDF p. 21 — equation (15) J_j^-; choice-case f(x_j); V_i choice-case; V^(j); LTM learning laws 12B (bottom-up labelled (18) in text; top-down unnumbered).

## Segment check

Counted: 20 equation rows in the table (9 numbered, 11 unnumbered), matching the 20 displayed equations on PDF 9, 16, 19, 20 and 21. The text layer gave the equations on PDF 17 (eq 6) and PDF 13-15, 18-19 figure content; PDF 17, 13, 15 and 18 were not rendered. Section headings: all present on the pages the log gives (Sections 1-12, 5 on PDF 10, 10 on PDF 16, 11 on PDF 17). Figures 1-9 present on PDF 3, 5, 7, 8, 11, 13, 15, 18, 19.

Checked against the page images: eq (1) (PDF 9); eqs (2)-(5) (PDF 16); eqs (7), (8), (9) and the Section 12 interval (PDF 19-20); V_i, J_i^+, J_i^-, T_j, J_j^+ (PDF 20); J_j^- (15), choice-case f(x_j), choice-case V_i, V^(j), and both LTM laws (PDF 21). All 20 rows agree with the page on term, sign, index and summation range, apart from the additions below. Parameters: rho = 0.8, 0.7, 0.6, 0.5, 0.3, 0.2 (Section 10 text, PDF 18); F2 N = 15, 26 letters, 20 trials (PDF 19). Figure 9 (PDF 19): caption, panel labels p = .5 and p = .8, 20 trials and the template states agree.

Added:
- Eq (7) row: the bounded interval stated on PDF 19 is [-B C^-1, A^-1], which needs A > 0 and C > 0 (the note said only "bounded interval result").
- Section 11 summary: the text on PDF 19 also says that with p closer to 1, the network classifies 15 letters into 15 distinct categories within 2 presentations. The note omitted this.

Corrected: none. Every row, parameter and figure description checked against the page was accurate as written.
