# SOVEREIGN (Gnadt and Grossberg 2007), segment 6 of 6: PDF pages 96 to 109

## Scope

PDF pages 96 to 109 of 109. Pages 96 to 104 are Appendix text and equations. Page 96 opens with the end of the top-down readout arousal section (eq 88), then the Appendix sections below. Pages 105 to 109 are the reference list, confirmed on the page images: p. 105 opens with the heading "References" and all five pages hold bibliography entries only.

Printed sections on these pages:
- Tail of the arousal section (p. 96, eq 88; no heading on this page)
- A9. Motor Approach and Orienting System (p. 96)
- A9.1 Motor DV system (pp. 97 to 98)
- A9.2 Reactive/Planned Orienting and Approach Systems (pp. 98 to 99)
- A9.3 GO_P, GO_M and ERG (pp. 99 to 100)
- A10. Sensory-Motor NET Movement Module (pp. 100 to 104)
- A10.1 Motor integrators (p. 104)

This part gives the equations of the Motor Approach and Orienting System: the difference-vector (DV) channels that turn a target's body-centred distance and angle into head-orienting and body-approach commands, the GO gates that release them, and the ERG that drives random head turns when no command is active. It then gives the NET module, which estimates the animat's body displacement from visual, vestibular and motor-copy signals and supplies the displacement term that zeroes the DV fields.

## Content by section

**Tail of the arousal section (p. 96).** Eq (88) sets the motor-side arousal cell A_m to 1 when the mismatch U_sm exceeds the tonic input T_2 by 0.15. The text says the tonic cells T_1 and T_2 rise when the WHAT and WHERE DV activities fall, and that the cells trigger an arousal burst in the Vision or Motor Memory System Gated Multipoles (A4.5). The paper does not say how the arousal burst is applied beyond that.

**A9 (p. 96).** The Motor Approach and Orienting System directs head-orienting and body-approach movements in response to reactive and planned commands. The target's body-centred distance and angle are computed in the Reactive Visual TPV module and stored in the Reactive Visual TPV Storage module. The Reactive DV module compares these with NET body displacement. Its ON and OFF channels are eqs (89) and (90), with fast VAM learning (eta = 1) of the weights that cancel NET displacement. Learning is gated by a small-TPV signal, eq (91), which the text ties to about 500 world distance units. It is also gated by NET activity, so the animat does not learn while stationary.

**A9 continued (p. 97).** Planned (top-down) commands are read out by the Sensory-Motor Top-Down Readout. Top-down learning is gated by the Orienting GO_P offset (eqs 82 and 101). The NET module inhibits the Planned DV to end a planned movement. The Top-down Readout Mismatch (Section A8.1) can fire an arousal burst that selects another top-down channel. The text describes the readout only in outline on these pages.

**A9.1 Motor DV system (pp. 97 to 98).** The Motor DV system is a two-stage feedforward network with reactive and planned streams. Its output stage has three competitive interactions, listed on p. 97:
1. The Reactive DV angle field inhibits the distance fields of the Reactive and Planned DV_C modules. The animat orients to a visual target before it approaches.
2. The Planned DV distance field inhibits the Planned DV_C angle field. A planned approach finishes before a planned head turn, so approach-orient pairs can be read out.
3. The Planned DV_C distance field inhibits the distance and angle fields of the Reactive DV_C module, so planned approach overrides reactive movement.

Eqs (92) to (96) code these. Eqs (92) and (94) are rectified rate equations with a factor of 2 on the DV input. Eqs (95) and (96) have no factor 2. All four are gated by the signal function f(w) of eq (93).

**A9.2 Reactive/Planned Orienting and Approach Systems (pp. 98 to 99).** The DV_C signals are summed into DV_S, a difference vector in sensory coordinates, by eqs (97) and (98). Eq (98) adds a left or right head-orienting burst Phi, from the Head-Orienting Movement module, to the DV_S angle ON or OFF channel. The text says Phi >> 1 for the duration of the head turn. A sensory-motor transform then projects DV_S to DV_M, eqs (99) and (100), which is gated by the Approach and Orienting GO_P signals. The DV_M output drives stance and gait.

**A9.3 GO_P, GO_M and ERG (pp. 99 to 100).** Movement release is volitionally gated. The model's GO signals gate both motor output and learning. The Orienting GO_P, eq (101), is the sum of the reactive and planned angle DV_C activities and a Magno GO term GO^m_a, through the signal function of eq (102). The text says volitional gating is always on in the simulations, because the volitional circuit is outside the paper's scope, and that a better control scheme is planned. The Approach GO_P, eq (103), is the sum of the distance DV_C activities times V^nearby times G^speed_d. V^nearby is 1 when the target's apparent size exceeds 65% of its 2D snapshot in either dimension, a fixed ratio chosen by examining the animat's behaviour. G^speed_d, eq (104), doubles approach speed when the consummatory sensory-drive channels exceed the exploratory channel by 0.25. The text says this is analogous to Hull (1932, 1934). The ERG, eq (105), is 1 minus the Approach GO_P. It is an endogenous noise source (Gaudiano and Grossberg 1991). When disinhibited, it starts a random head turn that continues until the Approach GO_P reactivates. The text says the ERG could also start random body approach, but the simulations do not use that.

**A10 Sensory-Motor NET Movement Module (pp. 100 to 104).** The NET vector is the animat's estimate of its body displacement. It zeroes the Reactive and Planned DV fields and is encoded in the Motor Working Memory (Figure 18). Its inputs are the vestibular PPV_V and the motor-copy PPV_M, both from the Motor Integrator (A10.1). The module has four parts:
- The M-V mismatch, eqs (106) to (108), compares PPV_V with PPV_M. Its VAM weights use slow learning (eta = 0.001). The text says this calibrates vestibular against proprioceptive signals and tolerates slippery terrain. The mismatch activities are near zero in practice.
- NET_MV, eq (109), combines the PPV_M ON and OFF channels with twice the M-V mismatch.
- The S-MV mismatch, eqs (110) to (112), compares the normalised NET_MV channels with the normalised NET_S channels, gated by the Magno GO (GO^m_a). The normalisation of eqs (111) and (112) comes from the shunting push-pull system of eqs (113) and (114). The S-MV weights use slow learning (eq 115, eta = 0.001). Calibration of visual against proprioceptive signals is slow, and a short visual dropout (in the dark) is a stated case.
- The Reactive Visual TPV Storage, eq (116), holds the target's distance and angle with strong self-feedback (factor 5). Its onset input is the Approach GO_P onset, which lasts only briefly. Its decay is A_1 = 0.001.
- NET_S, eqs (117) and (118), is the visual displacement estimate. Its VAM weights use fast learning (eta = 1), so NET_S is near zero once it has calibrated, and it becomes active as the animat approaches the target. The text says fast learning lets calibration finish before a movement starts. The combined visual and S-MV channel is eq (119) (factor 2 on z^+ and s^+). The NET channel itself is eq (120), with A_2 named but unvalued and a tonic input T = 1. Eq (121) gives its normalisation.

**A10.1 Motor integrators (p. 104).** PPV_V and PPV_M are integrated with a heuristic counter, which adds each head-turn angle and body-approach distance after each step. The vestibular (F) and proprioceptive (C) counters are also heuristic. Both integrators reset when the Approach GO_P onset fires. No equations are given on this page.

## Architecture and mechanisms

- Reactive DV module, ON and OFF channels, distance and angle (p. 96, eq 89): difference between the Reactive Visual TPV Storage input and the NET body displacement, with VAM-learned weights w^n (eq 90).
- Gated learning of the reactive weights: signal f(w) < 0.025 (eq 91, p. 96); also gated by NET ON activity.
- Reactive DV_C module, distance and angle (p. 97 to 98, eqs 92 and 94): rectified rate equations with factor 2 on the DV input. Eq (92), the distance field, is inhibited by three terms (planned distance, planned angle, reactive angle); eq (94), the angle field, by two (planned distance and planned angle).
- Planned DV_C module (p. 98, eqs 95 and 96): rectified rate equations with no factor 2. Eq (95), the distance field, is inhibited by the Reactive DV angle field; eq (96), the angle field, by the Planned DV distance field.
- DV_S (p. 98, eqs 97 and 98): sum of DV_C signals in sensory coordinates; angle channel receives the head-orienting burst Phi.
- DV_M (p. 99, eqs 99 and 100): output gated by the Approach and Orienting GO_P.
- GO_P, Orienting (p. 99, eq 101), and Approach (p. 100, eq 103); volitional gate f (p. 99, eq 102), always on in the simulations.
- Speed multiplier G^speed_d (p. 100, eq 104) from the Sensory-Drive Heterarchy channels.
- ERG (p. 100, eq 105): disinhibited by the absence of an Approach GO_P.
- M-V mismatch and NET_MV (p. 101, eqs 106 to 109): slow VAM calibration of vestibular against motor copy.
- S-MV mismatch (p. 101 to 102, eqs 110 to 115): slow VAM calibration of visual against motor copy; normalisation by shunting push-pull (eqs 113, 114).
- Reactive Visual TPV Storage (p. 102, eq 116): self-feedback memory of target position, latched at Approach GO_P onset.
- NET_S and fast VAM (p. 103, eqs 117 and 118): visual displacement estimate calibrated before movement.
- Combined NET channel and NET ODE (p. 103 to 104, eqs 119 to 121): integrates the combined visual and S-MV channel with a tonic input.
- Motor integrators (p. 104): heuristic counters reset at the Approach GO_P onset.

## Equations

| Label as printed | What it defines | Equation as transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| (88) | Motor-side arousal cell A_m | A_m = 1 if U_sm − T_2 > 0.15; 0 otherwise | U_sm, T_2, A_m | 96 |
| (89) | Reactive DV distance/angle ON-channel | dv⁺_{d/a}/dt = −v⁺_{d/a} + y⁺_{d/a} − t⁺_{d/a} w^{n+}_{d/a} | v⁺, y⁺ (Reactive Visual TPV Storage), t⁺ (NET), w^{n+} | 96 |
| (90) | VAM learning of w^{n+} | dw^{n+}/dt = η f(x⁺) [t⁺]⁺ (−v⁺ − w^{n+}), η = 1 | x⁺ (Reactive Visual TPV), t⁺ | 96 |
| (91) | Learning gate | f(w) = 1 if w < 0.025; 0 otherwise | w | 96 |
| (92) | Reactive DV_C distance ON-channel | dt⁺_d/dt = −t⁺_d + 2v⁺_d [1 − f(s⁺_d) − f(s⁺_a) − f(v⁺_a)]⁺ | t⁺_d, v⁺_d, v⁺_a, s⁺_d, s⁺_a | 97 |
| (93) | Signal function | f(w) = 1 if w > 0; 0 otherwise | w | 97 |
| (94) | Reactive DV_C angle ON-channel | dt⁺_a/dt = −t⁺_a + 2v⁺_a [1 − f(s⁺_d) − f(s⁺_a)]⁺ | t⁺_a, v⁺_a, s⁺_d, s⁺_a | 97 |
| (95) | Planned DV_C distance ON-channel | ds⁺_d/dt = −s⁺_d + u⁺_d [1 − f(v⁺_a)]⁺ | s⁺_d, u⁺_d, v⁺_a | 98 |
| (96) | Planned DV_C angle ON-channel | ds⁺_a/dt = −s⁺_a + u⁺_a [1 − f(u⁺_d)]⁺ | s⁺_a, u⁺_a, u⁺_d | 98 |
| (97) | DV_S distance ON-channel | dx⁺_d/dt = −x⁺_d + t⁺_d + s⁺_d | x⁺_d, t⁺_d, s⁺_d | 98 |
| (98) | DV_S angle ON-channel | dx⁺_a/dt = −x⁺_a + t⁺_a + s⁺_a + Φ | x⁺_a, t⁺_a, s⁺_a, Φ (head-orienting burst) | 98 |
| (99) | DV_M distance ON-channel | dy⁺_d/dt = −y⁺_d + GO^p_d x⁺_d | y⁺_d, GO^p_d, x⁺_d | 99 |
| (100) | DV_M angle ON-channel | dy⁺_a/dt = −y⁺_a + GO^p_a x⁺_a | y⁺_a, GO^p_a, x⁺_a | 99 |
| (101) | Orienting GO_P | GO^p_a = f(t⁺_a) + f(s⁺_a) + GO^m_a | GO^p_a, GO^m_a (Head-Orienting Movement) | 99 |
| (102) | Gate with volitional input | f(ω) = 1 if ω > 0 and volitional gating is ON; 0 otherwise | ω | 99 |
| (103) | Approach GO_P | GO^p_d = (f(t⁺_d) + f(s⁺_d)) V^nearby G^speed_d | t⁺_d, s⁺_d, V^nearby, G^speed_d | 100 |
| (104) | Speed multiplier | G^speed_d = 2 if (Σ_{k=2}^{3} [t_k]⁺ − [t_1]⁺) > 0.25; 1 otherwise | t_k (Sensory-Drive Heterarchy), N = 3 | 100 |
| (105) | ERG | ERG = 1 − GO^p_d | ERG, GO^p_d | 100 |
| (106) | M-V mismatch ON-channel | du⁺_{d/a}/dt = −u⁺_{d/a} + p⁺_{d/a} w^{1+}_{d/a} − q⁺_{d/a} | u⁺, p⁺ (PPV_V), q⁺ (PPV_M), w^{1+} | 101 |
| (107) | VAM learning of w^{1+} | dw^{1+}/dt = η f(p⁺)(−u⁺ − w^{1+}), η = 0.001 | u⁺, p⁺, w^{1+} | 101 |
| (108) | Signal function | f(ω) = 1 if ω > 0; 0 otherwise | ω | 101 |
| (109) | NET_MV ON-channel | dr⁺_{d/a}/dt = −r⁺_{d/a} + q⁺_{d/a} − q⁻_{d/a} + 2u⁺_{d/a} | r⁺, q⁺, q⁻, u⁺ | 101 |
| (110) | S-MV mismatch ON-channel | ds⁺_{d/a}/dt = −s⁺_{d/a} + r̄⁺_{d/a} w^{2+}_{d/a} − z̄⁺_{d/a} [1 − GO^m_a]⁺ | s⁺, r̄⁺ (NET_MV, normalised), z̄⁺ (NET_S, normalised), w^{2+}, GO^m_a | 101 |
| (111) | Normalisation of NET_MV | r̄⁺ = (1 + r⁺)/2; r̄⁻ = (1 − r⁻)/2 | r̄, r | 102 |
| (112) | Normalisation of NET_S | z̄⁺ = (1 + z⁺)/2; z̄⁻ = (1 − z⁻)/2 | z̄, z | 102 |
| (113) | Shunting push-pull normalisation | dc/dt = −εc + (1 − c)(1 ± a) − c(1 ∓ a) | c, a, ε (no value printed) | 102 |
| (114) | Steady state of (113) | c = (1 ± a)/2 | c, a | 102 |
| (115) | VAM learning of w^{2+} | dw^{2+}/dt = η f(r⁺)(−s⁺ − w^{2+}), η = 0.001 | w^{2+}, r⁺, s⁺ | 102 |
| (116) | Reactive Visual TPV Storage ON-channel | dy⁺/dt = −A_1 y⁺ + (1 − y⁺)(5y⁺ + x⁺(GO^p_d onset)) − y⁺(5y⁻ + x⁻(GO^p_d onset)), A_1 = 0.001 | y⁺, y⁻, x⁺, x⁻, GO^p_d onset | 102 |
| (117) | NET_S ON-channel | dz⁺/dt = −z⁺ + y⁺ − x⁺ w^{3+} | z⁺, y⁺, x⁺, w^{3+} | 103 |
| (118) | Fast VAM learning of w^{3+} | dw^{3+}/dt = η f(x⁺)(GO^p_d onset)(−z⁺ − w^{3+}), η = 1 | w^{3+}, z⁺, x⁺, GO^p_d onset | 103 |
| (119) | Combined NET_S and S-MV ON-channel | dv⁺/dt = −v⁺ + 2z⁺ [1 − GO^m_a]⁺ + 2s⁺ | v⁺, z⁺, s⁺, GO^m_a | 103 |
| (120) | NET ON-channel | dt⁺/dt = −A_2 t⁺ + (1 − t⁺)(v⁺ + T) − t⁺(v⁻ + T) | t⁺, v⁺, v⁻, T = 1, A_2 (no value on these pages) | 103 |
| (121) | Normalisation of NET | t̄⁺ = (1 + t⁺)/2; t̄⁻ = (1 − t⁻)/2 | t̄, t | 104 |

Rows (88) to (121): 34 equation labels, one row each. Equation (87) is on p. 95, outside this segment.

## Parameters

| Symbol | Value | Units | Page | Where used |
|---|---|---|---|---|
| Arousal threshold | 0.15 | none | 96 | eq (88), A_m |
| η | 1 | none | 96 | eq (90), VAM learning of w^{n+} |
| η | 1 | none | 103 | eq (118), fast VAM learning of w^{3+} |
| Self-feedback factor 5 | 5 | none | 102 | eq (116), Reactive Visual TPV Storage |
| Gate threshold on w | 0.025 | none | 96 | eq (91); text: about 500 world distance units |
| Factor on v⁺ DV input | 2 | none | 97 to 98 | eqs (92), (94) |
| Factor on u⁺ in NET_MV | 2 | none | 101 | eq (109) |
| Factor on z⁺ and s⁺ | 2 | none | 103 | eq (119) |
| Speed threshold | 0.25 | none | 100 | eq (104) |
| Speed levels | 2 and 1 | none | 100 | eq (104), G^speed_d |
| N, drives | 3 | none | 100 | eq (104), sum over k = 2 to 3 less t_1 |
| V^nearby size ratio | 65% of 2D snapshot | fraction | 100 | eq (103); text: fixed by examining behaviour |
| η | 0.001 | none | 101 | eq (107), slow VAM for M-V |
| η | 0.001 | none | 102 | eq (115), slow VAM for S-MV |
| A_1 | 0.001 | none | 102 | eq (116), decay of Reactive Visual TPV Storage |
| T | 1 | none | 103 (eq 120); text on 104 | eq (120), tonic input |
| A_2 | not printed | none | 103 | eq (120); named but no value on these pages (A_2 = 1 appears in eq (58), p. 89) |
| ε | not printed | none | 102 | eq (113); no value on any content page |

Phi is stated to be much greater than 1 (p. 99). The text gives no numeric value.

## Figures and tables

No figures on pp. 96 to 109. The figures these pages cite are Figures 5, 10, 12, 14, 15, 17, 18 and 20, all on other pages (see the whole-document note's Pages to view). Figure 5 is cited on pp. 98 and 99 (Spatial Attention, Head-Orienting Movement, Visual Form and Motion System). Figures 15a and 20a/20b are sub-panels cited on pp. 98 and 97.

## Simulations

None on these pages. The simulation results are in Section 3, outside this segment.

## Claims, predictions, limits

- The DV, GO and ERG equations are said to produce approach-orient movement pairs, with planned approach completing before planned orienting.
- The NET module is said to learn body displacement by calibrating vestibular, motor and visual signals, and to zero the DV fields when calibrated.
- The text states the following limits. The volitional circuit is always on and is outside scope (p. 99). The ERG is an endogenous noise source with no noise model (p. 100). The motor integrators are heuristic counters (p. 104). The ERG random-body-approach option is not used in the simulations (p. 100).

## Relations

- Hull (1932, 1934): the speed increase near the goal (p. 100).
- Gaudiano and Grossberg (1991): cited for the volitional circuits and for the ERG as an endogenous noise source (pp. 99 and 100). The VAM rules on pp. 96 to 104 carry no citation to Gaudiano and Grossberg on these pages.
- Brown, Bullock and Grossberg (2004): volitional circuits, cited as modelled elsewhere (p. 99).
- Shunting push-pull normalisation (eqs 113, 114): the text attributes the form to the shunting competitive system, with no citation on these pages.

## Forward and backward references

- Eq (82), the Orienting GO_P offset gate, used on p. 97 for top-down learning. Defined in the earlier Appendix part; the whole-document note places it on p. 95. Not located in full_text in this pass.
- Eq (68), the Sensory-Drive Heterarchy, which eq (104) uses through [t_k]⁺. The whole-document note places it on p. 92. Not located in full_text in this pass.
- Eqs (76) and (77), the Planned DV_C and Planned DV fields, used in eqs (92) to (96). The whole-document note places them on p. 94. Not located in full_text in this pass.
- Eq (87), the mismatch arousal, used by eq (88). The whole-document note places it on p. 95.
- Section A8.1 (Top-down Readout Mismatch), cited on p. 97. Not on these pages.
- Section A3 (Spatial Attention) and Figure 5, cited for Phi on p. 98. Not on these pages.
- Section A4.5 (Vision or Motor Memory gated multipoles), the destination of the arousal burst on p. 96. Not on these pages.
- Later parts depend on these equations: the NET vector, which is encoded in the Motor Working Memory and Planning System (Figure 18), and the DV_M outflow, which the text says controls stance and gait.

## Page log

page_view: p. 96 — eq (88) arousal cell; A9 introduction; eqs (89), (90), (91); eta = 1; gate 0.025 with its text on about 500 units.
page_view: p. 97 — A9 continued (top-down readout, GO offset); A9.1 three competitive interactions; eqs (92), (93), (94).
page_view: p. 98 — eqs (95), (96); A9.2 start; eqs (97), (98) with Phi.
page_view: p. 99 — A9.2 continued (Phi >> 1); eqs (99), (100); A9.3 start; eqs (101), (102); volitional gating always on.
page_view: p. 100 — eqs (103), (104), (105); V^nearby 65%; speed levels 2 and 1 at 0.25; A10 start.
page_view: p. 101 — eqs (106), (107), (108), (109), (110); eta = 0.001; factor 2 on u⁺.
page_view: p. 102 — eqs (111) to (116); eta = 0.001 in (115); A_1 = 0.001 in (116); epsilon in (113) has no value.
page_view: p. 103 — eqs (117) to (120); eta = 1 in (118); factor 2 in (119); T = 1 in text; A_2 has no value in (120).
page_view: p. 104 — eq (121); A10.1 motor integrators; text only.
page_view: p. 105 — reference list, heading "References"; Baloch to Carpenter and Ross; bibliography only.
page_view: p. 106 — reference list, Carr to Gnadt and Grossberg 2005b and 2006 entries; bibliography only.
page_view: p. 107 — reference list, Gnadt 2006 to Grossberg, Mingolla and Viswanathan 2001; bibliography only.
page_view: p. 108 — reference list, Grossberg and Myers 2000 to Munn 1950; bibliography only.
page_view: p. 109 — reference list, O'Keefe to Zadeh 1965; bibliography only.

## Corrections against the whole-document note

- The note's row for (88) places it on p. 96. The image confirms eq (88) is at the top of p. 96, with the arousal paragraph below it.
- The note's threshold 0.15 for eq (88) is confirmed on p. 96.
- The note's rows (89) to (121) with factor 2 and factor 5 are confirmed on the images.
- Eq (119) prints factor 2 on z⁺ and s⁺, as the note says.

## Segment check

Counted: 34 numbered equations on pp. 96 to 104, (88) to (121), all with rows; (87) lies on p. 95, outside the segment. The parameter list was counted against the text layer and the p. 99 image; every parameter value on these pages has a row. Figures and figure references: 8 figure numbers cited on these pages. Pages 96 to 109 each have a page log line (14 lines). Pages 105 to 109 are the reference list.

Added: nothing to the equation or parameter tables. Figure 5 was missing from the figure list.

Checked against the text layer and the p. 99 image: eqs (89), (92), (104), (107), (110), (116), (119), (120), each term, sign, index and factor. Parameters 0.15, eta = 1, 0.025 (p. 96), eta = 0.001 in (107) and (115), A_1 = 0.001, factor 2 in (109) and (119), speed threshold 0.25 and levels 2 and 1, N = 3, V^nearby 65%. Figure and text claims: Phi >> 1 on p. 99 (confirmed on the image), V^nearby 65% on p. 100, volitional gating always on on p. 99.

Corrected (old to new):
- A9.1: "Each DV_C channel ... factor of 2 on its DV input" became "Eqs (92) and (94) ... factor of 2; eqs (95) and (96) have no factor 2; all four gated by f(w) of eq (93)". Eqs (95) and (96) have no factor 2 in the text layer.
- Parameters, T: "103 (text); eq (121) on p. 104" became "103 (eq 120); text on 104". Eq (121) does not use T.
- Figures: "Figures 10, 12, 14, 15, 17, 18 and 20" became "Figures 5, 10, 12, 14, 15, 17, 18 and 20", with Figure 5 cited on pp. 98 and 99.

Not verified in this segment: the claim that A_2 = 1 appears in eq (58), p. 89, and the forward references to eqs (68), (76), (77), (82) and (87), which lie on other pages.
