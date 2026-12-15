Status: equations printed in T3 for 3D FORMOTION ([Berzhanskaya et al. 2007](https://doi.org/10.1163/156856807780919000), equations A1 to A43, with A16 missing from the extraction though the text cites it); equations printed in T3 for the 2001 Formotion model ([Grossberg, Mingolla and Viswanathan 2001](https://doi.org/10.1016/s0042-6989(01)00131-6), appendix eqs A1 to A20, A10 missing) and the 2008 [Grossberg and Pilly model](https://doi.org/10.1016/j.visres.2008.02.019) (appendix eqs 1 to 35, 29 missing). lamina: not built.

## Papers and tumblers

Berzhanskaya, Mingolla and Grossberg 2007, "Laminar cortical dynamics of visual form and motion interactions during coherent object motion perception", Spatial Vision, doi [10.1163/156856807780919000](https://doi.org/10.1163/156856807780919000). The catalog's author field lists the authors as Berzhanskaya, Mingolla, Grossberg. Indexed in knowledge__art-papers on 2026-12-11, 134 chunks. The [survey](../README.md) gives the paper as Berzhanskaya, Grossberg and Mingolla 2007; the catalog order is used here. This is the laminar 3D FORMOTION paper. The model is the one the survey calls 3D FORMOTION.

Grossberg, Mingolla and Viswanathan 2001, "Neural dynamics of motion integration and segmentation within and across apertures", Vision Research, doi [10.1016/s0042-6989(01)00131-6](https://doi.org/10.1016/s0042-6989(01)00131-6). Indexed 2026-12-11, 141 chunks. It introduces the Formotion boundary contour system (BCS) model that 3D FORMOTION extends. Its model is built as numbered levels (Levels 1 to 6), not as cortical layers. The 2007 text credits earlier components to [Baloch and Grossberg 1997](https://doi.org/10.1016/s0042-6989(97)00103-x) and others. Whether the 2001 paper is the direct base is not checked against the 2007 reference list.

Grossberg and Pilly 2008, "Temporal dynamics of decision-making during motion perception in the visual cortex", Vision Research, doi [10.1016/j.visres.2008.02.019](https://doi.org/10.1016/j.visres.2008.02.019). Indexed 2026-10-26, 144 chunks. It is a motion and decision model (V1, MT and MST, then probabilistic decisions in LIP gated by the basal ganglia). It is not a form and motion laminar model, and the survey lists it as a decision paper that FORMOTION builds on. The laminar content of the 2008 paper is limited to the motion stages, and the decision stage is area-level.

Other documents in T3 that use FORMOTION were seen in search output: [Grossberg 2000](https://doi.org/10.1016/s1364-6613(00)01464-9) (The complementary brain), [Grossberg 2021 (the canonical circuit, which cites Berzhanskaya et al. 2007 for form and motion interactions)](https://doi.org/10.3389/fnsys.2021.650263), and [Grossberg 2021 (Attention)](https://doi.org/10.31083/j.jin.2021.01.406). The catalog's source file for the 2007 paper is a Boston University technical report dated January 2007 (BerGroMinTechRep011507.pdf). The technical report and the journal article were not compared here.

## Capability

3D FORMOTION explains how form and motion are computed together when objects move in depth. The form stream finds object boundaries and depth order (which surface is in front) from the static image, and the motion stream computes object motion. Each stream alone has a known deficit. Form boundaries do not show which way a surface moves, and motion signals from the aperture problem (a moving edge seen through a small window shows only its component of motion) are ambiguous. The model passes boundary-gated motion signals from the form stream to the motion stream, so that motion signals are selected by the depth of the boundary they belong to. The 2007 paper has a section "Analysis and Simulation of Psychophysical Experiments" that compares the model with published percepts. The sections were read by heading only.

The 2001 Formotion model handles motion integration across apertures. It defines a boundary contour system for motion that completes the direction of a moving object from the directions seen through multiple apertures. It encodes depth by scale and has no filling-in stage. Its section headings include barber pole, motion capture, spotted barber pole, line capture, triple barber pole, translating square behind multiple apertures, motion transparency and chopsticks, with and without occluders.

The 2008 model adds the decision stage. Its results (section 3) summarize data and explain them, and section 4.4 gives model predictions. The decision stage is a stochastic decision in LIP, gated by the basal ganglia.

Measured: none. All statements here are from the papers' own text and simulations, not from runs in this pass.

## Layer and pathway structure

3D FORMOTION (2007). The paper says the form and motion streams interact and gives a laminar structure in Figure 7, which is an image and not indexed. The text names the layers. The form stream has six stages [not confirmed against the text]: ON and OFF LGN-like cells; simple cells that register boundary orientation; complex cells that pool opposite contrast polarities; divisive normalization; endstopping; and spatial sharpening. Berzhanskaya et al. 2007 takes FACADE boundaries as input and simulates boundary-to-motion direction (V2 to MT); it does not simulate BCS boundary completion. The T-junction is detected in the form stream. The text says depth assignment of boundaries is done by the simulation code once T-junctions are detected, and not by the full boundary and surface equations (the paper's own stated simplification). The motion stream starts with transient cells in V1, and the account that layer 4B of V1 is the source of signals to MT (per the Level 5 text) is [not confirmed against the text]. Motion signals then pass through a short-range filter, a spatial competition and opponent direction inhibition (Level 4, eq A11), and a long-range filter with formotion selection (Level 5, eq A16 in the text, which is not in the extraction). The boundary-gated signals from layer 4 of MT are sent to the upper layers of MT (layers 2 and 3), where directionally selective long-range filter cells sit. The paper states that these layer 2/3 cells bind three-dimensional directional information. Feedback from MT to V1 (eq A28) carries motion-based figure-ground signals.

The paper's pathways, in its terms: V1 layer 4B to MT (feedforward motion, [not confirmed against the text]); V2 to MT (form to motion, for moving form in depth); MT layer 4 to MT layers 2 and 3 (within-area, boundary-gated); MT to V1 (feedback, eq A28); and the form stream's T-junction and boundary outputs to the depth assignment.

2001 Formotion BCS. The model is in six levels. Level 1 is figure-ground preprocessing by the FACADE model. Level 2 is transient cells. Level 3 is a short-range filter. Level 4 is spatial competition and opponent direction inhibition. Levels 5 and 6 are the long-range filter, directional grouping and attentional priming. The paper's text refers to the "motion boundary contour system" for the whole chain. It names layers in places (the 2001 text uses "layer" 34 times), but the layer names are the paper's own for its levels and do not follow the 6, 4, 2/3, 5 scheme of the canonical circuit.

2008 Grossberg and Pilly. The model has V1, MT and MST motion stages (section 2.1, with directional transient cells and a directional grouping network in MST), then the LIP decision stage gated by the basal ganglia (section 2.2). The appendix defines the change-sensitive receptors, the directional transient cells, the spatial and opponent competition, the directional long-range filter, the directional grouping, and the decision cells with their gate (sections A.3.1 to A.3.6).

## Equations

Source: the indexed text of each paper, read from store_get (saved locally). Equation numbers are the paper's.

3D FORMOTION, Appendix A. Eq A1 is the general layer equation dy_n/dt = A_n f(y_n, I, F), with A_n the rate and f the stage's function; outputs are rectified, Y_n = [y_n]^+. Eqs A2 and A3 are the membrane equation and its equilibrium, as in the other shunting papers in this set. Eq A11 is the level-4 competition (cited in the text as the spatial and opponent competition). Eq A16 is the MT level-5 output that Figures 10 to 12 use; it is cited in the text, but its display has no tag in the extraction, so the form is not checked here. Eq A17 is N^ds, a rectified term of the form [sum (Q^ds)^2 L^ds - theta_n]^+. Eq A23 is the form system simple cell, which the appendix computes at equilibrium rather than by integration. Eq A28 is the MT-to-V1 feedback. Eq A43 is a ratio alpha = sum Z^rs / sum Z^Rs compared with a threshold T; the stage it belongs to was not read. The rest (A4 to A10, A12 to A15, A18 to A22, A24 to A27, A29 to A42) are the stage equations for the transient, short-range, competition, long-range and form stages; their exact roles were not all read in this pass. The appendix says each layer is a 60 by 60 matrix for each combination of attributes, with fourth-order Runge-Kutta integration and a fixed step.

Printed set. Forty-two numbered equations are in the extraction (A1 to A43 with A16 missing). The text cites A16, A23 and A28 by number, and the figures' captions cite A16 again.

2001 Formotion BCS, Section 5 (Appendix: Model equations). Eqs A1 to A20 in the extraction, with A10 missing. The sections are: 5.1 Level 1 (input), 5.2 Level 2 (transient cell network), 5.3 Level 3 (short-range filter network), 5.4 Level 4 (competition network), and 5.5 Level 5 (long-range directional grouping and attentional priming), with 5.5.1 (no interscale competition) and 5.5.2 (with interscale competition, for motion transparency and the chopsticks illusion). The equations are not individually read in this pass.

2008 Grossberg and Pilly, Appendix A (Model equations and parameters). Eqs 1 to 35 in the extraction, with eq 29 missing. Section A.2 gives the shunting and habituative equations. The decision stage is in A.3.6 and A.4 (psychometric function).

Tables A1 and A2 of Berzhanskaya et al. 2007 have misaligned columns in the stored text (lines 723 to 728), so the printed comparison in them is unreliable.

Printed set. The 2001 and 2008 appendices print numbered display equations in the indexed text. The 2008 appendix has the tag form "ð n Þ" in the extraction, which is a numbering artifact and not a different equation. The three appendices together are the printed set for the motion front end.

## Parameters

The 3D FORMOTION appendix gives its numeric constants inside the equations and in its implementation note (60 by 60 layers, fourth-order Runge-Kutta, fixed step; simple cells at equilibrium). The per-equation constants were not tabulated in this pass.

The 2008 appendix gives its constants in its equations and in a parameter section (A.3, A.4). Not tabulated here.

The 2001 appendix gives constants inside the equations. Not tabulated here.

Not in T3: a single table of parameter values for 3D FORMOTION that a reimplementation could take as given. Such values would have to be read from each equation.

## Authors' code

None in the lab's local code mirror. The mirror holds telos and hong-grossberg-2004-lightness only (measured with ls).

## lamina status and records

Not built. A grep of docs and src (outside docs/research) for FORMOTION, Formotion, Berzhanskaya, Viswanathan, Pilly, and "motion boundary" returned no hits (measured on the dyad repository). The kit has the layer 2/3 boundary and the surface filling-in (fillingin and lightness packages, [RDR-093](../../../rdr/RDR-093-laminar-cortical-module.md) onward), and the 2007 form stream's boundary stages are the same kind of computation. The motion stream (transient cells, directional filters, directional competition) has no counterpart in the kit. The MT feedback and the decision stage are not in the kit.

## Open questions

The appendix equations A4 to A15, A18 to A22, A24 to A27, A29 to A42 were not read one by one. Their stage roles and constants need a full read before any port.

Equation A16 (MT level 5) is missing from the extraction and is central to the motion stream. The original PDF or the authors' code is needed to confirm it. The authors' code in the local mirror does not include FORMOTION.

The 2007 paper states that its depth assignment is algorithmic (by the simulation code, once T-junctions are detected), not the full boundary and surface equations. The paper has no disparity filter. Whether the printed 2007 equations cover the surface stage is not settled from the text read here.

The 2001 and 2007 papers name the motion stages differently ("Level 5" and "Level 4" in 2001; "Motion Level 5" and "Level 4" in 2007). The mapping between the two numbering schemes is not stated in T3 and needs the papers side by side.

The survey lists the [Grossberg and Pilly 2008](https://doi.org/10.1016/j.visres.2008.02.019) paper as a decision paper that FORMOTION builds on. Its laminar content is limited, and the decision stage is area-level. Whether it belongs in the laminar set is the survey's call, not settled here.
