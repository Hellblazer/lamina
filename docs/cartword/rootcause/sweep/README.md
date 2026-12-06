# Research 8, sweep: which reading of the list-chunk gate Z^L reproduces the digitized time course

A search over about 11,700 candidate readings of cARTWORD eqs 17 to 19, scored against everything digitized from Figs 3,
5, 6 and 7. The result: the one reading that reaches all 60 gate rows at +-10 ms / +-0.02, passes the full G5.3 test and
puts the restored final item of Figs 6 and 7 within 4 ms, with no tuned gate-law constant, is reading A. The time
unit and the input amplitude are fitted, and A is sensitive to both (`robust.py`, below). In A the eq 17 self
term is the prose form |J| f2([C]+) Z^L (not f2(C Z^L)), Z^L is depleted by the thresholded chunk signal [C - gamma_L]+
with gamma_L = 0.2, eps .01, lambda .1, mu 3 as printed, the 0.5 on the left of eq 17 stays a divisor, the input
amplitude is .05 and one time unit is 10 ms (those two are shared by every candidate here). The files in `../invert` arrive at the same law from the other side.

Run every script from this directory (`python3 <script>.py`). They read `../../data/` and `../../probe/make_expected.py`
and import `../cp3.py` only in `validate.py`. Needs numpy.

- `sim.py` is a batched numpy copy of `../cp3.py` (eqs 4-20): many readings run side by side, one row per candidate.
  Per-candidate knobs are in `sim.PER`: input amplitude, eps/lambda/mu shared by all seven gates, separate eps_L,
  lambda_L, mu_L and rate for Z^L, what depletes Z^L (`sig`), gamma_L (`th`), the eq 17 left-hand factor (`tsc`) and
  Z^L(0). Per-run options: self-term form (`selfarg`), Euler step, update order, noise.
- `score.py` scores a batch: the 60 gate rows of `../../probe/make_expected.py` at the eye tolerance, the full G5.3
  outcome (overtake within 10 ms of the digitized 136.5, singleton 1 never overtakes back, no other chunk leads
  afterwards, the list chunk positive at 300 and 600 ms), the percept onset and offset error of the final item in Figs 6
  and 7, and the rms of the singleton-1 and list-chunk traces against the digitized chunk panels.
  Its G5.3 is stricter than the "passes" column of `../readings.tsv`, which only checks that singleton 1 does not lead
  again.
- `validate.py` checks the batch simulator against the record: the nine readings of `../readings.py` give the same
  eye-pass counts as `../readings.tsv` (34, 36, 37, 58, 55, 53, 60, 40, 36) and the Fig 5 chunk traces of reading A
  agree with `../cp3.py` to 1e-14. About 45 s.
- `families.py` defines the candidate families; `run_families.py` scores all of them on four processes and prints, per
  family, the number of candidates, how many pass G5.3, the best eye-pass overall and with G5.3, how many are complete
  (60/60, G5.3, final item within 10 ms), and the best candidate's parameters and final-item error. It also prints the
  eq 17 left-hand-factor and Z^L(0) breakdowns for families 4 grid and S. About 2 min wall, 500 CPU-seconds. Writes
  `family_table.tsv` on a full run. `python3 run_families.py -j 2 S` runs one family on two processes.
- `candidates.py` puts the named candidates side by side (eye-pass, G5.3, final-item error, chunk rms, misses) and then
  A and E at input amplitude .0475 and .0525. About 45 s.
- `robust.py` moves each leading candidate's amplitude (.0475/.05/.0525), Z^L rate (x.95/x1.05), gamma_L (.18/.22) and
  ms per unit (9.5/10.5), and writes `robust.tsv`. About 2.5 min.

## What the runs print

Per family (`family_table.tsv`): 1 grid, 1 eps and 1 nbhd keep the printed f2(C Z) self term and tune the Z^L drive, rate,
eps_L and depletion constants; they reach 58 to 60 only with two or three tuned numbers (eps_L 2.6 to 7 times the printed
value plus a depletion scale or rate). 2 C and 2 rect share one (eps, lambda, mu) across all seven gates: at most 39/60
(32 with G5.3) with the printed drive C, 58 (55 with G5.3, final item 30 ms early) with rectified drives. 3 steps and 3
noise change the Euler step (.005 to .1 unit), the update order and add random per-step input noise: at most 56 with G5.3,
and 43 with noise. 4 grid and 4 scale vary the eq 17 reading: the left-hand 0.5 as a multiplier or as 1 never passes
G5.3, a Z^L(0) below 1 does not help, and with the prose self term and a Z^L depletion by the thresholded signal or by
f2([C]+) with mu_L 7.14 (reading E) 60/60 is reached. S is the look-elsewhere baseline: all 72 structural readings
(2 self-term forms, 3 left-hand factors, 12 depletion drives) at the printed numbers, three amplitudes each; at amp .05
only A reaches 60/60.

`candidates.py`: A is 60/60, G5.3 pass (overtake 137 ms, c6 .47 at 600 ms), final item onset +1.3 / +1.2 ms and offset
+3.9 / +3.2 ms in Figs 6 / 7, chunk rms .009 to .011 per figure; E is 60/60 with +3.9 / -0.3 ms; the earlier readings
(f2(C Z) with Z^L by f2([C]+), or Z^L rate x0.2) reach 58 or 55 and miss the final item by 10 or 100 ms.

`robust.py`: A moves about 6 ms in the final-item offset per 1% of input amplitude or Z^L rate: amp .0475 gives -33 ms,
.0525 gives +28 ms, rate x.95 / x1.05 gives -12 / +16, gamma_L .18 / .22 gives +33 / -39, and each of these leaves the
eye-pass at 55 to 58 of 60. The amplitude is measured only to +-.0025, so the final-item rows alone cannot separate A
from E or from the tuned readings; A's distinction is that it has no tuned gate-law constant; its time unit and amplitude are fitted. A time unit of 9.5 or 10.5 ms
drops A to 48 or 47 of 60, and 9.5 fails G5.3.

## Recorded outputs and what was dropped

`family_table.tsv` and `robust.tsv` are recorded outputs from these scripts (about 1 KB each); everything else is
regenerated. Two random-search families that were run during the work (about 18,000 samples around the f2(C Z) readings
and 6,300 around the prose self term, 69 MB of per-candidate records) are not kept: they only found tuned points of the
kind families 1 and 4 already contain, and the per-candidate record files are not committed.
