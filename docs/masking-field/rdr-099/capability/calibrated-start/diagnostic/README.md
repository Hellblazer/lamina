# lamina-63u: the per-chunk captor diagnostic (seed 5, calibrated start, reset plus fast commit A = 1000)

Harness `Kg14CapabilityDiagnostic` (`run-class.sh diag-seed5 Kg14CapabilityDiagnostic 5 1000 100 3`, chas, deterministic re-run of the `reset-fast/` training: 6 passes, recognized 114/205). Files: `chunks-seed5-A1000.tsv` (one row per chunk),
`lists-seed5-A1000.tsv` (one row per list), `summary-seed5-A1000.txt`, `host.txt`. The exact template of a list is `x_i / X`, x the working-memory item activity at the list's crossing in the structured field
(`Kg14CapabilityFixedPoint.trajectories`, the fixed point's own source); the end-of-presentation template is in the chunk file beside it. Readout is the frozen field, no teacher, no search; c is the chunk's activity at the list's crossing.

## Result

The captors are the chunks whose tag is a shorter list than the chunk. 194 of the 201 tagged chunks have the size and item set of their tag, and the 7 that do not are exactly 7 of the 9 captors; they win 82 lists and every one of the 72 lists whose tagged chunk loses.
The hypothesis holds in effect. The falsifier as worded (tag size and set match for nearly all lists) is also true, and it does not matter: it is the 3.5 percent of bindings that are wrong that decide the field.

## Size match, tag size (rows) against chunk size (columns), 201 tagged chunks

| | chunk 1 | chunk 2 | chunk 3 | chunk 4 |
|---|---|---|---|---|
| tag 1 | 4 | 1 | 0 | 0 |
| tag 2 | 0 | 19 | 1 | 0 |
| tag 3 | 0 | 0 | 56 | 5 |
| tag 4 | 0 | 0 | 0 | 115 |

Size match 194 of 201; set match (tag's item set equals the chunk's) 194 of 201, the same chunks. The off-diagonal cells are all above the diagonal: a bigger chunk holds a shorter list, never the reverse (a one-item list is held by chunk 18 of two items, a two-item list by chunk 69 of three items, five three-item lists by five four-item chunks).
5 lists have no tagged chunk (108, 132, 155, 156, 180); all five are won by a captor.

## Templates

Cosine to the tag's crossing template: the 194 set-matched chunks, median 1.0000, min 1.0000 (L1 median .0008, max .0046). The 7 mismatched chunks, median .9996, min .9994 (L1 median .031): they hold the exact template of the short list, with the extra item's tap near zero.
Fast commit wrote exact templates; the binding is what is wrong.

## The 7 mismatched chunks, all captors (chunk, size and set, tag, tag size and set, lists won, cosine, L1)

| chunk | chunk | tag | tag | lists won | sizes of lists won | cos / L1 |
|---|---|---|---|---|---|---|
| 18 | 2, items 1 4 | 1 | 1 item, item 1 | 2 | 1 + 2 | .99995 / .020 |
| 69 | 3, 1 2 4 | 18 | 2 items, 1 4 | 4 | 1, 2, 3, 3 | .99990 / .019 |
| 100 | 4, 0 1 2 3 | 30 | 3 items, 0 1 2 | 17 | 2, 7 of 3, 9 of 4 | .99942 / .039 |
| 116 | 4, 0 1 2 4 | 72 | 3 items, 1 2 4 | 14 | 2, 4 of 3, 9 of 4 | .99962 / .030 |
| 133 | 4, 0 1 3 4 | 60 | 3 items, 0 3 4 | 14 | 2, 6 of 3, 7 of 4 | .99961 / .031 |
| 147 | 4, 0 1 3 4 | 76 | 3 items, 1 3 4 | 15 | 7 of 3, 8 of 4 | .99953 / .034 |
| 171 | 4, 0 2 3 4 | 52 | 3 items, 0 2 4 | 16 | 2, 6 of 3, 9 of 4 | .99938 / .040 |

The other 2 captors (chunks 89 and 179) have a correct tag (their own 4-item list) and win 2 lists each. A captor with a 3-item tag wins the six orders of its tag's set (the "equal" count in `summary-seed5-A1000.txt`) and the 4-item lists that contain it: its template is a strong detector of those three items, and its self-similar gain (D|J|) is a 4-item chunk's, so it beats the 3-chunks and the 4-chunks of the lists it covers.

## The lists

Of 200 lists with a tagged chunk, 128 are won by it unaided. The 72 that are not: 1 of 5 one-item lists, 5 of 20 two-item, 27 of 60 three-item, 39 of 115 four-item. Every one of the 72 is won by one of the 7 mismatched chunks (82 lists in all are won by them). For those lists the readout c is, median, -.037 for the tagged chunk (it is inhibited to zero) and .2027 for the winner.

## How a four-item chunk got a three-item list: the crossing-order mechanism is refuted

The first reading, written before the item-set counts were compared: the pass presents the 1-, 2- and 3-item lists first (list index order); on the calibrated start an untagged chunk of a bigger set that has the three items among its taps crosses .2 before the list's own chunk does; it is untagged, so the teacher does not reset it, it learns the list for five time units and takes the tag. The crossing order was never logged, so this was an inference.

The counts refute it as the cause. The plain arm has no reset and no tags, and its assigned chunk has the list's item set for 204 of 205 lists (`../seed5/assignment-plain-seed5.tsv`). With the identity reset the same count is 169 of 205 (`../seed5/assignment-reset-seed5.tsv`) and with reset plus fast commit 168 of 205 (`../reset-fast/assignment-resetfast-seed5.tsv`). If a bigger untagged chunk crossed first and won a short list in the first place, the plain arm would show it too. It does not: the lists leave their item set only when the reset search runs, which shuts the right chunk and sends the list on to another. The rule that restricts the search to the list's item set gives 205 of 205 (`../eligibility/`, `../eligibility-wm/`). The mechanism by which the reset search lands a shorter list on a bigger chunk has not been traced.

The passage T3 45b31381 is not the opposite case of this: it concerns selection between chunks of one length that receive different inputs, with balanced weights, and says nothing of which chunk may learn a list.

The hypothesis and the falsifier for this diagnostic were stated in the session that ran it and are not recorded in the repo; the falsifier as worded was met and set aside (see Result).
