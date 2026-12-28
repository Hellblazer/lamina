# Lists with repeated items, end to end

Bead `lamina-g73`. The goal, the rule and the expected results were written before the first run.

## Goal

Show the circuit a list of plain letters in which a letter can come back, such as A B A C. It stores the list in working memory, commits a chunk
to it, and later, with working memory empty, a cue to that chunk makes the motor side perform A B A C. Recognising a shown list without the
teacher is part of the goal and is scored separately from recall, as in RDR-102.

## What the source says

Grossberg 2021, *Conscious Mind, Resonant Brain*, chapter 12, p. 459 (read as text; the figure was not used): for A B A C, item A is stored at
positions 1 and 2 of its own column of cells, and B and C only at position 1 of theirs. A primacy gradient still carries the order, and the
recurrent circuit keeps the anatomy it has without repeats. The position is therefore how many times this item has come up, and no equations
are given there. `ListParseRankCircuit` as used so far does something else: it counts every onset, so its cell means place in the list.

The code by occurrence needs far fewer cells. Three letters used at most twice take 6 cells, the size of the field of the RDR-102 bar. By place in
a list of 5 they take 15. The cost is that lists over the same letters, such as A A B and A B A, share one cell set and differ only in order. RDR-102 excluded
such pairs ("twins").

## What is already tested

| Step | State before this check |
| --- | --- |
| Letters to occurrence cells | not tested; one `ListParseRankCircuit` per letter, on its engineered constants, would count that letter's onsets |
| Store, chunk, outstar row, cue, performance | RDR-102 on 6 cells, 300 of 300 lists, no two over one cell set |
| Two lists over one cell set | not tested |

## First check

`RepeatRecallStudy`, seeds from 3101, no change to any production class. Eight draws of ten lists, each of 2 to 5 letters from A, B, C, every list with a
repeat, no two over one cell set. Four more draws of five twin pairs. The learner is given the cells of each list. The rows of the outstar
are made twice, with the cells chosen by hand and with the letters alone through the counters. A list is exact when every chunk committed to it
performs its cells in order and nothing else.

Pass, on the 80 lists without twins: at least 76 exact with the counters, and no control performs. If it fails with the counters and holds by
hand, the counter is the work. If it fails by hand, the back half does not carry over and the plan stops there.

Expected: 80 of 80 by hand, because these lists are a subset of what RDR-102 drew from. At least 76 with the counters; the risk is a letter repeated
at once (A A), where the counter has the least time to recover. Twins have no pass mark. I expect them to be recalled, since each has its own chunk
and row, and to be confused more often than other lists when shown without the teacher.

Not covered: the learner is given its working-memory pattern and does not read the counters' output, so one continuous run from letters to
performance is a later step.

## Result of the first check, 2026-12-28

Passed. The run was made at f6318ee; every draw is in `repeats/first.txt`.

| | Lists, no twins | Twins |
| --- | --- | --- |
| Lists | 80 | 40 |
| Exact, cells chosen by hand | 80 | 40 |
| Exact, cells chosen by the letter counters | 80 | 40 |
| Exact, counters and noise held from the start | 80 | 40 |
| Recognised by the frozen field without the teacher | 67 | 30 |
| Controls that performed | 0 | 0 |

The rows made through the counters differ from the rows made by hand by at most .006. Immediate repeats (A A) gave no trouble.

Recall of twins is as expected. Recognition is the weak step: 84 percent, against 83 percent (250 of 300) in RDR-102's run 4 on lists without repeats,
and 75 percent for twins. One twin draw (4 of 10) accounts for most of that gap, so 40 lists do not show that twins are harder. The run does
not record which chunk won a miss, so whether a twin was taken for its partner is not known.

Two of the eight draws without twins had not settled at the 40-pass cap; no draw of RDR-102 runs 1 to 3 reached it. Their lists were still recalled.

Open: the learner is handed its working-memory pattern and does not read the counters' output; recognition without the teacher; the counters run on engineered
constants, at one tempo and one input amplitude; only three letters, each at most twice.
