# lamina-63u: identity reset plus fast commit (A = 1000) from the calibrated start, seed 5

One run, arm `resetfast` of `Kg14CapabilityCalibrated`: `MatchKind.IDENTITY`, horizon 300, fast-commit law A = 1000, gamma 1, beta 0 (2dcbc0e), alpha 1.0, printed instar eq 12, sizeNormalized.
Same declared bar, scoring (frozen weights, no teacher, no search), plateau rule (3 unchanged checkpoints, at most 100 passes) and no-worse-than-start noise rule as `../README.md`.
Run: `run-calibrated.sh reset-fast 1.0 100 1 3 resetfast 5` under `lab-remote -c lab-m` (chas, 357 s). Files here: `resetfast-seed5.txt`, `summary.txt`, `assignment-resetfast-seed5.tsv`, `start-seed5.txt`, `host.txt`.

Expectation before the run: with 203 of 205 chunks committed and no dead chunks, each list's own chunk holds its template after one trial, so the unaided field picks it (6cd1987).
Falsifier: recognized stays near .585 or the readout still picks captors. Both happened.

## Result: bar not met

| field | recognized | order | noise 10% | noise 20% | noise 30% | distinct chunks | captors (chunks holding >1 list) |
|---|---|---|---|---|---|---|---|
| calibrated start | 39/205 = .190 [.142, .249] | .850 [.816, .879] | .923 | .835 [.803, .863] | .763 [.728, .796] | 99 | 54 (most 10) |
| reset, A = 0 (41 passes) | 120/205 = .585 [.517, .651] | .844 [.810, .873] | .997 | .952 [.931, .966] | .868 [.839, .893] | 130 | 8 (most 17) |
| reset + fast commit (6 passes, settled) | 114/205 = .556 [.488, .623] | .844 [.810, .873] | .990 [.978, .995] | .963 [.945, .976] | .880 [.852, .904] | 128 | 9 (most 17) |

| line | verdict |
|---|---|
| recognized >= .99, Wilson lower >= .95 | .556, lower .488: fail |
| order >= .99 | .844: fail |
| noise 20 >= .942 | .963: pass |
| noise 30 >= .780 | .880: pass |
| noise 20, 30 not below start by more than .030, .034 | pass, pass |

## What was asked

- Credit (trial winner equals the final unaided winner): .624 over all 1,230 learning trials, .624 in every pass from pass 1 (.663 in pass 1 against the end state). Without fast commit: .634.
- Resets on 4-3-2-1 per pass: 12, 0, 0, 0, 0, 0 (no fast commit: 12, 9, 8, 8, 7, 5, ..., 0 at pass 40; KG14 print: 7, 3, 1, 1, 1, none). Total resets per pass: 562, 226, 198, 197, 197, 197 (A = 0: 565, 522, 484, ...). Resets per trial settle at .96. Fast commit does what it is built to do: the tagging finishes in 2 passes instead of 40, then nothing changes.
- Captors at readout: 9 chunks hold more than one list, 86 lists on them, most 17 on one chunk. By chunk size (chunks/lists): 2-item 1/2, 3-item 1/4, 4-item 7/80. The A = 0 run had 8 chunks and 83 lists, again 7 four-item chunks holding 80 and 17 on the top one. All 8 captors of the A = 0 run (chunks 69, 89, 100, 116, 133, 147, 171, 179) are captors here with the same or nearly the same counts (100: 17, 171: 16, 147: 15, 116: 14, 133: 14); the one new captor is chunk 18 with 2 lists.

## Reading

Fast commit sped up the training and left the readout where it was: 114 against 120 of 205, a difference inside the intervals. The training side is done in one pass (committed 200 of 205 at pass 1, 5 lists with no winner in every pass, 1 list held by two chunks). The unaided field still assigns 80 lists to 7 four-item chunks, so what the captors write for their own lists is not what stops them from winning others. This run does not show why. Untested: whether the captor's weights are the exact template of its tagged list (a commit while it is winning a list that the teacher then resets would move it), and whether the 5 lists with no chunk are among the ones the captors hold. A per-chunk comparison of each tagged chunk's weights to its tagged list's template, and of each captor's tag to the lists it wins, would decide it.
