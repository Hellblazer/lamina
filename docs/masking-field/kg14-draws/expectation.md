# KG14 at 2,080 chunks and above: the paper's weights, more draws

Written 2026-12-25, before the run (lamina-tj7.13, item 5 of the [recheck list](../../postmortem/2026-12-25-recheck-list.md)). Exploratory: it closes nothing and changes no grade.

## The premise was wrong

The list asked for a rerun with balanced weights because the tested fields "used random weights". They did not use unbalanced ones. The paper's balancing (section 6.2.3) draws one random vector per chunk size, normalises it to sum 1, and gives the chunks of each item set its permutations. `Kg14Description.of` does that, and every baseline run at 516 to 3,609 chunks went through it. A rerun with balanced weights would repeat runs already on record. (Read from the paper's text, not a page image.)

## What is left to ask

Two things differ from the paper or were not measured.

- How each vector is drawn. Ours is uniform on the simplex (normalised exponentials). The paper's words, numbers uniform between 0 and 1 that are then normalised, describe a less spread vector.
- How often a draw fails. The records hold ten draws, seeds 0 to 4 and 5 to 9. The paper does not say how many draws it ran.

## Run

100 new draws of each kind, seeds 100 to 199, at n = 4 to 9 items (64 to 3,609 chunks), gains `Kg14Params.CHOSEN`, dt 1/256, no learning. One list per length (0; 0 1; 0 1 2; 0 1 2 3), because all lists of one length in a draw share one outcome. A draw passes at a size when all four picks are exact by the readout of the earlier studies. Reported: draws passing with a Wilson 95 percent interval, misses by length, and what was picked instead.

Control: the fixture draws, seeds 0 to 9 at n = 6 to 9, must reproduce the recorded misses, 9 for seeds 0 to 4 and 6 for seeds 5 to 9, before the new draws are read.

## Expectation

The failures stay with the paper's way of drawing, but are fewer than on the simplex. At 3,609 chunks at least 1 draw in 10 still fails. At 64 and 205 chunks nearly all draws of both kinds pass. Every miss is a chunk holding the list plus one more item.

The recheck item would be right in spirit if no draw of the paper's kind failed at 2,080 and 3,609 chunks: the recorded failure would then come from our way of drawing. Failures in both kinds leave the record standing, with a rate on it. The gains are ours, since the paper does not print them, so neither result says the paper's own field fails.
