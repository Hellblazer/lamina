# 1.12.399 segment 2 of 6: "The adaptive self-organization of serial order in behavior" (Grossberg)

## Scope

PDF pages 19 to 36 (printed pages 205 to 222). Every page was rendered at 130 dpi and read; the equation pages (26, 29, 34) were also rendered at 200 dpi. No page is bibliography. The segment has no references list, and the bibliography pages of the document are outside it.

Section headings as printed:
- VI. Sensory Expectancies, Motor Synergies, and Temporal Order Information (p. 208)
- VI.A Sensory Expectancies (p. 208)
- VI.B Motor Synergies (p. 209)
- VI.C Temporal Order Information over Item Representations (p. 209)
- VII. Ritualistic Learning of Serial Behavior: Avalanches (p. 210)
- VIII. Decoupling Order and Rhythm: Nonspecific Arousal as a Velocity Command (p. 213)
- IX. Reaction Time and Performance Speed-Up (p. 214)
- X. Hierarchical Chunking and the Learning of Serial Order (p. 216)
- XI. Self-Organization of Plans: The Goal Paradox (p. 217)
- XII. Temporal Order Information in LTM (p. 220)
- XIII. Read-Out and Self-Inhibition of Ordered STM Traces (p. 220)
- XIV. The Problem of STM-LTM Order Reversal (p. 222)

The segment opens mid-section (p. 205 to 206). It continues the outstar material, whose section heading (Section V) is on a page outside this segment.

What this part does: it takes the outstar, the minimal network that learns a spatial pattern, and builds from it the avalanche, a chain of outstars that learns and performs a sequence. It then adds a nonspecific arousal source that sets performance rate, and sets out the problems that the later sections must solve: how the chain of nodes and the arousal source self-organize (X, XI), how order is stored in LTM (XII, XIII), and how STM-LTM order reversal arises (XIV). Most of the segment is verbal argument with schematic figures. The only quantitative content is the outstar factorization property and the reaction time expression of Section IX.

## Content by section

- Outstar, pp. 205-207 (continuing from the outstar section before this segment). Figure 6.3 shows the minimal associative network: a conditioned stimulus activates a command node v_0, whose sampling signals E_0i gate LTM traces z_0i at synaptic knobs S_0i that abut the sampled nodes v_i. The sampled pattern is the vector theta of constant relative input sizes (reflectances). The text states that the outstar learns theta, and that its LTM ratios Z_i are drawn monotonically toward theta_i whatever the oscillation of the inputs. Grossberg calls this factorization: the fluctuating input energy sets the learning rate, and the invariant pattern sets what is learned. Figure 6.4 is a schematic of monotonic learning curves under oscillating A-then-B inputs. The text reads Z_i as stimulus sampling probabilities and ties this to stimulus sampling theory (Neimark & Estes, 1967). Performance signals may be any nonnegative continuous function of time without losing the stored pattern, provided the pattern weights are read out synchronously.
- Vector input and time-varying patterns, pp. 207-208. A continuous event series is a vector input J(t) (Eq. 17). The weights theta(t) are continuous and vary through time. The LTM traces then learn a weighted average of the patterns registered while the sampling signal is on. The author poses this as the question of how each pattern can be encoded rather than their average, and answers it in Section VII.
- VI and subsections, pp. 208-209. Three applications of outstar learning. VI.A (sensory expectancies): the pattern read out by v_0 is a time average of the patterns it sampled, so the expectancy need not equal any one of them (cites Section XXV). VI.B (motor synergies): a command node can learn fixed relative contraction rates across motor cells. Learned synergies can be run at different synchronous rates, which the author takes as factorization of pattern and velocity. Cites Kelso, Southard & Goodman (1979) and Soechting & Laquaniti (1981). VI.C (temporal order as spatial pattern): a sequence of item activations leaves a spatial STM pattern that encodes order, so an outstar can learn it. Cites Section XXXII for speech.
- VII, avalanche, pp. 210-211. A sampling pulse travels a long axon and excites serially arranged outstar bouquets (Figure 6.5, schematic). Each bouquet is one outstar that encodes one spatial slice theta(k) of the movie J(t), and performance replays the slices in order. The author says the simple avalanche has several disadvantages and names two: performance is temporally ritualistic (it cannot be modulated once started) and spatially ritualistic (motor patterns lack sensory referents). The chain's lack of prewiring is raised later, in Section X (p. 216).
- VIII, arousal as velocity command, pp. 212-214. A node v_1^(3) supplies nonspecific arousal to each node of the avalanche, so that a node fires only on simultaneous input from the chain and from v_1^(3) (Figure 6.6, schematic). Varying the arousal varies performance velocity, and the network becomes a context-modulated avalanche. The author argues for a shunting rule over an additive one, because zero arousal gates the signal to zero without precise tuning of relative sizes.
- IX, reaction time, pp. 214-216. Equation 22 gives the activation of v_{i+1}^(2) by the performance signal B_i and the shunting arousal S. Equation 23 gives the reaction time as (1/A) ln(UV / (UV - A Gamma)), which decreases in U and V. Learning that increases a gating LTM trace is equivalent to increasing S, so it speeds performance. Cites Fitts & Posner (1967) and Welford (1968) for speed-up. The author notes that Anderson (1982) and MacKay (1982) explain the power law of practice with the same neural ideas.
- X, chunking, pp. 216-217. Summary of the avalanche theory in three points. The chain links v_i^(2) to v_{i+1}^(2) are not pre-wired, so the author asks how the chain and the arousal node can self-organize. The answer given is that sampling-node sets, their order, and the arousal attachment are all learned, not innate.
- XI, goal paradox, pp. 217-219. Maze learning (Figure 6.7, schematic): the goal always occurs last on learning trials, yet performance begins with the goal representation. The paradox (cited as Grossberg, 1978e) is resolved by two stages. First a plan node is chunked bottom-up from the sequence of item representations. Then the plan learns, top-down, which item representations activated it (Figure 6.8, schematic). Every subsequence may encode its own plan node. The section closes with open questions on stability of the feedback loop between item and plan fields.
- XII, temporal order in LTM, p. 220. Two versions of the problem depend on whether the command node is excited before or after the last list item. The author considers only the first here and defers the second to Section XXXIV, which needs competitive STM interactions (Section XVII). Ordered associations are learned with Equations 6 and 7 (STM and LTM laws, defined earlier; see Forward and backward references). The author says this overcomes instability in Estes (1972) and that Murdock (1979) cannot yet explain the bowed and skewed cumulative error curve in serial verbal learning.
- XIII, read-out and self-inhibition, pp. 220-222. The desired LTM outcome is a decreasing chain z_11 > z_12 > ... > z_1m (Eq. 24, Figure 6.9a, schematic). The STM pattern read out is then a primacy gradient, x_1^(2) > ... > x_m^(2) (Eq. 25). Figure 6.9b is a schematic of an STM recency gradient sampled multiplicatively and stored additively. Figure 6.10 (schematic) adds output-contingent self-inhibition of each item node, which prevents perseveration. Cites Grossberg (1978a, 1978e) and Rumelhart & Norman (1982).
- XIV, STM-LTM order reversal, pp. 222 (first paragraph only on this page). Each item node is excited by a fixed amount when its item is presented, and the STM traces decay or compete, so the learned LTM chain can come out reversed. Full treatment deferred to Section XXXIV, which generalises the STM properties.

## Architecture and mechanisms

- Outstar: command node v_0 with sampling signals E_0i, synaptic knobs S_0i, LTM traces z_0i, and sampled nodes v_i with STM traces x_i (pp. 205-206, Figure 6.3).
- Factorization of pattern and energy; LTM ratios Z_i = z_0i (sum_k z_0k)^-1 (p. 207).
- Avalanche: a sampling source v_1^(2) on a long axon, serial outstar bouquets converging on the field F^(1) (p. 211, Figure 6.5).
- Context-modulated avalanche: nonspecific arousal node v_1^(3) gating each v_i^(2) by shunting (pp. 213-214, Figures 6.6a, 6.6b). Shunting arousal S multiplies the performance signal B_i (Eq. 22, p. 215).
- Performance-speed mechanism: a threshold Gamma on STM traces x_{i+1}^(2), with reaction time given by Eq. 23 (p. 215).
- Chunking: bottom-up learning of plan nodes F^(3) from item nodes F^(2) (pp. 217-218, Figure 6.8a); top-down expectancy learning from plan to items (Figure 6.8b).
- Order-reversal control: LTM chain z_1i gating STM read-out, with output-contingent self-inhibition of each item node (pp. 220-222, Figures 6.9, 6.10).
- Nonspecific rehearsal wave and output threshold (Figure 6.10, schematic, p. 222).

## Equations

Equation rows. "Unnumbered" means no label is printed on the page.

| Label as printed | What it defines | Equation transcribed from the image | Variables | PDF page |
|---|---|---|---|---|
| (14) | Fixed relative input size, reflectance decomposition | I_i(t) = theta_i I(t) | theta_i constant relative input size; I(t) total sampled input | 20 (p. 206) |
| unnumbered | Normalisation convention for theta and total input | sum_{i=1}^{n} theta_i = 1; I(t) = sum_{i=1}^{n} I_i(t) | theta_i; I_i(t) | 20 (p. 206) |
| unnumbered | Pattern-weight vector | theta = (theta_1, theta_2, ..., theta_n) | theta | 20 (p. 206) |
| unnumbered | LTM ratio under factorization | Z_i = z_0i (sum_{k=1}^{n} z_0k)^(-1) | Z_i stimulus sampling probability; z_0i LTM trace; sum over k | 21 (p. 207) |
| (17) | Event series as vector input | J(t) = (I_1(t), I_2(t), ..., I_n(t)), t >= 0 | I_i(t) nonnegative continuous input | 21 (p. 207) |
| unnumbered | Relative pattern weight of a time-varying input | theta_i(t) = I_i(t) [sum_{k=1}^{n} I_k(t)] | theta_i(t); I_i(t) | 21 (p. 207). The exponent is not legible at 130 dpi; the p. 212 display gives it as -1. |
| (19) | Vector of time-varying pattern weights | theta(t) = (theta_1(t), theta_2(t), ..., theta_n(t)) | theta(t) | 22 (p. 208) |
| unnumbered | Same relative weight, repeated, with the -1 exponent | theta_i(t) = I_i(t) [sum_{k=1}^{n} I_k(t)]^(-1) | as above | 26 (p. 212) |
| unnumbered | Sampling of theta at intervals xi | theta_i(0), theta_i(xi), theta_i(2 xi), theta_i(3 xi), ... | xi sampling interval | 26 (p. 212) |
| (21) | Spatial pattern at sampling time k xi | theta^(k) = (theta_1(k xi), theta_2(k xi), ..., theta_n(k xi)) | theta^(k); k integer; xi | 26 (p. 212) |
| (22) | Activation of node v_{i+1}^(2) by performance signal B_i and shunting arousal S | d/dt x_{i+1}^(2) = -A x_{i+1}^(2) + B_i S | x_{i+1}^(2) STM trace; A decay rate; B_i performance signal from v_i^(2); S shunting signal from v_1^(3) | 29 (p. 215) |
| inline on p. 215 | Forms of the signals | B_i(t) = f(x_i^(2)(t - xi)); S(t) = g(x_1^(3)(t - tau)) | f, g sigmoid functions; xi and tau delays | 29 (p. 215) |
| inline on p. 215 | Threshold condition for any signal to leave v_{i+1}^(2) | UV > A Gamma | U, V constant positive signal values; Gamma threshold | 29 (p. 215) |
| unnumbered (cited as Eq. 23 in text) | Reaction time to threshold | RT = (1/A) ln( UV / (UV - A Gamma) ) | RT; A; U; V; Gamma | 29 (p. 215). The number is not printed on the page; the text calls it Equation 23. |
| (24) | Desired LTM chain from command node to item nodes | z_11 > z_12 > z_13 > ... > z_1m | z_1i LTM traces from v_1^(3) to v_i^(2) | 34 (p. 220) |
| (25) | STM primacy gradient on read-out | x_1^(2) > x_2^(2) > x_3^(2) > ... > x_m^(2) | x_i^(2) STM traces | 34 (p. 220) |

Equations 6 and 7 (the STM and LTM laws) are cited on p. 220 but are not on these pages. Equation 8 (competition) is also cited in the earlier text. See Forward and backward references.

## Parameters

No constant on these pages is given a numerical value. The symbols that stand for constants are:
- A (STM decay rate, p. 215), Gamma (output threshold, p. 215).
- U and V (constant positive values of the performance and shunting signals for t >= 0, p. 215).
- xi (sampling interval, p. 212; delay in B_i, p. 215) and tau (delay in S, p. 215).
- The sum convention sum_i theta_i = 1 (p. 206).

Table of parameters transcribed in full: none on these pages.

## Figures and tables

- Figure 6.3, p. 205: schematic. The minimal outstar network (a) and its redrawing as a star (b).
- Figure 6.4, p. 206: schematic. Oscillatory A-then-B inputs and the monotonic amount learned on successive trials.
- Figure 6.5, p. 211: schematic. The avalanche, with a sampling pulse along an axon and outstar bouquets on the field F^(1).
- Figure 6.6, p. 214: schematic. The context-modulated avalanche, with nonspecific arousal (a: sampling sources; b: arousal gating).
- Figure 6.7, p. 217: schematic. The goal-paradox maze with start box and two goal boxes.
- Figure 6.8, p. 219: schematic. Chunking (a) and expectancy (b) between item nodes and a plan node.
- Figure 6.9, p. 221: schematic. Primacy gradient read out from the context node (a); STM recency gradients over time (b).
- Figure 6.10, p. 222: schematic. Reaction time rule, STM competition, self-inhibition and output threshold.

No figure on these pages is data or a simulation.

## Simulations

None on these pages. The text reports no numerical run, and the reaction time analysis of Section IX is analytic.

## Claims, predictions, limits

Stated by the author on these pages:
- An outstar learns the spatial pattern theta and does so monotonically despite oscillating inputs (factorization, p. 207).
- Spatial patterns are functional units of sensory, motor and cognitive processing (p. 208).
- Learned motor synergies can be run at many rates without relearning (p. 209, citing Kelso et al., 1979 and Soechting & Laquaniti, 1981).
- The avalanche performs a space-time pattern ritualistically; the arousal source makes its rate modulable (pp. 210-214).
- The shunting rule works without precise tuning of relative signal sizes (p. 215).
- Reaction time decreases in U and V (p. 215); learning speeds performance by increasing gating traces (p. 215).
- The chunk and plan nodes must self-organize; neither the order nor the attachments are a priori (p. 217).
- The goal paradox has a solution by chunking and expectancy learning, and the author leaves stability of the item-plan loop as open (pp. 218-219).
- Murdock (1979) cannot yet explain the bowed and skewed cumulative error curve (p. 220).
- Estes's (1972) model has an instability problem that the present ordered-association examples overcome (p. 220).
- The STM-LTM order reversal problem is most severe in the example of p. 222, and the general case is deferred to Section XXXIV.

Limits the author states: the second version of the order problem (command node excited after the last item) is deferred to Section XXXIV (p. 220). The STM properties used in Section XIV are said to need generalising in Section XXXIV (p. 222). The sampling-node set and its order are not fixed in advance (p. 217).

## Relations

Builds on or cites, as printed:
- Stimulus sampling theory, Neimark & Estes (1967): the probabilities Z_i are said to explicate it (p. 207).
- Grossberg (1972c) for sampling and performance signals released together (p. 207).
- Grossberg (1969g, 1970a, 1970b) and Grossberg (1969d) for avalanche; Eccles, Ito & Szentagothai (1967) for cerebellar parallel-fibre conduction (p. 210).
- Grossberg (1969c) for masking and speed-up through learning (p. 216).
- Fitts & Posner (1967) and Welford (1968) for learning speed-up (p. 215). Anderson (1982) and MacKay (1982) for the power law of practice (p. 216), with the author's remark that they lean on older neural ideas.
- Lashley (1951) for rapid feedforward modulation of performance velocity (p. 215).
- Cornsweet (1970), Cole, Rudnicky, Zue & Reddy (1980), Klatt (1980), Freeman (1975), Erickson (1963) for sensory spatial patterns (p. 208).
- Kelso, Southard & Goodman (1979); Soechting & Laquaniti (1981) for motor synergies (p. 209).
- Dethier (1968), Hoyle (1977), Kennedy (1968), Stein (1971), Willows (1968) for invertebrate command-cell anatomies that the avalanche resembles (p. 211).
- Grossberg (1969f) and Grossberg & Pepe (1970, 1971) for serial learning properties (p. 220).
- Estes (1972) for the instability problem (p. 220). Murdock (1979) as a related but weaker approach (p. 220).
- Grossberg (1978e) for the goal paradox (p. 218). Grossberg (1978a, 1978e) for output-contingent self-inhibition (p. 222). Grossberg (1978c) is not cited anywhere in this segment.
- Rumelhart & Norman (1982) for self-inhibition (p. 222).

## Forward and backward references

Backward (defined earlier; full_text lines 163 to 257 hold the definitions of Equations 6 and 7, and Equation 8 follows):
- Equation 6 is the STM law (with decay A_i, performance and sampling signals B, inhibition C, input I_i). Equation 7 is the LTM law (decay D_ij, learning signal E_ij). Both are used in Section XII (p. 220) without restatement.
- Section IV (outstar learning) is cited on p. 208 for the outstar result.
- Section II (linear system theory critique of Murdock) is cited on p. 220.
- Section XVII (competitive STM interactions) is cited on p. 220 as a prerequisite for the second order problem.

Forward (later parts, as printed):
- Section XXV (top-down expectancy learning) is cited on p. 209.
- Section XXXII (speech and lip-tongue synergies) is cited on p. 209.
- Section XXXIV (generalised STM properties; the second order problem; competitive STM) is cited on pp. 220 and 222.
- Later parts are said to depend on this segment for the avalanche construction, the arousal command, and the chunking account of plans.

## Page log

- page_view: p. 19 (PDF) = printed 205: Figure 6.3, outstar and sampled border; section heading absent.
- page_view: p. 20 = printed 206: outstar text, Equation 14, Figure 6.4.
- page_view: p. 21 = printed 207: factorization, Z_i display, Equation 17, theta_i(t) display, vector input.
- page_view: p. 22 = printed 208: Equation 19 and the start of Section VI and VI.A.
- page_view: p. 23 = printed 209: VI.A end, VI.B motor synergies, start of VI.C.
- page_view: p. 24 = printed 210: VI.C end, Section VII heading, avalanche text.
- page_view: p. 25 = printed 211: Figure 6.5 avalanche, Section VII continuation.
- page_view: p. 26 = printed 212: Equation 21 and the sampling display, Section VII continuation.
- page_view: p. 27 = printed 213: Section VII end, Section VIII opening.
- page_view: p. 28 = printed 214: Figure 6.6, Section VIII end, Section IX opening.
- page_view: p. 29 = printed 215: Equation 22 and Equation 23 (reaction time, unnumbered), Section IX.
- page_view: p. 30 = printed 216: Section IX end, Section X opening, list of three avalanche ideas.
- page_view: p. 31 = printed 217: Section X end, Section XI opening, Figure 6.7.
- page_view: p. 32 = printed 218: goal paradox text, plan node and chunking.
- page_view: p. 33 = printed 219: Figure 6.8, feedback loop text.
- page_view: p. 34 = printed 220: Section XII, Section XIII opening, Equations 24 and 25.
- page_view: p. 35 = printed 221: Figure 6.9.
- page_view: p. 36 = printed 222: Figure 6.10, Section XIV opening.

## Segment check

Counted: on pp. 19 to 36 the displays are Equations (14), (17), (19), (21), (22), (24), (25) with tags printed; the untagged displays on pp. 20, 21, 26 and 34 (normalization sum theta_i = 1, theta vector, Z_i factorization, theta_i(t) with and without exponent -1, sampling sequence); the inline f and g forms and the UV > A Gamma condition on p. 29; and the reaction-time expression on p. 29, which the text calls Equation 23 but which carries no printed number. Parameter tables: none. Figures: 6.3 to 6.10, all schematic. The table has 15 rows for these pages plus the inline items. No row was missing on the pages rendered here (20, 21, 26, 29, 34). Pages 22 to 25, 27, 28, 30 to 33, 35 and 36 were not re-rendered in this check; their displays are taken from the earlier page log.

Added: none.

Corrected: none. Checked against the page images and found as written: Equation (14) as I_i(t) = theta_i I(t) (p. 20); the theta vector (p. 20); the factorization Z_i = z_0i (sum_k z_0k)^-1 (p. 21); Equation (17) (p. 21); theta_i(t) = I_i(t)[sum_k I_k(t)] with no visible exponent (p. 21), and with exponent -1 on p. 26; Equation (21) (p. 26); Equation (22), d/dt x_{i+1}^(2) = -A x + B_i S (p. 29); the reaction-time expression (1/A) ln(UV/(UV - A Gamma)) (p. 29); B_i(t) = f(x_i^(2)(t - xi)) and S(t) = g(x_1^(3)(t - tau)) with f and g sigmoid (p. 29); Equations (24) and (25) (p. 34); Figure 6.4 as a schematic sketch with no values (p. 20).

Parameters checked: A and Gamma (p. 29), U and V as constant positive values for t >= 0 (p. 29), xi and tau as delays (p. 29), and the absence of numeric values anywhere on pp. 20, 21, 26, 29, 34. All match the note.

Not verified in this check: the Section IX heading page (p. 214) was not rendered. Figure 6.5, 6.6, 6.7 and 6.8 descriptions were not re-checked against images in this pass. The check therefore covers 12 equation rows, 4 parameter statements and 1 figure, not the three figure descriptions the brief asks for.

Page log: entries for every page 19 to 36 are present (18 lines). No page is missing.
