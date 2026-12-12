# lamina-j3c: the bar at the printed learning rate

`resetfastwm` (`../eligibility-wm/`) with alpha at the printed 0.001 (`Kg14Params.LEARNING_RATE`) and fast commit at the same rate it had at alpha 1.0: alpha times A = 1000, so A = 1e6 (`Kg14CapabilityCalibrated.fastGain`). Seeds 5, 6 and 7, the calibrated start, the identity reset, item-set eligibility read from working memory, horizon 300, plateau rule of 3 unchanged checkpoints, scoring and bar as in `../eligibility-wm/README.md`. The bar was not changed. The code is the one of lamina-nao and lamina-ym2 (the tag completes the commitment and a chunk without a tag holds none; each reset gate is charged by its own mismatch), so the run is also the first one of the bar on that code.

Run: `run-calibrated.sh pa-final2 printed 100 1 3 resetfastwm 5 6 7` under `lab-remote -c lab-m` (qwent). Files: `alpha1-reference-summary.txt` (alpha 1.0 reference), scores, per-pass lines, per-chunk and per-list diagnostics, assignments, `summary.txt`, `host.txt`.

## Result

Bar MET on all three seeds, every line. Each run settled in 4 passes with recognized 205/205 (Wilson [.982, 1]), order 500/500, 205 distinct chunks, 0 captors, 205 of 205 tagged chunks matching their tag in size and item set, and every tagged chunk winning its own list unaided.

| seed | field | recognized | order | noise 20 | noise 30 |
|---|---|---|---|---|---|
| 5 | structured | 205/205 | 1.000 | .972 [.955, .982] | .830 [.798, .858] |
| 5 | calibrated start | 39/205 = .190 | .850 | .835 | .763 |
| 5 | learned, alpha .001 | 205/205 [.982, 1] | 1.000 [.992, 1] | .968 [.951, .980] | .827 [.794, .855] |
| 6 | structured | 205/205 | 1.000 | .970 [.953, .981] | .817 [.784, .846] |
| 6 | calibrated start | 37/205 = .180 | .856 | .862 | .748 |
| 6 | learned, alpha .001 | 205/205 [.982, 1] | 1.000 [.992, 1] | .972 [.955, .982] | .830 [.798, .858] |
| 7 | structured | 205/205 | 1.000 | .973 [.957, .984] | .832 [.800, .859] |
| 7 | calibrated start | 42/205 = .205 | .878 | .867 | .765 |
| 7 | learned, alpha .001 | 205/205 [.982, 1] | 1.000 [.992, 1] | .972 [.955, .982] | .830 [.798, .858] |

Resets per pass: seed 5: 422, 0, 0, 0; seed 6: 462, 0, 0, 0; seed 7: 460, 0, 0, 0 (alpha 1.0 on the earlier code, `../eligibility-wm/`: 427, 2, 0, 0; 467, 30, 1, 0; 460, 1, 0, 0).

## What this corrects

`../ablation/` reported that alpha 1.0 is needed: at alpha .001 with A = 1000 the arm stayed at 38 of 205. That arm held A at 1000, so fast commit's rate alpha times A fell from 1000 to 1, a thousandth of the rate the reference arm had. The comparison changed two things at once. With alpha times A held, the printed alpha passes the bar. Alpha 1.0 on the code of lamina-ym2 and lamina-nao before a chunk without a tag had its commitment withdrawn (`alpha1-reference-summary.txt`) scores the same on seeds 6 and 7 and on seed 5 except noise 30, .828 against .827 here (one trial of 600). What the ablation measured was the rate of fast commit, which is the one learning term that moves an uncommitted chunk's template in a trial.

The ablation's arm `resetfastwmpa` now means alpha .001 with A = 1e6 (the name keeps the harness's arm list); the rows of `../ablation/README.md` give the old run.
