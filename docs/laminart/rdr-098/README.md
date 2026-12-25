# RDR-098 records

Verdict. The scorer's outcome is Q4, spread closed: W- at 0.2 of print is the only admitted setting, and from rest it meets S1, S2, R1 and R2 with stable end states, while it breaks the Fig 1b guard G1 (-0.032 against +0.076
printed) and misses G4(a), G5(a) and G5(b). After the cycle critique the result is read as not found: W- x0.2 fails the captions' above-threshold requirements (its Fig 4 line reads about 0.18, its Fig 5 gap cells about 0.10), and under
RDR-097's bar no setting is admitted. From the probe starts every setting holds a stable spread state, so the closure holds only in the rest basin. The account is in `docs/rdr/post-mortem/098-laminart-combined-levers-w-minus-and-stable-states.md`.

Note, 2026-12-25: rescored with activity on the line required as well as none past its end, none of the ten "spread closed" settings passes on either figure, and no saved state does ([on-line/README.md](on-line/README.md)). That page also corrects what the captions are said to require.

## Contents

- `ledger.md`: Phase 0 steps 1 to 5, "Phase 1 summary" with the per-setting tables, and "Phase 2 and outcome".
- `outcome.txt`: the outcome record written by `Rdr098OutcomeTest` from the committed records, including the correction and the record gaps.
- `phase0/`: `controls/` (the stability-check controls and the measured reach), `attention/` (the step 3 blank run and the step 4 line table), `recheck/` (the N values for the printed model and three RDR-097 settings), `rescore/` (`rescore.tsv`, `summary.txt`).
- `phase1/`: `runs/` (one directory per screened setting, such as `p1-a-v1tplus-1.25`, `p1-b-hv1-0.7`, the symmetrised-W pairs and the layer-6-only diagnostic) and `scores/` (one report per setting).
- `phase2/`: `runs/` (`p1-wminus-0.2`) and `scores/` for the confirmation of the admitted setting W- x0.2, with the 3000- and 10000-unit stability checks.
- `on-line/`: the 2026-12-25 rescore of the saved states with activity on the line required.
