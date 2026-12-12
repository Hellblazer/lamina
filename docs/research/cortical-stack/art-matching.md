# ART matching in a two-area stack

This document explains the ART Matching Rule for two cortical areas. The higher area sends a top-down expectation. The lower area receives bottom-up input. We ask how the two meet in the lower area, what the theory says, and what our code does.

The document has eight parts. Section 1 gives the rule as Grossberg states it. Section 2 gives the two-layer form from ART 1 and maps it to the `cortical.match` package. Section 3 gives the laminar form across two areas and maps it to the layer kit. Section 4 covers the open contradiction C1. Section 5 lists what a two-area stack in lamina does not have yet. Section 6 works one example. Section 7 maps the two-area picture onto the classic ART diagram. Section 8 lists what we did not source. A glossary follows.

Each claim has one tag.

- Printed: the cited paper or printed equation says it.
- Measured: a run, benchmark or record says it. Nothing here is measured.
- Inferred: our reading of text or code, or our arithmetic.

Code links point to commit `3b991a6`, the HEAD of `develop` when this was written. Each paper is cited by its link. The paper text was read in the T3 index, and section 7 says where that was only partial.

![ART matching across two laminar areas: bottom-up, top-down, off-surround and reset paths](figures/art-matching.svg)

The figure shows both areas, layers 6, 4 and 2/3 in each, and the four path types. The reset path is a proposal. Lamina does not build it between areas.

## 1. The rule as Grossberg states it

Grossberg lists four properties of the ART Matching Rule. A cell gets bottom-up input and top-down input. The rule says what the cell does with each. (Printed; [Grossberg 1999, Consciousness and Cognition](https://doi.org/10.1006/ccog.1998.0372), and [Grossberg 1999, Spatial Vision](https://doi.org/10.1163/156856899x00102).)

1. Bottom-up activation. A cell becomes active when it gets a large enough bottom-up input.
2. Top-down priming. A cell becomes subthreshold active when it gets only a large top-down expectation. Subthreshold means below the level at which the cell sends output. Priming makes the cell react faster and harder to a later bottom-up input that matches the expectation. The top-down signal alone cannot make the cell send output.
3. Match. A cell becomes active when it gets large bottom-up and top-down input together.
4. Mismatch. A cell is suppressed when it gets a large bottom-up input but little or no top-down input.

Grossberg calls the top-down effect modulatory. A modulatory input changes how a cell responds to other input. It does not make the cell fire on its own. (Printed; [Grossberg 2021](https://doi.org/10.3389/fnsys.2021.650263).)

The 2021 paper states the same logic as counts of inputs. Two excitatory inputs at one cell beat one inhibitory input. One inhibitory input cancels one excitatory input. (Printed; [Grossberg 2021](https://doi.org/10.3389/fnsys.2021.650263).)

ART 1 has a separate rule for the same problem. It is the 2/3 rule. A cell in the first layer, F1, fires only when it gets input from two of three sources. The three sources are the bottom-up pattern, the top-down template, and a nonspecific attentional gain control channel. The bottom-up pattern excites the gain control channel. An active top-down template shuts that channel off. So a matched cell gets its two inputs from the bottom-up pattern and the template. (Printed; [Carpenter and Grossberg 1987](<https://doi.org/10.1016/S0734-189X(87)80014-2>), and the 1986 Grossberg word-recognition paper in T3, which states the same rule.)

Why top-down input must not drive cells alone.

Stable learning. Grossberg's account says top-down attention lets learning stay stable. (Printed; [Grossberg 1999, Spatial Vision](https://doi.org/10.1163/156856899x00102).) The 1986 paper in T3 says that the 2/3 rule prevents learned categories from being recoded again and again in response to input sequences. It credits Carpenter and Grossberg (1985) for this result. (Printed.) Our conclusion that learning stays stable only when top-down input cannot fire cells by itself is inferred from these two statements.

Priming and hallucination. If a top-down expectation could fire cells alone, the system would report what it expects even when the input does not contain it. We call that hallucination here. The word is ours, and the inference is ours. The printed rule gives top-down input the weaker role of priming. The 2016 reply in T3 says the matching rule lets top-down feedback produce suprathreshold responses when basal ganglia volitional input is added. (Printed; [Grossberg 2016](https://doi.org/10.1121/1.4946760).)

## 2. The two-layer form: ART 1 and the match package

ART 1 has two layers. F1 compares the input with the expectation. F2 holds the categories. (Printed; [Carpenter and Grossberg 1987](<https://doi.org/10.1016/S0734-189X(87)80014-2>).) The model has four parts that matter here.

- A bottom-up adaptive filter. Learned weights carry the input from F1 to F2.
- A top-down template. The winning F2 category sends its learned pattern back to F1.
- A match at F1. F1 keeps the part of the input that the template supports.
- An orienting subsystem. It compares the match with vigilance, a number between 0 and 1 that sets how close a match must be. When the match is too weak, it sends a reset. (Printed; [Grossberg 2013](https://doi.org/10.1016/j.neunet.2012.09.017), Section 14.2; the reset rule is also stated in the ART 1 and ARTMAP text in T3.)

After a reset, the active category is shut for this trial, and the system searches for another one. (Printed; the same review.)

The match package in lamina implements this form for the KG14 chunk field. It is not a laminar form. The mapping is below. Every row cites the class and line at HEAD.

| ART 1 part | Lamina | Code at HEAD |
| --- | --- | --- |
| F1, the input layer | The item pattern `x` | [`MatchReset.step`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L235) takes `x` |
| F2, the category layer | Chunk cells `c_j`; the winner `J*` is the largest | [`MatchReset.java#L26-L28`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L26-L28) |
| Bottom-up adaptive filter | Learned chunk-to-item weights `W_iJ` (KG14 eq 12) | [`MatchReset` constructor](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L131) takes the weights |
| Top-down template | `V_i = W_iJ* / sum_k W_kJ*` | [`MatchReset.java#L29`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L29) |
| Match at F1 | `X_i = min(xh_i, H V_i + (1 - H))`, `m = sum_i X_i` | [`MatchReset.java#L29-L33`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L29-L33) |
| 2/3 rule | Cited in the comment as eqs 4 to 6 of ART 1 | [`MatchReset.java#L30`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L30) |
| Vigilance `rho` | The only printed constant in the match package | [`MatchParams.java#L5`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/MatchParams.java#L5) and [`#L9`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/MatchParams.java#L9) |
| Orienting node | Drive `psi s [rho - m]+`, with time constant `tau_a` | [`MatchReset.java#L258`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L258); printed and engineered parts at [`#L36-L37`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L36-L37) |
| Reset | Reset gates `R_J` charged by the orienting node | [`MatchReset.java#L41`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L41) |
| Search | Trials in which the list moves to another chunk | [`SearchLearner.presentList`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/SearchLearner.java#L173) |
| Commitment (not in ART 1) | Uncommitted nodes and their weight law | [`Commitment.java#L55`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/Commitment.java#L55) |

Three things in the table need care.

The code's match uses a continuous form of the printed 2/3 rule. The comment marks the change from `X = I` to `X = I and V` as engineered. The printed rule is binary. (Read at HEAD, the comment at lines 29 to 33.)

The orienting node's time constant and its drive `psi s [rho - m]+` are engineered beyond the printed algebraic drive. The comment says so. (Read at HEAD, lines 36 to 37.)

The orienting node is a single node on the KG14 chunk field. It is not a layer in any cortical area. `MatchReset.step` reads state arrays that the circuit has already written. (Read at HEAD.)

## 3. The laminar form across two areas

Grossberg's laminar version places the match in cortex. The route runs from the higher area's layer 6 to the lower area's layer 6. The lower area's layer 6 then sends an on-centre off-surround signal to its layer 4. Grossberg calls this folded feedback. (Printed; [Grossberg 1999, Spatial Vision](https://doi.org/10.1163/156856899x00102), and [Grossberg 2003](https://doi.org/10.1177/1534582303002001003).)

The 2021 paper gives the full route. Top-down signals leave layer 6 of the higher area. They reach layer 1 of the lower area and the apical dendrites of layer 5 cells. Those cells project to layer 6 of the lower area. Layer 6 then sends the folded signal to layer 4 through the on-centre off-surround. (Printed; [Grossberg 2021](https://doi.org/10.3389/fnsys.2021.650263).) The README's section 1.2 records the layer 5 relay as a separate printed role.

Why the on-centre is modulatory. The on-centre excitation from layer 6 to layer 4 is weak. The overlapping and broader off-surround inhibits it down to a modulatory level. So layer 4 gets priming, not drive, from layer 6. (Printed; [Grossberg and Raizada 2000](<https://doi.org/10.1016/s0042-6989(99)00229-1>), and [Raizada and Grossberg 2003](https://doi.org/10.1093/cercor/13.1.100). The text of the 2003 paper that we read was the technical report it merges, as [sources.md](../laminar/sources.md) records.)

Balance. A chapter in T3 says that excitation and inhibition in the layer 6 to layer 4 on-centre need to be roughly balanced. The same chapter says that this balance is why LGN input must be able to drive layer 4 directly. (Printed; the chapter in T3 is named `07_Ch05_Learning_to_Attend_Recognize_Predict`. T3 gives no author or date for it.)

The kit. The table gives each term and its place in lamina. Equation numbers are the ones the code cites. For the LAMINART terms they follow the 2001 LAMINART paper, [Raizada and Grossberg 2001](https://doi.org/10.1080/13506280143000070), as [layer-roles.md](../laminar/layer-roles.md) also states.

| Term | Where in the kit | Code at HEAD |
| --- | --- | --- |
| Layer role with a modulatory term (`Modulatory` gated by `H(x)` of the cell's own state, cARTWORD eq 13) | `Layer6` | [`Layer6.java#L36`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/layer/Layer6.java#L36); the H(x) term at [`#L72`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/layer/Layer6.java#L72); the record at [`pathway/Modulatory.java#L12`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/pathway/Modulatory.java#L12) |
| Layer 4 role: drives and one off-surround, no modulatory term | `Layer4` | [`Layer4.java#L16`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/layer/Layer4.java#L16) (no modulatory term); constructor at [`#L33`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/layer/Layer4.java#L33) |
| Layer 2/3 role: drives and inhibition, no surround | `Layer23` | [`Layer23.java#L16`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/layer/Layer23.java#L16) |
| Closed-form equilibrium layer (K55); LAMINART uses it for layers 6 and 4 | `EquilibriumLayer` | [`EquilibriumLayer.java#L35`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/layer/EquilibriumLayer.java#L35) |
| Pathways between two areas, as data; no step of its own | `Projection` | [`Projection.java#L19`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/module/Projection.java#L19) |
| Top-down from higher layer 6 to lower layer 6 (`V21`, eq 14, p. 23) | LAMINART | [`V21` at #L46](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L46); term at [`#L225`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L225); projection at [`#L251`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L251) |
| On-centre from layer 6 `x` to layer 4: `eta+ x` (eq 17, p. 24) | LAMINART | [`ETA_PLUS` at #L51](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L51); drive at [`#L232`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L232) |
| Layer 4 equation `y = (P - Q)/(1 + P + Q)`, with `P = C + eta+ x` (eq 18) | LAMINART | [`LaminartCircuit.java#L231`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L231) |
| Off-surround `Q = f(sum W+ m)`, a Hill term with `MU` (eq 16, p. 23) | Layer 4 `y` in LAMINART | [`MU` at #L48](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L48); `layer4y` at [`#L277-L278`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L277-L278) |
| Layer 4 interneuron `m`, driven by layer 6 through `eta-` (eq 19, p. 24) | LAMINART | [`ETA_MINUS` at #L52](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L52); `layer4m` at [`#L264-L266`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L264-L266) |
| `W+` applied to `m` | LAMINART | [`LaminartCircuit.java#L305`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L305) |

The kit has no modulatory term on layer 4. The LAMINART build does not use the kit's `Layer6` or `Layer4` roles for layers 6 and 4 of this pair. It uses `EquilibriumLayer` with explicit terms. (Read at HEAD.) So the layer 6 to layer 4 pair in LAMINART is not the `Layer4` role. Whether a modulatory term should go into the role is [roadmap item 4](ROADMAP.md#item-4), and it depends on [item 1](ROADMAP.md#item-1), the C1 sweep.

## 4. The open contradiction C1

C1 asks whether layer 6 drives layer 4 or only modulates it. The full record is in [README section 1.3](README.md#13-the-layer-6-to-layer-4-term-contradiction-c1). The sweep that would settle it is [ROADMAP item 1](ROADMAP.md#item-1). The bead is lamina-ehg. The equation source is [Raizada and Grossberg 2001](https://doi.org/10.1080/13506280143000070), as the README now states. [layer-roles.md](../laminar/layer-roles.md) and [sources.md](../laminar/sources.md) agree.

The form. The code gives the layer 4 equation as eq 18 ([`LaminartCircuit.java#L231`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L231)). With `P = C + eta+ x` and `Q = f(S)`:

y = (P - Q) / (1 + P + Q)

The terms are these. `x` is the layer 6 on-centre input. `C` is the LGN drive. `eta+` is 2.1 (eq 17, p. 24). `S = sum W+ m` runs over `m`, the layer 4 interneuron. `m` is driven by layer 6 through `eta-` (eq 19; [`#L264-L266`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L264-L266)). The function `f` is a Hill term, `f(S) = MU S^n / (nu^n + S^n)`, with MU = 2, n = 6 and nu = 1.1 (eq 16, p. 23; [`#L47-L49`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L47-L49) and [`#L206`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L206)). So f(1.1) = 1, and f never exceeds 2.

The sign test. Set `C` to zero. Then

y = (eta+ x - f(S)) / (1 + eta+ x + f(S))

The sign of y is the sign of `eta+ x - f(S)`. If `eta+ x` is at most `f(S)`, layer 4 stays at or below zero. That is the modulatory reading. If `eta+ x` is larger than `f(S)`, layer 4 rises. That is the driving reading. Because `x` and `S` are state variables, the test is a sweep over the states the circuit reaches, as ROADMAP item 1 states. (Printed form and derived algebra. That the sweep decides C1 is inferred.)

## 5. What a two-area stack does not have yet

The stack lacks two things. Both are in the roadmap only in part.

The first is an orienting or reset signal between laminar areas. No code path carries a mismatch from one area to the next. `CorticalModule`, `AreaPair` and `Projection` carry state and terms. `Projection` has no step at all. (Read at HEAD; see [`Projection.java#L19`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/module/Projection.java#L19).) The one orienting node is `MatchReset`. It belongs to the KG14 chunk field and is not a laminar area. [Roadmap item 8](ROADMAP.md#item-8) is the nearest item. It is a gate-on-activity reset term. It depends on items 6 and 7.

The second is vigilance in the laminar form. Vigilance is a parameter only in the match package. (Read at HEAD: `grep` for vigilance finds it only under `cortical/match/`.) LAMINART has no vigilance. The roadmap has no item that gives the laminar form a vigilance. We infer that from reading items 1 to 16 in [ROADMAP.md](ROADMAP.md). Item 8 is the place where such a parameter would go, if the team chooses to add one.

## 6. A worked example

We use the form in section 4, with `C` as the bottom-up input, `eta+ = 2.1`, and `f(S) = 2 S^6 / (1.1^6 + S^6)`. The values of `f` are our arithmetic (inferred). The numbers show the shape of the rule. They are not a simulation.

| Cell | C | x | S | f(S) | y |
| --- | --- | --- | --- | --- | --- |
| A: matched, input and expectation agree | 1.0 | 0.5 | 0.5 | 0.017 | 0.66 |
| N: input only, no expectation (control) | 1.0 | 0 | 0.5 | 0.017 | 0.49 |
| B: mismatched, input the expectation does not cover | 1.0 | 0 | 1.2 | 1.255 | -0.08 |
| T: expectation only, weak off-surround | 0 | 0.5 | 0.5 | 0.017 | 0.50 |
| T2: expectation only, strong off-surround | 0 | 0.5 | 1.2 | 1.255 | -0.06 |

The arithmetic uses `P = C + eta+ x` and `y = (P - f(S)) / (1 + P + f(S))`. Row A: P = 2.05, so y = 2.033 / 3.067 = 0.66. Row N: P = 1, so y = 0.983 / 2.017 = 0.49. Row B: P = 1, so y = -0.255 / 3.255 = -0.08. Row T: P = 1.05, so y = 1.033 / 2.067 = 0.50. Row T2: P = 1.05, so y = -0.205 / 3.305 = -0.06.

Read the rows this way. The matched cell A rises above the control N. The expectation adds through the on-centre. The mismatched cell B goes negative, because its off-surround is strong and it has no expectation. We did not check whether the code clips layer 4 at zero, so a negative value here is the equation's value only. Rows T and T2 use the same expectation with two off-surround strengths. In row T, `eta+ x = 1.05` is larger than `f(0.5) = 0.017`, so the expectation alone drives layer 4 above zero. That is the driving reading. In row T2, `f(1.2) = 1.255` is larger than `1.05`, so the sign is negative. That is the modulatory reading. The two rows show the C1 sign test on one expectation.

The reset uses the ART 1 rule as the match package states it (`MatchReset.java#L36-L37`). Take `rho = 0.8` and `|I| = 10`. A matched input has `|X| = 9`. Then `rho|I| - |X| = 8 - 9 = -1`, so there is no reset and learning goes on. A mismatched input has `|X| = 5`. Then `8 - 5 = 3`, which is above zero, so the orienting node fires and the search begins (inferred arithmetic from the printed rule).

## 7. Mapping to the classic ART diagram

Figure 1 of Carpenter and Grossberg 1987 is the classic ART 1 diagram. Its caption describes two stages, F1 and F2, with adaptive pathways between them. It says that gain control lets F1 tell bottom-up input from a top-down template, and that the orienting subsystem resets F2 when F1 mismatches. The T3 copy is a 2003 reprint of the paper. (Printed; [Carpenter and Grossberg 1987](<https://doi.org/10.1016/S0734-189X(87)80014-2>).)

![Classic ART 1 beside lamina's two-area circuit, with the four matching panels](figures/art-matching-classic.svg)

The left side is ART 1, redrawn by us from that caption and from the text of the other papers below. It is not a copy of the figure. The right side is our two-area circuit from section 3. The numbers join the parts. 1 is F1 and layer 4. 2 is F2 and the higher area's layer 6. 3 is the bottom-up filter and the drive into layer 4. 4 is the template and the V21 path. 5 is gain control and the off-surround. 6 is the orienting subsystem and the node that is not built between areas. The bottom panels give the four properties of the matching rule. Each panel carries its section 6 values.

T3 has no figure with four labelled panels (a) to (d) that we could find. We drew the panels from the texts of these figures:

- Grossberg 1999, Spatial Vision (Figure 2C): the on-centre off-surround that realizes the four properties. (Printed; [Grossberg 1999](https://doi.org/10.1163/156856899x00102).)
- Carpenter and Grossberg 1987, ART 1: the 2/3 rule in section 7 of the paper, with the text pointing to Fig. 5a to 5c. The figure's caption is not indexed. (Printed.)
- Grossberg 1986, word recognition (Figure 4, panels a to c): one realization of the 2/3 rule. (Printed; T3 gives no DOI.)
- Grossberg 2005, Linking Attention to Learning (Figure 107.1, panels A to C): the top-down on-centre off-surround. (Printed; T3 gives no DOI.)
- Grossberg 2001, Linking the laminar circuits of visual cortex (Figure 1C): pathway 1 is mismatch and pathway 2 is match. (Printed; T3 gives no DOI.)
- Grossberg 2021 (Figure 6): the layer 6 to layer 4 route. (Printed; [Grossberg 2021](https://doi.org/10.3389/fnsys.2021.650263).)

We did not find a figure from the 2003 or 2013 papers with the four panels. T3 has the 2003 reprint of ART 1 and a 2012 record of the ART review. The 2012 record carries the folded-feedback figure as its Fig. 5. (Printed; the 2013 review is linked in section 2.)

The table maps each classic element to our circuit. Status is what the code does at HEAD. An inferred correspondence is marked as inferred.

| Classic element | Role in ART 1 | Laminar counterpart (area, layer, path) | Kit or code (pinned) | Status |
| --- | --- | --- | --- | --- |
| F1 | Input layer. The 2/3 rule decides which F1 cells fire. | Lower area, layer 4 `y`. The drive `C` and the layer 6 on-centre meet here (inferred). | [`LaminartCircuit.java#L231`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L231), eq 18 | Partial. Eq 18 is a sum, not a 2/3 rule. |
| F2 | Category layer. One winner codes the input. | Higher area, layer 6, as the source of the template (inferred). | [`MatchReset.java#L26-L28`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L26-L28) (KG14 chunk cells) | Partial. Built on the KG14 field, not in a laminar area. |
| Bottom-up adaptive filter | Learned weights from F1 to F2. | Drive `C` into layer 4 (inferred). It is fixed in section 4, not learned. | [`MatchReset` constructor](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L131) (`W_iJ`, learned) | Partial. Learned on KG14. Fixed in the laminar form. |
| Top-down template or expectation | Learned pattern from the winner, sent back to F1. | Higher layer 6 to lower layer 6 (`V21`, eq 14, p. 23). Grossberg's route runs through layer 1 and layer 5 (Printed; [Grossberg 2021](https://doi.org/10.3389/fnsys.2021.650263), Figure 6). | [`LaminartCircuit.java#L225`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L225) and [`#L251`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L251) | Built as a kit term. The layer 1 and layer 5 route is not built. |
| Attentional gain control (the 2/3 rule's nonspecific input) | Nonspecific excitation to F1. The template shuts it off. | No printed counterpart in the texts we read. Our candidate is the layer 6 to layer 4 off-surround, a nonspecific inhibitory term (inferred). | None | Not built as its own term. The candidate off-surround is built. |
| Off-surround | Inhibits F1 cells that get no template. | Layer 6 to layer 4 on-centre off-surround, `Q = f(S)` (Printed; [Grossberg 2021](https://doi.org/10.3389/fnsys.2021.650263), Figure 6). | [`LaminartCircuit.java#L48`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L48) (MU), [`#L206`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L206) (Hill), [`#L277-L278`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/laminart/LaminartCircuit.java#L277-L278) | Built in LAMINART. |
| Orienting subsystem A | Compares the match with vigilance. Sends the reset. | None between areas (inferred). | [`MatchReset.java#L36-L37`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L36-L37) (KG14 only) | Not built between areas. Built on KG14. |
| Vigilance `rho` | A threshold on the match. | None in the laminar form (section 5). | [`MatchParams.java#L5`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/MatchParams.java#L5) | Built in the match package only. |
| Reset of F2 | Inhibits the active category until the input is off. | None between areas. Roadmap item 8 is the nearest (section 5). | [`MatchReset.java#L41`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/MatchReset.java#L41) | Not built between areas. Built on KG14. |
| Search | After a reset, the list moves to another category. | None in the laminar form. | [`SearchLearner.presentList`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/SearchLearner.java#L173) | Built on KG14 only. |
| Learning in the resonant state | Weights change when the match holds. | None in the laminar form (inferred). | [`Commitment.java#L55`](https://github.com/Hellblazer/lamina/blob/3b991a6bcbf84e1dd2cacf2c29c7aed1006a68e2/src/main/java/com/hellblazer/lamina/cortical/match/Commitment.java#L55) | Partial. KG14 only. |

Two correspondences are printed. The layer 6 to layer 4 on-centre off-surround realizes the matching rule, and its on-centre is modulatory (Printed; [Grossberg 2021](https://doi.org/10.3389/fnsys.2021.650263), Figure 6). The top-down route from a higher layer 6 reaches a lower area through layer 1 and layer 5 (same figure). We did not find a printed statement that the 2/3 rule is the layer 6 to layer 4 balance, or that gain control is the off-surround. The rows for those two are inferred.

The RDR-102 result is the check on the 2/3 rule that the table cannot show. In the list-store study, the top-down term was left out of learning, as the classic rule requires. When the term was put back during store, the learned rows changed by 2.7 to 3.5 times the largest tap. Exact replay fell from 80 of 80 to 0 of 80 (seeds 11 to 18). (Measured; [list-store-recall README, top-down section](../../list-store-recall/README.md#eq-3s-top-down-term-during-learning-rdr-102-critical-assumption-14).) The study's own reading is that the term at full strength raised layer 4, and that each item's row then grew to about the same level. A separate run does not isolate that reading. In the classic diagram, a top-down term that drives cells without bottom-up input is the 2/3 rule being violated. That comparison is ours (inferred).

## 8. What is not sourced or not checked

We did not run any code. We did not run any test. The numbers in section 6 are arithmetic.

The figure images are not indexed in T3. The captions and figure numbers in section 7 come from text in T3. We did not see the figures themselves.

The four-panel figure is not in T3 as a captioned figure. Section 7 says which texts the panels were drawn from.

The 1986, 2001 and 2005 papers and the 2012 review have no DOI in T3, so section 7 cites them by their T3 titles.

Classic ART's equations for a laminar orienting node are not checked here. [resonance.md](../laminar/resonance.md#art-and-the-match) says the same.

The word hallucination is ours. The inference that learning stays stable only without top-down drive is ours.

The sign test in the code (`eta+ x` against `f(S)`) is not run. [ROADMAP.md item 1](ROADMAP.md#item-1) lists the sweep.

The 2003 Raizada and Grossberg text that we read was the technical report that the 2003 paper merges, as [sources.md](../laminar/sources.md) records.

The 1986 Grossberg paper on word recognition has no DOI and no journal in T3. We cite it by its T3 title and year.

The chapter `07_Ch05_Learning_to_Attend_Recognize_Predict` has no author or date in T3.


## Glossary

Area: a region of cortex. Here each area has layers 6, 4 and 2/3.

Higher area and lower area: the higher area sends top-down expectation. The lower area receives bottom-up input.

Layer: a band of cells across the depth of cortex. Layers 6, 4 and 2/3 are used here.

Bottom-up input: a signal from the lower area toward the higher area.

Top-down expectation: a signal from the higher area toward the lower area. It holds the pattern the higher area expects.

Subthreshold: below the level at which a cell sends output.

Priming: a subthreshold rise in activity that changes how a cell responds to later input.

Modulatory: changes how a cell responds to other input, without making it fire alone.

On-centre off-surround: an excitatory centre with an inhibitory surround.

Match: a cell gets large bottom-up and top-down input together.

Mismatch: a cell gets large bottom-up input and little top-down input.

Reset: removes the active category after a mismatch.

Orienting node: a unit that compares the match with vigilance and sends a reset when the match is too weak.

Vigilance (rho): a number from 0 to 1. A match below it causes a reset.

F1 and F2: the input layer and the category layer of ART 1.

Template: the learned top-down pattern of one category.

2/3 rule: a cell in F1 fires only when it gets input from two of three sources.

Folded feedback: layer 6 of a lower area sends its signal to layer 4 through the on-centre off-surround, so feedback enters the feed-forward flow.

Hill term: a term `h(w) = w^n / (h2 + w^n)`. It rises from zero and levels off. Lamina's off-surround uses n = 6 and h2 = 1.1^6.

Chunk: in lamina, a learned unit that stands for a group of items in a list.

Kit: lamina's package of reusable cortical parts.

Engineered: a choice in lamina's code that the printed paper does not state.

Printed, Measured, Inferred: the three tags used in section 0.

C1: the open contradiction over whether layer 6 drives or only modulates layer 4.

## Sources

Papers cited, with the link used in the text:

- [Carpenter and Grossberg 1987, ART 1](<https://doi.org/10.1016/S0734-189X(87)80014-2>)
- [Grossberg 1999, Spatial Vision](https://doi.org/10.1163/156856899x00102)
- [Grossberg 1999, Consciousness and Cognition](https://doi.org/10.1006/ccog.1998.0372)
- [Grossberg 2003, Behavioral and Cognitive Neuroscience Reviews](https://doi.org/10.1177/1534582303002001003)
- [Grossberg 2013, Adaptive Resonance Theory](https://doi.org/10.1016/j.neunet.2012.09.017)
- [Grossberg 2016, reply to Magnuson 2015](https://doi.org/10.1121/1.4946760)
- [Grossberg 2021, A Canonical Laminar Neocortical Circuit](https://doi.org/10.3389/fnsys.2021.650263)
- [Grossberg and Raizada 2000, Vision Research](<https://doi.org/10.1016/s0042-6989(99)00229-1>)
- [Raizada and Grossberg 2001, Visual Cognition (LAMINART)](https://doi.org/10.1080/13506280143000070)
- [Raizada and Grossberg 2003, Cerebral Cortex](https://doi.org/10.1093/cercor/13.1.100)

The repo documents used: [README](README.md), [resonance.md](../laminar/resonance.md), [layer-roles.md](../laminar/layer-roles.md), [sources.md](../laminar/sources.md), and the [canonical-module figure](figures/canonical-module.svg) for the figure style.
