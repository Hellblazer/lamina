# Grossberg and Mingolla (1987), segment 3 of 3: PDF pp. 35-50 (printed pp. 150-165)

Source: the PDF text layer for these pages is empty (page markers only), so every page was read from the 130 dpi render, and the appendix pages (PDF 43-46 printed 158-161) and the bibliography (PDF 47-50) were re-rendered at 200 dpi. Printed page = PDF page + 115.

## Scope

PDF pages 35-50, printed pp. 150-165. Printed headings on these pages:
- Section 22 continues on p. 150 (Figs. 28-29 only; its heading is on an earlier page, not in this segment).
- 23. Highlights and the perception of glossiness, pp. 151-152.
- 24. Shape from texture gradients, pp. 152-157.
- 25. Concluding remarks: the dynamic geometry of surface form and appearance, p. 157.
- Appendix: Boundary Contour System Equations, pp. 157-162, with subsections A (oriented masks), B (on-center off-surround, Competition I), C (normalization and push-pull between orientations, Competition II), D (opponent inputs to the cooperative stage), E (oriented cooperation: statistical gates), F (on-center off-surround feedback), and the closing equations at equilibrium, p. 162.
- Acknowledgments, p. 162.
- References 1-82, pp. 162-165 (bibliography pages 47-50).

This part is the closing stretch of the paper. It finishes the closed-loop and open-loop comparison of the cooperative feedback, then argues from brightness and glossiness (Sec. 23) and from texture gradients (Sec. 24) that the boundary web carries the form information, and it ends with the authors' claim that the 2 1/2-D sketch is replaced by a dynamic geometry of multi-scale completion and filling-in (Sec. 25). The appendix gives the equations of the boundary contour system (BCS) that all the simulations used, in stages: oriented masks, two competitive stages, the cooperative gates, and feedback.

## Content by section

- **Section 22, pp. 150-151 (continuation).** Fig. 27's excised orientation field (a vertical band deleted from the shiny-ellipsoid field of Fig. 13) is run through an open-loop and a closed-loop CC loop. Without cooperative feedback (open loop, Fig. 28) the gap stays open. With feedback (closed loop, Fig. 29) the gap closes, and the completed web is nearly indistinguishable from the one produced by a full orientation field (Fig. 16). The authors read this as consistent with Mingolla and Todd (ref. 64) and as evidence that nonlinear feedback makes the global web more symmetric.
- **Section 23, pp. 151-152.** Long-range cooperation can feed back to the second competitive stage and suppress weaker short-range orientational activity, so that at large scales the CC loop can overwhelm OC-filter responses to a highlight. This is offered as the mechanism for fracturing highlight activations. The authors cite Beck and Prazdny (ref. 9): artificial highlights on digitized vase images made a vase look glossy, while a sharp-edged white dot did not. Their claim is that a boundary web can break through the highlight's contours and trigger filling-in, but only when an intensity gradient is present. A highlight on a uniform gray vase produces no web and no glossiness. A second source of glossiness is the highlight's own luminance profile: its feature-contour signal fills in outward until it meets the figure's boundaries, so the highlight looks attached to the surface.
- **Section 24, pp. 152-157.** Smooth shading and discrete texture elements co-occur in natural scenes, and the question is whether the same network handles both. The authors argue that a dense web from a smooth gradient implies a smooth impression of shape, and that a sufficiently fine texture (small squares matching the local mean luminance) leaves the CC response essentially unchanged, so texture gradients probe the spatial scale of grouping. They then take the Todd and Akerstrom (ref. 77) experiments on textured ellipsoids (Figs. 30, 32, 33) and the Glass pattern (ref. 28; Fig. 31). Fig. 32 (elements of constant compression, no elongation) gives little depth impression. The model explains this by the absence of preferred orientations at the periphery: the OC masks cannot favour an orientation, so the second competitive stage does not produce strong oriented bands. Fig. 33 (same ellipsoid, elements elongated along the local surface orientation) gives a strong depth impression, and Todd and Akerstrom used the model to build a measure of element elongation distribution over several spatial scales, and the lowest correlation of that measure with subjects' depth impression across the conditions of their study was 0.985. Figs. 34-36 simulate the response to the textured ellipsoid of Fig. 30: the mask field is irregular (Fig. 34), the second competitive stage responds to luminance contrasts near the centre and to cooperative activity near the edge (Fig. 35), and the cooperative stage tracks the statistical orientation groupings smoothly in the periphery (Fig. 36).
- **Section 25, p. 157.** Classical surface theory assumes infinitesimal regions in which normals and Jacobians are defined. The authors argue this is not consonant with pre-attentive form perception. Self-scaling coordinate systems are induced dynamically by combinations of contrasts, and surface shape emerges from multiple completion and filling-in events across scales. The CC loop is offered as an example of long-range nonlinear feedback overriding local imperfections, so the authors claim a "radical break" from classical geometry.
- **Appendix, pp. 157-162.** A through F define the BCS network. Section A gives the oriented masks as left and right halves (L, R) built from a preprocessed input S; the mask output J is a contrast-amplitude signal insensitive to direction of contrast. B and C are the first and second competitive stages. D gives the opponent signals to the cooperative stage through a dipole field. E defines the cooperative gates. F is the on-center off-surround feedback from the cooperative cell back to the first stage. The closing equations on p. 162 (A1, A21, A8, A22, A23) give the equilibrium computation "up to parameter choices", and A24-A25 give the receptive-field shapes for A and W.
- **Acknowledgments, p. 162.** Thanks to Cynthia Suchta and Carol Yanakakis for manuscript and illustration help.
- **References, pp. 162-165.** Refs 1-82 as printed. The cited works that matter for this part are Beck and Prazdny 1981 (ref. 9, glossiness), Beck 1982 and 1983 (refs 7, 8, textural segmentation), Gibson 1950 (ref. 22), Glass 1973 (ref. 28), Grossberg 1983 (ref. 34), Grossberg and Mingolla 1985 (refs 36, 37), Horn (refs 39-41), Mingolla and Todd 1986 (ref. 64), Todd and Akerstrom (ref. 77), Todd and Mingolla 1983 (ref. 78), Yarbus 1967 (ref. 82).

## Architecture and mechanisms

- **Oriented mask (A1-A3, p. 158).** Left and right half-fields L and R of the receptive field, summed as U and V; J is the rectified sum of contrast terms with the alpha cross-term, normalised by 1 + beta(U+V).
- **First competitive stage (A4, A20, p. 158-161).** On-centre off-surround in w, driven by I and f(J), with a feedback term from the dipole field v.
- **Second competitive stage, orientational push-pull (A5-A8, pp. 158-159).** Shunting on-centre off-surround across orientations m at each position, excitatory weights C_mk = C exp[-mu(m-k)^2] and inhibitory weights E_mk = E exp[-nu(m-k)^2], with mu < nu, so that input at k inhibits most strongly at the perpendicular orientation K.
- **Opponent dipole field (A9, p. 159).** The on-cell and off-cell potentials are tied by ybar_ijK = y_ijk; the excitatory signal f(y) and the inhibitory signal -f(ybar) go to the cooperative stage together.
- **Cooperative gates (A10-A18, pp. 159-161).** A cooperative cell z_ijk fires only if both its two input branches (kernels F and G, the sign-flipped copy) receive net positive input from similarly aligned competitive potentials. Kernels are Gaussian in distance N/P, with cosine orientation tuning raised to powers R and T (odd integers). Signal function g(s) = H[s]^+/(K+[s]^+) (A11), and a threshold-linear output h(z) = L[z-M]^+ (A12).
- **Feedback to the first stage (A19-A23, pp. 161-162).** v_ijk is a shunting on-centre off-surround of the cooperative signals, with spatial kernel W_pqij, feeding back into w (A20, A21) and the equilibrium h(z)/(1+sum h W) (A23).
- **Spatial kernels (A24-A25, p. 162).** A_pqij is constant (value A) inside a disc of radius A_0 and zero outside; W_pqij is constant (value W) inside a disc of radius W_0.
- **Receptive fields.** L and R are parallel linear sides with hemicircular ends (p. 162).

## Equations

Each row lists the label as printed, what it defines, the equation as transcribed from the 200 dpi image, the variables, and the PDF page.

| Label | Defines | Equation | Variables | PDF p. |
|---|---|---|---|---|
| (A1) | Oriented mask output J_ijk | J_ijk = ([U_ijk - alpha V_ijk]^+ + [V_ijk - alpha U_ijk]^+) / (1 + beta (U_ijk + V_ijk)) | U, V (A2, A3); alpha, beta | 43, 47 |
| (A2) | Left-half sum U_ijk | U_ijk = sum over (p,q) in L_ijk of S_pq | S_pq preprocessed input; L_ijk left half of mask (i,j,k) | 43 |
| (A3) | Right-half sum V_ijk | V_ijk = sum over (p,q) in R_ijk of S_pq | S_pq; R_ijk right half | 43 |
| (A4) | First competitive stage w_ijk, original form | dw_ijk/dt = -w_ijk + I + f(J_ijk) - w_ijk sum over (p,q) of f(J_pqk) A_pqij | I tonic input; A_pqij inhibitory strength; f signal | 43 |
| (A5) | Second competitive stage y_ijm | dy_ijk/dt = -y_ijk + (B - y_ijk) sum over m of w_ijm C_mk - (y_ijk + D) sum over m of w_ijm E_mk | B, D; C_mk, E_mk | 44 |
| (A6) | Excitatory orientation weights C_mk | C_mk = C exp[-mu (m-k)^2] | C, mu | 44 |
| (A7) | Inhibitory orientation weights E_mk | E_mk = E exp[-nu (m-k)^2] | E, nu, with mu < nu | 44 |
| (A8) | Equilibrium of second stage | y_ijk = sum over m of w_ijm (B C_mk - D E_mk) / (1 + sum over m of w_ijm (C_mk + E_mk)) | as above | 44 |
| (A8, repeated) | Equilibrium of second stage, restated in the equilibrium list | y_ijk = sum over m of w_ijm (B C_mk - D E'_mk) / (1 + sum over m of w_ijm (C_mk + E_mk)), with E primed in the numerator (DE'_mk) | as above | 47 |
| (A9) | Opponent tie ybar_ijK = y_ijk | ybar_ijK = y_ijk | y, ybar opponent potentials | 44 |
| (A10) | Cooperative potential z_ijk | dz_ijk/dt = -z_ijk + g( sum over (p,q,r) of [f(y_pqr) - f(ybar_pqr)] F^(r,k)_pqij ) + g( sum over (p,q,r) of [f(y_pqr) - f(ybar_pqr)] G^(r,k)_pqij ) | g signal function; F, G kernels | 44 |
| (A11) | Slower-than-linear signal g(s) | g(s) = H[s]^+ / (K + [s]^+) | H, K | 45 |
| (A12) | Threshold-linear output h(z) | h(z) = L [z - M]^+ | L, M | 45 |
| (A13) | Sum over F kernel | sum over (p,q,r) of f(y_pqr) F^(r,k)_pqij | as above | 45 |
| (A14) | Sum over G kernel | sum over (p,q,r) of f(y_pqr) G^(r,k)_pqij | as above | 45 |
| (A15) | Kernel F^(r,k)_pqij | F^(r,k)_pqij = [ exp[-2 (N_pqij/P - 1)^2] |cos(Q_pqij - r)|^R [cos(Q_pqij - k)]^T ]^+ | P, R, T; N, Q | 45 |
| (A16) | Kernel G^(r,k)_pqij | G^(r,k)_pqij = [ -exp[-2 (N_pqij/P - 1)^2] |cos(Q_pqij - r)|^R [cos(Q_pqij - k)]^T ]^+ | as (A15) | 45 |
| (A17) | Distance N_pqij | N_pqij = sqrt( (p - i)^2 + (q - j)^2 ) | positions | 45 |
| (A18) | Direction Q_pqij | Q_pqij = arctan( (q - j) / (p - i) ) | positions | 45 |
| (A19) | Top-down v_ijk | dv_ijk/dt = -v_ijk + h(z_ijk) - v_ijk sum over (p,q) of h(z_pqk) W_pqij | W kernel | 46 |
| (A20) | First stage with feedback | dw_ijk/dt = -w_ijk + I + f(J_ijk) + v_ijk - w_ijk sum over (p,q) of f(J_pqk) A_pqij | v feedback | 46 |
| (A21) | Equilibrium w_ijk | w_ijk = (I + B J_ijk + v_ijk) / (1 + B sum over (p,q) of J_pqk A_pqij) | B | 47 |
| (A22) | Equilibrium z_ijk | z_ijk = g( sum over (p,q,r) of [f(y_pqr) - f(y_pqR)] F^(r,k)_pqij ) + g( sum over (p,q,r) of [f(y_pqr) - f(y_pqR)] G^(r,k)_pqij ) | y_pqR as printed | 47 |
| (A23) | Equilibrium v_ijk | v_ijk = h(z_ijk) / (1 + sum over (p,q) of h(z_pqk) W_pqij) | | 47 |
| (A24) | Kernel A_pqij | A_pqij = A if (p-i)^2 + (q-j)^2 <= A_0; 0 otherwise | A, A_0 | 47 |
| (A25) | Kernel W_pqij | W_pqij = W if (p-i)^2 + (q-j)^2 <= W_0; 0 otherwise | W, W_0 | 47 |

Notes on the table. (A10) and (A22) are as printed; (A22) uses y_pqR where (A10) uses ybar_pqr, so the printed text is not uniform on this point. (A4) and (A20) are the same equation with the feedback term added; (A19) is printed with W_pqij. Printed page numbers are 158 to 162. The page-47 equilibrium set restates (A1), (A8), (A21)-(A23) and does not number new equations.

## Parameters

Values given on these pages:
- beta = 0 in all simulations (A1 text, p. 158, PDF 43).

Constraints or roles given without a value:
- mu < nu (p. 159, PDF 44): mu sets the width of the excitatory orientation weights, nu of the inhibitory weights.
- R and T are positive odd integers (p. 160, PDF 45): sharpness of orientational tuning.
- P: positive constant, the optimal distance of the kernel from (i, j) (p. 161, PDF 46).
- A, A_0, W, W_0: no values on these pages (p. 162, PDF 47).
- C, E, B, D, I, H, K, L, M: no values on these pages.
- alpha: no value on these pages.

## Figures and tables

- Fig. 28 (PDF 35, p. 150): equilibrium activities of the second competitive stage, open-loop simulation for the Fig. 27 input, cooperative feedback removed. Simulation.
- Fig. 29 (PDF 35, p. 150): same stage, closed-loop (normal) condition, completes the web over the gap. Simulation.
- Fig. 30 (PDF 38, p. 153): textured ellipsoid viewed along its long axis, from Todd and Akerstrom (ref. 77). Input image, not network output.
- Fig. 31 (PDF 38, p. 153): Glass pattern, from Glass (ref. 28). Input image.
- Fig. 32 (PDF 39, p. 154): same ellipsoid, elongation due to compression suppressed (compression held constant); Todd and Akerstrom. Input image.
- Fig. 33 (PDF 40, p. 155): same ellipsoid, elements elongated and aligned with local orientation; Todd and Akerstrom. Input image.
- Fig. 34 (PDF 40, p. 155): equilibrium activities of a mask field computed from Fig. 30. Simulation.
- Fig. 35 (PDF 41, p. 156): second competitive stage response to the mask field of Fig. 34, Y field. Simulation.
- Fig. 36 (PDF 41, p. 156): cooperative-stage equilibrium for Fig. 34, Z field. Simulation.
- Tables: none on these pages. The only tabular material is the appendix equations.

## Simulations

1. Figs. 28-29 (PDF 35): excised orientation field from Fig. 27, run through an open-loop CC loop (cooperative feedback removed, Fig. 28) and a closed-loop CC loop (normal, Fig. 29). Reported result: the gap is left open in the open loop and closed in the closed loop. The closed-loop web is nearly indistinguishable from the web driven by the complete field (Fig. 16). Inputs and parameter values beyond those in the appendix are not given on these pages.
2. Figs. 34-36 (PDF 40-41): mask field from the textured ellipsoid of Fig. 30, run through the second competitive stage (Fig. 35) and the cooperative stage (Fig. 36). Reported result: in the periphery, cooperative activity tracks the statistical grouping of orientations, while near the centre the response is driven by local luminance contrasts. Element size relative to image scale is stated only qualitatively.

Parameter changes between simulations are not stated on these pages beyond the open- versus closed-loop switch.

## Claims, predictions, limits

- The cooperative feedback is claimed to bridge gaps in the boundary web that the input mask contrasts do not bridge (p. 151), and to render the global web more symmetric, consistent with Mingolla and Todd (p. 151).
- A gradient is claimed to be needed to generate a web that penetrates a highlight; a uniform gray vase is claimed not to produce glossiness (p. 151-152, citing Beck and Prazdny).
- A highlight's own luminance profile is claimed to give a second source of glossiness at some spatial scales (p. 152).
- Textured displays are claimed to show shape through the same mechanisms, with the depth impression produced by elongation aligned to the surface's circular symmetry (p. 154, citing Todd and Akerstrom's prediction; the lowest correlation of their model-derived elongation measure with subjects' depth impression was 0.985, p. 154).
- The authors claim the classical infinitesimal-region concepts (normal, Jacobian) are not consonant with pre-attentive surface perception (p. 157).
- Limits the authors state: the appendix equations are "up to parameter choices" (p. 162). The page gives no quantitative fit of the model to Fig. 33; the 0.985 is the lowest correlation of Todd and Akerstrom's elongation measure, which they devised using the model, with subjects' depth impression (p. 154).

## Relations

- Builds on: the boundary contour system of Grossberg and Mingolla (1985, refs 36, 37); the appendix "further develops" the BCS of ref. 37 (p. 157).
- Uses data from: Beck and Prazdny 1981 (ref. 9) on highlights; Todd and Akerstrom (ref. 77) and Todd (ref. 76) on textured ellipsoids; Glass 1973 (ref. 28) on the Glass pattern; Mingolla and Todd 1986 (ref. 64) on shape from shading.
- Contrasts with: classical surface geometry (infinitesimal regions, surface normals, Jacobians) (p. 157), and local analog computational units in classical geometric theories (p. 157). Also Gibson's ecological surface gradients (ref. 22; Section 1 of the paper).

## Forward and backward references

- Backward, defined in the text before these pages: the OC filter and the CC loop (Sec. 6-7, "As emphasized in Section 6", p. 152; "orientational competition (Sect. 7)", p. 151). Dipole field and bipole receptive fields (Fig. 8, Fig. 9a; appendix D and E cite Fig. 8 and Fig. 9, p. 159-161, full_text lines 162-185, 538, 591). Boundary web and the shiny ellipsoid (Fig. 13; Figs. 14-18 and 21-22 in Sec. 21 and earlier). The kernels F and G are the bipole kernels of Fig. 9 (full_text line 591). Symbols U, V, J, and alpha, beta are defined in the appendix A on p. 158 of this segment (full_text line 516 holds the same A1 equation).
- Forward, used by later parts: the appendix equations are referred to by name in Section 23 onwards only as "the BCS" and "the CC loop"; no later section on these pages cites an equation label.
- The notes on Sec. 24's Fig. 30-33 claims depend on the second competitive stage and the cooperative stage defined in the appendix (B-E, pp. 158-161).

## Page log

page_view: p. 35 — Figs. 28 and 29 (open- and closed-loop equilibrium activities); end of Section 22 text on p. 150 header.
page_view: p. 36 — text, Section 22 closing and Section 23 start, p. 151.
page_view: p. 37 — text, Section 23 and Section 24 start, p. 152.
page_view: p. 38 — Fig. 30 (textured ellipsoid), Fig. 31 (Glass pattern), text of Section 24, p. 153.
page_view: p. 39 — Fig. 32 (texture compression suppressed), text, p. 154.
page_view: p. 40 — Fig. 33 (elongated elements), Fig. 34 (mask-field equilibrium), p. 155.
page_view: p. 41 — Fig. 35 (second competitive stage), Fig. 36 (cooperative stage), p. 156.
page_view: p. 42 — text, Section 24 end, Section 25, appendix start and part A, p. 157.
page_view: p. 43 — appendix A (A1-A3) and B (A4), p. 158 (200 dpi).
page_view: p. 44 — appendix B-D (A5-A9), p. 159 (200 dpi).
page_view: p. 45 — appendix E (A10-A18), p. 160 (200 dpi).
page_view: p. 46 — appendix E-F (A19-A20), p. 161 (200 dpi).
page_view: p. 47 — equilibrium equations (A1, A21, A8, A22, A23), kernels (A24-A25), acknowledgments, refs 1-4, p. 162 (200 dpi). Bibliography begins here.
page_view: p. 48 — references 5-36, p. 163 (200 dpi). Bibliography.
page_view: p. 49 — references 37-69, p. 164 (200 dpi). Bibliography.
page_view: p. 50 — references 70-82, p. 165 (200 dpi). Bibliography. Ends the paper.

## Segment check

Counted: 25 displayed equations (A1-A25) on PDF 43-47, matching the 25 rows of the table; 0 missing. Parameter constraints on these pages: beta = 0 (p. 158), mu < nu, R and T odd, P positive, A/A_0/W/W_0 unvalued. Figures 28-36 on PDF 35, 38-41, all present; Figs. 30-31 (PDF 38) were not re-viewed in this check. Page log covers PDF 35-50, every page present.

Checked against the page image: A1-A25 (all 25 rows, terms, signs, indices and summation ranges), beta = 0, mu < nu, R/T odd, Figs. 28-29, Fig. 32 caption, Figs. 33-36, and the 0.985 statement.

Added: nothing to the equation table or figure list.

Corrected:
- Section 24 text: "the authors report that Todd and Akerstrom's psychophysical measure of element elongation against perceived depth was 0.985" became "the lowest correlation of that measure with subjects' depth impression across the conditions of their study was 0.985". The page (p. 154) gives 0.985 as a lowest correlation, not a match of the model's measure to impression.
- Claims bullet (p. 154): "the subjects' impression matched the model's elongation measure at 0.985" became "the lowest correlation of their model-derived elongation measure with subjects' depth impression was 0.985".
