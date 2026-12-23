## Scope

Segment 2 of 3 of Cao and Grossberg (2012), "Stereopsis and 3D surface perception by spiking neurons in laminar cortical circuits: A method for converting neural rate models into spiking models", Neural Networks. PDF pages 17 to 32; text layer read in full. Pages 18, 26 and 30 were read as text only; the other pages were viewed as images (see Page log). Bibliography is not in this segment (it begins at the foot of p. 43, in segment 3).

Printed headings on these pages: 3.2 Dichoptic masking (p. 20); 3.3 Contrast variations of the correspondence problem (p. 24); 3.4 The Venetian blind effect (p. 26); 3.5 da Vinci stereopsis experiments of Gillam, Blackbum [sic, as printed], and Nakayama (1999) (p. 30); 3.6 Perceptual Closure (p. 30); 3.7 Stereopsis with opposite-contrast stimuli (p. 30). Section 3.1 (da Vinci stereopsis, Nakayama and Shimojo 1990) starts before p. 17 and its opening is in segment 1; only its continuation (Figs 6, 7) falls here.

This part is the simulation section of the paper. It runs the 3D sLAMINART model on the stereo displays of the psychophysics literature and shows, figure by figure, which depth plane and which surfaces the model produces. Each display is a grid of panels: input left and right, LGN, V1 monocular, V1 layer 3B binocular boundaries, V2 layer 4 boundaries, V2 layer 2/3 boundaries and V4 surfaces, for five depth planes (near, fixation, far, and the rest as drawn). The text argues in each case that the spiking boundary competition (disparity filter line-of-sight inhibition, long-range grouping, surface-to-boundary feedback) picks the percept the human observers reported. The explanations are qualitative. Cases given a full explanation are 3.1 (Fig. 6), 3.2 (Figs 8 to 9), 3.3 (Fig. 14) and 3.3 (Fig. 16); the others are declared "similar" or "omitted" in the text.

## Content by section

Section 3.1, continued (pp. 17 to 18; Figs 6 and 7). Variation of the da Vinci display of Fig. 5 (segment 1). The right edge of the thin bar in the right input fuses with the right edge of the thick bar at fixation, and the left edge fuses with the left edge of the thick bar in the far plane. The text says this happens when the thin bar of the right input is moved closer to the thick bar. The thick bar in the near plane forms the only closed V2 boundary early on and becomes a monocular surface. Its surface-to-boundary feedback (eqs 39 to 42, then 22) strengthens the near boundaries and depresses the binocularly fused far boundary, which frees the left edge of the thin bar at fixation to fire. The result is a closed thin-bar contour at fixation. Fig. 7 plots spiking dynamics of two V2 layer 2/3 cells for the left-edge midpoint: (a) the far-plane cell fires at about iteration 50 and again near 240, then is depressed before iteration 300; (b) the fixation-plane cell fires in a brief burst near 365 to 375, is silent until about 495, then fires intermittently to 1000. The text says this competition is "slightly different" from the rate model, in which weaker-input cells are active first and are suppressed later by the disparity filter.

Section 3.2, Dichoptic masking (pp. 20 to 24; Figs 8 to 13). Cites McKee et al. (1994) and McKee et al. (1995). Basic masking (Fig. 8): high-contrast bar to the left eye, low-contrast bar to the right; contrasts too different to fuse in V1; monocular boundaries from both eyes coincide in the near plane, which then fires first and depresses other depths; percept is one bar in the near plane. Release from masking (Fig. 9): high-contrast bar in both eyes, low-contrast bar in the right eye only; the high-contrast bar is fused in the far plane; far-plane right-bar boundaries fire first and depress fixation-plane cells. Fig. 10 gives dynamics for the left edge of the low-contrast bar: the far-plane cell (a) fires near 320, 390, 440 and then repeatedly to 1000; the near-plane cell (b) fires at the same times but is depressed after about 440. The text says this cell fires "after about 300 iterations". The percept is both bars in the far plane, which the text reads as release. Fig. 11 is the converse (low-contrast bar in both eyes, high-contrast bar in the left only), predicted to release the low-contrast bar. Fig. 12 is "return to masking" (high-contrast bar left; two low-contrast bars right): the high-contrast bar again masks the left bar of the right input. Fig. 13 is Panum's limiting case (three equal-contrast bars): the left bar fuses with both right bars and masks them equally. No dynamics plots for Figs 11 to 13.

Section 3.3, Contrast variations of the correspondence problem (pp. 24 to 28; Figs 14 to 18). Cites Smallman and McKee (1995) (three experiments). Control (Fig. 14): two equal high-contrast bars in each eye; percept is two bars, both in the far plane. The text explains a false match in the near V1 plane, and says the two far-plane vertical-edge sets cooperate through the disparity filter to inhibit the middle-bar representation. Fig. 15 is three identical bars per eye; the explanation is "similar and hereby omitted". Fig. 16 (first contrast variation): left bar of the left input has much lower contrast than the other three bars. Percept: low-contrast bar in the fixation plane, high-contrast bars in near and far planes. The text says the low-contrast bar cannot fuse with either right-eye bar, and the right bar of the left input matches both right-eye bars in V1 (near and far). The fixation plane is favoured by perceptual grouping, and the fixation-plane low-contrast bar depresses its counterparts in other depths. Fig. 17 gives the dynamics for the right-edge midpoint of the low-contrast bar: the fixation-plane cell (a) fires at about 320 and then repeatedly to 1000; the near-plane cell (b) fires at the same time (about 320) and is then depressed. Fig. 18 (second contrast variation: left bar of the left input much higher contrast than the other three): "explanation is similar and therefore omitted".

Section 3.4, The Venetian blind effect (pp. 26 to 29; Fig. 19). Cites Howard and Rogers (1995). Low-frequency grating to the left eye, high-frequency grating to the right; when fused, every second left bar corresponds to every third right bar. Fig. 19 shows the model's perceived Venetian blind percept in the top row. The explanation is "along the lines proposed by Cao and Grossberg (2005)" and omitted.

Section 3.5, da Vinci experiments of Gillam et al. (1999) (pp. 30 to 31; Figs 20 and 21). Fig. 20: right eye sees two thin bars, left eye one thick bar; model gives a thin bar in the near plane and another in the far plane, as Gillam et al. reported. Fig. 21: left eye one bar, right eye three bars; middle right-eye bar cannot fuse with any vertical edge of the left bar; model gives three surfaces, each at a different depth. Explanations said to be "very similar" to Cao and Grossberg (2005) and omitted.

Section 3.6, Perceptual closure (p. 30; Fig. 22). Introduced by Cao and Grossberg (2005). Rectangular frame to both eyes; a single bar of the same thickness to the right eye only, placed so the frame's edges fuse with the bar. Model percept: rectangular frame in a near plane and a single bar at fixation. Explanation omitted.

Section 3.7, Stereopsis with opposite-contrast stimuli (pp. 30 to 32; Figs 23 to 25 in part). Polarity-reversed stereogram of Grossberg and Howe (2003): black bar to the left eye, white bar to the right, same grey background; observers reported a black bar abutting a white bar in a far plane; model predicts this (Fig. 23). A variant with the black and white bars at corresponding retinal positions (Fig. 24, on p. 33 or later, in segment 3) is predicted to give no stable surface, as Grossberg and Howe reported. Nakayama and Shimojo (1990) polarity-reversed da Vinci stimuli (Fig. 25, bottom row middle two plots, on a page in segment 3): the model predicts a white thick bar in the near plane and a black thin bar in the far plane; explanation is the original Fig. 5 case with the thick bar's right edge fusing with the thin bar's left edge, because they have the same polarity. Figs 24 and 25 are cited in this segment's text but are printed outside pages 17 to 32; I did not view them.

## Architecture and mechanisms

Used here, described earlier in the paper (see Forward and backward references):
- V1 layer 3B binocular boundaries, V1 monocular boundaries from left and right inputs, and LGN cells that fire first (pp. 17, 20).
- V2 layer 4: receives monocular boundaries added to all depth planes along their lines of sight, plus binocular V1 boundaries in their own planes, plus surface-to-boundary feedback (p. 17, 20; eq. 22).
- V2 layer 2/3 bipole boundary cells with long-range grouping (eq. 23) and the disparity filter, which is line-of-sight inhibition (pp. 17, 26). The text calls this "slightly different" from the rate model: once the strongest cells fire, line-of-sight inhibition stops the weaker monocular cells from firing at all, where the rate model lets them fire first and suppresses them later (p. 17).
- Surface-to-boundary feedback from V4 filled-in surfaces to V2 layer 4 (eqs 39 to 42, pp. 18, 23).
- V4 surfaces: filling-in in regions fully enclosed by a connected boundary (pp. 18, 20, 21).
- Fixation plane favoured over other depth planes by perceptual grouping (pp. 18, 26).
- Self-scaling of firing (p. 18), which stops mutual depression between two cells that share a line of sight and both fire with feedback.
- Spike-dependent refractory period, term R (eq. 23 and 29), and exponentially decaying spike signals (p. 17 for eq. 22; eq. 41, as cited).

## Equations

No numbered or displayed equations appear on pp. 17 to 32. The text refers to eqs (22), (23), (31) to (38), and (39) to (42), but none is printed on these pages. Equation rows for this segment: 0. The equations are defined in segment 1 (full text, sections 2.6 onward; eq. 22 at 2.6, eq. 23 with the V2 layer 2/3 bipole text, eqs 31 to 36 with the filling-in gating text, eqs 39 to 41 with the surface contour feedback text). Labels are as cited in the text.

## Parameters

No constant is given a value on pp. 17 to 32. Figure axes (iterations 0 to 1000) are plot ranges, not parameters. The text says the cells in Figs 7, 10 and 17 fire "after about 300 iterations" or "less than 300 iterations"; these are reported outcomes. Parameters: 0.

## Figures and tables

Page is the page of the figure. Kind: simulation output unless stated.
- Fig. 6 (p. 17): simulation of da Vinci variant, six-row panel grid (V4 surfaces, V2 layer 2/3 binocular boundaries, V2 layer 4 binocular boundaries, V1 layer 3B binocular boundaries, LGN left and right with V1 monocular left and right in one row, input left and right). Five depth-plane columns. Simulation.
- Fig. 7 (p. 19): spiking dynamics of two V2 layer 2/3 cells, left-edge midpoint of the thin bar (a: far; b: fixation). Simulation.
- Fig. 8 (p. 20): basic dichoptic masking (McKee et al. 1994). Simulation.
- Fig. 9 (p. 21): release from dichoptic masking (McKee et al. 1995). Simulation.
- Fig. 10 (p. 22): spiking dynamics for Fig. 9's low-contrast bar left edge (a: far; b: near). Simulation.
- Fig. 11 (p. 23): variation of release from masking. Simulation.
- Fig. 12 (p. 24): return to masking. Simulation.
- Fig. 13 (p. 25): Panum's limiting case. Simulation.
- Fig. 14 (p. 25): control experiment of the correspondence problem (Smallman and McKee 1995). Simulation.
- Fig. 15 (p. 27): three identical bars per eye. Simulation.
- Fig. 16 (p. 27): first contrast variation (Smallman and McKee 1995). Simulation.
- Fig. 17 (p. 28): spiking dynamics for Fig. 16's right-edge midpoint (a: fixation; b: near). Simulation.
- Fig. 18 (p. 29): second contrast variation (Smallman and McKee 1995). Simulation.
- Fig. 19 (p. 29): Venetian blind (Howard and Rogers 1995). Simulation.
- Fig. 20 (p. 31): da Vinci stereopsis (Gillam et al. 1999). Simulation.
- Fig. 21 (p. 31): variant of Fig. 20. Simulation.
- Fig. 22 (p. 32): perceptual closure (Cao and Grossberg 2005 case). Simulation.
- Fig. 23 (p. 32): polarity-reversed stereogram (Grossberg and Howe 2003). Simulation.

Figures on these pages: 18. Figures in this segment cited but printed on later pages: 24 and 25 (segment 3).

## Simulations

Each figure above is one simulation of a stereo display run through the 3D sLAMINART network. The pages do not restate the grid, and neither the abstract (p. 2) nor the text layer gives a grid size; the five depth-plane columns are visible in Fig. 6 (p. 17). Input: the binocular displays drawn in the Input Left/Right rows. Reported: the V4 surface percept in the top row and the V2 layer 2/3 boundaries in the fifth row, with the depth plane each panel shows. Dynamics plots (Figs 7, 10, 17) show spike trains of single V2 layer 2/3 cells over 1000 iterations, with spikes at 1 and 0.5 levels; the text reports the iteration of first firing and depression. Parameter changes between simulations: only the input displays differ. Results: each simulation reproduces the percept the paper reports from the psychophysics, in qualitative terms. The paper gives no quantitative fit.

Simulations: 18 (figures above; the 15 display simulations and 3 dynamics plots).

## Claims, predictions, limits

Stated in these pages:
- The spiking model "correctly predicts" da Vinci stereopsis (Nakayama and Shimojo 1990, Fig. 5 and 6 variations), dichoptic masking and its release and return, Panum's limiting case, both Smallman and McKee contrast variations, the Venetian blind percept, the Gillam et al. cases, perceptual closure, and both polarity-reversed stereograms (Grossberg and Howe 2003; Nakayama and Shimojo 1990).
- The spiking disparity filter behaves differently from the rate model: weaker-input cells are suppressed without first firing (p. 17).
- Fixation-plane favour, long-range grouping and surface-to-boundary feedback are the mechanisms that choose the depth plane when competing boundaries have similar input (pp. 18, 23, 26).
- Limits in the text: the explanations for Fig. 15, Fig. 18, the Venetian blind, the Gillam variations, perceptual closure, and the polarity-reversed cases are declared similar to earlier work and omitted. Results are qualitative: the test is agreement with the percept the observers reported, and the paper gives no quantitative psychophysical comparison in these pages.

## Relations

Works this text builds on, extends, or contrasts with, cited as printed:
- Cao and Grossberg (2005): the rate-based 3D LAMINART model being converted; the perceptual closure case is "introduced by" them; the Venetian blind, da Vinci variations, and perceptual closure explanations are "along the lines" or "similar to" theirs.
- Nakayama and Shimojo (1990): da Vinci stereopsis, Figs 5, 6, 25.
- McKee et al. (1994): basic dichoptic masking, Fig. 8.
- McKee et al. (1995): release, return and Panum's case, Figs 9 to 13.
- Smallman and McKee (1995): contrast variations of the correspondence problem, Figs 14 to 18.
- Howard and Rogers (1995): Venetian blind effect, Fig. 19.
- Gillam, Blackbum [sic], and Nakayama (1999): da Vinci variants, Figs 20 and 21.
- Grossberg and Howe (2003): polarity-reversed stereogram, Figs 23 and 24.
- Rate-based filling-in with a steady-state diffusion gate, which the spiking model replaces with a habituating gate. This is not on pp. 17 to 32; the full text states it in segment 1 (line 164 of the full text).

## Forward and backward references

Backward (defined earlier in the paper, as found in full_text, `/private/tmp/claude-501/-Users-hal-hildebrand-git-dyad/bd8b7142-99ce-493a-9bbf-799f22621b7a/scratchpad/corpus/text/1.12.438.md`):
- Eq. (22) (surface-to-boundary feedback into V2 layer 4 cells): full text, section 2.6 (V2 layer 4 binocular cells), line 150.
- Eq. (23) (V2 layer 2/3 bipole cell membrane, with the line-of-sight term P-hat and refractory term R): full text, V2 layer 2/3 bipole text, lines 482 to 524.
- Eqs (31) and (32) (filling-in membrane for V4 surfaces) and (36) (boundary-gating dynamics, not integrate-and-fire): full text, filling-in text, lines 555 to 570.
- Eqs (39) to (42) (surface contour signals from V2 monocular surfaces and their exponential-decay spike form): full text, lines 574 to 591.
- Eqs (34) and (35) (left and right input terms to V4 cells) and (12), (13) (kernels G+/G-): full text, lines 584 and 603.
- Term R and refractory period in eqs (23) and (29): full text, line 482.

Forward (what later parts depend on from here): segment 3 (pp. 33 to 47) holds the remaining Figs 24 and 25, the discussion of the simulations and the conclusions, and the bibliography. The text here says the spiking conversion is general ("unlumped" spiking neurons preserving analog properties) and points to VLSI embodiment; those claims are not argued on these pages.

## Page log

page_view: p. 17 — Fig. 6 (da Vinci variant simulation, panel grid), text of Section 3.1 continued. Text layer and image agree.
page_view: p. 18 — text only, Section 3.1 continued (feedback competition, final V2 boundaries, Fig. 5 fifth row).
page_view: p. 19 — Fig. 7 (a and b), spiking dynamics of two V2 layer 2/3 cells.
page_view: p. 20 — Fig. 8 (dichoptic masking, panel grid); text of Section 3.2 start.
page_view: p. 21 — Fig. 9 (release from masking, panel grid); text of Section 3.2 continued.
page_view: p. 22 — Fig. 10 (a and b), spiking dynamics of two cells, Fig. 9 bar.
page_view: p. 23 — Fig. 11 (variant release, panel grid); text of Section 3.2 continued.
page_view: p. 24 — Fig. 12 (return to masking, panel grid); text of Section 3.3 start.
page_view: p. 25 — Fig. 13 (Panum's limiting case) and Fig. 14 (control experiment), panel grids.
page_view: p. 26 — text only, Section 3.3 continued and Section 3.4 start (Venetian blind).
page_view: p. 27 — Fig. 15 (three bars per eye) and Fig. 16 (first contrast variation), panel grids.
page_view: p. 28 — Fig. 17 (a and b), spiking dynamics of two cells, Fig. 16 bar.
page_view: p. 29 — Fig. 18 (second contrast variation) and Fig. 19 (Venetian blind), panel grids.
page_view: p. 30 — text only, Sections 3.5, 3.6 and 3.7 (Gillam, closure, polarity reversal).
page_view: p. 31 — Fig. 20 (da Vinci, Gillam) and Fig. 21 (variant), panel grids.
page_view: p. 32 — Fig. 22 (perceptual closure) and Fig. 23 (polarity-reversed stereogram), panel grids.

## Segment check

Counted: 0 numbered or displayed equations, 0 parameter tables, 0 parameter values on pp. 17 to 32 (text layer read in full; rendered pages 17, 19, 22 and 28 as images at 200 dpi, and no equation appears on them). 18 figures (Figs 6 to 23) and 6 printed section headings (3.2 to 3.7, with 3.1 continuing from segment 1), all matching the Scope paragraph.

Checked against the page images: Fig. 6 layout (corrected, see below); Fig. 7 a and b (far cell at about 50 and 240, silent after about 300; fixation cell burst near 365 to 375, silent to about 495, then intermittent to 1000); Fig. 10 a and b (both cells first fire at about 315, 390 and 440; near cell silent after 440); Fig. 17 a and b (fixation cell first fires at about 315 and then repeatedly to 1000; near cell fires once and is depressed). The Fig. 7 b timing was off and is corrected above; the Fig. 6 row description and the rest match.

Added: nothing. Every page 17 to 32 has a page log line.

Corrected: Fig. 6 row description, from "six-row panel grid" listing seven items (input, LGN, V1 monocular, V1 3B binocular, V2 layer 4, V2 layer 2/3, V4 surfaces) to six rows: V4 surfaces; V2 layer 2/3 binocular boundaries; V2 layer 4 binocular boundaries; V1 layer 3B binocular boundaries; LGN left and right with V1 monocular left and right sharing one row; input left and right. The LGN and V1 monocular panels share one row, and the figure has five depth-plane columns.
