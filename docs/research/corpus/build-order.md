# Build order for published ports

This page orders the published-model ports assessed as candidates for lamina, and the rechecks of the seven circuits lamina already ports. It rests on `port-ranking.md`, on one assessment per candidate written from page-checked notes and the kit source, and on a survey of the existing circuits. No code was run, the PDFs were not reopened, and the costs are estimates from single-agent assessments that have not been reviewed.

## How the order was chosen

The project direction is published circuits first, toward one kit that sees (contour grouping, filling-in) and stores and recalls sequences, with resonance between list chunks and working memory. The criteria below were applied in this order.

A candidate needs a printed quantitative target that a fidelity test can assert. A qualitative target, or a number that is only a printed formula, moves it to the next section.

Its headline must have no blocking or expensive gap. Moderate gaps that are calibrations are marked as such.

The kit change must be small: none, or one new term or role kernel.

It should check or unlock something lamina already has, or supply a storage or resonance mechanism the direction needs.

Dependencies are followed as the assessments state them. Effort breaks ties.

A recheck of an existing port ranks beside the new builds, because an unrecorded choice in a shipped circuit is a known unknown.

## Recommended order

| Order | Work | Effort | Gaps by cost | Kit change | Fidelity target | Why here |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | KG14 recheck and fidelity test, Kazerounian and Grossberg 2014 (1.12.330) | medium | 4 moderate, 7 cheap, none blocking | none for printed equations; new test class | counts 64 to 3609 (p. 8); winners (pp. 13 to 15) | Exact printed counts on the list-chunk direction, in a port already shipped |
| 2 | LIST PARSE recheck, Grossberg and Pearson 2006 (1.12.455), a second record of 1.12.454 | small | 2 moderate, 4 cheap for Figure 6 | none on this path | read-offs 92, 85, 85, 78, 72, 79 (p. 22, fitted); unfitted Figs 8a and 8c | Small, no kit change; settles unrecorded read-out and start-state choices |
| 3 | Lightness recheck, Hong and Grossberg 2004 (1.12.306) | small | 2 moderate, 6 cheap | none | anchored ratio 0.94 against 0.67 (p. 7); Fig A1A (p. 16) | Small and quantitative, in the absolute-lightness layer that filling-in needs |
| 4 | STORE, Bradski, Carpenter and Grossberg 1994 (1.12.271), new build | medium | 1 moderate, 1 cheap | one role kernel on existing Shunt (e = 0), Total and RateGate | S = 1.662 and 1.242 at B = 0 (p. 5); invariance (eq 11); bow rule (eq 23) | Sequence storage with analytic targets. Correction, 2026-12-24: built with no kit change, from Layer4 and Layer6 (see the section below) |
| 5 | Filling-in recheck, Fang and Grossberg 2009 (1.12.437) | not assessed | 12 missing items, no costs | not assessed | not assessed | The seeing step of the direction; survey rates the recheck high impact; first step is a page check of eq 8 |
| 6 | ARTPHONE, Grossberg, Boardman and Cohen 1997 (1.12.311), new build | medium | 1 moderate, 6 cheap | two kit changes (gain term, gated rate estimator), each with a K record | 150 ms geminate-cluster gap (p. 15); boundaries near 70 and 200 ms (p. 5) | Resonance at list-chunk level; two kit changes put it after STORE |
| 7 | VITE recheck, Bullock and Grossberg 1988 (1.12.363), trajectory area of ListParseMotorCircuit | small | 1 moderate, 2 cheap in the headline | none for the core; GO onset needs a test write or a small GO layer | closed forms A15, A17, A18 (pp. 39 to 40); overshoot errors (p. 33) | Small and closed-form, but it is the execution end of the list path, not its storage core |
| 8 | LAMINART recheck, Raizada and Grossberg 2001 (1.12.354) | not assessed | 10 missing items | not assessed | attention result of the Fig 5 run | High impact on attention; two unprinted choices decide it |
| 9 | cARTWORD recheck, Grossberg and Kazerounian 2011 (1.12.302) | not assessed | 10 missing items | not assessed | restoration under random noise (open miss) | Confirms a known miss; high on the headline, low on constants |
| 10 | ART 1 match recheck, Carpenter 1987 (1.89.21) | not assessed | 14 missing items | not assessed | none assessed | Low on the KG14 path; its Fig 6 constants are unprinted |

Items 1 to 3 need no kit change, and each checks a circuit lamina already ships. Item 4 is the first new build, and it needs one role kernel and no new term.

## Not recommended now

| Work | Deciding reason |
| --- | --- |
| Grossberg and Grunewald 1996 (1.12.494) | Its only printed number is the eq (1) to (2) map. The Figure 11 test is qualitative, and the Figure 4 comparison needs Hirsch and Sherrick 1961, which is not held. |
| Chelian and Carpenter 2005 (DISCOV, 1.89.19) | No quantitative target; the assertable result is a three-level bin pattern. K is free in (1, 27.85), so a pass would be a fit. |
| Carpenter et al. 1992 (Fuzzy ARTMAP, 1.89.35) | The circle run is algebraic, which conflicts with the ODE fidelity rule, and the crosswalk excludes classifiers. A project decision comes first. |
| Ajemian et al. 2001 (1.12.273) | Off the direction (motor coordinates). Needs a non-shunting readout and a two-thirds speed law whose source is not held. |
| Bullock and Grossberg 1991 (FLETE, 1.89.34) | Off the direction (spinal motor output). The headline depends on calibrated S, rho and delta. |
| Pack, Grossberg and Mingolla 2000 (MST, 1.12.340) | Off the direction (motion). Its curves are calibrated fits, and it needs a new speed-tuning term. |
| Grossberg, Pribe and Cohen 1997 (CPG I, 1.12.411) | Off the direction (rhythm generator). The record says oscillation needs a small E, yet every printed run uses E = 1.0. |
| Pribe, Grossberg and Cohen 1997 (CPG II, 1.12.410) | Off the direction. Integration and Delta t are unprinted for the headline, and the limb model for a quantitative fit is expensive. |
| Tan 1995 (ARAM, 1.12.268) | Two blocking gaps: the iris data is not held, and the recall readout is not printed. It is also a classifier. |
| Carpenter and Grossberg 1990 (ART 3, 1.89.22) | Large effort, and the assessment says to build it after ART 2 (1.89.25), which was not assessed here. A, B and eps are unprinted. |

## What each existing port's recheck would look at

| Circuit (tumbler) | Unrecorded choices | Known misses | Recheck value |
| --- | --- | --- | --- |
| cARTWORD (1.12.302) | Run length and stopping rule for Fig 6 | Restoration under random per-step noise; the port uses deterministic noise (OR-5) | Confirms the open miss. High on the headline, low on constants |
| LIST PARSE (1.12.454) | Start state of layers 4 and 6; volition reset F; echoic read-out of Fig 6a; Layer 6 gain b (0.2 or 0.7, both kept); noise variance or SD | Serial-recall error pattern of the Figure 7 study (Henson et al. 1996; RDR-094) | Settles the b and noise conflicts. Medium |
| KG14 (1.12.330) | p_|J| at J = 1; noise draws behind the learning results | Fig 6A miss at t = 1.49: size ratios and spread differ from the figure (RDR-094) | Gains are unprinted, so a recheck would not close the miss. Medium |
| LAMINART (1.12.354) | Attention Gaussian grid spacing; Fig 5 start state, geometry and run length; V2 scope (V1 only, or a V21 term in eq 14) | RDR-095: G4 and G5 miss at all 93 samples. RDR-097: V2 runaway, weak attention, broken symmetry | High on the attention figure. RDR-096 may settle V2 scope; it was not read in full |
| Lightness (1.12.306) | Mondrian layout and reflectances for Fig 9B; which anchoring form gives Fig 9; dynamic start state | The port's own display checks: L3 top patch at 0.781 against a band from 0.8 | Medium to high on Fig 9B. Layout and anchoring form decide the steepness |
| Filling-in (1.12.437) | mu and nu assignment; grid size and stimulus geometry; target cell in eq 8 and eqs 35 and 36 | The port's own F3 boundary scores (105 of 138 at cap 2500), not a figure | High on the filling-in output. Check eq 8 first, since it could change the equilibrium |
| ART 1 match (1.89.21) | Lin and Segal constants (absent, unused); gain and vigilance for Fig 6; Fuzzy ART gamma and theta | None against a figure in the RDRs read | Low on the KG14 path. The choices are design readings, not figure fits |

The VITE trajectory area is not in the existing survey. Its recheck is item 7.

## Per-candidate detail

### 1. KG14 (1.12.330)

Targets: counts 64, 205, 516, 1099, 2080 and 3609 (p. 8); redundant counts 128, 192, 410 and 615 (pp. 13 and 14); winners for inputs 1 to 1-2-3-4 (pp. 13 to 15); 205 sequences to unique chunks, and 59 to 66 percent in the weaker condition (p. 16); supervised resets 7, 3, 1, 1, 1 (p. 17).

Gaps: E, F, L and H in eq 6 are moderate. They are already calibrated in `Kg14Params.CHOSEN`, so sweep each against the winners and the 59 to 66 percent fraction. Cheap: the singleton weight in eq 8, the feedforward sum over k not equal to i (run the all-cells reading too), the integrator (test RK2), dt (sweep 1/4 to 1/16), noise draws (seeded sweep), and start values of c and Z.

Kit: none for the printed equations. The test is a new class in the kg14 tree. The all-cells reading needs a kit-level change.

Dependency: the RDR-094 calibration record, and 1.12.322, which is not held.

Risk: the learning results test the calibrated set, not the paper. Do not assert the Figure 11 trial counts (77, 144, 221, 298, 442), which do not fit a 205-sequence cycle.

### 2. LIST PARSE (1.12.455, closed into 1.12.454)

Targets: Figure 6 read-offs (PDF p. 22), fitted, so a pass shows consistency. Unfitted: Figure 8a (list length) and Figure 8c (delayed recall). For 8c the text gives a plateau near 20 percent after about 9 s, and the figure reads 17 to 18 percent after about 8 s.

Gaps: the read-out rule is moderate; use the printed threshold 0.165 (eq 13). Noise variance against SD 0.015 is moderate; refit on the printed grid of 0.01 to 0.025 and record the choice. Cheap: start of X and Y (check over 0 to 0.05), the RK4 step, C_m and gamma_leak (not needed unless eq 1 is rederived), and cue timing. The IFR rehearsal is expensive and outside the headline.

Kit: none on this path. Dependency: the existing ListParse classes; the JSON counts must be corrected first, since they disagree with the note.

Risk: the headline is a fit. Fix the tolerance before the run.

### 3. Lightness (1.12.306)

Targets: Fig 7 ratio of 0.94 against 0.67 (p. 7, stimulus on p. 20); Fig A1A shift curves from A3 to A5 with the Table 1 constants (p. 16), which are algebraic; Fig 9B steepening from 2 to 5 to 10 patches, as a monotone check only.

Gaps: patch reflectances are moderate; read the Gilchrist 1999 points from 1.12.567 first. The anchoring form is moderate: run both the dynamic A19 and the shortcut A27 to A31 on the 10-patch display. Cheap: layout (closed by `LightnessStimuli.articulation`), start values, integration method, time step (forward Euler on A2 needs dt near 1e-3, so use `advance()`), and stopping rules.

Kit: none. Risk: the articulation match is qualitative, and the layouts are harness choices. Fig A1A does not exercise dynamic anchoring.

### 4. STORE (1.12.271)

Targets: eq (6) at B = 0 gives S = 1.662 for A = 1.1 and 1.242 for A = 0.3 (p. 5). The eq (11) invariance holds across later inputs (p. 6). The eq (23) bow rule is checked against each Fig 4 cell by ordinal agreement with eq (16). Fig 3 bows at 4, and at 7 and 2, are ordinal checks on STORE 0 (p. 5).

Gaps: integrator, dt and run length are cheap; use `CorticalModule`'s Euler, halve dt and double the run. The input durations alpha_i and beta_i are moderate; choose durations that let F1 and F2 relax, with 0.75 and 25 printed elsewhere as candidates.

Kit: one new role kernel for F1 (e = 0, eq 2 or 7) and F2 (eq 3), on Shunt, Total and RateGate. Layer4, Layer6 and Layer23 are not reused, and e = 1 gives a different model. Correction, 2026-12-24: STORE 1 and 2 were built with no kit change and no new role kernel. F1 is a Layer4 and F2 a Layer6, each with the e = 0 shunt, RateGate and Total as they stand (docs/store/README.md; RDR-107).

Dependency: the kit stepper. The link to 1.12.330 eqs 2 and 3 was read from a citation and not checked on that page. Risk: Fig 4 is an image with no numbers, so the match is visual unless the durations are fixed.

### 5. Filling-in (1.12.437)

No candidate assessment. Check eq 8 first for whether its numerator includes the target cell, then eqs 35 and 36, since the same question applies. Then check the mu and nu assignment (eqs 6, 28, 47, 53) and grid size, which set the diffusion scale. Effort and target were not assessed.

### 6. ARTPHONE (1.12.311)

Targets: a 150 ms gap between geminate and cluster curves (p. 15); mean RMS error of 14 percent (p. 15); boundaries near 70 and 200 ms (p. 5); Fig 8 within 1 SD (p. 9). No tolerance is printed, so declare one before the run.

Gaps: the pulse amplitude is moderate, about 0.1 a.u. from the plots; calibrate it to the printed boundaries and record it as calibrated. Cheap: epsilon (confirm across a decade), the RNG seed (average several), the time unit (ms), and the parameter sets (Fig 7 set, with Fig 10 as a check). The orienting subsystem (eqs 12 to 14) is left out.

Kit: the gain term g = chi + phi r^eta (eq 2) and a gated rate estimator (eqs 9 and 10), each a kit change with a K record and bit-identity check; plus an event-scheduler protocol and an RK4 path or a documented Euler substitution. Correction, 2026-12-24: ARTPHONE was built with no kernel, term or layer of the kit changed (docs/artphone/README.md, lines 21 to 23), at the kit's Euler step of dt = 0.005 units (OR-2). One model time unit is 10 ms, not 1 ms (OR-1), and that is the time unit the record uses (RDR-108).

Dependency: correct the port JSON, which omits epsilon, the step unit and the parameter-set conflict. Risk: the paper says it fits no free parameters but also that the curves are "fit to the data", so the port must state what it chose.

### 7. VITE (1.12.363)

Targets: the 20 and 60 unit profiles superimpose after rescaling (Fig 19, p. 25), which is a homogeneity result; the A15 closed form and A17 and A18 (pp. 39 to 40); overshoot errors .084, .170, .349 and .700 (p. 33). The dP/dt peaks of about 69 and 208 need G0.

Gaps: G0 is moderate; calibrate it to the Fig 19A peak and share it with Figs 20 to 22. Integration and run length are cheap: explicit Euler, with dt chosen by convergence to A15, and the p. 25 time unit confirmed. The Fitts and PUP constants are blocking, and the Table 3 latency is expensive; both are outside the headline.

Kit: none for the core or the Eq 7 to 9 cascade. The GO onset for gamma = 0 needs a test-only write or a small GO layer. Do not reuse the gLayer lag in `ListParseMotorCircuit`.

Risk: the superposition holds for any alpha, G0 and integrator, so Fig 19 alone would pass a wrong model. The time unit is the main unknown.

### 8. LAMINART (1.12.354)

No candidate assessment. Check the attention Gaussian grid spacing and the V2 scope of Fig 5 first. Both are unprinted and both bear on the attention result. The known misses are circuit findings, and constants will not close them.

### 9. cARTWORD (1.12.302)

No candidate assessment. The Fig 6 run uses deterministic noise, so the paper's random-noise restoration is untested. A recheck would confirm that open miss and record the run length and stopping rule, which are unrecorded.

Correction, 2026-12-24: the gate run uses deterministic noise, and random noise was already tested apart from it. See the recheck results below.

### 10. ART 1 match (1.89.21)

No candidate assessment. The Fig 6 constants (rho, M, N and gain) are unprinted, and the port's choices are design readings, so a recheck is unlikely to find a fit.

## Limits

No code was run and no test was written. The effort words and costs are the assessments' estimates. The assessments were written by single agents from page-checked notes and the kit source, are unreviewed, and the PDFs were not reopened. Some name kit bodies they did not read, including `pathway/TermSet`, `Modulatory` and `ModulatorySet`.

Filling-in, LAMINART, cARTWORD and the ART 1 match have no effort or target assessment, so their places rest on direction and recheck value alone. The duplicate status of 1.12.455 is taken from the crosswalk as the assessment quotes it; the crosswalk was not reopened.

Hirsch and Sherrick (1961), the Iris data, Lacquaniti et al. (1983) and the masking source 1.12.322 are not held. ART 2 (1.89.25) was not assessed. Two project decisions stand outside the order: whether classifiers belong in lamina, and how the ODE fidelity rule applies to algebraic models.

## Recheck results, 2026-12-24 (items 8 to 10)

None of the three was graded or registered in the ledger, and no constant or default was changed.

Item 8, LAMINART. The attention Gaussian has no second spacing to try: the lattice has one cell per raster pixel.
With V2, attention on Fig 5 only suppresses, as RDR-095 recorded. With V1 alone the attended position rises on Figs 4
and 5 (+0.026 and +0.017 at cell 5) and the sum over cells is positive; the rise is local and does not travel along
the contour. The table and the reading are in `docs/laminart/README.md`.

Item 9, cARTWORD. Random per-step noise was already tested at reading A (`CartwordFigs567Test.randomNoiseRobustness`,
20 seeds: 11 restored on Fig 6, 8 on Fig 7), and the capability record scores the default with jittered timing. The
run not yet made was the printed readings (OR-8, OR-18) at the printed amplitude on the exact figure timing:
`randomNoiseAtThePrintedReadings` gives 13 of 20 restored on Fig 6 and 7 of 20 on Fig 7. Every seed perceives one
whole word, and the noise draw decides which. The miss stands at both readings. The run length is a fixed 600 ms
with no stopping rule.

Item 10, ART 1 match. `Art1MatchRecheckTest` drives the production `MatchReset` with the overlap match, binary
patterns and full winner activity. Two printed properties hold: at vigilance 0.8 an overlap of 8 of 11 resets and
14 of 17 does not, and a subset template scores its share of the input. One does not: a template that contains the
whole input scores 1 in the paper, so it never resets; the port scores 0.535 for an input of 4 items in a template
of 8, and resets at vigilance 0.9. The cause is that the port normalizes both patterns to sum 1 before the match.
The test asserts the port's value as a recorded departure. The KG14 teacher, recall and scale harnesses use the
identity match and do not read a template; `Kg14CapabilitySearch` uses the overlap match.

## Candidate after the order: ARTWORD, Figures 10 to 14 (1.12.460 and 1.12.389)

The ten items above are done. ARTWORD (Grossberg and Myers) was ranked by its Section 7 fit, which needs eight unprinted
values, and was not assessed for this order. This section assesses a smaller target: the resonance and hand-over figures,
10 to 14. The Section 7 fit, any link to KG14's chunk field, and any code are outside it.

### The rule, written before the pages were read for this assessment

What was known at this point came from the paper's notes and `docs/research/laminar/resonance-donors.md`: the figures show
curves without printed numbers, the input amplitude is not printed and reads about 0.05 off a plot, and no start state is
printed.

Build only if all four hold. If any fails, the candidate is dropped and nothing is built.

1. Every equation, constant, weight and input time behind Figures 10 to 14 is printed, except the input amplitude, the start
   state and the integration step. Each of those three can be fixed by a stated rule that does not look at the result.
2. The figures support a test, stated before any run, that a wrong circuit could fail: which chunk is active and when, read
   off the plot with a stated reading error, and a condition in the paper where the effect is absent.
3. One circuit with one set of constants covers all five figures, apart from the changes the paper itself states.
4. The equations map to existing kit parts, with at most one new term.

### Result, 2026-12-27: part 1 fails, so by the rule the candidate is dropped

Pages are PDF pages of 1.12.460, viewed as images: 34, 36, 37, 40 to 43, 46, 53, 54 to 57. Page 58 was read as text. The
second copy, 1.12.389, prints eq A1 in the same form (its note, PDF p. 60). No simulation was run; the numbers below are
closed-form hand checks against values read off the plots.

| Part | Holds | Why |
| --- | --- | --- |
| 1. Inputs printed | no | Two gaps outside the three allowed, and Figure 14's input times are incomplete (below) |
| 2. A test that can fail | yes | Figure 12 (p. 40): GREAT resonates at silences of 65 and 70 ms and not at 60 or 75 ms, with a 34 ms /t/. Figure 10 against 11A is the control: no top-down signal, no resonance |
| 3. One circuit | yes | One set of constants (p. 57). The stated changes are the top-down gain, 0 then 3, and for Figure 14 a third chunk and one weight |
| 4. Kit parts | yes, on reading | `Layer6` has the Heaviside on its own activity that eq A1 needs (`Modulatory`); the chunk's gated self-excitation is `HillTimesGate`, its inhibition `DenseMasking`. No new term was found to be needed; nothing was assembled |

What part 1 lacks:

- The time unit. The constants have none. With an input of 0.05, as drawn in Figure 9, the first item reaches 0.18 at 62 ms
  as plotted only if one unit is 10 ms (0.183; at 1 ms it is 0.61). The gate's recovery in Figure 11B gives the same unit:
  0.00096 per ms, against 0.001. ARTPHONE needed 10 ms too (RDR-108, OR-1).
- The nonspecific inhibition in eq A1. As printed, it sums raw chunk activity with weight 1. The item in Figure 9 decays at
  0.0021 per ms, which is the passive decay alone; the printed sum would add at least 0.0035. So the printed equation does
  not give Figure 9 or 10. Summing only activity above each chunk's output threshold would agree with both, and with the
  statement on p. 35 that Figure 11A starts the same as Figure 10. That reading is inferred, not printed.
- Figure 14. The parameter list gives no silence, no /t/ duration, and no onsets for the last two items.

Both of the first two gaps are found from Figure 9, which is not one of the target figures, and neither uses Figure 12 or 13.
A narrower port, Figures 10 to 13 with these two readings recorded as open readings, would therefore still have Figure 12
as an untouched test. That is a change to the rule after the pages were read, so it is a separate decision and is not made
here.

### Check on Figure 9, 2026-12-27: the narrower port has no basis either

The hand checks above covered the item curve only. Before an RDR was drafted for the narrower port, the whole of Figure 9
was simulated: two chunks, one item, no top-down signal, one unit as 10 ms. The expectation written before the run was
chunk peaks near 0.084 and 0.072 and a crossing near 260 ms. Figures 10 to 13 were not run.

| Figure 9 | Plotted (p. 34) | Printed equations, thresholded inhibition | Printed equations as printed |
| --- | --- | --- | --- |
| /g/ item, peak | 0.18 | 0.183 | 0.167 |
| GRAY chunk, peak | 0.084 | 0.750 | 0.743 |
| GREAT chunk, peak | 0.072 | 0.030 | 0.029 |
| GRAY at 500 ms | 0.018 | 0.554 | 0.553 |
| GRAY falls below GREAT | about 260 ms | never | never |

In the simulation GRAY suppresses GREAT and then holds itself up by its own feedback. In the plot both chunks stay small
and decay together. Input amplitudes of 0.04 and 0.06 give the same outcome. Two separately written integrations agree
(Runge-Kutta of order 4 and of order 2); the second is `method/artword-figure9.py`.

A check without integration agrees. Put into eq A2, the values plotted at 100 ms (0.077 and 0.067) make GREAT fall by
about 0.04 per 10 ms; the plot falls by about 0.003. Eq A2 linearized at the plotted values has a growing direction at 70,
100, 200, 400 and 500 ms, so the two chunks would separate there, whatever the time unit.

So the printed equations and constants of the chunk field do not give Figure 9. The cause is not known: it may be a
misprinted constant, a term that differs in the authors' code, or an error in this reading of the pages. This corrects two
statements above. Thresholded inhibition fits the item in Figure 9 but not the figure, and Figure 9 cannot fix the open
readings for a port. No RDR was written. Trying constants until Figure 9 appears would be fitting, and was not done.

The published version was checked the same day: Psychological Review 107 (2000), 735-767, pages 750 and 765 to 767 viewed
as images. Its eqs A1 to A5, its Section 6 constants and its Figure 9 are the same as the report's, so the simulation above
stands for it too. A search of GitHub, ModelDB and the web found no ARTWORD code and no published correction. ARTWORD is
dropped; the authors' own code would be a reason to reopen it.

## Candidate: Yazdanbakhsh and Grossberg 2004 (1.12.298), contour grouping

Screened because LAMINART's shape figures are still missed and this paper has few unprinted items and is a laminar vision
model.

### The rule, written before the pages were read for this screen

What was known at this point is the paper's row in `port-ranking.md`: the headline, Figure 3, is a ring of 40 cells of
layers 6 and 4 with delays, without bipole cells (the long-range layer 2/3 cells that group contours in LAMINART); four
items are not printed (the half-width M of the inhibitory sums, the history of the delayed terms before the start, the
random initial activity, and the run length).

The parts are checked in this order. The paper is dropped at the first that fails, and the later parts are not checked.

1. It bears on the gap. At least one simulated figure has layer 2/3 bipole grouping across a gap or between separate
   inducers, and shows a result about which cells group or how strongly. A result about the timing of already active cells
   alone does not count.
2. Every equation, constant, kernel and input behind that figure is printed, except the four items above and the step. Each
   of those can be fixed by a stated rule that does not look at the result.
3. The figure supports a test, stated before any run, that a wrong circuit could fail, with a condition where the effect is
   absent.
4. The equations map to existing kit parts with at most one new term.
5. The printed equations, in a small script, give one figure that is not the test figure, within the reading error of the
   plot. The expected values are written before the run. No constant is adjusted to reach them.

### Result, 2026-12-27: part 5 fails, so the paper is dropped

PDF pages 10 to 17 of the technical report were viewed as images.

| Part | Holds | Why |
| --- | --- | --- |
| 1. Bears on the gap | yes | Figure 6 (p. 13): with bipole cells, cells 18 to 23 stay active without input (b); without bipole cells they fall silent (c) |
| 2. Printed | yes, with one conflict | The sum in eq 5 is printed as running to B, which is 1; the text on p. 17 gives 9 cells a side |
| 3. A test that can fail | yes | Figure 6b against 6c |
| 4. Kit parts | not settled | Every signal is delayed, by 1 ms and by 2 ms per cell of distance. Whether the kit needs more than one new term for that was not checked |
| 5. A figure that is not the test | no | Figure 3 does not follow from eqs 1 to 4 (below) |

Part 5 was taken before part 4 was settled because it needed no simulation to decide. In eq 2 an interneuron decays at
rate 1, its input is at most 0.6 and its only other term is inhibition, so from a start of at most 0.8 it cannot pass 0.8.
Figure 3 plots it between 3 and 9. In eq 1 layer 6 has input 5 and no inhibition, so it settles at 0.83 or above. Figure 3
plots it between 0.07 and 0.21. Neither limit depends on the time unit.

| Figure 3, late cycles | Plotted (p. 10) | Printed equations |
| --- | --- | --- |
| Layer 4 | 0.01 to 0.42 | 0.83, flat |
| Layer 6 | 0.07 to 0.21 | 0.85, flat |
| Layer 4 interneurons | 3 to 9 | 0.49, flat |
| Oscillation | period about 130 ms | none |

The run is `method/yazdanbakhsh-figure3.py`, with the unit as 1 ms or 10 ms and M as 9 or, at 10 ms, 19. With the unit as
1 s the cells have not settled by 1,200 ms, but there is no oscillation then either and layer 6 is at 0.84 or above. The
cause is not known. Figures 5 to 7 were not run and no constant was changed.

The journal version, Neural Networks 17 (2004), 707-718 (doi 10.1016/j.neunet.2004.06.005), was read later the same day
(pp. 712 to 717 viewed as images). It prints the same eqs 1 to 4 (there A1 to A4), constants, delays, step and Figure 3, so
part 5 fails on it too. Its eq A5 also runs the sum to B. The one difference found in the equations is that eq A5 leaves out
the rectification brackets of the report's eq 5, which Figure 3 does not use. The paper is dropped in both versions.

## Candidate: Hansen and Neumann 2008 (1.12.490), contour integration

Screened for the same gap, LAMINART's missed shape figures. The two candidates before it failed because their printed
equations do not give their own figures, so that check now comes first.

### The rule, written before the pages were opened for this screen

What was known at this point is the paper's rows in `port-ranking.md` and `port-state.md`: equations on pp. 4 to 7, 16, 20
and 21, solved at equilibrium over 12 cycles. Six items are not printed: luminance, side and position of the headline
square, the noise draw, the order of updates in a cycle, and the truncation and the normalization of the kernels. X_theta
in eqs 15 and 18 is undefined, and eq 11 read literally is a step.

The parts are checked in this order. The paper is dropped at the first that fails, and the later parts are not checked.

1. A figure from the printed equations. The figure is the one with the fewest unprinted inputs that shows a model response
   and is not the figure proposed for the test in part 3. The figure, the values read from it and the reading error are
   written down before the run. Unprinted items are fixed by stated rules before the run: kernels are normalized to sum 1
   and cut at 3 standard deviations, and updates use the previous cycle's values. If the figure is missed, each of these
   rules may be replaced once by its plain alternative (peak 1, 4 standard deviations, updates in place), all outcomes are
   reported, and the part holds only if one combination gives the figure. No printed constant is changed.
2. It bears on the gap. At least one simulated figure shows contour elements grouped, or strengthened, by long-range
   interaction across separate elements.
3. That figure supports a test, stated before any run, that a wrong circuit could fail, with a condition where the effect is
   absent.
4. The equations map to existing kit parts with at most one new term.

If this paper is dropped, no further contour paper is screened under this rule.

### Expected values for part 1, written before the first run

Pages 4 to 21 were viewed as images. The figure is Figure 16, left (p. 15): orientation significance (eq 20) of a square of
contrast 0.1, averaged over 100 noise draws. Contrast and noise are printed and the average removes the dependence on the
draw. Figure 6, a bar with and without colinear flankers, is the one a port would be tested on.

Read at 300 dpi against the axis ticks, to about 0.005:

| Noise | Contour, cycle 0 | 1 | 2 | 12 | Background, cycle 0 | 12 |
| --- | --- | --- | --- | --- | --- | --- |
| 10% | 0.555 | 0.724 | 0.788 | 0.832 | 0.335 | 0.34 to 0.35 |
| 20% | 0.537 | 0.700 | 0.768 | 0.820 | 0.335 | 0.34 to 0.35 |
| 50% | 0.495 | 0.648 | 0.725 | 0.791 | 0.335 | 0.34 to 0.35 |
| 100% | 0.427 | 0.547 | 0.625 | 0.691 | 0.335 | 0.34 to 0.35 |

Part 1 holds if every value is within 0.02. That is wider than the reading error because the place of the patches is not
printed. Cycle 0 is the complex cells alone, so it checks eqs 1 to 4 without the loop.

Fixed for the run: the square is 64 pixels, centred, as measured on Figure 4. The contour patch is 2 by 40 pixels across the
middle of the top edge and the background patch is 2 by 40 pixels, 64 rows above it, the size Figure 14 gives. The mean over
the two-pixel stripes on all four sides, Figure 12's definition, is reported beside it. The page contradicts itself on eq 11:
as printed the filter ends at once at 25 pixels, while the text and Figure 2 show a smooth decay. Both readings are run, with
the printed one first; the other is a Gaussian of the printed width that starts at 25. The script is
`method/hansen-figure16.py`.

### Result, 2026-12-27: the four parts hold

| Part | Holds | Why |
| --- | --- | --- |
| 1. A figure from the printed equations | yes, for one combination of the unprinted choices | Figure 16, left: every value within 0.02 (below) |
| 2. Bears on the gap | yes, for strengthening only | Figure 6 (p. 9): two colinear flankers raise the response to a separate central bar by about 7% |
| 3. A test that can fail | yes | Figure 6: flankers raise the response, a random texture lowers it by about 6%, both together give a rise smaller than flankers alone; the bar alone is the condition without the effect |
| 4. Kit parts | yes for the terms, by reading the kit and not by building it | Eqs 7 and 14 are `EquilibriumLayer` with ceiling 10 and e = 1, and with ceiling 0.001 and e = 0; `Linear`, `Product` and `WeightedSum` cover their inputs |

Part 1 with 100 draws, the average the paper uses. Simulated values, with the plotted ones in brackets:

| Noise | Contour, cycle 0 | 1 | 2 | 12 | Background, cycle 0 | 12 |
| --- | --- | --- | --- | --- | --- | --- |
| 10% | 0.554 (0.555) | 0.718 (0.724) | 0.782 (0.788) | 0.826 (0.832) | 0.332 | 0.334 |
| 20% | 0.535 (0.537) | 0.695 (0.700) | 0.764 (0.768) | 0.815 (0.820) | 0.332 | 0.337 |
| 50% | 0.490 (0.495) | 0.641 (0.648) | 0.717 (0.725) | 0.783 (0.791) | 0.332 | 0.344 |
| 100% | 0.418 (0.427) | 0.530 (0.547) | 0.607 (0.625) | 0.672 (0.691) | 0.332 | 0.348 |

These are for kernels that sum to 1, a cut at 4 standard deviations, updates in place, and eq 11 as printed. Of the 16
combinations it is the only one that passes. The rule's first choice, updates from the previous cycle with a cut at 3, fails:
it reaches the plotted cycle 2 about one cycle late. A cut at 3 with updates in place misses only at 100% noise, by up to
0.030. Kernels with peak 1 fail everywhere, with contour significance below 0.1 after the first cycle. The smooth reading of
eq 11 also fails, although it is the one that matches the text and Figure 2.

The values at 100% noise are all low, by 0.009 to 0.019, against a standard error of about 0.005 over 100 draws. The cause is
not known. A first run with 10 draws missed there by up to 0.031, and it was repeated with the paper's 100 draws. The mean
over all four sides of the square is about 0.05 lower than the plot in most cells, so the pass also depends on the patch.

The right panel, contrast 0.2, was not part of the rule and was read after its run. The same combination gives 0.565, 0.554,
0.535 and 0.503 at cycle 0 against about 0.56, 0.55, 0.54 and 0.51 plotted, and 0.803, 0.791, 0.772 and 0.743 at cycle 12
against 0.81, 0.80, 0.78 and 0.75.

Limits for a port:

- The model strengthens activity that is already there and cannot fill a gap that has no input. The paper says so (pp. 6, 18).
  It can therefore not stand in for LAMINART's completion across a gap, and it is not known to help with the missed shape
  figures.
- Figure 6's stimuli are only drawn. The sizes, spacing, contrast and texture are not printed, so a test can use the signs and
  the order of the responses, and not the percentages. Figure 6 was not run.
- The kit refuses a loop between equilibrium layers and a sum over another sum's output within its equilibrium stage, and the
  paper's 12-cycle loop has both. A port would integrate eqs 5 and 13 instead, which have the same resting state, or would
  need a change to the step. Neither was tried.

### Decision, 2026-12-27: shelved

The paper passes the screen and is not ported now. The rule asked whether it bears on the gap and did not ask what lamina
already does. LAMINART at the `core5-cg4` setting, five settings off print, already raises a target between flankers, lowers
it among bars of the same direction, fills gaps of 3 to 5 cells and finds a path among distractors
(`docs/laminart/capability/README.md`). A port would overlap it, would not fill gaps, and has no reader in the project. It is
worth another look if contours in heavy noise or LAMINART's run time become an obstacle; neither was measured here.

## Candidate: Bradski, Carpenter and Grossberg 1992 (1.12.256), lists with repeated items

### What lamina already has, checked first

- `StoreCircuit` (RDR-107) is the 1994 STORE model of the same authors. It has one cell per item, so a repeated item is not
  covered.
- LIST PARSE as printed merges a repeated item: 0.000 exact order at 4 and 5 items (P4, `docs/list-parse/performance/README.md`).
- `ListParseRankCircuit` gives each occurrence a cell of its own, by counting onsets, and P4 is then met. Its equation forms
  are from Grossberg and Repin 2003 and Silver et al. 2011. Those papers print no values for it, so its constants are
  engineered, and three parts of the printed form are changed.

What is missing is therefore a published rule, with printed constants, that decides which cell a repeated item goes to. The
storing itself is not missing.

### The rule, written before the pages were opened for this screen

What was known at this point is the paper's row in `port-ranking.md`: the headline is Figure 5 (p. 7), the entry of BABBCA
and the final patterns of four sequences with repeats, from eqs 1 and 2 at A = 0.01 and B = 0.7. Input durations, intervals,
the method, the step and the stopping rule are not printed.

The parts are checked in this order. The paper is dropped at the first that fails, and the later parts are not checked.

1. It supplies what is missing. The paper prints equations or a wired circuit that assign each occurrence of an item to a cell
   from the input alone, with its constants. If the cell is given from outside the equations, the figure is STORE with more
   cells and the paper adds nothing.
2. A figure from the printed equations. Figure 5, with values read from the page before the run, within the reading error.
   Unprinted times are set so that every activity settles in each interval; the step is halved once to check it. No printed
   constant is changed.
3. The figure supports a test that a wrong circuit could fail, with a condition where the effect is absent.
4. The equations map to existing kit parts with at most one new term.

### Result, 2026-12-27: part 1 fails, so the 1992 report is dropped

Pages 3 to 8 were viewed. The report does print a mechanism: a winner-take-all field for each item, whose winner feeds a new
STORE cell and is then held off by feedback (Fig. 4 p. 7, eq 6 p. 8). It does not print the threshold T or the range of the
random input strengths, and eq 6 prints the feedback as y_i inside a sum over k not equal to j, which is not the cell-by-cell
feedback of Fig. 4. Its simulations are said to use eqs 1 and 2 (p. 8).

The 1994 paper that lamina's STORE comes from prints the same mechanism as STORE 3 WTA (eqs 24 to 26, p. 475), with the
feedback term set right and with no numbers in its parameter table (p. 476). So the 1992 report adds nothing to a paper
already in use.

## Candidate: STORE 3 PGS, in the 1994 paper (1.12.271, pp. 476 to 478)

The 1994 paper has a second mechanism, the position gradient shift. It counts onsets of an item and moves the winning cell
along by one for each repeat. RDR-107 left all of STORE 3 out. Its reasons for this half were the unprinted reset of the
counter and the sign of I^c in eq 26. Table 2 (p. 477) prints every constant. A run that starts from zero needs no reset.
Eq 26 has lost a character, and eq 3 of the same paper prints 1 - I. Fig. 11a draws the two gradients as [I - eta+ j]+ and
[Lambda - eta- j]+, which settles eqs 30 and 31.

### The rule and the expected values, written before the first run

The pages had been viewed. The four parts are those of the 1992 screen. Part 1 is met by Table 2. For part 2, the equations
as printed, in `method/store3-pgs-figure11.py`, must give both of these:

- Fig. 11b (p. 478): one item given seven times makes cells 1, 2, 3, 4, 5, 6, 7 win in turn.
- Fig. 11b, last panel, stored heights relative to the first, read as 1, 0.74, 0.50, 0.42, 0.36, 0.26, 0.22, within 0.06.

A sharper check on the heights is Fig. 5b of the 1992 report. With T = 0.5 and a winner near 1, A = 0.02 gives a drive of
0.01, the A of that figure, and B is the same. Measured from a 400 dpi image, the heights in order of entry are 1, 0.714, 0.529,
0.400, 0.314, 0.257, 0.214, within 0.02. The other sequences there give the same values by position.

A failure is thought possible at the first item. The counter takes 0.1 to finish its step (eqs 28 and 29), and the choice
between cells may be over sooner than that, which would let the previous cell win again. If the printed form fails, one run
with the counter ahead of the input is made to find the cause. It cannot turn the failure into a pass.

### Result, 2026-12-27: part 2 fails as printed, on one timing detail; not ported

As printed, the winners for seven repeats are cells 1, 1, 2, 3, 4, 5, 6, where Fig. 11b shows 1 to 7. The first repeat goes to
the cell already in use, so AABBCCD keeps one A, one B and one C. Halving the step from 0.001 to 0.0005 changes no printed
digit. The cause is the one named before the run. The previous cell is clearly ahead by 0.05 after onset, when the counter is
half way through its step, and it holds its lead once the count is complete. Starting that run with no activity left over
from the last input gives the same winner.

With the counter ahead of the input, which is off print, the winners are 1 to 7 and all four sequences with mixed items go
to the right cells. The seven stored heights are 1, 0.714, 0.523, 0.396, 0.310, 0.253, 0.215, within 0.006 of the 1992 figure. The
constants of Table 2 are therefore sound, and the order of count and choice is what the print leaves wrong. By the rule this
does not turn the failure into a pass.

Part 3 was not judged. On part 4, RDR-107 already notes that the kit has no signal of the form F w^2; the ceiling of eq 32 is
the input itself, which is a second departure from the kit's shunt. Neither was tried.

Use: `ListParseRankCircuit` already stores and performs lists with one repeat, 1.000 without noise at 4 and 5 items, on
engineered constants. PGS has printed constants and needs one change of timing. It would be the better-sourced front end, for
STORE or for LIST PARSE, but no open work stores lists with repeats, and the list store of RDR-102 was tested without them.
It is worth building when that becomes a goal.
