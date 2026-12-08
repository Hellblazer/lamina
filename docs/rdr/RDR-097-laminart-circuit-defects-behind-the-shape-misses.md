---
title: "LAMINART's shape misses are in the circuit: V2 runaway, weak attention, and broken symmetry"
id: RDR-097
type: Architecture
status: closed
closed_date: 2026-12-08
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

#### Gap 1: Activity spreads past the line's end: V2 runs away and its feedback lifts V1, and on Fig 4 V1 adds a tail of its own

RDR-095's diagnosis, recorded in RDR-096 (lines 39-44), on Fig 1 from rest: V1 alone holds the background at exactly
0; coupled to V2, V2's layer 2/3 completes outward to the grid's edge and, through the V2-to-V1 feedback term V21 (eqs
14-15) into V1 layer 4 (eq 18), lifts V1's background to about 0.2. With V21 removed, V2 still completes and V1 stays
at 0 (`LaminartV2RunawayTest`). RDR-096's post-mortem adds that these statements come from single from-rest runs of a
model with several stable states. On Fig 4 the saved from-rest end state looks the same (decoded in the gate round 1
critique and the fix check, `dyad_rdr/097-research-5`): V2 layer 2/3 on row 6 is 0.34 to 0.51 along the whole row,
and V1's readout is 0.37 at cell 1 and 0.22 at cell 51. Of the V2 levers Phase 2 screens, only T+ 1.0 had a recorded run on Figs 4 and 5 before this RDR (RDR-095's post-hoc table in the
RDR-096 ledger, and RDR-096's positive control).

Phase 0 step 1 then ran V21 = 0 on both figures (`docs/laminart/rdr-097/ledger.md:120`,
`docs/laminart/rdr-097/scores/p0-step1-v21-0.txt`). Removing the feedback takes most of V1's spread away: S1 (V1's mean readout over cells
47 to 51, defined in Technical Design) falls from 0.2062 to 0.0382 on Fig 4 and from 0.1982 to 0.0128 on Fig 5, while
V2 still spreads (S2 0.3000 and 0.2633). On Fig 5 that confirms the premise. On Fig 4, 0.0382 is above the 0.02 bar, so
by Phase 0 step 1's rule V1 has a spread of its own there, and this revision adds V1 levers (Research Findings, Phase 0
results). What remains on Fig 4 is a tail: the activity V1 carries past the line's end, 0.142 at cell 44 falling to 0
at cell 51 (run record `docs/laminart/rdr-097/runs/p0-step1-v21-0/FIG4.p0.02.rest.fp64-run.txt`).

#### Gap 2: Attention does not shape the profile

The paper's Fig 4c criterion G4(a), the attended curve's mean over cells 6 to 18 minus its mean over cells 31 to 43, is
+0.115 in the paper and -0.015 in the port (RDR-096 ledger). On Fig 5c, G5(a) misses (-0.086) and G5(b) holds only
barely (+0.00015 against the paper's +0.154). Attention is a Gaussian bump (peak 0.02, standard deviation 1.5 cells)
centred at the line's left end, added in V1 and V2 at layers 6 and 2/3 (`dyad_rdr/097-research-3`). It does change the
end state, by up to 0.133 at cell 11 (research-2), but not into a gradient along the line. Whether it would once the
runaway stops is open. With V2's feedback removed in Phase 0 step 1, V1 has no gradient either: G4(a) is -0.0005
(Research Findings, Phase 0 results).

#### Gap 3: The symmetric line gives an asymmetric field

The Fig 4 line occupies two rows symmetrically, but V2's layer 2/3 on cells 11 to 43 is 0.41 to 0.48 on row 6 and
0.05 to 0.2 on row 5 (row 5 rises to 0.48 near the grid's ends), and V1 follows (about 0.24 against 0.07 along the
line). The port's readout averages the two rows, which lowers the level by about a third against row 6 alone. Three
explanations compete: the symmetric state is unstable and either row can win; the digitized W kernels force it, since
they differ from their mirror images by one grey level in 64 on some cells while the H kernels are exactly symmetric
(`dyad_rdr/097-research-4`); or the copy has an asymmetric operation of its own (rounding order in its convolutions).
Phase 0 did not separate them (P5 undecided), but it showed that V1's split arrives through the feedback: with V21 = 0,
V1's rows differ by at most 0.0066 on Fig 4's line, while V2's still differ by 0.058 (Research Findings).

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
(`dyad_rdr/097-research-4`, `-6`, `-7`; true when the RDR was accepted, before lamina a202e35 added them). Runs use
`LaminartRun.Spec.RDR096`: time step 0.1, converged when every rate is at most 1e-7, first cap t = 10000 with a rerun to
40000, and a restart at half the step when the stiffness check fails. Heavy runs go to the shared lab pool through
`lab-remote`.

## Research Findings

### Investigation

`dyad_rdr/097-research-1` (mapping audit), `-2` (readout numbers re-read from the committed records), `-3` (where
attention enters the equations), `-4` (the prior V2 diagnosis, the lever inventory, kernel symmetry, the G4 and G5
criteria, the stimulus layout), `-5` (probe starts, run spec, stimulus and kernel geometry, and the checkers' decodes
of the saved states), `-6` (the harness's existing fixed-time run and attention arguments, the probe pool, the
convolution sites, and corrected numbers). After acceptance: the Phase 0 record (`docs/laminart/rdr-097/ledger.md`,
"Phase 0 results", lines 115-125; scores in `docs/laminart/rdr-097/scores/p0-*.txt`; lamina 0c4f1aa and 316c792), the
Phase 1 reading (`docs/laminart/rdr-097/phase1-reading.md`), and, for this revision, a decode (a reading of the
population arrays a run saves at its end state) of Phase 0 step 1's states and of RDR-096's T+ 1.0 run (Phase 0
results below).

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
- Phase 0 (ledger lines 119-125): the printed model meets none of S1, S2, R1, R2, G4(a), G5(a), G5(b) at either tier;
  V2 still spreads with V21 = 0, and V1 does too on Fig 4 (S1 0.0382); padding Fig 4 by 12 columns leaves the spread
  (S1 0.1580, S2 0.2916, with V21 = 1); the spread is already above the bar at t = 700, long before the line settles at
  t = 3950 (P4 does not hold); symmetrised W splits the rows with no perturbation (control R2 0.1191, so P5 is
  undecided). No protocol finding for O3.

### Phase 0 results: where V1's own spread comes from

Gap 1's first paragraph gives the V21 = 0 numbers. This subsection says what carries the tail that remains on Fig 4, and
why it bears on the choice of V1 levers.

The saved end states hold V1's layer 2/3 pyramids z, interneurons s and horizontal input Σ H F(z) (the `stateArrays` of
`Rdr096Step0.java:212-215`). Decoding them for this revision gives, on every cell past the line's end and in each of the
three states read (Phase 0 step 1's Fig 4 and Fig 5, and RDR-096's T+ 1.0 Fig 4 run from rest,
`docs/laminart/rdr-096/probes/bistability/CENTRE/FIG4.variant.fp64-state.gz`; rows 5 and 6), a horizontal-plane z
equal, within 1e-7, to eq 20's equilibrium with its layer 4 and attention terms at most 1e-12
(`Rdr097TailDecodeTest`; the tail starts at cell 44 on Fig 4 and cell 42 on Fig 5):

    z = (Σ H F(z) - ψ Σ_r T+ s) / (1 + Σ H F(z) + Σ_r T+ s)

So past the end, V1's tail is driven only by horizontal input H_V1 F(z) from the line's last cells, held down only by
the interneuron term ψ T+ s; the vertical-plane interneurons there are 0, or at most 0.016 on the first cell past a Fig 5
dash. Layer 4's [y]+ is at most 1e-12 on those cells (about 1e-193 to 1e-176), and the attention Gaussian (sd 1.5 cells, centred on the line's left end) is
negligible 35 or more columns from its centre. With V21 = 0 each tail ends 7 cells past the last line cell, within
H_V1's reach: at cell 50 on Fig 4 (line end 43) and cell 48 on Fig 5 (last dash end 41); under T+ 1.0 Fig 4's ends at
cell 49 (the tail ends and the vertical-plane values are read from the states; the test asserts the equality, the
two bounds and the next sentence). Every tail value is below 0.2, the threshold Γ of the signal function F (eq 13, F(z) = max(z - Γ, 0)),
so the tail is subthreshold and passes nothing on. The cancellation of one-sided input that the Background describes is
therefore incomplete in the copy, but only below threshold: no tail cell is driven above Γ by input from one side.

Three consequences follow. Each is read from the decode and the records; the inferences in them are marked.

- Fig 4 and Fig 5 do not test V1's tail equally. S1 reads cells 47 to 51. Fig 5's tail reaches cell 48, so S1 sees two
  tail cells (0.046, 0.018; mean over the window 0.0128); Fig 4's reaches cell 50, so S1 sees four (0.080, 0.058, 0.037,
  0.015; mean 0.0382). Fig 4 is the binding figure for any V1 lever.
- The tail's size is set by how far the line's last cells sit above Γ. Under V21 = 0 the line's last cells read 0.28 to
  0.35 (cells 38 to 43). The paper's Fig 4c falls below 0.2 from cell 34 to the line's end (0.194 at cell 34, 0.068 at
  cell 43, `src/test/resources/com/hellblazer/lamina/cortical/laminart/gates/fig4c.txt`) and is about 0 past it, while
  at the attended left end, where its line cells are above 0.2, the paper's curve stays active two cells past the end.
  The port's tail and the paper's curve fit one mechanism: activity past an end where the end is above threshold, none
  where it is below (inferred).
- With the feedback removed, V1 has no gradient and no row asymmetry on Fig 4: G4(a) is -0.0005 and R1 0.0066, against
  -0.0150 and 0.1799 for the printed model (computed for this revision from the step 1 run record, not by the scorer;
  printed values `docs/laminart/rdr-097/scores/p0-step0-printed.txt`). V1's row split on Figs 4 and 5 arrives through
  V21 (inferred: R1 under V21 = 0 is 0.0066 on Fig 4 and 0.0008 on Fig 5). V2 keeps a smaller split of its own (R2
  0.058 and 0.049, against 0.4139 and 0.2384 printed).

The step 2 pad ran with V21 = 1, so it does not separate the grid edge from V1's own tail (ledger line 120). The decode
points away from the edge: the tail falls toward the edge rather than rising, it ends inside the grid, and the H_V1
taps of the line's cells and the W taps (radius 6) stay inside the grid's right edge, which is 8 columns past
the line's last cell. The H_V1 kernel that feeds the horizontal plane, `kernels/h-v1-r2-k2.txt`, is a 17 by 17 array
whose nonzero taps lie on its middle three rows and columns 1 to 15, so it reaches 7 columns along the line and 1 row
across it (read from the kernel file; W+ is 13 by 13, the 169 cells of RDR-096's Key Discoveries). The grid is 12 rows
by 51 columns (`stimuli/fig4b.txt`, "size 12 51") with the line on rows 5 and 6, so its H_V1 taps stay on rows 4 to 7,
four rows from either row edge. At the right edge, the taps of the tail cells that cross it would read, mirrored,
cells 44 to 50, where z is at most 0.142, below Γ, so F(z) = 0 there as it is outside the grid (V1's readout at cell 51
is 8.6e-193 in the step 1 state). At the left edge the reflecting boundary does change something: the taps of cells 1
to 3 mirror onto the line's first cells, where F(z) > 0, and a static re-solve of eqs 20 and 21 puts z at cells 1 to 3
at about 0.11 to 0.12 under reflection, against 0.06 to 0.11 now (static re-solves of the decoded step 1 state in fix check
`dyad_rdr/097-fix-check-5f83dcf606fb` and ART-paqy.23; inferred, not run). That
is still below Γ, so nothing feeds along the line to its far end. The layer 4 W taps (radius 6) cross the row edges
from rows 5 and 6; with reflection they read the layer 4 interneurons m on rows 1 and 10, which are at most 3.0e-4 in
the step 1 state against 0.136 on the line (decoded). Under V21 = 0, then, neither edge reaches the tail at the
unattended end, and a reflecting boundary should not change S1 by more than a little. Phase 0 step 5 checks this with
one run under the reflecting boundary; no step runs a padded grid with V21 = 0.

### Critical Assumptions

- The paper's figures came from a circuit without the V2 runaway. Evidence: Fig 4c and Fig 5c fall to about 0 past the
  unattended end. Read from the figures.
- On Figs 4 and 5, as on Fig 1, the runaway starts in V2. Phase 0 step 1 tested it: it holds on Fig 5 and holds only in
  part on Fig 4, where V2's feedback carries most of S1 (0.2062 printed, 0.0382 without it) and V1 keeps a subthreshold
  tail of its own. The plan took the step's branch to V1 levers.
- V1's tail on Fig 4 is V1's own and not the grid edges'. Read from the decoded state and the kernel support; Phase 0
  step 5 confirms it under the reflecting boundary.

## Why the paper's simulations would not show these behaviours

Hypotheses about how the published simulations could differ from the printed text, or from this port's reading of
it, so that the authors did not meet the runaway. Each names its test.

- P0, the runaway is in V2 on Figs 4 and 5 too. Not a reason the paper missed it, but the premise of the rest.
  Test: Phase 0 step 1. Result: holds on Fig 5; on Fig 4 V1 keeps a spread of its own (P8).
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
- P8, V1's balance at the line's unattended end (added after Phase 0 step 1). With V2's feedback removed, V1 still
  carries a subthreshold tail 7 cells past Fig 4's line end, driven by H_V1 F(z) from the line's last cells against ψ T+
  s (Research Findings). The paper's Fig 4c shows no tail past the unattended end, where its line cells are below Γ, and
  a short one past the attended end, where they are above it. If the simulated V1 had more interneuron inhibition (T+)
  or less horizontal excitation (H_V1) than the copy, the unattended end would feed a smaller tail or none (inferred).
  Both settings lie outside what the papers print (Phase 1 reading; Phase 0 step 6). Test: Phase 0 steps 5 and 6, and
  Phase 2 steps 7 and 8.

P1, P2, P6 and P7 predict a circuit near the printed one that the paper's text does not fully specify. P8 predicts a V1
that differs from the printed one: V1's T+ is printed to four digits, identically in both papers, and H_V1's colour
scale was fitted to within 0.002. P3, P4 and P5
predict that the printed circuit behaves like the paper under a different way of running it (boundary, readout time,
or an unperturbed symmetric state).

## Proposed Solution

### Approach

Diagnose before fitting, cheapest first (RDR-096 post-mortem, takeaway 1). Phase 0 scores the printed model under the
start rule from existing records and six regenerated starts, then runs a handful of new runs that confirm where the runaway starts and settle P3
to P5. Phase 1 is reading. Phase 2 screens levers on Figs 4 and 5 only. Phase 3 confirms any setting that passes on
all calibration stimuli. Every threshold, start rule and outcome is declared below, before any run.

Phase 0 step 1 took its branch (Gap 1), and this revision adds V1 levers without changing any of the spread,
asymmetry or attention measures, thresholds, tiers, start rule or outcomes. It tightens one criterion, the guard (listed with the measures), after the round 3 gate review:
O1, O1r and O2 now require the guard at the rest tier (Technical Design). Two cheap Phase 0 steps come first: one run
that confirms the grid edges do not reach V1's own tail, and
a screen of V1 settings with V2's feedback removed, from rest, which says which V1 settings stop V1's tail by
themselves. Only those go on to Phase 2, where they run alone in the coupled circuit (V1 and V2 with the printed
feedback, V21 = 1) and paired with the first V2
setting that stops V2's spread. The V2 screen stays as it was: V2 still spreads with the feedback removed, and its
feedback carries most of S1.

### Technical Design

New switches in the reference copy, each off by default: an H_V2 scale; a reflecting boundary (a kernel tap at a cell
outside the grid reads the cell mirrored across the grid's edge, the edge cell itself not repeated; it applies to the
layer 2/3 H kernels, the layer 4 W kernels and the simple-cell kernels of eqs 8-9, not to the retina and LGN stages of
eqs 1-7); W kernels replaced by the mean of each kernel and its three mirror images; a Fig 4 grid padded by 12 empty
columns beyond each edge of the existing grid, with the attention centre moved by the same 12 columns through the
existing `attCol` argument and cells renumbered so 1 to 51 keep their meaning; a blank stimulus on the Fig 4 grid; and
a per-cell rate trace. With every switch off, readouts must equal the committed RDR-096 records exactly. Attention
strength uses the existing attention-peak argument, and fixed-time runs use `LaminartRun.runAtT`. These switches are in
lamina a202e35 (ledger, "The switches"). The revision adds two, each off by default: a V1 T+ scale, one factor on the
four entries of V1's T+ matrix (V2's T+ stays its own scale times the printed V1 matrix, `LaminartEquations.java:183-185`,
not times the scaled one); and an H_V1 scale, one factor on every tap of V1's layer 2/3 H kernels, which also drive V1's
interneurons in eq 21, as `Options.hV2Scale` does for V2 (`LaminartEquations.java:180-182`). V21 = 0 uses the existing
`Params.withV21`.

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
  model meets at the rest tier is still met at the rest tier, and, for an outcome claimed at the robust tier, every one
  that the printed model meets at the robust tier is still met there (tiers below). The printed model meets G1, G2 and
  G3 at the rest tier and only G2 at the robust tier (Phase 0 step 0, ledger), so every outcome that names a setting
  (O1, O1r, O2) is guarded by all three from rest, and a robust-tier outcome by G2 from the counting starts as well.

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
is reported and not run on that circuit in Phase 2 step 6, so it supports no outcome there. Phase 0 step 6's three
diagnostic runs at the larger peaks are exempt: they admit no circuit and decide nothing, and what they report is
diagnosis only.

### Decision Rationale

Each gap has a measure read where the paper is unambiguous (the unattended end for spread, both rows for symmetry,
the paper's own criteria for attention); S2 and R1, R2 have no paper curve and rest on the bipole property and the
stimulus's symmetry. Thresholds are set before any run. The printed model is scored under the same rule, so the guard
compares like with like. Curve fitting is not used, so a pass cannot come from matching a curve for the wrong reason.

The V1 levers act on the two terms the decode shows carry V1's tail (Research Findings): H_V1, the horizontal input
that drives it, and T+, the interneuron inhibition that holds it down. A larger T+ also lowers the line's own level,
and with it F(z) at the line's last cells, which feeds the tail. A smaller H_V1 scales the tail's drive, but since H also
drives the interneurons (eq 21) it may move the line's level little: at cell 40 under V21 = 0, eq 20's equilibrium puts
about 0.41 of the line cell's 1.04 excitatory input on layer 4's λ[y]+ (inferred from the decoded z, H F(z) and T+ s).
Screening them first with V2's feedback removed asks the question
Phase 0 step 1 raised, whether V1 can stop its own tail, at two runs per setting, before any V1 setting enters the
coupled screen at sixteen.

A static estimate from the decoded Fig 4 state, holding each tail cell's inputs at their decoded values and scaling
only the lever's term (for H_V1 the horizontal input and the interneuron drive it feeds through eq 21, for T+ the
interneuron term), predicts S1 under V21 = 0 of 0.035, 0.032 and 0.028 for H_V1 scale 0.9, 0.8 and 0.7, and
0.031, 0.024 and 0.011 for V1 T+ scale 1.25, 1.5 and 2.0 (the round 3 gate critique's estimate, inferred, not run). By
it, H_V1 reaches S1 < 0.02 only near 0.45, and 0.5 gives 0.021. The screen stops at 0.5, half the fitted kernel;
that limit is this revision's choice, not derived from the estimate. The
estimate holds the line's last cells fixed; a larger T+ lowers F(z) there, which feeds every tail cell, and a static
re-solve shows a smaller H_V1 lowers it slightly too (cell 43 from 0.346 to about 0.340 at 0.5, fix check
`dyad_rdr/097-fix-check-5f83dcf606fb`; inferred, not run), so for both levers the estimate overstates S1, H_V1's only a little.
A negative result on H_V1 is declared uninformative in advance and is reported so with the outcome: it does not show
that H_V1 does not carry the tail, only that the screened range does not stop it. How far the estimate is off is what
step 6 measures. The T+ magnitudes have no
text support either way (Phase 1 reading).

## Alternatives Considered

### Alternative 1: Fit how runs are started (ART-7l1h.16 as filed)

Pros: the harness exists. Cons: of the printed model's end states on Fig 4 (rest and the four probe starts), none reaches
the G4(a) bar (best -0.0095, `dyad_rdr/097-research-6`). Rejected.

### Alternative 2: Fit parameters to the curves

Pros: direct. Cons: RDR-096's design; a fit can pass for the wrong reason, and its power check showed the curves
cannot resolve small effects. Rejected.

### Alternative 3: Probe V1's own excitation and inhibition balance (this RDR's first draft; adopted in part after Phase 0)

Rejected at acceptance because V1 alone holds the background at 0 on Fig 1 (RDR-096), and kept as the branch Phase 0
step 1 takes if V1 has its own spread on Fig 4 or Fig 5. Phase 0 step 1 found that spread on Fig 4, and the revision
adopts the alternative for the two V1 terms that carry it, H_V1 and T+ (Phase 0 step 6, Phase 2 steps 7 and 8). The
Fig 1 finding is not contradicted: on Fig 4 V1's tail stays within H_V1's reach of the line's end and is 0 from there to
the grid's edge (Research Findings). Each V1-side term of eqs 15 to 21 that is not screened is listed under Briefly
Rejected with the reason.

### Alternative 4: V1 levers straight into the coupled screen, without the V21 = 0 filter

Pros: a V1 setting that meets S1 only with V2's feedback in place is not lost. The feedback can lower V1's tail: under
T+ 1.0, with the feedback, Fig 4's S1 is 0.024, against 0.038 with the feedback removed (RDR-096 record, Phase 0 step 1). Cons: each V1 setting costs 16 coupled runs, against 2
from rest, and in the coupled circuit V2's runaway dominates S1 (0.2062 printed), so a V1 setting run alone there
mostly measures V2. Rejected for the eight-setting screen; the cost of the filter is that a V1 setting that works only
with V2's feedback is not found (Risks).

### Alternative 5: Replace the V2 screen with V1 levers

Cons: with the feedback removed V2 still spreads (S2 0.3000 and 0.2633) and keeps a row split (R2 0.058 and 0.049),
and its feedback carries most of S1 on both figures. A V1 lever alone does not reach S2 except through V1's drive into
V2 (inferred). Rejected.

### Briefly Rejected

Eq 21 readings (whether interneurons sum inhibition over orientations): they change only cross-orientation terms,
which are about 0.009 on Fig 4; on Fig 5 the vertical-plane interneurons reach about 0.32 at the dash ends, but the
cross-orientation weights are 0.04, so the effect is expected to be small. Not screened; noted as a limit. V2's T- is
not screened either: it bounds the interneurons s, and through s it moves the same pyramid-inhibition balance as T+
(research-6). P1's T+ scale moves it toward more inhibition, the direction that could stop the runaway; T- is out of
scope here. Kernel
normalisation to unit sum: H scaled by about 0.13, far from the printed circuit, and RDR-095 recorded that H scaled by
0.5 does not restore Fig 1.

V1 terms not screened by the revision. Each is a V1-side term of eqs 15 to 21; the reason it is left out rests on the
decode (Research Findings) or on the reading (`docs/laminart/rdr-097/phase1-reading.md`).

- ψ, eq 20's shunt offset. It multiplies the same inhibition as T+, (z + ψ) Σ T+ s, so on the tail cells, where z is
  small, it moves the term in T+'s direction; T+ covers that direction. In the copy ψ is one constant for both areas,
  printed 0.5 in both papers.
- V1's T-, the interneurons' mutual inhibition (eq 21). On the tail cells T- s is at most about 0.1 (s at most 0.38
  times 0.2506), so even removing T- would raise s, and the inhibition of z, by about a tenth at most there. Printed the same in both
  papers.
- λ, eq 20's gain on layer 4. Layer 4's [y]+ is at most 1e-12 on the tail cells, so λ acts only through the line's level, as T+
  does. Its only printed alternative, 2.5 in Grossberg & Raizada (2000), raises the line and so would lengthen the tail
  (inferred, not run); a value below 1.5 has no printed support. In the copy λ is shared by both areas.
- η+ in eq 18 (layer 6's on-centre into layer 4) and the W+ and W- kernels (layer 4's off-surround). They reach z only
  through [y]+, which is at most 1e-12 on the tail cells. η+ is printed 2.1 in both papers; the W scales are figures. Their balance
  is RDR-096's candidate A1 and is not this RDR's question.
- Attention gain into V1 (a_excit and a_inhib in eqs 20 and 21, the att term in eq 15). The attention Gaussian is
  negligible on the tail cells. Attention's strength stays with Phase 2 step 6 (P6), which reads S1 at each peak.
- Γ, F's threshold (eq 13). It defines the bipole property's threshold in both areas and enters eqs 15 and 20 to 23;
  changing it changes the model's definition of a suprathreshold cell everywhere. Printed 0.2.

## Trade-offs

### Consequences

A lever that stops the runaway may sit outside the printed values (T+ 0.8 against 0.625). Such a result names where
the published simulations probably differed, but it is not adopted here; adopting it needs the Phase 1 reading and its
own RDR.

The V1 levers sit further from the printed circuit than the V2 ones. V2's T+ has two printed sentences in tension and
H_V2 has no printed magnitude (Phase 1 reading), while V1's T+ is printed to four digits, the same in both papers, and
H_V1's colour scale was fitted to within 0.002. A V1 setting that passes says the simulated V1 differed from the printed
one, or that the copy's reading of V1 does, and the outcome record says which settings are outside the printed values.
A V1 lever also changes V1 on every stimulus, including Figs 1 and 3, where the guard is read; and it may lower Fig 1c's
level, which is already below the paper's (reported under every outcome).

### Risks and Mitigations

- Multistability: the two-tier start rule, with the printed model as baseline.
- A lever that fixes Fig 4 and breaks Fig 1b or 3e: the guard, checked in Phase 3.
- Edge effects confound the spread measure (cells 47 to 51 are within the kernels' reach of the grid edge): the padded
  Fig 4 control in Phase 0 and the reflecting boundary in Phase 2 separate them, and for V1's own tail the V21 = 0
  run of Phase 0 step 5 under the reflecting boundary, a confirmation of the decode and the kernel support.
- A restart at half the time step under the stiffness check may change which end state a run reaches; the restart
  count is recorded and reported with each run.
- The V21 = 0 filter (Phase 0 step 6) passes only V1 settings that stop V1's tail by themselves. A V1 setting that
  meets S1 only with V2's feedback, as the feedback lowered the tail under T+ 1.0, is not screened in the coupled
  circuit. This design takes it as a limit for proportionality (Alternative 4) and reports it with the outcome.
- The pairing in Phase 2 step 8 uses one V2 setting, the first of steps 1 to 5 that meets S2 at the rest tier. A
  negative step 8 does not rule out other pairs; reported with the outcome as a limit.
- Fig 4 binds the V1 measures more than Fig 5, because of where S1's window falls against each figure's tail (Research
  Findings). The measure is unchanged; the asymmetry is reported with every V1 setting.
- A larger attention peak (Phase 2 step 6) could give the line the paper's gradient and so pull its unattended end
  below Γ, which would also remove V1's tail (inferred). Phase 0 step 6's three V21 = 0 runs at the larger peaks read
  this before any coupled run, and Phase 2 step 6 reads S1 at each peak, so the effect is recorded if it occurs.

### Failure Modes

A run that does not converge by t = 40000 is reported with its outcome and counted as not meeting any measure. Phase 0
step 4's fixed-time runs are exempt; their own rule is in that step.

## Implementation Plan

![The phases, their run counts, branches and the ordered outcomes](figures/rdr-097-plan.svg)

### Prerequisites

RDR-096's harness, records and probe-start seeds (lamina fbe0036). The new switches, the blank stimulus and the
per-cell rate trace, with tests that each is inert when off (done, lamina a202e35). For the revision: the V1 T+ scale
and the H_V1 scale, with the same tests, before Phase 0 step 6.

### Minimum Viable Validation

Phase 0 steps 0 and 1: eight runs, saying what the printed model meets and whether Fig 4's runaway is V2's (done). For
the revision, Phase 0 steps 5 and 6: twenty runs from rest, saying whether V1's tail is V1's own and whether a V1
setting stops it.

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

Steps 0 to 4 ran on 2026-12-08 (ledger lines 115-125): step 1 took its V1 branch on Fig 4, P3 and P4 do not hold, and
P5 is undecided. Steps 5 and 6 were added by the revision; both run from rest with attention on.

5. Fig 4 with V21 = 0 and the reflecting boundary, on the unpadded grid (one run). A confirmation: by the kernel
   support and the decoded state no edge reaches the tail (Research Findings), so S1 is expected to equal step 1's
   0.0382 to within 0.001. A larger change means the edge argument is wrong: it is reported, and the rule below
   decides as written. If S1 < 0.02, V1's tail on
   Fig 4 is seeded by the grid's edges and not by V1's own balance: step 6 and Phase 2 steps 7 and 8 do not run,
   and Phase 2 runs steps 1 to 6 as accepted. If S1 ≥ 0.02, or the run does not converge (Failure Modes), the tail is
   V1's own and step 6 runs. This step does not decide P3, which is step 2's verdict, and adds no protocol finding for
   O3.
6. V1 settings with V2's feedback removed (V21 = 0), Figs 4 and 5 (sixteen runs): V1 T+ scale 1.25, 1.5 and 2.0, and
   H_V1 scale 0.9, 0.8, 0.7, 0.6 and 0.5, each alone (P8). A setting stops V1's own spread when S1 < 0.02 on both
   figures; a run that does not converge counts as not meeting. Reported for diagnosis with every run, deciding
   nothing: S2, R1 and R2, and on Fig 4 runs G4(a), V1's readout at cells 44, 45 and 46 (the paper's Fig 4c reads 0.026, -0.002 and -0.039
   there; the printed copy under V21 = 0 reads 0.142, 0.123 and 0.102), and the line-end level, V1's mean readout over
   cells 38 to 43 (0.28 to 0.35 per cell under V21 = 0, printed V1). Three more runs, Fig 4 with V21 = 0 and printed
   V1, attention peak 0.05, 0.1 and 0.2, report the same quantities: if a larger peak alone brings S1 below 0.02 by
   lowering the line-end level, the tail follows the line's level rather than V1's balance, and this is reported with
   the outcome. These three runs decide nothing and are exempt from the modulation check (Technical Design).
   From each lever, the first setting in the order listed that stops V1's spread, the one nearest the printed value,
   goes to Phase 2 step 7, so at most two settings go on. If none does, Phase 2 steps 7 and 8 do not run, and this is
   reported with the outcome; if no H_V1 setting passes, the report says the result is uninformative about H_V1
   (Decision Rationale). No outcome is recorded from this step alone.

### Phase 1: Reading

Grossberg & Raizada (2000) against R&G 2001, equations and parameter tables line by line; Grossberg & Williamson
(2001)'s derivation of T+; and R&G 2001's text on the boundary, V2's T+ and the H_V2 kernel; recorded in the ledger
(P1, P2, P3, P7; ART-7l1h.9 steps 5 and 6). It decides nothing alone; it says which Phase 2 settings the paper's text
can support. Done (`docs/laminart/rdr-097/phase1-reading.md`, ART-paqy.9).

For the revision the reading adds two rows to its per-setting table, for V1 T+ scale and H_V1 scale (P8), before
Phase 2 step 7, so that every outcome record can say whether its setting lies inside the printed values. What the
reading already holds for them: V1's eight T+ and T- values are printed the same in both papers (`phase1-reading.md`,
the "V1 T+ and T-" row of the 2000 against 2001 table), so any V1 T+ scale lies outside the printed values; Grossberg &
Williamson's eq 35 makes T+ track τ times the horizontal input at its cell, so its learned size depends on the
network's activity, and the sensitivity test the reading quotes from them only lowers V1's T+ (by 30% the unsupported
cell stays subthreshold), which says nothing about raising it; H_V1 is a figure whose colour bar was fitted as [0, 0.9005] (T2
`dyad_rdr/095-phase0`) to within 0.002, and the text prints no magnitude, so any H_V1 scale of 10% or more lies outside
digitizing error. Neither setting has text support; the added rows say so with citations.

### Phase 2: Lever screen, V2 and V1 (Figs 4 and 5, attention on and off, from rest and starts 1 to 3)

1. V2 T+ scale 0.7, 0.8, 0.9, 1.0 (P1).
2. H_V2 scale 0.9, 0.8, 0.7 (P2).
3. Reflecting boundary (P3).
4. V12^4 = 2 (P7).
5. Symmetrised W, unless Phase 0 step 4 found P5; that is, when step 4 found the state stable or left P5 undecided.
   It runs: step 4 left P5 undecided (ledger line 123).
6. Attention peak 0.05, 0.1, 0.2 (×2.5, ×5, ×10), attention on only, at the printed circuit and at the first setting of
   steps 1 to 5, 7 and 8, in that order, that meets S1, S2, R1 and R2 at the rest tier (P6). If none does, at the printed
   circuit only. Each peak first passes the modulation check on each circuit it is used on (up to six runs; on the second circuit
   after steps 1 to 5, 7 and 8 are done).
7. The V1 settings that Phase 0 step 6 passed (at most two), each alone in the coupled circuit, V21 = 1 and V2 as
   printed (P8).
8. Each step 7 setting combined with the first setting of steps 1 to 5, in that order, that meets S2 at the rest tier
   (at most two pairs; P8 with that V2 setting's hypothesis). If no setting of steps 1 to 5 meets S2 at the rest tier,
   step 8 does not run.

Every run of steps 1 to 5, 7 and 8 follows the start rule: Figs 4 and 5, attention on and off, from rest and probe
starts 1 to 3. The probe starts are the printed model's regenerated states for every circuit (ledger,
Interpretations), and the counting starts are the ones in Technical Design. Order: steps 1 to 5 and 7 run first, in
any order, since none reads another's result; step 8 runs once steps 1 to 5 are scored; step 6 runs on the printed
circuit at any time, and on its second circuit once steps 1 to 5, 7 and 8 are scored.

Runs: 10 settings in steps 1 to 5 × 2 figures × 2 attention states × 4 starts = 160; steps 7 and 8, up to 2 settings
each × 16 = up to 64; attention, 3 peaks × up to 2 circuits × 2 figures × 4 starts = up to 48, plus up to 6
modulation-check runs. Up to 278 runs. Against the accepted plan (about 214): steps 1 to 6 are kept, steps 7 and 8 are
added, none is dropped.

### Phase 3: Confirmation and decision

Admission to Phase 3 is per circuit and attention peak. The V1 settings of Phase 2 step 7 and the pairs of step 8 are
Phase 2 settings like those of steps 1 to 5; Phase 0 step 6's runs are not, and admit nothing. A Phase 2 setting is admitted at the printed peak 0.02 when it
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
values or is supported by the Phase 1 reading, any Phase 0 protocol finding, Fig 1c's values, and, when Phase 0 step 6
ran and passed no H_V1 setting, that this is uninformative about H_V1. Nothing is adopted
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

For the revision, the V1 T+ scale and the H_V1 scale get the same two kinds of test: at 1 the readouts equal the
committed RDR-096 records (the inertness test of the other switches); and on a small case, the scale multiplies V1's
four T+ entries, or every tap of V1's two H kernels, and leaves V2's T+ and H_V2 bit for bit as they were. Phase 0 step
5 reuses the reflecting boundary and `Params.withV21`, which are already tested, and needs no new test. A test of the step 5
and step 6 verdict rules on hand-built S1 values, at and either side of 0.02 and with a non-converged run, goes with
the scorer.

## Validation

### Testing Strategy

As in RDR-096: tests drive `LaminartEquations` directly, and results are compared with committed records.

### Performance Expectations

The printed Fig 4 run settles at about t = 3900 (39,000 steps); some starts run to t = 40000. Phase 0 was 12 new runs
and the revision adds 20 (steps 5 and 6, from rest); Phase 2 up to 278; Phase 3 44 per admitted circuit and peak.

## Finalization Gate

### Contradiction Check

The measures, thresholds, tiers and start rule are defined in Technical Design; Phases 0 to 3 restate their values
only where a step reads them. Fig 1c is out of scope in the Problem Statement and Scope Verification alike and
reported under every outcome. Phase 0 step 1's branch to V1 levers and Alternative 3 cover the same case on either
figure; the branch was taken on Fig 4, and Alternative 3, P8, Phase 0 steps 5 and 6 and Phase 2 steps 7 and 8 name the
same two V1 settings' families (V1 T+ scale, H_V1 scale). The revision changes no spread, asymmetry or attention measure, no threshold, tier, start rule,
counting start, failure rule or outcome; it tightens the guard once, to require the rest-tier guard for O1, O1r and O2,
and exempts Phase 0 step 6's three diagnostic peak runs from the modulation check; both rules are stated in Technical
Design, and the ledger's Interpretations restate the guard; Phase 0 steps 5 and 6 run from rest, as Phase 0 runs do,
and Phase 2 steps 7 and 8 follow the start rule. Phase 0 step 5 adds no protocol finding, so O3 still reads P3, P4 and
P5 only. The outcomes are ordered, so exactly one applies. Nothing is adopted into the kit by any outcome.

### Assumption Verification

That the paper's circuit has no runaway is read from Figs 4c and 5c at the unattended end; the attended end is excluded
because the paper's own curves are active there (research-4, -5). That the runaway is V2's on Figs 4 and 5 was tested by
Phase 0 step 1 before anything depended on it: it holds on Fig 5, and on Fig 4 V1 adds a tail of its own, which is why
the revision exists. That the tail is V1's own and not the grid edges' is read from the decode and the H_V1 kernel's
support, and Phase 0 step 5 confirms it before any V1 setting runs. That the tail is carried by H_V1 F(z) against ψ T+ s alone is read from three
saved end states, within 1e-7, by `Rdr097TailDecodeTest`, not assumed. The V2 levers' effect on Fig 1 is RDR-095's post-hoc record, re-run under the start rule in
Phase 3 for settings that pass Phase 2. The V1 levers have no record on Fig 1 or Fig 3; Phase 3's guard is the first
place their effect there is seen. That a correct circuit meets every criterion from every start is not assumed: the printed model
is the baseline, and the rest tier is reported separately.

### Scope Verification

In scope: Gaps 1 to 3 on Figs 4 and 5, with G1 to G3 as guard; V2 levers and, after Phase 0 step 1, the V1 T+ and H_V1
scales. Out of scope: Fig 1c's level miss (its shape criterion
holds; it is reported, and T+ 1.0 raised Fig 1 amounts by about 0.09 in RDR-096, so a lever may move it), eq 21
readings and V2's T- (Briefly Rejected), the V1 terms listed as not screened under Briefly Rejected (ψ, V1's T-, λ, η+,
W+ and W-, attention gain into V1, Γ), fitting, a held-out test, and any kit or production change.

### Cross-Cutting Concerns

Multistability (two tiers, printed baseline), non-convergence (counted as not meeting), grid edges (padded control,
the V21 = 0 run under the reflecting boundary, and the reflecting boundary in Phase 2), V1 levers reaching the guard stimuli (Phase 3's guard), attention that drives rather than modulates (the modulation check), and the switches' inertness when off
(tests).

### Proportionality

Phase 0 was 12 new runs and redirected the RDR before any screen ran; the revision's Phase 0 steps 5 and 6 add 20 runs
from rest and decide whether any V1 setting enters the coupled screen. Phase 2 is up to 278 runs on two figures, against
1,496 for RDR-096's Phase 1 alone; the V1 part of it is at most 64 of them. Phase 3 runs only for admitted circuits and
peaks.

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
- 2026-12-08: Revised after Phase 0 step 1 (Alternative 3), ART-paqy.20. With V21 = 0, Fig 4's S1 is 0.0382, so V1 has
  a spread of its own there (ledger, Phase 0 results). A decode of the saved end states shows the spread is a
  subthreshold tail driven by H_V1 F(z) against ψ T+ s. Added: the Phase 0 result to Gap 1 and Research Findings; P8;
  the V1 T+ and H_V1 scale switches; Phase 0 step 5 (padded Fig 4 with V21 = 0, one run) and step 6 (six V1 settings
  with V21 = 0, twelve runs); Phase 1 rows for the two V1 settings; Phase 2 steps 7 (V1 settings alone, coupled) and 8
  (each paired with the first V2 setting that meets S2), up to 278 Phase 2 runs; Alternatives 4 and 5; the V1 terms not
  screened. Unchanged: measures, thresholds, tiers, start rule, counting starts, modulation check, failure rule and
  outcomes.
- 2026-12-08: Gate round 3 — PASSED (0 Critical, 6 Significant, 0 ship-blocker(s)); blob `77f11d942f03`; critique `dyad_rdr/097-gate-critique-2026-12-08-r3`.
- 2026-12-08: Residuals of gate round 3 fixed for accept: Phase 0 step 5 runs V21 = 0 under the reflecting
  boundary (the row edges are within the tail's reach, the column edges are not); the H_V1 screen runs to 0.5 with the
  static estimate stated and a negative H_V1 result declared uninformative; step 6 reports cells 44 to 46 and the
  line-end level and adds three V21 = 0 attention-peak runs (the revision adds 20 runs, Phase 0 32 in all); the guard
  requires the rest-tier guard for O1, O1r and O2; S2 under V21 = 0 on Fig 4 corrected to 0.3000.
- 2026-12-08: After the fix check (`dyad_rdr/097-fix-check-733b628bce1f`): the row-edge reach claim was wrong (the
  horizontal-plane H_V1 kernel spans one row either side), so Phase 0 step 5 is restated as a confirmation expected to
  leave S1 at 0.0382; the estimate's method and the H_V1 screen's limit restated; the modulation-check exemption moved
  to the rule; stale counts corrected.
- 2026-12-08: Re-accepted after gate round 3 (option 1 of the re-accept ask). Residual dispositions: (1) step 5 abea498 and 699f047, remainder ART-paqy.23; (2) H_V1 range abea498, 699f047; (3) step 6 reporting abea498; (4) decode test ART-paqy.21; (5) robust-tier guard abea498, scorer composition ART-paqy.22; (6) S2 abea498. Fix checks `dyad_rdr/097-fix-check-733b628bce1f` and `dyad_rdr/097-fix-check-34061de9b21e` (both 3/3 PASS); their counted items go to ART-paqy.23.
- 2026-12-08: Items of fix check `dyad_rdr/097-fix-check-34061de9b21e` settled (ART-paqy.23): step 5's 0.001 comparison
  pauses step 6 for a decision instead of adding a branch; the H_V1-uninformative report carried into step 6 and the
  outcome record; the edge argument restated with the left edge and the m population; the reason for stopping at 0.5;
  the modulation-check exemption's wording; the measures the revision leaves unchanged named.
- 2026-12-08: Fix check `dyad_rdr/097-fix-check-5f83dcf606fb` (3/3 PASS) items: step 5's hold on a change above 0.001
  removed, back to the re-accepted wording (the change is reported; the S1 rules decide as written); the right-edge
  mirror set corrected to cells 44 to 50; the re-solve attributions name the fix-check record; the outcome record's
  H_V1 item applies only when step 6 ran.
- 2026-12-08: Results. Phase 2 ran 195 runs; no setting met S1, S2, R1 and R2 at the rest tier, Phase 3 admitted nothing, and the outcome is O4, not found (ledger, Outcome; lamina f5450be and d51437f). P5 stayed undecided under the step 4 rule; the implementation audit's evidence on it, the combined levers and the audit's leads go to the successor RDR (ART-uqjn). Post-mortem: post-mortem/097-laminart-circuit-defects-behind-the-shape-misses.md.
