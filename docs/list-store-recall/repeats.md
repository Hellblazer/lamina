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

## Second check: the learner shown letters

Written before the run. In the first check KG14's learner was handed the cells of each list. Here it is shown only letters, in training and when it is
read without the teacher, and the rows of M are made from letters as before. What still comes from outside is the teacher's name for each list
and the cue to the chunk.

The counters' own output does not fit KG14: it is a short transient of mass .1, and KG14's eqs 2 and 3 need an input total of 1 during an item and 0 between
items. `LetterInput` therefore multiplies the letter's pulse by a Hill signal of the rank cell. The form is the item times rank product already used in
`ListParseRankCircuit`; the half level (.1) and the counters' clock (a KG14 pulse of .75 lasts the counters' one unit) are engineered. They were set
on the input alone, before any list was learned. On all 180 lists of 1 to 5 letters with each letter at most twice, the gated activity of each cell at the end of the list is
within .06 percent of the hand-coded one and the other cells stay at 0 (`LetterInputTest`).

Run: `RepeatRecallStudy 8 4 3101 8 letters`, the same 12 draws as the first check, so the two can be compared draw by draw.

Pass, on the 80 lists without twins: at least 76 exact with the learner and the rows both made from letters, and no control performs.

Expected: 80 of 80 exact, and 40 of 40 twins, because the input is nearly the same. Recognition should stay near 67 of 80 and 30 of 40; it has no
pass mark. A clear drop would mean that recognition depends on differences in the input of less than a tenth of a percent.

Not covered: the store and the learner each see the list at their own tempo, in two presentations, because LIST PARSE and KG14 each keep a working memory of
their own. Other tempos and amplitudes are not tested.

## Result of the second check, 2026-12-28

Passed. The run was made at 0d2a104; every draw is in `repeats/second.txt`.

| | Lists, no twins | Twins |
| --- | --- | --- |
| Lists | 80 | 40 |
| Exact, learner and rows made from letters | 80 | 40 |
| Exact, the same with noise held from the start | 80 | 40 |
| Recognised by the frozen field without the teacher | 67 (first check 67) | 31 (first check 30) |
| Controls that performed | 0 | 0 |

Every draw took the same number of passes and committed the same number of chunks as in the first check, and draws 3105 and 3108 again had not settled at the cap. The
one difference in the counts is a twin recognised in draw 3111 (5 of 10, before 4).

Learning and recall of lists with repeated items now need no hand-chosen cells. Recognition without the teacher is unchanged and is what is left of the goal
(`lamina-kz3`). The run does not record which chunk won a miss.

## Which chunk wins a miss

Written before the run. The same 12 draws again, with one line per list: the chunk that crossed first in the frozen field, and at that step its activity and
bottom-up input beside those of the best chunk committed to the list. The kinds of miss:

| Kind | The winner |
| --- | --- |
| `unused-same-cells` | no list was committed to it; its cells are the list's |
| `learned-same-cells` | committed to the other list of the twin pair |
| `unused-other-cells` | no list was committed to it; its cells differ |
| `learned-other-cells` | committed to another list with other cells |
| `none` | no chunk crossed |

Expected: nearly all misses are `unused-same-cells`, as in RDR-102, for twins too. If a third or more of the twins' misses are `learned-same-cells`, twins do confuse
each other. This is a diagnosis with no pass mark, and nothing is changed by it.

The log was tried on one spare twin draw first (3199, not one of the 12): 5 of 10 recognised, and all five misses were `unused-same-cells`, behind by .004 or less at
a selection level of .2. The expectation above was written before that trial.

### Result, 2026-12-28

The run was made at 96e1dd6; every list is in `repeats/winners.txt`. The counts of the second check came out the same.

| Winner of the miss | Lists, no twins | Twins | All |
| --- | --- | --- | --- |
| `unused-same-cells` | 7 | 6 | 13 |
| `unused-other-cells` | 6 | 3 | 9 |
| `learned-same-cells`, `learned-other-cells`, `none` | 0 | 0 | 0 |
| Misses | 13 | 9 | 22 |

The expectation was wrong in part: 13 of 22 are same-cell chunks, not nearly all. No list was taken for another learned list, so twins are not confused with each other.

The two kinds look different. In the 13, the winner and the right chunk are close to a tie: their bottom-up inputs differ by at most .014 percent, and the right chunk is behind by .015 or
less at the crossing (selection level .2). In the 9, every winner is a chunk one cell longer that contains all the list's cells. It wins on 13 to 24 percent less
bottom-up input than the right chunk gets, and the right chunk stands at .03 to .11 when it crosses.

During training the longer chunks cannot win, because eligibility read from working memory (`WmEligibility`) shuts every chunk whose cells are not the active ones. The frozen
readout does not apply that rule. The rule needs no teacher, so it could be kept on when a list is recognised; whether the right chunk then wins those 9 is not tested, since a same-cell
chunk could win in its place. It cannot help the other 13. Why learning leaves those chunks tied is not established here.

## Recognition with the eligibility rule kept on

Written before the run. The same 12 draws. After training, each list is shown as letters to the frozen field with no teacher, twice: with `WmEligibility` off and on. On, the
chunks whose cells are not the cells active in working memory are shut when the last letter ends, as in training. No list is named, no weight changes, and nothing else can
shut a chunk. Off must give the 98 of 120 already recorded, or the comparison is void.

Pass: at least 104 of 120 recognised with the rule on, that is, at least two thirds of the 9 misses to a longer chunk recovered net of anything lost.

Expected: no winner with other cells, and 104 to 107 recognised. The 13 near ties can fall either way, since shutting chunks changes the masking on all the others; the same goes for
lists recognised now by a thin margin. A same-cell chunk may win some of the 9.

Tried first on the spare draw 3199: off gives the winners already logged, and on gives the same ones, its five misses all being near ties with same-cell chunks. The pass mark was written before that trial.

### Result, 2026-12-28

Passed: 105 of 120 with the rule on. The run was made at fb2e6d1; every list is in `repeats/rule.txt`. With the rule off the winners are the ones already logged.

| | Rule off | Rule on |
| --- | --- | --- |
| Lists without twins recognised | 67 of 80 | 71 of 80 |
| Twins recognised | 31 of 40 | 34 of 40 |
| Misses to a chunk with other cells | 9 | 0 |
| Misses to an unused chunk with the same cells | 13 | 15 |

Of the 9 misses to a longer chunk, 7 are recovered and 2 go to a same-cell chunk instead. No list recognised before is lost, and the 13 near ties are unchanged. All 15 remaining misses are to
an unused chunk with the list's own cells.

The rule is on only in this study's readout. `Kg14Readout`, and the recognition counts of RDR-102, are as they were.

## A small advantage for learned chunks

Written before any run. The 15 misses left are near ties between the right chunk and an unused one with the same cells. `Commitment` already has a term for this, off until now
(`bias` 0): the bottom-up input of a chunk that holds a list is scaled by 1 + beta, engineered after Fuzzy ART's preference for committed nodes. The danger is a list nobody
taught: after A A B is learned, A B A could be taken for it. So each draw is also shown never-learned lists, one for each learned list: the same cells in another order. Where the cells
allow no further order (A A) there is none. Never-learned lists with other cells are left out, because the eligibility rule shuts every learned chunk for them.

A never-learned list is falsely recognised when a chunk that holds a learned list wins. The right answer is an unused chunk or none. The eligibility rule is on throughout, nothing is learned, and
no list is named. False recognition has not been measured in this study before, so beta 0 is run too.

Choosing beta, on eight spare draws (3191 to 3194 without twins, 3195 to 3198 twins): beta 0, .0003, .001, .003, .01, .03. Take the beta with the most lists recognised minus never-learned
lists falsely recognised; on a tie, the smallest.

Then one run on the 12 draws, at beta 0 and the chosen beta. At beta 0 it must give the 105 already recorded, or the run is void. Pass, both needed: at least 113 of 120 recognised, that is,
more than half of the 15 recovered net of losses; and at most 5 percent of the never-learned lists falsely recognised.

Expected: .001 or .003 is enough to win the ties, since the inputs differ by .014 percent or less. False recognition is the open question. If it is already above 5 percent at beta 0, the advantage
cannot pass and the finding is about the learned weights, not about beta.

### Result, 2026-12-29

Failed on false recognition. Both runs were made at 1a29a37; every list is in `repeats/advantage-spare.txt` and `repeats/advantage.txt`.

Spare draws, 80 learned and 63 never-learned lists:

| beta | Learned lists recognised | Never-learned lists taken for a learned one | Difference |
| --- | --- | --- | --- |
| 0 | 71 | 28 | 43 |
| .0003 | 80 | 35 | 45 |
| .001 | 80 | 35 | 45 |
| .003 | 80 | 36 | 44 |
| .01 | 80 | 41 | 39 |
| .03 | 80 | 46 | 34 |

By the rule, beta .0003. The 12 draws, 120 learned and 100 never-learned lists:

| | beta 0 | beta .0003 | Needed |
| --- | --- | --- | --- |
| Learned lists recognised | 105 | 119 | 113 |
| Never-learned lists taken for a learned one | 38 | 45 | at most 5 |

At beta 0 the learned lists give the winners already recorded. The advantage settles the ties as expected. It is not adopted: false recognition is far above the limit with no advantage, and the advantage adds to it.

At beta 0 a never-learned list is taken only for a learned list with the same cells, and only for a close one. Counting the pairs of cells that stand in the other order in the nearest learned list with those cells: 29 of 42 are
taken at one pair, 9 of 30 at two, 0 of 28 at three or more. The spare draws show the same fall (25 of 34, 2 of 12, 1 of 17). This count was made after the run. The never-learned lists were all chosen
to be hard cases, so 38 percent is not a rate for lists in general.

So the 105 of 120 says which learned list was shown, given that one was. It does not say that the list is one the circuit knows. Recall from a cue is not touched by this. How a trained chunk comes to win for a neighbouring order is not established here.

## Does the match score tell a learned list from a near miss

Written before any run. ART checks a winner by comparing its template with working memory and rejects a poor fit. `MatchReset` has such a score that is sensitive to order, the shape match: the correlation of
the item activities with the winner's normalized weights, engineered (RDR-100). It did badly as the signal that drives learning (RDR-099); here it is only read, once, at the end of a trial, on a copy of the
state. Nothing is reset and the circuit is unchanged. The overlap match is logged beside it and decides nothing.

A list counts as recognised when a learned chunk wins and its shape match is at or above a level, the vigilance. Beta is .0003, the eligibility rule is on, and the lists are those of the section above.

Choosing the vigilance, on the eight spare draws: of the levels halfway between neighbouring scores, the one with the most learned lists recognised minus never-learned lists falsely recognised; on a tie, the one
in the widest gap. Then the 12 draws are scored once at that level. The winners must be the ones already recorded, or the run is void.

Pass, the same bar as above, both needed: at least 113 of 120 learned lists recognised, and at most 5 of the 100 never-learned lists falsely recognised.

Expected: pass. A trained template is near the item pattern of its own list, so the right winners should score near 1, while one swapped pair should cost a list of three cells about half. The risk is the
longest lists, where one swapped pair costs least, about .1 of five cells.

### Result, 2026-12-29

Passed. Both runs were made at 129a514; every score is in `repeats/match-spare.txt` and `repeats/match.txt`. The winners are the ones already recorded.

On the spare draws the 80 right winners score .999997 or more and the 35 false ones at most .885, so the rule puts the vigilance in the gap, at .943. On the 12 draws at that level:

| | Without the check | With the check | Needed |
| --- | --- | --- | --- |
| Learned lists recognised | 119 of 120 | 119 of 120 | at least 113 |
| Never-learned lists taken for a learned one | 45 of 100 | 0 of 100 | at most 5 |

The lowest right score is .999996 and the highest false one .920, on a list of five cells with one swapped pair, as expected. The overlap match separates them too, in a much narrower gap (.985 to 1).

What this does not show. The input was noiseless and had the timing used in training, which is why the right scores are so close to 1; the margin that matters under noise or at another tempo is not
measured. The check is a reading at the end of the trial, made by the study: no circuit resets the chunk or goes on searching. Beta, the vigilance and the shape match are engineered.
`Kg14Readout` is unchanged.

## Recognition with uneven pulses and at other speeds

Written before any run. The field, the lists, beta (.0003), the eligibility rule and the vigilance (.9425825) are those of the section above, and none is chosen again. Training is as before, on clean pulses at one
speed. Only what is shown to the trained field changes:

- Noise: the height of each pulse is multiplied by 1 + level u, u uniform between -1 and 1, a new u for every pulse. The levels, 10, 20 and 30 percent, are the ones of `Kg14Capability`. Each list is shown
  five times at each level, so 600 showings of learned lists and 500 of never-learned ones.
- Speed: every pulse and gap lasts .5, .75, 1.25 or 1.5 times its training length. The clocks of the circuit and of the letter counters do not change.

One thing is still supplied from outside: the eligibility rule reads working memory when the last pulse ends, and the study says when that is. `ListInput` now carries that step, since the learner assumed the
training speed.

Run: `RepeatRecallStudy 8 4 3101 8 robust`, the 12 draws. The clean condition is in the same run and must give the winners and scores already recorded, or the run is void.

The bar is the one used so far: at least 94 percent of the learned lists recognised and at most 5 percent of the never-learned ones taken for a learned one, with the check. Two separate verdicts:

- Noise passes if the bar is met at 10 and at 20 percent.
- Speed passes if the bar is met at .75 and at 1.25.

30 percent noise and the speeds .5 and 1.5 are reported and decide nothing.

Expected: false recognition stays low everywhere, because a disturbed pattern seldom matches a wrong order better. The risk is right lists falling below the vigilance, which was set from clean scores near 1. I expect
10 percent noise to pass and am unsure of 20. For speed I expect slower showings to be worse than faster ones: at training speed a chunk crosses about 8 time units after the start, and at 1.5 times the
length a list of five letters lasts longer than that, so a chunk may cross before the list is over.

Tried first on the spare draw 3191, after the rule above was written: the clean condition gave its recorded lines.

### Result, 2026-12-29

Failed on both. The run was made at 730c116; every showing is in `repeats/robust.txt`. The clean condition gives the recorded winners and scores, so the run counts. The bar is 94 percent recognised and at most 5
percent falsely recognised.

| Shown | Right chunk wins | Recognised, with the check | Never-learned lists taken for a learned one, with the check | Decides |
| --- | --- | --- | --- | --- |
| Clean, training speed | 119 of 120 | 119 (99 percent) | 0 of 100 | |
| Noise 10 percent | 595 of 600 | 433 (72 percent) | 12 of 500 (2 percent) | yes |
| Noise 20 percent | 595 of 600 | 213 (36 percent) | 34 of 500 (7 percent) | yes |
| Noise 30 percent | 584 of 600 | 148 (25 percent) | 42 of 500 (8 percent) | |
| .5 times the length | 0 of 120 | 0 | 0 of 100 | |
| .75 times | 115 of 120 | 38 (32 percent) | 6 of 100 | yes |
| 1.25 times | 27 of 120 | 25 (21 percent) | 1 of 100 | yes |
| 1.5 times | 23 of 120 | 0 | 0 of 100 | |

At .75 times the length three learned lists are also accepted as another learned list. My expectation was wrong for 10 percent noise, and for speed the faster showings fail as well as the slower ones.

Noise. The field picks the right chunk almost as often as without noise; it is the check that rejects it. Neighbouring items in working memory differ by only about 15 percent (.0078, .0067, .0058 for a list
of three), so uneven pulses of this size can level or reverse them, and the shape match then scores a poor fit. This is a reading of the sizes, not a separate measurement. Another vigilance does not rescue it: scored
after the run, no level meets both halves of the bar at 10 percent noise or above, for the shape match or the overlap match (the most at 10 percent
noise is 516 of 600 with the shape match). The pass on clean input was therefore a pass for undisturbed input only.

Speed. The letter counters are the first thing to break. This was checked after the run on all 177 lists of 2 to 5 letters with an untrained field, reading working memory when the last pulse ends (a throwaway probe, not committed):

| Length of a pulse | Right cells active, letters through the counters | Items in the right order, through the counters | Both, with each pulse sent to its cell by hand |
| --- | --- | --- | --- |
| .5 | 12 | 39 | 177 |
| .75 | 177 | 51 | 177 |
| 1 | 177 | 177 | 177 |
| 1.25 | 177 | 165 | 177 |
| 1.5 | 81 | 12 | 177 |

KG14's working memory holds the right items in the right order at every speed when the counters are bypassed. The counters run on constants set for one pulse length. Whether recognition would hold at other speeds with
sound counters is not tested. At 1.25 the counters mostly deliver the right pattern and still no chunk wins for 92 of 120 lists; why is not established.

Recall from a cue was not part of this run.

## Is there a published letter counter that works at other speeds

A search of the indexed papers, 2026-12-29. Nothing in the circuit was changed. Pages viewed: Grossberg and Repin 2003 p. 1114 (Fig. 5) and Bradski, Carpenter and Grossberg 1994 p. 477; the rest was read as text.

| Source | How it counts | Speed |
| --- | --- | --- |
| Grossberg and Repin 2003 (SpaN), eqs A1 to A3; ours comes from it | a transient at each onset, summed | said to be independent of the input's duration (p. 1112); no constants printed |
| Silver et al. 2011 (lisTELOS), section 4.5 | binary counting cells set by the program, no equation | no circuit; refers to SpaN |
| Bradski, Carpenter and Grossberg 1994 (STORE 3 PGS), eqs 27 to 32 | each onset gives a pulse of fixed length, and a winner-take-all field moves to the next cell | constants printed (Table 2) |

Why ours depends on speed. We left out SpaN's tonic input and passed the transient through a saturating signal, so the count goes on rising for as long as the letter is on: a pulse half as long counts .60, one
1.5 times as long 1.40 (a double-precision copy of the onset equations). With the tonic input, the printed linear sum and a transmitter that recovers slowly, the count stays within 3 percent over the same range. That alone
would not mend `LetterInput`. The count would then be complete just after the onset, and the rank cell would change in the middle of the letter, while KG14 needs its input held for the whole letter.

STORE 3 PGS does hold it: the winning cell stays on until the letter ends. It was screened on 2026-12-27 (`docs/research/corpus/build-order.md`) and not ported, because as printed the choice of cell outruns the count. With the
count made to lead the input, which is off print, it gives the paper's cells. `method/store3-pgs-speed.py` in that folder runs the counter and its field that way, one letter given seven times:

- At .5, 1 and 1.5 times the printed durations all seven repeats go to the right cell.
- The same with pulse heights from .7 to 1.3, steady or drawn anew for each pulse (1,000 random sequences at each of 10, 20 and 30 percent).
- The pulse may be as short as .5 unit, against 25 printed. The gap is what limits it: 7.5 units are enough and 5 are not, because the last winner has to die away first.

This is the counter alone. It is not joined to KG14, and it does not touch the noise failure of the match check or the unexplained misses at 1.25 times the length.

## The STORE 3 PGS counter in front of KG14

Written before any run on a trained field. `LetterInput` now counts with STORE 3 PGS in place of the rank circuit of LIST PARSE. The constants are those of Table 2 and the count leads the input, as above. Two things are
engineered: the field's winner gates the letter's pulse, so that the input total stays 1, and the clock makes a KG14 pulse of .75 last the printed 25 units. The clock does not change with the speed shown. The production circuits
and the store's row learning (`rowFromLetters`) are untouched.

Before the run, `LetterInputTest` must hold: at each of the five speeds, with even pulses and with pulses alternately 30 percent low and high, all 180 lists of up to five letters fill working memory within 1 percent
of pulses sent to the right cells by hand. The first try failed at half length on the counter's integration step: with two cells and a step of .002, a strong pulse soon after a weaker one of the same letter went
to the old cell. At .0005 it does not, with two cells or seven, and that step is used.

Run: `RepeatRecallStudy 8 4 3101 8 robust`, the same 12 draws, lists, noise, beta, eligibility rule and vigilance (.9425825). The field is trained through the new counter. The bar is unchanged: at least 94 percent of
the learned lists recognised and at most 5 percent of the never-learned ones taken for a learned one, with the check. The clean condition must meet it, or the counter is not usable here. Then, as before:

- Speed passes if the bar is met at .75 and at 1.25.
- Noise passes if the bar is met at 10 and at 20 percent.

30 percent noise and the speeds .5 and 1.5 decide nothing.

Expected: clean as before, about 119 of 120. Noise fails about as before, since the counter does not alter the heights that reach working memory. For speed I expect the right chunk to win far more often at .5 and .75 than it did. I am unsure of
the check there, because the vigilance was set from patterns stored at the training speed, and unsure of 1.25, where most lists had no winner although their pattern was mostly right.

### Result, 2026-12-29

Speed passes and noise fails. The run was made at ea7fde7; every showing is in `repeats/robust-pgs.txt`. `LetterInputTest` held before the run: at all five speeds, with even and uneven pulses, working memory matches
hand-placed pulses. The clean condition has the same winners as before and meets the bar.

| Shown | Right chunk wins | Recognised, with the check | Recognised with the old counters | Never-learned lists taken for a learned one, with the check | Decides |
| --- | --- | --- | --- | --- | --- |
| Clean, training speed | 119 of 120 | 119 (99 percent) | 119 | 0 of 100 | |
| .5 times the length | 120 of 120 | 120 (100 percent) | 0 | 0 of 100 | |
| .75 times | 119 of 120 | 119 (99 percent) | 38 | 0 of 100 | yes |
| 1.25 times | 119 of 120 | 119 (99 percent) | 25 | 0 of 100 | yes |
| 1.5 times | 96 of 120 | 96 (80 percent) | 0 | 0 of 100 | |
| Noise 10 percent | 595 of 600 | 433 (72 percent) | 433 | 12 of 500 (2 percent) | yes |
| Noise 20 percent | 595 of 600 | 213 (36 percent) | 213 | 34 of 500 (7 percent) | yes |
| Noise 30 percent | 584 of 600 | 148 (25 percent) | 148 | 42 of 500 (8 percent) | |

Speed. The counters were the cause of the speed failure, and of the lists without a winner at 1.25 times the length. The right winners score .993 or more on the shape match at every speed, so the vigilance set at the training
speed holds at the others. At 1.5 the misses are almost all lists of five letters: 23 of 28 miss, 22 of the 24 misses with no winner at all. The trial is long enough (the last pulse ends at 10.1 of 30 time units); the cause is not
established.

Noise. As expected, the counts are those of the old counters: the check still rejects right winners when pulses are uneven.

What this rests on: a count that leads the input, which is off print, and a winner that gates the pulse, which is engineered. The end of the list is still supplied by the study. Recall was not part of the run.

## How often do uneven pulses reverse the stored order

Written before the measurement. It asks whether the noise failure belongs to the check or to what working memory holds. Working memory codes order by height, the first item highest. If two heights change places, it holds
another list, and no check that reads only working memory can put that right.

Every noisy showing of the run above is repeated with the same pulse heights, on the field's working memory alone (the chunks do not feed back to it, and it stops changing when the last pulse ends). The items active then are
sorted by x, which the check reads, and separately by x Z, which the chunks read. `RepeatRecallStudy 8 4 3101 8 order` writes, for each showing, the two orders and the smallest ratio of neighbouring heights in list order.
Joined to `repeats/robust-pgs.txt`, two numbers are reported for each level:

- Kept: the share of learned showings whose order is the list's own. This is the ceiling of any check that accepts a winner only when the stored order is the winner's.
- What such an order check would give: right winners accepted, and never-learned lists whose disturbed order is that of the learned list that won.

Reading: if the kept share is at least 94 percent at 10 percent noise, the check is at fault and can be changed. If it is lower, the bar cannot be met by reading the stored order, and either the store or the
kind of noise asked of it has to be reconsidered.

Expected: below 94 percent even at 10 percent noise, about 60 to 70 percent there and about 30 at 20. A pulse's height sets both the drive of eq 2 and its rate gate, so for a short pulse an item's height should go roughly with the square of its
pulse's, and neighbours differ by only 15 percent.

### Result, 2026-12-30

Mostly the memory, not the check. The records are `repeats/order.txt` and `repeats/robust-pgs.txt`, joined by `repeats/order-join.py`. Clean, all 120 learned lists keep their order.

| Noise | Learned showings that keep their order | Accepted by the shape check now | Accepted by an order check | Never-learned lists falsely accepted, shape check | Same, order check |
| --- | --- | --- | --- | --- | --- |
| 10 percent | 456 of 600 (76 percent) | 433 (72 percent) | 452 (75 percent) | 12 of 500 | 11 of 500 |
| 20 percent | 253 (42 percent) | 213 (36 percent) | 250 (42 percent) | 34 (7 percent) | 42 (8 percent) |
| 30 percent | 171 (28 percent) | 148 (25 percent) | 170 (28 percent) | 42 (8 percent) | 42 (8 percent) |

The bar of 94 percent cannot be met at 10 percent noise by a check that asks for the stored order: in one showing in four the memory holds the items in another order. Such a check would gain 3 points there. Longer lists suffer
more: 60 of 65 lists of two letters keep their order at 10 percent, 89 of 140 lists of five. I expected 60 to 70 percent kept at 10 percent and about 30 at 20; both are higher, and the conclusion is the same.
Sorting by x Z instead of x changes at most 3 showings at a level.

The field still picks the right chunk in nearly all the reversed showings (595 of 600 winners are right at 10 percent). It settles on the learned list nearest to what the memory holds, and it does the same with never-learned
lists, which is why the check was added. So the check cannot simply be dropped.

The noise levels are ours, from `Kg14Capability`. KG14 gives every item a pulse of height 1.

### Known limit, recorded 2026-12-30

Recognition needs pulses of even height. With 10 percent noise in the heights it accepts 72 percent of learned showings, against the bar of 94 percent, and the declared test stays a miss. Nothing is tuned to pass it: forcing every pulse
to one height before it reaches working memory would remove the noise, and would not show that the circuit copes with it. The limit covers the study's readout on lists of up to five letters, at noise of 10 percent and more; smaller
noise was not run.

## Replay from the chunk that recognition picks

Written before any run. So far recall was cued at the chunks the teacher had committed to a list, and recognition was scored without recall. Here one showing runs through: letters are shown to the trained field with no teacher, the
first chunk to cross is checked against working memory (shape match, vigilance .9425825), and if it is accepted that same chunk, whatever it is, gets the cue of RDR-102 with working memory empty. What the motor side performs
is compared with the letters shown. If no chunk wins or the check rejects the winner, nothing is cued and nothing is performed. A showing is exact when every item is performed, in order and nothing else.

Training, lists, beta and the eligibility rule are those of the speed test above, and the rows are made from letters (`rowFromLetters`), at the training speed. Each accepted showing is cued as its own member, with its own motor
noise (.015, five units after the go signal). Uneven pulses are left out; they are a recorded limit.

Run: `RepeatRecallStudy 8 4 3101 8 replay`, the same 12 draws at the five speeds. The recognition lines must equal those of `repeats/robust-pgs.txt`, or the run is void. Pass, at the training speed, .75 and 1.25 each:

- at least 94 percent of the learned lists are performed exactly as shown;
- at most 5 percent of the never-learned lists lead to any performance.

.5 and 1.5 are reported and decide nothing.

Expected: exactly the recognised lists are replayed, 119, 120, 119, 119 and 96 of 120 at 1, .5, .75, 1.25 and 1.5, and no never-learned list leads to a performance. The parts already imply most of this: every committed chunk
replayed its list in the second check, and the cue does not depend on how the list was shown. What is new is that the trained field is the one behind the STORE 3 PGS counter, the chunk comes from recognition and not from the
teacher's record, and the motor noise is drawn anew for each showing. A list recognised and then replayed wrong would point to one of those three.

Still supplied from outside: the end of the list, the check's arithmetic, emptying working memory, the cue and the go signal, and the teacher during training.

### Result, run 2026-12-31

The rule passes at the three speeds it names. The recognition lines are the same, line for line, as those of `repeats/robust-pgs.txt` at all five speeds, so the run counts. The record is `repeats/replay.txt`.

| Letter length, times training | Learned lists replayed exactly | Never-learned lists that led to a performance |
| --- | --- | --- |
| 1 | 119 of 120 | 0 of 100 |
| .75 | 119 of 120 | 0 of 100 |
| 1.25 | 119 of 120 | 0 of 100 |
| .5 (reported only) | 120 of 120 | 0 of 100 |
| 1.5 (reported only) | 96 of 120 | 0 of 100 |

These are the expected counts: every list that recognition got right was replayed exactly, and nothing was ever replayed wrong. The one learned list missed at 1, .75 and 1.25 is the same list, A1B1A2B2 of draw 3110,
where an unused chunk wins. At 1.5, 22 of the 24 misses have no winning chunk and two have an unused one.

The check does not ask whether the winning chunk was ever trained. Between 13 and 18 of the 100 never-learned lists at each speed are won by an unused chunk whose starting weights fit the list well enough to pass the
check, so that chunk is cued. It has no stored list, and the motor side stays silent. In these runs the silence, and not the check, is what keeps those showings from producing a performance.

The run covers clean input only. Uneven pulses remain the known limit recorded above, and the parts supplied from outside are still supplied from outside.
