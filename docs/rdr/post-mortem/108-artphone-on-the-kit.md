# Post-Mortem: RDR-108 ARTPHONE on the kit

## RDR Summary

ARTPHONE (Grossberg, Boardman and Cohen 1997) is a resonance between an item and its list chunk through two
habituative gates, with a gain set by an estimate of the input rate. lamina had no published resonance circuit at
the list-chunk level. The RDR named three gaps: the item and chunk loop on the kit, the rate estimate with its gain,
and tests against Figs. 10, 12 and 13 and the Repp series of Fig. 7.

## Implementation Status

Implemented in four phases, with no kernel, term or layer changed.

- `cortical.artphone` holds the circuit, its parameters and the protocol (schedule, window of eq 10, trial series,
  detection rule).
- `ArtphoneFigureTest` reproduces Figs. 10, 12 and 13 and the gain sweep, with a Runge-Kutta reference and a halved
  step that agree with production to 0.0002 and 0.05 ms.
- `ArtphoneReppTest` (tagged slow) runs the six distributions. The rate estimate is 7.4 to 7.7 percent under the
  paper's fit, inside the 15 percent bound. The no-anchor cluster boundary is 65.0 ms, inside 30 to 80 ms. Every
  curve rises from its shortest to its longest silence.
- `docs/artphone/README.md` has the equations, the kit mapping, the open readings, the results and the six curves.

## Outcomes

No row is registered in the ledger; the tests are port fidelity and ungraded.

| claim | outcome | ledger row id | bead |
| --- | --- | --- | --- |
| The item and chunk loop on the kit reproduces Figs. 10, 12 and 13 and the gain sweep | met | none | lamina-e84.2 |
| The rate estimate is within 15 percent of eq 11 on all six distributions | met | none | lamina-e84.3 |
| The no-anchor cluster boundary is between 30 and 80 ms, and every curve rises with silence | met | none | lamina-e84.3 |
| The cluster boundaries are ordered low, no, high anchor: a tie at 65 ms on the scored seeds, ordered in three further seed and trial conditions | partly met | none | lamina-k52 |

## Criteria changed after acceptance

None.

## What Diverged from the Plan

- One scored row missed. The cluster boundaries were to be ordered low, no, high anchor; they are 50.5, 65.0 and
  65.0 ms. The no-anchor and high-anchor curves are both exactly 0.5 at 65 ms. Whether the tie is the noise draw at
  60 to 70 trials per silence or the model is not known (lamina-k52). No constant, seed or tolerance was changed, so
  `ArtphoneReppTest` fails on that method on every slow run until the bead is settled.
- So the mechanism of Gap 2 is built and tested, and its effect, boundaries that move with the input rate, is
  reproduced in part.
- The geminate boundaries are reported and not scored. Low and no anchor are out of order by 1.4 ms.
- Gate round 1 blocked on three findings. The fix moved the geminate boundaries, their order and the gap from scored
  to reported.
- The build order expected two kit changes. None was needed: the gain is a `RateGate` on r^6 computed by chained
  products, and the rate estimate is a one-cell `Layer6` under a `RateGate`.
- The docs page first lacked the printed equations and the per-silence curves. The close critique found both, and
  both were added before the close.
- The first full build failed one test: `JunctionStructureTest` matched the boundary interpolation in
  `ArtphoneProtocol` as a shunting form. The line is listed in `docs/junctions/outside-writes.tsv`.

## Drift Classification

- Unvalidated assumption: that the detection rule of OR-8 with amplitude 0.1 would separate the cluster curves.
- Missing cross-cutting concern: the junction listing for a new package.
- Scope underestimation: none; the kit changes expected were not needed.

## What Is Left

- lamina-k52: a second seed pair and twice the trials would say whether the 65 ms tie is noise.
- The RDR says the paper's boundary is about 70 ms. That is the listeners' value; the paper's simulated curve
  crosses near 60 ms, as the docs page says.
- The anchor-value reading (shortest silence for low, longest for high) is in the code and on the docs page and is
  not among the RDR's open readings.
- The statement that outside-kit simulations met Step 7 has no recorded result behind it; only the arithmetic of
  finding 7 predicted the 7 percent deficit.
