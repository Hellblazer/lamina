# Segment 2 of 4, PDF pp. 18-34. Fazl, Grossberg & Mingolla, ARTSCAN (tumbler 1.12.392)

## Scope

PDF pages 18 to 34 (printed pages 18 to 34). No bibliography, no numbered equations and no parameter table fall in this range. The equations are on pp. 42-53 and the references on pp. 56-68, both outside this segment.

Section headings as printed, with pages:
- 7. Model Description (p. 18)
- 7.1 Boundary and Surface Processing (p. 20)
- 7.2 WHERE Stream (p. 23), with run-in headings Retinotopic Surfaces and Head-centric Shrouds (p. 23), Object Category Reset (p. 25), A Unified Explanation of How Attention Moves, Engages, and Disengages (p. 25), Eye Movements to the Attended Surface Hotspots (p. 25)
- 7.3 WHAT Stream (p. 26), with run-in headings Learning of View Categories, Learning of Object Categories, Accumulation of View-based Evidence by Object Integrators (p. 26), Name Neurons and Supervised Learning, Two Modes of Object Category Reset, Resolution of Predictive Conflicts, Name Priming Leads to Greater Compression During Supervised Learning (pp. 28-29)
- 8. Simulation Results (p. 29)
- 8.1 Simulations of Spatial and Object Attention Psychophysical Data (p. 29)
- 8.2 Learning View-Invariant Object Categories in a Letter-filled Scene (p. 33), with run-in Training and Testing (p. 33)

This part of the paper describes ARTSCAN in three parts. Section 7 gives the macrocircuit (Figures 6 and 7) and then the three components: boundary and surface processing (7.1), the Where stream that forms head-centric attentional shrouds and drives eye movements (7.2), and the What stream that learns view categories, object categories and names (7.3). Section 8 then runs two simulations: reaction times for object-based attention shifts, compared with Brown and Denney (2007) data (8.1), and learning of view-invariant letter categories from a scene under different supervision levels (8.2).

## Content by section

**Model Description (p. 18).** States that ARTSCAN has three components: boundary and surface processing, the What stream and the Where stream. Each stage is a network of neurons whose membrane potentials change over time. The number beside each stage gives its order of input in a processing cycle. Figure 6 gives the macrocircuit.

**7.1 Boundary and Surface Processing (pp. 20-22).** The retina samples space-variantly, with high resolution at the fovea, through a log-polar transformation (Schwartz 1980, citing Daniel & Whitteridge 1961, Fischer 1973, Tootell, Silverman, Switkes & De Valois 1982, Van Essen, Newsome & Maunsell 1984). Figure 8 shows the sampling and the padding cells, which are dark grey and offset border sampling artifacts. The letter scene (Figure 9) has non-overlapping 2D letters at one depth. The model omits oriented simple cells, ocularity and disparity, which the authors say are modelled in FACADE articles. Polarity-sensitive LGN on and off cells are shunting, and polarity-insensitive cells are sums of rectified opposite-polarity signals. Boundaries gate diffusive surface filling-in. Filled-in surfaces give surface-contour output, which feeds back to the boundaries and strengthens closed boundaries. Figure 10 shows the boundary map of part of the scene without (a) and with (b) attentional surface-contour feedback. With feedback the foveated G boundary stands out from the peripheral letters, and it becomes the source of eye-movement commands.

**7.2 WHERE Stream (pp. 23-25).** Object surfaces are retinotopic. A gain field combines them with eye position to make a head-centric spatial attention map in parietal cortex (citing Andersen, Essick & Siegel 1985; Andersen & Mountcastle 1983; Deneve & Pouget 2003; Gancarz & Grossberg 1999; Pouget, Dayan & Zemel 2003; Pouget & Snyder 2000, who showed that gain-field neurons can build a head-centric map). The weights are said to be learned, and the paper uses their end product. Spatial attention neurons compete through on-centre off-surround interaction and select one winning shroud. The shroud feeds back through the gain field to the surfaces, which the authors call a resonant surface-shroud loop. Habituative transmitter gates on the attention inputs give inhibition of return: the shroud depletes its own gates until it collapses, and another surface can then form a shroud (Figure 11, a to h, a two-letter scene with an E and an inverted L). Category reset is a tonic population that the active shroud inhibits. When the shroud collapses, reset is released and clears the active object category, which gives a lag between successive shrouds. The authors describe engage, disengage and move in these terms (Posner 1980; Posner, Walker, Friedrich & Rafal 1984, 1987). The eye-movement map is a winner-take-all map over surface-contour output, gated by habituative transmitters, so the eye moves to successive hotspots on the attended surface (corners and intersections in the alphabet database).

**7.3 WHAT Stream (pp. 26-29).** Three layers are matched to areas: view categories to posterior IT (TEO or ITp, Pasupathy 2006), object categories to anterior IT (ITa, Tanaka 1997, 2000), and names to medial temporal and prefrontal areas (Rainer & Miller 2000; Ranganath 2006). View categories learn from attention-modulated, coarse-coded boundaries, with Fuzzy ARTMAP named in the text (Carpenter, Grossberg, Markuzon, Reynolds & Rosen 1992; the Appendix calls the same rule Fuzzy ART, see Uncertain in the existing note). Object category neurons take multiple view categories through associative learning. Object integrators accumulate evidence, because habituative gates turn sustained inputs into transient bursts, so the integrator counts views. Name neurons receive the integrator output and a teaching signal on supervised trials. Without supervision the model still links all views to one object neuron but gives it no name. Two reset routes exist: shroud collapse (Where stream), and mismatch reset when the current view mismatches the learned prototype (Carpenter & Grossberg 1987). Mismatch reset is excited by the teaching signal and inhibited by all name neurons. Figure 12 shows a two-neuron circuit with three view categories: V1 and V2 learn O1 at 0 to 0.05 s and 0.13 to 0.17 s, and V3 activates O2 and N2 from 0.19 s. Name conflict between N1 (teaching) and N2 (from Q2) splits the name activity below 0.5 by shunting, and mismatch reset becomes active after t = 0.20 s and resets the object layers. Name neurons prime object categories through top-down feedback, which the authors argue compresses view memory into fewer object neurons under supervision. This argument is not simulated as a separate result.

**8.1 Simulations of Spatial and Object Attention Psychophysical Data (pp. 29-33).** Posner's disengage, move and engage operations and Duncan (1984) object-based attention are the background. The trial types follow Egly, Driver & Rafal (1994): a valid cue, an invalid cue within the same bar, invalid to another bar, and invalid to a location outside the object. Brown and Denney (2007) found that inter-object and object-to-location shifts take longer than intra-object shifts. They also found the two between-object conditions to be nearly equal (369 ± 10 and 376 ± 9 ms, p > .87). ARTSCAN reproduces the ordering. The authors say the same parameters used for the letter database fit these data without change. The model's longer between-object times are attributed to the time a shroud needs to collapse. Figure 13 shows SC and EM traces for trial types a to l, and Figure 14 compares them with data. The simulated times are scaled so the valid trial matches the data (Figure 14c).

**8.2 Learning View-Invariant Object Categories in a Letter-filled Scene (pp. 33-34).** Ten letters (L F E H K D C O G Q, Impact font) are rotated from -45 to +45 degrees in 5-degree steps and expanded up to twice their size in 0.05 steps. That gives a 4000-item database (10 by 20 by 20). The training scene has 440 randomly chosen exemplars and the test scene 100, disjoint and non-overlapping. The model scans the scene spontaneously. For some letters a teaching signal gives the name, and for others learning is unsupervised. At test, learning and teaching are off, and name categories are read out. Figure 15 gives results for five supervision levels (100, 70, 50, 40, 30 percent), normal and no-reset. The text on p. 33 does not give the numerical results. Those are on p. 35, outside this segment.

## Architecture and mechanisms

Stages introduced or used on these pages (page of first mention in brackets):
- Log-polar transform from retina to V1, with padding cells at the vertical meridian (20, Figure 8).
- LGN polarity-sensitive on and off cells, shunting, contrast normalised (21).
- Polarity-insensitive complex-cell-like cells, sum of rectified opposite-polarity signals (21).
- Object boundary stage, fed by polarity-insensitive cells and surface-contour feedback (21-22).
- Surface filling-in, gated by boundary permeability, driven by on-centre polarity-sensitive input and top-down attention (22, 25).
- Surface contour output, shunting on-centre off-surround, feeding back to boundaries and to the eye-movement map (22, 25).
- Gain field from surface and eye position to head-centric spatial attention (23).
- Spatial attention neurons with recurrent on-centre off-surround interaction forming one shroud (23).
- Habituative transmitter gates on attention inputs (inhibition of return) (23, 25).
- Category reset, tonic, inhibited by the active shroud (25).
- Eye-movement map, winner-take-all over surface contour, with habituative gates (25).
- View categories, posterior IT (26).
- Object category and object integrator neurons, the integrator with habituative gating (26).
- Name category neurons with shunting centre-surround competition and a teaching input (28-29).
- Mismatch reset neuron, excited by teaching input and inhibited by name neurons (28).
- Vigilance raised by mismatch reset, to search for another view category (28).

Figure 7 gives the layered circuit (19) with variable names (S_i, N_i, Q_i, O_i, V_i, B_ij, Z_ij, x_ij, R_WHERE, R_WHAT, A_ij, A^I_ij, I_mnkl, P_ij, E_ij, C_ij, S_ij, W^NO, W^ON, W^VO, W^V, W^A, W^PI, y^A, y^E, y^O, E_i), and the legend marks fixed bidirectional, fixed excitatory, fixed inhibitory, adaptive and depleting-transmitter connections.

## Equations

No numbered or displayed equations fall on pp. 18-34. The table has no rows. The in-text equation references on these pages are listed under Forward and backward references.

## Parameters

Constants with a value on pp. 18-34. Units as printed.

| Symbol or item | Value | Units | Page | Used in |
|---|---|---|---|---|
| Letter visual size | about 10 deg x 10 deg | deg | 21 | Figure 9 scene |
| Rotation of each letter | -45 to +45 in 5 deg steps | deg | 33 | letter database |
| Expansion of each letter | up to 2 times size, in 0.05 steps | ratio | 33 | letter database |
| Letter database size | 4000 (10 letters x 20 rotations x 20 expansions) | items | 33 | training sampling |
| Training exemplars | 440 | items | 33 | training scene |
| Test exemplars | 100 | items | 33 | test scene |
| Letter luminance / background | 1 / 0 | a.u. | 33 | RT and letter scenes |
| Input display | 95 x 95 | pixels | 33 | RT simulation |
| Bar size | 57 x 16 | pixels | 33 | RT simulation |
| Bar border | 1 pixel, luminance 0.5 | pixels, a.u. | 33 | RT simulation |
| Cue | 2 pixels thick, luminance 1 | pixels, a.u. | 33 | RT simulation |
| Target | 16 x 3 pixels, luminance 1 | pixels, a.u. | 33 | RT simulation |
| Inter-stimulus interval, cue to target | 0.25 | s | 33 | RT simulation |
| RT summation window | 20 x 7 pixels | pixels | 33 | RT simulation |
| Name-output threshold | 0.5 | activity | 28 | name neurons, mismatch reset condition |
| Fixation timings, What-stream example | V1 0 to 0.05 s; V2 0.13 to 0.17 s; V3 from 0.19 s | s | 28 | Figure 12 |
| Mismatch-reset onset | after t = 0.20 | s | 28 | Figure 12 |
| Brown and Denney data | 369 ± 10 and 376 ± 9 ms, p > .87 | ms | 31 | reference data |

Values read from the bars of Figure 14 (approximate, unlabelled simulation axis): data about 325, 345, 369 and 376 ms. The simulation bars are about 26.5, 28.7, 30.7 and 31.0 (SC) and about 27.0, 29.1, 30.5 and 30.5 (EM), scaled to match the valid trial (page 32).

The text gives no time step, solver, or fitted value for these pages. The authors say the RT simulation used the letter-database parameters unchanged (31, 33).

## Figures and tables

- Figure 6, page 18: ARTSCAN macrocircuit. Schematic, with the order numbers of first activation for each module. Image viewed.
- Figure 7, page 19: model connections and variable names. Schematic.
- Figure 8, page 20: retina to V1 sampling (a) and V1 representation (b), with padding. Schematic.
- Figure 9, page 21: part of the letter scene. Stimulus.
- Figure 10, page 22: object-boundary activity without (a) and with (b) surface-contour feedback, on the log-polar map of the dashed scene part. Simulation output. Brightness only, no axes.
- Figure 11, page 24: Where stream on an E and inverted L scene: spatial attention map, habituative transmitter, three object-surface maps, surface-contour maps (a to h). Simulation output. No axes.
- Figure 12, page 27: What-stream circuit (a) and traces of V, O, Q, N, habituative transmitter and mismatch reset over 0 to 0.3 s (b to g). Simulation output. Y axes carry tick values but no axis titles.
- Figure 13, page 30: trial diagrams (a, d, g, j) with SC and EM traces against time for each. Simulation output.
- Figure 14, page 32: (a) Brown and Denney RT data, 300 to 380 ms; (b) SC and (c) EM simulated RTs. Data and simulation.
- Figure 15, page 34: (a) view-category count, (b) object-category count, (c) test accuracy, each against percent supervised trials (100, 70, 50, 40, 30), normal and no-reset. Simulation output. Bars read for the existing note's Uncertain section.

## Simulations

1. Figure 10, p. 22: object-boundary map of the dashed part of the Figure 9 scene, with and without surface-contour feedback from an attended surface. Input: that scene portion on the log-polar map. Reported: the foveated G boundary is far more active than peripheral letters after feedback. Protocol, timing and parameter changes are not given on this page.
2. Figure 11, p. 24: Where-stream shroud on a two-letter scene (E, inverted L). Input: that scene. Reported: the shroud forms on E, habituative gates deplete, the shroud collapses and moves to L, and saccade-target surface maps follow the corners of each letter. The text on pp. 23-25 gives no parameter values for this run; the equations it relies on are in Appendix 1, outside this segment.
3. Figure 12, p. 27 (and text pp. 28-29): What-stream circuit with three view categories, two objects and names. Input: fixations V1, V2, V3 in order, with teaching on N1. Reported: V1 and V2 learn O1, V3 activates O2 and N2, mismatch reset is active after 0.20 s and resets the object layers. Protocol: the circuit is simplified to two neurons per layer, with pre-learned V3 to O2 and N2.
4. Figures 13 and 14, pp. 30-32: RT simulation for valid, invalid-within, invalid-between and object-to-location trials. Input: 95 by 95 pixel display, bars 57 by 16 pixels, cue and target as in the parameter table above. Reported: times to threshold on the SC and EM maps, scaled so the valid trial matches the data. Ordering matches the data, and the two between-object conditions are similar. Parameters changed between trials: none reported.
5. Figure 15, p. 34 (protocol in text on pp. 33-34): letter learning on the 440 training exemplars, scored on 100 test exemplars, at five supervision levels, normal and no-reset. Reported on this page (bars, approximate): view neurons about 1000 to 1250; object neurons about 12 at 100 percent supervision, peaking near 94 at 50 percent in the normal condition and near 118 in the no-reset condition; test accuracy about 98, 76, 51, 48 and 45 percent in the normal condition, and about 9 to 12 percent at every level in the no-reset condition. The 6600-view and 1022-neuron figures are on p. 35, outside this segment.

## Claims, predictions, limits

Claims on these pages: a shroud formed in head-centric attention from surface filling-in can keep an object category active while its views are learned, and collapse of the shroud resets it (23-25). Surface-contour hotspots, usually corners and intersections of the attended surface, are the saccade targets (25). The model gives a unified account of engage, disengage and move (25). The authors say that the long between-object times in Simulation 4 follow from shroud collapse time (31).

Predictions and arguments stated here: name priming compresses view memory into fewer object neurons under supervision, and without supervision novel views of one object are more likely to split across object categories (29). The authors argue this and do not simulate it as a separate result.

Limits the authors state on these pages: the database has no illusory or missing contours and no occlusion, which lets them simplify processing (21). The model omits oriented simple cells, ocularity and disparity (21).

## Relations

Cited in these pages for their parts:
- Schwartz 1980 (log-polar map), citing Daniel & Whitteridge 1961, Fischer 1973, Tootell, Silverman, Switkes & De Valois 1982, Van Essen, Newsome & Maunsell 1984 (20).
- FACADE articles, named as the source of the omitted stereo and orientation properties (21).
- Andersen, Essick & Siegel 1985; Andersen & Mountcastle 1983; Deneve & Pouget 2003; Gancarz & Grossberg 1999; Pouget, Dayan & Zemel 2003; Pouget & Snyder 2000 (gain field, 23).
- Posner 1980; Posner, Walker, Friedrich & Rafal 1984, 1987 (engage, disengage, move, 25 and 29).
- Pasupathy 2006; Tanaka 1997, 2000; Rainer & Miller 2000; Ranganath 2006 (anatomical correspondence of the What stream, 26).
- Carpenter, Grossberg, Markuzon, Reynolds & Rosen 1992 (Fuzzy ARTMAP, 26).
- Carpenter & Grossberg 1987 (mismatch reset as an ART property, 28).
- Grossberg 1980b (shunting competition among names, 29).
- Duncan 1984 (object-based attention, 29).
- Egly, Driver & Rafal 1994 (trial design, 30).
- Brown and Denney 2007 (reaction-time data, 31). The Figure 14 caption cites "in press" and the reference list does not; the existing note records this.

The text on p. 23 calls the surface-shroud feedback loop "resonant". The other relations are as cited.

## Forward and backward references

Equations cited on pp. 18-34, with the page of the citing sentence. All are defined in Appendix 1 (pp. 42-53), which I did not check in `full_text`; the numbering comes from the equation labels on those pages.
- Equations (4) to (6), log-polar and receptive-field normalisation (20, 21).
- Equations (7) to (10), LGN on and off cells (21).
- Equation (11), polarity-insensitive cells (21).
- Equation (13), object boundary with surface-contour feedback (21, 22).
- Equations (15) to (16), surface filling-in and boundary gating (21, 22).
- Equations (17) to (19), surface contour output (22).
- Equations (20) to (23), gain field (23).
- Equations (25) to (31), spatial attention cells (23).
- Equation (32), habituative gate on attention inputs (23).
- Equation (33), eye-movement map (25).
- Equations (35), (40) to (41), category reset and object layers (25, 26).
- Equations (36) to (39), view categories and vigilance (26).
- Equation (42), habituative gate on object-to-integrator path (26).
- Equation (43) to (44), name neurons and teaching signal (28, 29).
- Equation (45), mismatch reset (28, 29).

Symbols and concepts used here and defined later: the Figure 7 variable names (A_ij, S_ij, I_mnkl, and others) are defined in Appendix 1. The eye position, name and teaching inputs are stated as binary or pulse inputs. The text gives their timing only through the simulation descriptions (pp. 28-29).

Later parts depend on this segment for the Where stream (shroud and hotspot), the What stream (view and object categories, integrator, name and reset) and the RT and letter simulations (Section 9 and pp. 35 onward).

## Page log

page_view: p. 18 — Figure 6, ARTSCAN macrocircuit with order numbers and WHAT and WHERE streams. Section 7 opening.
page_view: p. 19 — Figure 7, model connections and variable names, with legend. Section 7 continued, mismatch reset and vigilance.
page_view: p. 20 — Section 7.1 opening; Figure 8, retina to V1 sampling and padding.
page_view: p. 21 — Figure 9, letter scene; LGN and polarity-insensitive text; FACADE statement.
page_view: p. 22 — Figure 10, boundary maps with and without surface-contour feedback; surface contour text.
page_view: p. 23 — Section 7.2 opening; retinotopic surfaces, gain field and head-centric shrouds; habituative gates.
page_view: p. 24 — Figure 11, Where-stream shroud on E and inverted L (panels a to h).
page_view: p. 25 — Object category reset; engage, disengage and move; eye-movement hotspots.
page_view: p. 26 — Section 7.3 opening; view categories (Fuzzy ARTMAP named); object categories and integrators.
page_view: p. 27 — Figure 12, What-stream circuit (a) and traces (b to g).
page_view: p. 28 — Figure 12 caption (c to g) and timing text; name neurons and supervised learning; mismatch reset.
page_view: p. 29 — predictive conflicts; name priming; What-stream summary; Section 8 and 8.1 opening.
page_view: p. 30 — Figure 13, RT trial diagrams and SC and EM traces.
page_view: p. 31 — Figure 13 caption continued; Section 8.1 text (369 and 376 ms, p > .87).
page_view: p. 32 — Figure 14, RT data (a) and simulated SC (b) and EM (c) bars.
page_view: p. 33 — RT simulation input parameters; Section 8.2 letter database and training setup.
page_view: p. 34 — Figure 15, view count, object count and accuracy against supervision, normal and no-reset.

Bibliography pages in this segment: none.

## Segment check

Counted. Pages 18 to 34 have no numbered or displayed equations in the text layer (no "(n)" labels on any page, checked against the rendered pages 19, 27, 32, 33, 34), so the equation table has no rows, as the note says. No printed parameter table falls in the range. Figures 6 to 15 are all on these pages; the note covers all ten. Printed section headings 7, 7.1, 7.2, 7.3, 8, 8.1, 8.2 and their run-in headings are all present. The page log has one line for each of pp. 18 to 34 (17 lines), so nothing was added to it.

Added: nothing missing from the content. The note already covered every figure, heading and page.

Checked against the page image (about 16 items): Figure 7 legend and variable names (p. 19); Figure 12 panels and timings (p. 27); Figure 14 bar values for data, SC and EM (p. 32); Figure 15 panels a to c and their readings (p. 34); parameter values on p. 33 (440 and 100 exemplars, 4000 database, 95 by 95 display, 57 by 16 bar, 16 by 3 target, 0.25 s ISI, 20 by 7 summation window). The eight equation citations in Forward and backward references were checked against the printed text layer, not the image, since they are in-text citations.

Corrected:
- Figure 7 legend: "fixed excitatory, fixed inhibitory, adaptive and depleting-transmitter connections" became "fixed bidirectional, fixed excitatory, fixed inhibitory, adaptive and depleting-transmitter connections". The legend has five entries, including fixed bidirectional.
- Figure 14 scaling note: "the valid trial (32)" became "the valid trial (page 32)". The bare number read as a value, not a page reference.
- Page log, p. 20: "padding (beta)." became "padding." The stray token is removed.
