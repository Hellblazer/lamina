## Scope

Segment 1 of 6, PDF pages 1 to 19 of 109 (tumbler 1.12.400). Printed pages 1 to 19 with the title page unnumbered. Page 1 is the title block and footnotes, page 2 the abstract, and the text runs through Section 2.4 to the end of page 19, after Figure 7 and its text on the Spatial Attention and Drive Representation modules.

Printed headings on these pages: Abstract (p. 2); 1. Introduction (p. 3); 1.1 Three Basic Design Themes (p. 3); 1.2 What SOVEREIGN Does (p. 4); 2. SOVEREIGN Model (p. 6); 2.1 Approach-Orienting Navigation and Learning in a 3D Virtual Reality Environment (p. 6); 2.2 Parallel Visual and Motor Working Memory and Chunking Networks (p. 8); 2.3 Reactive Exploration (p. 11); 2.4 Visual Form and Motion System (p. 14). The numbered problems 1 to 11 in Section 1 sit on pp. 5 to 6. Section 2.4 has no numbered subsections on these pages; its Magno and Parvo subparts are unnumbered prose.

This part introduces SOVEREIGN, a self-organizing animat (simulated navigating agent) tested in a 3D virtual reality plus-maze with a triangle, square and star cue. It states three design themes (reactive versus planned balance, complementary What and Where streams, homologous body and arm control), eleven open problems, and the reactive-exploration walk-through that motivates the model. It then describes the visual form and motion front end in enough detail to follow the circuits in the later sections.

## Content by section

Abstract (p. 2). Summarises the model: What and Where streams, incremental category learning, a motor and a visual working memory that chunk sequences, reinforcement of predictively effective chunks, and volitional gating. No data are reported in the abstract.

1 Introduction (pp. 3 to 6). Argues that a navigating animal balances erratic reactive exploration with learned planned sequences, citing Leonard and McNaughton (1990) for early reactive movements. Section 1.1 gives three themes: balance of reactive and planned behaviour; complementary parallel streams, citing Grossberg (2000a) and the What and Where literature (Goodale and Milner, 1992; Mishkin, Ungerleider and Macko, 1983; Ungerleider and Mishkin, 1982); and homologous navigation and arm circuits, citing the VITE model (Bullock and Grossberg, 1988; Cisek, Bullock and Grossberg, 1998) and the FLETE model (Bullock and Grossberg, 1991; Contreras-Vidal, Grossberg and Bullock, 1997). The argument on p. 4 is that arm position is given by corollary discharge while body position in the world must be built from proprioceptive and visual cues, so both use a difference-vector strategy. Section 1.2 lists what SOVEREIGN contributes and the eleven problems on pp. 5 to 6. Problem 7 is the classical goal paradox (Grossberg, 1978): sequence learning always ends at the goal, while planned performance starts from it.

2 SOVEREIGN Model, 2.1 (p. 6). The plus-maze (Munn, 1950) is shrouded, so only route-based cues are available, with one cue visible at a time at each arm end. The form-motion competition at a choice point is described on p. 6 and Figure 1 (p. 7) shows the simulator views.

2.2 (pp. 8 to 10). Describes the subsystems of the macrocircuit in Figure 2 (p. 9). The Visual Form and Motion System feeds the Visual Working Memory and Planning System (object categories) and the Motor Working Memory and Planning System (motor commands) in parallel. Each chunks its own sequence, and list chunks read out approach-orient commands through the Motor Approach and Orienting System (pp. 9 to 10). Argues that visual and motor lists together disambiguate environments that either alone cannot (p. 9 to 10). Motivational feedback through Drive Representations lets one chunk give several responses under different drive states, via gated dipoles and then a gated multipole (p. 10). Says that a non-specific arousal burst can rebound the OFF channel and reset processing (p. 10). Lists the prior models SOVEREIGN combines: LAMINART and FORMOTION (Berzhanskaya, Grossberg and Mingolla, 2007; Cao and Grossberg, 2005; Grossberg, Mingolla and Viswanathan, 2001; Grossberg and Yazdanbakhsh, 2005; Raizada and Grossberg, 2003), ART (Carpenter et al., 1992), STORE working memory (Bradski, Carpenter and Grossberg, 1994), Masking Field chunking (Cohen and Grossberg, 1986, 1987; Grossberg and Myers, 2000; Grossberg and Pearson, 2007), gated dipoles (Grossberg, 1980, 1984a; Grossberg and Seidman, 2006), CogEM (Grossberg and Merrill, 1992, 1996; Grossberg, 2000), Spectral Timing (Grossberg and Merrill, 1992; Fiala, Grossberg and Bullock, 1996), and GO and ERG gates (Bullock and Grossberg, 1988; Gaudiano and Grossberg, 1991; Pribe, Grossberg and Cohen, 1997). The authors state that they know of no other autonomous agent with this range (p. 11).

2.3 Reactive Exploration (pp. 11 to 13). Walk-through of one exploratory trial, with the figures on pp. 12 and 14. The animat starts shifted left, which biases left motion cues. It makes a head turn toward the triangle, approaches, is interrupted by a left motion signal, turns, sees the square, and is rewarded at the West arm end. The learned chunks are Triangle (predicting Forward-Left) and Triangle-Square (predicting Forward). Exploratory drive from the Endogenous Random Generator (ERG) is replaced by hunger drive after learning (p. 13). The text says "the animat is motivated under both an exploratory and a hunger drive" (p. 11). Figures 3 and 4 are the single-trial illustration; this is the only simulated trial on these pages.

2.4 Visual Form and Motion System (pp. 14 to 19). Three stated capabilities (p. 14): motivated target choice, use of form cues as beacons, and motion-boundary signals for choice-point orienting. Visual scenes are rendered as grayscale snapshots (p. 15). Parvo (What) path: yellow-target figure-ground separation, Laplacian-of-Gaussian boundary step, centroid to head-centred coordinates through a perspective transform, log-polar transform and Gaussian coarse-coding to an Invariant Visual Target Map, then Fuzzy ART (Carpenter et al., 1991) for object categories (pp. 15 to 16). The Fuzzy ART extension to multiple views is deferred to future work, citing Baloch and Waxman (1991), Bradski and Grossberg (1993) and Fazl, Grossberg and Mingolla (2007) (p. 16). Magno (Where) path: the Directional Transient Cell Network (Grossberg, Mingolla and Viswanathan, 2001) has five stages in Figure 7 (p. 19), of which the first three are on p. 16. Nine motion rows spaced 32 pixels apart feed a Motion Direction Hemifield Map and a Motion Left/Right Decision (p. 18). Spatial Attention competes Parvo and Magno signals with ERG; the GO-M gate closes head-orienting output while an orienting movement is underway (pp. 18 to 19). Figure 8 is cited on p. 18 (panels 8a and 8b) but is not on these pages.

Bibliography: none of pages 1 to 19 is bibliography. The references in this part are cited in the text only.

## Architecture and mechanisms

Visual Form and Motion System, p. 14 onward: the Parvo (What) and Magno (Where) streams, with Figure 5 (p. 15) as the flow diagram.

Parvo stages (p. 15 to 16): Render 3-D Scene; Figure-Ground Separation (yellow-target selection, then Laplacian-of-Gaussian boundary); Invariant Visual Target Map (log-polar, then Gaussian coarse-coding); Fuzzy ART Classifier (What); Body Spatial Coordinates; Reactive Visual TPV and Reactive Visual TPV Storage (Where).

Magno stages (pp. 16 to 19): Directional Transient Cell Network, made of Undirectional Transient Cells (doublets of snapshots, spacing varies with approach speed), Directional Interneurons (direction-specific time average), and Directional Transient Cells (p. 16, Figure 7 on p. 19); Motion Direction Hemifield Map; Motion Left/Right Decision.

Spatial Attention module (p. 19 and Figure 5): competes Parvo target signals with Magno motion signals and ERG. Gates produce GO-P (approach or orienting) and GO-M (head orienting). GO-M closes a gate that blocks new head-orienting signals until a new cue comes into view (p. 18).

Drive Representation (p. 19, Figure 2): reward inputs and drive inputs combine. Incentive motivational amplification of a target depends on its reinforcement history and on whether the rewarded drive is unsatisfied.

Gated dipole and gated multipole (p. 10): opponent ON and OFF channels with habituative transmitters. The multipole, which selects among several opponent drive channels, is defined in Section 2.6.5 (outside these pages).

Working memories and chunking networks (pp. 9 to 10, Figure 2): Visual Working Memory and Planning System and Motor Working Memory and Planning System, each with list chunks. The Motor Approach and Orienting System holds the net body displacement and head rotation, reset after each movement (p. 13).

Volitional GO and endogenous ERG gates (p. 11, p. 16, p. 18): the GO gates release consummatory and orienting movements, and ERG releases exploratory movements when neither Parvo nor Magno wins.

Figure 2 (p. 9) lists the components: Reward Input, Drive Input, Drive Representation, Visual Working Memory and Planning System, Motor Working Memory and Planning System, Visual Form and Motion System, Motor Approach and Orienting System, Motor Plant, Proprioceptive Input, Vestibular Input, Visual Input, and environmental feedback.

## Equations

No numbered or displayed equation is printed on pp. 1 to 19. The text cites the following labels, all of which are in the Appendix (full_text Appendix headings "A1. Parvo processing" at line 882, "A2. Magno processing" at line 1021, and "A3. Spatial Attention module" at line 1057). The equations are not transcribed here because they are not on these pages.

| Label as printed | What it defines (as the text says) | Transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| eq. (5), Section A1 | Grayscale conversion of RGB snapshots | not on these pages | RGB values | p. 15 (cited) |
| eqs. (6), (7), Section A1 | Laplacian-of-Gaussian boundary convolution | not on these pages | image, filter | p. 15 (cited) |
| eqs. (8), (9), (10), Section A1 | Perspective transform, image to head-centred coordinates | not on these pages | image coords, head coords | p. 16 (cited) |
| eqs. (20), (21), Section A2 | Undirectional Transient Cell doublet responses | not on these pages | snapshot spacing, approach speed | p. 16 (cited) |
| eq. (22), Section A2 | Directional Interneuron time average | not on these pages | UTC signals | p. 16 (cited) |
| eq. (23), Section A2 | Directional Transient Cell response | not on these pages | UTC and interneuron signals | p. 16 (cited) |
| eqs. (24), (25), Section A2 | Left and right motion scores d-L and d-R, summed over the Motion Direction Hemifield Map | not on these pages | hemifield cell activity | p. 18 (cited) |

Rows for displayed equations on these pages: 0.

## Parameters

Nine rows of motion cells, spaced 32 pixels apart, in the Motion Direction Hemifield Map (p. 18, also p. 18 "every thirty-two rows"). Used in the Magno motion cell stage. The appendix (Section A2) is cited for the detail.

Page 15 cites the Laplacian-of-Gaussian filter (eqs (6), (7)) but gives no kernel size, and gives no grayscale value for yellow targets. Neither a kernel size nor a grayscale value appears on pp. 1 to 19.

The motion-threshold, speed and minimum-area constants of the Appendix are not on these pages. The minimum area threshold of 25 pixels and the threshold Gamma-M = 2 (nominal) or 1 (motivated walking) appear at full_text lines 918 and 1116, in Sections A1 and A3.

No parameter tables appear on pp. 1 to 19.

## Figures and tables

Figure 1 (p. 7): Schematic of the plus-maze with cues, and simulator snapshots for reactive homing and head orienting. Data-free; simulation output (3D renders).

Figure 2 (p. 9): Flow diagram of the macrocircuit of model subsystems. Edge labels: Incentive Motivational Learning, Conditioned Reinforcer Learning (two), Visual Object Categories, Planned Movement Commands, Motor Map Positions, Reactive Movement Commands, Motor Outflow, and an Environmental Feedback loop back to the inputs.

Figure 3 (p. 12): Four plan views of the maze with the animat position and head direction at the start, near the choice point, after a turn, and at the reward, with inset views. Simulation illustration of the reactive exploration trial.

Figure 4 (p. 14): Trial diagram with the (F1,L), (F1,S) and triangle, triangle-square chunk labels. Schematic summarising the trial in Figure 3.

Figure 5 (p. 15): Visual Form and Motion System flow diagram. Schematic.

Figure 6 (p. 17, caption p. 18): (a) Parvo processing stages on the centred, close-up and shifted triangle cue; (b) coarse-coded log-polar map (the Invariant Visual Target Map). Rendered model output; not data.

Figure 7 (p. 19): Directional Transient Cell Network stages feeding the Motion Direction Hemifield Map and Motion Left/Right Decision. Schematic.

Figure 8: cited at p. 18 for the Motion Left/Right Decision responses to right- and left-biased motion. Not on pp. 1 to 19; lies on a later page.

## Simulations

One illustrated simulation: the reactive exploration trial of Section 2.3 (pp. 11 to 14, Figures 3 and 4). Protocol: the animat starts shifted left in the corridor with its head facing slightly right of the triangle cue; it receives a left motion bias; ERG-driven exploration; reward at the West arm end. Reported: the animat moves forward, turns left, approaches the goal; Triangle chunk learns Forward-Left, and Triangle-Square chunk learns Forward. No numerical results or parameter values are given for this trial on these pages. Figure 1 (p. 7) shows simulator output but no protocol of its own.

## Claims, predictions, limits

The authors believe that SOVEREIGN is the first neural model to embody and coordinate this range of competences in a real-time self-organizing controller (p. 3), and that they know of no other autonomous agent that integrates these biological competences (p. 11). They claim that visual and motor list chunks together disambiguate environments that either would leave ambiguous (pp. 9 to 10), that repeated exploration gradually shifts control from reactive to planned (p. 10), and that different drives can select different plans from the same cues (p. 10).

Stated limits: the visual environment is simplified (yellow targets, grayscale, Laplacian boundaries) and the authors call the Parvo figure-ground step simple (p. 15). The Fuzzy ART classifier does not yet learn 3D objects from several views (p. 16). Body dynamic stability is assumed but not modelled (p. 13). The model does not explain hippocampal place-cell navigation (p. 6). Only one visual cue is visible at a time (p. 6).

## Relations

Builds on: LAMINART and FORMOTION (Berzhanskaya, Grossberg and Mingolla, 2007; Cao and Grossberg, 2005; Grossberg, Mingolla and Viswanathan, 2001; Grossberg and Yazdanbakhsh, 2005; Raizada and Grossberg, 2003); ART (Carpenter et al., 1992; Carpenter et al., 1991); STORE (Bradski, Carpenter and Grossberg, 1994; Bradski et al., 1992 as cited in Section 2.6.1 at full_text line 527); Masking Field (Cohen and Grossberg, 1986, 1987; Grossberg and Myers, 2000; Grossberg and Pearson, 2007); gated dipoles (Grossberg, 1980, 1984a; Grossberg and Seidman, 2006); CogEM (Grossberg and Merrill, 1992, 1996; Grossberg, 2000); Spectral Timing (Grossberg and Merrill, 1992; Fiala, Grossberg and Bullock, 1996); GO and ERG (Bullock and Grossberg, 1988; Gaudiano and Grossberg, 1991; Pribe, Grossberg and Cohen, 1997).

Homologous with: arm-movement difference-vector control (VITE, Bullock and Grossberg, 1988; Cisek, Bullock and Grossberg, 1998; FLETE, Bullock and Grossberg, 1991; Contreras-Vidal, Grossberg and Bullock, 1997). The third design theme (p. 4) says arm and navigational movement use homologous circuits and the same difference-vector strategy. The two differ in how present position is computed: arm position comes directly from corollary discharge, while body position in the world must be built from proprioceptive and visual cues (p. 4).

Background: the goal paradox (Grossberg, 1978), and the What and Where stream literature (Goodale and Milner, 1992; Mishkin, Ungerleider and Macko, 1983; Ungerleider and Mishkin, 1982).

Cited on these pages for later work: Fang and Grossberg (2007); Kelly and Grossberg (2000); Cao and Grossberg (2005); Grossberg and Yazdanbakhsh (2005) on 3D vision and figure-ground (p. 15); Fazl, Grossberg and Mingolla (2007) on view-invariant categories (p. 16); Greve et al. (1993), Grossberg et al. (1993), Guenther et al. (1993) on learning body-centred transforms (p. 16); Baloch and Waxman (1991) and Bradski and Grossberg (1993) for log-polar and coarse-coding (p. 16); Russell (1932) for centroids (p. 16); Munn (1950) for the plus-maze and the latent learning experiments of Section 3.4 (p. 6, full_text line 825); O'Keefe and Nadel (1978) on route navigation (p. 6); Dallal and Meck (1990) on chunking by reward type, cited in Section 2.6.5 (full_text line 578).

## Forward and backward references

Section 2.5 (full_text line 299) is not cited by number on pp. 1 to 19. The content these pages attribute to the Motor Approach and Orienting System (net body displacement and head rotation, pp. 8 and 13) is what Section 2.5 develops in full; its subsections 2.5.1 to 2.5.7 begin at full_text line 364.

Section 2.6 (full_text line 509) is not cited by number on these pages either, apart from Section 2.6.5 on p. 10 (gated multipole, "see Section 2.6.5"). Its subsections 2.6.1 Working Memory (full_text line 530), 2.6.2 Masking Field (line 541), 2.6.3 Drive Representation (line 548), 2.6.4 Sensory-Motor Top-Down Readout (line 568) and 2.6.5 Gated Multipoles (line 578) are the full treatment of the working memories and the multipole that pp. 9 to 10 introduce.

Forward to Section 3 (line 674) for the three simulations: 3.1 Motivated Choice (line 678), 3.2 Multiple Reward (line 748), 3.3 Shortest Path (line 792), 3.4 Latent Learning (line 825); Section 4 General Discussion (line 840); Appendix (line 850) with A1 to A10.

Backward references within these pages: the Parvo stage refers to yellow-target grayscale (p. 15). The Magno stage refers to Section A2 equations (p. 16). The Spatial Attention module refers to Magno and Parvo signals and ERG (p. 18). Equation references (5) to (25) are listed in the Equations section above.

Later parts are said to depend on: the Fuzzy ART categories (p. 16), the Spatial Attention gating (p. 19), and the Drive Representation incentive signals (p. 19) for the working-memory readout and planned choice of Section 2.6.

## Page log

page_view: p. 1, title block and affiliation with funding footnotes
page_view: p. 2, abstract
page_view: p. 3, Section 1 opening and first design theme
page_view: p. 4, second design theme (complementary streams), third theme (homology), Section 1.2 start
page_view: p. 5, Section 1.2 (three problems) and numbered problems 1 to 8
page_view: p. 6, problems 9 to 11, Section 2 and 2.1 (plus-maze setup)
page_view: p. 7, Figure 1 (a) maze schematic, (b) and (c) simulator snapshots
page_view: p. 8, caption of Figure 1 continued; Section 2.2 opening on subsystems
page_view: p. 9, Figure 2 macrocircuit and Section 2.2 text on visual and motor list chunks
page_view: p. 10, Section 2.2 on drives, gated dipoles, arousal rebound, and list of prior models
page_view: p. 11, prior-model list end, reading order, Section 2.3 opening
page_view: p. 12, Figure 3 (a) to (d) trial views
page_view: p. 13, Section 2.3 trial narrative and learned chunks
page_view: p. 14, Figure 4 trial diagram and Section 2.4 opening
page_view: p. 15, Figure 5 Parvo and Magno flow diagram and Parvo figure-ground text
page_view: p. 16, Parvo log-polar, Fuzzy ART, and Magno directional cell stages
page_view: p. 17, Figure 6 (a) invariance stages and (b) coarse-coding
page_view: p. 18, Figure 6 caption and Motion Direction Hemifield text, Magno decisions
page_view: p. 19, Figure 7 Directional Transient Cell Network diagram and Spatial Attention text

Bibliography: none on pp. 1 to 19.

## Segment check

Counted: 0 displayed equations and 0 numbered equations printed on pp. 1 to 19 (the labels (5) to (25) are cited, and their Appendix text is outside these pages); 0 parameter tables; 7 figures (1 to 7), all listed; printed headings Abstract, 1, 1.1, 1.2, 2, 2.1, 2.2, 2.3, 2.4 and numbered problems 1 to 11, all present. Page log has a line for every page 1 to 19; none missing.

Added: Figure 2 edge labels (p. 9).

Corrected: segment end, "to the top of Figure 7 on page 19" to "to the end of page 19" (old to new, see Scope). Laplacian kernel: "the 3x3 Laplacian kernel ... cited on p. 15" to "page 15 cites the Laplacian-of-Gaussian filter (eqs (6), (7)) but gives no kernel size" (no 3x3 on pp. 1 to 19). Figure 8: "cited at pp. 18 to 19" to "cited at p. 18" (both panels 8a and 8b are on p. 18), in two places.

Checked: page images of pp. 7, 9, 15, 17 and 19 (Figures 1, 2, 5, 6, 7 entries); text layer of pp. 1 to 19 for the equation cite pages (eqs (5) and (6), (7) on p. 15; (8) to (10), (20) to (23) on p. 16; (24), (25) on p. 18), the nine motion rows at 32 pixels (p. 18), the yellow-target selection (p. 15), the problem numbering (pp. 5 to 6), and the learned chunk predictions (p. 13). Not checked against an image: pp. 1 to 6, 8, 10 to 14, 16, 18.

Not changed: the Parameters paragraph cites full_text lines 918 and 1116 (minimum area 25 pixels, Gamma-M values) and the Relations and Forward references cite full_text line numbers. Those lie outside pp. 1 to 19 and were not verified here.
