---
title: "LAMINART's shape misses are in the circuit: spread without input, weak attention, and broken symmetry"
id: RDR-097
type: Architecture
status: draft
priority: medium
author: Hal Hildebrand
reviewed-by:
created: 2026-12-07
related_issues: [ART-7l1h.16, ART-7l1h.9]
---

# RDR-097: LAMINART's shape misses are in the circuit: spread without input, weak attention, and broken symmetry

## Problem Statement

RDR-095 ported LAMINART (Raizada & Grossberg 2001, "R&G 2001" below) onto the laminar kit and found that the port's
figures do not reproduce at the printed parameters. RDR-096 looked for the difference and closed inconclusive at its
power check. In both RDRs the misses were treated as amounts to fit. That framing was wrong for three of the five
calibration figures, which miss in shape, not amount (`docs/laminart/rdr-096/summary.png`, rows 1 and 4):

- Fig 4c. The paper's V1 layer 2/3 profile along an attended dashed line is a smooth hump that peaks near the
  attended end and falls to 0 by cell 45. The model's profile is flat near 0.15, periodic with the dashes, and still
  0.22 at cell 51.
- Fig 5c. The paper's profile falls in steps from 0.55 at the attended end to 0. The model's is the same periodic
  pattern at every dash, with no fall.
- Fig 1c. With high-contrast flankers the paper's target and gap cells sit near 0.16 to 0.28. The model's sit near
  0.01 to 0.09.

A mapping audit (2026-12-07, ART-7l1h.16 notes, T1 tag `rdr096-mapping-audit`) ruled out the comparison as the cause.
The stimulus rasters in the code are identical to the rasters embedded in the paper's PDF. The x-axis, the
orientation channel and the attention placement match cell by cell. The one difference found, that the paper plots
Fig 4c's layer 2/3 activity unrectified, only touches cells off the line. No stable state of the model (it has 3 to 5
per stimulus, RDR-096) reproduces any of the three shapes. The misses are in the circuit as written.

The audit read the saved end states and found three behaviours that the paper's figures do not show. Each is a gap
below.

### Enumerated gaps to close

#### Gap 1: Layer 2/3 activity spreads along the row where there is no input

In the Fig 4 end state, V1 layer 2/3 on the line's row is 0.37 at column 0 and 0.39 at column 50; the line runs from
column 6 to 43. V2 layer 2/3 is about 0.47 along the whole row. The Fig 1 stimuli show the same, and the spread
persists on the wider lattice (pad 8), so it is not a border effect. In the paper's Figs 4c and 5c the activity
falls to 0 past the line. A laminar circuit is supposed to complete a boundary between two inducers and not past one
(the bipole property, R&G 2001 and Grossberg & Raizada 2000); this circuit completes past the line's end.

#### Gap 2: Attention barely changes V1 layer 2/3

Fig 4 with and without attention differ by under 0.02 on most readout cells, at most 0.133 (cell 11). The paper's
Fig 4c hump and Fig 5c staircase are both attention effects: activity is highest at the attended end and falls with
distance along the line. In the code, attention is a Gaussian with peak 0.02 and standard deviation 1.5 cells, added
to V1 layer 6 (eq 15), V2 layer 6 (eq 22), and V1 layer 2/3 excitation and inhibition (eqs 20 and 21, scaled by
a_excit 3 and a_inhib 0.5). At that size and reach it cannot by itself set a profile 40 cells long. The paper's
effect has to travel along the line, which needs Gap 1's spread to be gated by attention rather than free.

#### Gap 3: Mirror-symmetric stimuli give asymmetric fields

The Fig 4 line occupies rows 5 and 6, symmetric about 5.5. Its end state has row 5 near 0.07 and row 6 near 0.24. In
the Fig 1 high-contrast flanker stimulus, columns 7 and 8 (symmetric about the bars' centre) read 0.39 and 0.02 at
row 0. The kernels are odd-sized and centred. Symmetric input and a symmetric circuit should give a symmetric field
unless the symmetric state is unstable, in which case the readout depends on which side wins. The readout averages
the two rows, which hides the split and halves the Fig 4c level (about 0.15 where one row alone reads about 0.25).

## Relationship to Prior RDRs

RDR-095 built the port and the FP64 copy (`LaminartEquations`) this RDR diagnoses. RDR-096 supplied the harness, the
digitized curves, the shape criteria G1 to G5 (its ledger, "Shape criteria against the digitized paper curves") and
the multistability result. RDR-096's successor bead ART-7l1h.16 was filed as a start-protocol question; the mapping
audit moved it here, and this RDR replaces that framing. ART-7l1h.9's open reading of Grossberg & Raizada (2000)
feeds Phase 2. A kit change, if one is found, goes through the K-record process as in RDR-095. RDR-093 and RDR-094
are not affected unless that happens.

## Context

### Background

LAMINART's layer 2/3 equation (eq 20, R&G 2001 p. 25) is

    (1/δz) dz/dt = -z + (1 - z)(λ[y]+ + Σ H F(z) + a_excit·att) - (z + ψ) Σ_r T+ s

and its inhibitory interneurons follow eq 21:

    (1/δs) ds/dt = -s + Σ H F(z) + a_inhib·att - s Σ_r T- s

Horizontal excitation H acts on pyramids through F(z) = max(z - 0.2, 0). The same H drives the interneurons s, and
the interneurons inhibit the pyramids through T+ and each other through T-. In the theory, this balance gives the
bipole property: a cell with input on one side only gets excitation and inhibition that cancel, and a cell with input
on both sides gets excitation that wins, because the interneurons' mutual inhibition (T-) saturates the inhibition
(Grossberg & Raizada 2000). If the balance tips toward excitation, one-sided input is enough, and activity
propagates cell by cell along the row as each newly active cell becomes the next cell's one-sided inducer. That is
Gap 1's picture. Attention in the theory acts through folded feedback (V2 layer 6 to V1 layer 6 to layer 4) and
through the layer 2/3 terms; it is meant to be modulatory, priming without driving.

### Technical Environment

`src/test/java/com/hellblazer/lamina/cortical/laminart/LaminartEquations.java` (the FP64 copy, eqs 1-23, with a
`Mutation` set and varied `Params`), `LaminartStimuli`, `LaminartReadout`, `LaminartRun` with
`LaminartRun.Spec.RDR096`, kernel files under `src/test/resources/.../laminart/kernels/`, and the saved end states
under `docs/laminart/rdr-096/step0/`. Heavy runs go through `lab-remote`.

## Research Findings

### Investigation

The mapping audit (above) and the RDR-096 records. The code's readings of the equations are listed in the class
comment of `LaminartEquations` (lines 18-24). Three of them bear directly on these gaps and are inferred, not read
from the page: "the unshown horizontal W kernels are the vertical ones rotated", "cross-orientation bipole kernels
are 0", and "eq 21 sums over r (class T)". The H kernels are digitized from the paper's kernel figures
(`kernels/h-v1-r1-k1.txt` and its siblings).

### Key Discoveries

- The stimuli, axis, channel and attention placement match the paper (audit).
- The paper never states the readout time or whether a single row or a row mean is plotted (audit). RDR-096's
  readout-time sweep on Fig 1 found no time that fits better than convergence.
- Nothing in the record yet separates the three gaps' causes. Whether the spread comes from H's magnitude, from
  the s-to-z inhibition being too weak, from the digitized kernel shapes, or from a reading of eq 21 is unmeasured.

### Critical Assumptions

- The paper's printed figures came from a circuit without free spread. Evidence: Figs 4c and 5c fall to 0 past the
  line. Status: read from the figures.
- The three gaps share a cause in the layer 2/3 excitation and inhibition balance. Status: assumed, and Phase 1
  tests it.

## Why the paper's simulations would not show these behaviours

These are hypotheses about how the published simulations could differ from the printed equations, or from this
port's reading of them, so that the authors never met these behaviours. Each names its test; Phase 1 runs them.

- P1, a printed-but-misread kernel. The H kernels were digitized from small figure panels, and the horizontal
  kernels are assumed to be the vertical ones rotated. If the paper's H is narrower, weaker, or has a gap at the
  centre that digitizing smoothed over, its excitation never outruns its inhibition, and spread never starts. Test:
  scale H down and narrow it in steps on the Fig 4 stimulus and find where spread stops; compare with the spread
  between the RDR-096 kernel readings, which already differ by 0.11 to 0.16.
- P2, the interneuron sum (eq 21). The code sums T- over source orientations (class T reading). A reading where each
  interneuron inhibits only its own orientation, or where T+ inhibition is stronger, changes how hard s pushes back.
  Test: run each reading of eq 21 that the page allows and measure spread.
- P3, an unprinted constant or term. MATLAB code of the period often carried a normalisation (kernel sums to 1) or a
  threshold that the paper omits. Test: normalise H and the T matrices and measure spread; read Grossberg & Raizada
  (2000)'s equations for terms or values R&G 2001 dropped (ART-7l1h.9 step 5).
- P4, a finite run. If the paper integrated to a fixed time rather than to equilibrium, spread may not have reached
  the far cells yet. Test: read the readout profile against time on Fig 4 and find when the cells past the line
  turn on; if it is late compared with when the line itself settles, a fixed-time readout would hide it. RDR-096's
  time sweep covered Fig 1 only.
- P5, a different integrator or update order. A symmetric state that is unstable shows its instability only if
  something breaks the symmetry: rounding, update order, or noise. A vectorised synchronous MATLAB update or an adaptive solver (inferred, not read: the paper names neither)
  may keep the two rows equal far longer than this port's explicit Euler at dt 0.1. Test: check whether the FP64 copy
  keeps rows 5 and 6 exactly equal from rest (it should, with symmetric kernels and synchronous updates); if it does
  not, find the first asymmetric operation. If the symmetric state is unstable, the paper's figures may sit on it
  because nothing pushed them off.
- P6, an attention signal larger than printed. A peak of 0.02 is small next to inputs of 0.08 to 0.6. If the
  simulations used a larger value, or applied it where the theory puts it (folded feedback through V2 layer 6), the
  profile could carry. Test: scale attention and record the Fig 4c and 5c profiles; record whether any scale gives the
  paper's shape without breaking Figs 1b and 3e.
- P7, the paper's figures are from a different version of the model. The technical report was revised in November
  2000, and Grossberg & Raizada (2000) uses a related but not identical circuit. Test: compare the two papers'
  equations and parameter tables line by line (ART-7l1h.9).

P1 to P3 and P6 predict that a printed-figure circuit exists near the printed values. P4 and P5 predict that the
printed circuit already reproduces the shapes under a different run protocol. P7 predicts that neither holds and the
figures need the other paper's circuit.

## Proposed Solution

### Approach

Diagnose before fitting. RDR-096's lesson is that a cheap check that can end a search goes before the search
(post-mortem, takeaway 1). This RDR runs short, discriminating probes, each with its reading declared before it
runs, and fits nothing until a probe says where the cause is.

### Technical Design

The FP64 copy gains no new physics. Each probe is a `Mutation` or a `Params` field, as RDR-096's D1 to D4 were, so the
faithful copy stays untouched. Each probe's read is one of three measures, defined here so that nothing is chosen
after a result:

- Spread S: on the Fig 4 stimulus with attention off, the mean V1 layer 2/3 horizontal-channel activity (z, the
  readout channel) over the readout cells more than 3 cells past either end of the line (columns 0 to 2 and 47 to
  50). The paper's value is 0. A probe stops spread when S < 0.02.
- Attention gain A: on the Fig 4 stimulus, the readout with attention on minus attention off, averaged over cells 6 to
  18 minus the same over cells 31 to 43 (G4a's regions). The paper's G4a margin is +0.115.
- Asymmetry R: the largest |row 5 - row 6| on the Fig 4 line's columns, from rest. 0 for a symmetric field.

Phase 1 also reports G1 to G5 on every probe, so that a probe that fixes Fig 4 and breaks Fig 1b is visible.

### Decision Rationale

Fitting a parameter to make curves match, as RDR-096 planned, cannot tell which of P1 to P7 holds; a measure tied to
each gap can. The three measures are each one number, read on the stimulus where the gap is largest.

## Alternatives Considered

### Alternative 1: Fit the start protocol (ART-7l1h.16 as filed)

Pros: the harness exists. Cons: no stable state of the printed model has the paper's shapes, so a start protocol
cannot fix them. Rejected by the mapping audit.

### Alternative 2: Fit parameters to the curves

Pros: direct. Cons: it repeats RDR-096's design, which its power check stopped, and a fit can match a curve for the
wrong reason. Rejected until Phase 1 names a cause.

### Briefly Rejected

Rebuilding the port from the 2000 paper: premature before P7 is tested by reading.

## Trade-offs

### Consequences

The probes may show that no circuit near the printed values stops spread without breaking Figs 1b and 3e, which
would mean the paper's figures came from a circuit this port cannot recover from R&G 2001's text. That is a result.

### Risks and Mitigations

- Multistability makes a probe's result depend on the start. Mitigation: every probe runs from rest and from the
  three RDR-096 probe starts, and reports the spread of S, A and R across starts.
- A probe that fixes one gap may move another. Mitigation: all three measures and G1 to G5 are reported on every
  probe.

### Failure Modes

A probe that does not converge is reported as such, with its run outcome, and not read.

## Implementation Plan

### Prerequisites

RDR-096's harness, records and probe starts (committed, lamina fbe0036).

### Minimum Viable Validation

Phase 0's symmetry check and the H scale sweep on Fig 4 alone. Together they take minutes and already say whether
P5 and P1 are live.

### Phase 0: Symmetry and time course (FP64 copy, Fig 4 only)

1. From rest, record rows 5 and 6 every 100 time units. Report the first time R exceeds 1e-12 and the first operation
   that makes them differ (P5).
2. Record the readout profile against time; report when the line settles (largest rate on the line's cells below
   1e-7) and when S first exceeds 0.02 (P4).

### Phase 1: Localising probes (FP64 copy, all calibration stimuli)

Each probe reports S, A, R and G1 to G5, from rest and from the three probe starts.

1. H scale 0.5 to 1.0 in steps of 0.1, and H width narrowed by one and two cells (P1).
2. Each allowed reading of eq 21's sums (P2).
3. H and T normalised to unit sum (P3).
4. Attention peak 0.02, 0.05, 0.1, 0.2 (P6), at the printed H and at the H scale that first gives S < 0.02.

### Phase 2: Reading

Grossberg & Raizada (2000)'s equations and parameters against R&G 2001's, line by line, recorded in the ledger (P3,
P7; ART-7l1h.9 steps 5 and 6).

### Phase 3: Decision

One of three outcomes, recorded with its evidence: a named cause with a probe that gives S < 0.02, A within half of
the paper's G4a margin, and G1 to G5 no worse than the printed model; no cause found near the printed values (P7
stands); or a cause found that the paper's text cannot have meant, recorded and not adopted. A kit change follows
only the first outcome, in its own RDR.

### Day 2 Operations

None: test-side code and documents only.

### New Dependencies

None.

## Test Plan

Each probe's `Mutation` or `Params` field gets a unit test that the faithful copy is unchanged when it is off
(readout difference 0 on the committed RDR-096 records), as RDR-096's D1 to D4 had. The three measures get tests on
hand-built fields with known answers.

## Validation

### Testing Strategy

As in RDR-096: solver tests drive `LaminartEquations` directly; results are compared with committed records.

### Performance Expectations

Phase 0 is two runs. Phase 1 is about 19 probes (8 H settings, 2 or so eq 21 readings, 1 normalisation, 8 attention settings) on 11 stimuli from 4 starts, about 840 runs, on the lab pool.

## Finalization Gate

### Contradiction Check

The problem statement says the misses are shape-level and the comparison is right; the design measures shape-level
quantities (S, A, R, G1 to G5) and fits nothing. The plan's Phase 3 adopts nothing; a kit change needs its own RDR.
Alternative 2 (fitting) is rejected "until Phase 1 names a cause", which Phase 3 respects. The threshold S < 0.02 is
the only stop value for spread, used in the Technical Design and in Phase 1 step 4 and Phase 3 alike.

### Assumption Verification

Two assumptions. That the paper's circuit had no free spread is read from Figs 4c and 5c, which fall to 0 past the
line. That the three gaps share a cause is assumed and is what Phase 1 tests; the plan does not depend on it, since
each probe reports all three measures. The mapping audit's findings are recorded in ART-7l1h.16's notes and T1; its
two strongest claims (spread past the line on Fig 4, and the size of the attention effect) were rechecked on the
committed records, and the attention figure was corrected from that check.

### Scope Verification

In scope: diagnosing the three gaps on the FP64 copy, and reading the 2000 paper. Out of scope: fitting, a held-out
test, and any change to the kit or the production LAMINART, each of which waits for a named cause. Figs 1b and 3e,
which already match in pattern, are guarded by reporting G1 to G5 on every probe.

### Cross-Cutting Concerns

Multistability (RDR-096) affects every probe; each runs from rest and three other starts. Non-convergence is
reported, not read. No production code, kit API or FP32 path changes.

### Proportionality

Phase 0 is two runs and can retire P4 and P5 alone. Phase 1 is about 840 runs, which is a few hours on the lab
pool, against RDR-096's 1,496-run Phase 1. No phase runs before the one ahead of it reports.

## References

- Raizada, R. D. S. and Grossberg, S. (2001). Context-sensitive binding by the laminar circuits of V1 and V2: a
  unified model of perceptual grouping, attention, and orientation contrast. Visual Cognition 8, 431-466 (CAS/CNS
  TR-2000-008).
- Grossberg, S. and Raizada, R. D. S. (2000). Contrast-sensitive perceptual grouping and object-based attention in the
  laminar circuits of primary visual cortex. Vision Research 40, 1413-1432.
- RDR-095, RDR-096 and its post-mortem; `docs/laminart/rdr-096/ledger.md`; `docs/laminart/rdr-096/summary.png`.

## Revision History

- 2026-12-07: Draft, from RDR-096's close and the mapping audit (ART-7l1h.16).
- 2026-12-08: Gate round 1 — BLOCKED (1 Critical, 7 Significant, 1 ship-blocker(s)); blob `1cd8e9367051`; critique `dyad_rdr/097-gate-critique-2026-12-08-r1`.
