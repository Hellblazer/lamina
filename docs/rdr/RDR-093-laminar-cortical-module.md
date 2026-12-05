---
title: "Laminar cortical module, proven on a faithful cARTWORD port"
id: RDR-093
type: Architecture
status: draft
priority: High
author: Hal Hildebrand
reviewed-by: self
created: 2026-12-05
accepted_date:
related_issues: [ART-tvzs]
---

# RDR-093: Laminar cortical module, proven on a faithful cARTWORD port

> Revise during planning; lock at implementation.
> If wrong, abandon code and iterate RDR.
> Prose: see REGISTER.md beside this template.

## Problem Statement

Direction (2026-12-05): go ahead with the cARTWORD port, aiming at a generic LAMINART that can be reused, the way a modular cortex circuit should be. Do not overindex on it, but keep the generic aim in mind. Survey the existing ART code and settle module boundaries and an architecture that can be implemented as a proof point.

Grossberg's claim is that one canonical laminar circuit serves vision, speech and cognition. A laminar
circuit is a model of a patch of neocortex built from its layers: layer 6 and layer 4 (the deep layers,
which filter and briefly store input), layer 2/3 (the superficial layer, which groups what the deep layers
hold into unitized categories), and sometimes layers 5 and 1. If the claim holds, a published model such as
cARTWORD (Grossberg & Kazerounian 2011, speech) or LIST PARSE (Grossberg & Pearson 2008, working memory)
should be the same layer kernels with different connections, signal functions, gates and constants, not a
separate hand-written class per paper.

This RDR is a proof point. It ports cARTWORD faithfully, term by term from the printed equations, onto
module boundaries drawn from what the earlier ART-repo laminar code got right and wrong. The port is
judged by cARTWORD's own figures. Reuse is kept in view through those boundaries, not through an engine or
a configuration language: shared abstractions are extracted only when a second instantiation (LIST PARSE)
shows what is actually shared.

### Enumerated gaps to close

#### Gap 1: Neither standalone masking field works as a list chunker

A masking field is a layer 2/3 network of list chunks. A list chunk is a cell that stands for one sequence
of items held in working memory, and the field's competition lets the chunk for the longest matching
sequence suppress chunks for its parts. dyad has two ports, and neither works.

- `MaskingField` (Kazerounian & Grossberg 2014) cannot reproduce that paper's Figs 6-8 from the printed
  equations. Four gains are printed nowhere, and the one fit found under unprinted readings does not
  survive another noise seed, N = 1, or 5 items (`docs/masking-field/kg2014-fig6-8-replication.md`).
- `ListParseMaskingField` (LIST PARSE eqs 4-8) gets the Fig 13 winner order and timing right. Its
  amplitude is 25-35% low (a drive imbalance of about 3.5x), and one primed chunk goes negative
  (`docs/masking-field/listparse-2008-port.md`).
- On selectivity, longer chunks steal every list of N <= n-2 items. There is no order selectivity, and
  learning the weights at Fig 13 amplitudes needs at least 3.1e5 presentations
  (`docs/masking-field/listparse-selectivity.md`).

Both fields run open loop: nothing confirms a chunk by feeding back to the items that drove it.

#### Gap 2: The laminar loop is missing

A resonance is a state in which bottom-up input and a top-down expectation reinforce each other until
they settle together. In Grossberg's account it is what selects a percept and what licenses learning.
cARTWORD closes that loop with three mechanisms that dyad lacks.

- A resonance gate G (eq 6) opens top-down feedback to the feature layer only once some list chunk exceeds
  threshold.
- Modulatory top-down feedback H(Y_i) (eq 13) can amplify a working-memory cell that already has
  bottom-up support, but cannot fire one that has none. Modulatory means it scales existing activity;
  driving means it can create activity on its own.
- Habituative transmitter gates (eqs 7, 9, 11, 14, 16, 18, 19) deplete with use and recover slowly, so
  each resonance ends and the next item can take over.

dyad's `HabituativeTransmitter` clamps its state to [0, 1] and allocates an array on every step, so it is
not usable inside a faithful integration loop.

#### Gap 3: There is no reusable module; each paper has been hand-coded

`MaskingField`, `ListParseMaskingField`, `GatedItemWorkingMemory` and `ListParseWorkingMemory` are
separate classes. Each has its own convention sheet, its own signal functions and its own inhibition
bookkeeping, and nothing is shared between them except the test-side `OdeFidelityChecker`. A third paper
would be a fifth class.

#### Gap 4: No paper shows learning from naive weights

cARTWORD sets its bottom-up weights W by hand and sets the top-down weights M equal to them. Learning is
"not simulated here" (p. 455). LIST PARSE prints learning laws but turns them off at its activity levels.
The surveyed loop papers (T2 `ART_seminar/laminar-art-loop-survey`) all use fixed or hand-set weights.
Whether a resonance-gated circuit can learn its own list chunks from naive weights is an open question.
Answering it would go beyond every paper read.

#### Gap 5: The earlier ART-repo attempts drifted from the papers

The ART repo's laminar code (`art-modules/art-cortical`, `art-laminar`) carries parameter defaults that no
single paper prints: "20% modulation" and "50% strength feedback" in `Layer6`, `decayRate * 0.02`, and
masking-field and transmitter defaults that cite a 2016 paper not in the corpus. Its acceptance gates were
parity with its own earlier behaviour and benchmark accuracy (ART RDR-014 success criteria, RDR-035 Step
1), not quantitative match to a published figure. An engine designed before any one paper was reproduced
had to fit several papers with one layer class per role, and the constants became engineering defaults.

The ART code survey (T2 `ART_seminar/art-laminar-code-survey`) documents the rest:
- the shunting equation duplicated with sign drift;
- vectorized twins that use a block mean;
- resonance decided by if-statements;
- modulatory pathways applied as gain multiplies;
- allocation in step loops;
- tests that never construct the class they validate.

Each failure is the reason for one module boundary below.

## Relationship to Prior RDRs

Searched dyad `docs/rdr`, `docs/rdr-092`, and ART `docs/rdr` for laminar, cortical circuit, LAMINART,
masking field and LIST PARSE.

| Prior RDR | Relationship | What it means for this one |
| --- | --- | --- |
| dyad RDR-092 (closed, abandoned: the circuit added nothing beyond its learned grain) | Context | A list chunker that works is a precondition for any later circuit-tool experiment. This RDR does not reopen 092. |
| ART RDR-031 (ODE fidelity) | Precedent | Solver tests drive the production class; the step matches the cited ODE term by term; the gate matches a paper figure. Adopted unchanged. |
| ART RDR-084 (accepted; LIST PARSE consolidation) | Precedent | Per-paper convention sheets in javadoc, and `OdeFidelityChecker` (finite-difference check of `step()` against an independent right-hand side). Both adopted. |
| ART RDR-014 (closed; composable LAMINART engine) | Lesson | A pluggable `LayerDynamics` engine for vision and language at once, gated on parity with existing classes. It shows the cost of designing the general engine first. See Gap 5 and Alternatives. |
| ART RDR-020 (closed; cortical-column DeepARTMAP) | Lesson | Open defects (an L5 amplification bug) and constants that needed calibration were carried in as prerequisites. Here a defect is a finding, never a calibration target. |
| ART RDR-035 (closed; LAMINART realignment) | Lesson | Its OrientingSubsystem and Layer6TopDownTemplate needed calibration, and its facade risked becoming the destination (its risk 10). Here no facade, and replaced code is deleted in the same change. |
| ART RDR-028 (closed; temporal language pipeline) | Context | Cites Grossberg (2021) naming cARTWORD the language instance of the canonical laminar circuit: the claim this proof point tests. |
| ART RDR-009, 037, 046, 049, 053, 063, 065 (various) | History only | The survey (failure 15) lists their unfinished retirements and live defects. ART is frozen as history and nothing here changes it; dyad is the home. |

## Context

### Background

On 2026-12-05 the K&G 2014 field failed its figures, the LIST PARSE port was written and gated, and the
selectivity runs showed both fields fail as list chunkers (Gap 1). The loop survey (T2
`ART_seminar/laminar-art-loop-survey`) ranked cARTWORD as the only paper that closes the full laminar loop
with an explicit resonance gate. A page-image check (T2 `ART_seminar/cartword-2011-constants-page-check`)
then found that every constant the survey had listed as missing is printed. cARTWORD is therefore the first
paper with both a closed loop and a complete parameter set.

### Technical Environment

- Java 24+, Maven, FP32. Package `com.hellblazer.dyad.dynamics`, with test-side
  `com.hellblazer.dyad.dynamics.fidelity` (`OdeFidelityChecker`, `Subjects`, per-equation references).
- Project rules (ART `CLAUDE.md`, which dyad follows):
  - Grossberg ODE fidelity (RDR-031).
  - The integration loop is the hot path.
  - Structure-of-arrays `float[]` state: one array per variable, not one object per cell.
  - No allocation in `step`, a fused single pass per layer.
  - No `synchronized`.
- cARTWORD is small: 5 features, 5 items, 7 list chunks, about 60 state variables. The hot-loop
  constraints matter for the research phases rather than for the figures. The P5 selectivity run took
  734 s on 16 cores, and learning runs need 1e4 to 1e5 presentations.

## Research Findings

### Investigation

- cARTWORD page images pp. 452-455 (equations), read directly; pp. 448-451 (Figs 3-7) rendered at 250 dpi
  and read by eye. Full text: Sec. IV (protocol), Sec. V (equations).
- dyad: `ListParseMaskingField`, `ListParseCircuit`, `ListParseWorkingMemory`, `MaskingField`,
  `GatedItemWorkingMemory`, `HabituativeTransmitter`, `ShuntingCompetition`, `OdeFidelityChecker`, and the
  three `docs/masking-field` notes.
- ART: RDR-014, 020, 035, 084; `art-cortical/layers` (`Layer6`, `Layer23Parameters`, `CorticalCircuit`).
- A throwaway full-model probe of eqs 4-20, written for this RDR. It is numpy, double precision,
  explicit Euler. Script: scratchpad `mf2/py/cw_full.py`. Results: T1 scratch `e758c964`.

#### Dependency Source Verification

| Dependency | Source Searched? | Key Findings |
| --- | --- | --- |
| `OdeFidelityChecker` (dyad test) | Yes | Relative tolerance 1e-3, absolute 1e-6 below 1e-3; at least two active, differing, coupled slots per sample; step treated as first-order Euler. Reused unchanged. |
| `ListParseMaskingField` | Yes | Bitmask overlaps, fixed denominators, CSR members, Jacobi Euler, self-rate check (max rate·dt < 1.5). Its masking kernel is the pattern for eq 17; its self-inclusion default is the opposite of what cARTWORD needs (OR-7). |
| `HabituativeTransmitter` | Yes | Clamps Z to [0, 1] and allocates `new float[n]` per step. Not usable; cARTWORD gates are written fresh. |
| `ListParseWorkingMemory` | Yes | Same shunting form as cARTWORD eq 15 (on-center feedforward plus layer-6 feedback, off-surround over k ≠ i). Evidence that a layer 4 kernel is shared across papers. |

### cARTWORD model as printed (Documented, page images pp. 452-455)

Two stacked areas. Indices: items and features i = 1..5; list chunks J = 1..7, where chunks 1-5 are the
singletons {1}..{5}, chunk 6 is {1,2,3} and chunk 7 is {1,4,5}. `[w]+ = max(w, 0)`. H(w) = 1 if w > 0,
else 0.

Signal functions. Each is a Hill function, a sigmoid of the form w^n / (h^n + w^n), or threshold-linear.

| Name | Definition | Eq |
| --- | --- | --- |
| f1 | w² / (0.01² + w²) | 5 |
| f2 | w² / (1² + w²) | 12 |
| g | w² / (0.2² + w²) | 20 |
| threshold-linear | [w − γ]+ with γ_I = 0.5, γ_Y = 0.5, γ_F = 0.65, γ_L = 0.2 | 4, 6, 9, 13 |

Lower area (acoustic features and items):

- Layer 6 feature F (eq 4): dF_i/dt = −0.1F_i + (1 − F_i){I_i + bE_i + [C^I_i − γ_I]+ + 3 G f1([Y_i − γ_Y]+) Z^YF_i} − 4F_i Σ_{k≠i}[C^I_k − γ_I]+, with b = 0.2.
- Layer 4 feature E (eq 8): dE_i/dt = −0.1E_i + (1 − E_i)[e I_i + e F_i Z^FE_i] − e E_i Σ_{k≠i}(I_k + F_k), with e = 0.05.
- Layer 2/3 item chunk C^I (eq 10): dC^I_i/dt = −0.1C^I_i + (1 − C^I_i){2E_i Z^EI_i + Ψ f2([C^I_i − γ_I]+)}, with Ψ = 0.125.
- Resonance gate (eq 6): G = H(Σ_J [C^L_J − γ_L]+).

Upper area (cognitive working memory and list chunks):

- Layer 6 Y (eq 13): dY_i/dt = −0.1Y_i + (1 − Y_i)[2e C^I_i Z^IY_i + d X_i + η H(Y_i) Σ_J f2([C^L_J − γ_L]+) M_Ji], with d = 0.7, η = 8.
- Layer 4 X (eq 15): dX_i/dt = −0.1X_i + (1 − X_i)[2e C^I_i Z^IX_i + e Y_i] − 1.25 X_i Σ_{k≠i}[2e C^I_k Z^IX_k + e Y_k].
- Layer 2/3 list chunk C^L (eq 17): 0.5 dC^L_J/dt = −0.1C^L_J + [1 − C^L_J]{(70/|J|) Σ_i X_i W_iJ Z^XL_i + |J| f2(C^L_J Z^L_J)} − [C^L_J + 1] Σ_K g(C^L_K)|K|(1 + |K∩J|) / Σ_K |K|(1 + |K∩J|).

Habituative gates. Every one has the form dZ/dt = ε(1 − Z) − Z(λs + μs²), with ε = 0.01, λ = 0.1, μ = 3:

| Gate | Pathway | Driving signal s | Eq |
| --- | --- | --- | --- |
| Z^YF | upper Y to lower F | [Y − γ_Y]+ | 7 |
| Z^FE | F to E | [F − γ_F]+ | 9 |
| Z^EI | E to C^I | E | 11 |
| Z^IY | C^I to Y | C^I | 14 |
| Z^IX | C^I to X | C^I | 16 |
| Z^XL | X to C^L | X | 18 |
| Z^L | C^L self-excitation | C^L | 19 |

Weights, set by hand (p. 455):

- W_11 = W_22 = W_33 = W_44 = W_55 = 0.1;
- W_16 = 0.15, W_26 = 0.1, W_36 = 0.05;
- W_17 = 0.15, W_47 = 0.1, W_57 = 0.05;
- every other W_iJ = 0, and M_Ji = W_iJ (p. 454).

The off-surround coefficients 4 (eq 4) and 1.25 (eq 15) belong to different layers; they do not
conflict.

### The pathway map that any module boundary must carry (Documented)

This corrects a sketch in the brief ("top-down from area k+1's layer 2/3 to area k's layer 6"). cARTWORD
prints something else:

1. **Inter-area bottom-up**: lower layer 2/3 (C^I) drives both upper layer 6 (Y, eq 13) and upper layer 4
   (X, eq 15). Each path has its own habituative gate.
2. **Inter-area top-down**: upper layer 6 (Y) to lower layer 6 (F) (eq 4). It is driving once open,
   passed through f1, and gated three ways: by the upper area's layer 2/3 through G, by Z^YF, and by the
   shunt (1 − F).
3. **Within-area layer 2/3 to layer 6**:
   - lower: C^I to F, on-center with off-surround (eq 4), driving;
   - upper: C^L to Y through adaptive weights M, modulatory through H(Y_i) (eq 13).
4. **Within-area layer 4 to layer 6**: bE (eq 4) and dX (eq 13), driving.
5. **Within-area layer 6 to layer 4**: e F Z^FE (eq 8) and e Y (eq 15), driving, inside on-center
   off-surround layers.
6. **Layer 4 to layer 2/3**: 2E Z^EI (eq 10), one to one; and X to C^L through the adaptive filter
   (70/|J|) W Z^XL (eq 17). An adaptive filter is a weighted sum whose weights can be learned.
7. **Area-level reductions**: G is one scalar computed from the whole upper layer 2/3 and read by every
   lower layer 6 cell. H(Y_i) reads the target cell's own state, so that top-down term is not a function
   of its source alone.

### Simulation protocol (Documented from text and figure axes; gaps flagged)

- Inputs are square pulses to one feature each, 50 ms long, back to back (p. 447). Amplitude is 0.1, read
  from the INPUT axis of Figs 3, 5, 6 and 7. The text gives no amplitude.
- Fig 3 (normal, "1-2-3"): I_1 on [0, 50) ms, I_2 on [50, 100), I_3 on [100, 150).
- Fig 5 (silence, "1-_-3"): I_1 on [0, 50), nothing on [50, 100), I_3 on [100, 150).
- Fig 6 ("1-*-3", where * is noise) and Fig 7 ("1-*-5"): noise on [50, 100), then I_3 (Fig 6) or I_5
  (Fig 7) on [100, 150).
- Noise: at each integration step one randomly chosen feature is stimulated. The paper says this is
  equivalent to stimulating all five features at one fifth strength (p. 449). The filled block in Figs 6
  and 7 has height 0.1.
- Plots run from 0 to 600 ms. The text states no model time unit, integration method, step size, random
  seed or initial values.

There are four simulation figures: 3, 5, 6 and 7. Fig 4 replots the Fig 3 run with its internal feedback
signals, including G. Figs 8 and 9 are jTRACE, a different model.

### cARTWORD figure targets (read by eye at 250 dpi; about ±5 ms and ±0.01; to be re-digitized in Phase 0)

The percept is [C^I_i − 0.5]+, the "Restored Percept" row of each figure.

| Fig | Quantity | Target |
| --- | --- | --- |
| 3 | percept intervals (peak value at time) | item 1: 138-240 ms (0.078 at 178); item 2: 188-300 (0.088 at 238); item 3: 300-380 (0.050 at 330); items 4 and 5 never |
| 3 | list chunks | singleton 1 peaks about 0.75 at 75 ms; chunk 6 (1-2-3) rises at about 90 ms to 0.72 at 105, stays the largest, 0.58 at 600; singletons 4 and 5 sit near −0.7; chunk 7 falls to about −0.6 |
| 3 | working memory at 300 ms | X = 0.17 / 0.16 / 0.14 (primacy: first item largest); Y = 0.72 / 0.68 / 0.62 |
| 3 | item chunks C^I | peaks 0.58 at 175, 0.59 at 240, 0.55 at 330 |
| 3 | features | F crosses 0.6 at about 102 / 145 / 238 ms and saturates near 0.95; E peaks 0.115 at 145, 0.115 at 205, 0.10 at 295; F_1 = 0.18 and E_1 = 0.035 at 50 ms |
| 4 | gate G | steps to 1 at about 45-50 ms and stays open to 600 ms |
| 5 | percepts | item 1: 155-288 (0.10 at 205); item 3: 313-402 (0.052 at 350); item 2 never; a gap of about 25 ms between them |
| 5 | working memory | Y_2 = X_2 = 0 throughout; X_1 about 0.20, X_3 about 0.17 at 600 |
| 5 | list chunks | chunk 6 overtakes singleton 1 at about 140 ms and stays the largest |
| 6 | percepts | item 1: 162-280 (0.10 at 208); item 2: 255-355 (0.075 at 295); item 3: 340-505 (0.09 at 395) |
| 6 | list chunks | chunk 6 wins at about 150 ms, after item 3 arrives at 100 |
| 6 | working memory at 300 ms | X_1 0.14, X_2 0.13, X_3 0.10, X_4 = X_5 about 0.075; Y_4 = Y_5 about 0.35 |
| 7 | all | the mirror of Fig 6, with items 2 and 4, 3 and 5, and chunks 6 and 7 swapped; percepts 1, then 4, then 5 at the same times and heights |

### Probe results: printed equations against the figures (Verified by spike, double precision)

Setup: printed constants and weights; activities 0 and gates 1 at t = 0; amplitude 0.1; dt = 0.005 model
units, with 0.001 checked.

1. **The printed system reproduces Fig 3's structure under three readings, with one parameter fitted.**
   The readings are: 10 ms per model unit, rectified g and f2 in eq 17, and the masking sum taken over
   K ≠ J. Results:
   - Percepts 114-238 (0.108), 181-308 (0.106) and 296-387 (0.057) against the targets above.
   - G opens at 43 ms. Chunk 6 is the winner at 150, 300 and 600 ms (0.52, 0.70, 0.55).
   - X at 300 ms is 0.171 / 0.152 / 0.132; Y is 0.76 / 0.70 / 0.59.
   - F crosses 0.6 at 105 / 161 / 247 ms.

   Items 2 and 3 are close. Item 1 begins 24 ms early and peaks 38% high. dt 0.001 gives the same
   numbers to three decimals.
2. **The time unit is pinned at about 10 ms by Fig 3 alone.** At 9 / 10 / 11 / 12 ms per unit, the item-3
   percept starts at 275 / 296 / 317 / 338 ms against 300. At 1 ms per unit everything is over by 128 ms.
   At 20 ms per unit the order is right but all timing is about twice as late.
3. **Self-included masking fails cARTWORD.** At 10 ms per unit with the sum over all K, only item 1 is
   ever perceived in Fig 3, and in Fig 6 nothing is restored. The LIST PARSE port found the opposite for
   LIST PARSE (self-exclusion gave runaway winners). So self-inclusion is a property of each paper, not a
   convention of a shared kernel.
4. **Even (unrectified) g and f2 fail.** Negative chunks then inhibit at nearly full strength, G never
   opens in Fig 3, and no item resonates.
5. **Three readings are immaterial**, each changing the gate quantities by under 5 ms or 0.005:
   - f2(C Z) as printed in eq 17 against f2(C)·Z as the text describes it;
   - driving Z^L with C^L against driving it with [C^L]+;
   - the eq 14 superscript typo, because Z^IY and Z^IX obey identical equations from identical starts.
6. **Figs 5, 6 and 7 pass structurally and miss quantitatively at the Fig 3 time unit.**
   - Fig 5: item 2 is never perceived, Y_2 = X_2 = 0 exactly, and there is a gap. But item 3's percept is
     late and weak: 394-458 ms at 0.027, against 313-402 at 0.052.
   - Figs 6 and 7 with the one-fifth deterministic noise: item 2 (or 4) is restored after the final item
     arrives, and Fig 7 is the exact mirror of Fig 6. The last percept is weak: 0.030 against 0.09.
7. **With per-step random noise, the restored word depends on the noise draw.** Fig 7 restores "1-4-5" in
   2 of 6 seeds; the other 4 restore "1-2-3" although item 5 was presented. Fig 6 is correct in 3 of 4
   seeds. dt 0.001, 0.005 and 0.02 give the same outcome at seed 1. A likely mechanism, not tested: the
   chunk weight on the middle item (0.1) is twice the weight on the final item (0.05), so a lead from the
   noise outweighs the final item. The paper's equivalence claim holds in the mean but not draw by draw.
8. **The early feature trace fits no single time unit.** F_1 at 50 ms is 0.33 in the model (10 ms per
   unit) against 0.18 in the figure. A two-equation fit of F_1 alone wants about 20 ms per unit, and E_1
   disagrees with that by about 1.5x.

### Open readings the text leaves to the implementer

Each becomes a named construction parameter, with the default the evidence selects. Ruling out a reading
is recorded in a test. OR-1 to OR-7 below are load-bearing.

- **OR-1 Time unit.** Not stated. Default 10 ms per model unit, fitted on Fig 3 percept onsets only and
  then held fixed for Figs 5-7 (probe finding 2).
- **OR-2 Input amplitude.** Not in the text. 0.1, read from the figure axes.
- **OR-3 Initial values.** Not stated. Activities 0; gates 1, their recovered level. The Fig 5 mechanism
  needs exact zeros (OR-13).
- **OR-4 Integration method and step.** Not stated. Explicit Euler with simultaneous update, dt 0.005
  units (0.05 ms) (Stepping scheme below).
- **OR-5 Noise.** Per-step random choice, with step size and generator unstated, against the stated
  one-fifth equivalent. The figure gates use the deterministic equivalent; random noise is a robustness
  experiment (probe finding 7).
- **OR-6 Signals of negative chunks in eq 17.** g and f2 are even functions. Rectified (probe finding 4).
- **OR-7 Masking sum in eq 17.** Includes K = J or not. Excludes it (probe finding 3).
- **OR-8 Argument of f2 in eq 17.** f2(C Z), as the equation prints it, or f2(C)·Z, as the text describes
  it. Immaterial; use the equation.
- **OR-9 Sum in eq 17's bottom-up term.** The sum over i is not printed; read as Σ_i.
- **OR-10 Sum in eq 13's top-down term.** The sum over J is not printed (and the text writes the term in a
  different order); read as Σ_J f2([C^L_J − γ_L]+) M_Ji.
- **OR-11 Negative drive in eqs 19 and 14-18.** Chunks reach −0.75, and λs + μs² is positive again below
  s = −λ/μ. Immaterial (probe finding 5); use the printed C.
- **OR-12 Eq 14 superscript.** The right-hand side prints Z^IX where Z^IY is meant. Immaterial; the two
  gates are kept as separate arrays anyway.
- **OR-13 H(Y_i) with w > 0 strict.** Correct only if a never-driven item stays exactly 0.0f. That holds
  under the equations (every term is a product with a zero), and a test pins it.
- **OR-14 Typos with no effect.** Eq 15's heading calls X a layer 6 cell; eq 8's text cites "(5)" for its
  off-surround.
- **OR-15 Hand-set weights.** W and M are set by hand, and no learning law is printed in cARTWORD.
- **OR-16 Weights for other lexicons (research phases only).** The rule W_iJ = 0.2(|J| − r + 1)/(|J| + 1),
  with r the item's rank in the chunk's sequence, reproduces every printed weight. Its total weight
  0.1|J| times 70/|J| gives every chunk the same drive, as p. 455 says. Assumed for lexicons the paper
  does not print.
- **OR-17 Early feature trace.** No single time unit fits F_1 and E_1 at 50 ms (probe finding 8). Open.
- **OR-18 Quantitative misses at the fitted time unit.** Item 1 percept onset and peak (Fig 3), and the
  last percept's height and timing (Figs 5 and 6). These are what the paper's unstated simulation did
  differently, or what the readings above get wrong. Recorded, not tuned.

### Key Discoveries

- **Verified** (spike): the printed cARTWORD equations, under OR-1, OR-6 and OR-7, produce the
  resonance sequence, chunk choice, primacy gradient and gate timing of Fig 3. They also produce the
  silence gap of Fig 5, restoration of the right item from future context in Figs 6 and 7 (deterministic
  noise), and exact Fig 6/Fig 7 mirror symmetry.
- **Verified** (spike): self-inclusion in the masking sum is paper-specific. LIST PARSE needs it,
  cARTWORD fails with it.
- **Verified** (spike): restoration under per-step random noise depends on the draw.
- **Documented**: every cARTWORD constant is printed. The gaps are protocol (time unit, initial values,
  method, noise) and three implied sums or rectifications.
- **Documented**: inter-area top-down in cARTWORD runs from layer 6 to layer 6, gated by the upper area's
  layer 2/3.
- **Assumed**: FP32 explicit Euler in Java reproduces the double-precision probe to the gate tolerances.

### Critical Assumptions

- [x] With OR-1, OR-6 and OR-7, the printed equations reach Fig 3's structural targets. — **Status**:
  Verified — **Method**: Spike (double-precision probe)
- [ ] FP32 Java Euler at dt 0.005 units matches the probe within 1e-3 on every gate quantity. —
  **Status**: Unverified — **Method**: Spike in Phase 2 (the probe becomes the cross-check reference)
- [ ] Zero activities and unit gates at t = 0 are the paper's initial state. — **Status**: Unverified (text
  silent; the probe matches with them) — **Method**: Docs Only. Not checkable further; recorded as OR-3.
- [x] The module boundaries from the ART survey carry the pathway map above (6-to-6 gated top-down, 2/3 to
  both 6 and 4, area-level reductions), once the survey's top-down sketch is corrected. — **Status**:
  Verified at design level (each constraint checked in the Module boundaries section); Phase 1 checks it
  in code — **Method**: Source Search (survey and page images)

## Proposed Solution

### Approach

1. Port cARTWORD faithfully: two areas, eqs 4-20 term by term, printed constants, with OR-1 to OR-18 as
   named readings.
2. Build it in a new package, `com.hellblazer.dyad.cortical`, on module boundaries drawn from what the ART
   code got right and wrong (next section): static kernels, typed pathways, layer 6, layer 4 and layer 2/3
   kernels, a module, a two-method projection, and a stack.
3. Gate it on Figs 3-7 with the gates stated below, before implementation.
4. Leave LIST PARSE for later. It must be expressible on the same kernels without rework, but it is not a
   requirement of this proof point. Shared interfaces are extracted only when that second instantiation
   shows what is shared.
5. Then the two research questions: selectivity, and learning from naive weights.

### Module boundaries and architecture

**Source.** The boundaries come from a read-only survey of the ART repo's laminar and cortical code (T2
`ART_seminar/art-laminar-code-survey`, 2026-12-05). It was done by five package agents and one RDR agent,
each citing file and line. The survey's author did not re-verify the line numbers, and neither did this
RDR, so each citation below is a pointer to the evidence, not a measurement.

**ART is history; dyad is the home.** The survey recommends resolving the ART copies and the dyad copies
before porting, so that a fix does not land twice. That does not apply. The standing direction is to port
into dyad and leave the ART repo alone: ART stays frozen as a record, and no fix lands there. The dyad
copies of ART classes (`ShuntingCompetition`, `HabituativeTransmitter`, `CompetitiveQueuing`,
`GatedItemWorkingMemory`) become legacy once the new kernels exist. They are left untouched and deleted
when their callers move (Phase 5). They are not refactored first.

**Scope.** Kept minimal, per the direction not to overindex: the cARTWORD port plus clean seams. Nothing below
exists for a paper not yet ported.

#### Package `com.hellblazer.dyad.cortical`

| Unit | What it owns | Why this boundary (ART failure it answers) |
| --- | --- | --- |
| `kernel` | Pure `static` functions over `float[]`: the shunting rate −Ax + (B − x)P − (x + C)Q, the one owner of that equation in the new code; signal functions (Hill and threshold-linear, as data); the habituative gate rate; the resonance gate G (eq 6); the modulatory factor H (eq 13). No objects in the step path. | The shunting equation is hand-written at 14 sites in `art-laminar` and in at least 9 competition implementations, with the floor sign drifting between (x + C) in grossberg-dynamics and (x − C) in art-cortical (survey failure 9). One owner makes the sign a single line under one fidelity test. |
| `pathway` | Typed, immutable wiring records, each naming its source array, weights or gain, signal and gate: **Driving** (adds to the target's excitatory input); **Modulatory** (a term inside the target's excitatory input, multiplied by H of the target, never a multiply of the target's state); **OffSurround** (Σ_{k≠i} into the target's inhibitory input, computed as total minus self); **Habituated** (owns its gate state Z and ε, λ, μ); **AdaptiveFilter** (weights W or M; fixed in v1, instar and outstar laws added in Phase 6). | Modulation applied as a gain multiply: `CorticalCircuit.java:309` applies the layer 6 gain to layer 2/3 state and `:313` the layer 1 gain to the already-modified state; `Layer23.java:231` overwrites top-down priming; laminart `applyTopDownModulation` (`CanonicalLaminarCircuit.java:2323-2344`) multiplies layer 4 state after integration; the engine's `ShuntingL4` uses layer 1 as a multiplicative gain (`:63`, `:89`) that nothing writes (failure 5). A type that can only add a term inside the shunt cannot be misused that way. |
| `layer` | `Layer6`, `Layer4`, `Layer23`: preallocated state and derivative arrays, and one fused loop per layer that reads its pathways inline. Each takes a params record whose every constant carries its equation and page. Kernels hold no default constants. | Uncited engineering constants: `Layer4.java:97,99,196,200,246`; `Layer6.java:250` (0.2f, "20% modulation"); `CanonicalLaminarCircuit.java:1176` (minL6 0.02), `:1334` (gain 2.0), `:1935` (threshold 0.015); `CircuitConfigurations.java:76-95`; `CARTWORDReinforcementGate.java:24,57` (failure 7). A dead term: `Layer23.java:188-192` computes a leak coefficient that is 1 for every valid time constant (failure 1). With a provenance field per constant, an uncited value has nowhere to sit. |
| `module` | `CorticalModule`: one area's layer 6, 4 and 2/3 with their pathways, the area reductions (G), and module-owned scratch. Two methods: `derivatives()` (phase A, reads only time-t state) and `commit(dt)` (phase B). | Per-step allocation: `CanonicalLaminarCircuit.java:961,1012,1065,1078,1085,1241`; `Layer4.java:153,169,215,220,386` rebuild `ShuntingDynamics` per call; `HabituativeTransmitter.java:70` in ART and `:71` in dyad (failure 8). A one-step lag: layer 4 reads previous-step layer 6 (failure 14). Scratch owned by the module, and a split between derivative and commit, remove both. |
| `module.Projection` | The inter-area seam, two methods. `bottomUp`: lower layer 2/3 drives upper layer 6 **and** upper layer 4, each through its own habituated pathway (eqs 13, 15). `topDown`: upper layer 6 drives lower layer 6 through f1, gated by the upper area's G and a habituated pathway (eq 4). | Keeps the engine's two-method `CircuitProjection` (a good pattern in the survey). The bottom-up and top-down sequence was hand-written 4 times (`CorticalCircuit.java:303-313`, `CorticalCircuitGPU` `:213-231` and `:249-259`, `CorticalCircuitOptimized:236-261`, failure 9). |
| `module.Stack` | Steps every module's `derivatives()`, then every module's `commit(dt)`, so the whole hierarchy is one simultaneous Euler step. It asserts the self-rate bound each step. | Simultaneity has to span the stack: F reads the upper area's Y at time t. |
| `cartword` | Two `CorticalModule` instances and one `Projection`. Level 1 is features and items (eqs 4-12); level 2 is working memory and list chunks (eqs 13-20). Two params records cite each printed constant. The input protocol is in milliseconds, converted once (OR-1). | The proof point. No class is specific to cARTWORD below this package. |

**Correction to the survey's stacking sketch.** The survey routes top-down as "2/3 to 6 via H(Y)". In
cARTWORD the H(Y_i) factor belongs to a **within-area** pathway: list chunks C^L to working-memory layer 6
Y, through the adaptive weights M (eq 13), modulatory. The **inter-area** top-down runs from the upper
area's layer 6 (Y) to the lower area's layer 6 (F) (eq 4), gated by G. The bottom-up projection feeds both
of the upper area's deep layers. `Projection` follows the printed equations.

**Resonance is not a detector.** G (eq 6) and H(Y_i) (eq 13) are printed Heaviside terms inside printed
equations. They are evaluated in phase A like any other term. There is no resonance object, no latch, and
no predicate with side effects. This is the boundary that answers survey failure 6:
- `EnhancedResonanceDetector.java:150`, `CorticalCircuit.java:678,683` and `Layer6.java:167-169` decide
  resonance with if-statements;
- `CanonicalLaminarCircuit.java:1589-1624` calls `detector.update` inside `isResonating`;
- `ResonanceDetector.java:138-150` latches.

The project rule against if-statement approximations of ODEs (ART `CLAUDE.md`, RDR-031) forbids those. A
Heaviside the paper prints is the ODE itself.

**No vectorized twin in v1.** `VectorizedShuntingDynamics.java:112-113` and `VectorizedWorkingMemory.java:144`
use a block mean (`reduceLanes`) where per-lane state is needed, so results depend on the vector width, and
no test caught it (failure 2). The CPU, Vectorized and GPU L5 paths also diverge by size
(`CanonicalLaminarCircuit.java:1093-1102` against `:277-300` and GPU `:1534`, split at 64; failure 3). A
later SIMD path is admitted only as another `OdeFidelityChecker` subject of the same reference, checked
lane by lane.

**Tests drive production.** Each `CorticalModule` gets an `OdeFidelityChecker.Subject` that loads state into
the production arrays and calls the production `derivatives()` / `commit(dt)`. The figure gates drive the
production `Stack`. This answers survey failure 12:
- ART's `Layer4TimingValidationTest:78,110` constructs no layer;
- `GPUKernelParityTest:84-116` compares Vectorized against GPU and never the scalar base;
- the ART fidelity `Subjects.java:49-54` uses a stub adapter.

**Kept from ART and dyad** (survey good patterns): parameter records with validated builders
(`Layer4Parameters:84-88`); precomputed kernels (`LateralInteractions:211-241`); the two-method projection;
dyad's immutable `Params` record, allocation-free `step`, and `OdeFidelityChecker`.

**Not reused for cARTWORD v1.** The survey suggested `GatedItemWorkingMemory` as the template for eq 15.
It is not: it is the K&G 2014 gated form (eqs 2/3). Eq 15 has the LIST PARSE shunting shape of
`ListParseWorkingMemory` (eq 2): on-center feedforward plus layer 6 feedback, off-surround over k ≠ i.
`MaskingField` and `ListParseMaskingField` map later (Phase 5), with their own readings.

#### Constraints the boundaries meet (checked against this RDR's evidence)

1. **The pathway map.** Inter-area top-down is 6 to 6 with G; lower 2/3 drives upper 6 and 4: `Projection`.
2. **An area reduction computed before the per-cell pass and read by another area.** G is computed in
   `derivatives()` before the layer loops, and `topDown` reads it.
3. **A term that reads its target's state.** `Modulatory` evaluates H on the target cell inside the
   target's loop.
4. **Per-instantiation readings.** Masking self-inclusion, signal rectification and the time scale (eq 17's
   0.5) are params-record fields, not kernel conventions.
5. **The hot-loop contract below.** No per-cell virtual call, copy or allocation.
6. **Provenance.** Every constant arrives from a params record that cites equation and page.

### Technical Design

#### Hot-loop contract (binding whatever boundaries are chosen)

- **State.** One `float[]` per population and per gate: F, E, C^I, Y, X, C^L and the seven Z arrays. They
  are exposed zero-copy, as the existing dyad classes do. Weights W and M are dense `float[]` (5 x 7 here);
  the masking kernel |K|(1 + |K∩J|) / Σ_K is precomputed at construction as a row-normalized `float[]`.
  For large fields it is evaluated from bitmasks, as `ListParseMaskingField` does.
- **Two-phase simultaneous Euler.** Phase A computes area reductions (G), then every derivative, from the
  state at time t into preallocated scratch, for all populations and gates in both areas. Phase B commits
  x += dt·dx. No population reads another's updated state within a step. There is no clamping: the
  shunting terms bound the state.
- **No virtual dispatch per cell per step.** Considered:
  - (a) A hand-written final class per population (F, E, C^I, Y, X, C^L).
  - (b) Role kernels (`Layer6`, `Layer4`, `Layer23`) whose single fused loop runs over typed pathway
    arrays, one inner loop per pathway kind, with no switch on kind and no call through an interface.
  - (c) Open term lists, interpreted per cell through a switch on a term code.
  - (d) Per-term methods that accumulate into P and Q scratch arrays: one pass per pathway.
  - (e) Generated code.

  Choice: (b). cARTWORD has two populations of each role with different term sets (F and Y; E and X; C^I
  and C^L), so the role kernel is shown by this one paper, not assumed. The pathway kinds are a closed
  set (driving, modulatory, off-surround, habituated, adaptive filter), and each kind is a typed array the
  loop reads directly.
  - (a) is the fallback if the Phase 2 benchmark fails.
  - (c) is a configuration language.
  - (d) breaks the project's kernel-fusion rule (one pass per term instead of one pass per layer).
  - (e) is out of proportion.

  Off-surround totals take one O(n) pre-pass per off-surround pathway, so Σ_{k≠i} is total minus self.
- **Signal functions as data, not code.** f1, f2, g (cARTWORD) and LIST PARSE's cubic f1 and f2 are all
  Hill functions w^n / (h^n + w^n) with n in {2, 3}, optionally applied to [w − γ]+. One `static` method
  takes (γ, n, h, rectify) as final fields set at construction. Its branches are loop-invariant, so it adds
  no virtual call, and a new paper's signal function is new data.
- **Gains that depend on size are precomputed.** For example 70/|J| and |J| in eq 17, or LIST PARSE's
  20/(10 + J) and 0.001 J. They become `float[]` per chunk at construction.
- **Per-population time scale.** A scalar multiplier per population (eq 17's 1/0.5), plus the paper's time
  unit (OR-1) applied only at the input-protocol boundary (milliseconds to model units). The kernels never
  see milliseconds.
- **Constants.** Each area takes a record of its printed constants with a `published()` factory that cites
  each equation. Readings are explicit record fields whose defaults the evidence selects, the pattern of
  `ListParseMaskingField.Params`.
- **FP32 throughout.** Sums over at most 64 elements accumulate in `float`. The probe in double is the
  reference.

#### Stepping scheme and stability

The self-rate of a population is |∂(dx_i/dt)/∂x_i|.

- For a shunting cell it is A + P_i + Q_i, plus any self-signal term, times the population's time scale.
- At the printed constants the largest self-rates are about 12 per unit (F: off-surround 4·Σ[C^I − 0.5]+
  at most about 8, plus excitation) and about 14 per unit (C^L, because of the factor 2).
- Gates are at most ε + λ + μ ≈ 3.1 per unit.

Explicit Euler is stable for rate·dt < 2, so dt = 0.005 units gives rate·dt of about 0.07. f1 is nearly a
step (half-saturation 0.01). That makes the Y-to-F coupling steep: up to about 195 per unit through 3·f1'.
This is a cross term, which a self-rate check does not see. So the production integrator carries two
guards, as `ListParseMaskingField` does:

1. A per-run self-rate check that asserts max rate·dt < 1.5.
2. A dt-halving convergence test: every gate quantity at dt and dt/2 agrees within a tenth of its gate
   tolerance. The probe already agrees to three decimals between dt 0.005 and 0.001.

G and H switch discontinuously. Euler places each switch to within one step (0.05 ms), far inside the
10 ms timing tolerance.

### Existing Infrastructure Audit

| Proposed Component | Existing Module | Decision |
| --- | --- | --- |
| Shunting rate kernel | `ShuntingCompetition` (a dyad copy of the ART class) | Legacy once `cortical.kernel` exists. Not refactored; deleted when its callers move. |
| Habituative gate kernel | `HabituativeTransmitter` (a dyad copy of the ART class) | Legacy. It clamps and allocates; the new kernel does neither. Its callers move in Phase 5, and it is deleted then. |
| (none) | `CompetitiveQueuing`, `GatedItemWorkingMemory` (dyad copies of ART classes) | Not used by cARTWORD. Legacy, untouched. |
| (none) | ART `art-cortical`, `art-laminar`, `art-grossberg-dynamics` | Frozen as history. Nothing is ported from them; their patterns and failures shape the boundaries. |
| Layer 4 shunting kernel | `ListParseWorkingMemory` (eq 2) | Same shape as cARTWORD eqs 8 and 15. Left in place now; folded in when LIST PARSE is re-expressed, and deleted then. |
| Masking-field kernel (eq 17) | `ListParseMaskingField` (eq 5) | Same shape, different gains, signals and self-inclusion. Folded in at the LIST PARSE step, not before. |
| Fidelity checking | `OdeFidelityChecker`, `Subjects` | Reuse unchanged; one `Reference` per cARTWORD equation, written from the page images. |
| K&G 2014 field | `MaskingField` | Out of scope; optionally a later third instantiation. |

### Decision Rationale

cARTWORD is the one paper read that closes the laminar loop and prints every constant, and the probe shows
its printed equations reach its own figures under three readings. Neither masking field does that. A
proof point on one faithful port gives the module boundaries a model that is known to work; designing the
boundaries first, as ART RDR-014 did, gave them nothing to be checked against. The hot-loop contract makes
reuse a matter of which kernel class and which constants record. The integration loop is the same either
way.

## Alternatives Considered

### Alternative 1: Per-paper hand-coded classes (the status quo)

**Description**: write `CartwordCircuit` as one class, as `ListParseMaskingField` and `MaskingField` were
written.

**Pros**: the fastest path to the figures, and nothing speculative.

**Cons**: four papers have already produced four classes and four convention sheets. Grossberg's
one-circuit claim stays untested in code.

**Reason for rejection**: the proof point is the module boundary. The port stays as close to the
equations as this alternative would, but sits on kernels that LIST PARSE can reuse.

### Alternative 2: A fully generic graph engine or configuration language up front

**Description**: populations and pathways as a graph, with equations assembled from term lists at run
time (ART RDR-014's direction, taken further).

**Pros**: any paper is a configuration.

**Cons**:
- It costs an indirection per term per cell.
- The term language must already cover the area reductions (G), self-reading gates (H(Y_i)), paper-specific
  self-inclusion and the masking kernel, before any paper has shown which of these generalize.
- ART's engine of this kind drifted into engineering defaults (Gap 5).

**Reason for rejection**: the direction not to overindex, and the evidence that the general engine
came before the papers it was meant to serve.

### Alternative 3: Port art-cortical

**Description**: bring `Layer4`, `Layer6`, `Layer23` and `CorticalCircuit` into dyad.

**Reason for rejection**: the survey's failures 1-3 and 5-12. Constants cite no paper; modulation is a
gain multiply; resonance is if-statements; steps allocate; tests do not construct the layers they claim to
validate. ART stays frozen as history. Its good patterns (params records, precomputed kernels, the
two-method projection) are kept as patterns, not as code.

### Briefly Rejected

- **Code generation from an equation spec**: out of proportion at 60 state variables, and it hides the
  term-by-term correspondence a reviewer must check.

## Trade-offs

### Consequences

- Positive: the first dyad circuit with a closed laminar loop, judged on four published figures.
- Positive: kernels shaped by two layer instances of each role inside cARTWORD itself (two of layer 6, two
  of layer 4, two of layer 2/3, seven gates).
- Negative: the masking-field and layer 4 code exist twice until the LIST PARSE step folds them together.
- Negative: one reading (the time unit) is fitted. That is stated, and three figures are held out.

### Risks and Mitigations

- **Risk**: genericity costs time in the hot loop.
  **Mitigation**: the hot-loop contract, plus a Phase 2 benchmark. A cARTWORD step on the kernels must
  run within 1.2x of a single hand-fused reference step (JMH, same dt, same machine).
- **Risk**: readings the paper leaves open (OR-1 to OR-18) decide the outcome.
  **Mitigation**: each is a named parameter, each excluded alternative is pinned by a test that records
  its measured failure, and the one fitted reading is fitted on Fig 3 only.
- **Risk**: stiff gates and dt. f1 is nearly a step, and G and H are discontinuous.
  **Mitigation**: the self-rate check and the dt-halving test.
- **Risk**: noise realizations decide restoration (probe finding 7).
  **Mitigation**: the figure gates use the paper's stated deterministic equivalent. The random-noise
  outcome is a recorded finding with its seed counts, not a tuning target.
- **Risk**: the survey's boundaries cannot express a cARTWORD pathway without a special case.
  **Mitigation**: the constraint list in the Module boundaries section is the acceptance check for the
  boundaries.

### Failure Modes

- **Visible**: a gate test fails with the measured value in its message. A self-rate assertion trips.
  `OdeFidelityChecker` names the equation component that disagrees.
- **Silent**:
  - A never-driven item picks up a non-zero value (a noise floor, a denormal), H(Y_i) opens, and the
    Fig 5 silence gap disappears. A test asserts Y_2 == 0.0f for the whole Fig 5 run.
  - The milliseconds-to-units conversion is applied twice. The tests check the input protocol in
    milliseconds at the boundary.
- **Diagnosis**: run the probe (double precision) with the same reading flags and compare trace by trace.

## Implementation Plan

### Prerequisites

- [x] The ART survey is in T2, and the Module boundaries section is written from it.
- [ ] All Critical Assumptions verified or recorded as open readings (the FP32 match is checked in
  Phase 2).

### Minimum Viable Validation

The Fig 3 run, driven through the production module, yields percepts in order 1, 2, 3; chunk 6 as the
winner at 300 ms; and G open before 50 ms, all at OR-1 = 10 ms per unit. The Fig 5 run keeps Y_2 and X_2
exactly zero. Both are in scope for Phase 3.

### Phase 0: Targets (test data, no production code)

Digitize Figs 3-7 from the 250 dpi renders into `docs/cartword/data/*.tsv`, with the per-trace pixel
uncertainty. Expectation: the digitized values agree with the eyeballed table above within ±5 ms and
±0.01. A larger disagreement means the table is corrected before any gate is coded.

### Phase 1: Kernels, test first

1. Write one `OdeFidelityChecker.Reference` per equation (4, 6-20), from the page images, with no
   production imports. Add a `Subject` per `CorticalModule` that drives the production `derivatives()`
   and `commit(dt)`.
2. Write `cortical.kernel`, `cortical.pathway`, `Layer6`, `Layer4`, `Layer23`, `CorticalModule`,
   `Projection`, `Stack` and the two `cartword` params records to make the checks pass.
3. Add a test that the shunting rate has one owner: no other class in `cortical` writes
   (B − x)P − (x + C)Q. A source scan is enough.

Expectation: every component passes at relative error 1e-3 on samples that meet the sampling mandate. A
deliberately wrong term (Σ including k = i in eq 15; f2 unrectified in eq 17) is caught by the checker.
Falsifier: a correct-by-inspection kernel fails, which means the Reference or the reading is wrong. Fix
whichever one disagrees with the page image.

### Phase 2: Areas in isolation

1. Run the lower area alone with G = 0 on Fig 3's input.
2. Run the upper area alone, driven by the C^I trace recorded from step 1.

Expectation: X shows a primacy gradient (X_1 > X_2 > X_3), and the FP32 traces match the probe within
1e-3. Run the JMH benchmark here. If a role-kernel step is more than 1.2x a hand-fused step, fall back to
per-population classes (hot-loop option (a)) and record why. Falsifier: an FP32/double gap above 1e-3 means float accumulation order
matters; take the sums in double inside the kernel (no allocation, no copy) and record it.

### Phase 3: Closed loop, Figs 3 and 4

Gates, stated now:

- **G3.1 (structural)**: each of items 1, 2, 3 crosses γ_I in that order, exactly once; items 4 and 5
  never do.
- **G3.2 (structural)**: singleton 1 is the largest chunk before 90 ms; chunk 6 is the largest and
  positive at 300 and 600 ms.
- **G4 (structural)**: G opens before 50 ms and stays open to 600 ms.
- **G3.3**: percept onsets and offsets within ±10 ms of the digitized targets.
- **G3.4**: percept peaks within ±20%.
- **G3.5**: X at 300 ms within ±0.01; Y within ±0.05.
- **G3.6**: F crossing times (0.6) within ±10 ms.

The time unit is fitted here, once, by minimizing the G3.3 onset error over 8-14 ms in 0.5 ms steps.

Expected from the probe:
- G3.1, G3.2, G4 and G3.5 pass.
- G3.3 and G3.4 fail on item 1 (onset −24 ms, peak +38%) and pass on items 2 and 3.
- G3.6 fails on item 2 by about 16 ms.

Each failing check is kept as a `@Disabled` test whose reason gives the measured value, as the LIST PARSE
Fig 13 gate does.

Reading tests pin the exclusions with their measured failures:
- self-included masking (only item 1 perceived);
- even signals (G never opens);
- 1 ms per unit (all percepts over by 128 ms).

Falsifier: G3.1, G3.2 or G4 fails in FP32 where the probe passed. That is a port defect, not a finding.

### Phase 4: Held-out Figs 5, 6 and 7, time unit fixed

Deterministic one-fifth noise.

Structural gates:
- **G5.1**: item 2 never perceived; Y_2 and X_2 exactly 0.0f throughout.
- **G5.2**: a gap between the item 1 offset and the item 3 onset.
- **G6.1**: percepts 1, 2, 3 in order; the item 2 percept begins after 100 ms; chunk 6 wins after 100 ms.
- **G7.1**: the same with 4, 5 and chunk 7.
- **G67**: every Fig 7 trace equals the relabeled Fig 6 trace within 1e-5. Bit equality is not expected,
  because summation order changes under relabeling.

Quantitative gates use the Fig 3 tolerances.

Expected: all structural gates pass. The quantitative gates on the last percept fail (Fig 5 item 3: late
by about 80 ms, peak 0.027 against 0.052; Fig 6 item 3: peak 0.030 against 0.09). They are recorded as
OR-18 findings.

Robustness experiment, not a gate: random per-step noise over 20 seeds, reporting the fraction that
restores the right word. Expected: well below 1 for Fig 7 (2 of 6 in the probe).

### Phase 5 (later; not a requirement of this proof point): LIST PARSE on the same kernels

Express `ListParseCircuit` (eqs 2-8) on the kernels, with its own constants record and its own readings:
self-inclusion on, cubic signals, b = 0.7.

Gate: every existing `ListParse*` test, including the Fig 13 gate and its disabled measured values,
passes with the same numbers within 1e-6 relative, or bit for bit where the summation order is unchanged.

Only then extract the interfaces that the two instantiations share. In the same change, delete
`ListParseMaskingField` and `ListParseWorkingMemory`, and the legacy copies `HabituativeTransmitter` and
`ShuntingCompetition` once nothing calls them. Falsifier: a LIST PARSE term
that no kernel can express without a special case. That is evidence for a boundary change, recorded before
any extraction.

### Phase 6: Research questions after fidelity (beyond the papers, labelled as such)

1. **Selectivity.**
   - Lexicon: all orderings over 4 items, with 5 items held out, reusing `ListParseSelectivityTest`'s
     design (tree walk over shared prefixes; set-correct and order-correct counts per N).
   - Weights: OR-16. Readings and time unit fixed from Phases 3-4.
   - Prediction, recorded before the run: the closed loop beats the open LIST PARSE field on set
     selectivity at N <= n-2, because top-down H(Y) feedback cannot amplify items that are absent.
   - Falsifier: the same superset stealing as LIST PARSE.
2. **Learning from naive weights.** No paper shows this, and any result is new.
   - Setup: W uniform and small, M = 0; instar learning for W and outstar for M, each gated by resonance.
     An instar is a learning law in which a category cell's incoming weights track the input pattern while
     the cell is active; an outstar is one in which a cell's outgoing weights learn the pattern it should
     expect. The laws are LIST PARSE eqs 6 and 8, with the gate [C^L − γ_L]+ or G; which gate is an
     experimental arm.
   - Prediction: after presentations of "1-2-3" and "1-4-5", W approaches the primacy profile of OR-16, and
     Figs 6 and 7 restoration emerges.
   - Falsifier: G never opens from naive weights (no chunk reaches 0.2), W converges to a profile that
     fails restoration, or more than 1e4 presentations are needed.

## Test Plan

- **Scenario**: each equation's kernel against its independent reference, with mandate-conforming
  samples. — **Verify**: relative error < 1e-3 per component; injected wrong terms caught.
- **Scenario**: the Fig 3 closed loop. — **Verify**: G3.1, G3.2, G4 and G3.5 pass; G3.3, G3.4 and G3.6 as
  pre-registered.
- **Scenario**: Fig 5 silence. — **Verify**: Y_2 == X_2 == 0.0f for every step; a gap is present.
- **Scenario**: Figs 6 and 7 with deterministic noise. — **Verify**: restoration of 2 and 4 respectively;
  mirror equality within 1e-5.
- **Scenario**: reading exclusions (self-inclusion, even signals, 1 ms per unit). — **Verify**: each fails
  as the probe measured.
- **Scenario**: dt and dt/2. — **Verify**: gate quantities agree within a tenth of tolerance; max self
  rate·dt < 1.5.
- **Scenario**: the step allocates nothing. — **Verify**: a JFR allocation check over 1e5 steps
  reports 0 bytes from the step path.

## Validation

### Testing Strategy

The figure gates are the acceptance criteria. "Done" for this RDR is:
- Phases 1-4 green;
- every failing quantitative gate disabled with its measured value;
- the module boundaries checked against the six constraints.

LIST PARSE (Phase 5) and the research questions (Phase 6) are follow-on work with their own gates.

### Performance Expectations

At cARTWORD size the cost per step is loop overhead. The 1.2x bound against a hand-fused step (Risks) is
the only performance criterion.

## Finalization Gate

### Contradiction Check

The brief's stacking sketch (layer 2/3 of area k+1 to layer 6 of area k) contradicts the printed equations.
The design follows the equations; see the pathway map.

The LIST PARSE port's self-inclusion choice contradicts cARTWORD's. Each paper keeps its own, as a
per-instantiation parameter.

The ART survey's top-down sketch ("2/3 to 6 via H(Y)") and its "resolve the ART and dyad copies first"
prerequisite are both overridden. The first follows eq 4 and eq 13; the second follows the direction
that ART stays frozen and dyad is the home.

### Assumption Verification

The FP32 match and the survey fit are unverified. Phase 2 and the survey check them.

#### API Verification

| API Call | Library | Verification |
| --- | --- | --- |
| `OdeFidelityChecker.check(Subject, Reference, List<Sample>, float)` | dyad test | Source Search |

### Scope Verification

The Minimum Viable Validation (Fig 3 structural gates, Fig 5 exact zeros) is in Phase 3 and Phase 4.

### Cross-Cutting Concerns

- **Versioning**: N/A
- **Build tool compatibility**: Maven, existing module.
- **Licensing**: AGPL SPDX headers, as in existing dyad sources.
- **Deployment model**: N/A
- **IDE compatibility**: N/A
- **Incremental adoption**: Existing classes untouched until Phase 5.
- **Secret/credential lifecycle**: N/A
- **Memory management**: About 60 floats of state plus scratch, allocated once.

### Proportionality

The research-findings section is long because the figure targets and readings are the gates. The module
design is limited to what cARTWORD uses: five pathway kinds, three layer kernels, one module, one
projection, one stack.

## References

- Grossberg, S. & Kazerounian, S. (2011). Laminar cortical dynamics of conscious speech perception: neural
  model of phonemic restoration using subsequent context in noise. JASA 130(1), 440-460. Eqs 4-20, pp.
  452-455; Figs 3-7, pp. 447-451.
- Grossberg, S. & Pearson, L. (2008). LIST PARSE, Psychological Review, Appendix A.3-A.5.
- Kazerounian, S. & Grossberg, S. (2014). Masking field, eqs 6-10, 12.
- T2 `ART_seminar`: `cartword-2011-constants-page-check`, `laminar-art-loop-survey`,
  `listparse-masking-field-verification`, `masking-field-formulations-survey`,
  `masking-field-fig6-8-replication`; pending `art-laminar-code-survey`.
- T1 scratch `e758c964` (probe results); probe script in the session scratchpad `mf2/py/cw_full.py`.
- dyad `docs/masking-field/*.md`; `src/main/java/com/hellblazer/dyad/dynamics/*`;
  `src/test/java/com/hellblazer/dyad/dynamics/fidelity/OdeFidelityChecker.java`.
- ART `docs/rdr/RDR-014`, `RDR-020`, `RDR-035`, `RDR-084`; `art-modules/art-cortical/.../layers`.

## Revision History

- 2026-12-05: draft. The Module boundaries and architecture section is written from the ART code survey;
  ART is recorded as frozen history.
- 2026-12-05: Gate round 1 — PASSED (0 Critical, 9 Significant, 0 ship-blocker(s)); blob `33456621fba1`; critique `dyad_rdr/093-gate-critique-2026-12-05-r1`.
