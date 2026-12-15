# S04 depth: stereopsis, 3-D surfaces, figure-ground and border ownership

This is a level 2 document. It is built from the round 1 S04 report (T3, collection art-architecture, `spec-r1-S04-depth-2026-12-15`, parts 1 to 3), from eighteen paper extracts in `papers/`, and from lamina's code as read on 2026-12-15.

Locators have two forms. `1.12.NNN eq N (p. P)` names the printed equation or page in `papers/1.12.NNN.md`. `1.12.NNN sec S` names the paper's own section S, as the paper numbers it. Where a locator means the extract file's own heading, the text says "extract sec S". Round 1 report locators are written "part N sec M".

The extracts used are 1.12.334, 1.12.337, 1.12.353, 1.12.364, 1.12.387, 1.12.397, 1.12.408, 1.12.436, 1.12.437, 1.12.438, 1.12.487, 1.12.491, 1.12.524, 1.12.527, 1.12.571, 1.12.572, 1.12.577 and 1.12.589.

Tags. [inferred] marks a reading the paper does not state. [report] marks a claim taken from the round 1 report, not from a held extract; none remains outside this paragraph.

Terms used throughout. FIDO is a filling-in domain: a region where surface activity fills in until a boundary stops it. The obligate cell is the layer 3B binocular cell that fires only when its left and right inputs agree, kept in check by inhibitory interneurons. The allelotropic shift is the index offset (s or e) that places a left input at (i + s) and a right input at (i - s), so a boundary appears at a depth. A bipole is a cell that fires when two aligned like-oriented inputs are both active. BCS is the boundary contour system and FACADE is the FACADE theory that combines it with the feature contour system. YG05 is Grossberg and Yazdanbakhsh 2005 (1.12.353), CG05 is Cao and Grossberg 2005 (1.12.387), GH03 is Grossberg and Howe 2003 (1.12.436). In Fang's eq 6 (1.12.437 p. 23), omega(p,q,i,j) is the set of boundary-lattice points that lie between the surface point (p,q) and the gating point (i,j). Fang's eq 5 defines the nearest neighbours n(i,j) of eq 4 (p. 22). Fang's eq 7 gives the four neighbour cases of omega, each with two points at the half-offset lattice, so eq 6 sums two points per neighbour.


## 1. Scope

S04 covers the steps that turn monocular edges into binocular boundaries and surfaces at a depth. It owns the binocular matching stage (the obligate cell and its inhibitory interneurons), the depth index and the allelotropic shift that places a boundary at a depth, the disparity filter that inhibits matches across depth, the depth-indexed boundary gates and filled-in surfaces, the V4 binocular surface, the surface-to-boundary pruning and enrichment that run across depths, and the border-ownership account of figure-ground.

Its neighbours are these. S02 owns the monocular oriented filtering, the bipole grouping within one depth and the T-junction handling. S03 owns filling-in inside one depth. S06 owns shrouds, attention and object categories, which 1.12.408 and 1.12.524 connect to surface percepts. S12 and S13 own remapping and eye movements; 1.12.527 (3D ARTSCAN) uses the binocular boundary of S04 but is a remapping paper.

Two other papers on the line add little to S04. 1.12.337 (Grossberg 1987, monocular theory) has no disparity content and defers the binocular stage to 1.12.364. 1.12.364 (Grossberg 1987, binocular theory) prints no equations, no constants and no depth-plane count, so it supplies no binocular numbers (open item 2). 1.12.577 (Grossberg and Kelly 1999, binocular brightness) has one depth plane and no depth stage; the extract says so in its sec 10.

## 2. Model lineage

### 2.1 Depth-plane count

The count is settled per model in the table below. Five models print a count in their extracts: two for 1.12.353, three for 1.12.437, and five each for 1.12.438, 1.12.436 and 1.12.387.

| Model | Tumbler | Planes | Locator | Basis |
|---|---|---|---|---|
| Grossberg and Yazdanbakhsh 2005 | 1.12.353 | 2: near (d = 1, shift s = 0), far (d = 2, s = 3) | paper sec 9.1 (p. 15); shifts A4 (p. 27) and A9 (p. 30); plane count A8 (p. 30) | extract |
| Grossberg and Howe 2003 | 1.12.436 | 5: V.Near, Near, Zero, Far, V.Far, shifts s = -8, -4, 0, +4, +8 (units unprinted) | p. 6; p. 9; Table 1 (p. 39) | extract |
| Cao and Grossberg 2005 | 1.12.387 | 5, same shifts | sec 2 (p. 9); Table 1 (p. 48) | extract |
| Cao and Grossberg 2012 (sLAMINART) | 1.12.438 | 5 (shift s = -8, -4, 0, 4, 8) | sec 2 (p. 12); Table 1 (p. 37) | extract |
| Fang and Grossberg 2009 | 1.12.437 | 3: near d = 1 (e = -16), fixation d = 2 (e = 0), far d = 3 (e = +16) | p. 22; eq 43 (p. 31) | extract |
| Grossberg, Srinivasan, Yazdanbakhsh 2015 (3D ARTSCAN) | 1.12.527 | one per run; the set -8, -3, 0, 3, 8 is named, not run | sec 4 (p. 12); eq 33 text (p. 28) | extract |
| Grossberg and Swaminathan 2004 | 1.12.397 | 3 (D1 to D3) in the Necker and filling-in runs; Figure 4 labels D1 to D5 (p. 13) | p. 47 to 49; p. 13 | extract; the text does not say whether five planes were used |
| Grossberg and Zajac 2017 | 1.12.408 | unprinted; Figure 44 shows depths 1 and 2 only | extract sec 9, item 4; Fig 44 (p. 75) | extract |
| Grossberg 1994 (FACADE review) | 1.12.487 | not stated; per-depth BCS copies with a count unprinted | extract sec 4 (no parameters or depth count printed) | extract |
| Grossberg 1997 (FACADE) | 1.12.491 | not stated; depths D1 and D2 appear only as labels in Figure 26 | sec 11; sec 9 | extract |
| Kelly and Grossberg 2000 | 1.12.334 | 2 pools (near and far) in every simulation | sec 3.1 (p. 5); sec 9 item 6 | extract |
| Grossberg and Kelly 1999 | 1.12.577 | 1 | sec 10 | extract |
| McLoughlin and Grossberg 1996 (TR) | 1.12.589 | no planes; seven disparity pools at -15, -5, -2, 0, +2, +5, +15 pixels | p. 6 | extract |
| Grossberg 2016 | 1.12.524 | not printed | sec 4 and sec 9 | extract |
| Zhaoping 2005; Craft et al. 2007 | 1.12.572; 1.12.571 | none | sec 1 of each | extract |

The settled counts are: 1.12.353 has two planes, 1.12.437 has three, and 1.12.438, 1.12.436 and 1.12.387 each have five. The round 1 report's counts for 1.12.436 and 1.12.387 agree with their extracts.

The round 1 report attributed a three-plane set at -16, 0 and +16 to 1.12.353, through the survey note. 1.12.353 prints two planes. The three-plane set with the -16 and +16 shifts is 1.12.437's (p. 22). See section 9, item 2.

### 2.2 Model order and replacement

| Order | Model | Tumbler | Depth content | Replaced or absorbed by |
|---|---|---|---|---|
| 1987 | Grossberg, monocular theory | 1.12.337 | none; binocular stage deferred to 1.12.364 | 1.12.364 (binocular theory, no equations or constants) |
| 1994 | Grossberg, FACADE review | 1.12.487 | per-depth BCS copies and FIDOs, in words | 1997 |
| 1996 TR | McLoughlin and Grossberg, binocular complex cells | 1.12.589 | non-laminar matching with monocular competition | 436 (paper sec 8) cites a 1998 McLoughlin and Grossberg article as its predecessor and says 1.12.589 may not be that paper; the 1998 article is not in the catalog, so this report is the held predecessor [inferred] |
| 1997 | Grossberg, FACADE 3-D | 1.12.491 | depth-indexed BCS copies, surface-to-boundary feedback, in words | 2003 laminar form |
| 1999 TR | Grossberg and Kelly, binocular brightness | 1.12.577 | one depth | none in the store |
| 2000 | Kelly and Grossberg, FACADE lightness | 1.12.334 | two pools | none in the store |
| 2003 | Grossberg and Howe, first laminar 3D LAMINART | 1.12.436 | five planes; disparity filter on V2 layer 3B (A15); unfused boundaries added to every plane (sec 8) | Cao and Grossberg 2005 (1.12.387, sec 8) |
| 2004 | Grossberg and Swaminathan, 3-D bipoles and disparity-gradient cells | 1.12.397 | three planes; angle and disparity-gradient kernels | none in the store |
| 2005 | Grossberg and Yazdanbakhsh, 3D LAMINART with like-polarity competition | 1.12.353 | two planes; layer 6 attention; pruning; cross-depth inhibition | 1.12.437 uses the same pruning and enrichment structure |
| 2005 | Cao and Grossberg, enhanced 3D LAMINART | 1.12.387 | five planes; surface feedback into V2 layer 4 (A28); disparity filter inside the layer 2/3 bipole (A35); cyclopean inhibition dropped (sec 1) | Cao and Grossberg 2012 (rate to spike); 1.12.527 reuses its obligate constants |
| 2005 | Zhaoping, border ownership in V2 | 1.12.572 | rival; no depth | none |
| 2007 | Craft et al., figure-ground B and G loop | 1.12.571 | rival; no depth | none |
| 2009 | Fang and Grossberg, boundary-surface refinement | 1.12.437 | three planes; full printed equations | none in the store |
| 2012 | Cao and Grossberg, spiking 3D LAMINART | 1.12.438 | five planes; habituative gate per plane | none in the store |
| 2015 | Grossberg, Srinivasan, Yazdanbakhsh, 3D ARTSCAN | 1.12.527 | one plane per run | none in the store |
| 2016 | Grossberg, V2 border ownership and relative disparity | 1.12.524 | surface-contour feedback across depth, in words | none in the store |
| 2017 | Grossberg and Zajac, paintings | 1.12.408 | applies the depth models; adds no mechanism | none |

### 2.3 Which model each 3D LAMINART claim rests on

| Claim | Models that state it | Printed form |
|---|---|---|
| Monocular boundaries enter every depth plane along the line of sight, shifted by the allelotropic shift | 436 A12, A13 (p. 38); 387 A27 (p. 51); Fang eq 26, 33, 45, 52 (left input at (i+e), right at (i-e)); sLAMINART eq 34 and 35 | yes in five models; shift units unprinted in all |
| Binocular matching by an obligate cell in layer 3B | 436 A10 and App B (pp. 37, 41 to 44); 387 A10 to A12 (pp. 47 to 48); Fang eq 21 to 23; YG05 eq 13 to 15; sLAMINART eq 17 to 19; 3D ARTSCAN eq 33 to 35 | yes in six models; constants differ (section 4.2) |
| A line-of-sight disparity filter that inhibits matches at other depths | 436 A15 (p. 39, V2 layer 3B, vertical cells only); 387 A35 (p. 53, layer 2/3 bipole); Fang eq 43 (p. 31); sLAMINART eq 30 (p. 40); YG05 eq 27 (p. 30, vertical orientation only) | yes in five models; forms differ (section 4.2) |
| The disparity filter removes most false binocular matches | Fang p. 14 and Fig 1d (claim); sLAMINART (438 extract, eq 23 note; the filter is stated, not quantified) | qualitative; no number |
| V4 binocular surface with gating and enrichment from nearer depths | Fang eq 51 to 56; YG05 eq 40 to 44; sLAMINART eq 43 to 45; 3D ARTSCAN eq 36 to 41 (surface, not enrichment) | yes |
| Surface-to-boundary feedback prunes farther boundaries | Fang eq 52 (tau 1 = 3) and eq 54 (tau 2 = 1); YG05 eq 35 to 39 and eq 19 to 20 (delta 10, upsilon 0.20) | yes in those two; 387 sec 1 (p. 8) claims across-depth pruning, but A28 and A29 index by one depth, so no equation does it (387 sec 9, item 1) |
| Surface-to-boundary feedback is a gain on V2 layer 4 | sLAMINART eq 22 (mu = 5); 387 A28 (alpha_f 1.1, delta 0.2); 3D ARTSCAN eq 33 (contour gain 3.2) | yes; the form is multiplicative and differs from pruning |
| Across-depth off-surround of surface contours (depth-decreasing inhibition) | 1.12.408 paper sec 4.9 (words); 1.12.524 paper sec 7 (words); 1.12.491 paper sec 22 (words, labelled a proposal) | no equation in any held text (open item 3) |
| Attention reaches layer 6 by a Gaussian input | YG05 eq 7 (sigma unprinted); 436 has no attention equation; 387 sec 2 says the 2003 layer 6 input is absent | form only (YG05) |
| Layer 5 to layer 6 selection of groupings | 436 paper sec 4.4 (pp. 34 to 35), text only | not printed; 387 does not repeat it |
| Like-polarity competition in V1 layer 4 | YG05 eq 9, 11, 12 | yes; not depth |

## 3. Circuit

### 3.1 The stages the build would follow

The recommended base is Fang and Grossberg 2009 (1.12.437) for the binocular and depth stages [inferred]. Its equations are printed for every stage, its three planes and shifts are printed, its Table 2 is printed in full, and its constants are printed except those listed in section 5.2: phi_z, phi_p, the stimulus lattice size, the unit of the shift e, the Euler step, and the initial conditions. The other models have a stage the base lacks, or print their stages in a different form, and section 4.2 gives those forms side by side.

Fang's stages, with the layers its Table 1 (p. 13 to 14) and eq table assign:

| Stage | Population | Layer or stream | Drive | Output to | Eq (page) |
|---|---|---|---|---|---|
| LGN ON and OFF | x^on, x^off | LGN | luminance I | simple cells, V1 blob FIDO, V2 thin stripe, V4 | 13 to 17 (p. 24) |
| Monocular simple | S^s,l,+/- | V1 layer 4 | X through Gabor kernels b | layer 3B | 18, 19 (p. 25) |
| Monocular layer 3B | B = 2S | V1 layer 3B | S | layer 2/3 monocular complex | 20 (p. 25) |
| Binocular obligate | B^B | V1 layer 3B | S from left at (i+e) and right at (i-e); inhibited by Q | layer 2/3 binocular complex | 21 (p. 25) |
| Layer 3B interneurons | Q^L, Q^R | V1 layer 3B | S, reciprocal inhibition | B^B | 22, 23 (p. 26) |
| Layer 2/3 complex | C^L, C^R, C^B | V1 layer 2/3 | B, modulated by F^1 | V2 layer 4 (through interblob input) | 24, 25 (p. 26) |
| V1 blob FIDO | z^1, Z^1 | V1 blobs | X at (i+e) or (i-e), gated by C^B | F^1 contrast cells | 26 to 31 (p. 27) |
| V2 layer 4 | J | V2 layer 4 | Gamma from V1 interblobs; feedback from nearer depths | V2 layer 2/3 bipole | 32, 33 (p. 28) |
| V2 layer 2/3 bipole | T | V2 pale stripe | J; long-range H; interneurons P; disparity filter Omega; competition Lambda | boundary output; surface gate | 34 to 44 (p. 29 to 31) |
| V2 thin-stripe FIDO | z^2, Z^2, F^2 | V2 thin stripe | X gated by T | F^2 contrast cells; pruning | 45 to 50 (p. 31 to 32) |
| V4 binocular FIDO | z^4, Z^4 | V4 | y (pruned surface input) gated by a (enriched boundary) | visible surface | 51 to 56 (p. 32 to 33) |

Fang's text says the V1 blob FIDO's layer is the blob compartment and the thin-stripe FIDO's is the thin stripe; neither is given a numbered layer (1.12.437 extract sec 2, last paragraph).

### 3.2 Where each model puts the same stage

| Stage | Fang 2009 (437) | YG05 (353) | sLAMINART (438) | 387 (Cao and Grossberg 2005) | 436 (Grossberg and Howe 2003) |
|---|---|---|---|---|---|
| Disparity filter | V2 pale stripe layer 2/3 bipole (eq 43) | V2 layer 2/3, vertical only (eq 27) | V2 layer 2/3 bipole, inside eq 23 (eq 30) | V2 layer 2/3, inside the bipole (A30 to A35) | V2 layer 3B, pale stripe, vertical cells only (A15, p. 39) |
| Obligate cell | layer 3B (eq 21) | layer 3B (eq 13) | layer 3B (eq 17) | layer 3B, dynamic form (A10) | layer 3B, steady state (A10) |
| Binocular FIDO | V4 (eq 51) | V4 (eq 40) | V4 (eq 44) | V4 (A49, A50) | V4 (A17 to A23) |
| Feedback into V2 layer 4 | eq 32 (subtractive from nearer depths) | eq 19, 20 (subtractive) | eq 22 (multiplicative gain) | A28 (multiplicative gain) | none in the 2003 model |
| Attention | not modelled | layer 6 Gaussian, eq 7 | not modelled | not modelled | layer 6 proposed, sec 4.4 |

The 1.12.387 paper says it moves the filter from V2 layer 3B into layer 2/3 bipole grouping and drops the cyclopean inhibition of the 2003 model (387 sec 1, items 3 and 7, p. 4 and p. 8). That matches the 436 and 387 equations as printed.

### 3.3 Border ownership: Zhaoping 2005, Craft et al. 2007, and the FACADE and 3D LAMINART account

Border ownership is the side of an edge that belongs to the figure. Four accounts are in the store. Two are rivals that do not use depth: Zhaoping (1.12.572) and Craft et al. (1.12.571). Two are the FACADE and 3D LAMINART account: FACADE (1.12.487, 1.12.491) and the 3D LAMINART surface-contour account (1.12.524, 1.12.408 sec 4.9, 1.12.438). The table compares them. Grossberg 2016 (1.12.524 sec 8) names Zhaoping and Craft as its rivals, and Craft names Zhaoping as its main rival (1.12.571 sec 8).

| Property | Zhaoping 2005 (572) | Craft et al. 2007 (571) | FACADE (487, 491) | 3D LAMINART contour account (524, 408, 438) |
|---|---|---|---|---|
| Where ownership comes from | finite-range intra-V2 excitation and inhibition between directed-contour cells | recurrent loop: border-ownership B cells inhibit each other (beta) and receive grouping feedback from G cells (rho) | long-range cooperation and short-range competition in the BCS bipole chain, with T-junction sensitivity | filled-in surface contours at the same depth enrich a boundary; the same contours at farther depths prune it (524 sec 7) |
| Depth | none | none | depth-indexed BCS copies | depth-indexed; the pruning is across depth |
| Feedback | none in the core model; top-down may only modulate (572 sec 7) | G to opposite B, rectified, 6 ms one way (571 eq 4, 5; p. 4317) | surface-to-boundary feedback (491 sec 13) | surface contours to boundaries at each depth (524 sec 7; 438 eq 22) |
| T-junction handling | end-stopped cells not used; occlusion handled by connectivity (571 p. 4322) | end-stopped cells E and T-junction bias CE, doubled or cancelled (571 A12) | bipole feedback, no T-junction cell (491 sec 16) | not stated in the held extracts |
| Input | V1 contour population I, no ownership bias (572 eq 1, p. 151) | edge map C and end-stopped E (571 A12, input) | V1 contours through LGN and simple cells | V1 contours by depth; surface contours |
| Disparity content | none | none | binocular stage per depth | binocular stage per depth |
| Latency argument | BOWN latency 2 to 3 membrane constants, 20 to 30 ms, from 8 to 10 ms conduction (572 sec 6) | intra-V2 propagation over 21 to 27 mm would take 70 to 90 ms against about 30 ms observed (571 sec 1, pp. 4312 to 4313) | none | none |
| Predictions | latency rises with conflicting contexts and near intersections (572 sec 6) | ownership reverses for a modified C-shape and an occluding bar (571 Fig 9, p. 4319) | occluder at the near depth, occluded figure at the far depth (491 sec 17) | the same depth-pruning account, with the stimulus cases in 524 Figs 9 and 15 |

What the comparison settles. Zhaoping's J kernel and Craft's B and G loop are both monocular, single-plane mechanisms. The disparity filter has no counterpart in either. The bipole term in 387 plays, [inferred], Zhaoping's J role in the sense that both are lateral excitation along a contour, but the 387 bipole runs in layer 2/3 with a depth index and Zhaoping's runs in one V2 plane. A build that needs a single-plane border-ownership stage could use Zhaoping's J and W (572 eq 1 and 2, p. 151 to 152) or Craft's B and G loop (571 eq 1 to 5). A build that needs ownership across depth needs the surface-contour pruning, and neither Zhaoping nor Craft supplies it.

The two accounts disagree about latency. Craft's argument is that V2 conduction over the distances between corner representations takes longer than the observed 30 ms. Zhaoping's model reaches 20 to 30 ms with 8 to 10 ms conduction over a 10-grid-unit range. The disagreement is about the V2 distance scale. Craft's scale is an estimate of 3:1 from brain sections of other monkeys, which Craft flags (571 sec 9, p. 4313). Zhaoping's grid has no printed degree mapping (572 sec 4 and sec 9, item 5). The two numbers cannot be reconciled from the held text.

The 2016 surface-contour account (524) gives no equation for ownership. It gives the side signal as relative-disparity cells in V2 layer 4 (524 sec 2, lines 622 to 634), whose transform is in Grossberg, Srinivasan and Yazdanbakhsh 2011, not held (open item 4). So the 3D LAMINART ownership account has no printed side-signal equation in the held papers.

## 4. Equations of record

### 4.1 Recommended base: Fang and Grossberg 2009 (1.12.437)

The transcriptions below come from `papers/1.12.437.md`. The extract gives the printed form and notes the render checks. Where the extract marks a transcription as read from the render, the entry says so.

| Stage | Eq (page) | Printed form | Kit type |
|---|---|---|---|
| Membrane, reduced | 2 (p. 21, render) | dV/dt = -eps V + [alpha - V] g_excit - V g_inhib; e_excit = alpha = 10, eps = 1e-5 | shunting |
| Filling-in diffusion | 4 (p. 22) | phi_z dz^on/off_ijd/dt = -z_ijd + sum over n(i,j) of (z_pqd - z_ijd) r_pqijd + X^on/off_ij | gated diffusion |
| Boundary gate | 6 (p. 23, render) | r_pqijd = mu / (1 + nu sum over (l,m) in omega(p,q,i,j) sum over k of Y_lmkd); mu = 1000, nu = 10000 | gated |
| Filling-in steady state | 8 (p. 23) | z^on/off_ijd = (X^on/off_ij + sum z_pqd r_pqijd) / (1 + sum r_pqijd) | shunting |
| Gabor kernel | 12 (p. 23) | b^s/l_pqk = phi_b sin(2 pi xi_k / tau) exp[-(1/2)(p^2/sigma_p^2 + q^2/sigma_q^2)] | linear kernel |
| LGN ON cell | 13, 14 (p. 24) | dx^on/dt = -eps x + (alpha - x) I_ij - x sum over p != i, q != j (as printed) of g_pqij I_pq; g_pqij = phi_g exp[-((p-i)^2 + (q-j)^2)/(2 sigma_g)] as printed; 2 sigma_g^2 and (p,q) != (i,j) are the likely intended forms [inferred], extract 1.12.437 sec 9 item 12 | shunting, off-surround |
| Monocular simple cell | 18 (p. 25) | S^L/R,s/l,+ = [ [sum b X^on]+ + [sum -b X^off]+ - theta_s ]+ | rectified |
| Binocular obligate cell | 21 (p. 25, render) | B^B,s/l,+/-_ijkd = (1/gamma_1)[S^L,s/l,+/-_(i+e)jk + S^R,s/l,+/-_(i-e)jk - rho_1([Q^L,s/l,+/-_ijkd]+ + [Q^L,s/l,-/+]+ + [Q^R,s/l,+/-]+ + [Q^R,s/l,-/+]+)] | shunting-like linear sum |
| Layer 3B interneurons | 22, 23 (p. 26, render) | Q^L,s/l,+/-_ijkd = (1/gamma_2)[S^L_(i+e)jk - rho_2([Q^R,+/-]+ + [Q^L,-/+]+ + [Q^R,-/+]+)]; Q^R likewise with S^R_(i-e)jk | rectified |
| Layer 2/3 binocular complex | 25 (p. 26) | C^B,s/l_ijkd = ([B^B,s/l,+]+ + [B^B,s/l,-]+)(1 + f_1 (F^L,s/l,1_ijkd + F^R,s/l,1_ijkd)) | gated |
| V1 blob FIDO | 26 to 28 (p. 27, eq 28 render) | phi_z dz^L/R,on/off,1/dt = -z + sum (z_pqd - z_ijd) r^1_pqijd + X^L/R,on/off at (i+e)j (L) or (i-e)j (R); r^1 = mu / (1 + nu sum over omega sum over k of (C^B,s + C^B,l)) | gated |
| V2 layer 4 | 32 (p. 28, render) | J^s/l_ijkd = [Gamma^s/l_ijkd {1 + f_2[(F^L,s/l,1,2 + F^R,s/l,1,2)_ijkd - f_3 sum over d' < d of (F^L + F^R)_ijkd']} - theta_J^s/l]+ | gated |
| V2 layer 4 input | 33 (p. 28, render) | Gamma^s/l_ijkd = C^B,s/l_ijkd + lambda (C^L,s/l_(i+e)jk + C^R,s/l_(i-e)jk), lambda = 0.21 | weighted sum |
| V2 bipole | 34 (p. 29, render; bracket placement not fully checked) | dT/dt = -eps T + (alpha - T)[J + H^u + H^v]+ - T[eta_1([P^u]+ + [P^v]+) + Omega + Lambda] | shunting |
| Bipole long-range input | 35, 36 (p. 29) | H^s/l,u_ijkd = sum over (p,q) of h^s/l,u_pqijk [T_pqkd - theta_t]+ | rectified |
| Bipole kernels | 37, 38 (p. 29 to 30) | eq 37: h^s/l,u_pqijk = sign(i-p) phi_h exp[-(eta_h (p-i)^2 + (q-j)^2)/(delta_h)^2]; eq 38: h^s/l,v_pqijk = sign(p-i) phi_h exp[-((p-i)^2 + eta_h (q-j)^2)/(delta_h)^2], printed explicitly (the extract's note says the vertical form is printed, not a rotation) | other |
| Interneurons | 39 to 42 (p. 30) | phi_p dP^u/dt = -P^u + H^u - beta_p P^u [P^v]+; steady state P^u = (1/(2 beta_p))(-B_u + sqrt(B_u^2 + 4 beta_p H^u)), B_u = 1 + beta_p(H^v - H^u) | other |
| Disparity filter | 43 (p. 31, render) | Omega_ijkd = eta_2 sum over d' != d of M_dd' ([T_(i+e'-e)jkd' - theta_t]+ + [T_(i+e-e')jkd' - theta_t]+), eta_2 = 50 | rectified, off-surround across depth |
| Orientation and spatial competition | 44 (p. 31, render) | Lambda_ijkd = eta_3 sum over (p,q) of g_pqij ([T_pqkd - theta_t]+ + eta_4 [sum over k' != k of T_pqk'd - theta_t]+), eta_3 = 200, eta_4 = 0.5 | off-surround |
| Thin-stripe FIDO | 45 to 50 (p. 31 to 32; eq 47 render) | same form as eq 26 to 31 with r^2 from pale-stripe bipoles, eq 47 | gated |
| V4 binocular FIDO | 51, 53 (p. 32 to 33, render) | dz^B,on/off_ijd/dt = -z + sum (z_pqd - z_ijd) r^4_pqijd + y^on/off_ijd; r^4 = mu / (1 + nu sum over omega sum over k of (a^s + a^l)) | gated |
| Pruning by nearer surfaces | 52 (p. 32, render) | y^on/off_ijd = [X^L,on/off_(i+e)j + X^R,on/off_(i-e)j - tau_1 sum over d' < d sum over k of (F^L,s,2 + F^L,s,2 + F^R,s,2 + F^R,s,2 at (i+e-e') or (i-e+e'))]+, tau_1 = 3 | rectified, subtractive |
| Enrichment from nearer boundaries | 54 (p. 33, render) | a^s/l_ijkd = [T_ijkd - theta_t]+ + tau_2 sum over d' < d of ([T_(i+e-e')jkd' - theta_t]+ + [T_(i-e+e')jkd' - theta_t]+), tau_2 = 1 | rectified |

Fang's text says that d' < d means the nearer depths. The 1.12.437 extract (its header note) says the eq 39 index had to be settled by checking that eqs 41 and 42 follow from eqs 39 and 40 with the inhibitory index as stated in the paper's section 3. The index of eq 39 is therefore a reading, not a printed fact. With d = 1 as near (p. 22), the sum in eq 32, 52 and 54 runs over depths nearer than d, so a nearer surface prunes a farther boundary. The reading is the extract's, and it is consistent with the stated "asymmetry between near and far" (1.12.491 paper sec 13, p. 635).

### 4.2 Lineage tables for laws the models print differently

Where the models print different forms of one law, the table gives the form per paper. The base in 4.1 is the choice for the build, and the rows below are what the other papers say.

#### A. Binocular obligate cell (layer 3B)

| Paper | Form | Constants | Locator |
|---|---|---|---|
| Fang 2009 (437) | B = (1/gamma_1)[S_L + S_R - rho_1 (Q terms)], Q from interneurons with rho_2 | gamma_1 = 0.29, rho_1 = 5, gamma_2 = 4.5, rho_2 = 4 | eq 21 (p. 25); eq 22, 23 (p. 26) |
| YG05 (353) | b = (1/gamma_1)([y_(i-s)]+ + [y_(i+s)]+ - alpha([q]+ + ...)), rectified linear sum; q additive | alpha = 5, gamma_1 = 8.5, gamma_2 = 1, beta = 5 | eq 13 (p. 27); eq 14, 15 (p. 27) |
| sLAMINART (438) | db/dt = mu_1 (s_L + s_R) - alpha (q_L + q_R), spiking | mu_1 = 0.3, alpha = 0.49; interneuron mu_2 = 0.3, beta = 0.3, one-step delay | eq 17 (p. 37); eq 18, 19 (p. 38) |
| 3D ARTSCAN (527) | dB^b/dt = -gamma_1 B^b + (1 - B^b)([B_L - kappa]+ + [B_R - kappa]+ + (1 + 3.2 sum h(G^C) J^CB) - alpha(O terms)) | gamma_1 = 0.1, kappa = 0.4, alpha = 7.2, printed with no source (the text cites Grossberg and Howe 2003 for the theorem, 527 extract sec 4); interneurons gamma_2 = 4.5, beta = 4 | eq 33 (p. 28); eq 34, 35 (p. 28) |
| 387 (Cao and Grossberg 2005) | A10, dynamic: -gamma_1 b + (1 - b)([S_L - theta]+ + [S_R - theta]+) - alpha(sum of [q]+); the equilibrium in App B (B9 to B12) divides by Gamma = gamma_1 + S_L + S_R, which is not a term of A10 | gamma_1 = 0.1, alpha = 7.2, theta = 0.4; gamma_2 = 4.5, beta = 4 (A11, A12) | A10 to A12 (pp. 47 to 48); App B (p. 56); 527 eq 33 prints the same three constants |
| 436 (Grossberg and Howe 2003) | A10 at equilibrium: (1/gamma_1)([S_L]+ + [S_R]+ - alpha(sum of [Q]+)); B6 window 0 < beta < gamma_2 < alpha < gamma_2 + beta, so alpha in (4.5, 8.5) with gamma_2 4.5, beta 4 | gamma_1 = 0.29, alpha = 6, gamma_2 = 4.5, beta = 4 | A10 (p. 37); B6 (p. 42) |

Fang's gamma_1 = 0.29 equals the 436 value. Fang's rho_1 = 5 is the inhibition weight in its own form and is not the same quantity as 436's alpha = 6. The 387 and 527 (eq 33) papers agree on gamma_1 = 0.1, alpha = 7.2 and the threshold 0.4. The 436 form is an equilibrium with a fixed inhibition alpha; the 387 form is dynamic. The 387 Gamma factor appears only in the App B equilibrium.

#### B. Disparity filter (line-of-sight inhibition across depth)

| Paper | Layer and orientation | Form | Constants | Locator |
|---|---|---|---|---|
| Fang 2009 (437) | V2 pale stripe, layer 2/3 bipole | eta_2 sum over d' != d of M_dd' [T - theta_t]+ (rectified, both directions) | eta_2 = 50; M from Table 2 | eq 43 (p. 31); Table 2 (p. 31) |
| sLAMINART (438) | V2 layer 2/3 bipole, term gamma_3 P in eq 23 | P_ijkd = sum over d' != d of M_dd' (g_(i+s'-s)jkd' + g_(i+s-s')jkd') | gamma_3 = 0.1; M from Table 2 | eq 30 (p. 40); eq 23 (p. 39) |
| YG05 (353) | V2 layer 2/3, vertical orientation only (k = 1) | Q^Id = omega_1 sum over d' != d of (m_dd' [z]+ + m_dd' [z]+) + omega_2 [z_ijkd']+ | omega_1 = 0.4, omega_2 = 0.1; m_dd' = 1.3 (d = 1, d' = 2), 2.8 (d = 2, d' = 1) | eq 27 (p. 30) |
| 387 (Cao and Grossberg 2005) | V2 layer 2/3 bipole (pale stripe) | A30 to A35: the bipole's G^P = gamma_3 sum over d' != d of M_dd' ([g_shifted - beta_g]+ + [g_shifted - beta_g]+), a rectified off-surround across depth; alpha = 30, beta = 10, gamma_1 = 1.4, gamma_2 = 1, gamma_3 = 5, beta_g = 0.03; M from Table 2 | | A30, A35 (pp. 52 to 53); Table 2 (p. 53) |
| 436 (Grossberg and Howe 2003) | V2 layer 3B, pale stripe, vertical cells only | A15 (p. 39): dN^V/dt = -N + [J - delta]+ - eta sum over d' != d of (m_dd' [N_shifted]+ + m_dd' [N_shifted]+ + mu [N_same position]+); delta = 0.15, eta = 0.38, mu = 0.1; M from Table 2 | | A15 (p. 39); Table 2 (p. 39) |
| 3D ARTSCAN (527) | none; one plane per run | | | sec 4 (p. 12) |
| Grossberg and Swaminathan (397) | none; uses disparity-gradient kernels (eq 52 to 63) | | | eq 60 to 63 (p. 77) |

The YG05 values (1.3 and 2.8, eq 27) are not the 436 Table 2 entries for the same plane pair. 436 has 1.3 at Zero/Near and 2.8 at Near/Zero. Read with the index order the text suggests, YG05 has 1.3 on near from far [inferred; the paper does not state the order]. The numbers recur in 436 on different pairs (section 9, item 4).

#### C. Boundary gate (FIDO diffusion)

| Paper | Form | Constants | Locator |
|---|---|---|---|
| Fang 2009 (437) | r = mu / (1 + nu sum over omega of sum over k of Y_lmkd), Y at the same depth d | mu = 1000, nu = 10000 | eq 6 (p. 23); eq 28, 47, 53 (same symbols, no values printed there) |
| YG05 (353) | P^M = delta / (1 + eps (Z_pqd + Z_ijd)) at one depth (eq 30; the psi = 0.9 of eq 21 is the V2 bipole, not this gate); binocular P^B = delta / (1 + eps (xi_pqd + xi_ijd)), xi = sum over e <= d of Z (boundary enrichment) | delta = 10, eps = 1,000,000 | eq 30 (p. 30); eq 42, 43 (p. 33) |
| 436 (Grossberg and Howe 2003) | A20 to A23 print a gate: P = f / (1 + h (T^H + T^V + Y^H + Y^V)), the four T and Y terms evaluated at half-offset lattice points; Y is never defined | f = 1000, h = 10000 | A20 to A23 (pp. 40 to 41) |
| 387 (Cao and Grossberg 2005), thin stripe | A40 to A43: Phi = delta / (1 + rho (g + g)), the sum over two boundary points at the half-offset lattice, same two-point structure as Fang eq 6 | delta = 2000, rho = 200 | A40 to A43 (p. 54) |
| 387, V4 | A50 with the same gate form | delta = 1000, rho = 400; wrap-round at the edges (p. 54) | A50 (p. 55) |
| sLAMINART (438) | habituative: dPsi/dt = rho (1 - Psi) - beta G Psi, G from bipole spikes at the same disparity | rho = 1, beta = 1000 | eq 36, 37 (p. 42) |
| FACADE-era form (397) | psi = delta / (1 + eps (Z_ijd + Z_pqd + theta_1 (Z_ijL + Z_pqL) + theta_2 (Z_ijM + Z_pqM))), L and M the nearest and second-nearest other depths | delta = 100, eps = 1000, theta_1 = 0.1, theta_2 = 0.05 | eq 76 (p. 79) |
| 3D ARTSCAN (527) | P = 10^4 / (0.01 + 20 (K_pq + K_ij)), K the binocular boundary signal | 10^4, 0.01, 20 | eq 37 (p. 29); eq 40 (p. 29) |
| Kelly and Grossberg (334), Grossberg 1994 (487), Grossberg 2016 (524) | none printed | | sec 3 of each |

The gate forms differ in the depth terms they sum over. Fang's gate sums boundaries at the same depth. YG05 and 1.12.397 add boundaries from other depths. 3D ARTSCAN uses a separate permeability with a different constant. The lamina gate (section 8) is Fang's eq 6 with the same-depth sum.

#### D. Surface-to-boundary feedback into V2 layer 4

| Paper | Form | Constants | Locator |
|---|---|---|---|
| Fang 2009 (437) | subtractive: nearer-depth surfaces subtract from the layer 4 drive, eq 32; pruning by nearer surfaces, eq 52; enrichment from nearer boundaries, eq 54 | f_2 = 0.5, f_3 = 3; tau_1 = 3; tau_2 = 1; theta_J = 0.5 (small), 1.5 (large) | eq 32, 52, 54 (p. 28, 32, 33) |
| YG05 (353) | subtractive pruning of the layer 4 input, delta times the sum over nearer depths of F | delta = 10, upsilon = 0.20; F not defined in the paper; pruning group alpha_b = 1, U_b = 1, L_b = 1, C = 1, sigma_c = 3, S = 0.75, sigma_s = 3 | eq 19, 20 (p. 29); eq 35 to 39 (p. 31 to 32) |
| sLAMINART (438) | multiplicative gain on the layer 4 input: v' = ... (1 + mu f), f from the surface contours | alpha = 0.001, gamma_b = 2, gamma_m = 0.04, mu = 5; f decays with alpha = 10 | eq 22 (p. 38 to 39); eq 39 to 42 (p. 42 to 43) |
| 3D ARTSCAN (527) | multiplicative contour gain on the binocular boundary, (1 + 3.2 sum h(G^C) J^CB) | 3.2 | eq 33 (p. 28) |
| 387 (Cao and Grossberg 2005) | product, A28: v = (drive of A27) * (1 + alpha_f f) * (delta + (1 - delta) h(f)), with f = [f_L - theta_f]+ + [f_R - theta_f]+ (A29); with f = 0 the gain is delta = 0.2, which suppresses unfed layer 4 cells | alpha_f = 1.1, delta = 0.2, theta_f = 0.03 | A28, A29 (pp. 51 to 52) |
| 436 (Grossberg and Howe 2003) | none; no surface feedback equation | | |
| 1.12.408 paper sec 4.9; 1.12.524 paper sec 7; 1.12.491 paper sec 13 | words only: contour cells are an on-centre off-surround of filled-in contrast; inhibition across depth falls as the depth difference grows | none | 408 p. 74 to 76; 524 lines 309 to 315; 491 sec 13 |

The two forms of the feedback differ in kind. Fang and YG05 subtract a depth-indexed signal from the drive. sLAMINART, 387 and 3D ARTSCAN multiply the drive by a gain. Neither form has the falling inhibition of 408 and 524. For a build of Fang's stages the subtractive form is the printed one.

#### E. Habituative transmitter

YG05 prints no habituative transmitter. Its eq 7 is the layer 6 attention Gaussian, with sigma unprinted (1.12.353 extract, sec 3 table and eq 7 row). The habituative transmitter is in 1.12.397 eq 7 (p. 58): (1/delta) dh/dt = (A_h + 1/(1 + theta [J - epsilon]+)) (1 - h) - B_h h [J - epsilon]+. Its developmental constants are A_h = 0.1, B_h = 1.0, theta = 1000, epsilon = 0.1, delta = 0.1 (1.12.397 p. 61). sLAMINART's gate (eq 36) is a different form, listed in section 4.2 C. Fang prints no transmitter, so the base in 4.1 does not use one.

## 5. Parameters

### 5.1 Printed constants for the recommended base

The table lists every constant Fang prints for the depth and binocular stages, with its page (1.12.437 extract sec 4). Fang says every simulation used one parameter set (p. 21), and it labels none as fitted.

| Symbol | Printed value | Where | Status in paper |
|---|---|---|---|
| eps; alpha | 1e-5; 10 | after eq 2 (p. 21) | as printed |
| e_excit; e_inhib = e_leak; c_m | 10; 0; 1 | p. 21 | chosen |
| mu; nu | 1000; 10000 | eq 6 (p. 23) | chosen |
| phi_g; sigma_g | 0.076; 1.5 | eq 14 (p. 24) | chosen |
| Gabor small scale (phi_b, tau, sigma_p, sigma_q) | 4.4, 3, 0.6, 0.6 | after eq 12 (p. 23) | chosen |
| Gabor large scale, eq 12 set | 0.01, 120, 48, 48 | after eq 12 (p. 23) | chosen; conflicts with the set below (section 9, item 6) |
| Gabor large scale, simple cells | 0.1, 30, 12, 12 | after eq 19 (p. 25) | chosen |
| theta_f (small, large) | 0.1, 7 | after eq 11 (p. 24) | chosen |
| theta_s (small, large) | 7, 1 | after eq 19 (p. 25) | chosen |
| gamma_1; rho_1 | 0.29; 5 | after eq 21 (p. 25) | chosen |
| gamma_2; rho_2 | 4.5; 4 | after eq 23 (p. 26) | chosen |
| f_1 | 0.5 | after eq 24 (p. 26) | chosen |
| lambda | 0.21 | after eq 33 (p. 28) | chosen |
| f_2; f_3 | 0.5; 3 | after eq 33 (p. 28) | chosen |
| theta_J (small, large) | 0.5, 1.5 | after eq 33 (p. 28) | chosen |
| eta_1; theta_t | 3; 3 | after eq 34 (p. 29); eq 35 (p. 29) | chosen |
| eta_h; phi_h (small, large); delta_h (small, large) | 25; 0.5 and 0.25; 7 and 70 | after eq 38 (p. 30) | chosen; the list names eta_k where eqs 37 and 38 use eta_h (section 9, item 7) |
| beta_p | 1 | eq 39 text (p. 30) | chosen |
| eta_2 | 50 | eq 43 text (p. 31) | chosen |
| eta_3; eta_4 | 200; 0.5 | eq 44 text (p. 31) | chosen |
| g (small: phi_g, sigma_g; large) | (1.25, 0.8); (4, 6.4) | after eq 44 (p. 31) | chosen |
| tau_1 (pruning) | 3 | after eq 52 (p. 33) | chosen |
| tau_2 (enrichment) | 1 | after eq 54 (p. 33) | chosen |
| Depth planes | 3 (d = 1 near, 2 fixation, 3 far) | p. 22 | chosen |
| Allelotropic shift e | -16 near, 0 fixation, +16 far; units not printed | p. 22 | chosen |
| Table 2, M_dd' | Near to Fixation 2.5; Near to Far 2; Fixation to Near 1.5; Fixation to Far 1.5; Far to Near 2; Far to Fixation 2.5 | Table 2 (p. 31) | chosen; asymmetric (section 9, item 3) |
| Orientations simulated | 2 | p. 22 | as stated |

The same table with the orientation convention reads as follows. Table 2's Near row gives the inhibition onto the near plane from the others, which is how sLAMINART reads it (extract 438 sec 9, item 2) [inferred]. Fang's own text does not say which index is the inhibited plane.

### 5.2 Unprinted quantities

Fang prints no value for phi_z (eq 4, p. 23, "much less than 1"), phi_p (eq 39, p. 30), the stimulus lattice size, the unit of the shift e, the Euler step (p. 21 says step sizes were varied and gives none), the initial conditions, the disparity of the stimulus planes, the stimulus contrast and dot density for Figures 1 to 3, and mu and nu for eqs 28, 47 and 53.

YG05 leaves unprinted alpha_bf (eq 40), eta^- (eq 12), the attention sigma (eq 7), the attention amplitude, U_1 and L_1, the kernel sizes of C and S, and F (eq 19).

sLAMINART leaves unprinted tau, E_leak, E_excit, E_inhib, g_leak, v_fire, epsilon (eq 31, 32, 44), the LGN Gaussian width (eq 9), the shift-to-angle mapping, and the initial conditions.

436 leaves unprinted the shift units, the lattice spacing, the Y term of A20 to A23, the Euler step size, and the initial conditions. 387 leaves unprinted delta_I (A19, A34), epsilon (A36), the constants A, B and C of A2, the shift units and the integration step. Neither prints a falloff function for its Table 2.

## 6. Interfaces

| Source | Target | Signal | Sign | Type | Time scale | Locator |
|---|---|---|---|---|---|---|
| S01 front end (LGN ON and OFF) | S04 V1 layer 4, blob FIDO, V2 thin stripe, V4 | illuminant-discounted ON and OFF contrast X | excitatory | driving | fast | 437 eq 13 to 17, 26, 27, 45, 46, 52 |
| S02 V1 layer 2/3 complex cells | V2 layer 4 (S04) | boundary signal C through Gamma | excitatory | driving | not printed | 437 eq 24, 25, 33 |
| S02 V2 bipole boundary | S03 surface gate | boundary gate r, Z | inhibitory gate | gating | fast | 437 eq 6, 28, 47, 53 |
| S03 surface (monocular FIDO) | S02 boundary | filled-in contour signal F^1, F^2 | excitatory at own depth | modulatory | fast | 437 eq 24, 25, 32, 33 |
| S04 nearer depths | S04 farther depths | pruning, eq 52; enrichment, eq 54; layer 4 subtraction, eq 32 | inhibitory, excitatory | depth-indexed | fast | 437 eq 32, 52, 54 |
| S04 V2 bipole (all depths) | S04 disparity filter | T at other depths | inhibitory across depth | off-surround | fast | 437 eq 43 |
| S04 V4 visible surface | S03 and S06 | visible surface output Z^{B,on/off,4} (rectified difference, printed) | excitatory | output | fast | 437 eq 55, 56 (p. 33) |
| S06 shroud (attention) | S04 surface | shroud on an attended surface makes it nearer and darker | excitatory | modulatory | not printed | 408 Fig 42c caption, p. 72; sec 4.10, p. 78 |
| S03 surface contours | S13 attention pointers | high-curvature contour positions | excitatory | driving | not printed | 408 Fig 44 caption, p. 75; sec 4.9, p. 76 |
| S01 (attention to layer 6) | S04 layer 6 | Gaussian input A | excitatory | modulatory | not printed | 353 eq 6 to 8 (sigma unprinted) |
| Across-depth surface contours (S04) | S02 boundary at farther depths | off-surround across depth, inhibition falling with depth difference | inhibitory | modulatory | not printed | 408 sec 4.9; 524 sec 7 (no equation) |

Fang's eq 52 and eq 54 are the signals the base needs across depths. The falling inhibition of 408 and 524 is not an interface with a printed form (section 8, build item 12).

## 7. Results the subsystem must reproduce

Each row gives the printed measure. Most results are qualitative, and the papers print no fit statistic for depth.

| Result | Paper and locator | Printed measure |
|---|---|---|
| Dense random-dot stereogram: most V1 false matches suppressed in V2 | 437 sec 6; Fig 1b against 1d (p. 14, p. 18) | qualitative |
| Without blob-to-interblob feedback, many spurious horizontal boundaries | 437 sec 6; Fig 1c (p. 18) | qualitative |
| Sparse stereogram: square captured at near and far depths | 437 sec 6; Fig 2c, 2d (p. 18) | qualitative |
| Occluded bar completed behind its occluder | 437 sec 6; Fig 3d (pp. 19 to 20) | qualitative |
| Unique transparency: far boundary pruned by the near surface, far filling-in contained | 353 sec 6; Fig 12 (p. 15) | qualitative |
| Bistable transparency: attention lets either stem win | 353 sec 6; Fig 13 (p. 15) | qualitative |
| Neon colour spreading at near depth; corner squares filled at far depth | 353 sec 6; Fig 15 (p. 18) | qualitative; the paper calls the neon surface weak |
| Eighteen stereogram displays: da Vinci, dichoptic masking and release, Panum's limiting case, two contrast variants, Venetian blind, Gillam et al. displays, closure, polarity reversal | 438 sec 6 (listed pp. 15 to 33) | qualitative, each with "correctly predicts" |
| Smallman and McKee contrast ratio: critical ratio a straight line of slope 1 on log axes | 436 sec 3.2.3, Fig 10 (p. 18) | slope 1; no fit statistic printed; the figure data were not extracted |
| Single-bar exception: bars fuse at any contrast ratio | 436 sec 3.2.4 (p. 19) | qualitative |
| Panum's limiting case: one bar matched by two; both matches survive | 589 sec 6 (Fig 4a, p. 6) | qualitative |
| Dichoptic masking: masked when unfused, unmasked when a binocular match moves the mask in depth | 589 sec 6 (Fig 6, pp. 8 to 9) | qualitative |
| Brighter Kanizsa square looks closer | 491 extract sec 6 (Fig 7; p. 625) | qualitative; the square's brightness and depth covary (p. 625) |
| Shift ratio: model histograms at D- = 0.2, sigma_inh = 1.0 peak at absolute disparity with a secondary mass near relative disparity | 524 sec 6; Fig 12D (p. 9 render) | by eye against Thomas et al. 2002 (53, 75 and 91 shifts); no statistic |
| Border ownership: latency 2 to 3 membrane constants, 20 to 30 ms, same across square sides of 1 to 3 times the connection range | 572 sec 6; Fig 3E to 3G | qualitative against Sugihara et al. 2003 (abstract, about 30 ms) |
| Border ownership: the ownership reversal of a modified C-shape and an occluding bar | 571 Fig 9, p. 4319 | predictions; no data |
| Border ownership: response order of the B-cell pair matches the recorded V2 cell, three Zhou et al. stimuli | 571 Fig 6D (p. 4316) | qualitative; model units against spikes per second |
| Benary cross white: 0.8; gray on white cross 0.45; gray on black 0.5 | 334 sec 6 (p. 17) | model values; about 10 percent illusion; no tolerance printed |
| Checkerboard: X display gray 0.45; cross display gray 0.55 | 334 sec 6 (p. 25, Fig 23) | model values; no tolerance printed |
| Necker cube: switches between interpretations and returns at steps 15, 49, 77 and 100 | 397 sec 6 (p. 41 to 43, Fig 21) | qualitative; "cannot be taken for granted" (p. 43) |
| Slanted filling-in: depth value rises with slant | 397 sec 6 (p. 46 to 49, Fig 23d) | qualitative |
| Brighter Kanizsa square looks nearer | 491 sec 6 (Fig 7; p. 625); 408 sec 4.11 | qualitative |

## 8. lamina status and what a build needs

### 8.1 What exists

lamina has no depth code. A grep of `src/main/java/com/hellblazer/lamina/cortical` for disparity, binocular, stereo, depth, FIDO, FACADE, ownership, surface contour, pruning, enrichment, allelotropic and fixation returns two hits and no code. Both hits are in `fillingin/package-info.java`: line 5 cites Fang and Grossberg 2009 eqs 4 to 7, and line 18 says the binocular and depth structure of the cited models is not built. The lamina tree has no depth index, no binocular stage, no disparity filter, no FIDO other than the monocular one, no pruning or enrichment, and no border-ownership cell.

| Item | Code | Status against the print |
|---|---|---|
| Boundary gate, eq 6 | `fillingin/BoundaryGate.java` (header line 9) | matches the form of 437 eq 6 with the same-depth sum; mu = 1000 and nu = 10000 at `FillingInParams.java:25` and `:26`, which match the print |
| Filling-in diffusion, eq 4 and steady state, eq 8 | `fillingin/SurfaceFillIn.java` | monocular, one channel, no depth index |
| phi_z = 0.001 | `FillingInParams.java:24` | engineering; the print gives only "much smaller than one" |
| Citation of eq 6 | `FillingInParams.java:25` and `:26` cite "eq 6 p. 56" | wrong page: 437 eq 6 is on p. 23 (extract 437 sec 4 and sec 11) |
| Binocular and depth structure | `fillingin/package-info.java:18` | stated as not built |
| Bipole kernel | `laminart/LaminartOrientations.java:183` and `:186`, lambda = 90 and mu = 11 | engineering; borrowed from Ross, Grossberg and Mingolla 2000 eq 26; no depth index; not the Fang bipole (eq 34 to 38) |
| LAMINART front end and layers | `laminart/LaminartCircuit.java` (header line 26, Raizada and Grossberg 2001) | monocular only |
| Orientation planes | `laminart/LaminartLattice.java:6` | index = (k * rows + r) * cols + c, orientation only; no depth axis |

### 8.2 What a build needs

The build list follows the base in section 4.1. Items are ordered by dependency. Items 1 to 3 are the structure everything else sits on.

1. A depth axis on every depth-indexed state. The lattice indexes orientation planes only (`LaminartLattice.java:6`). A depth axis needs its own index and its own batch layout (numerical computing rule: one fused loop, no copies).
2. The allelotropic shift as an index shift: the left input at (i + e) and the right at (i - e) for each depth (437 eq 21, 26, 33, 45, 52). The shift units are unprinted, so the first build must fix a pixel or degree value and record it as engineering.
3. Two monocular inputs per cell, which the lattice does not have. The binocular obligate cell takes both (437 eq 21).
4. Layer 3B interneurons (437 eq 22, 23) and the binocular obligate cell (eq 21). Kit terms: shunting with rectified linear sums. These are not built.
5. Layer 2/3 binocular complex cell (437 eq 25), gated by the blob feedback F^1.
6. V1 blob FIDOs per depth (437 eq 26 to 31): diffusion gated by the binocular complex cells (eq 28). This is the monocular gate in a depth-indexed form.
7. V2 layer 4 with the nearer-depth subtraction (437 eq 32), f_3 = 3, and the interblob input Gamma (eq 33, lambda = 0.21).
8. V2 layer 2/3 bipole per depth (437 eq 34 to 38): long-range kernels H (eq 37, 38), interneurons P (eq 39 to 42), competition Lambda (eq 44). The kit's bipole and inhibitory interneuron terms cover the form, but the kernels and their constants are new.
9. The disparity filter (437 eq 43, eta_2 = 50, Table 2). Kit type: rectified off-surround across depth. The kit has an off-surround in position only. This is a new term type, and the depth coupling needs its own index.
10. Thin-stripe FIDO per depth (437 eq 45 to 50), pruning by nearer surfaces (eq 52, tau_1 = 3), and boundary enrichment from nearer boundaries (eq 54, tau_2 = 1). Each is a sum over nearer depths, so each needs the depth index in both directions.
11. V4 binocular FIDO (437 eq 51 to 56). It takes the pruned input and the enriched boundary, gated by eq 53.
12. The across-depth off-surround of 1.12.408 sec 4.9 and 1.12.524 sec 7. It is the surface-contour cell: an on-centre off-surround of filled-in contrast, where the same-depth boundary is strengthened and the farther-depth boundary is inhibited with the inhibition weakening as the depth difference grows (408 p. 74 to 76, Fig 44 and 45; 524 lines 309 to 315). No held paper prints its form. The nearest printed forms are the Table 2 values of Fang eq 43 and sLAMINART eq 30, which are fixed per depth pair rather than a function of the depth difference. Fang's Table 2 happens to fall with distance in the Near row (2.5 at one plane apart, 2 at two) and not in the Fixation to Far entries (1.5 at one apart, 2.5 at the other side). A build must choose the falloff, record it as engineering, and show that Table 2 and the chosen falloff agree at the printed pairs.
13. The across-depth surface-to-boundary feedback in its subtractive form (437 eq 32, 52). Keep the multiplicative gain of sLAMINART eq 22 out of the base unless a test needs it.
14. Habituative transmitters (1.12.397 eq 7, constants p. 61). Fang prints none, so this item is optional for the base.
15. Attention input to layer 6 (YG05 eq 7). Its sigma is unprinted. Optional for the base.
16. Engineering constants: phi_p (437 eq 39), the lattice, the time step, the shift units, and the stimulus contrast for the figure tests. Each is recorded as engineering with its source.

The smallest first build is a binocular test on the base and not on 436 or 387 constants. [inferred] The round 1 report proposed the 387 obligate constants with the 436 Table 2. The base prints its own obligate constants (437 eq 21) and its own Table 2 (p. 31) in one paper, and the 3D ARTSCAN paper (527 eq 33) prints the same three obligate constants with no source; it cites Grossberg and Howe (2003) for the theorem (527 extract sec 4) and does not cite 387. The test: two monocular bars with the contrast-ratio sweep of Smallman and McKee (1995), which the held papers describe but do not print as data (open item 10). The pass condition is that the critical contrast ratio falls on a line of slope near 1 on log axes, and that a single-bar input fuses at every ratio. The test needs the Smallman and McKee data before the slope can be scored.

## 9. Corrections and inconsistencies

Each line gives what the report or a paper said, what the print says, and the locator.

1. Round 1 report, part 1 sec 0 to 3, the row for 1.12.589: "unfused boundaries are assigned to the fixation plane." 1.12.589 has no such statement. It gives monocular units zero-disparity kernels (p. 12), and it calls zero disparity the fixation plane (pp. 5, 6, 16). The unfused-boundary claim is therefore not in 1.12.589. 1.12.436 sec 8 (p. 31 to 32) attributes the fixation-plane assignment to its predecessor, the McLoughlin and Grossberg model, and says its own model adds unfused boundaries to all planes, so single bars fuse at any contrast ratio. The claim therefore survives only as 436's account of its predecessor. Whether that predecessor is 1.12.589 is [inferred]: 436 cites a 1998 article, and the store holds the 1996 technical report, which prints no such assignment.
2. Survey note, quoted in round 1 part 2 sec 7(f): "1.12.353 uses three depth planes at -16, 0 and +16." 1.12.353 prints two planes, near at shift 0 and far at shift 3 (paper sec 9.1, p. 15; A4 and A9 for the shifts, pp. 27 and 30; A8 for the count, p. 30). The three-plane set at -16, 0 and +16 is 1.12.437's (p. 22).
3. Round 1 report, part 1 sec 3 and part 2 sec 7(c): "m = 1.3 from near to far, m = 2.8 from far to near." The print gives m_dd' = 1.3 for d = 1 (near) and d' = 2 (far), and 2.8 for d = 2 and d' = 1 (1.12.353 eq 27, p. 30). Whether m_dd' is the weight onto d from d' is not stated, and the print does not say (1.12.353 sec 9, last paragraph).
4. The YG05 values 1.3 and 2.8 (eq 27) are not 436's Table 2 values for the same plane pair (section 4.2 B). 436 has 1.3 at Zero/Near and 2.8 at Near/Zero. Under the [inferred] index order above, YG05 has 1.3 near from far and 2.8 far from near. The numbers recur on different pairs.
5. Fang's Table 2 caption says the inhibition is between cells that "share a monocular input", which is symmetric by description. The table is asymmetric (Near to Fixation 2.5, Fixation to Near 1.5). The text does not reconcile the two (1.12.437 extract sec 9, item 3).
6. Gabor sets: Fang eq 12 gives (0.01, 120, 48, 48) for the large scale, and the text after eq 19 gives (0.1, 30, 12, 12) for the large-scale simple cells, using "defined in eq 12". The paper does not say which set applies to the FIDO kernels (1.12.437 extract sec 9, item 4).
7. Fang eq 37, 38 use eta_h; the parameter list after eq 38 names eta_k (1.12.437 extract sec 9, item 6). Eq 37 and 38 are used as eta_h.
8. Round 1 part 3, sec 12 asked for the 436 and 387 five-plane counts to be checked. Both extracts now print five planes with shifts -8, -4, 0, +4, +8 (436 p. 6 and Table 1 p. 39; 387 p. 9 and Table 1 p. 48). Confirmed.
9. The 387 obligate constants are gamma_1 = 0.1, alpha = 7.2, theta = 0.4 (A10, p. 48), as the round 1 report had them. 1.12.527 eq 33 prints gamma_1 = 0.1, kappa = 0.4, alpha = 7.2 (p. 28) as its own constants and does not cite 387 for them.
10. Round 1 part 1 sec 3 lists 1.12.524 as read by excerpt only. The extract now reads the whole text. The paper has no equations. Its Figure 12 and 13 values were read from the render and are approximate (524 sec 1).
11. Round 1 part 1 sec 2 and the survey note: Fang and Grossberg 2009 "not in T3". The paper is in the store as 1.12.437 (round 1 part 2 sec 7(k) already corrects this).
12. Round 1 part 3 sec 12 for 1.12.437 asks for "surface capture" equations. Fang has no separate surface-capture set. Capture is the boundary-gated filling-in at three stages, eq 26 to 31, 45 to 50 and 51 to 56 (1.12.437 sec 10).
13. FillingInParams.java:25 and :26 cite "eq 6 p. 56" (section 8.1). Fang's eq 6 is on p. 23.
14. Grid sizes confirmed: 436 uses 55 by 70 (p. 35); 387 uses 30 by 60 (p. 46).
15. The layer 2/3A to layer 5 to layer 6 loop that selects 3D groupings is stated in 436 paper sec 4.4 (pp. 34 to 35) in text only, with no equation. 1.12.437 prints no such loop, and 1.12.353 eq 6 has no feedback from layers 2/3 to layer 6 (1.12.353 extract sec 11, the layer 6 entry).
16. 1.12.397 printed errors. The survey note's list is confirmed on the render (1.12.397 sec 9): eq 56 uses (i + j)^2; eq 58 and 62 divide by zero at j = 0 and d = 0; eq 69 has a positive exponent; eq 71 swaps C and S relative to eq 65; eq 73 is a sum where the text says a difference; eq 49 writes H^Ed where the text defines H^Eg. Two more are printed: eq 39 prints A_h where B_h is meant, and eq 4 and eq 9 to 12 differ in sigma and sigma squared.
17. 1.12.589 eq 7: as printed, the same-disparity kernel N_pdd = D_d [exp(-sigma_c p^2) - exp(-sigma_s p^2)], with sigma_c = 0.015 and sigma_s = 0.15, is zero at p = 0 and positive elsewhere. The Fig 3 caption says within-disparity inhibition sharpens the response, which this sign pattern does not do (1.12.589 sec 9). Either the two sigmas are swapped or the form differs. A build must choose.
18. 1.12.589 names its own year as 1996 (TR 96-022). Later papers cite it as McLoughlin and Grossberg 1998: 1.12.438 sec 8 and 1.12.437 sec 8 both do so. The store holds the 1996 technical report, not the 1998 journal version.
19. 1.12.438 eq 39 writes f_ijk with no d index where every other term writes f_ijkd (1.12.438 sec 9). Read as a typo.
20. 1.12.438 Table 2 caption does not state which index is the inhibited plane. The table reads that way if the row is the inhibited plane (1.12.438 extract sec 9, item 2) [inferred]. Fang's table is consistent with that reading at the Near and Fixation rows.
21. 1.12.438 eq 25 and 26: sigma_p = 20 is wider than the 11 by 11 window; not checked against CG05 (1.12.438 sec 9).
22. 1.12.353 eq 27 is printed for vertical orientation only (k = 1). The round 1 report's part 2 sec 7 does not mention this restriction.
23. 1.12.408 extract sec 9 item 1: the contour-strength statement at corners contradicts the Fig 44 caption on the direction of the corner effect. The text does not reconcile the two. This affects the across-depth off-surround build item 12.
24. 1.12.491 Figure 12A and 12B number the same pathways differently (1.12.491 extract sec 9, item 1).
25. 1.12.337: no depth content; the round 1 S04 report's section 12 entry for it was not found (1.12.337 sec 10). The question list it answers came from the S03 and S02 briefs.
26. 1.12.527 eq 47 and eq 50: the subscripts in the exponent do not match the labels. The off-surround kernel would have sigma 0.5 as printed (1.12.527 extract sec 9, items 1 and 2). This is outside the depth stages and is noted for S06.
27. 436 Table 2 is not a monotone function of separation (p. 39). In the Near row the adjacent Zero entry (2.8) is larger than the adjacent V.Near entry (0.4). The 387 Table 2 (p. 53) has the same pattern (Near row: 0.4, -, 2.5, 2, 0.4). The paper prints no falloff function, so the across-depth falloff of section 8.2 item 12 cannot be taken from either table.
28. 436 A12 applies the allelotropic shift s to the horizontal monocular inputs C^H (p. 38). The text says horizontal contours cannot fuse (p. 6, p. 7). A horizontal shift on horizontal contours is not explained.
29. 436 uses beta for two constants: 4 in A8, A9 and B1 to B5 (layer 3B interneuron inhibition), and 0.21 in A13 (monocular connection to V2). A build that reads one value for the other changes the obligate window.
30. 436 sec 9 refers to Figures 18a and 18b for the simulated and calculated obligate outputs (p. 42); those are Figure 19 (p. 38). Figure 18 is the circuit diagram (p. 35).
31. 436 A8 and A9 use +/- shorthand; B2 to B5 spell out the lists and are used as the reference. 436 says layer 4 cells respond to one polarity (sec 2.1, p. 36), but A4 to A7 give every cell both polarities.
32. 387 A28 is a product, (drive) times (1 + alpha_f f) times (delta + (1 - delta) h(f)). The round 1 spec's sum form gives gain 1 for unfed cells, where the product gives 0.2. Section 4.2 D uses the product.
33. 387 sec 1 (p. 8) says the surface feedback prunes boundaries "at the same positions and further depths". No printed equation does this: A28 and A29 index by one depth, and the only cross-depth term on boundaries is A35, which acts on g.
34. 387 gives the monocular and binocular complex cells different beta (8 in A25, 7 in A13) and different theta (0.4 in A25, 0.1 in A14). The text says the monocular cell uses "the same parameter values" as the binocular one except those listed (p. 51). A build that reads "same" gets beta wrong.
35. 387 A35 uses s' without a definition; the text says only "positional shifts s and s' (see Table 1)" (p. 53). Reading s' as the shift of depth d' is [inferred].
36. 387 App B defines Gamma = gamma_1 + S_L + S_R (p. 56). It is not a term of the dynamic A10 (p. 47); the round 1 spec's statement that A10 contains Gamma is wrong.

## 10. Open items

1. The Table 2 renders of 1.12.436 (p. 39) and 1.12.387 (p. 53) were read from the extracts' transcriptions, which were checked against renders for the equations but not for every Table 2 cell. A render check of both tables is still open.
2. 1.12.364 (Grossberg 1987b, binocular theory) prints no equations, no constants and no depth-plane count. It states mechanisms in words only (its section 18, p. 130, and section 25, p. 143). The binocular constants the FACADE papers leave unprinted are therefore still unprinted in the store. The S04 expectation that 1.12.364 would supply them was wrong.
3. The across-depth falloff of 1.12.408 sec 4.9 and 1.12.524 sec 7 is not printed in any held text. The Figure 45 caption of 1.12.408 and the Figure 9 caption of 1.12.524 were not rendered. No held paper is known to give the falloff as an equation.
4. The V1 to V2 absolute-to-relative disparity transform, which 1.12.524 sec 8 cites to Grossberg, Srinivasan and Yazdanbakhsh (2011), has no held extract. The catalog record was not checked in this round. If it is absent from the store, it belongs in the missing-papers list. Its equations would supply the side signal of the 3D LAMINART ownership account (section 3.3).
5. Fang's phi_z and phi_p, the stimulus parameters of Figures 1 to 3, and the Euler step are unprinted. The printed bracket placement of eq 34 was checked only at the render's resolution (1.12.437 sec 3, last note). No held paper is known to print them.
6. YG05's alpha_bf (eq 40), eta^- (eq 12), the attention sigma (eq 7) and F (eq 19) are unprinted. The extract records no appendix for them.
7. The depth-plane count of 1.12.397 is three in its simulations and D1 to D5 in its Figure 4 labels. The text does not say whether five planes were used.
8. The Table 2 index convention is unprinted in Fang, 436 and 387. 436 (p. 40) and 387 (p. 53) both say the zero plane inhibits near and far more than they inhibit it, which holds only under the row-inhibited reading [inferred]. sLAMINART reads it the same way. The YG05 pairing (section 9, item 4) needs the same answer.
9. The Smallman and McKee (1995) contrast data (GH03 Fig 10), the Thomas et al. (2002) shift data as tabulated in 1.12.524 Figs 12 and 13, and the Zhou et al. (2000) border-ownership data cited by 1.12.571 are needed as acceptance targets. None is in the store. The round 1 report's missing-literature list (part 3 sec 11) also names Ohzawa, DeAngelis and Freeman (1990), Poggio and Fischer (1977), and Fleet, Wagner and Heeger (1996), none held.
10. Smallman and McKee (1995) is needed to score the first build test in section 8.2.
