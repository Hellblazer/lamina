# Segment 3 of 3: PDF pages 39 to 55 (Ben-Shahar and Zucker 2004, Neural Computation)

## Scope

PDF pages 39 to 55, the last segment of the paper. The pages hold no printed section headings. They carry the captions and graphics of Figures 7 to 15, alternating between a figure page and a caption page. The body text that these figures illustrate (Sections 3.1 to 3.3 and 4, Appendix A, and the reference list) lies on earlier pages in the full text. The reference list is at full_text line 227, so no bibliography page falls in this segment.

The pages do the quantitative work of the paper. They show the connection fields the geometric model predicts for curves (co-circularity, after Parent and Zucker 1989) and for textures (the right helicoidal model, after Ben-Shahar and Zucker 2003b). They then sample those fields the way anatomists sample cells or injection sites, and compare the pooled and individual connection distributions with the anatomical data of Malach et al. (1993) and Bosking et al. (1997). The last figures test whether the result depends on the quantization of curvature (Figure 12), on a non-uniform distribution of cells in curvature (Figures 13 and 14), and on the retinotopic distance between linked cells (Figure 15).

## Content by section

These pages print no section headings, so the content is set out by figure.

Figure 7 (PDF p. 39, caption only). The caption explains the differential geometry behind the model. A curve's tangent and curvature at a point fix an osculating circle, which the caption lifts to a helix in R2 x S1 (panels a and b). For textures, two curvatures at a point fix a right helicoid (panels d and e). Compatible tangents are green and incompatible ones pink. Panels c and f show the induced set of receptive fields that could facilitate a central cell for one curvature tuning. The caption says broad RF tuning dilates the helix and the helicoid, so one position can carry several compatible orientations. The dilation is left out of this figure and used in all later calculations (Figure 8).

Figure 8 (PDF pp. 40 to 41). Panels a to e are curve connection fields for a cell of orientation 150 degrees and curvature kappa of 0.0, 0.08, 0.16 and 0.24 pixels^-1 (a to d), plus the union over curvature tuning for 0 degrees (e). Panels f to j are texture fields for (kappa_T, kappa_N) of (0,0), (0.2,0), (0,0.2), (0.1,0.1) and (0.2,0.2). The caption fixes orientation quantization at 10 degrees, the radius of influence at 4 to 5 hypercolumns, a cortical range of 6 to 8 mm, and a hypercolumn diameter of 1.5 mm. Circles in panels d and i mark the retinotopic zones used in Figure 15. The caption says the curve fields follow the implementation of Iverson (Zucker et al. 1989), and cites Parent and Zucker (1989) for co-circularity and Ben-Shahar and Zucker (2003b) for the texture fields. It compares panel e with the schematic association field in Figure 6b, whose caption is in full_text.

Figure 9 (PDF pp. 42 to 43). Two applications of the texture model. Panels a to d show a tree-stump image, a manually drawn flow (b), the noisy gradient-based orientation field (c), and the field after contextual facilitation with the right helicoidal connections of Figure 8 (d). Knot measurements with no coherent context are rejected. Panels e to g show a plane image, the measured shading flow with edges (f), and the coherent shading field that results on the plane's nose after the background is rejected (g). The caption names uses of the output: segmenting smoothly curved surfaces (Ben-Shahar and Zucker 2003b), shape (Lehky and Sejnowski 1988), shadows (Breton and Zucker 1996), and occlusion in edge classification (Huggins et al. 2001).

Figure 10 (PDF pp. 44 to 45). Anatomical data against model predictions in the orientation domain. Panel a compares the mean distribution of 4 injection sites from Malach et al. (1993) with the expected mean for 4 cells from the texture and curve models. Panel b compares the median of 7 injection sites from Bosking et al. (1997) with the expected median for 7 cells. Panel c shows two individual Bosking sites with qualitatively different distributions, next to model instances sampled from the fields of Figure 8 b, i (solid) and c, j (dashed). The caption says the asymmetry of the pooled Malach distribution probably comes from a bias at the injection site (their Fig. 4D), not from the model. It also says the peaks' height and the orientation at which the graphs cross the uniform distribution agree, and that the variance is strongly non-monotonic.

Figure 11 (PDF pp. 46 to 47). Panel a gives the mean and standard deviation of the 7 Bosking sites, which the authors computed from the published data. The s.d. has two local minima at plus or minus 30 degrees. Panels b and c give the expected s.d. for 7 randomly selected cells under the texture and curve models (100 repetitions). Both show local minima at about plus or minus 30 degrees. The caption says both models give quantitatively similar s.d. results.

Figure 12 (PDF pp. 48 to 49). Texture model only, with curvature quantized to 3 (b), 5 (c) and 7 (d) classes. Each row shows the expected median for 7 cells with plus or minus 1 s.d. bars, the expected s.d., and two individual distributions. Row a is the Bosking data. The caption says the quantization level has little effect on the median and its s.d.

Figure 13 (PDF pp. 50 to 51). A bimodal curvature distribution modeled as a radial Gaussian mixture (mu_0 = 0, sigma_0 = 0.04, mu_1 = 0.2, sigma_1 = 0.05), with 7 curvature classes in the texture model. Panel a is the normalized distribution over tangential and normal curvature. Panel b is the expected median for 7 cells with plus or minus 1 s.d. bars, and panel c is the expected s.d. The caption says Figure 12d is the comparison point.

Figure 14 (PDF pp. 52 to 53). A unimodal Gaussian in tangential and normal curvature (sigma_T = sigma_N = 0.15), with 3 curvature classes in the texture model. The caption states that zero-curvature cells are 8 times more frequent than maximal-curvature cells. Panels a to c follow the layout of Figure 13, and the caption compares them with Figure 12b. The caption says the colinear edge statistics of natural images (Dimitriv and Cowan 1998; August and Zucker 2000; Sigman et al. 2001; Kaschube et al. 2001; Geisler et al. 2001; Pedersen and Lee 2002) suggest this unimodal shape.

Figure 15 (PDF pp. 54 to 55). Predictions by retinotopic annulus, for the texture model only. Columns are the small, medium and large annuli (the circles of Figure 8 d and i). Row a is the expected mean for 4 cells, row b the expected median for 7 cells, and row c the individual distributions for low- and high-curvature cells. The caption says the spread grows with retinotopic distance. It says symmetric peaks away from the iso-orientation domain develop with distance, and that the standard-error minima coincide with these peaks, so they can serve as "statistical anchors" for experiment. High-curvature cells (dashed) produce those peaks.

## Architecture and mechanisms

Long-range horizontal connections link receptive fields that are compatible in position and orientation (Figure 7 c and f, PDF p. 39). Each cell has a curvature tuning. For curves this is one kappa, and for textures a pair (kappa_T, kappa_N) (Figure 8, PDF p. 41). The connection field of a cell is the set of compatible receptive fields that the geometry predicts, with each position a hypercolumn and each bar the orientation of one neuron (Figure 8 caption, PDF p. 41).

Broad RF tuning dilates the compatible structure, so a field can contain several orientations at one hypercolumn (Figure 7 caption, PDF p. 39; Figure 8 caption, PDF p. 41). A retinotopic radius of influence of 4 to 5 hypercolumns bounds each field (PDF p. 41). Two model families appear. The curve model uses co-circularity fields (panels a to e, PDF p. 40), and the texture model uses right helicoidal fields (panels f to j, PDF p. 40). The curve fields are the osculating-circle projections of Parent and Zucker (1989), and the texture fields are the right helicoid of Ben-Shahar and Zucker (2003b).

Population mechanisms are set out in the Figure 13 to 15 captions (PDF pp. 50 to 55). A population of computational cells is given a curvature distribution. Sampling 4 or 7 cells at random, repeated 100 times, produces the expected distribution and its standard error. The same procedure is applied with the cells at distances in three annuli.

## Equations

No numbered or displayed equations appear on PDF pp. 39 to 55. The expressions on these pages are inline, in the captions (kappa values, (kappa_T, kappa_N) pairs, and the mixture and Gaussian parameters). They are listed under Parameters, so this table has no rows.

| Label as printed | What it defines | Equation transcribed from the image | Variables | PDF page |
|---|---|---|---|---|

## Parameters

| Symbol | Value | Units | PDF page | Where used |
|---|---|---|---|---|
| kappa (curve) | 0.0, 0.08, 0.16, 0.24 | pixels^-1 (as printed in the Figure 8 caption) | 41 | Curve fields a to d, Figure 8 |
| (kappa_T, kappa_N) (texture) | (0.0,0.0), (0.2,0.0), (0.0,0.2), (0.1,0.1), (0.2,0.2) | printed in the Figure 8 caption, f to j | 41 | Texture fields f to j, Figure 8 |
| Orientation quantization | 10 | degrees | 41 | All fields, Figure 8 caption |
| Radius of influence | 4 to 5 non-overlapping hypercolumns | hypercolumns | 41 | Fields, Figure 8 caption |
| Cortical range of horizontal connections | 6 to 8 | mm | 41 | Radius, citing Gilbert and Wiesel (1989) |
| Hypercolumn diameter | 1.5 | mm | 41 | Radius, citing ocular dominance domains |
| Orientation preference of the curve example | 150 | degrees | 41 | Centre bars, Figure 8 a to d |
| Orientation preference of the union and the texture example | 0 (union), horizontal (texture) | degrees | 41 | Figure 8 e and f to j |
| Malach sample | N = 4 injection sites, 100 repetitions | not applicable | 45 | Expected mean, Figure 10 a |
| Bosking sample | N = 7 injection sites or cells, 100 repetitions | not applicable | 45, 47 | Expected median and s.d., Figures 10 b, 11 b and c |
| s.d. local minima | plus or minus 30 | degrees | 47 | Figure 11 a to c |
| Curvature classes in Figures 10 and 11 | 5 (per the body text, Section 3.2; the captions do not print it) | classes | 45, 47 | Quantization, the Figure 10 and 11 models |
| Curvature classes in Figure 12 | 3, 5, 7 | classes | 49 | Figure 12 b, c, d |
| Bimodal mixture | mu_0 = 0, sigma_0 = 0.04, mu_1 = 0.2, sigma_1 = 0.05 | printed in the Figure 13 caption | 51 | Figure 13 a to c, 7 classes |
| Unimodal Gaussian | sigma_T = sigma_N = 0.15 | printed in the Figure 14 caption | 53 | Figure 14 a to c, 3 classes |
| Zero-to-maximum frequency ratio | 8 | none | 53 | Figure 14 caption |
| Error bars | plus or minus 1 standard error (Figure 10); plus or minus 1 s.d. (Figures 12 to 14) | none | 45, 49, 51, 53 | Figures 10 and 12 to 14 |
| Retinotopic annuli | small, medium, large (radii not printed; all beyond one hypercolumn diameter) | not printed | 55 | Figure 15 columns, circles in Figure 8 d and i |

## Figures and tables

Figure 7 (PDF p. 39): caption only; differential geometry of the osculating circle and right helicoid; schematic. The figure itself is not on these pages.

Figure 8 (PDF pp. 40 to 41): ten panels of model connection fields for curves and textures; computed model fields, a simulation of the geometry.

Figure 9 (PDF pp. 42 to 43): flow and shading computation on a tree-stump image and a plane image; simulation on natural images.

Figure 10 (PDF pp. 44 to 45): data (Malach et al. 1993; Bosking et al. 1997) against model expected distributions; data and simulation.

Figure 11 (PDF pp. 46 to 47): standard deviation of the Bosking data (computed by the authors from the published data) and of the two models; data and simulation.

Figure 12 (PDF pp. 48 to 49): quantization sweep, texture model; simulation, with Bosking data in row a.

Figure 13 (PDF pp. 50 to 51): bimodal curvature distribution (a, distribution surface; schematic) and expected median and s.d. (b and c); simulation.

Figure 14 (PDF pp. 52 to 53): unimodal curvature distribution, same layout as Figure 13; simulation.

Figure 15 (PDF pp. 54 to 55): predictions by annulus, texture model; simulation.

## Simulations

Simulation 1, Figure 9 (PDF pp. 42 to 43). Protocol: contextual facilitation of measured texture and shading orientation fields with the right helicoidal connections of Figure 8. Inputs: a tree-stump image and a plane image, with gradient-based and shading-based measurements. Reported: coherent texture flow retained on the stump, measurements in the knot rejected, a coherent shading field on the plane's nose, and the background shading rejected. No numbers are printed.

Simulation 2, Figure 10 (PDF pp. 44 to 45). Protocol: sample 4 cells (Malach comparison) or 7 cells (Bosking comparison) at random from the model fields, repeat 100 times, and compute the expected mean or median with its standard error. Inputs: the curve and texture fields of Figure 8 at 10-degree quantization, with 5 curvature classes. Reported: a peak near 11% at zero orientation difference for the median, a crossing of the uniform level near plus or minus 40 degrees, and individual low- and high-curvature distributions (panel c). These values are read from the plots.

Simulation 3, Figure 11 (PDF pp. 46 to 47). Protocol: as Simulation 2 for the standard deviation of 7 cells, 100 repetitions. Reported: local minima of the s.d. at plus or minus 30 degrees in the data and in both models.

Simulation 4, Figure 12 (PDF pp. 48 to 49). Protocol: as Simulation 2, texture model only, with 3, 5 and 7 curvature classes. Reported: the median and s.d. change little with the number of classes. The s.d. keeps its local minima near plus or minus 30 degrees.

Simulation 5, Figure 13 (PDF pp. 50 to 51). Protocol: cells distributed by the radial bimodal mixture with mu_0 = 0, sigma_0 = 0.04, mu_1 = 0.2, sigma_1 = 0.05; texture model with 7 classes; expected median and s.d. of 7 cells. Reported: the median hardly changes, and the Figure 13 caption asks for a comparison with Figure 12d (the "more pronounced" wording is the note's, not the caption's; the plot was not checked).

Simulation 6, Figure 14 (PDF pp. 52 to 53). Protocol: cells distributed as a unimodal Gaussian with sigma_T = sigma_N = 0.15, texture model with 3 classes. Reported: the peak of the median is slightly raised, and the non-monotonic s.d. is kept. The text (Section 3.3) says the same holds for other sigma values and quantization levels.

Simulation 7, Figure 15 (PDF pp. 54 to 55). Protocol: expected mean (4 cells) and median (7 cells), 100 repetitions, sampled from three annuli beyond one hypercolumn diameter; individual cells split into low- and high-curvature groups. Reported: the spread grows with annulus; symmetric peaks away from the iso-orientation domain grow with distance; the minima of the standard error sit at those peaks; high-curvature cells produce them.

## Claims, predictions, limits

Stated by the captions on these pages. Model predictions: the pooled distribution is wide and peaks at zero orientation difference (Figure 10); the s.d. is non-monotonic with minima near plus or minus 30 degrees, in both models and in the Bosking data (Figure 11); the predictions survive curvature quantization at 3, 5 and 7 levels (Figure 12); they survive bimodal and unimodal curvature distributions (Figures 13 and 14); and the annulus dependence is a testable prediction (Figure 15), with the peaks offered as "statistical anchors" for empirical verification.

Limits stated on these pages: the Malach asymmetry is attributed to an injection-site bias and not to the model (Figure 10 caption); the Figure 8 fields are "just a few examples sampled from the models" (Figure 8 caption); the dilation is omitted from Figure 7 for clarity (Figure 7 caption). The Figure 9 caption lists applications, but the figure shows only one example each, with no quantitative score.

## Relations

Works the captions and figures name, cited as printed on these pages: Malach et al. (1993) for the anatomical data of Figure 10, and Bosking et al. (1997) for the anatomical data of Figures 10 to 12; Parent and Zucker (1989) for co-circularity; Zucker et al. (1989) for the Iverson implementation of the curve fields (Figure 8 caption); Ben-Shahar and Zucker (2003b) for the right helicoidal texture model (Figures 7 to 9); Gilbert and Wiesel (1989) for the 6 to 8 mm cortical range; Kato et al. (1978) and Orban (1984) for the bimodal curvature distribution (Figure 13 caption); Dimitriv and Cowan (1998), August and Zucker (2000), Sigman et al. (2001), Kaschube et al. (2001), Geisler et al. (2001) and Pedersen and Lee (2002) for the unimodal natural-image edge statistics (Figure 14 caption); Lehky and Sejnowski (1988), Breton and Zucker (1996) and Huggins et al. (2001) for the applications of the flow result (Figure 9 caption).

The captions on these pages do not say that the model replaces any of these works. The Figure 10 caption names Fig. 4D of Malach et al. (1993) as the probable source of the pooled asymmetry.

## Forward and backward references

Backward. The Figure 8 caption refers to Figure 6b, the schematic association field, whose caption is in full_text near the Figure 6 entry (before the Figure 7 entry). The Figure 8 caption also refers to the dilation in the Figure 7 caption (this segment) and to the retinotopic zones of Figure 15 (this segment). The Figure 11 caption refers to Figure 10b; the Figure 13 and 14 captions refer to Figure 12d and 12b. The Figure 10 caption refers to Fig. 4D of Malach et al. (1993), which is not in this document.

Symbols used here and defined elsewhere. kappa_T and kappa_N (the tangential and normal curvatures of a texture) and kappa = sqrt(kappa_T^2 + kappa_N^2) are defined in Section 3.3 of the body (full_text, before the Figure 13 placeholder). The mixture parameters mu_0, sigma_0, mu_1 and sigma_1 are defined in the same section. The unimodal parameters sigma_T and sigma_N are defined there too. The five curvature classes used in Figures 10 and 11 are stated in Section 3.2, with the 3- and 7-class variants.

Forward. Section 4 (Discussion) refers to Figure 15 for the predictions by distance, and cites Kisvarday et al. (1997) for a possible verification. It says the curve and texture models cannot be told apart by the orientation statistics, which rests on Figures 8 and 10 to 12. Section 3.3 and the Figure 13 and 14 results are the basis for the claim that the conclusions do not depend on an assumed curvature distribution of cells.

## Page log

page_view: PDF p. 39 — caption of Figure 7 only; no figure image on this page.
page_view: PDF p. 40 — Figure 8 panels a to j (curve and texture connection fields), no caption.
page_view: PDF p. 41 — caption of Figure 8, with the parameter values.
page_view: PDF p. 42 — Figure 9 panels a to g (texture and shading images and flow results).
page_view: PDF p. 43 — caption of Figure 9.
page_view: PDF p. 44 — Figure 10 panels a to c (anatomical data against model predictions).
page_view: PDF p. 45 — caption of Figure 10.
page_view: PDF p. 46 — Figure 11 panels a to c (Bosking mean and s.d. and the two model s.d.).
page_view: PDF p. 47 — caption of Figure 11.
page_view: PDF p. 48 — Figure 12 panels a to d (quantization sweep, texture model).
page_view: PDF p. 49 — caption of Figure 12.
page_view: PDF p. 50 — Figure 13 panels a to c (bimodal curvature distribution, median, s.d.).
page_view: PDF p. 51 — caption of Figure 13.
page_view: PDF p. 52 — Figure 14 panels a to c (unimodal curvature distribution, median, s.d.).
page_view: PDF p. 53 — caption of Figure 14.
page_view: PDF p. 54 — Figure 15 panels a to c (predictions by annulus).
page_view: PDF p. 55 — caption of Figure 15; last page of the document.

## Uncertain

No numbered equation appears on these pages, so the equation table is empty. If the body equations of Sections 2 and 3 carry the kappa definitions, those are on earlier pages and outside this segment.

The bibliography is not on these pages. Whether any earlier page holds a reference list is for the segment that covers it.

Figure 7's image is not on these pages. Its page is presumably 38, which is not in this segment.

Values from the plots are read by eye from the rendered images at 130 dpi and are approximate: the peak of about 11% in Figure 10b, the crossing near plus or minus 40 degrees, and the individual-cell peaks in Figure 10c. The uniform-distribution lines are not given numerically.

The curvature units for the mixture and Gaussian parameters (Figures 13 and 14) and the annulus radii (Figure 15) are not printed on these pages. The Figure 10 caption refers to Figure 8 b and i for the solid curves and c and j for the dashed ones, which pairs curve and texture fields of different curvature; the pairing is as printed.

Section count. The pages print no section or subsection headings, so the sections count is 0.

## Segment check

Counted: no numbered or displayed equations on PDF pp. 39 to 55 (confirmed on the page images of pp. 41, 45, 47, 51, 53). The only formulas are inline parameter values in captions. Figure captions: 7 to 15 all present. Parameter values in the captions: Figure 8 (kappa 0.0, 0.08, 0.16, 0.24; texture pairs f to j); Figure 13 (mu_0, sigma_0, mu_1, sigma_1); Figure 14 (sigma_T = sigma_N = 0.15, 8x ratio, 3 classes). Figure 11 minima at plus or minus 30 degrees (p. 47). No equation rows were added.

Corrected (old to new):
- Parameters, texture pairs (kappa_T, kappa_N): "not printed" to "printed in the Figure 8 caption, f to j".
- Parameters, bimodal mixture: "not printed" to "printed in the Figure 13 caption".
- Parameters, unimodal Gaussian: "not printed" to "printed in the Figure 14 caption".
- Simulation 5: "the non-monotonic s.d. is more pronounced than in Figure 12d" to a statement that the caption asks for comparison with Figure 12d; the "more pronounced" claim is not in the caption and the plot was not checked.

Checked against the page image (about 17 items): kappa values and texture pairs (p. 41); curve and texture caption parameters (10-degree quantization, 4 to 5 hypercolumns, 6 to 8 mm, 1.5 mm, 150 degrees, 0 degrees union) (p. 41); Figure 10 caption (N=4 and N=7, 100 repetitions, Fig. 4D, Fig. 8b,i and 8c,j) (p. 45); Figure 11 caption (minima at plus or minus 30, 7 sites, 100 repetitions) (p. 47); Figure 13 caption (mu, sigma values, 7 classes, Fig. 12d) (p. 51); Figure 14 caption (sigma_T = sigma_N = 0.15, 8x ratio, 3 classes, Fig. 12b) (p. 53).

Not checked, left as written: the plot-read values in Simulation 2 (peak near 11%, crossing near plus or minus 40 degrees, p. 44 to 45 plots), the Figure 12 to 15 plot behaviour, the Figure 15 annulus radii (not printed on p. 55, consistent with the note), and the curve-class count of 5 (stated in Section 3.2 of the body, not in this segment).
