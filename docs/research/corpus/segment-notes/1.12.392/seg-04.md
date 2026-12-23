# Fazl, Grossberg & Mingolla (2008), segment 4 of 4: PDF pp. 52-68

## Scope

PDF pages 52 to 68. Printed pages 52 to 55 are the end of the What-stream learning and implementation material (Appendix C5 to C7) and Appendix 2. Printed pages 56 to 68 are the reference list (headed REFERENCES on p. 56). Every page was rendered and viewed: pp. 52 to 55 at 200 dpi, pp. 56 to 68 at 130 dpi.

Section headings as printed on these pages:
- C5. Mismatch Reset (p. 52)
- C6. WHAT Stream Learning (p. 53)
- C7. Model Implementation Issues (p. 53)
- Appendix 2: Obtaining a Regular Map for V1 and Dealing with Border Effects (p. 54)
- REFERENCES (p. 56)

These pages finish the What-stream rules (name layer, mismatch reset, instar learning) and state how the two streams were simulated separately. They also give the mapping from retina to V1 used for the Figure 8 receptive fields. No figure or table is printed on these pages.

## Content by section

C5, Mismatch Reset (pp. 52 to 53). The name layer is a shunting centre-surround competition (eq. 43). Its input is the object integrator activity Q_j through the learned weight W^ON_ji, plus a teaching signal T_i (eq. 44). After supervised trials, a guessed name that differs from the teaching name is a mismatch. The mismatch reset population R_WHAT (eq. 45) gets a strong input from the teaching signal and is inhibited by any name neuron above 0.5. R_WHAT shuts down the object category and integrator layers, and it raises vigilance in the view layer (eq. 38, p. 50), which starts a search for a better view category. The authors say learning can go on without a teacher, with ambiguous views and objects forming when a view links to more than one name. The teaching signal corrects those errors but is not needed for learning.

C6, WHAT Stream Learning (p. 53). The weights between the view, object and name layers are double-gated instar rules (Grossberg, Hwang & Mingolla, 2002): view-to-object (eq. 46), object-to-name (eq. 47) and name-to-object (eq. 48). Each weight moves toward the presynaptic activity and only changes when both the pre- and postsynaptic cells are active. The boundary-to-view weight W^BV is defined in eq. 39, on p. 50.

C7, Model Implementation Issues (pp. 53 to 54). The full model was too heavy to run at once, so the Where stream and the What stream were simulated separately. The Where stream decides which object to attend, which hotspots to fixate, when to send R_WHERE, and when to down-regulate other objects' boundaries. The Where-stream equations were checked on a small scene of two to four letters. All ten letters (LFEHKDCOGQ) were used, each in at least two poses, plus some hand-written characters and simple images. The parameters were selected until four conditions held (serial hotspot visits, shroud forming and breaking, reset only at breaks, down-regulation of other letters). This is a check of the equations on small inputs, not a reported simulation result. The What-stream run then used the end results of the Where stream at the predicted times: a fixation every 0.3 s of model time, a shroud that lasts about 15 to 20 hotspots, and an R_WHERE reset sent to both object layers after that. The text says the next saccade target was not taken from the Where-stream dynamics. It was taken as the most active log-polar location after each fixation, with the object boundary map of the attended object used to find hotspots. The text reports that the attended object only slightly affects the choice of next target, because the hotspots are too active to be displaced by peripheral placement on the map (p. 54).

Appendix 2 (pp. 54 to 55). The log-polar map of Equation (3) is sampled so that V1 cells sit on a regular grid. The hemi-retina has radius eta. The V1 grid has size gamma by kappa with padding beta, and the reverse transform gives retinal cell positions. Retinal cells are tessellated with the Quickhull algorithm (Barber, Dobkin & Huhdanpaa, 1996) to get receptive fields (Figure 8a). Padding cells on one side of the vertical meridian fall on the other hemi-retina. The authors sample the opposite hemi-field along the meridian to avoid border effects, and cite Essen & Zeki (1978) for the callosal connection that does this in biology.

Bibliography (pp. 56 to 68). About 180 entries, alphabetical, Andersen to Yantis. Entries of note for this paper: Brown & Denny (2007), Carpenter et al. (1992) Fuzzy ARTMAP, Grossberg, Hwang & Mingolla (2002), Grossberg, Mingolla & Ross (1994), Grossberg & Huang (2008) titled ARTSCENE in the list, Posner (1980), Schwartz (1980), Srihasam, Bullock & Grossberg (2008), Egly, Driver & Rafal (1994). Duplicated and spliced entries appear again here, as the whole-document note records.

## Architecture and mechanisms

- Name layer N_i (eq. 43, p. 52): shunting centre-surround competition driven by Q_j and T_i.
- Mismatch reset R_WHAT (eq. 45, p. 52): fed by the teaching signal minus 2000 times the name activity above 0.5; shuts down object category and integrator layers; raises view vigilance (eq. 38).
- Double-gated instar learning (eqs. 46 to 48, p. 53): view-object, object-name, name-object.
- R_WHERE category reset (p. 54): sent to both object layers after 15 to 20 hotspots, or when the shroud breaks (C7).
- Log-polar V1 sampling with padding (Appendix 2, pp. 54 to 55).

## Equations

Equation rows for pp. 52 to 55. Six numbered equations and four displayed or inline unnumbered expressions in Appendix 2.

| Label as printed | What it defines | Equation as transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| (43) | Name category activity N_i, shunting centre-surround | (1/200) dN_i/dt = -3N_i + (1 - N_i)(sum_j 15[Q_j]+ W^ON_ji + T_i) - 0.8 N_i (sum_j sum_i 15[Q_j]+ W^ON_ji + sum_i T_i) | N_i, Q_j, W^ON_ji, T_i | 52 |
| (44) | Teaching signal T_i | T_i = 1 if the name of the object is category i; 0 otherwise | T_i | 52 |
| (45) | Mismatch reset activity R_WHAT | dR_WHAT/dt = -100 R_WHAT + 10^4 [sum_i T_i - 2000 sum_j [N_j - 0.5]+]+ | R_WHAT, T_i, N_j | 52 |
| (46) | View-to-object instar | dW^VO_ij/dt = 50 [V_i]+ [O_j]+ ([V_i]+ - W^VO_ij) | W^VO_ij, V_i, O_j | 53 |
| (47) | Object-to-name instar | dW^ON_ij/dt = 50 [Q_i]+ [N_i - 0.5]+ ([Q_i]+ - W^ON_ij) | W^ON_ij, Q_i, N_i | 53 |
| (48) | Name-to-object instar | dW^NO_ji/dt = 24 [N_j - 0.5]+ [O_i]+ ([N_j - 0.5]+ - W^NO_ji) | W^NO_ji, N_j, O_i | 53 |
| unnumbered, inline | V1 grid size | gamma = 7 log(eta + 0.3); kappa = 2 imag(7 log(i eta + 0.3)) | gamma, kappa, eta | 54 |
| unnumbered, displayed | V1 regular grid | {p, q : -beta < p < gamma + beta and -kappa/2 - beta < q < kappa/2 + beta} | p, q, beta | 54 |
| unnumbered, inline | Reverse transform, cites "Equation (3)" | W = b log(Z + a) inverted: Z = e^(W/b) - a | W, Z, b, a | 54 |
| unnumbered, inline | Retinal cell positions from V1 points | Z = m + in = inverse of the log-polar map | Z, m, n | 54 |

Equation (47) carries i on both Q and N, as in the whole-document note. The text of C6 (p. 53) describes W^ON_ij as from integrator i to name j, and eq. (43) uses W^ON_ji. The text and eq. (47) do not agree on the index. The page shows eq. (47) as printed.

The Appendix 2 reference to "Equation (3)" for the log-polar map appears three times on p. 54. The map is printed as eq. (4), as the whole-document note records.

## Parameters

Constants given a value on these pages:

| Symbol | Value | Units | Page | Used in |
|---|---|---|---|---|
| 1/200 | time-scale divisor | none printed | 52 | eq. 43 |
| -3 | decay of N_i | none printed | 52 | eq. 43 |
| 15 | gain on [Q_j]+ W^ON_ji | none printed | 52 | eq. 43 |
| -0.8 | normalisation coefficient on N_i | none printed | 52 | eq. 43 |
| 0.5 | output threshold on name activity | none printed | 52 | eqs. 45, 47, 48 |
| -100 | decay of R_WHAT | none printed | 52 | eq. 45 |
| 10^4 | gain on the mismatch input | none | 52 | eq. 45 |
| 2000 | weight on sum_j [N_j - 0.5]+ | none | 52 | eq. 45 |
| 50 | instar rate | none | 53 | eqs. 46, 47 |
| 24 | instar rate | none | 53 | eq. 48 |
| 7 | b in the log-polar map (the 7 in gamma; p. 54 cites the map as Equation (3), eq. 4 is on p. 42, not checked here) | none | 54 | Appendix 2, gamma |
| 0.3 | a in the log-polar map (the 0.3 in gamma; read off W = b log(Z + a), p. 54) | none | 54 | Appendix 2, gamma, kappa |
| 2 | factor in kappa | none | 54 | Appendix 2, kappa |

Unprinted on these pages: the hemi-retina radius eta and the padding beta. The 0.3 s fixation interval and the 15 to 20 hotspot count (p. 54) are protocol values, listed under Simulations.

No parameter table is printed here.

## Figures and tables

None printed on these pages. The text refers to Figure 12b, 12e, 12f and 12g (p. 52 and p. 53), which are on p. 27, and to Figure 8a and 8b (pp. 54 to 55), which are on p. 20 and not in this segment.

## Simulations

1. Small-scene check of the Where stream (C7, pp. 53 to 54). Input: scenes of two to four letters, including all ten letters in two or more poses, some hand-written characters and simple images. Protocol: the full Where-stream equations run on these scenes. Reported: the shroud forms, breaks and moves; hotspots are visited serially; the reset is active only at shroud breaks; the shroud down-regulates other letters. No numbers are reported.
2. What-stream run protocol (C7, p. 54). Input: the log-polar map of the scene, with the fovea moved every 0.3 s of model time, and other letters' boundaries attenuated. Reported as the protocol for Section 8.2: a RWHERE reset after 15 to 20 hotspots. The paper gives no separate result here.

## Claims, predictions, limits

Stated by the authors on these pages:
- The mismatch reset and vigilance change correct a wrong name only when a teaching signal is present. With no teaching signal there is no mismatch reset, and erroneous learning can go on (C5). The teaching signal helps correct mistakes but is not needed for learning (C5).
- The What and Where streams can be tested separately because the Where stream's outputs can be fed to the What stream at predicted times (C7).
- Whether the next saccade target can be predicted from the input alone, without running the Where-stream dynamics, is posed as a concern (p. 54). The small-scene version found that the attended object only slightly affects the choice, because the hotspots are too active to be displaced (C7). The What-stream run did not rely on this prediction; it took the next target as the most active log-polar location after each fixation.

## Relations

The pages cite Grossberg, Hwang & Mingolla (2002) for double-gated instar learning (C6), Barber, Dobkin & Huhdanpaa (1996) for the Quickhull tessellation (Appendix 2), and Essen & Zeki (1978) for the callosal connection that links the two V1 meridians (Appendix 2). No other work is named as a builds-on or contrasts-with relation on these pages. The vigilance rule is cited only as "(38)" on p. 53.

## Forward and backward references

Backward:
- Equation (38) (vigilance with mismatch reset) and (39) (fuzzy ART update for W^BV) are on p. 50. The C5 and C6 text uses them.
- Equations (40) to (42) (object category, object integrator, habituative transmitter) are on p. 51. Eqs. 46 and 48 use O_i and O_j from them. The whole-document note gives their rows.
- Equation (4) (log-polar map) is on p. 42. Appendix 2 refers to it, and the text cites it as "Equation (3)".
- Figure 12 (p. 27) is referenced for the C5 dynamics.

Forward:
- Eq. (43) defines N_i, used by the mismatch reset (eq. 45) and by the name instars (eqs. 47, 48), all on these pages.
- The C7 fixation protocol (0.3 s, 15 to 20 hotspots, R_WHERE) is used by the Section 8.2 letter-learning simulation (pp. 33 to 35) and by the Figure 15 results.
- The Appendix 2 V1 grid underlies the Figure 8 receptive fields (p. 20, per the whole-document note).

Where a symbol is defined outside these pages, the whole-document note's equation rows give the location. This segment did not search full_text for a second source.

## Page log

page_view: p. 52 - C5 Mismatch Reset: eqs. 43 to 45 and the printed text on the name layer, teaching signal and mismatch reset.
page_view: p. 53 - C6 WHAT Stream Learning: eqs. 46 to 48, the superscript definitions, and C7 start (the two streams simulated separately).
page_view: p. 54 - C7 end: the small-scene check, the 0.3 s fixation, the 15 to 20 hotspot reset, and the hotspot selection rule; Appendix 2 begins with the V1 grid formulas.
page_view: p. 55 - Appendix 2 end: V1 padding, sampling of the opposite hemi-field along the meridian, Essen & Zeki (1978).
page_view: p. 56 - References begin (A to B). Bibliography, no equation or constant.
page_view: p. 57 - References (Borg-Graham to Carpenter & Ross). Bibliography.
page_view: p. 58 - References (Carrasco to Driver & Baylis). Bibliography.
page_view: p. 59 - References (Duhamel to Fecteau). Bibliography.
page_view: p. 60 - References (Findlay to Grossberg 1987a). Bibliography.
page_view: p. 61 - References (Grossberg 1987b to Grossberg & Myers). Bibliography.
page_view: p. 62 - References (Grossberg & Mingolla 1985a to Grossberg & Yazdanbakhsh). Bibliography.
page_view: p. 63 - References (Haxby to LaBerge 1995). Bibliography.
page_view: p. 64 - References (LaBerge & Brown to Nakayama & Silverman). Bibliography.
page_view: p. 65 - References (Nieman to Rainer). Bibliography.
page_view: p. 66 - References (Raizada to Serences). Bibliography.
page_view: p. 67 - References (Srihasam to Van Essen). Bibliography.
page_view: p. 68 - References (Vergilino-Perez to Yantis 1992). Bibliography.

Bibliography pages confirmed: 56 to 68.

## Segment check

Counted: 6 numbered equations (43) to (48) on pp. 52 to 53; 4 unnumbered expressions in Appendix 2 on p. 54 (gamma and kappa, the V1 grid set, the reverse transform, Z = m + in). No equation on p. 55. Section headings: C5 (p. 52), C6 and C7 (p. 53), Appendix 2 (p. 54), References (p. 56). No figure, parameter table or numbered figure on these pages. Page log has a line for each of pp. 52 to 68.

Checked against the page images (pdftoppm 200 dpi, pp. 52 to 54): all six numbered equations term by term, the four Appendix 2 expressions, the 0.5 name-output threshold, the constants 10^4, 2000, -100, the instar rates 50 and 24, the C6 index reading of W^ON_ij (integrator i to name j), and the C7 small-scene and 0.3 s fixation description. All match the note as written.

Added: nothing. Every equation, term, index and constant on these pages already had a row.

Corrected (old to new):
- Simulations, C7 hotspot sentence: "the hotspots are too active for the attended object to change the choice of next target" to "the attended object only slightly affects the choice of next target, because the hotspots are too active to be displaced by peripheral placement (p. 54)". The printed page gives "only slightly affects", not "cannot change".
- Claims, C7 prediction: "can be taken from the input alone ... an observation" to a concern posed on p. 54, with the small-scene result stated as "only slightly affects", and the What-stream run described as not relying on that prediction.

Not re-rendered in this pass: pp. 55 and 56 to 68, which are text-only (padding passage and references) and were checked in the earlier pass.
