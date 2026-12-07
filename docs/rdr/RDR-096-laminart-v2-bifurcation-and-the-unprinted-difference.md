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

RDR-095 ported LAMINART (Raizada & Grossberg 2001, the laminar model of visual areas V1 and V2) onto the laminar
kit and scored it against the paper's figures. The kit expresses RDR-095's reading of the equations: the Phase 1 to 3
expression and mutation tests pass, and at every readout the FP32 kit agrees with an FP64 copy of that reading to
2.4e-5. The figures do not reproduce. For Figs 1b and 3e the ordering holds: flankers raise the target, and
iso < cross < alone. Every amount misses, by 0.03 to 0.10 against a tolerance of 1e-4; the three Fig 3e bars are each
about 0.095 low. The held-out Figs 4c and 5c miss at all 93 compared samples: the model is low inside the line and on
the segments, and high past the line ends (T2 `dyad_rdr/095-gate-results`). The verdicts hold at all four kernel
readings RDR-095 ran (CENTRE, FLOOR, CEILING, ZERO_AT_HALF), so kernel digitization error within one bin does not
explain them.

A diagnosis after scoring, on Fig 1 low contrast only, explains part of this. V1 on its own holds the background at
exactly 0. With V2, V2's layer 2/3 completes outward along the bar axis, and drives V1 through the V2-to-V1 feedback
(the V21 term of eqs 14 and 15) into layer 4 (eq 18), lifting V1's background to about 0.2. Of four V2 T+ scales
sampled, the converged state changes kind between 0.7 and 0.8; the printed 0.625 (p. 26) is on the runaway side.
Separately, eq 20 with the printed ψ = 0.5 cannot pull layer 2/3 to 0 beside a bar, which leaves a tail of about 0.13
where Fig 1b draws none. `LaminartV2RunawayTest` (lamina 8be314c) pins the V1 effect.

That explains Fig 1b's floors. It does not explain the amounts, which are low on Figs 3, 4 and 5 where a raised
background would push them up. Changes tried after scoring stop the runaway but reproduce no figure: at V2 T+ scale
1.0 the Fig 1 amounts are about 0.13 high, ψ = 1 and Γ = 0.3 lose facilitation. The held-out figures were spent by
RDR-095, so none of these is a result.

So the figures cannot come from RDR-095's reading at the printed values. Either the reading is wrong somewhere the
paper prints, or something unprinted differs. This RDR is the search, run so that the answer is tested on figures not
used to find it.

### Enumerated gaps to close

#### Gap 1: The difference is unknown

Candidates, none yet checked against a source:

1. The layer 6 to layer 4 path (RDR-095 Gap 5). Fig 4's caption calls it a "modulatory on-center off-surround"
   path, and so does Grossberg (2021, Fig 34, in T3); eq 17 writes it as a driving term, and RDR-095 built the
   equation. The runaway reaches V1 through exactly this path. A modulatory path cannot create V1 activity without
   bottom-up input, so this reading alone could remove the background. RDR-095's risk section named it as the next
   question after a held-out failure.
2. RDR-095's own readings of the printed equations, each a choice the paper does not fix: the eq 3 index correction
   ((q - j) for the printed (q - i)), eq 7's indexing, a kernel entry of 0 read as outside the support, the
   orientation and rot90 conventions, the T matrix's r-to-k indexing, the Gaussian normalisation, the front-end
   constants C1, C2 and Γ whose pages are inferred and not read on the image, and the lattice: its extent (equal to
   the plotted range) and its boundary (W+ truncated at the edge).
3. A misprinted or unprinted parameter, V2's T+ scale first.
4. The kernels. The paper shows the developed kernels and H only as figures; RDR-095 reconstructed them from those
   figures. A kernel shape error that moves V2 across the change between 0.7 and 0.8 would look like this.
5. The readout. The Fig 1b caption ties plotted activity to above-threshold groupings, which suggests [z - Γ]+
   rather than [z]+.
6. The time of readout. RDR-095 checked this on Fig 1 low only, and found no time that fits better than convergence.
7. The authors' simulation code, if it still exists, would settle most of these at once.

#### Gap 2: The amounts on Figs 3, 4 and 5 are low, and nothing explains it

A uniform shortfall of about 0.095 on all three Fig 3e bars, and low line and segment values on Figs 4c and 5c, run
the other way from the runaway. No diagnosis covers them yet. Any candidate in Gap 1 must account for both.

#### Gap 3: No held-out figures remain for this circuit

Any candidate fitted on RDR-095's figures is post hoc. A claim that a candidate is the difference needs figures that
neither RDR has read. Grossberg & Raizada (2000, V1 only) and Raizada & Grossberg (2003) carry LAMINART figures.
Raizada & Grossberg (2003) is in DEVONthink but not indexed in T3; Grossberg & Raizada (2000) is in neither.

#### Gap 4: V1's subthreshold tail

With ψ = 0.5, eq 20's drive at z = 0 is at least 0.55 h under one-sided input, so z cannot rest at 0 beside a bar.
Whether the paper intends this, uses a threshold readout that hides it, or prints ψ wrongly is open, and it is
independent of the V2 question.

## Relationship to Prior RDRs

RDR-095 built LAMINART on the kit and is the source of every measurement above. Its kit claim stands; its figure
claim is unreproduced, and that is its recorded Phase 3 result. RDR-095 Gap 5 (the layer 6 to 4 reading) is carried
here as candidate 1. Candidate 1 would need a modulatory slot on the layer 4 role, a kit change RDR-095 named and did
not build. RDR-093 and RDR-094 are not affected unless that kit change is made.

## Context

### Background

See RDR-095 for the circuit, the stimuli and the readout rule (T2 `dyad_rdr/095-gate-readout`). The diagnosis is in
T3 `art-architecture/debug-finding-laminart-v2-runaway-background-z`, and the post-hoc variants are in T2
`dyad_rdr/095-gate-results`.

### Technical Environment

lamina (this repo), develop. Gate runs go through `LaminartGateRuns` and `LaminartGateScore` on lab-remote. The
FP64 copy `LaminartEquations` takes named mutations; the gate runner has no hook for parameter or readout variants
yet.

## Research Findings

### Investigation

Not started. Phase 1 below is the investigation.

### Key Discoveries

None beyond RDR-095's.

### Critical Assumptions

- The kit is not the problem: it expresses RDR-095's reading (Phase 1 to 3 tests, FP64 agreement). Status: verified
  for the kit against the reading. The reading itself is not verified; that is candidate 2, not an assumption.

## Proposed Solution

### Approach

Three steps, each finished before the next starts.

1. Sources. Index Raizada & Grossberg (2003) in T3, acquire and index Grossberg & Raizada (2000), and check that
   Grossberg & Williamson's developmental-kernel paper is indexed under its own title (a T3 copy is reported under
   another catalogue title; RDR-095 cites it as 2000 and as not in T3). Read each for printed parameters, kernels,
   readouts and path descriptions that differ from RDR-095's reading. Find out whether the authors' simulation code
   is available. Contacting the authors is a message outside the team and needs Sam.
2. Pre-registration. Before any new run, write down each candidate the sources support, what it predicts on the
   calibration figures (RDR-095's G1 and G3, already read), the held-out figures it must then predict (from step 1's
   papers), and the tolerance. RDR-095's sigma of 1e-4 is a digitization bound, and the best post-hoc variant sits
   near 0.085, so the pre-registration also states whether a candidate that closes most of the gap counts, and by
   what measure. Record it in T2 `dyad_rdr/096-preregistration`.
3. Test. Run each pre-registered candidate through the gate harness, scoring the held-out figures once.

### Technical Design

Candidates 3 to 6 need a variant hook in `LaminartGateRuns` (parameters, kernel table, readout rule), built test
first. Candidate 1 is a kit change (a modulatory slot on layer 4), designed in its own step with its FP64 copy and
solver test. Candidate 2 changes are corrections to the LAMINART circuit and its FP64 copy together, test first.

### Decision Rationale

Fitting on figures already read would produce a match that proves nothing. The candidates are cheap to run; the
expensive part is the held-out set, which is why sources come first.

## Alternatives Considered

### Alternative 1: Adopt V2 T+ = 1.0 and rerun RDR-095's gates

Pros: one run, no new sources. Cons: post hoc on spent figures; the Fig 1 amounts are then about 0.13 high, and it
does nothing for Gap 2. Rejected.

### Briefly Rejected

- Tuning until the figures match: replication engineering, and the held-out set is spent.

## Trade-offs

### Consequences

LAMINART stays at RDR-095's reading in the kit until a candidate passes held-out figures.

### Risks and Mitigations

- No source settles it. Then the result is a negative one, recorded the way RDR-092's was.
- The new papers' figures use different stimuli. Then the stimuli are built test first, as RDR-095's were.

### Failure Modes

A candidate fits calibration and misses held out: recorded as a miss, not retuned.

## Implementation Plan

### Prerequisites

RDR-095 closed with its Phase 3 result recorded.

### Minimum Viable Validation

One candidate, pre-registered, scored on one held-out figure that neither RDR has read.

### Phase 1: Sources

Index the papers (DEVONthink, `nx dt index`), read them for differences from RDR-095's reading, and record each
difference with page and quote. Look for the authors' code.

### Phase 2: Pre-registration

Write `dyad_rdr/096-preregistration` and have it reviewed before any run.

### Phase 3: Test

Build the variant hook, run, score once, report.

### Day 2 Operations

None.

### New Dependencies

None.

## Test Plan

Each candidate runs through `LaminartGateRuns` and `LaminartGateScore`, with the held-out seal asserted the way
RDR-095's was. Any equation or kit change gets a solver test that drives the production class against the FP64 copy.

## Validation

### Testing Strategy

As in RDR-095: calibration, then held out, with the FP32 treatment stated before scoring.

### Performance Expectations

Each gate run takes minutes on lab-remote; not a concern.

## Finalization Gate

Not yet written; this RDR is a draft.

### Contradiction Check

### Assumption Verification

### Scope Verification

### Cross-Cutting Concerns

### Proportionality

## References

- Raizada, R. D. S., & Grossberg, S. (2001). Context-sensitive binding by the laminar circuits of V1 and V2.
  Visual Cognition, 8, 431-466.
- Grossberg, S., & Raizada, R. D. S. (2000). Contrast-sensitive perceptual grouping and object-based attention in
  the laminar circuits of primary visual cortex. Vision Research, 40, 1413-1432.
- Raizada, R. D. S., & Grossberg, S. (2003). Towards a theory of the laminar architecture of cerebral cortex:
  computational clues from the visual system. Cerebral Cortex, 13, 100-113.
- Grossberg, S., & Williamson, J. R. (2001). A neural model of how horizontal and interlaminar connections of
  visual cortex develop into adult circuits that carry out perceptual grouping and learning. Cerebral Cortex, 11,
  37-58.
- Grossberg, S. (2021). Conscious Mind, Resonant Brain. Oxford University Press.

## Revision History

- 2026-12-07: Draft, opened from RDR-095's Phase 3 result.
- 2026-12-07: Revised after the .11 critique: the layer 6 to 4 reading and RDR-095's own readings added as
  candidates; the amount misses made their own gap; the runaway scoped to Fig 1; tolerance question added.
