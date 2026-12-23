# 1.12.577 segment 4 of 5: PDF pp. 55-72 (printed pp. 9-26)

## Scope

PDF pages 55 to 72, printed pages 9 to 26 of Grossberg (1999), "Neural dynamics of binocular brightness perception". Printed page = PDF page minus 46.

Printed headings on these pages: 3.4 Coupling Nonlinear Signals to Shunting Cell Dynamics (p. 9); 3.5 Equation for Binocular Combination of Feature Contours (p. 10); 4 Intuitive Data Explanations (p. 11); 4.1 Intuitive Explanation of Fechner's Paradox (p. 11); 4.2 Intuitive Explanation of Brightness Summation for Ganzfelds (p. 12); 4.3 Intuitive explanation of the Cogan (1982) Data (p. 12); 5 Discussion (p. 13); 5.1 Models of Binocular Brightness and Fechner's Paradox (p. 14); 5.1.1 Eye-weighting Models (p. 14); 5.1.2 Vector Summation models (p. 16); 5.1.3 Neural Network Models (p. 18); 5.2 Some Neurophysiological Correlates (p. 21); Bibliography (pp. 23 to 26, PDF 69 to 72).

This part gives the binocular stage of FACADE, the shunting equation that combines left and right eye signals (eqs 1 to 7), the two intuitive accounts of Fechner's Paradox and ganzfeld summation (Sec. 4.1, 4.2), the Cogan flash account (4.3), and a comparison of the model with twelve earlier binocular brightness and contrast-combination models (Sec. 5.1). Section 5.2 links the model's signal functions and suppression to cortical data.

## Content by section

**3.4 (p. 9, PDF 55).** Introduces the sigmoid excitatory signal f(x) and inhibitory signal g(x) (Figure 8a, not on these pages). Argues that a finite upper bound on f is biologically required, and that g growing faster than f at low input suppresses noise. Describes the cell saturation values B (excitatory) and D (inhibitory) multiplying f and g (Figure 8b). Cites Cohen and Grossberg (1983), Grossberg (1973, 1983).

**3.5 (p. 10, PDF 56).** Defines the binocular shunting on-center off-surround equation (1) for activity y_i, with the excitatory input x_k^+ and inhibitory input x_k^- built from left and right eye signals (2, 3), giving (4). Defines f (5) and g (6). Text says the equilibrium is taken from (4).

**Equilibrium (p. 11, PDF 57).** Eq. (7) gives the steady state y_i. Text states that the ratio discounts the illuminant and contrast-normalises the binocular inputs, and fixes B = 1.5, D = 1.0 with D < B, citing resting potentials (Kandel, Schwartz and Jessell, 1991). Filling-in by the Binocular FIDO is bounded by BCS boundaries.

**4.1 (p. 11, PDF 57).** Fechner's Paradox. Binocular summation occurs at high luminance because excitation exceeds inhibition there. With a fixed left input, increasing the right input first raises inhibition more than excitation (brightness falls), then excitation overtakes (brightness rises again).

**4.2 (p. 12, PDF 58).** Ganzfeld summation. Asymmetric Gaussian on-center and off-surround fields (C, E) plus B > D make network responses to homogeneous luminance positive. Cites Barlow and Levick (1969) and Kayama et al. (1979) for luxotonic cells. Eq. (8) maps the filled-in binocular output B to magnitude estimates: Magnitude = 241 x (B - 0.094). Ganzfeld boundaries come from the luminance fall-off at the field edge. Results are in Figure 3 (not on these pages).

**4.3 (p. 12 to 13, PDF 58 to 59).** Cogan (1982) flash detection. Transmitter gates habituate in response to output (Abbott et al., 1997; Francis and Grossberg, 1996a, 1996b; Grossberg 1980, 1987, 1997; Ogmen and Gagne, 1990). Eq. (9) gives the gated flash response S = After/(alpha + Before) - Gamma, with alpha = 0.001 and Gamma = 0.5, fitted to Cogan's detection sensitivities. Model S values are in Figure 6b (not on these pages). Text argues that off-surround signals from contours reduce sensitivity to flashes.

**5 Discussion (p. 13, PDF 59).** States that a single parameter set covers Fechner's Paradox, ganzfeld summation and contour effects. Anstis and Ho (1998) report isobrightness curves for dark spots on a light background with no fold-back. The authors attribute this to matching lightness rather than brightness on lighter backgrounds, and they say they model brightness, not lightness (Gilchrist, 1994). Lightness models cited: Grossberg (1983), Kelly and Grossberg (1998). Table 1 compares models (on a page not in this segment; caption in full_text).

**5.1.1 Eye-weighting models (pp. 14 to 16, PDF 60 to 62).**
- Levelt (1965) weighted sum, eq. (10). Averaging only; cannot give summation. Figure 10a for W_L = W_R = 0.5 (no fold-back).
- Engel (1969) autocorrelation, eq. (11) and (12). Sum of orthogonal vectors, weights squared summing to 1. Luminance converted with k = 0.33. Convex curves, no wrap-in (Figure 9b). Cites Engel (1967, 1970), Aubert (1865).
- de Weert and Levelt (1974) centroid model, eq. (13). Outputs differ only by up to 3.7% (Fechner) and 0.8% (summation). Figure 9c with a = 0.0001, n = 0.33.
- Irtel (1986) model, eqs. (14) to (16). Figure 9d for beta = 0.33. Authors note beta between 0 and 0.5 gives different shapes.

**5.1.2 Vector summation (pp. 16 to 17, PDF 62 to 63).**
- Schrodinger (1926) and MacLeod (1972). Unnumbered Schrodinger form, then (17): B = (E_L^2 + E_R^2)/(E_L + E_R). MacLeod preprocessing eq. (18), log form above threshold phi_0 with E_0 spontaneous rate. Figure 10e with phi_0 = 0.05, E_0 = 0.1.
- Curtis and Rule (1978), eqs. (19) and (20). Cosine term for angle alpha; k = 0.33. Wrap-in for alpha 90 to 120 degrees. Figure 9f with alpha = 120 degrees. Authors give no rule for alpha.
- Legge (1984) quadratic summation, eq. (21). Circular isobrightness curves; cannot produce Fechner's Paradox (Figure 10a).

**5.1.3 Neural network models (pp. 18 to 21, PDF 64 to 68).**
- Sugie (1982), eqs. (22) to (24). Inhibition between monocular channels, not within the binocular equation. Figure 10b with h_L = h_R = 0.25. Authors say brightness summation cannot be simulated without zero inhibition.
- Lehky (1983), eqs. (25) to (28). Iterated nonlinear monocular signals, m and n = 0.69, log input (27). Figure 10c. Lehky does not model spatial interactions.
- Cogan (1987) two-channel model, eq. (29). Shunting inhibition with multiplicative excitation. Figure 10d with c = 1.0, k = 0.1, chosen to fit Anstis and Ho (1998) and Fechner's Paradox.
- Gregson (1989) recursive nonlinear model. Predictions in Figure 11a, not on these pages; text says the curves do not show Fechner's Paradox and do not match Levelt or Anstis and Ho.
- Anderson and Movshon (1989) distribution model. The envelope of the binocular channels resembles the threshold detection contour (Figure 11b); if binocular brightness follows that envelope, the authors say the model cannot explain Levelt or Anstis and Ho.

**5.2 Neurophysiological correlates (pp. 21 to 22, PDF 67 to 68).** Attributes the nonlinear signal functions to automatic gain control, adaptation and saturation (Pinter and Nabet, 1992). Cites Anzai et al. (1995) for f-like contrast responses and an adaptive threshold like g, and Bonds (1992) for contrast-dependent signal-function shape. Predicts that binocular FCS cells in V2 or V4 (Desimone et al., 1985; Zeki, 1983a, b; Grossberg, 1994) show similar properties. Suppression of low-contrast responses in binocular cells (Berardi et al., 1986; Sengpiel et al., 1994; Smith et al., 1997) is offered as one possible correlate of Fechner's Paradox (p. 21). Denny et al. (1991) on tonic inhibition and Zemon et al. (1993) on nonlinear VEP combination are cited, the latter against Curtis and Rule, Legge and Anderson and Movshon.

## Architecture and mechanisms

- Binocular FIDO, the Binocular Feature Contour network of cells y_i, pp. 10 to 11. Receives binocularly summed signals from the left and right monocular preprocessing stages. Fills in until stopped by BCS boundaries (p. 11).
- Excitatory signal f(x) and inhibitory signal g(x), eqs. (5), (6), p. 10. Both half-wave rectified, same asymptote.
- Cell saturation B (excitatory) and D (inhibitory), pp. 9, 11.
- Asymmetric Gaussian on-center C and off-surround E connection kernels, p. 12.
- Habituative transmitter gate between binocular output and subsequent stages, p. 13 (eq. 9).
- Binocular summation of left and right signals, x_k = f(x_kL) + f(x_kR) and x_k^- = g(x_kL) + g(x_kR), p. 10.
- BCS boundaries gate the filling-in, p. 11 (Binocular Fusion stage, from earlier pages).

## Equations

Numbered equations on these pages, one row per label. "Eq. transcribed" is from the page image at 200 dpi.

| Label | What it defines | Equation transcribed from image | Variables | PDF page |
|---|---|---|---|---|
| (1) | Shunting on-center off-surround equation for binocular cell y_i | dy_i/dt = -alpha_1 y_i + (B + y_i) sum_k C_ki x_k^+ - (y_i + D) sum_k E_ki x_k^- | y_i, alpha_1 decay, B, D bounds, C_ki, E_ki Gaussian kernels, x_k^+, x_k^- | 56 |
| (2) | Excitatory input as sum of left and right signals | x_k = f(x_kL) + f(x_kR) | f, x_kL, x_kR | 56 |
| (3) | Inhibitory input as sum of left and right signals | x_k = g(x_kL) + g(x_kR) | g | 56 |
| (4) | Equation (1) after substitution of (2) and (3) | dy_i/dt = -alpha_1 y_i + (B + y_i) sum_k C_ki [f(x_kL) + f(x_kR)] - (y_i + D) sum_k E_ki [g(x_kL) + g(x_kR)] | as above | 56 |
| (5) | Excitatory signal function | f(x) = [x - Gamma]^+2 / (alpha_2^2 + [x - Gamma]^+2) | x, Gamma threshold, alpha_2 | 56 |
| (6) | Inhibitory signal function | g(x) = [x - Gamma]^+ / (alpha_2 + [x - Gamma]^+) | x, Gamma, alpha_2 | 56 |
| (7) | Steady state of (4) | y_i = [B sum_k C_ki (f(x_kL)+f(x_kR)) - D sum_k E_ki (g(x_kL)+g(x_kR))] / [alpha_2 + sum_k C_ki (f(x_kL)+f(x_kR)) + sum_k E_ki (g(x_kL)+g(x_kR))] | as above | 57 |
| (8) | Scaling of filled-in binocular output B to magnitude estimates (Bourassa and Rule, 1994) | Magnitude = 241 x (B - 0.094) | B filled-in output | 58 |
| (9) | Transmitter-gated flash response (Cogan 1982 fit) | S = After/(alpha + Before) - Gamma | After, Before brightnesses, alpha, Gamma | 59 |
| (10) | Levelt weighted sum | C = W_L E_L + W_R E_R | C, E_L, E_R luminances, W_L + W_R = 1 | 60 |
| (11) | Engel autocorrelation (brightness form) | C = sqrt((W_L B_L)^2 + (W_R B_R)^2), W_L^2 + W_R^2 = 1 | B_L, B_R brightness signals | 61 |
| (12) | Engel in luminance, k = 0.33 | C = sqrt((W_L E_L^k)^2 + (W_R E_R^k)^2) | k = 0.33 | 61 |
| (13) | de Weert and Levelt centroid model | C = [W_L(E_L+a)^(2n) + W_R(E_R+a)^(2n)] / [W_L(E_L+a)^n + W_R(E_R+a)^n] | a stray light, n in 0.3 to 0.4 | 61 |
| (14) | Irtel weighted-eye model | C = w_L g(E_L) + w_R g(E_R) | w_L, w_R (lowercase on the page), g monotone function | 62 |
| (15) | Irtel weight | W_L = g(E_L) / (g(E_L) + g(E_R)) | | 62 |
| (16) | Irtel with g(a) = a^beta | C = (E_L^(2beta) + E_R^(2beta)) / (E_L^beta + E_R^beta) | beta, 0 < beta < 0.5 | 62 |
| (17) | Schrodinger and MacLeod vector form (unnumbered first line on p. 62, numbered here) | B = (E_L^2 + E_R^2) / (E_L + E_R) | E_L, E_R brightness flux | 63 |
| (18) | MacLeod log preprocessing | E_L = E_0 + log(phi_L/phi_0) if phi_L >= phi_0; E_L = E_0 if phi_L < phi_0 | E_0 spontaneous, phi_L luminance difference, phi_0 threshold | 63 |
| (19) | Curtis and Rule vector sum | C = sqrt(B_L^2 + B_R^2 + 2 B_L B_R cos alpha) | alpha angle | 63 |
| (20) | Curtis and Rule in luminances, k = 0.33 | C = sqrt(E_L^(2k) + E_R^(2k) + 2 E_L^k E_R^k cos alpha) | k = 0.33 | 63 |
| (21) | Legge quadratic summation | C = sqrt(C_L^2 + C_R^2) | C_L, C_R contrasts | 64 |
| (22) | Sugie left monocular signal | N_L = f(E_L - h_R E_R) | f(x) = max(x,0), h_R | 64 |
| (23) | Sugie right monocular signal | N_R = f(E_R - h_L E_L) | h_L | 64 |
| (24) | Sugie binocular sum | C = N_L + N_R | | 64 |
| (25) | Lehky left monocular signal | N_L = E_L [1.0 - m (N_R/(N_L+N_R))^n] | m > 0, 0 < n < 1 | 65 |
| (26) | Lehky right monocular signal | N_R = E_R [1.0 - m (N_L/(N_L+N_R))^n] | as (25) | 65 |
| (27) | Lehky log input | E_L = k ln(I_L/I_T) | I_L intensity, I_T threshold, k | 65 |
| (28) | Lehky binocular sum | C = N_L + N_R | | 65 |
| (29) | Cogan two-channel model (formally vector sum) | C = E_L/(1 + c E_R) + E_R/(1 + c E_L) + k E_L E_R | c > 0, k >= 0 | 66 |

Note on printed cross-references: the text on p. 11 says "f and g in (9)" and cites (9) for the signal functions, and p. 10 says "The excitatory input in (3) is x_k^+". The signal functions are (5) and (6), and x_k^+ is defined in (1) and (2). Both are printed mis-references.

Note on unnumbered equation: the Schrodinger form on p. 62 (PDF) has no label; the printed "(17)" on p. 63 labels the simplified result only.

## Parameters

Each constant given a value on these pages.

| Symbol | Value | Units | Page (printed) | Used in |
|---|---|---|---|---|
| B | 1.5 | none | 11 | Eq. (7); excitatory saturation |
| D | 1.0 | none | 11 | Eq. (7); inhibitory saturation |
| Gamma | 0.5 | none | 13 | Eqs. (5), (6), (9) |
| alpha (Cogan) | 0.001 | none | 13 | Eq. (9) |
| 241 | 241 | none | 12 | Eq. (8) magnitude scale |
| 0.094 | 0.094 | none | 12 | Eq. (8) offset |
| W_L = W_R (Levelt) | 0.5 | none | 14 | Eq. (10) Figure 10a |
| W_L^2 = W_R^2 (Engel) | 0.5 | none | 15 | Eq. (11) Figure 9b |
| k (Engel) | 0.33 | none | 15 | Eq. (12) |
| a (de Weert) | 0.0001 | none | 16 | Eq. (13) Figure 9c |
| n (de Weert) | 0.33 | none | 16 | Eq. (13) |
| beta (Irtel) | 0.33 | none | 16 | Eq. (16) Figure 9d |
| k (Curtis and Rule) | 0.33 | none | 17 | Eq. (20) |
| alpha (Curtis and Rule) | 120 | degrees | 18 | Eq. (20) Figure 9f; range 90 to 120 gives Fechner |
| phi_0 (MacLeod) | 0.05 | none | 17 | Eq. (18) Figure 10e |
| E_0 (MacLeod) | 0.1 | none | 17 | Eq. (18) Figure 10e |
| k (Lehky log) | not given | | | Eq. (27) |
| n (Lehky) | 0.69 | none | 19 | Eqs. (25), (26) |
| h_L = h_R (Sugie) | 0.25 | none | 19 | Eqs. (22), (23) Figure 10b |
| c (Cogan) | 1.0 | none | 20 | Eq. (29) Figure 10d |
| k (Cogan) | 0.1 | none | 20 | Eq. (29) Figure 10d |
| Resting membrane potential | -60 to -70 | mV | 11 | Cited justification for B > D, not a model constant |
| Inhibitory saturation potential | -70 to -80 | mV | 11 | Cited (Kandel et al., 1991) |
| Excitatory saturation potential | +55 | mV | 11 | Cited (Kandel et al., 1991) |

Constants named but with no value on these pages: alpha_1 (decay rate, eq. 1), alpha_2 (eqs. 5 to 7), m (Lehky, eqs. 25, 26), k in eq. (27), and the Irtel g. The Appendix (not in this segment) is said to give the full parameter set.

## Figures and tables

- Figure 8 (referenced p. 9, placeholder on PDF 55). Signal functions f(x) and g(x) in 8a and the shunting B, D products in 8b. Schematic or plotted functions; the image is not on these pages. The caption sits in full_text.
- Figures 9 and 10 (referenced p. 14, placeholder on PDF 60). Isobrightness curves for each model in Section 5.1, with fixed parameters. Model re-simulations, not data. The Figure 9 and 10 panels a to f are not on these pages.
- Figure 11 (placeholder on PDF 67, p. 21). Gregson model (11a) and Anderson and Movshon distribution envelope (11b). Model predictions, not data; panels not on these pages.
- Table 1 (referenced p. 13, not on these pages). Comparison of past models; caption in full_text.
- No data figure and no simulated FACADE output appears on pp. 55 to 72. Figure 3 (ganzfeld data and simulation), Figure 6b and Figure 1b are cited here but sit elsewhere.

## Simulations

1. Eye-weighting and vector models, Figures 9 and 10 (pp. 14 to 20). Fixed parameter sets listed above. Reported: isobrightness shape (convex, wrap-in, circular). Lehky (1983) is said to simulate Fechner's Paradox and the Anstis and Ho (1998) data (p. 19), and Cogan's parameters were chosen to fit Anstis and Ho (1998) and Fechner's Paradox (p. 20); no fit statistic is given. Inputs are luminances E_L, E_R over a grid; outputs are the iso-curves.
2. Gregson (1989) and Anderson and Movshon (1989), Figure 11 (pp. 20 to 21). Reported: model curves do not show Fechner's Paradox and do not match Levelt or Anstis and Ho data. No numerical protocol given in these pages.
3. Eq. (8) rescaling of the FACADE ganzfeld output to Bourassa and Rule (1994) magnitude estimates (p. 12). Not a simulation run here; the result is in Figure 3.

## Claims, predictions, limits

- Claim: a single parameter set (B = 1.5, D = 1.0, asymmetric C and E) reproduces Fechner's Paradox, ganzfeld summation and contour effects (pp. 11, 12, 13).
- Claim: the binocular combination is contrast-normalised by the ratio in (7) (p. 11).
- Claim: f and g with the same asymptote produce noise suppression and asymmetric growth (pp. 9, 11).
- Claim: the Cogan flash results follow from the gated S in (9) with alpha = 0.001 and Gamma = 0.5 (p. 13). The condition-(e) mismatch with Cogan's subjects is discussed in full_text Section 2.3, not on these pages.
- Prediction: binocular FCS cells in V2 or V4 will show f- and g-like signal functions and contrast-dependent shapes (p. 21). Prediction: suppression of low-contrast responses in binocular cells is a correlate of Fechner's Paradox (p. 21).
- Limit: Levelt, Engel, de Weert, Irtel and Curtis and Rule models cannot reproduce all isobrightness shapes without parameter changes (pp. 14 to 17). Lehky's model does not code spatial interactions and needs stimulus-dependent parameter changes (p. 20). Sugie's model cannot simulate summation data without setting its inhibition to zero (p. 19).
- Limit (authors): lightness rather than brightness may account for Anstis and Ho's no-fold-back curves (p. 13). The model does not treat lightness; the chromatic stages are not built (see also 5.1 discussion).
- Limit (authors): ganzfelds are featureless; their boundary comes from the luminance fall-off at the edge (p. 12).

## Relations

- Builds on: Cohen and Grossberg (1983), Grossberg (1973, 1983) for sigmoid signal functions (p. 9); Cohen and Grossberg (1984) for contrast normalisation (full_text Section 3.3, not these pages); Kayama et al. (1979) and Barlow and Levick (1969) for luxotonic cells (p. 12); Cogan (1982) for flash data (p. 13); Bourassa and Rule (1994) for magnitude estimation (p. 12); Abbott et al. (1997), Francis and Grossberg (1996a, b), Grossberg (1980, 1987, 1997), Ogmen and Gagne (1990) for habituative gates (p. 13).
- Contrasts with: Levelt (1965a, b) (p. 14); Engel (1967, 1969, 1970) (p. 15); de Weert and Levelt (1974) (p. 15); Irtel (1986) (p. 16); Schrodinger (1926) and MacLeod (1972) (p. 16); Curtis and Rule (1978, 1980) (p. 17); Legge (1984) (p. 18); Sugie (1982) (p. 18); Lehky (1983) (p. 19); Cogan (1987) (p. 20); Gregson (1989) (p. 20); Anderson and Movshon (1989) (p. 20); Anstis and Ho (1998) (pp. 13, 15, 16, 19, 20, 21).
- Argues against: Zemon et al. (1993) argues against Curtis and Rule (1978), Legge (1984), Anderson and Movshon (1989) (p. 22).
- Other citations on these pages: Denny et al. (1991), Buck and Pulos (1987), Anzai et al. (1995), Bonds (1992), Berardi et al. (1986), Sengpiel et al. (1994), Smith et al. (1997), Desimone et al. (1985), Zeki (1983a, b), Kandel, Schwartz and Jessell (1991), Gilchrist (1994), Kelly and Grossberg (1998), Grossberg (1983), Pinter and Nabet (1992), Ferster (1994), Fry and Bartley (1933), Teller and Galanter (1967), Aubert (1865), Sherrington (1908) (p. 14), Schrodinger (1926).

## Forward and backward references

- Symbols defined earlier, found in full_text: "Section 2.2" (p. 12) is "Binocular Summation of Ganzfeld Brightnesses" in full_text. The Binocular FIDO, BCS and FCS are defined in full_text Section 3.1 (Figure 7 macrocircuit). The Binocular Fusion stage is in full_text Section 3.3. Figure 3 and Figure 6b simulations are in full_text Section 2.2 and 2.3.
- Symbols defined here and used later: f, g, B, D, C_ki, E_ki (eqs. 5 to 7) are used in Sections 4.1 to 4.3 and the Appendix (per p. 9). Gamma and alpha (eq. 9) are used in 4.3. Eq. (8) scaling is used for Figure 3.
- Symbols defined in full_text Section 2 or earlier and used here: "FIDO" and "FACADE" (p. 9); "BCS" and "FCS" (p. 9, p. 10).
- Later parts depend on this segment: Discussion Sec. 5 and the comparison models depend on eqs. (1) to (7) for the model's combination rule (p. 13). Section 5.2 depends on the signal functions f and g (p. 21).
- Possible ambiguity: alpha_1 (eq. 1), alpha_2 (eq. 5 to 7), and alpha (eq. 9, Cogan) are three different symbols with the same letter. Values are given only for alpha (Cogan) and Gamma.

## Page log

- page_view: p. 9 (PDF 55) — Section 3.4 text and Figure 8 placeholder; text-only page.
- page_view: p. 10 (PDF 56) — Section 3.5, eqs. (1) to (6), definitions of f and g.
- page_view: p. 11 (PDF 57) — eq. (7), B and D values, Section 4.1 text.
- page_view: p. 12 (PDF 58) — Section 4.2, eq. (8).
- page_view: p. 13 (PDF 59) — eq. (9), Section 4.3 end, Section 5 start.
- page_view: p. 14 (PDF 60) — Section 5.1 intro, Figures 9 and 10 placeholder, eq. (10) text, Levelt section start.
- page_view: p. 15 (PDF 61) — eqs. (11), (12), (13); Engel and de Weert sections.
- page_view: p. 16 (PDF 62) — eqs. (14), (15), (16); Irtel; Schrodinger section start.
- page_view: p. 17 (PDF 63) — Schrodinger eq. (17), MacLeod eq. (18), Curtis and Rule eqs. (19), (20).
- page_view: p. 18 (PDF 64) — Curtis and Rule end, Legge eq. (21), Sugie eqs. (22) to (24).
- page_view: p. 19 (PDF 65) — Lehky eqs. (25) to (28), Sugie end.
- page_view: p. 20 (PDF 66) — Lehky text end, Cogan eq. (29), Gregson, Anderson and Movshon.
- page_view: p. 21 (PDF 67) — Anderson and Movshon end, Figure 11 placeholder, Section 5.2 start.
- page_view: p. 22 (PDF 68) — Section 5.2 end (VEP, Denny, Zemon); no figures; text ends mid-page.
- page_view: p. 23 (PDF 69) — Bibliography start, Abbott to Bourassa.
- page_view: p. 24 (PDF 70) — bibliography Buck to Engel 1970.
- page_view: p. 25 (PDF 71) — bibliography Fechner to Grossberg and Marshall.
- page_view: p. 26 (PDF 72) — bibliography Grossberg and McLoughlin to Kelly and Grossberg (1998). Bibliography pages are PDF 69 to 72.

## Segment check

Counted: 29 numbered equations, (1) to (29), on PDF 56 to 66, all present as rows. One unnumbered equation (Schrodinger, PDF 62), noted in its row. No printed parameter tables on these pages. Printed headings: 3.4, 3.5, 4, 4.1, 4.2, 4.3, 5, 5.1, 5.1.1, 5.1.2, 5.1.3, 5.2 and the Bibliography, all in the scope line. Placeholders for Figures 8, 9, 10 and 11 are on the pages as stated. Nothing added.

Checked against the page image (PDF 56, 57, 58, 59, 61, 62, 63, 64, 65, 66): equations (1), (4), (5), (6), (7), (8), (9), (11), (12), (13), (14), (16), (17), (18), (19), (20), (21), (22), (25), (26), (27), (28), (29). Equation (10), (15), (23), (24) were checked against the text layer only. Parameters checked against the image: B = 1.5, D = 1.0 (p. 11); Gamma = 0.5 and alpha = 0.001 (p. 13); 241 and 0.094 (p. 12); MacLeod phi_0 = 0.05, E_0 = 0.1 (p. 17); Lehky n = 0.69 (p. 19); Sugie h_L = h_R = 0.25 (p. 19); Cogan c = 1.0, k = 0.1 (p. 20). Figure descriptions (Figure 9f alpha = 120, Figure 10d c and k) were checked against the text layer; the figure panels are not on the pages rendered for this check.

Corrected: no row needed a change. Every term, sign, index and parameter in the note matches the page image.

Printed ambiguities, kept as printed: eqs (2) and (3) show x_k with no superscript on the left; the sign is set in the text on p. 10. The printed cross-references on pp. 10 and 11 are already flagged in the note.

Not viewed in this check: PDF 55, 60, 67, 68 and 69 to 72. Their page_view lines above were not re-verified; text layer only.
