# lamina RDRs

RDRs record why the library is built the way it is. `REGISTER.md` is the guide to writing one and `TEMPLATE.md` is the template; `post-mortem/TEMPLATE.md`
is the template for a post-mortem. `figures/` holds the diagrams of RDR-097. The capability scoreboard that sums up their results is in `../README.md`.

## Index

Status and close date are the frontmatter's. The outcome is the post-mortem's account, in one line.

| ID | Title | Status | Closed | Outcome | Post-mortem |
|----|-------|--------|--------|---------|-------------|
| [RDR-093](RDR-093-laminar-cortical-module.md) | Laminar cortical module, proven on a cARTWORD port (faithful at the printed readings, fitted at reading A) | closed | 2026-12-06 | Implemented. The port is faithful at the printed readings; the production default, reading A, is a fit, and all 163 digitized quantities are gated and pass. | [093](post-mortem/093-laminar-cortical-module.md) |
| [RDR-094](RDR-094-list-parse-on-the-laminar-kit-and-selectivity-at-scale.md) | LIST PARSE on the laminar kit, and list-chunk selectivity at scale | closed | 2026-12-06 | Implemented. LIST PARSE eqs 2, 3 and 5 run on the kit; the KG14-shaped field is exact at 205 chunks in sample only; a kit step costs 2.5 to 3.3 times a hand-fused step. | [094](post-mortem/094-list-parse-on-the-laminar-kit-and-selectivity-at-scale.md) |
| [RDR-095](RDR-095-laminart-on-the-laminar-kit.md) | LAMINART on the laminar kit: a second paper, two areas, and the kit changes it forces | closed | 2026-12-07 | Partly implemented. The five kit changes are built and match the FP64 copy to 2.4e-5; the figures do not reproduce at the printed parameters. | [095](post-mortem/095-laminart-on-the-laminar-kit.md) |
| [RDR-096](RDR-096-laminart-v2-bifurcation-and-the-unprinted-difference.md) | LAMINART's figures at the printed parameters: finding the printed or unprinted difference | closed | 2026-12-07 | Closed inconclusive at the Step 0 power-control stop, as pre-declared; no candidate was scored. | [096](post-mortem/096-laminart-v2-bifurcation-and-the-unprinted-difference.md) |
| [RDR-097](RDR-097-laminart-circuit-defects-behind-the-shape-misses.md) | LAMINART's shape misses are in the circuit: V2 runaway, weak attention, and broken symmetry | closed | 2026-12-08 | Outcome O4, not found. No circuit passed the spread and symmetry measures at the rest tier. | [097](post-mortem/097-laminart-circuit-defects-behind-the-shape-misses.md) |
| [RDR-098](RDR-098-laminart-combined-levers-w-minus-and-stable-states.md) | LAMINART's shape misses under combined levers, the text's W- and a stability check | closed | 2026-12-09 | Scorer's outcome Q4 (spread closed from rest for W- x0.2, with the guard on Fig 1b broken); after the cycle critique read as not found. | [098](post-mortem/098-laminart-combined-levers-w-minus-and-stable-states.md) |
| [RDR-099](RDR-099-list-chunk-learning-from-naive-weights-on-the-kit.md) | List-chunk learning from naive weights on the laminar kit | closed | 2026-12-10 | Capability bar met on seeds 5 to 7, supervised, with engineered departures recorded; the planned span runs (Phases 2 and 3) were not run. | [099](post-mortem/099-list-chunk-learning-from-naive-weights-on-the-kit.md) |
| [RDR-100](RDR-100-printed-equations-as-the-spec.md) | Printed equations as the spec: from figure reproduction to fidelity plus qualitative claims | accepted | | Decision: the printed equations are the spec; where print is silent the choice is a recorded reading; figure values are reported and never fitted; no further searches for unprinted parameters. | none yet |
| [RDR-101](RDR-101-laminart-at-twelve-orientations-with-cross-orientation-controls.md) | LAMINART at twelve orientations with Grossberg-school cross-orientation controls | Deferred | | | none yet |
| [RDR-102](RDR-102-list-store-and-recall.md) | List store and recall: KG14 commits a chunk to each list, an outstar reads it back into layer 6, and the motor side replays it | Accepted | | | none yet |
| [RDR-103](RDR-103-laminar-resonance-between-list-chunks-and-working-memory.md) | Laminar resonance between list chunks and working memory | draft | | | none yet |
