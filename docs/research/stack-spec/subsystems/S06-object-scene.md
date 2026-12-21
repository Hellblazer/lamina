# S06 object-scene

Level 2 document for the modular cortical stack. It is built from the paper extracts in `papers/` (locators are `papers/<tumbler>.md`, then the equation, section, figure or page), from the round-1 reader reports in T3 (collection art-architecture, `spec-r1-S06-object-scene-2026-12-15`, parts 1 of 2 and 2 of 2, cited here as R1-1 and R1-2), and from lamina's code under `src/main/java/com/hellblazer/lamina/cortical/`. In this document |x| is the L1 size of a vector, as the papers print it, and is written as ‖x‖ inside tables so that the table syntax is not broken.

Terms used throughout. The kit is lamina's cortical term library (`cortical.kernel`, `cortical.pathway`, `cortical.layer`). A shroud is the attentional gate that a surface or object forms as an attended region, which keeps its category active while it lasts. Complement coding presents each input as the pair (x, 1 - x), so that its size is fixed. A Weber law makes a learned weight fall as 1/(L - 1 + n) for an input of n active elements. CBD is choice-by-difference, the dART signal rule T_j = S_j + (1 - alpha) Theta_j. CAM is dART's power-law choice rule (eqs 26, 27). MTM is medium-term depletion of the coding weights, on the time scale of search.

## 1. Scope

This subsystem computes which category a pattern belongs to in the ART and ARTMAP family, and how views of an object are bound into invariant object and scene categories. Two groups of models are covered. The first is the category learner: ART 1 and ART 2, ART 3, fuzzy ART, fuzzy ARTMAP, distributed ART (dART) and the classifier of ARTSCENE, Default ARTMAP 2. The second is the ARTSCAN family, in which an attentional shroud gates the learning of view categories as the eyes move (ARTSCAN, pARTSCAN, dARTSCAN, 3D ARTSCAN), and ARTSCENE, which classifies scenes from gist and texture categories.

Ownership of the laws is marked in every table. The choice, match, vigilance, reset and search laws of the ART cycle belong to S07 (matching-search). This document lists their printed forms in §4.5 so that the models can be compared, and it does not derive them. Where a row is marked S07, the matching-search document (`subsystems/S07-matching-search.md`) is the one that states the law and its parameters. The generic forms, namely shunting, habituative gates, instar and outstar laws and signal functions, belong to S15 (foundations). This document names which ART law reduces to which generic form and does not restate the generic form. The category learning laws, which are the weight updates applied to view, object and name categories, belong to S06. So do the attentional shroud and its gain fields, the view and object integrators, and the shroud-gated reset of an integrator.

The boundary and surface inputs come from S02 and S03. The depth term comes from S04. The eye position, the corollary discharge of a saccade target and the saccade targets come from or go to S13. The motion transient comes from S05 and the basal-ganglia gain from S10. Working memory (S08) and chunking (S09) are outside this subsystem. lamina's KG14 chunk field uses ART-style search, which is S07 and S08 territory, and §8 mentions it only where it shares a name or a constant with the ART family.

## 2. Model lineage

Years are the printed years of the paper. Catalog years that disagree are in §9. "Replaced or absorbed by" names the later model in this set that the source says takes over the role; where the source names none, the cell says so.

| Order | Model | Tumbler | Printed year and venue | What it added | Replaced or absorbed by | Source |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | ART 1 | 1.89.21 | 1987, Computer Vision, Graphics, and Image Processing 37 | Binary categories; F2 makes a choice; the 2/3 rule (eq 47) matches the input with the top-down template; F2 is reset by the orienting node A when ‖X‖ / ‖I‖ < rho = P/Q (eq 23). | ART 2 for analog input; fuzzy ART for analog input with the MIN operator (1.12.275 §8). | `papers/1.89.21.md` (whole text; equations read from page images) |
| 2 | ART 2 | 1.89.25 | 1987, Applied Optics 26(23) | Analog F1 with three internal levels and gain-control normalization; an analog match r (eq 20); an analog orienting reset (eq 21). | ART 3 keeps its short-term memory equations (1.89.22 §8). Fuzzy ART replaces its analog choice with the MIN operator (1.12.275 §8). | `papers/1.89.25.md` |
| 3 | ART 3 | 1.89.22 | 1990, Neural Networks 3:129 to 152 | Chemical transmitter search; homologous fields in a hierarchy, so that ART 3 removes the asymmetry between the two search loops (1.89.22 §8). | None named in the set. | `papers/1.89.22.md` |
| 4 | Fuzzy ART | 1.12.275 | 1991, Neural Networks 4(6) | MIN replaces intersection; complement coding; the box geometry; stable learning at beta = 1. | Fuzzy ARTMAP (1.12.254 §8). dART reduces to fuzzy ART when its coding is winner-take-all (1.89.23 §1). | `papers/1.12.275.md` |
| 5 | ARTMAP (binary) | 1.12.315 | 1991, Neural Networks 4(5) | Supervised two-module map with ART 1 modules; match tracking (eq 40). | Fuzzy ARTMAP (1.12.254 §8). | `papers/1.12.315.md` (eqs 28 to 41, read in full) |
| 6 | Fuzzy ARTMAP | 1.89.35 (journal); 1.12.254 (IJCNN) | 1992, IEEE Transactions on Neural Networks 3(5); IJCNN version 1992 | Fuzzy ART modules joined by a map field; match tracking; the Minimax rule; voting over input orders. | The IJCNN version prints the map field and match tracking in words only (1.12.254 §3); the journal version prints them (1.89.35 eqs 34 to 36, p. 704; eq 39). Default ARTMAP 2 is the classifier of ARTSCENE (1.12.329 §1). | `papers/1.89.35.md`; `papers/1.12.254.md` (no equations printed) |
| 7 | Order of search | 1.12.292 | 1996, Neural Networks 9(9) | Search order among committed categories as a function of the choice parameter; the Result D bound (eq 72). | Not a model; an analysis of fuzzy ART and fuzzy ARTMAP. | `papers/1.12.292.md` |
| 8 | dART | 1.89.23 | 1997, Neural Networks 10(8) | Distributed code; dynamic weights [y_j - tau_ji]+ in place of multiplicative weights; threshold learning laws; the dARTMAP extension (§8). | dARTMAP (Carpenter, Milenova and Noeske 1998, not held). | `papers/1.89.23.md` |
| 9 | Distributed ARTMAP talk | 1.12.244 | 2003, KES 2003 invited abstract | A claim that distributed codes give continuous predictions and that the method finds multi-level structure. | None. | `papers/1.12.244.md` (no equations, no data) |
| 10 | Default ARTMAP 2 | not held | 2007 (Amis and Carpenter) | Classifier with one module for the gist and one per texture rank; the appendix equations A1 to A21. | Used by ARTSCENE. | Printed as the appendix of `papers/1.12.329.md`, from a technical report copy [excerpt]. |
| 11 | ARTSCAN | 1.12.392 | 2009, Cognitive Psychology 58(1) | An attentional shroud, fed by surface representations, gates the learning and the reset of view-invariant object categories. | pARTSCAN, dARTSCAN and 3D ARTSCAN extend it. | `papers/1.12.392.md` (whole text; Appendix 1 equations read from page images). |
| 12 | ARTSCENE | 1.12.329 | 2009, Journal of Vision 9(4); the copy read is TR CAS/CNS-TR-07-017, revised 2008 | Gist and texture categories for scenes; three texture ranks processed in order of size; the Default ARTMAP 2 classifier. | ARTSCENE Search is named in 1.12.351 §2 (Chang, Grossberg and Cao 2014, not held). | `papers/1.12.329.md` |
| 13 | pARTSCAN | 1.12.501 | 2011, Cao, Grossberg and Markowitz | Persistent view integrators and an outstar from the integrator to an object category, giving position invariance. | Not replaced in the set. | `papers/1.12.501.md` (whole text; equations read from page images). |
| 14 | dARTSCAN | 1.12.499 | 2012, Cognitive Psychology 65(1) | Several object shrouds at once; a prefrontal spatial shroud; transient (MT-like) cells; a basal-ganglia gain on inhibition. | Not replaced in the set. The paper names ARTSCAN as its base (1.12.499 §8). | `papers/1.12.499.md` |
| 15 | 3D ARTSCAN | 1.12.527 | 2015, Frontiers in Psychology 5:1457 | Binocular fusion before shroud formation; predictive remapping by eye-position gain fields; one depth plane per run. | 1.12.351 Table 6 says a 3D ARTSCAN Search "has not yet been developed". | `papers/1.12.527.md` |
| 16 | Attention review | 1.12.351 | 2021, Journal of Integrative Neuroscience 20(1) | A synthesis. Table 6 lists the ARTSCAN family. | Not a model. | `papers/1.12.351.md` |
| 17 | Deep ARTMAP | 1.12.246 | 2025, arXiv:2503.07641 | Stacks ART modules, each fed a transform of the same input, joined by map fields; SMART and ARTMAP are special cases. | None. | `papers/1.12.246.md` |

## 3. Circuit

The stages and populations of each model are listed below, with what drives each and what it projects to. Symbols are the paper's. The papers give layers for ART 2 (its F1 levels), ART 3 (layers 1 to 3 of each field), dART (the fields F0, F1 and F2) and 3D ARTSCAN (layer 3B of V1 for the binocular boundary, p. 10). The ARTSCAN papers use "layer" for their two object layers and for the What-stream populations, and do not place the stages in cortical layers (R1-1 §3).

### 3.1 ART 2

| Population | Symbol | Level | Driven by | Projects to | Equation |
| --- | --- | --- | --- | --- | --- |
| Bottom F1 node | I_i, w_i | F1 bottom | I_i and a·u_i | x_i | 8 |
| Normalized bottom | x_i | F1 bottom | w_i over the L2 norm | f(x_i) into v_i | 9 |
| Middle F1 node | v_i | F1 middle | f(x_i) + b·f(q_i) | u_i | 7 |
| Normalized middle | u_i | F1 middle | v_i over the L2 norm | p_i, w_i, r_i | 6 |
| Top F1 sum | p_i | F1 top | u_i + sum_j g(y_j) z_ji | q_i, T_j | 4 |
| Normalized top | q_i | F1 top | p_i over the L2 norm | f(q_i) into v_i | 5 |
| F2 choice input | T_j | F2 | sum_i p_i z_ij | winner selection | 12, 13 |
| F2 node | y_j | F2 | choice, then gate g(y_j) | the LTM gates | 13, 14 |
| Top-down LTM | z_ji | F2 to F1 | outstar-type learning | p_i | 16, 18 |
| Bottom-up LTM | z_ij | F1 to F2 | instar-type learning | T_j | 17, 19 |
| Orienting pattern | r_i | F1 | (u_i + c·p_i) over the norms | reset test | 20 |
| Nonspecific arousal | none | outside F1 and F2 | r against rho | all F2 nodes | 21; §VI, §VIII |

The gain-control nuclei sum the L2 norms of their source fields, as the Figure 6 caption says (1.89.25 §2). The paper states that F2 is the same as in ART 1 and does not print the F2 node equation (1.89.25 §2).

### 3.2 ART 3

| Population | Symbol | Field and layer | Driven by | Projects to | Equation |
| --- | --- | --- | --- | --- | --- |
| Input to F_b | S^a3_i | F_a layer 3 | input | F_b layer 1 | 30, 31 |
| F_b layer 1 | x^b1_i | F_b layer 1 | S^a3_i and p^b_1 S^b2_i | layer 2 | 30 to 33 |
| F_b layer 2 | x^b2_i | F_b layer 2 | S^b1_i and p^b_2 S^b3_i | reset node r^b | 34, 35 |
| F_b layer 3 | x^b3_i | F_b layer 3 | S^b2_i and p^c_4 sum_j v^cb_ij | transmitter release to F_c | 36, 37 |
| Bottom-up transmitter | z^bc_ij, u^bc_ij, v^bc_ij | F_b to F_c | release from S^b3_i and x^c1_j | F_c layer 1 | 1, 2, 38, 39 |
| Top-down transmitter | z^cb_ji, u^cb_ji, v^cb_ji | F_c to F_b | release from S^c1_j and x^b3_i | F_b layer 3 | 40, 41 |
| Reset node | r^b_i | F_b | y^a2 and y^b2 | reset of layers 1 and 3 and of the bound transmitter | 44 to 46 |

The F_c equations are not printed. The paper says they are "similar" (1.89.22 §3, p. 151).

### 3.3 Fuzzy ART

The paper has no circuit. Its state is a set of weight vectors, one per category, and the input layer. The objects an implementation needs are the input I (with complement a^c), the weights w_j, the choice values T_j, the winner J and a reset flag that sets T_J to -1 for the rest of the presentation (1.12.275 §2, eqs 1, 2, 7).

### 3.4 dART

Three fields: F0 (input, activity I), F1 (matched pattern x) and F2 (coding field, activity y). Each F2 node receives the total signal T_j from a phasic component S_j and a tonic component Theta_j. The threshold tau_ij of each F0 to F2 synapse and the depletion Delta_ij, delta_ij on the time scale of search are the state of the path (1.89.23 §2, eqs 8, 9, 12, 13, 34, 35). The nonspecific arousal sets all y_j to 1 (1.89.23 §2.5, §3).

### 3.5 Fuzzy ARTMAP

Two fuzzy ART modules, ART_a and ART_b, are joined by a map field F^ab. The map field receives the associative weights from the ART_a category layer. A predictive failure at ART_b inhibits map-field activation, and that inhibition raises the ART_a vigilance (1.12.254 Fig. 1 caption, p. III-311). The IJCNN paper draws these arrows in Figure 1 and prints no equations for them (1.12.254 §2, §3). The journal version prints the map field (eqs 34 to 36, p. 704) and the match tracking (eq 39) in `papers/1.89.35.md`.

### 3.6 ARTSCENE

The front end is a feed-forward chain of shunting and rectifying stages: LGN contrast (eqs 2 to 5), V1 simple cells on elongated kernels (eqs 6 to 10), V1 complex cells (eq 11) and orientation competition (eqs 12 to 14). The surface stream carries colour (eqs 16, 19). The gist vector is built from 16 patches (eqs 15 to 17), the texture vector from the three largest annotated regions (eqs 18 to 27), and the ARTMAP module of each texture rank reads the vector. The paper assigns no cortical area to the classifier (1.12.329 §2). The attention window is a bounding box or a polygon expanded by 1.3, which masks the information outside it (1.12.329 §3.5, eqs 20 to 26).

### 3.7 ARTSCAN

The stages are, in order: the retina and log-polar map (eqs 4, 5, 6); LGN on and off cells on Gaussian kernels (eqs 7 to 10); a polarity-insensitive V1 cell (eqs 11, 12); the object boundary B, fed by the complex-cell signal Z and the surface contour C (eqs 13, 14); surface filling-in gated by boundary permeability (eqs 15, 16); the surface contour (eqs 17 to 19); the gain field to head-centred coordinates (eqs 20 to 24); the spatial attention interneuron and attention cell (eqs 25 to 32); the eye-movement map (eqs 33, 34); the category reset (eq 35); the view category stage (eqs 36 to 39); the object category and its integrator (eqs 40 to 42); the name category and the teaching signal (eqs 43, 44); the mismatch reset (eq 45); and the object instar rules (eqs 46 to 48) (`papers/1.12.392.md` §3).

### 3.8 pARTSCAN

Retina and LGN (eqs 1 to 6), log-polar map (eq 7), object boundary B = L+ + L- in V2 (eq 8), complement code of the boundary (eqs 9, 10), view categories (eqs 11 to 13), view integrator U (eqs 17 to 19) with the reset gate R (eq 18), object category O (eqs 20, 21) and outstar (eqs 22 to 24) (`papers/1.12.501.md` §3).

### 3.9 dARTSCAN

The LGN double-opponent ON and OFF cells (eqs 14 to 19), complex cells (eqs 20, 21 for the boundary B and the surface contour C, eq 23), the surface S (eq 26), the transient cell R of the MT-like where stream (eqs 30 to 32), the object shroud A^O in the parietal layer (eqs 33 to 36), the spatial shroud A^S in the prefrontal layer (eqs 39 to 42), and the habituative gates y^S, y^O and y^A (eqs 29, 37, 38) (1.12.499 §2). The paper omits oriented simple cells, ocularity, disparity and motion (1.12.499 §5.4).

### 3.10 3D ARTSCAN

The LGN and the double-opponent stage (eqs 9 to 16), V1 simple cells T (eqs 17 to 20), complex cells Z (eq 21), retinotopic boundaries R (eq 22), invariant monocular boundaries B(+) and B(-) (eqs 24 to 27), the binocular boundary B^b in V1 layer 3B with its obligate interneurons O (eqs 33 to 35), the monocular surfaces S^l and S^r (eqs 36, 37), the binocular surface S^b in V4 (eqs 39 to 41), the surface contour C (eqs 45 to 47), the gain fields G^R, G^S, G^C and G^A (eqs 28, 42, 48, 56), the spatial shroud A with its reset C_RESET and y^C (eqs 51 to 63), the salient feature F in V3A (eqs 64, 65) and the target signal P (eq 66) (1.12.527 §2, §3).

## 4. Equations of record

### 4.1 Recommended build

The round-1 reader proposed a smallest first build (R1-2 §9): the pARTSCAN object path, with a fixed boundary input, fuzzy ART view categories using the S07 match, a leaky view integrator with the shroud-gated reset R, and an outstar from the integrator to one object category. This document takes that path as the target for the level-3 specification [inferred]. The reader's reason is that pARTSCAN prints most of the view-to-object parameter set, and that its reversal of two objects under the Li and DiCarlo swap is a checkable target (R1-1 §2). The parameter set is not complete: R*, the outstar rate a, the eq 17 alpha and the time step are unprinted, and alpha = 0.0046 has no units, so the 600-swap reversal cannot be reproduced as printed (§5.3). In the pARTSCAN protocol R is a binary on/off gate set per exposure (`papers/1.12.501.md` §10; Section 2.1, p. 1055); the shroud dynamics of §4.3 are not exercised by the object path. dARTSCAN and 3D ARTSCAN are extensions and are listed for completeness.

The equations for the recommended path are taken from the extracts `papers/1.12.501.md` (pARTSCAN, §3) and `papers/1.12.392.md` (ARTSCAN, §3). They replace the round-1 report as the source. The extracts settle the printed forms of pARTSCAN eqs 3, 22 and 23 and of the ARTSCAN invariant law, eq 46, which §4.2 and §4.3 record.

### 4.2 pARTSCAN object path

| Stage | Printed equation | What it computes | Kit term type | Locator |
| --- | --- | --- | --- | --- |
| Shunting contrast | X_ij = 4(C_ij - S_ij) / (1e-5 + C_ij + S_ij) | Centre-surround contrast; the numerator 4(C_ij - S_ij) is printed (§9.1) | shunting (S15) | pARTSCAN eq 3 |
| ON and OFF outputs | X+ = [X_ij - 0.05]+, X- = [-X_ij - 0.05]+ | Half-rectified outputs | rectified (S15) | pARTSCAN eqs 1, 2 |
| Log-polar map | M = 7 log(Z + 0.3) | Retina to cortex map | other (feature) | pARTSCAN eq 7 |
| Object boundary | B = L+ + L- | Boundary signal into the view stage | sum | pARTSCAN eq 8 |
| Complement code | E = (g(B), 1 - g(B)), g(x) = x² / (0.25 + x²) | Normalized boundary code | Hill-type gate, other | pARTSCAN eqs 9, 10 |
| View choice (S07) | V_j = ‖E ∧ W_j‖ / (1e-5 + ‖W_j‖) | Fuzzy ART choice | other; S07 owns | pARTSCAN eq 11 |
| Winner (S07) | J = argmax_j V_j | Winner-take-all | other; S07 owns | pARTSCAN eq 12 |
| Match (S07) | ‖E ∧ W_J‖ / ‖E‖ ≥ rho, rho = 0.99 | Resonance test | other; S07 owns | pARTSCAN eq 13 and text after it |
| View integrator | dU_i/dt = -alpha U_i + [V_i]+ - U_i R; R = 0 while the shroud is on, R* while it is off | Leaky integrator with shroud-gated reset. alpha is "approximately 0" in the text and is the same symbol as the outstar rate of eq 24; R* is "large enough" and has no number | leaky integrator, gated (S06) | pARTSCAN eqs 17, 18 |
| Discrete integrator | U_new = U_old + tau [V]+, tau = 1 at the fovea and 0.5 extra-foveally | Discrete form used in the simulations | other | pARTSCAN eq 19 and text after it |
| Object category | O^_j = sum_i lambda_i W^UO_ij [U_i]+; O_j = O^_j / sum_k O^_k | Sum over integrator outputs, normalized over objects | weighted sum, normalization | pARTSCAN eqs 20, 21 |
| Outstar | dW_ij/dt = a [U_i]+ (f(O_j) - W_ij) | Outstar from the integrator to the object category. The gated side is U_i, linear in U; the target is f(O_j); the rate a multiplies both terms and is not printed | outstar (S15 form), gated by U | pARTSCAN eq 22 |
| Outstar target | f(O) = 0 at or below 0.1; f(O) = O between 0.1 and 0.9; f(O) = 1 at or above 0.9 | Clipped linear ramp on the normalized object activity; it shapes the target, not a gate | other (ramp), computed target slab | pARTSCAN eq 23 |
| Discrete outstar rate | W_new = W_old + alpha [U]+ (f(O_j) - W_old), alpha = 0.0046 | The fitted rate; the time unit of the discrete step is not stated | constant | pARTSCAN eq 24 and text after it |
| View learning (S06) | W = beta (E ∧ W) + (1 - beta) W, beta = 1; first learning W = E | Fast learning of the view category | fuzzy AND, instar form | pARTSCAN eqs 14, 15 |

The pARTSCAN outstar of eq 22 is not hosted by the kit's `OutstarLaw` (dM/dt = a2 g(C)(Y - M), cited as G08 eq 8). That class puts a Hill gate on the chunk index and the target on the item index, and rejects n < 1; `InstarLaw.java` line 79 has the same guard. Hosting eq 22 needs U as the gated side, f(O) as a computed target slab, and a linear gate, which the kit lacks [inferred].

### 4.3 ARTSCAN shroud and reset

These equations are the ARTSCAN stage that the paper sets out. They are taken from `papers/1.12.392.md` §3. In the pARTSCAN protocol R is only a per-exposure on/off value (`papers/1.12.501.md` §10), so these dynamics are not exercised by the object path.

| Stage | Printed equation | Locator |
| --- | --- | --- |
| Object boundary | B = (Z (1 + 10 sum C F+) - sum C) / (0.001 + Z (1 + 10 sum C F+) + sum C); Z = [z - 0.2]+ with no multiplier (eq 12); F+ = exp(-((p-i)^2 + (q-j)^2) / (2 * 3^2)) | eqs 12 to 14 |
| Surface filling-in | dS/dt = -40 S + sum P (S_pq - S_ij) + [X+]+ + 7 sum h(I) W^IS; P = 10^4 / (1 + 40 (B_pq + B_ij)) | eqs 15, 16 |
| Surface contour | on-centre off-surround kernels K+ and K- | eqs 17 to 19 |
| Gain field | I, with weights W^SI (width 1.7), W^PI (width 1.7), W^AI (width 2.5) | eqs 20 to 23 |
| Attention interneuron | A^I, threshold-linear h, sigmoid f(a) = 4 / (1 + exp(8 - 50a)) | eqs 25 to 28 |
| Attention cell | A with habituative transmitter y^A, K_A = 7e-9 | eqs 29 to 32 |
| Eye-movement map | E with transmitter y^E, K_E = 1e-8 | eqs 33, 34 |
| Category reset (WHERE) | R_WHERE = 1000 [50 - sum f(A)]+ | eq 35 |
| View category match, vigilance and learning | V_i = ‖B ∧ W_i‖ / (0.001 + ‖W_i‖) (eq 36, S07); winner max (eq 37, S07); vigilance baseline 0.85 with a mismatch increment (eq 38, S07); W_J = beta (B ∧ W_J) + (1 - beta) W_J, beta = 1 (eq 39, S06) | eqs 36 to 39 |
| Object category | O_i (eq 40); integrator Q_i with habituative gate y^O (eqs 41, 42) | eqs 40 to 42 |
| Name and teaching signal | N_i (eq 43); T_i (eq 44) | eqs 43, 44 |
| Mismatch reset (WHAT) | R_WHAT (eq 45) | eq 45 |
| View-to-object invariant law | dW^VO_ij/dt = 50 [V_i]+ [O_j]+ ([V_i]+ - W^VO_ij): a double-gated instar, gated presynaptically by [V_i]+ and postsynaptically by [O_j]+; no outstar | eq 46 |
| Name-layer rules | dW^ON_ij/dt = 50 [Q_i]+ [N_i - 0.5]+ ([Q_i]+ - W^ON_ij) (eq 47, indices as printed); dW^NO_ji/dt = 24 [N_j - 0.5]+ [O_i]+ ([N_j - 0.5]+ - W^NO_ji) (eq 48) | eqs 47, 48 |

Eqs 40 to 48 are transcribed from the rendered pages of `papers/1.12.392.md` §3. The index conventions of eqs 43 and 47 disagree (`papers/1.12.392.md` §9, item 4), and a build must pick one.

### 4.4 dARTSCAN and 3D ARTSCAN shroud

These are the printed equations of the extracts. dARTSCAN (1.12.499 §3):

| Stage | Printed equation | Locator |
| --- | --- | --- |
| Boundary | .11 dB/dt = -1.5 B + (1 - B) Z (1 + 25 F+) | eq 21 |
| Surface | dS/dt = -.8 S + X+ (1 + L) + sum over four neighbours (S_mn - S_ij) P_ijmn | eq 26 |
| Surface gain | L = chi(.08, .08, 8, 4, f_S(A^O y^S)), f_S(a) = a^6 / (.366^6 + a^6) | eq 27 |
| Transient cell (MT) | .2 dR/dt = -10 R + .7 C(t, t0) Q(t, t1) | eq 30 |
| Sensitivity window | Q(t, t1) = 1 for t in [t1, t1 + n], n = 30 | eq 32 |
| Object shroud | alpha dA^O/dt = -.05 A^O + (1 - A^O) V [1 + 2R + O] - (A^O + .2) T, alpha in [3, 7], usually 5 | eq 33 |
| Bottom-up surface input to the object shroud | V = chi(1.5, 3, .5, 1, f_V(S)), f_V(a) = 4 a^6 / (1.55^6 + a^6) | eq 34 |
| Recurrent excitation | O = chi(.8, .5, 1, .5, f_O(y^O [1.3 A^O]+) + f_O(y^A [.8 A^S]+)) | eq 35 |
| Recurrent inhibition | T = chi(T, T_C, 450, 400, f_O(y^O [4 A^O]+)) | eq 36 |
| Habituative gates | dy^S/dt = 9e-8 (2 - y^S - 3e6 y^S [A^O]+); dy^O/dt = 9e-7 (2 - y^O - 3e6 y^O [A^O]+); dy^A/dt = 2e-6 (2 - y^A - 3e6 y^A [A^S]+) | eqs 29, 37, 38 |
| Spatial shroud | .3 dA^S/dt = -.05 A^S + (1 - A^S) [5R + G + U] - (A^S + .1) W | eq 39 |
| Object-to-spatial input | G = chi(1, .5, 3, 1, [1.5 A^O]+) | eq 40 |
| Spatial on-centre | U = chi(1.6, .5, 3, .75, f_U([1.5 A^S]+)) | eq 41 |
| Spatial off-surround | W = chi(W, W_C, 200, 150, G + f_U([1.5 A^S]+)) | eq 42 |

3D ARTSCAN (1.12.527 §3) prints the attention and reset stages, with the habituative gates and the target signal:

| Stage | Printed equation | Locator |
| --- | --- | --- |
| Spatial shroud | (1/10) dA_ij/dt = -0.2 A_ij + (2 - A_ij)(A^I_ij + sum_mn g(A_mn) Omega+_mnij) y^A_ij - A_ij (sum_mn (A^I_mn + g(A_mn) Omega_mnij) + C_RESET y^C) | eq 51 |
| Shroud signal function | g(a) = 7 / (1 + exp(-25 a + 11)) | eq 52 |
| Attentional interneuron | dA^I_ij/dt = -0.9 A^I_ij + 1.2 sum_kl h(G^A_klij) M^IA_klij + g(A_ij) | eq 55 |
| Habituative attentional transmitter | dy^A_ij/dt = eta_A (1.5 - y^A_ij) - 10^3 A^I_ij y^A_ij, eta_A = 10^-5 | eq 61 |
| Parietal reset | C_RESET = 10 [1 - epsilon - sum_ij g(A_ij) / (100 + sum_ij g(A_ij))]+, epsilon = 0.07 | eq 62 |
| Reset transmitter | dy^C/dt = 10 (0.75 (1.5 - y^C) - 4 C_RESET y^C) | eq 63 |
| Target signal (corollary discharge) | P_ij = 1 if F_ij is the maximum of F, else 0 | eq 66 |

The binocular boundary (eq 33), obligate interneurons (eqs 34, 35), monocular surfaces (eqs 36, 37) and binocular surface (eqs 39 to 41) are S04 and S03 equations that carry the shroud's input. They are printed at 1.12.527 §3 and are not restated here.

### 4.5 Lineage of the choice and match laws (S07 owns these)

The choice and match laws are S07's. S07 does not state the ARTSCAN or pARTSCAN laws, so the rows for those two models are printed forms from their papers and not S07 references. The table gives the printed form in each paper, so that the learning laws of §4.6 can be read against the form they are gated by. The norms are L1 sizes as printed; ‖·‖ marks them.

| Model | Choice | Match and reset | Source |
| --- | --- | --- | --- |
| ART 2 | T_j = sum_i p_i z_ij (eq 12); winner T_J = max (eq 13) | r_i = (u_i + c p_i) / (e + ‖u‖ + ‖c p‖) (eq 20); reset when rho / (e + ‖r‖) > 1 (eq 21); with e = 0, reset when ‖r‖ < rho | 1.89.25 eqs 12, 13, 20, 21 |
| ART 3 | Transmitter-gated F_c activity x_j = sum_i v_ij (eq 6, reset-zero case); signal g^c with p^c_7 = 1/sqrt(n_c) (Table 4) | r^b_i = (y^a2_i + y^b2_i) / (p^b_3 + ‖y^a2‖ + ‖y^b2‖) (eq 44); reset if ‖r^b‖ < rho^b (eq 45); 0 < rho^b < 1 (eq 46) | 1.89.22 eqs 6, 44 to 46; Table 4 |
| Fuzzy ART | T_j = ‖I ∧ w_j‖ / (alpha + ‖w_j‖) (eq 2); winner max, ties to the smallest index (eq 5) | ‖I ∧ w_J‖ / ‖I‖ ≥ rho (eq 6); on reset T_J = -1 for the presentation (eq 7) | 1.12.275 eqs 2, 5, 6, 7 |
| Fuzzy ARTMAP | Fuzzy ART choice in each module (p. III-311) | Fuzzy ART match in each module; match tracking raises rho_a to just above ‖x^a‖ / ‖A‖ (Fig. 1 caption); the Minimax rule raises it by the least amount (p. III-310, in words) | 1.12.254 §3; match tracking and Minimax of the journal version, 1.89.35 eq 39 |
| dART | Weber: T_j = S_j / (alpha + M y_j - Theta_j) (eq 17); CBD: T_j = S_j + (1 - alpha) Theta_j (eq 15); CAM: y_j = f(T_j) / sum f(T_lambda) with f = xi^p (eqs 26, 27) | x_i = I_i ∧ sigma_i(y) (eq 29); resonance ‖x‖ ≥ rho ‖I‖ (eqs 30 to 33); MTM depletion on the time scale of search (eqs 34, 35) | 1.89.23 eqs 15, 17, 26, 27, 29 to 35 |
| Default ARTMAP 2 (ARTSCENE) | T_j = ‖F ∧ w_j‖ + (1 - alpha)(M - ‖w_j‖), alpha = 0.01 (A7) | ‖F ∧ w_J‖ / M ≥ rho, winner-take-all (A8); match tracking rho = ‖F ∧ w_J‖ / M + epsilon, epsilon = -0.001 (A10); rho-bar = 0.8 (A5) | 1.12.329 A5, A7, A8, A10 |
| ARTSCAN view stage | V_i = ‖B ∧ W_i‖ / (0.001 + ‖W_i‖) (eq 36); winner max (eq 37) | vigilance rho = (1 - Psi) 0.85 + Psi (match + 0.0001) (eq 38); Psi(x) = 1 for x ≥ 0 as printed, which leaves the 0.85 baseline unused at R_WHAT = 0 (`papers/1.12.392.md` §9, item 2) | `papers/1.12.392.md` §3 |
| pARTSCAN view stage | V_j = ‖E ∧ W_j‖ / (1e-5 + ‖W_j‖) (eq 11); winner max (eq 12) | ‖E ∧ W_J‖ / ‖E‖ ≥ rho, rho = 0.99 (eq 13) | `papers/1.12.501.md` §3 |
| ART 1 | T_j = D2 sum_i h(x_i) z_ij (eq 13; binary h, eq 74 after the 2/3 rule); winner by max over the set J of nodes not yet reset (eqs 16, 24) | ‖X‖ / ‖I‖ < rho = P/Q resets F2 (eq 23); X = I ∧ V^(J) (eq 47, the 2/3 rule), with rho ≤ 1 (eq 6) | `papers/1.89.21.md` §3 |

### 4.6 Lineage of the learning law (S06 owns these)

Each row gives the weight update of a model's category or name layer. The generic forms (instar, outstar, habituative gate) are S15's. The gate in each row is the signal that the paper names.

| Model | Learning law | Fast-learning limit | Source |
| --- | --- | --- | --- |
| ART 1, bottom-up | dz_ij/dt = K f(x_j) [(1 - z_ij) L h(x_i) - z_ij sum over k != i of h(x_k)] (eq 22, the form of eq 18 rewritten with eq 21); asymptote z = L / (L - 1 + ‖I‖) (eqs 25, 38 to 40) | z_iJ = L / (L - 1 + ‖X‖) on i in X (eq 52); needs L > 1 | `papers/1.89.21.md` §3 |
| ART 1, top-down | dz_ji/dt = f(x_j) [-z_ji + h(x_i)] (eq 42); K2 = E_ji = 1 (eq 20) | z_Ji = 1 for i in X (eq 53) | `papers/1.89.21.md` §3 |
| ART 2, top-down | dz_ji/dt = g(y_j) [p_i - z_ji] (eq 16); winner with g = d: dz_Ji/dt = d [p_i - z_Ji] (eq 18) | Fixed point z = u / (1 - d) (eq 18 text) | 1.89.25 eqs 16, 18 |
| ART 2, bottom-up | dz_ij/dt = g(y_j) [p_i - z_ij] (eq 17); winner with g = d (eq 19) | Same fixed point form | 1.89.25 eqs 17, 19 |
| ART 3, transmitter | du/dt = (z - u) - u·release (eq 1); dv/dt = -v + u·release - v·inactivation (eq 2); release = S_i f(x_j) (eq 9); bc path dv/dt = -v + u p^b_5 (x^c1 + p^b_6) S^b3 (eq 39) | Not a weight update: u relaxes to the ceiling z; the law for z is stated only as u + v → z (eqs 42, 43) | 1.89.22 eqs 1, 2, 9, 39, 42, 43 |
| Fuzzy ART | w_j(new) = beta (I ∧ w_j) + (1 - beta) w_j (eq 8) | beta = 1: w_j = I ∧ w_j (eqs 23, 37) | 1.12.275 eqs 8, 23, 37 |
| Fuzzy ARTMAP | Fuzzy ART law in each module (1.12.254 §3); the map-field law w^ab (1.89.35 eqs 34 to 36) | Not stated in the extract | 1.12.254 §3; `papers/1.89.35.md` eqs 34 to 36 |
| dART, outstar | d tau_ji/dt = [y_j - tau_ji]+ (sigma_i(y) - x_i) (eq 36); solution eq 39; fast form eq 40 | beta = 1 in eq 40 | 1.89.23 eqs 36, 39, 40 |
| dART, instar | d tau_ij/dt = [[y_j - tau_ij]+ - I_i]+ (eq 48); solution eq 53; fast form tau_new = tau_old + beta [y_j - I_i - tau_old]+ (eq 55) | beta = 1 | 1.89.23 eqs 48, 53, 55 |
| dART with winner-take-all | reduces to fuzzy ART: for the chosen J, dw_Ji/dt = -[w_Ji - I_i]+ (eq 43); with w = 1 - tau the printed eq 45 is dw_Ji/dt = -w_Ji [w_Ji - I_i]+, with the extra factor w | Fuzzy ART form | 1.89.23 eqs 43, 45 |
| Default ARTMAP 2 | w_J(new) = beta (F ∧ w_J) + (1 - beta) w_J, beta = 1 (A12); commit a new node to the input and its label (A3, A4, A11) | beta = 1: overwrite by the fuzzy AND | 1.12.329 A3, A4, A11, A12 |
| ARTSCAN view | W_J = beta (B ∧ W_J) + (1 - beta) W_J, beta = 1 (eq 39) | beta = 1 | `papers/1.12.392.md` §3 |
| ARTSCAN view-to-object (invariant law) | dW^VO_ij/dt = 50 [V_i]+ [O_j]+ ([V_i]+ - W^VO_ij) (eq 46): a double-gated instar with no outstar | not stated | `papers/1.12.392.md` §3 |
| ARTSCAN name layer | W^ON (rate 50, eq 47) and W^NO (rate 24, eq 48), both double-gated instars | not stated | `papers/1.12.392.md` §3 |
| pARTSCAN view | W = beta (E ∧ W) + (1 - beta) W (eq 14); first learning W = E (eq 15) | beta = 1 | `papers/1.12.501.md` §3 |
| pARTSCAN outstar | dW_ij/dt = a [U_i]+ (f(O_j) - W_ij) (eq 22), target f(O_j) of eq 22, the clipped ramp of eq 23; presynaptic gate [U_i]+; discrete alpha = 0.0046 (eq 24) | a and the time step are not printed; the Ambiguous View Learning Theorem gives sum_j W_ij = 1 for N = 2 (Appendix) | `papers/1.12.501.md` §3 |
| 3D ARTSCAN | None for categories. The gain-field weights are "presumably learned" and are replaced by their end product (1.12.527 §4, p. 10) | Not printed | 1.12.527 §4 |
| dARTSCAN | None for categories. Habituative gates only (eqs 29, 37, 38) | Not applicable | 1.12.499 §3 |

Recommendation [inferred]. For the view and object path in the recommended build, the pARTSCAN outstar (eq 22) is the learning law. The ART 2 outstar (eq 16) is the same form with a binary gate. For the view-to-object weights the object-side alternative is the ARTSCAN invariant law (eq 46), a double-gated instar with no outstar, so the two forms are not interchangeable. The learning law the paper prints for view categories is the fuzzy AND convex update with beta = 1 (pARTSCAN eq 14), which S07 states as the match-coupled form. Which of these forms the build uses for the view layer is a decision for S07 and S06 together.

## 5. Parameters

### 5.1 Printed constants, recommended path

| Symbol | Printed value | Where printed | Chosen, fitted or derived |
| --- | --- | --- | --- |
| ON and OFF output threshold | 0.05 | pARTSCAN eqs 1, 2 | chosen |
| sigma_c, sigma_s | 0.3, 2 | pARTSCAN eq 6 | chosen |
| Log-polar scale and offset | 7, 0.3 (pARTSCAN prints 7 log(Z + 0.3) and names neither) | pARTSCAN eq 7; ARTSCAN App. A1 eq 4 | chosen |
| g constant in the complement code | 0.25 | pARTSCAN eq 10 | chosen |
| Choice and match denominators | 1e-5 | pARTSCAN eqs 3, 11 | chosen |
| rho (view vigilance) | 0.99 | pARTSCAN text after eq 13 | chosen for the simulations |
| Integrator tau | 1 at the fovea; 0.5 extra-foveal | pARTSCAN eq 19 and text | chosen |
| Object weight lambda | 10 at the fovea; 1 elsewhere | pARTSCAN text after eq 20 | chosen |
| Ramp thresholds of f | 0.1 and 0.9: f = 0 at or below 0.1, identity to 0.9, 1 at or above 0.9 | pARTSCAN eq 23 | chosen |
| Outstar discrete alpha | 0.0046 | pARTSCAN eq 24 and text (best fit) | fitted to the swap reversal |
| beta (view learning) | 1 | pARTSCAN eq 14 | chosen |
| Training | 10,000 normal exposures at three positions; 1,000 swaps split 500 and 500 | pARTSCAN §3, p. 1056 | chosen |
| Extra-foveal positions | 3 degrees above the centre of gaze (swap position); the non-swap object is below | pARTSCAN intro, p. 1051 | chosen |
| ARTSCAN retina b, a | 7, 0.3 | ARTSCAN App. A1 eq 4 | chosen |
| ARTSCAN D+ width | 0.2 | ARTSCAN eq 8 | chosen |
| ARTSCAN D- width and coefficient | 1.5; 14.13 (confirmed at the render) | ARTSCAN eq 9 | chosen |
| ARTSCAN Z rectification | Z = [z - 0.2]+ (no multiplier printed) | ARTSCAN eq 12 | chosen |
| ARTSCAN gain-field widths | 1.7, 1.7, 2.5 | ARTSCAN eqs 21 to 23 | chosen |
| ARTSCAN sigmoid | 4 / (1 + exp(8 - 50a)) | ARTSCAN eq 28 | chosen |
| ARTSCAN transmitter constants | K_A = 7e-9; K_E = 1e-8 | ARTSCAN eqs 32, 34 | chosen |
| ARTSCAN reset gain | R_WHERE = 1000 [50 - sum f]+ | ARTSCAN eq 35 | chosen |
| ARTSCAN choice constant | 0.001 | ARTSCAN eq 36 | chosen |
| ARTSCAN vigilance baseline | 0.85, with a mismatch increment of 0.0001 | ARTSCAN eq 38 | chosen; the Psi(0) reading is in `papers/1.12.392.md` §9, item 2 |
| ARTSCAN instar rates | 50 (eq 46, invariant law), 50 (eq 47), 24 (eq 48) | ARTSCAN eqs 46 to 48 | chosen |
| ARTSCAN object integrator | gate y^O | ARTSCAN eqs 41, 42 | chosen |

### 5.2 Printed constants, other models in the lineage

| Model | Printed constants | Where printed |
| --- | --- | --- |
| ART 1 | L > 1 (Table 1; no value printed); K1 = K L; K2 = E_ji = 1 (eqs 20, 21); rho ≤ 1 (eq 6); z_ij(0) < L / (L - 1 + M) (eq 54); z_ji(0) = 1 (eq 71); the simulations use an F2 of 15 nodes | 1.89.21 Table 1 (p. 89), eqs 6, 20, 21, 54, 71; §5 |
| ART 2 | c = 0.1; d = 0.9; a = b = 10; theta = 0.2 (Fig. 8a), with theta = 1/sqrt(M) in the text; M = 25; rho = 0.95 (Fig. 8a); z_ij(0) = 1 (Fig. 8a, read at 110 dpi); e = 0 in the simulations | 1.89.25 eqs 5, 6, 9, 20, 21 text; Fig. 8 caption; §4 |
| ART 3 | p^a_1 = p^b_1 = p^c_1 = 10; p^a_2 = p^b_2 = p^c_2 = 10; p^a_3 = p^b_3 = p^c_3 = 0.0001; p^c_4 = 0.9; p^b_5 = p^c_5 = 0.1; p^b_6 = p^c_6 = 1.0; p^a_8 = 0.3; p^c_8 = 0.2 (choice), 0.4 (distributed); p^c_7 = 1/sqrt(n_c) (choice), 0 (distributed); n_a = n_b = 15; n_c = 20; rho = .98, .94, .9 then .98 (eqs 19 to 22); delta t = .005 (eq 23); z^cb / z^bc = 10 (eq 24) | 1.89.22 Table 4 (p. 151), Table 2 (p. 150), eqs 19 to 24 |
| Fuzzy ART | alpha > 0; beta = 1 for fast learning; rho = 0.4 in the simulations; M = 2 in the simulations; initial weights 1 (eq 1) or 1 for 2M components (eq 14) | 1.12.275 §3 to §5, Figs. 8 and 10 captions |
| dART | alpha in (0, 1), examples 0.01, 0.2, 0.5, 0.8, 0.99 (CBD, Table 1); p in {1, 2, 5} (Table 1); beta in [0, 1] with beta = 1 for fast learning (eq 40); initial thresholds for N = 2: (0.9, 0.3, 0.4, 0.9) and (0.9, 0.9, 0.9, 0.2) (§7.1); input a = (0.7, 0.8) | 1.89.23 §4, §7 |
| Default ARTMAP 2 (ARTSCENE) | rho-bar = 0.8 (chosen by a sweep over 0 to 0.9); alpha = 0.01; epsilon = -0.001; beta = 1; p = 1; 3 training repetitions; three-quarter and one-quarter splits over 100 random draws | 1.12.329 §4, A5 to A21; §4 table |
| ARTSCENE kernels | Surround scales 1, 4, 8, 12 (the text prints the fourth scale as sigma_s2, which should read sigma_s4); ON and OFF orientation kernel sigma^+ = 0.5, sigma^- = 1; long-to-short ratio 3 at each scale; 16 patches; shroud expansion 1.3; normalization 256 and 256² | 1.12.329 eqs 3, 7, 13, 14, 17, 26, 27 |
| dARTSCAN | The values of §4.4 and the list in 1.12.499 §4. W = .005 and W_C = .002 at base; W = .004 and W_C = .00016 for the video-game-player simulation; T = .05 and .04; T_C = .04 and .032 | 1.12.499 §4, eqs 36, 42 text |
| 3D ARTSCAN | gamma_1 = 0.1; kappa = 0.4; alpha = 7.2; s = +3 degrees in all runs; the shroud constants of §4.4; sigma of E^RI, E^PI = 2, of E^BI = 3.5 | 1.12.527 §4, eqs 29 to 33, 51 to 66 |

The obligate constants gamma_1, kappa and alpha of 3D ARTSCAN are the values that the S04 document lists for the Cao and Grossberg (2005) network, as 1.12.527 §7 records. The paper prints them on p. 28 (1.12.527 §4). The text gives no source for the values and cites Grossberg and Howe (2003) for the obligate theorem.

### 5.3 Unprinted quantities

For the recommended path:

- The decay alpha of the view integrator in eq 17 ("approximately 0" in the text), which shares its symbol with the outstar rate of eq 24, and the value of R* in eq 18 ("large enough").
- The outstar rate a of eq 22, and the unit in which alpha = 0.0046 is stated.
- The integration method and the time step of the pARTSCAN and ARTSCAN equations (`papers/1.12.501.md` §5, `papers/1.12.392.md` §5).
- The ARTSCAN initial conditions and the reaction-time threshold (`papers/1.12.392.md` §4, §6).

For the other models:

- ART 1: the values of A, B, C, D, epsilon, K and L for any simulation; the integration step; the bitmap size of the Fig. 9 letters; the F1 node count beyond the 15 F2 nodes (`papers/1.89.21.md` §4, §9).
- ART 2: A and D (eqs 1, 3); N; M for Figs. 1, 3, 4 and 11; a numerical epsilon; the F2 node equation; the arousal dynamics; the time step; the initial STM values; the Fig. 8 input patterns (1.89.25 §4, §9).
- ART 3: epsilon; A and B; the reset magnitude; the slope of f above its threshold; K(t) in eqs 12, 13; the F_c layer equations; the full weight matrix; the Section 25 variant parameters (1.89.22 §4).
- Fuzzy ART: N; gamma (eq 9); beta for slow recode; the sample size and seed of the random inputs; the category count in Fig. 10; the threshold of eq 51 (1.12.275 §9).
- Fuzzy ARTMAP: the choice, learning and initial vigilance constants of the modules, and the vigilance values and input-order seeds (1.12.254 §4). The map-field law and match tracking are printed in `papers/1.89.35.md`, eqs 34 to 39.
- dART: rho for the worked examples; beta for each example beyond "fast learning"; phi(t) and its time constant; the eta_ij draws; the dARTMAP map-field parameters (1.89.23 §4).
- Default ARTMAP 2 and ARTSCENE: the integration method, step and run length for eqs 2, 6 and 12; the kernel truncation radii; the random seed behind the 100 splits; the rule for an image with fewer than three annotated regions (1.12.329 §4).
- dARTSCAN: delta (eq 20 of 3D ARTSCAN), the time step, the initial conditions and the RT threshold (1.12.499 §4); the sigma and W_LR of each layer (eqs 5 to 13).
- 3D ARTSCAN: delta in eq 20, the attention-map unit for sigma = 100 in eq 54, the learned gain-field weights, the cue-target interval in the reaction-time runs (1.12.527 §4).

## 6. Interfaces

| Source | Target | Signal | Sign | Type | Time scale | Locator |
| --- | --- | --- | --- | --- | --- | --- |
| S02 (boundary) | S06 (view stage) | boundary B = L+ + L- (pARTSCAN); B with surface feedback (ARTSCAN) | excitatory | driving | not printed | pARTSCAN eq 8; ARTSCAN eq 13 |
| S03 (surface) | S06 (attention) | filled-in surface S (ARTSCAN); S into the object shroud through V (dARTSCAN) | excitatory | driving | not printed (ARTSCAN); fast (dARTSCAN) | ARTSCAN eqs 15, 16, 20, 21; dARTSCAN eq 34 |
| S06 (surface contour C) | S02 (boundary) | contour feedback through F or F+ | excitatory and inhibitory | modulatory | not printed | ARTSCAN eqs 13, 14; dARTSCAN eqs 21 to 23 |
| S06 (object shroud A^O) | S03 (surface) | contrast gain L and habituated feedback y^S | excitatory | modulatory | slow, through the habituative gate | dARTSCAN eqs 27, 29 |
| S04 (depth) | S06 (shroud) | binocular boundary B^b and binocular surface S^b (3D ARTSCAN) | excitatory | driving | not printed | 1.12.527 eqs 33, 41 |
| S05 (motion, MT-like transient) | S06 (spatial shroud) | transient cell R, contrast-increment window Q | excitatory | driving | 30 steps (window) | dARTSCAN eqs 30 to 32, A.6 |
| S06 (spatial shroud A^S) | S06 (object shroud A^O) | priming through O and y^A | excitatory | modulatory, priming | time constant of eq 38 | dARTSCAN eqs 35, 38 |
| S07 (match and reset) | S06 (category stage) | resonance gate; mismatch reset | inhibitory on the category; gating of learning | reset and gating | within a presentation | ARTSCAN eqs 37, 38, 45; pARTSCAN eqs 13, 18 (printed forms; S07 does not state the ARTSCAN laws) |
| S10 (basal ganglia) | S06 (shroud) | gain on inhibition T, T_C, W, W_C | inhibitory gain | modulatory | momentary to learned | dARTSCAN §4, eqs 36, 42 |
| S13 (eye position, corollary discharge) | S06 (gain fields) | eye position P_ij (ARTSCAN, binary); target P (3D ARTSCAN, eq 66) | excitatory | gain modulation, predictive | "before the eyes move" | ARTSCAN eqs 20 to 24; 1.12.527 eqs 28, 42, 48, 56, 66 |
| S06 (eye map E and surface-contour hotspots) | S13 (saccade target) | saccade targets from the surface contour | excitatory | driving | 0.3 s per hotspot in the simulations | ARTSCAN eqs 33, 34; sec. C7, p. 54 |
| S06 (surface contour, V3A feature F) | S13 (target choice) | salient feature F and target P | excitatory | driving | per saccade | 1.12.527 eqs 64 to 66 |
| S06 (object shroud) | S08 (working memory) | none defined in the paper; dARTSCAN cites an analogous storage mechanism without a signal | none | none | none | 1.12.499 §7 |
| S15 (habituative gate form) | S06 (gates y^S, y^O, y^A in dARTSCAN; y^A, y^C, y^F in 3D ARTSCAN) | the gate form; the gated quantity is S06's | gating | habituative | per the time constants printed | dARTSCAN eqs 29, 37, 38; 1.12.527 eqs 61, 63, 65 |
| Within S06 | name categories | teaching signal T_i and name categories N_i | excitatory | learning signal | per trial | ARTSCAN eqs 43, 44 |
| Within S06 | scene label | category to label weights W_jk | excitatory | readout | per image | ARTSCENE eqs A9, A21, 28, 29 |

The dARTSCAN and ARTSCAN papers give the eye-movement link to the saccade generator as a proposal: dARTSCAN says surface-contour signals are plausible saccade targets, with no generator built and remapping "not implemented" (1.12.499 §7.6, p. 102). The 3D ARTSCAN paper says it does not model the saccade machinery (1.12.527 §10, citing its p. 2).

## 7. Results the subsystem must reproduce

Each entry gives the printed value, its locator and the fit statistic the paper gives, if any. Results that the paper states qualitatively are marked so.

| Result | Printed value | Locator | Fit statistic |
| --- | --- | --- | --- |
| Li and DiCarlo swap reversal (pARTSCAN) | reversal at about 600 swaps | pARTSCAN Fig. 1B caption; Section 3, p. 1056 | none; a count |
| Reversal sensitivity to alpha | alpha = 0.006 gives about 450 swaps; alpha = 0.004 gives about 700 swaps; best fit alpha = 0.0046 | pARTSCAN Fig. 7 caption; eq 24 text, p. 1058 | none |
| Swap geometry | swap object at 3 degrees above the centre of gaze; the non-swap object is below | pARTSCAN intro, p. 1051 | none |
| Fixation durations | about 200 ms foveal and 100 ms extra-foveal, from Li and DiCarlo's supplement | pARTSCAN text after eq 19 | cited |
| ARTSCAN letter recognition | 98.1 percent accuracy and "a compression of 430" (abstract); about 98 percent under 100 percent supervision (text) | ARTSCAN abstract; §8.2, p. 35 (`papers/1.12.392.md` §6) | none; 430 is not derived from the printed counts (`papers/1.12.392.md` §9, item 9) |
| ARTSCAN views and neurons | 6,600 views compress to about 1,022 view neurons and 12 object neurons | ARTSCAN §8.2, p. 34 (`papers/1.12.392.md` §6) | none |
| ARTSCAN chance | 10 percent | ARTSCAN §8.2, p. 35 (`papers/1.12.392.md` §6) | none |
| ARTSCAN reaction-time offsets | inter-object 369 ± 10 ms; object-to-location 376 ± 9 ms; P > .87 | ARTSCAN §8.1, p. 31, and Fig. 14 caption, p. 32 (`papers/1.12.392.md` §6) | the stated p |
| dARTSCAN reaction-time conditions | 9 of 9 reproduced, against 4 of 9 for ARTSCAN | dARTSCAN §6.1, p. 91; 1.12.351 §2.14 | none |
| dARTSCAN valid-invalid effect | about 40 ms | dARTSCAN §6.1, p. 94 | none |
| dARTSCAN individual differences | 18 percent faster to InvS; 18 percent faster to InvD; 96 percent faster to valid cues; valid-cue advantage about 200 ms | dARTSCAN §6.1.3, p. 94; Fig. 6 | none; qualitative |
| dARTSCAN video-game UFOV | a 20 percent cut in T and T_C produces the advantage | dARTSCAN §6.2, p. 97; Fig. 7 | none; qualitative |
| dARTSCAN crowding | a single shroud over three or more close objects defeats recognition | dARTSCAN §6.3, pp. 97 to 98 | none; qualitative |
| 3D ARTSCAN simulated reaction times | 40 ms within an object and 75 ms between objects, against data 341 ± 9 and 369 ± 10 ms | 1.12.527 Fig. 13 C and D, p. 21 | none printed |
| 3D ARTSCAN offset | simulated runs are 300 ms below the data | Fig. 13 caption, p. 21; text p. 22, lines 1499 to 1501 | none; a constant the authors subtract |
| 3D ARTSCAN fusion | binocular surfaces stay fused across saccades | Figs. 6 to 9, pp. 12 to 17 | qualitative |
| ARTSCENE best accuracy | 91.85 percent (grid gist plus three shroud textures); mean 86.60 ± 1.54 over 100 splits | ARTSCENE Table 2; Abstract; §5 | mean and standard deviation |
| ARTSCENE margin over the literature | 91.85 percent against 90.28 percent for Bosch, Zisserman and Munoz (2006); 16.15 percent error reduction | ARTSCENE §5 | arithmetic checked: (100 - 90.28 - (100 - 91.85)) / (100 - 90.28) = 16.15 percent |
| ARTSCENE gist alone | grid 85.08 ± 1.72; frame 77.14 ± 2.15 | ARTSCENE Table 2 | mean and standard deviation |
| ARTSCENE texture, all three | pure 81.08 ± 1.73; shroud 83.05 ± 1.78; box 83.14 ± 1.57 | ARTSCENE Table 1 | mean and standard deviation |
| ARTSCENE confusion | per-row values of Table 3 for gist alone and gist plus texture | ARTSCENE Table 3 | none |
| ART 2 categories | 50 analog inputs into 34 categories after one presentation; 20 categories with lower vigilance (Fig. 3); 6 categories at vigilance 0 (Fig. 4a) | ART 2 Fig. 1, p. 4919; Fig. 3, p. 4921; Fig. 4 | none; counts |
| ART 2 search | search on trials 1 to 5, direct access on trials 6 to 10 at rho = 0.95 | ART 2 Fig. 8a | none; qualitative trace |
| Fuzzy ART stable boxes | eight rectangles cover the unit square with complement coding; a new rectangle at t = 4 when R_1 plus a exceeds the bound 2(1 - rho) = 1.2 | Fuzzy ART Fig. 8 caption, p. 767 | none; qualitative |
| Fuzzy ART proliferation | without complement coding, categories cluster near the origin and new ones keep appearing | Fuzzy ART Fig. 10, p. 769 | none |
| Fuzzy ARTMAP circle task | on-line test accuracy 88.6 to 98.0 percent over 100 to 100,000 points | 1.12.254 §6, p. III-312 | none |
| Fuzzy ARTMAP letter task | 1 epoch: 91.8 percent average, 95.3 percent with voting, 43 percent of errors removed; 5 epochs: 93.9 percent average, 96.0 percent with voting, 34 percent removed | 1.12.254 Table 1, pp. III-313 to III-314 | none; counts and percentages |
| ART 3 search | Fig. 23: nine mismatch resets, node 5 chosen at t = .215; Fig. 24: seven resets, node 5 at t = .19; Fig. 25: four resets after the vigilance increase, node 5 at t = .19 | 1.89.22 §6, pp. 144 to 146 | none; qualitative traces |
| dART steady state | alpha = 0.2, p = 1: (y_1, y_2) = (0.532, 0.468); T_1(1) = 3.20, T_2(1) = 2.82 | 1.89.23 §6, §7.1 | none; analytic |
| dART thresholds | tau_42 rises from 0.2 to 0.268 with limit 0.274 | 1.89.23 Fig. 7(a) | none; analytic |
| Order of search | the order is fixed after one list presentation when rho > alpha / (alpha + M_u - M_a) | 1.12.292 eq 72, Result D | none; a theorem |
| Distributed ARTMAP | a qualitative claim of multi-level structure from a pilot study | 1.12.244 Abstract, p. 1 | none; no size, no data |
| Attention review | 369 ± 10 and 376 ± 9 ms with P > 0.87; ARTSCAN four of nine conditions, dARTSCAN nine of nine | 1.12.351 §2.13, §2.14, Fig. 20 and Fig. 22 | the stated p |

## 8. lamina status

### 8.1 What exists

| Model or stage | lamina code | Matches the print? |
| --- | --- | --- |
| Fuzzy AND overlap of an item pattern with a template | `match/MatchKind.java`, OVERLAP (line 10): m = sum_i min(x̂_i, H V_i + 1 - H), citing ART 1 eq 4 and the fuzzy AND of Fuzzy ART | Form matches the fuzzy AND of Fuzzy ART. The template is normalized by its own sum, not by ‖w_j‖ as in 1.12.275 eq 6, and the match is compared with vigilance through the orienting drive, not as a ratio (1.12.275 §11). |
| Orienting node and reset gates | `match/MatchReset.java`: drive psi s max(0, rho - m) (line 37 javadoc); gate dR/dt = kappa a h (1 - R) - lambda R, and c_J shut by iota R | The drive has the form of 1.12.311 eq 13 (Grossberg, Boardman and Cohen 1997, p. 497). The gate and the time constant tauA are engineered (RDR-100); the reset is continuous, not the discrete rule of ART 1. |
| ART-style vigilance | `match/MatchParams.java`: vigilance rho in [0, 1] has the printed role (lines 5 to 10) | Matches in role. |
| KG14 constants | `match/MatchParams.java`, kg14 factory (lines 43 to 49): psi 1, tauA 1/32, kappa 100, lambda 0, iota 64, readout 0.1, inputHalf 0.005, labelled engineering: lamina-63u | None of these is a printed value of the ART family. |
| Uncommitted node | `match/Commitment.java` (class comment, line 14 quotes the Fuzzy ART choice); k_J is an engineered continuous state | Not the discrete choice. The fast-commit term is an instar-type law and not 1.12.275 eq 8 (1.12.275 §11). |
| Choice-parameter bias | `match/CommitParams.java` (lines 12 to 16): gain 1 + beta k_J on bottom-up input | A different quantity from the learning rate beta of 1.12.275 eq 8. |
| Chunk-field search counts | `match/SearchLearner.java`: SHUT = 0.05 (line 43), RESET = 0.01 (line 49), labelled engineering count thresholds | Not printed values of any model in this set. |
| Outstar law | `pathway/OutstarLaw.java`: dM/dt = a2 g(C_j)(Y_i - M), cited as G08 eq 8 with a Hill gate | Form of ART 2 eq 16 with a binary gate (1.89.25 §11). Does not host pARTSCAN eq 22: the Hill gate sits on the chunk index, the target on the item index, and n < 1 is rejected. eq 22 needs U as the gated side and f(O) as a computed target (eq 23). |
| Instar law | `pathway/InstarLaw.java`: KG14 eq 12 form, with the sum over all other items | Not ART 2 eq 17 (1.89.25 §11). Not dART eq 48 (1.89.23 §11). Matched term by term to ART 1 eq 22, the form gives L = d / h [inferred]: eq 12 (d = h = 1) gives L = 1 and eq 6 (h = 2) gives L = 1/2. ART 1 requires L > 1 (1.89.21 Table 1), and no printed set reaches it (S15 records this). |
| Shunting kernel | `kernel/Kernels.java` shuntRate (line 29) and shuntEquilibrium (line 38): -decay x + (ceiling - e x) P - (x + floor) Q | Matches ART 2 eq 1 unfolded only with D = 1; the printed D is free (1.89.25 §11), and a D above 0 folds by Rule F3 (S15 §4.1). Matches the 3D ARTSCAN eq 22 form with decay 5, ceiling 10, floor 2, e = 1 [inferred]; no class uses those values. |
| Habituative transmitter | `Kernels.habituativeRate` (line 46): eps(1 - z) - z(lambda s + mu s²) | Matches the form of dARTSCAN eqs 29, 37, 38 and 3D ARTSCAN eqs 61, 63 after a rescaling of z. It saturates at 1, while 3D ARTSCAN eqs 61 and 63 saturate at 1.5 (1.12.527 §11; 1.12.499 §11) [inferred]. |
| Elongated kernel ratio | `laminart/LaminartFrontEnd.java` line 49: ALONG_RATIO = 3, "borrowed from ARTSCENE eq 7" | Matches: the printed sigma_hg / sigma_vg is 3 at all four scales (1.12.329 §4). The rest of the LAMINART kernel is not ARTSCENE's. |

### 8.2 What does not exist

No class implements the following. A search of `src/main/java` for shroud, ARTSCAN, pARTSCAN, dARTSCAN, ARTSCENE and dART returns only the comment hits listed in §8.1, and `laminart/LaminartFrontEnd.java` lines 208 and 212 (comments, not implementations). The search by file name finds no class for these.

- The ART 2 F1 levels, the gain-control nuclei and the F2 choice of §3.1 (1.89.25 §11).
- The fuzzy ART choice T_j = ‖I ∧ w_j‖ / (alpha + ‖w_j‖), complement coding and box geometry (1.12.275 §11).
- The ART 3 transmitter pools, the reset node r^b and the search cascade (1.89.22 §11).
- The dART dynamic weights [y_j - tau_ji]+, the threshold laws and the MTM depletion (1.89.23 §11).
- The fuzzy ARTMAP map field and match tracking (1.12.254 §11).
- The ARTSCENE complement-coded gist and texture modules (1.12.329 §11).
- The ARTSCAN view integrator, the spatial and object shrouds, R_WHERE and R_WHAT, and the name and teaching stage (`papers/1.12.392.md` §11).
- The pARTSCAN view integrator and the link of OutstarLaw to the view categories (`papers/1.12.501.md` §11).
- The dARTSCAN object and spatial shrouds, the transient cell R and the basal-ganglia gain (1.12.499 §11).
- The 3D ARTSCAN binocular boundary, obligate interneurons, gain fields and parietal reset (1.12.527 §11). The fillingin package says that the binocular structure "is not built" (fillingin/package-info.java, lines 17 to 18, cited in 1.12.527 §11).

### 8.3 Departures in the code that the code states

- `MatchReset` normalizes the item pattern by its L1 norm (javadoc item 1), where ART 2 eq 6 uses the L2 norm of u. The javadoc says so and calls it engineered (1.89.25 §11).
- The orienting node has an engineered time constant tauA and the gates an engineered charging rule (javadoc items 4 to 6), which the print does not give.
- `CommitParams` uses a bias gain of 1 + beta k_J, a quantity the 1.12.275 eq 8 learning rate does not have.

## 9. Corrections and inconsistencies

Each line gives the source, the locator and what the locator shows. Corrections to a source paper are stated as the paper prints them.

### 9.1 In the papers

- ART 2 Fig. 8 caption cites eq (27) for the bound on the initial bottom-up weight, which is eq (29); the value 2 matches eq (29) (`papers/1.89.25.md` §9).
- ART 2 Fig. 6 caption cites eqs 5, 6, 9, 20 and 21 for subtractive inhibition; those equations divide by norms, which is divisive normalization (`papers/1.89.25.md` §9).
- ART 3 Table 2 gives 0.0001 for uncommitted bottom-up weights in the j = 6 column; the text on p. 150 gives 0.001 (`papers/1.89.22.md` §9).
- ART 3 Fig. 28 caption names node j = 5 both as active at t = .44 and as the node it switches to at t = .8; the second node is probably j = 1 (`papers/1.89.22.md` §9).
- ART 3 says the reset cascades to F_c, and prints one reset node r^b with no equation for an F_c reset (`papers/1.89.22.md` §9, eqs 44 to 46).
- Fuzzy ART eq (34) gives |R_j| = -M for an uncommitted node, a negative box size, without comment (`papers/1.12.275.md` §9).
- Fuzzy ART eq (51) states the Cluster Euclidean rule as d ≤ 0 with no threshold symbol (`papers/1.12.275.md` §9).
- Order of search eq 53 has a right-hand side that is negative under eq 59, and contradicts the left inequality; the sign is presumably a typesetting error (`papers/1.12.292.md` §9).
- dART Fig. 7(a) caption gives (0.592, 0.468), and Fig. 7(b) gives (0.659, 0.247); the text and Table 1 give (0.532, 0.468) and (0.653, 0.347) (`papers/1.89.23.md` §9, items 1, 2).
- ARTSCENE eq (19) sums over the points of a patch pi for a region delta (`papers/1.12.329.md` §9).
- ARTSCENE eq (26) as printed gives the new vertex without adding the centroid back; the text implies P + 1.3 (v - P) (`papers/1.12.329.md` §9).
- ARTSCENE eq (27) uses an index b that the paper never defines (`papers/1.12.329.md` §9).
- ARTSCENE uses alpha = 1 in eq 6 and alpha = 0.01 in A7 and A16 (`papers/1.12.329.md` §9).
- ARTSCENE eqs A10 and A14 print epsilon = -0.001 while the text says "raise the vigilance" (`papers/1.12.329.md` §9).
- ARTSCENE §3.6 calls rho-bar the only free parameter, and the appendix prints four more constants (`papers/1.12.329.md` §9).
- ARTSCENE reads the TR copy of 2008; the journal version may differ in its parameters (`papers/1.12.329.md` §9).
- dARTSCAN Fig. 7 caption gives W = .04, while the Methods give .005 at base and .004 for video-game players (`papers/1.12.499.md` §9, item 1). The caption's value is 8 to 10 times the Methods values.
- dARTSCAN §5.3 says Q- > Q+; eqs 14 and 15 print Q+ = 5 and Q- = 1 (`papers/1.12.499.md` §9, item 3).
- dARTSCAN §5.7 says object feedback habituates faster than spatial feedback; the printed rates (eqs 37, 38) make spatial feedback the faster, as A.7 says (`papers/1.12.499.md` §9, item 4).
- dARTSCAN §5.8 cites a Section 3.1 that does not exist (`papers/1.12.499.md` §9, item 6).
- 3D ARTSCAN eq 47 has the label sigma_(Lambda-) = 2 with the exponent written with sigma_(Lambda+); as printed the kernel has sigma = 0.5 (`papers/1.12.527.md` §9, item 1).
- 3D ARTSCAN eq 50 has a label and exponent that disagree (`papers/1.12.527.md` §9, item 2).
- 3D ARTSCAN eq 55 uses M^IA, and the text names Q^IA (`papers/1.12.527.md` §9, item 3).
- 3D ARTSCAN eq 51 omits the minus sign on Omega (`papers/1.12.527.md` §9, item 4).
- 3D ARTSCAN cites "Equation (51)" for the transmitter that is eq 61 (`papers/1.12.527.md` §9, item 5).
- 3D ARTSCAN gives a saccade of 60 ms (Fig. 14) and remapping that "only ends after 180 ms" (`papers/1.12.527.md` §9, item 6).
- 3D ARTSCAN says the equations are solved dynamically, and then solves eqs 3, 9 to 14 and 33 to 35 at equilibrium (`papers/1.12.527.md` §9, item 7).
- 3D ARTSCAN eq 54 has sigma = 100 with no unit (`papers/1.12.527.md` §9, item 9).
- 3D ARTSCAN gives object-to-object as 369 ± 10 ms and object-to-location as 376 ± 9 ms, which reverses the round-1 reading of ARTSCAN (`papers/1.12.527.md` §9, item 12; §10).
- Attention review (2021) gives the 3D ARTSCAN row year 2014 and cites [35] as a 2011 Neural Networks paper, not the 2015 paper (`papers/1.12.351.md` §9).
- Attention review §2.12 refers to Table 1 for processing pairs, which are in Table 3; §2.13 labels two conditions (a) (`papers/1.12.351.md` §9).
- Deep ARTMAP eq (1) defines a chain of transforms, while Algorithm 1 and Figure 1 compute every module's input from the raw sample (`papers/1.12.246.md` §9).
- Deep ARTMAP counts L - 2 Simplified ARTMAPs in §III and L - 1 in Algorithm 1 (`papers/1.12.246.md` §9).
- Distributed ARTMAP (2003) cites ref [3], the 1997 dART paper, as "distributed ARTMAP" (`papers/1.12.244.md` §9).
- pARTSCAN eq 3 prints the numerator 4(C_ij - S_ij) (`papers/1.12.501.md` §3, render of p. 1057). An earlier draft of this document had the numerator lost and is corrected in §4.2.
- pARTSCAN eq 23 is a clipped ramp, not a set of thresholds: f = 0 at or below 0.1, identity to 0.9, 1 at or above 0.9 (`papers/1.12.501.md` §3). An earlier draft gave the thresholds only.
- pARTSCAN uses alpha for the integrator decay (eq 17) and for the outstar rate (eq 24), and the text does not link them (`papers/1.12.501.md` §9).

### 9.2 In the round-1 report

- R1-1 §12 expects "distributed outstar and instar equations" for dART. The printed laws are the threshold laws of eqs 36 and 48, a term type the kit does not have (`papers/1.89.23.md` §3, §11).
- R1-1 §11 says fuzzy ARTMAP needs PDF extraction to yield the map-field and match-tracking equations. The IJCNN paper prints neither; the journal version prints both (`papers/1.12.254.md` §3; `papers/1.89.35.md`, eqs 34 to 39).
- R1-1 §12 expects distributed code equations from 1.12.244. The abstract prints none (`papers/1.12.244.md` §3).
- R1-1 §1 and §8 give ARTSCAN's reaction times as inter-object 376 ± 9 ms and object-to-location 369 ± 10 ms. The extract prints the reverse: inter-object 369 ± 10 ms and object-to-location 376 ± 9 ms (`papers/1.12.392.md` §6; text p. 31, Fig. 14 caption p. 32). The later papers 1.12.527 §6 and 1.12.351 §2.13 agree with the extract.
- R1-1 §3 gives ARTSCAN eq 12 as Z = 2.0 [z - 0.2]+. The print has no multiplier (`papers/1.12.392.md` §3, eq 12, checked at 200 dpi).
- R1-2 §7 says the caption's W = .04 disagrees with the Methods by a factor of 10. Against the base value .005 it is a factor of 8, and against the video-game value .004 a factor of 10 (`papers/1.12.499.md` §9, item 1).

### 9.3 In lamina's code comments

- `match/MatchReset.java` lines 37 and 47, and `match/MatchParams.java` lines 6 and 10, cite "Boardman, Grossberg, Myers and Cohen 1997" for eqs 13 and 14. Those equations are in Grossberg, Boardman and Cohen 1997 (`papers/1.12.311.md`, eqs 13, 14 at p. 497). Boardman et al. 1999 (`papers/1.12.585.md`) is a different paper, and its eq 13 is a null model. The round-2 notes for this subsystem (r2-notes, the MatchReset entry) record the same defect.
- `match/MatchReset.java` lines 23 and 33 cite ART 2 eq 20 for the L2 normalization of u. The printed normalization of u is eq (6); eq (20) is the orienting pattern (`papers/1.89.25.md` §3).
- `match/MatchKind.java` cites commit `3841212`, which introduced the overlap match (lamina-63u). Commit `1912241` made that reference explicit.
- `match/MatchReset.java` and `match/MatchKind.java` cite ART 1 eqs 2 and 4. Those are the orienting-node equations of `papers/1.89.21.md` §3 (eqs 2 to 5). The MatchReset miscitations are recorded at `subsystems/S07-matching-search.md` lines 279 to 281, and this document does not restate them.
- `kernel/Kernels.java` documents the shunting form as matching ART 2 eq 1 without noting that the printed D is free and fixed at 1 in the kit (`papers/1.89.25.md` §11). This is a kit limit to record, not a defect; a printed D above 0 folds by Rule F3 (S15 §4.1).

### 9.4 In the catalog

- 1.89.25 catalog year 2003; the printed year is 1987 (`papers/1.89.25.md` header).
- 1.89.22 catalog year 2002; the printed year is 1990 (`papers/1.89.22.md` header).
- 1.89.23 catalog year 1998 and an empty author field; the printed year is 1997 and the author is Carpenter (`papers/1.89.23.md` header).
- 1.12.254 catalog year 2003 and venue IJCNN; the document is the 1992 IJCNN paper, and its DEVONthink text is the ResearchGate cover page only (`papers/1.12.254.md` §9).
- 1.12.329 catalog venue Journal of Vision 2009; the extract reads CAS/CNS-TR-07-017, revised 2008. This is a version difference, not an error (`papers/1.12.329.md` header).
- 1.12.392 catalog year 2008; the paper appeared as Cognitive Psychology 58 (2009), and the T3 copy is TR CAS/CNS-TR-07-011 (`papers/1.12.392.md` header).
- 1.89.21 catalog year 2003 and empty bibliographic fields; the printed year is 1987 (`papers/1.89.21.md` header).

## 10. Open items

1. pARTSCAN alpha names both the integrator decay (eq 17, "approximately 0") and the outstar rate (eq 24, 0.0046). R* (eq 18), the outstar rate a (eq 22) and the time step are unprinted. The fit to the swap reversal cannot be reproduced until they are fixed and recorded (`papers/1.12.501.md` §9).
2. The IJCNN Fuzzy ARTMAP paper (1.12.254) prints its map field and match tracking in words only. The journal version (`papers/1.89.35.md`, eqs 34 to 36 and 39) prints them. The fast-learning limit of the map-field law is not stated in the extract, and the binary ARTMAP paper (`papers/1.12.315.md`) is held.
3. dART's distributed outstar and instar cite Carpenter 1994a and 1994b (1.89.23 eq 39 cites 1994b for phi(t)). Neither is held. dARTMAP (Carpenter, Milenova and Noeske 1998, cited in 1.12.244 ref [13]) is not held, so its map-field parameters are unprinted.
4. Default ARTMAP 2 (Amis and Carpenter 2007) is not held as a document. The appendix A1 to A21 of ARTSCENE is the printed form in the technical report copy. The journal version of ARTSCENE may differ.
5. ARTSCENE Search (Chang, Grossberg and Cao 2014), Huang and Grossberg (2010) and Brown and Denney (2007) are not held. The last is the source of the reaction-time data used by ARTSCAN, dARTSCAN, 3D ARTSCAN and the attention review.
6. The year of 3D ARTSCAN is 2015 in the paper and in the round-1 report, and 2014 in 1.12.351 Table 6, which also cites a 2011 paper as [35] (§9). The paper's own reference list should decide.
7. The ARTSCAN classifier is named as fuzzy ARTMAP in the text and given in the fuzzy ART form in the equations (`papers/1.12.392.md` §9, item 10). The equations are taken as the reference. The choice parameter M_u of the view stage is not printed in any extract, and the order-of-search result of 1.12.292 depends on it (§9.1, §5.3). S07 owns that dependence.
8. The uncommitted bottom-up weight is 0.001 in the ART 3 text and 0.0001 in its Table 2 (§9.1). The simulations used one of them, and the paper does not say which.
9. The dARTSCAN Fig. 7 caption (W = .04) and the Methods (W = .004 or .005) differ. The figure is not rendered. The render would settle which value the caption's figure used.
10. The 3D ARTSCAN gain-field weights are "presumably learned" and replaced by their end product (1.12.527 §4). The binocular build needs either the learned values or a rule for them, and the rule belongs to S04 and S13.
11. Scene categories for ARTSCENE are taken from the 2008 technical report. The journal article of 2009 is not held, and its Table 2 may differ.
12. ART 1 requires L > 1 (1.89.21 Table 1). The kit's InstarLaw parameter sets give L = 1 and L = 1/2 under the mapping in §8.1, so no printed set reaches the ART 1 range. S15 owns the decision on the instar parameters.
