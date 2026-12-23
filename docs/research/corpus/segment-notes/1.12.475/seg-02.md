# Segment 2 of 3: PDF pp. 20 to 38

## Scope

PDF pages 20 to 38 of 55. Printed page numbers are 20 (end of Appendix A), 21 to 25 (References), and none on pages 26 to 38, which carry Figures 1 to 7 with their captions, except that the Figure 7 caption body is not on p. 38. Printed headings on these pages: "References" (p. 21). The heading "A Noise models" is printed on p. 19, outside this segment; p. 20 continues it.

These pages finish the noise-model appendix, which tests whether random physiological variation can explain the measured spread and non-monotonic variance of long-range connection distributions, and then give the bibliography and the first seven figures. Figures 1 and 2 set up the data and the two candidate connectivity models. Figure 3 reports the noise test. Figures 4 to 7 are schematics for the abstraction to position-orientation space and the differential-geometry frame that later sections use.

## Content by section

Appendix A, continued (p. 20). The paragraph on connection-level noise ends by stating that the expected distribution and its variance are computed bin-wise over 200 perturbations. It then varies the range parameter N across the values in the literature. Changing N only scales the variance uniformly and leaves the mean alone, so Figure 3b shows the case N = 200, which the authors take to match Schmidt et al. (1997). The paragraph on injection leakage describes M = 20 cells per injection (Bosking et al., 1997), each selected at an orientation offset by a wrapped Gaussian, with the same 200 repetitions. The range parameter N has no effect on the variance in this model.

References (pp. 21 to 25). Bibliography, cited as printed, with the spelling of the source kept. Cited on pp. 20 to 38: Bosking, Zhang, Buzás et al. (1998), Malach et al. (1993), Field, Hayes and Hess (1993), Hubel and Wiesel (1977) and Schmidt et al. (1997). Listed without a citation on these pages: Kato, Bishop and Orban (1978), Kisvárday et al. (1994, 1997), Dobbins, Zucker and Cynader (1987, 1989) and do Carmo (1976). Two references are in the list but not cited on these pages: Series et al. (2002), which is cited on pp. 18 to 19 for coherent motion in the Discussion and is in the reference list (p. 24), and Sigman et al. (2001), which the full extraction cites in Section 2.2.

Figure 1 (p. 26, caption p. 27). Panel a is a schematic of a receptive field with broad orientation and position tuning, showing the retinotopic envelope of possible continuations and the ideal curve through the field. Panel b is the median distribution of lateral connections (distance > 500 µm) for seven cell clusters in tree shrew V1, redrawn from Bosking et al. (1997, Fig. 6c). Panel c shows distributions for two individual injection sites from Bosking et al. (1997) to show between-site variability.

Figure 2 (p. 28, caption p. 29). Panel a is a schematic of the collinearity model (few continuations, roughly colinear) and the association field (many continuations, Field et al., 1993). Panel b plots predicted connection distributions for the collinearity model (solid) and the general association field (dashed). The caption says these come from the fields in Figure 8a and 8e, which are not on these pages.

Figure 3 (p. 30, caption p. 31). Panel a is the mean connection distribution from Bosking et al. (1997) with ±1 standard deviation bars, peaking near 11 percent, crossing the uniform level near ±40°. Panels b and c are the noise simulations described in the appendix, and they are reported under Simulations below.

Figure 4 (p. 32, caption p. 33). Four panels: the ice-cube cartoon of visual cortex after Hubel and Wiesel (1977), a set of orientation hypercolumns in the superficial layers, the hypercolumns rearranged by retinotopic position, and the R² × S¹ position-orientation space that these hypercolumns sample.

Figure 5 (p. 34, caption p. 35). Panels a to c are schematics showing long-range connections as relations between points in R² × S¹, and how they map onto orientation domains in a cortical orientation map. Panel d is an optical-imaging image with traced long-range connections from Bosking et al. (1997), reproduced, with the injection site marked by white dots.

Figure 6 (p. 36, caption p. 37). Four vector diagrams of the covariant derivative ∇_V acting on the Frenet basis {E_T, E_N}, with the angle θ to a fixed frame. The caption says two numbers, the tangential curvature κ_T and the normal curvature κ_N, fully specify the covariant derivative in two dimensions, and that along a single curve only κ_T is needed.

Figure 7 (p. 38). Six panels in two rows. Panels a and d show the osculating circle and the osculating helicoid approximating a curve and a texture flow near a point. Panels b, c, e and f show the lifted models in R² × S¹ and the compatible receptive fields under the cocircular and cohelicoidal approximations. Page 38 carries only the panel labels and the figure number in the text layer; the caption body does not appear there.

## Architecture and mechanisms

The noise models are applied to a connection histogram that is normalized and quantized from the base distribution (colinear or association field), with each connection shifted by a wrapped Gaussian of zero mean (p. 20; appendix on p. 19). The injection-site model picks M = 20 cells at orientations θ_i = θ_0 + Δθ_σ and sums their centered base distributions, normalized, to the distribution at θ_0 (p. 20).

The collinearity model is described as the predominant model, predicting few continuations (Fig. 2a; caption, p. 29). The association field is the wider alternative (Fig. 2a).

Figure 4 and Figure 5 introduce the abstraction of V1 as R² × S¹: each orientation hypercolumn is a vertical fiber over a retinotopic position, and long-range connections are relations between points of that space (pp. 32 to 35).

Figure 6 introduces the covariant derivative on the Frenet frame of the orientation field, with two curvatures, tangential and normal (p. 36, caption p. 37).

## Equations

No numbered or displayed equations appear on pp. 20 to 38. The three rows below are inline definitions the text gives on these pages. They are listed for the record, not as displayed equations.

| Label as printed | What it defines | Equation as transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| inline, no label | Orientation of the i-th leakage cell | θ_i = θ_0 + Δθ_σ, i = 1…M | θ_0 injection orientation; Δθ_σ wrapped Gaussian offset; M cells | p. 20 |
| inline, no label | Distribution of the offset | Δθ_σ is a wrapped Gaussian of zero mean and variance σ | σ variance (named as variance in text); wrapped Gaussian | p. 20 |
| inline, no label | Tangential and normal curvature | κ_T is the initial rate of rotation of the Frenet frame under a pure displacement along Ê_T, and κ_N under a pure displacement along Ê_N; together they fully specify ∇_V in two dimensions (caption, no formula printed) | ∇_V covariant derivative; V displacement; Ê_T, Ê_N Frenet basis | p. 37 |

## Parameters

| Symbol | Value | Units | Page | Where used |
|---|---|---|---|---|
| N | 200 | total connections | p. 20 | Fig. 3b setting; changing N only scales the variance |
| M | 20 | cells per injection | p. 20; caption p. 31 | Leakage model (Fig. 3c) |
| σ (connection level) | s.d. = 35° | degrees | caption p. 31; title p. 30 | Fig. 3b wrapped Gaussian noise |
| σ (injection leakage) | s.d. = 35° | degrees | caption p. 31; title p. 30 | Fig. 3c Gaussian noise |
| perturbations | 200 | count | p. 20 | Expected distribution and variance, both noise models |
| connection totals in the literature | hundreds (Schmidt et al., 1997); approximately 3500 (Buzás et al., 1998); up to 20K for injection sites of approximately 20 cells (Bosking et al., 1997) | connections | p. 20 | Motivates the range of N |
| long-range distance threshold | > 500 µm | µm | p. 27 | Fig. 1b, data from Bosking et al. (1997) |
| cell clusters | 7 | count | p. 27 | Fig. 1b median |
| Bosking peak and crossing | peak near 11%; crossing of uniform near ±40° | percent; degrees | p. 31 | Fig. 3a description |

The orientation bins of 10° each, and the 18 bins of the base distribution, are given on p. 19 in the appendix text, outside this segment.

## Figures and tables

Figure 1 (p. 26): schematic (a) and data (b, c) from Bosking et al. (1997), on distance and between-site variability.

Figure 2 (p. 28): schematic (a) and model-derived distributions (b) for collinearity and association field.

Figure 3 (p. 30): data (a), simulation (b, connection-level noise), simulation (c, injection leakage).

Figure 4 (p. 32): schematic, four panels, hypercolumn abstraction.

Figure 5 (p. 34): schematic (a to c) and reproduced optical-imaging image (d) from Bosking et al. (1997).

Figure 6 (p. 36): schematic of the covariant derivative on the Frenet frame.

Figure 7 (p. 38): schematic of osculating circle and helicoid approximations and compatible receptive fields.

## Simulations

Noise, connection level (Fig. 3b, p. 30; text p. 20). Input: the colinear base distribution from Fig. 2 (quantized and normalized), with each connection shifted by a wrapped Gaussian of zero mean. Parameter changes: σ set to the value that matches the biological peak and spread (caption: s.d. = 35°), and N = 200 for the plotted case. Reported: the expected distribution spreads and its peak falls toward the data; the non-monotonic variance is not reproduced. The caption adds that this much developmental variation "significantly violates" good continuation.

Noise, injection leakage (Fig. 3c, p. 30; text p. 20). Input: the same base distribution, with M = 20 cells per injection, each at θ_0 + Δθ_σ, summed and normalized. Parameter changes: Gaussian s.d. = 35° (caption), 200 repetitions. Reported: the first-order statistics (spread and peak) can be matched, but the second-order statistics (non-monotonic variance) cannot. The caption states this.

Model-derived distributions (Fig. 2b, p. 28; caption p. 29). Input: the collinearity field (Fig. 8a) and the association field (Fig. 8e), neither on these pages. The plotted collinearity curve runs from about -40° to 40° and peaks near 26%. The caption says only that the collinearity distribution is "very narrow", and that the association field is wider but fixed for all cells.

## Claims, predictions, limits

The authors say that random variation at the level of individual connections or at the injection site can fit the first-order statistics (spread and peak) only by adding noise large enough to violate good continuation (caption, Fig. 3). They say no such noise reproduces the non-monotonic variance (Fig. 3, p. 31; text p. 20).

They say collinearity predicts a distribution too narrow for the measured spread, and that the association field is wider but gives one fixed distribution for every cell, which they say recent studies refute (caption, Fig. 2, p. 29, "see text").

They say the Bosking et al. (1997) data show a unimodal distribution peaking near 11 percent, with wide spread and a non-monotonic variance (Fig. 3a, p. 31). They say Figure 1c shows that individual injection sites differ widely (p. 27).

They say (caption, Fig. 6, p. 37) that along a single curve only κ_T is needed, and that a two-dimensional pattern of orientations needs both κ_T and κ_N.

Caveats in the Figure 1 caption (p. 27), which the authors do not frame as limits: panel b is the median of seven cell clusters, panel c shows two injection sites, and the primate measurements are described as qualitatively similar but coarser (Malach et al., 1993).

## Relations

The noise test extends the Bosking et al. (1997) measurement of tree-shrew horizontal connections (Figs. 1 and 3a) and takes the total-connection counts of Schmidt et al. (1997) and Buzás et al. (1998) as reasons to vary N (p. 20). Fig. 3 runs the noise test on the collinearity base distribution (caption, p. 31); the text on p. 20 says either base, collinear or association field, may be used. Fig. 2 (p. 28) contrasts the collinearity model, described as the predominant model, with the association field of Field et al. (1993). The figures refer to the hypercolumn picture of Hubel and Wiesel (1977) (Fig. 4a) and to Malach et al. (1993) for primate data (Fig. 1 caption). Pages 20 to 38 cite no source for the Fig. 6 frame. In the full text, O'Neill (1966) is cited for the connection form in Section 2.1; do Carmo (1976) appears only in the reference list.

## Forward and backward references

Fig. 8a and 8e (cited in the Fig. 2 caption, p. 29) are the collinearity and association-field fields. They are not on pages 20 to 38; the full extraction places them in a later segment.

Appendix A, p. 19 (outside segment): the wrapped Gaussian definition, the base distribution from Fig. 2 quantized into 18 bins of 10° each, and the total-connection count are defined there. The symbols σ, N, M, θ_0 and Δθ_σ used on p. 20 are defined on pp. 19 and 20 of the appendix.

The text on p. 20 refers to "the statistical test" and to Fig. 3b for the case N = 200. The full extraction also places Section 1.2 (the first presentation of the noise test) earlier in the paper, and Section 3 (results) and Section 3.3 (cell distributions, curvature) later.

Fig. 6 and the frame it uses are presented in Section 2.1 of the full extraction ("The geometry of orientation in the retinal plane"), which precedes Section 2.2. The text on p. 37 and the Fig. 6 caption refer to that discussion.

Figure 7 is placed after Section 2.2 in the full extraction; the text of Section 2.2 is where the cocircular and cohelicoidal approximations are introduced.

Later parts depend on this segment for the statement that the non-monotonic variance cannot be reproduced by random noise (Fig. 3 and its caption), and for the R² × S¹ abstraction of Figs. 4 and 5 and the curvature frame of Fig. 6.

## Uncertain

The body text defines σ as a variance, while the Figure 3 caption and title give σ as a standard deviation of 35°. The text on these pages gives no numeric value for σ; the 35° is read from the figure. If σ is the variance, its value would be 35² = 1225 deg²; if it is the standard deviation, 35°. The segment does not resolve which is meant. The earlier body text (p. 19 and Section 1.2, outside this segment) prints the value as "s.d.235°" in the extraction, presumably with "=" lost; the caption on p. 31 reads "s.d. = 35°".

The p. 20 text and Fig. 3c caption both name the leakage model's cell count as 20, and the Bosking reference (1997) is cited for it. The text of p. 20 reads "approximately as reported in Bosking et al. (1997)", which I did not check against the source.

The inline equations on p. 20 are transcribed from the image; the text layer drops the symbols. κ_T and κ_N are given in words on p. 37 with no formula.

Figure 7's caption body is not on p. 38, so the panel descriptions above come from the panel labels and the text of Section 2.2 only.

## Page log

page_view: PDF p. 20 — end of Appendix A noise model: continuation of the connection-level and leakage-level perturbation text with inline N, M and θ_i definitions
page_view: PDF p. 21 — References (Adini to do Carmo), bibliography
page_view: PDF p. 22 — References (Dobbins to Kapadia), bibliography
page_view: PDF p. 23 — References (Kaschube to Mitchison), bibliography
page_view: PDF p. 24 — References (O'Neill to Series), bibliography
page_view: PDF p. 25 — References (Sigman to Zucker), bibliography
page_view: PDF p. 26 — Figure 1a schematic and Figure 1b/1c median connection plots (Bosking et al. 1997)
page_view: PDF p. 27 — caption of Figure 1
page_view: PDF p. 28 — Figure 2a schematic (collinear and association field) and Figure 2b predicted distributions
page_view: PDF p. 29 — caption of Figure 2
page_view: PDF p. 30 — Figure 3a Bosking data and Figure 3b/3c noise simulations with error bars
page_view: PDF p. 31 — caption of Figure 3
page_view: PDF p. 32 — Figure 4 a to d, hypercolumn abstraction schematics
page_view: PDF p. 33 — caption of Figure 4
page_view: PDF p. 34 — Figure 5 a to c schematics and d reproduced optical-imaging image
page_view: PDF p. 35 — caption of Figure 5
page_view: PDF p. 36 — Figure 6 four vector diagrams of the covariant derivative on the Frenet frame
page_view: PDF p. 37 — caption of Figure 6
page_view: PDF p. 38 — Figure 7 panels a to f with labels only

## Segment check

Counted: no numbered or displayed equations on pp. 20 to 38, as the note says. Inline definitions on p. 20 (θ_i = θ_0 + Δθ_σ for i = 1…M; Δθ_σ a wrapped Gaussian of zero mean and variance σ) are in the Equations table. No parameter tables are printed on these pages. Printed headings: "References" (p. 21), present. Figures 1 to 7 are all present with their captions, except that the Figure 7 caption body is absent from p. 38, as the note says. Nothing was added to the tables.

Checked against the page images (16 items): the inline equations and the variance reading of σ (p. 20); N = 200 for Fig. 3b (p. 20); M = 20 (p. 20); s.d. = 35° for Fig. 3b and 3c (p. 30 titles, p. 31 caption); the ±40° crossing and peak near 11% (p. 31 caption); the distance threshold > 500 µm and the 7 clusters (p. 27); the collinearity span of about -40° to 40° (p. 28 plot); the Figure 6 curvature definitions (p. 37); the Figure 7 caption body absent and panel labels a to f (p. 38); Figure 2 and Figure 3 panel layouts (pp. 28, 30).

Corrected:
- Simulations, Fig. 2b: "peaking near 25%" changed to "peaks near 26%" (the p. 28 plot). The word "narrow" is the caption's "very narrow", not a stated span.
- Equations, κ_T and κ_N row: "components of the covariant derivative ∇_V along Ê_T and Ê_N" changed to the caption's definition, the initial rate of rotation under a pure displacement along each frame direction, with the two numbers fully specifying ∇_V in two dimensions.

Not checked against images: Figs. 4 and 5 (pp. 32 to 35) and the p. 36 vector diagrams beyond their caption. Their descriptions rest on the text layer and the labels.
