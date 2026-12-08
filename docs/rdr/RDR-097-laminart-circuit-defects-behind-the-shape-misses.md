---
title: "LAMINART's shape misses are in the circuit: V2 runaway, weak attention, and broken symmetry"
id: RDR-097
type: Architecture
status: draft
priority: medium
author: Hal Hildebrand
reviewed-by:
created: 2026-12-07
related_issues: [ART-7l1h.16, ART-7l1h.9]
---

# RDR-097: LAMINART's shape misses are in the circuit: V2 runaway, weak attention, and broken symmetry

## Problem Statement

LAMINART is a model of the laminar circuits of visual areas V1 and V2 (Raizada & Grossberg 2001, "R&G 2001" below):
each area has cortical layers 6, 4 and 2/3, and the figures plot layer 2/3 activity along a row of a small grid of
cells. RDR-095 ported it onto this repository's laminar kit and found that the port's figures do not reproduce at the
printed parameters. RDR-096 looked for the difference by fitting candidate changes and closed inconclusive before
fitting anything. Both treated the misses as amounts. For two of the five calibration figures (the figures the port
is checked against) the miss is in shape (`docs/laminart/rdr-096/summary.png`, rows 1 and 4):

- Fig 4c, a continuous horizontal line with attention at its left end. The paper's profile along the line is a hump
  that is highest near the attended end and falls to about 0 just past the right end (cells 45 and 46 read below
  0). The port's profile is flat near 0.15 and is still 0.22 at cell 51, eight cells past the line's end.
- Fig 5c, a dashed line with attention at its left end. The paper's profile falls in steps from about 0.55 to 0. The
  port repeats the same pattern at every dash, with no fall.

A third figure, Fig 1c, misses in level rather than shape: the port's values at the target and gap cells (0.01 to
0.09) are below the paper's (0.16 to 0.28), while its shape criterion G2 holds (+0.2061, RDR-096 ledger). It is
recorded here and not targeted (Scope Verification).

A mapping audit (2026-12-07, `dyad_rdr/097-research-1`) ruled out the comparison: the code's stimuli are identical to
the rasters embedded in the paper's PDF, and the x-axis, orientation channel and attention placement match cell by
cell. The misses are in the circuit as written.

### Enumerated gaps to close

Cells are numbered 1 to 51 along the row, as in the digitized paper curves; the Fig 4 line occupies cells 6 to 43 on
grid rows 5 and 6 (numbered from 0, `stimuli/fig4b.txt`).

#### Gap 1: V2 runs away along the line's row, and its feedback lifts V1 past the line's end

RDR-096 (lines 39-44) diagnosed this on Fig 1: V1 alone holds the background at exactly 0; coupled to V2, V2's layer
2/3 completes outward to the grid's edge and, through the V2-to-V1 feedback term V21 (eqs 14-15) into V1 layer 4
(eq 18), lifts V1's background to about 0.2. With V21 removed, V2 still completes and V1 stays at 0
(`LaminartV2RunawayTest`). On Fig 4 the saved end state shows the same picture (`dyad_rdr/097-research-4`, gate
round 1 critique): V2 layer 2/3 on row 6 is 0.41 to 0.51 along the whole row, and V1's readout is 0.37 at cell 1 and
0.22 at cell 51. Whether V2 is also the cause on Fig 4 has not been run.

#### Gap 2: Attention does not shape the profile

The paper's Fig 4c criterion G4(a), the attended curve's mean over cells 6 to 18 minus its mean over cells 31 to 43,
is +0.115 in the paper and -0.015 in the port (RDR-096 ledger). Fig 5c's G5(a) and G5(b) also miss. Attention is a
Gaussian bump (peak 0.02, standard deviation 1.5 cells) centred at the line's left end, added in V1 and V2 at layers 6
and 2/3 (`dyad_rdr/097-research-3`). While the row is saturated by Gap 1's runaway, attention has nothing to shape;
it may be adequate once the runaway stops.

#### Gap 3: The symmetric line gives an asymmetric field

The Fig 4 line occupies two rows symmetrically, but V2's layer 2/3 is 0.41 to 0.51 on row 6 and 0.05 to 0.2 on row 5,
and V1 follows (about 0.24 against 0.07 along the line). The port's readout averages the two rows, which roughly
halves the level. Two explanations compete: the symmetric state is unstable and either row can win, or the digitized
W kernels force it, since they differ from their mirror images by one grey level in 64 on some cells while the H
kernels are exactly symmetric (`dyad_rdr/097-research-4`).

## Relationship to Prior RDRs

RDR-095 built the port and its double-precision reference copy. RDR-096 made the V2 diagnosis behind Gap 1 (lines
39-44) and listed, but never ran, candidates that act on it: a reflecting grid boundary (A2), symmetrised W kernels
(A3), the H_V2 scale (A7V), V2's T+ scale (B1), and Grossberg & Raizada (2000)'s V21, V12^4 and λ (D1 to D3). This
RDR runs a subset of them as diagnostics against measures tied to the gaps, not as fits to the curves. Its bead
ART-7l1h.16 was filed as a question about how runs are started; the mapping audit moved it here. ART-7l1h.9's open
reading of Grossberg & Raizada (2000) is Phase 1. A change to the kit, if one is found, goes through its own RDR, as
RDR-095's did. RDR-093 and RDR-094 are unaffected.

## Context

### Background

Layer 2/3 in each area (eq 20, R&G 2001 p. 25) has pyramidal cells z and inhibitory interneurons s:

    (1/δz) dz/dt = -z + (1 - z)(λ[y]+ + Σ H F(z) + a_excit·att) - (z + ψ) Σ_r T+ s
    (1/δs) ds/dt = -s + Σ H F(z) + a_inhib·att - s Σ_r T- s

y is layer 4's output, H the horizontal (long-range) connection kernel, F(z) = max(z - 0.2, 0), T+ and T- the
weights of interneuron inhibition onto pyramids and onto other interneurons, att the attention signal. The theory's
"bipole property" is that a cell becomes active between two active neighbours along its orientation but not beyond
one: horizontal excitation and interneuron inhibition cancel for one-sided input. V2's T+ is printed as V1's scaled by
0.625 (p. 26). RDR-096 found that on Fig 1 the runaway stops when that scale is 0.8 or more, or when H_V2 is scaled by
0.8 or less: in V2 the balance tips to excitation and completion runs to the grid's edge.

### Technical Environment

The reference copy is `src/test/java/com/hellblazer/lamina/cortical/laminart/LaminartEquations.java`
(double precision, eqs 1-23). It already has a V1-only mode (`withV2` false), the varied parameters
`Params(tPlusV2Scale, v21, v12Y, lambda, kernelSeed)`, and the switches `Mutation.DROP_V21`, `DROP_V12X`,
`DROP_V12Y`. It has no H_V2 scale, reflecting boundary, symmetrised W, attention scale or padded Fig 4 grid
(`dyad_rdr/097-research-4`). Runs use `LaminartRun.Spec.RDR096` (time step 0.1, convergence when every rate is at
most 1e-7, cap t = 40000). Heavy runs go to the shared lab pool through `lab-remote`.

## Research Findings

### Investigation

`dyad_rdr/097-research-1` (mapping audit), `-2` (numbers re-read from the committed records), `-3` (where attention
enters the equations), `-4` (the prior V2 diagnosis, the lever inventory, kernel symmetry, the G4 and G5 criteria,
the stimulus layout, the paper's own values near the attended end).

### Key Discoveries

- The comparison matches the paper; the misses are in the circuit (research-1).
- On Fig 1 the background lift is V2's runaway fed back through V21; Fig 4's end state looks the same (research-4).
- The paper's own curves show activity about five cells beyond the attended (left) end of the line (Fig 5c cells 1
  to 5 read 0.17 to 0.51; Fig 4c cells 4 and 5 read 0.23 and 0.26) and fall to 0 only past the unattended right end
  (research-4). A spread measure has to be read on the right.
- The H kernels are exactly mirror-symmetric; the W kernels are not, by one grey level (research-4).
- The eq 21 reading (whether interneurons sum over orientations) changes only cross-orientation terms, which are
  near 0 on a single horizontal line (gate round 1 critique, S5); it is not a Fig 4 or Fig 5 lever.

### Critical Assumptions

- The paper's figures came from a circuit without the V2 runaway. Evidence: Fig 4c and Fig 5c fall to 0 past the
  unattended end. Read from the figures.
- On Fig 4 and Fig 5, as on Fig 1, the runaway starts in V2. Phase 0's first two runs test it and the plan branches on
  the result.

## Why the paper's simulations would not show these behaviours

Hypotheses about how the published simulations could differ from the printed text, or from this port's reading of
it, so that the authors did not meet the runaway. Each names its test.

- P0, the runaway is in V2 on Figs 4 and 5 too. Not a reason the paper missed it, but the premise of the rest.
  Test: Phase 0, V1 alone and V21 = 0.
- P1, V2's T+ scale. The printed 0.625 may be misprinted or misread, or the simulations used another value; 0.8 or
  more stops the runaway on Fig 1. Test: Phase 2, V2 T+ scale 0.7 to 1.0.
- P2, the H_V2 kernel. It was digitized from a small figure panel whose colour scale was read by eye; a weaker H_V2
  stops the runaway on Fig 1. Test: Phase 2, H_V2 scale 0.9, 0.8, 0.7.
- P3, the grid boundary. This port treats cells outside the grid as 0, which removes part of the inhibitory surround
  at the edges (V2 layer 4 is 0.63 at the edges against 0.09 inside on Fig 1, RDR-096). If the simulations reflected
  or wrapped the grid, the edge would not seed completion. Test: Phase 0, Fig 4 on a grid padded by 8 cells at each
  end; Phase 2, a reflecting boundary.
- P4, a fixed-time readout. If the paper read the network before it settled, the runaway may not have reached the far
  cells. Test: Phase 0, the time course.
- P5, symmetry. If the symmetric state is unstable, a solver that never perturbs it keeps the rows equal, and the
  port's slightly asymmetric digitized W kernels perturb it at once. Test: Phase 0, symmetrised W with and without a
  small perturbation.
- P6, attention strength. A peak of 0.02 is small beside inputs of 0.08 to 0.3. Test: Phase 2, attention peak 0.05,
  0.1, 0.2.
- P7, another version of the model. Grossberg & Raizada (2000) prints V21 = 1.5, V12^4 = 2 and λ = 2.5 where R&G
  2001 prints 1, 5 and 1.5. Test: Phase 1 reading, and Phase 2 with D1 and D2 (V21 and V12^4, the two that act on V2
  coupling).

P1 to P3, P6 and P7 predict a circuit near the printed one that the paper's text does not fully specify. P4 and P5
predict that the printed circuit already behaves like the paper under a different way of running it.

## Proposed Solution

### Approach

Diagnose before fitting, cheapest first (RDR-096 post-mortem, takeaway 1). Phase 0 is a handful of runs that confirm
where the runaway starts and settle P3 to P5's protocol questions. Phase 1 is reading. Phase 2 screens V2 levers on
Figs 4 and 5 only. Phase 3 confirms any setting that passes on all calibration figures. Every threshold, start rule
and outcome is declared below, before any run.

### Technical Design

New switches in the reference copy, each off by default: an H_V2 scale; a reflecting boundary (a kernel tap that
falls outside the grid reads the mirror-image cell inside it); W kernels replaced by the mean of each kernel and its
mirror images; an attention-peak scale; and a Fig 4 grid padded at both line ends (the stimulus shifted by the pad,
cells renumbered so cells 1 to 51 keep their meaning). With every switch off, readouts must equal the committed
RDR-096 records exactly.

Measures. "Readout" is the port's layer 2/3 readout for Figs 4 and 5 (horizontal orientation plane, mean of grid rows
5 and 6, cells 1 to 51); V1's readout is z_V1 and V2's the same quantity on z_V2.

- S1 (spread in V1): mean of V1's readout over cells 47 to 51, attention on. The paper's curve is at or below 0 from
  cell 45. Met when S1 < 0.02.
- S2 (spread in V2): the same on V2. Met when S2 < 0.02.
- R1, R2 (asymmetry in V1, V2): the largest |row 5 - row 6| of z over cells 6 to 43. Met when below 0.02.
- G4(a) and G5(a), G5(b) as defined in the RDR-096 ledger (attention-on curves; paper +0.115, +0.144, +0.154). Met
  when at least half the paper's value: G4(a) ≥ 0.057, G5(a) ≥ 0.072, G5(b) ≥ 0.077.
- Attention gain A, for diagnosis only, never a threshold: G4(a) with attention on minus G4(a) with attention off,
  both runs from the same start state.
- G1 to G3 (Figs 1b, 1c and 3e, RDR-096 ledger): preserved when every one that holds for the printed model at the
  CENTRE kernel reading still holds.

Start rule. RDR-096 found 3 to 5 stable end states per stimulus. Every run is made from rest and from the three
RDR-096 probe starts for that stimulus. A setting meets a measure when it meets it from rest and from at least two of
the three probe starts; a start that does not converge counts as not meeting it.

### Decision Rationale

Each gap has a measure read where the paper is unambiguous (the right end for spread, both rows for symmetry, the
paper's own criteria for attention). Thresholds are set before any run. Curve fitting is not used, so a pass cannot
come from matching a curve for the wrong reason.

## Alternatives Considered

### Alternative 1: Fit how runs are started (ART-7l1h.16 as filed)

Pros: the harness exists. Cons: no stable state of the printed model has the paper's shapes (RDR-096). Rejected.

### Alternative 2: Fit parameters to the curves

Pros: direct. Cons: RDR-096's design; a fit can pass for the wrong reason, and its power check showed the curves
cannot resolve small effects. Rejected.

### Alternative 3: Probe V1's own excitation and inhibition balance (this RDR's first draft)

Cons: V1 alone holds the background at 0 on Fig 1 (RDR-096). Kept only as the branch Phase 0 takes if V1 alone also
spreads on Fig 4.

### Briefly Rejected

Eq 21 readings: inert on a single horizontal line (Key Discoveries). Kernel normalisation to unit sum: H scaled by
about 0.13, far from the printed circuit, and RDR-095 recorded that H scaled by 0.5 does not restore Fig 1.

## Trade-offs

### Consequences

A lever that stops the runaway may sit outside the printed values (RDR-096's T+ 0.8 against 0.625). Such a result
names where the published simulations probably differed, but it is not adopted here; adopting it needs the Phase 1
reading and its own RDR.

### Risks and Mitigations

- Multistability: handled by the start rule.
- A lever that fixes Fig 4 and breaks Fig 1b or 3e: Phase 3 checks G1 to G3 on every passing setting.
- Edge effects confound the spread measure (cells 47 to 51 are within the kernels' reach of the grid edge): the padded
  Fig 4 control in Phase 0 and the reflecting boundary in Phase 2 separate them.

### Failure Modes

A run that does not converge by t = 40000 is reported with its outcome and counted as not meeting any measure.

## Implementation Plan

### Prerequisites

RDR-096's harness, records and probe starts (lamina fbe0036). The new switches, with tests that each is inert when
off.

### Minimum Viable Validation

Phase 0 steps 1 and 2: two runs that say whether Fig 4's runaway is V2's.

### Phase 0: Where the runaway starts, and the protocol questions (Fig 4 from rest; Fig 5 in step 1)

1. V1 alone, and V21 = 0, on Figs 4 and 5 (four runs). Read S1. If S1 < 0.02 in both runs on both figures, P0 holds
   and Phase 2 proceeds as written. If not, V1 has its own spread on that figure; stop and revise this RDR for V1
   levers before Phase 2 (Alternative 3).
2. Fig 4 padded by 8 cells at each end. If S1 and S2 fall below 0.02, the runaway is seeded by the grid edge (P3
   holds); Phase 2 still runs, with the reflecting boundary read first.
3. Time course of the printed Fig 4 run, read every 100 time units: t_L, the first time every rate on cells 6 to 43 is
   at most 1e-7, and t_S, the first time S1 exceeds 0.02. P4 holds if t_S ≥ 2·t_L (a readout at the line's settling
   time would show no spread).
4. Symmetrised W, from rest, then again with z on row 5 raised by 1e-6 at t = 0. If R1 and R2 stay below 1e-9 without
   the perturbation and grow above 0.02 with it, the symmetric state is unstable (P5 holds; the paper could have sat
   on it). If they stay below 0.02 with the perturbation, the asymmetry was forced by the digitized W (symmetrised W
   becomes a reading candidate in Phase 2). If they exceed 1e-9 without the perturbation, the copy has its own
   asymmetric operation; find and record it before Phase 2.

### Phase 1: Reading

Grossberg & Raizada (2000) against R&G 2001, equations and parameter tables line by line, and R&G 2001's text on the
boundary, V2's T+ and the H_V2 kernel, recorded in the ledger (P1, P2, P3, P7; ART-7l1h.9 steps 5 and 6). It decides
nothing alone; it says which Phase 2 settings the paper's text can support.

### Phase 2: V2 lever screen (Figs 4 and 5, four starts each, attention on and off from the same start)

1. V2 T+ scale 0.7, 0.8, 0.9, 1.0 (P1).
2. H_V2 scale 0.9, 0.8, 0.7 (P2).
3. Reflecting boundary (P3).
4. V21 = 1.5 and V12^4 = 2, each alone (P7).
5. Symmetrised W, if Phase 0 step 4 found the asymmetry forced (P5).
6. Attention peak ×2.5, ×5, ×10 (0.05, 0.1, 0.2), attention on only, at the printed circuit and at the first setting
   of steps 1 to 5, in that order, that meets S1, S2, R1 and R2 (P6). If none does, at the printed circuit only.

About 11 settings × 2 figures × 2 attention states × 4 starts = 176 runs, plus attention: 3 peaks × up to 2 circuits ×
2 figures × 4 starts = up to 48. About 224 runs.

### Phase 3: Confirmation and decision

Every Phase 2 setting that meets S1, S2, R1 and R2 runs on all 11 calibration stimuli from the four starts (44 runs
each). The RDR then closes with exactly one of these outcomes:

- O1, cause found: a setting meets S1, S2, R1, R2, G4(a), G5(a), G5(b), and preserves G1 to G3.
- O2, runaway found, attention not: a setting meets S1, S2, R1 and R2 and preserves G1 to G3, but none meets the
  attention criteria. Gap 1 and Gap 3 close; Gap 2 stays open for its own RDR.
- O3, a protocol cause: Phase 0 found P3 (edge), P4 (time) or P5 (unstable symmetry) and no Phase 2 setting reaches
  O1 or O2. The cause is recorded; no circuit change follows.
- O4, not found: no setting reaches O1 or O2, and Phase 0 found no protocol cause, or Phase 0 step 1 sent the work to
  V1 levers. Recorded with every measure; P7's reading decides whether a port of the 2000 circuit is the next RDR.

A setting meeting S1 to R2 but breaking one of G1 to G3 is reported under O4 with the criterion it breaks. For O1 and
O2 the record says whether the setting lies inside the printed values or is supported by the Phase 1 reading; nothing
is adopted into the kit here.

### Day 2 Operations

None: test-side code and documents only.

### New Dependencies

None.

## Test Plan

Each new switch has a test that the readouts equal the committed RDR-096 records with the switch off, and a test of
its effect on a small hand-built case (a reflected tap reads the mirror cell; a symmetrised kernel equals its mirror;
the padded Fig 4 grid puts the line at cells 6 to 43 after renumbering). The measures have tests on hand-built
readouts with known values.

## Validation

### Testing Strategy

As in RDR-096: tests drive `LaminartEquations` directly, and results are compared with committed records.

### Performance Expectations

The printed Fig 4 run settles at about t = 3900 (39,000 steps); some starts run to the cap of t = 40000. Phase 0 is
about 8 runs, Phase 2 about 224, Phase 3 44 per passing setting.

## Finalization Gate

### Contradiction Check

The measures, thresholds and start rule appear once, in Technical Design, and Phases 0 to 3 refer to them by name.
Fig 1c is out of scope in the Problem Statement and Scope Verification alike. Phase 0 step 1's branch to V1 levers and
Alternative 3 say the same thing. Nothing is adopted into the kit by any outcome.

### Assumption Verification

That the paper's circuit has no runaway is read from Figs 4c and 5c at the unattended end; the attended end is
excluded because the paper's own curves are active there (research-4). That the runaway is V2's on Figs 4 and 5 is
tested by Phase 0 step 1 before anything depends on it. The V2 levers' effect on Fig 1 is RDR-096's record, run on the
same reference copy.

### Scope Verification

In scope: Gaps 1 to 3 on Figs 4 and 5, with G1 to G3 as guards. Out of scope: Fig 1c's level miss (its shape
criterion holds, and the runaway lifts backgrounds rather than targets, so no lever here predicts it), fitting, a
held-out test, and any kit or production change.

### Cross-Cutting Concerns

Multistability (start rule), non-convergence (counted as not meeting), grid edges (padded control and reflecting
boundary), and the switches' inertness when off (tests).

### Proportionality

Phase 0 is about 8 runs and can redirect the RDR before any screen runs. Phase 2 is about 224 runs on two figures,
against RDR-096's 1,496-run plan. Phase 3 runs only for settings that pass.

## References

- Raizada, R. D. S. and Grossberg, S. (2001). Context-sensitive binding by the laminar circuits of V1 and V2: a
  unified model of perceptual grouping, attention, and orientation contrast. Visual Cognition 8, 431-466 (CAS/CNS
  TR-2000-008).
- Grossberg, S. and Raizada, R. D. S. (2000). Contrast-sensitive perceptual grouping and object-based attention in the
  laminar circuits of primary visual cortex. Vision Research 40, 1413-1432.
- RDR-095; RDR-096, its post-mortem and ledger (`docs/laminart/rdr-096/ledger.md`); `docs/laminart/rdr-096/summary.png`;
  `LaminartV2RunawayTest`.

## Revision History

- 2026-12-07: Draft, from RDR-096's close and the mapping audit (ART-7l1h.16).
- 2026-12-08: Gate round 1 — BLOCKED (1 Critical, 7 Significant, 1 ship-blocker(s)); blob `1cd8e9367051`; critique `dyad_rdr/097-gate-critique-2026-12-08-r1`.
- 2026-12-08: Revised after gate round 1 (pre-edit capture `dyad_rdr/097-research-4`): the runaway located in V2 per
  RDR-096; V2 levers, boundary, time course and symmetry tests in place of V1 balance probes; Fig 1c recorded as a
  level miss and taken out of scope; measures on 1-indexed cells with thresholds, a start rule and four exhaustive
  outcomes; reading moved ahead of the screen.
- 2026-12-08: Gate round 2 — PASSED (0 Critical, 1 Significant, 0 ship-blocker(s)); blob `17990bab5e48`; critique `dyad_rdr/097-gate-critique-2026-12-08-r2`.
