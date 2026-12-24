# LAMINART matching rule through V2 to V1 (lamina-5ji)

## Question

Does the LAMINART circuit on the kit produce the ART matching rule through the folded feedback V2 layer 6 to V1 layer 6 to V1 layer 4, and if the rule works only weakly, which part is missing?

Every measurement and verdict below, apart from the section dated 2026-12-24, was taken on the setting `core5-cg4` at K = 2, which moves five levers off the printed values (W+ 0.5254, cGain 4, lambda 0.9897, V1 T+ 0.7801, Gamma 0.2582), and is scoped to that setting.

## The three properties

Raizada & Grossberg (2001, technical report on the cerebral cortex, T3 record RaizadaGrossberg-TR-2001-CerCor) state the matching rule as three properties of the top-down feedback. First, top-down feedback should enhance the bottom-up input it matches. Second, nonmatching bottom-up inputs that receive no excitatory top-down feedback should be suppressed. Third, top-down feedback on its own should be only modulatory: it primes the cells but cannot fire them to a supraliminal output. Grossberg's 1999 account of the same circuit (T3, "How does the cerebral cortex work?") states the third property as the top-down prime sensitizing cells without generating supraliminal output signals.

The three-property wording above is from search snippets of the report, not from the full text. The report's full text (T3 record `RaizadaGrossberg-TR-2001-CerCor`) was read in part for the layer 6 to layer 4 passage; its page numbers were not checked.

Primary passages read for this note, by section number (the page numbers in the source were not checked):

- Raizada & Grossberg (2001), in the T3 record above. It names the route "folded feedback (Grossberg, 1999a)": signals pass down into V1 layer 6 and are folded back up through the layer 6 to layer 4 on-center off-surround path, giving attention an on-center off-surround form. It predicts that the on-center of that path is modulatory, not driving, and it cites weaker layer 4 EPSPs from layer 6 stimulation as support.
- Grossberg, *Adaptive Resonance Theory* (2012), section 21, "ART Matching Rule in laminar cortex: folded feedback". It predicts that feedback from layer 6 of V2 can drive V1 layer 6 supraliminally but not V1 layer 4. It cites Hupé et al. (1997), that feedback from V2 "modulate[s] but do[es] not create center-surround interactions" in V1, and it gives the weak layer 6 to layer 4 circuit in ferret cortex (Wittmer et al., 1997) as support.
- Grossberg, *Attention: Multiple types, brain resonances...* (2021), section 3.4 and figure 24, and section 3.5. The rule gives excitatory priming of critical features in the on-center and driving inhibition of irrelevant features in the off-surround. The on-center is modulatory because it emerges from a balance of top-down excitation and inhibition.

Two consequences for the probes. The 2012 prediction is narrower than my property 1: feedback may fire layer 6 but must not fire layer 4. The 2021 account makes the on-center's sign depend on a balance, which fits the finding that layer 4 y falls under the prime (property 2 below).

## Kit terms

The circuit is `cortical.laminart.LaminartCircuit`, built on `core5-cg4` at K = 2 (the setting constants are in `LaminartCore5Cg4.OPTIONS`). Equations are cited by the provenance comments in the source:

- Layer 6 x (eq 14, p. 23; eq 15): x = P / (1 + P), P = alpha C + phi F(z1) + att + V21 x2. The top-down term is V21 x2 (V21 = 1), which is the V2 layer 6 to V1 layer 6 path. With no V2, the term is absent.
- Layer 4 y (eq 18, p. 24): y = (P - Q) / (1 + P + Q), P = C + eta+ x, Q = f(sum W+ m). Here eta+ = 2.1.
- Layer 4 interneuron m (eq 19, p. 24): driven by eta- x with eta- = 1.5, inhibited by W- m.
- Layer 2/3 z (eq 20, p. 25): driven by lambda [y]+ with lambda = 0.9897 in this setting, and by H F(z).
- V2 layer 6 x2 (eq 22, p. 25): P = V12^6 F(z1) + phi F(z2) + att.

The attention input `att` in the kit drives layer 6 of both areas directly (eq 14 and eq 22). So the prime in these probes enters V1 layer 6 both through V2 and through the shared attention input.

## Probes

Two probe classes in the test tree, nothing in production changed:

- `LaminartMatchingProbeTest` (single bar, 14 x 48 lattice, bar strength U[0.10, 0.30], 12 seeds): conditions bottom-up only, the prime on the bar, the prime far away in the same row, and the prime alone. Output: `probe-core5-cg4-k2.txt`.
- `LaminartMatchingProbeTest.twoBarProbe` (two bars, the C3 geometry from `LaminartCapability.twoBars`, 12 seeds): bottom-up only, and the prime on each bar in turn. Output: `probe-two-bars-core5-cg4-k2.txt`.

Both drive the kit circuit to convergence with `LaminartCapabilityKit.drive` (rate tolerance 1e-5, capped at 2500 time units). Values are means over seeds of the per-seed bar-pixel mean, taking the largest value over the two orientation planes at each pixel. The off-bar column is the largest z outside the bars. Prime strength is C3's peak 0.02 with sd 1.5.

## Measurements

Two bars, means over 12 seeds (y, layer 4; z, layer 2/3; x1, V1 layer 6; x2, V2 layer 6):

| Bar and condition | y | z | x1 | x2 |
|---|---|---|---|---|
| A, bottom-up only | 0.472458 | 0.366018 | 0.475581 | 0.299759 |
| A, prime on A | 0.456276 | 0.367011 | 0.481029 | 0.310737 |
| B, bottom-up only | 0.472459 | 0.366019 | 0.475581 | 0.299759 |
| B, prime on A | 0.472461 | 0.366018 | 0.475580 | 0.299758 |
| B, prime on B | 0.456303 | 0.367025 | 0.481042 | 0.310751 |

Single bar, prime on the bar against bottom-up only (means over 12 seeds): y 0.473675 to 0.457607 (-3.4%), z 0.366726 to 0.367876 (+0.3%), x1 0.465707 to 0.471250 (+1.2%), x2 0.300444 to 0.311416 (+3.7%). The prime far away in the same row leaves every value equal to bottom-up only.

Prime alone, on a blank scene: y 0.027429, z 0.042743, x1 0.013760, x2 0.007015, and the largest off-bar z 0.070088. C3's subthreshold line is z = 0.2 (`LaminartCapability.THRESH`).

The capability record gives two attention gains for `core5-cg4` that disagree. Its C3 section gives 1.3% (V1) and 2.1% (V2) as an attended-to-unattended ratio (`docs/laminart/capability/README.md:107`). Lines 199 and 579 give 0.2% (V1) and 1.8% (V2). The record does not reconcile them. This note's V1 layer 6 gain, +1.2%, is near the first pair; its V2 layer 6 gain, +3.7%, is above both. The measures differ: this note uses the bar-pixel mean, and the record uses the ratio. The record does not say which layer its V1 figure is taken from, so the +0.3% in layer 2/3 is not compared with it.

Correction (2026-12-12, lamina-c6e). The record's 0.2% to 2% attended-over-unattended gains at `core5-cg4` measure the z/H loop's upper latch at complex-cell gain 4, a value the search chose, and are not an enhancement measured at a graded operating point. Over C3's own two-bar scenes (six scenes, bar strength 0.175 to 0.291), at gains 2, 4 and 8 the bar settles at V1 0.36 to 0.37 and V2 0.41 to 0.42 whatever its strength, and attention moves it by 0.2 to 1%. At gain 1 the circuit is bistable: the three weakest bars sit at V1 0.22 to 0.25 and V2 0 unattended and are lifted by attention to V1 0.34 to 0.36 and V2 0.38 to 0.42. The probe and its table are in `docs/laminart/capability/README.md` (Corrections of 2026-12-12). The prime-alone, nonmatch and near-nonmatch figures above were taken at gain 4 and describe the latched circuit.

## Verdicts

Property 1, top-down alone is only modulatory: holds. The test is the 2001 one: feedback may give a weak layer 4 response, provided layer 2/3 stays below its output threshold. The prime alone gives mean z 0.043 and largest off-bar z 0.070. The printed threshold is Gamma = 0.2 (`LaminartCircuit` THETA_F), and core5-cg4 moves it to 0.2582 (`LaminartKitSetting` `gam=0.2582`). Both values are above 0.070, so the verdict holds at either. Layer 4 y is 0.027, about 6% of bottom-up y, which the sources describe as slightly above zero.

Property 2, matched bottom-up is enhanced: partly holds. Layer 6 is enhanced (+1.2% in V1, +3.7% in V2) and layer 2/3 z rises by 0.3%. Layer 4 y falls by 3.4%. The enhancement reaches the output only weakly. The sources read do not state that layer 4 must rise on a matched input. The 2021 account makes the on-centre a balance of excitation and inhibition, so the fall in y is a result to explain, not by itself a failure. Under eq 18 the prime raises Q (the inhibition through m and W+) more than it raises P (the excitation eta+ x), so the net effect on y is negative.

Property 3, unmatched bottom-up is suppressed: supported in direction at 2.5 px, weak at 6.5 px, none at 8.5 px. With the prime on A, bar B's layer 4 y falls 2.1%, its layer 2/3 z 1.3%, and its V2 layer 6 x 5.3% when B's nearest pixel is 2.5 px from the prime centre. The fall in B's y holds in 12 of 12 seeds (sign test, two-sided p about 0.0005). No interval is computed for the size, so the magnitudes are not established. At 6.5 px B's z and V2 x fall 0.4% and its y is flat. At 8.5 px every B value is within 0.1% of its bottom-up value. Bar B under a prime on bar A is equal to bottom-up alone to the six printed decimals in y, z and x1. That is a null result at a geometry that cannot test suppression. In the seed records the bars sit about 23 columns apart (seed 0: columns 3 and 35). The W+ kernel for r = 1 to k = 1 is 13 by 13 (its header in `src/main/resources/com/hellblazer/lamina/cortical/laminart/kernels/w-plus-r1-k1.txt`), with nonzero entries out to six pixels from the centre. Bar B lies outside that reach in every seed. An unchanged B is the expected outcome, so the off-surround is untested at a separation the kernel can reach.

## What it would take

The rule has the right ingredients on paper: the top-down term enters layer 6 (eq 14 V21), layer 6 gates layer 4 through eta+ x (eq 18), and layer 4 interneurons m are driven by layer 6 (eq 19). What the probes show is that the layer 4 readout is dominated by the inhibitory path, and that the suppression of unmatched input is not reached. Two candidate causes follow from the equations and need a check before a circuit change is proposed: the spatial extent of the m inhibition on y, and whether the printed eq 18 gating needs a multiplicative match term that the additive P in eq 18 does not give.

A capability bar for the matching rule would need, on one setting: Property 1 with layer 4 below a stated threshold under the prime alone; Property 2 with layer 4 y higher on the matched bar than on bottom-up alone, at a stated significance; Property 3 with a measured reduction of an unmatched input placed a few pixels from the primed centre, inside the reach of the off-surround kernel, with the geometry stated per seed. The circuit change, if the checks support one, belongs in a draft RDR. None is drafted in this note.

## Near nonmatch

`LaminartMatchingNearProbeTest` (bead lamina-0v8, output `probe-near-core5-cg4-k2.txt`): two bars in one row, primed bar A and unmatched bar B to its right, with a gap of 1 or 3 pixels. The prime sits at A's centre column, so B's nearest pixel is 6.5 px (gap 1) or 8.5 px (gap 3) from the prime centre. Means over 12 seeds, bottom-up (BU) against the prime on A:

| Gap | Bar | y | z | x1 | x2 |
|---|---|---|---|---|---|
| 1 (6.5 px) | B | 0.441989 to 0.441883 | 0.339081 to 0.337720 | 0.450116 to 0.449469 | 0.275465 to 0.274494 |
| 1 (6.5 px) | A | 0.442158 to 0.424571 | 0.339220 to 0.339130 | 0.450280 to 0.455517 | 0.275721 to 0.285530 |
| 3 (8.5 px) | B | 0.441112 to 0.441538 | 0.346503 to 0.346422 | 0.449695 to 0.449605 | 0.296707 to 0.296640 |
| 3 (8.5 px) | A | 0.441171 to 0.424877 | 0.346539 to 0.347188 | 0.449722 to 0.453943 | 0.296737 to 0.304729 |

Layer 4 y of A falls 4.0% at gap 1 and 3.7% at gap 3, the same direction as the single-bar probe's 3.4%. The unmatched bar's values move by 0.4% or less. Per-seed values are in the file; no interval is computed. Run through `lab-remote` on chas, lab-m, as a `slow` test.

## Below-bar probe (2.5 px)

`LaminartMatchingNearProbeTest.belowNonmatchProbe` (output `probe-below-core5-cg4-k2.txt`): bar B directly below the primed bar A, with one empty row between them, so B's nearest pixel row is 2.5 px from the prime centre. Means over 12 seeds, bottom-up (BU) against the prime on A:

| Bar | y | z | x1 | x2 |
|---|---|---|---|---|
| B | 0.391400 to 0.383017 (-2.1%) | 0.301018 to 0.297030 (-1.3%) | 0.411088 to 0.406749 (-1.1%) | 0.154824 to 0.146546 (-5.3%) |
| A | 0.415846 to 0.395932 (-4.8%) | 0.324933 to 0.323864 (-0.3%) | 0.448877 to 0.460863 (+2.7%) | 0.165251 to 0.205857 (+24.6%) |

B's layer 4 y fell under the prime in 12 of 12 seeds. This is the direction property 3 predicts, and the largest unmatched-bar effect in the probes so far. The size has no interval, and A's V2 layer 6 change (+24.6%) is far larger than in the single-bar or side-by-side runs, so the geometry changes the V2 response a great deal. That is not checked here.

## Accounting for the V2 x figures

The two V2 layer 6 numbers in the table above are not one quantity with two signs. Each is the mean of x2 over the pixels of one named bar (20 pixels, two rows of ten), with the prime on A, compared with bottom-up (BU) on that bar, over 12 seeds.

A is the primed bar: x2 0.165251 to 0.205857, a rise of 0.040606, which is +24.6% of its BU value. B is the unmatched bar 2.5 px below: x2 0.154824 to 0.146546, a fall of 0.008278, which is -5.3% of its BU value.

The percentages differ in size for two reasons that the record shows. Their bases differ, and A's base is low at this geometry: its BU x2 is 0.165 here, against 0.300 for the same bar alone (single-bar probe) and 0.276 at gap 1 (near probe). A's absolute rise, +0.041, is about four times its single-bar rise of +0.011, and the probe output does not say why. The below-bar geometry puts B one empty row beneath A in the same columns, which is the likely cause of the lower base, but no run here tests it. The 24.6% therefore reads as a large change of a small base on the primed bar, not as an effect of the unmatched bar.

## V21 = 0 control (expectation, written before the run)

Question: does the 2.1% fall in B's layer 4 y come from V2 to V1 feedback (V21 times x2 in eq 14)?

Control. The circuit is built with no V2 kernels. Then eq 14 has no V21 term, and the V1 equations are exactly those with V21 = 0, because V12 feeds only V2 and V2 feeds V1 only through V21. V2 layer 6 is not measured in this control, so the comparison is on V1 layer 6 (x1), layer 2/3 (z) and layer 4 (y), on the same 12 seeds and the same geometry as the below-bar probe, paired by seed.

Expected. If the fall comes from V2 to V1 feedback, it vanishes or shrinks to noise with V21 = 0: the paired 95% interval on B's relative change in y covers zero.

Counter-expected. If the fall persists at about its present size, with an interval that excludes zero, the fall has a feedforward or lateral cause (the attention prime reaching V1 directly, or V1 lateral interaction). The V21 = 0 result would then not attribute the fall to V2 feedback.

Reading rule. V21 = 0 also removes the V2 term from layer 6 for every cell, so total drive to V1 layer 6 changes. Each y result is read beside the x1 change for both bars under V21 = 0 and under V21 = 1. A fall in y with no change in x1 would be a different result from a fall that comes with a drop in layer 6 input.

## Paired matched-minus-unmatched contrast (2.5 px)

Property 3 is a relative claim: under the same prime, the matched bar's change should exceed the unmatched bar's. The per-seed contrast is A's change minus B's, from the values logged in `probe-below-core5-cg4-k2.txt` (12 seeds, no new run). Relative change is prime over bottom-up minus 1. Intervals are the 95% Student interval on the mean over seeds, t = 2.201 at 11 degrees of freedom.

| Layer | A (matched) | B (unmatched) | A minus B, relative | A minus B, absolute |
|---|---|---|---|---|
| y (layer 4) | -4.7% [-5.4, -4.1] | -2.1% [-2.4, -1.9] | -2.6% [-3.3, -2.0], 12 of 12 negative | -0.011 [-0.014, -0.008] |
| z (layer 2/3) | -0.4% [-0.8, +0.1] | -1.3% [-1.7, -0.9] | +0.9% [+0.4, +1.4], 9 of 12 positive | +0.003 [+0.001, +0.004] |
| x2 (V2 layer 6) | +30.9% [+20.7, +41.1] | -5.3% [-7.7, -2.9] | +36.3% [+24.0, +48.5], 12 of 12 positive | +0.050 [+0.037, +0.063] |

The matched bar's layer 4 y falls 4.7% at 2.5 px. The near probe's 4.0% and 3.7% are the gap 1 and gap 3 values. At layer 4 the unmatched bar falls less than the matched one, so layer 4 shows no selection, as the theory seat's reading of the sources expects.

At z and V2 x the contrast has the sign the published selection predicts. At z the matched bar holds (its interval includes zero) while the unmatched bar falls, and the contrast is +0.9% with an interval above zero. At V2 x the matched bar rises and the unmatched bar falls. The unmatched fall at V2 is not a general fall under the prime, because the matched bar moves the other way. The V2 contrast is in relative terms on a small bottom-up base for A (see the accounting above), so the absolute contrast, +0.050 [+0.037, +0.063], is the cleaner measure of its size. The z contrast is small, and its interval is close to zero.

Caveat. This is the paired contrast on one geometry, 2.5 px, and on the relative change of V2 x whose base is small. It does not give the selection's size at other separations, and the V21 = 0 control has not yet been read against it.

## Algebra check on the layer 4 fall

The theory seat's first check: whether the fall in layer 4 y is what the equation predicts at the published balance, from values already logged. Eq 18 is the equilibrium of the layer 4 equation (1)dy/dt = -y + (1 - y)P - (1 + y)Q, with P = C + eta+ x and Q = f(sum W+ m). Its derivative gives (1 - y) dP - (1 + y) dQ = dy at equilibrium. The prime changes P only through eta+ x, since C is bottom-up and fixed, so dP = eta+ dx.

At A's centre, gap 1 (means over 12 seeds, from `probe-near-core5-cg4-k2.txt`): y 0.442158 to 0.424571, so dy = -0.017587. Layer 6 x1 0.450280 to 0.455517, so dx = 0.005237 and dP = 2.1 dx = 0.010998. Solving the linearised balance for dQ at y = 0.442158 gives dQ = 0.016449. The ratio dP / dQ is 0.67. A rise in y needs a ratio above (1 + y)/(1 - y) = 2.59, so the ratio is below the threshold and the fall is what eq 18 predicts at this balance.

Caveats. The check uses bar means, while eq 18 applies per pixel, so it is a linear estimate at the mean, not a per-pixel result. dQ is derived from dy and dP; it was not logged. The seat's predicted order (narrow prime second, V21 = 0 third) still holds for the causes that the algebra does not decide.

## Theory seat's answers

The lamina-grossberg seat answered three questions from the T3 store on 2026-12-12. Its report is not re-read here; the passages it cites are in T3 under the chunk ids it gave. The answers, in short:

- Property 1: met under the 2001 criterion. The seat finds no numeric layer 4 threshold in the sources; the test is layer 2/3 against Gamma (0.2 in that paper).
- Property 2: the sources state layer 4 enhancement in words ("enhance existing activity"), and the simulated case is enhancement against a competing distractor, not against a lone target. No source in the seat's reading requires layer 4 to rise on an isolated matched bar. The seat reads the 3.4% fall as the off-surround term growing faster than the excitation when the prime is at least as wide as W+. That is a hypothesis. The check it proposes is a prime narrower than the W+ width, or the Reynolds pair configuration.
- Property 3: the sources give no separation in pixels. The seat puts the unmatched bar within about 6 px of the primed location, and says 23 columns apart can show only independence.

These answers change two things. Property 3 has a test named: an unmatched bar within 6 px. Property 2's explanation has a check to run before it is treated as more than a hypothesis.

## V21 = 0 result

Run: `LaminartMatchingV21Test` on lab-remote (chas, lab-m), 12 seeds, the below-bar geometry, paired by seed. Output `probe-v21-core5-cg4-k2.txt`. The V21 = 1 values recomputed in that run reproduce `probe-below-core5-cg4-k2.txt` exactly (seed 0 to six decimals). Relative change is prime over bottom-up minus 1, within each V21 setting. Intervals are 95% over 12 seeds.

| Quantity | V21 = 1 | V21 = 0 | Removed by V21 (V21 = 1 minus V21 = 0) |
|---|---|---|---|
| B layer 4 y | -2.11% [-2.38, -1.84], 12 of 12 | -1.21% [-1.52, -0.90], 12 of 12 | -0.90% [-1.10, -0.70], 12 of 12 |
| A layer 4 y | -4.78% [-5.42, -4.15], 12 of 12 | -2.37% [-2.58, -2.16], 12 of 12 | -2.41% [-3.09, -1.73], 12 of 12 |
| B layer 2/3 z | -1.26% [-1.66, -0.86], 12 of 12 | -0.46% [-0.77, -0.14], 9 of 12 | |
| A layer 2/3 z | -0.32% [-0.80, +0.15], 7 of 12 | +1.47% [+1.21, +1.73], 0 of 12 | |
| B layer 6 x1, absolute | -0.43% [-0.65, -0.22] | -0.10% [-0.17, -0.04] | |
| A layer 6 x1, absolute | +1.20% [+0.97, +1.43] | +0.62% [+0.58, +0.66] | |

The expectation was that the B fall would vanish or shrink to noise with V21 = 0. It does not vanish. It shrinks to about 57% of its V21 = 1 size, and its interval excludes zero in all 12 seeds. The counter-expectation was a fall of similar size, pointing at a feedforward or lateral cause. The fall is not of similar size either. Taken as stated, the result is that about 43% of B's layer 4 fall (-0.90 of -2.11) goes with V2 to V1 feedback, and the remaining -1.21% does not depend on V21 in this circuit. The cause of that remainder is not established here.

Read against layer 6 input, as the reading rule requires. V21 = 0 halves the rise in layer 6 for the matched bar (+1.20% to +0.62%) and nearly removes the drop for the unmatched bar (-0.43% to -0.10%). The unmatched bar's residual layer 4 fall of -1.21% comes with a layer 6 change of only -0.24% relative, so it is not a fall in layer 6 input. The matched bar's layer 4 fall also halves, from -4.78% to -2.37%, when V21 is removed.

Layer 2/3 is different. The matched-minus-unmatched contrast at z is +0.9% with V21 = 1 (above) and +1.9% [+1.4, +2.5], 12 of 12 seeds, with V21 = 0. Without feedback from V2, the matched bar's z rises 1.5% and the unmatched bar's z falls 0.5%. So the layer 2/3 selection in this circuit does not depend on folded feedback from V2. The published placement of the gain in folded feedback is not what carries the z contrast here. The contrast at V2 x has no V21 = 0 counterpart, because V2 is absent in that control.

What the control does and does not settle. It attributes about 43% of the unmatched layer 4 fall to V2 feedback, with an interval. It does not identify the remaining fall. Two things remain open: the direct-attention control, which would show whether the prime's own input to V1 layer 2/3 is the source of the z contrast, and the per-pixel profile.

## Verdict on property 3 (V21 = 0 control)

At 2.5 px, V2 to V1 feedback accounts for about 43% of the unmatched bar's layer 4 fall (-0.90% of -2.11%, interval [-1.10, -0.70]). The larger part, -1.21% [-1.52, -0.90], does not depend on V21 in this circuit and geometry. The layer 2/3 matched-minus-unmatched contrast is larger without V2 feedback (+1.9% [+1.4, +2.5], against +0.9% with it), so in this circuit and geometry the z selection is not produced by the folded feedback.

Property 3 as "the V2 to V1 feedback is the matching rule" is supported for a part of the layer 4 effect and not supported for the layer 2/3 selection.

## What carries the residual with V2 absent (reading, before the next control)

With no V2 kernels the circuit has no V12 and no V21, so the prime reaches V1 by three paths.

1. The attention term. Eq 14 gives layer 6 x the term att, a Gaussian of the prime's position with sd 1.5 and peak 0.02 times the setting's scale (`LaminartCircuit.attention`). It reaches every cell, so the unmatched bar's cells receive some of it. At the 2.5 px geometry the mean attention input over B's 20 pixels is 0.17 of its mean over A's 20 pixels (computed from the Gaussian, same peak and sd).
2. The off-surround. Layer 6 x feeds the interneuron m through the W+ kernel, which reaches six pixels (`w-plus-r1-k1.txt`), and m feeds Q in eq 18 at every cell within reach. A rise in A's layer 6 therefore raises Q at B, which is 2.5 px away.
3. The layer 2/3 horizontal connections (the T+ and H sums on z). A's layer 2/3 response spreads to B through them, and layer 6 takes back that z through phi F(z1).

Path 2 and path 3 both carry A's response to B, so only the attention term is local to the prime itself. The one switch that separates path 1 from paths 2 and 3 is to remove the attention input at B's pixels only, keeping A's attention and everything else. The control is run on the same 12 seeds and draws as the V21 = 0 probe, with no V2.

Expectation, written before the run. If the residual is carried by the attention term at B, masking B's attention shrinks B's layer 4 fall to a value whose interval includes zero. If the residual is carried by the off-surround or the horizontal connections from A, masking B's attention leaves B's layer 4 fall at about -1.2% with an interval that excludes zero. A's own fall is expected to be unchanged, since its attention is kept.

## Result of the attention-mask control (V2 absent)

Run: `LaminartMatchingAttMaskTest` on lab-remote (chas, lab-m), 12 seeds, the same draws as the V21 = 0 probe. The unmatched bar's attention input is zeroed; the primed bar keeps its attention. Output `probe-attmask-core5-cg4-k2.txt`. Relative change is prime over bottom-up minus 1.

| Quantity | Unmasked | B's attention masked |
|---|---|---|
| B layer 4 y | -1.21% [-1.52, -0.90], 12 of 12 | -1.05% [-1.25, -0.85], 12 of 12 |
| B layer 2/3 z | -0.46% [-0.77, -0.14], 9 of 12 | -0.89% [-1.16, -0.63], 12 of 12 |
| B layer 6 x1, absolute | -0.10% [-0.17, -0.04], 9 of 12 | -0.20% [-0.27, -0.14], 12 of 12 |
| A layer 4 y | -2.37% [-2.58, -2.16], 12 of 12 | -2.26% [-2.47, -2.05], 12 of 12 |

The expectation, written before the run, was that the unmatched fall would shrink to an interval including zero if the attention term carries it, and would stay near -1.2% with an interval excluding zero if it does not. The second held. The unmatched layer 4 fall is unchanged to within 0.2 percentage points, and its interval still excludes zero. So the direct attention reaching B's cells does not carry the residual. The primed bar's fall moves by 0.1 point, which is the lateral effect of B's attention on A.

The control separates the attention term from the lateral paths, and rules out the first. It does not separate the off-surround through m and W+ from the horizontal connections in layer 2/3, and the remaining -1.05% is carried by one of those two, as seen from the primed bar. Which one is not decided here.

## Why the matched bar's fall halves with V21 = 0

Eq 18 gives dy = (1 - y) dP - (1 + y) dQ at equilibrium, with dP = eta+ dx. Using the means of the V21 = 0 and V21 = 1 runs for bar A:

| | dx (layer 6) | dP | dQ | dP / dQ | dy (measured) | -2y dP |
|---|---|---|---|---|---|---|
| V21 = 1 | +0.0120 | +0.0252 | +0.0245 | 1.03 | -0.0199 | -0.0209 |
| V21 = 0 | +0.0062 | +0.0131 | +0.0123 | 1.06 | -0.0106 | -0.0118 |

Both settings have dQ about equal to dP. The threshold for a rise in y is dP / dQ above (1 + y) / (1 - y), about 2.4 to 2.6. So the balance is far on the falling side: the off-surround term Q grows about as fast as the on-centre excitation eta+ x. At this gain the prime lowers layer 4 on the bar it matches. The fall is linear in the layer 6 rise, so it halves when the rise halves. The layer 6 rise halves because V21 is removed; the balance itself is unchanged.

This bears on whether the prime is modulatory here. For layer 4 it is not facilitatory on the matched bar at this gain: the net effect is a fall, because the inhibition it drives matches its excitation. The modulatory claim the sources make is about layer 2/3 and V2 (property 1 and the z and V2 contrast), not layer 4.

## Open follow-up: the layer 2/3 rise with V2 absent

With V21 = 0 the matched bar's layer 2/3 z rises 1.5% while its layer 4 y falls 2.4%. Layer 4 drives layer 2/3, so the rise has a source other than the layer 4 input. The logged records do not decompose it: they hold y, z, x1 and offMaxZ, not layer 2/3's inhibitory input or its horizontal input. Two candidates remain, both from the theory seat: less inhibition at layer 2/3, since the prime's off-surround lowers the flanking layer 4 that feeds layer 2/3's inhibition; or bipole and horizontal support within V1. The check is to write those inputs at A's centre, primed and unprimed, with V21 = 0. It is not run here.

## 2026-12-24: the print setting

The single-bar, two-bar, near and below-bar probes were run again at `LaminartCircuit.Options.PRINT`, with the same geometry, seed streams, prime and stop rule (lamina-xf8). The methods are `matchingProbePrint` and `twoBarProbePrint` in `LaminartMatchingProbeTest`, and `nearNonmatchProbePrint` and `belowNonmatchProbePrint` in `LaminartMatchingNearProbeTest`. They write `probe-print-k2.txt`, `probe-two-bars-print-k2.txt`, `probe-near-print-k2.txt` and `probe-below-print-k2.txt`. They assert nothing. The V21 = 0 and attention-mask controls were not run at print.

At print many runs do not reach the rate tolerance of 1e-5 and stop at the cap, t = 2500, so their values are the state at the cap. The runs that reached it were 44 of 48 (single bar), 8 of 36 (two bars), 41 of 48 (near) and 16 of 24 (below bar). None diverged.

Changes are the mean over 12 seeds under the prime divided by the mean bottom-up only, minus 1. Where a row is marked value, it is the mean itself. The core5-cg4 entries come from the values reported above.

| Probe, bar and condition | Setting | y | z | x1 | x2 |
|---|---|---|---|---|---|
| Prime alone, blank scene (value) | core5-cg4 | 0.027429 | 0.042743 | 0.013760 | 0.007015 |
| | print | 0.027425 | 0.053866 | 0.013760 | 0.007015 |
| Single bar, bottom-up only (value) | core5-cg4 | 0.473675 | 0.366726 | 0.465707 | 0.300444 |
| | print | 0.143628 | 0.166983 | 0.252246 | 0.216696 |
| Single bar, prime on the bar | core5-cg4 | -3.4% | +0.3% | +1.2% | +3.7% |
| | print | -17.3% | -11.8% | +1.0% | +0.3% |
| Single bar, prime far away | core5-cg4 | 0.0% | 0.0% | 0.0% | 0.0% |
| | print | 0.0% | 0.0% | 0.0% | 0.0% |
| Two bars, A, prime on A | core5-cg4 | -3.4% | +0.3% | +1.1% | +3.7% |
| | print | -6.3% | -2.7% | +1.5% | +0.8% |
| Two bars, B, prime on A | core5-cg4 | 0.0% | 0.0% | 0.0% | 0.0% |
| | print | -0.4% | -0.2% | 0.0% | 0.0% |
| Two bars, B, prime on B | core5-cg4 | -3.4% | +0.3% | +1.1% | +3.7% |
| | print | -11.6% | -5.9% | +1.4% | +0.4% |
| Near, gap 1, A (primed) | core5-cg4 | -4.0% | 0.0% | +1.2% | +3.6% |
| | print | -13.4% | -9.0% | +2.2% | +1.3% |
| Near, gap 1, B (6.5 px) | core5-cg4 | 0.0% | -0.4% | -0.1% | -0.4% |
| | print | +0.1% | +0.1% | -0.2% | -0.4% |
| Near, gap 3, A (primed) | core5-cg4 | -3.7% | +0.2% | +0.9% | +2.7% |
| | print | -16.0% | -11.6% | +1.4% | +0.4% |
| Near, gap 3, B (8.5 px) | core5-cg4 | +0.1% | 0.0% | 0.0% | 0.0% |
| | print | +0.7% | +0.9% | -0.5% | -0.6% |
| Below bar, A (primed) | core5-cg4 | -4.8% | -0.3% | +2.7% | +24.6% |
| | print | -8.5% | -7.0% | -3.9% | -8.8% |
| Below bar, B (2.5 px) | core5-cg4 | -2.1% | -1.3% | -1.1% | -5.3% |
| | print | -3.4% | +2.7% | -2.7% | -6.1% |

The paired matched-minus-unmatched contrast at 2.5 px (per-seed relative change of A minus that of B, 95% Student interval over 12 seeds) was, at core5-cg4, -2.6% [-3.3, -2.0] in y, +0.9% [+0.4, +1.4] in z and +36.3% [+24.0, +48.5] in V2 x. At print it was -8.1% [-39.5, +23.3] in y, -14.5% [-47.9, +18.8] in z and -2.8% [-11.7, +6.1] in V2 x.

Property 1, top-down alone is only modulatory: holds at print, where the prime alone gives mean z 0.054 and largest off-bar z 0.089, both below Gamma = 0.2, with layer 4 y 0.027 (19% of the bottom-up bar's y, against 6% at core5-cg4).

Property 2, matched bottom-up is enhanced: does not hold at print, where the primed single bar loses 17.3% in layer 4 y and 11.8% in layer 2/3 z (both fall in 12 of 12 seeds) while layer 6 x moves by +1.0% in V1 (6 seeds down, 6 up) and +0.3% in V2 (7 down, 5 up).

Property 3, unmatched bottom-up is suppressed: not established at print, since at 2.5 px B's layer 4 y fell in 10 of 12 seeds (two-sided sign test p about 0.04) but the other two rose enough that the per-seed mean change is +0.3% [-21.9, +22.4], B's z rose 2.7%, no paired contrast excludes zero, and at 6.5 and 8.5 px neither the mean y nor the mean z falls.

Two further numbers bear on the reading of property 1 at print. The bars' own mean layer 2/3 z in the bottom-up runs, averaged over seeds, is 0.13 to 0.20 across the probes, at or below Gamma = 0.2, so a primed blank scene staying under Gamma is a weak contrast there. The largest off-bar z in the bottom-up runs is 0.38 to 0.39, above Gamma. Where that activity sits was not examined.

## Relation to RDR-101

The probes run on `core5-cg4` at K = 2 only. RDR-101 (bead lamina-82r, an open P1 epic) changes the same circuit to K = 12 with cross-orientation controls. A matching-rule verdict here does not carry to K = 12; the RDR-101 runs would have to repeat the probes.

## Not done

No RDR drafted. The multiplicative-gating check is not run. The kernel-reach check covers the W+ kernel for r = 1 to k = 1 only; the W- and r = 2 kernels are not read. No test asserts these results; the probes write files and make no comparison with a threshold.

Open follow-ups: lamina-0v8 (V21 = 0 and direct-attention controls, per-pixel profile; the near-nonmatch run is done), lamina-xf8 (print setting, measured in the section of 2026-12-24), lamina-1qb (unused leads from the full-read ledger).
