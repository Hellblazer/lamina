# Berzhanskaya, Grossberg and Mingolla: Laminar cortical dynamics of visual form and motion interactions during coherent object motion perception (1.12.384), segment 1 of 3

## Scope

PDF pages 1 to 19. Page numbers in this note are the printed page numbers (PDF page minus 1, so PDF p. 2 is printed p. 1), except the page log, which gives both.

Headings as printed: title page (PDF 1, unnumbered); Abstract (p. 1); Introduction (pp. 2 to 4); 3D FORMOTION Model (p. 8) with The Form Processing System (p. 8), Perceptual Grouping and Figure-Ground Separation of 3D Form (p. 9), Motion Modulation of Figure-Ground Separation (p. 11), The Motion Processing System (p. 12) with Level 1 to Level 6 (pp. 12 to 15); Analysis and Simulation of Psychophysical Experiments (p. 16) with Movement behind occluders (p. 16). The text of the last subsection ends on p. 17; the segment closes on p. 18 with Figure 10 and its caption. The chopsticks and rotating-ellipse analyses that the Abstract names come after PDF p. 19 and are not in this segment.

This part gives the argument and the model. It states five form-motion interactions: V2 depth-separated boundaries select MT motion; MT-to-V1-to-V2 feedback disambiguates boundaries; feature-tracking signals from line ends resolve the aperture problem; anisotropic MT-MST grouping integrates motion; and attentional priming runs back to V1 and V2. It then sets out the form stream (LGN, simple, complex, hypercomplex, bipole, depth assignment) and the motion stream (centre-surround, transient, short-range filter, competition, formotion selection, long-range filter, MSTv grouping), and applies the model qualitatively to the Lorenceau-Alais shape displays. Pages 1 to 7 hold the stimulus and percept figures (Figures 1 to 5) that motivate the model. Pages 8 to 18 hold the laminar diagram, the model logic, and the diamond and arrow analyses.

## Content by section

Abstract (p. 1). Summarises the model and names the simulated data: the degree of motion coherence of rotating shapes seen through apertures, coherent versus element percepts separated in depth in the chopsticks illusion, and rigid versus non-rigid rotating ellipses. Keywords: motion perception, depth perception, perceptual grouping, prestriate cortex, V1, V2, MT, MST.

Introduction (pp. 2 to 4). Frames motion integration against motion segmentation (Braddick, 1993). Names the 3D FORMOTION model as a development of Baloch and Grossberg (1997), Chey, Grossberg and Mingolla (1997, 1998), Francis and Grossberg (1996), and Grossberg, Mingolla and Viswanathan (2001). Places the work in the laminar-modelling program for V1, V2 and V4 (Grossberg, 1999, and others) and in working-memory and sequence work (Grossberg and Pearson, 2006). Sets out the aperture problem (Wallach, 1935/1996) and the intrinsic and extrinsic terminator distinction (Nakayama, Shimojo and Silverman, 1989; Shimojo et al., 1989; Duncan, Albright and Stoner, 2000). Notes Lidén and Mingolla (1998), who found extrinsic terminators reduced but not abolished in a barberpole display; Figure 1 (p. 3) shows the two terminator types. The FACADE model (Grossberg, 1994, 1997; Kelly and Grossberg, 2000) is the basis for depth assignment. The earlier 3D FORMOTION model (Grossberg, Mingolla and Viswanathan, 2001) took depth-separated V2 boundaries as its motion input; the present model starts from V1 motion signals instead. Pages 3 and 4 give the complementary-streams hypothesis (Grossberg, 1991, 2000): V1-V2 computes precise oriented depth but coarse direction, and V1-MT computes coarse depth but precise direction. Ponce, Lomber and Born (2006) are cited as consistent neurophysiology. Figures 2 and 3 (pp. 4 and 5) show plaids, transparent motion and the chopsticks illusion (Anstis, 1990). Adaptation is introduced: static extrinsic terminators attenuate, and moving intrinsic terminators give strong signals.

3D FORMOTION Model, overview (p. 8). Figure 6 (p. 8) is a two-column schematic. The form stream runs LGN boundaries, simple cells, complex cells, hypercomplex cells, bipole cells and depth-separated boundaries (V2). The motion stream runs LGN boundaries, transient cells, short-range filter, competition, long-range filter and directional grouping (MST), with attentional priming. The five interactions from the Abstract are restated at the end of the Introduction (p. 7).

The Form Processing System (pp. 8 to 9). Six stages: ON and OFF cells, simple cells, complex cells (pooling across contrast polarity, divisive normalisation), hypercomplex cells (end-stopping, spatial sharpening), bipole cells (long-range "and" grouping, the figure-8 shape in Figure 7), and cross-orientation competition, followed by depth assignment. Retinal and LGN stages are lumped into one stage. Model layers are 60 by 60 cells (p. 7).

Perceptual Grouping and Figure-Ground Separation of 3D Form (p. 9). The boundary completion process is the Boundary Contour System (BCS) of FACADE, which separates occluding from occluded boundaries within the pale stripes of V2. Figure 8 (p. 11) shows a T-junction (A and B), bipole grouping (C) and the resulting end gap (D). The top of the T goes to the near depth and the stem to the far depth. The text states a simplification: once T-junctions are detected, boundaries are assigned to depths by the simulation code rather than by full FACADE dynamics. Static occluders go to the near depth, and lines with extrinsic terminators to the far depth. Thin idealised boundaries at input positions drive the V2-to-MT selection (Equation A14) and the V2-to-V1 depth-biasing feedback (Equation A28). The V2-to-MT projection sums over orientations, as motion does at MT (Albright, 1984).

Motion Modulation of Figure-Ground Separation (p. 11). Motion can start figure-ground separation when form cues are absent, through MT-to-V1 feedback (Equation A28), which the text ties to attentional biasing within MT and MST (Treue and Maunsell, 1999). Feedback projections are cited from Bullier (2001), Jones, Grieve, Wang and Sillito (2001) and Movshon and Newsome (1996). With the chopsticks display of Figure 3B, attention on one chopstick end strengthens that chopstick's boundary in V1, which triggers completion and depth separation in V2. Bradley, Chang and Andersen (1998) are cited for the depth-selective motion.

The Motion Processing System (pp. 12 to 15). Six stages homologous to LGN, V1, MT and MST, defined in Appendix A.

Level 1, input from LGN (p. 12). The boundary input is not depth-specific: a two-cell-wide input, in ON and OFF channels, stands for retina and LGN (Xu, Bonds and Casagrande, 2002). Depth segregation of motion comes from habituation (Equations A4 to A6) and from depth selection (Equation A14). Habituation weakens signals from static occluders, which is why visible occluders give weaker motion (Figure 3A against 3B). ON and OFF cells respond to leading and trailing edges in turn, which lets each recover from habituation.

Level 2, transient cells (pp. 12 to 13). Non-directional transient cells respond to luminance change, and habituation accounts for their poor response to static occluders. They drive inhibitory directional interneurons and directional transient cells (Equations A7 and A8). The interneuron interaction is proposed to give direction selectivity over a range of speeds (Grossberg, Mingolla and Viswanathan, 2001), and the text links it to starburst amacrine cells (Fried, Münch and Werblin, 2002). The authors say the role of starburst interneurons in speed range has not been tested. Direction selectivity is described through asymmetric inhibition and a null-direction veto (Barlow and Levick, 1965).

Level 3, short-range filter (p. 13). Directional transient cells feed a spatially anisotropic filter oriented along the cell's preferred direction (Equation A9). It strengthens feature-tracking signals at unoccluded line ends and corners. The text says this avoids an explicit feature-correspondence solution (Reichardt, 1961; van Santen and Sperling, 1985).

Level 4, spatial competition and opponent-direction competition (pp. 13 to 14). Proposed for layer 4B of V1 (Equation A11). Spatial competition among same-direction cells of one scale raises feature-tracking signals, which meet less inhibition at motion discontinuities. Opponent-direction competition follows Rust, Majaj, Simoncelli and Movshon (2002). Consistent with Pack, Gartland and Born (2004): suppression along visible occluders, and weaker responses in the middle of a grating than at its edges.

Level 5, long-range filter and formotion selection (pp. 14 to 15). Layer 4B motion projects to MT. V2 projects to MT layer 4 with a narrow excitatory centre and broad inhibitory surround, which assigns motion to depth (Equation A14). Idealised depth-separated boundaries are projected when the V2 boundary meets its criterion (Equations A38 and A43). The text compares this to a gating signal from thin to pale stripes of V2 (Cao and Grossberg, 2005; Fang and Grossberg, 2004; Grossberg, 1994, 1997; Grossberg and Yazdanbakhsh, 2005). The long-range filter (Equation A16) is elongated along the direction of motion, which the authors tie to Xiao, Raiguel, Marcar and Orban (1997): about 30 percent of MT cells have a preferred direction aligned with the main axis of their receptive field. The layer 2/3 MT filter is said to be homologous to V2 pale-stripe grouping (Grossberg, 1999; Grossberg and Raizada, 2000). It integrates across occluders, which is the basis for the Lorenceau-Alais results.

Level 6, directional grouping (p. 15). The MSTv grouping network (Equations A16 and A21) sums MT direction signals convergently. Directional competition in MSTv picks a winner, which feeds back to its MT source cells. The grouping propagates across space over feedback cycles. Chey et al. (1997) and Grossberg et al. (2001) are cited as first uses. Pack and Born (2001) are cited as supporting data: MT responses to line interiors shift over time towards terminator motion. The text says the V2-to-MT and MST-to-MT selections are both modulatory on-centre, off-surround networks, as Adaptive Resonance Theory predicts (Raizada and Grossberg, 2003), and that direct tests remain to be done.

Analysis and Simulation of Psychophysical Experiments, Movement behind occluders (pp. 16 to 18). Simulates Lorenceau and Alais (2001) shapes moving in circular-parallel motion through two vertical apertures. The diamond gives more correct responses than the cross or arrow, and visible occluders are easier than invisible ones. The model rejects Alais and Lorenceau's proposal that some shapes "veto" integration, and uses anisotropic direction-sensitive grouping instead (p. 6). Figure 9 (p. 16) is a schematic of the diamond (A) and arrow (B) with visible occluders at t = n and t = n+m. The argument: diamond segments moving diagonally in synchrony across apertures group into one rotation; arrow segments move vertically and out of phase, giving a seesaw that does not group. Figure 10 (p. 18) shows MT Level 5 output in depth D2 for four frames of the diamond display, one per quadrant. On p. 17 the text says the arrow with invisible occluders is simulated in Figure 11, which is not in this segment.

## Architecture and mechanisms

Form stream, bottom up (p. 8 and Figure 7, p. 10): LGN-like centre-surround ON and OFF cells; simple cells (layer 4C, orientation); complex cells (layer 2/3, contrast pooling across polarity, divisive normalisation); hypercomplex cells (end-stopping, spatial sharpening); bipole cells (long-range cooperation, short-range cross-orientation inhibition); V2 depth-separated boundaries in D1 and D2 (Figure 7, p. 10, "Simplified V2 Bipoles").

Motion stream, bottom up (pp. 12 to 15 and Figure 7): LGN-like centre-surround; non-directional transient cells (habituation); directional transient cells with inhibitory directional interneurons (pp. 12 to 13); short-range anisotropic filter (p. 13); spatial and opponent-direction competition in layer 4B (pp. 13 to 14); MT layer 4 boundary selection in depth from V2 (p. 14, layers 5/6 in Figure 7); MT long-range anisotropic filter in layers 2/3 (p. 14); MSTv long-range motion grouping with directional competition (p. 15). Figure 7 (p. 10) also shows an MST stage for directional grouping and suppression in depth.

Feedback pathways: MT-to-V1 (Equation A28, pp. 9 and 11); V2-to-V1 orientation-specific depth bias (Equation A28, p. 9); V2-to-MT modulatory selection (pp. 9 and 14); MST-to-MT modulatory selection (p. 15).

Mechanisms named on these pages: habituation, divisive normalisation, end-stopping, spatial sharpening, cross-orientation competition, long-range cooperation (bipole), depth-selective gating, anisotropic directional filters, opponent-direction inhibition, attentional priming (MT-MST feedback to V1 and V2).

## Equations

No numbered or displayed equation is printed on PDF pages 1 to 19. Every equation reference on these pages points to Appendix A. The table lists the references with the role the text gives each one. Nothing is transcribed.

| Label as printed | What the text says it defines | Transcribed equation | Variables | printed p. |
|---|---|---|---|---|
| (A4) to (A6) | Habituation of transient inputs; the non-directional transient | not printed here | not defined on these pages | 12 |
| (A7), (A8) | Inhibitory directional interneurons and directional transient cells | not printed here | not defined on these pages | 13 |
| (A9) | Short-range anisotropic filter | not printed here | not defined on these pages | 13 |
| (A11) | Spatial and opponent-direction competition in layer 4B | not printed here | not defined on these pages | 13 |
| (A14) | V2-to-MT formotion selection; depth assignment of motion | not printed here | not defined on these pages | 9, 12, 14 |
| (A16) | MT long-range filter (Motion Level 5); cited for Figure 10 | not printed here | not defined on these pages | 14, 15, 18 |
| (A21) | MSTv directional grouping network | not printed here | not defined on these pages | 15 |
| (A28) | MT-to-V1 and V2-to-V1 feedback; depth biasing | not printed here | not defined on these pages | 9, 11 |
| (A38), (A43) | BCS boundary criterion; idealised depth-separated boundaries | not printed here | not defined on these pages | 12, 14 |

Where each is defined: the appendix in `full_text` at `/private/tmp/claude-501/-Users-hal-hildebrand-git-dyad/bd8b7142-99ce-493a-9bbf-799f22621b7a/scratchpad/corpus/text/1.12.384.md`. A grep of that file shows (A4) to (A6) near line 445, (A14) near line 512, (A21) near lines 559 to 563, (A28) near lines 614 to 622, and (A28) again near line 640. No (A31) label appears on those lines. The appendix lines for (A7) to (A9), (A11), (A16), (A38) and (A43) were not checked in this pass.

Equation rows: 0 printed on these pages. The table is a list of references, not equation rows.

## Parameters

Constants given a value on these pages:

| Symbol or name | Value | Units | printed p. | Used in |
|---|---|---|---|---|
| Layer size | 60 by 60 cells | cells | 7 | Every model layer in the simulations |
| Boundary input width | two cells | cells | 12 | Level 1 LGN-to-V1 boundary input, ON and OFF |
| Idealised boundary width | one pixel | pixels | 12 | Depth-separated V2 boundaries sent to MT |
| Depth planes | two, D1 and D2 | none | 9 to 10 | Depth assignment of boundaries and motion |
| Test directions in diamond simulation | 45, 135, 225, 315 | degrees | 17 | Direction sequence of the diamond simulation (Figure 10) |

No other numerical constants are given on these pages. The 30 percent figure for MT cells aligned with receptive-field axes (p. 14, citing Xiao et al., 1997) is a cited datum, not a model parameter. No table of parameters appears on these pages.

## Figures and tables

- Figure 1 (p. 3): schematic of intrinsic and extrinsic terminator motion for a line behind an occluder.
- Figure 2 (p. 4): schematic of plaids (A) and random-dot transparent motion (B).
- Figure 3 (p. 5): schematic of the chopsticks illusion with visible (A, C) and invisible (B, D) occluders.
- Figure 4 (p. 6): snapshots of the Lorenceau-Alais displays, visible (A to C) and invisible (D to F) occluders; schematic stimuli.
- Figure 5 (p. 7): schematic of rigid and non-rigid percepts of rotating ellipses, with real and perceived motion arrows.
- Figure 6 (p. 8): schematic of the form and motion streams.
- Figure 7 (p. 10): laminar schematic of 3D FORMOTION with layers and cell types.
- Figure 8 (p. 11): T-junction stimulus (A, B) and bipole grouping result (C, D); schematic.
- Figure 9 (p. 16): schematic of diamond (A) and arrow (B) motion signals at t = n and t = n+m.
- Figure 10 (p. 18): simulation; MT Level 5 output in depth D2 for four frames of the diamond display (see Simulations).

Ten figures on these pages. Data figures: none. Simulation figures: Figure 10 only. The rest are stimuli or schematics.

## Simulations

Figure 10 (p. 18). Protocol: diamond display with visible occluders, shapes moving counter-clockwise on a circular trajectory, four frames at the four quadrants (bottom right, top right, top left, bottom left). Reported: MT Level 5 output (Equation A16) in depth D2, drawn as arrows on a 60 by 60 grid, with horizontal axes 15 to 45 in all four frames; vertical axes run 20 to 50 in frames 2 and 3 (top row) and 15 to 45 in frames 1 and 4 (bottom row). The text says the sequence of vectors is consistent with circular motion of one shape. No quantitative comparison with the Lorenceau-Alais data is given on these pages, and no parameter changes are stated. Figure 11 (arrow with invisible occluders) is cited at p. 17 but is not shown here.

## Claims, predictions, limits

Stated by the authors on these pages:

- Visible occluders weaken motion signals because habituation lowers responses to static boundaries (p. 12).
- Intrinsic terminators give a strong feature-tracking signal and extrinsic terminators a weak one (p. 3).
- Formotion selection by V2 boundaries separates motion by depth, which is the basis for the chopsticks result (p. 14).
- The diamond gives one coherent rotation and the arrow gives two shapes, because diagonal signals group across apertures for the diamond, while for the arrow they group only weakly within one aperture (pp. 16 to 17). The predicted difference is qualitative.
- Adaptation of transient cells explains suppression of responses along visible occluders, following Pack, Gartland and Born (2004) (p. 14).
- The model explains the data "without using a veto process" (p. 6).
- Direct experiments to test the modulatory on-centre, off-surround selection remain to be done (p. 15).
- The role of starburst interneurons in speed range has not been tested (p. 13).
- The depth-assignment shortcut is stated: full FACADE boundary and surface dynamics are not simulated (p. 9).
- The effect of motion on boundary position shifts is not considered (p. 9).

## Relations

Builds on: Grossberg, Mingolla and Viswanathan (2001), the earlier 3D FORMOTION model; Chey, Grossberg and Mingolla (1997, 1998); Baloch and Grossberg (1997); Francis and Grossberg (1996); FACADE, as Grossberg (1994, 1997) and Kelly and Grossberg (2000); the BCS; Grossberg and Rudd (1989, 1992) for directional pooling; Grossberg (1999) and Grossberg and Raizada (2000) for pale-stripe grouping.

Contrasts with: Alais and Lorenceau's veto account of shape effects (p. 6), which the model replaces with anisotropic direction-sensitive grouping. Weiss and Adelson (2000) explain rigid percepts by global optimisation (p. 7); the model offers motion grouping as the alternative. Lidén and Mingolla (1998) qualify the intrinsic and extrinsic distinction (p. 3).

Data it cites or uses: Lorenceau and Alais (2001), Anstis (1990), Weiss and Adelson (2000), Vallortigara et al. (1988), Pack, Gartland and Born (2004), Pack and Born (2001), Ponce, Lomber and Born (2006), Rust, Majaj, Simoncelli and Movshon (2002), Xiao et al. (1997), Fried, Münch and Werblin (2002), Hupé and Rubin (2003), Stoner and Albright (1996, 1998), Ferrera and Wilson (1987, 1990).

Motion-correspondence models the model avoids: Reichardt (1961) and van Santen and Sperling (1985) (p. 13).

## Forward and backward references

Forward to Appendix A: Equations (A4) to (A6), (A7), (A8), (A9), (A11), (A14), (A16), (A21), (A28), (A38), (A43). Later parts are said to depend on these from this segment: the depth-selection and habituation mechanisms (A4 to A6, A14), the feature-tracking pipeline (A7 to A11), the MT long-range and MSTv grouping (A16, A21), and the form-to-motion and motion-to-form feedback (A28, A38, A43).

Forward to later figures, cited here but not in this segment: Figure 11 (p. 17, arrow with invisible occluders); Figure 12 (p. 12, depth capture of motion); Figures 14A and 14B (p. 14, chopsticks depth results). Figures 13 and 15 to 19 are not cited on these pages.

Backward references: none on these pages beyond the Introduction's own citations.

Symbols defined elsewhere that appear here: D1 and D2 (depth planes) are used without definition on these pages and are defined in Figure 7 and its Simplified V2 Bipoles panel. Layer labels 2/3, 4B, 4C and 5/6 are used in Figure 7 without a legend here.

## Bibliography

None. PDF pages 1 to 19 do not include the reference list. `bibliography_pages`: none in this segment.

## Page log

page_view: PDF p. 1 (p. unnumbered) — title page, authors, affiliations, submission dates, corresponding author
page_view: PDF p. 2 (p. 1) — Abstract and keywords
page_view: PDF p. 3 (p. 2) — Introduction, first two paragraphs of the aperture and FACADE discussion
page_view: PDF p. 4 (p. 3) — Figure 1 (intrinsic and extrinsic terminators) and the complementary-streams text
page_view: PDF p. 5 (p. 4) — Figure 2 (plaids and transparent motion) and adaptation text
page_view: PDF p. 6 (p. 5) — Figure 3 (chopsticks illusion) and the start of the model framing
page_view: PDF p. 7 (p. 6) — Figure 4 (Lorenceau-Alais snapshots) and the ellipse paragraph
page_view: PDF p. 8 (p. 7) — Figure 5 (rotating ellipses), summary paragraph, model overview opening
page_view: PDF p. 9 (p. 8) — Figure 6 (schematic of both streams), The Form Processing System opening
page_view: PDF p. 10 (p. 9) — Form Processing System and depth assignment, text only
page_view: PDF p. 11 (p. 10) — Figure 7 (laminar structure of 3D FORMOTION)
page_view: PDF p. 12 (p. 11) — Figure 8 (T-junction and bipole), Motion Modulation of Figure-Ground Separation
page_view: PDF p. 13 (p. 12) — The Motion Processing System, Level 1, start of Level 2
page_view: PDF p. 14 (p. 13) — Level 2 (continued), Level 3, start of Level 4
page_view: PDF p. 15 (p. 14) — Level 4 (end), Level 5
page_view: PDF p. 16 (p. 15) — Level 5 (end), Level 6
page_view: PDF p. 17 (p. 16) — Figure 9 (diamond and arrow schematic), Analysis and Simulation, Movement behind occluders
page_view: PDF p. 18 (p. 17) — Movement behind occluders, arrow and invisible-occluder paragraphs
page_view: PDF p. 19 (p. 18) — Figure 10 (diamond simulation, four frames); the text layer carries only the caption

## Segment check

Counted: 0 numbered or displayed equations on PDF pages 1 to 19. Pages 9, 11, 13, 15, 17, 18 and 19 were read as images; the rest through the text layer. Every equation reference points to Appendix A. Parameter tables: none. Printed headings: all present in the Scope list. Figures: Figures 1 to 10 are on these pages, and Figure 11 is cited only.

Added: nothing. No equation is printed in the segment, so the equation table stays a list of references.

Checked against the page images or the text layer (16 items): equation-reference rows (A14, A16, A21, A28, A38/A43 page locations, and the (A4) to (A6) and (A28) appendix line numbers); parameters (60 by 60 layers on p. 7, two-cell boundary input on p. 12, one-pixel boundary on p. 12, test directions 45, 135, 225, 315 on pp. 16 to 17); figures (Figure 7 layer labels 2/3, 4B, 4C, 5/6 and the D1/D2 panel; Figure 9 diamond and arrow at t = n and t = n+m; Figure 10 frame order and axes).

Corrected:
1. Forward figures: "Figures 11 to 19 are cited on pp. 12, 14 and 17" changed to the figures actually cited (Figure 11 on p. 17, Figure 12 on p. 12, Figures 14A and 14B on p. 14); Figures 13 and 15 to 19 not cited.
2. (A16) row: "cited for Figures 10 to 12" changed to "cited for Figure 10".
3. (A21) row: "MSTv directional grouping network; attention term" changed to "MSTv directional grouping network"; no attention term appears in the text.
4. Appendix line check: "(A31) near line 640" changed to "(A28) again near line 640"; no (A31) label appears there.
5. Figure 10 axes: "15 to 45 horizontally and 15 to 50 vertically" changed to per-row ranges (vertical 20 to 50 in frames 2 and 3, 15 to 45 in frames 1 and 4).
6. Scope: "The segment ends partway through that last subsection (p. 18)" changed; the subsection text ends on p. 17 and p. 18 holds Figure 10 and its caption.
7. Movement behind occluders: "The segment ends before the arrow with invisible occluders (Figure 11, cited at p. 17)" changed; the text on p. 17 does describe that simulation and cites Figure 11, which is not in the segment.

Page log: lines for PDF pages 1 to 19 are all present, in order. I re-viewed PDF pages 2, 3, 9, 11, 13, 15, 17, 18 and 19 in this check. The other log lines were not re-viewed.
