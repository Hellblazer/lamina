---
title: "List-chunk learning from naive weights on the laminar kit"
id: RDR-099
type: Architecture
status: draft
priority: medium
author: Hal Hildebrand
reviewed-by: self
created: 2026-12-09
accepted_date:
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

This repository's laminar kit (RDR-093) runs two masking fields with their weights frozen. One is LIST PARSE
(Grossberg & Pearson 2008, "G08" below, eqs 2 to 5). The other is the field of Kazerounian & Grossberg 2014
("KG14", eqs 1 to 10), which carries four calibrated gains (RDR-094). Both papers say their fields learn
list chunks from naive weights, meaning weights set before any learning and carrying no knowledge of any
list. G08's instar law is its eq 6; KG14's is its eq 12. When this repository turned learning on in the
legacy LIST PARSE classes, the result was poor
(`docs/masking-field/listparse-selectivity.md`, sections "Eq (6) at the Fig 13 amplitudes" and
"Repeated presentation, naive weights"). Learning barely moves. It does not move at all in FP32 (32-bit
floating point, the kit's state type). When repeated presentation finally turns it on, the chunk that wins is
a wrong superset, meaning a longer chunk that contains the list.

This RDR asks a fidelity question, not a fitting question. If the kit is started and driven as the papers
start and drive it, does it learn list chunks? It does not ask which parameters would make it learn. Every
lead below changes how the circuit is started, driven or stored. None changes an equation, a printed
constant or a calibrated gain. If the kit, started and driven as printed, does not learn as the papers
report, that result is recorded and the effort stops. It does not open a search over parameters (the lesson
of RDR-096 to RDR-098, Relationship to Prior RDRs).

### Enumerated gaps to close

#### Gap 1: The kit's naive start is neither paper's start

The selectivity and closed-loop experiments started every chunk at W = .001 over full connectivity. In that
setup each of 15 to 325 chunks is wired to every item of its set, and all sets of a given size are present.
G08 starts at the same .001 but over restricted wiring. In its learning simulation each chunk is connected
to a different-sized subset of the items, the first 1, 2, 3 or 4 (T3 dbdeedd2, f3e19480). KG14 never starts
unsupervised learning from a uniform value. It starts from balanced weights,
W_iJ = (1/|J|)(1 − p_|J|) + r_iJ p_|J|. These sum to 1 over each chunk's items and carry a small fluctuation
r that is the same, permuted, across the chunks of an item set (eq 8; T3 80a8f30b, 96ff7e23). The paper says
this start, together with slow learning, is what lets every sequence get its own chunk. It also warns that a
noisy start can let the first winner capture the field (T3 c7c8961f). So the kit's learning record comes
from a start that neither paper uses.

#### Gap 2: Learning does not move at the activity levels of the G08 circuit

On the G08 circuit with uniform W, each list's own chunk peaks at C = 3e-8 to 1.7e-7. G08's learning gate
f2(C) = C^3/((1e-5)^3 + C^3) (G08 eq 7, T3 4d683652) then sits at 3e-8 to 5e-6. The eq 6 rate, accumulated
along the production trajectory, needs at least 3.1e5 presentations of a list to bring its own chunk 99% of
the way to its fixed point (`ListParseSelectivityTest.eq6ConvergenceTime`). The open question is whether
this is a property of the kit or of G08's printed equations.

#### Gap 3: FP32 absorbs the increments

At W = .001 an FP32 weight cannot register a change smaller than about 6e-11, half the spacing between
adjacent floats near .001. Every per-step increment of eq 6 on the G08 circuit is smaller than that, so the
production weights do not move while a double-precision shadow does
(`listparse-selectivity.md`, "Repeated presentation"). Whether the papers' own scale removes the problem,
and what precision the design needs, is open.

#### Gap 4: When learning does move, a wrong superset wins

With the top-down loop closed (the G08 eq 3 term, from chunks back to layer 6) and the working memory
carried over between presentations, P4 presents the list [0,1,2] again and again. Peak C takes off between
presentations 210 and 250. The chunk that takes off is [0,1,2,3], whose item 3 was never presented, and the
list's own chunk is driven to C = −.476. Item 3 grows from a seed that the uniform top-down weights M write
into layer 6 on every presentation. The empty item's zero state is a saddle at the printed constants, an
unstable equilibrium that a small seed leaves (the "phantom item", same document). G08 omits the top-down term in every simulation (A.3). Neither paper says
it carries working memory over between trials. So this failure comes from a configuration that neither
paper runs.

#### Gap 5: The kit has no learning law, and the legacy classes stay until it does

RDR-094 froze learning on the kit (kit record K4). G08 eqs 6 and 8 still run only in the legacy classes
`ListParseMaskingField` and `ListParseCircuit`, and KG14 eq 12 only in the legacy `MaskingField`. 38
legacy-only tests read, move or integrate W or M (RDR-094 post-mortem addendum, 2026-12-09). The legacy
classes `ListParseWorkingMemory`, `ListParseMaskingField`, `ListParseCircuit`, `GatedItemWorkingMemory` and
`MaskingField` stay as oracles until those tests move to the kit (bead lamina-fs7 notes).

## Relationship to Prior RDRs

Searched dyad `docs/rdr` and its post-mortems for masking field, LIST PARSE, learning, instar, KG14 and list
chunk. Also read T2 `dyad_rdr/laminart-reproduction-status`.

| Prior RDR | Relationship | What it means for this one |
| --- | --- | --- |
| RDR-093 (laminar cortical module) | Origin | Built the kit and its two-phase explicit Euler step. Its record K4 (per-member weights) and the "learning laws are a different kind of state" ruling are why learning was left out. This RDR adds the first learning law to the kit. |
| RDR-094 (LIST PARSE on the kit, selectivity at scale) | Origin | Put G08 eqs 2, 3 and 5 and the KG14 field on the kit, learning frozen. Chose KG14's gains E, F, L and H by a pre-declared calibration with learning off. The 205-chunk exact selection was then confirmed on fresh weight draws (seeds 5 to 9, 1025 of 1025; lamina-8jf). Its rationale for freezing learning ("its term kinds would be designed before that round") no longer holds, because the theory round is now done (T2 `fs7-research-1`, `fs7-research-2`). Its post-mortem lesson "for every gate, say whether its data was used to choose the design" applies to the gains here. |
| RDR-095 (LAMINART on the kit) | Adjacent | Shares the kit. Its scope table gives learning laws to neither RDR. This RDR's change to the kit is one new component in `AreaPair`'s step, behind a switch, and it leaves cARTWORD and LAMINART bit-identical (Phase 1). |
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
repository's own records and a spike, and finds that H2 has already been answered (Key Discoveries 1 and 2).

### Technical Environment

- Java 25, Maven, JUnit 5. The kit is `com.hellblazer.lamina.cortical`. Kit state is FP32 (project
  CLAUDE.md, "State is FP32").
- `cortical.listparse.ListParseKitCircuit` (G08 eqs 2, 3, 5; dt 5e-5) and `cortical.kg14.Kg14Circuit`
  (KG14 eqs 2, 3, 6, 7; dt 2^-8, gains `Kg14Params.CHOSEN`). Weights live in `pathway.SparseRows.value`,
  the float array `WeightedSum` reads in phase A of the step. Phase A computes the sums every layer needs;
  phase B updates the layers.
- Legacy learning: `dynamics.ListParseMaskingField` (eqs 6 and 8; a1 = d1 = 1, h1 = 2, a2 = 1, initial W =
  M = .001) and `dynamics.MaskingField` (eq 12, off by default).
- KG14 double-precision probe: `docs/masking-field/kg14-probe/kg14.py` (Python, numpy, explicit Euler in
  double at a dyadic step, learning off).

## Research Findings

### Investigation

- T3 `knowledge__art-papers`, read through the two research rounds and rechecked for this RDR. KG14 eq 12
  and 13 (e4124405), the trial protocol (522fe8d5), the unsupervised conditions (80a8f30b), the presentation
  counts (2955ac44) and reset and R_j (2e256a4a). G08 eqs 6 and 7 (4d683652), constants and initial weights
  (dbdeedd2), the Fig 13 caption (f3e19480), the Normalization Rule (bb1a8ece). CG87 on superset masking
  (c5913c6e).
- Repository records: `docs/masking-field/listparse-selectivity.md`, `listparse-2008-port.md`,
  `ListParseFigure13Test` (its disabled tests' reasons), `ListParseSelectivityTest.eq6ConvergenceTime`,
  `docs/masking-field/kg14-probe/`, `kg14-out-of-sample/summary.txt`, and the RDR-093, RDR-094 and RDR-098
  post-mortems.
- Code: `ListParseKitCircuit`, `ListParseDescription` (`of`, `prefixes`), `ListParseParams`, `Kg14Circuit`,
  `Kg14Description`, `Kg14Params`, `WeightedSum`, `SparseRows`, the legacy `ListParseMaskingField` and
  `MaskingField`.
- Spike, 2026-12-09: `docs/masking-field/rdr-099/spike_eq12_scale.py` and its output
  `spike_eq12_scale.out`. It uses the KG14 probe's equations in double, explicit Euler at dt 2^-8, gains
  CHOSEN, the off-set feedforward reading, weight draw seed 5, and the five lists [0], [0,1], [2,0,1],
  [0,1,2,3] and [3,1,4,2]. Each trial runs to the first c > .2 and then 5 more time units, per KG14's
  protocol. Learning stays off. The spike measures what eq 12 would do along that trajectory.

#### Dependency Source Verification

| Dependency | Source Searched? | Key Findings |
| --- | --- | --- |
| KG14 eq 12 and 13 | Yes (T3 e4124405) | dW_ij/dt = α f(c_j)[(1 − W_ij) x_i − W_ij Σ_{k≠i} x_k], α = .001, gate f(c) = c²/(c² + .75²). Fixed point: the time average of x_i/Σ_k x_k while f(c_j) > 0. Learning happens only while a chunk is selected (522fe8d5). |
| KG14 protocol | Yes (T3 522fe8d5, 2955ac44, 80a8f30b) | Trial k presents sequence ((k−1) mod 205) + 1. Pulses and gaps are .75 units. A trial ends 5 units after a chunk wins. Unsupervised runs use balanced weights, slow learning, 5 items and 205 chunks of lengths 1 to 4. Counts: by trial 90,000 each sequence had been presented 442 times. The listed counts are not consistent with one another (54,000 trials cannot give 298 presentations of each of 205 sequences). No convergence trial is stated. |
| G08 eqs 6, 7, 8 | Yes (T3 4d683652, dbdeedd2) | Eq 6: a1 f2(C_j)[(1 − W_ij) d1 X_i − h1 W_ij Σ_{k≠i} X_k], with a1 = d1 = 1 and h1 = 2. Eq 7: f2 has half-point 1e-5. Eq 8: dM_ji/dt = a2 f2(C_j)[Y_i − M_ji]. a2 was not retrieved; the legacy class assumes 1. Initial W = .001 over restricted wiring. No learning result is in T3. |
| `SparseRows` | Yes | `value` is a plain float[] that `WeightedSum` reads in phase A, so a learning law can write it in place with no copy. |

### Key Discoveries

1. The kit's item activity is at each paper's printed scale, not below it (Documented, from repository
   records). On G08's circuit, X is .09 to .10 and matches G08 Fig 12a; Y matches Fig 12b to .018
   (`ListParseFigure13Test`, winner-magnitude reason; `listparse-2008-port.md`). On KG14's circuit, x1 is
   .0058, matching Fig 6A (`check-fig6a.out`). The Normalization Rule (T3 bb1a8ece) bounds total
   working-memory activity to a maximum roughly independent of list length. Neither circuit exceeds it. The rule sets no floor,
   and neither paper gives an absolute scale for its learning runs. Research round 2 inferred that C ≈ 1e-7 needs X near 1e-5. That inference
   left out the masking inhibition and does not hold (discovery 2). H2, read as a kit gap, is refuted.
2. C ≈ 1e-7 is G08's own published scale, and it is set by eq 4's cubic, not by X (Documented). The axis of
   G08 Fig 13 is in units of 1e-7. The figure's winners plateau at 1.16e-7 to 1.38e-7, and the kit's sit 25%
   to 35% below them (`ListParseFigure13Test`). If the figure's own window-1 state is put into printed eq 5,
   the inhibition is 3.2 to 3.7 times the excitation, and C scales as the cube root of the drive (same
   source). The mechanism is the masking inhibition. Its signal f1 has half-point 1e-6, so it grows as C³
   and holds every chunk where it balances the drive. At the figure's own C, G08's learning gate is
   f2 = (1.38e-7/1e-5)³ ≈ 2.6e-6. So H3 describes G08's print and is not a kit defect: the printed gate's
   half-point sits about 70 times above the activity the printed model, and its figure, show.
3. On KG14's circuit the gate is open, and the rate is the limit (Verified, spike). Every one of the five
   lists picks its exact chunk, at c ≈ .73 with f(c) ≈ .49. On the trial of a chunk's own list, the gate
   integral ∫ α f(c_j) Σ_k x_k dt is 1.3e-5 (one item), 3.0e-5 (two), 4.8e-5 (three) and 7.0e-5 (four). This
   integral is the fraction of the remaining distance to the fixed point that one trial closes, because x
   stays frozen while the gate is open. Over the 439 presentations of each list in 90,000 trials (the paper says 442), a chunk of
   2, 3 or 4 items closes 1.3%, 2.1% or 3.0% of its distance (1 − exp(−439 × integral)). Reaching 99% takes
   6.6e4 to 1.6e5 presentations of the chunk's own list. The largest non-winner gate integral on any trial
   is at most .08% of the winner's. Under the printed α and the Fig 6A-matched x scale, eq 12 learns in the
   right chunk and in the right direction, but moves the weights only a few percent in the span Fig 11
   reports. This is an estimate from single trials; Phase 2 measures it.
4. FP32 cannot hold KG14's increments either (Verified, spike). The winner's largest per-step |ΔW| at dt
   2^-8 is 7.0e-10 to 1.5e-9. Half an FP32 ulp at its weights (.20 to .57; an ulp is the gap between adjacent
   floats) is 7.5e-9 to 1.5e-8, so each increment is 5% to 10% of half an ulp. Round-to-nearest drops every
   one of them, and FP32 weights never move. Per trial the increments add up to 0.9e-6 to 1.8e-6, which is
   30 to 120 ulps. G08's increments on .001 are below 6e-11, half an ulp there (discovery 2, Gap 3). The
   papers' own scale therefore does not remove the precision problem. At each paper's printed α, activity
   and step, the per-step increment is below FP32 resolution.
5. KG14's other printed input amplitude cannot be used without refitting (Verified, spike). Eq 2 on p. 9
   gives the input as .01; p. 10 gives .1, which RDR-094 measure 4 called a misprint. With input .1 and the
   CHOSEN gains, 4-item lists pick a 3-item chunk at t = 3.85, before the fourth item arrives. Raising x by
   10 would raise eq 12's rate about 10 times, but it breaks selection, and the gains would have to be
   recalibrated to restore it. That is fitting. The design keeps .01.
6. The wrong superset of Gap 4 needs the closed loop and carry-over (Documented). In "reset" runs (working
   memory and chunks zeroed between presentations), peak C and f2 stay constant over 50 presentations, and
   no takeoff occurs (`listparse-selectivity.md`, repeated-presentation table). The phantom item that drives
   the takeoff is written by uniform M through eq 3's top-down term, which G08 never turns on.
7. A paper's naive weights determine which runs are its configuration (Documented). G08's start is .001 over
   restricted wiring. In the kit that is `ListParseDescription.prefixes` (chunk k connected to items 0..k,
   the Fig 13 field). KG14's start is `Kg14Description.seeded`, one simplex vector r per list size, permuted
   over each item set (eq 8 unsupervised; T3 80a8f30b). The kit's S4, P4 and S5 fields at uniform .001 are
   neither, so their results are records of a configuration outside the papers.
8. No printed figure gives learned weights to match (Documented). KG14 Figs 11 and 12 show bars against
   "ground truth" with no numeric axis in T3. G08 gives no learning result. The quantitative anchors
   available are the analytical fixed points: eq 12's x_i/Σ_k x_k, eq 6's d1 X_i/(d1 X_i + h1 Σ_{k≠i} X_k)
   and eq 8's M_ji = Y_i.

### Critical Assumptions

- [x] The kit's item activity is at each paper's printed scale — **Status**: Verified (discovery 1) —
  **Method**: Spike (existing figure-matched tests and probe output)
- [x] At G08's figure amplitudes the eq 6 gate is closed — **Status**: Verified (discovery 2;
  `eq6ConvergenceTime` on P4; on the Fig 13 field by Phase 0 Step 2) — **Method**: Spike
- [x] FP32 alone cannot integrate eq 12 at KG14's printed scale — **Status**: Verified (discovery 4) —
  **Method**: Spike
- [ ] The CHOSEN gains, calibrated with learning off, are the KG14 field the learning run should use —
  **Status**: Unverified as a reproduction, accepted as the field of record. RDR-094 chose them for exact
  selection with frozen weights, and lamina-8jf confirmed them out of sample. No learning data was used to
  choose them, so a learning result is not in-sample for them. — **Method**: Source Search (RDR-094 records)
- [ ] KG14's unstated trial details (rest between trials, the crossing rule, eq 12's sum over the chunk's own
  items) do not decide the outcome — **Status**: Unverified — **Method**: Spike. Phase 0 Step 1 measures the
  own-items and all-items sums along every trial, and they agree whenever the exact chunk wins.

## Proposed Solution

### Approach

Test learning in the one configuration where a paper states an outcome, and check the other paper's printed
learning claim on its own wiring.

1. The target is KG14's unsupervised learning on `Kg14Circuit`: 5 items, 205 chunks (every ordered list of 1
   to 4 items), balanced start (eq 8, one r per size, out-of-sample seeds 5 to 9), α = .001, R_j = 1, gate
   f(c_j), and trial k presenting list ((k−1) mod 205) + 1. Each trial ends 5 units after the first step end
   at which some c exceeds .2, and every trial starts from rest. The span is 440 passes of 205 trials
   (90,200 trials), which covers KG14's last stated count of 90,000. KG14 states an outcome for this
   configuration, that every sequence up to length 4 gets its own chunk whose weights become parallel to
   the normalised working-memory pattern (T3 80a8f30b, 522fe8d5). It is the only configuration either paper
   reports learning results for.
2. G08's claim is checked on its own start: the Fig 13 field (`prefixes`, 6 items, W = M = .001), top-down
   off, the A.2 protocol (each item an input of .1 for 1 time unit, items 5 units apart), rest between presentations. Its gate is measured along the production trajectory,
   and a short learning run confirms the estimate. Discovery 2 predicts that G08's printed model does not
   learn at its printed amplitudes. If so, the result is recorded as "not reproduced from print", and f2,
   W(0) and the gains stay as printed.
3. Weights are stored so that the increments the equations produce are not lost. Discovery 4 shows FP32
   alone loses all of them at both papers' scales. The design keeps the float array the kernels read and
   adds a higher-precision master for the slow weights (Technical Design, Precision). This is a storage
   choice. It changes no equation.
4. Gap 4 is answered by the protocol: the target runs use neither paper's closed loop nor carry-over. The
   pre-declared criteria then test, in the papers' own protocol, whether a superset wins or erases a subset.
5. Once the law is on the kit and agrees with the legacy oracles, the 38 legacy-only tests move and the
   legacy classes are deleted (Gap 5).

### Readings where the papers are silent

Each reading is fixed before any run, named in code with `// OR-n`, and chosen because it is the protocol
the field was already validated under, not because it helps learning.

- OR-1: every learning trial starts from rest (x = y = c = 0, and every habituative gate Z at its maximum 1). This is how KG14 is run for
  selection (probe and lamina-8jf), and it is G08's "novel sequences" protocol. Carry-over is the
  configuration of Gap 4.
- OR-2: a trial's "win" is the kit's crossing rule from RDR-094: the first step end at which some c > .2,
  KG14's selection threshold (eq 11).
- OR-3: eq 12's Σ_k x_k runs over the chunk's own items, the items it is connected to (G08's prose: learned
  weights are "competitively distributed among all the items that succeed in activating C_j"). The
  all-items reading differs only while f(c_j) is open and an item outside J is active, which cannot happen
  when the exact chunk wins. Phase 0 Step 1 counts such steps.
- OR-4: KG14's input amplitude is .01 (discovery 5).
- OR-5: G08 eq 8's a2 = 1, as in the legacy class (not retrieved from the paper). M does not feed back with
  top-down off, so a2 cannot affect any G08 outcome here.

### What the papers do not state, and how the design handles it

- The trial count at convergence. KG14 gives presentation counts up to 90,000 trials (with inconsistent
  intermediate values) and says errors stop "long before the weights fully converge" (T3 641e88a4). The
  design runs exactly the stated span and reports the distance closed. It does not run "until converged",
  because that would make the span a free parameter. The rate measured per pass gives an extrapolated count,
  which is reported and not run (question for the owner, Q2 below).
- The x scale during learning. Neither paper gives absolute working-memory activity for its learning runs.
  The design uses each paper's figure-matched scale (discovery 1), the only scale with evidence behind it.
  KG14's other printed amplitude breaks selection at the field of record (discovery 5).
- G08's learning result. None is in T3. The G08 check is therefore against the paper's qualitative claim
  that chunks learn and that after learning different stored sequences activate different chunks
  (T3 4d7c52bf), on the paper's own wiring and amplitudes.
- KG14's gains. They are not printed. The CHOSEN point is the field of record and is not refitted
  (Critical Assumptions).

### Pre-declared criteria (KG14 target)

Notation. T_j is the target of multi-item chunk j: x_i/Σ_{k∈J} x_k over its items, from x at the start of the
gate-open part of its own list's trial at trial 0. x is frozen then (STORE 2, KG14's working memory, changes x only while an input is on), so T_j
is a fixed vector under OR-1. d_j(k) = ‖W_j(k) − T_j‖ / ‖W_j(0) − T_j‖ is the fraction of the starting
distance still left after trial k. Singletons start at W = 1, their fixed point, so they have no d_j and are
scored only for selection. A checkpoint freezes the weights, presents all 205 lists from rest (batched; the
weights are shared, so batching is exact) and records each pick. Checkpoints come at trial 0 and after every
20 passes, 23 in all.

Each criterion is stated in pairs, what must emerge and what must not:

- E1 must emerge: each multi-item chunk moves toward its own list's normalised pattern. At the end of the
  span, d_j < 1 for all 200 multi-item chunks.
- E1c measures convergence, KG14's "parallel to ground truth": d_j ≤ .1 at the end of the span for all 200.
- E2 must emerge: each list's own chunk wins its list. The pick is exact (same items, same order) for 205 of
  205 lists at every checkpoint, and the winner of every learning trial is that trial's list's own chunk.
- N1 must not: a longer chunk wins a shorter list, or any other chunk wins any list. This is the same count
  as E2 read as misses: 0 at every checkpoint and on every trial. It is listed separately so that the record
  names each miss by kind (superset, subset, permutation).
- N2 must not: learning erases a chunk's knowledge of its list (a superset's learning pulling a subset away).
  For every multi-item chunk, d_j never rises from one checkpoint to the next by more than 1e-6 absolute.
- N3 must not: a chunk other than the trial's winner learns. On every trial, every non-winner's gate integral
  is at most 1% of the winner's. KG14 states that learning occurs only in the selected chunk (T3 522fe8d5),
  and the spike measured at most .08%.
- Controls, which must hold before any outcome is read: (a) checkpoint 0 is 205 of 205 for each seed, as
  lamina-8jf measured; (b) the production run and the double probe with eq 12 agree over the first 2 passes,
  with equal winners on every trial and d_j within 1e-3 relative; (c) halving the step to dt 2^-9 over 2
  passes gives the same winners and d_j within 1e-3 relative; (d) an FP32-only weight run over 1 pass moves
  no weight (discovery 4); (e) the scorer refuses to score while any declared record is missing.

Seed 5 runs the full span. Seeds 6 to 9 also run the full span if Phase 1 measures one seed's full span at 4
hours or less on a `lab-m` class (8 cores, 16 GB on the shared lab hosts). Otherwise they run 40 passes each, which tests E2, N1, N2 and N3 but not E1
or E1c, and the outcome for E1 rests on seed 5. This contingency is declared here so that the choice cannot
be made after seeing results.

### Outcomes (KG14 target), ordered; the first that applies is the outcome

- K0, no outcome: any control fails. Fix the harness, never the model, and rerun.
- K1, reproduced: E1, E1c, E2, N1, N2 and N3 hold on every seed run.
- K2, learns as printed, not to KG14's state in KG14's span: E1, E2, N1, N2 and N3 hold, and E1c fails. The
  record gives each chunk's d_j, its per-pass rate, and the extrapolated count to d_j ≤ .1. The spike's
  prediction, recorded now: K2, with median 1 − d_j between .005 and .05.
- K3, learning harms selection: any of E2 (after checkpoint 0), N1, N2 or N3 fails. The record names each
  failing chunk and list.
- K4, not reproduced, no learning: E2, N1, N2 and N3 hold, and some multi-item chunk ends with d_j ≥ 1.

Every outcome other than K0 ends this effort. K2, K3 and K4 are "not reproduced" for KG14's reported
learning (K2 in part: the direction holds and the extent does not). None of them opens a change to α, to the
input amplitude, to the gains or to the start. If a criterion has to change after data are in, the record
states the outcome under the old and the new criterion, and the change needs a revision of this RDR.

### Pre-declared criteria and outcomes (G08 check)

On the Fig 13 field, for each chunk k on its own prefix list [0..k], Phase 0 Step 2 accumulates the eq 6
rate along the production trajectory with frozen weights (the method of `eq6ConvergenceTime`) and reports
the presentations needed to close 99% of the distance. Phase 3 then runs 100 presentations of each prefix
list with the law on. That run must reproduce the estimate's W change within 10% (a control: the estimate
is first order in a change that small).

- G1, G08 learns at its printed scale: some multi-item chunk needs 1,000 presentations or fewer.
- G2, not reproduced from print: every chunk needs more than 1,000. Prediction, recorded now: G2, above 1e5
  for every chunk (discovery 2).

The 1,000 bound sits at the same order as the 439 presentations per list in KG14's span, the only
presentation count either paper states. Under G2 the G08 learning claim is recorded as not reproduced at
G08's own amplitudes, and G08 learning is not pursued further in this RDR.

### Technical Design

#### The learning law

One component integrates both instars, since G08 eq 6 and KG14 eq 12 have the same form. A second integrates
G08's outstar, eq 8. Constants are description data, so the component never branches on a circuit.

```text
// Illustrative — verify signatures against the kit during implementation
InstarLaw(rate a, d, h, Signal gate, gateSource (upper slab, C or c), itemSource (lower slab, X or x),
          SparseRows w)    // eq 6: a=1, d=1, h=2, gate f2;  eq 12: a=.001, d=h=1, gate f
  update(lowerCur, upperCur, dt):
     for each chunk j, each tap i of row j:
        W_ij += dt * a * gate(C_j) * ((1 - W_ij) d x_i - h W_ij * Σ_{k in row j, k≠i} x_k)
OutstarLaw(rate a2, Signal gate, gateSource, ySource, float[] m)   // eq 8
```

Placement in the step: `AreaPair.step` runs phase A in both modules, then the laws, then phase B and the
buffer swap. The laws read the current slabs, as phase B does, so the whole system, weights included, takes
one simultaneous explicit Euler step. They write `SparseRows.value` in place, with no copy and no allocation
in the step. With no law attached, `AreaPair.step` is unchanged, and cARTWORD, LAMINART and the frozen LIST
PARSE and KG14 runs stay bit-identical (a Phase 1 gate).

Per-member weights (kit record K4) are still not built. A circuit with a law attached refuses a batch above 1,
because members of one learning stream cannot share weights that change. Learning trials are sequential
anyway: trial k+1 starts from trial k's weights. Checkpoints use batched, frozen copies.

#### Precision

At both papers' printed scales the per-step increment is below FP32 resolution (discovery 4), so some
higher-precision accumulation is required. The options:

- A double master for each slow weight, with the kernel's float array refreshed from it after each update.
  The hot path still reads FP32 and zero-copy. The master costs 8 bytes per nonzero weight (705 for the
  205-chunk field) and one double multiply-add per weight per step, small beside the step's masking pass. It
  departs from the project rule "State is FP32" for slow weights only. The rule exists for activities, where
  FP32 resolution is ample; here the increments are 5% to 10% of half an ulp.
- A compensated FP32 pair (Kahan summation: a second float per weight carries the rounding error the first
  drops). It keeps the letter of the rule. Its effective precision is about 48 bits, enough here, and its
  cost is about the same.
- Applying a trial's accumulated change at trial end. Rejected: it changes the integration scheme, so the
  step would no longer be one simultaneous Euler step of the published system.

The recommendation is the double master. It is the form the legacy experiments' "double shadow" already
uses, so cross-checks compare like with like, and its correctness needs no argument about compensation.
Because it departs from a project rule, the owner decides (Q1).

### Existing Infrastructure Audit

| Proposed Component | Existing Module | Decision |
| --- | --- | --- |
| Instar and outstar laws on the kit | `dynamics.ListParseMaskingField` (eqs 6, 8), `dynamics.MaskingField` (eq 12) | Replace. Legacy stays as the step-for-step oracle until Phase 4 deletes it |
| Weight storage | `pathway.SparseRows.value` | Extend: written in place by the law; the precision master sits beside it |
| Step | `module.AreaPair.step` | Extend: an optional laws stage between phase A and phase B |
| KG14 field and protocol | `cortical.kg14.Kg14Circuit`, `Kg14Description.seeded`, `Kg14Protocol`, `Kg14Readout` | Reuse; add a trial runner for learning (rest per trial, end at crossing + 5) |
| G08 Fig 13 field | `ListParseDescription.prefixes`, `ListParseKitCircuit`, `ListParseProtocol` | Reuse |
| Double reference | `docs/masking-field/kg14-probe/kg14.py` | Extend with eq 12 and the learning trial loop |

### Decision Rationale

KG14's unsupervised run is the only configuration with a stated learning outcome, and the kit already
selects exactly there from the paper's own start (lamina-8jf). So a learning result is attributable to
learning alone. The G08 check costs minutes and settles Gap 2 at its source: the records say the closed gate
belongs to G08's printed amplitudes (discovery 2), and running G08's own start confirms or refutes that.
Running the kit's uniform full-connectivity fields again would test a configuration neither paper uses
(discovery 7).

## Alternatives Considered

### Alternative 1: Fix the uniform start on the G08 circuit by changing the gate or the inhibition

**Description**: Lower f2's half-point toward the kit's C, set the gate to 1 (research round 1's H3 test),
or reduce eq 5's inhibition gain.

**Pros**:

- Learning would move on the circuit the earlier experiments used.

**Cons**:

- Each is a change to a printed constant, chosen because it makes learning move. That is fitting.
- The kit's C is G08's own figure's C (discovery 2), so there is no kit error to correct.

**Reason for rejection**: contrary to this RDR's stance. If G2 holds, that is the finding.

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
  6-chunk prefix field. Neither run contains the fields H7 was about.

**Reason for rejection**: answered by the choice of configurations; nothing to run.

### Briefly Rejected

- KG14 at input .1 (discovery 5): breaks selection at the field of record, and restoring it needs refitting.
- Running past KG14's span until convergence: makes the span a parameter. The extrapolated count is reported
  instead (Q2).
- Self-excitation off (H4): changes eq 5 or eq 6 of the papers; same reason as Alternative 3.

## Trade-offs

### Consequences

- The question gets an answer from print, whichever way it falls. K2 or G2 is a finding about the papers'
  printed equations, recorded as such.
- The kit gains its first state that changes outside phase B, behind an optional stage that leaves existing
  circuits bit-identical.
- Slow weights carry a second, higher-precision copy (if Q1 chooses the double master).
- The legacy classes can finally be deleted (Phase 4), removing the second copy of LIST PARSE's and KG14's
  equations.
- Learning streams run at batch 1 until K4 is built, which makes the KG14 span hours rather than minutes.

### Risks and Mitigations

- **Risk**: The CHOSEN gains, fitted with learning off, interact with learning in a way the paper's unknown
  gains would not.
  **Mitigation**: none within fidelity. The record states that the KG14 result is for the field of record,
  whose gains are calibrated, as RDR-094 already states for selection.
- **Risk**: The scorer reads an incomplete run and returns an outcome (RDR-098 post-mortem).
  **Mitigation**: control (e). The scorer lists the declared records and refuses while any is missing.
- **Risk**: The full span costs more than estimated.
  **Mitigation**: the seed contingency is declared before any run (Pre-declared criteria).
- **Risk**: The 1,000-presentation bound for G1 is read as the decisive number.
  **Mitigation**: the prediction is above 1e5, two orders past the bound, and the record gives the measured
  count for every chunk.

### Failure Modes

- A law left attached to a batched circuit would share changing weights across members. The constructor
  refuses batch above 1 with a law attached.
- FP32-only weights fail silently: nothing moves and nothing errors. Control (d) runs this case on purpose,
  and a solver test asserts that a sub-ulp increment survives in the chosen precision.
- A wrong placement in the step, such as laws after the swap, would read next-step activities. The
  term-by-term test compares one step from a known state against a hand computation of eq 12.

## Implementation Plan

### Prerequisites

- [ ] Q1 (precision) answered.
- [ ] Critical Assumptions verified or accepted as stated.

### Minimum Viable Validation

Phase 2's seed-5 run of KG14 unsupervised learning on the production `Kg14Circuit` with the law attached:
440 passes, all controls passing, scored to an outcome K1 to K4 by the scorer.

### Phase 0: Records before code

#### Step 1: Extend the KG14 probe

Add eq 12 (in double) and the learning trial loop to `kg14.py`. Record, for all 205 lists at trial 0: the
gate integral per trial, the largest per-step |ΔW| against half an FP32 ulp, the largest non-winner gate
integral, and the count of steps where the OR-3 readings differ. Write to `docs/masking-field/rdr-099/`.
This formalises the spike over the whole field.

#### Step 2: G08 gate on its own start

On `ListParseKitCircuit` with `prefixes(6, published())`, frozen weights, top-down off and the A.2
protocol, accumulate the eq 6 rate for each chunk on its own prefix list and report the presentations needed
to reach 99%. This gives the G08 estimate. The outcome is final only after Phase 3's control.

### Phase 1: The law on the kit

#### Step 1: Solver tests first

Using analytical fixed points with the gate and the activities pinned: eq 12 converges to x_i/Σx at
exponential rate α f Σx; eq 6 converges to d1 X_i/(d1 X_i + h1 Σ_{k≠i} X_k); eq 8 converges to Y_i. One step
from a known state equals a hand computation, term by term. A sub-ulp increment accumulates in the chosen
precision and vanishes in FP32 only.

#### Step 2: Build the laws and the step stage

Build `InstarLaw` and `OutstarLaw`, the optional stage in `AreaPair.step`, the precision master, and the batch
refusal. Gate: cARTWORD, LAMINART and the frozen LIST PARSE and KG14 outputs are bit-identical with no law
attached. `CorticalStructureTest` passes (every literal has its provenance).

#### Step 3: Equivalence

G08 eqs 6 and 8 against `ListParseMaskingField`, one step from the same state, within 2 ulps or 1e-6. KG14
eq 12's term against `MaskingField`'s eq 12, the same way. The production KG14 run against the double probe:
control (b).

#### Step 4: Controls (c) and (d)

The step-halving check and the FP32-only run, written as tests that drive the production class.

### Phase 2: The KG14 learning run

Build the trial runner (OR-1, OR-2, checkpoints) and the scorer, with tests on synthetic records that reach
each of K0 to K4. Then run seed 5 for 440 passes, and seeds 6 to 9 per the declared contingency, under
`lab-remote`. Score. Write the outcome and every per-chunk record to `docs/masking-field/rdr-099/`.

### Phase 3: The G08 check

Run 100 presentations per prefix list with eqs 6 and 8 attached, and compare the W change to Phase 0 Step 2's
estimate (within 10%). Score G1 or G2.

### Phase 4: Retire the legacy classes

Move the 38 legacy-only tests to the kit, each asserting what it asserted before. Moved tests that compared
kit to legacy now compare against the analytical or recorded values the legacy runs produced. Delete
`ListParseWorkingMemory`, `ListParseMaskingField`, `ListParseCircuit`, `GatedItemWorkingMemory` and
`MaskingField` in the same change. The project CLAUDE.md's `dynamics` row then describes deleted code, and
that edit is for the owner (Q3).

### Cost estimate

From the spike, a KG14 learning trial is about 15 time units, or about 3,900 steps at dt 2^-8. RDR-094's
batched pass suggests about 10 microseconds per list-step at 205 chunks. At batch 1 the cost per step is
unmeasured, but if it is 10 to 30 microseconds, a trial costs .04 to .12 s and a 440-pass seed 1 to 3 hours.
Phase 1 Step 3 measures it, and the seed contingency uses that measurement. The double probe runs about .4
s per trial, so control (b) takes a few minutes. Phase 0 and Phase 3 take seconds to minutes. Phase 4 is code
movement; its cost is the slow-tagged tests it touches.

### Day 2 Operations

| Resource | List | Info | Delete | Verify | Backup |
| --- | --- | --- | --- | --- | --- |
| `docs/masking-field/rdr-099/` records | In scope (git) | README with the declared criteria and outcome | N/A (git history) | Scorer reruns on the records | Git |
| Slow-tagged learning tests (span runs) | In scope (`slow` tag) | Test javadoc names the run that protects them | N/A | `./mvnw test -Dsurefire.excludedGroups=none`, by hand on `lab-remote` | N/A |
| Default-build learning tests (solver, equivalence, controls) | In scope | Test names | N/A | Default build | N/A |

The span runs are outside CI, as RDR-094's slow gates are. The RDR-094 post-mortem asks who reruns them, and
the answer is any change to the laws, the step stage or `Kg14Circuit` (stated in the test javadoc).

### New Dependencies

None.

## Test Plan

- **Scenario**: eq 12 with a pinned gate and pinned x — **Verify**: W converges to x_i/Σx at rate α f Σx.
- **Scenario**: eq 6 and eq 8 with pinned inputs — **Verify**: their analytical fixed points.
- **Scenario**: one step from a known state — **Verify**: equal to a hand computation of each term.
- **Scenario**: an increment below half an FP32 ulp, repeated 1e4 times — **Verify**: it accumulates in the
  chosen precision, and the FP32-only path does not move.
- **Scenario**: existing circuits with no law — **Verify**: bit-identical outputs.
- **Scenario**: a law attached at batch 2 — **Verify**: refused at construction.
- **Scenario**: kit against legacy, one step — **Verify**: within 2 ulps or 1e-6.
- **Scenario**: kit against double probe over 2 passes — **Verify**: equal winners, d_j within 1e-3.
- **Scenario**: scorer on synthetic records — **Verify**: each of K0 to K4 and G1/G2 reached by the case built
  for it; refusal on a missing record.
- **Scenario**: the seed-5 span — **Verify**: an outcome, with every per-chunk value recorded.

## Validation

### Testing Strategy

1. **Scenario**: Phase 2 seed 5.
   **Expected**: K2, per the spike prediction. Any outcome is acceptable as a result; only K0 is a failure of
   the work.
2. **Scenario**: Phase 3.
   **Expected**: G2.

### Performance Expectations

The learning stage adds about one double multiply-add per weight per step. At 705 weights this is small next
to a step at 205 chunks. Phase 1 measures it with the existing JMH benchmarks, and the bit-identical gate
covers circuits with no law.

## Finalization Gate

### Contradiction Check

The brief for this RDR named H2 and H3 (item activity scale) as leading leads. The records refute H2 as a kit
gap (discovery 1), and H3 is a property of G08's print (discovery 2). The design keeps both questions and
answers them by measurement on G08's own start, Phase 0 Step 2 and Phase 3. The precision recommendation
departs from the project rule "State is FP32" for slow weights. This is stated, and it goes to the owner as
Q1. No other contradiction found.

### Assumption Verification

Three of five are verified by records or the spike. The CHOSEN-gains assumption is accepted and stated as a
limit, not verified as a reproduction. The trial-detail assumption is checked by Phase 0 Step 1.

#### API Verification

| API Call | Library | Verification |
| --- | --- | --- |
| `SparseRows.value` written in place, read by `WeightedSum` | lamina kit | Source Search |
| `ListParseDescription.prefixes` | lamina kit | Source Search |
| `Kg14Description.seeded` | lamina kit | Source Search |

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
- **Memory management**: the double master is 8 bytes per nonzero weight (705 weights, 5.6 KB, at 205 chunks).

### Proportionality

Phase 4 (legacy retirement) is mechanical and large in file count, and it could be split into its own bead
if the owner prefers (Q3).

## Questions for the owner

- Q1: Precision for slow weights. A double master (recommended) or a compensated FP32 pair. The first departs
  from "State is FP32" for slow weights only.
- Q2: After K2, whether to run past KG14's 90,000 trials to the extrapolated count. Same equations, a longer
  drive. The spike puts it at 6.6e4 to 1.6e5 presentations per list, about 150 to 360 times the span and
  hundreds of hours at batch 1. Recommendation: no; report the extrapolation.
- Q3: Whether Phase 4 stays in this RDR, as the bead notes say, or moves to its own bead. And the
  CLAUDE.md `dynamics` row edit once the legacy classes are gone.

## References

- Kazerounian & Grossberg 2014, Frontiers in Psychology 5:1053: eqs 1 to 13, sections 6.3, 7.1 to 7.3 (T3
  e4124405, 522fe8d5, 80a8f30b, 2955ac44, 2e256a4a, 96ff7e23, c7c8961f, 641e88a4, f12edaa7, 4b0569ec).
- Grossberg & Pearson 2008 (G08), Appendix A.2 to A.5, eqs 2 to 8, Figs 12 and 13 (T3 4d683652, dbdeedd2,
  f3e19480, 4d7c52bf, a46c908b, bb1a8ece).
- Cohen & Grossberg 1987 (T3 c5913c6e, 036e79ed).
- T2 `dyad_rdr/fs7-research-1-list-chunk-learning`, `fs7-research-2-list-chunk-learning`,
  `laminart-reproduction-status`.
- `docs/masking-field/listparse-selectivity.md`, `listparse-2008-port.md`, `kg14-probe/`,
  `kg14-out-of-sample/summary.txt`, `rdr-099/spike_eq12_scale.py` and `.out`.
- `src/main/java/com/hellblazer/lamina/cortical/listparse/`, `cortical/kg14/`, `cortical/pathway/WeightedSum.java`,
  `SparseRows.java`, `dynamics/ListParseMaskingField.java`, `dynamics/MaskingField.java`.
- Tests: `ListParseFigure13Test`, `ListParseSelectivityTest`, `ListParseClosedLoopTest`.
- RDR-093, RDR-094 and RDR-098 post-mortems.

## Revision History

- 2026-12-09: Gate round 1 — PASSED (0 Critical, 7 Significant, 0 ship-blocker(s)); blob `10256dc9d5c7`; critique `dyad_rdr/099-gate-critique-2026-12-09-r1`.
