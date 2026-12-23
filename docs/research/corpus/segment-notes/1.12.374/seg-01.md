# Biased ART, segment 1 of 3 (PDF pp. 1-16)

## Scope

PDF pages 1-16 of the technical report "Biased ART: A neural architecture that shifts attention toward previously disregarded features following an incorrect prediction", Carpenter and Gaddam, Boston University Technical Report CAS/CNS TR-2009-003, marked "Neural Networks, in press." Pages 1-2 are the title page, acknowledgements, abstract and keywords. Pages 3-16 are the introduction, the background on ART and ARTMAP, the six-point anomaly, and the start of the biased ART proposal. Section 5 (biased ART system specification) and Section 6 (computations and simulations) begin after page 16 and are in later segments. No bibliography appears on these pages; references are cited in the text only (bibliography_pages: none).

Printed headings with pages: Abstract (p. 2); Keywords (p. 2); 1. Introduction (p. 3); 2. ART and ARTMAP (p. 4); 2.1 Complement coding: Learning both absent and present features (p. 4); 2.2 ARTMAP search and match tracking (p. 6); 2.3 ART geometry (p. 9); 3. Anomalous online learning by fuzzy ARTMAP (p. 9); 4. Biased ART (p. 13); 4.1 Biasing against previously active category nodes during attentive memory search (p. 13); 4.2 Biasing against previously active critical features during attentive memory search (p. 13). Acknowledgements (p. 1) name SyNAPSE/DARPA and NSF SBE-0354378 support.

The segment argues that fast online ARTMAP learning can over-weight features that were critical early on, and that this distorts memories and test accuracy when training is not repeated. It uses a six-point hand-worked example (fuzzy ARTMAP) to show the distortion, and then introduces biased ARTMAP (bARTMAP): after a predictive error, a bias signal e grows on the features attended by the wrong node, so that the next search can give weight to previously disregarded features. Bias strength is a parameter lambda; lambda = 0 gives fuzzy ARTMAP.

## Content by section

Abstract and Introduction (pp. 2-3). Claims that bARTMAP is consistently better than fuzzy ARTMAP on small-scale hand-computed examples, two-dimensional online simulations, and benchmarks, including the Boston remote sensing image example (Carpenter, Martens, & Ogas, 2005) and a movie-genre example built in part on the Netflix Prize database, developed for this project. Benchmarks and code are said to be at the CNS Technology Lab website (http://techlab.bu.edu/bART). Default lambda = 10 is said to give near-optimal results on the small and large examples. The authors state that featural biasing should be default in all ARTMAP systems. These simulation results are not on pages 1-16.

Section 2 (p. 4). Reviews ART and ARTMAP: fuzzy ARTMAP (Carpenter et al., 1992), ARTMAP-IC (Carpenter & Markuzon, 1998), Gaussian ARTMAP (Williamson, 1996), ART-EMAP (Carpenter & Ross, 1995), distributed ARTMAP (Carpenter, 1997; Carpenter, Milenova, & Noeske, 1998), and default ARTMAP (Carpenter, 2003). Winner-take-all coding in training and testing is fuzzy ARTMAP; default ARTMAP uses winner-take-all in training and distributed coding in testing. Biased ART is described as a small modular addition to the ART orienting subsystem.

Section 2.1 (pp. 4-5). Complement coding, which the authors compare to retinal ON- and OFF-cells (Schiller, 1982) and to opponent processing (Hurvich & Jameson, 1957). Input components are scaled to 0 <= a_i <= 1; the system input is A = (a | a^c) with 2M components. Figure 1 (p. 5) is a schematic of this.

Section 2.2 (pp. 6-8). ART matching and search, the vigilance parameter rho (baseline set to zero by default, p. 6), and match tracking (Carpenter, Grossberg, & Reynolds, 1991), which raises rho after a predictive error. The Next Input Test is stated. Uncommitted nodes have w_iJ = 1 and do not reset when rho <= 1. Figure 2 (p. 7) is a fuzzy ART search cycle (after Carpenter, Grossberg & Rosen, 1991; ART 1 search cycle after Carpenter & Grossberg, 1987). Figure 3 (p. 8) is the ARTMAP match-tracking circuit, with the Carpenter & Markuzon (1998) MT- decay to below |x|/|A|.

Section 2.3 (p. 9). ART memories as category boxes R_J in M dimensions, with the L1 choice rule, the box size |R_J| as the sum of edge lengths, the reset test |R_J (+) a| > M(1 - rho), and fast-learning expansion R_J^new = R_J^old (+) a. Figure 4a (p. 10) shows fuzzy ART geometry for M = 2.

Section 3 (pp. 9-12). The six-point example (Table 1, p. 11): inputs #1 (0.0, 0.8) red, #2 (1.0, 0.8) red, #3 (0.0, 0.9) blue, #4 (0.8, 0.9) blue, #5 (1.0, 0.4) blue, #6 (0.5, 0.7) blue. Features are age and temperature; the text says the medical example is a prototype. Figure 5 (pp. 11-12) is a fuzzy ARTMAP run with lambda = 0, presented once in order. Panels (a) to (f) show training points, the test map (b), categories R1 (red, after inputs 1-2), R2 (blue, 3-4), R3 (point box, input 5), and the reset of R1 on input 6 with the search moving to R2. The authors say the learning from input 6 overwhelms most early red predictions, and that J=1 and J=2 are defined mainly by temperature. Numeric checks on the panels: |R1| = 1; |R2| = 0.8 < |R1 (+) 4| = 1.1; |R2 (+) 5| = 1.5 > |R1 (+) 5| = 1.4; |R2| = 1 < |R1 (+) 6| = 1.1.

Section 4 (p. 13). Introduces a medium-term memory that shifts attention among input features as well as categories during search. Says this corrects the anomaly in Figure 5.

Section 4.1 (p. 13). Reset alone does not start a search. ART 3 (Carpenter & Grossberg, 1990) implements search by a medium-term memory (MTM) in the F0-to-F2 pathway that biases against a node that has just reset; presented as transmitter depletion or habituation. Figure 6 (p. 14) is the ART 3 search mechanism, a schematic.

Section 4.2 (pp. 13-16). Biased ART and fuzzy ART are the same in F0-F1-F2 during category choice, learning and testing. After node J = J1 gives a wrong prediction, the bias signal e grows on features i = 1 and 2, giving biased input A~ and biased matched pattern x~. After a reset to J = J2, the system can weight feature i = 3 more. Figure 7 (pp. 15-16) shows the match-tracking part (a) and bias-update part (b), and a numerical illustration (c) with lambda = 3.

## Architecture and mechanisms

Stages used on these pages: F0 complement-coded input A = (a | a^c); F1 matched pattern x = A (wedge) w_J; F2 winner-take-all category choice J; orienting subsystem with the rho-driven gain on |A| and the inhibitory input |x| (Figure 2, p. 7); match tracking, which raises rho after R = 1 at rate Gamma (Figure 3, p. 8; Figure 7a, p. 15); a medium-term memory in F0-to-F2 (ART 3, Figure 6, p. 14); the new bias stage with signal e feeding back onto A and x through rectification [.]^+ (Figure 7b, p. 15; Figure 7c, p. 16). Biased ART is presented as one added stage in the ART orienting subsystem and as a biased box geometry: A~ = (u~ | v~^c), w~_J, x~ = A~ (wedge) w~_J with union v~ (vee) v~_J (Figure 4b, p. 10). Cell types are not described; the figures show nodes as schematic circles and bars.

## Equations

Rows are the displayed equations on pp. 1-16, numbered where printed. None of the displayed equations on these pages has an equation number; the label column says "unnumbered". Inline symbols in running text are not rows.

| Label as printed | What it defines | Equation from image | Variables | PDF page |
|---|---|---|---|---|
| unnumbered, Fig. 1 | complement-coded input | A = (A_1 ... A_M \| A_{M+1} ... A_{2M}) = (a \| a^c); a^c = ((1-a_1) ... (1-a_M)) | a, a^c, A, M | p. 5 |
| unnumbered, Fig. 1 | feature vector (ON channel) | (a_1 ... a_i ... a_M) = a | a, a_i, M | p. 5 |
| unnumbered, Fig. 2 caption; Fig. 6 and Fig. 7a-c F1 boxes | matched pattern (component-wise minimum) | x = A ^ w_J | x, A, w_J | pp. 7, 14, 15, 16 |
| unnumbered, p. 6 | uncommitted node, x at match field | x = A (wedge) w_J = A | x, w_J, A | p. 6 |
| unnumbered, p. 6 | uncommitted node does not reset | rho\|A\| - \|x\| = rho\|A\| - \|A\| = (rho - 1)\|A\|; rho\|A\| - \|x\| <= 0 for rho <= 1 | rho, A, x | p. 6 |
| unnumbered, Fig. 2 | total excitatory input to orienting system | rho\|A\| = rho sum_{i=1}^{2M} A_i = rho sum_{i=1}^{M} (a_i + (1 - a_i)) = rho M | rho, A_i, a_i, M | p. 7 |
| unnumbered, Fig. 2 | total inhibitory input from matched pattern | -\|x\| = -sum_{i=1}^{2M} x_i | x_i | p. 7 |
| unnumbered, Fig. 2 | no reset | rho\|A\| - \|x\| <= 0: quiet orienting system, resonance; > 0: r = 1, reset | r | p. 7 |
| unnumbered, Fig. 3 | match criterion | rho\|A\| - \|x\| <= 0, r^c = 1 | r^c | p. 8 |
| unnumbered, Fig. 3 | match tracking | d rho / dt = -(rho - rho-bar) + Gamma R r^c | rho, rho-bar baseline, Gamma rate, R feedback, r^c | p. 8 |
| unnumbered, Fig. 3 caption | rho stops rising and reset fires | rho > \|x\|/\|A\| gives r = 1; rho decays to slightly below \|x\|/\|A\| (MT-) | | p. 8 |
| unnumbered, p. 9 | box corners from weight | (u_J \| v_J^c) = w_J | u_J, v_J | p. 9 |
| unnumbered, p. 9 | box size | \|R_J\| = sum_{i=1}^{M} (v_iJ - u_iJ) | R_J | p. 9 |
| unnumbered, p. 9 | reset test before learning | \|R_J (+) a\| > M(1 - rho) | R_J (+) a | p. 9 |
| unnumbered, p. 9 | fast-learning expansion | R_J^new = R_J^old (+) a | | p. 9 |
| unnumbered, Fig. 4a caption | fuzzy ART weight and reset (M = 2) | w_J = (u_J \| v_J^c); reset if \|R_J (+) a\| > M(1 - rho) | | p. 10 |
| unnumbered, Fig. 4b caption | biased weight, input, matched pattern | w~_J = (u~_J \| v~_J^c); A~ = (u~ \| v~^c); x~ = A~ (wedge) w~_J = ((u~ (wedge) u~_J) \| (v~ (vee) v~_J)^c) | | p. 10 |
| unnumbered, Fig. 4b caption | biased reset test | (\|R~_J (+) R~\| - \|R~\|) > (M - \|R~\|)(1 - rho) | | p. 10 |
| unnumbered, Fig. 5 panels | worked comparisons | \|R_2\| = 0.8 < \|R_1 (+) 4\| = 1.1; \|R_2 (+) 5\| = 1.5 > \|R_1 (+) 5\| = 1.4; \|R_2\| = 1 < \|R_1 (+) 6\| = 1.1 | | p. 12 |
| unnumbered, Fig. 6 | ART 3 reset | rho\|A\| - \|x\| > 0, r = 1 | | p. 14 |
| unnumbered, Fig. 7a | match tracking, biased circuit | d rho / dt = (rho-bar - rho) + Gamma R r^c; match rho\|A\| - \|x\| <= 0, r^c = 1; A~ = A | | p. 15 |
| unnumbered, Fig. 7b | bias update | d e_i / dt = -e_i + Gamma R r [ lambda [ x~_i - \|x\|/(2M) ]^+ - e_i ]^+ | e_i, lambda, Gamma, R, r, x~_i, M | p. 15 |
| unnumbered, Fig. 7b | biased matched pattern and biased input | x~ = [x - e]^+; A~ = [A - e]^+; mismatch rho\|A\| - \|x\| > 0, r = 1 | e, x~, A~ | p. 15 |
| unnumbered, Fig. 7c | reset test on biased quantities | rho\|A~\| - \|x~\| > 0 | A~, x~ | p. 16 |
| unnumbered, Fig. 7 caption | worked ratios, lambda = 3 | J = J_1: rho just above 0.35. J = J_2: \|x\|/\|A\| = 1.5/5 = 0.3 < rho (fuzzy reset); \|x~\|/\|A~\| = 0.881/3.950 = 0.223 < rho (biased reset) | | p. 16 |
| unnumbered, p. 16 | rectification operator | [z]^+_i = max{z_i, 0} >= 0 | z | p. 16 |

Note on the Fig. 7b bias-update row: the printed expression has nested brackets, and the transcription above follows the 200 dpi image of p. 15 as best it reads. The outer [ ]^+ and the inner |x|/(2M) term are read from the image; the bracket placement should be checked against Section 5 when that segment is read.

Note on the Fig. 7c caption: the printed text gives the biased reset as 0.223 < rho and the fuzzy reset as 0.3 < rho, consistent with the text "If rho had been between 0.223 and 0.3, only biased ARTMAP would have reset."

## Parameters

| Symbol | Value | Units | Page | Used in |
|---|---|---|---|---|
| rho-bar (baseline vigilance) | 0 by default | none | p. 6 | Vigilance baseline; maximises generalisation |
| rho (vigilance) | rho <= 1 for uncommitted nodes | none | p. 6 | Reset test (p. 6, Fig. 2) |
| w_iJ (uncommitted weight) | 1 | none | p. 6 | Uncommitted node initial value |
| lambda (bias strength) | 0 gives fuzzy ARTMAP; default 10 | none | pp. 3, 15-16 | Bias signal e (text, p. 3; Fig. 7b, p. 15) |
| lambda (worked illustration) | 3 | none | p. 16 | Fig. 7c numerical example |
| M | 2 for Fig. 4 and the worked box sizes | count | pp. 9-10 | Box size and reset |
| Table 1 inputs | six points listed above | feature units (0 to 1) | p. 11 | Six-point example |
| rho at J = J_1 | just above 0.35 | none | p. 16 | Fig. 7 caption |
| rho threshold | 0.3 (fuzzy) and 0.223 (biased) in Fig. 7 caption | none | p. 16 | Fig. 7 caption |
| Gamma | not given a value on these pages | | pp. 8, 15 | Match tracking and bias rate |

Table 1 (six-point training set) is transcribed in full in Section 3 above.

## Figures and tables

- Fig. 1 (p. 5): complement coding schematic; not data.
- Fig. 2 (p. 7): fuzzy ART search cycle schematic (a to d), with the total excitatory and inhibitory equations; schematic.
- Fig. 3 (p. 8): ARTMAP match-tracking circuit schematic with the rho equation; schematic.
- Fig. 4 (p. 10): fuzzy ART and biased ART box geometry in two dimensions; schematic, with worked box corners.
- Fig. 5 (pp. 11-12): fuzzy ARTMAP (lambda = 0) six-point online run, panels (a) to (f); a hand-computed simulation in two dimensions, with the test-space map in panel (b).
- Fig. 6 (p. 14): ART 3 search mechanism schematic.
- Fig. 7 (pp. 15-16): biased ARTMAP search, panels (a) match tracking, (b) bias update, (c) biased featural attention, with lambda = 3 and worked ratios; schematic with a numerical illustration.
- Table 1 (p. 11): six-point training set; data (hand-chosen).

## Simulations

1. Six-point fuzzy ARTMAP online run (Table 1, Fig. 5, pp. 11-12). Protocol: each of six inputs presented once, winner-take-all coding, fast learning, default baseline vigilance 0, lambda = 0. Reported: categories R1, R2, R3 after inputs 1-5; input 6 resets R1 and activates R2; test map shows blue overwhelming red. Parameter changes: none (lambda = 0 is the unbiased baseline).
2. Biased ARTMAP search illustration (Fig. 7c, p. 16). Protocol: one predictive error at J = J_1, then reset to J = J_2; lambda = 3. Reported: fuzzy ARTMAP ratio 0.3 and biased ratio 0.223 against the same rho window; biased ARTMAP resets where fuzzy ARTMAP does not for rho in (0.223, 0.3). The authors note the full computations are in Section 6.1, which is outside this segment.

No other simulation results are on pp. 1-16; the abstract's large-scale and movie-genre results are in later sections.

## Claims, predictions, limits

Stated by the authors on these pages:
- Fast online ARTMAP learning can distort memories and reduce test accuracy when early critical features are over-weighted, and repeated training presentations would correct this (pp. 3, 9).
- Biased ART reduces the over-emphasis, and bARTMAP performance is consistently better than fuzzy ARTMAP on the examples (p. 3). That claim is tested in later sections.
- The biased mechanism is a small modular addition to the orienting subsystem and could be added to any ARTMAP version (p. 4).
- Default lambda = 10 gives near-optimal results on small and large examples (p. 3), tested later.
- Featural biasing should be default in all ARTMAP systems (abstract, p. 2). This is a conclusion the authors draw from the simulations.

Limits visible on these pages (the note's reading; the authors do not state them as limits): fuzzy ARTMAP is the only comparison used here (p. 4); the anomaly is shown on one six-point set (pp. 11-12); the test-map boundaries in Fig. 5 come from that one run (p. 12).

## Relations

- Builds on: ART (Grossberg, 1999, 2003; Carpenter, 1997) and ARTMAP families: fuzzy ARTMAP (Carpenter et al., 1992); ARTMAP-IC (Carpenter & Markuzon, 1998); Gaussian ARTMAP (Williamson, 1996); ART-EMAP (Carpenter & Ross, 1995); distributed ARTMAP (Carpenter, 1997; Carpenter, Milenova, & Noeske, 1998); default ARTMAP (Carpenter, 2003).
- Match tracking: Carpenter, Grossberg, & Reynolds (1991); MT- decay: Carpenter & Markuzon (1998).
- Complement coding: Carpenter, Grossberg, & Rosen (1991); biology cited as Hurvich & Jameson (1957) and Schiller (1982).
- Search dynamics and medium-term memory: ART 3 (Carpenter & Grossberg, 1990); ART 1 search: Carpenter & Grossberg (1987); fuzzy ART signal function: Carpenter & Gjaja (1994).
- Extends: biased ART adds a bias stage to the search that fuzzy ART and ART 3 do not have on features.
- Contrasts with: fuzzy ARTMAP, which the authors use as the unbiased comparison throughout.
- Cited applications: Caudell et al. (1994); Lisboa (2001); Parsons & Carpenter (2003); the Boston remote sensing example (Carpenter, Martens, & Ogas, 2005).
- Cited as background on ART as cognitive model: Grossberg (1999, 2003); Carpenter (1997).

## Forward and backward references

- Matched pattern x and vigilance rho: defined in Section 2.2, p. 6; used through the biased equations on pp. 13-16.
- Box notation R_J, R~_J, (x) and (+): defined on p. 9 and Fig. 4 (p. 10); the biased analogues are defined by the Fig. 4b caption (p. 10).
- Biased quantities A~, x~ and e: introduced on p. 13 and in Fig. 7 (pp. 15-16); the formal system specification is said to follow in Section 5 (p. 16), outside this segment. Full definitions for Gamma and the bias update should be checked in Section 5 (not in full_text as read here; full_text was not searched for this segment).
- Section 6.1 is referred to on p. 16 for the computations behind Fig. 7c; outside this segment.
- Later parts are said to depend on the biased system specification (Section 5) and the computations in Section 6.1 (p. 16).
- The large-scale benchmark and movie-genre results are referred to in the abstract and introduction (pp. 2-3); they are reported in later segments.

## Page log

page_view: PDF p. 1 — title page, authors, affiliation, Neural Networks in press, TR number, acknowledgements
page_view: PDF p. 2 — abstract and keywords
page_view: PDF p. 3 — section 1 introduction; lambda and default 10
page_view: PDF p. 4 — section 2 ART and ARTMAP; section 2.1 start with complement coding in text (its equation A = (a | a^c) is on p. 5)
page_view: PDF p. 5 — Figure 1 complement-coded input schematic and text on 0 <= a_i <= 1
page_view: PDF p. 6 — section 2.2 ARTMAP search and match tracking; uncommitted node inequalities
page_view: PDF p. 7 — Figure 2 fuzzy ART search cycle (a to d) with orienting equations
page_view: PDF p. 8 — Figure 3 ARTMAP match tracking circuit with d rho / dt equation
page_view: PDF p. 9 — section 2.3 ART geometry; section 3 start; box-size and reset equations
page_view: PDF p. 10 — Figure 4 fuzzy ART and biased ART box geometry, with biased equations in caption
page_view: PDF p. 11 — Table 1 six-point training set; Figure 5 caption
page_view: PDF p. 12 — Figure 5 panels (a) to (f) of fuzzy ARTMAP six-point run, with numeric box comparisons
page_view: PDF p. 13 — section 4 biased ART; 4.1 and 4.2 text
page_view: PDF p. 14 — Figure 6 ART 3 search mechanism schematic
page_view: PDF p. 15 — Figure 7 (a) match tracking and (b) bias update with equations (200 dpi)
page_view: PDF p. 16 — Figure 7 (c) biased featural attention, numeric ratios 0.3 and 0.223, rectification definition

## Bibliography

None of pp. 1-16 is bibliography; the references are cited in text only. bibliography_pages: [].

## Uncertain

- The exact nesting of brackets in the Fig. 7b bias-update equation was read from the page image at 200 dpi; the transcription may not match the printed nesting exactly.
- Gamma: appears in the match-tracking and bias equations with no value on these pages. Its value is not given here.
- The Figure 7 caption says "rho to just above 0.35" for J = J_1; the rho value is an illustration, not a parameter fixed by the text.
- The imgdir was shared with another job, which overwrote the first renders of pages 1-9. All 16 pages were re-rendered at 130 dpi as seg01-NN.png, and pages 1-16 were viewed from those files or from the earlier renders of the same pages. The 200 dpi renders of pages 6-10 and 15-16 were not separately viewed; the equation rows rely on the 130 dpi views plus the p. 15 200 dpi view.

## Segment check

Counted: the displayed equations, labelled rows and figure-label equations on pp. 5-16, read from 170 dpi renders of pp. 5-12, 14-16. The text layer shows no displayed equations on pp. 1-4 or 13, and those pages were not rendered at 170 dpi. The note had 24 equation rows before the check.

Added:
- p. 5, a = (a_1 ... a_i ... a_M), the feature vector in Figure 1.
- pp. 7, 14, 15, 16, the matched pattern x = A ^ w_J (Figure 2 caption, Figure 6 and the F1 boxes of Figure 7a-c).

Corrected:
- p. 7, total inhibitory input: "|x| = sum x_i" to "-|x| = -sum_{i=1}^{2M} x_i". The printed orienting input is negative.
- Parameter table, lambda: "pp. 3, 13" to "pp. 3, 15-16". Page 13 has no lambda. Its bias update is on p. 15 (Fig. 7b) and its worked value lambda = 3 on p. 16.
- Printed headings: Keywords (p. 2) added.

Checked against the page image and found correct: the Fig. 7b bias update, where the outer [ ]^+ encloses lambda[x~_i - |x|/(2M)]^+ - e_i, which closes the bracket question in Uncertain; Fig. 7c reset (rho|A~| - |x~| > 0); Fig. 7b and 7a expressions for x~, A~ and d rho/dt; Fig. 3 match tracking and its caption ratio; Fig. 2 excitatory input rho|A| = rho M; p. 6 uncommitted-node algebra (rho - 1)|A|; p. 9 box size and reset test; Fig. 4b biased weight, input, matched pattern and biased reset; Fig. 6 reset; Fig. 7 ratios 1.5/5 = 0.3 and 0.881/3.950 = 0.223; Fig. 5 panels (d) 0.8 < 1.1, (e) 1.5 > 1.4, (f) 1 < 1.1; Table 1 six points against Figure 5a; rho default 0 and w_iJ = 1; M = 2 for Figure 4; lambda = 3 for Figure 7c; Figure 2, 5, 7 and 4 descriptions.

Gamma is not given a value on pp. 1-16, as the note says.
