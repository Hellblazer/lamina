# Segment 5 of 5: PDF pp. 73 to 86 (printed pp. 71 to 84)

Grossberg & Pearson (2006), CAS/CNS TR-06-002, tumbler 1.12.455.

## Scope

PDF pages 73 to 86. PDF 73 to 79 (printed 71 to 77) are the end of the reference list, Johnson (1991) to Zola-Morgan and Squire (1985). PDF 80 to 86 (printed 78 to 84) are the Appendix, sections A.1 to A.9, with the mathematical model in full: the membrane equation, cognitive working memory, list chunks, learning laws, motor working memory, the VITE trajectory generator, motor volition and variable-rate rehearsal. The Appendix gives the equations and constants used by the simulations in the main text. It reports no results of its own.

## Content by section

APPENDIX (PDF 80). Heading only.

A.1 Cell Membrane Equations (PDF 80). Each model cell is a single voltage compartment obeying a shunting membrane equation (eq. 1), integrated with fourth-order Runge-Kutta in C++. Reversal potentials are set to 1, -1 and 0 except where stated. The conductances are the total excitatory and inhibitory inputs of the architecture (Figures 2, 10, 13) and a constant leak. C_m and the leak conductance have no printed value, and the step size is not printed.

A.2 Simulation Conventions (PDF 80). Inputs are pulses of magnitude 0.1 and duration 1 unit, with 1 unit equal to 100 ms. Items are presented every 5 units (500 ms IOI) in serial recall and every 12.5 units (1.25 s) in free recall. The recall cue falls one IOI after the last item. Error simulations for Figures 5 to 8 add zero-mean Gaussian noise (sd 0.015) to all cognitive item activations Y_i, 5 units after the cue. No noise is applied in motor working memory, so motor order inherits the cognitive distortions. The output threshold 0.165 in eq. (13) decides whether an item is omitted or recalled. For free recall, a rehearsal opportunity falls 6.25 units after the latest item. A uniform draw is compared with the Figure 7b likelihood. If a rehearsal occurs, uniform noise between 0 and 0.2 is added to the activations, and the item above threshold 0.5 with the largest activation is re-presented as an input of magnitude 0.1 and duration 1.

A.3 Cognitive Working Memory (PDF 81). Layer 4 (eq. 2) is a shunting on-center off-surround network over items, with bottom-up input I_i, feedback e[Y_i]+ from layer 6, and volitional gain F acting on the off-surround. Layer 6 (eq. 3) receives I_i, b[X_i]+ and top-down chunk read-out through M_ji and the sigmoid f1 (eq. 4). Layers 6 and 4 together store an activity gradient. The text gives e and F as 0.05 and 1.25 for human data, 0.2 and 15 for monkey data, and b as 0.7 and 2.3 for the same cases.

A.4 List Chunks and Masking Field Networks (PDF 81 to 82). A masking field of layer 2/3 chunks C_j (eq. 5) is a self-similar recurrent on-center off-surround network. Its excitatory input is the layer 4 signal weighted by W_ij, normalised by 1/(10+J), plus self-excitation through f1. Its inhibition is a sum over chunks K, with shared-item counts K^J, normalised so each chunk's inhibitory connections sum to 1. Each possible item sequence is one chunk.

A.5 Bottom-up and Top-down Cognitive Learning (PDF 82 to 83). The bottom-up instar filter W_ij (eq. 7) is gated by f2(C_j) (eq. 8), with a1 = 1, d1 = 1, h1 = 2, and initial weight 0.001. The top-down outstar M_ji (eq. 9) is gated by f2(C_j) with a2 = 1 and initial weight 0.001. The text says Figure 11 omits layer 5 because it relays the 2/3-to-6 pathway. The section heading reads "Layer 6-to-2/3 Adaptive Filter", but the text and eq. (7) describe the filter from layer 4 to 2/3 (see Equations, row 7).

A.6 Motor Working Memory (PDF 83 to 84). The motor plan field F_i (eq. 10) is a recurrent competitive field gated by the GO signal G, with self-inhibition from the selection field after selection (100[S_i - .5]+), inhibitory interneurons Q_k (eq. 14) and attentional boosts E_i and E_k. The plan selection field S_i (eq. 15) is winner-take-all, released by the rehearsal signal R through [R]+F_i, with self-excitation at threshold 0.5 and off-surround inhibition 20. The text says the monkey attentional boosts are pulses of magnitude 0.4 and duration 1 occurring two steps before selection, and that they come from an eye-movement system not modelled here.

A.7 VITE Trajectory Generator (PDF 85). Target position T_i (eq. 16) is driven by S_i above threshold 0.5, with gain 100 and decay 0.5. The text says eq. (16) only activates a learned target position; it cites Gaudiano and Grossberg (1991) for how the TPV is learned. The difference D_i (eq. 17) is -D_i + [T_i]+ - P_i. The present position P_i (eq. 18) integrates [D_i]+G. The text maps T, D, G and P onto the VITE terms TPV, DV, outflow velocity and PPV, and cites Bullock and Grossberg (1988a, 1991) and Cisek, Grossberg and Bullock (1998).

A.8 Motor Volition (PDF 85). The volitional signal V is 0 during presentation and 1 during recall, as indicated by the recall cue. The GO signal G (eq. 19) is a leaky integrator of V. The text says V scales the desired rehearsal rate and feeds G and R. It is G, not V, that closes the read-out gate from Y to F during rehearsal (eq. 10). The V values (0 during presentation, 1 during recall) and eq. (19) are both on PDF 85.

A.9 Variable-Rate Rehearsal (PDF 86). Fast and slow rate estimators A and B (eqs. 20, 21) are leaky integrators of G times the sum of [D_i]+, with rates phi = 3 and theta = 1. The text says they were chosen so that items are selected about every 500 ms. The rehearsal signal R (eq. 22) is -R + V + 10(B - A). The text argues that B - A is positive at the end of a movement, so R opens the plan selection gate before the current movement ends, giving anticipatory selection.

References (PDF 73 to 79). Reference list only. Page 79 ends with Zola-Morgan and Squire (1985). No figure, table or parameter appears on these pages.

## Architecture and mechanisms

- Cognitive working memory, PDF 81: layer 4 shunting competition (X_i), layer 6 gradient (Y_i), shared gain F acting on the layer 4 off-surround, eq. (2) and (3). Positive feedback between layers 6 and 4 stores the item gradient.
- List chunks, layer 2/3, PDF 82: masking field C_j (eq. 5), sigmoid f1 (eq. 4 and 6), learned bottom-up filter W_ij (eq. 7, 8) and top-down expectation M_ji (eq. 9).
- Layer 5, PDF 83: a relay in the 2/3-to-6 pathway, not simulated.
- Motor plan field F_i and selection field S_i, PDF 83 to 84: competitive queuing with GO gating (f4(G)), self-inhibition after selection, and winner-take-all selection (eqs. 10 to 15).
- VITE generator T, D, P, PDF 85: eqs. (16) to (18).
- Volitional GO signal G and rehearsal signal R, PDF 85 to 86: eqs. (19) to (22), with fast and slow rate estimators A and B.

## Equations

22 rows, one per printed label (1) to (22). Each equation was read from the 200 dpi page image.

| Label as printed | What it defines | Equation as printed (from image) | Variables | PDF page |
|---|---|---|---|---|
| (1) | Membrane equation for one model cell | C_m dV(t)/dt = -(V(t)-E_leak) gamma_leak - (V(t)-E_inhib) gamma_inhib(t) - (V(t)-E_excit) gamma_excit(t) | V, C_m, E_leak, E_inhib, E_excit, gamma_leak, gamma_inhib(t), gamma_excit(t) | 80 |
| (2) | Layer 4 shunting on-center off-surround | dX_i/dt = -.1X_i + (1-X_i)(I_i + e[Y_i]+) - F X_i sum_{k!=i} (I_k + e[Y_k]+) | X_i, I_i, Y_i, e, F | 81 |
| (3) | Layer 6 shunting equation | dY_i/dt = -.1Y_i + (1-Y_i)(I_i + b[X_i]+ + sum_j f1(C_j) M_ji) | Y_i, I_i, X_i, b, C_j, M_ji | 81 |
| (4) | Sigmoid f1 | f1(C_j) = C_j^3 / ((.000001)^3 + C_j^3) | C_j | 81 |
| (5) | Masking field for list chunk C_j | dC_j/dt = -.1C_j + (1-C_j)[(20/(10+J)) sum_i [X_i]+ W_ij + .001 (J) f1(C_j)] - 2[1+C_j] (sum_k f1(C_k) K(1+(K^J))) / (sum_k K(1+(K^J))) | C_j, X_i, W_ij, J, K, K^J, f1 | 82 |
| (6) | Sigmoid f1 printed again | f1(C_j) = C_j^3 / ((.000001)^3 + C_j^3) | C_j | 82 |
| (7) | Instar filter, layer 4 to 2/3 | dW_ij/dt = a1 f2(C_j) [(1-W_ij) d1 X_i - h1 W_ij sum_{k!=i} X_k] | W_ij, a1, d1, h1, f2, X_i, X_k, C_j | 82 |
| (8) | Learning gate f2 | f2(Z) = Z^3 / ((.00001)^3 + Z^3) | Z | 82 |
| (9) | Outstar, layer 2/3 to 6 | dM_ji/dt = a2 f2(C_j) [Y_i - M_ji] | M_ji, a2, f2, C_j, Y_i | 83 |
| (10) | Motor plan field | 2 dF_i/dt = -.1F_i + (1-F_i)[(1+G) f3(F_i) + E_i + (1-f4(G)) f5(Y_i)] - F_i [100[S_i-.5]+ + (1+G) sum_{k!=i} f3(Q_k) + sum_{k!=i} E_k + (1-f4(G)) sum_{k!=i} f5(Y_k)] | F_i, G, f3, f4, f5, E_i, E_k, Y_i, Y_k, S_i, Q_k | 83 |
| (11) | Contrast enhancement f3 | f3(Z) = Z^1.2 / (.8^1.2 + Z^1.2) | Z | 83 |
| (12) | Gate f4 on GO | f4(Z) = Z^2 / (.02^2 + Z^2) | Z | 83 |
| (13) | Thresholded output f5 | f5(Z) = [Z - .165]+ | Z | 83 |
| (14) | Inhibitory interneuron, time average of F | dQ_i/dt = F_i - Q_i | Q_i, F_i | 84 |
| (15) | Plan selection field, winner-take-all | dS_i/dt = -.1S_i + (1-S_i)([R]+ F_i + [S_i-.5]+) - 20 S_i sum_{k!=i} [S_k-.5]+ | S_i, R, F_i, S_k | 84 |
| (16) | Target position | dT_i/dt = -.5T_i + (1-T_i)(100[S_i-.5]+) | T_i, S_i | 85 |
| (17) | Position difference | dD_i/dt = -D_i + [T_i]+ - P_i | D_i, T_i, P_i | 85 |
| (18) | Present position | dP_i/dt = [D_i]+ G | P_i, D_i, G | 85 |
| (19) | GO signal | dG/dt = -G + V | G, V | 85 |
| (20) | Fast rate estimator A | dA/dt = phi [-.1A + G sum_i [D_i]+] | A, phi, G, D_i | 86 |
| (21) | Slow rate estimator B | dB/dt = theta [-.1B + G sum_i [D_i]+] | B, theta, G, D_i | 86 |
| (22) | Rehearsal signal | dR/dt = -R + V + 10(B - A) | R, V, B, A | 86 |

Note on the printed text (not an equation row): on PDF 85 the text says "the two terms on the right-hand side of (15)" for the terms of eq. (16), and A.7 has the same slip. The equation itself is printed correctly.

## Parameters

Each row is a constant with a value printed on these pages. C_m and gamma_leak are printed without a value.

| # | Symbol | Value as printed | Where printed | Used in |
|---|---|---|---|---|
| 1 | E_excit | 1 | A.1, p. 80 | eq. (1) |
| 2 | E_inhib | -1 | A.1, p. 80 | eq. (1) |
| 3 | E_leak | 0 (except where stated) | A.1, p. 80 | eq. (1) |
| 4 | input magnitude I_n | 0.1 | A.2, p. 80 | inputs to cognitive WM |
| 5 | input duration | 1 unit | A.2, p. 80 | inputs; rehearsal re-presentation |
| 6 | time unit | 1 unit = 100 ms | A.2, p. 80 | protocol timing |
| 7 | ISR IOI | 5 units (500 ms) | A.2, p. 80 | serial recall presentation |
| 8 | IFR IOI | 12.5 units (1.25 s) | A.2, p. 80 | free recall presentation |
| 9 | recall cue | one IOI after last item onset | A.2, p. 80 | ISR, IFR |
| 10 | noise onset | 5 units after recall cue | A.2, p. 80 | error simulations |
| 11 | noise sd | 0.015 | A.2, p. 80 | added to Y_i (text on pp. 49, 53 says variance) |
| 12 | rehearsal time | 6.25 units after latest item | A.2, p. 80 | free recall |
| 13 | rehearsal noise | uniform 0 to 0.2 | A.2, p. 80 | item selection in free recall |
| 14 | rehearsal threshold | 0.5 | A.2, p. 80 | item selection in free recall |
| 15 | output threshold | 0.165 | A.2, p. 80; eq. (13), p. 83 | f5 |
| 16 | e | 0.05 human; 0.2 monkey | eq. (2), A.3, p. 81 | layer 4 feedback |
| 17 | F | 1.25 human; 15 monkey | eq. (2), A.3, p. 81 | volitional gain |
| 18 | b | 0.7 human; 2.3 monkey | eq. (3), A.3, p. 81 | layer 6 feedback |
| 19 | constant in eqs. (4), (6) | 0.000001 | p. 81 to 82 | cube-power sigmoid f1 |
| 20 | constant in eq. (8) | 0.00001 | p. 82 | learning gate f2 |
| 21 | constant in eq. (5) | 20 | p. 82 | list chunk input term |
| 22 | constant in eq. (5) | 10 | p. 82 | normaliser 20/(10+J) |
| 23 | constant in eq. (5) | 0.001 | p. 82 | self-excitation term |
| 24 | constant in eq. (5) | 2 | p. 82 | inhibition term |
| 25 | passive decay | 0.1 | eqs. (2), (3), (5), (10), (15), (20), (21), pp. 81 to 86 | decay terms |
| 26 | a1 | 1 | p. 83 | eq. (7) |
| 27 | d1 | 1 | p. 83 | eq. (7) |
| 28 | h1 | 2 | p. 83 | eq. (7) |
| 29 | a2 | 1 | p. 83 | eq. (9) |
| 30 | initial W_ij | 0.001 | p. 83 | eq. (7) initial state |
| 31 | initial M_ji | 0.001 | p. 83 | eq. (9) initial state |
| 32 | exponent and constant of f3 | 1.2 and 0.8 | eq. (11), p. 83 | motor contrast enhancement |
| 33 | exponent and constant of f4 | 2 and 0.02 | eq. (12), p. 83 | GO gate |
| 34 | gain of inhibition of return | 100 | eq. (10), p. 83 | self-inhibition of F_i |
| 35 | E_k pulse | magnitude 0.4, duration 1, two steps before selection | p. 84 | monkey copying |
| 36 | eq. (15) threshold and inhibition | 0.5 and 20 | p. 84 | plan selection field |
| 37 | eq. (16) decay and gain | 0.5 and 100 | p. 85 | target position |
| 38 | phi | 3 | eqs. (20), p. 86 | fast rate estimator |
| 39 | theta | 1 | eqs. (21), p. 86 | slow rate estimator |
| 40 | gain on (B - A) | 10 | eq. (22), p. 86 | rehearsal signal |

Constants with no printed value on these pages: C_m, gamma_leak, the integration step size, and the initial values of all state variables except W_ij and M_ji (both 0.001, rows 30 and 31). J and K (eq. 5) are described as input counts but not given values.

## Figures and tables

None on PDF 73 to 86. The Appendix refers to Figures 2, 4, 5 to 8, 9, 10, 11, 12, 13 and 15 in the main text, and none of those is on these pages.

## Simulations

None reported on these pages. A.2 gives the protocol conventions shared by the simulations (Figures 5 to 8, and the free recall protocol of Figure 7). The results themselves are in the main text.

## Claims, predictions, limits

These pages make no new claims beyond the equations. The Appendix states two limits and two simplifications: noise is added once to Y_i rather than continuously (A.2, p. 80), and the layer 5 interneurons are left out of the simulations (A.5, p. 83). It also says each item sequence is one list chunk (A.4, p. 82), and that the monkey attentional boost E_k is not modelled from its source system (A.6, p. 84).

## Relations

Cited on these pages as the basis of the model: Hodgkin and Huxley (1952) and Grossberg (1973) for shunting membranes (A.1); Carpenter and Grossberg (1987) for the learning gate (A.5); Grossberg (1968, 1980) for outstar learning (A.5); Cohen and Grossberg (1987), Grossberg (1978a) and Grossberg and Myers (2000) for masking fields (A.4); Hartley and Houghton (1996) and Grossberg (1978a) for competitive queuing (A.6); Grossberg (1973, 1980) for winner-take-all (A.6); Bullock and Grossberg (1988a, 1991) and Cisek, Grossberg and Bullock (1998) for VITE (A.7); Gaudiano and Grossberg (1991) for learning a TPV (A.7); Briggs and Callaway (2001) and Callaway and Wiser (1996) for layer 5 (A.5).

Reference-list checks on PDF 73 to 79: the entries printed here are the tail of the list, and none of the works cited in A.1 to A.9 that are alphabetically earlier than Johnson (Carpenter and Grossberg, Callaway and Wiser, Hartley and Houghton, Gaudiano and Grossberg, Briggs and Callaway) appears on these pages, so they were not checked here.

## Forward and backward references

- Symbols defined in the body or in earlier Appendix sections and used here: X_i, I_i, Y_i (Figures 2 and 10a per A.3 and A.1); C_j and the masking field (Figure 10b and Appendix A.4); S_i, F_i and G (Figures 13 and 14, pages 39 and 41 of the printed text per the existing note); V and R (Figure 13c).
- Forward: A.9 depends on Figure 15 for the bell-shaped velocity claim. A.6 depends on Figure 9 for the monkey copying protocol. A.2 depends on Figures 5 to 8 for the simulation protocols. The body text rests on these equations for every simulation.

## Page log

page_view: p. 73 — reference list, Johnson (1991) through MacNeilage (1964), printed p. 71. Bibliography only.
page_view: p. 74 — reference list, Mannes (1994) through Neath and Nairne (1995), printed p. 72. Bibliography only.
page_view: p. 75 — reference list, Nigrin (1993) through Petrides (1994b), printed p. 73. Bibliography only.
page_view: p. 76 — reference list, Petrides (1995) through Ranganath, DeGutis and D'Esposito (2004), printed p. 74. Bibliography only.
page_view: p. 77 — reference list, Ranganath and D'Esposito (2005) through Schoenbaum and Setlow (2001), printed p. 75. Bibliography only.
page_view: p. 78 — reference list, Schoenbaum and Roesch (2005) through Usher and McClelland (2001), printed p. 76. Bibliography only.
page_view: p. 79 — reference list, Veltman (2003) through Zola-Morgan and Squire (1985), printed p. 77. Bibliography only; last page of the reference list, the remainder of the page is blank.
page_view: p. 80 — A.1 membrane equation (1), A.2 simulation conventions. Eq (1) matches the Equations table. C_m and gamma_leak have no value; E_excit 1, E_inhib -1, E_leak 0; RK4 in C++.
page_view: p. 81 — A.3 eqs (2) to (4). Eq (2) has e and F, not b. Eq (3) has b. e .05/.2, F 1.25/15, b .7/2.3.
page_view: p. 82 — A.4 eq (5), eq (6), A.5 eqs (7), (8). Eq (5) constants 20, 10, .001, 2 and the J, K terms.
page_view: p. 83 — A.5 eq (9), A.6 eqs (10) to (13). Eq (10) left side is 2 dF_i/dt and it contains E_k and f5(Y_k). a1 = 1, d1 = 1, h1 = 2, a2 = 1.
page_view: p. 84 — A.6 eqs (14), (15); E_k pulse .4, duration 1, two steps before selection.
page_view: p. 85 — A.7 eqs (16) to (19). Eq (16) decay .5 and gain 100 with threshold .5. Eq (17) and (18) as tabulated.
page_view: p. 86 — A.9 eqs (20) to (22). phi = 3, theta = 1, eq (22) gain 10 on (B - A).

## Printed-text issues found on these pages

1. A.5 heading "Layer 6-to-2/3 Adaptive Filter" against the text and eq. (7), which take the filter from layer 4 to 2/3.
2. A.7 (PDF 85) and the parallel text for eq. (16): "the two terms on the right-hand side of (15)" should refer to eq. (16).
3. A.9 (PDF 86) says the net effect on (B - A) is inhibitory during the early phase of a movement and excitatory at its end. Eq. (22) carries +10(B - A), which matches that reading. No printed error on these pages.

## Segment check

Counted: 22 numbered equations, (1) to (22), on PDF 80 to 86. All 22 have rows. 40 parameter rows, all with a printed value or marked as having none. No figures or tables on these pages. Section headings A.1 to A.9 and their run-in subheads are present in the note. The reference list on PDF 73 to 79 has no equations or parameters.

Added: nothing new in the equation, parameter or heading tables.

Checked against the page images (PDF 80 to 86): 12 equation rows, (1), (2), (3), (5), (7), (9), (10), (13), (15), (16), (20), (22), each term, sign and index; 8 parameter values (e and F, b, E_k pulse, phi and theta, the 100 gain in eq. (10), a1/d1/h1, the 0.165 threshold, noise sd 0.015); 3 descriptions (the A.2 simulation protocol, the layer 5 omission in Figure 11, the monkey copying boost from Figure 9). All matched the note except the items below.

Corrected:
- Figures paragraph: referenced figures "2, 4, 5 to 8, 9, 10, 12, 13 and 15" became "2, 4, 5 to 8, 9, 10, 11, 12, 13 and 15" (Figure 11 is cited on PDF 82 and 83).
- Equations note on A.8: "The page-85 view covers eq. (19), not the sentence on V's values." became "The V values (0 during presentation, 1 during recall) and eq. (19) are both on PDF 85." The V sentence is on PDF 85, so the old wording was wrong.
- Printed-text issue 3: the Figure 15 clause referred to the existing note, not this segment, and is removed. The item now records that eq. (22) matches the text's reading of B - A.

Page log: lines for PDF 73 to 86 are all present. Pages 80 to 86 were viewed as page images in this check. Pages 73 to 79 were logged from the text layer and were not rendered; they hold only the bibliography.

Left unchanged, not checkable from this segment: the noise sd note citing "pp. 49, 53", the Figures 13 and 14 page references, and "Figure 13c". These come from the existing note and other segments.
