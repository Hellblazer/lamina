# Segment 1 of 3: Grossberg, Conscious Mind Resonant Brain, ch. 16 "Learning Maps to Navigate Space", PDF pp. 1-16 (printed pp. 572-587)

## Scope

PDF pages 1 to 16, printed pages 572 to 587. The segment covers the chapter opening and the case for grid and place cells as the answer to how small cells represent large spaces (pp. 1-4), the SOVEREIGN navigation controller and the synthesis introduction (pp. 4-7), the hierarchy of self-organizing maps (SOMs) in GridPlaceMap (pp. 7-9), and the trigonometry of stripe-cell coactivation that yields hexagonal grid cells, with the GRIDSmap simulations (pp. 9-15). Page 16 stops mid-column in the text layer at "initiated during"; the column continues on p. 17, which is segment 2. No bibliography page is in this segment.

Printed headings, with pages:
- How do we know where we are in space? (p. 1)
- Place cells and the hippocampus as a cognitive map (p. 2)
- Why are grid cells so remarkable? (side box, p. 3)
- An emerging unified theory of how grid cells and place cells are learned (p. 4)
- SOVEREIGN: Balancing reactive and planned behaviors during spatial navigation (p. 4)
- Homologous circuits for looking/reaching and spatial navigation (run-in, p. 6)
- Learning a labeled graph of angles and distances during route navigation (run-in, p. 6)
- Grid cells and place cells are spatial categories in a hierarchy of self-organizing maps (p. 7)
- Spatial navigation uses a self-stabilizing ART spatial category learning system (p. 8)
- How do grid cells and place cells arise through development and learning? (p. 8)
- Why are there hexagonal grid cell receptive fields? The trigonometry of spatial navigation (p. 9)
- Converting angular and linear velocity into a representation of position: Stripe cells (p. 10)
- GRIDSmap: From stripe cells to grid cells (p. 12)
- How do hippocampal place cells learn to represent much larger spaces than grid cells can? (run-in, p. 14)
- The trigonometry of space revisited: Coding the most frequent and energetic coactivations (p. 15)
- A hierarchy of identical SOMs for coordinated learning of grid cells and place cells (run-in, p. 16)
- Place cell learning without grid cells: Why are grid cells needed? (run-in, p. 16)

## Content by section

Opening, pp. 1-3. Grossberg frames the question as how brains represent space, citing Euclid, the non-Euclidean geometries and Riemann. He recalls Tolman (1948), O'Keefe and Dostrovsky (1971) on place cells, and Wilson and McNaughton (1993) on 18 place-cell fields. He notes O'Keefe's 2014 Nobel prize and says place cells need a mechanistic account of how they are learned. He poses the question as "How do little nerve cells learn to represent big spaces?"

Grid cells, pp. 2-4. The discovery of grid cells by Hafting et al. (2005) is presented as the missing link. Moser, Kropff and Moser (2008) supply the place- and grid-cell recordings. Place cells receive visual and path-integration inputs; the chapter focuses on path integration only, and the visual-plus-path-integration combination is left open (Chen et al., 2013; Etienne, Maurer and Seguinot, 1996; Gothard, Skaggs and McNaughton, 1996). Grossberg introduces "neural relativity" (space and time are one) and cites Buzsaki and Tingley (2018) for the claim that the hippocampus is blind to the modality of its inputs.

SOVEREIGN, pp. 4-7. Gnadt and Grossberg (2008) is summarized in one paragraph as a model of self-organizing navigation control. Its target position vector (T) and present position vector (P) are subtracted to form a difference vector (D), and a volitional GO signal scales D into movement (cited as Figure 15.35 for gaits). The pages do not say which input supplies T or P. Routes are learned as a labeled graph of turn angles and straight distances; Warren et al. (2017) supports this with human virtual-reality data. Social place cells in observing bats (Omer et al., 2018; Schafer and Schiller, 2018, 2020) are noted.

Introduction to the grid and place model, pp. 6-9. The text states that the GridPlaceCell model was published with Pilly in 2012-2014, and that its design properties are summarized here first. Two properties are stated. (a) One SOM learning law is used for both grid and place cells (Chapter 5, Figs 5.10-5.18). (b) Path-integration inputs are represented as linear and angular velocity by the same ring-attractor circuit. The text says the ART top-down attentive matching from CA1 to MEC stabilizes learned grid and place cells, so the system is "an ART spatial category learning system" (p. 8); it also ties this to fast gamma during a good match and slower beta during a sufficiently bad mismatch (ART Matching Rule, Fig 1.25; Berke et al., 2008). The text says the same mechanism can account for the dorsoventral spacing gradient, and claims the spatial and temporal gradients are homologous through lateral entorhinal cortex (LEC). It rejects oscillatory-interference and continuous-attractor models of grid cells on conceptual and explanatory grounds (no citation given in these pages beyond Burgess, 2008, p. 11).

Trigonometry of hexagonal grids, pp. 9-10. Mhatre, Gorchetchnikov and Grossberg (2012) is cited as the source of the trigonometric result. Stripe cells fire each time the animal moves a fixed distance l in a preferred direction. Two stripe cells coactivate when both have covered multiples of l. The most frequent coactivations occur for orientations 60 degrees apart (n = +/-1, m = +/-2), and these positions lie on a hexagonal grid. Equations (1) to (4) are on p. 10 and are listed below.

Stripe cells, pp. 10-11. Stripe cells are predicted to lie in EC layer III and to feed grid cells in layer II. Each is a one-dimensional ring attractor (Fig 16.7, citing Mhatre et al., 2012): the activity bump moves with linear velocity projected onto the cell's preferred direction, and the ring's closure gives spatial period l. Head direction signals set the direction of integration. Experimental evidence for stripe-like cells is cited as Sargolini et al. (2006) and Krupic, Burgess and O'Keefe (2012); band cells (Burgess, 2008) are said to share the one-dimensional firing symmetry but to be modeled by oscillatory interference (Fig 16.8).

GRIDSmap, pp. 12-14. The model (Himanshu Mhatre, Gorchetchnikov, Grossberg) takes real rat trajectories from the Moser lab, converts them to angular and linear velocity and then to stripe-cell activity, and drives one SOM (Figs 16.9, 16.10). Grid cells develop with orientations that align over trials (Figs 16.11, 16.12). The text argues that the design needs stripe cells whose orientations differ by 60 degrees (Fig 16.14), and that a 45-degree separation gives a rectangular grid in the oscillatory-interference model but not in GRIDSmap (Fig 16.15). Fig 16.13 shows hexagonal grids for separations of 7, 10, 15, 20 and random degrees. The text says the second SOM from grid cells to place cells was not simulated in GRIDSmap but was simulated by Gorchetchnikov and Grossberg (2007) (Fig 16.16).

Place cells from grid cells, pp. 14-15. Place-cell fields learned from several grid scales have a spatial period equal to the least common multiple (LCM) of the grid scales (Fig 16.16). The text gives the LCM table (see Parameters). Gorchetchnikov and Grossberg (2007) is the source of the model in Fig 16.16. The text says the GridPlaceMap model (Pilly and Grossberg, 2012) finally simulated the full SOM hierarchy.

Coactivation frequency and energy, pp. 15-16. The text argues that a SOM learns the most frequent and most energetic input combinations (Fig 16.17). Pairs of stripe cells 90 degrees apart coactivate 25 times in a 100 by 100 cm environment with 20 cm spacing, each time summing two inputs. Triplets 60 degrees apart coactivate 23 times, summing three inputs. The text gives (25 x 2) < (23 x 3), so hexagonal grids win. The page 16 column ends with the claim that some place cells may occur before vigorous grid-cell development (the question of place cells without grid cells, continued on p. 17).

Stated claims on these pages (authors' claims, not verified here): the trigonometric result holds independently of how stripe cells are built (p. 9); stripe cells are predicted to exist in EC layer III (p. 10); grid fields in GRIDSmap do not need exactly 60-degree stripe orientations, because the SOM learns the hexagonal constraint (pp. 13-14); oscillatory-interference and continuous-attractor models fail to explain how grid fields are learned (pp. 8-9, 13).

## Architecture and mechanisms

- Path integration: linear and angular velocity from the animal's movement (pp. 8, 10).
- Head direction signal: computes the direction of movement, which sets the direction in which stripe cells integrate (p. 11). The ring attractors of Fig 16.7 are the stripe-cell circuit (p. 11). Fig 16.10 takes angular head velocity and linear velocity signals as inputs (p. 12).
- Stripe cells: one-dimensional ring attractors, each with a preferred direction, spatial period l and phase; predicted in EC layer III (p. 10-11, Fig 16.7).
- Grid cells: category cells of the first SOM, layer II of MEC, learned from stripe cells (pp. 9-13, Figs 16.5, 16.9).
- Place cells: category cells of the second SOM, learned from grid cells of multiple scales (pp. 14-16, Figs 16.5, 16.16).
- SOM mechanism: recurrent lateral inhibitory competition that picks the most active cell or a few (pp. 7-8); the winner's afferent weights learn a normalized time-average of their inputs (pp. 7-8, 16). The pages do not state shunting dynamics; on-center off-surround wording appears only in the Fig 16.16 box (p. 15), which describes the 2007 model.
- ART top-down attentive matching from CA1 to MEC stabilizes learning (p. 8; Fig 1.25 ART Matching Rule, cited as the source).
- Gamma and beta oscillations during good and bad matches (p. 8).
- Band cells (Burgess, 2008) and the oscillatory-interference model (p. 11, Fig 16.8): contrasted, not adopted.
- Dorsoventral gradient of grid scale along MEC (p. 4, 7): attributed to the spectrum of cell sizes in the model (fully developed later; see forward references).
- Cholinergic effects: not in these pages. Septal effects: p. 8 says inactivating the medial septum may have adverse effects on grid cell firing; no values are given.
- Schematic of the hippocampal circuit: EC layers II, III, V/VI, DG, CA3, CA1 (Fig 16.4, p. 7).

## Equations

Rows are the displayed equations on pp. 1-16. Equations (1) to (4) are numbered in the printed text on p. 10. The rest are displays inside the Figure 16.6 diagram on p. 10. Page 10 was read at 200 dpi.

| Label as printed | What it defines | Equation transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| display in Figure 16.6 | distance moved along direction 0 | d_0 = distance moved along 0 deg | d_0 | 10 |
| display in Figure 16.6 | stripe coactivation along 0 | d_0 = ml | d_0, m, l | 10 |
| display in Figure 16.6 | relative displacement along theta, same as (1) | d_theta = d_0 cos(theta) | d_theta, d_0, theta | 10 |
| display in Figure 16.6 | coactivation along theta | d_theta = nl | d_theta, n, l | 10 |
| display in Figure 16.6 | coactivation constraint, same as (2) | nl = ml cos(theta) | n, m, l, theta | 10 |
| display in Figure 16.6 | ratio form, same as (3) | cos(theta) = n/m | theta, n, m | 10 |
| (1) | relative distance along theta from distance d_0 along 0 | d_theta = d_0 cos(theta) | d_theta, d_0, theta | 10 |
| (2) | coactivation condition | nl = ml cos(theta) | n, m, l, theta | 10 |
| (3) | reduction of (2) | cos(theta) = n/m | theta, n, m | 10 |
| (4) | smallest coactivation case (n = +/-1, m = +/-2) | cos(theta) = +/-1/2, or theta = +/-60 deg +/-180 deg | theta | 10 |

The annotation inside the Figure 16.6 red box reads "5a cos(theta) = 4a" (a printed example for n = 4, m = 5). Page 10, text: n = 4, m = 5 gives cos(theta) = 4/5 (not restated as an equation). The Figure 16.17 panel on p. 16 carries one more displayed line, "25 x 2 = 50 < 69 = 23 x 3" (the text gives (25 x 2) < (23 x 3)). No other displayed equations appear on pp. 1-16; the chapter's SOM and shunting equations begin on p. 22 (outside this segment, in segment 2 or 3).

## Parameters

Values printed on pp. 1-16 (symbol or description, value, units, page, where used):
- Stripe-cell spacing in simulations: 20 cm, the smallest in the simulations (p. 16; used in the 100 x 100 cm example).
- Environment in the 100 x 100 cm example: 100 cm by 100 cm (p. 16).
- Coactivation points, 90-degree pairs: 25 each, two inputs summed (p. 16, Fig 16.17c).
- Coactivation points, 60-degree triplets: 23 each, three inputs summed (p. 16, Fig 16.17d).
- Mean length of piecewise-linear segments in the rat trajectory: 0.88 cm (p. 16; compared with the 20 cm spacing).
- Stripe orientation separations in Fig 16.13: 7, 10, 15, 20 degrees, and random (p. 14).
- Stripe orientation separations in Figs 16.14 and 16.15: 60 degrees and 45 degrees (pp. 14, 15).
- Learning trials shown in Fig 16.12: 1, 3, 5, 7, 25, 50, 75, 100 (p. 13, caption).
- Learning trials shown in Fig 16.13 (random panel, text): 4, 7, 12, 20 (p. 14).
- Scale bar in Fig 16.11: 0.5 m (p. 13).
- Grid scales in the Fig 16.16 LCM table: 40, 50, 60 cm (place scale 6 m); 50, 60, 70 cm (21 m); 41, 53, 59 cm (1.282 km). Printed as "Least Common Multiple" arithmetic, not as simulation inputs (p. 15).
- "Our simulations" rows in the Fig 16.16 table: grid scales 40 and 50 cm (place scale 2 m); 44 and 52 cm (place scale 5.72 m) (p. 15). Labelled as the authors' runs.
- Fig 16.16 model: three populations of five grid cells each, with three scales (p. 15, caption).
- Brain rhythms (text, p. 5): theta 6-12 Hz; sharp-wave ripples 150-250 Hz; spindles 12-18 Hz; delta waves printed as "104 Hz" (the text and the page image both read this way; it is likely a misprint for 1-4 Hz, and is recorded here as printed); slow oscillations 0.1-4 Hz.
- Stripe-cell firing-period symbol l, and integers n and m: symbols only (p. 10).
- Chapter-level and SOM constants (A, B, C, gamma, eta, lambda, mu) do not appear on pp. 1-16.

## Figures and tables

- Fig 16.1 (p. 2): O'Keefe and Dostrovsky (1971) chamber and place-cell recording. Data, as cited.
- Fig 16.2 (p. 3): Wilson and McNaughton (1993), 18 place-cell receptive fields. Data.
- Fig 16.3 (p. 4): Moser, Kropff and Moser (2008), place cell (a) and grid cell (b) recordings. Data.
- Fig 16.4 (p. 7): cross-section of the hippocampus and EC inputs (layers II, III, V/VI, DG, CA1, CA3). Schematic.
- Fig 16.5 (p. 9): GridPlaceMap macrocircuit. Schematic.
- Fig 16.6 (p. 10): trigonometry of stripe-cell coactivation, with a displayed example (n = 4, m = 5). Schematic and worked trigonometry.
- Fig 16.7 (p. 11): stripe-cell ring attractor (Mhatre et al., 2012). Schematic.
- Fig 16.8 (p. 11): evidence for stripe-like cells: Sargolini et al. (2006), Krupic, Burgess and O'Keefe (2012); band cells (Burgess, 2008). Data, with interference-model schematic.
- Fig 16.9 (p. 12): GRIDSmap schematic with Moser-lab virtual rat. Schematic.
- Fig 16.10 (p. 12): GRIDSmap embedded in the larger path-integration-to-place-cell pathway. Schematic.
- Fig 16.11 (p. 13): GRIDSmap simulation, grid fields with multiple phases per scale. Simulation (inputs: real rat trajectories; output: spatial rate maps).
- Fig 16.12 (p. 13): GRIDSmap simulation, development of grid fields over trials 1 to 100. Simulation.
- Fig 16.13 (p. 14): GRIDSmap simulation, grid development for stripe separations 7, 10, 15, 20 and random degrees. Simulation.
- Fig 16.14 (p. 14): superposition of three stripe fields 60 degrees apart, giving a hexagonal grid. Schematic.
- Fig 16.15 (p. 15): superposition of stripe fields 45 degrees apart, giving a rectangular grid in the oscillatory-interference model. Schematic.
- Fig 16.16 (p. 15): LCM table and schematic of the Gorchetchnikov and Grossberg (2007) place-cell model; the "Our simulations" rows are attributed to the authors. Schematic plus arithmetic.
- Fig 16.17 (p. 16): two-by-two panel comparing 90-degree and 60-degree stripe pairs and triplets, with 25 and 23 coactivation counts and the energy comparison; panels (c) and (d) show grid patterns in a 2D environment. Analysis and simulated patterns (source labelled Pilly and Grossberg, 2012).

## Simulations

1. GRIDSmap learning run (Figs 16.9 to 16.12, pp. 12-13). Input: real rat trajectories from the Moser lab, converted to angular and linear velocity, then to stripe-cell activity. Protocol: learning over trials 1 to 100 in one SOM. Reported: grid fields with multiple phases per scale (Fig 16.11), structure by trial 3, orientation alignment over trials (Fig 16.12). Parameter values are not printed on these pages (see segment 2 for the Spectral Spacing settings on p. 21).
2. GRIDSmap stripe-separation sweep (Fig 16.13, p. 14). Input: stripe-cell orientations separated by 7, 10, 15, 20 degrees and random. Reported: hexagonal grids develop in each case; trials 4, 7, 12, 20 in the random case (text).

Fig 16.17 is mainly an analysis of coactivation counts; panels c and d also show 2D grid patterns, labelled Pilly and Grossberg (2012). Fig 16.16 reports the 2007 model's LCM analysis, not a run in this text.

## Claims, predictions, limits

Stated by the authors on pp. 1-16:
- Hexagonal grid fields follow from the trigonometry of stripe-cell coactivation at 60-degree separation (pp. 9-10).
- A SOM learns the most frequent and most energetic coactivations, so the hexagonal pattern wins over rectangular (pp. 15-16).
- Stripe cells are predicted in EC layer III and drive layer II grid cells (p. 10).
- The same SOM laws learn grid and place cells (p. 16).
- Place cells learn spatial scales equal to the LCM of their grid inputs (p. 15).
- ART top-down attentive matching stabilizes grid and place learning, making the system an ART spatial category learning system (p. 8).
- Oscillatory-interference and continuous-attractor models are conceptually and explanatorily deficient (pp. 8-9, 13).
- Place cells may occur before vigorous grid development (p. 16, continued on p. 17).

Limits stated: the rat trajectory segments average 0.88 cm, far shorter than the 20 cm stripe spacing (p. 16); the GRIDSmap model does not use a second SOM (p. 14); the visual and path-integration combination is left open (p. 4).

## Relations

- Builds on Mhatre, Gorchetchnikov and Grossberg (2012): the trigonometry and stripe cells (pp. 9-10).
- Builds on Pilly and Grossberg (2012, 2013a, 2013b, 2014) and Grossberg and Pilly (2012, 2014): GridPlaceCell and GridPlaceMap (pp. 4, 7, 15).
- Builds on Gnadt and Grossberg (2008): SOVEREIGN (pp. 4-6).
- Builds on Gorchetchnikov and Grossberg (2007): grid-to-place SOM (p. 14-15, Fig 16.16).
- Extends the ART match and reset framework from earlier chapters (p. 8, Fig 1.25; Chapter 5).
- Contrasts with the oscillatory-interference model (Burgess, 2008; band cells) and continuous-attractor models (pp. 8, 11, 13, 15).
- Cites Warren et al. (2017) for human support of the labeled-graph route model (p. 6).
- Cites Berke et al. (2008) for the beta inverted-U during place learning (p. 8).
- Cites earlier place-cell SOM and Gaussian models: Molter and Yamaguchi (2008), Rolls, Stringer and Elliot (2006), Savelli and Knierim (2010) (p. 7).
- Cites grid-cell and place-cell data: Hafting et al. (2005), Brun et al. (2008), Sargolini et al. (2006), Stensola et al. (2012), Krupic, Burgess and O'Keefe (2012), Royer and Pare (2003), McNaughton et al. (2006), O'Keefe and Burgess (2005), O'Keefe and Nadel (1978), Tolman (1948), O'Keefe and Dostrovsky (1971), Wilson and McNaughton (1993), Moser, Kropff and Moser (2008), Buzsaki and Tingley (2018), Buzsaki (2015), Jones and Wilson (2005), Olafsdottir, Bush and Barry (2017), Zielinski, Tang and Jadhav (2020), Omer et al. (2018), Schafer and Schiller (2018, 2020), Chen et al. (2013), Etienne, Maurer and Seguinot (1996), Gothard, Skaggs and McNaughton (1996).
- Other chapters cited: Chapter 1 (Fig 1.25 ART Matching Rule); Chapter 5 (Figs 5.10-5.19, SOM and START); Chapters 3-6, 8 (Figs 8.57-8.62, decision-making), 10 (stability-plasticity), 12 (TELOS and lisTELOS, Figs 12.2, 12.15, 12.46, 12.47, VITE, DIRECT, DIVA), 14 (prefrontal cortex), 15 (Figs 15.2, 15.35).

## Forward and backward references

- Symbols and figures defined later: Spectral Spacing and the rate-gradient model start at full_text line 460 ("From Spectral Timing to Spectral Spacing"), and Fig 16.18 is mentioned in the text on p. 16 (column 2, "Figure 16.18 shows a simulation"), not on p. 17; Fig 16.19 (dorsal and ventral scales data) is at line 445.
- Backward to earlier chapters: ART Matching Rule (Fig 1.25), SOM laws (Chapter 5), masking field (Figs 12.46, 12.47), TELOS and lisTELOS (Chapter 12).
- Later parts are said to depend on this segment: the SOM-hierarchy learning of place cells from grid cells (p. 16) and the stripe-cell coactivation trigonometry (pp. 9-10) are the base for the Spectral Spacing and dorsoventral-gradient material that follows.

## Page log

page_view: p. 1 — chapter title, opening question on maps and geometry; no figures.
page_view: p. 2 — opening section on place cells, Fig 16.1 (O'Keefe and Dostrovsky 1971) and text.
page_view: p. 3 — Fig 16.2 (18 place-cell fields, Wilson and McNaughton 1993) and text.
page_view: p. 4 — Fig 16.3 (Moser, Kropff and Moser 2008) and text; SOVEREIGN heading.
page_view: p. 5 — SOVEREIGN text, cited brain rhythms (theta, ripples, spindles, delta, slow oscillations); no figures.
page_view: p. 6 — text on homologous circuits and labeled graph; no figures.
page_view: p. 7 — Fig 16.4 (hippocampal cross-section schematic) and text on grid/place SOM hierarchy.
page_view: p. 8 — text: ART spatial category system, SOM learning, GridPlaceMap; no figures.
page_view: p. 9 — Fig 16.5 (GridPlaceMap macrocircuit schematic) and trigonometry text.
page_view: p. 10 — Fig 16.6 (trigonometry diagram with displays) and equations (1) to (4); read at 200 dpi.
page_view: p. 11 — Fig 16.7 (stripe-cell ring attractor schematic) and Fig 16.8 (stripe-cell evidence and band cells).
page_view: p. 12 — Fig 16.9 (GRIDSmap schematic) and Fig 16.10 (embedded GRIDSmap pathway).
page_view: p. 13 — Fig 16.11 (GRIDSmap grid fields) and Fig 16.12 (development over trials 1 to 100).
page_view: p. 14 — Fig 16.13 (stripe separations 7, 10, 15, 20, random) and Fig 16.14 (60-degree superposition).
page_view: p. 15 — Fig 16.15 (45-degree rectangular grid) and Fig 16.16 (LCM table and place-cell model).
page_view: p. 16 — Fig 16.17 (90 vs 60 degree coactivation analysis), text on the SOM hierarchy; page ends mid-column.

Bibliography pages in this segment: none.

## Segment check

Counted: displayed equations on pp. 1-16 are the four numbered equations (1)-(4) and the Figure 16.6 displays on p. 10 (checked on the page image), plus the p. 16 arithmetic line in Figure 16.17. Parameter tables: the Figure 16.16 LCM table and "Our simulations" rows on p. 15. Figures with captions: 16.1 to 16.17 each have a figure reference in the text.

The p. 16 line "25 x 2 = 50 < 69 = 23 x 3" is recorded in the Equations paragraph, not as a table row. Corrected: the Fig 16.18 forward reference is on p. 16, not p. 17 (old: "p. 17 region"; new: text mention on p. 16).

Checked against the page image (17 items): equation rows (1)-(4) and the six Figure 16.6 displays plus the red-box annotation "5a cos(theta) = 4a" (p. 10); LCM table rows 40/50/60 cm = 6 m, 50/60/70 cm = 21 m, 41/53/59 cm = 1.282 km; "Our simulations" 40/50 cm = 2 m and 44/52 cm = 5.72 m (p. 15); Figure 16.15 and 16.16 captions (p. 15); Figure 16.17 panels (c) max frequency and (d) max energy, labelled Pilly and Grossberg 2012 (p. 16). No value in these items was wrong.

Not checked by image: the "104 Hz" delta-wave reading on p. 5 (the text layer reads it; the note's statement that the page image reads it so was not verified here); pp. 13 and 14 figure captions, which were rendered but not viewed; the full_text line numbers in the forward-reference bullet.

Page log: a line exists for each of pp. 1-16. No page was missing, so none was added.
