---
title: "LAMINART's shape misses are in the circuit: V2 runaway, weak attention, and broken symmetry"
id: RDR-097
type: Architecture
status: accepted
accepted_date: 2026-12-08
priority: medium
author: Hal Hildebrand
reviewed-by: self
created: 2026-12-07
related_issues: [ART-7l1h.16, ART-7l1h.9]
---

# RDR-097: LAMINART's shape misses are in the circuit: V2 runaway, weak attention, and broken symmetry

## Problem Statement

LAMINART is a model of the laminar circuits of visual areas V1 and V2 (Raizada & Grossberg 2001, "R&G 2001" below):
each area has cortical layers 6, 4 and 2/3, and the figures this RDR discusses (Figs 1c, 4c and 5c) plot V1 layer 2/3
activity along a line of cells in a small grid. RDR-095 ported it onto this repository's laminar kit and found that the port's figures do not
reproduce at the printed parameters. RDR-096 scored shapes as well as amounts but looked for the difference by fitting
candidate changes, and closed inconclusive before fitting anything. For two of the five calibration figures (the
figures the port is checked against) the miss is in shape (`docs/laminart/rdr-096/summary.png`, rows 1 and 4):

- Fig 4c, a continuous horizontal line with attention at its left end. The paper's profile along the line is a hump
  that is highest near the attended end and falls below 0 just past the right end (cells 45 and 46, the last digitized
  cells). The port's profile is flat near 0.15 and is still 0.22 at cell 51, eight cells past the line's end.
- Fig 5c, a dashed line with attention at its left end. The paper's profile falls in steps from about 0.57 to about 0
  by cell 48. The port repeats the same pattern at every dash, with no fall.

A third figure, Fig 1c, misses in level rather than shape: with high-contrast flankers the port's values at the target
and gap cells (cells 13 to 22: 0.000 to 0.085) are below the paper's (0.146 to 0.261), while its shape criterion G2 holds (+0.2061,
RDR-096 ledger). It is reported under every outcome and not targeted (Scope Verification).

A mapping audit (2026-12-07, `dyad_rdr/097-research-1`) checked the comparison: the code's stimuli are identical to
the rasters embedded in the paper's PDF, and the x-axis, orientation channel and attention placement match cell by
cell. The paper does not state when its readout was taken or whether a plotted row is a single grid row or a mean; P4
below tests the first. Within what the paper states, the misses are in the circuit.

### Enumerated gaps to close

Cells are numbered 1 to 51 along the line, as in the digitized paper curves; the Fig 4 line occupies cells 6 to 43 and
the Fig 5 dashes cells 6-9, 14-17, 22-25, 30-33 and 38-41, both on grid rows 5 and 6 (numbered from 0,
`stimuli/fig4b.txt`, `fig5b.txt`).

#### Gap 1: V2 runs away along the line's row, and its feedback lifts V1 past the line's end

RDR-095's diagnosis, recorded in RDR-096 (lines 39-44), on Fig 1 from rest: V1 alone holds the background at exactly
0; coupled to V2, V2's layer 2/3 completes outward to the grid's edge and, through the V2-to-V1 feedback term V21 (eqs
14-15) into V1 layer 4 (eq 18), lifts V1's background to about 0.2. With V21 removed, V2 still completes and V1 stays
at 0 (`LaminartV2RunawayTest`). RDR-096's post-mortem adds that these statements come from single from-rest runs of a
model with several stable states. On Fig 4 the saved from-rest end state looks the same (decoded in the gate round 1
critique and the fix check, `dyad_rdr/097-research-5`): V2 layer 2/3 on row 6 is 0.34 to 0.51 along the whole row,
and V1's readout is 0.37 at cell 1 and 0.22 at cell 51. Of the levers Phase 2 screens, only T+ 1.0 has a recorded run on Figs 4 and 5 (RDR-095's post-hoc table in the
RDR-096 ledger, and RDR-096's positive control); V21 = 0, which would show whether V2 is the cause there, has not.

#### Gap 2: Attention does not shape the profile

The paper's Fig 4c criterion G4(a), the attended curve's mean over cells 6 to 18 minus its mean over cells 31 to 43, is
+0.115 in the paper and -0.015 in the port (RDR-096 ledger). On Fig 5c, G5(a) misses (-0.086) and G5(b) holds only
barely (+0.00015 against the paper's +0.154). Attention is a Gaussian bump (peak 0.02, standard deviation 1.5 cells)
centred at the line's left end, added in V1 and V2 at layers 6 and 2/3 (`dyad_rdr/097-research-3`). It does change the
end state, by up to 0.133 at cell 11 (research-2), but not into a gradient along the line. Whether it would once the
runaway stops is open.

#### Gap 3: The symmetric line gives an asymmetric field

The Fig 4 line occupies two rows symmetrically, but V2's layer 2/3 on cells 11 to 43 is 0.41 to 0.48 on row 6 and
0.05 to 0.2 on row 5 (row 5 rises to 0.48 near the grid's ends), and V1 follows (about 0.24 against 0.07 along the
line). The port's readout averages the two rows, which lowers the level by about a third against row 6 alone. Three
explanations compete: the symmetric state is unstable and either row can win; the digitized W kernels force it, since
they differ from their mirror images by one grey level in 64 on some cells while the H kernels are exactly symmetric
(`dyad_rdr/097-research-4`); or the copy has an asymmetric operation of its own (rounding order in its convolutions).

![The three gaps in the printed model's from-rest end states, against the paper's curves](figures/rdr-097-profiles.svg)

The figure plots the three gaps from committed records (`docs/laminart/rdr-097/render_rdr097_figures.py`): Fig 4's
port profile stays high past the line's end where the paper's falls below 0, Fig 5's repeats the same bump at every
dash where the paper's falls in steps, and on Fig 4 row 6 carries most of the activity in both areas.

## Relationship to Prior RDRs

RDR-095 built the port and its double-precision reference copy, and diagnosed the V2 runaway behind Gap 1 after its
gates. RDR-096 recorded that diagnosis (lines 39-44) and listed candidates that act on it, none scored as a candidate: a
reflecting grid boundary (A2; the only recorded runs are plain padding, by RDR-095 and in RDR-096 Step 0), symmetrised W kernels (A3, no
recorded run), the
H_V2 scale (A7V, run post hoc by RDR-095 on Fig 1), V2's T+ scale (B1, run post hoc by RDR-095 and on all 11 stimuli
as RDR-096's positive control), and Grossberg & Raizada (2000)'s V21, V12^4 and λ (D1 to D3, inferred, not run). This RDR runs a subset of them as diagnostics against
measures tied to the gaps, not as fits to the curves. Its bead ART-7l1h.16 was filed as a question about how runs are
started; the mapping audit moved it here. ART-7l1h.9's open reading (Grossberg & Raizada 2000, and Grossberg &
Williamson 2001's derivation of T+) is part of Phase 1. A change to the kit, if one is found, goes through its own RDR,
as RDR-095's did. RDR-093 and RDR-094 are unaffected.

## Context

### Background

Layer 2/3 in each area (eq 20, R&G 2001 p. 25) has pyramidal cells z and inhibitory interneurons s:

    (1/δz) dz/dt = -z + (1 - z)(λ[y]+ + Σ H F(z) + a_excit·att) - (z + ψ) Σ_r T+ s
    (1/δs) ds/dt = -s + Σ H F(z) + a_inhib·att - s Σ_r T- s

y is layer 4's output, H the horizontal (long-range) connection kernel, F(z) = max(z - 0.2, 0), T+ and T- the
weights of interneuron inhibition onto pyramids and onto other interneurons, att the attention signal, ψ an offset.
The theory's "bipole property" is that a cell becomes active between two active neighbours along its orientation but
not beyond one: horizontal excitation and interneuron inhibition cancel for one-sided input. V2's T+ is printed as
V1's scaled by 0.625 (p. 26). On Fig 1, RDR-095's post-hoc variants (whose exact settings the ledger says were not
all recorded) stopped the runaway at a T+ scale of 0.8 and above, and at H_V2 scaled by 0.8 (not at 0.9): in V2 the
balance tips to excitation and completion runs to the grid's edge.

![The printed circuit, the runaway path, and the term each hypothesis changes](figures/rdr-097-circuit.svg)

In the reference copy the feedback reaches V1 at layer 6: eq 15 adds V21 times V2's layer 6 output, which eq 18
carries into V1's layer 4 and from there into layer 2/3.

The model has several stable end states per stimulus (3 to 5 among the RDR-096 probe's starts). A "start" is the
state a run begins from: rest (all zero), or one of four probe starts per stimulus, regenerated from recorded seeds
(`Rdr096BistabilityProbe.mix`). Probe start 0 is the end state of the T+ 1.0 variant. Starts 1 to 3 are seeded random
mixtures of 2 or 3 states drawn from a pool: the printed model's from-rest end states of the other stimuli on the same
lattice, plus this stimulus's T+ 1.0 end state (RDR-096 ledger; `dyad_rdr/097-research-6`). The weight of the T+ 1.0
state ("variant weight") is 0, 0.058 and 0.079 for Fig 4's starts 1 to 3, and 0, 0.528 and 0.667 for Fig 5's. The
"printed start" below is the printed model's own converged end state, used by RDR-096's positive control.

### Technical Environment

The reference copy is `src/test/java/com/hellblazer/lamina/cortical/laminart/LaminartEquations.java`
(double precision, eqs 1-23). It already has a V1-only mode (`withV2` false), the varied parameters
`Params(tPlusV2Scale, v21, v12Y, lambda, kernelSeed)`, the switches `Mutation.DROP_V21`, `DROP_V12X`, `DROP_V12Y`,
an attention-peak argument (`LaminartStimuli.build(..., attPeak)`), an attention centre set by the constructor's
`attRow` and `attCol` (the stimuli pass the constants 5.5), a run read at a fixed t with no convergence test
(`LaminartRun.runAtT`, outcome `READ_AT_T`), and readout sampling over time (`Spec.withSampling`). It has no H_V2
scale, reflecting boundary, symmetrised W, padded Fig 4 grid, blank stimulus or per-cell rate trace
(`dyad_rdr/097-research-4`, `-6`, `-7`). Runs use
`LaminartRun.Spec.RDR096`: time step 0.1, converged when every rate is at most 1e-7, first cap t = 10000 with a rerun to
40000, and a restart at half the step when the stiffness check fails. Heavy runs go to the shared lab pool through
`lab-remote`.

## Research Findings

### Investigation

`dyad_rdr/097-research-1` (mapping audit), `-2` (readout numbers re-read from the committed records), `-3` (where
attention enters the equations), `-4` (the prior V2 diagnosis, the lever inventory, kernel symmetry, the G4 and G5
criteria, the stimulus layout), `-5` (probe starts, run spec, stimulus and kernel geometry, and the checkers' decodes
of the saved states), `-6` (the harness's existing fixed-time run and attention arguments, the probe pool, the
convolution sites, and corrected numbers).

### Key Discoveries

- Stimulus, axis, channel and attention placement match the paper (research-1).
- On Fig 1 from rest the background lift is V2's runaway fed back through V21; Fig 4's from-rest end state looks the
  same (research-4, -5).
- The paper's own curves are active beyond the attended (left) end of the line, five cells on Fig 5c (cells 1 to 5 read
  0.17 to 0.51) and two on Fig 4c (cells 4 and 5 read 0.23 and 0.26), and fall to about 0 only past the unattended
  right end (research-4, -5). A spread measure has to be read on the right.
- The H kernels are exactly mirror-symmetric; the W kernels are not, by one grey level (research-4).
- The printed model does not meet every criterion from every start: G3 holds from rest and from probe start 1 only
  (gate round 2 critique). Any start rule needs the printed model as its baseline.
- T+ 1.0, the only Phase 2 lever with a recorded run on Figs 4 and 5 (RDR-096 ledger), meets a 0.02 spread bar on Fig 5 from rest (0.013) but not on Fig 4 (0.024),
  and runs away from the printed start (0.22, 0.21) (research-5).

### Critical Assumptions

- The paper's figures came from a circuit without the V2 runaway. Evidence: Fig 4c and Fig 5c fall to about 0 past the
  unattended end. Read from the figures.
- On Figs 4 and 5, as on Fig 1, the runaway starts in V2. Phase 0 step 1 tests it and the plan branches on the result.

## Why the paper's simulations would not show these behaviours

Hypotheses about how the published simulations could differ from the printed text, or from this port's reading of
it, so that the authors did not meet the runaway. Each names its test.

- P0, the runaway is in V2 on Figs 4 and 5 too. Not a reason the paper missed it, but the premise of the rest.
  Test: Phase 0 step 1.
- P1, V2's T+ scale. The printed 0.625 may be misprinted or misread, or the simulations used another value; 0.8 or
  more stopped the runaway on Fig 1 from rest. Test: Phase 2, V2 T+ scale 0.7 to 1.0.
- P2, the H_V2 kernel. Its raster was read losslessly and its colour scale fitted as V1's was, whose bound is ±0.002
  (the V2 header states none), so a 10 to 30% scale change is very likely outside digitizing error; P2 asks whether the printed figure's scale is the one simulated. H_V2 × 0.8
  stopped the runaway on Fig 1 (an RDR-095 post-hoc variant). Test: Phase 2, H_V2 scale 0.9, 0.8, 0.7.
- P3, the grid boundary. This port treats cells outside the grid as 0, which removes part of the inhibitory surround
  at the edges (V2 layer 4 is 0.63 at the edges against 0.09 inside on Fig 1, RDR-096). If the simulations reflected
  or wrapped the grid, the edge would not seed completion. RDR-095 padded Fig 1 by 8 and kept the runaway, but 8 is
  less than H_V2's reach of 10 cells. Test: Phase 0 step 2, Fig 4 padded beyond that reach; Phase 2, a reflecting
  boundary.
- P4, a fixed-time readout. If the paper read the network before it settled, the runaway may not have reached the far
  cells. Test: Phase 0 step 3.
- P5, symmetry. If the symmetric state is unstable, a solver that never perturbs it keeps the rows equal, and the
  port's slightly asymmetric digitized W kernels perturb it at once. Test: Phase 0 step 4.
- P6, attention strength. A peak of 0.02 is small beside inputs of 0.08 to 0.3. Test: Phase 2 step 6, with a check that
  the larger attention stays modulatory.
- P7, another version of the model. Grossberg & Raizada (2000) prints V21 = 1.5, V12^4 = 2 and λ = 2.5 where R&G
  2001 prints 1, 5 and 1.5. Test: Phase 1 reading, and Phase 2 with V12^4 = 2 (the one of the three that weakens the
  drive into V2; V21 = 1.5 raises V1's feedback gain, which by RDR-095's diagnosis feeds the lift rather than
  stopping it (inferred, not run), and V21 = 0, which removes the feedback, left V2's runaway in place on Fig 1, so it
  is not screened).

P1, P2, P6 and P7 predict a circuit near the printed one that the paper's text does not fully specify. P3, P4 and P5
predict that the printed circuit behaves like the paper under a different way of running it (boundary, readout time,
or an unperturbed symmetric state).

## Proposed Solution

### Approach

Diagnose before fitting, cheapest first (RDR-096 post-mortem, takeaway 1). Phase 0 scores the printed model under the
start rule from existing records and six regenerated starts, then runs a handful of new runs that confirm where the runaway starts and settle P3
to P5. Phase 1 is reading. Phase 2 screens V2 levers on Figs 4 and 5 only. Phase 3 confirms any setting that passes on
all calibration stimuli. Every threshold, start rule and outcome is declared below, before any run.

### Technical Design

New switches in the reference copy, each off by default: an H_V2 scale; a reflecting boundary (a kernel tap at a cell
outside the grid reads the cell mirrored across the grid's edge, the edge cell itself not repeated; it applies to the
layer 2/3 H kernels, the layer 4 W kernels and the simple-cell kernels of eqs 8-9, not to the retina and LGN stages of
eqs 1-7); W kernels replaced by the mean of each kernel and its three mirror images; a Fig 4 grid padded by 12 empty
columns beyond each edge of the existing grid, with the attention centre moved by the same 12 columns through the
existing `attCol` argument and cells renumbered so 1 to 51 keep their meaning; a blank stimulus on the Fig 4 grid; and
a per-cell rate trace. With every switch off, readouts must equal the committed RDR-096 records exactly. Attention
strength uses the existing attention-peak argument, and fixed-time runs use `LaminartRun.runAtT`.

Measures. "Readout" is the port's layer 2/3 readout for Figs 4 and 5 (horizontal orientation plane, mean of grid rows
5 and 6, cells 1 to 51); V1's readout is on z_V1 and V2's the same quantity on z_V2.

- S1 (spread in V1): mean of V1's readout over cells 47 to 51, attention on. The paper's Fig 4c is below 0 at cells 45
  and 46 (its last digitized cells) and Fig 5c is 0.010 at cell 47 and about 0 from 48. Met when S1 < 0.02.
- S2 (spread in V2): the same on V2. The paper plots no V2 curve; the bound comes from the bipole property (no
  completion beyond the line's end) and uses S1's value. Met when S2 < 0.02.
- R1, R2 (asymmetry in V1, V2): the largest |row 5 - row 6| of horizontal-plane z over the line's cells (Fig 4 cells
  6 to 43; Fig 5 the dash cells), attention on. Met when below 0.02.
- G4(a), G5(a), G5(b) as defined in the RDR-096 ledger (attention-on curves; paper +0.115, +0.144, +0.154). Met when
  at least half the paper's value: G4(a) ≥ 0.057, G5(a) ≥ 0.072, G5(b) ≥ 0.077.
- Attention gain A, for diagnosis only, never a threshold: G4(a) with attention on minus G4(a) with attention off, both
  from rest.
- G1 to G3 (Figs 1b, 1c and 3e, RDR-096 ledger): the guard. A setting preserves the guard when every one that the printed
  model meets at the same tier (below) is still met.

![Where each measure is read on the Fig 4 and Fig 5 grids](figures/rdr-097-measures.svg)

Start rule, two tiers. Every Phase 2 and Phase 3 run, except the modulation check's, is made from rest and from probe
starts 1, 2 and 3 of the same stimulus (start 0, the T+ 1.0 end state, is not used: it starts the run at the end state of one of the screened levers). Attention on and attention off are separate stimuli with
their own starts. A start whose variant weight is 0.5 or more is mostly that state too, so it is run and reported but
does not count toward the robust tier. For a criterion that reads several stimuli, start k counts only if it counts on
every stimulus the criterion reads. With the weights in `dyad_rdr/097-research-7`, the counting starts are: Fig 4
measures, starts 1 to 3; Fig 5 measures, start 1; G1, start 2; G2, starts 1 to 3; G3, starts 1 and 2. The printed
model did not converge from Fig 5's start 1, so it meets no Fig 5 measure at the robust tier, and a setting reaches
the robust tier on Fig 5 only by converging from that start.

- Rest tier: a setting meets a measure at the rest tier when it meets it from rest.
- Robust tier: a setting meets a measure at the robust tier when it meets it from rest and from at least two of the
  counting starts among 1 to 3, or from every counting start when fewer than two count (Fig 5 measures: start 1; G1: start 2). A start that
  does not converge counts as not meeting.

Phase 0 runs are from rest, except step 0's regenerated starts.

Modulation check. A larger attention peak is used on a circuit only if it stays modulatory there, as R&G 2001
describes attention ("purely subthreshold" enhancement, RDR-096 Key Discoveries): one run per peak and circuit, from
rest, with the blank stimulus and attention on; at the converged end state, layer 2/3 z in V1 and in V2 must be at or
below 0.2 (F's threshold) at every cell. A run that does not converge fails the check. A peak that fails on a circuit
is reported and not run on that circuit in Phase 2 step 6, so it supports no outcome there.

### Decision Rationale

Each gap has a measure read where the paper is unambiguous (the unattended end for spread, both rows for symmetry,
the paper's own criteria for attention); S2 and R1, R2 have no paper curve and rest on the bipole property and the
stimulus's symmetry. Thresholds are set before any run. The printed model is scored under the same rule, so the guard
compares like with like. Curve fitting is not used, so a pass cannot come from matching a curve for the wrong reason.

## Alternatives Considered

### Alternative 1: Fit how runs are started (ART-7l1h.16 as filed)

Pros: the harness exists. Cons: of the printed model's end states on Fig 4 (rest and the four probe starts), none reaches
the G4(a) bar (best -0.0095, `dyad_rdr/097-research-6`). Rejected.

### Alternative 2: Fit parameters to the curves

Pros: direct. Cons: RDR-096's design; a fit can pass for the wrong reason, and its power check showed the curves
cannot resolve small effects. Rejected.

### Alternative 3: Probe V1's own excitation and inhibition balance (this RDR's first draft)

Cons: V1 alone holds the background at 0 on Fig 1 (RDR-096). Kept only as the branch Phase 0 step 1 takes if V1 has
its own spread on Fig 4 or Fig 5.

### Briefly Rejected

Eq 21 readings (whether interneurons sum inhibition over orientations): they change only cross-orientation terms,
which are about 0.009 on Fig 4; on Fig 5 the vertical-plane interneurons reach about 0.32 at the dash ends, but the
cross-orientation weights are 0.04, so the effect is expected to be small. Not screened; noted as a limit. V2's T- is
not screened either: it bounds the interneurons s, and through s it moves the same pyramid-inhibition balance as T+
(research-6). P1's T+ scale moves it toward more inhibition, the direction that could stop the runaway; T- is out of
scope here. Kernel
normalisation to unit sum: H scaled by about 0.13, far from the printed circuit, and RDR-095 recorded that H scaled by
0.5 does not restore Fig 1.

## Trade-offs

### Consequences

A lever that stops the runaway may sit outside the printed values (T+ 0.8 against 0.625). Such a result names where
the published simulations probably differed, but it is not adopted here; adopting it needs the Phase 1 reading and its
own RDR.

### Risks and Mitigations

- Multistability: the two-tier start rule, with the printed model as baseline.
- A lever that fixes Fig 4 and breaks Fig 1b or 3e: the guard, checked in Phase 3.
- Edge effects confound the spread measure (cells 47 to 51 are within the kernels' reach of the grid edge): the padded
  Fig 4 control in Phase 0 and the reflecting boundary in Phase 2 separate them.
- A restart at half the time step under the stiffness check may change which end state a run reaches; the restart
  count is recorded and reported with each run.

### Failure Modes

A run that does not converge by t = 40000 is reported with its outcome and counted as not meeting any measure. Phase 0
step 4's fixed-time runs are exempt; their own rule is in that step.

## Implementation Plan

![The phases, their run counts, branches and the ordered outcomes](figures/rdr-097-plan.svg)

### Prerequisites

RDR-096's harness, records and probe-start seeds (lamina fbe0036). The new switches, the blank stimulus and the
per-cell rate trace, with tests that each is inert when off.

### Minimum Viable Validation

Phase 0 steps 0 and 1: eight runs, saying what the printed model meets and whether Fig 4's runaway is V2's.

### Phase 0: Baseline, where the runaway starts, and the protocol questions

0. Score the printed model under both tiers on S1, S2, R1, R2, G4(a), G5(a), G5(b) and G1 to G3. S1, G4(a), G5(a),
   G5(b) and G1 to G3 come from the committed records (rest, and probe starts 1 to 3). The start records hold only V1's
   readout, so S2, R1 and R2 at starts 1 to 3 need the printed model re-run from those starts on Figs 4 and 5,
   attention on (six runs, starts regenerated from their seeds). This is the baseline the guard refers to.
1. V21 = 0 on Fig 4 and on Fig 5 (two runs; V1 under V21 = 0 is identical to V1 alone). P0 holds on a figure when S1
   < 0.02 and S2 ≥ 0.02 there: V1 does not spread by itself and V2 still does. If S1 ≥ 0.02 on either figure, V1 has
   its own spread; this RDR is revised for V1 levers (Alternative 3) and re-gated before Phase 2, and no outcome is
   recorded at that point. If S1 < 0.02 and S2 < 0.02, neither area spreads without the coupling; record it and
   proceed.
2. Fig 4 padded by 12 columns beyond each grid edge (one run). If S1 and S2 both fall below 0.02, the runaway is
   seeded by the grid edge (P3 holds).
3. Time course of the printed Fig 4 run with the per-cell rate trace and the readout sampled every 10 time units
   up to t = 10000 (`Spec.withSampling`; one run): t_L, the first sample at which every rate on cells 6 to 43 is at most 1e-7, and t_S,
   the first sample at which S1 exceeds 0.02. P4 holds if t_S > t_L (a readout when the
   line has settled would show no spread yet).
4. Symmetry, Fig 4, with symmetrised W, each run with `LaminartRun.runAtT` to t = 40000 (two runs): unperturbed, and
   with V2 horizontal-plane z on grid row 5, cells 6 to 43, raised by 1e-6 at t = 0. Read R1 and R2 and each run's
   largest rate at t = 40000. The perturbed run decides P5 unless the control below splits: if its R2 ≥ 0.02, the symmetric state is unstable (P5
   holds). If its R2 < 0.02 and its largest rate is at most 1e-7, the symmetric state is stable and the printed
   model's asymmetry comes from the digitized W. If its R2 < 0.02 and it is still moving, P5 is undecided. The
   unperturbed run is a control: R2 ≥ 0.02 there means the copy splits the rows with no perturbation and symmetric
   kernels, either from rounding seeding an unstable state or from an asymmetric operation of its own (Gap 3's first
   or third explanation). In that case the perturbed run cannot separate the two, so P5 is recorded as undecided
   whatever the perturbed run shows, and this is reported with the outcome.

### Phase 1: Reading

Grossberg & Raizada (2000) against R&G 2001, equations and parameter tables line by line; Grossberg & Williamson
(2001)'s derivation of T+; and R&G 2001's text on the boundary, V2's T+ and the H_V2 kernel; recorded in the ledger
(P1, P2, P3, P7; ART-7l1h.9 steps 5 and 6). It decides nothing alone; it says which Phase 2 settings the paper's text
can support.

### Phase 2: V2 lever screen (Figs 4 and 5, attention on and off, from rest and starts 1 to 3)

1. V2 T+ scale 0.7, 0.8, 0.9, 1.0 (P1).
2. H_V2 scale 0.9, 0.8, 0.7 (P2).
3. Reflecting boundary (P3).
4. V12^4 = 2 (P7).
5. Symmetrised W, unless Phase 0 step 4 found P5; that is, when step 4 found the state stable or left P5 undecided.
6. Attention peak 0.05, 0.1, 0.2 (×2.5, ×5, ×10), attention on only, at the printed circuit and at the first setting of
   steps 1 to 5, in that order, that meets S1, S2, R1 and R2 at the rest tier (P6). If none does, at the printed
   circuit only. Each peak first passes the modulation check on each circuit it is used on (up to six runs; on the second circuit
   after steps 1 to 5 are done).

Up to 10 settings × 2 figures × 2 attention states × 4 starts = 160 runs, plus attention: 3 peaks × up to 2 circuits ×
2 figures × 4 starts = up to 48, plus up to 6 modulation-check runs. About 214 runs.

### Phase 3: Confirmation and decision

Admission to Phase 3 is per circuit and attention peak. A Phase 2 setting is admitted at the printed peak 0.02 when it
meets S1, S2, R1 and R2 at the rest tier at that peak. A circuit that Phase 2 step 6 ran with a larger peak (the
printed circuit included) is also admitted at that peak when it passed the modulation check on that circuit and meets
S1, S2, R1 and R2 at the rest tier at that peak. Each admitted pair runs on all 11 calibration stimuli from rest and
starts 1 to 3 (44 runs; a pair whose circuit is already admitted at 0.02 re-runs only Figs 4 and 5, 8 runs).
Only Figs 4 and 5 with attention on take the pair's peak; the other nine stimuli run as
defined (the Fig 1 and Fig 3 stimuli and the attention-off stimuli have peak 0) (`dyad_rdr/097-research-8`). In the outcomes below, "a setting" is an admitted circuit and peak. The RDR then
closes with the first of these outcomes that applies, in this order:

- O1, cause found: a setting meets S1, S2, R1, R2, G4(a), G5(a) and G5(b) at the robust tier and preserves the guard.
- O1r, cause found from rest: as O1 at the rest tier only.
- O2, runaway found, attention not: a setting meets S1, S2, R1 and R2 (either tier, named) and preserves the guard,
  but does not meet all of G4(a), G5(a) and G5(b). Gaps 1 and 3 close; Gap 2 stays open for its own RDR.
- O3, a protocol cause: Phase 0 found P3, P4 or P5.
- O4, not found: none of the above. Recorded with every measure, including any setting that meets S1 to R2 but breaks
  the guard, and the criterion it breaks; P7's reading decides whether a port of the 2000 circuit is the next RDR.

Every outcome record lists the setting, its tier, the attention peak used, whether the setting lies inside the printed
values or is supported by the Phase 1 reading, any Phase 0 protocol finding, and Fig 1c's values. Nothing is adopted
into the kit here.

### Day 2 Operations

None: test-side code and documents only.

### New Dependencies

None.

## Test Plan

Each new switch has a test that the readouts equal the committed RDR-096 records with the switch off, and a test of its
effect on a small hand-built case (a reflected tap reads the mirrored cell; a symmetrised kernel equals its mirror
images; the padded Fig 4 grid puts the line at cells 6 to 43 and the attention centre on the line's left end after
renumbering; the blank stimulus has zero input everywhere). The measures and the tier rule have tests on hand-built
readouts with known values.

## Validation

### Testing Strategy

As in RDR-096: tests drive `LaminartEquations` directly, and results are compared with committed records.

### Performance Expectations

The printed Fig 4 run settles at about t = 3900 (39,000 steps); some starts run to t = 40000. Phase 0 is 12 new runs;
Phase 2 about 214; Phase 3 44 per admitted circuit and peak.

## Finalization Gate

### Contradiction Check

The measures, thresholds, tiers and start rule are defined in Technical Design; Phases 0 to 3 restate their values
only where a step reads them. Fig 1c is out of scope in the Problem Statement and Scope Verification alike and
reported under every outcome. Phase 0 step 1's branch to V1 levers and Alternative 3 cover the same case on either
figure. The outcomes are ordered, so exactly one applies. Nothing is adopted into the kit by any outcome.

### Assumption Verification

That the paper's circuit has no runaway is read from Figs 4c and 5c at the unattended end; the attended end is excluded
because the paper's own curves are active there (research-4, -5). That the runaway is V2's on Figs 4 and 5 is tested by
Phase 0 step 1 before anything depends on it. The V2 levers' effect on Fig 1 is RDR-095's post-hoc record, re-run under the start rule in
Phase 3 for settings that pass Phase 2. That a correct circuit meets every criterion from every start is not assumed: the printed model
is the baseline, and the rest tier is reported separately.

### Scope Verification

In scope: Gaps 1 to 3 on Figs 4 and 5, with G1 to G3 as guard. Out of scope: Fig 1c's level miss (its shape criterion
holds; it is reported, and T+ 1.0 raised Fig 1 amounts by about 0.09 in RDR-096, so a lever may move it), eq 21
readings and V2's T- (Briefly Rejected), fitting, a held-out test, and any kit or production change.

### Cross-Cutting Concerns

Multistability (two tiers, printed baseline), non-convergence (counted as not meeting), grid edges (padded control and
reflecting boundary), attention that drives rather than modulates (the modulation check), and the switches' inertness when off
(tests).

### Proportionality

Phase 0 is 12 new runs and can redirect the RDR before any screen runs. Phase 2 is about 214 runs on two figures, against
1,496 for RDR-096's Phase 1 alone. Phase 3 runs only for admitted circuits and peaks.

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
- 2026-12-08: Fixed the round 2 Significant and the fix check's counted defects (pre-edit capture
  `dyad_rdr/097-research-5`): two-tier start rule on starts 1 to 3 with the printed model scored first; ordered outcomes
  with O1r; Phase 0 step 1 reads S2 under V21 = 0; pad 12 with the attention centre moved; fixed-time symmetry runs
  with a named perturbation; Fig 5 line cells; attention guard; V21 = 1.5 dropped from the screen; quoted numbers
  corrected.
- 2026-12-08: Fix check on `17990bab5e48..ee8732de80be` — PASS (3 of 3, 0 BLOCKS-PLANNING; 6 counted DISCOVER-AT-IMPLEMENTATION); `dyad_rdr/097-fix-check-ee8732de80be`.
- 2026-12-08: Fixed the counted defects of fix check `ee8732de80be` (pre-edit capture `dyad_rdr/097-research-6`):
  existing `runAtT` and attention arguments named; step 0 re-runs six starts for S2, R1, R2; variant weight and its
  robust-tier rule; step 4 rate check and Failure Modes exemption; modulation check on a blank stimulus, both areas,
  failing peaks not run; reflecting boundary covers eqs 8-9; quoted numbers and citations corrected.
- 2026-12-08: Fix check on `7d50f1f0999e..24eb2dda78a5` — PASS (3 of 3, 0 BLOCKS-PLANNING; 4 counted DISCOVER-AT-IMPLEMENTATION); `dyad_rdr/097-fix-check-24eb2dda78a5`.
- 2026-12-08: Fixed the counted defects of fix check `24eb2dda78a5` (pre-edit capture `dyad_rdr/097-research-7`):
  modulation check per circuit, read at the end state; start counting for multi-stimulus criteria, with the counting
  starts listed and Fig 5's non-converged start 1 noted; Phase 2 step 5 runs unless step 4 found P5; step 3 sampled to
  t = 10000; step 4's control run separated from the P5 verdict; wording and citations corrected.
- 2026-12-08: Fix check on `c2a0cc67c735..4a6a40caeec7` — PASS (3 of 3, 0 BLOCKS-PLANNING; 1 counted DISCOVER-AT-IMPLEMENTATION); `dyad_rdr/097-fix-check-4a6a40caeec7`. Fixed: a split in step 4's control run leaves P5 undecided; Phase 3 names its attention peak; wording.
- 2026-12-08: Fix check on `4a6a40caeec7..9ddc7fdf71aa` — PASS (3 of 3, 0 BLOCKS-PLANNING; 2 counted DISCOVER-AT-IMPLEMENTATION); `dyad_rdr/097-fix-check-9ddc7fdf71aa`.
- 2026-12-08: Fixed the counted defects of fix check `9ddc7fdf71aa` (pre-edit capture `dyad_rdr/097-research-8`):
  Phase 3 admission per circuit and peak, the peak applied to Figs 4 and 5 with attention on only; step 4 wording;
  Phase 3 run counts.
- 2026-12-08: Fix check on `9ddc7fdf71aa..f3135cf70217` — PASS (3 of 3, 0 BLOCKS-PLANNING, 0 DISCOVER-AT-IMPLEMENTATION; wording observations only); `dyad_rdr/097-fix-check-f3135cf70217`.
