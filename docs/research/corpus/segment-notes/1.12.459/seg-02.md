# Grossberg and Williamson (1998), segment 2 of 4: PDF pp. 18 to 34 (printed pp. 13 to 29)

## Scope

PDF pages 18 to 34, printed pages 13 to 29, plus the first printed page of the Appendix (PDF 30, printed 25). Every page of the segment was viewed as an image; equation pages (PDF 23, 30 to 34) were read at 200 dpi. None of these pages is bibliography. The reference list begins on PDF 41 and belongs to segment 3 or 4.

Section headings as printed, with printed page (PDF page):

- Neurophysiological Data and Simulations (13; PDF 18)
- Projection Field vs. Receptive Field (13 to 14; PDF 18 to 19)
- Cortical Point Spread Functions (14 to 15; PDF 19 to 20)
- Psychophysical Data and Simulations (15; PDF 20)
- Illusory Contour Formation (15; PDF 20)
- Contour Sensitivity to Spatial Context (15 to 16; PDF 20 to 21)
- Contour Sensitivity to Support Ratio (16 to 17; PDF 21 to 22)
- Mapping Network Activity into Illusory Contour Clarity (18; PDF 23)
- Detection Threshold Context-Sensitivity (18; PDF 23)
- Contrast-Sensitive Temporal Dynamics of Perceptual Grouping (18 to 19; PDF 23 to 24)
- Destabilization of Perceptual Grouping by Unbalanced Excitation and Inhibition (19 to 20; PDF 24 to 25)
- Destabilization of Development by Unbalanced Excitatory and Inhibitory Learning (20; PDF 25)
- DISCUSSION (21 to 24; PDF 26 to 29)
- Comparison with other models (22 to 24; PDF 27 to 29)
- APPENDIX, Model Equations (25 to 29; PDF 30 to 34), with run-in subsections Retina, Lateral Geniculate Nucleus, Cortical Simple Cells, Layer 6 Cells, Layer 4 Inhibitory Interneurons, Layer 2/3 Complex Cells and Long-Range Horizontal Connections, Layer 2/3 Disynaptic Inhibitory Interneurons, Parameters for Equations (3)-(28), Development of Layer 2/3 Excitatory Horizontal Axons.

This part of the report gives the simulation results and the discussion, then the full appendix of equations for the model through the start of the developmental laws. It states the adult model's grouping and psychophysical results, and reports the stability and destabilization runs. The Discussion argues that the same balanced rules explain development, adult grouping, attention and learning. The Comparison section sets the model against Li (1998), Stemmler et al. (1995), Somers et al. (1998), Yen and Finkel (1998), and Crick and Koch (1998).

## Content by section

Neurophysiological Data and Simulations (PDF 18 to 19). Projection field vs. receptive field: the authors say the anatomical projection field of a layer 2/3 cell is much larger than its classical receptive field. They cite Fitzpatrick (1996) for tree shrew, with projections over 2 mm (about 15 degrees eccentricity) against receptive fields under 5 degrees, and Das and Gilbert (1995) for cat optical point spread, about 20 times the spiking distribution. Figure 5 compares the tree shrew polar plot with the model's projection field, which is qualitatively anisotropic like the data; the model's classical receptive field is much smaller than its projection field, which the authors attribute to the bipole requirement not being met for subthreshold long-range activity. Cortical point spread: Grinvald et al. (1994) in macaque, with an asymmetric exponential (space constants 3.0 mm perpendicular to OD columns, 1.5 mm parallel). The authors use 1.5 mm because the model is monocular, and map 450 micrometers parallel and 900 micrometers perpendicular to OD columns per hypercolumn (text on PDF 19). Figure 6 shows the model PSF matching the exponential to four hypercolumns. Model horizontal projections are capped at four hypercolumns by parameter choice for tractability.

Psychophysical Data and Simulations (PDF 20 to 21). Adult grouping is simulated on the developed network without further change. Illusory Contour Formation (Figure 7): the input is a 5 by 5 square and a 5 by 3 rectangle separated by a 5 pixel gap. Layer 4 detects edges with end-stopping at corners; layer 2/3 groups the two tops (Case 2, colinear with a small gap) and does not group the non-colinear lower edges (Case 3). The authors read this as bipole grouping realized after development. Spatial impenetrability (Figure 8): two aligned vertical bars group vertically; a row of horizontal squares in the gap groups horizontally and suppresses the vertical grouping. The authors attribute this to cross-orientation inhibition in layers 2/3 and 4 and cite Kapadia et al. (1995) and von der Heydt et al. (1984). Figure 9 (support ratio): top, the model curve rises with support ratio as in Shipley and Kellman (1992); bottom, the model shows an inverted-U against bar density, as in Lesher and Mingolla (1993) (Kanizsa square from four pacman inducers, bar widths 5, 9 and 17 pixels in the legend). The model cannot form illusory contours when the support ratio falls below 0.5. The authors list the simplifications responsible: parameters limit horizontal extent, V1 only, and no cortical magnification (van Essen et al., 1984). The Shipley and Kellman and Lesher and Mingolla simulations used 2 pixel bars with a 4 pixel gap (text on PDF 22, the bar-width statement).

Mapping Network Activity into Illusory Contour Clarity (PDF 23): Equation (1) maps layer 2/3 gap activity to an illusory contour clarity score (ICC). The scale constant rho is 0.85, a fit to both data sets (printed on this page). Cmax and Cmin are the maximum and minimum of the clarity scale, defined in prose with no numerical values printed. Equation (2) defines the gap average of suprathreshold layer 2/3 activity.

Detection Threshold Context-Sensitivity (PDF 23): Gabor flanking patches after Polat and Sagi (1993). Overlapping flanks raise the target threshold by mutual inhibition or lower signal-to-noise. Non-overlapping flanks lower it below baseline. The authors simulate only non-overlapping flanks to avoid noise in the target measurement. The largest reduction is at 5 pixel separation and baseline returns by 9 pixels (Figure 10). They attribute the mismatch at large separations to model simplifications.

Contrast-Sensitive Temporal Dynamics (PDF 23 to 24): input is the Figure 7a stimulus. Case 1 (object edge): layer 4 has an initial burst largely attenuated by later layer 4 interneuron inhibition from layer 6, and higher input gives an earlier peak and higher plateau (Figure 11). Case 2 (gap between colinear edges): layer 2/3 stabilizes above the output threshold Gamma = 0.1 at all three contrasts, so a contour forms (Figure 12 top). Case 3 (gap next to one edge): layer 2/3 stabilizes below threshold at all three contrasts (Figure 12 bottom). In Cases 2 and 3 the layer 4 cell stays inactive because there is no bottom-up input at the gap, so only layer 2/3 is plotted. Plateau values are in the figures, not the text.

Destabilization of Perceptual Grouping (PDF 24 to 25): the bipole rule needs layer 2/3 cells without colinear support on both sides to stay subthreshold. This is enforced by layer 6 to 4 interneuron inhibition onto layer 4 and by layer 2/3 disynaptic inhibition. Figure 13 (top): layer 6 to 4 inhibition (W+ coefficient) reduced to 0.5 keeps the bipole rule; reduced to 0.4 the layer 2/3 cell becomes active and the bipole property is lost, after which activity slowly spreads from line ends and corners. Figure 13 (bottom): layer 2/3 disynaptic inhibition (T+ coefficient) at 1.0 and 0.7 keeps the cell subthreshold; 0.5 gives a low stabilized rate; 0.4 gives more activity and loss of the bipole property. The text states "about half" and "60 percent" for the reductions; the legends give coefficients 0.5 and 0.4 for W+ and 0.7, 0.5 and 0.4 for T+. The printed Figure 13 caption on PDF 66 reads only "Figure 13:", so it gives no reduction labels to compare with the legends. The text of the bottom panel says a 30 percent cut leaves the cell subthreshold; the 0.7 legend curve settles near 0.09, below the output threshold 0.1, which agrees with the text (checked on the PDF 66 image). The authors conclude the balance across layers is robust over a broad parameter range.

Destabilization of Development (PDF 25): with reduced layer 4 or layer 2/3 inhibition, excitatory learning under equations (29) and (33) runs away, and cortical development and adult learning spiral out of control. The key parameters guaranteeing stability are C3 (eq 38) and tau (eq 35). W+ and T+ kernels must reach large enough values. The Discussion and Comparison sections are the authors' interpretation and predictions, not new simulations.

DISCUSSION (PDF 26 to 29): summarizes the model as a developmental account of horizontal and interlaminar connections, with the claim that developmental stability, adult grouping, attention and perceptual learning share mechanisms. It proposes that layer 6 to 4 input is modulatory (it can modulate but not fully activate layer 4) and cites Wittmer, Dalva and Katz (1997) for weak ferret layer 6 to 4 drive, Hupe et al. (1997) for V2 feedback modulating but not creating center-surround effects in V1, and Gross­berg (1999) for folded feedback (Grossberg 1999 cited in the text as "folded feedback"). It sets out predictions, labelled as tests (PDF 27): layer 4 cells are not supraliminally activated by LGN to 6 to 4 input alone; top-down V1 to LGN feedback helps stabilize disparity tuning development in the critical period; a layer 2/3 horizontal grouping in V2 can inhibit vertically oriented simple cells at the midpoint of the grouping in V1 layer 4. It argues against the Crick and Koch (1998) no-strong-loops hypothesis (PDF 29), citing theorems for strong excitatory feedback converging to stable states.

Comparison with other models (PDF 27 to 29): grouping models that do not address illusory contours (Stemmler et al., 1995; Li, 1998; Somers et al., 1998; Yen and Finkel, 1998) are said to miss neurophysiological data (von der Heydt et al., 1984; Sheth et al., 1996). Layer 2/3 bipole cells respond to real and illusory contours and connect along the receptive field axis (Bosking et al., 1997; Schmidt et al., 1997a), against Peterhans and von der Heydt (1991). The model allows a high-contrast item to group while its response is suppressed, as in Polat et al. (1998); the paper says the lateral-facilitation models cannot do this, citing Elder and Zucker (1998). Li (1998) is contrasted for lacking layer 6 surround inhibition, which the authors say enhances boundaries at line ends and corners.

## Architecture and mechanisms (with page)

Retina (PDF 30, eqs 3 to 5): ON cells are on-center off-surround with narrow center and Gaussian surround (sigma1); OFF cells are the mirror image. Both are gain-controlled by layer 6 feedback at the LGN (PDF 30 to 31).

LGN (PDF 30, eqs 6 to 9): ON and OFF cells are membrane equations (6, 7) with on-center off-surround interaction and layer 6 feedback as on-center (A, eq 8) and off-surround (B, eq 9) gain. The authors say the feedback selects LGN cells that drive V1 cells and strengthens line-end responses (PDF 31).

Layer 4 simple cells (PDF 31 to 32, eqs 10 to 17): Gaussian receptive fields offset right and left (sigma2, theta = pi k / 2 for vertical and horizontal, eqs 10, 11); ON and OFF inputs paired by like orientation (eqs 12, 13); mutual inhibition between opposite polarities (eqs 14, 15). Opposite polarity outputs are pooled (eq 16), and the sparse-sampling correction (eq 17) subtracts terms that the authors say can be removed with faster computers. The pooling is a simplification of layer 2/3 complex cells pooling in vivo (Alonso and Martinez, 1998).

Layer 4 excitatory cells and interneurons (PDF 32, eqs 20, 21, 25): excitatory cells are driven by pooled LGN signal C, on-center layer 6 input x, and layer 6 driven off-surround through layer 4 interneurons m with weights W+ (PDF 32). Interneurons get on-center input from layer 6 through a quadratic term eta^2 x^2 and recurrent inhibition with W- (eq 25, PDF 33). The quadratic term is said to act like high thresholds and steep activity functions (Stemmler et al., 1995; Somers et al., 1998).

Layer 6 (PDF 32 to 33, eqs 22 to 24): layer 6 receives oriented LGN input C and feedback z from layer 2/3 complex cells through the threshold function F (eq 23), with threshold Gamma. The authors say layer 6 cells show polarity-independent components (Ringach et al., 1999).

Layer 2/3 pyramidal cells (PDF 33, eq 26): excited by layer 4 at the same position (lambda [y]+) and by long-range horizontal input H times F(z); inhibited by disynaptic interneuron activity through T+ (short-range inhibition, developed from zero). The text says unsupported cells receiving one-sided horizontal input do not exceed threshold Gamma and cannot propagate the grouping signal (PDF 33 to 34).

Horizontal kernel (PDF 34, eq 27): H = U V, the product of axonal strength U and synaptic weight V. Both develop from zero (PDF 34).

Layer 2/3 disynaptic interneurons (PDF 34, eq 28): excited by horizontal input, inhibited by each other through T-. The authors say cells that receive strong horizontal excitation from two sides can exceed threshold and help keep themselves and their neighbours above threshold despite the time-lagged rise in disynaptic inhibition (PDF 34). They cite Hirsch and Gilbert (1991, Figure 3) for nonlinear layer 2/3 properties like those of F in eq (23).

Growth (PDF 34, eq 29): an activity-dependent axonal growth rule with total axonal resource U_total and competition psi; the morphogenetic gradient and the growth window come on PDF 35 (outside the segment).

Other mechanisms named in the text: folded feedback through layer 5 to layer 6 to layer 4 (PDF 21 to 22 text); spatial impenetrability through cross-orientation inhibition in layers 2/3 and 4 (PDF 21); the bipole rule (PDF 19 to 20); top-down LGN feedback (PDF 30 to 31).

## Equations

Every numbered equation printed on PDF 23 and 30 to 34 is in the table. The transcription was read from the 200 dpi page images. Labels are as printed. Equation (16) is printed on PDF 32. Equation (24) is printed on PDF 33 (the text layer omits it).

| Label | What it defines | Equation as printed | Variables | PDF page |
|---|---|---|---|---|
| (1) | Illusory contour clarity from mean gap activity | ICC = rho (Cmax - Cmin) zbar + Cmin | rho scale (0.85); Cmax, Cmin clarity scale extremes; zbar gap mean | 23 |
| (2) | Gap mean of suprathreshold layer 2/3 activity | zbar = sum over gap [z_ij - Gamma]+ / sum over gap 1 | z_ij layer 2/3 activity; Gamma threshold | 23 |
| (3) | Retinal ON activity at equilibrium | u+_ij = I_ij - sum_pq G_pq(i,j,sigma1) I_pq | I input; sigma1 | 30 |
| (4) | Retinal OFF activity at equilibrium | u-_ij = -I_ij + sum_pq G_pq(i,j,sigma1) I_pq | same | 30 |
| (5) | Two-dimensional Gaussian kernel | G_pq(i,j,sigma) = [1/(2 pi sigma^2)] exp{ -[1/(2 sigma^2)] ((p-i)^2 + (q-j)^2) } | sigma | 30 |
| (6) | LGN ON membrane equation | (1/delta_C) d v+_ij / dt = -v+ + (1 - v+) [u+]+ (1 + A_ij) - (v+ + 1) B_ij | delta_C; A, B feedback gains | 30 |
| (7) | LGN OFF membrane equation | (1/delta_C) d v-_ij / dt = -v- + (1 - v-) [u-]+ (1 + A_ij) - (v- + 1) B_ij | same, OFF | 30 |
| (8) | Layer 6 on-center gain to LGN | A_ij = C1 sum_r x_ijr | C1; x layer 6 activity | 30 |
| (9) | Layer 6 off-surround gain to LGN | B_ij = C2 sum_pqr G_pq(i,j,sigma1) x_pqr | C2 | 31 |
| (10) | Right-offset Gaussian sum of LGN input to layer 4 | R^pm_ijk = sum_pq [v^pm_pq]+ G_pq(i + sigma2 sin theta, j - sigma2 cos theta, sigma2), theta = pi k/2 | k orientation (1 vertical, 2 horizontal); sigma2 | 31 |
| (11) | Left-offset Gaussian sum | L^pm_ijk = sum_pq [v^pm_pq]+ G_pq(i - sigma2 sin theta, j + sigma2 cos theta, sigma2) | as (10) | 31 |
| (12) | ON and OFF pairing, right form | S^R_ijk = R+_ijk + L-_ijk | | 31 |
| (13) | Pairing, left form | S^L_ijk = R-_ijk + L+_ijk | | 31 |
| (14) | Mutual inhibition, first polarity | gamma [S^R_ijk - S^L_ijk]+ | gamma = 10.0 | 31 |
| (15) | Mutual inhibition, second polarity | gamma [S^L_ijk - S^R_ijk]+ | | 31 |
| (16) | Pooled simple cell output, before sparse-sampling terms | C_ijk = gamma [S^R_ijk - S^L_ijk]+ + gamma [S^L_ijk - S^R_ijk]+ | | 32 |
| (17) | Pooled output with sparse-sampling correction | C_ijk = gamma [S^R - S^L]+ + gamma [S^L - S^R]+ - omega [S+_ijk - S-_ijk]+ - omega [S-_ijk - S+_ijk]+ | omega = 6.0 | 32 |
| (18) | ON pooled sum | S+_ijk = R+_ijk + L+_ijk | | 32 |
| (19) | OFF pooled sum | S-_ijk = R-_ijk + L-_ijk | | 32 |
| (20) | Layer 4 excitatory membrane equation | (1/delta_C) d y_ijk/dt = -y + (1 - y) [C_ijk + eta x_ijk] - (y + 1) sum_pqr W+_pqrijk m_pqr | eta = 2.0; W+ layer 6 to 4 kernel | 32 |
| (21) | Layer 4 equilibrium, used in simulations | y_ijk = [C_ijk + eta x_ijk - sum_pqr W+_pqrijk m_pqr] / [1 + C_ijk + eta x_ijk + sum_pqr W+_pqrijk m_pqr] | | 32 |
| (22) | Layer 6 membrane equation | (1/delta_C) d x_ijk/dt = -x + (1 - x) [alpha C_ijk + phi F(z_ijk, Gamma)] | alpha = 0.5; phi = 2.0 | 33 |
| (23) | Feedback threshold function | F(z, Gamma) = z if z > Gamma; 0 otherwise | Gamma = 0.1 | 33 |
| (24) | Layer 6 equilibrium, used in simulations | x_ijk = [alpha C_ijk + phi F(z_ijk, Gamma)] / [1 + alpha C_ijk + phi F(z_ijk, Gamma)] | | 33 |
| (25) | Layer 4 inhibitory interneuron | (1/delta_C) d m_ijk/dt = -m_ijk + eta^2 x_ijk^2 - m_ijk sum_pqr W-_pqrijk m_pqr | W- layer 6 to 4 interneuron kernel | 33 |
| (26) | Layer 2/3 pyramidal cell | (1/delta_C) d z_ijk/dt = -z_ijk + (1 - z_ijk) ( lambda [y_ijk]+ + [sum_pqr H_pqrijk F(z_pqr, Gamma) - sum_r T+_rk s_ijr]+ ) | lambda = 1.25 | 33 |
| (27) | Horizontal kernel | H_pqrijk = U_pqrijk V_pqrijk | U axonal strength; V synaptic weight | 34 |
| (28) | Layer 2/3 disynaptic interneuron | (1/delta_C) d s_ijk/dt = -s_ijk + sum_pqr H_pqrijk F(z_pqr, Gamma) - s_ijk sum_r T-_rk s_ijr | T- inhibitory weights | 34 |
| (29) | Axonal growth rule | (1/delta_A) d U_pqrijk/dt = F(z_pqr, Gamma) [ (U_total - sum_IJK U_pqrIJK) z_ijk A(E_pqrijk) - psi U_pqrijk sum_{IJK != ijk} z_IJK A(E_pqrIJK) ] | U_total total growth; psi competition; A morphogenetic gradient, E growth distance | 34 |

Equation (29) is the last equation printed on this segment. Eqs (30) to (40) are on PDF 35 to 38 (outside this segment).

## Parameters

Printed on PDF 34 (printed p. 29), under "Parameters for Equations (3)-(28)", as the values used in all simulations except those varied for robustness:

| Symbol | Value | Used in |
|---|---|---|
| sigma1 | 1.0 | retinal and LGN kernels, eqs (3) to (9) |
| gamma | 10.0 | mutual inhibition, eqs (14), (15), (16), (17) |
| omega | 6.0 | sparse-sampling correction, eq (17) |
| Gamma | 0.1 | threshold in F, eq (23); output threshold in Figures 12 and 13 text |
| C1 | 1.5 | layer 6 on-center gain to LGN, eq (8) |
| C2 | 0.075 | layer 6 off-surround gain to LGN, eq (9) |
| sigma2 | 0.5 | simple cell Gaussian offsets, eqs (10), (11) |
| delta_C | 0.25 | time constant in eqs (6), (7), (20), (22), (25), (26), (28) |
| alpha | 0.5 | layer 6 equation, eqs (22), (24) |
| phi | 2.0 | layer 6 equation, eqs (22), (24) |
| eta | 2.0 | layer 4 on-center and interneuron input, eqs (20), (21), (25) |
| lambda | 1.25 | layer 2/3 pyramidal cell, eq (26) |

The paper gives these values without saying which are fitted. The ICC scale rho = 0.85 (PDF 23, eq 1) is a fit to both data sets (stated). Cmax and Cmin have no values printed. The text says an intracellular process "calibrates" the growth amount U_total and nothing else; no calibration rule is printed (PDF 34). The text does not say the disynaptic weights are calibrated.

Constants on this segment that the author does not fix explicitly: the simulation's time step is not printed on these pages. The text says the model equations were solved at equilibrium (PDF 30), with equations (21) and (24) used in place of (20) and (22) in simulations (PDF 32, 33).

## Figures and tables

The figure bodies are on PDF 54 to 67, outside this segment. These pages carry only the figure labels and the text that discusses each figure. The entries below are what the text says each figure shows; no figure body was read in this segment. The Figure 13 legend coefficients and plotted values quoted in the Simulations and Destabilization text are from the earlier note, not from these pages.

Figure 5 (PDF 18; printed 13): tree shrew polar plot of a layer 2/3 projection field (data, Fitzpatrick 1996) beside the model's projection field after development (simulation, two orientations). Data and simulation.

Figure 6 (PDF 19; printed 14): model cortical point spread vs. the Grinvald et al. (1994) exponential, out to four hypercolumns. Data and simulation.

Figure 7 (PDF 20; printed 15): input 5 by 5 square and 5 by 3 rectangle with 5 pixel gap; layer 4 and layer 2/3 suprathreshold activity. Simulation.

Figure 8 (PDF 21; printed 16): two aligned bars, with and without a row of squares in the gap; layer 2/3 activity. Simulation.

Figure 9 (PDF 21; printed 16): top, model curve against Shipley and Kellman (1992) data (support ratio); bottom, model against Lesher and Mingolla (1993) data (bar density, inverted-U). Data and simulation.

Figure 10 (PDF 23; printed 18): Gabor inducer images and the target detection threshold against separation of non-overlapping flanks, with Polat and Sagi (1993) reference. Simulation with data comparison; plotted values not in text.

Figure 11 (PDF 24; printed 19): Case 1 layer 4 and layer 2/3 activity over time for three input levels. Simulation.

Figure 12 (PDF 24 to 25; printed 19): Case 2 (top) and Case 3 (bottom) layer 2/3 activity over time at three input levels, with output threshold 0.1. Simulation.

Figure 13 (PDF 25; printed 20): Case 3 layer 2/3 activity over time with reduced W+ (top) and reduced T+ (bottom) coefficients. Simulation. Legends: W+ 1.0, 0.5, 0.4; T+ 1.0, 0.7, 0.5, 0.4.

Figure 14 (label on PDF 30; figure on PDF 67, outside this segment): the label sits under equation (5) on PDF 30, and the text cites Figures 14a and 14b on PDF 30 and 31 for the kernels. The figure itself is not on these pages.

Figures 1 to 4 and Table 1 are outside this segment.

## Simulations

Simulations described on these pages, all on the developed network after training (training itself is on PDF 35 to 40, outside this segment). The numerical readings attached to items 1, 4 to 8 are from the earlier note and the figure pages outside this segment, not from these pages:

1. Projection field shape (Figure 5): the model's layer 2/3 projection field after development, with the classical receptive field dashed. Reported: anisotropic field, qualitatively matching Fitzpatrick; no numbers in text.
2. Cortical PSF (Figure 6): the model's PSF from the central hypercolumn, matched to the Grinvald exponential out to four hypercolumns. Reported: close match; cap at four hypercolumns by parameter choice.
3. Illusory contours (Figures 7, 8): inputs in Figure 7a and the Figure 8 bar and square inputs. Reported: Case 2 groups, Case 3 does not; a horizontal square grouping suppresses the vertical bar grouping.
4. Support ratio (Figure 9): inducer length vs. gap (monotonic rise) and bar density (inverted-U). Inputs: pacman inducers, radius 128 pixels, square side 384 pixels, bar widths 5, 9 and 17 pixels for Lesher-Mingolla; 2 pixel bars with gap decreasing from 3 to 0 for Shipley-Kellman. Reported: monotonic rise; inverted-U. Model fails below support ratio 0.5.
5. Gabor flank detection (Figure 10): non-overlapping flanks at separations varied from overlap to 9 pixels. Reported: largest threshold reduction at 5 pixels, baseline at 9.
6. Temporal dynamics (Figures 11, 12): Figure 7a input at three input levels for Cases 1 to 3. Reported: rise time and plateau increase with input; Case 2 stays above threshold 0.1, Case 3 below.
7. Destabilization by reduced layer 6 to 4 inhibition (Figure 13 top): W+ coefficients 1.0, 0.5, 0.4. Reported: 1.0 settles near 0.05, 0.5 near 0.09, 0.4 climbs to about 0.37 by t = 30. Text: 50 percent reduction keeps the bipole rule; 60 percent loses it.
8. Destabilization by reduced layer 2/3 disynaptic inhibition (Figure 13 bottom): T+ coefficients 1.0, 0.7, 0.5, 0.4. Reported: reduced curves end between about 0.09 and 0.18, against about 0.05 at full strength; 0.4 loses the bipole property.

The text gives no protocol for the Figure 13 runs beyond the coefficient changes.

## Claims, predictions, limits

Claimed by the authors: the model reproduces projection field and receptive field differences, the PSF, the illusory contour clarity against support ratio, the flanking threshold result, the temporal build-up of grouping, and the bipole property (PDF 18 to 25). Claimed: a balance of excitation and inhibition across layers 6, 4 and 2/3 keeps development stable and grouping selective (PDF 25). Claimed: the same mechanisms control adult attention and learning (PDF 26 to 27).

Predictions stated in these pages (PDF 26 to 27): the balanced layer 6 to 4 on-center off-surround modulates layer 4 but cannot by itself fully activate it; the layer 6 to 4 modulatory circuit is used by top-down signals to prime V1 layer 4; direct LGN input is needed to fire layer 4.

Limits stated by the authors (PDF 22 and 23): V1 only, V2 by extension; two orientations; no cortical magnification; horizontal projections capped at four hypercolumns; illusory contours fail below support ratio 0.5. Simplifications named in the Methods are said not to affect the results, except the sparse-sampling terms of eq (17), which they say can be dropped with faster computers (PDF 32).

## Relations

Builds on or extends (as cited in these pages): Grossberg and Mingolla (1985, 1987); Gove, Grossberg and Mingolla (1995); Grossberg, Mingolla and Ross (1997) (PDF 27, 28); Grossberg and Raizada (2000) (for simulations of Polat et al. data, PDF 28); Grossberg (1999) for folded feedback (PDF 26).

Contrasted with: Li (1998) (PDF 28, 29; no layer 6 surround); Stemmler, Usher and Niebur (1995) and Somers et al. (1998) (lateral facilitation only, PDF 28); Yen and Finkel (1998) (no illusory contours, PDF 28); Crick and Koch (1998) (no-strong-loops, PDF 29); Peterhans and von der Heydt (1991) (orthogonal horizontal connections, PDF 28); Elder and Zucker (1998) (high-contrast grouping, PDF 28).

Cited as support: Polat et al. (1998) (PDF 28); Hess, Dakin and Field (1998) (PDF 28); Ringach et al. (1999) (PDF 32); Wittmer, Dalva and Katz (1997) (PDF 27); Hupe et al. (1997) (PDF 27); Hirsch and Gilbert (1991) (nonlinear layer 2/3 properties, PDF 34).

## Forward and backward references

Symbols used here and defined elsewhere, in the text of later pages:

- W+ and W- kernels in eqs (20), (25): learning laws in eqs (37), (38) on PDF 38, with spatial window (39) and averaging (40) on PDF 38. Outside this segment.
- H_range, W_range, delta_A, delta_V, delta_W, U_total, psi, kappa, beta, C3, tau, epsilon: developmental parameters on PDF 39 (printed p. 34); and the growth and learning laws (30) to (36) on PDF 35 to 38. Outside this segment.
- A(E) and E_pqrijk in eq (29): morphogenetic gradient (31) and growth distance (30) on PDF 35.
- The learning gate B(E) on PDF 36, eq (34).
- The Figure 14 kernels on PDF 67.

I did not check these locations against full_text; they come from the printed reference points above.

Later parts depend on this segment for: the developmental equations (29) and (33) that use F and the layer 2/3 output (on PDF 34 to 36); the stability claim (on PDF 25) that C3 and tau in equations (38) and (35) control the balance; and the Discussion predictions (PDF 26 to 27), which the later simulations are said to test.

## Page log

page_view: p. 18 (printed 13): Figure 5 polar plot and model projection field; projection vs receptive field text.
page_view: p. 19 (printed 14): PSF text, Figure 6 label, bipole text; 450 and 900 micrometer hypercolumn metric.
page_view: p. 20 (printed 15): Figure 7 input and text; Figure 8 label; cross-orientation inhibition (Grossberg and Mingolla 1985 cited).
page_view: p. 21 (printed 16): Figure 8 caption and text; Shipley and Kellman support ratio text; Figure 9 label.
page_view: p. 22 (printed 17): support ratio limit 0.5; Lesher and Mingolla stimulus (pacman, Kanizsa, 384 pixel side).
page_view: p. 23 (printed 18): eq (1) ICC with rho = 0.85; eq (2) gap mean; Gabor detection text; Figure 10 label.
page_view: p. 24 (printed 19): Figures 11 and 12 text, Cases 1 to 3, output threshold 0.1.
page_view: p. 25 (printed 20): Figure 13 top and bottom text; destabilization of development; C3 and tau named.
page_view: p. 26 (printed 21): Discussion, folded feedback, layer 6 modulation, predictions; no equations.
page_view: p. 27 (printed 22): Discussion (attention, V2 feedback, Hupe et al. 1997), direct layer 4 inputs; no equations.
page_view: p. 28 (printed 23): Comparison with other models (Stemmler, Li, Somers, Yen and Finkel, Polat et al., Peterhans); no equations.
page_view: p. 29 (printed 24): Crick and Koch no-strong-loops argument; closing paragraph; no equations.
page_view: p. 30 (printed 25): Appendix start; eqs (3) to (8); Figure 14 label under eq (5); retina and LGN text.
page_view: p. 31 (printed 26): eqs (9) to (15); simple cell offsets; theta = pi k/2.
page_view: p. 32 (printed 27): eqs (16) to (21); sparse-sampling correction; layer 4 excitatory and equilibrium forms.
page_view: p. 33 (printed 28): eqs (22) to (26); layer 6 equilibrium (24); layer 4 interneurons (25); layer 2/3 pyramidal (26).
page_view: p. 34 (printed 29): eqs (27) to (29); cell-activation parameter list; growth rule (29) start.

Bibliography pages: none in this segment. References begin on PDF 41.

Corrections to the thin existing note (checked on the images): Equation (21) is the layer 4 equilibrium and (24) the layer 6 equilibrium; eq (26) is labelled on PDF 33. The Figure 13 legends differ from the Figure 13 caption (noted above). The Figure 13 bottom text about 30 percent leaves the cell subthreshold agrees with the 0.7 legend curve, which ends near 0.09 (PDF 66).

## Segment check

Counted: numbered displayed equations on PDF 23 and 30 to 34: (1) to (29), 29 in all. Each has a row in the Equations table; none was missing, so none was added. Parameter list on PDF 34: 12 symbols (sigma1, gamma, omega, Gamma, C1, C2, sigma2, delta_C, alpha, phi, eta, lambda), all in the Parameters table. Figure labels on the segment pages (Figures 5 to 14) each have an entry. Printed section headings match the list at the top of the note.

Checked against the page images, 30 items: equations (1), (2), (3), (4), (5), (6), (8), (9), (10), (11), (12), (13), (14), (16), (17), (20), (21), (22), (23), (24), (25), (26), (27), (28), (29), plus parameters delta_C 0.25, gamma 10.0, omega 6.0, sigma2 0.5, C2 0.075, and text values 450 micrometers parallel and 900 micrometers perpendicular (PDF 19), the 3.0 mm and 1.5 mm PSF space constants, and the Figure 13 text reductions (W+ 50% keeps the bipole rule, 60% loses it; T+ 30%, 50%, 60%) on PDF 25. No row was wrong.

Checked on the PDF 66 image: the Figure 13 legends and end values in Simulations items 7 and 8 match the figure (the 0.7 curve ends near 0.09). The caption carries no reduction labels. Figure bodies on PDF 54 to 67 were checked only for PDF 66.

Page log: a line exists for every page from 18 to 34 (17 lines). No page was missing.

Edits: none to the Equations, Parameters or Simulations rows. This section is the only addition.
