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

## 205-chunk spike (RDR-094 measure 3)

- `cg87_205.py`: the same field with s! copies of every 1- to 4-item set (205 nodes), all 205 ordered lists
  as inputs; `python3 -I -W ignore cg87_205.py 20 > run.json` (about 35 minutes on one core). An optional
  fourth argument sets the 4-item gradient ratio and runs only the 4-item lists.
- `score_205.py`: set and order scores; `score-205-20-seeds.out` is the output for `run-205-20-seeds.json.gz`.
- `composition_205.py`: 1- to 3-item lists on four field compositions and A21's normalizer per set size;
  output in `composition-205.out`.

Result: the assumption fails. 1-item lists 0/100, 2-item 115/400, 3-item 1200/1200, 4-item 764/2400
set-correct. T2: `dyad_rdr/094-measure-3-cg87-205-spike`.
