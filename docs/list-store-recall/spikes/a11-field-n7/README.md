# RDR-102 critical assumption 11: a larger field

Declared 2026-12-12, before the run. Bead `lamina-qio`. A reduced bar, not the declared one: n = 7 items (3,609 chunks of 1 to 5 items; and n = 8 if time allows, its own directory), 10 lists per draw of 2 to 5 items, 8 draws on seeds 11 to 18 (80 lists), the declared learner (`resetfastwm`, at most 40 passes, settled by 3 quiet passes), the declared store and recall (`ListRecall.standard`), every committed chunk cued. The unit is a list; a list is exact when each of its committed chunks performs it exactly.

## Expectation and falsifier

Expectation: exact replay holds if the field commits, so at least 95 percent of the lists are exact and at most one draw is unsettled.

Falsifier: exact replay below 95 percent of the lists (fewer than 76 of 80), or more than 1 draw unsettled at the cap of 40 passes.

Reported: exact lists, held-noise lists, chunks committed per draw, passes per draw, draws at the cap, the M = 0 cues and the unlearned chunk that performed, the frozen field's recognition (not part of the test), and the time each draw took. A plain 95 percent interval (z 1.96) is reported beside the counts; there is no sequential rule here.

Run: `lab-remote -c lab-m --wait 180 --fetch target/list-store-recall/field7 -- bash docs/list-store-recall/spikes/run.sh field7 field 8 7 11 12 13 14 15 16 17 18`. Records: `field.tsv`, `field.out`.

## Result

Run `field7` (qwent, WSL2, `lab-m`, 8 threads, rev 7b0ebd0 plus the spike code of the assumption 8 commit, 2026-12-12; start 15:05, end 15:42). Seeds 11 to 18, 8 draws of 10 lists, n = 7 (3,619 chunks in the field, the field of 1 to 5 of 7 items), lists as `ListRecallStudy.lists` drew them at this commit.

| seed | passes | settled | committed chunks | recognized by the frozen field | exact lists | exact, held noise | train s | score s |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 16 | 9 | yes | 21 | 8 | 10 | 10 | 48 | 644 |
| 15 | 9 | yes | 26 | 7 | 10 | 10 | 50 | 783 |
| 18 | 8 | yes | 27 | 7 | 10 | 10 | 44 | 807 |
| 17 | 9 | yes | 28 | 7 | 10 | 10 | 49 | 833 |
| 12 | 16 | yes | 35 | 9 | 10 | 10 | 88 | 992 |
| 13 | 40 | no | 59 | 6 | 10 | 10 | 231 | 1535 |
| 11 | 40 | no | 68 | 6 | 10 | 10 | 231 | 1738 |
| 14 | 40 | no | 79 | 10 | 10 | 10 | 230 | 1971 |

80 of 80 lists exact (plain 95 percent interval [.954, 1.000]), 80 of 80 with noise held from step 0, no M = 0 cue performed, no unlearned chunk performed. 343 committed chunks, 42.9 per draw; the 5 settled draws have 21 to 35, the 3 draws at the cap 59 to 79 (the learner keeps committing chunks of the lists' item sets, up to 6 to 8 per list, and every one of them replays its list).

The falsifier fired, on its second clause: 3 of 8 draws did not settle in 40 passes (seeds 11, 13 and 14), against the limit of 1. Its first clause did not fire: exact replay is 100 percent, not below 95. The six-item draws of the same seeds trained with no unsettled draw in the `spikes6` runs (`trained 8 draws, 0 unsettled`); the bar's 30 draws at n = 6 (run 3) took 5 to 33 passes with none at the cap, so n = 7 is where the cap binds.

Unsettled draws are scored as the study scores them: every committed chunk is cued and a list with none counts as a miss. None was a miss, so the settling rule is what failed at n = 7, not the replay. Why the learner does not settle is not examined here: the settling rule (3 quiet passes, every winner carrying the presented identity, no chunk gaining one) may be the thing that is too strict for the larger field, or the learner may be committing sibling chunks without end; the record does not separate them.

Limits. Eight draws of one field size, lists of 2 to 5 as in the bar, no sequential rule; the declared bar was not run at n = 7. The 95 percent interval is over lists on 8 fields.

Verdict on assumption 11 at n = 7: exact replay holds (80 of 80), and the learner's settling does not: 3 of 8 draws reach the cap of 40 passes, so the assumption as written (the result holds beyond n = 6) is refuted in its settling clause and verified in its replay clause. n = 8 is its own record (`../a11-field-n8/`).
