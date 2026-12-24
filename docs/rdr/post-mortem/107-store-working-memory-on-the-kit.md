# Post-Mortem: RDR-107 STORE working memory on the kit

## RDR Summary

STORE (Bradski, Carpenter and Grossberg 1994) holds a list of items as activity levels whose pattern records their
order. lamina had no working memory that was a published circuit built from the kit alone. The RDR named three gaps:
STORE 1 on the kit, the decay term of STORE 2 with its bow rule, and tests against the paper's analytic targets.

## Implementation Status

Implemented in three phases, with no kernel, term or layer changed.

- `cortical.store.StoreCircuit` is a `Layer4` and a `Layer6` with additive shunts (e = 0), gated by the input and
  its complement through `RateGate`.
- `StoreFidelityTest` asserts eq 6 and eq 11 at the declared tolerances and scores the bow position on the Fig. 4
  grid: 11 panels scored and one tested as a tie.
- `docs/store/README.md` has the equations, the kit mapping, the open readings and the measured values.

## Outcomes

No row is registered in the ledger; the tests are port fidelity and ungraded.

| claim | outcome | ledger row id | bead |
| --- | --- | --- | --- |
| STORE 1 is built from kit parts with no kit change | met | none | lamina-3mq.1 |
| The total activity reaches the eq 6 asymptote and earlier ratios are preserved (eq 11) within the declared tolerances | met | none | lamina-3mq.2 |
| The bow sits at the Fig. 4 position on the 11 scored panels, and the A = 0.3, B = 0.7 panel is a tie | met | none | lamina-3mq.2 |

## Criteria changed after acceptance

None.

## What Diverged from the Plan

- The panel at A = 0.3, B = 0.7 was first a scored panel. Gate round 1 found that S_1 equals 1 - B exactly there, so
  the bow position is a tie, and it became a tie test before any code was written.
- Eq 23 is not asserted. The test scores the Fig. 4 positions and prints the eq 23 prediction beside them, as Step 6
  declared. The simulated and predicted positions agree on all 12 panels.
- The Phase 1 gate called for both reviews before Phase 2. One ran after Phase 2. Its finding corrected a sentence
  in Failure Modes: halving the step does not detect a step that is too large.
- The check of the docs page that the Phase 3 bead called for left no record. The close critique compared the
  page's numbers with the test reports and they match.

## Drift Classification

- Internal contradiction: the tie panel, caught at the gate.
- Missing failure mode: the step-halving sentence, caught in code review.
- Under-specified architecture: none.

## What Is Left

- The docs page does not state the bow rule in words (first j with S_j >= 1 - B).
- STORE 2 has no eq 11 or asymptote check; the RDR did not declare one.
- `docs/research/corpus/build-order.md` still says STORE needs a new role kernel. It did not.
