# RDR-097 records

Verdict. Outcome O4, not found. No circuit passed the spread and symmetry measures (S1, S2, R1, R2) at the rest tier, so Phase 3 admitted nothing. V2's T+ from 0.8 and H_V2 from 0.8 stop V2's runaway from rest, but V2's
spread (S2 0.04 to 0.07) and V1's own tail on Fig 4 stay; attention was not tested at larger peaks on any circuit whose runaway had stopped; no lever removed the row split on both figures. The account is in
`docs/rdr/post-mortem/097-laminart-circuit-defects-behind-the-shape-misses.md`; the figures of the RDR are in `docs/rdr/figures/`.

## Contents

- `ledger.md`: the tries ledger. Sections: output layout, the switches, interpretations, "Phase 0 results", "Phase 1: reading", "Phase 2 results", "Phase 2 summary and Phase 3 admission", and "Outcome: O4, not found".
- `phase1-reading.md`: the reading of Raizada & Grossberg 2001, Grossberg & Raizada 2000 and Grossberg & Williamson 2001, with a per-setting table of which settings lie inside the printed values.
- `runs/`: one directory per Phase 0 step, Phase 2 setting and Phase 3 pair (for example `p0-step0-printed`, `p2-tplus-0.8`, `p2-symw`), each run a `.fp64-run.txt` record and a `.fp64-state.gz` end state.
- `scores/`: the scorer's output for each `runs/` directory, one text file each.
- `render_rdr097_figures.py`: draws the RDR's figures.
