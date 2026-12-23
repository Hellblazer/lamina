# Segment 1 of 3: Grossberg, Mingolla and Viswanathan, Neural dynamics of motion integration and segmentation within and across apertures (tumbler 1.12.382)

## Scope

PDF pages 1 to 19 (printed pages 1 to 17, plus the title page and abstract). Section headings as printed: Abstract (p. 2); 1. Introduction (p. 3); 1.1 Plaids: Feature Tracking and Ambiguous Line Interiors (p. 3); 1.2 Intrinsic vs. Extrinsic Terminators (p. 5); 2. Formotion BCS Model (p. 7); 2.1 Level 1: Figure-Ground Preprocessing by the FACADE Model (p. 7); 2.2 Level 2: Transient Cells (p. 10); 2.3 Level 3: Short-range Filter (p. 11); 2.4 Level 4: Spatial Competition and Opponent Direction Inhibition (p. 11); 2.5 Levels 5 and 6: Long-range Filter, Directional Grouping, and Attentional Priming (p. 14); 3. Model Computer Simulations (p. 16); 3.1 Classic Barber Pole (p. 16); 3.2 Motion Capture (p. 17); 3.3 Spotted Barber Pole (p. 19). Pages 1 to 19 contain no bibliography. The reference list starts after the appendix.

This part introduces the problem and the model. The aperture problem is stated first: a moving line seen through a circular aperture gives only its normal component of motion. Plaids and multi-aperture displays show that the intersection-of-constraints (IOC) solution does not always predict what observers see. The authors argue that line terminators settle the percept, and that intrinsic terminators (those that belong to the line) are more reliable feature-tracking signals than extrinsic terminators (those produced by an occluder). The model is then built stage by stage: FACADE figure-ground input (assumed, not simulated), a directional transient-cell network, a short-range filter, spatial and opponent competition, a long-range filter, and an MT-MST loop. Section 2.2 onward gives the design of each stage. Section 2.5 gives the feedback loop. Section 3 begins the simulations with the tilted line and the barber pole family.

## Content by section

Abstract (p. 2). A summary of the model and of the simulations. It names the barber pole, motion capture, spotted barber pole, triple barber pole, translating square, motion transparency and chopsticks, and says qualitative explanations are given for illusory contours and plaid adaptation.

1. Introduction (p. 3). Defines motion integration (joining nearby signals into one object) and segmentation (keeping signals from different objects apart). Credits Wallach (1935; translated by Wuerger, Shapley and Rubin, 1996) with the featureless-line result, and Marr and Ullman (1981) with the term aperture problem. Says an earlier version was reported in Viswanathan, Grossberg and Mingolla (1999). Figure 1 (p. 3) shows four numbered pathways: V1 to V2, V2 to MT, MT to MST, and V1 to MT.

1.1 (pp. 3 to 4). Plaids are used to study motion. Three mechanisms for coherent plaids are named: vector average, intersection of constraints, and feature tracking. Adelson and Movshon (1982) proposed IOC. Ferrera and Wilson (1990, 1991) separated Type 1 and Type 2 plaids. Rubin and Hochstein (1993) and Mingolla, Todd and Norman (1992) report vector-average percepts, and Lorenceau and Shiffrar (1992) report that feature signals block grouping across apertures. The section ends with the model claim that feature-tracking signals veto ambiguous interior signals, and that without features the model selects the vector average. Figure 2 (p. 4) is a Type II plaid schematic.

2 and 3 (p. 4). Intersection of constraints is described as the veridical solution to the velocity problem that does not always predict human percepts. Feature tracking is described as tracking of intersections, line ends and corners.

1.2 (pp. 5 to 6). Nakayama, Shimojo and Silverman (1989) classify terminators as intrinsic or extrinsic (Figure 3, p. 5). The extrinsic-terminator motion says more about the occluder shape. Coloring an occluder the background colour can make terminators look intrinsic while their motion is not the line's motion. The model handles this through figure-ground processes in FACADE (Grossberg 1994, 1997; Grossberg and Kelly 1999; Grossberg and McLoughlin 1997; Grossberg and Pessoa 1998; Kelly and Grossberg 2001), which the authors place in the pale stripes of V2. Form-motion interaction from V2 to MT is attributed to Grossberg (1991), with its tests by Francis and Grossberg (1996) and Baloch and Grossberg (1997). The Motion BCS of Chey, Grossberg and Mingolla (1997, 1998) is the third component, and the Formotion BCS extends it (p. 6).

2.1 (pp. 7 to 9). Level 1 is FACADE figure-ground preprocessing. A T-junction signals occlusion (Figure 5, p. 8, with and without an occluder). Oriented bipole cells (Grossberg and Mingolla, 1985; von der Heydt, Peterhans and Baumgartner, 1984) produce an end-gap at the stem of the T, which assigns the top of the T to the occluder (Figure 6, p. 9; Grossberg, 1994, 1997; Grossberg, Mingolla and Ross, 1997; Grossberg and Raizada, 2000). Figure 7 (p. 9) shows far-depth FACADE boundaries for visible and invisible occluders. The authors say the boundaries are model inputs computed per frame, and that any system that detects T-junctions and assigns depth could supply them. The figure-ground stage is not simulated.

2.2 (pp. 10 to 11). Level 2 has undirectional transient cells, directional interneurons and directional transient cells. Undirectional cells respond to luminance transients of either sign and resemble retinal Y cells (Enroth-Cugell and Robson, 1966; Hochstein and Shapley, 1976a, 1976b). Three design principles are stated: directional selectivity from asymmetric inhibition along the preferred direction; null-direction inhibition spatially offset from excitation; and inhibition arriving before excitation, so that null-direction excitation is vetoed. Figure 8 (p. 10) is a 1D schematic over two frames. The text on page 11 walks through it: leftward-tuned cells are inhibited in Frame 1 and cannot fire in Frame 2. Mutual interneuron inhibition gives a roughly uniform response across speeds. Figure 9A (p. 12) shows the resulting ambiguous, aperture-limited directional signals for a 2D tilted line.

2.3 (p. 11). The short-range filter averages directional transient signals along an anisotropic region oriented along the preferred direction. The authors claim this strengthens feature-tracking signals at line ends and corners and avoids the feature correspondence problem that correlational models (Reichardt, 1961; van Santen and Sperling, 1985) face. Multiple spatial scales respond to different speed ranges, with a self-similar threshold so larger scales need more evidence (Chey, Grossberg and Mingolla, 1998). Figure 9B (p. 12) shows line-end feature signals with the aperture problem in the interior.

2.4 (pp. 11 to 14). Spatial competition within a scale and direction boosts feature-tracking signals relative to ambiguous signals, because feature signals receive less inhibition at motion discontinuities. Opponent direction inhibition (Albright, 1984; Albright, Desimone and Gross, 1984) keeps cells tuned to opposite directions from being active together. Figure 9C (p. 13) shows the output.

2.5 (pp. 14 to 16). Level 5 is a long-range filter that pools over larger areas, across contrast polarities and orientations, within one scale and direction. It makes MT cells directional, but the authors say MT alone cannot solve the aperture problem. Level 6 is MST, which the authors place in ventral MST (Tanaka, Sugita, Moriya and Saito, 1993). MST cells compete across directions (winner-take-all). The winning direction is fed back to MT as top-down matching and attentional priming, which excites MT cells tuned to that direction and inhibits all other directions in the surrounding region. Feature-tracking directions then spread into ambiguous interiors, a process the authors call motion capture (Figures 9D and 9E on pp. 13 and 14 for the tilted line; the text refers to them on p. 15). Motion capture is called preattentive, and the feedback is linked to ART matching (Carpenter and Grossberg, 1987) and directional priming (Groner, Hofer and Groner, 1986; Sekuler and Ball, 1977; Stelmach, Herdman and McNeil, 1994). Cavanagh (1992) and attention data in MT and MST (Treue and Maunsell, 1996; O'Craven et al., 1997) are cited as consistent. Predictions are stated on p. 16 and are listed under Claims, predictions, limits below.

3 (p. 16). Section heading and introduction to the simulations.

3.1 (pp. 16 to 17). Wallach (1935) showed that a grating behind an invisible rectangular aperture appears to move along the long edge. Line terminators act as features with unambiguous signals (Hildreth, 1984; Nakayama and Silverman, 1988a, 1988b). The horizontal aperture has more horizontal terminators, so rightward motion wins the MT-MST competition (Figures 10A and 10B on p. 17, the input and percept schematics; Figure 11A, p. 18, the simulation).

3.2 (pp. 17 to 19). Motion capture (Ramachandran and Inada, 1985). Random dots flicker from frame to frame, so they generate no feature-tracking signals in the short-range filter and lose the MT-MST competition to the barber-pole direction. The percept is that the dots move with the grating (Figures 10C and 10D on p. 17; simulation in Figure 11B on p. 18).

3.3 (p. 19). Spotted barber pole (Shiffrar, Li and Lorenceau, 1995). Dots move coherently downward. The long-range kernels let the dots' feature-tracking signals overlap the grating's terminators, so downward energy outnumbers rightward energy and wins the MT-MST competition. The grating and dots both move downward (Figures 10E and 10F on p. 17; simulation in Figure 11C on p. 19).

## Architecture and mechanisms

Level 1, FACADE figure-ground boundaries at the far depth, supplied as an input to each frame, p. 7 to 9. Not simulated.

Level 2, undirectional transient cells (luminance transients of either sign), directional interneurons, and directional transient cells with asymmetric inhibition (veto) along the preferred direction, pp. 8 and 10 to 11.

Level 3, short-range filter with an anisotropic region along the preferred direction and a self-similar threshold, one per spatial scale, p. 11.

Level 4, spatial competition within a direction and scale, and opponent direction inhibition between opposite directions, p. 11 to 12.

Level 5, long-range filter pooling over larger areas, across contrast polarity and orientation, within the same scale and direction; MT directional cells, p. 14 to 15.

Level 6, MST winner-take-all across directions (ventral MST), with top-down matching and attentional priming back to MT, p. 14 to 15.

Motion capture, the propagation of a winning feature-tracking direction through MT by the MT-MST loop, p. 15.

Bipole grouping with end-gaps at T-junctions, boundary ownership, and form-to-motion interaction from V2 to MT appear as named mechanisms, pp. 6 to 9. The authors say Grossberg, Mingolla and Ross (1997) and Grossberg and Raizada (2000) predict how bipole cells are implemented by collinear coaxial pyramidal cells in layer 2/3, p. 6.

Layer-specific pathway. The text predicts a pathway from layer 6 of ventral MST to layer 6 of MT, with a layer-6-to-4 on-centre off-surround in MT, p. 16. Figure 1 does not show layers.

## Equations

There are no numbered or displayed equations on pages 1 to 19. The only mathematical content is the prose definition of constraint lines and IOC (p. 4). Symbols such as delta t appear inline and are not equations. The model equations start in Section 5 (Appendix, full_text line 520). Equation rows for this segment: none.

## Parameters

No model constant is given a numeric value on pages 1 to 19. Simulation display sizes and frame counts are given in captions and text, and they are recorded under Simulations. Input dimensions for the simulations of this segment are given in Table 2 (Section 5.1, full_text line 534), which is outside this segment: classic barber pole and motion capture use 60 by 30 displays, 15 frames, 4 horizontal and 2 vertical terminators, and motion capture and spotted barber pole use 4 dots.

## Figures and tables

Figure 1, p. 3: schematic of four numbered pathways (V1-V2, V2-MT, MT-MST, V1-MT). Schematic.
Figure 2, p. 4: Type II plaid, vector average versus IOC. Schematic.
Figure 3, p. 5: intrinsic and extrinsic terminator diagram. Schematic. Its caption is the Type II plaid caption printed under Figure 2 (copied, see index notes).
Figure 4, p. 7: macrocircuit, Levels 1 to 6 (FACADE boundaries, directional transients, short-range filter, spatial competition, long-range filter, MT, MST, feedback). Schematic. The caption below reads "Extrinsic vs. intrinsic terminators".
Figure 5, p. 8: T-junctions signalling occlusion, A visible occluder and B invisible occluder. Schematic.
Figure 6, p. 9: bipole cell and end-gap, A, B, C. Schematic, reprinted from Grossberg (1997).
Figure 7, p. 9: FACADE far-depth output for visible and invisible occluders. Schematic.
Figure 8, p. 10: 1D transient-cell network over two frames. Schematic.
Figure 9A to 9E, pp. 12 to 14: 2D tilted line moving right, displayed at Frame no. 10. Simulation. Inputs: one tilted line moving right, 8 directions, grid 30 by 17 with the leftmost 9 columns cropped for display. Reported: directional transient cells (A), thresholded short-range cells (B), competition cells (C), MT (D), MST (E). Output in E shows motion capture.
Figure 10A to 10F, p. 17: input sequence and perceived output for classic barber pole (A, B), motion capture (C, D) and spotted barber pole (E, F). Schematic of stimulus and percept, not simulation.
Figure 11A to 11C, pp. 18 to 19: model MST outputs at Frame no. 15 for classic barber pole (A), motion capture (B) and spotted barber pole (C). Simulation. Grid 60 by 30 with the leftmost 14 columns cropped for display.

No data tables on these pages. The Figure 1 and Figure 4 numbering in the extracted text is clean on these pages; the caption problems noted in the existing index are confirmed here at Figure 3 (p. 5) and Figure 4 (p. 7).

## Simulations

Tilted line (Figure 9, pp. 12 to 14). Input: one tilted line moving right on a 30 by 17 grid, eight directions. Reported: five stage activities at Frame 10, with the aperture problem visible at A and resolved at E. The text (p. 15) says the MST output yields motion capture. Page 13 has only panels C and D and no text.

Classic barber pole (Figure 11A, p. 18). Input: horizontal aperture with horizontal and vertical terminators (Table 2 gives 4 horizontal and 2 vertical, outside this segment). Output at Frame 15: rightward motion wins the MT-MST competition.

Motion capture (Figure 11B, p. 18). Input: barber pole grating with flickering random dots (Table 2 gives 4 dots, outside this segment). Output at Frame 15: the dot directions are inhibited and the dots move with the grating.

Spotted barber pole (Figure 11C, p. 19). Input: the same grating with coherently downward dots (Table 2, outside this segment). Output at Frame 15: grating and dots move downward.

Each simulation is a grid of positions with eight direction cells per position. The text does not state the integration method, step size or frame-time mapping on these pages.

## Claims, predictions, limits

Claims. A feature-tracking signal from a terminator can veto ambiguous interior signals, and the vector average is the model's output in the absence of feature signals (p. 5). The aperture problem is solved by an MT-MST feedback loop that propagates a winning direction (p. 15). The model extracts feature-tracking signals without explicit feature detection or matching (p. 11). The visual system gives motion signals from intrinsic terminators preferential treatment over those from extrinsic terminators (p. 5).

Predictions stated on these pages. Cooling ventral MST should prevent MT cells from showing motion capture in the aperture-ambiguous interiors of moving objects (p. 16). A directional attentional prime can reorganize preattentive motion capture (p. 16). MST-to-MT feedback is predicted to carry out ART matching, which is predicted to help stabilize learning (p. 16). Inhibition of the MT-to-MST bottom-up adaptive weights can prevent directional MST cells from forming, and inhibition of the MST-to-MT weights can destabilize learning in the bottom-up weights (p. 16; restated on p. 42). A layer-6 pathway from ventral MST to MT, followed by an MT layer-6-to-4 on-centre off-surround, is predicted (p. 16).

Limits stated by the authors. The figure-ground separation of FACADE is assumed, not computed, and is described as a model input (pp. 7 and 9). The authors say they simplify the figure-ground stage to make the simulations tractable (p. 6).

## Relations

Builds on: Chey, Grossberg and Mingolla (1997, 1998), the Motion BCS; Grossberg (1991) and Francis and Grossberg (1996), Baloch and Grossberg (1997) for the V2-to-MT formotion interaction; Grossberg (1994, 1997), Grossberg and Kelly (1999), Grossberg and McLoughlin (1997), Grossberg and Pessoa (1998), Kelly and Grossberg (2001) for FACADE; Grossberg and Mingolla (1985) and von der Heydt, Peterhans and Baumgartner (1984) for bipole cells; Grossberg, Mingolla and Ross (1997) and Grossberg and Raizada (2000) for the bipole implementation; Carpenter and Grossberg (1987) for ART; Viswanathan, Grossberg and Mingolla (1999) for an earlier version.

Contrasts with: Wallach (1935); Marr and Ullman (1981); Adelson and Movshon (1982) (IOC); Ferrera and Wilson (1990, 1991) (Type II plaids); Rubin and Hochstein (1993) and Mingolla, Todd and Norman (1992) (vector-average data); Lorenceau and Shiffrar (1992) (grouping prevented by feature signals); Nakayama, Shimojo and Silverman (1989) (intrinsic and extrinsic terminators); Bregman (1981) and Kanizsa (1979) (displays); Reichardt (1961), van Santen and Sperling (1985) (correlational models and correspondence problem); Ramachandran and Inada (1985) and Shiffrar, Li and Lorenceau (1995) (the illusions simulated in Section 3); Hildreth (1984) and Nakayama and Silverman (1988a, 1988b) (terminators as features).

Other cited work: Enroth-Cugell and Robson (1966) and Hochstein and Shapley (1976a, 1976b) (Y cells); Albright (1984) and Albright, Desimone and Gross (1984) (opponent inhibition); Tanaka, Sugita, Moriya and Saito (1993) (ventral MST); Cavanagh (1992); Treue and Maunsell (1996); O'Craven et al. (1997); Groner, Hofer and Groner (1986); Sekuler and Ball (1977); Stelmach, Herdman and McNeil (1994); Grossberg (1980, 1999b) (ART stability).

## Forward and backward references

Figure 4, the macrocircuit, is first named on p. 7, where its caption is printed. It is cited again on p. 15 for the top-down matching region around the MST cell.

The symbol I_ij does not appear on pp. 1 to 19. The per-frame FACADE boundaries that serve as the model input are described on p. 7, and Section 5.1 defines them as I_ij (full_text line 531). No equation for it is in pages 1 to 19. Section 5.1 says FACADE computes it per frame.

The layer-6 attentional prediction on p. 16 is restated in Section 4.4 (full_text line 518), which is outside this segment.

The MST same-direction boost is described on p. 15 as excitation of MT cells tuned to the winning direction. Section 5.5.1 (full_text line 637) says the MST competition boosts MT cells through Equation (A15). Equation (A15) is in the Appendix, outside this segment, and the note on it is in the existing whole-document note.

The chopsticks and translating-square simulations, and the attention window, are later in the paper. They do not appear on pages 1 to 19.

## Page log

page_view: p. 1 — title page: title, authors, Boston University affiliation, January 2000 and revised March 2001 dates, Technical Report CAS/CNS-2000-004, correspondence, keywords, footnotes on funding and acknowledgments. No equation, parameter or figure.
page_view: p. 2 — abstract. No equation, parameter or figure.
page_view: p. 3 — Section 1 Introduction; Figure 1, four numbered pathways (V1-V2, V2-MT, MT-MST, V1-MT); start of 1.1.
page_view: p. 4 — Figure 2, Type II plaid schematic; Section 2 IOC; Section 3 feature tracking; the Ferrera and Wilson and Rubin and Hochstein passages.
page_view: p. 5 — end of 1.1; Figure 3, intrinsic and extrinsic terminator schematic (caption is the Type II plaid caption); start of 1.2.
page_view: p. 6 — 1.2 continued: FACADE figure-ground, Grossberg 1991 form-motion interaction, Motion BCS. No equation, parameter or figure.
page_view: p. 7 — Section 2 opening; 2.1 start; Figure 4 macrocircuit, Levels 1 to 6, captioned "Extrinsic vs. intrinsic terminators".
page_view: p. 8 — Figure 5, T-junction schematic with visible and invisible occluders; 2.1 bipole-cell text.
page_view: p. 9 — Figure 6, bipole-cell and end-gap schematic (A, B, C); Figure 7, FACADE far-depth boundaries (visible and invisible); 2.1 end.
page_view: p. 10 — Figure 8, 1D transient-cell network over two frames (A and B); start of 2.2 with the three design principles.
page_view: p. 11 — end of 2.2 (Frame 1 and Frame 2 walkthrough); 2.3 Level 3; 2.4 start. No figure, no equation.
page_view: p. 12 — Figure 9, panels A (directional transients, with inset) and B (short-range filter), Frame no. 10. The caption is on p. 14.
page_view: p. 13 — Figure 9, panels C (competition) and D (MT), Frame no. 10. No text.
page_view: p. 14 — Figure 9, panel E (MST output) and caption; end of 2.4 ("curves for each scale"); start of 2.5 with Levels 5 and 6 introduction.
page_view: p. 15 — 2.5 continued: long-range filter, MT directional cells, feedback winner-take-all, motion capture mechanism. No figure.
page_view: p. 16 — 2.5 end: attention and ART matching, neural data, predictions (cooling ventral MST, layer-6 pathway); Section 3 heading; 3.1 start. No figure.
page_view: p. 17 — end of 3.1 (horizontal aperture argument); Figure 10, panels A to F (input sequence and perceived output for classic barber pole, motion capture, spotted barber pole); 3.2 start.
page_view: p. 18 — Figure 11, panels A (classic barber pole MST output) and B (motion capture MST output), Frame no. 15; caption continues on p. 19.
page_view: p. 19 — Figure 11, panel C (spotted barber pole MST output), Frame no. 15, 60 by 30 grid with 14 columns cropped; caption; end of 3.2; 3.3 Spotted Barber Pole text.

## Segment check

Counted: 0 numbered or displayed equations on pp. 1 to 19 (the only symbol is inline delta t on p. 4); 0 parameter tables; 0 numeric constants; 11 figures (Figures 1 to 11) with panels 9A to 9E, 10A to 10F and 11A to 11C; printed section headings 1, 1.1, 1.2, 2, 2.1 to 2.5, 3, 3.1 to 3.3.

Added: nothing. The note already had a row or line for each counted item.

Corrected: Claims, p. 5. "Intrinsic terminators give stronger feature signals than extrinsic ones" changed to "The visual system gives motion signals from intrinsic terminators preferential treatment over those from extrinsic terminators." The text states preferential treatment, not a stronger signal.

Corrected in the merge check: Predictions, p. 16. "should reorganize", "should carry out ART matching" and "should prevent" / "should destabilize" for the MT-to-MST and MST-to-MT weights become "can reorganize", "is predicted to carry out", "can prevent" and "can destabilize", as the page reads.

Checked against page images: p. 4 (Figure 2, Type II plaid schematic; the IOC text and delta t), p. 7 (Figure 4, six-level macrocircuit; caption "Extrinsic vs. intrinsic terminators"), p. 17 (Figure 10, panels A to F with the INPUT SEQUENCE and PERCEIVED OUTPUT columns), p. 18 (Figure 11A and 11B, Frame no. 15), p. 19 (Figure 11C, 60 by 30 grid, 14 columns cropped). All match the note. Text-layer checks on the remaining items (Figures 1, 3, 5 to 9, and the Section 1 to 3 claims and predictions) matched the page text; page images for pp. 1 to 3, 5, 6, 8 to 16 and 18 were rendered but not each viewed.

Page log: lines for pp. 1 to 19 are all present; no page was missing.
