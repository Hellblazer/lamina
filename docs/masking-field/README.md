# Masking field records

Verdict (2d430d4, 2026-12-10). The KG14-shaped masking field (`Kg14Params.CHOSEN`, calibrated gains) picks the exact list at 64 and 205 chunks, and on fresh weight draws at 205 chunks
(no miss in 5 draws at each of four list lengths; 1025 lists, which are replicas of those 20 outcomes). At 516 to 3,609 chunks a chunk one item longer wins late on short lists: the baseline has no miss in 5 draws at n = 6 and 7 and fails at n = 8 and 9 (length 3 in 2 of 5 draws, length 1 in 1 of 5; scored per draw, because every list of one
length in a draw has the same outcome). A size-normalized masking pool has no miss in 2 draws at 3,609 chunks but is an engineered departure and not
the default. RDR-099's learner meets the capability bar at 205 chunks (seeds 5 to 7, supervised; without the teacher's name for each list it recognizes 44 to 51 of 205, [no-identity](rdr-099/capability/calibrated-start/no-identity/README.md)). At 516 and 1,099 chunks it missed the bar until the commitment fix (lamina-nao, f3d3aab): chunks already tagged with a list's order were rewritten in trials of other orders of the same items. After the fix the learned rerun is exact on every scored list, 2,580 of 2,580 at 516 chunks and 3,795 of 3,795 at 1,099, settled in 4 passes (d990be9; `kg14-scale-learned/README.md`, last section). The gains were re-fit against Fig 6A and no gain set
meets it together with selection under the printed model. The n = 8 and 9 learned runs (2,080 and 3,609 chunks) are under way on the learner before the commitment fix (lamina-8t0), so the learner has no verdict at those sizes. The scoreboard row is in `../README.md`.

Note, 2026-12-25: over 100 new weight draws the unlearned field passes all four list lengths in 95 of 100 at 205 chunks, 58 at 2,080 and 48 at 3,609 (97, 79 and 72 when the vectors are drawn as the paper words it). The counts of 5 draws above are too few to show this (`kg14-draws/README.md`).

## Subdirectories

- `cg87-probe/`: double-precision probe of the Cohen & Grossberg 1986 and 1987 masking field; the printed sigmoid constants fail the papers' figures, and a 205-chunk spike falsifies selection at that size for the printed field. Start with `README.md`.
- `kg14-probe/`: double-precision KG14 field and STORE 2 model, the pre-declared gain calibration, and the fixtures the kit's tests read (RDR-094 measures 4 and 5). Start with `README.md`.
- `kg14-out-of-sample/`: the 205-chunk check on fresh draws, seeds 5 to 9, every ordered list of 1 to 4 items: 1025 of 1025 lists exact, which is 5 draws at 4 list lengths with no miss; 5 draws cannot show a pass at a bar of .95 over draws (`summary.txt`).
- `kg14-scale-study/`: lamina-8jf, the hold-out at 516 to 3,609 chunks (9 of 80 trials pick a superset), with diagnostics and the size-normalized lesion. Start with `README.md`, then `PROTOCOL.md` (declared before the run) and `summary.txt`. The `trace*` directories are large and not tracked.
- `kg14-at-scale/`: lamina-377, three masking pools side by side up to 3,609 chunks (the printed pool, the size-normalized pool, a softmax pool). Start with `README.md`.
- `kg14-gain-refit/`: lamina-mh4, the re-fit of the four unprinted gains against Fig 6A and selection; outcome O4a, nothing meets both. Start with `PROTOCOL.md` and `summary.txt`.
- `kg14-scale-learned/`: lamina-8t0 Phase A, the baseline and RDR-099's learned arm scored on every list at 516 to 3,609 chunks. Start with `README.md`.
- `rdr-099/`: records for RDR-099, list-chunk learning from naive weights. `README.md` holds the Phase 0 to Step 5 records (G08 gate, eq 12 probe, learning runners, controls); `capability/README.md` is the capability work and its rounds.
- `kg14-draws/`: lamina-tj7.13, how often a weight draw selects exactly at 64 to 3,609 chunks, 100 draws of each of two kinds.
- `kg14-units/`: lamina-tj7.13, whether a change of units explains Figs 6A, 7A and 8A (it does not).
- `data/`: digitized KG14 Figs 6 to 8 (`ref.tsv`, `digitized.json`).

## Notes

- `kg2014-fig6-8-replication.md`: Kazerounian & Grossberg 2014 Figs 6 to 8 do not follow from the printed equations; E, F, L and H are printed nowhere (2026-12-05).
- `listparse-2008-port.md`: the Grossberg & Pearson 2008 LIST PARSE masking field, its readings and the Fig 13 gate (2026-12-05).
- `listparse-selectivity.md`: selectivity of the LIST PARSE field on subset and sequence fields (2026-12-05). The prediction that it selects by item set was falsified for lists shorter than the alphabet minus one.
