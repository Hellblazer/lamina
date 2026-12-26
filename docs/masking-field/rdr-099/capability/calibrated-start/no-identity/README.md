# Learning without the teacher's identity signal

Run 2026-12-26 (lamina-tj7.13, item 9 of the [recheck list](../../../../../postmortem/2026-12-25-recheck-list.md)). Exploratory: it closes nothing and changes no grade. The [expectation](expectation.md) was committed before the run.

RDR-099's learner gives each of 205 lists its own chunk while a teacher names the list on every trial. Without the name it does not: 44 to 51 lists of 205 are recognized, against 37 to 42 before any learning.

| Seed | Before learning | With the name, both rates | Without, printed rate | Without, rate 1.0 |
| --- | --- | --- | --- | --- |
| 5 | 39 | 205 | 45 | 44 |
| 6 | 37 | 205 | 50 | 49 |
| 7 | 42 | 205 | 51 | 46 |

Without the name learning settles on every seed, in 4 to 22 passes, with 108 to 113 of the 205 chunks used and the rest never chosen. All one- and two-item lists get a chunk of their own. Of the 60 three-item lists 18 to 27 do, and of the 120 four-item lists 0 to 4. A chunk that has learned one order goes on to win other orders of the same items, up to 6 of them, and nothing stops it.

The controls held: 205 of 205 with the name on every seed, 39 for the start on seed 5, and no reset in any run without the name.

Expectations 1, 3 and 4 held; the difference between the rates is 1 to 5 lists. Expectation 2 was wrong: it put the count between 80 and 180.

So the 205 of 205 belongs to the supervised learner only. Two other aids stay in both arms and were not tested: a chunk may learn only lists of its own items, and the end of the presentation is given. The field and the fast commit are this project's, so this is not a test of KG14's own unsupervised run.

`run.sh` makes [runs.tsv](runs.tsv) with `Kg14NoIdentity`. The columns `sole1` to `sole4` count the lists of each length whose winner wins no other list.
