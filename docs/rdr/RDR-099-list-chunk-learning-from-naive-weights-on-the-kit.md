---
title: "List-chunk learning from naive weights on the laminar kit"
id: RDR-099
type: Architecture
status: closed
close_reason: capability bar met on seeds 5-7, supervised, with engineered departures recorded; Phases 2-3 not run
closed_date: 2026-12-10
priority: medium
author: Hal Hildebrand
reviewed-by: self
created: 2026-12-09
accepted_date: 2026-12-09
related_issues: [lamina-fs7]
---

# RDR-099: List-chunk learning from naive weights on the laminar kit

> Revise during planning; lock at implementation.
> If wrong, abandon code and iterate RDR.
> Prose: see REGISTER.md beside this template.

## Problem Statement

A list chunk is a cell in cortical layer 2/3 that stands for one sequence of items held in working memory. A
masking field is a network of list chunks that compete, so that the chunk for the whole stored list suppresses
the chunks for its parts and for longer lists. The chunks learn which list they stand for through an adaptive
filter: weights W from each working-memory item to each chunk, changed by an instar law. An instar law moves
the weights into a cell toward the pattern of activity that reaches it, but only while that cell is active.
The cell's own activity gates the learning through a signal function, so an inactive chunk learns nothing.

The laminar kit (RDR-093) is this repository's library of reusable layer kernels and pathway terms; published
circuits are assembled from it. It runs two masking fields with their weights frozen. One is LIST PARSE
(Grossberg & Pearson 2008, "G08" below, eqs 2 to 5). The other is a field shaped on Kazerounian & Grossberg
2014 ("KG14", eqs 1 to 10). It carries four gains the paper does not print, calibrated by RDR-094 (the
"CHOSEN" point, `Kg14Params.CHOSEN`: E = 1, F = 10, L = 17.7828, H = 562.341). Both papers say their fields
learn list chunks from naive weights, meaning weights set before any learning and carrying no knowledge of
any list. G08's instar law is its eq 6; KG14's is its eq 12. When this repository turned learning on in the
legacy LIST PARSE classes (the hand-written ports that predate the kit, kept as oracles: older
implementations that check the new one step for step), the result was poor
(`docs/masking-field/listparse-selectivity.md`, sections "Eq (6) at the Fig 13 amplitudes" and
"Repeated presentation, naive weights"). Learning barely moves. It does not move at all in FP32 (32-bit
floating point, the kit's state type). When repeated presentation finally turns it on, the chunk that wins is
a wrong superset, meaning a longer chunk that contains the list.

This RDR asks a fidelity question, not a fitting question. If the kit is started and driven as the papers
start and drive it, does it learn list chunks? It does not ask which parameters would make it learn. Every
lead below changes how the circuit is started, driven or stored. None changes an equation, a printed
constant or a calibrated gain. If the kit, started and driven as printed, does not learn as the papers
report, that result is recorded, and the learning question for that configuration is closed: no further
learning runs on it and no change to its rates, inputs, gains or start (the lesson of RDR-096 to RDR-098,
Relationship to Prior RDRs). The work that does not depend on the outcome (the G08 check and moving the
legacy tests, Phases 3 and 4) still runs.

### Enumerated gaps to close

#### Gap 1: The kit's naive start is neither paper's start

The selectivity and closed-loop experiments started every chunk at W = .001 over full connectivity, in fields
named S4, P4 and S5: S4 has one chunk for every subset of 4 items (15 chunks), P4 one for every ordered list
of 1 to 4 of 4 items (64 chunks), S5 one for every subset of 5 items (31 chunks), and the 5-item sequence
field 325 chunks. Each chunk is wired to every item of its set. G08 starts at the same .001 but over
restricted wiring: in its learning simulation each chunk is connected to "a different size subset of the
items in the presented sequence" (T3 dbdeedd2). The Figure 13 caption names the subsets, six chunks
connected to the first 1, 2, 3, 4 or 5 items and to all 6 (T3 4d7c52bf, f3e19480). The text calls that
simulation Figure 12, and the captions disagree on the number (099-research-4). In the kit this is the Fig 13
field, `ListParseDescription.prefixes(6, ...)`: chunk k connected to items 1 to k. KG14 never starts
unsupervised learning from a uniform value. It starts from balanced weights,
W_iJ = (1/|J|)(1 − p_|J|) + r_iJ p_|J|. These sum to 1 over each chunk's items. The fluctuation r is a
simplex vector, nonnegative entries summing to 1, drawn uniformly, one per chunk size; each chunk of an item
set takes r's entries in a different order (a permutation) (eq 8; T3 80a8f30b, 96ff7e23). The paper says this
start, together with slow learning, is what lets every sequence get its own chunk. It also warns that a noisy
start can let the first winner capture the field (T3 c7c8961f). So the kit's learning record comes from a
start that neither paper uses.

#### Gap 2: Learning does not move at the activity levels of the G08 circuit

On the G08 circuit with uniform W, each list's own chunk peaks at C = 3e-8 to 1.7e-7. G08's learning gate
f2(C) = C^3/((1e-5)^3 + C^3) (G08 eq 7, T3 4d683652) then sits at 3e-8 to 5e-6. The eq 6 rate, accumulated
along the production trajectory, needs at least 3.1e5 presentations of a list to bring its own chunk 99% of
the way to its fixed point (`ListParseSelectivityTest.eq6ConvergenceTime`). The open question is whether
this is a property of the kit or of G08's printed equations.

#### Gap 3: FP32 absorbs the increments

At W = .001 an FP32 weight cannot register a change smaller than about 6e-11, half the spacing between
adjacent floats near .001. In every single-list run, and in repeated presentation until learning takes off,
the per-step increments of eq 6 on the G08 circuit are smaller than that, so the production weights do not
move while a double-precision shadow does. Once learning takes off they are not: with carry-over, P4's float
W moves by 1.0e-3 by presentation 50 and by .147 after the takeoff (`listparse-selectivity.md`, "Repeated
presentation"). Whether the papers' own scale removes the problem, and what precision the design needs, is
open.

#### Gap 4: When learning does move, a wrong superset wins

With the top-down loop closed (the G08 eq 3 term, from chunks back to layer 6) and the working memory
carried over between presentations, P4 presents the list [0,1,2] again and again. Peak C takes off between
presentations 210 and 250. The chunk that takes off is [0,1,2,3], whose item 3 was never presented, and the
list's own chunk is driven to C = −.476. Item 3 grows from a seed that the uniform top-down weights M write
into layer 6 on every presentation. The empty item's zero state is a saddle at the printed constants, an
unstable equilibrium that a small seed leaves (the "phantom item", same document). G08 omits the top-down
term in the simulations of Figs 6 to 9: "In all simulated tasks (Figures 6-9), the sequences are novel ...
and the term is omitted" (T3 9841c6e5). It does not say what it did for Figs 12 and 13. Neither paper says it
carries working memory over between trials. So this failure comes from a configuration that neither paper
reports running.

#### Gap 5: The kit has no learning law, and the legacy classes stay until it does

RDR-094 froze learning on the kit. G08 eqs 6 and 8 still run only in the legacy classes
`ListParseMaskingField` and `ListParseCircuit`, and KG14 eq 12 only in the legacy `MaskingField`. Of the
LIST PARSE tests, 38 legacy-only tests read, move or integrate W or M (RDR-094 post-mortem addendum,
2026-12-09). That count covers the LIST PARSE tests only. The KG14-side legacy tests, the legacy arm of the
moved tests and the helpers are counted in Phase 4 (099-research-8). The legacy classes
`ListParseWorkingMemory`, `ListParseMaskingField`, `ListParseCircuit`, `GatedItemWorkingMemory` and
`MaskingField` stay as oracles until those tests move to the kit (bead lamina-fs7 notes).

## Relationship to Prior RDRs

Searched dyad `docs/rdr` and its post-mortems for masking field, LIST PARSE, learning, instar, KG14 and list
chunk. Also read T2 `dyad_rdr/laminart-reproduction-status`.

| Prior RDR | Relationship | What it means for this one |
| --- | --- | --- |
| RDR-093 (laminar cortical module) | Origin | Built the kit and its two-phase explicit Euler step. Its "learning laws are a different kind of state" ruling and kit record K4 (per-member weights; a kit record is a numbered record of one change to the kit, required by the project CLAUDE.md, "Kit changes") are why learning was left out. This RDR adds the first learning law to the kit, as kit record K60. |
| RDR-094 (LIST PARSE on the kit, selectivity at scale) | Origin | Put G08 eqs 2, 3 and 5 and the KG14-shaped field on the kit, learning frozen. Chose the CHOSEN gains by a pre-declared calibration with learning off. The 205-chunk exact selection was then confirmed on fresh weight draws (seeds 5 to 9, 1025 of 1025; lamina-8jf). Its discovery 12 records that KG14's printed model does not reproduce its own Fig 6A chunks ("The printed model is not the simulated one"), so the kit's field is KG14-shaped, not KG14 as printed. Its rationale for freezing learning ("its term kinds would be designed before that round") no longer holds, because the theory round is now done (T2 `fs7-research-1`, `fs7-research-2`). Its post-mortem lesson "for every gate, say whether its data was used to choose the design" applies to the gains here and to this RDR's own thresholds (Pre-declared criteria). |
| RDR-095 (LAMINART on the kit) | Adjacent | Shares the kit. Its scope table gives learning laws to neither RDR. Owns the staged step (K57), which this RDR's law stage does not support (K60). |
| RDR-096 to RDR-098 (LAMINART reproduction) | Precedent, negative | RDR-097 and RDR-098 searched parameters instead of testing fidelity, and a criterion changed after the data were in. T2 `laminart-reproduction-status` and the RDR-098 post-mortem record what this RDR adopts: criteria stated in pairs (what must appear and what must not), outcomes declared before any run, a scorer that refuses incomplete records, and no change of criterion after data unless the outcome under both criteria is stated. |
| ART RDR-031 (ODE fidelity) | Precedent | Solver tests drive the production class, the code matches the cited ODE term by term, and each test asserts a figure or an analytical equilibrium. Neither paper prints learned weights that could be digitized, so the quantitative anchors here are the analytical fixed points of eqs 6, 8 and 12. |
| ART RDR-084 (LIST PARSE consolidation) | Origin of the legacy KG14 class | Wrote `MaskingField` with eq 12 and placeholder gains. Its eq 12 term is an oracle for this RDR's law; its gains are not used. |

## Context

### Background

The bead lamina-fs7 split this question from RDR-094 on 2026-12-06. Its first two research rounds
(2026-12-09) read KG14, G08 and Cohen & Grossberg 1987 ("CG87") in T3 and named eight hypotheses, H1 to H8.
H8 is settled: under G08 eq 6 with h1 = 2, the learned weights sum to J/(2J−1) for equal item activities,
not to 1. That is what eq 6 prints and is not a defect. The rounds named H1 (the start) and H2/H3 (the scale
of item activity against the learning gate) as the leading leads. This RDR checks H2 and H3 against the
repository's own records and two spikes, and finds that H2 has already been answered (Key Discoveries 1 and
2). The bead's notes still list H2 as leading; they predate this finding.

### Technical Environment

- Java 25, Maven, JUnit 5. The kit is `com.hellblazer.lamina.cortical`. Kit state is FP32 (project
  CLAUDE.md, "State is FP32").
- `cortical.listparse.ListParseKitCircuit` (G08 eqs 2, 3, 5; dt 5e-5) and `cortical.kg14.Kg14Circuit`
  (KG14 eqs 2, 3, 6, 7; dt 2^-8, gains CHOSEN). Weights live in `pathway.SparseRows.value`, the float array
  `WeightedSum` reads in phase A of the step. Phase A computes the sums every layer needs; phase B updates
  the layers.
- KG14's item working memory is STORE 2 (KG14 eqs 1 to 3): item activities x that change only while an input
  is on. Each item's signal to the chunks is multiplied by a habituative gate Z, a transmitter that starts
  at 1 and depletes with use (eq 7).
- Legacy learning: `dynamics.ListParseMaskingField` (eqs 6 and 8; a1 = d1 = 1, h1 = 2, a2 = 1, initial W =
  M = .001) and `dynamics.MaskingField` (eq 12, off by default).
- KG14 double-precision probe: `docs/masking-field/kg14-probe/kg14.py` (Python, numpy, explicit Euler in
  double at a dyadic step, learning off).
- Heavy runs go through `lab-remote` to the shared lab hosts; `lab-m` is the default class there (8 cores,
  16 GB).

## Research Findings

### Investigation

- T3 `knowledge__art-papers`, read through the two research rounds and rechecked for this RDR. KG14 eq 12
  and 13 (e4124405), the trial protocol (522fe8d5), the unsupervised conditions (80a8f30b), the presentation
  counts (2955ac44) and reset and R_j (2e256a4a). G08 eqs 3 and 4 and the top-down omission (9841c6e5), eqs 6
  and 7 (4d683652), constants, initial weights and the learning simulation's wiring (dbdeedd2), the Fig 13
  caption and the learning claim (4d7c52bf, f3e19480), superset learning and the Normalization Rule
  (a46c908b, bb1a8ece). CG87 on superset masking (c5913c6e).
- Repository records: `docs/masking-field/listparse-selectivity.md`, `listparse-2008-port.md`,
  `ListParseFigure13Test` (its disabled tests' reasons), `ListParseSelectivityTest.eq6ConvergenceTime`,
  `docs/masking-field/kg14-probe/`, `kg14-out-of-sample/summary.txt`, RDR-094 discovery 12, and the RDR-093,
  RDR-094 and RDR-098 post-mortems.
- Code: `ListParseKitCircuit`, `ListParseDescription` (`of`, `prefixes`), `ListParseParams`, `Kg14Circuit`,
  `Kg14Description`, `Kg14Params`, `WeightedSum`, `SparseRows`, `AreaPair`, the legacy `ListParseMaskingField`
  and `MaskingField`, and a census of the tests that use the legacy classes (099-research-8).
- Spike 1, 2026-12-09: `docs/masking-field/rdr-099/spike_eq12_scale.py` and `spike_eq12_scale.out`. KG14 probe
  equations in double, explicit Euler at dt 2^-8, CHOSEN gains, the off-set feedforward reading, weight draw
  seed 5, the five lists [0], [0,1], [2,0,1], [0,1,2,3] and [3,1,4,2]. Each trial runs to the first c > .2 and
  then 5 more time units, per KG14's protocol. Learning stays off; the spike measures what eq 12 would do
  along that trajectory. Its eq 12 sum runs over all items, as OR-3 below now reads it; the winner's learning
  is the same under either sum, and a non-winner's is the printed law's.
- Spike 2, 2026-12-09: `docs/masking-field/rdr-099/spike_rate_dt_kahan.py` and `.out` (099-research-6). The
  same equations with eq 12 applied (sum over the chunk's own items, the earlier OR-3 reading, equal to the
  printed sum for the winner), lists [0,1], [2,0,1], [0,1,2,3]: the measured rate against the gate integral,
  step halving, and a compensated FP32 pair against plain FP32 and double.

#### Dependency Source Verification

| Dependency | Source Searched? | Key Findings |
| --- | --- | --- |
| KG14 eq 12 and 13 | Yes (T3 e4124405) | dW_ij/dt = α f(c_j)[(1 − W_ij) x_i − W_ij Σ_{k≠i} x_k], α = .001, gate f(c) = c²/(c² + .75²). Fixed point: the time average of x_i/Σ_k x_k while f(c_j) > 0. "Learning occurred only when an item sequence was presented, and a list chunk was selected" (522fe8d5). |
| KG14 protocol | Yes (T3 522fe8d5, 2955ac44, 80a8f30b) | Trial k presents sequence ((k−1) mod 205) + 1. Pulses and gaps are .75 units. "Each learning trial was ended five simulation time units after a list chunk wins the competition." Unsupervised runs use balanced weights, slow learning, 5 items and 205 chunks of lengths 1 to 4. Counts: by trial 90,000 each sequence had been presented 442 times. The listed counts are not consistent with one another (54,000 trials cannot give 298 presentations of each of 205 sequences). No convergence trial is stated. |
| G08 eqs 3, 6, 7, 8 | Yes (T3 9841c6e5, 4d683652, dbdeedd2) | Eq 6: a1 f2(C_j)[(1 − W_ij) d1 X_i − h1 W_ij Σ_{k≠i} X_k], with a1 = d1 = 1 and h1 = 2. Eq 7: f2 has half-point 1e-5. Eq 8: dM_ji/dt = a2 f2(C_j)[Y_i − M_ji]. a2 was not retrieved; the legacy class assumes 1. Initial W = .001 over restricted wiring. Eq 3's top-down term is omitted for Figs 6 to 9; nothing retrieved states it for Figs 12 and 13. No learning result and no presentation count are in T3. |
| `SparseRows` | Yes | `value` is a plain float[] that `WeightedSum` reads in phase A. `Rows` cloned it at construction, so a write never reached the kernel (found in Phase 1 Step 2). `Rows` now shares the array (`SumPassSharesWeightsTest`), and a law writes it in place with no copy. |
| `AreaPair.step` | Yes | Unstaged path: bind, phase A of both modules, phase B of both, swap. Staged path (K57): adds phase A', the algebraic chain and the equilibrium stages. `Kg14Circuit` and `ListParseKitCircuit` use the three-argument constructor (no chain); neither circuit is staged: `Kg14Circuit.staged()` and `ListParseKitCircuit.staged()` are false (`Kg14LawCircuitTest`, `ListParseUnstagedTest`). |

### Key Discoveries

1. The kit's item activity is at each paper's printed scale, not below it (Documented, from repository
   records). On G08's circuit, X is .09 to .10 and matches G08 Fig 12a; Y matches Fig 12b to .018
   (`ListParseFigure13Test`, winner-magnitude reason; `listparse-2008-port.md`). On KG14's circuit, x1 is
   .0058, matching Fig 6A (`check-fig6a.out`). Only the working memory matches there: RDR-094 discovery 12
   records that the same figure's chunks do not (the singleton at 47.5e-4 against 14.2e-4; "The printed
   model is not the simulated one"). The Normalization Rule is the principle that the total activity of the
   working memory "has a maximum that is (approximately) independent of the total number of actively stored
   items" (T3 bb1a8ece). Neither circuit exceeds it. The rule sets no floor, and neither paper gives an
   absolute scale for its learning runs. Research round 2 inferred that C ≈ 1e-7 needs X near 1e-5. That
   inference left out the masking inhibition and does not hold (discovery 2). H2, read as a kit gap, is
   refuted.
2. C ≈ 1e-7 is G08's own published scale, and it is set by eq 4's cubic, not by X (Documented). The axis of
   G08 Fig 13 is in units of 1e-7. The figure's winners plateau at 1.16e-7 to 1.38e-7, and the kit's sit 25%
   to 35% below them (`ListParseFigure13Test`). If the figure's own window-1 state is put into printed eq 5,
   the inhibition is 3.2 to 3.7 times the excitation, and C scales as the cube root of the drive (same
   source). The mechanism is the masking inhibition. Its signal f1 has half-point 1e-6, so it grows as C³
   and holds every chunk where it balances the drive. At the figure's own C, G08's learning gate is
   f2 = (1.38e-7/1e-5)³ ≈ 2.6e-6. So H3 describes G08's print and is not a kit defect: the printed gate's
   half-point sits about 70 times above the activity the printed model, and its figure, show.
3. On the kit's KG14-shaped field the gate is open, and the rate is the limit (Verified, spikes 1 and 2).
   Every one of the five lists picks its exact chunk, at c ≈ .73 with f(c) ≈ .49. On the trial of a chunk's
   own list, the gate integral γ_j = ∫ α f(c_j) Σ_k x_k dt is 1.3e-5 (one item), 3.0e-5 (two), 4.8e-5
   (three) and 7.0e-5 (four). γ_j is the fraction of the remaining distance to the fixed point that one trial
   closes, because x stays frozen while the gate is open; spike 2 measured 1 − d after one applied trial equal
   to 1 − exp(−γ_j) within 5e-5 relative. Over the 439 presentations of each list in 90,000 trials (the paper
   says 442), a chunk of 2, 3 or 4 items closes 1.3%, 2.1% or 3.0% of its distance (1 − exp(−439 γ_j)).
   Reaching 99% takes 6.6e4 to 1.6e5 presentations of the chunk's own list. The largest non-winner gate
   integral on any of the five trials is at most .08% of the winner's. Over all 205 lists it is at most .077%
   on seed 5 and .12% over seeds 5 to 9 (seed 7; `probe_eq12_printed.out`). Under the printed α and the Fig
   6A-matched x scale, eq 12 learns in the right chunk and in the right direction, but moves the weights only
   a few percent in the span Fig 11 reports.
4. Plain FP32 cannot hold KG14's increments either (Verified, spikes 1 and 2). The winner's largest per-step
   |ΔW| at dt 2^-8 is 7.0e-10 to 1.5e-9. Half an FP32 ulp at its weights (.20 to .57; an ulp is the gap
   between adjacent floats) is 7.5e-9 to 3.0e-8. The largest per-step increment on any chunk is 1.5e-9 on seed
   5 and 2.7e-9 over seeds 5 to 9, which is at most 9.9% of half an ulp on seed 5 and 19.6% over seeds (seed
   8), and round-to-nearest drops it. Over 400 trials' worth of increments (about 1.6e6 steps) plain FP32 does
   not move a weight: the "2e-8" the spike printed is the offset of the float32 start from the double start
   (spike 2's plain "changes" equal float32(W0) − W0 for all three weights), `precision.out` shows net
   movement 0 on every tap, and control (d) shows 0 of 705 taps moved in a pass. Double moves the spike's
   weights by 2.2e-5 to 3.6e-4. G08's increments on .001 are below 6e-11, half an ulp there, until learning
   takes off (Gap 3). The papers' own scale therefore does not remove the precision problem.
5. A compensated FP32 pair holds the increments (Verified, spike 2). Kahan summation keeps a second float per
   weight that carries the rounding error the first drops. With the update written in the Technical Design the
   exact value is hi − lo (spike 2 added lo, so its figures of 1.1e-8 and 1.3e-9 are void). In the production
   `InstarLaw` at the spike's scale (`precision.out`: 7 weights, gate pinned at f = .5, increments 7.2e-10 to
   1.5e-9 on every one of 1.6e6 steps, an upper bound on 400 trials) hi − lo tracks double within 3.6e-10
   absolute. That error is set by FP32 rounding of the increment's cancellation: the one-tap case without
   cancellation gives 2.5e-13. hi alone, the value the kernel reads, is within 8.5e-9 of double, up to half an
   ulp, and |lo| is 2.0e-10 to 8.7e-9. In this pinned run double moves a weight by 1.1e-3 to 2.3e-3.
6. KG14's other printed input amplitude cannot be used without refitting (Verified, spike 1). Eq 2 on p. 9
   gives the input as .01; p. 10 gives .1, which RDR-094 measure 4 called a misprint. With input .1 and the
   CHOSEN gains, 4-item lists pick a 3-item chunk at t = 3.85, before the fourth item arrives. Restoring
   selection would need the gains recalibrated. That is fitting. The design keeps .01. At input .1 a 2- or
   3-item chunk still closes only 11.7% or 17.5% of its distance in 439 presentations (099-research-9).
7. The wrong superset of Gap 4 needs the closed loop and carry-over (Documented). In "reset" runs (working
   memory and chunks zeroed between presentations, loop closed), peak C and f2 stay constant over 50
   presentations, and no takeoff occurs (`listparse-selectivity.md`, repeated-presentation table). The
   phantom item that drives the takeoff is written by uniform M through eq 3's top-down term.
8. A paper's naive weights determine which runs are its configuration (Documented). G08's start is .001 over
   the Fig 13 field's wiring. KG14's start is `Kg14Description.seeded`, one simplex vector r per list size,
   permuted over each item set (eq 8 unsupervised; T3 80a8f30b). The kit's S4, P4 and S5 fields at uniform
   .001 are neither, so their results are records of a configuration outside the papers.
9. No printed figure gives learned weights to match (Documented). KG14 Figs 11 and 12 show bars against
   "ground truth" with no numeric axis in T3. G08 gives no learning result and no presentation count. The
   quantitative anchors available are the analytical fixed points: eq 12's x_i/Σ_k x_k, eq 6's
   d1 X_i/(d1 X_i + h1 Σ_{k≠i} X_k) and eq 8's M_ji = Y_i.

### Critical Assumptions

- [x] The kit's item activity is at each paper's printed scale — **Status**: Verified (discovery 1) —
  **Method**: Spike (existing figure-matched tests and probe output)
- [x] At G08's figure amplitudes the eq 6 gate is closed — **Status**: Verified (discovery 2;
  `eq6ConvergenceTime` on P4; on the Fig 13 field by Phase 0 Step 2) — **Method**: Spike
- [x] Plain FP32 cannot integrate eq 12 at KG14's printed scale, and a compensated FP32 pair can —
  **Status**: Verified (discoveries 4 and 5) — **Method**: Spike
- [ ] The CHOSEN gains, calibrated with learning off, are the KG14-shaped field the learning run should use —
  **Status**: Unverified as a reproduction, accepted as the field of record. RDR-094 chose them for exact
  selection with frozen weights, lamina-8jf confirmed them out of sample, and RDR-094 discovery 12 records
  that KG14's printed model is not the one it simulated. No learning data was used to choose them, so a
  learning result is not in-sample for them, and every KG14 outcome here is about the kit's KG14-shaped field.
  RDR-094's re-fit (e7d897e, outcome O4a) found 231 of 1,276 gain points that meet Fig 6A and none that also
  selects at 64 and 205 chunks; CHOSEN stays the field of record and is labelled as failing Fig 6A (RDR-100).
  — **Method**: Source Search (RDR-094 records)
- [ ] KG14's unstated trial details (rest between trials, the crossing rule, whether eq 12's sum runs over the
  chunk's own items or every item; OR-3 takes every item, as printed) do not decide the outcome — **Status**:
  Unverified — **Method**: Spike. Phase 0 Step 1 counts, along every trial, the steps where the own-items and
  all-items sums differ while a gate is open.

## Proposed Solution

### Approach

Test learning in the one configuration where a paper states an outcome, and check the other paper's printed
learning claim on its own wiring.

1. The target is KG14's unsupervised learning on the kit's KG14-shaped field, `Kg14Circuit`: 5 items, 205
   chunks (every ordered list of 1 to 4 items), balanced start (eq 8, one r per size, out-of-sample seeds 5
   to 9), α = .001, R_j = 1, gate f(c_j), and trial k presenting list ((k−1) mod 205) + 1. Each trial ends 5
   units after the first step end at which some c exceeds .2, and every trial starts from rest. The span is
   440 passes of 205 trials (90,200 trials), which covers KG14's last stated count of 90,000. KG14 states an
   outcome for this configuration, that every sequence up to length 4 gets its own chunk whose weights become
   parallel to the normalised working-memory pattern (T3 80a8f30b, 522fe8d5). It is the only configuration
   either paper reports learning results for.
2. G08's claim is checked on its own start: the Fig 13 field (6 chunks, W = M = .001) presented the Fig 13
   list as the A.2 protocol drives it (each of 6 items an input of .1 for 1 time unit, items 5 units apart),
   rest between presentations, top-down off (OR-6) and, as a declared second reading, on. Its gate is
   measured along the production trajectory, and a short learning run confirms the estimate. G08 states no
   presentation count, so no rate is scored; direction, selection and erasure are.
3. Weights are stored as a compensated FP32 pair, so the increments the equations produce are not lost
   (discoveries 4 and 5; Q1). This is a storage choice. It changes no equation.
4. Gap 4 is answered by the protocol: the target runs use neither carry-over nor, in the primary reading,
   the closed loop. The pre-declared criteria then test, in the papers' own protocol, whether a superset
   wins or erases a subset.
5. Once the law is on the kit and agrees with the legacy oracles, the legacy tests move and the legacy
   classes are deleted (Gap 5, Phase 4).

### Readings where the papers are silent

Each reading is fixed before any run, named in code with `// OR-n`, and chosen because it is the protocol
the field was already validated under, not because it helps learning.

- OR-1: every learning trial starts from rest (x = y = c = 0, and every habituative gate Z at its maximum 1).
  This is how KG14 is run for selection (probe and lamina-8jf), and how the Fig 13 gate runs G08. Carry-over
  is the configuration of Gap 4.
- OR-2: a trial's "win" is the kit's crossing rule from RDR-094: the first step end at which some c > .2,
  KG14's selection threshold (eq 11). A trial with no crossing by `Kg14Params.T_END` = 30 (the probe's
  horizon, an engineering cap) ends there with no winner. After a crossing the trial runs 5 more units,
  whatever the time, as KG14 states.
- OR-3: eq 12's and eq 6's Σ_{k≠i} runs over every item, as printed (eq 13's equilibrium is x_i / Σ_k x_k),
  including active items outside the chunk (owner decision 2026-12-09). For the winning chunk of its own list
  the two agree; only non-winner chunks differ.
- OR-4: KG14's input amplitude is .01 (discovery 6).
- OR-5: G08 eq 8's a2 = 1, as in the legacy class (not retrieved from the paper). With top-down off, M does
  not feed back, and a2 affects no G08 outcome. Under OR-6's second reading it does, and the record says so.
  Marked 2026-12-13, see RDR-102's erratum: Appendix A.5 (p. 98) prints a2 = 1. The first sentence stands as written
  (it was not retrieved when this was recorded). The second holds for Y, which M does not enter; the row M settles at
  does depend on a2.
- OR-6: G08's top-down term (eq 3's Σ_j f1(C_j) M_ji) is off in the G08 check. The source's omission covers
  Figs 6 to 9 only ("In all simulated tasks (Figures 6-9), the sequences are novel ... and the term is
  omitted", T3 9841c6e5); nothing retrieved states it for the learning simulation of Figs 12 and 13. Off is
  the reading under which the kit reproduces Fig 13's winner order and transfer times (`listparse-2008-port.md`).
  Because the source does not cover the learning simulation, the check also runs with the term on (eqs 3
  and 8 live, OR-1 rest per presentation), and the record states the outcome under both readings. The
  closed-loop "reset" runs kept peak C and f2 constant over 50 presentations (discovery 7), so the reading is
  not expected to decide the outcome (inferred from those runs, which used the P4 field, not the Fig 13
  field).
- OR-7: the learning gates are f of eq 9 and f2 of eq 7 applied to [c]+ (`Signal` rectified), as in the c
  dynamics (RDR-094) and the legacy `rectifyF2` default. KG14 does not print the rectification; the kit takes
  it from Carpenter & Grossberg 1987 A22-A23, as in RDR-094 (ledger T2 dyad_rdr/ledger-kg14-2026-12-09, K19).
  The printed f is even in c, so an unrectified gate would open on the deeply negative c of masked chunks. N3
  tests the equation under this reading. The record reports f at the negative c of non-winners.

### What the papers do not state, and how the design handles it

- The trial count at convergence. KG14 gives presentation counts up to 90,000 trials (with inconsistent
  intermediate values) and says errors stop "long before the weights fully converge" (T3 641e88a4). The
  design runs exactly the stated span and reports the distance closed. It does not run "until converged",
  because that would make the span a free parameter. The rate measured per pass gives an extrapolated count
  and a rate shortfall factor, which are recorded and not run (Q2).
- The x scale during learning. Neither paper gives absolute working-memory activity for its learning runs.
  The design uses each paper's figure-matched scale (discovery 1), the only scale with evidence behind it.
  KG14's other printed amplitude breaks selection at the field of record (discovery 6).
- G08's learning result and presentation count. Neither is in T3. The G08 check is therefore against the
  paper's qualitative claims, that "the winning layer 2/3 cells drive learning" and that "after learning
  occurs, different stored sequences ... activate different masking field list chunks" (T3 4d7c52bf), and
  that superset learning does not erase subset chunks (T3 a46c908b), on the paper's own wiring and
  amplitudes.
- KG14's gains. They are not printed. The CHOSEN point is the field of record and is not refitted
  (Critical Assumptions).

### Pre-declared criteria (KG14 target)

Notation. T_j is the target of multi-item chunk j: x_i/Σ_{k∈J} x_k over its items, from x at the start of the
gate-open part of its own list's trial at trial 0. x is frozen then (STORE 2 changes x only while an input is
on), so T_j is a fixed vector under OR-1. d_j(k) = ‖W_j(k) − T_j‖ / ‖W_j(0) − T_j‖ is the fraction of the
starting distance still left after trial k. W is the exact value hi − lo of the compensated pair, in double;
controls (b), (c), (f), d_j and the records read it, and the frozen copy for a checkpoint is float(hi − lo).
Singletons start at W = 1, their fixed point, so they have no d_j and are scored only for selection. γ_j is
chunk j's gate integral on its own trial (discovery 3). A checkpoint freezes the weights, presents all 205
lists from rest (batched; the weights are shared, so batching is exact) and records each pick. Checkpoints
come at trial 0 and after every 20 passes, 23 in all.

Each criterion is stated in pairs, what must emerge and what must not:

- E1 must emerge: each multi-item chunk moves toward its own list's normalised pattern. At the end of the
  span, d_j < 1 for all 200 multi-item chunks. E1 alone is weak (any movement passes it); the rate is held by
  controls (b) and (f) and by the restated prediction below; (c) holds the step-size error.
- E1c measures convergence, KG14's "parallel to ground truth": d_j ≤ .1 at the end of the span for all 200.
- E2 must emerge: each list's own chunk wins its list. The pick is exact (same items, same order) for 205 of
  205 lists at every checkpoint, and the winner of every learning trial is that trial's list's own chunk.
- N1 must not: a longer chunk wins a shorter list, or any other chunk wins any list, or a trial ends with no
  winner (OR-2). This is the same count as E2 read as misses: 0 at every checkpoint and on every trial. It is
  listed separately so that the record names each miss by kind (superset, subset, permutation, none).
- N2 must not: learning erases a chunk's knowledge of its list (a superset's learning pulling a subset away).
  For every multi-item chunk, d_j never rises from one checkpoint to the next by more than 1e-6 absolute.
- N3 must not: a chunk other than the trial's winner learns. On every trial, every non-winner's gate integral
  is at most 1% of the winner's. KG14 states that learning occurs only in the selected chunk (T3 522fe8d5).
  The gate f(c) is positive for any positive c, so N3 tests whether the equation confines learning to the
  winner as the paper says, not whether selection survives.

The thresholds E1c (.1), N3 (1%) and N2 (1e-6) were set with spike 1 in hand (RDR-094 post-mortem: say
whether gate data chose the design). Spike 1 measured the quantities N3 bounds (at most .08%) and the rate
that decides E1c; neither threshold was chosen to make a predicted outcome come out.

Controls, which must all hold before any outcome is read:

- (a) Checkpoint 0 is 205 of 205 for each seed, as lamina-8jf measured.
- (b) The production run and the double probe with eq 12 agree over the first 2 passes at the same dt:
  equal winners on every trial, and for every multi-item chunk ΔW (its weights after 2 passes minus at the
  start) and 1 − d_j within 1e-3 relative. A crossing one step apart shifts a trial's end by one step, worth
  about 1/1300 of its gate integral (inferred, not measured); the bound allows it.
- (c) Halving the step to dt 2^-9 over 2 passes gives the same winners, and ΔW and 1 − d_j within 1e-2
  relative. Spike 2 measured the step error itself at 3.0e-4 to 9.9e-4 on 1 − d_j and 1.3e-3 to 5.1e-3 on ΔW,
  so a 1e-3 bound would fail on Euler error alone; 1e-2 still catches a step-dependent error of 1% or more. A
  constant-factor rate error is the same at both steps and passes (c); (b) and (f) catch it (source mutation
  `Kg14Params.LEARNING_RATE` = .00101: (b) dW 1.0e-2, (f) 1.0e-2, (c) passes) (099-research-6).
- (d) A `Precision.PLAIN_FP32` weight run over 1 pass moves no weight: every hi is bit-equal to its start
  (control (d) reads hi), and the compensated run over the same pass moves every multi-item chunk.
- (e) The scorer refuses to score while any declared record is missing.
- (f) For every multi-item chunk, 1 − d_j after one own trial from W(0) equals 1 − exp(−γ_j), with γ_j from
  Phase 0 Step 1's probe run, within 1e-3 relative (spike 2: within 5e-5). It is checked twice: with one trial
  per chunk from W(0), and on the chunk's own increment in the sequential run (the weights just before and
  just after that chunk's own trial in pass 1), so the .26% to .68% that earlier sibling trials move a chunk
  does not enter. This ties the kit's rate to an independent computation: a law 7 times too fast or 1000 times
  too slow fails it.

The spike's prediction is restated from Phase 0 Step 1's full-field γ_j before Phase 2 runs: predicted
1 − d_j(end) = 1 − exp(−440 γ_j) for each chunk. Spike 1 puts the median between .005 and .05. A measured
median 1 − d_j that differs from the restated prediction by more than 10% relative, with controls (a) to (f)
passing, is a harness fault (U0 below), because the two measure the same quantity. Small departures are
expected from N3-sized learning on other lists' trials and from γ_j changing as W moves; 10% bounds both.

Seed 5 runs the full span. Phase 1 Step 5 measured one seed's full span at .78 h on qwent (`lab-m`; bound 1.21
h; hellmini .51 h; `span_cost_qwent.out`), below the 4 hours the rule names, so seeds 6 to 9 also run the full
span, and E1 and E1c apply on every seed. Recorded 2026-12-09 in the README, before any Phase 2 run.

### Outcomes (KG14 target), ordered; the first that applies is the outcome

The labels U0 to U4 are outcome names. They are unrelated to the kit records (K0 to K5, K49 to K57, and this RDR's K60). Each is a statement
about the kit's KG14-shaped field (calibrated gains, the off-set feedforward reading of RDR-094 discovery 13),
not about KG14 as printed, which RDR-094 discovery 12 shows is not the model KG14 simulated.

- U0, no outcome: any control (a) to (f) fails, or the end-of-span median misses its restated prediction by
  more than 10%. Fix the harness, never the model, and rerun.
- U1, reproduced on the kit's KG14-shaped field: E1 and E1c hold on every full-span seed, and E2, N1, N2 and
  N3 on every seed.
- U2, learns in KG14's direction, not to KG14's state in KG14's span: E1 holds on every full-span seed, E2,
  N1, N2 and N3 on every seed, and E1c fails. The record gives each chunk's d_j, its per-pass rate, and its
  rate shortfall factor: the rate E1c would need in 439 own presentations divided by the measured rate.
  Spike 1 puts the factor at 75 (4 items), 109 (3 items) and 177 (2 items), and 150 to 355 for 99%
  (099-research-9). U2 does not depend on OR-4: at input .1 the closure is still 12% to 17% (discovery 6).
  This is the predicted outcome.
- U3, a must-not fails. The record names which: U3s, selection (E2 after checkpoint 0, or N1); U3e, erasure
  (N2); U3l, learning outside the winner (N3), a property of the gate equation, not damage to selection.
  Each names the failing chunks and lists.
- U4, no learning: E2, N1, N2 and N3 hold, and some multi-item chunk on a full-span seed ends with d_j ≥ 1.

Every outcome other than U0 closes the KG14 learning question: no further KG14 learning runs, no run past
the span (Q2), and no change to α, to the input amplitude, to the gains or to the start. U2, U3 and U4 are
"not reproduced" for KG14's reported learning (U2 in part: the direction holds and the extent does not).
Phases 3 and 4 do not depend on the outcome and run after any of them. If a criterion has to change after
data are in, the record states the outcome under the old and the new criterion, and the change needs a
revision of this RDR.

### Pre-declared criteria and outcomes (G08 check)

Protocol. The Fig 13 field (6 chunks, chunk k connected to items 1 to k, W = M = .001), presented the 6-item
list per A.2 as `ListParseFigure13Test` runs it, rest between presentations (OR-1), dt 5e-5. Primary reading
top-down off; second reading on (OR-6). Phase 0 Step 2 runs one presentation with frozen weights and
accumulates, per chunk, the presentation-averaged eq 6 fixed point W*_k (the weights at which the
eq 6 rate integrated over the presentation is zero) and the rate toward it; from these it reports the
presentations needed to close 99% of the distance. d_k is defined as for KG14, against W*_k. Phase 3 then
runs 100 presentations with eqs 6 and 8 attached, under each reading, with a checkpoint (frozen weights, one
presentation) after every 10.

- GE1 must emerge: each multi-item chunk (k = 2 to 6) moves toward W*_k: d_k < 1 after 100 presentations.
  This is G08's "the winning layer 2/3 cells drive learning".
- GE2 must emerge: at every checkpoint the winner in window m (the 5 units after item m) is chunk m, for m = 1
  to 6, the order the frozen kit reproduces from Fig 13. This is G08's "different stored sequences ...
  activate different masking field list chunks", for the prefixes of the presented list.
- GN1 must not: a longer chunk wins an earlier window (a superset steal), or a shorter chunk a later one. The
  same count as GE2 read as misses, named by kind.
- GN2 must not: superset learning erases a subset chunk (T3 a46c908b): d_k never rises from one checkpoint to
  the next by more than 1e-6 absolute, for any k.
- Controls: (i) at the first checkpoint, before any learning, the top-down-off reading gives the winner
  order 1 to 6 that `ListParseFigure13Test` asserts (under the top-down-on reading the checkpoint-0 order is
  recorded and is the reference for GE2); (g) the 100-presentation run reproduces Phase 0 Step 2's estimated ΔW within 10% relative for
  every multi-item chunk (the estimate is first order in a change that small); (h) halving the step to 2.5e-5
  over one presentation keeps the winners and the accumulated rate within 1e-2 relative; (e) as above.

Under RDR-100 (decision 3, `docs/rdr/RDR-100-printed-equations-as-the-spec.md`) the Fig 13 winner order of GE2
and control (i), and Critical Assumption 1's figure-scale match (discovery 1), are reported, not scored. GE2
and GN1 keep their scored form, restated against checkpoint 0 by lamina-fs7.14.

Outcomes, ordered, under each reading of OR-6:

- GL0, no outcome: a control fails. Fix the harness and rerun.
- GL1, learns in G08's direction without harm: GE1, GE2, GN1 and GN2 hold. The record gives each chunk's
  presentations to 99%. Prediction: GL1, with every count above 1e5 (discovery 2), so that learning at G08's
  printed amplitudes, while correct in direction, is too slow to show in any run of the size KG14 reports.
- GL2, a must-not fails (GN1 or GN2, or GE2 after the first checkpoint), named by kind.
- GL3, no learning: GE2, GN1 and GN2 hold, and some multi-item chunk ends with d_k ≥ 1.

G08 prints no presentation count, so no count is scored. An earlier draft scored one against a bound of
1,000 presentations taken from KG14's span; that bound had no source in G08 and is dropped (099-research-5).
Any outcome closes the G08 learning question in this RDR on the same terms as the KG14 outcomes.

### Technical Design

#### The learning law

One component integrates both instars, since G08 eq 6 and KG14 eq 12 have the same form. A second integrates
G08's outstar, eq 8. Constants are description data, so the component never branches on a circuit.
`PLAIN_FP32` exists for control (d) and the Phase 4 absorption assertions, where an increment below half an
ulp must be dropped (carry item 3).

```text
InstarLaw(float a, float d, float h, Signal gate, int gateAt, int itemAt, SparseRows w, float[] wLo, Precision mode)
OutstarLaw(float a2, Signal gate, int gateAt, int yAt, int rows, int cols, float[] m, float[] mLo, Precision mode[, boolean itemMajor])
enum Precision { COMPENSATED, PLAIN_FP32 }   // COMPENSATED: Kahan add; PLAIN_FP32: hi += inc, lo stays 0
LearningLaw.update(lowerCur, upperCur, dt)
  gate on [c]+ (OR-7); sum over every item: total − x_i
  inc = dt*a*gate(C_j) * ((1 - W_ij) d x_i - h W_ij (Σ_k x_k - x_i))
```

Placement in the step: on the unstaged path, `AreaPair.step` runs phase A in both modules, then the laws,
then phase B and the swap. The laws read the current slabs, as phase B does, so the whole system, weights
included, takes one simultaneous explicit Euler step. They write `SparseRows.value` and the compensation
array in place, with no copy and no allocation in the step. With no law attached, `AreaPair.step` is
unchanged, and cARTWORD, LAMINART and the frozen LIST PARSE and KG14 runs stay bit-identical.

The staged path (K57) refuses a law at construction. Its phase A' recomputes sums from the next slabs to
solve equilibria, so a law there would need a ruling on whether A' reads the weights before or after the
update. No circuit in this RDR is staged, so the ruling is left to the first circuit that needs both.

Per-member weights (kit record K4) are still not built. A circuit with a law attached refuses a batch above 1,
because members of one learning stream cannot share weights that change. Learning trials are sequential
anyway: trial k+1 starts from trial k's weights. Checkpoints use batched, frozen copies.

#### Precision (Q1: compensated FP32 pair)

At both papers' printed scales the per-step increment is below FP32 resolution (discovery 4). Each slow
weight is therefore a compensated FP32 pair: the float the kernel reads (`SparseRows.value`, the "hi" float)
and a second float array of the same layout ("lo") that carries the rounding error. Each update is Kahan's
compensated add: y = inc − lo; t = hi + y; lo = (t − hi) − y; hi = t. The exact value is hi − lo. The kernel
reads hi only, which differs from it by |lo|, at most half an ulp of hi (2.0e-10 to 8.7e-9 in
`precision.out`). The checkpoint copy is float(hi − lo) (`InstarLaw.frozen`). The pair keeps the project rule
"State is FP32": it is two floats and float arithmetic. Its cost is one extra float per nonzero weight (705 in
the 205-chunk field, 2.8 KB) and a compensated add per weight per step (measured in K60).

Portability. The pair needs no 64-bit type, so it runs on back ends without one; the gate critique states
Metal has none (the Metal Shading Language specification was not read in this round). Compensation is lost
if a compiler rewrites (t − hi) − y as 0. Java evaluates float expressions strictly in IEEE 754 since Java 17
(JEP 306; inferred, not read in this round), and the Vector API is expected to follow the same rule
(inferred, not read). GPU fast-math modes may reassociate (inferred, not read). The SIMD (lamina-8k8) and GPU
(lamina-r5j) beads are deferred; they inherit two conditions from this RDR, written into kit record K60:
compile the compensated add without reassociation, and keep the test that a sub-half-ulp increment
accumulates.

Phase 4 found the "plain FP32 absorbs the increments" premise holds only where f2 stays small. On the P4 loop the kit's peak
f2 is 1.4e-5, the increments reach half an ulp of W = .001, and plain FP32 absorbs only part of the drift (50 reset
presentations: float W 1.0e-3 against the shadow's 1.1e-3).

Rejected alternatives: a double master copy (the earlier draft's recommendation; departs from "State is FP32"
and needs a 64-bit type on every back end), and applying a trial's accumulated change at trial end (changes
the integration scheme, so the step is no longer one simultaneous Euler step of the published system).

#### Kit record K60: the learning-law stage

- What: an optional stage: `AreaPair(lower, upper, projection, chain, LearningLaw[] laws)`, between phase A of
  both modules and phase B, running `InstarLaw` and `OutstarLaw` instances that read the current slabs and
  write their weight pairs in place. The staged path refuses a law. A circuit with a law refuses batch above 1
  until K4 is built.
- `Kg14Circuit(d, batch, Precision)` and `ListParseKitCircuit(d, batch, Precision)` attach eq 12 and eqs 6 and
  8; both have a `staged()` accessor (false); `Rows` shares `SparseRows.value`.
- Conditions for later back ends: the compensated add is compiled without reassociation, and the sub-half-ulp
  test stays.
- Bit-identity: with no law attached, cARTWORD, LAMINART and the frozen LIST PARSE and KG14 outputs are
  bit-identical to the step before the change (the cARTWORD tests check this, per the project rule).
- Cost: measured with JMH against the step before the change. No law attached, B/A: Cartword .982 to 1.035,
  Kg14 roleKernel .990 to 1.005, StagedStep .995 to 1.028, inside the unchanged oracle arm's .982 to 1.035
  (noise). Law, 205 chunks, batch 1: frozen 13,413 ns/step, eq 12 attached 14,057 ns, +643 ns, ratio 1.048
  (chas, `lab-m`, `k60.out`). No bar is set; the numbers are recorded as measured.
- T2 record `dyad_rdr/kit-K60-learning-law-stage` is written at Phase 1 Step 2, as RDR-094 and RDR-095 wrote
  theirs.

#### Kit record K63: the Euler rate check on the LIST PARSE layers, the gates and the learning laws

Added 2026-12-18, after this RDR closed (lamina-dm9, lamina-zdj). It is recorded here because it changes K60's
stage. `RateCheck` is the kit's optional Euler guard: with `-Dlamina.cortical.rateCheck=true` a step throws
`IllegalStateException` when its rate is not finite or when dt times the decay rate of the state it steps from
reaches 2. The pom sets the flag for every surefire run; production leaves it off. Until this record only
`Layer6`, `Layer4` and `Layer23` called it.

- What: `RateCheck` is public, and these now call it, each inside `if (RateCheck.ON)`: the four LIST PARSE
  populations (`PresentPosition`, `RankMap`, `PlanSelectionField`, `MotorPlanField`), `GateSet.update` (every
  habituative gate of cARTWORD, LIST PARSE and KG14), and `InstarLaw` and `OutstarLaw`. Each passes the decay
  rate of its own equation at the current state. `RankMap` widens the increment cap to its range, 1 plus its
  floor. A law checks every active tap before it writes any weight, and also requires a finite increment and
  finite resulting weight pair.
- What, K60's stage: `LearningLaw` gains `newCheckpoint()`, which returns null by default. `InstarLaw` and
  `OutstarLaw` return a checkpoint of both weight arrays. With the flag on, `AreaPair.step` saves every
  checkpoint before the law stage and restores them if a law or phase B throws, then rethrows. A rejected step
  therefore leaves the weights and both current slabs as they were. With the flag off no checkpoint is made.
- Bit-identity: `RateCheck.ON` is a `static final` read once, so with the flag off the added blocks are dead
  code. The remaining edits name the rate in a local before the Euler add and move the law stage and phase B
  into one private method; the arithmetic and its order are unchanged. The cARTWORD, LIST PARSE, LIST PARSE
  learning and KG14 digest tests pass with the flag off and with it on.
- Tests: `ListParsePopulationRateCheckTest` (7), `GateSetRateCheckTest` (7), `ListParseLearningRollbackTest`
  (2), and nine added cases in `InstarLawTest`, `OutstarLawTest` and `AreaPairLawStageTest`. They cover each
  population's decay rate, a rejection at the bound that leaves weights and gates unwritten, overflow of an
  increment or a result from finite inputs, and a rejected step followed by a retry at a smaller dt.
- Cost: JMH on the commit before the change (89061a7) and after it, on one host, alternating before and after
  twice, two forks each (hellmini, Apple M5 Pro, `lab-mac-m`; script `docs/laminart/bench/run-k63-cost.sh`,
  results `docs/laminart/bench/kit-costs/k63-*.json`). With the flag off, after over before: `Kg14StepBenchmark`
  at 205 chunks, batch 1, no law 4,738 over 4,728 ns and 4,698 over 4,731 ns (1.002, .993), eq 12 attached
  4,906 over 4,891 and 4,877 over 4,884 (1.003, .999); `CartwordStepBenchmark` kit arm, printed reading, batch 1,
  780 over 781 and 777 over 775 (.998, 1.003). `GateSetBenchmark` at 516 gates gave 2,172 and 2,286 after
  against 2,309 and 2,122 before; its two runs of the same tree differ by more than the trees do. With the flag
  on, the eq 12 step is 5,571 ns after and 4,931 before, +639 ns, ratio 1.130: the tap checks and the copy of
  705 weights and their compensation. No benchmark steps the LIST PARSE layers. No bar is set; the numbers are
  recorded as measured.
- Runs: the default build with the change, on chas under `lab-l`, ran 2,461 tests with 0 failures and 10 skipped.
  The slow gates are outside that build. The 13 slow-tagged classes that step the guarded code ran with the flag
  on and `-Dsurefire.excludedGroups=none`: 141 tests, 0 failures, 6 skipped. They are `ListParseClosedLoopTest`,
  `ListParseSelectivityTest`, `ListParseNormalizationProbeTest` and `Kg14SelectivityTest` (20 tests, on the
  branch at aacd2b6, whose main sources differ from develop's in comments only), and `RecallSpikeTest`, `ListRecallStudyTest`,
  `ResonantListModesTest`, `Kg14AtScaleTest`, `Kg14ScaleStudyTest`, `Kg14GainRefitTest`, `Kg14OutOfSampleTest`,
  `Kg14OracleTest` and `StoreSensitivityTest` (121 tests). No guard threw at a production dt.
- Limits, all with the flag on (lamina-yd4). The bound is the contraction limit of explicit Euler on
  `x' = -lambda x`. Between 1 and 2 a step passes the check and overshoots its equilibrium, so a weight or a
  gate can leave [0, 1] on a checked step: a weight at 1 with equilibrium 0 goes to -0.9 at dt times lambda of
  1.9. The check reads each state's own decay rate and no cross term, so a passing step is not shown stable as
  a system; the dt-halving tests remain the test of that. `GateSet`'s term for a gate driven by its own signal
  is exact only when the signal's lower bound is 0. The rollback copies every law's two weight arrays on each
  checked step. A law whose `newCheckpoint()` returns null is left out of the rollback. `cortical.pathway` now
  imports `cortical.layer.RateCheck` while `cortical.layer` imports `cortical.pathway`.
- Earlier statements this replaces: RDR-093 ("Two guards") and RDR-094 describe `RateCheck` as an increment
  bound called from the three role kernels; RDR-101's 2026-12-12 revision says the LIST PARSE layers do not call
  it; RDR-104 says nothing checks the linear gate's Euler factor. Each was true when written.
- T2 record `dyad_rdr/kit-K63-rate-check-on-listparse-gates-laws`.

### Existing Infrastructure Audit

| Proposed Component | Existing Module | Decision |
| --- | --- | --- |
| Instar and outstar laws on the kit | `dynamics.ListParseMaskingField` (eqs 6, 8), `dynamics.MaskingField` (eq 12) | Replace. Legacy stays as the step-for-step oracle until Phase 4 deletes it |
| Weight storage | `pathway.SparseRows.value` | Extend: written in place by the law; the compensation array sits beside it |
| Step | `module.AreaPair.step` | Extend: an optional law stage on the unstaged path (K60); the staged path refuses it |
| KG14 field and protocol | `cortical.kg14.Kg14Circuit`, `Kg14Description.seeded`, `Kg14Protocol`, `Kg14Readout` | Reuse; add a learning trial runner (OR-1, OR-2) and a checkpoint runner |
| Learning records and control (e) | new `cortical.learning.LearningRecords` (manifest, `verify`) | Add; the scorer calls `verify` before scoring |
| G08 Fig 13 field | `ListParseDescription.prefixes`, `ListParseKitCircuit`, `ListParseProtocol` | Reuse |
| Double reference | `docs/masking-field/kg14-probe/kg14.py` | Extend with eq 12 and the learning trial loop |

### Decision Rationale

KG14's unsupervised run is the only configuration with a stated learning outcome, and the kit already
selects exactly there from the paper's own start (lamina-8jf). So a learning result on that field is
attributable to learning alone. The G08 check costs minutes and settles Gap 2 at its source: the records say
the closed gate belongs to G08's printed amplitudes (discovery 2), and running G08's own start confirms or
refutes that. Running the kit's uniform full-connectivity fields again would test a configuration neither
paper uses (discovery 8).

## Alternatives Considered

### Alternative 1: Fix the uniform start on the G08 circuit by changing the gate or the inhibition

**Description**: Lower f2's half-point toward the kit's C, set the gate to 1 (research round 1's H3 test),
or reduce eq 5's inhibition gain.

**Pros**:

- Learning would move on the circuit the earlier experiments used.

**Cons**:

- Each is a change to a printed constant, chosen because it makes learning move. That is fitting.
- The kit's C is G08's own figure's C (discovery 2), so there is no kit error to correct.

**Reason for rejection**: contrary to this RDR's stance. A slow GL1 is the finding.

### Alternative 2: Reset gate (H6)

**Description**: Add KG14's supervised reset, which sets R_j = 0 when a chunk committed to one sequence is
selected by another (T3 2e256a4a).

**Pros**:

- KG14 says reset lets learning proceed without balanced weights.

**Cons**:

- It belongs to KG14's supervised mode. The unsupervised mode, whose outcome is the target, uses balanced
  weights and slow learning instead (T3 80a8f30b).
- It needs a teacher signal the target protocol does not have.

**Reason for rejection**: later, and only if a supervised-learning RDR is opened. Not part of the
unsupervised fidelity test.

### Alternative 3: Symmetric inhibition (H5)

**Description**: Replace the asymmetric masking coefficients K(1 + |K∩J|) with a symmetric form.

**Pros**:

- Tests whether the hand-set asymmetry carries selectivity.

**Cons**:

- Changes a printed equation. KG14 treats the asymmetry as a precondition for learning (T3 4b0569ec), so
  removing it tests a different model.

**Reason for rejection**: not a fidelity test. Not planned.

### Alternative 4: Remove the length-5 chunks (H7)

**Description**: Cap the G08 fields at length 4, as KG14 does.

**Pros**:

- Matches KG14's competitor set.

**Cons**:

- The target already uses KG14's 205-chunk field, which has no length-5 chunks. The G08 check uses G08's own
  6-chunk Fig 13 field. Neither run contains the fields H7 was about.

**Reason for rejection**: answered by the choice of configurations; nothing to run.

### Briefly Rejected

- KG14 at input .1 (discovery 6): breaks selection at the field of record, and restoring it needs refitting.
- Running past KG14's span until convergence: makes the span a parameter. The extrapolated count and the
  rate shortfall factor are recorded instead (Q2).
- Self-excitation off (H4): changes eq 5 or eq 6 of the papers; same reason as Alternative 3.

## Trade-offs

### Consequences

- The question gets an answer from print, whichever way it falls. U2 or a slow GL1 is a finding about the
  kit's fields at the papers' printed rates, recorded as such.
- The kit gains its first state that changes outside phase B, behind an optional stage (K60) that leaves
  existing circuits bit-identical.
- Slow weights carry a second float of compensation.
- The legacy classes can finally be deleted (Phase 4), removing the second copy of LIST PARSE's and KG14's
  equations.
- Learning streams run at batch 1 until K4 is built, which makes the KG14 span hours rather than minutes.

### Risks and Mitigations

- **Risk**: The CHOSEN gains, fitted with learning off, interact with learning in a way the paper's unknown
  gains would not.
  **Mitigation**: none within fidelity. Every outcome is stated for the kit's KG14-shaped field, as RDR-094
  states its selection result.
- **Risk**: The scorer reads an incomplete run and returns an outcome (RDR-098 post-mortem).
  **Mitigation**: control (e). The scorer lists the declared records and refuses while any is missing.
- **Risk**: A wrong learning rate passes as the predicted U2.
  **Mitigation**: controls (b) and (f), and the restated prediction mapped to U0.
- **Risk**: The full span costs more than estimated.
  **Mitigation**: the seed contingency is declared before any run, and Phase 1 Step 5 measures the cost
  before Phase 2.
- **Risk**: A later SIMD or GPU port compiles the compensated add with reassociation and loses learning
  silently.
  **Mitigation**: K60's conditions and the sub-half-ulp test.

### Failure Modes

- A law left attached to a batched circuit would share changing weights across members. The constructor
  refuses batch above 1 with a law attached.
- Plain FP32 weights fail silently: nothing moves and nothing errors. Control (d) runs this case on purpose,
  and a solver test asserts that a sub-half-ulp increment survives in the compensated pair.
- A wrong placement in the step, such as laws after the swap, would read next-step activities. The
  term-by-term test compares one step from a known state against a hand computation of eq 12.
- A law on a staged pair is refused at construction rather than run with an undefined weight read.

## Implementation Plan

### Prerequisites

- [x] Q1 (precision) answered: compensated FP32 pair.
- [ ] Critical Assumptions verified or accepted as stated.

### Minimum Viable Validation

Phase 2's seed-5 run of KG14 unsupervised learning on the production `Kg14Circuit` with the law attached:
440 passes, all controls passing, scored to an outcome U1 to U4 by the scorer.

### Phase 0: Records before code

#### Step 1: Extend the KG14 probe

Add eq 12 (in double, the printed all-items sum, OR-3) and the learning trial loop to `kg14.py`. Record, for
all 205 lists at trial 0: γ_j per chunk, the largest per-step |ΔW| against half an FP32 ulp, the largest
non-winner gate integral, and the count of steps where the printed all-items sum differs from the sum over the
chunk's own items. Restate the U2 prediction from these γ_j. Write to `docs/masking-field/rdr-099/`.

#### Step 2: G08 gate on its own start

On `ListParseKitCircuit` with `prefixes(6, published())`, frozen weights, the A.2 protocol of Fig 13 and
each OR-6 reading, accumulate per chunk the presentation-averaged fixed point W*_k and the eq 6 rate toward
it, and report the presentations needed to reach 99%. This is the G08 estimate; the outcome is final only
after Phase 3.

### Phase 1: The law on the kit

#### Step 1: Solver tests first

Using analytical fixed points with the gate and the activities pinned: eq 12 converges to x_i/Σx at
exponential rate α f Σx; eq 6 converges to d1 X_i/(d1 X_i + h1 Σ_{k≠i} X_k); eq 8 converges to Y_i. One step
from a known state equals a hand computation, term by term. A sub-half-ulp increment, repeated, accumulates
in the compensated pair and not in plain FP32.

#### Step 2: Build the laws and the stage (K60)

Build `InstarLaw`, `OutstarLaw`, the compensation arrays, the stage on the unstaged path, the staged-path
refusal and the batch refusal. Assert that `Kg14Circuit` and `ListParseKitCircuit` are unstaged. Gate:
cARTWORD, LAMINART and the frozen LIST PARSE and KG14 outputs are bit-identical with no law attached, and
`CorticalStructureTest` passes (every literal has its provenance). Run the K60 JMH benchmarks, record the
numbers here, and write the T2 kit record.

#### Step 3: The learning trial runner and the checkpoint runner

Build the runner for the KG14 protocol (OR-1, OR-2 with T_END, trial order ((k−1) mod 205) + 1, γ_j and
per-trial ΔW recorded per chunk) and the batched frozen checkpoint, and the G08 presentation runner (OR-1,
OR-6, checkpoints every 10). Unit tests on small fields: rest at every trial start, trial end at crossing + 5,
a no-crossing trial ends at T_END with no winner.

#### Step 4: Equivalence

G08 eqs 6 and 8 against `ListParseMaskingField`, one step from the same state, within 2 ulps or 1e-6. KG14
eq 12's term against `MaskingField`'s eq 12, the same way.

#### Step 5: Controls and the span cost

Controls (b), (c), (d) and (f) on seed 5, as tests that drive the production class through the Step 3
runner. Time 2 passes of the runner on `lab-m` and extrapolate to 440 passes; this measurement decides the
seed contingency, and it is recorded before Phase 2 starts.

### Phase 2: The KG14 learning run

Deferred 2026-12-09 by owner direction (RDR-100): Phases 2 and 3 are replaced by the KG14 learning capability
test in bead lamina-fs7.22. The text below is kept as the design of record for what was deferred.

#### Step 1: The scorer

Build the scorer with tests on synthetic records that reach each of U0 to U4 (and U3s, U3e, U3l) and refuse
on a missing record (control (e)).

#### Step 2: The runs

Run seed 5 for 440 passes, and seeds 6 to 9 per the declared contingency, under `lab-remote`. Score. Write
the outcome, every per-chunk record and the rate shortfall factors to `docs/masking-field/rdr-099/`.

### Phase 3: The G08 check

Run 100 presentations under each OR-6 reading with eqs 6 and 8 attached, with checkpoints every 10. Check
controls (g) and (h). Score GL0 to GL3 under each reading.

### Phase 4: Retire the legacy classes

Inventory (099-research-8; method counts per file, not parameterised cases):

- LIST PARSE tests with a legacy arm or a legacy class: `ListParseCircuitTest` 5, `ListParseClosedLoopTest` 8,
  `ListParseFigure13Test` 28, `ListParseMaskingFieldSolverTest` 19, `ListParseNormalizationProbeTest` 1,
  `ListParseSelectivityTest` 8, `ListParseExperimentSmokeTest` 3, `ListParseMotorMemorySolverTest` 5,
  `ListParseSerialRecallSolverTest` 7, and `ListParseSplitTest` 4. The RDR-094 split classifies these tests
  (84: 40 moved, 3 legacy-free, 41 legacy-only, 38 of those reading W or M).
- KG14-side legacy tests, outside that split: `GatedItemWorkingMemorySolverTest` 12, `MaskingFieldSolverTest`
  15, `MaskingFieldFig8Test` 3, `KitLegacyConstantsTest` 2, and `Kg14KitTest.store2AgreesWithGatedItemWorkingMemory`
  (1 of that class's 21).
- Helpers with no tests of their own: `ListParseSubject` (its `Impl` enum with the `LEGACY` arm, and the
  `WeightsUnchanged` extension used by `ListParseMaskingFieldSolverTest`, `ListParseClosedLoopTest` and
  `ListParseMotorMemorySolverTest`), `fidelity/Subjects`, `fidelity/ListParseMaskingFieldEq5`,
  `fidelity/MaskingFieldEq6`.
- Main code outside the five classes that names them, in javadoc: `ListParseSerialRecall` (its `Memory`
  interface, which `ListParseWorkingMemory` and the kit subject implement), `ListParseMotorMemory`,
  `cortical.listparse.ListParseParams`.
- Kit-versus-legacy one-step tests: `Kg14LearningEquivalenceTest`, `ListParseLearningEquivalenceTest` and
  `OneStepEquivalence`. They are deleted with the legacy classes, since their analytic anchors are
  `InstarLawTest` and `OutstarLawTest`. The legacy cross-check in `ListParseG08GateTest` is re-pointed at the
  analytical integrals or deleted.

Rules, one per kind of test:

- A test with `LEGACY` and `KIT` arms keeps the `KIT` arm. Where its only assertion was "kit equals legacy",
  it asserts instead the value the legacy arm produced at the deletion commit, written into the test with its
  provenance, or the analytical equilibrium where one exists.
- A legacy-only test that reads or integrates W or M is re-pointed at the kit circuit with the law attached,
  and asserts what it asserted before, except the assertions listed next.
- `WeightsUnchanged` retires with the frozen-weight premise. A test that needs frozen weights builds the kit
  circuit with no law, the bit-identical frozen path.
- `ListParseSplitTest` is deleted with the split it classifies.
- KG14-side legacy tests are re-pointed at `Kg14Circuit` (STORE 2, eqs 6 and 7) and at `InstarLaw` (eq 12).
  `MaskingFieldFig8Test` tests RDR-084's placeholder-gain field; each of its 3 tests is re-pointed or retired,
  and the reason is written in the implementation record below and in the class javadoc of
  `ListParseChunkFieldSolverTest` (the Phase 4 commit message did not carry it).
- The fidelity helpers are re-pointed at kit subjects. The main-code javadoc is edited to name the kit.

Assertions whose meaning changes under the compensated pair. They assert FP32 absorption, which the pair
removes from production state: `ListParseClosedLoopTest` line 176 (S4 loop, `sl.dW() == 0f`), line 186 (P4
loop, `pl.dW() == 0f`), line 465 (run3, "S4 float W unchanged" after 50 presentations), and
`ListParseFigure13Test.weightsUnmoved`, line 827 (`assertEquals(0f, worstFloat, 0f, "FP32 absorbs the
increments")`). They move to `Precision.PLAIN_FP32` on the kit circuit, where they still assert what they
asserted. New assertions beside them state that the production weights match the double shadow within 1e-3
relative. Line 466 (double shadow drift above 1e-4) then describes the production state as well and is kept.

Then delete `ListParseWorkingMemory`, `ListParseMaskingField`, `ListParseCircuit`, `GatedItemWorkingMemory`
and `MaskingField` in the same change. The project CLAUDE.md's `dynamics` row then describes deleted code;
editing CLAUDE.md is for the owner.

#### Implementation record (Phase 4, commit 749fa6c, reviewed 2026-12-10)

Method counts moved as inventoried: `MaskingFieldSolverTest` 15 to 10, `GatedItemWorkingMemorySolverTest` 12 to 7,
`ListParseMaskingFieldSolverTest` 19 to 12 (now `ListParseChunkFieldSolverTest`). The five legacy classes are deleted
and no source file names them. Ten tests were retired with no test of the same name on the kit. The reasons, which the
commit message did not give:

- `MaskingFieldFig8Test.ca6_figure8_atUnitGains`, `figure8_gate` and `ca6_sensitivities`. The legacy field ran at the
  RDR-084 placeholder gains E = F = L = H = 1. Figures 6 to 8 do not reproduce from the printed equations at any gains
  (`docs/masking-field/kg2014-fig6-8-replication.md`); the gate was already disabled for that reason and the
  sensitivities only printed. The primacy gradient is asserted on the kit by
  `Kg14StoreTwoTest.publishedConstantsArePurePrimacyToTwelve`. Two invariants of the first test are dropped and nothing
  asserts them now: a 1-chunk leads after item 1, and the race to threshold ends, both at unit gains.
- Seven `ListParseMaskingFieldSolverTest` tests. `signalFunctions`, `f1Singular`, `a0_odeFidelity` and `a0_options` are
  covered by `ListParseKitTest.a0EquationsTwoThreeAndFiveOnTheProductionClass` (with `a0SingleChunk` and
  `a0RejectsEachWrongReading`); `smallRegimeRelative` by `ListParseKitTest.smallRegimeRelative`; `feedbackSum` only
  through the A0 top-down variants (`a0PrefixFieldAtInitialWeights` and the `withTopDown(true)` variants);
  `learning_surroundAllItems` is moot, since all-items is the kit's only surround, and its value is asserted by
  `ListParseChunkFieldSolverTest.learning_byHand`. The f1 and f2 point values and the unrectified singularity at
  C^3 = -1e-18 are now covered only through the A0 oracle: no test asserts a point value or puts C at the singular value.

The same list is in the javadoc of `ListParseChunkFieldSolverTest`.

#### Outcomes under the kit's printed law (2026-12-10)

The kit differs from the legacy classes in three readings, named in the commit message: eq 6's competition sums over
every item as printed (legacy: the chunk's own items), the instar reads X, and the eq 12 off-surround sums over every
item outside J. Tests that pinned a legacy outcome were re-pinned at the kit's value, with the legacy value beside it.
The kit values differ, and several are not the selectivity the legacy runs showed:

- Open loop, P4 with W at W*: the winner is the first item's singleton at N = 2, the last item's singleton at N = 3,
  and a 3-item chunk at N = 4 (the prefix of the first two items at N = 3 is the n = 3 smoke field's answer). The legacy circuit answered the first item's singleton at every N >= 2.
- Closed loop, P4 with W at W*: the winners are unrelated to the list. At N = 2 the winner is the singleton of an item
  that is not in the list ([0,1] gives [2]); at N = 3 an absent item is swapped in ([0,1,2] gives [0,3,2]). The N = 4
  set-correct count of 24 is vacuous, since every size-4 chunk has the same item set. The legacy last-item recency
  assertion was retired; the open-loop primacy assertion at N = 2 and 3 replaces it.
- Bounds that changed. P4 loop peak f2 under 1e-5 became under 2e-5; measured 1.42e-5, with peak C 2.42e-7 (bound 3e-7). In
  `ListParseExperimentSmokeTest`, M moving by more than .9 became more than .8; measured .86 (M* and W*) and .93 (W*).
- P3 (smoke test, W uniform, loop open) at N = 2 went from 6 of 6 set-correct to 0 of 6.
- The pinned P4 and S5 counts come from rounding breaking a symmetric tie among the permutation chunks, not from a
  structural property: P4 set-correct is 0, 4, 10, 24 open and 0, 4, 11, 24 closed (legacy 0, 0, 24, 24 and 0, 0, 2, 24); S5
  N = 3 is 4 of 60 (legacy 0). The review found, at P4 N = 3, 10 size-3 and 14 size-4 winners with a margin of at least 31%
  to the best chunk of the other size, and the 10 became 17 when the chunk enumeration order was reversed. Which size
  wins is therefore rounding; the pins record one outcome.
- The P4 loop assertion that plain FP32 leaves float W unmoved (`pl.dW() == 0f`) was retired, not moved to
  `PLAIN_FP32`: see the Precision section. The S4 version moved and holds.
- The run3 reset check compared two runs of the same computation. It now runs a frozen circuit (no law) with memory
  reset between presentations and asserts peak f2 is the same on all 50, with a carried-over frozen run as the control.

Not done in Phase 4, filed as a follow-up bead: pin the closed-loop and smoke winner identities exactly; add structural
invariants beside the pinned tie counts; restore a scattered-chunk eq 6, 8 and 12 sweep against the independent
reference; restore the check that the working-memory subjects hold inert chunks at C = 0.

### Cost estimate

Measured in Phase 1 Step 5 (`span_cost_*.out`): a trial runs to its crossing (9.2 to 11.9 time units) plus
1,280 steps, 3,639 to 4,324 steps in all (mean 3,773). On qwent a trial is .0301 s (about 8.0 µs a step, law
included), a pass 6.17 s, a checkpoint 3.67 s. 440 passes and 23 checkpoints take 2,800 s, .78 h (hellmini .51
h; bound 1.21 h). Even if every trial ran to T_END (7,680 steps) it would be about 1.6 h. The double probe
runs about .4 s per trial. Phase 4 is code movement; its cost is the slow-tagged tests it touches.

### Day 2 Operations

| Resource | List | Info | Delete | Verify | Backup |
| --- | --- | --- | --- | --- | --- |
| `docs/masking-field/rdr-099/` records | In scope (git) | README with the declared criteria and outcome | N/A (git history) | Scorer reruns on the records | Git |
| Slow-tagged learning tests (span runs) | In scope (`slow` tag) | Test javadoc names the run that protects them | N/A | `./mvnw test -Dsurefire.excludedGroups=none`, by hand on `lab-remote` | N/A |
| Default-build learning tests (solver, equivalence, controls) | In scope | Test names | N/A | Default build | N/A |
| T2 `dyad_rdr/kit-K60-learning-law-stage` | In scope | The record | N/A | Phase 1 Step 2 | T2 |

The span runs are outside CI, as RDR-094's slow gates are. The RDR-094 post-mortem asks who reruns them, and
the answer is any change to the laws, the K60 stage or `Kg14Circuit` (stated in the test javadoc).

### New Dependencies

None.

## Test Plan

- **Scenario**: eq 12 with a pinned gate and pinned x — **Verify**: W converges to x_i/Σx at rate α f Σx.
- **Scenario**: eq 6 and eq 8 with pinned inputs — **Verify**: their analytical fixed points.
- **Scenario**: one step from a known state — **Verify**: equal to a hand computation of each term.
- **Scenario**: an increment below half an FP32 ulp, repeated 1e4 times — **Verify**: it accumulates in the
  compensated pair, and the plain FP32 path does not move.
- **Scenario**: existing circuits with no law — **Verify**: bit-identical outputs.
- **Scenario**: a law attached at batch 2, or to a staged pair — **Verify**: refused at construction.
- **Scenario**: trial runner on a small field — **Verify**: rest at every start, end at crossing + 5, no
  crossing ends at T_END with no winner.
- **Scenario**: kit against legacy, one step — **Verify**: within 2 ulps or 1e-6.
- **Scenario**: controls (b), (c), (d), (f) — **Verify**: as declared.
- **Scenario**: scorer on synthetic records — **Verify**: each of U0 to U4 and GL0 to GL3 reached by the case
  built for it; refusal on a missing record.
- **Scenario**: the seed-5 span — **Verify**: an outcome, with every per-chunk value recorded.

## Validation

### Testing Strategy

1. **Scenario**: Phase 2 seed 5.
   **Expected**: U2, per the restated prediction. Any outcome but U0 is a result; only U0 is a failure of
   the work.
2. **Scenario**: Phase 3.
   **Expected**: GL1 with every count above 1e5, under both readings of OR-6.

### Performance Expectations

The law stage adds 643 ns to a 13.4 µs step at 205 chunks, batch 1 (+4.8%, K60 JMH; 705 weights). Phase 1 Step
2 measured it with JMH and recorded the number in K60; the bit-identical gate covers circuits with no law.

## Finalization Gate

### Contradiction Check

The brief for this RDR named H2 and H3 (item activity scale) as leading leads. The records refute H2 as a kit
gap (discovery 1), and H3 is a property of G08's print (discovery 2). The design keeps both questions and
answers them by measurement on G08's own start, Phase 0 Step 2 and Phase 3. The compensated FP32 pair keeps
the project rule "State is FP32". No other contradiction found.

### Assumption Verification

Three of five are verified by records or the spikes. The CHOSEN-gains assumption is accepted and stated as a
limit, not verified as a reproduction. The trial-detail assumption is checked by Phase 0 Step 1.

#### API Verification

| API Call | Library | Verification |
| --- | --- | --- |
| `SparseRows.value` written in place, read by `WeightedSum` | lamina kit | Source Search |
| `AreaPair.step` unstaged and staged paths | lamina kit | Source Search |
| `ListParseDescription.prefixes` | lamina kit | Source Search |
| `Kg14Description.seeded`, `Kg14Params.T_END` | lamina kit | Source Search |

### Scope Verification

The Minimum Viable Validation is Phase 2's seed-5 run, in scope and scored by a tested scorer.

### Cross-Cutting Concerns

- **Versioning**: N/A
- **Build tool compatibility**: N/A
- **Licensing**: SPDX headers on new source files.
- **Deployment model**: N/A
- **IDE compatibility**: N/A
- **Incremental adoption**: the laws are an optional stage; existing circuits are unchanged.
- **Secret/credential lifecycle**: N/A
- **Memory management**: the compensation array is 4 bytes per nonzero weight (705 weights, 2.8 KB, at 205
  chunks).
- **Portability**: the compensated pair needs no 64-bit type; K60 carries the no-reassociation condition to
  the deferred SIMD and GPU beads.

### Proportionality

Phase 4 is mechanical and large in file count. It stays in this RDR (Q3). The full KG14 span's new
information is mostly that E2 and N1 to N3 hold over 90,200 trials, since the U2 rate is already arithmetic
from the spikes; the span costs hours on the lab hosts, which is proportionate.

## Decisions recorded

- Q1, precision for slow weights: a compensated FP32 pair (decided 2026-12-09). Not a double master.
- Q2, running past KG14's 90,000 trials after U2: no. The run stops at KG14's span, and the record gives the
  rate shortfall factor (decided 2026-12-09).
- Q3, Phase 4: stays in this RDR (decided 2026-12-09). The CLAUDE.md `dynamics` row edit after deletion is
  the owner's.
- The SIMD (lamina-8k8) and GPU (lamina-r5j) beads are deferred; K60 records what they inherit.

## Outcome of the capability work (lamina-fs7.22, lamina-63u)

This section records the capability test that replaced Phases 2 and 3 (see the 2026-12-09 revision line), and states the outcome under the old and the new criterion where a criterion changed after data, as the Outcomes section above requires. That section also closes the question with no change to alpha, the input or the start; the capability work changed alpha and the start, so this section is the revision that rule asks for. The files are under `docs/masking-field/rdr-099/capability/`, and its README indexes the rounds.

### The re-pose

The first capability test (9443e0a, seed 5) asked whether learning makes the field recognize better than W(0) does, on the bar the bead stated: exact pick no worse, and at least two of margin, order and noise better. W(0) already recognizes 205 of 205 lists, so exact pick and order sit at their ceilings before any learning. The bar was not met at the printed rate over 440 passes or at five analytic learned states (d from .5 to .01), because there was nothing to gain.

The test was then posed on a start that does not recognize: the structured field's weights redrawn uniform on [0, 2 m_j] (a7bb947), scored on the frozen weights with no teacher and no search. The bar, declared before the runs: recognized at least .99 with a Wilson lower bound of at least .95, order at least .99 on 500 sampled pairs, and noise at 20 and 30 percent within 3 and 5 points of the structured field's. For the calibrated-start rounds one more line was declared: learning must not lower noise at 20 or 30 percent below the start's by more than the half-width of the start's Wilson interval. That line is in the bead notes before the run and first in git with the results.

### The criterion change: the start

Under the random start no arm met the bar. Plain learning reached 80 of 205 recognized, and the supervised reset 10 of 205: 49 of the 120 four-item lists never found a chunk, because the chunks left untagged had weight sums of .48 to .78 against 1.4 to 2.0 for the winners and never crossed the selection level (a57a28b). The random start leaves dead chunks.

The start was changed to KG14's calibrated initial noise, eq 8 of section 6.2.3 (T3 70196649), drawn per chunk. The supervised paragraph (T3 99df0a53) is the passage that adds this noise to the initial weights; it takes its remaining parameters from unsupervised learning. Which of the print's two noise conditions the supervised run used is not printed, and the per-item, per-chunk draw (the unsupervised weaker condition, T3 80a8f30b) is a reading.

Correction note, 2026-12-25 (lamina-jy3): the draw is printed. KG14 section 6.2.6 (page_view: p. 12) says that with supervised reset a unique random value r_ij is made for each (i, j) pair, in place of a permuted vector for each cell size, with the remaining parameters as in the unsupervised case. No original text changed.

- Old start, outcome: not met. Best 80 of 205 (plain), 10 of 205 (supervised reset).
- New start, outcome: not met for the arms the print describes without the rule below: plain 48 of 205 (start 39), identity reset 120, reset plus fast commit 114. Met with the item-set rule, on seeds 5, 6 and 7: 205 of 205 recognized, order 1.000, noise within the bar, no chunk holding more than one list.

The bar's lines did not change; for the calibrated-start rounds one line was added, that learning must not lower noise robustness below the start's. The start changed, and then the learner (reset, fast commit, the rule). The ablation (e7a2b8b) then showed the pass does not depend on the start: with the learner held fixed, the random start U[0, 2 m_j] also passes on seeds 5, 6 and 7, so the criterion change of the start is not needed for the outcome. That arm's added line is read against the calibrated start's noise scores, the reference it was declared for; against the random start's own scores it fails at 30 percent, because a start that recognizes 5 to 7 lists counts as noise-stable under the score's definition.

### Ledger

Seed 5 unless stated; recognized lists of 205 on the frozen weights. Each round is one commit.

- Random start, instar at alpha 1.0, plain (a7bb947): 80 (5 before learning).
- Overlap match and reset, vigilance .75 (3841212): 62.
- Shape match and reset (3c3580f): 9 to 18.
- Commitment state (6dea6d7): overlap 80, shape 50.
- Fast commit, A = 1000, shape match (2dcbc0e): 61.
- Fixed point of eq 12, teacher-forced, a diagnostic and not a learning run (6cd1987): 205.
- Identity reset, random start (a57a28b): 10.
- Calibrated start, plain (1c50cc3): 48.
- Calibrated start, identity reset (1c50cc3): 120.
- Calibrated start, reset plus fast commit (a39d644): 114.
- Per-chunk captor diagnostic (68445cc): not a score; 7 of 201 tagged chunks hold a shorter list than their size.
- Item-set eligibility from the teacher's key (68445cc): 205 on seeds 5, 6 and 7.
- Item-set eligibility read from working memory (f141f78): 205 on seeds 5, 6 and 7.
- Ablation of that arm, one piece back to print at a time (e7a2b8b): printed alpha with fast commit 38, printed alpha without it 39, A = 0 at alpha 1.0 201 (38 passes), random start 205 on seeds 5, 6 and 7. Corrected (lamina-j3c): the printed-alpha arms held A = 1000, so alpha A was 1, not 1000; with alpha A held at 1000 the printed alpha gives 205 on seeds 5, 6 and 7, with the final code.

### Departures from print

Every item here is engineered under RDR-100: the print does not give it. Evidence is what the repo holds, and several rest on little.

- Alpha is the printed .001 (`Kg14Params.LEARNING_RATE`), and the harness default. The first rounds ran alpha 1.0, chosen as the best of a four-rate pilot (.03, .1, .3, 1.0) of 30 passes on the random start, plain eq 12, no search; with fast commit an uncommitted chunk learns at about alpha A until it commits. The ablation (e7a2b8b) took alpha 1.0 to be needed, because the printed-alpha arms stayed at the start's assignment (38 of 205 with fast commit, 39 without). That comparison was a confound (lamina-j3c): those arms held A = 1000 while alpha fell a thousandfold, so fast commit's rate alpha A fell from 1000 to 1. With alpha A held at 1000 (A = 1e6) the printed alpha meets the bar on seeds 5, 6 and 7 in 4 passes, with the scores of alpha 1.0 (`capability/calibrated-start/printed-rate/`). Alpha 1.0 is not needed; alpha between .001 and 1.0 was not run.

  Correction (2026-12-12): the ablation's conclusion that alpha 1.0 is needed does not hold. The printed-alpha arms of e7a2b8b also held fast commit's A at 1000, so the rate alpha A fell a thousandfold along with alpha. The correction is at the top of `docs/masking-field/rdr-099/capability/calibrated-start/ablation/README.md` (commit 4c217b9). The rerun with alpha A held at 1000 is `docs/masking-field/rdr-099/capability/calibrated-start/printed-rate/README.md` (commit d87068f): the bar is met on seeds 5, 6 and 7, each in 4 passes.
- Fast commit, alpha A = 1000. The rate alpha A is the quantity that matters, and 1000 is the smallest round number that moves an uncommitted winner more than .99 of the way to x / sum x in one trial at every list size (the one-trial table of 2dcbc0e, taken at alpha 1.0 with A of 0, 100, 300, 500, 1000); the harness holds it, so A = 1000 at alpha 1.0 and 1e6 at the printed alpha. KG14 does not print it; the discrete analogue (an uncommitted node learns at rate 1) is Fuzzy ART's (Carpenter, Grossberg and Rosen 1991). Needed for the bar as declared: without it, at alpha 1.0, the arm learns 201 of 205 in 38 passes against 5, recognized .980 against the .99 line, with a Wilson lower bound of .951 (e7a2b8b; not rerun on the code of lamina-nao).
- The identity reset's input form: a 0 or 1 mismatch input from the teacher, held for the trial. The print gives the reset as a rule (T3 e085cae0). The resets on 4-3-2-1 come out 12, 0, 0, 0 on the calibrated start; the print's 7, 3, 1, 1, 1 is a different shape, and the count excludes the chunks the rule shuts at the start.
- Signal exponent 8 for the reset's charge. The first observation: at exponent 2, chunk 40 held at c = .005 with a gate of .003 for 12 time units and neither crossed nor was shut. The exponent was also hiding a defect (lamina-ym2): the gates were charged through one arousal driven by the winner's mismatch, so every chunk active beside a mismatched winner was charged too (at exponent 2 the old form had 77 collateral gates and ended with 181 distinct winners for 205 lists; the exponent was hiding the same charge by making it small). The identity match now charges each gate from its own chunk's mismatch and has no orienting node. Swept after that on the 516-chunk field (n 6, seed 5, alpha 1.0, A = 1000, pass 1): exponent 2, 4, 8, 16, 32 give 514, 515, 516, 516, 516 of 516 lists held by their own tag. Eight is the smallest exponent on the plateau, whose limit is the printed threshold at .2. At exponent 2 the gates also shut committed siblings that were never going to win (3,080 gates above .01 a pass at 205 chunks with nothing left to search, 0 at exponents 4 and 8).
- Trial horizon 300. A three-point pilot of 150, 300 and 600 time units on the random start with A = 0 gave 80, 49 and 49 trials per pass with no winner; carried to the calibrated start unchanged.
- The orienting node, the reset gates and the commitment state, with their constants: psi = 1, tauA = 1/32, kappa = 100, lambda = 0, iota = 64, inputHalf = .005, the L1 normalization of x and the gate s = sum x / (sum x + u0) in MatchReset, and dk/dt = gamma f(c)(1 - k) with gamma = 1 and bias 0 in Commitment (fast commit's A(1 - k) depends on k). The form follows Boardman et al. 1997 eqs 13-14 in kind; the constants are engineered, and no sweep of them is recorded (the search rounds swept vigilance only). The MatchReset and Commitment class docs give each term. Two corrections (lamina-nao, lamina-ym2): the identity match has no orienting node, and each gate charges at kappa psi s mu_J h(c_J) from its own mismatch; and gamma = 1 was chosen for a winner's f(c) near .9, where it is near .5, so k was .92 and not .99 at a trial's end and a tagged chunk kept fast commit at about 80 alpha. The tag now completes the commitment (k = 1): the supervised tag is how this rule says a category is committed. The other half is a chunk without a tag: ART commits a node only when it resonates, so the charge a chunk drew in a trial that reset it is withdrawn at the trial's end (k = 0). Before that, a chunk reset in two sibling trials reached k near 1 untagged, had no fast commit left in the trial that tagged it, and kept the template a sibling trial wrote; at n = 7 (1,099 chunks, seed 5, pass 1) 29 tagged chunks held another order than their list and the field read 1,062 of 1,099 lists exactly, with k above .99 before the tagging trial for all 29 against a mean of .12 for the 1,063 that were ordered. With the withdrawal: 0 misordered, 1,099 of 1,099 (and at n = 6, gamma 3: 13 misordered and 509 of 516, then 0 and 516 of 516). The tag and k are now one state in the identity match: k = 1 if and only if the chunk holds a tag.
- Working-memory threshold .0025 for the eligibility read. Read from the trace: an absent item has x Z of exactly 0, the weakest present item .005786. Every threshold in (0, .0057] gives the same sets for all 205 lists, and .0025 lies inside. The evidence is the census, not a sweep of learning.
- The item-set eligibility rule: a list may be learned only by a chunk whose item set is the list's. The print gives no training-eligibility rule; the passage on same-length selection (T3 45b31381) is about selection. Evidence: with the identity reset the assigned chunk has the list's item set for 169 of 205 lists (168 with fast commit), against 204 for plain learning and 205 with the rule; the 7 chunks that hold a shorter list than their size win 82 lists, all 72 whose own chunk loses among them. The forbidden chunks are shut, not exactly inactive: the largest change of a forbidden chunk's weight in a trial is 6e-8 with the teacher's key, and 4.9e-4 with the working-memory read, which shuts them only from the end of the presentation.

### Scope

The pass is supervised: the teacher's identity drives the reset, and the plain arm without a teacher stays at 48 of 205. The item set is read from working memory at the end of the presentation, and the presentation's end is the presenter's event. The field is the kit's CHOSEN-gain, KG14-shaped field, not KG14 as printed (RDR-094 discovery 12, RDR-100). Seed 5 is the design seed: the diagnostic, the rule and every engineered value above were chosen with it in view, so seeds 6 and 7 are the confirmation, and they pass. Scoring is on the 205 training lists; no list is held out. The presentation order is fixed, in list-index order, and the seeds change the start draw only. The start is not needed: the random start with the rule reaches the same end state on seeds 5, 6 and 7 in 5 passes, with 0 captors, because one fast-commit trial overwrites a chunk's template (cosine to the exact template 1.0000) (e7a2b8b). The identity reset and the rule were held fixed in every ablation arm, so their necessity is not tested.

### What the work shows

The fixed point of the printed instar separates the orders: teacher-forced eq 12 from the random start gives 205 of 205 recognized, order 1.000, noise .972 to .975 at 20 percent and .827 to .845 at 30 percent for the two eq-12 iterations (6cd1987; the two variants that set W = x/X directly give .968). The limit is assignment, which chunk learns which list. Capture is a binding failure: a larger chunk can take a shorter list, and then wins that list and many of the longer lists that contain it (chunk 100, tagged 0-1-2, wins 9 of the 4-item lists containing those items). Eligibility read from working memory removes it: 205 of 205 tagged chunks match their tag in size and item set, and none is a captor. Learning counts as working here, supervised, with the rule recorded as a departure from print.

### Untested

Rates between the printed alpha and 1.0; other values of alpha A; the pass without the identity reset or without the rule; size-only eligibility; a list with a repeated item; eligibility read before the end of the presentation.

### The U0 to U4 ledger

No entry is scored by the scorer: Phases 2 and 3 are deferred, and no scorer was run on any record. The seed 5 span of the first capability test (440 passes at the printed rate, 90,200 trials, `capability/seed5-printed-rate/span-seed5.txt`) answers part of it. E1 holds (d_j below 1 for 200 of 200) and E1c fails (0 of 200 at d_j of .1 or less; median d_j .9698). Exact picks are 205 at all 23 checkpoints, all 90,200 trials are won by their own chunk, d_j never rises between checkpoints, and N3 is 7.7e-4 against the 1e-2 bound. The measured median 1 - d_j is .030234 against the restated .0302421, and controls (b), (c), (d) and (f) held on seed 5 at 91188e0. That is the pattern U2 names, on seed 5 only: seeds 6 to 9 were not run after learning, so U2 is not scored. U0, U1, U3 and U4 are not reached on seed 5 and not scored. The arms with search, reset, commitment or fast commit depart from eq 12 and are not entries of this ledger. The G08 ledger (GL0 to GL3) is untouched by this work and stays not scored.

## References

- Kazerounian & Grossberg 2014, Frontiers in Psychology 5:1053: eqs 1 to 13, sections 6.3, 7.1 to 7.3 (T3
  e4124405, 522fe8d5, 80a8f30b, 2955ac44, 2e256a4a, 96ff7e23, c7c8961f, 641e88a4, f12edaa7, 4b0569ec).
- Grossberg & Pearson 2008 (G08), Appendix A.2 to A.5, eqs 2 to 8, Figs 12 and 13 (T3 9841c6e5, 4d683652,
  dbdeedd2, f3e19480, 4d7c52bf, a46c908b, bb1a8ece).
- Cohen & Grossberg 1987 (T3 c5913c6e, 036e79ed).
- T2 `dyad_rdr/fs7-research-1-list-chunk-learning`, `fs7-research-2-list-chunk-learning`,
  `laminart-reproduction-status`, `099-research-1` to `099-research-9`, `099-gate-critique-2026-12-09-r1`.
- `docs/masking-field/listparse-selectivity.md`, `listparse-2008-port.md`, `kg14-probe/`,
  `kg14-out-of-sample/summary.txt`, `rdr-099/spike_eq12_scale.py` and `.out`,
  `rdr-099/spike_rate_dt_kahan.py` and `.out`.
- `src/main/java/com/hellblazer/lamina/cortical/listparse/`, `cortical/kg14/`, `cortical/pathway/WeightedSum.java`,
  `SparseRows.java`, `cortical/module/AreaPair.java`, `dynamics/ListParseMaskingField.java`,
  `dynamics/MaskingField.java`.
- Tests: `ListParseFigure13Test`, `ListParseSelectivityTest`, `ListParseClosedLoopTest`, and the Phase 4
  inventory.
- RDR-093, RDR-094 (discoveries 12 and 13) and RDR-098 post-mortems; project CLAUDE.md, "Kit changes".

## Revision History

- 2026-12-09: Gate round 1 — PASSED (0 Critical, 7 Significant, 0 ship-blocker(s)); blob `10256dc9d5c7`; critique `dyad_rdr/099-gate-critique-2026-12-09-r1`.
- 2026-12-09: Fixes for gate round 1 S1 to S7 and the observations, with the decisions on Q1 to Q3; research `099-research-5` to `099-research-9`.
- 2026-12-09: Phase 1 review (lamina-fs7.11). Wording matched to reviewed code: K60 API and JMH numbers; exact value hi − lo and the corrected precision figures (discoveries 4 and 5, Precision); plain-FP32 mode; Phase 4 inventory and weightsUnmoved; controls (c), (d), (f); measured cost and the seed contingency (full span on seeds 6 to 9); OR-3 to the printed all-items sum; OR-7; CHOSEN limit (O4a). No criterion or outcome changed.
- 2026-12-09: owner redirected the work to capabilities (RDR-100). Phases 2 and 3 (the outcome ledger and the G08 check) are deferred; the KG14 learning capability test in bead lamina-fs7.22 replaces them. Phase 4 stands.
- 2026-12-10: Phase 4 review (lamina-fs7.20, lamina-fs7.21). Wording matched to reviewed code: the reasons for the ten retired tests, the outcomes under the kit's printed all-items law (open- and closed-loop W*, the 2e-5 and .8 bounds, P3 N = 2, the tie-break counts), and the plain-FP32 absorption finding in Precision. No criterion or outcome of the pre-declared KG14 or G08 records changed.
- 2026-12-10: Outcome of the capability work (lamina-fs7.22, lamina-63u). The start criterion changed from U[0, 2 m_j] to KG14 eq 8 after data; the outcome under both starts, the round ledger, the departures from print, the scope and the untested cases are in the new section. The pre-declared U0 to U4 and GL0 to GL3 records are unchanged; U2 is read on seed 5 only and not scored.
- 2026-12-10: round-2 critique fixes (orienting-node, reset-gate and commitment constants named as engineered; fast-commit source named as Fuzzy ART; capture wording, fixed-point noise range, start-contribution inference, bar wording). Closed as implemented, supervised, with the departures recorded; post-mortem docs/rdr/post-mortem/099-list-chunk-learning-from-naive-weights-on-the-kit.md.
- 2026-12-10: ablation outcome recorded (e7a2b8b, lamina-0la): alpha 1.0 and fast commit needed; the calibrated start not needed, the random start passing with its added line read against the calibrated start's scores. Ledger row, the two departure lines, Scope and Untested amended.

  Correction (2026-12-12): the alpha half of this outcome does not hold. Alpha 1.0 is not needed: with fast commit's rate alpha A held at 1000, the printed alpha meets the bar on seeds 5, 6 and 7 (`docs/masking-field/rdr-099/capability/calibrated-start/printed-rate/README.md`, commit d87068f; the ablation README's correction, commit 4c217b9). The fast-commit arm (A = 0 reaching 201 of 205) was measured on the code before lamina-nao and lamina-ym2 and has not been rerun.
- 2026-12-12: three defects of the search and the learner corrected (lamina-nao, lamina-ym2, lamina-j3c). The tag completes the commitment and a chunk without a tag holds none; each identity reset gate is charged by its own chunk's mismatch and the identity match has no orienting node; the alpha 1.0 finding of the ablation was a confound, since alpha A fell with alpha, and the printed alpha meets the bar. The departures list (alpha, fast commit, signal exponent, commitment constants), the ledger row for the ablation and the Untested list amended; the constants of the exponent and of gamma are unchanged.
- 2026-12-12: revision (lamina-nao, lamina-v2l). With the three corrections above, the learned arm trained at the field size reads exact at 516 and 1,099 chunks: n = 6 2,580 of 2,580 scored lists (2,491 before) and n = 7 3,795 of 3,795 (2,913 at 6 passes and 2,902 at pass 18 before), every list of the field exact on all five draws, settled in 4 passes, at the printed alpha with alpha A held at 1000 (d990be9, `docs/masking-field/kg14-scale-learned/README.md`). Scope above stays as written: it states the 205-chunk capability test on seeds 5 to 7; the larger sizes are a later study, and n = 8 and 9 have not been run on the fixed learner. The order confusion that study found before the fix came from the commitment (gamma 1 left k about .92 at tag time), not from a missing positional code in the chunk. The Phase 4 notes that say the project CLAUDE.md's `dynamics` row is edited after deletion are done: the last three `dynamics` classes were deleted (ee6193f) and the row is removed. Earlier text is not rewritten.
- 2026-12-12: correction notes on the alpha claims (the 2026-12-10 ablation entry, the departure line for alpha, and the post-mortem), lamina-nao; no original text changed.
- 2026-12-18: kit record K63 added after close (lamina-dm9, lamina-zdj): the Euler rate check on the LIST PARSE layers, the gates and the learning laws, and the rollback of a rejected checked step in the K60 stage. No criterion or outcome of this RDR changed.
