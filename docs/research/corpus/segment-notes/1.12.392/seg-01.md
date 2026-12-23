# Fazl, Grossberg & Mingolla: segment 1 of 4 (PDF pages 1-17)

## Scope

PDF pages 1 to 17 of 68. Title page and footnote (p. 1), Abstract and Keywords (p. 2), then the printed sections: Abstract; 1. Introduction (p. 3); 2. View-Invariant Object Recognition with Eye Movements and Cortical Magnification (p. 10); 3. Unsupervised Learning of a View-Invariant Category as the Eyes Move (p. 11); 4. Boundary and Surface Representations control Shrouds and Scans (p. 12); 5. Shrouds Coordinate Scanning Eye Movements and Object Category Learning (p. 13); 6. Spatial Object Search: Searching Surface Contour Hotspots with Goal-Oriented Saccades (p. 15). Unnumbered passages on exogenous and endogenous shroud formation and on object-based attention (pp. 7-8), and a closing passage on FIDOs and V4 double-opponent organisation (p. 17). Figures 1 to 5 sit on pp. 3, 4, 6, 9 and 15. No bibliography page falls in this segment; references begin on p. 56 (per the paper's own pagination in full_text).

This part states the problem and the model's answer. A learner that views an object through several saccades must link the view categories of one object to one view-invariant category without a teacher, and must not link views of a different object. The authors propose that a surface representation, formed pre-attentively from boundaries (BCS/FCS, FACADE), induces a form-fitting attentional shroud in the Where stream. While the shroud stays active it keeps the view-invariant category from being reset, and it steers saccades toward hotspots on the attended surface. Shroud collapse releases a reset that closes learning on that object. Sections 2 to 6 describe this architecture in prose; the quantitative model is in Section 7 ("Model Description", full_text line 207) and the simulations in Section 8.

## Content by section

- Abstract (p. 2): names the ARTSCAN model; reports reaction-time fits to object-based attention shifts and 98.1% accuracy with a compression of 430 on a letter database. No numbers in this segment are derived here.
- 1. Introduction (pp. 3-5): cortical magnification distorts each foveal view (Figure 1); eye movements raise the view-to-object binding problem (Figure 2). The hypothesis is that spatial and object attention coordinate learning. Cites Bradski & Grossberg 1995, Bulthoff & Edelman 1992, Bulthoff, Edelman & Tarr 1995, Carpenter & Ross 1993, Logothetis et al. 1994, Riesenhuber & Poggio 2000, Seibert & Waxman 1992 for view-invariant units; Tyler & Kontsevich 1995 for the attentional shroud; Elder & Zucker 1993, Grossberg 1987a, 1987b, 1994, Grossberg & Mingolla 1987, He & Nakayama 1995, Paradiso & Nakayama 1991, Raizada & Grossberg 2003, Rogers-Ramachandran & Ramachandran 1998 for pre-attentive boundaries and surfaces; Kahneman & Henik 1981, LaBerge 1995 for attention selecting these units. The three-part mechanism (What learns, Where maintains the shroud, reset on collapse) is stated on pp. 5.
- Figure 3 (p. 6) and its caption: schematic of ARTSCAN in eight panels. (a)-(c) Where-stream boundary, surface and shroud loops; (d)-(f) unsupervised learning with object integrator, object category, view category and reset; (g)-(h) supervised learning with a teaching signal and name categories.
- Figure 4 (p. 9): schematic of filling-in and a Gaussian spotlight of attention over three times, on one-dimensional maps (I, F, B, S, A). Caption reports the qualitative result: the spotlight morphs into the form of the surface and the unattended surface is suppressed. No parameter values are given.
- Shroud formation, exogenous and endogenous (pp. 7-8): bottom-up surface input competes for spatial attention; a Gaussian spotlight (Posner 1980) can spread through a filled-in surface to a form-fitting shroud. Cites Reynolds, Pasternak & Desimone 2000 for V4 contrast.
- Object-based attention (p. 8): three mechanisms that are all called object attention: surface-shaped shroud (Baylis & Driver 2001, Cavanagh, Labianca & Thornton 2001, Moore & Fulton 2005, Tyler & Kontsevich 1995), attention flowing along a boundary (Roelfsema, Lamme & Spekreijse 1998; Scholte, Spekreijse & Roelfsema 2001), and attention on a learned prototype (Blaser, Pylyshyn & Holcombe 2000; Carpenter & Grossberg 1987; Duncan 1984; Grossberg 1980b; Kahneman, Treisman & Gibbs 1992; O'Craven, Downing & Kanwisher 1999). Only the third is wholly within the What stream. Multi-object shrouds are deferred to a future study (Section 9 mentions a scene-search use).
- 2. View-invariant recognition (pp. 10-11): contrasts object-centred structural descriptions (Cooper, Biederman & Hummel 1992; Marr & Nishihara 1978) with view-based models (Bulthoff & Edelman 1992; Edelman & Poggio 1991; Tarr & Bulthoff 1995, 1998; Tarr et al. 1998). Criticises Riesenhuber & Poggio 1999 for a homogeneous representation that omits cortical magnification. Says cortical magnification is handled statically in Baloch & Waxman 1991, Bradski & Grossberg 1995 and Seibert & Waxman 1992, by fixating the centre of mass.
- 3. Unsupervised learning (pp. 11-12): the reset of a view category when a saccade leaves the attended object. Baloch & Waxman 1991 attributed reset to large saccades; the authors say reset depends on leaving the attended object, not on saccade size. Uses ART (Carpenter & Grossberg 1987, 1993; Carpenter, Grossberg, Markuzon, Reynolds & Rosen 1992; Grossberg 1980a, 1999b). Two reset mechanisms are named: shroud collapse, and mismatch of a name prediction with a supplied name. Cites Vuilleumier, Henson, Driver & Dolan 2002 for a posterior-to-anterior progression from view-variant to view-invariant areas, with names in inferior frontal lobes.
- 4. Boundaries and surfaces (pp. 12-13): BCS/FCS (Cohen & Grossberg 1984; Grossberg 1984; Grossberg & Mingolla 1985a, 1985b) and FACADE (Grossberg 1994, 2003; Raizada & Grossberg 2003 for reviews). Assigns boundary and surface streams to LGN Parvo, V1 interblob/blob, V2 interstripe/thin stripe and V4. Describes the surface-to-boundary contour feedback, from V2 thin stripes to V2 pale stripes (Kelly & Grossberg 2000 for simulations). Omits boundary completion because the stimuli are planar and unoccluded. Illusory conjunctions cited to Treisman & Schmidt 1982.
- 5. Shrouds and scanning (pp. 13-14): a winning surface's shroud feeds back to the surface and raises its contour signal, which drives saccade commands. Proposes V3A as a candidate for converting surface-contour signals into eye-movement targets, and says this is tentative (Caplovitz & Tse 2006; Nakamura & Colby 2000; Tootell et al. 1997 on the difference between macaque and human V3A). Distinguishes the model from saliency maps (Itti & Koch 2001).
- Figure 5 (p. 15): overview diagram of the What stream, Where stream and boundary-surface processing, with arrows for stop-learning when the shroud breaks.
- 6. Spatial object search (pp. 15-17): compares ARTSCAN with SOS (Grossberg, Mingolla & Ross 1994, an algorithm, not a neural model), with Guided Search 1 and 2 (Wolfe, Cave & Franzel 1989; Wolfe 1994), and with saliency models. Lists LIP, FEF, SC, cerebellum, basal ganglia (Andersen, Essick & Siegel 1985; Colby, Duhamel & Goldberg 1993; Duhamel, Colby & Goldberg 1992; Thier & Andersen 1998) and says top-down FEF control is not modelled here (Grossberg, Srihasam & Bullock 2008; Srihasam, Bullock & Grossberg 2008). Eye-tracking support for corner and intersection fixation: Findlay 1995, 1997; Gilchrist, Heywood & Findlay 2003; Krieger et al. 2000. FIDOs (Grossberg 1994) are the filling-in domains that compete for shroud formation; FACADE places them as opponent pairs in V4 (Nakayama & Silverman 1986 on pop-out; Nieman, Hayashi, Andersen & Shimojo 2005 on depth-and-colour regions in parietal attention; Egeth, Virzi & Garbart 1984; Wolfe, Friedman-Hill & Bilsky 1994 on conjunctive search). This last part is a prediction, not a simulation.

## Architecture and mechanisms

- Boundary stream: LGN Parvo, V1 interblob, V2 interstripe, V4 (p. 12). Forms boundaries pre-attentively; boundary signals gate filling-in (p. 13).
- Surface stream: LGN Parvo, V1 blob, V2 thin stripe, V4 (p. 12). Filling-in within closed boundaries; a gap lets surface lightness leak (p. 13).
- Surface contour: on-centre off-surround across position and within depth, reading filled-in contrast at surface borders (p. 13). Surface-to-boundary feedback is on-centre off-surround within position and across depth; predicted from V2 thin stripes to V2 pale stripes (p. 13).
- Shroud formation: long-range inhibition in the spatial attention map selects the strongest surface; the winner feeds back to its surface (p. 14, Figure 3b-c). Retinotopic-to-head-centric transform through a gain field is deferred to the section "Retinotopic Surfaces and Head-centric Shrouds" (full_text line 249, a later section).
- Where stream outputs: hotspots from surface-contour signals on the attended surface; the saccade command goes to the eye-movement map (p. 14-15). Candidate area V3A (p. 14).
- Reset population R: tonically active; inhibited by the active shroud; when it is not inhibited, it inhibits the object category and object integrator levels (p. 5, p. 7, Figure 3d-f).
- What stream: view-sensitive categories, one view-invariant object category, an object integrator that accumulates activations over time (p. 10), a name category driven by a teaching signal (p. 12).
- Mismatch reset: a second reset source. Active when a supplied name fails to match the predicted name; two active name categories are suppressed by shunting normalisation, so the teaching signal can drive the mismatch reset (p. 7, Figure 3h). The mismatch also raises the vigilance parameter of the view layer (p. 7).
- Object attention: learned top-down expectation of the prototype's critical features, which focuses attention on incoming view information (p. 5).

## Equations

No numbered or displayed equations appear on pp. 1-17. Table has no rows.

## Parameters

No constant is given a numerical value on pp. 1-17. Figure 4 and Figure 3 are schematic and carry no values. The letter database and its size (abstract, p. 2) are described without parameters here.

## Figures and tables

- Figure 1 (p. 3): cortical magnification of a tilted letter E at two fixations; (a)-(f). Simulation of edge enhancement and a log-polar transform; inputs are the images, reported output the cortical maps. No parameters given.
- Figure 2 (p. 4): schematic of a saccade between two objects (a) and within one object (b). Schematic.
- Figure 3 (p. 6): schematic of ARTSCAN operations, panels (a)-(h). Schematic.
- Figure 4 (p. 9): schematic of filling-in and attention over three times, one-dimensional maps. Schematic, with a qualitative result reported in the caption. Not counted as a simulation.
- Figure 5 (p. 15): schematic overview of the three process groups. Schematic.

No tables on pp. 1-17.

## Simulations

None on pp. 1-17. The simulations and the letter database (described in the abstract, p. 2) are later. Figure 1 applies a log-polar transform to real images, and the caption calls it "simulated cortical magnification"; it is counted in the Figures section, not here.

## Claims, predictions, limits

- Stated predictions: (i) the shroud keeps the view-invariant category active while views are learned (pp. 5, 11); (ii) surface contour feedback steers eye movements to the attended surface's hotspots (pp. 14, 16); (iii) reset occurs only when a saccade leaves the attended object, not on large saccades (p. 11); (iv) the same surface process that segregates objects also regulates learning (p. 13); (v) object attention is a natural product of ART learning (p. 16); (vi) spatial attention in parietal cortex has separate regions per colour and depth, and a conjunctive search can be broken into a colour-priming step and pop-out (p. 17).
- Limits stated by the authors: boundary completion is omitted, since stimuli are planar with no missing or hidden boundaries (p. 13); top-down FEF control of eye movements is not modelled (p. 16); the V3A proposal is tentative given sparse data and macaque-human differences (p. 14); multi-object shroud formation is left to future work (p. 8).

## Relations

- Builds on: BCS/FCS (Cohen & Grossberg 1984; Grossberg & Todorovic 1988, cited on p. 13 as "Grossberg & Todorović, (1988)"); FACADE (Grossberg 1994, 2003); ART (Carpenter & Grossberg 1987, 1993; Carpenter, Grossberg & Reynolds 1991; Grossberg 1999a, 2003); SOS (Grossberg, Mingolla & Ross 1994); earlier preliminary reports, Fazl, Grossberg & Mingolla 2004, 2005, 2006 (p. 7).
- Contrasts with: Riesenhuber & Poggio 1999, homogeneous view-based models (p. 10); Baloch & Waxman 1991, reset by large saccades (p. 11); Guided Search 1 and 2 (Wolfe et al. 1989; Wolfe 1994) (p. 16); saliency-map models (Itti & Koch 2001) (pp. 14, 16); CODE theory (LaBerge 1995; LaBerge & Brown 1989; Logan 1996) on object attention (p. 8).
- Builds on for the eye-movement account: Grossberg, Srihasam & Bullock 2008 and Srihasam, Bullock & Grossberg 2008, on top-down FEF control (p. 16), not modelled here.

## Forward and backward references

- Symbols and terms used here and defined later: "Retinotopic Surfaces and Head-centric Shrouds" (named on Figure 3 caption, p. 6; section at full_text line 249). The Model Description, Section 7, at full_text line 207. Reaction-time simulations, Section 8 (p. 8). Discussion and Related Models, Section 9, at full_text line 430 (p. 8 and p. 17 mention scene search and comparisons).
- Later parts are said to depend on this segment for: the three-part mechanism (What learns, Where shrouds, reset on collapse) that Sections 7 and 8 implement; the claim that object-based attention is a by-product of ART learning (p. 16), which Section 9 is said to compare with other models.
- Terms defined here and used later without redefinition: ARTSCAN (p. 7), shroud, object integrator, mismatch reset, FIDO (p. 17).

## Page log

- page_view: p. 1 — title, authors, Technical Report CAS/CNS-TR-07-011, footnote on funding.
- page_view: p. 2 — Abstract and Keywords.
- page_view: p. 3 — Section 1 opening, Figure 1 (cortical magnification, six panels).
- page_view: p. 4 — Section 1 continued, Figure 2 (saccade within and between objects).
- page_view: p. 5 — Section 1 continued, the three-part shroud argument.
- page_view: p. 6 — Figure 3 (ARTSCAN schematic, panels a-h) and its caption opening.
- page_view: p. 7 — Figure 3 caption end, text on the reset sequence, exogenous and endogenous shroud formation.
- page_view: p. 8 — shroud formation continued, object attention, outline of Sections 2-9.
- page_view: p. 9 — Figure 4 (filling-in and spotlight, three times) and caption opening.
- page_view: p. 10 — Figure 4 caption end, Section 2 opening.
- page_view: p. 11 — Section 2 continued, Section 3 opening.
- page_view: p. 12 — Section 3 continued, Section 4 opening.
- page_view: p. 13 — Section 4 continued, Section 5 heading.
- page_view: p. 14 — Section 5 continued (V3A, saliency comparison).
- page_view: p. 15 — Figure 5 (overview diagram) and Section 6 heading.
- page_view: p. 16 — Section 6 continued (SOS, Guided Search, eye-movement evidence).
- page_view: p. 17 — Section 6 continued (hotspots, FIDOs, V4 and parietal colour-depth regions).

## Segment check

Counted: the text layer of pp. 1-17 has no numbered or displayed equations, no parameter table, and no parameter values. The note's Equations and Parameters sections say so, and the count agrees. Figures 1 to 5 sit on pp. 3, 4, 6, 9 and 15, as the note says. Printed section headings on pp. 10 to 15 (Sections 2 to 6) match the page numbers given.

Added: nothing. No equation, parameter, figure, or heading is missing from the note.

Corrected: nothing. Checked against the text layer and the page 9 image: the Figure 4 panel labels (Attention Map A, Object Surface S, Object Boundary B, Feature F, Input I) match the note's "(I, F, B, S, A)". The Figure 4 caption text calls the attention map "T"; that is a caption/figure mismatch in the paper, not a note error. Forward references checked in the full text: Section 7 Model Description at line 207, the "Retinotopic Surfaces and Head-centric Shrouds" heading at line 249, and Section 9 at line 430 all match.

Page log: lines for p. 1 to p. 17 are all present. Those lines are the writer's own entries; this check did not re-view each page.

Limit: the required fifteen-item accuracy sample could not be met as specified, because the segment has zero equations and zero parameter values to check. The items checked were the Figure 4 image, the Figure 4 caption, three forward references, and the section-to-page mapping for Sections 1 to 6.
