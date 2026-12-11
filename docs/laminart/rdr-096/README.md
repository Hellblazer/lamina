# RDR-096 records

Verdict. Closed inconclusive at the Step 0 power-control stop, as the RDR declared in advance. The harness, the pass rule and Step 0 ran; no candidate was scored. The printed model at the four kernel
readings reproduces RDR-095's FP64 readouts exactly (36 runs), the null and positive controls hold, and the power control fails on every figure: eight kernel draws within the readings' uncertainty pass Fig 1b 0 times,
Fig 1c 0, Fig 3e 2, Fig 4c 1 and Fig 5c 5 (6 of 8 needed). The account is in `docs/rdr/post-mortem/096-laminart-v2-bifurcation-and-the-unprinted-difference.md`.

## Contents

- `ledger.md`: every run and rule, in order: output layout, RDR-095's post-hoc variants, "Step 0 results", the rules fixed before any candidate was scored, the harness and runner rules, and "Tries".
- `step0/`: Step 0 run records. `printed/` holds the printed model at each kernel reading (`CENTRE`, `CEILING`, `FLOOR`, `ZERO_AT_HALF`), `draw-1` to `draw-8` the kernel draws, and `positive-tplus-1.0` the positive control. Each run is a `.fp64.txt` readout with a `-run.txt` record.
- `probes/bistability/`: the probes that showed the printed model has more than one stable state (`summary.txt`).
- `summary.png`, `summary.svg`, `render_summary.py`: the summary figure of the calibration figures and its script.
