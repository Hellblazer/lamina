# KG14 masking field probe (RDR-094 measures 4 and 5)

Double-precision model of the masking field and STORE 2 working memory in Kazerounian & Grossberg 2014
(Frontiers in Psychology 5:1053, eqs 1-10, pp. 9-11), learning off, with one chunk per ordered list of 1-4 items
and each item set's chunks taking the permutations of one random vector r (the paper's unsupervised weights).
E, F, L and H are printed nowhere and were calibrated; the paper's own Fig 6A is not reproduced by the printed
base model (measure 4), so results here are for a KG14-shaped field, not a reproduction.

- `kg14.py`: the model; `Field(n_items, max_len, seed)` and `simulate(...)`. Readings where the print is silent
  are named in its docstring.
- `check_fig6a.py` / `check-fig6a.out`: base model against Fig 6A (measure 4).
- `calibrate.py`: the pre-declared calibration (T2 `dyad_rdr/094-measure-5-kg14-calibration-protocol`): `fit`,
  `fit wide`, `fit-out1`, `holdout`, `all`. `choose.py` picks the point; `score_all.py` scores an `all` run.
- Runs: `run-fit.json.gz`, `run-fit_wide.json.gz` (primary reading, no L), `run-fit_out1.json.gz` (off-set items
  inhibit), `run-holdout.json.gz`, `run-all4.json.gz`, `run-all5.json.gz`; summaries in `choose-*.out`,
  `holdout-feasible.out`, `score-all.out`.

Result: the primary reading has no feasible point (best 27/40, widened grid included). With off-set items
inhibiting, a ridge E*H*F ~ 5,600 (any E*L >= .3) selects every list exactly at 64 and 205 chunks; at 516-3,609
chunks the chosen point gets 71/80 prefix trials right (bar 80/80), and no feasible point exceeds 71. Misses there
are a superset with one unpresented item winning late. T2: `dyad_rdr/094-measure-5-kg14-calibration-result`.
