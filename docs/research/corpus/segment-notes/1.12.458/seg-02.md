# Segment 2 of 3: PDF pages 21-40 (printed pages 17-36)

## Scope

PDF pages 21 to 40, which print as pages 17 to 36 (PDF page minus 4). Page 40 ends mid-sentence ("...not") and the sentence continues in segment 3. No bibliography appears on these pages; the references start later in the document.

Headings as printed, with printed pages:
- Projection Field vs. Receptive Field (19)
- Cortical Point Spread Functions (19 to 21)
- Psychophysical Data and Simulations (20)
- Illusory Contour Formation (20)
- Contour Sensitivity to Spatial Context (23)
- Contour Sensitivity to Support Ratio (23 to 27)
- Mapping Network Activity into Illusory Contour Clarity (27)
- Detection Threshold Context-Sensitivity (28)
- Contrast-Sensitive Temporal Dynamics of Perceptual Grouping (28)
- Destabilization of Perceptual Grouping by Unbalanced Excitation and Inhibition (31)
- Destabilization of Development by Unbalanced Excitatory and Inhibitory Learning (34)
- DISCUSSION (34), with paragraphs on folded feedback (35), the 6-to-4 pathway (35), attention and learning (35 to 36)
- Comparison with other models (36)

This part takes the trained network from the developmental stage described in segment 1 and tests it against adult data. It runs five kinds of test. Projection and point-spread fields are compared with anatomy and optical data (pp. 19 to 21). Illusory-contour strength and the support-ratio curves are compared with human clarity ratings (pp. 20 to 27). Detection thresholds are compared with Polat and Sagi (p. 28). Time courses of the layer 4 and 2/3 cells are shown for three cases (pp. 28 to 30, 32). Finally, the kernel-reduction tests check that the balance of inhibition is needed for the bipole property (pp. 31 to 33). The discussion then draws the consequences for attention and for models in the field (pp. 34 to 36).

## Content by section

**Projection field vs. receptive field (p. 19).** Fitzpatrick (1996) reports that tree shrew projection fields reach more than 2 mm from the injection site, about 15 degrees of eccentricity, while the classical receptive fields there are under 5 degrees. Das and Gilbert (1995) report a cat point-spread distribution 20 times larger than the spiking distribution. The model's layer 2/3 cell has a classical receptive field much smaller than its projection field (Fig. 5, p. 18). The authors trace the gap to the bipole requirement: long-range horizontal input does not fire the cell alone.

**Cortical point spread functions (pp. 19 to 21).** Grinvald et al. (1994) measured an asymmetric PSF in macaque V1, with twice the spread parallel to the V1/V2 border. They fit it with a 2-D exponential with space constant 3.0 mm perpendicular to ocular dominance columns and 1.5 mm parallel to them. The authors use 1.5 mm, because the model is monocular. They map cortical distance to hypercolumns with a 450 µm diameter parallel to OD columns and 900 µm perpendicular (p. 19). Fig. 6 (p. 21, PDF 25) shows the model PSF coinciding with the exponential from 0 through plus or minus four hypercolumns; the model falls to zero only at the plot edge beyond that. The caption's close match out to four is confirmed on the image. The authors state the match is set by a cap on horizontal projection range, put in for computational tractability.

**Psychophysical data and simulations (pp. 20 to 27).** The authors state that the developed network, with no further change, is tested against adult perceptual-grouping data. Collinear facilitation (von der Heydt et al. 1984; von der Heydt and Peterhans 1989; Field et al. 1993; Grosof et al. 1993; Polat and Sagi 1993, 1994; Kapadia et al. 1995) is cited as the motivation. The model is restricted to horizontal and vertical orientations.

Illusory contour formation (p. 20, Fig. 7, p. 22): a 5 x 5 square and a 5 x 3 rectangle are separated by a 5-pixel gap. Layer 4 responds at the edges and corners because layer 6 to 4 inhibition end-stops the responses. Layer 2/3 groups the collinear tops across the gap (Case 2), but not the non-collinear lower edges (Case 3). The authors read this as inward but not outward grouping, which they take to show the bipole property at layer 2/3.

Spatial impenetrability (p. 23, Fig. 8, p. 24): two aligned vertical bars, 8 pixels wide with a 6-pixel gap, group vertically. Adding horizontally aligned 2-pixel squares in the gap produces horizontal grouping, which suppresses the vertical grouping. The authors attribute this to cross-orientation inhibition developed in layers 2/3 and 4. They cite Kapadia et al. (1995) and von der Heydt et al. (1984) for the same effect in data.

Support ratio (pp. 23 to 27, Fig. 9, pp. 25 to 26): top panel plots Shipley and Kellman (1993) clarity ratings against support ratio, which rise roughly linearly, with model results overlaid. The model uses 3-pixel rectangles with an 8-pixel length-plus-gap, gap 4 to 1 pixels. Bottom panel plots Lesher and Mingolla (1993) data, which show an inverted U, for bar widths 5, 9 and 17 (labels as printed). The model uses 2-pixel bars and a 4-pixel gap, with 1, 2, 3 and 4 bars per side at inter-bar spacing 3, 2, 1 and 0 px (the plotted model has four points). The authors say the model cannot form contours below support ratio 0.5. The model's inverted U is shifted right of the data, which the authors attribute to wider inducers relative to gap size. The Shipley and Kellman citation is "1992" in the text and "1993" in the caption; both appear as printed.

Mapping to clarity (p. 27): ICC is a linear map of the mean layer 2/3 suprathreshold activity in the gap (eqs. 1 and 2 below). The authors say both data sets fit with ϱ = 0.85.

Detection threshold (p. 28, Fig. 10, p. 29): Gabor flankers (Polat and Sagi 1993). Overlapping flankers raise the threshold; non-overlapping flankers at 5 pixels lower it most. At 9 pixels the baseline is recovered. The baseline is set as the amplitude at which the average layer 2/3 activity in a 5 x 5 window reaches 0.05. The authors note that the model misses the data at large separations, which they attribute to the simplifications.

Temporal dynamics (pp. 28 to 30, Figs. 11 and 12, pp. 30 and 32): Fig. 11 shows layer 4 and layer 2/3 in Case 1 (object contour) at input levels 0.75, 1.5 and 10.0. Layer 4 has an early burst that subsequent inhibition from layer 6 attenuates; higher input peaks earlier and settles higher. Layer 2/3 follows the same pattern. Fig. 12 (top) shows Case 2 (gap between two collinear edges): the layer 2/3 cell settles above output threshold Γ = 0.1 at all three inputs, so an illusory contour forms. Fig. 12 (bottom) shows Case 3 (gap next to one edge): the cell stays below threshold at all three inputs.

Destabilization of grouping (p. 31, Fig. 13 top and bottom, p. 33): the bipole rule requires layer 2/3 cells to stay subthreshold unless driven from both sides. The authors predict it fails if either source of inhibition is lost, which they say shows that collinear selectivity depends on balance across several layers. Fig. 13 (top) varies W+, the layer 6 to 4 surround kernel: at 50% reduction the bipole rule still holds, at 60% the Case 3 cell goes suprathreshold, and the authors describe a slow spread of activity from line ends and corners through the layer 2/3 to 5 to 6 to 4 loop. Fig. 13 (bottom) varies T+, the layer 2/3 disynaptic inhibition kernel: at 30% the cell stays subthreshold, at 50% it is suprathreshold but at a low rate, and at 60% the bipole property is lost.

Destabilization of development (p. 34): reducing the inhibitory kernels in layer 4 or 2/3 to about half their values can break the bipole property. Then development runs away, because more excitatory learning (eqs. 29 and 33) gives more activity, which gives more excitatory learning. The authors name two stabilizing parameters: C3 in eq. 38 and τ in eq. 35. They say network development and learning are robust to changes in these parameters, provided W+ and T+ reach large enough values.

Discussion, folded feedback (pp. 35 to 36): layer 2/3 boundary signals feed layer 6 via layer 5 (Gilbert and Wiesel 1979; Ferster and Lindström 1985). Layer 6 drives the on-center off-surround from layer 6 to 4, which the authors call folded feedback (Grossberg 1999). The 6-to-4 pathway is predicted to (1) keep contrast sensitivity to LGN input, (2) select the strongest groupings, (3) receive top-down attentional modulation from V2 and other cortical areas, and (4) deliver top-down attentional signals to LGN. The model uses this pathway to simulate attention propagating along a curve (Grossberg and Raizada 2000; Roelfsema et al. 1998). The authors also explain why V1 layer 6 is the layer most reduced by cutting V2 feedback (Sandell and Schiller 1982), and why attention is on-center off-surround (Bullier et al. 1996).

Discussion, development and learning (p. 36): the model is said to give an account of adult plasticity after lesions, citing Grossberg 1980; Merzenich et al. 1988; Carpenter and Grossberg 1991; Karni and Sagi 1991; Bailey et al. 1992; Kandel and O'Dell 1992; Gilbert and Wiesel 1992; Mayford et al. 1992; Poggio, Fahle and Edelman 1992; Zohary et al. 1994. The authors predict that layer 6 to 4 modulates layer 4 but cannot fully activate it, citing Wittmer, Dalva and Katz (1997) for weak ferret layer 6 to 4 circuitry, and Hupé et al. (1997) for V2 feedback that modulates but does not create center-surround interactions in V1. They conclude that direct bottom-up input is needed to fire layer 4 because the indirect 6-to-4 route can only modulate.

Comparison with other models (p. 36): models that do not address illusory contours (Stemmler et al. 1995; Li 1998; Somers et al. 1998; Yen and Finkel 1998) are said to miss von der Heydt et al. (1984) and Sheth et al. (1996) data and to lack closure for surface reconstruction. Layer 2/3 bipole cells respond to real and illusory contours (Sheth et al. 1996) and connect by coaxial horizontal axons (Bosking et al. 1997; Schmidt et al. 1997a). The paragraph ends mid-sentence on p. 36.

## Architecture and mechanisms

- Layer 6 to 4 on-center off-surround (folded feedback): drives layer 4 modulation and end-stopping; cannot fully fire layer 4 alone (pp. 20, 35 to 36). Kernel W+ (eq. 21, defined outside this segment).
- Layer 4 interneurons activated by layer 6: attenuate the layer 4 early burst (p. 28).
- Layer 2/3 long-range horizontal excitation (bipole): grouping between collinear cells across the gap (p. 20, Fig. 7). Its spatial reach is four hypercolumns, a cap set for tractability (pp. 20 to 21).
- Layer 2/3 disynaptic inhibition, kernel T+ (eq. 26): keeps unsupported cells subthreshold (p. 31, Fig. 13 bottom).
- Layer 2/3 pyramidal apical dendrites: the source of the point-spread signal (p. 20).
- Cross-orientation inhibition in layers 2/3 and 4: produces spatial impenetrability (p. 23).
- Layer 5: relays layer 2/3 boundary signals to layer 6 (p. 35).
- Bipole property: layer 2/3 fires only when driven from both sides (pp. 20, 31).

## Equations

| Label as printed | What it defines | Equation (from image) | Variables | PDF page |
|---|---|---|---|---|
| (1) | Mapping of layer 2/3 activity to illusory-contour clarity (ICC) | ICC = ϱ(C_max − C_min) z̄ + C_min | ϱ scaling parameter; C_max, C_min maximum and minimum of the clarity scale; z̄ mean suprathreshold layer 2/3 activity along the gap | 31 (printed p. 27) |
| (2) | Mean suprathreshold activity in the gap | z̄ = Σ_{ij∈gap} [z_ij − Γ]+ / Σ_{ij∈gap} 1 | z_ij layer 2/3 excitatory activity at (i,j); Γ output threshold; [·]+ rectification; the denominator counts gap cells | 31 (printed p. 27) |

Other displayed equations: none on these pages. The text cites eqs. 21, 26, 29, 33, 35 and 38, and these are not displayed here.

## Parameters

| Symbol | Value | Units | Page | Used in |
|---|---|---|---|---|
| ϱ | 0.85 | none | 28 (PDF 32) | Eq. 1, fits to both data sets |
| Γ | 0.1 | activity units | 31 (PDF 35) | Output threshold; Fig. 12 and 13 cell-activation tests |
| Baseline threshold | 0.05 | activity | 29 (PDF 33) caption | Layer 2/3 average in a 5 x 5 window, Fig. 10 |
| Hypercolumn diameter | 450 µm parallel to OD columns; 900 µm perpendicular | µm | 19 | Mapping cortical distance to model hypercolumns |
| PSF space constant | 1.5 mm (parallel to OD columns, monocular model); 3.0 mm perpendicular in the Grinvald fit | mm | 19 | Fig. 6 comparison |
| Iso-orientation column spacing | 450 µm | µm | 21 (Fig. 6 caption) | Conversion of PSF to column metric |
| Horizontal projection reach | 4 hypercolumns | hypercolumns | 20 to 21 | Model cap; Fig. 6 and Fig. 9 limit |
| Fig. 7 input | 5 x 5 square, 5 x 3 rectangle, 5-pixel gap | pixels | 20; 22 caption | Illusory-contour simulation |
| Fig. 8 input | bars 8 px wide, 6 px gap; squares 2 px wide | pixels | 24 caption | Spatial impenetrability |
| Fig. 9 top | rectangles 3 px wide; length plus gap 8 px; gap 4 to 1 px | pixels | 25 caption | Support ratio simulation |
| Fig. 9 bottom | bars 2 px wide; gap 4 px; spacing 3 to 0 px; 1, 2, 3, 4 bars per side; square side 384 px; pacman radius 128 px; gap 128 px | pixels | 25 to 26 | Inverted-U simulation |
| Fig. 10 | flanker separation 5 to 10 px (model plotted over this range; baseline reached at 9 px) | pixels | 29 | Detection-threshold simulation |
| Fig. 11 and 12 input levels | 0.75, 1.5, 10.0 | input units | 30, 32 | Temporal dynamics |
| Fig. 13 W+ coefficients | 1.0, 0.5, 0.4 (legend) | multiplier | 33 | Kernel reduction; text says 50% and 60% |
| Fig. 13 T+ coefficients | 1.0, 0.7, 0.5, 0.4 (legend) | multiplier | 33 | Kernel reduction; text says 30%, 50%, 60% |
| C3 | not given a value here | n/a | 34 | Eq. 38 stability parameter |
| τ | not given a value here | n/a | 34 | Eq. 35 stability parameter |

Inconsistency: the Fig. 13 top caption reads "reduced by 40% and 50%", while the legend shows coefficients 0.5 and 0.4 and the text says 50% and 60%. The Fig. 13 bottom caption reads 30%, 40%, 50%, while the legend and the text give 30%, 50%, 60%. Both are recorded as printed.

## Figures and tables

- Uncaptioned data and simulation pair, p. 17 (PDF 21): Ruthazer and Stryker (1996) cluster index against days from eye opening; model orientation bias against time. Data.
- Fig. 5, p. 18 (PDF 22): Fitzpatrick (1996) polar projection field, data; model projection field after learning, simulation.
- Fig. 6, p. 21 (PDF 25): Grinvald et al. (1994) cortical PSF against model PSF, hypercolumns −4 to 4; data and simulation.
- Fig. 7, p. 22 (PDF 26): input image (a), layer 4 (b) and layer 2/3 (c) activities for the square and rectangle; simulation.
- Fig. 8, p. 24 (PDF 28): two bars with and without squares; layer 2/3 activity; simulation.
- Fig. 9, pp. 25 to 26 (PDF 29 to 30): Shipley and Kellman (1993) and Lesher and Mingolla (1993) clarity against support ratio, with model; data and simulation.
- Fig. 10, p. 29 (PDF 33): Polat and Sagi (1993) threshold elevation against separation, with model; data and simulation.
- Fig. 11, p. 30 (PDF 34): Case 1 layer 4 and layer 2/3 activity over time at three input levels; simulation.
- Fig. 12, p. 32 (PDF 36): Case 2 and Case 3 layer 2/3 activity over time; simulation.
- Fig. 13, p. 33 (PDF 37): Case 3 layer 2/3 activity under W+ and T+ reductions; simulation.

## Simulations

1. Development, orientation bias and cluster index (p. 17): simulated against Ruthazer and Stryker (1996). The paper gives no fit statement for this pair. Inputs are the developmental training described in segment 1.
2. Projection field after learning (p. 18): Fitzpatrick (1996) comparison. Reported: field elongated along the cell's orientation, with projection field much larger than the receptive field (dashed circle).
3. Cortical PSF (p. 21, PDF 25): matches the Grinvald exponential through four hypercolumns; the curves separate only at the plot edge beyond four.
4. Illusory contours, square and rectangle (p. 22, Fig. 7): Case 2 groups across the gap, Case 3 does not.
5. Spatial impenetrability (p. 24, Fig. 8): horizontal squares suppress vertical grouping.
6. Support ratio, top (p. 25, Fig. 9): linear rise, with ICC mapping; the model cannot form contours below support ratio 0.5.
7. Support ratio, bottom (p. 26, Fig. 9): inverted U, shifted right of the data.
8. Gabor detection threshold (p. 29, Fig. 10): threshold lowest at 5 px separation, baseline at 9 px.
9. Temporal dynamics (pp. 30, 32, Figs. 11 and 12): Case 1 rises and settles higher with input; Case 2 forms an illusory contour; Case 3 stays subthreshold.
10. Kernel reduction (p. 33, Fig. 13): W+ reduced 50% keeps the bipole rule, 60% breaks it; T+ reduced 30% keeps it, 50% partly, 60% loses it.

## Claims, predictions, limits

- Stated by the authors: the same balance that stabilizes development defines adult grouping and learning (p. 34, p. 35).
- Predicted: the bipole rule fails if either source of inhibition is lost (p. 31).
- Predicted: layer 6 to 4 modulates layer 4 and cannot fully activate it; direct bottom-up input is needed to fire layer 4 (p. 36).
- Predicted: the 6-to-4 modulatory circuit primes layer 4 for attention without firing it (p. 36).
- Limits stated by the authors: the model is V1 only, monocular for PSF, lacks cortical magnification, and cannot form contours below support ratio 0.5 (p. 25). Horizontal projections are capped at four hypercolumns (p. 21). Bars are wider relative to gaps than in the data (p. 27). Grouping is treated as amodal, not a brightness signal (p. 23).
- Claim without a figure in these pages: the stability of development needs approximate balance between excitation and inhibition within layer 2/3 and between layers 6 and 4 (p. 36).

## Relations

- Builds on: Grossberg and Mingolla (1985) for spatial impenetrability and the interblob stream (p. 23); Grossberg, Mingolla and Ross (1997) (pp. 34, 36); Grossberg and Raizada (2000) for attention along a curve (pp. 34 to 35); Raizada and Grossberg (1999) (p. 34).
- Compared with and contrasted with: Stemmler et al. (1995), Li (1998), Somers et al. (1998), Yen and Finkel (1998) (p. 36), which the authors say do not form illusory contours.
- Data sources: Fitzpatrick (1996); Das and Gilbert (1995); Grinvald et al. (1994); Shipley and Kellman (1993); Lesher and Mingolla (1993); Polat and Sagi (1993); Ruthazer and Stryker (1996).
- Layer 6 to 4 attention: Roelfsema et al. (1998); Bullier et al. (1996); Sandell and Schiller (1982) (p. 35).

## Forward and backward references

- Eq. 21 (W+, layer 6 to 4 inhibitory kernel) and eq. 26 (T+, layer 2/3 disynaptic inhibitory kernel) are defined in the appendix. full_text places eq. 26 near the T+ definition, and eq. 21 is cited for W+ in the Fig. 13 text. Both are outside this segment.
- Eqs. 29 and 33 (excitatory axonal and synaptic learning), eq. 35 (outstar learning of T+, with τ), and eq. 38 (outstar learning of W+, with C3) are defined in the appendix. Their parameters are the stability parameters named on p. 34.
- F(z, Γ) (eq. 23) is the thresholded output signal used in eq. 2 and in the learning equations. Γ is defined in eq. 23 and its value on p. 31 is 0.1.
- Eqs. 3 to 28 (cell activation equations) are defined in segment 1; eq. 1 and 2 here use z_ij, the layer 2/3 activity.
- Later parts depend on this section for the claims on folded feedback and the 6-to-4 modulatory role, which the discussion on pp. 34 to 36 builds on.

## Page log

- page_view: p. 21 (printed 17) — uncaptioned data and simulation pair: Ruthazer and Stryker cluster index; model orientation bias.
- page_view: p. 22 (printed 18) — Fig. 5: Fitzpatrick projection field (data) and model projection field (simulation).
- page_view: p. 23 (printed 19) — text: projection field vs. receptive field; cortical PSF; Grinvald fit; hypercolumn metric.
- page_view: p. 24 (printed 20) — text: PSF match to four hypercolumns; psychophysical intro; illusory contour formation, Case 1 to 3.
- page_view: p. 25 (printed 21) — Fig. 6: Grinvald PSF against model PSF.
- page_view: p. 26 (printed 22) — Fig. 7: input (a), layer 4 (b), layer 2/3 (c).
- page_view: p. 27 (printed 23) — text: spatial impenetrability; evidence (Kapadia; von der Heydt); support ratio start.
- page_view: p. 28 (printed 24) — Fig. 8: aligned bars with and without squares; layer 2/3 activity.
- page_view: p. 29 (printed 25) — Fig. 9 caption and text on support ratio, Lesher and Mingolla description.
- page_view: p. 30 (printed 26) — Fig. 9 plots: Shipley and Kellman (top); Lesher and Mingolla with model (bottom).
- page_view: p. 31 (printed 27) — text, eqs. (1) and (2), ICC mapping; inverted U explanation.
- page_view: p. 32 (printed 28) — text: ϱ = 0.85; detection threshold; temporal dynamics intro.
- page_view: p. 33 (printed 29) — Fig. 10: Polat and Sagi detection threshold; Gabor input.
- page_view: p. 34 (printed 30) — Fig. 11: Case 1 layer 4 and layer 2/3 activity at three input levels.
- page_view: p. 35 (printed 31) — text: Case 1 and 2 results; destabilization of grouping.
- page_view: p. 36 (printed 32) — Fig. 12: Case 2 and Case 3 layer 2/3 activity.
- page_view: p. 37 (printed 33) — Fig. 13: W+ and T+ kernel reduction, Case 3 layer 2/3 activity.
- page_view: p. 38 (printed 34) — text: destabilization of development; C3 and tau; DISCUSSION start.
- page_view: p. 39 (printed 35) — text: folded feedback; 6-to-4 pathway; attention.
- page_view: p. 40 (printed 36) — text: layer 6 to 4 predictions; comparison with other models. Ends mid-sentence.

## Segment check

Counted on the segment's pages (PDF 21 to 40): two displayed equations, (1) and (2), both on PDF 31 (printed 27). Both were read from the page image and match the table rows. The text cites eqs. 21, 26, 29, 33, 35 and 38 but does not display them on these pages, so no rows were added for them. Printed figures: the uncaptioned pair on printed 17, and Figs. 5 to 13. The note covers all of them. No parameter tables are printed. Parameter values were taken from text and captions. No figure or heading was missing.

Image-checked: eqs. (1) and (2) (every term, the rectification and the gap-cell denominator); Fig. 5 simulation (circles along the orientation axis, dashed receptive field); Fig. 6 caption (iso-orientation spacing 450 µm); Fig. 8 caption (6-pixel gap, five 2-pixel squares); Fig. 13 top and bottom captions and both legends (W 1.0, 0.5, 0.4; T 1.0, 0.7, 0.5, 0.4). Text-layer checks against the printed page: ϱ = 0.85, Γ = 0.1, Fig. 9 square side 384 px and pacman radius and gap 128 px, the 0.05 baseline, the printed 27 location of the bar-width limitation.

Corrected: "Bars are wider relative to gaps than in the data (p. 26)" to "(p. 27)". The sentence is on PDF 31, printed 27.

Page log: complete, one line for each page from PDF 21 to 40. No page needed adding.

No value in the note was found wrong beyond the page reference above.

Merge repair corrections (page 25 and page 30 images): the PSF curves coincide through plus or minus four hypercolumns, so the three-hypercolumn reading above was wrong. Fig. 9 bottom shows four model points, so the list "1, 2, 4, 8, 16 inducers" was wrong and is replaced by 1, 2, 3, 4 bars per side.
