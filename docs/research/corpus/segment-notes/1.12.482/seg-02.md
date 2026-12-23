# Grossberg and Pessoa (1996), segment 2 of 3: PDF pages 18 to 34 (tumbler 1.12.482)

## Scope

PDF pages 18 to 34 (printed folios 16 to 32). The headings on these pages, as printed, with PDF pages:

- No heading on PDF 18 (printed 16), which continues Section 2 on FCS to BCS feedback.
- 3 Chromatic Texture Segregation: Qualitative Account (printed 17, PDF 19).
- 4 Chromatic Texture Segregation: Computer Simulations (printed 28, PDF 30), with the run-in subheadings Stimulus Distribution and Center-Surround Units (PDF 30), Simple Cells: Oriented Direction-of-Contrast Sensitive Units and Complex Cells: Oriented Polarity Pooling Units (PDF 31), and Cooperative-Competitive Loop, Monocular Filling-in Domains and Behavioral Linking Hypothesis (PDF 32).
- 5 Conclusion (printed 32, PDF 34). The heading and the first paragraph fall on PDF 34; the paragraph continues past the segment.

This part gives the qualitative FACADE account of chromatic element-arrangement segregation (Section 3), then a simulated subset of the model and its results (Section 4, Table 1, Figures 16 and 17). Section 3 takes Beck (1994)'s effects one at a time: black and white backgrounds, vertical and horizontal interspaces, and binocular depth for horizontal lines and for squares. Each effect is shown with a schematic of boundary signals before and after surface feedback (Figures 9 to 14). Section 4 states the three opponent fields and the simplified stages, and the behavioral linking hypothesis that turns the top-bottom difference in complex-cell activity into a segregation score. The conclusion argues that surface representation has to be part of texture segregation models.

## Content by section

PDF 18 (printed 16). Filter outputs at FIDO positions that correspond to connected BCS boundaries travel along two pathways. Pathways 7 (Figure 5; Figure 6B) send FCS to BCS feedback that strengthens boundaries at the same depth as a filled-in region. Inhibitory feedback to more distant depths (Figure 6C) prunes extra boundaries produced by the size-disparity correlation, so that occluded objects' boundaries can complete behind occluders. BCS to FCS feedback then restructures filling-in, which the text calls boundary-surface consistency. Pathways 9 (Figures 5 and 8) carry FCS to FCS signals that prune redundant signals from pathways 8, the one-to-many mapping used for binocular matching. Pathways 10 (Figure 5) add near boundaries to far boundaries within binocular FIDOs (Figure 4B), but not monocular FIDOs (Figure 4A), so an occluder's boundary blocks diffusion into its occluded object.

PDF 19 to 20 (printed 17 to 18), Section 3, black background. Perceived segregation covaries with the difference in BCS activity between top and bottom. Stimuli are equiluminant red and blue squares on achromatic backgrounds and interspaces. Red and blue vertical simple cells are more active in the top half, where the squares are contiguous in columns, and oblique cells dominate the bottom half (Figure 9, Boundary 1). Filled-in squares trap activity inside connected boundaries. FCS to BCS feedback is larger in the top half, where the squares are contiguous (Figure 9, Boundary 2). The black FIDO's activity is omitted for simplicity, because the OFF-contrast is small. The text says the color-selective simple cells and the color-sensitive feedback cells are predicted to strengthen top-half vertical groupings.

PDF 21 to 22 (printed 19 to 20), Section 3, white background (Figure 10). The high-luminance background drives achromatic vertical and horizontal simple cells equally in both halves. Their pooled output overwhelms the modest chromatic advantage of the top half. FCS to BCS feedback from the achromatic FIDO is strong, and it confirms the horizontal and vertical lattice. Segregation is weak.

PDF 22 to 25 (printed 20 to 23), Section 3, vertical and horizontal interspaces (Figures 11 and 12). Beck (1994) found horizontal interspaces interfere more. In the model, achromatic (black-white) filter outputs are dominated by the interspaces in both halves. The chromatic vertical simple cells favor the top. Achromatic horizontal grouping competes with chromatic vertical grouping in two ways: at the orientationally competing hypercomplex cells, and by direct inhibition of the vertical bipole receptive fields (spatial impenetrability). With vertical interspaces the feedback signals are compatible with the other cooperative-competitive loop inputs, so the top gains an advantage. With horizontal interspaces they are nullified. The text does not give a figure for this difference, and Figures 11 and 12 are schematic.

PDF 23 to 27 (printed 21 to 25), Section 3, binocular depth (Figures 13 and 14). Horizontal white lines seen in front of the squares (Figure 13). The lines are fused at a larger disparity D1 and the squares at a smaller disparity D2. Near-to-far boundary pruning from D1 inhibits the horizontal D2 boundaries, so the vertical square edges can group and complete behind the lines. The text credits the observed strong segregation to Pessoa and Beck (unpublished results). The same mechanisms are said to explain the Da Vinci stereopsis, 3-D neon color spreading, Weisstein and Bregman-Kanizsa effects, which Grossberg (1994) treated. The horizontal-interspace case may give better or worse segregation depending on whether pop-out is favored. Pop-out is favored when the squares are taller than the interspaces, through the support ratio of the vertical bipoles (Shipley and Kellman, 1992; Grossberg et al., 1997; Lesher and Mingolla, 1993), or through attention to the interspaces. When the squares are in front of a white background (Figure 14), D2 cells respond to the high-luminance vertical contours of the background, and near-zero disparity horizontal boundaries close a frame around it. The text says this micro-textured background comes from Pessoa et al. (1995). Segregation stays weak (Pessoa et al., 1996). The text notes that D1 vertical groupings are modest because the squares are low in luminance. Near-to-far inhibition from the D1 FIDOs also removes background verticals when the background is black, which explains the strong segregation there (PDF 29, Pessoa et al., 1996).

PDF 27 to 30 (printed 25 to 28), Section 3, vertical versus horizontal segments (Figure 2A and 2B, bottom rows, as cited in the text). Patterns with vertical white segments are said to segregate better than patterns with horizontal segments. The text gives the reasoning and cites no simulation. For small vertical segments added to horizontal white interspaces, the text says segregation becomes weaker. Its explanation: horizontal boundaries cannot group across the segments, so the white regions' own boundaries pop out, and they prune the vertical boundaries of the red and blue squares on larger-depth copies. The support is "informal observations" (PDF 30). The segment ends the qualitative account on PDF 30.

PDF 30 to 32 (printed 28 to 30), Section 4. The simulated subset uses three fields of ON-cells on a two-dimensional grid: Red-Green, Blue-Yellow and Black-White. Only ON-cells are used (the text cites Grossberg and Wyse, 1991, and Grossberg et al., 1994, for OFF-cells). The subset is said to come from the full implementation in Grossberg and McLoughlin (1997), which simulated disparity and 3-D grouping in more detail, for achromatic patterns only. The disparity and grouping equations are "simplified accordingly". Figure 15 (PDF 31) is the stage diagram. Only red and blue square patterns are simulated. The double-opponent cell is approximated by a single-channel ON-cell (R+/R- and similar), so there is no explicit double-opponent computation.

Simple cells (PDF 31) are oriented, with six per orientation: L/D, D/L, R+/R-, R-/R+, B+/B-, B-/B+. Four orientations are used (vertical, horizontal and two obliques).

Complex cells (PDF 31 to 32) sum the half-wave rectified outputs of the six simple-cell types within an orientation at each position. The text also says they are sensitive to the sum of the full-wave rectified outputs from the three color channels. Complex cells are binocular. Hypercomplex competition across position and orientation is omitted, and the text says orientational competition at the bipole cells is sufficient for the targeted data. Two sources of top-down input act on the complex cells: the cooperative-competitive loop (B) and surface feedback (F). Disparity fields D1 and D2 with D1 > D2 are used. D2 cells are also inhibited by D1 boundary pruning from the FCS.

Cooperative-competitive loop (PDF 32). Each bipole cell has two oriented lobes, and both must be active for it to fire, so boundaries do not extend past line ends without a second aligned line. The loop is driven by the feedforward complex-cell activity. The equations are in the appendix, outside this segment (the appendix numbers its equations, e.g. (12) and (17) in the full text).

Monocular FIDOs (PDF 32). Inputs are illuminant-discounted brightness and color from the center-surround units, and depth-specific boundaries from the BCS that regulate diffusion. The FIDO outputs are contrast-sensitive and feed back to the BCS: excitatory at the same disparity, inhibitory at smaller disparities. The filling-in dynamics are not given on these pages.

Behavioral linking hypothesis (PDF 32). Perceived segregation is assumed to correspond to the difference in complex-cell activity between top and bottom regions. The text says the Table 1 ratings have an ordering that "qualitatively matches" human reports. No quantitative comparison is given here.

PDF 33 (printed 31), Figure 16 and luminance dependence. Figure 16 shows feedforward-only complex-cell activity for the black background, vertical and horizontal, top and bottom. The caption says vertical responses are stronger on top. The top vertical panel is brighter than the bottom vertical panel, which is the difference the caption describes. The text states Beck's result that segregation falls with interspace luminance, that the fall is steeper when the whole interspace or the horizontal interspaces are brightened than when the vertical interspaces are brightened, and that Figure 19B reproduces the trends (Figure 19 is on PDF 36, outside this segment).

PDF 34 (printed 32), Table 1 and Figure 17. Table 1 gives the segregation score M for seven stimuli (see Tables below). The first four rows involve no depth, so D1 and D2 give the same value. The last three involve depth. Figure 17 shows the feedforward complex-cell responses summed over orientations for the white background, top and bottom, drawn similar. The text says the appendix describes how the Table 1 ratings were computed from Figures 16 to 19.

Conclusion (PDF 34). It argues that early filtering alone does not determine rapid texture segregation, and that boundary segmentation and surface representation beyond the filtering stage matter. It cites He and Nakayama (1994), whose manipulation of amodal completion changed texture segregation without changing early filtering. The segment ends partway through the paragraph.

## Architecture and mechanisms

Monocular preprocessing: shunting on-center off-surround units (LGN-like), ON-cells only (PDF 31). Simple cells: oriented, direction-of-contrast selective, one per polarity of each opponent field and orientation, six per orientation (PDF 31). Complex cells: polarity- and color-pooling, binocular, two top-down inputs from the cooperative-competitive loop and surface feedback (PDF 31 to 32). Two disparity fields D1 > D2 with D1 boundary pruning inhibiting D2 (PDF 32). Cooperative-competitive loop with bipole cells as AND gates of two oriented lobes, and spatial impenetrability via orientational competition (PDF 32; the competition at hypercomplex cells is omitted, PDF 31). Monocular FIDOs with depth-specific boundary regulation and contrast-sensitive outputs (PDF 32). Near-to-far boundary pruning, boundary enrichment (binocular FIDOs only), and FCS to FCS surface pruning (pathways 9, PDF 18). Pop-out with support ratio and attention to interspaces (PDF 27). Small-segment pruning of vertical boundaries (PDF 30).

## Equations

No numbered or displayed equation appears on PDF 18 to 34. The text refers to Equation 21 in the Table 1 caption (PDF 34), which is not a definition on these pages. The appendix is outside this segment, and I did not check it from here.

## Parameters

No constant is given a numerical value on PDF 18 to 34. The text names the opponent fields, the disparity fields D1 and D2, and four orientations (vertical, horizontal and two obliques), but no angles. It gives no threshold, offset, grid size, stimulus size or integrator.

Table 1 transcribed in full (PDF 34). Stimulus: Black background, 45.73. White background, 20.85. Horizontal lines, 25.17. Vertical lines, 35.57. Horizontal lines in front, 49.94. Squares in front (white background), 19.06. Squares in front (black background), 54.33. Caption: "Equation 21 was applied to the final boundary activities for fields D1 and D2. The first four cases do not involve depth and therefore segregation is the same for D1 and D2. The last three cases involve depth."

## Figures and tables

Figure 8 (PDF 18, printed 16): schematic of pathways 5, 8 and 9 between monocular and binocular FIDOs; schematic.
Figure 9 (PDF 19): schematic boundary signals, black background, before and after FCS to BCS feedback; schematic.
Figure 10 (PDF 21): schematic, white background; schematic.
Figure 11 (PDF 23): schematic, vertical interspaces; schematic.
Figure 12 (PDF 24): schematic, horizontal interspaces; schematic.
Figure 13 (PDF 26): schematic, horizontal white lines in front; schematic.
Figure 14 (PDF 28): schematic, squares in front on white background; schematic.
Figure 15 (PDF 31): stage diagram of the implementation; schematic.
Figure 16 (PDF 33): feedforward complex-cell activity, black background, four panels; simulation output (the text gives no inputs beyond the squares).
Figure 17 (PDF 34): feedforward complex-cell responses summed over orientations, white background, top and bottom; simulation output.
Table 1 (PDF 34): segregation scores for seven stimuli; simulation output (values transcribed above).

## Simulations

Simulation 1, Figure 16, black background, feedforward only. Input: red and blue squares in the top and bottom halves (the figure's panels are described; the grid and square sizes are not printed on these pages). Reported: complex-cell activity for vertical and horizontal orientations, top and bottom; the caption says vertical responses are stronger on top.

Simulation 2, Figure 17, white background, feedforward only. Reported: complex-cell responses summed across orientations, top and bottom, drawn similar.

Simulation 3, Table 1, the full model with feedback and the cooperative-competitive loop. Reported: segregation scores M for seven stimuli, computed from the final boundary activities for fields D1 and D2. The text gives no error bars and no variance across runs.

## Claims, predictions, limits

Stated by the authors on these pages: the chromatic segregation effects follow from boundary grouping and surface feedback added to filtering (PDF 20, 33); FCS surface formation plays a key role in the BCS patterns, while FCS brightness differences were not needed for the main trends because the squares are equiluminant (PDF 20); the black-background result arises from feedforward complex-cell responses alone (PDF 32); the white-background result is weak because achromatic groupings dominate (PDF 22); the disparity result explains the Pessoa and Beck depth findings (PDF 26); small vertical segments weaken segregation (PDF 30, without simulation); the Table 1 ordering qualitatively matches human reports (PDF 32). Stated limits: the simulated subset is simplified; the hypercomplex competition is omitted; FIDO-black activity is omitted; only red and blue squares are simulated; only ON-cells are used; the disparity and grouping equations are simplified (PDF 30). The text makes no quantitative comparison with human data.

## Relations

The text says the simulated subset is taken from Grossberg and McLoughlin (1997), which simulated disparity and 3-D grouping in more detail but for achromatic patterns only. The disparity mechanisms are those Grossberg (1994) used for Da Vinci stereopsis, 3-D neon color spreading, the Weisstein effect and the Bregman-Kanizsa effect (PDF 27). The near-to-far interactions are cited to Grossberg (1994, 1995) (PDF 29). Pop-out is cited to Grossberg (1994) and bipole illusory contours to Grossberg et al. (1997) and Lesher and Mingolla (1993) (PDF 27). The support ratio is cited to Shipley and Kellman (1992) (PDF 27). Data and displays come from Beck (1994), Pessoa et al. (1996), Pessoa et al. (1995), and Pessoa and Beck (unpublished) (PDF 22, 26, 28). Complex cells as generalized contour detectors follow Thorell, de Valois and Albrecht (1984) (PDF 31). The surface role is supported by He and Nakayama (1994), Gibson (1950), Kanizsa (1979), Nakayama and Shimojo (1990), Peterhans and von der Heydt (1989) and von der Heydt et al. (1984) (PDF 34). 
## Forward and backward references

Backward: Figure 1B (PDF 20, the contiguous red squares in the top half); Figure 2A and 2B (PDF 27 to 30, the display families); Figure 3 (PDF 20 and 22, the simple, complex, hypercomplex and bipole stages); Figure 4 (PDF 20, FIDOs; Figure 4B, PDF 18, boundary enrichment); Figure 5 (PDF 18, pathways 7 to 10); Figure 6 and 6C (PDF 18 and 32, FCS to BCS feedback); the size-disparity correlation of Section 2.3 (PDF 18).

Forward: Figure 18 (PDF 35) on vertical interspace feedback (cited PDF 33 and 34); Figure 19 (PDF 36) on luminance (cited PDF 33); Figure 20 (PDF 37) on horizontal lines in front (cited PDF 33). The Appendix, Section 6, PDF 37 to 43, holds the model equations and parameters (cited PDF 30 and 34). The appendix equations this segment relies on are cited here only by reference. The loop and score equation numbers were not checked against full_text.

Later parts depend on this segment for: the Table 1 pipeline, the feedforward-only results in Figures 16 and 17, and the linking hypothesis that turns BCS activity into a score.

## Page log

page_view: p. 18 (printed 16) — Continuation of Section 2: FCS to BCS and FCS to FCS feedback, boundary enrichment; Figure 8 schematic of monocular and binocular FIDO pathways.
page_view: p. 19 (printed 17) — Section 3 heading; Figure 9 schematic (black background, vertical signals in the top half).
page_view: p. 20 (printed 18) — Running text on black and white backgrounds; no figure.
page_view: p. 21 (printed 19) — Figure 10 schematic (white background, grids in both halves).
page_view: p. 22 (printed 20) — Running text on achromatic simple cells and the Beck horizontal-interspace argument.
page_view: p. 23 (printed 21) — Figure 11 schematic (vertical interspaces).
page_view: p. 24 (printed 22) — Figure 12 schematic (horizontal interspaces; boundaries horizontal in both halves).
page_view: p. 25 (printed 23) — Running text: surface feedback for both interspace cases; start of the binocular argument.
page_view: p. 26 (printed 24) — Figure 13 schematic (horizontal white lines in front; D2 boundaries vertical in both halves).
page_view: p. 27 (printed 25) — Running text: pop-out, size-disparity mechanism, support ratio.
page_view: p. 28 (printed 26) — Figure 14 schematic (squares in front on white background; grids).
page_view: p. 29 (printed 27) — Running text: near-to-far interactions, vertical and horizontal white segments.
page_view: p. 30 (printed 28) — Running text: small vertical segments; start of Section 4 and its subsections on stimulus distribution and center-surround units.
page_view: p. 31 (printed 29) — Figure 15 stage diagram; simple-cell and complex-cell subsections.
page_view: p. 32 (printed 30) — Running text: complex-cell inputs, disparity fields, cooperative-competitive loop, monocular FIDOs, behavioral linking hypothesis.
page_view: p. 33 (printed 31) — Figure 16 (four panels of complex-cell activity, black background); running text on Beck's luminance result.
page_view: p. 34 (printed 32) — Table 1 (seven rows, transcribed above); Figure 17 (white background, top and bottom); Section 5 Conclusion, first paragraph (continues past the segment).

Bibliography: none on PDF 18 to 34; references are on PDF 44 to 50, outside this segment.

## Segment check

Counted: no numbered or displayed equation on PDF 18 to 34 in the text layer. The only equation reference is "Equation 21" in the Table 1 caption (PDF 34). Parameter table: one (Table 1, seven rows). Figures: 8 to 17 on these pages (Figures 8 to 15 schematic or stage diagrams, 16 and 17 simulation panels). Printed section headings: 3, 4 and its subsections, 5, plus the run-in subheadings in Section 4. Page log: PDF 18 to 34 each have a line; none was missing.

Checked against the page image: Table 1 (all seven values and the caption), Figure 16 (four panels, caption), Figure 17 (top and bottom similar). Checked against the text layer: the Section 3 and Section 4 descriptions, the Section 2 continuation on PDF 18 (pathways 7, 8, 9, 10; Figure 8 caption), and the Section 4 stage and unit descriptions (PDF 31 to 32).

Corrected:
- Figure 16 (PDF 33): "look alike, and the difference is not visible by eye" changed to "the top vertical panel is brighter than the bottom vertical panel, which is the difference the caption describes."
- Architecture: "Pop-out with support ratio ... (PDF 25)" changed to (PDF 27). "Small-segment pruning ... (PDF 28)" changed to (PDF 30).
- Relations: citations for Da Vinci, Weisstein, Bregman-Kanizsa, pop-out, bipole illusory contours and support ratio changed from (PDF 25) to (PDF 27).
- Cooperative-competitive loop: "Eqs. 20 to 29, PDF 41 to 42" changed to a reference to the appendix without equation numbers. The full text shows appendix equations (12), (17), (3), (4), (6) but I did not verify 20 to 29 or 30 to 32.
- Forward references: "20 to 29 for the loop and 30 to 32 for the score" changed to an unverified-reference statement.

Not checked: PDF 18 to 32 were checked by text layer only, not by page image, for equations. The text layer shows no equations there, but a displayed equation could exist as an image. Pages 30 to 32 were rendered to PNG (sv30 to sv32 under the pageimg folder) and not viewed.
