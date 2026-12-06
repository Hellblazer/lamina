# CG87 masking field probe (RDR-094, research 3d and measure 2)

Double-precision reproduction of the masking field in Cohen & Grossberg 1987 (Applied Optics 26, eq A25 with
the A20/A21 intersection) and Cohen & Grossberg 1986 (Human Neurobiology, eqs 9-21, Figs 6-16, the same
simulations). F1 has 5 items; F2 holds 4 randomly weighted copies of every 1-, 2- and 3-item subset (100 nodes);
z = 1; learning off.

- `cg87.py`: the field and the figure inputs; `python3 -I cg87.py 50 > run.json` runs 50 seeds of the random
  weights under three sigmoid readings (about 70 s on one core).
- `score.py`: scores a run against the printed figures. `score-50-seeds.out` is the output for
  `run-50-seeds.json.gz`.

Result: CG87's printed f0 = 1, g0 = 16 and CG86's printed f0 = 1, g0 = 0.16 fail both papers' figures.
f0 = 0.16, g0 = 1 (fit on two Fig 3 values) reproduces the held-out Figs 4-7. T2 records:
`dyad_rdr/094-research-3d-cg87-sigmoid-constants`, `dyad_rdr/094-measure-2-cg87-full-field-probe`.
