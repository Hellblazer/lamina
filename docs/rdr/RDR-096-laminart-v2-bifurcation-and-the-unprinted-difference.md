---
title: "LAMINART's figures at the printed parameters: finding the printed or unprinted difference"
id: RDR-096
type: Architecture
status: draft
priority: medium
author: Hal Hildebrand
reviewed-by:
created: 2026-12-07
accepted_date:
related_issues: [ART-7l1h, ART-q1c2.2.11]
---

# RDR-096: LAMINART's figures at the printed parameters: finding the printed or unprinted difference

> Revise during planning; lock at implementation.
> If wrong, abandon code and iterate RDR.
> Prose: see REGISTER.md beside this template. Write for a smart reader who
> may not know the jargon; define terms on first use; simplified, never
> simplistic.

## Problem Statement

RDR-095 ported LAMINART, the laminar model of visual areas V1 and V2 in Raizada & Grossberg (2001), onto the laminar
kit (lamina's library of cortical layer populations and pathways), and scored it against the paper's figures. Each
area has layers 6, 4 and 2/3; layer 2/3 cells (z) group collinear edges, and the figures plot their activity along
cross-sections. The kit expresses RDR-095's reading of the printed equations: the Phase 1 to 3 expression and
mutation tests pass, and at every readout the FP32 kit agrees with an FP64 copy of that reading to 2.4e-5.

The figures do not reproduce. Against the paper's curves (digitized to a tolerance of 1e-4), Figs 1b and 3e match on
ordering (flankers raise the target; a target among iso-oriented bars is weaker than among cross-oriented bars, which
is weaker than alone) and miss every amount by 0.03 to 0.10. The held-out Figs 4c and 5c miss at all 93 compared
samples. RDR-095 ran four readings of the digitized kernels (CENTRE, the bin's centre; FLOOR and CEILING, its edges;
ZERO_AT_HALF, a zero entry read as half a bin): no verdict changes between them (T2 `dyad_rdr/095-gate-results`,
files in `docs/laminart/gates-results/`).

A diagnosis after scoring, on Fig 1 low contrast, explains the background floors of Fig 1b. V1 alone holds the
background at exactly 0. With V2, V2's layer 2/3 completes outward along the bar axis to the lattice ends and drives
V1 through the V2-to-V1 term (V21, eqs 14 and 15) into layer 4 (eq 18), lifting V1's background to about 0.2.
Without V21, V2 still completes and V1 stays exactly 0 (`LaminartV2RunawayTest`, lamina a2f968e). Of the V2 T+ scales
tried (printed 0.625, then 0.7, 0.8, 0.9, 1.0), the converged state changes between 0.7 and 0.8; at 0.7 it runs away
in the flankers case only. These sweeps were run on the FP64 copy during diagnosis and their outputs are recorded
only in T2; they are not reproducible from the repo.

The floors are not the whole failure. The amount and shape misses on Figs 3, 4 and 5 run partly the other way and
nothing explains them yet (Gap 2). This RDR is the search for the difference, printed or unprinted, run so that a
positive result means something.

### Enumerated gaps to close

#### Gap 1: The difference is unknown, and the cheap diagnostics have not been run

The candidates, ordered in the Approach, include RDR-095's own readings of the equations, parameters and kernels that
the paper prints only as figures, a source discrepancy in the interneuron drive, a mirror asymmetry in the digitized
kernels, the lattice boundary, the readout and its time, and the authors' code. Several can be separated on the FP64
copy in minutes, without a new source, and none has been.

#### Gap 2: The amount and shape misses on Figs 3, 4 and 5 are unexplained

Fig 3e: all three bars are low at every kernel reading, by 0.077 to 0.124. Fig 4c: inside the line the model is flat at
about 0.15 to 0.16 over cells 14 to 36, where the paper decays from 0.27 to 0.12, and it is high over cells 37 to 44,
where the paper falls to 0.03. Fig 5c: the model keeps the segment and gap period, at about 60% of the paper's
amplitude, with segments 0.28 to 0.32 against 0.42 to 0.57 and gaps low as well. A raised background (Gap 1's runaway)
explains none of this. Any explanation must account for the shapes as well as the floors.

Attention is part of this gap. In RDR-095's close (`LaminartAttentionEffectTest`, FP64 copy, the printed peak 0.02
against 0), attention produces no net or decaying enhancement: on Fig 5 its whole effect is a suppression of at most
0.047 near the attended end, and on Fig 4 it reorganizes the converged state along the whole line, from -0.133 to
+0.096. The paper's text calls attention's enhancement "purely subthreshold", which needs the layer 6 to 4 balance of
candidate A1. Under research 3's G5 criterion the model's gaps (0.055 to 0.077) sit below its own background past the
line end (0.16 to 0.21), so the gaps are not filled.

#### Gap 3: No held-out figures are identified, and none are digitized or sealed

All of RDR-095's figures are read: 1b, 3e, 4c, 5c, and 1c (digitized and printed as an observation). Raizada &
Grossberg (2003), in T3 (catalog 1.12.344, dated 2002 there; version to check against DOI 10.1093/cercor/13.1.100),
reprints its simulation figures from Grossberg & Raizada (2000), a V1-only model; those are time-courses, not
equilibrium cross-sections, and one (the Polat contrast crossover) is the same experiment as Fig 1. Raizada &
Grossberg (2001) Fig 2 (De Weerd) has a model curve RDR-095 judged not separable in the caption. Whether any figure
exists that was made with the same parameters as the 2001 paper is unknown.

#### Gap 4: A tolerance of 1e-4 cannot be met by any reading of the digitized kernels

The kernels are digitized from 6-bit figure images. Across the four kernel readings, single readout cells move by
0.006 to 0.073 (Fig 1b with-flankers cell 17: 0.224, 0.287, 0.229, 0.297; Fig 3e iso: 0.0995, 0.1175, 0.0920, 0.0820).
A 1e-4 tolerance bounds the reading of the paper's curve, not the model's uncertainty from its kernels; even the true
circuit could not pass it. A pass rule must account for the kernel spread before a candidate can mean anything.

## Relationship to Prior RDRs

RDR-095 built LAMINART on the kit and is the source of every measurement above. Its kit claim stands; its figure
claim is unreproduced, and that is its recorded Phase 3 result. RDR-095 Gap 5 (the layer 6 to 4 path, called
modulatory in the text and driving in eq 17) is carried here as candidate A1, reframed: the paper makes the path
modulatory by balance inside eq 17, not by a gate. Any kit change found necessary goes through the K-record process
with a view from RDR-094's owner, as RDR-095's did. RDR-093 and RDR-094 are not affected unless that happens.

## Context

### Background

See RDR-095 for the circuit, the stimuli and the readout rule (T2 `dyad_rdr/095-gate-readout`: V1 layer 2/3 z
rectified at 0, [z]+, over the bar cross-section). The diagnosis is in T3
`art-architecture/debug-finding-laminart-v2-runaway-background-z`; the post-hoc sweeps are in T2
`dyad_rdr/095-gate-results`.

### Technical Environment

lamina (this repo), develop. `LaminartEquations` is the FP64 copy; it takes named mutations (five today) and is where
every candidate is first tested. `LaminartGateRuns` and `LaminartGateScore` run and score the FP32 kit on lab-remote.

## Research Findings

### Investigation

Read for this draft (via T3, critique `ART/critique-c5ef6b9-ART-7l1h-2026-12-07`): the 2001 paper's eqs 17 to 23,
parameter text and the layer 6 to 4 passages; Grossberg & Williamson (2001) eq 25 and its outstar account of T+;
Grossberg (2021) on balanced excitation and inhibition; the 2003 paper's figure captions.

### Key Discoveries

- Raizada & Grossberg (2001) describe the layer 6 to 4 on-centre as "inhibited down into being modulatory by the
  overlapping and broader off-surround" (T3 chunk 1a91873c), and attention's enhancement as "purely subthreshold"
  for the same reason (chunk 60168e1d). Modulation is a property of the balance in eq 17, not a separate gate.
  Grossberg (2021) states the excitatory and inhibitory signals are "approximately the same size" (chunk a79f38ea).
- In RDR-095's run, V2 layer 4 y is 0.63 at the lattice ends against 0.09 in the interior (T3 debug finding): the
  off-surround is truncated at the edge, so the balance fails there.
- Grossberg & Williamson (2001) drive the layer 4 interneuron m with a quadratic term in x (eq 25, chunk cd8c2bb4),
  where Raizada & Grossberg (2001) eq 19 prints a linear η⁻x. Grossberg & Williamson state the excitation dominates
  when layer 6 activity is low, which is the lattice-end case. Inferred, not yet run.
- Grossberg & Williamson derive T+ from the apical excitation sum by outstar learning, which gives a way to compute
  V2's T+ from H_V2 instead of treating 0.625 as a free scale (critique observation; not checked).
- RDR-095's Fig 1 readouts are mirror-asymmetric on a mirror-symmetric stimulus (with flankers, cell 11 is 0.345 and
  its mirror cell 24 is 0.190), and the asymmetry changes between kernel readings. 22 of 169 W+ kernel cells differ
  under reflection (T2 `dyad_rdr/095-gate-results`). Under FLOOR and ZERO_AT_HALF the centre cells read symmetric
  (0.287 and 0.287; 0.297 and 0.297), so the asymmetry follows the kernel reading. RDR-095's FP64 copy shares the
  kernel assembly (rot90, the r to k assignment) with the kit, so a convention error there is invisible to its
  equivalence tests; one found here reopens RDR-095's kit claim.
- Grossberg & Williamson (2001) is in T3 as catalog 1.12.304 under wrong metadata (title, author, DOI of a Carpenter
  TiCS paper); Raizada & Grossberg (2003) is 1.12.344. Grossberg & Raizada (2000) is not in T3.

### Critical Assumptions

- The kit is not the problem: it expresses RDR-095's reading (Phase 1 to 3 tests, FP64 agreement). Status: verified
  for the kit against the reading (T2 `dyad_rdr/096-research-1`, `-4`). The reading itself is not verified; that is
  candidate family A, not an assumption. The FP64 copy shares the kernel assembly with the kit, so a convention error
  found by A3 or A6 reopens this assumption and RDR-095's kit claim.
- A held-out figure made with the 2001 parameters exists. Status: unverified; Phase 2 decides it, and the plan has a
  branch for its absence (`dyad_rdr/096-research-5`).

## Proposed Solution

### Approach

Test cheap things first and decide the pass rule before any candidate is scored.

Candidates, in the order they are run. Each names its free parameters; "none" means a discrete reading.

- A. Diagnostics on the FP64 copy (no new source; each a named variant of `LaminartEquations`):
  1. Layer 6 to 4 balance: y as a function of x with the top-down term C = 0, interior against lattice edge, with
     eq 19's linear m drive and with Grossberg & Williamson's quadratic drive. Free parameters: none.
  2. Lattice boundary: pad the lattice so no kernel is truncated at the plotted range, and read the same cells. Free
     parameters: none (pad width set by the largest kernel radius).
  3. Mirror asymmetry: symmetrize W+ and W- under reflection; and read the kernels as correlation instead of
     convolution. Free parameters: none.
  4. Readout time on all nine stimuli (RDR-095 ran it on Fig 1 low only). Free parameters: one (time), fitted on
     calibration only.
  5. Eq 21 without the sum over r (RDR-095 chose a sum where none is printed). Free parameters: none.
  6. The remaining class I readings of RDR-095, each separately: eq 3's index correction, eq 7's indexing, a kernel
     entry of 0 as outside the support, the T matrix's r-to-k indexing, the Gaussian normalisation. Free
     parameters: none.
- B. Parameters (after A, only where A points):
  1. V2's T+ scale, or T+ computed from H_V2 by the outstar account. Free parameters: one, or none if computed.
  2. ψ in eq 20 (the subthreshold tail beside each bar, 0.13 at ψ = 0.5, matters only to a [z]+ readout and moves
     with ψ). Free parameters: one.
- C. Readout: [z - Γ]+ in place of [z]+. Free parameters: none. It can only lower values, so it is tested only in
  combination with a candidate that raises them.
- D. Sources: the authors' code, if it exists; Grossberg & Raizada (2000) for printed differences.

Combinations of two candidates are in scope where A's diagnostics name both (the nearest post-hoc result was a pair).
Larger combinations are out of scope; if only a larger combination could work, the result is reported as
inconclusive, not negative.

### Pass rule (decided before any candidate is scored)

- Tolerance per sample: the digitized value must lie inside the candidate's kernel envelope (its minimum to maximum
  over the four kernel readings) widened by its FP32 readout error and the 1e-4 digitizing sigma.
- Shape criteria, which survive the kernel spread: every ordering of RDR-095's G1 and G3; Fig 4c's peak within two
  cells of the paper's and a monotone decay after it; Fig 5c's segment and gap cells in the paper's period.
- Fitting: free parameters are fitted on the calibration set only, which is every figure RDR-095 read (1b, 1c, 3e,
  4c, 5c). The count of fitted parameters is reported with every result.
- Held out: a candidate counts as found only if it passes at least two independent held-out figures (Gap 3) by the
  tolerance and the shape criteria. One held-out figure is reported as consistent, not found.
- Every candidate and combination run is reported, with its result, so the number of tries is visible.

### Technical Design

Each candidate is a named variant of the FP64 copy, test first, with a test that it changes only what it names. A
candidate that passes on the FP64 copy is then built in the kit; a kit change goes through the K-record process.
Held-out figures get RDR-095's treatment: geometry checked on the page image, stimuli built test first, values
digitized with a provenance record, files sealed by hash before any run reads them.

### Decision Rationale

The FP64 diagnostics cost minutes and separate several candidates at once; sources and digitizing cost days. Deciding
the pass rule first, from the kernel spread already measured, is what stops a near miss being called a match.

## Alternatives Considered

### Alternative 1: Adopt V2 T+ = 1.0 and rerun RDR-095's gates

Pros: one run. Cons: fitted on spent figures; Fig 1 amounts are then about 0.13 high; does nothing for Gap 2.
Rejected.

### Alternative 2: A modulatory gate on layer 4 (RDR-095 Gap 5 as first framed)

Pros: would stop V2 creating V1 activity without bottom-up input. Cons: the paper makes the path modulatory by
balance, not by a gate (Key Discoveries), so a gate is a different model; it needs a kit change shared with RDR-094.
Rejected unless A1 shows the balance cannot hold at any reading the paper supports.

### Briefly Rejected

- Tuning until the figures match: replication engineering, and the calibration set is the only data.

## Trade-offs

### Consequences

LAMINART stays at RDR-095's reading in the kit until a candidate is found by the pass rule.

### Risks and Mitigations

- No held-out figure with the 2001 parameters exists. Then candidates are fitted and reported on the calibration set
  only, labelled as calibration fits, and the RDR closes without a "found" claim.
- No source or diagnostic settles it. Then the result is negative for the candidates tried, recorded as RDR-092's was.

### Failure Modes

A candidate passes calibration and misses held out: recorded as a miss, not retuned.

## Implementation Plan

### Prerequisites

RDR-095's Phase 3 result recorded (done, lamina 0ff24c0 and b076ba5); RDR-095 closed.

### Minimum Viable Validation

Candidates A1 to A6 run on the FP64 copy, each reported against the calibration set by the pass rule's tolerance and
shape criteria.

### Phase 1: Diagnostics (FP64 copy)

Run A1 to A6 as named variants, test first. Commit each variant's output under `docs/laminart/rdr-096/`, so every
number is reproducible. Also commit the reproduction of RDR-095's post-hoc T+ and ψ sweeps.

### Phase 2: Sources and held-out figures

Fix catalog 1.12.304's metadata; check 1.12.344's version against its DOI. Acquire Grossberg & Raizada (2000) (a
download, with Sam's yes). Ask Sam whether to contact the authors for code (a message outside the team). For each
candidate figure: decide which candidates it can test (a V1-only figure tests only V1 candidates); check geometry on
the page image; build the stimulus test first; digitize with a provenance record; seal by hash. If fewer than two
held-out figures result, take the Risks branch.

### Phase 3: Pre-registration

Write T2 `dyad_rdr/096-preregistration`: each candidate or pair from Phase 1 and the sources, its fitted parameters,
its calibration result, its predictions for each held-out figure, and the pass rule above. Review before any
held-out file is read.

### Phase 4: Held-out test

Score each pre-registered candidate once on the held-out figures, on the FP64 copy and then on the kit.

### Phase 5: Kit change (only for a found candidate)

If the found candidate needs a kit change, write its K-record, get RDR-094's view, build it test first, and rerun
the cARTWORD, LIST PARSE and KG14 bit-identity tests.

### Day 2 Operations

None.

### New Dependencies

None.

## Test Plan

Each variant: a test that it changes only what it names (the other mutations' outputs unchanged), and a solver test
for any equation change that drives the production class against the FP64 copy. Held-out files: seal hashes asserted
before parsing, as in `LaminartGateScore`.

## Validation

### Testing Strategy

Diagnostics on the FP64 copy, calibration scored by the pass rule, held out scored once.

### Performance Expectations

Each FP64 run takes minutes; not a concern.

## Finalization Gate

### Contradiction Check

RDR-095's text and this RDR agree on the measurements: both cite `dyad_rdr/095-gate-results`, the attention probe and
the runaway test, and the numbers here are copied from those files. The one tension is the calibration set: Figs 4c
and 5c were RDR-095's held-out figures and are calibration here, because they have been read. The pass rule says so,
and nothing here treats them as held out.

### Assumption Verification

Five research records (`dyad_rdr/096-research-1` to `-5`). Two are verified by spike (the runaway mechanism; RDR-095's
measured misses, spreads, mirror asymmetry and attention result). One is documented from the papers (the layer 6 to 4
balance). Two are assumed: that the Grossberg & Williamson m drive and T+ derivation matter here (research 3; Phase 1
candidates A1 and B1 test them), and that held-out figures made with the 2001 parameters exist (research 5; Phase 2
decides it, with the Risks branch if not). The assumed records need the author's acknowledgement before accept.

### Scope Verification

In scope: the FP64 diagnostics A1 to A6, B1, B2 and C, singly and in pairs; the sources and held-out figures; one
pre-registered held-out test; a kit change only for a found candidate. Out of scope: larger combinations (reported as
inconclusive), G2 as a gate (Fig 1c is calibration), and any change to RDR-095's recorded result.

### Cross-Cutting Concerns

A found candidate that needs a kit change goes through the K-record process with RDR-094's view and reruns the
cARTWORD, LIST PARSE and KG14 bit-identity tests (Phase 5). Phase 1 outputs are committed under
`docs/laminart/rdr-096/` so every number is reproducible. A download and a message to the authors each need the RDR
owner's approval.

### Proportionality

Phase 1 is hours of FP64 runs and decides whether Phases 2 to 5 are needed at their full size: a mundane cause (the
lattice edge, the kernel orientation) found there may need only a confirming held-out figure. LAMINART is a dependency
for later vision work on the kit, so reproducing the figures is required, not optional.

## References

- Raizada, R. D. S., & Grossberg, S. (2001). Context-sensitive binding by the laminar circuits of V1 and V2.
  Visual Cognition, 8, 431-466.
- Grossberg, S., & Raizada, R. D. S. (2000). Contrast-sensitive perceptual grouping and object-based attention in
  the laminar circuits of primary visual cortex. Vision Research, 40, 1413-1432. (Not in T3.)
- Raizada, R. D. S., & Grossberg, S. (2003). Towards a theory of the laminar architecture of cerebral cortex:
  computational clues from the visual system. Cerebral Cortex, 13, 100-113. (T3 catalog 1.12.344.)
- Grossberg, S., & Williamson, J. R. (2001). A neural model of how horizontal and interlaminar connections of
  visual cortex develop into adult circuits that carry out perceptual grouping and learning. Cerebral Cortex, 11,
  37-58. (T3 catalog 1.12.304, under wrong metadata.)
- Grossberg, S. (2021). Conscious Mind, Resonant Brain. Oxford University Press.

## Revision History

- 2026-12-07: Draft, opened from RDR-095's Phase 3 result.
- 2026-12-07: Revised after the .11 critique: the layer 6 to 4 reading and RDR-095's own readings added as
  candidates; the amount misses made their own gap.
- 2026-12-07: Revised after its own critique (`ART/critique-c5ef6b9-ART-7l1h-2026-12-07`): held-out figures
  re-sourced, with a digitize-and-seal phase and a branch for their absence; a pass rule from the kernel spread, with
  shape criteria, fitted-parameter counts and two held-out figures; candidate 1 reframed as the layer 6 to 4 balance;
  m drive, mirror asymmetry and eq 21 readings added; candidates ordered, FP64 diagnostics first; the ψ tail merged
  into the candidates; Gap 2 restated from the files.
