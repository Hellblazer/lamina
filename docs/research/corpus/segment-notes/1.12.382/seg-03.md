# Segment 3 of 3, PDF pp. 39-55 (printed pp. 37-53)

## Scope

PDF pages 39 to 55, printed pages 37 to 53. The segment holds the end of the related-work section (Table 1 and the survey of motion models), the close of the discussion (Sections 4.3 and 4.4), the predictions paragraphs, Section 5 (Appendix: Model Equations, with its input table and equations A1 to A20), and Section 6 (References). PDF pp. 49 to 55 are bibliography.

Section headings as printed:
- Table 1, "Comparison of previously presented motion models" (PDF 39, printed 37)
- Related-work survey paragraphs, unnumbered, continuing from printed 37 (PDF 39 to 40, printed 37 to 38)
- 4.3 discussion paragraphs, unnumbered, "Our model suggests..." (PDF 41, printed 39)
- 4.4 Model Complexity and Robustness (PDF 41, printed 39)
- Predictions paragraphs, unnumbered (PDF 42, printed 40)
- 5. Appendix: Model Equations (PDF 42, printed 40)
- 5.1 Level 1: Input (PDF 43, printed 41)
- 5.2 Level 2: Transient cell network (PDF 43, printed 41)
- 5.3 Level 3: Short-range filter network (PDF 45, printed 43) (text on PDF 44 continues 5.2)
- 5.4 Level 4: Competition network (PDF 45, printed 43)
- 5.5 Level 5: Long-range Directional Grouping and Attentional Priming (PDF 46, printed 44)
- 5.5.1 Case I: Without Interscale Competition (PDF 47, printed 45)
- 5.5.2 Case II: With Interscale Competition: Motion Transparency and Chopsticks (PDF 47, printed 45)
- 6. References (PDF 49, printed 47)

What the segment does: it places the Formotion BCS model against earlier motion models (correlational, energy, gradient, regularization, adaptive, segmentation, feature-tracking), argues that one system can perform integration and segmentation without feature detection or matching, and states predictions for MT-MST feedback. It then gives the full equation set of the model, layer by layer, with input sizes for each simulation.

## Content by section

- Related work, printed 37 to 38 (PDF 39 to 40). The last four rows of Table 1 (p. 39, of 27 rows) give model type and simulated data for four earlier models: Watson and Ahumada (1985), spatiotemporal energy, directional and speed sensitivity; Yo and Wilson (1992), Fourier and non-Fourier channels, motion integration; Yuille and Grzywacz (1988), regularization/smoothing, motion integration and motion capture; Zemel and Sejnowski (1994), adaptive learning network, motion segmentation. The text covers correlational models (Lappin and Bell 1972; Reichardt 1961; van Santen and Sperling 1985), which the authors say are susceptible to the correspondence problem (Anstis 1980); spatiotemporal energy models (Adelson and Bergen 1985; Watson and Ahumada 1985), with Emerson, Bergen and Adelson (1992) cited as evidence against both correlational and energy accounts for cat complex cells; gradient models (Fennema and Thompson 1979; Jin and Srinivasan 1990; Marr and Ullman 1981), with Johnston and colleagues' multi-channel gradient model, which the authors say fails on Type 2 plaids; regularization theories (Hildreth 1984; Horn and Schunck 1981; Koch, Wang and Mathur 1989; Poggio, Torre and Koch 1985; Yuille and Grzywacz 1988); adaptive networks (Marshall 1990; Wang 1997); segmentation models (Nowlan and Sejnowski 1994; Qian, Andersen and Adelson 1994; Sachtler and Zaidi 1995; Zemel and Sejnowski 1994); feature-tracking models, Jasinschi, Rosenfeld and Sumi (1992), Del Viva and Morrone (1998), Loffler and Orbach (1999).
- Liden and Pack (1999), printed 39 (PDF 41). Two interacting networks, one for integration and one for segmentation. T-junction signals mask extrinsic motion. The authors say the model cannot explain motion transparency because only one velocity can be active per location.
- The authors' own model, printed 39 (PDF 41). Integration and segmentation in one system, with no feature detection or matching. Feature-tracking signals come from short- and long-range filters plus competition. Only form cues are inhibited at T-junctions, not motion cues. Multiple spatial scales allow two velocities at one location, giving depth segregation in transparency. Cited to Lorenceau and Shiffrar (1992) for intrinsic versus extrinsic terminators, and to Bowns (1996) and Cox and Derrington (1994) against a two-pathway account.
- 4.4 Model complexity and robustness, printed 39 (PDF 41). The authors argue that parameter counts are uninformative. Instead they count mechanisms and stages, test whether removing a stage breaks a key datum, and test robustness over parameter ranges. Example claims: a short-range filter too small prevents motion capture; a weak top-down MST-to-MT off-surround prevents motion capture.
- Predictions, printed 40 (PDF 42). Four predictions are stated: cooling ventral MST prevents MT motion capture in aperture-ambiguous interiors; an attentive directional prime reorganises preattentive capture; top-down feedback is predicted to carry out ART matching; pharmacological inhibition of the MT-to-MST weights can prevent directional MST development, and MST-to-MT inhibition can destabilise learning; a layer-6 attentional pathway from ventral MST to MT layer 6, then a layer 6-to-4 modulatory on-centre off-surround in MT. The last is cited by analogy to Grossberg (1999a) for V2-to-V1.
- Section 5, Level 1 (printed 41, PDF 43). Inputs are boundary representations at the farther depth, computed by FACADE per frame, I_ij. Table 2 gives dimensions per simulation (see Figures and tables).
- Level 2, transient cells (printed 41 to 42, PDF 43 to 44). Simple cells x_ij, habituative transmitter gates z_ij, unidirectional transient cells b_ij, directional interneurons c^d_ij with spatially asymmetric mutual inhibition, and directional transient cells e^d_ij. The authors say the interneurons are functionally essential because a neighbour-only veto cannot maintain itself.
- Level 3, short-range filters (printed 43, PDF 45). Space and time averaging of directional transient cells through Gaussian kernels, then a self-similar threshold that rises with scale.
- Level 4, competition (printed 43 to 44, PDF 45 to 46). Shunting spatial competition within a direction and opponent inhibition across directions; the excitatory kernel is anisotropic (sigma 0.5 by 2.5), the inhibitory kernel is isotropic (sigma 4) and offset one unit opposite the preferred direction.
- Level 5, long-range grouping and attention (printed 44 to 46, PDF 46 to 48). Isotropic long-range pooling of level-4 outputs (sigma 20). MT cells receive bottom-up pooling and top-down MST inhibition from non-preferred directions. Case I has no interscale competition and is used for all simulations except transparency and chopsticks. Case II adds interscale competition and, for transparency only, an attentional enhancement A^ds_ij at direction D^A, scale S=1, inside a box of half-width 5 (|i - C_X| <= 5, |j - C_Y| <= 5, so 11 by 11 pixels) at the display centre.

## Architecture and mechanisms

- Oppositional direction D^O (A1, printed 40): 8 directions, so the opposite of d is (d + 4) mod 8.
- Simple cell, leaky integrator with cap 2 and input I_ij (printed 41, A3), with habituative transmitter gate z_ij (printed 41, A4). Gate: accumulates to a maximum of 1 and habituates in proportion to the signal, rate 100. Unidirectional transient cell b_ij = x_ij z_ij (A2). Lowest layer of cells in Fig. 8 per the text.
- Directional interneuron c^d_ij (printed 42, A5): excited by b_ij at the same location; inhibited, with a coefficient stronger than excitation, by the interneuron tuned to the opposite direction one unit along d. Vetoing relies on this asymmetric inhibition.
- Directional transient cell e^d_ij (printed 42, A6): same inputs as c, with fast time constant 10. Output rectified, E^d_ij = [e^d_ij]+, to Level 3.
- Short-range filter f^ds_ij (printed 43, A7 to A9): input from E through Gaussian G^ds (A8) of size set by scale s, D = 1 or 5. Output F^ds_ij = [f^ds_ij - s/4]+ (self-similar threshold; each scale activated by a speed range that rises with scale).
- Competition h^ds_ij (printed 43, A10): shunting, with excitation from F through anisotropic kernel J (A11), inhibition from F through kernel K offset one unit downward (A12), and opponent-direction inhibition from F^{D^O}. Output H = [h]+.
- Long-range filter N^ds_ij (printed 44, A13): Gaussian pooling of H^2, sigma_L = 20 (A14).
- MT cells m^d_ij (printed 44, A15): excited by N, with shunting, and inhibited by MST activity n^{Ds} for all non-preferred D. Output M = [m]+.
- MST cells n^ds_ij (printed 45, A16 for Case I; A17 for Case II): excited by M, with lateral inhibition from non-preferred directions. Case II adds an attentional term A^ds_ij, interscale inhibition from smaller scales, and an opponent-direction weight Z^Dd (A19).
- Interscale kernel P (A18, sigma_P = 20), and Z^Dd = 2 for opponent direction, 1 otherwise (A19).
- Attentional enhancement A^ds_ij (A20, printed 46): 0.01 inside the attended box for direction D^A and scale S, otherwise 0. S = 1 (the smallest scale, taken as the closest depth).

## Equations

Each row is one numbered equation on these pages. Transcribed from the 200 dpi images.

| Label | Defines | Equation | Variables | PDF page |
|---|---|---|---|---|
| A1 | opposite direction | D^O = (d + ND/2) mod (ND) | d, D^O preferred and opposite direction; ND number of directions (8) | 42 |
| A2 | unidirectional transient cell | b_ij = x_ij z_ij | b, x, z | 43 |
| A3 | simple cell leaky integration | dx_ij/dt = 10[-x_ij + (2 - x_ij) I_ij] | x, I input | 43 |
| A4 | habituative transmitter gate | dz_ij/dt = 0.03[1 - z_ij - 100 x_ij z_ij] | z | 44 |
| A5 | directional interneuron | dc^d_ij/dt = -c^d_ij + b_ij - 10[c^{D^O}_XY]+ | c^d, b, d, D^O, (X,Y) offset one unit along d | 44 |
| A6 | directional transient cell | de^d_ij/dt = 10(-e^d_ij + b_ij - 10[c^{D^O}_XY]+) | e^d | 44 |
| A7 | short-range filter | df^ds_ij/dt = 4[-f^ds_ij + sum_(X,Y) E^d_XY G^ds_ijXY] | f^ds, E^d (input from Level 2), G kernel, s scale | 45 |
| A8 | Gaussian kernel for up and down motion | G^Ds_ijXY = exp[-(1/2)(((X-i)/sigma_GX)^2 + ((Y-j)/sigma^s_GY)^2)] | D in {1,5}; sigma_GX = 0.5; sigma^s_GY = s + 0.5 | 45 |
| A9 | self-similar threshold | F^ds_ij = [f^ds_ij - s/4]+ | F, f, s | 45 |
| A10 | competition cell | dh^ds_ij/dt = 20[-h^ds_ij + (1 - h^ds_ij) sum F^ds_XY J^d_ijXY - 10(h^ds_ij + 0.1) sum F^ds_XY K^d_ijXY - 50 h^ds_ij F^{D^O s}_ij] | h, F, J, K | 45, 46 |
| A11 | excitatory anisotropic kernel (d = 1) | J^1_ijXY = (1/(2 pi sigma_JX sigma_JY)) exp[-(1/2)(((X-i)/sigma_JX)^2 + ((Y-j)/sigma_JY)^2)] | sigma_JX = 0.5, sigma_JY = 2.5; other directions by rotation (north-east: 45 degrees clockwise) | 46 |
| A12 | inhibitory kernel (d = 1) | K^1_ijXY = (1/(2 pi sigma_KX sigma_KY)) exp[-(1/2)(((X-i)/sigma_KX)^2 + ((Y-(j-1))/sigma_KY)^2)] | sigma_KX = sigma_KY = 4; offset by one unit downward | 46 |
| A13 | long-range filter | N^ds_ij = sum_(X,Y) (H^ds_XY)^2 L_ijXY | N, H, L | 46 |
| A14 | isotropic long-range kernel | L_ijXY = exp[-(1/2)(((X-i)/sigma_LX)^2 + ((Y-j)/sigma_LY)^2)] | sigma_LX = sigma_LY = 20 | 46 |
| A15 | MT cell | dm^ds_ij/dt = -m^ds_ij + (1 - m^ds_ij) N^ds_ij - (1 + m^ds_ij) sum_(D != d) [n^Ds_ij]+ | m, N, n; sum over non-preferred directions D | 46 |
| A16 | MST cell, Case I | dn^ds_ij/dt = (-n^ds_ij + (1 - n^ds_ij) M^ds_ij - 5 sum_(D != d) [n^Ds_ij]+) | n, M; the 5 is the lateral-inhibition coefficient | 47 |
| A17 | MST cell, Case II | dn^ds_ij/dt = (-n^ds_ij + (1 - n^ds_ij)(m^ds_ij + A^ds_ij) - 0.01 sum_(X,Y) sum_(D != d) Z^Dd [n^Ds_ij]+ P_ijXY - sum_(S<s) n^dS_ij) | A attention, P kernel, Z weight, sum over smaller scales S < s | 47 |
| A18 | interscale Gaussian kernel | P_ijXY = exp[-(1/2)(((X-i)/sigma_PX)^2 + ((Y-j)/sigma_PY)^2)] | sigma_PX = sigma_PY = 20 | 47 |
| A19 | opponent weight | Z^Dd = 2 if D = D^O; 1 otherwise | Z | 47 |
| A20 | attentional enhancement | A^ds_ij = 0.01 if |i - C_X| <= R_X and |j - C_Y| <= R_Y and d = D^A and s = S; 0 otherwise | C_X, C_Y display centre; R_X = R_Y = 5; D^A direction of maximal long-range activity in the box; S = 1 | 48 |

A10 starts on PDF 45 and its label sits at the top of PDF 46. Superscripts and subscripts are transcribed as printed in the images; where a superscript is ambiguous (D^O versus D, the scale superscript dS in A17), the image is the reference.

## Parameters

| Symbol | Value | Units | Page | Where used |
|---|---|---|---|---|
| ND | 8 | directions | 42 (text) | A1, all simulations |
| number of scales | 1 (2 for transparency and chopsticks) | scales | 42 | Level 3 and 5 |
| (x) rate constant | 10 | 1/time | 44 | A3, A6 |
| x saturation constant | 2 | dimensionless | 44 | A3 |
| z rate constant | 0.03 | 1/time | 44 | A4 |
| z habituation constant | 100 | dimensionless | 44 | A4 |
| c inhibition coefficient | 10 | dimensionless | 44 | A5 |
| e inhibition coefficient | 10 (outer and inner) | dimensionless | 44 | A6 |
| f rate constant | 4 | 1/time | 45 | A7 |
| sigma_GX | 0.5 | pixels | 45 | A8 |
| sigma_GY | s + 0.5 | pixels | 45 | A8 |
| D (kernel parameter) | 1 or 5 | dimensionless | 45 | A8 |
| threshold slope | 1/4 | dimensionless | 45 | A9 |
| h rate constant | 20 | 1/time | 45 | A10 |
| excitation/inhibition coefficient | 10 (inhibitory), 50 (opponent) | dimensionless | 45 | A10 |
| baseline | 0.1 | dimensionless | 45 | A10 |
| sigma_JX | 0.5 | pixels | 46 | A11 |
| sigma_JY | 2.5 | pixels | 46 | A11 |
| sigma_KX, sigma_KY | 4, 4 | pixels | 46 | A12 |
| rotation for north-east | 45 | degrees | 46 | A11, A12 |
| sigma_LX, sigma_LY | 20, 20 | pixels | 46 | A14 |
| MST-to-MST lateral inhibition (n to n, across non-preferred directions) | 5 | dimensionless | 47 | A16 |
| sigma_PX, sigma_PY | 20, 20 | pixels | 47 | A18 |
| Z opponent / other | 2 / 1 | dimensionless | 47 | A19 |
| attention amplitude | 0.01 | dimensionless | 48 | A20 |
| attention half-width R_X, R_Y | 5, 5 | pixels | 48 | A20 |
| attention scale S | 1 | dimensionless | 48 | A20 |
| interscale inhibition coefficient | 0.01 | dimensionless | 47 | A17 |

Table 2, input dimensions (PDF 43, printed 41), transcribed in full:

| Simulation | Width (px) | Height (px) | Frames | Other input parameters |
|---|---|---|---|---|
| Classic Barber Pole | 60 | 30 | 15 | horizontal terminators 4; vertical terminators 2 |
| Motion Capture | 60 | 30 | 15 | horizontal terminators 4; vertical terminators 2; dots 4 |
| Spotted Barber Pole | 60 | 30 | 15 | horizontal terminators 4; vertical terminators 2; dots 4 |
| Line Capture | 71 | 71 | 10 | none |
| Triple Barber Pole | 60 | 90 | 15 | horizontal terminators 4; vertical terminators 6 |
| Translating Square, visible rectangular occluders | 33 | 33 | 15 | none |
| Translating Square, invisible rectangular occluders | 33 | 33 | 15 | none |
| Translating Square, invisible jagged occluders | 37 | 37 | 15 | none |
| Motion Transparency | 20 | 20 | 15 | dots 20 |
| Chopsticks | 57 | 35 | 15 | none |

Table 1 (PDF 39) has no numeric parameters.

## Figures and tables

- Table 1, PDF 39 (printed 37): comparison of four earlier motion models by model type and simulated data. A literature summary, not data or a simulation.
- Table 2, PDF 43 (printed 41): input dimensions for all simulations. A specification table, not data or a simulation.
- No figures on these pages. The text refers to Fig. 8 (the lowest layer of cells, PDF 44 text) and to Sections 2.1, 2.2, 2.5, 4.2.1 and the FACADE boundary computation (PDF 43 text). Those are not on these pages.

## Simulations

Ten input configurations are listed in Table 2 (eight named rows; the translating-square row has three occluder variants). For each: protocol is the input sequence in Table 2 (frames, size, terminators, dots). The text says all simulations use 8 directions and the same parameters, and that "Only the inputs are varied between simulations." The motion transparency and chopsticks simulations use two scales with interscale competition (Case II); all others use one scale (Case I). The transparency simulation also uses the attentional enhancement A (A20) toward direction D^A at S = 1, centred on the display. No attention is used for chopsticks.

No results are reported on these pages. Reported outcomes (motion capture, transparency, chopsticks) belong to earlier parts of the paper, not checked here.

## Claims, predictions, limits

Claims stated by the authors on these pages:
- Earlier correlational, energy and gradient models have problems the authors name: correlational models are susceptible to the correspondence problem, energy models are inconsistent with Emerson et al. (1992) complex-cell data, and gradient models succumb to the aperture problem (PDF 39 to 40). Regularization models are good for integration but segment only by explicitly detecting discontinuities, and the authors say whether the illusions come from adaptive learning "remains to be seen" (PDF 40).
- Parameter count is not a meaningful measure. Robustness over parameter ranges and stage removal are the tests (PDF 41).
- The single system performs integration and segmentation, and handles transparency through multiple scales (PDF 41).
- The four predictions on PDF 42 (MST cooling, attentive priming, ART matching with weight inhibition, layer-6 attentional pathway into MT).
- The Formotion BCS model is robust within parameter ranges where its mechanisms have their functional effects (PDF 41).

Limits named by the authors on these pages: Liden and Pack (1999) cannot explain transparency; the multi-channel gradient model fails on Type 2 plaids; the Yo and Wilson two-pathway proposal lacks psychophysical support (PDF 41). The limits of the present model are not stated on these pages beyond the chopsticks and transparency scale choices.

## Relations

- Builds on or contrasts with, cited as printed: Reichardt (1961); van Santen and Sperling (1985); Lappin and Bell (1972); Adelson and Bergen (1985); Watson and Ahumada (1985); Emerson, Bergen and Adelson (1992); Fennema and Thompson (1979); Jin and Srinivasan (1990); Marr and Ullman (1981); Johnston and Clifford (1995); Johnston, McOwan and Benton (1999); Johnston, McOwan and Buxton (1992); Lu and Sperling (1995); Derrington and Ukkonen (1999); Baloch et al. (1999); Hildreth (1984); Horn and Schunck (1981); Koch, Wang and Mathur (1989); Poggio, Torre and Koch (1985); Yuille and Grzywacz (1988); Marshall (1990); Wang (1997); Nowlan and Sejnowski (1994); Qian, Andersen and Adelson (1994); Sachtler and Zaidi (1995); Zemel and Sejnowski (1994); Jasinschi, Rosenfeld and Sumi (1992); Del Viva and Morrone (1998); Loffler and Orbach (1999); Liden and Pack (1999); Yo and Wilson (1992); Lorenceau and Shiffrar (1992); Bowns (1996); Cox and Derrington (1994); Anstis (1980); Carpenter and Grossberg (1987); Grossberg (1980, 1999b); Grossberg (1999a) for V2-to-V1 attention.
- Grossberg (1999a) is cited for the V2-to-V1 analogy on which the layer-6 prediction rests (PDF 42).

## Forward and backward references

- Symbols used here and defined earlier: I_ij (boundary input from FACADE, defined in Section 2.1 per the text on PDF 43); Fig. 8 (the layered network diagram, referred to on PDF 44); Sections 2.2 and 4.2.1 (inhibitory directional interneurons, cited on PDF 44); Section 2.5 (Yo and Wilson's two pathways, cited on PDF 40). I did not search full_text for the definitions, so the locations of these earlier sections are as the text cites them.
- Later parts said to depend on this segment: the simulation results in the main text (not on these pages) depend on the equations A1 to A20 and the Table 2 inputs. The predictions on PDF 42 are said to follow from the ART-matching top-down circuit.

## Page log

page_view: p. 39 — Table 1 comparison of four motion models; start of related-work paragraphs, printed 37.
page_view: p. 40 — related-work paragraphs: regularization, adaptive networks, segmentation models, feature tracking; printed 38.
page_view: p. 41 — Liden and Pack; the authors' model; 4.4 Model Complexity and Robustness; printed 39.
page_view: p. 42 — predictions paragraphs (MST cooling, attention priming, ART matching, layer-6 pathway); start of Section 5 and equation A1; printed 40.
page_view: p. 43 — Section 5.1 Level 1 input; Table 2 input dimensions; start of 5.2; printed 41.
page_view: p. 44 — Level 2 text and equations A4 to A6 (A2 and A3 are on p. 43); printed 42.
page_view: p. 45 — Level 3 and equations A7 to A10 (start); printed 43.
page_view: p. 46 — Level 4 kernels A11, A12; Level 5 A13 to A15; printed 44.
page_view: p. 47 — Case I and Case II; equations A16 to A19; printed 45.
page_view: p. 48 — equation A20 attentional enhancement; printed 46.
page_view: p. 49 — 6. References start; printed 47 (bibliography).
page_view: p. 50 — references (DeAngelis to Grossberg 1987b); printed 48 (bibliography).
page_view: p. 51 — references (Grossberg 1997b to Hubel and Wiesel 1962); printed 49 (bibliography).
page_view: p. 52 — references (Hubel and Wiesel 1968 to Maunsell 1983a); printed 50 (bibliography).
page_view: p. 53 — references (Maunsell 1983b to Sachtler and Zaidi); printed 51 (bibliography).
page_view: p. 54 — references (Sato to Wenderoth); printed 52 (bibliography).
page_view: p. 55 — references (Wuerger to Zemel and Sejnowski 1998); printed 53 (bibliography).

## Segment check

Counted on PDF 39 to 55 from the text layer and page images: 20 numbered equations (A1 to A20, all on PDF 42 to 48), 10 rows of Table 2, 4 rows of Table 1, no figures. Printed headings present: 4.3, 4.4, 5, 5.1 to 5.5, 5.5.1, 5.5.2, 6. Nothing was missing from the note's equation, table or heading lists.

Image checks: every equation on PDF 43 to 48 (A2 to A20, 19 rows) against the page image, covering every term, sign, index and summation range. Four parameter values (sigma_JY 2.5, sigma_K 4, sigma_L 20, Z 2/1) and the attention box (R 5, amplitude 0.01) against the image. Table 2 and the A1 and A2 text were checked against the text layer, not the image.

Corrections:
- A8 bracket: "exp[-(1/2)((X-i)/sigma_GX)^2 + ((Y-j)/sigma^s_GY)^2]" to "exp[-(1/2)(((X-i)/sigma_GX)^2 + ((Y-j)/sigma^s_GY)^2)]". The printed form has both squared terms inside one bracket and the sum inside the exponent.
- Level 4 kernel shape: "excitatory and inhibitory anisotropic kernels" to excitatory anisotropic (0.5 by 2.5) and inhibitory isotropic (sigma 4), offset one unit opposite the preferred direction. The text and A12 say the inhibitory kernel is isotropic.
- Attention box: "a 5 by 5 half-width box" to a box of half-width 5, which is 11 by 11 pixels (|i - C_X| <= 5, |j - C_Y| <= 5).
- Equation table: A2 and A3 are on PDF 43 (the text layer and the page image put them there), not 44. A4 to A6 stay on 44.
- Predictions, PDF 42: "block" and "destabilises" became "can prevent" and "can destabilise", and the ART matching is "predicted to carry out", as the page reads.
- Table 1: the four rows on p. 39 are the last four of 27, not the whole table.

Page log: a line exists for every page from 39 to 55. The page-view lines for PDF 39 to 43 and 49 to 55 were not re-viewed in this check; they are the earlier worker's entries and are not verified here.
