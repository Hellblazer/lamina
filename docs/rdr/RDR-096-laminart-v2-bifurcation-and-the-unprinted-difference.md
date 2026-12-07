---
title: "LAMINART's V2 bifurcation: finding what the printed model leaves out"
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

# RDR-096: LAMINART's V2 bifurcation: finding what the printed model leaves out

> Revise during planning; lock at implementation.
> If wrong, abandon code and iterate RDR.
> Prose: see REGISTER.md beside this template. Write for a smart reader who
> may not know the jargon; define terms on first use; simplified, never
> simplistic.

## Problem Statement

RDR-095 ported LAMINART (Raizada & Grossberg 2001, the laminar model of visual areas V1 and V2) onto the laminar
kit and scored it against the paper's figures. The kit is faithful: at every readout its FP32 run agrees with a
separate FP64 copy of the printed equations to 2.4e-5. The figures do not reproduce. For Figs 1b and 3e the
ordering holds: flankers raise the target, and iso < cross < alone. Every amount misses, by 0.03 to 0.10 against
a tolerance of 1e-4. The held-out Figs 4c and 5c miss at all 95 compared samples (T2 `dyad_rdr/095-gate-results`).

The cause was found after scoring. With the printed parameters, V1 on its own holds the background at exactly 0.
V2's layer 2/3 instead completes outward along the bar axis until it covers the lattice. It then drives V1 through
the V2-to-V1 feedback (the V21 term of eqs 14 and 15) and layer 4 (eq 18), lifting V1's background to about 0.2.
The printed V2 scale on the T+ kernel (0.625, p. 26) sits past a bifurcation, a parameter value where the circuit's
behaviour changes kind: the runaway stops between 0.7 and 0.8. Separately, eq 20 with the printed ψ = 0.5 cannot
pull layer 2/3 to 0 next to a bar, which leaves a tail of about 0.13 where Fig 1b draws none. The test
`LaminartV2RunawayTest` (lamina 8be314c) pins both facts.

Changes tried after scoring stop the runaway, but none reproduces the figures. V2 T+ scale 1.0, ψ = 1 and
Γ = 0.3 each stop it; the first leaves the amounts 0.08 off, and the other two lose facilitation. The held-out
figures were spent by RDR-095, so none of these is a result.

So the paper's figures cannot come from its printed circuit at its printed values. Something unprinted differs.
This RDR is the search for it, run so that the answer is tested on figures not used to find it.

### Enumerated gaps to close

#### Gap 1: The unprinted difference is unknown

Candidates, none yet checked against a source:

1. A misprinted or unprinted parameter, V2's T+ scale first (the bifurcation sits between 0.625 and 0.8).
2. The kernels. The paper shows the developed kernels (Grossberg & Williamson 2001) and H only as figures;
   RDR-095 reconstructed them from those figures, with kernel scale R1 set on the colour bars. A kernel shape
   error that moves V2 across the bifurcation would look exactly like this.
3. The readout. The Fig 1b caption ties plotted activity to above-threshold groupings, which suggests [z - Γ]+
   rather than [z]+.
4. The time of readout. RDR-095 found no time that fits better than convergence, which makes this the weakest
   candidate.
5. The authors' simulation code, if it still exists, would settle 1 to 4 at once.

#### Gap 2: No held-out figures remain for this circuit

Any candidate fitted on RDR-095's figures is post hoc. A claim that a candidate is the difference needs figures
that neither RDR has read. Grossberg & Raizada (2000, V1 only) and Raizada & Grossberg (2003) carry LAMINART
figures; neither is in T3.

#### Gap 3: V1's subthreshold tail

With ψ = 0.5, eq 20's drive at z = 0 is at least 0.55 h under one-sided input, so z cannot rest at 0 beside a bar.
Whether the paper intends this, uses a threshold readout that hides it, or prints ψ wrongly is open, and it is
independent of Gap 1's V2 question.

## Relationship to Prior RDRs

RDR-095 built LAMINART on the kit and is the source of every measurement above. Its kit claim stands; only its
figure claim is unreproduced, and that is its recorded Phase 3 result. This RDR changes nothing in the kit. RDR-093
and RDR-094 are not affected.

## Context

### Background

See RDR-095 for the circuit, the stimuli and the readout rule (T2 `dyad_rdr/095-gate-readout`). The mechanism is in
T3 `art-architecture/debug-finding-laminart-v2-runaway-background-z`.

### Technical Environment

lamina (this repo), develop. Gate runs go through `LaminartGateRuns` and `LaminartGateScore` on lab-remote. The
FP64 copy `LaminartEquations` is the reference for any parameter sweep.

## Research Findings

### Investigation

Not started. Phase 1 below is the investigation.

### Key Discoveries

None beyond RDR-095's.

### Critical Assumptions

- The difference is one of Gap 1's candidates, not a defect in the port. Evidence: the kit matches its FP64 copy,
  and the FP64 copy was checked term by term against eqs 1 to 23 in RDR-095. Status: assumed for the port of the
  equations; not yet checked for the kernel reconstruction, which is candidate 2.

## Proposed Solution

### Approach

Three steps, each finished before the next starts.

1. Sources. Bring Grossberg & Raizada (2000), Raizada & Grossberg (2003) and Grossberg & Williamson (2001) into T3.
   Read each for printed parameters, kernels and readout that differ from the 2001 paper. Find out whether the
   authors' simulation code is available. Contacting the authors is a message outside the team and needs Sam.
2. Pre-registration. Write down, before any new run, each candidate the sources support, the figures it will be
   calibrated on (RDR-095's G1 and G3, already read), the held-out figures it must then predict (from step 1's
   papers), and the tolerance. Record it in T2 `dyad_rdr/096-preregistration`.
3. Test. Run each pre-registered candidate through the existing gate harness, scoring held-out figures once.

### Technical Design

No new production code is expected. A candidate is a set of parameter values, a kernel table or a readout rule,
passed to `LaminartGateRuns` as a property. If step 1 finds a printed equation that differs, it is a change to
the LAMINART circuit and its FP64 copy together, test first.

### Decision Rationale

Fitting a parameter on figures already read would produce a match that proves nothing. The candidates are cheap to
run; the expensive part is the held-out set, which is why sources come first.

## Alternatives Considered

### Alternative 1: Adopt V2 T+ = 1.0 and rerun RDR-095's gates

Pros: one run, no new sources. Cons: post hoc on spent figures; leaves amounts 0.08 off anyway. Rejected.

### Briefly Rejected

- Tuning until the figures match: replication engineering, and the held-out set is spent.

## Trade-offs

### Consequences

LAMINART stays at its printed parameters in the kit until a candidate passes held-out figures.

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

Ingest the three papers through DEVONthink (`nx dt index`), read them for differences from the 2001 paper, and
record each difference with page and quote. Look for the authors' code.

### Phase 2: Pre-registration

Write `dyad_rdr/096-preregistration` and have it reviewed before any run.

### Phase 3: Test

Run, score once, report.

### Day 2 Operations

None.

### New Dependencies

None.

## Test Plan

Each candidate runs through `LaminartGateRuns` and `LaminartGateScore`, with the held-out seal asserted the way
RDR-095's was. Any equation change gets a solver test that drives the production class against the FP64 copy.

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
- Raizada, R. D. S., & Grossberg, S. (2003). Towards a theory of the laminar architecture of cerebral cortex.
  Cerebral Cortex, 13, 100-113.
- Grossberg, S., & Williamson, J. R. (2001). A neural model of how horizontal and interlaminar connections of
  visual cortex develop into adult circuits that carry out perceptual grouping and learning. Cerebral Cortex, 11,
  37-58.

## Revision History

- 2026-12-07: Draft, opened from RDR-095's Phase 3 result.
