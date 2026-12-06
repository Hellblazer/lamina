# RDR-093 research 6-8: why the port misses the digitized time course

Scripts behind RDR-093's "Where the quantitative misses come from (research 6-8; measured, fitted and inferred)" section and T2 `dyad_rdr/093-research-7-input-drive`
and `dyad_rdr/093-research-8-zl-law`. Run each from this directory (`python3 <script>.py`); they read `../data/`.

- `input_drive.py`: the time unit measured with no input assumed (10.25, 10.75 and 9.5 ms per unit by trace), then
  the input fitted to each of the eight pulses and the Fig 7 noise segment of Figs 3, 5, 6 and 7 at 10 ms per
  unit (research 7: 0.0475-0.05 per pulse and 0.0075 for the noise, not the plotted 0.1). Recorded output:
  `input_drive.out` (under 2 s).
- `readings.py`: scores candidate readings against `../probe/expected.tsv`'s 60 rows; writes `readings.tsv`.
- `noise_seeds.py`: random-noise restoration over seeds 1-20 for the printed reading, the f2 pair and reading A,
  with numpy draws (the Java test uses other draws, so counts agree in kind, not seed for seed). Recorded output:
  `noise_seeds.out` (about 1.5 minutes).
- `holdout_noise.py`: the held-out check of Reading A as built, Fig 6's noise-only items (digitized after A was
  selected) against the printed reading and the rivals; output `holdout_noise.out` (seconds).
- `cp3.py`: the probe with every reading as a run parameter (`selfarg='C'` is eq 17's prose self term;
  `zldrive='gL'` depletes Z^L by [C - gamma_L]+). Reading A is
  `run(..., ms_per_unit=10, selfinc=False, amp=.05, selfarg='C', zldrive='gL')`. Its default dt is 0.005; the
  committed probe (`../probe/cartword_probe.py`) and production use 0.0025, which shifts the final items of
  Figs 6 and 7 by about 1 ms, so millisecond figures from these scripts differ from the committed probe's by that.
- `score.py`: the scorer of 122 digitized quantities of Figs 3, 5, 6 and 7 (±10 ms, ±0.02), at the readings given as
  keyword arguments; `invert/fwd.py` uses it for the 122/122 of reading A.
- `sweep/`: the forward sweep over structural readings that found reading A (its README).
- `invert/`: eq 17 inverted for the self term from the digitized traces, and the gate-law fits (its README).
- `holdout.py`, `early2.py`, `ctrl.py`, `sweep*.py`, `late.py`, `noise.py`, `fit_time_unit.py`:
  research 6's exploration (amplitude and Z^L sweeps under the printed f2(C Z) form), kept for the record.

Recorded outputs: `readings.tsv`, `input_drive.out`, `noise_seeds.out`, `holdout_noise.out`, `sweep/family_table.tsv`, `sweep/robust.tsv`,
`invert/recovered_ZL.tsv` and `invert/recovered_ZL.png`. `invert/fwd.py` is not recorded; it prints its tables in
about 4.5 minutes (`invert/README.md`).
