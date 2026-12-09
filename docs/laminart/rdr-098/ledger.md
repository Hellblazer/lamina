# RDR-098 ledger

## Phase 0 step 1: stability check controls (ART-3kvd.1.8)

Code: lamina 57c1482. Run on lab-remote (lab-m) 2026-12-09, `Rdr098StabilityControlsTest` and the slow test in
`LaminartRdr098InertnessTest`. Outputs: `phase0/controls/` (one file per case, `controls.tsv`, `reach.txt`).

| Control | Expected | Verdict | Deciding prong | Dropped shares P1 / P2 |
|---|---|---|---|---|
| Synthetic drift, slowest time constant 400 | stable | STABLE | d1 1e-6 to 1.6e-11 | 0 / 0 |
| Synthetic saddle, e-fold 230 | unstable | UNSTABLE | d1 grew 10 times | 0 / 0 |
| Copy saddle, RDR-097 p2-symw Fig 4 rest | unstable | UNSTABLE | d2 (antisymmetric) grew 10 times | 0.227 / 0.459 |
| Copy zero state, blank, attention 0 | stable | STABLE | | 0.334 / 0.333 |
| Copy tightened, p0-step1-v21-0 Fig 4 rest, as saved | same as after | STABLE | | 0.224 / 0.452 |
| Same state continued 3431.9 units to rate 1e-12 | same as before | STABLE | | 0.224 / 0.452 |

Every control gives its stated verdict, so the check passes step 1. The copy saddle is decided by the antisymmetric
perturbation, the row-split mode.

Measured reach (synthetic, 2000 variables, seed 98100, random share of the perturbation): e-fold 400 and 475 read
unstable, 500 to 2000 read undecided. The reach is 475 (bracket 475 to 500), against the RDR's arithmetic 650 for
p = 0.1; a random draw puts about 2.4% of its largest entry on one mode. Unstable modes slower than about 500 read
undecided, which withholds; the substantive critique of the Phase 0 code estimated that modes at or above an e-fold of
about 2100 read stable at 3000 units (A1's stated blind spot). Every later verdict is stated with this reach.

Inertness: with `wMinusScale` at 1, Figs 4 and 5 from rest with attention on and off reproduce the committed records;
44064 state values compared, all bit-identical.

Choices recorded from the Phase 0 code review and critique:
- The guard baseline is RDR-097's printed-model result built from the RDR-096 import plus `p0-step0-printed`
  (`p2-printed` holds no Fig 1 or Fig 3 runs).
- d(0) = 0 or a NaN reads undecided; both are withheld like unstable.
- The blank stimulus is unmirrored (mirroring is keyed on the stimulus name: FIG4, FIG5 and their attention-off forms).
- The blank run's own verdict must be stable for the modulation check to count.
- The Q4 reading is passed explicitly and recorded in the outcome; board ask `rdr098-q4-10000` is open.
- Perturbation entries that would cross a bound are dropped with their mirror partners; on copy states 22% to 46% are
  dropped (m and s at 0), so directions out of the quiescent region are sampled less. The shares are stated with every
  verdict.
