# KG14 selection over 100 weight draws, 64 to 3,609 chunks

2026-12-25 (lamina-tj7.13, item 5 of the [recheck list](../../postmortem/2026-12-25-recheck-list.md)). The question and expectation were committed first, in [expectation.md](expectation.md). Exploratory: no grade changed.

## The weights were already balanced

The postmortem says KG14 fails at 2,080 chunks and above "without the balanced weights the paper says it used". That is wrong. The paper balances by drawing one random vector per chunk size and giving the chunks of each item set its permutations (section 6.2.3). `Kg14Description.of` builds the field that way, and the baseline runs all used it. There was nothing to rerun on that account.

## Result

What the records lacked was a failure rate. A draw passes at a size when the lists of 1, 2, 3 and 4 items are all picked exactly. No learning; gains `Kg14Params.CHOSEN`.

| Chunks | Our draw (uniform on the simplex): passing of 100 [Wilson 95%] | The paper's words (uniforms, normalised): passing of 100 [Wilson 95%] |
| --- | --- | --- |
| 64 | 100 [.963, 1.000] | 100 [.963, 1.000] |
| 205 | 95 [.888, .978] | 97 [.915, .990] |
| 516 | 80 [.711, .867] | 88 [.802, .930] |
| 1,099 | 70 [.604, .781] | 83 [.745, .891] |
| 2,080 | 58 [.482, .672] | 79 [.700, .858] |
| 3,609 | 48 [.385, .577] | 72 [.625, .799] |

The failure stands, and it starts earlier than recorded. It is already there at 205 chunks in 3 to 5 draws of 100 and grows with the size of the field. Every one of the 256 misses picks a chunk holding the list plus one more item. No 4-item list was missed: the field has no 5-item chunk to take it.

Drawing the vector the way the paper describes roughly halves the failures at 2,080 and 3,609 chunks and does not remove them. 72 of 100 such draws pass at every size, so the paper's claim of selectivity at all six sizes is what a single draw would most often show. The paper does not say how many it ran.

The expectation held.

## Seen afterwards

What decides a one-item list is how uneven the vector for 2-item chunks is. At 3,609 chunks every draw whose larger entry is .860 or more misses the one-item list, and every draw at .859 or less gets it, in both kinds. A 2-item chunk that gets nearly all its input from one item answers that item almost as its own chunk does. The 3-item misses also go with uneven 4-item vectors, with overlap. A draw that fails at one size fails at every larger one.

## What this changes

- "Fails at 2,080 chunks and above" in the earlier records came from ten draws. The rate above replaces it.
- "Exact at 205 chunks" holds for the ten recorded draws and not for every draw.
- The learned fields are not touched by this. They start from other weights.

## Limits

- The gains are calibrated, because the paper does not print them. This does not show that the paper's own field fails.
- The weights section was read from the paper's text, not from a page image.
- One list per length stands for all lists of that length, which holds for this field by symmetry (`../kg14-scale-learned/README.md`).

## Files

`run.sh` does everything in about 70 seconds on 8 threads: `Kg14WeightDraws` (test tree) writes `draws.tsv`, `summarize.py` writes `summary.txt`. The two kinds use the same underlying random numbers. Control: the ten recorded draws at 516 to 3,609 chunks were rerun and give the recorded misses, 9 for seeds 0 to 4 and 6 for seeds 5 to 9.
