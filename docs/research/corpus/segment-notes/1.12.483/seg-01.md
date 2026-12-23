# Grossberg and Mingolla (1987), segment 1 of 3: PDF pages 1 to 17 (journal pp. 116 to 132)

tumbler: 1.12.483. Source: page images at 130 dpi. The PDF text layer for these pages is empty, so every statement here is read from the page image.

## Scope

PDF pages 1 to 17, journal pages 116 to 132. No bibliography on these pages.

Section headings as printed:
- 1. The problem of modeling surface perception (p. 116)
- 2. The explanatory requirements of a theory of surface perception (p. 118)
- 3. Computational models for recovering shape-from-shading (p. 118)
- 4. Perceptual data on perception of solid shape in shaded images (p. 120)
- 5. Boundary contours and feature contours (p. 121)
- 6. Hierarchical resolution of uncertainty: oriented contrast detectors (p. 123)
- 7. The OC filter and the short-range competitive stages (p. 125)
- 8. Long-range cooperation: boundary completion (p. 126)
- 9. Boundary choices by a cooperative-competitive feedback network: the CC loop (p. 128)
- 10. From analog contrasts to digital structures (p. 130)
- 11. Textural segmentation and preattentive grouping (p. 131)

The paper is a model paper. Sections 1 to 4 set out what a theory of surface perception has to explain, and review the shape-from-shading models and the psychophysics that a theory must meet. Sections 5 to 11 summarise the existing boundary contour (BC) and feature contour (FC) machinery, which the authors had already used for boundary detection, completion and texture segmentation, and link it to the surface problem. The text says the simulations of boundary webs appear in Sections 13, 21 and 22 (p. 118), so they fall outside this segment.

## Content by section

Section 1 (pp. 116 to 117). Argues that surface perception is the most important visual competence and that the textbook literature covers it thinly. Most computational models of surface perception fail to explain basic problems and lack biological plausibility and real-time implementability. The authors name the notion of a boundary web: the same mechanisms that detect luminance or texture boundaries also synthesise form-sensitive compartments from smooth scenic gradients. They cite Gibson's work on gradients (ref. 22) and on nine surface properties (refs. 24, 69). They list phenomena the BC/FC theory has already been used for (boundary completion, textural segmentation, motion-induced segmentation, stereopsis, hypercuity, monocular and binocular brightness, binocular rivalry, McCullough effect, border distinctness, lateral inhibition within spatial frequency channels, control of object superiority effect by emergent features, metacontrast, transparency, stereoscopic capture, illusory features) and cortical predictions for V1, V2 and V4 (refs. 15, 16, 34 to 37). They list five "revolutionary" conclusions, stated without caveats: all boundaries are invisible, all line ends are illusory, boundaries form discontinuously, orientationally fuzzy computations underlie orientationally sharp segmentations, and positionally fuzzy computations underlie positionally sharp percepts of 3D space (pp. 117 to 118).

Section 2 (p. 118). Argues that shape-from-shading is too narrow a frame. Most computational models recover shape from information about shading, illumination and reflectance, which hides the fact that the visual system determines those variables area by area at the same time as shape (refs. 1, 4, 12, 20, 25 to 27, 47). The requirement stated is that a theory must explain high-fidelity perception of invariant shape despite large changes in surface appearance, without assuming illumination and without treating it as noise.

Section 3 (pp. 118 to 120). Reviews shape-from-shading models, which "do not meet these requirements" (refs. 39 to 41, 43, 65, 81). Fig. 1 gives the geometry (L, V, N). Models invert image formation and reduce unknowns by assuming illuminant direction, illuminant-free edges, a known reflectance type or Lambertian surfaces (p. 119). The text then turns to the global analyses of Koenderink and van Doorn (refs. 51 to 53), which work on luminance extrema, inflection points and isophote topology rather than on gradient measurements (p. 120). The authors argue that shape and appearance are processed through interactions, and that independent modules for shape and appearance are "fundamentally flawed" (ref. 57). Monocular gradients (Gibson, ref. 22) and binocular stereograms (Kaufman, ref. 48; Julesz, ref. 44) are cited as cases in which local regions are ambiguous alone and become unambiguous in a surface context.

Section 4 (pp. 120 to 121). Two issues are set out: whether shape analysis depends on prior knowledge or an independent judgement of illuminant direction, and whether knowledge of reflectance must precede shape recovery. The rotation-by-180-degrees demonstration of concave/convex reversal (ref. 14) is discussed and the authors argue its significance is overstated: Gaussian curvature and the extrema of perceived depth survive the rotation. Misjudged illuminant elevation of 20 degrees is raised as a case the reversal does not cover, and fluctuating lamp configurations are raised too. Mingolla and Todd (ref. 64) found weak or no correlation between illuminant-direction errors and orientation errors for shaded ellipsoids, with elevation varying by 30 degrees. Todd and Mingolla (ref. 78) found that highlights enhance curvature perception on cylinders; Mingolla and Todd (ref. 64) found no highlight effect on ellipsoid orientation judgements. Beck and Prazdny (ref. 9) are cited for glossiness from local stimulation. Mingolla and Todd's ellipsoid fits (ref. 64) show that subjects' recovered axes align with the display screen and line of sight more than the shaded model's axes do.

Section 5 (pp. 121 to 123). Sets out the two-system distinction. Observers cannot tell parts of the percept that come from retinal stimulation from parts that are occluded by retinal veins or the blind spot, so a perceptual synthesis must match boundaries across obstructions and fill in featural quality (p. 122). Three data sets support two processes: Land's colour and brightness experiments (ref. 56), stabilized-image experiments (refs. 54, 82), and reverse-contrast illusory figures (refs. 36, 66, 71). The BC system is sensitive to the amount and orientation of contrast but not its direction, and boundary completion acts inward from pairs of BC generators. The FC system is sensitive to amount and direction, and filling-in acts outward from individual FC generators as a spatial diffusion whose bandwidth is set by BC signals.

Section 6 (pp. 123 to 125). Argues that BC processing groups contrasts from the first stage, so that the oriented masks respond to any amount of oriented contrast, including textures and smooth gradients (Fig. 4, p. 124). The oriented receptive fields must be elongated, which creates positional uncertainty at line ends and corners. The statement of this trade-off is the "uncertainty principle": orientational certainty implies positional uncertainty at line ends and corners (p. 125). Fig. 5a shows the breakdown at a line end, and Fig. 5b shows the end-cutting process that repairs it.

Section 7 (pp. 125 to 126). Specifies the OC filter as two successive stages of oriented contrast-sensitive cells (ref. 37; refs. 35, 75 for the luminance and chromatic contrasts it detects). The first stage pools opposite directions of contrast; the second keeps amount but not direction. The first short-range competition is on-centre off-surround among like-oriented cells; the second is push-pull competition between perpendicular orientations at the same location. These competitions create end cuts: strong vertical activations along a line inhibit weak vertical activations near its end, which disinhibits horizontal activations there. Fig. 6 gives the wiring (three boxes, cells with elongated receptive fields, "+" and "-" connections).

Section 8 (pp. 126 to 128). The outputs of the competition feed a long-range cooperative process, boundary completion. Aligned like-oriented cells cooperate to begin an intervening boundary. The process can span the blind spot and faded retinal veins and completes the sides of the Kanizsa square (Fig. 2). Fig. 7 shows the two uncertainties: boundaries perpendicular to line ends (7a) and boundaries that are not perpendicular, within an orientational band (7b). The authors argue that bands aid grouping of spatially separated fragments but that a fuzzy band of completed boundaries would impair acuity. They pose the question the next section answers: how the nervous system picks a single global boundary from the band.

Section 9 (pp. 128 to 130). Introduces the CC loop: pairs of aligned like-oriented cells (Fig. 8a, pathways 1 to 4) feed bipole cells, which are statistical "and" gates that fire feedback only when both branches are active. Fig. 8b is the BC circuit: oriented masks, an on-centre off-surround stage, on-cells and off-cells in a dipole field, and CC-loop cooperative receptive fields. The feedback selects the favoured orientation and gives contrast enhancement. The bipole receptive fields have colinear branches (Fig. 9a); the authors note non-colinear bipoles (Fig. 9b) that respond to corners, and say that role is not analysed. The competitive laws are said also to give binocular disparity boundaries, suppress binocular double images and produce hyperacuity (ref. 35).

Section 10 (pp. 130 to 131). The CC loop is an on-line statistical decision machine that responds to groupings with enough "statistical inertia" to reach a stable non-zero equilibrium. Boundary structure is stored in short-term memory by feedback until reset. The BC output feeds the FC system's filling-in: Fig. 10 shows a syncytium in which feature contour signals spread across compartment boundaries except where boundary contour signals block the spread. The text says all of this happens inside the single BCS box of Fig. 3, and that boundary webs are described in Section 13.

Section 11 (p. 131 to 132). Grossberg and Mingolla (ref. 37) use BC and FC properties, especially the CC loop, to explain Beck's emergent-feature data on textural segmentation (refs. 2, 3, 5, 7, 8, 11). Fig. 11 shows the Beck, Prazdny and Rosenfeld displays (ref. 11; reprinted with permission). Overall contrast is equated between the top and bottom halves, so simple contrast filtering cannot explain the segmentation. The text on p. 132 introduces Figure 12, which appears in the next segment; it describes a simulation of nine vertical clusters ("Lines") and the equilibrium activities of the second competitive stage. Fig. 12 is not on these pages.

## Architecture and mechanisms

- Boundary contour (BC) system: oriented masks (p. 124, Fig. 4 and 5); OC filter with two successive stages of oriented contrast-sensitive cells (p. 125, Fig. 6); first short-range competition, on-centre off-surround among like-oriented cells at nearby positions (p. 125); second short-range competition, push-pull between perpendicular orientations at one position (p. 125); end cutting, the disinhibition by which strong edge activations clear the line end of a horizontal activation (p. 125, Fig. 5b).
- Long-range cooperation, boundary completion, from pairs of aligned like-oriented cells (p. 126, Fig. 7 and 8a).
- CC loop: cooperative cells that are bipoles, with colinear receptive field branches; a bipole fires only when both branches are active (p. 128 to 130, Fig. 8b, 9a). Feedback runs back to the second competitive stage. Non-colinear bipoles that could respond to corners are described but not analysed (p. 130, Fig. 9b).
- Feature contour (FC) system: filling-in in a syncytium of compartments with diffusion across compartment boundaries, blocked by boundary contour signals (p. 131, Fig. 10).
- Macrocircuit (Fig. 3, p. 123): monocular preprocessed signals (MP) feed the boundary contour system (BCS) and the feature contour system (FCS). BCS outputs go to FCS and to the object recognition system (ORS), which sends learned template signals back to BCS. FCS filling-in is activated by MP signals.
- Working memory: the feedback stores a boundary structure until a new perceptual cycle resets it (p. 131).

## Equations

No numbered or displayed equation appears on PDF pages 1 to 17. The equation table for this segment has no rows. The appendix equations (A1 to A25) are not on these pages.

## Parameters

| Symbol or name | Value | Units | Page | Where used |
|---|---|---|---|---|
| Oriented mask extent | 16 x 8 | lattice units (one unit = distance between adjacent lattice positions) | 124 | Caption of Fig. 5, the mask size in the end-cutting network |
| Illuminant elevation variation in Mingolla and Todd (ref. 64) | 30 | degrees | 121 | Cited experiment, not a model constant |
| Illuminant elevation misjudgement used as an example | 20 | degrees | 121 | Illustrative argument, not a model constant |

No other constants with values appear on these pages. The equation-free sections give no time steps, weights or thresholds.

## Figures and tables

- Fig. 1 (p. 119): schematic of the viewing geometry (light source, reflecting surface, unit vectors L, V, N, observer, picture element, display screen). Schematic, adapted from Todd and Mingolla (ref. 78).
- Fig. 2 (p. 122): Kanizsa illusory square from two black and two white inducers on grey. Input image, reprinted from Grossberg and Mingolla (ref. 36).
- Fig. 3 (p. 123): macrocircuit MP, BCS, FCS, ORS. Schematic.
- Fig. 4 (p. 124): oriented masks respond to luminance steps (a), textural differences (b) and smooth gradients (c). Schematic illustration.
- Fig. 5 (p. 124): (a) orientation field of input mask responses to a vertical line end; (b) responses of a network with two short-range competition stages, showing end cuts. Simulation. Inputs: the shaded line-end image and the 16 x 8 masks; reported: activation lengths and orientations at each position.
- Fig. 6 (p. 126): early BC stages, schematic of oriented, amount and direction-of-contrast cells, competition and cooperation. Schematic.
- Fig. 7 (p. 127): (a) illusory square from perpendicular line ends; (b) illusory square from non-perpendicular line ends. Input displays.
- Fig. 8 (p. 128): (a) cooperative feedback pathways 1 to 4; (b) BC circuit diagram. Schematic.
- Fig. 9 (p. 130): bipole receptive fields with colinear branches (a) and non-colinear branches (b). Schematic.
- Fig. 10 (p. 131): filling-in syncytium with boundary and feature contour signals. Schematic.
- Fig. 11 (p. 132): Beck, Prazdny and Rosenfeld textural displays (a, b, c). Reprinted data stimuli, not network output.

Simulations are Fig. 5b (and its input field, Fig. 5a). Fig. 12 and the other simulations are in later segments.

## Simulations

Fig. 5 (p. 124). Protocol: a vertical line end is presented as the input image of the shaded area. Each position has a mask of 16 x 8 units responding to oriented contrast, and the activations are shown as lines whose lengths and orientations encode activation and orientation (Fig. 5a). Fig. 5b shows the responses of a network with two stages of short-range competition. Reported result: horizontal activations appear at line-end locations that receive small, orientationally ambiguous input activations (end cutting). The caption gives only the mask size (16 x 8 units, with a unit length of one lattice spacing); no other numerical values or parameter changes are given. The authors state the result as a qualitative pattern.

## Claims, predictions, limits

Stated by the authors in these pages:
- A theory of surface perception must explain the invariant perception of shape against changes in illumination and appearance without assuming illumination (p. 118).
- Shape-from-shading models fail the stated requirements (p. 118). Mingolla and Todd's ellipsoid data show weak illuminant-error correlations (p. 121).
- Shape and appearance are not processed by independent modules (p. 120).
- Boundary completion and featural filling-in are mechanistically different processes (p. 122).
- Orientational certainty implies positional uncertainty at line ends and corners; two short-range stages repair this through end cutting (p. 125).
- The CC loop chooses a sharp boundary from a band of possible boundaries, and the feedback gives contrast enhancement (p. 129).
- Prediction-type claims: the authors say the theory has "successfully predicted" several perceptual and neural phenomena (p. 117), which they do not detail here.
- Limit stated: bipoles with non-colinear branches are not analysed (p. 130).

## Relations

Builds on: Cohen and Grossberg (refs. 15, 16), Grossberg (refs. 34, 35), Grossberg and Mingolla (refs. 36, 37, 38). Competitive stages: refs. 35, 75, 37. Textural segmentation: Beck (refs. 2, 3, 5, 7, 8), Beck, Prazdny and Rosenfeld (ref. 11), Beck and Prazdny (ref. 9).

Contrasts with: computational shape-from-shading models (refs. 39 to 41, 43, 65, 81); Koenderink and van Doorn's global isophote analysis (refs. 51 to 53); independent-module accounts of shape and appearance (ref. 57).

Empirical sources the text cites: Gibson (refs. 22, 24, 69); Land (ref. 56); Krauskopf (ref. 54) and Yarbus (ref. 82) on stabilized images; Kaufman (ref. 48) and Julesz (ref. 44) on stereograms; Mingolla and Todd (ref. 64); Todd and Mingolla (ref. 78); Ref. 14 (the 180-degree rotation reversal of concavity and convexity) is described in Section 4 (p. 120), and its significance is disputed there; refs. 66, 71 (reverse-contrast figures) are cited without detail.

## Forward and backward references

Forward (to later parts of this document, as the text prints them):
- Boundary web simulations in Sections 13, 21 and 22 (p. 118).
- Boundary webs and their formation described in Section 13 (p. 131).
- Figure 12 (p. 132) is in the next segment, along with the simulation it shows.
- The shaded-ellipsoid and textured-ellipsoid network outputs (Figs. 14 to 18, 21 to 29, 34 to 36) are not on these pages.

Backward (symbols or equations used here and defined elsewhere): the appendix (A1 to A25) is not on these pages. Symbols L, V, N (Fig. 1) are defined in the Fig. 1 caption on p. 119. The BC and FC definitions are introduced here (p. 121) and are used in every later section.

Dependency: the boundary web is introduced in Section 1 (p. 117), and its formation is deferred to Section 13 (p. 131). The 2 1/2-D sketch is not mentioned on these pages.

## Page log

page_view: p. 116 (PDF 1): title, abstract, Section 1 heading, first paragraph, funding footnotes.
page_view: p. 117 (PDF 2): Section 1 continued: Gibson, the nine surface properties, list of phenomena, revolutionary conclusions.
page_view: p. 118 (PDF 3): paper outline; Section 2 (explanatory requirements); Section 3 heading.
page_view: p. 119 (PDF 4): Fig. 1 geometry; Section 3 continued (what makes shape-from-shading a problem; typical moves).
page_view: p. 120 (PDF 5): Koenderink and van Doorn; Section 4 heading and opening.
page_view: p. 121 (PDF 6): Section 4 continued (frontoparallel reversal, illuminant elevation, highlights); Section 5 heading.
page_view: p. 122 (PDF 7): Section 5 continued: two-system argument, Fig. 2 Kanizsa square, BC/FC contrasts.
page_view: p. 123 (PDF 8): Fig. 3 macrocircuit; Section 6 heading and opening.
page_view: p. 124 (PDF 9): Fig. 4 (oriented masks); Fig. 5 (orientation field and network response).
page_view: p. 125 (PDF 10): Section 6 end; Section 7 (OC filter, competitive stages, end cutting).
page_view: p. 126 (PDF 11): Fig. 6 (early BC stages); Section 8 opening.
page_view: p. 127 (PDF 12): Fig. 7 (illusory squares); Section 8 continued (bands, uncertainty).
page_view: p. 128 (PDF 13): Section 9 heading; Fig. 8 (cooperative feedback and BC circuit).
page_view: p. 129 (PDF 14): Section 9 continued (bipole cells, CC loop, contrast enhancement).
page_view: p. 130 (PDF 15): Fig. 9 (bipole receptive fields); Section 9 end; Section 10 opening.
page_view: p. 131 (PDF 16): Fig. 10 (filling-in syncytium); Section 10 continued; Section 11 heading.
page_view: p. 132 (PDF 17): Fig. 11 (textural displays); Section 11 continued; Figure 12 mention (figure in the next segment).

Bibliography: none on pages 1 to 17. Pages are body text, figures and the abstract.

## Segment check

Counted: 0 numbered or displayed equations on PDF pages 1 to 17 (all 17 page images viewed; none has an equation). 0 parameter tables. 11 figures (Figs. 1 to 11; Fig. 12 starts on p. 132 as text only and is in the next segment). 11 numbered section headings, all found on the pages listed above. 17 page-log lines, one for each of PDF pages 1 to 17; none was missing.

Added: nothing. No equation rows exist for this segment, and no table, figure or heading was missing.

Checked against the page images: Fig. 1 labels and caption (p. 119); Fig. 2 caption (p. 122); Fig. 3 caption (p. 123); Fig. 4 panels a to c (p. 124); Fig. 5 caption, 16 x 8 mask and unit length (p. 124); Fig. 6 caption (p. 126); Fig. 7 a and b (p. 127); Fig. 8 caption (p. 128); Fig. 9 a and b (p. 130); Fig. 10 caption (p. 131); Fig. 11 caption and attribution (p. 132); the parameter values 16 x 8, 30 degrees and 20 degrees; the five revolutionary conclusions (pp. 117 to 118); "statistical inertia" (p. 130); the nine vertical clusters of Fig. 12 in the text (p. 132).

Corrected (old to new):
- Section 1 list of phenomena: "binocular brightness and rivalry, ... illusory features" became the full list as printed on p. 117, adding monocular brightness, lateral inhibition within spatial frequency channels, control of object superiority effect by emergent features, metacontrast and stereoscopic capture.
- Section 7 citation: "(refs. 35, 75, 37)" became "(ref. 37; refs. 35, 75 for the luminance and chromatic contrasts it detects)". Page 125 cites [37] for the OC filter and [35, 75] for the contrast types.
- Empirical sources: removed "Todd and Akerstrom and Glass (figure permissions, not on these pages)". Those names do not occur on PDF pages 1 to 17; the only figure credit here is Todd and Mingolla (ref. 78) for Fig. 1.
- Dependency line: removed the claim that the 2 1/2-D sketch argument rests on the BC/FC account given here. The 2 1/2-D sketch is discussed in Section 18, outside this segment, and is not mentioned on these pages.
