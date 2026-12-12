---
title: "Laminar cortical module, proven on a cARTWORD port (faithful at the printed readings, fitted at reading A)"
id: RDR-093
type: Architecture
status: closed
closed_date: 2026-12-06
priority: High
author: Hal Hildebrand
reviewed-by: self
created: 2026-12-05
accepted_date: 2026-12-05
related_issues: [ART-tvzs]
---

# RDR-093: Laminar cortical module, proven on a cARTWORD port (faithful at the printed readings, fitted at reading A)

> Revise during planning; lock at implementation.
> If wrong, abandon code and iterate RDR.
> Prose: see REGISTER.md beside this template.

## Problem Statement

Direction (2026-12-05): go ahead with the cARTWORD port, aiming at a generic LAMINART that can be reused, the way a modular cortex circuit should be. Do not overindex on it, but keep the generic aim in mind. Survey the existing ART code and settle module boundaries and an architecture that can be implemented as a proof point.

Grossberg's claim is that one canonical laminar circuit serves vision, speech and cognition. A laminar
circuit is a model of a patch of neocortex built from its layers: layer 6 and layer 4 (the deep layers,
which filter and briefly store input), layer 2/3 (the superficial layer, which groups what the deep layers
hold into categories), and sometimes layers 5 and 1. An area is one such patch; areas stack, the upper one
receiving from the lower one's layer 2/3. If the claim holds, published models such as cARTWORD (Grossberg &
Kazerounian 2011, speech) and LIST PARSE (Grossberg & Pearson 2008, working memory) should be the same layer
kernels with different connections, signal functions, gates and constants.

This RDR is a proof point. It ports cARTWORD term by term from the printed equations onto module boundaries
drawn from what the earlier ART-repo laminar code got right and wrong, and judges the port against
cARTWORD's figures. "Faithful" applies to the port at the printed readings only: there it reproduces the
figures' structure and misses quantities. The production default, reading A, departs from print at three
places and is a fit to the figures (Gap 1). It does not test cross-paper reuse; that is the follow-on RDR's job
(below).

### Enumerated gaps to close

Gaps 1-3 are closed by this RDR's Done criteria (Validation), in the sense each gap states. Gap 4 is closed
for new dyad code only; the ART code stays frozen.

#### Gap 1: No dyad circuit reproduces a published figure set

A list chunk is a cell that stands for one sequence of items held in working memory. A masking field is a
layer 2/3 network of list chunks whose competition lets the chunk for the longest matching sequence
suppress chunks for its parts. dyad has two masking-field ports, and neither reproduces its paper.

- `MaskingField` (Kazerounian & Grossberg 2014) cannot reproduce that paper's Figs 6-8 from the printed
  equations: four gains are printed nowhere, and the one fit found does not survive another noise seed
  (`docs/masking-field/kg2014-fig6-8-replication.md`).
- `ListParseMaskingField` (LIST PARSE eqs 4-8) gets the Fig 13 winner order and timing right, but its
  amplitude is 25-35% low and one primed chunk goes negative (`docs/masking-field/listparse-2008-port.md`).

cARTWORD prints every constant (T2 `ART_seminar/cartword-2011-constants-page-check`). It is the first paper
whose figures a port from the printed equations can be held to. Closing this gap means a structural match to
Figs 3-7 (the structural gates) under the deterministic one-fifth-per-feature noise the paper calls equivalent to its noise
(OR-5; it is not equivalent in outcome, see the 2026-12-12 revision line); quantitative misses are recorded as findings (OR-17).

What was shown, in three parts. At the printed readings the port is term by term from the page and reproduces
the structure of the figures, and 34 of the 60 `expected.tsv` rows pass. Research 6-8 traced the misses to
three places where the digitized runs and the printed text differ: the input amplitude (OR-2: 0.05 fitted, where
the axes plot 0.1), the self term of eq 17 (OR-8: the prose form, where the equation prints another) and what
depletes Z^L (OR-18: a thresholded drive the paper does not state). The production default, reading A, takes
all three and matches all 163 digitized quantities (Reading A as built). Those readings were selected on the
same figures, so the agreement is a fit, not a prediction; only OR-2 has a held-out check (the noise-only items
of Figs 6 and 7), and that check does not separate the other two readings (Where the quantitative misses come
from).

One miss stays open. The paper's headline claim is restoration of a masked item from subsequent context, in
noise drawn at random each step. Under that protocol, at reading A, Fig 6 restores the word on 11 of 20 seeds and
Fig 7 on 8 of 20; 19 seeds pick the same word in both figures, so the noise draw decides and the final item does
not; item 3 is perceived in Fig 7 on 12 of 20 seeds although only noise drives it (Phase 4 as built, Reading A as
built). The gates for Figs 6 and 7 close only under the deterministic noise, which the paper calls
equivalent in the mean; it passes only on exact symmetry between the two rival chunks, and the random-noise result is not reproduced.

#### Gap 2: The laminar loop is missing

A resonance is a state in which bottom-up input and a top-down expectation reinforce each other until they
settle together; in Grossberg's account it selects a percept and licenses learning. cARTWORD closes that
loop with three mechanisms that dyad lacks:

- a resonance gate G (eq 6) that opens top-down feedback to the feature layer only once some list chunk
  exceeds threshold;
- modulatory top-down feedback through H(Y_i) (eq 13), where H is the Heaviside step (1 for a positive
  argument, else 0). Modulatory means the feedback can amplify a cell that already has bottom-up activity but
  cannot fire a silent one; driving means it can create activity on its own;
- habituative transmitter gates (eqs 7, 9, 11, 14, 16, 18, 19): multipliers on a pathway that deplete with
  use and recover slowly, so each resonance ends and the next item can take over.

dyad's `HabituativeTransmitter` clamps its state to [0, 1] and allocates an array per step, so it cannot
sit inside a faithful integration loop.

The modulatory gate is not a detail. The LIST PARSE closed-loop runs (`docs/masking-field/listparse-selectivity.md`,
section "Closed loop", commit fdf97f9) measured what happens without it. In a working memory whose layer 4 cell
X and layer 6 cell Y excite each other with gains b and e against decay a, the empty state of an item is a
saddle point (an equilibrium that a small push in one direction grows away from) whenever b·e > a². LIST
PARSE's printed constants give b·e = 0.7 × 0.05 = 0.035 against a² = 0.01. Its top-down term (eq 3) has no
H gate, so uniform top-down weights write about 1e-5 into every item's layer 6, including an item never
presented. Over repeated presentations that phantom item grew to Y = 0.35, as strong as the presented items,
and the resonance that took off after about 250 presentations landed on the superset chunk containing the
phantom; the list's own chunk was suppressed. cARTWORD's working memory has the same product (d·e = 0.7 ×
0.05 against 0.1²), so its isolated eq 13/15 pair is also a saddle, though eq 15's off-surround slows the
growth while other items are active. The danger does not rest on that growth rate. What keeps a
never-driven item at zero is H(Y_i): no top-down input reaches a cell with no prior bottom-up activity. H
flips at any Y_i > 0, and once a chunk containing the item is active the top-down sum then drives the cell
at full strength. That makes exact zeros for never-driven items (OR-13) a load-bearing invariant.

#### Gap 3: No kernel is shared between layers of the same role

`MaskingField`, `ListParseMaskingField`, `GatedItemWorkingMemory` and `ListParseWorkingMemory` are separate
classes, each with its own convention sheet, signal functions and inhibition bookkeeping. cARTWORD itself
has two populations of each role (layer 6: F and Y; layer 4: E and X; layer 2/3: C^I and C^L). This RDR
closes the gap within one paper: one kernel per role serves both populations of that role, shown by an
acceptance test (Phase 1). Reuse across papers is not shown here.

#### Gap 4: The ART-repo laminar code drifted from the papers

The ART repo's laminar code (`art-modules/art-cortical`, `art-laminar`) carries defaults no paper prints
("20% modulation" and "50% strength feedback" in `Layer6`, `decayRate * 0.02`), and its acceptance gates were
parity with its own earlier behaviour and benchmark accuracy (ART RDR-014, RDR-035), not a match to a
published figure. The ART code survey (T2 `ART_seminar/art-laminar-code-survey`, cited below as "survey
failure N") documents the rest: the shunting equation duplicated with sign drift, vectorized twins that
average across lanes, resonance decided by if-statements, modulation applied as a gain multiply, allocation
in step loops, and tests that never construct the class they validate. Each failure is the reason for one
boundary in the Module boundaries section.

### Motivation this RDR does not close (the follow-on RDR)

A follow-on RDR, created when this one closes, owns three questions. They motivate the module boundaries
but are outside Done.

- **Cross-paper reuse.** Re-express LIST PARSE on the same kernels, with every `ListParse*` test passing
  unchanged, and only then extract shared interfaces.
- **List-chunk selectivity.** Both open-loop fields let longer chunks steal every list of N <= n-2 items,
  with no order selectivity (`docs/masking-field/listparse-selectivity.md`); the LIST PARSE closed loop does
  not fix either (section "Closed loop"). Whether cARTWORD's H gate changes that is open.
- **Learning from naive weights.** cARTWORD sets its weights by hand and does not simulate learning
  (p. 455); LIST PARSE prints learning laws but they barely move at its activity levels, and in FP32 they do
  not move at all (same note). No paper read shows a resonance-gated circuit learning its own list chunks.

## Relationship to Prior RDRs

Searched dyad `docs/rdr` (including RDR-092's directory, not carried into this repository) and ART `docs/rdr` for laminar, cortical circuit, LAMINART,
masking field and LIST PARSE.

| Prior RDR | Relationship | What it means for this one |
| --- | --- | --- |
| dyad RDR-092 (abandoned: the circuit added nothing beyond its learned grain; not in this repository) | Context | A list chunker that works is a precondition for any later circuit-tool experiment. This RDR does not reopen 092. |
| ART RDR-031 (ODE fidelity) | Precedent | Solver tests drive the production class; the step matches the cited ODE term by term; the gate matches a paper figure. Adopted unchanged. |
| ART RDR-084 (accepted; LIST PARSE consolidation) | Precedent | Per-paper convention sheets in javadoc, and `OdeFidelityChecker`. Both adopted. |
| ART RDR-014 (closed; composable LAMINART engine) | Lesson | A pluggable engine for vision and language at once, gated on parity with existing classes: the cost of designing the general engine before any paper was reproduced (Gap 4). |
| ART RDR-020, RDR-035 (closed) | Lesson | Defects and constants needing calibration were carried in as prerequisites, and a facade risked becoming the destination. Here a defect is a finding, there is no facade, and replaced code is deleted in the same change. |
| ART RDR-028 (closed; temporal language pipeline) | Context | Cites Grossberg (2021) naming cARTWORD the language instance of the canonical circuit: the claim this proof point tests. |

## Context

### Background

On 2026-12-05 the K&G 2014 field failed its figures, the LIST PARSE port was gated, and the selectivity and
closed-loop runs showed both fields fail as list chunkers. The loop survey (T2
`ART_seminar/laminar-art-loop-survey`) ranked cARTWORD as the only paper read that closes the full laminar
loop with an explicit resonance gate, and the page-image check found every constant printed.

### Technical Environment

- Java 25 (`maven.compiler.release` 25), Maven, FP32. New package `com.hellblazer.lamina.cortical`; test-side
  `com.hellblazer.lamina.dynamics.fidelity` (`OdeFidelityChecker`, `Subjects`). The pom today has JUnit only:
  no JMH (the OpenJDK microbenchmark harness), no gpu-support, no Vector API module flag.
- Project rules (ART `CLAUDE.md`, which dyad follows): Grossberg ODE fidelity (RDR-031); the integration loop
  is the hot path; structure-of-arrays state (one `float[]` per variable, not one object per cell); no
  allocation in a step; one fused pass per layer (one loop computing every term of a cell together); no
  `synchronized`.

## Research Findings

### Investigation

- cARTWORD page images pp. 452-455 (equations), read directly; pp. 447-451 (Figs 3-7) rendered at 250 dpi
  and read by eye. Full text: Sec. IV (protocol), Sec. V (equations).
- dyad: the `ListParse*`, `MaskingField`, `GatedItemWorkingMemory`, `HabituativeTransmitter`,
  `ShuntingCompetition` and `OdeFidelityChecker` sources, and the `docs/masking-field` notes. ART: RDR-014,
  020, 035, 084 and the T2 code survey.
- A full-model probe of eqs 4-20 (numpy, double precision, simultaneous explicit Euler), now only in the
  session scratchpad; Phase 0 commits it. Results: T1 scratch `e758c964`. The probe and the figure readings
  share one reader's transcription of the page images; Phase 0 adds an independent check.

#### Dependency Source Verification

| Dependency | Source Searched? | Key Findings |
| --- | --- | --- |
| `OdeFidelityChecker` (dyad test) | Yes | Relative tolerance 1e-3, absolute 1e-6 below 1e-3. Its sampling mandate: each sample needs at least two active, differing, coupled slots. Treats a step as first-order Euler. Reused unchanged. |
| `ListParseMaskingField` | Yes | Fixed denominators, simultaneous Euler, a rate check (max |rate·dt| < 1.5). Its masking kernel is the pattern for eq 17; its self-inclusion default is the opposite of what cARTWORD needs (OR-7). |
| `HabituativeTransmitter` | Yes | Clamps Z to [0, 1] and allocates `new float[n]` per step. Not usable. |
| `ListParseWorkingMemory` | Yes | Same shunting form as cARTWORD eq 15. |

### cARTWORD model as printed (Documented, page images pp. 452-455)

Indices: items and features i = 1..5; list chunks J = 1..7, where chunks 1-5 are the singletons {1}..{5},
chunk 6 is {1,2,3} and chunk 7 is {1,4,5}. |J| is the number of items in chunk J. `[w]+ = max(w, 0)`.

A shunting equation has the form dx/dt = −Ax + (B − x)P − (x + C)Q: excitation P drives x toward the ceiling B,
inhibition Q drives it toward the floor −C, so x stays in [−C, B] without clamping. An on-center
off-surround layer is one where each cell excites itself (P) and inhibits its neighbours (Q sums over k ≠ i).

Signal functions are Hill functions w^n / (h^n + w^n) (sigmoids) or threshold-linear:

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

Habituative gates. Each has the form dZ/dt = ε(1 − Z) − Z(λs + μs²), with ε = 0.01, λ = 0.1, μ = 3:

| Gate | Pathway | Driving signal s | Eq |
| --- | --- | --- | --- |
| Z^YF | upper Y to lower F | [Y − γ_Y]+ | 7 |
| Z^FE | F to E | [F − γ_F]+ | 9 |
| Z^EI | E to C^I | E | 11 |
| Z^IY | C^I to Y | C^I | 14 |
| Z^IX | C^I to X | C^I | 16 |
| Z^XL | X to C^L | X | 18 |
| Z^L | C^L self-excitation | C^L | 19 |

Weights, set by hand (p. 455): W_11 = W_22 = W_33 = W_44 = W_55 = 0.1; W_16 = 0.15, W_26 = 0.1, W_36 =
0.05; W_17 = 0.15, W_47 = 0.1, W_57 = 0.05; every other W_iJ = 0; and M_Ji = W_iJ (p. 454).

Working-memory property (derived). At an item with C^I_i = 0 and no other item active, eqs 13 and 15
linearized at Y = X = 0 (H off) have eigenvalues −0.1 ± √(d·e) = −0.1 ± 0.187: the isolated pair is a saddle
because d·e = 0.035 > 0.1². Eq 15's off-surround adds −1.25·Q_i to X's self-rate, where Q_i is the
off-surround input from the other items, so with items stored the growth is slower and stops for Q_i above
about 0.2 (inferred, not read: algebra on eq 15). An exact zero stays zero; any positive Y_i opens the
η-weighted top-down via H at once, whatever the growth rate.

### The pathway map that any module boundary must carry (Documented)

1. **Inter-area bottom-up**: lower layer 2/3 (C^I) drives both upper layer 6 (Y, eq 13) and upper layer 4
   (X, eq 15), each through its own habituative gate.
2. **Inter-area top-down**: upper layer 6 (Y) to lower layer 6 (F) (eq 4), driving once open, through f1,
   gated by the upper area's layer 2/3 through G, by Z^YF, and by the shunt (1 − F).
3. **Within-area layer 2/3 to layer 6**: lower C^I to F, on-center off-surround, driving (eq 4); upper C^L to
   Y through weights M, modulatory through H(Y_i) (eq 13).
4. **Within-area layer 4 to layer 6**: bE (eq 4) and dX (eq 13), driving.
5. **Within-area layer 6 to layer 4**: e F Z^FE (eq 8) and e Y (eq 15), driving.
6. **Layer 4 to layer 2/3**: 2E Z^EI one to one (eq 10); X to C^L through the weighted sum (70/|J|) W Z^XL
   (eq 17).
7. **Area-level reductions**: G is one scalar computed from the whole upper layer 2/3 and read by every
   lower layer 6 cell. H(Y_i) reads the target cell's own state.

This corrects the brief's sketch ("top-down from area k+1's layer 2/3 to area k's layer 6") and the survey's
("2/3 to 6 via H(Y)"): the H(Y) path is within the upper area, and the inter-area path is 6 to 6.

The pathway map as built, with the equation numbers of each layer:

![cARTWORD assembled from the kit](../figures/cartword-circuit.svg)

### Simulation protocol (Documented from text and figure axes; gaps flagged)

- Inputs are square pulses to one feature each, 50 ms long, back to back (p. 447). Amplitude 0.1, read from
  the INPUT axis of Figs 3, 5, 6 and 7; the text gives none. Research 7 fitted the input that drove the
  digitized runs, pulse by pulse and at an assumed 10 ms per unit, as 0.0475-0.05. That fit is the default
  since 2026-12-06 (OR-2); the plotted 0.1 stays selectable.
- Fig 3 ("1-2-3"): I_1 on [0, 50) ms, I_2 on [50, 100), I_3 on [100, 150). Fig 5 ("1-_-3"): silence on
  [50, 100). Figs 6 ("1-*-3") and 7 ("1-*-5"), where * is noise: noise on [50, 100), then I_3 or I_5.
- Noise: at each integration step one random feature is stimulated, which the paper calls equivalent to
  stimulating all five at one fifth strength (p. 449).
- Plots run 0-600 ms. No model time unit, integration method, step size, seed or initial values is stated.
- Fig 4 replots the Fig 3 run with its feedback signals, including G. Figs 8 and 9 are jTRACE, another model.

### cARTWORD figure targets (read by eye at 250 dpi, about ±5 ms and ±0.01; re-digitized in Phase 0)

The percept is [C^I_i − 0.5]+, the "Restored Percept" row of each figure. A primacy gradient is a working
memory pattern in which earlier items are stored more strongly.

| Fig | Quantity | Target |
| --- | --- | --- |
| 3 | percept intervals (peak) | item 1: 138-240 ms (0.078); item 2: 188-300 (0.088); item 3: 300-380 (0.050); items 4 and 5 never |
| 3 | list chunks | singleton 1 peaks about 0.75 at 75 ms; chunk 6 rises at about 90 ms to 0.72 at 105 (the rise onset stands in for the crossing with singleton 1 until Phase 0 digitizes it), stays the largest, 0.58 at 600; singletons 4, 5 near −0.7 |
| 3 | working memory at 300 ms | X = 0.17 / 0.16 / 0.14 (primacy); Y = 0.72 / 0.68 / 0.62 |
| 3 | features | F crosses 0.6 at about 102 / 145 / 238 ms; F_1 = 0.18 and E_1 = 0.035 at 50 ms |
| 4 | gate G | steps to 1 at about 45-50 ms and stays open to 600 ms |
| 5 | percepts | item 1: 155-288 (0.10); item 3: 313-402 (0.052); item 2 never; a gap of about 25 ms |
| 5 | working memory | Y_2 = X_2 = 0 throughout; X_1 about 0.20, X_3 about 0.17 at 600 |
| 5 | list chunks | chunk 6 overtakes singleton 1 at about 140 ms and stays the largest |
| 6 | percepts | item 1: 162-280 (0.10); item 2: 255-355 (0.075); item 3: 340-505 (0.09) |
| 6 | working memory at 300 ms | X = 0.14, 0.13, 0.10, 0.075, 0.075; Y_4 = Y_5 about 0.35 (by eye; digitized 0.286, see Reading A as built) |
| 6 | list chunks | chunk 6 crosses singleton 1 at about 135-140 ms and peaks at about 150 (round 1 read "wins at about 150"; the gate-round-2 critic read the crossing from the page image); Phase 0 digitizes the crossing |
| 7 | all | the mirror of Fig 6 (items 2↔4, 3↔5, chunks 6↔7) |

### Probe results (Verified by spike, double precision, at the printed readings)

Setup (the readings before research 6-8; the printed readings, superseded as the default by Reading A as built):
printed constants and weights; activities 0 and gates 1 at t = 0; amplitude 0.1; dt 0.005 model units
(0.001 gives the same numbers to three decimals). Quantitative numbers are in the predicted-outcome table
(Phase 3).

1. **Three readings were selected, all on Fig 3, one also on Fig 6.**
   - Time unit (OR-1): at 9 / 10 / 11 / 12 ms per unit the item-3 percept starts at 275 / 296 / 317 / 338
     ms against 300. At 1 ms per unit everything is over by 128 ms; at 20 ms timing is about twice late.
   - Each excluded reading below is measured by flipping it alone from the selected setting (10 ms per
     unit, rectified, K ≠ J); `dyad_rdr/093-research-5`.
   - Self-inclusion in the masking sum (OR-7): with K = J included, Fig 3 perceives item 1 over 118-383 ms
     and item 2 only over 188-206 ms (peak 0.002); item 3 never, and no F crosses 0.6. The LIST PARSE port
     found the opposite for LIST PARSE, so self-inclusion is a property of each paper.
   - Rectified chunk signals (OR-6): with even g and f2 (K ≠ J kept), negative chunks inhibit at nearly
     full strength. G still opens (44 ms), but Fig 3 perceives item 1 over 118-383 ms and item 2 only over
     188-206 ms (peak 0.002); item 3 never, and no F crosses 0.6.
2. **Under those readings the structure of Figs 3-7 appears**: percepts in order; chunk 6 (chunk 7 in
   Fig 7) overtakes singleton 1 at 87 ms in Fig 3, 144 in Fig 5 and 141 in Figs 6 and 7, and stays the
   largest to 600 ms (`dyad_rdr/093-research-5`); G
   open at 43 ms, a primacy gradient, the Fig 5 silence gap with Y_2 = X_2 = 0 exactly, restoration of item
   2 (Fig 6) and item 4 (Fig 7) after the final item arrives, and exact Fig 6/Fig 7 mirror symmetry, all under the
   deterministic one-fifth noise (finding 6 gives the random-noise result).
3. **Quantitatively the first and last percepts miss.** Item 1 starts early in every run (−24 ms in Fig 3,
   −41 in Fig 5, −52 in Fig 6), and the last percept of Figs 5 and 6 is late or weak. Chunk 6 in Fig 3
   has the wrong shape: the paper's peaks early (0.72 at 105 ms), the probe's is 0.549 at 105 and peaks at
   0.733 at 328 ms.
4. **The early feature trace fits no single time unit.** F_1 at 50 ms is 0.33 against 0.18; a fit of F_1
   alone wants about 20 ms per unit, and E_1 disagrees with that by about 1.5x. One suspected cause of the
   early item-1 percept, among others (initial state, input onset, the paper's unstated method).
5. **Three readings are immaterial** (under 5 ms or 0.005 on every quantity): f2(C Z) against f2(C)·Z in
   eq 17; driving Z^L with C^L against [C^L]+; the eq 14 superscript typo.
6. **With per-step random noise, the restored word depends on the draw** (an open miss against the paper's
   restoration claim, Gap 1). Fig 7 restores "1-4-5" in 2 of 6
   seeds and Fig 6 is correct in 3 of 4. A likely mechanism, not tested: the chunk weight on the middle item
   (0.1) is twice that on the final item (0.05), so a lead from the noise outweighs the final item.

**Hold-out accounting.** At the printed readings no figure is held out. Fig 4 is the Fig 3 run and Fig 7 is
Fig 6 mirrored, so they are consistency checks, not independent tests. That leaves three independent runs
(Figs 3, 5, 6). The printed readings were selected on Fig 3 and Fig 6, and the probe had seen Fig 5 before
this RDR was written. Fig 5 is the least contaminated run, not an unseen one. Reading A (research 6-8) was
selected on all four figures, against the 122 digitized quantities of `rootcause/score.py` and the 60
`expected.tsv` rows, so under A nothing digitized in Figs 3, 5, 6 and 7 is held out. The one check that played
no part in selecting A, the noise-only items of Figs 6 and 7, tests the amplitude only (Reading A as built).

### Where the quantitative misses come from (research 6-8; measured, fitted and inferred)

Under reading A the quantitative misses go away. This section records what supports each of A's three readings
and how firm that support is: OR-2 is measured, as a per-pulse fit at a fitted time unit; OR-8 is supported by
the paper's own prose; OR-18 is an inference. It does not show that A is what the authors ran.

The port is not the cause. Production agrees with the double-precision probe within the Phase 2 bounds, and
halving dt moves no gate quantity by more than a tenth of its tolerance (Phase 3 and 4 tests). The misses
disappear when three places, where the printed text and the digitized runs differ, are read otherwise. The
scripts are in `docs/cartword/rootcause/` (README there); T2 `dyad_rdr/093-research-7-input-drive` and
`dyad_rdr/093-research-8-zl-law` hold the records.

The input (OR-2; measured, conditional on the time unit). The figures plot the pulse at 0.1, and the page image
confirms the axis. The digitized runs behave as if driven at 0.05. After a pulse ends, F_1, E_1 and C^I_1 are
driven only by each other, so integrating each with the other digitized traces as its drive measures the time
unit with no input assumed: 10.25, 10.75 and 9.5 ms per unit by trace (F_1, E_1, C^I_1). At 10 ms per unit, the
input that drives F_i during each of the eight pulses of Figs 3, 5, 6 and 7 is 0.0475-0.05, fitted pulse by
pulse on a grid of ±0.0025. The noise segment of Fig 7 gives 0.0075, a quarter below the 0.01 that 0.05/5 would
give (`input_drive.py`; output in `rootcause/input_drive.out`). The amplitude is therefore a fit that depends on
the time unit, and the time unit itself spans 9.5 to 10.75 ms by trace. Whether the factor of 2 sits in the
plotting or in the simulation code cannot be told from the paper. Under A this accounts for OR-16.

The eq 17 self term (OR-8; text-supported). Checked against the page images of the published PDF on 2026-12-06:
eq 17 on p. 454 prints the self term as |J| f2(C_J^(L) Z_j^(L)), and the prose on p. 455 writes
|J| f2(C_J^(L)) Z_j^(L) twice, in the description after eq 17 and in the paragraph that introduces eq 19. The paper
disagrees with itself, and the digitized data favour the prose form. (The 2026-12-05 page check in T2
`ART_seminar/cartword-2011-constants-page-check` wrote f2(C_J) Z_J for the equation; that misread the
equation's self term, and `docs/cartword/transcription.md` section 1 was right.) The inversion
(below) fits the prose form better: chi2/n 0.42 for the prose form at the printed constants with Z^L depleted
by [C − 0.2]+, against 0.87 for the printed form's best zero-parameter law. That is a preference, not an
exclusion. The printed form also reaches 58 to 60 of 60 rows when two or three constants are tuned (eps for Z^L 2.6 to 7 times the printed value, plus a
depletion scale or rate; `rootcause/sweep/` families 1 grid, 1 eps and 1 nbhd). The stronger evidence is the
pair: the printed form with Z^L depleted by f2([C]+) and no other change reaches 58 of 60 and fails G5.3,
because singleton 1 leads again in Fig 5 at 357 ms (table below). A second reading, E, which keeps the prose
form and depletes Z^L by f2([C]+) with mu 7.14 for Z^L (printed 3), also reaches 60 of 60. The final-item rows
cannot separate A from E; A is preferred because it changes no printed gate constant.

What depletes Z^L (OR-18; inferred). Eq 19 prints raw C_J. The data want the chunk's thresholded output,
[C_J − γ_L]+, with γ_L = 0.2 as printed for eqs 6 and 13. No sentence states the threshold for eq 19, and
neither eq 17 nor eq 19 prints γ_L. Of the paper's other gates, only eqs 7 and 9 print a thresholded drive
([Y_i − γ_Y]+ and [F_i − γ_F]+); eqs 11, 14, 16 and 18 print raw drives (E, C^I, C^I, X). The pattern is two
gates of six, so this reading rests on a partial pattern and on the fit. Without the threshold (Z^L by [C]+)
only 40 of 60 rows pass, and moving γ_L to 0.15 or 0.25 lowers the 122-quantity score to 102 or 109.

Reading A is the three together, with every other number printed (ε 0.01, λ 0.1, μ 3, the 0.5 on eq 17's left
side, 10 ms per unit, OR-6 rectified, OR-7 K ≠ J). Two routes found it separately:

- A forward sweep over 72 structural readings at printed numbers (self-term form × depletion drive × reading
  of the 0.5). A is the only one that passes all 60 expected.tsv rows (`rootcause/sweep/`). It also ruled out a
  shared change to the gate constants, integration artefacts (Euler at 1, 0.5 and 0.2 ms, update order,
  per-step noise) and the 0.5 read as a multiplier.
- An inversion of eq 17 for the self term from the digitized chunk and X traces, with no gate law assumed,
  checked first on probe data (`rootcause/invert/`). The inversion prefers the prose form (above), and the
  recovered Z^L tracks A's. Forward, A matches all 122 digitized quantities of Figs 3, 5, 6 and 7 within ±10 ms
  and ±0.02 (`rootcause/score.py`, the scorer `invert/fwd.py` uses); the optimum sits on the printed threshold,
  depletion rate, ε and input, and moving any one lowers the count. Those 122 quantities are what A was selected
  on.

The two routes ran as separate agents but could read each other's interim notes, so they corroborate rather
than prove independence. Scores against expected.tsv's 60 rows (`rootcause/readings.tsv`):

| Reading | Rows passing | Singleton 1 leads again in Fig 5 |
|---|---|---|
| printed | 34 | no |
| input 0.05 alone | 36 | no |
| input 0.05, Z^L by f2([C]+) under printed f2(C Z) (the pair) | 58 | yes, at 357 ms |
| input 0.05, printed drive, Z^L rate × 0.2 | 55 | no |
| A | 60 | no |
| A without the threshold, Z^L by [C]+ | 40 | no |
| A at input 0.1 | 36 | no |

The earlier finding that Z^L must deplete about five times slower than eq 19 implies holds only under the
printed f2(C Z) form; under the prose form Z^L depletes at the printed rate and stops below C = γ_L.

What A is sensitive to. The time unit and the amplitude are fitted, and A depends on both
(`rootcause/sweep/robust.py`). A time unit of 9.5 or 10.5 ms drops A to 48 or 47 of 60 rows, and 9.5 fails
G5.3. An amplitude of 0.0475 or 0.0525 leaves 56 of 60 and moves the offset of the restored final item in Figs 6
and 7 by −33 or +28 ms. A Z^L rate of ×0.95 or ×1.05 moves it by −12 or +16 ms, and γ_L of 0.18 or 0.22 by +33
or −39 ms. The final item's timing moves about 6 ms per 1% change in amplitude or Z^L rate, and the amplitude is
measured only to ±0.0025, so that row alone cannot exclude a tuned alternative. A has no tuned gate-law
constant; the time unit and the amplitude are fitted, and A is sensitive to both.

Random noise, one feature per step at full amplitude, seeds 1-20, gives two sets of counts from two generators.
With numpy draws (`noise_seeds.py`, output in `rootcause/noise_seeds.out`) A restores 8 of 20 in Fig 6 and 11
in Fig 7, the printed reading 9 and 11, the f2 pair 0 and 2. With the Java draws of `CartwordFigs567Test` A
restores 11 and 8 and the printed reading 12 and 8. The counts agree in kind, not seed for seed, and A restores
no better than the printed reading either way. Every reading perceives one whole word on every seed. This is an
open miss against the paper's restoration claim, not a gate (Gap 1).

No source states cARTWORD's gate law, input or step: the literature checklist (T1 tags zl-hunt,lit2) covered
Magnuson 2015, the 2016 reply, Grossberg 2013 and the 2021 book, ARTWORD, ARTPHONE, LIST PARSE and K&G 2014;
the dissertation (OpenBU 2144/31574; ProQuest 3500429) is restricted and will not be pursued. OR-18 is
recorded as inferred, with reading E (Z^L depleted by f2([C]+) at mu 7.14) as the documented alternative that the
published figures cannot separate from A. Reading A is the production default (decided 2026-12-06); the printed
readings stay selectable as run parameters.

### Open readings the text leaves to the implementer

Readings that select behaviour are construction or run parameters, each with the default the evidence
selects: OR-1 to OR-8 and OR-18. The rest are fixed interpretations written in the javadoc convention sheet.

- **OR-1 Time unit.** Not stated. Fitted once in Phase 0 by the objective stated there; the probe's value is
  10 ms per unit.
- **OR-2 Input amplitude.** 0.05 (default, reading A). Measured: research 7 fitted the input pulse by pulse
  (0.0475-0.05, grid ±0.0025), conditional on the time unit, which the three traces put at 9.5-10.75 ms per
  unit. The figure axes read 0.1; that value stays selectable.
  Amended 2026-12-12 (lamina-50b): 0.05 is no longer the default. It was fitted to the digitized figures, a fit RDR-100 decision 3 rules out as the
  way to choose a default, and the reason first given here, that under the declared capability tests it does worse than the print (restoration under random noise 17 of 50 at 0.05 against 31 of 50 at
  0.1), was a readout artifact (revised 2026-12-12, lamina-d21: with the claim's own readout A is 29 of 50 against 31 of 50, a coin flip at both). The default is the printed 0.1 (`CartwordProtocol.AMPLITUDE`); 0.05 is `READING_A_AMPLITUDE`, selectable.
- **OR-3 Initial values.** Activities 0, gates 1 (their recovered level).
- **OR-4 Integration.** Simultaneous explicit Euler, dt 0.0025 units (decided 2026-12-06; 0.005 before). Under reading A
  the late events of Figs 6 and 7 carry first-order Euler error of about 2 ms at 0.005 (dt, dt/2, dt/4 offsets
  507.8, 506.5, 506.0 ms), which broke the pre-declared dt/2 bar; halving the step keeps the bar.
- **OR-5 Noise.** Gates use the one-fifth deterministic noise the paper states as equivalent in the mean; random noise is an experiment.
- **OR-6 Negative chunk signals in eq 17.** g and f2 are even functions; rectified (selected on Fig 3).
- **OR-7 Masking sum in eq 17.** Excludes K = J (selected on Figs 3 and 6).
- **OR-8 Form of eq 17's self term.** f2([C]+) Z, as the prose on p. 455 writes it (default, reading A).
  Text-supported: the prose writes this form twice (after eq 17 and in the paragraph introducing eq 19), the
  equation on p. 454 prints the other, as the page images show (checked 2026-12-06), and the data favour the
  prose form (research 8). Eq 17 prints f2(C Z), which stays selectable. Not immaterial.
- **OR-9, OR-10 Unprinted sums.** Eq 17's bottom-up term is Σ_i; eq 13's top-down term is Σ_J f2([C^L_J − γ_L]+) M_Ji.
- **OR-11 Negative gate drive.** Chunks reach −0.75, where λs + μs² is positive again. Use the printed C.
  Immaterial.
- **OR-12 Eq 14 superscript.** Prints Z^IX where Z^IY is meant. Immaterial; separate arrays.
- **OR-13 H(Y_i) with a strict w > 0.** Correct only if a never-driven item stays exactly 0.0f, which the
  equations guarantee (every input term is a product with a zero). Load-bearing
  (Gap 2): H flips at any positive Y_i, so a leak of any size opens top-down feedback. Pinned by the
  never-driven invariant (Test Plan).
- **OR-14 Typos with no effect.** Eq 15's heading calls X a layer 6 cell; eq 8's text cites "(5)".
- **OR-15 Weights.** Hand-set; no learning law in cARTWORD.
- **OR-16 Early feature trace.** No single time unit fits F_1 and E_1 at 50 ms at amplitude 0.1. Resolved under
  A by research 7: at amplitude 0.05 and 10 ms per unit every pulse fits.
- **OR-17 Quantitative misses at the fitted time unit.** Resolved under reading A, an inferred reading
  (2026-12-06). Under the printed readings the first and last percepts, the list chunk's time course in Figs 3
  and 5-7, singleton 1's peak, the F crossings and Y at 600 ms missed (Phases 3 and 4). Research 6-8 found that
  reading OR-2, OR-8 and OR-18 otherwise removes every miss. Under reading A all 163 digitized quantities are
  gated and pass (`out/ungated.tsv` replaces `out/fig567_ungated.tsv`). The 163 is a fit statistic: about 122 of
  the quantities were scored while A was selected, and the noise-only rows (Held-out check in Reading A as
  built) test OR-2 only.
- **OR-18 What depletes Z^L (eq 19).** The chunk's thresholded output [C^L − γ_L]+ (default, reading A;
  research 8). Inferred: no sentence states the threshold for eq 19, which prints raw C^L. Of the paper's other
  gates only eqs 7 and 9 print a thresholded drive; eqs 11, 14, 16 and 18 print raw drives. Raw C^L as printed
  stays selectable.
  Amended 2026-12-12 (lamina-50b): the thresholded drive is no longer the default. It was inferred from the digitized figures, which is a fit, and the
  paper's claims were first said to score it below the print (restoration under random noise 17 of 50 with it and OR-2's 0.05, 31 of 50 with raw C^L at 0.1; W2c 9 of 50
  against 366 of 400 undecided); both counts were artifacts of the readout and of the jittered W2c (revised 2026-12-12, lamina-d21: restoration 29 of 50 against 31 of 50, and a W2c boundary of 102 ms at A against 124 ms at D, both past the paper's 100 ms). The default is eq 19's raw C^L (`UpperParams.published()`); the thresholded drive is `UpperParams.readingA()`, selectable.

### Key Discoveries

- **Verified** (spike): probe findings 1-6 above, at the printed readings, including the hold-out accounting.
- **Fitted and inferred**: reading A. The input amplitude and time unit are fitted, eq 17's self term follows the
  paper's prose, and the Z^L threshold is an inference (Where the quantitative misses come from).
- **Verified** (measurement, LIST PARSE closed loop): without an H gate, a working memory with b·e > a² grows
  a phantom item from uniform top-down (Gap 2).
- **Documented**: every cARTWORD constant is printed; the gaps are protocol and three implied sums or
  rectifications. Inter-area top-down runs layer 6 to layer 6.

### Critical Assumptions

- [x] With OR-1, OR-6 and OR-7, the printed equations reach Fig 3's structural targets (at the printed readings;
  reading A is a fit). — **Status**:
  Verified on the figure the readings were selected on, so not an independent test — **Method**: Spike
  (double-precision probe)
- [x] The probe's transcription of constants and equations matches the page images. — **Status**:
  Verified (independent transcription in Phase 0, eq 10 reconciled; eqs 14, 17 and 19 re-checked against the
  page images 2026-12-06, including eq 17's self term on p. 454 against the prose on p. 455) — **Method**: Independent transcription in Phase 0 (`docs/cartword/transcription.md`)
- [x] FP32 Java matches the double probe on event times and peaks within the Phase 2 bounds. — **Status**:
  Verified (Phases 2-4; at reading A, values within 5.0e-4 and events within 0.014 ms) — **Method**: Spike in
  Phase 2, `CartwordProbeTest`
- [waived: the text is silent; kept as reading OR-3, consistent with every reproduced figure] Zero activities
  and unit gates at t = 0 are the paper's initial state. — **Method**: Docs Only; recorded as OR-3
- [x] One role kernel per layer serves both cARTWORD populations of that role with no mode flag. —
  **Status**: Verified — **Method**: Acceptance test in Phase 1
  (`CorticalStructureTest.oneRoleKernelPerLayerServesBothAreas`, `roleKernelsBranchOnNothing`)

## Proposed Solution

### Approach

Phase 0 commits the probe, re-digitizes the figures, cross-checks the transcription and fits the time unit,
before any production code. cARTWORD is then ported term by term, OR-1 to OR-7 as named parameters, in
`com.hellblazer.lamina.cortical` on the boundaries below, and gated on Figs 3-7 with the predictions stated in
Phases 3 and 4. Only the scalar path is built; SIMD and GPU are designed now and built later, each behind an
equivalence test against it.

### Module boundaries and architecture

The boundaries come from the ART code survey (T2 `ART_seminar/art-laminar-code-survey`, 2026-12-05), which
cites file and line for each failure; this RDR cites its failure numbers, not its lines. ART is frozen as
history and dyad is the home, so the survey's "resolve the ART and dyad copies first" step does not apply.
The dyad copies of ART classes (`ShuntingCompetition`, `HabituativeTransmitter`, `CompetitiveQueuing`,
`GatedItemWorkingMemory`) are legacy, left untouched, and deleted when their callers move. Nothing below
exists for a paper not yet ported, with two exceptions. The batch axis of the state layout, which v1 builds
because the follow-on's sizes need it and adding it later would change every kernel signature (Performance
design). And P1's factored masking sum, which is in the circuit although cARTWORD's seven chunks do not need it,
for the follow-on's 205 to 3,609 chunks (Performance design, "The masking sum, factored"); the dense form stays as
`DenseMasking`, the reference.

| Unit | What it owns | Why this boundary |
| --- | --- | --- |
| `kernel` | Pure `static` functions over `float[]`: the shunting rate (the one owner of that equation in the new code); Hill and threshold-linear signals with their constants as data; the habituative gate rate; G (eq 6); H (eq 13). | Survey failure 9: the shunting equation is hand-written at many sites with the floor sign drifting between (x + C) and (x − C). One owner puts the sign under one fidelity test. |
| `pathway` | Immutable wiring records: **Term** (adds to the target's excitation; a sealed interface of seven kinds, `Linear`, `Gated`, `Rectified`, `Hill`, `GatedHill`, `HillOfGated` and, for reading A's self term, `HillTimesGate`, flattened at construction by `TermSet`; Phase 1 had one record, `Driving`); **Modulatory** (a term inside the target's excitation, multiplied by H of the target); **OffSurround** (Σ_{k≠i}, as total minus self); **Habituated** (holds ε, λ, μ and the offset of its gate array Z in the target area's state slab; Z itself lives in the slab with every other state value). Weights are plain `float[]` fields of the phase-A reduction that reads them (W and M are read only by `WeightedSum`); there is no weight type until learning arrives. Weighted sums over another population are not pathways but phase-A reductions (below). | Survey failure 5: modulation applied as a gain multiply on the target's state. A type that can only add a term inside the shunt cannot be misused that way. |
| `layer` | `Layer6`, `Layer4`, `Layer23`: one fused cell loop each, reading its pathways inline; a params record whose every constant cites equation and page (or, for a value the paper does not print, its OR reading or engineering reason; Phase 1 step 6); no default constants. | Survey failures 1 and 7: uncited engineering constants and a dead leak term. With a provenance field per constant, an uncited value has nowhere to sit. |
| `module` | `CorticalModule`: one area's three layers, its phase-A reductions (G, totals, weighted sums, masking), its state and scratch buffers. One class serves both areas; the reductions are a list of typed records. | Survey failures 8 and 14: allocation per step, and layer 4 reading previous-step layer 6. Module-owned buffers and the two-phase step remove both. |
| `module.Projection` | The inter-area seam, two methods: `bottomUp` (lower C^I to upper Y and upper X, each habituated; eqs 13, 15) and `topDown` (upper Y to lower F through f1, gated by the upper G and Z^YF; eq 4). | Survey failure 9: the bottom-up/top-down sequence was hand-written four times. Keeps the survey's good two-method projection pattern. |
| `cartword` | `CartwordCircuit`: two modules, one projection, the step sequence, two params records citing each printed constant, and the input protocol in milliseconds converted once (OR-1). | The proof point. There is no general stack class; with two areas the circuit sequences them itself. A stack is extracted when a third area exists. |

**Resonance is not a detector.** G and H(Y_i) are Heaviside terms the paper prints inside its equations.
They are evaluated in phase A like any other term: no resonance object, no latch, no predicate with side
effects (survey failure 6, where resonance was decided by if-statements and a detector latched).

**Tests drive production.** Each module gets an `OdeFidelityChecker.Subject` that loads state into the
production buffers and calls the production step. The figure gates drive `CartwordCircuit` (survey failure
12: tests that constructed no layer, and parity tests that never compared against the scalar base).

**Kept as patterns**: validated params records, precomputed kernels, the two-method projection, dyad's
allocation-free step and `OdeFidelityChecker`. **Not reused**: `GatedItemWorkingMemory`, which the survey
proposed for eq 15 but which is the K&G 2014 gated form; eq 15 has `ListParseWorkingMemory`'s shape.

Constraints the boundaries meet: `Projection` carries the pathway map, and G is computed before the cell
loops and read by the other area (Phase 1 fidelity checks and Phase 3 gates); `Modulatory` evaluates H on
the target cell inside its loop (the never-driven invariant, Phase 4); self-inclusion, rectification and eq
17's time scale are params fields (reading tests, Phase 3); the hot-loop contract holds (allocation test
and Phase 2 JMH); every constant comes from a params record citing equation and page, or an OR reading or
engineering reason where the paper prints none (the provenance test, Phase 1).

As built, the three role kernels and the package structure look like this; the column is drawn with the
item area's terms.

![One cortical area: layers 6, 4 and 2/3](../figures/laminar-column.svg)

![Package structure and the integration step](../figures/library-structure.svg)

### Technical Design

#### Hot-loop contract

- **State** lives in buffers owned by each module (Performance design). Weights W and M are separate dense
  `float[]` (5 × 7), because M = W^T is a printed equality, not a sharing rule.
- **Two-phase simultaneous Euler.** Simultaneous (Jacobi) Euler means every derivative in a step is computed
  from the state at time t, in both areas, before any state is replaced. Phase A computes the reductions
  (G, off-surround totals, the masking, top-down and bottom-up sums m_J, td_i and b_J). Phase B runs each layer's cell loop. No
  population reads another's new state within a step. No clamping: the shunting terms bound the state.
- **No virtual dispatch per cell.** Options considered: (a) a hand-written final class per population;
  (b) role kernels whose single cell loop reads typed pathway arrays, one inner loop per pathway kind, with
  no switch on kind and no interface call; (c) term lists interpreted per cell through a switch; (d) one
  pass per term accumulating into scratch; (e) generated code. Choice: (b). (c) is a configuration
  language; (d) breaks kernel fusion; (e) is out of proportion.
- **What (b) must show.** The two populations of a role share the shunting skeleton and little else:
  F has an off-surround and a gated top-down term, Y has a modulatory term and none; C^I has no inhibition,
  C^L has the masking term with floor −1. Under (b) the differences are data: pathway arrays (empty where a
  population has none of a kind), the phase-A scratch entries a layer reads, signal parameters, the
  time-scale factor and the floor C. Acceptance
  test: one `Layer23` class instantiated twice serves C^I (eq 10) and C^L (eq 17), and one `Layer6` serves F
  and Y, with no mode flag, no branch on population, and no `instanceof`; checked by a source scan plus the
  fidelity checks on both instances.
- **Phase-A reductions.** Three sums over a whole population (the other population for td_i and b_J, C^L itself for m_J) fit no pathway kind: eq 13's
  top-down Σ_J f2([C^L_J − γ_L]+) M_Ji, eq 17's bottom-up (70/|J|) Σ_i X_i W_iJ Z^XL_i, and eq 17's masking
  m_J (weighted by |K∩J|, K ≠ J; not total minus self). They are typed reduction records run by
  `CorticalModule` before the cell loops: **Total** (Σ over a population, for G and the off-surrounds),
  **WeightedSum** (Σ_k s(x_k)·w_ki·[gate], for td_i and b_J) and **Masking** (m_J with precomputed
  denominators). Each writes a named scratch entry; a layer reads that entry as one more input term. The
  reductions loop over records, not cells, so there is no per-cell dispatch.
- **Fusion.** The cell loop is the outer loop. For each cell it reads that cell's state and each pathway's
  input once, accumulates P and Q in local variables, and writes the new state once. Reductions run in a
  pre-pass. Layers are separate loops; fusing F, E and C^I into one loop over i is what the hand-fused oracle
  does, and the JMH comparison measures the cost of not doing it.
- **Fallback triggers** for (a), for a role or for all: the acceptance test cannot pass without a mode flag
  or branch on population (generality), or a role-kernel step is more than 1.2x the hand-fused step in JMH
  (speed). The oracle steps the same batched slab layout, so the ratio measures role-kernel cost alone, not
  layout cost, which fallback (a) could not remove. Either is recorded with its evidence.
  Decided 2026-12-05, after the Phase 2 measurement: the speed trigger fired (3.58x for the per-cell interpreter, 3.89x for
  the kept typed form, at B = 1) and the role
  kernels are kept; the 1.2x bar is replaced by the measured cost, and speed moves to the SIMD/GPU work with
  its own bar (Phase 2 step 3 note, Performance Expectations). The generality trigger stands.
- **Signal functions as data.** f1, f2 and g are Hill functions with n = 2; one `static` method takes (γ, n,
  h², rectify) as final fields set at construction, so a new signal function is new data. As built in Phase
  2 that is two `static` methods, `Kernels.rectified(w, γ, lo)` (lo = 0 rectifies, −∞ does not) and
  `Kernels.hill(u, n, h²)`, fed from the `Signal` record's fields at construction.
- **Precomputed constants.** 70/|J| and |J| (eq 17) are `float[]` per chunk; the masking denominators are
  precomputed; Hill h² values and the time-scale factor (1/0.5 for eq 17) are fields. Milliseconds are
  converted to model units only at the input protocol.
- **FP32 decision.** FP32 throughout, including every sum; no double accumulation. In cARTWORD the longest
  sum has 7 terms, so its rounding error is below 7 ulp (an ulp, unit in the last place, is the spacing
  between adjacent floats, 2^-24 relative). If FP32 misses the probe bounds, that is a finding: first
  compare against the probe at the step where they part; compensated (Kahan) summation in float is the
  remedy, which stays FP32.

#### Stepping scheme and stability

The self-rate of a population is |∂(dx_i/dt)/∂x_i|: for a shunting cell, A + P_i + Q_i times its time
scale. At the printed constants it reaches about 12 per unit (F) and 14 (C^L); gates reach ε + λ + μ ≈ 3.1.
Explicit Euler is stable for rate·dt < 2, and dt 0.0025 gives about 0.035 (0.07 at the original 0.005). f1 is nearly a step (half-saturation
0.01), so the Y-to-F coupling is steep (up to about 195 per unit), and a check on the self-rate alone does not
see cross terms. Two guards, in the manner of `ListParseMaskingField`. The first, as built, is `RateCheck`: it
checks the Euler increment of each cell's whole derivative, |rate·dt| <= 1.5, not A + P + Q, and throws past
that (an increment above 1.5 has moved an activity out of [−1, 1]). It runs in the cell loops of Layer6, Layer4
and Layer23 behind a `static final` flag read from `lamina.cortical.rateCheck`, which the pom sets for surefire
and which is off in production, so the JVM's just-in-time compiler removes it; `RateCheckTest` and
`CartwordStepTest.anUnstableStepTripsTheRateGuard` cover the throw path. The second is a dt-halving test on
every gate quantity.

G and H switch discontinuously, and Euler places each switch to within one step (0.05 ms at dt 0.005; 0.025 ms at dt 0.0025). A pointwise
comparison across a switch can differ by a full jump, so every comparison between two runs (FP32 against
the probe, dt against dt/2, Fig 7 against Fig 6, SIMD or GPU against scalar) uses three measures:

1. event times (percept onsets and offsets at γ_I, G opening, F crossing 0.6, chunk overtakes), within a
   stated time bound;
2. peak values, within a stated value bound;
3. pointwise values only at samples at least 2 ms from any event in either run.

The pointwise measure acquired a time allowance in the dt/2 comparisons: the local slope times one step on
Fig 3, times the run's largest event shift on Figs 5-7 (decided 2026-12-05; Phase 3 and Phase 4 as built).

### Performance design

Sizes. cARTWORD has 69 state values (30 in area 1, 25 in area 2's items, 14 in its chunks); a 600 ms run is
12,000 steps and costs milliseconds. This section is for the follow-on's sizes: a field over every ordered list
of up to 4 items from a 5- to 9-item alphabet has 205 to 3,609 chunks, selectivity sweeps run one network per
list over several seeds, and learning needs 1e4 to 1e5 presentations. v1 stays scalar; the seams are fixed
now so that SIMD and GPU later change kernel bodies, not module interfaces.

#### Buffers: reads, writes, iteration

- **Layout.** Each module owns one state slab, a single `float[]` holding every variable of the area at a
  fixed offset, laid out [variable][cell][batch] with batch innermost, and every kernel takes (array,
  offset, cells, batch). v1 runs with batch extent B = 1 in production, and the Phase 1 batch test runs
  B = 3 with distinct members (Fig 3, 5 and 6 inputs) against three B = 1 runs, so the stride and the
  per-member reductions are exercised from the start; identical members would hide a sum that crosses
  members.
  Adding SIMD or GPU later then changes kernel bodies, not offsets, signatures or reductions. As built, term
  evaluation in the layer loops is per cell (`TermSet.eval`); SIMD over cells or batch turns that loop over,
  as `TermSet.fill` already is for the phase-A reductions, so it rewrites the layer loops as well as kernel
  bodies, while offsets, the slab and the module and pathway records carry over. Structure-of-arrays
  holds inside the slab: each variable is a contiguous run. One slab per area gives one allocation, one
  locality region, and one array to snapshot.
- **Ping-pong, not derivative-then-commit.** Each module owns two slabs, `cur` and `next`. Phase B writes
  next = cur + dt·f(cur) in the loop that computes f, so there is no derivative buffer and no commit pass;
  against a derivative buffer plus in-place commit, that saves one buffer and one read-modify-write pass over
  all state per step, and it is the shape a GPU wants. The circuit swaps both modules' references together
  at the end of a step (no copy), because each area reads the other's `cur`. `OdeFidelityChecker` treats a
  step as first-order Euler, so it checks (next − cur)/dt directly.
- **Scratch.** Reductions write a small preallocated scratch array per module, one set per batch member: G, three off-surround
  totals, td_i (5), b_J (7), m_J (7). Nothing is allocated after construction (the allocation check, Test Plan).
- **Read and write sets.** Each state value is written exactly once per step. Gate updates fuse into the
  phase-B loop that holds the gate's driving signal s in a register: the loop that reads the gated pathway,
  or, when only a phase-A reduction reads it (Z^XL, read by b_J), the loop of the source population (X),
  since phase A writes scratch only:

  | Pass | Reads (cur) | Writes (A: scratch; B: next) |
  | --- | --- | --- |
  | A: area-1 reductions | C^I, I, F | Σ[C^I − γ_I]+, Σ(I + F) |
  | A: area-2 reductions | C^L, X, Y, C^I, Z^IX, Z^XL | G, td_i, b_J, m_J, Σ(2e C^I Z^IX + eY) |
  | B: F (Layer6) | F, I, E, C^I, Y, Z^YF, G, totals | F, Z^YF |
  | B: E (Layer4) | E, I, F, Z^FE, totals | E, Z^FE |
  | B: C^I (Layer23) | C^I, E, Z^EI | C^I, Z^EI |
  | B: Y (Layer6) | Y, C^I, Z^IY, X, td_i | Y, Z^IY |
  | B: X (Layer4) | X, C^I, Z^IX, Z^XL, Y, total | X, Z^IX, Z^XL |
  | B: C^L (Layer23) | C^L, Z^L, b_J, m_J | C^L, Z^L |

  All phase B loops read only `cur` and scratch, so their order is free and they could run concurrently.
- **Zero-copy across boundaries.** `Projection` reads the other module's `cur` slab at an offset; nothing is
  copied between areas. A test recorder copies selected values into a preallocated buffer every 1 ms (40
  steps at dt 0.0025; 20 at the original 0.005), never the full state per step, and detects event times from consecutive samples.
- **The masking sum, factored.** Eq 17's inhibition m_J = Σ_{K≠J} g_K|K|(1 + |K∩J|) / D_J, with
  D_J = Σ_{K≠J} |K|(1 + |K∩J|) a constant, read literally, is a dense matrix-vector product: O(chunks²) per
  step, 49 entries here and 13 million at 3,609 chunks. Because |K∩J| counts the items K and J share, it
  factors exactly:
  - T = Σ_K g_K|K| (one pass over chunks);
  - u_i = Σ_{K∋i} g_K|K| for each item i (one pass over chunk memberships);
  - m_J = (T + Σ_{i∈J} u_i − g_J|J|(1 + |J|)) / D_J, where the subtracted term removes K = J (OR-7).

  The cost is O(chunks × items per chunk): per member, two passes over the chunk memberships and a few
  operations per chunk, about 38,000 operations at 3,609 chunks (13,761 memberships) instead of 13 million,
  and about 2,000 instead of 42,000 at 205. v1 implemented the literal dense form, which a reviewer checks
  against the page (as built, the reductions drop zero weights once at construction, `Rows`, keeping the
  dense order of the rest; the oracle stays fully dense). P1 put the factored form in the circuit, admitted
  by equivalence to the dense form within the reduction bound below; the dense form stays as `DenseMasking`,
  the reference the tests check against. The bottom-up b_J needs no factoring: `SumPass` already walks only
  each chunk's nonzero weights, which are its members.

#### SIMD

SIMD (single instruction, multiple data) runs one instruction over a vector of floats, its lanes, through
the JDK Vector API (`FloatVector`, incubator module `jdk.incubator.vector`). The ART `simd-patterns` rules
apply: `FloatVector.SPECIES_PREFERRED` held in a `static final` field; `loopBound` with a scalar tail;
constants broadcast outside loops; FMA (fused multiply-add, one rounding for a·b + c); `max(0)` for [w]+ and a
compare mask with blend for H; no SIMD below 64 elements.

- **What vectorizes.** No cARTWORD loop has 64 elements, so a single cARTWORD network stays scalar. In the
  follow-on, the chunk loops (C^L, Z^L, T, the m_J gather) vectorize over chunks. For the m_J gather each
  chunk's member items are stored in 4 padded slots, slot-major, with a sentinel index pointing at a zero,
  so Σ_{i∈J} u_i is 4 vector gathers with no ragged tail. The per-item u_i scatter is irregular and stays
  scalar, or is transposed to an item-major member list.
- **The batch dimension.** The main SIMD win at cARTWORD size is running many networks in lockstep: B lists
  or seeds, with layout [variable][cell][batch] so the innermost loop runs over batch lanes. Every layer then
  vectorizes over B, whatever its cell count.
- **The ART block-mean bug, avoided by rule.** ART's vectorized twins called `reduceLanes` (a horizontal sum
  across lanes) where each lane needed its own value, so results depended on the vector width (survey
  failure 2). The rule here: a horizontal reduction is legal only when the lanes are cells of one network.
  When lanes are batch members, G, the off-surround totals, T and u_i are per-lane sums over cells, done with
  vertical adds; `reduceLanes` never crosses a batch.
- **Never-driven lanes.** Masked blends and FMA on zero inputs must return exactly 0.0f; the never-driven
  invariant (Test Plan) runs in the SIMD suite at every width.
- **Equivalence to scalar.** Elementwise kernels are bit-identical to a scalar reference that calls
  `Math.fma` in the same places. Reductions reorder sums: |Δ| ≤ n·2^-24·Σ|terms| for n terms. Full runs use
  the three measures (event times within one step, peaks and pointwise within 1e-5), at every vector width
  the API offers (64 to 512 bits) and at sizes 1, lanes − 1, lanes, lanes + 1 and 3,609, so tails are covered.
- **Crossover.** Scalar below 64 elements, SIMD from 64 to about 65,000, GPU above that or at batch ≥ 64.
  These are ART measurements on an M4 Max; dyad re-measures them with JMH before relying on them.

#### GPU

A GPU dispatch costs about 0.3 ms, so a single cARTWORD run would pay 3.6 s of overhead to save milliseconds,
and a single 3,609-chunk field with the factored masking sum (about 38,000 operations) is inside the SIMD range.
The GPU case is the batch: a sweep of 205 to 3,609 such networks, millions of values per step.

- **Framework.** gpu-support (`com.hellblazer.gpu-support`): `ComputeService` picks Metal (Apple's GPU API),
  then OpenCL (the portable one), then CPU; `ResourceHandle` frees each native buffer in try-with-resources
  (RAII: a resource lives exactly as long as its owner's scope); `MemoryPool` reuses buffers;
  `CICompatibleGPUTest` runs GPU tests where a GPU exists, with a non-vacuity assert so the suite cannot
  skip on a machine that has one.
- **Layout.** [variable][cell][batch], batch innermost, so adjacent work items (GPU threads) touch adjacent
  addresses. Elementwise passes run one work item per (cell, batch); per-lane reductions (G, totals, T, u_i)
  run one work group (threads sharing local memory) per batch member.
- **Residency.** Both ping-pong slabs live on the device. A run encodes all its steps in one command buffer
  (the GPU's queue of recorded work), slabs alternating, with no host synchronization per step. The host
  reads back only results: per-lane event times and peaks detected on the device, and 1 ms recorder samples
  when a test asks. On Apple silicon the buffers are `Arena` segments (the JDK's foreign-memory API), 4096-byte
  aligned and wrapped as Metal shared storage, so the read-back is zero-copy.
- **First kernel.** The fused batch cell pass for the chunk layer, C^L and Z^L, with the factored masking
  sum. The dense masking matrix-vector product is not a GPU candidate once the factorization exists.
- **Equivalence.** As for SIMD, per lane: one step from identical state within the reduction bound, full
  runs by the three measures, and the never-driven invariant on every lane. Fast-math stays off (Metal
  `fastMathEnabled` false; no OpenCL `-cl-fast-relaxed-math`): it changes rounding and can create or erase a
  zero.

#### Phasing

- **v1 (this RDR's Done):** scalar fused kernels over the batched layout at B = 1 (tested at B = 3),
  ping-pong slabs, per-member reductions, the dense masking form, the hand-fused oracle, and a JMH baseline.
- **P1:** factored masking, scalar. The bottom-up sum already ran by chunk membership; P1 measures it.
- **P2:** SIMD over chunks and over the batch dimension; the pom gains `--add-modules jdk.incubator.vector`
  for the compiler and surefire (Maven's test runner).
- **P3:** GPU batch through gpu-support; the pom gains gpu-support and `--enable-native-access=ALL-UNNAMED`.

Each of P1-P3 is its own bead. P2 and P3 are triggered by the follow-on's sizes; P1 was built in v1 (the second exception in Module boundaries). Each lands only with an equivalence test
against the scalar path and a JMH number showing the gain, and none may change a fidelity gate or a figure
gate's tolerance. P1 landed with two of its three pre-declared targets missed (below). Decided 2026-12-06: the
misses are accepted as recorded; P2 owns further speed (ART-q1c2.3). The scalar path stays as the oracle. Since the 2026-12-05 decision (Hot-loop contract) the
speed bar belongs here: each of P1-P3 states, before it starts, a target ratio against a hand-fused scalar
step at the follow-on's sizes and batch, not only a gain over the role-kernel path.

P1 target, stated 2026-12-05 before implementation and committed with it (bead ART-tvzs.14). The bottom-up b_J already runs
by chunk membership: `SumPass` walks only the nonzero weights of each column, O(chunks x items per chunk).
P1 is therefore the masking sum alone. Sizes are every ordered list of 1 to 4 distinct items over 5 items
(205 chunks) and over 9 items (3,609 chunks), at B = 1. The factored pass computes
m_J = (T + Σ_{i∈J} u_i − s_J g_J) / D_J, with s_J = |J|(1 + |J|) when the sum excludes K = J and 0
otherwise, and requires each chunk's items to be distinct (checked at construction).
1. Equivalence: per chunk, |factored − dense| <= 2 n 2^-24 Σ|terms| / D_J + 2 · 2^-24 |dense|, with
   n = chunks + |J| + 1 (the longer of the two forms' sums, plus one rounding of each result), at 7, 205 and
   3,609 chunks, self-inclusion on and off, B = 1 and B = 3, on seeded random signals; all-zero signals give
   exactly 0.
2. No cARTWORD tolerance changes; the probe, oracle, batch and never-driven tests pass unchanged.
3. JMH, masking pass alone: factored at least 20x faster than dense at 205 chunks and at least 200x at
   3,609 (operation counts predict about 25x and 450x), and within 1.2x of a hand-fused loop computing the
   same factored sum.

P1 as built and measured (2026-12-05; JMH on chas, Linux x86-64, `lab-s`, one fork, 5 x 1 s; log
`docs/cartword/bench/p1-factored-masking.txt`). The "step" in the targets above is the masking pass alone:
no hand-fused step exists at 205 or 3,609 chunks, so the whole-step ratio the Hot-loop contract asks for is
deferred to the follow-on's first circuit (ART-tvzs.15). The benchmark covers the Linear term and the Hill
term the circuit uses, at B = 1 and B = 3.
1. Met. The tests check the bound above at every listed size and setting, one-hot inputs with K = J excluded
   (the factored form leaves a rounding residue where the dense form gives exactly 0, bounded and tested),
   and a winner near 1 with losers from 1e-3 down to 1e-9 against double-precision literal sums. Because
   the n-scaled bound is loose at 3,609 chunks, one more test uses integer signals, for which every partial
   sum is exact in float: each m_J equals the double-precision sum within 2 x 2^-24 relative at all three
   sizes. A 0.1% error injected into the self term fails it at every size.
2. Met. The cARTWORD tests pass unchanged with the factored pass in the circuit.
3. Partly met: two of the three pre-declared targets were missed (20x at 205 chunks, measured about 14x to 16x;
   1.2x of hand-fused, measured 1.28x to 1.39x), and the 200x target at 3,609 chunks was met. Over dense, the
   factored pass is 15.6x faster at 205 chunks (Hill term 14.7x; B = 3: 15.3x
   and 14.0x), short of 20x, and 288x faster at 3,609 (Hill 268x; B = 3: 252x and 237x), above 200x. The
   20x target was set above what the operation count allows, which is an explanation of the miss and not a new
   bar: about 2,000 operations against 42,000 is 21x, and the hand-fused loop itself measures 21x. Against the
   hand-fused loop the pass is 1.28x to 1.39x across the eight configurations, short of 1.2x. On an Apple M-series laptop the same comparison measured 1.03x
   to 1.08x (Linear, B = 1, 3 x 1 s, a preliminary A/B), so the gap is specific to the x86-64 compile. Keeping
   the u_i accumulators in `tmp` cost 1.3x on the laptop (their stores may alias the term values); the pass
   now owns that buffer.

   Decided 2026-12-06: the misses are accepted as recorded; P2 owns further speed (ART-q1c2.3). The targets above
   stay as stated before implementation, and the factored pass stays in the circuit.

   The bottom-up `SumPass`, measured alongside, runs at 0.84x to 0.98x of a hand-fused membership loop at
   both sizes and batches, so it needs no P1 work. The cARTWORD step with the factored pass costs 4.0x the
   hand-fused step at B = 1 and 3.8x at B = 3 (3.9x and 3.8x with the dense pass).

### Existing Infrastructure Audit

| Proposed Component | Existing Module | Decision |
| --- | --- | --- |
| Shunting rate kernel | `ShuntingCompetition` (dyad copy of ART) | Legacy; not refactored; deleted when its callers move. |
| Habituative gate kernel | `HabituativeTransmitter` (dyad copy of ART) | Legacy: it clamps and allocates. Deleted when its callers move. |
| (none) | `CompetitiveQueuing`, `GatedItemWorkingMemory` | Not used by cARTWORD. Legacy, untouched. |
| (none) | ART `art-cortical`, `art-laminar`, `art-grossberg-dynamics` | Frozen as history. Patterns and failures shape the boundaries; no code is ported. |
| Layer 4 and masking kernels | `ListParseWorkingMemory`, `ListParseMaskingField` | Same shapes as eqs 15 and 17. Left in place; the follow-on RDR folds them in. |
| Fidelity checking | `OdeFidelityChecker`, `Subjects` | Reused unchanged; one `Reference` per cARTWORD equation. |
| Benchmarks | none (no JMH in the pom) | JMH added in Phase 1, test scope. |

### Decision Rationale

cARTWORD is the one paper read that closes the laminar loop and prints every constant, and its printed
equations reproduce the structure of its figures under three readings (OR-1, OR-6, OR-7) selected on those
figures. Reading A, the production default, then matches every digitized quantity as a fit. A proof point on
one port from the printed equations gives the boundaries a model that works on the figures' structure; ART
RDR-014 designed the boundaries first and had nothing to check them against. The port does not reproduce the
paper's random-noise restoration (Gap 1).

## Alternatives Considered

### Alternative 1: Per-paper hand-coded classes (the status quo)

**Description**: write `CartwordCircuit` as one class, as `ListParseMaskingField` and `MaskingField` were.

**Pros**: the fastest path to the figures. **Cons**: four papers, four classes, nothing shared.

**Reason for rejection**: the role kernels are the point. This alternative survives as fallback (a) and as
the hand-fused oracle, kept as a test.

### Alternative 2: A generic graph engine or configuration language up front

**Description**: populations and pathways as a graph, with equations assembled from term lists at run time.

**Cons**: an indirection per term per cell, and a term language that must cover area reductions,
self-reading gates, paper-specific self-inclusion and the masking kernel before any paper has shown which
of these generalize. ART's engine of this kind drifted into engineering defaults (Gap 4).

**Reason for rejection**: the direction not to overindex, and that evidence.

### Alternative 3: Port art-cortical

**Reason for rejection**: survey failures 1-3 and 5-12. ART stays frozen; its good patterns are kept as
patterns, not code.

### Briefly Rejected

- **Code generation from an equation spec**: out of proportion at 69 state values, and it hides the
  term-by-term correspondence a reviewer checks.

## Trade-offs

### Consequences

- Positive: the first dyad circuit with a closed laminar loop, judged against four published figures.
- Positive: role kernels shown on two populations of each role within one paper.
- Negative: reuse across papers is untested until the follow-on; the layer 4 and masking code exist twice
  until then.
- Negative: the readings, reading A's three included, are selected on the figures they are judged by; only the
  noise-item curves are held out, and they test the amplitude alone (hold-out accounting, Reading A as built).
- Negative: restoration under the paper's random noise is not reproduced. At reading A Fig 6 restores the word on
  11 of 20 seeds and Fig 7 on 8 of 20, and the noise draw decides which word wins. The Figs 6 and 7 gates close
  under the deterministic one-fifth equivalent only (OR-5).
- Negative: the role-kernel step costs about 4x the hand-fused step at cARTWORD's size (Phase 2 step 3;
  4.0x at B = 1 and 3.8x at B = 3 after P1).
  At the follow-on's sizes the factor is unmeasured, and it multiplies sweep and learning time until P1-P3
  recover it.

### Risks and Mitigations

- **Risk**: the readings decide the outcome. **Mitigation**: each is a named parameter; each excluded
  alternative is pinned by a test that records its measured failure; the time-unit objective is fixed before
  the fit.
- **Risk**: role kernels cost speed or need special cases. **Mitigation**: the generality trigger (the
  acceptance test). The speed trigger fired in Phase 2 and was replaced by the measured cost; speed is
  recovered, or not, by P1-P3 against the targets they state (Phasing).
- **Risk**: a rounding-level leak into a never-driven item. H(Y_i) opens full top-down at any positive
  value (Gap 2), so one subnormal float (below 2^-126, kept at reduced precision) is enough to drive a
  phantom item once a chunk containing it is active. Sources: an FMA or blend returning a tiny nonzero, flush-to-zero differing
  between paths, GPU fast-math, a writer touching an unpresented item. **Mitigation**: the never-driven
  invariant in the scalar, SIMD and GPU suites.
- **Risk**: stiff gates and discontinuous switches. **Mitigation**: the rate check, dt-halving, and
  event-based comparison.
- **Risk**: noise draws decide restoration. **Outcome**: they do (11 of 20 and 8 of 20 at reading A). The gates
  use the stated deterministic equivalent, so they pass; random noise is a recorded experiment, and its result
  is an open miss against the paper's claim.
- **Risk**: one transcription feeds both the probe and the Java references. **Mitigation**: the Phase 0
  independent transcription.

### Failure Modes

- **Visible**: a gate or characterization test fails with the measured value; the rate check throws;
  `OdeFidelityChecker` names the disagreeing equation component. Diagnosis: run the committed probe with the
  same reading flags and compare event by event.
- **Silent**: a never-driven item leaves exactly zero and the Fig 5 gap disappears (the invariant test); the
  milliseconds-to-units conversion is applied twice (protocol tests in milliseconds at the boundary).

## Implementation Plan

### Prerequisites

- [x] The ART survey is in T2, and the Module boundaries section is written from it.
- [x] Phase 0 complete before any production code (80e7b5e precedes the first production commit, f04ca99).

### Minimum Viable Validation

The Fig 3 run through the production circuit yields percepts 1, 2, 3 in order, chunk 6 the winner at 300 ms,
and G open before 50 ms. The Fig 5 run keeps Y_2 and X_2 exactly 0.0f.

### Phase 0: Reference, targets and time unit (no production code)

1. Commit the probe under `docs/cartword/probe/`: the script, a README with the exact command, its reading
   flags (time unit, rectify, self-inclusion, noise mode, dt), and its output per figure as TSV: traces at
   1 ms and every event time and peak named in the gates.
2. Independent transcription: a reader who has not seen the probe or this RDR's equation section writes the
   constants and equations from page images pp. 452-455 into `docs/cartword/transcription.md`. Diff it
   against the probe and this RDR. Any disagreement is resolved against the page image and recorded.
3. Digitize Figs 3-7 from the 250 dpi renders into `docs/cartword/data/*.tsv`, with a per-trace reading
   uncertainty σ (time σ_t, value σ_a). A disagreement with the eyeballed table beyond ±5 ms or ±0.01
   corrects the table.
4. Fit the time unit with the committed probe. Objective, fixed now: the mean absolute error of the six
   Fig 3 percept event times (onset and offset of items 1, 2, 3) against the digitized targets, over 8.0 to
   14.0 ms per unit in 0.5 ms steps, ties to the smaller value. Freeze the result.
5. Write `docs/cartword/probe/expected.tsv`: for every gate quantity, target, tolerance, probe value at the
   frozen time unit, and the predicted verdict. The overtake targets of G3.2, G5.3, G6.1 and G7.1 become the
   digitized crossings (Fig 3's rise-onset stand-in and Fig 7's mirrored target included). If the frozen
   unit is not 10 ms or σ changes the tolerances, the predictions in Phase 3 below are recomputed there
   before Phase 1 starts.

Exit: the four artifacts committed; every disagreement resolved.

### Phase 1: Kernels, test first

1. One `OdeFidelityChecker.Reference` per equation (4, 6-20), written from the page images with no
   production imports, and a `Subject` per module that drives the production step.
2. The hand-fused oracle: one test-side class that steps all of eqs 4-20 in one method over the same
   batched slab layout, written from the transcription. It is the third independent implementation (with
   the probe and the role kernels), the cross-check for Phase 3, and the JMH baseline.
3. Add JMH (`org.openjdk.jmh`, test scope) and one benchmark: role-kernel step against oracle step, same dt,
   at B = 1 (69 state values) and B = 3 (207).
4. Write `kernel`, `pathway`, `Layer6`, `Layer4`, `Layer23`, `CorticalModule`, `Projection`, `CartwordCircuit`
   and the two params records until the checks pass.
5. The role-kernel acceptance test (Technical Design) and the one-owner scan for the shunting rate.
6. The provenance test: a source scan over every main class in `com.hellblazer.lamina.cortical` that every
   field of the two cARTWORD params records carries an equation and page citation or one of the two
   exemptions below, and that no numeric
   literal other than 0 and 1 (shunting ceilings and floors, H's strict > 0, [w]+) and loop bounds sits in a
   main class. Engineering values the paper does not print (dt, the rate-check bound 1.5) are params fields
   marked as engineering, with the reason in place of a citation. Protocol and reading values are params
   fields citing their OR number and source: the time unit (OR-1, the Phase 0 fit), the input amplitude
   (OR-2, the research 7 per-pulse fit; the figure axes read 0.1), input onsets, durations and run length in
   milliseconds (Figs 3-7, pp. 447-451), and the reading flags (OR-6, OR-7, OR-8, OR-18).

   As built (ART-j50p): every layer takes a `Habituated[]` of the gates it updates, each with its own source
   and signal, so Layer4 carries Z^XL (sourced from its own X) the same way the E instance carries Z^FE;
   no layer needs a source-side special case. Values sit in four records and one code table:
   `LowerParams`, `UpperParams`, `GateParams` (ε, λ, μ), `CartwordProtocol` (the protocol and run
   readings: input segments, amplitude OR-2, time unit OR-1, step OR-4, and the OR-5 noise form, which is
   amplitude/5 to every item and has no literal of its own) and `ChunkCode` (chunk membership, W, M and the
   OR-7 masking kernel). The scan tags each line rather than each field: a line holding a literal other
   than 0 and 1 must carry `// eq N p. NNN`, `// OR-n`, `// Fig N p. NNN` (figure-read protocol values)
   or `// engineering: reason` (slab layout, buffer table indices, the 1.5 rate bound).
7. The batch test: one circuit at B = 3 with members fed the Fig 3, Fig 5 and Fig 6 inputs, compared with
   three B = 1 runs; every state value bit-identical at every step.

   As built (printed readings, dt 0.005; the 2026-12-06 amendment in Phase 2 step 2 relaxes the oracle bounds
   for reading A): the checker runs at dt = 0.1, not its default 0.05. The production step is one Euler map, exact
   at any dt, and gates sit just below 1, where one FP32 ulp of stored state over dt = 0.05 is 1.19e-6,
   above the checker's 1e-6 absolute floor. The role-kernel step tracks the oracle within 1e-6 over 600 ms
   of Figs 3 and 5. In Figs 6 and 7 a threshold is crossed at an event step where the two summation orders
   round differently (about 2e-4 on F_1 near 155 ms); the gap closes again, so those are held to 1e-3 at
   every ms and 1e-5 at 600 ms. Phase 2's event-based measures replace this. The batch test compares
   every state value at every step of 600 ms. Allocation is measured with the thread's allocated-bytes counter over 1e4
   steps after warm-up (0 bytes), not JFR; the measured steps now run the Fig 3, 5 and 6 inputs at B = 3 (see
   the Test Plan).
   JMH baseline (chas, lab-s, 1 fork, 5 x 1 s, ns per step): oracle 429 ± 223 (B = 1) and 1,001 ± 81
   (B = 3); role kernels 1,779 ± 492 and 4,388 ± 1,534, about 4.1x and 4.4x. Phase 2 step 3's 1.2x bar is
   not met yet; Phase 2 closes it or takes fallback (a). (Superseded by the Phase 2 step 3 note: neither;
   the bar was replaced by the measured cost.)

   Phase-review dispositions (code-review-expert and substantive-critic, 2026-12-05):
   - OR-6 and OR-7 are `UpperParams` fields (`rectifyChunkSignals`, `maskingIncludesSelf`) threaded into
     the chunk signals and `ChunkCode.maskingKernel`, so Phase 3 flips each without editing code.
   - `Projection` is data, not methods: the bottom-up and top-down `Driving` records and their gates, read
     by the receiving layer inside its own loop. A projection with its own pass would add a scratch write
     and read per pathway per cell. The two-area step sequence (bind, phase A both, phase B both, swap) is
     written once, in the generic `AreaPair`, which closes survey failure 9.
   - Population differences are (possibly empty) arrays; a source scan rejects null tests, `instanceof`
     and `switch` in the three layers.
   - Tests added for terms the first suite could not see: H(Y) in eq 13 (Fig 5 samples, where Y_2 = 0 under
     nonzero td; a mutation; the never-driven-zero test for Figs 3 and 5 at every step), G in eq 6 (samples
     with every C^L <= gamma_L and Y > gamma_Y; mutations dropping G and zeroing its threshold), one writer
     per state value, and the OR-5 noise input. The protocol clock now runs across calls (the first oracle
     test had replayed item 1 only) and milliseconds are exact (steps per ms must be an integer).
   - Classification, recorded: `Driving` is one term kind with optional features (gate, gate inside,
     per-cell coefficient, Heaviside scalar) evaluated per cell by `Terms.eval`, which is closer to
     option (c) than (b), and the likely source of most of the 4x (refuted in Phase 2: the typed kinds
     measured slower than this form, and a stubbed-term floor of 2.7x puts most of the gap elsewhere). The scalar kernels are per element, so
     SIMD would rewrite `Terms` and the layer loops, not only kernel bodies; what carries over is the slab
     layout and the module and pathway records. Phase 2 either splits `Driving` into typed kinds with
     flattened arrays (and hoists per-source signals out of `WeightedSum`, now evaluated per (i, j)) or
     takes fallback (a), with the JMH evidence, and drives the benchmark with a figure protocol rather
     than constant input.
   - The rate check guards the Euler increment |rate dt| <= 1.5 (the `ListParseMaskingField` precedent),
     not A + P + Q; it is on in every surefire run. Its throw path was untested at Phase 1; `RateCheckTest` and
     `CartwordStepTest.anUnstableStepTripsTheRateGuard` now cover it (2026-12-06).

Expectation: every component passes the checker at relative error 1e-3; a deliberately wrong term (Σ
including k = i in eq 15; unrectified f2 in eq 17) is caught. A correct-by-inspection kernel that fails
means the Reference or the reading is wrong; fix whichever disagrees with the page image.

### Phase 2: Areas in isolation; FP32 against the probe

1. The lower area alone with G = 0 on Fig 3's input; the upper area alone driven by the recorded C^I trace.
2. FP32 production against the probe: event times within ±0.5 ms (10 steps at dt 0.005, 20 at 0.0025), peaks within 1e-3,
   pointwise within 1e-3 away from events; the oracle against production within one step and 1e-5. Amended
   2026-12-06 (decided) for reading A at dt 0.0025: oracle events within 0.05 ms, which is two steps at the new
   dt (one step became two steps; the older one-step and 1e-5 text below, in Phase 1 and 2 as built and in G67,
   is the pre-amendment bound); values outside event windows within 1e-4 (the FP32 summation-order bound,
   measured against an FP64 copy; it covers the oracle comparison and G67, the relabeled Fig 7 against Fig 6);
   peaks stay within 1e-5.
3. JMH at B = 1 and B = 3: role kernels within 1.2x of the oracle at both, or take fallback (a) and record
   why.

As built (ART-tvzs.11):

- Step 1. Isolation is a cut run rather than a recorded trace: the Y -> F gain (eq 4's 3 G f1 Z^YF) is set to
  0 in both the probe (`run(..., topdown=0)`, traces `out/fig{3,5,6,7}_cut_trace.tsv`) and production. With
  the loop cut, the lower area runs alone and G has no effect on it, and the upper area is driven by exactly
  the lower area's C^I, the trace the plan would have recorded. `CartwordProbeTest` runs Figs 3, 5, 6 and 7
  both cut and closed loop.
  The probe's `topdown` parameter and `export.py`'s `write_trace` were added after the Phase 0 freeze, in
  f04ca99; they are additive, and the closed-loop traces are unchanged since 80e7b5e.
- Step 2. At the printed readings and dt 0.005 (reading A's bounds are in the 2026-12-06 amendment above).
  Against the probe no exclusion was needed: every state value is held to 1e-3 at every ms, events
  included, with event times within 0.5 ms and peaks within 1e-3. All eight runs pass; the worst value
  difference is 1.2e-4 (F2 at 211 ms, Fig 6 closed loop) and event times agree within 0.002 ms (both
  measured in the Phase 2 review). Events are percept on and off (C^I crossing 0.5), F crossing 0.6, G
  opening, and the list-chunk overtake after 21 ms, extracted by the same code from both traces on the
  probe's 1 ms grid. The oracle against production is held to one step (pre-amendment, printed readings, dt 0.005; Phase 2 step 2
  gives the amended bound): events within 0.05 ms, and, more
  than 5 ms from an event, every value within 1e-5 plus the reference's local slope times 0.05 ms. Raw, the
  two FP32 implementations agree to 2.4e-7 in Figs 3 and 5; in Figs 6 and 7 they differ by up to 2e-4 (F1
  at 155 ms) and 1e-4 beyond 5 ms of an event, from a threshold crossing near an event step that the two
  summation orders round differently and the steep f1 gain then carries. The probe comparison does not
  exercise G closed while Y > γ_Y (the figures never reach that state); that term is covered by the
  fidelity mutations. A NaN in production fails the comparison, and the batch test includes a silent
  member whose G never opens, so a scalar read at the wrong member is caught.
- Step 3. JMH on chas, driven by the Fig 3 protocol and restarted from the OR-3 state every 600 ms, 5 x 1 s
  measurement after 5 x 1 s warm-up. Per-cell interpretation of one general `Driving` record (the Phase 1
  code, with each reduction term evaluated once per source cell, off-surround self terms reusing drive
  values and a Hill n = 2 fast path): 1,508 ± 20 ns against the oracle's 421 ± 13 ns at B = 1 (3.58x),
  3,693 ± 87 against 1,060 ± 17 at B = 3 (3.48x). Option (b) as designed, typed term kinds (`Linear`, `Gated`,
  `Rectified`, `Hill`, `GatedHill`, `HillOfGated`) flattened into primitive arrays with one branch-free inner
  loop per kind: 1,674 ± 10 against 431 ± 6 (3.89x), 4,039 ± 26 against 1,058 ± 14 (3.82x). A stack profile
  of the interpreter (f04ca99, B = 1) put about 30% of the runnable samples in term evaluation, 9% in gate
  updates and 6% in the phase-A reductions, with half the samples unattributed; with every term evaluation
  stubbed to return 0 the step still took 2.7x the oracle (local, C2), so most of the gap lies outside term
  evaluation, which no term representation removes. That the rest is generic reductions, gate passes and
  unfused layer loops is inference, not measured. The typed form is about 10% slower than the interpreter it replaced, at both
  batch sizes. The step also drops zero weights in the reductions at construction and sums terms kind by
  kind; the oracle is dense. The speed trigger fired. Decided 2026-12-05: role kernels are kept, in the
  typed form (b), the accepted design. That its flattened per-kind arrays ease SIMD or map onto GPU kernels
  per kind is untested. The 1.2x bar is replaced by these measurements. A 600 ms run costs
  about 20 ms at cARTWORD's 69 values; that says nothing about the follow-on's sizes (Consequences).

  Measurement provenance. chas through `lab-remote -c lab-s`, OpenJDK 25.0.5.1 (HotSpot C2), JMH 1.37,
  one fork, 5 x 1 s warm-up and 5 x 1 s measurement; the ± is JMH's 99.9% interval within that fork and
  does not include fork-to-fork variance. The rate check is off (it is on only in surefire). Command:
  `java -cp target/test-classes:target/classes:<deps> org.openjdk.jmh.Main CartwordStepBenchmark`. Logs:
  `docs/cartword/bench/phase2-interpreted.txt` (the interpreter, commit f04ca99),
  `phase2-typed.txt` (the typed form, the Phase 2 commit) and `phase2-profile.txt` (JMH stack
  profiler, B = 1). The 2.7x stub floor is indicative only: a laptop (arm64) run with `-XX:-UseJVMCICompiler`
  so HotSpot C2 compiles it, a harness not in the repository, and a stub that drives the state to zero,
  which biases the floor down. The profile attributes about 46% of the runnable samples; the rest is
  attributed to unfused layer loops by inference, not by a fusion experiment.

### Phase 3: Closed loop, Figs 3 and 4

Target values written in this phase and Phase 4 were read by eye before Phase 0; where they differ,
`docs/cartword/probe/expected.tsv` (digitized targets and reading sigma) governs.

Tolerances are ±10 ms and ±0.02 absolute (k = 2 times an eyeballed σ_t = 5 ms, σ_a = 0.01). They were set
after the probe was run; they are not a pre-registration in the strict sense. Phase 0's pixel digitizing
measured a reading σ about ten times smaller (about 0.4 ms; 0.001-0.017). Decided 2026-12-05 that the
gates keep ±10 ms and ±0.02 as a replication tolerance, since the paper does not state its method, step
or initial state, and that the 2σ-of-reading verdicts in `docs/cartword/probe/expected.tsv` are recorded
alongside as findings.

Structural gates: **G3.1** items 1, 2, 3 cross γ_I in that order, once each; items 4 and 5 never.
**G3.2** chunk 6 overtakes singleton 1 (first becomes the largest chunk) at 90 ± 10 ms, stays the largest
to 600 ms, and is positive at 300 and 600 ms. **G4** G opens before 50 ms and stays open to 600 ms. Decided 2026-12-06: "before 50 ms" is read on the
interpolated crossing, because at reading A the 1 ms sample lands exactly on 50 ms (Reading A as built); G4.q
still gates the opening against the digitized 49.6 ms.
Quantitative gates: **G3.2p** singleton 1 peak value and time; **G3.2q** chunk 6 at 600 ms; **G3.2r**
chunk 6 at 105 ms;
**G3.3** percept onsets and offsets; **G3.4** percept peaks; **G3.5** X and Y at 300 ms; **G3.6** F crossing
times.

Predicted outcomes at 10 ms per unit (B = boundary, decided by the committed probe's unrounded value). These are
the printed readings; superseded by Reading A as built.

| Gate | Item | Target | Probe | Error | Predicted |
| --- | --- | --- | --- | --- | --- |
| G3.3 onset / offset | 1 | 138 / 240 | 114 / 238 | −24 / −2 | fail / pass |
| G3.3 onset / offset | 2 | 188 / 300 | 181 / 308 | −7 / +8 | pass / pass |
| G3.3 onset / offset | 3 | 300 / 380 | 296 / 387 | −4 / +7 | pass / pass |
| G3.4 peak | 1, 2, 3 | .078, .088, .050 | .108, .106, .057 | +.030, +.018, +.007 | fail, pass, pass |
| G3.5 X | 1, 2, 3 | .17, .16, .14 | .171, .152, .132 | +.001, −.008, −.008 | pass ×3 |
| G3.5 Y | 1, 2, 3 | .72, .68, .62 | .76, .70, .59 | +.04, +.02, −.03 | fail, B, fail |
| G3.6 F crossing | 1, 2, 3 | 102, 145, 238 | 105, 161, 247 | +3, +16, +9 | pass, fail, pass |
| G3.2 overtake | chunk 6 | 90 | 87 | −3 | pass |
| G3.2p peak | singleton 1 | .75 at 75 | .659 at 66 | −.091 / −9 | fail / B |
| G3.2q chunk 6 | 600 ms | .58 | .55 | −.03 | fail |
| G3.2r chunk 6 | 105 ms | .72 | .549 | −.171 | fail |
| G4 G opens | — | 45-50 | 43 | — | pass |

Quantities the probe has not reported (Fig 5 X at 600 ms; Fig 6 Y_4, Y_5)
get their prediction in `expected.tsv` in Phase 0.

Every quantity gets two tests. The target gate passes, or is `@Disabled` with its measured value as the
reason. A characterization test, always enabled, pins the measured FP32 value to the committed probe within
the Phase 2 bounds, so a regression in a failing quantity is caught. Reading tests pin the excluded
readings with their measured failures, each flipped alone from the selected setting: self-included masking
and even signals (each: item 2 perceived only over 188-206 ms, item 3 never), 1 ms per unit (all percepts
over by 128 ms).

Phase 3 as built (ART-tvzs.12, 2026-12-05). Printed readings; superseded by Reading A as built. `CartwordFig3Test`
on the Fig 3 run (Fig 4 is the same run), production FP32 at the selected readings.
- Structural gates pass. G3.1: items 1, 2, 3 each cross γ_I once, in order; items 4 and 5 never. G3.2: chunk 6
  overtakes singleton 1 at 86.0 ms (digitized target 94.0, ±10), no other chunk leads after it, and it is
  positive at 300 and 600 ms. G4: G opens at 43 ms and stays open to 600 ms.
- Quantitative gates: the 25 Fig 3 and Fig 4 rows of `expected.tsv`, one test each, judged against the file's
  `verdict_eye` prediction. 15 pass and are asserted. The 10 predicted misses are aborted (reported skipped)
  with their measured values: s1 peak 0.659, chunk 6 at 600 and 105 ms 0.548 and 0.549, item 1 onset 113.1 ms,
  item 1 percept peak 0.108, Y_1 and Y_2 at 300 ms 0.762 and 0.697, F_2 crossing 160.6 ms, F_1 and E_1 at 50 ms
  0.330 and 0.058. Each aborted test first asserts the miss, so a miss that comes within tolerance fails
  the build. Against the predicted-outcome table above, two rows differ because `expected.tsv` (digitized)
  governs: Y_2 at 300 ms, marked B, is a miss (+0.021 against 0.02), and Y_3 at 300 ms, marked fail by eye,
  passes against the digitized 0.591. Of the 15 passes, 4 also pass at two sigma of reading (F_1 crossing,
  X_2 at 300, item 3 onset, Y_3 at 300); the rest pass only at the replication tolerance, which was set after
  the probe was run.
- G3.2p's time half has no digitized target. Gated against 75 ms read by eye, ±10: singleton 1 peaks at 66 ms,
  error −9, a pass at the boundary the table marks B.
- Characterization: all 41 Fig 3 quantities in `probe_events.tsv` match the probe within the Phase 2 bounds
  (0.5 ms, 1e-3). The Java quantity code is independent of the probe's Python export, so this also checks the
  gate arithmetic.
- Readings, each flipped alone and pinned to 1 ms: self-included masking (OR-7) and even chunk signals (OR-6)
  both give item 1 over 117.7-383.7 ms, item 2 over 187.7-206.3 ms with peak under 0.01, item 3 never, and
  no F over 0.6 (G opens at 44 ms with even signals); at 1 ms per unit (OR-1) items 1, 2, 3 are perceived and
  the last percept ends at 128.2 ms.
- Stability. The dt-halving test on every gate quantity passes: all 25 move by at most 0.065 ms or 2e-4,
  against a tenth of their tolerance. The three-measure comparison of dt against dt/2: events move by at most
  0.065 ms (bound 1 ms); strict measure 3 misses its 0.002 bound, at 0.0053 on F_3's rise at 242 ms (0.08 to
  0.24 in 2 ms, 4.4 ms from its crossing, so outside the 2 ms window), which a 0.05 ms shift accounts for; with
  a 5 ms window over both runs the worst is 0.0020 (F_2 at 155 ms). This is a departure from the stated
  measure: the test adds the local slope times one step (0.05 ms) to the 0.002 bound, keeping the 2 ms window,
  and passes (largest residual 0.0008). Decided 2026-12-05 to accept it; the strict numbers stay recorded here.
  The rate check is asserted on (`rateCheckIsOn`). The same dt-halving tests on Figs 5-7 are in Phase 4 as built.
- The never-driven invariant (`CartwordFidelityTest.neverDrivenItemsStayExactlyZero`, Figs 3 and 5), the
  allocation test (`CartwordStepTest.stepDoesNotAllocate`) and the batch test
  (`CartwordStepTest.batchMembersAreBitIdenticalToSingleRunsAtEveryStep`) are Phase 1-2's and run in the same
  suite.

### Phase 4: Figs 5, 6 and 7, time unit frozen

Deterministic one-fifth noise. Structural gates: **G5.1** item 2 never perceived, and Y_2, X_2 == 0.0f every
step. **G5.2** a gap between the item 1 offset and the item 3 onset. **G5.3** chunk 6 overtakes singleton 1
at 140 ± 10 ms and stays the largest to 600 ms. **G6.1** percepts 1, 2, 3 in order, the item 2 percept after
100 ms, chunk 6 overtakes singleton 1 at 140 ± 10 ms and stays the largest to 600 ms (the "stays" part is
the probe's behaviour, checked against the digitized trace in Phase 0, not yet read). **G7.1** the same with
4, 5 and chunk 7; its 140 ms target comes from Fig 6 through the mirror (inferred, not read from Fig 7).
**G67** Fig 7 equals relabeled Fig 6 by the three measures: event times within one step, peaks and
pointwise within 1e-5 (summation order changes under relabeling; amended 2026-12-06 for reading A: pointwise
values within 1e-4, the FP32 summation-order bound, peaks stay at 1e-5), the pointwise measure with the local slope
times the largest event shift as time allowance (amended 2026-12-05, Phase 4 as built). Fig 7 is a consistency check of the port,
not an independent test of the paper. Quantitative gates use the Phase 3 tolerances.

Predicted outcomes at the printed readings; superseded by Reading A as built.

| Run | Item | Target (onset-offset, peak) | Probe | Predicted (onset / offset / peak) |
| --- | --- | --- | --- | --- |
| Fig 5 | 1 | 155-288, .10 | 114-279, .113 | fail (−41) / pass (−9) / pass (+.013) |
| Fig 5 | 3 | 313-402, .052 | 394-458, .027 | fail (+81) / fail (+56) / fail (−.025) |
| Fig 6 | 1 | 162-280, .10 | 110-277, .111 | fail (−52) / pass (−3) / pass (+.011) |
| Fig 6 | 2 | 255-355, .075 | 270-367, .069 | fail (+15) / fail (+12) / pass (−.006) |
| Fig 6 | 3 | 340-505, .09 | 387-449, .030 | fail (+47) / fail (−56) / fail (−.060) |
| Fig 6 | X at 300 | .14, .13, .10, .075, .075 | .133, .128, .094, .076, .076 | pass ×5 |
| Fig 5 | chunk 6 overtake | 140 | 144 | pass (+4) |
| Fig 6 | chunk 6 overtake | 140 | 141 | pass (+1) |
| Fig 7 | chunk 7 overtake | 140 | 141 | pass (+1) |

The quantitative misses are OR-17 findings, kept as disabled gates plus characterization tests.

Robustness experiment, not a gate: random per-step noise over 20 seeds, reporting the fraction that
restores the right word. Expected at the printed readings: well below 1 for Fig 7 (2 of 6 in the probe).

Phase 4 as built (ART-tvzs.13, 2026-12-05). Printed readings; superseded by Reading A as built.
`CartwordFigs567Test`, production FP32 at the selected readings and the frozen 10 ms unit, deterministic
one-fifth noise.
- Structural gates pass. G5.1: item 2 is never perceived, and Y_2 and X_2 are 0.0f at every step, not only
  every sample. G5.2: item 1's percept ends at 279.4 ms and item 3's starts at 393.6 ms, a 114 ms gap against the paper's
  about 25 ms (the late item 3 onset, a predicted miss). G5.3: chunk 6 overtakes
  singleton 1 at 143.0 ms (digitized 136.5, ±10) and no other chunk leads after it. G6.1 and G7.1: the word's
  items are perceived once each in order, the restored item after 100 ms (269.5 ms), the two noise-only items
  never; the list chunk overtakes at 140.4 ms (digitized 131.6 and 133.5) and stays the largest to 600 ms.
- G67: relabeled Fig 7 (items 2 and 4, 3 and 5, singletons with their items, chunks 6 and 7) equals Fig 6 in
  event times within one step (largest move 0.0003 ms) and peaks within 1e-5. Pointwise it misses the stated
  1e-5: the worst difference is 2.3e-5 on F1's rise at 154 ms, a 0.0003 ms shift from FP32 summation order.
  Three wrong relabelings fail by 0.38-0.96, so the measure discriminates. Decided 2026-12-05: the pointwise
  measure takes the same allowance as dt/2, the local slope times the largest event shift between the runs
  (0.0003 ms), and passes.
- Quantitative gates: the 35 Fig 5-7 rows of `expected.tsv`, judged against `verdict_eye`, all as predicted and
  as in the table above. 19 pass. The 16 predicted misses are aborted with their measured values after
  asserting the miss: item 1's onset in every run (113.1 ms in Fig 5, 109.1 in Figs 6 and 7, against 154-160);
  the final percept of every run (Fig 5 item 3 at 393.6-458.1 ms, peak 0.027; Figs 6 and 7 at 386.7-449.8,
  peak 0.030, against 340-504 and 0.091); the restored item's onset and offset (269.5 and 367.3 ms against
  254 and 355). Of the 19 passes, 5 also pass at two sigma of reading (item 1 offset in Figs 6 and 7, Fig 6 X_1
  at 300, Fig 5 X_1 and X_3 at 600).
- Fig 6 X and Y at 300 ms for the noise-only items 4 and 5 were not digitized in Phase 0. Gated against the
  values read by eye (0.075 and 0.35, ±0.02): X_4 = X_5 = 0.076 and Y_4 = Y_5 = 0.333, both pass. Phase 0
  promised digitized predictions for these and did not make them, so this gate was written after the result.
- Ungated digitized quantities. `digitized_events.tsv` and the chunk traces hold 54 Fig 5-7 quantities that
  `expected.tsv` does not gate (singleton 1's peak, the list chunk at 300 and 600 ms and its peak, X and Y at
  300 and 600 ms, F crossings, F_1 and E_1 at 50 ms). They are recorded with production values and the
  replication verdict in `docs/cartword/probe/out/fig567_ungated.tsv` (`make_ungated.py`; the file is now
`out/ungated.tsv`); 38 miss. The list
  chunk peaks at 0.72-0.75 at 152-156 ms in the paper; production is about 0.46 at 150 ms and peaks at 0.55 at
  388 ms (Fig 5) or is still rising at 600 ms (0.60, Figs 6 and 7), the Fig 3 shape miss (G3.2r) in every run.
  Singleton 1 peaks at 0.66 against 0.78; F crosses 0.6 late by 10-71 ms; Y at 600 ms is about 0.1 high in
  Figs 6 and 7. `ungatedDigitizedRecord` pins each row's production value and verdict. OR-17 is extended.
- Characterization: all 110 Fig 5-7 quantities in `probe_events.tsv` match the probe within the Phase 2 bounds.
- Stability. The dt-halving test on every Fig 5-7 gate quantity passes. In the three-measure comparison of dt
  against dt/2, events move by up to 0.100 ms (Fig 5) and 0.153 ms (Figs 6, 7) against Fig 3's 0.065, so the
  one-step slope allowance accepted in Phase 3 leaves 0.0021 (F3 at 332 ms, Fig 5) and 0.0053 (F1 at 154 ms,
  Figs 6, 7) against the 0.002 bound (strict, with no allowance: 0.0056 on Fig 5, 0.0101 on Figs 6 and 7). Decided 2026-12-05 that the allowance is the local slope times the run's
  largest event shift, which measure 1 bounds at 1 ms; the worst residual is then 0.00026 (CL1 at 146 ms), and
  the test asserts the shift stays under 0.2 ms. The smallest allowance that passes is 0.052 ms (Fig 5) and
  0.095 ms (Figs 6, 7), so the rule is looser than needed by a factor under 2. Across the 35 gate quantities,
  dt/2 moves times by at most 0.153 ms and values by at most 4e-5.
- Robustness experiment, seeds 1-20, one feature drawn per step at full amplitude during the noise segment. The
  word is restored when its list chunk is the largest at 600 ms and its middle item is perceived and the other
  noise item is not. Fig 6: 12 of 20; Fig 7: 8 of 20. Every seed perceives one whole word, 1-2-3 or 1-4-5, and
  the same seed picks the same word in both figures: the draw during the noise segment decides, not the final
  item. In Fig 7 that means item 3 is perceived in 12 of 20 seeds although only noise ever drives it. The probe
  saw the same direction on fewer seeds (Fig 7 2 of 6, Fig 6 3 of 4). The test pins the whole-word, same-seed
  and item-3 claims as well as the counts. The paper's own noise protocol is random, so this is an open miss
  against its restoration claim, outside the deterministic-equivalent gates (Gap 1; Reading A as built has the
  counts at reading A).


### Reading A as built (2026-12-06)

Amended 2026-12-12 (lamina-50b). Reading A is no longer the production default. The default is the print with OR-8's prose self term (OR-2 at the printed
0.1, OR-18 not applied); reading A is `UpperParams.readingA()` with `CartwordProtocol.READING_A_AMPLITUDE`, bit-identical to what it was, and the
digitized-figure gates of this RDR run at it. What was decided is below as it was written; "production default" in it means reading A at that date. The reason for the
move is in `docs/cartword/capability/README.md`, "The default reading".

Reading A (OR-2 input 0.05, OR-8 prose self term f2([C]+) Z^L, OR-18 Z^L depleted by [C^L − γ_L]+) is the
production default; `UpperParams.printed()` with `CartwordProtocol.PRINTED_AMPLITUDE` selects the printed
readings, and tests hold the printed form to the printed probe (`out/printed/`). The self term is the new
`HillTimesGate` term; the Z^L drive uses the γ_L threshold-linear signal. A is a fitted and inferred reading
(Where the quantitative misses come from), and everything below is a result under it.

Decided 2026-12-06:

- Reading A is the production default.
- dt is 0.0025 (OR-4). At 0.005 the late events of Figs 6 and 7 moved 1.26-1.30 ms between dt and dt/2,
  against the pre-declared bar of a tenth of the ±10 ms tolerance, and dt/4 showed first-order Euler
  convergence (about 2 ms of integration error at 0.005). At 0.0025 the dt/2 bar holds for every figure; Figs
  5-7 keep the measured event-shift slope rule, Fig 3 uses one step. The Figs 5-7 test now asserts the dt/2
  event shift below 1 ms, a tenth of the tolerance; Phase 4 asserted 0.2 ms, a tripwire set just above its
  measured 0.153 ms.
- The FP32 summation-order bound is 1e-4 for values outside event windows; peaks stay within 1e-5. It covers
  the oracle comparison and G67 (the relabeled Fig 7 against Fig 6). The oracle and production differ by up to
  4.35e-5 outside event windows, and each sits 3e-5 to 8.5e-5 from an FP64 copy of the equations, so the
  difference is FP32 summation order.
- The oracle event bound is 0.05 ms, which is two steps at the new dt: one step became two steps. It was
  one step (0.05 ms at dt 0.005) before; the measured worst is 0.027 ms, on the slow last-percept offset. The
  older one-step and 1e-5 text in Phases 1 and 2 as built and in G67 is the pre-amendment bound.
- `expected.tsv` was regenerated at A as part of adopting it, so its predicted-verdict column is A's. The
  printed-reading predictions survive in `rootcause/readings.tsv` (34 of 60 rows pass) and `probe/out/printed/`.
  Done item 4 is read in that light (Validation).

The G4 change, decided 2026-12-06 and approved. G4 was "G opens before 50 ms" on the sampled first-open time
(the first 1 ms sample with a chunk above γ_L). At A that sample lands exactly on 50 ms, so the structural gate
now reads the interpolated crossing: 49.39 ms. G4.q, the quantitative gate, still holds the opening to the
digitized 49.6 ms at ±10 ms. The interpolated time is below the sampled one by construction, so the structural
gate passes for a sampled open up to 50 ms, up to 1 ms looser than the original bar; that looseness is accepted.
The test is `CartwordFig3Test.g4GateOpensEarlyAndStaysOpen`.

Results at A:

- Gates: all 60 `expected.tsv` rows pass at ±10 ms and ±0.02 (58 at two sigma of reading; the two that fail there are G6.q and G7.q, the final item's offset in Figs 6 and 7,
  +2.7 and +2.0 ms against two-sigma tolerances of 1.5 and 1.7 ms); the overtake gates
  are off by +0.3, +0.4, +1.3 and −0.6 ms (G3.2, G5.3, G6.1, G7.1). The ungated record is now gated: 103 rows,
  all pass. The 60 rows include Fig 4's G step (G4.q), so 60 + 103 = 163 digitized quantities are asserted and
  pass. The 163 is a fit statistic: about 122 of them were scored while A was selected. The time-unit fit at A
  still picks 10.0 ms per unit (MAE 0.60 ms against 7.72 under the printed readings).
- Held-out check. The noise-only items in Figs 6 and 7 (magenta and red, items 4-5 and 2-3 coincident) were not
  digitized in Phase 0 and played no part in selecting A. Digitized now, A tracks them from 150 to 600 ms within
  0.0115 (Fig 6 Y) and 0.0048 (Fig 7 Y), X within 0.0012. Y_4 = Y_5 at 300 ms is 0.286 digitized; the eye-read
  0.35 in the predicted-outcome table was a misreading. This check (`rootcause/holdout_noise.py`) tests OR-2 only: readings that differ in the Z^L
  law pass it as well as A does. On the 18 Fig 6 noise-item rows, within ±0.02, the printed reading passes 12
  (largest error 0.076); amplitude 0.05 alone passes 18 (0.0191); the f2 pair 18 (0.0121); Z^L rate × 0.2 18 (0.0073); A 18
  (0.0115). Fig 7 mirrors Fig 6, so it adds no independent row. The check separates amplitude 0.05 from 0.1 and
  nothing else.
- FP32 production against the probe: values within 5.0e-4 and events within 0.014 ms on every figure.
- Random noise, seeds 1-20, Java FP32: Fig 6 restores 11, Fig 7 8; item 3 is perceived in Fig 7 on 12 seeds;
  19 seeds pick the same chunk in both figures (seed 13 differs: Fig 6 ends with singleton 4 largest, item 4 not
  perceived), so the test's same-chunk assertion became a count of 19, and the Fig 6 count moved from 12 at the
  printed readings to 11; every seed perceives one whole word. The numpy draws of `noise_seeds.py` give 8 and 11
  for A; the two generators differ, so the counts agree in kind only. A restores no better than the printed
  reading. The paper's protocol is random noise, so this is an open miss against its restoration claim: the
  word is restored on roughly 40-55% of seeds, the same seed picks the same word in both figures (19 of 20), and
  the draw, not the final item, decides. The Figs 6 and 7 gates pass under the deterministic one-fifth
  equivalent only.
- Reading tests: OR-1, OR-6 and OR-7 flips keep their printed-reading records and add flips from A (OR-6 or OR-7
  flipped from A perceives nothing; OR-1 at A ends every percept by 129 ms).
- JMH re-run with the seventh term kind, `HillTimesGate` (2026-12-06; chas, `lab-s`, the Phase 2 settings, a
  `reading` parameter added to `CartwordStepBenchmark`; log `docs/cartword/bench/readingA-step.txt`), in ns per
  step. Reading A: role kernels 1,703 ± 36 against the oracle's 418 ± 20 at B = 1 (4.08x), 4,623 ± 795 against
  1,098 ± 47 at B = 3 (4.21x). Printed readings, same build: 1,787 ± 394 against 471 ± 62 (3.79x), 4,808 ± 1,742
  against 1,082 ± 107 (4.44x). A costs no more than the printed readings; the ratios are near Phase 2's 3.89x and
  3.82x, but the B = 3 and printed intervals are wide (a shared host), so the size of any shift is not resolved.

## Test Plan

- **Fidelity, role kernels, oracle and probe, figures, readings**: as specified in Phases 1-4.
- **Never-driven invariant**: every item that receives no input in a run (items 4 and 5 in Fig 3, item 2
  in Fig 5) has F, E, C^I, Y and X == 0.0f (compared with `==`, so −0.0f passes) at every step. Y_i == 0.0f is
  H(Y_i) = 0 under the strict test; the test asserts the state values and does not read H separately. It is
  `CartwordFidelityTest.neverDrivenItemsStayExactlyZero`, run in the scalar suite now and in the SIMD (every
  width) and GPU (every lane) equivalence suites when they exist.
- **Stability**: dt against dt/2 by the three measures, within a tenth of each gate tolerance; no cell's
  |rate·dt| above 1.5 (`RateCheck`, with its throw path tested).
- **Allocation**: the thread's allocated-bytes counter over 1e4 steps (250 ms of the Fig 3, 5 and 6 protocols at
  B = 3, input copied from a prebuilt table) reports 0 bytes from the step path
  (`CartwordStepTest.stepDoesNotAllocate`). Warm-up runs fresh circuits through the same input first, and the
  test asserts that the gate is open and chunk 6 live at the end, so the measure is not taken at the all-zero
  state where the gates stay closed. Built as a counter in place of JFR.
- **Batch**: B = 3 with distinct members against three B = 1 runs, bit-identical (Phase 1 step 7).
- **Readings**: each excluded reading flipped alone reproduces its recorded failure (Phase 3).

## Validation

### Testing Strategy

Done means all of the following. Items 1-3 and 5-7 can fail against a fixed bar. Item 4 at reading A is a fit
check and cannot fail against a prediction. Items 3 and 4 hold under the deterministic one-fifth noise
equivalent (OR-5); restoration under random noise is an open miss (Scope Verification).

1. Every fidelity check passes.
2. FP32 production matches the committed probe and the oracle within the Phase 2 bounds.
3. Every structural gate passes: G3.1, G3.2, G4, G5.1, G5.2, G5.3, G6.1, G7.1, G67 (Figs 6 and 7 under the
   deterministic noise equivalent).
4. Every quantitative gate passes at the default reading A: the 60 `expected.tsv` rows, and 103 further
   digitized quantities. `expected.tsv` was regenerated at A when A was adopted (2026-12-06), so this item no
   longer compares production with a prediction written beforehand: it is a fit check, and the predicted-verdict
   column is A's. The original item, every gate predicted to pass passes and every one predicted to fail has its
   characterization test, was met at the printed readings in Phases 3 and 4 (34 of 60 rows pass there; the
   printed-reading predictions survive in `rootcause/readings.tsv` and `probe/out/printed/`).
5. The role-kernel acceptance test (generality) passes, or the fallback is taken and recorded. The speed
   outcome is recorded in Phase 2 step 3 and is not a Done condition (decided 2026-12-05).
6. The never-driven invariant, stability, allocation, batch and reading tests pass.
7. The provenance test and the one-owner scan for the shunting rate pass.

A failure of items 1, 2, 5, 6 or 7, or of a gate the probe passes, is a port defect to fix. If the committed
probe itself fails a structural gate after the Phase 0 transcription check corrects it, the claim is false:
the RDR closes as a negative result ("the printed equations under these readings do not reproduce
cARTWORD's structure"), not as Done.

### Performance Expectations

v1: the role-kernel step's cost against the hand-fused oracle is measured and recorded in JMH, both on the
batched layout, at B = 1 and B = 3 (Phase 2: 3.89x and 3.82x). The original bar, within 1.2x, was replaced on
2026-12-05 when the speed trigger fired (Phase 2 step 3 note); the SIMD and GPU work sets its own bar. P1-P3 each carry their own JMH number and
equivalence test (Performance design).

## Finalization Gate

### Contradiction Check

- The brief's stacking sketch and the survey's top-down sketch contradict eqs 4 and 13; the design follows
  the equations (pathway map).
- The survey's "resolve the ART and dyad copies first" contradicts the direction that ART is frozen; the
  direction wins.
- The survey's `GatedItemWorkingMemory` template for eq 15 contradicts eq 15's shape; not used.
- LIST PARSE's self-inclusion contradicts cARTWORD's; each is a per-paper parameter.
- The paper's prose (p. 455, twice) describes f2(C)·Z where eq 17 on p. 454 prints f2(C Z), as the page images
  confirm (2026-12-06); the data choose the prose form, which is the default (OR-8, research 8).
- The paper's noise-equivalence claim holds in the mean but not draw by draw (probe finding 6); gates use the
  stated equivalent.
- Within the paper, Fig 3's percept timing and its early feature trace imply different time units at
  amplitude 0.1 (OR-16); research 7 resolves it: at 10 ms per unit the digitized runs behave as if driven at
  0.05 (a fit conditional on the time unit).
- The round-2 brief proposed the dense masking matrix-vector product as the first GPU kernel; the exact
  factorization makes it O(chunks × items per chunk), so the first GPU kernel is the fused chunk pass
  instead.

### Assumption Verification

The probe's structural result is verified. The transcription is checked in Phase 0, the FP32 match in
Phase 2, the role kernels in Phase 1. The initial state cannot be checked against the text.

#### API Verification

| API Call | Library | Verification |
| --- | --- | --- |
| `OdeFidelityChecker.check(Subject, Reference, List<Sample>, float)` | dyad test | Source Search |
| `FloatVector.SPECIES_PREFERRED`, `loopBound`, `fma` | `jdk.incubator.vector` | ART skill `simd-patterns`; checked again in P2 |
| `ComputeService`, `ResourceHandle`, `MemoryPool` | gpu-support | ART skill `gpu-memory`; checked again in P3 |

### Scope Verification

Done closes Gap 1 structurally (the structural gates; quantitative misses were findings at the printed readings
and pass at reading A, a fitted and inferred reading), with the Figs 6 and 7 closure scoped to the
deterministic one-fifth noise equivalent. It does not close the paper's random-noise restoration, which stays
an open miss: at reading A Fig 6 restores the word on 11 of 20 seeds and Fig 7 on 8 of 20, and the noise draw
decides (Reading A as built). Gap 2 is closed by the
fidelity checks and figure gates, Gap 3 within one paper by the role-kernel acceptance test, and Gap 4 for
new dyad code only by the provenance test and the one-owner scan (Done item 7); ART stays frozen.
Cross-paper reuse, selectivity and learning belong to the follow-on RDR. The Minimum Viable Validation is in Phases 3 and 4.

### Cross-Cutting Concerns

- **Versioning, deployment model, IDE compatibility, secret/credential lifecycle**: N/A
- **Build tool compatibility**: Maven; JMH added in Phase 1; Vector API flag in P2; gpu-support in P3.
- **Licensing**: AGPL SPDX headers, as in existing dyad sources. **Incremental adoption**: existing classes untouched.
- **Memory management**: two slabs of 69 floats per run plus scratch, allocated once; native GPU buffers
  through `ResourceHandle` in P3.

### Proportionality

The research section is long because the figure targets, readings and predictions are the gates. The
module design is what cARTWORD uses: seven term kinds, three reduction kinds, three role kernels, one
module class, one projection, one circuit. The performance design is a design; v1 builds its scalar part
and the batched layout, because adding the batch axis later would change every kernel signature.

## References

- Grossberg, S. & Kazerounian, S. (2011). Laminar cortical dynamics of conscious speech perception: neural
  model of phonemic restoration using subsequent context in noise. JASA 130(1), 440-460. Eqs 4-20, pp.
  452-455; Figs 3-7, pp. 447-451.
- Grossberg, S. & Pearson, L. (2008). LIST PARSE, Psychological Review, Appendix A.3-A.5.
- Kazerounian, S. & Grossberg, S. (2014). Masking field, eqs 6-10, 12.
- T2 `ART_seminar`: `art-laminar-code-survey`, `cartword-2011-constants-page-check`,
  `laminar-art-loop-survey`, `listparse-masking-field-verification`, `masking-field-formulations-survey`,
  `masking-field-fig6-8-replication`.
- T1 scratch `e758c964` (probe results); the probe, committed in Phase 0 under `docs/cartword/probe/`.
- dyad `docs/masking-field/*.md` (including `listparse-selectivity.md`, section "Closed loop", fdf97f9);
  `src/main/java/com/hellblazer/lamina/dynamics/*`; `src/test/java/.../fidelity/OdeFidelityChecker.java`.
- ART `docs/rdr/RDR-014`, `RDR-020`, `RDR-035`, `RDR-084`; ART skills `simd-patterns`, `gpu-memory`,
  `ode-integration`.

## Revision History

- 2026-12-05: draft. The Module boundaries and architecture section is written from the ART code survey;
  ART is recorded as frozen history.
- 2026-12-05: Gate round 1 — PASSED (0 Critical, 9 Significant, 0 ship-blocker(s)); blob `33456621fba1`; critique `dyad_rdr/093-gate-critique-2026-12-05-r1`.
- 2026-12-05: round 2 revision for the nine round-1 findings: readings declared as selected on Figs 3 and 6;
  predictions recomputed with k·σ tolerances and characterization tests; a falsifiable Done; follow-on RDR
  for selectivity, learning and LIST PARSE; leaner seams; FP32 and event-based comparison; Phase 0 probe and
  transcription check. Added Performance design and the LIST PARSE closed-loop saddle evidence.
- 2026-12-05: Gate round 2 — BLOCKED (1 Critical, 5 Significant, 0 ship-blocker(s)); blob `9a6669792121`; critique `dyad_rdr/093-gate-critique-2026-12-05-r2`.
- 2026-12-05: Gate round 3 — PASSED (0 Critical, 5 Significant, 0 ship-blocker(s)); blob `9c29176282b5`; critique `dyad_rdr/093-gate-critique-2026-12-05-r3`.
- 2026-12-05: accept-time amendments, disposition of the round-3 residuals (all folded in): S1 batch
  test (B = 3, distinct members) and reading tests in Phase 1, Test Plan and Done; S2 phase-A reduction
  records (Total, WeightedSum, Masking) and the Z^XL update site; S3 oracle on the batched layout, JMH at
  B = 1 and B = 3; S4 G3.2r and the chunk 6 shape miss in finding 3 and OR-17; S5 wording on what v1
  builds; provenance exemptions for protocol and reading values (fix check `9c29176282b5`); Phase 0
  retargets the overtake gates.
- 2026-12-05: residual dispositions at accept: S1, S2, S3, S4, S5 and the provenance-exemption gap fixed by
  1f511f5 (fix check `dyad_rdr/093-fix-check-e709b1f91046`, PASS 3 of 3); the fix check's two counted
  DISCOVER-AT-IMPLEMENTATION items carried by bead ART-j50p (Phase 1).
- 2026-12-05: Phase 0 done (80e7b5e): time unit frozen at 10.0 ms; tolerance rule decided (gates
  keep ±10 ms and ±0.02; 2σ-of-reading verdicts recorded as findings); targets and predictions now live in
  `docs/cartword/probe/expected.tsv`.
- 2026-12-05: Phase 1 as built (ART-tvzs.10, ART-j50p): gate home and protocol-value provenance resolved
  (Phase 1 step 6 note); checker dt, oracle tolerance and allocation measure recorded (step 7 note);
  wording fixes from fix check `e709b1f91046`. The reading tests the 2026-12-05 amendment line places in
  Phase 1 are in Phase 3.
- 2026-12-05: Phase 2 as built (ART-tvzs.11): cut-run isolation, the definition of "away from events", and
  the JMH measurements recorded (step notes). The speed trigger fired; decided the same day to keep the role
  kernels in typed form (b) and replace the 1.2x bar with the measured cost (Hot-loop contract, Performance
  Expectations). Phase 2 review: the replaced bar carried to Done, Risks, Consequences, Phasing and the
  Phase 1 notes; the probe comparison tightened to 1e-3 at every ms; the oracle bound stated as built;
  measurement provenance and logs added.
- 2026-12-05: package paths updated for the rename of the repository to lamina
  (`com.hellblazer.dyad` to `com.hellblazer.lamina`); the bench logs keep the names they were measured under.
- 2026-12-05: figures of the pathway map, the role kernels and the package structure added (`docs/figures`).
- 2026-12-05: P1 (ART-tvzs.14): factored masking in the circuit; target stated, then results recorded
  against it with its two misses (20x at 205 chunks, 1.2x of hand-fused on x86-64); P1's scope narrowed to
  the masking sum, the bottom-up sum measured; operation counts corrected to about 38,000 at 3,609 chunks;
  whole-step ratio at the follow-on's sizes deferred (ART-tvzs.15).
- 2026-12-05: Phase 3 as built (ART-tvzs.12): structural gates pass, every quantitative verdict matches
  `expected.tsv`'s prediction (two rows differ from the eye-read table), characterization and reading tests pass; the dt/2 pointwise measure applied with one step of
  time allowance (decided the same day), strict numbers recorded.
- 2026-12-05: Phase 4 as built (ART-tvzs.13): structural gates pass, every Fig 5-7 verdict matches its
  prediction; dt/2 and G67 pointwise judged with the slope times the measured event shift (decided the same
  day; G67 strict 2.3e-5 against 1e-5); 38 ungated digitized misses recorded and OR-17 extended; random-noise
  restoration 12 of 20 (Fig 6) and 8 of 20 (Fig 7).
- 2026-12-06: research 6-8, where the quantitative misses come from. The digitized runs behave as if driven at
  input 0.05 (OR-2, fitted per pulse at 10 ms per unit; resolves OR-16); the data choose eq 17's prose self term f2(C) Z (OR-8) and Z^L depleted by
  [C − γ_L]+ (new OR-18). Reading A, the three together at printed constants, passes all 60 expected.tsv rows.
  An earlier fitted pair (input 0.05, Z^L by f2) was withdrawn before commit.
- 2026-12-06: reading A adopted as the production default (OR-2, OR-8, OR-18), printed readings selectable; dt
  halved to 0.0025 to keep the pre-declared dt/2 bar (OR-4); oracle bounds amended for FP32 summation order;
  noise-only items in Figs 6 and 7 digitized as a held-out check; every digitized quantity gated (163, all pass);
  OR-17 resolved under A.
- 2026-12-06: review and critique of the reading-A change addressed. The root-cause section is retitled and states
  what is measured (OR-2, fitted per pulse at a fitted time unit), text-supported (OR-8) and inferred (OR-18),
  with A's sensitivity to the time unit and amplitude, reading E, and the rival scores on the noise-item check
  (which tests OR-2 only). Decided: the FP32 summation-order bound 1e-4 outside event windows (oracle and G67),
  the oracle event bound 0.05 ms (one step became two), expected.tsv regenerated at A, and G4 read on the interpolated
  crossing (49.39 ms) because the 1 ms sample lands on 50 ms. Stale printed-reading sections are marked as
  superseded.
- 2026-12-06: framing and evidence corrected after critique. The title and the faithful-port language now say
  faithful at the printed readings and fitted at reading A (the OR-2 amplitude, OR-8 self term and OR-18 Z^L
  drive depart from print, and were selected on the figures they are scored by). The random-noise result is
  stated as an open miss (Fig 6 restores on 11 of 20 seeds, Fig 7 on 8 of 20; the draw decides), and the Figs
  6 and 7 closure is scoped to the deterministic one-fifth equivalent. Eq 17's self term was checked against the
  page images of the published PDF: p. 454 prints f2(C Z); the prose on p. 455 writes f2(C) Z twice. P1's two
  missed targets are recorded and, decided the same day, accepted as recorded (P2 owns further speed). The rate check was aligned with what was built and its
  throw path tested (`RateCheckTest`); the allocation test now runs the Fig 3, 5 and 6 inputs; the never-driven
  claim about H(Y_i) was dropped; the two rows failing at two sigma are named.
- 2026-12-12: the default reading moved from reading A to the print with OR-8's prose self term (lamina-50b). OR-2 (0.05) and OR-18 (thresholded Z^L drive) were fitted to the digitized figures, which RDR-100 decision 3 rules out as the basis of a default, and the capability tests score them below the print (W2a-R 17 of 50 at A, 31 of 50 at the new default and at the print; W2c 9 of 50 against 366 of 400 undecided at the default and 257 of 300 at the print). OR-8 stays: the paper's prose writes it. Reading A is selectable (`UpperParams.readingA()`, `CartwordProtocol.READING_A_AMPLITUDE`) and bit-identical to the one recorded here (digest pinned in `CartwordBitIdentityTest`); the 163-quantity figure agreement of "Reading A as built" is an agreement of reading A and is not claimed for the default. The history above is not rewritten. Revised the same day (lamina-d21): the capability tests did not score A below the print on the paper's claims. A's W2a-R 17 of 50 was the end-of-run readout (the claim's readout gives 29 of 50 at A, 31 of 50 at D and P, a coin flip at all three), and A's W2c 9 of 50 was the distribution function of the harness's jitter at A's boundary, 102 ms against 124 ms at D and 120 ms at P, all past the paper's 100 ms. D stays the default on RDR-100 decision 3 alone.
- 2026-12-12: the deterministic one-fifth noise named "the equivalent" of the paper's random noise above is not its equivalent in outcome. It passes the Fig 6 and 7 gates and W2a-D because chunks 6 and 7 see bit-identical arithmetic and the final item breaks an exact tie; a relative bias of 1e-6 toward the rival word's middle item takes restoration at reading A from 50 of 50 to 43 of 50, and 1e-4 to 2 of 50 (`docs/cartword/capability/README.md`, model properties). "Equivalent" in this record names the paper's statement, not a checked equivalence.
- 2026-12-12 (lamina-d21): second audit of the capability harness and records. W1, W2a and W3 now read the claim's event (the word's chunk is the largest and above gamma_L while the final item's percept is above 0.5) in place of the largest chunk at 600 ms, and W2a also requires the percept order item 1, middle, final; no verdict changed (W2a-D at A is 331 of 350 and W3-D 194 of 200 pairs, because 19 of 350 trials never perceive the final item; W2a-R is 31 of 50 at D and P, 29 of 50 at A; W3-R 0 of 25 pairs at all three). W2c is scored by its deterministic onset boundary against the paper's 100 ms (D 124, A 102, P 120 ms; the claim holds at all three, at A by 2 ms), which replaces a pass proportion over the harness's jitter that is the jitter's distribution function at the boundary (366 of 400 at D equals the 0.914 for an onset of 123 ms or less). W4b (noise alone makes no chunk) is not a claim of the paper and is off the miss list; W4c (zero input, zero activity) is a fixed point of every printed term and is a regression pin. The mechanism of the random-noise miss: chunks 6 and 7 start from a symmetric state and the printed circuit amplifies any asymmetry, the antisymmetric mode growing tenfold every 7 to 8 ms from 70 ms, so the circuit commits to one word by 90 to 110 ms, before the final item's working-memory activity (which passes 0.1 74 to 93 ms after its onset) can decide. The winner flips at a relative excess of 1e-5 to 1e-4 in the rival's noise input at D, A and P and at half the step, and the double-precision probe agrees; the paper's random noise gives the two middle items inputs that differ by 6e-2 (7.5e-3 at a hold 100 times finer). The stimulus is not ambiguous: the final item decides the word (Sec IV D 2), and the circuit fails to wait for it. The paper's Figs 6 and 7 hold the two chunks level to 125 to 135 ms, which only symmetric noise does, so the figures were not produced by the stated random noise; their working-memory traces are mirror images to the digitizing error, which alone is moderate evidence (a pair of random runs whose own words won gives 1% to 5%), and the chunk traces are the stronger. Records: `docs/cartword/capability/README.md`, "Corrections of 2026-12-12, second audit". No circuit or kit code changed.
